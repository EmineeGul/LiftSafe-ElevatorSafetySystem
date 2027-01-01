"""One publication attempt per reviewed change. Never merge or update main."""
import base64
from contextlib import closing
from http.client import HTTPSConnection
import json
import os
import re

import failures as f
import proposals as p
from memory import connect


def candidate(db):
    if (p.REPORTS/"failures.json").exists():
        report = f.read_current()
        if len(report["failures"]) != 1 or report["gate"] != "BLOCKED":
            return
        row = report["failures"][0]
        if (row.get("repair") != "REVIEW_ONLY" or row["category"] != "TEST"
                or row["test"] != f.REPAIR_ID or not row["repairable"]
                or row["action"] != "restore_input" or row["changed_frames"]
                or not row["passed_before"] or not row["changed_test"] or row["retry_pass"]):
            return
        review = (p.REPORTS/"repairs/ReviewTest.java").read_text("utf8")
        if (f.BODY not in review or f.digest(review) != row.get("repair_sha256")
                or not db.execute("""SELECT 1 FROM test_incidents WHERE job=? AND id=? AND last_build=?
                    AND test=? AND category='TEST' AND state!='RESOLVED'""",
                    (report["job"], row["id"], report["build"], f.REPAIR_ID)).fetchone()):
            return
        old = f.reference(db, report["job"], report["baseline"])
        if f.source_changed(f.TARGET, old, "com/liftsafe/service/DosyaBicimi.java") is not False:
            return
        original = (f.TARGET.parent/f.RELATIVE).read_text("utf-8-sig")
        fixed = f.restoration(original, old["test_hashes"][f.RELATIVE])
        return ("repair", f.digest(f.REPAIR_ID+fixed), "NFR-03", "backend/"+f.RELATIVE,
                fixed, "Fixture truncated to 30 characters. Restore 300 without changing assertions.",
                str(int(report["tokens"])) + (" known (partial)" if report.get("unknown_usage") else ""))

    if os.getenv("LIFTSAFE_GATE_PASSED") != "true" or not (p.REPORTS/"proposals.json").exists():
        return
    item = json.loads((p.REPORTS/"proposals.json").read_text("utf8"))
    if item["status"] != "accepted" or not p.gate(item):
        return
    kind = item["kind"]
    req, _, _, pattern, values = p.RULES[kind]
    # The mock DOM fixture exists only inside review_box.
    if kind == "selenium" or req != item["requirement"]:
        return
    key = p.fingerprint(kind)
    if not db.execute("SELECT 1 FROM proposals WHERE job=? AND build=? AND fingerprint=? AND status='accepted'",
                      (item["job"], item["build"], key)).fetchone():
        return
    source = (p.REPORTS/"review/ReviewTest.java").read_text("utf8")
    if not any(source == p.render(kind, p.BODIES[kind].replace("VALUE", v)) for v in values):
        return
    name = "Agent"+kind.capitalize()+"Test"
    for tree in ("test", "e2e"):
        for path in (f.TARGET.parent/"src"/tree).rglob("*.java"):
            if path.stem == name or re.search(pattern, path.read_text("utf-8-sig")):
                return
    usage = json.loads((p.REPORTS/"scenarios.json").read_text("utf8"))
    tokens = str(int(usage["tokens"])) + (" known (partial)" if usage["unknown_usage"] else "")
    return ("missing", key, req, "backend/src/test/java/com/liftsafe/service/"+name+".java",
            source.replace("class ReviewTest {", "class "+name+" {"),
            "Missing "+kind+" boundary coverage. Add "+name+".", tokens)


class Denied(Exception):
    pass


def github(repo, method, path, data=None):
    token = os.environ.get("LS_PR_TOKEN")
    if not token:
        raise Denied
    with closing(HTTPSConnection("api.github.com", timeout=12)) as conn:
        conn.request(method, "/repos/"+repo+path, None if data is None else json.dumps(data),
                     {"Authorization":"Bearer "+token, "User-Agent":"LiftSafe-Jenkins",
                      "Content-Type":"application/json", "Accept":"application/vnd.github+json"})
        res = conn.getresponse()
        if res.status in (401, 403):
            raise Denied
        if res.status not in (200, 201):
            raise ValueError
        return json.load(res)


