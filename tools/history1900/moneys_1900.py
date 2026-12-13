"""Every money's monthly rate, 1900-01 to 2000-12, in today's units (EP1b-A, 2026-12-13): the file extend.py joins to the world file.

    python -I tools/history1900/moneys_1900.py [--world data/world-1.bin] </dev/null

WHY. The world file begins in 2000. extend.py (docstring) joins each money's century at its first month in the file by a
factor and prints one off by more than 12% as a units fault, so these figures must agree with the file's at 2000. Rate =
units of the money a US dollar in today's units (chained through every reform, as the BIS and PWT write them); the euro
founders' own moneys (extend.LEGACY) are in their own units, 1900-01 to 1998-12.

Sources, in order for each month (a month takes the first that has a figure; marks: 3 a figure a source published, 1 an estimate):
  1 bis    BIS, US dollar exchange rates (WS_XRU), monthly averages. BIS terms: free reuse with attribution. The euro area's old
           members and DE are written in euro units: a founder's own money is the euro line x its units a euro (Council Regulation
           (EC) 2866/98). Mark 3. BIS_SCALE, BIS_BLEND and BIS_JOIN mend the BIS's own changes of unit in mid-run (Zambia, Laos,
           North Macedonia, Iraq, Liberia, Cambodia); a gap inside a BIS run up to BIS_BRIDGE months is bridged geometrically (bridge, mark 1).
  2 pwt    Penn World Table 11.0 xr, 1950 on, CC BY 4.0, each year at its mid-year, geometric between, the first and last year of a run held.
  3 clio   Clio Infra, Exchange Rates to US Dollar (doi:10.34894/NBIFGP), CC0 1.0, contemporary units, only for years before the money's
           first BIS or PWT year, chained to it (the breaks of BREAKS where a unit changed).
  4 par    the eight's pars (docs/studies/1900-start/moneys-eight-regimes.csv, units_per_usd, facts of law) and EXTRA_PARS (the rupee's
           15 a pound, 1900-1917): a par outranks PWT's and Clio's annual figures in its months, never the BIS's.
  5 gap    the gap rule, month by month BACKWARD from the nearest later figure (forward after the last), with the home nation's anchor
           in force: peg:ANC (the money holds its par to the anchor's money) or ppp:ANC (anchor USA, own prices, across a year boundary).
  (file    last resort for a money no source has a figure for at all: the world file's own 2000 figures, mark 1; the report says which.)
A money several nations use takes its data from its home nation (the issuer, else the user with the largest gdp_2015usd in 2000).

Writes target/ep1b/century/moneys-1900.tsv and moneys-report.txt. Nothing here reads a Correlates of War figure.
"""
import argparse
import csv
import io
import json
import math
import os
import re
import sys
import time
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.normpath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.join(REPO, 'tools', 'world'))
import worldread                   # noqa: E402
import xlsx                        # noqa: E402
import anchors as A                # noqa: E402
import cpi_1900 as C              # noqa: E402  (ISO_NUMERIC, SOURCES, PWT_XLSX)
import extend as X                 # noqa: E402  (LEGACY, LEGACY_USERS)

WORLD = 'C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data/world-1.bin'
BIS_ZIP = C.SOURCES + '/bis/WS_XRU_csv_col.zip'
CLIO_XLSX = C.SOURCES + '/ep1b-clio-xr/Exchange_Rates_USA-historical.xlsx'
PWT_XLSX = C.PWT_XLSX
WDI_COUNTRIES = C.SOURCES + '/wdi/countries.json'
PARS_CSV = os.path.join(REPO, 'docs', 'studies', '1900-start', 'moneys-eight-regimes.csv')
CPI_TSV = os.path.join(REPO, 'target', 'ep1b', 'century', 'cpi-1900.tsv')
OUT_DIR = os.path.join(REPO, 'target', 'ep1b', 'century')

FIRST_YEAR = 1900
N_MONTHS = 101 * 12                       # 1900-01 to 2000-12
EURO_T = (1999 - FIRST_YEAR) * 12         # 1999-01
LEGACY_LAST = EURO_T - 1                  # 1998-12: the founders' own moneys end
CLIO_FROM = 1890                          # Clio years read: a little before the century, for the guard and the interpolation at its start

# The euro's fixed conversion rates (Council Regulations), units of the old money a euro, for the moneys of the nations that took
# the euro after 1999 and are in the file by their own code (the same facts as tools/world/econ_paths_moneys.EURO_CONVERSION, which
# is read only here), and Bulgaria's lev, a currency board at 1.95583 to the euro: the BIS writes all of them in euros. (Germany's mark is
# the EUR line itself: the BIS's DE row is the mark / 1.95583, the study's call, chained through the Rentenmark and the Reichsmark.)
EURO_CONVERSION = {'GRD': 340.750, 'SIT': 239.640, 'CYP': 0.585274, 'MTL': 0.429300, 'SKK': 30.1260, 'EEK': 15.6466,
                   'LVL': 0.702804, 'LTL': 3.45280, 'HRK': 7.53450, 'BGN': 1.95583}

# Where a money's BIS series is under another area or in other units (the maker of the world file's own table, tools/world/econ_paths_moneys.UNITS,
# read only): code -> (BIS area, factor to the money's units). The ouguiya and the dobra were redenominated in 2018 (10:1, 1000:1) and the BIS kept
# the old units; Venezuela's bolivar 100,000:1 (2018) and 1,000,000:1 (2021) and the BIS's series is in the unit of each period (before 2018: x1e-11
# to the unit of 2025); Zimbabwe's old dollar is the ZWN of 2006 and the BIS area ZW writes ZWL.
BIS_AREA_UNITS = {'MRU': ('MR', 0.1), 'STN': ('ST', 0.001), 'SLE': ('SL', 1.0), 'VES': ('VE', 1e-11), 'ZWN': ('ZW', 1.0)}

# EP1b's review of the BIS's own series (2026-12-13): where the BIS changes the unit of a series in mid-run, the rate itself not moving
# (or moving by what a reform did), the stretch before takes the later unit. (code, the stretch's last month, factor, why); a money's rows
# multiply, so Laos's 1975 months take both. Every move of more than x4 in a month left in the BIS's figures is listed in the report.
BIS_SCALE = [
    ('ZMW', '1971-12', 0.001, "the BIS writes Zambia before 1972 in the kwacha before its 2013 rebasing (1,000:1): 0.714286 to 0.000714 with no move"),
    ('LAK', '1976-05', 0.05, 'the liberation kip of June 1976 = 20 royal kip, not converted by the BIS'),
    ('LAK', '1979-11', 0.01, 'the national kip of December 1979 = 100 liberation kip, not converted by the BIS (10 a dollar from 4: a devaluation too)'),
    ('MKD', '1993-04', 0.01, 'the denar of May 1993 = 100 of the denars of 1992, not converted by the BIS before May'),
    ('IQD', '1971-07', 2002.385579 / 0.310857, "the BIS writes Iraq from 1971-08 as the official rate x 6441.5 (2002.39 for the official "
                                                 "0.310857 dinar a dollar of 1982-2003) and before it the official 0.357143 as it is"),
    ('LRD', '1974-06', 46.438728, 'the BIS writes Liberia from 1974-07 as its par with the dollar x 46.44 (to meet the market rate of 1995) and before it as 1'),
]
# A month the BIS averages across a change of unit (part old, part new): the geometric mean of its two neighbours, mark 1.
BIS_BLEND = [('MKD', '1993-05', 'May 1993 averages 1,290 old denars and 24 new: a blend of two units')]
# A BIS stretch that ends where the money ended, joined to the next figure (PWT's) by a factor: (code, its last month, why).
BIS_JOIN = [('KHR', '1974-08', "the riel was abolished in 1975 and the riel of 1980 has no conversion from it; PWT's years carry the gap, "
                                "and the old riel's months take PWT's scale where the BIS stops")]
