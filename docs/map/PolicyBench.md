# PolicyBench.java - 1,566 lines · 132 methods · 5 constants · interface

`ham/citybuildersim/ui/PolicyBench.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Policy in the game's own window, for PolicyPagesCheck: each page opened by the screen's own door, a hub tile or a link pressed as a
> player's hand presses it, what the hub says of the city (its needs and its tiles) as the screen's pure methods give it, and what
> does not fit on a page in the width it has.
> 
> <p>WHY. A page fails by being cut, and a figure by saying what the model does not hold: neither throws, and KeptBench, which
> compares a page with itself, sees neither. The measure of a page is MoneyBench's (its faults(), which this bench holds and does
> not change), and the window is its FrameBench's, so a Policy page is measured as the Bank's and Trade's are. Every method here
> is one more door or one more reading of the same window; a later slice that draws another page adds its own.

**Uses:** [PolicyScreen](PolicyScreen.md) (61), [FrameBench](FrameBench.md) (58), [FollowBench](FollowBench.md) (55), [Pieces](Pieces.md) (32), [PagePictures](PagePictures.md) (28), [ResearchScreen](ResearchScreen.md) (9), [Frame](Frame.md) (8), [Game](Game.md) (7), [FloorView](FloorView.md) (6), [SankeyPane](SankeyPane.md) (4), [PageDock](PageDock.md) (3), [MoneyBench](MoneyBench.md) (2), [ZoningScreen](ZoningScreen.md) (2), [Kept](Kept.md) (2), [Ladder](Ladder.md) (2), [Palette](Palette.md) (2), [ChartModel](ChartModel.md) (2), [LandScreen](LandScreen.md) (1), [Sankey](Sankey.md) (1), [KeptBench](KeptBench.md) (1)

**Used by (3):** [KeptCheck](KeptCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md)

## Sections

| line | section |
|---:|---|
| 44 | · what the screen lists |
| 64 | · where the window stands |
| 678 | · doors |
| 746 | · the hub as the screen reads it |
| 783 | · a dial staged and applied, as the tray's Apply does it |
| 828 | · Taxes (UX23): its dials and Who pays' rows, as the page draws them |
| 935 | · YOUR TAXES (TXS1): a row each for the four taxes, and the three together, as the page draws them |
| 1132 | · Wages and Credit (UX23): the lines and the sliders as the page draws them |
| 1360 | · History, as a decision's door opens it |
| 1384 | · Promises (UX23): the list by whom and the flow, as the page draws them |
| 1466 | · Research (UX23): the one page as it draws it |
| 1547 | · the pulses |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `PolicyBench.TAX_NAMES` | `List.of(PolicyScreen.TAX_NAMES)` | The four taxes' names, profit to property. |
| 50 | `PolicyBench.STEP_INCOME` | `PolicyScreen.STEP_INCOME` | A quarter of a point, the step of every income rate and of a sector's own move off one (PolicyScreen.STEP_INCOME). |
| 123 | `PolicyBench.WHO_DOCK` | `PolicyScreen.WHO_DOCK, PROMISE_DOCK = PolicyScreen.PROMISE_DOCK` | The dock's page keys: Who pays', and a promise's by its page name. |
| 243 | `PolicyBench.HAIR` | `1` | The tray's own words and a hair's room either way: two parts closer than this are not taken to lie over each other. |
| 938 | `PolicyBench.TOGETHER` | `PolicyScreen.TOGETHER_ROW` | The first row's name among the rows of YOUR TAXES: the three income taxes together. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `public final MoneyBench money` | The Bank's bench, held for its measure of a page (faults(), words()): its window is this bench's. |
| 35 | `public final FrameBench frame` |  |
| 36 | `private final Game g` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 25 | 1542 | **type** `public final class PolicyBench` | Policy in the game's own window, for PolicyPagesCheck: each page opened by the screen's own door, a hub tile or a link pressed as a player's hand presses it, what the hub says of the city (its needs and its tiles) as ... |
| 28 | 1 | **type** `public record NeedView(String tone, String figure, String sentence, String line, String area, String dial, ...` | One thing the hub puts to the player, as PolicyScreen.needs() says it: the screen's own record, copied out of the package. |
| 31 | 1 | **type** `public record TileView(String area, String title, String figure, String unit, String line, String more, int...` | One area's tile, as PolicyScreen.tiles() says it. |
| 38 | 5 | `public PolicyBench(Game g) throws Exception` |  |

### what the screen lists (lines 44-63)

| line | len | member | says |
|---:|---:|---|---|
| 53 | 1 | `public static List<String> areas()` | The areas the hub has a tile and the head a chip for, in order. |
| 56 | 1 | `public static List<String> oldDoors()` | The areas reachable only by their old doors. |
| 59 | 1 | `public static List<String> pagesOf(String area)` | The pages of an area, in their tabs' order. |
| 62 | 1 | `public static String[] homeOf(String area, String page)` | Where an old name lands: the area and page, as open() asks. |

### where the window stands (lines 64-677)

| line | len | member | says |
|---:|---:|---|---|
| 67 | 7 | `public String at() throws Exception` | Where Policy stands: "hub", "Taxes/Profit", or the screen on show in brackets when it is not Policy's. |
| 76 | 1 | `public static boolean onTheDials(String area, String page)` | Whether an old door's names are set on The dials now (UX22: Money's policy rate, its reform, and Money with no page): open() lands there, on no Policy page. |
| 79 | 1 | `public static String dialsRow(String page)` | ...and the row of The dials such a name lands on (MoneyBench.RATE or MoneyBench.REFORM). |
| 82 | 1 | `public String bankAt() throws Exception` | Where the Bank tab stands ("central/The dials"), whatever screen is on show: where a door out of Policy to the central bank went. |
| 88 | 6 | `public String landAt() throws Exception` | Where the Land office stands, whatever screen is on show (UX21 moved Zoning there from Policy): "Buy ground", or "Zoning/The ground" and "Zoning/zone:Agriculture" on its Zoning tab (the forest law is on the ground's p... |
| 96 | 1 | `public static boolean onTheLand(String area)` | Whether an old door's area is Zoning, which is the Land office's now (UX21): open() lands there, on no Policy page. |
| 99 | 1 | `public boolean dialInView(String key) throws Exception` | Whether the top of a dial's card on The dials stands in the window of the page's scroller: where a door that names the dial lands. |
| 102 | 3 | `public String servicesAt() throws Exception` | Where Services stands, its area and page ("Education/After school"), whatever screen is on show: where a door out of Policy went. |
| 107 | 5 | `public List<String> words() throws Exception` | Every word on the page, in order: the panel's, then the cards docked beside it while a page is docked (UX23, slice 18: Who pays, a promise's page). |
| 114 | 1 | `public List<String> sheetWords() throws Exception` | Every word in the panel alone: the page under the dock. |
| 117 | 1 | `public List<String> dockedWords() throws Exception` | Every word of the docked cards, in order; none with nothing docked. |
| 120 | 1 | `public String docked() throws Exception` | The page whose cards are docked beside the panel (the dock's own key), or null with none. |
| 126 | 7 | `public String dockHead() throws Exception` | The dock's head, its first words ("Taxes › Who pays"); "" with none docked. |
| 135 | 13 | `public boolean closeDock() throws Exception` | The dock's × pressed, as a hand presses it; false with none docked. |
| 150 | 9 | `public List<String> whomOpen() throws Exception` | The keys of the list's rows marked open (the promise whose page is docked), top to bottom. |
| 161 | 8 | `public double[] dockScroll() throws Exception` | Where the dock is scrolled to: {px from the top, its run, its window}; null with none docked. |
| 171 | 7 | `public void dockScrollTo(double px) throws Exception` | The dock scrolled to a pixel (as the wheel does: its value is a fraction of the run), and laid out. |
| 180 | 20 | `public int[] monthKeeps() throws Exception` | How many nodes are the ones they had across a month played and drawn: {the panel's, those kept, the dock's, those kept}. |
| 202 | 14 | `private boolean pressDockedExact(String words) throws Exception` | A label of the docked cards with exactly these words pressed as a hand presses it (the nearest node at or above it with a click of its own); false with none. |
| 218 | 11 | `private boolean taxTab(String words) throws Exception` | A tab of either text strip on Taxes, including one in the dock. |
| 231 | 4 | `private void walkPage(java.util.function.Consumer<Node> each)` | The page's nodes as the player sees it: the panel's sheet, then the cards docked beside it while a page is docked. |
| 237 | 1 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words (MoneyBench's own measure). |
| 240 | 1 | `public List<String> faultsNarrowed() throws Exception` | ...the same with the page's first long words held to a letter's width: what the fault finder must see. |
| 253 | 55 | `public List<String> trayFaults() throws Exception` | The staged tray on show (Pieces.stagedTray, TXS1-T), in the panel or wide: what of it, or of the page column it stands in, reaches past either side of the sheet ({@link Frame#PANEL_WIDTH} in the panel), which of its w... |
| 310 | 7 | `private Node trayCaption()` | The tray's caption on show, STAGED; null with none. |
| 322 | 10 | `private static List<Node> trayParts(Node up, Node root)` | What under `up` is drawn as one thing, in the tray rooted at `root`: a chip (a child of the changes' flow, the caption's own row aside), a bar, a button, each whole; else each word, (i) and icon. |
| 334 | 3 | `private static boolean whole(Node n)` | Whether the tray draws this as one thing: a chip, a bar, a button. |
| 339 | 4 | `private static boolean chip(Node n)` | Whether this is one of the tray's chips: a child of the changes' flow, the caption's row aside, or of the open fold's. |
| 348 | 11 | `private static javafx.geometry.Bounds seen(Node n)` | A part's scene bounds as the eye has them: inside the open fold, cut to the fold's view, since what it scrolls out of view is not on show (REV-TXS1-T delta 2); null with nothing of it on show. |
| 361 | 4 | `private static boolean inWhole(Node n, Node up)` | Whether something between `n` and `up` (`up` not counted) is a whole. |
| 367 | 13 | `private static javafx.geometry.Bounds drawn(Node part)` | The scene bounds of everything a part of the tray draws: what its words, marks, chips, bars and buttons cover together; null with none on show. |
| 386 | 51 | `public List<String> trayOrder() throws Exception` | The tray's order (REV-TXS1-T): THE BUDGET there, and what it draws - its words, its bars, its (i) - between the changes and the buttons, below the one and above the other stacked, or right of the one and left of the o... |
| 439 | 5 | `private static javafx.geometry.Bounds union(javafx.geometry.Bounds a, javafx.geometry.Bounds b)` | Two boxes as one, either null: the other. |
| 446 | 7 | `public double[] trayWidths() throws Exception` | The tray on show's width and the least its row needs (Pieces.TrayPane): narrower than the second, it is stacked. |
| 459 | 14 | `public double[] trayGiven(double width) throws Exception` | The tray on show given this width, as a sheet that narrow would give it, and laid again: its width and its row's need after. |
| 475 | 12 | `public List<String> trayChips() throws Exception` | The chips the tray shows, the earlier changes' "+N earlier" among them, by their words; empty with no tray. |
| 489 | 7 | `private Node earlierChip()` | The earlier changes' chip on show ("+N earlier"); null with none. |
| 498 | 7 | `public String trayEarlierTip() throws Exception` | The earlier changes' chip's tooltip, as it stands on the chip now ("Also staged:", then a line a change); null with no chip or no tooltip on it. |
| 507 | 10 | `public boolean pressEarlier() throws Exception` | The earlier changes' chip clicked, as a hand clicks it: the fold opens, or shuts. |
| 519 | 11 | `public List<String> trayFold() throws Exception` | The chips the open fold holds, by their words, in its order (the order moved); empty with the fold shut or no tray. |
| 532 | 12 | `public boolean scrollFold(double share) throws Exception` | The open fold scrolled to this share of its travel, 0 its top and 1 its foot, as the wheel leaves it: the fold alone laid out again. |
| 546 | 11 | `public List<String> trayFoldInView() throws Exception` | The open fold's chips some of which the eye sees in its view now, by their words, in its order; empty with the fold shut. |
| 559 | 14 | `public boolean removeTrayChip(String words) throws Exception` | The × of the tray's chip with these words clicked, among the newest or in the open fold: that change taken out of the set. |
| 575 | 8 | `private static javafx.scene.control.ScrollPane scrollerBeside(Node up, Node n)` | A scroller on show under `up` that does not hold `n`: the page's, beside the tray `n` is in. |
| 585 | 4 | `private static boolean holds(Node up, Node n)` | Whether `up` is `n` or holds it. |
| 591 | 9 | `private static String words(Node n)` | A node's words for a fault's line: a Text's or a label's own, or the first a box holds. |
| 606 | 19 | `public Boolean trayStacked() throws Exception` | Whether the tray on show lays its parts side by side (the wide sheet's row: the budget and the buttons beside the changes) or stacked (the panel's: the changes, then the budget, then Apply and Discard side by side): i... |
| 627 | 1 | `public static String zonePage(String sector)` | Zoning's page for a zone of this sector (ZoningScreen.zonePage), for open("Zoning", page). |
| 630 | 13 | `public List<String> scrollers() throws Exception` | Every scroll pane on show in the window, the sheet's first: its size, its run and where it stands (what a failing scroll says of itself). |
| 648 | 6 | `public double[] pageScroll() throws Exception` | The page's own scroller: the largest scroll pane in the sheet's content, {place in pixels from its top, its run, its window's height}; null with none. |
| 656 | 7 | `public void pageScrollTo(double px) throws Exception` | The page's own scroller put at this many pixels from its top. |
| 664 | 13 | `private javafx.scene.control.ScrollPane pageScroller()` |  |

### doors (lines 678-745)

| line | len | member | says |
|---:|---:|---|---|
| 681 | 6 | `public void open(String area, String page) throws Exception` | An area and page opened by the screen's own hand, as every door on the tab opens one (the page null: the area's first). |
| 689 | 6 | `public void openHub() throws Exception` | The hub, at its top. |
| 697 | 7 | `public void pressTile(String area) throws Exception` | A hub tile pressed: the whole card is the door, so the press goes to the card that holds the area's title and its figure. |
| 706 | 6 | `public List<String> tileWords(String area) throws Exception` | The words a tile of the hub says, in order. |
| 714 | 8 | `public void press(String words) throws Exception` | A decision of the hub's latest, or any other words that are a door, pressed: the nearest node at or above the words with a click of its own. |
| 724 | 1 | `public boolean pressChip(String words) throws Exception` | A chip of a strip (Who pays' switch of the four taxes) pressed as its button is: it hears the action, not a click on the node, so press() does not find it. |
| 726 | 11 | `private Node tileNode(String area)` |  |
| 738 | 7 | `private static List<String> labelsOf(Node under)` |  |

### the hub as the screen reads it (lines 746-782)

| line | len | member | says |
|---:|---:|---|---|
| 749 | 9 | `public List<NeedView> needs() throws Exception` | What needs a decision, bad first, as the screen's pure needs() lists it. |
| 760 | 9 | `public List<TileView> tiles() throws Exception` | The five tiles, with each one's badge, as the screen's pure tiles() gives them. |
| 771 | 11 | `public List<String> decisionsOnPage() throws Exception` | The latest decisions as the hub's card draws them, top to bottom, each as its month's words, a space and its label: "m15 Profit tax to 16%". |

### a dial staged and applied, as the tray's Apply does it (lines 783-827)

| line | len | member | says |
|---:|---:|---|---|
| 786 | 16 | `public boolean stage(String dial, int steps) throws Exception` | The dial of this name on the page staged this many of its own steps from where it stands (held inside its ends), and the page drawn with its tray; whether it moved. |
| 804 | 1 | `public void apply(int staged) throws Exception` | The tray's Apply pressed: the button that says "Apply it" (one change staged) or "Apply all N". |
| 810 | 17 | `public void pressAction(String words) throws Exception` | An action button (Pieces.ActionButton), in the sheet or dock, pressed as a hand presses it: the press, the release and the click through the scene. |

### Taxes (UX23): its dials and Who pays' rows, as the page draws them (lines 828-934)

| line | len | member | says |
|---:|---:|---|---|
| 831 | 2 | **type** `public record LeverView(String key, String name, double min, double max, double step, double current, Strin...` | One dial of the page as the screen's Lever has it, with how the page reads its ends and its value, and what is staged on it (NaN: nothing). |
| 835 | 2 | **type** `public record RowView(String name, String base, String figure, String rate, String previous, boolean open, ...` | A payer as drawn, including the reading on the inline dial and any struck-through rate. |
| 839 | 1 | **type** `public record PayerNameRoom(String name, double room, double wordWidth)` | A payer's allocated text room against its longest unbroken word, measured in its actual font. |
| 842 | 31 | `public List<PayerNameRoom> payerNameRooms() throws Exception` | Every payer name in the dock, including the refund rows: no word may be forced to break into fragments. |
| 875 | 10 | `public LeverView lever(String key) throws Exception` | The dial of this key on the page (null when it is not drawn). |
| 887 | 1 | `public List<String> leverKeys() throws Exception` | The keys of every dial the page registered. |
| 890 | 7 | `public List<String> trayWords() throws Exception` | What the tray lists as staged, in the order moved. |
| 899 | 6 | `public void stageAt(String key, double value) throws Exception` | A dial of this key staged at this value, and the page drawn with its tray. |
| 907 | 6 | `public void stageAll(java.util.Map<String, Double> values) throws Exception` | Each dial staged at its value, in the map's order, and the page drawn once with its tray. |
| 915 | 6 | `public void stageQuiet(java.util.Map<String, Double> values) throws Exception` | These changes staged with no draw of their own: the next draw (a path's button pressed) shows them. |
| 923 | 3 | `public java.util.Map<String, Double> stagedValues() throws Exception` | An owned snapshot of the proposal, in staging order, so a scoped fixture can put it back exactly. |
| 928 | 1 | `public String whoTax() throws Exception` | The tax Who pays shows. |
| 931 | 3 | `public boolean unlinked() throws Exception` | Whether the three income rates have parted (there is no Unlink door now: the together row reads "three rates" while they stand apart). |

### YOUR TAXES (TXS1): a row each for the four taxes, and the three together, as the page draws them (lines 935-1131)

| line | len | member | says |
|---:|---:|---|---|
| 941 | 1 | **type** `public record TaxRowView(String tax, String words, String reading, boolean open, boolean downOn, boolean upOn)` | One row of YOUR TAXES: its tax ("together" for the first), the words under its name, the rate it reads, whether it is marked open, and whether its − and its + are on. |
| 944 | 21 | `public List<TaxRowView> yourTaxes() throws Exception` | The rows of YOUR TAXES as drawn, top to bottom: All three, Profit, Sales, Wage, Property. |
| 967 | 7 | `private Node taxRowNode(String tax)` | The row of this tax ("together" for the first) on the page, or null. |
| 976 | 12 | `public void pressTaxStep(String tax, int sign) throws Exception` | The − (sign below nought) or the + of a tax's row pressed as its button is, and the page drawn again; a button that is off does nothing, as it would for a hand. |
| 990 | 7 | `public void openTaxRow(String tax) throws Exception` | A tax's row pressed anywhere but on its buttons, as a player's hand presses it (the together row opens or shuts its card). |
| 999 | 12 | `public void pressBySector(String tax) throws Exception` | The "By sector ›" ("By pay band ›") button of a tax's row pressed. |
| 1013 | 10 | `private javafx.scene.control.Slider dialSlider(String card)` | The ladder's slider on the dial card with this title, as drawn (in the sheet or the dock), or null with no such card. |
| 1025 | 7 | `private javafx.scene.control.Button[] dialStepButtons(String card)` | The − and the + beside that ladder, or null. |
| 1034 | 8 | `public List<String> dragDial(String card, double to) throws Exception` | A dial card's thumb where a drag passes a value, not let go: the page's words then. |
| 1044 | 6 | `public double dialAt(String card) throws Exception` | Where a dial card's thumb stands, or NaN with no such card. |
| 1052 | 6 | `public boolean[] dialStepsOn(String card) throws Exception` | Whether the − and the + of a dial card's ladder are on, or null with no such card. |
| 1060 | 7 | `public void pressDialStep(String card, int sign) throws Exception` | The − (sign below nought) or the + of a dial card's ladder pressed as its button is, and the page drawn again; one that is off does nothing, as it would for a hand. |
| 1069 | 33 | `public List<RowView> payerRows() throws Exception` | The visible payers. |
| 1104 | 12 | `public void resetPayer(String key) throws Exception` | Press the actual Reset of this payer, even when several are set. |
| 1118 | 13 | `public boolean taxesInWindow() throws Exception` | The actual window edges too. |

### Wages and Credit (UX23): the lines and the sliders as the page draws them (lines 1132-1359)

| line | len | member | says |
|---:|---:|---|---|
| 1135 | 1 | `public static boolean oldDoorPage(String area, String page)` | Whether the page reached by these names is an old door's, drawn wide (PolicyScreen.oldDoorPage). |
| 1141 | 1 | **type** `public record MarkView(double at, String colour, String name, double x, double left, double top, double wid...` | One mark of a line: its value, the colour it is drawn in, its name, and where it stands (the centre of its tick as laid out); its name's box as laid out (left, top, width, height), whether the name is drawn, and its t... |
| 1147 | 7 | `public static List<String[]> floorRows(Game g, double floor)` | The minimum wage's effect rows at a real floor `floor` in a city, as the card draws them (REV-WGB1): each row's label, its figure before and after as the row's own writer prints them, and whether it is drawn moved. |
| 1156 | 1 | `public static String floorCaveat()` | The floor card's caveat, as its (i) says it (PolicyScreen.FLOOR_CAVEAT). |
| 1159 | 2 | **type** `public record FloorFigures(String floor, String floorCaption, String going, String goingCaption, String pai...` | The Wages page's floor figures as printed (PolicyScreen.FloorFigures, REV-WGB1): each names its date where the setting and next month's floor differ. |
| 1163 | 5 | `public static FloorFigures floorFigures(Game g, double floor)` | ...in a city with the floor dial at a real floor `floor` (the floor in force: nothing staged). |
| 1170 | 3 | `public static boolean datesDiffer(Game g, double set, double next)` | Whether the page dates a floor set at `set` against `next` in today's money, in a city (PolicyScreen.datesDiffer(): money, shares and zones). |
| 1178 | 18 | `public static List<ZoneView> layZones(double min, double max, double[] edges, String[] names, double width) throws Exception` | A line with these zones (each from its edge to the next, the last to `max`) and names, laid out alone at `width` (REV-WGB1): each zone's edges, whether its name is drawn, its width as written and its bar's tooltip. |
| 1198 | 3 | `public static String wageZone(Game g, double at)` | The name of the wage line's zone a figure in today's money stands in, in a city (PolicyScreen.wageZone(): FloorView's one boundary). |
| 1203 | 1 | **type** `public record KnobView(double at, String words, String zone)` | The Wages page's knob on its wage line: where it stands, its words, and the name of the zone it stands in (REV-WGB1). |
| 1209 | 6 | `public static KnobView wageKnob(Game g, double floor)` | The wage line's knob in a city with the floor dial at a real floor `floor` (the floor in force: nothing staged), as the page places it (PolicyScreen.wageKnob(), wageZones()): the floor the month will strike, never the... |
| 1217 | 1 | `public static double lineNameGap()` | The room a line keeps between two names in a row, and the most rows of names it holds (PolicyScreen.LINE_NAME_GAP, LINE_ROWS). |
| 1218 | 1 | `public static int lineRows()` |  |
| 1221 | 9 | `private static List<MarkView> marksOf(PolicyScreen.Line l)` | Line i's marks as laid out. |
| 1235 | 3 | `public static List<MarkView> layLine(double min, double max, double[] at, String[] names, double width) throws Exception` | A line on its own (WGB1): marks at these values with these names, in this order, on a scale from min to max, laid out at this width in a scene of its own as the page lays a line, and its marks read back. |
| 1240 | 3 | `public static List<MarkView> layLine(double min, double max, double[] at, String[] names, double width, double knob) throws Exc...` | ...with the knob at `knob` (NaN: none), as every line the page draws carries one (REV-WGB1: the bench laid its lines without). |
| 1245 | 11 | `private static PolicyScreen.Line lineOf(double min, double max, double[] at, String[] names, double width, double knob)` | Such a line built, in a scene of its own, its CSS applied and laid out. |
| 1258 | 1 | **type** `public record HoverView(double tickX, double knobX, String tip)` | Where the mouse was pointed on a line (the middle of a tick), where its knob stands, and the tooltip the mouse reaches there (null: none). |
| 1265 | 12 | `public static HoverView hoverTick(double min, double max, double[] at, String[] names, double width, double knob, int tick) thr...` | The mouse over tick i of such a line (REV-WGB1): the tooltip of the node the scene picks at the tick's middle, or of the nearest parent carrying one up to the line. |
| 1279 | 14 | `static Node picked(javafx.scene.Parent p, double x, double y)` | The node a parent picks at a point in its own coordinates (see hoverTick()); null when none of its children holds it. |
| 1295 | 1 | **type** `public record ZoneView(double from, double to, String name, double left, double right, boolean shown, doubl...` | One zone of a line: its ends as values and as laid out (left and right edge). |
| 1298 | 7 | **type** `public record LineView(String id, double min, double max, double width, double knob, double knobX, List<Mar...` | A line as drawn: whose it is ("floor" or the bank rule's name), its scale, its width, the knob (value and where it stands), its marks and zones, and whether its track is amber. |
| 1300 | 4 | `public double expectX(double v)` _(in PolicyBench.LineView)_ | Where a value stands across this line's width, as the line's scale puts it. |
| 1307 | 18 | `public List<LineView> lines() throws Exception` | Every line the page shows. |
| 1327 | 1 | **type** `public record SliderView(double min, double max, double step, double value, String reading)` | One slider of the page: its ends, its step, where it stands and the reading beside it. |
| 1330 | 11 | `public List<SliderView> sliders() throws Exception` | Every slider the page shows, in the order the page draws them. |
| 1343 | 6 | `public void stageFloor(double value) throws Exception` | A dial of the page staged at a value by its key, as the floor's Ladder does it (the floor keeps its own Apply), and the page drawn. |
| 1351 | 1 | `public boolean staged(String key) throws Exception` | Whether something is staged under the key. |
| 1354 | 6 | `public void unstageFloor() throws Exception` | The staged floor taken out again. |

### History, as a decision's door opens it (lines 1360-1383)

| line | len | member | says |
|---:|---:|---|---|
| 1363 | 1 | `public boolean historyShowing() throws Exception` | Whether History is the screen on show. |
| 1366 | 6 | `public int[] historyWindow() throws Exception` | The first and last month History's big chart shows. |
| 1374 | 9 | `public void historyWindowTo(int first, int last) throws Exception` | History's big chart put to show these months, as a hand's range does, so that a door that opens it at a month has a window to move. |

### Promises (UX23): the list by whom and the flow, as the page draws them (lines 1384-1465)

| line | len | member | says |
|---:|---:|---|---|
| 1387 | 1 | **type** `public record WhomView(String key, String page, String icon, int level, String figure, String says, String ...` | One row of the list by whom as the screen's pure whom() says it: the key, the sub-page, the icon, the alarm level it is coloured by, its words, its dials and its cost last month. |
| 1390 | 7 | `public List<WhomView> whom() throws Exception` | The six rows as the screen works them out, worst first. |
| 1399 | 10 | `public List<String> whomDrawn() throws Exception` | The keys of the rows on the page, top to bottom: the order they are drawn in. |
| 1411 | 9 | `public List<String> rowWords(String key) throws Exception` | Every word on one row of the list, in order. |
| 1422 | 10 | `public void pressRow(String key) throws Exception` | The row of this key pressed, as a player's hand presses it: the card is the door. |
| 1434 | 1 | `public String promisesView() throws Exception` | The view the switch shows. |
| 1437 | 1 | **type** `public record FlowView(List<String> nodes, List<String> boxes, java.util.Map<String, String> doors, int rib...` | What the Sankey on the page holds: the keys of its nodes, the keys of those drawn as a box, the keys of its doors and the doors. |
| 1440 | 15 | `public FlowView flow() throws Exception` | The flow drawn on the page, or null when there is none (the switch on By whom, or a month with nothing paid). |
| 1457 | 8 | `public void pressNode(String key) throws Exception` | A node of the flow clicked once, as the pointer would: its door opens. |

### Research (UX23): the one page as it draws it (lines 1466-1546)

| line | len | member | says |
|---:|---:|---|---|
| 1469 | 1 | **type** `public record ProblemView(String code, List<String> words)` | One problem in reach as drawn: its code and every word on its row (its name, and what it touches under it). |
| 1472 | 1 | **type** `public record LeverLine(String key, List<String> words, boolean shut)` | One lever's line as drawn: the key it is staged under, every word on it, and whether its dial is shut (disabled, greyed). |
| 1475 | 1 | **type** `public record FieldCard(String field, String icon, List<String> words, List<ProblemView> problems, List<Lev...` | One field's card as drawn: its field, the path of its icon, every word on it, its problems and its lever lines, in order. |
| 1478 | 1 | **type** `public record Way(String words, String door)` | The alarm's ways in as drawn: the pill's words and where it goes ("Build/Education", or "prize" for the scroll to the first prize line). |
| 1481 | 1 | **type** `public record ResearchPageView(boolean alarm, List<Way> ways, List<FieldCard> fields, List<String> lanes)` | The page as drawn: whether the alarm is on it, its ways in, the field cards top to bottom and the timeline's lanes (the fields), top to bottom. |
| 1484 | 20 | `public ResearchPageView researchPage() throws Exception` | The Research page on show, read from the nodes the screen marked (ResearchScreen's FIELD_OF and the others). |
| 1505 | 17 | `private static FieldCard fieldCard(Node card, String field)` |  |
| 1524 | 12 | `public List<String> wrappedWords() throws Exception` | The words on the page that take more than one line: a label that wraps whose height is over a line and a half of its own font's (the muted prose under a figure is one line at most). |
| 1538 | 8 | `public String needsLink(String area) throws Exception` | What the hub's row of this area has beside it as its second way in: its words and its door ("A school" and "Build/Education"), or null where it has none. |

### the pulses (lines 1547-1566)

| line | len | member | says |
|---:|---:|---|---|
| 1549 | 17 | `private void act(Runnable r) throws Exception` |  |

