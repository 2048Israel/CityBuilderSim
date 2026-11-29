# MarketClearCheck.java - 727 lines · 47 methods · 13 constants · harnesses

`ham/citybuildersim/MarketClearCheck.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

> A market that has offers enough gives every buyer its whole bid, and not one step less (MKR1); and every receipt is the bookings.
> 
> WHY. Markets.clear() took each buyer's share of the local fill as bid * fill / bid, and with the offers covering the bids (fill == bid)
> that product rounds, and the quotient comes out a step low in a few bids in a hundred. The step was bought from the world: RefineryCheck's
> town imported 9.09e-13 barrels (2^-40) against "imported == 0", an import the city's own makers could have filled. The mend is
> Markets.share() (the whole bid when fill >= bid, the pro rata share when not) and Markets.handOver() (each buyer's take given seller by
> seller on the grid of its bid's last digit, the seller with most on offer the rest, none past its offer), and the import line books the
> bid less what was given. So the trades ARE the receipts: a covered buyer's units sum to its bid exactly and it imports nothing; a short
> fill's local and imported units sum to the bid exactly. This harness causes the cases the mend is for: bids chosen so that the old pieces
> are a step low, sellers holding more than the bids, and the real clearing; and it sums the month's trades with BigDecimal, never with a
> tolerance of an ulp, which is how a step went by unseen once.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. THE CITY'S WHOLE BID, ALONE. With the city the only bidder, its bid x chosen so (x * x) / x < x, and a maker holding twice x, the city
>      buys nothing from the world and the market imports nothing, and the city's trades sum to x exactly; and so for a family of such x.
> 
>   2. A SECTOR'S WHOLE BID BESIDE THE CITY. The same with a sector the only other bidder, its bid b and the city's c chosen so that, with
>      B = b + c, (b * B) / B < b: both are given their bids exactly, the sector imports nothing, the city buys nothing from the world.
> 
>   3. THE PARTIAL FILL STAYS PRO RATA. With the maker holding half of B, both buyers get the same fraction of their bids at home, the rest
>      from the world, and local plus imported is the bid, exactly: the mend must not turn a short fill into a whole one.
> 
>   4. THE LONE SELLER OFFERING TWICE THE BID. The city alone bidding x, the maker holding 2x, with x * (2x) / (2x) < x in doubles (it is
>      the same quotient as (x * x) / x, a power of two being exact): the one trade is x, to the bit, and the books agree.
> 
>   5. SEVERAL SELLERS, THE BID COVERED. The sector's bid, the maker's stock and the city's release unequal and not round, chosen so the
>      pro rata pieces bid * o / O do not add up to the bid in doubles: the trades of the two sellers sum to the bid, exactly, in both orders
>      of who has more on offer. The scan for a good with two maker sectors and a user apart from them is printed.
> 
>   6. THE CITY'S RELEASE ALONE. The maker holding none, the city releasing R >= the bid chosen so (b * R) / R < b: the sector's receipts
>      are its bid, exactly, all from the release, which gave no more than R, and citySold was handed exactly those units.
> 
>   7. A SHORT FILL WITH SEVERAL SELLERS. Offers summing to about 0.6 of the bid: local plus imported is the bid, exactly, the local share
>      is offered / bid, no seller gave past its offer.
> 
>   8. THE BOOKS OF EVERY CLEARING ABOVE. In each: every buyer's receipts exact (covered: its bid at home and nothing abroad; short: local
>      plus imported is the bid); no seller past its offer; the market's local trades are the buyers' receipts at home; in a covered
>      clearing the sellers' units given are the sum of the bids; the city was handed what the market recorded; the money each side booked
>      (Sector.bookSale, Sector.bookPurchase: the sales, the purchases from each supplier, the imports) moved by the values of the trades;
>      and the maker's stock fell by what it sold and shipped.
> 
> The city is a trader of the harness's own (Markets.CityTrader), which bids for the one good (or releases it) and records every trade it
> is handed. It reads the sector's bid inside cityBid(), which the clearing calls before it reads the sectors' bids and nothing changes
> them between, and it sets the maker's stock and the release from that bid.

**Uses:** [Trade](Trade.md) (46), [Sector](Sector.md) (19), [Good](Good.md) (13), [Game](Game.md) (9), [GoodsMarket](GoodsMarket.md) (3), [Markets](Markets.md) (1), [GameFiles](GameFiles.md) (1), [Founding](Founding.md) (1), [CementConcrete](CementConcrete.md) (1)

## Sections

| line | section |
|---:|---|
| 132 | · THE CITY'S TRADER |
| 246 | · THE TOWN, AND ONE CLEARING OF IT |
| 382 | · THE BIDS WHOSE OLD SHARE IS LOW |
| 405 | · THE BOOKS OF ONE CLEARING |
| 478 | · THE SECTIONS |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 63 | `MarketClearCheck.out` | `System.out` |  |
| 64 | `MarketClearCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 67 | `MarketClearCheck.GOOD` | `Good.THERMAL_COAL` | The good every fixture clears: the city's coal mine makes it (no works stand, so its shed holds what the harness puts there) and the world sells it. |
| 70 | `MarketClearCheck.START` | `4096.5, STEP = 0.37` | Where the search for a bid whose old share is low starts (a number in [4096, 8192), where an ulp is 2^-40) and how far each step goes. |
| 73 | `MarketClearCheck.FAMILY` | `8` | How many such bids section 1's family clears, one clearing each. |
| 76 | `MarketClearCheck.COVERS` | `2, SHORT = 0.5` | The maker's stock when it covers the bids (twice the whole bid) and when it does not (half of it). |
| 79 | `MarketClearCheck.MOST_ULPS` | `256` | The most ulps of the sector's bid the city's bid is stepped by, looking for one whose old share is low. |
| 82 | `MarketClearCheck.BIG` | `1.9137, SMALL = 0.3719, SMALL_STEP = 0.0137` | The big offer of two sellers' and the small one's first try, in units of the bid, and the step every search for an offer that rounds takes: all off a round number, so no offer is one. |
| 84 | `MarketClearCheck.MIXES` | `200` | How many tries a search for offers that round gets. |
| 87 | `MarketClearCheck.RELEASE` | `1.5` | The city's release where it is alone, in units of the bid, before the search for one whose old piece is low steps it up. |
| 90 | `MarketClearCheck.SHORT_MINE` | `0.2113, SHORT_RELEASE = 0.3887` | The two offers of the short fill with several sellers, in units of the bid: the mine's and the city's release (0.6 of the bid together). |
| 93 | `MarketClearCheck.FIXTURES` | `8` | The clearings sections 1 to 7 make besides the family's: 1, 2, 3, 4, two in 5, 6 and 7. |
| 307 | `MarketClearCheck.runs` | `new ArrayList<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `static int fails` |  |
| 166 | `final Game g` |  |
| 167 | `final Sector maker` |  |
| 169 | `final double alone` | The city's bid when it is alone (NaN: it is chosen from the sector's bid; 0: it does not bid, and releases). |
| 171 | `final DoubleFunction<double[]> picks` | What the maker holds and the city releases, once the whole bid is known (fixed(), pieces(), lowRelease()). |
| 173 | `int calls, positive, steps, tries` |  |
| 174 | `boolean found` |  |
| 176 | `double users, userBid, cityBid, whole` | What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. |
| 178 | `double stockTimes, releaseTimes, stockSet, releaseSet` | What was picked: the multiples of the whole bid, and the maker's stock and the city's release set from them. |
| 179 | `double stockBefore` |  |
| 180 | `final List<Trade> bought` |  |
| 181 | `final List<Trade> sold` |  |
| 252 | `final Game g` |  |
| 253 | `final Sector maker` |  |
| 254 | `final int makers` |  |
| 255 | `Sector user` |  |
| 257 | `Runnable ready` | What is done before each clearing: a sector that orders only for what is asked of it is asked again. |
| 289 | `final String label` |  |
| 290 | `final Town town` |  |
| 291 | `final Trader trader` |  |
| 292 | `double bid, offered, imported, userRowBid, userLocal, userImported` |  |
| 294 | `List<Trade> trades` | The coal market's month in record order, and every market's, which is what the ledgers across goods are told. |
| 295 | `Snap moved` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 667 | **type** `public class MarketClearCheck` | A market that has offers enough gives every buyer its whole bid, and not one step less (MKR1); and every receipt is the bookings. |
| 95 | 4 | `static void check(String label, boolean ok)` |  |
| 100 | 3 | `static boolean near(double a, double b, double rel)` |  |
| 105 | 1 | `static double oldShare(double asked, double bid)` | The old line's share of a whole fill: what x * fill / bid came to when fill == bid. |
| 108 | 5 | `static boolean piecesMiss(double x, double o1, double o2)` | The old pieces of two offers o1, o2 (O = o1 + o2) of a whole bid x, x * o / O each, do not add up to x in doubles: the condition a mix causes. |
| 114 | 1 | `static BigDecimal bd(double d)` |  |
| 116 | 1 | `static boolean is(BigDecimal a, double b)` |  |
| 119 | 5 | `static BigDecimal units(List<Trade> trades, Predicate<Trade> which)` | The units of the trades that are wanted, summed exactly. |
| 126 | 5 | `static double values(List<Trade> trades, Predicate<Trade> which)` | The values of the trades that are wanted (ledgers are doubles, so these are too). |

### THE CITY'S TRADER (lines 132-245)

| line | len | member | says |
|---:|---:|---|---|
| 137 | 3 | `static DoubleFunction<double[]> fixed(double stock, double release)` | What the mine holds and the city releases as multiples of the whole bid, for a whole bid: {stock times, release times, found (1 or 0), tries}. |
| 142 | 10 | `static DoubleFunction<double[]> pieces(double stock, double release)` | Two offers whose old pieces miss the bid: the one that is NaN is the small one, searched from SMALL in steps of SMALL_STEP. |
| 154 | 9 | `static DoubleFunction<double[]> lowRelease()` | The city's release alone, from RELEASE of the bid, stepped up until its old piece (b * R) / R is a step low. |
| 165 | 80 | **type** `static final class Trader implements Markets.CityTrader` | A city that bids for the fixture's good alone, or beside the one sector that bids for it, or only releases it, and notes everything it is handed. |
| 183 | 1 | `Trader(Game g, Sector maker, double alone, double stockTimes)` _(in MarketClearCheck.Trader)_ |  |
| 185 | 6 | `Trader(Game g, Sector maker, double alone, DoubleFunction<double[]> picks)` _(in MarketClearCheck.Trader)_ |  |
| 192 | 37 | `public double cityBid(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 230 | 1 | `public double cityOffer(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 232 | 1 | `public void cityBought(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 234 | 1 | `public void citySold(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 236 | 6 | `public void cityCleared(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 243 | 1 | `double world()` _(in MarketClearCheck.Trader)_ |  |

### THE TOWN, AND ONE CLEARING OF IT (lines 246-381)

| line | len | member | says |
|---:|---:|---|---|
| 251 | 10 | **type** `static final class Town` | A founded city with its one maker of the good, and the sector that bids for it where a section has one. |
| 258 | 1 | `Town(Game g, Sector maker, int makers)` _(in MarketClearCheck.Town)_ |  |
| 259 | 1 | `GoodsMarket market()` _(in MarketClearCheck.Town)_ |  |
| 263 | 7 | **type** `record Snap(double soldHome, double localSales, double boughtHome, double boughtAbroad, double fromMine, do...` | The money the ledgers of the maker and the sector hold, for the good or in all: what a clearing moved is the difference of two of these. |
| 265 | 4 | `Snap minus(Snap o)` _(in MarketClearCheck.Snap)_ |  |
| 276 | 10 | `static Snap snap(Town t)` | The maker's sales of the good at home and in all, and the sector's purchases of it at home and abroad, from the maker, from the city, its imports in all, and the consumables among them: the works' month of them is bou... |
| 288 | 18 | **type** `static final class Run` | What one clearing left: the market's month, the sector's row, the city's trades, the ledgers' moves, kept before the town is cleared again. |
| 296 | 1 | `Run(String label, Town town, Trader trader)` _(in MarketClearCheck.Run)_ |  |
| 298 | 1 | `String user()` _(in MarketClearCheck.Run)_ |  |
| 299 | 1 | `String mine()` _(in MarketClearCheck.Run)_ |  |
| 300 | 1 | `double userBid()` _(in MarketClearCheck.Run)_ |  |
| 302 | 1 | `BigDecimal local(String buyer)` _(in MarketClearCheck.Run)_ | What a buyer received from the sellers here, from the world, and what a seller gave to the buyers here (not to the world), exactly. |
| 303 | 1 | `BigDecimal world(String buyer)` _(in MarketClearCheck.Run)_ |  |
| 304 | 1 | `BigDecimal gave(String seller)` _(in MarketClearCheck.Run)_ |  |
| 309 | 13 | `static Town town(String label)` |  |
| 323 | 5 | `static void clear(Game g)` |  |
| 334 | 22 | `static Run run(String label, Town t, Trader tr)` | One month's clearing of the town with this trader as its city, kept for section 8. |
| 364 | 17 | `static Town cementTown(String label)` | A founded city with a Cement Plant, which bids for coal in the real clearing: the mine makes THERMAL_COAL and the kilns burn it by their recipe. |

### THE BIDS WHOSE OLD SHARE IS LOW (lines 382-404)

| line | len | member | says |
|---:|---:|---|---|
| 387 | 1 | **type** `record Hit(double x, int steps, int total)` | A bid x in [4096, 8192) with (x * x) / x < x, and how many steps of STEP it took to reach it from the one before (or from START). |
| 389 | 15 | `static List<Hit> hits(int n)` |  |

### THE BOOKS OF ONE CLEARING (lines 405-477)

| line | len | member | says |
|---:|---:|---|---|
| 414 | 58 | `static Map<String, Boolean> audit(Run r)` | What a clearing's trades say, each fact a sentence and whether it holds: the receipts exactly (BigDecimal, compareTo), the sellers against their offers, the market against the buyers, the sellers against the bids, the... |
| 474 | 3 | `static void show(Run r)` | One clearing's books, a line each. |

### THE SECTIONS (lines 478-727)

| line | len | member | says |
|---:|---:|---|---|
| 482 | 43 | `static void section1(Town t, List<Hit> hits)` |  |
| 526 | 24 | `static void section2(Town t)` |  |
| 551 | 23 | `static void section3(Town t)` |  |
| 575 | 23 | `static void section4(Town t, List<Hit> hits)` |  |
| 600 | 1 | **type** `record Several(Good good, List<String> makers, List<String> users, List<String> apart)` | The goods that two maker sectors or more make (of the traded, stockable, importable), and the sectors that use each without a pantry. |
| 602 | 16 | `static List<Several> several(Game g)` |  |
| 619 | 31 | `static void section5(Town fresh, Town t)` |  |
| 651 | 18 | `static void section6(Town t)` |  |
| 670 | 21 | `static void section7(Town t)` |  |
| 692 | 18 | `static void section8()` |  |
| 711 | 16 | `public static void main(String[] args)` |  |

