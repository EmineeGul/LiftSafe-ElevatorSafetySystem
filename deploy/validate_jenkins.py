"""Run manually in a local terminal. Never submit a job or follow redirects."""
import base64
import getpass
import http.client
from pathlib import Path
import sys
from urllib.parse import urlencode


def main():
    if not sys.stdin.isatty():
        raise SystemExit("Interactive terminal required")
    user = input("Jenkins user: ").strip()
    token = getpass.getpass("Jenkins API token: ")
    if not user or ":" in user or not token:
        raise SystemExit("Missing Jenkins identity")
    auth = base64.b64encode(f"{user}:{token}".encode()).decode()
    body = urlencode({"jenkinsfile": (Path(__file__).resolve().parents[1]/"Jenkinsfile").read_text("utf-8-sig")})
    conn = http.client.HTTPConnection("127.0.0.1", 8080, timeout=15)
    try:
        conn.request("POST", "/pipeline-model-converter/validate", body,
                     {"Authorization":"Basic "+auth, "Content-Type":"application/x-www-form-urlencoded"})
        response = conn.getresponse()
        valid = response.status == 200 and response.read(4096).strip() == b"Jenkinsfile successfully validated."
        print("PASS" if valid else "BLOCKED", response.status)
        return 0 if valid else 1
    finally:
        conn.close()


if __name__ == "__main__":
    sys.exit(main())
