# PowerDrawCheck.java - 674 lines · 29 methods · 3 constants · harnesses

`ham/citybuildersim/PowerDrawCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> A building's power draw follows what it does: an idle works draws its standing share (PL1; PowerDraw, Sector.settleActivity()).
> 
> WHY. Every building drew its whole nameplate every month, so a works with no
> hands or no inputs asked the grid for what it draws flat out, was billed for
> it, and the city's forecast built plants to serve it.
> 
> What this has to prove:
>   1. the dials and the formula: a standing share of 0 to 1 for every
>      building, 1 for what keeps its whole draw; at full activity what it drew
>      before PL1, to the bit, idle its standing share, and between the two in
>      proportion; what it buys less what it sells is its draw less what it makes;
>   2. one works staffed then idle - no hands, then no ground: its draw falls
>      to the standing share to 1e-9, the city's load by the difference, and
>      its bill with it; full it draws what it drew;
>   3. a works whose month ordered no inputs does the same, and the forecast's
>      load keeps it running; ordered in part, it draws for what it made; a
>      refinery's units and a coal preparation plant, whose goods their sector
>      makes together, draw for their share of its run; what a works sells the
>      grid and the share it takes at high voltage are of the same activity, and
>      a works short of its feed draws for what came;
>   4. a building with nothing to make draws for its staffing;
>   5. the power's own ratio is not in it: a brownout lowers no load;
>   6. the forecast reads the planned load, never under the load, and the bill
>      a unit is costed at is the run's and not the idle month's;
>   7. the electrolysers' saving falls with the works that has it;
>   8. played months, the held figures: after each, every figure that reads the
>      load is the bare sum at the activity the month settled - while a mine's
>      field runs out under it - the utility's bill is the load's, and the
>      money audit closes;
>   9. a save and a reload keep the activity, the load, the draws and the next
>      month's bills, to the bit, and a save from before PL1 draws whole.

**Uses:** [Game](Game.md) (30), [BuildingsTemplate](BuildingsTemplate.md) (23), [Good](Good.md) (21), [PowerDraw](PowerDraw.md) (19), [Sector](Sector.md) (18), [BuildAdvice](BuildAdvice.md) (14), [Mining](Mining.md) (11), [Sectors](Sectors.md) (9), [PublicLicenceCheck](PublicLicenceCheck.md) (9), [ElectrolyserCheck](ElectrolyserCheck.md) (6), [CopperRefining](CopperRefining.md) (5), [HeavyIndustry](HeavyIndustry.md) (5), [GameFiles](GameFiles.md) (4), [Resource](Resource.md) (4), [CoalMining](CoalMining.md) (4), [UtilitiesHandler](UtilitiesHandler.md) (3), [CopperBufferCheck](CopperBufferCheck.md) (3), [BuildingManager](BuildingManager.md) (3), [MaterialsCheck](MaterialsCheck.md) (3), [GroundInputCheck](GroundInputCheck.md) (2), [LandManager](LandManager.md) (2), [Refining](Refining.md) (2), [OldMetal](OldMetal.md) (2), [MoneyAudit](MoneyAudit.md) (2), [JobType](JobType.md) (1), [BuildingType](BuildingType.md) (1), [RefineryViewCheck](RefineryViewCheck.md) (1), [CoalMiningCheck](CoalMiningCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 79 | · the fixture |
| 146 | 1. the formula |
| 189 | 2. staffed, then idle |
| 252 | 3. no inputs |
| 297 | · the works whose buildings make their goods together |
| 350 | · what a works sells, what it takes at high voltage, and a flow good's shortfall |
| 402 | 4. staffing |
| 429 | 5. the power's own ratio |
| 451 | 6. the forecast |
| 481 | 7. the electrolysers |
| 524 | 8. played months |
| 607 | 9. the save |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 48 | `PowerDrawCheck.out` | `System.out` |  |
| 49 | `PowerDrawCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 52 | `PowerDrawCheck.SLOT` | `10` | The scratch folder's slot a city is saved in: never 1 to 9. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 47 | `static int fails, passes` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 630 | **type** `public class PowerDrawCheck` | A building's power draw follows what it does: an idle works draws its standing share (PL1; PowerDraw, Sector.settleActivity()). |
| 54 | 5 | `static void check(String label, boolean ok, String shown)` |  |
| 60 | 1 | `static void check(String label, boolean ok)` |  |
| 62 | 3 | `static boolean near(double a, double b)` |  |
| 66 | 1 | `static void near(String label, double a, double b)` |  |
| 69 | 3 | `static void same(String label, double a, double b)` | To the bit. |
| 73 | 5 | `static void quietly(Runnable work)` |  |

