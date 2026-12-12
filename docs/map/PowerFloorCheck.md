# PowerFloorCheck.java - 260 lines · 16 methods · 5 constants · harnesses

`ham/citybuildersim/PowerFloorCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The order floors count the power a run saves (PWF1, 2026-12-02). Since PL1 a works' power bill follows what it makes (PowerDraw: a standing
> share of its draw that is there whatever it makes, the rest in proportion to its activity), so the running part of its power is a cost a month
> not run saves, as its inputs are. Two rules still left it out of the line they run to: Sector.flowCostPerUnit() (THE ORDER, FL1), under which a
> flow good is ordered for export while its net price covers its inputs' cost, and Refining's run rule (THE RUN), under which the refinery runs a
> barrel more while its products cover the crude and the units' other costs. Sector.runPowerCost() is that power, and both now read it.
> 
> What this has to prove:
>   1. THE SMELTER'S FLOOR COUNTS ITS RUN'S POWER: in a sector of Copper Smelters and no Electrolytic Refinery (the anode has no captive use, all
>      of it is export spare) flowCostPerUnit(ANODE) is dearer than the same with the power prices at nothing by the smelters' runPowerCost() over
>      the anode they make at nameplate. A net export price between the floor without the power and the floor with it orders NONE of the anode
>      for export (and no concentrate: the order is what the smelters run to); at one over both, the whole spare.
>   2. THE REFINERY'S RUN COUNTS ITS POWER: runPrices().perTonne() is dearer than the same with the power prices at nothing by the refinery's
>      runPowerCost() over its nameplate crude. At a crude price where the first barrel's products beat the crude and the vans but not the power
>      the run is none (RunStop.FIRST); at one where they beat all three it runs the whole nameplate. Both margins of it.
> 
> Every expected figure is the model's own getter, and the prices that put a good between two floors are CAUSED from the two figures the
> model gives (the floor with and without the power; the first barrel's value from RunVerdict.first()), never moved to get green. The cities are
> scratch ones (GameFiles.scratch) and play no month: a city no month has run has struck no book, so each fixture strikes the founding's tariff
> into the sectors (UtilitiesHandler.FOUNDING_TARIFF), and the sector's own prices are put to nothing and back around each read.

**Uses:** [Good](Good.md) (13), [Refining](Refining.md) (13), [BuildingsTemplate](BuildingsTemplate.md) (7), [Sector](Sector.md) (5), [Game](Game.md) (4), [CopperRefining](CopperRefining.md) (4), [BuildingManager](BuildingManager.md) (3), [GoodsMarket](GoodsMarket.md) (2), [PowerDraw](PowerDraw.md) (2), [UtilitiesHandler](UtilitiesHandler.md) (1), [GameFiles](GameFiles.md) (1), [RefineryCheck](RefineryCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 83 | THE HELPERS |
| 123 | 1. THE SMELTER |
| 206 | 2. THE REFINERY |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `PowerFloorCheck.out` | `System.out` |  |
| 37 | `PowerFloorCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 40 | `PowerFloorCheck.SMELTERS` | `2` | How many Copper Smelters the first section stands, more than one so that the count standing is what the sum multiplies by. |
| 43 | `PowerFloorCheck.TO_THE_BIT` | `1e-9` | How near two figures that are one sum two ways must be, of the larger. |
| 87 | `PowerFloorCheck.NO_POWER` | `{ 0, 0, 0 }` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 229 | **type** `public class PowerFloorCheck` | The order floors count the power a run saves (PWF1, 2026-12-02). |
| 45 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 51 | 1 | `static void check(String label, boolean ok)` |  |
| 54 | 3 | `static boolean near(double a, double b, double tol)` | Whether two figures agree to tol of the larger. |
| 58 | 1 | `static String f(double v)` |  |
| 60 | 4 | `static void section(String title)` |  |
| 65 | 3 | `static void sectionEnd()` |  |
| 69 | 4 | `static void quietly(Runnable r)` |  |
| 74 | 8 | `public static void main(String[] args)` |  |

### THE HELPERS (lines 83-122)

| line | len | member | says |
|---:|---:|---|---|
| 90 | 4 | `static void foundingBook(Game g)` | Strikes the founding's book into the sectors: a city no month has run has no struck price, so no power bill, and a run's power is nothing to read. |
| 96 | 3 | `static double[] struck(Sector s, BuildingsTemplate light, BuildingsTemplate heavy)` | The sector's three struck power prices a kW a month - commerce, industry, the works' surplus - read through a template of each class. |
| 101 | 8 | `static double atPrices(Sector s, double[] was, double[] now, DoubleSupplier read)` | What `read` says with the sector's power prices at `now`, the prices put back as they were `was`. |
| 111 | 11 | `static void netExportAt(GoodsMarket m, Good g, double target)` | Sets a good's world prices so that what an exporter nets of a unit is `target`: the band as wide as the literal's, its floor found by bisection (the net price rises with the floor). |

### 1. THE SMELTER (lines 123-205)

| line | len | member | says |
|---:|---:|---|---|
| 128 | 8 | `static double[] orders(CopperRefining cr)` | The anode's order the smelters place this month: its share of nameplate and the concentrate bid, as planOrders() decides them. |
| 137 | 68 | `static void smelter()` |  |

### 2. THE REFINERY (lines 206-260)

| line | len | member | says |
|---:|---:|---|---|
| 211 | 3 | `static Refining.RunPrices at(Refining.RunPrices p, double crude, double perTonne)` | The run's prices as they stand with the crude at `crude` a tonne, the wells' and the city's take of petrol, diesel and lubricants out of it (the first barrel is the one weighed) and `perTonne` for the rest. |
| 215 | 45 | `static void refinery()` |  |

