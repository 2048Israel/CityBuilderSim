# SectorPictureCheck.java - 1,890 lines · 50 methods · 21 constants · harnesses

`ham/citybuildersim/SectorPictureCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The picture every sector without one now gets (UX25: SectorView's figures and SectorPicture's layout of them), checked: its
> figures held to the model's own reads in two played cities, every sector of Sectors.KEYS in each.
> 
> WHY. Fourteen sectors drew a Sankey of money with no works in it, and now draw the steelworks' level of detail: each kind of
> works with its run and the gate one more would fail, what it bought and from whom, what it made and who took it, what it holds,
> and bands that close every works and every good so that the picture foots. A feed drawn from a seller that sold nothing, a good
> that gains a tonne between a feed and a taker, a money ribbon that is not the books', a row with no counterpart drawn as if it
> had one, or a gate in words the build card never says would each be a confident wrong picture. The screen is checked by eye on
> the PC; this holds what it is drawn from, how it is laid out, what a load leaves of it, and the pane it is painted in.
> 
> What this has to prove:
>   1. EVERY SECTOR HAS A PICTURE: each of Sectors.KEYS is taken by exactly one of the refinery's, the ten industries' and
>      SectorView's; SectorView.all() gives one view per covered sector, in goods exactly for GOODS_MAKERS, and on the young
>      town (where every sector runs) every one is drawn.
>   2. EVERY GOOD BALANCES: each drawn view's foot() is empty, and the lists added up again here: in goods, each built works'
>      tonnes in and its recipe's gain equal its tonnes out and its loss, each good's units in (feed parts, what works make,
>      bands in) equal its units out (taker parts, what works use, bands out); in money, each works' share of the inputs and
>      its added value equal its share of the revenue.
>   3. EVERY FIGURE IS THE MODEL'S: each feed's parts are the input row's (the city, the world, the sector's own works, the
>      store), its money the books'; each product's takers the output row's; each part named for a party the trade record's fills
>      for that seller, buyer and good; each kind's one-more the build card's own appraisal, its run the product of the plant's
>      six ratios. HOME and WORLD money are held separately; a draw weighs only the built kinds it shows, and a buyer row
>      deliberately below its sellers' record still gives a goods picture that foots.
>   4. FROM WHERE: an import is a WORLD part, a draw on the store a STORE part, a row with no good has no party but Freight's own
>      bills; and each row the study named is drawn as it says: no seller recorded, buyer not recorded, the households, and
>      Haulage, Rail freight and Port handling paired between the shipper's row and Freight's. A separate freight fixture
>      hands Mining prior-month ore shipments and carrier capacity, so those pairs include a sector with another picture.
>   5. THE PICTURE IS TO SCALE: every drawn view laid out at the Operations card's 1,200 (IndustryViewCheck.FRAME_WIDTH) by
>      IndustryPicture.HEIGHT, at SankeyPane.WIDE, and at 2,400 by twice the height (the pane's camera at 200%): each ribbon leaves
>      its flow's place at the right edge and reaches the next at the left, is the flow's drawn() times the one scale (Sankey.MIN_PX
>      at the least, its figure and its places' words untouched), each place's ribbons stack on each side to that side's height,
>      and nothing, words in their slots included, is off the width or the picture's own height.
>   6. THE MONEY FORM FOOTS TO THE BOOKS: the feeds' money is SectorFlow's inputs, the takers' its revenue, the added value's rows
>      are the income statement's and sum to revenue less inputs, and booksGap() is the books' sales less the record's.
>      Intermediate played months must include a shortfall; a returned home or foreign payment causes a negative money part with
>      the input total held fixed. Those views balance by works and by books and are laid out at all three sizes.
>   7. AFTER A LOAD (a twin of each city loaded from a save in its scratch folder, hasMonthRun() false): the money form is still
>      drawn from the books and equal to the city's except the split by seller, the home parts carrying no party, the one line
>      notice() in its foot; the goods form is not drawn and says a month must run.
>   8. THE PANE (needs the JavaFX toolkit, so this class is in AllChecks.DISPLAY; it plays months on the cities, so it runs last): a
>      goods maker's and a money sector's The month on KeptBench: the same SectorPane across the clock's redraw and nothing painted
>      on a month its view did not move (KeptCheck.picturesKept), its card first under the page with the painted picture in it,
>      the scroll held, the camera (a wheel's zoom and a pan) held across a month with the pane and its view's size, and Fit back to 1.
> 
> THE CITIES, both run in every section (the second skipped with --young, which is the quick run):
>   THE YOUNG TOWN, GIVEN EVERY SECTOR: LongPlaytest.probeTodayCity() and three months, which lacks most sectors; then, by fiat
>   and as the SectorView probe gave them, PER_KIND each of the first KINDS kinds of every sector in FIAT, PLANTS Coal Power Plants
>   and Water Treatment Plants, OIL_SITES oil sites on the ground, a hand to staff them (MaterialsCheck.handWorkers()) and wires
>   sized to the load (SubstationCheck.peakWires()), and AFTER months played: this is what causes every sector to run, so each
>   has a month's rows to draw.
>   THE BIG CITY: LongPlaytest.probeCity() played to month BIG_MONTHS and one more, the playtest's own city at its oldest.
> 
> KNOWN MODEL REALITY, restated in section 3 and not hidden: where the trade record holds more home units for a buyer than
> the input row's fromCity (Construction's building materials: 216 to 219 units in the record against 82 to 88), the parts follow
> the record. The buyer's row is cleared at the month's strike and draws made before it are put back for sellers only (Markets,
> "SELLER SIDE ONLY, and on purpose"); the record stands, and the view draws it. The feeds it happens to are counted and named.
> 
> Every fixture causes its condition.

**Uses:** [SectorView](SectorView.md) (64), [SectorPicture](SectorPicture.md) (45), [Game](Game.md) (35), [Sectors](Sectors.md) (28), [SectorFlow](SectorFlow.md) (27), [Good](Good.md) (21), [IndustryPicture](IndustryPicture.md) (20), [KeptBench](KeptBench.md) (18), [Sector](Sector.md) (15), [IndustryViewCheck](IndustryViewCheck.md) (13), [KeptCheck](KeptCheck.md) (12), [LongPlaytest](LongPlaytest.md) (11), [Trade](Trade.md) (9), [IndustryView](IndustryView.md) (9), [GameFiles](GameFiles.md) (8), [MaterialsCheck](MaterialsCheck.md) (6), [SubstationCheck](SubstationCheck.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (5), [BuildingManager](BuildingManager.md) (4), [GoodsMarket](GoodsMarket.md) (4), [BuildCard](BuildCard.md) (4), [SectorStatements](SectorStatements.md) (4), [RefineryView](RefineryView.md) (4), [Haulage](Haulage.md) (2), [FreightView](FreightView.md) (2), [PortDivision](PortDivision.md) (2), [BusinessServices](BusinessServices.md) (2), [SectorBooks](SectorBooks.md) (2), [SankeyPane](SankeyPane.md) (2), [Sankey](Sankey.md) (2)... and 3 more

## Sections

| line | section |
|---:|---|
| 235 | the cities |
| 339 | the model's reads |
| 410 | 1. every sector has a picture |
| 462 | 2. every good balances |
| 540 | 3. every figure is the model's |
| 788 | 4. from where |
| 902 | · · the rows the study named |
| 959 | · · Haulage, Rail freight and Port handling: the shipper's row and Freight's pair up by name |
| 1044 | 9. a sector that works with no building of its own |
| 1084 | 6. the money form foots to the books |
| 1273 | 5. the picture is to scale |
| 1494 | 7. after a load |
| 1704 | 8. the pane |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 114 | `SectorPictureCheck.YOUNG` | `"the young town", BIG = "the big city"` | The names the cities go by in every line of the log. |
| 117 | `SectorPictureCheck.FIAT` | `{ Sectors.MANUFACTURING, Sectors.AUTOMOTIVE, Sectors.FOOD_PROCESSING, Sectors...` | The sectors the young town is given buildings of by fiat: the ones its founding does not have and the six months do not build. |
| 121 | `SectorPictureCheck.KINDS` | `3` | The kinds of each FIAT sector the young town is given, the first of the sector's templates. |
| 124 | `SectorPictureCheck.PER_KIND` | `2` | The buildings of each kind it is given. |
| 127 | `SectorPictureCheck.PLANTS` | `2` | The Coal Power Plants, and the Water Treatment Plants, it is given, for the power and the water the works draw. |
| 130 | `SectorPictureCheck.OIL_SITES` | `8` | The oil sites restored to its ground, for the wells it is given. |
| 133 | `SectorPictureCheck.BEFORE` | `3, AFTER = 3` | The months the young town plays after its founding's six before it is given its buildings, and after. |
| 136 | `SectorPictureCheck.BIG_MONTHS` | `2400` | The month the big city is played to before the month it is read on. |
| 141 | `SectorPictureCheck.FILES` | `new ArrayList<>()` |  |
| 142 | `SectorPictureCheck.VIEWS` | `new HashMap<>()` |  |
| 145 | `SectorPictureCheck.COUNTS` | `new LinkedHashMap<>()` | Each section's passes and failures in each city, for the table at the end: "section city" to { ok, fail }. |
| 185 | `SectorPictureCheck.TOOK` | `new java.util.TreeMap<>()` |  |
| 791 | `SectorPictureCheck.BILLS` | `{ { Haulage.BILLED_AS, Haulage.BILLED_AS + " billed" }, { FreightView.RAIL_BI...` | Freight's three bills, each as the shipper's input row is named and as Freight's product is: Haulage, Rail freight, Port handling. |
| 800 | `SectorPictureCheck.NAMED` | `List.of(new Named("Construction's foreign crews", true, Sectors.CONSTRUCTION,...` | The rows of the study's first finding that have a place of their own: no seller, no buyer recorded, the households. |
| 1093 | `SectorPictureCheck.MONEY_READS` | `new HashMap<>()` |  |
| 1276 | `SectorPictureCheck.TOL` | `IndustryViewCheck.PX` | The slack a laid-out pixel is held to (IndustryViewCheck's). |
| 1279 | `SectorPictureCheck.LAYOUTS` | `{ { IndustryViewCheck.FRAME_WIDTH, IndustryPicture.HEIGHT }, { SankeyPane.WID...` | The layouts each drawn view is laid out at, { width, height }: the card at the 1,389 x 868 window, Wide's, and the pane's camera at 200% (its width and its height times the zoom). |
| 1497 | `SectorPictureCheck.SLOT` | `7` | The slot each city is saved to, in the scratch folder of its own GameFiles (never one of the player's). |
| 1500 | `SectorPictureCheck.NOTICE` | `"Who sold and who bought shows once a month has run: these are the books' fig...` | The one line the money form says after a load (SectorView.View.notice()), as the brief's words have it. |
| 1707 | `SectorPictureCheck.MONTH_PAGE` | `0` | The page a business's picture is first on: SectorScreen.SECTOR_PAGES is { "The month", "The books", "Investors" } and monthPage() puts the "picture" scope on it (first, but under the homes card on Real Estate's, REU1)... |
| 1710 | `SectorPictureCheck.WHEEL` | `2.5, PAN_X = 37, PAN_Y = 21` | The factor the wheel zooms the pane by in section 8, and the pixels the camera is then panned by. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 109 | `static int fails` |  |
| 110 | `static PrintStream out` |  |
| 111 | `static PrintStream quiet` |  |
| 146 | `static int section` |  |
| 147 | `static String cityNow` |  |
| 150 | `static City freightCity` | The freight fixture, built in section 4; section 9, the last, retires Freight's own buildings in it (SCW1, FRP1). |
| 153 | `static boolean youngOnly` | Whether the run is --young: only the young town is played, so a row only the big city could show is named and not failed. |
| 184 | `static long sectionStarted` | When the section now running began, and what each section took, seconds, for the table at the end. |
| 1088 | `int views, shortfalls, negative` |  |
| 1089 | `final StringBuilder bad` |  |
| 1090 | `final Scale scale` |  |
| 1286 | `final int[] pictures` |  |
| 1287 | `int views, ribbons, places, thin, labels, thinLabels, hairlines` |  |
| 1288 | `final StringBuilder empty` |  |
| 1504 | `int covered, money, goods, drawn, homeParts, split, serviceRows, works, added, held, pictures` |  |
| 1505 | `final StringBuilder state` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 107 | 1784 | **type** `public class SectorPictureCheck` | The picture every sector without one now gets (UX25: SectorView's figures and SectorPicture's layout of them), checked: its figures held to the model's own reads in two played cities, every sector of Sectors.KEYS in e... |
| 139 | 1 | **type** `record City(String name, Game game)` | A City is a played game and the name its lines go by. |
| 155 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 160 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 166 | 3 | `static void note(String label, String detail)` | A line of the log that is a figure and not an assertion: it counts neither way. |
| 170 | 4 | `private static void count(boolean ok)` |  |
| 175 | 7 | `static void section(int n, String title)` |  |
| 188 | 3 | `static void endSection()` | The section now running is over: what it took is kept. |
| 192 | 6 | `static void quietly(Runnable r)` |  |
| 199 | 35 | `public static void main(String[] args) throws Exception` |  |

### the cities (lines 235-338)

| line | len | member | says |
|---:|---:|---|---|
| 238 | 30 | `static City young()` | The young town given every sector, as the class says. |
| 270 | 13 | `static City big()` | The big city, as the class says. |
| 289 | 34 | `static City freightFixture()` | Cause all three freight bills outside SectorView, rather than requiring the oldest city's surviving industries to do it. |
| 325 | 8 | `static void printCity(City c)` | Each covered sector of a city: its form, its rate, whether it is drawn. |
| 335 | 3 | `static List<View> views(City c)` | A city's views, read once: nothing runs between the sections, and every read is pure. |

### the model's reads (lines 339-409)

| line | len | member | says |
|---:|---:|---|---|
| 342 | 3 | `static double fin(double v)` | A figure, or 0 where the month did not count it. |
| 347 | 6 | `static SectorFlow.In inRow(SectorFlow.Flow flow, Feed f)` | The row of the sector's flow a feed was made from: by good, by name for a service; null where the month bought none. |
| 355 | 6 | `static SectorFlow.Out outRow(SectorFlow.Flow flow, Product p)` | ...and a product's. |
| 363 | 6 | `static double homeBought(Game g, Good good, String buyer)` | The units the month's fills put in `buyer`'s hands of `good` from anyone in the city, read off the trade record. |
| 371 | 6 | `static double homeSold(Game g, Good good, String seller)` | The units of `good` `seller` sold in the city, read off the trade record. |
| 379 | 6 | `static double fills(Game g, Good good, String seller, String buyer)` | The units of `good` that changed hands from `seller` to `buyer`, read off the trade record. |
| 387 | 5 | `static double of(List<Part> parts, Origin origin)` | What the parts of an origin hold, units. |
| 394 | 5 | `static double strange(List<Part> parts)` | What every part not of the origins the picture knows (home, world, its own works', the store) holds. |
| 401 | 3 | `static String who(View v)` | A view's sector's key, for a line. |
| 406 | 3 | `static String why(StringBuilder b)` | A failing line's end: the sections list the sectors that fail, with their figures, and say none when none does. |

### 1. every sector has a picture (lines 410-461)

| line | len | member | says |
|---:|---:|---|---|
| 412 | 49 | `static void everySectorHasAPicture(List<City> cities)` |  |

### 2. every good balances (lines 462-539)

| line | len | member | says |
|---:|---:|---|---|
| 464 | 75 | `static void everyGoodBalances(List<City> cities)` |  |

### 3. every figure is the model's (lines 540-787)

| line | len | member | says |
|---:|---:|---|---|
| 542 | 173 | `static void everyFigure(List<City> cities)` |  |
| 720 | 39 | `static boolean storeRecordFixture(City c)` | Cause the seller-only record to exceed the buyer's row: the store bands must count the units the home parts carry. |
| 768 | 19 | `static int fillsOf(Game g, String key, Good good, List<Part> parts, boolean feed, double rest, StringBuilder bad, int[] basket)` | Holds each HOME part with a party to the trade record, grouped by party (a good's sellers to the feed's buyer, a product's buyers from its seller): returns how many groups it held, appends the ones that differ by more... |

### 4. from where (lines 788-1043)

| line | len | member | says |
|---:|---:|---|---|
| 797 | 1 | **type** `record Named(String what, boolean feed, String sector, String name, String party, String place, String says...` | A row the study named, and how the picture draws it. |
| 809 | 234 | `static void fromWhere(List<City> cities)` |  |

### 9. a sector that works with no building of its own (lines 1044-1083)

| line | len | member | says |
|---:|---:|---|---|
| 1053 | 30 | `static void noBuildingOfItsOwn()` | SCW1 (FRP1): a sector with crews and takings but no building of its own has no works to draw (SectorPicture.blocks() draws works standing or on site), and its card says so with the model's figures - it read "has nothi... |

### 6. the money form foots to the books (lines 1084-1272)

| line | len | member | says |
|---:|---:|---|---|
| 1087 | 5 | **type** `static final class MoneyReads` | Money pictures observed between the fixture's months, including losses while new shops stock up. |
| 1095 | 3 | `static void readMonth(String city, Game g)` |  |
| 1100 | 34 | `static void readMoneyView(String city, Game g, View v)` | Recheck the money arms of sections 2 and 6 on the actual month, not just the fixture's final state. |
| 1136 | 39 | `static void negativePartFixture(City c)` | A returned payment on a side with units, offset on the other side: total inputs and income rows stay fixed. |
| 1176 | 96 | `static void moneyFootsToTheBooks(List<City> cities)` |  |

### 5. the picture is to scale (lines 1273-1493)

| line | len | member | says |
|---:|---:|---|---|
| 1285 | 7 | **type** `static final class Scale` | What section 5 found on one city: counts, and for each law the faults it broke. |
| 1293 | 34 | `static void toScale(List<City> cities)` |  |
| 1329 | 141 | `static void scaleOf(Game g, View v, double w, double h, int layout, Scale s)` | One view laid out at a width and a height, held to the picture's scale and its frame (the faults go in `s`). |
| 1472 | 3 | `static String thinFigure(View v, SectorPicture.Flow f)` | A thin flow's figure as the foot says it: the flow's own, never its pixels'. |
| 1477 | 16 | `static void stacked(String at, Place q, List<Ribbon> side, boolean leaving, double height, StringBuilder why)` | A place's ribbons on one side, in the order they stack: each starts where the last ended, the first at the place's top, the whole as tall as `height`. |

### 7. after a load (lines 1494-1703)

| line | len | member | says |
|---:|---:|---|---|
| 1503 | 6 | **type** `static final class Loaded` | What section 7 found on one city. |
| 1510 | 43 | `static void afterALoad(List<City> cities)` |  |
| 1555 | 102 | `static void loadedSector(Game g, Game twin, View v, View t, Loaded s)` | One covered sector, the original's view and the loaded twin's. |
| 1659 | 14 | `static<T> void sameRows(String sector, String what, List<T> a, List<T> b, StringBuilder why, java.util.function.Function<T, Str...` | Two lists of rows matched by a key, each of one's has its pair in the other, and the pair agrees. |
| 1675 | 6 | `static List<String> partsWords(List<Part> parts)` | A list of parts in words, in an order that does not matter: "HOME\|Freight\|1.20000". |
| 1683 | 3 | `static boolean near(double a, double b)` | Within a cent, thousands. |
| 1688 | 5 | `static Set<String> worksPlaces(Picture p)` | The keys of the works a picture stands. |
| 1695 | 8 | `static Map<String, double[]> worksTotals(View v)` | What the flows drawn put into and take out of each works: key to { in, out }, in the picture's measure. |

### 8. the pane (lines 1704-1890)

| line | len | member | says |
|---:|---:|---|---|
| 1712 | 34 | `static void thePane(List<City> cities) throws Exception` |  |
| 1748 | 14 | `static View busiest(Game g, List<View> views, Form form)` | The drawn sector of a form with the most to show, by what its takers took in the view's measure; one whose books have a month struck, so its page draws the picture. |
| 1764 | 4 | `static Pane firstPane(KeptBench bench)` | The pane of the first SectorPane on the page, or null. |
| 1770 | 112 | `static void onePane(City c, Game g, KeptBench bench, View v, String monthPage) throws Exception` | One business's The month page on the bench, the pane held to what the screen promises. |
| 1884 | 6 | `static void absorb(int ran, int failed)` | The assertions a section borrowed from KeptCheck made: they count in this one's table and its failures in this run's. |

