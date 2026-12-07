# RES5Check.java - 1,586 lines · 62 methods · 5 constants · harnesses

`ham/citybuildersim/RES5Check.java` - generated 2026-12-07 by CodeMap; line numbers are as of that run.

> Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing,
> and an unsold row's ask falls a markdown a month, with nothing but a funded close moving a title, money or a price.
> 
> WHY: HO1 stopped Real Estate demolishing homes for money, and then nothing took the place of the exit: the ordinary and
> distressed rules refused ("its homes are held, not demolished for money") and the homes were held with their bills, listed
> to nobody. The sellers who must sell asked 80% of the quote at the least, and an ask tied to the quote rose with it.
> 
> What this has to prove (docs/queue/RES5.md, "Caused acceptance"; spec-real-estate 6.2):
>  1. an ordinary exit lists Real Estate's homes standing: structure, land, material and money stay where they were;
>  2. a distressed exit the same, its intent kept;
>  3. an unsold row's ask falls a markdown a month with no inflow and no trade, and a rise in the quote does not lift it;
>  4. a fresh, dearer inflow lifts a class's mean ask by composition only: the older row keeps falling, the markdown is its own flow;
>  5. a seller's ask at the tick still sells nothing a buyer cannot fund: the homes are held, the row kept;
>  6. a class Real Estate is selling lists its exit and no ordinary lot beside it: no home in two listings;
>  7. tenants buy their own homes or refuse and stay tenants; a vacant home sold is lived in by its buyer;
>  8. an exit sells under the lender's value to a household, and Real Estate buys no seller's lot in a class it is selling;
>  9. a short sale: Real Estate's spare cash pays the gap, or the sale is refused; no insurance claim, no bank loss;
> 10. a partial sale leaves the row and its ask; the last sale ends the row;
> 11. a city saved mid-marketing and loaded asks and closes the next month as the city that saved;
> 12. a redenomination scales the asks and the tick together;
> 13. rows meet where their asks agree, on the ask grid: months of exits never hold two rows of a class and intent at one ask, every ask
>     is a grid point, a class and intent holds no more rows than the months it put homes up in nor than the grid's points from the tick
>     to its dearest ask, every row reaching the tick is one row there, and a thousand times the homes make no more rows.
> The stranger review's (REV-RES5, on 786f08f2c), each through the search or the month as a player's city reaches it:
> 14. an exit's let homes of a class at several asks are several offers to its tenants: a fresh, dearer ask hides no older, cheaper one;
> 15. what tenants ask of their exit homes and do not get when the homes run out is not the class's demand: its quote stays its twin's;
> 16. a fresh inflow a month or two after a markdown lifts no continuing row's ask: fresh homes are a row and a lot of their own;
> 17. a quote under the tick strikes no ask under it, and nothing closes under it.
> Its delta look (on 1553f908f, where rows listed about as long met at the lower ask):
> 18. no row's ask falls faster than its own schedule: homes taken in at a quote and a month later at 20% over it ask their own grid
>     points less a step a month on, and homes entering beside an ancient row at the tick keep their own markdown, month after month.
> Its second (on 80cfab01a, where a seller past twelve asks met its two nearest at the lower, again and again, and the reform keyed the
> rows with that cap before it scaled the flows):
> 19. each home's ask, put up beside a seller's rows month after month for ten years at a quote steady, rising, falling and wandering,
>     stays under its own schedule by less than JOIN_STEPS + 1 markdowns (1 - .99^3 = 2.9701% at 1%) and never rises; at a steady quote a seller adds a row at most
>     every JOIN_STEPS + 1 months, and never more rows than the grid's points;
> 20. a redenomination with a thirteenth exit row put up since the month's keying changes no row: every ask, the tick and every flow
>     scaled once, no markdown, and what the rows ask foots before and after.
> The ALL dry run on d801fa34f (PriceLevelCheck's twins parted: the tick was today's cent in a city founded at 1900's prices):
> 21. money is neutral to the grid: the same city founded in a JVM of its own at today's prices and at 25 times them, its homes put up
>     month after month at a quote steady, rising, falling and wandering, strikes every ask on the same point of the grid, as many rows
>     the same months listed, every ask and the tick its level times the founding's, within PriceLevelCheck's tolerances.

**Uses:** [HomeMarket](HomeMarket.md) (301), [HomeMarketCheck](HomeMarketCheck.md) (118), [Game](Game.md) (43), [HousingInventory](HousingInventory.md) (39), [Household](Household.md) (30), [BuildingsTemplate](BuildingsTemplate.md) (20), [BusinessInvestment](BusinessInvestment.md) (7), [PriceLevelCheck](PriceLevelCheck.md) (5), [HousingRecipe](HousingRecipe.md) (3), [ParkingCheck](ParkingCheck.md) (3), [PriceLevel](PriceLevel.md) (3), [HousingForms](HousingForms.md) (2), [HomeLoan](HomeLoan.md) (2), [MoneyAudit](MoneyAudit.md) (1), [HouseholdBalance](HouseholdBalance.md) (1), [EconomyManager](EconomyManager.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [RealEstate](RealEstate.md) (1), [AllChecks](AllChecks.md) (1), [WorldData](WorldData.md) (1), [TempDirs](TempDirs.md) (1)

## Sections

| line | section |
|---:|---|
| 134 | fixtures |
| 196 | 1, 2: the exits |
| 280 | 3, 4: the asks |
| 410 | 5 to 10: the closings |
| 711 | 11 to 13: the save, the money, the rows |
| 841 | 14 to 17: the stranger review's (REV-RES5) |
| 1114 | 18: its delta look's (REV-RES5 on 1553f908f) |
| 1215 | 19 and 20: its delta look's (REV-RES5 on 80cfab01a) |
| 1448 | · 21. the grid at another price level |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 1451 | `RES5Check.LEVEL_CHILD` | `"--level-rows"` | The flag a child JVM is started with to print section 21's rows for the city at its own price level. |
| 1454 | `RES5Check.LEVELS` | `{ 1, 25 }` | The price levels, as multiples of today's, the twins of section 21 are founded at in JVMs of their own: today's, and dearer than any. |
| 1457 | `RES5Check.LEVEL_MONTHS` | `36` | The months section 21's city puts homes up. |
| 1463 | `RES5Check.LEVEL_QUOTE` | `50_000` | Section 21's class quote at the start, in today's money, priced at the founding's level: set, not read from the fixture city, whose wages, land and utilities are literals (HomeMarketCheck.homeCity) and whose quotes ar... |
| 1466 | `RES5Check.LEVEL_CHILD_MINUTES` | `5` | The minutes a child of section 21 may take before it is killed and fails. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 57 | `static int fails` |  |
| 58 | `static int checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 55 | 1532 | **type** `public class RES5Check` | Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing, and an unsold row's ask falls a markdown a month, with nothing but a funded close moving a ti... |
| 60 | 5 | `static void check(String label, boolean ok)` |  |
| 66 | 3 | `static void close(String label, double got, double want, double rel)` |  |
| 70 | 4 | `static void section(String title)` |  |
| 75 | 58 | `public static void main(String[] args)` |  |

### fixtures (lines 134-195)

| line | len | member | says |
|---:|---:|---|---|
| 137 | 11 | `static double[] titles(Game g)` | Real Estate's titles of every class: owned, vacant and listed (vacant + occupied). |
| 150 | 6 | **type** `record Physical(long homes, long stack, double land, double metal, double[] pools)` | What stands and where the money is: structures, land Real Estate uses, the city's old steel, and every money pool. |
| 151 | 4 | `static Physical of(Game g, BuildingsTemplate t)` _(in RES5Check.Physical)_ |  |
| 158 | 8 | `static Game city(String label)` | Every housing form standing, 40 structures each, all Real Estate's and nearly all vacant, its till full, the quotes struck; nobody buying. |
| 168 | 1 | `static HousingInventory.Stock freehold(Game g)` | A freehold class with twenty vacant homes or more (no common account), and its structure. |
| 170 | 1 | `static BuildingsTemplate templateOf(Game g, Key key)` |  |
| 173 | 4 | `static HomeMarket.Exit exitOf(HomeMarket hm, Key key, HomeMarket.Intent intent, int age)` | A class's exit row of an intent listed so many months (RES5: rows are keyed by their asks, and only rows at one ask are one). |
| 178 | 5 | `static List<HomeMarket.Listing> lotsOf(List<HomeMarket.Listing> ls, Key key)` |  |
| 184 | 4 | `static HomeMarket.Listing exitLot(List<HomeMarket.Listing> ls, Key key, boolean occupied)` |  |
| 190 | 5 | `static void setExitAsks(HomeMarket hm, double ask)` | Sets every exit row's ask, as a save would hold it. |

### 1, 2: the exits (lines 196-279)

| line | len | member | says |
|---:|---:|---|---|
| 198 | 52 | `static void ordinaryExit()` |  |
| 251 | 28 | `static void distressedExit()` |  |

### 3, 4: the asks (lines 280-409)

| line | len | member | says |
|---:|---:|---|---|
| 282 | 50 | `static void declining()` |  |
| 334 | 38 | `static void cohortsDecline()` | ...and a seller who must sell (an estate's homes, as the month takes them in) the same: its own ask, marked down, not the quote's. |
| 373 | 4 | `static HomeMarket.Cohort estateOf(HomeMarket hm, Key key)` |  |
| 378 | 31 | `static void inflow()` |  |

### 5 to 10: the closings (lines 410-710)

| line | len | member | says |
|---:|---:|---|---|
| 412 | 37 | `static void unfunded()` |  |
| 450 | 4 | `static double countOf(Game g, Key key)` |  |
| 455 | 30 | `static void noDuplicate()` |  |
| 486 | 40 | `static void tenants()` |  |
| 532 | 9 | `static void letQuote()` | An exit's let homes are offered to their own tenants alone: not the class's supply, so a class all let and all up for sale keeps its twin's quote, month by month; its vacant homes are the market's, and a class all emp... |
| 546 | 26 | `static void tenantAsk()` | ...and a tenant's ask of its own exit home is not the class's demand either (counted, the tenants buying theirs, a thousand a month in a class of 100,000, would hold the pressure at +1 and lift the quote 4% a month); ... |
| 574 | 22 | `static double[] twinQuotes(String label, boolean let)` | Two twin cities, a freehold class all let (or all empty), the first putting all of it up; six months of the market: {its quote, the twin's, the first's vacant homes listed, the twin's listed}. |
| 597 | 46 | `static void noSelfBid()` |  |
| 644 | 38 | `static void shortSale()` |  |
| 683 | 27 | `static void partialAndLast()` |  |

### 11 to 13: the save, the money, the rows (lines 711-840)

| line | len | member | says |
|---:|---:|---|---|
| 713 | 22 | `static void reload()` |  |
| 737 | 21 | `static void unbuilt()` | A form Real Estate never built: none held, none put up, and the planner's questions of it answer without a fault (the played city, 12-06: the inventory refuses a class it does not know). |
| 759 | 6 | `static List<String> rows(HomeMarket hm)` |  |
| 766 | 15 | `static void redenomination()` |  |
| 782 | 58 | `static void bounded()` |  |

### 14 to 17: the stranger review's (REV-RES5) (lines 841-1113)

| line | len | member | says |
|---:|---:|---|---|
| 844 | 5 | `static void setExitAsk(HomeMarket hm, Key key, double ask)` | Sets the ask of a class's exit rows only, as a save would hold it. |
| 851 | 3 | `static double leastDown(Game g, double price)` | The savings a household needs to put down the least it may on a home at this price, with the closing tax. |
| 856 | 5 | `static void allLet(Game g, Key key)` | A class every home of which is Real Estate's and let. |
| 867 | 38 | `static void tenantBands()` | A class's let homes put up at two asks, an older one marked down and a fresh one at the quote, are two offers to its tenants, its tenants spread over them as the homes are: those who can pay only the older one's ask b... |
| 911 | 36 | `static void tenantsLeft()` | Tenants who ask more of their exit homes than there are: what they are left wanting is not the class's demand (its let homes for sale are not its supply, list()), so the month's quote is its twin's, whose tenants aske... |
| 949 | 9 | `static double[] oldest(HomeMarket hm, Key key, HomeMarket.Kind kind)` | The row of a class's exits, or its cohorts of a kind, that has stood longest (rows that meet keep the older months). |
| 960 | 5 | `static double cohortHomes(HomeMarket hm, HomeMarket.Kind kind, Key key)` | The homes of a class a seller kind holds for sale, all its rows. |
| 966 | 1 | `static double soldHomes(HomeMarket hm)` |  |
| 967 | 1 | `static double soldValue(HomeMarket hm)` |  |
| 975 | 51 | `static void freshApart()` | Fresh homes one month and two after the first were marked down, at a quote 20% up each time: a leaver's through the month's intake, and an exit's; the row that has stood longest asks its own ask less the markdown, exa... |
| 1032 | 33 | `static boolean[] freshLots(int months)` | A leaver's homes and an exit listed and marked down for so many months, then fresh ones of each at a quote 20% up, taken in as the month takes them in and listed as it lists them: {the leaver's fresh homes came in, th... |
| 1070 | 43 | `static void subTick()` | A class quoted under the tick: an exit put up and a leaver's homes taken in by the month ask the tick, are marked down no further, and close at it (REV-RES5 4: the intake took a positive quote as it stood, and a row u... |

### 18: its delta look's (REV-RES5 on 1553f908f) (lines 1114-1214)

| line | len | member | says |
|---:|---:|---|---|
| 1117 | 1 | `static void putUp(Game g, HomeMarket hm, BuildingsTemplate t, Household.HomeKey hk, Key key, double quote)` | A class's quote set, as a save would hold it, then a leaver's three homes (the month's intake takes them in) and an exit's, put up. |
| 1120 | 7 | `static void putUp(Game g, HomeMarket hm, BuildingsTemplate t, Household.HomeKey hk, Key key, double quote, double homes)` | ...the leaver's homes so many. |
| 1129 | 8 | `static boolean[] onSchedule(HomeMarket hm, Key key, int age, double ask)` | {a class's leavers' row listed so many months asks this, its exit row the same}. |
| 1139 | 7 | `static String asksOf(HomeMarket hm, Key key, double per)` | A class's leavers' and exit rows, each "kind ask (months listed)", the asks per hundred of a quote. |
| 1155 | 59 | `static void ownSchedule()` | No row's ask falls faster than its own schedule, the quote it came in at less MARKDOWN for each month listed (REV-RES5's delta look on 1553f908f: rows listed about as long met at the lower ask, so homes taken in at 10... |

### 19 and 20: its delta look's (REV-RES5 on 80cfab01a) (lines 1215-1447)

| line | len | member | says |
|---:|---:|---|---|
| 1218 | 17 | `static Map<Integer, Double> points(HomeMarket hm, Key key, boolean leavers)` | A seller's rows of a class, the leavers' (uninsured) or the exit's (ordinary), as their points of the grid and the homes at each; null if a row asks off the grid. |
| 1237 | 5 | `static Map<Integer, Double> model(List<double[]> intakes, int now)` | What a seller's homes put up so far ask after month `now`, by the model: each intake {month, quote, entry point, homes} its entry less a point a month listed. |
| 1244 | 12 | `static int added(Map<Integer, Double> before, Map<Integer, Double> after, double homes)` | The one point at which `after` holds `homes` more than `before`, the rest the same; -1 if not so. |
| 1267 | 76 | `static void eachHome()` | Each home's ask against its own schedule, for years: a seller's homes of a class put up every month, a leaver's (the month's intake) and an exit's while Real Estate has titles to put up, at a quote held two years, the... |
| 1350 | 25 | `static void joinedMonths()` | Homes joining a row bring their months in: a leaver's tenth of a home listed a month, then three tenths more at the same quote, which join its row a step under their own point, are one row whose months listed are its ... |
| 1377 | 5 | `static boolean noRise(Map<Integer, Double> before, Map<Integer, Double> after, int fresh)` | A seller's dearest point a month on is under its dearest before, or at most the month's fresh ask's point: no row's ask rose. |
| 1384 | 5 | `static boolean close(Map<Integer, Double> a, Map<Integer, Double> b)` | Two maps of points to homes alike, to a rounding. |
| 1397 | 50 | `static void reform()` | A currency reform changes no market: a seller's twelve exit rows of a class, keyed by the month, and a thirteenth put up since, then a redenomination: the rows and their homes are what they were, every ask and the tic... |

### 21. the grid at another price level (lines 1448-1586)

| line | len | member | says |
|---:|---:|---|---|
| 1474 | 32 | `static List<String> levelRows()` | Section 21's city at the level its JVM is founded at (PriceLevel.FACTOR): a leaver's homes put up each month and an exit's every third, for LEVEL_MONTHS months at a quote from LEVEL_QUOTE steady, rising, falling and w... |
| 1508 | 33 | `static List<String> levelChild(double level)` | Section 21's rows from a JVM founded at `level` times today's prices, or null when it failed (and said so). |
| 1549 | 37 | `static void levels()` | Money is neutral to the grid (the ALL dry run on d801fa34f: PriceLevelCheck's four twins parted, worst 4.78e-05 of Real Estate's cash at month 9, as the tick was today's cent in a city founded at 1900's prices and its... |

