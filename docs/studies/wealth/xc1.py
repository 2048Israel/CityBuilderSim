"""XC1-S: laptop-only LongPlaytest experiments, serial per scratch lane; never patch this tree's src.

python docs/studies/wealth/xc1.py run --base 98a7b0ab5 [--variants main pull level] [--seeds 0 1 2 3]
python docs/studies/wealth/xc1.py power-control
python docs/studies/wealth/xc1.py report --output docs/studies/wealth/out/xc1.txt

The scratch checkout and resumable raw runs live in target/xc1-*. Each JVM
launcher reads Windows Get-Counter first (under 75%), records its PID, and
LongPlaytest's own admission reads it again before starting the harness.
End only process trees you started, by their own process ids (capture the PID when you start it), never by image name, a name filter or pkill -f.
"""
import argparse
import contextlib
import csv
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import time

ROOT = Path(__file__).resolve().parents[3]
TREE = ROOT / 'target/xc1-tree'
RUNS = ROOT / 'target/xc1-runs'
BASH = 'C:/Program Files/Git/bin/bash.exe'
JAVA = 'C:/Program Files/Java/jdk-21/bin/java.exe'
MVN = 'C:/Documents/Maven/apache-maven-3.9.16/bin/mvn'
DATA = 'C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data'
PACKAGE = Path('src/main/java/ham/citybuildersim')

TRACE = r'''package ham.citybuildersim;
import java.io.*;
import java.nio.file.*;
import java.util.*;
/** XC1 study observer: reads completed months, changes no model state. */
final class XC1Trace {
    static Game primary;
    static PrintWriter rows, flows;
    static void month(Game g) {
        if (g != primary) return;
        try {
            if (rows == null) {
                Path p = Path.of(System.getProperty("xc1.out"));
                rows = new PrintWriter(Files.newBufferedWriter(p.resolve("months.csv")), true);
                flows = new PrintWriter(Files.newBufferedWriter(p.resolve("flows.csv")), true);
                rows.println("month,pop,gdp,fxParity,reached,target,trade,income,financial,overall,vaultInterest,remittance,fundTransfer,cash,fund,hhInterest,hhSent,hhHome,bizInterest,auditResidual,pid");
                flows.println("month,label,amount");
            }
            MoneyAudit.Result a = g.getLastMoneyAudit();
            ForeignAccounts f = g.getForeignAccounts();
            NationalAccounts n = g.getEconomyManager().getNationalAccounts();
            double[] v = { g.getMonth(), g.getPopulationManager().getPopulation(), n.getGdp(),
                f.getRate()/f.getParity(), f.getBalanceReached(), f.balanceTarget(),
                a.tradeBalance(), a.incomeBalance(), a.financialAccount(), a.foreignBalance(),
                f.getVaultInterest(), n.getCentralBankRemittance(), n.getFundTransfer(),
                g.getCash(), g.fundValue(), g.getHouseholdBalance().getForeignInterest(),
                g.getHouseholdBalance().getSentAbroad(), g.getHouseholdBalance().getBroughtHome(),
                g.getOutwardInvestment().getInterestThisMonth(), a.residual, ProcessHandle.current().pid() };
            for (int i=0; i<v.length; i++) { if(i>0) rows.print(','); rows.printf(Locale.ROOT,"%.12g",v[i]); }
            rows.println();
            for (String line : a.detail.split("\n")) {
                String s = line.trim();
                if (!(s.startsWith("+") || s.startsWith("-"))) continue;
                int cut = s.lastIndexOf(' ');
                flows.println(g.getMonth()+","+s.substring(0,cut).trim().replace(',', ';')+","+s.substring(cut+1).replace(",",""));
            }
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
'''

def write(path, text):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding='utf-8', newline='\n')

def committed():
    p = subprocess.run(['powershell.exe', '-NoProfile', '-NonInteractive', '-Command',
        "(Get-Counter '\\Memory\\% Committed Bytes In Use').CounterSamples.CookedValue"],
        check=True, capture_output=True, text=True)
    return float(p.stdout.strip())

