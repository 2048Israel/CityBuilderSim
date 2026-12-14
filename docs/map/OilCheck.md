# OilCheck.java - 2,471 lines · 48 methods · 10 constants · harnesses

`ham/citybuildersim/OilCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Fuel, from the oil in the ground to the drivers' tanks (0.7.62, batch K;
> the project's spec-land.md 2.7 and section 3's K entry).
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. THE GOODS AND THE BUILDINGS ARE THE SPEC'S. Crude at US$550 a tonne,
>      fuel at a journey's $2.00 over its 1.2 litres - so a city with no
>      refinery pays what it always paid a journey - freight by Good's rule,
>      oil in the ground at 5% of the crude's price, and two sectors after
>      Restaurants (the registry's end when they came). SINCE 0.7.76 (batch O1;
>      docs/studies/spec-oil.md 2.1, 2.3): FUEL is nine products - all at the
>      research's wholesale ladder (petrol and diesel since 0.7.78, batch O2;
>      at FUEL's band before), each litre weighing its good's tonne
>      over its litres - and the refinery a crude unit whose products are
>      THE SLATE of its crude: a tonne of medium crude into 70 L of petrol
>      and 169 L of diesel, not a thousand litres of fuel, the litres
>      balancing to the litre.
> 
>   2. A WELL LIFTS ONLY OWNED OIL. No oil site, no well - the order, the
>      card, the investors all refuse it; an offer with oil bought is one
>      well a site; and what the wells lift is exactly what leaves the
>      ground, the world's oil conserved to the tonne. A well has one post,
>      a diploma's (0.7.84, batch O7; spec-oil 2.6, the research's Q13 -
>      three until then); its decline, its life and its dry sites are
>      WellCheck's.
> 
>   3. THE OIL RUNS OUT, AND THE WELLS RETIRE, as the mines do when the ore
>      does.
> 
>   4. THE REFINERY TAKES THE WELLS' CRUDE FIRST and imports the rest.
> 
>   5. THE DRIVERS AND THE RAILWAY TAKE THE REFINERS' FUEL FIRST, and import
>      only what the tanks do not hold - the drivers' petrol and the
>      railway's diesel since 0.7.76. The drivers' since 0.7.83 (batch O6)
>      through the grocers' forecourts, which draw it at the refiners'
>      price and sell it on at the pump's (sectors.Retail, THE FORECOURTS).
> 
>   6. FUEL'S MONEY AUDIT CLOSES in every month of a city with wells and a
>      refinery: the imported part is the households' PetrolImports (their
>      FuelImports until 0.7.76) - since 0.7.83 the forecourts' import, on
>      Retail's books, and the households' own nothing - the domestic part
>      is on Refining's statement (a sale to the forecourts since 0.7.83,
>      the drivers' bill Retail's sale to them), and the goods foot to the
>      balance of payments - and the
>      tanks, shared among the products, write none of them off: what nobody
>      here buys fills its share to the dump line, then ships - since 0.7.98
>      (batch O14) whatever its share of the crude: the run's every product
>      leaves, nothing of it idled, in months when its share of the line's
>      whole bill, the crude among it, would not have shipped it (until
>      then it idled: on the wholesale ladder, 0.7.78, a medium crude's
>      slate).
> 
>   7. WITH NO REFINERY, THE HOUSEHOLDS PAY TODAY'S BILL AT THE WORLD'S PRICE
>      LEVEL, as every good is priced - the railway's fuel always was. Since
>      0.7.78 (batch O2) the bill is a journey's litres at petrol's place on
>      the wholesale ladder, 63% under 0.7.49's journey at the pump price -
>      the forecourts' wholesale bill since 0.7.83, the drivers paying the
>      pump's price on it.
> 
>   8. A REFINERY IS BUILT FOR THE CITY'S OWN FUEL OR ITS OWN CRUDE
> ... (125 more lines in the source)

**Uses:** [Good](Good.md) (170), [Refining](Refining.md) (106), [Game](Game.md) (70), [Resource](Resource.md) (43), [Sectors](Sectors.md) (39), [Retail](Retail.md) (38), [Sector](Sector.md) (32), [BuildingsTemplate](BuildingsTemplate.md) (23), [TaxPolicy](TaxPolicy.md) (16), [Motoring](Motoring.md) (16), [World](World.md) (15), [Deposit](Deposit.md) (15), [GameFiles](GameFiles.md) (12), [BusinessInvestment](BusinessInvestment.md) (10), [FuelSplit](FuelSplit.md) (10), [Freight](Freight.md) (10), [CityLand](CityLand.md) (9), [NationalAccounts](NationalAccounts.md) (8), [LandManager](LandManager.md) (7), [BuildingManager](BuildingManager.md) (6), [SpreadPlanner](SpreadPlanner.md) (6), [LandParcel](LandParcel.md) (5), [MoneyAudit](MoneyAudit.md) (5), [Founding](Founding.md) (4), [StrategicReserve](StrategicReserve.md) (4), [Oil](Oil.md) (4), [DecisionLog](DecisionLog.md) (4), [GoodsMarket](GoodsMarket.md) (4), [MiningCheck](MiningCheck.md) (3), [PriceLevel](PriceLevel.md) (3)... and 21 more

**Used by (3):** [CpiReferenceFinding](CpiReferenceFinding.md), [KeptCheck](KeptCheck.md), [WellCheck](WellCheck.md)

## Sections

| line | section |
|---:|---|
| 338 | 15. THE TANK FARM (0.7.85) |
| 459 | 16. THE STRATEGIC RESERVE (0.7.85) |
| 673 | 17. THE FUEL DUTY (0.7.103) |
| 799 | 20. THE DRIVERS' PETROL, PAID ONCE (PD1, 2026-11-07) |
| 936 | 13. THE PHASE-1 BUYERS (0.7.83) |
| 1007 | 14. THE FORECOURTS (0.7.83) |
| 1128 | 1. THE GOODS AND THE BUILDINGS |
| 1273 | 2. A WELL LIFTS ONLY OWNED OIL |
| 1342 | 3. THE OIL RUNS OUT |
| 1380 | 4. THE REFINERY TAKES THE WELLS' CRUDE FIRST |
| 1448 | 5. THE DRIVERS AND THE RAILWAY |
| 1532 | 6. THE AUDIT |
| 1788 | 7. NO REFINERY |
| 1846 | 8. WHEN A REFINERY IS BUILT |
| 1961 | 9. ACROSS A SAVE |
| 2016 | 10. A SAVE FROM BEFORE 0.7.76 |
| 2174 | 11. A REFINERY THAT CLOSES |
| 2210 | 12. CRUDE BY GRADE (0.7.79) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 243 | `OilCheck.FILES` | `new java.util.IdentityHashMap<>()` | Each fixture town's save folder, for the reloads (section 9). |
| 676 | `OilCheck.DUTY` | `.000215 * PriceLevel.FACTOR` | The duty a litre the fixture sets, in thousands: the research's Canada-like default for petrol, 21.5 cents a litre (runs/research-pump.md 7). |
| 1131 | `OilCheck.PRODUCTS` | `{ Good.LPG, Good.NAPHTHA, Good.PETROL, Good.JET, Good.DIESEL, Good.LUBRICANTS...` | The nine products of 0.7.76 (spec-oil 2.1), in the spec's table's order. |
| 1135 | `OilCheck.LITRES_A_TONNE` | `{ 1850, 1351, 1320, 1260, 1180, 1127, 1010, Double.NaN, Double.NaN }` | The spec's table (2.1): litres a tonne for the litre goods ([P35]; naphtha and lubricants est., JODI), NaN for the two in tonnes. |
| 1138 | `OilCheck.LADDER` | `{.46, 1.0, 1.20, 1.28, 1.35, 1.89,.98, 1.08,.155 }` | ...and each one's ratio to crude's world middle (the research's ladder, the prototype's RATIO): a litre's, or a tonne's for bitumen and coke. |
| 1141 | `OilCheck.PUMP_LITRE` | `Motoring.CAR_FUEL_PER_JOURNEY / Motoring.LITRES_PER_JOURNEY` | FUEL's import price, 0.7.62 to 0.7.75 (petrol's and diesel's at 0.7.76 and 0.7.77): a journey's pump price over its litres. |
| 1144 | `OilCheck.PETROL_CUT_PCT` | `63, DIESEL_CUT_PCT = 59` | What the ladder takes off the pump price, as the spec gives it (spec-oil 1, item 4): petrol 63%, diesel 59%, to the percent. |
| 1147 | `OilCheck.FOUR_FIGURES` | `5e-4` | The spec's four figures: a price within half a unit in its fourth significant figure. |
| 2218 | `OilCheck.SEA_OIL_SEED` | `518` | The world whose founding site's nearest oil field in the sea is heavy and shallow enough for a jacket: 518, its field 3.5 km out - heavy, 12 sites (a jacket's slots), 58 m deep (fixW1-notes.md, the seed scan) - what s... |
| 2221 | `OilCheck.FIAT_TONNES` | `1_000` | Tonnes of oil a fixture's centre is handed by fiat ahead of the field, so a lift crosses from it into the field: 1,000. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 205 | `static int fails` |  |
| 206 | `static PrintStream out` |  |
| 207 | `static PrintStream quiet` |  |
| 1690 | `double worstBalance` | Worst gap of the tanks' balance, in litres, with its product and month and that month's railway litres. |
| 1691 | `Good worstBalanceGood` |  |
| 1692 | `int worstBalanceMonth` |  |
| 1693 | `int railMonths` |  |
| 1695 | `double worstFill` | Worst miss of the fills against the takers' rows, in litres, and of the card's buyers against the row. |
| 1696 | `Good worstFillGood` |  |
| 1697 | `int worstFillMonth` |  |
| 1698 | `boolean balanced` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 203 | 2269 | **type** `public class OilCheck` | Fuel, from the oil in the ground to the drivers' tanks (0.7.62, batch K; the project's spec-land.md 2.7 and section 3's K entry). |
| 209 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 214 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 219 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 226 | 3 | `static boolean same(double a, double b)` | Bitwise, NaN equal to NaN: a figure that crossed a save (0.7.83). |
| 230 | 5 | `static void quietly(Runnable r)` |  |
| 236 | 5 | `static BuildingsTemplate template(Game g, String name)` |  |
| 253 | 19 | `static Game town(String label, int houses, double spare)` | A town that pays its people and drives: houses, shops, bakeries to work in, power, water, roads and builders, standing, on ground a quarter more than they take (and `spare` more square feet) - small enough that its ce... |
| 274 | 20 | `static LandParcel towardOil(Game game)` | The offer standing nearest the oil field on dry ground nearest the city's site that it does not own (MiningCheck.towardIron(), on oil): what a land well stands on (since 0.7.84 a dry site; the nearest field may lie in... |
| 296 | 9 | `static double auditLine(MoneyAudit.Result r, String label)` | One audit line's figure, read off the month's detail (to the cent, as the detail writes it); 0 when the line is absent. |
| 306 | 31 | `public static void main(String[] args) throws Exception` |  |

### 15. THE TANK FARM (0.7.85) (lines 338-458)

| line | len | member | says |
|---:|---:|---|---|
| 341 | 5 | `static double slateLitres(Refining.Slate one)` | The litres a tonne of medium crude's slate makes, every product: what the tanks are shared by with no unit standing (Refining.getStockCapacity()). |
| 354 | 104 | `static void theTankFarm() throws Exception` | A 600-house town with an Oil Refinery (held, as section 4's is) on imported crude, then a Tank Farm beside it: the store, the room, the order; two months with the refiners' till emptied, so their order for crude - sto... |

### 16. THE STRATEGIC RESERVE (0.7.85) (lines 459-672)

| line | len | member | says |
|---:|---:|---|---|
| 462 | 8 | `static double journalled(Game g, String label)` | The amount of a journal line last month (Game.getTreasuryJournal()), summed; NaN when absent. |
| 479 | 193 | `static void theStrategicReserve() throws Exception` | A 600-house town with four wells and room for a Strategic Reserve: no room, no fill; a fill more than the wells lift, with no refinery to share their crude; the strike after; a refinery (held) and a release it takes a... |

### 17. THE FUEL DUTY (0.7.103) (lines 673-798)

| line | len | member | says |
|---:|---:|---|---|
| 683 | 99 | `static void theFuelDuty() throws Exception` | A 600-house town that drives, with two filling stations, eighteen months on: the dial, then a month with the duty, its money followed to the treasury and the audit, then a year, then a save and an old policy. |
| 784 | 5 | `static double maxed(TaxPolicy p)` | The dial pushed past its cap reads the cap. |
| 791 | 7 | `static double revenueWithout(NationalAccounts na)` | The budget's revenue without its fuel duty line, every other line summed as NationalAccounts.getTotalRevenue() sums them. |

### 20. THE DRIVERS' PETROL, PAID ONCE (PD1, 2026-11-07) (lines 799-935)

| line | len | member | says |
|---:|---:|---|---|
| 802 | 4 | `static double petrolAtHome(Retail pump)` | The statement's petrol sold to the households, the grocers' sale without the duty; 0 when the book holds none. |
| 808 | 3 | `static boolean near(double a, double b)` | Two figures agree to a billionth of the larger (a sum in another order). |
| 813 | 3 | `static boolean rebuiltLinesAgree(double[] rebuilt, double shopping, double fuel)` | The load's rebuilt totals, read before the saved household statement replaces them. |
| 828 | 107 | `static void petrolPaidOnce() throws Exception` | R0c's review found the drivers' petrol in two lines of the households' books: Retail books each litre as a sale of PETROL to the households, so its value is in the shop's sales to them, which the sync hands the books ... |

### 13. THE PHASE-1 BUYERS (0.7.83) (lines 936-1006)

| line | len | member | says |
|---:|---:|---|---|
| 946 | 60 | `static void phaseOneBuyers()` | A town that drives, with two filling stations, two fabrication shops, a machine works and a vehicle works, and a Paved Road ordered: its vans burn diesel, its factories lubricants, the road bitumen and its drivers pet... |

### 14. THE FORECOURTS (0.7.83) (lines 1007-1127)

| line | len | member | says |
|---:|---:|---|---|
| 1009 | 118 | `static void theForecourts() throws Exception` |  |

### 1. THE GOODS AND THE BUILDINGS (lines 1128-1272)

| line | len | member | says |
|---:|---:|---|---|
| 1149 | 123 | `static void goodsAndBuildings()` |  |

### 2. A WELL LIFTS ONLY OWNED OIL (lines 1273-1341)

| line | len | member | says |
|---:|---:|---|---|
| 1275 | 66 | `static void onlyOwnedOil()` |  |

### 3. THE OIL RUNS OUT (lines 1342-1379)

| line | len | member | says |
|---:|---:|---|---|
| 1344 | 35 | `static void theOilRunsOut()` |  |

### 4. THE REFINERY TAKES THE WELLS' CRUDE FIRST (lines 1380-1447)

| line | len | member | says |
|---:|---:|---|---|
| 1382 | 65 | `static Game refineryTakesLocalCrude()` |  |

### 5. THE DRIVERS AND THE RAILWAY (lines 1448-1531)

| line | len | member | says |
|---:|---:|---|---|
| 1450 | 81 | `static void driversAndRailwayTakeLocalFuel(Game g)` |  |

### 6. THE AUDIT (lines 1532-1787)

| line | len | member | says |
|---:|---:|---|---|
| 1534 | 146 | `static void theAudit(Game g)` |  |
| 1688 | 99 | **type** `static final class FuelBooks` | What section 6's 24 months measured for sections 18 and 19 (FW5, 2026-10-25): reads only, taken as each month closes. |
| 1701 | 5 | `static double railLocal(Game g)` _(in OilCheck.FuelBooks)_ | The railway's and its trucks' litres off the tanks, as RefineryViewCheck reads them. |
| 1707 | 57 | `void month(Game g, int month, java.util.Map<Good, Double> opening)` _(in OilCheck.FuelBooks)_ |  |
| 1765 | 10 | `void balanceOfTheTanks(int months)` _(in OilCheck.FuelBooks)_ |  |
| 1776 | 10 | `void everyDrawIsAFill(int months)` _(in OilCheck.FuelBooks)_ |  |

### 7. NO REFINERY (lines 1788-1845)

| line | len | member | says |
|---:|---:|---|---|
| 1790 | 55 | `static void noRefinery()` |  |

### 8. WHEN A REFINERY IS BUILT (lines 1846-1960)

| line | len | member | says |
|---:|---:|---|---|
| 1848 | 103 | `static void whenARefineryIsBuilt()` |  |
| 1953 | 7 | `static double packageEarns(Refining refiners, BusinessInvestment plans, Game g, Refining.Outlook o, double local, double imported)` | The Oil Refinery's package earnings at an outlook with its crude's two prices raised by `local` and `imported` (Refining.packageEstimate()). |

### 9. ACROSS A SAVE (lines 1961-2015)

| line | len | member | says |
|---:|---:|---|---|
| 1963 | 52 | `static void acrossASave(Game g) throws Exception` |  |

### 10. A SAVE FROM BEFORE 0.7.76 (lines 2016-2173)

| line | len | member | says |
|---:|---:|---|---|
| 2019 | 13 | `static void foldUnits(com.google.gson.JsonObject parent, String key)` | A JSON map of numbers by good name: the nine folded into one FUEL figure, as a 0.7.75 refinery made only FUEL. |
| 2034 | 19 | `static void foldMoney(com.google.gson.JsonObject parent, String key)` | ...and a map of money by good name, each side apart. |
| 2054 | 6 | `static com.google.gson.JsonObject sectorOf(com.google.gson.JsonObject save, String key)` |  |
| 2061 | 6 | `static com.google.gson.JsonObject marketOf(com.google.gson.JsonObject save, String good)` |  |
| 2068 | 4 | `static double money(com.google.gson.JsonObject sector, String part, String map, String side)` |  |
| 2084 | 89 | `static Game theSplit(Game g) throws Exception` | A FORMAT-33 SAVE (0.7.75's shape), made from the oil town by folding the nine products back into FUEL - its market (PETROL's price, the nine's strike and history summed), every sector's maps, and the goods held four w... |

### 11. A REFINERY THAT CLOSES (lines 2174-2209)

| line | len | member | says |
|---:|---:|---|---|
| 2182 | 27 | `static void aRefineryCloses(Game g)` | Its refinery bought out and pulled down (the player's hand, so no planner decides it): the next month its tanks are gone, and what they held - the dead stock of the products nobody here buys among it - is shipped at t... |

### 12. CRUDE BY GRADE (0.7.79) (lines 2210-2471)

| line | len | member | says |
|---:|---:|---|---|
| 2224 | 18 | `static Deposit nearestSeaOil(World w)` | The oil field in the sea nearest a world's founding site, among the nine cells round it; null when there is none. |
| 2244 | 10 | `static double[] gradesBetween(double[][] runs, double from, double to)` | The grades of the oil from `from` to `to` tonnes into the city's, by its runs (LandManager.oilRuns()), in Deposit.Grade's order. |
| 2255 | 209 | `static void crudeByGrade() throws Exception` |  |
| 2465 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |

