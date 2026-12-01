# PanelBench.java - 324 lines · 32 methods · 2 constants · interface

`ham/citybuildersim/ui/PanelBench.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The real window with a page in its panel, measured for PanelCheck (UX10): what of the page lies past the panel, what
> words are cut short, and what words lie over others.
> 
> <p>WHY. UX1's audit of the Sectors and Government tabs found the same faults on page after page: a figure past its
> card's edge, the leverage gauge's two labels printed one over the other, a pill over the column beside it, a name cut to
> "Petrochemi…". A picture shows one page in one city, and these pages have many: each industry's Operations page is
> drawn by a hand of its own. This measures every one of them, so the panel's width is held by a harness, not by whoever
> looks at the pictures.
> 
> <p>The window is SteadyBench's: the game's own, at 1920x1080, transparent and off the screen.

**Uses:** [FollowBench](FollowBench.md) (11), [PagePictures](PagePictures.md) (6), [Game](Game.md) (2), [UserInterface](UserInterface.md) (2), [FreightView](FreightView.md) (2), [FrameBench](FrameBench.md) (2)

## Sections

| line | section |
|---:|---|
| 141 | · what is on the page |
| 248 | · the walk |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `PanelBench.OVER_WIDE` | `2, OVER_TALL = 4` | Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. |
| 36 | `PanelBench.EDGE` | `1` | A node past an edge by less than this is on it (px): a layout's rounding. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final Game g` |  |
| 39 | `private UserInterface ui` |  |
| 40 | `private Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 30 | 295 | **type** `public final class PanelBench` | The real window with a page in its panel, measured for PanelCheck (UX10): what of the page lies past the panel, what words are cut short, and what words lie over others. |
| 43 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 48 | 20 | `public PanelBench(Game g) throws Exception` | The game's window on this city, as it lands after a load. |
| 70 | 3 | `public void sectors() throws Exception` | The Sectors list, opened as its rail button opens it. |
| 75 | 7 | `public void sector(String key, String page, boolean statement) throws Exception` | One business's page, as a click on its row and a chip would open it, in a view. |
| 84 | 3 | `public void sectorsMore(boolean more) throws Exception` | The Sectors list's "with nothing built" line opened or folded. |
| 89 | 8 | `public void division(String label) throws Exception` | Freight's Operations page on one of its divisions, by the words on its chip. |
| 99 | 3 | `public void government(String page) throws Exception` | A Government page, as its chip opens it. |
| 104 | 1 | `public void wide() throws Exception` | The page on show opened wide: the path line's Wide. |
| 107 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 110 | 1 | `public void redraw() throws Exception` | The page on show drawn again, after a check changed the city under it. |
| 113 | 1 | `public boolean inPanel() throws Exception` | Whether the page on show is drawn in the panel. |
| 116 | 4 | `public String showing() throws Exception` | The screen on show, and the page of it: "showGovernmentMenu\|Output". |
| 121 | 4 | `private void act(Runnable r) throws Exception` |  |
| 127 | 13 | `private void settle() throws Exception` | Two pulses and their layout. |

### what is on the page (lines 141-247)

| line | len | member | says |
|---:|---:|---|---|
| 144 | 7 | `public List<String> words() throws Exception` | Every line of words on the page, in the order drawn. |
| 153 | 6 | `public String at(String id) throws Exception` | The words of the node with an id on the page ("label \| figure \| note"), or null when the page has none. |
| 161 | 7 | `public List<String> all(String prefix) throws Exception` | The words of every node whose id starts so, each after its id, in the order drawn. |
| 170 | 10 | `public String styleOf(String id, String words) throws Exception` | The style of the first words reading so under the node with an id, or null: what colour they are in. |
| 182 | 7 | `public void click(String id) throws Exception` | A click on the node with an id, or (its hand being on a node in it) the first node in it that takes one. |
| 191 | 10 | `public void tile(String label) throws Exception` | The top strip's tile under a label ("GDP") clicked: the node over its words that takes the click. |
| 203 | 44 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: every node past the page's edge or its card's, every text cut short, every two texts one over the other. |

### the walk (lines 248-324)

| line | len | member | says |
|---:|---:|---|---|
| 251 | 5 | `private Node sheet()` | The page with its frame over it: the column the page's scroller stands in, under the sheet, so the head, the figures and the chips over it are read with it. |
| 257 | 5 | `private static Node find(Node n, String id)` |  |
| 264 | 6 | `private static void every(Node n, java.util.function.Consumer<Node> see)` | Every node shown under one, itself first. |
| 271 | 5 | `private static List<Text> texts(Node n)` |  |
| 277 | 5 | `private static String said(Node n)` |  |
| 283 | 1 | `private static String flat(String s)` |  |
| 286 | 6 | `private static boolean drawn(Node n)` | Whether a node puts ink on the screen: words, a shape with a paint, a canvas, or a region with a ground or an edge. |
| 293 | 7 | `private static boolean ground(Region r)` |  |
| 302 | 7 | `private static Region cardOf(Node n, Node root)` | The nearest card a node stands in: a region with a ground or an edge of its own, big enough to be one. |
| 311 | 7 | `private static boolean clipped(Node n)` | Whether something over a node clips it (a chart's window). |
| 319 | 5 | `private static String name(Node n)` |  |

