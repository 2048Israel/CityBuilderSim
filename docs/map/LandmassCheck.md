# LandmassCheck.java - 3,906 lines · 120 methods · 17 constants · harnesses

`ham/citybuildersim/LandmassCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The city's ground counted by landmass, and the island rule, checked (ET5; the ET5 design): a landmass is read from the
> Earth's data at every plot, the city's books are kept by landmass, ground on a landmass the city has not linked is owned,
> counted and priced as ever but is no room for anyone except a sea terminal, and no works stands on its fields; a terminal
> ordered for an island takes the island's room, two standing terminals link it, nothing unlinks, and where the terminals
> stand is saved.
> 
> WHY THIS EXISTS. Until ET5 the model's ground was one pool with no place in it: an island bought across a strait was
> room for any building, and the Rotterdam city could "build" on Goeree-Overflakkee from its own streets. Nothing could
> say so, because nothing read a plot's landmass. This holds the reader, the books and the rule against fixtures that
> CAUSE each condition (an island square found by search with the model's own reader, bought through the harness door
> LandManager.buyRectForTest(); a city founded on the island, so that the mainland is across the water), and every
> figure worked out again from the model's constants and getters, never typed.
> 
> WHAT IT HAS TO PROVE:
> 
>   0. A GENERATED WORLD HAS NO LANDMASSES. hasLandmasses() false, the city a single landmass, nothing read (plotsRead()
>      0), every offer's unlinked figure 0, and the free ground, the share used, the zones and the coast test the old
>      expressions written out inline - on a land of three holdings far apart, on the default seed after 120 months, and
>      on a city founded on the Earth whose ground lies on its home landmass.
>   1. THE READER. tileLandmass() is landmassAt() at every plot; every dry plot on a cell the layer calls no land takes
>      the nearest land cell's id within LANDMASS_REACH, as a brute-force loop over the data says (such plots exist, one
>      resolves to the island); idsNear() holds every id a tile's plots resolve to, the reach's included (the gate's premise);
>      two worlds of one key agree; home is the id the founding card reads at the snapped site; the 1-degree gate (onlyHome()) calls
>      home's alone only a box with no plot of another landmass in it or in the ring it widens it by, and its margins (the plots' and the
>      degrees') hold.
>   2. THE BOOKS BY LANDMASS. Each landmass's dry plots by relief, forest, shore and first holding equal a brute-force
>      count over every owned plot, a shore across a tile's edge included; they add up to the land's dry ground to the plot; a recount after a purchase is a
>      fresh recount; the names are "Home" and "Island 2"; the linked set (closure()) is home, the landmasses a join
>      reaches and, once a linked one has a port, every landmass with one.
>   3. FREE GROUND IS LINKED ONLY. A city with the island square and its twin without it have the same free ground,
>      share used, zone size and overFull within FREE_SLACK; what fits city-wide is refused; the unlinked free ground is
>      the square's dry plots; the investors' refusal ends with the clause, word for word. The relief and the forest law are of the
>      linked ground too: a city with home's foothill and an island of forest, against its twin without the island, with the law set, has
>      the twin's foothill to prepare, protected, working and open forest, cleared forest and free ground.
>   4. ONLY A PORT ON UNLINKED GROUND. A House past the linked free ground is NO_LAND though the island would hold it;
>      a works on a field centred on an unlinked plot is NO_DEPOSIT and the field is in no site count, a field centred on
>      a lake plot of an island included (4b: the gate reads the plot's 15" cell, asked of a made-up field on a fresh water plot of the island, the fixture holding none); the same field at home is a deposit.
>      A desalination plant needs shore on a linked landmass, and an island with no shore gives a terminal NO_COAST (7).
>   5. TWO PORTS LINK. A terminal ordered for the island (the card's pick) takes the island's room, exactly, and moves
>      nothing the linked buildings stand on; on site or standing alone it links nothing; with home's standing it links
>      the island and the linked free ground rises by the island's unbuilt ground; a stopped shell never links; a third
>      landmass is linked by one terminal once a linked one has a port; the island's room, not the pool's, is the gate,
>      in an order and in a run; an order short of cash keeps its pick.
>   6. DEMOLITION. The port that links a landmass cannot be demolished (demolishable() leaves it out, demolish() says
>      "it is the port that links Island 2"); an island's port keeps its ground on the island, by the demolition's id,
>      until the demolition is done - across a save too - and then its room returns exactly; a shell likewise. A save written between
>      a hand demolition and the month's settle carries no row that has become all home, and is written again as it was.
>   7. THE CHOICE. The card lists the landmasses with shore, home first; its pick is one order's, spent by an order and
>      forgotten at the settle; the rule (home, else the linked landmass with shore and most ground, else none) never
>      takes an island no port links; a pick without shore is passed over; the quote is asked for the landmass the order is for,
>      so a pick standing steers the card's quote and not an order by the rule.
>   8. THE PICKERS. An all-island offer has no buildable ground and is never the best for room, a shortfall or a
>      deposit - and would be without its split; ISLAND is tagged by the share; a shortfall only the island's dry ground
>      would cover buys no island. On a shelf of nothing but ground across the water (the pickers still answer one) the test player's
>      room buying and its water rule buy none of it: home full, keepGroundAhead() and the whole look buy nothing, and a desalination
>      plant is ordered only where the model would stand one.
>   9. THE SAVE. The placements under one key, absent for a city on one landmass; read back, resaved identical, a
>      reload equal to the city played on; a save without the key reads every terminal at home; a bad row is passed over.
>  10. THE MAP (ET5 slice C). A real CityMap of the two-landmass city: no building box, street, plot of the runs or siding on a plot
>      of ground no port links, no piece of ground holding one, the districts' free plots the linked ground's to the plot (a loop over
> ... (39 more lines in the source)

**Uses:** [World](World.md) (215), [Landmasses](Landmasses.md) (209), [LandmassView](LandmassView.md) (149), [Game](Game.md) (110), [CityMap](CityMap.md) (91), [LandParcel](LandParcel.md) (50), [BuildingsTemplate](BuildingsTemplate.md) (50), [LandManager](LandManager.md) (44), [Resource](Resource.md) (44), [LongPlaytest](LongPlaytest.md) (42), [CityLand](CityLand.md) (30), [LandMap](LandMap.md) (30), [EarthData](EarthData.md) (18), [LandMarket](LandMarket.md) (18), [Founding](Founding.md) (17), [AutoBuilder](AutoBuilder.md) (14), [GridOffers](GridOffers.md) (13), [Ports](Ports.md) (13), [EarthTerrain](EarthTerrain.md) (12), [Deposit](Deposit.md) (12), [TilePainter](TilePainter.md) (11), [CityShore](CityShore.md) (11), [LandGrid](LandGrid.md) (10), [BuildCard](BuildCard.md) (10), [GameFiles](GameFiles.md) (8), [ConstructionControl](ConstructionControl.md) (8), [ZoningView](ZoningView.md) (8), [EarthSite](EarthSite.md) (6), [EarthCheck](EarthCheck.md) (5), [Notice](Notice.md) (5)... and 18 more

**Used by (9):** [BridgeCheck](BridgeCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [FB13Check](FB13Check.md), [IslandLinkCheck](IslandLinkCheck.md), [IslandRailCheck](IslandRailCheck.md), [KeptCheck](KeptCheck.md), [MapWaitCheck](MapWaitCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 162 | THE FIXTURES |
| 250 | MAIN |
| 304 | THE PROBE: --probe <folder> |
| 383 | 0. A GENERATED WORLD HAS NO LANDMASSES |
| 462 | 1. THE READER |
| 595 | THE FIXTURE CITIES |
| 640 | 1 (continued). THE 1-DEGREE GATE |
| 717 | 2. THE BOOKS BY LANDMASS |
| 848 | KEPT RECOUNTS AND OFFER SPLITS (SPD1-L) |
| 1139 | 3. FREE GROUND IS LINKED ONLY |
| 1211 | 3 (continued). THE RELIEF AND THE FOREST LAW ON LINKED GROUND |
| 1299 | 4. ONLY A PORT ON UNLINKED GROUND |
| 1450 | 8. THE PICKERS |
| 1560 | 8 (continued). A SHELF WITH NO ROOM ON IT |
| 1637 | 4 (continued). A FIELD CENTRED ON A LAKE PLOT OF AN ISLAND |
| 1740 | 5. TWO PORTS LINK |
| 2045 | 6. DEMOLITION |
| 2156 | 6 (continued). SAVED BETWEEN A DEMOLITION AND THE MONTH'S SETTLE |
| 2202 | 7. THE CHOICE |
| 2306 | 9. THE SAVE |
| 2411 | 10. THE MAP |
| 3068 | 11. THE WORDS |
| 3399 | 12. GROWN ACROSS LANDMASSES |
| 3735 | 13. THE FULL FILE |
| 3860 | 14. A TILE'S LANDMASS IDS (AP2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 122 | `LandmassCheck.out` | `System.out` |  |
| 123 | `LandmassCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 126 | `LandmassCheck.SEED` | `Founding.DEFAULT_WORLD_SEED` | The seed every world here is drawn with: the default world's. |
| 129 | `LandmassCheck.FREE_SLACK` | `1.0` | Two square-foot figures of one ground are the same within a square foot (the two landmass counts and the land's sum differ in the last bits of a double). |
| 132 | `LandmassCheck.SQ_FT_PER_PLOT` | `World.KM2_PER_PLOT * LandManager.SQ_FT_PER_KM2` | The area of a plot, square feet, as the books reckon it. |
| 135 | `LandmassCheck.SQUARE` | `64` | The side of an island square, in plots. |
| 138 | `LandmassCheck.RLAT` | `51.90625, RLON = 4.48125` | Rotterdam, the fixture's window: where the city is founded. |
| 141 | `LandmassCheck.ON_THE_ISLAND` | `{ { 51.77, 4.15 }, { 51.75, 4.20 }, { 51.80, 4.10 } }` | Where a city on Goeree-Overflakkee is founded (the mainland is then across the water): candidate spots, the first that serves. |
| 1216 | `LandmassCheck.FOOTHILL_X` | `376_640, FOOTHILL_Y = 375_616` | A square of home's ground in the Ardennes' foothills, 38 tiles south-west of Rotterdam (found by a scan of the fixture; its foothill count is a premise below). |
| 1768 | `LandmassCheck.STAND_WORK` | `2` | The builders' work a wait on site is given, as many times the points owed on the city's sites when it began (FS7): 2. |
| 1771 | `LandmassCheck.STALL_MONTHS` | `24` | Months running in which the builders put nothing on site that end a wait as a fixture failure: 24. |
| 1819 | `LandmassCheck.HOME_COAST_SHORE` | `90` | Shore plots the square of home's open coast must hold in section 10: 90. |
| 1822 | `LandmassCheck.GROWN_MONTHS` | `480` | Months section 12 runs after its two terminals are ordered, for its audit's breadth: 480 (it was 96, for terminals of 35,000 points; the link itself waits on the builders, Wait). |
| 1853 | `LandmassCheck.GSON` | `new com.google.gson.Gson()` |  |
| 3684 | `LandmassCheck.SHORT_MONTHS` | `24` | Months section 12's short-ground twin is given to meet an order short of ground and order the island's link: 24, as the section's first stretch. |
| 3755 | `LandmassCheck.RUN_MONTHS` | `1200` | The months the Rotterdam run plays. |
| 3863 | `LandmassCheck.WINDOW` | `48` | Tiles either side of the founding tile of the window section 14 reads: a window of (2 * 48 + 1) tiles a side. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 121 | `static int fails` |  |
| 168 | `final Game g` |  |
| 169 | `final GameFiles files` |  |
| 170 | `final LandManager lm` |  |
| 171 | `final World w` |  |
| 172 | `final World.Key key` |  |
| 413 | `static int coastChecked` | How many sea terminals and desalination plants the last oldExpressions() asked hasCoastFor() about (the five terminals and the plants). |
| 601 | `World.Key key` |  |
| 602 | `City a, b` |  |
| 603 | `Square withShore, withoutShore, homeSalt` |  |
| 604 | `LandParcel island` |  |
| 605 | `boolean ok` |  |
| 723 | `final long[] relief` |  |
| 724 | `long forest, shore` |  |
| 725 | `int firstHolding` |  |
| 1326 | `City city` |  |
| 1327 | `FieldAt away, home` |  |
| 1328 | `double[] spot` |  |
| 1780 | `final Game g` |  |
| 1781 | `final double owed` |  |
| 1782 | `double work, next` |  |
| 1783 | `int months, idle` |  |
| 2208 | `long standing, onSite, shell` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 119 | 3788 | **type** `public class LandmassCheck` | The city's ground counted by landmass, and the island rule, checked (ET5; the ET5 design): a landmass is read from the Earth's data at every plot, the city's books are kept by landmass, ground on a landmass the city h... |
| 143 | 4 | `static void check(String label, boolean ok)` |  |
| 148 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 153 | 5 | `static void quietly(Runnable r)` |  |
| 160 | 1 | `static boolean near(double a, double b)` | Two square-foot figures within FREE_SLACK. |

### THE FIXTURES (lines 162-249)

| line | len | member | says |
|---:|---:|---|---|
| 167 | 29 | **type** `static final class City` | A city on a fixture world: its game, its land office and its world. |
| 174 | 12 | `City(String label, World.Key key, int houses)` _(in LandmassCheck.City)_ |  |
| 187 | 1 | `Landmasses books()` _(in LandmassCheck.City)_ |  |
| 190 | 5 | `LandParcel buy(Square s)` _(in LandmassCheck.City)_ | Buys a square (as an offer of it would be, at no price) and returns the parcel. |
| 198 | 1 | **type** `record Square(long x0, long y0, int id, long onId, long dry, long salt, long shore, boolean pure)` | A square of SQUARE x SQUARE plots, measured by the model's own reader: what lies on a landmass in it. |
| 201 | 17 | `static Square measure(World w, long x0, long y0, int id)` | Measures the square at (x0, y0) for landmass `id`: its dry plots on it, its salt, its shore (a flat or foothill dry plot of it beside salt in the square) and whether every dry plot of it is `id`'s. |
| 219 | 3 | `private static boolean saltIn(World w, long x0, long y0, long x, long y)` |  |
| 228 | 14 | `static Square squareWith(World w, int id, long sx, long sy, int tiles, Predicate<Square> serves)` | The nearest square (tile-aligned, SQUARE plots a side) to (sx, sy) that serves, searched out to `tiles` tiles each way with the model's reader and bounded - a FAIL for the caller, never a hang. |
| 244 | 5 | `static long[] plotOf(World w, double lat, double lon)` | The plot of a latitude and longitude on a world. |

### MAIN (lines 250-303)

| line | len | member | says |
|---:|---:|---|---|
| 254 | 49 | `public static void main(String[] args) throws Exception` |  |

### THE PROBE: --probe <folder> (lines 304-382)

| line | len | member | says |
|---:|---:|---|---|
| 309 | 13 | `static java.nio.file.Path newestSave(java.nio.file.Path folder) throws java.io.IOException` | The newest save under a folder: a .json file that is no history, the latest written; null for none. |
| 332 | 50 | `static int probe(String folder) throws Exception` | What a kept city owns across the water, from its save alone (ET5, the roll-out's check on whether the playtests' cities reach another landmass): the newest save under the folder read through DataSave and CityLand.rest... |

### 0. A GENERATED WORLD HAS NO LANDMASSES (lines 383-461)

| line | len | member | says |
|---:|---:|---|---|
| 388 | 23 | `static boolean oldExpressions(String what, LandManager lm, Game g)` | The old expressions of the free ground, written out from the public getters: what a city with one landmass reads. |
| 415 | 46 | `static void generatedWorld()` |  |

### 1. THE READER (lines 462-594)

| line | len | member | says |
|---:|---:|---|---|
| 467 | 23 | `static int bruteResolved(EarthData d, double lat, double lon)` | The nearest land cell's id by a loop over the data's own landmassAt(): the cell holding the point, or the least dr squared + dc squared within LANDMASS_REACH, the lowest id on a tie, 0 for none. |
| 491 | 103 | `static void theReader(EarthData d, World.Key key)` |  |

### THE FIXTURE CITIES (lines 595-639)

| line | len | member | says |
|---:|---:|---|---|
| 600 | 7 | **type** `static final class Fixtures` | The squares and cities sections 2 to 8 share. |
| 608 | 31 | `static Fixtures fixtures(World.Key key)` |  |

### 1 (continued). THE 1-DEGREE GATE (lines 640-716)

| line | len | member | says |
|---:|---:|---|---|
| 645 | 4 | `static boolean gateSays(Landmasses lms, World w, double lat, double lon)` | Plots of a box about a latitude and longitude, whether the 1-degree gate says only home's landmass can lie under it. |
| 651 | 11 | `static long strays(World w, int home, long x0, long y0, long x1, long y1)` | The plots of a box, exactly, and of the ring the gate widens it by (GATE_MARGIN_PLOTS), every 8 plots, that read a landmass but home's. |
| 670 | 46 | `static void theGate(Fixtures f, EarthData data, String dataId)` | The 1-degree gate (Landmasses.onlyHome()), which every Earth city away from other landmasses takes to read no plot at all: every other section's fixtures lie in the tile that holds Goeree, so the gate says "not sure" ... |

### 2. THE BOOKS BY LANDMASS (lines 717-847)

| line | len | member | says |
|---:|---:|---|---|
| 722 | 6 | **type** `static final class Brute` | One landmass's owned ground counted plot by plot over the box of the city's ground. |
| 726 | 1 | `long dry()` _(in LandmassCheck.Brute)_ |  |
| 729 | 21 | `static TreeMap<Integer, Brute> bruteBooks(World w, CityLand land, int home)` |  |
| 751 | 3 | `private static boolean ownedSalt(World w, CityLand land, long x, long y)` |  |
| 755 | 80 | `static void theBooks(Fixtures f)` |  |
| 837 | 10 | `static boolean sameAsBrute(List<Landmasses.Row> rows, TreeMap<Integer, Brute> brute)` | Whether the rows are a brute-force count's: each landmass's dry plots by relief, forest, shore and (off home) first holding. |

### KEPT RECOUNTS AND OFFER SPLITS (SPD1-L) (lines 848-1138)

| line | len | member | says |
|---:|---:|---|---|
| 850 | 108 | `static void keptOverPurchases(Fixtures f)` |  |
| 960 | 19 | `private static long recountKept(String after, City c, Landmasses kept, Landmasses.Joins joins)` | Compare every recount and refresh result and return how many plots the kept recount saved. |
| 980 | 1 | **type** `private record SplitFigures(double dry, double buildable, double forest, int largest)` |  |
| 982 | 4 | `private static SplitFigures splitKept(Landmasses books, City c, LandParcel draft)` |  |
| 987 | 3 | `private static SplitFigures splitFigures(LandParcel draft)` |  |
| 991 | 3 | `private static void buyKeptPlot(City c, long x, long y)` |  |
| 996 | 9 | `private static long[] threeAdjacentDry(World world, Square square)` | The first three dry plots side by side in a single tile of the draft. |
| 1006 | 14 | `private static void redrawWithWiderLastFill(CityLand land, World world)` |  |
| 1021 | 22 | `private static void fillLogBoundaries()` |  |
| 1048 | 19 | `static void settledShore(Fixtures f)` | A block of home's coast bought beside the island: its interior tiles are wholly owned with wholly owned neighbours, so their shore can never change and the next recount adds it without reading them - and the count is ... |
| 1069 | 1 | **type** `record EdgePair(long ax, long ay, long bx, long by)` | Two plots across a tile's edge: a dry flat or foothill plot of home's at the edge of its tile, and the salt plot in the tile beside it. |
| 1075 | 18 | `static EdgePair edgePair(World w, int home, long sx, long sy, int tiles, int dx, int dy)` | The nearest pair of plots to (sx, sy), searched out `tiles` tiles each way with the model's reader and bounded: a dry flat or foothill plot of home's on the (dx, dy) side of its tile, with a salt plot straight across ... |
| 1100 | 32 | `static void shoreAcrossTileEdges(Fixtures f)` | The shore at a tile's edge: a dry plot on the edge of its tile with owned salt across it, in the tile beside, is shore though its own tile holds no owned salt. |
| 1133 | 5 | `static String describe(List<Landmasses.Row> rows)` |  |

### 3. FREE GROUND IS LINKED ONLY (lines 1139-1210)

| line | len | member | says |
|---:|---:|---|---|
| 1143 | 67 | `static void freeGroundIsLinked(Fixtures f)` |  |

### 3 (continued). THE RELIEF AND THE FOREST LAW ON LINKED GROUND (lines 1211-1298)

| line | len | member | says |
|---:|---:|---|---|
| 1219 | 5 | `static long foothillIn(World w, long x0, long y0)` | The foothill dry plots of a square. |
| 1232 | 66 | `static void reliefAndForestLaw(Fixtures f)` | The half of the linked view section 3 does not reach (the review of ET5): a city that owns home's foothill and an island with forest but no foothill, against its twin without the island, with the forest law set. |

### 4. ONLY A PORT ON UNLINKED GROUND (lines 1299-1449)

| line | len | member | says |
|---:|---:|---|---|
| 1304 | 1 | **type** `record FieldAt(Resource resource, Deposit field, int landmass, double km)` | A field of a sited resource centred on a dry plot of a landmass but the city's home, nearest to the site, found by search. |
| 1306 | 17 | `static FieldAt nearestField(World w, Resource r, int notLandmass, boolean offHome)` |  |
| 1325 | 5 | **type** `static final class IslandCity` | The city on the island whose mainland holds a field of iron: found by search over the candidate spots. |
| 1331 | 17 | `static IslandCity onTheIsland(String id)` |  |
| 1350 | 5 | `static LandParcel buyAround(City c, long x, long y)` | Buys a square round a plot (as an offer would be) on a city; the parcel. |
| 1356 | 54 | `static void onlyAPort(Fixtures f, String dataId)` |  |
| 1412 | 37 | `private static LandParcel buyFieldBeforeMissingOffer(City batch, Deposit field)` | The field purchase already used by section 4, through a batch that stops early and through a single Buy. |

### 8. THE PICKERS (lines 1450-1559)

| line | len | member | says |
|---:|---:|---|---|
| 1454 | 105 | `static void thePickers(Fixtures f, String dataId)` |  |

### 8 (continued). A SHELF WITH NO ROOM ON IT (lines 1560-1636)

| line | len | member | says |
|---:|---:|---|---|
| 1570 | 42 | `static void noRoomOnTheShelf(Fixtures f)` | The pickers answer an offer when every offer on the shelf is wholly across the water (bestValue() is null only with nothing listed, so a city on a spit still has a best), and the test player bought it as room, again a... |
| 1619 | 17 | `static void theWaterRule(Fixtures f)` | The test player's water rule orders a desalination plant while the city owns sea, and the model now wants shore on a linked landmass once the city owns ground off home: a plant ordered against the sea of an island no ... |

### 4 (continued). A FIELD CENTRED ON A LAKE PLOT OF AN ISLAND (lines 1637-1739)

| line | len | member | says |
|---:|---:|---|---|
| 1642 | 19 | `static FieldAt lakeCentred(World w, int home, long[] near)` | A field of a sited resource centred on a water plot that is not the sea's (a lake, a river), whose 15" cell the layer puts on a landmass but home's: the nearest to a plot, found by search over the cells round it. |
| 1666 | 67 | `static void lakeCentredField(Fixtures f)` | The review of slice A, (b): the works gate reads a field's landmass from its centre plot's 15" cell resolved by the D2 rule, not from the plot, so a field centred on a lake plot of an island (landmassAt() gives a wate... |
| 1735 | 4 | `static CityLand.Piece pieceAt(Resource r, long x, long y, int sites)` | A piece of the ground holding a made-up field of `sites` sites centred on plot (x, y): what the works gate is asked of. |

### 5. TWO PORTS LINK (lines 1740-2044)

| line | len | member | says |
|---:|---:|---|---|
| 1744 | 5 | `static BuildingsTemplate tpl(City c, String name)` |  |
| 1751 | 1 | `static BuildingsTemplate own(City c, BuildingsTemplate t)` | A template as this city has it (a city's templates are its own; another city's object is never handed to its buildings). |
| 1753 | 1 | `static long standing(City c, BuildingsTemplate t)` |  |
| 1755 | 4 | `static long onSite(City c, BuildingsTemplate t)` |  |
| 1779 | 25 | **type** `static final class Wait` | A wait on the builders (FS7): the points owed on site when it began, and their work since - each month's output after the repairs (Game.getBuildingOutput()), read before the month: the sites' advance is the month's fi... |
| 1785 | 1 | `Wait(Game g)` _(in LandmassCheck.Wait)_ |  |
| 1788 | 1 | `boolean open()` _(in LandmassCheck.Wait)_ | Whether the wait may go on: the work since it began is short of STAND_WORK times what was owed, and the builders have not stood idle STALL_MONTHS running. |
| 1791 | 7 | `void month()` _(in LandmassCheck.Wait)_ | A month played: its work counted, the output read before it; and the next month's read. |
| 1800 | 3 | `String says(boolean done)` _(in LandmassCheck.Wait)_ | The wait as a line's detail says it. |
| 1806 | 8 | `static Wait untilStood(City c, java.util.function.BooleanSupplier done)` | Months played quietly until `done` holds while the wait is open (FS7); the wait, whose open() says the ceiling passed first, which fails the reading as a fixture. |
| 1825 | 4 | `static boolean until(City c, java.util.function.BooleanSupplier done, int most)` | Months played quietly until `done` holds, at most `most`; whether it does. |
| 1831 | 5 | `static Game.BuildResult order(City c, BuildingsTemplate t, int n, boolean instant, int asked)` | An order, quietly: `asked` is Landmasses.CHOSEN, RULE or a landmass's id. |
| 1838 | 4 | `static Game.BuildResult orderOn(City c, BuildingsTemplate t, int n, boolean instant, int landmass)` | An order of a terminal for a landmass by the card's path: the pick, then the order. |
| 1844 | 8 | `static City portCity(Fixtures f, String label, boolean homeShore)` | A city of forty houses that owns the island square (shore on it) and, when asked, a stretch of home's coast. |
| 1856 | 1 | `static String stateOf(City c)` | The saved placements as JSON: what the save writes under "landmasses" (null for none). |
| 1859 | 15 | `static Square thirdLandmass(World w, EarthData d)` | The third landmass for the closure's third leg: the first cell of a landmass in the tile west of Goeree, and a square about it with dry ground and shore. |
| 1875 | 169 | `static void twoPortsLink(Fixtures f, EarthData data)` |  |

### 6. DEMOLITION (lines 2045-2155)

| line | len | member | says |
|---:|---:|---|---|
| 2050 | 27 | `static City demolitionCity(Fixtures f, String label, boolean homeShore)` | A demolition's fixed queue: later private orders cannot consume the work its deadline counts. |
| 2078 | 77 | `static void demolition(Fixtures f)` |  |

### 6 (continued). SAVED BETWEEN A DEMOLITION AND THE MONTH'S SETTLE (lines 2156-2201)

| line | len | member | says |
|---:|---:|---|---|
| 2164 | 23 | `static void savedWhileDemolishing(Fixtures f) throws Exception` | A hand demolition of the last unit off home, or of an island's shell, leaves its row all home until the month's settle drops it; the save written in that window must not carry the row (a load drops it, so a resave los... |
| 2189 | 12 | `static void resaved(City c, String what) throws Exception` | A city saved, read back and saved again: the two saves are the same but for the time and the name. |

### 7. THE CHOICE (lines 2202-2305)

| line | len | member | says |
|---:|---:|---|---|
| 2207 | 11 | **type** `static final class StubStock implements Landmasses.Stock` | What Landmasses reads of the buildings, for a unit test of the rule: one terminal template and fixed counts. |
| 2209 | 1 | `public int[] portTemplates()` _(in LandmassCheck.StubStock)_ |  |
| 2210 | 1 | `public boolean known(int template)` _(in LandmassCheck.StubStock)_ |  |
| 2211 | 1 | `public long standing(int template)` _(in LandmassCheck.StubStock)_ |  |
| 2212 | 1 | `public long onSite(int template)` _(in LandmassCheck.StubStock)_ |  |
| 2213 | 1 | `public long shell(int template)` _(in LandmassCheck.StubStock)_ |  |
| 2214 | 1 | `public List<long[]> demolitions(int template)` _(in LandmassCheck.StubStock)_ |  |
| 2215 | 1 | `public double landSqFt(int template)` _(in LandmassCheck.StubStock)_ |  |
| 2216 | 1 | `public int cargo(int template)` _(in LandmassCheck.StubStock)_ |  |
| 2219 | 86 | `static void theChoice(Fixtures f)` |  |

### 9. THE SAVE (lines 2306-2410)

| line | len | member | says |
|---:|---:|---|---|
| 2310 | 75 | `static void theSave(Fixtures f) throws Exception` |  |
| 2387 | 12 | `static void diffPaths(String path, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> out, in...` | The paths at which two saves' JSON differ, down to the leaf (at most `most`): what jsonDiff() names only by its top key. |
| 2400 | 4 | `static void assertSaved(City c, int slot)` |  |
| 2405 | 5 | `static GameFiles.Result quietlyResult(java.util.function.Supplier<GameFiles.Result> s)` |  |

### 10. THE MAP (lines 2411-3067)

| line | len | member | says |
|---:|---:|---|---|
| 2416 | 3 | `static boolean unlinkedPlot(World w, CityLand land, Landmasses lms, long x, long y)` | Whether plot (x, y) is owned dry ground on a landmass the model has not linked: ground the map must draw nothing on. |
| 2425 | 28 | `static int[] drawnOnUnlinked(CityMap map, World w, CityLand land, Landmasses lms, long tx0, long ty0, int n)` | What the map draws on unlinked ground, counted by brute force over the n x n tiles from (tx0, ty0) with the painter's own inputs (CityMap.tileInput()): {plots under building boxes, street plots, plots of the runs, sid... |
| 2455 | 16 | `static int boxesOnLandmass(CityMap map, World w, int id, long tx0, long ty0, int n)` | How many buildings the map draws with their first plot on landmass `id` over the n x n tiles from (tx0, ty0): every box but a terminal's work and a part of a building counted on another tile. |
| 2473 | 18 | `static long freePlots(CityMap map, World w, Landmasses lms, boolean linkedOnly)` | The plots the map's districts could build on by brute force over the tiles of the owned box: owned, buildable, and - when `linkedOnly` - on a landmass the model links. |
| 2493 | 5 | `static long districtsFree(CityMap map)` | The free plots the map's districts hold, summed. |
| 2500 | 3 | `static boolean ownedDryOn(World w, CityLand land, int id, long x, long y)` | Whether plot (x, y) is owned dry ground of landmass `id`, by the model's own readers. |
| 2511 | 18 | `static int[] givenToPlansAndRuns(CityMap map, World w, CityLand land, int id, Square sq)` | What the district plans and the runs are given of landmass `id`'s owned dry ground, a plot at a time over the square: {plots looked at, those in a district the map holds, those the plan's input (CityMap.planInputHere(... |
| 2531 | 12 | `static long landStampOfSidecar(byte[] deflated) throws java.io.IOException` | The land stamp a sidecar's header carries (after the magic, the format, the world, the month, its own stamp and the site). |
| 2545 | 16 | `static int[] worksOnField(CityMap m, Deposit field, Resource r)` | The sites of a field as the map lists them (CityMap.siteList()), and how many carry a works: {sites listed, sites with a works}. |
| 2563 | 6 | `static Landmasses.Picture linkedWith(Landmasses.Picture p, int id)` | The picture with a landmass added to its linked set and its stamp moved: what a link makes of it, handed to a map by hand. |
| 2571 | 8 | `private static long[] countsWithRuns(City c, CityMap map)` | Give the retained map and its sidecar twin real rail and highway geometry to carry through the link. |
| 2580 | 3 | `private static boolean hasRuns(CityMap map)` |  |
| 2584 | 17 | `private static CityMap measurementTwin(City c, CityMap map)` |  |
| 2602 | 13 | `private static boolean sameMeasurements(CityMap a, CityMap b)` |  |
| 2616 | 19 | `private static boolean sameSiteIndex(CityMap a, CityMap b)` |  |
| 2637 | 30 | `private static void comparePicture(String label, CityMap map, CityMap full, Landmasses.Picture p, boolean homePurchase)` | Compare immediately after the picture, before a reconcile can repair a missed measurement. |
| 2668 | 6 | `private static void compareReconciled(String label, CityMap map, CityMap full, int month)` |  |
| 2675 | 9 | `private static void reconcilePicture(String label, CityMap map, CityMap full, long[] counts, int month)` |  |
| 2686 | 14 | `private static void buyInFoundingDistrict(City c, CityMap map, int home)` | One newly owned buildable home plot inside an already measured district. |
| 2701 | 366 | `static void theMap(Fixtures f) throws Exception` |  |

### 11. THE WORDS (lines 3068-3398)

| line | len | member | says |
|---:|---:|---|---|
| 3073 | 1 | `static String km2Words(double sqFt)` | A km2 figure as the report line writes it. |
| 3076 | 3 | `static boolean islandPort(City c, BuildingsTemplate gc)` | The landmass kinds of terminal ordered by the card's path: the general cargo terminal, on the island. |
| 3080 | 318 | `static void theWords(Fixtures f)` |  |

### 12. GROWN ACROSS LANDMASSES (lines 3399-3734)

| line | len | member | says |
|---:|---:|---|---|
| 3409 | 63 | `static String audit(Game g)` | The model's books of the terminals and the ground, audited at one look: the linked free ground fits the linked owned ground less the linked built ground; the ground the unlinked landmasses' terminals hold is what the ... |
| 3474 | 12 | `static String booksDiffer(List<Landmasses.Row> books, List<Landmasses.Row> recount)` | What differs between the books' rows and a recount's, ignoring the name and whether the landmass is linked; null when they are the same books. |
| 3488 | 16 | `static void theAudit(Fixtures f)` | The audit, tried on books gone stale: land bought and the books never told. |
| 3506 | 5 | `static long buildingsOf(Game g)` | The buildings standing, every template's. |
| 3512 | 170 | `static void grown(Fixtures f)` |  |
| 3694 | 40 | `static void grownShort(Fixtures f)` | 12 (AL1, 2026-11-09). |

### 13. THE FULL FILE (lines 3735-3859)

| line | len | member | says |
|---:|---:|---|---|
| 3740 | 13 | `static EarthData theEarth()` | The Earth's data where it is named or lies at its place, or null - and the one line saying so. |
| 3757 | 76 | `static void fullFile(EarthData file)` |  |
| 3834 | 17 | `private static void look(Game g, int[] looks, String[] first)` |  |
| 3853 | 6 | `static double[] dryArea(double km2)` | The five areas of an offer of this many square kilometres of dry ground. |

### 14. A TILE'S LANDMASS IDS (AP2) (lines 3860-3906)

| line | len | member | says |
|---:|---:|---|---|
| 3865 | 41 | `static void theLandmassIds(EarthData data, World.Key rotterdam)` |  |

