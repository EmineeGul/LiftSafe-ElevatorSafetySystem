"""Rebuild the local PDD-090-F1 snapshot from the verified runs only."""
from collections import Counter
from pathlib import Path
import json
import shutil
import struct
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET


def require(condition, message):
    if not condition:
        raise SystemExit(message)


base = Path(__file__).resolve().parent
target = base / "target"
site = target / "site"
inputs = [
    ("unit", target / "090b-b2verified.exec", "*Test.xml", 125, "090b2-after.xml"),
    ("integration", target / "jacoco-integration.exec", "*IT.xml", 60, "090c-after.xml"),
    ("selenium", target / "090d-after-A/worker/target/jacoco-selenium.exec", "*E2E.xml", 17, "090d-after.xml"),
    ("selenium-b", target / "090d-after-B/worker/target/jacoco-selenium-b.exec", "*E2E.xml", 13, "090d-after.xml"),
]
sessions = {}
cases = set()
sources = list((base / "src").rglob("*.java"))
main = list((base / "src/main").rglob("*")) + [base / "pom.xml"]
ui = list((base.parent / "frontend/src").rglob("*"))
with tempfile.TemporaryDirectory(dir=target, prefix="090f1-") as tmp:
    work = Path(tmp)
    reports = work / "target/surefire-reports"
    reports.mkdir(parents=True)
    combined = work / "full.exec"
    with combined.open("wb") as stream:
        for name, path, pattern, expected, reference in inputs:
            session = ET.parse(target / reference).find(f"sessioninfo[@id='{name}']")
            require(session is not None, reference)
            start, end = int(session.get("start")), int(session.get("dump"))
            sessions[name] = (start, end)
            raw = path.read_bytes()
            header = struct.pack(">BH", 16, len(name)) + name.encode() + struct.pack(">QQ", start, end)
            require(raw[5:].startswith(header), f"Session mismatch: {path}")
            relevant = main + (ui if name.startswith("selenium") else [])
            require(all(p.stat().st_mtime * 1000 <= start for p in relevant if p.is_file()), "Stale application: " + name)
            total = 0
            for xml in sorted((path.parent / "surefire-reports").glob("TEST-" + pattern)):
                suite = ET.parse(xml).getroot()
                cls = suite.get("name")
                tree = "e2e" if name.startswith("selenium") else "test"
                source = base / "src" / tree / "java" / (cls.replace(".", "/") + ".java")
                require(source.stat().st_mtime * 1000 <= start <= xml.stat().st_mtime * 1000 <= end + 1000,
                        "Stale or unrelated report: " + xml.name)
                require(not (reports / xml.name).exists(), "Duplicate: " + cls)
                require(all(int(suite.get(k)) == 0 for k in ("errors", "failures", "skipped")), cls)
                rows = suite.findall("testcase")
                require(len(rows) == int(suite.get("tests")), cls)
                for case in rows:
                    key = (cls, case.get("name"))
                    require(key not in cases and case.get("classname") == cls, str(key))
                    cases.add(key)
                total += len(rows)
                shutil.copy2(xml, reports)
            require(total == expected, f"{name}: {total}/{expected}")
            # JaCoCo reads consecutive execution streams and unions probes by class ID.
            stream.write(raw)
            print(name, total)

    subprocess.run(["mvn.cmd", "-B", "-o", "jacoco:report", f"-Djacoco.dataFile={combined}"],
                   cwd=base, check=True)
    jac = site / "jacoco"
    root = ET.parse(jac / "jacoco.xml")
    actual = root.findall("sessioninfo")
    require(len(actual) == 4 and {s.get("id"): (int(s.get("start")), int(s.get("dump")))
                                for s in actual} == sessions, "Unexpected coverage sessions")
    for p in sources + [base / "quality.py", base / "quality.html"]:
        dest = work / p.relative_to(base)
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(p, dest)
    shutil.copytree(jac, work / "target/site/jacoco")
    subprocess.run([sys.executable, str(work / "quality.py")], check=True)
    dashboard = work / "target/site/quality-dashboard/index.html"
    data, _ = json.JSONDecoder().raw_decode(dashboard.read_text("utf8").split("const data=", 1)[1])
    require(not data["notes"] and not any(s["old"] for s in data["suites"]), "Stale dashboard")
    totals = Counter(s["group"] for s in data["suites"] for _, status, _ in s["tests"] if status == 1)
    require(totals == {"Birim": 125, "Entegrasyon": 60, "Selenium": 30}, str(totals))
    output = site / "quality-dashboard/index.html"
    output.parent.mkdir(exist_ok=True)
    shutil.copy2(combined, target / "090f1-full.exec")
    shutil.copy2(dashboard, output)
    print(output, sum(totals.values()), data["counts"][:2])
