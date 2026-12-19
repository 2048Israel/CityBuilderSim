# Sankey.java - 576 lines · 52 methods · 3 constants · model

`ham/citybuildersim/Sankey.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Used by (37):** [BankScreen](BankScreen.md), [BankSheetFlow](BankSheetFlow.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [ChainPane](ChainPane.md), [ChainPaneCheck](ChainPaneCheck.md), [ChainView](ChainView.md), [GovernmentFlow](GovernmentFlow.md), [GovernmentScreen](GovernmentScreen.md), [GroceryCheck](GroceryCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlow](HouseholdFlow.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [MapBench](MapBench.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [OutsideCheck](OutsideCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyBench](PolicyBench.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyScreen](PolicyScreen.md), [PromisesFlow](PromisesFlow.md), [PromisesFlowCheck](PromisesFlowCheck.md), [ReformFlowTwin](ReformFlowTwin.md), [SankeyCheck](SankeyCheck.md), [SankeyPane](SankeyPane.md), [SankeyPaneSections](SankeyPaneSections.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorStatements](SectorStatements.md), [SectorView](SectorView.md), [TradeFlow](TradeFlow.md), [TradeRiver](TradeRiver.md), [TradeScreen](TradeScreen.md)

## Sections

| line | section |
|---:|---|
| 47 | THE PARTS |
| 101 | THE FIGURES |
| 204 | THE BUILDER |
| 328 | THE LAYOUT |

## Enum constants

| line | constant | says |
|---:|---|---|
| 52 | `Sankey.Kind.FLOW` |  |
| 52 | `Sankey.Kind.ABROAD` |  |
| 52 | `Sankey.Kind.CLOSING` |  |
| 57 | `Sankey.Unit.MONEY` | Money, in thousands as the model keeps it: a cent. |
| 59 | `Sankey.Unit.UNITS` | A good's own units: one unit. |
| 68 | `Sankey.Icon.NONE` |  |
| 68 | `Sankey.Icon.CITY` |  |
| 68 | `Sankey.Icon.GLOBE` |  |
| 68 | `Sankey.Icon.COIN` |  |
| 68 | `Sankey.Icon.SECTOR` |  |
| 68 | `Sankey.Icon.GOOD` |  |
| 68 | `Sankey.Icon.WORK` |  |
| 68 | `Sankey.Icon.PLANT` |  |
| 68 | `Sankey.Icon.HOUSEHOLDS` |  |
| 68 | `Sankey.Icon.GOVERNMENT` |  |
| 68 | `Sankey.Icon.BANK` |  |
| 336 | `Sankey.Side.LEFT` |  |
| 336 | `Sankey.Side.RIGHT` |  |
| 336 | `Sankey.Side.CENTER` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 333 | `Sankey.MIN_PX` | `2` | The thinnest a band is drawn, px: a band thinner at the scale is drawn this thick and the sums are untouched (its count is {@link Layout#hairline()}). |
| 359 | `Sankey.Style.PANEL` | `new Style(List.of(), List.of(), 11, 3, 4, 4, 136, 28, 120)` | The panel's: the river's label room in the panel (what TradeScreen's RIVER_LABEL was, UX12). |
| 362 | `Sankey.Style.WIDE` | `new Style(List.of(), List.of(), 11, 3, 4, 4, 160, 28, 140)` | Wide's: the river's 160 px of words. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `public final double tolerance` | How far a node's ins and outs may stand apart and foot. |
| 219 | `private final Unit unit` |  |
| 220 | `private final double tolerance` |  |
| 221 | `private final Map<String, Node> nodes` |  |
| 222 | `private final List<Link> links` |  |
| 223 | `private final List<Refused> refused` |  |
| 224 | `private Style style` |  |
| 225 | `private boolean returns, showEmpty` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 540 | **type** `public record Sankey(Unit unit, List<Node> nodes, List<Link> links, List<Refused> refused, Style style, boo...` | A flow as data (UX24, docs/queue/UX24.md; study UX19, set C, mockups 18 and 19): nodes standing in columns, the links between them each a figure the model keeps, and their layout to scale, which ui.SankeyPane draws an... |
| 39 | 3 | `public Sankey(Unit unit, List<Node> nodes, List<Link> links, List<Refused> refused, Style style, boolean showEmpty)` |  |
| 43 | 3 | `public Sankey(Unit unit, List<Node> nodes, List<Link> links, List<Refused> refused, Style style)` |  |

### THE PARTS (lines 47-100)

| line | len | member | says |
|---:|---:|---|---|
| 52 | 1 | **type** `public enum Kind` | What a band is: a flow, a flow from or to abroad (hatched in its colour), or a closing figure, a difference (outlined and hatched). |
| 55 | 11 | **type** `public enum Unit` | What the widths are, and how near two sums must stand to foot. |
| 64 | 1 | `Unit(double tolerance)` _(in Sankey.Unit)_ |  |
| 68 | 1 | **type** `public enum Icon` | The picture a node carries beside its words; the pane draws each from ui.Icons (SECTOR and GOOD read the key after the node key's last ':'). |
| 82 | 5 | **type** `public record Node(String key, String label, int column, String tone, Icon icon, String door, boolean closi...` | A node. |
| 83 | 3 | `public Node(String key, String label, int column, String tone, Icon icon, String door, boolean closing)` _(in Sankey.Node)_ |  |
| 89 | 3 | **type** `public record Link(String from, String to, double amount, Kind kind, String key, String note)` | A band from one node to another, in a later column; its amount in the Sankey's unit. |
| 90 | 1 | `public Link(String from, String to, double amount, Kind kind)` _(in Sankey.Link)_ |  |
| 94 | 1 | **type** `public record Refused(Link link, String why)` | A band not drawn, and why: a negative, a figure that is not one, an end that is no node, or a link that does not run forward. |
| 97 | 3 | **type** `public record Miss(String node, double in, double out)` | A node whose ins and outs stand further apart than the unit's tolerance. |
| 98 | 1 | `public double gap()` _(in Sankey.Miss)_ |  |

### THE FIGURES (lines 101-203)

| line | len | member | says |
|---:|---:|---|---|
| 105 | 6 | `{ ... }` |  |
| 113 | 3 | `public Sankey withStyle(Style s)` | The same flow drawn to another style (the panel's label room, or Wide's). |
| 118 | 3 | `public Sankey withNodes(List<Node> replacements)` | The same flow with new node labels and notes. |
| 123 | 4 | `public Node node(String key)` | The node of this key, or null. |
| 129 | 5 | `public double in(String key)` | What the bands into this node come to. |
| 136 | 5 | `public double out(String key)` | What the bands out of this node come to. |
| 143 | 3 | `public double value(String key)` | A node's figure: the larger of its ins and its outs (a node is drawn that tall). |
| 148 | 5 | `public double sum(Kind kind)` | The bands of a kind, summed. |
| 155 | 4 | `public double share(Link l)` | A band's share of what leaves the node it comes from (what the pane says under the pointer); NaN when nothing leaves it. |
| 161 | 3 | `public boolean empty()` | Whether nothing is drawn. |
| 166 | 14 | `public List<Miss> foot()` | Every node with both ins and outs whose two sums stand further apart than the unit's tolerance. |
| 182 | 5 | `public int columns()` | The columns the nodes stand in: one more than the last a node names. |
| 189 | 7 | `public double tallFor(double least)` | How tall the drawing must be so each column's labels, pushed apart, stand inside it: at least {@code least}. |
| 198 | 5 | `public boolean drawn(String key)` | Whether a node has a band drawn to or from it. |

### THE BUILDER (lines 204-327)

| line | len | member | says |
|---:|---:|---|---|
| 208 | 3 | `public static Builder builder(Unit unit)` |  |
| 213 | 3 | `public static Builder money(double moneyUnit)` | A money flow whose figures are in the city's current currency. |
| 218 | 109 | **type** `public static final class Builder` | A Sankey put together node by node and band by band; build() keeps what may be drawn and lists what may not. |
| 228 | 1 | `public Builder returns()` _(in Sankey.Builder)_ | Opt in to genuine trades within a stage or back to an earlier one (UX26). |
| 231 | 1 | `public Builder showEmpty()` _(in Sankey.Builder)_ | Draw the structure even where no money flowed, including the month after a load (UX26). |
| 233 | 4 | `Builder(Unit unit, double tolerance)` _(in Sankey.Builder)_ |  |
| 238 | 1 | `public double tolerance()` _(in Sankey.Builder)_ |  |
| 241 | 4 | `public Builder node(Node n)` _(in Sankey.Builder)_ | A node; a key given twice keeps the first. |
| 246 | 3 | `public Builder node(String key, String label, int column, String tone, Icon icon, String door, boolean closing, String note)` _(in Sankey.Builder)_ |  |
| 255 | 4 | `public Builder relabel(String key, String label, String note)` _(in Sankey.Builder)_ | A node given before, its words changed and nothing else (its place among the nodes, its column, tone, icon and door kept): for a node whose name depends on how it closed (HouseholdFlow's take-home, which carries the c... |
| 260 | 4 | `public Builder style(Style s)` _(in Sankey.Builder)_ |  |
| 265 | 1 | `public Builder flow(String from, String to, double amount)` _(in Sankey.Builder)_ |  |
| 267 | 1 | `public Builder abroad(String from, String to, double amount)` _(in Sankey.Builder)_ |  |
| 269 | 1 | `public Builder closing(String from, String to, double amount)` _(in Sankey.Builder)_ |  |
| 272 | 3 | `public Builder link(String from, String to, double amount, Kind kind)` _(in Sankey.Builder)_ | A band: drawn when positive, nothing when zero, refused when negative or not a number. |
| 277 | 7 | `public Builder link(Link l)` _(in Sankey.Builder)_ | A named link, preserving separate goods that share both ends and the same money. |
| 286 | 5 | `public double in(String key)` _(in Sankey.Builder)_ | What the bands into this node come to so far. |
| 293 | 5 | `public double out(String key)` _(in Sankey.Builder)_ | What the bands out of this node come to so far. |
| 304 | 11 | `public double close(String key, Node before, Node after)` _(in Sankey.Builder)_ | Closes a node that would not foot: where its outs pass its ins, a CLOSING band from {@code before} into it; where its ins pass its outs, one from it into {@code after}. |
| 316 | 10 | `public Sankey build()` _(in Sankey.Builder)_ |  |

### THE LAYOUT (lines 328-576)

| line | len | member | says |
|---:|---:|---|---|
| 336 | 1 | **type** `public enum Side` | Where a label stands against its anchor: its words ending there, starting there, or centred on it over a ribbon. |
| 351 | 26 | **type** `public record Style(List<String> heads, List<Double> at, double nodeWidth, double gap, double top, double b...` | How a Sankey is drawn: the heads over its columns, where the columns stand, and the sizes, px. |
| 353 | 4 | `{ ... }` _(in Sankey.Style)_ |  |
| 364 | 3 | `public Style withHeads(List<String> h)` _(in Sankey.Style)_ |  |
| 368 | 3 | `public Style withSide(double s, double width)` _(in Sankey.Style)_ |  |
| 373 | 3 | `public Style sizedAs(Style o)` _(in Sankey.Style)_ | The same style with the other's sizes (the panel's or Wide's) and its own heads and columns. |
| 379 | 4 | **type** `public record Box(String key, double x, double y, double w, double h, double in, double out)` | A node drawn: its box and the sums of its bands. |
| 380 | 1 | `public double middle()` _(in Sankey.Box)_ |  |
| 381 | 1 | `public double right()` _(in Sankey.Box)_ |  |
| 388 | 3 | **type** `public record Ribbon(Link link, double x1, double a0, double a1, double x2, double b0, double b1, boolean h...` | A band drawn: two curves with their handles at the middle x, from {@code (x1, a0..a1)} on one node's right edge to {@code (x2, b0..b1)} on another's left (the shape RefineryView.Ribbon has). |
| 389 | 1 | `public double thickness()` _(in Sankey.Ribbon)_ |  |
| 393 | 1 | **type** `public record Tag(String key, double x, double y, Side side, boolean halo, double width)` | A label's place: its node, its anchor x, its top, its side, whether it stands over a ribbon with a halo, and its width. |
| 396 | 1 | **type** `public record Head(String words, double x)` | A column's head: its words and the x of the column's middle. |
| 399 | 1 | **type** `public record Hairline(int count, double sum)` | The bands drawn at MIN_PX at a layout's scale: how many and what they come to. |
| 402 | 33 | **type** `public record Layout(double width, double height, double scale, List<Box> boxes, List<Ribbon> ribbons, List...` | A Sankey laid out at a size: the scale in px a unit, each node's box, each band's ends, each label's place, the heads. |
| 404 | 6 | `{ ... }` _(in Sankey.Layout)_ |  |
| 412 | 4 | `public Box box(String key)` _(in Sankey.Layout)_ | The box of this node, or null when it is not drawn. |
| 418 | 4 | `public Tag tag(String key)` _(in Sankey.Layout)_ | The label of this node, or null. |
| 424 | 10 | `public Hairline hairline()` _(in Sankey.Layout)_ | The bands drawn at MIN_PX at this layout's scale: their count and their sum. |
| 437 | 3 | `public Layout layout(double width, double height)` | Laid out at a size in its own style. |
| 447 | 105 | `public Layout layout(double width, double height, Style st)` | Laid out at a size (pure). |
| 554 | 3 | `public static double thickness(double amount, double scale)` | A band's thickness at a scale: its amount at the scale, MIN_PX at the least. |
| 559 | 10 | `private void heights(List<Node> shown, double scale, Map<String, Double> tall)` | Each shown node's height at a scale: the larger of its bands in and out, each at MIN_PX at the least, stacked. |
| 571 | 5 | `public List<Node> column(int c)` | The nodes of one column, in order. |