def guard(command):
    # Freeze inputs across source/data shipments during a multi-hour study.
    frozen = ROOT/'target/xc1-inputs'
    if all((frozen/name).is_file() for name in ('earth-2.bin','world-1.bin')):
        opts = os.environ.get('JDK_JAVA_OPTIONS','')
        for kind, name in [('earth','earth-2.bin'),('world','world-1.bin')]:
            opts = re.sub(r'-Dcbs\.'+kind+r'=\S+', '-Dcbs.'+kind+'='+(frozen/name).as_posix(), opts)
        os.environ['JDK_JAVA_OPTIONS'] = opts
    while True:
        pct = committed()
        if pct < 75:
            break
        print(f'XC1 admission waiting: {pct:.2f}% committed', flush=True)
        time.sleep(15)
    p = subprocess.Popen(command)
    print(f'XC1 JVM launcher PID {p.pid}; committed {pct:.2f}%; {command[0]}', flush=True)
    return p.wait()

def prepare(base):
    frozen = ROOT/'target/xc1-inputs'
    frozen.mkdir(parents=True, exist_ok=True)
    expected = {
        'earth-2.bin':'c897b2421d0b742899c034eeba84a4668f6534cae85e9c5500fa9a26172ae33b',
        'world-1.bin':'fbd11a6a3b880ffeeae4e5c07e7a9d950b3d28f17f7c77656aea7a1071a6fcc1'}
    for name, digest in expected.items():
        file = frozen/name
        if not file.exists(): shutil.copy2(Path(DATA)/name, file)
        with file.open('rb') as f: actual = hashlib.file_digest(f,'sha256').hexdigest()
        if actual != digest:
            raise RuntimeError(f'{name}: data differs from the recorded XC1-S input ({actual})')
    if not TREE.exists():
        subprocess.run(['git', 'worktree', 'add', '--detach', str(TREE), base], cwd=ROOT, check=True)
        for name in ('classes', 'maven-status'):
            if (ROOT/'target'/name).exists():
                shutil.copytree(ROOT/'target'/name, TREE/'target'/name, dirs_exist_ok=True)
        shutil.copy2(ROOT/'target/classpath.txt', TREE/'target/classpath.txt')
    wanted = subprocess.check_output(['git','rev-parse',base+':src'], cwd=ROOT, text=True).strip()
    actual = subprocess.check_output(['git','rev-parse','HEAD:src'], cwd=TREE, text=True).strip()
    if wanted != actual:
        raise RuntimeError('Existing scratch has another source base; choose its --base or a fresh worktree.')
    java = (TREE/PACKAGE/'LongPlaytest.java').read_text(encoding='utf-8')
    if 'XC1Trace.primary' not in java:
        old = 'Game g = new Game(files, played(EARTH));'
        assert java.count(old) == 1
        java = java.replace(old, old+'\n        XC1Trace.primary = g;')
        old = 'static void traceMonth(Game g) {'
        assert java.count(old) == 1
        java = java.replace(old, old+'\n        XC1Trace.month(g);')
        write(TREE/PACKAGE/'LongPlaytest.java', java)
    write(TREE/PACKAGE/'XC1Trace.java', TRACE)
    # Orchestrator authorized two isolated study lanes below75%; assertions stay intact.
    check = TREE/'tools/check-box.sh'
    write(check, check.read_text(encoding='utf-8').replace('ROOM=85', 'ROOM=75').replace('ROOM=80', 'ROOM=75'))
    script = Path(__file__).resolve().as_posix()
    python = Path(sys.executable).as_posix()
    import shlex
    for name, command in [('java', [JAVA]), ('mvn', [BASH, MVN])]:
        words = [python, script, '_guard'] + command
        write(TREE/'target/xc1-bin'/name, '#!/bin/sh\nexec '+ ' '.join(map(shlex.quote, words))+' "$@"\n')