# A gap inside a BIS run up to this many months long is bridged geometrically between its ends (how bridge, mark 1), not filled from annual
# figures that may be in another unit (Vietnam's 1984-11..1985-07, PWT's annual 1985 counting the dong after September's reform).
BIS_BRIDGE = 36

# Pars of the moneys outside the eight, facts of law: (code, from, to, units of the code a unit of the anchor money, anchor money, why). A par
# outranks PWT's and Clio's annual figures (which smear a regime's start and end across a year), never the BIS's months.
EXTRA_PARS = [
    ('INR', '1900-01', '1917-07', 15.0, 'GBP', 'the Indian Coinage and Paper Currency Act 1899: the sovereign legal tender at 15 rupees (1s 4d), '
                                               'held until the silver price lifted the rupee in August 1917'),
]

# The home nation of a money used by several nations where one issues it (the rest: the user with the largest gdp_2015usd in 2000).
ISSUER = {'AUD': 'AUS', 'CHF': 'CHE', 'USD': 'USA', 'EUR': 'DEU'}

# The breaks (study, this slice's brief): iso3 -> [(old units a new unit, from year, to year of Clio's switch, what)].
BREAKS = {
    'DEU': [(1e12, 1923, 1925, 'Rentenmark, Nov 1923: 1 = 10^12 paper marks')],
    'AUT': [(1e4, 1924, 1926, 'schilling, 1925: 1 = 10,000 kronen')],
    'HUN': [(12500, 1925, 1928, 'pengo, 1927: 1 = 12,500 kronen'), (4e29, 1945, 1947, 'forint, Aug 1946: 1 = 4e29 pengo')],
    'POL': [(1.8e6, 1923, 1925, 'zloty, 1924: 1 = 1.8 million marks'), (100, 1949, 1951, 'new zloty, Oct 1950: 1 = 100 old')],
    'GRC': [(5e10, 1943, 1946, 'drachma, Nov 1944: 1 = 5e10'), (1000, 1952, 1955, 'drachma, May 1953: 1 = 1,000')],
    'FRA': [(100, 1950, 1960, 'new franc, 1960: 1 = 100 old')],
    'FIN': [(100, 1950, 1963, 'markka, 1963: 1 = 100 old')],
    'PRT': [(1000, 1910, 1912, 'escudo, 1911: 1 = 1,000 reis (only if Clio before is in reis)')],
}
BREAK_TOLERANCE = 3.0       # Clio's fall at a break is within this factor of the break
GUARD_FALL = 20.0           # a fall of more than this from one Clio year to the next is a unit change with no break: the series is cut
CLIO_REACH = 12             # Clio's last year must be this near the money's first BIS or PWT year, else Clio is dropped for the money
CLIO_ANCHOR_REACH = 25      # a Clio year whose twelve months have a BIS, PWT or par figure and is this near it is the join year, in place of a gap-rule fill


