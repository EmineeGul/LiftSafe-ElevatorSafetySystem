"""Jenkins-only local Docker Desktop release controller."""
import base64
import http.client
import json
import os
from pathlib import Path
import re
import secrets
import subprocess
import zipfile

from deployment import PROJECT, VERSION, require, sha, Stop

SITE = "http://127.0.0.1:8185"
SPEC = PROJECT/"deploy/compose.yaml"
ENGINE = "npipe:////./pipe/dockerDesktopLinuxEngine"


def compose(*args, timeout=150):
    result = subprocess.run(["docker", "--host", ENGINE, "compose",
                             "-p", "liftsafe-release", "-f", str(SPEC), *args],
                            env=compose.env, capture_output=True, timeout=timeout)
    if result.returncode:
        # Never persist raw stderr, arguments or environment in Jenkins reports.
        error = result.stderr.lower()
        reason = "compose_" + args[0]
        if b"dockerdesktoplinuxengine" in error and b"connect" in error:
            reason = "compose_engine_connection_failed"
        elif args[:3] == ("exec", "-T", "frontend") and b'is not running' in error:
            reason = "compose_frontend_not_running"
        elif args == ("exec", "-T", "frontend", "sh", "/tmp/route", "active"):
            reason = "compose_active_route_failed"
        raise Stop(reason)
    return result.stdout.decode().strip()


def route(*args, timeout=12):
    return compose("exec", "-T", "frontend", "sh", "/tmp/route", *args, timeout=timeout)


def initial_route():
    # Bound only the read before activation. Rollback keeps its full timeout.
    try:
        return route("active", timeout=5)
    except subprocess.TimeoutExpired:
        raise Stop("compose_active_route_timeout") from None


def sql(query):
    return compose("exec", "-T", "db", "psql", "-XAt", "-v", "ON_ERROR_STOP=1",
                   "-U", "release", "-d", "release", "-c", query, timeout=12)


def history(jar):
    rows = sql("SELECT script,checksum,success FROM flyway_schema_history ORDER BY installed_rank").splitlines()
    with zipfile.ZipFile(jar) as z:
        scripts = sorted(Path(n).name for n in z.namelist()
                         if n.startswith("BOOT-INF/classes/db/migration/") and n.endswith(".sql"))
    require(rows and sorted(r.split("|")[0] for r in rows) == scripts
            and all(re.fullmatch(r"[^|]+\|-?\d+\|t", r) for r in rows), "flyway_history")
    return sha(json.dumps(rows).encode())


def backup(version):
    compose("exec", "-T", "db", "sh", "-ec", """
        file=/backups/$1.dump
        umask 077
        test ! -e "$file"
        pg_dump -U release -Fc -f "$file" release
        createdb -U postgres -O release verify_restore
        trap 'dropdb -U postgres verify_restore' EXIT
        pg_restore -U release -e -d verify_restore "$file"
    """, "sh", version)


def request(path, slot=None):
    conn = http.client.HTTPConnection("127.0.0.1", 8185, timeout=6)
    try:
        login = path == "/api/auth/giris"
        conn.request("POST" if login else "GET", path, b"{}" if login else b"",
                     {"Content-Type":"application/json"})
        response = conn.getresponse()
        if slot:
            require(response.getheader("X-Release-Slot") == slot, "wrong_api_slot")
        return response.status, response.read(1048577)
    finally:
        conn.close()


def probe(expected, checks):
    slot = expected["slot"]
    require(slot in ("blue", "green"), "invalid_slot")
    checks["database"] = sql("SELECT current_database()") == "release"
    status, index = request("/")
    checks["frontend"] = status == 200 and sha(index) == expected["index"]
    status, body = request("/api/auth/giris", slot)
    checks["api"] = status == 401 and json.loads(body) == {"mesaj": "E-posta veya şifre hatalı."}
    status, data = request("/release.json")
    states = compose("ps", "--status", "running", "--format",
                     "{{.Service}} {{.Health}}", slot, "db").splitlines()
    checks["health"] = sorted(states) == sorted([slot+" healthy", "db healthy"])
    digest = compose("exec", "-T", slot, "sha256sum", "/app.jar", timeout=12)
    checks["commit"] = (status == 200 and digest.split()[0] == expected["backend"]
                        and json.loads(data) == {k:expected[k] for k in ("version","commit")})
    require(all(checks.values()), "health_mismatch")


