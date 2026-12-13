"""Each nation's people and real output, 1900-2000, from the sources that have them (batch EP1b, slice people).

WHY: the world file's people, gdp_2015usd and gdp_ppp begin in 2000; the game runs from 1900 and wants every nation's
people and output for every year (study spec-1900-start.md 3.2 and 3.3). extend.py joins these two series to the file's own
figures at each nation's first year in the file (2000), so only the shape counts: people is in persons (WPP's own, so the join
factor is 1), output is the World Bank's constant dollars where it has the nation in 2000 (factor 1) and 100 where it has not.

PEOPLE. 1950-2000 the UN WPP 2024 (Medium variant; the file's own source), mark 3. 1900-1949 Our World in Data's long-run
population (HYDE, Gapminder, WPP), scaled by one ratio per nation so its 1950 joins WPP's, mark 1. A hole inside OWID's years
(Macao, Western Sahara, whose figures are decadal) is bridged log-linearly. Ireland is the whole island to 1920 in OWID and in
Maddison, the Republic after: 1900-1920 OWID's whole-island series times one share, 1921-1949 Maddison's IRL population growth
(see IRELAND_BORDER). A nation OWID has not before its first year holds the World's growth from there back.

REAL OUTPUT (one index for gdp_2015usd and gdp_ppp). Year-on-year growth chained back from 2000, the first source that has both
of a step's years: the World Bank's constant-dollar GDP (wdi, from 1960), the Penn World Table's rgdpna (pwt, from 1950), the
Maddison Project 2023's GDP (gdppc x pop, mpd: log-linear between its benchmark years, mark 1 for the years between). Before
a nation's first Maddison value: the former state's growth for a successor state (SUN, YUG, CSK: Maddison keeps them whole),
else its Maddison region's GDP per head growth times its own people's growth (region, mark 1). The regional sheet of the
workbook is decadal to 2010, not annual: it is bridged log-linearly. Never Maddison's dollar levels: growth only.

A year's mark and how in the output TSV are those of its step to the next year (the ratio that ties it to its successor);
2000, the join year, carries the step into 2000. A year's mark in the people TSV is its own figure's (wpp 3, the rest 1).

Run: python -I tools/history1900/people_output_1900.py --world target/ep1b/world-1900.bin </dev/null
writes target/ep1b/century/people-1900.tsv, output-1900.tsv and people-output-report.txt.
Reads (read only): the WPP csv, OWID's csv, the WDI json, the PWT and Maddison workbooks under SOURCES, and --world (the 196
nations, and the file's 2000 dollars for the world's total).
"""
import argparse
import bisect
import csv
import gzip
import json
import math
import os
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.normpath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, os.path.join(REPO, 'tools', 'world'))
import common                      # noqa: E402  (tools/world, read only)
import worldread                   # noqa: E402
import xlsx                        # noqa: E402

SOURCES = 'C:/Users/Jerus/Documents/world-sources'
WPP_GZ = SOURCES + '/wpp/WPP2024_TotalPopulationBySex.csv.gz'
OWID_CSV = SOURCES + '/ep1b-owid-pop/population.csv'      # fetched 2026-12-13
WDI_GDPKD = SOURCES + '/ep1b-wdi-gdpkd-full/NY.GDP.MKTP.KD-1960-2025.json'     # fetched 2026-12-13
PWT_XLSX = SOURCES + '/pwt/pwt110.xlsx'
MPD_XLSX = SOURCES + '/maddison/mpd2023_web.xlsx'

FIRST, LAST = 1900, 2000
# Jerus: a year-on-year move above 30% in either series is listed, each with what it is (real or artifact).
BIG = 0.30
PWT_FIRST = 1950

OWID_ISLAND = 'Ireland (whole island)'       # OWID's entity for the island of Ireland, to 1920 (no code)
OWID_WORLD = 'World'

# The Maddison former states and their successors among the 196 (Maddison keeps SUN, YUG and CSK whole to 2022 and gives each
# successor its own figures only from 1950 (RUS), 1952, 1970, 1973 or 1985): before its first Maddison year a successor grows as its former state.
FORMER = {}
for _former, _succ in (
        ('SUN', 'ARM AZE BLR EST GEO KAZ KGZ LTU LVA MDA RUS TJK TKM UKR UZB'),
        ('YUG', 'BIH HRV MKD MNE SRB SVN'),
        ('CSK', 'CZE SVK')):
    for _n in _succ.split():
        FORMER[_n] = _former

