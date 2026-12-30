"""Explicit Docker integration suite. Run python -m unittest live_review_box."""
import unittest

import failures
import proposals
import review_box as box


class LiveContainerTests(unittest.TestCase):
    def test_live(self):
        for kind, rule in proposals.RULES.items():
            with self.subTest(kind=kind):
                body = proposals.BODIES[kind].replace("VALUE", rule[-1][0])
                box.check(kind, proposals.render(kind, body))
        source = ('package com.liftsafe.service;\nimport static org.junit.jupiter.api.Assertions.*;\n'
                  'class ReviewTest {\n    @org.junit.jupiter.api.Test void check() {\n'
                  + failures.BODY + '\n    }\n}\n')
        box.check("repair", source, broken=source.replace(failures.GOOD, failures.BAD))
