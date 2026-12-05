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
housing guard (the check). The blocked month's city rate stays NaN, as before: it is that month's own figure, and the
rate is recomputed the next month (but see "Found, not mended" below: the curve book keeps the month's row). A finite
month moves exactly as before, so the default trace cannot move.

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

**Found, not mended: the curve book keeps the blocked month for 25 months.** A save assertion tried for the fixture
("...and the city saves") was red with the mend in place. A scratch probe (the fixture's city; the save serialized with
NaN allowed; every non-finite JSON path listed) found:
- before the blocked month, none;
- in the blocked month: `cash`, `treasuryMonth[1]`, `debtMarket[2]` and `[4]`, and `curveBook[24][2..11]`;
- a month later: `treasuryMonth[0]` (the opening is the last closing) and `curveBook[23][2..11]`;
- two months on, and 14 months on (`curveBook[10]`), only the curve book's row.

So `DebtManager`'s curve book (`curveBookToSave()`, the "a year ago" and "two years ago" lines of Your rate) holds the
NaN rate's row until it rolls off, and DataSave's Gson refuses it: every save, the autosave too, fails ("the city's
numbers cannot be written down", with no field named, since `describeUnwritable()` reads no 2-D array). It is reached
only by a fixture's hand: the cash update's guard (`finalUpdateEconomy`, "Cash update blocked due to invalid value")
keeps a player's cash finite, and only `setCashForTest(NaN)` (this fixture, PrizeCheck section 19) makes it NaN. It
throws nothing, and no check reads it. Not this batch's (the red was the throw, and NRD1 mends where it lives); a
mend would be at the source, the debt market priced on a cash position that is not a figure, for a row if the
orchestrator wants one. The assertion was taken out: it tested the curve book, not the hot money.

## 2. LongPlaytest's layout watch at m2002: BMV1's class, not a new red - left to BMV1

The brief takes the move for new on 0.9.279 and DM5's (0.9.174) for the watch's last red. The box's nights say otherwise
(`~/.cbs-timing/gatebox/*/nightly.log`, "FAIL a building on the map moved" and its worst-month line):

| night | commit | the move |
|---|---|---|
| 11-21 | 4f1056f11 | m3992, district (-6,4): 1 Fabrication Works (DM5's) |
| 11-26 | 3bf83d20e | 3 times, m3005-3011; worst m3006, (-7,-3): 2 boxes |
| 11-29 | 7b41beaba | 6 times, m3002-3998; worst m3994, (-11,-7): 7 boxes |
| 12-01 | f29334077 | 3 times, m3989-3991; worst m3989, (-7,-2): 13 boxes |
| 12-04 | **e6f327d91 (0.9.273, the six merges' base)** | m1002, (-1,0): 26 boxes of four works |
| 12-05 | 1612482c0 (0.9.279) | m2002, (-4,3): 952 boxes of four services |

Nine other nights from 11-20 have none. So the move is red on 0.9.273 itself, before any of the six merges, and on 6 of
the last 15 nights in a different district, month and kind each time. It is THE MOVES' unexplained move, the class
queued as **BMV1** (QUEUE.md; `docs/notes/known-reds.txt` names BMV1 for it since 12-03, PFR1's m602 case; `gate.txt`
records the 12-04 night red on it). No merge brought it; each merge that moves the playtest's path (MED2, EDU3, LE1)
deals the city again, and the fault shows where it falls. ★ NRD1 builds none of another row's work: the m2002 case is
added to BMV1's brief as its largest and most visible case, with what this batch learnt (below).

**Not real behaviour** (check reality first): a standing building does not move to another street in a real city;
CL3's law is "a building stays where it was put", and 952 boxes of four kinds moved while each kind's count held (drawn
192->192, counted 168->168 for the Convenience Stores) in a district outside the spill. The bank's lowest leverage
(0.42%) at m2002 is the same month by chance: the 12-04 move at m1002 came with no bank event, and the map reads no
money. So the watch is right and stays as it is.

**The playtest's city depends on the machine.** A 2,008-month run of 1612482c0 on this laptop agrees byte for byte with
the box's 4,000-month run to m1101 and parts at m1102 by a last digit (`power choice m1102 ... Physical relief
97182.3/month` on the box, `97182.4` here); the first different decision is m1153. By m2002 the laptop's city has its
lowest leverage at m77 (2.94%) and no move. Nothing that reads the run's length (TARGET_MONTHS, the layout windows)
touches the model (a helper read `layoutSnapshot`, `layoutKeepOldWorks`, `skipWatchingGround`, BIG_CITY_MONTHS). So a
nightly's map case reproduces only on the box; a 2,013-month run there puts a window right after m2000 as the 4,000-month
run has.

## 3. The hard timing's INCOMPLETE: KeptTimingCheck threw in section 68 (UX22) - mended

The orchestrator's third item: the same night's hard timing said "KeptTimingCheck: FAIL: timed out after 1740 s, in
--- 68: what the kept month on Borrow at home ...". It was no slowdown. The box's `check.log` for the night has the
line above it: `Exception in thread "main" java.lang.IndexOutOfBoundsException: Index 1 out of bounds for length 1`.
Reproduced on the laptop (`./batch-check.sh --timing --here KeptTimingCheck`): `KeptTimingCheck.moneyCost`
(KeptTimingCheck.java:606) right after "the fund, nodes a page makes: the fund's Portfolio 2,917". Section 68 costed
`fundPages.get(1)` and `get(2)`, the fund's Search and Activity; **UX22** made the city's fund one page
(`FundScreen.PAGES`, `{"Portfolio", "Search", "Activity", "Rules & cash"}` on 0.9.273, `{"Portfolio"}` on 0.9.279, the
four old names landing on it). Soft timing skips the whole harness, so no gate ran it; only the nightly's hard run does.
The night of 12-04 (0.9.273) ran all 34 of its assertions. After the throw, the JavaFX toolkit's thread held the JVM
until AllChecks timed it out at 1,740 s, so the night lost the sections after 68 (81 and 90: UXE1's console, UX20's
and UX22's pages, still unmeasured on the box).

**The mend** (KeptTimingCheck only, no model):
- Section 68 costs every page of the fund within KEPT_FUND_MS (one since UX22, its Search and Activity parts on it, set
  up as before: `fundSearch("", "All")`, `fundActivity("All", ACTIVITY_MONTHS)`), so the heaviest page is costed by
  construction whatever its pages become. The old check "the fund's heaviest page is Search or Activity, the two
  costed" is restated as "every page of the fund is costed, its heaviest among them (N page(s), the heaviest ...)". ★
  Restated, not weakened: its law (the budget covers the fund's heaviest page) holds; the two pages it named are gone.
  The header (item 68) and the section's javadoc say so. KEPT_FUND_MS unchanged (92 ms).
- `main` catches what a section throws, prints it as the JVM would (`Exception in thread "main" ...`), ends the toolkit
  and exits 1: a red at once, not a 29-minute hang. ★ Only this harness; the other display harnesses keep theirs
  (AllChecks' timeout still ends them).
- Laptop run of the mended harness, hard: it reaches section 90 and its end; 26 FAILED, every one a `..._MS` budget
  line (this laptop under a dozen builders runs about 5x the box: Borrow at home 32.5 ms here, 6.23 on the box that
  night), 42 OK. The fund's one page: kept 173.7 ms, built new 405.0 ms here. Its box figure is tonight's: speed is
  judged nightly on main (docs/contract.md 4). If the box puts the one page over 92 ms, that is UX22's page cost, for a
  queued row with the figures; the budget is not raised.


## 4. The checks

- `./batch-check.sh --pick` on the laptop before UX21's merge (the box held UX21's dry run): 21 of 303 harnesses,
  exit 4 on KeptCheck alone, four lines: three paper fixtures (section 71's paper, "the books hold one piece of every
  kind of paper PAPER names", "the city's books hold a piece of paper") and "the kept page and the new page are the
  same picture at 3 months, to SHADE_LEVELS (2)". The other 20 green, LongPlaytest's 2,400 months among them.
  The control, main 0.9.280 (`e6b876934`), ran on the laptop at the same time (`--here KeptCheck` in a scratch
  worktree): "3 FAILED", the picture and two paper fixtures (the paper fixtures are box-tuned, red on main on the
  laptop). The two logs differ only in times and scratch paths, so KeptCheck's laptop reds are main's.
- After merging main (0.9.280, UX21): `--here KeptCheck PrizeCheck CapitalFlowCheck`. KeptCheck: the control's three
  lines. PrizeCheck: "all 283 ok" (its one SKIPPED line, as on 0.9.273). CapitalFlowCheck: "All checks passed".
- `known-reds.sh NRD1`: UX21's PrizeCheck row (game code throws ... Invalid housing quantity) names NRD1 and is marked
  `!`, retired at NRD1's gate.

**No 80.** The mend acts only in a month whose offered spread or GDP is not finite; in a finite month `priced` is true
and the stock moves by the same expression as before. KeptTimingCheck's changes are a harness's. **The trace,
unchanged:** LongPlaytest (2,400 months, `-Dplaytest.trace`, the laptop, the two at once) on main `58fc408b7` (0.9.280
with GCL1, a scratch worktree) and on this branch at `1af327f0d` (that main merged): all eight files byte-identical,
bank, bonds, build, house, labour, month and pop at 2,405 lines each and borrow at 32. Both exit 0, "All checks
passed"; the two reports differ only in wall-clock seconds and the journal's clock. Files in `target/trace/`.

**Review.** The pick's line says "not needed" (CapitalFlows is not on its money list), but the brief owes a stranger's
review: CapitalFlows is the city's hot money, which reaches the bank's sheet, and a check is restated (KeptTimingCheck
section 68). **REV-NRD1** (2026-12-05, on `4aefe405f`): SHIP, no P1.
- The place is right, and holding the stock is the right economics; the NaN stays visible at `DebtManager.getRate`.
- The trace cannot move, so no 80 is owed (measured below).
- No old save can carry the NaN (Gson refuses NaN), so no format bump.
- Section 10 causes its condition; KeptTimingCheck 68 makes the same claim, stronger.
- Nit, noted, not mended: `depositShare` (CapitalFlows.java:472, the report of which offer is pulling) falls to .5 in a
  NaN month instead of holding last month's (`Math.max(0, NaN)` is NaN, so the sum is not above 0); it is report-only
  and the next finite month sets it again.
- The curve book is queued now as its own row, **NAN1** (`docs/queue/NAN1.md`, through this ship file's `## queued`):
  the debt market priced on a cash position that is not a figure, mended at the source; `describeUnwritable`'s blind
  spot for 2-D arrays; `carryTakeMonth`'s same sticky `Math.max(0, NaN)`; each red by a fixture.

**The PrizeCheck known-reds row leaves at this gate.** UX21's row ("game code throws ... Invalid housing quantity",
naming NRD1) shows `!` under `sh tools/known-reds.sh NRD1 docs/queue/NRD1-ship.md`. `ship.sh` (lines 336-338) writes
those `!` rows to its `removed` list and deletes them from `docs/notes/known-reds.txt` before the gate's checks, so the
row leaves the record and does not excuse PrizeCheck at NRD1's own gate (it passes: "all 283 ok").

**Logs** (laptop, `target/` of the worktree, not committed): `target/bisect/PrizeCheck-<commit>.txt` (the bisect),
`target/bisect/CapitalFlowCheck-mutation.log`, `target/bisect/KeptTimingCheck-{main,NRD1}-hard.log`,
`target/bisect/save-probe.txt` (the curve book's paths), `target/bisect/play-2008-*.txt` (the laptop's playtests),
`target/pick1.txt` and `target/checks/`.

## For the manual

Nothing a player sees changes. If the manual says how foreign hot money comes and goes, one sentence could be added:
"A month whose books cannot be struck moves no hot money in or out; the stock stands until the next." The manual
itself is not this batch's.
