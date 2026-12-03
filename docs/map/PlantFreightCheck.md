# PlantFreightCheck.java - 338 lines · 16 methods · 2 constants · harnesses

`ham/citybuildersim/PlantFreightCheck.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The power plants' fuel pays its freight, through the game's own month (PFR1, 2026-12-02): the coal and oil the utility burns were drawn
> from the market with no buyer's row (Game.buyPowerFuel()), so no haul was paid, carried or counted in the fleet's need for them, and the
> planner priced the plants' coal at the mine. REV-PW1's low, left by PW1-R.
> 
> THE TIMING, which every section reads by. The fuel of month t-1's dispatch is drawn at the top of month t, in the same breath as the
> haul of month t-1's cargo (Game.startOfMonthUpdate(): buyPowerFuel() just before chargeFreight()), so the plants' fuel is billed at the
> shares in force while it moved, in the same haul as the works' cargo, and no row crosses a save. A harness reads the sectors' rows and
> the shares BEFORE the month that bills them runs, and Haulage's figures and the statements after it.
> 
> What this has to prove:
>   1. THE PLANTS' COAL FROM THE CITY'S OWN MINE IS HAULED: in a city that burns coal from its own mine and has no works buying coal,
>      the legs the haul bills exceed the sectors' own by the plants' legs (the plants' row, at the shares in force), the row holds what
>      the market drew for the city, and the utility pays a freight bill.
>   2. THE HAUL IS PAID TO THE CENT: the utility's freight is the Haulage, rail and port lines its row was billed, it is what Freight
>      booked from the plants (its bills less the sectors' lines), the utility's income falls by exactly it, and the money audit closes.
>   3. THE FLEET COUNTS THE PLANTS: the need holds the plants' fuel burned in the month last struck at the leg a received tonne weighs,
>      the deal holds a share for them, and the mine's coal sold to the plants is no longer counted as exported.
>   4. THE PLANNER PRICES THE FUEL DELIVERED: a plant's marginal cost a kWh, the merit order's and the planner's year, is the fuel at the city's price and the
>      haul of a unit of it (Haulage's leg price of a received tonne x the unit's tonnes), so the year the plants run is dearer by it.
>   5. COAL BOUGHT ABROAD TOO IS HAULED: a month the mine held half of what the book burns, the row holds both parts and the haul bills both.
> 
> Every expected figure is the model's own constant or getter; the fixture is PowerPriceCheck's coal town (the plants burn the coal of
> the city's own mine, and no works buys coal), and it CAUSES its condition: the harness asserts the plants bought coal at home before
> a section reads a figure.

**Uses:** [PowerPriceCheck](PowerPriceCheck.md) (23), [Good](Good.md) (21), [Haulage](Haulage.md) (11), [Game](Game.md) (6), [Trade](Trade.md) (6), [Freight](Freight.md) (5), [Sector](Sector.md) (5), [MoneyAudit](MoneyAudit.md) (5), [UtilitiesHandler](UtilitiesHandler.md) (3), [PortDivision](PortDivision.md) (3), [Traffic](Traffic.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [Sectors](Sectors.md) (1)

## Sections

| line | section |
|---:|---|
| 71 | THE FIXTURE |
| 152 | MAIN |
| 171 | · 1 |
| 194 | · 2 |
| 253 | · 3 |
| 288 | · 4 |
| 317 | · 5 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `PlantFreightCheck.MONTHS_TO_COAL` | `24` | The most months a town is played past its warm-up while it waits for the plants to buy coal at home, before the fixture is called wrong. |
| 45 | `PlantFreightCheck.TO_THE_CENT` | `1e-9` | How near two money figures that are one sum two ways must be, of the larger. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `static int fails` |  |
| 78 | `PowerPriceCheck.Step step` | PowerPriceCheck's step: the book the fuel was struck from, the units drawn at home and abroad. |
| 80 | `final double[] rail` | Before: the shares in force while the cargo moved, by good, and the city's own bulk's. |
| 81 | `double home, quay` |  |
| 83 | `double sectorsLegs, sectorsCoalHome, sectorsCoalExported` | Before: the sectors' own legs at those shares, summed over Haulage.legTonnes(); the coal the sectors' rows hold bought at home and shipped. |
| 85 | `double plantsLegs, rowLocal, rowImported` | After: the plants' row's legs at those shares (Haulage.legTonnes() of the row), and the units it holds. |
| 87 | `double tonnes, carried, need, sectorsNeed, plantsNeed` | After: Haulage's tonnes billed, carried and need, the need the sectors' own nameplates make, and the part of it that is the plants'. |
| 89 | `double freight` | After: the utility's freight paid, and by what it was billed as. |
| 90 | `Map<String, Double> freightBy` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 302 | **type** `public class PlantFreightCheck` | The power plants' fuel pays its freight, through the game's own month (PFR1, 2026-12-02): the coal and oil the utility burns were drawn from the market with no buyer's row (Game.buyPowerFuel()), so no haul was paid, c... |
| 47 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 53 | 1 | `static void check(String label, boolean ok)` |  |
| 56 | 3 | `static boolean near(double a, double b, double tol)` | Whether two figures agree to tol of the larger. |
| 60 | 1 | `static String f(double v)` |  |
| 62 | 4 | `static void section(String title)` |  |
| 67 | 3 | `static void sectionEnd()` |  |

### THE FIXTURE (lines 71-151)

| line | len | member | says |
|---:|---:|---|---|
| 76 | 16 | **type** `static final class Month` | One month run: what stood before the haul billed it, and what Haulage and the statements held after. |
| 94 | 9 | `static double sectorsLegs(Game g, Month m)` | The sectors' own city-leg tonnes of the rows they hold now, at the month's shares: what the haul of the next month bills them, the plants apart. |
| 105 | 30 | `static Month month(PowerPriceCheck.City c)` | Runs one month of a city, reading the sectors' rows and the shares before it and Haulage and the utility after. |
| 137 | 6 | `static PowerPriceCheck.City town()` | The coal town played until the plants have bought coal at home: the warm-up, then months until a month's draw was bought of the mine. |
| 145 | 6 | `static double sectorsLines(Game g, String what)` | What the sectors' statements were billed under one name this month, summed over every sector but Freight. |

### MAIN (lines 152-170)

| line | len | member | says |
|---:|---:|---|---|
| 156 | 14 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 171-193)

| line | len | member | says |
|---:|---:|---|---|
| 173 | 20 | `static void hauled(PowerPriceCheck.City c, Month m)` |  |

### 2 (lines 194-252)

| line | len | member | says |
|---:|---:|---|---|
| 196 | 56 | `static void paid(PowerPriceCheck.City c, Month m)` |  |

### 3 (lines 253-287)

| line | len | member | says |
|---:|---:|---|---|
| 255 | 32 | `static void counted(PowerPriceCheck.City c, Month m)` |  |

### 4 (lines 288-316)

| line | len | member | says |
|---:|---:|---|---|
| 290 | 26 | `static void delivered(PowerPriceCheck.City c)` |  |

### 5 (lines 317-338)

| line | len | member | says |
|---:|---:|---|---|
| 319 | 19 | `static void both(PowerPriceCheck.City c)` |  |