### the fixture (lines 79-145)

| line | len | member | says |
|---:|---:|---|---|
| 82 | 12 | `static void staff(Game g, Sector s, double share)` | Every tier of a sector's posts filled at one share, its wage bill struck on it, and the city whole around it: its own rate and nobody else's. |
| 96 | 4 | `static void month(Game g)` | The market pass, which settles the month's activity, then the draws and the load it is billed and dispatched on (Game.nextMonth()'s order). |
| 101 | 6 | `static void books(Game g)` |  |
| 108 | 1 | `static UtilitiesHandler grid(Game g)` |  |
| 110 | 1 | `static BuildingsTemplate template(Game g, String name)` |  |
| 113 | 4 | `static double bare(Game g, Sector s, java.util.function.ToDoubleFunction<BuildingsTemplate> activity)` | The bare reading of a sector's draw: each of its buildings' standing share and the rest at the activity given, billed or not. |
| 119 | 9 | `static double bareLoad(Game g, boolean planned)` | What every building in the city draws, each at its own sector's activity and a building of none whole: the load before a steam share or a saving. |
| 129 | 16 | `public static void main(String[] args) throws Exception` |  |

### 1. the formula (lines 146-188)

| line | len | member | says |
|---:|---:|---|---|
| 148 | 40 | `static void formula()` |  |

### 2. staffed, then idle (lines 189-251)

| line | len | member | says |
|---:|---:|---|---|
| 191 | 60 | `static void staffedThenIdle()` |  |

### 3. no inputs (lines 252-296)

| line | len | member | says |
|---:|---:|---|---|
| 254 | 36 | `static void noInputs()` |  |
| 292 | 4 | `static double rate(Sector s)` | A sector's operating rate with its power whole. |

### the works whose buildings make their goods together (lines 297-349)

| line | len | member | says |
|---:|---:|---|---|
| 299 | 50 | `static void together()` |  |

### what a works sells, what it takes at high voltage, and a flow good's shortfall (lines 350-401)

| line | len | member | says |
|---:|---:|---|---|
| 352 | 49 | `static void sold()` |  |

### 4. staffing (lines 402-428)

| line | len | member | says |
|---:|---:|---|---|
| 404 | 24 | `static void staffing()` |  |

### 5. the power's own ratio (lines 429-450)

| line | len | member | says |
|---:|---:|---|---|
| 431 | 19 | `static void brownout()` |  |

### 6. the forecast (lines 451-480)

| line | len | member | says |
|---:|---:|---|---|
| 453 | 27 | `static void forecast()` |  |

### 7. the electrolysers (lines 481-523)

| line | len | member | says |
|---:|---:|---|---|
| 483 | 40 | `static void electrolysers()` |  |

### 8. played months (lines 524-606)

| line | len | member | says |
|---:|---:|---|---|
| 527 | 44 | `static void held(Game g, String when)` | Every held figure that reads the load, against the bare reading of the standing buildings at the activity the month settled. |
| 572 | 10 | `static Game playedTown(String label)` |  |
| 583 | 23 | `static void played() throws Exception` |  |

### 9. the save (lines 607-674)

| line | len | member | says |
|---:|---:|---|---|
| 609 | 54 | `static void saved() throws Exception` |  |
| 665 | 9 | `static void strip(com.google.gson.JsonElement e, int[] taken)` | Every powerActivity and powerPlanned taken out of a save. |

