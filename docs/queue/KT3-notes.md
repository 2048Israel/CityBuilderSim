# KT3 — one housing forecast a draw, not one a home: notes

Built by Claude (KT3, headless, started by the orchestrator) on batch/KT3, cut from
origin/main 0.9.231 (d6b54d4e5) and merged with 0.9.232 (HBS1) and 0.9.234 (UX3, KTO1,
CRL1, SW1). The brief is `docs/queue/KT3.md`.

## 1. What was found

The brief's account holds, and the cause is larger than it says. A home's weighing asks
for its estimate, and every one of the 14 homes then reaches the lender's gate, the last:
`Game.lenderTest()` asked for the rent again, and `lenderReads()` built a forecast for the
lender's roll of the order. **Three forecasts a home, not one**: 42 a draw of the
landlords' Investors page, 42 of its statement. The Build tab weighed each card twice, once
for its investors' line and once for the sentence on its stat card: **84 a draw**.

**The month is the other way round.** The landlords' catalogue has been weighed on one
forecast since RES3 (`RealEstate.plan()`). What cost was the order: `consider()`'s
estimate, the lender's reading, and the count asked of itself (`lendsOn()`) built one each,
in two months in three. A counter on `HousingMarket.forecast()` over LongPlaytest (its
fixtures and 2,400 months, 3,578 months in all):

| who asks, in the month | main | KT3 |
|---|---|---|
| the landlords' catalogue (`plan()`) | 3,578 | 3,578 |
| an order's estimate (`consider()`) | 2,265 | 0 |
| an order's lender (`lenderReads()`, with the door's smaller tries) | 2,419 | 2,419 |
| an order's count asked of itself (`lendsOn()`) | 2,318 | 0 |
| a contract weighed abroad (`investorsHandAbroad()`) | 741 | 741 |
| **in all** | **11,321** | **6,738** |

The laptop, loaded (a dozen builders), LongPlaytest's today city at month 605, 9,547
people; each a median, ms, with the forecasts built in brackets. Every home's estimate
and gate read the same in both trees.

| reading | main 0.9.231 | KT3 |
|---|---|---|
| one forecast | 4.0 (1) | 5.8 (1) |
| `investors()` of one home | 12.8 (3) | 6.9 (1) |
| `lenderTest()` of one home | 13.7 (2) | 7.0 (1) |
| `sectorBuildings(landlords)` | 227 (42) | 25 (1) |
| `appraiseAll(landlords)` | 313 (42) | 28 (1) |
| the landlords' Investors page, a draw | 264 (42) | 38 (1) |
| its statement, every building at every gate | 284 (42) | 40 (1) |
| the Build tab's Homes cards | 729 (84) | 62 (1) |
| ...an order dialled up, a stat card pinned | 719 (84) | 46 (1) |

The gate box was not quiet from 14:00 to 17:25 UTC (ensembles, gates and dry runs end to
end; my probe waits there for an idle box, no JVM and no served job, one JVM at a time):
its table goes here when it has run, after FAR1's timed pair (the orchestrator's order).

## 2. What changed

- `RealEstate.forecast()` (new): the forecast a home is weighed on now, null off the
  typed market; `plan()` uses it. `estimatedMonthlyProfit(NewUnit, plans, Forecast)`
  (new): on one in hand; the old signature passes none.
