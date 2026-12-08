# HomePowerCheck.java - 1,258 lines · 36 methods · 7 constants · harnesses

`ham/citybuildersim/HomePowerCheck.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> The homes pay for their power (PW8, 2026-12-08): HomePower measures the kW the homes the households live in draw, cell by cell; the
> month's end strikes a bill on the electrified share of it at the residential tariff (RateCase: the offer of the dearest plant that ran and
> the wires, heard once a year on the test year; never a short half-block's VOLL); the next settlement charges it to the households; the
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
>      and the households' bill is the settled bill over the cell's households, times them. The tariff's rule is the coal plant's offer
>      over the lines' losses and the wires, and the dear town's, the coal plant's offer and not the short half-block's VOLL, is under
>      its struck price a kWh.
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
>      (REV-PW8's delta, P1-1); a short month's energy is a plant's own offer, never the short half-block's VOLL (the delivered rule,
>      losses and wires on it, is printed against VOLL). The fixtures of REV-PW8's delta, P1-2, each on a bare handler but (k): (k) no
>      plant past the founding grid ran, and the rule is the cost of service as kept, the power bought left out; (l) only the wind ran,
>      and the rule is the wires, the wind's zero offer the energy; (m) a plant whose offer is past VOLL ran, and the rule is its own
>      offer; (n) a plant starts, then stops, running between the strike and the redispatch, and the rule, the kWh and the wires are
>      the struck dispatch's each time.
>   8. THE SAVING TAKES THE MONTH'S OWN BILL (REV-PW8 P1-2): every month of every fixture, the first billed one too, the running saving
>      moves by the disposable income and the food assistance less the spending, this month's power in it (the save's half is
>      SaveFileCheck's: the reloaded city's saving is the live one's).
>   9. THE NATIONAL ACCOUNTS' CONSUMPTION CARRIES THE BILL (REV-PW8 P1-3): every month the accounts' power is the month's settled bill,
>      C is the goods, the housing and it, and GDP and its history's last month carry it.
>  10. THE PLAYTEST'S BAND JUDGES THE TYPICAL HOME, AND THE SHORTAGE PRICE IS RED (the orchestrator's call of 17:30): LongPlaytest's
>      band, the median modern year at 1-4% and no year past the highest national share, passes both paths PW8's playtest has drawn
>      (the control's, whose years passed 4% on the draw alone, and the mends'), and the same control's years at the shortage price
>      a bare handler strikes, every half-block short, fail both halves of it.
> 
> Every expected figure is the model's own constant or getter; the fixtures cause their conditions (the coal row burned, a half-block
> short, a cell's mix moved, a home held and one lost) and each section asserts its premise before it reads a figure.

**Uses:** [UtilitiesHandler](UtilitiesHandler.md) (31), [RateCase](RateCase.md) (30), [PowerDispatch](PowerDispatch.md) (28), [Game](Game.md) (17), [BuildingsTemplate](BuildingsTemplate.md) (17), [LongPlaytest](LongPlaytest.md) (15), [PowerPriceCheck](PowerPriceCheck.md) (13), [HomePower](HomePower.md) (13), [Household](Household.md) (10), [HousingInventory](HousingInventory.md) (10), [HousingRecipe](HousingRecipe.md) (7), [HomeMarket](HomeMarket.md) (7), [MoneyAudit](MoneyAudit.md) (6), [HousingChoice](HousingChoice.md) (6), [HouseholdBalance](HouseholdBalance.md) (5), [RealEstate](RealEstate.md) (4), [Good](Good.md) (3), [EconomyManager](EconomyManager.md) (3), [HouseholdFlow](HouseholdFlow.md) (2), [GameFiles](GameFiles.md) (2), [HouseholdAccounts](HouseholdAccounts.md) (1), [NationalAccounts](NationalAccounts.md) (1), [BuildingManager](BuildingManager.md) (1), [Substations](Substations.md) (1)

## Sections

| line | section |
|---:|---|
| 130 | THE FIXTURES |
| 378 | THE SECTIONS |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 79 | `HomePowerCheck.LIVE_MONTHS` | `24` | The months the live town is played in section 2, the cell's mix changing as the town fills: long enough for the leases to move. |
| 82 | `HomePowerCheck.TOL` | `1e-9` | How near two figures that are one must be, of the larger: a bill a part in a billion, far under any real difference. |
| 85 | `HomePowerCheck.ON_THE_LAMP` | `1, HALF_ON_THE_LAMP = 0.5` | The lamp share the grid-and-lamp twin is set to, and the half-way twin's. |
| 88 | `HomePowerCheck.FIXED_RATE` | `7.5` | The rate a section strikes a bill at on a fresh HomePower, a kW a month: a fixture's, not the utility's. |
| 156 | `HomePowerCheck.snaps` | `new ArrayList<>()` |  |
| 811 | `HomePowerCheck.BARE_MONTHS` | `3` | The months the bare city (no plant past the founding grid) is played in section 7(k): enough to deliver power, short of a case. |
| 1138 | `HomePowerCheck.CONTROL_SHARES` | `{ 4.13, 4.51, 5.11, 5.47, 5.06, 5.15, 4.20, 3.49, 3.73, 3.98, 3.56, 3.42, 3.2...` | The homes' power as a share of the households' spending, %, 1999-2024, LongPlaytest on the laptop: the merge of 0.9.304 before REV-PW8's delta's mends (2840be5a4), whose homes drew 321-365 kWh a month (the control), a... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 76 | `static int fails` |  |
| 136 | `String town` |  |
| 137 | `int month` |  |
| 138 | `MoneyAudit.Result money` |  |
| 139 | `MoneyAudit.Households households` |  |
| 140 | `double billed, creditInAudit, rowsPower, accountsPower, leftOverGap, flowGap, flowGapAllowed, flowRowPower` |  |
| 141 | `boolean powerOnARow` |  |
| 147 | `double tariff, rule, delivered, offer, coalOffer, coalKw, coalKwh, cos, wires, voll, ranOffer, bookDelivere...` | The rate case after the month (section 7): its tariff, the rule's price a kWh and the kWh delivered it recorded, its months kept; the coal row and the dearest plant that ran as the dispatch the book struck has them (R... |
| 148 | `int monthsKept` |  |
| 149 | `boolean heard, atOffer, ranPastGrid, latestCoalRan, shortMonth` |  |
| 151 | `double savingBefore, savingAfter, disposable, food, spending, power` | The households' running saving before and after the month, and the month's figures it moved by (section 8). |
| 153 | `double consumption, goods, housing, consumptionPower, investment, government, netExports, gdp, historyLast` | The national accounts after the month (section 9). |
| 159 | `final String label` |  |
| 160 | `final PowerPriceCheck.City city` |  |
| 161 | `final Game g` |  |
| 263 | `Town town` | The town: dropped (null) once the sections that read it are done, so the sections after run in the heap's room. |
| 264 | `UtilitiesHandler.Book book` |  |
| 265 | `double ratio, season, price, utilityPrice, lamp, lampAfter, measuredKw, electrifiedKw, pendingTotal, reDraw...` |  |
| 267 | `double tariff, rule, offer, coalOffer, wires, voll` | The rate case's tariff the bill was struck at, and the rule's price a kWh that month, the dearest offer, the coal row's, the wires a kWh, VOLL a kWh. |
| 268 | `boolean atOffer` |  |
| 269 | `Map<String, Double> measured, pending` |  |
| 270 | `Map<String, Double> settled` |  |
| 271 | `double settledTotal, billed, billedWant, reStatement, revenue, charges` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 74 | 1185 | **type** `public class HomePowerCheck` | The homes pay for their power (PW8, 2026-12-08): HomePower measures the kW the homes the households live in draw, cell by cell; the month's end strikes a bill on the electrified share of it at the residential tariff (... |
| 90 | 5 | `static void check(String label, boolean ok, String figures)` |  |
| 96 | 1 | `static void check(String label, boolean ok)` |  |
| 98 | 4 | `static void section(String title)` |  |
| 103 | 3 | `static void sectionEnd()` |  |
| 107 | 1 | `static String f(double v)` |  |
| 110 | 4 | `static double rel(double a, double b)` | The disagreement of two figures as a share of the larger: 0 for equal ones. |
| 116 | 7 | `static double worst(Map<String, Double> a, Map<String, Double> b)` | The worst disagreement over the cells of both maps (a cell in one only counts against 0): 0 for equal maps. |
| 124 | 5 | `static double sum(Map<String, Double> m)` |  |

### THE FIXTURES (lines 130-377)

| line | len | member | says |
|---:|---:|---|---|
| 135 | 20 | **type** `static final class Snap` | One audited month of one town, kept so section 5 reads every month of every fixture after the sections have moved on. |
| 158 | 15 | **type** `static final class Town` |  |
| 164 | 6 | `Town(String label, boolean shortOfPower)` _(in HomePowerCheck.Town)_ | A town of PowerPriceCheck's: the short one asks SHORT_ASK times the plant. |
| 171 | 1 | `RealEstate re()` _(in HomePowerCheck.Town)_ |  |
| 175 | 80 | `static Snap step(Town t)` | Runs a month of a town and keeps what section 5 reads of it. |
| 261 | 13 | **type** `static final class Struck` | What one town struck at the end of a month and what the next month settled of it: the figures Real Estate held when the bill was struck (the book it was struck at), the measure, the pending bills, then the settled one... |
| 272 | 1 | `Struck(Town town)` _(in HomePowerCheck.Struck)_ |  |
| 276 | 3 | `static Map<String, Double> pendingOf(HomePower hp)` | The cells' pending bills, a copy of HomePower.pending() (PW8). |
| 281 | 29 | `static Struck strike(Town t)` | Runs the month that strikes the bills and reads what stood at its end. |
| 312 | 22 | `static void settle(Struck s)` | Runs the month that settles them and reads the settled bills, what the households were billed and what the utility booked. |
| 336 | 8 | `static double drawOf(Game g, HousingInventory.Key key)` | What a cell's homes draw, recomputed from the recipe as the brief states it: the building's draw by the dwelling's share of the recipe's cost weight. |
| 346 | 12 | `static Map<String, Double> recompute(Game g)` | The cells' kW as the leases and the homes held say, the way the measure should read them. |
| 360 | 10 | `static Map<String, Map<String, Double>> mixOf(Game g)` | A cell's leases as a figure the mix can be told apart by: each home class and the homes of it, by class. |
| 371 | 6 | `static boolean sameMix(Map<String, Double> a, Map<String, Double> b)` |  |

### THE SECTIONS (lines 378-1258)

| line | len | member | says |
|---:|---:|---|---|
| 382 | 25 | `static void fixtures(Town plain, Town dear)` |  |
| 408 | 42 | `static void sec1(Struck cheap, Struck dear)` |  |
| 452 | 8 | `static BuildingsTemplate flatTemplate(Game g, BuildingsTemplate house)` | The fixture's templates: the House, and a flat of a template with more than one kind of dwelling that draws power. |
| 461 | 151 | `static void sec2(Town plain)` |  |
| 614 | 5 | `static double livedIn(Game g, String cell)` | The homes the households of a cell live in and hold, by homesLivedIn(). |
| 620 | 39 | `static void sec3(Struck plain, Struck a, Struck b)` |  |
| 660 | 39 | `static void sec4(Struck a, Struck b, Struck c)` |  |
| 700 | 36 | `static void sec5()` |  |
| 737 | 72 | `static void sec6(Town plain)` |  |
| 813 | 267 | `static void sec7()` |  |
| 1082 | 1 | **type** `record RowRecordPair(UtilitiesHandler.RowRecord plant, int othersRan)` | The plant's row in a struck book's dispatch, and how many other rows past the founding grid and the works made kWh. |
| 1084 | 9 | `static RowRecordPair rows(UtilitiesHandler.Book b, BuildingsTemplate plant)` |  |
| 1098 | 9 | `static UtilitiesHandler handler(Map<BuildingsTemplate, Long> plants, double draw, Double fuelPrice)` | A bare handler, PowerDispatchCheck's shape: the founding grid, the plants given, a draw, a fuel at a price a unit (null: the world's), no season, no wires built (the dials' wires); dispatched once. |
| 1108 | 25 | `static void sec8()` |  |
| 1144 | 5 | `static java.util.SortedMap<Integer, Double> years(double[] percents, double factor)` | A path's modern years' shares, % by year from LongPlaytest.HOMES_POWER_FROM, each times a factor, as fractions by year. |
| 1150 | 38 | `static void sec10()` |  |
| 1189 | 26 | `static void sec9()` |  |
| 1216 | 42 | `public static void main(String[] args) throws Exception` |  |

