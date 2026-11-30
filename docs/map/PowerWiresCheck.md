# PowerWiresCheck.java - 1,867 lines · 95 methods · 33 constants · harnesses

`ham/citybuildersim/PowerWiresCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The wires are ordered with the power, and the grid is planned at its date and latitude (batch PW9-G).
> 
> WHY. REV-PW9 P1-b: 0.9.218's modern-equipment city ordered a 21 MW Diesel and 9 Small Steam Stations at pre134-135 behind 15 MW of
> wires, its Substation held 13 passes by the High school's protected completion; PW9's round 2 had 31 stations behind the founding 10 MW,
> and 12.61 GWh of its months unserved. The dispatch caps every half-block at what the wires carry, so generation past them is capital
> that never flows. Each of these fails on the model before PW9-G.
> 
> WHAT THIS HAS TO PROVE.
> 
>   1. THE CONDITION AND ITS REAL EFFECT. A town on the founding wires, its load's peak past them, plants standing with firm supply well
>      past it: a native month serves no half-block more than the wires carry, leaves load unserved, generates no more than the wires let
>      through, and serves what it asked less what it left. No law here: it is the physics the law answers to.
> 
>   2. THE WIRES ORDERED WITH THE POWER. Ample builders, nothing protected, the automatic builder on: the plants short at the next
>      plant's opening and the wires short of the load there though they carry today's. In one pass the wires are ordered before the plant,
>      and carry the load at its date; the months that follow, until every order has opened, are never wire-bound. The same town built
>      afresh and run the same months with the law off (AutoBuilder.wiresOffForTest, 0.9.218's builder) is wire-bound in some month, and
>      the law serves of the load asked no less than it does.
> 
>   3. THE WIRES HELD BY A PROTECTED SCHOOL'S DEADLINE. Where a service lacking now has its first completion quoted and the builders are
>      tight, the wires are held by it (the protected law stands) and the plants are cut to the share the wires carry, or held whole where
>      they already reach it; and while the service goes up the grid is ordered only in a month it is lacked now (the crew guard's exemption).
>      Against the same town with the law off, the cut orders fewer plant units, leaves no more months unserved with the plants short, and
>      serves of the load asked at least what the plants it cut would have (less a part in a thousand). (a) is cut to the count the harness's own frontier
>      allows (every month from the order's opening to its date); (b)'s wire-bound months are the town's own, law on or off: its standing plants offer more than
>      the carry before any order, the same months are wire-bound in both runs and the law leaves no more unserved in them, and the grid is ordered in the
>      first month it is lacked now, every due the law keeps recorded for a plant it placed.
> 
>   4. WHAT THE LAW LEAVES ALONE. (a) Wires that carry the load at the plant's date: the order is not cut and no wires are ordered. (b) An
>      order the plants on site already serve the load for (the spread's wind, for the fuel it saves) behind wires short at its date: placed
>      whole, not cut.
> 
>   5. THE GRID'S PEAK AT ITS DATE AND LATITUDE. Now it is the native dispatch's own month at the city's latitude; ahead it is the highest
>      month of that season over the months the order serves, from its opening to its horizon, at most a year of them.
> 
>   6. THE ALLOWANCE IS A SEARCH. The rule that sizes an order (its months, each with the wires that open by then) allows a count only if it allows
>      every smaller one, since the builder finds the count by halving.
> 
>   7. A FUNDED ASK IS PLACED THROUGH THE WIRES TOO (REV-PW9-G 1). The ask for a plant whose bond has raised its cost, reopened by the pass: the wires
>      short of it are ordered first (the grid's step runs before the plant is placed), the plant is placed cut to the count the wires allow, or held
>      with the ask's own line, the ask still open and what it raised unchanged.
> 
>   8. THE FRONTIER (REV-PW9-G 2). A plant that opens months before its date, and a grid unit on site that opens between the two: the wires carry
>      the load at the date and not in the months before, so the order is cut to the count the harness's own frontier allows, read from each
>      count's own commissioning with no window before the date (REV-PW9-G's second look: one that began 11 months before it passed 2 of 7 here),
>      and no month from the plant's opening to the wires' is wire-bound.
>      (b) THE COUNT A LATER CUT LEAVES. In four towns the counts the frontier allows run in one piece from one unit, so a count the money, the
>      builders or the payback leave is one it allows whenever it allows the plant; and with cash for two units of a card that opens before its
>      date less 11 months, the plant is ordered no more than its wires allow from the commissioning of the count ordered.
> 
>   9. THE PROMISE (REV-PW9-G 3 and its second look). A plant placed relying on grid units on site records the carry it relies on by each month (the
>      units the queue reads open with it, no more than the load nor the plants' share of it); while that stands an order of power's own that
>      would leave a carry short by its month is held by the builders, the carry stands by each month, a promise goes once its month passes, a save
>      keeps it, and the town's other works are never held for it but move it with the wires. (b) A plant relying on two units by a month: power's
>      next order, which would put the second past it with the first on time, is cut to the most that keeps both. (c) A promise the standing wires
>      carry already keeps nothing, and power's order that slows the next unit on site is placed.
> 
>  10. A RUSHED GRID SITE (REV-PW9-G 4). Units on a rushed site, and a plant's points on the same crews: the units the wires are credited by a date
>      are no more than open by it.
> 
> ... (9 more lines in the source)

**Uses:** [BuildAdvice](BuildAdvice.md) (131), [AutoBuilder](AutoBuilder.md) (96), [Game](Game.md) (80), [BuildingsTemplate](BuildingsTemplate.md) (45), [Substations](Substations.md) (34), [BuildingManager](BuildingManager.md) (21), [PowerDispatch](PowerDispatch.md) (14), [UtilitiesHandler](UtilitiesHandler.md) (12), [WorksValue](WorksValue.md) (11), [ConstructionControl](ConstructionControl.md) (6), [CityCalendar](CityCalendar.md) (4), [PriceLevel](PriceLevel.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [BuildingType](BuildingType.md) (2), [WorksFinanceCheck](WorksFinanceCheck.md) (2), [MoneyAudit](MoneyAudit.md) (2), [GameFiles](GameFiles.md) (1), [TempDirs](TempDirs.md) (1), [EssentialWorksCheck](EssentialWorksCheck.md) (1), [BusinessInvestment](BusinessInvestment.md) (1), [CareType](CareType.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 84 | `PowerWiresCheck.OUT` | `System.out, QUIET = new PrintStream(OutputStream.nullOutputStream())` |  |
| 90 | `PowerWiresCheck.GRID` | `BuildAdvice.Measure.of(BuildAdvice.Kind.GRID), POWER = BuildAdvice.Measure.of...` |  |
| 93 | `PowerWiresCheck.DIESEL` | `"Diesel Station"` | The one plant the fixtures' city knows: 19 MW firm in one unit, small enough to be ordered a unit at a time. |
| 96 | `PowerWiresCheck.OVER_CARRY` | `1.4, PLANTS_OVER = 2` | Section 1: the town's peak is this many times the founding wires'; its plants' firm supply this many times the peak. |
| 99 | `PowerWiresCheck.UNDER_CARRY` | `.85` | Section 2: the town's peak today is this share of the founding wires' carry, so the wires carry it now and not the peak a plant's opening brings. |
| 102 | `PowerWiresCheck.HELD_LOAD` | `.95` | Section 3: the town's peak today as a share of the carry of the founding wires and a distribution unit. |
| 105 | `PowerWiresCheck.HELD_MONTHS` | `16` | Section 3: the native months run after the pass: the school's promised thirteen and three more. |
| 108 | `PowerWiresCheck.LEAST_MONTHS` | `15, MOST_MONTHS = 70` | Section 2: the native months run at least this many (a year and a quarter, so that the highest season comes round), at most MOST_MONTHS. |
| 111 | `PowerWiresCheck.AUDIT` | `new ArrayList<>()` | Every month's money audit residual, sections 2 and 3's, for section 6. |
| 431 | `PowerWiresCheck.YEAR_AFTER` | `13` | The months a run goes on after every order has opened (a year and a month, so that the highest season comes round with them all standing). |
| 505 | `PowerWiresCheck.Delivery.SERVED_NEAR` | `1e-4` | How near two towns' kWh served in a month are to be the same kWh: to a ten-thousandth. |
| 663 | `PowerWiresCheck.CARE` | `BuildAdvice.Measure.care(CareType.GENERAL)` | The service whose first completion the fixtures protect: General care's Community Health Centres. |
| 666 | `PowerWiresCheck.STEAM` | `"Small Steam Station"` | The one plant section 3 knows: a unit a twentieth of a Diesel Station's, so that an order of several is cut to fewer. |
| 907 | `PowerWiresCheck.WIND` | `"Wind Farm"` | The one plant section 4 (b)'s spread orders: a farm that displaces the diesels' fuel. |
| 910 | `PowerWiresCheck.SPREAD_UNITS` | `2` | Section 4 (b): the distribution units that stand, so that the wires carry more than the founding grid's plant and the diesels run past it. |
| 959 | `PowerWiresCheck.SEASON_DRAW` | `.5` | Section 5: the town's draw as a share of the founding wires', the ahead windows' months, and their growth and slack. |
| 960 | `PowerWiresCheck.WINDOWS` | `{ 3, 8, 14, 20, 30, 45 }` |  |
| 961 | `PowerWiresCheck.WINDOW_K` | `1.07, WINDOW_SLACK =.1` |  |
| 1139 | `PowerWiresCheck.FRONTIER_UNITS` | `2, PROMISE_UNITS = 3` | Sections 8, 9: the distribution units ordered before the pass (8: so many that the first of them opens after the plant; 9: few, so that it opens before). |
| 1173 | `PowerWiresCheck.FRONTIER_MONTHS` | `36` | Section 8: the months run, the law on and off. |
| 1229 | `PowerWiresCheck.CASH_DRAW` | `.97` | Section 8 (b): the town's peak today, as a share of the founding wires' carry: high, so that the plant's months start soon after it is ordered. |
| 1232 | `PowerWiresCheck.CASH_UNITS` | `2` | Section 8 (b): the plant units the money pays for, fewer than the card, so that they open sooner. |
| 1314 | `PowerWiresCheck.CARRY_MOST` | `600` | The months a promise's reading runs to at most. |
| 1374 | `PowerWiresCheck.PROMISE_WORDS` | `"waits to preserve the opening of the wires Power's plants were ordered with"` |  |
| 1470 | `PowerWiresCheck.TWO_CREWS` | `{ 3, 2, 2.5, 1.5 }` | Section 9 (b): the builders' output, as multiples of the town's, tried in turn for wires whose second unit opens about as the plant does. |
| 1473 | `PowerWiresCheck.TWO_GRID_UNITS` | `5` | Section 9 (b): the distribution units on order, more than section 9's, so that the wires leave room for power's later orders past the plant's. |
| 1598 | `PowerWiresCheck.HOME` | `"House"` | Section 9's second town: the homes going up by hand on the same crews before the pass, as many as leave the wires read carrying the promise by its month (each a few points: the finest load the crews take). |
| 1675 | `PowerWiresCheck.RUSHED_UNITS` | `3, RUSHED_PLANTS = 100` | Section 10: the units on the rushed site, the plants whose points share its crews (the chosen count, and those the search tried), and the months run counting the grid's units. |
| 1676 | `PowerWiresCheck.RUSHED_SEARCH` | `{ RUSHED_PLANTS }` |  |
| 1679 | `PowerWiresCheck.GRID_MONTHS` | `70` | Sections 10, 11: the months run counting the grid's units standing. |
| 1751 | `PowerWiresCheck.ABROAD_UNITS` | `3` | Section 11: the units on the site handed abroad, and the months the foreign crews take on the first of them. |
| 1752 | `PowerWiresCheck.ABROAD_FIRST_MONTHS` | `30` |  |
| 1805 | `PowerWiresCheck.CANCELLED_UNITS` | `3` | Section 12: the units on the site that is cancelled. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 83 | `static int fails` |  |
| 303 | `final Game g` |  |
| 304 | `final BuildAdvice.Suggestion card` |  |
| 305 | `final BuildAdvice.Ahead p` |  |
| 306 | `final boolean window` |  |
| 307 | `final Map<BuildingsTemplate, Long> plants, grid` |  |
| 435 | `int months, wireBound, gridWhileHeld, firstGrid` |  |
| 437 | `final List<String> dues` | The dues the law recorded, month by month as "month: due". |
| 442 | `final String law` |  |
| 443 | `long plantUnits` |  |
| 444 | `double plantSpend, plantPoints, asked, served` |  |
| 445 | `int months, wireBound, plantBound` |  |
| 446 | `final StringBuilder gridOpened` |  |
| 448 | `final List<String> trace` | Month by month: plants standing, plants on site, offered kW, carry kW, peak kW, unserved kWh, and what bound the month. |
| 450 | `final List<Long> standing` | Month by month: the plants standing, the grid's units standing and the kWh served, for comparing one run with another. |
| 451 | `final List<Double> servedBy` |  |
| 453 | `final List<Double> careDone` | Month by month: the care centres' construction points done (the protected site the plants share the crews with), whether the plants bound the month, and the plants' offered kW. |
| 454 | `final List<Boolean> plantBoundBy` |  |
| 456 | `final List<Double> unservedBy` | Month by month: the kWh unserved, and the grid's peak as the month was entered (the draw the month's season asks of the wires). |
| 458 | `double peakNow` | The peak of the month about to run, set by run() before it. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 82 | 1786 | **type** `public final class PowerWiresCheck` | The wires are ordered with the power, and the grid is planned at its date and latitude (batch PW9-G). |
| 86 | 1 | `static void check(String label, boolean ok)` |  |
| 87 | 1 | `static boolean near(double a, double b, double relative)` |  |
| 88 | 1 | `static void quietly(Runnable work)` |  |
| 115 | 5 | `static BuildingsTemplate named(Game g, String name)` | ------------------------------------------------------------------------------------------------------------------ fixtures |
| 125 | 13 | `static Game city(String label, long crews)` | A founded city with cash and ground to spare, the founding 10 MW its wires and nothing built of the grid or the power; the Diesel Station the one plant known, and builders of `crews` output (Construction Depots stood ... |
| 143 | 16 | `static Game town(String label, String...menu)` | A founded town (WorksFinanceCheck.reserveTown(): its people, its works, every essential service served, a flat history) with its Coal Power Plant retired, so that its plants are the founding grid's 10 MW alone, and th... |
| 161 | 8 | `static String describe(Game g)` | What the fixture's town is, for the log: people, draw, wires, plants, the plants' staffing and the builders. |
| 171 | 1 | `static double[] wires(Game g)` | The grid's pair at today's demand: the wires' carry and the peak asked of them. |
| 174 | 1 | `static double[] plants(Game g)` | The plants' pair at today's demand. |
| 177 | 14 | `static void drawPast(Game g, double kw)` | The town's water works, a municipal building that stands whatever the businesses do and draws power by its template: stock added until the grid's peak is over `kw`. |
| 193 | 14 | `static void drawTo(Game g, double kw)` | The town's water works stood as far as the grid's peak stays at or under `kw` (drawPast()'s whole works, one fewer than it): at most that. |
| 209 | 10 | `static void plantsTo(Game g, double kw, String plant)` | Units of a plant stood until the plants' firm supply is `kw`. |
| 221 | 5 | `static int lowestMonth()` | The calendar month (1-12) whose season is the year's lowest on the north's calendar: a plant ordered in it opens into a higher one. |
| 228 | 3 | `static void advanceTo(Game g, int monthOfYear)` | The months run, quietly, until the calendar stands at `monthOfYear`. |
| 233 | 3 | `static BuildAdvice.Suggestion powerCard(Game g)` | The power suggestion as the automatic builder's pass asks it: the city's cash and ground, its slack, every plant it knows. |
| 238 | 1 | `static BuildAdvice.Ahead loadAt(BuildAdvice.Ahead p)` | What the wires are asked at a power order's own date and demand: its months, growth and slack, the grid reading no power factor. |
| 241 | 1 | `static double wiresShare(Game g, BuildAdvice.Ahead p)` | The wires' served share at a date, the grid's own units on site counted. |
| 244 | 3 | `static double plantsShare(Game g, BuildAdvice.Ahead p)` | The plants' served share at the order's own date, the plants on site counted from their own openings. |
| 249 | 8 | `static double windowSeason(Game g, double months, double lat)` | The highest season of the native dispatch over the months an order serves: from its opening to its horizon, at most a year of them; the harness's own oracle. |
| 259 | 6 | `static double offered(Game g)` | What the plants offered the month last struck, kW: every dispatch row's offer. |
| 267 | 4 | `static boolean wireBound(Game g)` | Whether the month last struck left load unserved while the plants offered more than the wires carry. |
| 273 | 6 | `static void months(Game g, int n)` | `n` native months run, quietly, each month's money audit kept for section 13. |
| 281 | 5 | `static Map<BuildingsTemplate, Long> building(Game g, BuildAdvice.Measure m, boolean counted)` | A measure's sites on order less those the player is cancelling (the harness's own reading: the law reads no carry from a cancelled site, REV-PW9-G 7); `counted`, all of them. |
| 288 | 5 | `static double orderPoints(Game g, BuildingsTemplate t, long count)` | What `count` of `t` puts on the crews: its buildings at the points their equipment takes and its works (AutoBuilder.orderPoints() is private: its three lines). |
| 302 | 83 | **type** `static final class Frontier` | The law's rule read again by the harness (REV-PW9-G 2) from the model's own parts, for a power suggestion: a count's months run from the whole month its quote opens it by (AutoBuilder.wait()), however long before its ... |
| 309 | 8 | `Frontier(Game g, BuildAdvice.Suggestion card, boolean window, boolean cancelled)` _(in PowerWiresCheck.Frontier)_ |  |
| 319 | 8 | `List<Double> dates(long n)` _(in PowerWiresCheck.Frontier)_ | The months n of the plant stand to its date. |
| 328 | 1 | `BuildAdvice.Ahead power(double d)` _(in PowerWiresCheck.Frontier)_ |  |
| 330 | 1 | `BuildAdvice.Ahead load(double d)` _(in PowerWiresCheck.Frontier)_ |  |
| 332 | 1 | `Map<BuildingsTemplate, Long> plantsAt(double d)` _(in PowerWiresCheck.Frontier)_ |  |
| 334 | 1 | `boolean exempt(double d)` _(in PowerWiresCheck.Frontier)_ |  |
| 337 | 3 | `double[] pair(Map<BuildingsTemplate, Long> open, double d)` _(in PowerWiresCheck.Frontier)_ | The wires' carry and the load asked of them at month d, kW, with `open` of the grid's units on site open: at the date the grid's plan, before it the month's own season. |
| 342 | 4 | `double carried(Map<BuildingsTemplate, Long> open, double d)` _(in PowerWiresCheck.Frontier)_ | The wires' served share at month d with `open` of the grid's units on site open. |
| 348 | 1 | `Map<BuildingsTemplate, Long> openWith(long m, double d)` _(in PowerWiresCheck.Frontier)_ | The grid's units on site open by month d with m of the plant on the crews. |
| 351 | 1 | `double wires(long m, double d)` _(in PowerWiresCheck.Frontier)_ | ...with m of the plant on the crews (none: the queue as it stands). |
| 353 | 8 | `boolean allows(long m)` _(in PowerWiresCheck.Frontier)_ |  |
| 363 | 1 | `long least()` _(in PowerWiresCheck.Frontier)_ | The most units allowed, each smaller count allowed too. |
| 370 | 14 | `java.util.TreeMap<Double, Double> relied(long n)` _(in PowerWiresCheck.Frontier)_ | What n of the plant relies on the wires on site for (the law's promise, REV-PW9-G 3 and its second look), months from now: each month it stands not exempt and the standing wires short, the carry the units open by then... |
| 387 | 1 | `static long frontierLeast(Game g, BuildAdvice.Suggestion card)` | The harness's own frontier count of a power suggestion: the most units whose every month, from its opening to its date, the wires allow (the model's count, Frontier.least()). |
| 390 | 5 | `static int openMonth(Game g, Map<BuildingsTemplate, Long> site, long unit, BuildingsTemplate plant, long count, int most)` | The month the n-th of a measure's units on order opens by, counted from now (0 for none within `most` months): by WorksValue.openByAfter() with the plant's points. |
| 398 | 29 | `static void physics()` | ------------------------------------------------------------------------------------------------------------------ 1 |
| 434 | 5 | **type** `static final class Run` | What a run of native months found. |
| 441 | 90 | **type** `static final class Delivery` | What a run delivered, the law on or off: the plants the builder ordered and what they cost, the months the grid failed and how, the load asked and served. |
| 460 | 1 | `Delivery(String law)` _(in PowerWiresCheck.Delivery)_ |  |
| 463 | 3 | `void passed(AutoBuilder auto)` _(in PowerWiresCheck.Delivery)_ | The plant units the builder's last pass ordered, and their cost. |
| 468 | 5 | `void passed(Game g)` _(in PowerWiresCheck.Delivery)_ | ...and the construction points those units put on the crews (the units' own: the preparation and works a site may owe are not counted). |
| 475 | 25 | `void struck(Game g)` _(in PowerWiresCheck.Delivery)_ | What the month last struck asked and served, and whether the wires or the plants bound it (unserved while the plants offered no more than the carry). |
| 508 | 6 | `double servedApart(Delivery o)` _(in PowerWiresCheck.Delivery)_ | The most, of any month, this run's kWh served and `o`'s lie apart, as a share of them. |
| 516 | 6 | `int firstDifference(Delivery o)` _(in PowerWiresCheck.Delivery)_ | The first month (counted from 1) in which this run's plants standing, grid standing or kWh served differ from `o`'s, or 0 where they are the same in every month of both. |
| 524 | 1 | `double share()` _(in PowerWiresCheck.Delivery)_ | Served over asked across the run: 1 where nothing was asked. |
| 526 | 4 | `void print()` _(in PowerWiresCheck.Delivery)_ |  |
| 533 | 4 | `static long gridUnits(Game g)` | The grid units standing: Substations and distribution units. |
| 544 | 42 | `static Run run(Game g, BuildAdvice.Measure care, int most, Delivery d, boolean exact)` | Native months, one at a time and the automatic builder on, until every order of the grid, the power and `care` (null for none) has opened and YEAR_AFTER months more have run, at most `most`; or, `exact`, `most` months... |
| 588 | 7 | `static Game orderTown(String label)` | Section 2's town, built afresh: the builders ample, nothing protected, the automatic builder on at slack 0, the draw UNDER_CARRY of the founding wires in the year's lowest month. |
| 596 | 63 | `static void ordered()` |  |
| 672 | 17 | `static Game schoolTown(String label)` | 3's town: section 2's, the Small Steam Station the plant known, with General care lacking now, its Community Health Centres going up on the builders the town has and their first completion saved (PowerPlanCheck's care... |
| 691 | 8 | `static boolean delays(Game g, BuildingsTemplate t, long count)` | Whether `count` of the order would put the protected centres' first completion past its quote (AutoBuilder.pendingDelay(), read from outside). |
| 705 | 16 | `static Game heldTown(boolean cut)` | 3's town, built afresh: the school's town in the year's lowest month with a distribution unit standing and the draw HELD_LOAD of the carry (the wires carry today's peak, and not the highest season's), the automatic bu... |
| 723 | 10 | `static String sites(Game g)` | The two sites a plant order crowds, for the log: the care centres and the grid's units, each as standing, on site and points done of points on site. |
| 738 | 130 | `static void held(boolean cut)` | 3 (a) and (b): the plants short of the wires' share (a) or already at it and short of the reserve (b), and the wires' units held by the school's deadline; then the same town with the law off, and what each delivered. |
| 871 | 34 | `static void leftAlone()` | ------------------------------------------------------------------------------------------------------------------ 4 |
| 917 | 38 | `static void spreadLeftAlone()` | 4 (b): the town of section 1 (the founding wires short of its peak, Diesel Stations standing well past it) knowing the Wind Farm too, so that the plants on site serve the load at the farm's opening and the one order t... |
| 963 | 44 | `static void season()` |  |
| 1011 | 5 | `static long plantsStanding(Game g)` | The power plants standing, for the runs' months. |
| 1018 | 6 | `static String said(AutoBuilder auto)` | The steps of the last pass that are the grid's or the power's, for the log: measure, ordered of wanted, and what cut them. |
| 1025 | 17 | `static void searched()` |  |
| 1046 | 13 | `static AutoBuilder.OpenAsk fundedAsk(Game g, BuildAdvice.Suggestion card)` | The ask for a plant, open and funded: its bond has raised the order's cost and a tenth more (AskProceedsCheck's ask()), opened six months ago. |
| 1061 | 9 | `static void open(Game g, AutoBuilder.OpenAsk ask)` | The ask open on the city's books, the pass its next one. |
| 1072 | 8 | `static int stepOf(AutoBuilder auto, BuildAdvice.Measure m, boolean ordering)` | The index of the first step of the last pass that is `m`'s (and ordered some, if `ordering`); -1 for none. |
| 1081 | 54 | `static void reoffered()` |  |
| 1145 | 1 | `static Game wiresTown(String label, long units)` | The town of sections 8 and 9: the Small Steam Station the one plant known, the founding wires with a peak that passes them at the year's high season, `units` distribution units ordered through the game's own build pat... |
| 1148 | 11 | `static Game wiresTown(String label, long units, double share)` | wiresTown() with the town's peak today at `share` of the founding wires' carry. |
| 1161 | 10 | `static double idleBefore(Delivery d, long plants0, long grid0, double carry, int[] bounds)` | The months from the plants' opening (the first run month with more plants standing than at the start) to the wires' (the first with more grid units), and the kW-months the plants offered past the carry in them. |
| 1175 | 52 | `static void frontier()` |  |
| 1242 | 49 | `static void frontierCut()` | 8 (b): the count a later cut leaves, read from its own commissioning. |
| 1295 | 9 | `static double carryWith(Game g, Map<BuildingsTemplate, Long> open)` | The grid's carry, kW, with `open` of its units on site open as well as those standing: the founding wires and the units (Substations.carryKw(), the harness's own count). |
| 1306 | 1 | `static double nextUnitKw(Game g)` | The carry one more distribution unit than stands would give: the wires' next unit. |
| 1309 | 3 | `static double carryBy(Game g, double months, BuildingsTemplate t, long n)` | The grid's carry `months` from now: its units on site open by then as the frontier reads them (WorksValue.openByAfter()), with `n` of `t` on the crews (none: t null). |
| 1317 | 5 | `static int monthsToCarry(Game g, double kw, BuildingsTemplate t, long n)` | The first whole month from now by which the grid carries `kw` (carryBy()), read month by month; -1 for none within CARRY_MOST. |
| 1327 | 12 | `static boolean breaks(Game g, BuildingsTemplate t, long n)` | Whether the guard holds `n` of `t` for the promises the builder keeps (AutoBuilder.wiresDelayed(), read from outside): a carry the queue reads by its month that the order would leave short, or one read short already t... |
| 1341 | 5 | `static boolean anyLate(Game g)` | Whether the queue reads some promise's carry short by its month, no order of the plant's on the crews. |
| 1352 | 7 | `static java.util.TreeMap<Double, Double> kept(Game g, int month0, java.util.TreeMap<Double, Double> relied)` | What the builder should keep for a plant just placed in a town that kept nothing before, relying on `relied` (Frontier.relied(), months from `month0`): each month absolute where the queue, the plant now on the crews, ... |
| 1361 | 5 | `static boolean same(Map<Double, Double> a, Map<Double, Double> b)` | Whether two promise maps hold the same months with the same carry (to a watt). |
| 1368 | 5 | `static String promised(Map<Double, Double> m)` | A promise map for the log: month and MW. |
| 1380 | 37 | `static void heavyHeld(Game g, String what, boolean counter)` | While a promise stands, the town's draw grows until the pass would place an order the wires allow that the guard holds (breaks(): one unit of it leaves a promised carry short by its month); then the pass holds it. |
| 1418 | 50 | `static void promise()` |  |
| 1481 | 5 | `static void twoUnits()` | 9 (b): the carry relied on, not the first unit. |
| 1488 | 62 | `static boolean twoUnitsWith(double crews)` | One try of 9 (b) at `crews` times the town's builders: false where the fixture does not arise there (said why), true once its assertions ran. |
| 1556 | 40 | `static void discharged()` | 9 (c): a promise kept is discharged. |
| 1608 | 63 | `static void overtaken()` | 9's second town: section 9's, its plant placed and its promise recorded; then its power served now (plants stood), its General care stood at the line now in its least unit (the one offered for it), the reserve raised ... |
| 1682 | 9 | `static long[] gridOpened(Game g, int most)` | The grid units open by each month 0..most of `most` months from now: the game's own count, every month's. |
| 1693 | 4 | `static int monthOf(long[] byMonth, int k)` | The first month by which `k` units are counted open in a by-month count, 0 for never within it. |
| 1698 | 4 | `static void rushed()` |  |
| 1703 | 44 | `static void rushed(long plants, boolean asserted)` |  |
| 1754 | 47 | `static void abroad()` |  |
| 1807 | 28 | `static void cancelled()` |  |
| 1838 | 6 | `static void money()` | ------------------------------------------------------------------------------------------------------------------ 13 |
| 1847 | 20 | `public static void main(String[] args)` |  |