# The nations never in Maddison, each given a Maddison region by its neighbours (the workbook's own regions, as it puts the
# neighbours: the Caribbean in Latin America, Malaysia and Indonesia in South and South East Asia, Hong Kong in East Asia, Kenya in Sub Saharan Africa).
# The Pacific is not in Maddison at all: Melanesia and Timor-Leste go with South and South East Asia (Indonesia, the Philippines are the
# neighbours), Micronesia and Polynesia with the Western Offshoots (Australia, New Zealand, the US, whose money and aid they live on).
REGION_OF_NEVER = {
    'AND': 'Western Europe', 'LIE': 'Western Europe', 'MCO': 'Western Europe', 'SMR': 'Western Europe',
    'ATG': 'Latin America', 'BHS': 'Latin America', 'BLZ': 'Latin America', 'GRD': 'Latin America', 'GUY': 'Latin America',
    'KNA': 'Latin America', 'SUR': 'Latin America', 'VCT': 'Latin America',
    'BRN': 'South and South East Asia', 'BTN': 'South and South East Asia', 'MDV': 'South and South East Asia',
    'TLS': 'South and South East Asia', 'FJI': 'South and South East Asia', 'PNG': 'South and South East Asia',
    'SLB': 'South and South East Asia', 'VUT': 'South and South East Asia',
    'MAC': 'East Asia',
    'ERI': 'Sub Saharan Africa', 'SOM': 'Sub Saharan Africa', 'SSD': 'Sub Saharan Africa',
    'FSM': 'Western Offshoots', 'KIR': 'Western Offshoots', 'MHL': 'Western Offshoots', 'NRU': 'Western Offshoots',
    'PLW': 'Western Offshoots', 'TON': 'Western Offshoots', 'TUV': 'Western Offshoots', 'WSM': 'Western Offshoots',
}

# Ireland's people before 1950. The study (3.2) says the whole island's series times the Republic's share of the island in 1951; the
# island's series on disk (OWID's, and Maddison's IRL population) ends in 1920 and Northern Ireland's people are in neither, so the
# share cannot be taken in 1951. 1921-1949 are Maddison's IRL growth (the Republic from 1921), joined to WPP at 1950; 1900-1920 are
# OWID's whole-island figures times the Republic's share at the border: Maddison's IRL 1921 (scaled as the rest) over the island's 1921,
# which is the island's 1920 moved by its own last change (1919 to 1920) once more.
IRELAND_BORDER = 1921

# Mends: faults of a source, found by the report's list of moves above BIG (below), each with the reason. Each is a constant.
# PEOPLE_SEAM: OWID's pre-1950 figures (Gapminder's) meet WPP 2024's 1950 across a break, so the one ratio is taken at 1949 moved by its own
# change (1948 to 1949) once more, not at 1950 (where OWID's figure is WPP's own and the ratio would be 1).
PEOPLE_SEAM = {
    'SAU': 'OWID 3.05 million in 1949, WPP 2024 1.70 million in 1950 (x0.559 in a year): WPP revised Saudi Arabia down; the pre-1950 series is scaled to join WPP smoothly',
}
# MENDS: (iso3, year): the World Bank's step into that year is an artifact (a splice inside the WDI series: the Penn World Table, or Maddison,
# shows no such move), so it is dropped and the next source in order gives the step.
MENDS = {
    ('HUN', 1965): 'WDI Hungary 2.557e10 (1964) to 3.642e10 (1965), x1.424: a break in the WDI series (two price bases); Maddison has Hungary at x1.008 into 1965',
    ('KHM', 1994): 'WDI Cambodia 7.284e9 (1993) to 4.749e9 (1994), x0.652: a break in the WDI series; PWT has Cambodia at x1.077 and the nation was at peace',
    ('TZA', 1970): 'WDI Tanzania 1.342e10 (1969) to 7.188e9 (1970), x0.536: a break in the WDI series (the older figures); PWT has Tanzania at x1.036',
    ('TKM', 1990): 'WDI Turkmenistan 9.716e9 (1989) to 1.315e10 (1990), x1.354: a break in the WDI series (its 1987-1989 figures and its 1990 on do not join); Maddison has Turkmenistan at x1.003 into 1990',
}
# DROP_MPD: (code, year): a Maddison value that is a data fault (the year bridged log-linearly between its neighbours instead, mark 1).
DROP_MPD = {
    ('ROU', 1948): 'Maddison Romania GDP per head 2976 (1948) and 2430 (1949) lie above both 1938 (1604) and 1950 (1884) after 1087 in 1947: a hump no source shows (x2.75 in a year)',
    ('ROU', 1949): 'see 1948',
}

