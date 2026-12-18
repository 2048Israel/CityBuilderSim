# GDV1: why the city's monthly GDP swings so much (a study, 2026-12-18)

Jerus's own row (2026-12-18, desk chat: "Yes, in the queue but non urgent"), from the first itch.io
comment ("the balancing between currencies, and demands and such as it seems to be too volatile"),
which Jerus read as "the investment portion of gdp". The brief is `docs/queue/GDV1.md`; the
builder's record is `docs/queue/GDV1-notes.md`. Nothing in the game changed for this study.

## The answer in short

- **It is the builders, not inventories.** In a grown city, one sector, Construction, causes about
  87% of the variance of GDP's monthly change: its home work comes in bursts (36%), and the work its
  idle crews sell abroad (60%, less 9% for the foreign crews and materials a burst imports). Inventories
  account for 0%, and consumption and government for almost nothing.
- **Part of it is a pricing fault.** The crews sell the same ~250 points a month abroad, but the
  price of a point is the founding cost per point of *whatever is on site at home*. With a small site
  open (a road, a water plant) the same month's work sells for a tenth of what it fetches with
  nothing on site. Pricing those points steadily takes the grown city's swing from 18.6% to 15.1%, and
  the young city's from 41% to 26%.
- **Part of it is an all-or-nothing switch.** Once the home queue passes nine months of work, the
  sale abroad stops at once and in full. When the queue falls below it, all spare points go abroad
  the next month. No real contractor moves its whole workforce between countries month by month.
- **Part of it is real.** A town of a few thousand has one builder, and its orders come in lumps.
  Construction is booked as work put in place, as agencies book it. A town this small has no
  published monthly GDP anywhere: the US publishes county GDP only once a year.
- **The founding years are growth, not noise.** Population grows ~10% a month and never falls. Its
  swing about its own trend is 1.8%. GDP's 142% is a percentage of a near-zero base.

## 1. The swing measured on main

**Method.** `tools/ensemble/Ensemble.java` was copied to a probe (`target/gdv1/probe/`) that adds
NationalAccounts' parts, then each sector's exports, imports and local sales, then the crews' points
and receipts. It played main (`c0f7cd42b`, 0.9.358) on the gate box in a scratch clone, to month
600. The runs were AUTO2 seeds 0-15 and ZERO_HOT seeds 0-7 (0% held from month 42; its run ends at
402). The ensemble's other three policies follow AUTO2's path until month 600 or later, so within
years 1-50 these are the two that differ.

**The measure** is the desk's: the sample sd of monthly log changes, the median over seeds, with
months of GDP ≤ 0 dropped. To split GDP growth by part, each part's **contribution** is its change
over last month's GDP. The contributions add up exactly to GDP's growth. A part's **variance share**
is the covariance of its contribution with growth, over growth's variance, and the shares sum to 1.

**The desk's figures reproduced** from WD1's 80 runs (0.9.323, `8de7f11a7`, copied read-only):

| series | years 1-3 | 4-10 | 11-50 | desk said |
|---|---:|---:|---:|---|
| gdp_month | 149.71% | 46.38% | 27.67% | 150 / 46 / 28 |
| wanted (demand) | 9.94% | 2.37% | 2.68% | 9.9 / 2.4 / 2.7 |
| pop | 12.28% | 1.48% | 0.62% | 12 / 1.5 / 0.6 |
| fx | 0 | 0 | 3.98% | flat, then 4.0 |
| price index | 0.57% | 0.91% | 0.76% | 0.6-0.9 |

**On main** the same measure reads **142.5% / 37.7% / 18.8%** (AUTO2, 16 seeds) and
142.1% / 34.5% / 22.4% (ZERO_HOT, 8 seeds). Main swings less than WD1's tree did. The study did
not trace which batch since 0.9.323 lowered it.

**Each part, AUTO2, 16 seeds** (level and contribution in % of the month's GDP; the variance share
for years 1-3 is left out because GDP there is near zero):

