"""Local failure evidence. Only fixed diagnostic labels may leave the node."""
from contextlib import closing
import hashlib
import json
import os
import re
import subprocess
import zlib
from xml.etree import ElementTree as ET

from agent import Blocked, Groq, ROOT
from generator import REPORTS
from memory import connect
from review_box import check

TARGET = ROOT.parent/"backend/target"
ENV = {"BindException", "UnknownHostException", "ConnectException", "SessionNotCreatedException",
       "NoSuchDriverException", "OutOfMemoryError", "NoClassDefFoundError"}
TEST = {"UnnecessaryStubbingException", "InvalidUseOfMatchersException", "ParameterResolutionException",
        "MissingMethodInvocationException"}
APP = {"NullPointerException", "ArithmeticException", "IndexOutOfBoundsException",
       "ClassCastException", "IllegalStateException"}
ASSERT = {"AssertionFailedError", "AssertionError", "ComparisonFailure"}
TYPES = ENV | TEST | APP | ASSERT | {"TimeoutException", "NoSuchElementException", "StaleElementReferenceException"}
FRAME = re.compile(r"\bat (com\.liftsafe\.[\w.$]+)\.[\w$<>]+\(([\w$]+\.java):(\d+)\)")
REPAIR_ID = "com.liftsafe.service.DosyaBicimiTest#guvenliEtiketOlusturulmali"
RELATIVE = "src/test/java/com/liftsafe/service/DosyaBicimiTest.java"
BAD = '"a".repeat(30) + ".PDF"'
GOOD = '"a".repeat(300) + ".PDF"'
BODY = r'''        assertEquals("rapor___1.pdf", DosyaBicimi.temizAd("../../klasor\\rapor:\r\n1.pdf"));
        assertEquals("dosya", DosyaBicimi.temizAd("../"));
        assertEquals("dosya", DosyaBicimi.temizAd(null));
        assertEquals("a".repeat(251) + ".PDF", DosyaBicimi.temizAd("a".repeat(300) + ".PDF"));'''


def digest(value):
    return hashlib.sha256(value.encode()).hexdigest()


def reference(db, job, number):
    if not number or not db.execute("SELECT 1 FROM sqlite_master WHERE name='coverage_snapshots'").fetchone():
        return None
    row = db.execute("SELECT payload FROM coverage_snapshots WHERE job=? AND build=?",
                     (job, number)).fetchone()
    return json.loads(zlib.decompress(row[0])) if row else None


def exceptions(text):
    return set(re.findall(r"\b[A-Za-z]+(?:Exception|Error)\b", text)) & TYPES


def restoration(source, expected):
    if (source.count(BAD) != 1 or BODY.replace(GOOD, BAD) not in source
            or digest(source.replace(BAD, GOOD)) != expected):
        raise Blocked("not_exact_restoration")
    return source.replace(BAD, GOOD)


def records(target):
    for folder in ("surefire-reports", "failsafe-reports"):
        for path in sorted((target/folder).glob("TEST-*.xml")):
            for case in ET.parse(path).iter("testcase"):
                issues = [e for e in case if e.tag in ("failure","error","flakyFailure","flakyError",
                                                       "rerunFailure","rerunError")]
                yield case, issues


def source_changed(target, old, path):
    previous = old.get("files", {}).get(path) if old else None
    file = target.parent/"src/main/java"/path
    if previous is None or not file.is_file():
        return None
    return previous != [digest(line.strip())[:32] for line in file.read_text("utf-8-sig").splitlines()]


