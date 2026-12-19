# GDV2 notes - GDP priced right and read over twelve months

Builder: Claude (Opus 5.5), headless, worktree `cl-GDV2`, branch `batch/GDV2`, cut from main `7c48f9c4d`
(0.9.359). The requirement: `docs/queue/GDV2.md` and its QUEUE row (Jerus, 2026-12-18, desk chat).

## Step 0: GDV1 reproduced on main, before any change

- GDV1's probe (`%TEMP%\cbs-kept-GDV1\gdv1\probe\Ensemble.java`, copied to `target/gdv2/probe/`) played
  main `7c48f9c4d` on the gate box in a scratch clone, `/home/jerus/cbs/scratch-GDV2`
  (`run-box.sh <commit> <tag>`, AUTO2 seeds 0-15 to month 600, 8 JVMs at a time, my PID 2079104),
  CSVs in `target/gdv2/main/`. Measures by `target/gdv2/measure.py` (GDV1's: sample sd of monthly log
  changes, months with GDP <= 0 dropped, median over seeds) and GDV1's own `cf.py` on seeds 0-7.
- **gdp_month, 16 seeds: 142.5% / 37.7% / 18.8%** (years 1-3 / 4-10 / 11-50), GDV1's figures to the digit.
- **cf.py, seeds 0-7: as booked 142.1 / 41.2 / 18.6%**; the crews' points at their 12-month median price
  141.7 / 25.6 / 15.1%; no crews' exports 142.2 / 31.8 / 15.0%: GDV1's table to the digit. So the young
  city (years 4-10) reads 41% and the grown (11-50) 18.6%, as the brief says.
- **fx, 16 seeds: 0.00% in years 4-10, 3.78% in years 11-50; 2.85% without the money reforms' resets**
  (|monthly change| > 20%). The rate is held through year ten in AUTO2, so only years 11-50 carry a swing.
- The twelve-month sum moves 12.2% / 5.1% / 2.9% a month; the crews' price a point swings 76% a month in
  years 4-50 and a sale abroad happens in 48% of the grown city's months.

## Step 1: the price of the crews' work abroad, then the contracts, measured

Every run below is the same probe, seeds 0-15 to month 600 on the box (`run-box.sh`), against main's above.
gdp_month is the sd of monthly log changes, years 1-3 / 4-10 / 11-50; "share" is a part's share of the
variance of GDP's monthly growth (GDV1's `parts.py`), years 4-10.

| run | what | gdp_month | gdp12 | fx 11-50 (no resets) | exports' share | sale months |
|---|---|---|---|---|---|---|
| main `7c48f9c4d` | | 142.5 / 37.7 / 18.8 | 12.2 / 5.1 / 2.9 | 3.78 (2.85) | 0.75 | 48% |
| po | the price alone (`6611d48de`, contracts off by patch) | 141.9 / **21.4** / **14.5** | 12.2 / 3.9 / 2.1 | 3.65 (2.97) | -0.01 | 51% |
| s1 | price + contracts, the share signed tapering to the knee (`6611d48de`) | 141.5 / 28.6 / 14.5 | 12.2 / 4.7 / 2.2 | 3.67 (2.91) | | 100% |
| s4r | price + contracts, every point signed, the term tapering (`ac48d4892`, readers off by patch) | 141.4 / 29.0 / 14.2 | 12.2 / 4.6 / 2.2 | 3.79 (3.00) | 0.01 | 64% |
| s5 | the batch: the price and the readers on the year (`d46fe4439`, 12-19) | 141.9 / **22.1** / **12.5** | 12.2 / 4.0 / 2.1 | 3.76 (2.92) | -0.01 | 51% |

- **The price** (`BuildingManager.exportPriceAtFounding()`): the standing city's mix in founding dollars at
  the month's rate. The crews' price a point swung 76% a month on main; 0.7% / 2.2% / 0.9% with it. The
  young city's swing falls from 37.7% to 21.4%, the grown city's from 18.8% to 14.5%, and the crews' export
  goes from 75% of the variance of GDP's growth in years 4-10 to none of it: with the price steady, a point
  is worth about the same on a home site or abroad, so the knee's stop moves points, not GDP.
