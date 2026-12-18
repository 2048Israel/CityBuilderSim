# WaterStaffCheck.java - 565 lines · 29 methods · 13 constants · harnesses

`ham/citybuildersim/WaterStaffCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> A town short of water is sold its works for the staff it can get, and the builder's line says why nothing more is ordered: the
> works on site and when they open, the posts nobody is there to fill, the fresh water spent, or no order due yet - each once, and
> none of them for another (AutoBuilder, WHY NOTHING IS ORDERED).
> WHY (SW1, 2026-11-30). OA1's trace found the ensemble's ZERO_HOT seed 6 at 39% to 44% of its water for 24 months, $1M in the
> treasury, the builder's line each month "no building the city could staff would move it now", and the brief read it as the staffing
> test refusing every water card. It refused none: in every one of those months a Water Treatment Plant was on site, its posts 88% to
> 99% filled, and the builders took two years over it. The outcome was AHEAD, and AHEAD was given NOTHING's words, for every measure
> the pass steps. (docs/queue/SW1-notes.md has the figures, and what real waterworks do about their staff.)
> What this has to prove:
> 1. The finding, caused and played: a town on its founding wells, its mills drawing past what warrants the first works. The pass
>    orders the works; every month until they open in which the pass orders no more and the town is short, the line names the works on
>    site and when, one line for water and one notice in the inbox, and never the staff.
> 2. The line's figure: the works on site, and the builders' own months to its opening; with no site output, that instead.
> 3. Short of labour, not without: no college or university graduate and half the rest's posts filled. The test reads the plant's own
>    posts at the city's fill, the works are ordered, and what the advice said they would deliver is what the model delivers with them
>    standing at that fill.
> 4. Without labour: nobody for any of its posts. Nothing is ordered with the treasury full, and the line says the staff, once, in the
>    pass and in the inbox, a second month's notice the same one.
> 5. Nothing the treasury cannot pay: the same town and labour as 3, half the works' cost and the debt limit shut. Nothing ordered,
>    nothing borrowed, and the line is the money's.
> 6. Nothing to do with labour: the fresh water all treated in a city with no sea says the fresh water and the sea, whoever is there
>    to staff it; with sea, the pass orders the works that treats the sea, and with nobody to staff that one the line names it; a
>    measure some building would move with no order due says that.
> 7. The grid's line once: a month in which a plant's order steps the wires first (PW9-G) and they are already on site, the grid's own
>    step says why nothing is ordered, and nothing else does.
> 8. A highway and a street on site together (REV-SW1): the through traffic's line names and counts the highway alone, whose months
>    it gives, the street opening before it; a street alone on site is not a works it waits for.

**Uses:** [BuildAdvice](BuildAdvice.md) (40), [Game](Game.md) (32), [AutoBuilder](AutoBuilder.md) (31), [EssentialWorksCheck](EssentialWorksCheck.md) (14), [WageBand](WageBand.md) (7), [BuildingsTemplate](BuildingsTemplate.md) (4), [JobType](JobType.md) (4), [NewUnit](NewUnit.md) (4), [AskProceedsCheck](AskProceedsCheck.md) (3), [Founding](Founding.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [Notice](Notice.md) (3), [WorksFinanceCheck](WorksFinanceCheck.md) (2), [StackCrew](StackCrew.md) (2), [ConstructionControl](ConstructionControl.md) (2), [Alerts](Alerts.md) (1), [PopulationManager](PopulationManager.md) (1), [ServicesManager](ServicesManager.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1), [GameFiles](GameFiles.md) (1), [PowerWiresCheck](PowerWiresCheck.md) (1), [InfrastructureManager](InfrastructureManager.md) (1), [LandManager](LandManager.md) (1), [TempDirs](TempDirs.md) (1)

**Used by (2):** [EssentialWorksCheck](EssentialWorksCheck.md), [WaterFirstCheck](WaterFirstCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `WaterStaffCheck.out` | `System.out` |  |
| 52 | `WaterStaffCheck.WATER` | `BuildAdvice.Measure.of(BuildAdvice.Kind.WATER)` |  |
| 53 | `WaterStaffCheck.PLANT` | `"Water Treatment Plant"` |  |
| 54 | `WaterStaffCheck.DESALINATION` | `"Desalination Plant"` |  |
| 55 | `WaterStaffCheck.STAFF` | `"could staff"` |  |
| 58 | `WaterStaffCheck.MILLS` | `2` | The mills the town's first works are to serve: two draw 23,200 units, over the 18,000 that warrant a first Water Treatment Plant (BuildAdvice.FIRST_WORK_SHARE) and past the 8,000 the founding wells give. |
| 61 | `WaterStaffCheck.MILLS_CASH` | `1e9` | The money the fixture stands the mills on: over what two cost at any of its towns' prices. |
| 64 | `WaterStaffCheck.DEPOTS` | `"10"` | The depots the town builds with: so many that a first works is 27 months on site, as the finding's were two years. |
| 67 | `WaterStaffCheck.MONTHS` | `60` | The most months the finding is played for: past the two years the finding's works took. |
| 70 | `WaterStaffCheck.WAITED` | `12` | The fewest months the town has to wait on its works for the finding to be caused. |
| 73 | `WaterStaffCheck.WIRES_MONTHS` | `16` | The most months the wires' town is played for: past the months its plants' orders step the wires already on site. |
| 76 | `WaterStaffCheck.SHARE_FILLED` | `.5` | The share of the posts below a college graduate's that the short town's people can fill. |
| 452 | `WaterStaffCheck.MIXED_SITE_PASSES` | `6` | The most funded passes section 8's town plays before its broke one, to have ordered all it would (MED2: three on its path). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 41 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 39 | 527 | **type** `public final class WaterStaffCheck` | A town short of water is sold its works for the staff it can get, and the builder's line says why nothing more is ordered: the works on site and when they open, the posts nobody is there to fill, the fresh water spent... |
| 43 | 4 | `static void check(String words, boolean condition)` |  |
| 48 | 3 | `static boolean near(double a, double b)` |  |
| 79 | 19 | `static Game town(Path root, String name)` | WorksFinanceCheck's town on its founding wells alone: no treatment plant, MILLS Pulp Mills, its streets ahead of their load, DEPOTS depots; its builder on, its treasury full and no debt to be had. |
| 100 | 10 | `static Game openingTown(Path root, String name)` | One mill instead of two: short on the wells, below the first-works share today, with room for demand to grow (SW3). |
| 112 | 28 | `static void firstAtOpening(Path root)` | A caused growing town orders below today's first-work share and observes the physical Water alert (SW3). |
| 141 | 3 | `static BuildingsTemplate plant(Game g)` |  |
| 145 | 4 | `static long standing(Game g)` |  |
| 150 | 4 | `static long onSite(Game g)` |  |
| 155 | 3 | `static double[] water(Game g)` |  |
| 159 | 4 | `static double served(Game g)` |  |
| 164 | 5 | `static List<String> lines(Game g, BuildAdvice.Measure m)` |  |
| 171 | 4 | `static String notice(Game g)` | The inbox's live notice of what holds the builder back, its body one line. |
| 176 | 5 | `static int count(String text, String part)` |  |
| 182 | 3 | `static void pass(Game g)` |  |
| 186 | 3 | `static AutoBuilder.Step step(Game g)` |  |
| 190 | 8 | `static void stands(Game g)` |  |
| 200 | 15 | `static void labour(Game g, double share)` | The city's people made short: no college or university graduate, and for the posts below them `share` of the people those posts want. |
| 217 | 7 | `static void strike(Game g)` | The utilities as the month strikes them: the posts standing, the fill the city's have now, what is made at it, and the water it settles. |
| 226 | 11 | `static double postsFill(Game g)` | The share of a new plant's posts the city's people fill. |
| 238 | 47 | `static void theFinding(Path root)` |  |
| 286 | 28 | `static void theFigure(Path root)` |  |
| 315 | 35 | `static void shortOfLabour(Path root)` |  |
| 351 | 27 | `static void withoutLabour(Path root)` |  |
| 379 | 21 | `static void cannotPay(Path root)` |  |
| 401 | 30 | `static void notLabour(Path root)` |  |
| 432 | 18 | `static void gridOnce()` |  |
| 455 | 48 | `static void mixedSite(Path root)` | EssentialWorksCheck.highways()'s town: through traffic far past its highways, a Paved Road on site, the cash to buy the highway. |
| 504 | 15 | `public static void main(String[] args) throws Exception` |  |
| 521 | 43 | `static void reviewPendingWarrant(Path root)` | REV-SW3: a first works on site keeps the promised shortage through a shrinking observation. |

