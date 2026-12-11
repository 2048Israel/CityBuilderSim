# PlantFreightCheck.java - 608 lines · 24 methods · 6 constants · harnesses

`ham/citybuildersim/PlantFreightCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The power plants' fuel pays its freight, through the game's own month (PFR1, 2026-12-02): the coal and oil the utility burns were drawn
> from the market with no buyer's row (Game.buyPowerFuel()), so no haul was paid, carried or counted in the fleet's need for them, and the
> planner priced the plants' coal at the mine. REV-PW1's low, left by PW1-R.
> 
> THE TIMING, which every section reads by. The fuel of month t-1's dispatch is drawn at the top of month t, in the same breath as the
> haul of month t-1's cargo (Game.startOfMonthUpdate(): buyPowerFuel() just before chargeFreight()), so the plants' fuel is billed at the
> shares in force while it moved, in the same haul as the works' cargo, and no row crosses a save. A harness reads the sectors' rows and
> the shares BEFORE the month that bills them runs, and Haulage's figures and the statements after it.
> These modern coal fixtures assert that automatic building, historical forms and pending demolitions cannot change their nameplates
> before the haul. Nameplate quantities are held before it too: construction can open a shop after the haul. The held quantities are weighed by
> Haulage.nameplateNeed() after the haul has struck its trade shares; closing nameplates belong to the next haul.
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
>   6. A SHORT FLEET CARRIES THE PLANTS FIRST AND WHOLE (REV-PFR1 item 2): in a town whose plants' coal is the largest standing demand,
>      a fleet cut short of the standing deals the plants a literal 1 and the mine the shortfall, and the next haul bills the plants all
>      their legs and the mine its cut share, the money conserving. Dealt like a works, the plants took the shortfall and moved free.
>   7. THE PLANTS' FUEL PAST THE TRUCKS IS HIRED OUTSIDE (REV-PFR1 P2): a fleet of half the plants' standing demand carries its capacity, all of it
>      the plants', and no sector's; the rest of their legs is billed at the same tonne's price as outside haulage, paid abroad: its own TRADE line
>      in the money audit, which closes, and a service in the trade record's bridge to the accounts (TradeFoot).
> 
> Every expected figure is the model's own constant or getter; the fixture is PowerPriceCheck's coal town (the plants burn the coal of
> the city's own mine, and no works buys coal), and it CAUSES its condition: the harness asserts the plants bought coal at home before
> a section reads a figure.

**Uses:** [Good](Good.md) (39), [PowerPriceCheck](PowerPriceCheck.md) (37), [Haulage](Haulage.md) (25), [Trade](Trade.md) (14), [Game](Game.md) (12), [Sector](Sector.md) (11), [MoneyAudit](MoneyAudit.md) (10), [Freight](Freight.md) (8), [UtilitiesHandler](UtilitiesHandler.md) (3), [PortDivision](PortDivision.md) (3), [Sectors](Sectors.md) (3), [BuildingsStacks](BuildingsStacks.md) (2), [Traffic](Traffic.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [TradeFoot](TradeFoot.md) (2), [BuildingManager](BuildingManager.md) (1), [Shipper](Shipper.md) (1), [PartnersCheck](PartnersCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 80 | THE FIXTURE |
| 197 | MAIN |
| 219 | · 1 |
| 242 | · 2 |
| 301 | · 3 |
| 337 | · 3b |
| 387 | · 4 |
| 416 | · 5 |
| 438 | · 6 |
| 557 | · 7 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 51 | `PlantFreightCheck.MONTHS_TO_COAL` | `24` | The most months a town is played past its warm-up while it waits for the plants to buy coal at home, before the fixture is called wrong. |
| 54 | `PlantFreightCheck.TO_THE_CENT` | `1e-9` | How near two money figures that are one sum two ways must be, of the larger. |
| 447 | `PlantFreightCheck.PLANTS_LARGEST_ASK` | `0.45` | The houses' draw in section 6's and 7's towns, a share of a Coal Power Plant's output (PowerPriceCheck.town()'s ask): the plants' coal the largest standing demand on the trucks, the mine still exporting the rest (40,5... |
| 450 | `PlantFreightCheck.SHORT_OF_MINE` | `0.5` | The part of the mine's standing demand section 6's fleet is cut short by: half, so a deal that served the plants first cuts the mine and leaves it some. |
| 457 | `PlantFreightCheck.OPENING_MONTHS` | `3` | The months 3b waits at most for its store to open after the haul: a month that orders the builders' own depot can hand it all the crews' work first (BuildingManager, THE BUILDERS' OWN DEPOTS FIRST), the store's last p... |
| 560 | `PlantFreightCheck.FLEET_OF_PLANTS` | `0.5` | The part of the plants' standing demand section 7's fleet holds: half, so the plants' fuel alone passes what the trucks could carry (REV-PFR1 P2). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 48 | `static int fails` |  |
| 86 | `final double[] input` |  |
| 87 | `final boolean[] captive` |  |
| 108 | `PowerPriceCheck.Step step` | PowerPriceCheck's step: the book the fuel was struck from, the units drawn at home and abroad. |
| 110 | `final double[] rail` | Before: the shares in force while the cargo moved, by good, and the city's own bulk's. |
| 111 | `double home, quay` |  |
| 113 | `double sectorsLegs, sectorsCoalHome, sectorsCoalExported` | Before: the sectors' own legs at those shares, summed over Haulage.legTonnes(); the coal the sectors' rows hold bought at home and shipped. |
| 115 | `double plantsLegs, rowLocal, rowImported` | After: the plants' row's legs at those shares (Haulage.legTonnes() of the row), and the units it holds. |
| 117 | `double tonnes, carried, need, sectorsNeed, plantsNeed` | After: Haulage's tonnes billed, carried and need, the held sectors' nameplates at the haul's trade weights, and the plants' part. |
| 118 | `final Map<String, Double> sectorsNeedBy` |  |
| 120 | `double freight` | After: the utility's freight paid, and by what it was billed as. |
| 121 | `Map<String, Double> freightBy` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 46 | 563 | **type** `public class PlantFreightCheck` | The power plants' fuel pays its freight, through the game's own month (PFR1, 2026-12-02): the coal and oil the utility burns were drawn from the market with no buyer's row (Game.buyPowerFuel()), so no haul was paid, c... |
| 56 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 62 | 1 | `static void check(String label, boolean ok)` |  |
| 65 | 3 | `static boolean near(double a, double b, double tol)` | Whether two figures agree to tol of the larger. |
| 69 | 1 | `static String f(double v)` |  |
| 71 | 4 | `static void section(String title)` |  |
| 76 | 3 | `static void sectionEnd()` |  |

### THE FIXTURE (lines 80-196)

| line | len | member | says |
|---:|---:|---|---|
| 85 | 19 | **type** `static final class Nameplate extends Sector` | The nameplate quantities that stood before the haul, with its later trade weights applied by the real Haulage method. |
| 89 | 10 | `Nameplate(Sector s)` _(in PlantFreightCheck.Nameplate)_ |  |
| 100 | 1 | `public double getInputAtCapacity(Good g)` _(in PlantFreightCheck.Nameplate)_ |  |
| 101 | 1 | `public double getCapacity(Good g)` _(in PlantFreightCheck.Nameplate)_ |  |
| 102 | 1 | `public boolean captive(Good g)` _(in PlantFreightCheck.Nameplate)_ |  |
| 106 | 17 | **type** `static final class Month` | One month run: what stood before the haul billed it, and what Haulage and the statements held after. |
| 125 | 9 | `static double sectorsLegs(Game g, Month m)` | The sectors' own city-leg tonnes of the rows they hold now, at the month's shares: what the haul of the next month bills them, the plants apart. |
| 136 | 44 | `static Month month(PowerPriceCheck.City c)` | Runs one month of a city, reading the sectors' rows and the shares before it and Haulage and the utility after. |
| 182 | 6 | `static PowerPriceCheck.City town()` | The coal town played until the plants have bought coal at home: the warm-up, then months until a month's draw was bought of the mine. |
| 190 | 6 | `static double sectorsLines(Game g, String what)` | What the sectors' statements were billed under one name this month, summed over every sector but Freight. |

### MAIN (lines 197-218)

| line | len | member | says |
|---:|---:|---|---|
| 201 | 17 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 219-241)

| line | len | member | says |
|---:|---:|---|---|
| 221 | 20 | `static void hauled(PowerPriceCheck.City c, Month m)` |  |

### 2 (lines 242-300)

| line | len | member | says |
|---:|---:|---|---|
| 244 | 56 | `static void paid(PowerPriceCheck.City c, Month m)` |  |

### 3 (lines 301-336)

| line | len | member | says |
|---:|---:|---|---|
| 303 | 33 | `static void counted(PowerPriceCheck.City c, Month m)` |  |

### 3b (lines 337-386)

| line | len | member | says |
|---:|---:|---|---|
| 340 | 46 | `static void opening()` | A shop explicitly finishing after the haul must not enter the saved need until the following haul. |

### 4 (lines 387-415)

| line | len | member | says |
|---:|---:|---|---|
| 389 | 26 | `static void delivered(PowerPriceCheck.City c)` |  |

### 5 (lines 416-437)

| line | len | member | says |
|---:|---:|---|---|
| 418 | 19 | `static void both(PowerPriceCheck.City c)` |  |

### 6 (lines 438-556)

| line | len | member | says |
|---:|---:|---|---|
| 460 | 6 | `static double legsOf(Game g, Shipper s)` | A sector's city-leg tonnes of the rows it holds now, at the shares in force: what the next haul bills it. |
| 467 | 89 | `static void firstAndWhole()` |  |

### 7 (lines 557-608)

| line | len | member | says |
|---:|---:|---|---|
| 562 | 46 | `static void pastTheTrucks()` |  |

