# MTI1 — two figures that do not foot: the investors' building materials, the partners' month (with TPF1 and CCB1) — 2026-12-02

Three QUEUE rows, all check-reality findings of UX19's mockups, built as one batch on `batch/MTI1`:
MTI1 (UX19B, the Investors mockup), TPF1 (UX19C, the Trade Sankey) and CCB1 (UX19E, mockup 24).
Each is caused to the unit or the dollar below. All three turn out to be two true measures of
different things, so each is **named**, not mended: a getter that holds the two apart, the javadoc,
and for the first two one label line.
The model does not move (section 6). No screen is redrawn: UX21 and UX22 redraw those pages and
read the new getters.

## 1. MTI1: the investors' 12 units a month against Construction's 57 imported

**Reality.** A real investor sizing a plant reads the market as apparent consumption: production
plus imports less exports, with the change in stocks (USGS, *Mineral Commodity Summaries*, Cement,
"Consumption, apparent"). So imports belong in the count, and the question was whether ours leaves
them out.

**It does not.** `BusinessInvestment.forecast` is the least of three reads: the market's demand
trend, the month's take (`max(demand, local fill + imported)`, `GoodsMarket.closeMonth`), and what
the sector can see (`Sector.visibleDemandOver`). The first two hold the imports. On UX19B's town
(1,888 people) the trend was 93.7 and the month's take 57, both with the units bought abroad. The
12 is the third read. For Materials that is the builders' order book: 57.262 units owed by the
sites, spread over the good's 36 planning months, plus 10.427 of repairs, = 12.02. It is read when
the plan runs, at the month's start (`Game.startOfMonthUpdate`), before the sites draw
(`SimulationEngine` `drawSiteMaterials`). That same month the sites drew all 57 they owed, and drew
them abroad. So min(93.7, 57, 12.02) = 12. Both figures are true: 12 is what a plant could count on
selling a month, and 57 is what the builders bought this month.

**The book term is right.** Materials' javadoc records why it is there: a fixture city that ordered
500 houses read the trend and built seven plants, and the queue emptied the month the seventh
opened. And a 160-unit plant with 250 staff is not one a town of two thousand keeps busy. It
imports, as a small real town buys its cement from a regional plant.

## 2. TPF1: the partners' month against the accounts'

**Reality.** A real balance of payments and the merchandise trade figures by partner do not foot
either. Trade statistics leave services out and record goods as they cross the border. The
balance of payments records them as ownership changes. Compilers bridge the two with
adjustments for coverage, timing and valuation (IMF, *BPM6*, 10.27; Eurostat, Statistics
Explained, "Differences between balance of payments and foreign trade statistics"). Here two of
the three apply. There is no valuation gap: both sides value a unit at its struck price, with
nothing for CIF against FOB.

**Caused at the big city's month 2,406** (LongPlaytest), in thousands:
- **Exports, the accounts $3,143,280.288k under the partners: all timing.** `ForeignAccounts` takes
  its month off the money audit, which reads the sectors' statements struck at the month's start.
  `PartnerTrade` is tallied at the month's end (`Game.tallyThePartners`). So the accounts' month
  2,406 is the partners' month 2,405, to the dollar: $103,641,385.051k.
- **Imports, the accounts $3,603,362.627k over the partners:** services of $3,966,908.065k that
  have no nation (Business Services 2,601,874.195, Construction's foreign crews 1,315,248.189, Wood
  Products 49,785.681), less timing of $363,545.438k. Freight's $9,886.453k of diesel drawn before
  its strike is in both months alike.
- **The city's own lines**, found by LongPlaytest's big city (MTI1's first bridge counted them
  twice, section 5). The utility's coal (`Game.buyPowerFuel`) and the households' cars (`Motoring`)
  are drawn on the markets, so the partners count them, and the audit reads them in the month they
  were drawn: in both, the same month. The strategic reserve's crude is a fill in the month's
  clearing, settled into the accounts at the next month's start: a month behind, as a sector's
  goods are. The plants' upkeep paid abroad and the city's own licences are services. The
  households' petrol line has been Retail's since 0.7.83, and it reads 0.

