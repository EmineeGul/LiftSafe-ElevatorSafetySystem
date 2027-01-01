"""Promotion of the gated JAR and Vite assets through an approved HTTPS release controller."""
import hashlib
import http.client
import json
import os
from pathlib import Path
import re
import time
from urllib.parse import urlsplit
import zipfile

from agent import ROOT
from generator import REPORTS

PROJECT = ROOT.parent
SHA = re.compile(r"[0-9a-f]{40}(?:[0-9a-f]{24})?")
VERSION = re.compile(r"[1-9][0-9]*-[0-9a-f]{12}")
CHECKS = ("health", "frontend", "api", "commit")


class Stop(Exception):
    pass


def require(ok, reason):
    if not ok:
        raise Stop(reason)


def sha(data):
    return hashlib.sha256(data).hexdigest()


def identity():
    revision = os.getenv("GIT_COMMIT", "").lower()
    number = os.getenv("BUILD_NUMBER", "")
    require(SHA.fullmatch(revision) and re.fullmatch("[1-9][0-9]*", number), "missing_revision")
    return dict(job=os.environ["JOB_NAME"], build=number, commit=revision,
                version=number+"-"+revision[:12])


def package(project, release, dest):
    jars = list((project/"backend/target").glob("liftsafe-*.jar"))
    require(len(jars) == 1 and not jars[0].is_symlink() and jars[0].resolve().is_relative_to(project.resolve()), "jar_count")
    jar = jars[0].read_bytes()
    with zipfile.ZipFile(jars[0]) as z:
        migrations = {n:sha(z.read(n)) for n in sorted(z.namelist())
                      if n.startswith("BOOT-INF/classes/db/migration/") and n.endswith(".sql")}
        require(migrations and "BOOT-INF/classes/application.properties" in z.namelist(), "missing_migrations")
    dist = project/"frontend/dist"
    require(dist.resolve().is_relative_to(project.resolve()), "dist_path")
    assets = {}
    for path in sorted(dist.rglob("*")):
        require(not path.is_symlink() and path.resolve().is_relative_to(dist.resolve()), "asset_path")
        if path.is_file():
            name = path.relative_to(dist).as_posix()
            require(name == "index.html" or (name.startswith("assets/") and path.suffix in
                    {".js",".css",".svg",".jpg",".jpeg",".png",".webp",".ico",".woff",".woff2"}), "asset_type")
            assets[name] = path.read_bytes()
            require(b"localhost:8085" not in assets[name] and b"127.0.0.1:8085" not in assets[name], "local_api")
    index = assets.get("index.html", b"")
    scripts = re.findall(rb'src="/(assets/[\w.-]+\.js)"', index)
    require(b'id="kok"' in index and scripts and all(s.decode() in assets for s in scripts), "frontend_invalid")
    manifest = dict(version=release["version"], commit=release["commit"], backend=sha(jar),
                    index=sha(index), migrations=sha(json.dumps(migrations,sort_keys=True).encode()))
    dest.mkdir(exist_ok=True)
    path = dest/(release["version"]+".zip")
    with zipfile.ZipFile(path, "x") as z:
        z.writestr("backend/liftsafe.jar", jar)
        for name, content in assets.items():
            z.writestr("frontend/"+name, content)
        z.writestr("frontend/release.json", json.dumps({k:manifest[k] for k in ("version","commit")}))
        z.writestr("manifest.json", json.dumps(manifest))
    return path, manifest


def origin(url):
    parsed = urlsplit(url)
    require(parsed.scheme == "https" and parsed.hostname and not parsed.username and not parsed.password
            and parsed.path in ("","/") and not parsed.query and not parsed.fragment, "invalid_origin")
    return parsed.netloc


class Controller:
    def __init__(self, config, release):
        require(config["job"] == release["job"] and config["ref"] == os.environ["GIT_BRANCH"],
                "unapproved_job_or_ref")
        self.control = origin(config["control"])
        self.site = origin(config["site"])
        self.token = config["token"]
        require(self.control != self.site and re.fullmatch(r"[!-~]{16,4096}", self.token), "invalid_credentials")

    def request(self, path, body=None, public=False):
        conn = http.client.HTTPSConnection(self.site if public else self.control, timeout=15)
        headers = {"Cache-Control":"no-cache"}
        if not public:
            headers["Authorization"] = "Bearer "+self.token
        method = "GET"
        if body is not None:
            method = "PUT" if isinstance(body, bytes) and not public else "POST"
            headers["Content-Type"] = "application/zip" if method == "PUT" else "application/json"
            if method == "POST" and not isinstance(body, bytes):
                body = json.dumps(body).encode()
        try:
            conn.request(method, path, body, headers)
            response = conn.getresponse()
            content = response.read(1048577)
            require(len(content) <= 1048576, "response_size")
            return response.status, content
        finally:
            conn.close()

    def command(self, action, body=None):
        status, content = self.request("/v1/liftsafe/"+action, body)
        require(status == 200, "controller_"+action.split("/")[0])
        return json.loads(content)

    def probe(self, expected, checks):
        live = self.command("health")
        checks["health"] = live.get("status") == "UP" and live.get("database") == "UP"
        status, index = self.request("/", public=True)
        checks["frontend"] = status == 200 and sha(index) == expected["index"]
        # Missing request body must be rejected by Spring before login or DB access.
        status, _ = self.request("/api/auth/giris", b"", public=True)
        checks["api"] = status == 400
        status, data = self.request("/release.json", public=True)
        checks["commit"] = (status == 200 and all(live.get(k) == expected[k] for k in ("backend","commit","version"))
                            and json.loads(data) == {k:expected[k] for k in ("version","commit")})
        require(all(checks.get(k) is True for k in CHECKS), "health_mismatch")


