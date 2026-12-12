# MapLenses.java - 490 lines · 38 methods · 10 constants · interface

`ham/citybuildersim/ui/MapLenses.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> What the plain ground draws over the city for a lens or a page, besides the buildings a page lights (UXM1): the traffic
> lens - every street tinted in the colour of the streets' one flow, and its key - and The chain's call-outs at the town's
> edge, what the town buys abroad and what it sells there, a month.
> 
> <p>WHY. UX21 drew Roads and The chain (study ux19 b, mockups 5 and 6) but not their map: MapView and the console were not
> its files, so Roads' "Traffic on the map" had no lens to open and the chain's figures stopped at the panel's edge. The map
> is the ground every page stands on, and these are the two things on it the player could not see: where the town's roads
> are full, and what crosses its edge.
> 
> <p>AT THE GRAIN THE MODEL HAS. InfrastructureManager keeps one load and one capacity for the city's streets (and the
> highways', which carry their trips at free flow by construction): no street, block or district has a flow of its own. So
> the lens tints every street the one colour the model's own words give it (isCongested(), isStrained()), and its key says
> so: a street-by-street picture, as mockup 5 drew it, would be a figure the model does not have.
> 
> <p>CHEAP. A district's streets are read once a plan of it (CityMap.Drawn's street codes, of a district already planned:
> nothing is planned here; where its plan is let go, its far picture's paved streets, DistrictPicture, the far view's grain) into a picture in the lens's colour, its plots pooled farther out so that a street keeps a pixel,
> a few a frame, and kept while the plan, the colour and the pooling stand; a frame draws one picture a district in view.
> The call-outs' figures are ChainView's, read once a month. Nothing here is drawn per pointer move: the lens and the call-outs change with a month, a page or the view. All of it is
> the FX thread's, as the map is.

**Uses:** [Palette](Palette.md) (47), [CityMap](CityMap.md) (15), [ChainView](ChainView.md) (11), [DistrictPicture](DistrictPicture.md) (9), [DistrictPlan](DistrictPlan.md) (5), [Game](Game.md) (4), [InfrastructureManager](InfrastructureManager.md) (4), [MapFrame](MapFrame.md) (4), [SectorScreen](SectorScreen.md) (4), [BuildScreen](BuildScreen.md) (3), [Money](Money.md) (1), [MapCards](MapCards.md) (1)

**Used by (2):** [MapBench](MapBench.md), [MapView](MapView.md)

## Sections

| line | section |
|---:|---|
| 73 | · the state: the FX thread's |
| 104 | · what the map and the pages ask |
| 171 | THE TRAFFIC LENS |
| 293 | OVER THE MAP: THE KEY AND THE CALL-OUTS |
| 474 | · words measured, once each |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 46 | `MapLenses.MADE_A_FRAME` | `4` | The most districts' street pictures made in one frame: 4 (about a millisecond each); a view with more owes the rest to the frames after. |
| 49 | `MapLenses.STREET_ALPHA` | `0.62` | The streets' tint over the painted ground: 0.62, so the street under it still reads. |
| 56 | `MapLenses.LEAST_PX` | `1` | The fewest screen pixels a street picture's pixel is drawn at: 1. |
| 59 | `MapLenses.MARGIN` | `12, ARROW = 34, PAD = 10` | How far a box keeps from the free map's edges, and from what it points at; how long an arrow is; a box's padding. |
| 62 | `MapLenses.CALLOUT_LINES` | `3` | The lines a call-out lists at most: the rest are counted on one line. |
| 65 | `MapLenses.KEY_HEAD` | `"TRAFFIC · THE STREETS' FLOW", KEY_GRAIN = "one flow for every street: the mo...` | The key's head and the line that says the lens's grain. |
| 68 | `MapLenses.IN_HEAD` | `"In from abroad", OUT_HEAD = "Out to the world"` | The call-outs' heads. |
| 71 | `MapLenses.A_MONTH` | `" a month"` | What follows a call-out's figure, in the words' face: a mono " a month" spreads out. |
| 476 | `MapLenses.WIDTHS` | `new HashMap<>()` |  |
| 477 | `MapLenses.PROBE` | `new Text()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 75 | `private boolean traffic` |  |
| 80 | `private final Map<CityMap.District, Streets> streets` |  |
| 83 | `private CityMap streetsOf` | The map the pictures were read from. |
| 86 | `private double left, foot` | The free part of the map: past the panel on the left, over the console at the foot (BottomConsole.place()). |
| 89 | `private ChainView.Chain chain` | The chain the call-outs say, while The chain is the page beside the map; null otherwise. |
| 92 | `private Game chainGame` | The game and the month the chain was read in: once a month (ChainView reads the month's flows). |
| 93 | `private int chainMonth` |  |
| 96 | `private int districtsTinted, fromPictures` | What the last frame drew (the checks'): the districts tinted and their colour, the key's lines and box, each call-out's lines and box, and the town's box. |
| 97 | `private String tone` |  |
| 98 | `private List<String> keyLines` |  |
| 99 | `private double[] keyBox, inBox, outBox, townBox` |  |
| 102 | `private boolean owed` | Whether more street pictures are owed to frames after this one. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 43 | 448 | **type** `final class MapLenses` | What the plain ground draws over the city for a lens or a page, besides the buildings a page lights (UXM1): the traffic lens - every street tinted in the colour of the streets' one flow, and its key - and The chain's ... |

### the state: the FX thread's (lines 73-103)

| line | len | member | says |
|---:|---:|---|---|
| 78 | 1 | **type** `private record Streets(Object from, WritableImage picture, int argb, int pool)` | A district's streets as a picture, for what it was read from (its plan, a CityMap.Drawn, or where that is let go its far picture, a DistrictPicture), in the colour and the pooling it was made in; null for none with a ... |

### what the map and the pages ask (lines 104-170)

| line | len | member | says |
|---:|---:|---|---|
| 106 | 1 | `boolean traffic()` |  |
| 109 | 6 | `boolean traffic(boolean on)` | The traffic lens on or off: true when it moved. |
| 117 | 6 | `boolean room(double fromLeft, double overFoot)` | The free part of the map from the frame (BottomConsole.place()): true when it moved. |
| 125 | 13 | `boolean chain(Game game, boolean on)` | The call-outs on (The chain beside the map) or off: true when what they say moved. |
| 140 | 14 | `void forget()` | Another city: nothing of the last one's is drawn. |
| 156 | 1 | `boolean owed()` | Whether the frame just drawn left street pictures to make: the map asks for another. |
| 158 | 1 | `int districtsTinted()` |  |
| 160 | 1 | `int fromPictures()` | ...of them, how many from their far pictures, their plans let go. |
| 161 | 1 | `String tone()` |  |
| 162 | 1 | `List<String> keyLines()` |  |
| 163 | 1 | `List<String> inLines()` |  |
| 164 | 1 | `List<String> outLines()` |  |
| 165 | 1 | `double[] keyBox()` |  |
| 166 | 1 | `double[] inBox()` |  |
| 167 | 1 | `double[] outBox()` |  |
| 168 | 1 | `double[] townBox()` |  |
| 169 | 1 | `ChainView.Chain chainShown()` |  |

### THE TRAFFIC LENS (lines 171-292)

| line | len | member | says |
|---:|---:|---|---|
| 176 | 3 | `static String toneOf(InfrastructureManager roads)` | The streets' colour, by the model's own words for its flow: congested red, busy amber, clear green. |
| 181 | 9 | `static List<String> keyLinesOf(InfrastructureManager roads)` | The key's lines: its head, the flow as Roads says it with the model's word, the grain, and the three colours. |
| 192 | 4 | `static boolean tinted(byte code)` | Whether a plan's street code is a street the lens tints: a surfaced street, a seam's and one under a highway; not a track, which the city has bought no road for. |
| 198 | 5 | `static int poolFor(double scale)` | The plots a street picture's pixel pools at a scale (px a plot): 1 near, then 2, 4, 8... |
| 205 | 14 | `static WritableImage picture(CityMap.Drawn plan, int argb, int pool)` | A plan's streets as a picture, a pixel a block of `pool` plots square, the street's where any plot of the block is one, in one colour; null with none. |
| 221 | 14 | `static WritableImage picture(DistrictPicture pic, int argb, int pool)` | A district's far picture's paved streets as a picture (its plan let go): a pixel a block of `pool` plots square, PLOTS_A_PIXEL or more, the street's where any of the picture's pixels in it is PAVED; null with none. |
| 236 | 3 | `private static int argb(Color c)` |  |
| 241 | 51 | `void streets(GraphicsContext gc, MapFrame f, CityMap map, Game game)` | The streets of every district in view, from its plan or, that let go, its far picture, over the ground and under what moves on it. |

### OVER THE MAP: THE KEY AND THE CALL-OUTS (lines 293-473)

| line | len | member | says |
|---:|---:|---|---|
| 298 | 8 | `void over(GraphicsContext gc, MapFrame f, Game game, double[][] edge)` | The traffic lens's key and The chain's call-outs, over everything the map draws of the city. |
| 307 | 25 | `private void key(GraphicsContext gc, List<String> lines, double right, double bottom)` |  |
| 334 | 9 | **type** `record Callout(String head, String figure, List<String[]> rows, String foot)` | A call-out's lines: its head and figure, then up to CALLOUT_LINES rows, and the rest counted. |
| 335 | 7 | `List<String> words()` _(in MapLenses.Callout)_ |  |
| 345 | 8 | `static Callout inOf(ChainView.Chain c)` | What comes in: all the businesses buy abroad, and of it the goods a sector here would make - where the chain breaks - the most abroad first. |
| 355 | 10 | `static Callout outOf(ChainView.Chain c)` | What goes out: all the businesses sell abroad, by the sectors that sell the most of it. |
| 367 | 30 | `private void callouts(GraphicsContext gc, MapFrame f, double[][] edge, double right, double bottom)` | The two call-outs at the city's edge: what comes in on its west, with an arrow in, and what goes out under it, with an arrow out. |
| 399 | 11 | `private static double[] townOn(MapFrame f, double[][] edge)` | The city's edge's box on the screen, {left, top, right, bottom}, or null where it has none. |
| 411 | 1 | `private static double clamp(double v, double lo, double hi)` |  |
| 413 | 8 | `private static double[] sizeOf(Callout c)` |  |
| 422 | 31 | `private static void draw(GraphicsContext gc, Callout c, double x, double y, double[] size)` |  |
| 455 | 7 | `private static void card(GraphicsContext gc, double x, double y, double w, double h)` | A box in the map's cards' look (MapCards): the raised ground, its edge, rounded. |
| 464 | 9 | `private static void arrow(GraphicsContext gc, double x0, double y0, double x1, double y1, Color colour)` | An arrow from one point to another, its head at the second. |

### words measured, once each (lines 474-490)

| line | len | member | says |
|---:|---:|---|---|
| 479 | 11 | `private static double widthOf(String words, Font font)` |  |

