# Sankey.java - 528 lines · 42 methods · 3 constants · model

`ham/citybuildersim/Sankey.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> A flow as data (UX24, docs/queue/UX24.md; study UX19, set C, mockups 18 and 19): nodes standing in
> columns, the links between them each a figure the model keeps, and their layout to scale, which
> ui.SankeyPane draws and every later flow (the Bank's sheet, Trade's goods by partner, a plant's
> month) is drawn on.
> 
> <p>WHY. Until UX24 the game had three ribbon drawings of its own, each with its arithmetic in the
> screen: Trade's river (TradeScreen.bopRiver, its bands worked out in TradeScreen.river()), the
> refinery's and the materials industries' pictures (RefineryView.Picture, IndustryPicture), and the
> Operations card (SectorScreen.flowCard), which was columns with chevrons and no ribbons at all.
> Nothing held a band to the figure it drew: the river's bands were floored at two px and summed by
> nobody, and the redesign wanted a dozen flows more (Jerus, 2 December: "diagrams like
> sankeydiagrams"). Here a flow is data, pure, and SankeyCheck holds it: every node with ins and
> outs foots within the unit's tolerance ({@link #foot()}), a negative is never drawn but listed
> ({@link #refused()}), and the layout's widths sum to the figures they split.
> 
> <p>THE RULES. A zero amount draws nothing. A negative amount is never drawn: the model that builds
> a Sankey puts a figure where its sign sends it (income from abroad is in when received and out when
> paid), and one that arrives negative anyway is refused and listed. A figure that is a difference
> (the month's surplus or deficit, a plant's margin, a loss, an allowance) is a {@link Kind#CLOSING}
> band on the side that makes it positive, and it is worked out in one place only, here, by
> {@link Builder#close}: never in a screen. Tones name the areas of ui.Palette (its fields' names:
> "BUSINESS", "MONEY"), never a verdict.
> 
> <p>Pure: built from figures handed in; reads nothing and changes nothing. Records compare by value,
> so a pane told the same Sankey twice paints nothing.

**Used by (29):** [BankScreen](BankScreen.md), [BankSheetFlow](BankSheetFlow.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [GovernmentFlow](GovernmentFlow.md), [GovernmentScreen](GovernmentScreen.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlow](HouseholdFlow.md), [KeptCheck](KeptCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [OutsideCheck](OutsideCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyBench](PolicyBench.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyScreen](PolicyScreen.md), [PromisesFlow](PromisesFlow.md), [PromisesFlowCheck](PromisesFlowCheck.md), [SankeyCheck](SankeyCheck.md), [SankeyPane](SankeyPane.md), [SankeyPaneSections](SankeyPaneSections.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorStatements](SectorStatements.md), [TradeFlow](TradeFlow.md), [TradeRiver](TradeRiver.md), [TradeScreen](TradeScreen.md)

## Sections

| line | section |
|---:|---|
| 39 | THE PARTS |
| 91 | THE FIGURES |
| 188 | THE BUILDER |
| 280 | THE LAYOUT |

## Enum constants

| line | constant | says |
|---:|---|---|
| 44 | `Sankey.Kind.FLOW` |  |
| 44 | `Sankey.Kind.ABROAD` |  |
| 44 | `Sankey.Kind.CLOSING` |  |
| 49 | `Sankey.Unit.MONEY` | Money, in thousands as the model keeps it: a cent. |
| 51 | `Sankey.Unit.UNITS` | A good's own units: one unit. |
| 60 | `Sankey.Icon.NONE` |  |
| 60 | `Sankey.Icon.CITY` |  |
| 60 | `Sankey.Icon.GLOBE` |  |
| 60 | `Sankey.Icon.COIN` |  |
| 60 | `Sankey.Icon.SECTOR` |  |
| 60 | `Sankey.Icon.GOOD` |  |
| 60 | `Sankey.Icon.WORK` |  |
| 60 | `Sankey.Icon.PLANT` |  |
| 60 | `Sankey.Icon.HOUSEHOLDS` |  |
| 60 | `Sankey.Icon.GOVERNMENT` |  |
| 60 | `Sankey.Icon.BANK` |  |
| 288 | `Sankey.Side.LEFT` |  |
| 288 | `Sankey.Side.RIGHT` |  |
| 288 | `Sankey.Side.CENTER` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 285 | `Sankey.MIN_PX` | `2` | The thinnest a band is drawn, px: a band thinner at the scale is drawn this thick and the sums are untouched (its count is {@link Layout#hairline()}). |
| 311 | `Sankey.Style.PANEL` | `new Style(List.of(), List.of(), 11, 3, 4, 4, 136, 28, 120)` | The panel's: the river's label room in the panel (what TradeScreen's RIVER_LABEL was, UX12). |
| 314 | `Sankey.Style.WIDE` | `new Style(List.of(), List.of(), 11, 3, 4, 4, 160, 28, 140)` | Wide's: the river's 160 px of words. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `public final double tolerance` | How far a node's ins and outs may stand apart and foot. |
| 198 | `private final Unit unit` |  |
| 199 | `private final Map<String, Node> nodes` |  |
| 200 | `private final List<Link> links` |  |
| 201 | `private final List<Refused> refused` |  |
| 202 | `private Style style` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 492 | **type** `public record Sankey(Unit unit, List<Node> nodes, List<Link> links, List<Refused> refused, Style style)` | A flow as data (UX24, docs/queue/UX24.md; study UX19, set C, mockups 18 and 19): nodes standing in columns, the links between them each a figure the model keeps, and their layout to scale, which ui.SankeyPane draws an... |

### THE PARTS (lines 39-90)

| line | len | member | says |
|---:|---:|---|---|
| 44 | 1 | **type** `public enum Kind` | What a band is: a flow, a flow from or to abroad (hatched in its colour), or a closing figure, a difference (outlined and hatched). |
| 47 | 11 | **type** `public enum Unit` | What the widths are, and how near two sums must stand to foot. |
| 56 | 1 | `Unit(double tolerance)` _(in Sankey.Unit)_ |  |
| 60 | 1 | **type** `public enum Icon` | The picture a node carries beside its words; the pane draws each from ui.Icons (SECTOR and GOOD read the key after the node key's last ':'). |
| 74 | 5 | **type** `public record Node(String key, String label, int column, String tone, Icon icon, String door, boolean closi...` | A node. |
| 75 | 3 | `public Node(String key, String label, int column, String tone, Icon icon, String door, boolean closing)` _(in Sankey.Node)_ |  |
| 81 | 1 | **type** `public record Link(String from, String to, double amount, Kind kind)` | A band from one node to another, in a later column; its amount in the Sankey's unit. |
| 84 | 1 | **type** `public record Refused(Link link, String why)` | A band not drawn, and why: a negative, a figure that is not one, an end that is no node, or a link that does not run forward. |
| 87 | 3 | **type** `public record Miss(String node, double in, double out)` | A node whose ins and outs stand further apart than the unit's tolerance. |
| 88 | 1 | `public double gap()` _(in Sankey.Miss)_ |  |

### THE FIGURES (lines 91-187)

| line | len | member | says |
|---:|---:|---|---|
| 95 | 6 | `{ ... }` |  |
| 103 | 3 | `public Sankey withStyle(Style s)` | The same flow drawn to another style (the panel's label room, or Wide's). |
| 108 | 4 | `public Node node(String key)` | The node of this key, or null. |
| 114 | 5 | `public double in(String key)` | What the bands into this node come to. |
| 121 | 5 | `public double out(String key)` | What the bands out of this node come to. |
| 128 | 3 | `public double value(String key)` | A node's figure: the larger of its ins and its outs (a node is drawn that tall). |
| 133 | 5 | `public double sum(Kind kind)` | The bands of a kind, summed. |
| 140 | 4 | `public double share(Link l)` | A band's share of what leaves the node it comes from (what the pane says under the pointer); NaN when nothing leaves it. |
| 146 | 3 | `public boolean empty()` | Whether nothing is drawn. |
| 151 | 14 | `public List<Miss> foot()` | Every node with both ins and outs whose two sums stand further apart than the unit's tolerance. |
| 167 | 5 | `public int columns()` | The columns the nodes stand in: one more than the last a node names. |
| 174 | 7 | `public double tallFor(double least)` | How tall the drawing must be so each column's labels, pushed apart, stand inside it: at least {@code least}. |
| 183 | 4 | `public boolean drawn(String key)` | Whether a node has a band drawn to or from it. |

### THE BUILDER (lines 188-279)

| line | len | member | says |
|---:|---:|---|---|
| 192 | 3 | `public static Builder builder(Unit unit)` |  |
| 197 | 82 | **type** `public static final class Builder` | A Sankey put together node by node and band by band; build() keeps what may be drawn and lists what may not. |
| 204 | 1 | `Builder(Unit unit)` _(in Sankey.Builder)_ |  |
| 207 | 4 | `public Builder node(Node n)` _(in Sankey.Builder)_ | A node; a key given twice keeps the first. |
| 212 | 3 | `public Builder node(String key, String label, int column, String tone, Icon icon, String door, boolean closing, String note)` _(in Sankey.Builder)_ |  |
| 216 | 4 | `public Builder style(Style s)` _(in Sankey.Builder)_ |  |
| 221 | 1 | `public Builder flow(String from, String to, double amount)` _(in Sankey.Builder)_ |  |
| 223 | 1 | `public Builder abroad(String from, String to, double amount)` _(in Sankey.Builder)_ |  |
| 225 | 1 | `public Builder closing(String from, String to, double amount)` _(in Sankey.Builder)_ |  |
| 228 | 8 | `public Builder link(String from, String to, double amount, Kind kind)` _(in Sankey.Builder)_ | A band: drawn when positive, nothing when zero, refused when negative or not a number. |
| 238 | 5 | `public double in(String key)` _(in Sankey.Builder)_ | What the bands into this node come to so far. |
| 245 | 5 | `public double out(String key)` _(in Sankey.Builder)_ | What the bands out of this node come to so far. |
| 256 | 11 | `public double close(String key, Node before, Node after)` _(in Sankey.Builder)_ | Closes a node that would not foot: where its outs pass its ins, a CLOSING band from {@code before} into it; where its ins pass its outs, one from it into {@code after}. |
| 268 | 10 | `public Sankey build()` _(in Sankey.Builder)_ |  |

### THE LAYOUT (lines 280-528)

| line | len | member | says |
|---:|---:|---|---|
| 288 | 1 | **type** `public enum Side` | Where a label stands against its anchor: its words ending there, starting there, or centred on it over a ribbon. |
| 303 | 26 | **type** `public record Style(List<String> heads, List<Double> at, double nodeWidth, double gap, double top, double b...` | How a Sankey is drawn: the heads over its columns, where the columns stand, and the sizes, px. |
| 305 | 4 | `{ ... }` _(in Sankey.Style)_ |  |
| 316 | 3 | `public Style withHeads(List<String> h)` _(in Sankey.Style)_ |  |
| 320 | 3 | `public Style withSide(double s, double width)` _(in Sankey.Style)_ |  |
| 325 | 3 | `public Style sizedAs(Style o)` _(in Sankey.Style)_ | The same style with the other's sizes (the panel's or Wide's) and its own heads and columns. |
| 331 | 4 | **type** `public record Box(String key, double x, double y, double w, double h, double in, double out)` | A node drawn: its box and the sums of its bands. |
| 332 | 1 | `public double middle()` _(in Sankey.Box)_ |  |
| 333 | 1 | `public double right()` _(in Sankey.Box)_ |  |
| 340 | 3 | **type** `public record Ribbon(Link link, double x1, double a0, double a1, double x2, double b0, double b1, boolean h...` | A band drawn: two curves with their handles at the middle x, from {@code (x1, a0..a1)} on one node's right edge to {@code (x2, b0..b1)} on another's left (the shape RefineryView.Ribbon has). |
| 341 | 1 | `public double thickness()` _(in Sankey.Ribbon)_ |  |
| 345 | 1 | **type** `public record Tag(String key, double x, double y, Side side, boolean halo, double width)` | A label's place: its node, its anchor x, its top, its side, whether it stands over a ribbon with a halo, and its width. |
| 348 | 1 | **type** `public record Head(String words, double x)` | A column's head: its words and the x of the column's middle. |
| 351 | 1 | **type** `public record Hairline(int count, double sum)` | The bands drawn at MIN_PX at a layout's scale: how many and what they come to. |
| 354 | 33 | **type** `public record Layout(double width, double height, double scale, List<Box> boxes, List<Ribbon> ribbons, List...` | A Sankey laid out at a size: the scale in px a unit, each node's box, each band's ends, each label's place, the heads. |
| 356 | 6 | `{ ... }` _(in Sankey.Layout)_ |  |
| 364 | 4 | `public Box box(String key)` _(in Sankey.Layout)_ | The box of this node, or null when it is not drawn. |
| 370 | 4 | `public Tag tag(String key)` _(in Sankey.Layout)_ | The label of this node, or null. |
| 376 | 10 | `public Hairline hairline()` _(in Sankey.Layout)_ | The bands drawn at MIN_PX at this layout's scale: their count and their sum. |
| 389 | 3 | `public Layout layout(double width, double height)` | Laid out at a size in its own style. |
| 399 | 105 | `public Layout layout(double width, double height, Style st)` | Laid out at a size (pure). |
| 506 | 3 | `public static double thickness(double amount, double scale)` | A band's thickness at a scale: its amount at the scale, MIN_PX at the least. |
| 511 | 10 | `private void heights(List<Node> shown, double scale, Map<String, Double> tall)` | Each shown node's height at a scale: the larger of its bands in and out, each at MIN_PX at the least, stacked. |
| 523 | 5 | `public List<Node> column(int c)` | The nodes of one column, in order. |

