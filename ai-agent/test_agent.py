import json
import unittest
from unittest.mock import Mock, patch

from agent import Groq

SCHEMA = dict(type="object", properties={"ok": {"type": "boolean"}},
              required=["ok"], additionalProperties=False)


def response(content='{"ok":true}', tokens=120):
    return 200, json.dumps(dict(usage=dict(total_tokens=tokens), choices=[
        dict(finish_reason="stop", message=dict(content=content))]))


@patch.dict("os.environ", GROQ_API_KEY="dummy")
class Tests(unittest.TestCase):
    def test_request(self):
        send = Mock(return_value=response())
        result = Groq(send).generate("check", SCHEMA)
        self.assertEqual(result["data"], {"ok": True})
        self.assertEqual(result["tokens"], 120)
        body = json.loads(send.call_args.args[0])
        self.assertTrue(body["response_format"]["json_schema"]["strict"])
        self.assertLess(body["max_completion_tokens"], 2500)

    def test_limits(self):
        send = Mock(side_effect=[TimeoutError(), response(), response()])
        provider = Groq(send)
        for status in ("PASS", "PASS", "BLOCKED"):
            self.assertEqual(provider.generate("check", SCHEMA)["status"], status)
        self.assertEqual(send.call_count, 3)

    def test_connection(self):
        send = Mock(side_effect=ConnectionError())
        self.assertEqual(Groq(send).generate("check", SCHEMA)["status"], "BLOCKED")
        self.assertEqual(send.call_count, 2)

    def test_bad_response(self):
        for item in [(429, ""), (200, "bad"), response("bad"), response("{}"),
                     response('{"ok":1}'), response('{"ok":true,"extra":0}'),
                     response(tokens=2501)]:
            send = Mock(return_value=item)
            self.assertEqual(Groq(send).generate("check", SCHEMA)["status"], "BLOCKED")
            send.assert_called_once()

    def test_preflight(self):
        send = Mock()
        provider = Groq(send)
        for schema in [dict(SCHEMA, required=[]), dict(SCHEMA, additionalProperties=True)]:
            self.assertEqual(provider.generate("check", schema)["status"], "BLOCKED")
        self.assertEqual(provider.generate("x"*2500, SCHEMA)["status"], "BLOCKED")
        with patch.dict("os.environ", GROQ_API_KEY=""):
            self.assertEqual(provider.generate("check", SCHEMA)["status"], "BLOCKED")
        send.assert_not_called()
