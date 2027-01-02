"""Windows CI entry points. Only generate needs a model credential."""
from collections import Counter
import json
import os
import sys
import shutil
import time
import unittest
from xml.etree import ElementTree as ET

import deployment
import coverage_diff
import failures
import proposals
from agent import Groq, ROOT
from generator import REPORTS, RULES, LIVE, select, review
from inventory import inventory
from reporting import read
from runner import KEYS, validate_batch

TARGET = ROOT.parent / "backend/target"
PYTHON_MIN = 82


def require(ok, reason):
    if not ok:
        raise SystemExit("BLOCKED: " + reason)


def write(name, value):
    (REPORTS / (name + ".json")).write_text(json.dumps(value, indent=2), "utf8")


def coverage(*, check=False):
    path = TARGET / "site/jacoco"
    root = ET.parse(path / "jacoco.xml").getroot()
    require((path / "index.html").stat().st_size and {s.get("id") for s in root.findall("sessioninfo")} == {"unit", "integration", "selenium", "selenium-b"}
            and all((TARGET / f"jacoco{suffix}.exec").is_file() and (TARGET / f"jacoco{suffix}.exec").stat().st_size
                    for suffix in ("-unit", "-integration", "-selenium", "-selenium-b", ""))
            and all(int(root.find(f"counter[@type='{kind}']").get("covered")) > 0
                    for kind in ("LINE", "BRANCH")), "JaCoCo")
    if check:
        diff = read("coverage-diff")
        require(diff["job"] == os.environ["JOB_NAME"]
                and diff["build"] == int(os.environ["BUILD_NUMBER"])
                and (diff["reference"] or 0) == int(os.environ["LIFTSAFE_BASELINE"])
                and diff["limits"] == coverage_diff.limits()
                and diff["current"] == coverage_diff.metrics(root)
                and (diff["reference"] or diff["job"] != "LiftSafe-CI-CD")
                and (diff["status"] == "PASS" if diff["reference"] else diff["status"] == "NO_BASELINE")
                and not any(f["critical"] for f in diff["findings"]), "coverage regression")
    else:
        diff = coverage_diff.run(TARGET, root)
        write("coverage-diff", diff)
        # Keep coverage visible even if later agent stages fail.
        payload = json.dumps(dict(coverageOnly=True, coverage=diff, requirements={}, results=[], counts={}))
        page = (ROOT/"dashboard.html").read_text("utf8").replace("__REPORT__", payload.replace("<", r"\u003c"))
        (REPORTS/"index.html").write_text(page, "utf8")


def tests():
    suite = unittest.defaultTestLoader.discover(str(ROOT))
    result = unittest.TextTestRunner().run(suite)
    ok = result.wasSuccessful() and not result.skipped and result.testsRun >= PYTHON_MIN
    write("python-tests", dict(count=result.testsRun, passed=ok))
    require(ok, "Python tests")


