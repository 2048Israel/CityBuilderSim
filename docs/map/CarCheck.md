# CarCheck.java - 1,513 lines · 13 methods · 8 constants · harnesses

`ham/citybuildersim/CarCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The cars: who buys one, what it costs them, and what it does to the road.
> 
> WHY THIS HARNESS EXISTS. Transport steps 1 to 4 split the road's demand into
> streams and gave the city three ways to serve it - highways, transit, rail -
> and every one of them was a RELIEF on a baseline that never moved. A car is
> the first thing in this game that makes the road worse, so for the first
> time the promise "an existing city computes exactly what it computed
> yesterday" is carried by a number that can be non-zero, and it needs holding
> down in its own file.
> 
> NINE CLAIMS.
> 
>   1. A CITY WITH NO CARS IS THE CITY IT WAS, to the bit - the load, the
>      ratio, the riders, and the pair of blends that serve a sector. Nothing
>      below matters if this fails, because it is the promise that every save
>      in existence still opens into the city it was saved from.
> 
>   2. THE PENALTY IS THE STRAIGHT LINE IT SAYS IT IS, it lands only on the
>      commuters who are still driving, and at saturation it is
>      CAR_LOAD_AT_SATURATION and not some emergent number.
> 
>   3. THE LOOP CLOSES. Jerus: "people drive until the road is full, then take
>      the tram." A motorised city with a clear road puts nobody on transit; as
>      the remembered commute worsens they come back, monotonically, and never
>      past the ceiling any city's transit share has. Since 0.7.49 owners also
>      choose the bus on cost, so the city is every commuter with a car of
>      their own, driving at no fuel, at the default fare, and the jam's
>      three quarters are walked down by that fare's curve.
> 
>   4. A CAR IS PAID FOR. What the households' savings lose is exactly what the
>      sellers and the world were paid, in the same month - the money identity
>      this codebase exists to keep - and the imported half is declared to the
>      audit, because Markets.draw() has no sector to book it against; since CI1
>      the declared half is struck from what the households paid, so a month of
>      cars all off a ship whose two roundings part (caused, at the end: the
>      import price walked a bit at a time) declares what they paid. The
>      fixture is a built town played two years whose households are then GIVEN
>      the money (a car's price over their cushion, and no car): the month the car
>      market runs (Motoring.month) is read at once, so no played rate or output
>      decides whether a car is sold (FS7).
> 
>   5. THE FLEET IS A STOCK. It wears out at CAR_LIFE_MONTHS whether or not
>      anything can replace it, replacement is not throttled by the diffusion
>      rate, and ownership saturates at one per household rather than
>      plateauing on an accident of two constants.
> 
>   6. IT SURVIVES A SAVE, both ways: a city reloads with the fleet, the
>      ownership rate and the remembered commute it was saved with, and a save
>      from before cars existed reloads owning none.
> 
>   7. THE PLANTS' PAGE READS THE MONTH (B3, 0.7.47): what the car plants
>      made of their nameplate, and what they ordered, bought and imported of
>      their parts at the month's rate - the full-rate order is the note's. The
>      fixture is the two works built, their month's rows SET at half the rate
>      (made, ordered, bought and imported, both tones of the page), so the page
>      is read against a month under the nameplate by construction (FS7).
> 
>   8. THE BUYER WEIGHS THE FARE (0.7.49): a household without a car buys one
>      only when its full monthly cost - the payment over its life at the
>      household rate, and a month of fuel - beats a month's pass; where the
> ... (16 more lines in the source)

**Uses:** [HouseholdBalance](HouseholdBalance.md) (53), [Good](Good.md) (42), [InfrastructureManager](InfrastructureManager.md) (32), [Household](Household.md) (22), [Game](Game.md) (16), [FamilyStructure](FamilyStructure.md) (13), [PayTier](PayTier.md) (13), [PriceLevel](PriceLevel.md) (12), [Traffic](Traffic.md) (11), [Sector](Sector.md) (11), [BuildingManager](BuildingManager.md) (9), [TaxPolicy](TaxPolicy.md) (9), [LongPlaytest](LongPlaytest.md) (8), [Motoring](Motoring.md) (7), [GameFiles](GameFiles.md) (6), [ManufacturingCheck](ManufacturingCheck.md) (6), [Trade](Trade.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (5), [GoodsMarket](GoodsMarket.md) (5), [Founding](Founding.md) (4), [MoneyAudit](MoneyAudit.md) (4), [Sectors](Sectors.md) (3), [Automotive](Automotive.md) (2), [Formats](Formats.md) (2), [Bank](Bank.md) (1), [Equity](Equity.md) (1), [Retail](Retail.md) (1), [NationalAccounts](NationalAccounts.md) (1), [BusinessInvestment](BusinessInvestment.md) (1), [NewUnit](NewUnit.md) (1)... and 3 more

**Used by (2):** [RailCheck](RailCheck.md), [VanCheck](VanCheck.md)

## Sections

| line | section |
|---:|---|
| 117 | THE VEHICLES MOVED WITH THE STEEL IN THEM (0.7.120, batch I3; Jerus's |
| 164 | · 1. A CITY WITH NO CARS |
| 200 | · 2. THE PENALTY |
| 265 | · 3. THE LOOP |
| 336 | · 4, 5, 6. IN A CITY |
| 516 | · WHY THE BAR IS 95% AND NOT 100%, and why it is not the plateau this |
| 561 | · THE DEPOSIT AND THE LOAN (2026-09-17) |
| 668 | · AND A FAMILY IN TROUBLE SELLS IT (2026-09-17) |
| 881 | · 7. THE PLANTS' PAGE READS THE MONTH (B3, 0.7.47) |
| 951 | · 8. THE BUYER WEIGHS THE FARE (0.7.49) |
| 1108 | · THE PLAYTEST'S PLAYER ORDERS NO MORE LINES THAN ITS RIDERS FILL |
| 1223 | THE CAR PLANTS' BOOKS IN LINE (MA3, 2026-12-07; docs/studies/manufacturing-margin.md 7.4) |
| 1291 | A CAR DRAWN IS A CAR PAID FOR (OE1, 2026-11-20) |
| 1456 | THE IMPORTS DECLARED ARE WHAT THE HOUSEHOLDS PAID (CI1, 2026-11-22) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 132 | `CarCheck.CARS_WAS_IN` | `44 * PriceLevel.FACTOR, CARS_WAS_OUT = 36 * PriceLevel.FACTOR, VANS_WAS_IN = ...` | The prices to 0.7.119, written down: cars in and out, vans and wagon sets in; fabricated steel out; machinery in and out. |
| 1230 | `CarCheck.VEHICLES_BOUGHT` | `.6663` | Motor vehicles', bodies' and parts' (BEA's 3361MV) purchases outside over their output net of their own, the mean of BEA's 2017, 2022 and 2023 use tables (proto.py's BEA). |
| 1233 | `CarCheck.VEHICLES_ELSEWHERE` | `.0663` | ...and of that, what the game books on a line of its own (power, water, freight, repairs, rent, finance), which no plant's consumables count. |
| 1236 | `CarCheck.VEHICLES_ASSETS_A_SALE` | `.2852` | Motor vehicles' (3361) gross depreciable assets at the year's end, at cost, over a year's shipments (the census's ASTEND over RCPTOT): a plant's build cost is this many years of its sales at the literals' mid-band. |
| 1239 | `CarCheck.VEHICLES_SURPLUS_LOW` | `.13, VEHICLES_SURPLUS_HIGH =.19` | BEA's operating surplus of 3361MV over its output net of its own purchases, its lowest and highest year of 1997-2023 (the study's 5): the industry whose purchases the plants buy. |
| 1242 | `CarCheck.PLANT_BUILD_WAS` | `java.util.Map.of("Vehicle Works", new double[] { 66000, 7260, 1580 }, "Assemb...` | The five plants' build on 0.9.298, before MA3 - cash (thousands at 2025's prices), construction points, materials - cut as one to the census's. |
| 1294 | `CarCheck.EDGE_HOUSEHOLDS` | `1024` | The households in each cell the edge is searched in: a power of two, so the take's count of cars is exact, and enough to want seven whole cars at a free ceiling. |
| 1459 | `CarCheck.IMPORT_BITS_TRIED` | `256` | How many steps of the import price, a bit each, importsArePaid() walks for a month whose two roundings part (CI1). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 83 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 81 | 1433 | **type** `public class CarCheck` | The cars: who buys one, what it costs them, and what it does to the road. |
| 85 | 7 | `static void quietly(Runnable r)` |  |
| 93 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 98 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 104 | 3 | `static boolean same(double a, double b)` | Bitwise. |
| 108 | 8 | `static InfrastructureManager network()` |  |

### THE VEHICLES MOVED WITH THE STEEL IN THEM (0.7.120, batch I3; Jerus's (lines 117-1222)

| line | len | member | says |
|---:|---:|---|---|
| 136 | 4 | `static double marginOf(BuildingsTemplate t, Good vehicle, double price, double fab, double mach)` | What a plant makes of one vehicle over the parts in it (pure): the vehicle at `price`, its fabricated steel at `fab` and its machinery at `mach`, a vehicle's worth of each off its template. |
| 142 | 19 | `static boolean marginsHeld(BuildingManager bm, Good vehicle, double wasIn, double wasOut, java.util.List<String> lines)` | The section's assertions for one vehicle and its plants, at the ends the world quotes (CarCheck, VanCheck and RailCheck call it). |
| 162 | 1060 | `public static void main(String[] args)` |  |

### THE CAR PLANTS' BOOKS IN LINE (MA3, 2026-12-07; docs/studies/manufacturing-margin.md 7.4) (lines 1223-1290)

| line | len | member | says |
|---:|---:|---|---|
| 1248 | 42 | `static void plantBooks(Game works)` | Every car plant's books against its industry's, and Automotive's planner weighing its consumables in `works`, a city with markets and a Vehicle Works standing. |

### A CAR DRAWN IS A CAR PAID FOR (OE1, 2026-11-20) (lines 1291-1455)

| line | len | member | says |
|---:|---:|---|---|
| 1308 | 125 | `static void drawnIsPaid(Game game, HouseholdBalance homes, GoodsMarket carMarket)` | Causes a draw the take refuses: one household's money on the whole-car edge, a car within it at the price the draw is sized at and not at the price it is struck at, and the car market's month read once. |
| 1435 | 8 | `static double firstPriceWithout(HouseholdBalance homes, double ceiling, double lo, double hi)` | The cheapest price, to the bit, at which the households want no car, given one they want a car at (lo) and one they want none at (hi). |
| 1445 | 10 | `static boolean importAt(GoodsMarket m, double p)` | Sets the world's price of a car so the city's import price is p to the bit, if its exchange rate and freight let it be; true when it is. |

### THE IMPORTS DECLARED ARE WHAT THE HOUSEHOLDS PAID (CI1, 2026-11-22) (lines 1456-1513)

| line | len | member | says |
|---:|---:|---|---|
| 1473 | 40 | `static void importsArePaid(Game game, HouseholdBalance homes, GoodsMarket carMarket)` | Causes a month of cars all off a ship in which the two roundings of its one sum part, and reads what the month declares. |

