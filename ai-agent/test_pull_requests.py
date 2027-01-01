import base64
import json
import os
from pathlib import Path
import sqlite3
import tempfile
import unittest
from unittest.mock import Mock, patch

import pull_requests as pr
from pull_requests import f, p


class Publication(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.addCleanup(self.db.close)
        root = Path(self.enterContext(tempfile.TemporaryDirectory()))
        self.enterContext(patch.dict(os.environ, clear=True, JOB_NAME="demo", BUILD_NUMBER="7",
            GIT_BRANCH="origin/main", GIT_COMMIT="a"*40, LS_CI_MODE="FULL",
            LIFTSAFE_GATE_PASSED="true", LS_PR_ENABLED="true", LS_PR_REPO="org/demo"))
        self.enterContext(patch.object(f, "TARGET", root/"backend/target"))
        for module in (p, f):
            self.enterContext(patch.object(module, "REPORTS", root))
        (root/"review").mkdir()
        self.file = root/"review/ReviewTest.java"
        source = p.render("junit", p.BODIES["junit"].replace("VALUE", "abcde"))
        self.file.write_bytes(source.encode())
        item = dict(status="accepted", accepted=1, generated=1, rejected=0, build=7, job="demo",
                    kind="junit", requirement="NFR-03", sha256=f.digest(source),
                    reason="baseline_pass_mutation_killed")
        (root/"proposals.json").write_text(json.dumps(item))
        (root/"scenarios.json").write_text('{"tokens":73,"unknown_usage":false}')
        p.history(self.db)
        self.db.execute("INSERT INTO proposals VALUES('demo',?,7,'junit','accepted','ok')",
                        (p.fingerprint("junit"),))
        self.head = {"object":{"sha":"a"*40}}
        self.api = Mock(side_effect=[self.head, {}, {}, {"number":8}])

    def run_pr(self):
        return pr.publish(self.db, self.api)

    def test_success_and_duplicate(self):
        self.assertEqual(self.run_pr(), "opened")
        self.assertEqual(self.run_pr(), "duplicate")
        self.assertEqual(self.api.call_count, 4)
        ref, put, pull = [c.args[3] for c in self.api.call_args_list[1:]]
        self.assertEqual(ref["ref"], "refs/heads/"+put["branch"])
        self.assertTrue(put["branch"].startswith("ai/missing-"))
        self.assertEqual(pull["base"], "main")
        self.assertIn("tokens 73", pull["body"])
        self.assertEqual(self.db.execute("SELECT url FROM agent_pr").fetchone()[0],
                         "https://github.com/org/demo/pull/8")

    def test_failure_no_replay(self):
        self.api.side_effect = [self.head, {}, {}, TimeoutError()]
        self.assertEqual(self.run_pr(), "failed")
        self.assertEqual(self.run_pr(), "duplicate")

    def test_same_revision_different_proposal(self):
        self.assertEqual(self.run_pr(), "opened")
        self.db.execute("UPDATE agent_pr SET fingerprint='another'")
        self.assertEqual(self.run_pr(), "duplicate")
        self.assertEqual(self.api.call_count, 4)

    def test_stale_main(self):
        self.api.side_effect = [{"object":{"sha":"b"*40}}]
        self.assertEqual(self.run_pr(), "failed")
        self.assertEqual(self.api.call_count, 1)

    def test_unauthorized(self):
        with patch.object(pr, "HTTPSConnection") as conn, patch.dict(os.environ, LS_PR_TOKEN="dummy"):
            conn.return_value.getresponse.return_value.status = 403
            self.assertEqual(pr.publish(self.db), "unauthorized")
            self.assertNotIn("dummy", str(self.db.execute("SELECT * FROM agent_pr").fetchall()))

    def test_loop_fast_and_gate(self):
        for env in [dict(GIT_BRANCH="origin/ai/missing-x"), dict(CHANGE_ID="1"),
                    dict(LS_CI_MODE="FAST"), dict(LS_PR_ENABLED="false")]:
            with patch.dict(os.environ, env):
                self.assertEqual(self.run_pr(), "disabled")
        os.environ["LIFTSAFE_GATE_PASSED"] = "false"
        self.assertEqual(self.run_pr(), "ineligible")
        self.api.assert_not_called()

    def test_tampering(self):
        self.file.write_text("assertTrue(true);")
        self.assertEqual(self.run_pr(), "ineligible")
        self.api.assert_not_called()

    def test_repair_only_fixture(self):
        os.environ["LIFTSAFE_GATE_PASSED"] = "false"
        (p.REPORTS/"repairs").mkdir()
        (p.REPORTS/"repairs/ReviewTest.java").write_text(f.BODY)
        row = dict(id="incident", category="TEST", repair_sha256=f.digest(f.BODY),
                   repair="REVIEW_ONLY", test=f.REPAIR_ID, repairable=True, action="restore_input",
                   changed_frames=[], passed_before=True, changed_test=True, retry_pass=False)
        f.remember(self.db, "demo", 7, [row], [])
        path = f.TARGET.parent/f.RELATIVE
        path.parent.mkdir(parents=True)
        raw = f.BODY.replace(f.GOOD, f.BAD).encode()
        path.write_bytes(raw)
        old = {"test_hashes":{f.RELATIVE:f.digest(f.BODY)}}
        self.enterContext(patch.object(f, "reference", return_value=old))
        self.enterContext(patch.object(f, "source_changed", return_value=False))
        for category in ("APPLICATION", "TEST"):
            report = dict(job="demo", build=7, baseline=6, gate="BLOCKED", tokens=25,
                          failures=[dict(row, category=category)])
            (p.REPORTS/"failures.json").write_text(json.dumps(report))
            if category == "APPLICATION":
                self.assertEqual(self.run_pr(), "ineligible")
                self.api.assert_not_called()
        evidence = p.REPORTS/"repairs/ReviewTest.java"
        evidence.write_text(f.BODY+" changed")
        self.assertEqual(self.run_pr(), "ineligible")
        evidence.write_text(f.BODY)
        self.api.side_effect = [self.head, dict(type="file", sha="blob", content=base64.b64encode(raw)),
                                {}, {}, {"number":9}]
        self.assertEqual(self.run_pr(), "opened")
        payload = self.api.call_args_list[3].args[3]
        self.assertTrue(payload["branch"].startswith("ai/repair-"))
        self.assertEqual(base64.b64decode(payload["content"]), f.BODY.encode())
