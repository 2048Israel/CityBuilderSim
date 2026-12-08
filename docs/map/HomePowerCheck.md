# HomePowerCheck.java - 717 lines · 29 methods · 5 constants · harnesses

`ham/citybuildersim/HomePowerCheck.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> The homes pay for their power (PW8, 2026-12-08): HomePower measures the kW the homes the households live in draw, cell by cell; the
> month's end strikes a bill on it at the struck commerce price and the electrified share; the next settlement charges it to the
> households; the utility books it; Real Estate is billed the rest. The model's own constants and getters are what every section reads
> the figures against; PowerPriceCheck's town (400 homes, the coal plant the margin) and its short twin (VOLL) are the fixtures.
> 
> THE TIMING, which every section reads by (PowerPriceCheck's, one month on). The bill is struck at the END of month N from the draw
> measured then and the book Real Estate holds then (the book struck in N's updateEconomy, which is also the one the statements of
> N+1 are struck at, so the figures read off Real Estate after N are both); it is charged at N+1's settlement and booked in N+1.
> So a section reads the pending bill after N, runs N+1, and reads the settled one.
> 
> What this has to prove:
>   0. THE FIXTURES CAUSE THEIR CONDITION: the plain town burned coal and is served whole, the dear town burned coal and has a half-block
>      short at VOLL, both have households in leased homes, and the lamp share is 0 until a section sets it.
>   1. THE BILL IS THE HOMES' DRAW AT THE STRUCK PRICE, A CHEAP MONTH AND A DEAR ONE: each cell's pending bill is its measured kW x the
>      electrified share x the ratio x the season x the struck commerce price; the next month settles exactly it, and the households'
>      bill is the settled bill over the cell's households, times them. The dear town's bill a kW is above the cheap one's by the
>      ratio of its struck price a kW.
>   2. THE MEASURE IS THE HOMES THEY LIVE IN, AND A HOME THAT MOVES: a building's doors' draws add to its draw; a cell's kW is its
>      leases' and its held homes' (a lost one nobody lives in draws nothing), recomputed here from the leases and the homes held; a
>      cell that moves from a House to a flat is measured at the flat's draw and billed at it; and over 24 live months the measure
>      follows every month a cell's leases changed.
>   3. REAL ESTATE PAYS THE REST, AND THE UTILITY'S INCOME RISES BY EXACTLY THE HOMES' BILLS: Real Estate's kW is its buildings' less the
>      measure, its statement and the households' bill make the whole draw at the rate, the utility's revenue is the sectors' charges and
>      the households' bill, and two copies of one town, one on the grid and one on the lamp, differ by the grid one's bill.
>   4. A HOME ON THE LAMP PAYS NOTHING: half the lamp, half the bill; all of it, none; Real Estate's kW the same whatever the share.
>   5. THE HOUSEHOLDS PAY IT AND THE BOOKS CLOSE: every month of every fixture the pools' audit and the households' identity close, the
>      audit's utilities HomePower credit is the month's bill, the rows' power add to the households', and a row's left over is its
>      saving less its fuel, fares, home fuel, bays and power (and the tier's flow ends in it).
>   6. THE CARRY AND THE OWNERS' COSTS CARRY NO POWER: housingCarryParts().total() is the repairs, the tax, the payroll and the water;
>      a freehold home's cost to its owner and a common home's fee do not move with the power, a freehold home's heat is its share of it.
> 
> Every expected figure is the model's own constant or getter; the fixtures cause their conditions (the coal row burned, a half-block
> short, a cell's mix moved, a home held and one lost) and each section asserts its premise before it reads a figure.

**Uses:** [HomePower](HomePower.md) (13), [Game](Game.md) (12), [BuildingsTemplate](BuildingsTemplate.md) (12), [Household](Household.md) (10), [HousingInventory](HousingInventory.md) (10), [PowerPriceCheck](PowerPriceCheck.md) (8), [HousingRecipe](HousingRecipe.md) (7), [HomeMarket](HomeMarket.md) (7), [MoneyAudit](MoneyAudit.md) (6), [HousingChoice](HousingChoice.md) (6), [HouseholdBalance](HouseholdBalance.md) (5), [RealEstate](RealEstate.md) (4), [UtilitiesHandler](UtilitiesHandler.md) (3), [EconomyManager](EconomyManager.md) (3), [HouseholdFlow](HouseholdFlow.md) (2), [PowerDispatch](PowerDispatch.md) (2), [HouseholdAccounts](HouseholdAccounts.md) (1), [BuildingManager](BuildingManager.md) (1)

## Sections

| line | section |
|---:|---|
| 103 | THE FIXTURES |
| 283 | THE SECTIONS |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 52 | `HomePowerCheck.LIVE_MONTHS` | `24` | The months the live town is played in section 2, the cell's mix changing as the town fills: long enough for the leases to move. |
| 55 | `HomePowerCheck.TOL` | `1e-9` | How near two figures that are one must be, of the larger: a bill a part in a billion, far under any real difference. |
| 58 | `HomePowerCheck.ON_THE_LAMP` | `1, HALF_ON_THE_LAMP = 0.5` | The lamp share the grid-and-lamp twin is set to, and the half-way twin's. |
| 61 | `HomePowerCheck.FIXED_RATE` | `7.5` | The rate a section strikes a bill at on a fresh HomePower, a kW a month: a fixture's, not the utility's. |
| 117 | `HomePowerCheck.snaps` | `new ArrayList<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `static int fails` |  |
| 109 | `String town` |  |
| 110 | `int month` |  |
| 111 | `MoneyAudit.Result money` |  |
| 112 | `MoneyAudit.Households households` |  |
| 113 | `double billed, creditInAudit, rowsPower, accountsPower, leftOverGap, flowGap, flowGapAllowed, flowRowPower` |  |
| 114 | `boolean powerOnARow` |  |
| 120 | `final String label` |  |
| 121 | `final PowerPriceCheck.City city` |  |
| 122 | `final Game g` |  |
| 178 | `Town town` | The town: dropped (null) once the sections that read it are done, so the sections after run in the heap's room. |
| 179 | `UtilitiesHandler.Book book` |  |
| 180 | `double ratio, season, price, utilityPrice, lamp, lampAfter, measuredKw, pendingTotal, lowVoltage, reDraw, w...` |  |
| 181 | `Map<String, Double> measured, pending` |  |
| 182 | `Map<String, Double> settled` |  |
| 183 | `double settledTotal, billed, billedWant, reStatement, revenue, charges` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 47 | 671 | **type** `public class HomePowerCheck` | The homes pay for their power (PW8, 2026-12-08): HomePower measures the kW the homes the households live in draw, cell by cell; the month's end strikes a bill on it at the struck commerce price and the electrified sha... |
| 63 | 5 | `static void check(String label, boolean ok, String figures)` |  |
| 69 | 1 | `static void check(String label, boolean ok)` |  |
| 71 | 4 | `static void section(String title)` |  |
| 76 | 3 | `static void sectionEnd()` |  |
| 80 | 1 | `static String f(double v)` |  |
| 83 | 4 | `static double rel(double a, double b)` | The disagreement of two figures as a share of the larger: 0 for equal ones. |
| 89 | 7 | `static double worst(Map<String, Double> a, Map<String, Double> b)` | The worst disagreement over the cells of both maps (a cell in one only counts against 0): 0 for equal maps. |
| 97 | 5 | `static double sum(Map<String, Double> m)` |  |

