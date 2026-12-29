import json
import unittest
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest.mock import Mock, patch

from agent import Groq, Blocked
from generator import RULES, SCHEMA, FIELDS, REPORTS, complete, generate, review, select, prompt


class GeneratorTests(unittest.TestCase):
    @patch.dict("os.environ", GROQ_API_KEY="dummy")
    def test_completion(self):
        def respond(body, key):
            payload = json.loads(body)
            self.assertGreater(payload["max_completion_tokens"], 300)
            slots = payload["response_format"]["json_schema"]["schema"]["properties"]
            self.assertEqual(list(slots), ["S2", "S4"])
            data = {slot: {f: spec["enum"][0] for f, spec in obj["properties"].items()}
                    for slot, obj in slots.items()}
            self.assertEqual([v["rule"] for v in data.values()], ["jwt", "active"])
            return 200, json.dumps(dict(usage=dict(total_tokens=400), choices=[
                dict(finish_reason="stop", message=dict(content=json.dumps(data)))]))

        for reply, expected in ((respond, 5), (TimeoutError(), 3)):
            with TemporaryDirectory() as temp:
                folder = Path(temp)
                for file in ("requirements.json", "inventory.json", "gaps.json", "067-E-attempt1.json"):
                    (folder/file).write_bytes((REPORTS/file).read_bytes())
                archive = REPORTS/"067-E-attempt2.json"
                source = archive if archive.exists() else REPORTS/"scenarios.json"
                old = json.loads(source.read_text())["scenarios"]
                for name in ("scenarios", "rejected"):
                    (folder/(name+".json")).write_text(json.dumps(dict(
                        scenarios=old, rejected=[], calls=1, tokens=524, unknown_usage=0)))
                mock = Mock(side_effect=reply)
                result = complete(folder, mock)
                self.assertEqual((result["accepted"], result["calls"]), (expected, 3))
                saved = json.loads((folder/"scenarios.json").read_text())["scenarios"]
                self.assertTrue(all(item in saved for item in old))
                with self.assertRaises(Blocked):
                    complete(folder, mock)
                mock.assert_called_once()

    def setUp(self):
        self.case = dict(id="S1", requirement="DR-01", role="admin", precondition="own",
                         action="create", data="tech", rule="links")

    def test_local_oracle(self):
        good, bad = review(["DR-01"], [self.case, dict(self.case, data="auditor")])
        self.assertEqual(good[0]["expected"], RULES["DR-01"][-1])
        self.assertEqual(bad[0]["reason"], "duplicate")

    def test_rejections(self):
        for rule, reason in (("jwt", "rule_override"), ("unknown", "enum")):
            _, rejected = review(["DR-01"], [dict(self.case, rule=rule)])
            self.assertEqual(rejected[0]["reason"], reason)
        for change in (dict(expected="ok"), dict(action="https://invalid.invalid"),
                       dict(data="SELECT 1"), dict(data="cmd.exe"), dict(rule="override"),
                       dict(id="S2"), dict(role="user"), dict(requirement="X"), dict(data=1)):
            good, bad = review(["DR-01"], [dict(self.case, **change)])
            self.assertFalse(good)
            self.assertTrue(bad)
            self.assertNotIn("cmd.exe", json.dumps(bad))

    def test_selection(self):
        req = {k: dict(expected=v[0]) for k, v in RULES.items()}
        tests = dict(tests={"unmapped": {}}, counts={"unit": 1})
        gaps = dict(scenarios=[dict(id=k, selected=True, priority="P0", status="partial",
                                    impacted=False, evidence=[], indirect=[], nonpassing=[])
                               for k in RULES])
        gaps["scenarios"][0]["status"] = "verified"
        keys = select(req, tests, gaps)
        self.assertNotIn("DR-01", keys)
        self.assertNotIn("unmapped", prompt(keys))
        req[keys[0]]["expected"] = "changed"
        with self.assertRaises(Blocked):
            select(req, tests, gaps)

    @patch.dict("os.environ", GROQ_API_KEY="dummy")
    def test_http_error_redaction(self):
        result = Groq(Mock(return_value=(400, "private")), retry=False).generate("x", SCHEMA)
        self.assertEqual(result["reason"], "http_400")
        self.assertNotIn("private", json.dumps(result))

    @patch.dict("os.environ", GROQ_API_KEY="dummy")
    def test_offline_pipeline(self):
        def fake(body, key):
            rows = json.loads(body)["messages"][0]["content"].splitlines()[2:]
            cases = [dict(zip(FIELDS, row.split(), strict=True)) for row in rows]
            for item in cases:
                item["data"] = item["data"].split("|")[0]
                item["rule"] = item["rule"].removeprefix("rule=")
            message = dict(content=json.dumps(dict(cases=cases)))
            return 200, json.dumps(dict(usage=dict(total_tokens=500),
                choices=[dict(finish_reason="stop", message=message)]))

        with TemporaryDirectory() as temp:
            folder = Path(temp)
            for name in ("requirements.json", "inventory.json", "gaps.json"):
                (folder/name).write_bytes((REPORTS/name).read_bytes())
            summary = generate(Groq(fake), folder)
            self.assertEqual(summary["accepted"], 5)
            self.assertEqual(summary["application"], "NOT_RUN")
            self.assertEqual(json.loads((folder/"rejected.json").read_text())["rejected"], [])

    @patch.dict("os.environ", GROQ_API_KEY="dummy")
    def test_batch_budget(self):
        transport = Mock(return_value=(429, ""))
        result = Groq(transport, retry=False).generate(prompt(list(RULES)[:5]), SCHEMA)
        self.assertEqual(result["reason"], "quota")
        body = json.loads(transport.call_args.args[0])
        self.assertTrue(body["response_format"]["json_schema"]["strict"])
        self.assertGreater(body["max_completion_tokens"], 500)
        transport.assert_called_once()