def activate(item, old, report, save):
    version = item["version"]
    report.update(status="FAIL", reason="activation_unconfirmed", rollback="UNVERIFIED")
    save(report)
    try:
        route("stage", version)
        probe(item, report["checks"])
        route("confirm", version)
    except Exception:
        try:
            route("cancel", version)
            require(route("active") == ("/sites/"+old["version"] if old else ""), "route_changed")
            if old:
                probe(old, report.setdefault("rollback_checks", {}))
            report["rollback"] = "VERIFIED" if old else "NO_PREVIOUS"
        except Exception:
            raise Stop("rollback_unverified") from None
        raise
    report.update(status="PASS", reason="confirmed", rollback="NOT_RUN")


def deploy(config, release, path, manifest, report, save):
    require(config.get("bootstrap") is False, "bootstrap_disabled_for_updates")
    require(config["job"] == release["job"] and config["ref"] == os.environ["GIT_BRANCH"]
            and os.getenv("JENKINS_URL") and config["site"] == SITE, "unapproved_local_target")
    require(re.fullmatch("[A-Za-z0-9_-]{32,128}", config["password"])
            and len(base64.b64decode(config["jwt"], validate=True)) >= 32, "invalid_credentials")
    base = Path(config["storage"]).resolve(strict=True)
    require(base.is_dir() and not base.is_relative_to(PROJECT.resolve()), "storage_in_workspace")
    # Windows releases this lock on process exit, including Jenkins termination.
    import msvcrt
    with (base/"controller.lock").open("a+b") as lock:
        msvcrt.locking(lock.fileno(), msvcrt.LK_NBLCK, 1)
        rollout(base, config, path, manifest, report, save)


def rollout(base, config, path, item, report, save):
    version = item["version"]
    require(VERSION.fullmatch(version) and sha(path.read_bytes()) == report["archive"], "archive_mismatch")
    report["site"] = SITE
    folder = base/"packages"/version
    folder.mkdir(parents=True)
    site = base/"sites"/version
    site.mkdir(parents=True)
    jar = folder/"app.jar"
    with zipfile.ZipFile(path) as archive:
        jar.write_bytes(archive.read("backend/liftsafe.jar"))
        for name in archive.namelist():
            if name.startswith("frontend/"):
                target = site/name[9:]
                require(target.resolve().is_relative_to(site.resolve()), "unsafe_asset")
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(archive.read(name))
    require(sha(jar.read_bytes()) == item["backend"], "jar_mismatch")
    compose.env = {k:v for k,v in os.environ.items() if not k.startswith(("DOCKER_", "COMPOSE_", "LS_"))}
    compose.env.update(LS_JAR=jar.as_posix(), LS_SITES=site.parent.as_posix(),
                       LS_ADMIN=secrets.token_urlsafe(48), LS_PASSWORD=config["password"],
                       LS_KEY=config["jwt"], COMPOSE_DISABLE_ENV_FILE="1")
    # Updates require an existing gateway and confirmed route.
    if config.get("bootstrap") is True:
        compose("up", "-d", "--wait", "--no-recreate", "db", "frontend")
    active = initial_route()
    old = None
    if active:
        require(active.startswith("/sites/") and VERSION.fullmatch(active[7:]), "invalid_active")
        old = json.loads((base/"packages"/active[7:]/"manifest.json").read_text("utf8"))
        require(old["version"] == active[7:] and old["migrations"] == item["migrations"]
                and history(jar) == old["history"], "migration_review_required")
        report["previous"] = old["version"]
        probe(old, report.setdefault("preflight_checks", {}))
        fingerprint = compose("exec", "-T", old["slot"], "sh", "-ec",
                              'printf "%s:%s" "$LIFTSAFE_DB_PASSWORD" "$LIFTSAFE_JWT_SECRET" | sha256sum')
        require(fingerprint.split()[0] == sha((config["password"]+":"+config["jwt"]).encode()),
                "active_credentials_mismatch")
        backup(version)
        report["backup_verified"] = True
    else:
        require(config.get("bootstrap") is True and
                sql("SELECT count(*) FROM pg_tables WHERE schemaname='public'") == "0", "bootstrap_blocked")
        compose.env["LS_INIT"] = "true"
    slot = "green" if old and old["slot"] == "blue" else "blue"
    report["slot"] = slot
    (site/(slot+".slot")).touch()
    try:
        compose("up", "-d", "--no-deps", "--wait", "--force-recreate", slot)
        item.update(slot=slot, history=history(jar))
        if old:
            require(item["history"] == old["history"], "history_changed")
        report["checks"]["flyway"] = True
        (folder/"manifest.json").write_text(json.dumps(item), "utf8")
        activate(item, old, report, save)
    except Exception:
        try:
            if route("active") == active:
                compose("stop", slot)
        except Exception:
            report["warning"] = "candidate_cleanup_unverified"
        raise
    if old:
        try:
            compose("stop", old["slot"])
        except Exception:
            report["warning"] = "previous_slot_stop_failed"

