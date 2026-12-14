"""Writes the century into a world file (EP1b-A, 2026-12-13): a world-1.bin whose figures begin in 2000 becomes one
that begins in 1900, every other layer kept byte for byte.

    python -I extend.py --world IN.bin --out OUT.bin [--cpi cpi-1900.tsv] [--moneys moneys-1900.tsv]
                        [--people people-1900.tsv] [--output output-1900.tsv] [--name NAME]

WHY. The game starts in January 1900 and the file began in 2000; until EP1b the reader (WorldData's stand-in
century) held every figure flat before 2000 and moved each nation's prices with the US's. EP1b replays each
nation's own prices and money from 1900 on the Historical path. The world's makers (tools/world, rebaked by WD1)
stay as they are; this runs on their output, so the century is one step after the bake and the bake owes it
nothing. The years 2000 on are not touched: every figure the file had reads the same at the same calendar year.

What it writes, 1900-01 to 1999-12 (marks: 3 a source's figure, 1 an estimate, 0 none):
  - moneys: each money's monthly rate (units of today's money a US$, chained through its reforms) from
    --moneys, joined at the money's first month in the file (the factor that makes the two agree there is
    printed, and one far from 1 is a units fault); the euro founders' own moneys added as new moneys (LEGACY),
    in their own units, to December 1998. A money --moneys lacks holds its first figure (the stand-in's rule).
  - paths: cpi from --cpi's index, joined at the nation's first cpi year in the file; rate the year's average
    of the monthly rates of the money the nation used that year; gdp_usd its first figure moved with the
    nation's own prices and money, and with its real output when --output is given (its first figure times the
    real index's growth times its own price level, over its money); people from --people's index, joined at the
    nation's first people year in the file; gdp_2015usd and gdp_ppp from --output's one index, each joined at its
    own first year (the factor that makes the maker agree with the file there is printed: people's is 1 where the
    file's people are the maker's WPP). A series whose option is absent, and a nation its option lacks, hold the
    first figure (the stand-in's rule: without --people and --output the file is the one EP1b-A wrote). A nation
    --cpi lacks moves with the US's prices (PriceLevel's US series, read from its source), the stand-in's rule.
    The first year becomes 1900.
  - the real rate (mend_real_rate, with --cpi and --moneys): a cpi year filled from another nation's prices moves
    with the nation's money instead, and no year's real rate stands more than REAL_BAND from 2000's.
  - nations: each money history's first entry, CODE:2000-01, begins in 1900-01; a euro founder's becomes its
    own money from 1900-01 and EUR from 1999-01.
"""
import argparse
import csv
import math
import os
import re
import struct
import sys
import zlib

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.normpath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, os.path.join(REPO, 'tools', 'world'))
import common      # noqa: E402  (tools/world, read only)
import worldread   # noqa: E402

FIRST_YEAR = 1900
FILE_FIRST_YEAR = 2000
LEAD_YEARS = FILE_FIRST_YEAR - FIRST_YEAR
LEAD_MONTHS = 12 * LEAD_YEARS
MARK_NONE, MARK_ESTIMATE, MARK_PUBLISHED = 0, 1, 3
NAN = float('nan')

# The euro founders' own moneys before 1999 (the study's call 6 (a)): iso3 -> (code, name, units a euro at the
# conversion of 31 December 1998, Council Regulation (EC) No 2866/98). Germany stays on EUR, which before 1999 is
# the mark line divided by 1.95583 (the study's 3.5). Greece's drachma is in the file already (to 2000-12).
LEGACY = {
    'AUT': ('ATS', 'Austrian schilling', 13.7603),
    'BEL': ('BEF', 'Belgian franc', 40.3399),
    'FIN': ('FIM', 'Finnish markka', 5.94573),
    'FRA': ('FRF', 'French franc', 6.55957),
    'IRL': ('IEP', 'Irish pound', 0.787564),
    'ITA': ('ITL', 'Italian lira', 1936.27),
    'LUX': ('LUF', 'Luxembourg franc', 40.3399),
    'NLD': ('NLG', 'Dutch guilder', 2.20371),
    'PRT': ('PTE', 'Portuguese escudo', 200.482),
    'ESP': ('ESP', 'Spanish peseta', 166.386),
}
# The small states that used a founder's money until the euro: they use it before 1999 too.
LEGACY_USERS = {'MCO': 'FRA', 'SMR': 'ITA', 'VAT': 'ITA', 'AND': 'FRA'}
EURO_FROM = (1999, 1)
HELD = ('people', 'gdp_2015usd', 'gdp_ppp')
UNIT_CHECKED = ('people', 'gdp_2015usd')     # the series the maker's index is in the unit of (gdp_ppp is in international dollars: only its shape joins)
JOINED = (('people', 'people'), ('gdp_2015usd', 'output'), ('gdp_ppp', 'output'))     # series, the option that joins it
NOMINAL = ('gdp_usd',)
UNITS_TOLERANCE = 0.05     # |log10(join factor)| above this: the maker's units differ from the file's (12%)
# The real rate's band (EP1b-A, 2026-12-13): how far a nation's real rate (its prices over its money a US$ and the US's
# prices) may stand from its 2000 level before its prices are taken from its money (mend_real_rate). In the Penn World Table
# 11.0, every one of the 158 nations with twenty years of pl_con between 1950 and 2000 stayed within tenfold of its 2000
# level against the US's, official rates and all (97% within fivefold; the widest Iran's, 7.9): the envelope real history
# has, not one the century may leave.
REAL_BAND = 10.0


