"""Publish annual native observations and monthly-scenario summaries.

Usage: python -I report.py INPUT_DIR OUTPUT_DIR
Only full January/December blocks enter the tables. The headline is the
median of annual ratios from m240 through m2400; the old-city window is
m2400..3996. A ratio of sums is used inside each year, never mean ratios.
"""
import argparse
import csv
import hashlib
import json
import math
import pathlib
import statistics
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from prototype import ARMS, TARGET, annual, experiment, load

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('input', type=pathlib.Path)
parser.add_argument('output', type=pathlib.Path)
parser.add_argument('--city', action='append', choices=('seed0','seed1','rotterdam'),
                    help='validate one completed case; default publishes all three')
args = parser.parse_args()
source, out = args.input, args.output
selected = args.city or ('seed0','seed1','rotterdam')
reference_main = '415946a50f5b53d1cb21d8c4a63a59db57f4157d'
assert (source/'main.txt').read_text().strip() == reference_main, 'renew the booking/no-reform source proof for a different main'
out.mkdir(parents=True, exist_ok=True)
summary = {}
constants = json.loads((source/'model-constants.json').read_text(encoding='utf-8'))
# Same-vintage GDP/other goods: LQ1's retained NIPA 1.1.5/2.4.5U,
# documented in sources.md. Food services comes from the adjacent 2.5.5.
real_rows = {int(r['line']):r for r in csv.DictReader((pathlib.Path(__file__).parent/'real-functions.csv').open(encoding='utf-8'))}
real = {'gdpBillions':30861.292, 'otherGoodsBillions':2940.6,
        'foodServicesBillions':float(real_rows[101]['2025_billions_usd']),
        'grossForeignTravelBillions':float(real_rows[129]['2025_billions_usd'])}