| part | level, yrs 11-50 | sd log change, 1-3 / 4-10 / 11-50 | contribution sd, 11-50 | variance share, 4-10 / 11-50 |
|---|---:|---|---:|---|
| GDP | 100% | 142.5 / 37.7 / 18.8% | 21.4% | 1 / 1 |
| Consumption | 26.3% | 22.8 / 6.2 / 3.3% | 0.67% | 0.00 / 0.00 |
| - goods | 20.2% | 43.8 / 7.8 / 4.1% | 0.65% | 0.00 / 0.00 |
| - housing | 4.6% | 16.1 / 3.2 / 1.9% | 0.07% | 0.00 / 0.00 |
| - homes' power | 0.1% | - | 0.01% | 0.00 / 0.00 |
| Investment | 29.9% | - | 20.6% | 0.38 / 0.34 |
| - construction | 29.1% | 43.1 / 86.9 / 99.7% | 19.8% | 0.37 / 0.36 |
| - inventories | 0.4% | n/a | 5.15% | 0.01 / 0.00 |
| - valuables | 0.0% | n/a | 0.00% | 0.00 / 0.00 |
| Government | 13.8% | 15.0 / 16.5 / 2.1% | 0.21% | 0.00 / 0.00 |
| Net exports | 31.9% | n/a | 22.6% | 0.62 / 0.66 |
| - exports | 168.0% | 90.5 / 40.6 / 13.5% | 23.0% | 0.75 / 0.77 |
| - imports | 139.5% | 218.2 / 24.9 / 8.7% | 12.2% | -0.12 / -0.12 |

ZERO_HOT reads the same way: in years 11-50 construction carries 0.48 and net exports 0.50, and
consumption 0.01. The valuables are zero because none of these cities mined gold.

**By sector** (AUTO2 seeds 0-7): the exports that matter are the Construction sector's own,
"Work sold abroad" (FC2). They average 13.1% / 10.2% of GDP in years 4-10 / 11-50, with an sd of
log change of 601% / 559%, which means on or off. They carry **0.81 / 0.60** of GDP's variance.
Construction's imports carry -0.08 / -0.09. Manufacturing's gross exports and imports are large
(129% and 101% of GDP), but they move together and net 0.00 / 0.02. No other sector reaches 0.02.

## 2. Against real national accounts

Sources (all downloaded 2026-12-18; the tables, scripts and raw files are in `target/gdv1/real/`):

- **US**: BEA NIPA Table 1.1.5 (nominal, SA at annual rates) and Table 5.3.5 (fixed investment by
  type), through FRED (GDP, PCEC, GPDI, PNFI, PRFI, CBI, GCE, EXPGS, IMPGS, NETEXP), 1990Q1-2019Q4.
- **Canada, quarterly**: Statistics Canada Table 36-10-0104-01, expenditure-based GDP, current
  prices, SA at annual rates and unadjusted, 1990Q1-2019Q4.
- **Canada, monthly**: Statistics Canada Table 36-10-0434-01, GDP at basic prices by industry,
  chained 2017 dollars, SA at annual rates, all industries and construction [23], 1997-01 to 2019-12.
- **UK, monthly**: ONS series ECY2 (monthly GVA index, chained volume, SA), dataset MGDP, 1997-2019.
- **Small economies, quarterly**: Eurostat `namq_10_gdp`, current prices, seasonally and calendar
  adjusted, Estonia (EE) and Malta (MT), 1995Q1-2019Q4.
- **Retail sales, monthly**: US Census advance retail and food services, SA (FRED RSAFS); Statistics
  Canada Table 20-10-0008-01, total, SA; 1993-2019 and 2010-2019.

