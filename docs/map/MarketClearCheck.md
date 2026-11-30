# MarketClearCheck.java - 1,268 lines · 77 methods · 21 constants · harnesses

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
> AND (REV-MKR1 2) the clearing keeps every offer left, every need and every shed exactly, as doubles that sum to it (Markets.less(): a double
> and the rest under its last digit, which a subtraction of doubles cannot hold), sells what the shares leave to whoever is still short
> (Markets.allocate()), so a short fill sells every offer whole, and has the world sell exactly the rest. A shed's truth is therefore
> Sector.getStock(g) + Sector.getStockRest(g), and these fixtures cause the cases a rounded figure gets wrong: offers that straddle half
> the bid with neither a whole digit of it, a shed that sold past its last digit, a rest that no double holds, and a shortfall that is no
> double. Every exact comparison is on BigDecimals of the doubles.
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
>      plus imported is the bid; "covered" is on the exact sums of the offers and the bids); no seller past its offer; the market's local
>      trades are the buyers' receipts at home; in a covered clearing the sellers' units given are the sum of the bids; the city was handed
>      what the market recorded; the money each side booked (Sector.bookSale, Sector.bookPurchase: the sales, the purchases from each
>      supplier, the imports) moved by the values of the trades; and the maker's shed (its stock and the rest beside it) fell by what it
>      sold and shipped, to the bit. Sections 9 to 12 print the same books for their own clearings.
> 
>   9. OFFERS BELOW AND ABOVE HALF THE BID. A lone buyer, the sector's own bid b, two sellers (the mine, the city's release) offering o1,
>      the next double above b/2 whose o1 and o2 = b - o1 are neither a whole number of the bid's last digit (flooring each to it loses a
>      digit), summing to b exactly: both sold their whole offers, the buyer got exactly b, the world sold nothing, in both orders of who
>      has more.
> 
>  10. A SHED SOLD PAST ITS LAST DIGIT. The mine holding a power of two S, the sector's bid b and the city's c = fl(S - b), a step above
>      what is left (the doubles' sum b + c is S, the exact one past it): the mine sold exactly S in all, its stock and rest are nothing,
>      no buyer was given more than its bid, and the world sold exactly b + c - S.
> 
>  11. THE SHED'S REST. The city alone bidding w = S/4 + S * 2^-54 of a shed of S, a power of two: one trade of w, nothing imported, the
> ... (18 more lines in the source)

**Uses:** [Trade](Trade.md) (66), [Sector](Sector.md) (21), [Good](Good.md) (15), [Game](Game.md) (9), [Markets](Markets.md) (6), [GoodsMarket](GoodsMarket.md) (3), [GameFiles](GameFiles.md) (1), [Founding](Founding.md) (1), [CementConcrete](CementConcrete.md) (1)

## Sections

| line | section |
|---:|---|
| 203 | · THE CITY'S TRADER |
| 394 | · THE TOWN, AND ONE CLEARING OF IT |
| 530 | · THE BIDS WHOSE OLD SHARE IS LOW |
| 553 | · THE BOOKS OF ONE CLEARING |
| 637 | · THE SECTIONS |
| 997 | · 13: the allocation alone (Markets.allocate(), the clearing's own hand-over) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 97 | `MarketClearCheck.out` | `System.out` |  |
| 98 | `MarketClearCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 101 | `MarketClearCheck.GOOD` | `Good.THERMAL_COAL` | The good every fixture clears: the city's coal mine makes it (no works stand, so its shed holds what the harness puts there) and the world sells it. |
| 104 | `MarketClearCheck.START` | `4096.5, STEP = 0.37` | Where the search for a bid whose old share is low starts (a number in [4096, 8192), where an ulp is 2^-40) and how far each step goes. |
| 107 | `MarketClearCheck.FAMILY` | `8` | How many such bids section 1's family clears, one clearing each. |
| 110 | `MarketClearCheck.COVERS` | `2, SHORT = 0.5` | The maker's stock when it covers the bids (twice the whole bid) and when it does not (half of it). |
| 113 | `MarketClearCheck.MOST_ULPS` | `256` | The most ulps of the sector's bid the city's bid is stepped by, looking for one whose old share is low. |
| 116 | `MarketClearCheck.BIG` | `1.9137, SMALL = 0.3719, SMALL_STEP = 0.0137` | The big offer of two sellers' and the small one's first try, in units of the bid, and the step every search for an offer that rounds takes: all off a round number, so no offer is one. |
| 118 | `MarketClearCheck.MIXES` | `200` | How many tries a search for offers that round gets. |
| 121 | `MarketClearCheck.RELEASE` | `1.5` | The city's release where it is alone, in units of the bid, before the search for one whose old piece is low steps it up. |
| 124 | `MarketClearCheck.SHORT_MINE` | `0.2113, SHORT_RELEASE = 0.3887` | The two offers of the short fill with several sellers, in units of the bid: the mine's and the city's release (0.6 of the bid together). |
| 127 | `MarketClearCheck.FIXTURES` | `8` | The clearings sections 1 to 7 make besides the family's: 1, 2, 3, 4, two in 5, 6 and 7. |
| 130 | `MarketClearCheck.HALF_STEPS` | `16` | How many doubles above half the bid section 9's search for an offer that is not a whole digit of the bid steps before it gives up. |
| 133 | `MarketClearCheck.SHED_STEPS` | `64` | How many powers of two from 4b up section 10's search for a shed whose remainder rounds up steps before it gives up (a bid that is a whole number, as the plant's is, needs one past 2^54: S - b is exact below it). |
| 136 | `MarketClearCheck.SHED` | `4096` | Section 11's shed, a power of two so that S * 2^-54 is exact: the city bids a quarter of it and 2^-54 of it more. |
| 139 | `MarketClearCheck.WHISKER` | `- 54` | The binary exponent of the sliver section 11's bid is over a quarter of the shed by: S * 2^WHISKER, a step above S/4 at this shed. |
| 142 | `MarketClearCheck.SHORT_STEP` | `0.0001` | The step of the bid, in units of it, section 12's search for offers that leave a shortfall which is no double takes from SHORT_MINE. |
| 455 | `MarketClearCheck.runs` | `new ArrayList<>()` |  |
| 1000 | `MarketClearCheck.CLEARINGS` | `100_000, PAIRS = 200_000` | Section 13's random clearings, and the subtractions (Markets.less()) beside them. |
| 1003 | `MarketClearCheck.SEED` | `20261129L` | The seed of section 13's draws. |
| 1186 | `MarketClearCheck.CHAINS` | `5_000, CHAIN_MONTHS = 24` | The chains of clearings over the same sheds, and the months of each. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `static int fails` |  |
| 292 | `final Game g` |  |
| 293 | `final Sector maker` |  |
| 295 | `final double alone` | The city's bid when it is alone (NaN: it is chosen from the sector's bid; 0: it does not bid, and releases). |
| 297 | `final DoubleFunction<double[]> picks` | What the maker holds and the city releases, once the whole bid is known (fixed(), pieces(), lowRelease()). |
| 299 | `boolean inUnits` | Whether picks() gives units, given what the sectors bid, not multiples of the whole bid (inUnits(); held(), aroundHalf(), shedFor(), shortenedBy()). |
| 301 | `DoubleUnaryOperator cityFrom` | What the city bids from the sector's bid, where it is not alone (section 10; withCityBid()). |
| 303 | `int calls, positive, steps, tries` |  |
| 304 | `boolean found` |  |
| 306 | `double users, userBid, cityBid, whole` | What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. |
| 308 | `double soldFirst` | What the shed has sold of what it is set to, before the clearing (soldFirst()). |
| 310 | `double stockTimes, releaseTimes, stockSet, releaseSet` | What was picked: the multiples of the whole bid (units, inUnits), and the maker's stock and the city's release set from them. |
| 311 | `double stockBefore` |  |
| 313 | `BigDecimal restBefore` | What the maker's shed held past its stock's last digit before the clearing and after it (rest()). |
| 314 | `final List<Trade> bought` |  |
| 315 | `final List<Trade> sold` |  |
| 400 | `final Game g` |  |
| 401 | `final Sector maker` |  |
| 402 | `final int makers` |  |
| 403 | `Sector user` |  |
| 405 | `Runnable ready` | What is done before each clearing: a sector that orders only for what is asked of it is asked again. |
| 437 | `final String label` |  |
| 438 | `final Town town` |  |
| 439 | `final Trader trader` |  |
| 440 | `double bid, offered, imported, userRowBid, userLocal, userImported` |  |
| 442 | `List<Trade> trades` | The coal market's month in record order, and every market's, which is what the ledgers across goods are told. |
| 443 | `Snap moved` |  |
| 1008 | `final double[][] onOffer` | Each seller's offer as the clearing takes it: doubles that sum to it, largest first (Markets.less()). |
| 1009 | `final double[] asks` |  |
| 1010 | `final BigDecimal[] gave, got` |  |
| 1012 | `final List<List<Double>> gives` | Each seller's gives, in turn. |
| 1013 | `final double[][] needs` |  |
| 1014 | `final boolean covered` |  |
| 1016 | `final boolean sumsDisagree` | The doubles' own sums say the other thing about covered than the exact ones do. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 95 | 1174 | **type** `public class MarketClearCheck` | A market that has offers enough gives every buyer its whole bid, and not one step less (MKR1); and every receipt is the bookings. |
| 144 | 4 | `static void check(String label, boolean ok)` |  |
| 149 | 3 | `static boolean near(double a, double b, double rel)` |  |
| 154 | 1 | `static double oldShare(double asked, double bid)` | The old line's share of a whole fill: what x * fill / bid came to when fill == bid. |
| 157 | 5 | `static boolean piecesMiss(double x, double o1, double o2)` | The old pieces of two offers o1, o2 (O = o1 + o2) of a whole bid x, x * o / O each, do not add up to x in doubles: the condition a mix causes. |
| 163 | 1 | `static BigDecimal bd(double d)` |  |
| 165 | 1 | `static boolean is(BigDecimal a, double b)` |  |
| 171 | 11 | `static BigDecimal rest(Sector s, Good g)` | What a shed holds past its stock's last digit (Sector.getStockRest), read by reflection: this compiles on older Sectors, which have no rest and read 0 here, so the red proof (this harness against the code before the r... |
| 184 | 1 | `static boolean whole(double x, double step)` | Whether x is a whole number of steps, exactly. |
| 187 | 1 | `static BigDecimal floored(double x, double step)` | x floored to a whole number of steps, exactly. |
| 190 | 5 | `static BigDecimal units(List<Trade> trades, Predicate<Trade> which)` | The units of the trades that are wanted, summed exactly. |
| 197 | 5 | `static double values(List<Trade> trades, Predicate<Trade> which)` | The values of the trades that are wanted (ledgers are doubles, so these are too). |

### THE CITY'S TRADER (lines 203-393)

| line | len | member | says |
|---:|---:|---|---|
| 208 | 3 | `static DoubleFunction<double[]> fixed(double stock, double release)` | What the mine holds and the city releases as multiples of the whole bid, for a whole bid: {stock times, release times, found (1 or 0), tries}. |
| 213 | 10 | `static DoubleFunction<double[]> pieces(double stock, double release)` | Two offers whose old pieces miss the bid: the one that is NaN is the small one, searched from SMALL in steps of SMALL_STEP. |
| 225 | 9 | `static DoubleFunction<double[]> lowRelease()` | The city's release alone, from RELEASE of the bid, stepped up until its old piece (b * R) / R is a step low. |
| 236 | 3 | `static DoubleFunction<double[]> held(double stock, double release)` | What the mine holds and the city releases, in units (Trader.inUnits()), whatever the bid. |
| 245 | 13 | `static DoubleFunction<double[]> aroundHalf(boolean mineHasMore)` | Section 9's offers, in units, of the sector's bid b: o1 the first double above b/2 such that o1 and o2 = b - o1 (exact, o1 being in [b/2, b]) are neither a whole number of ulp(b), so that flooring each to the bid's la... |
| 263 | 8 | `static double shedFor(double b)` | Section 10's shed, in units, for the sector's bid b: the first power of two from 4b up (SHED_STEPS of them) with fl(S - b) above the true S - b (so not a double: the subtraction rounded up), and 0 where there is none. |
| 273 | 4 | `static double cityBidFor(double b)` | The city's bid in section 10 for the sector's bid b: c = fl(S - b) of that shed, which is past what is left of it. |
| 279 | 10 | `static DoubleFunction<double[]> shortenedBy()` | Section 12's offers, in units, of the sector's bid: SHORT_MINE and SHORT_RELEASE of it, the mine's stepped by SHORT_STEP until what they leave of the bid is no double. |
| 291 | 102 | **type** `static final class Trader implements Markets.CityTrader` | A city that bids for the fixture's good alone, or beside the one sector that bids for it, or only releases it, and notes everything it is handed. |
| 317 | 1 | `Trader(Game g, Sector maker, double alone, double stockTimes)` _(in MarketClearCheck.Trader)_ |  |
| 319 | 6 | `Trader(Game g, Sector maker, double alone, DoubleFunction<double[]> picks)` _(in MarketClearCheck.Trader)_ |  |
| 327 | 1 | `Trader inUnits()` _(in MarketClearCheck.Trader)_ | The picks are units, not multiples of the whole bid; they are given what the sectors bid before the city's (0 where none does). |
| 330 | 1 | `Trader soldFirst(double units)` _(in MarketClearCheck.Trader)_ | The shed has sold `units` of what it is set to before the clearing reads it. |
| 333 | 1 | `Trader withCityBid(DoubleUnaryOperator f)` _(in MarketClearCheck.Trader)_ | The city bids f(the sector's bid), not `alone` or k ulps of it. |
| 335 | 41 | `public double cityBid(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 377 | 1 | `public double cityOffer(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 379 | 1 | `public void cityBought(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 381 | 1 | `public void citySold(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 383 | 7 | `public void cityCleared(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 391 | 1 | `double world()` _(in MarketClearCheck.Trader)_ |  |

### THE TOWN, AND ONE CLEARING OF IT (lines 394-529)

| line | len | member | says |
|---:|---:|---|---|
| 399 | 10 | **type** `static final class Town` | A founded city with its one maker of the good, and the sector that bids for it where a section has one. |
| 406 | 1 | `Town(Game g, Sector maker, int makers)` _(in MarketClearCheck.Town)_ |  |
| 407 | 1 | `GoodsMarket market()` _(in MarketClearCheck.Town)_ |  |
| 411 | 7 | **type** `record Snap(double soldHome, double localSales, double boughtHome, double boughtAbroad, double fromMine, do...` | The money the ledgers of the maker and the sector hold, for the good or in all: what a clearing moved is the difference of two of these. |
| 413 | 4 | `Snap minus(Snap o)` _(in MarketClearCheck.Snap)_ |  |
| 424 | 10 | `static Snap snap(Town t)` | The maker's sales of the good at home and in all, and the sector's purchases of it at home and abroad, from the maker, from the city, its imports in all, and the consumables among them: the works' month of them is bou... |
| 436 | 18 | **type** `static final class Run` | What one clearing left: the market's month, the sector's row, the city's trades, the ledgers' moves, kept before the town is cleared again. |
| 444 | 1 | `Run(String label, Town town, Trader trader)` _(in MarketClearCheck.Run)_ |  |
| 446 | 1 | `String user()` _(in MarketClearCheck.Run)_ |  |
| 447 | 1 | `String mine()` _(in MarketClearCheck.Run)_ |  |
| 448 | 1 | `double userBid()` _(in MarketClearCheck.Run)_ |  |
| 450 | 1 | `BigDecimal local(String buyer)` _(in MarketClearCheck.Run)_ | What a buyer received from the sellers here, from the world, and what a seller gave to the buyers here (not to the world), exactly. |
| 451 | 1 | `BigDecimal world(String buyer)` _(in MarketClearCheck.Run)_ |  |
| 452 | 1 | `BigDecimal gave(String seller)` _(in MarketClearCheck.Run)_ |  |
| 457 | 13 | `static Town town(String label)` |  |
| 471 | 5 | `static void clear(Game g)` |  |
| 482 | 22 | `static Run run(String label, Town t, Trader tr)` | One month's clearing of the town with this trader as its city, kept for section 8. |
| 512 | 17 | `static Town cementTown(String label)` | A founded city with a Cement Plant, which bids for coal in the real clearing: the mine makes THERMAL_COAL and the kilns burn it by their recipe. |

### THE BIDS WHOSE OLD SHARE IS LOW (lines 530-552)

| line | len | member | says |
|---:|---:|---|---|
| 535 | 1 | **type** `record Hit(double x, int steps, int total)` | A bid x in [4096, 8192) with (x * x) / x < x, and how many steps of STEP it took to reach it from the one before (or from START). |
| 537 | 15 | `static List<Hit> hits(int n)` |  |

### THE BOOKS OF ONE CLEARING (lines 553-636)

| line | len | member | says |
|---:|---:|---|---|
| 562 | 69 | `static Map<String, Boolean> audit(Run r)` | What a clearing's trades say, each fact a sentence and whether it holds: the receipts exactly (BigDecimal, compareTo), the sellers against their offers, the market against the buyers, the sellers against the bids, the... |
| 633 | 3 | `static void show(Run r)` | One clearing's books, a line each. |

### THE SECTIONS (lines 637-996)

| line | len | member | says |
|---:|---:|---|---|
| 641 | 43 | `static void section1(Town t, List<Hit> hits)` |  |
| 685 | 24 | `static void section2(Town t)` |  |
| 710 | 23 | `static void section3(Town t)` |  |
| 734 | 23 | `static void section4(Town t, List<Hit> hits)` |  |
| 759 | 1 | **type** `record Several(Good good, List<String> makers, List<String> users, List<String> apart)` | The goods that two maker sectors or more make (of the traded, stockable, importable), and the sectors that use each without a pantry. |
| 761 | 16 | `static List<Several> several(Game g)` |  |
| 778 | 31 | `static void section5(Town fresh, Town t)` |  |
| 810 | 18 | `static void section6(Town t)` |  |
| 829 | 21 | `static void section7(Town t)` |  |
| 851 | 18 | `static void section8()` |  |
| 870 | 33 | `static void section9(Town t)` |  |
| 904 | 30 | `static void section10(Town t)` |  |
| 935 | 38 | `static void section11(Town t)` |  |
| 974 | 22 | `static void section12(Town t)` |  |

### 13: the allocation alone (Markets.allocate(), the clearing's own hand-over) (lines 997-1268)

| line | len | member | says |
|---:|---:|---|---|
| 1006 | 92 | **type** `static final class Allocated` | What one allocation came to, summed exactly. |
| 1018 | 1 | `Allocated(double[] onOffer, double...asks)` _(in MarketClearCheck.Allocated)_ |  |
| 1020 | 5 | `static double[][] one(double[] xs)` _(in MarketClearCheck.Allocated)_ |  |
| 1026 | 24 | `Allocated(double[][] onOffer, double...asks)` _(in MarketClearCheck.Allocated)_ |  |
| 1051 | 5 | `static BigDecimal sum(double[] xs)` _(in MarketClearCheck.Allocated)_ |  |
| 1057 | 5 | `BigDecimal offers()` _(in MarketClearCheck.Allocated)_ |  |
| 1063 | 1 | `BigDecimal bids()` _(in MarketClearCheck.Allocated)_ |  |
| 1066 | 1 | `BigDecimal need(int j)` _(in MarketClearCheck.Allocated)_ | What buyer j still needs: what the world sells it. |
| 1068 | 5 | `BigDecimal imported()` _(in MarketClearCheck.Allocated)_ |  |
| 1074 | 5 | `BigDecimal given()` _(in MarketClearCheck.Allocated)_ |  |
| 1081 | 4 | `boolean receipts()` _(in MarketClearCheck.Allocated)_ | Every buyer's receipts and need are its bid, exactly. |
| 1087 | 4 | `boolean within()` _(in MarketClearCheck.Allocated)_ | No seller gave past its offer. |
| 1093 | 4 | `boolean closes()` _(in MarketClearCheck.Allocated)_ | Covered: nothing from the world. |
| 1099 | 74 | `static void section13()` |  |
| 1175 | 9 | `static boolean formed(double[] parts)` | Whether an amount is in less()'s form: largest first, each a positive double the next one's whole sum is under a step of; or { 0 }. |
| 1192 | 53 | `static void chains(java.util.Random random)` | Sheds cleared month after month, each keeping what its last clearing left to the last digit (a third of the months it makes nothing, so a remainder is what it offers): now its whole shed, now its stock's double alone,... |
| 1246 | 22 | `public static void main(String[] args)` |  |

