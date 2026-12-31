"""Only local fixtures and fixed HTTP operations. Never evaluate scenario text."""
import http.client
import json
import os
from pathlib import Path
import re
import secrets
import subprocess
import time
import uuid

from generator import REPORTS, ROOT, RULES, LIVE, FIELDS, review, select, Blocked

KEYS = ["DR-01", "NFR-01", "NFR-02", "BR-01", "NFR-07"]
FIXTURES = ["tech", "expired", "add", "company", "first"]
ROUTES = {"login": ("POST", "/api/auth/giris"), "session": ("GET", "/api/auth/oturum"),
          "create": ("POST", "/api/sirket-admin/kullanicilar"),
          "detail": ("GET", "/api/bakimlar/1"),
          "faults": ("GET", "/api/arizalar?sayfa=1"),
          "checklist": ("GET", "/api/denetimler/planlama/kontrol-listeleri?asansor=1&tur=Genel"),
          "finance": ("GET", "/api/super-admin/sirketler/finans/ozet"),
          "list": ("GET", "/api/bakimlar?sayfa=1")}
PASSWORD = secrets.token_hex(16)+"aA9!"
USERS = "SELECT md5(string_agg(to_jsonb(k)::text,',' ORDER BY id)) FROM kullanicilar k;"


def require(condition, reason):
    if not condition:
        raise Blocked(reason)


def db(sql):
    cluster = Path(os.environ["AGENT_CLUSTER"]).resolve()
    port = int(os.environ["PDD_IZOLE_PORT"])
    marker = (cluster/"postmaster.pid").read_text().splitlines()
    require(cluster.name == "pg" and cluster.parent.name.startswith("liftsafe-")
            and Path(marker[1]).resolve() == cluster and int(marker[3]) == port
            and port != 5432, "cluster_identity")
    # resolve() changes Windows path casing. Use PostgreSQL's verified spelling for SQL equality.
    cmd = [os.environ["AGENT_PG"], "-XqAtw", "-v", "ON_ERROR_STOP=1",
           "-v", "VERBOSITY=sqlstate", "-v", "cluster="+marker[1], "-h", "127.0.0.1",
           "-p", str(port), "-U", "pdd044", "-d", "pdd044_test"]
    env = {k: os.environ[k] for k in ("SystemRoot", "PGPASSWORD")}
    env.update(PGCLIENTENCODING="UTF8", PGCONNECT_TIMEOUT="5")
    guard = r"""SELECT current_database()='pdd044_test' AND
        current_setting('data_directory')=:'cluster' AS safe \gset
\if :safe
BEGIN;
"""
    script = guard + sql + "\nCOMMIT;\n\\else\n\\echo CLUSTER_MISMATCH\nSELECT 1/0;\n\\endif\n"
    proc = subprocess.run(cmd, input=script, capture_output=True, env=env, timeout=10,
                          encoding="utf8", errors="replace")
    if proc.returncode:
        if proc.stdout.strip() == "CLUSTER_MISMATCH":
            raise Blocked("fixture_database:cluster_identity")
        # Never include raw stderr, SQL or credentials in reports.
        state = re.search(r":\s*([0-9A-Z]{5})\s*$", proc.stderr)
        detail = "connection" if proc.returncode == 2 else "psql"
        if state:
            detail = "sqlstate_" + state[1]
        raise Blocked("fixture_database:" + detail)
    return proc.stdout.strip()


def request(op, token=None, body=None):
    method, path = ROUTES[op]
    connection = http.client.HTTPConnection("127.0.0.1", 8085, timeout=5)
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer "+token
    try:
        connection.request(method, path, json.dumps(body) if body else None, headers)
        response = connection.getresponse()
        raw = response.read()
        return response.status, json.loads(raw) if raw else {}
    finally:
        connection.close()


def credentials(name):
    return {"eposta": name+"@example.org", "parola": PASSWORD}