| measure | game, main, years 11-50 | real |
|---|---|---|
| GDP, sd of monthly change | **18.8%** | Canada 0.34%, UK 0.52% |
| GDP, sd of quarterly change (3-month sums) | **17.4%** | US 0.63%, Canada 1.09% (unadjusted 4.35%), Estonia 2.66%, Malta 2.12% |
| Consumption's variance share | 0.00 | US 0.49, Canada 0.19, Estonia 0.40, Malta 0.21 |
| Structures' variance share (home construction) | 0.36 (plus about 0.5 net from the crews' exports and imports) | US 0.20 (residential 0.12, non-residential 0.08), Canada 0.16 |
| Construction's swing | 99.7% a month | US structures 3.7% a quarter; Canada's construction industry 0.77% a month |
| Inventories' variance share | 0.00 | US 0.22, Canada 0.085, Estonia 0.32, Malta 0.12 |
| Inventories' contribution sd | 5.2% of GDP | US 0.33%, Canada 0.51%, Estonia 3.19%, Malta 0.73% (quarterly) |
| Net exports' variance share | 0.66 | US -0.15, Canada 0.44 |
| Exports, % of GDP | 168% | Malta 92%, Estonia 70%, Canada 34% |
| Demand ("wanted"), sd monthly; months falling | 2.0%; 31% | retail sales, SA: US 0.63-0.98%, Canada 0.89-1.05%; 28-36% falling |
| Exchange rate, sd monthly | 3.8% (2.9% leaving out the money reforms' resets) | G10 floating 2.4-3.6% (`exchange-rates/research-notes.md`) |

Real GDP's swing is spread across parts, and consumption and inventories carry much of it. The
game's swing is concentrated in one sector. The inventories' 5.2% contribution in the game is
real movement, but it does not move with GDP. It is GDP1's rule at work: goods imported and not yet
sold enter the month's stock, so the import and the stock cancel.

**Where the game's month is not comparable to a real one:**

1. **Size.** In seed 0 a city of 7,000 has a GDP of about 650 a month. Agencies publish monthly or
   quarterly GDP only for whole countries and provinces. US county GDP (BEA, "GDP by County, Metro,
   and Other Areas") is annual. A smaller economy swings more: Estonia and Malta swing three to four
   times as much as the US.
2. **One builder.** A nation's construction is thousands of firms and projects, and their lumps
   average out. The city's is one sector with one pool of crews, so one decision moves all of it.
3. **Nominal, not volume.** The game's GDP is in current money, while the real monthly series are
   chained volumes. The game's price index moves 0.7% a month, too little to matter next to 19%.
4. **Seasons.** The game's only calendar pattern is power's seasonal load
   (`PowerDispatch.SEASON`, about ±15% of power). That is small in GDP, so the seasonally adjusted
   real series are the fair comparison. Unadjusted series carry the calendar: Canada's quarterly GDP
   swings 4.35% unadjusted.

## 3. What drives it

### The mechanism, in the code

- **The crews sell what home does not use.** Each month the builders' spare points (their own
  month less what the sites took) are sold abroad as an export of services
  (`Construction.sellPointsAbroad()`, FC2, settled in `Game.settleForeignCrews()` at 10124). There
  is no cap and no demand limit: every spare point is sold, at the price below.
- **The price of a point follows the home site.** `BuildingManager.exportPriceOf` (7476) is the
  world's price times a small excess. The world's price (`worldPricePerPoint`, 311) is the exchange
  rate times `basePricePerPointAtFounding` (278). That figure comes from `pricePerPointOf` (283):
  the founding cost per point *of the points owed on site*, or of the whole standing city when
  nothing is on site. A road or a water plant costs about 1 a point; a house costs 26.6.
- **The knee.** Past `BuildersShort.KNEE_MONTHS` (47; 9 months, which is
  `BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING`) of work queued at home, the price is 0 and
  nothing is sold. One large order passes it at once.
- **Home work** is revenue recognised as each site's points are applied (`Construction`, about
  510-521; `Game` about 17451). That is work put in place, as agencies book it. In the played city
  the orders come in bursts. The auto-builder (`AutoBuilder.DEFAULT_SLACK` = 15%, orders sized by
  `ORDER_MONTHS` = 12) orders a service when the stock falls under the margin, and businesses order
  their own. The auto-builder is on in LongPlaytest (`startAutomaticWorks`) and off for a person by
  default (`AutoBuilder`, 222): a person's own orders are the bursts there. Past about 20 months
  queued, the work goes to foreign crews, whose price is an import, and that offsets much of a big
  burst.

### Shown by the probe

Seed 0, AUTO2. GDP is the month's; "points" and "price" are the crews' sale abroad. The statement
books it a month after the points.

| month | GDP | home construction | crews' exports | Construction imports | points sold | price a point |
|---:|---:|---:|---:|---:|---:|---:|
| 297 | 647 | 4 | 327 | 0 | 274 | 1.19 |
| 300 | 417 | 109 | 0 | 0 | 0 | 0 (past the knee) |
| 305 | 849 | 699 | 0 | 178 | 0 | 0 |
| 310 | 439 | 6 | 84 | 1 | 260 | 0.10 |
| 311 | 378 | 0 | 26 | 0 | 248 | 1.25 |
| 314 | 664 | 3 | 330 | 0 | 257 | 1.28 |
| 325 | 688 | 5 | 336 | 0 | 225 | 0.13 |
| 327 | 393 | 7 | 27 | 0 | 198 | 0.14 |
| 336 | 749 | 1,287 | 0 | 963 | 0 | 0 |