- ★ **The contracts, built and dropped.** The brief asked for the sale on term contracts tapering toward
  the knee. Built two ways - a share of the spare points signed, falling to none at the knee (s1), and every
  spare point signed with the term shortening to nothing at the knee (s4r), the crews bound abroad leaving
  the city's month before its sites (a contractor's crews abroad are not on its sites) - both read 29% a
  month in years 4-10 against the price alone's 21%, in every one of the 16 seeds (per seed 22-34% against
  16-27%), and the same in years 11-50. The extra swing is home construction (its contribution 53% against
  43%): the crews bound abroad leave the home sites short for months after a large order, so the city's
  own building comes in larger lumps. With the price fixed the stop at the knee no longer moves GDP, so
  the contracts would buy a smoother export line at the cost of a rougher GDP, against the batch's purpose
  ("smoothing alone would only hide a wrong number" - here it adds one). Dropped in `023f313a9`; the
  measured code is in `6611d48de` and `ac48d4892` should it be wanted for the Trade tab's look.
- Not changed: the foreign crews' price for work at home keeps the on-site mix (`foreignTerms()`): that is
  the work the city buys from them.

## Step 2: the screens

- The Economy page's figures: PER PERSON (`Game.getGdpPerPerson()`) where THIS MONTH was, and NOMINAL, A
  YEAR (`NationalAccounts.getAnnualGrowth()`, the last twelve months on the twelve before, a dash under 24
  months) where MONTH ON MONTH (annualised) was, beside REAL, A YEAR; its line under the year says the real
  growth alone. The summary's ECONOMY head is the year (`/yr`), its "Monthly GDP" line gone; the time skip
  reports the year's GDP change; the graph's "GDP (month)" trace is gone ("GDP (yr)" stays) and its "GDP per
  capita (yr)" is a year over the year's people (`YearBook.gdpPerPersonYear()`), not a month times twelve.
- ★ Kept monthly on purpose: the Economy page's composition bar, its tiles and the alarms. They are what the
  month was made of, and the parts below them (the shops, rent, construction, stock, exports, imports) keep
  no twelve months of history to sum; a year of them would need a saved window. The headline figures are
  the year.

## Step 3: the model's readers on the year

- `EconomyManager.getMonthGdpOverYear()` = `getAnnualisedGdp() / 12`, the figure the strip shows and the
  debt is set against. Every model reader the brief listed takes it, found again with `Where`: the debt
  manager (`Game.priceTheDebtMarket()`, `debtManager.setGDP`), the bond buyers' readings (`Auction`,
  `BondMarket` x2, `Buyback` through `Game.bondReadings()`), the hot money (`CapitalFlows`), the foreign
  accounts (`ForeignAccounts.takeMonth()` at its three callers) and `Borrowing.effect()`'s rate after a sale
  (`rateOwing`), so the rate a sale quotes is the one the market publishes. No reader needed the month.
- ★ `ForeignAccounts`' trailing GDP was a rolling mean of the month; it is now the twelve-month figure as
  handed (a rolling mean of a twelve-month mean would trail by a year more).