def patch(variant):
    source = subprocess.check_output(['git','show','HEAD:'+str(PACKAGE/'ForeignAccounts.java').replace('\\','/')], cwd=TREE).decode('utf-8')
    if variant == 'pull':
        # Exactly the original make-fx.py's defaults, including its wide +/-4 guard.
        source = source.replace('balanceReached += MARKET_SPEED * (balanceTarget() - balanceReached);',
            'balanceReached = balanceReached * Math.pow(.5, 1 / 120.0)'
            ' + .025 * (gdpTrailing > 0 ? -(currentTrailing + financialTrailing) / gdpTrailing : 0);'
            '\n        balanceReached = Math.max(-4, Math.min(4, balanceReached));')
    elif variant == 'level':
        old = 'return Math.max(-BALANCE_CAP, Math.min(BALANCE_CAP, raw));'
        assert source.count(old) == 1
        source = source.replace(old, 'return raw;')
    file = TREE/PACKAGE/'ForeignAccounts.java'
    if file.read_text(encoding='utf-8') != source:
        write(file, source)

def run(variants, seeds, requested_base):
    prepare(requested_base)
    base = subprocess.check_output(['git','rev-parse','HEAD'], cwd=TREE, text=True).strip()
    for variant in variants:
        patch(variant)
        for seed in seeds:
            dest = RUNS/f'{variant}-{seed}'
            dest.mkdir(parents=True, exist_ok=True)
            if (dest/'result.json').exists():
                print(f'RESUME skip {variant}-{seed}', flush=True)
                continue
            env = os.environ.copy()
            env['PATH'] = str(TREE/'target/xc1-bin')+os.pathsep+env['PATH']
            env['JDK_JAVA_OPTIONS'] = (f'-Dcbs.earth={DATA}/earth-2.bin -Dcbs.world={DATA}/world-1.bin '
                f'-Dplaytest.seed={seed} -Dplaytest.months=2400 -Dplaytest.autopilot=true '
                f'-Dxc1.out={dest.as_posix()} -Dcbs.parallel=1 -Dcbs.admit=C:/PROGRA~1/Git/bin/bash.exe')
            started = time.time()
            with (dest/'check.txt').open('w', encoding='utf-8') as log:
                p = subprocess.Popen([BASH,'-c','./batch-check.sh --here LongPlaytest'], cwd=TREE, env=env, stdout=log, stderr=subprocess.STDOUT)
                print(f'START {variant}-{seed} launcher PID {p.pid}', flush=True)
                code = p.wait()
            for file in ('LongPlaytest.log', 'suite.txt', 'compile.txt', 'known-reds.txt'):
                src = TREE/'target/checks'/file
                if src.exists(): shutil.copy2(src, dest/file)
            rows = readrows(dest)
            if not rows or rows[-1]['month'] < 2400:
                raise RuntimeError(f'{variant}-{seed} incomplete: exit {code}; see {dest}')
            result = dict(base=base, variant=variant, seed=seed, exit=code, months=rows[-1]['month'],
                          seconds=round(time.time()-started, 1), pid=rows[0]['pid'])
            write(dest/'result.json.tmp', json.dumps(result, indent=2)+'\n')
            os.replace(dest/'result.json.tmp', dest/'result.json')
            print('DONE '+json.dumps(result), flush=True)

def readrows(dest):
    file = dest/'months.csv'
    if not file.exists(): return []
    with file.open() as f: return [{k:float(v) for k,v in r.items()} for r in csv.DictReader(f)]