def login(name):
    status, data = request("login", body=credentials(name))
    company = 2 if name == "b" else 1
    role = "TEKNISYEN" if name == "t" else "SIRKET_ADMIN"
    require(status == 200 and data.get("token") and
            data["kullanici"]["sirket"]["id"] == company and
            role in data["kullanici"]["roller"], "login_precondition")
    return data["token"]


def add(token, name):
    return request("create", token, dict(istekId=str(uuid.uuid4()), parola=PASSWORD,
                   parolaTekrari=PASSWORD, bilgiler=dict(ad=name, soyad="Test", roller=["TEKNISYEN"])))


def links(e):
    status, data = add(login("a"), "Ada")
    stored = db("""SELECT k.id,k.sirket_id,r.ad FROM kullanicilar k
        JOIN kullanici_rolleri kr ON kr.kullanici_id=k.id JOIN roller r ON r.id=kr.rol_id
        WHERE k.kayit_istegi IS NOT NULL;""")
    uid = data.get("kullaniciNo")
    ok = type(uid) is int and stored == f"{uid}|1|TEKNISYEN"
    e.update(http=status, stored_role_and_company_match=ok)
    return status == 201 and ok


def expired(e):
    token = login("a")
    status, data = request("session", token)
    require(status == 200 and data.get("eposta") == "a@example.org", "fresh_session")
    e.update(before=status, ttl_seconds=6)
    # Do not count an early authentication failure as proof of expiry.
    expires = time.monotonic() + e["ttl_seconds"]
    deadline = expires + 1
    while True:
        now = time.monotonic()
        if now >= deadline:
            break
        time.sleep(expires-now if now < expires else min(0.25, deadline-now))
        status, data = request("session", token)
        if status != 200:
            break
        require(data.get("eposta") == "a@example.org", "session_identity")
    e.update(after=status, identity_returned=bool(data.get("eposta") or data.get("token")))
    return status == 401 and not e["identity_returned"]


def restricted(e):
    token = login("t")
    before = db(USERS)
    require(bool(before), "empty_users")
    status, _ = add(token, "Ece")
    e.update(http=status, users_unchanged=before == db(USERS))
    return status == 403 and e["users_unchanged"]


def inactive(e, fixture="company"):
    table = {"account": "kullanicilar", "company": "sirketler"}[fixture]
    login("b")
    try:
        require(db(f"UPDATE {table} SET aktif=false WHERE id=2 AND aktif RETURNING id;") == "2",
                "inactive_fixture")
        status, data = request("login", body=credentials("b"))
        e.update(active_http=200, inactive_http=status, token_returned=bool(data.get("token")))
        return status in (401, 403) and not e["token_returned"]
    finally:
        require(db(f"UPDATE {table} SET aktif=true WHERE id=2 RETURNING id;") == "2", "restore")


def tenant(e, op="list", prefix="BK-"):
    for name, number in [("b", prefix+"2"), ("a", prefix+"1")]:
        status, data = request(op, login(name))
        rows = data.get("kayitlar", [])
        own = [row["numara"] for row in rows] == [number]
        e[name] = dict(http=status, rows=len(rows), own_only=own, total=data.get("toplam"),
                       page=data.get("sayfa"))
    ok = all(v == dict(http=200, rows=1, own_only=True, total=1, page=1) for v in e.values())
    e["own_only"] = ok
    return ok


CHECKS = dict(zip(KEYS, (links, expired, restricted, inactive, tenant), strict=True))


def maintenance(e):
    before, own = request("detail", login("a"))
    after, foreign = request("detail", login("b"))
    e.update(before=before, after=after, own_match=own.get("numara") == "BK-1",
             disclosed="BK-1" in json.dumps(foreign))
    return before == 200 and e["own_match"] and after == 404 and not e["disclosed"]


def checklist(e):
    before, active = request("checklist", login("a"))
    try:
        require(db("UPDATE denetim_sablonlari SET aktif=false WHERE sirket_id=1 AND aktif RETURNING id;") == "1",
                "audit_fixture")
        after, hidden = request("checklist", login("a"))
        e.update(before=before, after=after, template_found="Kapi" in json.dumps(active), hidden=hidden == [])
        return before == after == 200 and e["template_found"] and e["hidden"]
    finally:
        require(db("UPDATE denetim_sablonlari SET aktif=true WHERE id=1 RETURNING id;") == "1", "restore")


