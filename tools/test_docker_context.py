"""Verify clean-checkout Docker source inputs and local initialization contract."""
from pathlib import Path
import shlex
import subprocess
import unittest

ROOT = Path(__file__).resolve().parents[1]


class DockerContextTest(unittest.TestCase):
    def test_all_context_copy_sources_exist_and_are_not_ignored(self):
        for line in (ROOT / "Dockerfile").read_text().splitlines():
            if not line.startswith("COPY "):
                continue
            parts = shlex.split(line)
            if any(p.startswith("--from=") for p in parts):
                continue
            sources = [p for p in parts[1:-1] if not p.startswith("--")]
            for source in sources:
                with self.subTest(source=source):
                    self.assertTrue((ROOT / source).exists())
                    ignored = subprocess.run(
                        ["git", "check-ignore", "--no-index", source],
                        cwd=ROOT, capture_output=True, check=False
                    )
                    self.assertEqual(ignored.returncode, 1)

    def test_seed_is_never_required_or_overwritten(self):
        dockerfile = (ROOT / "Dockerfile").read_text()
        startup = (ROOT / "docker-start.sh").read_text()
        self.assertNotIn("investpro_db.seed", dockerfile)
        self.assertNotIn("investpro_db.seed", startup)
        self.assertIn("scripts/initialize-desktop-data.sh", dockerfile)
        self.assertIn("initialize-desktop-data.sh /app/data/investpro_db.sql", startup)

    def test_local_viewer_does_not_have_default_or_process_argument_password(self):
        startup = (ROOT / "docker-start.sh").read_text()
        self.assertIn('-passwdfile "rm:$password_file"', startup)
        self.assertNotIn('-passwd "$VNC_PASSWORD"', startup)
        self.assertIn("unset VNC_PASSWORD", startup)
        self.assertIn("-localhost", startup)
        compose = (ROOT / "docker-compose.yml").read_text()
        self.assertIn("127.0.0.1:${NOVNC_PORT:-6080}:6080", compose)


if __name__ == "__main__":
    unittest.main()
