# NRD1 - the nightly's two new reds on 0.9.279: notes

Brief: `docs/queue/NRD1.md`. Built by Claude in one session, 2026-12-05, on `batch/NRD1` from main `d81e76808`
(0.9.279's code, `1612482c0`).

## 1. PrizeCheck: "Invalid housing quantity" (game code) - mended

**Reproduced on 0.9.279** (laptop, `./batch-check.sh --here PrizeCheck`): section 19 ("a month whose books do not come
to a finite figure moves no cash...") passes its six assertions on the blocked month; the next month, cash put back
(`playHanded(g, 1)`), throws `IllegalArgumentException: Invalid housing quantity` at `HousingChoice.quantity`
(HousingChoice.java:86) from `HousingChoice$Demand.<init>` (:45), `Game.clearTypedHousing` (Game.java:17713),
`Game.advanceDemographics` (:17153), `SimulationEngine.simulateMonth` (:162).

**Bisected** over the six merges (PrizeCheck whole, one scratch worktree, laptop):

| merge | PrizeCheck |
|---|---|
| e6f327d91 (0.9.273, the base) | exit 0, 283 ok |
| e89cb7aed MED2 | exit 0 |
| ec8ff212c EDU3 | exit 0 |
| **593c814ee LE1** | **exit 1, Invalid housing quantity** |
| 6f98e56b6 UXE1 | exit 1, the same |
| d302dd174 UX20 | exit 1, the same |
| 1612482c0 UX22 | exit 1, the same (the nightly; reproduced above) |

**The cause** (traced by a helper with probes in a scratch worktree, then read against the source):
1. The fixture's NaN cash reaches `DebtManager.setCashPosition` (`Game.priceTheDebtMarket`): the overdraft and so the
   city's rate (`DebtManager.getRate()`) are NaN that month. That is the blocked month's own figure, and it recovers
   the month after.
2. `CapitalFlows.takeMonth` took it: `best = max(depositRate, cityRate)` NaN, the spread, the target, the month's
   departure and `stock = Math.max(0, stock + arrived - departed)` NaN. `Math.max(0, NaN)` is NaN, so the hot money's
   stock stayed NaN for good, and it is saved.
3. Game hands the stock to the bank as its foreign deposits: `Bank.equity()` NaN from then on. Before LE1 nothing a
   household reads touched the bank's equity, so the city played on with a NaN bank, unseen: PrizeCheck asserts
   nothing about the bank.
4. LE1's `Bank.wholesaleSpread()` reads `equity() / weighted`; `wholesaleOffer()` is NaN, and
   `fundsTransferPrice` multiplies it by `lastForeignShare` (0.0 here: NaN x 0 is NaN; before LE1 the term read the
   finite `foreignFundingRate`, so it was 0). `Bank.householdRate` is NaN, `strikeHousingBudgets` gives a NaN budget,
   and the housing market's guard throws.

So LE1 brought the throw; the fault it exposed is older: one month that is not a figure poisoned a saved stock for good.
The helper found no route from a finite treasury to a non-finite `wholesaleSpread()` (it is bounded in
[0, 1.05 x target] for any finite equity; zero `weighted` or `target` return 0). A player's city reaches it only if a
NaN reaches the bank's sheet; the treasury's own guard keeps its cash a figure.

**The mend** (`CapitalFlows.takeMonth`): a month whose offered spread or GDP is not a finite figure moves no hot money:
nothing comes or goes, the stock is what it was, and last month's spread stands. ★ Mended at the stock, where the NaN
became permanent and saved, not in `wholesaleSpread()` or `fundsTransferPrice` (that would hide a NaN bank) nor in the
housing guard (the check). The blocked month's city rate stays NaN, as before: it is that month's own figure and every
other reader recomputes it the next month. A finite month moves exactly as before, so the default trace cannot move.

**The fixture** (gate-run, not only nightly): `CapitalFlowCheck` section 10, "a month that is not a figure moves
nothing (NRD1)", header item 6.
- Bare: a stock built over 60 months at a carry; a month with a NaN city rate, then one with a NaN GDP, leave it as it
  was (nothing came or went, last month's spread); the next month moves it exactly as a twin that skipped the two.
- A city (`couponCity`, 24 months, its bank with a branch and a weighted book, so LE1's spread reads its equity:
  asserted as the premise, 1 / 208.2 / 0.105): the treasury's cash set NaN for a month (its city rate is NaN, asserted),
  then put back; the hot money, the bank's foreign deposits and equity are figures; the next month plays; the household
  rate is a figure.
- **Red by mutation** (`priced = true`, the hold removed): 7 FAILED - the four bare assertions (NaN != 7,151.63), the
  stock and equity twice, and "the household rate ... (NaN)". This city does not throw under the mutation (its renters'
  budgets do not reach the guard), so the household rate's own assertion is the throw's cause, caught at a gate.
- With the mend: CapitalFlowCheck all passed; PrizeCheck "all 283 ok", the same 283 and the same one SKIPPED line as
  0.9.273 and EDU3 had.

