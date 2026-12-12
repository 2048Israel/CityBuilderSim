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
        return subprocess.run([BASH, '-c', 'set -e; PATH="$(cd "$3" && pwd):$PATH"; export PATH; . "$1"; cbs_check_data "$2" || exit; printf "OPTIONS=%s\\n" "$JDK_JAVA_OPTIONS"',
                               'wd1-fixture', HELPER.as_posix(), self.main.as_posix(), self.bin.as_posix()], cwd=self.root,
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

    def test_missing_or_unreadable_world_constant_fails_loudly(self):
        source = self.root / 'src/main/java/ham/citybuildersim/WorldData.java'
        for content in (None, '// no DATA_FILE constant\n'):
            with self.subTest(content=content):
                if content is None:
                    source.unlink()
                else:
                    source.write_text(content)
                result = self.run_helper('-Dcbs.world=custom-fixture.bin')
                self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
                self.assertIn('cannot read DATA_FILE', result.stderr)

    def test_current_persistent_cache_is_verified_and_reused_from_a_clone(self):
        cache = self.root / 'persistent cache with spaces/data/world-2.bin'
        cache.parent.mkdir(parents=True)
        cache.write_bytes(self.new.read_bytes())
        self.new.unlink()
        for options in ('-Dcbs.world="' + cache.as_posix() + '"', '"-Dcbs.world=' + cache.as_posix() + '"'):
            with self.subTest(options=options):
                result = self.run_helper(options)
                self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
                self.assertIn('-Dcbs.world="' + cache.as_posix() + '"', result.stdout)
                self.assertFalse(self.new.exists(), 'the throwaway clone must not fetch its own copy')
        cache.write_bytes(b'corrupt inherited cache')
        result = self.run_helper('-Dcbs.world="' + cache.as_posix() + '"')
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertIn('cannot fetch verified world-2', result.stderr)

    def test_failed_download_stops_and_does_not_touch_legacy(self):
        self.new.unlink()
        result = self.run_helper('')
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertIn('cannot fetch verified world-2', result.stderr)
        self.assertFalse(self.new.exists())
        self.assertEqual(self.old.read_bytes(), b'LC3 original')
        self.assertEqual(list(self.new.parent.glob('*.download')), [])

    def test_failed_install_stops_even_when_the_caller_handles_failure(self):
        self.new.write_bytes(b'old corrupt cache')
        curl = self.bin / 'curl'
        curl.write_text('#!/bin/sh\nwhile [ "$#" -gt 1 ]; do\n'
                        'if [ "$1" = "-o" ]; then printf "WD1 fixture" > "$2"; exit; fi\n'
                        'shift\ndone\nexit 22\n', encoding='utf-8')
        move = self.bin / 'mv'
        move.write_text('#!/bin/sh\nexit 17\n', encoding='utf-8')
        curl.chmod(0o755)
        move.chmod(0o755)
        result = self.run_helper('')
        self.assertNotEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertNotIn('OPTIONS=', result.stdout)
        self.assertEqual(self.old.read_bytes(), b'LC3 original')
        self.assertEqual(self.new.read_bytes(), b'old corrupt cache')
        self.assertEqual(list(self.new.parent.glob('*.download')), [])

    def test_gate_stops_before_ship_on_failed_resolution(self):
        (self.root / 'src/main/java/ham/citybuildersim/WorldData.java').unlink()
        resolve = next(line for line in HELPER.with_name('gate.sh').read_text().splitlines()
                       if line.startswith('. "$HERE/check-data.sh"; cbs_check_data '))
        marker = self.root / 'ship-started'
        def run(line):
            return subprocess.run([BASH, '-c', 'HERE="$1"; MAIN="$2"\n' + line + '\nprintf started > "$3"',
                                   'wd1-gate-fixture', HELPER.parent.as_posix(), self.main.as_posix(), marker.as_posix()],
                                  cwd=self.root, env=dict(os.environ, JDK_JAVA_OPTIONS=''), capture_output=True, text=True)
        result = run(resolve)
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertIn('cannot read DATA_FILE', result.stderr)
        self.assertFalse(marker.exists(), 'the gate must stop before starting ship.sh')
        mutant = run(resolve.removesuffix(' || exit'))
        self.assertEqual(mutant.returncode, 0, mutant.stdout + mutant.stderr)
        self.assertTrue(marker.exists(), 'the unguarded call must cause the rejected continuation')

    def test_wrong_existing_version_fails_verification_without_touching_legacy(self):
        self.new.write_bytes(b'corrupt WD1 fixture')
        result = self.run_helper('')
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertEqual(self.old.read_bytes(), b'LC3 original')
        self.assertEqual(self.new.read_bytes(), b'corrupt WD1 fixture')

    @unittest.skipUnless(os.name == 'nt', 'native packaging verifier runs on Windows')
    def test_native_packaging_verifies_each_version_without_replacing_another(self):
        (self.root / 'data').mkdir()
        (self.root / 'tools/earth').mkdir()
        for tag in ('earth-1', 'earth-2', 'world-1', 'world-2'):
            payload = tag.encode()
            (self.root / f'data/{tag}.bin').write_bytes(payload)
            (self.root / f'tools/{tag.split("-")[0]}/{tag}.sha256').write_text(hashlib.sha256(payload).hexdigest())
        verifier = HELPER.parent / 'earth/get-data.ps1'
        for tag in ('earth-1', 'earth-2', 'world-1', 'world-2'):
            result = subprocess.run(['powershell.exe', '-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', str(verifier)],
                                    cwd=self.root, env=dict(os.environ, CBS_DATA_TAG=tag), capture_output=True, text=True)
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        for tag in ('earth-1', 'earth-2', 'world-1', 'world-2'):
            self.assertEqual((self.root / f'data/{tag}.bin').read_bytes(), tag.encode())


if __name__ == '__main__':
    unittest.main(verbosity=2)