other_goods = real['otherGoodsBillions']/real['gdpBillions']
food_services = real['foodServicesBillions']/real['gdpBillions']
for name in selected:
    path = source / (name+'.csv')
    rows = load(path)
    months = [int(r['month']) for r in rows]
    assert months == list(range(2, months[-1]+1)), (name, 'missing/duplicate month')
    assert months[-1] >= (4000 if name == 'seed0' else 2400), (name, 'unfinished run')
    for r in rows:
        assert all(math.isfinite(v) for v in r.values()), (name,r['month'],'nonfinite observation')
        assert abs(r['gdp']-r['consumption']-r['government']-r['investment']-r['netExports']) <= 1e-9*max(1.,abs(r['gdp'])), (name,r['month'],'native GDP identity')
        for prefix in ('pool', 'household'):
            assert not (abs(r[prefix+'Residual']) > constants['moneyCent'] and r[prefix+'Relative'] > 1e-7), (name, r['month'], prefix)
        assert abs(r['paidObserved']-r['luxSpend']) <= 1e-9*max(1., r['luxSpend']), (name, r['month'], 'purchase hook mismatch')
        assert 0 <= r['paidWealth'] <= r['paidObserved'] + 1e-9*max(1.,r['paidObserved']), (name,r['month'],'invalid paid attribution')
        assert r['paidWealth'] <= r['wealthPlan'] + 1e-9*max(1.,r['wealthPlan']), (name,r['month'],'paid wealth exceeds its plan')
        assert r['luxPrice'] > 0 and r['luxLanded'] >= 0, (name,r['month'],'invalid procurement price')
        assert abs(r['quotePrice']-r['mealPrice']) <= 1e-12*max(1.,r['mealPrice']), (name,r['month'],'last quote is not paid price')
        assert r['altMealUnits'] >= r['nativeMealUnits'], (name,r['month'],'additional wants/cash lower the meal quote')
    years = annual(rows)
    # Source-pinned original player never reforms its fresh currency.
    # The pending household bill enters the next statement's C; full
    # annual blocks all have the needed preceding monthly observation.
    by_month = {int(r['month']):r for r in rows}
    for year in years:
        end = int(year['month'])
        year['bookedCounter'] = sum(by_month[m-1]['luxSpend'] for m in range(end-11,end+1))
        year['bookedPaidWealth'] = sum(by_month[m-1]['paidWealth'] for m in range(end-11,end+1))
        year['otherBookedConsumption'] = year['consumption']-year['bookedCounter']
    with (out/(name+'-annual.csv')).open('w', encoding='utf-8', newline='') as f:
        w = csv.DictWriter(f, fieldnames=years[0], lineterminator='\n')
        w.writeheader(); w.writerows(years)
    windows = {'m240-2400':[x for x in years if 240 <= x['month'] <= 2400]}
    if name == 'seed0':
        windows['m2400-3996'] = [x for x in years if 2400 <= x['month'] <= 3996]
        windows['m240-3996'] = [x for x in years if 240 <= x['month'] <= 3996]
    quotes = [r['luxLanded']/r['luxPrice'] for r in rows]
    case = {'sha256':hashlib.sha256(path.read_bytes()).hexdigest(), 'months':len(rows),
            'procurementQuoteRatioRange':[min(quotes),max(quotes)],
            'procurementRatioCapMonths':sum(q>1 for q in quotes),
            'nativeAuditMax':{key:max(abs(r[key]) for r in rows)
                              for key in ('poolResidual','poolRelative','householdResidual','householdRelative')},
            'windows':{}}
    for label, native in windows.items():
        metrics = {}
        for key in ('consumption','bookedCounter','otherBookedConsumption','goods','housing','government','investment','netExports','dpi','luxSpend','mealSpend','wealthPlan','healthCost','educationCost','transitCost','healthFees','educationFees','transitFares'):
            metrics[key+'PctGdp'] = statistics.median(100*x[key]/x['gdp'] for x in native)
        metrics['otherConsumptionAtTargetPctGdp'] = statistics.median(100*(TARGET-x['bookedCounter']/x['gdp']) for x in native)
        metrics['point4BookedCounterPctGdp'] = statistics.median(100*(x['bookedCounter']-.6*x['bookedPaidWealth'])/x['gdp'] for x in native)
        metrics['otherAfterMatchedReclassificationPctGdp'] = statistics.median(100*(x['otherBookedConsumption']+.6*x['bookedPaidWealth'])/x['gdp'] for x in native)
        metrics['otherAtMatchedPoint4TargetPctGdp'] = statistics.median(100*(TARGET-(x['bookedCounter']-.6*x['bookedPaidWealth'])/x['gdp']) for x in native)
        metrics['spendingBaseYearsGdp'] = statistics.median(x['spendingBaseClose']/x['gdp'] for x in native)
        metrics['paidWealthPctLuxury'] = statistics.median(100*x['paidWealth']/max(1e-300,x['luxSpend']) for x in native)
        metrics['wealthPctDesiredLuxury'] = statistics.median(100*x['wealthPlan']/max(1e-300,x['luxWant']) for x in native)
        metrics['point4CounterPctGdp'] = statistics.median(100*(x['luxSpend']-.6*x['paidWealth'])/x['gdp'] for x in native)
        # Unconstrained diagnostic: >1 means even the existing counter is
        # below the product mark; it is not a proposed spending share.
        adjustable = [x for x in native if x['paidWealth'] > 0]
        metrics['counterShareDiagnosticDefinedYears'] = len(adjustable)
        metrics['counterShareDiagnosticUndefinedYears'] = len(native)-len(adjustable)
        metrics['counterShareAtOtherGoodsMark'] = (statistics.median(1-(x['luxSpend']-other_goods*x['gdp'])/x['paidWealth'] for x in adjustable)
                                                  if adjustable else None)
        metrics['mealsToBeaFoodServices'] = metrics['mealSpendPctGdp']/(100*food_services)
        metrics['fixedGapPctGdp'] = statistics.median(100*(TARGET-x['consumption']/x['gdp']) for x in native)
        metrics['domesticAdditionPctGdp'] = metrics['fixedGapPctGdp']/(1-TARGET)
        metrics['netExportsAfterFixedYShiftPctGdp'] = statistics.median(100*(x['netExports']-(TARGET*x['gdp']-x['consumption']))/x['gdp'] for x in native)
        metrics['feeBridgePctGdp'] = statistics.median(100*(x['consumption']+x['healthFees']+x['educationFees']+x['transitFares'])/x['gdp'] for x in native)
        metrics['grossSocialBridgePctGdp'] = statistics.median(100*(x['consumption']+x['healthCost']+x['educationCost']+x['transitCost'])/x['gdp'] for x in native)
        for endpoint in (2400, 3996):
            year = next((y for y in native if y['month'] == endpoint), None)
            if year:
                metrics['cutOnlyCashAddedYearsGdpAt'+str(endpoint)] = sum(experiment(r,'cut-only')['cashRetained'] for r in rows if r['month']<=endpoint)/year['gdp']
        arm_summary = {}
        for arm in ARMS:
            experiments = {int(r['month']):experiment(r,arm) for r in rows}
            ratios = []
            for y in native:
                cells = [experiments[m] for m in range(int(y['month'])-11,int(y['month'])+1)]
                totals = {key:sum(c[key] for c in cells) for key in cells[0]}
                assert totals['gdp'] > 0, (name,label,arm,y['month'],'scenario ratio has no positive annual GDP denominator')
                ratios.append({key:100*totals[key]/y['gdp'] for key in ('diversion','wishes','local','abroad','cashRetained','oldRetailCashChange','worldCashChange','fixedGap')}
                              | {'consumptionPctGdp':100*totals['consumption']/totals['gdp']})
                if arm == 'meals':
                    ratios[-1]['totalMealsPctGdp'] = 100*(y['mealSpend']+totals['local'])/y['gdp']
            arm_summary[arm] = {key:statistics.median(r[key] for r in ratios) for key in ratios[0]}
        case['windows'][label] = {'annualObservations':len(native),'native':metrics,'arms':arm_summary}
    summary[name] = case
    print(name, 'months', len(rows), 'annual', len(years), 'money laws and observation receipts passed')
