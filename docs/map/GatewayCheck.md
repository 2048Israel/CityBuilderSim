# GatewayCheck.java - 1,948 lines · 74 methods · 18 constants · harnesses

`ham/citybuildersim/GatewayCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> A city's gateway is the way the world is.
> FS6 gives the coast its full counts before saving and checks the final coast
> state directly; dated growth and live-versus-loaded identities remain hard.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. A STRIP OF LAND RUNNING ONE KNOWN WAY gives the gateway on that
>      bearing, at the city's radius, with every returned bearing a multiple
>      of the dial's step.
> 
>   2. AN ISLAND FOUNDING has no gateway: land only within a small disc round
>      the site is short of the reach.
> 
>   3. TWO EQUAL ARMS, east and south, tie; the gateway is one of the two,
>      chosen by the founding site's hash (two sites in the same cell that pick
>      differently are shown when the offsets find them, else the site's own
>      pick is asserted one of the two).
> 
>   4. A HALF-PLANE OF LAND WEST ties every westward bearing, and the gateway
>      is the middle of that wide arc (180), not the first westward bearing.
> 
>   5. THE THRESHOLD is exact: a strip one cell short of the reach has no
>      gateway, and a strip that just reaches has one.
> 
>   6. THE DEFAULT WORLD is deterministic. If a gateway is found its point
>      lies on the edge and on land; if none is found, the best land run is
>      really short of the reach.
> 
>   7. TWELVE REAL GENERATED WORLDS fire the mechanic at least once, so the
>      rule is not only a fixture's.
> 
>   8. A FULL TIE IS NOT DUE EAST FOR EVERYONE: an all-land ground, 24
>      founding sites, gives every bearing a multiple of the step and at
>      least 6 distinct bearings among them.
> 
>   9. THE EARTH'S RULE: one larger place due north wins the north bearing;
>      a nearer place whose way is sea is passed over for a farther clear
>      one; an empty or null list falls back to the land rule.
> 
>  10. THE SPINE IS LAID TOWARD THE GATEWAY: with gateway 90 (south) the
>      first plots run down the hub's column, then the opposite arm; trimming
>      takes the opposite arm first. With gateway 0 (east) the same on the
>      row.
> 
>  11. NO GATEWAY LAYS AS BEFORE: the row's two arms alternate first.
> 
>  12. THE SIDECAR KEEPS IT: the current format writes and reads the gateway
>      back, and the next layRuns keeps it and the same runs; a FORMAT 7
>      sidecar is refused because it lacks the required dated history.
> 
>  13. WHAT FINDING ONE COSTS: one real generated world, timed and printed.
> 
>  14. THE WORLD LINE: a square city with a gateway and both nets laid has a
>      world line for each net whose gate arm is laid; each line's point is
>      the first plot the city does not own along the gate arm's heading, and
>      its bearing is the gateway. With NO_GATEWAY there are none.
> 
>  15. THE CACHE: two calls with nothing changed return equal lists; after a
>      month's runs move changes(), the lines are recomputed equal to a fresh
>      map's, not the same list.
> ... (86 more lines in the source)

**Uses:** [CityRuns](CityRuns.md) (204), [CityMap](CityMap.md) (120), [World](World.md) (59), [Gateways](Gateways.md) (52), [MapCheck](MapCheck.md) (43), [LandMap](LandMap.md) (37), [BuildingVisual](BuildingVisual.md) (28), [Founding](Founding.md) (20), [EarthData](EarthData.md) (12), [TrainSchedule](TrainSchedule.md) (11), [BuildingCatalog](BuildingCatalog.md) (3), [Ports](Ports.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (2), [Pieces](Pieces.md) (2), [Landmasses](Landmasses.md) (2), [TrackCurves](TrackCurves.md) (2), [EarthTerrainCheck](EarthTerrainCheck.md) (2), [EarthTerrain](EarthTerrain.md) (2), [Mining](Mining.md) (2), [SeaRoutes](SeaRoutes.md) (1), [LandParcel](LandParcel.md) (1), [CityShore](CityShore.md) (1), [CityLand](CityLand.md) (1), [LandDrawing](LandDrawing.md) (1), [LandGrid](LandGrid.md) (1)

**Used by (5):** [BridgeMapCheck](BridgeMapCheck.md), [IslandNetCheck](IslandNetCheck.md), [MainLineCheck](MainLineCheck.md), [MapCheck](MapCheck.md), [TruckRouteCheck](TruckRouteCheck.md)

## Sections

| line | section |
|---:|---|
| 356 | · 1. a strip of land east |
| 372 | · 2. an island founding |
| 382 | · 3. a tie |
| 412 | · 4. a half-plane of land west |
| 419 | · 5. the threshold |
| 430 | · 6. the default world |
| 456 | · 7. twelve real generated worlds |
| 467 | · 8. a full tie is not due east for everyone |
| 484 | · 9. the Earth's rule |
| 502 | · 10. the spine is laid toward the gateway |
| 507 | · 11. no gateway lays as before |
| 525 | · 12. the sidecar keeps it |
| 549 | · 13. what finding one costs |
| 558 | · 14. the world line |
| 591 | · 15. the cache |
| 625 | AP2: a link's search keeps every tile it reads |
| 795 | SPD1-L (AP3): a link's search that found no way is kept with what it read |
| 1233 | FX2: the line to the world on land, the label in view, the undrawn highway |
| 1521 | · the label (section 18) |
| 1583 | · two lines leaving together (section 20) |
| 1657 | · the highway that reaches no street (section 19) |
| 1799 | · the trains where the line to the world is hard to find (section 22, TN1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 167 | `GatewayCheck.COAST_TRACK_TIMES` | `10` | The coast fixture's railway: each track type's count times this, 10 - enough track that the railway's gate arm reaches the coast and waits at the sea (section 16). |
| 170 | `GatewayCheck.COAST_SAVED_AT` | `1` | Section 21 installs coastCounts in its first month, causing the sea stop and the arm beyond it before saving. |
| 173 | `GatewayCheck.COAST_HELD` | `10` | The final months section 21 holds the counts after its dated growth. |
| 176 | `GatewayCheck.HALIFAX_LAT` | `44.656780322078724, HALIFAX_LON = - 63.613890005401984` | Jerus's founding site, Halifax (section 17), in degrees. |
| 179 | `GatewayCheck.MOST_HIGHWAYS` | `20` | The most Elevated Highways section 19 tries when it looks for the count that reaches a street. |
| 182 | `GatewayCheck.EPS` | `1e-9` | The tolerance of a position in plots or pixels, well below anything either measures. |
| 185 | `GatewayCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` | Where quietly() sends what the code under it prints, as section 23 lays its city: nowhere. |
| 188 | `GatewayCheck.HIGHWAYS` | `100, TRACKS = 10` | Highways and railway lines the section 23 city is laid with, as the large fixtures here (gatewayCity(types, 100, 10)). |
| 191 | `GatewayCheck.HANDFUL` | `4` | How many tiles of the section 23 city are read plot by plot, both ways: a handful, spread over the city. |
| 244 | `GatewayCheck.GROUND_BEFORE_SL1` | `{ 430_556, 2_368_060, 2_152_782, 107_639 }` | The four sea terminals' ground in square feet, ids 94-97, as it was before SL1 (2026-10-28, main at 0.8.66): a Tanker Terminal, a Bulk Terminal, a Container Terminal and a General Cargo Terminal. |
| 782 | `GatewayCheck.LINK_DISTRICTS` | `1` | How many districts out from the hub section 23's link looks for a line (linkWay()'s `most`): one, the nearest ring of candidates. |
| 798 | `GatewayCheck.KEPT_SITE` | `128L * CityRuns.CELL + CityRuns.HIGHWAY_AT` | The founding site of section 24's fixtures: a highway crossing, so the highways' hub lies on it. |
| 801 | `GatewayCheck.KEPT_REACH` | `CityRuns.CELL` | How far round the hub a one-piece stuck link's ground reaches, in plots: inside CityRuns.APART, so no candidate line lies within it. |
| 1524 | `GatewayCheck.VIEW_W` | `1000, VIEW_H = 600, LABEL_W = 110, LABEL_H = 13` | The view and the label it is tried with: 1,000 x 600 pixels, a label 110 wide and 13 high above its baseline. |
| 1586 | `GatewayCheck.LABEL_BOTH_W` | `LABEL_W * LandMap.WORLD_BOTH_WORDS.length() /(double) LandMap.WORLD_WORDS.len...` | The shared label's width in the harness: WORLD_BOTH_WORDS in the font that makes WORLD_WORDS LABEL_W wide (monospaced: by the characters). |
| 1802 | `GatewayCheck.HAUGESUND_LAT` | `59.4119, HAUGESUND_LON = 5.2775` | Section 22's Earth place: Haugesund, as the Earth's data names it, laid HAUGESUND_SIDE districts a side - its railway's arm runs south to the city's edge, and the land beyond is water within TrainSchedule.WORLD_PLOTS ... |
| 1803 | `GatewayCheck.HAUGESUND_SIDE` | `4` |  |
| 1806 | `GatewayCheck.TN1_DRY_IN` | `360_000, TN1_GENERAL_OUT = 120_000` | Tonnes a month for section 22's schedule, by Ports.Cargo: dry bulk landed and general cargo shipped, about Jerus's city's at month 1,204. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 164 | `static int fails` |  |
| 211 | `final long x0, y0, x1, y1` |  |
| 810 | `final List<long[]> rects` |  |
| 811 | `long stamp` |  |
| 812 | `long[] boxOverride` |  |
| 856 | `final long splitX` |  |
| 857 | `final long[][] hubs` |  |
| 875 | `final CityRuns runs` |  |
| 876 | `final BoxGround big` |  |
| 878 | `final CityRuns.Pieces pieces` |  |
| 879 | `final FillGround g` |  |
| 880 | `final int piece` |  |
| 1661 | `final long x0, y0` |  |
| 1662 | `final int w, h` |  |
| 1663 | `final byte[] fixed, marks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 162 | 1787 | **type** `public class GatewayCheck` | A city's gateway is the way the world is. |
| 193 | 4 | `static void check(String label, boolean ok)` |  |
| 198 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 203 | 5 | `static void quietly(Runnable r)` |  |
| 210 | 19 | **type** `static class BoxGround implements CityRuns.Ground` | A square of owned dry ground the runs may lay on, -1 outside: a harness fixture for the spine. |
| 213 | 3 | `BoxGround(long x0, long y0, long x1, long y1)` _(in GatewayCheck.BoxGround)_ |  |
| 217 | 3 | `public int at(long x, long y, int dir)` _(in GatewayCheck.BoxGround)_ |  |
| 221 | 3 | `public long version()` _(in GatewayCheck.BoxGround)_ |  |
| 225 | 3 | `public long[] box()` _(in GatewayCheck.BoxGround)_ |  |
| 231 | 3 | `static BuildingVisual.Type[] gatewayTypes()` | The game's building templates, as the map draws them. |
| 247 | 5 | `static BuildingVisual.Type[] gatewayTypesBeforeSL1()` | ...with the four terminals on GROUND_BEFORE_SL1's ground: section 21's. |
| 254 | 4 | `static int highwayType(BuildingVisual.Type[] types)` | The highway type's id. |
| 260 | 4 | `static int trackType(BuildingVisual.Type[] types)` | The first railway line type's id. |
| 266 | 10 | `static CityMap gatewayCity(BuildingVisual.Type[] types, long highway, long track)` | A square city on the default world's dry place with `highway` highways and `track` railway lines, its gateway found. |
| 278 | 14 | `static int bestRun(Gateways.Ground ground, long ci, long cj)` | The longest run of land cells out from a cell, over every bearing - the harness's own look at the same ground. |
| 294 | 54 | `static void spineCase(int gateway, String toward, String opposite, boolean vertical, long siteX, long siteY, long cell)` | Lays a fresh spine toward `gateway` on a square box and proves the arm order: the toward arm first, the opposite arm only when it waits, and the opposite arm taken back first. |
| 349 | 275 | `public static void main(String[] args)` |  |

