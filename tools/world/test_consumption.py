"""LC3-L: consumption prices displace export-sensitive GDP prices without losing the monetary exceptions.

Run with python -I tools/world/test_consumption.py; the fixtures use no downloads and write no world files.
"""
import math
import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import common
import econ_paths_cpi as cpi
import econ_paths_gdp as gdp


class ConsumptionTest(unittest.TestCase):
    def setUp(self):
        self.gdp = {n: {y: 100 * 1.04 ** (y - 2015) for y in cpi.YEARS} for n in common.NATIONS}
        self.series = {k: {n: ({y: 100.0 for y in cpi.YEARS}, {y: 3 for y in cpi.YEARS})
                           for n in common.NATIONS} for k in ('kd', 'cd')}
        self.rates = {n: [1.0] * len(cpi.YEARS) for n in common.NATIONS}
        self.us = [100 * 1.02 ** (y - 2015) for y in cpi.YEARS]
        self.notes = list(gdp.FILLS)

    def tearDown(self):
        gdp.FILLS[:] = self.notes

    def build(self, consumption):
        return cpi.build_cpi(self.gdp, self.series, self.rates, self.us, consumption)

    def test_only_positive_finite_common_years(self):
        current = {'CAN': {1999: 100, 2000: 200, 2001: 0, 2002: 100, 2003: math.inf,
                           2004: 100, 2005: 100, 2006: -10, 2007: 100, 2008: math.nan}}
        constant = {'CAN': {1999: 100, 2000: 100, 2001: 100, 2002: 0, 2003: 100,
                            2004: math.inf, 2006: 100, 2007: -10, 2008: 100}, 'USA': {2000: 100}}
        self.assertEqual(cpi.consumption_deflator(current, constant), {'CAN': {2000: 2.0}})

    def test_consumption_path_replaces_gdp_path(self):
        current = {'CAN': {y: 100 * 1.01 ** (y - 2015) for y in cpi.YEARS}}
        constant = {'CAN': dict.fromkeys(cpi.YEARS, 100.0)}
        values, marks = self.build(cpi.consumption_deflator(current, constant))['CAN']
        self.assertAlmostEqual(values[-1], 100 * 1.01 ** 10)
        self.assertNotAlmostEqual(values[-1], self.gdp['CAN'][2025])
        self.assertEqual(marks, [3] * len(cpi.YEARS))

    def test_gdp_fallback_inside_gap_keeps_its_shape_and_estimate_mark(self):
        self.gdp['CAN'].update({2015: 100.0, 2016: 145.0, 2017: 121.0})
        values, marks = self.build({'CAN': {2015: 1.0, 2017: 1.21}})['CAN']
        at = 2016 - common.FIRST_YEAR
        self.assertAlmostEqual(values[at], 145.0)
        self.assertEqual(marks[at], 1)
        self.assertEqual((values[at - 1], marks[at - 1]), (100.0, 3))
        self.assertEqual((values[at + 1], marks[at + 1]), (121.0, 3))

    def test_gap_alignment_is_independent_of_source_base_levels(self):
        first = self.build({'CAN': {2010: 0.9, 2020: 1.1}})['CAN']
        self.gdp['CAN'] = {y: v * 17 for y, v in self.gdp['CAN'].items()}
        second = self.build({'CAN': {2010: 90.0, 2020: 110.0}})['CAN']
        for a, b in zip(first[0], second[0]):
            self.assertAlmostEqual(a, b)
        self.assertEqual(first[1], second[1])

    def test_no_consumption_uses_estimated_gdp_path(self):
        values, marks = self.build({})['CAN']
        self.assertAlmostEqual(values[-1], 100 * 1.04 ** 10)
        self.assertEqual(marks, [1] * len(cpi.YEARS))

    def test_no_consumption_or_published_gdp_uses_own_money_growth(self):
        self.gdp['CAN'] = {}
        self.series['cd']['CAN'][0].update({y: 100 * 1.03 ** (y - 2015) for y in cpi.YEARS})
        values, marks = self.build({})['CAN']
        self.assertAlmostEqual(values[-1], 100 * 1.03 ** 10)
        self.assertEqual(marks, [1] * len(cpi.YEARS))

    def test_usa_bls_and_issuer_bypass_consumption(self):
        wrong = dict.fromkeys(cpi.YEARS, 9.0)
        result = self.build({'USA': wrong, 'TLS': wrong})
        for a, b in zip(result['USA'][0], self.us):
            self.assertAlmostEqual(a, b)
        self.assertEqual(result['USA'][1], [3] * len(cpi.YEARS))
        for a, b in zip(result['TLS'][0], self.us):
            self.assertAlmostEqual(a, b)
        self.assertEqual(result['TLS'][1], [1] * len(cpi.YEARS))

    def test_not_own_money_years_stay_estimated(self):
        consumption = {n: {y: 1.01 ** (y - 2015) for y in cpi.YEARS} for n in cpi.NOT_OWN_MONEY}
        result = self.build(consumption)
        for n, (first, last) in cpi.NOT_OWN_MONEY.items():
            values, marks = result[n]
            for y in range(first, last + 1):
                self.assertEqual(marks[y - common.FIRST_YEAR], 1, (n, y))
            a, b = 2000 - common.FIRST_YEAR, 2008 - common.FIRST_YEAR
            if n == 'ZWE':
                self.assertAlmostEqual(values[b] / values[a], 1.0)
            if n == 'LBR':
                self.assertEqual(values, [100.0] * len(cpi.YEARS))
            if n == 'CUB':
                self.assertAlmostEqual(values[-1] / values[2021 - common.FIRST_YEAR], 1.0)


if __name__ == '__main__':
    unittest.main(verbosity=2)