(out/'summary.json').write_text(json.dumps(summary,indent=2)+'\n', encoding='utf-8',newline='\n')
(out/'model-constants.json').write_text(json.dumps(constants,indent=2)+'\n', encoding='utf-8',newline='\n')
(out/'real-benchmarks.json').write_text(json.dumps(real,indent=2)+'\n', encoding='utf-8',newline='\n')
receipt = {'mainCommit':(source/'main.txt').read_text().strip(),
           'observationCompileCommit':(source/'source.txt').read_text().strip(),
           'bookedCounterMethod':'prior monthly paid bill; no primary currency reform on this reference source/player',
           'dataHashesReceipt':(source/'data-hashes.txt').read_text(encoding='utf-16').strip(),
           'observerFiles':{name:hashlib.sha256((pathlib.Path(__file__).parent/name).read_bytes()).hexdigest()
                            for name in ('FortuneProbe.java','FortuneRun.java','prepare.py')},
           'privateSources':{p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted((source/'src').glob('*.java'))},
           'privateClasses':{p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted((source/'classes/ham/citybuildersim').glob('*.class'))},
           'rawCsvSha256':{name:case['sha256'] for name,case in summary.items()}}
(out/'provenance.json').write_text(json.dumps(receipt,indent=2)+'\n', encoding='utf-8',newline='\n')
labels = [('seed0','m240-2400','seed 0'),('seed1','m240-2400','seed 1'),
          ('rotterdam','m240-2400','Rotterdam'),('seed0','m2400-3996','seed 0, old'),
          ('seed0','m240-3996','seed 0, LQ1 full-window convention')]
