# NewUnitCheck.java - 2,386 lines · 60 methods · 3 constants · harnesses

`ham/citybuildersim/NewUnitCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> A new building is read as it would run, not as the fleet standing runs: NewUnit beside the template, read by every
> future-building figure.
> 
> WHY (QN1, R2e's fifth review). In a city founded the 1900 way a template's live figures are the standing fleet's mix, while
> a building ordered now is fitted with whatever EquipmentFit.fittedForNew() keeps: a Vehicle Works fleet carrying the
> welding robot has fewer unskilled posts than the plant that cannot carry the robot's delivered invoice. The investors, the Build card,
> the order bar, the staffing gate, the posts and draw on site, the bank's new-branch fee gate and the power ahead each
> quoted the standing fleet. NewUnit.of() resolves one new building's figures where they are
> read, and the template stays what is ordered, stacked and keyed.
> 
> No oracle here resolves a proposal. Each expected value is taken from the ACTUAL state a new building runs: the fleet's
> stack set unfitted for the pieces a new one would not get, the recipes applied, and the template's live figures read
> there, or a door read through the standing routes (NewUnit.standing(), or the investors' door under
> NewUnit.standingWhile(): the template as it stands, as main read it), then the fitting restored; or it is composed from
> the recipe data. A wrong proposal therefore cannot reach both sides (REV-QN1, B). The fleet's own figures appear only as
> each section's PREMISE: that the expected value differs from what a reader of the fleet would give, so a reader that
> kept reading the fleet fails.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. A city founded the default way reads every template as it stands (nothing proposed, the same posts, draw, makes and
>      uses), and no recipeChanges "without" block in buildings.json moves land, which NewUnit does not carry.
>   2. The rejected welding robot: the actual new plant needs more unskilled workers, and the new unit, the
>      investors' estimate, the appraisal and the investors' summary all read the new plant's.
>   3. The staffing boundary with arrivals closed: the Build card carries the new plant's posts and running bill, the
>      investors' own gate is STAFFING where the fleet's posts would pass, and the order bar counts the posts for two.
>   4. The pulp mill's saved choice is kept, not re-chosen afresh by the moved prices (a guard).
>   5. The bank's new-branch estimate and fee gate price the new branch's own clerks once, on the one branch that has them,
>      and the gate's boundary is told from the removed (N + 1) x (C + extra) one. The same quote is held to the actual
>      payroll of three branches with one business computer missing.
>   6. With the robot accepted again the new unit's figures equal the template's, the template being the same object.
>   7. Identities: the card, the appraisal and the investors keep the catalogue template through a month and a changed
>      fitting input; the Build screen's own card, drawn kept, keeps the Build button and steps it was drawn with a month
>      on, whose steps pressed then reprice the order bar at the actual new plants' posts and whose Build button orders the
>      catalogue template; and the order on site is not touched by reading it.
>   8. What is on site counts the actual new plants' posts, and the landlords' head shortage counts them too.
>   9. The power ahead of a queued changed draw: two Cement Plants without their rotary kiln add the shaft kilns' draw,
>      not the fleet's, and only from their completion.
>  10. What a queued changed crew asks of the city: two Shared Services Centres without their computer add their own
>      college posts to the colleges' places (CityNeeds.hires()) and their own posts to the landlords' head shortage.
>  11. Power ahead: a queued Coal Power Plant whose new unit rejects the turbine and the pulverised coal generates less,
>      and the power measure reads that generation.
>  12. The card's goods: a new Electric Arc Furnace without its continuous caster burns fuel oil, and the card's words and
>      its group's heading say it; a new Logging Camp without its chainsaw cuts less, and the card's outlets and its
>      sentences say that cut; and a tripwire that no piece changes which goods are made, nor what a building on typed
>      ground makes, where the heading's made words and stands() would read a new unit and the fleet alike.
>  13. Held for one pass (AP1, WorksValue.hold()), on section 9's queued plants: inside a scope the power ahead at every
>      horizon, and a power plant's avoided loss, are the bare figures to the bit; an order, a rush and a priority placed
>      inside it, and the progress and the builders-first switch moved by hand, are read at the next call; one schedule is
>      built for the scope with nothing changed on site (a count, WorksValue.SCHEDULES); a second city (saved and loaded),
>      a second thread, and the second city's hold nested in g's read their own bare figures and leave g's scope as it
>      was; closed, nothing is held.
> 
> Sections 7 and 12 draw on the JavaFX toolkit (ui.KeptBench, KeptCheck's way); where it cannot start, their card parts
> are said to be skipped, section 7 orders through buildStack() and says so, and the rest runs: the harness exits 0
> without them, as KeptCheck does.

**Uses:** [JobType](JobType.md) (119), [Game](Game.md) (90), [WorksValue](WorksValue.md) (58), [BuildingsTemplate](BuildingsTemplate.md) (57), [BuildCard](BuildCard.md) (55), [NewUnit](NewUnit.md) (52), [Good](Good.md) (40), [BuildAdvice](BuildAdvice.md) (35), [Sector](Sector.md) (28), [WageBand](WageBand.md) (27), [BuildingsStacks](BuildingsStacks.md) (24), [HistoricalLicenceCheck](HistoricalLicenceCheck.md) (22), [BuildingManager](BuildingManager.md) (17), [KeptCheck](KeptCheck.md) (16), [BusinessInvestment](BusinessInvestment.md) (16), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (15), [KeptBench](KeptBench.md) (14), [ResearchCatalog](ResearchCatalog.md) (13), [Fitout](Fitout.md) (13), [PopulationManager](PopulationManager.md) (11), [Founding](Founding.md) (8), [EquipmentFit](EquipmentFit.md) (7), [StackCrew](StackCrew.md) (6), [Money](Money.md) (5), [CityNeeds](CityNeeds.md) (5), [EducationType](EducationType.md) (5), [Recipes](Recipes.md) (4), [EconomyManager](EconomyManager.md) (4), [BuildingType](BuildingType.md) (4), [Recipe](Recipe.md) (4)... and 26 more

## Sections

| line | section |
|---:|---|
| 108 | · the actual state a new building runs |
| 245 | · 1 |
| 287 | · 2 |
| 347 | · 3 |
| 737 | · 4 |
| 763 | · 5 |
| 1159 | · 6 |
| 1294 | · 7 and 8 |
| 1493 | · 9 |
| 1548 | · 13 |
| 1796 | · 10 |
| 1850 | · 11 |
| 2067 | · 12 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 90 | `NewUnitCheck.out` | `System.out` |  |
| 92 | `NewUnitCheck.ROBOT` | `"welding-robot"` |  |
| 225 | `NewUnitCheck.NO` | `JobType.NO_DIPLOMA.ordinal()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 88 | `static int fails, checks` |  |
| 89 | `static boolean quietRun` |  |
| 112 | `final int[] jobs` |  |
| 113 | `int total, electricity` |  |
| 114 | `double gen, production1, estimate, running` |  |
| 181 | `Game game` |  |
| 182 | `BuildingsTemplate works` |  |
| 183 | `BuildingsStacks stack` |  |
| 184 | `Ran actual` |  |
| 185 | `double baseCash` |  |
| 186 | `double rejectedAt` |  |
| 228 | `static boolean toolkitTried` | Whether the toolkit has been tried, and why it is down (null: up); it starts once in a JVM, so sections 7 and 12 share it. |
| 229 | `static String toolkitDown` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 87 | 2300 | **type** `public final class NewUnitCheck` | A new building is read as it would run, not as the fleet standing runs: NewUnit beside the template, read by every future-building figure. |
| 94 | 6 | `static void check(String label, boolean ok, String detail)` |  |
| 101 | 1 | `static void section(String title)` |  |
| 103 | 1 | `static boolean near(double a, double b)` |  |
| 106 | 1 | `static boolean apart(double a, double b)` | Whether two readings differ by more than rounding: the premise that a reader of the fleet would be told apart. |

