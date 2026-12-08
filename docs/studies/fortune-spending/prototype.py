"""Fixed-path stock/flow experiments, opt-in and outside the game's model.

No changed simulation is claimed: these are one-period counterfactual books.
They keep the native cities' quantities, incomes and prices. Use --arm to
enable a portfolio; --arm baseline changes no book. Independent assertions
check both sides of every transfer and the national-accounts identity.
"""
import argparse
import csv
import math
from pathlib import Path
import statistics

TARGET = .676
ARMS = ('baseline', 'cut-only', 'local', 'travel', 'meals', 'mixed', 'neutral')
# Explicit design scenarios, not estimates of causal consumption elasticities.
# Mixed uses 75% local household services, 25% imported services.


def experiment(row, arm):
    gdp, consumption = row['gdp'], row['consumption']
    # Matched paid diversion. It does not claim unfulfilled wishes are cash.
    # All of paid luxury is the ceiling; surplus stays at its current share.
    diversion = .6 * row['paidWealth']
    old_imports = diversion * min(1., row['luxLanded'] / max(row['luxPrice'], 1e-300))
    # Receipt less foreign procurement, before unchanged domestic logistics,
    # taxes, payroll and other costs. This is not the shop's net profit.
    retail_residue = diversion - old_imports
    local = abroad = 0.
    if arm == 'local':
        local = diversion
    elif arm == 'travel':
        abroad = diversion
    elif arm == 'meals':
        # Generous upper bound: all spare seats can buy another meal at the
        # current price. Food-appetite and cell-level gates can only lower it.
        possible_units = min(row['mealCoverage'], row['altMealUnits'])
        local = min(diversion, max(0., possible_units - row['mealsServed']) * row['quotePrice'])
    elif arm == 'mixed':
        local, abroad = .75 * diversion, .25 * diversion
    elif arm == 'neutral':
        # Match the old foreign procurement as well as the household debit.
        # Local services here still assume no new imported inputs.
        local, abroad = retail_residue, old_imports
    elif arm == 'baseline':
        diversion = old_imports = retail_residue = 0.
    elif arm != 'cut-only':
        raise ValueError(arm)
    new_spend = local + abroad
    hh_cash_retained = diversion - new_spend
    # Named counterparties: households, old shops, service sellers, world.
    shops = -retail_residue
    sellers = local
    foreign = abroad - old_imports
    assert abs(hh_cash_retained + shops + sellers + foreign) <= 1e-8 * max(1., diversion)
    c_new = consumption - diversion + new_spend
    # Gross local service sales (including meals here) have no new imported
    # inputs or pantry depletion: an optimistic GDP accounting scenario.
    # Travel is fully imported, so it contributes C and M equally.
    g_new = gdp - retail_residue + local
    nx_delta = old_imports - abroad
    assert abs((c_new - consumption) + nx_delta - (g_new - gdp)) <= 1e-8 * max(1., gdp)
    if arm == 'neutral':
        assert abs(hh_cash_retained) <= 1e-12*max(1.,diversion)
        assert foreign == 0
        assert abs(c_new-consumption) <= 1e-12*max(1.,abs(consumption))
        assert abs(g_new-gdp) <= 1e-12*max(1.,abs(gdp))
    return dict(diversion=diversion, wishes=.6 * row['wealthPlan'], local=local,
                abroad=abroad, cashRetained=hh_cash_retained,
                oldRetailCashChange=shops, worldCashChange=foreign,
                consumption=c_new, gdp=g_new,
                fixedGap=TARGET*g_new-c_new,
                domesticGap=(TARGET*g_new-c_new)/(1-TARGET),
                importedGap=TARGET*g_new-c_new)


def annual(rows):
    """Sum flows, average stocks, retain maximum absolute audit errors."""
    result = []
    by_month = {int(x['month']): x for x in rows}
    stock = {'bookNetWorth', 'spendingBaseClose', 'people', 'luxWorkers', 'luxPosts',
             'luxLanded', 'luxPrice', 'mealPrice', 'mealCoverage', 'mealWorkers',
             'mealPosts', 'planCells', 'households', 'quotePrice'}
    audit = {'poolResidual','poolRelative','householdResidual','householdRelative'}
    for end in range(12, max(by_month)+1, 12):
        window = [by_month.get(m) for m in range(end-11, end+1)]
        if any(x is None for x in window):
            continue
        a = {key: (max(abs(x[key]) for x in window) if key in audit else
                   sum(x[key] for x in window) / (12 if key in stock else 1))
             for key in rows[0] if key != 'month'}
        a['month'] = end
        result.append(a)
    return result


def load(path):
    with open(path, encoding='utf-8') as source:
        return [{key: float(value) for key, value in row.items()} for row in csv.DictReader(source)]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('csv', nargs='+', type=Path)
    parser.add_argument('--arm', choices=ARMS, required=True)
    parser.add_argument('--out', type=Path, required=True)
    parser.add_argument('--require-drain', action='store_true', help='return red if any replacement from m240 onward retains released household cash')
    args = parser.parse_args()
    output = []
    for path in args.csv:
        rows = load(path)
        months = [int(r['month']) for r in rows]
        assert months == list(range(months[0],months[-1]+1)), (path,'incomplete monthly coverage')
        for row in rows:
            assert all(math.isfinite(v) for v in row.values()), (path,row['month'],'nonfinite input')
            output.append(dict(city=path.stem, month=row['month'], **experiment(row,args.arm)))
    with args.out.open('w', encoding='utf-8', newline='') as out:
        writer = csv.DictWriter(out, fieldnames=output[0], lineterminator='\n')
        writer.writeheader()
        writer.writerows(output)
    print(args.arm, len(output), 'monthly counterparty and GDP identities passed')
    misses = [r for r in output if r['month'] >= 240 and r['cashRetained'] > 1e-9*max(1.,r['diversion'])]
    if args.require_drain:
        print(len(misses), 'months retain cash released by the cut')
        raise SystemExit(1 if misses else 0)


if __name__ == '__main__':
    main()
