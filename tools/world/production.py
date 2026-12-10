"""WD1's reported production, in tonnes, beside the nation's fallback.

WHY: BACI is trade, not production. Read only provider data (never code), through
python -I. production.tsv defines disjoint baskets and the explicit unit proxies.
Missing values remain missing, including suppressed USGS values; a published zero
is an observation. Comparisons retain the provider's own world rows separately.
"""
import calendar
import csv
import io
import json
import math
import os
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import common
import econ_trade_countries

HERE = os.path.dirname(os.path.abspath(__file__))
DOWNLOADED = '2026-12-10'
BARREL_LITRES = 158.987294928
CRUDE_BARRELS_TONNE = 7.33
SOURCE_ROWS = [
    ('source', 'faostat-production', 'FAO, FAOSTAT QCL and Forestry, 2024 production',
     'https://bulks-faostat.fao.org/production/datasets_E.json', 'CC BY 4.0; FAO database terms', DOWNLOADED),
    ('source', 'usgs-production', 'USGS, Mineral Commodity Summaries 2025, world data, 2024 estimates',
     'https://doi.org/10.5066/P13XCP3R', 'public domain (US government work)', DOWNLOADED),
    ('source', 'eia-production', 'EIA, International Energy Statistics, annual production, downloaded 2026-12-10',
     'https://www.eia.gov/opendata/bulk/INTL.zip', 'public domain (US government work)', DOWNLOADED),
    ('source', 'eia-us-production', 'EIA, US Petroleum Supply, 2024 annual refinery/blender net production, updated 2026-11-30',
     'https://www.eia.gov/opendata/bulk/PET.zip', 'public domain (US government work)', DOWNLOADED),
]


def number(value):
    """A nonnegative finite observation, or None (not zero) for suppression/missing."""
    try:
        v = float(value)
        return v if v >= 0 and math.isfinite(v) else None
    except (TypeError, ValueError):
        return None


def csv_rows(z, member):
    with z.open(member) as f:
        yield from csv.DictReader(io.TextIOWrapper(f, encoding='utf-8-sig'))


def mappings():
    with open(HERE + '/production.tsv', encoding='utf-8') as f:
        return list(csv.DictReader((r for r in f if not r.startswith('#')), delimiter='\t'))


def country_maps(sources, owners):
    with zipfile.ZipFile(sources + '/baci/BACI_HS22_V202601.zip') as z:
        text = z.read('country_codes_V202601.csv').decode('utf-8').splitlines()
    by_code, report = econ_trade_countries.build(text, owners)
    codes = {int(k): common.NATIONS[v - 1] for k, v in by_code.items() if v}
    # BACI's reporter codes are not M49: USA=842, India=699, France=251,
    # Switzerland=757. Use the geography's actual UN codes for FAO instead.
    with open(sources + '/naturalearth/ne_10m_admin_0_countries.geojson', encoding='utf-8') as f:
        features = json.load(f)['features']
    for feature in features:
        p = feature['properties']
        iso = p.get('ISO_A3_EH')
        if iso not in common.NATIONS:
            iso = owners.get(iso)
        if iso not in common.NATIONS:
            continue
        for key in ('UN_A3', 'ISO_N3_EH'):
            try:
                code = int(p.get(key, -99))
                if code > 0:
                    codes[code] = iso
            except (TypeError, ValueError):
                pass
    codes[578] = 'NOR'  # Natural Earth combines Norway/Svalbard, leaving its numeric code -99.
    codes[158] = 'TWN'  # FAO M49; BACI calls Taiwan Other Asia, nes (490).
    names = {r[2].strip(): r[4] for r in report if r[4] != '-'}
    names.update({'United States': 'USA', 'United States (includes Puerto Rico)': 'USA',
                  'Korea, Republic of': 'KOR', 'Korea, North': 'PRK', 'Korea, South': 'KOR',
                  'Congo (Kinshasa)': 'COD', 'Congo, Democratic Republic of the': 'COD',
                  'Congo (Brazzaville)': 'COG', 'Burma': 'MMR', 'Vietnam': 'VNM',
                  'Russia': 'RUS', 'Iran': 'IRN', 'Laos': 'LAO', 'Turkey': 'TUR',
                  'Tanzania': 'TZA', 'Bolivia': 'BOL', 'Venezuela': 'VEN', 'Taiwan': 'TWN'})
    return codes, names


