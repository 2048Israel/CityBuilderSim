# Landmasses.java - 1,573 lines · 122 methods · 16 constants · model

`ham/citybuildersim/Landmasses.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The city's ground counted by landmass, and which landmasses the city's buildings may stand on: its books by landmass
> (each landmass's owned dry ground by relief and forest, its shore, the holding it was first owned by), the linked set
> those books are read against, and the unlinked ground a free-ground figure takes off (ET5, 2026-10-25).
> 
> WHY THIS EXISTS. Until ET5 the city's ground was one pool of square feet with no place in it: ground owned across the
> water was room for any building, though nothing could be carried or built there. The rule the design settled (the roads
> study, I2) is that a city builds on its HOME landmass and on the landmasses it has linked, and on another one only a
> port - so an island bought across a strait is owned, counted and priced as ever, but is no room for anyone until a
> port stands there and one at home. The pool stays one pool; this class says how much of it is not room (the unlinked
> landmasses' dry ground), and LandManager's free-ground arithmetic subtracts that behind `anyUnlinked()`, so a city on
> one landmass - every generated world, and every Earth city whose ground lies on its home landmass - reads the old
> expressions to the bit.
> 
> DERIVED, NEVER SAVED. The books by landmass are a pure function of the saved rectangles and the frozen Earth data
> (World.landmassAt()), recounted at every land change and at load (recount()): a reload is exact by construction, and
> a later change to the rule that places a plot cannot part the model from a save. Home's own books are the remainder of
> the land's books once the other landmasses' are taken off. The reader is gated twice, so that a city that owns nothing
> near another landmass reads no plot at all (plotsRead() stays 0): the 1-degree tiles under its ground, and then each
> 32-plot tile's window of cells (World.idsNear()).
> 
> THE LINKED SET (closure()): home, every landmass a join reaches from a linked one (Joins, ET6's bridges), and - once a
> linked landmass has a port standing - every landmass with one.
> 
> THE PORTS, SAVED (the second half of ET5, slice B). A building is a template and a count with no place in it, so where
> the city's sea terminals stand - on which landmass - is kept here, the only thing about the ground that is saved: per
> port template four lists of landmass ids, oldest first (standing, on site, a stopped shell, and the units leaving by a
> demolition on site, by the demolition's id), made only when a terminal is ordered off home or the city owns ground off
> it. Which segment a unit is in is fitted to the buildings' own counts at every month's settle (reconcile()): a
> completion takes the oldest unit on site to standing, a stop the newest to the shell. A port links a landmass once it
> STANDS: a site or a shell never does, and the demolition of the one that links is refused (freeToGo()).

**Uses:** [World](World.md) (91), [LandGrid](LandGrid.md) (30), [CityLand](CityLand.md) (9), [LandParcel](LandParcel.md) (4), [EarthData](EarthData.md) (4), [TileGround](TileGround.md) (2), [LandManager](LandManager.md) (1), [EarthTerrain](EarthTerrain.md) (1), [EarthProj](EarthProj.md) (1), [LandMarket](LandMarket.md) (1), [Ports](Ports.md) (1)

**Used by (45):** [AutoBuilder](AutoBuilder.md), [BridgeCheck](BridgeCheck.md), [BridgeGround](BridgeGround.md), [BridgeView](BridgeView.md), [Bridges](Bridges.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildScreen](BuildScreen.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessInvestment](BusinessInvestment.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CityMap](CityMap.md), [DataSave](DataSave.md), [FB13Check](FB13Check.md), [FittingCheck](FittingCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FleetPlan](FleetPlan.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignCheck](ForeignCheck.md), [Game](Game.md), [GatewayCheck](GatewayCheck.md), [HydroSites](HydroSites.md), [Inbox](Inbox.md), [IslandLinkCheck](IslandLinkCheck.md), [IslandRailCheck](IslandRailCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandManager](LandManager.md), [LandMap](LandMap.md), [LandMarket](LandMarket.md), [LandNationsCheck](LandNationsCheck.md), [LandQuickPicks](LandQuickPicks.md), [LandReads](LandReads.md), [LandmassCheck](LandmassCheck.md), [LandmassView](LandmassView.md), [LongPlaytest](LongPlaytest.md), [MapView](MapView.md), [NewGameCheck](NewGameCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReloadCheck](ReloadCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SingleEdgesBench](SingleEdgesBench.md)

## Sections

| line | section |
|---:|---|
| 72 | THE JOINS AND THE CLOSURE |
| 113 | THE BOOKS BY LANDMASS |
| 246 | RECOUNT - the books, from the grid and the frozen data |
| 626 | · (SPD1-L, PLN2) each owned tile's share of the books, kept between recounts |
| 778 | OFFERS - the same split of the ground a purchase would add |
| 888 | REFRESH - the linked set and the unlinked sums |
| 918 | THE PORTS - where each terminal stands, and what links the landmasses |
| 1444 | READS - plain getters; none fills anything |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 49 | `Landmasses.HOME_NAME` | `"Home"` | A landmass's name for the landmass the city stands on. |
| 52 | `Landmasses.SQ_FT_PER_PLOT` | `World.KM2_PER_PLOT * LandManager.SQ_FT_PER_KM2` | The plot's area in square feet, as LandManager turns the land's square kilometres into them. |
| 55 | `Landmasses.GATE_MARGIN_PLOTS` | `160` | The plots a margin round the owned ground's box that the 1-degree gate widens it by (it sets the cells' reach, about 124 plots, and some more): 160. |
| 58 | `Landmasses.GATE_STEP_PLOTS` | `256` | The spacing, in plots, at which the 1-degree gate samples the edges of a box for its latitudes and longitudes: 256. |
| 61 | `Landmasses.GATE_MARGIN_DEG` | `0.05` | The degrees the 1-degree gate widens a box's latitudes and longitudes by: 0.05 (twelve cells, past EarthTerrain.LANDMASS_REACH). |
| 64 | `Landmasses.GATE_TILES_MOST` | `100` | The most 1-degree tiles the gate looks through; a box over more is read by the tiles. |
| 67 | `Landmasses.GATE_LAT_MOST` | `85` | The latitude past which the gate gives up (a box near a pole is not a box in latitude and longitude). |
| 70 | `Landmasses.NEAR_KEPT` | `100_000` | The tiles whose window of cells (World.idsNear()) is remembered before the memory is cleared: 100,000 (about 8 MB). |
| 293 | `Landmasses.RECOUNTS_VERIFIED` | `new java.util.concurrent.atomic.AtomicLong()` | (SPD1-L) With verifyKept: the recounts done again... |
| 295 | `Landmasses.SPLITS_HELD` | `new java.util.concurrent.atomic.AtomicLong()` | ...the offer splits kept that held... |
| 297 | `Landmasses.KEPT_ASTRAY` | `new java.util.concurrent.atomic.AtomicLong()` | ...and the recounts and splits whose kept answer differed from the bare one: none. |
| 638 | `Landmasses.SHARES_KEPT` | `65_536` | (PLN2) The most tile shares a recount keeps between purchases: past it the least recently counted are let go and read again from the ground if a fill comes near them. |
| 865 | `Landmasses.SPLITS_KEPT` | `4096` | (SPD1-L) The offers' splits kept before the memory is cleared: 4,096 rectangles (a market lists a few dozen). |
| 934 | `Landmasses.CHOSEN` | `- 1` | portLandmass()'s `asked`: the card's choice if there is one and it will do, else the rule. |
| 937 | `Landmasses.RULE` | `- 2` | ...the rule alone: the automatic builder and the advice never link an island by choosing it (ET5 D10). |
| 940 | `Landmasses.NO_LANDMASS` | `- 3` | portLandmass()'s answer when no landmass will do: the order is NO_COAST. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 85 | `Joins NONE` | No joins: the closure is home and the landmasses ports link. |
| 119 | `final int id` |  |
| 121 | `final long[] relief` | Its dry plots by relief (World.FLAT to World.VERY_STEEP). |
| 123 | `long forest` | Its forest plots (part of its dry ground). |
| 125 | `long shore` | Its shore: owned flat or foothill dry plots 4-adjacent to owned salt (shorePlots()). |
| 127 | `int firstHolding` | The lowest holding that owns a dry plot of it (0 the centre, k the k-th purchase). |
| 129 | `String dataName` | The data's name for it, "" for none. |
| 151 | `private int home` |  |
| 152 | `private boolean active` |  |
| 154 | `private final TreeMap<Integer, Books> books` | The landmasses off home that the city owns dry ground on, by id; home's are `homeBooks`. |
| 155 | `private Books homeBooks` |  |
| 156 | `private long plotsRead` |  |
| 158 | `private long tilesLooked` | (PLN2) How many owned tiles recount() has looked at since this was made (cumulative): a harness's, to hold that a purchase looks at the tiles it changed, not every tile the city owns. |
| 159 | `private int version` |  |
| 160 | `private SortedSet<Integer> linkedSet` |  |
| 161 | `private final TreeMap<Integer, String> names` |  |
| 164 | `private final java.util.HashMap<Long, int[]> nearKept` | The ids each tile's window of cells holds (World.idsNear()), remembered for the world they were read on: the data is frozen per world, so what a tile can reach never changes. |
| 165 | `private World.Key nearKey` |  |
| 169 | `private Stock stock` | What Landmasses reads of the buildings: Game wires it; a bare one has none and no port is placed. |
| 171 | `private Joins joins` | The joins other than a port, read by every closure (ET6: the standing long bridges, LandManager wires them); none for a bare one. |
| 173 | `private final TreeMap<Integer, Segments> ports` | Where each port template's units stand, by template id: only for a template with a unit off home (or on a city that owns ground off home). |
| 175 | `private final TreeMap<Integer, Leave> leaving` | The units a demolition on site is taking down, by the demolition's id. |
| 177 | `private final TreeMap<Integer, Integer> chosen` | The landmass the card chose for a template's next order (ONE order's: cleared by it and at the month's settle); transient, never saved. |
| 180 | `private double unlinkedDry, unlinkedForest` | The unlinked ground, square feet, worked out by refresh(): what LandManager's free-ground arithmetic takes off. |
| 181 | `private final double[] unlinkedRelief` |  |
| 182 | `private double unlinkedPorts` |  |
| 183 | `private final List<Integer> unlinkedIds` |  |
| 291 | `static volatile boolean verifyKept` | (SPD1-L) A harness's switch, -Dcbs.verifyKept: each recount() is done again by a bare Landmasses, and each offer split kept is worked out again, and every difference counted (KEPT_ASTRAY); false in play. |
| 622 | `final byte[] cover` |  |
| 623 | `final int[] ids` |  |
| 632 | `private final java.util.LinkedHashMap<Long, Share> keptShares` | The share of each owned tile that holds any (a tile that can lie off home, or a shore once one is counted), by tile key (key()), least recently counted first, at most sharesBound of them: an inland tile of home's keep... |
| 640 | `int sharesBound` | The bound in force: SHARES_KEPT, lowered by a harness to make a small city let shares go. |
| 642 | `private boolean sharesLetGo` | Whether a share was let go since the kept shares were begun: until then a tile with no kept share has none to take off. |
| 644 | `private long sharesReadBack` | The shares, none empty, read back from the ground before a fill and taken off, having been let go: a harness's. |
| 646 | `private long booksTouched` | The landmass books touched adding and taking off shares: a harness's. |
| 648 | `private final TreeMap<Integer, Books> keptBooks` | The kept shares summed: the landmasses off home by id... |
| 650 | `private long keptHomeShore` | ...and home's shore. |
| 652 | `private boolean shoreCounted` | Whether the kept shares hold every owned tile's shore (from the first ground off home on), or only the tiles that can lie off home. |
| 654 | `private LandGrid keptSeen` | The ground the kept shares were counted on, every fill to keptFills as one holding: a tile's ownership before a fill, one cover() away. |
| 656 | `private CityLand keptLand` | What the kept shares were counted on: the land, its grid and that grid's fills then (LandGrid.fills()), the world and home. |
| 657 | `private LandGrid keptGrid` |  |
| 658 | `private int keptFills` |  |
| 659 | `private World.Key keptKey` |  |
| 660 | `private int keptHome` |  |
| 667 | `final TreeMap<Integer, Books> books` |  |
| 668 | `long homeShore` |  |
| 885 | `private final java.util.HashMap<SplitKey, Split> splits` | (SPD1-L) The offers' splits by rectangle, kept while nothing they read moves: restateOffers() splits every offer listed again after each purchase, which read every tile of each from the Earth again (slot 6: 5.1 s a pu... |
| 886 | `private boolean keepsSplits` |  |
| 971 | `final List<Integer> standing` |  |
| 976 | `final int demolition, template` |  |
| 977 | `final List<Integer> landmasses` |  |
| 987 | `public int template` |  |
| 988 | `public int[] standing, onSite, shell` |  |
| 994 | `public int demolition` |  |
| 995 | `public int template` |  |
| 996 | `public int[] landmasses` |  |
| 1005 | `public List<PortRow> ports` |  |
| 1006 | `public List<Leaving> leaving` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 46 | 1528 | **type** `public final class Landmasses` | The city's ground counted by landmass, and which landmasses the city's buildings may stand on: its books by landmass (each landmass's owned dry ground by relief and forest, its shore, the holding it was first owned by... |

### THE JOINS AND THE CLOSURE (lines 72-112)

| line | len | member | says |
|---:|---:|---|---|
| 80 | 7 | **type** `public interface Joins` | Which landmasses a landmass joins, other than by a port: nothing in ET5, and since ET6 the standing long bridges (Bridges), and any ferry when it comes. |
| 82 | 1 | `int[] joinedTo(int id)` _(in Landmasses.Joins)_ | The landmasses this one is joined to (the ids it can reach in one join); empty for none. |
| 94 | 18 | `public static SortedSet<Integer> closure(int home, SortedMap<Integer, Long> standingPorts, Joins joins)` | The landmasses the city's buildings may stand on, home included, ids ascending (ET5 D10): home; every landmass a join reaches from one already in; and, when some landmass in has a port standing, every landmass with on... |

### THE BOOKS BY LANDMASS (lines 113-245)

| line | len | member | says |
|---:|---:|---|---|
| 118 | 21 | **type** `private static final class Books` | One landmass's owned ground, counted in plots. |
| 131 | 1 | `Books(int id)` _(in Landmasses.Books)_ |  |
| 133 | 5 | `long dry()` _(in Landmasses.Books)_ |  |
| 141 | 9 | **type** `public record Row(int id, String name, boolean home, boolean linked, long dryPlots, long flatPlots, long fo...` | One landmass as a table lists it: what the city owns of it, in plots. |
| 145 | 1 | `public double drySqFt()` _(in Landmasses.Row)_ | Its dry ground in square feet. |
| 148 | 1 | `public double buildableSqFt()` _(in Landmasses.Row)_ | Its flat and foothill ground, the ground a building may stand on, in square feet. |
| 186 | 3 | `public Landmasses()` | A bare one: no landmass, home 0, every plot home's and linked. |
| 191 | 9 | `Landmasses forOffers()` | Owner-thread snapshot for splits on a draft worker's copy of the land: no live books, ports, joins or stock (WN5c, SPD1-L). |
| 202 | 19 | `Landmasses forRehearsal(CityLand source, CityLand land, LandParcel[] offers)` | AP9: Seed the rehearsal's own cache for the offers it restores, on a fresh CityLand.copy() of the source. |
| 223 | 22 | `void reset()` | Back to a bare one (LandManager.reset(): a new city): nothing counted, nothing unlinked. |

### RECOUNT - the books, from the grid and the frozen data (lines 246-625)

| line | len | member | says |
|---:|---:|---|---|
| 257 | 32 | `void recount(World world, CityLand land)` | Counts the city's ground by landmass again (derived, ET5): home is the landmass at the land's site plot; the owned ground is read where it can lie on another landmass, and home's books are what is left of the land's. |
| 300 | 11 | `String booksPrint()` | (SPD1-L) Every figure recount() sets, home's and each landmass's, in their raw bits: what verifyKept compares. |
| 313 | 3 | `private static long plots(double km2)` | A land area in square kilometres as a whole number of plots. |
| 318 | 12 | `private void nameThem(World world)` | Names the landmasses off home: the data's name as the founding card writes it ("Charlottetown's", or by hand "Greenland": EarthData.Landmass.words()), else "Island N", N counting from 2 in the order the city first own... |
| 336 | 47 | `boolean onlyHome(World world, long x0, long y0, long x1, long y1)` | Whether no landmass but home's (and none at all, 0) can lie under the box of plots [x0, x1) x [y0, y1) or within the cells' reach of it: the 1-degree tiles under the box, widened, hold no other id. |
| 385 | 4 | `private boolean homeOnly(int[] near)` | Whether every landmass a tile's plots can take is home's (or none): then its plots all read home. |
| 391 | 3 | `private boolean homeOnlyAt(World world, long tx, long ty)` | (PLN2) Whether a tile's window of cells holds no landmass but home's: from its region's window where that shows it (World.nearOnlyByRegion()), else the tile's own (near()). |
| 396 | 14 | `private int[] near(World world, long tx, long ty)` | The ids a tile's window of cells holds (World.idsNear()), from the memory of this world's tiles or read once and remembered. |
| 423 | 53 | `private void readOwned(World world, CityLand land, LandGrid grid)` | Reads the owned ground that can lie off home: each owned tile whose window of cells holds another landmass is read plot by plot (its landmass, class, relief, holding), counting the dry plots of every landmass but home's. |
| 478 | 3 | `private boolean gained(long tx, long ty, long tx0, long ty0, long tx1, long ty1)` | Whether tile (tx, ty) lies in the fill's tiles [tx0, tx1] x [ty0, ty1] and was not owned whole before the fill: plots of it may have changed owner. |
| 483 | 5 | `private boolean firstGainedBeside(long nx, long ny, long gx, long gy, long tx0, long ty0, long tx1, long ty1)` | Whether the gained tile (gx, gy) is the first of the four beside tile (nx, ny), in gained()'s sense, that gained ground: the one that looks at it. |
| 495 | 10 | `private void gainedTiles(int level, long bx, long by, long tx0, long ty0, long tx1, long ty1, TileVisit visit)` | (PLN2) Calls back each tile of [tx0, tx1] x [ty0, ty1] the ground before the fill did not own whole (gained()), down that ground's tree from block (bx, by) at `level`, past every block it owned whole: the work is the ... |
| 507 | 4 | `private void look(World world, LandGrid grid, long tx, long ty, Scratch s)` | Looks at a tile a fill can have changed (counted in tilesLooked) and counts its share again where the city owns any of it. |
| 513 | 6 | `private void ownedTiles(LandGrid grid, TileVisit visit)` | Calls back every 32-plot tile the grid owns some of, once each, down the tree from its root: no set of tiles is made. |
| 520 | 9 | `private static void ownedTiles(LandGrid grid, int level, long bx, long by, TileVisit visit)` |  |
| 530 | 1 | **type** `private interface TileVisit` |  |
| 530 | 1 | `void at(long tx, long ty)` _(in Landmasses.TileVisit)_ |  |
| 532 | 1 | `private static long key(long tx, long ty)` |  |
| 541 | 14 | `private void redo(World world, LandGrid grid, long tx, long ty, Scratch s)` | Counts an owned tile's share again: the old one taken off the books, the new one, if any, put on them and kept. |
| 557 | 8 | `private void add(World world, LandGrid grid, long tx, long ty, Scratch s)` | Counts the share of an owned tile no share on the books stands for yet (the full walk, the shore's first walk), and keeps it within the bound. |
| 571 | 9 | `private void trimKept()` | (PLN2) Lets the least recently counted shares go past the bound (sharesBound). |
| 586 | 22 | `private Share shareOf(World world, LandGrid grid, long tx, long ty, Scratch s)` | One owned tile's share of the books, null for none: read plot by plot where its window of cells holds a landmass but home's; else, once the shore is counted, its shore, read only where the tile holds a plot a shore ca... |
| 610 | 9 | `private static boolean saltyBeside(World world, LandGrid grid, long tx, long ty)` | Whether one of the four tiles round (tx, ty) is owned in part and has salt water in it. |
| 621 | 4 | **type** `private static final class Scratch` | A tile's worth of plots to read into, one set a recount. |

### (SPD1-L, PLN2) each owned tile's share of the books, kept between recounts (lines 626-777)

| line | len | member | says |
|---:|---:|---|---|
| 666 | 19 | **type** `private final class Share` | One tile's share of the books (SPD1-L): what tally() counts in it, the landmasses off home by id and home's shore. |
| 670 | 1 | `boolean empty()` _(in Landmasses.Share)_ |  |
| 673 | 11 | `void addTo(TreeMap<Integer, Books> to, int sign)` _(in Landmasses.Share)_ | Adds this share to the kept sums, or takes it off them (sign -1): a landmass's first holding only ever falls (ownership only grows), so it is kept as the lowest seen. |
| 687 | 13 | `void forgetKept()` | (SPD1-L) Forgets every kept share: the next recount reads every tile, as one always did. |
| 702 | 1 | `int sharesKept()` | (SPD1-L) The tiles whose share is kept: a harness's. |
| 705 | 1 | `long sharesReadBack()` | (PLN2) The shares, none empty, read back from the ground before a fill since this was made: a harness's. |
| 708 | 1 | `long booksTouched()` | (PLN2) The landmass books a recount has touched since this was made, a share's own books each time one is added or taken off: a harness's. |
| 711 | 6 | `private void load(World world, LandGrid grid, long tx, long ty, byte[] cover, byte[] rel, int[] ids, int[] held)` | Reads one tile's plots: cover, relief, landmass and holding. |
| 722 | 34 | `private void tally(LandGrid grid, World world, long tx, long ty, byte[] cover, byte[] rel, int[] ids, int[] held, boolean dry, ...` | Adds a tile's owned ground to the books: the dry plots of each landmass off home (when `dry`: the tile may lie across landmasses) and the shore plots of every landmass. |
| 757 | 3 | `private static boolean ownedSalt(int holding, byte cover)` |  |
| 762 | 10 | `private static boolean saltAcrossEdge(LandGrid grid, World world, long tx, long ty, int[] held)` | Whether any owned plot on the edge of the tile (tx, ty) has owned salt water on the other side of the edge, in the tile beside. |
| 774 | 3 | `private static boolean edgeSalt(LandGrid grid, World world, long x, long y)` | Whether a plot outside the tile being read is owned salt. |

### OFFERS - the same split of the ground a purchase would add (lines 778-887)

| line | len | member | says |
|---:|---:|---|---|
| 790 | 65 | `void offerSplit(World world, CityLand land, LandParcel p)` | Splits an offer's ground by linked and unlinked landmass (derived, ET5): of its unowned plots, the dry ones on a landmass the city has not linked, in square kilometres (LandParcel.getUnlinkedDryKm2()), those of them a... |
| 857 | 6 | `private Split keptSplit(SplitKey key, CityLand land, LandGrid grid, World.Key world)` | The split still valid on this land, used both to answer an offer and to seed a fresh copy of that land. |
| 868 | 6 | **type** `private record SplitKey(long x0, long y0, long x1, long y1, boolean flat)` | (SPD1-L) A rectangle offerSplit() has worked out, and whether its offer reads as flat ground. |
| 869 | 4 | `static SplitKey of(LandParcel p)` _(in Landmasses.SplitKey)_ |  |
| 876 | 2 | **type** `private record Split(CityLand land, LandGrid grid, int fills, World.Key key, int home, SortedSet<Integer> l...` | (SPD1-L) Its split, and what the split read: the land, its grid and that grid's fills then, the world, home and the linked set. |

### REFRESH - the linked set and the unlinked sums (lines 888-917)

| line | len | member | says |
|---:|---:|---|---|
| 896 | 21 | `void refresh()` | Works out the linked set and the unlinked ground again, eagerly - after a recount, and after anything that moves a port (never in a getter: ReadPathCheck holds that no read fills a cache). |

### THE PORTS - where each terminal stands, and what links the landmasses (lines 918-1443)

| line | len | member | says |
|---:|---:|---|---|
| 943 | 25 | **type** `public interface Stock` | What Landmasses reads of the buildings: Game wires it; a bare one has none, and then no port is placed and every one reads as home. |
| 945 | 1 | `int[] portTemplates()` _(in Landmasses.Stock)_ | The ids of the sea terminals' templates. |
| 948 | 1 | `boolean known(int template)` _(in Landmasses.Stock)_ | Whether the template is one of them (a saved row of any other is passed over). |
| 951 | 1 | `long standing(int template)` _(in Landmasses.Stock)_ | The finished terminals of a template that no demolition has been ordered for. |
| 954 | 1 | `long onSite(int template)` _(in Landmasses.Stock)_ | ...those under construction. |
| 957 | 1 | `long shell(int template)` _(in Landmasses.Stock)_ | ...those a stopped order left standing as a shell. |
| 960 | 1 | `List<long[]> demolitions(int template)` _(in Landmasses.Stock)_ | The demolitions on site of a template, each as {the demolition's id, its buildings}. |
| 963 | 1 | `double landSqFt(int template)` _(in Landmasses.Stock)_ | The land one terminal of the template takes, square feet. |
| 966 | 1 | `int cargo(int template)` _(in Landmasses.Stock)_ | The template's cargo, as Ports.Cargo's ordinal. |
| 970 | 3 | **type** `private static final class Segments` | One template's units by where they stand, each list the landmass ids of its units, oldest first. |
| 975 | 9 | **type** `private static final class Leave` | The units a demolition on site is taking down: the landmass ids, oldest first. |
| 979 | 4 | `Leave(int demolition, int template)` _(in Landmasses.Leave)_ |  |
| 986 | 5 | **type** `public static final class PortRow` | One template's row as saved: the landmass ids of its standing, on-site and shell units, oldest first. |
| 989 | 1 | `public PortRow()` _(in Landmasses.PortRow)_ |  |
| 993 | 6 | **type** `public static final class Leaving` | A demolition on site as saved: the landmass ids of the units it is taking down. |
| 997 | 1 | `public Leaving()` _(in Landmasses.Leaving)_ |  |
| 1004 | 5 | **type** `public static final class State` | DataSave's landmasses (ET5): where the terminals stand, for a city with one off its home landmass. |
| 1007 | 1 | `public State()` _(in Landmasses.State)_ |  |
| 1011 | 1 | `void setStock(Stock stock)` | Wires the buildings' counts (Game, once). |
| 1014 | 1 | `void setJoins(Joins joins)` | Wires the joins the closure reads besides the ports (ET6: LandManager's Bridges, once); null, none. |
| 1017 | 1 | `public boolean hasPlacements()` | Whether any terminal has a place of its own: a row, or a demolition taking some down. |
| 1019 | 3 | `private static void fill(List<Integer> list, int id, long n)` |  |
| 1023 | 5 | `private static int count(List<Integer> list, int id)` |  |
| 1029 | 4 | `private boolean allHome(List<Integer> list)` |  |
| 1035 | 4 | `private void fit(List<Integer> list, long n)` | Fits a list to n units: short, home at the oldest end; long, the newest dropped. |
| 1041 | 14 | `void ordered(int template, int landmass, long n, boolean instant)` | An order of n terminals of a template was placed on a landmass, after the stack took it (`instant`: built at once, no construction). |
| 1057 | 11 | `void demolishing(int template, long n, int demolition)` | A demolition of n of a template's standing units was ordered (id `demolition`), the units' count already off standing: the n newest whose loss unlinks nothing go to leaving. |
| 1070 | 8 | `void shellDemolishing(int template, int demolition)` | A template's shell was ordered demolished (id `demolition`): its units go to leaving. |
| 1080 | 6 | `void restarted(int template)` | A template's shell was put back on site: its units go to the oldest end of on site (they were ordered first). |
| 1088 | 3 | `void demolished(int demolition)` | A demolition finished: its units no longer hold their ground. |
| 1098 | 19 | `void reconcile()` | Fits every template's lists to the buildings' own counts (at the month's settle and at a load), then works the linked set out again: a completion has taken the oldest unit on site to standing, a stop the newest to the... |
| 1118 | 16 | `private void fitRow(int template, Segments s)` |  |
| 1136 | 6 | `boolean settle()` | The month's settle (Game.settleConstructionControl()): the choices are forgotten (one order's), the lists fitted. |
| 1144 | 14 | `SortedMap<Integer, Long> standingPorts()` | The ports standing on each landmass, by id (a template with no row stands at home): what closure() links by. |
| 1160 | 17 | `private long unitsOn(int template, int id)` | A template's units on a landmass, wherever they are: standing, on site, stopped, or being demolished. |
| 1179 | 7 | `private List<Integer> standingUnits(int template, boolean raw)` | The standing terminals of a template as landmass ids, oldest first: fitted to the buildings' count unless `raw` (an event's, whose count has already moved). |
| 1188 | 15 | `private List<Integer> removable(int template, boolean raw)` | The indices of a template's standing units (into the list standingUnits() gives) that may go, newest first: each is judged with the ones taken before it gone, and stays if its going would take a landmass out of the li... |
| 1209 | 5 | `public long freeToGo(int template)` | How many of a template's standing terminals the city may demolish: those whose loss leaves every landmass it links linked (ET5 D11 - unlinking is refused, the builders'-last-depot shape). |
| 1216 | 10 | `public String linkedBy(int template)` | The landmasses that would leave the linked set were all of a template's standing terminals gone, named for a sentence ("Island 2"); empty when they link nothing. |
| 1228 | 1 | `public void choose(int template, int landmass)` | The card's pick of a landmass for a template's next order (ONE order's); portLandmass() uses it if the landmass will do. |
| 1231 | 1 | `public int chosen(int template)` | The landmass the card picked for a template, NO_LANDMASS for none. |
| 1234 | 1 | `void clearChoice(int template)` | An order was placed: its pick is spent. |
| 1243 | 10 | `public int portLandmass(int template, int asked)` | The landmass an order for a sea terminal stands on (ET5 D10), or NO_LANDMASS when none will do (NO_COAST). |
| 1254 | 3 | `private boolean hasShore(int id)` |  |
| 1258 | 13 | `private int byRule()` |  |
| 1273 | 5 | `public boolean linkedShore()` | Whether some landmass the city has linked has shore it owns - the desalination plant's coast (ET5 D9): home's if it has any, else a linked island's. |
| 1286 | 4 | `public static int fieldLandmass(World world, long x, long y)` | The landmass a works field centred on plot (x, y) stands on (ET5 D9): the plot's 15" cell resolved as a dry plot's is (World.landmassOfPlot()), so a field centred on a lake plot of an island is on the island and not o... |
| 1292 | 6 | `public List<Row> portChoices()` | The landmasses the card offers for a sea terminal: those the city owns shore on, home first and then as rows() lists them; empty for a city on one landmass. |
| 1300 | 15 | `public long portsAt(int id)` | The sea terminals standing or on site on a landmass, every port template (not a stopped shell, not one being demolished; a template with no row stands at home). |
| 1317 | 11 | `public long[] portsOn(int id)` | The ports standing on a landmass, by Ports.Cargo's ordinal (a template with no row stands at home). |
| 1334 | 7 | `public double padSqFt(int id, double sqFt, double aheadSqFt)` | The foothill an island's terminals are cut into when they stand on more than its flat ground, square feet (the pad a building on foothill is charged, ET2): the rise in max(0, ports - flat) that `sqFt` more would make,... |
| 1347 | 1 | **type** `public record Picture(int home, int[] linked, long[] portsByTypeAndLandmass, long stamp)` | What the map is handed (slice C): home, the linked ids ascending, the standing terminals by template and landmass as triples {template id, landmass id, units} in one array, and a stamp that changes when the linked set... |
| 1350 | 29 | `public Picture picture()` | The picture of the linked set and the terminals on it; null while the city owns nothing off home. |
| 1385 | 22 | `public State toState()` | DataSave's landmasses: where the terminals stand and which demolitions are taking some down; fresh on every call (the autosave's snapshot shares nothing), null when nothing stands off home. |
| 1408 | 5 | `private static int[] toArray(List<Integer> list)` |  |
| 1414 | 3 | `private static void into(List<Integer> list, int[] ids)` |  |
| 1419 | 24 | `void restore(State s)` | Puts the placements back as saved; null, none. |

### READS - plain getters; none fills anything (lines 1444-1573)

| line | len | member | says |
|---:|---:|---|---|
| 1449 | 1 | `public int home()` | The home landmass's id: the landmass at the land's site plot; 0 where there are no landmasses to read. |
| 1452 | 1 | `public boolean single()` | Whether the city owns dry ground on no landmass but home's: then every figure of the free ground is the old one, to the bit. |
| 1455 | 1 | `public boolean anyUnlinked()` | Whether the city owns dry ground on a landmass it has not linked. |
| 1458 | 1 | `public boolean linked(int id)` | Whether a landmass is one the city's buildings may stand on: home, none (0) and the linked set (closure()). |
| 1461 | 8 | `public int[] linkedIds()` | The ids of the landmasses the city's buildings may stand on, ascending (ET6): home and the linked set (closure()). |
| 1471 | 1 | `public List<Integer> unlinkedIds()` | The ids of the landmasses the city owns dry ground on and has not linked, ascending. |
| 1474 | 1 | `public double unlinkedDrySqFt()` | The unlinked landmasses' dry ground, square feet: what the free ground takes off the owned (LandManager). |
| 1477 | 1 | `public double unlinkedReliefSqFt(int relief)` | ...their ground of one relief (CityLand.RELIEF_FLAT to RELIEF_VERY_STEEP), square feet. |
| 1480 | 1 | `public double unlinkedForestSqFt()` | ...their forest, square feet (part of their dry ground). |
| 1483 | 1 | `public double unlinkedPortsSqFt()` | The ground the ports standing on unlinked landmasses stand on, square feet: part of the city's allocated ground, and part of what an unlinked landmass holds (0 while no port stands, is being built or is being demolish... |
| 1486 | 4 | `public double unlinkedFreeSqFt(int id)` | The dry ground of an unlinked landmass nothing stands on, square feet; 0 for a linked one or one the city owns none of. |
| 1492 | 5 | `public double unlinkedFreeSqFt()` | ...all the unlinked landmasses' together. |
| 1499 | 6 | `public double portsGroundSqFt(int id)` | The ground the ports standing, being built, stopped or being demolished on a landmass hold, square feet: 0 where there are none. |
| 1507 | 4 | `public double portRoomSqFt(int id)` | What a port may be built on on a landmass: its flat and foothill ground less the ports' on it, square feet, never below nothing. |
| 1513 | 5 | `public long shorePlots(int id)` | The plots of a landmass the city owns that are shore: flat or foothill dry ground with owned salt water beside it. |
| 1520 | 4 | `public long dryPlots(int id)` | The dry plots of a landmass the city owns (home's: the land's less the others'). |
| 1526 | 5 | `public String name(int id)` | A landmass's name: "Home", the data's name as the founding card writes it ("Charlottetown's"), else "Island N" (N from 2, in the order the city first owned them). |
| 1533 | 5 | `public String unlinkedNames()` | The unlinked landmasses' names joined for a sentence: "Island 2", "Island 2 and Island 3", "Island 2, Island 3 and Island 4"; empty for none. |
| 1540 | 5 | `private static String joined(List<String> list)` | Names joined for a sentence: "Island 2", "Island 2 and Island 3", "Island 2, Island 3 and Island 4"; empty for none. |
| 1547 | 8 | `public List<Row> rows()` | The landmasses the city owns, home first and then in the order it first owned them. |
| 1556 | 5 | `private Row row(Books b, boolean isHome)` |  |
| 1563 | 1 | `public int version()` | How many times the linked set has moved: what a cache of anything that depends on it keys on. |
| 1566 | 1 | `public long plotsRead()` | How many plots recount() and offerSplit() have read since this was made (cumulative): 0 for a city that owns nothing near another landmass, and for every generated world. |
| 1569 | 1 | `long tilesLooked()` | (PLN2) How many owned tiles recount() has looked at since this was made (cumulative): a harness's. |
| 1572 | 1 | `public boolean active()` | Whether the last recount read a world with landmasses: false on a generated world and an earth-1 file. |

