"""Offline evidence collection. Never read XML properties or test output into reports."""
import csv
import re
from pathlib import Path
from xml.etree import ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RID = r"\b(?:N?FR|BR|DR)-\d+\b"
TRACE = "docs/testing/04-gereksinim-test-izlenebilirligi.md"
UNIT = "docs/testing/02-unit-test-envanteri.md"
MATRIX = "docs/requirements/05-izlenebilirlik-matrisi.md"
VISION = "LiftSafe Vizyon ve Kapsam Belgesi.md"


def inventory(target):
    tests = {}
    excluded = []
    for folder in ("surefire-reports", "failsafe-reports"):
        for path in sorted((target / folder).glob("TEST-*.xml")):
            suite = ET.parse(path).getroot()
            cases = suite.findall("testcase")
            if len(cases) != int(suite.attrib["tests"]):
                raise ValueError(f"Incomplete suite: {path.name}")
            for case in cases:
                cls, name = case.attrib["classname"], case.attrib["name"]
                key = f"{cls}#{name}"
                if key in tests:
                    raise ValueError(f"Duplicate case: {key}")
                kind = ("selenium" if cls.endswith("E2E") or ".e2e." in cls else
                        "integration" if cls.endswith("IT") or ".integration." in cls else "unit")
                tree = "e2e" if kind == "selenium" else "test"
                java = cls.split("$")[0].replace(".", "/")+".java"
                if not (target.parent / "src" / tree / "java" / java).is_file():
                    excluded.append(dict(id=key, reason="missing_source", report=path.name))
                    continue
                status = next((s for s in ("error", "failure", "skipped")
                               if case.find(s) is not None), "pass")
                tests[key] = dict(group=kind, status=status, report=f"{folder}/{path.name}",
                                  method=cls.split(".")[-1]+"."+re.split(r"[(\[]", name)[0])
    if not tests:
        raise ValueError("No XML evidence")
    return tests, excluded


def lines(file):
    for n, line in enumerate((ROOT / file).read_text("utf-8-sig").splitlines(), 1):
        yield f"{file}#L{n}", line


def cells(line):
    return [x.strip().replace("`", "") for x in line.split("|")[1:-1]]


