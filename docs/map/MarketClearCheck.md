# MarketClearCheck.java - 368 lines · 24 methods · 8 constants · harnesses

`ham/citybuildersim/MarketClearCheck.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

> A market that has offers enough gives every buyer its whole bid, and not one step less (MKR1).
> 
> WHY. Markets.clear() took each buyer's share of the local fill as bid * fill / bid, and with the offers covering the bids (fill == bid)
> that product rounds, and the quotient comes out a step low in a few bids in a hundred. The step was bought from the world: RefineryCheck's
> town imported 9.09e-13 barrels (2^-40) against "imported == 0", an import the city's own makers could have filled. The mend is
> Markets.share(): the whole bid when fill >= bid, the pro rata share when not. This harness causes the case the mend is for: a bid chosen so
> that the old share is a step low, a maker holding more than the bids, and the real clearing; it asserts no unit came from the world.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. THE CITY'S WHOLE BID, ALONE. With the city the only bidder, its bid x chosen so (x * x) / x < x, and a maker holding twice x, the city
>      buys nothing from the world and the market imports nothing, to the bit; and so for a family of such x, each in its own clearing.
> 
>   2. A SECTOR'S WHOLE BID BESIDE THE CITY. The same with a sector the only other bidder, its bid b and the city's c chosen so that, with
>      B = b + c, (b * B) / B < b: the sector imports nothing, the market imports nothing, the city buys nothing from the world.
> 
>   3. THE PARTIAL FILL STAYS PRO RATA. With the maker holding half of B, both buyers get the same fraction of their bids at home, the rest
>      from the world, and every unit bid is received: the mend must not turn a short fill into a whole one.
> 
>   4. THE GOODS ARE CONSERVED in those clearings: the maker's stock fell by what it sold and shipped, and no buyer was given more than it asked.
> 
> The city is a trader of the harness's own (Markets.CityTrader), which bids for the one good and records every trade it is handed. It
> reads the sector's bid inside cityBid(), which the clearing calls before it reads the sectors' bids and nothing changes them between.

**Uses:** [Sector](Sector.md) (14), [Good](Good.md) (7), [Game](Game.md) (7), [Trade](Trade.md) (7), [GoodsMarket](GoodsMarket.md) (3), [Markets](Markets.md) (1), [GameFiles](GameFiles.md) (1), [Founding](Founding.md) (1), [CementConcrete](CementConcrete.md) (1)

## Sections

| line | section |
|---:|---|
| 66 | · THE CITY'S TRADER |
| 139 | · THE TOWN, AND ONE CLEARING OF IT |
| 227 | · THE BIDS WHOSE OLD SHARE IS LOW |
| 250 | · THE SECTIONS |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `MarketClearCheck.out` | `System.out` |  |
| 37 | `MarketClearCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 40 | `MarketClearCheck.GOOD` | `Good.THERMAL_COAL` | The good every fixture clears: the city's coal mine makes it (no works stand, so its shed holds what the harness puts there) and the world sells it. |
| 43 | `MarketClearCheck.START` | `4096.5, STEP = 0.37` | Where the search for a bid whose old share is low starts (a number in [4096, 8192), where an ulp is 2^-40) and how far each step goes. |
| 46 | `MarketClearCheck.FAMILY` | `8` | How many such bids section 1's family clears, one clearing each. |
| 49 | `MarketClearCheck.COVERS` | `2, SHORT = 0.5` | The maker's stock when it covers the bids (twice the whole bid) and when it does not (half of it). |
| 52 | `MarketClearCheck.MOST_ULPS` | `256` | The most ulps of the sector's bid the city's bid is stepped by, looking for one whose old share is low. |
| 163 | `MarketClearCheck.runs` | `new ArrayList<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 35 | `static int fails` |  |
| 72 | `final Game g` |  |
| 73 | `final Sector maker` |  |
| 75 | `final double alone` | The city's bid when it is alone (NaN: it is chosen from the sector's bid). |
| 77 | `final double stockTimes` | The maker's stock, in units of the whole bid, set once the whole bid is known. |
| 79 | `int calls, positive, steps` |  |
| 81 | `double users, userBid, cityBid, whole` | What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. |
| 82 | `double stockBefore` |  |
| 83 | `final List<Trade> bought` |  |
| 145 | `final Game g` |  |
| 146 | `final Sector maker` |  |
| 147 | `final int makers` |  |
| 148 | `Sector user` |  |
| 150 | `Runnable ready` | What is done before each clearing: a sector that orders only for what is asked of it is asked again. |
| 157 | `final String label` |  |
| 158 | `final Trader trader` |  |
| 159 | `double bid, offered, imported, userRowBid, userLocal, userImported` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 335 | **type** `public class MarketClearCheck` | A market that has offers enough gives every buyer its whole bid, and not one step less (MKR1). |
| 54 | 4 | `static void check(String label, boolean ok)` |  |
| 59 | 3 | `static boolean near(double a, double b, double rel)` |  |
| 64 | 1 | `static double oldShare(double asked, double bid)` | The old line's share of a whole fill: what x * fill / bid came to when fill == bid. |

### THE CITY'S TRADER (lines 66-138)

| line | len | member | says |
|---:|---:|---|---|
| 71 | 67 | **type** `static final class Trader implements Markets.CityTrader` | A city that bids for the fixture's good alone, or beside the one sector that bids for it, and notes everything it is handed. |
| 85 | 6 | `Trader(Game g, Sector maker, double alone, double stockTimes)` _(in MarketClearCheck.Trader)_ |  |
| 92 | 28 | `public double cityBid(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 121 | 1 | `public double cityOffer(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 123 | 1 | `public void cityBought(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 125 | 1 | `public void citySold(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 127 | 6 | `public void cityCleared(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 134 | 1 | `double local()` _(in MarketClearCheck.Trader)_ |  |
| 136 | 1 | `double world()` _(in MarketClearCheck.Trader)_ |  |

### THE TOWN, AND ONE CLEARING OF IT (lines 139-226)

| line | len | member | says |
|---:|---:|---|---|
| 144 | 10 | **type** `static final class Town` | A founded city with its one maker of the good, and the sector that bids for it where a section has one. |
| 151 | 1 | `Town(Game g, Sector maker, int makers)` _(in MarketClearCheck.Town)_ |  |
| 152 | 1 | `GoodsMarket market()` _(in MarketClearCheck.Town)_ |  |
| 156 | 6 | **type** `static final class Run` | What one clearing left: the market's month, the sector's row, the city's trades, kept before the town is cleared again. |
| 160 | 1 | `Run(String label, Trader trader)` _(in MarketClearCheck.Run)_ |  |
| 165 | 13 | `static Town town(String label)` |  |
| 179 | 5 | `static void clear(Game g)` |  |
| 189 | 16 | `static Run run(String label, Town t, Trader tr)` | One month's clearing of the town with this trader as its city, kept for section 4. |
| 213 | 13 | `static Town cementTown(String label)` | A founded city with a Cement Plant, which bids for coal in the real clearing: the mine makes THERMAL_COAL and the kilns burn it by their recipe. |

### THE BIDS WHOSE OLD SHARE IS LOW (lines 227-249)

| line | len | member | says |
|---:|---:|---|---|
| 232 | 1 | **type** `record Hit(double x, int steps, int total)` | A bid x in [4096, 8192) with (x * x) / x < x, and how many steps of STEP it took to reach it from the one before (or from START). |
| 234 | 15 | `static List<Hit> hits(int n)` |  |

### THE SECTIONS (lines 250-368)

| line | len | member | says |
|---:|---:|---|---|
| 254 | 43 | `static void section1()` |  |
| 298 | 22 | `static void section2(Town t)` |  |
| 321 | 19 | `static void section3(Town t)` |  |
| 341 | 16 | `static void section4()` |  |
| 358 | 10 | `public static void main(String[] args)` |  |