## 3. CCB1: Cement & Concrete ships lime its statement does not book

Added by the orchestrator while MTI1 waited for the box (12-02, 15:03): the same kind of finding.

**Reality.** A works recognises revenue when control of the goods passes, in the period they are
delivered (IFRS 15, 31 and 38; ASC 606-10-25-23 and 25-30). On a month's first day the last books
it has closed are the month before's.

**Caused, on a scratch copy of slot 1** (the save is at month 114; a helper's driver, played two to
four months; Jerus's folder was only read). Both readers are true; they are two months.
- **The trade record, month 115 (July):** 6,741.362 t of lime to the world at 0.00509, $34.3011k.
  From the world, 12,134.451 t of limestone ($18.0379k) and 2,022.408 t of thermal coal ($2.9352k),
  $20.9731k together. `GoodsMarket.getTrades()` is the month just played: each good's clearing
  empties it and puts back the month's draws (`startMonth()`, FW5), and `record()` adds each fill.
- **The statement on show at month 115 is June's.** It was struck at the month's start
  (`Game.startOfMonthUpdate`, `Sector.strike`), before the month traded. The Lime Kiln was still
  on site in June, finished in July and traded at once, so revenue 0 and cost of sales 0 are right.
- **August's statement (struck at 116) books July to the cent:** revenue $34.3011k (lime,
  abroad), and inputs $23.3618k. Those are the $20.9731k of goods, $1.2806k of consumables and
  $1.1081k of haulage, charged by `chargeFreight` just before the strike. The trades' money reaches
  the till at the strike too (`Sector.bank`).
- The study's loss, "−$12.17k, interest alone", is −$12.1725k: interest $11.8439k, borrowing costs
  $0.2476k and property tax $0.0810k.

`SectorFlow` already names the two months ("TWO MONTHS, AND WHICH IS WHICH": units of the month
just run, money of the statement closed on), so in a works' first trading month it shows the lime's
tonnes beside $0.

**Found while bridging it: Retail's resale is in the books and not in the record.** Retail draws
the drivers' petrol and the homes' lamp oil and coal on the markets. That draw is a fill with Retail
the buyer, so it is in the record. Retail then sells on to the households at its own prices
(`Retail.sellFuel`, `sellHomeFuel`), and books those sales as `Trade`s no market records. Recording
them would count the litres twice in the market's fills. A real filling station's books hold its
pump sales, which no wholesale market sees, so both are true here too. SectorStatementCheck's test
player's city found it: Retail's sold side missed the bridge in every month from 41 to 360, by the
pump's sales (0.01424 at month 41, 0.910 at worst). It is named as a third term, `offTheMarket`:
`Retail.getFuelBill()` less `getFuelDuty()`, plus `HomeFuel.getBill()`. Each is exactly the sum of
those unrecorded trades' values.

## 4. What changed

- `BusinessInvestment.forecastTerms(sector, market)` returns `Forecast(trend, month, visible,
  value)`, with `book()` (the book bound the forecast). `forecast()` returns its `value()`: the same
  expression as before, and its javadoc gained "NOT A MONTH'S PURCHASES". When the book binds, the
  first plant's refusal names it: "5 units/mo (the builders' book over 36 months, and the repairs)
  is not enough for a first Construction Materials Plant". This is `Sector.visibleDemandWords` (null
  by default), with Materials' override. `Materials.visibleDemandOver`'s javadoc gained "A RATE,
  NOT THE MONTH'S DRAW", and `SectorFlow.In`'s `imported` names the month's purchases.
- `TradeFoot` (new): the two months and the bridge per side, `partners - afterTheStrike +
  lastMonthsLate + services = accounts`, with `inBoth`. Its law across months is that this month's
  `lastMonthsLate` is last month's `afterTheStrike`. It reads the live ledgers on the model's
  thread, between months, and nothing in the month reads it.