### AP2: a link's search keeps every tile it reads (lines 625-794)

| line | len | member | says |
|---:|---:|---|---|
| 628 | 17 | `static long[][] onePlotATile(CityRuns.Ground g)` | One owned plot of every owned tile of the ground's box, in the order the tiles lie (rows from the north-west). |
| 647 | 5 | `static int[] pass(CityRuns.Ground g, long[][] plots)` | What the ground reads at each plot, in order. |
| 654 | 7 | `static int[] wholeTile(CityRuns.Ground g, long tx, long ty)` | What the ground reads at every plot of tile (tx, ty), row by row. |
| 662 | 118 | `static void theLinksTiles()` |  |
| 785 | 4 | `static boolean sameWay(CityRuns.LinkWay a, CityRuns.LinkWay b)` | Two planned ways are one way: the same start, line and legs (null, no way, is one only with null). |
| 790 | 4 | `static boolean allOwned(int[] v)` |  |

### SPD1-L (AP3): a link's search that found no way is kept with what it read (lines 795-1232)

| line | len | member | says |
|---:|---:|---|---|
| 807 | 46 | **type** `static final class FillGround implements CityRuns.Ground` | A ground owned in rectangles bought one after another (as the city's LandGrid has its fills), -1 outside them. |
| 808 | 1 | **type** `record Mark(FillGround of, int fills, long stamp)` _(in GatewayCheck.FillGround)_ |  |
| 814 | 4 | `FillGround fill(long x0, long y0, long x1, long y1)` _(in GatewayCheck.FillGround)_ |  |
| 819 | 4 | `public int at(long x, long y, int dir)` _(in GatewayCheck.FillGround)_ |  |
| 824 | 3 | `public long version()` _(in GatewayCheck.FillGround)_ |  |
| 828 | 11 | `public long[] box()` _(in GatewayCheck.FillGround)_ |  |
| 840 | 3 | `public Object mark()` _(in GatewayCheck.FillGround)_ |  |
| 844 | 8 | `public boolean unchangedWithin(Object mark, long x0, long y0, long x1, long y1)` _(in GatewayCheck.FillGround)_ |  |
| 855 | 14 | **type** `static final class TwoPieces implements CityRuns.Pieces` | The highways' two pieces: x below `splitX` is piece 0, the rest piece 1, whose weight (1000 against 1) draws almost every plot dealt. |
| 859 | 4 | `TwoPieces(long splitX, long[] hub0, long[] hub1)` _(in GatewayCheck.TwoPieces)_ |  |
| 864 | 1 | `public int count()` _(in GatewayCheck.TwoPieces)_ |  |
| 865 | 1 | `public int pieceOf(long x, long y)` _(in GatewayCheck.TwoPieces)_ |  |
| 866 | 1 | `public long weight(int p)` _(in GatewayCheck.TwoPieces)_ |  |
| 867 | 1 | `public long[] hub(int p)` _(in GatewayCheck.TwoPieces)_ |  |
| 874 | 34 | **type** `static final class Stuck` | One fixture of section 24: highways laid from the founding site on a big ground (as spineCase lays them), and a small ground of its own, a square round the site, that the link of `piece` is searched on: no line is wit... |
| 882 | 10 | `Stuck(boolean two, int piece)` _(in GatewayCheck.Stuck)_ |  |
| 894 | 3 | `void lay(long highway, long track)` _(in GatewayCheck.Stuck)_ | The runs laid to `highway` and `track` plots on the big ground. |
| 898 | 1 | `CityRuns.Net hw()` _(in GatewayCheck.Stuck)_ |  |
| 899 | 1 | `CityRuns.Net rail()` _(in GatewayCheck.Stuck)_ |  |
| 900 | 1 | `long[] hub()` _(in GatewayCheck.Stuck)_ |  |
| 903 | 4 | `CityRuns.KeptSearch kept()` _(in GatewayCheck.Stuck)_ | The piece's kept search, or null. |
| 910 | 1 | **type** `record Opened(boolean opened, long searched, long held, boolean agrees)` | What one openLink() did: whether it opened a way, how many searches it ran, how many it held, and whether its answer is the bare search's (null for no way; else the way it laid). |
| 913 | 5 | `static long mostOf(CityRuns.Ground g, long[] hub)` | linkWay()'s `most` as openLink() works it out: the districts from the hub to the farthest edge of the ground's box, and one more. |
| 920 | 8 | `static boolean laidWay(CityRuns.Net hw, CityRuns.LinkWay w)` | Whether the last corridor, interchange and arm of the net are the way w laid by openLink(). |
| 930 | 8 | `static Opened open(Stuck k)` | openLink() for the fixture's piece, with the bare search (linkWay(), the same `most`) run first for what it should answer. |
| 940 | 10 | `static Stuck stuckFixture(String what, boolean two, int piece)` | A fresh fixture, labelled `what`: its first search finds no way and is kept, and a second with nothing moved is held. |
| 952 | 4 | `static boolean coverMoved(CityRuns.Net n, CityRuns.KeptSearch ks, boolean own)` | Whether net n's own state in the kept box differs from what the kept search read: its cover there. |
| 957 | 11 | `static void keptLinkSearch()` |  |
| 970 | 185 | `static void keptLogic()` | Part A: the logic, on a ground that is rectangles bought one after another. |
| 1157 | 75 | `static void keptRealGround()` | Part B: the city's own ground (CityMap.RunGround): its mark is the land grid's fills, the centre, the shore and the linked landmasses. |

### FX2: the line to the world on land, the label in view, the undrawn highway (lines 1233-1520)

| line | len | member | says |
|---:|---:|---|---|
| 1236 | 5 | `static String armText(CityRuns.Net n, int a)` | An arm as one line of text: its index, heading in degrees and end, or "none". |
| 1247 | 12 | `static int[] fr0Walk(CityMap m, CityRuns.Net n, int a)` | FR0's walk, written out: from net n's arm a's end (the hub while the arm has no steps) along its heading, up to CityMap.DISTRICT plots, to the first plot the city does not own. |
| 1261 | 10 | `static double nearestOnRoute(TrainSchedule.Route r, double x, double y)` | The least distance in plots from (x, y) to the route's polyline (FX5: a rounded route passes by its turns' points). |
| 1273 | 16 | `static int offTrack(World w, CityRuns runs, TrainSchedule.Route r, int[] samples)` | How many of a route's points, read every WORLD_STEP along each leg, lie on neither dry ground nor a plot the railway carries (track, track over a highway, a yard); the points read are in samples[0]. |
| 1297 | 91 | `static void worldLinesOnLand(String what, CityMap m)` | The checks every FX2 fixture runs: each of the map's world lines starts on a dry plot the city does not own, at the end of an arm's track within WORLD_GAP plots of it over the city's own dry ground, and runs out over ... |
| 1390 | 9 | `static long[] coastCounts(BuildingVisual.Type[] types)` | The coast fixture's counts: the shore's town with every track type's count times COAST_TRACK_TIMES and YARDS_ADDED more of each Rail Terminal. |
| 1401 | 39 | `static void coastSection()` | Section 16: the default world's founding site one district north, three districts a side, drawn canonically on its coast. |
| 1448 | 26 | `static void coastMonths()` | Section 16's coast over its months (FX2's "over a real run's months": the played city of MapCheck 1 lays no highway and no track in its 120): the same city from nothing, its counts rising evenly to coastCounts() over ... |
| 1476 | 44 | `static void halifaxSection()` | Section 17: a square city at Jerus's founding site on the Earth, when earth-2.bin is named. |

