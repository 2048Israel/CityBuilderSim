# VB1 - the 1900 town's household budget and its homes' running costs (found by R1g-H, 2026-12-07)

**The finding** (R1g-H's notes, sections 2-5; the playtest's own 1900 city on 0.9.293, read by
`docs/studies/r1g-h/R1gHProbe.java`). The 1900 home cannot be bought: owners are .01-.13 of households by window against
the record's .30 (1901) to .45-.49 (1911-1931) for a Canadian city. The mortgage's terms are not what holds it (the
loosest the credit dials allow add a fifth, the record's harder terms halve it). Two things are:

1. **The working households run past their take-home from about 1905 to about 1960.** Food is .31-.34 of take-home at
   m12, .49-.57 at m36-m60, .71-.95 from m120 to m600 and .45-.55 at m900, against 42.5% of a 1901 household's spending
   (BLS Report 991, 2006). Take-home per household falls 40-50% from m12 to m120 while the food basket's cost per household
   rises about 60%; the fixed bills before rent (the cards' interest and minimum among them) reach .3-.5 of take-home; up to
   .59 of the households have food over their take-home. So `HomeLoan`'s cash test fails 91-95% of the would-be buyers at
   any price. Today's city, the same player, keeps food at .08-.29.
2. **The homes cost more to keep than they rent for.** To its owner the House's tax and upkeep are .52-.65 of a worker's
   take-home from m60 (upkeep 6.4% of its price a year at m60, 2.4% at m12) and its heat .33-.38, against a rent asked of
   .22-.63; from m240 every class's home costs 1.05-3.0 times its rent to keep, at a quote that has fallen to nothing.
   Real Estate, whose costs per home stand over its rents, puts most of its stock up (RES5 exits: 565-749 homes listed a
   month in a town of 776-1,508 households, 3-5 sold a year).

**To do.** Trace both to their causes on the playtest's 1900 city (why take-home falls while the basket's cost rises: the
wages, the jobs, the cell's mean, the basket's prices in a 1900 founding, the cards; the House's upkeep, tax and heat per
home against the record, `HomeMarket`'s struck charges and Real Estate's costs per home), check each against the record
(R1g-H's notes 1, the BLS report), and build to the cause. Then measure again with R1g-H's probe, by window, against the
same record: the owner share, the cash test, owning against renting. If the budget is near the record and the owner share
is still far off, date the 1900 credit terms then (about 50% down, a 5-year interest-only loan renewed: dials `HomeLoan`
and `CreditRules` cannot express today, `MIN_DOWN` at most .20 and every loan amortized).

**Moves the playtest:** yes (a stranger's review where money moves, the 80). **Keep off:** HO2 (owners through life),
CL7 (seed 1's ring), MA4 (the 40-thousand stall, manufacturing margins); read MA4's row first, its stall may share a cause.
