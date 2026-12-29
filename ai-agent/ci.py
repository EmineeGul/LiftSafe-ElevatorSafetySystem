"""Windows CI entry points. Only generate needs a model credential."""
from collections import Counter
import json
import sys
import unittest
from xml.etree import ElementTree as ET

from agent import Groq, ROOT
from generator import REPORTS, RULES, select, review
from inventory import inventory
from reporting import read
from runner import KEYS, FIXTURES

TARGET = ROOT.parent / "backend/target"


def require(ok, reason):
    if not ok:
        raise SystemExit("BLOCKED: " + reason)


def write(name, value):
    (REPORTS / (name + ".json")).write_text(json.dumps(value, indent=2), "utf8")


def coverage():
    path = TARGET / "site/jacoco"
    root = ET.parse(path / "jacoco.xml").getroot()
    require((path / "index.html").stat().st_size and len(root.findall("sessioninfo")) >= 2
            and int(root.find("counter[@type='LINE']").get("covered")) > 0, "JaCoCo")


def tests():
    suite = unittest.defaultTestLoader.discover(str(ROOT))
    result = unittest.TextTestRunner().run(suite)
    ok = result.wasSuccessful() and not result.skipped and result.testsRun >= 29
    write("python-tests", dict(count=result.testsRun, passed=ok))
    require(ok, "Python tests")


def generate():
    gaps = read("gaps")
    keys = select(read("requirements"), read("inventory"), gaps)
    require(keys == KEYS, "unsupported selection")
    # Compact closed schema keeps the token budget available for the response.
    slots = {}
    for i, key in enumerate(keys):
        _, role, pre, action, _, rule, _ = RULES[key]
        options = ["account", "company"] if key == "BR-01" else [FIXTURES[i]]
        slots[f"S{i+1}"] = dict(type="string", enum=[
            f"{key} {role} {pre} {action} {option} {rule}" for option in options])
    schema = dict(type="object", properties=slots, required=list(slots), additionalProperties=False)
    prompt = ("Generate five access-control cases. Select the highest-risk allowed fixture per "
              "requirement. Fields: requirement role precondition action fixture oracle. Gaps: "
              + ", ".join(g["id"]+" "+g["status"] for g in gaps["scenarios"] if g["id"] in keys))
    result = Groq().generate(prompt, schema)
    metrics = {k: result[k] for k in ("calls", "tokens", "unknown_usage", "elapsed_ms")}
    cases, errors = [], []
    if result["status"] == "PASS":
        raw = [dict(zip(("requirement","role","precondition","action","data","rule"),
                        result["data"][slot].split(), strict=True), id=slot) for slot in slots]
        cases, errors = review(keys, raw)
    else:
        errors.append(dict(reason=result["reason"]))
    ok = not errors and len(cases) == len(KEYS)
    batch = dict(generation="GENERATED" if ok else "BLOCKED", application="NOT_RUN",
                 accepted=len(cases), **metrics)
    write("rejected", dict(batch, rejected=errors))
    write("scenarios", dict(batch, scenarios=cases))
    require(ok, "Groq generation")


def gate():
    coverage()
    records, excluded = inventory(TARGET)
    groups = Counter(t["group"] for t in records.values())
    require(not excluded and all(t["status"] == "pass" for t in records.values())
            and groups >= Counter(unit=487, integration=128, selenium=20), "JUnit")
    analyzed = read("inventory")["tests"]
    require(records.keys() == analyzed.keys() and all(
        row.items() <= analyzed[key].items() for key, row in records.items()), "stale inventory")
    requirements = read("requirements")
    gaps = read("gaps")
    require(len(requirements) >= 342 and set(requirements) == {g["id"] for g in gaps["scenarios"]},
            "requirements")
    py = read("python-tests")
    require(py["passed"] is True and py["count"] >= 29, "Python")
    report = read("results")
    execution = read("execution-results")
    require(report["gate"] == execution["status"] == "PASS"
            and report["run"] == execution["run_id"] and report["counts"]["PASS"] == len(KEYS)
            and report["executed"] == report["generated"] == len(KEYS)
            and report["requirements"] == gaps["counts"] and not report["missing"]
            and 1 <= report["calls"] <= 3 and report["known_tokens"] <= 2500 * report["calls"]
            and {r["requirement"] for r in execution["results"] if r["status"] == "PASS"} == set(KEYS),
            "AI Agent")
    require((TARGET / "site/quality-dashboard/index.html").stat().st_size
            and (REPORTS / "index.html").stat().st_size, "HTML")
    print("Quality Gate PASS", dict(groups), len(requirements), py["count"])


if __name__ == "__main__":
    {"coverage": coverage, "tests": tests, "generate": generate, "gate": gate}[sys.argv[1]]()