# Every year-on-year move above BIG in the two series, what it is. The key is (series, iso3, year the move arrives in); the
# report prints UNCLASSIFIED for any that is not here. "real" is a war, a famine, a border or an oil boom; "kept" is a source's own
# figure with no seam to point at (a second source disagreeing) that cannot be shown to be real or false.
def _notes(series, groups):
    out = {}
    for text, keys in groups:
        for k in keys.split():
            iso, y = k.split(':')
            out[(series, iso, int(y))] = text
    return out


MOVE_NOTES = {}
MOVE_NOTES.update(_notes('output', [
    ('real: the Second World War and the recovery after it', 'AUT:1945 DEU:1946 FRA:1946 GRC:1946 ITA:1946 NLD:1944 NLD:1946 ROU:1945 PHL:1947'),
    ('real: oil output and price (the Gulf, Libya, Gabon, Equatorial Guinea; Iraq 1953 and Kuwait 1970 by Maddison)',
     'ARE:1971 ARE:1972 ARE:1973 BHR:1976 GAB:1974 GAB:1976 GNQ:1992 GNQ:1996 GNQ:1997 LBY:1962 LBY:1963 LBY:1964 LBY:1968 OMN:1967 OMN:1968 QAT:1966 QAT:1997 SAU:1970 KWT:1970 IRQ:1953'),
    ('real: the Gulf wars (Iraq 1990-93 and the oil-for-food 1998, Kuwait\'s invasion and recovery)', 'IRQ:1990 IRQ:1991 IRQ:1992 IRQ:1993 IRQ:1998 KWT:1991 KWT:1992 KWT:1993'),
    ('real: a civil war and the rebound (Lebanon 1975-91, Liberia 1990-98, Rwanda 1994-95, Afghanistan 1992-95, East Timor 1999-2000)',
     'LBN:1975 LBN:1976 LBN:1977 LBN:1982 LBN:1984 LBN:1989 LBN:1991 LBR:1990 LBR:1992 LBR:1993 LBR:1997 LBR:1998 RWA:1994 RWA:1995 AFG:1995 TLS:1999 TLS:2000'),
    ('real: the end of the Soviet Union and of Yugoslavia, the wars after', 'ARM:1992 GEO:1992 LVA:1992 MDA:1994 SRB:1993 MNE:1993 BIH:1996 BIH:1997'),
    ('real: the state\'s early years (Israel\'s mass immigration, Algeria\'s independence, Lebanon\'s boom; Jordan 1956 is in PWT and Maddison both)', 'ISR:1951 DZA:1963 LBN:1951 JOR:1956'),
    ('real: US grants to the Trust Territory in 1973 (WDI gives FSM and MHL one figure: one source series); Kiribati\'s phosphate price 1974', 'FSM:1973 MHL:1973 KIR:1974'),
    ('real: Macao\'s people, carried by the region rule (refugees: OWID 170 thousand in 1937 to 375 thousand in 1940; WPP 182 to 226 thousand in 1964)', 'MAC:1938 MAC:1939 MAC:1940 MAC:1964'),
    ('kept: Maddison\'s own annual figure, a harvest or export trade or war swing (Greece 1913-21, Singapore, Malaya, Guatemala, Montenegro); no second source to say it is false',
     'GRC:1913 GRC:1918 GRC:1921 SGP:1917 SGP:1922 SGP:1929 SGP:1931 MYS:1942 MYS:1949 GTM:1936 GTM:1943 MNE:1955'),
]))
MOVE_NOTES.update(_notes('people', [
    ('real: Macao\'s refugees from the war in China, 1937-1940 (OWID 170 thousand to 375 thousand, the years between bridged log-linearly)', 'MAC:1938 MAC:1939 MAC:1940'),
]))


def positive(x):
    return x is not None and math.isfinite(x) and x > 0


def fmt(x):
    return '%.12g' % x


def fill_log(points, years):
    """{year: (value, own)} for the years inside the span of points ({year: value}), log-linear between neighbours; own is True where the year is in points."""
    ks = sorted(points)
    out = {}
    if not ks:
        return out
    for y in years:
        if y < ks[0] or y > ks[-1]:
            continue
        if y in points:
            out[y] = (points[y], True)
        else:
            i = bisect.bisect_left(ks, y)
            a, b = ks[i - 1], ks[i]
            out[y] = (points[a] * (points[b] / points[a]) ** ((y - a) / (b - a)), False)
    return out


