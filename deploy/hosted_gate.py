"""Offline PR evidence checks. The live release gate remains in Jenkins."""
from collections import Counter
import json
import os
from pathlib import Path
import sys
from tempfile import TemporaryDirectory
from xml.etree import ElementTree as ET

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "ai-agent"))
import ci


def validate(target, python):
    records, excluded = ci.inventory(target)
    counts = Counter(row["group"] for row in records.values())
    ci.require(not excluded and counts >= Counter(unit=311, integration=103, selenium=50),
               "incomplete JUnit inventory")
    ci.require(all(row["status"] == "pass" for row in records.values())
               and not any(issues for _, issues in ci.failures.records(target)),
               "failed, skipped or flaky JUnit test")
    ci.require(python["passed"] is True and python["count"] >= max(82, ci.PYTHON_MIN),
               "incomplete AI infrastructure suite")
    site = target / "site/jacoco"
    root = ET.parse(site / "jacoco.xml").getroot()
    ci.require((site / "index.html").stat().st_size > 0 and
               {s.get("id") for s in root.findall("sessioninfo")} ==
               {"unit", "integration", "selenium", "selenium-b"} and
               all((target / f"jacoco{suffix}.exec").stat().st_size > 0
                   for suffix in ("", "-unit", "-integration", "-selenium", "-selenium-b")),
               "missing JaCoCo data")
    metrics = ci.coverage_diff.metrics(root)
    ci.require(all(value and 0 < value <= 100 for value in metrics.values()),
               "empty JaCoCo coverage")
    return (f"JUnit {sum(counts.values())} {dict(counts)}, Python {python['count']}, "
            f"JaCoCo line {metrics['LINE']:.2f}%, branch {metrics['BRANCH']:.2f}%")


if __name__ == "__main__":
    ci.require(not os.getenv("GROQ_API_KEY") and not os.getenv("LIFTSAFE_DEPLOY_CONFIG"),
               "unexpected credentials")
    with TemporaryDirectory() as folder:
        ci.REPORTS = Path(folder)
        ci.tests()
        evidence = json.loads((ci.REPORTS / "python-tests.json").read_text("utf8"))
        result = validate(ci.TARGET, evidence)
    print(result)
    if os.getenv("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf8") as summary:
            print(result, file=summary)
