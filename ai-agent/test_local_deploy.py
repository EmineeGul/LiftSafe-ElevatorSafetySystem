"""Offline Compose controller tests. Never contact the Docker daemon."""
import json
import tempfile
import unittest
import zipfile
from pathlib import Path
from unittest.mock import call, patch, Mock

import local_deploy as local
import deployment as d


class LocalTests(unittest.TestCase):
    @patch("local_deploy.subprocess.run")
    def test_system_engine(self, run):
        run.return_value.returncode = 0
        run.return_value.stdout = b""
        with patch.object(local.compose, "env", {}, create=True):
            local.compose("config", "--quiet")
        self.assertEqual(run.call_args.args[0][:4],
                         ["docker", "--host", "npipe:////./pipe/dockerDesktopLinuxEngine", "compose"])
        run.return_value.returncode = 1
        with patch.object(local.compose, "env", {}, create=True):
            for stderr, reason in (
                (b"failed to connect to dockerDesktopLinuxEngine", "compose_engine_connection_failed"),
                (b'service "frontend" is not running', "compose_frontend_not_running"),
                (b"private detail", "compose_active_route_failed"),
            ):
                run.return_value.stderr = stderr
                with self.assertRaisesRegex(d.Stop, "^" + reason + "$"):
                    local.route("active")
            with self.assertRaisesRegex(d.Stop, "^compose_exec$"):
                local.sql("SELECT 1")
            run.reset_mock()
            run.side_effect = local.subprocess.TimeoutExpired("docker", 5)
            with self.assertRaisesRegex(d.Stop, "^compose_active_route_timeout$"):
                local.initial_route()
            run.assert_called_once()
            self.assertEqual(run.call_args.kwargs["timeout"], 5)
            run.side_effect = None
            run.return_value.returncode = 0
            local.route("active")
            self.assertEqual(run.call_args.kwargs["timeout"], 12)

    @patch("local_deploy.subprocess.run")
    def test_engine_failure_before_extraction(self, run):
        run.return_value.returncode = 17
        run.return_value.stderr = b"failed to connect to dockerDesktopLinuxEngine"
        with tempfile.TemporaryDirectory() as tmp, patch.object(local.compose, "env", {}, create=True):
            base = Path(tmp)
            path = base/"package.zip"
            path.write_bytes(b"unopened")
            with self.assertRaisesRegex(d.Stop, "compose_engine_connection_failed") as failure:
                local.rollout(base, dict(password="test", jwt="test"), path, self.item,
                              dict(archive=d.sha(path.read_bytes())), Mock())
            self.assertEqual(failure.exception.exit_code, 17)
            self.assertEqual(list(base.iterdir()), [path])

    def setUp(self):
        self.old = dict(version="1-"+"a"*12, slot="blue")
        self.item = dict(version="2-"+"b"*12, slot="green", commit="b"*40,
                         index=d.sha(b"index"),backend="f"*64)
        self.report = dict(checks={})

    @patch("local_deploy.route")
    @patch("local_deploy.probe")
    def test_confirm_after_probe(self, probe, route):
        local.activate(self.item, self.old, self.report, Mock())
        self.assertEqual(route.call_args_list, [call("stage", self.item["version"]),
                                                call("confirm", self.item["version"])])
        probe.assert_called_once()
        self.assertEqual(self.report["status"], "PASS")

    @patch("local_deploy.route")
    @patch("local_deploy.probe")
    def test_rollback_requires_previous_probe(self, probe, route):
        for err, outcome in [(None, "VERIFIED"), (TimeoutError(), "UNVERIFIED")]:
            route.side_effect = ["", "", "/sites/"+self.old["version"]]
            probe.side_effect = [d.Stop("bad"), err]
            with self.assertRaises(d.Stop):
                local.activate(self.item, self.old, self.report, Mock())
            self.assertEqual(self.report["rollback"], outcome)
            self.assertEqual(probe.call_args.args[0], self.old)
            self.assertEqual(self.report["status"], "FAIL")

    @patch("local_deploy.sql")
    def test_history(self, sql):
        with tempfile.TemporaryDirectory() as tmp:
            jar = Path(tmp)/"app.jar"
            with zipfile.ZipFile(jar, "w") as archive:
                archive.writestr("BOOT-INF/classes/db/migration/V1__init.sql", "")
            sql.return_value = "V1__init.sql|-123|t"
            self.assertEqual(len(local.history(jar)),64)
            for sql.return_value in ("", "V1__init.sql|123|f", "V2__other.sql|123|t"):
                with self.assertRaises(d.Stop):
                    local.history(jar)

    @patch("local_deploy.compose")
    @patch("local_deploy.request")
    @patch("local_deploy.sql")
    def test_live_evidence(self, sql, request, compose):
        for db, digest, passed in [("release","f",True),("dev","f",False),("release","c",False)]:
            sql.return_value = db
            compose.side_effect = ["green healthy\ndb healthy", digest*64+"  /app.jar"]
            request.side_effect = [(200,b"index"), (401,json.dumps({"mesaj":"E-posta veya şifre hatalı."})), (200,json.dumps(
                {k:self.item[k] for k in ("commit","version")}))]
            checks = {}
            if passed:
                local.probe(self.item, checks)
                self.assertEqual(len(checks), 5)
            else:
                with self.assertRaises(d.Stop):
                    local.probe(self.item, checks)

    @patch("local_deploy.compose")
    @patch("local_deploy.request")
    @patch("local_deploy.sql", return_value="release")
    def test_running_is_not_healthy(self, sql, request, compose):
        for states in ("green unhealthy\ndb healthy", "green healthy\ndb starting", "green healthy"):
            compose.side_effect = [states, "f"*64+"  /app.jar"]
            request.side_effect = [(200,b"index"), (401,json.dumps({"mesaj":"E-posta veya şifre hatalı."})),
                                   (200,json.dumps({k:self.item[k] for k in ("commit","version")}))]
            with self.assertRaisesRegex(d.Stop, "health_mismatch"):
                local.probe(self.item, {})

    @patch("local_deploy.compose")
    def test_jenkins_never_bootstraps(self, compose):
        for config in ({}, {"bootstrap": True}, {"bootstrap": "false"}):
            with self.assertRaisesRegex(d.Stop, "bootstrap_disabled"):
                local.deploy(config, {}, None, {}, {}, Mock())
        compose.assert_not_called()

    @patch("local_deploy.compose")
    def test_archive_tampering(self, compose):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp)/"package.zip"
            path.write_bytes(b"changed")
            with self.assertRaisesRegex(d.Stop,"archive_mismatch"):
                local.rollout(path.parent, {}, path, self.item, dict(archive=d.sha(b"original")), Mock())
            compose.assert_not_called()

