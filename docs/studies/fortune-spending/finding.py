"""Reproduce the brief's consumption-share miss without making it a game law."""
import json
from pathlib import Path
import sys

path = Path(sys.argv[1])
data = json.loads(path.read_text(encoding='utf-8'))
real = json.loads(path.with_name('real-benchmarks.json').read_text(encoding='utf-8'))
other_goods = 100*real['otherGoodsBillions']/real['gdpBillions']
misses = 0
for name, case in data.items():
    for window, result in case['windows'].items():
        share = result['native']['consumptionPctGdp']
        gap = result['native']['fixedGapPctGdp']
        print(f'{name} {window}: C/GDP={share:.6f}%; 67.6% target gap={gap:.6f}pp')
        counter = result['native']['luxSpendPctGdp']
        meals = result['native']['mealsToBeaFoodServices']
        print(f'  counter={counter:.6f}% versus other goods {other_goods:.6f}%; oversized-counter premise={counter > other_goods}; meals/food-services={meals:.6f}')
        misses += share < 67.6
print(f'{misses} target misses; this is a design comparison, not a conservation/save assertion')
raise SystemExit(1 if misses else 0)
