"""Each nation's price level, 1900-2025, from the sources that have it and the anchor's change where none does (batch EP1b).

WHY: the world file's cpi begins in 2000 (and the nation's first published year); the game runs from 1900 and wants a price
level for every nation in every year (study spec-1900-start.md 3.4). extend.py joins this series to the file's own cpi at
the nation's first cpi year, so only the series' shape counts: its base is 100 at the source year nearest 2000.

The index chains year-on-year ratios from the base to 1900 and to 2025. Each year's ratio is the first source's that has
both of its years: the BIS long CPI, Clio Infra's inflation, the World Bank's GDP deflator, the Penn World Table's consumption
price level. Where none has it, the ratio of the anchor in force in that year (anchors.py: the anchor changes with the ruler, so
Germany's 1923 stays with Germany), mark 1. The US is the game's own PriceLevel.US_CPI.

Run: python -I tools/history1900/cpi_1900.py </dev/null     writes target/ep1b/century/cpi-1900.tsv and cpi-report.txt
Reads (read only): the BIS long CPI zip, Clio Infra's xlsx, the WDI deflator JSON and the PWT workbook under SOURCES.
"""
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
import common                      # noqa: E402  (tools/world, read only)
import xlsx                        # noqa: E402
import anchors as A                # noqa: E402
import extend                      # noqa: E402  (us_cpi_series)

SOURCES = 'C:/Users/Jerus/Documents/world-sources'
BIS_ZIP = SOURCES + '/ep1b-bis-longcpi/WS_LONG_CPI_csv_col.zip'
CLIO_XLSX = SOURCES + '/ep1b-clio-infl/Inflation-historical.xlsx'
PWT_XLSX = SOURCES + '/pwt/pwt110.xlsx'
# The WDI deflator, 1960-2025, fetched 2026-12-13 (the deflator in wdi/ holds 2000 on only: the world file's window); its ratios for 2000 on equal that file's.
WDI_DEFLATOR = SOURCES + '/ep1b-wdi-deflator-full/NY.GDP.DEFL.ZS-1960-2025.json'

FIRST, LAST = 1900, 2025
BASE_YEAR = 2000
# A year-on-year change beyond x3 or below /1.5 is big: the report lists each with its source.
BIG_UP, BIG_DOWN = 3.0, 1.0 / 1.5
ORDER = ('bis', 'clio', 'wb', 'pwt')     # the first source with both years wins; how = this key

# BIS REF_AREA (ISO 3166 alpha-2) to the nation's iso3; XM, the euro area, is not a nation.
BIS_ISO3 = dict(zip(
    'AE AR AT AU BE BG BR CA CH CL CN CO CY CZ DE DK DZ EE ES FI FR GB GR HK HR HU ID IE IL IN IS IT JP KR KW LT LU LV MA '
    'MK MT MX MY NL NO NZ PE PH PL PT RO RS RU SA SE SG SI SK TH TR US ZA'.split(),
    'ARE ARG AUT AUS BEL BGR BRA CAN CHE CHL CHN COL CYP CZE DEU DNK DZA EST ESP FIN FRA GBR GRC HKG HRV HUN IDN IRL ISR IND '
    'ISL ITA JPN KOR KWT LTU LUX LVA MAR MKD MLT MEX MYS NLD NOR NZL PER PHL POL PRT ROU SRB RUS SAU SWE SGP SVN SVK THA TUR '
    'USA ZAF'.split()))