- `ForeignAccounts.getExports()`/`tradeImports()` javadoc: `tradeImports()` said "Goods bought
  abroad"; it is goods and services, in the accounts' month. `PartnerTrade` gained a class paragraph,
  "NOT THE BALANCE OF PAYMENTS' MONTH".
- `ui/PartnersPage`: one line, `OURS_NOT_THE_ACCOUNTS`, at the end of the "Ours" info text: "This
  month's are the goods just traded; Trade's sold and bought abroad are the month before, as the
  books were struck, with the services no nation is named for, so the two do not match."
- `SalesFoot` (new, CCB1): per sector and side, goods only, the trade record's month (`traded`) and
  the goods sold off the market (`offTheMarket`) against the statement on show (`books`), bridged by
  `afterTheStrike` (`Sector.pending()`) and `lastMonthsLate`, with the same law across months as
  TradeFoot's. Its javadoc names the two months and the retailer's resale. Read only by the harnesses.
  No label: the pages that put the record beside the books are UX25's (the books) and UX26's (the
  record), and the study already names the difference for both.

## 5. The checks

- **InvestCheck 20**, the young town, caused. 100 houses and 2 depots are stood by fiat, 3 months
  played, the yard emptied, 5 houses on site, and the take history set to the month's draw
  (`restoreTakenHistory`, a stated shape, as section 5 does). Trend 53, month 53, book 4.702
  (128.468/36 + 1.133): the forecast is 4.702 against a gate of 80, and the word names the book. The
  next month drew 49 abroad (10.4× the book), and the take counted all 49. The converse (the book
  not binding, no words) is caused twice. Green. **Red on main** by mutation: the word back to main's
  format turns only "(b) ...and it says the book held it" red.
- **PartnersCheck 9**, the playtest's young town to month 150 (at least 100 months asked): held in
  149 months. Timing fired in 149, services in 146, apart in 149, worst gap 5.7e-14. **Red on main**:
  main's two readers side by side are apart in 149 of 149 months. Across a currency reform (the
  money divided by 1,000 between two months) the law across months holds in the new money, and fails
  with the money's change left out. Mutation: `pendSold`/`pendBought` = 0 is red in 148 of 149.
- **LongPlaytest**, "TPF1 and MTI1", on every month of the young town (to month 240) and the big
  city (the last 400 months). The bridge holds per month and across months to a cent, or 1e-12 of
  the side's size, on each side. Timing must fire in both, and services in the big city. And the
  market's take is never under the materials bought abroad (PartnerTrade's imports), so the
  investors' read counts the imports, while the months the book held the forecast are counted.
  MTI1's first bridge, with no `inBoth`, was red on the big city's bought side in 404 of 405 months:
  the miss tracked the coal and the cars. Mended, on the branch's traced run (section 6):
  - the young town, months 2 to 240: 239 held, 0 failed. Timing fired in 239, services in 236,
    apart in 239. Worst gap 2.3e-13, worst miss across months 5.7e-13. Materials' take summed
    17,406.750 against 17,406.750 bought abroad, and the book held the forecast in 75 months.
  - the big city, months 2,001 to 2,405: 405 held, 0 failed. Timing, services and the city's own
    goods fired in 405, apart in 405. Worst gap 1.2e-7 thousand (a thousandth of a cent), worst
    miss across months 2.4e-7. The take summed 19,060,301.250 against 683,029.229 bought abroad,
    and the book held the forecast in 377 months.
