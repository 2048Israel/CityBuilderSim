# HomeRailCheck.java - 971 lines · 30 methods · 6 constants · harnesses

`ham/citybuildersim/HomeRailCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The railway's carriage of the city's own bulk, and the port yard, held to FR6's
> brief: a bulk tonne bought at home rides a siding at the city leg's rate on
> the room the boundary's tonnes leave, a tonne that crossed a berth rides the
> port yard's rails to the same rule, and every leg is billed once.
> 
> WHY THIS HARNESS EXISTS. Until FR6 the railway was offered only what crossed
> the boundary: the ore from a city's mine to its own mill was a whole truck leg
> at Haulage's quote though FR7 lays the mine a siding, and a tonne landed at a
> berth was a whole truck leg from the quay to the door. FR6 (docs/queue/FR6.md)
> deals those tonnes to the railway last, after the boundary's, bills them at the
> railway's quote on Haulage's, and takes their railed part off the trucks' leg.
> It was written by one agent from the brief and is held here by another, from
> the brief's rules and the model's own getters and constants: no figure below
> is typed in that a getter or a constant could give. Nine claims, numbered as
> FR6.md section 6 numbers them:
> 
>   1. NO RAILWAY, NO CHANGE. With no station and no spur nothing of the city's
>      own bulk is dealt, and the trucks' legs with zero shares are the old
>      legs to the bit.
>   2. DEALT AFTER THE BOUNDARY. Never more than the offer, than what the track
>      or the sets leave once the boundary's bulk and goods are dealt, or than
>      what the stations and the sidings leave of the same; nothing when either
>      is used up; never below zero.
>   3. EACH LEG ONCE. A home tonne's truck leg is (1 - RAIL_ROAD_RELIEF x h) of
>      it and the railway's tonnes are RAIL_ROAD_RELIEF x h: together the tonne.
>   4. THE PORT YARD. A station and a sea terminal both standing, and then a
>      tonne that crossed a berth has (1 - PORT_YARD_SHARE x the quay share) of
>      its truck leg; with either missing, no yard and no quay share.
>   5. THE BILL. The shippers' "Rail freight" lines are Freight's rail revenue
>      to the cent; the city part is the railed city tonnes x the railway's
>      quote x Haulage's, both read before the haul; a mine that sold at home
>      pays no city bill for it.
>   6. THE DIESEL. The city tonnes burn CITY_LITRES_A_TONNE each.
>   7. THE WEIGHING. A planner weighs a home-bought tonne at the steady quote
>      x (its truck weight + the railway's quote x its rail weight): below the
>      all-truck leg while the railway's quote is below 1.
>   8. THE SAVE. The shares in force cross a save, and the reload bills the
>      next month to the bit.
>   9. A REAL RUN. LongPlaytest's city, played with its advisor: the months the
>      home share is above zero and the months a port yard stands, counted;
>      never a home share without a station or a spur, nor a quay share
>      without a yard, over every month. Whether the advisor lays a railway
>      is the run's path, counted, not asserted: sections 2 and 3 cause it
>      (FS7).
> 
> It tests the model through its public getters and constants and changes
> nothing in it; where the code and the brief disagree it says FAIL and the
> line says where. The fixtures are HaulageCheck's played city (three iron
> mines selling ore at home to a pelletising plant that lands its coal and
> ships its pellets) with a railway handed to it, because the tonnes a
> mechanic deals are the tonnes a city makes: each fixture says what it lays
> and the section asserts the condition it needed actually came about.

**Uses:** [Good](Good.md) (62), [Freight](Freight.md) (42), [Game](Game.md) (39), [Haulage](Haulage.md) (33), [LongPlaytest](LongPlaytest.md) (28), [HaulageCheck](HaulageCheck.md) (21), [Sector](Sector.md) (17), [GameFiles](GameFiles.md) (12), [Traffic](Traffic.md) (4), [BuildingManager](BuildingManager.md) (3), [SubstationCheck](SubstationCheck.md) (3), [RailDepotCheck](RailDepotCheck.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (2), [Shipper](Shipper.md) (2), [TreasuryFund](TreasuryFund.md) (2), [InfrastructureManager](InfrastructureManager.md) (1), [LandManager](LandManager.md) (1), [Resource](Resource.md) (1), [SectorState](SectorState.md) (1), [Markets](Markets.md) (1), [Ports](Ports.md) (1), [Sectors](Sectors.md) (1), [Mining](Mining.md) (1), [TaxPolicy](TaxPolicy.md) (1)

**Used by (2):** [FreightViewCheck](FreightViewCheck.md), [TradeBandCheck](TradeBandCheck.md)

## Sections

| line | section |
|---:|---|
| 106 | THE FIXTURES |
| 229 | · the next haul's bill, worked out before it runs |
| 324 | THE RUN |
| 367 | 1. NO RAILWAY, NO CHANGE |
| 428 | 2. DEALT AFTER THE BOUNDARY |
| 524 | 3. EACH LEG ONCE |
| 593 | 4. THE PORT YARD |
| 678 | 5. THE BILL |
| 736 | 6. THE DIESEL |
| 765 | 7. THE WEIGHING |
| 820 | 8. THE SAVE |
| 865 | 9. A REAL RUN |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 92 | `HomeRailCheck.RELIEF` | `InfrastructureManager.RAIL_ROAD_RELIEF` | The siding's part of a home tonne, and of a railed boundary tonne (InfrastructureManager). |
| 95 | `HomeRailCheck.YARD` | `Freight.PORT_YARD_SHARE` | The most of the tonnes that crossed a berth the port yard takes to rail (FR6, D7). |
| 98 | `HomeRailCheck.CITY_LITRES` | `Freight.CITY_LITRES_A_TONNE` | The diesel a railed city tonne burns, in litres. |
| 101 | `HomeRailCheck.BASE_MONTHS` | `14` | Months a fixture city is played before a railway is handed to it: HaulageCheck's, long enough for the trucks to be seeded and the books settled. |
| 104 | `HomeRailCheck.REAL_RUN_MONTHS` | `1250` | Months of a real run section 9 plays, for the breadth of its identity: about half a minute; the advisor lays its first station at about month 990 in this city on one trace (the run's own count prints it), and nothing ... |
| 156 | `HomeRailCheck.FRACTIONAL_MONTHS` | `60` | (GW1) The most months untilFractional() plays on; reaching a partial share remains a strict fixture gate. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 69 | `static int fails` |  |
| 212 | `final BuildingManager bm` |  |
| 213 | `final Freight fr` |  |
| 233 | `double h, q, rq, hq` |  |
| 234 | `final Map<Sector, Double> boundary` |  |
| 235 | `double homeTonnes, quayTonnes` |  |
| 275 | `Plan plan` |  |
| 276 | `double lines, plantsLine, haulageBilled, railRevenue, homeRailed, quayRailed, homeBill, cityLitres, fuelLit...` |  |
| 277 | `double worstMiss` |  |
| 278 | `String worstWhere` |  |
| 279 | `double constructionExcess` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 67 | 905 | **type** `public class HomeRailCheck` | The railway's carriage of the city's own bulk, and the port yard, held to FR6's brief: a bulk tonne bought at home rides a siding at the city leg's rate on the room the boundary's tonnes leave, a tonne that crossed a ... |
| 71 | 1 | `static void quietly(Runnable r)` |  |
| 73 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 78 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 84 | 1 | `static boolean same(double a, double b)` | Bitwise, not near (TradeCostCheck explains why this family compares so). |
| 86 | 1 | `static boolean near(double a, double b, double tol)` |  |
| 89 | 1 | `static boolean isZero(double x)` | A positive zero, bit for bit: what "exactly nothing" means for a deal. |

### THE FIXTURES (lines 106-228)

| line | len | member | says |
|---:|---:|---|---|
| 114 | 3 | `static Game railed(GameFiles files, int depots, int spurs, int lines, String berth, int months)` | HaulageCheck's played city with a railway handed to it and played on: `depots` Rail Depots, `spurs` Rail Spurs, `lines` Freight Lines and one building from the ports (`berth`, or none) laid on their ground (HaulageChe... |
| 124 | 3 | `static Game railed(GameFiles files, int depots, int spurs, int lines, String berth, int months, boolean pelletsPay)` | ...and, with `pelletsPay`, on the literals with pellets' world prices doubled (FL1): the Pelletising Plant's pellets net under its ore and coal abroad, and THE ORDER no longer buys ore for an export at a loss, so the ... |
| 128 | 26 | `static Game railed(GameFiles files, int depots, int spurs, int lines, String berth, int months, boolean pelletsPay, java.util.f...` |  |
| 163 | 11 | `static void doubleTown(Game g)` | Two copies of the base town's productive stock make its home offer wider than one spur's step. |
| 176 | 15 | `static void untilFractional(Game g)` | Size real spurs from the played boundary offer, then let normal months strike a strict partial home share, within the original guard. |
| 193 | 6 | `static void setShares(Freight fr, double home, double quay)` | The home and quay shares put where a fixture wants them, through the sector's own save and restore (the shares are struck at a haul, so a fixture cannot reach them by moving the room). |
| 201 | 1 | `static double railLine(Sector s)` | What a sector pays the railway, in the statement's input line (Freight bills it "Rail freight"). |
| 204 | 5 | `static double beforeFr6(Sector s, Good g, double railShare)` | The pre-FR6 city leg of a good: the old three-argument form, written out from FR2's brief. |
| 211 | 17 | **type** `static final class Bare` | A bare Freight on a catalogue with these buildings standing (RailDepotCheck's fixture): no city, so only the buildings decide a port yard. |
| 215 | 5 | `Bare(String...standing)` _(in HomeRailCheck.Bare)_ |  |
| 222 | 5 | `double berthTonnes()` _(in HomeRailCheck.Bare)_ | The tonnes a month of berth standing, over every kind of cargo. |

### the next haul's bill, worked out before it runs (lines 229-323)

| line | len | member | says |
|---:|---:|---|---|
| 232 | 10 | **type** `static final class Plan` | What the next haul will bill each sector, from the rows the last month left and the state in force: the brief's rule, not the code's loop. |
| 238 | 1 | `double city(Sector s)` _(in HomeRailCheck.Plan)_ | The city part of a sector's line: its railed city tonnes x the railway's quote x Haulage's. |
| 240 | 1 | `double expected(Sector s)` _(in HomeRailCheck.Plan)_ |  |
| 243 | 29 | `static Plan plan(Game game)` |  |
| 274 | 7 | **type** `static final class Month` | One month run with its bill worked out first: the plan, then what the haul in the month billed and burned. |
| 283 | 40 | `static Month runMonth(Game city, double setHome, double setQuay)` | NaN leaves the shares as they stand. |

### THE RUN (lines 324-366)

| line | len | member | says |
|---:|---:|---|---|
| 328 | 38 | `public static void main(String[] args)` |  |

### 1. NO RAILWAY, NO CHANGE (lines 367-427)

| line | len | member | says |
|---:|---:|---|---|
| 371 | 56 | `static void noRailway(Game plain, Game trackOnly)` |  |

### 2. DEALT AFTER THE BOUNDARY (lines 428-523)

| line | len | member | says |
|---:|---:|---|---|
| 432 | 91 | `static void dealt(Game tight, Game rail)` |  |

### 3. EACH LEG ONCE (lines 524-592)

| line | len | member | says |
|---:|---:|---|---|
| 528 | 64 | `static void eachLegOnce(Game rail, Game yard)` |  |

### 4. THE PORT YARD (lines 593-677)

| line | len | member | says |
|---:|---:|---|---|
| 597 | 80 | `static void portYard(Game rail, Game yard, Game spurBerth)` |  |

### 5. THE BILL (lines 678-735)

| line | len | member | says |
|---:|---:|---|---|
| 682 | 53 | `static Month[] bill(Game rail, Game yard)` |  |

### 6. THE DIESEL (lines 736-764)

| line | len | member | says |
|---:|---:|---|---|
| 740 | 24 | `static void diesel(Game plain, Month[] months)` |  |

### 7. THE WEIGHING (lines 765-819)

| line | len | member | says |
|---:|---:|---|---|
| 769 | 50 | `static void weighing(Game rail, Game yard)` |  |

### 8. THE SAVE (lines 820-864)

| line | len | member | says |
|---:|---:|---|---|
| 824 | 40 | `static void save(Game yard, GameFiles files)` |  |

### 9. A REAL RUN (lines 865-971)

| line | len | member | says |
|---:|---:|---|---|
| 869 | 102 | `static void realRun()` |  |

