"""One bounded operation per child process. No Jenkins, deployment or application commands."""
import os
import sys
from pathlib import Path
from collections import Counter
from contextlib import closing
import shutil
import sqlite3
import time
from tempfile import TemporaryDirectory

sys.path.insert(0, str(Path(__file__).resolve().parent))
from core import AGENT, BUILDS, DB, PLANS, RUNS, archives, busy, lock, read, write


def require(condition, reason):
    if not condition:
        raise RuntimeError(reason)


def run(folder, scratch):
    state = read(folder, "state")
    source = state["source"]
    plan = PLANS[state["task"]]
    archive = BUILDS / str(source) / "archive"
    backend = scratch / "backend"
    target = backend / "target"
    os.environ.update(LIFTSAFE_AGENT_DB=str(DB), JOB_NAME="LiftSafe-Panel", BUILD_NUMBER=folder.name,
                      WORKSPACE=str(AGENT.parent), REVIEW_TESTS="true")
    sys.path.insert(0, str(AGENT))
    import generator
    generator.REPORTS = folder
    import analysis, inventory, failures, proposals, ci, memory
    require(source in archives(), "Tamamlanmış arşiv bulunamadı.")
    diff = read(archive / "ai-agent/reports", "coverage-diff")
    state.update(status="RUNNING", steps=[], start=time.time())
    for step in plan:
        state.update(current=step)
        write(folder, "state", state)
        require(not busy(), "Jenkins çalışıyor veya durumu doğrulanamadı.")
        start = time.monotonic()
        outcome = "PASS"
        if step == "inventory":
            for tree in ("test", "e2e"):
                src = AGENT.parent/"backend/src"/tree
                for java in src.rglob("*.java"):
                    dest = backend/"src"/tree/java.relative_to(src)
                    dest.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copyfile(java, dest)
            original = archive/"backend/target"
            for pattern in ("surefire-reports/TEST-*.xml", "failsafe-reports/TEST-*.xml",
                            "site/jacoco/jacoco.xml", "*.log"):
                for file in original.glob(pattern):
                    dest = target/file.relative_to(original)
                    dest.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copyfile(file, dest)
            tests, excluded = inventory.inventory(target)
            require(tests and not excluded, "JUnit envanteri eksik veya eşleşmeyen kayıt var.")
            counts = Counter(x["group"] for x in tests.values())
            write(folder, "inventory", dict(counts=counts, tests=tests, excluded=[]))
        elif step == "gaps":
            entries = inventory.catalog()
            gaps = analysis.analyze(entries, tests, diff.get("paths", []), memory.regressions())
            for tid, case in tests.items():
                for field, key in [("requirements", "evidence"), ("indirect", "indirect")]:
                    case[field] = [g["id"] for g in gaps if tid in g[key]]
            write(folder, "inventory", dict(counts=counts, tests=tests, excluded=[]))
            write(folder, "requirements", entries)
            write(folder, "gaps", dict(counts=Counter(g["status"] for g in gaps), scenarios=gaps))
        elif step == "errors":
            issues, passed = failures.scan(target, None, set(diff.get("paths", [])))
            with closing(memory.connect()) as db:
                failures.remember(db, "LiftSafe-Panel", source, issues, passed)
            write(folder, "failures", dict(failures=issues))
            if issues:
                outcome = "FAIL"
        elif step == "generate":
            require(os.getenv("GROQ_API_KEY", "").strip(), "Groq anahtarı tanımlı değil.")
            require(counts >= Counter(unit=310, integration=103, selenium=50)
                    and all(t["status"] == "pass" for t in tests.values()), "Başarılı test envanteri gerekli.")
            xml = target/"site/jacoco/jacoco.xml"
            require(xml.is_file() and diff and not any(f["critical"] for f in diff["findings"]),
                    "Geçerli JaCoCo ve kapsam karşılaştırması gerekli.")
            write(folder, "coverage-diff", diff)
            # Only the proposal selector needs an alternate evidence tree.
            proposals.ROOT = scratch/"ai-agent"
            try:
                target_id = state.get("target")
                if target_id:
                    require(target_id in entries and any(rule[0] == target_id for rule in proposals.RULES.values()),
                            "Desteklenmeyen gereksinim.")
                    client = ci.Groq()
                    archived = set()
                    for build in archives():
                        prior_item = read(BUILDS/str(build)/"archive/ai-agent/reports", "proposals")
                        if prior_item.get("status") == "accepted":
                            archived.add(prior_item.get("kind"))
                    item = proposals.propose(client, {"scenarios": gaps}, diff, target_id, archived=archived)
                    write(folder, "scenarios", dict(scenarios=[], calls=client.calls, tokens=client.tokens,
                                                    unknown_usage=client.unknown))
                    if item["status"] != "pending":
                        write(folder, "proposals", item)
                        raise RuntimeError("Uygun benzersiz aday yok veya üretim reddedildi.")
                    import json
                    (folder/"proposal.tmp").write_text(json.dumps(item), "utf8")
                else:
                    ci.generate(True)
            finally:
                os.environ.pop("GROQ_API_KEY", None)
            import json
            pending = json.loads((folder/"proposal.tmp").read_text("utf8"))
            if pending["status"] == "pending":
                preview = proposals.render(pending["kind"], pending["body"])
                (folder/"preview.java").write_text(preview, "utf8")
            elif state["task"] == "generate":
                item = proposals.verify()
                require(proposals.gate(item), "Java önerisi güvenlik veya bütçe kontrolünü geçmedi.")
        elif step == "verify":
            os.environ.pop("GROQ_API_KEY", None)
            if state["task"] == "verify":
                prior = RUNS / str(int(state["prior"]))
                previous = read(prior, "state")
                require(previous.get("source") == source and previous.get("status") == "PASS"
                        and previous.get("task") == "generate", "Doğrulanacak üretim bulunamadı.")
                require((prior/"preview.java").is_file(), "Doğrulanabilir Java adayı yok.")
                import json
                candidate = json.loads((prior/"proposal.tmp").read_text("utf8"))
                require(candidate.get("status") == "pending" and
                        proposals.RULES[candidate["kind"]][0] == candidate["requirement"] and
                        previous.get("target") in (None, candidate["requirement"]) and
                        proposals.render(candidate["kind"], candidate["body"]) == (prior/"preview.java").read_text("utf8"),
                        "Önizleme değişti.")
                (prior/"proposal.tmp").rename(folder/"proposal.tmp")
            item = proposals.verify()
            require(proposals.gate(item) and item["status"] == "accepted",
                    "Mutasyon doğrulanmadı. Öneri ayrıntılarını inceleyin.")
        state["steps"].append(dict(step=step, status=outcome, seconds=round(time.monotonic()-start, 3)))
        write(folder, "state", state)
        if outcome == "FAIL":
            return "FAIL"
    return "PASS"


def main():
    folder = RUNS / str(int(sys.argv[1]))
    result, reason = "BLOCKED", ""
    try:
        with lock(), TemporaryDirectory(dir=folder) as scratch:
            result = run(folder, Path(scratch))
    except RuntimeError as exc:
        reason = str(exc) if type(exc) is RuntimeError else "Ajan güvenlik kontrolü işlemi durdurdu."
    except (Exception, SystemExit) as exc:
        reason = "İşlem tamamlanamadı · " + type(exc).__name__
    state = read(folder, "state")
    state.update(status=result, reason=reason, seconds=round(time.time()-state["start"], 2))
    write(folder, "state", state)
    with closing(sqlite3.connect(DB)) as db, db:
        db.execute("CREATE TABLE IF NOT EXISTS panel_runs(start REAL,source INTEGER,status TEXT,seconds REAL)")
        db.execute("INSERT INTO panel_runs VALUES(?,?,?,?)", (state["start"], state["source"], result, state["seconds"]))


if __name__ == "__main__":
    main()
