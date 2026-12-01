# AP10 - Ersia's month: the auto-builder's share: notes

Built 2026-11-30 and 2026-12-01 on `batch/AP10` from 0.9.239 (91f214b12), main merged at 0.9.240 (MWT1). Claude (Opus 5.5), one
session, no slices. The brief is `QUEUE.md`'s row and `docs/queue/MWT1.md`, "ALSO SEEN". **No figure of any city moves: the same
quotes found fewer times.** No ensemble is owed; no save field; nothing on a screen; the manual is not this batch's.

## 1. What was found, on main

Slot 3's copy (Ersia, m1234, 750,492 people, 13 stacks on site, slack 15%, Cap Fill it), loaded into a scratch folder and played
45 months by a probe that times `nextMonth()`, `AutoBuilder.pass()`, `WorksValue.relief()` and `AutoBuilder.bondQuote()` by
`nanoTime` (main's classes but for those timers), and JFR (`profile`) for 40 to 100 months. Never on one run: before and after
alternated, twice each. The gate box was taken throughout (SW2's ensemble, MWT1's and NGR1's dry runs), so **the laptop's
milliseconds are only indicative; the shares are the finding** (the same share from every pair, loaded or not).

- **The brief's account holds.** The pass is 41 to 45% of the month, the valuations 34 to 38%, the bond quotes 25 to 29%
  (JFR samples: 40.7% and 24.6%). A month asks 160 to 370 quotes, each solving its face through one or two whole auctions:
  **295 to 823 auctions a month, of 14 to 75 different faces, before 1 to 3 different sets of bidders**, for the funding lot
  (108,000) is coarse. They are asked in 17 or 18 readings of the advice (`BuildAdvice.suggestFor()`), and a reading changes
  nothing in the city, so everything between two orders is asked of one city.
- **Where a quote's time goes** (% of the month): the bidders read again (9.5: every household's spare, every piece of paper
  valued on a curve built for it, every loan in the bank's book, every business's debt), the dearest price a unit of face may
  cost (`Auction.Dearest`, 10.9), the issue's curve (7.8).
- **A second cause, not in the brief**: a month that opens a NEW line (no benchmark line of the term left to reopen: 1244 to 1247,
  1272 on) pays 2 to 3 ms a quote, against 0.4: a table of the dearest price with a band for each eighth of a point up to
  the cap's ceiling, 168 to 197 of them under Fill it, each a pricing of 360 months. Month 1276: 775 ms for 187 quotes. And it
  decided nothing: in 626 of 638 of them the households' share of their spare was over twice the face.
- **A third, in a played city.** The test player's own city on today's founding (auto-built, the same 0.9.239 classes, played by
  `LongPlaytest`'s player to m1204: 601,930 people; and m2404: 4.8 million) borrows nothing: its quotes are 1.5% and 0% of its
  month. Its pass is **45% of the month at m1205** and 19% at m2405, and the repeated cost is the power reading's: the builders'
  output at every post (12% of the month: every building's repairs, with the streets' load asked again for each building, found
  again for **every** load on site of **every** count) and the standing wind and sun (5%).

## 2. What changed

- **`WorksValue`, THE QUOTES HELD FOR ONE READING** (`Reading`, `quotesHeldWhile()`, `readingOf()`): for the length of one
  `BuildAdvice.suggestFor()` the bidders are read once, an auction run once for what it offers (kind, months, face, line coupon, cap,
  first call), an order quoted once (template, count), the builders' output and the standing variable kW found once. It opens in
  `suggestFor()` and closes with it, by whatever path; a bare reading (`bareWhile()`), another city and another thread do not see it.
- **`Game`**: `runAuction()`, `auctionBidders()`, `quoteBuild(t, n)` and `getBuildingOutputAtEveryPost()` ask the reading under way, and
  are the code that was (`auctionNow()`, `biddersNow()`, the private `quoteBuild()`, `buildingOutputAtEveryPostNow()`) when there is none:
  every screen, every sale, every order, every month. **A sale is never read held**: the pass sells and orders between readings.
- **`BuildAdvice.variableShare()`**: its standing sum apart (`standingVariableKw()`), held the same way.
- **`Auction.Dearest`, `YieldCurve.pricer()`**: a sale whose households' money covers the whole face at the dearest the paper could cost
  reads no table. The bound is a closed sum: a bullet's months are discounted at no less than the curve's least zero rate
  (`leastZero()`), so a unit of face costs at most the larger of 1 and coupon over that rate; a tail only lowers it (a new line's coupon
  rises with the tail it is discounted at). Where it covers, the bid is `min(want, face)` whatever the table says. Paper no closed sum
  bounds (amortizing, floating, linked, a callable's tree, a schedule, a least rate at or under 0.01%) is read as it was.

## 3. Its figure

Before is 0.9.239, after is this branch; two alternated runs each, the laptop loaded.

| city | months | the pass's share before | after | quotes before | after | the month (indicative) |
|---|---|---|---|---|---|---|
| Ersia, m1234 | 45 | 43.6, 45.2% | **20.7, 20.5%** | 28.2, 29.2% | 3.0, 3.0% | 550, 645 -> 451, 461 ms |
| played, m1204 | 36 | 44.0, 45.3% | **33.4, 32.7%** | 1.5, 1.6% | 1.8, 1.7% | 321, 378 -> 302, 312 ms |
| played, m2404 | 14 | 19.5, 19.0% | **17.6, 16.1%** | 0 | 0 | 272, 339 -> 310, 329 ms |

Ersia's auctions a month: 295 to 823 -> 47 to 183. **The traces**: cash, debt, spent, population, orders and bonds of every month, to the
last digit, are the same before and after on all three (45, 36 and 14 months). With `WorksValue.sameForTest` set (every quote handed back
held also found bare and compared field by field) the three played 45, 36 and 14 months: 169,180, 2,509,957 and 22,509 compared, none
different; and 3,422,459 in the harness's own cities, none
different. **LongPlaytest's traces**, 1,205 months of 0.9.239's classes against the branch's, the default city and Rotterdam: the eight CSVs of
each byte for byte the same, and the printed report the same but for its clock times. So no ensemble.

## 4. The harness: HeldQuotesCheck (new, about 40 s, in `AllChecks`)

Six sections (its header). **Red on main with the fixture**: main's path is the hold off (`readingOf()` null): a reading of a city short of
power runs 29 auctions of 16 different asks, so "a reading runs one auction for one paper" and "reads the bidders once" are red; with it, 16.
Section 2 warms the quotes and changes every thing they read (a bond sold, an order placed, buildings and a wind farm stood, ground, the
yard, a till, the families' savings, the bank's capital, the world's deposits, a sudden stop, a month), asserts that it moved one of them,
that each of the five was moved by one, and that the next reading's are the bare ones. Section 5 is three cities of 24 months
(one of 1900, unfitted, where a proposal's pricing reads a template as it stands) whose passes order and borrow (one twice in one pass),
every quote compared: 3,422,459. Two keys (an auction's line, the bidders' months) are red through the reading asked directly, for no town here
has two lines of one term.

**Mutations: 36, every one red on the final class** (a copy of the class compiled over `target/classes`; `mut.py`, the list in
`mut-final.txt` and each run's whole log in `mut/NAME/log.txt`, in the scratch folder; all 36 run again after the review, the first
34's `mut.txt` being from before the figures were held): the hold off; never
ending; ending only without an exception; each of the six auction key fields, the bidders' months and face, the order's template and count,
the figures' name dropped; the proposal's and the licence's pricing not set apart; a nested reading its own; another city's read held; the outer lost; a bare
reading held; shared between threads; each of the four not held; **the hold opened over the whole pass** (red in section 5 alone: it is the one
that shows a quote held past an order); the bound at par, at fair for a reopening; the least rate the last month's; each of the bound's guards gone;
always read and never read; the plain pricer in `Game`.

## 5. Calls taken

- ★ **Held for a reading, not for the pass or the month.** A pass-wide hold needs a stamp of everything an auction reads (the pass sells
  and orders), the thing that goes stale; a reading changes nothing (the same premise as `NewUnit.heldWhile()` and `Warrant`) so it ends
  instead. A pass-wide hold would save about 2% more of Ersia's month.
- ★ **The dearest price's table is kept** and only skipped where it cannot matter; the sale with it and without are compared to the bit over
  14,652 sales of four curves, both sides met.
- The builders' output is not a quote, but the same find-it-again in the same reading, and a third of what the played city's pass had to give.
- **Left**: the played city's pass is still a third of its month (`supplyDemand` 15%, `runningChange`'s roads 9%, the job fill
  rate 5%, none of it one repeated figure): queued as AP12.

## 6. For the manual

Nothing. Ersia's months play faster; no rule, figure or screen changed.

## 7. Checks

REV-AP10 (a stranger, read-only): SHIP at 2d760c427, no P1, five P3s: the comment in `Auction` that named the wrong harness (mended), the
mutations not run on the final class (run again: above), two keys guarded by the reading alone (left, said above), no 1900 city in section 5
(one added), no town under 600,000 timed (left).

`./batch-check.sh --fast` clean (compile, maps, Stale 0 firm, tree). Named, on the laptop (the box had SW2's ensemble and NGR1's dry run), exit
3, 19 run (StaleCheck and BridgeMapCheck among them): HeldQuotesCheck, AuctionCheck, IssueCapCheck, AutoBuildCheck, WorksFinanceCheck, BuildAdviceCheck,
BuildCardCheck, EssentialWorksCheck, PowerPlanCheck, NewUnitCheck, AskProceedsCheck, MapCheck, PowerWiresCheck, DeterminismCheck, IslandLinkCheck and
the rest green; RoadCheck red on main's two FS12 lines alone (`known-reds.txt`, rows 38 and 39). MapCheck's five soft timing assertions and
AutoBuildCheck's one OBSERVED path are the loaded laptop's and the fixture's, neither counted. `sh tools/pick.sh` says ALL (`AllChecks`
edited), so a dry run is owed; review for threading (`ThreadLocal`, `AtomicLong`, `LongAdder`). **Owed still: the timing on the gate box when it is free**
(section 3 says what was measured on what).

Logs and probes: `C:/Users/Jerus/AppData/Local/Temp/ap10-scratch` (`src/`, `run.sh`, `same.sh`, `mut.py`, `mut.txt`, `jfr/`, `played/`).
