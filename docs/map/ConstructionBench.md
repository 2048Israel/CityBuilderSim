# ConstructionBench.java - 588 lines · 69 methods · 1 constants · interface

`ham/citybuildersim/ui/ConstructionBench.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The construction page in the game's own window, for ConstructionPageCheck: the page opened by the doors it has, the four figures, the
> queue's gauge, the list's groups and rows, the finish bars on their one time line and Pull down's list read off the nodes as they are
> drawn, a button pressed as a player's hand presses it, and what does not fit on the page in the width it has.
> 
> <p>WHY. A tag that says City for a site the foreign crews alone are on, a finish bar drawn to the wrong month or on its own axis, a row in
> the wrong group, throw nothing and fit as well as the right ones, and KeptBench, which compares a page with itself, sees none of them. The
> measure of a page is MoneyBench's (its faults(), which this bench holds and does not change) and the window is its FrameBench's, as
> RankingsBench's are; what is the model's is left to the check, which calls the model itself. The nodes carry what a bench reads them by
> (ConstructionScreen.ROW, GROUP, HEAD, TAG, FINISH, AXIS, MARK, MARK_MONTHS), set on every draw.

**Uses:** [ConstructionScreen](ConstructionScreen.md) (44), [FrameBench](FrameBench.md) (23), [PagePictures](PagePictures.md) (20), [FollowBench](FollowBench.md) (19), [Palette](Palette.md) (7), [MoneyBench](MoneyBench.md) (2), [BuildingManager](BuildingManager.md) (2), [PanelPieces](PanelPieces.md) (2), [PageDock](PageDock.md) (2), [Game](Game.md) (1)

**Used by (2):** [ConstructionPageCheck](ConstructionPageCheck.md), [KeptCheck](KeptCheck.md)

## Sections

| line | section |
|---:|---|
| 51 | · where the window stands |
| 108 | · doors |
| 172 | · what the page says |
| 356 | · Pull down |
| 572 | · the page's place |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 471 | `ConstructionBench.PULL_DOCK` | `ConstructionScreen.PULL_DOCK, STAGED_DOCK = ConstructionScreen.STAGED_DOCK` | The dock's page keys: Pull down's picker, and its staging card. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `public final MoneyBench money` | The Bench's window: this bench holds the Bank's (MoneyBench) for its measure of a page. |
| 44 | `public final FrameBench frame` |  |
| 523 | `private List<String> newInDock` | The dock's nodes that monthKeeps() found new, each as its class, its text and its style classes: what a failed count says it was. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 27 | 562 | **type** `public final class ConstructionBench` | The construction page in the game's own window, for ConstructionPageCheck: the page opened by the doors it has, the four figures, the queue's gauge, the list's groups and rows, the finish bars on their one time line a... |
| 30 | 2 | **type** `public record RowView(String key, String group, String name, List<String> tags, List<String> tagColours, St...` | One row of the list as drawn: its site, its group (city, theirs or shells), its name, its tags with the colour each is drawn in, its finish. |
| 34 | 1 | **type** `public record MarkView(String name, double told, double read, double end)` | A mark of the gauge as drawn: which, the months it was told, the months its place on the bar reads as, and the bar's end. |
| 37 | 1 | **type** `public record GaugeView(List<MarkView> marks, List<String> words)` | The queue's gauge: its marks, and the words on it. |
| 40 | 1 | **type** `public record AxisView(double end, List<String> words, List<Double> months)` | The time line's years over the finish bars: its end in months, and each mark's words and months. |
| 46 | 4 | `public ConstructionBench(Game g) throws Exception` |  |

### where the window stands (lines 51-107)

| line | len | member | says |
|---:|---:|---|---|
| 54 | 3 | `public boolean shown() throws Exception` | Whether the construction page is the page on show. |
| 59 | 1 | `public String mode() throws Exception` | How the sheet is laid now: "panel", "wide", "ground" or "menu". |
| 62 | 1 | `public String tab() throws Exception` | The level the screen is on, as it holds it: Sites or Pull down once the page has drawn (an old name is read as homeOf() reads it). |
| 65 | 1 | `public String focus() throws Exception` | The site the page was opened at, or null. |
| 68 | 1 | `public List<String> crumbs() throws Exception` | The words on the path line's crumbs. |
| 71 | 1 | `public List<String> pathWords() throws Exception` | The words of the path line as drawn, buttons included. |
| 74 | 1 | `public static String homeOf(String tab)` | What a name of the old tabs lands on. |
| 76 | 1 | `public static String list()` |  |
| 78 | 1 | `public static String pullDown()` |  |
| 81 | 1 | `public static String toneBad()` | The colours a figure is drawn in: bad (a stalled queue), amber (past the knee) and plain. |
| 83 | 1 | `public static String toneWarn()` |  |
| 85 | 1 | `public static String toneHead()` |  |
| 88 | 1 | `public static double timelineMax()` | The longest the time line runs, in months. |
| 91 | 1 | `public static double gaugeEnd(double queue, double knee, double foreign)` | How far past its ticks and the queue the gauge's bar runs, and the end it has for these. |
| 94 | 1 | `public static int[] marksOf(double axis)` | The years the time line marks for an axis of this many months. |
| 97 | 1 | `public static String ordinal(int n)` | A place in a list as the order says it. |
| 100 | 1 | `public static boolean citysByPayers(ham.citybuildersim.BuildingManager bm, String key)` | Whether the model's payers make a site the city's (ConstructionScreen.citysByPayers()), and the groups the page makes of the sites on. |
| 103 | 4 | `public static List<List<String>> groups(ham.citybuildersim.BuildingManager bm)` | The sites the page lists, by group: the city's in the order its crews serve them, the city's that only the foreign crews are on, and the others. |

### doors (lines 108-171)

| line | len | member | says |
|---:|---:|---|---|
| 111 | 6 | `public void open() throws Exception` | The page opened by the screen's own hand, as a link to it does (a press on the rail would open Build). |
| 119 | 6 | `public void openSite(String key) throws Exception` | The page opened at a site, as a build card's "N on site" does. |
| 127 | 6 | `public void openTab(String name) throws Exception` | The page opened on a tab by name, as the screen's own showTab does ("Sites", "Timeline", "Demolish", "Pull down"). |
| 135 | 8 | `public void leftOn(String name) throws Exception` | The screen left on an old tab's name, as an old state is (KeptBench sets the field), and the page drawn. |
| 145 | 8 | `public void fresh() throws Exception` | Nothing picked, the find box empty and no site open: the page as a new city has it. |
| 155 | 1 | `public void pathButton(String words) throws Exception` | The path line's button with these words clicked ("Pull down", "Wide"). |
| 158 | 1 | `public void crumb(String words) throws Exception` | A crumb of the path line clicked. |
| 161 | 1 | `public void size(double width, double height) throws Exception` | The window made this size. |
| 164 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 167 | 1 | `public void fold() throws Exception` | The sheet folded back to the panel. |
| 170 | 1 | `public void wide() throws Exception` | The sheet made wide, as the path line's Wide does. |

### what the page says (lines 172-355)

| line | len | member | says |
|---:|---:|---|---|
| 175 | 1 | `public List<String> words() throws Exception` | Every word on the page, in order. |
| 178 | 1 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words (MoneyBench's own measure). |
| 181 | 1 | `public List<String> faultsNarrowed() throws Exception` | ...the same with the page's first long words held to a letter's width: what the fault finder must see. |
| 184 | 13 | `public List<String[]> figures() throws Exception` | The four figures of the strip, each its label, its value and its note. |
| 199 | 14 | `public String figureStyle(String label) throws Exception` | The tone a figure's value is drawn in, by the figure's label: the colour its style names. |
| 215 | 18 | `public GaugeView gauge() throws Exception` | The queue's gauge as drawn: where each mark stands on the bar, in months. |
| 235 | 17 | `public AxisView axis() throws Exception` | The years written over the finish bars, or null where no site is on. |
| 254 | 12 | `public List<String> order() throws Exception` | The page's heads and rows in the order they are on it: "head:city", "head:theirs", "head:shells", then "row:" and a site's key. |
| 268 | 9 | `public String head(String kind) throws Exception` | The words of a head of the list, by its kind (city, theirs, shells), or null where the page has none. |
| 279 | 9 | `public List<RowView> rows() throws Exception` | Every site row on the page, in order. |
| 290 | 4 | `public RowView row(String key) throws Exception` | The row of a site, or null. |
| 295 | 28 | `private static RowView view(Node row)` |  |
| 325 | 7 | `public Object rowNode(String key) throws Exception` | The node of a site's row, to see it kept. |
| 334 | 18 | `public boolean pressIn(String key, String words) throws Exception` | A button of a site's row, by its words, pressed as a player's hand presses it; false with none. |
| 354 | 1 | `public boolean press(String starts) throws Exception` | The nearest clickable node at or above the words, pressed. |

### Pull down (lines 356-571)

| line | len | member | says |
|---:|---:|---|---|
| 359 | 15 | `public List<String[]> picker() throws Exception` | Pull down's list as drawn, in order: each head's kind and words, and each row's kind, name and count as written. |
| 376 | 10 | `public String heldLine(String name) throws Exception` | The line a Pull down row of a standing kind says about the ones kept back ("17 of 18 can go: the last one builds"), or null where it says none. |
| 388 | 14 | `public boolean pickRow(String name, boolean shell) throws Exception` | A row of Pull down's list picked as a click on it picks it (a shell's with shell); false with none. |
| 404 | 1 | `public String picked() throws Exception` | What is picked now, and whether it is a shell. |
| 407 | 7 | `public TextField find() throws Exception` | The find box's node, to see it kept; null where the page has none. |
| 416 | 12 | `public boolean type(String text) throws Exception` | Words typed in the find box, as the player's typing makes them; false where the page has none. |
| 430 | 7 | `public String found() throws Exception` | The text in the find box now, or null with none. |
| 439 | 12 | `public boolean pressButton(String words) throws Exception` | A button of the page with these words, fired as its action is (Discard, Demolish 1); false with none. |
| 453 | 7 | `public List<String> buttons() throws Exception` | The words of the page's buttons, in order. |
| 462 | 4 | `private void walkPage(java.util.function.Consumer<Node> each)` | The page's nodes as the player sees it: the panel's sheet and, while Pull down is docked beside it (UX23, slice 18), the dock's cards. |
| 468 | 1 | `public String docked() throws Exception` | The page whose cards are docked beside the panel (the dock's own key), or null with none. |
| 474 | 1 | `public static String away()` | What the path line's button reads while Pull down is docked, and puts it away. |
| 477 | 1 | `public List<String> dockedWords() throws Exception` | Every word of the docked cards, in order; none with nothing docked. |
| 480 | 7 | `public String dockHead() throws Exception` | The dock's head, its first words ("Construction › Pull down"); "" with none docked. |
| 489 | 13 | `public boolean closeDock() throws Exception` | The dock's × pressed, as a hand presses it; false with none docked. |
| 504 | 8 | `public double[] dockScroll() throws Exception` | Where the dock is scrolled to: {px from the top, its run, its window}; null with none docked. |
| 514 | 7 | `public void dockScrollTo(double px) throws Exception` | The dock scrolled to a pixel (as the wheel does: its value is a fraction of the run), and laid out. |
| 526 | 1 | `public List<String> newInDock()` | The dock's nodes the last monthKeeps() found were not there before the month. |
| 529 | 24 | `public int[] monthKeeps() throws Exception` | How many nodes are the ones they had across a month played and drawn: {the panel's, those kept, the dock's, those kept}; newInDock() names the dock's new ones. |
| 555 | 6 | `public void pullDownOn(String kind) throws Exception` | The map card's Pull down for a kind, as the card presses it (ConstructionScreen.pullDownOn): the kind picked and staged, nothing pulled down. |
| 563 | 8 | `public void pick(String name, boolean shell, long count) throws Exception` | The screen's own pick set, as the row's click sets it, and the page drawn. |

### the page's place (lines 572-588)

| line | len | member | says |
|---:|---:|---|---|
| 575 | 1 | `public double[] scroll() throws Exception` | The page's scroller: its place in pixels, its run and its window's height, or null. |
| 578 | 1 | `public void scrollTo(double px) throws Exception` | The page scrolled to this many pixels from its top. |
| 580 | 7 | `private static List<String> labelsOf(Node under)` |  |