POWER_CONTROL = r'''
    /** XC1-S controlled service-cost comparison: independent fixed US household benchmark; no played-run reclassification. */
    static void xc1PowerControl() {
        section("XC1-S: paired ordinary coal and diesel cost of service, original checks retained");
        Game g = new Game(GameFiles.scratch("xc1-power-control"));
        PowerPriceCheck.quietly(g::newGame);
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate coal = bm.getTemplateByName("Coal Power Plant"), diesel = bm.getTemplateByName("Diesel Station");
        // Both fleets serve the SAME mean draw and peak/reserve need at full staffing, same model fuel quotes and wires.
        double draw = 100_000, needed = draw * PowerDispatch.PLAN_PEAK_HOUR * (1 + UtilitiesHandler.USEFUL_RESERVE);
        double kwhHome = 10791.0 / 12; // EIA 2022 average residential customer; already PW8's published anchor.
        double households = draw * PowerDispatch.MONTH_HOURS / kwhHome;
        // Fixed independent BLS 2023 total CU expenditure, expressed in 2025 anchor dollars and then model founding money.
        // CE total expenditure is broader than model consumption; this is a common illustrative budget, never a fitted target.
        double budget = 77280.0 / 12 * PriceLevel.usCpi(2025) / PriceLevel.usCpi(2023) * PriceLevel.FACTOR / 1000;
        double realRate = g.getBusinessInvestment().realTestRate(g.getDebtManager().quoteRate(0, BuildAdvice.LIFE_MONTHS));
        double im = Math.max(0, realRate) / 12;
        double annuityFactor = im > 0 ? im / (1 - Math.pow(1 + im, -BuildAdvice.LIFE_MONTHS)) : 1.0 / BuildAdvice.LIFE_MONTHS;
        double[] prices = new double[2], shares = new double[2], bills = new double[2];
        int side = 0;
        for (BuildingsTemplate plant : java.util.List.of(coal, diesel)) {
            UtilitiesHandler h = new UtilitiesHandler();
            long count = Math.max(1, (long)Math.ceil(Math.max(0, needed - h.getFoundingGridKw()) / plant.getProduction1()));
            double capitalValue = count * g.getEconomyManager().withBuildersTax(bm.structureCost(plant));
            double capital = capitalValue * annuityFactor, repairs = capitalValue * plant.repairsPerYear() / 12;
            UtilitiesHandler.PlantCosts cost = new UtilitiesHandler.PlantCosts(capital, repairs);
            double[] filled = new double[JobType.values().length]; java.util.Arrays.fill(filled, 1);
            long[] jobs = new long[filled.length], waterJobs = new long[filled.length];
            double payroll = 0; double[] wages = g.getLabourMarket().getWages();
            for (JobType job : JobType.values()) { jobs[job.ordinal()] = count * plant.getJobs(job); payroll += jobs[job.ordinal()] * wages[job.ordinal()]; }
            h.updateJobFillRate(filled);
            h.updateUtilitiyWages(wages, jobs, waterJobs);
            h.setWattsConsumption(draw); h.setBilledElectricityDraw(draw);
            h.setPlants(java.util.Map.of(plant, count));
            h.setPlantCostSource(() -> cost);
            h.setFuelPrice(Good::worldImportPrice); // each fuel's own literal world import quote, no price chosen for a result.
            h.setPowerObservationSources(() -> 0, () -> h.getFoundingGridKw() + count * plant.getProduction1());
            h.updateEnergyRatio(); h.strikePower();
            UtilitiesHandler.Book book = h.getStruckBook();
            double running = 0, plantKwh = 0, wantFuel = 0;
            for (UtilitiesHandler.RowRecord row : book.dispatch.rows()) if (row.kwh() > 0 && row.id() == plant.getId()) {
                plantKwh += row.kwh();
                double marginal = plant.fuelPerKwh() * plant.getFuel().worldImportPrice() + plant.getVariableUpkeep() / 1_000_000 * PriceLevel.FACTOR;
                running += row.kwh() * marginal;
                wantFuel += row.kwh() * plant.fuelPerKwh();
            }
            double useful = Math.min(1, needed / (h.getFoundingGridKw() + count * plant.getProduction1()));
            double delivered = book.servedKwh * (1 - PowerDispatch.GRID_LOSSES);
            double wires = PowerDispatch.TRANSMISSION_A_KWH + PowerDispatch.DISTRIBUTION_A_KWH;
            double want = (payroll + running + useful * (capital + repairs)) / delivered + wires;
            check("XC1 " + plant.getName() + ": dispatch serves identical full draw; named generator burns its own fuel; full staff and adequate firm capacity",
                    h.getEnergyRatio() > 1 - TOL && h.getHalfBlocksShort() == 0 && plantKwh > 0 && h.getStruckFirmKw() >= needed
                    && rel(h.getStruckDrawKw(), draw) < TOL && rel(h.getElectricityPayroll(), payroll) < TOL,
                    "count " + count + ", ratio " + h.getEnergyRatio() + ", plant kWh " + plantKwh + ", firm " + h.getStruckFirmKw() + " need " + needed);
            check("XC1 " + plant.getName() + ": actual fuel/variable upkeep, catalog annuity/repairs once, and common wires independently sum to tariff",
                    rel(h.getPlantsRunning(), running) < TOL && rel(h.getUsefulShare(), useful) < TOL && rel(h.getTariffPricePerKwh(), want) < TOL,
                    "tariff " + h.getTariffPricePerKwh() + " independently " + want);
            HomePower hp = new HomePower();
            HousingInventory.Key home = new HousingInventory.Key(1, "home");
            hp.measure(java.util.List.of(new HousingChoice.Lease("fixture", home, households, 0)), java.util.List.of(), k -> kwhHome / PowerDispatch.MONTH_HOURS, 1);
            for (int month = 0; month < RateCase.TEST_YEAR_MONTHS; month++) hp.rateCase().record(h.getTariffPricePerKwh() * delivered, delivered);
            hp.strike(kw -> hp.rateCase().bill(kw * PowerDispatch.MONTH_HOURS));
            double due = hp.pendingTotal(); hp.settle();
            check("XC1 " + plant.getName() + ": held household kWh at annual tariff equals struck, settled and per-household power bills",
                    rel(hp.measuredKw(), draw) < TOL && rel(due, households * kwhHome * want) < TOL
                    && hp.pendingTotal() == 0 && rel(hp.settledTotal(), due) < TOL && rel(hp.billFor("fixture", households), kwhHome * want) < TOL);
            HomePower loaded = new HomePower(); loaded.restore(hp.forSave().copy());
            check("XC1 " + plant.getName() + ": held tariff and settled household bill survive a save-state copy",
                    loaded.rateCase().tariff() == hp.rateCase().tariff() && loaded.settledTotal() == hp.settledTotal());
            prices[side] = want; bills[side] = kwhHome * want; shares[side] = bills[side] / budget;
            System.out.printf(java.util.Locale.ROOT, "XC1_CONTROL %s n=%d meanKW=%.3f needKW=%.3f households=%.6f monthKwh=%.3f budget2025USD=%.9f tariffUSDkWh=%.9f billUSD=%.9f share=%.9f payroll=%.9f running=%.9f capital=%.9f repairs=%.9f useful=%.9f wiresUSDkWh=%.9f freeGridKW=%.3f fuelUnits=%.9f%n",
                    plant.getName(), count, draw, needed, households, kwhHome, budget / PriceLevel.FACTOR * 1000,
                    want / PriceLevel.FACTOR * 1000, bills[side] / PriceLevel.FACTOR * 1000, shares[side], payroll, running, capital, repairs, useful,
                    wires / PriceLevel.FACTOR * 1000, h.getFoundingGridKw(), wantFuel);
            side++;
        }
        check("XC1 paired comparison: same EIA kWh and independent BLS budget; diesel positively raises cost, household bill and spending share",
                prices[1] > prices[0] && bills[1] > bills[0] && shares[1] > shares[0],
                "coal " + shares[0] + ", diesel " + shares[1]);
        System.out.println("XC1_CONTROL_LIMITS: common founding 10MW and model wires retained; fully staffed catalogue fleets and own model fuel quotes; fixed BLS CU expenditure is not the played city's endogenous basket. Original HomePowerCheck cash/utility/audit/save assertions also ran unchanged. This control does not classify level2 or remove its red.");
        sectionEnd();
    }
'''