# ===================================================================== sources
def load_wpp(nations):
    """{iso3: {year: persons}}: UN WPP 2024's Medium variant, 1950-2000."""
    out = {}
    with gzip.open(WPP_GZ, 'rt', encoding='utf-8-sig', newline='') as f:
        for r in csv.DictReader(f):
            if r['Variant'] != 'Medium' or r['ISO3_code'] not in nations:
                continue
            y = int(r['Time'])
            if y <= LAST and r['PopTotal']:
                out.setdefault(r['ISO3_code'], {})[y] = float(r['PopTotal']) * 1000.0
    return out


def load_owid(nations):
    """({iso3: {year: persons}}, island {year: persons}, world {year: persons}): OWID's population_historical."""
    out, island, world = {}, {}, {}
    with open(OWID_CSV, encoding='utf-8', newline='') as f:
        for r in csv.DictReader(f):
            y = int(r['year'])
            if not r['population_historical'] or y > 1960:
                continue
            v = float(r['population_historical'])
            if r['entity'] == OWID_ISLAND:
                island[y] = v
            elif r['entity'] == OWID_WORLD:
                world[y] = v
            elif r['code'] in nations:
                out.setdefault(r['code'], {})[y] = v
    return out, island, world


def load_wdi(nations):
    """{iso3: {year: constant 2015 US$}}: the World Bank's NY.GDP.MKTP.KD, the missing values left out."""
    with open(WDI_GDPKD, encoding='utf-8') as f:
        rows = json.load(f)[1]
    out = {}
    for r in rows:
        if r['value'] is not None and r['countryiso3code'] in nations and positive(float(r['value'])):
            y = int(r['date'])
            if y <= LAST + 1:
                out.setdefault(r['countryiso3code'], {})[y] = float(r['value'])
    return out


def load_pwt(nations):
    """{iso3: {year: rgdpna}}: the Penn World Table's real GDP at constant national prices."""
    it = xlsx.rows(PWT_XLSX, 'Data')
    head = next(it)
    ci, yi, gi = head.index('countrycode'), head.index('year'), head.index('rgdpna')
    out = {}
    for r in it:
        if len(r) <= max(ci, yi, gi) or r[ci] not in nations or r[gi] == '':
            continue
        v = float(r[gi])
        y = int(float(r[yi]))
        if positive(v) and y <= LAST + 1:
            out.setdefault(r[ci], {})[y] = v
    return out


def load_mpd():
    """(gdp {code: {year: gdppc x pop}}, pop {code: {year: thousands}}, region {code: name}, regional {region: {year: GDP per head}}).
    The regional sheet is decadal (annual only from 2015), the study and the brief say annual: it is read as it is."""
    gdp, pop, region = {}, {}, {}
    for r in xlsx.rows(MPD_XLSX, 'Full data'):
        if len(r) < 6 or r[0] == 'countrycode':
            continue
        region[r[0]] = r[2]
        if r[4] and r[5]:
            y = int(float(r[3]))
            gdp.setdefault(r[0], {})[y] = float(r[4]) * float(r[5])
            pop.setdefault(r[0], {})[y] = float(r[5])
    regional = {}
    rows = list(xlsx.rows(MPD_XLSX, 'Regional data'))
    names = {i: rows[1][i] for i in range(1, 9)}
    for r in rows[2:]:
        if not r or not r[0]:
            continue
        try:
            y = int(float(r[0]))
        except ValueError:
            continue
        for i, nm in names.items():
            if i < len(r) and r[i]:
                regional.setdefault(nm, {})[y] = float(r[i])
    return gdp, pop, region, regional


# ===================================================================== people
def build_people(nations, wpp, owid, island, world, mpd_pop):
    """({iso3: {year: (persons, mark, how)}}, {'world': [iso3 held on the World's growth], 'irl': text})."""
    rows = {}
    on_world = []
    for n in nations:
        w = wpp[n]
        r = {y: (w[y], 3, 'wpp') for y in range(1950, LAST + 1)}
        pre = {}                       # year -> (persons, how), before the join ratio
        o = owid.get(n, {})
        if n == 'IRL':
            mp = mpd_pop.get('IRL', {})
            f = fill_log(mp, range(IRELAND_BORDER, 1951))
            if 1950 not in f:
                raise SystemExit('people: Maddison has no IRL 1950')
            k = w[1950] / f[1950][0]
            for y in range(IRELAND_BORDER, 1950):
                pre[y] = (f[y][0] * k, 'mpd-irl' if f[y][1] else 'mpd-irl-interp')
            isl_border = island[IRELAND_BORDER - 1] ** 2 / island[IRELAND_BORDER - 2]
            share = f[IRELAND_BORDER][0] * k / isl_border
            for y in range(FIRST, IRELAND_BORDER):
                pre[y] = (island[y] * share, 'owid-island')
            scale = 1.0
        else:
            if 1950 not in o:
                raise SystemExit('people: OWID has no %s 1950' % n)
            scale = w[1950] / ((o[1949] * o[1949] / o[1948]) if n in PEOPLE_SEAM else o[1950])
            f = fill_log(o, range(FIRST, 1950))
            for y in range(FIRST, 1950):
                if y in f:
                    pre[y] = (f[y][0] * scale, 'owid' if f[y][1] else 'owid-interp')
        missing = [y for y in range(FIRST, 1950) if y not in pre]
        if missing:
            # no figure before its first OWID year: the World's growth from the first figure back
            on_world.append(n)
            anchor = min(pre) if pre else 1950
            base = pre[anchor][0] if pre else w[1950]
            for y in missing:
                pre[y] = (base * world[y] / world[anchor], 'world')
        for y in range(FIRST, 1950):
            r[y] = (pre[y][0], 1, pre[y][1])
        rows[n] = r
    return rows, on_world


