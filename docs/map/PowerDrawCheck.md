# PowerDrawCheck.java - 1,222 lines · 45 methods · 3 constants · harnesses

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

**Uses:** [Good](Good.md) (80), [Game](Game.md) (69), [BuildingsTemplate](BuildingsTemplate.md) (45), [Sector](Sector.md) (31), [HeavyIndustry](HeavyIndustry.md) (28), [PowerDraw](PowerDraw.md) (21), [PublicLicenceCheck](PublicLicenceCheck.md) (17), [Mining](Mining.md) (15), [BuildAdvice](BuildAdvice.md) (14), [ElectrolyserCheck](ElectrolyserCheck.md) (13), [Sectors](Sectors.md) (12), [CopperRefining](CopperRefining.md) (12), [Resource](Resource.md) (10), [OldMetal](OldMetal.md) (8), [GameFiles](GameFiles.md) (7), [CoalMining](CoalMining.md) (7), [MaterialsCheck](MaterialsCheck.md) (7), [Deposit](Deposit.md) (6), [LandManager](LandManager.md) (4), [CopperBufferCheck](CopperBufferCheck.md) (4), [Refining](Refining.md) (4), [BuildingManager](BuildingManager.md) (4), [FittingCheck](FittingCheck.md) (4), [UtilitiesHandler](UtilitiesHandler.md) (3), [GroundInputCheck](GroundInputCheck.md) (3), [RefineryViewCheck](RefineryViewCheck.md) (3), [CopperMining](CopperMining.md) (3), [Quarrying](Quarrying.md) (3), [CoalMiningCheck](CoalMiningCheck.md) (2), [CopperMiningCheck](CopperMiningCheck.md) (2)... and 7 more

## Sections