def scan(target, old, changes):
    result, passed = [], set()
    logs = []
    for path in [*target.glob("*.log"), *(target/"logs").glob("*.log")]:
        if not path.is_symlink():
            with path.open("rb") as stream:
                stream.seek(max(0, path.stat().st_size-512000))
                logs.extend(stream.read().decode("utf8", "replace").splitlines())
    for case, issues in records(target):
        cls, name = case.get("classname", ""), case.get("name", "")
        key = cls+"#"+name
        if not issues:
            if case.find("skipped") is None:
                passed.add(digest(key))
            continue
        method = re.split(r"[\[(]", name)[0]
        valid = re.fullmatch(r"com\.liftsafe(?:\.[\w$]+)+", cls) and method.isidentifier()
        label = cls+"#"+method if valid else "case-"+digest(key)[:12]
        group = "selenium" if cls.endswith("E2E") or ".e2e." in cls else (
            "integration" if cls.endswith("IT") or ".integration." in cls else "unit")
        tree = "e2e" if group == "selenium" else "test"
        relative = "src/"+tree+"/java/"+cls.split("$")[0].replace(".", "/")+".java" if valid else ""
        file = target.parent/relative
        text = file.read_text("utf-8-sig") if file.is_file() else ""
        prior = old.get("test_hashes", {}).get(relative) if old else None
        known = key in old["tests"] if old else None
        test_changed = "backend/"+relative in changes or bool(prior and digest(text) != prior)
        hard = [e for e in issues if e.tag in ("failure", "error", "rerunFailure", "rerunError")]
        error = (hard or issues)[0]
        trace = error.get("type", "")+"\n"+"\n".join(error.itertext())
        causes = re.findall(r"(?m)^\s*Caused by:\s*([\w.$]+)", trace)
        if causes:
            trace = trace.rsplit("Caused by:", 1)[-1]
        signals = exceptions(trace)
        frames = FRAME.findall(trace)
        app = [c.split("$")[0].replace(".", "/")+".java" for c, _, _ in frames
               if (target.parent/"src/main/java"/(c.split("$")[0].replace(".", "/")+".java")).is_file()]
        related = sorted({"backend/src/main/java/"+p for p in app
                          if "backend/src/main/java/"+p in changes or source_changed(target, old, p)})
        outputs = "\n".join(case.findtext(t, "") for t in ("system-out", "system-err"))
        outputs += "\n"+"\n".join(line for line in logs if valid and cls+"."+method in line)
        log_signals = exceptions(outputs)
        screen = "UNAVAILABLE"
        if group == "selenium" and valid:
            path = target/"failure-screens"/(cls+"."+method+".screen")
            if path.is_file():
                value = path.read_text("ascii").strip()
                if value in ("UNIFORM", "NON_UNIFORM"):
                    screen = value
        category, repairable = "UNKNOWN", False
        if not hard and case.find("skipped") is None:
            category = "FLAKY"
        elif signals & ENV or (signals == {"TimeoutException"} and log_signals & ENV):
            category = "ENVIRONMENT"
        elif app and signals & APP and frames[0][0].split("$")[0].replace(".", "/")+".java" in app:
            category = "APPLICATION"
        elif not app and signals & TEST:
            category = "TEST"
        elif (known and test_changed and label == REPAIR_ID and not app and signals & ASSERT
              and source_changed(target, old, "com/liftsafe/service/DosyaBicimi.java") is False
              and not any(p.endswith("/DosyaBicimi.java") for p in changes)):
            try:
                restoration(text, prior)
                category, repairable = "TEST", True
            except Blocked:
                pass
        result.append(dict(id=digest(key), test=label, group=group, category=category, signals=sorted(signals),
                           logs=sorted(log_signals), screen=screen, passed_before=known, changed_test=test_changed,
                           changed_frames=related[:5], frames=[f+":"+n for _,f,n in frames[:5]],
                           retry_pass=not hard, repairable=repairable))
    return result, passed


def remember(db, job, build, rows, passed):
    db.execute("""CREATE TABLE IF NOT EXISTS test_incidents(
        job TEXT, id TEXT, category TEXT, state TEXT, hits INTEGER, last_build INTEGER,
        test TEXT, PRIMARY KEY(job,id))""")
    with db:
        for row in rows:
            db.execute("""INSERT INTO test_incidents VALUES(?,?,?,'OPEN',1,?,?)
                ON CONFLICT(job,id) DO UPDATE SET category=excluded.category,
                state=CASE WHEN state='RESOLVED' THEN 'REOPENED' ELSE 'KNOWN' END,
                hits=hits+1,last_build=excluded.last_build WHERE last_build<excluded.last_build""",
                       (job,row["id"],row["category"],build,row["test"]))
            row["state"], row["hits"] = db.execute(
                "SELECT state,hits FROM test_incidents WHERE job=? AND id=?", (job,row["id"])).fetchone()
        db.executemany("""UPDATE test_incidents SET state='RESOLVED',last_build=?
            WHERE job=? AND id=? AND last_build<? AND state!='RESOLVED'""",
                       ((build,job,key,build) for key in passed))


def analyze():
    job, build = os.environ["JOB_NAME"], int(os.environ["BUILD_NUMBER"])
    number = int(os.environ["LIFTSAFE_BASELINE"])
    if not job or not 0 <= number < build:
        raise ValueError("Invalid build")
    changes = set((REPORTS/"changes.txt").read_text("utf-8-sig").splitlines())
    with closing(connect()) as db:
        old = reference(db,job,number)
        rows, passed = scan(TARGET,old,changes)
        remember(db,job,build,rows,passed)
    if rows:
        publish(dict(job=job, build=build, baseline=number if old else None, failures=rows,
                     gate="BLOCKED", calls=0, tokens=0))


