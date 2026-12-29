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
    client = Groq()
    result = client.generate(prompt, schema)
    first_error = result.get("reason", "")
    metrics = {}
    invalid_output = (first_error.split(":")[:2] == ["http_400", "json_validate_failed"]
                      or first_error in {"invalid_json_or_schema", "enum", "fields", "type", "incomplete"})
    if invalid_output and 0 < client.calls < 3:
        # Keep the same budget and closed schema. Never echo rejected model output.
        elapsed = result["elapsed_ms"]
        client.retry = False
        choices = "\n".join(k + ": " + " | ".join(v["enum"]) for k, v in slots.items())
        result = client.generate("For each JSON field copy one complete allowed string verbatim. "
                                 "Prefer the highest-risk fixture. Alternatives separated by |.\n"
                                 + choices, schema)
        result["elapsed_ms"] += elapsed
        metrics["initial_error"] = first_error
    metrics.update({k: result[k] for k in ("calls", "tokens", "unknown_usage", "elapsed_ms")})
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
    if not ok:
        reason = errors[0]["reason"] if errors else "incomplete_generation"
        write("results", dict(gate="BLOCKED", reason=reason, **metrics))
        (REPORTS / "index.html").write_text("<h1>AI Agent BLOCKED</h1><p>Groq generation</p>", "utf8")
        raise SystemExit("BLOCKED: Groq generation " + reason)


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
    require((REPORTS / "results.json").is_file(), "incomplete agent")
    report = read("results")
    require(report.get("gate") != "BLOCKED" and (REPORTS / "execution-results.json").is_file(),
            "AI Agent " + report.get("reason", "incomplete execution"))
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
