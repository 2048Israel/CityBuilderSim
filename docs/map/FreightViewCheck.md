# FreightViewCheck.java - 816 lines · 28 methods · 2 constants · harnesses

`ham/citybuildersim/FreightViewCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> FreightView, the model behind the Freight screens, held to the study's
> board 2 (docs/studies/spec-freight-and-infrastructure.md 6): the city's
> freight this month in legs, and the Haulage, Rail and Ports pages with each
> division's fleet, quote and bill.
> 
> WHY THIS HARNESS EXISTS. The screens only paint FreightView's figures, so
> the figures are the finding. They must be the model's own: a bar the model
> did not count, a fleet worked out in the screen or a share divided by zero
> would show on a player's page and in no other check. It is written from the
> model's getters and constants, and where the view says a figure it must
> equal the getter that keeps it. Seven claims:
> 
>   1. NO FREIGHT, NO NUMBER. A city that has never hauled shows rows of zero,
>      and no figure of any record is NaN or infinite.
>   2. THE LEGS. The long haul's three bars sum to the tonnes that crossed the
>      boundary as the railway counts them (the rail bar the tonnes it hauled,
>      the sea bar the ships', the world's lorries the rest, never below
>      zero); the city leg's two are the trucks' tonnes (which the map's
>      trucks sum to) and the sidings' (FR6's home and quay tonnes); every bar
>      names the door its mode opens.
>   3. HAULAGE. The trucks against the need, the depots counted from the
>      catalogue, the month's carriage, the quote with the rule's target and
>      the bill, each the getter's; the shippers' Haulage lines are the bill.
>   4. RAIL. The sets against the track's need, the track, stations and
>      sidings, FR6's home and quay tonnes and bill, the quote as a share of
>      the lorry rate with the rule's floor, each the getter's; the shippers'
>      Rail freight lines are the railway's bill.
>   5. PORTS. The berths by kind counted from the catalogue, their tonnes
>      against their room, the handling quote with the due as its floor and
>      the rule's target, the dues and the handling by kind summing to the
>      division's, the calls the schedule counts.
>   6. THE SHIPPERS. Each sector's three lines are its statement's (the power
>      plants' fuel's the utility's freight paid, PFR1), the list
>      runs largest first, and the divisions' bills together are the
>      shippers' to the cent.
>   7. THE WORKS' STRIP ("How its tonnes move", board 3). Each sector's
>      tonnes by good, way and mode are Haulage's tally of the month billed:
>      the trucks' tonnes over the sectors are Haulage.getTonnes() (and by
>      way the map's trucks' three loads), the railway's the tonnes it hauled,
>      the ships' the ports', the siding's home tonnes and the yard's FR6's;
>      each strip's bills are its statement's lines; a siding's saving is
>      RAIL_ROAD_RELIEF x the truck tonnes x Haulage's quote; the pellet
>      plant before and after is Freight.bulkTonnesOf() all by truck and with
>      a siding; a sector with no freight, and a city that never hauled, read
>      zeros and no NaN; and the tally survives the save.
> 
> It tests the model through its public getters and constants and changes
> nothing in it; where the code and the brief disagree it says FAIL and the
> line says where. Every fixture is a city of its own in GameFiles.scratch().

**Uses:** [Game](Game.md) (22), [FreightView](FreightView.md) (21), [Freight](Freight.md) (21), [Haulage](Haulage.md) (21), [Ports](Ports.md) (20), [RailDepotCheck](RailDepotCheck.md) (10), [PortDivision](PortDivision.md) (8), [Sector](Sector.md) (7), [Shipper](Shipper.md) (5), [HaulageCheck](HaulageCheck.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (4), [InfrastructureManager](InfrastructureManager.md) (4), [GameFiles](GameFiles.md) (3), [HomeRailCheck](HomeRailCheck.md) (2), [BuildingManager](BuildingManager.md) (2), [SectorState](SectorState.md) (2), [Sectors](Sectors.md) (2), [Good](Good.md) (2), [Formats](Formats.md) (2), [BusinessInvestment](BusinessInvestment.md) (2), [Founding](Founding.md) (1), [BoatSchedule](BoatSchedule.md) (1), [Traffic](Traffic.md) (1), [Trade](Trade.md) (1), [HeavyIndustry](HeavyIndustry.md) (1)

## Sections

| line | section |
|---:|---|
| 125 | THE FIXTURES |
| 193 | 1. NO FREIGHT |
| 234 | 2. THE LEGS |
| 297 | 3. HAULAGE |
| 345 | 4. RAIL |
| 392 | 5. PORTS |
| 481 | 6. THE SHIPPERS |
| 518 | 7. THE WORKS' STRIP |
| 746 | 8. THE FIRST STATION (UX21) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 111 | `FreightViewCheck.CENT` | `0.01 / 1000` | A cent, in the game's money: D$0.01, and the money is in D$ thousands. |
| 123 | `FreightViewCheck.K` | `Ports.Cargo.values().length` | The kinds of cargo a berth handles: Ports.Cargo's count. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 82 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 80 | 737 | **type** `public class FreightViewCheck` | FreightView, the model behind the Freight screens, held to the study's board 2 (docs/studies/spec-freight-and-infrastructure.md 6): the city's freight this month in legs, and the Haulage, Rail and Ports pages with eac... |
| 84 | 5 | `static void quietly(Runnable r)` |  |
| 90 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 95 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 101 | 3 | `static boolean same(double a, double b)` | Bitwise, not near: the view hands a getter's figure on unchanged. |
| 106 | 3 | `static boolean near(double a, double b)` | Within a rounding: sums the model makes in another order. |
| 113 | 3 | `static boolean toTheCent(double a, double b)` |  |
| 118 | 3 | `static double plantsLine(Game g, String what)` | What the haul billed the power plants' fuel under one name this month (PFR1): the utility is a shipper beside the sectors, the fuel row's lines. |

### THE FIXTURES (lines 125-192)

| line | len | member | says |
|---:|---:|---|---|
| 130 | 8 | `static Game unplayed(String label)` | A founded city that has never been played: no haul has run. |
| 145 | 11 | `static Game full(String label)` | HomeRailCheck's railed city (HaulageCheck's three iron mines and a pelletising plant, played fourteen months) with two Rail Depots, two Rail Spurs and a Bulk Terminal laid, then a General Cargo Terminal, two Tanker Te... |
| 158 | 24 | `static String nonFinite(Object o, String path)` | Every double in a record (lists, optionals and nested records included) is finite; the first that is not, named. |
| 184 | 8 | `static long standing(Game g, Ports.Cargo kind)` | The terminals of a kind standing, counted from the catalogue by the building manager's own quantities. |

### 1. NO FREIGHT (lines 193-233)

| line | len | member | says |
|---:|---:|---|---|
| 197 | 36 | `static void noFreight()` |  |

### 2. THE LEGS (lines 234-296)

| line | len | member | says |
|---:|---:|---|---|
| 238 | 40 | `static void legs(Game g, View v)` |  |
| 280 | 16 | `static void lorries()` | ...and a played city with a railway and no berth: the lorries are what the railway left, the sea bar and the ports page are zero. |

### 3. HAULAGE (lines 297-344)

| line | len | member | says |
|---:|---:|---|---|
| 301 | 43 | `static void haulage(Game g, View v)` |  |

### 4. RAIL (lines 345-391)

| line | len | member | says |
|---:|---:|---|---|
| 349 | 42 | `static void rail(Game g, View v)` |  |

### 5. PORTS (lines 392-480)

| line | len | member | says |
|---:|---:|---|---|
| 396 | 78 | `static void ports(Game g, View v)` |  |
| 475 | 5 | `static double sum(double[] a)` |  |

### 6. THE SHIPPERS (lines 481-517)

| line | len | member | says |
|---:|---:|---|---|
| 485 | 32 | `static void shippers(Game g, View v)` |  |

### 7. THE WORKS' STRIP (lines 518-745)

| line | len | member | says |
|---:|---:|---|---|
| 523 | 5 | `static List<Tonnes> strips(Game g)` | Every Tonnes a city's sectors give, in the sector order. |
| 530 | 88 | `static void stripSums(Game g, String when)` | The city's strips held to the model's own counts: `when` names the month in the labels. |
| 620 | 40 | `static void stripSiding(Game g)` | The siding's saving, the rate and the empty strips, in a played city. |
| 662 | 44 | `static void stripPlant(Game g)` | The pellet plant before and after (spec 3.6), from the model's own tonnes and constants. |
| 708 | 13 | `static void stripSaved(Game g)` | The strip is saved: reset, restored from the sector's state, the same lines come back. |
| 723 | 11 | `static void stripNone()` | A city that never hauled: every strip is zero and finite. |
| 735 | 10 | `static void strip(Game g)` |  |

### 8. THE FIRST STATION (UX21) (lines 746-816)

| line | len | member | says |
|---:|---:|---|---|
| 751 | 44 | `static void firstStation()` | The investors' word, "no station yet", from the plan of a town with freight and no station: the getter's figures are the ones it says. |
| 796 | 20 | `public static void main(String[] args) throws Exception` |  |

