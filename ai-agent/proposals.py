"""One bounded Java proposal per build. Model text never reaches javac."""
import hashlib
from pathlib import Path
import json
import os
import re
import subprocess
from contextlib import closing
from xml.etree import ElementTree as ET

from agent import Blocked, ROOT
from generator import REPORTS
from memory import connect
from review_box import check

# requirement, production file, affected method, equivalent-test signal, safe input vocabulary
RULES = {
    "junitLongSuffix": ("NFR-03", "DosyaBicimi", "temizAd", r'temizAd\([^;]*\.[a-zA-Z]{6,}"', ["abcdef", "qwerty"]),
    "junit": ("NFR-03", "DosyaBicimi", "temizAd", r'temizAd\([^;]*\.([a-zA-Z]{5})"', ["abcde", "qwert"]),
    "mockito": ("DR-01", "RolServisi", "rolMevcutMu", r'\brolMevcutMu\s*\(', ["TEKNISYEN", "SIRKET_ADMIN"]),
    "integration": ("NFR-03", "DosyaBicimi", "dogrula", r'dogrula\([^;]*\.pdf"[^;]*true\s*\)', ["proof", "report"]),
    "selenium": ("FR-08", "ArizaKanitlari", None, r'get(?:Dom)?Attribute\("accept"\)', ["accept"]),
}
HEADER = """package com.liftsafe.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
"""
BODIES = {
    "junitLongSuffix": 'assertEquals("x".repeat(255), DosyaBicimi.temizAd("x".repeat(256) + ".VALUE"));',
    "junit": 'assertEquals("x".repeat(249) + ".VALUE", DosyaBicimi.temizAd("x".repeat(256) + ".VALUE"));',
    "mockito": '''var roles = mock(RolRepository.class);
when(roles.existsByAd("VALUE")).thenReturn(true);
assertTrue(new RolServisi(roles).rolMevcutMu("VALUE"));''',
    "integration": '''var file = new MockMultipartFile("upload", "VALUE.pdf", "application/pdf", "%PDF-1.4 payload %%EOF".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
var error = assertThrows(AsansorApiException.class, () -> DosyaBicimi.dogrula(file.getOriginalFilename(), file.getBytes(), true));
assertEquals(415, error.getDurum().value());''',
    "selenium": '''var input = driver.findElement(By.cssSelector("input[type=file]"));
assertEquals(".jpg,.jpeg,.png,.pdf", input.getDomAttribute("accept"));''',
}
IMPORTS = {
    "junitLongSuffix": "",
    "junit": "",
    "mockito": "import static org.mockito.Mockito.*;\nimport com.liftsafe.repository.RolRepository;\n",
    "integration": "import org.springframework.mock.web.MockMultipartFile;\nimport com.liftsafe.exception.AsansorApiException;\n",
    "selenium": "import org.openqa.selenium.*;\nimport static org.mockito.Mockito.*;\n",
}
UI = '''        WebDriver driver = mock(WebDriver.class);
        WebElement field = mock(WebElement.class);
        when(driver.findElement(By.cssSelector("input[type=file]"))).thenReturn(field);
        when(field.getDomAttribute("accept")).thenReturn(System.getProperty("fixture.accept"));
        verifyUpload(driver);
    }

    static void verifyUpload(WebDriver driver) {
'''


def render(kind, body):
    if not isinstance(body, str) or not body.isascii() or len(body) > 1000:
        raise Blocked("unsafe_source")
    if "assert" not in body:
        raise Blocked("missing_assertion")
    # Compare only approved tokens, then emit the canonical local form.
    # No model comments, escapes, extra statements, or imports are executed.
    for value in RULES[kind][-1]:
        allowed = BODIES[kind].replace("VALUE", value)
        if [line.strip() for line in body.strip().splitlines()] == allowed.splitlines():
            code = "\n".join("        "+line for line in allowed.splitlines())
            return (HEADER+IMPORTS[kind]+"class ReviewTest {\n    @Test void "+kind+"Boundary() throws Exception {\n"
                    + (UI if kind == "selenium" else "") + code+"\n    }\n}\n")
    raise Blocked("unsafe_or_invalid_assertion")