def generate(review_tests=False):
    gaps = read("gaps")
    keys = select(read("requirements"), read("inventory"), gaps, live=True)
    require(len(keys) >= 5, "insufficient supported gaps")
    info = {g["id"]: g for g in gaps["scenarios"]}
    options = {}
    rows = []
    for key in keys:
        g = info[key]
        require(g["priority"] in ("P0", "P1", "P2") and g["status"] in ("partial", "missing", "verified"),
                "invalid risk metadata")
        rule = RULES[key][5]
        for fixture in LIVE[key]:
            options[rule if len(LIVE[key]) == 1 else rule + "/" + fixture] = (key, fixture)
        rows.append(f"{rule} {g['priority']} {g['status']}"
                    + (" changed" if g["impacted"] else "")
                    + (" failing" if g["nonpassing"] else "")
                    + (" required" if g.get("regression") else ""))
    slots = {f"S{i}": dict(type="string", enum=list(options)) for i in range(1, 6)}
    schema = dict(type="object", additionalProperties=False, required=list(slots), properties=slots)
    prompt = ("Choose 5 distinct rules, one allowed string per slot. "
              "Include ALL required rules, then prioritize changed modules, failures, P0 over P1 over P2, "
              "missing over partial. Diversify risks.\n" + "\n".join(rows))
    client = Groq()
    started_at = time.monotonic()
    metrics = {}
    elapsed = 0
    pinned = {k for k in keys if info[k].get("regression")}
    for attempt in range(2):
        result = client.generate(prompt, schema)
        elapsed += result["elapsed_ms"]
        cases, errors = [], []
        if result["status"] == "PASS":
            chosen = [options[result["data"][slot]] for slot in slots]
            selected = [k for k, _ in chosen]
            if len(selected) == len(set(selected)) == 5 and pinned <= set(selected):
                raw = []
                for i, (key, fixture) in enumerate(chosen, 1):
                    _, role, pre, action, _, rule, _ = RULES[key]
                    raw.append(dict(id=f"S{i}", requirement=key, role=role, precondition=pre,
                                    action=action, data=fixture, rule=rule))
                cases, errors = review(selected, raw)
                break
            reason = "invalid_selection"
        else:
            reason = result["reason"]
        errors.append(dict(reason=reason))
        if (attempt or not 0 < client.calls < 3 or
                (reason not in {"invalid_selection", "invalid_json_or_schema", "enum", "fields", "type", "incomplete"}
                 and not reason.startswith("http_400:json_validate_failed"))):
            break
        metrics["initial_error"] = reason
        client.retry = False
        prompt += "\nReturn exactly five. Never repeat a rule even with a different fixture."
    metrics.update({k: result[k] for k in ("calls", "tokens", "unknown_usage")}, elapsed_ms=elapsed)
    ok = not errors and len(cases) == len(KEYS)
    if ok and review_tests:
        item = proposals.propose(client, gaps, read("coverage-diff"))
        (REPORTS/"proposal.tmp").write_text(json.dumps(item), "utf8")
        metrics.update(calls=client.calls, tokens=client.tokens, unknown_usage=client.unknown,
                       elapsed_ms=round((time.monotonic()-started_at)*1000))
    batch = dict(generation="GENERATED" if ok else "BLOCKED", application="NOT_RUN",
                 accepted=len(cases), **metrics)
    write("rejected", dict(batch, rejected=errors))
    write("scenarios", dict(batch, scenarios=cases))
    if not ok:
        reason = errors[0]["reason"] if errors else "incomplete_generation"
        write("results", dict(gate="BLOCKED", reason=reason, **metrics))
        if not (REPORTS / "coverage-diff.json").exists():
            (REPORTS / "index.html").write_text("<h1>AI Agent BLOCKED</h1><p>Groq generation</p>", "utf8")
        raise SystemExit("BLOCKED: Groq generation " + reason)


def collect():
    for group, session in (("A", "selenium"), ("B", "selenium-b")):
        worker = TARGET / f"worker-{group}/target"
        for pattern in ("surefire-reports/TEST-*.xml", "failure-screens/*.screen", f"jacoco-{session}.exec"):
            for src in worker.glob(pattern):
                dest = TARGET / src.relative_to(worker)
                require(not dest.exists(), "duplicate shard output")
                dest.parent.mkdir(exist_ok=True)
                shutil.copyfile(src, dest)
        if (worker/"e2e-vite.log").exists():
            shutil.copyfile(worker/"e2e-vite.log", TARGET/f"e2e-vite-{group}.log")


