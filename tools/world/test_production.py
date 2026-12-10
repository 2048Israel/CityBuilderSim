"""WD1's caused fixtures: reported makers, missing observations, source units and world totals.

Run python -I tools/world/test_production.py. Tiny provider-shaped archives are
scratch data, read through the production readers; no external downloads needed.
"""
import csv
import io
import json
import math
import os
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import common
import econ_trade as trade
import production


class ProductionTest(unittest.TestCase):
    def setUp(self):
        self.scratch = tempfile.TemporaryDirectory(prefix='wd1-production-')
        self.root = self.scratch.name
        self.old_cold = trade.COLD
        trade.COLD = False
        self.good = dict(key='GRAINS', traded_share=.2, elasticity=8, units_per_tonne=1000, number='1')
        self.kept = [(1, 2, 10.0, 10.0), (2, 1, 10.0, 5.0)]
        self.gdp = [0.] + [1.] * trade.N
        self.km = [0.] * (trade.N * trade.N)

    def tearDown(self):
        trade.COLD = self.old_cold
        self.scratch.cleanup()

    def solve(self, output=None):
        return trade.solve_good(self.good, self.kept, self.gdp, self.km, self.km, output)

    def test_reported_makers_replace_gdp_and_conserve_money_and_tonnes(self):
        output = {common.NATIONS[0]: 10000., common.NATIONS[1]: 20000.}
        r = self.solve(output)
        for j in (1, 2):
            self.assertAlmostEqual(r['make'][j] * 1000 / r['seller_value'][j], output[common.NATIONS[j - 1]])
        self.assertAlmostEqual(sum(r['make']), sum(r['use']))
        self.assertEqual([(p[0], p[1], p[2], p[3]) for p in r['pairs'] if p[0] != p[1]], self.kept)
        self.assertEqual(r['adjustments'], {})

    def test_missing_source_keeps_fallback_and_zero_is_not_missing(self):
        baseline = self.solve()
        r = self.solve({common.NATIONS[0]: 0.})
        self.assertEqual(r['make'][2:], baseline['make'][2:])
        self.assertIn(common.NATIONS[0], r['adjustments'])
        self.assertGreater(r['make'][1], 0)  # reexports/floor cannot be erased to force agreement

    def test_world_total_bounds_missing_country_fallback_without_changing_observations(self):
        output = {common.NATIONS[0]: 10000., 'WORLD': 30000.}
        r = self.solve(output)
        tonnes = sum(r['make'][j] * 1000 / r['seller_value'][j] for j in range(1, trade.N + 1))
        self.assertAlmostEqual(tonnes, output['WORLD'])
        self.assertAlmostEqual(r['make'][1] * 1000 / r['seller_value'][1], output[common.NATIONS[0]])

    def test_observed_nonproducer_can_import_without_an_invented_own_pair(self):
        self.kept = [(2, 1, 10., 5.)]
        r = self.solve({common.NATIONS[0]: 0.})
        self.assertEqual(r['make'][1], 0.)
        self.assertEqual(r['use'][1], 10.)
        self.assertFalse(any(p[0] == p[1] == 1 for p in r['pairs']))

    def test_source_basket_smaller_than_exports_keeps_a_producers_domestic_floor(self):
        n = common.NATIONS[0]
        r = self.solve({n: 1., 'WORLD': 100.})
        self.assertGreater(r['dom'][1], 0.)
        self.assertAlmostEqual(r['dom'][1], trade.DOMESTIC_FLOOR * 10.)
        self.assertIn(n, r['scope_gaps'])
        self.assertNotIn(n, r['reexports'])
        self.assertAlmostEqual(sum(r['make']), sum(r['use']))
        self.assertEqual([(p[0], p[1], p[2], p[3]) for p in r['pairs'] if p[0] != p[1]], self.kept)
        zero = self.solve({n: 0.})
        self.assertEqual(zero['dom'][1], 0.)
        self.assertNotIn(n, zero['scope_gaps'])
        self.assertIn(n, zero['reexports'])

    def test_audit_names_scope_and_reexport_separately_and_counts_zero_producers(self):
        r = self.solve({common.NATIONS[0]: 1., common.NATIONS[1]: 0.})
        r['gi'] = 0
        path = self.root + '/audit.tsv'
        production.audit(path, [self.good], [r], {'GRAINS': {common.NATIONS[0]: 1., common.NATIONS[1]: 0.}}, [])
        with open(path, encoding='utf-8') as stream:
            row = next(csv.DictReader(stream, delimiter='\t'))
        self.assertEqual(row['zero_domestic_producers'], '0')
        self.assertEqual(row['zero_domestic_nonproducers'], '1')
        self.assertIn('scope gap for positive producers', row['reason'])
        self.assertIn('re-export candidates', row['reason'])

    def test_missing_baci_weight_cannot_price_full_value_over_partial_weight(self):
        v = trade.seller_values([(1, 2, 1., 1.), (1, 3, 9., math.nan), (2, 3, 2., 1.)], 500.)
        self.assertEqual(v[1], 500.)
        self.assertEqual(v[2], 2000.)
        self.assertEqual(v[3], 500.)

    def test_tiny_trade_cannot_price_a_nation_but_a_material_complete_basket_can(self):
        low = trade.MAKER_FLOOR * (1 - 1e-6)
        high = trade.MAKER_FLOOR * (1 + 1e-6)
        pairs = [(1, 3, low, low * 10), (2, 3, high, high * 10), (3, 1, 1 - low - high, 1.)]
        v = trade.seller_values(pairs, 1000.)
        self.assertEqual(v[1], 1000.)
        self.assertAlmostEqual(v[2], 100.)
        self.assertEqual(pairs[0][3], low * 10)  # the exceptional shipment stays in raw trade

    def test_suppression_and_nonfinite_are_missing_but_zero_is_observed(self):
        for x in ('W', 'NA', '', None, '-1', 'nan', 'inf'):
            self.assertIsNone(production.number(x))
        self.assertEqual(production.number('0'), 0)

    def test_fao_volume_and_parent_country_are_not_double_counted(self):
        os.mkdir(self.root + '/faostat-wd1')
        data = io.StringIO()
        w = csv.writer(data)
        w.writerow(('Area Code (M49)', 'Area', 'Year', 'Element', 'Item Code', 'Unit', 'Value'))
        for code, name, val in ((156, 'China; mainland', 90), (159, 'China', 120), (158, 'China; Taiwan Province of', 30), (1, 'World', 120)):
            w.writerow((code, name, 2024, 'Production', 1868, 'm3', val))
        with zipfile.ZipFile(self.root + '/faostat-wd1/FO.zip', 'w') as z:
            z.writestr('Forestry_(Normalized).csv', data.getvalue())
        out = production.fao(self.root, 'FO', [dict(source='FO', good='SAWLOGS', selector='1868')],
                             {156: 'CHN', 158: 'TWN'}, {'SAWLOGS': dict(units_per_tonne=1 / .9)})['SAWLOGS']
        self.assertAlmostEqual(out['WORLD'], 108)
        self.assertAlmostEqual(out['CHN'] + out['TWN'], out['WORLD'])

    def fao_basket(self, rows, codes=None):
        os.makedirs(self.root + '/faostat-wd1', exist_ok=True)
        data = io.StringIO()
        w = csv.writer(data)
        w.writerow(('Area Code (M49)', 'Area', 'Year', 'Element', 'Item Code', 'Unit', 'Value', 'Flag'))
        for code, name, item, value, flag in rows:
            w.writerow((code, name, common.BASE_YEAR, 'Production', item, 't', value, flag))
        with zipfile.ZipFile(self.root + '/faostat-wd1/QCL.zip', 'w') as z:
            z.writestr('Production_(Normalized).csv', data.getvalue())
        return production.fao(self.root, 'QCL', [dict(source='QCL', good='CROPS', selector='236,242')],
                              codes or {840: 'USA', 124: 'CAN'}, {'CROPS': dict(units_per_tonne=1)})['CROPS']

    def test_fao_sparse_national_baskets_keep_reported_components_and_zero(self):
        out = self.fao_basket([(840, 'United States', 236, 10, 'A'), (124, 'Canada', 242, 0, 'A'),
                               (1, 'World', 236, 90, 'E'), (1, 'World', 242, 110, 'E')])
        self.assertEqual(out, {'USA': 10, 'CAN': 0, 'WORLD': 200})

    def test_fao_not_applicable_rows_do_not_discard_reported_output_or_invent_zero(self):
        out = self.fao_basket([(840, 'United States', 236, 10, 'A'),
                               (840, 'United States', 242, '', 'M'), (124, 'Canada', 236, '', 'M'),
                               (124, 'Canada', 242, '', 'M'), (1, 'World', 236, 90, 'E'),
                               (1, 'World', 242, '', 'M')])
        self.assertEqual(out, {'USA': 10})

    def test_fao_unknown_or_nonfinite_components_invalidate_the_national_basket(self):
        for value, flag in (('', 'O'), ('W', 'Q'), (0, 'O'), (0, 'Q'),
                            (math.nan, 'A'), (math.inf, 'I'), (-1, 'A')):
            with self.subTest(value=value, flag=flag):
                out = self.fao_basket([(840, 'United States', 236, 10, 'A'),
                                       (840, 'United States', 242, value, flag),
                                       (1, 'World', 236, 90, 'E'), (1, 'World', 242, 110, 'E')])
                self.assertEqual(out, {'WORLD': 200})

    def test_fao_unknown_territory_invalidates_its_sovereign_even_with_numeric_same_item(self):
        out = self.fao_basket([(250, 'France', 236, 10, 'A'), (250, 'France', 242, 20, 'A'),
                               (312, 'Guadeloupe', 236, '', 'O'), (840, 'United States', 236, 5, 'A')],
                              {250: 'FRA', 312: 'FRA', 840: 'USA'})
        self.assertEqual(out, {'USA': 5})

    def test_fao_world_requires_all_components_without_truncating_country_output(self):
        rows = [(840, 'United States', 236, 10, 'A'), (1, 'World', 236, 90, 'E')]
        self.assertEqual(self.fao_basket(rows), {'USA': 10})
        self.assertEqual(self.fao_basket(rows + [(1, 'World', 242, 110, 'E')]), {'USA': 10, 'WORLD': 200})

    def test_fao_china_aggregate_is_excluded_even_if_a_country_map_contains_it(self):
        out = self.fao_basket([(156, 'China; mainland', 236, 6, 'A'), (159, 'China', 236, 99, 'A'),
                               (158, 'China; Taiwan Province of', 236, 4, 'A')],
                              {156: 'CHN', 159: 'CHN', 158: 'TWN'})
        self.assertEqual(out, {'CHN': 6, 'TWN': 4})

    def test_eia_same_year_difference_and_leap_year_barrels(self):
        os.mkdir(self.root + '/eia-wd1')
        rows = []
        for n, geo in (('WORL', 'WLD'), ('USA', 'USA')):
            for selector, values in (('7-1-MT', [['2024', 10], ['2023', 7]]),
                                     ('130-1-MT', [['2023', 2]]),
                                     ('57-1-TBPD', [['2024', 7.33]])):
                p, a, u = selector.split('-')
                rows.append(dict(series_id=f'INTL.{p}-{a}-{n}-{u}.A', geography=geo, data=values))
        with zipfile.ZipFile(self.root + '/eia-wd1/INTL.zip', 'w') as z:
            z.writestr('INTL.txt', '\n'.join(json.dumps(r) for r in rows))
        maps = [dict(source='EIA', good='THERMAL_COAL', selector='7-1-MT,130-1-MT', factor='difference'),
                dict(source='EIA', good='CRUDE', selector='57-1-TBPD', factor='barrels')]
        out, years = production.eia(self.root, maps, {})
        self.assertEqual(years['THERMAL_COAL'], 2023)
        self.assertEqual(out['THERMAL_COAL'], {})  # a stale year cannot masquerade as base-year output
        self.assertAlmostEqual(out['CRUDE']['WORLD'], 366000)
        self.assertEqual(out['CRUDE']['WORLD'], out['CRUDE']['USA'])

    def test_country_base_year_is_used_even_without_a_current_world_aggregate(self):
        os.mkdir(self.root + '/eia-wd1')
        rows = [dict(series_id='INTL.57-1-WORL-TBPD.A', geography='WLD', data=[['2023', 7.33]]),
                dict(series_id='INTL.57-1-USA-TBPD.A', geography='USA', data=[['2024', 7.33]])]
        with zipfile.ZipFile(self.root + '/eia-wd1/INTL.zip', 'w') as z:
            z.writestr('INTL.txt', '\n'.join(json.dumps(r) for r in rows))
        out, years = production.eia(self.root, [dict(source='EIA', good='CRUDE', selector='57-1-TBPD', factor='barrels')], {})
        self.assertEqual(years['CRUDE'], 2024)
        self.assertEqual(set(out['CRUDE']), {'USA'})
        self.assertAlmostEqual(out['CRUDE']['USA'], 366000)


if __name__ == '__main__':
    unittest.main(verbosity=2)
