"""The anchor of each of the 196 nations, by period: the nation whose prices its own follow where no source has its own.

WHY: the price level of 1900-2025 (cpi_1900.py) is chained from sources that begin late for most nations; the study's gap rule
(docs/studies/spec-1900-start.md section 3.4) has a place that has no figure of its own follow its anchor's year-on-year
change. The first anchor, from 1900, is the power that held the place on 1900-01-01, today's nation that stands for it; a
nation that ruled itself in 1900 follows the United States (the world's one price level from 1900 here is the game's own
US_CPI); the United States has no anchor. The ruler changes: CHANGES lists the later periods (the Treaty of Versailles and its
mandates, the Ottoman partition, the end of Austria-Hungary, the Russian Empire's border states, Korea), so that Germany's 1923
does not reach Tanzania. A nation's anchor is a list of periods [(from_year, anchor iso3 or None, why)], the first from 1900;
anchor_in(iso3, year) is the one in force, the change into a year y following anchor_in(iso3, y).

Reads docs/studies/1900-start/nations-1900.csv, its columns iso3, status_1900 and ruler_1900 and no other: the file's source
column cites the Correlates of War list, which this game may not use (LC1), so nothing here reads or cites it.

Run: python -I tools/history1900/anchors.py </dev/null   writes target/ep1b/century/anchors-1900.tsv, prints each change applied or skipped
"""
import csv
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.normpath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, os.path.join(REPO, 'tools', 'world'))
import common      # noqa: E402  (tools/world, read only)

CSV = os.path.join('docs', 'studies', '1900-start', 'nations-1900.csv')

# The ruler_1900 values that are not one of the 196 nations' iso3 codes, and today's nation each stands for. One comment each.
RULER_NAMES = {
    'Ottoman Empire': 'TUR',                        # the continuing nation of the Ottoman Empire (study 5.1, rule 3)
    'RUS (Russian Empire)': 'RUS',                  # the Russian Empire stands as Russia (study 5.1, rule 3)
    'CHN (Qing China)': 'CHN',                      # Qing China stands as China (study 5.1, rule 3); Mongolia's ruler too
    'Austria-Hungary': 'AUT',                       # no continuing nation: Austria stands for it, Vienna was its capital (study 5.1, rule 3)
    'SWE (Sweden-Norway)': 'SWE',                   # Sweden-Norway stands as Sweden (study 5.1, rule 3); Norway's ruler
    'Korean Empire (KOR and PRK)': 'KOR',           # the Korean Empire stands as South Korea for both Koreas (study 5.1, rule 3)
    'BEL (Leopold II personally)': 'BEL',           # the Congo Free State was Leopold II's, and the franc was Belgium's (study 5.1, rule 4)
    'DEU (Zanzibar: GBR)': 'DEU',                   # German East Africa, the mainland that is most of Tanzania; only Zanzibar was British
    'South African Republic (Transvaal)': 'ZAF',    # Swaziland under the Transvaal's 1894 convention: the Transvaal is today's South Africa
    'GBR (Cape, Natal); Boer republics': 'GBR',     # South Africa: the Cape and Natal, sterling colonies, held most of its people; the Boer republics came after the war
    'DEU+GBR': 'GBR',                               # Papua New Guinea: German New Guinea went to Australia in 1914 and both halves ran on sterling-area money; Germany's 1923 must not carry
    'DEU+RUS+Austria-Hungary': 'RUS',               # Poland: partitioned three ways, the Russian partition (Congress Poland) the largest
    'GBR+FRA': 'GBR',                               # Vanuatu: the Anglo-French condominium, the first-named power
    'GBR+Ottoman Empire': 'GBR',                    # Yemen: Aden and its protectorates were British (the status is colony), the first-named power
    'ITA+GBR': 'ITA',                               # Somalia: Italian Somaliland and Benadir in the south, the first-named power
}

SELF_WORDS = ('', 'independent')

