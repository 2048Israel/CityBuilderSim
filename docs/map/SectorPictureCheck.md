# SectorPictureCheck.java - 2,185 lines · 65 methods · 22 constants · harnesses

`ham/citybuildersim/SectorPictureCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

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
>   8. THE PANE (needs the JavaFX toolkit, so this class is in AllChecks.DISPLAY; it plays months on the cities): a
>      goods maker's and a money sector's The month on KeptBench: the same SectorPane across the clock's redraw and nothing painted
>      on a month its view did not move (KeptCheck.picturesKept), its card first under the page with the painted picture in it,
>      the scroll held, the camera (a wheel's zoom and a pan) held across a month with the pane and its view's size, and Fit back to 1.
>   9. THE WHOLE CHAIN'S PICTURE (UX26; ChainPictureCheck's own harness until SCT1, which put it here to share the big city): on
>      its own young town, the big city after section 8 and a steel town built to make cars, every fill is exactly one edge with its
>      units and price, every named output and input its SectorFlow row's money, every sector closes with one link a positive edge,
>      the abroad bars and the purchases foot to the sale record, every sector stands once on its stage with its works its own
>      View's, Through and Only abroad light exactly their edges, a sector with nothing draws no edge (ChainPicture's banner), the
>      ribbons are dollar-wide down to MIN_PX at every zoom, a reload keeps the structures and no record; then ui.ChainPaneCheck.
>  10. NO BUILDING OF ITS OWN (FRP1): a working sector with no buildings of its own draws that explanation and its model figures.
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
> ... (5 more lines in the source)

**Uses:** [SectorView](SectorView.md) (68), [Game](Game.md) (50), [ChainView](ChainView.md) (48), [SectorPicture](SectorPicture.md) (45), [Sectors](Sectors.md) (41), [SectorFlow](SectorFlow.md) (34), [Good](Good.md) (31), [Sector](Sector.md) (20), [IndustryPicture](IndustryPicture.md) (20), [KeptBench](KeptBench.md) (18), [Trade](Trade.md) (16), [Sankey](Sankey.md) (15), [LongPlaytest](LongPlaytest.md) (14), [RefineryView](RefineryView.md) (14), [IndustryViewCheck](IndustryViewCheck.md) (13), [GameFiles](GameFiles.md) (12), [KeptCheck](KeptCheck.md) (12), [IndustryView](IndustryView.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (7), [MaterialsCheck](MaterialsCheck.md) (6), [SubstationCheck](SubstationCheck.md) (6), [GoodsMarket](GoodsMarket.md) (6), [BuildingManager](BuildingManager.md) (5), [ChainPaneCheck](ChainPaneCheck.md) (5), [Refining](Refining.md) (4), [BuildCard](BuildCard.md) (4), [PortDivision](PortDivision.md) (4), [SectorStatements](SectorStatements.md) (4), [Founding](Founding.md) (4), [Haulage](Haulage.md) (3)... and 8 more

## Sections

| line | section |
|---:|---|
| 246 | the cities |
| 350 | the model's reads |
| 421 | 1. every sector has a picture |
| 473 | 2. every good balances |
| 551 | 3. every figure is the model's |
| 799 | 4. from where |
| 913 | · · the rows the study named |
| 970 | · · Haulage, Rail freight and Port handling: the shipper's row and Freight's pair up by name |
| 1055 | 9. a sector that works with no building of its own |
| 1097 | 6. the money form foots to the books |
| 1286 | 5. the picture is to scale |
| 1507 | 7. after a load |
| 1717 | 8. the pane |
| 1904 | THE WHOLE CHAIN'S PICTURE (UX26; ChainPictureCheck's until SCT1, 2026-12-12) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 124 | `SectorPictureCheck.YOUNG` | `"the young town", BIG = "the big city"` | The names the cities go by in every line of the log. |
| 127 | `SectorPictureCheck.FIAT` | `{ Sectors.MANUFACTURING, Sectors.AUTOMOTIVE, Sectors.FOOD_PROCESSING, Sectors...` | The sectors the young town is given buildings of by fiat: the ones its founding does not have and the six months do not build. |
| 131 | `SectorPictureCheck.KINDS` | `3` | The kinds of each FIAT sector the young town is given, the first of the sector's templates. |
| 134 | `SectorPictureCheck.PER_KIND` | `2` | The buildings of each kind it is given. |
| 137 | `SectorPictureCheck.PLANTS` | `2` | The Coal Power Plants, and the Water Treatment Plants, it is given, for the power and the water the works draw. |
| 140 | `SectorPictureCheck.OIL_SITES` | `8` | The oil sites restored to its ground, for the wells it is given. |
| 143 | `SectorPictureCheck.BEFORE` | `3, AFTER = 3` | The months the young town plays after its founding's six before it is given its buildings, and after. |
| 146 | `SectorPictureCheck.BIG_MONTHS` | `2400` | The month the big city is played to before the month it is read on. |
| 151 | `SectorPictureCheck.FILES` | `new ArrayList<>()` |  |
| 152 | `SectorPictureCheck.VIEWS` | `new HashMap<>()` |  |
| 155 | `SectorPictureCheck.COUNTS` | `new LinkedHashMap<>()` | Each section's passes and failures in each city, for the table at the end: "section city" to { ok, fail }. |
| 195 | `SectorPictureCheck.TOOK` | `new java.util.TreeMap<>()` |  |
| 802 | `SectorPictureCheck.BILLS` | `{ { Haulage.BILLED_AS, Haulage.BILLED_AS + " billed" }, { FreightView.RAIL_BI...` | Freight's three bills, each as the shipper's input row is named and as Freight's product is: Haulage, Rail freight, Port handling. |
| 811 | `SectorPictureCheck.NAMED` | `List.of(new Named("Construction's foreign crews", true, Sectors.CONSTRUCTION,...` | The rows of the study's first finding that have a place of their own: no seller, no buyer recorded, the households. |
| 1106 | `SectorPictureCheck.MONEY_READS` | `new HashMap<>()` |  |
| 1289 | `SectorPictureCheck.TOL` | `IndustryViewCheck.PX` | The slack a laid-out pixel is held to (IndustryViewCheck's). |
| 1292 | `SectorPictureCheck.LAYOUTS` | `{ { IndustryViewCheck.FRAME_WIDTH, IndustryPicture.HEIGHT }, { SankeyPane.WID...` | The layouts each drawn view is laid out at, { width, height }: the card at the 1,389 x 868 window, Wide's, and the pane's camera at 200% (its width and its height times the zoom). |
| 1510 | `SectorPictureCheck.SLOT` | `7` | The slot each city is saved to, in the scratch folder of its own GameFiles (never one of the player's). |
| 1513 | `SectorPictureCheck.NOTICE` | `"Who sold and who bought shows once a month has run: these are the books' fig...` | The one line the money form says after a load (SectorView.View.notice()), as the brief's words have it. |
| 1720 | `SectorPictureCheck.MONTH_PAGE` | `0` | The page a business's picture is first on: SectorScreen.SECTOR_PAGES is { "The month", "The books", "Investors" } and monthPage() puts the "picture" scope on it (first, but under the homes card on Real Estate's, REU1)... |
| 1723 | `SectorPictureCheck.WHEEL` | `2.5, PAN_X = 37, PAN_Y = 21` | The factor the wheel zooms the pane by in section 8, and the pixels the camera is then panned by. |
| 1917 | `SectorPictureCheck.ChainPicture.loadedPictures` | `new ArrayList<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 119 | `static int fails` |  |
| 120 | `static PrintStream out` |  |
| 121 | `static PrintStream quiet` |  |
| 156 | `static int section` |  |
| 157 | `static String cityNow` |  |
| 160 | `static City freightCity` | The freight fixture, built in section 4; section 9, the last, retires Freight's own buildings in it (SCW1, FRP1). |
| 163 | `static boolean youngOnly` | Whether the run is --young: only the young town is played, so a row only the big city could show is named and not failed. |
| 194 | `static long sectionStarted` | When the section now running began, and what each section took, seconds, for the table at the end. |
| 1101 | `int views, shortfalls, negative` |  |
| 1102 | `final StringBuilder bad` |  |
| 1103 | `final Scale scale` |  |
| 1299 | `final int[] pictures` |  |
| 1300 | `int views, ribbons, places, thin, labels, thinLabels, hairlines` |  |
| 1301 | `final StringBuilder empty` |  |
| 1517 | `int covered, money, goods, drawn, homeParts, split, serviceRows, works, added, held, pictures` |  |
| 1518 | `final StringBuilder state` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 117 | 2069 | **type** `public class SectorPictureCheck` | The picture every sector without one now gets (UX25: SectorView's figures and SectorPicture's layout of them), checked: its figures held to the model's own reads in two played cities, every sector of Sectors.KEYS in e... |
| 149 | 1 | **type** `record City(String name, Game game)` | A City is a played game and the name its lines go by. |
| 165 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 170 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 176 | 3 | `static void note(String label, String detail)` | A line of the log that is a figure and not an assertion: it counts neither way. |
| 180 | 4 | `private static void count(boolean ok)` |  |
| 185 | 7 | `static void section(int n, String title)` |  |
| 198 | 3 | `static void endSection()` | The section now running is over: what it took is kept. |
| 202 | 6 | `static void quietly(Runnable r)` |  |
| 209 | 36 | `public static void main(String[] args) throws Exception` |  |

### the cities (lines 246-349)

| line | len | member | says |
|---:|---:|---|---|
| 249 | 30 | `static City young()` | The young town given every sector, as the class says. |
| 281 | 13 | `static City big()` | The big city, as the class says. |
| 300 | 34 | `static City freightFixture()` | Cause all three freight bills outside SectorView, rather than requiring the oldest city's surviving industries to do it. |
| 336 | 8 | `static void printCity(City c)` | Each covered sector of a city: its form, its rate, whether it is drawn. |
| 346 | 3 | `static List<View> views(City c)` | A city's views, read once: nothing runs between the sections, and every read is pure. |

### the model's reads (lines 350-420)

| line | len | member | says |
|---:|---:|---|---|
| 353 | 3 | `static double fin(double v)` | A figure, or 0 where the month did not count it. |
| 358 | 6 | `static SectorFlow.In inRow(SectorFlow.Flow flow, Feed f)` | The row of the sector's flow a feed was made from: by good, by name for a service; null where the month bought none. |
| 366 | 6 | `static SectorFlow.Out outRow(SectorFlow.Flow flow, Product p)` | ...and a product's. |
| 374 | 6 | `static double homeBought(Game g, Good good, String buyer)` | The units the month's fills put in `buyer`'s hands of `good` from anyone in the city, read off the trade record. |
| 382 | 6 | `static double homeSold(Game g, Good good, String seller)` | The units of `good` `seller` sold in the city, read off the trade record. |
| 390 | 6 | `static double fills(Game g, Good good, String seller, String buyer)` | The units of `good` that changed hands from `seller` to `buyer`, read off the trade record. |
| 398 | 5 | `static double of(List<Part> parts, Origin origin)` | What the parts of an origin hold, units. |
| 405 | 5 | `static double strange(List<Part> parts)` | What every part not of the origins the picture knows (home, world, its own works', the store) holds. |
| 412 | 3 | `static String who(View v)` | A view's sector's key, for a line. |
| 417 | 3 | `static String why(StringBuilder b)` | A failing line's end: the sections list the sectors that fail, with their figures, and say none when none does. |

### 1. every sector has a picture (lines 421-472)

| line | len | member | says |
|---:|---:|---|---|
| 423 | 49 | `static void everySectorHasAPicture(List<City> cities)` |  |

### 2. every good balances (lines 473-550)

| line | len | member | says |
|---:|---:|---|---|
| 475 | 75 | `static void everyGoodBalances(List<City> cities)` |  |

### 3. every figure is the model's (lines 551-798)

| line | len | member | says |
|---:|---:|---|---|
| 553 | 173 | `static void everyFigure(List<City> cities)` |  |
| 731 | 39 | `static boolean storeRecordFixture(City c)` | Cause the seller-only record to exceed the buyer's row: the store bands must count the units the home parts carry. |
| 779 | 19 | `static int fillsOf(Game g, String key, Good good, List<Part> parts, boolean feed, double rest, StringBuilder bad, int[] basket)` | Holds each HOME part with a party to the trade record, grouped by party (a good's sellers to the feed's buyer, a product's buyers from its seller): returns how many groups it held, appends the ones that differ by more... |

### 4. from where (lines 799-1054)

| line | len | member | says |
|---:|---:|---|---|
| 808 | 1 | **type** `record Named(String what, boolean feed, String sector, String name, String party, String place, String says...` | A row the study named, and how the picture draws it. |
| 820 | 234 | `static void fromWhere(List<City> cities)` |  |

### 9. a sector that works with no building of its own (lines 1055-1096)

| line | len | member | says |
|---:|---:|---|---|
| 1064 | 32 | `static void noBuildingOfItsOwn()` | SCW1 (FRP1): a sector with crews and takings but no building of its own has no works to draw (SectorPicture.blocks() draws works standing or on site), and its card says so with the model's figures - it read "has nothi... |

### 6. the money form foots to the books (lines 1097-1285)

| line | len | member | says |
|---:|---:|---|---|
| 1100 | 5 | **type** `static final class MoneyReads` | Money pictures observed between the fixture's months, including losses while new shops stock up. |
| 1108 | 3 | `static void readMonth(String city, Game g)` |  |
| 1113 | 34 | `static void readMoneyView(String city, Game g, View v)` | Recheck the money arms of sections 2 and 6 on the actual month, not just the fixture's final state. |
| 1149 | 39 | `static void negativePartFixture(City c)` | A returned payment on a side with units, offset on the other side: total inputs and income rows stay fixed. |
| 1189 | 96 | `static void moneyFootsToTheBooks(List<City> cities)` |  |

### 5. the picture is to scale (lines 1286-1506)

| line | len | member | says |
|---:|---:|---|---|
| 1298 | 7 | **type** `static final class Scale` | What section 5 found on one city: counts, and for each law the faults it broke. |
| 1306 | 34 | `static void toScale(List<City> cities)` |  |
| 1342 | 141 | `static void scaleOf(Game g, View v, double w, double h, int layout, Scale s)` | One view laid out at a width and a height, held to the picture's scale and its frame (the faults go in `s`). |
| 1485 | 3 | `static String thinFigure(View v, SectorPicture.Flow f)` | A thin flow's figure as the foot says it: the flow's own, never its pixels'. |
| 1490 | 16 | `static void stacked(String at, Place q, List<Ribbon> side, boolean leaving, double height, StringBuilder why)` | A place's ribbons on one side, in the order they stack: each starts where the last ended, the first at the place's top, the whole as tall as `height`. |

### 7. after a load (lines 1507-1716)

| line | len | member | says |
|---:|---:|---|---|
| 1516 | 6 | **type** `static final class Loaded` | What section 7 found on one city. |
| 1523 | 43 | `static void afterALoad(List<City> cities)` |  |
| 1568 | 102 | `static void loadedSector(Game g, Game twin, View v, View t, Loaded s)` | One covered sector, the original's view and the loaded twin's. |
| 1672 | 14 | `static<T> void sameRows(String sector, String what, List<T> a, List<T> b, StringBuilder why, java.util.function.Function<T, Str...` | Two lists of rows matched by a key, each of one's has its pair in the other, and the pair agrees. |
| 1688 | 6 | `static List<String> partsWords(List<Part> parts)` | A list of parts in words, in an order that does not matter: "HOME\|Freight\|1.20000". |
| 1696 | 3 | `static boolean near(double a, double b)` | Within a cent, thousands. |
| 1701 | 5 | `static Set<String> worksPlaces(Picture p)` | The keys of the works a picture stands. |
| 1708 | 8 | `static Map<String, double[]> worksTotals(View v)` | What the flows drawn put into and take out of each works: key to { in, out }, in the picture's measure. |

### 8. the pane (lines 1717-1903)

| line | len | member | says |
|---:|---:|---|---|
| 1725 | 34 | `static void thePane(List<City> cities) throws Exception` |  |
| 1761 | 14 | `static View busiest(Game g, List<View> views, Form form)` | The drawn sector of a form with the most to show, by what its takers took in the view's measure; one whose books have a month struck, so its page draws the picture. |
| 1777 | 4 | `static Pane firstPane(KeptBench bench)` | The pane of the first SectorPane on the page, or null. |
| 1783 | 112 | `static void onePane(City c, Game g, KeptBench bench, View v, String monthPage) throws Exception` | One business's The month page on the bench, the pane held to what the screen promises. |
| 1897 | 6 | `static void absorb(int ran, int failed)` | The assertions a section borrowed from KeptCheck made: they count in this one's table and its failures in this run's. |

### THE WHOLE CHAIN'S PICTURE (UX26; ChainPictureCheck's until SCT1, 2026-12-12) (lines 1904-2185)

| line | len | member | says |
|---:|---:|---|---|
| 1914 | 271 | **type** `public static final class ChainPicture` | The whole chain's picture, section 9 (above); ui.ChainPaneCheck reports through its check(). |
| 1915 | 1 | `private ChainPicture()` _(in SectorPictureCheck.ChainPicture)_ |  |
| 1920 | 4 | `public static void check(String label, boolean ok, Object detail)` _(in SectorPictureCheck.ChainPicture)_ | One of the chain picture's assertions, in its own words and counted with this harness's. |
| 1925 | 1 | `static boolean cent(double a, double b)` _(in SectorPictureCheck.ChainPicture)_ |  |
| 1926 | 1 | `static void silently(Runnable action)` _(in SectorPictureCheck.ChainPicture)_ |  |
| 1929 | 31 | `static void sections(Game big)` _(in SectorPictureCheck.ChainPicture)_ | Section 9: the young town and the steel town its own, and `big`, the big city this harness played (null under --young). |
| 1962 | 5 | `static void resetProbe() throws ReflectiveOperationException` _(in SectorPictureCheck.ChainPicture)_ | Each city must start the fixture player's advisor cadence at the same place as its standalone PagePictures run. |
| 1969 | 24 | `static Game steelCity()` _(in SectorPictureCheck.ChainPicture)_ | CarCheck's staffed town, then an explicit shop and works: imported steel feeds fabrication, its spare and the cars ship. |
| 2002 | 25 | `static int idleSectorsDrawNothing(String name, Game g, ChainView.Chain c)` _(in SectorPictureCheck.ChainPicture)_ | A sector with nothing - no works standing or building, no capacity or stock of any good, no trade, no named row of money in or out (SectorFlow's; Business Services sells its services with no works of its own) - draws ... |
| 2028 | 1 | **type** `record Pair(String from, String to, Good good)` _(in SectorPictureCheck.ChainPicture)_ |  |
| 2029 | 7 | `static String party(String raw, boolean seller)` _(in SectorPictureCheck.ChainPicture)_ |  |
| 2037 | 79 | `static int run(String name, Game game)` _(in SectorPictureCheck.ChainPicture)_ |  |
| 2117 | 20 | `static void named(Game g, ChainView.Chain c)` _(in SectorPictureCheck.ChainPicture)_ |  |
| 2138 | 15 | `static void widths(ChainView.Chain c, Sankey s)` _(in SectorPictureCheck.ChainPicture)_ |  |
| 2154 | 10 | `static void refinery(Game g)` _(in SectorPictureCheck.ChainPicture)_ |  |
| 2166 | 11 | `static void refineryFixture(Game g)` _(in SectorPictureCheck.ChainPicture)_ | A partial run is supplied explicitly: returning a raw rate or litres must fail even on a city with idle units. |
| 2178 | 6 | `static void returns()` _(in SectorPictureCheck.ChainPicture)_ |  |