- `Game.realGdp2015UsdYear()` (the partners' comparison) reads the year too.
- The lag is accepted (brief, point 5): a trailing year sits about 38% under the pace of a city growing 10% a
  month, as a real debt ratio does. Eurostat's EDP sets the deficit and debt against the calendar year's GDP,
  and its quarterly government debt against the sum of the last four quarters' GDP.
- Proved by `GdpOverYearCheck` (new, 44 assertions, 13 s): section 2, each reader equals the month over the
  year; a 40% burst on the last month moves the debt market's GDP by exactly a twelfth of it, and the
  city's spread by 2.0% where the one month would move it 28.6%.
- **The gains, measured apart** (s5 against po above: main changed no model code between them, so the readers
  are the whole difference; seed by seed, `target/gdv2/pair.py`): the price takes the young city's swing from
  37.7% to 21.4% and the grown city's from 18.8% to 14.5%; the readers take the grown city's on to 12.5%, lower
  in 12 of the 16 seeds, and leave the young city's where the seeds put it (22.1%, lower in 5 of 16). The young
  city's swing is its building in lumps, which no reader smooths. The fx swing does not move (years 11-50 3.78%
  on main, 3.65% the price, 3.76% both; 2.85 / 2.97 / 2.92% without the reforms' resets; lower in 9 of 16): the
  rate is held through year ten in AUTO2, and after it its swing comes from elsewhere than the GDP the flows
  read: a month that swung 14.5% in po, a year that swings 2.1% in s5, the same rate. Altogether 37.7% to 22.1%
  young and 18.8% to 12.5% grown.

## Step 4: GDP per person over the average population

- `NationalAccounts.getGdpPerCapita(averagePopulation)`, handed `Game.averagePopulationOverYear()`: the
  graph history's population over the same months (min(12, months recorded)). GDP per capita is GDP over
  the mid-year population (World Bank, WDI NY.GDP.PCAP.CD), the year's average. `GdpOverYearCheck` 4: the
  fixture's people averaged 65 over the year against 102 today, and the figure reads above the old one.

## Money units

- `NationalAccounts.redenominate()` already rescales its history, and `HistorySave` its series: a reform
  mid-year leaves the twelve months in today's money. `GdpOverYearCheck` 3: after a reform of 1,000 the year
  and the month over the year are S/1,000 to 1e-12, every reader with them, and the month after moves 10%,
  not a thousandfold; a city founded at 60 a US dollar (CUR2) reads a year's GDP exactly 60 times the plain
  city's. The crews' price abroad is in founding dollars, which a reform never moves, times the rate, which
  it does (`ForeignCrewsCheck` 8 and 11).

## The suite's reds (box, 2,717 s, 12-18) and what each was

Fifteen harnesses NEW red. Each traced on the branch against its merge base (4fe89162a), the fixture replayed on both
trees to the digit (three tracer agents, 12-18/19). None is a fault of the batch's code.
- THE LAW, restated: `BorrowCheck.liveMarket()` (and with it `BorrowScreenCheck`, `CalendarCheck`) reads the month of
  GDP over the year the debt market now publishes; `PartnersCheck`'s two real-GDP lines read the year as
  `Game.realGdp2015UsdYear()` does (bitwise, through the check's own `yearOfRealGdp()`).
- `ForeignCrewsCheck` 11: the rates city has no month played, so its foreign trade is off (`foreignTradeOn()` needs the
  builders' month); the section now reads section 5's played city and orders a Middle School onto its sites.
- A FIXTURE MOVED, re-caused (the checks kept whole):
  - `LongPlaytest`'s bond town, and `CopperRefiningCheck` (its child is LongPlaytest seed 1; exit 1 was only this
    fixture, every month audited): at m121 no household bond cleared the visible line (Restaurants' #26, 0.00195
    against 0.00207; main's two 0.0036 and 0.0117). The town is played on a month at a time, to 24, until one does
    (Construction's #4 at m125).
  - `PromisesFlowCheck`: the layoff's claimants were all hired again by m158 (main's band drawn in 1 of 6 months on
    0.004 of benefit); a second layoff before the 0.5% premiums (3 of 6).
  - `BondPremiumCheck` 11: seed 4's town never carries a premium to m224 on this path; seed 1 carries one in 119 months.
  - `AutoBuildCheck` 12: section 4's 30 orders, none borrowing, pushed the decades' borrowing passes out of the
    40-entry log; section 12 reads the decades' end, saved and loaded before section 4 plays on. (Main's own slip,
    not mended: `decades()` saves to slot 11, past `GameFiles.SLOT_COUNT`, so its copy never loads and it prints
    "borrowed -$4.87M".)
  - `FinancesPanelCheck`: at m80 resolving the town's bank took 1,009 from the treasury, which forced the foreign
    default (`Game.checkForeignSolvency()`) and wrote off the bond abroad; a town left owing nothing abroad owes one
    line again, with a fixture check that it does.
  - `MoneyPagesCheck`: m56-57 was the central bank's first month of lending at the window, so its Money part swapped
    a line of words for the table (106 nodes made); the Statement page waits until money is made and earned.
- CHECK REALITY, restated: `Village1900Check` 4. The village's crews sell ~900 spare points a month abroad at the
  standing city's price (0.106 a point against 0.063 on the sites' mix), so it paid main's m48 bond-funded roads
  (two Gravel Roads, 358.6 and ground) out of cash, 377 against 265 at m47. A treasury that can pays as it goes;
  the checks now read: roads paid that open by month 60, on a bond where the cash falls short (the observer's
  bond checks hold whenever one is sold), the interest on any bond paid; and cash a head NET of what each owes
  (main's village held more than its twin only on its bond's cash; the twin owes 830).
- MAIN'S LATENT FAULTS the moved city exposed, MENDED HERE (contract 5.3; the orchestrator, 12-19 00:35: "Mend
  both here. No queued rows: the queue is cut until launch, and both are narrow."):
  - `PlanCheck`: `DistrictPlan` let a + form inside an estate cell where a join's T meets a street laid on newly
    bought ground (district (0,0), cell 18, frame (79,72)); main's city never bought that strip (3,440 plots
    against 3,584). PX2 kept a + LATTICE from another; nothing kept one out of an estate cell. Now `shore()`
    refuses such a join as PX2 refuses one (`estatePlusToBe()`): a join's T inside an estate cell whose open side
    is on the cut waits for the ground. Only ground just bought takes a new street and no join meets a T, so
    every estate cell's join T stays a T. The city refuses 5 joins where it refused 2; CrossingCheck and
    JunctionCheck green.
  - `AlertsCheck`: past 16 reds the compact row had no give (UX23 took the +N fold away); the branch's city of
    millions shows a 17th, BUDGET (a month of land purchases, 80,940, a deficit), ending at 1420 against the needs
    bar's 1414. Now, past the room even compact, the whole row scales down from its left corner until its last mark
    meets the room (`AlertRow.shrinkToFit()`, 0.984 at 17 reds): no words, no fold, no mark cut, at any count.
    Gaps or the chip giving way save a fixed few pixels, which no count bounds. FirstHourCheck green.