# ISO 3166-1 numeric to iso3, for Clio Infra's ccode: pairs "iso3 numeric" for the 196 nations.
_NUMERIC = (
    'AFG 4 AGO 24 ALB 8 AND 20 ARE 784 ARG 32 ARM 51 ATG 28 AUS 36 AUT 40 AZE 31 BDI 108 BEL 56 BEN 204 BFA 854 BGD 50 BGR 100 '
    'BHR 48 BHS 44 BIH 70 BLR 112 BLZ 84 BOL 68 BRA 76 BRB 52 BRN 96 BTN 64 BWA 72 CAF 140 CAN 124 CHE 756 CHL 152 CHN 156 '
    'CIV 384 CMR 120 COD 180 COG 178 COL 170 COM 174 CPV 132 CRI 188 CUB 192 CYP 196 CZE 203 DEU 276 DJI 262 DMA 212 DNK 208 '
    'DOM 214 DZA 12 ECU 218 EGY 818 ERI 232 ESP 724 EST 233 ETH 231 FIN 246 FJI 242 FRA 250 FSM 583 GAB 266 GBR 826 GEO 268 '
    'GHA 288 GIN 324 GMB 270 GNB 624 GNQ 226 GRC 300 GRD 308 GTM 320 GUY 328 HKG 344 HND 340 HRV 191 HTI 332 HUN 348 IDN 360 '
    'IND 356 IRL 372 IRN 364 IRQ 368 ISL 352 ISR 376 ITA 380 JAM 388 JOR 400 JPN 392 KAZ 398 KEN 404 KGZ 417 KHM 116 KIR 296 '
    'KNA 659 KOR 410 KWT 414 LAO 418 LBN 422 LBR 430 LBY 434 LCA 662 LIE 438 LKA 144 LSO 426 LTU 440 LUX 442 LVA 428 MAC 446 '
    'MAR 504 MCO 492 MDA 498 MDG 450 MDV 462 MEX 484 MHL 584 MKD 807 MLI 466 MLT 470 MMR 104 MNE 499 MNG 496 MOZ 508 MRT 478 '
    'MUS 480 MWI 454 MYS 458 NAM 516 NER 562 NGA 566 NIC 558 NLD 528 NOR 578 NPL 524 NRU 520 NZL 554 OMN 512 PAK 586 PAN 591 '
    'PER 604 PHL 608 PLW 585 PNG 598 POL 616 PRK 408 PRT 620 PRY 600 QAT 634 ROU 642 RUS 643 RWA 646 SAU 682 SDN 729 SEN 686 '
    'SGP 702 SLB 90 SLE 694 SLV 222 SMR 674 SOM 706 SRB 688 SSD 728 STP 678 SUR 740 SVK 703 SVN 705 SWE 752 SWZ 748 SYC 690 '
    'SYR 760 TCD 148 TGO 768 THA 764 TJK 762 TKM 795 TLS 626 TON 776 TTO 780 TUN 788 TUR 792 TUV 798 TWN 158 TZA 834 UGA 800 '
    'UKR 804 URY 858 USA 840 UZB 860 VCT 670 VEN 862 VNM 704 VUT 548 WSM 882 YEM 887 ZAF 710 ZMB 894 ZWE 716').split()
ISO_NUMERIC = {int(_NUMERIC[i + 1]): _NUMERIC[i] for i in range(0, len(_NUMERIC), 2)}

# Clio Infra names (Reinhart-Rogoff's own) that stand for a nation of today under a different ccode: none yet.
CLIO_EXTRA = {}


def positive(x):
    return x is not None and math.isfinite(x) and x > 0


def pct_ratio(p):
    """The ratio of a year-on-year percentage, None if it is no figure (not finite, at or below -100%)."""
    if p is None or not math.isfinite(p) or p <= -100.0:
        return None
    r = 1.0 + p / 100.0
    return r if positive(r) else None


def load_bis(nations):
    """{iso3: ({year: index}, {year: yoy %})} from the annual rows of the BIS long CPI (628 an index, 771 a year-on-year %)."""
    out = {}
    with zipfile.ZipFile(BIS_ZIP) as z:
        f = io.TextIOWrapper(z.open(z.namelist()[0]), encoding='utf-8-sig', newline='')
        rd = csv.reader(f)
        head = next(rd)
        col = {h: i for i, h in enumerate(head)}
        years = [(i, int(h)) for i, h in enumerate(head) if re.fullmatch(r'\d{4}', h)]
        for x in rd:
            if x[col['FREQ']] != 'A':
                continue
            iso3 = BIS_ISO3.get(x[col['REF_AREA']])
            unit = x[col['UNIT_MEASURE']]
            if iso3 not in nations or unit not in ('628', '771'):
                continue
            vals = {}
            for i, y in years:
                if i < len(x) and x[i] not in ('', 'NaN'):
                    try:
                        v = float(x[i])
                    except ValueError:
                        continue
                    if math.isfinite(v):
                        vals[y] = v
            d = out.setdefault(iso3, ({}, {}))
            d[0 if unit == '628' else 1].update(vals)
    return out


