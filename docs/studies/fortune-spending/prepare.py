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
text = (src / 'LongPlaytest.java').read_text(encoding='utf-8')
# Original player, observations, audits and thresholds. Scratch round trips use
# slot 10 only; the study ends at its requested audited month, before side cases.
anchor = 'roundTrip(g, files, slot);'
assert text.count(anchor) == 1, 'scratch round-trip anchor moved'
text = text.replace(anchor, 'roundTrip(g, files, 10);')
(root / 'LongPlaytest.java').write_text(text, encoding='utf-8', newline='\n')
