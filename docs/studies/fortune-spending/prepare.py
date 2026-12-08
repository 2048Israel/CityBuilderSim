"""Prepare observation-only copies; shipping sources are never written."""
import pathlib
import sys

root = pathlib.Path(sys.argv[1])
root.mkdir(parents=True, exist_ok=True)
src = pathlib.Path('src/main/java/ham/citybuildersim')
text = (src / 'Household.java').read_text(encoding='utf-8')
anchor = '        luxuryWant = spendFactor * fromWealth\n                + HouseholdBalance.LUXURY_SHARE_OF_SURPLUS * surplus;'
assert text.count(anchor) == 1, 'Household.plan observation anchor moved'
text = text.replace(anchor, anchor + '\n        FortuneProbe.plan(this, spendFactor * fromWealth, surplus);')
(root / 'Household.java').write_text(text, encoding='utf-8', newline='\n')
text = (src / 'HouseholdBalance.java').read_text(encoding='utf-8')
start = text.index('    public double takeLuxuries(double units, double price) {')
end = text.index('        return spent;\n    }', start)
part = text[start:end]
anchor = '            spent += bill * c.households;'
assert part.count(anchor) == 1, 'paid-luxury observation anchor moved'
text = text[:start] + part.replace(anchor, '            FortuneProbe.paid(c, bill * c.households);\n' + anchor) + text[end:]
anchor = '    public double mealsWanted(double price) {\n        if (!(price > 0)) return 0;'
assert text.count(anchor) == 1, 'meal quotation observation anchor moved'
text = text.replace(anchor, anchor + '\n        FortuneProbe.mealQuote(this, price);')
(root / 'HouseholdBalance.java').write_text(text, encoding='utf-8', newline='\n')
text = (src / 'LongPlaytest.java').read_text(encoding='utf-8')
# Original player, observations, audits and thresholds. Scratch round trips use
# slot 10 only; the study ends at its requested audited month, before side cases.
anchor = 'roundTrip(g, files, slot);'
assert text.count(anchor) == 1, 'scratch round-trip anchor moved'
text = text.replace(anchor, 'roundTrip(g, files, 10);')
(root / 'LongPlaytest.java').write_text(text, encoding='utf-8', newline='\n')
