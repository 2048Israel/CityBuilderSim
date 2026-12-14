# ElectrolyserCheck.java - 507 lines · 24 methods · 4 constants · harnesses

`ham/citybuildersim/ElectrolyserCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Electrolysis at 46 kWh a kilogram (R6d, FE10: the US energy department's target for a PEM system, 55 today; projected 2034, window 2031-2037): the Hydrogen
> Steel Works' piece of equipment, the 46 kWh electrolyser, and what a works that has it draws from the grid.
> 
> WHY. The row changes one figure of FE4's works, the grid's power a tonne of steel, and nothing else, so everything it can get wrong is a number: which
> works carry the piece (EquipmentForms counts them from the stacks), how much each saves (the chemistry's 54 kg of hydrogen a tonne of iron at 9 kWh less
> each), and where that saving is taken off (HeavyIndustry's draw, which EconomyManager sets each month from the templates and which has to keep the saving
> across that setting). It must also change nothing where the piece does not exist: a city founded today's way never knows a near-future row, and a 1900
> city before the row's date has no works with it. Each figure is held to the model's own constants (HeavyIndustry.HYDROGEN_KG_A_TONNE,
> ELECTROLYSIS_KWH_A_KG and ELECTROLYSIS_KWH_A_KG_FE10, HydroSites.KWH_PER_UNIT, LicenceFees.SHARE), never a number typed here, and each condition is
> caused from both sides: the month before and the month of the row's date, a works with the piece and a works without it, power dear and power cheap, a
> city founded the 1900 way and one founded today's.
> 
> What this has to prove:
> 
>   1. THE ROW AND ITS DIALS: the works carries the "electrolyser" piece, since FE10 and ending ELECTROLYSERS; the saving a tonne is the chemistry's kilograms
>      at the nine kilowatt-hours the target takes off each, 0.486 MWh, less than the works' whole 3.48; what a works saves in the game's units is its steel a
>      month at that saving; the template's own draw is HYDROGEN_MWH_A_TONNE's, unchanged by the piece
>   2. THE ENTRY: FE10 is a projected engineering equipment row, its date inside its window and after history's end, needing FE4 (which is dated before it),
>      a near-future row, patented; the piece is known from its month and not before, a month inside the window
>   3. KNOWN IN ITS WINDOW AND NOT BEFORE: in a 1900 city with works standing, the month before FE10 the piece is NOT_KNOWN and no works carries it; at
>      FE10's month it is known and priced; a city whose research found FE10 sooner knows it from the month it found it
>   4. ITS kWh READ BY FE4'S WORKS: with some of the works fitted, Heavy Industry's draw is the works' draws less the saving of each fitted works, the
>      same after EconomyManager sets the draw again, and after months are played; a works fitted draws HYDROGEN_MWH_A_TONNE less the saving a tonne of its
>      steel; none fitted, the buildings' own figure to the bit; a count that comes back takes the saving off again
>   5. THE SAVING AGAINST THE MODEL'S OWN CONSTANTS: the piece's gross gain is the units it saves at the unit's price; its verdict is PAYS exactly where
>      the gain earns the cost back over the piece's life and carries the interest hurdle, the break-even tariff read off the verdict's own cost, factor and
>      hurdle: past it the verdict is PAYS, short of it NOT_YET
>   6. A CITY FOUNDED BEFORE THE WINDOW, AND ONE FOUNDED TODAY'S WAY, ARE UNTOUCHED: the 1900 city a month before FE10 draws the buildings' figure to
>      the bit; a city founded today's way, past FE10's month, with works standing and every count reading fitted, draws it too and carries no works with the
>      piece, even where a count is put on its stack by hand
>   7. THE GRID IS SIZED ON WHAT IS DRAWN (REV-R6d P1): the utility's demand and the draw it invoices fall by the saving of the works that have the piece,
>      the same units the sector's own bill falls by; with the grid's supply between the two demands, the fitted city is fully served and the same
>      city with the piece off its works is rationed (the energy ratio under 1), the sector's ratio left free, never forced; a city before the window
>      and one founded today's way have no saving to hand the grid
> 
> Every fixture is HydrogenSteelCheck.town1900(), a city founded the 1900 way with its clock at FE4's month, its works placed by hand and said over by
> unfitTheFounding(), in a GameFiles.scratch() directory (no save slot is written); its clock is moved by ResearchCheck.atMonth() where a date is the premise.

**Uses:** [HeavyIndustry](HeavyIndustry.md) (39), [EquipmentFit](EquipmentFit.md) (30), [Game](Game.md) (20), [ResearchCatalog](ResearchCatalog.md) (12), [BuildingsStacks](BuildingsStacks.md) (8), [BuildingsTemplate](BuildingsTemplate.md) (8), [Equipment](Equipment.md) (7), [LicenceFees](LicenceFees.md) (7), [BuildingManager](BuildingManager.md) (5), [PowerDispatch](PowerDispatch.md) (5), [Good](Good.md) (4), [PolicyDates](PolicyDates.md) (4), [HydrogenSteelCheck](HydrogenSteelCheck.md) (3), [HydroSites](HydroSites.md) (3), [ResearchCheck](ResearchCheck.md) (2), [CityCalendar](CityCalendar.md) (1), [ResearchViewCheck](ResearchViewCheck.md) (1), [SpreadPlanner](SpreadPlanner.md) (1), [EquipmentCheck](EquipmentCheck.md) (1), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1), [SubstationCheck](SubstationCheck.md) (1), [Substations](Substations.md) (1)

**Used by (1):** [PowerDrawCheck](PowerDrawCheck.md)

## Sections

| line | section |
|---:|---|
| 149 | 1. the row and its dials |
| 184 | 2. the entry |
| 205 | 3. known in its window and not before |
| 243 | 4. its kWh read by FE4's works |
| 288 | 5. the saving against the model's own constants |
| 372 | 7. the grid is sized on what is drawn |
| 450 | 6. before the window, and today's way |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 56 | `ElectrolyserCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 57 | `ElectrolyserCheck.PIECE` | `"electrolyser"` |  |
| 59 | `ElectrolyserCheck.WORKS` | `3` | The works section 3 to 5 stand: enough that "some of them" is more than none and less than all. |
| 375 | `ElectrolyserCheck.GRID_WORKS` | `6` | The works section 7 stands: enough that the saving of all of them is a good part of a Coal Power Plant. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 53 | `static int fails` |  |
| 54 | `static int passes` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 51 | 457 | **type** `public class ElectrolyserCheck` | Electrolysis at 46 kWh a kilogram (R6d, FE10: the US energy department's target for a PEM system, 55 today; projected 2034, window 2031-2037): the Hydrogen Steel Works' piece of equipment, the 46 kWh electrolyser, and... |
| 61 | 4 | `static void check(String label, boolean ok)` |  |
| 66 | 4 | `static void check(String label, boolean ok, String found)` |  |
| 71 | 3 | `static void near(String label, double actual, double expected, double tolerance)` |  |
| 75 | 5 | `static void quietly(Runnable r)` |  |
| 82 | 3 | `static void play(Game g, int months)` | One press of the clock, quietly. |
| 87 | 3 | `static int fe10()` | FE10's month in history: the model's own, never a literal. |
| 91 | 3 | `static void at(Game g, int month)` |  |
| 95 | 3 | `static BuildingsStacks works(Game g)` |  |
| 99 | 3 | `static Equipment piece(Game g)` |  |
| 104 | 11 | `static Game city(String label, int n)` | A 1900 city at FE4's month with `n` Hydrogen Steel Works placed by hand and every piece unfitted on them; the sector billed one unit of power a unit at the grid's whole ratio, so that its bill is its draw. |
| 116 | 7 | `static void billAtOne(Game g)` |  |
| 125 | 3 | `static double raw(Game g)` | What the buildings' templates sum to for Heavy Industry, in units: every works it has standing at the draw its template bills (EconomyManager's own sum), whatever the played months have added. |
| 130 | 4 | `static double draw(Game g)` | Heavy Industry's draw in units: its bill at one unit of power a unit and the grid's whole ratio and the mean season. |
| 135 | 13 | `public static void main(String[] args) throws Exception` |  |