def load_clio(nations):
    """({iso3: [(start, end, {year: %})]}, notes): Clio Infra's annual % change by country row, the ccode as an iso3."""
    rs = xlsx.rows(CLIO_XLSX, 'Data')
    head = None
    ycol = {}
    out = {}
    unmapped = {}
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
        vals = {}
        for y in range(FIRST - 1, LAST + 1):
            i = ycol.get(y)
            if i is not None and i < len(r) and r[i] not in ('', None):
                try:
                    vals[y] = float(r[i])
                except ValueError:
                    pass
        if not vals:
            continue
        try:
            iso3 = ISO_NUMERIC.get(int(float(r[2])))
        except ValueError:
            iso3 = None
        if iso3 not in nations:
            unmapped[(r[2], r[3])] = len(vals)
            continue
        try:
            span = (int(float(r[4])), int(float(r[5])))
        except ValueError:
            span = (0, 9999)
        out.setdefault(iso3, []).append((span[0], span[1], vals))
    return out, unmapped


def clio_value(rows, y):
    """The % change into year y: a row whose span covers y and has it, else any row that has it (with a flag for outside)."""
    for s, e, vals in rows:
        if s <= y <= e and y in vals:
            return vals[y], True
    for s, e, vals in rows:
        if y in vals:
            return vals[y], False
    return None, True


def load_wdi(nations):
    """{iso3: {year: deflator}} from the World Bank's JSON, the missing values left out."""
    with open(WDI_DEFLATOR, encoding='utf-8') as f:
        rows = json.load(f)[1]
    out = {}
    for r in rows:
        if r['value'] is not None and r['countryiso3code'] in nations and positive(float(r['value'])):
            out.setdefault(r['countryiso3code'], {})[int(r['date'])] = float(r['value'])
    return out


def load_pwt(nations, us):
    """{iso3: {year: pl_con x xr x US CPI}}: the domestic price level in the nation's money, 1950 on."""
    it = xlsx.rows(PWT_XLSX, 'Data')
    head = next(it)
    ci, yi = head.index('countrycode'), head.index('year')
    pi, xi = head.index('pl_con'), head.index('xr')
    out = {}
    for r in it:
        if len(r) <= max(yi, pi, xi) or r[ci] not in nations or r[pi] == '' or r[xi] == '':
            continue
        y = int(r[yi])
        if not FIRST <= y <= LAST:
            continue
        lvl = float(r[pi]) * float(r[xi]) * us[y - FIRST]
        if positive(lvl):
            out.setdefault(r[ci], {})[y] = lvl
    return out


class Sources:
    """The four sources, each nation's figures by year, and the first-source ratio of a year."""

    def __init__(self, nations, us):
        self.bis = load_bis(nations)
        self.clio, self.clio_unmapped = load_clio(nations)
        self.wb = load_wdi(nations)
        self.pwt = load_pwt(nations, us)
        self.clio_outside = 0

    def has_year(self, key, iso3, y):
        """True if the source has a figure for year y (a level, or the change into y)."""
        if key == 'bis':
            idx, yoy = self.bis.get(iso3, ({}, {}))
            return y in idx or y in yoy
        if key == 'clio':
            return any(y in vals for s, e, vals in self.clio.get(iso3, ()))
        if key == 'wb':
            return y in self.wb.get(iso3, {})
        return y in self.pwt.get(iso3, {})

    def ratio(self, key, iso3, y):
        """The source's year-on-year ratio into year y, or None if it has no valid one."""
        if key == 'bis':
            idx, yoy = self.bis.get(iso3, ({}, {}))
            if y in idx and (y - 1) in idx and positive(idx[y]) and positive(idx[y - 1]):
                return idx[y] / idx[y - 1]
            if y in yoy:
                return pct_ratio(yoy[y])
            return None
        if key == 'clio':
            v, inside = clio_value(self.clio.get(iso3, ()), y)
            r = pct_ratio(v)
            return r
        d = self.wb if key == 'wb' else self.pwt
        d = d.get(iso3, {})
        if y in d and (y - 1) in d:
            r = d[y] / d[y - 1]
            return r if positive(r) else None
        return None

    def first(self, iso3, y):
        """(ratio, key) of the first source that has a valid ratio into year y, or None."""
        for key in ORDER:
            r = self.ratio(key, iso3, y)
            if positive(r):
                return r, key
        return None


