import json
import unittest
from unittest.mock import patch

import runner


class RunnerTests(unittest.TestCase):
    def setUp(self):
        self.cases = json.loads((runner.REPORTS/"scenarios.json").read_text())["scenarios"]

    def test_unsupported_and_missing(self):
        with patch("runner.request") as request:
            for field in ("action", "data", "expected", "version", "role", "rule", "url"):
                case = dict(self.cases[0], **{field: "invalid"})
                self.assertEqual(runner.execute(0, case, True)["status"], "BLOCKED")
            self.assertEqual(runner.execute(0, self.cases[0], "no_db")["status"], "BLOCKED")
            request.assert_not_called()

    @patch("runner.login", return_value="fake")
    def test_tenant_requires_both_positive_controls(self, login):
        for rows in ([], [{"numara": "BK-2"}]):
            with patch("runner.request", return_value=(200, dict(kayitlar=rows, toplam=1, sayfa=1))):
                self.assertEqual(runner.execute(4, self.cases[4], True)["status"], "FAIL")

    @patch("runner.login", return_value="fake")
    @patch("runner.add", return_value=(403, {}))
    @patch("runner.db", side_effect=["before", "after"])
    def test_denial_with_write(self, *args):
        self.assertEqual(runner.execute(2, self.cases[2], True)["status"], "FAIL")

    @patch("runner.login", return_value="fake")
    @patch("runner.request", return_value=(401, {}))
    def test_invalid_before_expiry(self, *args):
        self.assertEqual(runner.execute(1, self.cases[1], True)["status"], "BLOCKED")

    @patch("runner.login", side_effect=TimeoutError)
    def test_timeout(self, login):
        self.assertEqual(runner.execute(0, self.cases[0], True)["status"], "BLOCKED")
