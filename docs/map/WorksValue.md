# WorksValue.java - 909 lines · 67 methods · 6 constants · model

`ham/citybuildersim/WorksValue.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> A work's discounted cost and the output its service prevents losing (HW1).
> WHY. A plant's cheap used kW hid its land and a shortage's lost work. These
> are comparisons at today's prices, never entries in the city's money books.

**Uses:** [BuildAdvice](BuildAdvice.md) (69), [BuildingsTemplate](BuildingsTemplate.md) (69), [Game](Game.md) (48), [Auction](Auction.md) (12), [Sector](Sector.md) (10), [DecisionLog](DecisionLog.md) (9), [NewUnit](NewUnit.md) (9), [LandManager](LandManager.md) (9), [BuildingManager](BuildingManager.md) (7), [CityLand](CityLand.md) (5), [Health](Health.md) (5), [Crime](Crime.md) (4), [PopulationManager](PopulationManager.md) (3), [ConstructionControl](ConstructionControl.md) (3), [AutoBuilder](AutoBuilder.md) (3), [Traffic](Traffic.md) (3), [JobType](JobType.md) (2), [Zoning](Zoning.md) (2), [Statement](Statement.md) (2), [LicenceFees](LicenceFees.md) (2), [PowerDispatch](PowerDispatch.md) (2), [CityCalendar](CityCalendar.md) (2), [InfrastructureManager](InfrastructureManager.md) (2), [WageBand](WageBand.md) (1), [DebtQuote](DebtQuote.md) (1), [LandParcel](LandParcel.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [BuildingType](BuildingType.md) (1), [CareType](CareType.md) (1)

**Used by (20):** [AshbourneMendsCheck](AshbourneMendsCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildScreen](BuildScreen.md), [BuildingManager](BuildingManager.md), [ChildcareCheck](ChildcareCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [LabourCheck](LabourCheck.md), [NewUnitCheck](NewUnitCheck.md), [PopulationManager](PopulationManager.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [SubstationCheck](SubstationCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md)

## Sections

| line | section |
|---:|---|
| 358 | · HELD FOR ONE PASS (AP1, 2026-11-20) |
| 421 | · THE LABOUR FIGURES HELD FOR ONE PASS (AP5, 2026-11-26) |
| 495 | · THE QUOTES HELD FOR ONE READING (AP10, 2026-12-01) |
| 558 | · THE DEAREST READS (AP12, 2026-12-01) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 519 | `WorksValue.Figure.OUTPUT_AT_EVERY_POST` |  |
| 519 | `WorksValue.Figure.STANDING_VARIABLE_KW` |  |
| 519 | `WorksValue.Figure.LIFE_SHARE` |  |
| 519 | `WorksValue.Figure.BASE_PRICE_PER_POINT` |  |
| 519 | `WorksValue.Figure.JOB_FILL` |  |
| 519 | `WorksValue.Figure.WORKS_ON_SITE` |  |
| 519 | `WorksValue.Figure.STANDING_PLANTS` |  |
| 519 | `WorksValue.Figure.STANDING_PAVINGS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 394 | `WorksValue.HELD` | `new ThreadLocal<>()` |  |
| 395 | `WorksValue.BARE` | `new ThreadLocal<>()` |  |
| 401 | `WorksValue.SCHEDULES` | `new java.util.concurrent.atomic.AtomicLong()` | Every schedule of the works on site built, held or bare: NewUnitCheck 13's count, never a time. |
| 450 | `WorksValue.LABOUR_COMPARED` | `new java.util.concurrent.atomic.AtomicLong(), LABOUR_DIFFERED = new java.util...` | Held labour figures read and compared while labourChecked was set, and those that differed from the bare figure. |
| 603 | `WorksValue.READING` | `new ThreadLocal<>()` |  |
| 608 | `WorksValue.QUOTES_READ` | `new java.util.concurrent.atomic.AtomicLong(), QUOTES_COMPARED = new java.util...` | Auctions, bidders, orders and figures read in readings (not those handed back held); those compared while sameForTest was set, and those that differed. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 129 | `private final Game game` |  |
| 130 | `private final java.util.Set<Integer> bought` |  |
| 131 | `private final LandManager.Use use` |  |
| 132 | `private double owned, slope, forest, allocated, works, runs` |  |
| 133 | `private double free, paid` |  |
| 371 | `private final Game game` |  |
| 372 | `private int depth` |  |
| 373 | `private java.util.List<Object> stamp` |  |
| 374 | `private Loads loads` |  |
| 376 | `long built` | Schedules built while it was open (NewUnitCheck 13: one with no change on site). |
| 378 | `long[] vacancy, vacancyAt` | The labour figures held while it is open (AP5): the vacancies with every input they were read from, and the stacks' posts. |
| 379 | `BuildingManager.HeldPosts posts` |  |
| 381 | `long vacanciesRead, postsRead` | Vacancies and posts read afresh while it was open (LabourCheck's and AutoBuildCheck's counts, never a time). |
| 448 | `static boolean labourChecked` | Set by a harness (AP5): every held labour figure is also read afresh and compared to the bit, and LABOUR_DIFFERED counts those that were not the same. |
| 523 | `private final Game game` |  |
| 524 | `private final Map<AuctionKey, Auction.Result> auctions` |  |
| 525 | `private final Map<BiddersKey, Auction.Bidders> bidders` |  |
| 526 | `private final Map<OrderKey, Game.BuildQuote> orders` |  |
| 527 | `private final Map<Figure, Double> figures` |  |
| 528 | `private final Map<Figure, Object> reads` |  |
| 529 | `private final Map<Double, Double> firm` |  |
| 530 | `private final Map<Object, BuildAdvice.Running> running` |  |
| 606 | `static java.util.function.BiPredicate<Object, Object> sameForTest` | Set by a harness (AP10): every quote handed back held is also read afresh and given to it with the held one. |
| 743 | `private final Game game` |  |
| 744 | `private final Map<BuildingsTemplate, PendingWork> generation` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 11 | 899 | **type** `public final class WorksValue` | A work's discounted cost and the output its service prevents losing (HW1). |
| 12 | 1 | `private WorksValue()` |  |
| 15 | 19 | **type** `public record Value(double capital, double land, double futureCapital, long futureUnits, double financing, ...` | Present values in local thousands; jobs and payroll are shown separately from their tax return. |
| 18 | 1 | `public double cost()` _(in WorksValue.Value)_ |  |
| 19 | 1 | `public double net()` _(in WorksValue.Value)_ |  |
| 21 | 1 | `public double perUsed()` _(in WorksValue.Value)_ | Informational cost per physical unit relieved; reserve-only work has no such denominator. |
| 22 | 11 | `public String words()` _(in WorksValue.Value)_ |  |
| 35 | 4 | `public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, BuildingsTemplate t, long count, doubl...` |  |
| 41 | 4 | `public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, NewUnit u, long count, double landLeft)` | ...for one new building already resolved (QN1): its own posts; the template it is of is what is ordered. |
| 47 | 4 | `public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, BuildingsTemplate t, long count, doubl...` | The same comparison after earlier cards have used some of the treasury. |
| 53 | 31 | `public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, NewUnit u, long count, double landLeft...` | ...for one new building already resolved (QN1). |
| 86 | 3 | `public static Value paving(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, long count, double landLeft)` | A paving is the whole replacement plan, including the ground freed and running-cost difference. |
| 90 | 14 | `public static Value paving(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, long count, double landLeft, doubl...` |  |
| 106 | 2 | **type** `private record Maintenance(BuildingsTemplate template, long count, double landLeft, double cashLeft, double...` | Later works are priced in the comparison and ordered by later monthly passes. |
| 109 | 2 | **type** `private record Relief(double used, double avoided, double futureCapital, long futureUnits, double futureMon...` |  |
| 112 | 1 | **type** `private record Financing(double monthlyCoupon, double issueCost, int months, double proceeds)` |  |
| 114 | 12 | `private static Financing financing(Game g, double gap)` |  |
| 128 | 76 | **type** `private static final class GroundPlan` | Whole parcels retain their unused ground, and the foreign vault pays only once across the sequence. |
| 135 | 13 | `GroundPlan(Game game, BuildingsTemplate template, double available)` _(in WorksValue.GroundPlan)_ |  |
| 150 | 17 | `private double room()` _(in WorksValue.GroundPlan)_ | The office's class and zone constraints on this projected pool, before reservations. |
| 168 | 35 | `double take(double area)` _(in WorksValue.GroundPlan)_ |  |
| 205 | 4 | `private static double annuity(double monthlyRate, double months)` |  |
| 211 | 4 | `public static double avoided(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, Map<BuildingsTemplate, Long> ord...` | Power at monthly resolution and other services at yearly midpoints, with the same real rate and long city trend. |
| 217 | 103 | `private static Relief relief(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, Map<BuildingsTemplate, Long> ord...` | Compare every plan to the same date, LIFE_MONTHS from now. |
| 322 | 6 | `public static double pendingPowerLoad(Game g, double months)` | Electrical draw of already ordered non-power works that their present queue opens by this date. |
| 329 | 3 | `private static Map<BuildingsTemplate, Long> pendingLoads(Game g)` |  |
| 334 | 13 | `private static Map<BuildingsTemplate, Long> pendingLoads(Game g, Map<BuildingsTemplate, Double> draws)` | ...each one's new unit's draw put in `draws` as it is read, when given (the held scope's, AP1). |
| 349 | 8 | `private static double pendingPowerLoad(Game g, Map<BuildingsTemplate, PendingWork> schedule, Map<BuildingsTemplate, Double> dra...` | The draw ahead on a schedule: each template's new unit's draw from `draws` when held (AP1), else read afresh. |

### HELD FOR ONE PASS (AP1, 2026-11-20) (lines 358-420)

| line | len | member | says |
|---:|---:|---|---|
| 370 | 20 | **type** `public static final class Scope implements AutoCloseable` | One open scope: the city it is for, how deep it is opened, the stamp its loads were built at, and the loads. |
| 383 | 1 | `private Scope(Game game)` _(in WorksValue.Scope)_ |  |
| 386 | 3 | `public void close()` _(in WorksValue.Scope)_ | Closes the outermost valuation scope: its loads and labour readings are no longer used. |
| 392 | 1 | **type** `private record Loads(Map<BuildingsTemplate, PendingWork> schedule, Map<BuildingsTemplate, Double> draws)` | The schedule of the non-power works on site and each one's new unit's draw, built together. |
| 398 | 1 | `static boolean bareReading()` | A harness's bare reading also bypasses sector groupings held outside a pass (AP6). |
| 407 | 10 | `public static Scope hold(Game g)` | Opens a scope for this city on this thread, closed by try-with-resources. |
| 419 | 1 | `static Scope open()` | The open scope on this thread, for tests; null when none is. |

### THE LABOUR FIGURES HELD FOR ONE PASS (AP5, 2026-11-26) (lines 421-494)

| line | len | member | says |
|---:|---:|---|---|
| 433 | 4 | `static Scope heldFor(PopulationManager people)` | The scope open on this thread for the city these people are, or null (AP5). |
| 439 | 4 | `static Scope heldFor(BuildingManager buildings)` | The scope open on this thread for the city these buildings are, or null (AP5). |
| 454 | 7 | `static long[] compared(long[] held, java.util.function.Supplier<long[]> bare)` | A held figure against the bare one, when a harness has asked (labourChecked); returns the held one. |
| 463 | 7 | `static long compared(long held, java.util.function.LongSupplier bare)` | ...one long. |
| 472 | 8 | `static double compared(double held, java.util.function.DoubleSupplier bare)` | ...one double, to the bit. |
| 482 | 12 | `static<T> T bareWhile(java.util.function.Supplier<T> reading)` | An original walk without held figures or groups (AP5/AP6); restores the scope and bare mode even on failure. |

### THE QUOTES HELD FOR ONE READING (AP10, 2026-12-01) (lines 495-909)

| line | len | member | says |
|---:|---:|---|---|
| 510 | 1 | **type** `private record AuctionKey(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, i...` | What an auction in one reading is told apart by: all else it reads is the city, which the reading does not change. |
| 513 | 1 | **type** `private record BiddersKey(int months, double face)` | What the bidders in one reading are told apart by: the months, and the face where they read it (a bank with no equity yet). |
| 516 | 1 | **type** `private record OrderKey(BuildingsTemplate template, long count)` | What an order's quote in one reading is told apart by. |
| 519 | 1 | **type** `enum Figure` | The figures of the whole city that every candidate of a reading asks for (from LIFE_SHARE on, THE DEAREST READS', AP12). |
| 522 | 80 | **type** `static final class Reading` | One reading's quotes, of one city and on one thread. |
| 532 | 1 | `private Reading(Game game)` _(in WorksValue.Reading)_ |  |
| 535 | 4 | `Auction.Result auction(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, int firstCallAhead, java...` _(in WorksValue.Reading)_ | The auction of this paper: the one this reading ran, or `bare` run now and held. |
| 541 | 3 | `Auction.Bidders bidders(int months, double face, java.util.function.Supplier<Auction.Bidders> bare)` _(in WorksValue.Reading)_ | The bidders for paper of these months: the ones this reading read, or `bare` read now and held. |
| 549 | 3 | `Game.BuildQuote order(BuildingsTemplate t, long count, java.util.function.Supplier<Game.BuildQuote> bare)` _(in WorksValue.Reading)_ | The quote of an order: the one this reading priced, or `bare` priced now and held; `bare` alone inside a pricing that reads every template as it stands, whose fitout is not the order's. |
| 554 | 3 | `double figure(Figure what, java.util.function.DoubleSupplier bare)` _(in WorksValue.Reading)_ | A figure of the whole city: the one this reading found, or `bare` found now and held. |
| 567 | 3 | `double[] jobFill(java.util.function.Supplier<double[]> bare)` _(in WorksValue.Reading)_ | The job fill rates: the ones this reading found, or `bare` found now and held. |
| 572 | 4 | `<T> T read(Figure what, java.util.function.Supplier<T> bare)` _(in WorksValue.Reading)_ | What stands of one kind in the city (the plants, the gravel roads), in its own order: found now by `bare` and held. |
| 578 | 3 | `double firm(double share, java.util.function.DoubleSupplier bare)` _(in WorksValue.Reading)_ | The standing plants' firm supply, kW, with this share of the city's energy from the variable rows (BuildAdvice.credit()). |
| 583 | 3 | `BuildAdvice.Running running(NewUnit u, java.util.function.Supplier<BuildAdvice.Running> bare)` _(in WorksValue.Reading)_ | What one building costs to run before the traffic's wear: told apart by its own unit where it carries a recipe of its own, else by its template. |
| 587 | 14 | `private static<K, V> V once(Map<K, V> held, K key, java.util.function.Supplier<V> bare)` _(in WorksValue.Reading)_ |  |
| 615 | 10 | `static<T> T quotesHeldWhile(Game g, java.util.function.Supplier<T> reading)` | Runs a reading of the city that changes nothing in it (BuildAdvice.suggestFor()) with its quotes held to its end. |
| 627 | 4 | `static Reading readingOf(Game g)` | The reading of this city under way on this thread (quotesHeldWhile()); null outside one and in a bare reading. |
| 633 | 4 | `static Reading readingOf(BuildingManager buildings)` | The reading under way on this thread for the city these buildings are, or null (AP12). |
| 639 | 4 | `static Reading readingOf(PopulationManager people)` | ...for the city these people are. |
| 649 | 8 | `private static Loads held(Game g)` | The held loads for this city: the reading's under way, which reads the stamp once (AP12), or the open scope's, rebuilt when the site's stamp has moved; null when neither is open, or inside a pricing that reads every t... |
| 659 | 13 | `private static Loads scoped(Game g)` | The open scope's loads for this city, rebuilt when the site's stamp has moved; null when no scope for it is open. |
| 674 | 6 | `private static Loads loadsNow(Game g)` | The schedule of the non-power works on site and their draws, built now. |
| 682 | 4 | `private static Map<BuildingsTemplate, PendingWork> loadSchedule(Game g)` | The schedule of the non-power works on site, as it stands: built afresh, outside a scope. |
| 687 | 1 | **type** `private record PendingWork(long units, double first, double interval, boolean nonlinear)` |  |
| 690 | 14 | `private static Map<BuildingsTemplate, PendingWork> completionSchedule(Game g, Map<BuildingsTemplate, Long> site)` | The same queue-aware unit quotes the automatic completion deadline reads. |
| 706 | 4 | `public static Map<BuildingsTemplate, Long> openBy(Game g, Map<BuildingsTemplate, Long> site, double months)` | The units of a site its queue opens by `months` from now (PW3, PW1-P's second gap: the power planner's reserve test counts a plant from its opening, not from its order). |
| 720 | 20 | `public static Map<BuildingsTemplate, Long> openByAfter(Game g, Map<BuildingsTemplate, Long> site, double months, BuildingsTempl...` | ...with one more order on the same crews (PW9-G): the units of a site its queue opens by `months` from now once `count` of `additional`, `points` of work, shares the builders (BuildingManager.siteUnitMonthsAfter()); w... |
| 742 | 18 | **type** `static final class PowerDates` | Read-only generation schedule and native monthly planning dates; pending loads retain their existing held reader. |
| 745 | 4 | `PowerDates(Game game, Map<BuildingsTemplate, Long> site)` _(in WorksValue.PowerDates)_ |  |
| 750 | 3 | `Map<BuildingsTemplate, Long> openBy(double months)` _(in WorksValue.PowerDates)_ |  |
| 755 | 1 | `int nextPeak(double from)` _(in WorksValue.PowerDates)_ | The next native highest-load calendar month at or after this monthly commissioning. |
| 758 | 1 | `java.util.SortedSet<Double> frontier(double from)` _(in WorksValue.PowerDates)_ | Construction runs before dispatch: both generation and new load use the same completed whole month. |
| 762 | 8 | `static int nextPeak(Game game, double from)` | The next native highest-load calendar month at or after a commissioning `from` months on (PowerDates; the wires' law reads the plan's frontier so, PW9-G). |
| 772 | 6 | `static java.util.SortedSet<Double> frontier(Game game, double from)` | The whole months from a commissioning `from` months on to its next peak: the power plan's dated requirements (PowerDates). |
| 780 | 6 | `private static Map<BuildingsTemplate, Long> completedAt(Game g, Map<BuildingsTemplate, PendingWork> schedule, double months)` | Quote-completed units at this date. |
| 788 | 27 | `private static Map<BuildingsTemplate, Long> completedAt(Game g, Map<BuildingsTemplate, PendingWork> schedule, double months, ja...` | ...a searched site's units (a rushed one's, or one in part abroad) each opening at `quote`, as openByAfter() reads it. |
| 816 | 3 | `static double cover(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> added, BuildAdvice.Ahead at)` |  |
| 820 | 3 | `private static double cover(double[] sd)` |  |
| 824 | 10 | `private static Map<Sector, double[]> traffic(Game g, BuildAdvice.Measure m)` |  |
| 836 | 11 | `static double shortageLoss(Game g, BuildAdvice.Measure m)` | The current monthly output loss that a fully serving available work could relieve. |
| 849 | 60 | `static double outputRestored(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> before, Map<BuildingsTemplate, Long> a...` | Only effects that the simulation actually charges: utility rationing, traffic and absence. |