def fmt(x):
    return '%.12g' % x


def build(nations, anc, src, us):
    """{iso3: {year: (index, mark, how)}}, and the per-nation stats."""
    srcr = {}                                  # {iso3: {year: (ratio, key)}} the sources' own ratios, 1901-2025
    for n in nations:
        if n == 'USA':
            continue
        srcr[n] = {}
        for y in range(FIRST + 1, LAST + 1):
            got = src.first(n, y)
            if got:
                srcr[n][y] = got
    def supplier_ratio(n, y):
        a, seen = A.anchor_in(n, y, anc), [n]          # the anchor in force in the year whose change is filled, then its anchor in that year
        while a != 'USA':
            if a in seen:
                raise SystemExit('cpi_1900: anchor cycle at %s in %d' % (n, y))
            seen.append(a)
            if y in srcr[a]:
                return srcr[a][y][0], a
            a = A.anchor_in(a, y, anc)
        return us[y - FIRST] / us[y - FIRST - 1], 'USA'
    rows = {}
    stats = {}
    for n in nations:
        if n == 'USA':
            rows[n] = {y: (us[y - FIRST], 3, 'us') for y in range(FIRST, LAST + 1)}
            continue
        own = srcr[n]
        first, last = (min(own), max(own)) if own else (None, None)
        r, how, mark = {}, {}, {}
        for y in range(FIRST + 1, LAST + 1):
            if y in own:
                r[y], how[y], mark[y] = own[y][0], own[y][1], 3
            else:
                rr, who = supplier_ratio(n, y)
                inside = first is not None and first < y < last
                r[y], how[y], mark[y] = rr, ('bridge:' if inside else 'gap:') + who, 1
        figs = [y for y in range(FIRST, LAST + 1) if any(src.has_year(k, n, y) for k in ORDER)]
        base = min(figs, key=lambda y: (abs(y - BASE_YEAR), y)) if figs else BASE_YEAR
        idx = {base: 100.0}
        for y in range(base + 1, LAST + 1):
            idx[y] = idx[y - 1] * r[y]
        for y in range(base - 1, FIRST - 1, -1):
            idx[y] = idx[y + 1] / r[y + 1]
        rows[n] = {}
        for y in range(FIRST, LAST + 1):
            yy = y if y > FIRST else FIRST + 1       # 1900 has no change into it: it takes the 1900-1901 change's mark and how
            rows[n][y] = (idx[y], mark[yy], how[yy])
        stats[n] = dict(base=base, first=first, last=last, n_src=len(own), r=r, how=how)
    return rows, stats, srcr


