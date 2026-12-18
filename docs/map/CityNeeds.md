# CityNeeds.java - 1,682 lines · 86 methods · 35 constants · model

`ham/citybuildersim/CityNeeds.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> NEEDS YOU, measured: everything with a lever, each against its own line, in
> the order a city is built - the list the left panel's Summary prints, the
> header's "Needs you" chip counts, and the Build tab's overview and its
> suggestions read (0.7.24).
> 
> WHY. The list was measured inside the interface (SummaryScreen.watchAll(),
> since 2026-09-14), and 0.7.24's Build overview needed the same verdicts -
> which need in a category is worst, and how bad - for its rings and for
> the orders it suggests (BuildAdvice). A second copy of the thresholds in
> the Build tab would have been a second scoring, and the two would have
> disagreed the first time either was tuned; a scoring the interface alone
> can run is one no harness can hold. So the measuring moved here, verbatim
> - every line, every threshold, every reading and the order they are read
> in - and the panel maps each need to the screen that answers it (its Go).
> The interface's words for a figure (people, money, a wait) are passed in
> as Words, so the readings on the panel are the ones it printed before;
> PLAIN is the same shapes without the toolkit, for a harness.
> 
> One row is new: FALLS DUE, the bottom strip's red maturity, which left the
> frame in 0.7.24 (see fallsDue()). Since 0.7.45 another: PRICES, whether the
> city still believes the central bank (prices()).
> 
> Since 0.7.41 the rows that are a supply against a demand - power, water,
> the road, care and the basic ladder - read what they serve (a school above
> the ladder still reads its seats and, since 0.7.51, who would come and be
> hired), and the one verdict every screen colours such a gauge by is here
> too (SERVED, below). What is listed, and in what order, is still read on
> the lines as they stood.
> 
> Since UX4 (2026-11-30) every need has that verdict, a flag's and a stock's too
> (Need.met()), and the needs sidebar's eleven circles are read here (rings(), at
> the foot), so the sidebar, Build's rings and the Services rings show one share,
> one colour and one word.
> 
> Reads the city; changes nothing. Every figure is a getter the screens
> already read.

**Uses:** [CareType](CareType.md) (56), [EducationType](EducationType.md) (41), [Game](Game.md) (33), [BuildAdvice](BuildAdvice.md) (12), [InfrastructureManager](InfrastructureManager.md) (6), [Education](Education.md) (6), [BuildingManager](BuildingManager.md) (6), [LandManager](LandManager.md) (6), [PopulationCohorts](PopulationCohorts.md) (5), [Formats](Formats.md) (4), [BuildingType](BuildingType.md) (4), [PopulationManager](PopulationManager.md) (4), [JobType](JobType.md) (4), [DebtManager](DebtManager.md) (3), [WageBand](WageBand.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [UtilitiesHandler](UtilitiesHandler.md) (2), [SafetyType](SafetyType.md) (2), [HouseholdBalance](HouseholdBalance.md) (2), [BuildingsStacks](BuildingsStacks.md) (2), [PowerDispatch](PowerDispatch.md) (1), [Migration](Migration.md) (1), [EconomyManager](EconomyManager.md) (1), [Healthcare](Healthcare.md) (1), [Crime](Crime.md) (1), [Bank](Bank.md) (1), [BuildersShort](BuildersShort.md) (1), [Haulage](Haulage.md) (1), [Expectations](Expectations.md) (1), [PriceIndex](PriceIndex.md) (1)... and 11 more

**Used by (70):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [BankScreen](BankScreen.md), [BooksBench](BooksBench.md), [BottomConsole](BottomConsole.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildCatalogue](BuildCatalogue.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [BuildTiles](BuildTiles.md), [ChildcareCheck](ChildcareCheck.md), [Danger](Danger.md), [EdgeBench](EdgeBench.md), [EssentialWorksCheck](EssentialWorksCheck.md), [FinanceFigures](FinanceFigures.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FirstHourCheck](FirstHourCheck.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HungerCheck](HungerCheck.md), [Inbox](Inbox.md), [InfrastructureManager](InfrastructureManager.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [LongPlaytest](LongPlaytest.md), [MapBench](MapBench.md), [MapBuildings](MapBuildings.md), [MapCards](MapCards.md), [MapHooksCheck](MapHooksCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBar](NeedsBar.md), [NeedsBarCheck](NeedsBarCheck.md), [NeedsBench](NeedsBench.md), [NewUnitCheck](NewUnitCheck.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [ReadPathCheck](ReadPathCheck.md), [ReformFlowTwin](ReformFlowTwin.md), [RoadCheck](RoadCheck.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [ServicesScreen](ServicesScreen.md), [StepsCheck](StepsCheck.md), [SummaryScreen](SummaryScreen.md), [TownGridCheck](TownGridCheck.md), [UserInterface](UserInterface.md), [UtilitiesHandler](UtilitiesHandler.md), [WaterCheck](WaterCheck.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 300 | THE LINES. Per condition, not one rule, because the same percentage |
| 430 | SERVED (0.7.41): ONE RULE FOR EVERY SERVICE GAUGE. Jerus, playing |
| 648 | THE LIST |
| 674 | · · the networks |
| 721 | · · the care |
| 770 | · · the schools |
| 787 | · · and the schools above them |
| 790 | · · the police |
| 803 | · · the housing |
| 806 | · · the food |
| 809 | · · the ground |
| 832 | · · the money |
| 872 | · · the promises |
| 1133 | THE NEEDS SIDEBAR'S CIRCLES (UX4, 2026-11-30). UX1's brief: "the needs |
| 1262 | THE PIECES |
| 1539 | · the student body the city would get and hire (0.7.51) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 53 | `CityNeeds.Kind.POWER` | ROADS is the STREETS need since FR7 (2026-10-18): the access road; HIGHWAYS, below, is the through need. |
| 53 | `CityNeeds.Kind.WATER` |  |
| 53 | `CityNeeds.Kind.ROADS` |  |
| 53 | `CityNeeds.Kind.CARE` |  |
| 53 | `CityNeeds.Kind.DEAD` |  |
| 53 | `CityNeeds.Kind.PLOTS` |  |
| 53 | `CityNeeds.Kind.BASIC_SCHOOLS` |  |
| 53 | `CityNeeds.Kind.HIGHER_SCHOOL` |  |
| 53 | `CityNeeds.Kind.CRIME` |  |
| 53 | `CityNeeds.Kind.CELLS` |  |
| 54 | `CityNeeds.Kind.HOMES` |  |
| 54 | `CityNeeds.Kind.GROUND` |  |
| 54 | `CityNeeds.Kind.BUILDERS` |  |
| 54 | `CityNeeds.Kind.TREASURY` |  |
| 54 | `CityNeeds.Kind.BANK` |  |
| 54 | `CityNeeds.Kind.BORROWING` |  |
| 54 | `CityNeeds.Kind.FALLS_DUE` |  |
| 54 | `CityNeeds.Kind.PENSIONS` |  |
| 54 | `CityNeeds.Kind.WAGES` |  |
| 54 | `CityNeeds.Kind.BUDGET` |  |
| 56 | `CityNeeds.Kind.PRICES` | Whether the city still believes the central bank (0.7.45): the anchor's row. |
| 58 | `CityNeeds.Kind.HIGHWAYS` | The through trips with no highway to take them (FR7, 2026-10-18): the Elevated Highway's need, beside ROADS' streets. |
| 60 | `CityNeeds.Kind.FOOD` | The people going short of food (HG1): the households' hunger, both halves. |
| 62 | `CityNeeds.Kind.JOBS` | The people out of work (UX4): the sidebar's Jobs circle, never a NEEDS YOU row (jobs()). |
| 64 | `CityNeeds.Kind.FREIGHT` | The city's own haulage (UX4): the sidebar's Freight circle, never a NEEDS YOU row (freight()). |
| 72 | `CityNeeds.Go.UTILITIES` |  |
| 72 | `CityNeeds.Go.ROADS` |  |
| 72 | `CityNeeds.Go.HEALTHCARE` |  |
| 72 | `CityNeeds.Go.EDUCATION` |  |
| 72 | `CityNeeds.Go.SAFETY` |  |
| 72 | `CityNeeds.Go.HOMES` |  |
| 73 | `CityNeeds.Go.LAND` |  |
| 73 | `CityNeeds.Go.BUILDERS` |  |
| 73 | `CityNeeds.Go.FINANCES` |  |
| 73 | `CityNeeds.Go.BANK` |  |
| 73 | `CityNeeds.Go.PENSIONS` |  |
| 73 | `CityNeeds.Go.WAGES` |  |
| 73 | `CityNeeds.Go.TAXES` |  |
| 75 | `CityNeeds.Go.MONEY` | Policy › Money › The policy rate (0.7.45). |
| 77 | `CityNeeds.Go.SHOPS` | Build › Shops (HG1): FOOD when the shelves left the people short. |
| 79 | `CityNeeds.Go.FOOD_PROMISE` | Policy › Promises › Food (HG1): FOOD when the people could not pay for a basket. |
| 81 | `CityNeeds.Go.JOBS` | The People page (UX4): the drawer's OUT OF WORK door, and the sidebar's Jobs circle. |
| 83 | `CityNeeds.Go.FREIGHT` | Infrastructure › Freight (UX4): the sidebar's Freight circle. |
| 1148 | `CityNeeds.Area.PEOPLE` |  |
| 1148 | `CityNeeds.Area.SERVICES` |  |
| 1148 | `CityNeeds.Area.GROUND` |  |
| 1152 | `CityNeeds.Circle.HOMES` |  |
| 1152 | `CityNeeds.Circle.JOBS` |  |
| 1152 | `CityNeeds.Circle.FOOD` |  |
| 1153 | `CityNeeds.Circle.POWER` |  |
| 1153 | `CityNeeds.Circle.WATER` |  |
| 1154 | `CityNeeds.Circle.HEALTH` |  |
| 1155 | `CityNeeds.Circle.SCHOOLS` |  |
| 1156 | `CityNeeds.Circle.SAFETY` |  |
| 1157 | `CityNeeds.Circle.STREETS` |  |
| 1157 | `CityNeeds.Circle.FREIGHT` |  |
| 1158 | `CityNeeds.Circle.LAND` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 285 | `CityNeeds.PLAIN` | `new Words() { @ Override public String people(double count) { return Formats....` | The same four shapes without the toolkit (Formats), for a harness and a log. |
| 307 | `CityNeeds.NETWORK_YELLOW` | `.75, NETWORK_RED = 1` | A network is listed from three-quarters of its capacity, red once it is over. |
| 310 | `CityNeeds.POWER_YELLOW` | `1 /(1 + PowerDispatch.RESERVE)` | Power is listed once its firm supply leaves less than the reserve test's margin over the year's peak hour (PW3: 1 / (1 + PowerDispatch.RESERVE)), red once the peak hour is not covered (NETWORK_RED). |
| 323 | `CityNeeds.HIGHWAY_MIN_FILL` | `.60` | THE HIGHWAYS ARE LISTED (FR7, 2026-10-18) once the through trips with no highway to take them would fill this share of one more highway at free flow: a highway is not built to stand idle, the railway's rule (Freight.M... |
| 326 | `CityNeeds.HIGHWAY_RED_FILL` | `1.0` | ...and red once those trips would fill a whole highway: a highway's worth of through traffic is on the streets. |
| 329 | `CityNeeds.GENERAL_YELLOW` | `.80, GENERAL_RED =.50` | General care is watched hardest: it moves the sick rate. |
| 332 | `CityNeeds.OTHER_CARE_YELLOW` | `.70, OTHER_CARE_RED =.40` | Childcare and senior care kill at the ends of life; a young city legitimately has neither for a while. |
| 335 | `CityNeeds.PLOTS_WATCHED` | `120` | Burial plots are watched once fewer than this many months are left. |
| 337 | `CityNeeds.PLOTS_YELLOW` | `24, PLOTS_RED = 6` | ...listed under two years of plots, red under six months. |
| 340 | `CityNeeds.SCHOOLS_YELLOW` | `.90, SCHOOLS_RED =.60` | The basic ladder's bottleneck, its coverage (read as served since 0.7.41; "taught" until then). |
| 343 | `CityNeeds.SEATS_YELLOW` | `1.05, SEATS_RED = 2` | A school above the ladder: who would come and be hired (wanted(), 0.7.51; who would come until then) over its seats. |
| 346 | `CityNeeds.SEATS_FLOOR` | `25` | A class's worth: fewer students than this the city would get and hire (would-be students until 0.7.51) and a school is not a row (measured: 3 would-be law students in a city of 1,650). |
| 349 | `CityNeeds.CRIME_YELLOW` | `1.2, CRIME_RED = 1.5` | Crime against Canada's rate. |
| 352 | `CityNeeds.CELLS_YELLOW` | `1, CELLS_RED = 25` | The caught, not held. |
| 359 | `CityNeeds.HUNGER_YELLOW` | `.04, HUNGER_RED =.20` | The share of the people going short of food (HG1, HouseholdBalance.getHungerRate()): listed from a developed country's very-low-food-security share (USDA ERS, 4.1% of US households in 2019), red from the famine line's... |
| 366 | `CityNeeds.JOBLESS_SHORT` | `.03, JOBLESS_HIGH =.07, JOBLESS_FAR = Migration.ARRIVALS_STOP_OUT_OF_WORK` | The share of the labour force out of work (UX4; the People page's lines until then): under JOBLESS_SHORT nobody is spare and the next building goes unstaffed, over JOBLESS_HIGH is high (Toronto runs 8.0% and Madrid 9.... |
| 369 | `CityNeeds.NO_WORKERS_FREE` | `"no workers free"` | What is said where the share out of work is under JOBLESS_SHORT, so a new job has no one to fill it (TOUR1: it said "nobody spare"): the Jobs circle's reading, the OUT OF WORK tile's line and the People page's note re... |
| 377 | `CityNeeds.FREIGHT_RED` | `.50` | The share of the city's own tonnes the trucks carry at or under which the sidebar's Freight circle is red (UX4): half of them left standing. |
| 385 | `CityNeeds.SICK_YELLOW` | `.06, SICK_RED =.12` | The sick rate, the share of the workforce off sick (0.7.28): the left panel's OFF SICK lines (SummaryScreen's literals until then), here so the Services screen colours the same figure by the same lines. |
| 394 | `CityNeeds.FALLS_DUE_MONTHS` | `3` | FALLS DUE (0.7.24): paper due within this many months is red, as the bottom strip drew its maturity chip until it left the frame (its maturity chip, FinancesScreen's until 0.7.32 and its urgency() since: gap <= 3 red,... |
| 402 | `CityNeeds.FALLS_DUE_SOON_MONTHS` | `12` | ...and paper due within this many months is amber: the strip's other rule (gap <= 12), named in 0.7.32 so the Finances tab's NEXT DUE, its book and its strip colour a maturity by one line. |
| 412 | `CityNeeds.SERVICE_FELT` | `.12, SERVICE_CONSTRAINED =.25` | DEBT SERVICE, A SHARE OF THE TAKE (0.7.32): what the city pays its lenders against what it collects is comfortable under SERVICE_FELT, felt from there, and constrained past SERVICE_CONSTRAINED - the bands the Finances... |
| 422 | `CityNeeds.YEAR_WALL` | `.5` | A WALL ON THE LADDER (0.7.32): a calendar year whose payments - coupons and principal - pass this share of a year of revenue is one a city meets by refinancing before it arrives. |
| 463 | `CityNeeds.SERVED` | `"served", SHORT = "short", TIGHT = "tight", ENOUGH = "enough"` | The gauges' words (0.7.41), the same on every screen: what the figure is, and its verdict's three words. |
| 466 | `CityNeeds.AT_THE_PEAK_HOUR` | `" at the peak hour"` | What the POWER row's share is read at (PW1; PW3 the year's peak hour): the firm supply against the peak hour's draw, not the month's average, so "48% served at the peak hour". |
| 469 | `CityNeeds.BY_THE_WIRES` | `" by the wires"` | What the POWER row adds after AT_THE_PEAK_HOUR when the wires, not the plants, are what serves the least of the peak. |
| 472 | `CityNeeds.OF_THE_MONTH` | `" of the month's load delivered"` | What the POWER row's other share is (UX9, the page's; the row's since UX17): the load asked at the grid that the month's dispatch delivered. |
| 539 | `CityNeeds.SHORT_ARC` | `.95` | The most of its ring a short need draws (UX4): what is left open is a gap the eye takes for one on the sidebar's small circles. |
| 552 | `CityNeeds.SERVED_AS_MULTIPLE` | `5` | From this served share up (5 = five times what is asked) a share prints as a multiple, "30×", not a per cent: in a town of 40 a power plant read 13333% served (PT1). |
| 952 | `CityNeeds.GROUND_YELLOW` | `LandManager.BLOCK_SQ_FT` | Free ground under which NEEDS YOU lists the GROUND row: a block, 100,000 sq ft. |
| 955 | `CityNeeds.TRUST_RED` | `.5` | Trust in the central bank under which a fall is red in the PRICES row: half - under it, what people expect is more recent prices than the bank's target. |
| 1015 | `CityNeeds.NOBODY_MEASURED` | `"nobody measured yet", MEASURED_FED = "everybody measured fed"` | FOOD's reading while no sale has measured anybody (REV-MKR2); and where it measured some, and all of those ate. |
| 1207 | `CityNeeds.FIGURE` | `12` | The most characters a circle's figure has: what the sidebar holds beside a circle uncut. |
| 1367 | `CityNeeds.CRIME_BENCHMARK` | `1` | Canada's rate, which Crime.getRateVsCanada() counts in: a city above it is not doing well, whether or not NEEDS YOU lists it yet (CRIME_YELLOW). |
| 1542 | `CityNeeds.FIRST_SCHOOL_SHARE` | `BuildAdvice.FIRST_WORK_SHARE` | A first school above the ladder is listed once the students it would get and hire fill this share of the smallest that teaches it - the firms' first-plant share (Materials.FIRST_PLANT_UTILISATION, Agriculture.FIRST_FA... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 1160 | `private final String word` |  |
| 1161 | `private final Area area` |  |
| 1162 | `private final java.util.Set<Kind> kinds` |  |
| 1454 | `private final Game game` |  |
| 1455 | `private BuildingManager.Plan plan` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 46 | 1637 | **type** `public final class CityNeeds` | NEEDS YOU, measured: everything with a lever, each against its own line, in the order a city is built - the list the left panel's Summary prints, the header's "Needs you" chip counts, and the Build tab's overview and ... |
| 48 | 1 | `private CityNeeds()` |  |
| 51 | 18 | **type** `public enum Kind` | What a need is about - the measure the Build tab's advice and rings read. |
| 67 | 1 | `public boolean listed()` _(in CityNeeds.Kind)_ | Whether it is a kind of the list's (measure()): all but the sidebar's own two. |
| 71 | 14 | **type** `public enum Go` | Where a need's fix is: the screen its row opens. |
| 124 | 147 | **type** `public record Need(String label, String reading, int level, double near, Kind kind, Go go, CareType care, E...` | One thing being watched. |
| 130 | 7 | `public Need(String label, String reading, int level, double near, Kind kind, Go go, CareType care, EducationType school, double...` _(in CityNeeds.Need)_ | A need as it is first struck: nothing on site has eased it, and no month's dispatch is read. |
| 139 | 7 | `public Need(String label, String reading, int level, double near, Kind kind, Go go, CareType care, EducationType school, double...` _(in CityNeeds.Need)_ | A need that reads no wires: every row but a POWER row the wires bind. |
| 148 | 9 | `public boolean cityBuilds()` _(in CityNeeds.Need)_ | A need the city answers with a building of its own (BuildAdvice): roads, care, schools, police, cells, power and water. |
| 164 | 16 | `public Served served()` _(in CityNeeds.Need)_ | What the row's figure serves, read the one way (0.7.41), for the rows that are a supply against a demand - power, water, the road, care and the schools - or null for the rest. |
| 214 | 17 | `public Served met()` _(in CityNeeds.Need)_ | THE ONE VERDICT, for every kind with a share (UX4): how much of the need is met, the state and the word - a served row's own (served()); for the rest the level its figure was struck at over the share its line asks: |
| 238 | 4 | `public int verdictLevel()` _(in CityNeeds.Need)_ | The row's colour on a screen (0.7.41): its verdict's (met(); a served row's alone until UX4), so a gauge and its row read one colour everywhere; the level of a row with no share. |
| 243 | 4 | `Need withOnSite(String moreReading, long units, double months, int newLevel)` _(in CityNeeds.Need)_ |  |
| 249 | 4 | `Need withPair(double have, double asked)` _(in CityNeeds.Need)_ | The same row with its pair (UX4): what met() reads of a flag, and of a row built with none. |
| 255 | 4 | `Need byTheWires()` _(in CityNeeds.Need)_ | The same row read by the wires: powerPeak()'s answer, set on the POWER row after network() has built it. |
| 264 | 6 | `Need withDelivered(double share)` _(in CityNeeds.Need)_ | The POWER row with the share of the month's load its dispatch delivered (UX17), said first in its reading where it is the smaller of that and the peak hour's. |
| 277 | 6 | **type** `public interface Words` | How the interface writes a figure, passed in so the readings are its own: a headcount, an amount of money in the model's thousands, a short number for a narrow cell, and a build time. |
| 278 | 1 | `String people(double count)` _(in CityNeeds.Words)_ |  |
| 279 | 1 | `String money(double thousands)` _(in CityNeeds.Words)_ |  |
| 280 | 1 | `String shortNumber(double value)` _(in CityNeeds.Words)_ |  |
| 281 | 1 | `String monthsWait(double months)` _(in CityNeeds.Words)_ |  |

### THE LINES. Per condition, not one rule, because the same percentage (lines 300-429)

| line | len | member | says |
|---:|---:|---|---|
| 313 | 1 | `public static double networkYellow(Kind kind)` | A network's yellow line: power's the reserve test's (PW3), water's the quarter in hand. |
| 372 | 3 | `public static int joblessLevel(double jobless)` | The verdict on a share out of work (UX4): 0 normal, 1 high or no workers free, 2 far too many - strictly past each line, as the People page always struck it. |
| 425 | 4 | `public static int serviceLevel(double share)` | A debt-service share's band (0.7.32): 0 comfortable, 1 felt, 2 constrained; a share that is not a number is comfortable. |

### SERVED (0.7.41): ONE RULE FOR EVERY SERVICE GAUGE. Jerus, playing (lines 430-647)

| line | len | member | says |
|---:|---:|---|---|
| 479 | 1 | **type** `public record PowerPeak(double supply, double demand, boolean wires)` | The pair the POWER row reads: supply and demand in kW at the peak hour, and whether they are the wires'. |
| 487 | 7 | `public static PowerPeak powerPeak(Game game)` | ASH1 finding 1: the POWER row's pair is the lesser of the plants and the wires. |
| 501 | 36 | **type** `public record Served(double share, int level, String word)` | One gauge, read the one way (0.7.41): its share served - supply over demand, unclamped, +∞ when nothing is asked of it - its verdict's level (0 green, 1 amber, 2 red; -1 none, for a gauge no line judges) and its word ... |
| 503 | 1 | `public boolean enough()` _(in CityNeeds.Served)_ | Green: 100% or more and off NEEDS YOU's list. |
| 512 | 4 | `public String words()` _(in CityNeeds.Served)_ | The words under its ring, the same on every screen (UX4): "served, enough", "served, tight", or "short" - never "served" under a ring that is short ("served, short" until then), nor where what is served is under the w... |
| 518 | 1 | `public String figure()` _(in CityNeeds.Served)_ | ...and the figure in it (UX4): its share, or a dash where a share under 100% is enough (no highway is wanted yet), so no full green ring reads 0%. |
| 521 | 4 | `public String opens()` _(in CityNeeds.Served)_ | ...and those words before a line's own, " · " between them; nothing where it has none. |
| 531 | 5 | `public double arc()` _(in CityNeeds.Served)_ | How much of its ring is drawn (UX4), 0 to 1: all of it while the need is met, its share while it is short - at most SHORT_ARC, so a ring at 99.8% shows its gap and is not read as a full one. |
| 542 | 4 | `public static double servedShare(double supply, double demand)` | Supply over demand, unclamped (0.7.41): nothing asked of it is all of it met, +∞; nothing supplying a demand is nothing, 0. |
| 560 | 6 | `public static String servedPct(double share)` | A served share as a whole per cent, "62%", or from SERVED_AS_MULTIPLE up as a multiple, "30×", or a dash for one that is not a finite number (nothing asked of it). |
| 574 | 5 | `public static Served served(double share, double offList, double red)` | The verdict on a served share against two lines in served terms (0.7.41): green past `offList` (strictly, as NEEDS YOU lists a row at its line) and at 100% or more; red at or under `red` and under 100% (UX4); amber be... |
| 581 | 3 | `public static Served unjudged(double share)` | ...and a share no line judges (transit; a school above the ladder NEEDS YOU does not list, listsSchool()): no colour, no word. |
| 592 | 17 | `public static double[] servedLines(Kind kind, CareType care)` | A served kind's two lines in served terms (0.7.41), {off the list past this, red at or under this} - NEEDS YOU's own lines turned over where its figure was a load (a network, the road) or a crowd (who would come and b... |
| 620 | 6 | `public static Served highwayVerdict(double share, double fill)` | The through need's verdict (FR7, 2026-10-18), read from the row's own level: a highway is not built to stand idle, so the through trips the streets carry are enough while they would fill under HIGHWAY_MIN_FILL of one ... |
| 628 | 4 | `public static Served verdict(Kind kind, CareType care, double share)` | The one verdict on a served share of one of NEEDS YOU's served kinds (0.7.41); null for a kind that is not a supply against a demand (and for the highways, whose verdict is highwayVerdict()'s). |
| 642 | 5 | `public static String freshLimitLine(UtilitiesHandler utilities)` | THE FRESH WATER LIMIT'S LINE (0.7.59, batch J2): what the Services page says under the water when the city's lakes and river hold its plants back - "fresh water limit: 62% of the plants' nameplate idle · buy lake or r... |

### THE LIST (lines 648-1132)

| line | len | member | says |
|---:|---:|---|---|
| 657 | 243 | `public static List<Need> measure(Game game, Words w)` | Everything with a lever, measured against its own line, in the order it is read - the fine ones too, because "next to watch" on a healthy city is the nearest of them. |
| 905 | 1 | `public static Need homes(Game game, Words w)` | The HOMES row on its own (UX4), as measure() lists it: what the People page colours the homes by, so it and NEEDS YOU agree. |
| 907 | 11 | `private static Need homes(Game game, Words w, SitePace pace)` |  |
| 924 | 10 | `public static Need jobs(Game game)` | The people out of work (UX4): the sidebar's Jobs circle, and the one verdict on the figure for every screen that shows it (joblessLevel()). |
| 940 | 10 | `public static Need freight(Game game)` | The city's own haulage (UX4): the share of the tonnes it moves between its businesses that the trucks, and the teams before them, can carry (Haulage.getShare()) - the sidebar's Freight circle. |
| 973 | 25 | `public static Need prices(Game game)` | PRICES (0.7.45; the UI spec's D2): whether the city still believes the central bank. |
| 1006 | 1 | `public static Need food(Game game)` | FOOD (HG1, 2026-11-28): the share of the people going short of food (HouseholdBalance.getHungerRate()) against HUNGER_YELLOW and HUNGER_RED. |
| 1009 | 4 | `public static String unmeasured(HouseholdBalance households)` | The people here the last sale measured nothing of (REV-MKR2), in words, or no words where it is nobody. |
| 1018 | 16 | `static Need food(HouseholdBalance households)` | FOOD off the households alone. |
| 1051 | 14 | `public static Need ground(Game game, Words w)` | The GROUND row on its own (0.7.26), as measure() lists it: what the land office's GROUND FREE, Build's LAND FREE and the left panel's land colour themselves by, so the three and NEEDS YOU agree - none of them reads th... |
| 1074 | 18 | `public static String zonesHoldWords(Game game)` | What the zones hold that the homes may not build on, as the GROUND row names it once it is listed (0.7.109, batch Z2; the zoning study's NEEDS YOU line): every zone's held ground but the landlords' own (Real Estate's ... |
| 1099 | 6 | `public static List<Need> biting(List<Need> all)` | NEEDS YOU: what is near a line or past one, red above yellow - and inside a tier the order they were measured in, which is the order a city is built. |
| 1107 | 3 | `public static List<Need> needsYou(Game game)` | NEEDS YOU for this city, in the panel's order. |
| 1117 | 15 | `public static Need least(List<Need> all, java.util.function.Predicate<Need> of)` | The need that speaks for a group of them (UX4): the worst verdict, of equals the least met, of those the first in order - what a sidebar circle, a Build tile and a Services system show when several needs share them, s... |

### THE NEEDS SIDEBAR'S CIRCLES (UX4, 2026-11-30). UX1's brief: "the needs (lines 1133-1261)

| line | len | member | says |
|---:|---:|---|---|
| 1148 | 1 | **type** `public enum Area` | The areas the circles are grouped by, in the sidebar's order. |
| 1151 | 27 | **type** `public enum Circle` | The sidebar's circles, in its order: the word, the area, and the kinds each reads. |
| 1164 | 5 | `Circle(String word, Area area, Kind...kinds)` _(in CityNeeds.Circle)_ |  |
| 1171 | 1 | `public String word()` _(in CityNeeds.Circle)_ | The need's word beside the circle. |
| 1173 | 1 | `public Area area()` _(in CityNeeds.Circle)_ |  |
| 1176 | 1 | `public boolean reads(Need n)` _(in CityNeeds.Circle)_ | Whether a row is one of this circle's. |
| 1187 | 1 | **type** `public record Ring(Circle circle, Need need, Served met, String figure, String line)` | One circle as the sidebar draws it. |
| 1190 | 9 | `public static List<Ring> rings(Game game, List<Need> all, Words w)` | The sidebar's circles for this city, in its order, from NEEDS YOU's rows already measured. |
| 1201 | 4 | `public static Ring ring(Circle c, Need n, Words w)` | ...one of them, for the row that speaks for it (null: nothing asked of it yet, which is met). |
| 1216 | 21 | `public static String figure(Need n, Words w)` | The figure under a circle's word: a served row's share, with its verdict's word while it is not enough ("48% · short", "104% · tight", "222%" - the dot between, so that 90% met is not read as lacking 90%); a stock's o... |
| 1239 | 22 | `static String line(Need n, Words w)` | ...and what its hover says after the circle's word: the row's reading, and the pair behind it. |

### THE PIECES (lines 1262-1538)

| line | len | member | says |
|---:|---:|---|---|
| 1289 | 3 | `public static double careCover(Game game, CareType care, PopulationCohorts cohorts, double[] staffing)` | How much of the people who need a kind of care the staffed beds less the priced out could take, 0 to 1 (0.7.106; the beds alone until then, Game.careCoverage()'s). |
| 1294 | 3 | `public static double careServed(Game game, CareType care, PopulationCohorts cohorts, double[] staffing)` | ...what those places serve over the same people, unclamped while nobody is priced out (treats()): what the care rows read as served (0.7.41), and Build's care rings. |
| 1302 | 3 | `public static double treats(double places, double people, double pricedOut)` | What places of a kind of care serve (UX4): all of them while the fee turns away nobody, to the person - those past the people are room to spare - else no more than the people who can pay it. |
| 1307 | 3 | `static double careTreats(Game game, CareType care, PopulationCohorts cohorts, double[] staffing)` | ...the city's staffed places as they stand (careHave()): what a care row carries as its supply. |
| 1312 | 5 | `private static String careReading(Game game, Words w, CareType care, PopulationCohorts cohorts, double[] staffing)` | A care row's words: what it serves, and how many the fee turns away (UX4). |
| 1319 | 4 | `static double careHave(Game game, CareType care, double[] staffing)` | The places of a kind of care (0.7.41): its staffed beds less the people the fee turned away last month (0.7.106), never under nothing. |
| 1325 | 5 | `public static double taxRaised(Game game)` | What the city raised in tax last month: profit, sales, wages and property (the Policy tab's TAX A MONTH). |
| 1336 | 7 | `public static double[] taxShares(Game game)` | Each tax's share of what the city raised last month (taxRaised, THE TAKE), profit · sales · wage · property, from the budget's revenue lines (BudgetLines.revenueAmounts): a net refund on Sales is a share under nought;... |
| 1345 | 9 | `public static int pinnedBands(Game game)` | Wage bands pinned to the minimum wage with people spare in them. |
| 1361 | 4 | `public static int level(double value, double yellow, double red, boolean higherWorse)` | A figure's level against two lines, as a row is struck - over() when higher is worse, under() when lower is (0.7.28): for a screen that colours a figure no row lists (the Services screen's OFF SICK) by the same rule, ... |
| 1373 | 3 | `public static int crimeLevel(double vsCanada)` | The crime's standing (UX9, the Services page's; the row's verdict since UX17, met()): 0 at or under Canada's rate, 1 above it, 2 from CRIME_RED - the page coloured a city at 1.15 times Canada's green, since NEEDS YOU ... |
| 1381 | 3 | `public static int notHeldLevel(double notHeld)` | The standing of the caught who were not held, written in whole people (UX9, the page's; the row's verdict since UX17, met()): 0 for nobody, 1 from one person (a half rounds to one, which NEEDS YOU waits a whole person... |
| 1391 | 4 | `public static Served powerDelivered(Served peak, double delivered)` | The POWER row read with what the month's dispatch delivered (UX9, the page's; the row's verdict since UX17, served()): the peak hour's served share, or the share of the load asked at the grid that was delivered (Utili... |
| 1397 | 7 | `static void over(List<Need> out, String label, String reading, double value, double yellow, double red, Kind kind, Go go, CareT...` | Higher is worse. |
| 1406 | 7 | `static void under(List<Need> out, String label, String reading, double value, double yellow, double red, Kind kind, Go go, Care...` | Lower is worse. |
| 1415 | 5 | `static void flag(List<Need> out, String label, String reading, boolean bad, boolean severe, Kind kind, Go go, double value)` | A thing that is simply true or not. |
| 1429 | 16 | `static void onTheWay(Game game, Words w, List<Need> out, SitePace pace, int at, java.util.function.Predicate<BuildingsTemplate>...` | ...AND WHAT IS ALREADY ON THE WAY (0.7.20). |
| 1447 | 4 | `static void onTheWay(Game game, Words w, List<Need> out, SitePace pace, java.util.function.Predicate<BuildingsTemplate> serves)` | The same, for the need just measured. |
| 1453 | 11 | **type** `static final class SitePace` | This month's plan of the sites (Game.sitesPlan()), struck the first time a row on the way asks and read by every row after it; made in measure() and gone with it. |
| 1457 | 1 | `SitePace(Game game)` _(in CityNeeds.SitePace)_ |  |
| 1459 | 4 | `BuildingManager.Plan plan()` _(in CityNeeds.SitePace)_ |  |
| 1476 | 4 | `static void network(List<Need> out, String label, Kind kind, double demand, double supply, double ratio)` | One network: how much of its capacity is spoken for, and whether it is still meeting demand. |
| 1482 | 19 | `static void network(List<Need> out, String label, Kind kind, double demand, double supply, double ratio, String at)` | ...with the words that say what the share is read at after "served" (POWER: AT_THE_PEAK_HOUR); water's are none. |
| 1522 | 16 | `static void seatsWanted(Game game, Words w, List<Need> out, SitePace pace)` | SEATS AGAINST WHO WOULD COME, for the schools above the basic ladder: what the schools hold, and the student body this city would sustain - so a bigger second number means another building fills. |

### the student body the city would get and hire (0.7.51) (lines 1539-1682)

| line | len | member | says |
|---:|---:|---|---|
| 1549 | 4 | `public static boolean listsSchool(Game game, EducationType type, double want, double seats)` | Whether a school above the ladder is a row: a class's worth wanted (SEATS_FLOOR), and with no school of its kind yet, FIRST_SCHOOL_SHARE of the smallest school's. |
| 1555 | 7 | `public static double smallestSchool(Game game, EducationType type)` | The seats of the smallest building that teaches this; 0 when none does. |
| 1569 | 3 | `public static double wanted(Game game, EducationType type, double months, double k)` | The student body the city would get and hire, `months` from now with its posts grown by k: the smaller of who would come by then (wouldComeAt()) and the posts their degree would fill (hires()). |
| 1574 | 6 | `public static double wouldComeAt(Game game, EducationType type, double months)` | Who would come `months` from now: wouldCome()'s arithmetic with the feeder's graduates by then added to the band (feederOver()); at 0 it is wouldCome(). |
| 1588 | 11 | `public static double feederOver(Game game, EducationType type, double months)` | The feeder's graduates over the next `months`: for a college or a university the high schools' diplomas a month at the ladder's saved coverage (Education.schoolLeavers(), advanceMonth()'s flow) times the months; for a... |
| 1609 | 36 | `public static double hires(Game game, EducationType type, double k)` | The posts this school's graduates would take, as a student body: the posts of the band it qualifies for (a professional school: its licence's posts), standing and on site, grown by k, less the people already qualified... |
| 1647 | 7 | `public static double wouldCome(Game game, EducationType type)` | The student body a school above the ladder would hold if seats were free: eligible x willing x the enrolment rate, times the course. |
| 1663 | 19 | `static void fallsDue(Game game, Words w, List<Need> out)` | FALLS DUE (0.7.24). |