## The merge with WRD1-C, and the suite after it (12-19)

- The laptop suite (the orchestrator's slot while the box was out of reach, 04:23-08:20, one harness at a time):
  118 harnesses on the branch before the merge, its only reds `HousingDoorCheck` and `OrderDoorCheck`, both
  main's in `gate.txt`. Stopped at a third when the box came back (8,200 box-seconds left, ten hours at its
  pace) and run whole on the merged tree on the box instead: 4,821 s beside CFW1's and PLN2's checks, two NEW reds, the rest
  main's known (`KeptCheck`'s Health line is CKP1's, its count moved from 25 of 26 to 26 of 27):
  - `AuctionCheck` (nightly tier; the pick names it), a FIXTURE MOVED, re-caused: with the buyers drained by
    bills, the callable 20-year bond's bids came to $81.9k against the $75.0k minimum, a sale, not the sliver
    REV-WGB1's lines read. The world's bid is `CapitalFlows`' appetite times the year's GDP, which the bidders
    now read (`Auction.worldAt()`). The fixture drains the callable the same way, sold while its quote is a sale:
    one sale, then $73.8k, a sliver; its lines after it (the call kept, nothing booked) hold.
  - `KeptCheck` 49, MAIN'S LATENT FAULT the moved city exposed, MENDED HERE: Construction's month page in the
    panel handed back 10,925 of 12,150 nodes over 25 months (89.9%; main 11,585 of 12,860, 90.1%, in CFW1's
    gate). Its strip kept each cell by its name (`SectorScreen.cellStrip()`), and two names carry the month's
    money, "Sold, $6.52M" and "Added here, $974k" (`SectorPicture.strip()`), so both cells were new every month,
    49 nodes of 486. Now a cell is kept by its lasting name, `IndustryPicture.Cell.key()`: the name without a
    figure after its last ", " or " ×" (the works' cells carry their count), a tail with no digit kept whole.
    Then (box, `d46fe4439`): 12,150 of 12,150 handed back, KeptCheck's only red CKP1's line; AuctionCheck green.
- WRD1-C (0.9.360) rewrote the Economy page's words. The merge keeps its words and the batch's figures: the
  line under the year is the real growth alone in its form ("Real growth ↑ 3.2% over 12 months"), without its
  "Nominal ... year on year" (the NOMINAL, A YEAR cell has it) or "this month · per person" (the head is the
  year, PER PERSON a cell of its own); `YEAR_INFO` in its style; `BooksPanelCheck` reads "Annual".

## REV-GDV2 round 1 (12-19), each mended red first

| # | the finding | the mend | red first |
|---|---|---|---|
| 1 | a main format-69 save loads one month's GDP into the market and the old FX mean | `readTheSave` gives both the month over the saved rolling year before the market is quoted (`ForeignAccounts.restoreGdp`, `DebtManager.setGDP` after `restoreMarket`); no format bump | GdpOverYearCheck 5: the old 69's market GDP 0.0152 against the year's 0.0127, the curve, the FX trailing GDP, the new save's arrays (4) |
| 2 | the real year deflated whole at the last index | `Game.realAnnualisedGdp()`: each month over its own index (`monthlyWindow("priceIndex")`), then to a year; PartnersCheck recomputes it so | GdpOverYearCheck 6 on a ramped index: 4,342,655 against 5,383,444 |
| 3 | Rankings' GDP per person over the final people | `CityMeasures`: nominal, real and household spending per person over `mean("population")` of the same window, short years too; the population row stays the latest | RankingsCheck 10: 4 FAILED |
| 4 | auction financing against the unscaled sum, the pane computing its own | `CentralBank.turnFinancing()` and `financedShare(year)`; `Game.financedShareOfGdp()` read by the expectations and `HoldingsRulesPane` | GdpOverYearCheck 10: 2% lent of a 4-month city's year added the premium |
| 5 | the skip report on unscaled partial years | both snapshots the annualised year | GdpOverYearCheck 8: 11.27 against 27.12 |
| 6 | Village1900Check's cash roads unchecked | both paths to the cent, nothing borrowed on cash, the queue and budget for every paid road; section 1b keeps the village before its first cash road with ground (m6) and replays it with a tenth of its cash: a bond, 152.25k face | free road work (one site in `processBuildOrder`, apart): 8 FAILED, the five cash roads and the bond's cash |
| 7 | MoneyPagesCheck skipped the Money part's first table | the skip-ahead gone; the Money part's first month is verified growth as the income's is (`growth()`: rows, figures, footing to M0, every other node kept); `firstMoney()` causes both parts at once apart from the path | the allowance taken out (apart): the played page 236 of 342 kept, 106 made, 0 allowed, and the fixture (4 FAILED) |
| 8 | the year's people anchored to the graph's last month | anchored at the city's month, the months the graph lacks left out, none: today's | GdpOverYearCheck 7: 44.17 against 54.67, 12.67 against 102 |
| 9 | the alert row shrinking both ways below 30 px | across only | AlertsCheck at 1280x720: "down 0.833" |
| 10 | the Reports block's month/12, unscaled year, today's people | the month's GDP, the annualised year, the screens' per person | GdpOverYearCheck 9: 3 lines |
| 11 | the final 80 | run on the tree that ships, after the merge: PASS (below) | - |

- The played Statement page now crosses m56-57 as it is: 106 money nodes made, every one inside the Money part
  and verified, 236 of 236 others kept. `firstMoney()`: 113 money and 127 income nodes, 227 of 233 kept.
- Household spending per person follows GDP per person to the mean people: the same denominator rule.

## The 80 (box, 12-19, on 6d9e8ae53, the tree that ships)

`docs/ensemble/GDV2.md`, against `docs/ensemble/0.9.356.md`: PASS, hard criteria 10/10, M1 0 and F1 0/16 in
every policy, 22 of 25 criteria, no verdict changed (A2, A3 and R2 fail in the baseline too). AUTO2 ends at
5,423,742 people (median) against the baseline's 6,471,938, 0.84 (T2's floor 0.75), and reaches 40,000 at
m630 against m586: within 1.5x, which says nothing ("Reading a lag", `tools/ensemble/README.md`). Inflation
m240 on 2.68% a year against 2.59%; AUTO2's longest spell over 10% from m240 19 months against 26.

