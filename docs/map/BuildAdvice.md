# BuildAdvice.java - 3,764 lines · 221 methods · 17 constants · model

`ham/citybuildersim/BuildAdvice.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> What the city should build next, and why: the Build tab's categories and
> the measures its five city categories open on, each measure's figure
> before and after an order by the model's own arithmetic, and the rule
> behind the overview's WHAT WOULD HELP MOST (0.7.24).
> 
> WHY. Jerus, starting the interface over one screen at a time with Build:
> "when you start the game you start in residential so the player without
> reading thinks he needs to building houses". Build opens on an overview
> now - the city's job, what would help most, and what the market builds by
> itself - and its first two rows are this class. It is ADVICE, NOT A MODEL
> CHANGE: it reads the city, quotes through Game.quoteBuild() (the quote the
> Build button charges) and places nothing; an order is placed only when the
> player clicks, through the Build button's own path. Pure, so the harness
> (BuildAdviceCheck) can hold it without the toolkit.
> 
> THE RULE (0.7.51; the brief's section 4 at 0.7.24), in one paragraph:
> take the automatic remit in its order (AutoBuilder.remit()) - a school above
> the ladder listed only for the students the city would both get and hire
> (CityNeeds.wanted(), listsSchool()) - and keep those a city-built building
> answers and what is on site does not already keep ahead; for each, of the
> buildings that serve its measure (for the roads, any road or line, and
> the city's gravel roads paved beside them), the plan with the lowest
> whole-life net cost (HW1, WorksValue: order, replacement land and running
> for BUILD_BOND_YEARS, less physical output loss prevented and payroll
> taxes returned). A plan that closes the need ranks before one that cannot.
> Reserve headroom sizes the plan but cannot claim prevented output loss;
> the same physical valuation appears on the Build card. The
> count that keeps the need ahead at the demand it opens to, projected
> the way the businesses project theirs (above the ladder, the students it
> would get and hire by then, its feeder's graduates counted) and the player's reserve
> past it - off NEEDS YOU's list there, and a served gauge at 100% of it -
> after what is on site at its staffed capacity; on credit when its quote
> is more than the cash the ones before leave, never cut to the cash; at
> most three, one per need. Every judgement in it is named where it is made
> below, and in the project's design notes for 0.7.24 and 0.7.51. A first
> building where none stands is suggested however far past the need one
> goes (Jerus's school at 0% that one would take to 20,000%): the overshoot
> enters the plan's cost, it never stops one (0.7.101, HW1).

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (260), [Game](Game.md) (166), [CityNeeds](CityNeeds.md) (75), [BuildingType](BuildingType.md) (44), [NewUnit](NewUnit.md) (43), [WorksValue](WorksValue.md) (42), [CareType](CareType.md) (33), [PowerDispatch](PowerDispatch.md) (26), [Landmasses](Landmasses.md) (24), [Ports](Ports.md) (20), [JobType](JobType.md) (17), [InfrastructureManager](InfrastructureManager.md) (17), [ConstructionControl](ConstructionControl.md) (14), [EducationType](EducationType.md) (11), [BusinessInvestment](BusinessInvestment.md) (10), [Substations](Substations.md) (9), [UtilitiesHandler](UtilitiesHandler.md) (9), [AutoBuilder](AutoBuilder.md) (8), [StackCrew](StackCrew.md) (7), [Healthcare](Healthcare.md) (7), [BuildingManager](BuildingManager.md) (6), [SafetyType](SafetyType.md) (6), [Crime](Crime.md) (6), [Traffic](Traffic.md) (6), [BuildingsStacks](BuildingsStacks.md) (5), [LicenceFees](LicenceFees.md) (5), [CityCalendar](CityCalendar.md) (4), [LandManager](LandManager.md) (4), [LandParcel](LandParcel.md) (4), [Sectors](Sectors.md) (4)... and 17 more

**Used by (106):** [AdviceValueOracle](AdviceValueOracle.md), [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [BankScreen](BankScreen.md), [BorrowCheck](BorrowCheck.md), [BottomConsole](BottomConsole.md), [BridgeCheck](BridgeCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildCatalogue](BuildCatalogue.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [BuildTiles](BuildTiles.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingLook](BuildingLook.md), [ChainView](ChainView.md), [ChainViewCheck](ChainViewCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityNeeds](CityNeeds.md), [ConsoleBench](ConsoleBench.md), [ER1Check](ER1Check.md), [EdgeBench](EdgeBench.md), [EquipmentCheck](EquipmentCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [FB13Check](FB13Check.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FirstHour](FirstHour.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [FundingBench](FundingBench.md), [Game](Game.md), [GroundSkipCheck](GroundSkipCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HomePowerCheck](HomePowerCheck.md), [HydroCheck](HydroCheck.md), [Inbox](Inbox.md), [InfrastructureScreen](InfrastructureScreen.md), [InvestCheck](InvestCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [KeptTimingCheck](KeptTimingCheck.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [LandmassCheck](LandmassCheck.md), [LandmassView](LandmassView.md), [LicenceFees](LicenceFees.md), [LongPlaytest](LongPlaytest.md), [MapBench](MapBench.md), [MapBuildings](MapBuildings.md), [MapCards](MapCards.md), [MapHooksCheck](MapHooksCheck.md), [MapView](MapView.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NeedsBar](NeedsBar.md), [NeedsBarCheck](NeedsBarCheck.md), [NeedsBench](NeedsBench.md), [NewUnitCheck](NewUnitCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyScreen](PolicyScreen.md), [PortCheck](PortCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerViewCheck](PowerViewCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [ReadPathCheck](ReadPathCheck.md), [RecipeChanges](RecipeChanges.md), [ResearchCheck](ResearchCheck.md), [ResearchScreen](ResearchScreen.md), [RoadCheck](RoadCheck.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorScreen](SectorScreen.md), [SectorsView](SectorsView.md), [ServicesScreen](ServicesScreen.md), [SingleEdgesBench](SingleEdgesBench.md), [StepsCheck](StepsCheck.md), [SubstationCheck](SubstationCheck.md), [SummaryScreen](SummaryScreen.md), [TownGridCheck](TownGridCheck.md), [UserInterface](UserInterface.md), [UtilitiesHandler](UtilitiesHandler.md), [Village1900Check](Village1900Check.md), [WaterCheck](WaterCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterSettled](WaterSettled.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md)

## Sections

| line | section |
|---:|---|
| 53 | THE CATEGORIES (0.7.24) |
| 190 | THE MEASURES |
| 381 | STAFFED CAPACITY |
| 559 | THE FIGURE, BEFORE AND AFTER |
| 744 | · THE FIRM SUPPLY (PW3, 2026-11-23; spec-electricity 2.8) |
| 1272 | THE SCARCE STAFF, AND WHAT AN ORDER NEEDS |
| 1339 | THE SUGGESTIONS |
| 1509 | · warranted() read once in one search (AP7, 2026-11-26) |
| 2018 | THE POWER PLANNER (PW3, 2026-11-23; spec-electricity 2.8) |
| 2498 | THE SIZE THAT FITS THE NEED (0.7.71) |
| 2521 | A ROAD OVER ITS LIFE (0.7.70) |
| 2925 | A BUILDING OVER ITS LIFE, FOR WHAT IT WILL SERVE (0.7.101, batch P2) |
| 3117 | AN IRON FIELD THAT WILL NOT PAY BACK (0.7.101, batch P2) |
| 3301 | A BERTH THAT PAYS BACK (FR3, 2026-10-19; docs/queue/FR3.md 5, the |
| 3398 | · A BERTH'S PAYBACK, FOR ITS CARD (FR4, 2026-10-20) |
| 3474 | THE ISLAND LINK (AL1, 2026-11-09) |
| 3688 | THE ISLAND LINK, AS THE SCREENS SAY IT (FB13, AL1-W) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 229 | `BuildAdvice.Kind.POWER` |  |
| 229 | `BuildAdvice.Kind.WATER` |  |
| 229 | `BuildAdvice.Kind.ROADS` |  |
| 229 | `BuildAdvice.Kind.TRANSIT` |  |
| 229 | `BuildAdvice.Kind.CARE` |  |
| 229 | `BuildAdvice.Kind.DEATH` |  |
| 229 | `BuildAdvice.Kind.PLOTS` |  |
| 229 | `BuildAdvice.Kind.SCHOOL` |  |
| 229 | `BuildAdvice.Kind.POLICE` |  |
| 229 | `BuildAdvice.Kind.CELLS` |  |
| 229 | `BuildAdvice.Kind.HIGHWAYS` |  |
| 229 | `BuildAdvice.Kind.PORT` |  |
| 229 | `BuildAdvice.Kind.GRID` |  |
| 1648 | `BuildAdvice.Lost.DEARER` |  |
| 1648 | `BuildAdvice.Lost.CANNOT_CLOSE` |  |
| 1648 | `BuildAdvice.Lost.NO_ROOM` |  |
| 3410 | `BuildAdvice.BerthState.PAYS` |  |
| 3410 | `BuildAdvice.BerthState.SHORT` |  |
| 3410 | `BuildAdvice.BerthState.COVERED` |  |
| 3410 | `BuildAdvice.BerthState.NO_DUES` |  |
| 3410 | `BuildAdvice.BerthState.UPKEEP` |  |
| 3410 | `BuildAdvice.BerthState.NO_CARGO` |  |
| 3500 | `BuildAdvice.LinkKind.BRIDGE` |  |
| 3500 | `BuildAdvice.LinkKind.PORT` |  |
| 3500 | `BuildAdvice.LinkKind.NONE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 88 | `BuildAdvice.OVERVIEW` | `"Overview"` | The page Build opens on: the city's job, what would help most, and what the market builds. |
| 116 | `BuildAdvice.UTILITIES` | `"Utilities", ROADS = "Infrastructure", HEALTHCARE = "Healthcare", EDUCATION =...` | The fourteen categories' names, as the strip, the Overview and NEEDS YOU's doors say them. |
| 1368 | `BuildAdvice.MAX_SUGGESTIONS` | `3` | At most this many suggestions, one per need. |
| 1371 | `BuildAdvice.MOST` | `1<<22` | The most of one building a search will count to. |
| 1374 | `BuildAdvice.SLACK` | `BusinessInvestment.TARGET_HEADROOM` | The businesses' headroom, retained for explicit callers. |
| 1377 | `BuildAdvice.HORIZON` | `BusinessInvestment.PLANNING_HORIZON` | The least months past an order's opening it is sized for: the businesses' (BusinessInvestment.PLANNING_HORIZON); an order that opens later than that is sized further past it, as the businesses size theirs (BusinessInv... |
| 1393 | `BuildAdvice.NOW` | `new Ahead(0, 1, 0)` | Today's demand, no slack: what NEEDS YOU reads. |
| 1464 | `BuildAdvice.FIRST_WORK_SHARE` | `.30` | Jerus's HW1 first-work threshold: 150 students for a 500-seat college, and the same share for other oversized works. |
| 1597 | `BuildAdvice.PROBES` | `new ThreadLocal<>()` | Each thread's open probe, if a harness opened one on it. |
| 2087 | `BuildAdvice.RESERVE_ORDERS` | `new java.util.concurrent.atomic.AtomicLong()` | Power's reserve orders suggested (the reserve test fired): PowerPlanCheck's count, never a decision. |
| 2090 | `BuildAdvice.SPREAD_ORDERS` | `new java.util.concurrent.atomic.AtomicLong()` | Power's spread orders suggested (the spread fired): PowerPlanCheck's count, never a decision. |
| 2093 | `BuildAdvice.YEAR_HOURS` | `12 * PowerDispatch.MONTH_HOURS` | The game's hours a year: twelve months of PowerDispatch.MONTH_HOURS. |
| 2579 | `BuildAdvice.LIFE_MONTHS` | `Game.BUILD_BOND_YEARS * 12` | Months a road is weighed over (0.7.70): the funding page's bond term, Game.BUILD_BOND_YEARS - a long-lived asset "paid for over the years the city uses it". |
| 2969 | `BuildAdvice.LIFE_YEARS` | `LIFE_MONTHS / 12` | The years of a building's life the served figure reads: LIFE_MONTHS in whole years. |
| 3527 | `BuildAdvice.NO_CROSSING_MONTHS` | `12` | The months a survey that found no crossing to an island stands before the rule surveys it again: such a survey searches out to 45 km, up to 1.7 s (ET6), and an island held for money or with no link at all is asked eve... |
| 3533 | `BuildAdvice.NO_CROSSING` | `new java.util.WeakHashMap<>()` | The surveys that found no crossing, by island, kept for each city's landmasses (a loaded or new city has its own; never saved, so a loaded city surveys once). |
| 3704 | `BuildAdvice.SCREEN_NO_CROSSING` | `new java.util.WeakHashMap<>()` | The surveys that found no crossing as the screens remember them, apart from NO_CROSSING: what a screen has read never moves the rule's own memory, and the rule's own fresh memory is read before it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 1520 | `private final Game game` |  |
| 1521 | `private final Measure m` |  |
| 1523 | `private final WarrantProbe probe` | The probe a harness had open on this city and thread when this was made (WarrantProbe); in play, always none. |
| 1524 | `private byte answer` | -1 unread, 0 not warranted, 1 warranted |
| 1555 | `final Game game` |  |
| 1557 | `boolean bare` | Every ask read afresh, nothing held (the original behaviour). |
| 1559 | `boolean checked` | Every held answer also read afresh and compared. |
| 1561 | `long asked, read, compared, differed` | Asks answered from a held reading, the readings made, the held answers read afresh and compared, and those that differed. |
| 1599 | `private static boolean probed` | Whether a harness has opened a probe in this JVM; play never does, so a Warrant made in play reads only this plain field. |
| 3536 | `static int linkSurveys` | How many crossings the rule has asked the game to survey in this run (AL1): a harness reads that an island with none is not asked every month. |
| 3707 | `static int screenSurveys` | How many crossings the screens have asked the game to survey in this run (FB13): a harness reads that a no-crossing island is asked once for a ground, not each month. |
| 3713 | `private static volatile Shown shownKept` |  |
| 3716 | `static int shownReads` | How many times the screens' reading was made afresh in this run (FB13): a harness reads that a redraw with nothing new reads nothing. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 49 | 3716 | **type** `public final class BuildAdvice` | What the city should build next, and why: the Build tab's categories and the measures its five city categories open on, each measure's figure before and after an order by the model's own arithmetic, and the rule behin... |
| 51 | 1 | `private BuildAdvice()` |  |

### THE CATEGORIES (0.7.24) (lines 53-189)

| line | len | member | says |
|---:|---:|---|---|
| 99 | 15 | **type** `public record Category(String name, String was, EnumSet<BuildingType> types, boolean cityBuilds)` | One category of the strip. |
| 101 | 1 | `public EnumSet<BuildingType> types()` _(in BuildAdvice.Category)_ | A fresh set every call: EnumSet is mutable, and screens should not share one. |
| 108 | 5 | `public boolean holds(BuildingsTemplate t)` _(in BuildAdvice.Category)_ | Whether this building is on the category's page: its type is among the category's - but for the Strategic Reserve, a HEAVY_INDUSTRY building the city alone builds, which is Infrastructure's and not Industry's (FR4). |
| 125 | 22 | `public static List<Category> categories()` | The strip, in its order: the city's five, then the market's nine. |
| 149 | 7 | `public static Category category(String name)` | A category by its name - or by its label before 0.7.24. |
| 158 | 4 | `public static Category categoryOf(BuildingType type)` | The category a kind of building is in, by its type: the Strategic Reserve's is Industry's, whose it is not (categoryOf(BuildingsTemplate) knows). |
| 164 | 5 | `public static Category categoryOf(BuildingsTemplate t)` | The category a building is on the page of (FR4): its type's, but for the Strategic Reserve, which is Infrastructure's (Category.holds()). |
| 171 | 5 | `public static List<BuildingsTemplate> templatesOf(Category c, BuildingManager buildings)` | A category's buildings in catalogue order: those of its types it holds, and the reserve in Infrastructure's. |
| 178 | 11 | `public static Category categoryOf(CityNeeds.Go go)` | The category a NEEDS YOU row's fix is in, for the five the city builds and Homes; null for the rest. |

### THE MEASURES (lines 190-380)

| line | len | member | says |
|---:|---:|---|---|
| 229 | 1 | **type** `public enum Kind` | The measures. |
| 232 | 65 | **type** `public record Measure(Kind kind, CareType care, EducationType school, Ports.Cargo cargo)` | One measure: a kind, and the care type or the school it is about - or, for PORT, the cargo (null for every other kind). |
| 234 | 1 | `public static Measure of(Kind kind)` _(in BuildAdvice.Measure)_ |  |
| 235 | 1 | `public static Measure care(CareType care)` _(in BuildAdvice.Measure)_ |  |
| 236 | 1 | `public static Measure school(EducationType school)` _(in BuildAdvice.Measure)_ |  |
| 238 | 1 | `public static Measure port(Ports.Cargo cargo)` _(in BuildAdvice.Measure)_ | The berths of a kind of cargo (FR3): the sea terminals that handle it. |
| 241 | 20 | `public boolean serves(BuildingsTemplate t)` _(in BuildAdvice.Measure)_ | Whether this building serves the measure - the buildings its ring shows. |
| 263 | 10 | `public String category()` _(in BuildAdvice.Measure)_ | The category its buildings are in. |
| 275 | 18 | `public String label()` _(in BuildAdvice.Measure)_ | Its name, as a ring and a heading say it. |
| 295 | 1 | `public boolean isLoad()` _(in BuildAdvice.Measure)_ | True for a figure that is a load - the share of a network's capacity in use. |
| 299 | 30 | `public static List<Measure> measuresOf(String category)` | The measures a city category's page opens on, in its ring order; empty for a market category. |
| 331 | 17 | `public static Measure measureOf(CityNeeds.Need need)` | The measure a NEEDS YOU row is about, for the rows a city-built building answers (a POWER row the wires bind: the grid's); null for the rest. |
| 356 | 10 | `public static CityNeeds.Need needFor(List<CityNeeds.Need> all, Measure m)` | The NEEDS YOU row that judges a measure - the worst of them, as the panel would list them first, for death care whose two rows are the dead and the plots - or null for a measure no row watches (transit, a basic stage ... |
| 374 | 6 | `public static CityNeeds.Need rowOf(List<CityNeeds.Need> all, Measure m)` | The row a measure's ring shows (UX4): of those that judge it the one that speaks for them, as the sidebar's circle, the tile and the Services system read theirs (CityNeeds.least()) - for death care the plots' once a f... |

### STAFFED CAPACITY (lines 381-558)

| line | len | member | says |
|---:|---:|---|---|
| 393 | 3 | `public static double staffing(BuildingsTemplate t, double[] fill)` | Σ posts x fill / Σ posts over a building's own posts; 1 with none - BuildingManager's per-building weighting. |
| 398 | 3 | `public static double staffing(Game game, NewUnit u, long count, double[] fill)` | The staffing of the crew a fresh order adds. |
| 402 | 3 | `static double staffing(long[] crew, double[] fill)` |  |
| 406 | 10 | `private static double staffing(java.util.function.ToDoubleFunction<JobType> crew, double[] fill)` |  |
| 418 | 3 | `private static double staffedChange(Game game, BuildingsTemplate t, long count, double[] fill)` | The staffing of the net service crew when projected units open or close. |
| 430 | 3 | `public static double unfilledPosts(BuildingsTemplate t, double[] fill)` | The posts of a building the city likely cannot fill: Σ posts x (1 - the city's fill rate for that job) over its own posts, 0 with none. |
| 434 | 3 | `static double unfilledPosts(long[] crew, double[] fill)` |  |
| 438 | 10 | `private static double unfilledPosts(java.util.function.ToDoubleFunction<JobType> crew, double[] fill)` |  |
| 450 | 4 | `public static boolean hasPosts(BuildingsTemplate t)` | Whether a building has any posts at all - a road has none, and its card says so instead of drawing a staff bar. |
| 455 | 4 | `static boolean hasPosts(long[] crew)` |  |
| 469 | 3 | `public static double unit(Game game, Measure m, BuildingsTemplate t)` | What one building of this kind adds to a measure, in the measure's own unit, at today's staffing: generation or treatment a month, people cared for, places, officers, cells; for road capacity the trips it takes off wh... |
| 474 | 3 | `public static double unit(Game game, Measure m, NewUnit u)` | ...of one new building already resolved (QN1): its own output and posts; the template it is of is what the measure serves. |
| 478 | 47 | `static double unit(Game game, Measure m, NewUnit u, boolean standing)` |  |
| 527 | 3 | `static double treats(Game game, NewUnit u)` | What one new water works treats at today's staffing before the fresh water's limit: nothing for a desalination plant where the city owns no coast. |
| 531 | 4 | `private static double treats(Game game, NewUnit u, boolean standing)` |  |
| 536 | 3 | `private static double serviceStaffing(Game game, NewUnit u, double[] fill, boolean standing)` |  |
| 541 | 3 | `public static double built(Game game, Measure m, BuildingsTemplate t)` | The same, fully staffed: what the building is built for. |
| 546 | 12 | `public static double built(Game game, Measure m, NewUnit u)` | ...of one new building already resolved (QN1): its own output. |

### THE FIGURE, BEFORE AND AFTER (lines 559-743)

| line | len | member | says |
|---:|---:|---|---|
| 577 | 1 | `public static boolean roadKind(Measure m)` | Whether a measure is one of the two road needs (FR7): the streets or the highways, which read the same network, so each counts every road on site. |
| 580 | 17 | `public static Map<BuildingsTemplate, Long> onSite(Game game, Measure m)` | Every unit on site of the buildings that serve a measure, for anybody's order. |
| 599 | 1 | `static boolean waitsFor(Measure m, BuildingsTemplate t)` | Whether a works on site is one whose opening a measure waits for: the highways share the streets' map (onSite()) and wait for a highway alone (HW1, SW1). |
| 602 | 12 | `public static double firstCompletion(Game game, Measure m, Map<BuildingsTemplate, Long> site)` | First pending unit's quoted opening at the current shares, including preparation owed before it (HW1). |
| 616 | 5 | `public static long units(Map<BuildingsTemplate, Long> added)` | Units on site, all told: the buildings going up (a gravel road a paving takes away is not one). |
| 623 | 5 | `public static Map<BuildingsTemplate, Long> plus(Map<BuildingsTemplate, Long> base, BuildingsTemplate t, long n)` | A copy with n more of t. |
| 630 | 5 | `public static Map<BuildingsTemplate, Long> plus(Map<BuildingsTemplate, Long> base, Map<BuildingsTemplate, Long> more)` | ...and with every quantity of another added. |
| 640 | 3 | `private static NewUnit adding(Game game, BuildingsTemplate t, long n)` | One entry of an `added` map as the figures below read it (QN1): a building to add (n > 0) as one new building of its template would open now, a removal (n <= 0: the paving's gravel) as the template stands. |
| 645 | 3 | `public static double figure(Game game, Measure m, Map<BuildingsTemplate, Long> added)` | The measure's figure with these buildings standing as well. |
| 650 | 93 | `public static double figure(Game game, Measure m, Map<BuildingsTemplate, Long> added, Ahead p)` | ...against the demand `p` says (0.7.51): today's times p.scale() - projected and padded - on the demand side only. |

### THE FIRM SUPPLY (PW3, 2026-11-23; spec-electricity 2.8) (lines 744-1271)

| line | len | member | says |
|---:|---:|---|---|
| 755 | 15 | `public static double variableShare(Game game, Map<BuildingsTemplate, Long> added)` | The variable rows' share of the city's energy with these added: the wind and solar farms' average kW (the sun's at the city's place) over the city's draw; 0 drawing nothing. |
| 772 | 8 | `private static double standingVariableKw(Game game, double sun)` | The variable supply that stands, an hour's kW (the sun's by its year): the standing stacks, not the catalogue, since a plant off the menu still stands and still generates. |
| 782 | 8 | `public static double credit(Game game, BuildingsTemplate t, double share)` | A plant's firm kW over its production1 at this share of the city's energy from the variable rows: a wind farm's and a solar farm's credit at the city's place and rack (PowerDispatch), every other row's 1. |
| 792 | 3 | `static double firmFill(BuildingsTemplate t, double staffed)` | The share of a plant's production1 its staffing gives: its posts' fill, a hydro station's all of it with anybody on shift (its water, as UtilitiesHandler counts a station's month). |
| 797 | 1 | **type** `private record Plant(BuildingsTemplate template, double kw, double staffed)` | A standing stack of plants: what they generate at their whole output, kW, and the share of it their posts' fill gives (firmFill()). |
| 800 | 11 | `private static List<Plant> standingPlants(Game game)` | The plants that stand, in the stacks' order: each standing stack (not the catalogue's templates: a plant off the menu still stands), at its own posts' fill. |
| 816 | 5 | `private static double standingFirm(Game game, double share)` | The works' power and the standing plants', each at its credit at this share from the variable rows, kW: in a reading the plants are walked once and each share summed once (AP12, WorksValue's THE DEAREST READS). |
| 822 | 4 | `private static List<Plant> plants(Game game)` |  |
| 827 | 5 | `private static double firmOf(Game game, List<Plant> plants, double share)` |  |
| 834 | 17 | `private static double[] powerSupplyDemand(Game game, Map<BuildingsTemplate, Long> added, Ahead p)` | Power's {firm supply, the peak hour's draw}, kW, with these buildings standing as well, at `p`'s demand: THE FIRM SUPPLY above. |
| 864 | 3 | `public static double[] supplyDemand(Game game, Measure m, Map<BuildingsTemplate, Long> added)` | What the measure has against what it needs, with these buildings standing as well, in the measure's own unit: generation or treatment against the draw; the road's capacity against the trips on it, and the room on tran... |
| 877 | 10 | `static double gridSeason(Game game, Ahead p)` | The season the wires are planned against at `p` (PW9-G): the native dispatch's own (PowerDispatch.season() at the city's latitude), this month's at no lead, and for an order ahead the highest of it over the months the... |
| 889 | 13 | `private static double[] gridSupplyDemand(Game game, Map<BuildingsTemplate, Long> added, Ahead p, double season)` | The wires' carry and the peak they serve at p in a season: the grid's supplyDemand() at gridSeason(), and a single month's at its own (gridInMonth()). |
| 908 | 5 | `static double[] gridInMonth(Game game, Map<BuildingsTemplate, Long> added, Ahead p)` | The wires' carry and peak in the one month p's months fall in (PW9-G, REV-PW9-G 2): its season alone, as the dispatch serves that month, where supplyDemand() plans for the highest over the months an order serves (grid... |
| 915 | 69 | `public static double[] supplyDemand(Game game, Measure m, Map<BuildingsTemplate, Long> added, Ahead p)` | ...against the demand `p` says (0.7.51), as figure() reads it: the supply side unchanged. |
| 994 | 4 | `static double schoolNeed(Game game, EducationType type, Ahead p)` | The people a school serves at `p`'s demand (0.7.51): a basic stage's children or teens who would go this year (Education.basicNeed(): the age times the year's attendance in a 1900 city since EDU3, the whole age in eve... |
| 1008 | 7 | `static double carePlaces(Game game, CareType care, Map<BuildingsTemplate, Long> added, double[] fill)` | A kind of care's places with these buildings standing as well: the staffed beds and the order's at the fill, less the people the fee turned away last month (Healthcare.getPricedOut()) - the beds less the priced out, a... |
| 1017 | 5 | `public static double cover(Game game, Measure m, Map<BuildingsTemplate, Long> added)` | The figure as a share of what is needed, 0 to 1 - supply over demand, held to it - for a ring and the order bar's stacked bar. |
| 1033 | 6 | `public static boolean isServed(Measure m)` | Whether a measure's gauge reads as served (0.7.41): power, water, the road, transit, care and the schools. |
| 1041 | 7 | `public static double served(Game game, Measure m, Map<BuildingsTemplate, Long> added)` | What the measure serves with these buildings standing as well (0.7.41): supply over demand, unclamped; NaN for a measure that is not served (isServed()). |
| 1057 | 18 | `public static CityNeeds.Served verdict(Game game, Measure m, Map<BuildingsTemplate, Long> added)` | ...and CityNeeds' one verdict on it (0.7.41): the lines of the NEEDS YOU row that watches the measure. |
| 1085 | 9 | `public static CityNeeds.Served shown(Game game, Measure m, List<CityNeeds.Need> all)` | A measure's verdict as every ring shows it (UX4): the NEEDS YOU row's own (CityNeeds' Need.met()) where one watches the measure, so Build's ring, the Services ring and the sidebar's circle are one reading; else the li... |
| 1096 | 11 | `public static double[] servedLines(Measure m)` | A served measure's two lines in served terms (0.7.41), {off NEEDS YOU's list past this, red at or under this}; null for transit, for the highways (their verdict is the row's own level: CityNeeds.highwayVerdict()) and ... |
| 1109 | 3 | `public static CityNeeds.Served verdictAfter(Game game, Suggestion s)` | What a suggestion would leave its measure serving, and the verdict on it (0.7.41): what is on site and the order, standing - the served side of its after(); null for a measure not served. |
| 1114 | 4 | `public static Map<BuildingsTemplate, Long> added(Game game, Suggestion s)` | What a suggestion changes on the city: its count of its building - and for a paving (0.7.70), as many gravel roads gone. |
| 1120 | 3 | `static InfrastructureManager roads(Game game, Map<BuildingsTemplate, Long> added)` | The road network with these buildings standing: InfrastructureManager.with(), the model's own curve. |
| 1125 | 25 | `static InfrastructureManager roads(Game game, Map<BuildingsTemplate, Long> added, double k)` | ...with the city's own traffic times k (0.7.51): the load and every stream grown alike, then the buildings' own as before. |
| 1157 | 8 | `public static double highwayFlow(Game game)` | The trips a month one more highway carries at free flow (FR7): the Elevated Highway's capacity at FREE_FLOW - the unit the through need is read in, so a share of one is a share of a highway worth building. |
| 1167 | 4 | `static double highwayFill(Game game, InfrastructureManager r)` | The through need's figure (FR7): the through trips with no highway to take them, over what one more highway carries (CityNeeds.HIGHWAY_MIN_FILL of one bites); 0 with no highway to build. |
| 1180 | 5 | `static double roadsOver(Game game, Map<BuildingsTemplate, Long> added)` | Trips over the line: what the road carries past STRAINED of its capacity, the line NEEDS YOU lists the roads at. |
| 1187 | 3 | `static double unburiedNext(Game game, Map<BuildingsTemplate, Long> added)` | The dead next month at today's deaths: those waiting and those dying, less what the free plots and the ovens take (Healthcare.settleDeaths()'s arithmetic). |
| 1192 | 16 | `static double unburiedNext(Game game, Map<BuildingsTemplate, Long> added, double k)` | ...with k times today's deaths (0.7.51): the unburied are a stock, and stay as they are. |
| 1210 | 3 | `static double school(Game game, EducationType type, Map<BuildingsTemplate, Long> added)` | A school's figure: a basic stage's coverage (Education's own cover, places over the children it serves), or above the ladder who would come and be hired over the seats (0.7.51; who would come until then). |
| 1215 | 14 | `static double school(Game game, EducationType type, Map<BuildingsTemplate, Long> added, Ahead p)` | ...against the people `p` says it serves (schoolNeed()). |
| 1230 | 8 | `static double officers(Game game, Map<BuildingsTemplate, Long> added)` |  |
| 1239 | 8 | `static double cells(Game game, Map<BuildingsTemplate, Long> added)` |  |
| 1254 | 17 | `public static boolean clear(Measure m, double figure)` | Whether a figure is off NEEDS YOU's list: past the line it is listed at (the yellow line, strictly), which way past depending on the row. |

### THE SCARCE STAFF, AND WHAT AN ORDER NEEDS (lines 1272-1338)

| line | len | member | says |
|---:|---:|---|---|
| 1277 | 10 | `public static JobType scarceJob(BuildingsTemplate t, double[] fill)` | The job type among a building's posts with the city's lowest fill rate, or null for a building with no posts. |
| 1289 | 10 | `public static double[] needs(Map<BuildingsTemplate, Long> order)` | Posts and land an order needs: posts by job type (index JobType.ordinal()), then the land in the last slot. |
| 1301 | 13 | `public static double[] needs(Game game, Map<BuildingsTemplate, Long> order)` | ...of an order when it joins the standing and already ordered buildings. |
| 1321 | 3 | `public static double quoteTotal(Game game, Map<BuildingsTemplate, Long> order)` | What an order of several buildings costs all in (0.7.34): each one's Game.quoteBuild() total, as its own card quotes it and its own Build charges it - the order bar's "$X all in" and its Build button's label, which th... |
| 1333 | 5 | `public static double quoteTotal(List<Suggestion> advice)` | ...and of the overview's suggestions (0.7.38): each one's own quote, its price(), which is Game.quoteBuild() as its card shows it and its Build charges it, added in their order. |

### THE SUGGESTIONS (lines 1339-1508)

| line | len | member | says |
|---:|---:|---|---|
| 1385 | 6 | **type** `public record Ahead(double months, double k, double slack, double powerFactor)` | The demand an order is sized against (0.7.51): today's, `months` ahead grown by k (BusinessInvestment.growthFactor()), and padded by `slack`. |
| 1387 | 1 | `public Ahead(double months, double k, double slack)` _(in BuildAdvice.Ahead)_ | Existing callers plan the annual peak hour; a physical dispatch month supplies its own seasonal peak factor. |
| 1389 | 1 | `public double scale()` _(in BuildAdvice.Ahead)_ | What today's demand is multiplied by. |
| 1403 | 3 | `public static Ahead opening(Game game, double lead)` | The demand an order that opens after `lead` months is sized to: the wait (a stalled one, NaN, counts as none), plus the businesses' horizon for a building that takes so long (BusinessInvestment.horizonFor(): HORIZON f... |
| 1408 | 5 | `public static Ahead opening(Game game, double lead, double slack)` | ...with another slack past it (0.7.73): automatic building's, the player's slider (AutoBuilder). |
| 1428 | 8 | `public static boolean ahead(Game game, Measure m, Map<BuildingsTemplate, Long> added, Ahead p)` | Whether these buildings keep the measure ahead at `p`'s demand: off NEEDS YOU's list there (clear()), and a served measure - not transit, which has no line - at 100% of it or more. |
| 1438 | 3 | `public static boolean maintained(Game game, Measure m, Map<BuildingsTemplate, Long> added, Ahead p)` | Automatic works (HW1): every essential service meets the whole demand, including highways, police and professional schools. |
| 1443 | 6 | `static boolean maintained(Game game, Measure m, Map<BuildingsTemplate, Long> added, Ahead p, Warrant warrant)` | ...with warranted() read through the search's or valuation's own Warrant (AP7): null reads it afresh, as above. |
| 1456 | 6 | `public static boolean lacksNow(Game game, Measure m)` | What the city lacks this month (PW3, 2026-11-24): every measure but power is lacking when it is not maintained now; power is short when the firm supply is below the draw of the peak block in the year's highest month (... |
| 1472 | 36 | `public static boolean warranted(Game game, Measure m)` | The smallest work's useful share is read at its quoted opening (HW1, SW3), without slack or the extra planning horizon. |

### warranted() read once in one search (AP7, 2026-11-26) (lines 1509-2017)

| line | len | member | says |
|---:|---:|---|---|
| 1519 | 27 | **type** `static final class Warrant` | warranted() for one city and measure, read at its first ask and held for one search or valuation: suggestionFor()'s reading, one count(), one power plan, one WorksValue relief. |
| 1526 | 5 | `Warrant(Game game, Measure m)` _(in BuildAdvice.Warrant)_ | -1 unread, 0 not warranted, 1 warranted |
| 1533 | 12 | `boolean of(Game g, Measure measure)` _(in BuildAdvice.Warrant)_ | The answer for this city and measure; another city or measure (never asked so) reads it afresh. |
| 1554 | 33 | **type** `static final class WarrantProbe implements AutoCloseable` | A harness's window on the Warrants made for one city on one thread (REV-AP7): opened by probe(), it counts their asks and readings, and can make them read every ask afresh (bare, the original behaviour) or read each h... |
| 1563 | 3 | `private WarrantProbe(Game game)` _(in BuildAdvice.WarrantProbe)_ |  |
| 1567 | 7 | `private void asked(boolean held, Warrant w)` _(in BuildAdvice.WarrantProbe)_ |  |
| 1576 | 4 | `private static WarrantProbe open(Game game)` _(in BuildAdvice.WarrantProbe)_ | The probe this thread has open on this city, or none. |
| 1583 | 3 | `public void close()` _(in BuildAdvice.WarrantProbe)_ | Closed, Warrants made after it on this thread take none; those made while it was open keep it. |
| 1589 | 6 | `static WarrantProbe probe(Game game)` | Opens a probe on this city for the calling thread, in place of any it had: only Warrants made for this city on this thread see it. |
| 1608 | 6 | `public static double landValue(Game game, double sqFt, double landLeft)` | What `sqFt` of ground is worth to the city with `landLeft` free: the free part at the cheaper of what a business pays the city for it and the land office's price, the rest at the land office's (LandManager.getOfficePr... |
| 1625 | 7 | `public static double landValue(Game game, BuildingsTemplate t, double sqFt, double landLeft)` | ...a template's ground (RG1), `landLeft` the ground it may take as availableGround() reads it: a Wind or Solar Farm in the farmland reserve while one stands - as much as the reserve holds at the reserve's price (LandM... |
| 1634 | 5 | `static double reserveHeldFor(Game game, BuildingsTemplate t)` | The farmland reserve's held ground a template may take besides the ground free for anyone (RG1): a Wind or Solar Farm's while a reserve stands, else none. |
| 1641 | 5 | `static double availableGround(Game game, BuildingsTemplate t, double buildingGroundLeft)` | Ground remaining for this order's actual land use after earlier cards' footprints - and for a Wind or Solar Farm the farmland reserve's held ground while one stands (RG1, reserveHeldFor()). |
| 1648 | 1 | **type** `public enum Lost` | Why the next plan lost: greater whole-life net cost, or it cannot close the need (HW1). |
| 1690 | 10 | **type** `public record Suggestion(CityNeeds.Need need, Measure measure, BuildingsTemplate template, long count, doub...` | One suggested order (0.7.51: one count, the one that keeps the need ahead - the cash no longer caps it). |
| 1698 | 1 | `public double planValue()` _(in BuildAdvice.Suggestion)_ | The complete plan's comparable net present value, separate from its informational unit cost. |
| 1702 | 3 | `public static List<Suggestion> suggest(Game game)` | The rule, on this city now. |
| 1711 | 16 | `public static List<Suggestion> suggest(Game game, List<CityNeeds.Need> all)` | The rule, on NEEDS YOU as already measured (the screen measures it once a redraw): each card on the cash and the ground the ones before it leave. |
| 1729 | 5 | `public static LinkedHashMap<BuildingsTemplate, Long> run(List<Suggestion> advice)` | The suggestions as one run, as "Build all three" places it: each card's building and count in their order, two of one building added together - and no paving (0.7.70), which is not a build order and has its card's own... |
| 1736 | 5 | `public static List<Suggestion> builds(List<Suggestion> advice)` | The suggestions "Build all three" places (0.7.70): every one but a paving. |
| 1743 | 3 | **type** `private record Weighed(BuildingsTemplate t, int tier, double per, double unit, long count, boolean closes, ...` | One building weighed for a need: its count at its projection, and where it ranks - or, paving, gravel roads paved (0.7.70). |
| 1748 | 3 | `static Suggestion suggestFor(Game game, CityNeeds.Need need, Measure m, double cashLeft, double landLeft)` | One need's suggestion, or null when what is on site already keeps it ahead or no building can help. |
| 1760 | 4 | `public static Suggestion suggestFor(Game game, CityNeeds.Need need, Measure m, double cashLeft, double landLeft, double slack)` | ...sized with `slack` past its projection in place of SLACK (0.7.73): automatic building's spare margin, the player's slider (AutoBuilder) - the same ranking, the same projection, the same count at another slack. |
| 1766 | 4 | `public static Suggestion suggestFor(Game game, CityNeeds.Need need, Measure m, double cashLeft, double landLeft, double slack, ...` | ...with the buildings in `skip` left out of the ranking (0.7.73): automatic building's, for one that would not pay back (since 0.7.104; one its budget could not run from 0.7.73), and since 0.7.101 one the money or the... |
| 1772 | 4 | `public static Suggestion suggestFor(Game game, CityNeeds.Need need, Measure m, double cashLeft, double landLeft, double slack, ...` | ...and with the city's gravel roads paved left out too when `noPaving` (0.7.101): a paving the money cannot pay for, passed over the same way (and the test player's paving once offered, since 0.7.103). |
| 1781 | 4 | `public static Suggestion suggestFor(Game game, CityNeeds.Need need, Measure m, double cashLeft, double landLeft, double slack, ...` | The shared Build-card and automatic full-service target, with the player's reserve setting (HW1). |
| 1791 | 12 | `public static Suggestion suggestFor(Game game, CityNeeds.Need need, Measure m, double cashLeft, double landLeft, double slack, ...` | ...sized to keep the need ahead no earlier than `atLeast` (PW9-G; null for the order's own opening): the wires a plant's order takes with it, sized at the date and demand the plant is (AutoBuilder's THE WIRES WITH THE... |
| 1805 | 3 | `static Ahead later(Ahead own, Ahead atLeast)` | The later of an order's own opening and the date it must be ahead by (PW9-G): `own` where there is none or it is not earlier. |
| 1810 | 170 | `private static Suggestion suggestionFor(Game game, CityNeeds.Need need, Measure m, double cashLeft, double landLeft, double sla...` | suggestFor()'s reading itself. |
| 1982 | 35 | `private static Suggestion suggestion(Game game, CityNeeds.Need need, Measure m, Map<BuildingsTemplate, Long> site, double befor...` | A need's suggestion from the building ranked first, and the one after it (null with none): its quote, its figures and its ground. |

### THE POWER PLANNER (PW3, 2026-11-23; spec-electricity 2.8) (lines 2018-2497)

| line | len | member | says |
|---:|---:|---|---|
| 2096 | 6 | `public static int slice(double firmKw, double meanDrawKw)` | The slices of the load, the screening curve's (spec 2.8): 0 the base, 1 the shoulder and the peak, 2 the peak alone. |
| 2104 | 6 | `public static double sliceHours(int slice)` | The hours a year a slice's kW is needed: all of them for the base, the shoulder's and the peak's blocks for the shoulder, the peak's alone above (PowerDispatch.BLOCK_HOURS). |
| 2117 | 8 | `static long reserveMost(Game game, BuildingsTemplate t, Map<BuildingsTemplate, Long> at)` | The most of a power plant the reserve test counts with `at` open (PW3, REV-PW3 #3): a hydro station's the slots its river has free (HY1); a wind or solar farm's the farms that keep the variable rows' share of the ener... |
| 2127 | 3 | `public static double runningPerKwh(Game game, BuildingsTemplate t)` | What a kWh a plant runs costs the city: a fuelled row's fuel and variable upkeep (UtilitiesHandler.marginalOf()), a station's variable upkeep, a wind or solar farm's nothing. |
| 2132 | 3 | `static double capitalOf(Game game, BuildingsTemplate t, long n, double landLeft)` | n of a plant's capital and ground: the quote of the order, its ground at landValue() on the land left - a farm's in the farmland reserve first, at its price (RG1). |
| 2137 | 3 | `static double yearCost(Game game, BuildingsTemplate t, long n, double capital, double life)` | What n of a plant cost a year: twelve months of its `capital` over lifeFactor() `life` and of its fixed running (the spread's cost, and the reserve rank's). |
| 2146 | 9 | `static double screening(Game game, BuildingsTemplate t, long n, Map<BuildingsTemplate, Long> at, Ahead p, double landLeft)` | n of a plant's price a firm kW-year for the slice the gap at `p`'s demand lies in, with `at` open (the screening curve, rule 1): twelve months of its capital and ground over lifeFactor() and of its fixed running (year... |
| 2163 | 11 | `static double reserveRank(Game game, BuildingsTemplate t, long n, boolean closes, double lead, Map<BuildingsTemplate, Long> at,...` | A plant's net cost a year (PW3, REV-PW3 #3), lower first: n of it, its yearCost() less the year's running it saves (UtilitiesHandler.yearRunning() on what is on site by `lead`, the plant's own opening, as spreads() re... |
| 2176 | 1 | **type** `private record PowerRequirement(Map<BuildingsTemplate, Long> at, Ahead ahead, long[] count)` | One whole monthly constraint; its Ahead carries the actual demand factor into counts, guards, rank and display. |
| 2179 | 1 | **type** `private record PowerPlan(long count, double lead, PowerRequirement binding, boolean closes)` | One actual count and quote, validated against every applicable monthly requirement. |
| 2181 | 17 | `private static List<PowerRequirement> powerRequirements(Game game, Measure m, BuildingsTemplate t, WorksValue.PowerDates dates,...` |  |
| 2204 | 6 | `static Ahead powerAheadAt(Game game, double month, int peak, double slack)` | The power plan's requirement at one month of its frontier (PW3): its growth, the slack at its peak alone, and off the peak the month's own peak block in the plan's peak hour (the power factor). |
| 2211 | 4 | `private static boolean powerCovered(Game game, Measure m, Map<BuildingsTemplate, Long> at, Ahead p, boolean maintain, Warrant w...` |  |
| 2221 | 43 | `private static PowerPlan powerPlan(Game game, Measure m, BuildingsTemplate t, WorksValue.PowerDates dates, double slack, boolea...` | Search distinct dated requirements, not a count that can only rise. |
| 2281 | 27 | `private static boolean timely(Game game, Measure m, Weighed d, Map<BuildingsTemplate, Long> at, boolean late, WorksValue.PowerD...` | Whether a power row that passed its own test, so is due (the need date falls at or before its completion), orders now: THE NEED DATE (PW3, REV-PW3f). |
| 2314 | 4 | `static boolean seasonalShort(Game game, Measure m, Map<BuildingsTemplate, Long> at, double months)` | Whether the seasonal peak (PowerDispatch.PLAN_PEAK_SEASON, the peak block of the year's highest month) is short `months` on, with `at` open: the town's growth to then (BusinessInvestment.growthFactor()), no horizon pa... |
| 2320 | 1 | `private static boolean isFarm(BuildingsTemplate t)` | A wind or solar farm: the rows whose credit falls with their share (reserveMost(), placeFarms()). |
| 2329 | 18 | `private static void placeFarms(Game game, List<Weighed> weighed, Map<BuildingsTemplate, Map<BuildingsTemplate, Long>> opened, M...` | Where the farms that close the gap stand among the sorted candidates (PW3, REV-PW3 #3; the reviewer's: a farm's credit avoids a thermal plant's capital). |
| 2349 | 6 | **type** `public record Spread(BuildingsTemplate template, double saved, double cost, double capital)` | One more of a plant weighed by the spread (rule 2): the year's running it saves, what it costs a year, and the net over its capital. |
| 2351 | 1 | `public double net()` _(in BuildAdvice.Spread)_ | What it saves a year less what it costs a year, city money. |
| 2353 | 1 | `public double ratio()` _(in BuildAdvice.Spread)_ | ...over its capital and ground: the saving a dollar, what the spread ranks by. |
| 2360 | 18 | `public static List<Spread> spreads(Game game, double landLeft, java.util.Set<BuildingsTemplate> skip)` | Every power plant the city could order one more of, weighed by the spread with what is on site standing at that plant's own opening (WorksValue.openBy() at its quoted lead, as the reserve test reads a site; PW3, REV-P... |
| 2380 | 23 | `private static Suggestion spread(Game game, CityNeeds.Need need, Measure m, Map<BuildingsTemplate, Long> site, double before, d...` | Power with the reserve test passed (rule 2): one of the plant whose next unit saves the most a dollar of capital, when it saves more than it costs; null when none does. |
| 2409 | 3 | `static long[] count(Game game, Measure m, Map<BuildingsTemplate, Long> site, BuildingsTemplate t)` | The count before 0.7.51, kept for the harness's comparison: the least n whose figure today is off the list (count() at no projection and no slack, judged by clear() alone). |
| 2419 | 5 | `static long[] count(Game game, Measure m, Map<BuildingsTemplate, Long> site, BuildingsTemplate t, Ahead p)` | The count of t that keeps the need ahead at p's demand, after what is on site (p null: the old rule, off the list today). |
| 2431 | 4 | `static long[] count(Game game, Measure m, Map<BuildingsTemplate, Long> site, Map<BuildingsTemplate, Long> step, Ahead p, long m...` | ...of a step that may be more than one building (0.7.70): a paving is a Paved Road more and a Gravel Road less (pavingStep()); and at most `most` of it, the gravel roads there are to pave. |
| 2437 | 4 | `static long[] count(Game game, Measure m, Map<BuildingsTemplate, Long> site, Map<BuildingsTemplate, Long> step, Ahead p, long m...` | Count full staffed service for automatic essential works; other advice retains its own figure (HW1). |
| 2443 | 47 | `static long[] count(Game game, Measure m, Map<BuildingsTemplate, Long> site, Map<BuildingsTemplate, Long> step, Ahead p, long m...` | ...with warranted() read through the caller's Warrant (AP7), or through one of its own for this search when null. |
| 2492 | 5 | `static Map<BuildingsTemplate, Long> times(Map<BuildingsTemplate, Long> base, Map<BuildingsTemplate, Long> step, long n)` | A copy of base with n times every quantity of step added. |

### THE SIZE THAT FITS THE NEED (0.7.71) (lines 2498-2520)

### A ROAD OVER ITS LIFE (0.7.70) (lines 2521-2924)

| line | len | member | says |
|---:|---:|---|---|
| 2595 | 3 | `public static double running(Game game, BuildingsTemplate t, Map<BuildingsTemplate, Long> site)` | What one costs the city a month, standing (0.7.70): its repairs - its share a year of what one costs to put up today (since 0.7.103 a road kind's own, BuildingsTemplate.repairsPerYear(); the house's one percent for ev... |
| 2600 | 3 | `public static double running(Game game, NewUnit u, Map<BuildingsTemplate, Long> site)` | ...of one new building already resolved (QN1): its own posts, power and water. |
| 2613 | 4 | `public static double running(Game game, BuildingsTemplate t, Map<BuildingsTemplate, Long> site, boolean added)` | ...and, for a Gravel Road, at the traffic on the streets it is repaired at (FR7 2.2, BuildingsTemplate.gravelRepairsAt()): the streets' utilisation of the city with what is on site and, when `added`, the road itself t... |
| 2619 | 3 | `public static double running(Game game, NewUnit u, Map<BuildingsTemplate, Long> site, boolean added)` | ...of one new building already resolved (QN1). |
| 2623 | 10 | `private static double running(Game game, NewUnit u, Map<BuildingsTemplate, Long> site, boolean added, long count)` |  |
| 2638 | 3 | `private static double runningCostAt(Game game, BuildingsTemplate t, double streetUtilisation)` | The running cost the planners read: the building's own (rawRunningCostAt()) with a patented public work's licence added (R2c-P, LicenceFees.forNewWork()), so WorksValue and the auto-builder net the rent a new utility ... |
| 2643 | 4 | `private static double runningCostAt(Game game, NewUnit u, double streetUtilisation)` | ...of one new building already resolved (QN1); the licence is the template's. |
| 2648 | 4 | `private static double runningCostAt(Game game, NewUnit u, double streetUtilisation, long count)` |  |
| 2653 | 6 | `private static double runningCostAt(Game game, NewUnit u, double streetUtilisation, long count, long[] crew)` |  |
| 2664 | 3 | `static double licenceOf(Game game, BuildingsTemplate t)` | The licence running() adds for one more of this building (R2c-P, REV-R2c-P-1): LicenceFees.forNewWork() on its raw running cost, over a life; 0 for any work that is not one of a 1900 city's own utilities, and in any o... |
| 2669 | 5 | `static double licenceOf(Game game, NewUnit u)` | ...of one new building already resolved (QN1): the licence on its own running cost, as running(game, u, ...) adds it. |
| 2679 | 3 | `static double rawRunningCostAt(Game game, BuildingsTemplate t, double streetUtilisation)` | The running cost of one building before any licence (R2c-P: runningCostAt() adds a public work's), at this street utilisation: the template as it stands (LicenceFees and RecipeChanges.feesAt() price the buildings they... |
| 2684 | 3 | `static double rawRunningCostAt(Game game, NewUnit u, double streetUtilisation)` | ...of one new building already resolved (QN1): its own power, water, posts; its repairs and upkeep are the template's. |
| 2688 | 9 | `private static double rawRunningCostAt(Game game, NewUnit u, double streetUtilisation, long count, long[] crew)` |  |
| 2699 | 1 | **type** `record Running(double toBuild, double utilities, double upkeepAndWages)` | What one building's running cost is made of, the traffic aside: what it costs to build with the builders' tax, its power and water, its upkeep and its posts' wages. |
| 2702 | 4 | `private static Running runningOf(Game game, NewUnit u)` | ...found once in a reading, in which no price, wage or template moves (AP12, WorksValue's THE DEAREST READS). |
| 2707 | 10 | `private static Running runningNow(Game game, NewUnit u)` |  |
| 2719 | 1 | **type** `private record Paving(BuildingsTemplate template, long standing)` | A road the traffic wears (ConstructionControl.paves()) and how many of it stand. |
| 2722 | 4 | `private static List<Paving> pavings(Game game)` | The roads the traffic wears, in the catalogue's order: found once in a reading (AP12, WorksValue's THE DEAREST READS). |
| 2727 | 6 | `private static List<Paving> pavingsNow(Game game)` |  |
| 2735 | 35 | `static double runningChange(Game game, Map<BuildingsTemplate, Long> before, Map<BuildingsTemplate, Long> after, Ahead at)` | The complete stock change's bill, with its actual traffic wear and one shared pool of fare-paying riders. |
| 2780 | 3 | `public static double lifeFactor(Game game)` | Months of a month's running cost a life is worth today (0.7.70): the level annuity's factor over LIFE_MONTHS at the real rate - the debt market's rate for that term at the city's debt now (DebtManager.quoteRate()), le... |
| 2789 | 4 | `public static double lifeFactorAsPriced(Game game)` | ...the same factor at the debt market as last priced, not pricing it again (PW8): what the homes' tariff recovers a standing plant's capital over (UtilitiesHandler.plantCosts()), read at the strike, where pricing the ... |
| 2795 | 4 | `static double lifeFactorAt(double yearRate)` | ...the level annuity's factor over LIFE_MONTHS at this real rate a year: LIFE_MONTHS at a rate of nothing or less. |
| 2801 | 3 | `public static double lifeRate(Game game)` | ...the real rate it is struck at, a year: the debt market's for LIFE_MONTHS less expected inflation (BusinessInvestment.realTestRate()). |
| 2806 | 3 | `public static double lifetime(Game game, BuildingsTemplate t, double landLeft, Map<BuildingsTemplate, Long> site)` | A road's or a line's cost over its life (0.7.70): its quote for one, its ground at landValue() on the land left, and lifeFactor() months of running(). |
| 2811 | 5 | `public static double lifetime(Game game, NewUnit u, double landLeft, Map<BuildingsTemplate, Long> site)` | ...of one new building already resolved (QN1): its own running cost; its quote and ground are the template's. |
| 2818 | 9 | `static Map<BuildingsTemplate, Long> pavingStep(Game game)` | One paving (0.7.70): a Paved Road more and a Gravel Road less; empty with either missing from the catalogue. |
| 2829 | 5 | `public static double pavingFrees(Game game)` | The ground one paving frees (0.7.70): a gravel road's less a paved road's; 0 with either missing. |
| 2836 | 5 | `public static double pavingUnit(Game game, Map<BuildingsTemplate, Long> site)` | The trips one paving takes off the road (0.7.70): over the line with what is on site, less with one more gravel road paved. |
| 2849 | 9 | `public static double pavingLifetime(Game game, double landLeft, Map<BuildingsTemplate, Long> site)` | A paving's cost over its life (0.7.70), as lifetime() prices a road: its quote for one (Game.quotePave()), less the ground it frees at landValue() on the land left - what the next road would pay for it - and lifeFacto... |
| 2865 | 6 | `public static boolean pavingBeatsPaved(Game game, double landLeft, Map<BuildingsTemplate, Long> site)` | Whether paving beats a new Paved Road (0.7.70), each over its life a trip it takes off: pavingLifetime() over pavingUnit() under a Paved Road's lifetime() over unit() - Jerus's "recommends this if better". |
| 2886 | 3 | `static Weighed weighPaving(Game game, Measure m, Map<BuildingsTemplate, Long> site, double landLeft)` | The city's gravel roads, paved, weighed for the road (0.7.70) as a building is in suggestFor(): the count that keeps the road ahead at its projection, of the gravel roads the city could pave (Game.paveable()); its wai... |
| 2891 | 3 | `static Weighed weighPaving(Game game, Measure m, Map<BuildingsTemplate, Long> site, double landLeft, double slack)` | ...at another slack past its projection (0.7.73, AutoBuilder). |
| 2895 | 29 | `private static Weighed weighPaving(Game game, Measure m, Map<BuildingsTemplate, Long> site, double landLeft, double slack, bool...` |  |

### A BUILDING OVER ITS LIFE, FOR WHAT IT WILL SERVE (0.7.101, batch P2) (lines 2925-3116)

| line | len | member | says |
|---:|---:|---|---|
| 2983 | 6 | `public static double lifeTrend(Game game, double months)` | The city's demand `months` from now over today's, for a building's life (0.7.101): the city's own population trend over the last LIFE_MONTHS of its record - or since its first month recorded, a younger city - linear i... |
| 2991 | 13 | `private static double lifeShare(Game game)` | lifeTrend()'s growth a month, as a share of today's people; NaN with no record to read it from. |
| 3006 | 4 | `public static double orderLife(Game game, BuildingsTemplate t, int count, double landLeft, Map<BuildingsTemplate, Long> site)` | An order of `count` of t over its life (0.7.101): its quote for the count, its ground at landValue() on the land left, and lifeFactor() months of running() for each. |
| 3012 | 6 | `public static double orderLife(Game game, NewUnit u, int count, double landLeft, Map<BuildingsTemplate, Long> site)` | ...of one new building already resolved (QN1): its own running cost; its quote and ground are the template's. |
| 3020 | 8 | `public static double pavingOrderLife(Game game, int count, double landLeft, Map<BuildingsTemplate, Long> site)` | ...`count` pavings' (0.7.101): their quote (Game.quotePave()), less the ground they free at landValue() on the land left, and lifeFactor() months of a paved road's running over a gravel road's for each; NaN with nothi... |
| 3038 | 25 | `public static double shortfall(Game game, Measure m, Map<BuildingsTemplate, Long> added, Ahead p)` | What a measure is short of, in its own unit, with these buildings standing as well, at `p`'s demand (0.7.101): power and water the supply NEEDS YOU's quarter in hand asks (the demand over NETWORK_YELLOW) less the supp... |
| 3065 | 6 | `public static boolean weighsServed(Measure m)` | Whether a measure's candidates are weighed for what they will serve over their lives (shortfall()): power, water, the roads (streets and highways) and care. |
| 3082 | 19 | `public static double servedOverLife(Game game, Measure m, Map<BuildingsTemplate, Long> site, Map<BuildingsTemplate, Long> order...` | What an order serves over its life, a month on average, in the measure's unit (0.7.101): each of its LIFE_YEARS years read at its middle month - from its opening, `p`'s months less the horizon (BusinessInvestment.lead... |
| 3103 | 3 | `public static double perServed(double life, double served, int count, double unit)` | The figure from an order's life and what it serves (0.7.101): the life over what it will serve; with that not measured, or nothing, over what its count adds (count x unit). |
| 3112 | 4 | `public static double lifePerServed(Game game, Measure m, Map<BuildingsTemplate, Long> site, BuildingsTemplate t, int count, dou...` | A candidate's informational cost per physical unit relieved (HW1). |

### AN IRON FIELD THAT WILL NOT PAY BACK (0.7.101, batch P2) (lines 3117-3300)

| line | len | member | says |
|---:|---:|---|---|
| 3146 | 4 | **type** `public record Payback(int mines, double earns, double payment)` | An iron field weighed (0.7.101): the mines the city could staff and work on it, their profit a month, and the month's payment that repays its price - it pays back when the profit is at least the payment. |
| 3148 | 1 | `public boolean pays()` _(in BuildAdvice.Payback)_ | Whether the mines pay the field back. |
| 3152 | 4 | `public static Payback ironPayback(Game game, LandParcel field)` | Whether an offer holding iron would pay itself back in this city (fieldEarnings() against fieldPayment()) - since 0.7.142 by the best mine that fits each of its fields. |
| 3182 | 1 | **type** `public record FieldMines(Deposit.FieldType type, int sites, BuildingsTemplate mine, long count)` | A field of an offer and the mines that would fill it (0.7.142): its type, its sites, a kind of mine and how many of it. |
| 3185 | 39 | `public static List<FieldMines> fieldMines(Game game, LandParcel field)` | Each iron field an offer holds, filled with the iron mines that fit it by type and size in the plan's order (above); a field no mine fits has a row with none. |
| 3226 | 8 | `public static double[] fieldEarnings(Game game, LandParcel field)` | What an offer's iron fields would earn the city's mines a month (0.7.142; BY THE FIELDS IT HOLDS, above): {mines, their monthly profit}, fieldEarnings()'s count on fieldMines()' mines. |
| 3235 | 21 | `private static double[] fieldEarnings(Game game, Sector mining, Map<BuildingsTemplate, Long> kinds)` |  |
| 3269 | 7 | `public static double[] fieldEarnings(Game game, int sites)` | What a field of `sites` iron sites would earn the city's mines a month (0.7.67, M3b; moved from LongPlaytest in 0.7.101): {mines, their monthly profit}. |
| 3285 | 6 | `public static double fieldPayment(Game game, LandParcel field)` | The month's payment that repays a field's price here over Game.BUILD_BOND_YEARS (0.7.67, M3b; moved from LongPlaytest in 0.7.101): the level payment at the rate the market quotes for that much money at that term (Debt... |
| 3293 | 7 | `public static boolean higherWorse(Measure m)` | Which way is worse for a measure's figure. |

### A BERTH THAT PAYS BACK (FR3, 2026-10-19; docs/queue/FR3.md 5, the (lines 3301-3397)

| line | len | member | says |
|---:|---:|---|---|
| 3338 | 5 | `public static List<Measure> portMeasures()` | The port measures, one a kind of cargo, in Cargo order (FR3). |
| 3345 | 8 | `static double portUncovered(Game game, Measure m, Map<BuildingsTemplate, Long> added)` | A port measure's uncovered tonnes a month with these buildings standing as well: the kind's carriable() less its berths standing and the berths in `added` (Ports.uncovered()). |
| 3365 | 7 | `public static BuildingsTemplate portTerminal(Game game, Measure m, Map<BuildingsTemplate, Long> added, java.util.Set<BuildingsT...` | The largest paying terminal for the port measure outside `skip`, or null (Ports.payingTerminal()). |
| 3379 | 18 | `static Suggestion portSuggestion(Game game, Measure m, double cashLeft, double landLeft, java.util.Set<BuildingsTemplate> skip)` | A port measure's card: as many of the terminal portTerminal() chose as the uncovered tonnes pay back, each counted after the ones before it, and one at least (SL1, Ports.orderCount(); it was one), or null for none (po... |

### A BERTH'S PAYBACK, FOR ITS CARD (FR4, 2026-10-20) (lines 3398-3473)

| line | len | member | says |
|---:|---:|---|---|
| 3410 | 1 | **type** `public enum BerthState` | Where a berth stands on its payback (FR4): PAYS - the dues at the dial cover its cost and more than its upkeep; SHORT - cargo of its kind crosses and no berth takes it, but not enough of it (Ports.berthPaysBack()); CO... |
| 3424 | 10 | **type** `public record BerthPayback(BuildingsTemplate terminal, BerthState state, double carriable, double uncovered...` | One more of a terminal, weighed as the advice weighs one (FR4): the kind's carriable and uncovered tonnes a month, the tonnes a month the advice needs uncovered before the terminal pays back (needed; NaN with no dues)... |
| 3429 | 1 | `public boolean pays()` _(in BuildAdvice.BerthPayback)_ | Whether it pays back (state PAYS). |
| 3432 | 1 | `public double carriedAYear()` _(in BuildAdvice.BerthPayback)_ | The tonnes a year it would carry. |
| 3447 | 26 | `public static BerthPayback berthPayback(Game game, BuildingsTemplate t)` | A sea terminal's payback, as its card says it (FR4; null for any other building). |

### THE ISLAND LINK (AL1, 2026-11-09) (lines 3474-3687)

| line | len | member | says |
|---:|---:|---|---|
| 3500 | 1 | **type** `public enum LinkKind` | How a link is made: a long bridge, sea terminals, or not at all (NONE: the Link says why). |
| 3503 | 1 | **type** `public record LinkOrder(BuildingsTemplate template, int asked, double price)` | One order of a link: the template, the landmass its order is for (a bridge's far landmass, or a terminal's `asked`: Landmasses.RULE for home, an id for an island's own shore), and its quote's total, thousands of US do... |
| 3510 | 12 | **type** `public record Link(int landmass, String name, double sqFt, LinkKind kind, List<LinkOrder> orders, BridgeSur...` | What the city should order to link an island: the island's id, name and buildable ground (square feet), the kind, the orders (none for NONE), the crossing a bridge is surveyed over (null otherwise), the orders' total ... |
| 3514 | 1 | `public double perSqFt()` _(in BuildAdvice.Link)_ | Its price a square foot of ground it links: the candidate's unit is the ground, not trips. |
| 3517 | 1 | `public boolean underWay()` _(in BuildAdvice.Link)_ | Whether a bridge is already on site to the island (FB13): the screens' link for it, a BRIDGE with no orders; linkFor() never returns one. |
| 3520 | 1 | `public BuildingsTemplate bridge()` _(in BuildAdvice.Link)_ | The bridge a BRIDGE link orders (the Road Bridge, or the Highway Bridge where a highway stands), or null for any other link and for one under way. |
| 3524 | 1 | **type** `private record Found(LinkOrder order, double months)` | One terminal order found, and its months. |
| 3530 | 1 | **type** `private record NoCrossing(int month, String why)` | A survey that found no crossing: the month it was made and its refusal in BridgeView's words. |
| 3543 | 13 | `public static Link linkFor(Game game)` | The link the city should order for the island it most needs, or null when nothing is unlinked (checked first and alone: every generated world, and every city on one landmass, reads nothing else). |
| 3558 | 15 | `private static List<Landmasses.Row> islandsToLink(Game game, Landmasses lms)` | The islands the rule would link, the one with the most buildable ground first (the lower id on a tie): unlinked, with no bridge on site to them and no terminal on them while linked ground has one. |
| 3575 | 5 | `private static long linkedTerminals(Landmasses lms)` | The sea terminals standing or on site on the landmasses the city has linked. |
| 3585 | 62 | `private static Link linkOf(Game game, Landmasses lms, Landmasses.Row island, boolean screens)` | The rule for one island. |
| 3648 | 10 | `private static Link portLink(Landmasses.Row island, List<Found> found)` |  |
| 3660 | 10 | `private static BuildingsTemplate bridgeTemplate(Game game)` | The Highway Bridge where the city has an Elevated Highway standing, else the Road Bridge; null when the one wanted is not yet known (never the Rail Bridge). |
| 3676 | 11 | `private static Found cheapestTerminal(Game game, Landmasses lms, int asked, int island)` | The cheapest sea terminal the city knows for a landmass: by the quote of one asked for `asked`, among those whose order would stand where it is asked. |

### THE ISLAND LINK, AS THE SCREENS SAY IT (FB13, AL1-W) (lines 3688-3764)

| line | len | member | says |
|---:|---:|---|---|
| 3701 | 1 | **type** `private record ScreenNone(int version, long stamp, String why)` | A survey that found no crossing as a screen's read of it remembers it: the refusal, and the landmasses' version and the land's stamp it was made on (it stands for that ground and no other, where the rule's stands NO_C... |
| 3710 | 2 | **type** `private record Shown(java.lang.ref.WeakReference<Landmasses> landmasses, int month, int version, long stamp...` | What the screens last read, and what it was read against. |
| 3723 | 4 | `public static Link islandLink(Game game, int island)` | What the rule says links one island, as the screens word it: the link linkOf() finds for it (BRIDGE, PORT, or NONE with the survey's refusal and why no port), or - for an island a bridge is on site to - a BRIDGE with ... |
| 3729 | 4 | `public static Link linkShown(Game game)` | The link the Build tab's card shows: the one linkFor() would answer, the island it most needs; null when there is none. |
| 3734 | 30 | `private static Shown shown(Game game)` |  |