- `./batch-check.sh PartnersCheck InvestCheck LongPlaytest` on the merged tree (run on the laptop,
  since CRL2's dry run held the box): exit 3. All three ran; the only red is LongPlaytest's known
  "industry stands farther out than the homes" (CL7), and the TPF1 and MTI1 figures are the traced
  run's above. `./batch-check.sh --fast`: green, 0 firm Stale findings, maps regenerated and committed.
- **SectorStatementCheck, "the sectors' goods against the trade record (CCB1)"** (`SalesBridge`, fed
  by `audit()` every month): `./batch-check.sh --here SectorStatementCheck`, exit 0, since the box
  was not ours until the go.
  - The test player's city: 8,975 sector-months read and the law asked of 8,950 (3,208 with money
    in them), failed in 0, worst miss 1.1e-13. Record and books apart in 2,752, a first trading
    month in 13, goods sold off the market in 320.
  - The plain founding: 2,975 asked (721 with money), failed in 0, worst miss 3.6e-15. Apart in
    592, a first trading month in 6, none off the market.
  - The first trading month: Real Estate at month 2 sold 0.40898 by the record with no books, and
    month 3's statement books 0.40898.
  - **Red on main:** main's two readers side by side part in 3,344 sector-months. The mutation
    `pendSold` = 0 (`afterTheStrike` dropped) is red in 2,751 and 592 sector-months, and on the next
    statement. Without `offTheMarket`, the slice's first run, Retail's sold side is red in all 320
    months of the pump.
- **LongPlaytest, "TPF1, MTI1 and CCB1"**, the same bridge on the young town and the big city:
  - the young town: the law asked of 5,950 sector-months (1,940 with money), failed in 0, worst
    miss 1.4e-14; apart in 1,575, a first trading month in 8, off the market in 239.
  - the big city: asked of 10,100 (7,676 with money), failed in 0, worst miss 1.5e-8; apart in
    6,885, off the market in 405.
  - Run traced on the CCB1 tree (9cfeff680, before CRL2's merge): the eight CSVs are byte-identical
    to main's (b76501363) again, and the only red is CL7's. So the trace does not move with CCB1 either.

**The dry run (2026-12-03).** On "MTI1 dry go" the branch took origin/main at 0.9.262 (49d6b1684, UX24
and HO4) with no conflict in a source file; `--fast --here` compiled, 0 firm Stale findings, the maps
regenerated. Then the ALL dry run on the box: its result is section 10.
- The pick (`sh tools/pick.sh origin/main HEAD`): ALL 293 harnesses, for `BusinessInvestment.java`
  (72 readers); review "not needed - no money, saves or threading in the diff". So a dry run is owed.

## 6. The trace, and the ensemble

**The default trace does not move.** `LongPlaytest` ran traced (`-Dplaytest.trace`, one JVM each,
both data files named, side by side on the laptop) on main's classes (b76501363, built in a detached
worktree) and on this branch's (the merge dced614b5; the commits after it are records). All eight
CSVs (bank, bonds, borrow, build, house, labour, month, pop) are byte-identical over the run, by md5:

| file | md5, main and MTI1 |
|---|---|
| t-bank.csv | 97118f4ce42bf5a727ba52f4ae21a70b |
| t-bonds.csv | aebf8dc34e857edeafce935384b72290 |
| t-borrow.csv | 4d6718461476e29373b55dd4f90c7df9 |
| t-build.csv | ce62a28936d4bb3f449d32e29e83a821 |
| t-house.csv | 77278782ab5fa00bf9f7395258bf831c |
| t-labour.csv | edf115052b6c05ef3b1f4ea050611449 |
| t-month.csv | 6cbc8d5b9b0b07f5e371ad9a8bfc59e1 |
| t-pop.csv | b7b2568edaa2d7ce646fa7a5e6765d91 |

Both runs have the same one red, main's known "industry stands farther out than the homes" at
m2400 (CL7). So there is no ensemble (docs/contract.md 4): `forecast()` returns the same expression,
the refusal's words are read by no figure, and `TradeFoot` is read only by the harnesses.

## 7. Calls taken

- ★ **MTI1: name both, keep the investors' read.** Recommended and taken. Dropping the book term, so
  that the month's imports bind, puts back the seven-plants fault Materials records. The book is
  what a plant can sell; the page says so through `forecastTerms` and the word.