def power_control(module=None):
    if module is None:
        module = sys.modules[__name__]
    old = module.TREE
    module.TREE = module.ROOT/'target/xc1-power'
    try:
        module.prepare('98a7b0ab5')
        path = module.TREE/module.PACKAGE/'HomePowerCheck.java'
        source = subprocess.check_output(['git','show','HEAD:src/main/java/ham/citybuildersim/HomePowerCheck.java'], cwd=module.TREE).decode('utf-8')
        assert source.count('        fails += PowerPriceCheck.fails;') == 1
        source = source.replace('        fails += PowerPriceCheck.fails;', '        xc1PowerControl();\n        fails += PowerPriceCheck.fails;')
        source = source.rsplit('}',1)[0] + POWER_CONTROL + '\n}\n'
        module.write(path, source)
        env = os.environ.copy(); env['PATH'] = str(module.TREE/'target/xc1-bin')+os.pathsep+env['PATH']
        env['JDK_JAVA_OPTIONS'] = (f'-Dcbs.earth={module.DATA}/earth-2.bin -Dcbs.world={module.DATA}/world-1.bin -Dcbs.parallel=1 -Dcbs.admit=C:/PROGRA~1/Git/bin/bash.exe')
        output = module.ROOT/'target/xc1-power-control.txt'
        with output.open('w', encoding='utf-8') as log:
            p = subprocess.Popen([module.BASH,'-c','./batch-check.sh --here HomePowerCheck'], cwd=module.TREE, env=env, stdout=log, stderr=subprocess.STDOUT)
            print('XC1 power-control Bash PID',p.pid,flush=True)
            code = p.wait()
            log.write('\nHARNESS OUTPUT\n')
            log.write((module.TREE/'target/checks/HomePowerCheck.log').read_text(encoding='utf-8'))
        print('XC1 power-control exit', code, 'output', output, flush=True)
        return code
    finally:
        module.TREE = old


