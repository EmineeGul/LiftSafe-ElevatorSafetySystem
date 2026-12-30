"""Run with python -m unittest test_review_box."""
from pathlib import Path
import subprocess
import unittest
from unittest.mock import patch

import review_box as box
import proposals


def response(stdout="", code=0):
    return subprocess.CompletedProcess([], code, stdout, "")


class ContainerTests(unittest.TestCase):
    def test_no_engine_or_image(self):
        with patch.object(box, "docker", return_value=response(code=1)) as cli:
            with self.assertRaisesRegex(box.Blocked, "BLOCKED"):
                box.invoke(Path("input"), "")
            self.assertEqual(cli.call_count, 1)

    def test_limits_and_cleanup(self):
        for outcome in (response(code=1), subprocess.TimeoutExpired("docker", 45)):
            with patch.object(box, "docker", side_effect=[
                    response("sha256:"+"a"*64), outcome, response()]) as cli:
                with self.assertRaisesRegex(box.Blocked, "BLOCKED"):
                    box.invoke(Path("input"), "")
                run = cli.call_args_list[1]
                self.assertEqual(run.kwargs["timeout"], 45)
                for flag in ("--network=none", "--user=65534:65534", "--cap-drop=ALL",
                             "--read-only", "--security-opt=no-new-privileges",
                             "--cpus=1", "--memory=512m", "--pids-limit=64",
                             "type=bind,src=input,dst=/input,readonly", "-i"):
                    self.assertIn(flag, run.args)
                self.assertEqual(run.args.count("--mount"), 1)
                cli.assert_called_with("rm", "-f", run.args[2])

    def test_mutation_verdicts(self):
        body = proposals.BODIES["junit"].replace("VALUE", "abcde")
        source = proposals.render("junit", body)
        def inspect(directory, fixture):
            self.assertEqual(fixture, "")
            text = (directory/"DosyaBicimi.java").read_text("utf8")
            if "sonEk <= 6" in text:
                return "PASS"
            self.assertIn("sonEk < 6", text)
            return "ASSERTION"

        with patch.object(box, "stage"), patch.object(box, "invoke", side_effect=inspect):
            box.check("junit", source)
        with patch.object(box, "stage"), patch.object(box, "invoke", return_value="PASS"):
            with self.assertRaisesRegex(box.Blocked, "mutation_survived"):
                box.check("junit", source)
