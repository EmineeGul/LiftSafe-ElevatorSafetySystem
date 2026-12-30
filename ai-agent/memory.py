"""Local SQLite history. No prompts, credentials or HTTP bodies are stored."""
import ctypes
import hashlib
import json
import os
from pathlib import Path
import sqlite3
from datetime import datetime, timezone

from agent import ROOT, Provider
from generator import RULES


def location():
    home = Path(os.getenv("LOCALAPPDATA") or Path.home()/".local"/"state")
    path = Path(os.getenv("LIFTSAFE_AGENT_DB") or home/"LiftSafe"/"agent"/"history.sqlite3")
    if not path.is_absolute():
        raise ValueError("Absolute database path required")
    path = path.resolve()
    if any(path.is_relative_to(base.resolve()) for base in
           [ROOT.parent, Path(os.environ.get("WORKSPACE") or ROOT.parent)]):
        raise ValueError("Select a private path outside the workspace")
    return path


def connect(path=None):
    path = location() if path is None else path
    path.parent.mkdir(mode=0o700, parents=True, exist_ok=True)
    db = sqlite3.connect(path, timeout=5)
    db.row_factory = sqlite3.Row
    db.executescript("""
    PRAGMA foreign_keys=ON;
    CREATE TABLE IF NOT EXISTS runs(
        id TEXT PRIMARY KEY, at TEXT NOT NULL, duration_ms INTEGER);
    CREATE TABLE IF NOT EXISTS scenarios(
        run TEXT REFERENCES runs, id TEXT, requirement TEXT, action TEXT, role TEXT,
        rule TEXT, fixture TEXT, status TEXT CHECK(status IN ('PASS','FAIL','BLOCKED')),
        PRIMARY KEY(run,id));
    CREATE TABLE IF NOT EXISTS defects(
        fingerprint TEXT PRIMARY KEY, requirement TEXT, action TEXT, role TEXT, rule TEXT,
        critical INTEGER, state TEXT CHECK(state IN
        ('OPEN','KNOWN','RESOLVED','REOPENED','FALSE_POSITIVE')),
        hits INTEGER, first_seen TEXT, last_seen TEXT, decided_at TEXT, analyst TEXT,
        analysis TEXT);
    CREATE TABLE IF NOT EXISTS occurrences(
        fingerprint TEXT REFERENCES defects, run TEXT, scenario TEXT, fixture TEXT,
        status TEXT, state TEXT, PRIMARY KEY(fingerprint,run,scenario),
        FOREIGN KEY(run,scenario) REFERENCES scenarios(run,id));
    """)
    if "signals" not in {r["name"] for r in db.execute("PRAGMA table_info(occurrences)")}:
        db.execute("ALTER TABLE occurrences ADD COLUMN signals TEXT")
    return db


def fingerprint(case):
    parts = [case[f] for f in ("requirement", "action", "role", "rule")]
    return hashlib.sha256(json.dumps(parts, separators=(",", ":")).encode()).hexdigest()


def required(db):
    return {r[0] for r in db.execute(
        "SELECT requirement FROM defects WHERE critical AND state!='FALSE_POSITIVE'")}


def regressions():
    if not location().exists():
        return set()
    db = connect()
    try:
        return required(db)
    finally:
        db.close()