- ★ **TPF1: name both, and give the bridge as a getter.** Recommended and taken. Re-timing
  `PartnerTrade` to the accounts' month would make the partners' page a month stale and still miss
  the services. `TradeFoot.of(g)` is the bridge UX22 asks for ("Find why first. Until then the two
  are drawn apart"): UX22 can draw the two apart with the bridge's terms between them.
- ★ **InvestCheck 20's take history is a stated shape**, so the trend and the month bind above
  the book on a fixture that is caused, not found, as section 5 does.
- ★ **The big city is LongPlaytest's**: the only harness that grows one. PartnersCheck 9 and
  InvestCheck 20 are the young town's; LongPlaytest asserts both laws on both.
- ★ **The partners page gets one line in its info text**, not a figure on the face: redrawing the
  page is UX22's.
- ★ **CCB1: name both, mend neither.** Recommended and taken. The record is the month just played and
  the statement the books struck before it; moving either would put a month's trade in another month.
- ★ **CCB1: the retailer's resale is a named term, not a fill.** Recommended and taken. Recording
  the pump's and the homes' fuel sales in the market would count the litres twice in its fills, and
  would move the model. `SalesFoot` reads them from `Retail` and `HomeFuel`, which keep the month's
  bills.
- ★ **CCB1's cities are SectorStatementCheck's and LongPlaytest's.** Those are the test player's
  360 months and the plain founding's 120, audited every month, plus the young town to 240 and the
  big city. SectorStatementCheck's young founding plays its 36 months with no audit, so its bridge
  is not asked, and the section says so (unchanged: its fixture is the gates').
- The word names the book only when the book binds (`Forecast.book()`). When the trend or the month
  binds, the refusal reads as on main.
- `TradeFoot`'s tolerance is a cent (`1e-5` thousands) or 1e-12 of the side's magnitude, whichever
  is larger. The big city's sides reach $1e8k, and its worst measured gap, 1.2e-7 thousand, is the
  double rounding of sums over a hundred sectors.

## 8. For the manual

(Not this batch's to publish; the text for whoever edits it next.)
- **Investors, building materials.** The investors read a materials plant's market as the least of
  three figures: the demand trend, the month's purchases (made here and bought abroad alike), and
  the builders' order book, what the sites still owe spread over three years, plus the repairs.
  In a young town the book is usually the least: a month's 57 units bought abroad is a book of 12
  a month. The town is told so when the first plant is refused.
- **Partners and Trade.** The Partners page's month is the goods just traded with each nation. The
  Trade figures, sold and bought abroad, are the month before as the books were struck, with the
  services no nation is named for: business services, foreign building crews, licences, the power
  plants' upkeep. The two do not match, and are not meant to.
- **A works' first month.** A sector's statement is the month before, as its books were closed on
  the first of the month, so a works that opens and trades this month shows its sales and no revenue
  until next month's statement.

## 9. Left for Jerus

Nothing. TPF1's and CCB1's rows are settled here: `ship.sh` deletes only MTI1's own row (its
`records()`, a Queued row whose first cell is the batch's id), so the other two are the
orchestrator's records push at the publication (docs/orchestrator.md, "A bundle's ids are each set
shipped"), as FRW1's and AU1's were with SFP1. The changelog's title names all three.

## 10. The dry run

`sh tools/gate.sh MTI1 --dry-run` on the gate box, 2026-12-03, branch 325e80de2 on main 49d6b1684
(0.9.262): run `/home/jerus/cbs/runs/cbs-gate-MTI1-Po1AhFR7`, gate exit 0. The suite, ALL 293
harnesses, finished in 3,259 s with exit 3: known reds only, the twelve on main
(CopperRefiningCheck, DenominationCheck, GroundSkipCheck, HoldersCheck, HousingDoorCheck, KeptCheck,
LongPlaytest, MonetaryCheck, OrderDoorCheck, PlanCheck, RailDrawCheck, RoadCheck); unnamed.txt is
empty. LongPlaytest's one red is gate.txt's "industry stands farther out than the homes" at month
2400. Its TPF1, MTI1 and CCB1 section held on the box: the young town 239 months, 0 failed, and the
goods' law asked of 5,950 sector-months, 0 failed; the big city 405 months, 0 failed, and 10,100
sector-months asked, 0 failed.
