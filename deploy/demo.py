"""Prepare an existing local LiftSafe demo without building or deploying."""
import argparse
import os
import runpy
import socket
import subprocess
import sys
import time
from xml.etree.ElementTree import ParseError
from zipfile import BadZipFile
from pathlib import Path
from urllib.error import HTTPError

HERE = Path(__file__).resolve().parent
release = runpy.run_path(str(HERE / "check_74.py"))
docker = release["docker"]


def wait(label, probe, seconds):
    deadline = time.monotonic() + seconds
    while True:
        try:
            if probe():
                print("OK", label)
                return
        except (OSError, ValueError, subprocess.TimeoutExpired):
            pass
        if time.monotonic() >= deadline:
            sys.exit("BLOCKED " + label)
        time.sleep(2)


def endpoint(path, expected=None):
    url = "http://127.0.0.1:" + path
    try:
        with release["HTTP"].open(url, timeout=3) as response:
            return (response.status == 200 and response.geturl() == url
                    and (expected is None or response.read(64).strip() == expected))
    except OSError:
        return False


def ready():
    try:
        release["get"]("/api/auth/oturum")
    except HTTPError as error:
        return error.code == 401
    return False


def panel():
    return endpoint("8501/_stcore/health", b"ok")


def start(*args, cwd=None):
    process = subprocess.Popen(args, cwd=cwd, creationflags=subprocess.CREATE_NO_WINDOW,
                               stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL,
                               stderr=subprocess.DEVNULL)
    print("Started", args[0], process.pid)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--start-docker", action="store_true")
    args = parser.parse_args()
    wait("Jenkins 8080", lambda: endpoint("8080/login"), 10)

    def engine():
        return docker("version", "--format", "{{.Server.Version}}")

    try:
        engine()
    except (ValueError, subprocess.TimeoutExpired):
        if not args.start_docker:
            sys.exit("Docker unavailable. Use --start-docker to authorize startup.")
        start(r"C:\Program Files\Docker\Docker\Docker Desktop.exe")
        wait("Docker", engine, 150)
    wait("Release 8185", ready, 120)
    release["main"]()
    if not panel():
        with socket.socket() as probe:
            probe.bind(("127.0.0.1", 8501))
        runtime = Path(os.environ["LOCALAPPDATA"]) / "LiftSafePanel/venv/Scripts/python.exe"
        subprocess.run([runtime, "-I", "-B", "-c",
                        "import streamlit,sys; sys.exit(streamlit.__version__!='1.69.0')"], check=True)
        start(runtime, "-I", "-B", "-X", "utf8", "-m", "streamlit", "run", "app.py",
              "--server.address=127.0.0.1", "--server.port=8501", "--server.headless=true",
              "--server.enableXsrfProtection=true", "--server.enableCORS=true",
              cwd=HERE.parent / "ai-agent/panel")
    wait("AI Agent 8501", panel, 45)


if __name__ == "__main__":
    try:
        main()
    except (ParseError, BadZipFile, OSError, ValueError, KeyError, subprocess.SubprocessError) as error:
        sys.exit(f"BLOCKED {error}")
