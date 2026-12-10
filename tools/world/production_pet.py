"""WD1's current US petroleum products from EIA's PET bulk data.

WHY: INTL's detailed product production ends in 2014, while PET reports the
base year's US refinery and blender net production. These are net-output
proxies, not gross refinery yields; missing or negative observations stay
unknown. Call through python -I and read the downloaded archive only as data.
"""
import json
import math
import os
import zipfile

import common
import production

SHORT_TON_TONNE = 0.90718474
# EIA's refinery-production definitions: asphalt 5.5, petroleum coke 5 barrels/short ton.
# https://www.eia.gov/dnav/pet/TblDefs/pet_pnp_refp_tbldef2.asp
ASPHALT_BARRELS_SHORT_TON = 5.5
COKE_BARRELS_SHORT_TON = 5.0
SOURCE = 'EIA, U.S. Energy Information Administration'


def load(sources, goods):
    """Return {good: {'USA': tonnes}} for complete base-year product baskets."""
    maps = {m['good']: m for m in production.mappings() if m['source'] == 'EIA-PET'}
    baskets = {good: m['selector'].split(',') for good, m in maps.items()}
    selected = {sid for parts in baskets.values() for sid in parts}
    if any(not sid.endswith('.A') for sid in selected):
        raise ValueError('EIA PET production mappings must select annual series')
    values = {}
    expected = {'f': 'A', 'geography': 'USA', 'units': 'Thousand Barrels',
                'source': SOURCE, 'copyright': 'None'}
    with zipfile.ZipFile(os.path.join(sources, 'eia-wd1', 'PET.zip')) as z:
        for line in z.open('PET.txt'):
            # The bulk contains many monthly/weekly series; only annual IDs can match.
            if b'.A"' not in line:
                continue
            r = json.loads(line)
            sid = r.get('series_id')
            if sid not in selected:
                continue
            for key, value in expected.items():
                if r.get(key) != value:
                    raise ValueError('unexpected EIA PET %s for %s: %r' % (key, sid, r.get(key)))
            if sid in values:
                raise ValueError('duplicate EIA PET series: ' + sid)
            values[sid] = production.number(dict(r.get('data', [])).get(str(common.BASE_YEAR)))
    result = {good: {} for good in maps}
    for good, parts in baskets.items():
        vv = [values.get(sid) for sid in parts]
        if any(value is None for value in vv):
            continue  # An incomplete naphtha basket must not become partial country output.
        conversion = maps[good]['factor']
        if conversion == 'asphalt':
            factor = 1000 * SHORT_TON_TONNE / ASPHALT_BARRELS_SHORT_TON
        elif conversion == 'coke':
            factor = 1000 * SHORT_TON_TONNE / COKE_BARRELS_SHORT_TON
        elif conversion == 'liquid':
            factor = 1000 * production.BARREL_LITRES / goods[good]['units_per_tonne']
        else:
            raise ValueError('unknown EIA PET conversion: ' + conversion)
        result[good]['USA'] = math.fsum(vv) * factor
    return result
