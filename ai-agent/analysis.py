"""Local analysis only. No Git or network access."""
import argparse
from collections import Counter, defaultdict
import json
from pathlib import Path
import re

from agent import Provider
from memory import regressions
from inventory import ROOT, catalog, inventory

AREAS = {
    "audit": "denetim|audit|checklist|snapshot|obsoleteversion|duplicatecategory",
    "fault": "ariza|fault|mudahale|staleaction|emptyaction",
    "maintenance": "bakim|maintenance|work|unassigned",
    "security": "kimlik|kullanici|guvenlik|security|auth|jwt|login|giris|password|parola|session|oturum|profil|user",
    "lift": "asansor|lift(?!safe)",
    "documents": "belge|dosya|file|document",
    "platform": "platform|finans|abonelik|izleme|politika|sirket|company",
    "quality": "dogrulama|jenkins|quality|test altyapi",
}
CRITICAL = "yetki|izolasyon|baskaSirket|yabanci|foreign|sirket sinir|sirket kapsam|rol |jwt|401|403|404|parola|erisim|oturum|guvenlik|security|teknisyen.*(yapamaz|yonetemez)"


def normalize(text):
    return text.lower().replace("\u0307", "").translate(str.maketrans("ışğüöç", "isguoc"))


def areas(text):
    return [name for name, pattern in AREAS.items() if re.search(pattern, normalize(text))]


def prepare_summaries(gaps):
    # Only controlled vocabulary crosses this boundary. No document or path text.
    unique = set()
    for item in gaps:
        if not item["selected"] or item["status"] == "verified":
            continue
        values = item["module"], item["priority"], item["status"], item["topic"]
        if (values[0] in AREAS and values[1] in ("P0", "P1", "P2")
                and values[2] in ("missing", "partial")
                and values[3] in ("tenant_boundary", "access", "workflow")):
            unique.add(values)
    return sorted(unique)


def suggest(provider: Provider, summaries):
    """Explicit future integration only. Never invoked by the offline CLI."""
    return provider.generate(json.dumps(prepare_summaries(summaries)[:8]), {
        "type": "object", "additionalProperties": False, "required": ["suggestions"],
        "properties": {"suggestions": {"type": "array", "items": {"type": "string"}}}})


def analyze(entries, tests, changes=(), regressions=()):
    index = defaultdict(list)
    for tid, case in tests.items():
        index[case["method"]].append(tid)
        index[case["method"].split(".")[0]].append(tid)
    touched = set()
    for path in changes:
        hits = areas(path)
        if not hits or re.search("security|guvenlik|migration|application[.]|pom.xml", normalize(path)):
            touched.update(AREAS)
        touched.update(hits)
    pinned = set(regressions) | {"PDD-041-K"}
    if set(regressions) - entries.keys():
        raise ValueError("Unknown regression ID")
    related = defaultdict(set)
    gaps = []
    for key, req in entries.items():
        methods = req["methods"]
        text = normalize(" ".join([key, req["expected"], *methods]))
        module = (areas(" ".join(methods)) or areas(text) or ["platform"])[0]
        if re.fullmatch(r"(FR-0[345]|FR-1[1-4]|BR-0[2346]|DR-02)", key):
            module = "lift"
        if key in ("FR-18", "NFR-08", "BR-08", "DR-06"):
            module = "maintenance"
        if key == "V-Platform yönetimi":
            module = "platform"
        if key.startswith(("AR-", "PDD-044-I")):
            module = "fault"
        if key.startswith(("PDD-066", "FR-09")):
            module = "audit"
        if key.startswith("PDD-041-K"):
            module = "maintenance"
        if key.startswith(("PDD-06", "PDD-059")) and not key.startswith("PDD-066"):
            module = "platform"
        if key.startswith(("NFR-04", "NFR-06")):
            module = "quality"
        if key.startswith(("NFR-02", "BR-01", "DR-01", "FR-01")):
            module = "security"
        tenant = re.search("izolasyon|foreign|yabanci|baskasirket|sirket (sinir|kapsam)", text)
        critical = tenant or re.search(CRITICAL.lower(), text) or module == "security"
        priority = "P0" if critical or key in pinned else (
            "P1" if module in ("maintenance", "fault", "audit") else "P2")
        req.update(module=module, priority=priority,
                   rule="all_methods_pass" if methods else "needs_direct_mapping")
        for method in methods + req.get("classes", []):
            related[module].update(index[method])
            for parent in req.get("parents", []):
                related[parent].update(index[method])

    for key, req in entries.items():
        methods, module = req["methods"], req["module"]
        ids = sorted({tid for m in methods for tid in index[m]})
        missing = [m for m in methods if not index[m]]
        indirect = set(related[key])
        if key.startswith("V-"):
            indirect.update(related[module])
        for cls in req.get("classes", []):
            indirect.update(index[cls])
        bad = [tid for tid in ids if tests[tid]["status"] != "pass"]
        count = req.get("executions")
        mismatch = ((count is not None and count != len(ids)) or
                    any(len(index[m]) != n for m, n in req.get("method_counts", {}).items()))
        complete = (ids and not req.get("mapping_incomplete") and not missing and not bad and not req.get("classes")
                    and not mismatch)
        status = "verified" if complete else "partial" if ids or indirect else "missing"
        priority = req["priority"]
        impacted = module in touched or bool(set(areas(key+" "+req["expected"]+" "+" ".join(methods))) & touched)
        mandatory = priority == "P0" or bool(bad)
        selected = mandatory or not changes or impacted
        text = normalize(key+" "+req["expected"]+" "+" ".join(methods))
        topic = ("tenant_boundary" if re.search("izolasyon|foreign|yabanci|baskasirket|sirket (sinir|kapsam)", text)
                 else "access" if re.search(CRITICAL.lower(), text) else "workflow")
        gaps.append(dict(id=key, module=module, priority=priority, status=status, topic=topic,
                         evidence=ids, indirect=sorted(indirect-set(ids)), missing_methods=missing,
                         nonpassing=bad, count_mismatch=mismatch,
                         mandatory=mandatory, regression=key in regressions,
                         impacted=impacted, selected=selected))
    return sorted(gaps, key=lambda g: (not g["mandatory"], not g["impacted"], g["priority"],
                                       g["status"] == "verified", g["id"]))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--changes", type=Path, help="UTF-8 changed paths, one per line")
    parser.add_argument("--regression", action="append", default=[])
    args = parser.parse_args()
    paths = args.changes.read_text("utf-8-sig").splitlines() if args.changes else []
    entries = catalog()
    tests, excluded = inventory(ROOT/"backend/target")
    gaps = analyze(entries, tests, paths, set(args.regression) | regressions())
    for tid, case in tests.items():
        case["requirements"] = [g["id"] for g in gaps if tid in g["evidence"]]
        case["indirect"] = [g["id"] for g in gaps if tid in g["indirect"]]
    counts = Counter(t["group"] for t in tests.values())
    statuses = Counter(g["status"] for g in gaps)
    reports = ROOT/"ai-agent/reports"
    reports.mkdir(exist_ok=True)
    for file, data in {
        "requirements": entries,
        "inventory": dict(counts=counts, tests=tests, excluded=excluded),
        "gaps": dict(counts=statuses, scenarios=gaps),
    }.items():
        (reports/(file+".json")).write_text(json.dumps(data, ensure_ascii=False, indent=2),
                                            encoding="utf8")
    print(dict(counts), len(excluded), dict(statuses))


if __name__ == "__main__":
    main()
