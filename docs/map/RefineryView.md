# RefineryView.java - 1,618 lines · 83 methods · 43 constants · model

`ham/citybuildersim/RefineryView.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The refinery's month as a picture (0.7.95, batch O11;
> docs/studies/spec-oil.md 2.12): the crude it ran and where that came from,
> the column's cuts, each conversion unit's run, spread and gate, the products
> and who took them - home, abroad, into the tanks - with the imports beside
> them, and the residue burned; and the pictogram those figures draw, laid out
> to scale.
> 
> WHY. Refining's Operations page drew the refinery as every business is
> drawn (SectorFlow): crude in, nine products out, a ring of the rate. Since
> 0.7.80 a refinery is a campus - crude units cutting the crude, conversion
> units turning the cheap cuts into dear products (RefineryFlow) - and none
> of that showed: not the cuts, not which unit made what, not why a unit
> idles, not the residue burned for want of diesel, not who bought the
> petrol. Jerus's idea, drawn as the research's mockup 1
> (claude/oil-and-ports-research.md 6): crude in on the left, the column
> filled with its cuts, the units, the tank filled by product, the buyers on
> the right, every ribbon to scale. These are its figures and its layout,
> held by a harness (RefineryViewCheck) rather than worked out in the
> screen: the ribbons foot to the flow's litres, the products to the
> production rows, the buyers to the refinery's sales; the screen
> (ui/SectorScreen, OPERATIONS · THE REFINERY) only paints them.
> 
> WHICH MONTH. The flow the month's products were made on, its mix and its
> rate (Refining.monthsFlow(), THE MONTH AS IT RAN), so each product's run
> less what idled is the production row's made, to the bit. The takers are
> the buyers' own rows (Sector.inputRow()): every sector's purchase of a
> product since the month's strike - the forecourts' petrol (Retail), the
> vans' diesel, the lubricants, the builders' bitumen - and the railway's
> diesel, drawn at the top of the month before the strike clears its row,
> from its own record of the haul (Freight.getFuelLitres()). The crude is the
> month's run, credited to where the month's crude was bought (crude's
> clearing, GoodsMarket.getTrades()). After a load nothing is counted until
> a month runs: the rows are not saved (SectorFlow's rule), and nor is the
> month's flow.
> 
> Pure: it reads the city and changes nothing (the planner's appraisals of
> one more unit are the build card's reads).

**Uses:** [Good](Good.md) (71), [Refining](Refining.md) (19), [RefineryFlow](RefineryFlow.md) (8), [BuildingsTemplate](BuildingsTemplate.md) (7), [SpreadPlanner](SpreadPlanner.md) (6), [Sector](Sector.md) (4), [Deposit](Deposit.md) (4), [Formats](Formats.md) (4), [Freight](Freight.md) (3), [Game](Game.md) (2), [Sectors](Sectors.md) (2), [GoodsMarket](GoodsMarket.md) (2), [Trade](Trade.md) (2), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [Oil](Oil.md) (1), [Haulage](Haulage.md) (1), [Retail](Retail.md) (1), [Currency](Currency.md) (1)

**Used by (18):** [ChainPictureCheck](ChainPictureCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HousingPicture](HousingPicture.md), [HousingViewCheck](HousingViewCheck.md), [IndustryPicture](IndustryPicture.md), [IndustryView](IndustryView.md), [IndustryViewCheck](IndustryViewCheck.md), [KeptCheck](KeptCheck.md), [KeptTextBench](KeptTextBench.md), [KeptTextCheck](KeptTextCheck.md), [OilView](OilView.md), [OilViewCheck](OilViewCheck.md), [RefineryCheck](RefineryCheck.md), [RefineryViewCheck](RefineryViewCheck.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorView](SectorView.md)

## Sections

| line | section |
|---:|---|
| 70 | THE FIGURES |
| 277 | · · the units, and one more of each kind weighed |
| 295 | · · the crude: where it was bought, the run credited to it |
| 322 | · · who took the products, off their own rows |
| 359 | · · each product's month |
| 383 | · · the buyers, in BuyerKind's order |
| 460 | THE FLOW, TRACED: which cut went through which unit into which product |
| 544 | THE PICTURE (mockup 1, 2.12's "ribbons to scale") |
| 617 | · the colours (mockup 1's, on the card's raised ground) |
| 824 | · · what each column holds |
| 873 | · · the sources, and the crude into the column |
| 894 | · · the column |
| 904 | · · the units' columns: each unit, each band through them, the furnaces |
| 932 | · · the tank: made, out of the tanks, imported |
| 971 | · · the takers |
| 982 | · · the ribbons through the refinery: each link a hop, or two through its band |
| 1025 | · · the tank's takers: each product's band to its takers, out of the tanks and landed, each taker's own |
| 1064 | · · the nodes over the ribbons |
| 1295 | THE WORDS |
| 1564 | THE STRIP: THIS MONTH, BY PRODUCT |

## Enum constants

| line | constant | says |
|---:|---|---|
| 91 | `RefineryView.SourceKind.LAND_WELLS` |  |
| 91 | `RefineryView.SourceKind.PLATFORMS` |  |
| 91 | `RefineryView.SourceKind.RESERVE` |  |
| 91 | `RefineryView.SourceKind.IMPORTED` |  |
| 91 | `RefineryView.SourceKind.TANK_FARM` |  |
| 129 | `RefineryView.BuyerKind.CARS` |  |
| 129 | `RefineryView.BuyerKind.VANS` |  |
| 129 | `RefineryView.BuyerKind.RAIL` |  |
| 129 | `RefineryView.BuyerKind.FACTORIES` |  |
| 129 | `RefineryView.BuyerKind.ROADS` |  |
| 129 | `RefineryView.BuyerKind.SECTOR` |  |
| 129 | `RefineryView.BuyerKind.TANKS` |  |
| 129 | `RefineryView.BuyerKind.IDLED` |  |
| 129 | `RefineryView.BuyerKind.ABROAD` |  |
| 682 | `RefineryView.Face.SANS` |  |
| 682 | `RefineryView.Face.SANS_MEDIUM` |  |
| 682 | `RefineryView.Face.SANS_STRONG` |  |
| 682 | `RefineryView.Face.MONO` |  |
| 682 | `RefineryView.Face.MONO_STRONG` |  |
| 685 | `RefineryView.Align.START` |  |
| 685 | `RefineryView.Align.MIDDLE` |  |
| 685 | `RefineryView.Align.END` |  |
| 688 | `RefineryView.Icon.WELL` |  |
| 688 | `RefineryView.Icon.PLATFORM` |  |
| 688 | `RefineryView.Icon.RESERVE` |  |
| 688 | `RefineryView.Icon.TANKER` |  |
| 688 | `RefineryView.Icon.TANK` |  |
| 688 | `RefineryView.Icon.CAR` |  |
| 688 | `RefineryView.Icon.LORRY` |  |
| 688 | `RefineryView.Icon.TRAIN` |  |
| 688 | `RefineryView.Icon.FACTORY` |  |
| 688 | `RefineryView.Icon.ROAD` |  |
| 688 | `RefineryView.Icon.SECTOR` |  |
| 688 | `RefineryView.Icon.GLOBE` |  |
| 688 | `RefineryView.Icon.IDLE` |  |
| 688 | `RefineryView.Icon.UNIT` |  |
| 688 | `RefineryView.Icon.FLAME` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 75 | `RefineryView.TANK_ORDER` | `{ Good.LPG, Good.NAPHTHA, Good.PETROL, Good.JET, Good.DIESEL, Good.LUBRICANTS...` | The products in the tank's order, top to bottom: light to heavy, as the column's cuts boil (mockup 1), and the coker's coke last. |
| 79 | `RefineryView.COLUMN` | `{ Stream.GAS, Stream.LIGHT_NAPHTHA, Stream.HEAVY_NAPHTHA, Stream.KEROSENE, St...` | The straight-run cuts the column holds, top to bottom: the slate's CUT_ order; the heavy crude's residue is drawn as the residue's. |
| 83 | `RefineryView.LITRES_A_TONNE_DRAWN` | `RefineryFlow.RESIDUE_LITRES_PER_TONNE` | Litres a tonne of bitumen and coke are drawn at: the residue's, RefineryFlow.RESIDUE_LITRES_PER_TONNE - the weight the flow strikes them at, so a unit's ribbons balance to the litre. |
| 183 | `RefineryView.End.FURNACES` | `new End(null, null, null)` | The furnaces, where the residue no unit takes is burned: an end with no cut, unit or product. |
| 564 | `RefineryView.HEIGHT` | `404` | The picture's height on the page (mockup 1's 404 px at 1,389 x 868). |
| 567 | `RefineryView.LEAST_WIDTH` | `1000` | The least width it is laid out at: a second rank's line of words fits before the tank (the 1,280 window's card is about 1,094). |
| 570 | `RefineryView.TOP` | `64` | Room above the columns for their headings: three lines over the column. |
| 573 | `RefineryView.PAD` | `4` | ...and the margin under and over what the columns hold. |
| 576 | `RefineryView.SOURCE_ZONE` | `182` | The sources' room at the left: an icon, three lines of words and the bar at its right edge. |
| 579 | `RefineryView.SOURCE_W` | `10` | The sources' bar. |
| 582 | `RefineryView.BUYER_ZONE` | `236` | The takers' room at the right: the bar, an icon, a name and its figure, a line of words. |
| 585 | `RefineryView.BUYER_W` | `12` | The takers' bar. |
| 588 | `RefineryView.COLUMN_W` | `82` | The column's width (mockup 1's 82). |
| 591 | `RefineryView.UNIT_W` | `56` | A unit's box (mockup 1's 66, narrower for the second rank beside the first). |
| 594 | `RefineryView.TANK_W` | `140` | The tank's width: a product's name and its figure inside its band, and a block's line under it. |
| 597 | `RefineryView.COLUMN_AT` | `.10, FIRST_RANK_AT =.29, SECOND_RANK_AT =.42, TANK_AT =.69` | Where the column, each rank of units and the tank stand, as a share of the room between the sources' bar and the takers': a rank's line of words fits between its box and the tank. |
| 600 | `RefineryView.UNIT_GAP` | `18` | The gap over a unit's box: its line of words (mockup 1's 18). |
| 603 | `RefineryView.PASS_GAP` | `3` | The gap between bands that run through the units' columns, and between a column's bands of different ends. |
| 606 | `RefineryView.SOURCE_GAP` | `26, BUYER_GAP = 12, BLOCK_GAP = 22` | The gap between the sources, between the takers, and between the tank's blocks (made, from the tanks, imported). |
| 609 | `RefineryView.LABEL_SPACING` | `33` | The least a taker's label centre stands from the next (mockup 1's 33). |
| 612 | `RefineryView.WORDS_IN_BAND` | `11` | The least band a word is written in: a cut's name in the column, a product's in the tank. |
| 615 | `RefineryView.LEAST_NODE` | `1.5` | The least a node is drawn, so a trickle shows. |
| 620 | `RefineryView.GROUND` | `"#152130"` | The ground the picture sits on: the card's (ui/Palette.RAISED), and a word's halo. |
| 622 | `RefineryView.CAP` | `"#101924"` | A roof, a cap, a dome. |
| 624 | `RefineryView.FRAME` | `"#3a4f6a"` | Their edges, and the column's and the tank's frame. |
| 626 | `RefineryView.CRUDE` | `"#a07d4a"` | Crude, in a ribbon and a source's bar. |
| 628 | `RefineryView.UNIT_FILL` | `"#1b2a3d", UNIT_EDGE = "#4a6283"` | A unit's box and its edge. |
| 630 | `RefineryView.FURNACE_FILL` | `"#2a1f1a", FURNACE_EDGE = "#6b4a3a", FLARE = "#ffb454"` | The furnaces' box and its edge, and the flare. |
| 632 | `RefineryView.TEXT` | `"#e6edf3", TEXT_2 = "#a9b8c9", TEXT_3 = "#8496ab"` | The words: the head's, the body's, the faint. |
| 634 | `RefineryView.HOT` | `"#e3b341"` | A word that something is imported. |
| 636 | `RefineryView.ON_BAND` | `"#0b1118"` | The words on a pale band. |
| 1233 | `RefineryView.AFTER_UNIT_GAP` | `6` | The gap under a unit's box before a band runs on. |
| 1236 | `RefineryView.BLOCK_WORDS` | `16` | The room under each of the tank's blocks for its line ("IMPORTED" and its litres): its baseline 13 px under, and the line's descent. |
| 1239 | `RefineryView.IMPORT_EDGE` | `"#5a6d84"` | The edge of the tank's imported block (mockup 1's). |
| 1242 | `RefineryView.FURNACE_WORDS` | `"burned %s · no diesel to cut it"` | The furnaces' line under their name. |
| 1245 | `RefineryView.NO_UNITS` | `"NO CONVERSION UNIT · EACH CUT SOLD AS IT IS"` | The units' heading when none stands. |
| 1248 | `RefineryView.FIGURE_IN_BAND` | `46` | The room a product's figure has at the right of its band in the tank. |
| 1251 | `RefineryView.BLOCK_FIGURE` | `52` | ...and a block's litres at the right of its line under it. |
| 1254 | `RefineryView.FIGURE_ROOM` | `58` | The room a figure has at the right of a band or a taker's name. |
| 1525 | `RefineryView.LIST_MOST` | `3` | The most products a taker's line names before "and more". |
| 1577 | `RefineryView.STRIP_HEAD` | `"THIS MONTH, BY PRODUCT"` | The strip's heading words. |
| 1580 | `RefineryView.STRIP_WORDS` | `"litres(M a million, k a thousand), bitumen and coke in tonnes · bar: taken h...` | ...and its line. |
| 1598 | `RefineryView.CELL_LINES` | `{ "made here", "imported", "exported", "tanks", "price here" }` | The strip's line names, in a cell's order. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 782 | `final double x, w` |  |
| 783 | `double y, h, inAt, outAt` |  |
| 1211 | `final Node from, to` |  |
| 1212 | `final double h` |  |
| 1213 | `final String c0, c1` |  |
| 1214 | `double a0, b0` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 58 | 1561 | **type** `public final class RefineryView` | The refinery's month as a picture (0.7.95, batch O11; docs/studies/spec-oil.md 2.12): the crude it ran and where that came from, the column's cuts, each conversion unit's run, spread and gate, the products and who too... |
| 60 | 1 | `private RefineryView()` |  |
| 63 | 6 | `public static double runOf(View v, BuildingsTemplate template)` | A building kind's run as a fraction of its feed nameplate (UX26), read from this month's View. |

### THE FIGURES (lines 70-459)

| line | len | member | says |
|---:|---:|---|---|
| 86 | 3 | `public static double litresOf(Good g, double units)` | A product's units as litres for the picture: a litre good's own, a tonne of bitumen or coke at LITRES_A_TONNE_DRAWN. |
| 91 | 1 | **type** `public enum SourceKind` | Where a part of the month's crude came from. |
| 103 | 4 | **type** `public record Source(SourceKind kind, long count, double bought, double tonnes, double[] grades)` | A part of the month's run, by where it was bought. |
| 105 | 1 | `public double litres()` _(in RefineryView.Source)_ | The run's litres credited to it. |
| 122 | 5 | **type** `public record Unit(Kind kind, long standing, long onSite, double feed, double run, double share, double spr...` | One kind of conversion unit, all its buildings together. |
| 125 | 1 | `public boolean idle()` _(in RefineryView.Unit)_ | Whether it stood and took nothing: no feed spare, or a spread of nothing or less - or, since 0.7.105, a month the crude units ran nothing (Refining's THE RUN), which the picture does not draw. |
| 129 | 1 | **type** `public enum BuyerKind` | Who took a product. |
| 140 | 16 | **type** `public record Buyer(BuyerKind kind, String sector, Map<Good, Double> local, Map<Good, Double> imported)` | A taker of the month's products. |
| 142 | 1 | `public double of(Good g)` _(in RefineryView.Buyer)_ | Units of one product it took, home and abroad. |
| 144 | 5 | `public double litres()` _(in RefineryView.Buyer)_ | ...and all it took, as the picture's litres (litresOf()). |
| 150 | 5 | `public double importedLitres()` _(in RefineryView.Buyer)_ | ...of it imported, as litres. |
| 170 | 9 | **type** `public record Product(Good good, double run, double made, double idled, double local, double imported, doub...` | One product's month. |
| 173 | 1 | `public double tanks()` _(in RefineryView.Product)_ | Into the refiners' tanks (above nothing) or out of them (below): made less what was taken from them. |
| 174 | 1 | `public double intoTanks()` _(in RefineryView.Product)_ |  |
| 175 | 1 | `public double fromTanks()` _(in RefineryView.Product)_ |  |
| 177 | 1 | `public double used()` _(in RefineryView.Product)_ | Everything the city took of it, home-made and landed. |
| 181 | 8 | **type** `public record End(Stream cut, Kind unit, Good product)` | One end of a traced link: a straight-run cut, a kind of unit, a product, or the furnaces. |
| 184 | 1 | `public static End cut(Stream s)` _(in RefineryView.End)_ |  |
| 185 | 1 | `public static End unit(Kind k)` _(in RefineryView.End)_ |  |
| 186 | 1 | `public static End product(Good g)` _(in RefineryView.End)_ |  |
| 187 | 1 | `public boolean furnaces()` _(in RefineryView.End)_ |  |
| 191 | 1 | **type** `public record Link(End from, End to, double litres)` | Litres a month from one end to another, at the month's rate (bitumen and coke at LITRES_A_TONNE_DRAWN). |
| 212 | 36 | **type** `public record View(boolean standing, boolean counted, long crudeUnits, double rate, RefineryFlow.Flow flow,...` | The month. |
| 217 | 1 | `public double runLitres()` _(in RefineryView.View)_ | The crude the month ran, litres. |
| 220 | 1 | `public double runTonnes()` _(in RefineryView.View)_ | ...and tonnes. |
| 223 | 6 | `public double cut(Stream s)` _(in RefineryView.View)_ | A straight-run cut of the month's run, litres - the residue with the heavy crude's. |
| 231 | 4 | `public Product product(Good g)` _(in RefineryView.View)_ | One product's month, or null for one it neither made nor took. |
| 237 | 4 | `public Unit unit(Kind k)` _(in RefineryView.View)_ | One kind of unit, or null for a kind with nothing standing or on site. |
| 243 | 1 | `public boolean drawn()` _(in RefineryView.View)_ | Whether there is a month to draw: a crude unit standing, counted, that ran something. |
| 246 | 1 | `public Picture picture(double width, double height)` _(in RefineryView.View)_ | The picture at a width and a height (THE PICTURE). |
| 250 | 159 | `public static View of(Game game)` | The refinery's month in `game` (pure). |
| 410 | 3 | `private static void addSource(List<Source> to, SourceKind kind, long count, double bought, double tonnes, double[] grades)` |  |
| 420 | 12 | `static double[] wellsGrades(double[] purchases, double local, double imported)` | The grades of the crude bought at home this month (pure): what the month's purchases' mix (Refining.monthsMix() of them, getCrudeMix() at the month's end) holds once the imports' MEDIUM is taken out; MEDIUM with none ... |
| 434 | 7 | `static BuyerKind kindOf(Sector s, Good g)` | What a sector's purchase of a product is, as a taker: the forecourts' petrol the cars', diesel the vans' (the railway's its own), lubricants the factories', bitumen the roads'. |
| 447 | 12 | `static SpreadPlanner.Candidate oneMore(Refining r, Game game, List<BuildingsTemplate> sizes)` | One more of a kind, weighed by the planner (Refining.appraise(), the build card's read): of its sizes, the one that passes every gate and earns most on its cost, or - with none passing - the smallest's. |

### THE FLOW, TRACED: which cut went through which unit into which product (lines 460-543)

| line | len | member | says |
|---:|---:|---|---|
| 478 | 60 | `public static List<Link> trace(RefineryFlow.Flow f, double rate)` | The flow `f` (at nameplate) traced end to end, each link's litres at `rate` (pure). |
| 539 | 4 | `private static void link(Map<String, Link> links, End from, End to, double litres)` |  |

### THE PICTURE (mockup 1, 2.12's "ribbons to scale") (lines 544-616)

### the colours (mockup 1's, on the card's raised ground) (lines 617-1294)

| line | len | member | says |
|---:|---:|---|---|
| 639 | 14 | `public static String colour(Good g)` | A product's colour (mockup 1's; coke the coal's grey). |
| 655 | 11 | `public static String colour(Stream s)` | A cut's colour (mockup 1's). |
| 668 | 12 | `public static String cutName(Stream s)` | A cut's name in the column (mockup 1's). |
| 682 | 1 | **type** `public enum Face` | The faces a word is set in: Plex Sans, at its weights, and Plex Mono for a figure. |
| 685 | 1 | **type** `public enum Align` | Where a word stands on its x: its start, its middle or its end. |
| 688 | 1 | **type** `public enum Icon` | The icons the picture draws, by what they stand for; the screen picks each one's outline. |
| 702 | 2 | **type** `public record Box(double x, double y, double w, double h, String fill, double opacity, String stroke, boole...` | A box: a source's bar, a cut, a unit, a band through the units, the furnaces, a product's band, a taker's segment. |
| 713 | 4 | **type** `public record Ribbon(double x1, double a0, double a1, double x2, double b0, double b1, String from, String ...` | A ribbon from (x1, a0..a1) to (x2, b0..b1), its two edges each a curve with its handles at the middle x (mockup 1's band()). |
| 715 | 1 | `public double height()` _(in RefineryView.Ribbon)_ |  |
| 719 | 1 | **type** `public record Outline(String path, String fill, double opacity, String stroke)` | An outline in SVG's absolute M, L, Q and Z, filled and edged: the column's dome, the tank's roof, the stack, the flare. |
| 722 | 1 | **type** `public record Line(double x1, double y1, double x2, double y2, String colour)` | A straight line: a leader from a taker's bar to its moved label, a band's divider. |
| 733 | 15 | **type** `public record Words(String text, double x, double y, Face face, double size, String colour, Align align, do...` | A word, with its baseline at y. |
| 735 | 4 | `public Words(String text, double x, double y, Face face, double size, String colour, Align align, double slot, boolean halo)` _(in RefineryView.Words)_ |  |
| 741 | 3 | `public static Words run(String text, Face face, double size, String colour)` _(in RefineryView.Words)_ | A run to follow a word on its line. |
| 746 | 1 | `public String line()` _(in RefineryView.Words)_ | The whole line's text, both runs. |
| 750 | 1 | **type** `public record Mark(Icon icon, String sector, double x, double y, double size, String colour)` | An icon, `size` px square from its top left. |
| 759 | 3 | **type** `public record Place(String key, double x, double y, double w, double h)` | A node of the picture by name, where it stands - for a check to attach each ribbon to its two ends: "source:IMPORTED", "cut:GAS_OIL", "unit:REFORMER", "band:<from>><to>" (a cut through the units' columns), "furnaces",... |
| 760 | 1 | `public double right()` _(in RefineryView.Place)_ |  |
| 769 | 10 | **type** `public record Picture(double width, double height, double scale, List<Ribbon> ribbons, List<Box> boxes, Lis...` | The picture, in painting order: the ribbons, then the boxes over them, the outlines, lines, icons and words; and its nodes by name. |
| 771 | 1 | `public boolean empty()` _(in RefineryView.Picture)_ |  |
| 774 | 4 | `public Place place(String key)` _(in RefineryView.Picture)_ | A node by its name, or null. |
| 781 | 13 | **type** `private static final class Node` | A node of the picture while it is laid out: where it stands, and where its ribbons have reached on each side. |
| 784 | 8 | `Node(double x, double y, double w, double h)` _(in RefineryView.Node)_ |  |
| 792 | 1 | `double right()` _(in RefineryView.Node)_ |  |
| 796 | 1 | **type** `private record Slot(Kind unit, Link pass, boolean secondRank)` | One slot in the units' columns: a kind of unit, a band from a cut to a product or the furnaces. |
| 799 | 3 | `static boolean firstRank(Kind k)` | The units fed from the column's gas oil and residue, the first rank; the rest are the second (the pools other units feed). |
| 804 | 3 | `static Stream besideCut(Kind k)` | The column cut a kind's slot is drawn beside: its feed's, alkylation's the gas oil's (its cracked gas comes from the cracking units). |
| 808 | 400 | `static Picture picture(View v, double width, double height)` |  |
| 1210 | 13 | **type** `private static final class Hop` | One ribbon while it is laid out: its two nodes, its height, its colours, and where it leaves and arrives. |
| 1215 | 7 | `Hop(Node from, Node to, double h, String c0, String c1)` _(in RefineryView.Hop)_ |  |
| 1225 | 6 | `private static double gapBefore(List<Slot> slots, int i)` | The gap over slot `i` in the units' columns: a unit's two lines of words; a band after a unit a little; a band after a band PASS_GAP. |
| 1256 | 4 | `private static double side(Map<Kind, double[]> sides, Kind k)` |  |
| 1261 | 4 | `private static Node furnacesOf(Map<Link, Node> passOf)` |  |
| 1267 | 5 | `private static double arrivalY(Link l, java.util.function.Function<End, Node> target, Map<Link, Node> passOf)` | Where a link arrives, for the order its source sends it in: the band it runs through, or its end. |
| 1274 | 5 | `private static double departureY(Link l, java.util.function.Function<End, Node> source, Map<Link, Node> passOf)` | Where a link leaves, for the order its end takes it in: the band it ran through, or its source. |
| 1281 | 13 | `static void spread(double[] at, double least, double top, double bottom)` | The takers' labels spread apart: each pair closer than `least` pushed apart evenly, held between `top` and `bottom` (mockup 1's sixty rounds). |

### THE WORDS (lines 1295-1563)

| line | len | member | says |
|---:|---:|---|---|
| 1300 | 3 | `public static String litres(double l)` | Litres in three or four figures: "9.68M L", "830k L", "640 L", "23.0B L" - never more than eight characters short of a sign. |
| 1305 | 3 | `public static String tonnes(double t)` | Tonnes, whole: "8,306 t". |
| 1310 | 9 | `static String compact(double v)` | A quantity in three or four figures: "9.68M", "830k", "640", "23.0B". |
| 1321 | 4 | `public static String figure(Good g, double units)` | A product's quantity in its own unit, short, for a band or a strip's cell: litres "2.00M" ("830k", "640"), tonnes "1,234 t" ("830k t"). |
| 1327 | 3 | `public static String unitsWords(Good g, double units)` | ...and with its unit: "2.00M L", "1,234 t". |
| 1332 | 1 | `public static String price(double thousands)` | A price a litre or a tonne, as every page writes one (Formats.amount()): "$0.562", "$642". |
| 1335 | 5 | `public static String spreadWords(double thousands)` | A spread a litre, signed: "+$0.084", "−$0.031". |
| 1342 | 6 | `public static String barrels(double litresAMonth)` | Barrels a day of a feed a month, to three figures: "2,000 b/d" (an Oil Refinery's 8,300 t), "240 b/d". |
| 1350 | 3 | `static String columnWords(View v)` | The column's line: its barrels a day and the share it ran: "2,000 b/d · runs 100%". |
| 1355 | 13 | `public static String gradeWords(double[] mix)` | A mix of grades in words: "medium crude", "light 62% · medium 38%". |
| 1370 | 9 | `public static String sourceName(Source s)` | A source's name: "Land wells ×22", "Platform wells ×4", "Strategic reserve", "Imported crude", "Tank farm". |
| 1381 | 8 | `public static String sourceWords(Source s)` | ...its line: the tonnes and the grade - "8,306 t · light", "8,306 t · mixed grades" (the column gives the run's shares), "1,200 t released". |
| 1391 | 4 | `static String oneGrade(double[] mix)` | A mix's one grade in a word, or "mixed grades". |
| 1396 | 9 | `static Icon sourceIcon(SourceKind k)` |  |
| 1407 | 3 | `public static String unitName(Unit u)` | A unit's name over its box: "Reformer", "Cracking Unit ×2". |
| 1412 | 5 | `public static String unitWords(Unit u)` | ...and its line after its name (mockup 1's): "300 b/d · 100%", "300 b/d · idle" - its spread and its gate are under the pointer (unitTip()). |
| 1419 | 24 | `public static String unitTip(Unit u)` | Under the pointer, a unit: its run, its spread at the local and at the city's own prices, what idles it, and one more weighed by the planner. |
| 1445 | 9 | `public static String gateName(SpreadPlanner.Gate g)` | A planner's gate in a word. |
| 1456 | 8 | `static String productTip(Product p)` | Under the pointer, a product's band: made, idled, its takers. |
| 1466 | 13 | `public static String buyerName(Buyer b)` | A taker's name: "Cars", "Vans & lorries", "Rail", "Factories", "Roads", a sector's label, "Into the tanks", "Idled", "Abroad". |
| 1480 | 13 | `static Icon buyerIcon(BuyerKind k)` |  |
| 1495 | 8 | `public static String buyerFigure(Buyer b)` | A taker's figure: its litres, or its tonnes when it took only bitumen or coke. |
| 1509 | 14 | `public static String buyerWords(Buyer b)` | ...and its line: what it took (mockup 1's), and with some of it imported, the product and how much - "petrol at the pump", "diesel · 0.10M L of it imported". |
| 1528 | 12 | `static String goodsWords(Buyer b, int most)` | The goods a taker took, largest first, at most `most`, by their short names: "fuel oil, jet fuel, gas and more". |
| 1542 | 3 | `static String shortName(Good g)` | A product in a list: its name, the gas and the coke shortened as mockup 1 shortens them. |
| 1547 | 11 | `static String buyerTip(Buyer b)` | Under the pointer, a taker: each product it took, home and imported. |
| 1560 | 3 | `public static String scaleWords(double pxALitre)` | The scale, for the heading's right: "10 px of ribbon = 1.30M L". |

### THE STRIP: THIS MONTH, BY PRODUCT (lines 1564-1618)

| line | len | member | says |
|---:|---:|---|---|
| 1573 | 2 | **type** `public record Cell(Good good, String name, String made, String imported, boolean hot, String exported, Stri...` | One product's cell under the picture (mockup 1's strip). |
| 1584 | 12 | `public static List<Cell> strip(View v)` | The strip's cells, in TANK_ORDER: every product the month made, took or shipped. |
| 1601 | 6 | `public static String emptyWords(View v)` | What the card says when there is no month to draw: no crude unit, a month not counted, a month that ran nothing - and since 0.7.105 why, when the run stopped it (Refining.runWords()). |
| 1609 | 4 | `public static String runTip(View v)` | The run in a sentence or two (0.7.105): its share of nameplate and why (Refining.runWords()); empty with no crude unit. |
| 1615 | 3 | `static String withRun(View v)` | ...on a line of its own under a cut's or a unit's pointer while the run is short of nameplate; nothing at the whole run. |

