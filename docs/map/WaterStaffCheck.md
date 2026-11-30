# WaterStaffCheck.java - 417 lines · 25 methods · 12 constants · harnesses

`ham/citybuildersim/WaterStaffCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (27), [AutoBuilder](AutoBuilder.md) (22), [BuildAdvice](BuildAdvice.md) (15), [EssentialWorksCheck](EssentialWorksCheck.md) (9), [WageBand](WageBand.md) (7), [JobType](JobType.md) (6), [NewUnit](NewUnit.md) (4), [AskProceedsCheck](AskProceedsCheck.md) (3), [Founding](Founding.md) (3), [Notice](Notice.md) (3), [WorksFinanceCheck](WorksFinanceCheck.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [BuildingsStacks](BuildingsStacks.md) (2), [PopulationManager](PopulationManager.md) (1), [ServicesManager](ServicesManager.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1), [GameFiles](GameFiles.md) (1), [PowerWiresCheck](PowerWiresCheck.md) (1), [TempDirs](TempDirs.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `WaterStaffCheck.out` | `System.out` |  |
| 50 | `WaterStaffCheck.WATER` | `BuildAdvice.Measure.of(BuildAdvice.Kind.WATER)` |  |
| 51 | `WaterStaffCheck.PLANT` | `"Water Treatment Plant"` |  |
| 52 | `WaterStaffCheck.DESALINATION` | `"Desalination Plant"` |  |
| 53 | `WaterStaffCheck.STAFF` | `"could staff"` |  |
| 56 | `WaterStaffCheck.MILLS` | `2` | The mills the town's first works are to serve: two draw 23,200 units, over the 18,000 that warrant a first Water Treatment Plant (BuildAdvice.FIRST_WORK_SHARE) and past the 8,000 the founding wells give. |
| 59 | `WaterStaffCheck.MILLS_CASH` | `1e9` | The money the fixture stands the mills on: over what two cost at any of its towns' prices. |
| 62 | `WaterStaffCheck.DEPOTS` | `"10"` | The depots the town builds with: so many that a first works is 27 months on site, as the finding's were two years. |
| 65 | `WaterStaffCheck.MONTHS` | `60` | The most months the finding is played for: past the two years the finding's works took. |
| 68 | `WaterStaffCheck.WAITED` | `12` | The fewest months the town has to wait on its works for the finding to be caused. |
| 71 | `WaterStaffCheck.WIRES_MONTHS` | `16` | The most months the wires' town is played for: past the months its plants' orders step the wires already on site. |
| 74 | `WaterStaffCheck.SHARE_FILLED` | `.5` | The share of the posts below a college graduate's that the short town's people can fill. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 37 | 381 | **type** `public final class WaterStaffCheck` | A town short of water is sold its works for the staff it can get, and the builder's line says why nothing more is ordered: the works on site and when they open, the posts nobody is there to fill, the fresh water spent... |
| 41 | 4 | `static void check(String words, boolean condition)` |  |
| 46 | 3 | `static boolean near(double a, double b)` |  |
| 77 | 19 | `static Game town(Path root, String name)` | WorksFinanceCheck's town on its founding wells alone: no treatment plant, MILLS Pulp Mills, its streets ahead of their load, DEPOTS depots; its builder on, its treasury full and no debt to be had. |
| 97 | 3 | `static BuildingsTemplate plant(Game g)` |  |
| 101 | 4 | `static long standing(Game g)` |  |
| 106 | 4 | `static long onSite(Game g)` |  |
| 111 | 3 | `static double[] water(Game g)` |  |
| 115 | 4 | `static double served(Game g)` |  |
| 120 | 5 | `static List<String> lines(Game g, BuildAdvice.Measure m)` |  |
| 127 | 4 | `static String notice(Game g)` | The inbox's live notice of what holds the builder back, its body one line. |
| 132 | 5 | `static int count(String text, String part)` |  |
| 138 | 3 | `static void pass(Game g)` |  |
| 142 | 3 | `static AutoBuilder.Step step(Game g)` |  |
| 146 | 8 | `static void stands(Game g)` |  |
| 156 | 15 | `static void labour(Game g, double share)` | The city's people made short: no college or university graduate, and for the posts below them `share` of the people those posts want. |
| 173 | 6 | `static void strike(Game g)` | The utilities as the month strikes them: the posts standing, the fill the city's have now, and what is made at it. |
| 181 | 10 | `static double postsFill(Game g)` | The share of a new plant's posts the city's people fill. |
| 192 | 47 | `static void theFinding(Path root)` |  |
| 240 | 28 | `static void theFigure(Path root)` |  |
| 269 | 34 | `static void shortOfLabour(Path root)` |  |
| 304 | 27 | `static void withoutLabour(Path root)` |  |
| 332 | 21 | `static void cannotPay(Path root)` |  |
| 354 | 30 | `static void notLabour(Path root)` |  |
| 385 | 18 | `static void gridOnce()` |  |
| 404 | 13 | `public static void main(String[] args) throws Exception` |  |

