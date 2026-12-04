# FinancesBench.java - 1,327 lines · 132 methods · 17 constants · interface

`ham/citybuildersim/ui/FinancesBench.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> Finances' pages in the real window, in the panel and wide, read from outside for FinancesPanelCheck (UX11): every page
> of the walk (PagePictures) opened as the player opens it, what a page must not do read off its nodes, the figures its
> head says, the tables it draws and the settings it offers.
> 
> <p>WHY. A page drawn in 560 px fails by being clipped, and a headline that contradicts its table fails by being read;
> neither throws. The readings are the window's own after its layout, so a page added to Finances is read the day it is
> added, with no list to keep.

**Uses:** [FrameBench](FrameBench.md) (54), [PagePictures](PagePictures.md) (49), [FinancesScreen](FinancesScreen.md) (48), [SheetTable](SheetTable.md) (32), [FundScreen](FundScreen.md) (23), [Palette](Palette.md) (11), [Pieces](Pieces.md) (8), [FinanceFigures](FinanceFigures.md) (7), [PageDock](PageDock.md) (7), [Debt](Debt.md) (6), [Game](Game.md) (4), [Settings](Settings.md) (4), [CityNeeds](CityNeeds.md) (3), [SummaryScreen](SummaryScreen.md) (3), [FundView](FundView.md) (3), [TimeChart](TimeChart.md) (2), [BottomConsole](BottomConsole.md) (2), [CorporateBond](CorporateBond.md) (1), [Kept](Kept.md) (1), [PanelPieces](PanelPieces.md) (1)

**Used by (4):** [FinancesPanelCheck](FinancesPanelCheck.md), [FrameCheck](FrameCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md)

## Sections

| line | section |
|---:|---|
| 85 | WHAT A PAGE MUST NOT DO |
| 194 | WHAT A PAGE SAYS |
| 232 | · the head's figures |
| 394 | · the tables |
| 429 | · the settings, the doors and the boxes |
| 594 | · the fund's chart |
| 617 | · a table not written for |
| 638 | THE HUB'S BALANCE SHEET, ITS BAND AND ITS STANDING ORDERS (UX22) |
| 755 | · the dock's scroller (UX22: PageDock scrolls where the cards are taller than the room above the console) |
| 890 | · the position's one page: its cards and jump chips (UX22) |
| 1028 | · the book: a card a line, and one ticket (UX22) |
| 1137 | THE CITY'S FUND, ONE PAGE, ITS RULES DOCKED (UX22) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 27 | `FinancesBench.SIDE_PX` | `1.0` | How far past the sheet's side a node may lie (px): the layout's rounding. |
| 30 | `FinancesBench.OVERLAP_PX` | `3.0` | How far two words' boxes may share each way (px): a line's leading and the rounding. |
| 33 | `FinancesBench.LEAST_TYPE` | `Palette.SIZE_CAPTION, LEAST_CELL = Palette.SIZE_LABEL, LEAST_PARAGRAPH = Pale...` | The least type on a page (px), the least in a table's cells, and the least in a paragraph of this many lines. |
| 34 | `FinancesBench.PARAGRAPH_LINES` | `3` |  |
| 37 | `FinancesBench.TABLE_COLUMNS` | `4` | The columns that make a grid of words a table. |
| 655 | `FinancesBench.SERVICE_TOP` | `FinancesScreen.SERVICE_TOP` | How far a band runs, as a share of the take: where its lines' shares are placed (FinancesScreen.SERVICE_TOP). |
| 878 | `FinancesBench.CONSOLE_ABOVE` | `BottomConsole.ABOVE` | How far the console's shell and knob stand over the dock's foot at least: the gap between them (BottomConsole.ABOVE). |
| 893 | `FinancesBench.POSITION` | `FinancesScreen.AREAS [ 0 ]` | The area the position's one page is of. |
| 896 | `FinancesBench.POSITION_CARDS` | `List.of(FinancesScreen.SERVICE_CARD, FinancesScreen.HOLDERS_CARD, FinancesScr...` | The position's cards, in the order the page draws them, and the jump chip that scrolls to each (the same place in both lists). |
| 897 | `FinancesBench.POSITION_CHIPS` | `List.of(FinancesScreen.JUMP_CHIPS)` |  |
| 900 | `FinancesBench.POSITION_OLD_PAGES` | `List.of("Overview", "Debt service", "Home & abroad", "Your rate")` | The names of the position's four old pages, the first the one that is left; the other three were the cards' names, which a door still opens it by. |
| 1019 | `FinancesBench.POSITION_PAGE` | `FinancesScreen.POSITION_PAGES [ 0 ], DEBT_SERVICE_TITLE = FinancesScreen.DEBT...` | The page the position is, its debt service card's title, and the key its cards are docked under (FinancesScreen's), for the check to ask for. |
| 1031 | `FinancesBench.BOOK` | `FinancesScreen.AREAS [ 1 ], BOOK_DOCK = FinancesScreen.BOOK_DOCK, CASH_PAYS =...` | The book's area, the key its ticket is docked under (FinancesScreen's), and what the ticket's new chip is called. |
| 1142 | `FinancesBench.FUND` | `FundScreen.AREA, FUND_DOCK = FundScreen.DOCK` | The fund's area, its pages as the walk lists them, and the key its rules are docked under (FundScreen's). |
| 1149 | `FinancesBench.FUND_RULES` | `List.of(FundScreen.RULE_NAMES)` | The words the rules' switch names its two rules by. |
| 1152 | `FinancesBench.FUND_RESULTS` | `FundScreen.SEARCH_ROWS` | The most results the list shows before Show more (FundScreen.SEARCH_ROWS). |
| 1204 | `FinancesBench.FUND_CASH` | `FundScreen.CASH` | The cash block's key. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `public final FrameBench frame` | The window the pages are in, and its presses. |
| 41 | `private final Game g` |  |
| 42 | `private List<PagePictures.Page> pages` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 24 | 1304 | **type** `public final class FinancesBench` | Finances' pages in the real window, in the panel and wide, read from outside for FinancesPanelCheck (UX11): every page of the walk (PagePictures) opened as the player opens it, what a page must not do read off its nod... |
| 44 | 5 | `public FinancesBench(Game g) throws Exception` |  |
| 51 | 5 | `public FinancesBench(FrameBench frame, Game g) throws Exception` | The same reading over a window another bench has opened (UX22): the tables, boxes and figures of the Bank's bond market are read as Finances' were. |
| 58 | 1 | `public void again() throws Exception` | The walk's pages listed again: the book and the fund's holdings moved. |
| 61 | 8 | `public List<String> pages()` | The walk's names of Finances' pages ("finances-the-book-every-piece"), the wide forms and Borrow's own left out. |
| 71 | 7 | `public void open(String name) throws Exception` | A page of the walk opened, as the player's press opens it. |
| 80 | 1 | `public void wide() throws Exception` | The page on show laid wide (Wide pressed). |
| 83 | 1 | `public String at() throws Exception` | The screen's page: its area, and its page's name. |

### WHAT A PAGE MUST NOT DO (lines 85-193)

| line | len | member | says |
|---:|---:|---|---|
| 90 | 32 | `public List<String> faults() throws Exception` | The faults of the page on show, each a line: past the sheet's side, words cut, words over words, type too small; in the panel, the cut, the overlaps and the side of the cards docked beside it too. |
| 124 | 4 | `private static Text inner(Labeled l)` | A control's drawn text (its skin's), or null before its skin. |
| 129 | 7 | `private static void side(Node n, Bounds sheet, List<String> out)` |  |
| 137 | 13 | `private static void overlaps(List<Text> words, List<String> out)` |  |
| 152 | 12 | `private static Bounds seen(Node n)` | A text's box in the scene; null where a scroller it is in has it scrolled out of sight. |
| 166 | 4 | `private static boolean inTable(Node n)` | Whether a node is in a wide table, whose columns run on past the sheet's side under its own bar. |
| 172 | 10 | `private static boolean inGrid(Node n)` | Whether a text is a cell of a grid of at least TABLE_COLUMNS columns. |
| 183 | 4 | `private static String brief(Text t)` |  |
| 188 | 5 | `private static String name(Node n)` |  |

### WHAT A PAGE SAYS (lines 194-231)

| line | len | member | says |
|---:|---:|---|---|
| 199 | 11 | `public List<String> words() throws Exception` | Every word on the page on show, in drawing order. |
| 212 | 4 | `public boolean says(String part) throws Exception` | Whether the page on show says this anywhere. |
| 218 | 13 | `public double downPage(String part) throws Exception` | How far down the sheet the first words holding this part stand (px from the sheet's top), or -1. |

### the head's figures (lines 232-393)

| line | len | member | says |
|---:|---:|---|---|
| 235 | 1 | **type** `public record Head(String id, String label, double raw, String shown)` | A figure at the head of the page on show: what it is, the figure it writes, the words it is drawn in. |
| 238 | 11 | `public List<Head> heads() throws Exception` | The figures the head of the page on show draws; one it was given and does not draw is left out. |
| 251 | 7 | `public Head bondsHead(String id) throws Exception` | A figure of the bond market's four, which stand at the head of the Bank's third place (UX22; Finances' head until then): drawn or null. |
| 260 | 8 | `public Head bookHead(ham.citybuildersim.CorporateBond bond, String id) throws Exception` | A figure of a bond's book, in the card docked beside the panel or in the wide page's own column (UX22; the head of Finances' page of it until then): drawn or null. |
| 269 | 3 | `private static boolean drawn(List<String> words, FinanceFigures.Fig f)` |  |
| 274 | 7 | `public List<String> dockWords() throws Exception` | Every word of the cards docked beside the panel. |
| 286 | 16 | `public List<String> untold() throws Exception` | What the head's figures leave unsaid on the page on show, each a line: a note not written (in the panel its own, wide the whole of it), or what it means or the whole of a shortened note not said on hovering. |
| 304 | 8 | `private String tipOver(String label)` | What hovering says over the figure of this label on the page on show: the tip of the cell it stands in; null for none. |
| 313 | 7 | `private Node labelled(String label)` |  |
| 322 | 10 | `public boolean pressFigure(String label) throws Exception` | A figure of the head pressed; false when it is no door. |
| 334 | 10 | `public void column(int place) throws Exception` | The ladder's column of this place pressed ("later" is after the years'). |
| 346 | 17 | `public InView inView(String name) throws Exception` | Whether the row that names this is whole inside the window of the page's own scroller, and how far down its page that is scrolled; null with no such row. |
| 365 | 1 | `public void scrollPage(double share) throws Exception` | The page's own scroller put at this share of the way down. |
| 368 | 1 | **type** `public record InView(boolean in, double scrolled, double under)` | A row in the page's window or not, the scroller's place, and the row's height under the window's top. |
| 371 | 10 | `public List<String> listed() throws Exception` | The words of the panel's book's rows: what each line listed says of itself (its curve names lines of its own). |
| 383 | 1 | `public static String lineName(ham.citybuildersim.Debt d)` | A line of the book as its rows name it. |
| 386 | 1 | `public int headsGiven() throws Exception` | How many figures the page on show has for its head, drawn or not. |
| 389 | 4 | `public Head head(String id) throws Exception` | A figure of the head by its name; null for one that is not drawn. |

### the tables (lines 394-428)

| line | len | member | says |
|---:|---:|---|---|
| 397 | 1 | **type** `public record Line(String id, String name, boolean section, boolean inside, java.util.Map<String, Double> raw)` | A row of a drawn table: its name, whether it is a heading or a row inside another, and the figure in each column. |
| 400 | 1 | **type** `public record Table(List<String> columns, List<String> groups, List<Line> lines, Line total, java.util.Map<...` | A drawn table: its columns, its groups of columns, its rows, its totals row (null for none), and the sums of its rows. |
| 403 | 19 | `public List<Table> tables() throws Exception` | The wide tables on the page, in drawing order. |
| 423 | 5 | `private static Line line(SheetTable.Sheet s, SheetTable.Row r)` |  |

### the settings, the doors and the boxes (lines 429-593)

| line | len | member | says |
|---:|---:|---|---|
| 432 | 9 | `public List<String> settings() throws Exception` | The options the page's settings offer, in drawing order. |
| 443 | 8 | `public void press(String option) throws Exception` | An option of a setting pressed. |
| 453 | 10 | `public boolean pressRow(String id) throws Exception` | The row of a table that opens something, pressed; false when no row on show carries the id. |
| 465 | 9 | `public List<String> rowOptions() throws Exception` | The options that are rows on the page on show, in drawing order. |
| 476 | 1 | `public boolean enter(String option) throws Exception` | An option of a setting reached and pressed by the keyboard: false when Tab does not stop at it. |
| 479 | 1 | `public boolean enterRow(String id) throws Exception` | ...and a row of a table. |
| 481 | 11 | `private boolean entered(String key, String value) throws Exception` |  |
| 494 | 8 | `public void enterBox() throws Exception` | Enter pressed in the page's box. |
| 504 | 8 | `private javafx.scene.control.TextField boxPrompted(String prompt)` | The text box on show whose prompt begins with these words: the fund's page has two, the search box over the map of what it holds and the holdings table's own. |
| 514 | 1 | `public void typeInSearch(String words) throws Exception` | Words typed in the fund's search box, over the map of what it holds. |
| 517 | 1 | `public void typeInHoldings(String words) throws Exception` | Words typed in the holdings table's own box. |
| 520 | 4 | `public void enterHoldingsBox() throws Exception` | Enter pressed in the holdings table's own box. |
| 526 | 1 | `public void fundRange(int months) throws Exception` | The fund's chart over the last months (a range chip pressed), and the page drawn. |
| 529 | 1 | `public int fundFrom() throws Exception` | The first month the fund's chart shows. |
| 532 | 8 | `public void type(String words) throws Exception` | Words typed in the page's box. |
| 542 | 4 | `private static boolean inChart(Node n)` | Whether a box is a chart's own (UX23-C: a main chart's From and To), not the page's: the page's box is the first outside one. |
| 548 | 9 | `public List<String> doors() throws Exception` | The hub's doors, in drawing order. |
| 559 | 12 | `public double[] doorsAndRest(String heading) throws Exception` | How far down the sheet the hub's last door ends, and how far down its first other heading starts (px from the sheet's top); -1 for none. |
| 573 | 8 | `public void door(String name) throws Exception` | A door of the hub pressed. |
| 583 | 10 | `public boolean consoleSays(String words) throws Exception` | Whether the console over the page has these words. |

### the fund's chart (lines 594-616)

| line | len | member | says |
|---:|---:|---|---|
| 597 | 7 | `public ham.citybuildersim.FundView.RangeWalk fundWalk() throws Exception` | The walk between the ends of the fund's chart as the page has it; null with none. |
| 606 | 7 | `public List<String> fundChartLines() throws Exception` | The lines the fund's chart draws: those it has, less those hidden. |
| 615 | 1 | `public static String percent(double share)` | A share as the pages write one ("39.2%"). |

### a table not written for (lines 617-637)

| line | len | member | says |
|---:|---:|---|---|
| 620 | 17 | `public Table strange() throws Exception` | A table of a group, a column and rows no page has, drawn on the page on show in place of it: one row with every figure, one with fewer, one with more and a name longer than its column. |

### THE HUB'S BALANCE SHEET, ITS BAND AND ITS STANDING ORDERS (UX22) (lines 638-754)

| line | len | member | says |
|---:|---:|---|---|
| 643 | 5 | `private void onShow(java.util.function.Consumer<Node> each)` | Every node of the page on show and of the cards docked beside the panel, which are the page's own in the panel (PageDock). |
| 650 | 1 | `public String money(double thousands) throws Exception` | A sum of money as the screen writes it (FinancesScreen.d()), and signed as the gap block writes the net. |
| 652 | 1 | `public String signedMoney(double thousands) throws Exception` |  |
| 658 | 1 | **type** `public record Block(String key, String shown, boolean said, boolean red)` | A block of the balance sheet on show: what it is ("treasury", "fund", "net", "line:0", "holder:BANK", "owns-total", "owes-total"), the figure it says, whether words of it say that figure, and whether it is drawn in th... |
| 661 | 13 | `public List<Block> blocks() throws Exception` | The balance sheet's blocks, in drawing order. |
| 676 | 8 | `public void pressBlock(String key) throws Exception` | A block of the balance sheet pressed. |
| 686 | 1 | **type** `public record Band(double width, List<double[]> lines, List<double[]> marks)` | The service band on show: its width, where each of its lines stands (the share of the take it is written for, and where it is drawn as a share of the width), and each mark likewise. |
| 689 | 14 | `public Band band() throws Exception` | The band, or null where the hub draws none. |
| 705 | 10 | `public void pressBand() throws Exception` | The service band pressed: the card it stands in is the door to the position's Debt service page. |
| 717 | 1 | `public void closeStanding() throws Exception` | Every standing order's choices closed, without a press: the state a check starts a section from. |
| 720 | 9 | `public List<String[]> standingChips() throws Exception` | The standing orders' chips on show, in drawing order, by key (FinancesScreen.STANDING_*), with the words each says. |
| 731 | 8 | `public void pressStanding(String key) throws Exception` | A standing order's chip pressed. |
| 741 | 1 | `public String docked() throws Exception` | The page whose cards stand docked beside the panel, or null for none (PageDock.page()). |
| 744 | 1 | `public int dockedCards() throws Exception` | How many cards stand docked beside the panel now. |
| 747 | 7 | `public boolean dockSays(String part) throws Exception` | Whether a card docked beside the panel has these words. |

### the dock's scroller (UX22: PageDock scrolls where the cards are taller than the room above the console) (lines 755-889)

| line | len | member | says |
|---:|---:|---|---|
| 758 | 5 | `private static void laidOut(PageDock dock)` | The scene laid out before the dock is read: the scroller's height is worked out by the layout pass, as the page's scroll is (laidOut()). |
| 765 | 4 | `private static boolean cut(Labeled l, Text drawn)` | Whether a control draws less than its words: its own ellipsis ("..." where none is set, not "…"), or nothing at all where not even that fits. |
| 774 | 18 | `private static void dockInto(PageDock dock, List<String> out)` | What is wrong with the cards docked beside the panel, added to `out`: words cut, words over words, and ink past the dock's side (its scroller's). |
| 794 | 6 | `private static String chain(Node n)` | Where a node stands: its width and the classes and widths of the nodes it is in, nearest first (a fault's address in the dock). |
| 802 | 7 | `public List<String> dockFaults() throws Exception` | What is wrong with the cards docked beside the panel now: words cut, words over words, ink past the dock's side. |
| 814 | 26 | `public String dockReach(String words) throws Exception` | The dock scrolled to a button (the one whose words start so) and read: null where the button lies whole in the dock's window and above the console's top (scene bounds), else what is wrong. |
| 842 | 5 | `private double consoleTopNow()` | The scene y of the console's top where it is on show (its shell's), else the window's foot: where no dock may reach. |
| 849 | 3 | `public double consoleTop() throws Exception` | The console's top in the scene (see consoleTopNow()); NaN while no console is on show. |
| 854 | 3 | `public double dockScrolled() throws Exception` | Where the dock's scroller stands, 0 at the top to 1 at the foot; NaN with nothing docked. |
| 859 | 8 | `public double dockOffset() throws Exception` | How far down the dock's cards its window stands (px): its vvalue is a fraction of the run, so the pixel is what a redraw must not move; NaN with nothing docked. |
| 869 | 7 | `public void scrollDock(double share) throws Exception` | The dock's scroller put at this share of the way down (as the wheel would), and laid. |
| 881 | 8 | `public double[] dockWindow() throws Exception` | The dock's window's top and foot in the scene, and the cards' own height: a window of the room or of the cards, whichever is less. |

### the position's one page: its cards and jump chips (UX22) (lines 890-1027)

| line | len | member | says |
|---:|---:|---|---|
| 903 | 1 | `public static String cardOfOldPage(String name)` | The card an old page's name opens the page scrolled to, or null for none (FinancesScreen.positionCard). |
| 906 | 1 | `public static List<String> positionPages()` | The position's pages as the walk lists them (FinancesScreen.pagesOf). |
| 909 | 3 | `public void openFromOutside(String area, String page, boolean wide) throws Exception` | A door from another page opening the position by an old page's name, as Government's and the hub's holder blocks do (FinancesScreen.open). |
| 914 | 10 | `public List<String> cards() throws Exception` | The position's cards drawn on the page on show, by their keys, top to bottom. |
| 930 | 5 | `private static void laidOut(ScrollPane body)` | The scene laid out before a card or the window is read (UX22): a scroll set (scrollPage()) and the window's height (bound to the chips' frame, FinancesScreen.frameOver()) are worked out by the next layout pass, so a r... |
| 937 | 13 | `public double cardTop(String key) throws Exception` | How far under the top of the page's own window a card's top stands (px; below nothing: scrolled past it); NaN with no such card on show. |
| 952 | 7 | `public double[] pageHeights() throws Exception` | The height of the page's own window, and of the page in it: the page scrolls where the second is the larger. |
| 961 | 1 | `public double scrolled() throws Exception` | Where the page's own scroller stands, 0 at the top to 1 at the foot. |
| 964 | 10 | `public boolean pressButton(String words) throws Exception` | A button of the page on show pressed by its words; false when none is drawn. |
| 976 | 13 | `public List<Boolean> chipsWithIcons() throws Exception` | Whether each jump chip on show wears an icon, in the chips' order (false for one that is not drawn). |
| 991 | 11 | `public String rowValue(String label) throws Exception` | The figure on the row of a card that this label names: the last words of the box the label stands in; null with none. |
| 1004 | 13 | `public String under(String name) throws Exception` | The figure under a name in a card's column: the words after this label in the box it stands in; null with none. |
| 1022 | 5 | `public static int pagesWalked()` | How many pages the walk lists for Finances: the hub's and each area's own but Borrow's, which have pictures of their own. |

### the book: a card a line, and one ticket (UX22) (lines 1028-1136)

| line | len | member | says |
|---:|---:|---|---|
| 1034 | 1 | `public static List<String> bookPages()` | The book's pages as the walk lists them (FinancesScreen.pagesOf). |
| 1037 | 1 | `public static String wholePercent(double share)` | A percent as the ticket writes a share of a close: whole per cent. |
| 1040 | 1 | `public String gain(double gain, double share) throws Exception` | A gain or a loss as a card or the ticket writes it, in the city's money, a share of the carrying value after it. |
| 1043 | 1 | **type** `public record LineCard(ham.citybuildersim.Debt debt, String shown, boolean named, boolean said, boolean on)` | A line's card: the line it is, the figure it says closing it at fair books, whether its name and that figure are drawn on it, and whether it is the lit one (the ticket's). |
| 1046 | 18 | `public List<LineCard> lineCards() throws Exception` | The book's cards on the page on show, in drawing order. |
| 1066 | 8 | `public void pressLineCard(ham.citybuildersim.Debt debt) throws Exception` | A line's card pressed, as a click on it is. |
| 1076 | 1 | `public ham.citybuildersim.Debt ticketLine() throws Exception` | The line whose ticket is open, or null for none. |
| 1079 | 3 | `public void openLineFromOutside(ham.citybuildersim.Debt debt, boolean wide) throws Exception` | A door from another page opening the line's ticket, as the hub's blocks and the table's rows do (FinancesScreen.openLine). |
| 1084 | 6 | `private List<Node> ticketNodes()` | The nodes the ticket is drawn in: the dock's box beside the panel, and the page's own column laid wide. |
| 1092 | 3 | `public boolean ticketShown() throws Exception` | Whether a ticket stands open: docked beside the panel, or in the page's column. |
| 1097 | 11 | `public String ticketPart(String key) throws Exception` | What a part of the ticket says ("fair", "asks", "pays", "cash", "fig:face"...): the figure it was drawn with, or the words of its label; null with no such part. |
| 1110 | 3 | `public boolean ticketSays(String part) throws Exception` | Whether the ticket has these words anywhere. |
| 1115 | 13 | `public boolean pressTicket(String key) throws Exception` | A part of the ticket pressed (its chips, its close box, its buy button); false when none is drawn or it is off. |
| 1130 | 3 | `public boolean ticketOn(String key) throws Exception` | Whether the ticket's part is drawn and on (a button not greyed). |
| 1135 | 1 | `public String ticketFace() throws Exception` | The face the ticket's box holds, as typed (the screen's own text). |

### THE CITY'S FUND, ONE PAGE, ITS RULES DOCKED (UX22) (lines 1137-1327)

| line | len | member | says |
|---:|---:|---|---|
| 1145 | 1 | `public static String fundPageOf(String old)` | The page an old name of the fund's four pages is now (FundScreen.pageFor()). |
| 1146 | 1 | `public static List<String> fundPages()` |  |
| 1155 | 3 | `public void openFundFromOutside(String page, boolean wide) throws Exception` | A door from outside the page opening the fund by an old page's name, as Government's doors do (FinancesScreen.open), in the panel or laid wide. |
| 1160 | 1 | **type** `public record Verdict(String title, String line, boolean danger)` | The fund's verdict as drawn: its title, the line under it, and whether any node of it wears a danger colour (Palette.GOOD, WARN or BAD, as a fill or in a style). |
| 1162 | 18 | `public Verdict fundVerdict() throws Exception` |  |
| 1182 | 1 | **type** `public record Tile(String key, double worth, double width, double height)` | One block of the treemap as laid out: its holding's key, the worth it was drawn for, and its area in px (0 for a block not laid out). |
| 1182 | 1 | `public double area()` _(in FinancesBench.Tile)_ |  |
| 1185 | 1 | **type** `public record Tiling(double width, double height, List<Tile> tiles)` | The treemap's blocks as laid out, and the pane they fill: its width and height. |
| 1187 | 15 | `public Tiling fundTreemap() throws Exception` |  |
| 1207 | 11 | `public boolean pressFundBlock(String key) throws Exception` | A block of the treemap pressed, as a click on it is; false when none carries the key or it is no door. |
| 1220 | 1 | `public String fundSecurity() throws Exception` | The security open on the fund, by its lot key, or null for the page itself. |
| 1223 | 1 | `public void fundBack() throws Exception` | The fund's security page closed, back on the page it was opened from. |
| 1226 | 3 | `public void fundSearchClear() throws Exception` | The words in the fund's search box and its chip: put back to nothing, as a fresh page has them. |
| 1231 | 7 | `public List<String> fundFound() throws Exception` | The lot keys of the results the page lists, in drawing order. |
| 1240 | 1 | **type** `public record Fall(String name, double amount)` | One step of the month's waterfall as drawn: its name and its amount. |
| 1243 | 10 | `public List<Fall> fundWaterfall() throws Exception` | The month's waterfall's steps as the picture on the page has them, or null when the page draws none. |
| 1255 | 12 | `public String fundOwes(String which) throws Exception` | What the rules' card says the rule owes: "due" (the treasury next month) and, under What it earns, "earned" (the month's dividends and coupons), as written; null for a line not drawn. |
| 1269 | 13 | `public double downRules(String part) throws Exception` | How far down the sheet the first words holding this part stand in the rules' card (px from the sheet's top), docked beside the panel or in the wide page's column; -1 for none. |
| 1284 | 11 | `public boolean pressFundResult(String key) throws Exception` | A result of the fund's search pressed, as a click on its row is; false when none lists the key. |
| 1297 | 1 | `public static int fundRescueMarks(Game g)` | How many marks the worth's chart is given for the bank's rescues (FundScreen.rescueMarks()). |
| 1304 | 11 | `public static String openFundSecurity(FrameBench window) throws Exception` | A security of the fund opened on a window another check holds (FrameCheck's path line): the fund's page, then the first security the market lists, as a press on its block or a result opens it. |
| 1317 | 1 | `public boolean rulesSay(String part) throws Exception` | Whether the rules say this, docked beside the panel or in the wide page's own column. |
| 1319 | 8 | `private static void click(Node n)` |  |