labels = [row for row in labels if row[0] in selected]
lines = ['# Current-main measurements', '',
         'Median annual ratios; flows summed before division, stocks averaged. Source: the adjacent annual CSVs and summary.json. Percentages below are percentages of native GDP unless a column says otherwise. Separate component medians need not sum to 100%; the underlying monthly GDP identities are checked.', '',
         '| city/window | C | counter paid | meals paid | desired wealth term | spending base, years GDP |',
         '|---|---:|---:|---:|---:|---:|']
for name,window,label in labels:
    m=summary[name]['windows'][window]['native']
    keys=('consumptionPctGdp','luxSpendPctGdp','mealSpendPctGdp','wealthPlanPctGdp','spendingBaseYearsGdp')
    lines.append('| '+label+' | '+' | '.join(f'{m[k]:.3f}' for k in keys)+' |')
lines += ['', '| city/window | booked counter C | other booked C | other C required at 67.6%, fixed Y and unchanged booked counter |',
          '|---|---:|---:|---:|---:|']
for name,window,label in labels:
    m=summary[name]['windows'][window]['native']
    keys=('bookedCounterPctGdp','otherBookedConsumptionPctGdp','otherConsumptionAtTargetPctGdp')
    lines.append('| '+label+' | '+' | '.join(f'{m[k]:.3f}' for k in keys)+' |')
lines += ['', 'Booked counter C uses the prior monthly payment, under the pinned original player\'s no-currency-reform proof. It excludes scrap sales; live payments are shown separately above. Present and required other C are separate medians: subtracting those displayed columns need not equal the median annual target gap.', '',
          '| city/window | matched .4 booked counter | other C after fully reclassifying the paid diversion, fixed Y | other C required at 67.6%, that counter and fixed Y |',
          '|---|---:|---:|---:|']
for name,window,label in labels:
    m=summary[name]['windows'][window]['native']
    keys=('point4BookedCounterPctGdp','otherAfterMatchedReclassificationPctGdp','otherAtMatchedPoint4TargetPctGdp')
    lines.append('| '+label+' | '+' | '.join(f'{m[k]:.3f}' for k in keys)+' |')
lines += ['', 'This reclassification uses the previous month\'s paid wealth attribution for both sides, preserving native annual C and Y by construction. It is a phase-aligned component sensitivity, not a prediction of sales after changing desired shares or building services. The annual target gap is unchanged.', '',
          '| city/window | paid wealth / counter bills, % | matched paid-diversion counter / native GDP | unconstrained frozen counter coefficient, fraction | meals / BEA food services, times |',
          '|---|---:|---:|---:|---:|']
for name,window,label in labels:
    m=summary[name]['windows'][window]['native']
    keys=('paidWealthPctLuxury','point4CounterPctGdp','counterShareAtOtherGoodsMark','mealsToBeaFoodServices')
    lines.append('| '+label+' | '+' | '.join('undefined' if m[k] is None else f'{m[k]:.3f}' for k in keys)+' |')
lines += ['', '| city/window | DPI | fixed-Y gap to 67.6% | net new fully domestic C needed | C after fees-only bridge | C after gross social-service bridge (not BEA PCE) |',
          '|---|---:|---:|---:|---:|---:|']
for name,window,label in labels:
    m=summary[name]['windows'][window]['native']
    keys=('dpiPctGdp','fixedGapPctGdp','domesticAdditionPctGdp','feeBridgePctGdp','grossSocialBridgePctGdp')
    lines.append('| '+label+' | '+' | '.join(f'{m[k]:.3f}' for k in keys)+' |')
lines += ['', '| city/window | investment / GDP | government / GDP | net exports / GDP | NX after fixed-Y C/NX shift (unfunded accounting option) |',
          '|---|---:|---:|---:|---:|']
for name,window,label in labels:
    m=summary[name]['windows'][window]['native']
    keys=('investmentPctGdp','governmentPctGdp','netExportsPctGdp','netExportsAfterFixedYShiftPctGdp')
    lines.append('| '+label+' | '+' | '.join(f'{m[k]:.3f}' for k in keys)+' |')