Between months 325 and 330 the crews keep selling about 200 points a month. A small site opened at
home, so the price fell from 1.37 to 0.13, and GDP fell 43% with no change in what anyone did.

**Counterfactuals** (`target/gdv1/cf.py`; AUTO2 seeds 0-7; sd of monthly log change, with the
3-month sums' quarterly figure after it):

| series | years 1-3 | 4-10 | 11-50 |
|---|---|---|---|
| GDP as booked | 142.1% / 51.7% | 41.2% / 37.1% | 18.6% / 16.0% |
| the crews' points at their trailing 12-month median price | 141.7% / 52.0% | 25.6% / 28.3% | 15.1% / 13.7% |
| the crews' exports left out altogether | 142.2% / 52.3% | 31.8% / 36.8% | 15.0% / 15.0% |
| construction's net term at its 12-month mean | 11.6% / 18.5% | 6.5% / 11.5% | 5.3% / 8.1% |
| the economy without the builders | 24.7% / 59.6% | 7.3% / 7.8% | 7.7% / 8.5% |

The price alone is 61% of GDP's variance in years 4-10 and 34% in years 11-50. Construction as a
whole is 92% in years 11-50. The quarterly sums do not help, because a burst lasts about ten months.
A twelve-month sum changes 2.9% a month in a grown city (5.1% young, 8.8% founding).

### The economy or the accounting

| cause | where the fault is | does the city really swing? |
|---|---|---|
| The crews' price follows the home site | the model's price rule | no: the same crews do the same work abroad; the receipts swing tenfold |
| All spare points abroad, then none, at the knee | the model's behaviour | yes, but no real contractor works this way: foreign contracts run for months |
| Home orders in bursts | none: real orders, booked as work put in place | yes, as a real town of this size would |
| Inventories, valuables | none: the change in stock cancels the import (GDP1) | no swing in GDP |

### The founding years

GDP is 0 to 135 a month in a village of 24 to a few hundred people, and it is exactly 0 in two of
the first four months of seed 0. A percentage of a near-zero base is not a measure. No agency would
publish it, and the variance shares are meaningless there.

Population and demand (`target/gdv1/trend.py`, 16 seeds):

| years 1-3 | mean monthly growth | sd of monthly change | about its own 7-month trend | months falling |
|---|---:|---:|---:|---:|
| population | 9.8% | 11.6% | 1.8% | 0% |
| demand ("wanted") | 9.0% | 8.6% | 4.9% | 3% |

The 12% is fast growth slowing down: 24 people at month 2, about 200 at month 12, 500-680 at month
36. It is not noise. A real resource new town grew faster. Tumbler Ridge, BC, had 3 people in the
1981 census and 3,833 in 1984, about 20% a month on average in log terms. Its arrivals came as the
neighbourhoods were finished: 915 single-detached permits in 1983-84 and 7 after 1984 (UNBC's
housing study; the 1984 count is Halseth 2002, a secondary source). The game's founding does not
read as broken against a real new town. It reads that way only through month-on-month percentages,
and those mislead at this size.

## 4. The fix, the way agencies do it

**What agencies book, and when:**

- *Construction* is output as the work is put in place. Under a contract agreed in advance it is
  the buyer's fixed capital formation stage by stage (2008 SNA, chapter 10). The US Census Bureau's
  monthly "Value of Construction Put in Place" is the source for BEA's structures. **The game already
  does this.** Smoothing it in the books would break the money audit and match no agency.
- *Construction abroad* is an export of construction services at the contract's price, earned as
  the contract's work is done (BPM6, chapter 10). A long project abroad is treated as a branch rather
  than a monthly trade (BPM6, chapter 4). Its price is the contract's. It does not change with
  whatever the contractor happens to be building at home.
- *Inventories* are the change in stock at a constant price, and *valuables* are the metal the
  mint acquires. **The game does both** (GDP1, GD4). Neither drives the swing.

**What agencies publish:**

- Statistics Canada publishes monthly GDP by industry, seasonally adjusted at annual rates. The BEA
  publishes quarterly GDP at a seasonally adjusted annual rate. Since 2018 the ONS publishes monthly
  GDP and points readers to the three-month-on-three-month growth because the monthly figure is noisy.
- For areas the size of the game's city, only annual figures exist (BEA's county GDP).
- Where one lumpy activity dominates, agencies publish a measure without it beside the headline:
  Statistics Norway's "Mainland Norway" GDP leaves out petroleum and ocean shipping. Ireland's CSO
  publishes modified domestic demand and GNI* (since 2017) to strip out aircraft leasing and moved
  intellectual property.