### THE FIXTURES (lines 103-282)

| line | len | member | says |
|---:|---:|---|---|
| 108 | 8 | **type** `static final class Snap` | One audited month of one town, kept so section 5 reads every month of every fixture after the sections have moved on. |
| 119 | 15 | **type** `static final class Town` |  |
| 125 | 6 | `Town(String label, boolean shortOfPower)` _(in HomePowerCheck.Town)_ | A town of PowerPriceCheck's: the short one asks SHORT_ASK times the plant. |
| 132 | 1 | `RealEstate re()` _(in HomePowerCheck.Town)_ |  |
| 136 | 34 | `static Snap step(Town t)` | Runs a month of a town and keeps what section 5 reads of it. |
| 176 | 10 | **type** `static final class Struck` | What one town struck at the end of a month and what the next month settled of it: the figures Real Estate held when the bill was struck (the book it was struck at), the measure, the pending bills, then the settled one... |
| 184 | 1 | `Struck(Town town)` _(in HomePowerCheck.Struck)_ |  |
| 188 | 3 | `static Map<String, Double> pendingOf(HomePower hp)` | The cells' pending bills, a copy of HomePower.pending() (PW8). |
| 193 | 22 | `static Struck strike(Town t)` | Runs the month that strikes the bills and reads what stood at its end. |
| 217 | 22 | `static void settle(Struck s)` | Runs the month that settles them and reads the settled bills, what the households were billed and what the utility booked. |
| 241 | 8 | `static double drawOf(Game g, HousingInventory.Key key)` | What a cell's homes draw, recomputed from the recipe as the brief states it: the building's draw by the dwelling's share of the recipe's cost weight. |
| 251 | 12 | `static Map<String, Double> recompute(Game g)` | The cells' kW as the leases and the homes held say, the way the measure should read them. |
| 265 | 10 | `static Map<String, Map<String, Double>> mixOf(Game g)` | A cell's leases as a figure the mix can be told apart by: each home class and the homes of it, by class. |
| 276 | 6 | `static boolean sameMix(Map<String, Double> a, Map<String, Double> b)` |  |

### THE SECTIONS (lines 283-717)

| line | len | member | says |
|---:|---:|---|---|
| 287 | 25 | `static void fixtures(Town plain, Town dear)` |  |
| 313 | 34 | `static void sec1(Struck cheap, Struck dear)` |  |
| 349 | 8 | `static BuildingsTemplate flatTemplate(Game g, BuildingsTemplate house)` | The fixture's templates: the House, and a flat of a template with more than one kind of dwelling that draws power. |
| 358 | 151 | `static void sec2(Town plain)` |  |
| 511 | 5 | `static double livedIn(Game g, String cell)` | The homes the households of a cell live in and hold, by homesLivedIn(). |
| 517 | 30 | `static void sec3(Struck plain, Struck a, Struck b)` |  |
| 548 | 22 | `static void sec4(Struck a, Struck b, Struck c)` |  |
| 571 | 36 | `static void sec5()` |  |
| 608 | 70 | `static void sec6(Town plain)` |  |
| 679 | 38 | `public static void main(String[] args) throws Exception` |  |

