# WorksValue.java - 941 lines · 68 methods · 6 constants · model

`ham/citybuildersim/WorksValue.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> A work's discounted cost and the output its service prevents losing (HW1).
> WHY. A plant's cheap used kW hid its land and a shortage's lost work. These
> are comparisons at today's prices, never entries in the city's money books.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (69), [BuildAdvice](BuildAdvice.md) (68), [Game](Game.md) (49), [Auction](Auction.md) (12), [NewUnit](NewUnit.md) (11), [Sector](Sector.md) (10), [DecisionLog](DecisionLog.md) (9), [LandManager](LandManager.md) (9), [BuildingManager](BuildingManager.md) (7), [CityLand](CityLand.md) (5), [Health](Health.md) (5), [PopulationManager](PopulationManager.md) (4), [JobType](JobType.md) (4), [Crime](Crime.md) (4), [ConstructionControl](ConstructionControl.md) (3), [AutoBuilder](AutoBuilder.md) (3), [Traffic](Traffic.md) (3), [StackCrew](StackCrew.md) (2), [WageBand](WageBand.md) (2), [Zoning](Zoning.md) (2), [Statement](Statement.md) (2), [LicenceFees](LicenceFees.md) (2), [PowerDispatch](PowerDispatch.md) (2), [CityCalendar](CityCalendar.md) (2), [InfrastructureManager](InfrastructureManager.md) (2), [DebtQuote](DebtQuote.md) (1), [LandParcel](LandParcel.md) (1), [TaxPolicy](TaxPolicy.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [BuildingType](BuildingType.md) (1)... and 1 more

**Used by (22):** [AshbourneMendsCheck](AshbourneMendsCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildScreen](BuildScreen.md), [BuildingManager](BuildingManager.md), [ChildcareCheck](ChildcareCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [FitoutCheck](FitoutCheck.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HomePowerCheck](HomePowerCheck.md), [LabourCheck](LabourCheck.md), [NewUnitCheck](NewUnitCheck.md), [PopulationManager](PopulationManager.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [SubstationCheck](SubstationCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md)

## Sections

| line | section |
|---:|---|
| 390 | · HELD FOR ONE PASS (AP1, 2026-11-20) |
| 453 | · THE LABOUR FIGURES HELD FOR ONE PASS (AP5, 2026-11-26) |
| 527 | · THE QUOTES HELD FOR ONE READING (AP10, 2026-12-01) |
| 590 | · THE DEAREST READS (AP12, 2026-12-01) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 551 | `WorksValue.Figure.OUTPUT_AT_EVERY_POST` |  |
| 551 | `WorksValue.Figure.STANDING_VARIABLE_KW` |  |
| 551 | `WorksValue.Figure.LIFE_SHARE` |  |
| 551 | `WorksValue.Figure.BASE_PRICE_PER_POINT` |  |
| 551 | `WorksValue.Figure.JOB_FILL` |  |
| 551 | `WorksValue.Figure.WORKS_ON_SITE` |  |
| 551 | `WorksValue.Figure.STANDING_PLANTS` |  |
| 551 | `WorksValue.Figure.STANDING_PAVINGS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 426 | `WorksValue.HELD` | `new ThreadLocal<>()` |  |
| 427 | `WorksValue.BARE` | `new ThreadLocal<>()` |  |
| 433 | `WorksValue.SCHEDULES` | `new java.util.concurrent.atomic.AtomicLong()` | Every schedule of the works on site built, held or bare: NewUnitCheck 13's count, never a time. |
| 482 | `WorksValue.LABOUR_COMPARED` | `new java.util.concurrent.atomic.AtomicLong(), LABOUR_DIFFERED = new java.util...` | Held labour figures read and compared while labourChecked was set, and those that differed from the bare figure. |
| 635 | `WorksValue.READING` | `new ThreadLocal<>()` |  |
| 640 | `WorksValue.QUOTES_READ` | `new java.util.concurrent.atomic.AtomicLong(), QUOTES_COMPARED = new java.util...` | Auctions, bidders, orders and figures read in readings (not those handed back held); those compared while sameForTest was set, and those that differed. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 132 | `private final Game game` |  |
| 133 | `private final java.util.Set<Integer> bought` |  |
| 134 | `private final LandManager.Use use` |  |
| 135 | `private double owned, slope, forest, allocated, works, runs` |  |
| 136 | `private double free, paid` |  |
| 403 | `private final Game game` |  |
| 404 | `private int depth` |  |
| 405 | `private java.util.List<Object> stamp` |  |
| 406 | `private Loads loads` |  |
| 408 | `long built` | Schedules built while it was open (NewUnitCheck 13: one with no change on site). |
| 410 | `long[] vacancy, vacancyAt` | The labour figures held while it is open (AP5): the vacancies with every input they were read from, and the stacks' posts. |
| 411 | `BuildingManager.HeldPosts posts` |  |
| 413 | `long vacanciesRead, postsRead` | Vacancies and posts read afresh while it was open (LabourCheck's and AutoBuildCheck's counts, never a time). |
| 480 | `static boolean labourChecked` | Set by a harness (AP5): every held labour figure is also read afresh and compared to the bit, and LABOUR_DIFFERED counts those that were not the same. |
| 555 | `private final Game game` |  |
| 556 | `private final Map<AuctionKey, Auction.Result> auctions` |  |
| 557 | `private final Map<BiddersKey, Auction.Bidders> bidders` |  |
| 558 | `private final Map<OrderKey, Game.BuildQuote> orders` |  |
| 559 | `private final Map<Figure, Double> figures` |  |
| 560 | `private final Map<Figure, Object> reads` |  |
| 561 | `private final Map<Double, Double> firm` |  |
| 562 | `private final Map<Object, BuildAdvice.Running> running` |  |
| 638 | `static java.util.function.BiPredicate<Object, Object> sameForTest` | Set by a harness (AP10): every quote handed back held is also read afresh and given to it with the held one. |
| 775 | `private final Game game` |  |
| 776 | `private final Map<BuildingsTemplate, PendingWork> generation` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 11 | 931 | **type** `public final class WorksValue` | A work's discounted cost and the output its service prevents losing (HW1). |
| 12 | 1 | `private WorksValue()` |  |
| 15 | 19 | **type** `public record Value(double capital, double land, double futureCapital, long futureUnits, double financing, ...` | Present values in local thousands; jobs and payroll are shown separately from their tax return. |
| 18 | 1 | `public double cost()` _(in WorksValue.Value)_ |  |
| 19 | 1 | `public double net()` _(in WorksValue.Value)_ |  |
| 21 | 1 | `public double perUsed()` _(in WorksValue.Value)_ | Informational cost per physical unit relieved; reserve-only work has no such denominator. |
| 22 | 11 | `public String words()` _(in WorksValue.Value)_ |  |
| 35 | 4 | `public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, BuildingsTemplate t, long count, doubl...` |  |
| 41 | 4 | `public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, NewUnit u, long count, double landLeft)` | ...for one new building already resolved (QN1): its own posts; the template it is of is what is ordered. |
| 47 | 4 | `public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, BuildingsTemplate t, long count, doubl...` | The same comparison after earlier cards have used some of the treasury. |
| 53 | 34 | `public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, NewUnit u, long count, double landLeft...` | ...for one new building already resolved (QN1). |
| 89 | 3 | `public static Value paving(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, long count, double landLeft)` | A paving is the whole replacement plan, including the ground freed and running-cost difference. |
| 93 | 14 | `public static Value paving(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, long count, double landLeft, doubl...` |  |
| 109 | 2 | **type** `private record Maintenance(BuildingsTemplate template, NewUnit unit, long count, double landLeft, double ca...` | Later works are priced in the comparison and ordered by later monthly passes. |
| 112 | 2 | **type** `private record Relief(double used, double avoided, double futureCapital, long futureUnits, double futurePay...` |  |
| 115 | 1 | **type** `private record Financing(double monthlyCoupon, double issueCost, int months, double proceeds)` |  |
| 117 | 12 | `private static Financing financing(Game g, double gap)` |  |
| 131 | 76 | **type** `private static final class GroundPlan` | Whole parcels retain their unused ground, and the foreign vault pays only once across the sequence. |
| 138 | 13 | `GroundPlan(Game game, BuildingsTemplate template, double available)` _(in WorksValue.GroundPlan)_ |  |
| 153 | 17 | `private double room()` _(in WorksValue.GroundPlan)_ | The office's class and zone constraints on this projected pool, before reservations. |
| 171 | 35 | `double take(double area)` _(in WorksValue.GroundPlan)_ |  |
| 208 | 4 | `private static double annuity(double monthlyRate, double months)` |  |
| 214 | 4 | `public static double avoided(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, Map<BuildingsTemplate, Long> ord...` | Power at monthly resolution and other services at yearly midpoints, with the same real rate and long city trend. |
| 220 | 117 | `private static Relief relief(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, Map<BuildingsTemplate, Long> ord...` | Compare every plan to the same date, LIFE_MONTHS from now. |
| 338 | 11 | `private static double payrollReturned(Game game, long[] crew)` |  |
| 351 | 6 | `public static double pendingPowerLoad(Game g, double months)` | Electrical draw of already ordered non-power works that their present queue opens by this date. |
| 358 | 3 | `private static Map<BuildingsTemplate, Long> pendingLoads(Game g)` |  |
| 363 | 13 | `private static Map<BuildingsTemplate, Long> pendingLoads(Game g, Map<BuildingsTemplate, Double> draws)` | ...each one's new unit's draw put in `draws` as it is read, when given (the held scope's, AP1). |
| 381 | 8 | `private static double pendingPowerLoad(Game g, Map<BuildingsTemplate, PendingWork> schedule, Map<BuildingsTemplate, Double> dra...` | The draw ahead on a schedule: each template's new unit's draw from `draws` when held (AP1), else read afresh, a home's at the year's draw in the month the forecast reads (NewUnit.drawScaleIn(), PW8), the draw it is bi... |

### HELD FOR ONE PASS (AP1, 2026-11-20) (lines 390-452)

| line | len | member | says |
|---:|---:|---|---|
| 402 | 20 | **type** `public static final class Scope implements AutoCloseable` | One open scope: the city it is for, how deep it is opened, the stamp its loads were built at, and the loads. |
| 415 | 1 | `private Scope(Game game)` _(in WorksValue.Scope)_ |  |
| 418 | 3 | `public void close()` _(in WorksValue.Scope)_ | Closes the outermost valuation scope: its loads and labour readings are no longer used. |
| 424 | 1 | **type** `private record Loads(Map<BuildingsTemplate, PendingWork> schedule, Map<BuildingsTemplate, Double> draws)` | The schedule of the non-power works on site and each one's new unit's draw, built together. |
| 430 | 1 | `static boolean bareReading()` | A harness's bare reading also bypasses sector groupings held outside a pass (AP6). |
| 439 | 10 | `public static Scope hold(Game g)` | Opens a scope for this city on this thread, closed by try-with-resources. |
| 451 | 1 | `static Scope open()` | The open scope on this thread, for tests; null when none is. |

### THE LABOUR FIGURES HELD FOR ONE PASS (AP5, 2026-11-26) (lines 453-526)

| line | len | member | says |
|---:|---:|---|---|
| 465 | 4 | `static Scope heldFor(PopulationManager people)` | The scope open on this thread for the city these people are, or null (AP5). |
| 471 | 4 | `static Scope heldFor(BuildingManager buildings)` | The scope open on this thread for the city these buildings are, or null (AP5). |
| 486 | 7 | `static long[] compared(long[] held, java.util.function.Supplier<long[]> bare)` | A held figure against the bare one, when a harness has asked (labourChecked); returns the held one. |
| 495 | 7 | `static long compared(long held, java.util.function.LongSupplier bare)` | ...one long. |
| 504 | 8 | `static double compared(double held, java.util.function.DoubleSupplier bare)` | ...one double, to the bit. |
| 514 | 12 | `static<T> T bareWhile(java.util.function.Supplier<T> reading)` | An original walk without held figures or groups (AP5/AP6); restores the scope and bare mode even on failure. |

### THE QUOTES HELD FOR ONE READING (AP10, 2026-12-01) (lines 527-941)

| line | len | member | says |
|---:|---:|---|---|
| 542 | 1 | **type** `private record AuctionKey(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, i...` | What an auction in one reading is told apart by: all else it reads is the city, which the reading does not change. |
| 545 | 1 | **type** `private record BiddersKey(int months, double face)` | What the bidders in one reading are told apart by: the months, and the face where they read it (a bank with no equity yet). |
| 548 | 1 | **type** `private record OrderKey(BuildingsTemplate template, long count)` | What an order's quote in one reading is told apart by. |
| 551 | 1 | **type** `enum Figure` | The figures of the whole city that every candidate of a reading asks for (from LIFE_SHARE on, THE DEAREST READS', AP12). |
| 554 | 80 | **type** `static final class Reading` | One reading's quotes, of one city and on one thread. |
| 564 | 1 | `private Reading(Game game)` _(in WorksValue.Reading)_ |  |
| 567 | 4 | `Auction.Result auction(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, int firstCallAhead, java...` _(in WorksValue.Reading)_ | The auction of this paper: the one this reading ran, or `bare` run now and held. |
| 573 | 3 | `Auction.Bidders bidders(int months, double face, java.util.function.Supplier<Auction.Bidders> bare)` _(in WorksValue.Reading)_ | The bidders for paper of these months: the ones this reading read, or `bare` read now and held. |
| 581 | 3 | `Game.BuildQuote order(BuildingsTemplate t, long count, java.util.function.Supplier<Game.BuildQuote> bare)` _(in WorksValue.Reading)_ | The quote of an order: the one this reading priced, or `bare` priced now and held; `bare` alone inside a pricing that reads every template as it stands, whose fitout is not the order's. |
| 586 | 3 | `double figure(Figure what, java.util.function.DoubleSupplier bare)` _(in WorksValue.Reading)_ | A figure of the whole city: the one this reading found, or `bare` found now and held. |
| 599 | 3 | `double[] jobFill(java.util.function.Supplier<double[]> bare)` _(in WorksValue.Reading)_ | The job fill rates: the ones this reading found, or `bare` found now and held. |
| 604 | 4 | `<T> T read(Figure what, java.util.function.Supplier<T> bare)` _(in WorksValue.Reading)_ | What stands of one kind in the city (the plants, the gravel roads), in its own order: found now by `bare` and held. |
| 610 | 3 | `double firm(double share, java.util.function.DoubleSupplier bare)` _(in WorksValue.Reading)_ | The standing plants' firm supply, kW, with this share of the city's energy from the variable rows (BuildAdvice.credit()). |
| 615 | 3 | `BuildAdvice.Running running(NewUnit u, java.util.function.Supplier<BuildAdvice.Running> bare)` _(in WorksValue.Reading)_ | What one building costs to run before the traffic's wear: told apart by its own unit where it carries a recipe of its own, else by its template. |
| 619 | 14 | `private static<K, V> V once(Map<K, V> held, K key, java.util.function.Supplier<V> bare)` _(in WorksValue.Reading)_ |  |
| 647 | 10 | `static<T> T quotesHeldWhile(Game g, java.util.function.Supplier<T> reading)` | Runs a reading of the city that changes nothing in it (BuildAdvice.suggestFor()) with its quotes held to its end. |
| 659 | 4 | `static Reading readingOf(Game g)` | The reading of this city under way on this thread (quotesHeldWhile()); null outside one and in a bare reading. |
| 665 | 4 | `static Reading readingOf(BuildingManager buildings)` | The reading under way on this thread for the city these buildings are, or null (AP12). |
| 671 | 4 | `static Reading readingOf(PopulationManager people)` | ...for the city these people are. |
| 681 | 8 | `private static Loads held(Game g)` | The held loads for this city: the reading's under way, which reads the stamp once (AP12), or the open scope's, rebuilt when the site's stamp has moved; null when neither is open, or inside a pricing that reads every t... |
| 691 | 13 | `private static Loads scoped(Game g)` | The open scope's loads for this city, rebuilt when the site's stamp has moved; null when no scope for it is open. |
| 706 | 6 | `private static Loads loadsNow(Game g)` | The schedule of the non-power works on site and their draws, built now. |
| 714 | 4 | `private static Map<BuildingsTemplate, PendingWork> loadSchedule(Game g)` | The schedule of the non-power works on site, as it stands: built afresh, outside a scope. |
| 719 | 1 | **type** `private record PendingWork(long units, double first, double interval, boolean nonlinear)` |  |
| 722 | 14 | `private static Map<BuildingsTemplate, PendingWork> completionSchedule(Game g, Map<BuildingsTemplate, Long> site)` | The same queue-aware unit quotes the automatic completion deadline reads. |
| 738 | 4 | `public static Map<BuildingsTemplate, Long> openBy(Game g, Map<BuildingsTemplate, Long> site, double months)` | The units of a site its queue opens by `months` from now (PW3, PW1-P's second gap: the power planner's reserve test counts a plant from its opening, not from its order). |
| 752 | 20 | `public static Map<BuildingsTemplate, Long> openByAfter(Game g, Map<BuildingsTemplate, Long> site, double months, BuildingsTempl...` | ...with one more order on the same crews (PW9-G): the units of a site its queue opens by `months` from now once `count` of `additional`, `points` of work, shares the builders (BuildingManager.siteUnitMonthsAfter()); w... |
| 774 | 18 | **type** `static final class PowerDates` | Read-only generation schedule and native monthly planning dates; pending loads retain their existing held reader. |
| 777 | 4 | `PowerDates(Game game, Map<BuildingsTemplate, Long> site)` _(in WorksValue.PowerDates)_ |  |
| 782 | 3 | `Map<BuildingsTemplate, Long> openBy(double months)` _(in WorksValue.PowerDates)_ |  |
| 787 | 1 | `int nextPeak(double from)` _(in WorksValue.PowerDates)_ | The next native highest-load calendar month at or after this monthly commissioning. |
| 790 | 1 | `java.util.SortedSet<Double> frontier(double from)` _(in WorksValue.PowerDates)_ | Construction runs before dispatch: both generation and new load use the same completed whole month. |
| 794 | 8 | `static int nextPeak(Game game, double from)` | The next native highest-load calendar month at or after a commissioning `from` months on (PowerDates; the wires' law reads the plan's frontier so, PW9-G). |
| 804 | 6 | `static java.util.SortedSet<Double> frontier(Game game, double from)` | The whole months from a commissioning `from` months on to its next peak: the power plan's dated requirements (PowerDates). |
| 812 | 6 | `private static Map<BuildingsTemplate, Long> completedAt(Game g, Map<BuildingsTemplate, PendingWork> schedule, double months)` | Quote-completed units at this date. |
| 820 | 27 | `private static Map<BuildingsTemplate, Long> completedAt(Game g, Map<BuildingsTemplate, PendingWork> schedule, double months, ja...` | ...a searched site's units (a rushed one's, or one in part abroad) each opening at `quote`, as openByAfter() reads it. |
| 848 | 3 | `static double cover(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> added, BuildAdvice.Ahead at)` |  |
| 852 | 3 | `private static double cover(double[] sd)` |  |
| 856 | 10 | `private static Map<Sector, double[]> traffic(Game g, BuildAdvice.Measure m)` |  |
| 868 | 11 | `static double shortageLoss(Game g, BuildAdvice.Measure m)` | The current monthly output loss that a fully serving available work could relieve. |
| 881 | 60 | `static double outputRestored(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> before, Map<BuildingsTemplate, Long> a...` | Only effects that the simulation actually charges: utility rationing, traffic and absence. |