# The changes of ruler after 1900: (nations, from_year, new anchor, was, why). A row applies to a nation only where its anchor in
# from_year is `was` (the rows are taken in the order of their year, then of this list); the change into from_year is the first
# the new anchor supplies. Facts: the Treaty of Versailles (1919) and the mandates it set, the Ottoman partition (1918-1920), the
# end of Austria-Hungary (1918), the Russian Empire's border states, Korea's annexation, Mongolia's revolution.
CHANGES = [
    ('TZA', 1919, 'GBR', 'DEU', 'Tanganyika, British occupation 1916-17, League mandate'),
    ('RWA BDI', 1919, 'BEL', 'DEU', 'Ruanda-Urundi, Belgian occupation 1916, mandate'),
    ('CMR TGO', 1919, 'FRA', 'DEU', 'French Cameroun and French Togoland, mandates (today\'s states are their French parts)'),
    ('NAM', 1919, 'ZAF', 'DEU', 'South West Africa, South African occupation 1915, mandate'),
    ('WSM', 1919, 'NZL', 'DEU', 'Western Samoa, New Zealand occupation 1914, mandate'),
    ('NRU', 1919, 'AUS', 'DEU', 'Nauru, mandate administered by Australia'),
    ('PNG', 1919, 'AUS', 'DEU', 'New Guinea, Australian mandate (only where the 1900 anchor is DEU)'),
    ('FSM MHL PLW', 1919, 'JPN', 'DEU', 'South Seas Mandate (Japanese occupation 1914)'),
    ('FSM MHL PLW', 1945, 'USA', 'JPN', 'US occupation, Trust Territory of the Pacific Islands from 1947'),
    ('IRQ JOR ISR PSE', 1918, 'GBR', 'TUR', 'British occupation, mandates of Mesopotamia and Palestine'),
    ('SYR LBN', 1920, 'FRA', 'TUR', 'French mandate for Syria and Lebanon'),
    ('SAU YEM', 1918, 'USA', 'TUR', 'Ottoman rule ended (Hejaz 1916, Yemen 1918); independent kingdoms, the default anchor'),
    ('LBY', 1912, 'ITA', 'TUR', 'Italian conquest (Treaty of Ouchy, 1912)'),
    ('LBY', 1943, 'GBR', 'ITA', 'British military administration, independent 1951 on sterling'),
    ('ALB', 1913, 'ITA', 'TUR', 'independent 1912; its money from 1926 issued by an Italian-backed bank (USA is the default if Italy is not wanted)'),
    ('MKD KOS', 1913, 'SRB', 'TUR', 'Treaty of Bucharest 1913: to Serbia'),
    ('HUN CZE POL UKR ROU', 1919, 'USA', 'AUT', 'Austria-Hungary dissolved 1918; independent states with moneys of their own (only where the anchor is AUT)'),
    ('SVK', 1919, 'CZE', 'AUT', 'Czechoslovakia'),
    ('SVN HRV BIH', 1919, 'SRB', 'AUT', 'Kingdom of Serbs, Croats and Slovenes'),
    ('FIN EST LVA LTU POL', 1918, 'USA', 'RUS', 'independent from the Russian Empire (only where the anchor is RUS)'),
    ('EST LVA LTU', 1940, 'RUS', 'USA', 'Soviet annexation'),
    ('KOR PRK', 1910, 'JPN', 'KOR', 'Japanese annexation (the Korean Empire itself, KOR, counts as was KOR; PRK follows KOR)'),
    ('KOR', 1945, 'USA', 'JPN', 'US military government, then the Republic of Korea'),
    ('PRK', 1945, 'RUS', 'JPN', 'Soviet occupation, then the DPRK'),
    ('MNG', 1921, 'RUS', 'CHN', 'Mongolian revolution of 1921, Soviet sphere'),
    # EP1b's own review of the slice's list (2026-12-13):
    ('ERI', 1941, 'GBR', 'ITA', 'British military administration from the 1941 campaign (federated with Ethiopia 1952)'),
    ('SOM', 1941, 'GBR', 'ITA', 'British military administration from 1941 (Italian trusteeship 1950-1960)'),
    ('PNG', 1906, 'AUS', 'GBR', 'British New Guinea became the Australian Territory of Papua (Papua Act 1905, in force 1906)'),
    ('LUX', 1921, 'BEL', 'DEU', 'the Belgium-Luxembourg Economic Union (treaty of 1921): the Luxembourg franc at par with the Belgian'),
    ('LIE', 1920, 'CHE', 'AUT', 'the Swiss franc replaced the Austrian krone in 1920 (customs treaty with Switzerland 1923)'),
]