- `BuildCard.homes()` (new, for a sector or for a page's groups) builds the one a draw
  needs, and nothing when it weighs no landlord's home. `sectorBuildings()` and
  `appraiseAll()` hand it to each `investors()` and `appraise()`; those hand it, with the
  estimate just read on it, to the gate and to `Game.lenderTest()`.
- `BuildScreen`: the market page builds it once a draw; a card is weighed once, for its
  line and its stat card. `SectorScreen` is not touched.
- `Game`: `lenderReads()` and `lenderTest()` take a forecast in hand, and the rent it was
  read at. In an order `consider()` strikes no estimate for a landlord's home on the typed
  market (its lender read the order's own roll and never looked at it), and `lendsOn()`
  reads the roll of the lender's own forecast.
- `HousingMarket.forecasts` (new, static): the harnesses' count, as `BuildCard.weighings`.

★ calls:

- ★ **Passed, not held.** A loop can pass it in every place, so nothing outlives a draw
  and no path has to drop it.
- ★ **Given none, a weighing builds its own**, so a null handed in is slow, never wrong.
- ★ **`lendsOn()` asks the count again on the same forecast.** Between the lender's
  reading and it there is only the harnesses' order watch; after a door's no, the smaller
  try builds a new one, as before, and its count is asked on that.
- ★ **Not shared: the plan's forecast with the order's.** `Equity.offer()` lies between
  them, the households pay for the shares, and their budgets are what a forecast reads.
- ★ **`investorsHandAbroad()` keeps its own**, one to a contract (0.2 a month): a
  contract handed abroad moves what the next one reads.
- No dial moved: no budget reads these pages. KEPT_SECTORS_MS is the list's, which
  builds none.

## 3. Checks

- **The trace** (LongPlaytest, 2,400 months, the laptop, one machine): **the eight md5s
  equal main's** (d6b54d4e5 against 7c4b2983e), byte for byte:
  t-bank b17dc762, t-bonds e7d8202f, t-borrow 85e65a1f, t-build 6f749e8b,
  t-house 666ae162, t-labour c9d7ad5b, t-month e599abf6, t-pop 8b933a09. Both runs end
  "All checks passed". No ensemble.
  REV-KT3's note: the md5s play the month, not the player's hand. Card draws, presses, and
  replayed and lots orders are not in them. Those order paths receive no draw's forecast:
  `homes` goes into `BuildCard`'s readings only, and an order by hand is `buildStack()`'s,
  which reads none.
- **The pictures** (scratch `Kt3Pics`): at months 610 to 631 of one played city, 106
  drawings held still: the landlords' Investors page, its statement and the Homes cards
  (plain; every card pinned with orders dialled) at four months, every other sector's two
  Investors pages and every other Build page at one or two. **All 106 equal, node
  signature (with tooltips) and pixels.**
- `BuildCardCheck` section 15 (new, green on the merge): the landlords' homes weighed
  together, and at every gate, build one forecast; one home, its gates and its lender's
  test one each; a page of homes one, a page of shops and every other sector none. Each
  home's estimate, rent, gate and lender's answer is to the bit `candidateIncome()`, the
  planner's own estimate and `Mortgage.decide()` asked call by call. An ask moved, a House
  on the site and a month played each move the rents, and the next reading is the bare
  one. An order of 4,000 is read at each size's own rent; one that passes is bought on
  one forecast.
- `KeptCheck` section 47: the list and the landlords' Operations page build no forecast,
  the Investors page weighs 14 on 1, its statement's gates are read on 1, the Homes cards
  weigh 14 on 1, plain and pinned.
- **Seventeen mutations, each red** (scratch): none handed on by the list, the gates or
  the cards; the estimate, the lender or the count's own re-ask on a forecast of its own;
  the order's estimate struck again; the order's roll read flat; the rent a millionth off;
  one rent for an order's every size; a forecast held across draws; a page of shops or
  every sector handed one; another sector's estimate read on it; a card weighed twice.
- **KeptCheck** (the laptop, whole, at 41c88826e): three reds, none this batch's: "a
  policyRow was found" (main's, gate.txt); "soft-only renderer images" (a JVM flag a
  direct run lacks); "the read of the saved cities landed" (0 on the board: the worker sat
  in `FileDispatcherImpl.read0` for 601 s of a loaded laptop, 0.0 s of CPU; the same
  folder read again in 7.3 s). KRW1's load fault, on no branch's list since FS5.
- `batch-check.sh --fast` on 0.9.234: compile OK, Stale 0 firm, maps committed.
- The named harnesses on the merge (laptop, one at a time): BuildCardCheck, MortgageCheck,
  HousingMarketCheck, SectorStatementCheck, ReadPathCheck, NewUnitCheck and
  OrderSearchCheck green; OrderDoorCheck ("the landlord stands at HN1-A's edge") and
  HousingDoorCheck ("the window holds an order the door would have refused") one red
  each, main's exact lines in gate.txt.
- **REV-KT3: SHIP** at 09e43c6a7, no findings. The pick is ALL (Game.java): a dry run on the
  orchestrator's mail.

## 4. For HO1, and the others in flight

- HO1 edits `HousingMarket.roomLeft()` and `RealEstate` around 125, 346, 379, 440, 966,
  1125 and 1145. Here: `HousingMarket.forecast()`'s first line and the counter above it;
  `RealEstate.plan()` (one line), `estimatedMonthlyProfit(NewUnit, ...)` (two lines and
  an overload) and `forecast()` above `priceForSegment()`. `git merge-tree` against
  batch/HO1: no conflict. A new reading of a home should take the forecast in hand.
- UX8 conflicts in `BuildCard` (the gates' lines) and `BuildCardCheck` (the header): its
  formatter and this batch's `homes` parameter sit side by side. The other branches merge
  clean.

## 5. For the manual

Nothing a player reads changes. No figure, sentence or rule moves.