| line | section |
|---:|---|
| 87 | · the fixture |
| 162 | 1. the formula |
| 205 | 2. staffed, then idle |
| 268 | 3. no inputs |
| 313 | · the works whose buildings make their goods together |
| 366 | · what a works sells, what it takes at high voltage, and a flow good's shortfall |
| 418 | 4. staffing |
| 445 | 5. the power's own ratio |
| 565 | · a brownout raises no request |
| 827 | 6. the forecast |
| 857 | 7. the electrolysers |
| 907 | 8. played months |
| 990 | 9. the save |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 56 | `PowerDrawCheck.out` | `System.out` |  |
| 57 | `PowerDrawCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 60 | `PowerDrawCheck.SLOT` | `10` | The scratch folder's slot a city is saved in: never 1 to 9. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 55 | `static int fails, passes` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 1170 | **type** `public class PowerDrawCheck` | A building's power draw follows what it does: an idle works draws its standing share (PL1; PowerDraw, Sector.settleActivity()). |
| 62 | 5 | `static void check(String label, boolean ok, String shown)` |  |
| 68 | 1 | `static void check(String label, boolean ok)` |  |
| 70 | 3 | `static boolean near(double a, double b)` |  |
| 74 | 1 | `static void near(String label, double a, double b)` |  |
| 77 | 3 | `static void same(String label, double a, double b)` | To the bit. |
| 81 | 5 | `static void quietly(Runnable work)` |  |

### the fixture (lines 87-161)

| line | len | member | says |
|---:|---:|---|---|
| 90 | 12 | `static void staff(Game g, Sector s, double share)` | Every tier of a sector's posts filled at one share, its wage bill struck on it, and the city whole around it: its own rate and nobody else's. |
| 104 | 4 | `static void month(Game g)` | The market pass, which settles the month's activity, then the draws and the load it is billed and dispatched on (Game.nextMonth()'s order). |
| 109 | 6 | `static void books(Game g)` |  |
| 116 | 1 | `static UtilitiesHandler grid(Game g)` |  |
| 118 | 1 | `static BuildingsTemplate template(Game g, String name)` |  |
| 121 | 4 | `static double bare(Game g, Sector s, java.util.function.ToDoubleFunction<BuildingsTemplate> activity)` | The bare reading of a sector's draw: each of its buildings' standing share and the rest at the activity given, billed or not. |
| 127 | 4 | `static double settled(Game g, Sector s)` | ...and at the activity and the run the month settled, what each made itself netted off it. |
| 133 | 9 | `static double bareLoad(Game g, boolean planned)` | What every building in the city draws, each at its own sector's activity and a building of none whole: the load before a steam share or a saving. |
| 143 | 18 | `public static void main(String[] args) throws Exception` |  |

### 1. the formula (lines 162-204)

| line | len | member | says |
|---:|---:|---|---|
| 164 | 40 | `static void formula()` |  |

### 2. staffed, then idle (lines 205-267)

| line | len | member | says |
|---:|---:|---|---|
| 207 | 60 | `static void staffedThenIdle()` |  |

### 3. no inputs (lines 268-312)

| line | len | member | says |
|---:|---:|---|---|
| 270 | 36 | `static void noInputs()` |  |
| 308 | 4 | `static double rate(Sector s)` | A sector's operating rate with its power whole. |

### the works whose buildings make their goods together (lines 313-365)

| line | len | member | says |
|---:|---:|---|---|
| 315 | 50 | `static void together()` |  |

### what a works sells, what it takes at high voltage, and a flow good's shortfall (lines 366-417)

| line | len | member | says |
|---:|---:|---|---|
| 368 | 49 | `static void sold()` |  |

### 4. staffing (lines 418-444)

| line | len | member | says |
|---:|---:|---|---|
| 420 | 24 | `static void staffing()` |  |

### 5. the power's own ratio (lines 445-564)

| line | len | member | says |
|---:|---:|---|---|
| 447 | 19 | `static void brownout()` |  |
| 468 | 15 | `static Game ovens(String label, double power)` | A town with a coke oven battery, a blast furnace and a steel shop, three months on, its Iron & Steel staffed and powered as given and its month settled. |
| 485 | 4 | `static double made(Sector s, Good good)` | What a sector made of a good over its nameplate: sold, kept for its own works and shipped alike. |
| 490 | 72 | `static void ownPlant()` |  |
| 563 | 1 | `static double bought(Game g, Sector s)` |  |

### a brownout raises no request (lines 565-826)

| line | len | member | says |
|---:|---:|---|---|
| 568 | 9 | `static Game partMonth(String label, double power)` | The copper refinery of section 3 on a home demand for part of its rate, its month settled at a power ratio. |
| 579 | 12 | `static Game yardMonth(String label, double power)` | A scrap yard of section 3c on a quarter of its feed, its month settled at a power ratio. |
| 593 | 8 | `static void yardAgain(Game y, double power)` | ...and a second, all the old steel the yard takes arisen. |
| 602 | 104 | `static void asksNoMore()` |  |
| 711 | 115 | `static void shortFeeds()` | Goods of one ground, where the second's dig reads what the first left of it; a feed committed outside the market; and the crude a farm keeps: each at the whole, half and a tenth of its power, and every building asks f... |

### 6. the forecast (lines 827-856)

| line | len | member | says |
|---:|---:|---|---|
| 829 | 27 | `static void forecast()` |  |

### 7. the electrolysers (lines 857-906)

| line | len | member | says |
|---:|---:|---|---|
| 859 | 47 | `static void electrolysers()` |  |

### 8. played months (lines 907-989)

| line | len | member | says |
|---:|---:|---|---|
| 910 | 44 | `static void held(Game g, String when)` | Every held figure that reads the load, against the bare reading of the standing buildings at the activity the month settled. |
| 955 | 10 | `static Game playedTown(String label)` |  |
| 966 | 23 | `static void played() throws Exception` |  |

### 9. the save (lines 990-1222)

| line | len | member | says |
|---:|---:|---|---|
| 992 | 74 | `static void saved() throws Exception` |  |
| 1068 | 19 | `static void asLoaded(Game g, Game back, String when)` | A city's activities, and what its sectors draw, sell and are billed, against its loaded twin's, to the bit. |
| 1089 | 7 | `static void loadAsLoaded(Game g, Game back, String when)` | ...and the grid's figures. |
| 1098 | 14 | `static void nextMonth(Game g, Game back, String when)` | ...and the next month's bills and load. |
| 1114 | 31 | `static void founding() throws Exception` | A city saved in the month it was founded in, a works standing in it and one ordered, and the first month it is billed. |
| 1147 | 50 | `static void midMonth() throws Exception` | Cities saved in mid-month with a works ordered and one being fitted, and in the second one the city has bought out to pull down. |
| 1199 | 12 | `static void reload(Game g, String when)` | A city saved as it stands and loaded: its draw, its load and its next two months' bills are the unsaved one's, to the bit. |
| 1213 | 9 | `static void strip(com.google.gson.JsonElement e, int[] taken)` | Every powerActivity, powerPlanned and powerRun taken out of a save. |