def nan(v):
    return v != v


def month_index(label):
    """'yyyy-mm' -> months from 1900-01."""
    return (int(label[:4]) - FIRST_YEAR) * 12 + int(label[5:7]) - 1


def us_cpi_series():
    """PriceLevel.US_CPI, 1900 on, read from the Java source: the game's US price level and the file's US path are one series."""
    src = open(os.path.join(REPO, 'src', 'main', 'java', 'ham', 'citybuildersim', 'PriceLevel.java'), encoding='utf-8').read()
    body = src[src.index('US_CPI = {') + len('US_CPI = {'):]
    body = body[:body.index('};')]
    body = re.sub(r'//[^\n]*', '', body)
    return [float(x) for x in body.replace('\n', ' ').split(',') if x.strip()]


US = us_cpi_series()


def us_level(year):
    """WorldData.usLevel: the US series, the year held inside its own years."""
    return US[max(0, min(len(US) - 1, year - FIRST_YEAR))]


def rate_chain(iso, money_in, units_per):
    """For each lead year and the file's first year (index LEAD_YEARS), the divisor that puts the year's rate (in the
    money the nation used in its December) in the units of the money it used in December of the file's first year:
    across each change of money the old money's units per new at the old one's last month (a founder's 1998
    conversion, Ecuador's 25,000 sucres a dollar); 1 for a nation that never changed money, NaN past a change no rate
    prices. mend_real_rate and the gdp_usd lead both read it, so a series in money is never in two moneys' units
    (EP1b-A's review, finding 3: gdp_usd chained the euro's founders alone, and Ecuador's stood 25,000 times low)."""
    money = [money_in(iso, y * 12 + 11) for y in range(LEAD_YEARS + 1)]
    f, out = 1.0, [1.0] * (LEAD_YEARS + 1)
    for y in range(LEAD_YEARS - 1, -1, -1):
        if money[y] != money[y + 1]:
            last = (y + 1) * 12 + 11
            while last > y * 12 and money_in(iso, last) != money[y]:
                last -= 1
            f *= units_per(money[y], money[y + 1], last)
        out[y] = f
    return out


