# HeldQuotesCheck.java - 1,009 lines · 30 methods · 5 constants · harnesses

`ham/citybuildersim/HeldQuotesCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The quotes one reading of the advice holds are the bare ones, to the bit, and are let go at its end (AP10, 2026-12-01;
> docs/queue/AP10-notes.md).
> 
> WHY. The auto-builder was 40% of the month of Jerus's Ersia: each plan it weighed was priced on a bond quoted through
> whole auctions of a few different faces, hundreds of times a month, each reading the bidders again. A reading of the
> advice now reads them once (WorksValue, THE QUOTES HELD FOR ONE READING). A held figure is wrong the day something it
> reads moves under it, so every way it could is caused here and the held figure compared with the bare one.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. ONE READING QUOTES EACH THING ONCE. In a reading of the advice that borrows, no auction is run twice for the same
>      paper and the bidders are read once; the suggestion is the bare one's to the bit. Red on 0.9.239.
> 
>   2. NOTHING OUTLIVES THE READING. With the quotes warm, each thing they read is changed (a bond sold, an order placed,
>      a wind farm, depots, ground, the yard, a till, a family's savings, the bank's capital, the world's deposits, a stop, a month): the next
>      reading's figures are the bare ones, and not the warm ones.
> 
>   3. WHAT A QUOTE IS TOLD APART BY. Within one reading every kind of paper, term, face, line and cap, every count and
>      building, is its own quote, the bare one; the bidders of a bank with no equity are read for each face; a proposal's
>      own pricing, which reads a template as it stands, neither reads nor leaves a held order.
> 
>   4. THE READING'S EDGES. It ends when its reading throws; a reading inside another of its city is the outer one's;
>      another city's holds its own and gives the outer back; another thread and a bare reading hold nothing.
> 
>   5. A PASS'S OWN ORDERS AND SALES. Cities on automatic building borrow and build more than once within a pass, month
>      after month: every quote handed back held is compared with the bare one, and none differs.
> 
>   6. A CAP THAT CANNOT BIND READS NO TABLE. A sale whose households' cap covers the face at the dearest the paper can
>      cost is the sale that reads the table, to the bit, over every kind, face, line, cap and curve here; the bound is
>      never under what the table holds; and both sides of it are met.
> 
>   7. THE DEAREST READS ARE FOUND ONCE, AND TOLD APART (AP12). In one reading the works on site, the plants and their firm
>      supply, the job fill rates, a building's bill, the gravel roads, the life's trend and the price of a point are each
>      found once, and no two that differ share a place: a share, a template, a fitted unit, a pricing that reads templates
>      as they stand. Each is the bare one, the sums written out here to the bit. A caller's copy is its own.
> 
>   8. NONE OF THEM OUTLIVES ITS READING (AP12). With them warm, each thing they read is changed (a works ordered, rushed,
>      moved, cancelled; a plant, its staffing, the works' power, the place; people leaving, studying, imprisoned, owning;
>      the prices of power, water and materials, the wages, the builders' level, the sales tax, an upkeep; a gravel road;
>      the population's record; a month): the next reading's are the bare ones. Inside a scope too.
> 
>   9. ONE ROAD'S STREAMS (AP12). A mix's throughput read off the road's streams once is the blend of each stream's, to the
>      bit, with riders on the buses and without, and whatever the mix holds.
> 
> Every fixture CAUSES its condition; every figure is read off the model's own getters and constants.

**Uses:** [WorksValue](WorksValue.md) (109), [Auction](Auction.md) (81), [BuildAdvice](BuildAdvice.md) (74), [Game](Game.md) (50), [BuildingsTemplate](BuildingsTemplate.md) (29), [NewUnit](NewUnit.md) (26), [InfrastructureManager](InfrastructureManager.md) (11), [WorksFinanceCheck](WorksFinanceCheck.md) (8), [YieldCurve](YieldCurve.md) (7), [GameFiles](GameFiles.md) (6), [LongPlaytest](LongPlaytest.md) (6), [ConstructionControl](ConstructionControl.md) (5), [Traffic](Traffic.md) (5), [Sector](Sector.md) (4), [UtilitiesHandler](UtilitiesHandler.md) (3), [AutoBuilder](AutoBuilder.md) (3), [HistorySave](HistorySave.md) (3), [BuildingType](BuildingType.md) (3), [FleetPlan](FleetPlan.md) (3), [LicenceFees](LicenceFees.md) (2), [BuildingManager](BuildingManager.md) (2), [CallTree](CallTree.md) (2), [BuildingsStacks](BuildingsStacks.md) (2), [TempDirs](TempDirs.md) (1), [DebtQuote](DebtQuote.md) (1), [Sectors](Sectors.md) (1), [Household](Household.md) (1), [DebtManager](DebtManager.md) (1), [LandManager](LandManager.md) (1), [FleetEconomics](FleetEconomics.md) (1)... and 5 more

**Used by (2):** [FitoutCheck](FitoutCheck.md), [NewUnitCheck](NewUnitCheck.md)

## Sections

| line | section |
|---:|---|
| 101 | · 1 |
| 141 | · 2 |
| 209 | · 3 |
| 325 | · 4 |
| 368 | · 5 |
| 429 | · 6 |
| 514 | · 7 |
| 828 | · 8 |
| 904 | · 9 |
| 961 | · the same figure, to the bit |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 68 | `HeldQuotesCheck.out` | `System.out` |  |
| 83 | `HeldQuotesCheck.YEARS` | `Game.BUILD_BOND_YEARS` | A bond the figures here are read on: the face the cash asks, and the term. |
| 371 | `HeldQuotesCheck.PASS_MONTHS` | `24` | Months the passes of section 5 are played. |
| 519 | `HeldQuotesCheck.IN_A_YEAR` | `new BuildAdvice.Ahead(12, 1, 0)` |  |
| 520 | `HeldQuotesCheck.PENDING_MONTHS` | `java.util.stream.IntStream.rangeClosed(1, 120).asDoubleStream().toArray()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 69 | `static int fails` |  |
| 155 | `static boolean handedBack` | Whether every second asking in a reading() was handed the first's. |
| 489 | `static int leastWrong` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 66 | 944 | **type** `public final class HeldQuotesCheck` | The quotes one reading of the advice holds are the bare ones, to the bit, and are let go at its end (AP10, 2026-12-01; docs/queue/AP10-notes.md). |
| 71 | 4 | `static void check(String words, boolean condition)` |  |
| 76 | 5 | `static void quietly(Runnable work)` |  |
| 85 | 15 | `public static void main(String[] args) throws java.io.IOException` |  |

