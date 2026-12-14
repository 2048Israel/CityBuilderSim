# HomePowerCheck.java - 1,605 lines · 46 methods · 10 constants · harnesses

`ham/citybuildersim/HomePowerCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The homes pay for their power (PW8, 2026-12-08): HomePower measures the kW the homes the households live in draw, cell by cell; the
> month's end strikes a bill on the electrified share of it at the residential tariff (RateCase: the cost of service and the wires, heard
> once a year on the test year; never a short half-block's VOLL); the next settlement charges it to the households; the
> utility books it; Real Estate is billed the rest, the lamp-lit homes' draw with it. The model's own constants and getters are what
> every section reads the figures against; PowerPriceCheck's town (400 homes, the coal plant the margin) and its short twin (VOLL) are
> the fixtures.
> 
> THE TIMING, which every section reads by (PowerPriceCheck's, one month on). The bill is struck at the END of month N from the draw
> measured then and the book Real Estate holds then (the book struck in N's updateEconomy, which is also the one the statements of
> N+1 are struck at, so the figures read off Real Estate after N are both); it is charged at N+1's settlement and booked in N+1.
> So a section reads the pending bill after N, runs N+1, and reads the settled one. The month N goes into the rate case's test year
> before its bill is struck, so the tariff read after N is the one N's bill was struck at.
> 
> What this has to prove:
>   0. THE FIXTURES CAUSE THEIR CONDITION: the plain town burned coal and is served whole, the dear town burned coal and has a half-block
>      short at VOLL, both have households in leased homes, and the lamp share is 0 until a section sets it.
>   1. THE BILL IS THE HOMES' ELECTRIFIED DRAW AT THE TARIFF, A CHEAP MONTH AND A DEAR ONE: each cell's pending bill is its measured kW x
>      the electrified share x the ratio x the season x the month's hours x the rate case's tariff; the next month settles exactly it,
>      and the households' bill is the settled bill over the cell's households, times them. The tariff's rule is the cost of service
>      (the plants' payroll, the coal plant's running for its kWh, the used and useful share of the plants' capital and repairs, over
>      the kWh delivered) and the wires, and the dear town's carries no short half-block's VOLL and is under its struck price a kWh.
>   2. THE MEASURE IS THE HOMES THEY LIVE IN, AND A HOME THAT MOVES: a building's doors' draws add to its draw; a cell's kW is its
>      leases' and its held homes' (a lost one nobody lives in draws nothing), recomputed here from the leases and the homes held; a
>      cell that moves from a House to a flat is measured at the flat's draw and billed at it; and over 24 live months the measure
>      follows every month a cell's leases changed.
>   3. REAL ESTATE PAYS THE REST, AND THE UTILITY'S INCOME RISES BY EXACTLY THE HOMES' BILLS: Real Estate's kW is its buildings' less the
>      electrified kW, billed at its rate, the households' at the tariff; the utility's revenue is the sectors' charges and the households'
>      bill; and two copies of one town, one on the grid and one on the lamp, differ by the grid one's bill less what the lamp one's Real
>      Estate pays for the lamp-lit homes.
>   4. A HOME ON THE LAMP PAYS NOTHING, AND NO POWER IS SERVED WITHOUT A PAYER (REV-PW8 P1-1): half the lamp, half the bill; all of it,
>      none; Real Estate's kW rises by the lamp-lit share, so on every town, a lamp-lit one too, Real Estate's kW and the kW the homes
>      are billed make the draw served, to the unit.
>   5. THE HOUSEHOLDS PAY IT AND THE BOOKS CLOSE: every month of every fixture the pools' audit and the households' identity close, the
>      audit's utilities HomePower credit is the month's bill, the rows' power add to the households', and a row's left over is its
>      saving less its fuel, fares, home fuel, bays and power (and the tier's flow ends in it).
>   6. THE CARRY AND THE OWNERS' COSTS CARRY NO POWER: housingCarryParts().total() is the repairs, the tax, the payroll and the water;
>      a freehold home's cost to its owner and a common home's fee do not move with the power, a freehold home's heat is its share of it.
>   7. THE RATE CASE: nothing recorded bills nothing; before the first case the tariff is the months kept; the twelfth month hears the
>      case at the test year's kWh-weighted price and the tariff holds until the next; a year that delivered nothing, or a figure that
>      is not a number, moves nothing; it crosses a save and a currency reform; a live town's case is the months' rule prices, changed
>      only when heard, every month read against the dispatch the book struck, a month whose redispatch starts the coal plant too
>      (REV-PW8's delta, P1-1); a short month's rule is the cost of service, which no short half-block's VOLL enters (the delivered
>      rule is printed against VOLL). The cost of service (the orchestrator's call, 2026-12-09): (k) a founded city with no plant
>      past the founding grid, and the rule is the cost of service as kept, the power bought left out; (l) one plant built, and its
>      capital a month is its replacement cost as a level annuity at the debt market's real rate over the planner's life, its repairs
>      its template's share; (m) an overbuilt city lets in the plants' capital and repairs at the share its peak and reserve need of
>      the struck dispatch's firm kW, its stations short of staff each counted at its posts' fill, not its whole output (REV-PW8's
>      delta at b71efc337, P1), and a city under its need all of it; (n) a plant starts, then stops, running between the strike and
>      the redispatch, and the rule, its running, the kWh and the wires are the struck dispatch's each time, and cross a save with its
>      firm kW.
>   8. THE SAVING TAKES THE MONTH'S OWN BILL (REV-PW8 P1-2): every month of every fixture, the first billed one too, the running saving
>      moves by the disposable income and the food assistance less the spending, this month's power in it (the save's half is
>      SaveFileCheck's: the reloaded city's saving is the live one's).
>   9. THE NATIONAL ACCOUNTS' CONSUMPTION CARRIES THE BILL (REV-PW8 P1-3): every month the accounts' power is the month's settled bill,
>      C is the goods, the housing and it, and GDP and its history's last month carry it.
>  10. THE PLAYTEST'S BAND JUDGES THE TYPICAL HOME, AND THE SHORTAGE PRICE IS RED (the orchestrator's call of 17:30): LongPlaytest's
>      band, the median modern year at 1-4% and no year past the highest national share, passes both paths PW8's playtest has drawn
>      (the control's, whose years passed 4% on the draw alone, and the mends'), and the same control's years at the shortage price
>      a bare handler strikes, every half-block short, fail both halves of it.
>  11. A HOME DRAWS THE YEAR'S POWER (the orchestrator's fold of HDY1's early draw): a village founded the 1900 way, played to January
> ... (9 more lines in the source)

**Uses:** [UtilitiesHandler](UtilitiesHandler.md) (51), [PowerDispatch](PowerDispatch.md) (37), [BuildingsTemplate](BuildingsTemplate.md) (31), [RateCase](RateCase.md) (30), [Game](Game.md) (24), [BuildAdvice](BuildAdvice.md) (20), [PowerPriceCheck](PowerPriceCheck.md) (16), [RealEstate](RealEstate.md) (15), [LongPlaytest](LongPlaytest.md) (15), [HomePower](HomePower.md) (14), [HousingInventory](HousingInventory.md) (11), [Household](Household.md) (10), [HousingRecipe](HousingRecipe.md) (9), [HousingChoice](HousingChoice.md) (7), [HomeMarket](HomeMarket.md) (7), [BasketYearCheck](BasketYearCheck.md) (7), [MoneyAudit](MoneyAudit.md) (6), [HouseholdBalance](HouseholdBalance.md) (6), [Consumption](Consumption.md) (5), [BuildingManager](BuildingManager.md) (4), [ArrivalMix](ArrivalMix.md) (4), [Good](Good.md) (3), [EconomyManager](EconomyManager.md) (3), [BuildingType](BuildingType.md) (3), [CityCalendar](CityCalendar.md) (3), [HouseholdFlow](HouseholdFlow.md) (2), [GameFiles](GameFiles.md) (2), [Substations](Substations.md) (2), [FittingCheck](FittingCheck.md) (2), [WorksValue](WorksValue.md) (2)... and 4 more

## Sections

| line | section |
|---:|---|
| 140 | THE FIXTURES |
| 398 | THE SECTIONS |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 89 | `HomePowerCheck.LIVE_MONTHS` | `24` | The months the live town is played in section 2, the cell's mix changing as the town fills: long enough for the leases to move. |
| 92 | `HomePowerCheck.TOL` | `1e-9` | How near two figures that are one must be, of the larger: a bill a part in a billion, far under any real difference. |
| 95 | `HomePowerCheck.ON_THE_LAMP` | `1, HALF_ON_THE_LAMP = 0.5` | The lamp share the grid-and-lamp twin is set to, and the half-way twin's. |
| 98 | `HomePowerCheck.FIXED_RATE` | `7.5` | The rate a section strikes a bill at on a fresh HomePower, a kW a month: a fixture's, not the utility's. |
| 168 | `HomePowerCheck.snaps` | `new ArrayList<>()` |  |
| 833 | `HomePowerCheck.BARE_MONTHS` | `3` | The months the bare city (no plant past the founding grid) is played in section 7(k): enough to deliver power, short of a case. |
| 1140 | `HomePowerCheck.OVERBUILT` | `20` | Small Steam Stations (m) builds past the bare city's one, standing it well past its peak and reserve need. |
| 1244 | `HomePowerCheck.CONTROL_SHARES` | `{ 4.13, 4.51, 5.11, 5.47, 5.06, 5.15, 4.20, 3.49, 3.73, 3.98, 3.56, 3.42, 3.2...` | The homes' power as a share of the households' spending, %, 1999-2024, LongPlaytest on the laptop: the merge of 0.9.304 before REV-PW8's delta's mends (2840be5a4), whose homes drew 321-365 kWh a month (the control), a... |
| 1323 | `HomePowerCheck.REF_MONTH` | `RealEstate.HOME_DRAW_REFERENCE_KWH_YEAR / 12` | Today's customer, kWh a month, the series is set against (RealEstate.HOME_DRAW_REFERENCE_KWH_YEAR over 12). |
| 1533 | `HomePowerCheck.REFORM` | `100` | The divisor section 12's reform takes the town's money down by: a hundred, the moneys' own reform's step (MoneyReform). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 86 | `static int fails` |  |
| 146 | `String town` |  |
| 147 | `int month` |  |
| 148 | `MoneyAudit.Result money` |  |
| 149 | `MoneyAudit.Households households` |  |
| 150 | `double billed, paid, creditInAudit, rowsPower, accountsPower, leftOverGap, flowGap, flowGapAllowed, flowRow...` |  |
| 151 | `boolean powerOnARow` |  |
| 157 | `double tariff, rule, delivered, offer, coalOffer, coalKw, coalKwh, cos, wires, voll, ranOffer, bookDelivere...` | The rate case after the month (section 7): its tariff, the rule's price a kWh and the kWh delivered it recorded, its months kept; the coal row and the dearest plant that ran as the dispatch the book struck has them (R... |
| 159 | `Cos cosStruck, cosRedispatch` | ...and the cost of service restated from the struck book (2026-12-09, costOfService()), and what the redispatch's running would make it. |
| 160 | `int monthsKept` |  |
| 161 | `boolean heard, atOffer, ranPastGrid, latestCoalRan, shortMonth` |  |
| 163 | `double savingBefore, savingAfter, disposable, food, spending, power` | The households' running saving before and after the month, and the month's figures it moved by (section 8). |
| 165 | `double consumption, goods, housing, consumptionPower, investment, government, netExports, gdp, historyLast` | The national accounts after the month (section 9). |
| 171 | `final String label` |  |
| 172 | `final PowerPriceCheck.City city` |  |
| 173 | `final Game g` |  |
| 278 | `Town town` | The town: dropped (null) once the sections that read it are done, so the sections after run in the heap's room. |
| 279 | `UtilitiesHandler.Book book` |  |
| 280 | `double ratio, season, price, utilityPrice, lamp, lampAfter, measuredKw, electrifiedKw, pendingTotal, reDraw...` |  |
| 282 | `double tariff, rule, offer, coalOffer, coalKwh, wires, voll` | The rate case's tariff the bill was struck at, and the rule's price a kWh that month, the dearest offer, the coal row's, the wires a kWh, VOLL a kWh. |
| 283 | `boolean atOffer` |  |
| 285 | `Cos cos` | ...and the cost of service restated from the struck book (2026-12-09). |
| 286 | `Map<String, Double> measured, pending` |  |
| 287 | `Map<String, Double> settled` |  |
| 288 | `double settledTotal, billed, paid, billedWant, reStatement, revenue, charges` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 84 | 1522 | **type** `public class HomePowerCheck` | The homes pay for their power (PW8, 2026-12-08): HomePower measures the kW the homes the households live in draw, cell by cell; the month's end strikes a bill on the electrified share of it at the residential tariff (... |
| 100 | 5 | `static void check(String label, boolean ok, String figures)` |  |
| 106 | 1 | `static void check(String label, boolean ok)` |  |
| 108 | 4 | `static void section(String title)` |  |
| 113 | 3 | `static void sectionEnd()` |  |
| 117 | 1 | `static String f(double v)` |  |
| 120 | 4 | `static double rel(double a, double b)` | The disagreement of two figures as a share of the larger: 0 for equal ones. |
| 126 | 7 | `static double worst(Map<String, Double> a, Map<String, Double> b)` | The worst disagreement over the cells of both maps (a cell in one only counts against 0): 0 for equal maps. |
| 134 | 5 | `static double sum(Map<String, Double> m)` |  |

### THE FIXTURES (lines 140-397)

| line | len | member | says |
|---:|---:|---|---|
| 145 | 22 | **type** `static final class Snap` | One audited month of one town, kept so section 5 reads every month of every fixture after the sections have moved on. |
| 170 | 15 | **type** `static final class Town` |  |
| 176 | 6 | `Town(String label, boolean shortOfPower)` _(in HomePowerCheck.Town)_ | A town of PowerPriceCheck's: the short one asks SHORT_ASK times the plant. |
| 183 | 1 | `RealEstate re()` _(in HomePowerCheck.Town)_ |  |
| 187 | 83 | `static Snap step(Town t)` | Runs a month of a town and keeps what section 5 reads of it. |
| 276 | 15 | **type** `static final class Struck` | What one town struck at the end of a month and what the next month settled of it: the figures Real Estate held when the bill was struck (the book it was struck at), the measure, the pending bills, then the settled one... |
| 289 | 1 | `Struck(Town town)` _(in HomePowerCheck.Struck)_ |  |
| 293 | 3 | `static Map<String, Double> pendingOf(HomePower hp)` | The cells' pending bills, a copy of HomePower.pending() (PW8). |
| 298 | 31 | `static Struck strike(Town t)` | Runs the month that strikes the bills and reads what stood at its end. |
| 331 | 23 | `static void settle(Struck s)` | Runs the month that settles them and reads the settled bills, what the households were billed and what the utility booked. |
| 356 | 8 | `static double drawOf(Game g, HousingInventory.Key key)` | What a cell's homes draw, recomputed from the recipe as the brief states it: the building's draw by the dwelling's share of the recipe's cost weight. |
| 366 | 12 | `static Map<String, Double> recompute(Game g)` | The cells' kW as the leases and the homes held say, the way the measure should read them. |
| 380 | 10 | `static Map<String, Map<String, Double>> mixOf(Game g)` | A cell's leases as a figure the mix can be told apart by: each home class and the homes of it, by class. |
| 391 | 6 | `static boolean sameMix(Map<String, Double> a, Map<String, Double> b)` |  |

### THE SECTIONS (lines 398-1605)

| line | len | member | says |
|---:|---:|---|---|
| 402 | 25 | `static void fixtures(Town plain, Town dear)` |  |
| 428 | 41 | `static void sec1(Struck cheap, Struck dear)` |  |
| 471 | 8 | `static BuildingsTemplate flatTemplate(Game g, BuildingsTemplate house)` | The fixture's templates: the House, and a flat of a template with more than one kind of dwelling that draws power. |
| 480 | 151 | `static void sec2(Town plain)` |  |
| 633 | 5 | `static double livedIn(Game g, String cell)` | The homes the households of a cell live in and hold, by homesLivedIn(). |
| 639 | 42 | `static void sec3(Struck plain, Struck a, Struck b)` |  |
| 682 | 39 | `static void sec4(Struck a, Struck b, Struck c)` |  |
| 722 | 36 | `static void sec5()` |  |
| 759 | 72 | `static void sec6(Town plain)` |  |
| 835 | 303 | `static void sec7()` |  |
| 1143 | 6 | **type** `record Cos(double payroll, double running, double useful, double capital, double delivered, double wires, d...` | The homes' tariff's rule restated from a struck book (2026-12-09): its plants' payroll, their running, the useful share, their capital and repairs, and the rule. |
| 1144 | 4 | `String says()` _(in HomePowerCheck.Cos)_ |  |
| 1157 | 20 | `static Cos costOfService(UtilitiesHandler u, boolean redispatch)` | The homes' tariff's rule restated from the book a handler struck (the orchestrator's call, 2026-12-09): the electricity payroll less the wires' posts; what the plants that ran past the founding grid and the works spen... |
| 1179 | 7 | `static long plantsStanding(Game g)` | How many plants past the substations a city stands, as the merit order runs them. |
| 1188 | 1 | **type** `record RowRecordPair(UtilitiesHandler.RowRecord plant, int othersRan)` | The plant's row in a struck book's dispatch, and how many other rows past the founding grid and the works made kWh. |
| 1190 | 9 | `static RowRecordPair rows(UtilitiesHandler.Book b, BuildingsTemplate plant)` |  |
| 1204 | 9 | `static UtilitiesHandler handler(Map<BuildingsTemplate, Long> plants, double draw, Double fuelPrice)` | A bare handler, PowerDispatchCheck's shape: the founding grid, the plants given, a draw, a fuel at a price a unit (null: the world's), no season, no wires built (the dials' wires); dispatched once. |
| 1214 | 25 | `static void sec8()` |  |
| 1250 | 5 | `static java.util.SortedMap<Integer, Double> years(double[] percents, double factor)` | A path's modern years' shares, % by year from LongPlaytest.HOMES_POWER_FROM, each times a factor, as fractions by year. |
| 1256 | 38 | `static void sec10()` |  |
| 1295 | 26 | `static void sec9()` |  |
| 1326 | 9 | `static double drawAtYear(Game g, HousingInventory.Key key, double series)` | A home's draw at a year's kWh a month a home, the ratio worked here from the series and today's customer (not RealEstate.drawScale()). |
| 1336 | 110 | `static void sec11(Town plain)` |  |
| 1448 | 3 | `static double doorKwh(BuildingsTemplate t)` | A building's kWh a door a month at full: its kW at PowerDispatch.MONTH_HOURS over its doors. |
| 1459 | 30 | `static void sec11Continuity(Game v, BuildingsTemplate house, BuildingsTemplate large, BuildingsTemplate tower, int lastJan)` | 11 (h): nothing steps. |
| 1497 | 34 | `static void sec11Forecast(Game v, BuildingsTemplate house)` | 11 (i): a home forecast before it stands is the home billed after. |
| 1536 | 5 | `static boolean fuelledRan(UtilitiesHandler u)` | True when the last dispatch ran a fuelled plant past the founding grid at a running cost: what the strike carries into the homes' cost of service. |
| 1542 | 18 | `static void sec12(Town t)` |  |
| 1561 | 44 | `public static void main(String[] args) throws Exception` |  |