def mend_real_rate(iso, lead, lmk, row, src, money_in, units_per, mended, band=REAL_BAND):
    """A nation's prices and its money tell one story (EP1b-A, 2026-12-13). Its money's rate is chained back from 2000 into
    the units of its 2000 money (across a change of money, the old money's units per new at the old one's last month:
    a founder's 1998 conversion, Ecuador's sucres a dollar), and its cpi lead is then mended in two steps, walking back:
      1. a year the cpi maker filled from another nation's prices outside the nation's own sources (how gap:ANC, before
         its first source year or after its last) changes as its money does, times the US's prices (purchasing power
         parity with the US, through the money it used): the money says what the nation's prices did where no price
         source does;
      2. a year whose real rate (prices over money a US$ over the US's prices) stands more than REAL_BAND from the
         real rate of 2000 is brought to the band's edge.
    Each mended year is marked estimate. The money is never moved: it is the monthly figure a player sees, and its
    sources (the BIS, the pars) are firmer than an annual price change.

    WHY. The cpi maker and the moneys maker fill their gaps each by an anchor and take each their own sources, and built
    apart 39 nations' real rates drifted tenfold or more over the century: Montenegro's prices on the US's and its money
    on the mark's line (6E11 in 1913), Indonesia's prices on the Netherlands' through the rupiah's collapse of the 1960s
    (3E3), Serbia's 1993 dinar chained by one source and not by the other (1.5E-8 to 1992), Guinea-Bissau's peso
    inflation priced in the CFA franc it joined in 1997. Rankings and RealDollar read the two together, so Montenegro
    stood first among the world's economies in 1913. Taking out single large steps (a seam rule) was tried and dropped:
    an official rate that held while prices rose (Iran's to 1993, Suriname's, Indonesia's before 1966) ends in one large
    step after many small ones, and taking out the step alone moved the whole century the wrong way. The band bounds
    what is left without choosing between two sources."""
    c = list(lead['cpi']) + [row['cpi'][0] if 'cpi' in row else NAN]
    rr = list(lead['rate']) + [row['rate'][0] if 'rate' in row else NAN]
    chain = rate_chain(iso, money_in, units_per)
    for y in range(LEAD_YEARS):
        rr[y] = rr[y] / chain[y] if not nan(chain[y]) else NAN
    top = LEAD_YEARS if not nan(c[LEAD_YEARS]) and not nan(rr[LEAD_YEARS]) else LEAD_YEARS - 1
    good = lambda *xs: all(not nan(x) and x > 0 for x in xs)
    out = c[:]
    for y in range(top - 1, -1, -1):
        sc = c[y] / c[y + 1]
        how = src.get(FIRST_YEAR + y + 1, (0, 0, ''))[2]
        if how.startswith('gap:') and good(rr[y], rr[y + 1]):
            sc = rr[y] / rr[y + 1] * us_level(FIRST_YEAR + y) / us_level(FIRST_YEAR + y + 1)
            lmk['cpi'][y] = MARK_ESTIMATE
            mended['ppp'].append((iso, FIRST_YEAR + y))
        out[y] = out[y + 1] * sc
    if good(out[top], rr[top]):
        for y in range(top):
            if not good(out[y], rr[y]):
                continue
            q = (out[y] / out[top]) / (rr[y] / rr[top]) / (us_level(FIRST_YEAR + y) / us_level(FIRST_YEAR + top))
            if q > band or q < 1.0 / band:
                edge = band if q > band else 1.0 / band
                out[y] = out[y] * edge / q
                lmk['cpi'][y] = MARK_ESTIMATE
                mended['band'].append((iso, FIRST_YEAR + y, q))
    for y in range(top):
        lead['cpi'][y] = out[y]


def read_maker(path, key_col, time_col, value_col, time_of):
    """{key: {time: (value, mark, how)}} from a maker's TSV (lines starting with # are notes)."""
    out = {}
    if not path:
        return out
    with open(path, encoding='utf-8') as f:
        rows = csv.reader((ln for ln in f if not ln.startswith('#')), delimiter='\t')
        head = next(rows)
        c = {h: i for i, h in enumerate(head)}
        for r in rows:
            if not r or not r[c[value_col]]:
                continue
            v = float(r[c[value_col]])
            if not (v > 0 and math.isfinite(v)):
                raise SystemExit('extend: %s: %s %s is %s, not a positive figure' % (path, r[c[key_col]], r[c[time_col]], v))
            out.setdefault(r[c[key_col]], {})[time_of(r[c[time_col]])] = (v, int(r[c['mark']]), r[c['how']] if 'how' in c else '')
    return out


def stored_layers(wf):
    """[(name, kind, cpd, index bytes, data bytes)] as the file stores them."""
    out = []
    for name in wf.order:
        L = wf.layers[name]
        idx = wf.data[L['index_off']:L['index_off'] + L['index_len']]
        data = wf.data[L['data_off']:L['data_off'] + L['data_len']]
        out.append([name, L['kind'], L['cpd'], idx, data])
    return out


def write(path, layers, version):
    """common.write_container's layout, from stored bytes (a changed layer's payload deflated as the makers do)."""
    def header(offsets):
        h = [common.MAGIC, struct.pack('>ii', version, len(layers))]
        for name, kind, cpd, idx, data in layers:
            io_, il, do, dl = offsets.get(name, (0, 0, 0, 0))
            h.append(common.utf(name) + struct.pack('>biqiqq', kind, cpd, io_, il, do, dl))
        return b''.join(h)
    pos = len(header({}))
    offsets = {}
    for name, kind, cpd, idx, data in layers:
        offsets[name] = (pos, len(idx), pos + len(idx), len(data))
        pos += len(idx) + len(data)
    os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(header(offsets))
        for name, kind, cpd, idx, data in layers:
            f.write(idx)
            f.write(data)
    return common.sha256_file(path)


