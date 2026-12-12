# WaterFirstCheck.java - 1,139 lines · 44 methods · 8 constants · harnesses

`ham/citybuildersim/WaterFirstCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The water works first while water is short (SW2, 2026-11-30): the rule
> that serves the city's own water works, as far as they would cover what is
> short, first out of its share of the crews, held on a town caught in the
> wait it ends.
> 
> WHY. A first water works is two months of such a city's builders and the
> crews' rule gives it its crew's share of them, so a town with a few other
> sites waited on it for a year and more with its people served a quarter of
> the water they asked (SW1: 20 to 24 months in 0.9.199's seed 15 and
> 0.9.205's and 0.9.229's seed 6). Nothing put the works ahead of the
> city's own roads and schools. The figures, and a share of the city's
> month measured against the whole of it, are at BuildingManager's banner
> and in docs/queue/SW2-notes.md.
> 
> What this has to prove:
>   1. THE RULE'S ARITHMETIC: of the city's share as the crews' rule gave
>      it, the works take the points they are served first, after the death
>      care; what they owe past those, and the city's other sites, share the
>      rest by the crews' rule; every other owner's slot to the bit, the
>      city's total the rule's; with no works served first, the death
>      care's split to the bit. And how many of each works cover what is
>      short: the fresh ones, of whatever kinds, share the fresh water left.
>   2. THE SHORT TOWN, CAUSED: served under half the water it asks, a Water
>      Treatment Plant of the city's on site among its universities,
>      schools and roads, and the landlords' Houses beside them.
>   3. BEFORE AND WITH THE RULE, the same month in twin towns: without it
>      (main's plan, the hook Game sets taken away) the works' share is its
>      crew-rule share, to the bit; with it, what it owes or the city's
>      pool; the landlords' site the same to the bit in both; the order,
>      the plan's line and the one wait say so.
>      An order's quote is the wait it then has, and so is every wait
>      after it, in the stacks' order it is then placed in: a fresh works
>      and a desalination plant, the one quoted standing before the other
>      or new after it, with a depot first or without, and the death care
>      the same; a works whose ground needs preparing; one added to a site
>      being cancelled; and a power plant, no sooner than its build time
>      allows, beside the works, in the player's order, behind the dead and
>      behind a depot.
>   4. THE WAIT ENDS: with the rule the works opens within the months its
>      points take at the city's share of the month, the town then served
>      all it asks and the rule off; the twin opens too, half as long again
>      after at the least and within the months its points take at the
>      first month's crew-rule share, short all the while; the city's other
>      sites are behind the twin's by no more than the works' points.
>   5. THE PLAYER'S ORDER IS HIS: an order, the works anywhere in it, is
>      followed to the bit and no works goes first; so is one an arrow sets;
>      back at the crews' rule the works go first again. A site being
>      cancelled does not go first, and one kept does.
>   6. ONLY WHAT THE SHORTAGE NEEDS: of several works on site, the
>      buildings that would cover what is short and no more; none when one
>      more would add nothing; and the fresh works no more between them than
>      the fresh water left, the desalination plant the rest.
>   7. ONE PRIORITY WITH THE OTHER TWO: the death care first and the works
>      after it while the dead wait; the builders' own depots off the top
>      of the month and the works first of the city's share of the rest.
>   8. WHERE WATER IS NOT SHORT nothing moves: no works first, the order the
>      stacks', the plan the rule's to the bit and no plan applied.
>   9. A SAVED TOWN loads to the same water and the same works first, to the
>      bit, with a lake bought between its month and its save; only its next
>      month settles the lake. A save from before SW2 starts at what its
> ... (5 more lines in the source)

**Uses:** [BuildingManager](BuildingManager.md) (101), [Game](Game.md) (48), [BuildingsTemplate](BuildingsTemplate.md) (14), [Sectors](Sectors.md) (12), [WaterStaffCheck](WaterStaffCheck.md) (9), [BuildingsStacks](BuildingsStacks.md) (7), [WaterSettled](WaterSettled.md) (6), [WorksValue](WorksValue.md) (6), [ConstructionControl](ConstructionControl.md) (5), [UtilitiesHandler](UtilitiesHandler.md) (5), [BuildAdvice](BuildAdvice.md) (4), [DeathCareFirstCheck](DeathCareFirstCheck.md) (4), [ConstructionControlCheck](ConstructionControlCheck.md) (3), [Fitout](Fitout.md) (2), [GameFiles](GameFiles.md) (2), [MoneyAudit](MoneyAudit.md) (1), [TempDirs](TempDirs.md) (1), [Founding](Founding.md) (1), [LandManager](LandManager.md) (1), [LandParcel](LandParcel.md) (1), [ServicesManager](ServicesManager.md) (1)

## Sections

| line | section |
|---:|---|
| 177 | 1. THE RULE'S ARITHMETIC |
| 240 | 2. THE SHORT TOWN, CAUSED |
| 298 | 3. BEFORE AND WITH |
| 610 | 4. THE WAIT ENDS |
| 678 | 5. THE PLAYER'S ORDER |
| 730 | 6. ONLY WHAT THE SHORTAGE NEEDS |
| 834 | 7. ONE PRIORITY |
| 882 | 8. WHERE WATER IS NOT SHORT |
| 909 | 9. A SAVED TOWN |
| 1054 | 10. CONSERVED |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 122 | `WaterFirstCheck.PLANT` | `WaterStaffCheck.PLANT, UNIVERSITY = "University", SCHOOL = "Middle School", R...` |  |
| 125 | `WaterFirstCheck.OTHERS` | `{ { UNIVERSITY, "2" }, { SCHOOL, "12" }, { ROAD, "6" } }` | The city's other sites beside the works: between them most of its crews by the rule, as in SW1's seeds. |
| 128 | `WaterFirstCheck.HOUSES` | `600` | The landlords' Houses on site beside them, a private site whose crews are not the city's to move. |
| 131 | `WaterFirstCheck.MONTHS` | `120` | The most months the twins are played for. |
| 486 | `WaterFirstCheck.FARM` | `"Wind Farm"` | A power plant with a build time no crew beats (PW2), known from the founding: 36 months. |
| 670 | `WaterFirstCheck.OTHER_KEYS` | `new ArrayList<>()` |  |
| 954 | `WaterFirstCheck.MILLS_MORE` | `8, PLANTS_STANDING = 3` | The mills past the town's two, the plants and the share of the spare ground which leave the town held to its fresh water and short. |
| 955 | `WaterFirstCheck.GROUND_KEPT` | `.02` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 80 | `static int fails` |  |
| 81 | `static PrintStream out` |  |
| 82 | `static PrintStream quiet` |  |
| 134 | `static double worstResidual` | The worst month of the audit any month here saw, and the worst drift after it. |
| 135 | `static int monthsAudited` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 78 | 1062 | **type** `public class WaterFirstCheck` | The water works first while water is short (SW2, 2026-11-30): the rule that serves the city's own water works, as far as they would cover what is short, first out of its share of the crews, held on a town caught in th... |
| 84 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 89 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 95 | 5 | `static void bits(String label, double actual, double expected)` |  |
| 101 | 5 | `static void quietly(Runnable r)` |  |
| 107 | 5 | `static BuildingsTemplate template(Game g, String name)` |  |
| 113 | 1 | `static String key(Game g, String name)` |  |
| 116 | 5 | `static boolean same(double[] a, double[] b)` | Every one of b's slots as a has it, to the bit (a plan has an empty slot for each demolition past the rule's). |
| 138 | 7 | `static void month(Game g)` | One month, audited. |
| 146 | 30 | `public static void main(String[] args) throws Exception` |  |

### 1. THE RULE'S ARITHMETIC (lines 177-239)

| line | len | member | says |
|---:|---:|---|---|
| 180 | 3 | `static double crew(double points, int buildings)` | A site's crew by the rule (BuildingManager.weightOf()): its buildings times one's points to CREW_SCALE_EXPONENT. |
| 184 | 55 | `static void arithmetic()` |  |

### 2. THE SHORT TOWN, CAUSED (lines 240-297)

| line | len | member | says |
|---:|---:|---|---|
| 248 | 11 | `static Game town(Path root, String name, int plants)` | WaterStaffCheck's town, on its founding wells with two Pulp Mills' draw, its builder off so nothing is ordered but by this fixture's hand: `plants` Water Treatment Plants of the city's on site beside OTHERS, and the l... |
| 261 | 7 | `static void order(Game g, Runnable orders)` | Orders past what the town's treasury buys, on money of the fixture's. |
| 270 | 1 | `static double crews(Game g)` | The sites' month with the builders' every post filled: the fixture's orders are a month old at most, and the posts they offer are struck at the month. |
| 272 | 1 | `static double served(Game g)` |  |
| 275 | 5 | `static double pool(BuildingManager bm, BuildingManager.Plan p)` | The city's points a month by the rule: its sites' shares together, which its first sites are served out of. |
| 281 | 16 | `static void shortTown(Game without, Game with)` |  |

### 3. BEFORE AND WITH (lines 298-609)

| line | len | member | says |
|---:|---:|---|---|
| 300 | 47 | `static void beforeAndWith(Game without, Game with)` |  |
| 349 | 16 | `static void theQuote(Path root)` | ...and a first works' quote before it is ordered, which the auto-builder sizes the order by, is the wait it then has. |
| 370 | 33 | `static void placed(Path root, String name, String quoted, boolean stands, String other, boolean depot)` | The order a quote is timed in is the one the order is then placed in (REV-SW2, P1-2): `quoted`, of which one stands and none is on site, or (`stands` false) none of either, beside `other` on site. |
| 404 | 9 | `static void oneOrder(Path root)` |  |
| 415 | 27 | `static void cancelled(Path root)` | A works added to a site he is cancelling: not served first, quoted or placed (REV-SW2-C, P3-4); nor one that would add nothing, beside a power plant at its build time's pace. |
| 444 | 40 | `static void prepared(Path root)` | A works whose ground needs preparing (ET2): its preparation is served first with it, quoted as placed (REV-SW2-C, P3-2). |
| 489 | 55 | `static void theFloor(Path root)` | A power plant's quote keeps its build time's floor (PW2) whoever times it: the works served first, the player's order, the dead, or a depot (REV-SW2-C, P1). |
| 546 | 27 | `static void cappedClock(Path root)` | A capped plant leaves crews to the works: every quote reads the same cap as the rule (SW4). |
| 575 | 34 | `static void clockReaders(Path root)` | The auto-builder's before/after slip and WorksValue's prospective schedule read the same floor (SW4). |

### 4. THE WAIT ENDS (lines 610-677)

| line | len | member | says |
|---:|---:|---|---|
| 612 | 57 | `static void waitEnds(Game without, Game with)` |  |
| 673 | 4 | `static double built(Game g, String name, int n)` | The points built of `n` of these ordered: those finished, and what is in the one being built. |

### 5. THE PLAYER'S ORDER (lines 678-729)

| line | len | member | says |
|---:|---:|---|---|
| 680 | 49 | `static void playersOrder(Path root)` |  |

### 6. ONLY WHAT THE SHORTAGE NEEDS (lines 730-833)

| line | len | member | says |
|---:|---:|---|---|
| 732 | 48 | `static void onlyTheShortage(Path root)` |  |
| 782 | 42 | `static void oneLimit(Path root)` | The fresh works on site share one limit: what one takes of it the next does not add (REV-SW2, P1-3). |
| 826 | 7 | `static java.util.function.Supplier<WaterSettled> fixed(Game g, double[] units, double[] fresh, double[] each)` | A month that settled `units[0]` short with `fresh[0]` of fresh water left, where one more works of any kind would treat `each[0]`. |

### 7. ONE PRIORITY (lines 834-881)

| line | len | member | says |
|---:|---:|---|---|
| 836 | 45 | `static void onePriority(Path root)` |  |

### 8. WHERE WATER IS NOT SHORT (lines 882-908)

| line | len | member | says |
|---:|---:|---|---|
| 884 | 24 | `static void notShort(Game g)` |  |

### 9. A SAVED TOWN (lines 909-1053)

| line | len | member | says |
|---:|---:|---|---|
| 912 | 3 | `static void sameWater(String label, Game a, Game b)` | Every figure of the city's settled water, to the bit. |
| 916 | 3 | `static void sameWorks(String label, BuildingManager a, BuildingManager b)` |  |
| 920 | 9 | `static Game loaded(Path root, String name, int slot)` |  |
| 931 | 4 | `static double shortLive(Game g)` | The months' shortage read off the utilities' totals as they stand: what the rule read before REV-SW2. |
| 941 | 11 | `static Game cappedTown(Path root, String name)` | A town held to its fresh water, caused: MILLS_MORE more mills and PLANTS_STANDING fresh plants stood, and its ground taken back to a fiftieth of what it had spare, whose lakes yield less than the plants would treat an... |
| 957 | 81 | `static void saved(Path root) throws Exception` |  |
| 1040 | 11 | `static void samePlan(String label, BuildingManager a, BuildingManager b, double output)` | The plan of one month's output and every city site's wait at it: the plan to the bit, the waits to the rounding of what they sum. |
| 1052 | 1 | `static boolean bits(double a, double b)` |  |

### 10. CONSERVED (lines 1054-1139)

| line | len | member | says |
|---:|---:|---|---|
| 1056 | 7 | `static void conserved()` |  |
| 1065 | 73 | `static void reviewCappedQueues()` | REV-SW3: a capped site ahead, a rule restart beside it, and a materially binding prospective rule cap. |

