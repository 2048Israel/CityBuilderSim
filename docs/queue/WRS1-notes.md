# WRS1: a lot's sale takes whole rows, oldest first; a seller who must cuts to the market

The brief: QUEUE.md's WRS1 row and `docs/queue/SSP1-notes.md` Step 3. Jerus, 12-11: "Move wrs1 closer, thats
important"; his aim, 12-09: a month that costs in proportion to the city.

**Every price kept, except that a seller who must sell cuts an ask stranded over the market down to the class's
market point.** That is the brief's "every price kept to the bit", as the orchestrator restated it on 12-11
(10:22) on the measure below. REV-WRS1 (P1, 12-11) narrowed the cut: a spare home's owners and a trader live on
and nobody has defaulted, so their row is cut no lower than the point that pays what its homes owe
(`HomeMarket.owesPoint()`), and no cut sells them short.

## 1. The brief's account against the source: the cause differs

The brief: a sale takes a share of every row (pro rata), so a row never empties; whole rows, oldest first, would
bound them. Built first (8e6cbbaca, `HomeMarket.sellLot`) and measured on KeptCheck's city on the laptop (probe
`target/wrs1/probe/.../WrsProbe.java`, minimum wage at the going rate, main and the batch side by side):

| month | main rows | whole rows alone | ask / quote, whole rows alone (median, 90%) |
|---|---|---|---|
| 929 | 333 | 22,337 | 1.65, 4.05 |
| 1,129 | 4,431 | 143,837 (1,158 homes) | 11.8, 36.9 |
| 1,229 | 50,750 (377 homes) | 147,681 (729 ms a month, wall) | 293, 946 |

Whole rows alone did not bound the rows. **The measured cause:** in a falling market a seller's rows keep their
own schedule (MARKDOWN, 1% a month) over the market and stay unsold, while each month its fresh homes enter at
the market as a new row (`entering()` joins only within JOIN_STEPS points). The rows grow with the months of
decline times the sellers: 2,757 sellers holding 52 rows each at 1,129, 94,323 rows listed 60 to 239 months.
The pro rata only slowed it. I built to that cause and said so to the orchestrator, which said go on (12-11,
10:22) with the five conditions below.

## 2. What changed

- **`HomeMarket.sellLot`** (new; `close()` and `closeBatch()` call it): a lot's rows are sold whole, oldest
  first (months listed, `Cohort.age`); rows listed as many months share what is left pro rata. Each row is
  paid its homes at its own ask: a lot is one ask to the bit, and the money is split by homes, the last row
  taking the remainder so the gross is paid to the cent. `settle()` and `settleRemnants()` are main's.
