"""Fail closed if actual JaCoCo application-wide line evidence is unavailable or below 80%."""
from pathlib import Path
import sys
from xml.etree import ElementTree


def line_coverage(report: Path) -> tuple[int, int]:
    root = ElementTree.parse(report).getroot()
    if root.tag != "report":
        raise ValueError("expected a JaCoCo report")
    counters = [counter for counter in root.findall("counter") if counter.get("type") == "LINE"]
    if len(counters) != 1:
        raise ValueError("expected precisely one aggregate LINE counter")
    counter = counters[0]
    covered = int(counter.attrib["covered"])
    missed = int(counter.attrib["missed"])
    if covered < 0 or missed < 0 or covered + missed <= 0:
        raise ValueError("no usable application line coverage")
    return covered, covered + missed


def main(argv: list[str]) -> int:
    if len(argv) != 2:
        print("Usage: verify_jacoco.py REPORT_XML", file=sys.stderr)
        return 2
    try:
        covered, total = line_coverage(Path(argv[1]))
    except (OSError, ElementTree.ParseError, KeyError, ValueError) as error:
        print(f"Coverage evidence unavailable: {type(error).__name__}", file=sys.stderr)
        return 1
    passed = covered * 100 >= 80 * total
    print(f"Application LINE coverage: {covered}/{total} = {covered / total:.4%}; "          f"minimum 80% ({'PASS' if passed else 'FAIL'})")
    return 0 if passed else 1


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