def fast():
    require(os.environ.get("LS_CI_MODE") == "FAST", "mode")
    for session in ("unit", "integration", "selenium", "selenium-b"):
        path = TARGET / f"jacoco-{session}.exec"
        require(path.is_file() and path.stat().st_size, "missing " + session)
    require(not any(issues for _, issues in failures.records(TARGET)), "Failed or flaky JUnit case")
    records, excluded = inventory(TARGET)
    counts = Counter(t["group"] for t in records.values())
    plan = json.loads((ROOT/"selenium.json").read_text("utf8"))
    expected = {f"{cls}.{method}" for group in plan.values()
                for cls, methods in group.items() for method in methods}
    actual = {t["method"] for t in records.values() if t["group"] == "selenium"}
    require(not excluded and all(t["status"] == "pass" for t in records.values())
            and counts >= Counter(unit=310, integration=103)
            and 19 <= len(expected) <= 20 and actual == expected
            and counts["selenium"] == len(expected), "FAST selection")
    py = read("python-tests")
    require(py["passed"] is True and py["count"] >= PYTHON_MIN, "Python")
    gaps = read("gaps")["scenarios"]
    require(gaps and all(g["selected"] for g in gaps if g["mandatory"]), "analysis")
    write("fast", dict(status="PASS", counts=dict(counts), python=py["count"],
                       selected=[g["id"] for g in gaps if g["selected"]], deploy=False))


def gate():
    require(os.environ.get("LS_CI_MODE", "FULL") == "FULL", "FULL only")
    require(not any(issues for _, issues in failures.records(TARGET)), "Failed or flaky JUnit case")
    coverage(check=True)
    records, excluded = inventory(TARGET)
    groups = Counter(t["group"] for t in records.values())
    require(not excluded and all(t["status"] == "pass" for t in records.values())
            and groups >= Counter(unit=311, integration=103, selenium=50), "JUnit")
    analyzed = read("inventory")["tests"]
    require(records.keys() == analyzed.keys() and all(
        row.items() <= analyzed[key].items() for key, row in records.items()), "stale inventory")
    requirements = read("requirements")
    gaps = read("gaps")
    require(len(requirements) >= 376 and set(requirements) == {g["id"] for g in gaps["scenarios"]},
            "requirements")
    py = read("python-tests")
    require(py["passed"] is True and py["count"] >= PYTHON_MIN, "Python")
    require((REPORTS / "results.json").is_file(), "incomplete agent")
    report = read("results")
    require(report.get("gate") != "BLOCKED" and (REPORTS / "execution-results.json").is_file(),
            "AI Agent " + report.get("reason", "incomplete execution"))
    if os.getenv("REVIEW_TESTS", "").lower() == "true":
        item = read("proposals")
        require(item == report.get("proposal") and proposals.gate(item), "test review")
    execution = read("execution-results")
    keys = validate_batch(read("scenarios")["scenarios"], select(requirements, read("inventory"), gaps, live=True), gaps)
    require(report["gate"] == execution["status"] == "PASS"
            and report["run"] == execution["run_id"] and report["counts"]["PASS"] == len(KEYS)
            and report["executed"] == report["generated"] == len(KEYS)
            and report["requirements"] == gaps["counts"] and not report["missing"]
            and 1 <= report["calls"] <= 3 and report["known_tokens"] <= 2500 * report["calls"]
            and len(execution["results"]) == len(keys)
            and [(r["id"], r["requirement"]) for r in execution["results"] if r["status"] == "PASS"]
            == [(f"S{i}", k) for i, k in enumerate(keys, 1)],
            "AI Agent")
    require((TARGET / "site/quality-dashboard/index.html").stat().st_size
            and (REPORTS / "index.html").stat().st_size, "HTML")
    release = deployment.identity()
    archive, _ = deployment.package(ROOT.parent, release, REPORTS/"releases")
    write("quality-gate", dict(release, status="PASS", archive=deployment.sha(archive.read_bytes())))
    print("Quality Gate PASS", dict(groups), len(requirements), py["count"])


if __name__ == "__main__":
    enabled = os.getenv("REVIEW_TESTS", "").lower() == "true"
    {"fast": fast, "collect": collect, "coverage": coverage, "tests": tests, "generate": lambda: generate(enabled),
     "deploy": deployment.run, "deployFallback": lambda: deployment.run(fallback=True),
     "diagnose": failures.analyze, "advise": failures.advise, "repair": failures.repair,
     "verify": proposals.verify, "gate": gate}[sys.argv[1]]()