def catalog():
    entries = {}
    for source, line in lines(VISION):
        if line.startswith("## 4."):
            break
        if line.startswith("- **") and ":**" in line:
            area, behavior = line[4:].split(":**", 1)
            entries["V-"+area] = dict(source=source, expected=behavior.strip(), methods=[])
    for source, line in lines(MATRIX):
        row = cells(line)
        if row and re.fullmatch(RID, row[0]):
            entries[row[0]] = dict(source=source, expected=row[1], methods=[],
                                   pdd=re.findall(r"PDD-\d+(?:-\w+)?", row[2]))
    cls = section = ""
    for source, line in lines(UNIT):
        if line.startswith("## "):
            section = line
        if line.startswith("#"):
            match = re.search(r"\[(\w+Test)\]", line)
            cls = match[1] if match else ""
        row = cells(line)
        if len(row) < 3:
            continue
        count = None
        if cls and line.startswith("| `") and len(row) in (4, 6):
            methods = [cls+"."+row[0]]
            expected, refs = row[3:5] if len(row) == 6 else row[2:4]
        elif row[0].endswith("Test") and row[2].isdigit():
            methods = [row[0]+"."+row[1]]
            count = int(row[2])
            refs = row[3]+" "+section
            expected = row[3].split(" · ")[-1]
        elif row[2].isdigit() and "PDD-042" in section:
            methods = ["Pdd042ArizaKaydiTest."+row[0]]
            expected, refs, count = row[1], "FR-08", int(row[2])
        elif row[2].isdigit() and re.search("PDD-03[68]", section):
            prefix = "BakimGuncellemeTest" if "038" in section else "BakimGerceklestirmeTest"
            methods = [prefix+"."+m for m in re.findall(r"`(\w+)`", line)]
            expected, refs, count = row[0], "FR-18" if "038" in section else "FR-07", int(row[2])
        else:
            continue
        if methods:
            entries["U-"+methods[0]] = dict(source=source, expected=expected, methods=methods,
                parents=sorted(set(re.findall(RID, refs))), executions=count)

    section = ""
    screens = {"PDD-057-C2": "BakimArizaE2E", "PDD-057-C3": "DenetimKullaniciE2E",
               "PDD-057-C4": "PlatformE2E"}
    for source, line in lines(TRACE):
        if line.startswith("## "):
            match = re.search(r"PDD-(\d+)(?:-([A-Z]\d?))?", line)
            section = match[0] if match else ""
        row = cells(line)
        if len(row) >= 2 and row[0] in entries:
            entries[row[0]]["classes"] = re.findall(r"\w+Test\b", row[1])
        if not section or len(row) not in (2, 3) or row[0] == "Gereksinim" or row[0].startswith("-"):
            continue
        number = int(section[4:7])
        if section in screens and len(row) == 3:
            if row[0] == "No":
                continue
            key = section+"-"+row[0]
            if not row[0].isdigit() or key in entries:
                raise ValueError(key)
            entries[key] = dict(source=source, expected=row[2], methods=[screens[section]+"."+row[1]])
            continue
        if section == "PDD-068-H" and len(row) == 3:
            method = row[1].split()[0]
            if method.endswith("068") or method == "migrations":
                entries[f"{section}-{method}"] = dict(
                    source=source, expected=row[2], methods=["LiftSafeIT."+method])
            continue
        if number == 40 and row[0].startswith("AR-"):
            methods = ["Pdd040ArizaTest."+m for m in row[1].split(", ") if m[0].islower()]
            behavior = {"AR-01": "Yetkisiz ve geçersiz filtreli istekler reddedilir",
                        "AR-02": "Dönem ve istatistikler şirketle sınırlanır",
                        "AR-03": "Yetkili CSV ve XLSX aktarımında filtreler korunur",
                        "AR-04": "Kritik açık ve atanmamış arıza filtreleri uygulanır"}
            entries[row[0]] = dict(source=source, expected=behavior.get(row[0], row[2]), methods=methods,
                                    parents=["FR-08"], classes=re.findall(r"\w+Test", row[1]))
        if number < 54:
            continue
        cls = row[1] if len(row) == 3 else ("GirisE2E" if number == 57 else "LiftSafeIT")
        methods, classes = [], []
        for i, part in enumerate(re.split(r",\s*| ve ", row[-1])):
            if len(row) == 3:
                cls = row[1].split(", ")[-1 if i else 0]
            token = part.split(" ")[0].strip("[]")
            if token in ("tamOnIkiAyVeIstanbulGunSiniri", "migrations"):
                cls = "LiftSafeIT"
            if token == "geliştirme":
                continue
            if "." in token:
                cls, token = token.split(".", 1)
            if re.fullmatch(r"\w+(Test|IT)", token):
                classes.append(token)
            elif re.fullmatch(r"[a-z]\w*", token) and re.fullmatch(r"\w+(IT|Test|E2E)", cls):
                methods.append(cls+"."+token)
        count = re.search(r"\((\d+) (?:biçim|durum)\)", row[-1])
        key = section+"-"+row[0]
        if key in entries:
            raise ValueError(key)
        entries[key] = dict(source=source, expected=row[0], methods=methods, classes=classes,
                            executions=int(count[1])+len(methods)-1 if count else None)
    for key, fragment, expected, methods, parent in [
        ("PDD-044-I-migration", "| 044-I V12", "Eski bulgu zamanı ve şirket sınırı korunur",
         ["Pdd044MigrationIT.eskiBulguZamaniVeSirketSiniriKorunur"], "FR-08"),
        ("PDD-041-K", "## [PDD-041-K]", "Bakımda açık arıza çakışması sorgulanır",
         ["BakimGuncellemeTest.kendiKaydiniHaricTutupSureyiHesaplar",
          "BakimPlanlamaServisiTest.duzelticiBakimPlanlar"], "FR-07"),
        ("PDD-045-G-edit", "## [PDD-045-G]", "Kapalı arıza değiştirilemez, kritik öncelik gerekçe ister",
         ["ArizaDuzenlemeServisiTest.kapaliArizaDegistirilemez",
          "ArizaDuzenlemeServisiTest.kritikOnceligeGecisGerekceIster"], "FR-08"),
        ("PDD-047-B-role", "## PDD-047-B", "Teknisyen planlayamaz, başka şirketin belgesi okunamaz",
         ["DenetimPlanlamaServisiTest.teknisyenPlanlamaKilidiBileAlamaz",
          "DenetimPlanlamaServisiTest.baskaSirketinAsansoruIcinBelgeOkunmaz"], "FR-09")]:
        source = next(s for s, line in lines(TRACE) if line.startswith(fragment))
        entries[key] = dict(source=source, expected=expected, methods=methods, parents=[parent])
    # Fixed baseline, independent of the run being assessed.
    baseline = {}
    for source, row in lines("docs/testing/094-A.csv"):
        if row.startswith("Grup,"):
            continue
        group, method, count = row.split(",")
        if method in baseline or int(count) < 1:
            raise ValueError(row)
        baseline[method] = (source, group, int(count))
    classes = {name.split(".")[0] for name in baseline}
    previous = {}
    for key, item in list(entries.items()):
        if key.startswith("U-"):
            if len(item["methods"]) == 1:
                previous[key] = item
            del entries[key]
            continue
        methods = item["methods"]
        item["methods"] = [m for m in methods if m in baseline]
        if len(methods) != len(item["methods"]):
            item["mapping_incomplete"] = True
        if "classes" in item:
            item["classes"] = [x for x in item["classes"] if x in classes]
    # Reviewed links describe intent. Only analyze() can credit successful executions.
    with (ROOT/"docs/testing/094-C-eslemeler.csv").open(encoding="utf-8-sig") as f:
        seen = set()
        for link in csv.DictReader(f):
            key, scope = link["id"], link["scope"]
            methods = link["methods"].split()
            if (key in seen or scope not in {"direct", "partial"} or not methods
                    or not set(methods) <= baseline.keys()):
                raise ValueError(key)
            seen.add(key)
            item = entries[key]
            item.update(methods=sorted(set(item["methods"] + methods)),
                        mapping_incomplete=scope == "partial", evidence_note=link["evidence"])
            if scope == "direct":
                item.pop("classes", None)
                item["method_counts"] = {m: baseline[m][2] for m in item["methods"]}
    for method, (source, group, count) in baseline.items():
        cls = method.split(".")[0]
        parents = [k for k, v in entries.items() if re.fullmatch(RID, k) and cls in v.get("classes", [])]
        if method == "GirisE2E.uygunlukYoneticiOnayi":
            parents.append("FR-10")
        prefix = {"unit": "U-", "integration": "IT-", "selenium": "E2E-"}[group]
        old = previous.get(prefix+method, {})
        entries[prefix+method] = dict(source=source, expected=old.get("expected", method), methods=[method],
                                      parents=sorted(set(parents + old.get("parents", []))), executions=count)
    return entries