def fao(sources, domain, maps, codes, goods):
    """2024 country baskets and independent world baskets; never sum a parent and its children."""
    path = sources + '/faostat-wd1/' + domain + '.zip'
    out = {}
    unknown = set()
    selected = {m['good']: m['selector'].split(',') for m in maps if m['source'] == domain}
    parts = {p for pp in selected.values() for p in pp}
    with zipfile.ZipFile(path) as z:
        member = next(n for n in z.namelist() if '(Normalized).csv' in n)
        for r in csv_rows(z, member):
            if r['Year'] != str(common.BASE_YEAR) or r['Element'] != 'Production' or r['Item Code'] not in parts:
                continue
            # FAO China 159 is the aggregate of mainland/Taiwan/Hong Kong/Macao.
            # Only the four separate country rows belong in the 196-nation sum.
            code = int(r['Area Code (M49)'].lstrip("'"))
            if code == 159:
                continue
            n = 'WORLD' if r['Area'] == 'World' else codes.get(code)
            if n is None:
                continue
            key = n, r['Item Code']
            if r.get('Flag') == 'M':
                continue  # FAO: data cannot exist; not a reported zero or an unknown cell.
            v = number(r['Value'])
            if v is None or r.get('Flag') in ('O', 'Q'):
                unknown.add(key)  # One unknown territory also makes its sovereign basket unknown.
                continue
            assert r['Unit'] in ('t', 'm3'), (domain, r['Item'], r['Unit'])
            old, unit = out.get(key, (0, r['Unit']))
            assert unit == r['Unit'], ('mixed FAO units', key)
            out[key] = (old + v, unit)  # disjoint territories mapped to one sovereign add, never overwrite
    result = {}
    for g, pp in selected.items():
        result[g] = {}
        for n in set(n for n, _ in out):
            present = [p for p in pp if (n, p) in out]
            if not present or any((n, p) in unknown for p in pp):
                continue
            if n == 'WORLD' and len(present) != len(pp):
                continue  # World remains an independent complete basket, never a country subtotal.
            # A country need not grow every crop: retain its reported selected components.
            result[g][n] = math.fsum(out[n, p][0] / goods[g]['units_per_tonne']
                                    if out[n, p][1] == 'm3' else out[n, p][0] for p in present)
    return result


def usgs(sources, maps, names):
    selected = {m['selector']: m for m in maps if m['source'] == 'USGS'}
    result = {m['good']: {} for m in selected.values()}
    with zipfile.ZipFile(sources + '/usgs-wd1/World_Data_Release_MCS_2025.zip') as z:
        for r in csv_rows(z, 'MCS2025_World_Data.csv'):
            key = r['COMMODITY'].strip() + '|' + r['TYPE'].strip()
            if key not in selected:
                continue
            m = selected[key]
            country = r['COUNTRY'].strip().replace('\xa0', ' ')
            n = 'WORLD' if country.startswith('World total') else names.get(country)
            if n is None and ' (' in country:
                n = names.get(country.split(' (')[0])
            if n is None:
                assert country.lower().startswith('other countries'), ('unmapped USGS country', country)
                continue
            v = number(r['PROD_EST_ 2024'])
            if v is None:
                continue
            units = {'metric tons': 1, 'thousand metric tons': 1000, 'million metric tons': 1000000}
            result[m['good']][n] = v * units[r['UNIT_MEAS']] * float(m['factor'])
    return result


def eia(sources, maps, goods):
    selected = {m['good']: m for m in maps if m['source'] == 'EIA'}
    selectors = {s for m in selected.values() for s in m['selector'].split(',')}
    series = {}
    with zipfile.ZipFile(sources + '/eia-wd1/INTL.zip') as z:
        for line in z.open('INTL.txt'):
            r = json.loads(line)
            sid = r.get('series_id', '')
            if not sid.endswith('.A') or not sid.startswith('INTL.'):
                continue
            fields = sid[5:-2].split('-')
            if len(fields) != 4:
                continue
            product, activity, place, unit = fields
            selector = '-'.join((product, activity, unit))
            n = r.get('geography')
            n = 'WORLD' if n == 'WLD' else n
            if selector not in selectors or n not in set(common.NATIONS + ['WORLD']):
                continue
            series[selector, n] = {int(y): number(v) for y, v in r['data'] if len(y) == 4 and int(y) <= common.BASE_YEAR}
    result, years = {}, {}
    for g, m in selected.items():
        pp = m['selector'].split(',')
        # Every used country observation is the base year. A missing world
        # aggregate is no reason to throw away a country's available figure.
        world_years = set.intersection(*(set(y for y, v in series.get((p, 'WORLD'), {}).items() if v is not None) for p in pp))
        y = common.BASE_YEAR
        result[g] = {}
        for n in common.NATIONS + ['WORLD']:
            vv = [series.get((p, n), {}).get(y) for p in pp]
            if any(v is None for v in vv):
                continue
            v = vv[0] - vv[1] if m['factor'] == 'difference' else vv[0]
            assert v >= -1e-6, ('negative EIA difference', g, n, y, vv)
            factor = 1000.0
            if m['factor'] == 'barrels':
                days = 366 if calendar.isleap(y) else 365
                factor = 1000 * days / CRUDE_BARRELS_TONNE if g == 'CRUDE' else 1000 * days * BARREL_LITRES / goods[g]['units_per_tonne']
            result[g][n] = max(0, v) * factor
        years[g] = y if result[g] else max(world_years, default=y)
    return result, years


