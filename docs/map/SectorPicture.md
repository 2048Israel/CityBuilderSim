# SectorPicture.java - 1,567 lines · 78 methods · 15 constants · model

`ham/citybuildersim/SectorPicture.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> Every other sector's month laid out as a picture, to scale (UX25): what it bought and from whom at the left, one block for
> each kind of its works with its run and the gate one more would fail, the tank of what it made under its sector's roof, and who
> took it at the right - every ribbon one scale in the sector's own measure, tonnes for the seven that make things and dollars
> for the seven whose goods share no unit - and the strip of cells under it. It returns IndustryPicture's own Picture, so one
> painter draws both.
> 
> WHY. SectorScreen.flowCard drew these fourteen sectors as columns of rows with chevrons, and UX24's SectorFlow.sankey as one
> money Sankey with a single block for the plant: no works, no seller, no buyer, no store, no gate. Jerus, 2 December, of Iron &
> Steel's Operations: "You know i also meant this right?", then "Yes full every sector". SectorView holds each sector's figures
> (the steelworks' level of detail) and this lays them out, as IndustryPicture does for the nine and RefineryView for the refinery,
> so that SectorPictureCheck can hold the scale where a harness reads it and not by eye.
> 
> THE FLOW, TRACED (flows()). Every ribbon is one of SectorView's figures: a feed's part (by seller, by the world, by the store)
> split over the kinds that used the good, and over the fleet and the store where it did not go into a recipe; a kind's recipe at
> its run into its good's band in the tank; a band's takers, the world's hatched; and the bands that close each works and each good
> (the recipe's gain and loss, the store, the idle, in money the added value) drawn outlined, so that every block foots. In money
> each kind carries SectorView.share() of the sector's money. A negative money part (Construction's material escalation) runs the
> other way - back out of the works through the tank's "paid back" band to its party, or in from a buyer - and is never a negative
> height.
> 
> THE SCALE is the largest at which every column fits, each ribbon at least Sankey.MIN_PX thick (its figure untouched, and counted
> in hairlines()). A picture whose columns have no room left for ribbons at its height is made taller, never empty.
> 
> Pure: it reads a View (and the Game for the parties' names) and builds nothing in the city.

**Uses:** [IndustryPicture](IndustryPicture.md) (86), [RefineryView](RefineryView.md) (51), [IndustryView](IndustryView.md) (48), [Good](Good.md) (26), [SectorView](SectorView.md) (18), [Game](Game.md) (7), [Sankey](Sankey.md) (5), [Sectors](Sectors.md) (4), [Trade](Trade.md) (4), [SectorFlow](SectorFlow.md) (4), [BuildCard](BuildCard.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (1), [Currency](Currency.md) (1)

**Used by (2):** [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 67 | THE KEYS AND THE DIALS |
| 110 | THE FLOW, TRACED |
| 388 | THE PICTURE |
| 515 | · · the nodes, by column |
| 536 | · · the height: the columns' own room, then what the labels need |
| 543 | · · one scale: the largest at which every column fits |
| 560 | · · where each column stands |
| 575 | · · the ribbons, each from its node's right edge to the next column's left, in the order of the other end |
| 614 | · · the headings and the line of power |
| 647 | · · the sources: their bars' tips and edges, their labels spread apart |
| 668 | · · the works: a block for each kind, filled to its run; the small nodes |
| 708 | · · the tank: its roof, its bands, the closing bands outlined at its foot |
| 743 | · · the takers: their labels spread apart |
| 781 | · the ribbons' edges |
| 827 | THE WORDS |
| 1254 | · the ribbons' tips |
| 1283 | · the foot |
| 1383 | THE STRIP: A CELL FOR EACH KIND OF WORKS, THE FEEDS, WHAT WAS SOLD, THE POWER, THE TANK, THE ADDED VALUE |

## Enum constants

| line | constant | says |
|---:|---|---|
| 115 | `SectorPicture.Style.SOLID` |  |
| 115 | `SectorPicture.Style.HATCHED` |  |
| 115 | `SectorPicture.Style.DASHED` |  |
| 115 | `SectorPicture.Style.OUTLINED` |  |
| 115 | `SectorPicture.Style.STORED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 72 | `SectorPicture.WORKS_MOST` | `6` | The most kinds of works drawn as blocks of their own; the rest are one block, "+n more kinds". |
| 75 | `SectorPicture.FLEET` | `"fleet", INTO_STORE = "into-pantry", FROM_STORE = "from-store"` | The works' small nodes at the foot of their column: the fleet's diesel and vans, a feed bought past what the recipe took ("Into the store"), a sale out of last month's store. |
| 78 | `SectorPicture.WORLD` | `"WORLD", NONE = "NONE", STORE = "STORE", CAPTIVE = "CAPTIVE", GAIN = "GAIN", ...` | The parties a node can stand for besides a sector's key, the households and the city. |
| 81 | `SectorPicture.LOSS` | `"LOSS", IDLE = "IDLE", BACK = "BACK"` | The tank's closing bands: the recipe's loss, the idle recipe, money paid back on an input, the inputs past the sales. |
| 84 | `SectorPicture.MORE` | `"more", SECTOR = "sector"` | The block of the kinds past WORKS_MOST, and the one block of a sector with flows and no template. |
| 87 | `SectorPicture.DUST_TONNES` | `1e-3, DUST_MONEY = SectorView.CENT` | The least a ribbon is worth drawing: a kilogram, and a cent (rounding dust is not a part). |
| 90 | `SectorPicture.PARTY_GAP` | `12, SMALL_GAP = 32` | The gap between the sources and between the takers (labels are spread apart over it), and over a small node: its name and its figure. |
| 93 | `SectorPicture.SPARE` | `120` | The room a column must keep for its ribbons once its gaps and its least are spent, else the picture is made taller. |
| 96 | `SectorPicture.FIGURE_SLOT` | `72` | The room a taker's figure has at the right of its name (wider than IndustryPicture's 56: "0.02 vans"). |
| 99 | `SectorPicture.RUN_FILL` | `"#27456b"` | A works' fill to its run. |
| 102 | `SectorPicture.OUTLINE_OPACITY` | `.14, DASH_OPACITY =.3` | The opacity of an outlined ribbon (a closing band) and of a dashed one (no party recorded). |
| 105 | `SectorPicture.DASHES` | `24` | The pieces a dashed ribbon's edge is cut into: every other one is drawn. |
| 108 | `SectorPicture.NEUTRAL` | `RefineryView.TEXT_3` | A service or a work row's colour: the picture's quiet text. |
| 1388 | `SectorPicture.ROW_COLOURS` | `{ "#4cc2b4", "#6fa8dc", "#c9b68f", "#e08a4a", "#a58fd9", "#d9af37", "#8fb3e0"...` | The colours of the added value's rows, in turn. |
| 1391 | `SectorPicture.ROWS_MOST` | `5` | The most rows an added-value cell holds; the smallest past it are one row, "n more rows". |

