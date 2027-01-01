import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import Mock

from analysis import analyze, suggest
from ci_scope import classify, fingerprint
from inventory import inventory


class AnalysisTests(unittest.TestCase):
    def test_xml(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            folder = root/"target/surefire-reports"
            folder.mkdir(parents=True)
            source = root/"src/test/java/ExampleTest.java"
            source.parent.mkdir(parents=True)
            source.touch()
            (folder/"TEST-A.xml").write_text("""<testsuite tests="3">
                <testcase classname="ExampleTest" name="check(int)[1]"/>
                <testcase classname="ExampleTest" name="check(int)[2]"><failure/></testcase>
                <testcase classname="OldIT" name="gone"/></testsuite>""")
            tests, excluded = inventory(root/"target")
            self.assertEqual((len(tests), len(excluded)), (2, 1))
            req = {"A": dict(methods=["ExampleTest.check"], expected="check")}
            self.assertEqual(analyze(req, tests)[0]["status"], "partial")
            tests["ExampleTest#check(int)[2]"]["status"] = "pass"
            self.assertEqual(analyze(req, tests)[0]["status"], "verified")
            req["A"]["executions"] = 3
            self.assertEqual(analyze(req, tests)[0]["status"], "partial")

    def test_indirect_and_missing(self):
        req = {"A": dict(methods=[], classes=["T"], expected="A"),
               "B": dict(methods=["T.other"], expected="B")}
        tests = {"x": dict(method="T.check", status="pass")}
        self.assertEqual({g["id"]: g["status"] for g in analyze(req, tests)},
                         {"A": "partial", "B": "missing"})

    def test_selection(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            code = root/"Jenkinsfile"
            code.write_text("one")
            baseline = "FULL " + fingerprint(root)
            (root/"README.md").write_text("docs")
            current = fingerprint(root)
            self.assertTrue(classify(["README.md", "docs/reports/088-C.md"], baseline, current))
            for paths in ([], [""], ["README.md", "Jenkinsfile"], ["docs/prompts/../app.md"],
                          ["docs/testing/04.md"], ["docs/reports/x.md\n"], ["docs/reports/x.md.exe"]):
                self.assertFalse(classify(paths, baseline, current))
            self.assertFalse(classify(["README.md"], "FAST", current))
            code.write_text("two")
            self.assertFalse(classify(["README.md"], baseline, fingerprint(root)))
            code.unlink()
            self.assertFalse(classify(["README.md"], baseline, fingerprint(root)))
        req = {k: dict(methods=[], expected=k) for k in
               ("PDD-041-K", "Bakim", "Denetim", "Ariza", "Yetki")}
        gaps = analyze(req, {}, ["src/Ariza.java"], ["Denetim"])
        self.assertEqual({g["id"] for g in gaps if g["selected"]},
                         {"PDD-041-K", "Denetim", "Ariza", "Yetki"})
        self.assertTrue(all(g["selected"] for g in analyze(req, {}, ["unknown"])))

    def test_no_raw_data(self):
        provider = Mock()
        gaps = analyze({"private": dict(methods=[], expected="Arıza private@example.org")}, {})
        suggest(provider, gaps)
        self.assertEqual(json.loads(provider.generate.call_args.args[0]),
                         [["fault", "P1", "missing", "workflow"]])
