import json
import os
from pathlib import Path
import sqlite3
import tempfile
import unittest
from unittest.mock import patch
from xml.etree import ElementTree as ET

from agent import Blocked, Groq
import proposals as p


class ReviewTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.path = Path(temp.name)
        env = patch.dict(os.environ, JOB_NAME="fixture", BUILD_NUMBER="72", GROQ_API_KEY="dummy")
        env.start()
        self.addCleanup(env.stop)
        for key, value in [("REPORTS", self.path), ("ROOT", self.path/"agent"),
                           ("connect", lambda: sqlite3.connect(self.path/"memory.db"))]:
            mock = patch.object(p, key, value)
            mock.start()
            self.addCleanup(mock.stop)
        self.xml = self.path/"backend/target/site/jacoco/jacoco.xml"
        self.xml.parent.mkdir(parents=True)
        self.xml.write_text('<report><package><class name="com/liftsafe/service/DosyaBicimi">'
                            '<method name="temizAd" line="15"><counter type="BRANCH" missed="1"/>'
                            '</method><method name="dogrula" line="32"/></class></package></report>')
        self.gaps = dict(scenarios=[dict(id="DR-01", priority="P0", status="missing")])
        self.diff = dict(findings=[dict(kind="untested", subject="com/liftsafe/service/DosyaBicimi.java", lines=[20])])

    def test_risk_and_existing_test(self):
        def order():
            return [row["kind"] for row in p.candidates(self.gaps, self.diff, ET.parse(self.xml), self.path/"backend")]
        self.assertEqual(order(), ["junit", "mockito"])
        file = self.path/"backend/src/test/java/Existing.java"
        file.parent.mkdir(parents=True)
        file.write_text('assertEquals("a.abcde", DosyaBicimi.temizAd("a.abcde"));')
        self.assertEqual(order(), ["mockito"])
        with patch.dict(os.environ, JOB_NAME="LiftSafe-Panel"):
            self.assertNotIn("junitLongSuffix", order())  # No missed truncation line.
        body = p.BODIES["junitLongSuffix"].replace("VALUE", "abcdef")
        self.assertIn("repeat(255)", p.render("junitLongSuffix", body))
        with self.assertRaises(Blocked):
            p.render("junitLongSuffix", body.replace("255", "248"))

    def test_target_no_fallback(self):
        client = unittest.mock.Mock(calls=0)
        self.assertEqual(p.propose(client,self.gaps,self.diff,"FR-08")["status"], "skipped")
        client.generate.assert_not_called()
        client.generate.return_value = dict(status="PASS",data=dict(value="TEKNISYEN",expected="assertTrue"))
        self.assertEqual(p.propose(client,self.gaps,self.diff,"DR-01")["kind"], "mockito")

    def test_closed_code(self):
        good = p.BODIES["junit"].replace("VALUE", "abcde")
        for bad in ("assertTrue(true);", "System.exit(0);", good+" /* extra */",
                    good.replace("249", "250"), good.replace(";", ""), good + r"\u000a", " "):
            with self.assertRaises(Blocked):
                p.render("junit", bad)

    def test_mockito_closed_choices_and_retry(self):
        def transport(body, key):
            schema = json.loads(body)["response_format"]["json_schema"]["schema"]
            self.assertEqual(set(schema["required"]), {"value", "expected"})
            self.assertNotIn("body", schema["properties"])
            data = dict(value="TEKNISYEN", expected=next(answers))
            reply = dict(finish_reason="stop", message=dict(content=json.dumps(data)))
            return 200, json.dumps(dict(choices=[reply], usage=dict(total_tokens=400)))

        with patch.object(p, "candidates", return_value=[dict(kind="mockito")]):
            for used, options, expected in [
                    (1, ["assertFalse", "assertTrue"], "pending"),
                    (1, ["assertTrue();", "assertFalse"], "rejected"),
                    (2, ["assertFalse"], "rejected")]:
                answers = iter(options)
                client = Groq(transport)
                client.calls = used
                item = p.propose(client, self.gaps, self.diff)
                self.assertEqual((client.calls, item["status"]), (3, expected))
                if expected == "pending":
                    self.assertEqual(item["body"], p.BODIES["mockito"].replace("VALUE", "TEKNISYEN"))
                else:
                    self.assertNotIn("body", item)

    def test_budget_history_and_integrity(self):
        def transport(body, key):
            payload = json.loads(body)
            self.assertGreater(payload["max_completion_tokens"], 200)
            self.assertNotIn("fixture", payload["messages"][0]["content"])
            self.assertFalse(payload["response_format"]["json_schema"]["schema"]["additionalProperties"])
            reply = dict(finish_reason="stop", message=dict(content=json.dumps(dict(value="abcde", expected="249"))))
            return 200, json.dumps(dict(choices=[reply], usage=dict(total_tokens=400)))
        client = Groq(transport)
        client.calls = 2
        item = p.propose(client, self.gaps, self.diff)
        self.assertEqual((client.calls, item["status"]), (3, "pending"))
        (self.path/"proposal.tmp").write_text(json.dumps(item))
        with patch.object(p, "check"):
            result = p.verify()
        self.assertTrue(p.gate(result))
        self.assertEqual(p.propose(client, self.gaps, self.diff)["reason"], "call_budget")
        self.assertEqual(p.propose(client, dict(scenarios=[]), self.diff)["reason"], "no_unique_target")
        (self.path/"review/ReviewTest.java").write_text("modified")
        self.assertFalse(p.gate(result))

    def test_reject_survivor(self):
        body = p.BODIES["junit"].replace("VALUE", "abcde")
        (self.path/"proposal.tmp").write_text(json.dumps(dict(kind="junit", body=body, generated=1, status="pending")))
        with patch.object(p, "check", side_effect=Blocked("mutation_survived")):
            result = p.verify()
        self.assertEqual(result["reason"], "mutation_survived")
        self.assertFalse(p.gate(result))
        self.assertFalse((self.path/"review").exists())