def mlabel(t):
    return '%04d-%02d' % (FIRST_YEAR + t // 12, t % 12 + 1)


def myear(t):
    return FIRST_YEAR + t // 12


def mean(xs):
    xs = list(xs)
    return sum(xs) / len(xs)


# ===================================================================== the readers
def load_world(path):
    """(first code of each nation, its users, gdp_2015usd of 2000, the file's 2000 rates and marks by code)."""
    wf = worldread.WorldFile(path)
    head, rows = wf.nations()
    ci = {h: i for i, h in enumerate(head)}
    first = {}
    for r in rows:
        h = r[ci['money_history']]
        if h == '-':
            continue
        e = h.split(',')[0]
        if not e.endswith(':2000-01'):
            raise SystemExit('moneys_1900: %s\'s first money entry is %s, not at 2000-01' % (r[ci['iso3']], e))
        first[r[ci['iso3']]] = e[:e.index(':')]
    pa = wf.paths()
    sk = {s: i for i, (s, u) in enumerate(pa['series'])}
    nat = [r[ci['iso3']] for r in rows][:pa['n']]
    gdp = {}
    for i, iso in enumerate(nat):
        v = pa['value'][sk['gdp_2015usd']][i * pa['years']]
        gdp[iso] = v if v == v else -1.0
    mo = wf.moneys()
    f_rate = {c: mo['rate'][i][:12] for i, c in enumerate(mo['codes'])}
    f_mark = {c: mo['mark'][i][:12] for i, c in enumerate(mo['codes'])}
    return first, gdp, f_rate, f_mark


# ISO 3166 alpha-2 of a nation the WDI's country list lacks (Taiwan is not a WDI economy; the BIS has it as TW).
ISO2_EXTRA = {'TWN': 'TW'}


def load_iso2():
    with open(WDI_COUNTRIES, encoding='utf-8') as f:
        rows = json.load(f)[1]
    d = {r['id']: r['iso2Code'] for r in rows}
    d.update(ISO2_EXTRA)
    return d


def load_bis():
    """{area: (currency, {month: value})}, 1900-01 to 2000-12, FREQ M, COLLECTION A. Stops if a row is not in units."""
    out = {}
    with zipfile.ZipFile(BIS_ZIP) as z:
        f = io.TextIOWrapper(z.open(z.namelist()[0]), encoding='utf-8-sig', errors='replace', newline='')
        rd = csv.reader(f)
        head = next(rd)
        col = {h: i for i, h in enumerate(head)}
        cols = []
        for i, h in enumerate(head):
            if re.fullmatch(r'\d{4}-\d{2}', h) and 1900 <= int(h[:4]) <= 2000:
                cols.append((i, (int(h[:4]) - FIRST_YEAR) * 12 + int(h[5:7]) - 1))
        for x in rd:
            if x[col['FREQ']] != 'M' or x[col['COLLECTION']] != 'A':
                continue
            if x[col['UNIT_MULT']] != '0':
                raise SystemExit('moneys_1900: BIS %s has unit multiplier %s' % (x[col['REF_AREA']], x[col['UNIT_MULT']]))
            vals = {}
            for i, t in cols:
                if i < len(x) and x[i] not in ('', 'NaN'):
                    try:
                        v = float(x[i])
                    except ValueError:
                        continue
                    if math.isfinite(v) and v > 0:
                        vals[t] = v
            out[x[col['REF_AREA']]] = (x[col['CURRENCY']], vals)
    return out


def load_pwt(nations):
    """{iso3: {year: xr}} from PWT 11.0, positive figures."""
    it = xlsx.rows(PWT_XLSX, 'Data')
    head = next(it)
    ci, yi, xi = head.index('countrycode'), head.index('year'), head.index('xr')
    out = {}
    for r in it:
        if len(r) <= max(yi, xi) or r[ci] not in nations or r[xi] in ('', None):
            continue
        v = float(r[xi])
        if C.positive(v):
            out.setdefault(r[ci], {})[int(r[yi])] = v
    return out


def load_clio(nations):
    """{iso3: {year: units a US$ in the units of the time}} from the rows with a ccode, CLIO_FROM on, positive figures."""
    rs = xlsx.rows(CLIO_XLSX, 'Data')
    head, ycol, out = None, {}, {}
    for r in rs:
        if head is None:
            if r and r[0] == 'Webmapper code':
                head = r
                for i, h in enumerate(head):
                    try:
                        ycol[int(float(h))] = i
                    except (TypeError, ValueError):
                        pass
            continue
        if len(r) < 3 or r[2] in ('', None):
            continue
        try:
            iso3 = C.ISO_NUMERIC.get(int(float(r[2])))
        except ValueError:
            continue
        if iso3 not in nations:
            continue
        d = out.setdefault(iso3, {})
        for y, i in ycol.items():
            if y >= CLIO_FROM and i < len(r) and r[i] not in ('', None):
                try:
                    v = float(r[i])
                except ValueError:
                    continue
                if C.positive(v) and y not in d:
                    d[y] = v
    return out


def load_cpi():
    """{iso3: {year: (index, mark)}} from cpi-1900.tsv."""
    out = {}
    with open(CPI_TSV, encoding='utf-8') as f:
        rd = csv.reader((ln for ln in f if not ln.startswith('#')), delimiter='\t')
        head = next(rd)
        c = {h: i for i, h in enumerate(head)}
        for r in rd:
            out.setdefault(r[c['iso3']], {})[int(r[c['year']])] = (float(r[c['index']]), int(r[c['mark']]))
    return out


def month_of(s, end):
    """'yyyy-mm-dd', 'yyyy-mm' or 'yyyy' -> month number; a bare year is January, or December if it ends a row."""
    p = s.split('-')
    y = int(p[0])
    mo = int(p[1]) if len(p) > 1 else (12 if end else 1)
    return (y - FIRST_YEAR) * 12 + mo - 1


def load_pars():
    """{money: {month: units a US$}} from the eight's regimes: a row's units_per_usd for its months, a later row over an earlier at a shared month.
    EUR before 1923-11 is the gold or paper mark, x1e-12 to be today's (the Rentenmark is 10^12 paper marks)."""
    out = {}
    rentenmark = month_of('1923-11', False)
    with open(PARS_CSV, encoding='utf-8', newline='') as f:
        rd = csv.reader(ln for ln in f if not ln.startswith('#'))
        head = next(rd)
        c = {h: i for i, h in enumerate(head)}
        for r in rd:
            if not r[c['units_per_usd']].strip():
                continue
            t0, t1 = month_of(r[c['from']], False), month_of(r[c['to']], True)
            u = float(r[c['units_per_usd']])
            d = out.setdefault(r[c['money']], {})
            for t in range(max(t0, 0), min(t1, N_MONTHS - 1) + 1):
                d[t] = u * (1e-12 if r[c['money']] == 'EUR' and t < rentenmark else 1.0)
    return out


# ===================================================================== annual to monthly
def spread(pts):
    """{month: (value, year of the figure it follows)} from annual figures {year: value}: each at mid-year, geometric between two
    successive years of the series (across a year it lacks too), the first and last year held outside their mid-years. Months 0 on."""
    out = {}
    ys = sorted(pts)
    if not ys:
        return out
    y0, y1 = ys[0], ys[-1]
    xm = {y: (y - FIRST_YEAR) * 12 + 6.0 for y in ys}
    k = 0                                   # ys[k] is the last year whose mid-year is at or before the month
    for y in range(y0, y1 + 1):
        for mo in range(12):
            t = (y - FIRST_YEAR) * 12 + mo
            x = t + 0.5
            while k + 1 < len(ys) and xm[ys[k + 1]] <= x:
                k += 1
            if x <= xm[y0]:
                v = pts[y0]
            elif x >= xm[y1]:
                v = pts[y1]
            else:
                ya, yb = ys[k], ys[k + 1]
                f = (x - xm[ya]) / (xm[yb] - xm[ya])
                v = math.exp(math.log(pts[ya]) * (1 - f) + math.log(pts[yb]) * f)
            if 0 <= t < N_MONTHS:
                out[t] = (v, y)
    return out


# ===================================================================== Clio, chained
def detect_break(cl, factor, w0, w1):
    """Where Clio's figures switch units: (kind, a, b, blend years) or (None, note). Years <= a are in the old units, years >= b in the new.
    kinds: step (one year to the next falls by about the factor), two-step (across one year that is a blend), gap (no Clio year in the
    window: the switch is in the gap around it), gap-before (the window's first year follows a gap of 3 or more years and no step
    shows: Clio is already in the new units there, the switch is in that gap)."""
    ys = sorted(cl)
    lo, hi = factor / BREAK_TOLERANCE, factor * BREAK_TOLERANCE
    best = None
    for a, b in zip(ys, ys[1:]):
        if w0 <= b <= w1 and lo <= cl[a] / cl[b] <= hi:
            d = abs(math.log(cl[a] / cl[b] / factor))
            if best is None or d < best[0]:
                best = (d, a, b)
    if best:
        return 'step', best[1], best[2], []
    best = None
    for i in range(len(ys) - 2):
        a, m, b = ys[i], ys[i + 1], ys[i + 2]
        if a >= w0 and b <= w1 and lo <= cl[a] / cl[b] <= hi:
            d = abs(math.log(cl[a] / cl[b] / factor))
            if best is None or d < best[0]:
                best = (d, a, b, m)
    if best:
        return 'two-step', best[1], best[2], [best[3]]
    inwin = [y for y in ys if w0 <= y <= w1]
    if not inwin:
        before = [y for y in ys if y < w0]
        after = [y for y in ys if y > w1]
        if before and after:
            return 'gap', before[-1], after[0], []
        return None, 'no Clio year in the window and none %s it' % ('before' if not before else 'after')
    prev = [y for y in ys if y < inwin[0]]
    if prev and inwin[0] - prev[-1] >= 3:
        return 'gap-before', prev[-1], inwin[0], []
    return None, 'Clio has %s in the window and none of its steps is near the factor' % ', '.join(str(y) for y in inwin)


def clio_plan(iso3, cl, J, J0):
    """The Clio part of a money: ({year: figure in the units of year J}, notes) for the Clio years up to J0 (the last year up to F), the
    breaks applied, the guard's cuts and outliers taken out, or (None, notes) when too little is left to use."""
    notes = []
    adjust, blends = [], set()          # adjust: (factor, a, old side is the years up to a)
    for factor, w0, w1, what in BREAKS.get(iso3, ()):
        res = detect_break(cl, factor, w0, w1)
        if res[0] is None:
            notes.append('break %s x%g (%s): not applied, %s' % (iso3, factor, what, res[1]))
            continue
        kind, a, b, bl = res
        if J >= b:
            adjust.append((factor, a, True))
        elif J <= a and b <= J0:
            adjust.append((factor, b, False))
        else:
            notes.append('break %s x%g (%s): found by %s between %d and %d, not between the join year %d and the Clio years used (to %d): not needed' % (iso3, factor, what, kind, a, b, J, J0))
            continue
        blends.update(bl)
        notes.append('break %s x%g (%s): applied (%s) between %d and %d%s' % (iso3, factor, what, kind, a, b,
                     ', blend year %s dropped' % ' '.join(str(y) for y in bl) if bl else ''))
    adj = {}
    for y in cl:
        if y <= J0 and y not in blends:
            v = cl[y]
            for factor, edge, old_before in adjust:
                if old_before and y <= edge:
                    v /= factor
                elif not old_before and y >= edge:
                    v *= factor
            adj[y] = v
    ys = sorted(adj)
    i = 1
    while i < len(ys) - 1:          # a single year that jumps up more than the guard and straight back is an outlier
        if ys[i] != J and adj[ys[i]] / adj[ys[i - 1]] > GUARD_FALL and adj[ys[i + 1]] / adj[ys[i]] < 1 / GUARD_FALL:
            notes.append('Clio %s: year %d dropped (an outlier: up x%.3g from %d and back down x%.3g)'
                         % (iso3, ys[i], adj[ys[i]] / adj[ys[i - 1]], ys[i - 1], adj[ys[i]] / adj[ys[i + 1]]))
            del adj[ys[i]]
            del ys[i]
        else:
            i += 1
    k = ys.index(J)
    for i in range(k, 0, -1):               # a fall of more than the guard from one year to the next: cut, keep the part nearer J
        if adj[ys[i - 1]] / adj[ys[i]] > GUARD_FALL:
            notes.append('Clio %s: cut between %d and %d (a fall of x%.3g, a unit change with no break): the years %d-%d dropped, %d on kept'
                         % (iso3, ys[i - 1], ys[i], adj[ys[i - 1]] / adj[ys[i]], ys[0], ys[i - 1], ys[i]))
            for y in ys[:i]:
                del adj[y]
            ys = ys[i:]
            break
    k = ys.index(J)
    for i in range(k + 1, len(ys)):
        if adj[ys[i - 1]] / adj[ys[i]] > GUARD_FALL:
            notes.append('Clio %s: cut between %d and %d after the join year %d (a fall of x%.3g): the years %d-%d dropped'
                         % (iso3, ys[i - 1], ys[i], J, adj[ys[i - 1]] / adj[ys[i]], ys[i], ys[-1]))
            for y in ys[i:]:
                del adj[y]
            ys = ys[:i]
            break
    if len(ys) < 2:
        notes.append('Clio %s: fewer than two years left, not used' % iso3)
        return None, notes
    return adj, notes


# ===================================================================== the moneys
class Money:
    def __init__(self, code, home, last, users):
        self.code, self.home, self.last, self.users = code, home, last, users
        self.bis, self.bis_how = {}, ''
        self.pwt, self.clio = {}, {}
        self.pars = {}
        self.bis_blend = set()
        self.rate = self.mark = self.how = None
        self.notes = []
        self.F = None
        self.clio_used = None


class World:
    def __init__(self, world_path, log):
        self.log = log
        t = time.time()
        self.first, self.gdp, self.f_rate, self.f_mark = load_world(world_path)
        self.iso2 = load_iso2()
        self.cpi = load_cpi()
        nations = set(self.first)
        self.bis = load_bis()
        self.pwt = load_pwt(nations)
        self.clio = load_clio(nations)
        self.pars = load_pars()
        log('read the world file, BIS, PWT, Clio, the cpi and the pars in %.1f s' % (time.time() - t))
        self.units = {c: u for iso, (c, n, u) in X.LEGACY.items()}
        self.units.update(EURO_CONVERSION)
        self.users = {}
        for iso, c in self.first.items():
            self.users.setdefault(c, []).append(iso)
        self.M = {}
        codes = set(self.users) | {c for c, n, u in X.LEGACY.values()}
        for c in sorted(codes):
            legacy = [iso for iso, (lc, n, u) in X.LEGACY.items() if lc == c]
            if legacy:
                home, last, users = legacy[0], LEGACY_LAST, legacy
            else:
                users = self.users[c]
                home = ISSUER.get(c) if ISSUER.get(c) in users else max(users, key=lambda n: (self.gdp.get(n, -1.0), n))
                last = N_MONTHS - 1
            self.M[c] = Money(c, home, last, users)
        self.done, self.building = set(), []
        for c, m in self.M.items():
            self.fetch(m)

    # ----- the sources of one money
    def fetch(self, m):
        c = m.code
        if c == 'USD':
            m.bis = {t: 1.0 for t in range(N_MONTHS)}
            m.bis_how = 'USA'
            return
        nations = [m.home] + [n for n in m.users if n != m.home]
        factor, area = 1.0, None
        if c == 'EUR':
            area = 'DE'
        elif c in self.units:
            area, factor = self.iso2.get(m.home), self.units[c]
        elif c in BIS_AREA_UNITS:
            area, factor = BIS_AREA_UNITS[c]
        else:
            for n in nations:
                a = self.iso2.get(n)
                if a in self.bis and self.bis[a][0] == c:
                    area = a
                    break
            if area is None:
                for n in nations:
                    a = self.iso2.get(n)
                    if a in self.bis:
                        m.notes.append('BIS %s (%s) is in %s, not %s: not used' % (a, n, self.bis[a][0], c))
        if area in self.bis:
            m.bis = {t: v * factor for t, v in self.bis[area][1].items() if t <= m.last}
            m.bis_how = area
            for code, last, f, why in BIS_SCALE:
                if code == c:
                    end = month_of(last, False)
                    k = sum(1 for t in m.bis if t <= end)
                    for t in m.bis:
                        if t <= end:
                            m.bis[t] *= f
                    m.notes.append('BIS %s to %s x %.6g (%d months): %s' % (area, last, f, k, why))
            for code, month, why in BIS_BLEND:
                t = month_of(month, False)
                if code == c and t - 1 in m.bis and t + 1 in m.bis:
                    m.bis_blend.add(t)
                    m.bis[t] = math.sqrt(m.bis[t - 1] * m.bis[t + 1])
                    m.notes.append('BIS %s %s the geometric mean of its neighbours, %.6g: %s' % (area, month, m.bis[t], why))
        p = self.pwt.get(m.home, {})
        k = self.units[c] if c in self.units and c != 'BGN' else 1.0       # PWT writes the euro members' xr in euros, Bulgaria's in leva
        m.pwt = {y: v * k for y, v in p.items()}
        if m.pwt and c != 'USD' and all(abs(v - 1.0) < 1e-3 for v in m.pwt.values()):
            m.notes.append("PWT writes %s's xr as 1 in every year (its accounts are in US dollars): not used" % m.home)
            m.pwt = {}
        m.clio = dict(self.clio.get(m.home, {}))
        m.pars = {t: v for t, v in self.pars.get(c, {}).items() if t <= m.last}

    # ----- the nation's money in a month
    def money_of(self, iso, t):
        if t < EURO_T:
            if iso in X.LEGACY:
                return X.LEGACY[iso][0]
            if iso in X.LEGACY_USERS:
                return X.LEGACY[X.LEGACY_USERS[iso]][0]
        return self.first.get(iso)

    def rate_of(self, code, t):
        m = self.M[code]
        if m.rate is None:
            self.build(code)
        return m.rate[t]

    # ----- the gap rule
    def step(self, m, t):
        """(f, how): the money's rate in month t-1 is its rate in t times f."""
        y = myear(t)
        anc = A.anchor_in(m.home, y)
        if anc is None:
            return 1.0, 'peg:USA'
        c0, c1 = self.money_of(anc, t - 1), self.money_of(anc, t)
        if c0 == m.code or c1 == m.code:
            f = 1.0
        else:
            f = self.rate_of(c0, t - 1) / self.rate_of(c1, t)
        how = 'peg:' + anc
        if anc == 'USA' and t % 12 == 0 and y > FIRST_YEAR:
            own, us = self.cpi.get(m.home, {}), self.cpi['USA']
            if y in own and y - 1 in own and own[y][1] == 3 and own[y - 1][1] == 3:
                f *= (own[y - 1][0] / own[y][0]) / (us[y - 1][0] / us[y][0])
                how = 'ppp:USA'
        return f, how

    def gap_fill(self, m, rate, mark, how, lo, hi):
        for t in range(hi - 1, lo - 1, -1):
            if rate[t] is None and rate[t + 1] is not None:
                f, h = self.step(m, t + 1)
                rate[t], mark[t], how[t] = rate[t + 1] * f, 1, h
        for t in range(max(lo, 1), hi + 1):
            if rate[t] is None and rate[t - 1] is not None:
                f, h = self.step(m, t)
                rate[t], mark[t], how[t] = rate[t - 1] / f, 1, h

    # ----- one money, all months
    def build(self, code):
        m = self.M[code]
        if code in self.done:
            return
        if code in self.building:
            raise SystemExit('moneys_1900: the anchors make a cycle through %s' % ' '.join(self.building + [code]))
        self.building.append(code)
        n = m.last + 1
        rate, mark, how = [None] * n, [0] * n, [''] * n
        for t, v in m.bis.items():
            if t < n:
                rate[t], mark[t], how[t] = v, (1 if t in m.bis_blend else 3), 'bis'
        bis_months = sorted(t for t in m.bis if t < n)
        for a, b in zip(bis_months, bis_months[1:]):
            if 1 < b - a <= BIS_BRIDGE + 1:
                for t in range(a + 1, b):
                    rate[t], mark[t], how[t] = rate[a] * (rate[b] / rate[a]) ** ((t - a) / (b - a)), 1, 'bridge'
                m.notes.append('BIS gap %s..%s bridged geometrically (%d months)' % (mlabel(a + 1), mlabel(b - 1), b - a - 1))
        pwt_sp = spread(m.pwt) if m.pwt else {}
        for t, (v, y) in pwt_sp.items():
            if t < n and rate[t] is None:
                rate[t], mark[t], how[t] = v, 1, 'pwt'
        for c2, last, why in BIS_JOIN:
            e = month_of(last, False)
            if c2 == code and e + 1 < n and how[e] == 'bis' and how[e + 1] == 'pwt':
                f = rate[e + 1] / rate[e]
                for t in range(e + 1):
                    if how[t] == 'bis':
                        rate[t] *= f
                m.notes.append('BIS to %s joined to PWT at %s by x %.6g: %s' % (last, mlabel(e + 1), f, why))
        # a money no BIS or PWT figure and no par has: the world file's own 2000 stands for it (its first year of figures is 2000)
        if all(r is None for r in rate) and not m.pars:
            fr = self.f_rate.get(code)
            if fr:
                for k in range(12):
                    t = 1200 + k
                    if t < n and fr[k] == fr[k] and fr[k] > 0:
                        rate[t], mark[t], how[t] = fr[k], 1, 'file'
                m.notes.append("no BIS month, PWT year or par has a figure for %s: the world file's own 2000 figures stand for it (how file)" % code)
        have = [myear(t) for t in range(n) if rate[t] is not None]
        m.F = min(have) if have else None
        # Clio
        if m.clio and m.F is not None:
            F = m.F
            le = sorted(y for y in m.clio if y <= F)
            if not le:
                m.notes.append('no Clio year up to %d' % F)
            elif le[-1] < F - CLIO_REACH:
                m.notes.append('Clio dropped: its last year up to %d is %d, before %d (F-%d)' % (F, le[-1], F - CLIO_REACH, CLIO_REACH))
            else:
                J0 = le[-1]
                r2 = list(rate)
                for t, v in m.pars.items():
                    if r2[t] is None:
                        r2[t] = v
                full = [y for y in le if y >= F - CLIO_ANCHOR_REACH and all(r2[(y - FIRST_YEAR) * 12 + k] is not None for k in range(12))]
                if J0 == F:
                    J, kind = F, 'direct'
                elif full:
                    J, kind = full[-1], 'anchored'
                else:
                    J, kind = J0, 'gap'
                adj, notes = clio_plan(m.home, m.clio, J, J0)
                m.notes += notes
                if adj:
                    lo = (J - FIRST_YEAR) * 12
                    if kind == 'direct':
                        if J in m.pwt:
                            chained = m.pwt[J]
                        else:
                            chained = mean(rate[t] for t in range(n) if myear(t) == J and rate[t] is not None)
                        cutoff = min(t for t in range(n) if rate[t] is not None)
                    elif kind == 'anchored':
                        chained = mean(r2[t] for t in range(lo, lo + 12))
                        cutoff = (J0 + 1 - FIRST_YEAR) * 12
                    else:
                        k2, h2 = list(mark), list(how)
                        self.gap_fill(m, r2, k2, h2, lo, n - 1)
                        chained = mean(r2[t] for t in range(lo, lo + 12))
                        cutoff = lo
                    pts = {y: chained * v / adj[J] for y, v in adj.items()}
                    for y, v in m.pwt.items():
                        pts[y] = v
                    used = 0
                    for t, (v, y) in spread(pts).items():
                        if t < n and t < cutoff and rate[t] is None:
                            rate[t], mark[t], how[t] = v, 1, ('pwt' if y in m.pwt else 'clio')
                            used += 1
                    m.clio_used = (J, min(adj), max(adj), used, kind)
        # pars: over PWT's and Clio's annual figures too (they smear a regime's start and end across a year), never over the BIS's months
        over = 0
        for t, v in m.pars.items():
            if rate[t] is None or how[t] in ('pwt', 'clio'):
                over += rate[t] is not None
                rate[t], mark[t], how[t] = v, 1, 'par'
        for c2, t0, t1, per, anc, why in EXTRA_PARS:
            if c2 != code:
                continue
            k = 0
            for t in range(month_of(t0, False), min(month_of(t1, True), n - 1) + 1):
                if rate[t] is None or how[t] in ('pwt', 'clio'):
                    over += rate[t] is not None
                    rate[t], mark[t], how[t] = per * self.rate_of(anc, t), 1, 'par'
                    k += 1
            m.notes.append('par %s-%s %g a %s (%d months): %s' % (t0, t1, per, anc, k, why))
        if over:
            m.notes.append('pars over %d months of annual figures' % over)
        if all(r is None for r in rate):
            raise SystemExit('moneys_1900: %s has no figure at all, not even in the world file' % code)
        self.gap_fill(m, rate, mark, how, 0, n - 1)
        for t in range(n):
            if not (rate[t] is not None and math.isfinite(rate[t]) and rate[t] > 0):
                raise SystemExit('moneys_1900: %s %s is %s' % (code, mlabel(t), rate[t]))
        m.rate, m.mark, m.how = rate, mark, how
        self.building.pop()
        self.done.add(code)

    def build_all(self):
        for c in sorted(self.M):
            self.build(c)


# ===================================================================== the files
HEADER = [
    '# moneys-1900.tsv: every money\'s monthly rate, 1900-01 to 2000-12 (the euro founders\' own moneys to 1998-12), in today\'s units. Batch EP1b, slice moneys, made by tools/history1900/moneys_1900.py on 2026-12-13.',
    '# rate: units of the money a US dollar in TODAY\'s units, chained through every reform as the BIS and PWT write them (Argentina\'s 1940 peso is 4E-13 of today\'s); a founder\'s own money (ATS BEF FIM FRF IEP ITL LUF NLG PTE ESP) in its own units, not the euro\'s.',
    '# mark: 3 a monthly figure a source published (bis); 1 an estimate (an annual figure spread over months, a par, a gap, one that follows an anchor). how: bis, pwt, clio, par, peg:ANC, ppp:ANC, file (last resort).',
    '# Sources, in order for each month:',
    '#   bis  = Bank for International Settlements, US dollar exchange rates (WS_XRU), monthly averages. Licence: BIS terms (https://www.bis.org/terms_conditions.htm), free reuse with attribution. The euro area\'s old members and DE are in euros: x the units a euro (Council Regulation (EC) 2866/98); DE\'s is the EUR line.',
    '#   pwt  = Penn World Table 11.0 (Feenstra, Inklaar and Timmer), xr, 1950 on, each year at mid-year and geometric between. Licence: CC BY 4.0. https://www.rug.nl/ggdc/productivity/pwt/',
    '#   clio = Clio Infra, Exchange Rates to US Dollar, doi:10.34894/NBIFGP on dataverse.nl, fetched 2026-12-13. Licence: CC0 1.0. Contemporary units, used only before the money\'s first BIS or PWT year and chained to it, with the unit breaks of the study.',
    '#   par  = the eight\'s pars, docs/studies/1900-start/moneys-eight-regimes.csv (units_per_usd only, facts of law).',
    '#   gap rule = month by month BACKWARD from the nearest later figure (forward after the last): peg:ANC the money holds its par to its home nation\'s anchor\'s money, ppp:ANC (anchor USA, own prices in both years) across a year boundary by relative purchasing-power parity.',
    '#   file = a money no source has a figure for: the world file\'s own 2000 figures (mark 1).',
    '# A money several nations use takes its data from its home nation (moneys-report.txt).',
]


def write_tsv(path, W):
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        for ln in HEADER:
            f.write(ln + '\n')
        f.write('code\tmonth\trate\tmark\thow\n')
        for c in sorted(W.M):
            m = W.M[c]
            for t in range(m.last + 1):
                f.write('%s\t%s\t%.10g\t%d\t%s\n' % (c, mlabel(t), m.rate[t], m.mark[t], m.how[t]))


def reread(path):
    """{code: {month number: rate}}: the file as extend.py reads it."""
    out = {}
    with open(path, encoding='utf-8') as f:
        rd = csv.reader((ln for ln in f if not ln.startswith('#')), delimiter='\t')
        next(rd)
        for r in rd:
            out.setdefault(r[0], {})[(int(r[1][:4]) - FIRST_YEAR) * 12 + int(r[1][5:7]) - 1] = (float(r[2]), int(r[3]), r[4])
    return out


def main():
    t0 = time.time()
    ap = argparse.ArgumentParser()
    ap.add_argument('--world', default=WORLD)
    a = ap.parse_args()
    rep = []

    def say(s=''):
        rep.append(s)
        print(s)

    W = World(a.world, say)
    W.build_all()
    os.makedirs(OUT_DIR, exist_ok=True)
    path = os.path.join(OUT_DIR, 'moneys-1900.tsv')
    write_tsv(path, W)
    got = reread(path)
    M = W.M
    say('')
    say('== files: %s (%d codes, %d rows)' % (path, len(M), sum(m.last + 1 for m in M.values())))

    say('')
    say('== method notes (where the brief is read, and where this goes a step beyond it)')
    say('  - the join year of Clio: the latest Clio year up to F (the first BIS or PWT year); if the money has no figure for it, the latest year up to F whose twelve')
    say('    months have a BIS, PWT or par figure and which is within %d years of F (kind anchored: EUR joined at 1938 on its par, JPY at 1931), else the' % CLIO_ANCHOR_REACH)
    say('    brief: the gap rule fills from F back to the last Clio year and Clio joins there (kind gap). A direct join (kind direct) is at F itself.')
    say('  - an annual figure stands at mid-year and the months between two successive years of its series are geometric, also across a year the series lacks;')
    say('    the first and last year hold outside their mid-years. Clio fills only months before the join (before the first BIS/PWT month, or before the year of a gap join).')
    say('  - a break is found where the Clio figures fall by about its factor from one year to the next (x3 either way); beyond the brief: a fall across one blend year')
    say('    (two-step: Austria 1924-1926, the blend year dropped), no Clio year at all in the window (gap: the break lies in the gap) or a window whose first year follows a gap of')
    say('    3 or more years with no step (gap-before: Clio is already in the new units there). Only a break between the join year and a Clio year used is applied.')
    say('  - PWT is not used for a nation whose xr is 1 in every year (accounts in US dollars: BHS ECU LBR SLV ZWE); Taiwan BIS area is TW (not in the WDI list).')
    say('  - the world file 2000 figures (how file) stand for a money no BIS month, PWT year or par has a figure for: %s (%d months).'
        % (' '.join(sorted(c for c, m in M.items() if 'file' in m.how)), sum(1 for m in M.values() for h in m.how if h == 'file')))
    say('  - the gap rule is the brief: a gap inside a series is filled backward from the later figure, so it jumps where it meets the earlier one (the largest are listed under the moves).')
    say('')
    say('== completeness: one row per code per month, rate finite and > 0')
    bad = 0
    for c, m in sorted(M.items()):
        want = m.last + 1
        g = got.get(c, {})
        if len(g) != want or sorted(g) != list(range(want)) or not all(math.isfinite(v[0]) and v[0] > 0 for v in g.values()):
            say('  FAIL %s: %d rows, wanted %d' % (c, len(g), want))
            bad += 1
    say('  %d codes with a row for every month 1900-01 to %s (%d to 2000-12, %d founders to 1998-12): %d faults'
        % (len(M), '2000-12', sum(1 for m in M.values() if m.last == N_MONTHS - 1), sum(1 for m in M.values() if m.last == LEGACY_LAST), bad))

    say('')
    say('== homes: the nation whose data a money takes (several users: the issuer, else the largest gdp_2015usd in 2000)')
    for c, m in sorted(M.items()):
        if len(m.users) > 1 and c not in {v[0] for v in X.LEGACY.values()}:
            why = 'issuer' if ISSUER.get(c) == m.home else 'largest gdp_2015usd in 2000 of %s' % ' '.join('%s %.3g' % (n, W.gdp.get(n, -1)) for n in sorted(m.users, key=lambda n: -W.gdp.get(n, -1)))
            say('  %s: home %s (%s); users %s' % (c, m.home, why, ' '.join(sorted(m.users))))
    say('  a money of one nation has that nation as home; the founders\' own moneys: %s' % ' '.join('%s=%s' % (v[0], k) for k, v in sorted(X.LEGACY.items())))

    say('')
    say('== units: the jump where the BIS begins (the month before its first month against it) and PWT against BIS in the latest year with 12 BIS months')
    flagged = 0
    for c, m in sorted(M.items()):
        if c == 'USD' or not m.bis:
            continue
        t1 = min(m.bis)
        if t1 > 0 and m.how[t1 - 1] != 'bis':
            j = m.rate[t1] / m.rate[t1 - 1]
            if abs(math.log(j)) > math.log(1.3):
                say('  %s: BIS begins %s (%.6g); the month before (%s, %.6g) is x%.3g of it' % (c, mlabel(t1), m.rate[t1], m.how[t1 - 1], m.rate[t1 - 1], 1 / j))
                flagged += 1
    say('  %d codes with a jump of more than 30%% where the BIS begins' % flagged)
    flagged = 0
    for c, m in sorted(M.items()):
        if c == 'USD' or not m.pwt or not m.bis:
            continue
        ys = [y for y in range(2000, 1949, -1) if y in m.pwt and all(((y - FIRST_YEAR) * 12 + k) in m.bis for k in range(12))]
        if not ys:
            continue
        y = ys[0]
        r = m.pwt[y] / mean(m.bis[(y - FIRST_YEAR) * 12 + k] for k in range(12))
        if abs(math.log10(r)) > 0.1:
            say('  %s: %d PWT %.6g, BIS %.6g, ratio %.4g' % (c, y, m.pwt[y], mean(m.bis[(y - FIRST_YEAR) * 12 + k] for k in range(12)), r))
            flagged += 1
    say('  %d codes with PWT and BIS more than 26%% apart in that year' % flagged)

    say('')
    say('== the 2000 agreement with the world file (ratio mine / the file, each month of 2000 where the file has a figure)')
    off, n_cmp = [], 0
    first_codes = set(W.first.values())
    for c in sorted(W.f_rate):
        if c not in M or M[c].last < 1211 or c not in first_codes:
            continue
        fr = W.f_rate[c]
        ratios = [(k, got[c][1200 + k][0] / fr[k], W.f_mark[c][k]) for k in range(12) if fr[k] == fr[k] and fr[k] > 0]
        if not ratios:
            continue
        n_cmp += 1
        worst = max(ratios, key=lambda x: abs(math.log(x[1])))
        if abs(worst[1] - 1) > 0.01:
            off.append((c, worst, [got[c][1200 + k][1:] for k in range(12)][worst[0]], ratios))
    say('  %d codes compared; %d off by more than 1%% in some month:' % (n_cmp, len(off)))
    for c, (k, r, fm), mine, ratios in off:
        n_off = sum(1 for x in ratios if abs(x[1] - 1) > 0.01)
        say('    %s: worst %s ratio %.5g (file mark %d; mine mark %d how %s), %d of %d months off, home %s' % (c, mlabel(1200 + k), r, fm, mine[0], mine[1], n_off, len(ratios), M[c].home))
    say('  of those, %d have mark 3 on both sides in the worst month (a units fault if any)' % sum(1 for c, w, mine, rs in off if w[2] == 3 and mine[0] == 3))
    f98 = got['FRF'][LEGACY_LAST][0] / 6.55957
    e99 = got['EUR'][EURO_T][0]
    say('  FRF 1998-12 / 6.55957 = %.5g against EUR 1999-01 = %.5g: ratio %.4f (%s within 3%%)' % (f98, e99, f98 / e99, 'is' if abs(f98 / e99 - 1) < 0.03 else 'IS NOT'))

    def at(c, label):
        t = (int(label[:4]) - FIRST_YEAR) * 12 + int(label[5:7]) - 1
        return got[c][t]

    def yr(c, y):
        return mean(got[c][(y - FIRST_YEAR) * 12 + k][0] for k in range(12))

    say('')
    say('== spot checks (the figure I got; the brief\'s expectation)')
    for lab, c, label, want in [
            ('GBP 1900-01', 'GBP', '1900-01', '0.2055'), ('GBP 1949-12', 'GBP', '1949-12', '0.357'), ('GBP 1967-12', 'GBP', '1967-12', '0.4167'),
            ('JPY 1900-01', 'JPY', '1900-01', '2.006'), ('JPY 1950-06', 'JPY', '1950-06', '360'), ('CHF 1900-01', 'CHF', '1900-01', '5.18'),
            ('CAD 1900-01', 'CAD', '1900-01', '1.0'), ('AUD 1900-01', 'AUD', '1900-01', '0.411'), ('EUR 1900-01', 'EUR', '1900-01', '~2.15e-12'),
            ('EUR 1922-10', 'EUR', '1922-10', ''), ('EUR 1923-10', 'EUR', '1923-10', 'a rise of 1e8 or more on 1922-10'),
            ('EUR 1925-06', 'EUR', '1925-06', '~2.146'), ('EUR 1950-06', 'EUR', '1950-06', '~2.147'), ('EUR 1999-01', 'EUR', '1999-01', '~0.85'),
            ('FRF 1900-01', 'FRF', '1900-01', '~0.0518'), ('FRF 1950-06', 'FRF', '1950-06', '~3.5'), ('ITL 1900-01', 'ITL', '1900-01', '~5.2'),
            ('NLG 1900-01', 'NLG', '1900-01', '~2.49'), ('INR 1900-01', 'INR', '1900-01', '~3.08'), ('CNY 1900-01', 'CNY', '1900-01', 'tiny'),
            ('ARS 1900-01', 'ARS', '1900-01', 'tiny'), ('BRL 1900-01', 'BRL', '1900-01', 'tiny')]:
        g = at(c, label)
        say('  %-12s %.6g  mark %d how %s   (%s)' % (lab, g[0], g[1], g[2], want))
    say('  EUR 1923-10 / EUR 1922-10 = %.4g' % (at('EUR', '1923-10')[0] / at('EUR', '1922-10')[0]))

    say('')
    say('== coverage')
    hmap = {}
    for c, m in M.items():
        for t in range(m.last + 1):
            hmap[m.how[t].split(':')[0]] = hmap.get(m.how[t].split(':')[0], 0) + 1
    for y in (1960, 1980):
        say('  codes with a BIS month in %d: %d of %d' % (y, sum(1 for m in M.values() if any(((y - FIRST_YEAR) * 12 + k) in m.bis for k in range(12))), len(M)))
    say('  codes with a PWT year in 1950: %d of %d' % (sum(1 for m in M.values() if 1950 in m.pwt), len(M)))
    for y in (1900, 1913, 1929, 1938):
        say('  codes whose home has a Clio year in %d: %d of %d' % (y, sum(1 for m in M.values() if y in m.clio), len(M)))
    say('  codes whose Clio years were chained and used: %d (%s)' % (sum(1 for m in M.values() if m.clio_used), ' '.join(sorted(c for c, m in M.items() if m.clio_used))))
    tot = sum(hmap.values())
    say('  months in all by how: %s (total %d)' % (', '.join('%s %d' % (k, v) for k, v in sorted(hmap.items(), key=lambda kv: -kv[1])), tot))
    say('  months by mark: 3 %d, 1 %d' % (sum(1 for m in M.values() for k in m.mark if k == 3), sum(1 for m in M.values() for k in m.mark if k == 1)))

    say('')
    say('== Clio: the joins, breaks, cuts and dropped years')
    for c, m in sorted(M.items()):
        if m.clio_used:
            J, y0, y1, used, kind = m.clio_used
            say('  %s (%s): first BIS or PWT year F %d; Clio years %d-%d, joined at %d (%s)%s; %d months from Clio' % (c, m.home, m.F, y0, y1, J, kind,
                ' the gap rule filled %d on first' % J if kind == 'gap' else (' on a year of BIS, PWT or par figures' if kind == 'anchored' else ''), used))
            for ln in m.notes:
                say('    ' + ln)
    say('')
    say('== the unit breaks: where the Clio figures switch units (detected in the figures, not taken from the legal date), and what the money did with it')
    for iso3, lst in BREAKS.items():
        cls = [c for c, m in sorted(M.items()) if m.home == iso3]
        cl = W.clio.get(iso3, {})
        use = ', '.join('%s: Clio joined at %d (%s)' % (c, M[c].clio_used[0], M[c].clio_used[4]) if M[c].clio_used else '%s: Clio not used' % c for c in cls)
        say('  %s (Clio years %s; %s)' % (iso3, '%d-%d, %d of them' % (min(cl), max(cl), len(cl)) if cl else 'none', use))
        for factor, w0, w1, what in lst:
            res = detect_break(cl, factor, w0, w1) if cl else (None, 'no Clio years at all')
            if res[0] is None:
                say('    x%g (%s), window %d-%d: not found, %s' % (factor, what, w0, w1, res[1]))
            else:
                say('    x%g (%s), window %d-%d: found by %s, the old units to %d, the new from %d%s' % (factor, what, w0, w1, res[0], res[1], res[2], ', year %s a blend, dropped' % ' '.join(str(y) for y in res[3]) if res[3] else ''))
    say('')
    say('== notes of the moneys Clio did not join')
    for c, m in sorted(M.items()):
        if not m.clio_used:
            for ln in m.notes:
                say('  %s: %s' % (c, ln))
    say('')
    say('== the first year of figures F (BIS or PWT) and the money\'s months not from a source (par, gap), per code with more than 12 such months')
    for c, m in sorted(M.items()):
        k = sum(1 for h in m.how if h.startswith(('par', 'peg', 'ppp', 'file')))
        if k > 12:
            first_src = next((t for t in range(m.last + 1) if m.how[t] in ('bis', 'pwt', 'clio')), None)
            say('  %s (%s): %d months par/peg/ppp/file, first source month %s' % (c, m.home, k, mlabel(first_src) if first_src is not None else '-'))
    say('')
    say('== the largest one-month moves of a money (x, 1900-2000; a unit change or a hyperinflation shows here; the 30 largest of the %d codes)' % len(M))
    moves = []
    for c, m in M.items():
        best = max(range(1, m.last + 1), key=lambda t: abs(math.log(m.rate[t] / m.rate[t - 1])))
        moves.append((abs(math.log(m.rate[best] / m.rate[best - 1])), c, best))
    for _, c, t in sorted(moves, reverse=True)[:30]:
        m = M[c]
        say('  %s %s: x%.4g (%s to %s)' % (c, mlabel(t), m.rate[t] / m.rate[t - 1], m.how[t - 1], m.how[t]))
    say('')
    say('== the BIS own breaks: a move of more than x4 between two BIS months of a money (not mine: unit changes, devaluations and crises the BIS publishes)')
    n_b = 0
    for c, m in sorted(M.items()):
        for t in range(1, m.last + 1):
            if m.how[t] == 'bis' and m.how[t - 1] == 'bis' and not 0.25 <= m.rate[t] / m.rate[t - 1] <= 4:
                say('  %s %s: x%.4g' % (c, mlabel(t), m.rate[t] / m.rate[t - 1]))
                n_b += 1
    say('  %d such moves' % n_b)
    say('')
    say('== run time %.1f s' % (time.time() - t0))
    with open(os.path.join(OUT_DIR, 'moneys-report.txt'), 'w', encoding='utf-8', newline='\n') as f:
        f.write('\n'.join(rep) + '\n')


if __name__ == '__main__':
    main()
