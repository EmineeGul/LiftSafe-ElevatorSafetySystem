"""Read-only Windows preflight for the frozen #74 demo. No pull or restart."""
import hashlib
import json
import subprocess
import sys
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import build_opener, ProxyHandler
from zipfile import ZipFile

COMMIT = "7712a678c3c3f57c06b7e28b2765a87d0f7006ef"
VERSION = "74-" + COMMIT[:12]
ROOT = Path("C:/LiftSafeRelease/packages") / VERSION
ARCHIVE = Path("C:/ProgramData/Jenkins/.jenkins/jobs/LiftSafe-CI-CD/builds/74/archive/ai-agent/reports/releases") / (VERSION + ".zip")
DOCKER = r"C:\Program Files\Docker\Docker\resources\bin\docker.exe"
HOST = "npipe:////./pipe/dockerDesktopLinuxEngine"
HTTP = build_opener(ProxyHandler({}))


def check(condition, label):
    if not condition:
        raise ValueError(label)
    print("OK", label)


def docker(*args):
    result = subprocess.run([DOCKER, "--host", HOST, *args], capture_output=True,
                            timeout=15, encoding="utf8")
    if result.returncode:
        raise ValueError("Docker " + args[0] + " " + args[1])
    return result.stdout.strip()


def sha(data):
    return hashlib.sha256(data).hexdigest()


def get(path):
    with HTTP.open("http://127.0.0.1:8185" + path, timeout=8) as response:
        check(response.status == 200 and response.geturl() == "http://127.0.0.1:8185" + path, path)
        return response.read()


def main():
    print("Engine", docker("version", "--format", "{{.Server.Version}}"))
    check(docker("image", "inspect", "--format", "{{.Id}}",
                 "eclipse-temurin:17-jdk-jammy").startswith("sha256:"), "review image")
    check(sha(ARCHIVE.read_bytes()) == "9165e4bd5e991ef0d42b4a4622733f7e6a437ad1750182bcec2fc30688477c72", "#74 ZIP")
    manifest = json.loads((ROOT / "manifest.json").read_bytes())
    with ZipFile(ARCHIVE) as archive:
        check(sha(archive.read("backend/liftsafe.jar")) == manifest["backend"] and
              sha(archive.read("frontend/index.html")) == manifest["index"], "manifest hashes")
    prefix = "liftsafe-release-"
    db = prefix + "db-1"
    blue = prefix + "blue-1"
    for name in (db, blue):
        check(docker("inspect", "--format", "{{.State.Health.Status}}", name) == "healthy", name)
    check(docker("exec", prefix + "frontend-1", "sh", "/tmp/route", "active") ==
          "/sites/" + VERSION and manifest["slot"] == "blue", "active #74 blue")
    check(docker("exec", blue, "sha256sum", "/app.jar").split()[0] == manifest["backend"], "live JAR")
    mounts = json.loads(docker("inspect", "--format", "{{json .Mounts}}", db))
    check(any(m.get("Name") == "liftsafe-release_data" and
              m["Destination"] == "/var/lib/postgresql/data" for m in mounts), "PG volume")
    rows = docker("exec", "-e", "PGOPTIONS=-c default_transaction_read_only=on", db,
                  "psql", "-XAt", "-v", "ON_ERROR_STOP=1", "-U", "release", "-d", "release",
                  "-c", "SELECT script,checksum,success FROM flyway_schema_history ORDER BY installed_rank").splitlines()
    with ZipFile(ROOT / "app.jar") as jar:
        scripts = sorted(Path(n).name for n in jar.namelist()
                         if n.startswith("BOOT-INF/classes/db/migration/") and n.endswith(".sql"))
    check(rows and all(r.endswith("|t") for r in rows) and
          sorted(r.split("|")[0] for r in rows) == scripts and
          sha(json.dumps(rows).encode()) == manifest["history"], f"Flyway {len(rows)}")
    check(json.loads(get("/release.json")) == {"version": VERSION, "commit": COMMIT}, "SHA")
    check(sha(get("/")) == manifest["index"], "index hash")
    try:
        get("/api/auth/oturum")
    except HTTPError as error:
        check(error.code == 401 and "bearer" in error.headers.get("WWW-Authenticate", "").lower(), "401 Bearer")
    else:
        raise ValueError("expected 401")


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, KeyError, subprocess.TimeoutExpired) as error:
        sys.exit(f"BLOCKED {error}")
