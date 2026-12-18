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