def promote(controller, path, manifest, report, checkpoint=None):
    version = manifest["version"]
    payload = path.read_bytes()
    archive = sha(payload)
    require(archive == report["archive"], "archive_mismatch")
    plan = controller.command("preflight", dict(manifest, archive=archive))
    previous = plan.get("active") or {}
    require(VERSION.fullmatch(previous.get("version","")) and previous["version"] != version
            and SHA.fullmatch(previous.get("commit",""))
            and previous["version"].endswith("-"+previous["commit"][:12])
            and all(re.fullmatch("[a-f0-9]{64}",previous.get(k,"")) for k in ("backend","index")),
            "rollback_unavailable")
    require(plan.get("validatedMigrations") == manifest["migrations"] and type(plan.get("pending")) is int
            and plan["pending"] == 0
            and all(plan.get(k) is True for k in ("backupVerified","runtimeValidated","rollbackLease",
                                                   "schemaCompatible","flywayValid")), "unsafe_preflight")
    controller.probe(previous, report.setdefault("preflight_checks", {}))
    report["previous"] = previous["version"]
    staged = controller.command("releases/"+version, payload)
    require(staged.get("archive") == archive and staged.get("ready") is True
            and staged.get("validatedMigrations") == manifest["migrations"]
            and staged.get("migrationDisabled") is True, "staging_failed")
    transaction = dict(version=version, previous=previous["version"], archive=archive)
    report.update(status="FAIL", reason="activation_unconfirmed", rollback="UNVERIFIED")
    if checkpoint:
        checkpoint(report)
    try:
        require(controller.command("activate", transaction).get("active") == version, "activation_failed")
        controller.probe(manifest, report["checks"])
        require(controller.command("confirm", transaction).get("confirmed") == version, "confirmation_failed")
    except Exception:
        report["rollback"] = "UNVERIFIED"
        try:
            require(controller.command("rollback", transaction).get("active") == previous["version"],
                    "rollback_failed")
            controller.probe(previous, report.setdefault("rollback_checks", {}))
            report["rollback"] = "VERIFIED"
        except Exception:
            raise Stop("rollback_unverified") from None
        raise
    report.update(status="PASS", reason="confirmed", rollback="NOT_RUN")


def save(report):
    tmp = REPORTS/"deployment.tmp"
    tmp.write_text(json.dumps(report,indent=2),"utf8")
    tmp.replace(REPORTS/"deployment.json")
    path = REPORTS/"results.json"
    data = json.loads(path.read_text("utf8")) if path.exists() else {}
    data["deployment"] = report
    path.write_text(json.dumps(data,indent=2),"utf8")
    if "counts" not in data:
        data.update(coverageOnly=True, counts={}, requirements={}, results=[])
        if (REPORTS/"coverage-diff.json").exists():
            data["coverage"] = json.loads((REPORTS/"coverage-diff.json").read_text("utf8"))
    page = (ROOT/"dashboard.html").read_text("utf8").replace("__REPORT__",json.dumps(data).replace("<",r"\u003c"))
    (REPORTS/"index.html").write_text(page,"utf8")


def run(fallback=False):
    require(os.getenv("LS_CI_MODE", "FULL") == "FULL", "full_only")
    start = time.monotonic()
    report = dict(status="BLOCKED", reason="gate_not_passed", checks={}, rollback="NOT_RUN")
    try:
        if fallback:
            if os.getenv("LIFTSAFE_GATE_PASSED") == "true":
                report["reason"] = "credentials_or_stage_unavailable"
            return
        require(os.getenv("LIFTSAFE_GATE_PASSED") == "true", "gate_not_passed")
        release = identity()
        report.update(version=release["version"],commit=release["commit"])
        stamp = json.loads((REPORTS/"quality-gate.json").read_text("utf8"))
        digest = stamp.pop("archive", None)
        require(stamp == dict(release,status="PASS"), "gate_mismatch")
        path = REPORTS/"releases"/(release["version"]+".zip")
        require(digest and path.is_file() and sha(path.read_bytes()) == digest, "archive_mismatch")
        with zipfile.ZipFile(path) as z:
            manifest = json.loads(z.read("manifest.json"))
        require(all(manifest[k] == release[k] for k in ("commit","version")), "manifest_mismatch")
        report["archive"] = sha(path.read_bytes())
        require(os.getenv("LIFTSAFE_DEPLOY_ENABLED") == "true", "target_not_configured")
        require(os.getenv("LIFTSAFE_DEPLOY_REF") == os.getenv("GIT_BRANCH") and os.getenv("GIT_BRANCH")
                and not os.getenv("CHANGE_ID"), "unapproved_ref")
        config_path = Path(os.environ["LIFTSAFE_DEPLOY_CONFIG"]).resolve(strict=True)
        require(not config_path.is_relative_to(PROJECT.resolve()), "credential_in_workspace")
        config = json.loads(config_path.read_text("utf-8-sig"))
        if config.get("mode") == "local-compose":
            from local_deploy import deploy
            deploy(config, release, path, manifest, report, save)
        else:
            report["site"] = "https://" + origin(config["site"])
            promote(Controller(config,release), path, manifest, report, save)
    except Stop as error:
        report["reason"] = str(error)
        if hasattr(error, "exit_code"):
            report["compose_exit_code"] = error.exit_code
            print(f"Deploy: {error} (Compose exit={error.exit_code})", flush=True)
    except Exception as error:
        report["reason"] = type(error).__name__
    finally:
        report["duration_ms"] = round((time.monotonic()-start)*1000)
        save(report)
    if report["status"] != "PASS":
        raise SystemExit(3 if report["reason"] == "target_not_configured" else 1)
