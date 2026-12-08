"""Publish annual native observations and monthly-scenario summaries.

Usage: python -I report.py INPUT_DIR OUTPUT_DIR
Only full January/December blocks enter the tables. The headline is the
median of annual ratios from m240 through m2400; the old-city window is
m2400..3996. A ratio of sums is used inside each year, never mean ratios.
"""
import csv
import hashlib
import json
import pathlib
import statistics
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from prototype import ARMS, TARGET, annual, experiment, load

source, out = map(pathlib.Path, sys.argv[1:])
out.mkdir(parents=True, exist_ok=True)
summary = {}
constants = json.loads((source/'model-constants.json').read_text(encoding='utf-8'))
for name in ('seed0', 'seed1', 'rotterdam'):
    path = source / (name+'.csv')
    rows = load(path)
    months = [int(r['month']) for r in rows]
    assert months == list(range(2, months[-1]+1)), (name, 'missing/duplicate month')
    assert months[-1] >= (4000 if name == 'seed0' else 2400), (name, 'unfinished run')
    for r in rows:
        for prefix in ('pool', 'household'):
            assert not (abs(r[prefix+'Residual']) > constants['moneyCent'] and r[prefix+'Relative'] > 1e-7), (name, r['month'], prefix)
        assert abs(r['paidObserved']-r['luxSpend']) <= 1e-9*max(1., r['luxSpend']), (name, r['month'], 'purchase hook mismatch')
        assert abs(r['quotePrice']-r['mealPrice']) <= 1e-12*max(1.,r['mealPrice']), (name,r['month'],'last quote is not paid price')
    years = annual(rows)
    with (out/(name+'-annual.csv')).open('w', encoding='utf-8', newline='') as f:
        w = csv.DictWriter(f, fieldnames=years[0], lineterminator='\n')
        w.writeheader(); w.writerows(years)
    windows = {'m240-2400':[x for x in years if 240 <= x['month'] <= 2400]}
    if name == 'seed0':
        windows['m2400-3996'] = [x for x in years if 2400 <= x['month'] <= 3996]
    case = {'sha256':hashlib.sha256(path.read_bytes()).hexdigest(), 'months':len(rows), 'windows':{}}
    for label, native in windows.items():
        metrics = {}
        for key in ('consumption','goods','housing','government','investment','netExports','dpi','luxSpend','mealSpend','wealthPlan','healthCost','educationCost','transitCost','healthFees','educationFees','transitFares'):
            metrics[key+'PctGdp'] = statistics.median(100*x[key]/x['gdp'] for x in native)
        metrics['spendingBaseYearsGdp'] = statistics.median(x['spendingBaseClose']/x['gdp'] for x in native)
        metrics['paidWealthPctLuxury'] = statistics.median(100*x['paidWealth']/max(1e-300,x['luxSpend']) for x in native)
        metrics['wealthPctDesiredLuxury'] = statistics.median(100*x['wealthPlan']/max(1e-300,x['luxWant']) for x in native)
        metrics['fixedGapPctGdp'] = statistics.median(100*(TARGET-x['consumption']/x['gdp']) for x in native)
        metrics['domesticAdditionPctGdp'] = metrics['fixedGapPctGdp']/(1-TARGET)
        metrics['feeBridgePctGdp'] = statistics.median(100*(x['consumption']+x['healthFees']+x['educationFees']+x['transitFares'])/x['gdp'] for x in native)
        metrics['grossSocialBridgePctGdp'] = statistics.median(100*(x['consumption']+x['healthCost']+x['educationCost']+x['transitCost'])/x['gdp'] for x in native)
        arm_summary = {}
        for arm in ARMS:
            experiments = {int(r['month']):experiment(r,arm) for r in rows if r['gdp']>0}
            ratios = []
            for y in native:
                cells = [experiments[m] for m in range(int(y['month'])-11,int(y['month'])+1)]
                totals = {key:sum(c[key] for c in cells) for key in cells[0]}
                ratios.append({key:100*totals[key]/y['gdp'] for key in ('diversion','wishes','local','abroad','cashRetained','fixedGap')}
                              | {'consumptionPctGdp':100*totals['consumption']/totals['gdp']})
            arm_summary[arm] = {key:statistics.median(r[key] for r in ratios) for key in ratios[0]}
        case['windows'][label] = {'native':metrics,'arms':arm_summary}
    summary[name] = case
    print(name, 'months', len(rows), 'annual', len(years), 'money laws and observation receipts passed')
(out/'summary.json').write_text(json.dumps(summary,indent=2)+'\n', encoding='utf-8',newline='\n')
print('all monthly counterparty and GDP scenario identities passed')