# Self-ruled in 1900 but inside another state's money and customs: the first period anchors on that state instead of the United
# States (a later CHANGES row may move it). Their own prices are their neighbour's; their money is its money or at par with it.
UNIONS_1900 = {
    'LUX': ('DEU', 'in the German customs union (Zollverein) on the mark in 1900'),
    'LIE': ('AUT', 'in the Austrian customs area on the krone in 1900'),
    'MCO': ('FRA', 'on the French franc, inside the French customs area'),
    'SMR': ('ITA', 'on the Italian lira, inside the Italian customs area'),
    'AND': ('FRA', 'on the French franc and the Spanish peseta; France, the first-named co-prince'),
}
FIRST_YEAR, LAST_YEAR = 1900, 2025


def read_rows(repo):
    """[(iso3, status_1900, ruler_1900)] in the file's order: the three columns this module uses."""
    rows = []
    with open(os.path.join(repo, CSV), encoding='utf-8', newline='') as f:
        rd = csv.reader(ln for ln in f if not ln.startswith('#'))
        head = next(rd)
        c = {h: i for i, h in enumerate(head)}
        for r in rd:
            rows.append((r[c['iso3']], r[c['status_1900']], r[c['ruler_1900']]))
    return rows


def stands_for(ruler, nations):
    """The nation a ruler_1900 value stands for, '' if the ruler is nothing (empty or independent), None if unmapped."""
    if ruler in SELF_WORDS:
        return ''
    if ruler in nations:
        return ruler
    return RULER_NAMES.get(ruler)


def in_force(periods, year):
    """The anchor of a period list [(from_year, anchor, why)] in a year: the last period that began by then (the first before 1900)."""
    a = periods[0][1]
    for frm, x, why in periods:
        if frm <= year:
            a = x
    return a


def anchors(repo=REPO, log=None):
    """{iso3: [(from_year, anchor iso3 or None, why)]} for the 196 nations, the first period from 1900; USA has no anchor.

    Stops with the unmapped rulers if there are any. Appends a line to log (a list) for each CHANGES row applied or skipped, nation by nation."""
    nations = set(common.NATIONS)
    rows = read_rows(repo)
    if [r[0] for r in rows] != list(common.NATIONS):
        raise SystemExit('anchors: the file\'s nations are not the 196 of tools/world/common.py in order')
    unmapped = sorted({r[2] for r in rows if stands_for(r[2], nations) is None})
    if unmapped:
        print('anchors: ruler_1900 values with no mapping (add them to RULER_NAMES, with a comment):')
        for u in unmapped:
            print('  ' + repr(u))
        raise SystemExit(1)
    out = {}
    self_ruled = set()                                # the nations that were the state their ruler_1900 names
    for iso3, status, ruler in rows:
        kind = status.split(' (')[0]
        stand = stands_for(ruler, nations)
        if iso3 == 'USA':
            out[iso3] = [(FIRST_YEAR, None, 'the United States: the one price level, US_CPI, has no anchor')]
        elif (stand == '' or stand == iso3) and iso3 in UNIONS_1900:
            out[iso3] = [(FIRST_YEAR, UNIONS_1900[iso3][0], 'ruled itself in 1900 (%s) but %s' % (kind, UNIONS_1900[iso3][1]))]
        elif stand == '' or stand == iso3:
            out[iso3] = [(FIRST_YEAR, 'USA', 'ruled itself in 1900 (%s; ruler_1900 %r): follows the United States' % (kind, ruler))]
            if stand == iso3:
                self_ruled.add(iso3)
        elif stand == 'USA':
            out[iso3] = [(FIRST_YEAR, 'USA', '%s of the United States in 1900 (ruler_1900 %r)' % (kind, ruler))]
        else:
            out[iso3] = [(FIRST_YEAR, stand, '%s under %s in 1900 (ruler_1900 %r)' % (kind, stand, ruler))]
    if log is None:
        log = []
    order = sorted(range(len(CHANGES)), key=lambda i: (CHANGES[i][1], i))
    for i in order:
        names, year, new, was, why = CHANGES[i]
        row = '%s %d %s (was %s)' % (names, year, new, was)
        for n in names.split():
            if n not in out:
                log.append('SKIP  %s %d -> %s: %s is not among the 196 nations' % (n, year, new, n))
                continue
            now = in_force(out[n], year)
            own = was == n and n in self_ruled and len(out[n]) == 1       # the Korean Empire: KOR's was is KOR itself
            if now != was and not own:
                log.append('SKIP  %s %d -> %s: its anchor in %d is %s, not %s; keeps %s' % (n, year, new, year, now, was, now))
                continue
            if year <= out[n][-1][0]:
                raise SystemExit('anchors: %s has a period from %d at or after the change of row %s' % (n, out[n][-1][0], row))
            out[n].append((year, new, '%s (was %s)' % (why, was)))
            log.append('APPLY %s %d -> %s: was %s%s' % (n, year, new, now, ' (the state itself, ruled itself in 1900)' if own else ''))
    for y in range(FIRST_YEAR, LAST_YEAR + 1):        # every chain must end at the United States in every year, never loop
        for iso3 in out:
            seen, x = [], iso3
            while in_force(out[x], y) is not None:
                seen.append(x)
                x = in_force(out[x], y)
                if x in seen:
                    raise SystemExit('anchors: a cycle through %s in %d' % (' '.join(seen), y))
            if x != 'USA':
                raise SystemExit('anchors: the chain of %s in %d ends at %s, not USA' % (iso3, y, x))
    return out


