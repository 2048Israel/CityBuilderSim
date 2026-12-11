# SectorFlowCheck.java - 498 lines · 18 methods · 4 constants · harnesses

`ham/citybuildersim/SectorFlowCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The flow (0.7.30): SectorFlow's figures - what went into each business,
> what its plant made of it and what held it back, and what came out - held
> to the model's own reads in a played city.
> 
> WHY. The Sectors screen's Operations page draws a business as inputs →
> the plant → outputs since 0.7.30, with the money on every row and the
> plant's six throttles as a cascade down to the rate it runs at. A row whose
> money did not add up to the income statement's line, a cascade that ended
> somewhere other than the operating rate, or a rate drawn over a sector
> with nothing standing (the old page's "Running at 43%" in red over three
> empty sectors) would be a confident wrong picture. The screen is checked
> by eye; this holds what it is drawn from.
> 
> What this has to prove:
>   1. THE MONEY ADDS UP: each sector's inputs - goods and services - come to
>      the statement's inputs line, and its outputs - goods and work billed -
>      to its revenue, to the cent; and both are the SectorBooks month's.
>   2. THE CASCADE IS THE RATE: the six throttles are the sector's own, each
>      step is the product of those before it, and the last is
>      getOperatingRate() to the bit.
>   3. NOTHING STANDING HAS NO RATE: a sector with no building has a plant
>      of none, no rate and no lowest throttle, and its operations page says
>      "no plant standing" where it read a rate; the page's note names all
>      six throttles and says they multiply.
>   4. THE UNITS ARE THE PRODUCTION ROWS, read without creating any; a
>      seller-priced good's capacity is the Build group's note.
>   5. AFTER A LOAD the units are not counted until a month runs (the rows
>      are not saved), and the money, which is, is the same money.
>   6. THE PAGE IS THE BLOCK AND THE SECTOR'S OWN LINES: operations() is
>      plantLines() then ownLines() for the sectors that keep the block, and
>      ownLines() alone for the seven that replace it.
>   7. POWER SOLD is a home revenue row with no good or units, in every
>      sector whose works generate a surplus; absent when nothing is paid,
>      and preserved with the statement through a save and load.
> 
> Every fixture causes its condition.

**Uses:** [SectorFlow](SectorFlow.md) (33), [Game](Game.md) (23), [Sector](Sector.md) (23), [BuildingsTemplate](BuildingsTemplate.md) (8), [GameFiles](GameFiles.md) (6), [Good](Good.md) (5), [Sectors](Sectors.md) (3), [Formats](Formats.md) (3), [BuildCard](BuildCard.md) (3), [UtilitiesHandler](UtilitiesHandler.md) (3), [LongPlaytest](LongPlaytest.md) (2), [BuildingManager](BuildingManager.md) (2), [PowerDispatch](PowerDispatch.md) (2), [PowerDrawCheck](PowerDrawCheck.md) (2), [Founding](Founding.md) (1), [PriceLevel](PriceLevel.md) (1), [HeavyIndustry](HeavyIndustry.md) (1), [TempDirs](TempDirs.md) (1), [SectorBooks](SectorBooks.md) (1), [BuildAdvice](BuildAdvice.md) (1), [MaterialsCheck](MaterialsCheck.md) (1), [HydroCheck](HydroCheck.md) (1), [SubstationCheck](SubstationCheck.md) (1), [JobType](JobType.md) (1)

## Sections

| line | section |
|---:|---|
| 147 | 1. THE MONEY |
| 170 | 2. THE CASCADE |
| 203 | 3. NOTHING STANDING |
| 226 | 4. THE UNITS |
| 271 | 5. AFTER A LOAD |
| 299 | 6. THE PAGE |
| 316 | 7. POWER SOLD |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 64 | `SectorFlowCheck.CENT` | `1e-5` | Money is in thousands, so this is a cent. |
| 106 | `SectorFlowCheck.ORDERS` | `{ { "House", "400" }, { "Convenience Store", "12" }, { "Diner", "2" }, { "Con...` | The fixture's orders, and whether each went on site. |
| 112 | `SectorFlowCheck.built` | `new java.util.LinkedHashMap<>()` | ...whether each went on site, as city() found it. |
| 319 | `SectorFlowCheck.POWER_FILL` | `1` | Full staffed inputs through PL1's native market fixture operations (PowerDrawCheck.staff()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `static int fails` |  |
| 55 | `static PrintStream out` |  |
| 56 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 52 | 447 | **type** `public class SectorFlowCheck` | The flow (0.7.30): SectorFlow's figures - what went into each business, what its plant made of it and what held it back, and what came out - held to the model's own reads in a played city. |
| 58 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 66 | 5 | `static void quietly(Runnable r)` |  |
| 80 | 24 | `static Game city(Path root)` | A played city with a bit of every chain in it - homes, shops and a diner; bakeries; a mine, a foundry and a fabrication shop; builders; power, water, roads and a rail spur, so the shippers pay a railway for haulage, a... |
| 114 | 19 | `public static void main(String[] args) throws Exception` |  |
| 135 | 11 | `static void printCity(Game g)` | The city as the flow reads it, for the record. |

### 1. THE MONEY (lines 147-169)

| line | len | member | says |
|---:|---:|---|---|
| 149 | 20 | `static void theMoney(Game g)` |  |

### 2. THE CASCADE (lines 170-202)

| line | len | member | says |
|---:|---:|---|---|
| 172 | 30 | `static void theCascade(Game g)` |  |

### 3. NOTHING STANDING (lines 203-225)

| line | len | member | says |
|---:|---:|---|---|
| 205 | 20 | `static void nothingStanding(Game g)` |  |

### 4. THE UNITS (lines 226-270)

| line | len | member | says |
|---:|---:|---|---|
| 228 | 42 | `static void theUnits(Game g)` |  |

### 5. AFTER A LOAD (lines 271-298)

| line | len | member | says |
|---:|---:|---|---|
| 273 | 25 | `static void afterALoad(Path root, Game g)` |  |

### 6. THE PAGE (lines 299-315)

| line | len | member | says |
|---:|---:|---|---|
| 301 | 14 | `static void thePage(Game g)` |  |

### 7. POWER SOLD (lines 316-498)

| line | len | member | says |
|---:|---:|---|---|
| 322 | 75 | `static void powerSales(Path root)` | Finished generating works and enough demand to pay them, independent of the investors' building decisions. |
| 399 | 19 | `static void powerCapacity(Game g, BuildingsTemplate plant)` | Physical supply and wires cover the standing draw even at the worst season; hydro has water as well as a cap. |
| 420 | 14 | `static void settlePowerWorks(Game g, Map<String, Double> catalogue)` | PL1's actual production pass, then the native dispatch and book, with explicit staffed fixture inputs. |
| 436 | 5 | `static void handPowerBook(Game g)` | The same struck-book hand-off as SimulationEngine.updateEconomy(), never a substituted price. |
| 442 | 13 | `static Map<String, Double> powerSnapshot(Game g, Map<String, Double> catalogue, String phase)` |  |
| 457 | 27 | `static void powerRows(Game g, Map<String, Double> surplus, String phase, boolean paid)` | Check the row contract and the two revenue totals the Operations and Income pages read. |
| 486 | 11 | `static void reloadPower(Game g, GameFiles files, Map<String, Double> surplus, boolean paid)` | Statement power sales survive a load even though the production rows and live surplus do not. |