# ===================================================================== real output
class Output:
    """The step into each year (1901-2000) for each nation, from the first source that has it; the index chained back from 2000."""

    def __init__(self, nations, wdi, pwt, mpd_gdp, mpd_region, regional, people):
        self.nations, self.wdi, self.pwt = nations, wdi, pwt
        self.people = people
        mpd_gdp = {c: {y: v for y, v in g.items() if (c, y) not in DROP_MPD} for c, g in mpd_gdp.items()}
        self.span = {c: fill_log(g, range(min(g), max(g) + 1)) for c, g in mpd_gdp.items()}
        self.first_mpd = {c: min(g) for c, g in mpd_gdp.items()}
        self.region = {}
        for n in nations:
            self.region[n] = mpd_region.get(n) if n in mpd_gdp else REGION_OF_NEVER.get(n)
            if self.region[n] is None:
                raise SystemExit('output: %s has no Maddison region (add it to REGION_OF_NEVER)' % n)
        self.reg_span = {nm: fill_log(p, range(min(p), max(p) + 1)) for nm, p in regional.items()}

    def mpd_step(self, code, y):
        s = self.span.get(code)
        if not s or y not in s or (y - 1) not in s:
            return None
        (a, oa), (b, ob) = s[y - 1], s[y]
        if oa and ob:
            return b / a, 3, 'mpd'
        # a year inside a gap between two benchmarks: the whole gap's growth rate, the same each year of it
        return b / a, 1, 'mpd-interp'

    def region_step(self, n, y):
        s = self.reg_span.get(self.region[n])
        if not s or y not in s or (y - 1) not in s:
            return None
        p = self.people[n]
        return s[y][0] / s[y - 1][0] * p[y][0] / p[y - 1][0], 1, 'region'

    def step(self, n, y):
        """(ratio, mark, how) of the step into year y."""
        d = self.wdi.get(n, {})
        if (n, y) not in MENDS and y in d and (y - 1) in d:
            return d[y] / d[y - 1], 3, 'wdi'
        d = self.pwt.get(n, {})
        if y in d and (y - 1) in d:
            return d[y] / d[y - 1], 3, 'pwt'
        got = self.mpd_step(n, y)
        if got:
            return got
        f = FORMER.get(n)
        if f and y <= self.first_mpd[n]:
            got = self.mpd_step(f, y)
            if got:
                return got[0], 1, 'former'
        got = self.region_step(n, y)
        if got:
            return got
        raise SystemExit('output: no step for %s into %d' % (n, y))

    def series(self, n):
        """{year: (index, mark, how)} 1900-2000, and {year: ratio of the step into it}."""
        st = {y: self.step(n, y) for y in range(FIRST + 1, LAST + 1)}
        base = self.wdi.get(n, {}).get(LAST, 100.0)
        idx = {LAST: base}
        for y in range(LAST, FIRST, -1):
            idx[y - 1] = idx[y] / st[y][0]
        rows = {}
        for y in range(FIRST, LAST):
            rows[y] = (idx[y], st[y + 1][1], st[y + 1][2])
        rows[LAST] = (idx[LAST], st[LAST][1], st[LAST][2])
        return rows, st


# ===================================================================== writing
def write_tsv(path, nations, rows, head):
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        for h in head:
            f.write(h + '\n')
        f.write('iso3\tyear\tindex\tmark\thow\n')
        for n in nations:
            for y in range(FIRST, LAST + 1):
                v, m, h = rows[n][y]
                f.write('%s\t%d\t%s\t%d\t%s\n' % (n, y, fmt(v), m, h))