def report(output=None):
    if output is not None:
        path = Path(output)
        path.parent.mkdir(parents=True, exist_ok=True)
        with path.open('w', encoding='utf-8', newline='\n') as f:
            with contextlib.redirect_stdout(f): report()
        return
    print('XC1-S: current-main LongPlaytest; all values in model local-money thousands.')
    print('Model source: 98a7b0ab5 (0.9.310); scratch 07981aba1 differs only in docs/script; src tree: 2c185d45076a47bee3017a03d05da7420eddb182.')
    print('main=capped level; pull=original make-fx defaults; level=only remove balanceTarget clamp.')
    print('GDP shares use sums of the last 12 monthly GDPs, not an ending-month annualisation.')
    print('All observation statistics stop at month 2400; manifests give the full harness horizon.')
    print('For pull, target is the original capped diagnostic, unused by its recurrence; reached is the actual pressure.')
    for dest in sorted(RUNS.glob('*')):
        if not (dest/'result.json').exists(): continue
        result = json.loads((dest/'result.json').read_text())
        rows = [r for r in readrows(dest) if r['month'] <= 2400]
        print('\nRUN '+json.dumps(result, sort_keys=True))
        log = dest/'LongPlaytest.log'
        if log.exists():
            for line in log.read_text(encoding='utf-8', errors='replace').splitlines():
                if re.search(r'\bFAIL\b',line): print('HARNESS '+line.strip())
        print('month pop fx/parity balance-reached NX/GDP income/GDP FA/GDP overall/GDP vaultInt/GDP remittance/GDP fundPay/GDP cash/GDP fund/GDP')
        for m in (120,360,600,1200,1800,2400):
            window = [r for r in rows if m-12 < r['month'] <= m]
            if len(window) != 12: continue
            r = window[-1]; gdp = sum(x['gdp'] for x in window)
            vals = [r['pop'], r['fxParity'], r['reached']]+[sum(x[k] for x in window)/gdp for k in
                ('trade','income','financial','overall','vaultInterest','remittance','fundTransfer')]+[r['cash']/gdp,r['fund']/gdp]
            print(str(m)+' '+' '.join(f'{v:.9g}' for v in vals))
        print('max |pool audit residual|', max(abs(r['auditResidual']) for r in rows))
        print('range fx/parity', min(r['fxParity'] for r in rows), max(r['fxParity'] for r in rows),
              '; range reached', min(r['reached'] for r in rows), max(r['reached'] for r in rows),
              '; months target at/past .20', sum(abs(r['target']) >= .20-1e-10 for r in rows),
              '; months reached at historical +/-4 guard', sum(abs(r['reached']) >= 4-1e-10 for r in rows))
        peak = max((r for r in rows if r['month'] <= 2400), key=lambda r:r['pop'])
        print('population peak through 2400', peak['pop'], 'at month', peak['month'],
              '; ending/peak', next(r['pop'] for r in rows if r['month']==2400)/peak['pop'])
        high = rows[0]; worst = (1, high, high)
        for r in rows:
            if r['month']>2400: break
            if r['pop']>high['pop']: high=r
            if r['pop']/high['pop']<worst[0]: worst=(r['pop']/high['pop'],high,r)
        print('largest population drawdown',1-worst[0],'; peak month',worst[1]['month'],
              '; trough month',worst[2]['month'])
        # Fully measured monthly window: no interpolation or reconstruction from stocks.
        if result['seed'] == 0:
            print('MONTHLY m pop fx/parity reached NX income FA overall vaultInterest; all flows/GDP of that month')
            for r in rows:
                if any(m-12 < r['month'] <= m for m in (120,360,1200,2400)):
                    print(int(r['month']), int(r['pop']), *(f'{r[k]:.8g}' for k in ('fxParity','reached')),
                        *(f'{r[k]/r["gdp"]:.8g}' for k in ('trade','income','financial','overall','vaultInterest')))
        totals = {}
        with (dest/'flows.csv').open() as f:
            for row in csv.DictReader(f):
                if 2388 < int(row['month']) <= 2400:
                    label = row['label']; totals[label] = totals.get(label,0)+float(row['amount'])
        print('AUDIT LINES last 12 months: largest foreign-linked and monetary/fund lines (local thousands)')
        selected = [(k,v) for k,v in totals.items() if any(s in k.lower() for s in
            ('abroad','foreign','world','export','import','vault','remittance','sent','brought','fund transfer','hotmoney','carry','leftwith','arrivedwith'))]
        for k,v in sorted(selected, key=lambda kv: -abs(kv[1]))[:20]: print(f'{k}: {v:.9g}')

    control = ROOT/'target/xc1-power-control.txt'
    if control.exists():
        print('\nPAIRED POWER COST CONTROL (same model, original HomePowerCheck assertions retained)')
        for line in control.read_text(encoding='utf-8', errors='replace').splitlines():
            if line.startswith(('XC1_CONTROL', 'HomePowerCheck: all ok', 'suite     ')):
                print(line)

if __name__ == '__main__':
    if len(sys.argv)>1 and sys.argv[1]=='_guard':
        sys.exit(guard(sys.argv[2:]))
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('action', choices=['run','report','power-control'])
    ap.add_argument('--variants', nargs='+', choices=['main','pull','level'], default=['main','pull','level'])
    ap.add_argument('--seeds', nargs='+', type=int, default=[0,1,2,3])
    ap.add_argument('--base', default='98a7b0ab5', help='public source commit to reproduce; default is XC1-S base')
    ap.add_argument('--lane', default='tree', help='separate scratch checkout for an authorized concurrent run')
    ap.add_argument('--output', help='report file, written directly as UTF-8 with LF endings')
    a=ap.parse_args()
    if not re.fullmatch(r'[a-zA-Z0-9_-]+', a.lane):
        ap.error('--lane must be a simple directory suffix')
    TREE = ROOT / ('target/xc1-'+a.lane)
    if a.action=='run': run(a.variants,a.seeds,a.base)
    elif a.action=='report': report(a.output)
    else: sys.exit(power_control())
