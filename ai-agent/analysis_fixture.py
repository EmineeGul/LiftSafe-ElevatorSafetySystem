"""Isolated inputs for generator and history unit tests. No execution claims."""
from collections import Counter
import json

from analysis import analyze
from generator import RULES
from inventory import catalog


def analysis_inputs(case):
    entries = catalog()
    requirements = {key: entries[key] for key in RULES}
    # An unmapped Python test supplies inventory without claiming Java coverage.
    tests = {case.id(): {"method": case.id()}}
    scenarios = analyze(requirements, tests)
    return {
        "requirements": requirements,
        "inventory": {"tests": tests, "counts": {"python": len(tests)}},
        "gaps": {"scenarios": scenarios, "counts": Counter(s["status"] for s in scenarios)},
    }


def write_inputs(case, folder):
    for name, data in analysis_inputs(case).items():
        (folder / f"{name}.json").write_text(json.dumps(data), encoding="utf8")