def reread(path):
    out = {}
    with open(path, encoding='utf-8') as f:
        rd = csv.reader((ln for ln in f if not ln.startswith('#')), delimiter='\t')
        next(rd)
        for r in rd:
            out.setdefault(r[0], {})[int(r[1])] = (float(r[2]), int(r[3]), r[4])
    return out


PEOPLE_HEAD = [
    '# people-1900.tsv: each nation\'s people (persons), 1900-2000, one row for each of the 196 nations and each year. Batch EP1b, slice people, made by tools/history1900/people_output_1900.py on %s.' % time.strftime('%Y-%m-%d'),
    '# index: persons, positive; extend.py joins it to the world file\'s own people at the nation\'s first people year (2000), so the join factor is 1 where the file\'s people are WPP\'s.',
    '# mark: 3 where the year\'s figure is a source\'s own (WPP, 1950-2000), 1 an estimate. how: wpp; owid (OWID\'s figure scaled by one ratio per nation so its 1950 joins WPP\'s); owid-interp (a year OWID lacks, log-linear between its neighbours);',
    '#   owid-island (Ireland 1900-1920: OWID\'s whole island times the Republic\'s share at the border); mpd-irl, mpd-irl-interp (Ireland 1921-1949: Maddison\'s IRL population, scaled to WPP at 1950); world (OWID\'s World\'s growth, for a nation OWID lacks).',
    '# Sources: wpp = UN World Population Prospects 2024, Total population by sex, Medium variant, https://population.un.org/wpp/ . Licence: CC BY 3.0 IGO.',
    '#   owid = Our World in Data, Population (HYDE to 1800, Gapminder 1800-1949, UN WPP from 1950), population_historical, fetched 2026-12-13, https://ourworldindata.org/population-sources . Licence: CC BY 4.0.',
    '#   mpd = Maddison Project Database 2023, population of IRL (Full data sheet), https://www.rug.nl/ggdc/historicaldevelopment/maddison/ . Licence: CC BY 4.0.',
]

OUTPUT_HEAD = [
    '# output-1900.tsv: each nation\'s real output (one index for gdp_2015usd and gdp_ppp), 1900-2000, one row for each of the 196 nations and each year. Batch EP1b, slice people, made by tools/history1900/people_output_1900.py on %s.' % time.strftime('%Y-%m-%d'),
    '# index: constant 2015 US$ of the World Bank in 2000 where it has the nation, else 100, positive; extend.py joins it to the world file\'s own gdp_2015usd and gdp_ppp at each one\'s first year (2000). Only the shape counts: growth, never Maddison\'s dollar levels.',
    '# mark/how: of the step from the year to the next (2000: the step into 2000). 3 where the step is a source\'s own, 1 an estimate. A step is the first of these that has both its years:',
    '#   wdi = World Bank WDI NY.GDP.MKTP.KD (1960 on), fetched 2026-12-13, https://api.worldbank.org/v2/country/all/indicator/NY.GDP.MKTP.KD . Licence: CC BY 4.0.',
    '#   pwt = Penn World Table 11.0 rgdpna (1950 on; Feenstra, Inklaar and Timmer). Licence: CC BY 4.0. https://www.rug.nl/ggdc/productivity/pwt/',
    '#   mpd = Maddison Project Database 2023, GDP per head x population, consecutive years both its own (mark 3); mpd-interp: a year inside a gap between its benchmark years, log-linear (mark 1). Licence: CC BY 4.0.',
    '#   former = the former state\'s (SUN, YUG, CSK) Maddison growth, for a successor state before its first Maddison year (mark 1).',
    '#   region = the nation\'s Maddison region\'s GDP per head growth times its own people\'s growth (mark 1): before its first Maddison year, and for the nations never in Maddison before their first WDI or PWT year.',
]


