# InvestCheck.java - 2,451 lines · 24 methods · 2 constants · harnesses

`ham/citybuildersim/InvestCheck.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Verifies the private investment engine: forecasting, the demand tests, and
> the brake. Not part of the game.
> 
> REWRITTEN FOR THE SECTOR TEMPLATE (2026-09-11). The planners used to be
> four methods on BusinessInvestment that took the city's figures as
> arguments - planRealEstate(jobs, homes, burden, output, orders) - so the
> fixture fed them numbers. Each sector plans for itself now, off its own
> buildings and the city it is attached to (Sector.plan), and the numbers
> come from a real Game. So the fixture is a city put into a stated shape
> with instant builds, asked what it would do. The arithmetic the old
> fixture pinned - the trend, the lead time, the order size, the brake, the
> costing, the land cap - is still asked of BusinessInvestment directly.
> 
> FIXTURES (FS9). Each section stands its own town or city, put into its stated shape by the model's own doors. The builders' price (0.7.19)
> is read once the town has stood twelve months, with the wage schedule set by EconomyManager.updateWages() - the founding ladder over
> what it was by a stated rise - so the builders' index is the rise that was set, not the labour market's draw. The run of the
> playtest's city (section h, AHEAD_MONTHS) is PLAYED and COUNTED: how often a business built ahead in it is printed, and what is
> asserted is the identities over the run (the tally is consistent; no order clears for more than was asked), because that a
> business may build ahead is caused in its own section. WHY: the played city moved under both - its wages at month twelve, and the
> orders it judged in 360 months.

**Uses:** [BusinessInvestment](BusinessInvestment.md) (100), [BuildingsTemplate](BuildingsTemplate.md) (51), [Game](Game.md) (43), [BuildingManager](BuildingManager.md) (39), [Sector](Sector.md) (22), [BuildingsStacks](BuildingsStacks.md) (22), [Good](Good.md) (20), [JobType](JobType.md) (20), [WageBand](WageBand.md) (18), [Construction](Construction.md) (16), [EconomyManager](EconomyManager.md) (15), [Sectors](Sectors.md) (8), [AutoBuilder](AutoBuilder.md) (7), [BuildAdvice](BuildAdvice.md) (7), [GameFiles](GameFiles.md) (6), [PopulationManager](PopulationManager.md) (6), [BuildingType](BuildingType.md) (5), [PayTier](PayTier.md) (5), [GoodsMarket](GoodsMarket.md) (5), [MoneyAudit](MoneyAudit.md) (4), [BusinessDebtManager](BusinessDebtManager.md) (4), [FamilyModel](FamilyModel.md) (3), [Retail](Retail.md) (3), [Founding](Founding.md) (3), [RealEstate](RealEstate.md) (2), [Household](Household.md) (2), [FamilyStructure](FamilyStructure.md) (2), [Trade](Trade.md) (2), [Materials](Materials.md) (2), [NewUnit](NewUnit.md) (1)... and 13 more

## Sections

| line | section |
|---:|---|
| 152 | · 1. the trend |
| 168 | · 2. lead time |
| 188 | · 3. real estate reads JOBS |
| 275 | · 4. retail |
| 373 | · 5. industry |
| 458 | · 6. THE BRAKE |
| 484 | · 6b. ON ITS WHOLE COST (0.7.113) |
| 487 | · 7. costing matches the build path |
| 502 | · 8. order sizing |
| 558 | · 9. construction expands itself |
| 640 | · 10. construction earns as it builds |
| 701 | · 11. an idle builder keeps a core crew, not full crews |
| 761 | · 12. land is the one thing that can say no |
| 974 | · 13. land is part of what a building costs |
| 993 | · 14. distress |
| 1052 | · 15. every building gets the crew it can use |
| 1144 | · 16. the landlords' order is the gap, whatever is on site (BA1) |
| 1198 | · 17. the builders keep what their repairs and queue need |
| 1247 | · 18. a band nobody can fill (0.7.18) |
| 1310 | · 19. the builders' price (0.7.19) |
| 1878 | EVERY BUSINESS MAY BUILD AHEAD (BA1, 2026-11-02) |
| 1914 | · (a) a sector with its own order on site orders again, and counts it as supply |
| 1986 | · (b) the order's size and (c) the horizon |
| 2059 | · (d) the interest on the wait |
| 2135 | · (e) the wait counts |
| 2188 | · (f) the sector's own posts on site are spoken for |
| 2247 | · (h) how often it happens in a real run |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 2250 | `InvestCheck.AHEAD_MONTHS` | `360` | Months the playtest's city is played with every order watched. |
| 2330 | `InvestCheck.BOOK_HOUSES_STOOD` | `100, BOOK_DEPOTS_STOOD = 2, BOOK_MONTHS_PLAYED = 3, BOOK_HOUSES_ON_SITE = 5` | The young town's shape: the homes and the builders' depots stood by fiat, the months played before the order, and the houses then on site (the book). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `static int fails` |  |
| 35 | `static PrintStream out, quiet` |  |
| 2253 | `final Game g` |  |
| 2254 | `int judged, cleared, clearedAhead, overAsked` |  |
| 2255 | `long largestCleared` |  |
| 2256 | `String largestSector` |  |
| 2257 | `final java.util.Set<Integer> monthsJudged` |  |
| 2258 | `final java.util.Map<String, Integer> aheadBySector` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 2419 | **type** `public class InvestCheck` | Verifies the private investment engine: forecasting, the demand tests, and the brake. |
| 37 | 6 | `static void check(String label, double actual, double expected)` |  |
| 45 | 6 | `static void check(String label, double actual, double expected, double tolerance)` | The same, within a stated tolerance - for sums of shares, whose rounding scales with the output. |
| 52 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 57 | 3 | `static BuildingsTemplate template(Game g, String name)` |  |
| 62 | 14 | `static Game city(Path root, String name)` | A fresh city, currency and world pinned, land by fiat. |
| 78 | 4 | `static void month(Game g)` | One month, quietly. |
| 84 | 49 | `static void legacyPartialFill(Path root)` | Full occupancy decides eligibility; sparse current rent only ranks the legacy alternatives. |
| 134 | 1617 | `public static void main(String[] args) throws Exception` |  |
| 1771 | 106 | `static void wholeCost(Path root)` | ON ITS WHOLE COST (0.7.113, batch I2b; Jerus's decisions A and A13, "test every order on its whole cost, whoever pays"). |

### EVERY BUSINESS MAY BUILD AHEAD (BA1, 2026-11-02) (lines 1878-1913)

| line | len | member | says |
|---:|---:|---|---|
| 1897 | 8 | `static void buildAhead(Path root)` |  |
| 1907 | 6 | `static void clearSite(BuildingManager bm, BuildingsTemplate t)` | A fixture's site taken off the queue: its buildings under construction and their progress both nothing (the order is gone, as if cancelled). |

### (a) a sector with its own order on site orders again, and counts it as supply (lines 1914-1985)

| line | len | member | says |
|---:|---:|---|---|
| 1916 | 69 | `static void shopsOnSite(Path root)` |  |

### (b) the order's size and (c) the horizon (lines 1986-2058)

| line | len | member | says |
|---:|---:|---|---|
| 1988 | 70 | `static void sizeAndHorizon(Path root)` |  |

### (d) the interest on the wait (lines 2059-2134)

| line | len | member | says |
|---:|---:|---|---|
| 2061 | 73 | `static void waitCarries()` |  |

### (e) the wait counts (lines 2135-2187)

| line | len | member | says |
|---:|---:|---|---|
| 2137 | 50 | `static void theWaitCounts(Path root)` |  |

### (f) the sector's own posts on site are spoken for (lines 2188-2246)

| line | len | member | says |
|---:|---:|---|---|
| 2190 | 56 | `static void postsOnSite(Path root)` |  |

### (h) how often it happens in a real run (lines 2247-2451)

| line | len | member | says |
|---:|---:|---|---|
| 2252 | 39 | **type** `static final class AheadWatch implements BusinessInvestment.OrderWatch` |  |
| 2260 | 1 | `AheadWatch(Game g)` _(in InvestCheck.AheadWatch)_ |  |
| 2262 | 17 | `void saw(String sector, long quantity, long built, boolean mortgage)` _(in InvestCheck.AheadWatch)_ |  |
| 2281 | 3 | `public void invested(BusinessInvestment.Decision d, double cash, double perUnitProfit, Game.Afford found)` _(in InvestCheck.AheadWatch)_ |  |
| 2286 | 4 | `public void mortgaged(long asked, java.util.function.LongToDoubleFunction costOf, double cash, double noiPerUnit, double annual...` _(in InvestCheck.AheadWatch)_ |  |
| 2292 | 21 | `static void howOftenInARun(Path root)` |  |
| 2333 | 7 | `static double boughtAbroad(Game g, GoodsMarket m)` | What the town bought abroad of a good in the month just played: the Partners page's snapshot where there is one, the market's own import fills and draws where there is not. |
| 2342 | 5 | `static double sitesDrew(BuildingManager bm)` | What the sites' work drew on in the month just played, over every stack: the builders' purchase for the month (BuildingManager.takeMaterialsDue() takes the same sum). |
| 2348 | 102 | `static void investorsCount(Path root)` |  |