## Fields (state)

| line | field | says |
|---:|---|---|
| 405 | `final String key` |  |
| 406 | `double gap` |  |
| 407 | `final double least` |  |
| 408 | `final List<Flow> in` |  |
| 409 | `double x, y, w, h, inAt, outAt` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 63 | 1505 | **type** `public final class SectorPicture` | Every other sector's month laid out as a picture, to scale (UX25): what it bought and from whom at the left, one block for each kind of its works with its run and the gate one more would fail, the tank of what it made... |
| 65 | 1 | `private SectorPicture()` |  |

### THE KEYS AND THE DIALS (lines 67-109)

### THE FLOW, TRACED (lines 110-387)

| line | len | member | says |
|---:|---:|---|---|
| 115 | 1 | **type** `enum Style` | How a ribbon is drawn: plain, hatched (the world's), dashed (no party recorded), outlined (a closing band), or out of / into the store. |
| 128 | 1 | **type** `record Flow(String from, String to, Good good, String what, double units, double drawn, double money, Style...` | One ribbon before it is laid out. |
| 131 | 5 | **type** `record Block(String key, List<Works> kinds)` | A block of the works' column: one kind, a kind past WORKS_MOST ("+n more kinds"), or a sector's one block with no template. |
| 132 | 1 | `long standing()` _(in SectorPicture.Block)_ |  |
| 133 | 1 | `long onSite()` _(in SectorPicture.Block)_ |  |
| 134 | 1 | `Works first()` _(in SectorPicture.Block)_ |  |
| 138 | 7 | `static int partyRank(String who)` | A sector or party key's place in a column: the sectors in Sectors.KEYS' order, the households, the city, then any other party. |
| 147 | 8 | `static String partyOf(Part p)` | Where a part stands as a source or a taker: its party's key, NONE for a part no one is recorded for, WORLD, CAPTIVE or STORE. |
| 157 | 8 | `static Style styleOf(String who)` | How the ribbons of a party are drawn: the world's hatched, no one's dashed, the store's pale. |
| 167 | 3 | `static String colourOf(Good g)` | A good's colour; a service or a work row's the picture's quiet one. |
| 172 | 15 | `static List<Block> blocks(View v)` | The kinds of works drawn, as blocks: each built kind, in the sector's order, the smallest past WORKS_MOST one block. |
| 189 | 3 | `public static String worksKey(BuildingsTemplate t)` | A works' node key: "works:<template id>", "works:sector" for the block with no template. |
| 194 | 4 | `static String blockOf(List<Block> blocks, Works w)` | The key of the block a kind is drawn in. |
| 200 | 3 | `public static String bandKey(Good g, String name)` | A band's node key in the tank: "band:<good name>", a work row's name, or LOSS, IDLE, BACK, SHORT. |
| 205 | 8 | `static List<Flow> flows(View v)` | The ribbons of a month, in the order they are drawn and tipped (deterministic); empty with nothing to draw. |
| 215 | 5 | `private static void add(List<Flow> out, String from, String to, Good g, String what, double units, double drawn, double money, ...` | Adds one ribbon if it is more than dust. |
| 222 | 3 | `static String lower(Good g)` | A good's name in words. |
| 227 | 7 | `static Band productStore(View v, Good g)` | The "Into the store" band of a product (what it made past what it sold), among a good's closing bands; null if it has none. |
| 236 | 85 | `private static void goodsFlows(View v, List<Block> blocks, List<Flow> out)` | The goods' picture: the recipes in tonnes, each good closed with its store, the fleet and the recipe's gain and loss. |
| 323 | 5 | `private static double kindsMake(Block b, Good g)` | The tonnes a block makes of a good, at the run. |
| 330 | 57 | `private static void moneyFlows(View v, List<Block> blocks, List<Flow> out)` | The money picture: each kind carries SectorView.share() of every feed and every product; the added value closes each kind. |

### THE PICTURE (lines 388-780)

| line | len | member | says |
|---:|---:|---|---|
| 404 | 13 | **type** `private static final class N` | A node while the picture is laid out: its key, the gap over it, the least it is drawn, the ribbons into and out of it, and where it stands. |
| 410 | 5 | `N(String key, double gap, double least)` _(in SectorPicture.N)_ |  |
| 415 | 1 | `double right()` _(in SectorPicture.N)_ |  |
| 419 | 5 | `private static N node(Map<String, N> nodes, String key)` | A node by its key, made with the gap its column leaves over it. |
| 426 | 6 | `private static double heightOf(N n, double k)` | A node as tall as the thicker of its two sides: every ribbon at least Sankey.MIN_PX, the node at least its least. |
| 434 | 5 | `private static double columnHeight(List<N> column, double k)` | A column's height at a scale: its gaps and its nodes. |
| 441 | 4 | `private static boolean fits(List<List<N>> columns, double[] rooms, double k)` | Whether every column fits its room at a scale. |
| 447 | 14 | `private static void stack(List<N> column, double x, double w, double mid)` | A column's nodes stacked from the top, centred on `mid`. |
| 463 | 12 | `static int sourceRank(String key)` | A source's place in its column: the sectors in Sectors.KEYS' order, the households, the city, then no seller, its own works, the store, the world, the recipes' gain, the added value. |
| 477 | 11 | `static int takerRank(String key)` | A taker's place: the parties as the sources', then no buyer, its own works, the world, the store, the inputs past its sales. |
| 490 | 7 | `private static List<N> column(Map<String, N> nodes, String prefix, java.util.function.ToIntFunction<String> rank)` | The nodes of one column, those whose keys start with the prefix, in a rank's order. |
| 499 | 274 | `public static Picture picture(Game game, View v, double width, double height)` | The picture of `v` at a width and a height (pure); empty when there is no month to draw. |
| 775 | 5 | `private static double sumDrawn(List<Flow> flows)` | What a list of ribbons comes to, in the picture's measure. |

### the ribbons' edges (lines 781-826)

| line | len | member | says |
|---:|---:|---|---|
| 784 | 5 | `private static double[] along(double x1, double y1, double x2, double y2, double t)` | A point on a ribbon's edge, from (x1, y1) to (x2, y2) with its handles at the middle x (RefineryView's band()), t from 0 to 1. |
| 791 | 4 | `private static String edges(double x1, double a0, double a1, double x2, double b0, double b1)` | A ribbon's outline: both its edges, as SVG's absolute M, C, L and Z. |
| 797 | 9 | `private static void dashed(List<Line> lines, double x1, double a0, double a1, double x2, double b0, double b1, String colour)` | A ribbon's two edges as dashes: every other piece of each, in the ribbon's colour. |
| 808 | 4 | `private static String partyKey(String who)` | A party's key for an icon: the sector's key, null for any other. |
| 814 | 12 | `private static Icon icon(String who, boolean source)` | A node's icon: a sector's, the households', the city's, the world's (a ship in, a globe out), the store's. |