### the label (section 18) (lines 1521-1582)

| line | len | member | says |
|---:|---:|---|---|
| 1527 | 4 | `static boolean inView(double x, double y, double w, double h)` | Whether a label whose baseline starts at (x, y) lies inside a w x h view by LandMap.WORLD_LABEL_PAD on every side - the harness's own reading of the rule. |
| 1533 | 5 | `static double offPart(double x, double y, double x0, double y0, double x1, double y1)` | How far (x, y) lies from the segment (x0, y0) to (x1, y1), in pixels. |
| 1540 | 15 | `static void labelLeaving(String what, double x0, double y0, double x1, double y1)` | One line leaving the view: FR0's spot clips, and worldLabelAt() puts the label whole inside the view, its baseline's left end on the part, at the first place along it, from FR0's spot back, that fits. |
| 1557 | 25 | `static void labelSection()` | Section 18: LandMap.worldLabelAt() on pure fixtures. |

### two lines leaving together (section 20) (lines 1583-1656)

| line | len | member | says |
|---:|---:|---|---|
| 1589 | 4 | `static boolean clearOf(double[] a, double wa, double[] b, double wb, double gap)` | Whether two label boxes (baselines' left ends a and b, widths wa and wb, LABEL_H high above their baselines) are clear of each other by `gap` pixels, across or down - the harness's own reading of the rule. |
| 1595 | 61 | `static void togetherSection()` | Section 20: two world lines leaving together. |

### the highway that reaches no street (section 19) (lines 1657-1798)

| line | len | member | says |
|---:|---:|---|---|
| 1660 | 66 | **type** `static final class BoxFill` | A whole-box fill of a map's runs: the plots from (x0, y0), w x h, their codes and marks. |
| 1665 | 10 | `BoxFill(CityMap m)` _(in GatewayCheck.BoxFill)_ |  |
| 1677 | 3 | `boolean hw(int g)` _(in GatewayCheck.BoxFill)_ | Whether plot index g carries a highway (a railway over one included). |
| 1682 | 5 | `long drawn()` _(in GatewayCheck.BoxFill)_ | Highway plots drawn. |
| 1689 | 7 | `boolean rampOnCellLine(int g)` _(in GatewayCheck.BoxFill)_ | Whether plot g shows a ramp on a cell line: M_RAMP, and its coordinate along the highway (x on a row, y on a column) a multiple of CityRuns.CELL. |
| 1698 | 27 | `long[] pieces()` _(in GatewayCheck.BoxFill)_ | {pieces of highway (8 neighbours), highway plots in a piece with no ramp on a cell line}. |
| 1728 | 3 | `static long modelHighwayPlots(CityMap m)` | The highway plots the model has (its Elevated Highways' plots), as MapCheck counts them. |
| 1733 | 4 | `static boolean hasHighwayLine(CityMap m)` | Whether a map has a world line for the highways. |
| 1739 | 13 | `static void drawnWhole(String what, CityMap m)` | A reaching city's highways as the map draws them: every plot in a piece with a ramp on a cell line, and the drawn plots and the undrawn ones the model's. |
| 1754 | 27 | `static void undrawnSection()` | Section 19: gatewayCity() with highways and no track. |
| 1783 | 5 | `static CityMap readBack(CityMap m, byte[] sidecar, int month)` | A map read back from a sidecar, on the live map's ground, as section 12 reads one. |
| 1790 | 8 | `static boolean sameStops(CityRuns a, CityRuns b)` | Whether every arm of both nets in two runs was last stopped by the same thing (CityRuns.Arm.stoppedBy). |

### the trains where the line to the world is hard to find (section 22, TN1) (lines 1799-1948)

| line | len | member | says |
|---:|---:|---|---|
| 1816 | 73 | `static void trainsWithoutALine()` | Section 22 (TN1, 2026-11-21; Jerus: "trains no longer show up, they used too... |
| 1896 | 52 | `static void coastAcrossASave()` | Section 21 (CC1-M): section 16's coast city built month by month to COAST_SAVED_AT, its sidecar written and read back, and the live map and the one read back reconciled together on to MapCheck.MONTHS and COAST_HELD mo... |

