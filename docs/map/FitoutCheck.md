# FitoutCheck.java - 919 lines · 37 methods · 3 constants · harnesses

`ham/citybuildersim/FitoutCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> A new building's equipment is chosen and priced at its order, kept on its site, saved, and delivered at its finish (R1e):
> Fitout, BuildingsStacks' lots, Game.fitWhatFinished().
> 
> WHY (R1e, 2026-11-19; docs/queue/R1e.md, R1b-R's call 3 left open by R1d). A new building paid its template's whole cost at
> the order and what it came with was decided at its finish, so a building that came without a piece had paid for it, and
> no discount could be given while the finish might deliver another set than the one priced. Now the order's quote chooses
> the set (the pieces EquipmentFit.fittedForNew() keeps then), prices the shell and those pieces, the site keeps the set, the
> save carries it, and the finish delivers it; a discovery or a price change after the order is a new fitting decision.
> 
> No expected value here comes from Fitout. The split is the harness's own reading of the catalogue (R1c call 10: a piece
> with work buys its goods at the table's import price as a share of the template's founding cash, and its work is its share
> of the points; a piece with no work is carried in and in no price), the price is BuildingManager.nonMaterialCost()'s
> arithmetic written out here on that shell, the set is EquipmentFit.fittedForNew() asked at the order, and what a building
> came with is the stack's unfitted counts after the month's construction statements ran (SimulationEngine's order: the
> sites, the completions, the finish, the material, the work recognised, the contracts settled, the hand's events).
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. The split, sourced: every piece with work in the catalogue is its goods at the import price over its template's
>      founding cash and its work, the 25% pieces a quarter (the Vehicle Works's carbide tools, the Grain Farm's combine), a
>      carried-in piece no part of the price, no shell below nothing; the whole template is its own cash and points to the
>      bit, and the split does not move with the machinery market, which a fitting quote does.
>   2. A city founded the default way: every template's fitout is the whole template and chosen by no one; an order there
>      is priced as before (nonMaterialCost(t) on the template's points), leaves no lot on site and saves no key.
>   3. Two orders for the same template, with and without a piece: the quote, the investors' estimate and the money test
>      price each order's own set (the planners and the invoice agree), the site keeps each order's set front first, and
>      it owes each building the points its set takes.
>   4. A discovery and a price change while both are on site: they move a new order's set, not the orders on site; the
>      site finishes first placed first, and each order's buildings come with the set it froze; the loose (no lot) are
>      decided at the finish as before.
>   5. A save and load mid-build: the lots come back exactly, the twins finish alike; a save without the key (every save
>      from before R1e) reads its sites as the whole template, decided at the finish, as main runs it: no format bump.
>   6. The builders' actual receipts, investment and VAT entries: what the payer paid, the builders' order book and points,
>      the contract, the work recognised as investment and the owner's capital purchases for its tax credit are each the
>      order's own set's price.
>   7. A stopped site's shell keeps its orders' sets, its restart is priced on them, and the restarted site delivers them.
>   8. R1d's rules kept: the builders are credited what the treasury paid for an order, and a building delivered without a
>      piece, given a fitting job and then scrapped, refunds nothing while an unfitted building is left for the job.

**Uses:** [Game](Game.md) (43), [Fitout](Fitout.md) (25), [BuildingsStacks](BuildingsStacks.md) (18), [BuildingsTemplate](BuildingsTemplate.md) (17), [Good](Good.md) (15), [BuildingManager](BuildingManager.md) (12), [Equipment](Equipment.md) (11), [EquipmentFit](EquipmentFit.md) (11), [JobType](JobType.md) (11), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (8), [HistoricalLicenceCheck](HistoricalLicenceCheck.md) (6), [RecipeCheck](RecipeCheck.md) (6), [ResearchCatalog](ResearchCatalog.md) (2), [Founding](Founding.md) (2), [EconomyManager](EconomyManager.md) (2), [Sectors](Sectors.md) (2), [GameFiles](GameFiles.md) (2), [Construction](Construction.md) (2), [Sector](Sector.md) (2), [ConstructionControl](ConstructionControl.md) (2), [BuildersShort](BuildersShort.md) (2), [HeldQuotesCheck](HeldQuotesCheck.md) (2), [FittingCheck](FittingCheck.md) (2), [EquipmentCheck](EquipmentCheck.md) (2), [Forms1900Check](Forms1900Check.md) (2), [BusinessInvestment](BusinessInvestment.md) (1), [GoodsMarket](GoodsMarket.md) (1), [WorksValue](WorksValue.md) (1), [ResearchCheck](ResearchCheck.md) (1), [RecipeChanges](RecipeChanges.md) (1)... and 1 more

**Used by (2):** [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md)

## Sections

| line | section |
|---:|---|
| 84 | · the harness's own split and price |
| 185 | · the 1900 farm town |
| 286 | · 1 |
| 375 | · 2 |
| 412 | · 3 |
| 488 | · 4 |
| 560 | · 5 |
| 619 | · 6 |
| 701 | · 7 |
| 743 | · 8 |
| 777 | · 9 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 67 | `FitoutCheck.out` | `System.out` |  |
| 69 | `FitoutCheck.COMBINE` | `"combine", KIT = "autonomy-kit"` |  |
| 71 | `FitoutCheck.KIT_ENTRY` | `"FE8"` | The autonomy kit's discovery: until it is found a new farm's kit is NOT_KNOWN (a near-future entry is known when found, not by a date). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `static int fails, checks` |  |
| 66 | `static boolean quietRun` |  |
| 189 | `Game game` |  |
| 190 | `BuildingsTemplate farm` |  |
| 191 | `BuildingsStacks stack` |  |
| 192 | `double cheap` |  |
| 193 | `double ordinary, diploma, dearDiploma` |  |
| 261 | `Set<String> offA, offB` |  |
| 262 | `Game.BuildQuote quoteA, quoteB` |  |
| 263 | `boolean placed` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 64 | 856 | **type** `public final class FitoutCheck` | A new building's equipment is chosen and priced at its order, kept on its site, saved, and delivered at its finish (R1e): Fitout, BuildingsStacks' lots, Game.fitWhatFinished(). |
| 73 | 6 | `static void check(String label, boolean ok, String detail)` |  |
| 80 | 1 | `static void section(String title)` |  |
| 82 | 1 | `static boolean near(double a, double b)` |  |

### the harness's own split and price (lines 84-184)

| line | len | member | says |
|---:|---:|---|---|
| 87 | 6 | `static double share(BuildingsTemplate t, Equipment piece)` | A piece's part of its template's cash, read off the catalogue (R1c call 10): its goods at the import price over the founding cash, for a piece with work; none for one carried in. |
| 95 | 9 | `static double goodsAt(Equipment piece)` | A built-in piece's goods at the import price, in founding money; 0 for one carried in. |
| 111 | 13 | `static double[] shell(BuildingsTemplate t, Set<String> off)` | One building's cash and points without these pieces, from the catalogue in money (REV-R1e): the founding cash less every built-in piece's goods is the frame (its labour, its own goods, the rest), the same a point in e... |
| 126 | 8 | `static double nonMaterial(Game g, double cash, double points)` | BuildingManager.nonMaterialCost()'s arithmetic written out: the cash, its founding labour (the points at the founding wage a point, never more than the cash over the expected level) taken out at the level and put back... |
| 136 | 3 | `static double buildingsPart(Game.BuildQuote q)` | A quote's work for its buildings alone: its sticker less the pad, the works, the span and the deep water, which no fitout moves but by the multiple. |
| 141 | 4 | `static double expectedPart(Game g, BuildingsTemplate t, Set<String> off, long n)` | What an order of n of t with these pieces off should be quoted for its buildings: the shell's price at the multiple on its points. |
| 147 | 6 | `static Set<String> rejected(Game g, BuildingsTemplate t, long quantity)` | The pieces a new building of t would not get now, by the rule the finish asked before R1e. |
| 154 | 5 | `static String lots(BuildingsStacks s)` |  |
| 160 | 1 | `static String lot(long n, Set<String> off)` |  |
| 162 | 5 | `static Map<String, Long> unfitted(BuildingsStacks s)` |  |
| 169 | 15 | `static List<BuildingManager.Completion> work(Game g, int points)` | The month's construction statements in SimulationEngine's order on `points` of site output; the completions. |

### the 1900 farm town (lines 185-285)

| line | len | member | says |
|---:|---:|---|---|
| 188 | 7 | **type** `static final class Farms` | A 1900 town where every discovery but the autonomy kit's is found, past the combine's date, with two builders' depots, their yard full (no material is bought, so no escalation). |
| 196 | 30 | `static Farms farmTown(String label) throws Exception` |  |
| 227 | 5 | `static void cheap(Farms f)` |  |
| 233 | 5 | `static void dear(Farms f)` |  |
| 239 | 7 | `private static void wages(Game game, double ordinary, double diploma)` |  |
| 247 | 5 | `static boolean cityOrder(Game g, BuildingsTemplate t, long n)` |  |
| 253 | 5 | `static boolean farmersOrder(Game g, BuildingsTemplate t, long n)` |  |
| 260 | 5 | **type** `static final class Two` | Both orders on site: A, two farms at original wages, and B, three farms at dear diploma wages. |
| 266 | 3 | `static Two placeBoth(Farms f)` |  |
| 271 | 14 | `static Two placeBoth(Farms f, boolean farmersB)` | ...B the farmers' order, or the city's (a site the city may stop is the city's alone). |

### 1 (lines 286-374)

| line | len | member | says |
|---:|---:|---|---|
| 288 | 84 | `static void splitSourced() throws Exception` |  |
| 373 | 1 | `static boolean apart(double a, double b)` |  |

### 2 (lines 375-411)

| line | len | member | says |
|---:|---:|---|---|
| 377 | 34 | `static void defaultCity() throws Exception` |  |

### 3 (lines 412-487)

| line | len | member | says |
|---:|---:|---|---|
| 414 | 73 | `static void twoOrders() throws Exception` |  |

### 4 (lines 488-559)

| line | len | member | says |
|---:|---:|---|---|
| 490 | 69 | `static void discoveryOnSite() throws Exception` |  |

### 5 (lines 560-618)

| line | len | member | says |
|---:|---:|---|---|
| 562 | 56 | `static void saveMidBuild() throws Exception` |  |

### 6 (lines 619-700)

| line | len | member | says |
|---:|---:|---|---|
| 622 | 11 | **type** `private record TractorPrice(double localCost, double imports, double inputTax, double gross)` | A carried tractor has no site work. |
| 623 | 9 | `static TractorPrice forOrder(Farms f, long quantity, double localUnits)` _(in FitoutCheck.TractorPrice)_ |  |
| 634 | 66 | `static void receipts() throws Exception` |  |

### 7 (lines 701-742)

| line | len | member | says |
|---:|---:|---|---|
| 703 | 39 | `static void shell() throws Exception` |  |

### 8 (lines 743-776)

| line | len | member | says |
|---:|---:|---|---|
| 745 | 31 | `static void r1dKept() throws Exception` |  |

### 9 (lines 777-919)

| line | len | member | says |
|---:|---:|---|---|
| 779 | 51 | `static void runInvoice() throws Exception` |  |
| 831 | 25 | `public static void main(String[] args) throws Exception` |  |
| 857 | 46 | `private static void tenthCashMachine() throws Exception` |  |
| 904 | 6 | `private static long[] branchJobs(Game g, BuildingsStacks fleet, String computer, String machine, int offComputer, int offMachine)` |  |
| 911 | 8 | `private static double payrollDifference(long[] before, long[] after, double[] wages)` |  |

