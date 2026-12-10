"""WD1: the checks use the branch's immutable asset without changing an older asset.

python -I tools/world/test_data_selection.py; shell-only fixtures, no JVM or network.
"""
import hashlib
import os
from pathlib import Path
import subprocess
import shutil
import tempfile
import unittest

HELPER = Path(__file__).resolve().parents[1] / 'check-data.sh'
BASH = shutil.which('bash') or ('C:/Program Files/Git/bin/bash.exe' if os.name == 'nt' else 'bash')


class SelectionTest(unittest.TestCase):
    def setUp(self):
        self.scratch = tempfile.TemporaryDirectory(prefix='wd1-data-')
        self.addCleanup(self.scratch.cleanup)
        self.root = Path(self.scratch.name)
        source = self.root / 'src/main/java/ham/citybuildersim/WorldData.java'
        source.parent.mkdir(parents=True)
        source.write_text('public static final String DATA_FILE = "data/world-2.bin";\n')
        self.main = self.root / 'main'
        (self.main / 'data').mkdir(parents=True)
        self.old = self.main / 'data/world-1.bin'
        self.old.write_bytes(b'LC3 original')
        self.new = self.main / 'data/world-2.bin'
        self.new.write_bytes(b'WD1 fixture')
        (self.root / 'tools/world').mkdir(parents=True)
        (self.root / 'tools/world/world-2.sha256').write_text(hashlib.sha256(self.new.read_bytes()).hexdigest() + '  world-2.bin\n')
        self.bin = self.root / 'bin'
        self.bin.mkdir()
        curl = self.bin / 'curl'
        curl.write_text('#!/bin/sh\nexit 22\n', encoding='utf-8')
        curl.chmod(0o755)

    def run_helper(self, options):
        env = dict(os.environ, JDK_JAVA_OPTIONS=options, PATH=str(self.bin) + os.pathsep + os.environ['PATH'])
        return subprocess.run([BASH, '-c', '. "$1"; cbs_check_data "$2"; r=$?; printf "OPTIONS=%s\\n" "$JDK_JAVA_OPTIONS"; exit "$r"',
                               'wd1-fixture', HELPER.as_posix(), self.main.as_posix()], cwd=self.root,
                              env=env, capture_output=True, text=True)

    def test_inherited_old_default_resolves_new_and_preserves_old(self):
        result = self.run_helper('-Dcbs.world="' + self.old.as_posix() + '"')
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn(self.new.as_posix(), result.stdout)
        self.assertNotIn(self.old.as_posix(), result.stdout)
        self.assertEqual(self.old.read_bytes(), b'LC3 original')

    def test_custom_fixture_override_is_preserved(self):
        result = self.run_helper('-Dcbs.world=custom-fixture.bin')
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn('custom-fixture.bin', result.stdout)
        self.assertNotIn(self.new.as_posix(), result.stdout)

    def test_failed_download_stops_and_does_not_touch_legacy(self):
        self.new.unlink()
        result = self.run_helper('')
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertIn('cannot fetch verified world-2', result.stderr)
        self.assertFalse(self.new.exists())
        self.assertEqual(self.old.read_bytes(), b'LC3 original')
        self.assertEqual(list(self.new.parent.glob('*.download')), [])

    def test_wrong_existing_version_fails_verification_without_touching_legacy(self):
        self.new.write_bytes(b'corrupt WD1 fixture')
        result = self.run_helper('')
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertEqual(self.old.read_bytes(), b'LC3 original')
        self.assertEqual(self.new.read_bytes(), b'corrupt WD1 fixture')


if __name__ == '__main__':
    unittest.main(verbosity=2)
