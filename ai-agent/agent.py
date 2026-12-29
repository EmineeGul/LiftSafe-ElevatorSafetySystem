import http.client
import json
import os
import time
import tomllib
from pathlib import Path
from typing import Protocol

ROOT = Path(__file__).resolve().parent
MODEL = "openai/gpt-oss-20b"
LIMIT = 2500


class Provider(Protocol):
    def generate(self, prompt: str, schema: dict) -> dict: ...


class Blocked(Exception):
    pass


def validate(schema, *values):
    """Closed subset of JSON Schema. Check the schema even before sending."""
    types = {"string": str, "boolean": bool, "integer": int,
             "number": (int, float), "array": list, "object": dict}
    kind = schema["type"]
    expected = types[kind]
    if any(type(v) not in (expected if isinstance(expected, tuple) else (expected,))
           for v in values):
        raise Blocked("type")
    keys = {"type"}
    if kind == "string" and "enum" in schema:
        keys.add("enum")
        options = schema["enum"]
        if (not isinstance(options, list) or not options
                or not all(isinstance(x, str) for x in options)
                or any(v not in options for v in values)):
            raise Blocked("enum")
    if kind == "object":
        keys.update(("properties", "required", "additionalProperties"))
        props, required = schema["properties"], schema["required"]
        if (schema["additionalProperties"] is not False or not isinstance(props, dict)
                or not isinstance(required, list) or sorted(required) != sorted(props)
                or any(v.keys() != props.keys() for v in values)):
            raise Blocked("fields")
        for name, child in props.items():
            validate(child, *(v[name] for v in values))
    elif kind == "array":
        keys.add("items")
        validate(schema["items"], *(item for v in values for item in v))
    if set(schema) != keys:
        raise Blocked("schema")


def send(body, key):
    conn = http.client.HTTPSConnection("api.groq.com", timeout=30)
    try:
        conn.request("POST", "/openai/v1/chat/completions", body,
                     {"Authorization": "Bearer " + key, "Content-Type": "application/json"})
        response = conn.getresponse()
        return response.status, response.read()
    finally:
        conn.close()


def invalid_constant(_):
    raise Blocked("json")


class Groq:
    def __init__(self, transport=send, retry=True, model=MODEL):
        self.transport = transport
        self.model = model
        self.calls = self.tokens = 0
        self.retry = retry
        self.unknown = 0

    def generate(self, prompt, schema):
        start = time.monotonic()
        result = {"status": "BLOCKED"}
        try:
            result["data"] = self._request(prompt, schema)
            result["status"] = "PASS"
        except Blocked as error:
            result["reason"] = str(error)
        except (ValueError, KeyError, TypeError, IndexError, RecursionError):
            result["reason"] = "invalid_json_or_schema"
        result.update(calls=self.calls, tokens=self.tokens, unknown_usage=self.unknown,
                      elapsed_ms=round((time.monotonic() - start) * 1000))
        return result

    def _request(self, prompt, schema):
        key = os.getenv("GROQ_API_KEY", "").strip()
        if not key or self.model != MODEL:
            raise Blocked("config")
        if schema["type"] != "object":
            raise Blocked("schema")
        validate(schema)
        payload = dict(model=self.model, reasoning_effort="low",
                       messages=[dict(role="user", content=prompt)],
                       response_format=dict(type="json_schema", json_schema=dict(
                           name="scenario", strict=True, schema=schema)))
        # Reserve UTF-8 bytes plus room for provider-side message formatting.
        size = len(json.dumps(payload, ensure_ascii=False, separators=(",", ":")).encode())
        budget = LIMIT - size - 256
        if budget < 64:
            raise Blocked("input_budget")
        body = json.dumps(dict(payload, max_completion_tokens=budget),
                          ensure_ascii=False, separators=(",", ":")).encode()
        while self.calls < 3:
            self.calls += 1
            self.unknown += 1
            try:
                status, raw = self.transport(body, key)
            except (OSError, http.client.HTTPException):
                status = 0
            if status == 200:
                data = json.loads(raw, parse_constant=invalid_constant)
                used = data["usage"]["total_tokens"]
                if type(used) is not int or used < 1:
                    raise Blocked("usage")
                self.tokens += used
                self.unknown -= 1
                if used > LIMIT:
                    raise Blocked("token_budget")
                choice = data["choices"][0]
                if choice["finish_reason"] != "stop":
                    raise Blocked("incomplete")
                value = json.loads(choice["message"]["content"], parse_constant=invalid_constant)
                validate(schema, value)
                return value
            if status == 400:
                # Never persist provider messages, rejected output or request contents.
                try:
                    error = json.loads(raw)["error"]
                    code = error.get("code")
                    param = error.get("param")
                except (ValueError, KeyError, TypeError, AttributeError):
                    raise Blocked("http_400") from None
                reason = "http_400"
                if code in ("json_validate_failed", "invalid_json_schema", "model_decommissioned",
                            "invalid_request_error", "context_length_exceeded", "invalid_value"):
                    reason += ":" + code
                if param in ("model", "response_format", "response_format.json_schema",
                             "reasoning_effort", "max_completion_tokens", "messages"):
                    reason += ":" + param
                raise Blocked(reason)
            if status == 429:
                raise Blocked("quota")
            if not self.retry or self.calls == 3 or 0 < status < 500:
                raise Blocked("connection" if not status else f"http_{status}")
            self.retry = False
        raise Blocked("call_budget")


def main():
    try:
        path = ROOT / "config.toml"
        model = tomllib.loads(path.read_text("utf8"))["model"] if path.exists() else MODEL
        provider: Provider = Groq(retry=False, model=model)
        result = provider.generate('Return {"ok":true}', {
            "type": "object", "properties": {"ok": {"type": "boolean"}},
            "required": ["ok"], "additionalProperties": False})
        if result.pop("data", None) != {"ok": True} and result["status"] == "PASS":
            result.update(status="BLOCKED", reason="unexpected_value")
    except (OSError, ValueError, KeyError):
        result = dict(status="BLOCKED", reason="config", calls=0, tokens=0, elapsed_ms=0)
    report = ROOT / "reports" / "metrics.jsonl"
    report.parent.mkdir(exist_ok=True)
    with report.open("a", encoding="utf8") as stream:
        print(json.dumps(result), file=stream)
    print(json.dumps(result))
    return 0 if result["status"] == "PASS" else 2


if __name__ == "__main__":
    raise SystemExit(main())