def write_tsv(path, nations, rows):
    head = [
        '# cpi-1900.tsv: each nation\'s price level, 1900-2025, one row for each of the 196 nations and each year. Batch EP1b, slice cpi, made by tools/history1900/cpi_1900.py on %s.' % time.strftime('%Y-%m-%d'),
        '# index: any base per nation (100 at the source year nearest 2000), positive; extend.py joins it to the world file\'s own cpi at the nation\'s first cpi year. The US rows are PriceLevel.US_CPI exactly.',
        '# mark: 3 where the year\'s change came from a source, 1 an estimate. how: the source key of the change into that year: us, bis, clio, wb, pwt, gap:ANC or bridge:ANC.',
        '#   Year 1900 has no change into it: it takes the mark and how of the 1900-1901 change, the one that fixes its level.',
        '# Sources (a year\'s ratio is the first that has both of its years, in this order; a ratio not finite and positive, or an inflation at or below -100%, is no figure):',
        '#   us   = PriceLevel.US_CPI of this game, 1900-2025 (the game\'s own series).',
        '#   bis  = Bank for International Settlements, Long series on consumer prices (WS_LONG_CPI), annual, index (628) before year-on-year % (771). https://data.bis.org . Licence: BIS terms (https://www.bis.org/terms_conditions.htm), free reuse with attribution.',
        '#   clio = Clio Infra, Inflation (de Zwart, Reinhart and Rogoff), annual % change, 1500-2015, doi:10.34894/MMUGQL on dataverse.nl, fetched 2026-12-13. Licence: CC0 1.0.',
        '#   wb   = World Bank, World Development Indicators, NY.GDP.DEFL.ZS (GDP deflator, national accounts), 1960 on, fetched 2026-12-13 (last updated 2026-11-11), https://api.worldbank.org/v2/country/all/indicator/NY.GDP.DEFL.ZS . Licence: CC BY 4.0. Never the WDI\'s CPI (LC1).',
        '#   pwt  = Penn World Table 11.0 (Feenstra, Inklaar and Timmer), pl_con x xr x the US CPI, 1950 on. Licence: CC BY 4.0. https://www.rug.nl/ggdc/productivity/pwt/',
        '# Gap rule (est., mark 1): before a nation\'s first year with a source ratio, after its last, and across any hole, the year\'s change is that of its anchor in force in the year (tools/history1900/anchors.py, by period; the anchor\'s anchor where',
        '#   the anchor has none for the year, ending at the US). how is gap:ANC (before the first or after the last source year) or bridge:ANC (inside the series), ANC the nation whose change was used.',
        '#   Relative purchasing-power parity through the moneys is the moneys slice\'s, not this file\'s.',
        'iso3\tyear\tindex\tmark\thow']
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        for h in head:
            f.write(h + '\n')
        for n in nations:
            for y in range(FIRST, LAST + 1):
                v, m, h = rows[n][y]
                f.write('%s\t%d\t%s\t%d\t%s\n' % (n, y, repr(v) if n == 'USA' else fmt(v), m, h))


def reread(path):
    out = {}
    with open(path, encoding='utf-8') as f:
        rd = csv.reader((ln for ln in f if not ln.startswith('#')), delimiter='\t')
        head = next(rd)
        for r in rd:
            out.setdefault(r[0], {})[int(r[1])] = (float(r[2]), int(r[3]), r[4])
    return out