def load(sources, owners, goods):
    """{good: {iso3/WORLD: tonnes}}, and the source/mapping rows with exact vintages."""
    maps = mappings()
    codes, names = country_maps(sources, owners)
    out = {}
    for domain in ('QCL', 'FO'):
        out.update(fao(sources, domain, maps, codes, goods))
    out.update(usgs(sources, maps, names))
    energy, years = eia(sources, maps, goods)
    out.update(energy)
    import production_pet
    for good, countries in production_pet.load(sources, goods).items():
        out.setdefault(good, {}).update(countries)
    for m in maps:
        m['year'] = years.get(m['good'], common.BASE_YEAR) if m['source'] == 'EIA' else common.BASE_YEAR
    return out, maps


def audit(path, goods, results, reported, maps):
    """Compare file tonnes, covered-source tonnes and independent world figures; never hide an exception."""
    bygood = {m['good']: m for m in maps}
    with open(path, 'w', encoding='utf-8', newline='') as f:
        w = csv.writer(f, delimiter='\t', lineterminator='\n')
        w.writerow(('good', 'source', 'year', 'covered_nations', 'source_world_tonnes', 'mapped_source_tonnes',
                    'file_world_tonnes', 'relative_difference', 'rounding_relative', 'within_rounding',
                    'zero_domestic', 'zero_domestic_producers', 'zero_domestic_nonproducers', 'zero_domestic_missing', 'reason'))
        for r in results:
            g = goods[r['gi']]['key']
            m = bygood.get(g)
            observed = reported.get(g, {})
            world = observed.get('WORLD')
            model = math.fsum(r['make'][j] * 1000 / r['seller_value'][j] for j in range(1, len(common.NATIONS) + 1))
            covered = sum(n in observed for n in common.NATIONS)
            source_sum = math.fsum(v for n, v in observed.items() if n != 'WORLD')
            delta = model / world - 1 if world else None
            rounding = 0.005 if m and m['source'] == 'USGS' else 1e-6
            reasons = []
            if covered < len(common.NATIONS):
                reasons.append('%d nations use GDP/trade fallback' % (len(common.NATIONS) - covered))
                if world and covered:
                    reasons.append('fallback domestic weights share the source-world residual after observed output and retained exports')
            if r['scope_gaps']:
                reasons.append('trade/source scope gap for positive producers; estimated domestic floor retained in ' + ','.join(sorted(r['scope_gaps'])))
            if r['reexports']:
                reasons.append('observed nonproducer exports (re-export candidates, not positive-producer scope gaps); no domestic production invented in ' + ','.join(sorted(r['reexports'])))
            if world and abs(source_sum / world - 1) > rounding:
                reasons.append('source countries incomplete or outside 196; world aggregate retained independently')
            if m:
                reasons.append(m['note'])
            else:
                reasons.append('no suitable production series for this good; GDP/trade fallback')
            if m and m['source'] == 'EIA' and m['year'] < common.BASE_YEAR:
                reasons.append('latest world observation is stale; base-year production unavailable, fallback retained')
            zero = [common.NATIONS[j - 1] for j in range(1, len(common.NATIONS) + 1) if r['dom'][j] == 0]
            zero_positive = sum(observed.get(n, 0) > 0 for n in zero)
            zero_nonproducer = sum(n in observed and observed[n] == 0 for n in zero)
            w.writerow((g, m['source'] if m else 'fallback', m['year'] if m else '-', covered,
                        world if world is not None else '-', source_sum, model, delta if delta is not None else '-',
                        rounding, abs(delta) <= rounding if delta is not None else 'no world observation',
                        len(zero), zero_positive, zero_nonproducer, len(zero) - zero_positive - zero_nonproducer, '; '.join(reasons)))