**Proposed, in order of what it removes:**

1. **Price the crews' work abroad steadily** (the model): price a point sold abroad at the world's
   price for the standing city's mix of work, carried at the world's level and the exchange rate,
   never at the mix on site at home. The import side, the foreign crews' price for work at home, may
   keep the on-site mix, because that is the work it buys. Expected: years 4-10 from 41% to about
   26%, years 11-50 from 19% to about 15%.
2. **Sell spare crews on contracts with a term** (the model): spare points go abroad on contracts
   that run several months (a dial, about six). The share offered falls as the home queue nears the
   knee, instead of all one month and none the next, and crews come home as contracts end. This
   smooths the switch the knee makes. With the crews' exports removed altogether the probe reads 15%,
   and with construction smoothed 5.3%, so this step's effect lies between those and needs the build
   to measure.
3. **Show GDP the way a small area's is shown** (the screens): the twelve-month figure is the
   headline. The strip, History's "GDP (yr)" and the Economy page's trend already use it. The places
   that show one month should show the twelve months, or the last three at an annual rate with their
   change on the three before (the ONS view). Those places are the Economy page's "this month",
   Summary's "Monthly GDP", the time-skip report's "Monthly GDP" change, and History's "GDP (month)".
   Which view a player sees is Jerus's design call, and WRD1's few-words rule applies.

Not proposed: smoothing the books, flooring GDP, changing how inventories are booked, or making the
auto-builder order in smaller steps. A person's orders are their own, and the auto-builder is off for
a person by default. A second headline that leaves out construction, like Norway's, is possible but
needs more than the swing to justify it.

**Beside the question:** in grown cities demand swings 2.0% a month against real retail sales'
0.6-1.0%, and falls in 31% of months, as often as real retail sales. It is about twice the real
swing, not broken. The exchange rate's 3.8% includes the money reforms' resets (CUR1). Without
them it is 2.9%, inside the G10's range. A reader of the ensemble's fx column should leave those
months out.

## 5. Proposed row (a proposal only: nothing is queued until Jerus decides)

| title | what | done when |
|---|---|---|
| The builders' work abroad at a steady price and on contracts; GDP shown as a small area's is | (1) Price the points the city's crews sell abroad at the world's price for the standing city's mix, not the mix on site at home (`BuildingManager.pricePerPointOf` / `worldPricePerPoint`, the export side only). (2) Sell spare crews abroad on contracts with a term, as a share that tapers toward the knee (`BuildersShort.KNEE_MONTHS`), not all-or-nothing each month. (3) The screens that show one month's GDP show the twelve months, or three months at an annual rate against the three before, as Jerus chooses. | A fixture with steady crews selling abroad while a small site opens at home: the receipts a point do not move with the site's type (today they fall about tenfold). A fixture whose queue crosses the knee: the sale abroad falls over the contract's term, not to zero in one month. The money audit and GDP's identity hold. The ensemble's 80, with a column for each GDP part, reports GDP's monthly sd in years 4-10 and 11-50 against this study's 41% and 19%, with step (1) alone expected near 26% and 15%. |

## Files (not committed; all under `target/gdv1/` in the GDV1 worktree)

- `wd1/`: WD1's 80 CSVs, copied read-only. `desk.py` reproduces the desk's figures.
- `probe/Ensemble.java`: the probe driver, the ensemble's with the added columns (`cols*.txt`).
- `main/` (AUTO2 0-15, ZERO_HOT 0-7), `main2/` (with sectors), `main3/` (with the crews' points):
  the probe's CSVs from main `c0f7cd42b`. The scratch clone on the box is `/home/jerus/cbs/scratch-GDV1`.
- `parts.py`, `parts-main.txt`: the split by part. `sectors.py`, `sectors-main.txt`: by sector.
  `cf.py`, `cf-main.txt`: the counterfactuals. `trend.py`: the founding years. `fx.py`, `fx2.py`: the
  exchange rate's reforms. `peek*.py`: the month tables.
- `real/real.md`: the real tables, each with its full citation; `real/scripts/` and `real/raw/`.
