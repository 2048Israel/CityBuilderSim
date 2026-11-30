# WaterFirstCheck.java - 619 lines · 30 methods · 5 constants · harnesses

`ham/citybuildersim/WaterFirstCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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
>      care's split to the bit.
>   2. THE SHORT TOWN, CAUSED: served under half the water it asks, a Water
>      Treatment Plant of the city's on site among its universities,
>      schools and roads, and the landlords' Houses beside them.
>   3. BEFORE AND WITH THE RULE, the same month in twin towns: without it
>      (main's plan, the hook Game sets taken away) the works' share is its
>      crew-rule share, to the bit; with it, what it owes or the city's
>      pool; the landlords' site the same to the bit in both; the order,
>      the plan's line and the one wait say so.
>   4. THE WAIT ENDS: with the rule the works opens within the months its
>      points take at the city's share of the month, the town then served
>      all it asks and the rule off; the twin waits half as long again at
>      the least, short all the while; the city's other sites are behind
>      the twin's by no more than the works' points.
>   5. THE PLAYER'S ORDER IS HIS: an order, the works anywhere in it, is
>      followed to the bit and no works goes first; so is one an arrow sets;
>      back at the crews' rule the works go first again. A site being
>      cancelled does not go first, and one kept does.
>   6. ONLY WHAT THE SHORTAGE NEEDS: of several works on site, the
>      buildings that would cover what is short and no more; none when one
>      more would add nothing.
>   7. ONE PRIORITY WITH THE OTHER TWO: the death care first and the works
>      after it while the dead wait; the builders' own depots off the top
>      of the month and the works first of the city's share of the rest.
>   8. WHERE WATER IS NOT SHORT nothing moves: no works first, the order the
>      stacks', the plan the rule's to the bit and no plan applied.
>   9. A SAVED TOWN loads to the same works first and the same plan.
>  10. MONEY IS CONSERVED: the money audit every month played here.
> 
> Every fixture causes its condition. How often the rule acts in a real run
> is LongPlaytest's line "water works first".

**Uses:** [BuildingManager](BuildingManager.md) (46), [Game](Game.md) (28), [WaterStaffCheck](WaterStaffCheck.md) (7), [Sectors](Sectors.md) (6), [BuildingsStacks](BuildingsStacks.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [BuildAdvice](BuildAdvice.md) (4), [UtilitiesHandler](UtilitiesHandler.md) (2), [DeathCareFirstCheck](DeathCareFirstCheck.md) (2), [ConstructionControl](ConstructionControl.md) (1), [MoneyAudit](MoneyAudit.md) (1), [TempDirs](TempDirs.md) (1), [Founding](Founding.md) (1), [GameFiles](GameFiles.md) (1)

## Sections

| line | section |
|---:|---|
| 157 | 1. THE RULE'S ARITHMETIC |
| 204 | 2. THE SHORT TOWN, CAUSED |
| 262 | 3. BEFORE AND WITH |
| 330 | 4. THE WAIT ENDS |
| 393 | 5. THE PLAYER'S ORDER |
| 455 | 6. ONLY WHAT THE SHORTAGE NEEDS |
| 506 | 7. ONE PRIORITY |
| 554 | 8. WHERE WATER IS NOT SHORT |
| 581 | 9. A SAVED TOWN |
| 610 | 10. CONSERVED |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 108 | `WaterFirstCheck.PLANT` | `WaterStaffCheck.PLANT, UNIVERSITY = "University", SCHOOL = "Middle School", R...` |  |
| 111 | `WaterFirstCheck.OTHERS` | `{ { UNIVERSITY, "2" }, { SCHOOL, "12" }, { ROAD, "6" } }` | The city's other sites beside the works: between them most of its crews by the rule, as in SW1's seeds. |
| 114 | `WaterFirstCheck.HOUSES` | `600` | The landlords' Houses on site beside them, a private site whose crews are not the city's to move. |
| 117 | `WaterFirstCheck.MONTHS` | `120` | The most months the twins are played for. |
| 385 | `WaterFirstCheck.OTHER_KEYS` | `new ArrayList<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 66 | `static int fails` |  |
| 67 | `static PrintStream out` |  |
| 68 | `static PrintStream quiet` |  |
| 120 | `static double worstResidual` | The worst month of the audit any month here saw, and the worst drift after it. |
| 121 | `static int monthsAudited` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 64 | 556 | **type** `public class WaterFirstCheck` | The water works first while water is short (SW2, 2026-11-30): the rule that serves the city's own water works, as far as they would cover what is short, first out of its share of the crews, held on a town caught in th... |
| 70 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 75 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 81 | 5 | `static void bits(String label, double actual, double expected)` |  |
| 87 | 5 | `static void quietly(Runnable r)` |  |
| 93 | 5 | `static BuildingsTemplate template(Game g, String name)` |  |
| 99 | 1 | `static String key(Game g, String name)` |  |
| 102 | 5 | `static boolean same(double[] a, double[] b)` | Every one of b's slots as a has it, to the bit (a plan has an empty slot for each demolition past the rule's). |
| 124 | 7 | `static void month(Game g)` | One month, audited. |
| 132 | 24 | `public static void main(String[] args) throws Exception` |  |

