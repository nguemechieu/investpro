"""Deterministic fixture tests, not production coverage reports."""
from pathlib import Path
import tempfile
import unittest

from verify_jacoco import main, line_coverage


class CoverageGateTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.report = Path(self.tmp.name) / "fixture.xml"

    def write(self, text: str) -> Path:
        self.report.write_text(text, encoding="utf-8")
        return self.report

    def test_exact_gate_boundary_passes(self):
        self.write('<report><counter type="LINE" covered="80" missed="20"/></report>')
        self.assertEqual(line_coverage(self.report), (80, 100))
        self.assertEqual(main(["verify", str(self.report)]), 0)

    def test_below_gate_fails_without_rounding(self):
        self.write('<report><counter type="LINE" covered="79999" missed="20001"/></report>')
        self.assertEqual(main(["verify", str(self.report)]), 1)

    def test_missing_and_empty_fail(self):
        self.assertEqual(main(["verify", str(self.report)]), 1)
        self.write('<report><counter type="LINE" covered="0" missed="0"/></report>')
        self.assertEqual(main(["verify", str(self.report)]), 1)

    def test_nested_counter_cannot_fake_aggregate(self):
        self.write('<report><package><counter type="LINE" covered="99" missed="1"/>'
                   '</package></report>')
        self.assertEqual(main(["verify", str(self.report)]), 1)

    def test_negative_and_duplicate_aggregate_fail(self):
        self.write('<report><counter type="LINE" covered="-1" missed="100"/></report>')
        self.assertEqual(main(["verify", str(self.report)]), 1)
        self.write('<report><counter type="LINE" covered="100" missed="0"/>'
                   '<counter type="LINE" covered="1" missed="0"/></report>')
        self.assertEqual(main(["verify", str(self.report)]), 1)


if __name__ == "__main__":
    unittest.main()
