# MarketClearCheck.java - 712 lines · 48 methods · 15 constants · harnesses

`ham/citybuildersim/MarketClearCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> A market that has offers enough gives every buyer its whole bid, and the buyer imports nothing (MKR1).
> 
> WHY. Markets.clear() took each buyer's share of the local fill as bid * fill / bid, and with the offers covering the bids (fill == bid)
> that product rounds, and the quotient comes out a step low in about one bid in twelve. The step was bought from the world: RefineryCheck's
> town imported 9.09e-13 barrels (2^-40) against "imported == 0", an import the city's own makers could have filled. The mend is
> Markets.share() (the whole bid when fill >= bid, the pro rata share when not) and Markets.handOver() (each seller gives its pro rata piece,
> the one with most on offer what is still to give, and in a short fill nobody more than it has left). This harness causes the cases: bids and offers chosen so that the old
> lines come out a step off, in the real clearing. An import is judged to the bit; a buyer's units are judged to the bit where one seller
> gives them, and as the model sums them (doubles, in the trades' order) where several do; the books to 1e-12, as before.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. THE CITY'S WHOLE BID, ALONE. With the city the only bidder, its bid x chosen so (x * x) / x < x, and a maker holding twice x, the city
>      buys nothing from the world and the market imports nothing, and the city's trades sum to x; and so for a family of such x.
> 
>   2. A SECTOR'S WHOLE BID BESIDE THE CITY. The same with a sector the only other bidder, its bid b and the city's c chosen so that, with
>      B = b + c, (b * B) / B < b: both are given their bids, the sector imports nothing, the city buys nothing from the world.
> 
>   3. THE LONE SELLER OFFERING TWICE THE BID. The city alone bidding x, the maker holding 2x, with x * (2x) / (2x) < x in doubles (it is
>      the same quotient as (x * x) / x, a power of two being exact): the one trade is x, to the bit.
> 
>   4. THE MINE AND THE CITY'S RELEASE, THE BID COVERED. Offers unequal and not round, chosen so the pro rata pieces bid * o / O do not add
>      up to the bid in doubles: the two sellers' units add up to it and nothing is imported, in both orders of who has more on offer.
> 
>   5. TWO OFFERS THAT ARE THE BID, EXACTLY (REV-MKR1). 1/2 + 2^-53 and 1/2 - 2^-53 against a bid of 1, and the same about half the sector's
>      bid in the real clearing: both sold whole, nothing imported. Main delivers both offers, so this one holds what main had. And seeded
>      clearings of several buyers and sellers whose offers sum to the bids in doubles: nothing is left to import, whatever the pieces round to.
> 
>   6. THE SHORT FILL STAYS PRO RATA. The maker holding half of B, two buyers: each the same fraction of its bid at home and the rest from the
>      world; and the mine and the release holding about 0.6 of the sector's bid: each seller in proportion, local plus imported the bid.
> 
>   7. THE BOOKS OF EVERY CLEARING ABOVE. In each: a covered buyer given its bid at home and nothing from the world; a short one's units at
>      home and abroad its bid; no seller past its offer; the sellers' units the buyers'; the city handed what the market recorded; the money
>      each side booked (Sector.bookSale, Sector.bookPurchase: the sales, the purchases from each supplier, the imports) moved by the values
>      of the trades; and the maker's stock fell by what it sold and shipped.
> 
> The city is a trader of the harness's own (Markets.CityTrader), which bids for the one good (or releases it) and records every trade it
> is handed. It reads the sector's bid inside cityBid(), which the clearing calls before it reads the sectors' bids and nothing changes
> them between, and it sets the maker's stock and the release from that bid.

**Uses:** [Trade](Trade.md) (44), [Sector](Sector.md) (18), [Good](Good.md) (10), [Game](Game.md) (8), [Markets](Markets.md) (4), [GoodsMarket](GoodsMarket.md) (3), [GameFiles](GameFiles.md) (1), [Founding](Founding.md) (1), [CementConcrete](CementConcrete.md) (1)

## Sections

| line | section |
|---:|---|
| 136 | · THE CITY'S TRADER |
| 245 | · THE TOWN, AND ONE CLEARING OF IT |
| 384 | · THE BIDS WHOSE OLD SHARE IS LOW |
| 407 | · THE BOOKS OF ONE CLEARING |
| 471 | · THE SECTIONS |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 57 | `MarketClearCheck.out` | `System.out` |  |
| 58 | `MarketClearCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 61 | `MarketClearCheck.GOOD` | `Good.THERMAL_COAL` | The good every fixture clears: the city's coal mine makes it (no works stand, so its shed holds what the harness puts there) and the world sells it. |
| 64 | `MarketClearCheck.START` | `4096.5, STEP = 0.37` | Where the search for a bid whose old share is low starts (a number in [4096, 8192), where an ulp is 2^-40) and how far each step goes. |
| 67 | `MarketClearCheck.FAMILY` | `8` | How many such bids section 1's family clears, one clearing each. |
| 70 | `MarketClearCheck.COVERS` | `2, SHORT = 0.5` | The maker's stock when it covers the bids (twice the whole bid) and when it does not (half of it). |
| 73 | `MarketClearCheck.MOST_ULPS` | `256` | The most ulps of the sector's bid the city's bid is stepped by, looking for one whose old share is low. |
| 76 | `MarketClearCheck.BIG` | `1.9137, SMALL = 0.3719, SMALL_STEP = 0.0137` | The big offer of two sellers' and the small one's first try, in units of the bid, and the step every search for an offer that rounds takes: all off a round number, so no offer is one. |
| 78 | `MarketClearCheck.MIXES` | `200` | How many tries a search for offers that round gets. |
| 81 | `MarketClearCheck.SHORT_MINE` | `0.2113, SHORT_RELEASE = 0.3887` | The two offers of the short fill with several sellers, in units of the bid: the mine's and the city's release (0.6 of the bid together). |
| 84 | `MarketClearCheck.FIXTURES` | `9` | The clearings sections 1 to 6 make besides the family's: 1, 2, 3, two in 4, two in 5 and two in 6. |
| 87 | `MarketClearCheck.SIZED` | `10_000` | The seeded clearings of offers sized to the bids (section 5), and their seed. |
| 88 | `MarketClearCheck.SEED` | `20261129L` |  |
| 91 | `MarketClearCheck.CLOSE` | `1e-12` | What the books may differ by, relative: their sums are doubles. |
| 309 | `MarketClearCheck.runs` | `new ArrayList<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `static int fails` |  |
| 167 | `final Game g` |  |
| 168 | `final Sector maker` |  |
| 170 | `final double alone` | The city's bid when it is alone (NaN: it is chosen from the sector's bid; 0: it does not bid, and releases). |
| 172 | `final DoubleFunction<double[]> picks` | What the maker holds and the city releases, once the whole bid is known (fixed(), pieces(), halves()). |
| 174 | `int calls, positive, steps, tries` |  |
| 175 | `boolean found` |  |
| 177 | `double users, userBid, cityBid, whole` | What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. |
| 179 | `double stockSet, releaseSet` | What was picked: the maker's stock and the city's release, in units. |
| 180 | `double stockBefore` |  |
| 181 | `final List<Trade> bought` |  |
| 182 | `final List<Trade> sold` |  |
| 251 | `final Game g` |  |
| 252 | `final Sector maker` |  |
| 253 | `final int makers` |  |
| 254 | `Sector user` |  |
| 256 | `Runnable ready` | What is done before each clearing: a sector that orders only for what is asked of it is asked again. |
| 288 | `final String label` |  |
| 289 | `final Town town` |  |
| 290 | `final Trader trader` |  |
| 291 | `double bid, offered, imported, userRowBid, userLocal, userImported` |  |
| 293 | `List<Trade> trades` | The coal market's month in record order, and every market's, which is what the ledgers across goods are told. |
| 294 | `Snap moved` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 55 | 658 | **type** `public class MarketClearCheck` | A market that has offers enough gives every buyer its whole bid, and the buyer imports nothing (MKR1). |
| 93 | 4 | `static void check(String label, boolean ok)` |  |
| 98 | 3 | `static boolean near(double a, double b, double rel)` |  |
| 103 | 1 | `static double oldShare(double asked, double bid)` | The old line's share of a whole fill: what x * fill / bid came to when fill == bid. |
| 106 | 4 | `static boolean piecesMiss(double x, double o1, double o2)` | The old pieces of two offers o1, o2 (O = o1 + o2) of a take x, x * o / O each, do not add up to x in doubles: the condition a mix causes. |
| 111 | 1 | `static BigDecimal bd(double d)` |  |
| 113 | 1 | `static boolean is(BigDecimal a, double b)` |  |
| 116 | 5 | `static BigDecimal units(List<Trade> trades, Predicate<Trade> which)` | The units of the trades that are wanted, summed exactly. |
| 123 | 5 | `static double summed(List<Trade> trades, Predicate<Trade> which)` | The units of the trades that are wanted as the model sums them: doubles, in the trades' order. |
| 130 | 5 | `static double values(List<Trade> trades, Predicate<Trade> which)` | The values of the trades that are wanted (ledgers are doubles, so these are too). |

### THE CITY'S TRADER (lines 136-244)

| line | len | member | says |
|---:|---:|---|---|
| 141 | 3 | `static DoubleFunction<double[]> fixed(double stock, double release)` | What the mine holds and the city releases, in units, for a whole bid: {stock, release, found (1 or 0), tries}; here a multiple of it each. |
| 146 | 10 | `static DoubleFunction<double[]> pieces(double stock, double release, double from)` | Two offers whose old pieces of the fill miss it: the one that is NaN is searched from `from` of the bid in steps of SMALL_STEP. |
| 158 | 6 | `static DoubleFunction<double[]> halves(boolean mineHasMore)` | Two offers a step above and a step below half the bid, that are the bid exactly. |
| 166 | 78 | **type** `static final class Trader implements Markets.CityTrader` | A city that bids for the fixture's good alone, or beside the one sector that bids for it, or only releases it, and notes everything it is handed. |
| 184 | 1 | `Trader(Game g, Sector maker, double alone, double stockTimes)` _(in MarketClearCheck.Trader)_ |  |
| 186 | 6 | `Trader(Game g, Sector maker, double alone, DoubleFunction<double[]> picks)` _(in MarketClearCheck.Trader)_ |  |
| 193 | 35 | `public double cityBid(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 229 | 1 | `public double cityOffer(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 231 | 1 | `public void cityBought(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 233 | 1 | `public void citySold(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 235 | 6 | `public void cityCleared(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 242 | 1 | `double world()` _(in MarketClearCheck.Trader)_ |  |

### THE TOWN, AND ONE CLEARING OF IT (lines 245-383)

| line | len | member | says |
|---:|---:|---|---|
| 250 | 10 | **type** `static final class Town` | A founded city with its one maker of the good, and the sector that bids for it where a section has one. |
| 257 | 1 | `Town(Game g, Sector maker, int makers)` _(in MarketClearCheck.Town)_ |  |
| 258 | 1 | `GoodsMarket market()` _(in MarketClearCheck.Town)_ |  |
| 262 | 7 | **type** `record Snap(double soldHome, double localSales, double boughtHome, double boughtAbroad, double fromMine, do...` | The money the ledgers of the maker and the sector hold, for the good or in all: what a clearing moved is the difference of two of these. |
| 264 | 4 | `Snap minus(Snap o)` _(in MarketClearCheck.Snap)_ |  |
| 275 | 10 | `static Snap snap(Town t)` | The maker's sales of the good at home and in all, and the sector's purchases of it at home and abroad, from the maker, from the city, its imports in all, and the consumables among them: the works' month of them is bou... |
| 287 | 21 | **type** `static final class Run` | What one clearing left: the market's month, the sector's row, the city's trades, the ledgers' moves, kept before the town is cleared again. |
| 295 | 1 | `Run(String label, Town town, Trader trader)` _(in MarketClearCheck.Run)_ |  |
| 297 | 1 | `String user()` _(in MarketClearCheck.Run)_ |  |
| 298 | 1 | `String mine()` _(in MarketClearCheck.Run)_ |  |
| 299 | 1 | `double userBid()` _(in MarketClearCheck.Run)_ |  |
| 301 | 1 | `BigDecimal local(String buyer)` _(in MarketClearCheck.Run)_ | What a buyer received from the sellers here, from the world, and what a seller gave to the buyers here (not to the world), exactly. |
| 302 | 1 | `BigDecimal world(String buyer)` _(in MarketClearCheck.Run)_ |  |
| 303 | 1 | `BigDecimal gave(String seller)` _(in MarketClearCheck.Run)_ |  |
| 305 | 1 | `double here(String buyer)` _(in MarketClearCheck.Run)_ | What a buyer received here, and all it received, as the model sums them. |
| 306 | 1 | `double received(String buyer)` _(in MarketClearCheck.Run)_ |  |
| 311 | 13 | `static Town town(String label)` |  |
| 325 | 5 | `static void clear(Game g)` |  |
| 336 | 22 | `static Run run(String label, Town t, Trader tr)` | One month's clearing of the town with this trader as its city, kept for section 7. |
| 366 | 17 | `static Town cementTown(String label)` | A founded city with a Cement Plant, which bids for coal in the real clearing: the mine makes THERMAL_COAL and the kilns burn it by their recipe. |

### THE BIDS WHOSE OLD SHARE IS LOW (lines 384-406)

| line | len | member | says |
|---:|---:|---|---|
| 389 | 1 | **type** `record Hit(double x, int steps, int total)` | A bid x in [4096, 8192) with (x * x) / x < x, and how many steps of STEP it took to reach it from the one before (or from START). |
| 391 | 15 | `static List<Hit> hits(int n)` |  |

### THE BOOKS OF ONE CLEARING (lines 407-470)

| line | len | member | says |
|---:|---:|---|---|
| 416 | 54 | `static Map<String, Boolean> audit(Run r)` | What a clearing's trades say, each fact a sentence and whether it holds: the buyers' units against their bids, the sellers against their offers, the sellers against the buyers, the city against the market, and the mon... |

### THE SECTIONS (lines 471-712)

| line | len | member | says |
|---:|---:|---|---|
| 475 | 43 | `static void section1(Town t, List<Hit> hits)` |  |
| 519 | 24 | `static void section2(Town t)` |  |
| 544 | 22 | `static void section3(Town t, List<Hit> hits)` |  |
| 567 | 21 | `static void section4(Town t)` |  |
| 590 | 25 | `static void sized()` | Seeded clearings of two to four sellers and as many buyers, the offers sized so that they sum to the bids in doubles. |
| 616 | 23 | `static void section5(Town t)` |  |
| 640 | 37 | `static void section6(Town t)` |  |
| 678 | 18 | `static void section7()` |  |
| 697 | 15 | `public static void main(String[] args)` |  |

