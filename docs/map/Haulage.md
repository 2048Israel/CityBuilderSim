# Haulage.java - 1,699 lines · 111 methods · 25 constants · sectors

`ham/citybuildersim/sectors/Haulage.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Freight's Haulage division: the trucks that carry the city leg of every bulk
> tonne (FR2, 2026-10-18; docs/studies/spec-freight-and-infrastructure.md 2,
> 3.2, 3.3).
> 
> WHY. Until FR2 every sector moved its own bulk in its own vans, 120 t a
> van-month, both sides of every door, so an imported tonne paid its city leg
> twice (once inside the band, once in the buyer's vans), a tonne between two
> works paid nobody, and a siding saved nothing; I4 found a Pelletising Plant
> keeping 2,538 vans, 64% of its cost. Now a tonne moves in legs and each leg
> is paid once: the buyer pays the city leg of what it receives, the exporter
> of what it ships, at Haulage's quote; a railed tonne's city leg is a quarter
> truck, the rest by siding. The vans keep the GOODS stream and nothing else
> (Sector.tonnesMoved()).
> 
> NOT A SECTOR, A DIVISION OF ONE. It has no books of its own: it holds its own
> figures, its own price rule and its own fleet's arithmetic, and books through
> Freight (spec 3.1: one balance sheet, one share register, one borrower at the
> bank). The trucks are Freight's TRUCKS pantry, the drivers and mechanics are
> the posts of the Truck Depots it stands on (BuildingsTemplate.getTruckRoom()),
> and its revenue is Freight's other revenue, named "Haulage billed". The
> railway's price rule is the model, on these books instead of those: whatever
> a month costs to run, plus a return on what has been sunk, over the tonnes
> carried (see Freight.TARGET_RETURN, which is the one it reads).
> 
> THE MONTH, which Freight.haul() runs (a bill, then the rest):
> 
>   1. billMonth(): each sector's city-leg tonnes of the month just ended, at
>      the shares that were in force while they moved, at the quote that was in
>      force, for the share Haulage said it would carry and never more than the
>      trucks it had could (a firm short of haulage collected the rest itself).
>   2. closeMonth(): the trucks' diesel on what they carried; their wear; the
>      coming month's need (the city legs of the plant standing, at
>      nameplate: nameplateNeed()); and the reprice.
> 
> The share is struck at the haul (closeMonth()), once, and every sector reads
> it when it is asked for its operating rate (Sector.getHaulageRatio()), as a
> sector's van ratio reads its vans. Read live it ran a fleet bought to its
> need at 99% all month, and over the fleet after its wear it read a fleet
> kept to its need short every month (a 600-month city, FR2's notes); so it
> is struck over the fleet held before the month's wear, which the month's
> order then replaces.
> 
> THE DEAL (FR8). The city's share (getShare()) is one figure, the fleet over
> the whole need, and until FR8 it was every sector's: a giant works landing
> in one industry put its legs into the need and every bulk sector, mines,
> mills and farms alike, ran short together for the months its trucks took to
> arrive (FR2's notes, star 5; Jerus, 2026-10-20: "pool per industry"). Now,
> when the trucks do not suffice, the fleet's room is DEALT per sector at the
> haul (deal()): each sector keeps what it was carried at the last haul (its
> standing demand), the smallest standing demands served first; the growth
> over that, the newest demand, is served last and pro rata from what room is
> left. A giant works' arrival shortens its own sector, not the town's. Each
> sector's share and its standing demand are saved with the rest.

**Uses:** [Good](Good.md) (61), [Freight](Freight.md) (14), [Sector](Sector.md) (11), [Traffic](Traffic.md) (11), [BuildingsTemplate](BuildingsTemplate.md) (9), [Shipper](Shipper.md) (8), [InfrastructureManager](InfrastructureManager.md) (8), [Trade](Trade.md) (7), [Markets](Markets.md) (7), [Sectors](Sectors.md) (5), [GoodsMarket](GoodsMarket.md) (4), [BuildingManager](BuildingManager.md) (3), [JobType](JobType.md) (3), [PriceLevel](PriceLevel.md) (2), [UtilitiesHandler](UtilitiesHandler.md) (1)

**Used by (37):** [BondCheck](BondCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildScreen](BuildScreen.md), [ChainView](ChainView.md), [CityNeeds](CityNeeds.md), [DriverlessTruckCheck](DriverlessTruckCheck.md), [EquipmentCheck](EquipmentCheck.md), [EquipmentFit](EquipmentFit.md), [FleetEconomics](FleetEconomics.md), [FoodProcessingCheck](FoodProcessingCheck.md), [Forms1900Check](Forms1900Check.md), [Freight](Freight.md), [FreightView](FreightView.md), [FreightViewCheck](FreightViewCheck.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HomeRailCheck](HomeRailCheck.md), [LandlordPortCheck](LandlordPortCheck.md), [LongPlaytest](LongPlaytest.md), [MapCheck](MapCheck.md), [MaterialsCheck](MaterialsCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PlantFreightCheck](PlantFreightCheck.md), [ProcessingSector](ProcessingSector.md), [RailCheck](RailCheck.md), [RefineryView](RefineryView.md), [ScaleCheck](ScaleCheck.md), [Sector](Sector.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorView](SectorView.md), [TradeBand](TradeBand.md), [TradeBandCheck](TradeBandCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [TruckSchedule](TruckSchedule.md)

## Sections

| line | section |
|---:|---|
| 230 | · the legs |
| 260 | · the price of a leg |
| 496 | · the month |
| 856 | · the fleet |
| 991 | THE DRIVERLESS TRUCK (R6b, 2026-11-17; docs/studies/research-near-future.md 3, FE1) |
| 1072 | THE HORSE FORM (R0c, 2026-11-05; research-1900 section 4, section 2.3) |
| 1254 | · the price |
| 1300 | · what it is doing |
| 1412 | · the month's moves |
| 1545 | · save, reset, reform |

## Enum constants

| line | constant | says |
|---:|---|---|
| 1436 | `Haulage.Way.LANDED` |  |
| 1436 | `Haulage.Way.SHIPPED` |  |
| 1436 | `Haulage.Way.HOME` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 79 | `Haulage.TONNES_A_LOAD` | `25` | Tonnes in a full load: an EU 40 t articulated truck's payload (spec R9). |
| 82 | `Haulage.TONNES_A_TRUCK_MONTH` | `3000` | Tonnes a truck carries in a month on one shift: 6-7 loads a ten-hour shift over 22 days, rounded down to 3,000 (spec 3.2; FR2.md 2 has the sources). |
| 85 | `Haulage.DIESEL_LITRES_PER_100_KM` | `33` | What a laden tractor-trailer burns, litres of diesel a hundred kilometres (spec R3, R23): a van's is twelve (Sector.DIESEL_LITRES_PER_100_KM). |
| 88 | `Haulage.DIESEL_LITRES_A_TONNE` | `Sector.KM_A_LOAD / TONNES_A_LOAD * DIESEL_LITRES_PER_100_KM / 100` | Litres of diesel a tonne carried burns: a city leg's fifty kilometres a load (Sector.KM_A_LOAD) over a load's 25 t at 33 L a 100 km, .66. |
| 91 | `Haulage.STREET_WEAR` | `1.10` | How much faster a truck past the depots' room wears: a tenth, D6's +10% upkeep built as wear because a truck parked on the street is a truck nobody maintains. |
| 100 | `Haulage.DEPOT_ORDER_MARGIN` | `.5` | How far past the depots' room the fleet goes before another depot is ordered: half a depot's room, so a new yard opens half full. |
| 107 | `Haulage.FLEET_RECOVERY_MONTHS` | `24` | Months over which the trucks' cost past their wear is recovered (FR2's ★10, the review): the time a city takes to grow into a new works, so a month's purchases are not one month's bill. |
| 110 | `Haulage.MIN_TRUCKS_A_MONTH` | `1` | The fewest trucks a month's order is capped at (bid()): one - a haulier can always buy a truck, however small its fleet. |
| 113 | `Haulage.DRIVERS_A_TRUCK` | `1` | Drivers a truck the depots keep needs: one, on one shift (spec 3.2; US fleets run 0.93 a truck, the spec's R2). |
| 116 | `Haulage.BILLED_AS` | `"Haulage"` | What a bill is called on the shipper's input line. |
| 119 | `Haulage.OUTSIDE_AS` | `ham.citybuildersim.UtilitiesHandler.OUTSIDE_HAULAGE` | What the power plants' legs past the trucks in force are billed as (PFR1, REV-PFR1 P2): carriers hired from outside the city, paid abroad at the month's quote, never Freight's. |
| 1018 | `Haulage.SHIFT_HOURS` | `10` | Hours a driven truck works in a day: the one ten-hour shift TONNES_A_TRUCK_MONTH is struck on. |
| 1021 | `Haulage.DRIVERLESS_HOURS` | `20` | Hours a day a truck with no driver works: day and night but for loading, fuelling and upkeep; the 11-hour driving limit (49 CFR 395.3) binds the cab, not the truck (est., unpublished; R6b's call). |
| 1024 | `Haulage.OVERSIGHT_A_TRUCK` | `0.1` | Remote-assistance and terminal posts a driverless truck needs, per truck (est., unpublished; R6b's call). |
| 1102 | `Haulage.HORSES_A_TEAM` | `2` | Horses in a team: a dray's pair (research-1900 section 2.3, est.). |
| 1105 | `Haulage.HORSE_FEED_TONNES_A_MONTH` | `0.29` | What a city horse ate a month, in tonnes: 1.3 t of oats and 2.2 t of hay a year (research-1900 section 2.3, [P1.19], est.). |
| 1108 | `Haulage.TONNES_A_TEAM_MONTH` | `10` | Tonnes a team and wagon carries a month over the city leg: about a tonne a load at 20 km a day loaded over 25 working days, the haul behind the 1895 wagon rate of about $0.17 a tonne-km (research-1900 section 2.3, [P1... |
| 1111 | `Haulage.CARTERS_A_TEAM` | `1` | Carters a team employs: one (a carter needed no diploma; Montreal had 1,429 carters heading households in 1901, research-1900 section 2.3). |
| 1114 | `Haulage.TEAM_CAPITAL_1900` | `0.3` | Assumed capital of a pair and wagon in thousands of 1900 dollars; hired abroad rather than a new traded good (R1d, estimate). |
| 1117 | `Haulage.TEAM_LIFE_MONTHS` | `120` | Estimated blended working life of a hired pair and wagon, in months (R1d). |
| 1120 | `Haulage.TEAM_HIRE` | `"Horse teams hired"` | The named imported service already carried by the sector's saved statement (R1d). |
| 1468 | `Haulage.MOVE_FIELDS` | `{ "tonnes", "rail", "sea", "lorry", "truck", "siding", "yard" }` | The seven figures of a move, in the order a save keeps them. |
| 1471 | `Haulage.MOVE_PREFIX` | `"haul.move."` | The save keys' prefix (Freight's extras); the figure names avoid the scaler's intensive words (ScaleCheck), so a scaled copy's tonnes are scaled. |
| 1474 | `Haulage.SHARE_PREFIX` | `"haul.share."` | The save keys' prefix for a sector's dealt share (FR8, deal()), the sector's key after it; "share" in the name keeps the scaler's hands off a share (ScaleCheck). |
| 1477 | `Haulage.STANDING_PREFIX` | `"haul.standing."` | ...and for the tonnes it was dealt, its next standing demand: tonnes, so scaled with the city, and so no intensive word in the name (ScaleCheck). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 121 | `private final Freight freight` |  |
| 124 | `private double quote` | The price of a tonne's city leg in force, in the city's money (D$ a tonne): a money figure, which a reform scales. |
| 127 | `private boolean quoteKnown` | Whether quote has been struck from a month's carriage; until then getQuote() is estimate(), the price at today's prices with no history. |
| 139 | `private double steadyQuote` | THE STEADY PRICE A PLANNER WEIGHS A WORKS AT (FR2, the review): the same rule with the trucks worn in place of the trucks bought, and no scarcity - what a tonne's city leg costs a city that is not growing its fleet th... |
| 140 | `private boolean steadyKnown` |  |
| 155 | `private double fleetOwed` | THE FLEET ACCOUNT (★10, the review): what the trucks bought have cost past the trucks worn, not yet recovered - money, the city's. |
| 158 | `private double capacityInForce` | The tonnes a month the trucks could carry when the month was billed (trucks x TONNES_A_TRUCK_MONTH): the most that bill charged for, and what the price is struck over. |
| 171 | `private double share` | The share of the need the trucks can carry, in force for the month (getShare()): struck at the haul, once, as the need is - over the fleet held before the month's wear, which the month's order replaces, or the fleet s... |
| 174 | `private double need` | The city-leg tonnes the share is read against: the plant standing at the last haul, at nameplate (nameplateNeed()). |
| 177 | `private double needOnSite` | ...and what the plant on site will ask when it stands, struck with it (nameplateNeedOnSite()): what the fleet is bought toward besides. |
| 180 | `private double plantsNeed` | ...and the part of the need that is the power plants' fuel (PFR1; nameplateNeed()), struck with it: the legs of the fuel the plants burned in the month last struck, under Trade.CITY in the deal. |
| 190 | `private final Map<String, Double> sectorShare` | THE DEAL (FR8; deal()): each sector's own share of its need, struck with the city's at the haul, by sector key, in the sectors' order: every sector but Freight, one whose plant asked nothing at the haul a literal 1. |
| 197 | `private final Map<String, Double> standing` | ...and the tonnes a month of legs each was dealt at the haul (its share of its need): next haul's standing demand, in the need's own units - nameplate legs, not the month's. |
| 200 | `private double newestShare` | The share of the growth over the standing demand that the room left served at the last haul (deal()), 1 with the trucks sufficing; what a sector with no entry reads, which only a save from before FR8 leaves. |
| 203 | `private double standingShare` | The share of the standing demand the fleet covered at the last haul (deal()): below 1 only when it could not cover what the sectors were carried the month before. |
| 212 | `private boolean trucksKnown` | Whether the fleet is a figure Haulage knows. |
| 218 | `private double diplomaOffered` | The share of Freight's DIPLOMA posts it offers this month, the drivers' tier (strikeDrivers()): 1 with every depot full. |
| 221 | `private double tonnes, carried, bill, diesel, dieselImported, dieselLitres, dieselLitresImported, worn, all...` | The month billed, for the screens and the checks. |
| 223 | `private double outsideTonnes, outsideBill` | The month's power plants' legs past the trucks in force, hired outside the city, and what they were billed for it (PFR1, REV-PFR1 P2): not in carried or the bill. |
| 287 | `LegPrice NONE` | No quote and no legs: every price 0 (a works with no city to weigh it in). |
| 450 | `private final double[] exportShares` | Each good's share of the city's units shipped abroad, and of its units bought landed from abroad, struck at the last haul (strikeTrade()). |
| 453 | `private final boolean[] traded` | ...and whether each was struck from trade, or is the no-trade default. |
| 1027 | `private double driverShare` | The share of the depots' truck room still driven, 0 to 1: 1 until EquipmentForms (or a harness) sets it; not saved. |
| 1136 | `private double horseShare` | The share of the city-leg tonnes carried by horse and wagon, 0 to 1: 0 until a harness or R1 sets it; not saved. |
| 1139 | `private double truckTonnes, teamTonnes, teams, teamCapacity, feed, feedImported, feedTonnes, feedTonnesImpo...` | The month billed, for the teams: the tonnes the trucks carried and the tonnes the teams did, the teams that took them, the tonnes a month the teams hired could have carried, and the feed drawn (as the diesel's four). |
| 1438 | `private final String direction, label` |  |
| 1480 | `private final Map<String, Map<String, double[]>> moves` | The month billed's moves: sector key, then "GOOD.WAY", then the seven figures. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 76 | 1624 | **type** `public final class Haulage` | Freight's Haulage division: the trucks that carry the city leg of every bulk tonne (FR2, 2026-10-18; docs/studies/spec-freight-and-infrastructure.md 2, 3.2, 3.3). |
| 225 | 4 | `Haulage(Freight freight)` |  |

### the legs (lines 230-259)

| line | len | member | says |
|---:|---:|---|---|
| 247 | 7 | `public static double legTonnes(Shipper s, Good g, double railShare, double seaShare, double homeShare, double quayShare)` | The city-leg truck tonnes of a sector's month in progress, of one good. |
| 256 | 3 | `public static double legTonnes(Shipper s, Good g, double railShare)` | The legs with the railway at the boundary alone (FR2): no home share and no port yard, to the bit what it was before FR6. |

### the price of a leg (lines 260-495)

| line | len | member | says |
|---:|---:|---|---|
| 279 | 13 | **type** `public interface LegPrice` | What the city leg of one tonne costs a works the planner weighs (FR2, spec 3.5): the price a works is weighed with in place of its lorries. |
| 281 | 1 | `double in(Good g)` _(in Haulage.LegPrice)_ | D$ the city leg of one tonne of `g` received costs. |
| 284 | 1 | `double out(Good g)` _(in Haulage.LegPrice)_ | D$ the city leg of one tonne of `g` made costs on average. |
| 305 | 8 | `public LegPrice legPrice()` | Haulage's price as a works is weighed with it, live from the city: the steady quote (getSteadyQuote(): the rule on the trucks worn, the estimate before the first month's carriage), the railway's share in force for eac... |
| 318 | 8 | `private double inWeight(Good g)` | The city leg of a received tonne of `g`, in truck tonnes: 1 less the siding's share of its imported, railed part, less the port yard's part of what crossed a berth and the siding's part of what the railway carries of ... |
| 328 | 5 | `private double outWeight(Good g)` | ...and of a made tonne, on average: the share the city exported, less the siding's share of its railed part and the port yard's (FR6). |
| 335 | 6 | `private double railWeightIn(Good g)` | The railed part of a received tonne's leg (FR6), in tonnes the railway charges for: the siding's part of the home tonnes and the yard's part of the quay's; 0 for anything but BULK. |
| 343 | 5 | `private double railWeightOut(Good g)` | ...and of a made tonne, on average: the share the city exported, of the yard's part of the quay (FR6). |
| 356 | 3 | `public double nameplateNeed(Sectors sectors)` | The city-leg tonnes a month the city's standing plant asks for at nameplate (FR2; closeMonth()): every sector's but Freight's BULK inputs and outputs at capacity, less what a works hands itself (captive goods, Sector.... |
| 366 | 4 | `public double nameplateNeed(Sector s)` | ...and one sector's share of it (FR8: the deal weighs each sector's legs): its BULK inputs and outputs at nameplate, as nameplateNeed() weighs them; 0 for Freight, which carries and is carried by nobody, and for no se... |
| 377 | 13 | `private double nameplateNeed(Sectors sectors, Map<String, Double> bySector)` | The city's nameplate need, and, in `bySector` (when given), each sector's own legs in `sectors.all()` order. |
| 398 | 13 | `private double plantsLegs(double[] total)` | The power plants' legs (PFR1): the fuel the utility burned in the month last struck (the struck book's, UtilitiesHandler.getFuelBurned(): what the haul has just billed the legs of), good by good, at its tonnes a unit ... |
| 413 | 22 | `private double legsAtNameplate(Sector s, double[] total)` | One sector's legs at nameplate, adding each good's term to `total[0]` as it is met when a total is given. |
| 456 | 16 | `void strikeTrade(Sectors sectors)` | Strikes the trade's shares from the sectors' month (above): called at the haul, before the need. |
| 474 | 9 | `private static void tallyTrade(Shipper s, double[] ex, double[] im, double[] home)` | One shipper's month added to each BULK good's units shipped abroad, landed from abroad and bought at home. |
| 485 | 1 | `private double exportShare(Good g)` | Made here and shipped abroad, struck at the last haul: what share of a made tonne's leg its maker pays. |
| 488 | 1 | `private double importShare(Good g)` | ...and landed from abroad: what share of a received tonne's leg the railway's siding may relieve. |
| 491 | 1 | `private static double unit(double x)` | x clamped to [0, 1]; 0 if it is not a number. |
| 494 | 1 | `private static double clean(double x)` | x not below zero; 0 if it is not a number. |

### the month (lines 496-855)

| line | len | member | says |
|---:|---:|---|---|
| 528 | 75 | `void billMonth(Map<? extends Shipper, Double> legs)` | Step 1 of the month: bills last month's city legs, sector by sector. |
| 608 | 138 | `void closeMonth(Sectors sectors)` | Steps 2 to 5: the diesel, the wear, the coming month's need, and the reprice. |
| 795 | 60 | `private void deal(Map<String, Double> needBy, double capacity)` | Deals the fleet's room per sector, struck with the city's share at the haul (closeMonth()): each sector's own share of its own need, the newest demand last (FR8). |

### the fleet (lines 856-990)

| line | len | member | says |
|---:|---:|---|---|
| 859 | 1 | `public double trucks()` | Trucks owned: Freight's TRUCKS pantry. |
| 862 | 1 | `public double trucksNeeded()` | ...and how many the coming month's need asks for. |
| 865 | 4 | `public double depotRoom()` | Trucks the depots standing keep: the room of Freight's finished buildings. |
| 871 | 1 | `public double onStreet()` | Trucks past the depots' room, parked on the street (D6): they run, unposted, at STREET_WEAR. |
| 879 | 7 | `public double bid()` | What Freight asks the market for: the gap between the fleet the need asks for and the fleet it has, at most an eighth of the need a month (Sector.FLEET_DELIVERY_MONTHS, the vans' rule, so a fleet is built up and not c... |
| 897 | 1 | `public double trucksAsked()` | The fleet the month's order is toward: the trucks the plant standing needs and the plant on site will (FR2, the review). |
| 900 | 9 | `public double nameplateNeedOnSite(Sectors sectors)` | The legs at nameplate the city's works on site will ask when they stand: nameplateNeed()'s weights, over Freight's every other sector's buildings on site. |
| 911 | 3 | `private double templateLegs(BuildingsTemplate b)` | One building's legs a month at nameplate, as nameplateNeed() weighs a sector's: its BULK inputs and outputs, VANS and TRUCKS aside. |
| 916 | 14 | `private double templateLegs(Map<Good, Double> used, Map<Good, Double> made)` | ...of what one building uses and makes (QN1: a building on site as it will open, NewUnit). |
| 942 | 15 | `public BuildingsTemplate depotToOrder()` | The Truck Depot to order, or null: the first of Freight's templates with room for trucks, when the fleet is known, none is on site, and the fleet has passed the depots' room by DEPOT_ORDER_MARGIN of a depot. |
| 974 | 6 | `public void strikeDrivers()` | Strikes the month's drivers: Freight's DIPLOMA posts less a driver for each place in the depots no truck fills. |
| 981 | 6 | `public static double driverPostsShare(long diploma, double room, double trucks, double driverShare)` |  |
| 989 | 1 | `public double offeredShare(JobType type)` | The share of Freight's posts of a job type on offer this month: the drivers' tier's as struck, every other's whole. |

### THE DRIVERLESS TRUCK (R6b, 2026-11-17; docs/studies/research-near-future.md 3, FE1) (lines 991-1071)

| line | len | member | says |
|---:|---:|---|---|
| 1030 | 3 | `public void setDriverShare(double d)` | Sets the driven share of the depots' truck room, clamped to [0, 1] (not a number reads 1): from the next bill, the next haul and the next wage pass. |
| 1034 | 1 | `public double getDriverShare()` |  |
| 1041 | 3 | `public double driverlessShare()` | The share of the fleet held that runs driverless: the depots' driverless share (1 - the driven share) of the trucks the depots keep, min(trucks, depotRoom) over trucks, as strikeDrivers() counts them. |
| 1045 | 5 | `private static double driverlessShare(double driverShare, double n, double room)` |  |
| 1052 | 3 | `public double tonnesATruck()` | The tonnes a truck of the fleet held carries in a month: TONNES_A_TRUCK_MONTH itself while every truck is driven, more as the driverless ones (driverlessShare()) work DRIVERLESS_HOURS where a driven one works SHIFT_HO... |
| 1056 | 5 | `private static double tonnesATruck(double driverShare, double trucks, double room)` |  |
| 1063 | 5 | `public double driverPostsATruck()` | The driver posts a truck of the fleet held needs: DRIVERS_A_TRUCK itself while every truck is driven, the oversight's OVERSIGHT_A_TRUCK for each driverless one (driverlessShare()). |
| 1070 | 1 | `public double driverWage()` | What a driver's post costs a month, a diploma's wage (Freight's, package-private): the figure a driver saved is worth, for EquipmentFit.driverGain(). |

### THE HORSE FORM (R0c, 2026-11-05; research-1900 section 4, section 2.3) (lines 1072-1253)

| line | len | member | says |
|---:|---:|---|---|
| 1128 | 6 | `public double teamHirePerMonth()` | A team's capital hire a month, paying wear and the same return as the fleet (R1d): TEAM_CAPITAL_1900 at the founding's price level (today's equivalent, over PriceLevel.HISTORICAL_FACTOR, times PriceLevel.FACTOR, as GO... |
| 1142 | 3 | `public void setHorseShare(double h)` | Sets the horse share, clamped to [0, 1] (not a number reads 0): from the next bill, the next haul and the next wage pass. |
| 1146 | 1 | `public double getHorseShare()` |  |
| 1149 | 1 | `public double getTeams()` | The teams the month billed was carried by: its tonnes by horse over TONNES_A_TEAM_MONTH; 0 with no share set. |
| 1152 | 3 | `public long getCarters()` | The carters Freight offers as posts this month: the teams the need at nameplate asks for, at CARTERS_A_TEAM each, rounded (the need as struck at the last haul); 0 with no share set. |
| 1156 | 5 | `public static long carters(double horseShare, double need)` |  |
| 1163 | 1 | **type** `public record Service(double carried, double dieselLitres, double feedTonnes, double teams, double wear)` | Service and physical inputs at the last struck demand and current owned truck stock. |
| 1165 | 3 | `public Service projectedService(double horseShare, double driverShare, double room)` |  |
| 1169 | 8 | `public Service projectedService(double horseShare, double driverShare, double room, double held)` |  |
| 1178 | 4 | `private static double truckWear(double trucks, double room)` |  |
| 1184 | 1 | `public double getTruckTonnes()` | The tonnes of the month billed the trucks carried, and the teams did: together getCarried(). |
| 1186 | 1 | `public double getTeamTonnes()` |  |
| 1189 | 1 | `public double getFeedTonnes()` | The horses' feed drawn in the last haul, in tonnes of CROPS: none after a load until the next, as the diesel's litres. |
| 1192 | 1 | `public double getFeedTonnesImported()` | ...the tonnes of it the world sold (the farms' shelf having none left). |
| 1195 | 1 | `public double getFeed()` | ...what it cost, and what of that was bought abroad. |
| 1197 | 1 | `public double getFeedImported()` |  |
| 1200 | 1 | `private double truckPart(double x)` | x as the trucks' part of it: (1 - h) of it with the horse form on, and x itself, to the bit, without. |
| 1203 | 5 | `private Map<String, Double> truckPart(Map<String, Double> by)` | ...each of a map's values likewise, in a copy. |
| 1210 | 3 | `private double withTeams(double s)` | A share the trucks were dealt of their part of the legs as a share of all the legs: the teams' h carried whole, the trucks' (1 - h) at the share dealt. |
| 1215 | 1 | `private double priceCapacity()` | What a month's price is struck over: the tonnes the trucks could carry plus the tonnes the hired teams could (getCapacityInForce() alone without the form). |
| 1222 | 12 | `public double horseEstimate()` | What a tonne's city leg costs by horse and wagon at today's prices with no history behind it: a team's feed and its carters' month plus its capital hire over the tonnes a team carries. |
| 1241 | 12 | `public double truckRunningEstimate()` | What a tonne's city leg costs to RUN by truck at today's prices, the trucks' capital left out (R1, EquipmentFit): estimate()'s two running terms, a month's diesel on the tonnes a truck carries and a driver's month, ov... |

### the price (lines 1254-1299)

| line | len | member | says |
|---:|---:|---|---|
| 1261 | 10 | `public double truckCapitalMonth()` | A truck's capital for a month at today's prices: its wear (a van's life, Sector.VAN_LIFE_MONTHS) and its return on what it cost (Freight.TARGET_RETURN), at the trucks' landed price, or the world's before a market has ... |
| 1282 | 17 | `public double estimate()` | What a tonne's city leg costs at today's prices with no history behind it: the quote before the first month's carriage has struck one. |

### what it is doing (lines 1300-1411)

| line | len | member | says |
|---:|---:|---|---|
| 1303 | 1 | `public double getQuote()` | The quote in force; the estimate while no month has struck one. |
| 1306 | 1 | `public double getSteadyQuote()` | The steady price a planner weighs a works' legs at (legPrice()): the rule on the trucks worn, no scarcity; the estimate until struck. |
| 1307 | 1 | `public boolean isQuoteKnown()` |  |
| 1317 | 1 | `public double getShare()` | The share of the city-leg tonnes the trucks can carry: the trucks held at the haul, at TONNES_A_TRUCK_MONTH each, over the need - a literal 1 when they suffice, and 1 with no need (a city that has never needed a truck... |
| 1326 | 1 | `public double getShare(Sector s)` | The share of its own need that the sector's industry was dealt at the last haul (FR8; deal()): the one its operating rate and its bill read, a literal 1 for one that asked nothing. |
| 1329 | 4 | `public double shareOf(String key)` | The same by sector key: the share dealt it at the last haul, the newest demand's if it was dealt none (a save from before FR8), the city's for no key. |
| 1335 | 4 | `private double truckShareOf(String key)` | The share of the trucks' part of its legs the fleet was dealt a sector at the last haul (shareOf() before the teams, which carry theirs whole); the newest demand's if it was dealt none. |
| 1341 | 1 | `public double getNewestShare()` | The share of the growth over the standing demand that the room left at the last haul served; 1 when the trucks sufficed. |
| 1344 | 1 | `public double openingShare()` | What the fleet would serve the legs of a works just opened (OE1; Sector.firstPlantFreight()): the newest demand's share, with the teams', which carry theirs whole, as shareOf() reads it for a sector dealt none. |
| 1347 | 1 | `public double getStandingShare()` | The share of the standing demand, what the sectors were carried the month before, that the fleet covered at the last haul; 1 when all of it. |
| 1350 | 4 | `public double getStanding(String key)` | The tonnes a month of legs the sector was dealt at the last haul, its next standing demand; 0 for a sector with none. |
| 1356 | 1 | `public Map<String, Double> sectorShares()` | Every sector's share dealt at the last haul, by key in the sectors' order: a view, not a copy. |
| 1359 | 1 | `public double getNeed()` | The city-leg tonnes the share is read against, and the tonnes a month the trucks could carry when the month was billed. |
| 1362 | 1 | `public double getNeedOnSite()` | ...and the legs at nameplate of the works on site, struck with it: what trucksAsked() adds. |
| 1365 | 1 | `public double plantsNeed()` | The part of getNeed() that is the power plants' fuel (PFR1): the legs of what the utility burned in the month last struck, at the haul that struck the need; 0 with none. |
| 1366 | 1 | `public double getCapacityInForce()` |  |
| 1369 | 1 | `public double getTonnes()` | the month billed |
| 1370 | 1 | `public double getCarried()` |  |
| 1371 | 1 | `public double getBill()` |  |
| 1373 | 1 | `public double getOutsideTonnes()` | The month's power plants' legs past the trucks in force, carried by hired outside carriers (PFR1, REV-PFR1 P2), in tonnes. |
| 1375 | 1 | `public double getOutsideBill()` | ...and what the utility was billed for them, at the month's quote, paid abroad (OUTSIDE_AS): not Freight's, not in getBill(). |
| 1376 | 1 | `public double getDiesel()` |  |
| 1377 | 1 | `public double getDieselImported()` |  |
| 1380 | 1 | `public double getDieselLitres()` | The litres of diesel the last haul drew: none after a load until the next, as the railway's. |
| 1383 | 1 | `public double getDieselLitresImported()` | ...and the litres of it the world sold (the refiners' tanks having none left): the refinery's pictogram's (RefineryView). |
| 1386 | 1 | `public double getWorn()` | The trucks worn out in the month billed. |
| 1389 | 1 | `public double getAllowed()` | What the month had to bring in (the rule's running cost plus the return on the rate base) and the scarcity it was priced at the end of. |
| 1390 | 1 | `public double getTightness()` |  |
| 1401 | 5 | `public double getTarget()` | The rule's target for a tonne's city leg, as the last reprice walked the quote toward it (FR4, for the Freight screen's quote strip): what the month had to bring in (getAllowed()) over what the trucks could carry (get... |
| 1408 | 3 | `private double rawTarget()` | The rule's target a tonne before its guards: what the month had to bring in over the trucks' capacity, at the scarcity (closeMonth(), getTarget()). |

### the month's moves (lines 1412-1544)

| line | len | member | says |
|---:|---:|---|---|
| 1435 | 19 | **type** `public enum Way` | Which way a sector's tonnes of a good went: landed from the world, shipped to it, or bought from a works of the city (no edge crossed). |
| 1440 | 4 | `Way(String direction, String label)` _(in Haulage.Way)_ |  |
| 1446 | 1 | `public String direction()` _(in Haulage.Way)_ | "in" or "out": which side of the works the tonnes were on. |
| 1449 | 1 | `public String label()` _(in Haulage.Way)_ | How the page says it: "bought abroad", "sold abroad", "bought in the city". |
| 1452 | 1 | `public boolean crossed()` _(in Haulage.Way)_ | Whether the tonnes crossed the city boundary (they have a long haul). |
| 1464 | 2 | **type** `public record Move(Way way, Good good, double tonnes, double rail, double sea, double lorry, double truck, ...` | One good a sector moved in one way in the month billed, in tonnes. |
| 1483 | 3 | `void beginMoves()` | Starts the month's tally (Freight.haul(), where truckIn and its kin are cleared). |
| 1496 | 28 | `void tallyMoves(String sector, Good g, boolean bulk, double landed, double shipped, double bought, double railShare, double sea...` | Tallies one sector's one good of the month being billed, from the very numbers Freight.haul() weighs it with (legTonnes()'s own expression, per direction): `landed`, `shipped` and `bought` are units, `rail` the railwa... |
| 1525 | 5 | `private void addMove(String sector, Good g, Way way, double...figures)` |  |
| 1532 | 12 | `public List<Move> movesOf(String sector)` | A sector's moves of the month billed, by good (the Good order) and then way (landed, shipped, home); empty for a sector that moved no freight, and for one this haulage does not know. |

### save, reset, reform (lines 1545-1699)

| line | len | member | says |
|---:|---:|---|---|
| 1548 | 42 | `public void save(Map<String, Double> extras)` | Haulage's state into Freight's extras (keys haul.*): the dieselLitres are not saved, as the railway's are not. |
| 1592 | 43 | `public void restore(Map<String, Double> extras)` | ...and back. |
| 1637 | 28 | `private void restoreMoves(Map<String, Double> extras)` | The month's moves back from their keys, read from the right (figure, WAY, GOOD; what is left is the sector, whose name may hold a dot); a key this build cannot place is left out. |
| 1667 | 18 | `public void reset()` | Back to a city that has never needed a truck. |
| 1687 | 12 | `public void redenominate(double scale)` | Its money in the new unit (Denomination): the quote, the bill, the diesel and what the month was allowed. |

