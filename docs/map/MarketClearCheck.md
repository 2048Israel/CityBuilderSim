# MarketClearCheck.java - 880 lines · 56 methods · 19 constants · harnesses

`ham/citybuildersim/MarketClearCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> A market that has offers enough gives every buyer its whole bid, and the buyer imports nothing (MKR1); a draw hands over what it says it took (MKR2).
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
>   8. THE DRAW HANDS OVER WHAT IT SAYS IT TOOK (MKR2). Markets.draw() split a draw by local * stock / held a maker and returned local, so a
>      lone maker gave x * s / s, a step off in about one draw in eleven. From a lone maker, x low and x high by the old piece: the one trade
>      is x, the shed falls by x and the books by its value. From two makers (copper, the only good two sectors make), their old pieces
>      missing the draw: the units add up to it. A draw past what they hold: each shed is sold whole, to nothing, and the rest is imported.
>      And Markets.quote() is the draw to the bit: alone, after a draw ahead of it (a run's invoice), and in seeded draws of every size.
> 
> The city is a trader of the harness's own (Markets.CityTrader), which bids for the one good (or releases it) and records every trade it
> is handed. It reads the sector's bid inside cityBid(), which the clearing calls before it reads the sectors' bids and nothing changes
> them between, and it sets the maker's stock and the release from that bid.

**Uses:** [Trade](Trade.md) (49), [Sector](Sector.md) (27), [Good](Good.md) (15), [Game](Game.md) (10), [Markets](Markets.md) (8), [GoodsMarket](GoodsMarket.md) (4), [GameFiles](GameFiles.md) (1), [Founding](Founding.md) (1), [CementConcrete](CementConcrete.md) (1)

## Sections

| line | section |
|---:|---|
| 142 | · THE CITY'S TRADER |
| 251 | · THE TOWN, AND ONE CLEARING OF IT |
| 390 | · THE BIDS WHOSE OLD SHARE IS LOW |
| 413 | · THE BOOKS OF ONE CLEARING |
| 477 | · THE SECTIONS |
| 703 | · THE DRAWS (MKR2) |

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
| 87 | `MarketClearCheck.SHORT_MINE` | `0.2113, SHORT_RELEASE = 0.3887` | The two offers of the short fill with several sellers, in units of the bid: the mine's and the city's release (0.6 of the bid together). |
| 90 | `MarketClearCheck.FIXTURES` | `9` | The clearings sections 1 to 6 make besides the family's: 1, 2, 3, two in 4, two in 5 and two in 6. |
| 93 | `MarketClearCheck.SIZED` | `10_000` | The seeded clearings of offers sized to the bids (section 5), and their seed. |
| 94 | `MarketClearCheck.SEED` | `20261129L` |  |
| 97 | `MarketClearCheck.CLOSE` | `1e-12` | What the books may differ by, relative: their sums are doubles. |
| 315 | `MarketClearCheck.runs` | `new ArrayList<>()` |  |
| 708 | `MarketClearCheck.TWICE` | `Good.COPPER` | The good two sectors make, and how many seeded draws of it are quoted and taken, what each shed holds at most, and how far past the two a draw may ask. |
| 709 | `MarketClearCheck.DRAWS` | `2_000` |  |
| 710 | `MarketClearCheck.SHED` | `9_000, PAST = 1.5` |  |
| 713 | `MarketClearCheck.LONE` | `7_000.5` | Where the search for a lone maker's draw starts: high in [4096, 8192), where x * s / s is a step off more often than low in it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `static int fails` |  |
| 173 | `final Game g` |  |
| 174 | `final Sector maker` |  |
| 176 | `final double alone` | The city's bid when it is alone (NaN: it is chosen from the sector's bid; 0: it does not bid, and releases). |
| 178 | `final DoubleFunction<double[]> picks` | What the maker holds and the city releases, once the whole bid is known (fixed(), pieces(), halves()). |
| 180 | `int calls, positive, steps, tries` |  |
| 181 | `boolean found` |  |
| 183 | `double users, userBid, cityBid, whole` | What the sectors bid (summed as the clearing sums them), the sector's, the city's and the whole. |
| 185 | `double stockSet, releaseSet` | What was picked: the maker's stock and the city's release, in units. |
| 186 | `double stockBefore` |  |
| 187 | `final List<Trade> bought` |  |
| 188 | `final List<Trade> sold` |  |
| 257 | `final Game g` |  |
| 258 | `final Sector maker` |  |
| 259 | `final int makers` |  |
| 260 | `Sector user` |  |
| 262 | `Runnable ready` | What is done before each clearing: a sector that orders only for what is asked of it is asked again. |
| 294 | `final String label` |  |
| 295 | `final Town town` |  |
| 296 | `final Trader trader` |  |
| 297 | `double bid, offered, imported, userRowBid, userLocal, userImported` |  |
| 299 | `List<Trade> trades` | The coal market's month in record order, and every market's, which is what the ledgers across goods are told. |
| 300 | `Snap moved` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 820 | **type** `public class MarketClearCheck` | A market that has offers enough gives every buyer its whole bid, and the buyer imports nothing (MKR1); a draw hands over what it says it took (MKR2). |
| 99 | 4 | `static void check(String label, boolean ok)` |  |
| 104 | 3 | `static boolean near(double a, double b, double rel)` |  |
| 109 | 1 | `static double oldShare(double asked, double bid)` | The old line's share of a whole fill: what x * fill / bid came to when fill == bid. |
| 112 | 4 | `static boolean piecesMiss(double x, double o1, double o2)` | The old pieces of two offers o1, o2 (O = o1 + o2) of a take x, x * o / O each, do not add up to x in doubles: the condition a mix causes. |
| 117 | 1 | `static BigDecimal bd(double d)` |  |
| 119 | 1 | `static boolean is(BigDecimal a, double b)` |  |
| 122 | 5 | `static BigDecimal units(List<Trade> trades, Predicate<Trade> which)` | The units of the trades that are wanted, summed exactly. |
| 129 | 5 | `static double summed(List<Trade> trades, Predicate<Trade> which)` | The units of the trades that are wanted as the model sums them: doubles, in the trades' order. |
| 136 | 5 | `static double values(List<Trade> trades, Predicate<Trade> which)` | The values of the trades that are wanted (ledgers are doubles, so these are too). |

### THE CITY'S TRADER (lines 142-250)

| line | len | member | says |
|---:|---:|---|---|
| 147 | 3 | `static DoubleFunction<double[]> fixed(double stock, double release)` | What the mine holds and the city releases, in units, for a whole bid: {stock, release, found (1 or 0), tries}; here a multiple of it each. |
| 152 | 10 | `static DoubleFunction<double[]> pieces(double stock, double release, double from)` | Two offers whose old pieces of the fill miss it: the one that is NaN is searched from `from` of the bid in steps of SMALL_STEP. |
| 164 | 6 | `static DoubleFunction<double[]> halves(boolean mineHasMore)` | Two offers a step above and a step below half the bid, that are the bid exactly. |
| 172 | 78 | **type** `static final class Trader implements Markets.CityTrader` | A city that bids for the fixture's good alone, or beside the one sector that bids for it, or only releases it, and notes everything it is handed. |
| 190 | 1 | `Trader(Game g, Sector maker, double alone, double stockTimes)` _(in MarketClearCheck.Trader)_ |  |
| 192 | 6 | `Trader(Game g, Sector maker, double alone, DoubleFunction<double[]> picks)` _(in MarketClearCheck.Trader)_ |  |
| 199 | 35 | `public double cityBid(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 235 | 1 | `public double cityOffer(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 237 | 1 | `public void cityBought(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 239 | 1 | `public void citySold(Trade t)` _(in MarketClearCheck.Trader)_ |  |
| 241 | 6 | `public void cityCleared(Good good)` _(in MarketClearCheck.Trader)_ |  |
| 248 | 1 | `double world()` _(in MarketClearCheck.Trader)_ |  |

### THE TOWN, AND ONE CLEARING OF IT (lines 251-389)

| line | len | member | says |
|---:|---:|---|---|
| 256 | 10 | **type** `static final class Town` | A founded city with its one maker of the good, and the sector that bids for it where a section has one. |
| 263 | 1 | `Town(Game g, Sector maker, int makers)` _(in MarketClearCheck.Town)_ |  |
| 264 | 1 | `GoodsMarket market()` _(in MarketClearCheck.Town)_ |  |
| 268 | 7 | **type** `record Snap(double soldHome, double localSales, double boughtHome, double boughtAbroad, double fromMine, do...` | The money the ledgers of the maker and the sector hold, for the good or in all: what a clearing moved is the difference of two of these. |
| 270 | 4 | `Snap minus(Snap o)` _(in MarketClearCheck.Snap)_ |  |
| 281 | 10 | `static Snap snap(Town t)` | The maker's sales of the good at home and in all, and the sector's purchases of it at home and abroad, from the maker, from the city, its imports in all, and the consumables among them: the works' month of them is bou... |
| 293 | 21 | **type** `static final class Run` | What one clearing left: the market's month, the sector's row, the city's trades, the ledgers' moves, kept before the town is cleared again. |
| 301 | 1 | `Run(String label, Town town, Trader trader)` _(in MarketClearCheck.Run)_ |  |
| 303 | 1 | `String user()` _(in MarketClearCheck.Run)_ |  |
| 304 | 1 | `String mine()` _(in MarketClearCheck.Run)_ |  |
| 305 | 1 | `double userBid()` _(in MarketClearCheck.Run)_ |  |
| 307 | 1 | `BigDecimal local(String buyer)` _(in MarketClearCheck.Run)_ | What a buyer received from the sellers here, from the world, and what a seller gave to the buyers here (not to the world), exactly. |
| 308 | 1 | `BigDecimal world(String buyer)` _(in MarketClearCheck.Run)_ |  |
| 309 | 1 | `BigDecimal gave(String seller)` _(in MarketClearCheck.Run)_ |  |
| 311 | 1 | `double here(String buyer)` _(in MarketClearCheck.Run)_ | What a buyer received here, and all it received, as the model sums them. |
| 312 | 1 | `double received(String buyer)` _(in MarketClearCheck.Run)_ |  |
| 317 | 13 | `static Town town(String label)` |  |
| 331 | 5 | `static void clear(Game g)` |  |
| 342 | 22 | `static Run run(String label, Town t, Trader tr)` | One month's clearing of the town with this trader as its city, kept for section 7. |
| 372 | 17 | `static Town cementTown(String label)` | A founded city with a Cement Plant, which bids for coal in the real clearing: the mine makes THERMAL_COAL and the kilns burn it by their recipe. |

### THE BIDS WHOSE OLD SHARE IS LOW (lines 390-412)

| line | len | member | says |
|---:|---:|---|---|
| 395 | 1 | **type** `record Hit(double x, int steps, int total)` | A bid x in [4096, 8192) with (x * x) / x < x, and how many steps of STEP it took to reach it from the one before (or from START). |
| 397 | 15 | `static List<Hit> hits(int n)` |  |

### THE BOOKS OF ONE CLEARING (lines 413-476)

| line | len | member | says |
|---:|---:|---|---|
| 422 | 54 | `static Map<String, Boolean> audit(Run r)` | What a clearing's trades say, each fact a sentence and whether it holds: the buyers' units against their bids, the sellers against their offers, the sellers against the buyers, the city against the market, and the mon... |

### THE SECTIONS (lines 477-702)

| line | len | member | says |
|---:|---:|---|---|
| 481 | 43 | `static void section1(Town t, List<Hit> hits)` |  |
| 525 | 24 | `static void section2(Town t)` |  |
| 550 | 22 | `static void section3(Town t, List<Hit> hits)` |  |
| 573 | 21 | `static void section4(Town t)` |  |
| 596 | 25 | `static void sized()` | Seeded clearings of two to four sellers and as many buyers, the offers sized so that they sum to the bids in doubles. |
| 622 | 23 | `static void section5(Town t)` |  |
| 646 | 37 | `static void section6(Town t)` |  |
| 684 | 18 | `static void section7()` |  |

### THE DRAWS (MKR2) (lines 703-880)

| line | len | member | says |
|---:|---:|---|---|
| 716 | 13 | **type** `record Drawn(Markets.Draw quote, Markets.Draw draw, List<Trade> local, List<Trade> world, double[] before, ...` | What one draw did: the quote before it, the draw, its trades in order, what the sheds held before and after, and the sale and the purchase it booked. |
| 717 | 1 | `double gave()` _(in MarketClearCheck.Drawn)_ |  |
| 718 | 1 | `BigDecimal exactly()` _(in MarketClearCheck.Drawn)_ |  |
| 720 | 8 | `boolean shedsMoved(List<Sector> makers)` _(in MarketClearCheck.Drawn)_ | Each shed fell by what it gave, and never below nothing. |
| 730 | 5 | `static List<Sector> makersOf(Game g, Good good)` |  |
| 736 | 5 | `static double soldHome(List<Sector> makers, Good good)` |  |
| 743 | 17 | `static Drawn draw(Game g, Good good, double units, double[] stocks, double ahead)` | A quote of `units` with `ahead` drawn first, then the two draws, by the railway's sector (it draws its coal this way), off sheds holding `stocks`. |
| 762 | 7 | `static double stepOff(boolean low)` | A draw whose old piece from a lone maker holding BIG of it is a step low, or a step high. |
| 770 | 93 | `static void section8(Town t)` |  |
| 864 | 16 | `public static void main(String[] args)` |  |