## REV-GDV2 round 2 (12-19): findings 2 and 10's partials, red first

Round 2 found nothing that holds the batch; 1 and 3-9 stood mended. The two P2 partials, each one site:

| # | the partial | the mend | red first |
|---|---|---|---|
| 2 | a month the graph lacks deflated at today's index on load | `Game.realAnnualisedGdp()` reads such a month's index from the index's own ring (`PriceIndex.indexMonthsAgo`, rounded as the graph rounds, `HistorySave.round4`); today's only past the ring | GdpOverYearCheck 6, the ramped index with the last three graph months cut: 5,305,649 against 5,383,444 |
| 10 | Reports printed before the month's people were recorded (11 readings) | `printCityStats()` moved from `printStartOfMonth` to straight after `recordMonth()`, only with reports on | GdpOverYearCheck 9, a played month with the report on and the people moving: per capita against the closed screen, FAIL |

- Section 6 crafts the ring from the graph's own readings (the played test cities are unbased, so keep none).
- Finding 1's optional fixture (the old 69 given outstanding debt at a one-month rate of its own, so repricing is
  tested apart) is left: the debt book is a fixture to build, not one site.
- GdpOverYearCheck: 75 assertions, 36 s. Neither path runs in the playtest; LongPlaytest's default trace on
  baaada2ee against 9f544d25a (box, both trees compiled apart): byte-identical, all eight files (month, pop, house, labour, build, bank, bonds: 2,405 lines each; borrow 33), both runs green. The 80 stands.

