"""Compare checked-out Java sources and JUnit identities against one Jenkins SUCCESS."""
from contextlib import closing
from difflib import SequenceMatcher
import hashlib
import json
import os
import re
import tomllib
import zlib

from generator import ROOT, REPORTS
from inventory import inventory
from memory import connect


def limits():
    config = tomllib.loads((ROOT/"coverage.toml").read_text("utf8"))
    for name in ("line_drop", "branch_drop", "changed_min"):
        if type(config[name]) not in (int, float) or not 0 <= config[name] <= 100:
            raise ValueError(name)
    if type(config["missing_tests_max"]) is not int or config["missing_tests_max"] < 0:
        raise ValueError("missing_tests_max")
    return config


def percent(hit, total):
    return 100 * hit / total if total else None


def metrics(xml):
    values = {}
    for key in ("LINE", "BRANCH"):
        node = xml.find(f"counter[@type='{key}']")
        if node is None:
            values[key] = None
        else:
            hit = int(node.attrib["covered"])
            values[key] = percent(hit, hit + int(node.attrib["missed"]))
    return values


def snapshot(target, xml, tests):
    files = {}
    for path in (target.parent/"src/main/java").rglob("*.java"):
        lines = path.read_text("utf-8-sig").splitlines()
        files[path.relative_to(target.parent/"src/main/java").as_posix()] = [
            hashlib.sha256(line.strip().encode()).hexdigest()[:32] for line in lines]
    if not files or not tests:
        raise ValueError("Incomplete snapshot")
    test_hashes = {f.relative_to(target.parent).as_posix(): hashlib.sha256(f.read_text("utf-8-sig").encode()).hexdigest()
                   for tree in ("test", "e2e") for f in (target.parent/"src"/tree).rglob("*.java")}
    return dict(files=files, metrics=metrics(xml), tests=sorted(tests), test_hashes=test_hashes,
                revision=os.getenv("GIT_COMMIT"))


def missing_kind(target, key):
    cls, name = key.split("#", 1)
    file = cls.split("$")[0].replace(".", "/") + ".java"
    method = re.split(r"[(\[]", name)[0]
    for tree in ("test", "e2e"):
        source = target.parent/"src"/tree/"java"/file
        if source.is_file():
            if not method.isidentifier() or re.search(r"\b"+re.escape(method)+r"\s*\(", source.read_text("utf-8-sig")):
                return "missing_test"
    return "deleted_test"


def compare(target, xml, old, now, policy):
    findings = []
    result = dict(status="NO_BASELINE", current=now["metrics"], previous=None, delta={},
                  changed=None, findings=findings, limits=policy, revision=now["revision"])
    if old is None:
        return result
    result.update(status="PASS", previous=old["metrics"], reference_revision=old["revision"])
    for key, value in now["metrics"].items():
        before = old["metrics"][key]
        if before is None or value is None:
            continue
        delta = value - before
        result["delta"][key] = delta
        if delta < 0:
            findings.append(dict(kind="drop", subject=key, critical=-delta > policy[key.lower()+"_drop"] + 1e-9))
    missing = sorted(set(old["tests"]) - set(now["tests"]))
    for key in missing:
        findings.append(dict(kind=missing_kind(target, key), subject=key,
                             critical=len(missing) > policy["missing_tests_max"]))
    sources = {f"{pkg.get('name')}/{src.get('name')}".lstrip("/"): src
               for pkg in xml.findall("package") for src in pkg.findall("sourcefile")}
    hit = total = 0
    for path, lines in sorted(now["files"].items()):
        previous = old["files"].get(path, [])
        if previous == lines:
            continue
        diff = SequenceMatcher(None, previous, lines, autojunk=False)
        changed = {n for op, _, _, start, end in diff.get_opcodes() if op in ("insert", "replace")
                   for n in range(start+1, end+1)}
        if not changed:
            continue
        if path not in sources:
            findings.append(dict(kind="unmapped", subject=path, critical=False))
            continue
        uncovered = []
        for line in sources[path].findall("line"):
            nr = int(line.attrib["nr"])
            ci, mi = int(line.attrib["ci"]), int(line.attrib["mi"])
            if nr not in changed or not ci + mi:
                continue
            total += 1
            if ci:
                hit += 1
            else:
                uncovered.append(nr)
        if uncovered:
            findings.append(dict(kind="untested", subject=path, lines=uncovered,
                                 new=path not in old["files"], critical=False))
    rate = percent(hit, total)
    result["changed"] = dict(covered=hit, total=total, rate=rate)
    if rate is not None and rate < policy["changed_min"]:
        findings.append(dict(kind="low_changed", subject="JAVA", critical=True))
    if any(f["critical"] for f in findings):
        result["status"] = "BLOCKED"
    return result


