"""Only skip a documentation push when the last FULL inputs still match."""
import hashlib
import os
from pathlib import Path
import re


def documentation(path):
    return bool(re.fullmatch(r"README\.md|docs/(?:reports|prompts)/[A-Za-z0-9_-]+\.md", path))


def fingerprint(root):
    digest = hashlib.sha256()
    outputs = {".git", "backend/target", "frontend/node_modules", "frontend/dist",
               "ai-agent/reports"}

    def fail(error):
        raise error

    for base, dirs, files in os.walk(root, onerror=fail):
        folder = Path(base)
        dirs[:] = sorted(d for d in dirs if (folder/d).relative_to(root).as_posix() not in outputs)
        for name in dirs + sorted(files):
            item = folder/name
            if item.is_symlink() or item.is_junction():
                return ""
            path = item.relative_to(root).as_posix()
            if item.is_file() and not documentation(path):
                digest.update(path.encode() + b"\0")
                with item.open("rb") as stream:
                    digest.update(hashlib.file_digest(stream, "sha256").digest())
    return digest.hexdigest()


def classify(paths, previous, current):
    return bool(current and previous == "FULL " + current and paths and
                all(isinstance(p, str) and documentation(p) for p in paths))


if __name__ == "__main__":
    root = Path(__file__).resolve().parents[1]
    reports = root/"ai-agent/reports"
    paths = (reports/"changes.txt").read_text("utf-8-sig").split("\n")
    current = fingerprint(root)
    docs = classify(paths, os.getenv("LS_PREVIOUS"), current)
    (reports/"scope.txt").write_text(("DOCS" if docs else "FULL") + " " + current, "ascii")