# ===================================================================== main
def main():
    t0 = time.time()
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    ap.add_argument('--world', required=True, help='the world file: the 196 nations and their 2000 figures')
    a = ap.parse_args()
    wf = worldread.WorldFile(a.world)
    head, trows = worldread.parse_table(wf.payload('nations'))
    ci = {h: i for i, h in enumerate(head)}
    nations = [r[ci['iso3']] for r in trows if r[ci['kind']] == 'nation']
    if nations != list(common.NATIONS):
        raise SystemExit('people_output: the file\'s nation rows are not common.NATIONS')
    nset = set(nations)
    pa = worldread.parse_paths(wf.payload('paths'))
    sk = {s: i for i, (s, _) in enumerate(pa['series'])}
    off2000 = LAST - pa['first_year']
    file2000 = {s: {n: pa['value'][sk[s]][i * pa['years'] + off2000] for i, n in enumerate(nations)} for s in ('people', 'gdp_2015usd')}

    wpp = load_wpp(nset)
    owid, island, world = load_owid(nset)
    wdi = load_wdi(nset)
    pwt = load_pwt(nset)
    mpd_gdp, mpd_pop, mpd_region, regional = load_mpd()
    for n in nations:
        if n not in wpp or any(y not in wpp[n] for y in range(1950, LAST + 1)):
            raise SystemExit('people_output: WPP lacks %s in some year 1950-2000' % n)

    people, on_world = build_people(nations, wpp, owid, island, world, mpd_pop)
    out = Output(nations, wdi, pwt, mpd_gdp, mpd_region, regional, people)
    orows, osteps = {}, {}
    for n in nations:
        orows[n], osteps[n] = out.series(n)

    outdir = os.path.join(REPO, 'target', 'ep1b', 'century')
    os.makedirs(outdir, exist_ok=True)
    write_tsv(os.path.join(outdir, 'people-1900.tsv'), nations, people, PEOPLE_HEAD)
    write_tsv(os.path.join(outdir, 'output-1900.tsv'), nations, orows, OUTPUT_HEAD)
    gp = reread(os.path.join(outdir, 'people-1900.tsv'))
    go = reread(os.path.join(outdir, 'output-1900.tsv'))

    rep = []

    def say(s=''):
        rep.append(s)
        print(s)
    problems = 0
    # 1. every nation, every year, one row, the figure finite and positive
    for label, got in (('people', gp), ('output', go)):
        bad = [(n, y) for n in nations for y in range(FIRST, LAST + 1) if n not in got or y not in got[n] or not positive(got[n][y][0])]
        nrows = sum(len(v) for v in got.values())
        want = 196 * (LAST - FIRST + 1)
        say('CHECK %s rows: %d nations, %d rows (want %d), bad rows %d' % (label, len(got), nrows, want, len(bad)))
        problems += len(bad) + (nrows != want) + (len(got) != 196)
    # 2. the 2000 rows equal the file's
    dp = [n for n in nations if abs(gp[n][LAST][0] / file2000['people'][n] - 1) > 1e-9]
    say('CHECK people 2000 equals the file\'s people (persons): %d of 196 differ%s' % (len(dp), (': ' + ' '.join(dp)) if dp else ''))
    problems += len(dp)
    no_wdi = [n for n in nations if LAST not in wdi.get(n, {})]
    do = [n for n in nations if n not in no_wdi and abs(go[n][LAST][0] / file2000['gdp_2015usd'][n] - 1) > 1e-9]
    say('CHECK output 2000 equals the file\'s gdp_2015usd where WDI has the nation (%d have it): %d differ%s; base 100 for the %d without: %s'
        % (196 - len(no_wdi), len(do), (': ' + ' '.join(do)) if do else '', len(no_wdi), ' '.join(no_wdi)))
    problems += len(do)

    # 3. supply by source
    say('')
    say('PEOPLE by how, nations in the year (the year\'s own figure):')
    for y in (1900, 1913, 1950, 1960):
        c = {}
        for n in nations:
            c[gp[n][y][2]] = c.get(gp[n][y][2], 0) + 1
        say('  %d: %s' % (y, ' '.join('%s %d' % kv for kv in sorted(c.items()))))
    say('PEOPLE raw supply (nations whose source has the year): ' + '; '.join('%d: owid %d wpp %d' % (
        y, sum(1 for n in nations if y in owid.get(n, {})), sum(1 for n in nations if y in wpp.get(n, {}))) for y in (1900, 1913, 1950, 1960)))
    say('PEOPLE nations held on the World\'s growth (no OWID figure before their first): %s' % (' '.join(on_world) or 'none'))
    say('PEOPLE Ireland before 1950: the whole island\'s series exists on disk (OWID %s, 1800-1920; Maddison IRL to 1920) but ends before the border and Northern Ireland is in neither,'
        % OWID_ISLAND)
    say('  so the study\'s rule (island times the Republic\'s 1951 share) cannot be applied: 1900-1920 OWID\'s island times the share %.4f at the border; 1921-1949 Maddison IRL\'s growth (the Republic).'
        % (gp['IRL'][1920][0] / island[1920]))
    say('OUTPUT by how of the step to the next year, nations in the year:')
    for y in (1900, 1913, 1950, 1960):
        c = {}
        for n in nations:
            c[go[n][y][2]] = c.get(go[n][y][2], 0) + 1
        say('  %d: %s' % (y, ' '.join('%s %d' % kv for kv in sorted(c.items()))))
    say('OUTPUT raw supply (nations whose source has both the year and its successor, or for mpd the year\'s own value): ' + '; '.join(
        '%d: wdi %d pwt %d mpd-own %d' % (
            y, sum(1 for n in nations if y in wdi.get(n, {}) and y + 1 in wdi.get(n, {})),
            sum(1 for n in nations if y in pwt.get(n, {}) and y + 1 in pwt.get(n, {})),
            sum(1 for n in nations if y in mpd_gdp.get(n, {}))) for y in (1900, 1913, 1950, 1960)))
    say('OUTPUT how over all steps (1901-2000): ' + ' '.join('%s %d' % kv for kv in sorted(
        {h: sum(1 for n in nations for y in range(FIRST + 1, LAST + 1) if osteps[n][y][2] == h) for h in ('wdi', 'pwt', 'mpd', 'mpd-interp', 'former', 'region')}.items())))
    nomp = [n for n in nations if n not in mpd_gdp]
    say('OUTPUT nations never in Maddison (%d, regions from REGION_OF_NEVER): %s' % (len(nomp), ' '.join(nomp)))
    say('OUTPUT successor states on the former state before their first Maddison year: ' + ' '.join('%s<-%s(%d)' % (n, f, out.first_mpd[n]) for n, f in sorted(FORMER.items())))

    # 4. totals and ratios
    say('')
    say('PEOPLE the 196 nations\' total (OWID\'s World: 1900 %.4g, 1913 %.4g, 1950 %.4g):' % (world[1900], world[1913], world[1950]))
    for y in (1900, 1913, 1950, 2000):
        say('  %d: %.6g persons' % (y, sum(gp[n][y][0] for n in nations)))
    say('OUTPUT ratio 2000/1900 of real output:')
    say('  ' + ' '.join('%s x%.4g' % (n, go[n][LAST][0] / go[n][FIRST][0]) for n in 'USA GBR DEU FRA JPN CHN IND RUS BRA NGA ARG AUS'.split()))
    say('OUTPUT the world (the 196 summed at the file\'s 2000 dollars, gdp_2015usd):')
    for y in (1900, 1950, 2000):
        tot = sum(file2000['gdp_2015usd'][n] * go[n][y][0] / go[n][LAST][0] for n in nations)
        say('  %d: %.6g US$ of 2015 (x%.4g of 2000)' % (y, tot, tot / sum(file2000['gdp_2015usd'][n] for n in nations)))

    # 5. the big moves
    say('')
    big = []
    for label, got in (('people', gp), ('output', go)):
        for n in nations:
            for y in range(FIRST + 1, LAST + 1):
                q = got[n][y][0] / got[n][y - 1][0]
                if abs(q - 1) > BIG:
                    # the figure's own step into y: output's how is that of the step to the next year, so the step into y is the row y-1's
                    big.append((label, n, y, q, got[n][y - 1][2], got[n][y - 1][1]))
    say('BIG MOVES (year-on-year above %d%% either way): %d' % (round(BIG * 100), len(big)))
    for t in sorted(big):
        note = MOVE_NOTES.get((t[0], t[1], t[2]))
        say('  %s %s %d x%.4g how %s mark %d: %s' % (t[0], t[1], t[2], t[3], t[4], t[5], note or 'UNCLASSIFIED'))
    unclassified = sum(1 for t in big if (t[0], t[1], t[2]) not in MOVE_NOTES)
    say('BIG MOVES unclassified: %d' % unclassified)
    say('MENDS (a WDI step dropped for the next source; a Maddison value dropped and bridged; the people seam):')
    for k, why in sorted(MENDS.items()):
        say('  wdi %s %d: %s [now %s x%.4g]' % (k[0], k[1], why, osteps[k[0]][k[1]][2], osteps[k[0]][k[1]][0]))
    for k, why in sorted(DROP_MPD.items()):
        say('  mpd %s %d: %s' % (k[0], k[1], why))
    for k, why in sorted(PEOPLE_SEAM.items()):
        say('  people %s: %s' % (k, why))
    problems += unclassified
    say('')
    say('PROBLEMS %d; seconds %.1f' % (problems, time.time() - t0))
    with open(os.path.join(outdir, 'people-output-report.txt'), 'w', encoding='utf-8', newline='\n') as f:
        f.write('\n'.join(rep) + '\n')


if __name__ == '__main__':
    main()