def candidates(gaps, diff, xml, backend):
    info = {g["id"]: g for g in gaps["scenarios"]}
    corpus = [p.read_text("utf-8-sig") for tree in ("test", "e2e")
              for p in (backend/"src"/tree).rglob("*.java")]
    ranked = []
    for kind, (req, cls, method, pattern, _) in RULES.items():
        if kind == "junitLongSuffix":
            if os.getenv("JOB_NAME") != "LiftSafe-Panel":
                continue
            source = Path(__file__).resolve().parents[1]/"backend/src/main/java/com/liftsafe/service/DosyaBicimi.java"
            lines = xml.findall("./package[@name='com/liftsafe/service']/sourcefile[@name='DosyaBicimi.java']/line")
            missed = {int(x.get("nr")) for x in lines if x.get("ci") == "0"}
            if not source.exists() or not any(i in missed and "temiz.substring(0, 255);" in line
                    for i, line in enumerate(source.read_text("utf8").splitlines(), 1)):
                continue
        g = info.get(req, {})
        reasons = []
        score = 0
        if g.get("status") in ("missing", "partial"):
            score += {"P0": 6, "P1": 4, "P2": 2}[g["priority"]] + 2*(g["status"] == "missing")
            reasons.append(g["status"])
        if method:
            path = "com/liftsafe/service/"+cls
            node = xml.find(f"./package/class[@name='{path}']/method[@name='{method}']")
            if node is not None and any(int(c.get("missed")) for c in node.findall("counter")
                                        if c.get("type") in ("LINE", "BRANCH")):
                score += 5
                reasons.append("coverage_gap")
            starts = sorted(int(m.get("line")) for m in xml.findall(f"./package/class[@name='{path}']/method")
                            if m.get("line"))
            start = int(node.get("line", 0)) if node is not None else 0
            end = next((n for n in starts if n > start), float("inf"))
            if start and any(f["kind"] == "untested" and f["subject"] == path+".java"
                             and any(start <= n < end for n in f["lines"]) for f in diff["findings"]):
                score += 8
                reasons.append("untested_change")
        if not reasons:
            continue
        if g.get("impacted") or any(p.endswith("/"+cls+".jsx") for p in diff.get("paths", [])):
            score += 3
            reasons.append("changed")
        if g.get("nonpassing"):
            score += 4
            reasons.append("failing")
        if any(re.search(pattern, code) for code in corpus):
            continue
        ranked.append(dict(kind=kind, requirement=req, score=score, reasons=reasons))
    return sorted(ranked, key=lambda row: (-row["score"], row["kind"]))


def fingerprint(kind):
    return hashlib.sha256((kind+":"+BODIES[kind]).encode()).hexdigest()


def history(db):
    db.execute("""CREATE TABLE IF NOT EXISTS proposals(
        job TEXT, fingerprint TEXT, build INTEGER, kind TEXT, status TEXT, reason TEXT,
        PRIMARY KEY(job,fingerprint,build))""")
    return {row[0] for row in db.execute("SELECT fingerprint FROM proposals WHERE job=? AND status='accepted'",
                                         (os.environ["JOB_NAME"],))}


