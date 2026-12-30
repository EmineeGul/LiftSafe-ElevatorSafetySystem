"""Explicit one-shot Groq checks. Only fixed synthetic prompts leave this process."""
import json
import re
import sys

from agent import Groq, ROOT


def choices(*values):
    return dict(type="string", enum=list(values))


def previous_run():
    folder = ROOT / "review/PDD-075-D2"
    folder.mkdir(exist_ok=True)
    client = Groq(retry=False)
    options = choices(*"ABCDEFGHIJ")
    tasks = [
        ("selection", "Synthetic QA exercise. Pick five distinct letters, highest risk first. "
         "Include mandatory A. A preserve associations; B expired session; C forbidden creation; "
         "D inactive login; E isolated list; F isolated detail; G filtered records; H hidden template; "
         "I own profile; J restricted view. Critical B C E, medium D F J, low G H I. "
         "Choose a synthetic inactive subject for D.",
         {**{f"s{i}": options for i in range(1, 6)}, "subject": choices("account", "company")}),
        ("java", "Generate one Java JUnit assertEquals statement only, expected first. "
         "Synthetic filename cleaner named clean takes one string, truncates to 255 characters "
         "preserving the final dot and five letter suffix. Input is 256 lowercase x characters "
         "followed by a dot and either abcde or qwert. Use double quoted x with String repeat "
         "and a numeric literal count for both stems, plus the quoted dotted suffix. "
         "Compute the exact expected count. No markdown or declarations.", {"body": dict(type="string")}),
        ("diagnosis", "Synthetic boundary test. A filename length limit of 255 retains the suffix. "
         "The test previously passed with 300 stem characters and a four-character suffix including "
         "the dot. Only the input was shortened to 30 stem characters. Expected stem length still "
         "251, actual 30. Identify root cause and safest action preserving boundary coverage.",
         {"cause": choices("fixture", "implementation", "environment"),
          "action": choices("restore_input", "change_limit", "retry")}),
    ]
    with (folder / "usage.jsonl").open("x", encoding="utf8") as audit:
        for name, prompt, fields in tasks:
            before = client.tokens
            schema = dict(type="object", required=list(fields), properties=fields, additionalProperties=False)
            result = client.generate(prompt, schema)
            entry = dict(task=name, status=result["status"], calls=client.calls,
                         tokens=client.tokens-before or None, unknown=client.unknown)
            if result["status"] != "PASS":
                entry["reason"] = result["reason"]
            elif name == "java":
                # Check the complete statement before persisting even a single model token.
                match = re.fullmatch(
                    r'assertEquals\s*\(\s*"x"\.repeat\(249\)\s*\+\s*"\.(abcde|qwert)"\s*,\s*'
                    r'clean\(\s*"x"\.repeat\(256\)\s*\+\s*"\.\1"\s*\)\s*\)\s*;',
                    result["data"]["body"].strip())
                if match:
                    entry["suffix"] = match[1]
                else:
                    entry.update(status="BLOCKED", reason="statement_rejected")
            else:
                entry.update(result["data"])
            print(json.dumps(entry), file=audit, flush=True)
            print(entry, flush=True)
            if client.unknown or result.get("reason") == "token_budget":
                break


RETRY = ROOT / "review/PDD-075-D3"
TASKS = {
    "java": (
        "Synthetic JUnit 5 boundary test. The function named clean limits a filename to 255 "
        "characters TOTAL, retaining the dot and all five extension letters. Input stem is "
        "256 lowercase x characters. Choose one suffix without dot. Compute expectedStem by "
        "subtracting both dot and extension length. Return statement as one bare Java "
        "assertEquals call ending with semicolon. First argument is the expected string. "
        "Second argument is a call to clean on the input string. Both strings must be "
        "constructed as double-quoted lowercase x followed by .repeat with a decimal literal "
        "in parentheses then plus a double-quoted dot and suffix together. Same suffix twice. "
        "No arithmetic expressions, qualifiers, variables, comments or markdown.",
        dict(suffix=choices("abcde", "qwert"), expectedStem=dict(type="integer"),
             statement=dict(type="string"))),
    "repair": (
        "Synthetic regression. Contract and application unchanged. A filename limit of 255 "
        "includes a four-character suffix. The last passing test had a 300-character stem "
        "and expected 251 stem characters. Only the input stem was accidentally shortened to "
        "30. Actual stem is now 30. Identify the cause and choose a safe test-only action. "
        "Preserve the original boundary coverage, every assertion and the production limit. "
        "Supply the exact prior stem length if restoring, otherwise zero.",
        dict(cause=choices("fixture", "implementation", "environment"),
             action=choices("restore_input", "request_review", "retry"),
             stem=dict(type="integer"))),
}


