# NAN1 - a month that is not a figure, the rest of it (from NRD1)

From NRD1 (`docs/queue/NRD1-notes.md`, item 1, "Found, not mended") and its review (REV-NRD1, 2026-12-05). NRD1
mended the hot money's stock (`CapitalFlows.takeMonth`: a month whose offered spread or GDP is not a figure moves
nothing). Three more places do the same thing, each reached by the same month: the treasury's cash NaN, which only a
fixture's hand makes (`setCashForTest(Double.NaN)`: PrizeCheck section 19, CapitalFlowCheck section 10), because the cash
update's guard (`finalUpdateEconomy`, "Cash update blocked due to invalid value") keeps a player's cash a figure.

## What to mend

1. **The debt market priced on a cash position that is not a figure, mended at the source.** `Game.priceTheDebtMarket`
   (Game.java:16331) hands the cash to `DebtManager.setCashPosition` (DebtManager.java:1654): the overdraft and the
   city's rate are NaN that month, and the curve book (`curveBookToSave()`, DebtManager.java:3075; the "a year ago"
   and "two years ago" lines of Your rate) keeps the month's row for 25 months. DataSave's Gson refuses NaN, so every
   save of the city fails until the row rolls off, its autosave too. NRD1's probe (CapitalFlowCheck's `couponCity`, the
   cash NaN for a month and then put back; the save serialized with NaN allowed, every non-finite JSON path listed):
   - in the blocked month: `cash`, `treasuryMonth[1]`, `debtMarket[2]` and `[4]`, `curveBook[24][2..11]`;
   - a month later: `treasuryMonth[0]` and `curveBook[23][2..11]`;
   - 14 months on: `curveBook[10][2..11]` alone.
   The treasury's own record (`treasuryMonth`) holds the fixture's NaN for a month and passes; the curve book is the
   one that lasts.
2. **The save names no field.** `DataSave.describeUnwritable()` (DataSave.java:1197) reads `Double` and `double[]` fields
   only, so a NaN in a 2-D array (the curve book) gives "the city's numbers cannot be written down" with no field named.
3. **The carry book.** `CapitalFlows.carryTakeMonth` (CapitalFlows.java:554, the book at about 568-594) ends with the
   same `carryStock = Math.max(0, carryStock + carryBorrowed - carryRepaid)`; `Math.max(0, NaN)` is NaN, so a month whose
   lending or world rate, premium or headroom is not a figure would keep the carry stock NaN for good, as the hot money
   did before NRD1.

## The check

Each red by a fixture before it is mended:
- a city whose cash was NaN for a month saves a month later (NRD1 tried this assertion in CapitalFlowCheck section 10;
  it is red on main after NRD1, on the curve book);
- the refusal names the field when it is in a 2-D array;
- a carry month that is not a figure leaves the carry stock as it was.
A finite month moves as before: say the trace is unchanged in the notes (LongPlaytest `-Dplaytest.trace`, both trees).
Money and saves move: a stranger reviews.