lines += ['', '| city/window | matched paid debit released | .6 of desired wealth term | additional meals, generous upper bound | cash retained with meals | all-local C/new GDP | all-travel C/new GDP | mixed C/new GDP |',
          '|---|---:|---:|---:|---:|---:|---:|---:|']
for name,window,label in labels:
    a=summary[name]['windows'][window]['arms']
    values=(a['local']['diversion'],a['local']['wishes'],a['meals']['local'],a['meals']['cashRetained'],
            a['local']['consumptionPctGdp'],a['travel']['consumptionPctGdp'],a['mixed']['consumptionPctGdp'])
    lines.append('| '+label+' | '+' | '.join(f'{v:.3f}' for v in values)+' |')
lines += ['', 'The local/travel/mixed arms retain zero released household cash at the matched transaction. The cut-only arm retains the whole released-debit column. These side books recognize live payments and marginal procurement simultaneously at current quotes, using native C/GDP as a reference baseline. Native counter statements lag those payments by one month: the scenario ratios are illustrative sensitivities, not booking-aligned annual replacements or played economies.', '',
          '| city/window | total meals at generous bound / native GDP | bound meals / BEA food services, times |',
          '|---|---:|---:|']
for name,window,label in labels:
    a=summary[name]['windows'][window]['arms']['meals']
    values=(a['totalMealsPctGdp'],a['totalMealsPctGdp']/(100*food_services))
    lines.append('| '+label+' | '+' | '.join(f'{v:.3f}' for v in values)+' |')
lines += ['',
          '| city/window | neutral local receipts | neutral travel | neutral travel / BEA gross outward travel, times | 75/25 world cash change (negative means retained in city) |',
          '|---|---:|---:|---:|---:|']
for name,window,label in labels:
    a=summary[name]['windows'][window]['arms']
    values=(a['neutral']['local'],a['neutral']['abroad'],
            a['neutral']['abroad']/(100*real['grossForeignTravelBillions']/real['gdpBillions']),a['mixed']['worldCashChange'])
    lines.append('| '+label+' | '+' | '.join(f'{v:.3f}' for v in values)+' |')
lines += ['', 'Neutral preserves the former foreign payment and household debit under zero-new-import local services, so C and GDP are unchanged in its fixed books. It does not establish a household wealth bound.', '']
lines += ['| city, endpoint | cut-only cash accumulated since m2 / native endpoint-year GDP |',
          '|---|---:|']
for name,end in [('seed0',2400),('seed1',2400),('rotterdam',2400),('seed0',3996)]:
    if name not in selected:
        continue
    window = 'm240-2400' if end == 2400 else 'm2400-3996'
    value=summary[name]['windows'][window]['native']['cutOnlyCashAddedYearsGdpAt'+str(end)]
    lines.append(f'| {name}, m{end} | {value:.3f} |')
lines += ['', 'This is accumulated released cash with the native path otherwise fixed. It is not a simulated wealth path, an annual median, or an addition normalized by the candidate economy\'s GDP.', '']
if 'seed0' in selected:
    lines += ['| seed 0, year ending | C/GDP | counter/GDP | meals/GDP | desired wealth/GDP | spending base/annual GDP |',
              '|---|---:|---:|---:|---:|---:|']
    for y in annual(load(source/'seed0.csv')):
        if y['month'] in (240,600,1200,2400,3996):
            values=tuple(100*y[k]/y['gdp'] for k in ('consumption','luxSpend','mealSpend','wealthPlan'))+(y['spendingBaseClose']/y['gdp'],)
            lines.append('| '+str(int(y['month']))+' | '+' | '.join(f'{v:.3f}' for v in values)+' |')
(out/'tables.md').write_text('\n'.join(lines)+'\n', encoding='utf-8',newline='\n')
print('all monthly counterparty and GDP scenario identities passed')