def publish(report):
    (REPORTS/"failures.json").write_text(json.dumps(report,indent=2),"utf8")
    path = REPORTS/"results.json"
    data = json.loads(path.read_text("utf8")) if path.exists() else {}
    data.update(gate="BLOCKED", reason="test_failure", incidents=report)
    path.write_text(json.dumps(data,indent=2),"utf8")
    if "counts" not in data:
        data.update(coverageOnly=True, counts={}, requirements={}, results=[])
        if (REPORTS/"coverage-diff.json").exists():
            data["coverage"] = json.loads((REPORTS/"coverage-diff.json").read_text("utf8"))
    page = (ROOT/"dashboard.html").read_text("utf8").replace("__REPORT__",json.dumps(data).replace("<",r"\u003c"))
    (REPORTS/"index.html").write_text(page,"utf8")


def read_current():
    report = json.loads((REPORTS/"failures.json").read_text("utf8"))
    if report["job"] != os.environ["JOB_NAME"] or report["build"] != int(os.environ["BUILD_NUMBER"]):
        raise Blocked("stale_diagnosis")
    return report


def advise():
    report = read_current()
    if (REPORTS/"scenarios.json").exists():
        raise Blocked("separate_generation_path")
    with (REPORTS/"diagnosis.lock").open("x") as lock:
        lock.write("reserved")
    groups = {}
    for row in sorted(report["failures"], key=lambda x:not x["repairable"]):
        groups.setdefault(row["category"], row)
    options = {"APPLICATION":["check_service_contract","inspect_exception_origin"],
               "ENVIRONMENT":["check_dependencies","verify_runtime"],
               "UNKNOWN":["collect_evidence"], "FLAKY":["check_timing","check_isolation"],
               "TEST":["check_fixture","check_mock_setup"]}
    props, evidence = {}, {}
    for category, row in groups.items():
        actions = options[category]+(["restore_input"] if row["repairable"] else [])
        props[category] = dict(type="string",enum=actions)
        evidence[category] = {key:row[key] for key in ("group","signals","logs","screen","passed_before",
                                                        "changed_test","retry_pass","repairable")}
        evidence[category]["changed_app_frame"] = bool(row["changed_frames"])
    schema = dict(type="object",properties=props,required=list(props),additionalProperties=False)
    result = Groq(retry=False).generate("Choose the most evidence-supported action per example. "
        "restore_input restores the exact last successful fixture only. "+json.dumps(evidence,separators=(",",":")),schema)
    report.update(calls=result["calls"],tokens=result["tokens"],advice_status=result["status"],
                  unknown_usage=result.get("unknown_usage", False))
    for category, row in groups.items():
        row["action"] = result.get("data",{}).get(category)
    publish(report)


def repair():
    report = read_current()
    for row in report["failures"]:
        if row.get("action") != "restore_input":
            continue
        try:
            if row["category"] != "TEST" or not row["repairable"] or row["test"] != REPAIR_ID:
                raise Blocked("unsupported_repair")
            with closing(connect()) as db:
                old = reference(db, report["job"], report["baseline"])
            if source_changed(TARGET, old, "com/liftsafe/service/DosyaBicimi.java") is not False:
                raise Blocked("application_not_verified")
            original = (TARGET.parent/RELATIVE).read_text("utf-8-sig")
            restoration(original, old["test_hashes"][RELATIVE])
            source = ('package com.liftsafe.service;\nimport static org.junit.jupiter.api.Assertions.*;\n'
                      'class ReviewTest {\n    @org.junit.jupiter.api.Test void check() {\n'+BODY+'\n    }\n}\n')
            check("repair", source, broken=source.replace(GOOD, BAD))
            dest = REPORTS/"repairs"
            dest.mkdir(exist_ok=True)
            with (dest/"ReviewTest.java").open("x",encoding="utf8") as file:
                file.write(source)
            row["repair_sha256"] = digest(source)
            row["repair"] = "REVIEW_ONLY"
        except (Blocked, OSError, TypeError, KeyError, subprocess.SubprocessError) as exc:
            row["repair"] = str(exc) if isinstance(exc,Blocked) else type(exc).__name__
    publish(report)
