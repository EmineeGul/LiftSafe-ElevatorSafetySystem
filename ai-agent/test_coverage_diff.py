import os
import sqlite3
from unittest.mock import patch
import unittest
from pathlib import Path
from tempfile import TemporaryDirectory
from xml.etree import ElementTree as ET

from coverage_diff import evaluate


class CoverageTests(unittest.TestCase):
    def setUp(self):
        temp = TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.db = sqlite3.connect(":memory:")
        self.addCleanup(self.db.close)
        self.root = Path(temp.name)
        self.src = self.root/"src/main/java/demo/A.java"
        self.src.parent.mkdir(parents=True)
        self.src.write_text("class A {\n int x = 1;\n int y = 2;\n}")
        self.tests = ["demo.ATest#first", "demo.ATest#second"]
        self.policy = dict(line_drop=1, branch_drop=1, changed_min=80, missing_tests_max=0)
        self.xml = ET.fromstring("""<report><package name="demo"><sourcefile name="A.java">
            <line nr="2" ci="1" mi="0"/><line nr="3" ci="1" mi="0"/></sourcefile></package>
            <counter type="LINE" covered="2" missed="0"/>
            <counter type="BRANCH" covered="2" missed="0"/></report>""")

    def assess(self, number, base, job="demo"):
        return evaluate(self.db, self.root/"target", self.xml, self.tests, job, number, base, self.policy)

    def test_gate_checks_build_and_regression(self):
        import ci
        target = self.root/"target"
        path = target/"site/jacoco"
        path.mkdir(parents=True)
        (path/"index.html").write_text("test")
        for name in ("unit", "integration", "selenium", "selenium-b"):
            ET.SubElement(self.xml, "sessioninfo", id=name)
            (target/f"jacoco-{name}.exec").write_bytes(b"fixture")
        (target/"jacoco.exec").write_bytes(b"fixture")
        ET.ElementTree(self.xml).write(path/"jacoco.xml")
        self.assess(1, 0)
        self.tests.pop()
        report = self.assess(2, 1)
        with patch.object(ci, "TARGET", target), patch.object(ci, "read", return_value=report), \
                patch.dict(os.environ, JOB_NAME="demo", BUILD_NUMBER="2", LIFTSAFE_BASELINE="1"), \
                patch("coverage_diff.limits", return_value=self.policy):
            with self.assertRaisesRegex(SystemExit, "coverage regression"):
                ci.coverage(check=True)
            self.policy["missing_tests_max"] = 1
            report.update(self.assess(2, 1))
            ci.coverage(check=True)
            with patch.dict(report, status="NO_BASELINE"):
                with self.assertRaisesRegex(SystemExit, "coverage regression"):
                    ci.coverage(check=True)
            with patch.dict(os.environ, BUILD_NUMBER="3"):
                with self.assertRaises(SystemExit):
                    ci.coverage(check=True)
            (target/"jacoco-selenium-b.exec").unlink()
            with self.assertRaisesRegex(SystemExit, "JaCoCo"):
                ci.coverage(check=True)

    def test_exact_success_only(self):
        self.assess(1, 0)
        for result in [self.assess(2, 1, "other"), self.assess(4, 3)]:
            self.assertEqual(result["status"], "NO_BASELINE")
            self.assertIsNone(result["changed"])
            self.assertFalse(result["findings"] or result["delta"])

    def test_changed_line_and_branch_regression(self):
        self.assess(1, 0)
        self.src.write_text("class A {\n int x = 1;\n int y = 3;\n}")
        self.xml.find(".//line[@nr='3']").attrib.update(ci="0", mi="1")
        for counter in self.xml.findall("counter"):
            counter.attrib.update(covered="1", missed="1")
        report = self.assess(2, 1)
        self.assertEqual(report["status"], "BLOCKED")
        self.assertEqual(report["delta"], {"LINE": -50, "BRANCH": -50})
        self.assertEqual(report["changed"], dict(covered=0, total=1, rate=0))
        self.assertIn([3], [f.get("lines") for f in report["findings"]])
        self.policy.update(line_drop=50, branch_drop=49, changed_min=0)
        self.assertEqual(self.assess(3, 1)["status"], "BLOCKED")
        self.policy["branch_drop"] = 50
        self.assertEqual(self.assess(4, 1)["status"], "PASS")

    def test_new_file_and_line_shift(self):
        self.assess(1, 0)
        self.src.write_text("// comment\n"+self.src.read_text())
        self.src.with_name("B.java").write_text("class B {}")
        self.xml.find("package").append(ET.fromstring(
            '<sourcefile name="B.java"><line nr="1" ci="0" mi="2"/></sourcefile>'))
        report = self.assess(2, 1)
        self.assertEqual(report["changed"]["total"], 1)
        self.assertTrue(report["findings"][0]["new"])
        self.assertEqual(report["status"], "BLOCKED")

    def test_deleted_and_unexecuted_tests_even_with_replacements(self):
        file = self.root/"src/test/java/demo/ATest.java"
        file.parent.mkdir(parents=True)
        file.write_text("class ATest { void first(){} void second(){} }")
        self.assess(1, 0)
        file.write_text("class ATest { void first(){} void third(){} void fourth(){} }")
        self.tests = ["demo.ATest#third", "demo.ATest#fourth"]
        for n in (2, 2, 3):
            report = self.assess(n, 1)
            self.assertEqual(report["status"], "BLOCKED")
            self.assertEqual([f["kind"] for f in report["findings"]], ["missing_test", "deleted_test"])
            self.assertIsNone(report["changed"]["rate"])
        self.assertEqual(self.db.execute("SELECT count(*) FROM coverage_findings").fetchone()[0], 2)

    def test_pdd090_only_for_pinned_full_until_next_success(self):
        import json
        from coverage_diff import fingerprint, snapshot
        now = snapshot(self.root/"target", self.xml, self.tests)
        old_tests = self.tests + ["demo.ATest#retired"]
        pin = dict(job="demo", reference=83, revision="old", previous=now["metrics"],
                   old_tests=fingerprint(sorted(old_tests)),
                   jacoco_86={k: dict(covered=2, missed=0) for k in ("LINE", "BRANCH")},
                   **{k: fingerprint(now[k]) for k in ("tests", "files", "test_hashes")})
        (self.root/"pdd090.json").write_text(json.dumps(pin))
        with patch("coverage_diff.ROOT", self.root), patch.dict(os.environ, GIT_COMMIT="old", LS_CI_MODE="FULL"):
            evaluate(self.db, self.root/"target", self.xml, old_tests, "demo", 83, 0, self.policy)
            self.assertEqual(self.assess(86, 83)["status"], "BLOCKED")
            original = self.src.read_bytes()
            self.src.write_bytes(original + b"\n// changed")
            self.assertEqual(self.assess(87, 83)["status"], "BLOCKED")
            self.src.write_bytes(original)
            with patch.dict(os.environ, LS_CI_MODE="FAST"):
                self.assertEqual(self.assess(87, 83)["status"], "BLOCKED")
            self.tests.pop()
            self.assertEqual(self.assess(88, 83)["status"], "BLOCKED")
            self.tests.append("demo.ATest#second")
            self.xml.find("counter").set("missed", "1")
            self.assertEqual(self.assess(89, 83)["status"], "BLOCKED")
            self.xml.find("counter").set("missed", "0")
            report = self.assess(90, 83)
            self.assertEqual(report["measurement_counters"], pin["jacoco_86"])
            self.assertEqual((report["status"], report["measurement_build"]), ("PASS", 86))
            self.tests.pop()
            self.assertEqual(self.assess(91, 90)["status"], "BLOCKED")
