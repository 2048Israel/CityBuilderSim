# AlertsBench.java - 396 lines · 56 methods · 1 constants · interface

`ham/citybuildersim/ui/AlertsBench.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The Alerts page in the game's own window, for AlertsCheck's drawn sections: a tab opened by the screen's own door, a row, a tile, a chip,
> a cross or a bar pressed as a player's hand presses it, the page's words in the order they are drawn, and what does not fit in the width it
> has.
> 
> <p>WHY. A row drawn under the wrong group, a bar from the wrong month or an envelope that counts the wrong letters throws nothing and fits as
> well as the right one, and KeptBench, which compares a page with itself, sees none of it. The page's measure is MoneyBench's (faults(), which
> this bench holds and does not change) and the window is its FrameBench's, as RankingsBench's are; what is the model's the check asks the model.

**Uses:** [FrameBench](FrameBench.md) (23), [FollowBench](FollowBench.md) (15), [AlertsScreen](AlertsScreen.md) (11), [Alerts](Alerts.md) (7), [AlertRow](AlertRow.md) (5), [Palette](Palette.md) (4), [PagePictures](PagePictures.md) (4), [KeptBench](KeptBench.md) (3), [HeadlineTile](HeadlineTile.md) (3), [MoneyBench](MoneyBench.md) (2), [Game](Game.md) (2), [Names](Names.md) (2), [MapView](MapView.md) (2), [Tour](Tour.md) (1), [Inbox](Inbox.md) (1), [ConstructionScreen](ConstructionScreen.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (3):** [AlertsCheck](AlertsCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md)

## Sections

| line | section |
|---:|---|
| 35 | · where the page stands |
| 138 | · doors |
| 177 | · hands |
| 236 | · the city's alert row and strip (UX23) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `AlertsBench.OPEN` | `AlertsScreen.ALL, LETTERS = AlertsScreen.LETTERS, DISMISSED = AlertsScreen.DI...` | The screen's own names for its tabs, and its two words for a span of months. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 27 | `public final MoneyBench money` | The Bank's bench, held for its measure of a page (faults(), words(), monthKeeps()): its window is this bench's. |
| 28 | `public final FrameBench frame` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 24 | 373 | **type** `public final class AlertsBench` | The Alerts page in the game's own window, for AlertsCheck's drawn sections: a tab opened by the screen's own door, a row, a tile, a chip, a cross or a bar pressed as a player's hand presses it, the page's words in the... |
| 30 | 4 | `public AlertsBench(Game g) throws Exception` |  |

### where the page stands (lines 35-137)

| line | len | member | says |
|---:|---:|---|---|
| 40 | 1 | `public static String amberName(Alerts.Reading r)` |  |
| 42 | 1 | `public static String warning(Alerts.Reading r)` |  |
| 44 | 1 | `public static String wealthBand(String band)` |  |
| 46 | 1 | `public static String years(int months)` |  |
| 48 | 1 | `public static String span(int months)` |  |
| 51 | 1 | `public static int yearOpened(int month)` | The month this year opened in, as History's SETTLED counts from. |
| 54 | 1 | `public static double track()` | The time line's width in px, and how many months an open alert has stood to be long-standing. |
| 56 | 1 | `public static int longStanding()` |  |
| 59 | 1 | `public String kind() throws Exception` | The alert opened in the panel by its own view, by kind name, or "" for a list. |
| 62 | 1 | **type** `public record Bar(double x, double width, double tick, String tone)` | One bar as it is drawn: where it starts and how wide it is in px, where its settling tick stands (-1 for none) and its tone, "red", "amber" or "grey". |
| 65 | 14 | `public Bar bar(String key) throws Exception` | The bar of the story with this key ("KIND@month", as barKeys() has it), or null: a title is not one, an alert that opens twice has two bars. |
| 81 | 1 | `public boolean shown() throws Exception` | Whether the Alerts page is the one on show. |
| 84 | 1 | `public String tab() throws Exception` | The tab the page is on: AlertsScreen's own name for it. |
| 87 | 1 | `public String order() throws Exception` | The order the Open list is in, by its name (AlertsScreen.Order). |
| 90 | 1 | `public String tone() throws Exception` | The colour the Open list is filtered to: "red", "amber" or "both". |
| 93 | 1 | `public String unfolded() throws Exception` | The kind opened in place on the Open list, by name, or "". |
| 96 | 1 | `public String picked() throws Exception` | The bar History has open, as AlertsScreen keys it ("KIND@month"), or "". |
| 99 | 1 | `public String range() throws Exception` | How far back History draws, by its name (AlertsScreen.Range). |
| 102 | 1 | `public int start() throws Exception` | The month the History's time line starts at, as the screen has it. |
| 105 | 7 | `public List<String> barKeys() throws Exception` | The key of every bar the time line draws, in the order it draws them. |
| 114 | 9 | `public String chip() throws Exception` | The mail chip's count: the badge on the strip's envelope, "" where it has none. |
| 125 | 1 | `public List<String> words() throws Exception` | Whether the page's own tabs and the head show: every word on the page, in the order it is drawn. |
| 128 | 1 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words (MoneyBench's own measure). |
| 131 | 1 | `public int[] monthKeeps() throws Exception` | How many nodes of the page are the ones it had: {of, kept} across a month played and drawn. |
| 134 | 1 | `public double[] scroll() throws Exception` | Where the page is scrolled to: the frame's scroller, {px from the top, its run, its window}; null with none. |
| 136 | 1 | `public void scrollTo(double px) throws Exception` |  |

### doors (lines 138-176)

| line | len | member | says |
|---:|---:|---|---|
| 141 | 6 | `public void open(String tab) throws Exception` | A tab opened by the screen's own hand: its tab name. |
| 149 | 6 | `public void openWatch() throws Exception` | The list as the city's chip of ambers opens it. |
| 157 | 10 | `public boolean pressChip() throws Exception` | The mail chip pressed, as the strip's envelope is. |
| 169 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 172 | 1 | `public void size(double width, double height) throws Exception` | The window made this size. |
| 175 | 1 | `public void fold() throws Exception` | Esc: the wide sheet folds to the panel. |

### hands (lines 177-235)

| line | len | member | says |
|---:|---:|---|---|
| 180 | 10 | `public boolean pressBox(String starts) throws Exception` | The clickable box that holds a label starting so, pressed: a row, a tile, a bar or a chip, as a hand presses the box and not the words in it. |
| 192 | 14 | `public boolean pressCross(String title) throws Exception` | The cross of the row whose title starts so, pressed; false with none. |
| 208 | 1 | `public boolean pressWords(String starts) throws Exception` | The label starting so, pressed itself (a row's title opens the alert's own view; a link opens its page). |
| 211 | 9 | `public boolean has(String starts) throws Exception` | Whether a label starting so is on the page. |
| 222 | 1 | `public Object nodeOf(String title) throws Exception` | The row's own node by its title, to see it kept; null with none. |
| 225 | 10 | `public boolean pressBar(String key) throws Exception` | Presses the bar of the story with this key, whichever of its title's bars it is. |

### the city's alert row and strip (UX23) (lines 236-396)

| line | len | member | says |
|---:|---:|---|---|
| 239 | 1 | **type** `public record Mark(List<String> words, double[] box, double[] icon, double[] figure, boolean cut)` | A mark as drawn: the words it says, its box and its icon's and its figure's boxes (null where it has none), and whether any of its words is cut. |
| 242 | 22 | `public List<Mark> marksDrawn() throws Exception` | Every child of the row as drawn, the marks first and the chip of ambers last. |
| 266 | 1 | **type** `public record Chip(String names, double[] box, boolean ellipsis, String shown, boolean whole)` | The ambers' chip as drawn: every name it was given, its box, whether its names gave way, the words it shows, and whether those are whole names (a first few of them, then "and N more", or none). |
| 269 | 14 | `public Chip chipDrawn() throws Exception` | The ambers' chip as drawn, read off its names label (AlertRow.Names); null with no chip. |
| 285 | 1 | `public boolean compact() throws Exception` | Whether the row is drawn compact now: the reds' figures alone, where the marks whole would not fit. |
| 288 | 8 | `public double[] rowShrink() throws Exception` | The row's shrink past its room (AlertRow.shrinkToFit()), across and down: 1 and 1 while its marks fit. |
| 298 | 1 | **type** `public record RowRedraw(long made, long draws, int children, KeptBench.Sets sets)` | Everything one unchanged window redraw does to the settled alert row, including intermediate draws. |
| 301 | 21 | `public RowRedraw redrawRow() throws Exception` | No layout pass is run inside the observers: the caller first lets the window settle as FrameBench does. |
| 324 | 1 | `public double[] needsBox() throws Exception` | The needs bar's box, where it stands over the map. |
| 327 | 1 | `public String screen() throws Exception` | The screen on show, by its name. |
| 330 | 4 | `public static String tileOf(ham.citybuildersim.Alerts.Kind kind)` | The tile the model's table says an alert's kind is about, by its name; "" for none (HeadlineTile.ABOUT). |
| 336 | 1 | `public static java.util.Set<ham.citybuildersim.Alerts.Kind> tiled()` | The kinds the map names, for the check to hold against its own list. |
| 339 | 1 | `public static String footRed()` | The colours a foot comes in. |
| 340 | 1 | `public static String footAmber()` |  |
| 343 | 7 | `public List<String> buildingChip() throws Exception` | The Building chip's words, in order ("Building", the count, "· 14 mo"). |
| 352 | 1 | `public static String queueWords(Game g)` | What the Building chip says of its queue, as the screen prints it, for a game. |
| 355 | 6 | `public List<double[]> placeLabels() throws Exception` | The boxes of the place labels the map's last draw wrote (the trade arrows' names, the nations'), in the window; empty with no map or none drawn. |
| 363 | 1 | `public static double clearOfRow(double top)` | Where a label's top may stand over the map: MapView's rule for the alert row's band (a top above the band is pushed down to it). |
| 366 | 13 | `public void queueUp(double months) throws Exception` | Orders put on site until the queue stands about this many months at home (the builders' own bookkeeping, as ConstructionPageCheck's pump does). |
| 381 | 7 | `private Node boxOf(String starts)` | The first box of the page that takes a click and holds a label starting so. |
| 389 | 7 | `private static List<String> labelsOf(Node under)` |  |