### THE WORDS (lines 827-1253)

| line | len | member | says |
|---:|---:|---|---|
| 832 | 9 | `static String fit(String text, Face face, double size, double slot)` | `text` as it is, or cut with an ellipsis where it would run past its slot (IndustryPicture.widthOf()'s bound); "" where no room is left. |
| 843 | 4 | `static String fitOne(double slot, Face face, double size, String...candidates)` | The first of the candidates that fits its slot, else the last one cut to it. |
| 849 | 13 | `public static String headWords(View v)` | The card's heading, by the roof over the tank (the mockups'): "THE PLANTS THIS MONTH", "THE KITCHENS THIS MONTH". |
| 864 | 3 | `public static String subWords(View v)` | ...and its line: where the picture runs from and its scale's measure. |
| 874 | 15 | `public static String emptyWords(View v)` | What the card says when there is no month to draw: nothing standing, or in goods a month not yet run since the city was loaded. |
| 891 | 13 | `static String worksHead(View v)` | The works' heading: the roof's word. |
| 906 | 4 | `static String party(Game game, String who)` | A party in the city by name, its first letter a capital: a sector's label, "The households", "The city". |
| 912 | 7 | `static String qty(Good g, double units)` | A good's quantity in its own unit, whole from a hundred to a million: "12.0 t", "0.12 t", "148 cars", "78,000 kg", "2,406 t". |
| 921 | 4 | `static String qtyTonnes(Good g, double units)` | A good's quantity in its own unit and, where that is not tonnes, the tonnes the picture draws it in: "78,000 kg = 78.0 t", "0.14 vans = 0.41 t", "2,406 t". |
| 927 | 12 | `public static String scaleWords(IndustryPicture.Picture p)` | The picture's scale in words, three significant figures: "10 px of ribbon = 3.04 t", "= 0.312 t", "= $303", "= $1.01k"; "" where nothing is drawn. |
| 941 | 6 | `private static String threeWords(double x)` | A positive number to three significant figures: "3.04", "0.312", "30.4", "303"; whole and grouped from a thousand ("2,406"). |
| 948 | 3 | `private static double threeFigures(double x)` |  |
| 953 | 6 | `static String tonnesWords(double t)` | A quantity of tonnes, three figures: "0.84 t", "15.3 t", "2,406 t". |
| 961 | 3 | `static String measure(View v, double drawn)` | A quantity in the picture's measure: tonnes in goods, money in money. |
| 966 | 11 | `static String gateKind(BuildCard.GateKind k)` | The first gate a kind fails, in a word. |
| 979 | 4 | `public static String oneMoreWords(BuildCard.Investors i)` | One more of a kind in a word: the gate it fails first, or that it passes every gate; "" for a block with no template. |
| 985 | 13 | `static String gateSentence(BuildCard.Investors i)` | One more of a kind in a sentence, for the pointer: the gate and why, the investors' word, their estimate. |
| 1000 | 5 | `static String blockName(View v, Block b)` | A block's name over its box: "Meat Works ×4"; a kind only on site its name alone; the block of the rest "+3 more kinds"; a sector's own block the sector's name. |
| 1007 | 8 | `static String runWords(Block b)` | ...its run: "runs 55%", "idle", "2 on site", with those on site beside it and the gate that binds. |
| 1017 | 47 | `static String nodeName(Game game, View v, String key)` | A node's name: a party's, "Bought abroad", the closing bands', a kind's, a band's. |
| 1066 | 5 | `static String gainName(View v)` | What the gain node is called: the recipes' own gain ("Gained in the recipe", "From the ground"), else what was made past the recipe. |
| 1073 | 3 | `private static boolean closingNode(String key)` | Whether a node is a closing band's, with no good and no party (the gain, the added value, the inputs past the sales, the loss). |
| 1078 | 12 | `private static List<Object[]> items(List<Flow> side)` | A side of a node, its ribbons' goods grouped: what each is, its units, its drawn and its money, the largest first. |
| 1095 | 12 | `static List<String> itemParts(View v, N n, boolean leaving, boolean figured)` | The goods a node passed, the largest first, each with its own unit in goods: "crops 12.0 t", "drinks 78,000 kg" (a closing band's: its figure). |
| 1109 | 3 | `static String itemsWords(View v, N n, boolean leaving)` | ...as one line, beside its tonnes: "crops 12.0 t, meat 0.12 t". |
| 1114 | 7 | `static String fitList(List<String> parts, Face face, double size, double slot)` | A list as long as its slot allows: the first n items and "+k" for the rest, as many as fit, else the first cut to the slot. |
| 1123 | 6 | `static String nodeMoney(View v, N n, boolean leaving)` | A node's money, what its ribbons carried; "" for none, or for a closing band's (its figure is its list). |
| 1131 | 3 | `static String nodeFigure(View v, N n)` | A taker's figure: all it took in the picture's measure, in goods the tonnes (its own units are in its line under the name). |
| 1136 | 8 | `static String[] bandNames(String key, String name)` | The words a band may be written in, longest first: the loss in the recipe "Lost in recipe" and "Lost" where its name will not fit; the rest their own. |
| 1146 | 6 | `static String kindName(View v, String key)` | A kind's name with no count, for the foot ("Wire & Cable Works"); any other node its name. |
| 1154 | 3 | `static String bandFigure(View v, N n)` | A band's figure in the tank: what it drew in the picture's measure, in goods the tonnes (its own unit is in its tip). |
| 1159 | 5 | `static String smallLine(View v, N n)` | A small node's line: what it holds. |
| 1166 | 16 | `static String tipItems(View v, List<Flow> side)` | Each good a side of a node carried, for the pointer: "crops 12.0 t ($3.84M), meat 0.12 t". |
| 1184 | 11 | `static String nodeTip(Game game, View v, N n, boolean leaving)` | Under the pointer, a source or a taker: its name and each good it carried. |
| 1197 | 5 | `static String recipeWords(Map<Good, Double> recipe)` | What a recipe's goods come to, at the run: "12.0 t crops, 4.00 t water". |
| 1204 | 21 | `static String worksTip(Game game, View v, Block b)` | Under the pointer, a block of works: each kind's recipe at its run and its gate. |
| 1227 | 26 | `static String bandTip(Game game, View v, N n, Product p)` | Under the pointer, a band in the tank: what was made, what came out of the store, what went into it, who took it. |

### the ribbons' tips (lines 1254-1282)

| line | len | member | says |
|---:|---:|---|---|
| 1257 | 25 | `public static List<String> ribbonTips(Game game, View v, Picture p)` | One tip for each ribbon of `p`, in its order: "Agriculture → Meat Works: crops 12.0 t, $3.84M, 31% of its crops" (in the good's own unit and in tonnes where they differ, the money, its share of the node it leaves). |

### the foot (lines 1283-1382)

| line | len | member | says |
|---:|---:|---|---|
| 1286 | 1 | **type** `public record Hairline(String name, String figure, double amount)` | A band drawn at Sankey.MIN_PX: its words, its figure, what it is. |
| 1289 | 3 | `private static String poss(String name)` | A possessive: "Agriculture's", "the households'". |
| 1294 | 31 | `public static List<Hairline> hairlines(View v, Picture p)` | The bands drawn at Sankey.MIN_PX at the picture's scale, the largest first, each with its figure (the sums are untouched); one for each ribbon. |
| 1327 | 55 | `public static List<String> footWords(View v, Picture p)` | The lines under the picture: the bands drawn at the least width, the books' gap, and the month's notice. |

### THE STRIP: A CELL FOR EACH KIND OF WORKS, THE FEEDS, WHAT WAS SOLD, THE POWER, THE TANK, THE ADDED VALUE (lines 1383-1567)

| line | len | member | says |
|---:|---:|---|---|
| 1394 | 173 | `public static List<Cell> strip(View v)` | The strip's cells (pure), at most IndustryPicture.STRIP_MOST, in a fixed order: each kind of works, the feeds, what was sold, the power and fleet, the tank, the added value; where there are too many the least needed g... |

