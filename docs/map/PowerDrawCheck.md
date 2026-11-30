# PowerDrawCheck.java - 1,077 lines · 43 methods · 3 constants · harnesses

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
>   5. the power's own ratio is not in what it asks for: a brownout lowers no
>      load and raises none, a works' order and its feed read as they are with
>      the power whole; what its own plant generates is what it made, so a
>      brownout cuts that;
>   6. the forecast reads the planned load, never under the load, and the bill
>      a unit is costed at is the run's and not the idle month's;
>   7. the electrolysers' saving is of what the works makes, and none idle;
>   8. played months, the held figures: after each, every figure that reads the
>      load is the bare sum at the activity the month settled - while a mine's
>      field runs out under it - the utility's bill is the load's, and the
>      money audit closes;
>   9. a save and a reload keep the activity, the run, the load, the draws and
>      the next month's bills, to the bit - after played months, in the
>      founding month, and in mid-month with a works ordered, one closing and
>      one being fitted - and a save from before PL1 draws whole: its bills as
>      it loads are the nameplate's, as they were before PL1.

**Uses:** [Game](Game.md) (63), [Good](Good.md) (62), [BuildingsTemplate](BuildingsTemplate.md) (41), [Sector](Sector.md) (32), [HeavyIndustry](HeavyIndustry.md) (25), [PowerDraw](PowerDraw.md) (21), [PublicLicenceCheck](PublicLicenceCheck.md) (17), [Mining](Mining.md) (15), [BuildAdvice](BuildAdvice.md) (14), [ElectrolyserCheck](ElectrolyserCheck.md) (13), [Sectors](Sectors.md) (11), [CopperRefining](CopperRefining.md) (10), [GameFiles](GameFiles.md) (7), [CoalMining](CoalMining.md) (7), [MaterialsCheck](MaterialsCheck.md) (7), [Resource](Resource.md) (5), [CopperBufferCheck](CopperBufferCheck.md) (4), [BuildingManager](BuildingManager.md) (4), [OldMetal](OldMetal.md) (4), [FittingCheck](FittingCheck.md) (4), [UtilitiesHandler](UtilitiesHandler.md) (3), [GroundInputCheck](GroundInputCheck.md) (3), [Refining](Refining.md) (3), [LandManager](LandManager.md) (2), [RefineryViewCheck](RefineryViewCheck.md) (2), [CoalMiningCheck](CoalMiningCheck.md) (2), [MoneyAudit](MoneyAudit.md) (2), [BuildingsStacks](BuildingsStacks.md) (2), [Founding](Founding.md) (2), [JobType](JobType.md) (1)... and 1 more

## Sections

