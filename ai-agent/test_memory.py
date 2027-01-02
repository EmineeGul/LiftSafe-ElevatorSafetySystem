import tempfile
import unittest
from pathlib import Path
from unittest.mock import Mock, patch

import memory
import reporting
from analysis_fixture import analysis_inputs
from generator import select


class HistoryTests(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.db = memory.connect(Path(folder.name)/"synthetic.sqlite")
        self.addCleanup(self.db.close)
        self.row = dict(id="T1", requirement="NFR-01", action="session", role="user",
                        rule="jwt", priority="P0", data="expired", precondition="invalid",
                        expected="no_authenticated_session", evidence={"private": "sensitive"})

    def add(self, i, status=None, **kwargs):
        rows = [] if not status else [dict(self.row, status=status, **kwargs)]
        memory.record(self.db, str(i), f"2026-01-0{i}", 50, rows)

    def state(self):
        return tuple(self.db.execute("SELECT state,hits FROM defects").fetchone())

    def test_new_rules_survive_slot_changes(self):
        from generator import LIVE, RULES
        for i, key in enumerate(list(LIVE)[5:], 1):
            _, role, pre, action, data, rule, expected = RULES[key]
            row = dict(requirement=key, role=role, precondition=pre, action=action, data=data,
                       rule=rule, expected=expected, evidence={"own_match": False, "raw": "private"})
            memory.record(self.db, f"fail{i}", f"2026-01-0{i}T01:00:00", 50, [dict(row, status="FAIL", id=f"S{i}", priority="P0")])
            memory.record(self.db, f"pass{i}", f"2026-01-0{i}T02:00:00", 50, [dict(row, status="PASS", id=f"S{6-i}", priority="P0")])
        self.assertEqual(memory.required(self.db), set(list(LIVE)[5:]))
        self.assertEqual(self.db.execute("SELECT count(*) FROM defects WHERE state='RESOLVED'").fetchone()[0], 5)

    def test_lifecycle(self):
        self.add(1, "FAIL")
        self.assertEqual(self.state(), ("OPEN", 1))
        self.add(2, "FAIL")
        self.add(2, "FAIL")
        self.assertEqual(self.state(), ("KNOWN", 2))
        self.add(3)
        self.add(4, "BLOCKED")
        self.add(5, "PASS", data="unsigned")
        self.assertEqual(self.state(), ("KNOWN", 2))
        self.add(6, "PASS")
        self.assertEqual(self.state(), ("RESOLVED", 2))
        self.assertEqual(memory.required(self.db), {"NFR-01"})
        self.add(7, "FAIL")
        self.assertEqual(self.state(), ("REOPENED", 3))
        self.assertEqual(self.db.execute("SELECT last_seen FROM defects").fetchone()[0], "2026-01-07")

    def test_distinct_rules(self):
        self.add(1, "FAIL")
        self.add(2, "FAIL", rule="different")
        self.assertEqual(self.db.execute("SELECT count(*) FROM defects").fetchone()[0], 2)

    def test_manual(self):
        self.add(1, "FAIL")
        key = memory.fingerprint(self.row)
        with patch("memory.ctypes.windll", create=True) as win, patch("memory.os.name", "nt"):
            win.shell32.IsUserAnAdmin.return_value = False
            with self.assertRaises(PermissionError):
                memory.mark_false_positive(self.db, key)
            win.shell32.IsUserAnAdmin.return_value = True
            with patch("builtins.input", return_value=key), patch("memory.os.getlogin", return_value="reviewer"):
                memory.mark_false_positive(self.db, key)
        self.add(2, "FAIL")
        self.assertEqual(self.state(), ("FALSE_POSITIVE", 2))
        self.assertFalse(memory.required(self.db))

    def test_anonymous(self):
        self.add(1, "FAIL")
        provider = Mock()
        provider.generate.return_value = {"status": "BLOCKED"}
        memory.diagnose(self.db, memory.fingerprint(self.row), provider)
        self.assertNotIn("sensitive", str(provider.generate.call_args))
        self.assertNotIn("NFR-01", str(provider.generate.call_args))

    def test_workspace_guard(self):
        with patch.dict("os.environ", LIFTSAFE_AGENT_DB=str(memory.ROOT/"test.sqlite")):
            with self.assertRaises(ValueError):
                memory.location()

    def test_critical_selection(self):
        inputs = analysis_inputs(self)
        gaps = inputs["gaps"]
        for g in gaps["scenarios"]:
            if g["id"] == "AR-03":
                g.update(regression=True, status="verified", selected=False)
        self.assertIn("AR-03", select(inputs["requirements"], inputs["inventory"], gaps))

    def sample_report(self):
        from test_runner import sample_cases
        cases = sample_cases()
        results = [dict(id=c["id"], requirement=c["requirement"], expected=c["expected"],
                        actual=c["expected"], status="PASS", evidence={"http": 200}) for c in cases]
        inputs = {"gaps": analysis_inputs(self)["gaps"], "rejected": {"rejected": []},
                  "scenarios": dict(generation="GENERATED", scenarios=cases),
                  "execution-results": dict(at="2099-01-01", status="PASS", results=results)}
        with patch.object(reporting, "read", side_effect=inputs.__getitem__), \
                patch.object(reporting, "REPORTS", Mock(**{"glob.return_value": []})):
            return reporting.build(self.db)

    def test_gate_missing_regression(self):
        self.add(1, "FAIL", requirement="AR-03", rule="filter")
        report = self.sample_report()
        self.assertEqual(report["gate"], "BLOCKED")
        self.assertEqual(report["missing"], ["AR-03"])

    def test_report_idempotency(self):
        for _ in range(2):
            report = self.sample_report()
        self.assertEqual(self.db.execute("SELECT count(*) FROM runs").fetchone()[0], 1)
        self.assertIsNone(report["cost"])
        self.assertIsNone(report["tokens"])
        self.assertFalse(report["defects"])