### 1. the row and its dials (lines 149-183)

| line | len | member | says |
|---:|---:|---|---|
| 151 | 32 | `static void one()` |  |

### 2. the entry (lines 184-204)

| line | len | member | says |
|---:|---:|---|---|
| 186 | 18 | `static void two()` |  |

### 3. known in its window and not before (lines 205-242)

| line | len | member | says |
|---:|---:|---|---|
| 207 | 35 | `static void three(Game g)` |  |

### 4. its kWh read by FE4's works (lines 243-287)

| line | len | member | says |
|---:|---:|---|---|
| 245 | 42 | `static void four(Game g)` |  |

### 5. the saving against the model's own constants (lines 288-371)

| line | len | member | says |
|---:|---:|---|---|
| 290 | 74 | `static void five()` |  |
| 365 | 6 | `static double twice(Game g, BuildingsTemplate t, Equipment e, double price)` |  |

### 7. the grid is sized on what is drawn (lines 372-449)

| line | len | member | says |
|---:|---:|---|---|
| 378 | 4 | **type** `record Grid(double demand, double billed, double ratio, double drawn, PowerDispatch.Month month)` | The city's demand, the draw invoiced, the grid's ratio and the sector's own draw, as a counted state leaves them; and the merit order's month (PW1), its half-blocks' loads. |
| 380 | 1 | `double peak()` _(in ElectrolyserCheck.Grid)_ | The peak block's load, the losses in: what a grid must carry to serve the month whole (PW1, PowerDispatch). |
| 389 | 19 | `static Grid grid(Game g, long fitted, double supply)` | The city with `fitted` of the works carrying the piece: the counts set, the forms said, the services updated and, where `supply` is a number, the grid's production written over the buildings' so that it is exactly tha... |
| 409 | 40 | `static void seven()` |  |

### 6. before the window, and today's way (lines 450-507)

| line | len | member | says |
|---:|---:|---|---|
| 452 | 55 | `static void six()` |  |