### the actual state a new building runs (lines 108-244)

| line | len | member | says |
|---:|---:|---|---|
| 111 | 10 | **type** `static final class Ran` | The live figures of a template, and the investors' numbers, read in one state. |
| 116 | 4 | `public String toString()` _(in NewUnitCheck.Ran)_ |  |
| 122 | 15 | `static Ran ranOf(Game g, BuildingsTemplate t, boolean priced)` |  |
| 139 | 3 | `static Set<String> rejected(Game g, BuildingsTemplate t)` | The pieces a new building of t would not get now. |
| 143 | 6 | `static Set<String> rejected(Game g, BuildingsTemplate t, long count)` |  |
| 154 | 13 | `static<T> T whereItRuns(Game g, BuildingsTemplate t, Supplier<T> read)` | Reads where a new building of t actually runs: the standing fleet's stack set without every piece a new one would not get, the recipes applied, `read` run there, then the fitting put back and applied again. |
| 168 | 10 | `static boolean sameFigures(Game game, NewUnit u, BuildingsTemplate t)` |  |
| 180 | 8 | **type** `static final class Cars` | A 1900 city with one fitted Vehicle Works and every discovery known at the robot's date. |
| 189 | 10 | `static Cars robotTown(String label) throws Exception` |  |
| 201 | 9 | `static boolean priceOff(Game g, BuildingsTemplate t, String...pieces)` | Changes the attached parts' native invoice while leaving current goods prices and the fleet's wages alone. |
| 211 | 6 | `static boolean rejectRobot(Cars c)` |  |
| 219 | 5 | `private static double attachedInvoice(Game g, BuildingsTemplate t, String piece)` | The same frozen lot with and without one attached piece, quoted by the native construction door. |
| 232 | 7 | `static String toolkit()` | The JavaFX toolkit, started at the first ask (KeptCheck.startJavaFx()): null when it is up, else why not. |
| 241 | 3 | `static double fleetQuote(Game g, BuildingsTemplate t, Sector owner)` | The fitted fleet's quote: what the sector says of the fleet's figures, as a reader of the template would have quoted. |