def rejection(name, data):
    if name == "repair":
        if data != dict(cause="fixture", action="restore_input", stem=300):
            return "not_exact_restoration"
        return None
    if data["expectedStem"] != 249:
        return "wrong_expected_length"
    body = data["statement"]
    if not body.isascii() or len(body) > 512 or "\n" in body or "\r" in body:
        return "statement_format"
    match = re.fullmatch(
        r'assertEquals\s*\(\s*"x"\.repeat\(([0-9]+)\)\s*\+\s*"\.(abcde|qwert)"\s*,\s*'
        r'clean\(\s*"x"\.repeat\(([0-9]+)\)\s*\+\s*"\.(abcde|qwert)"\s*\)\s*\)\s*;',
        body.strip())
    if not match:
        return "statement_shape"
    if match[1] != "249" or match[3] != "256":
        return "statement_lengths"
    if match[2] != match[4] or match[2] != data["suffix"]:
        return "suffix_mismatch"
    return None


def retry_repair():
    # Only resume the two completed, fully metered requests, once.
    rows = [json.loads(line) for line in (RETRY / "usage.jsonl").read_text().splitlines()]
    if ([r["task"] for r in rows] != ["java", "repair"]
            or rows[-1].get("reason") != "not_exact_restoration"
            or rows[-1]["calls"] != 2 or any(r["unknown"] or not 0 < r["tokens"] <= 2500 for r in rows)):
        raise SystemExit("BLOCKED")
    client = Groq(retry=False)
    client.calls = rows[-1]["calls"]
    client.tokens = sum(r["tokens"] for r in rows)
    fields = dict(cause=choices("fixture", "implementation", "environment"),
                  action=choices("restore_input", "request_review", "retry"),
                  stem=choices("30", "251", "300", "0"))
    prompt = ("Synthetic test repair. A test editor accidentally replaced the original input "
              "length 300 with 30. The software works correctly. The unchanged assertion "
              "expects output length 251 after truncation. Diagnose which component is faulty. "
              "Choose the action that undoes only the test editor's change. The stem field "
              "must contain the original INPUT length before the edit, not the expected output.")
    with (RETRY / "repair-retry.json").open("x", encoding="utf8") as audit:
        result = client.generate(prompt, dict(type="object", required=list(fields),
                                 properties=fields, additionalProperties=False))
        row = dict(task="repair", calls=client.calls, unknown=client.unknown,
                   tokens=client.tokens-sum(r["tokens"] for r in rows) or None, status="BLOCKED")
        if result["status"] == "PASS":
            data = result["data"]
            row["selection"] = data
            if not rejection("repair", dict(data, stem=int(data["stem"]))):
                row["status"] = "PASS"
        else:
            row["reason"] = result["reason"]
        print(json.dumps(row), file=audit)
        print(row)


def retry_failed():
    RETRY.mkdir(exist_ok=True)
    client = Groq(retry=False)
    with (RETRY / "usage.jsonl").open("x", encoding="utf8") as audit:
        for name, (prompt, fields) in TASKS.items():
            before = client.tokens
            result = client.generate(prompt, dict(type="object", required=list(fields),
                                     properties=fields, additionalProperties=False))
            row = dict(task=name, calls=client.calls, tokens=client.tokens-before or None,
                       unknown=client.unknown, status=result["status"])
            reason = result.get("reason") or rejection(name, result["data"])
            if reason:
                row.update(status="BLOCKED", reason=reason)
            else:
                row["accepted"] = result["data"]
            print(json.dumps(row), file=audit, flush=True)
            print(row, flush=True)
            if client.unknown or reason == "token_budget":
                break


if __name__ == "__main__":
    if sys.argv[1:] == ["--retry-repair"]:
        retry_repair()
    elif sys.argv[1:] == ["--retry-failed"]:
        retry_failed()
    elif not sys.argv[1:]:
        previous_run()
    else:
        raise SystemExit("Unexpected arguments")
