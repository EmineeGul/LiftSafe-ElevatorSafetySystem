from contextlib import closing
import json
import os
from pathlib import Path
import sqlite3
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch
import zlib

import failures as f
from agent import Blocked, Groq


class FailureTests(unittest.TestCase):
    def setUp(self):
        temp = TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        base = Path(temp.name)
        self.target = base/"target"
        self.xml = self.target/"surefire-reports/TEST-demo.xml"
        self.xml.parent.mkdir(parents=True)
        self.report = base/"reports"
        self.report.mkdir()
        self.db = base/"history.sqlite"
        for ctx in (patch.dict(os.environ, JOB_NAME="demo", BUILD_NUMBER="2", LIFTSAFE_BASELINE="1",
                               GROQ_API_KEY="dummy"),
                    patch.object(f,"TARGET",self.target), patch.object(f,"REPORTS",self.report),
                    patch.object(f,"connect",lambda: sqlite3.connect(self.db))):
            ctx.start()
            self.addCleanup(ctx.stop)
        (self.report/"changes.txt").write_text("backend/src/main/java/com/liftsafe/service/Service.java")

    def test_evidence(self):
        app = self.target.parent/"src/main/java/com/liftsafe/service/Service.java"
        app.parent.mkdir(parents=True)
        app.touch()
        (self.target/"failure-screens").mkdir()
        (self.target/"failure-screens/com.liftsafe.e2e.PageE2E.page.screen").write_text("UNIFORM")
        (self.target/"application.log").write_text("com.liftsafe.e2e.PageE2E.page BindException PRIVATE")
        self.xml.write_text("""<testsuite>
        <testcase classname="com.liftsafe.A" name="run"><error type="NullPointerException">
        at com.liftsafe.service.Service.run(Service.java:24)</error></testcase>
        <testcase classname="com.liftsafe.A" name="mock"><error type="InvalidUseOfMatchersException"/></testcase>
        <testcase classname="com.liftsafe.e2e.PageE2E" name="page"><error type="TimeoutException"/></testcase>
        <testcase classname="com.liftsafe.integration.DataIT" name="retry"><flakyFailure/></testcase>
        <testcase classname="com.liftsafe.A" name="value"><failure type="AssertionError">PRIVATE</failure></testcase>
        </testsuite>""")
        f.analyze()
        report = f.read_current()
        rows = report["failures"]
        self.assertEqual([r["category"] for r in rows], ["APPLICATION","TEST","ENVIRONMENT","FLAKY","UNKNOWN"])
        self.assertEqual(rows[2]["screen"],"UNIFORM")
        self.assertEqual(rows[3]["group"],"integration")
        self.assertTrue(rows[0]["changed_frames"])
        self.assertIsNone(report["baseline"])
        self.assertNotIn("PRIVATE", json.dumps(report))
        rows[0]["action"] = "restore_input"
        f.publish(report)
        f.repair()
        self.assertEqual(f.read_current()["failures"][0]["repair"],"unsupported_repair")
        self.assertFalse((self.report/"repairs").exists())

    def test_lifecycle(self):
        with sqlite3.connect(":memory:") as db:
            row = dict(id="id",category="TEST",test="T")
            for n in (1,1,2):
                f.remember(db,"demo",n,[row],set())
            self.assertEqual((row["state"],row["hits"]),("KNOWN",2))
            f.remember(db,"demo",3,[],{"id"})
            f.remember(db,"demo",4,[row],set())
            self.assertEqual((row["state"],row["hits"]),("REOPENED",3))

    def test_repair_guard(self):
        for changed in ("", "@Disabled\n"+f.BODY, f.BODY.replace("assertEquals","assertNotEquals"),
                        f.BODY.replace("251","25"), f.BODY.replace("assertEquals", "assumeTrue")):
            with self.assertRaises(Blocked):
                f.restoration(changed.replace(f.GOOD,f.BAD), f.digest(f.BODY))

    def prepare_evidence(self):
        original = (f.ROOT.parent/"backend"/f.RELATIVE).read_text("utf-8-sig")
        source = self.target.parent/f.RELATIVE
        source.parent.mkdir(parents=True)
        source.write_text(original.replace(f.GOOD,f.BAD),"utf8")
        cls, method = f.REPAIR_ID.split("#")
        self.xml.write_text(f'<testsuite><testcase classname="{cls}" name="{method}"><failure '
                            'type="AssertionFailedError">PRIVATE</failure></testcase></testsuite>')
        path = "com/liftsafe/service/DosyaBicimi.java"
        app = self.target.parent/"src/main/java"/path
        app.parent.mkdir(parents=True)
        app.write_bytes((f.ROOT.parent/"backend/src/main/java"/path).read_bytes())
        hashes = [f.digest(line.strip())[:32] for line in app.read_text("utf-8-sig").splitlines()]
        old = dict(tests=[f.REPAIR_ID],test_hashes={f.RELATIVE:f.digest(original)},files={path:hashes})
        with closing(sqlite3.connect(self.db)) as db, db:
            db.execute("CREATE TABLE coverage_snapshots(job,build,payload)")
            db.execute("INSERT INTO coverage_snapshots VALUES('demo',1,?)",(zlib.compress(json.dumps(old).encode()),))
        f.analyze()
        return source

    def prepare(self):
        source = self.prepare_evidence()
        def transport(body, key):
            self.assertNotIn(b"PRIVATE",body)
            self.assertNotIn(b"DosyaBicimi",body)
            reply = dict(finish_reason="stop", message=dict(content='{"TEST":"restore_input"}'))
            return 200,json.dumps(dict(usage=dict(total_tokens=200),choices=[reply]))
        with patch.object(f,"Groq",return_value=Groq(transport,retry=False)):
            f.advise()
        return source

    def test_application_change_blocks_repair(self):
        self.prepare()
        app = self.target.parent/"src/main/java/com/liftsafe/service/DosyaBicimi.java"
        app.write_text("changed")
        with patch.object(f,"check") as check:
            f.repair()
            check.assert_not_called()
        self.assertEqual(f.read_current()["failures"][0]["repair"],"application_not_verified")

    def test_review_never_flips_gate(self):
        source = self.prepare()
        with patch.object(f,"check") as check:
            f.repair()
            check.assert_called_once()
        self.assertIn(f.BAD,source.read_text("utf8"))
        self.assertEqual(f.read_current()["gate"],"BLOCKED")
        self.assertEqual(f.read_current()["failures"][0]["repair"],"REVIEW_ONLY")
        with self.assertRaises(FileExistsError):
            f.advise()