| line | section |
|---:|---|
| 85 | · the fixture |
| 160 | 1. the formula |
| 203 | 2. staffed, then idle |
| 266 | 3. no inputs |
| 311 | · the works whose buildings make their goods together |
| 364 | · what a works sells, what it takes at high voltage, and a flow good's shortfall |
| 416 | 4. staffing |
| 443 | 5. the power's own ratio |
| 563 | · a brownout raises no request |
| 673 | 6. the forecast |
| 703 | 7. the electrolysers |
| 753 | 8. played months |
| 836 | 9. the save |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 54 | `PowerDrawCheck.out` | `System.out` |  |
| 55 | `PowerDrawCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 58 | `PowerDrawCheck.SLOT` | `10` | The scratch folder's slot a city is saved in: never 1 to 9. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 53 | `static int fails, passes` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 51 | 1027 | **type** `public class PowerDrawCheck` | A building's power draw follows what it does: an idle works draws its standing share (PL1; PowerDraw, Sector.settleActivity()). |
| 60 | 5 | `static void check(String label, boolean ok, String shown)` |  |
| 66 | 1 | `static void check(String label, boolean ok)` |  |
| 68 | 3 | `static boolean near(double a, double b)` |  |
| 72 | 1 | `static void near(String label, double a, double b)` |  |
| 75 | 3 | `static void same(String label, double a, double b)` | To the bit. |
| 79 | 5 | `static void quietly(Runnable work)` |  |

### the fixture (lines 85-159)

| line | len | member | says |
|---:|---:|---|---|
| 88 | 12 | `static void staff(Game g, Sector s, double share)` | Every tier of a sector's posts filled at one share, its wage bill struck on it, and the city whole around it: its own rate and nobody else's. |
| 102 | 4 | `static void month(Game g)` | The market pass, which settles the month's activity, then the draws and the load it is billed and dispatched on (Game.nextMonth()'s order). |
| 107 | 6 | `static void books(Game g)` |  |
| 114 | 1 | `static UtilitiesHandler grid(Game g)` |  |
| 116 | 1 | `static BuildingsTemplate template(Game g, String name)` |  |
| 119 | 4 | `static double bare(Game g, Sector s, java.util.function.ToDoubleFunction<BuildingsTemplate> activity)` | The bare reading of a sector's draw: each of its buildings' standing share and the rest at the activity given, billed or not. |
| 125 | 4 | `static double settled(Game g, Sector s)` | ...and at the activity and the run the month settled, what each made itself netted off it. |
| 131 | 9 | `static double bareLoad(Game g, boolean planned)` | What every building in the city draws, each at its own sector's activity and a building of none whole: the load before a steam share or a saving. |
| 141 | 18 | `public static void main(String[] args) throws Exception` |  |

### 1. the formula (lines 160-202)

| line | len | member | says |
|---:|---:|---|---|
| 162 | 40 | `static void formula()` |  |

### 2. staffed, then idle (lines 203-265)

| line | len | member | says |
|---:|---:|---|---|
| 205 | 60 | `static void staffedThenIdle()` |  |

### 3. no inputs (lines 266-310)

| line | len | member | says |
|---:|---:|---|---|
| 268 | 36 | `static void noInputs()` |  |
| 306 | 4 | `static double rate(Sector s)` | A sector's operating rate with its power whole. |

### the works whose buildings make their goods together (lines 311-363)

| line | len | member | says |
|---:|---:|---|---|
| 313 | 50 | `static void together()` |  |

### what a works sells, what it takes at high voltage, and a flow good's shortfall (lines 364-415)

| line | len | member | says |
|---:|---:|---|---|
| 366 | 49 | `static void sold()` |  |

### 4. staffing (lines 416-442)

| line | len | member | says |
|---:|---:|---|---|
| 418 | 24 | `static void staffing()` |  |

### 5. the power's own ratio (lines 443-562)

| line | len | member | says |
|---:|---:|---|---|
| 445 | 19 | `static void brownout()` |  |
| 466 | 15 | `static Game ovens(String label, double power)` | A town with a coke oven battery, a blast furnace and a steel shop, three months on, its Iron & Steel staffed and powered as given and its month settled. |
| 483 | 4 | `static double made(Sector s, Good good)` | What a sector made of a good over its nameplate: sold, kept for its own works and shipped alike. |
| 488 | 72 | `static void ownPlant()` |  |
| 561 | 1 | `static double bought(Game g, Sector s)` |  |

### a brownout raises no request (lines 563-672)

| line | len | member | says |
|---:|---:|---|---|
| 566 | 9 | `static Game partMonth(String label, double power)` | The copper refinery of section 3 on a home demand for part of its rate, its month settled at a power ratio. |
| 577 | 12 | `static Game yardMonth(String label, double power)` | A scrap yard of section 3c on a quarter of its feed, its month settled at a power ratio. |
| 590 | 82 | `static void asksNoMore()` |  |

### 6. the forecast (lines 673-702)

| line | len | member | says |
|---:|---:|---|---|
| 675 | 27 | `static void forecast()` |  |

### 7. the electrolysers (lines 703-752)

| line | len | member | says |
|---:|---:|---|---|
| 705 | 47 | `static void electrolysers()` |  |

### 8. played months (lines 753-835)

| line | len | member | says |
|---:|---:|---|---|
| 756 | 44 | `static void held(Game g, String when)` | Every held figure that reads the load, against the bare reading of the standing buildings at the activity the month settled. |
| 801 | 10 | `static Game playedTown(String label)` |  |
| 812 | 23 | `static void played() throws Exception` |  |

### 9. the save (lines 836-1077)

| line | len | member | says |
|---:|---:|---|---|
| 838 | 74 | `static void saved() throws Exception` |  |
| 914 | 19 | `static void asLoaded(Game g, Game back, String when)` | A city's activities, and what its sectors draw, sell and are billed, against its loaded twin's, to the bit. |
| 935 | 7 | `static void loadAsLoaded(Game g, Game back, String when)` | ...and the grid's figures. |
| 944 | 14 | `static void nextMonth(Game g, Game back, String when)` | ...and the next month's bills and load. |
| 960 | 40 | `static void founding() throws Exception` | A city saved in the month it was founded in, a works standing in it and one ordered, and the first month it is billed. |
| 1002 | 50 | `static void midMonth() throws Exception` | Cities saved in mid-month with a works ordered and one being fitted, and in the second one the city has bought out to pull down. |
| 1054 | 12 | `static void reload(Game g, String when)` | A city saved as it stands and loaded: its draw, its load and its next two months' bills are the unsaved one's, to the bit. |
| 1068 | 9 | `static void strip(com.google.gson.JsonElement e, int[] taken)` | Every powerActivity, powerPlanned and powerRun taken out of a save. |

