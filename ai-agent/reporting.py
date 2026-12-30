"""Rebuild the static dashboard from an execution artifact without running tests."""
from collections import Counter
from contextlib import closing
from datetime import datetime, timezone
import json

from agent import MODEL, ROOT
from generator import REPORTS, VERSION, RULES
from memory import connect, record, required


def read(name):
    return json.loads((REPORTS/(name+".json")).read_text("utf8"))


def quality_gate(cases, rows, counts, missing, batch, execution, defects):
    gate = "PASS"
    if (not cases or len(rows) != len(cases) or counts["BLOCKED"] or missing
            or batch["generation"] != "GENERATED" or execution["status"] != "PASS"
            or any(d["critical"] and d["state"] in ("KNOWN", "OPEN", "REOPENED") for d in defects)):
        gate = "BLOCKED"
    if counts["FAIL"]:
        gate = "FAIL"
    return gate


def build(db):
    execution = read("execution-results")
    batch = read("scenarios")
    gaps = read("gaps")
    priorities = {g["id"]: g["priority"] for g in gaps["scenarios"]}
    cases = {c["id"]: c for c in batch["scenarios"]}
    if len(cases) != len(batch["scenarios"]) or len({c["requirement"] for c in cases.values()}) != len(cases):
        raise ValueError("Duplicate scenario")
    at = execution.get("at") or datetime.fromtimestamp(
        (REPORTS/"execution-results.json").stat().st_mtime, timezone.utc).isoformat()
    run = execution.get("run_id") or "PDD-067-F"
    rows = []
    for result in execution["results"]:
        c = cases.get(result["id"])
        if not c or result["requirement"] != c["requirement"]:
            raise ValueError("Unmatched execution")
        key = c["requirement"]
        row = dict(c, **{"priority": priorities[key]})
        row.update(result)
        _, role, pre, action, fixtures, rule, expected = RULES[key]
        if (c["version"] != VERSION or c["data"] not in fixtures.split()
                or (role, pre, action, rule, expected) != tuple(c[k] for k in
                    ("role", "precondition", "action", "rule", "expected"))
                or result["expected"] != expected or row["status"] == "PASS" and
                (not row.get("evidence") or row["actual"] != expected)):
            row.update(status="BLOCKED", actual="invalid_evidence")
        rows.append(row)
    if len({r["id"] for r in rows}) != len(rows):
        raise ValueError("Duplicate execution")
    record(db, run, at, execution.get("elapsed_ms"), rows)
    defects = [dict(d) for d in db.execute("""SELECT fingerprint,requirement,rule,state,hits,
        first_seen,last_seen,analysis,critical FROM defects ORDER BY last_seen DESC""")]
    history = [dict(d) for d in db.execute("""SELECT fingerprint,at,scenario,status,state
        FROM occurrences JOIN runs ON runs.id=run ORDER BY at DESC""")]
    counts = Counter(row["status"] for row in rows)
    mandatory = required(db)
    missing = mandatory - {r["requirement"] for r in rows if r["status"] == "PASS"}
    gate = quality_gate(cases, rows, counts, missing, batch, execution, defects)
    attempts = [read(p.stem) for p in sorted(REPORTS.glob("067-E-attempt*.json"))]
    rejects = [r for a in attempts+[read("rejected")] for r in a["rejected"]
               if "position" in r]
    return dict(run=run, at=at, gate=gate, provider="Groq", model=MODEL,
                requirements=gaps["counts"], generated=len(cases), rejected=rejects,
                executed=counts["PASS"]+counts["FAIL"], results=rows, defects=defects,
                history=history, mandatory=sorted(mandatory), missing=sorted(missing),
                counts={s: counts[s] for s in ("PASS", "FAIL", "BLOCKED")},
                duration_ms=execution.get("elapsed_ms"), calls=batch.get("calls"),
                tokens=None if batch.get("unknown_usage") else batch.get("tokens"),
                known_tokens=batch.get("tokens"), cost=None,
                generation_ms=sum(a["elapsed_ms"] for a in attempts+[batch])
                if all(a.get("elapsed_ms") is not None for a in attempts+[batch]) else None)


def publish():
    with closing(connect()) as db:
        data = build(db)
    if (REPORTS/"coverage-diff.json").is_file():
        data["coverage"] = read("coverage-diff")
        if data["coverage"]["status"] == "BLOCKED" and data["gate"] == "PASS":
            data["gate"] = "BLOCKED"
    if (REPORTS/"proposals.json").is_file():
        data["proposal"] = read("proposals")
        if data["proposal"]["status"] == "rejected" and data["gate"] == "PASS":
            data["gate"] = "BLOCKED"
    if (REPORTS/"deployment.json").is_file():
        data["deployment"] = read("deployment")
    text = json.dumps(data, ensure_ascii=False, indent=2)
    page = (ROOT/"dashboard.html").read_text("utf8").replace("__REPORT__", text.replace("<", r"\u003c"))
    for name, content in (("results.json", text), ("index.html", page)):
        path = REPORTS/name
        temp = path.with_suffix(".tmp")
        temp.write_text(content, encoding="utf8")
        temp.replace(path)
    return data


if __name__ == "__main__":
    print(publish()["gate"])