### 1 (lines 101-140)

| line | len | member | says |
|---:|---:|---|---|
| 104 | 9 | `static Game shortOfPower(String name, boolean unfitted)` | A city whose power falls short and whose cash is spent, on automatic building: the plan is all borrowed. |
| 114 | 26 | `static void oneReading(Path root)` |  |

### 2 (lines 141-208)

| line | len | member | says |
|---:|---:|---|---|
| 144 | 1 | **type** `record Figures(Auction.Bidders bidders, DebtQuote bond, Game.BuildQuote order, int output, double variable)` | What a reading holds: the bidders, a bond for an amount of cash, an order, the builders' output and the variable share (its standing kW). |
| 146 | 7 | `static Figures read(Game g)` |  |
| 158 | 7 | `static Figures reading(Game g)` | The figures of one reading, asked twice in it: the second time held. |
| 166 | 42 | `static void nothingOutlives(Game g)` |  |

### 3 (lines 209-324)

| line | len | member | says |
|---:|---:|---|---|
| 211 | 99 | `static void toldApart(Game g)` |  |
| 312 | 12 | `static<T> T licencePricing(Supplier<T> reading)` | Inside a licence's pricing on this thread (LicenceFees.pricing()), as its own fee reads. |

### 4 (lines 325-367)

| line | len | member | says |
|---:|---:|---|---|
| 327 | 40 | `static void edges(Path root, Game g)` |  |

### 5 (lines 368-428)

| line | len | member | says |
|---:|---:|---|---|
| 374 | 13 | `static Game shortOfWorks(Path root)` | A served town whose power, water and clinics are gone and whose cash is spent, on automatic building: a pass orders one after another, borrowing. |
| 388 | 40 | `static void passes(Path root)` |  |

### 6 (lines 429-513)

| line | len | member | says |
|---:|---:|---|---|
| 431 | 57 | `static void cannotBind(Game g)` |  |
| 492 | 4 | `static void check0(String words, boolean condition)` | A check made many times: printed only when it fails. |
| 497 | 16 | `static boolean always(YieldCurve curve)` |  |

### 7 (lines 514-827)

| line | len | member | says |
|---:|---:|---|---|
| 517 | 1 | **type** `record Reads(double[] fill, double[] power, double[] windy, double[] grid, double[] pending, double[] bill,...` | What the advice asks over and over (AP12): what a measure has and needs, the site's draws, what buildings cost to run, the life's trend, a point's price. |
| 522 | 1 | `static BuildingsTemplate of(Game g, String name)` |  |
| 524 | 10 | `static Reads reads(Game g)` |  |
| 536 | 22 | `static Game readsTown(Path root, String name)` | A served town with plants of every credit, gravel and paved roads and a record: what the dearest reads walk. |
| 560 | 5 | `static void busy(Game g, double full)` | The streets as full as this of their capacity, all commuters: past half (GRAVEL_QUIET_VEHICLES_A_DAY) the traffic wears the gravel. |
| 567 | 9 | `static long[] found(Game g, Supplier<?> asking)` | The reads found by one asking, then by the same asking again, of one reading. |
| 578 | 1 | **type** `record Asked(String what, Supplier<?> asking, int finds)` | One asking, and the things of a reading it finds. |
| 580 | 135 | `static void dearestReads(Path root)` |  |
| 717 | 57 | `static void pricings(Path root)` | A 1900 city: a pricing that reads templates as they stand has its own site draws, and a fitted unit its own bill. |
| 775 | 1 | **type** `private record OpeningTerms(long[] crew, double payroll, double watts, FleetEconomics.PowerChange power, do...` |  |
| 778 | 19 | `static boolean firmWrittenOut(Game g, Map<BuildingsTemplate, Long> added)` | The works' power, each standing plant's output and the added ones', summed as powerSupplyDemand() says, against what it finds. |
| 799 | 18 | `static boolean changeWrittenOut(Game g, Map<BuildingsTemplate, Long> before, Map<BuildingsTemplate, Long> after)` | runningChange() against its parts: each changed building's bill at the street's use before or after it, the gravel the traffic wears, the fares. |
| 818 | 9 | `static double billOf(Game g, NewUnit u, double use)` |  |

### 8 (lines 828-903)

| line | len | member | says |
|---:|---:|---|---|
| 830 | 64 | `static void noneOutlives(Path root)` |  |
| 895 | 8 | `static boolean inScope(Game g)` |  |

### 9 (lines 904-960)

| line | len | member | says |
|---:|---:|---|---|
| 906 | 54 | `static void streams(Path root)` |  |

### the same figure, to the bit (lines 961-1009)

| line | len | member | says |
|---:|---:|---|---|
| 964 | 45 | `static boolean same(Object a, Object b)` | Whether two figures are the same to the bit: doubles by their bits, records and the game's own quotes field by field, the rest by equals(). |

