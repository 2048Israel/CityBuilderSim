# HungerCheck.java - 759 lines · 34 methods · 17 constants · harnesses

`ham/citybuildersim/HungerCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> A town with no shop goes hungry, the screens say so, and the price index does not wait for the shop (HG1).
> 
> Jerus's 1900 city (0.9.219) had no shop in 79 months and went 97.5% hungry: its posts outran its people from the founding,
> the 1900 arrival mix holds few diplomas, and the diploma band was over-posted every month, so the spare-worker test refused
> every shop format and nothing in the hunger moved it. The header said "Nothing needs you", and the price index never based
> (no month had both rent and groceries), so the policy rule read no inflation for ever.
> 
> WHAT THIS HAS TO PROVE, in the order of the sections; each fixture CAUSES its condition (a city founded the 1900 way through
> newGame, a bare PriceIndex fed by hand) and asserts against the model's own constants:
> 
>   1. THE TRAP, CAUSED. A city founded the 1900 way has no Retail building and an over-posted diploma band, so the ordinary
>      gate (another sector's staffing() of the same template) refuses a Convenience Store; while the town goes short of shops
>      Retail's gate passes it on the share the city's fill would staff (Sector.shareAtTheFill()), or since ASH3 the share of
>      the shop's job that staff does (Sector.jobShareAtTheFill()), and its planner orders one once the households have shopped.
>      BOTH SIDES: a Filling Station (coverage 0) is not lifted; once the shops cover the households' need at their nameplate
>      Retail's reading of the Convenience Store is the ordinary one again; and so it is when they cover it short of staff.
> 
>   2. THE TRAP PLAYED. From such a city, which goes short of stock until a shop sells (since ASH3 the trap springs before the
>      households have shopped, so the hunger is the months the shop is built), within PLAYED_BOUND months a shop stands, its shelf holds stock, baskets are sold,
>      and the households short of stock fall under CityNeeds.HUNGER_YELLOW.
> 
>   3. THE SCREENS. At red hunger from an empty shelf CityNeeds.food() is level 2, FOOD, door SHOPS, and NEEDS YOU lists it
>      (so the header cannot say "Nothing needs you"); with the people priced out the door is FOOD_PROMISE; a fed city reads
>      level 0 and lists no FOOD row; a city nobody has shopped in reads no hunger and none of them says everybody eats
>      (REV-MKR2); and the row follows the thresholds in every month any city here played.
> 
>   4. THE INDEX. A basket with rent and a good bought beside it (meals, luxury, cars, fuels) bases at the SETTLING_MONTHS-th
>      month with no groceries in it; rent alone, the city's own fees and a half that is priced or bought but not both never
>      base it (BOTH HALVES); groceries join a year after they appear, with no jump in the level; the rule then reads a
>      real rate; and a basket with groceries from the start bases and never relinks, as before.
> 
>   5. THE GAP. An order is read at the fill only up to the units that close the town's gap at their nameplate
>      (Sector.unitsAtTheFill()); an order past it is read the ordinary way, whole, though the fill would lift it (REV-HG1:
>      a bulk order sized at the operating rate took three shops at the fill where one closed the gap); and Retail's
>      planner orders no more of a shop at the fill than close the gap.
> 
>   6. THE MONEY AUDIT is exact to the cent in every month section 2's city played (and in the months of the others).
> 
> Every city lives in GameFiles.scratch(); none touches a save slot.

**Uses:** [PriceIndex](PriceIndex.md) (88), [CityNeeds](CityNeeds.md) (48), [Game](Game.md) (15), [Sector](Sector.md) (15), [Pieces](Pieces.md) (9), [Retail](Retail.md) (8), [BuildingsTemplate](BuildingsTemplate.md) (7), [HouseholdBalance](HouseholdBalance.md) (5), [Founding](Founding.md) (4), [MoneyAudit](MoneyAudit.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [PopulationManager](PopulationManager.md) (2), [JobType](JobType.md) (2), [WageBand](WageBand.md) (1), [GameFiles](GameFiles.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [BuildingManager](BuildingManager.md) (1)

**Used by (2):** [AshbourneMendsCheck](AshbourneMendsCheck.md), [NewUnitCheck](NewUnitCheck.md)

## Sections

| line | section |
|---:|---|
| 77 | · the fixtures' own figures |
| 225 | 1. the trap, caused |
| 312 | 2. the trap played |
| 358 | 3. the screens |
| 450 | 4. the index |
| 678 | 5. the gap |
| 747 | 6. the money audit |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 79 | `HungerCheck.THE_1900_WAY` | `Founding.defaults().withUnfitted(true)` |  |
| 80 | `HungerCheck.CONVENIENCE` | `"Convenience Store", STATION = "Filling Station"` |  |
| 81 | `HungerCheck.DIPLOMA` | `WageBand.DIPLOMA.ordinal()` |  |
| 84 | `HungerCheck.HUNT_BOUND` | `36` | The most months a city founded the 1900 way is played for the first month the city's fill would staff a shop. |
| 86 | `HungerCheck.PLAYED_BOUND` | `12` | The months section 2 gives the town to stand a shop, stock it, sell baskets and be fed. |
| 88 | `HungerCheck.COVER_BOUND` | `50` | The most Convenience Stores section 1 stands to cover the households' need. |
| 91 | `HungerCheck.THIN_FILL` | `.05` | The fill the BOTH SIDES fixture thins Retail's staff to, so its shops serve under the need at their operating rate. |
| 93 | `HungerCheck.FED_BOUND` | `40` | The most months a default city is played for a month with a shop selling and nobody hungry. |
| 95 | `HungerCheck.PRICE_UP` | `20` | The shelf price section 3 multiplies, and the months it plays for the people to be priced out. |
| 96 | `HungerCheck.PRICED_MONTHS` | `2` |  |
| 205 | `HungerCheck.playedAudit` | `new Audit(), otherAudit = new Audit()` |  |
| 206 | `HungerCheck.watch` | `new FoodWatch()` |  |
| 452 | `HungerCheck.LEAD` | `5` |  |
| 453 | `HungerCheck.RENT_PRICE` | `100, RENT_SPEND = 1000, MEAL_PRICE = 20, MEAL_SPEND = 1000, SHELF_PRICE = 2, ...` |  |
| 454 | `HungerCheck.GOOD_PRICE` | `50, GOOD_SPEND = 1000, FEE_PRICE = 10, FEE_SPEND = 100` |  |
| 455 | `HungerCheck.RENT_DRIFT` | `.005, MEAL_DRIFT =.003, MEAL_RISE =.01, SHELF_STEP =.10` |  |
| 682 | `HungerCheck.STALL_COVERAGE` | `6` | The coverage of the harness's corner stall: a Convenience Store's posts on a smaller floor, so the trapped town's gap takes several (6 since ASH3: the trap springs in the arrivals' first month now, at a gap of about f... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 55 | `static int fails` |  |
| 56 | `static PrintStream out` |  |
| 57 | `static PrintStream quiet` |  |
| 107 | `int months, missing, broken` |  |
| 108 | `double worst` |  |
| 109 | `String first` |  |
| 127 | `final int[] levels` |  |
| 128 | `int shops, promises, months` |  |
| 129 | `boolean follows` |  |
| 130 | `String first` |  |
| 189 | `final Game game` |  |
| 190 | `final Retail retail` |  |
| 191 | `final BuildingsTemplate convenience` |  |
| 192 | `int months` |  |
| 208 | `static Trap played` | Section 2's city, once fed: section 3 prices its people out. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 707 | **type** `public class HungerCheck` | A town with no shop goes hungry, the screens say so, and the price index does not wait for the shop (HG1). |
| 59 | 1 | `static void check(String label, boolean ok)` |  |
| 61 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 67 | 3 | `static void near(String label, double actual, double expected, double tol)` | A figure against the harness's own, to an absolute tolerance. |
| 71 | 5 | `static void quietly(Runnable r)` |  |

### the fixtures' own figures (lines 77-224)

| line | len | member | says |
|---:|---:|---|---|
| 99 | 5 | `static Game found(String label, Founding founding)` | A new city founded as the player's door founds it (newGame(founding)), on a scratch folder, quietly. |
| 106 | 18 | **type** `static final class Audit` | What the money audit said of every month played through play(): the worst residual over its tolerance, and the months that broke it. |
| 111 | 12 | `void take(Game g)` _(in HungerCheck.Audit)_ |  |
| 126 | 24 | **type** `static final class FoodWatch` | Every month played through play(): CityNeeds.food() against the thresholds and the doors, and which levels and doors were met. |
| 132 | 17 | `void look(Game g)` _(in HungerCheck.FoodWatch)_ |  |
| 151 | 4 | `static boolean hasFood(List<CityNeeds.Need> needs)` |  |
| 157 | 5 | `static void play(Game g, Audit audit, FoodWatch watch)` | One month of the clock, as the player's button makes it, and what is watched of it. |
| 168 | 7 | `static BusinessInvestment.Decision plannedOnceAsked(Game g, Retail retail, Audit audit)` | Retail's planner, asked once the households have asked for baskets (ASH3). |
| 177 | 5 | `static long retailBuildings(Game g)` | The buildings Retail owns, standing and on site. |
| 188 | 16 | **type** `static final class Trap` | A city founded the 1900 way and played, month by month, up to the first month Retail's gate would pass a Convenience Store: the founding has Retail no building and its posts outrun its people, so nothing but the clock... |
| 194 | 9 | `Trap(String label, Audit audit, FoodWatch watch)` _(in HungerCheck.Trap)_ |  |
| 210 | 14 | `public static void main(String[] args) throws Exception` |  |

### 1. the trap, caused (lines 225-311)

| line | len | member | says |
|---:|---:|---|---|
| 227 | 84 | `static void sectionOne()` |  |

### 2. the trap played (lines 312-357)

| line | len | member | says |
|---:|---:|---|---|
| 314 | 43 | `static void sectionTwo()` |  |

### 3. the screens (lines 358-449)

| line | len | member | says |
|---:|---:|---|---|
| 360 | 84 | `static void sectionThree()` |  |
| 445 | 4 | `static CityNeeds.Need rowOf(List<CityNeeds.Need> all)` |  |

### 4. the index (lines 450-677)

| line | len | member | says |
|---:|---:|---|---|
| 457 | 7 | `static double[] prices(double groceries, double rent, double meals)` |  |
| 465 | 1 | `static double[] spends(double groceries, double rent, double meals)` |  |
| 467 | 3 | `static void take(PriceIndex px, int month, double[] prices, double[] spends)` |  |
| 471 | 5 | `static double[] filled(int n, double value)` |  |
| 477 | 8 | `static void sectionFour()` |  |
| 487 | 39 | `static void basesWithoutGroceries()` | (a) rent and a good bought beside it base the basket at the SETTLING_MONTHS-th such month, groceries absent. |
| 528 | 8 | `static boolean neverBased(double[] prices, double[] spends, double[] fees, double[] feeSpends)` | Whether the index never bases in three settlings of the same month fed to it. |
| 538 | 18 | `static void neverBasesOnHalf()` | (b) BOTH HALVES: rent beside nothing from outside the loop never bases the basket. |
| 557 | 1 | `static double driftRent(int month)` |  |
| 559 | 1 | `static double driftMeal(int month)` |  |
| 562 | 60 | `static void groceriesJoin()` | (c) groceries appearing after a basing with none join it once a whole year of them is in the weights, with the level running on. |
| 624 | 28 | `static void theRateIsReal()` | (d) with no groceries the rule still reads a real rate: the one the meals' price makes of the level, a year on. |
| 654 | 23 | `static void groceriesFromTheStart()` | (e) a basket with groceries from the start is as it was: both halves at SETTLING_MONTHS, groceries in it from the basing, no relink. |

### 5. the gap (lines 678-746)

| line | len | member | says |
|---:|---:|---|---|
| 685 | 9 | `static BuildingsTemplate stall(BuildingsTemplate conv)` | A Convenience Store's posts, costs and ground, serving STALL_COVERAGE baskets: not in the catalogue, asked of the gate by hand. |
| 695 | 5 | `static double total(double[] wanted)` |  |
| 701 | 45 | `static void sectionFive()` |  |

### 6. the money audit (lines 747-759)

| line | len | member | says |
|---:|---:|---|---|
| 749 | 10 | `static void sectionSix()` |  |