- **`HomeMarket.markAsksDown`**: after the month's step, `if (market > 0 && c.ask > market) c.ask =
  min(c.ask, max(market, owesPoint(c)))`, with `market = struck(key)` = `gridFloor(quote)`, booked in
  MARKDOWN_COHORTS with the step. Cohorts only: Real Estate's exits keep their schedule.
- **`HomeMarket.owesPoint`** (REV-WRS1 P1): for a SPARE or TRADE row, the least grid point that pays what each
  home will owe at its next sale, as `soldShort()` counts it (the balance and every claim), with the next
  month's `accrue()` (the interest on `rateWeight`, the class's tax, fee and owner's cost) added; 0 for the
  other kinds. The floor binds the cut only: the row's own schedule, main's 1% a month, still walks its ask
  under its debts while it stays unsold, as on main, and a sale there is main's `soldShort()`.
- **`HomeMarket.holdQuotes(boolean)`**: a harness switch, package-private and not saved; `strikeTrades()`
  leaves each class's quote where the harness set it.
- **Harnesses:** HomeRowsCheck (new, sections 1-10, in AllChecks after RES5Check); RES5Check's fixtures held
  (sections 3, 18, 19 and `joinedMonths`) and 19's leaver restated; PackageCheck section 8's fixture
  restated (section 4 below). HomePowerCheck 11 (i)'s known-reds row names BTL1 (REV-WRS1 P2: HL2 filed the
  same premise there, so one batch owns it).

## 3. The five conditions

**1. Who counts as a seller who must.** The cohorts, `HomeMarket.Kind`, every one a vacated home whose
household no longer lives in it (`takeIn()` moves the titles off the households):
- ESTATE, a dead owner's home sold by the estate: probate. An executor sells at the market; Cal. Prob. Code
  §10309, a private sale at no less than 90% of an appraisal made within a year.
- OUTBOUND, a leaver's home: relocation. An employer's relocation buyout is at the appraised value.
- DEFAULT, the lender's foreclosed home (REO): listed at a broker price opinion and cut while unsold. HUD's
  homes are sold the same way.
- These three are forced sales, and forced sales go at a discount: Campbell, Giglio and Pathak 2011 ("Forced
  Sales and House Prices", *AER* 101(5)) find about 27% after a foreclosure and 5 to 7% after a death. They
  are cut to the market whatever is owed; a short sale there is the lender's loss or the estate's, as on main.
- SPARE (the spare home of two households that became one) and TRADE (the old home of an owner who bought
  the next, HO2): vacant and carried beside the home lived in, by owners who live on in the city and have
  not defaulted. **They are cut, but never under what their homes owe** (REV-WRS1 P1, `owesPoint()`). An
  owner in negative equity holds the ask over a falling market: Genesove and Mayer 1997 ("Equity and Time to
  Sale in the Real Estate Market", *AER* 87(3)) find owners with high loans to value list higher, sell later
  and get more when they do; Genesove and Mayer 2001 (*QJE* 116(4)) find loss aversion does the same. HO2's
  own ★ in HomeMarket (the trader's javadoc) says it: "negative equity locks an owner in". Cut under the loan,
  main's `soldShort()` would make them pay the gap from their savings and re-borrow the rest on a home that
  is gone. HomeRowsCheck 10 asserts it (below).

A household that lives in its home is never a row: no cohort holds an occupied home. **The seller that can
wait** is Real Estate's exits (`Exit`, ORDINARY and DISTRESSED alike). Their homes stand tenanted, keep their
tenants and their bills, and earn rent while listed (`exit()`'s javadoc). A stranded exit ask keeps RES5's
schedule, a point a month, uncut. A DISTRESSED exit is a forced seller too, Real Estate's distress rule
selling, and it is not cut: the cut is the vacant homes' (the cohorts), and a distressed exit's homes are
tenanted and earning while they wait. That is a call (section 5). Its rows do not regrow: an exit row is one per class, intent and ask (no
cell, no insured), and `exit()` never lists more than Real Estate's titles not already listed. Measured: 5, 5
and 4 exit rows at months 929, 1,129 and 1,229 on the batch, against 0, 2 and 18 on main.

**2. Down only, booked as markdown, money conserved.** The cut is `min(ask, max(market, owesPoint))` after the
step, so no ask rises. It goes through the step's own line: `add(MARKDOWN_COHORTS, homes x (was - ask))`. HomeRowsCheck 7
asserts, for each of the five kinds: a row over the market asks exactly the market point after the month (raw
bits); a row under it steps one point and is not cut; no ask rose; the asked value's fall equals the month's
MARKDOWN_COHORTS (3,248.915 in the fixture); and no money moved (Real Estate's cash, the households' savings
and the bank's mortgages are unchanged by the markdown). HomeRowsCheck 9 raises the held quote 20% a month
for six months, and no row's ask rises in any month.

**3. Not SSP1's bound.** SSP1's reviewer rejected a bound that joined a ninth row to the nearest row at
*that row's* ask, lifting an old ask across any gap, and through repeated meetings losing each home's
lifetime markdown bound. The cut joins no row to another's ask. It lands on the class's market point, the
grid point at the quote (HomeRowsCheck 7: with a second seller's row standing between the old ask and the
market, the cut row asks the market point, not that row's ask), and it moves only down. Rows of one seller cut
to one point meet in `rekey()` at an ask equal to the bit, as RES5's rows always have. The markdown history:
months listed (`age`) run on through the cut (HomeRowsCheck 9), as an MLS listing's cumulative days on market
carry through a price change. That holds for a row that meets nothing. Where the cut lands on the seller's
fresh row at the market point (its homes taken in that month), `rekey()` meets the two and `absorb()`
homes-weights their months (`monthsOf()`): the row's months are the mean, so the oldest-first order then ranks
the mean, not each home's own months. That is main's rule for any two rows that meet, and it keeps the homes
times months listed, the sum COHORT_MONTHS_SOLD books as they sell, to a rounding. The schedule resets at the cut, as a repriced listing's does: from the cut the
home's own schedule is `min(own x (1 - MARKDOWN), quote)`, cut again 1% a month while unsold (a spare home's
or a trader's, `min(own x (1 - MARKDOWN), max(quote, what it owes))`). RES5Check 19
holds every leaver's home within JOIN_STEPS of that schedule, every month of a falling year and a walk.

**4. RES5Check 19's restatement.** The old form asserted each leaver's intake steps one grid point a month on
its own schedule, never otherwise, through a year whose market fell 4% a month: a leaver asking over a market
that had fallen under it, month after month. That is the stranded row that grew to 50,750 on main. A leaver
prices to the market (relocation at the appraisal), so the leaver's expectations now read "each intake its
entry less a point a month listed, or the market's point". Two new assertions show the cut happens: it cut
the leaver in 12 of the falling year's 12 months, and the leaver's rows at the year's end (15) are no more
than at its start (20) plus JOIN_STEPS + 1. Every exit expectation and every other RES5 assertion stands as it
was: labels, thresholds, constants. Sections 3, 18 and `joinedMonths` changed only their fixtures. Each
states a held quote as its premise ("at a quote held two years", "the quote's rise"), yet main's
`strikeTrades()` leaned the 50x quote they set about 8% back within the month. With the cut, that lean put
the market under their rows. `holdQuotes(true)` gives them the premise they state.

**5. Main and the batch measured alike.** KeptCheck's city on the laptop, main (f8bf3cd03's classes) and the
batch with the floor (d89a6f8b2's) run side by side on 12-11: main 12:47 to 12:50, the batch 12:47 to 12:51
(its first start failed loading a class and it restarted with main at month 229, so its last window ran
partly alone; CPU is the fairer column there). Each window runs from the stop before: the month's ms wall and CPU (the playing thread), and the cohorts' ask against their
class's quote. The column "cut alone" is the batch before the floor (26f641ce4), run beside main at 10:56.

| month | people (main / batch) | rows main | rows batch | rows, cut alone | ms a month, wall / CPU: main | batch | ask/quote median (90%): main | batch |
|---|---|---|---|---|---|---|---|---|
| 129 | 1,735 / 1,735 | 120 | 120 | 123 | 109 / 107 | 114 / 110 | 0.974 (0.982) | 0.974 (0.982) |
| 229 | 2,483 / 2,483 | 456 | 445 | 182 | 108 / 106 | 109 / 106 | 0.956 (0.966) | 0.958 (0.965) |
| 429 | 4,884 / 4,899 | 283 | 251 | 337 | 113 / 108 | 110 / 106 | 0.988 (1.011) | 0.981 (0.996) |
| 629 | 8,811 / 8,232 | 673 | 507 | 873 | 154 / 148 | 153 / 147 | 0.948 (0.967) | 0.983 (0.984) |
| 729 | 11,556 / 11,900 | 972 | 1,667 | 1,168 | 185 / 177 | 203 / 193 | 0.977 (1.105) | 0.969 (0.998) |
| 929 | 14,371 / 12,967 | 333 | 3,397 | 977 | 196 / 186 | 196 / 182 | 0.958 (0.999) | 0.738 (0.997) |
| 1,129 | 21,472 / 18,743 | 4,431 | 1,801 | 2,503 | 226 / 213 | 256 / 241 | 1.018 (1.126) | 0.998 (3.627) |
| 1,229 | 17,133 / 16,664 | 50,750 | 1,526 | 1,154 | 274 / 256 | 225 / 215 | 2.021 (3.288) | 0.999 (97.7) |

**The floor's cost in rows: they regrow, for traders under water.** At 1,229 the batch holds 1,526 rows
against 1,154 with the cut alone and main's 50,750. The 1,229 city read back (probe
`target/wrs1/rows/.../WrsRows.java`): all 604 trade rows ask over the market and owe more than it: over the market,
walking down from their debts. 590 of them have been listed five years or more, and they hold 2.27 homes in all, in 28 cells. Every
estate's, default's and leaver's row (922) is at or under the market. That is 266 rows a home against main's 135 at
1,229: main's stranded row again, the age-driven shape, confined to traders under water. HO2 lets no owner under water trade, so a trade row enters with equity and
goes under only as the market falls after it. Each month of a fall then strands that month's row over the
market, a row a month for each trader under water. Such a row walks its own 1% a month (the floor binds the
cut, not the schedule), so it comes down to the market in time, or the market comes back to it. Where it
asks 97.7 times the quote (the 90th percentile at 1,229, the quote fallen far under the traders' loans), that
walk is 456 months, 38 years. A real owner that far under water has a way out the model lacks: at about 62%
negative equity the median owner defaults strategically (Bhutta, Dokko and Shan 2017, "Consumer Ruthlessness
and Mortgage Default during the 2007 to 2009 Housing Bust", *J. Finance* 72(6)); a spare or trade row has
no path to default. That gap is main's (its rows walked their schedule over the market too), and it is a
follow-up only if a player sees those asks (section 6). The rows' peak, 3,397 at 929, is the estates' and defaults' (2,885 of them), the path's: the
quote rising past rows that only go down (below). At 1,129 the batch's month cost more than main's (241 ms CPU
against 213, at fewer people and fewer rows), so that window is not the rows either. At 1,229 it cost 215
against main's 256.

With the floor the rows part from main's by 229 and the people by 429; with the cut alone the people had
parted by 129, and the floor's one difference is the spare and traded rows under water it holds. Any change
to who buys moves the paths. The ensemble judges the paths.

**Down only, against a fresh appraisal.** A row cut to a fallen market stays down when the quote recovers, until
it sells or its schedule takes it lower: the median ask 0.738 of the quote at 929 with the floor (0.691 at 1,129
with the cut alone). A real REO or estate is repriced both ways, on a fresh broker price opinion or the
probate appraisal within the year, and would come back up with the market. Here it does not, by the
brief's "down only" (condition 2); its homes are the cheaper for it while they wait.

**Past 1,229: no plateau low in KeptCheck's city, one row a seller in LongPlaytest's (REV-WRS1 r2, P2).**
Probe `target/wrs1/long/.../WrsLong.java`, on the laptop, main's classes and the batch's side by side from
13:10 on 12-11.

KeptCheck's city: `probeTodayCity()`, the wage pinned, played to 600 as `KeptCheck.playedCity()` plays it, then
on by `probePlay()` towards its last month (7,377 in R3b-R's laptop log). KeptCheck's sections, which act on the
city past 600, are not replayed, so the path past 600 is the probe's. Rows (homes, rows a home), then people and
ms CPU a month over the window before:

| month (batch / main) | batch | main | people batch / main | ms CPU batch / main |
|---|---|---|---|---|
| 1,234 / 1,234 | 1,646 (254, 6.5) | 8,329 (87, 95) | 7,534 / 20,871 | 172 / 190 |
| 1,734 / 1,734 | 45,423 (1,356, 34) | 100,600 (555, 181) | 6,526 / 15,277 | 229 / 346 |
| 2,233 / 2,234 | 91,635 (1,536, 60) | 95,675 (784, 122) | 6,552 / 15,100 | 311 / 583 |
| 2,734 / 2,731 | 136,350 (1,562, 87) | 34,155 (1,890, 18) | 6,796 / 13,737 | 342 / 441 |
| 3,233 / 3,231 | 137,233 (1,557, 88) | 36,788 (3,403, 11) | 6,975 / 13,767 | 373 / 380 |
| 3,731 / 3,731 | 106,079 (1,362, 78) | 87,722 (4,527, 19) | 7,456 / 13,841 | 384 / 510 |
| 4,234 / 4,231 | 31,543 (1,890, 17) | 193,463 (5,532, 35) | 8,137 / 13,976 | 348 / 781 |
| 4,731 / 4,731 | 66,124 (2,672, 25) | 316,839 (6,557, 48) | 8,118 / 19,248 | 309 / 1,522 |
| 5,231 | 96,997 (3,155, 31) | | 8,135 | 355 |
| 5,731 | 103,107 (3,443, 30) | | 7,844 | 370 |
| 6,231 | 104,531 (3,543, 30) | | 8,495 | 387 |
| 6,731 | 93,649 (3,835, 24) | | 7,853 | 426 |
| 7,231 | 140,080 (4,621, 30) | | 7,477 | 686 |
| 7,382 | 145,746 (4,568, 32) | | 8,815 | 981 |

From month 1,700 the rows swing **on both trees**: between about 30,000 and 146,000 on the batch to its last
month, 7,382, and from 34,155 to 316,839 on main by 4,731. They plateau low on neither. The batch's peak, 137,233 at 3,233, is 60,933 estate rows and 74,346 default rows, none over the
market, 58,208 and 71,528 of them listed five years or more; 130 trade rows. Main's peak, 100,600 at 1,734,
stood over the market (100,434); its 87,722 at 3,731 stood under it, as the batch's do. So the batch removed
main's stranded row over the market and left a second shape that main has too: **rows under the market that
do not sell and do not meet.** KeptCheck's city holds 6,500 to 8,100 people (main's path 13,700 to 15,300),
with 1,356 to 3,155 vacated homes listed and few buyers for them. Real Estate buys none in a class it is
selling out of (`realEstateBuys()`). The likely mechanism, read from the shape and not yet traced row by row:
each seller's month of intake (a fraction of a home) enters at the market's point, its older rows walk down
1% a month in step, and a month in which the quote rises more than a point leaves the fresh row more than
JOIN_STEPS over the last, apart for good. The month does not follow the city: the batch's CPU at about 7,000
people went from 172 ms (1,646 rows) to 373 (137,233 rows). **Queued: WRS2**, a seller's rows under the market
meet (the ship file).

Past 3,731 the two part. Main's rows climbed to 193,463 (4,231) and 316,839 (4,731), 57,589 and 48,808 of them
over the market, its month 781 and then 1,522 ms CPU at 14,000 to 19,000 people; its run went on past these
notes. The batch's stayed between 31,543 and 145,746 to 7,382, its estate and default rows all under the
market. Its traders' rows over the market came back late: 45 at 6,731 and 5,646 of 140,080 rows at 7,231, all
held at their debts, then 3,004 of 145,746 at 7,382, 2,974 held (26,120 trade rows on 214 homes, 22,691 of
them listed five years or more). That is the floor's cost in this city, about 2% of the rows at the end:
traders under water, over the market, walking down from their debts. The batch's month rose to 686 and 981 ms
CPU in those last two windows (7,477 and 8,815 people, wall 1,186 and 1,550 under a dozen builders), more than
its rows account for beside 3,233's 373 ms; not traced.

LongPlaytest's run (its own founding and seed, its 2,400 months and audits; `monthObserved`, every 100 months):

| month | rows batch (homes) | rows main (homes) | people batch / main | ms CPU batch / main |
|---|---|---|---|---|
| 2,000 | 538 (0.02) | 502 (0.09) | 1,788,913 / 2,061,600 | 891 / 1,132 |
| 2,100 | 335 (0.01) | 5,455 (23.8) | 2,106,844 / 2,032,096 | 572 / 746 |
| 2,200 | 1,023 (1.94) | 1,303 (1.74) | 2,810,934 / 2,590,930 | 560 / 744 |
| 2,300 | 1,132 (6.42) | 2,282 (75.4) | 3,107,150 / 2,936,240 | 524 / 633 |
| 2,400 | 913 (73.9) | 1,228 (0.97) | 4,595,610 / 3,385,744 | 3,795 / 1,167 |

Here the rows plateau: at most 2 a seller on the batch through 2,000 to 2,400, a few hundred to about a
thousand rows in a city of millions. Before 2,000 the batch's rows peaked at 19,941 (month 1,000) and 17,906
(1,300), against main's peak of 5,640 (1,000), all under the market and dust (49 and 20 homes). The last
window's 3,795 ms is the path's, the batch's city 36% larger and its rows 913. The batch's LongPlaytest
passed (all checks, exit 0).

## 4. Checks

- `./batch-check.sh --fast`: exit 0 (compile, maps, Stale 0 firm).
- On the box: HomeRowsCheck 107 checks, 0 failed; RES5Check 142, 0; HomeMarketCheck 1,718, 0;
  HousingViewCheck 559, 0; SaveFileCheck and ReadPathCheck all passed.
- HomeRowsCheck red on main, as built: sections 1-6 fail 12 checks on main's pro rata; 7-9 fail 12 without
  the cut. RES5Check 19 fails 4 without the cut.
- **REV-WRS1 P1, on the laptop with the floor** (the box held HL2's dry run): HomeRowsCheck 123 checks, 0
  failed; RES5Check 142, 0; HomeMarketCheck 1,718, 0; PackageCheck 0 failures; HousingMarketCheck all
  passed. HomeRowsCheck 10 stages a spare home's and a trader's rows with loans 0.9 times the first quote held,
  a spare home's at 1.2, and an estate's and a default's at 0.9, then the quote 30% down. The two under
  water ask the least grid point over what each home owes after the next month's accrual (1,258.648 for
  1,246.628 owed; the point under it 1,246.061), over the market (949.926) and under their schedule; the
  deeper keeps its schedule; the estate's and the default's ask the market. Each of the first two is then sold
  whole to Real Estate at its ask (1,887.972 for 1,869.942 owed): nothing from savings, nothing owed still,
  the owners' net the 18.030 over. Without `owesPoint()` (a mutation, the floor 0) section 10 fails 10: the
  rows ask the market, and the trade sells for 1,424.889 with 445.053 paid from its owners' savings.
- **PackageCheck 8** ("a home destroyed on vintages no package owns"): red with the cut (main, and whole rows
  alone, green; three trees on the laptop). In the owner village, households now buy, in the three played
  months, homes the sellers who must sell at the market, of the very template the fixture burns. They buy on
  the new insured contracts 19 and 20, which the bank then packages, so 2 live packages stood on the lost
  positions' contracts. That is real behaviour, and the fixture had assumed it away. Choosing a template
  nobody bought in the three months found none: with the cut, households bought every template they owe on
  (5 of 5). So the fire now comes before the three months of buying, not after. The section's own javadoc
  says "the vintages are made by when the fire comes", so the lost positions carry loans on the old contracts
  alone by construction, and the buying and the bank's five months of selling follow as sellingCity() has
  them. Restated, it is green on both trees (laptop, 372 checks, 0 failed, main's classes and the batch's):
  the lost positions sit on contracts 0-13 in both, none under a live package, with 5 packages (main) and 6
  (batch) on the others.
- **HomePowerCheck 11 (i)** premise ("played to the month it opens, a House more stands"): red with the cut,
  green on main and on whole rows alone. Probe `target/wrs1/hp/.../WrsHouse.java`: the 1930 village's builders
  have 1,182 points at every post and **0 after repairs** (main's village: 2,464 and 214). The quoted House
  (0.0025 months at every post) does not advance. Main's latent fault: the card quotes the crews at every post
  while the order's month has today's crews less the repairs, the premise HL2 filed to BTL1 ("the quote's
  crews against the first month's", `docs/queue/BTL1.md` on HL2's branch). It passes by name: the ship
  file's known-reds row names BTL1 (REV-WRS1 P2; it named FCX1 at first, and FCX1's brief is main's again).
  HL2 makes HomePowerCheck green on its own path; when main has HL2, the merge reruns HomePowerCheck and the
  row stays only if 11 (i) is still red there.
  - **On main with HL2** (0.9.316, merged 12-11 18:50): HL2 dropped its row when its final model passed on the
    box (month 363 of 363, Houses 725 to 726). The merge here: `./batch-check.sh --here HomePowerCheck
    AutoBuildCheck StaleCheck`, exit 3, 11 (i) red alone (month 362 of 362, Houses 704 to 704; 1 of 159). The
    row stays, worded against HL2's removal, and BTL1's brief keeps WRS1's line. AutoBuildCheck green, its
    terminal line OBSERVED (the merge's decades city, 15,877 people, ordered none; 6,750 read, 270 terminals, 54 passes, 0 taken).
- The pick is ALL (AllChecks gained HomeRowsCheck's line): 320 harnesses, left to the dry run as R3b-R did.
  Named besides, every other harness that reads HomeMarket, on the laptop (the box held HL2's ensemble):
  HousingCheck, HousingMarketCheck, MoneyPagesCheck, ParkingCheck, WholesaleFundingCheck and LongPlaytest
  (2,400 months audited), all green (exit 0).
- **The 80**, on the box at 165735b13 (main 0.9.314 merged) against 0.9.313, 12-11 14:31 to 15:01: PASS,
  hard 10 of 10 (M1 and F1 in every policy), 23 of 26 in all; committed as `docs/ensemble/WRS1.md`. One
  verdict changed, AUTO2 A3 (info), PASS to FAIL: seed 14's year-on-year stood under -10% for 12 months
  from month 2,359 (12 fails, 11 passes; lowest -13.3% at 2,365), its people rising from 3.66 to 3.88
  million through it. Main's last fourteen baselines' longest spells ran 5 to 19 and failed at 13, 16 and
  19, so 12 is main's spread. **R2** (HIGH, unemployment minus its twin, info): median -0.01 points [-1.70
  to 5.71] against 0.9.313's 0.26 [-0.72 to 3.84], FAIL as main's last three (0.16, 0.20, 0.26); the
  median of +0.50 last passed at 0.9.303's 0.56. The 15% rate raises the HIGH city's unemployment over its
  twin's by nothing at the median here, by a quarter point on main: unmoved in kind. A2 fails as on main
  (22 months against 19). The people, by `tools/ensemble/README.md`'s "Reading a lag": AUTO2's final
  median 0.96 of the baseline's (4.76 million against 4.95), ZERO_SLACK 0.87, SHOCK 0.84, HIGH 0.97,
  ZERO_HOT 0.99, T1 at month 771 against 757; all within 1.5x, which says nothing.
- **The 80 again**, on main with HL2: on the box at fb9875e8c (label WRS1b) against 0.9.316, 12-11 19:34 to
  20:03: PASS, hard 10 of 10 (M1 and F1 in every policy), 23 of 25 in all (one vacuous, one retired);
  `docs/ensemble/WRS1.md` replaced by it. Two verdicts changed, both info:
  - **AUTO2 A3**, PASS to FAIL: 1 [0 to 21] against 0 [0 to 8]. Seed 0 under -10% year on year for 21 months
    from month 2,356 (lowest -16.5% at 2,365; its people 4.52 to 4.89 million through it), seed 6 for 14 from
    2,359 (-14.1% at 2,365). Every seed of all three runs read (`target/wrs1/a3w.py`, on the box for main's)
    dips at month 2,365, main's 0.9.316 as deep at the median (lowest year on year from 2,340 to 2,390:
    -8.2% there, -7.9% here, -7.8% in WRS1's first 80); main's seeds that crossed -10% left it within a
    month at 0.9.316, but main's 0.9.303 (MA3f) ran seed 8 under it for 16 months from 2,359 (-14.5% at
    2,365). The first 80's seed 14 was 12 from 2,359. The tail is main's event: 21 is 1.3x 0.9.303's 16 and
    1.1x the 19 of 0.9.276 and 0.9.282, whose runs are gone from the box. Within 1.5x, which says nothing.
  - **HIGH R2**, FAIL to PASS: median 0.99 points [-0.17 to 6.66] against 0.9.316's 0.18 [-4.18 to 6.03].
    WRS1's two 80s read -0.01 and 0.99, around main's last four (0.16, 0.20, 0.26, 0.18): noise of 16
    seeds, unmoved in kind.
  - A2 fails as on main (25 months against 20). The people: AUTO2's final median 0.97 of the baseline's
    (6.42 million against 6.63), ZERO_SLACK 1.08, ZERO_HOT 0.86, SHOCK 1.07, HIGH 1.21, T1 at month 758
    against 781; all within 1.5x.
- **The second ALL dry run's two new reds** (box, bb0c8ef2c on main d88d62449, `cbs-gate-WRS1-kOSXw2Ef`, 12-12
  02:28 to 03:03, suite 2,122 s; the first whole suite on FRZ1's code): PackageCheck 8, "the owners paid all
  they owed ..., and the rows paid interest and lost loans", and PromisesFlowCheck 4, "the subsidies paid
  nothing and were named ... with none protected 6 of 6 and 2 of 3". Neither is main's: on the laptop
  d88d62449 runs both green, and this tree reproduces both reds to the box's digit (`target/wrs1/two-*.txt`).
  Both were green in the first dry run, before HL2.
  - **PackageCheck 8** ("a home destroyed"): the fixture asks the lot to pay over 100 x TIGHT of interest. On
    main the template's seller rows include four that have stood months unsold, owing 1.5e-7 to 6.3e-7 of
    interest each (`HomeMarket.accrue()`, a month's `rateWeight / 12`); here a lot's sale takes whole rows oldest
    first, so the rows left are its newest and owe about 1e-11 each (probe `target/wrs1/pk-*`). Before HL2 the
    owners' own arrears on the lost homes (1.3e-6) carried it; since HL2's merge they are 9.17e-9 on both trees,
    nearly all of the 9.2e-9 the lot paid here. Law (ii), the rows' interest waiting for the pool, read 2.9e-11 against its
    tolerance of 1e-9 here since the cut: nothing. Real behaviour (the oldest listings sell first, and their
    claims with them), so the fixture now causes its premise: the market stands `UNSOLD` = 6 months before the
    fire (`accrue()` six times, which moves no money), and the fixture asks the rows' interest of their own
    (paid less the owners' arrears) past 100 x TIGHT. Law (ii) then reads 7.85e-6 here, 9.33e-6 on main,
    each to 6e-21 of expected; a pool that got none of it would miss by 7.8e-6 against 1e-9.
  - **PromisesFlowCheck 4**: the playtest protects Construction afresh each pass (`LongPlaytest`'s player), and
    the harness takes it off after the month. The city of millions' first month, the town's stacks ten times
    over at once, Construction lost $46,215 and was paid it (probe `target/wrs1/pf/`: month 187, the two after
    it nothing); main's city made no loss there. A month the player's own protection paid is a protected month,
    drawn, so the law counts it apart (`sectorsPlayer`: none protected after the month, Construction alone taken
    off, its subsidy the whole of the promise to the cent, drawn and not named), and asks every month to be
    one or the other with at least one none-protected month in each fixture. Here 2 of 3 and 1; main 3 of 3.
  - Both mended harnesses green on both trees on the laptop (`target/wrs1/fix-*.txt`).
- **The dry run's one new red, AutoBuildCheck 3** (box, 85e390d32, `cbs-gate-WRS1-m4RL0WbR`, 12-11 16:14): "it
  builds nothing outside its remit (1 ...)" and "it buys ground only for its own held orders (1 of 32 not)".
  Traced on the laptop by the harness's own `decades()` with prints (`target/wrs1/ab/`, `auto-*.txt`), the batch
  against this tree with main's HomeMarket; both match the box to the digit (18,342 people and 77 orders; main
  13,512 and 60). Both lines are one order: month 497, at 19,675 people, the General cargo berths measure ordered
  one General Cargo Terminal on its payback, short of 476,013 sq ft, and bought 1,240,002. General cargo was
  108,787 t a month, 0.653 of the terminal's 166,667 against the 0.60 it needs (`Ports.WORTH_A_BERTH`); it
  jumped from month 495, when a Pulp Mill and a Fabrication Works opened. Main's city peaks at 0.176 and never
  orders one. The trees' first 11 orders are the same and they part by month 135. So it is the path, not the
  change: HomeMarket reads no port. The fault is main's harness's, and FR3's alone: the pass orders by
  `orderable()` since FR3 (a terminal on its payback), but no terminal was ever in `inRemit()` (Industry's until
  FR4, which the city does not build; out by name since), and the two checks read `inRemit()` alone.
- **The mend, with REV-WRS1 r3's findings** (r3: SHIP at 4d3e042e5, one P2, two P3). `mayBuild()` takes a remit
  building, or a terminal the same pass's steps ordered at least as many of for the port measure it serves.
  The old check failed every terminal, so the new one must not take the pass's word for it (P2): each ordered
  terminal is asserted to pay back at its count on its kind's tonnes no other berth takes (`paysItsWay()`,
  `Ports.payingCount()` with the order's own berths left out). One case is added to the review's formula, SL1's:
  `Ports.orderCount()` is at least one, so a Bulk Terminal may be ordered where only the smaller Bulk Berths pay
  back on the uncovered tonnes and the kind's whole trade pays back the terminal; `payingCount()` is 0 there and
  the order is right. General cargo has one terminal, so this city's order is held to the formula as written.
  Every pass that ordered something also asserts that nothing outside the remit that did not rise is taken:
  7,249 readings after 58 passes here, 6,125 after 49 on main's path (13,512 people, 0 port orders, green). It
  replaces 4d3e042e5's line read once before the first pass, which the second mutant below would have passed.
  - Mutants, each run once on the laptop on this city (`target/wrs1/mut*`): `mayBuild()` returning `orderable(t)`,
    red (289 taken: 5 terminals by 58 passes, less the one ordered); taking any ORDERED step, with no kind, cargo
    or name test, red (289); the payback asked for one more than the tonnes carry, red (1 of 1 not); the order's
    own berth counted among the others, red (1 of 1 not).
  - `./batch-check.sh --here AutoBuildCheck StaleCheck`: exit 0.
  - Left as main's, neither red: `noneOtherPays()` still reads `inRemit()`, so a port's hold skips the ranking
    walk and is taken as true (0 holds in this run); so does `theWalk()`. A terminal ordered to link an island
    goes to `linkSteps()`, not `steps()`, so it would fail here, as on main.
- **REV-WRS1 r4** (SHIP, two P3s, no re-review). The port lines cannot pass on nothing: the between-pass line
  counts the terminals among its readings and asserts them over 0 (289 here), and the first port order is
  `Observation.reached("fixture: it ordered a sea terminal")`, the payback law under it (main's path orders
  none and HL2's merge may move this one's). No run here reaches `paysItsWay()`'s SL1 branch (one Bulk Terminal
  where only Bulk Berths pay back on the uncovered tonnes): this city orders a General Cargo Terminal, and
  PortCheck's SL1 section (:621-654) proves the rule. `./batch-check.sh --here AutoBuildCheck StaleCheck`: exit 0.
- **PTW1** (queued; main's rule, r4's second P3). `Ports.payingTerminal()` tests the kind's whole trade with the
  berths standing in it. LongPlaytest's own run, replayed on the laptop with each terminal order printed
  (`target/wrs1/term/`, `term-*.txt`, 12-11 17:28 to 18:04), orders a Bulk Terminal on the trade alone with
  others of its name standing 6 times on main (months 1,517, 1,641, 1,792, 2,100, 2,144 and 2,145; 4.1% to
  56.5% of its month uncovered, 2 to 16 standing) and 3 times on this tree (1,774, 1,801, 2,354; 17% to 50%).
  A year on, the kind's berths were 90% to 100% busy each time, so in these cities it came early, not idle.
  The first Bulk Terminal on the trade alone (none standing: month 1,403 here) is SL1's rule and is left.

## 5. The calls

- ★ **Oldest first, ties pro rata.** Within a lot (one class, one seller kind, one ask) the rows are
  different sellers (cells, insured) or one seller's intakes. Price-time priority sells the longest listed
  first, and rows listed as many months share alike: an exchange's rule, pro rata for ties at one time.
- ★ **The cut lands on the market point, cohorts only.** Recommended over a cap on rows (SSP1's, rejected)
  and over cutting Real Estate's exits (tenanted, earning, able to wait), DISTRESSED ones included.
- ★ **A spare home's and a trader's cut floored at what they owe** (REV-WRS1 P1), rather than leaving their
  rows on their schedule: the cut still takes an owner with equity to the market, and one under water holds
  at its debts, as Genesove and Mayer's owners do.
- ★ **`holdQuotes` for RES5's fixtures** rather than restating their asks: they state a held quote as their
  premise, and holding it keeps every one of their assertions as written.
- ★ **PackageCheck 8 restated, HomePowerCheck 11 (i) passed by name**: the first is the batch's real
  behaviour reaching the fixture's premise; the second is main's quote of crews at every post (BTL1).

## 6. Left

- WRS2 (queued in the ship file): a seller's rows under the market meet (section 3 (5), "Past 1,229").
- PTW1 (queued in the ship file): a second terminal of a kind on what no berth takes (section 4).
- HL2 shipped (0.9.316) and main is merged; HomePowerCheck 11 (i) is still red there, so its row stays
  (section 4). The 80 again on that tree, then the dry run again (the pick is ALL).
- Scratch on the laptop: `target/wrs1/` (the probes, the class trees main, batch, final and p1, the A/B logs
  `ab-main.txt` and `ab-final.txt`, with the floor `ab4-main.txt` and `ab4-floor.txt`, the 1,229 city's rows
  `rows-floor.txt`, past 1,229 `lk-*.txt` and `lpt-*.txt` (probe `long/`), the House probe `hp-*.txt`).

## For the manual

The housing market's sellers who must sell (estates, leavers, the bank's foreclosures, spare and traded homes)
never ask over the market: a home left unsold as prices fall is cut to the market's price, and is never put
back up. A spare or traded home is cut no lower than what is owed on it: its owners hold out rather than sell
at a loss they would have to pay. Real Estate's own homes for sale, tenanted, keep their 1% a month markdown. A sale takes the
longest-listed homes of a price first.
