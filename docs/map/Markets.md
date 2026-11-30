# Markets.java - 857 lines · 41 methods · 1 constants · model

`ham/citybuildersim/Markets.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

> Every goods market in the city, and the month they clear in.
> 
> ONE OBJECT PER GOOD, and one pass a month over all of them. The pass is
> the whole of what used to be EconomyManager.procedureUpdate(),
> priceFoodMarket(), priceIronMarket(), mineIron(), produceFood(),
> updateFinalIndustrialHandler() and CommercialHandler.buyInventory(),
> written once for any good:
> 
>   1. the flow goods are made - a mine lifts what the ground allows
>   2. the seller-priced goods are sold - the shops to the households, the
>      landlords' doors - so a shelf that emptied is restocked below
>   2b. each buyer is told what it can pay for (0.7.12 round 6; Sector, BUY
>      ONLY WHAT IT CAN PAY FOR), so an order for stock it cannot pay for
>      is not placed; a maker's inputs are bought whole
>   3. each traded good, in turn: priced off what the makers will bring and
>      what the buyers intend; offered by the makers at that price; bid for
>      by the users; allocated pro rata both ways; the buyers' shortfall
>      imported if the world sells it; the makers' unsold flow exported if
>      the world buys it
>   4. the stockable goods are made into the warehouses, for next month
>   5. each sector finishes its month
> 
> THE CITY TRADES IN ONE MARKET (0.7.85, batch O8; docs/studies/spec-oil.md
> 2.8): its strategic reserve (StrategicReserve, a CityTrader) bids for crude
> to fill it and offers crude to release it, in crude's clearing beside the
> sectors - its fill pro rata with theirs from the wells and the world for
> the rest, its release pro rata with the wells' offers - and since 0.7.103
> (Jerus's A8) what the buyers do not take of it stays in its tanks, where
> until then it shipped as their unsold crude does. A city with no order
> standing trades nothing, and every figure of the clearing is what it was.
> 
> PRO RATA BOTH WAYS. With one mill and ten shops, or three mines and one
> mill, somebody has to decide who gets what. Every buyer gets the same
> share of its bid and every seller sells the same share of its offer, and
> each pair is recorded as its own trade so the input-tax credit can be
> struck at the supplier's rate - see SalesTaxLedger (two or more, now and
> then, where a remainder's last digits need another give). When the offers cover the
> bids, every buyer is handed its whole bid, exactly; a short fill sums to the
> share with the import to the bid; and no seller gives past what it has, to
> the bit (MKR1; share(), handOver(), less()).
> 
> DRAWS. Building material is not bid for monthly; an order takes it the
> moment it is placed, out of the city's yard first and then from whoever
> makes it, and imports the rest. draw() is that, against the same market
> at the same price, and the units drawn count as demand for next month's
> strike so a city that builds hard makes materials dear.
> 
> NOTHING HERE MOVES MONEY. Trades land in the sectors' ledgers and are
> banked at the strike; see Sector.

**Uses:** [Sector](Sector.md) (31), [Good](Good.md) (30), [GoodsMarket](GoodsMarket.md) (21), [Trade](Trade.md) (16), [Sectors](Sectors.md) (6), [LicenceFees](LicenceFees.md) (2), [WorldMarket](WorldMarket.md) (1), [Game](Game.md) (1), [SupplierCredit](SupplierCredit.md) (1)

**Used by (50):** [BankFailureCheck](BankFailureCheck.md), [BooksCheck](BooksCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessInvestment](BusinessInvestment.md), [CarCheck](CarCheck.md), [CementConcreteCheck](CementConcreteCheck.md), [CoalMiningCheck](CoalMiningCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [DataSave](DataSave.md), [EconomyManager](EconomyManager.md), [EquipmentFit](EquipmentFit.md), [FittingCheck](FittingCheck.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForestryCheck](ForestryCheck.md), [Freight](Freight.md), [FuelSplit](FuelSplit.md), [Game](Game.md), [GdpCheck](GdpCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GoodsMarket](GoodsMarket.md), [Haulage](Haulage.md), [HaulageCheck](HaulageCheck.md), [HomeRailCheck](HomeRailCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [IndustryView](IndustryView.md), [InfrastructureCheck](InfrastructureCheck.md), [InvestCheck](InvestCheck.md), [LuxuryRetail](LuxuryRetail.md), [MarketClearCheck](MarketClearCheck.md), [MaterialsCheck](MaterialsCheck.md), [MiningCheck](MiningCheck.md), [Motoring](Motoring.md), [OilCheck](OilCheck.md), [QuarryingCheck](QuarryingCheck.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [RealEstate](RealEstate.md), [Recipes](Recipes.md), [Restaurants](Restaurants.md), [Retail](Retail.md), [Sector](Sector.md), [SectorFlow](SectorFlow.md), [Sectors](Sectors.md), [SpreadPlanner](SpreadPlanner.md), [StrategicReserve](StrategicReserve.md), [TradeBand](TradeBand.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [WoodProductsCheck](WoodProductsCheck.md)

## Sections

| line | section |
|---:|---|
| 153 | THE MONTH |
| 615 | DRAWS - taken on demand, at the price of the month |
| 751 | READERS |
| 759 | SAVE, RESET, THE REFORM |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 492 | `Markets.HAND_OVER_ROUNDS` | `64` | How many times a hand-over goes round the sellers for what is still to give before it stops: a covered need closes in one or two (handOver()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `private final Map<Good, GoodsMarket> markets` |  |
| 86 | `private CityTrader city` | The city's trader, or null - a harness's bare market (0.7.85). |
| 720 | `private int drawsClosed` | How many draws the last closeMonth() forgot, every market's together (FB3): what a save taken before it would have carried. |
| 770 | `public String good` |  |
| 771 | `public double price, flow, stock, demand` |  |
| 772 | `public double[] taken` |  |
| 773 | `public double imported, exported, localFilled, offered, bid, drawn` |  |
| 778 | `public List<DrawRow> draws` | The month's draws since it last closed (FB3, FW6-C): who sold, who bought, how many units, at what price; the good is this State's. |
| 781 | `public String seller, buyer` |  |
| 782 | `public double units, price` |  |
| 788 | `public Double worldImport, worldExport` | The world's band the month was struck at (WN3): its import and export prices, thousands of world dollars a unit. |
| 790 | `public Double goldExchangeRate` | Gold's spot D$ quote, separate from ordinary goods' lagged, inflation-adjusted rate (GD4). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 60 | 798 | **type** `public final class Markets` | Every goods market in the city, and the month they clear in. |
| 72 | 12 | **type** `public interface CityTrader` | The city as a trader in a market (0.7.85): what it bids for and offers in the month's clearing of a good, and what it bought and sold there - its strategic reserve's crude (StrategicReserve). |
| 74 | 1 | `double cityBid(Good g)` _(in Markets.CityTrader)_ | Units of a good the city bids for in this month's clearing. |
| 76 | 1 | `double cityOffer(Good g)` _(in Markets.CityTrader)_ | ...and offers in it. |
| 78 | 1 | `void cityBought(Trade t)` _(in Markets.CityTrader)_ | A fill it bought: from a seller here, or the world's. |
| 80 | 1 | `void citySold(Trade t)` _(in Markets.CityTrader)_ | A sale it made: to a buyer here, or shipped abroad. |
| 82 | 1 | `void cityCleared(Good g)` _(in Markets.CityTrader)_ | The good's clearing is done: whatever of its bid the month did not fill lapses. |
| 89 | 1 | `public void setCity(CityTrader trader)` | The city's trader (Game.buildWorld()): its strategic reserve. |
| 91 | 3 | `public Markets()` |  |
| 95 | 1 | `public GoodsMarket get(Good g)` |  |
| 97 | 1 | `public Iterable<GoodsMarket> all()` |  |
| 100 | 3 | `public void setExchangeRate(double rate)` | City money per dollar, times the world's price level - since AN1 at the D$ the goods are struck at (EconomyManager.strikeExchangeRate()). |
| 112 | 16 | `public void setWorldBand(WorldMarket world, java.util.function.ToDoubleFunction<Good> exportedLastMonth, java.util.function.ToD...` | Gives every good the world market models its band for the month (Game, THE WORLD MARKET; WN3): from LAST month's exports and imports of it, in units, as the city's record of the month has them (PartnerTrade.monthExpor... |
| 130 | 3 | `public void clearWorldPrices()` | Every market back on the good's literal prices: a city with no world market, or whose market was refused. |
| 135 | 3 | `void clearWorldPricesExcept(Good kept)` | Clears the world-market bands while retaining an independent quote, such as GoldPrice on load. |
| 148 | 4 | `public double getExchangeRate()` | The one rate every market here was told, read off one of them. |

### THE MONTH (lines 153-614)

| line | len | member | says |
|---:|---:|---|---|
| 164 | 5 | `public void startSellerPricedMonth()` | The seller-priced goods' months begin (FB3, FW6-C): every market whose good is not traded forgets last month's trades and tally, as clear() does for each traded good when its clearing starts. |
| 170 | 74 | `public void clearMonth(Sectors sectors, Game game)` |  |
| 246 | 12 | `private double orderValue(Sector s, boolean stock)` | What a sector's orders this month would come to, each at what a unit costs to bring in (GoodsMarket.landedPrice()): its orders for stock, or its inputs. |
| 260 | 14 | `private double coveredOrderValue(Sector s)` | ...and what its orders for the stock its suppliers' credit covers would come to (0.7.44; SupplierCredit): nothing without one. |
| 276 | 168 | `private void clear(Good g, Sectors sectors)` | Prices one good, then everybody trades it. |
| 456 | 4 | `private static double share(double asked, double fill, double bid)` | A buyer's share of the month's local fill: its whole bid, exactly, when the offers cover the bids (fill >= bid), its pro rata share otherwise. |
| 471 | 16 | `static double[][] allocate(double[][] onOffer, double offered, double[] asks, double bid, Give[] to)` | One clearing's hand-over, whole (THE RECEIPTS ARE THE BOOKINGS): what each seller offers (`onOffer`: the makers, then the city's release; each as doubles that sum to it, largest first, less()), handed to the buyers (`... |
| 489 | 1 | **type** `interface Give` | One give of a hand-over: seller `seller` (onOffer's index) hands the buyer `units`, booked as its own trade. |
| 489 | 1 | `void units(int seller, double units)` _(in Markets.Give)_ |  |
| 517 | 17 | `private static void handOver(double[][] needs, int j, double take, double[][] onOffer, double offered, double[][] left, Give give)` | One buyer's take, handed over by the sellers (THE RECEIPTS ARE THE BOOKINGS). |
| 541 | 7 | `private static void giveOf(int i, double want, double[][] needs, int j, double[][] left, Give give)` | Seller i gives buyer j what it can of `want`, in one trade: at most `want`, the largest double of the buyer's need and the largest of what the seller has left, so never past either; both lowered by it, exactly (less()... |
| 566 | 16 | `static double[] less(double[] held, double units)` | An exact amount less some units, exactly. |
| 584 | 15 | `private static double[] lessExactly(double[] held, double units)` | less() where two doubles do not hold what is left: the decimals of it, and the largest double at or below what is left of them, over and over. |
| 601 | 4 | `private static double twoSumError(double x, double y, double s)` | What x + y rounded off, exactly: x + y == s + the error, s being fl(x + y) (Knuth's TwoSum). |
| 607 | 7 | `private void trade(GoodsMarket m, Sector seller, Sector buyer, double units, double price)` | One local fill between two sectors, booked both sides. |

### DRAWS - taken on demand, at the price of the month (lines 615-750)

| line | len | member | says |
|---:|---:|---|---|
| 620 | 3 | **type** `public record Draw(double units, double local, double imported, double localCost, double importCost)` | What a draw came to. |
| 621 | 1 | `public double cost()` _(in Markets.Draw)_ |  |
| 629 | 3 | `public Draw quote(Good g, double units, Sectors sectors)` | What a draw WOULD come to, at today's prices, without taking anything - the quote the build screen shows and the affordability check uses. |
| 639 | 12 | `public Draw quote(Good g, double units, Sectors sectors, double takenAhead)` | ...with `takenAhead` units of the makers' stock drawn first by orders placed before this one (0.7.83: the refiners' bitumen a run's earlier roads take as they are placed - Game.buildRunInvoice()). |
| 659 | 43 | `public Draw draw(Good g, Sector buyer, String buyerKey, double units, Sectors sectors)` | Takes units of a good now, from whoever makes and holds it, and imports the rest. |
| 711 | 7 | `public void closeMonth()` | The month is over: every market forgets the draws it kept (FW5, 2026-10-25). |
| 723 | 1 | `public int drawsClosedLastMonth()` | ...read. |
| 741 | 9 | `public void rowDrawsBeforeStrike(Sectors sectors)` | Puts the draws made before the strike back on their sellers' rows (FW5, 2026-10-25). |

### READERS (lines 751-758)

| line | len | member | says |
|---:|---:|---|---|
| 756 | 1 | `public double importedUnits(Good g)` | Units the world sold the city this month, of one good, from the markets' own record. |
| 757 | 1 | `public double exportedUnits(Good g)` |  |

### SAVE, RESET, THE REFORM (lines 759-857)

| line | len | member | says |
|---:|---:|---|---|
| 769 | 23 | **type** `public static final class State` | One market as a save carries it: the price it traded at, the strike behind it and, since FW6 (2026-10-25), the month's tally (units imported, exported, filled at home, offered, bid) and the units drawn since the last ... |
| 780 | 4 | **type** `public static final class DrawRow` _(in Markets.State)_ | One of the month's draws, as a save carries it (FB3, FW6-C): a Trade without its good. |
| 793 | 36 | `public List<State> toState()` |  |
| 830 | 19 | `public void restore(List<State> saved)` |  |
| 850 | 3 | `public void reset()` |  |
| 854 | 3 | `public void redenominate(double scale)` |  |

