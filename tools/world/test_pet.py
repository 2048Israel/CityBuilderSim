"""WD1's caused PET fixtures: complete baskets, annual volumes and source units.

Run python -I tools/world/test_pet.py. The tiny provider-shaped archives contain
only test data; no network or downloaded code is used.
"""
import json
import math
import os
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import common
import production
import production_pet as pet


class PetTest(unittest.TestCase):
    def setUp(self):
        self.scratch = tempfile.TemporaryDirectory(prefix='wd1-pet-')
        os.mkdir(os.path.join(self.scratch.name, 'eia-wd1'))
        self.goods = {key: dict(units_per_tonne=1000.) for key in
                      ('NAPHTHA', 'PETROL', 'JET', 'DIESEL', 'LUBRICANTS', 'FUEL_OIL', 'BITUMEN', 'COKE')}

    def tearDown(self):
        self.scratch.cleanup()

    def row(self, sid, value, **metadata):
        r = dict(series_id=sid, f='A', geography='USA', units='Thousand Barrels',
                 source='EIA, U.S. Energy Information Administration', copyright='None',
                 data=[[str(common.BASE_YEAR), value]])
        r.update(metadata)
        return r

    def load(self, *rows):
        with zipfile.ZipFile(os.path.join(self.scratch.name, 'eia-wd1', 'PET.zip'), 'w') as z:
            z.writestr('PET.txt', '\n'.join(json.dumps(r) for r in rows))
        return pet.load(self.scratch.name, self.goods)

    def test_annual_volume_is_not_a_daily_rate_and_other_frequencies_are_ignored(self):
        out = self.load(self.row('PET.MGFRPUS1.A', 1),
                        self.row('PET.MGFRPUS1.M', 999, f='M'),
                        self.row('PET.MGFRPUS2.A', 999, units='Thousand Barrels per Day'))
        # One thousand barrels occupies 158,987.294928 litres, with no days/year factor.
        self.assertAlmostEqual(out['PETROL']['USA'], production.BARREL_LITRES)
        self.assertEqual(set(out['PETROL']), {'USA'})
        self.assertNotIn('LPG', out)

    def test_liquid_density_converts_the_same_volume_to_different_tonnes(self):
        self.goods['JET']['units_per_tonne'] = 2000
        out = self.load(self.row('PET.MGFRPUS1.A', 2), self.row('PET.MKJRPUS1.A', 2))
        self.assertAlmostEqual(out['PETROL']['USA'], 2 * out['JET']['USA'])
        self.assertAlmostEqual(out['JET']['USA'], production.BARREL_LITRES)

    def test_naphtha_adds_disjoint_feedstock_and_special_naphthas(self):
        out = self.load(self.row('PET.MNFRPUS1.A', 2), self.row('PET.MNSRPUS1.A', 3))
        self.assertAlmostEqual(out['NAPHTHA']['USA'], 5 * production.BARREL_LITRES)

    def test_naphtha_requires_both_nonnegative_base_year_components(self):
        for extra in (None, self.row('PET.MNSRPUS1.A', -1), self.row('PET.MNSRPUS1.A', None),
                      self.row('PET.MNSRPUS1.A', 3, data=[[str(common.BASE_YEAR - 1), 3]])):
            with self.subTest(extra=extra):
                rows = [self.row('PET.MNFRPUS1.A', 2)] + ([extra] if extra is not None else [])
                self.assertEqual(self.load(*rows)['NAPHTHA'], {})

    def test_asphalt_and_marketable_coke_use_short_tons_not_liquid_density(self):
        self.goods['BITUMEN']['units_per_tonne'] = .001
        self.goods['COKE']['units_per_tonne'] = 999999
        out = self.load(self.row('PET.MAPRPUS1.A', pet.ASPHALT_BARRELS_SHORT_TON),
                        self.row('PET.MCMRPUS1.A', pet.COKE_BARRELS_SHORT_TON),
                        self.row('PET.MCORPUS1.A', 6), self.row('PET.MCKRPUS1.A', 11))
        # Each selected fixture is 1,000 short tons; catalyst and total coke cannot be added.
        self.assertAlmostEqual(out['BITUMEN']['USA'], 1000 * pet.SHORT_TON_TONNE)
        self.assertAlmostEqual(out['COKE']['USA'], out['BITUMEN']['USA'])

    def test_total_or_catalyst_coke_cannot_substitute_for_missing_marketable_coke(self):
        out = self.load(self.row('PET.MCORPUS1.A', 6), self.row('PET.MCKRPUS1.A', 11))
        self.assertEqual(out['COKE'], {})

    def test_other_selected_products_are_mapped_without_world_rows(self):
        out = self.load(self.row('PET.MDIRPUS1.A', 1), self.row('PET.MLURPUS1.A', 1),
                        self.row('PET.MRERPUS1.A', 1))
        for good in ('DIESEL', 'LUBRICANTS', 'FUEL_OIL'):
            self.assertAlmostEqual(out[good]['USA'], production.BARREL_LITRES)
            self.assertNotIn('WORLD', out[good])

    def test_published_zero_is_observed(self):
        self.assertEqual(self.load(self.row('PET.MGFRPUS1.A', 0))['PETROL'], {'USA': 0.})

    def test_missing_negative_and_nonfinite_values_are_unknown(self):
        for value in (None, '', 'W', -1, math.nan, math.inf):
            with self.subTest(value=value):
                self.assertEqual(self.load(self.row('PET.MGFRPUS1.A', value))['PETROL'], {})
        self.assertEqual(self.load()['PETROL'], {})
        out = self.load(self.row('PET.MGFRPUS1.A', 1, data=[[str(common.BASE_YEAR - 1), 1]]))
        self.assertEqual(out['PETROL'], {})

    def test_selected_series_metadata_must_match_the_credited_annual_source(self):
        for key, value in (('f', 'M'), ('geography', 'CAN'), ('units', 'Thousand Barrels per Day'),
                           ('source', 'Third party'), ('copyright', 'Reserved')):
            with self.subTest(key=key):
                with self.assertRaisesRegex(ValueError, key):
                    self.load(self.row('PET.MGFRPUS1.A', 1, **{key: value}))


if __name__ == '__main__':
    print('WD1PET_TEST_PID=' + str(os.getpid()), flush=True)
    unittest.main(verbosity=2)
