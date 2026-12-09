import csv
import hashlib
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parent
kinds = ('bank', 'bonds', 'borrow', 'build', 'house', 'labour', 'month', 'pop')
runs = {}
for label in ('main', 'branch'):
    folder = root / label
    log = (folder / 'checks' / 'LongPlaytest.log').read_text(encoding='utf-8', errors='replace')
    matches = re.findall(r'LONG PLAYTEST - (\d+) months', log)
    if len(matches) != 1:
        raise SystemExit(f'{label}: expected one completed report, found {matches}')
    actual = int(matches[0])
    if actual < 2400:
        raise SystemExit(f'{label}: incomplete final month {actual}')
    if '!!! THREW at month' in log:
        raise SystemExit(f'{label}: simulation threw')
    source = (folder / 'source-before.txt').read_text(encoding='utf-8')
    commit = next(line.strip() for line in source.splitlines() if re.fullmatch('[0-9a-f]{40}', line.strip()))
    expected = {'main': '5cd5e72ee6053c2f577425dfb34d27708dadc9dc',
                'branch': 'a13d9a4b0c64479d67d7be5a0c0d4cf415c78057'}
    if commit != expected[label]:
        raise SystemExit(f'{label}: unexpected source commit {commit}')
    runtime = json.loads((folder / 'pid.json').read_text(encoding='utf-8-sig'))
    runtime = {key: runtime[key] for key in ('hostName', 'osVersion', 'javaExecutable', 'javaVersion', 'javaSHA256')}
    files = {}
    for kind in kinds:
        path = folder / f'UXE3-{label}-{kind}.csv'
        data = path.read_bytes()
        with path.open(encoding='utf-8', newline='') as stream:
            reader = csv.DictReader(stream)
            months = [int(row['month']) for row in reader]
        if not months and kind != 'borrow':
            raise SystemExit(f'{label}/{kind}: no rows')
        if kind != 'borrow' and (months[-1] != actual or max(months) != actual):
            raise SystemExit(f'{label}/{kind}: CSV final month disagrees with completed report')
        files[kind] = {'path': str(path), 'size': len(data), 'sha256': hashlib.sha256(data).hexdigest(),
                       'dataRows': len(months), 'firstMonth': months[0] if months else None,
                       'finalMonth': months[-1] if months else None}
    runs[label] = {'sourceCommit': commit, 'finalMonth': actual, 'runtime': runtime,
                   'batchCheckExit': int((folder / 'exit.txt').read_text()), 'files': files}

if runs['main']['finalMonth'] != runs['branch']['finalMonth']:
    raise SystemExit('Runs ended at different months')
if runs['main']['runtime'] != runs['branch']['runtime']:
    raise SystemExit('Host, OS or JDK receipts differ')

pairs = []
for kind in kinds:
    a, b = (runs[label]['files'][kind] for label in ('main', 'branch'))
    left, right = (Path(item['path']).read_bytes() for item in (a, b))
    diff = next((index for index, (x, y) in enumerate(zip(left, right)) if x != y), -1)
    if diff == -1 and len(left) != len(right):
        diff = min(len(left), len(right))
    pairs.append({'csv': kind, 'mainBytes': a['size'], 'branchBytes': b['size'],
                  'mainSHA256': a['sha256'], 'branchSHA256': b['sha256'], 'firstDifference': diff})

complete = all(pair['firstDifference'] == -1 for pair in pairs)
report = {'byteIdentical': complete, 'sameFinalMonth': runs['main']['finalMonth'], 'runs': runs, 'pairs': pairs}
(root / 'comparison.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
with (root / 'comparison.csv').open('w', encoding='utf-8', newline='') as stream:
    writer = csv.DictWriter(stream, fieldnames=list(pairs[0]))
    writer.writeheader()
    writer.writerows(pairs)
lines = [f'Byte-identical: {complete}; complete same final month: {report["sameFinalMonth"]}',
         f'A main: {runs["main"]["sourceCommit"]}; named batch-check exit {runs["main"]["batchCheckExit"]}',
         f'B branch: {runs["branch"]["sourceCommit"]}; named batch-check exit {runs["branch"]["batchCheckExit"]}',
         'Default seed 0, target 2400 months; data paths and launch command recorded in each source-before.txt.',
         '', '| CSV | A bytes | B bytes | A SHA256 | B SHA256 | First difference |', '|---|---:|---:|---|---|---:|']
for pair in pairs:
    lines.append('| ' + ' | '.join(str(pair[key]) for key in ('csv', 'mainBytes', 'branchBytes', 'mainSHA256', 'branchSHA256', 'firstDifference')) + ' |')
(root / 'comparison.md').write_text('\n'.join(lines) + '\n', encoding='utf-8')
print('\n'.join(lines))
raise SystemExit(0 if complete else 1)