def main():
    t0 = time.time()
    nations = list(common.NATIONS)
    anc = A.anchors(REPO)
    us = extend.us_cpi_series()
    if len(us) != LAST - FIRST + 1:
        raise SystemExit('cpi_1900: US_CPI has %d years, not %d' % (len(us), LAST - FIRST + 1))
    src = Sources(set(nations), us)
    rows, stats, srcr = build(nations, anc, src, us)
    outdir = os.path.join(REPO, 'target', 'ep1b', 'century')
    os.makedirs(outdir, exist_ok=True)
    path = os.path.join(outdir, 'cpi-1900.tsv')
    write_tsv(path, nations, rows)
    got = reread(path)
    rep = []
    def say(s=''):
        rep.append(s)
        print(s)
    problems = 0
    # 1. every nation, every year, one row, the index finite and positive
    bad = [(n, y) for n in nations for y in range(FIRST, LAST + 1) if n not in got or y not in got[n] or not positive(got[n][y][0])]
    nrows = sum(len(v) for v in got.values())
    say('CHECK rows: %d nations, %d rows (want %d), bad rows %d' % (len(got), nrows, 196 * (LAST - FIRST + 1), len(bad)))
    problems += len(bad) + (nrows != 196 * (LAST - FIRST + 1)) + (len(got) != 196)
    # 2. the US rows equal US_CPI
    usdiff = [y for y in range(FIRST, LAST + 1) if got['USA'][y][0] != us[y - FIRST]]
    say('CHECK US rows equal PriceLevel.US_CPI (%d years, 1900 %s, 2025 %s): %d differ' % (len(us), repr(us[0]), repr(us[-1]), len(usdiff)))
    problems += len(usdiff)
    # 3. counts of nations with a source year
    say('')
    say('COUNTS nations with a source figure in the year (any; and by each source, not exclusive; and by the first source in order):')
    for y in (1900, 1913, 1929, 1950, 1960):
        by = {k: [n for n in nations if n != 'USA' and src.has_year(k, n, y)] for k in ORDER}
        anyn = [n for n in nations if n != 'USA' and any(src.has_year(k, n, y) for k in ORDER)]
        first = {k: 0 for k in ORDER}
        for n in anyn:
            first[next(k for k in ORDER if src.has_year(k, n, y))] += 1
        say('  %d: any %d (+ USA) | bis %d clio %d wb %d pwt %d | first source: bis %d clio %d wb %d pwt %d'
            % (y, len(anyn), len(by['bis']), len(by['clio']), len(by['wb']), len(by['pwt']), first['bis'], first['clio'], first['wb'], first['pwt']))
        if y in (1900, 1913):
            say('      nations: ' + ' '.join(anyn))
    # series composition
    say('')
    kinds = {}
    for n in nations:
        if n == 'USA':
            continue
        for y in range(FIRST, LAST + 1):
            h = rows[n][y][2]
            kinds[h.split(':')[0]] = kinds.get(h.split(':')[0], 0) + 1
    say('ROWS by how (the 1900 row takes the 1900-1901 change\'s): ' + ' '.join('%s %d' % kv for kv in sorted(kinds.items())) + ' ; us %d' % (LAST - FIRST + 1))
    nosrc = [n for n in nations if n != 'USA' and not srcr[n]]
    say('NATIONS with no source ratio at all (every year the anchor\'s): %d: %s' % (len(nosrc), ' '.join(nosrc)))
    late = sorted(((stats[n]['first'], n) for n in nations if n != 'USA' and stats[n]['first']), reverse=True)
    say('NATIONS whose first source ratio is after 1960: %d' % sum(1 for f, n in late if f > 1960))
    holes = {n: sum(1 for y in range(FIRST + 1, LAST + 1) if rows[n][y][2].startswith('bridge')) for n in nations if n != 'USA'}
    say('NATIONS with a hole inside their source years (bridge rows): %d, %d bridge rows; worst: %s' % (
        sum(1 for v in holes.values() if v), sum(holes.values()),
        ' '.join('%s %d' % kv for kv in sorted(holes.items(), key=lambda kv: -kv[1])[:8])))
    say('CLIO: %d nations; rows with no iso3 among the 196 (name, ccode: years with data): %s' % (
        len(src.clio), '; '.join('%s %s: %d' % (k[1], k[0], v) for k, v in sorted(src.clio_unmapped.items())) or 'none'))
    outside = sum(1 for n in src.clio for y in range(FIRST, LAST + 1) if src.clio[n] and clio_value(src.clio[n], y)[0] is not None and not clio_value(src.clio[n], y)[1])
    inside_n = sum(1 for n in src.clio for y in range(FIRST, LAST + 1) if src.clio[n] and clio_value(src.clio[n], y)[0] is not None and clio_value(src.clio[n], y)[1])
    say('CLIO span rule: %d figures sit in a row whose start-end span covers the year, %d only outside it (every ccode has one row with data, which holds its whole series)' % (inside_n, outside))
    # 4. spot checks
    say('')
    say('SPOT CHECKS (index ratio over the years named, with each year\'s change and its how):')
    def ratio(n, a, b):
        return rows[n][b][0] / rows[n][a][0]
    def detail(n, a, b):
        return ' '.join('%d:x%s(%s)' % (y, ('%.4g' % (rows[n][y][0] / rows[n][y - 1][0])), rows[n][y][2]) for y in range(a, b + 1))
    spots = [
        ('Germany 1923 (hyperinflation, x1e9 or more in the year)', 'DEU', 1922, 1923, lambda r: r >= 1e9),
        ('UK 1914-1920 (about x2.5)', 'GBR', 1914, 1920, lambda r: 2.0 <= r <= 3.2),
        ('UK 1929-1933 (falls)', 'GBR', 1929, 1933, lambda r: r < 1.0),
        ('Canada 1929-1933 (falls)', 'CAN', 1929, 1933, lambda r: r < 1.0),
        ('Japan 1944-1949 (about x100)', 'JPN', 1944, 1949, lambda r: 50 <= r <= 200),
        ('France 1914-1950', 'FRA', 1914, 1950, lambda r: r > 10),
        ('Argentina 1974-1990 (x1e6 or more)', 'ARG', 1974, 1990, lambda r: r >= 1e6),
        ('Brazil 1979-1994 (very large)', 'BRA', 1979, 1994, lambda r: r >= 1e6),
    ]
    for label, n, a, b, ok in spots:
        r = ratio(n, a, b)
        say('  %s: %s %d->%d x%.6g  [%s]' % (label, n, a, b, r, 'ok' if ok(r) else 'CHECK'))
        if b - a <= 8:
            say('      ' + detail(n, a + 1, b))
        else:
            hows = sorted({rows[n][y][2] for y in range(a + 1, b + 1)})
            say('      hows: ' + ' '.join(hows))
    say('')
    say('ANCHOR CHANGES: %d nations have a later anchor period (anchors.py); the former German colonies\' changes into 1922, 1923, 1924, each with its how (1923 is the new anchor\'s, not Germany\'s x2.1e9):' % sum(1 for n in nations if len(anc[n]) > 1))
    for n in ('TZA', 'NAM', 'WSM', 'CMR', 'RWA'):
        say('  %s anchors %s: %s' % (n, A.describe(anc[n]), detail(n, 1922, 1924)))
    # 5. big changes
    big_src, big_est = [], []
    for n in nations:
        if n == 'USA':
            continue
        for y in range(FIRST + 1, LAST + 1):
            q = rows[n][y][0] / rows[n][y - 1][0]
            if q > BIG_UP or q < BIG_DOWN:
                (big_src if rows[n][y][1] == 3 else big_est).append((n, y, q, rows[n][y][2]))
    for n in ('USA',):
        for y in range(FIRST + 1, LAST + 1):
            q = rows[n][y][0] / rows[n][y - 1][0]
            if q > BIG_UP or q < BIG_DOWN:
                big_src.append((n, y, q, 'us'))
    key = lambda t: -abs(math.log(t[2]))
    big_src.sort(key=key)
    big_est.sort(key=key)
    say('')
    say('BIG CHANGES (beyond x%g or below /%.4g): %d from a source, %d from the gap rule (estimates)' % (BIG_UP, 1 / BIG_DOWN, len(big_src), len(big_est)))
    bysrc = {}
    for t in big_src:
        bysrc[t[3]] = bysrc.get(t[3], 0) + 1
    say('  by source: ' + ' '.join('%s %d' % kv for kv in sorted(bysrc.items())))
    say('  worst source changes: ' + '; '.join('%s %d x%.4g (%s)' % t for t in big_src[:12]))
    say('  worst estimates: ' + '; '.join('%s %d x%.4g (%s)' % t for t in big_est[:12]))
    ebyc = {}
    for t in big_est:
        ebyc[(t[1], t[3])] = ebyc.get((t[1], t[3]), 0) + 1
    say('  estimates by year and supplier (top): ' + '; '.join('%d %s x%d' % (k[0], k[1], v) for k, v in sorted(ebyc.items(), key=lambda kv: -kv[1])[:12]))
    say('')
    say('BIG CHANGES FROM A SOURCE, all (nation year ratio how):')
    for t in sorted(big_src, key=lambda t: (t[0], t[1])):
        say('  %s %d x%.6g %s' % t)
    say('')
    say('BIG CHANGES FROM THE GAP RULE, all (nation year ratio how):')
    for t in sorted(big_est, key=lambda t: (t[0], t[1])):
        say('  %s %d x%.6g %s' % t)
    say('')
    say('PER NATION (base year, first and last source ratio year, source ratios, estimated ratios):')
    for n in nations:
        if n == 'USA':
            continue
        s = stats[n]
        say('  %s base %d first %s last %s src %d est %d anchor %s' % (n, s['base'], s['first'], s['last'], s['n_src'], LAST - FIRST - s['n_src'], A.describe(anc[n])))
    say('')
    say('PROBLEMS %d; seconds %.1f' % (problems, time.time() - t0))
    with open(os.path.join(outdir, 'cpi-report.txt'), 'w', encoding='utf-8', newline='\n') as f:
        f.write('\n'.join(rep) + '\n')


if __name__ == '__main__':
    main()