def publish(db, api=github):
    env = os.environ
    repo = env.get("LS_PR_REPO", "")
    sha = env.get("GIT_COMMIT", "")
    if (env.get("LS_PR_ENABLED") != "true" or env.get("LS_CI_MODE") != "FULL"
            or env.get("GIT_BRANCH") != "origin/main" or env.get("CHANGE_ID")
            or env.get("BRANCH_NAME", "main") != "main"
            or not re.fullmatch(r"[A-Za-z0-9-]+/[A-Za-z0-9_][A-Za-z0-9_.-]*", repo)
            or not re.fullmatch("[0-9a-f]{40}", sha)):
        return "disabled"
    change = candidate(db)
    if not change:
        return "ineligible"
    mode, key, req, path, source, reason, tokens = change
    branch = "ai/"+mode+"-"+key[:20]
    proof = "Docker javac + targeted JUnit PASS, assertion checked, mutation killed, allowlist + duplicate checks PASS"
    if mode == "repair":
        proof += ", original assertion failure reproduced, exact baseline restoration"
    build = int(env["BUILD_NUMBER"])
    title = f"[{req}] {mode} · {path.split('/')[-1]}"
    body = f"{req} · {reason}\n\n{proof}\n\nJenkins {env['JOB_NAME']} #{build} · Groq tokens {tokens}\n\nHuman review required."
    with db:
        db.execute("""CREATE TABLE IF NOT EXISTS agent_pr(
            repo TEXT, fingerprint TEXT, build INTEGER, branch TEXT, requirement TEXT,
            status TEXT, proof TEXT, url TEXT, revision TEXT, PRIMARY KEY(repo,fingerprint),
            UNIQUE(repo,revision))""")
        # A bot webhook may rebuild main with a different proposal on the same SHA.
        if not db.execute("INSERT OR IGNORE INTO agent_pr VALUES(?,?,?,?,?,'reserved',?,'',?)",
                          (repo.lower(), key, build, branch, req, proof, sha)).rowcount:
            return "duplicate"
    url = ""
    try:
        if api(repo, "GET", "/git/ref/heads/main")["object"]["sha"] != sha:
            raise ValueError
        payload = dict(branch=branch, message=title, content=base64.b64encode(source.encode()).decode())
        endpoint = "/contents/"+path
        if mode == "repair":
            remote = api(repo, "GET", endpoint+"?ref="+sha)
            raw = base64.b64decode(remote["content"])
            if (remote["type"] != "file" or raw.decode("utf-8-sig").replace("\r\n", "\n")
                    != source.replace(f.GOOD, f.BAD, 1) or raw.count(f.BAD.encode()) != 1):
                raise ValueError
            payload.update(sha=remote["sha"], content=base64.b64encode(
                raw.replace(f.BAD.encode(), f.GOOD.encode())).decode())
        api(repo, "POST", "/git/refs", dict(ref="refs/heads/"+branch, sha=sha))
        api(repo, "PUT", endpoint, payload)
        number = api(repo, "POST", "/pulls", dict(head=branch, base="main", title=title, body=body))["number"]
        if type(number) is not int or number <= 0:
            raise ValueError
        url = f"https://github.com/{repo}/pull/{number}"
        status = "opened"
    except Denied:
        status = "unauthorized"
    except Exception:
        # An ambiguous network failure may already have created a PR. Never replay.
        status = "failed"
    with db:
        db.execute("UPDATE agent_pr SET status=?, url=? WHERE repo=? AND fingerprint=?",
                   (status, url, repo.lower(), key))
    return status


if __name__ == "__main__":
    try:
        with closing(connect()) as db:
            result = publish(db)
            print("Agent PR", result)
            if result in ("failed", "unauthorized"):
                raise SystemExit(1)
    except Exception:
        raise SystemExit("Agent PR validation blocked") from None
