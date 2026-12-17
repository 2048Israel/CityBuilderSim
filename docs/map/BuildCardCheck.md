# BuildCardCheck.java - 3,202 lines · 64 methods · 1 constants · harnesses

`ham/citybuildersim/BuildCardCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The build card (0.7.25): BuildCard's figures for every building in
> buildings.json (143 since FR3, the Bulk Berth) held to
> the model's own reads - the quote, the land, the staffing tests, the
> markets, the investors' words and their gates - in a played city.
> 
> WHY. The card is what a player reads before spending the treasury on a
> building, and since 0.7.25 every card carries figures the model never
> printed before: a price per resident or per thousand meals, a maker's
> value added, land per unit, the investors' word and the first gate this
> building fails for them. A bar that divided by the wrong figure, a tag on
> a card that is not the best, an investors' line that claimed an order on
> site nobody placed, or a "this one:" that named a gate the building
> passes would be a confident wrong answer on the screen that spends. The
> screen is checked by eye; this holds what it is drawn from.
> 
> What this has to prove:
>   1. EVERY BUILDING HAS A CARD: each of the catalogue's buildings sits in
>      a group on its category's page - a market building on exactly one -
>      with a unit above zero or the "adds nothing" state.
>   2. THE HERO AND THE BARS ARE THE MODEL'S: the hero's figure is the
>      template's own; bar 1 is the quote at one over the unit, to the bit;
>      bar 2 is land per unit, the posts the city likely cannot fill per
>      10,000 served, or the share of an office's posts it could not staff;
>      value added is the market's prices on what one makes and uses; the
>      running cost is the upkeep and the filled posts at today's wages.
>   3. THE TAGS: only the strict best on a bar, only in a group of two or
>      more, and never in a group of one.
>   4. THE NOTES: each group's note reads the sector's own figures.
>   5. THE INVESTORS' LINE: "on site" exactly when an investor's order with
>      value is on the site (a fixture order by Luxury Retail), not for the
>      city's own; the word is Game.getLastInvestment() under the slot the
>      month files it in, the bank's under "Bank"; and after a load, the
>      bank's planner sees the bank (the load-path fix of 0.7.25).
>   6. THE GATES: each "this one:" gate caused by a fixture - no deposit,
>      nobody licensed, a building the city could not staff, no land, a
>      loss in the investors' estimate - and none for one that passes them.
>   7. THE VERDICT: the quote line's verdict in buildStack()'s order, and
>      for each refusal the same answer buildStack() gives.
>   8. THE WORD'S KIND (0.7.30): every sector's word in the town has a kind
>      that is not OTHER; an example of every phrase gets its kind, matched
>      as whole words and in WordKind's order; and a sector's investors are
>      its own buildings' lines, its word, and "building" while investors
>      have an order on site.
>   9. A RUN OF ORDERS (0.7.40): Build's funding page is sized to a run -
>      its invoice, each order priced on the yard the ones before it leave,
>      is what placing them in turn charges, to the bit, and more than the
>      orders quoted alone when the yard covers part; the gap is that less
>      the cash, an overdraft in full; and the run is walked as buildStack()
>      checks it - an order short of ground once the ones before it have
>      theirs, of a deposit or of licences stops it, with buildStack()'s own
>      answer there.
>   10. SERVED (0.7.41): every Build ring and NEEDS YOU row that is a
>       supply against a demand reads supply over demand, unclamped - each
>       row its owner's getter, to the bit - and CityNeeds' one verdict on
>       it is NEEDS YOU's own lines turned over: the same colour as the
>       row's level wherever the row is listed and nothing is on the way, a
>       tick only at 100% or more, and Jerus's case - general care at 90%,
>       off the list - amber and "short", shown on Build's tile before its
>       tick.
>   11. THE INTEREST ON ITS WHOLE COST (0.7.122): the gate after the loss
> ... (84 more lines in the source)

**Uses:** [BuildCard](BuildCard.md) (511), [BuildAdvice](BuildAdvice.md) (145), [CityNeeds](CityNeeds.md) (133), [Game](Game.md) (86), [BuildingsTemplate](BuildingsTemplate.md) (73), [BuildTiles](BuildTiles.md) (56), [Good](Good.md) (44), [Resource](Resource.md) (32), [CareType](CareType.md) (29), [Deposit](Deposit.md) (29), [Formats](Formats.md) (27), [Sectors](Sectors.md) (22), [Sector](Sector.md) (19), [BusinessInvestment](BusinessInvestment.md) (19), [SpreadPlanner](SpreadPlanner.md) (13), [World](World.md) (13), [Forestry](Forestry.md) (12), [Ports](Ports.md) (12), [BuildingManager](BuildingManager.md) (11), [ExtractionSector](ExtractionSector.md) (11), [Mining](Mining.md) (10), [Mortgage](Mortgage.md) (10), [Founding](Founding.md) (9), [GameFiles](GameFiles.md) (8), [JobType](JobType.md) (8), [BuildAdviceCheck](BuildAdviceCheck.md) (7), [Refining](Refining.md) (6), [HeavyIndustry](HeavyIndustry.md) (6), [HousingMarket](HousingMarket.md) (6), [CityLand](CityLand.md) (5)... and 51 more

**Used by (1):** [BuildingStackCheck](BuildingStackCheck.md)

## Sections

| line | section |
|---:|---|
| 334 | 1. EVERY BUILDING HAS A CARD |
| 534 | 2. THE HERO AND THE BARS |
| 729 | 3. THE TAGS |
| 765 | 4. THE NOTES |
| 797 | 5. THE INVESTORS' LINE |
| 886 | 6. THE GATES |
| 997 | 7. THE VERDICT |
| 1050 | 8. THE WORD'S KIND |
| 1254 | 9. A RUN OF ORDERS |
| 1381 | · 10. SERVED (0.7.41). Jerus, playing 0.7.39: the roads read "180%" and |
| 1633 | 11. THE INTEREST ON ITS WHOLE COST |
| 1777 | 12. THE MATERIALS' CARDS |
| 2284 | 13. A BERTH'S PAYBACK, THE OWNER AND THE DEPOT'S LINE (FR4, 2026-10-20) |
| 2495 | 14. THE LANDLORDS' CARD: THE LENDER'S TEST |
| 2734 | 15. ONE HOUSING FORECAST A READING |
| 2905 | 16. THE PAGE'S TILES |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 1053 | `BuildCardCheck.KIND_EXAMPLES` | `{ { "Built 2 Industrial Bakery - output short of demand", BuildCard.WordKind....` | The examples: a word shaped as the model files it, and the kind it must read as. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 177 | `static int fails` |  |
| 178 | `static PrintStream out` |  |
| 179 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 175 | 3028 | **type** `public class BuildCardCheck` | The build card (0.7.25): BuildCard's figures for every building in buildings.json (143 since FR3, the Bulk Berth) held to the model's own reads - the quote, the land, the staffing tests, the markets, the investors' wo... |
| 181 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 186 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 191 | 5 | `static void bits(String label, double actual, double expected)` |  |
| 197 | 5 | `static void quietly(Runnable r)` |  |
| 203 | 6 | `static BuildingsTemplate template(Game g, String name)` |  |
| 226 | 27 | `static Game town(Path root, String name)` | A played town with workers to spare: the founding, then a bank, shops, two bakeries, eight hundred houses, the three basic schools and a college, builders, roads, a clinic, police, power, water and one rail spur stand... |
| 254 | 14 | `private static void financingOnFoothill()` |  |
| 269 | 36 | `public static void main(String[] args) throws Exception` |  |
| 307 | 11 | `static List<BuildCard.Group> allGroups(Game g)` | Every page's groups: the market's nine, and the city's five ring by ring. |
| 320 | 13 | `static void printTown(Game g)` | The town as the cards read it, for the record. |

### 1. EVERY BUILDING HAS A CARD (lines 334-533)

| line | len | member | says |
|---:|---:|---|---|
| 336 | 197 | `static void everyBuilding(Game g)` |  |

### 2. THE HERO AND THE BARS (lines 534-728)

| line | len | member | says |
|---:|---:|---|---|
| 536 | 179 | `static void heroAndBars(Game g)` |  |
| 716 | 4 | `static long onSite(BuildingManager bm, BuildingsTemplate t)` |  |
| 722 | 6 | `static BuildAdvice.Measure measureOf(BuildCard.Group gr)` | The measure a city group was drawn for: the ring whose label is its title. |

### 3. THE TAGS (lines 729-764)

| line | len | member | says |
|---:|---:|---|---|
| 731 | 33 | `static void theTags(Game g)` |  |

### 4. THE NOTES (lines 765-796)

| line | len | member | says |
|---:|---:|---|---|
| 767 | 29 | `static void theNotes(Game g)` |  |

### 5. THE INVESTORS' LINE (lines 797-885)

| line | len | member | says |
|---:|---:|---|---|
| 799 | 86 | `static void theInvestors(Path root, Game g)` |  |

### 6. THE GATES (lines 886-996)

| line | len | member | says |
|---:|---:|---|---|
| 888 | 108 | `static void theGates(Game g)` |  |

### 7. THE VERDICT (lines 997-1049)

| line | len | member | says |
|---:|---:|---|---|
| 999 | 50 | `static void theVerdict(Game g)` |  |

### 8. THE WORD'S KIND (lines 1050-1253)

| line | len | member | says |
|---:|---:|---|---|
| 1127 | 97 | `static void theKinds(Game g)` |  |
| 1225 | 15 | `static boolean saysWhatTheyWeigh(BuildCard.SectorInvestors si, List<BuildCard.Investors> weighed)` | Whether a sector's line, which weighs nothing, says what its weighed buildings' lines add up to: whose orders are on their sites, how much, the longest wait, and the kind that makes (KT2). |
| 1242 | 11 | `static void shortWords() throws ReflectiveOperationException` | The compact card's text-only reader, without constructing a screen or starting the toolkit. |

### 9. A RUN OF ORDERS (lines 1254-1380)

| line | len | member | says |
|---:|---:|---|---|
| 1256 | 5 | `static Map<BuildingsTemplate, Long> run(Object...pairs)` |  |
| 1262 | 79 | `static void theRun(Game g)` |  |
| 1348 | 32 | `static void placedInTurn(Game g, Map<BuildingsTemplate, Long> orders, String when, boolean past)` | The orders of a run placed in turn: what they were charged, added up, is the invoice of the run up to each. |

### 10. SERVED (0.7.41). Jerus, playing 0.7.39: the roads read "180%" and (lines 1381-1632)

| line | len | member | says |
|---:|---:|---|---|
| 1396 | 1 | `private static int colour(int level, double share)` | A row's level as its rings' colour: red only where less than the whole of it is served (UX4). |
| 1407 | 10 | `private static boolean inItsColour(Game g, CityNeeds.Need n)` | A served row in its own colour: listed with nothing on the way, the row's (amber for red with the whole of it served, UX4); never red off the list; on the way only ever lowers the level. |
| 1419 | 37 | `private static void theAffordable(Game g)` | Places for the people and a fee half of them cannot pay: off the list, half served and in that half's colour (REV-UX4). |
| 1457 | 175 | `static void theServed(Game g)` |  |

### 11. THE INTEREST ON ITS WHOLE COST (lines 1633-1776)

| line | len | member | says |
|---:|---:|---|---|
| 1645 | 126 | `static void theInterest(Game g)` | consider()'s brake on the card (0.7.122, batch C1). |
| 1773 | 3 | `static double tillOf(Game g, String sector)` | What the card's test counts as the sector's till: its cash and what it holds abroad (Game.interestTest()). |

### 12. THE MATERIALS' CARDS (lines 1777-2283)

| line | len | member | says |
|---:|---:|---|---|
| 1793 | 78 | `static void theMaterials(Game g, Path root) throws Exception` | The materials buildings' cards (0.7.142, batch I13; spec-materials 2.13): each line a fixture causes, each figure against the model's own. |
| 1873 | 70 | `static void typedField(Game g)` | b. |
| 1945 | 34 | `static void moneyGate(Game g)` | c. |
| 1981 | 41 | `static void ownPowerAndOldMetal(Game g)` | d. |
| 2024 | 56 | `static void whoBuys(Game g)` | e. |
| 2082 | 27 | `static void crewRule(Path root)` | f. |
| 2111 | 31 | `static void hoverByType(Game g)` | g. |
| 2144 | 23 | `static void paybackByType(Game g)` | h. |
| 2168 | 85 | `static void paybackOfMixedMineCrews() throws Exception` |  |
| 2254 | 5 | `private static double minePayroll(BuildingsStacks stack, double[] wages)` |  |
| 2261 | 22 | `static Deposit unownedNearest(Game g, World w, Resource r, Deposit.FieldType type, int maxSites)` | The field of a type nearest the town's founding site whose centre plot nobody owns, of at most `maxSites` sites. |

### 13. A BERTH'S PAYBACK, THE OWNER AND THE DEPOT'S LINE (FR4, 2026-10-20) (lines 2284-2494)

| line | len | member | says |
|---:|---:|---|---|
| 2288 | 5 | `static void theBerthAndTheDepot(Path root, Game town)` |  |
| 2295 | 15 | `static boolean agreesWithAdvice(Game g, List<BuildingsTemplate> ports, BuildAdvice.Measure m)` | Whether the card's payback for every terminal of the measure's kind says what the advice would do: it pays back (PAYS, or UPKEEP, which the break-even does not see) exactly when portTerminal() orders that terminal, wi... |
| 2311 | 4 | `static boolean finite(double...v)` |  |
| 2316 | 116 | `static void berthPayback(Path root)` |  |
| 2434 | 60 | `static void freightsCards(Game g)` | Freight's cards: owned by Freight (the Rail cards no longer say "the rail sector"), and the Truck Depot's line is Haulage's own. |

### 14. THE LANDLORDS' CARD: THE LENDER'S TEST (lines 2495-2733)

| line | len | member | says |
|---:|---:|---|---|
| 2498 | 3 | `static void landlordsOrder(Game g, BuildingsTemplate home, double cash, double rent)` | Game.considerOnMortgage(), the landlords' order, run for one home with the funds and the rent given: the order the card is held to. |
| 2503 | 19 | `static void landlordsOrder(Game g, BuildingsTemplate home, long n, double cash, double rent)` | ...for n of them. |
| 2524 | 16 | `static void landlordsConsider(Game g, BuildingsTemplate home)` | Game.consider(), the month's own door, run for one home: the order from the estimate on. |
| 2542 | 10 | `static String lenderWords(BuildCard.Gate gate)` | BuildScreen.lenderWords(), a package-private static of the build screen, read through reflection: it needs no toolkit (RunWorksCheck's way). |
| 2554 | 179 | `static void theLender(Game g, Game shared)` | Section 14 on g, a town of its own; shared is the town sections 1 to 13 read, whose House has no tenant after section 9. |

### 15. ONE HOUSING FORECAST A READING (lines 2734-2904)

| line | len | member | says |
|---:|---:|---|---|
| 2737 | 1 | **type** `record Forecasts<T>(T read, long built)` | What something reads, and how many housing forecasts it builds (HousingMarket.forecasts). |
| 2739 | 5 | `static<T> Forecasts<T> forecasts(java.util.function.Supplier<T> reading)` |  |
| 2745 | 1 | `static boolean sameBits(double a, double b)` |  |
| 2748 | 7 | `static Mortgage.Decision bareLender(Game g, BuildingsTemplate home, double rent)` | Mortgage.decide() asked of one home call by call, its rent given: the lender's answer the card has to say. |
| 2757 | 28 | `static String homesDiffer(Game g, Map<String, Double> rents)` | The landlords' homes weighed and appraised together, held to each home read alone, on forecasts of its own; the first that differs, or null. |
| 2787 | 12 | `static void homesMove(Game g, String what, Runnable move)` | One way the forecast's inputs move, between two readings of the homes: the first reads what stood before it, the second the bare figures after it. |
| 2800 | 104 | `static void theHomesOnOneForecast(Game g)` |  |

### 16. THE PAGE'S TILES (lines 2905-3202)

| line | len | member | says |
|---:|---:|---|---|
| 2907 | 3 | `static BuildTiles.Page tilesOf(Game g, BuildAdvice.Category c)` |  |
| 2912 | 5 | `static double shortBy(BuildTiles.Cluster k)` | How short a group is, as its page sorts by it: a city group's ring, a market one's supply. |
| 2919 | 1 | `static boolean unjudged(BuildingsTemplate t)` | Whether its owner buys a kind for what the investors' estimate does not see: a research lab, a tank farm. |
| 2921 | 4 | `static boolean ordered(List<Double> values)` |  |
| 2927 | 5 | `static List<String> titles(BuildTiles.Page p)` | A page's groups' titles, in its order. |
| 2933 | 269 | `static void theTiles(Game g)` |  |