def fingerprint(value):
    return hashlib.sha256(json.dumps(value, sort_keys=True).encode()).hexdigest()


def transition(old, now, job, build, reference):
    # Only until Jenkins records the first new successful FULL after #86.
    if not old or reference != 83 or build <= 86 or os.getenv("LS_CI_MODE") != "FULL":
        return False
    pin = json.loads((ROOT/"pdd090.json").read_text("utf8"))
    if (job != pin["job"] or reference != pin["reference"]
            or old["revision"] != pin["revision"] or old["metrics"] != pin["previous"]
            or fingerprint(old["tests"]) != pin["old_tests"]
            or any(fingerprint(now[k]) != pin[k] for k in ("tests", "files", "test_hashes"))):
        return False
    pin["metrics"] = {}
    for kind in ("LINE", "BRANCH"):
        counter = pin["jacoco_86"][kind]
        hit, missed = counter["covered"], counter["missed"]
        if type(hit) is not int or type(missed) is not int or hit <= 0 or missed < 0:
            raise ValueError("Invalid #86 JaCoCo counter")
        pin["metrics"][kind] = percent(hit, hit + missed)
    return pin


def evaluate(db, target, xml, tests, job, build, reference, policy):
    if not job or not 0 <= reference < build:
        raise ValueError("Invalid Jenkins identity")
    now = snapshot(target, xml, tests)
    with db:
        db.execute("""CREATE TABLE IF NOT EXISTS coverage_snapshots(
            job TEXT, build INTEGER, payload BLOB, PRIMARY KEY(job,build))""")
        db.execute("""CREATE TABLE IF NOT EXISTS coverage_findings(
            job TEXT, kind TEXT, subject TEXT, first_build INTEGER, last_build INTEGER,
            evidence TEXT, PRIMARY KEY(job,kind,subject))""")
        row = db.execute("SELECT payload FROM coverage_snapshots WHERE job=? AND build=?",
                         (job, reference)).fetchone()
        old = json.loads(zlib.decompress(row[0])) if row else None
        pin = transition(old, now, job, build, reference)
        if pin:
            # Preserve the actual source comparison against the last successful build.
            old = dict(old, tests=now["tests"], metrics=pin["metrics"])
        report = compare(target, xml, old, now, policy)
        if pin:
            report.update(transition="PDD-090", measurement_build=86, prior_metrics=pin["previous"],
                          measurement_counters=pin["jacoco_86"])
        report.update(job=job, build=build, reference=reference or None)
        db.execute("INSERT OR REPLACE INTO coverage_snapshots VALUES(?,?,?)",
                   (job, build, zlib.compress(json.dumps(now).encode())))
        for f in report["findings"]:
            db.execute("""INSERT INTO coverage_findings VALUES(?,?,?,?,?,?)
                ON CONFLICT(job,kind,subject) DO UPDATE SET last_build=excluded.last_build,
                evidence=excluded.evidence""", (job, f["kind"], f["subject"], build, build, json.dumps(f)))
        # Jenkins serializes builds. Retain the reference even across multiple failures.
        db.execute("DELETE FROM coverage_snapshots WHERE job=? AND build NOT IN (?,?)", (job, reference, build))
    return report


def run(target, xml):
    tests, excluded = inventory(target)
    if excluded:
        raise ValueError("Unmatched JUnit evidence")
    with closing(connect()) as db:
        report = evaluate(db, target, xml, tests, os.environ["JOB_NAME"], int(os.environ["BUILD_NUMBER"]),
                          int(os.environ["LIFTSAFE_BASELINE"]), limits())
    report["paths"] = sorted(set((REPORTS/"changes.txt").read_text("utf-8-sig").splitlines()))
    return report