## The nightly's packing line (the orchestrator, 12-19 08:27)

LongPlaytest's month-4,000 watch (MVF1): "the map packs more than the difference between the house lot and its
drawn plots" (at most 17.42% of the boxes drawn). Three runs on the box, the nightly's own command, side by side:

| run | people at the end | boxes drawn (homes) | districts | packed |
|---|---|---|---|---|
| main `4184dde10` | 12,340,748 | 898,381 (848,438) | 119 | 125,718, 14.0%: green |
| main `4184dde10` + the batch's DistrictPlan mend | the same | the same | 119 | 126,349, 14.1%: green |
| the branch `3fbaaf42b` | 11,337,152 | 886,671 (854,518) | 86 | 216,358, 24.4%: RED |

- Main's red that night (151,396 of 638,767) is the laptop's: the nightly ran there while the box was out of
  reach, and the laptop plays another seed-0 city (10.2M people at month 4,005, 44.9M moved in against the
  box's 54.9M), as KeptCheck's city runs to other months there. On the box the same commit is green, with the
  mend and without it. The mend neither clears the line nor causes it: it packs 631 boxes more.
- The branch is red on the box. Its homes are main's to 0.7% on 86 districts against 119: the city buys
  less ground (the land office paid US$1.51T over the run against US$2.92T; the playtest's cash share stopped
  a look short 220 times against 181). The batch's path, not the mend. MVF1 set the bound on one city (15.97%
  at its ship); its own seed 1 at month 2,400 packed 25.55%, where no bound applies. Not mended here (the
  orchestrator: "Don't widen your batch beyond that"); it is the orchestrator's call.

## For the manual

Not this batch's to publish (the manual is Jerus's edition). What a page on the economy would now say:
- GDP on the Economy page, the summary and the graph is a year: the last twelve months of output, scaled up
  to a year while the city is younger than one. "Per person" is that year over the people living in the city
  on average across the same months. "Nominal, a year" is the year's output against the year before, before
  prices; "Real, a year" after them.
- The debt market, the bond buyers, the exchange and the foreign flows all read the same year: a month of
  heavy building no longer makes the city look richer to its lenders that month.
- The builders' crews sell their spare work abroad at a steady price - what the city's standing buildings
  cost a point to build, at the exchange rate - whatever is on the sites at home.
