"""Read-only Windows preflight for the latest confirmed deployment. No pull or restart."""
import hashlib
import json
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import build_opener, ProxyHandler
from zipfile import BadZipFile, ZipFile

BUILDS = Path("C:/ProgramData/Jenkins/.jenkins/jobs/LiftSafe-CI-CD/builds")
PACKAGES = Path("C:/LiftSafeRelease/packages")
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


def latest(builds=BUILDS):
    for build in sorted((p for p in builds.iterdir() if p.name.isdecimal()),
                        key=lambda p: int(p.name), reverse=True):
        reports = build / "archive/ai-agent/reports"
        try:
            deploy = json.loads((reports / "deployment.json").read_bytes())
        except FileNotFoundError:
            continue
        if deploy["status"] != "PASS" or deploy.get("reason") != "confirmed":
            continue
        xml = ET.parse(build / "build.xml")
        if xml.findtext("result") != "SUCCESS" or xml.findtext("completed") != "true":
            continue
        gate = json.loads((reports / "quality-gate.json").read_bytes())
        commit = deploy["commit"]
        version = build.name + "-" + commit[:12]
        slot = deploy["slot"]
        check(re.fullmatch("[0-9a-f]{40}", commit) and slot in ("blue", "green")
              and gate["job"] == "LiftSafe-CI-CD" and str(gate["build"]) == build.name
              and gate["status"] == "PASS" and gate["commit"] == commit
              and gate["version"] == deploy["version"] == version
              and gate["archive"] == deploy["archive"], "gate and deployment")
        archive = reports / "releases" / (version + ".zip")
        check(sha(archive.read_bytes()) == gate["archive"], version + " ZIP")
        return version, commit, slot, archive
    raise ValueError("no confirmed deployment")


def main():
    print("Engine", docker("version", "--format", "{{.Server.Version}}"))
    check(docker("image", "inspect", "--format", "{{.Id}}",
                 "eclipse-temurin:17-jdk-jammy").startswith("sha256:"), "review image")
    version, commit, slot, package = latest()
    root = PACKAGES / version
    manifest = json.loads((root / "manifest.json").read_bytes())
    check(manifest["version"] == version and manifest["commit"] == commit
          and manifest["slot"] == slot, "manifest identity")
    with ZipFile(package) as archive:
        check(sha(archive.read("backend/liftsafe.jar")) == manifest["backend"] and
              sha(archive.read("frontend/index.html")) == manifest["index"], "manifest hashes")
    prefix = "liftsafe-release-"
    db = prefix + "db-1"
    active = prefix + slot + "-1"
    for name in (db, active):
        check(docker("inspect", "--format", "{{.State.Health.Status}}", name) == "healthy", name)
    check(docker("exec", prefix + "frontend-1", "sh", "/tmp/route", "active") ==
          "/sites/" + version, "active " + version + " " + slot)
    check(docker("exec", active, "sha256sum", "/app.jar").split()[0] == manifest["backend"], "live JAR")
    mounts = json.loads(docker("inspect", "--format", "{{json .Mounts}}", db))
    check(any(m.get("Name") == "liftsafe-release_data" and
              m["Destination"] == "/var/lib/postgresql/data" for m in mounts), "PG volume")
    rows = docker("exec", "-e", "PGOPTIONS=-c default_transaction_read_only=on", db,
                  "psql", "-XAt", "-v", "ON_ERROR_STOP=1", "-U", "release", "-d", "release",
                  "-c", "SELECT script,checksum,success FROM flyway_schema_history ORDER BY installed_rank").splitlines()
    check(sha((root / "app.jar").read_bytes()) == manifest["backend"], "local JAR")
    with ZipFile(root / "app.jar") as jar:
        scripts = sorted(Path(n).name for n in jar.namelist()
                         if n.startswith("BOOT-INF/classes/db/migration/") and n.endswith(".sql"))
    check(rows and all(r.endswith("|t") for r in rows) and
          sorted(r.split("|")[0] for r in rows) == scripts and
          sha(json.dumps(rows).encode()) == manifest["history"], f"Flyway {len(rows)}")
    check(json.loads(get("/release.json")) == {"version": version, "commit": commit}, "SHA")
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
    except (ET.ParseError, BadZipFile, OSError, ValueError, KeyError, subprocess.TimeoutExpired) as error:
        sys.exit(f"BLOCKED {error}")