### 1. THE RULE'S ARITHMETIC (lines 157-203)

| line | len | member | says |
|---:|---:|---|---|
| 160 | 3 | `static double crew(double points, int buildings)` | A site's crew by the rule (BuildingManager.weightOf()): its buildings times one's points to CREW_SCALE_EXPONENT. |
| 164 | 39 | `static void arithmetic()` |  |

### 2. THE SHORT TOWN, CAUSED (lines 204-261)

| line | len | member | says |
|---:|---:|---|---|
| 212 | 11 | `static Game town(Path root, String name, int plants)` | WaterStaffCheck's town, on its founding wells with two Pulp Mills' draw, its builder off so nothing is ordered but by this fixture's hand: `plants` Water Treatment Plants of the city's on site beside OTHERS, and the l... |
| 225 | 7 | `static void order(Game g, Runnable orders)` | Orders past what the town's treasury buys, on money of the fixture's. |
| 234 | 1 | `static double crews(Game g)` | The sites' month with the builders' every post filled: the fixture's orders are a month old at most, and the posts they offer are struck at the month. |
| 236 | 1 | `static double served(Game g)` |  |
| 239 | 5 | `static double pool(BuildingManager bm, BuildingManager.Plan p)` | The city's points a month by the rule: its sites' shares together, which its first sites are served out of. |
| 245 | 16 | `static void shortTown(Game without, Game with)` |  |

### 3. BEFORE AND WITH (lines 262-329)

| line | len | member | says |
|---:|---:|---|---|
| 264 | 47 | `static void beforeAndWith(Game without, Game with)` |  |
| 313 | 16 | `static void theQuote(Path root)` | ...and a first works' quote before it is ordered, which the auto-builder sizes the order by, is the wait it then has. |

### 4. THE WAIT ENDS (lines 330-392)

| line | len | member | says |
|---:|---:|---|---|
| 332 | 52 | `static void waitEnds(Game without, Game with)` |  |
| 388 | 4 | `static double built(Game g, String name, int n)` | The points built of `n` of these ordered: those finished, and what is in the one being built. |

### 5. THE PLAYER'S ORDER (lines 393-454)

| line | len | member | says |
|---:|---:|---|---|
| 395 | 49 | `static void playersOrder(Path root)` |  |
| 446 | 8 | `static BuildingManager.WaterNow hookOf(Game g)` | The reading Game hands its building manager, made here of the same figures: the harness has no way to take it back off one. |

### 6. ONLY WHAT THE SHORTAGE NEEDS (lines 455-505)

| line | len | member | says |
|---:|---:|---|---|
| 457 | 40 | `static void onlyTheShortage(Path root)` |  |
| 498 | 7 | `static BuildingManager.WaterNow fixed(double[] units, double[] adds)` |  |

### 7. ONE PRIORITY (lines 506-553)

| line | len | member | says |
|---:|---:|---|---|
| 508 | 45 | `static void onePriority(Path root)` |  |

### 8. WHERE WATER IS NOT SHORT (lines 554-580)

| line | len | member | says |
|---:|---:|---|---|
| 556 | 24 | `static void notShort(Game g)` |  |

### 9. A SAVED TOWN (lines 581-609)

| line | len | member | says |
|---:|---:|---|---|
| 583 | 21 | `static void saved(Path root)` |  |
| 605 | 4 | `static boolean near(double[] a, double[] b)` |  |

### 10. CONSERVED (lines 610-619)

| line | len | member | says |
|---:|---:|---|---|
| 612 | 7 | `static void conserved()` |  |