def propose(client, gaps, diff, target=None, *, archived=()):
    backend = ROOT.parent/"backend"
    xml = ET.parse(backend/"target/site/jacoco/jacoco.xml").getroot()
    ranked = candidates(gaps, diff, xml, backend)
    with closing(connect()) as db:
        known = history(db)
    if target is not None:
        ranked = [row for row in ranked if row["requirement"] == target]
    pick = next((c for c in ranked if c["kind"] not in archived and fingerprint(c["kind"]) not in known), None)
    if not pick:
        return dict(status="skipped", reason="no_unique_target")
    if client.calls >= 3:
        return dict(pick, status="rejected", reason="call_budget", generated=0)
    kind = pick["kind"]
    choices = {"junitLongSuffix": ["248", "255"], "junit": ["249", "250"], "mockito": ["assertTrue", "assertFalse"],
               "integration": ["400", "415"], "selenium": ["getDomAttribute", "getText"]}
    schema = dict(type="object", required=["value", "expected"], additionalProperties=False,
                  properties=dict(value=dict(type="string", enum=RULES[kind][-1]),
                                  expected=dict(type="string", enum=choices[kind])))
    tasks = {
        "junitLongSuffix": ("A filename has 256 x characters then a dot and six letters (value). "
                            "Keep the suffix only if at most six characters including the dot. "
                            "Otherwise take the first 255 characters. How many x remain (expected)?", "255"),
        "junit": ("The filename is truncated to 255 chars preserving its extension. "
                  "Calculate EXPECTED, the number of remaining stem characters.", "249"),
        "mockito": ("The repository returns true. Use assertTrue or assertFalse for EXPECTED "
                    "to verify the service propagates the result.", "assertTrue"),
        "integration": ("A PDF uploaded as a photo is unsupported media. "
                        "Set EXPECTED to the numeric HTTP status.", "415"),
        "selenium": ("Use getDomAttribute or getText for EXPECTED to check the file input's "
                     "accept attribute.", "getDomAttribute"),
    }
    task, oracle = tasks[kind]
    prompt = "Select value and expected as JSON strings. No Java or markdown. " + task
    if kind == "junit":
        prompt += " The extension is a dot and five letters."
    client.retry = False
    for attempt in range(2):
        result = client.generate(prompt, schema)
        if result["status"] == "PASS":
            data = result["data"]
            if data["expected"] == oracle and data["value"] in RULES[kind][-1]:
                body = BODIES[kind].replace("VALUE", data["value"])
                render(kind, body)
                break
            reason = "unsafe_or_invalid_assertion"
        else:
            reason = result["reason"]
        recoverable = reason in {"unsafe_or_invalid_assertion", "enum", "fields", "type",
                                 "invalid_json_or_schema", "incomplete"} or reason.startswith("http_400:json_validate_failed")
        if attempt or client.calls >= 3 or not recoverable:
            return dict(pick, status="rejected", reason=reason, generated=int(result["status"] == "PASS"))
        prompt += " Previous selection invalid. Recheck the expected result and schema."
    return dict(pick, status="pending", body=body, generated=1)


def verify():
    pending = REPORTS/"proposal.tmp"
    item = json.loads(pending.read_text("utf8"))
    pending.unlink()
    kind = item.get("kind")
    body = item.pop("body", None)
    with closing(connect()) as db:
        known = history(db)
        if item["status"] == "pending":
            try:
                if fingerprint(kind) in known:
                    raise Blocked("duplicate")
                source = render(kind, body)
                check(kind, source)
                folder = REPORTS/"review"
                folder.mkdir(exist_ok=True)
                with (folder/"ReviewTest.java").open("x", encoding="utf8") as file:
                    file.write(source)
                item.update(status="accepted", reason="baseline_pass_mutation_killed",
                            sha256=hashlib.sha256((folder/"ReviewTest.java").read_bytes()).hexdigest())
            except Blocked as error:
                item.update(status="rejected", reason=str(error))
                if hasattr(error, "diagnostic"):
                    item["diagnostic"] = error.diagnostic
            except (OSError, subprocess.SubprocessError) as error:
                item.update(status="rejected", reason=type(error).__name__)
        item.update(build=int(os.environ["BUILD_NUMBER"]), job=os.environ["JOB_NAME"],
                    accepted=int(item["status"] == "accepted"), rejected=int(item["status"] == "rejected"))
        item.setdefault("generated", 0)
        if kind:
            with db:
                db.execute("INSERT OR REPLACE INTO proposals VALUES(?,?,?,?,?,?)",
                           (item["job"], fingerprint(kind), item["build"], kind, item["status"], item["reason"]))
    (REPORTS/"proposals.json").write_text(json.dumps(item, indent=2), "utf8")
    return item


def gate(item):
    if item["job"] != os.environ["JOB_NAME"] or item["build"] != int(os.environ["BUILD_NUMBER"]):
        return False
    if item["status"] == "skipped":
        return item["reason"] == "no_unique_target"
    return (item["status"] == "accepted" and item["accepted"] == item["generated"] == 1
            and not item["rejected"] and item["reason"] == "baseline_pass_mutation_killed"
            and item["sha256"] == hashlib.sha256((REPORTS/"review/ReviewTest.java").read_bytes()).hexdigest())