### 1 (lines 245-286)

| line | len | member | says |
|---:|---:|---|---|
| 247 | 39 | `static Game standingEverywhere() throws Exception` |  |

### 2 (lines 287-346)

| line | len | member | says |
|---:|---:|---|---|
| 289 | 57 | `static void rejectedRobot(Cars c) throws Exception` |  |

### 3 (lines 347-736)

| line | len | member | says |
|---:|---:|---|---|
| 349 | 58 | `static void staffingBoundary(Cars c) throws Exception` |  |
| 409 | 3 | `private static long[] vehicleOpening(Cars c, long count)` | Reads actual hiring with the resolved units standing beside the fitted plant, then restores the fixture. |
| 413 | 17 | `private static long[] hiringWhenAdded(Game g, BuildingsStacks stack, long count)` |  |
| 431 | 156 | `static void furnaceOrder(Game g) throws Exception` |  |
| 588 | 7 | `private static double payrollForOtherBands(BuildingsStacks stack, double[] wages, double[] fill)` |  |
| 597 | 47 | `private static void furnaceCard(Game g, BuildingsTemplate furnace, long[] pair, long[] first) throws Exception` | The same card gives the per-order crew in its short line and in its open details. |
| 646 | 90 | `private static void furnacePressure(Game g, BuildingsTemplate furnace, Sector owner, BuildingsStacks stack)` | Measure the whole crews before pricing what a hold can bid for its diploma posts. |

### 4 (lines 737-762)

| line | len | member | says |
|---:|---:|---|---|
| 739 | 23 | `static void pulpChoice() throws Exception` |  |

### 5 (lines 763-1158)

| line | len | member | says |
|---:|---:|---|---|
| 765 | 121 | `static void bankClerks() throws Exception` |  |
| 888 | 99 | `private static void signedBankCard(Game g, BuildingsTemplate branch, BuildingsStacks stack) throws Exception` | Open the rendered orders' lots and measure the payroll actually debited by the bank at full staffing. |
| 988 | 10 | `private static double bankCashWages(Game g, long[] posts, double[] wages)` |  |
| 1000 | 50 | `private static void bankCollegeDemand(Game g, BuildingsTemplate branch, BuildingsStacks stack)` | Native college places before and after a site with two saved fittings, compared with each field hired. |
| 1051 | 5 | `private static double payroll(long[] crew, double[] wages)` |  |
| 1057 | 24 | `static void plannerMargins(Cars c) throws Exception` |  |
| 1083 | 75 | `private static void plannerMargin(Game g, BuildingsTemplate t, boolean queued)` | The actual crews on both sides of the new opening, then the planner with those first units standing or on site. |

### 6 (lines 1159-1293)

