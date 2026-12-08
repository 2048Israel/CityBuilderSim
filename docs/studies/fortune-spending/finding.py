"""Reproduce the brief's consumption-share miss without making it a game law."""
import json
from pathlib import Path
import sys

data = json.loads(Path(sys.argv[1]).read_text(encoding='utf-8'))
misses = 0
for name, case in data.items():
    for window, result in case['windows'].items():
        share = result['native']['consumptionPctGdp']
        gap = result['native']['fixedGapPctGdp']
        print(f'{name} {window}: C/GDP={share:.6f}%; 67.6% target gap={gap:.6f}pp')
        misses += share < 67.6
print(f'{misses} target misses; this is a design comparison, not a conservation/save assertion')
raise SystemExit(1 if misses else 0)
