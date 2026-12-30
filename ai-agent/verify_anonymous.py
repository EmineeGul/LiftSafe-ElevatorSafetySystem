"""Offline replay of accepted D3 answers through the existing Docker worker."""
import json
import shutil

from anonymous_review import RETRY, rejection
from agent import Blocked
import failures
import review_box
from test_failures import FailureTests


def verify():
    java, _ = map(json.loads, (RETRY / "usage.jsonl").read_text().splitlines())
    data = java["accepted"]
    if java["status"] != "PASS" or rejection("java", data):
        raise Blocked("invalid_statement")
    source = """package com.liftsafe.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
class ReviewTest {
    static String clean(String input) { return DosyaBicimi.temizAd(input); }
    @org.junit.jupiter.api.Test void boundary() {
        """ + data["statement"] + """
    }
}
"""
    review_box.check("junit", source)
    (RETRY / "review").mkdir(exist_ok=True)
    (RETRY / "review/ReviewTest.java").write_text(source, "utf8")
    print("Java PASS / ASSERTION")

    answer = json.loads((RETRY / "repair-retry.json").read_text())
    choice = answer["selection"]
    if (answer["status"] != "PASS" or choice["stem"] != "300"
            or rejection("repair", dict(choice, stem=int(choice["stem"])))):
        raise Blocked("invalid_repair")
    fixture = FailureTests()
    try:
        fixture.setUp()
        original = fixture.prepare_evidence()
        report = failures.read_current()
        row, = report["failures"]
        if row["category"] != "TEST" or not row["repairable"]:
            raise Blocked("unsafe_repair")
        row["action"] = choice["action"]
        failures.publish(report)
        failures.repair()
        report = failures.read_current()
        if (report["failures"][0].get("repair") != "REVIEW_ONLY"
                or report["gate"] != "BLOCKED" or failures.BAD not in original.read_text("utf8")):
            raise Blocked("repair_not_verified")
        (RETRY / "repairs").mkdir(exist_ok=True)
        shutil.copyfile(fixture.report / "repairs/ReviewTest.java", RETRY / "repairs/ReviewTest.java")
        print("Repair ASSERTION / PASS / ASSERTION, REVIEW_ONLY, gate BLOCKED")
    finally:
        fixture.doCleanups()


if __name__ == "__main__":
    verify()