| line | len | member | says |
|---:|---:|---|---|
| 1161 | 19 | `static void matching(Cars c) throws Exception` |  |
| 1182 | 5 | `static long[] investmentQuote(Cars c)` | The investment desk's cost (Fitout.of()) and profit (NewUnit.of()), in their raw bits. |
| 1188 | 79 | `static void heldForInvestment(Cars c, Game other) throws Exception` |  |
| 1269 | 24 | `static void investmentPass(Cars c) throws Exception` | The month's real decision readers receive the same fitted unit more than once in a decision. |

### 7 and 8 (lines 1294-1492)

| line | len | member | says |
|---:|---:|---|---|
| 1297 | 15 | `static List<Object> siteSnapshot(Game g, BuildingsTemplate w)` | An order on site as the Build card's reads must leave it: the stack, its sites and their contracts. |
| 1313 | 149 | `static void identitiesAndSite() throws Exception` |  |
| 1464 | 1 | `static String unskilled(long posts)` | The order bar's words for this many unskilled posts (BuildScreen.refreshOrderBar(), jobPlural()). |
| 1471 | 6 | `static double latentWith(Game g, double coming)` | The landlords' head shortage with `coming` posts on site, from its parts (RealEstate.latentHeadShortfall()'s arithmetic, no home on site): every post standing, the builders' laid-off crews included, and the coming one... |
| 1479 | 13 | `static double[] loadsAhead(Game g, BuildingsTemplate t, StringBuilder said, int[] done)` | The power ahead of a queue on a stack: the readings at half the first completion, just before it, at it and past the last. |

### 9 (lines 1493-1547)

| line | len | member | says |
|---:|---:|---|---|
| 1495 | 52 | `static Queued changedDraw() throws Exception` |  |

### 13 (lines 1548-1795)

| line | len | member | says |
|---:|---:|---|---|
| 1551 | 1 | **type** `record Queued(Game g, BuildingsTemplate kiln)` | Section 9's city after it: two Cement Plants queued on the plant's own stack, their new units' draw not the fleet's. |
| 1554 | 5 | `static boolean sameBits(double[] a, double[] b)` | Every reading equal to the other to the bit (Double.doubleToLongBits). |
| 1560 | 1 | `static boolean sameBits(double a, double b)` |  |
| 1563 | 5 | `static double[] loads(Game g, double[] horizons)` | The power ahead at each horizon, read as the caller's scope (or none) has it. |
| 1570 | 9 | `static double[] horizons(Game g, BuildingsTemplate kiln, int steps)` | Horizons from now to a month past the last unit on the kilns' site, by its own quotes: every completion inside them. |
| 1580 | 215 | `static void heldForAPass(Queued q) throws Exception` |  |

### 10 (lines 1796-1849)

| line | len | member | says |
|---:|---:|---|---|
| 1798 | 44 | `static void crewDemand() throws Exception` |  |
| 1844 | 5 | `static double college(Ran r)` | A building's posts in the college band (COLLEGE_HEALTH, _BUSINESS, _ENGINEERING), the band a college teaches. |

### 11 (lines 1850-2066)

| line | len | member | says |
|---:|---:|---|---|
| 1852 | 88 | `static void powerAhead() throws Exception` |  |
| 1941 | 116 | `static void demolitionPayroll(Game g, BuildingsTemplate coal, BuildingsStacks stack) throws ReflectiveOperationException` |  |
| 2059 | 7 | `static double electricityPayroll(Game g, double[] wages, double[] fill)` | The utilities' actual wage bill, holding the labour market fixed across the removal. |

### 12 (lines 2067-2386)

| line | len | member | says |
|---:|---:|---|---|
| 2069 | 110 | `static void cardGoods() throws Exception` |  |
| 2180 | 84 | `static void staffingSizes() throws Exception` |  |
| 2265 | 43 | `private static void forecourtStaffingBound()` |  |
| 2309 | 15 | `private static Game earlyShops(String label, int count, int months) throws Exception` |  |
| 2325 | 17 | `private static void shopWorkers(Game game, BuildingsStacks stack)` |  |
| 2343 | 8 | `private static boolean exhaustiveStaffing(Sector sector, BuildingsTemplate template, int most)` |  |
| 2352 | 34 | `public static void main(String[] args) throws Exception` |  |