def identity(e):
    status, data = request("session", login("a"))
    e.update(http=status, own_match=data.get("eposta") == "a@example.org")
    return status == 200 and e["own_match"]


def finance(e):
    status, data = request("finance", login("a"))
    e.update(http=status, denied=status == 403)
    return e["denied"]


CHECKS.update({"FR-17": maintenance, "FR-08": lambda e: tenant(e, "faults", "AR-"),
               "FR-09": checklist, "FR-01": identity, "V-Platform yönetimi": finance})


def validate_batch(cases, candidates, gaps):
    keys = [c["requirement"] for c in cases]
    pinned = {g["id"] for g in gaps["scenarios"] if g.get("regression")}
    require(len(keys) == len(set(keys)) == 5 and pinned <= set(keys) <= set(candidates), "invalid_selection")
    raw = [{field: c[field] for field in FIELDS} for c in cases]
    require(review(keys, raw) == (cases, []) and all(c["data"] in LIVE[c["requirement"]] for c in cases),
            "invalid_batch")
    return keys


def execute(i, case, ready, keys=KEYS):
    start = time.monotonic()
    key = keys[i]
    evidence = {}
    expected = RULES[key][-1]
    status = "BLOCKED"
    try:
        require(ready is True, ready)
        raw = {field: case[field] for field in FIELDS}
        valid, errors = review([key], [raw], order=keys)
        require(not errors and valid == [case] and
                case["data"] in LIVE[key], "unsupported_case")
        ok = inactive(evidence, case["data"]) if key == "BR-01" else CHECKS[key](evidence)
        status = "PASS" if ok else "FAIL"
        actual = expected if ok else "expectation_not_met"
    except Blocked as error:
        actual = str(error)
    except (OSError, http.client.HTTPException, subprocess.SubprocessError, ValueError,
            KeyError, TypeError, AttributeError) as error:
        actual = type(error).__name__
    return dict(id=f"S{i+1}", requirement=key, expected=expected, actual=actual, status=status,
                elapsed_ms=round((time.monotonic()-start)*1000), evidence=evidence)


def main():
    from datetime import datetime, timezone
    from reporting import publish
    start = time.monotonic()
    cases = {}
    keys = KEYS
    try:
        source = json.loads((REPORTS/"scenarios.json").read_text("utf8"))
        cases = {c["id"]: c for c in source["scenarios"]}
        require(source["generation"] == "GENERATED" and len(cases) == len(source["scenarios"]) == 5
                and set(cases) == {"S1","S2","S3","S4","S5"}, "invalid_batch")
        inputs = [json.loads((REPORTS/(n+".json")).read_text("utf8")) for n in ("requirements","inventory","gaps")]
        keys = validate_batch(source["scenarios"], select(*inputs, live=True), inputs[2])
        setup = "\\set pw '"+PASSWORD+"'\n"+(ROOT/"fixtures.sql").read_text("utf8")
        require(db(setup) == "2", "maintenance_fixture")
        ready = True
    except Exception as error:
        ready = str(error) if isinstance(error, Blocked) else type(error).__name__
    results = [execute(i, cases.get(f"S{i+1}"), ready, keys) for i in range(len(keys))]
    status = next((s for s in ("FAIL", "BLOCKED") if any(r["status"] == s for r in results)), "PASS")
    report = dict(status=status, elapsed_ms=round((time.monotonic()-start)*1000), results=results,
                  run_id=uuid.uuid4().hex, at=datetime.now(timezone.utc).isoformat())
    (REPORTS/"execution-results.json").write_text(json.dumps(report, indent=2), encoding="utf8")
    print(json.dumps(report))
    return int(publish()["gate"] != "PASS")


if __name__ == "__main__":
    raise SystemExit(main())
