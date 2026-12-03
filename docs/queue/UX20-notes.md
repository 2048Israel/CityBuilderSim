# UX20 - People, Household money, Services and Government redone

Brief: `docs/queue/UX20.md`. Mockups: `docs/studies/ux19/a/` (1, 4-14; 2 and 3 not built). Moves: `moves.md`.
Cut from main at 49d6b1684 (HO4, 0.9.262); main merged at UX18 (0.9.264) and OBK1 (0.9.265).

## What changed

Slice A (People, Household money):
- **People** (mockup 1): one head (living here, the month's change, working age, households, each 100 working
  carry, live outside a family); the worst alarms, each with its mend as a door with its page's icon, or
  "Nothing needs you here"; six groups with an icon each (WHO LIVES HERE, THIS MONTH, WHY THEY COME, HOMES AND
  HOUSEHOLDS, WORK, OUTSIDE THE FAMILIES); the four care cards one line to Services › Health. New: "light the
  homes on the map" (every building with a housing recipe, the Homes count's) and "the EI dial ›". Wide keeps
  today's cards behind "details".
- **Household money** (mockups 11, 13): the matrix is the page in both forms. Shapes down the side in the young
  adults' and the established's bands with `Icons.ofShape`, tiers across with `Icons.ofTier`, name and wage;
  each cell the month's left over on one red-to-green scale; the retired by the tier they retired from; the
  outside as tiles; "every household" foots the columns. A switch "Left over | Months of cover". A cell opens
  its books as its month's flow (`HouseholdFlow.of`), "The statement" one click away with all seven fee parts;
  a tier's head opens the tier's flow (`HouseholdFlow.ofTier`).

## The model's read-only getters (no figure, no month changed)

- `Crime.oneMoreStation(stationOfficers)`, a `Forecast` record: coverage and crimes now and with one station.
- `HouseholdAccounts.feePartsFor(shape, tier)`, a `FeeParts` record of seven parts summing to `statementFor`'s
  fees; `getRowParking(row)`.
- `HouseholdBalance.monthsOfCover(families, accounts, shape, tier)` (the stages together) and
  `monthsOfCover(..., stage)` (one band's row).
- `GovernmentView.withoutNonTax()`: the taxes less the expenses.
- `BudgetLines` (new): Revenue's and Spending's lines by name, which taxes are taxes, the gains.
- `HouseholdFlow`, `GovernmentFlow` (new): the two Sankeys, pure.

## ★ Findings and calls

- ★ Mockup 9's "−$8k" is the surplus less the remittance and the exchange gain; mockup 10 also lists the fees as
  not taxes. `withoutNonTax()` is the taxes less the expenses: every non-tax line out, the gains with them.
- ★ "Money out amber" would put a verdict colour on a kind: Palette gains an area tone, `MONEY_OUT` (orange,
  with its light and dark steps), and every flow's spending side wears it.
- ★ SankeyPane drew no `Sankey.Icon`; an additive overload takes an icon function (node to SVG path), so the
  older callers draw exactly as before and these pages put their pictograms on the bands' labels.
- ★ The household flow's short band says "Short: savings or loans" (`HouseholdFlow.SHORT_WORDS`): the longer
  words did not stand whole in the first column's label room at the panel's width.
- ★ The matrix's scale is the left over as a share of the cell's income, not dollar steps (mockup 11's legend):
  a −$14 month is deep for an unskilled single adult and shallow for a senior professional's family, and one
  scale must read alike in every tier. Months of cover runs from none (deep red) through twelve months to
  never short (green).
- ★ The months of cover of a band's row reads that stage's own savings; the shape's cell is both stages, a
  household's share (`HouseholdCheck`).
- ★ People: the mockup's "so the town shrinks to meet it" is left out; the model has nobody leave a town over its
  draw unless broke, jobless or driven out by crime. A full cemetery is an alarm only while fewer than three
  worse alarms stand; the care line always says "death full".
- Home fuel is 0 in every played city today (R0c is not saved), so the big city's statement gap was parking.

## Retired and moved assertions

(filled by the harness slices: line, label, the reason, the new assertion that holds the subject)

## The trace

(the proof that the one model change leaves the playtest trace byte-identical)

## Checks

## For the manual

(not this batch's: what the manual's People, Household money, Services and Government pages should say)
