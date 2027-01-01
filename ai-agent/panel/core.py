"""Panel data boundaries. Jenkins archives are inputs only."""
from pathlib import Path
from contextlib import closing, contextmanager
import json
import os
import re
import sqlite3
import time
import subprocess
import sys

AGENT = Path(__file__).resolve().parents[1]
HOME = Path(os.environ["LOCALAPPDATA"]) / "LiftSafePanel"
RUNS = HOME / "runs"
DB = HOME / "panel.sqlite3"
HISTORY = Path(os.environ.get("LIFTSAFE_AGENT_DB") or HOME.parent / "LiftSafe/agent/history.sqlite3")
BUILDS = Path(os.environ.get("JENKINS_HOME") or "C:/ProgramData/Jenkins/.jenkins") / "jobs/LiftSafe-CI-CD/builds"
PLANS = {
    "scan": ["inventory", "gaps", "errors"],
    "gaps": ["inventory", "gaps"],
    "errors": ["inventory", "errors"],
    "generate": ["inventory", "gaps", "generate"],
    "verify": ["verify"],
    "agent": ["inventory", "gaps", "errors", "generate", "verify"],
}
LABEL = dict(inventory="JUnit envanteri", gaps="Eksik test analizi", errors="Hata analizi",
             generate="Groq ile üretim", verify="Docker mutasyon kontrolü")


def read(folder, name):
    try:
        value = json.loads((folder / (name + ".json")).read_text("utf-8-sig"))
        return value if isinstance(value, dict) else {}
    except (OSError, ValueError):
        return {}


def write(folder, name, value):
    tmp = folder / (name + ".part")
    tmp.write_text(json.dumps(value, ensure_ascii=False), "utf8")
    tmp.replace(folder / (name + ".json"))


def archives():
    try:
        return sorted([int(p.name) for p in BUILDS.iterdir() if p.name.isdecimal()
                       and (p / "archive/ai-agent/reports").is_dir()
                       and (p / "workflow-completed").exists()], reverse=True)
    except OSError:
        return []


def busy():
    try:
        last = max((p for p in BUILDS.iterdir() if p.name.isdecimal()), key=lambda p: int(p.name))
        if not (last / "workflow-completed").exists():
            return True
        return not re.search(rb"<result>(SUCCESS|FAILURE|UNSTABLE|ABORTED|NOT_BUILT)</result>",
                             (last / "build.xml").read_bytes())
    except (OSError, ValueError):
        return True


@contextmanager
def lock():
    import msvcrt
    HOME.mkdir(parents=True, exist_ok=True)
    with (HOME / "panel.lock").open("a+b") as f:
        f.seek(0)
        msvcrt.locking(f.fileno(), msvcrt.LK_NBLCK, 1)
        try:
            yield
        finally:
            f.seek(0)
            msvcrt.locking(f.fileno(), msvcrt.LK_UNLCK, 1)


def runs():
    return sorted([p for p in RUNS.glob("*") if p.name.isdecimal() and (p / "state.json").exists()],
                  reverse=True)


def start(task, source, prior=0, target=None):
    if task not in PLANS or source not in archives() or busy():
        raise ValueError("Jenkins")
    folder = RUNS / str(time.time_ns())
    folder.mkdir(parents=True)
    write(folder, "state", dict(task=task, source=source, prior=prior, target=target, start=time.time(),
                                status="QUEUED", steps=[]))
    env = {k:v for k,v in os.environ.items() if k.upper() in {
        "PATH","TEMP","TMP","LOCALAPPDATA","APPDATA","USERPROFILE","SYSTEMROOT","COMSPEC",
        "PROGRAMFILES","PROGRAMDATA","PATHEXT","JENKINS_HOME","WINDIR","HOMEDRIVE","HOMEPATH"}}
    if "generate" in PLANS[task]:
        env["GROQ_API_KEY"] = os.getenv("GROQ_API_KEY", "")
    proc = subprocess.Popen([sys.executable, "-I", "-B", "-X", "utf8", str(Path(__file__).with_name("worker.py")), folder.name],
                            env=env, cwd=AGENT, stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL,
                            stderr=subprocess.DEVNULL, creationflags=subprocess.CREATE_NO_WINDOW)
    return folder, proc


def history(path):
    if not path.is_file():
        return {}
    queries = {
        "GitHub PR": "SELECT build AS Jenkins, requirement AS Gereksinim, branch AS Dal, status AS Durum, proof AS Kanıt, url AS GitHub FROM agent_pr ORDER BY rowid DESC",
        "Çalışmalar": "SELECT at AS Tarih, duration_ms AS Milisaniye FROM runs ORDER BY at DESC",
        "Senaryolar": "SELECT requirement AS Gereksinim, rule AS Kural, status AS Sonuç FROM scenarios ORDER BY rowid DESC",
        "Kusurlar": "SELECT requirement AS Gereksinim, state AS Durum, hits AS Tekrar FROM defects ORDER BY last_seen DESC",
        "Olaylar": "SELECT test AS Test, category AS Sınıf, state AS Durum, hits AS Tekrar FROM test_incidents ORDER BY last_build DESC",
        "Öneriler": "SELECT kind AS Tür, status AS Durum, reason AS Neden FROM proposals ORDER BY build DESC",
        "Panel": "SELECT datetime(start,'unixepoch','localtime') AS Tarih, source AS Kaynak, status AS Durum, seconds AS Saniye FROM panel_runs ORDER BY start DESC",
    }
    with closing(sqlite3.connect(path.resolve().as_uri()+"?mode=ro", uri=True, timeout=1)) as db:
        db.row_factory = sqlite3.Row
        db.execute("PRAGMA query_only=ON")
        result = {}
        for title, sql in queries.items():
            try:
                rows = [dict(r) for r in db.execute(sql+" LIMIT 100")]
                if rows:
                    result[title] = rows
            except sqlite3.OperationalError as exc:
                if "no such table" not in str(exc):
                    raise
        return result
