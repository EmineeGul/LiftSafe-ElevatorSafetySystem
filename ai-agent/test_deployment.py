"""Offline protocol and gate tests only. No credentials, controller, or database."""
import json
import os
from pathlib import Path
import tempfile
import unittest
from unittest.mock import Mock, patch
import zipfile

import deployment as d


class ReleaseTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.reports = self.root/"reports"
        self.reports.mkdir()
        for item in (patch.object(d,"PROJECT",self.root), patch.object(d,"REPORTS",self.reports),
                     patch.dict(os.environ,LS_CI_MODE="FULL",JOB_NAME="local",BUILD_NUMBER="7",GIT_COMMIT="b"*40,
                                LIFTSAFE_DEPLOY_ENABLED="false",LIFTSAFE_GATE_PASSED="true")):
            item.start()
            self.addCleanup(item.stop)
        self.release = d.identity()
        (self.reports/"quality-gate.json").write_text(json.dumps(dict(self.release,status="PASS")))
        target = self.root/"backend/target"
        target.mkdir(parents=True)
        with zipfile.ZipFile(target/"liftsafe-test.jar","w") as archive:
            archive.writestr("BOOT-INF/classes/db/migration/V1__sample.sql","")
            archive.writestr("BOOT-INF/classes/application.properties","")
        self.dist = self.root/"frontend/dist"
        (self.dist/"assets").mkdir(parents=True)
        (self.dist/"index.html").write_text('<div id="kok"></div><script src="/assets/main.js"></script>')
        (self.dist/"assets/main.js").write_text("test")
        self.previous = dict(commit="a"*40,version="6-"+"a"*12,index="c"*64,backend="d"*64)

    def test_missing_target_never_connects(self):
        for mode in ("FAST", "DOCS"):
            with patch.dict(os.environ, LS_CI_MODE=mode):
                for fallback in (False, True):
                    with self.assertRaisesRegex(d.Stop, "full_only"):
                        d.run(fallback)
        path, _ = d.package(self.root,self.release,self.reports/"releases")
        (self.reports/"quality-gate.json").write_text(json.dumps(
            dict(self.release,status="PASS",archive=d.sha(path.read_bytes()))))
        with patch.object(d,"Controller") as controller, self.assertRaises(SystemExit) as stop:
            d.run()
        self.assertEqual(stop.exception.code,3)
        controller.assert_not_called()
        result = json.loads((self.reports/"deployment.json").read_text())
        self.assertEqual(result["status"],"BLOCKED")
        self.assertEqual(result["checks"],{})
        with zipfile.ZipFile(next((self.reports/"releases").glob("*.zip"))) as archive:
            self.assertEqual(json.loads(archive.read("frontend/release.json"))["commit"],"b"*40)
            self.assertIn("backend/liftsafe.jar",archive.namelist())

    def test_failed_and_blocked_reports_stop_before_packaging(self):
        from collections import Counter
        from reporting import quality_gate

        for status in ("FAIL", "BLOCKED"):
            with self.subTest(status=status):
                gate = quality_gate(["S1"], [{"status": status}], Counter([status]), [],
                                    dict(generation="GENERATED"), dict(status=status), [])
                self.assertEqual(gate, status)
                (self.reports/"quality-gate.json").write_text(json.dumps(dict(self.release, status=gate)))
                with patch.object(d, "package") as package, patch.object(d, "Controller") as controller:
                    with self.assertRaises(SystemExit):
                        d.run()
                    package.assert_not_called()
                    controller.assert_not_called()
                result = json.loads((self.reports/"deployment.json").read_text())
                self.assertEqual(result["reason"], "gate_mismatch")

    def test_gate_and_stale_build(self):
        for name, value in (("LIFTSAFE_GATE_PASSED","false"),("BUILD_NUMBER","8")):
            with patch.dict(os.environ,{name:value}), patch.object(d,"package") as package, self.assertRaises(SystemExit):
                d.run()
            package.assert_not_called()

    def test_local_api_and_unsafe_origins_rejected(self):
        (self.dist/"assets/main.js").write_text("http://localhost:8085")
        with self.assertRaisesRegex(d.Stop,"local_api"):
            d.package(self.root,self.release,self.reports)
        for url in ("http://host","https://user@host","https://host/path","https://host/?secret"):
            with self.assertRaises(d.Stop):
                d.origin(url)

    def prepare(self):
        self.path, self.manifest = d.package(self.root,self.release,self.reports)
        self.report = dict(archive=d.sha(self.path.read_bytes()),checks={},status="BLOCKED")
        self.controller = Mock()
        self.plan = dict(active=self.previous,validatedMigrations=self.manifest["migrations"],pending=0,
                         backupVerified=True,runtimeValidated=True,rollbackLease=True,schemaCompatible=True,
                         flywayValid=True)
        self.controller.command.side_effect = [self.plan,dict(archive=self.report["archive"],ready=True,
                                               validatedMigrations=self.manifest["migrations"],migrationDisabled=True),
                                               dict(active=self.manifest["version"]),dict(active=self.previous["version"])]

    def test_pending_migration_stops_before_upload(self):
        self.prepare()
        self.plan["pending"] = 1
        with self.assertRaisesRegex(d.Stop,"unsafe_preflight"):
            d.promote(self.controller,self.path,self.manifest,self.report)
        self.assertEqual(self.controller.command.call_count,1)

    def test_staging_cannot_enable_migrations(self):
        self.prepare()
        self.controller.command.side_effect = [self.plan,dict(archive=self.report["archive"],ready=True,
            validatedMigrations=self.manifest["migrations"],migrationDisabled=False)]
        with self.assertRaisesRegex(d.Stop,"staging_failed"):
            d.promote(self.controller,self.path,self.manifest,self.report)
        self.assertEqual(self.controller.command.call_count,2)

    def test_bad_probe_rolls_back_and_stays_failed(self):
        self.prepare()
        self.controller.probe.side_effect = [None,d.Stop("health_mismatch"),None]
        with self.assertRaisesRegex(d.Stop,"health_mismatch"):
            d.promote(self.controller,self.path,self.manifest,self.report)
        self.assertEqual(self.controller.command.call_args.args[0],"rollback")
        self.assertEqual(self.controller.probe.call_args.args[0],self.previous)
        self.assertEqual((self.report["status"],self.report["rollback"]),("FAIL","VERIFIED"))

    def test_unverified_rollback_is_not_success(self):
        self.prepare()
        self.controller.probe.side_effect = [None,TimeoutError(),TimeoutError()]
        with self.assertRaisesRegex(d.Stop,"rollback_unverified"):
            d.promote(self.controller,self.path,self.manifest,self.report)
        self.assertEqual(self.report["rollback"],"UNVERIFIED")

    def test_mismatched_commit(self):
        self.prepare()
        controller = Mock()
        controller.command.return_value = dict(self.manifest, status="UP",database="UP")
        controller.request.side_effect = [(200,(self.dist/"index.html").read_bytes()),(400,b""),
                                          (200,json.dumps(self.previous).encode())]
        with self.assertRaisesRegex(d.Stop,"health_mismatch"):
            d.Controller.probe(controller,self.manifest,self.report["checks"])
        self.assertEqual(self.report["checks"],dict(health=True,frontend=True,api=True,commit=False))