_CACHE = {}


def anchor_in(iso3, year, anc=None):
    """The anchor of iso3 in force in year (None for USA); anc is anchors()'s result, read once from the repository if not given."""
    if anc is None:
        if 'anc' not in _CACHE:
            _CACHE['anc'] = anchors(REPO)
        anc = _CACHE['anc']
    return in_force(anc[iso3], year)


def chain(anc, iso3, year):
    """iso3, its anchor in year, its anchor's anchor in year ... USA."""
    out = [iso3]
    while in_force(anc[out[-1]], year) is not None:
        out.append(in_force(anc[out[-1]], year))
    return out


def describe(periods):
    """A nation's periods as 'ANC' or 'ANC 1919:ANC 1945:ANC' in one word."""
    return periods[0][1] and ' '.join([periods[0][1] or '-'] + ['%d:%s' % (f, a) for f, a, w in periods[1:]]) or '-'


def main():
    repo = sys.argv[1] if len(sys.argv) > 1 else REPO
    log = []
    anc = anchors(repo, log)
    outdir = os.path.join(repo, 'target', 'ep1b', 'century')
    os.makedirs(outdir, exist_ok=True)
    path = os.path.join(outdir, 'anchors-1900.tsv')
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        f.write('# anchors-1900.tsv: the nation whose year-on-year price change each of the 196 follows where no source has its own (cpi_1900.py), by period.\n')
        f.write('# One row per period of a nation: from is the first year whose change into it the anchor supplies (1900 for the first). The first period is from ruler_1900 and status_1900\n')
        f.write('# in docs/studies/1900-start/nations-1900.csv alone (a nation that ruled itself in 1900 follows USA; USA has none, anchor empty); the later ones are CHANGES in anchors.py.\n')
        f.write('iso3\tfrom\tanchor\twhy\n')
        for iso3 in common.NATIONS:
            for frm, a, why in anc[iso3]:
                f.write('%s\t%d\t%s\t%s\n' % (iso3, frm, a or '', why))
    for ln in log:
        print(ln)
    n_self = sum(1 for v in anc.values() if v[0][1] == 'USA')
    applied = sum(1 for ln in log if ln.startswith('APPLY'))
    print('anchors: %d nations, in 1900 %d on USA, %d on another nation, 1 without; %d changes applied, %d skipped; %d period rows; wrote %s'
          % (len(anc), n_self, len(anc) - n_self - 1, applied, len(log) - applied, sum(len(v) for v in anc.values()), path))


if __name__ == '__main__':
    main()