def record(db, run, at, duration, rows):
    with db:
        db.execute("BEGIN IMMEDIATE")
        if db.execute("SELECT 1 FROM runs WHERE id=?", (run,)).fetchone():
            return
        if db.execute("SELECT 1 FROM runs WHERE at>?", (at,)).fetchone():
            raise ValueError("Out of order run")
        db.execute("INSERT INTO runs VALUES(?,?,?)", (run, at, duration))
        for row in rows:
            key = fingerprint(row)
            fields = [row[k] for k in ("requirement", "action", "role", "rule")]
            fixture = json.dumps([row["precondition"], row["data"], row["expected"]])
            status = row["status"]
            db.execute("INSERT INTO scenarios VALUES(?,?,?,?,?,?,?,?)",
                       (run, row["id"], *fields, fixture, status))
            old = db.execute("SELECT state FROM defects WHERE fingerprint=?", (key,)).fetchone()
            if status == "BLOCKED" or (not old and status != "FAIL"):
                continue
            if status == "FAIL":
                db.execute("""INSERT INTO defects
                    (fingerprint,requirement,action,role,rule,critical,state,hits,first_seen,last_seen)
                    VALUES(?,?,?,?,?,?,'OPEN',1,?,?)
                    ON CONFLICT(fingerprint) DO UPDATE SET hits=hits+1,last_seen=excluded.last_seen,
                    critical=max(critical,excluded.critical),
                    state=CASE state WHEN 'RESOLVED' THEN 'REOPENED'
                    WHEN 'OPEN' THEN 'KNOWN' ELSE state END""",
                    (key, *fields, row["priority"] == "P0", at, at))
            state = db.execute("SELECT state FROM defects WHERE fingerprint=?", (key,)).fetchone()[0]
            signals = {k: v for k, v in row.get("evidence", {}).items()
                       if (k in ("http", "before", "after", "inactive_http", "active_http")
                           and type(v) is int and 100 <= v <= 599)
                       or (k in ("users_unchanged", "identity_returned", "token_returned",
                                 "stored_role_and_company_match", "own_match", "disclosed",
                                 "template_found", "hidden", "denied", "own_only") and type(v) is bool)}
            db.execute("INSERT INTO occurrences VALUES(?,?,?,?,?,?,?)",
                       (key, run, row["id"], fixture, status, state, json.dumps(signals)))
            if status == "PASS" and state not in ("RESOLVED", "FALSE_POSITIVE"):
                # Each failing fixture needs a later successful execution of that fixture.
                pending = db.execute("""SELECT 1 FROM occurrences f JOIN runs rf ON rf.id=f.run
                    WHERE f.fingerprint=? AND f.status='FAIL' AND NOT EXISTS (
                      SELECT 1 FROM occurrences p JOIN runs rp ON rp.id=p.run
                      WHERE p.fingerprint=f.fingerprint AND p.fixture=f.fixture
                      AND p.status='PASS' AND rp.at>rf.at)""", (key,)).fetchone()
                if not pending:
                    db.execute("UPDATE defects SET state='RESOLVED' WHERE fingerprint=?", (key,))
                    db.execute("UPDATE occurrences SET state='RESOLVED' WHERE run=? AND scenario=?",
                               (run, row["id"]))


def mark_false_positive(db, key):
    if os.name != "nt" or not ctypes.windll.shell32.IsUserAnAdmin():
        raise PermissionError("Windows administrator required")
    if input("Karar için tam hata parmak izini girin: ") != key:
        raise PermissionError("Confirmation required")
    with db:
        updated = db.execute("""UPDATE defects SET state='FALSE_POSITIVE',analyst=?,decided_at=?
                       WHERE fingerprint=? AND state IN ('OPEN','KNOWN','REOPENED')""",
                       (os.getlogin(), datetime.now(timezone.utc).isoformat(), key))
        if not updated.rowcount:
            raise ValueError("No active defect")


def diagnose(db, key, provider: Provider):
    """Explicit opt-in only. No log text or IDs leave the host."""
    row = db.execute("SELECT * FROM defects WHERE fingerprint=?", (key,)).fetchone()
    if not row or row["state"] not in ("OPEN", "KNOWN", "REOPENED"):
        raise ValueError("No active defect")
    _, role, _, action, _, rule, expected = RULES[row["requirement"]]
    signal = db.execute("""SELECT signals FROM occurrences WHERE fingerprint=?
        AND status='FAIL' ORDER BY rowid DESC LIMIT 1""", (key,)).fetchone()
    summary = dict(role=role, action=action, rule=rule, expected=expected,
                   observed=json.loads(signal[0] or "{}"),
                   state=row["state"], repeated=row["hits"] > 1)
    schema = dict(type="object", additionalProperties=False, required=["cause", "suggestion"],
                  properties={k: dict(type="string") for k in ("cause", "suggestion")})
    result = provider.generate("Türkçe olası neden ve çözüm önerisi. Kod üretme. "+json.dumps(summary), schema)
    if result["status"] == "PASS":
        with db:
            db.execute("UPDATE defects SET analysis=? WHERE fingerprint=?",
                       (json.dumps(result["data"]), key))
    return result


if __name__ == "__main__":
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("--false-positive", required=True)
    mark_false_positive(connect(), parser.parse_args().false_positive)