def main():
    p = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    p.add_argument('--world', required=True)
    p.add_argument('--out', required=True)
    p.add_argument('--cpi', help='cpi-1900.tsv: iso3, year, index, mark, how')
    p.add_argument('--moneys', help='moneys-1900.tsv: code, month, rate, mark, how')
    p.add_argument('--people', help='people-1900.tsv: iso3, year, index, mark, how (persons)')
    p.add_argument('--output', help='output-1900.tsv: iso3, year, index, mark, how (real output, for gdp_2015usd and gdp_ppp)')
    p.add_argument('--name', help="the meta's name row (the file's identity's prefix)")
    p.add_argument('--band', type=float, default=REAL_BAND, help="how far a real rate may stand from 2000's (REAL_BAND)")
    a = p.parse_args()
    wf = worldread.WorldFile(a.world)
    layers = stored_layers(wf)
    cpi_src = read_maker(a.cpi, 'iso3', 'year', 'index', int)
    money_src = read_maker(a.moneys, 'code', 'month', 'rate', month_index)
    makers = {'people': read_maker(a.people, 'iso3', 'year', 'index', int), 'output': read_maker(a.output, 'iso3', 'year', 'index', int)}
    joins = {s: [] for s, _ in JOINED}       # series -> [(iso3, join factor)]
    mended = {'ppp': [], 'band': []}         # mend_real_rate's years: (iso3, year[, the real rate it found])

    # ----- nations: the money histories
    head, rows = worldread.parse_table(wf.payload('nations'))
    ci = {h: i for i, h in enumerate(head)}
    isos = [r[ci['iso3']] for r in rows]
    present = set(isos)
    # The founders' own moneys come with their figures: with no --moneys the file keeps EUR back to 1900 (the stand-in's world).
    legacy_of = {iso: LEGACY[iso] for iso in LEGACY if iso in present} if money_src else {}
    for user, founder in LEGACY_USERS.items():
        if money_src and user in present and founder in LEGACY:
            legacy_of[user] = LEGACY[founder]
    euro_month = (EURO_FROM[0] - FIRST_YEAR) * 12 + EURO_FROM[1] - 1
    history = {}     # iso3 -> [(month from 1900-01, code)]
    for r in rows:
        if r[ci['money_history']] == '-':      # an area's: none (WorldData.text)
            history[r[ci['iso3']]] = []
            continue
        entries = [e for e in r[ci['money_history']].split(',') if e]
        h = [(month_index(e[e.rindex(':') + 1:]), e[:e.rindex(':')]) for e in entries]
        if h and h[0][0] == LEAD_MONTHS:
            h[0] = (0, h[0][1])
            if r[ci['iso3']] in legacy_of and h[0][1] == 'EUR':
                h = [(0, legacy_of[r[ci['iso3']]][0]), (euro_month, 'EUR')] + h[1:]
        history[r[ci['iso3']]] = h
        r[ci['money_history']] = ','.join('%s:%04d-%02d' % (c, FIRST_YEAR + t // 12, t % 12 + 1) for t, c in h)

    # ----- moneys
    mo = worldread.parse_moneys(wf.payload('moneys'))
    if mo['first_month'] != 0:
        raise SystemExit('extend: the moneys begin at the file month %d, not 2000-01: is the century in already?' % mo['first_month'])
    file_months = mo['months']
    codes, names = list(mo['codes']), list(mo['names'])
    conversion = {}
    for code, name, units in legacy_of.values():
        conversion[code] = units
        if code not in codes:
            codes.append(code)
            names.append(name)
    rates, marks, said = [], [], []
    for k, code in enumerate(codes):
        own = k < len(mo['codes'])
        fr = mo['rate'][k] if own else [NAN] * file_months
        fm = mo['mark'][k] if own else [MARK_NONE] * file_months
        lead, lead_marks = [NAN] * LEAD_MONTHS, [MARK_NONE] * LEAD_MONTHS
        first = next((i for i, v in enumerate(fr) if not nan(v)), None)
        src = money_src.get(code, {})
        if code in conversion:
            factor = 1.0      # a founder's own money: the maker's figures as they are, in its own units
        elif src and first is not None and (first + LEAD_MONTHS) in src:
            factor = fr[first] / src[first + LEAD_MONTHS][0]
            if abs(math.log10(factor)) > UNITS_TOLERANCE:
                said.append('%s joins at factor %.6g (the maker %.6g, the file %.6g at file month %d): units?' % (code, factor, src[first + LEAD_MONTHS][0], fr[first], first))
        elif src:
            raise SystemExit('extend: --moneys has %s but not at its first month in the file (%s)' % (code, 'none' if first is None else first))
        else:
            factor = None
        filled = 0
        for t in range(LEAD_MONTHS):
            if code in conversion and t >= euro_month:
                continue
            if factor is not None and t in src:
                lead[t], lead_marks[t] = src[t][0] * factor, src[t][1]
                filled += 1
            elif first is not None and code not in conversion:
                lead[t], lead_marks[t] = fr[first], MARK_ESTIMATE      # the stand-in's rule: the first figure held
        if src and filled < (euro_month if code in conversion else LEAD_MONTHS):
            said.append('%s: --moneys gives %d of the century\'s months; the rest hold the first figure' % (code, filled))
        rates.append(lead + list(fr))
        marks.append(lead_marks + list(fm))
    mo2 = dict(codes=codes, names=names, first_month=-LEAD_MONTHS, months=file_months + LEAD_MONTHS, rate=rates, mark=marks)
    code_row = {c: i for i, c in enumerate(codes)}

    def units_per(old, new, t):
        """The old money's units per unit of the new at month t, its last: a founder's conversion to the euro, else the two
        moneys' rates a US$ that month (NaN where either has none)."""
        if old in conversion and new == 'EUR':
            return conversion[old]
        ro = rates[code_row[old]][t] if old in code_row else NAN
        rn = rates[code_row[new]][t] if new in code_row else NAN
        return ro / rn if not (nan(ro) or nan(rn)) and rn > 0 else NAN

    def money_in(iso, t):
        found = None
        for start, c in history.get(iso, []):
            if start <= t:
                found = c
        return found

    def year_rate(iso, year):
        """(the year's average rate of the money the nation used, in that money's units; mark; the money)."""
        t0 = (year - FIRST_YEAR) * 12
        c = money_in(iso, t0 + 11)
        if c is None or c not in code_row or c not in money_src:
            return NAN, MARK_NONE, c      # a money --moneys lacks: the path's own figure held, as the stand-in held it
        vals = [rates[code_row[c]][t] for t in range(t0, t0 + 12)]
        ms = [marks[code_row[c]][t] for t in range(t0, t0 + 12)]
        if any(money_in(iso, t) != c for t in range(t0, t0 + 12)):
            raise SystemExit('extend: %s changes money inside %d; a path rate is a year of one money' % (iso, year))
        if any(nan(v) for v in vals):
            return NAN, MARK_NONE, c
        return sum(vals) / 12, (MARK_PUBLISHED if all(m == MARK_PUBLISHED for m in ms) else MARK_ESTIMATE), c

    # ----- paths
    pa = worldread.parse_paths(wf.payload('paths'))
    if pa['first_year'] != FILE_FIRST_YEAR:
        raise SystemExit('extend: the paths begin in %d, not %d' % (pa['first_year'], FILE_FIRST_YEAR))
    n, years = pa['n'], pa['years']
    width = years + LEAD_YEARS
    names_s = [s for s, _ in pa['series']]
    sk = {s: i for i, s in enumerate(names_s)}
    new_value = [[NAN] * (n * width) for _ in names_s]
    new_mark = [[MARK_NONE] * (n * width) for _ in names_s]
    lead_cpi = {}
    stand_in_cpi = []
    for i in range(n):
        iso = isos[i]
        row = {s: pa['value'][sk[s]][i * years:(i + 1) * years] for s in names_s}
        rmk = {s: pa['mark'][sk[s]][i * years:(i + 1) * years] for s in names_s}
        lead = {s: [NAN] * LEAD_YEARS for s in names_s}
        lmk = {s: [MARK_NONE] * LEAD_YEARS for s in names_s}
        first = {s: next((y for y, v in enumerate(row[s]) if not nan(v)), None) for s in names_s}
        for s in HELD:
            if s in sk and first[s] is not None:
                lead[s] = [row[s][first[s]]] * LEAD_YEARS
                lmk[s] = [MARK_ESTIMATE] * LEAD_YEARS
        # people, gdp_2015usd, gdp_ppp: the maker's index joined at the series' first year in the file
        for s, which in JOINED:
            msrc = makers[which].get(iso, {})
            if s in sk and first[s] is not None and msrc:
                jy2 = FILE_FIRST_YEAR + first[s]
                if jy2 not in msrc:
                    raise SystemExit('extend: --%s has %s but not its first %s year in the file, %d' % (which, iso, s, jy2))
                got = [NAN] * LEAD_YEARS
                gmk = [MARK_NONE] * LEAD_YEARS
                for y in range(LEAD_YEARS):
                    if FIRST_YEAR + y in msrc:
                        v, m, _ = msrc[FIRST_YEAR + y]
                        got[y], gmk[y] = row[s][first[s]] * v / msrc[jy2][0], m
                missing = [FIRST_YEAR + y for y in range(LEAD_YEARS) if nan(got[y])]
                if missing:
                    raise SystemExit('extend: --%s has %s without %s' % (which, iso, missing[:5]))
                lead[s], lmk[s] = got, gmk
                joins[s].append((iso, row[s][first[s]] / msrc[jy2][0]))
        # cpi
        j = first.get('cpi')
        src = cpi_src.get(iso, {})
        if j is not None:
            jy = FILE_FIRST_YEAR + j
            if src and jy in src:
                for y in range(LEAD_YEARS):
                    if FIRST_YEAR + y in src:
                        v, m, _ = src[FIRST_YEAR + y]
                        lead['cpi'][y], lmk['cpi'][y] = row['cpi'][j] * v / src[jy][0], m
                missing = [FIRST_YEAR + y for y in range(LEAD_YEARS) if nan(lead['cpi'][y])]
                if missing:
                    raise SystemExit('extend: --cpi has %s without %s' % (iso, missing[:5]))
            else:
                if src:
                    raise SystemExit('extend: --cpi has %s but not its first year in the file, %d' % (iso, jy))
                stand_in_cpi.append(iso)
                for y in range(LEAD_YEARS):
                    lead['cpi'][y] = row['cpi'][j] * (us_level(FIRST_YEAR + y) / us_level(jy))   # WorldData.pad's order, to the bit
                    lmk['cpi'][y] = MARK_ESTIMATE
        lead_cpi[iso] = lead['cpi']
        # rate: the year's average of the money in use
        fr = first.get('rate')
        for y in range(LEAD_YEARS):
            v, m, _ = year_rate(iso, FIRST_YEAR + y)
            if nan(v) and fr is not None:
                v, m = row['rate'][fr], MARK_ESTIMATE
            lead['rate'][y], lmk['rate'][y] = v, (m if not nan(v) else MARK_NONE)
        if src and iso != 'USA' and money_src:
            mend_real_rate(iso, lead, lmk, row, src, money_in, units_per, mended, a.band)
        # gdp_usd: its first figure, moved with the nation's own prices and money (in the first year's money's units)
        g = first.get('gdp_usd')
        if 'gdp_usd' in sk and g is not None:
            gy = FILE_FIRST_YEAR + g
            cg = row['cpi'][g] if 'cpi' in sk else NAN
            rg = row['rate'][g] if 'rate' in sk else NAN
            money_g = money_in(iso, (gy - FIRST_YEAR) * 12 + 11)
            chain = rate_chain(iso, money_in, units_per)
            if money_g != money_in(iso, LEAD_YEARS * 12 + 11):
                raise SystemExit('extend: %s changes money between %d and its first gdp_usd, %d: the chain does not reach it' % (iso, FILE_FIRST_YEAR, gy))
            real_g = row['gdp_2015usd'][g] if 'gdp_2015usd' in sk and makers['output'].get(iso) and first['gdp_2015usd'] is not None else NAN
            for y in range(LEAD_YEARS):
                rf = lead['gdp_2015usd'][y] / real_g if real_g > 0 else None    # the real index's growth since the first figure (None: held, as before)
                cy, ry = lead['cpi'][y], lead['rate'][y]
                ry = ry / chain[y] if not nan(chain[y]) else NAN   # in money_g's units, every change of money between (rate_chain)
                if not (nan(cg) or nan(rg) or nan(cy) or nan(ry)) and ry > 0:
                    v = row['gdp_usd'][g] * (cy / cg) * (rg / ry)
                else:
                    v = row['gdp_usd'][g] * (us_level(FIRST_YEAR + y) / us_level(gy))
                if rf is not None:
                    v = v * rf
                lead['gdp_usd'][y], lmk['gdp_usd'][y] = v, MARK_ESTIMATE
        for s in names_s:
            k = sk[s]
            new_value[k][i * width:(i + 1) * width] = lead[s] + list(row[s])
            new_mark[k][i * width:(i + 1) * width] = lmk[s] + list(rmk[s])
    pa2 = dict(n=n, first_year=FIRST_YEAR, years=width, series=pa['series'], value=new_value, mark=new_mark)

    # ----- meta: the moneys row counts the legacy moneys added (WorldDataCheck 1 holds the meta to the layers), the name if asked
    changed = {
        'nations': worldread.encode_table(head, rows),
        'moneys': worldread.encode_moneys(mo2),
        'paths': worldread.encode_paths(pa2),
    }
    meta = worldread.parse_meta(wf.payload('meta'))
    before = [list(r) for r in meta]
    for r in meta:
        if r[0] == 'moneys':
            r[1:] = [str(len(mo2['codes']))]
    if a.name:
        had = False
        for r in meta:
            if r[0] == 'name':
                r[1:] = [a.name]
                had = True
        if not had:
            meta.insert(0, ['name', a.name])
    if meta != before:
        changed['meta'] = ('key\tvalue\n' + ''.join('\t'.join(r) + '\n' for r in meta)).encode('utf-8') \
            if wf.payload('meta').decode('utf-8').startswith('key') else (''.join('\t'.join(r) + '\n' for r in meta)).encode('utf-8')
    for L in layers:
        if L[0] in changed:
            assert L[1] == 2, L[0]
            L[3], L[4] = b'', zlib.compress(changed[L[0]], common.ZLIB_LEVEL)
    sha = write(a.out, layers, wf.version)
    print('extend: %s -> %s, sha256 %s' % (a.world, a.out, sha))
    print('extend: moneys %d (%d added: %s), months %d from 1900-01; paths %d nations, %d years from 1900'
          % (len(codes), len(codes) - len(mo['codes']), ' '.join(codes[len(mo['codes']):]), file_months + LEAD_MONTHS, n, width))
    print('extend: cpi from --cpi for %d nations; on the US price level (no --cpi row) for %d%s'
          % (n - len(stand_in_cpi), len(stand_in_cpi), (': ' + ' '.join(stand_in_cpi[:12]) + (' ...' if len(stand_in_cpi) > 12 else '')) if stand_in_cpi and cpi_src else ''))
    print('extend: moneys from --moneys: %d of %d' % (sum(1 for c in codes if c in money_src), len(codes)))
    if mended['ppp'] or mended['band']:
        far = {}
        for iso, y, q in mended['band']:
            if iso not in far or abs(math.log10(q)) > abs(math.log10(far[iso][1])):
                far[iso] = (y, q)
        print('extend: the real rate (mend_real_rate): %d gap years in %d nations take their money\'s change; %d years in %d nations brought inside x%g of 2000: %s'
              % (len(mended['ppp']), len({m[0] for m in mended['ppp']}), len(mended['band']), len(far), a.band,
                 ' '.join('%s %d (%.3g)' % (iso, y, q) for iso, (y, q) in sorted(far.items(), key=lambda kv: -abs(math.log10(kv[1][1]))))))
    for s, which in JOINED:
        if not makers[which]:
            continue
        fs = sorted(f for _, f in joins[s])
        if not fs:
            print('extend: %s: --%s has none of the nations in the file' % (s, which))
            continue
        far = [iso for iso, f in joins[s] if abs(math.log10(f)) > UNITS_TOLERANCE]
        print('extend: %s from --%s for %d of %d nations (the rest hold their first figure); join factor min %.6g median %.6g max %.6g%s'
              % (s, which, len(fs), n, fs[0], fs[len(fs) // 2], fs[-1],
                 ('; %d beyond x%.3g either way%s' % (len(far), 10 ** UNITS_TOLERANCE, (': ' + ' '.join(far[:12]) + (' ...' if len(far) > 12 else '')) if far else ''))
                 if s in UNIT_CHECKED else ' (a unit other than the maker\'s: only the shape counts)'))


if __name__ == '__main__':
    main()
