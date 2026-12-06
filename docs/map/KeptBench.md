# KeptBench.java - 7,532 lines · 772 methods · 19 constants · interface

`ham/citybuildersim/ui/KeptBench.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> The game's kept screens on scenes of their own, without a stage, for KeptCheck and KeptTimingCheck.
> Each Page draws the real screen code from its retained pool or an empty pool. The methods below
> expose controls, hover, charts, chrome and comparison state to the model-package harnesses.
> 
> <p>WHY. A kept page is right only if every month's redraw over last month's nodes ends where
> a page built new from the same city would; the one way to know is to build both and compare
> them, node by node and pixel by pixel. The window cannot be used for it: it opens maximised,
> and the suite runs on the PC beside Jerus's game. A Scene with no stage takes CSS, layout and
> a snapshot all the same, so the bench lays the page out there, at the menu column's width.
> The FX toolkit must be up and every call made on its thread; KeptCheck sees to both.

**Uses:** [Kept](Kept.md) (161), [Pieces](Pieces.md) (64), [FinancesScreen](FinancesScreen.md) (50), [Game](Game.md) (43), [Palette](Palette.md) (39), [SectorScreen](SectorScreen.md) (38), [FundScreen](FundScreen.md) (37), [TimeChart](TimeChart.md) (33), [BuildingsTemplate](BuildingsTemplate.md) (32), [BuildScreen](BuildScreen.md) (31), [PeopleScreen](PeopleScreen.md) (26), [RankingsScreen](RankingsScreen.md) (23), [BuildAdvice](BuildAdvice.md) (22), [TradeScreen](TradeScreen.md) (19), [ResearchScreen](ResearchScreen.md) (19), [UserInterface](UserInterface.md) (18), [FreightView](FreightView.md) (17), [PolicyScreen](PolicyScreen.md) (16), [Auction](Auction.md) (15), [Rankings](Rankings.md) (15), [ServicesScreen](ServicesScreen.md) (13), [BankScreen](BankScreen.md) (12), [LandScreen](LandScreen.md) (12), [Buyback](Buyback.md) (12), [BuildPanel](BuildPanel.md) (11), [HistoryScreen](HistoryScreen.md) (10), [GovernmentScreen](GovernmentScreen.md) (10), [PartnersView](PartnersView.md) (9), [WorldMeasures](WorldMeasures.md) (9), [CityNeeds](CityNeeds.md) (8)... and 58 more

**Used by (17):** [BorrowBench](BorrowBench.md), [ConsoleBench](ConsoleBench.md), [CurrencyCheck](CurrencyCheck.md), [FormatsCheck](FormatsCheck.md), [HistoryCheck](HistoryCheck.md), [KeptCheck](KeptCheck.md), [KeptTimingCheck](KeptTimingCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NewUnitCheck](NewUnitCheck.md), [PagePictures](PagePictures.md), [PolicyBench](PolicyBench.md), [SankeyPaneSections](SankeyPaneSections.md), [SectorPictureCheck](SectorPictureCheck.md), [ShortSellingCheck](ShortSellingCheck.md), [StepsCheck](StepsCheck.md)

## Sections

| line | section |
|---:|---|
| 224 | THE CHROME (UP2): the header and the rail, kept and built new |
| 415 | THE TWO PANELS (UP2, slice 2b): the city panel and the construction panel |
| 563 | CITY HISTORY (KP1): the page kept and built new, and the hands on its choices |
| 819 | · the hands on what reshapes the page |
| 980 | · the pointer on the big chart |
| 1009 | · the real show methods, for what the clock decides (the count-up) |
| 1084 | INFRASTRUCTURE, SERVICES AND THE LAND OFFICE (KP2): the three pages kept and built new, |
| 2134 | · the hands on what reshapes the pages |
| 2176 | · UX20 (H-K1): Services' tabs, the parts of a page, its folds' toggles and After school's switch |
| 2382 | · the controls (the rule: a control keeps the player's hand) |
| 2543 | BUILD AND THE CONSTRUCTION PAGE (KP3): the Build screen's pages and the construction page, kept and built new, |
| 2809 | · pressed, as the player's pointer and keys do (UX7) |
| 3321 | · the construction page |
| 3383 | · the first text field on a page: the yield box on the Overview, the find box on Demolish |
| 3413 | · the pointer over what a hover styles |
| 3548 | THE BANK (KP5): the Overview and the six pages behind it, in both views, kept and built new, the hands on what |
| 3658 | FINANCES (KP5): the hub and the six areas' pages, kept and built new, the hands on what reshapes them (an area and a |
| 3800 | · Borrow, the bond market's book, the city's fund (KP5, slice C) |
| 3888 | · the fund's words, read without a window (LF1c): a harness reads them on a played city |
| 4058 | · the foreign default menu and the debt result menu (KP5, slice C) |
| 4101 | THE MONEY SCREENS' HANDS (KP5, slice D): what KeptCheck's sections 55 to 68 reach that the slices' hands did not - the |
| 4137 | · the boxes, given the focus and pressed under |
| 4243 | · the pictures, and how often they draw |
| 4336 | · the animations a month starts |
| 4458 | SECTORS (KP4): the list and a business's five pages, kept and built new, the hands on what reshapes them, the |
| 4616 | · UX21 S8b: a business's The books |
| 4668 | · the pictures |
| 4705 | · UX25: a sector's picture's hands |
| 4736 | · UX24: the Sankey drawer's hands |
| 4770 | · the count-up and the sweep |
| 4866 | · the controls (the two dials of the oil reserve) |
| 5064 | TRADE & THE WORLD (KP6, slice B): the six pages and a nation's page behind Partners, kept and built new, the hands on |
| 5226 | THE GOVERNMENT TAB (KP6, slice A): its four pages, kept and built new, the hands on what reshapes them (a page picked, a |
| 5306 | UX20 (H-K2): SECTORS' THE ECONOMY, and the hands that hold the redone Government pages and The economy through a month |
| 5362 | POLICY AND ZONING (KP6, slice C): the hub and every page of the five areas, kept and built new, the hands on what res... |
| 5575 | THE RESEARCH AREA AND CITY HISTORY'S FLAGS (R5, slice B1): the pure helpers the Found page and the History flags are ... |
| 5580 | · the Overview, Funding and the schools' lines (R3b, slice B) |
| 5724 | THE HANDS THE KP6 HARNESS ADDS (KP6, slice D): what Trade counts up, and the width of its charts |
| 5815 | THE CLOCK ON EVERY RAIL SCREEN (KP7, slice D): the window's count of screens rebuilt in place, what the clock does after |
| 6124 | THE RANKINGS TAB (KP7, slice B): the tab as it opens, kept and built new, the hands on what reshapes it (a board, the... |
| 6331 | HOUSEHOLD MONEY (KP7, slice A): People's second page, kept and built new, the hands on what reshapes it (the view, a ... |
| 6450 | UX20 (H-A2): PEOPLE'S HEAD, ALARMS AND GROUPS; HOUSEHOLD MONEY'S MATRIX, ITS SWITCH, AND THE BOOKS OF A HOUSEHOLD OR ... |
| 6630 | THE CONSTRUCTION TAB AND THE SPEED'S READING (UP7) |
| 6800 | FB2: THE CAUSAL FIXTURES OF THE REPAIRS (KL1, KS1-UI, BF1-K) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 64 | `KeptBench.WIDTH` | `1456` | The width the page is laid out at: the menu column's in a 1600-pixel window (the study's renders). |
| 90 | `KeptBench.HEADER_WIDTH` | `1600` | The window's width in KeptCheck's pictures: the header is laid out across it. |
| 93 | `KeptBench.RAIL_HEIGHT` | `900` | The window's height: the rail is laid out down it. |
| 100 | `KeptBench.PANEL_HEIGHT` | `900` | The two panels' scenes (UP2, slice 2b): the city panel's 290 wide, the construction panel's 280 (the inbox's list, a third, went with UX23). |
| 728 | `KeptBench.SETTLED_HEIGHT` | `"keptbench.settledHeight"` | The key a scroller keeps the height its content had when the page was last settled, in its properties. |
| 757 | `KeptBench.SETTLE_PASSES` | `10, QUIET_PASSES = 2` | The most layout passes settle() runs, and the quiet ones in a row it takes to stop. |
| 1130 | `KeptBench.PEOPLE_FOLDS` | `List.of("today-who", "today-month", "today-why", "today-homes", "today-work",...` | People's folds, in the page's order. |
| 1584 | `KeptBench.SETS_NAMED` | `Integer.getInteger("keptbench.named", 12)` | The most sources redrawSets names. |
| 2011 | `KeptBench.RENDER_RELEASE_SECONDS` | `60` | REV-FS5: a missing render callback must fail the check rather than wait forever. |
| 2951 | `KeptBench.STOPPED` | `List.of("deposit", "coast", "river", "bridge", "licence", "land", "water")` | The stopped pages' kinds, by the way the model refuses an order. |
| 3281 | `KeptBench.FUNDING_CAP_TITLE` | `"THE HIGHEST YIELD YOU WILL TAKE"` | The title over the funding page's cap chips, as BuildScreen.shortAnswers() writes it. |
| 3416 | `KeptBench.ABSENT` | `"absent"` | What hoverKept() says when the page has no node of the kind asked for. |
| 3635 | `KeptBench.CENTRAL_DIALS` | `CentralBankScreen.DIALS` | The central bank's The dials page (UX22): the policy rate, the target, how strictly, the holdings, the advances, the currency and its reform - central(name, CENTRAL_DIALS) draws it. |
| 4970 | `KeptBench.PRECISE` | `Boolean.getBoolean("keptbench.precise")` | Whether a signature writes a node's place and size to four decimals instead of one (-Dkeptbench.precise=true). |
| 5382 | `KeptBench.TAXES_UNLINKED` | `PolicyScreen.UNLINKED` | The line Taxes keeps open once its income rates are a dial each, not the one (PolicyScreen.UNLINKED): policy(...)'s `open`. |
| 6460 | `KeptBench.PEOPLE_GROUPS` | `List.of("WHO LIVES HERE", "THIS MONTH", "WHY THEY COME", "HOMES AND HOUSEHOLD...` | People's six groups, each by the title its head carries (PanelPieces.groupHead upper-cases it): the month's is the year's too while the year view is on. |
| 7309 | `KeptBench.WALK_UNIT` | `100, WALK_FIGURE_ROOM = 100` | The money the walks of walkAxisProbe() are made of, and the width a page gives a figure beside the name and the bar. |
| 7312 | `KeptBench.LOOK_PROPERTIES` | `{ "translateX", "translateY", "translateZ", "layoutX", "layoutY", "scaleX", "...` | The names of what bitDifference() compares: a node's look, a region's size beyond it, a node's bounds in its parent. |
| 7467 | `KeptBench.RECURRING_LINES` | `{ "Raised by issuing paper", "Principal repaid", "Interest that was no cash",...` | KS1-Gov: the rows a scope parks are the ones last asked for. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 84 | `private final UserInterface ui` |  |
| 85 | `private final VBox column` |  |
| 86 | `private final Scene scene` |  |
| 87 | `private List<Node> kept` |  |
| 95 | `private final Scene headerScene, railScene` |  |
| 96 | `private List<Node> keptHeader` |  |
| 97 | `private Kept.Pool[] keptPools` |  |
| 101 | `private final Scene cityScene, sitesScene` |  |
| 102 | `private List<Node> keptCity` |  |
| 103 | `private Kept.Pool[] keptPanelPools` |  |
| 106 | `private final Scene tabScene` | The construction tab (its own width, the strip's height), on a scene of its own (UP7; the drawer's bar beside it went with the drawer, UX3). |
| 107 | `private List<Node> keptTab` |  |
| 108 | `private Kept.Pool keptTabPool` |  |
| 567 | `private List<Node> keptHistory` |  |
| 568 | `private Kept.Pool keptHistoryPool` |  |
| 570 | `private Kept.Pool[] keptChipPools` | What a page built new took from the charts the kept page holds: their pools, their chips, and where they sat. |
| 571 | `private List<List<Node>> keptLegend` |  |
| 573 | `private List<List<Node>> keptTopics` | ...and the picker's topics and groups (UX23-C), drawn in the same pool as the chips. |
| 574 | `private javafx.scene.Parent[] chartParents` |  |
| 575 | `private int[] chartAt` |  |
| 789 | `private int graphicMoves` |  |
| 1093 | `private final String name, screen` |  |
| 1094 | `private final java.util.function.Supplier<Kept.Pool> pool` |  |
| 1095 | `private final java.util.function.ToDoubleFunction<Kept.Pool> draw` |  |
| 1096 | `private final Runnable home` |  |
| 1697 | `private List<Node> keptPage` | What the kept page held when a page was built new in its place: its top nodes, and what every box under it held. |
| 1698 | `private java.util.Map<Pane, List<Node>> keptBoxes` |  |
| 1699 | `private Object keptReferenceOwner, keptScreenBody` |  |
| 1700 | `private java.util.Map<String, Node> keptScreenTargets` |  |
| 1773 | `private List<Node> retainedComparisonControl` | An actual temporary page held deliberately by the release guard's negative control. |
| 1840 | `private final WritableImage tiny` |  |
| 1841 | `private final javafx.scene.SnapshotParameters tinyView` |  |
| 4067 | `private ham.citybuildersim.DebtQuote bookedQuote` | What the last booking the bench made quoted and said: the receipt's two inputs. |
| 4068 | `private String bookedSummary, bookedMoney` |  |
| 4069 | `private boolean bookedForeign` |  |
| 4275 | `private final java.util.Map<Pane, int[]> repaintCounts` | A picture owns its counter; observing one must not keep it and its retired page alive. |
| 4887 | `private static Method doCSSPass, doLayoutPass` |  |
| 4973 | `private static boolean preciseNow` | Whether a picture's signature is being written (KeptCheck 64): to four decimals, so that a bar that moved by a hair is told from one that did not. |
| 7123 | `final Kept.Pool pool` |  |
| 7124 | `VBox frame, page` |  |
| 7125 | `Label label` |  |
| 7126 | `Region filler` |  |
| 7127 | `ScrollPane body` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 7472 | **type** `public final class KeptBench` | The game's kept screens on scenes of their own, without a stage, for KeptCheck and KeptTimingCheck. |
| 67 | 1 | `public static String moneyTick(double v, double step, double top)` | A gridline of money as City History's charts write it (UX8): its value, the step between two, its axis's largest (FormatsCheck, 7). |
| 70 | 1 | `public static List<String> logMoneyTicks(List<Double> powers)` | ...and a log axis of them, given the powers of ten its gridlines are. |
| 73 | 1 | `public static String historyFigure(String unit, double v)` | A reading of a City History series as its card and its pin write it: "rate", 1.2345. |
| 76 | 1 | `public static double typedAsk(String typed)` | What the debt desk's typed amount comes to, in thousands; NaN for words it does not read. |
| 79 | 1 | `public static String orderWords(ham.citybuildersim.Game game, int i)` | The player's order at this place in the fund's list, as its row words it. |
| 82 | 1 | `public static ham.citybuildersim.Formats.Unit bankSheetUnit(ham.citybuildersim.Bank bank)` | The unit a bank's balance sheet is drawn in. |
| 111 | 31 | `public KeptBench(Game game)` | The bench on a city: the window's object with no stage, its menu column in a scene of its own. |
| 144 | 5 | `public double drawKept()` | People's page drawn kept from its pool (the first draw makes every node): the draw's own milliseconds. |
| 151 | 3 | `public int lastMade()` | The nodes the last kept draw made new. |
| 156 | 3 | `public int lastKept()` | The nodes the last kept draw handed back. |
| 161 | 3 | `public Node top()` | The page's top node, kept or not: the same object from one kept draw to the next. |
| 169 | 8 | `public double[] showFresh() throws Exception` | The page built new in place of the kept one (no pool, every node new) and laid out, as every redraw was before UP4: {its draw ms, CSS ms, layout ms}. |
| 179 | 6 | `public void restoreKept() throws Exception` | The kept page back in the column, as it was, and laid out. |
| 191 | 3 | `public String spoil()` | One figure on the page made wrong: the first label whose words hold a digit gets a "9" in front (KeptCheck's proof that its comparison sees one wrong figure, and that the next kept draw sets it right). |
| 195 | 17 | `private static String spoil(List<Node> nodes)` |  |
| 214 | 4 | `public void details(String name, boolean open)` | A "details" fold opened or closed, as its toggle would (the next draw shows it). |
| 220 | 3 | `public void yearView(boolean on)` | The month card's year view on or off. |

### THE CHROME (UP2): the header and the rail, kept and built new (lines 224-414)

| line | len | member | says |
|---:|---:|---|---|
| 233 | 6 | `public double drawChromeKept()` | The header and the rail drawn kept, from their pools (the first draw makes every node): the draw's own milliseconds. |
| 241 | 5 | `public double drawEnvelope()` | The envelope drawn on its own, as a notice read elsewhere draws it (refreshInboxButton()). |
| 248 | 4 | `public int[] chromeCounts()` | The nodes the last draws of each pool made new and handed back: {header made, kept, envelope made, kept, rail made, kept}. |
| 254 | 5 | `public List<Node> chromeTops()` | The header's top nodes and the rail's, in order: the same objects from one kept draw to the next. |
| 265 | 14 | `public double[] showFreshChrome() throws Exception` | The chrome built new in place of the kept one - the pools swapped for empty ones, so every node is made again, as every redraw did before UP2 - and laid out: {its draw ms, CSS ms, layout ms}. |
| 281 | 11 | `public void restoreKeptChrome() throws Exception` | The kept chrome back where it was, with its pools, and laid out. |
| 298 | 6 | `public double[] chromePasses() throws Exception` | Both chrome scenes' CSS and layout, as a frame's pulse runs them: {CSS ms, layout ms}, summed. |
| 305 | 8 | `private static void finishAnimations(Node n)` |  |
| 315 | 8 | `public List<String> chromeSignature()` | The header's signature, then the rail's, a line a node (see signature()). |
| 325 | 3 | `public int[][] chromePixels()` | The header's pixels and the rail's, each as pixels() gives them: {header, rail}. |
| 329 | 9 | `private static int[] pixelsOf(Node root)` |  |
| 340 | 3 | `public String spoilHeader()` | One figure in the header made wrong: the first label with a digit gets a "9" in front (see spoil()). |
| 345 | 4 | `public void clock(boolean running, String pausedBecause)` | The clock as the header shows it: running or stopped, and the line saying why it stopped itself (null for none). |
| 351 | 1 | `public static void onBandsRead(Runnable r)` | What runs at the moment a Finances draw reads its alert bands, null for nothing: the harness's look at the rate the bands are read on (KBQ1). |
| 354 | 1 | `public void narrow(boolean panel)` | Whether the pages are drawn in their panel form (UX10): the bench has no frame to lay the panel, so it is told (UserInterface.narrowNow()). |
| 357 | 3 | `public void speed(int rung)` | The speed's rung (an index into the ladder, 0 to 8). |
| 362 | 3 | `public void screen(String name)` | The screen on show, by the name its clearMenu() call gives: the rail lights its tab; a game menu hides the rail and the clock. |
| 367 | 6 | `public boolean focusPlay()` | A node of the header's that can take the focus (the play button), given it; whether the scene has it. |
| 374 | 11 | `private static Node firstButton(Node n)` |  |
| 387 | 6 | `public boolean headerHasFocus()` | Whether the focus is on a node inside the header (the header itself is the scene's root here, where the draw puts the focus). |
| 399 | 15 | `public static boolean nestedDrawsKeepEach()` | A draw of one pool inside a draw of another (the header's draw reaches the envelope's) gives each its own nodes: the outer's three are handed back to it at the next round, the inner's one to the inner pool - drawn on ... |

### THE TWO PANELS (UP2, slice 2b): the city panel and the construction panel (lines 415-562)

| line | len | member | says |
|---:|---:|---|---|
| 420 | 6 | `public double drawPanelsKept()` | The two drawn kept, from their pools (the first draw makes every node): the draws' own milliseconds. |
| 428 | 3 | `public int[] panelCounts()` | The nodes the last draws of the two made new and handed back: {city made, kept, construction made, kept}. |
| 433 | 5 | `public List<Node> panelTops()` | The panels' top nodes, in order: the same objects from one kept draw to the next. |
| 444 | 13 | `public double[] showFreshPanels() throws Exception` | The two built new in place of the kept ones - their pools swapped for empty ones, so every node is made again, as every redraw did before UP2 - and laid out: {draw ms, CSS ms, layout ms}. |
| 459 | 10 | `public void restoreKeptPanels() throws Exception` | The kept panels back where they were, with their pools, and laid out. |
| 471 | 4 | `public double[] panelPasses() throws Exception` | The two scenes' CSS and layout, as a frame's pulse runs them: {CSS ms, layout ms}, summed. |
| 477 | 8 | `public List<String> panelSignature()` | The two panels' signatures, one after the other, a line a node (see signature()). |
| 487 | 3 | `public int[][] panelPixels()` | The two panels' pixels, each as pixels() gives them: {city, construction}. |
| 492 | 3 | `public String spoilPanel()` | One figure in the city panel made wrong: the first label with a digit gets a "9" in front (see spoil()). |
| 497 | 4 | `public void cityMode(boolean dashboard, boolean needsView)` | The city panel's mode: Dashboard or Summary, and whether the header's chip opened it on NEEDS YOU (which draws Summary). |
| 503 | 4 | `public void section(String key, boolean open)` | One dashboard section opened or folded, as its header's click would. |
| 509 | 4 | `public void sectionsAll(boolean open)` | "Open all" or "close all", as the dashboard's links do. |
| 515 | 7 | `public Node firstHoverInCityPanel()` | The first node of the city panel with a hover look given by code (a summary row), or null. |
| 523 | 11 | `private static Node firstHover(Node n)` |  |
| 536 | 4 | `public ScrollPane cityScroller()` | The city panel's scroller (kept: the same object from one draw to the next). |
| 542 | 3 | `public void forgetChrome()` | Every kept node of the chrome let go, as anotherCity() lets them go: the next draw makes them all new. |
| 547 | 3 | `public Node headerChild(int i)` | The header's i-th child (the clock, the money block, the row of tiles, the rating and inbox). |
| 552 | 3 | `public Node railChild(int i)` | The rail's i-th child (a destination's button, or the gap, the minimap, Menu). |
| 557 | 5 | `public static void hover(Node n, boolean on) throws ReflectiveOperationException` | The pointer put over a node, or taken off it, as the scene's own mouse handling does (Node.setHover). |

### CITY HISTORY (KP1): the page kept and built new, and the hands on its choices (lines 563-818)

| line | len | member | says |
|---:|---:|---|---|
| 582 | 4 | `private void historyStage()` | City History's stage: the screen's name (its scroller is filed under it), the first-visit preset (showHistoryMenu() hands it over, and the bench draws the page itself), the window's scroller the page's height reads, a... |
| 588 | 7 | `private void historyEnsure()` | ...without naming the screen on show: the real show methods name it themselves, and arriving is not being there. |
| 597 | 8 | `private void ensureWindow()` | The window a page reads: the stand-in scroller its height follows, and the stack a full screen goes in. |
| 607 | 6 | `public double drawHistoryKept()` | City History drawn kept from its pool (the first draw makes every node): the draw's own milliseconds. |
| 615 | 3 | `public int[] historyCounts()` | The nodes the last kept draw of City History made new and handed back: {made, kept}. |
| 620 | 3 | `public List<Node> historyTop()` | The page's top nodes (the frame and its scroller), kept or not: the same objects from one kept draw to the next. |
| 625 | 5 | `public List<Node> historyCharts()` | The charts the page holds, for scene and parent checks: the big chart alone (the two pinned ones went with UX23's page). |
| 637 | 38 | `public double[] showFreshHistory() throws Exception` | City History built new in place of the kept page - its pool and the big chart's chips' pool swapped for empty ones, so every node is made again, as every redraw was before KP1 - and laid out: {its draw ms, CSS ms, lay... |
| 677 | 29 | `public void restoreKeptHistory() throws Exception` | The kept page back in the column with its pool, the charts back in the boxes that held them, and laid out. |
| 710 | 16 | `public void settle() throws Exception` | Repeat layout until quiet, including a scroller whose changed content invalidated its bars. |
| 730 | 7 | `private List<ScrollPane> scrollersOnPage()` |  |
| 738 | 17 | `private void settlePasses() throws Exception` |  |
| 760 | 3 | `public String spoilHistory()` | One figure on City History made wrong: the first label whose words hold a digit gets a "9" in front (see spoil()). |
| 767 | 3 | `public void finishPageAnimations()` | Finish page animations and their handlers before layout, as a real pulse does on a window. |
| 771 | 8 | `private static void finishOne(Node n)` |  |
| 781 | 7 | `private static void each(Node n, java.util.function.Consumer<Node> f)` | `f` on a node and everything under it, through the scroller's content and a label's graphic too. |
| 792 | 10 | `public int watchGraphics()` | Every graphic of a label on the page now watched for entering or leaving the scene: how many are watched. |
| 804 | 5 | `public int graphicMoves()` | How many times a watched graphic left or entered the scene since this was last asked. |
| 811 | 7 | `private<T extends Node> T first(Class<T> type)` | The first node of this class under the page, or null. |

### the hands on what reshapes the page (lines 819-979)

| line | len | member | says |
|---:|---:|---|---|
| 822 | 4 | `public void historyPick(String key, boolean on)` | A line ticked or unticked, as its chip would (the next draw shows it). |
| 828 | 5 | `public void historyPickOnly(String...keys)` | Exactly these lines drawn, none hidden (what "clear all" and a preset leave). |
| 835 | 3 | `public static int historyPresets()` | How many presets there are. |
| 840 | 3 | `public void historyPreset(int i)` | The i-th preset pressed, as its chip would (the lines it names, none hidden). |
| 845 | 3 | `public String historyGroupOf(String key)` | The picker's group (by name) a line is in. |
| 850 | 4 | `public void historyGroup(String group, boolean open)` | A group of the big chart's picker opened or closed, as its heading would (the chart's setup keeps it; the next draw shows it; UX23-C). |
| 856 | 4 | `public void historyFold(String key, boolean open)` | A fold of the page opened or closed ("hard times", "goods"), as its toggle would. |
| 862 | 4 | `public String historyLog(boolean on)` | The big chart on a log scale or off, as the chip would; why it cannot be drawn, or null when it can. |
| 868 | 3 | `public void historyLayers(boolean on)` | Real GDP's layers on or off, as the chip would. |
| 873 | 7 | `public boolean historyLegendClick(int i)` | The legend chip i of the big chart clicked, as the pointer would (it hides or shows the line); false when it has none. |
| 882 | 6 | `public void historyPicker(boolean open, String typed)` | The big chart's picker opened or closed, as "+ a series" would, and its search box typed into (UX23-C). |
| 890 | 4 | `public boolean historyPickerShown()` | Whether the big chart's picker is drawn open (UX23-C). |
| 896 | 4 | `public String historyPickerTyped()` | What the big chart's picker's search box says (UX23-C). |
| 902 | 4 | `public List<Node> historyPickerNodes()` | The open picker's nodes: its box, topics, groups and rows (UX23-C). |
| 908 | 4 | `public int historyChartMade()` | How many nodes the big chart's own pool (its legend and picker) made at its last draw (UX23-C). |
| 914 | 4 | `public List<String> historyPickerRows()` | The series the open picker shows a row for (UX23-C). |
| 920 | 4 | `public List<Node> historyLegend()` | The big chart's legend chips, as they are now. |
| 926 | 3 | `public static Object tooltipOf(Node n)` | The tooltip installed on a node (the object, to see it is the same one from month to month), or null. |
| 931 | 4 | `public List<Node> historyRanges()` | The big chart's range buttons, as they are now. |
| 937 | 3 | `public int historyHidden()` | How many lines the legend has switched off. |
| 942 | 3 | `public void historyWindow(double from, double to)` | The chart's window moved to these months, as a drag or an episode's row would. |
| 947 | 3 | `public void historyRange(int months)` | The chart's window on one of its ranges (a number of months, as ChartModel.RANGES gives them, or ChartModel.ALL), as a range button would. |
| 952 | 3 | `public int[] historyWindow()` | The window as it is: {first month shown, last month shown}. |
| 957 | 4 | `public int[] historyBounds()` | The history's ends: {first month, last month}. |
| 963 | 6 | `public double[] historyEpisodeSpan()` | The first named episode's span with a year either side, as moveChartTo(episode) would put the window, or null when the city has none. |
| 971 | 3 | `public void historyFull(boolean on)` | The chart's full screen on or off, as its button would (the page is drawn by the caller). |
| 976 | 3 | `public void historyBook(String said)` | The year book's card shown (with this said) or put away (null), without writing a book. |

### the pointer on the big chart (lines 980-1008)

| line | len | member | says |
|---:|---:|---|---|
| 983 | 7 | `public boolean historyHoverPlot()` | The pointer moved over the big chart's plot, as the toolkit would: a MOUSE_MOVED fired on the canvas; whether the chart now shows its crosshair. |
| 992 | 4 | `public boolean historyHovering()` | Whether the big chart shows its crosshair. |
| 997 | 4 | `private static void fireMouse(Node target, javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double y, java...` |  |
| 1002 | 6 | `private static javafx.scene.input.MouseEvent mouse(javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double...` |  |

### the real show methods, for what the clock decides (the count-up) (lines 1009-1083)

| line | len | member | says |
|---:|---:|---|---|
| 1012 | 3 | `public static double[] speedLadder()` | The speed ladder, as the clock steps along it. |
| 1017 | 3 | `public static double countUpTop()` | The fastest speed a figure still counts up at. |
| 1022 | 3 | `public void showPeople()` | People shown, as the rail's tab or a month landing shows it: the real show method (the chrome, then the page kept). |
| 1027 | 4 | `public void showHistory()` | City History shown, as the rail's tab or a month landing shows it. |
| 1033 | 3 | `public void forgetPeople()` | People forgotten, as another city opened would leave it: nothing kept, nothing just landed. |
| 1038 | 3 | `public void forgetHistory()` | City History forgotten, as another city opened would leave it. |
| 1043 | 4 | `public javafx.animation.Animation peopleCount()` | The count-up last started on LIVING HERE's figure on People, or null. |
| 1049 | 4 | `public javafx.animation.Animation readingCount()` | The count-up last started on the figure of the line's card on City History (the first card: its range bar's), or null. |
| 1055 | 6 | `private Label readingFigure()` | The figure of the first line's card on City History: the first child of the card's figures row, found by the card's range bar. |
| 1062 | 9 | `private Label livingHere()` |  |
| 1073 | 4 | `public boolean headcountMoved()` | Whether last month's headcount differs from this month's, as LIVING HERE's count-up reads them (it counts nothing from the same figure). |
| 1079 | 4 | `public String[] readingFigures(String key)` | The figure of the first line's card on the page now, and the figure the model gives that line now: they differ when a month has landed that the page has not drawn. |

### INFRASTRUCTURE, SERVICES AND THE LAND OFFICE (KP2): the three pages kept and built new, (lines 1084-2133)

| line | len | member | says |
|---:|---:|---|---|
| 1092 | 20 | **type** `public final class Page` | A screen, its retained pool, its drawing code and the hand that opens its home. |
| 1098 | 8 | `private Page(String name, String screen, java.util.function.Supplier<Kept.Pool> pool, java.util.function.ToDoubleFunction<Kept....` _(in KeptBench.Page)_ |  |
| 1108 | 3 | `public String name()` _(in KeptBench.Page)_ | What the harness's lines call the page. |
| 1114 | 5 | `private double timed(Kept.Pool pool, Runnable page)` | The draw's own milliseconds, for a page's code run as a kept draw from this pool. |
| 1121 | 7 | `public Page people(String name)` | People, under a name of the harness's own (the tab KeptCheck's first sections draw by drawKept(); a Page of it for the panel, UX9). |
| 1133 | 3 | `public void peopleFold(String name, boolean open)` | One of People's folds opened or closed, as a click on its toggle would. |
| 1138 | 3 | `public static List<String> infraPages()` | Infrastructure's pages, in the strip's order. |
| 1143 | 12 | `public Page infrastructure()` | Infrastructure's tab: the page `infraPage` (and on Freight `freightDivision`) names, over its fold state. |
| 1157 | 12 | `public Page infrastructureAt(String mode)` | Infrastructure's tab opened on one of its four modes (UX21 S8a): as infrastructure(), but its home is `mode` ("Roads", "Transit", "Freight" or "Ports"). |
| 1171 | 13 | `public Page services()` | Services' tab: the sub-page `serviceArea` and `servicePage` name, over its fold state. |
| 1186 | 15 | `public Page land()` | The land office: its side and place, the best-N count and its fold as the screen has them; the map is the screen's own. |
| 1206 | 16 | `public Page landZoning(String page)` | The land office's Zoning tab at a page (UX21 S7a): null for the ground, or a zone's ("zone:Agriculture"). |
| 1224 | 12 | `public Page landFunding(List<Integer> ids)` | The land office with these plots' funding unfolded, as showLandFunding() states it (Game.landNeedsFunding() holds for them): in their row for one plot, under THE BEST OFFERS for several. |
| 1238 | 12 | `public Page landFellShort(String paper, int bought, int asked)` | The land office with a buy that fell short said, as showFellShort() states it: `bought` of `asked` plots, the loan `paper` taken (null: the vault's dollars), as the red line under THE BEST OFFERS. |
| 1252 | 16 | `public Page landZoning(String name, String page)` | landZoning(page) under a name of the harness's own (UX21 S8a): the ground and a zone's page are two pages of the one tab, and the harness's lines say which. |
| 1273 | 8 | `public Page landZoningHeld(String name, String page)` | landZoning(name, page) whose home leaves the Zoning tab on its page, the picker folded, nothing staged (UX23): a dial held there is drawn after the home by the office's own show method, and landZoning's home forgets t... |
| 1287 | 17 | `public Page landZoningTab()` | The land office's Zoning tab on whatever page it stands at (UX21 S8a): landZoning(page) draws the page it was made for, so a choice cannot move it; this one's draw leaves the page to the hands (landZoningOpen, landZon... |
| 1306 | 4 | `public void landZoningOpen(String page)` | The Zoning tab put on a page, as its door would (null: the ground; a zone's, "zone:Agriculture"), a proposal about another page dropped; the next draw shows it. |
| 1312 | 3 | `public void landBuyTab()` | The office on its Buy ground tab again, as the tab chip would leave it (the Zoning tab's page and lines stay as they are); the next draw shows it. |
| 1317 | 3 | `public void landZoningLine(String key, boolean open)` | A line of the Zoning tab (its sector picker, "zoning:pick") unfolded or folded, as a click on it would. |
| 1322 | 3 | `public void landTermOpen(String way)` | The funding dropdown of one way ("bond" or "bill") unfolded on the office's funding, or none (null): the term a row's card is quoting. |
| 1327 | 6 | `public double drawKept(Page p)` | A page drawn kept from its screen's own pool (an arrival from another screen forgets it first, as keepMenu does): the draw's own milliseconds. |
| 1335 | 3 | `public void home(Page p)` | A page back on the page it opens on, nothing kept: the next draw makes every node. |
| 1346 | 1 | **type** `public record Sets(int count, int ignored, List<String> first)` | What one kept draw set on the nodes it handed back (KP2b/KP2c): style, text, graphic, padding, preferred size, disabling, constraints, and size/margin layout requests, including requests made by an equal raw JavaFX se... |
| 1358 | 3 | `public Sets redrawSets(Page p, java.util.Set<String> unmended)` | One more kept draw of a page, the city unchanged (no month between), with a listener on every node of the page before it: on its style; on a label's or a text's words and a label's graphic; on a region's padding and p... |
| 1366 | 51 | `public static Sets redrawSets(Node root, Runnable draw, java.util.Set<String> unmended)` | ...the same for any root and any draw (UP7): the listeners go on `root` and everything under it (a label, a box and its children), `draw` runs - a screen's refresh, the header's, the speed's repaint - and they come off. |
| 1419 | 3 | `public Sets redrawSets(Page p)` | ...with nothing unmended. |
| 1424 | 40 | `public boolean[] drawEndState() throws Exception` | KP2c's draw-end fixture: equal constraints and a greyed button stay put; omissions reset once. |
| 1466 | 14 | `public boolean foreignVitalsCell()` | A non-limitCell maker reapplies its own style before vitalsBar on each draw (KP2b's review). |
| 1482 | 40 | `public boolean[] keptPageInteractions() throws Exception` | Real pages twice kept: retold pictures and controls must give their own optional state each draw. |
| 1523 | 4 | `private static boolean rowsHandlers(Node n)` |  |
| 1529 | 18 | `public int[] sizeAndMarginSets() throws Exception` | Equal raw JavaFX setters cause layout, and the same redraw through the screens' helpers does not. |
| 1549 | 9 | `public int comparisonRoots()` | Saved comparison roots must end with the restore; they otherwise hold whole retired pages. |
| 1560 | 5 | `public java.lang.ref.WeakReference<Pane> retiredPicture()` | An unattached picture counted by the bench: only the diagnostic map could keep it alive. |
| 1567 | 9 | `public java.lang.ref.WeakReference<Node> retiredChrome() throws Exception` | A rendered temporary header child retired by restore: a no-stage scene must drain its dirty list too. |
| 1578 | 4 | `public static void releaseElsewhere(Node n)` | A physical release caught by the scene while a disabled slider cannot hear its own handler. |
| 1586 | 11 | `private static void watchSets(Node n, String what, javafx.beans.value.ObservableValue<?> property, int[] count, java.util.Map<S...` |  |
| 1598 | 7 | `private static void watchList(Node n, String what, javafx.collections.ObservableList<?> list, int[] count, java.util.Map<String...` |  |
| 1606 | 12 | `private static void heardSet(Node n, String what, Object was, Object now, int[] count, java.util.Map<String, Object[]> sources,...` |  |
| 1623 | 12 | `private static String[] whereSet()` | Where the write that is being counted comes from: {the two nearest lines of the game's own code on the stack that are not the bench's, "Pieces.java:132 < Kept.java:61"; the file of the nearest that is not Kept's, the ... |
| 1637 | 12 | `private static String differ(Object was, Object now)` | What changed between two values, as the report writes it: from where they part, each cut. |
| 1651 | 7 | `private static String describeSet(Node n)` | A node as the report of redrawSets names it: its class, its words (cut) and its first style class. |
| 1665 | 19 | `public List<List<String>> berthRowGoesToNone() throws Exception` | A berth kind's row, as the Ports page draws it (SectorScreen.berthRow in the scope berthScope() names), drawn kept with two berths standing and then with none, and the same row built new with none (KP2b): the signatur... |
| 1686 | 4 | `public int[] counts(Page p)` | The nodes the last kept draw of the page made new and handed back: {made, kept}. |
| 1692 | 3 | `public List<Node> pageTop()` | The page's top nodes, kept or not: the same objects from one kept draw to the next. |
| 1704 | 18 | `private void screenReferences(Object owner, boolean save) throws ReflectiveOperationException` | FS5: Bank and Government fresh draws overwrite their body/target owners. |
| 1727 | 21 | `public double[] showFresh(Page p) throws Exception` | Draw with an empty pool, saving the kept boxes and proven screen owners for exact restore. |
| 1750 | 18 | `public void restoreKeptPage() throws Exception` | The kept page and its captured owners back, without a redraw that could heal a faulty kept value. |
| 1769 | 2 | **type** `public record ReleasedComparison(List<java.lang.ref.WeakReference<Node>> fresh, boolean signature, boolean ...` |  |
| 1776 | 4 | `public void clearComparisonReleaseControl()` | Drop only the negative control's deliberately retained roots. |
| 1782 | 3 | `public ReleasedComparison retiredGovernmentComparisons() throws Exception` | Eight comparisons of an already active Government page; the last deliberately aborts after making its fresh graph. |
| 1787 | 4 | `public ReleasedComparison retiredGovernmentComparisons(boolean retain) throws Exception` | The same release fixture, optionally retaining its first actual fresh page as a leak control. |
| 1793 | 4 | `public ReleasedComparison retiredBankComparisons(boolean retain) throws Exception` | The same ordinary/aborted/leaked-page fixture for the Bank's proven body and target owners. |
| 1798 | 41 | `private ReleasedComparison retiredComparisons(Page page, boolean retain) throws Exception` |  |
| 1846 | 3 | `public void release()` | KP5: one-pixel snapshots drain dirty-node lists on scenes that have no window to pulse them. |
| 1850 | 4 | `private void release(Scene...scenes)` |  |
| 1860 | 3 | `public long[] canvasTargets()` | FS5/GB5: {canvases, targets, heap targets, heap bytes} reachable from the UI and its scenes. |
| 1865 | 5 | `public java.util.Set<Object> canvasTargetIdentities()` | Actual live Canvas textures: the cache purge must preserve these exact objects. |
| 1871 | 41 | `private List<Node> retainedNodes()` |  |
| 1914 | 3 | `public java.util.Set<Object> bitmapCaches() throws ReflectiveOperationException` | Reconstructible bitmap caches on the exact retained node graph, including skin viewport children. |
| 1918 | 13 | `private static java.util.Set<Object> bitmapCaches(List<Node> nodes) throws ReflectiveOperationException` |  |
| 1932 | 47 | `private long[] canvasTargetsProbe(java.util.Set<Object> identities)` |  |
| 1981 | 8 | `public static String renderer()` | The renderer Prism draws with (its pipeline's class: SWPipeline in software, D3DPipeline on Direct3D, ES2Pipeline), or why it could not be asked. |
| 1996 | 3 | `public static int[] releaseIdleEffectImages() throws Exception` | FS5: release only reusable, unlocked Decora images before weighing live UI ownership. |
| 2001 | 3 | `public static int[] invalidateBitmapImages(java.util.Set<Object> caches) throws Exception` | Release only reconstructible node bitmaps, leaving their nodes, cached flags and Canvas drawing buffers intact. |
| 2006 | 3 | `public static int[] releaseRendererImages(java.util.Set<Object> caches) throws Exception` | Normalize reconstructible node bitmaps and idle pool images before the fixed object budget. |
| 2013 | 56 | `private static int[] releaseRendererImages(java.util.Set<Object> caches, boolean pruneIdle) throws Exception` |  |
| 2071 | 4 | **type** `public record FixtureLifecycle(java.lang.ref.WeakReference<KeptBench> bench, java.lang.ref.WeakReference<?>...` | The actual fixture UI remains usable after its bench ends, then must release when its owner drops. |
| 2073 | 1 | `public void drop()` _(in KeptBench.FixtureLifecycle)_ |  |
| 2076 | 12 | `public static FixtureLifecycle retiredRendererFixture() throws Exception` |  |
| 2090 | 6 | **type** `public record BitmapPicture(javafx.scene.layout.StackPane root, ScrollPane pane, Label label)` | A real skin viewport's reconstructible bitmap, containing a non-reconstructible Canvas drawing. |
| 2091 | 1 | `public int[] pixels() throws Exception` _(in KeptBench.BitmapPicture)_ |  |
| 2092 | 1 | `public Node viewport()` _(in KeptBench.BitmapPicture)_ |  |
| 2093 | 1 | `public java.util.Set<Object> caches() throws ReflectiveOperationException` _(in KeptBench.BitmapPicture)_ |  |
| 2094 | 1 | `public void state(String text)` _(in KeptBench.BitmapPicture)_ |  |
| 2098 | 15 | `public BitmapPicture bitmapCachePicture() throws Exception` | ScrollPaneSkin itself enables the viewport bitmap cache; no production cache flag is changed. |
| 2115 | 7 | `private static void boxesOf(Node n, java.util.Map<Pane, List<Node>> out)` | Every box (Pane) under a node and the children it holds now. |
| 2124 | 3 | `public String spoilPage()` | One figure on the page made wrong (see spoil()). |
| 2129 | 4 | `private static void fold(java.util.Set<String> open, String key, boolean on)` | A fold's key put in a set or taken out of it. |

### the hands on what reshapes the pages (lines 2134-2175)

| line | len | member | says |
|---:|---:|---|---|
| 2137 | 4 | `public void infraOpen(String page, String division)` | Infrastructure on one of its pages (and on Freight, a division), as its strip would (the show method normalises the two; the draw does not). |
| 2143 | 3 | `public void infraFold(String name, boolean open)` | One of Infrastructure's folds ("roads", "transit", "railway", "freight") opened or closed. |
| 2148 | 7 | `public static List<String[]> servicesPages()` | Every sub-page of Services as {system, page}, in the strips' order. |
| 2157 | 4 | `public void servicesOpen(String area, String page)` | Services on one sub-page, as the two strips would. |
| 2163 | 7 | `public boolean servicesFoldStands(String key)` | Whether the page has what this fold lays out: the ladder's table where a stage has a seat, the prisons' statement where one stands (UX9: else the page is one line); the rest always. |
| 2172 | 3 | `public void servicesFold(String key, boolean open)` | One of Services' folds ("health:sick", "safety:police"...) opened or closed. |

### UX20 (H-K1): Services' tabs, the parts of a page, its folds' toggles and After school's switch (lines 2176-2381)

| line | len | member | says |
|---:|---:|---|---|
| 2179 | 3 | `public static String servicesBooks()` | The page every system's books sheet is (Services' "Books"), a page no tab lists: the door "The books, wide" opens it. |
| 2187 | 1 | **type** `public record Tab(String area, Node chip, Label name, Label figure, Node dot, String words, boolean dotShow...` | One of Services' four system tabs as the page drew it: its chip, its name, its worst figure and its dot, with what the model says the figure and the dot are now (ServicesScreen.areaWorstFigure() over CityNeeds.measure... |
| 2190 | 20 | `public List<Tab> servicesTabs()` | The tabs of the strip the page has drawn, one per system in the strip's order; a tab the page does not show is left out. |
| 2212 | 7 | `public ScrollPane servicesScroller()` | The scroller of the Services page as drawn (the outermost one in the page), or null when there is none. |
| 2226 | 20 | `public java.util.Map<String, Node> servicesParts()` | The page's parts by name, in the page's order: each child of the page's box (what the scroller holds, under its padding), named by its class and the first words on it with no figure in them (a group's title, a card's ... |
| 2248 | 7 | `public List<Labeled> foldToggles()` | Every fold's toggle on the page (the line a click opens or closes), in the page's order. |
| 2257 | 3 | `public static boolean foldOpen(Labeled toggle)` | Whether a fold's toggle says it is open. |
| 2262 | 3 | `public List<javafx.scene.control.Button> afterSchoolSwitch()` | The two chips of After school's switch of the adult's working life (Young adults, Established adults), as the page draws them. |
| 2267 | 9 | `public void afterSchoolStage(ham.citybuildersim.AdultStage stage)` | After school's switch put on a stage as a click on its chip would (the screen's field; the next draw shows it). |
| 2278 | 9 | `public ham.citybuildersim.AdultStage afterSchoolStage()` | The stage After school's switch is on, as the screen holds it. |
| 2289 | 4 | `public void landSide(int side)` | The land office's side (0 north to 3 west) picked, as its chip or the map would: no place on it yet. |
| 2295 | 3 | `public void landPlace(int place)` | The offer at a place (0 to 5) on the side shown picked, as its row would. |
| 2300 | 3 | `public int landSide()` | The side the office shows. |
| 2305 | 3 | `public void landCount(int n)` | How many offers "Buy the best N" is set to buy (the draw holds it inside what is listed). |
| 2310 | 3 | `public void landDetails(boolean open)` | The office's "details" fold opened or closed. |
| 2315 | 3 | `public void landPay(boolean fromVault)` | How the office pays: from the vault (true) or by converting cash (false), as its toggle sets it. |
| 2320 | 3 | `public boolean landPaidFromVault()` | Whether the office pays from the vault. |
| 2325 | 3 | `public int landListed()` | How many offers are listed. |
| 2330 | 8 | `public List<Integer> landFundingIds()` | The first count of the best offers the city cannot pay for as it stands, or null when it can pay for the whole shelf. |
| 2340 | 6 | `public String landBuy()` | The best offer bought through the model, as its row's Buy would (the receipt shows until the month turns); why not, or null when it was. |
| 2351 | 9 | `public int landBuyUntilShort(int limit)` | Offers bought, the best first through the model (Game.buyLandParcels(), as a row's Buy), until the city cannot pay for the best one as it stands, so that the funding page exists: how many it took, or -1 when the limit... |
| 2362 | 3 | `public int landWaiting()` | How many sectors wait on ground (the office's waiting card lists them). |
| 2367 | 4 | `public boolean landReceipt()` | Whether the land office holds a receipt now. |
| 2373 | 3 | `public boolean landOreEmpty()` | Whether the city owns no ore and no oil: the office draws one line, "Ore and oil: none owned", where it would draw the Ore card (UX9). |
| 2378 | 3 | `public boolean landLandmasses()` | Whether the city owns ground on a second landmass, so that the office lists its ground by landmass (a table kept since KP4: SectorScreen.oilTable, whose rows are scopes). |

### the controls (the rule: a control keeps the player's hand) (lines 2382-2542)

| line | len | member | says |
|---:|---:|---|---|
| 2385 | 4 | `public void showInfrastructure()` | Infrastructure shown, as the rail's tab or a month landing shows it: the real show method (the chrome, then the page kept). |
| 2391 | 3 | `public javafx.scene.control.Slider slider()` | The first slider on the page - Transit's fare - or null. |
| 2396 | 3 | `public static boolean held(Node n)` | Whether the player holds a node (Kept.held). |
| 2401 | 4 | `public static Label readingOf(javafx.scene.control.Slider s)` | The reading beside a slider, as the latest draw made it (the label the slider's listener writes). |
| 2407 | 4 | `public static double shownBy(javafx.scene.control.Slider s)` | What the dial's ladder says its thumb shows, as the latest draw built it (Ladder.shown()). |
| 2413 | 3 | `public static void press(Node n)` | A primary press on a node, as the pointer's. |
| 2418 | 3 | `public static void release(Node n)` | ...and the release (the node's own release handler runs: for the fare dial, it stages the thumb and redraws the screen). |
| 2423 | 3 | `public double stagedFare()` | The staged fare, or NaN when none is. |
| 2428 | 3 | `public void unstageFare()` | The fare put back as it is, as the card's "Leave it as it is" does (it drops the proposal). |
| 2433 | 3 | `public void stageFare(double value)` | The fare staged at a value, as a release on the dial stages it. |
| 2441 | 7 | `private javafx.scene.control.TextField filter()` | The filter box of City History as it is now, or null when the page has none: the page's first text field outside its charts (since UX23-C the big chart has boxes of its own, From, To and its picker's search). |
| 2450 | 4 | `private static boolean inChart(Node n)` | Whether a node stands inside a TimeChart (UX23-C). |
| 2460 | 17 | `public String historyFromFocus(String text) throws ReflectiveOperationException` | The big chart's From box given the focus and then, unless `text` is null, words typed into it, as the player would (UX23-C): the focus by requestFocus, or by reflection where the scene has no window. |
| 2479 | 4 | `public Object[] historyFromState()` | The big chart's From box: the node, its text and whether it has the focus (UX23-C). |
| 2485 | 7 | `public void historyFromBlur() throws ReflectiveOperationException` | The From box left, its focus taken off with whatever it holds, as the player leaves it (UX23-C). |
| 2494 | 4 | `public String historyFromShown()` | The big chart's window's first month as its From box writes it, and whether the window is on its range (UX23-C). |
| 2499 | 4 | `public boolean historyWindowOnRange()` |  |
| 2505 | 3 | `public int historyRangeOn()` | The range the big chart's window was last put on, in months (UX23-C; historyRange() puts it on one). |
| 2513 | 4 | `private javafx.scene.control.TextField search()` | The box the player types in on City History, which since UX23 is the big chart's picker's search field (the page's own filter box went): null where the page has no chart. |
| 2523 | 3 | `public String historyFilterFocus(String text) throws ReflectiveOperationException` | Words typed into City History's picker search and the box given the focus: how it got it - "requestFocus" when the scene took it, "setFocused by reflection" when this scene has no window to give it (a scene with no st... |
| 2528 | 4 | `public void historyFilterBlur() throws ReflectiveOperationException` | The focus taken off City History's picker search, as another click would. |
| 2534 | 3 | `public Object[] historyFilterState()` | City History's picker search: the node, its text, its caret and whether it has the focus. |
| 2539 | 3 | `public String historyFilterSet(String text)` | Kept.text on City History's picker search: the text it holds after. |

### BUILD AND THE CONSTRUCTION PAGE (KP3): the Build screen's pages and the construction page, kept and built new, (lines 2543-2808)

| line | len | member | says |
|---:|---:|---|---|
| 2549 | 6 | `public static List<String> buildPages()` | The pages the Build tab has: the Overview, then the categories in the strip's order. |
| 2557 | 4 | `public static boolean buildIsCity(String name)` | Whether a Build page is one of the city's five (rings, and a card on each), else the Overview or a market category. |
| 2563 | 5 | `public static List<String> buildRings(String category)` | The rings a city category has, by their labels in the page's order (none for the Overview and the market's). |
| 2577 | 3 | `public Page build(String name, String start, java.util.Map<String, Long> orders)` | The Build screen as BuildScreen has it: whichever page `buildCategory` names, the Overview or a category, set up as its show method sets it up and drawn by its draw; a page other than the one the pool last drew is the... |
| 2582 | 19 | `public Page build(String name, String start, java.util.Map<String, Long> orders, java.util.Set<String> pins)` | ...with the details of these buildings opened, the first of them picked. |
| 2603 | 3 | `public void buildOpen(String name)` | The Build screen on a page, as a tile or the strip's chip opens it (the next draw is the arrival). |
| 2608 | 3 | `public String buildPage()` | The page the Build screen is on. |
| 2613 | 3 | `public void buildRing(String category, int i)` | The ring at a place on a city category picked, as its card's click does (the click then draws the page again). |
| 2618 | 3 | `public void buildAuto(boolean on)` | Automatic building turned on or off through the model, as its switch does. |
| 2623 | 3 | `public boolean buildAuto()` | Whether automatic building is on. |
| 2628 | 5 | `public List<String> buildCardNames()` | The names of the buildings with a card on the page as the last draw laid it, in the page's order (the keyboard's list). |
| 2635 | 7 | `private List<Region> tileNodes()` | The buildings' tiles on the page now - the catalogue's rows in its wide form - in the order the page laid them out (BuildPanel.TILE). |
| 2644 | 7 | `private static<T extends Node> T find(Node root, Class<T> type, java.util.function.Predicate<T> test)` | The first node of a class under a root that passes a test, or null. |
| 2653 | 5 | `public List<String> buildTileNames()` | The buildings with a tile on the page, in the order it lays them out. |
| 2660 | 3 | `public boolean buildShowsNew(BuildingsTemplate t)` | Whether the Build screen shows NEW on a template's tile now (R5): its one rule, which the tile, the category's dot and the strip all ask. |
| 2665 | 3 | `public static boolean buildShowsNew(boolean modelNew, Integer firstDrawn, int month)` | The rule alone (R5): NEW while the model says so and the card was not first drawn in an earlier month than `month`. |
| 2670 | 3 | `public Integer buildNewSeen(BuildingsTemplate t)` | The month a template's card was first drawn in while it was NEW (R5), or null for one the screen has not drawn. |
| 2675 | 3 | `public List<BuildingsTemplate> buildShownNew()` | The templates that show NEW on the Build screen now (R5), in the templates' order. |
| 2680 | 7 | `public int buildNewChips()` | How many NEW marks the Build page shows (R5): the tiles that say NEW in their corners, and the card picked. |
| 2689 | 4 | `public String buildNewStrip()` | The words of the strip under the Build page's head that says what is new on the page (R5), or null when there is none. |
| 2695 | 7 | `public int buildNewStrips()` | How many of those strips the page has (UX7). |
| 2704 | 10 | `public List<String> buildNewDots()` | The category buttons at the Build page's head that carry the discovery's dot (R5), ringed so that it is told from a need's, by their names. |
| 2716 | 8 | `public int buildNewEdges()` | How many tiles on the Build page have the discovery's violet for their square's edge (R5). |
| 2726 | 4 | `public boolean buildPick(int tile)` | A building's tile picked, as its click does (the click then draws the page again). |
| 2732 | 4 | `public boolean buildPick(String building)` | ...or by its name, wherever it is on the screen; none for null. |
| 2738 | 3 | `public String buildPicked()` | The building picked, whose card is at the page's foot; null for none. |
| 2743 | 8 | `public boolean buildClick(String building)` | A click on a tile, as the pointer's, which draws the page again. |
| 2753 | 3 | `public javafx.scene.control.TextField buildField()` | The count's field on the card at the page's foot; null with no card there. |
| 2758 | 6 | `public boolean buildType(String words)` | A count typed in the foot's field, with its actual repricing and order-bar refill. |
| 2766 | 7 | `public boolean buildArrow(boolean up)` | The arrow up or down in the foot's count, as the player's key. |
| 2775 | 6 | `public String buildMark(int tile)` | The "×n" in a tile's corner, as the page shows it now; null with none dialled. |
| 2783 | 4 | `public void buildShow(String filter, boolean mine)` | The filters as the player sets them (the press then draws the page again): by the filter's name, and whether the city's own alone. |
| 2789 | 3 | `public void buildSort(String by)` | The sort, as the player sets it, by its name. |
| 2794 | 4 | `public void buildFold(boolean all)` | Every family folded, or none. |
| 2800 | 3 | `public static List<String> buildFilters()` | What the filter may be. |
| 2805 | 3 | `public static List<String> buildSorts()` | ...and the sort. |

### pressed, as the player's pointer and keys do (UX7) (lines 2809-3320)

| line | len | member | says |
|---:|---:|---|---|
| 2812 | 3 | `public boolean buildPressFamily(String name)` | A family's header clicked, by its name: folds or unfolds it. |
| 2817 | 4 | `public boolean buildFamilySays(String name, String words)` | Whether a family's header says words, in a label of its own. |
| 2823 | 3 | `public boolean buildPress(String words)` | A filter clicked - "All", "Needed now", "Can staff", "The city's own" - or a column's head of the catalogue, by the words it starts with. |
| 2827 | 5 | `private static boolean clicked(Node n)` |  |
| 2834 | 1 | `public boolean buildEnter()` | Enter on the page (UserInterface's key filter): whether there was anything to build. |
| 2837 | 1 | `public boolean buildBackspace()` | ...and Backspace: whether anything was cleared. |
| 2840 | 4 | `public boolean buildHint()` | Whether the keys' caption is on the page. |
| 2846 | 7 | `public List<String> buildPresses()` | What the page's buttons say, each Build among them: the card's and the order bar's. |
| 2855 | 1 | `public void buildOpenOn(String category, int i)` | A ring opened from another screen's door (BuildScreen.openOn()), by its place on a city category. |
| 2858 | 3 | `public long buildOrdered(String building)` | The count a building has dialled up on its card. |
| 2863 | 3 | `public boolean buildBarShows(String words)` | Whether the page shows a label with exactly these words (the order bar's line of the order, "3 × Walk-in Clinic"). |
| 2868 | 4 | `public void buildDetails(String building, boolean open)` | A building's details opened under its card, or put away, as the card's (i) does (the click then draws the page again). |
| 2874 | 6 | `public boolean buildInfo()` | A click on the card's (i), as the pointer's, which draws the page again. |
| 2882 | 3 | `public int buildBarFills()` | How many times the order bar has been filled since the screen was made (BuildScreen.barFills). |
| 2892 | 1 | **type** `public record BuildOrder(BuildingsTemplate template, Runnable reprice, Node button, javafx.scene.control.Te...` | The order on the Build page's card as the last draw laid it (QN1, NewUnitCheck 7; UX7: the card of the building picked, at the page's foot): the building it orders, its reprice, its Build button and its count's field ... |
| 2895 | 10 | `public BuildOrder buildOrder(String building)` | The order on the card of this building, as the last draw laid it; null unless it is the one picked. |
| 2907 | 3 | `public static void click(Node n)` | A primary click on a node, as the pointer's: a Build button's press runs on the click (Pieces.ActionButton). |
| 2912 | 3 | `public boolean buildBarSays(String part)` | Whether the page shows a label whose words contain these (the order bar's posts, "600 unskilled workers"). |
| 2917 | 3 | `public long buildDialled(String building)` | What is dialled up of a building now (BuildScreen.orderQty). |
| 2922 | 3 | `public String buildHeroDetail(ham.citybuildersim.BuildCard.Figures f)` | The words under a card's hero figure (BuildScreen.heroDetail()): a maker's other goods and what it is made from. |
| 2927 | 3 | `public String buildGroupSubtitle(ham.citybuildersim.BuildCard.Group group)` | The words beside a market group's heading (BuildScreen.groupSubtitle()): what a maker group makes and what from. |
| 2932 | 3 | `public List<String> buildWhatItDoes(ham.citybuildersim.BuildCard.Figures f)` | A card's sentences, as its details lay them (BuildScreen.whatItDoes(t, unit)): of the card's new unit. |
| 2937 | 3 | `public boolean buildPinned(String building)` | Whether the stat card of a building is pinned open. |
| 2942 | 7 | `public void showBuild()` | The Build screen shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 2953 | 12 | `private static Game.BuildResult refusalOf(String kind)` |  |
| 2967 | 11 | `private boolean namesRefusal(String kind, BuildingsTemplate t)` | Whether a building is of the kind that can meet this refusal at all (it names the page): a mine for ore, a plant or terminal for the sea... |
| 2985 | 13 | `public Object[] stoppedFor(String kind)` | A building and a count the model refuses for this reason (Game.buildRunStop(), the check an order passes before money), found by trying every building at a few counts: {the building, the count, true}. |
| 3000 | 25 | `public Page buildStopped(String kind, BuildingsTemplate t, int quantity)` | The page a build is stopped on, for this kind (STOPPED), this building and count, as it is drawn when the order came from the building's own category. |
| 3031 | 12 | `public Object[] fundingRun()` | A run the city cannot pay for, for the funding page: the first building and count (a few, the smallest first) such that the model lets some of it ahead and the part it funds costs more than the cash; {the building, th... |
| 3052 | 24 | `public Object[] fundingRunShort(double shortBy)` | A run the market cannot lend for, for the funding page with its shortfall (FB6, KBF1): fundingRun()'s building first and then the others, each at ten times the count until the model lets none of it ahead, the first wh... |
| 3085 | 58 | `public Object[] fundingRunCovered(double coverBy)` | The usual funding page's run, an offer covering the gap (REV-FB6-1): fundingRun()'s building first and then the others, each at ten times the count until the model lets none of it ahead, the first with a gap whose two... |
| 3145 | 62 | `public Object[] causeFundingRunCovered(double coverBy, java.util.function.DoubleConsumer setOpeningCash)` | Opening inputs for a real eligible covered run; native quotes/caps/minimums are unchanged. |
| 3208 | 1 | **type** `public record FundingCoverage(boolean okay, String detail)` |  |
| 3211 | 3 | `public FundingCoverage fundingCoverage(BuildingsTemplate t, int q, double coverBy)` | Read current inputs/quotes only; never re-cause cash, rates, bids or an order after the watched month. |
| 3216 | 3 | `public FundingCoverage fundingCoverageAfterMonth(BuildingsTemplate t, int q, double coverBy)` | After the real watched month, cash may cover the invoice; a borrowing shortfall need not persist. |
| 3220 | 28 | `private FundingCoverage fundingCoverage(BuildingsTemplate t, int q, double coverBy, boolean allowPaidByCash)` |  |
| 3250 | 5 | `private static double coveredGap(Game g, BuildingsTemplate t, int q)` | A run's funding gap as fundingRunCovered() reads it: the gap on the part the model lets ahead, or NaN when it lets none. |
| 3257 | 12 | `private static boolean covers(Game g, double sum, Auction.Cap cap, List<String> rejected, int[] counts, String where)` | Whether both the funding page's offers, quoted at its cap as runOffers() quotes them, would raise this sum. |
| 3270 | 9 | `private static String fundingQuoteOperands(Game g, ham.citybuildersim.DebtQuote q)` |  |
| 3284 | 4 | `public List<String> fundingShortWords(BuildingsTemplate t, int quantity)` | The funding page's shortfall lines for a run, as its answers draw them (BuildScreen.shortWords() over runOffers()): none when both offers cover it. |
| 3290 | 5 | `private static BuildScreen.RunFrom fundingFrom(BuildingsTemplate t)` | Where a run of one building is placed from, as buildFunding() draws it. |
| 3297 | 11 | `public Page buildFunding(BuildingsTemplate t, int quantity)` | The build funding page for a run of one order (the run must have a gap: fundingRun() finds one). |
| 3310 | 10 | `public Page buildFellShort(BuildingsTemplate built, int builtCount, BuildingsTemplate left, int leftCount, String paper)` | The page for when the loan went through and an order was still not built: `built` of one building and `left` of another, the loan `paper` ("20-year bond"). |

### the construction page (lines 3321-3382)

| line | len | member | says |
|---:|---:|---|---|
| 3324 | 3 | `public Page construction()` | The construction page, on the tab the screen is on; it opens on Sites with nothing picked and the find box empty. |
| 3329 | 13 | `public Page construction(String opensOn)` | ...opening on a tab ("Sites", "Timeline" or "Demolish"), with nothing picked and the find box empty. |
| 3344 | 4 | `public void constructionTab(String tab)` | The construction page on a tab ("Sites", "Timeline" or "Demolish"), as its tab chip opens it (the next draw is the page). |
| 3350 | 6 | `public void constructionPick(String name, boolean shell, int count)` | A building on the Demolish tab picked, as its row's click picks it, and how many of it to bring down. |
| 3358 | 3 | `public void constructionFilter(String filter)` | The screen's own find filter set, as a change that is not the player's typing (the box is then set by the next draw, never while it has the focus). |
| 3363 | 8 | `public String constructionPickable(boolean buyOut)` | The first building the city may demolish (buyOut false) or must buy out first (buyOut true) and has standing, by name; null when it has none. |
| 3373 | 4 | `public void showConstruction()` | The construction page shown through its real show method, on its tab (the chrome, then the page kept). |
| 3379 | 3 | `public int sitesOn()` | How many sites the city has on (the rows of the Sites tab and the bars of the timeline). |

### the first text field on a page: the yield box on the Overview, the find box on Demolish (lines 3383-3412)

| line | len | member | says |
|---:|---:|---|---|
| 3386 | 3 | `public String fieldFocus(String text) throws ReflectiveOperationException` | Text typed into the page's first text field and the box given the focus (see boxFocus()): how it got the focus. |
| 3391 | 4 | `public void fieldBlur() throws ReflectiveOperationException` | The focus taken off the page's first text field. |
| 3397 | 3 | `public Object[] fieldState()` | The page's first text field: the node, its text, its caret and whether it has the focus; null when it has none. |
| 3402 | 5 | `public String fieldType(String text)` | Text typed into the page's first text field as keys would, its listener running (outside a draw); the text it holds after. |
| 3409 | 3 | `public String fieldSet(String text)` | Kept.text on the page's first text field: the text it holds after. |

### the pointer over what a hover styles (lines 3413-3547)

| line | len | member | says |
|---:|---:|---|---|
| 3427 | 51 | `public Node hoverTarget(String kind)` | The first node of a kind on the page, or null: "rowGoes" (City History's row that moves the chart), "door" (Pieces.door: words and a "›"), "limitCell" (a vitals cell that is a door), "landRow" (an offer's row), "oreCa... |
| 3485 | 20 | `public String hoverKept(String kind, Runnable redraw) throws Exception` | The pointer put over the first node of a kind, the page drawn kept again (`redraw`), and the node looked at; then the pointer taken off and the page drawn again. |
| 3507 | 3 | `private static Node look(Node n)` | The node whose style a hover sets: the node itself, or the square of a building's tile (UX7). |
| 3517 | 21 | `public String hoverCrumb(Runnable redraw) throws Exception` | The pointer put over the crumb on a business's page ("Sectors ›", whose hover is its tooltip), the page drawn kept again (`redraw`), and the crumb looked at; then the pointer taken off and the page drawn again. |
| 3540 | 3 | `private Node crumb()` | The crumb on a business's page: the label that goes back to the list. |
| 3544 | 3 | `private static String clip(String s)` |  |

### THE BANK (KP5): the Overview and the six pages behind it, in both views, kept and built new, the hands on what (lines 3548-3657)

| line | len | member | says |
|---:|---:|---|---|
| 3554 | 3 | `public Page bank()` | The Bank tab on its Overview: nothing opened, the waterfall on this month, the Summary view. |
| 3563 | 9 | `public Page bank(String name, String area, String page, boolean statement)` | The Bank tab as a Page, as the screen draws it from its pool (the Overview when `area` is null, else the page `page` names behind it, in the Summary or the Statement view - which only Profit and Balance sheet have): i... |
| 3577 | 10 | `public Page central(String name, String page)` | The Bank tab on its other places as a Page, as the screen draws it from its pool (CBK1; UX22): the bond market when `page` is null, else the central bank's page `page` names (one of centralPages()), with nothing opene... |
| 3589 | 3 | `public void centralPick(String page)` | A chip of the central bank picked, as a click on it would: the page at its top (BankScreen.openCentral). |
| 3594 | 3 | `public void bankHomePick()` | "Bank" in a bank's head picked, as a click on it would: the commercial bank's Overview at its top (BankScreen.openOverview; the choice of the two banks until UX22). |
| 3599 | 3 | `public static List<String> bankPages()` | The six pages behind the Overview, in the chip strip's order. |
| 3604 | 3 | `public static List<String> bankFolds()` | The keys of the six pages' "details" folds, in the pages' order. |
| 3609 | 7 | `public void bankOpen(String area, String page, boolean statement)` | The screen on its Overview (`area` null), or on a page behind it in a view, as a chip or the switch would put it (the next draw shows it). |
| 3618 | 3 | `public void bankBonds()` | The Bank tab on its bond market, the switch's third place, as the switch would put it (the next draw shows it). |
| 3623 | 5 | `public void centralOpen(String page)` | The Bank tab on one page of the central bank, as a chip would put it (the next draw shows it). |
| 3630 | 3 | `public static List<String> centralPages()` | The central bank's pages, in the chip strip's order. |
| 3638 | 3 | `public void bankLine(String key, boolean open)` | A fold ("details"), a statement line or a borrower's sectors opened or closed, by its key, as a click on it would. |
| 3643 | 3 | `public void bankYear(boolean year)` | The Profit page's waterfall on the last twelve months or on this month, as its chip would put it. |
| 3648 | 4 | `public void showBank()` | The Bank tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 3654 | 3 | `public void forgetBank()` | The Bank tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### FINANCES (KP5): the hub and the six areas' pages, kept and built new, the hands on what reshapes them (an area and a (lines 3658-3799)

| line | len | member | says |
|---:|---:|---|---|
| 3665 | 3 | `public Page finances()` | The Finances tab on its hub: nothing opened, nothing folded open. |
| 3674 | 16 | `public Page finances(String name, String area, String page)` | The Finances tab as a Page, as the screen draws it from its pool (the hub when `area` is null, else the area and the page `page` names, or its first page when `page` is null): it opens with nothing folded open, no lin... |
| 3692 | 3 | `public static List<String> financeAreas()` | The six areas, in the hub's order. |
| 3697 | 3 | `public static List<String> financePages(String area)` | An area's pages, in its chip strip's order (the book's one page, Money's one, the fund's four). |
| 3702 | 3 | `public static List<String> financeFolds()` | What opens on the bond market's pages: every bond a row of the issues' table ("By due date"), and a bond's bids and asks as tables. |
| 3710 | 8 | `public void financesOpen(String area, String page)` | The screen on its hub (`area` null), or on an area and a page as a chip or a door would put it (the next draw shows it): the fund on no security, no line's page and no Close it now open. |
| 3720 | 6 | `public void financesYear(int year, boolean on)` | The book opened on a calendar year's lines, or with `on` every line from it on, as a column of the ladder would (the next draw shows it). |
| 3728 | 1 | `public void financesBondAsked(String words)` | Words asked in the bonds' box, as typed (the next draw shows them). |
| 3731 | 3 | `public List<ham.citybuildersim.Debt> financesPieces()` | The pieces of paper on the city's books, as the book lists them (the desk sorts them by when they fall due). |
| 3736 | 13 | `public void financesLine(ham.citybuildersim.Debt piece)` | A piece's own page opened under The book, as its desk row would (the next draw shows it); null puts the book back. |
| 3754 | 10 | `public void financesClose(ham.citybuildersim.Debt piece)` | Close it now opened on a piece, as its Close it now button would (the next draw shows it): its two boxes empty, and the back door to the line's page when that was open on the same piece. |
| 3766 | 4 | `public void financesTyped(int which, String text)` | What is typed in Close it now's two boxes (1 the face to buy back, 2 the most to pay), as the page keeps it: the next draw puts it in the box. |
| 3772 | 3 | `public javafx.scene.control.TextField[] financesCloseBoxes()` | Close it now's two boxes as the last draw made them (null before one has drawn them). |
| 3780 | 3 | `public void financesRolloverCap(boolean open)` | The hub's standing order "the highest yield it will take" opened, or every standing order closed, as a press on its chip would (UX22: the rollover's yield box is on that order's card, and the card shows only while it ... |
| 3785 | 3 | `public void financesFold(String key, boolean open)` | A "details" fold on a Finances page opened or closed, by its key, as a click on it would. |
| 3790 | 4 | `public void showFinances()` | The Finances tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 3796 | 3 | `public void forgetFinances()` | The Finances tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### Borrow, the bond market's book, the city's fund (KP5, slice C) (lines 3800-3887)

| line | len | member | says |
|---:|---:|---|---|
| 3803 | 5 | `public static List<String> borrowKinds()` | The kinds of paper Borrow offers, by key, in its tiles' order. |
| 3810 | 5 | `public static List<Integer> borrowTerms(String kind)` | The terms a kind is sold at (a bill's in months, a bond's in years). |
| 3817 | 3 | `public static List<String> borrowMoneys()` | The eight moneys the paper abroad may be asked in, by code. |
| 3826 | 13 | `public void financesBorrow(String kind, int term, String money, double ask, boolean callable, boolean hold)` | Borrow's choices as its tiles, columns, chips and switches would set them (the next draw shows them): the kind of paper, its term, the money it is asked in (abroad), the ask (0: none), whether a bond is asked callable... |
| 3841 | 3 | `public void financesMore(boolean open)` | Borrow's rarer settings (More) open or folded, as a press on their row would. |
| 3846 | 6 | `public void financesAskTyped(String typed, String refused)` | What is typed in Borrow's ask box and not yet set, over the ask as it stands (null: nothing typed), and what the box said of an entry it could not read. |
| 3854 | 3 | `public javafx.scene.control.TextField financesAskBox()` | Borrow's ask box as the last draw made it (null before one has). |
| 3859 | 3 | `public void financesCap(boolean fill, double value)` | The highest yield the sale will take, as its chips would set it. |
| 3864 | 7 | `public List<Integer> bondIds()` | The numbers of the businesses' bonds outstanding, the largest first (the bond market's book names one). |
| 3873 | 6 | `public void financesBondBook(int id)` | A bond's book opened on the Bank's bond market, as a click on its issuer's row would (the next draw shows it). |
| 3881 | 6 | `public List<String> fundSecurities()` | The securities the fund's Search lists with nothing typed, by lot key (the shares by value, then the bonds): the pages it may open. |

### the fund's words, read without a window (LF1c): a harness reads them on a played city (lines 3888-4057)

| line | len | member | says |
|---:|---:|---|---|
| 3891 | 8 | `public static List<String> fundActivityWords(Game g)` | What the fund's Activity page says on each line of its record, newest first, the rule's folded lines opened. |
| 3901 | 1 | **type** `public record FundLine(int month, String what, String money, String realized, List<FundLine> inside)` | One line of the fund's record as its page draws it: the month, what it says, its money and realized figures, and the lines it opens to. |
| 3904 | 3 | `public static List<FundLine> fundLines(Game g, String key)` | The lines of the fund's record, newest first, as Activity draws them (`key` null) or as the security under a lot key does (FAR1). |
| 3908 | 3 | `private static FundLine fundLine(FundScreen.Act a)` |  |
| 3913 | 1 | `public static String fundMoney(Game g, double thousands)` | An amount as the fund's pages write it. |
| 3916 | 1 | `public javafx.scene.control.Label labelOf(String words)` | The first label on the page that says this, or null. |
| 3919 | 5 | `public static List<String[]> fundPositionLines(Game g, String key)` | The label and the figure on each line of a security's YOUR POSITION, by its lot key. |
| 3926 | 1 | `public static String fundHeroIncomeNote(Game g)` | What the INCOME LAST MONTH card says under its figure on this city's fund. |
| 3929 | 1 | `public static String fundIncomeNote(double transferLastMonth, double incomeLastMonth)` | ...and the note itself, by the transfer last month and the income: how much it covered, or with no transfer to cover what the income is made of. |
| 3932 | 1 | `public static String fundIncomeLabel(String kind)` | The label of a lot's income on its page, by the lot's kind (FundView.SHARE, RESCUE, BOND, PREFERRED, WARRANTS). |
| 3935 | 1 | `public static String fundWrittenOffWords(String name, boolean bond)` | The record's line for a security written off with what it was: a bond's face, or a company's shares. |
| 3938 | 1 | `public static String[] tradeValuationWords(double change, String shown)` | The Trade screen's words for a valuation change (the month's) and for what has been written off since founding: the chip, the sentence behind it, and the statement's note (LF1c). |
| 3939 | 1 | `public static String[] tradeForgivenWords(double forgiven, String shown)` |  |
| 3942 | 5 | `public List<String> fundHoldings()` | The lots the fund holds, by key. |
| 3949 | 6 | `public void fundPage(String page)` | The fund on one of its four pages (the next draw shows it): no security open. |
| 3957 | 9 | `public void fundOpen(String key, String from)` | A security's page opened by its lot key, as a row would (the next draw shows it), from the page named; the ticket for it fresh. |
| 3968 | 9 | `public void fundTicket(boolean buy, boolean byAmount, double amount, String priceKind, int steps, boolean review)` | The ticket on the security open set as its chips, steps and press would: buy or sell, by amount or by quantity, the figure, the price's kind and steps, and whether it is at its review. |
| 3979 | 3 | `public static List<String> fundPriceKinds()` | The ticket's price kinds, in the chips' words: fair, bid, ask, last and the player's own. |
| 3984 | 5 | `public void fundSearch(String query, String filter)` | Search's words and chip, as the box and the chips would set them (the next draw shows them). |
| 3991 | 3 | `public static List<String> fundFilters()` | Search's chips. |
| 3996 | 5 | `public void fundActivity(String group, int months)` | Activity's chip and how many months it shows. |
| 4003 | 3 | `public static List<String> fundGroups()` | Activity's chips. |
| 4008 | 3 | `public javafx.scene.control.TextField fundSearchBox()` | The fund's search box as the last draw made it (null before one has). |
| 4013 | 3 | `public void fundFold(String key, boolean open)` | A fold or an opened row of the fund, by its key ("fund:closed", "fund:life", "fund:issuer:...", "fund:small:...", "fund:act:..."), as a click on it would. |
| 4018 | 3 | `public static List<String> fundFolds()` | The keys of the fund's folds and opened rows that exist before anything is held: the closed lots' and the Rules & cash page's. |
| 4023 | 3 | `public void fundAsk(double ask)` | What the fund's PAY IN, DRAW OUT asks for, as its steps would set it. |
| 4028 | 3 | `public double fundAsk()` | The amount after a press on PAY IN, DRAW OUT's actual steps. |
| 4033 | 8 | `public List<String> fundStepLabels()` | The positive cash-step labels on the fund page, as the player sees them. |
| 4043 | 1 | `public static double fundMoneyStep()` | The order ticket's or PAY IN, DRAW OUT's least money step, in the model's thousands. |
| 4049 | 3 | `public void fundOnShow(boolean here)` | Whether the fund's tab was on show before the next draw, as the show method tells it (FinancesScreen sets it): only then does the worth count on and a holding's payment pop when the month has moved, and (UserInterface... |
| 4054 | 3 | `public List<String> fundOpenRows()` | What the fund has opened so far (folds, grouped lines, bond issuers), for the harness to open every one of them. |

### the foreign default menu and the debt result menu (KP5, slice C) (lines 4058-4100)

| line | len | member | says |
|---:|---:|---|---|
| 4061 | 4 | `public Page foreignDefault()` | The foreign default menu: the page that asks twice before the city walks away from what it owes abroad. |
| 4076 | 9 | `public String financesBook(String kind, int term, double ask, boolean foreign, String money)` | Paper sold as the Borrow page's own button sells it, through the same calls (the quote struck on the city as it stands, then the booking the quote's card hands it to): the receipt's inputs are kept for the debt result... |
| 4087 | 6 | `public void financesBookedNothing(String summary)` | The receipt for nothing issued: no quote, the booking's words only (null: the page's own "Nothing issued."). |
| 4095 | 5 | `public Page debtResult()` | The debt result menu, drawn on what financesBook() last quoted and said. |

### THE MONEY SCREENS' HANDS (KP5, slice D): what KeptCheck's sections 55 to 68 reach that the slices' hands did not - the (lines 4101-4136)

| line | len | member | says |
|---:|---:|---|---|
| 4108 | 4 | `public ScrollPane pageScroller()` | The page's scroller (a Bank, Finances or fund page is a frame over a scroller), or null. |
| 4114 | 3 | `public void bankPick(String chip)` | A chip of the Bank tab picked, as a click on it would: "Overview" or one of the six pages, at its top (BankScreen.pick). |
| 4119 | 3 | `public void bankPickView(boolean statement)` | The Bank's Summary \| Statement switch picked, as a click on it would (BankScreen.pickView). |
| 4124 | 3 | `public void financesPick(String area, String page)` | A chip of the Finances tab picked, as a click on it would: the area's page at its top (FinancesScreen.open, no anchor). |
| 4132 | 4 | `public String financesSell(String kind, int term, double ask, boolean callable)` | Paper sold at home as the Borrow page's own button sells it (Borrowing.issue() of the quote it struck, at the default highest yield): what the booking said. |

### the boxes, given the focus and pressed under (lines 4137-4242)

| line | len | member | says |
|---:|---:|---|---|
| 4140 | 7 | `public List<javafx.scene.control.TextField> textFields()` | Every text field on the page, in the page's order. |
| 4149 | 3 | `public javafx.scene.control.TextField yieldBox()` | The yield box of a cap's chips ("type a yield, 4.5": the rollover's on the hub, Borrow's at home) on the page now, or null. |
| 4157 | 15 | `public static String boxFocus(javafx.scene.control.TextField box, String text) throws ReflectiveOperationException` | Words typed into a box and the box given the focus (see historyFilterFocus()): how it got it - "requestFocus" when the scene took it, "setFocused by reflection" when this scene has no window to give it, or why it coul... |
| 4174 | 5 | `public static void boxBlur(javafx.scene.control.TextField box) throws ReflectiveOperationException` | The focus taken off a box, as another click would. |
| 4181 | 3 | `public static Object[] boxState(javafx.scene.control.TextField box)` | A box: the node, its text, its caret and whether it has the focus. |
| 4186 | 4 | `public static String boxType(javafx.scene.control.TextField box, String text)` | Text typed into a box as keys would, its listener running (outside a draw); the text it holds after. |
| 4192 | 4 | `public static String boxSet(javafx.scene.control.TextField box, String text)` | Kept.text on a box: the text it holds after. |
| 4201 | 7 | `public boolean pressChip(String words)` | A chip pressed on the page, as the pointer would press it: the first button or label with exactly these words that can be pressed (a chip strip's Button is fired, a step chip's Label is clicked). |
| 4210 | 5 | `public String chipWith(java.util.function.Predicate<String> test)` | The words of the first chip or step on the page that pass a test (its label), or null. |
| 4217 | 4 | `private static javafx.scene.Node tableRow(javafx.scene.Node n)` | The row of a table that opens something and holds this, whose press is the row's (UX11); null for none. |
| 4226 | 11 | `public int fundUnfold()` | Every foldable row of the fund's page clicked open, as the pointer would (a holding's bond issuer "▸ ...", the "and N more under ..." row, an activity line that groups): how many were opened. |
| 4239 | 3 | `public void fundFoldsClosed()` | Every fold and row the fund has opened closed again (its page drawn on the next draw). |

### the pictures, and how often they draw (lines 4243-4335)

| line | len | member | says |
|---:|---:|---|---|
| 4246 | 3 | `public static List<String> pictureKinds()` | The kinds of picture KeptCheck's section 64 watches. |
| 4250 | 14 | `private static boolean isPicture(String kind, Node n)` |  |
| 4266 | 7 | `public List<Pane> pictures(String kind)` | Every picture of a kind on the page now, in the page's order. |
| 4283 | 18 | `public int repaints(Pane picture)` | How many times a picture has drawn itself since the bench first asked about it (0 at that first asking): a chart counts its frames (TimeChart.paints); a picture that clears its children and builds them again when it d... |
| 4303 | 4 | `public static String figuresOf(Pane picture)` | What a bar was last told (RankBar): its figures, for comparing one month with the next; the picture's signature for any other. |
| 4309 | 5 | `public static String layoutReason(Pane picture)` | Why a picture is waiting for a layout: itself, or which of its parts, and the figures it was last told. |
| 4316 | 3 | `public static boolean layoutRequested(Pane picture)` | Whether a picture has asked to be laid out again (a bar told a figure that moved: RankBar.set). |
| 4324 | 11 | `public static String pictureSignature(Node picture)` | What a picture and everything in it show now, a line a node: two pictures with the same lines draw the same. |

### the animations a month starts (lines 4336-4457)

| line | len | member | says |
|---:|---:|---|---|
| 4339 | 8 | `public List<javafx.animation.Animation> pageAnimations()` | Every animation a kept draw has played (Kept.play) on a node of the page: the last on each node. |
| 4349 | 4 | `public boolean animating()` | Whether any animation of the page is running. |
| 4355 | 7 | `public int notAtRest()` | How many nodes of the page that were popped are not at rest (a scale other than 1). |
| 4364 | 4 | `public Node bankProfitFigure()` | The PROFIT figure on the page (the Overview's scorecard, or a page's status strip): the node under the word, or null. |
| 4369 | 5 | `private static boolean saysProfit(Node first)` |  |
| 4376 | 5 | `public Pieces.SegmentBar bankGauge()` | The Overview's capital gauge: the bar in the card that opens "CAPITAL", or null. |
| 4386 | 8 | `public boolean bankGaugeMoved()` | Whether the capital gauge would grow on the month that has just landed, by the screen's own reading: the measure that binds is the risk-weighted one, it is finite, and the ratio of the month before (the history's last... |
| 4396 | 11 | `public double[] gaugeNumbers()` | The gauge's figure now, the risk-weighted ratio of the month before it (the history's second last), and the scale the bar is drawn on: for a failure to say what it saw. |
| 4409 | 7 | `public List<Integer> bondIdsLasting()` | The numbers of the businesses' bonds outstanding, the ones that fall due last first (the largest first among those): books that outlast a long section. |
| 4418 | 4 | `public String fundWorth()` | The fund's worth as the hero says it (the page's one 28-point figure), or null. |
| 4424 | 3 | `public static String yieldText(Auction.Cap cap)` | The yield box's text for a cap, as a page built new shows it (CapChips.yieldText): 0.045 is "4.500" (KP2b). |
| 4429 | 3 | `public static Auction.Cap yieldCapOf(String typed)` | The cap a typed yield names, as Enter in the yield box sets it (CapChips.fromWords, in per cent): "4.5" is the cap at 4.5% (KP2b). |
| 4434 | 3 | `public Auction.Cap borrowCap()` | The highest yield Borrow's sale will take, as the page keeps it (KP2b). |
| 4439 | 3 | `public void financesCapDefault()` | The highest yield the sale will take put back to what Borrow opens with (fair and the tail). |
| 4444 | 7 | `public int paidLines()` | How many holdings the fund's page says paid something in the month just landed ("paid +D$26k this month"). |
| 4453 | 4 | `public void forgetMoney()` | The Bank tab forgotten and the Finances tab forgotten, as another city opened would leave them. |

### SECTORS (KP4): the list and a business's five pages, kept and built new, the hands on what reshapes them, the (lines 4458-4615)

| line | len | member | says |
|---:|---:|---|---|
| 4465 | 3 | `public Page sectors()` | The list the Sectors tab opens on: folded to its first row (Show more), nothing opened, the Summary view. |
| 4473 | 14 | `public Page sectors(String name, String key, String page, boolean statement)` | The Sectors tab as a Page, as the screen draws it from its pool (the list when `key` is null, else the business and its page, in the Summary or the Statement view): it opens with nothing folded open or noted, the stat... |
| 4489 | 3 | `public static List<String> sectorPages()` | The five pages of a business, in the strip's order. |
| 4494 | 5 | `public static List<String> freightDivisions()` | Freight's divisions by the words on their chips: All, Haulage, Rail, Ports. |
| 4501 | 6 | `public void sectorsOpen(String key, String page, boolean statement)` | The screen on the list (`key` null), or on a business's page in a view, as a card's click, a chip or the switch would put it (the next draw shows it). |
| 4509 | 3 | `public void sectorsMore(boolean more)` | The list sorted by what the businesses kept (the old Show more: UX21 took the card's second row away) or by family (Show less). |
| 4514 | 3 | `public void sectorsNothing(boolean open)` | The list sorted by what the businesses run at (the old open line for the businesses with nothing built: UX21 folds them by why) or by family. |
| 4519 | 3 | `public static List<String> sectorsTops()` | The Sectors tab's three top pages by the words on their tabs (UX21 S8a): The economy, The list, The chain. |
| 4524 | 3 | `public static List<String> sectorsOrders()` | The list's three orders by the words on their chips (UX21 S8a): By family, By what it kept, By what it runs at. |
| 4529 | 3 | `public static List<String> sectorsChainViews()` | The chain's views by the words on their chips (UX21 S8a). |
| 4534 | 3 | `public void sectorsShareBook(String key, boolean open)` | The order book behind the Investors page's ITS SHARE card (UX21 S5c: "Order book ▸") of a business unfolded or folded, as a click on its switch would; a business with no shares has none. |
| 4539 | 4 | `public void sectorsTop(String top)` | The screen on a top page (by its tab's words), no business open, as a tab would put it; the next draw shows it. |
| 4545 | 3 | `public void sectorsOrder(String word)` | The list in one of its orders (by the words on its chip: sectorsOrders()), as the chip would sort it. |
| 4550 | 3 | `public void sectorsChainView(String view)` | The chain on one of its views (by the words on its chip: sectorsChainViews()). |
| 4555 | 5 | `public void sectorsDivision(String label)` | Freight's Operations page on one of its divisions, by the words on its chip. |
| 4565 | 9 | `public void sectorsFold(String kind, String key, boolean open)` | One of the pages' folds opened or closed: "every" (the fold of every line, on a business's Operations page), "foods" (the goods a column folds into one row, on the shops' and the kitchens'), "book" (the order book, on... |
| 4576 | 6 | `public void sectorsNotes(String key, boolean open)` | Every note of a business's four statements opened or closed, as the toolbar's "open every note" would. |
| 4584 | 3 | `public void sectorsNote(String key, String table, int note, boolean open)` | One note of one statement of a business opened or closed, as a click on its line would. |
| 4594 | 15 | `public int sectorsNoteOf(String key)` | The first note of a business's income statement a click opens on lines this month, or 0 when none does: its line drawn (shown, and not nil in the statement's columns) and its note not empty, the statement's own test f... |
| 4611 | 4 | `public void sectorsColumns(boolean change, boolean share)` | The statements' change and common-size columns on or off, as the toolbar's two chips would. |

### UX21 S8b: a business's The books (lines 4616-4667)

| line | len | member | says |
|---:|---:|---|---|
| 4619 | 3 | `public void sectorsCashFold(String key, boolean open)` | A business's statement of cash flows unfolded from its bottom lines, or folded to them, as a click on its toggle would (the key SectorScreen.foldKey makes). |
| 4624 | 4 | `public void sectorsDoor(String key, String name)` | A business's page opened by a name of today's five through the screen's real door (openSectorBooks): "Cash & debt" lands The books at its statement and its scroll lands there once the page is laid out. |
| 4630 | 3 | `public String sectorsBooksAt()` | The statement a door landed The books at (null before one did), and the part of the page its scroll landed on (null before one has). |
| 4634 | 3 | `public String sectorsBooksLanded()` |  |
| 4639 | 3 | `public ScrollPane sectorsScroller()` | The open business's page scroller (null with none drawn). |
| 4644 | 3 | `public Node sectorsBooksNode(String id)` | The node on the page with this id (a card of The books: "sector.books.cashflows"), or null. |
| 4649 | 7 | `public static List<String> wordsUnder(Node root)` | Every word under a node, in the order it is laid out (a card's labels). |
| 4658 | 4 | `public void showSectors()` | The Sectors tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 4664 | 3 | `public void forgetSectors()` | The Sectors tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### the pictures (lines 4668-4704)

| line | len | member | says |
|---:|---:|---|---|
| 4671 | 3 | `public Pane refineryPicture()` | The refinery's picture on the page, or null. |
| 4676 | 3 | `public Pane industryPane()` | A materials industry's picture on the page, or null. |
| 4681 | 7 | `public List<Pane> legBars()` | Every leg's bar on the page. |
| 4690 | 7 | `public static Object painted(Node picture)` | What a picture last painted, by identity (null before a first paint): another object only where the month's view moved or the width did. |
| 4699 | 5 | `public static List<Node> partsOf(Pane picture)` | What a picture (or a bar) holds now, in its order. |

### UX25: a sector's picture's hands (lines 4705-4735)

| line | len | member | says |
|---:|---:|---|---|
| 4708 | 7 | `public List<Pane> sectorPanes()` | Every sector's picture on the page (SectorScreen.SectorPane: first on The month of a business with no other picture). |
| 4717 | 3 | `public SankeyPane.Camera sectorCamera()` | The sector pictures' camera: the screen's one, on the business shown (UX24's Camera). |
| 4722 | 3 | `public static ham.citybuildersim.IndustryPicture.Picture sectorPainted(Pane pane)` | What a sector's picture last painted (null before its first paint, or for another pane). |
| 4727 | 3 | `public static double[] sectorView(Pane pane)` | A sector's picture's window, px: {width, height}. |
| 4732 | 3 | `public static void sectorWheel(Pane pane, double x, double y, double factor)` | The wheel turned on a sector's picture at (x, y), zooming it by `factor`, as the pointer would. |

### UX24: the Sankey drawer's hands (lines 4736-4769)

| line | len | member | says |
|---:|---:|---|---|
| 4739 | 7 | `public List<Pane> sankeyPanes()` | Every Sankey drawn on the page (ui.SankeyPane: Trade's river, a business's Operations). |
| 4748 | 9 | `public Page tradeRiverPage(String name)` | Trade's Overview with its month card on the river (UX22: The month is the Overview's card), as the card's chip would open it: at fit. |
| 4759 | 4 | `public void tradeRiverChip()` | The river's chip on the Month page picked, as the pointer would (it fits the river, and the screen is shown again). |
| 4765 | 4 | `public static void sankeyClick(Pane sankey, String key, int clicks)` | A node's box on a Sankey clicked, once or twice, as the pointer would: a door opens, a double-click focuses. |

### the count-up and the sweep (lines 4770-4865)

| line | len | member | says |
|---:|---:|---|---|
| 4773 | 5 | `public Label sectorsKept()` | The KEPT figure on the page now: the list's first cell, or the open business's. |
| 4780 | 3 | `private static boolean isKept(Label l)` | Whether a label says KEPT, or "KEPT  ›" (the cell that is a door says its name and a chevron). |
| 4785 | 4 | `private static boolean saysKept(Node first)` | Whether a cell's first node is its "KEPT" label, or the row that holds it beside an (i). |
| 4791 | 11 | `public List<Label> sectorsCardFigures()` | The net income each card on the list shows, in the order the grid has them: its figure's label. |
| 4808 | 17 | `public String[][] sectorsWords(String key)` | The words the figures read this month, from the model as the screen reads it, with last month's beside: {the list's KEPT, then the open business's KEPT}, each as {last month's, this month's}, and the cards' as {last, ... |
| 4827 | 4 | `public static boolean counting(Node figure)` | Whether a count-up is running on a figure now (one was started and has not finished or been stopped). |
| 4833 | 3 | `public static javafx.animation.Animation countOf(Node figure)` | The count-up last started on a figure: the animation object, or null. |
| 4838 | 3 | `public boolean hasFall()` | Whether the page has an income waterfall. |
| 4843 | 4 | `public javafx.animation.Animation fallGrowth()` | The growth last started on the page's income waterfall (a new month that animates starts one), or null. |
| 4849 | 7 | `public javafx.animation.Animation ringSweep()` | The sweep last started on a ring of the page (the plant's), or null. |
| 4858 | 7 | `public boolean hasRing()` | Whether the page has a ring with an arc to sweep (a plant that runs). |

### the controls (the two dials of the oil reserve) (lines 4866-5063)

| line | len | member | says |
|---:|---:|---|---|
| 4869 | 7 | `public List<javafx.scene.control.Slider> sliders()` | Every slider on the page, in the page's order: the oil reserve's FILL dial first, then its RELEASE dial. |
| 4878 | 3 | `public double staged(String key)` | What a policy dial has staged under its key ("reserveFill", "reserveRelease"), or NaN when nothing is. |
| 4883 | 3 | `public void unstage(String key)` | A policy dial's staged value dropped. |
| 4894 | 3 | `public double[] passes() throws Exception` | The scene's CSS and layout, as a frame's pulse runs them (Scene.doCSSPass and doLayoutPass, which touch only what is dirty): {CSS ms, layout ms}. |
| 4898 | 22 | `private static double[] passes(Scene sc, javafx.scene.Parent root) throws Exception` |  |
| 4922 | 9 | `public int[] pixels()` | The page as pixels, ARGB, row by row: the menu column's snapshot, with its width and height first. |
| 4938 | 5 | `public List<String> signature()` | The page as it is now, a line a node in the order its code made them: the node's class; its words; its inline style; the values code set on it (the styleable ones whose origin is code); whether it has a click, a hover... |
| 4949 | 19 | `public List<String> shortRowsReshaped()` | WHO GOES SHORT's rows in the panel in the two shapes a month can draw them in - every kind at one share, a line each; the kinds parted, a bar each - kept from the one into the other and back, beside the same rows buil... |
| 4975 | 3 | `private static void sign(Node n, String path, List<String> out)` |  |
| 4984 | 30 | `private static void sign(Node n, String path, List<String> out, boolean unlaid)` | One node and what is under it. |
| 5021 | 12 | `private static String codeSet(Styleable n)` | Every styleable value a node has now, by property, where it is not the property's initial value: what code set and what its style made of it, both pages styled and laid out alike. |
| 5035 | 11 | `private static String shape(Node n)` | A shape's own geometry, which no style sets. |
| 5048 | 15 | `private static String pathOf(javafx.scene.shape.Path p)` | A path's elements as figures: each element's kind and its end point (and a curve's controls). |

### TRADE & THE WORLD (KP6, slice B): the six pages and a nation's page behind Partners, kept and built new, the hands on (lines 5064-5225)

| line | len | member | says |
|---:|---:|---|---|
| 5071 | 3 | `public Page trade()` | The Trade tab on its Overview: nothing folded open, the steps, goods rather than businesses, the exchange buying and asking nothing. |
| 5079 | 16 | `public Page trade(String name, String page)` | The Trade tab as a Page, as the screen draws it from its pool: the page `page` names (one of tradePages()), and on Partners the nation tradeNationPick() names - it opens with nothing folded open, the steps, goods, the... |
| 5097 | 8 | `public Page tradeNation(String name, int nation)` | A nation's page behind Partners (the number from 1: tradePartners() names some), as the table's link would open it. |
| 5107 | 3 | `public static List<String> tradePages()` | The four pages, in the strip's order (UX22; six until then). |
| 5112 | 9 | `public static List<String> tradeFolds(String page)` | The keys of the "details" folds and "more" lines a page of the tab has, outermost first (a fold inside a fold needs the one it is in open). |
| 5123 | 3 | `public static String tradeNationFold(int nation)` | The key of the fold of the rest of a nation's goods on its page. |
| 5128 | 6 | `public void tradeOpen(String page)` | The screen on a page, as a chip would put it (the next draw shows it): a nation's page only by tradeNationPick(). |
| 5136 | 5 | `public void tradeNationPick(int nation)` | The screen on a nation's page behind Partners, as a row's link would put it (the next draw shows it); 0 is the table. |
| 5143 | 6 | `public List<Integer> tradePartners(int limit)` | The nations the month's table ranks first, at most `limit`, by number: the ones a row, a strip card or a link opens. |
| 5151 | 6 | `public List<ham.citybuildersim.Good> tradeGoods()` | The goods the Partners board offers, those the city sold first. |
| 5159 | 3 | `public void tradeGood(ham.citybuildersim.Good good)` | The Partners board of a good, as its chip would pick it. |
| 5164 | 3 | `public void tradeSpan(boolean year)` | The Partners table of the year so far or of the month, as its chip would pick it. |
| 5169 | 3 | `public void tradeLine(String key, boolean open)` | A fold, or a "more" line, opened or closed by its key, as a click on it would. |
| 5174 | 3 | `public void tradeRiver(boolean river)` | The Month page on the river or on the steps, as its chip would put it. |
| 5179 | 3 | `public void tradeByBusiness(boolean business)` | What we trade by business or by good, as its chip would put it. |
| 5184 | 8 | `public void tradeBuying(boolean buying)` | The exchange buying or selling, as its toggle would put it (an ask the other way cleared). |
| 5194 | 3 | `public void tradeAsk(double thousands)` | The exchange asked for this much (thousands of the city's money; the card keeps it to what there is to deal). |
| 5199 | 4 | `public String[] tradePastBound()` | The words of the exchange's warning past the bound for the ask now made - title, line, what is behind its (i) - or null under the bound (XI2; pure). |
| 5205 | 3 | `public void tradeMoney(String code)` | The exchange dealing in one of the eight moneys by its code (null: the mix when buying, the largest holding when selling). |
| 5210 | 4 | `public void tradeDoor(String page, String target)` | A door of the tab to a page and a card on it (TradeScreen.open(page, target)): the real open, which draws the screen through its show method. |
| 5216 | 4 | `public void showTrade()` | The Trade tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 5222 | 3 | `public void forgetTrade()` | The Trade tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### THE GOVERNMENT TAB (KP6, slice A): its four pages, kept and built new, the hands on what reshapes them (a page picked, a (lines 5226-5305)

| line | len | member | says |
|---:|---:|---|---|
| 5232 | 3 | `public Page government()` | The Government tab on its Overview: nothing folded open, no line opened. |
| 5240 | 8 | `public Page government(String name, String page)` | The Government tab as a Page, as the screen draws it from its pool, on the page `page` names (its first page when null): it opens with nothing folded open and no line opened. |
| 5250 | 3 | `public static List<String> governmentPages()` | The tab's four pages, in the chip strip's order. |
| 5255 | 3 | `public static List<String> governmentFolds()` | The keys of the folds the pages hold: the treasury's month, the paper, the bridge's two columns' "N more", and (UX10) the claims and the three ways of giving back (UX20: the output's months recorded left with Output). |
| 5260 | 9 | `public static List<String> governmentLines(String page)` | The lines of Revenue or Spending that open into who pays (the other pages have none). |
| 5271 | 3 | `public void governmentOpen(String page)` | The screen on the page `page` names, as a chip would put it (the next draw shows it). |
| 5276 | 3 | `public void governmentFold(String key, boolean open)` | A fold ("details" or a bridge column's "N more"), by its key, opened or closed, as a click on it would. |
| 5281 | 3 | `public void governmentLine(String page, String line, boolean open)` | A line of Revenue or Spending opened or closed into who pays, by its name, as a click on its row would. |
| 5286 | 3 | `public void governmentPick(String page)` | A chip of the Government tab picked, as a click on it would: the page, at its top (GovernmentScreen.open, no line). |
| 5291 | 3 | `public void governmentDoor(String page, String line)` | A door of the tab used, as its click would: the page opened with `line` opened and scrolled to (a budget line's name, or the Overview's BRIDGE or BALANCE). |
| 5296 | 4 | `public void showGovernment()` | The Government tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 5302 | 3 | `public void forgetGovernment()` | The Government tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### UX20 (H-K2): SECTORS' THE ECONOMY, and the hands that hold the redone Government pages and The economy through a month (lines 5306-5361)

| line | len | member | says |
|---:|---:|---|---|
| 5315 | 15 | `public Page economy(String name)` | Sectors' The economy (UX20: it was Government's Output) as a Page, as the first chip of the Sectors row puts it: no business open, drawn from the Sectors screen's pool in the panel's form ("panel/economy") or Wide's (... |
| 5332 | 5 | `public static List<String> governmentAllFolds()` | Every fold the three Government pages hold: governmentFolds() and the Overview's "the bridge, line by line" ("bridge lines"), which it leaves out. |
| 5339 | 3 | `public ScrollPane shownScroller()` | The scroller of the page on show, whichever screen drew it (servicesScroller() reads the window's page, not Services'): Government's, Sectors' The economy, either form. |
| 5344 | 3 | `public java.util.Map<String, Node> shownParts()` | The parts of the page on show, by name and in the page's order (servicesParts() reads the window's page, not Services'): what a card or group is called by its first words. |
| 5349 | 7 | `public List<Node> shownCharts()` | The time charts on the page on show (the rolling year of The economy, wide only), in the page's order. |
| 5358 | 3 | `public void governmentFlowFit()` | The Overview's flow looked at from fit (the camera is the screen's, held by a month; a page's first look starts there). |

### POLICY AND ZONING (KP6, slice C): the hub and every page of the five areas, kept and built new, the hands on what res... (lines 5362-5574)

| line | len | member | says |
|---:|---:|---|---|
| 5368 | 3 | `public Page policy()` | The Policy tab on its hub: nothing opened, nothing staged. |
| 5377 | 3 | `public Page policy(String name, String area, String page)` | The Policy tab as a Page, as the screen draws it from its pool (the hub when `area` is null, else the area and the page `page` names, or the area's first page when `page` is null; a zone's page of Zoning is "zone:" an... |
| 5385 | 10 | `public Page policy(String name, String area, String page, String[] open)` | ...with the lines `open` opened after it (a fold, or Taxes' "taxes:unlinked", which draws a dial each for the three income rates). |
| 5397 | 10 | `public static List<String[]> policyPages()` | Every fixed page of the five areas as {area, page}, in the tabs' order, then those of the old doors (Money's one: Zoning left for the land office with UX21, see landZoning()). |
| 5409 | 3 | `public static String[] policyHomeOf(String area, String page)` | The area and page an old door's names stand for now (PolicyScreen.homeOf): Research's Funding is Research's one page. |
| 5414 | 3 | `public static String policyZonePage(String sector)` | The page of the zone of a sector, as the area's tabs name it. |
| 5419 | 3 | `public static List<String> policySectors()` | Every sector's key, in the registry's order: each has a zone's page, zoned or not. |
| 5424 | 6 | `public void policyOpen(String area, String page)` | Policy on an area and page (`area` null: the hub), as a door or a tab would put it; the staged set dropped (the next draw shows it). |
| 5432 | 5 | `public void policyPick(String area, String page)` | A door of the tab pressed (PolicyScreen.open): the area and page at their top, through the real show method. |
| 5439 | 5 | `public void policyPickHub()` | The hub's door pressed (PolicyScreen.openHub). |
| 5446 | 3 | `public void policyLine(String key, boolean open)` | A fold, a payer's own dial, a course's own price or the folded zero payers (by its key) opened or closed, as a click on it would. |
| 5451 | 3 | `public java.util.Set<String> policyLines()` | The keys of the lines open now: what a page's folds hold. |
| 5456 | 3 | `public void policyStage(String key, double value)` | A change staged under a lever's key, as a release on its dial stages it (the next draw shows it). |
| 5461 | 3 | `public void policyUnstage(String key)` | A staged change taken back, as the tray's × does. |
| 5466 | 3 | `public void policyDrop()` | Everything staged dropped, as "Discard" or "Leave it as it is" does. |
| 5471 | 3 | `public java.util.Map<String, Double> policyStaged()` | What is staged now, by key, in the order it was staged. |
| 5476 | 3 | `public List<String> policyLevers()` | The keys of the dials the page on show has registered, in the order drawn: what the tray can name and apply. |
| 5481 | 4 | `public Node policyTray()` | The tray under the page, or null with nothing staged to show: the page's third top node. |
| 5487 | 7 | `public List<javafx.scene.control.Slider> policySliders()` | Every slider on the page, in the page's order (the dials': the first is the first card's). |
| 5496 | 7 | `public javafx.scene.control.Slider researchSlider(String leverKey)` | The slider of a research lever's line (a field's grant or prize, by the key it is staged under: researchGrantKey, researchPrizeKey), or null where the page draws none. |
| 5505 | 7 | `public List<String> researchLeverLines()` | The research lever lines the page draws (a field's grant and prize), by the key each is staged under, in the order drawn: a field has them only where a problem is in reach or one is set. |
| 5514 | 7 | `public int policyArrows()` | How many "→" arrows the page shows: one a dial card's effect that has moved, so a card drawn at its thumb shows its after. |
| 5523 | 7 | `public List<VBox> policyDoors()` | The cards of the page that are doors - a card's ground, a hand and a click: the hub's area cards, a tax's card on Taxes (KP2b); not the vitals strip's cells (Pieces.limitCell), which have no ground. |
| 5532 | 3 | `public static String strictLine(Game g, double thumb)` | What HOW STRICT's line says for a thumb at a place on the dial (KP2b): the words under the dial at that step, as the screen's own function makes them. |
| 5537 | 3 | `public boolean pageSays(String words)` | Whether a label on the page says exactly these words (KP2b). |
| 5542 | 3 | `public static String policyZoneTaxKey(ham.citybuildersim.Zoning.Tax tax, String sector)` | The key a zone's tax dial stages under, as Policy's Taxes rows have it: the same dial, the sector's own offset (KP2b). |
| 5547 | 4 | `public boolean policyZone(String sector, double share)` | A sector zoned through the model (a share of the dry ground, at the going price), as the zone's page applies it; false while zoning is shut. |
| 5553 | 3 | `public void policyUnzone(String sector)` | A zone taken off through the model. |
| 5558 | 5 | `public List<String> policyZoned()` | The sectors with a zone now. |
| 5565 | 4 | `public void showPolicy()` | The Policy tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 5571 | 3 | `public void forgetPolicy()` | The Policy tab forgotten, as another city opened would leave it: nothing kept. |

### THE RESEARCH AREA AND CITY HISTORY'S FLAGS (R5, slice B1): the pure helpers the Found page and the History flags are ... (lines 5575-5579)

### the Overview, Funding and the schools' lines (R3b, slice B) (lines 5580-5723)

| line | len | member | says |
|---:|---:|---|---|
| 5583 | 3 | `public static String researchGrantKey(ham.citybuildersim.ResearchCatalog.Field f)` | The key a field's grant is staged under on Policy > Research > Funding. |
| 5588 | 3 | `public static String researchPrizeKey(ham.citybuildersim.ResearchCatalog.Field f)` | ...and its prize. |
| 5593 | 3 | `public static String researchPostsWords(List<ham.citybuildersim.ResearchView.SchoolPosts> posts)` | What a kind of school's card says of the research posts it carries (ResearchScreen.postsWords()), or null for none. |
| 5598 | 3 | `public static String researchFindsWords(ham.citybuildersim.ResearchView.FieldReach r)` | What a field's head says of its finds under its schools (ResearchScreen.findsWords()): "2 found here, 8 from abroad". |
| 5603 | 3 | `public static boolean researchDrawsLevers(ham.citybuildersim.ResearchView.FieldReach r, ham.citybuildersim.ResearchView.Funding...` | Whether the page draws a field's prize and grant lines (ResearchScreen.drawsLevers()): a problem in reach, or a lever set. |
| 5608 | 3 | `public static String researchGrantSub(ham.citybuildersim.ResearchView.Funding fu)` | The line under a field's grant dial where a school hosts the field (ResearchScreen.grantSub()). |
| 5613 | 3 | `public static String researchPrizeSub(ham.citybuildersim.ResearchView.Funding fu, boolean researching)` | The line under a field's prize dial where no lab's threshold is marked on it (ResearchScreen.prizeSub()). |
| 5618 | 3 | `public static String researchSay(ham.citybuildersim.ResearchView.Card card)` | The sentence a Funding card ends in for this read of the field (ResearchScreen.sayWords()). |
| 5623 | 9 | `public boolean policyDoorClick(String title)` | A door card of the page (policyDoors()) that has a label with these words, clicked as a press on it would: false if there is none. |
| 5634 | 4 | `public String policyWhere()` | Where Policy is: the area and page the screen has open, "Research/Overview" (the hub: "/"). |
| 5640 | 3 | `public void policyApplyStaged()` | Everything staged applied through the tray's own path (PolicyScreen.applyStaged()), as Apply does; the next draw shows it. |
| 5645 | 5 | `public List<String> policyTrayWords()` | The tray's chips as the tray words them ("Engineering grant $1.2M → $1.4M"), in the order staged. |
| 5652 | 3 | `public static List<String> governmentSpendingNames()` | The names of the lines of the Government tab's Spending list, in order (GovernmentScreen.spendingNames()). |
| 5657 | 3 | `public List<Double> governmentSpendingAmounts()` | The amounts of those lines in this month's accounts, in the same order (GovernmentScreen.spendingAmounts()). |
| 5662 | 3 | `public static String[] governmentPlace(String line)` | Where a budget line of the Government tab is decided on Policy, {area, page}, or null (GovernmentScreen.policyPlace()). |
| 5667 | 3 | `public static int[] researchLevels(int[] months, int first, int last, double plotWidth)` | How high each dot of a timeline row stands (ResearchScreen.levels()) for the months given, at the width a plot is given: the dot and its gap are the screen's. |
| 5672 | 3 | `public static double researchSlot()` | What two dots must be apart not to stack, in pixels (the dot and its gap). |
| 5677 | 3 | `public static int[] researchTicks(int first, int last, double plotWidth)` | The months the timeline's year ticks stand at (ResearchScreen.yearTicks()), and the least width between two of them. |
| 5682 | 3 | `public static double researchTickRoom()` | The least width between two year ticks of the timeline, in pixels. |
| 5687 | 3 | `public static double researchX(int month, int first, int last, double plotWidth)` | Where a month stands across a plot (ResearchScreen.xOf()). |
| 5692 | 11 | `public List<double[]> researchDots()` | Every dot of the Found page's timeline, in the order drawn: {its left, top, width and height in its pane, then the pane's width and height}. |
| 5705 | 3 | `public static String flagCounts(int decisions, int discoveries)` | A flag's head counts, decisions and discoveries apart (TimeChart.flagCounts()). |
| 5710 | 3 | `public static String flagColour(String kind)` | The colour a flag of this kind is drawn in (TimeChart.flagColour()). |
| 5715 | 3 | `public static List<ham.citybuildersim.DecisionLog.Entry> decisionsInView(List<ham.citybuildersim.ChartModel.Flag> flags, int fr...` | The decisions of a window of flags, newest first, a discovery's left out (HistoryScreen.decisionsInView()). |
| 5720 | 3 | `public static int decisionsIn(ham.citybuildersim.ChartModel.Flag flag)` | How many decisions a flag holds, its discoveries left out (HistoryScreen.decisionsIn()). |

### THE HANDS THE KP6 HARNESS ADDS (KP6, slice D): what Trade counts up, and the width of its charts (lines 5724-5814)

| line | len | member | says |
|---:|---:|---|---|
| 5729 | 7 | `private static String headOf(VBox cell)` | The head word of a limit cell (Pieces.limitCell): its first child's words, whether that is a label or a row that starts with one. |
| 5738 | 8 | `public List<Label> tradeFigures()` | The two figures of Trade's strip that count up from last month's when a month lands: SOLD ABROAD's and BOUGHT ABROAD's, in that order (empty when the page has no such cells). |
| 5751 | 13 | `public String[][] tradeWords()` | The words the strip's two counted figures read, from the model as the screen reads them (TradeScreen.countFrom): {SOLD ABROAD, BOUGHT ABROAD}, each {last month's, this month's}; last month's is null while History hold... |
| 5766 | 7 | `public List<Pieces.MirrorRows> tradeBars()` | The mirror-row pictures on the page (the bars of what the city bought and sold abroad), in the page's order: the ones that grow out of their axis when a month lands. |
| 5775 | 8 | `public java.util.Map<Node, Tooltip> tooltips()` | Every tooltip on the page by the node that carries it, by identity: Kept.tip keeps a node's own tooltip from draw to draw, Tooltip.install on a draw's node makes a new one each time. |
| 5785 | 5 | `public java.util.Set<Node> nodesOnPage()` | Every node on the page, by identity. |
| 5792 | 7 | `public List<String> policyPayers(String tax)` | The keys of a tax's payers that show a row with a dial of their own (a payer's fold is "payer:" and its key), in the ranking's order: the first is the row at the top. |
| 5801 | 4 | `public String[] hunger()` | What WHO GOES WITHOUT (Pieces.whoGoesWithout) says now: {its figure's words, whether the door to the shops is "drawn" or "not drawn"}. |
| 5807 | 7 | `public List<double[]> chartWidths()` | Every time chart on the page with the width of the box it sits in: {the chart's width, the box's width}, in the page's order. |

### THE CLOCK ON EVERY RAIL SCREEN (KP7, slice D): the window's count of screens rebuilt in place, what the clock does after (lines 5815-6123)

| line | len | member | says |
|---:|---:|---|---|
| 5821 | 3 | `public int rebuiltInPlace()` | How many draws rebuilt the screen on show in place - the same screen drawn again with its page emptied - since the window was made (UserInterface.rebuiltInPlace). |
| 5826 | 3 | `public void clockRedraw()` | What the clock does after a month lands: the screen on show drawn again by its own redraw (UserInterface.redraw(), the call the clock's drawPaced() makes). |
| 5831 | 3 | `public String screenShowing()` | The name the screen on show gives the window: the one its show method passes to clearMenu() or keepMenu(). |
| 5840 | 11 | `public int[] rebuildProbe()` | The condition that moves rebuiltInPlace, caused: a page drawn the old way (clearMenu() and a page put in the menu column) twice under one name, then People shown through its real show method, an arrival from that name. |
| 5853 | 20 | `private Kept.Pool poolOnShow()` | The pool of the screen on show, by the name it gives the window, or null for a screen this does not know (a page drawn the old way, a menu). |
| 5878 | 4 | `public int[] drawnOnShow()` | The nodes the last kept draw of the screen on show made new and handed back: {made, kept}, or null where the screen on show draws through no pool this knows. |
| 5884 | 4 | `public void showLand()` | The land office shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 5890 | 4 | `public void showServices()` | The Services tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 5896 | 6 | `public Page withHome(Page p, String name, Runnable more)` | The page `p` under a name of the harness's own, with `more` run after its home as well: the harness's state on top of what the page opens on (a cell open, the measures column unfolded). |
| 5908 | 20 | `private String hoverLook(java.util.function.Supplier<Node> target, Runnable redraw) throws Exception` | The pointer put over the node `target` finds, the page drawn kept again (`redraw`), and the node looked at; then the pointer taken off and the page drawn again (the same as hoverKept(), for a node the kinds there do n... |
| 5936 | 29 | `public int[] canvasPixels()` | The page's canvases as one picture, in the order the page holds them, one under another ({width, height, then the pixels}, KeptCheck.alike()'s form; the empty part of a narrower canvas's row is nought): what no signat... |
| 5967 | 4 | `private Node rankingsLine()` | The first measure line on the Rankings tab's measures column that is not the one shown (the shown one is lit and has no hover): an HBox with a mouse-entered and a mouse-exited. |
| 5973 | 3 | `public String hoverRankingsLine(Runnable redraw) throws Exception` | The Rankings tab's measure line under the pointer: hoverKept()'s test, on the first line that is not lit (see hoverLook()). |
| 5978 | 3 | `private Pane rankingsRows()` | The table's picture (the rows are painted on canvases, with one region under them for the row the pointer is over), or null. |
| 5988 | 29 | `public String hoverRankingsRows(Runnable redraw) throws Exception` | The pointer moved over the first row of the Rankings table that lights under it, the page drawn kept again (`redraw`): the picture is the same node and the same row is lit, with no mouse-moved sent (a pointer that has... |
| 6023 | 22 | `public String rankingsRowsCursor(Runnable redraw) throws Exception` | The table's picture drawn kept once more, the city unchanged (KP2b): how many times its cursor was written by the draw, and the cursor after it. |
| 6047 | 4 | `private ScrollPane rankingsScroller(Pane rows)` | The scroller the table's picture sits in, or null. |
| 6060 | 51 | `public String hoverRankingsScroll(Runnable redraw) throws Exception` | The pointer over a row of the Rankings table while the page scrolls under it (KP2b): a wheel scrolls the page, the rows move under the pointer, and JavaFX sends the table no mouse-moved (it re-picks at a pulse and sen... |
| 6113 | 10 | `private static String bandNow(Pane rows, Region lit, double sceneY, boolean[] lights, double before)` | The band against the row under a pointer at this place in the scene: null when it is lit on that row (or not lit, where that row does not light), else the difference. |

### THE RANKINGS TAB (KP7, slice B): the tab as it opens, kept and built new, the hands on what reshapes it (a board, the... (lines 6124-6330)

| line | len | member | says |
|---:|---:|---|---|
| 6135 | 15 | `public Page rankings()` | The Rankings tab as a Page, as the screen draws it from its pool: it opens on GDP and the full list, Real world 2025 in the real US dollar, per year and at this month's rate, the first six measures pinned, nothing fol... |
| 6152 | 5 | `public static List<String> rankingsMeasures()` | The measures of the file, by their key, in the file's order: the ones the tab can show. |
| 6159 | 4 | `public static boolean rankingsSourced(String key)` | Whether the measure ranks on Real world 2025 against real places (false: only the player's cities rank on it). |
| 6165 | 3 | `public static List<String> rankingsBoards()` | The boards, by name: Real world 2025 and Your world. |
| 6170 | 3 | `public static List<String> rankingsMoneys()` | The moneys, by name: the city's, the game's US dollar and the real one. |
| 6175 | 3 | `public static List<String> rankingsPrices()` | The prices, by name: per year and static. |
| 6180 | 3 | `public static List<String> rankingsConverts()` | The conversions, by name: this month's rate, constant 2015 and PPP. |
| 6185 | 3 | `public static List<String> rankingsFilters()` | The filters of the table, by name: All, Nations, Cities, Your size and Your cities. |
| 6189 | 5 | `private static List<String> enumNames(Enum<?>[] values)` |  |
| 6196 | 3 | `public boolean rankingsHasNations()` | Whether the city has nations of its own, so that Your world is a board it can show (else the screen draws Real world 2025 in its place). |
| 6201 | 3 | `public void rankingsMeasure(String key)` | The measure shown, by its key, as a line on the measures column or a pinned rank on the card would show it. |
| 6206 | 4 | `public void rankingsBoard(String board)` | The board picked, by name, as its chip would (the money, the prices and the conversion as they are). |
| 6212 | 4 | `public void rankingsMoney(String money)` | The money picked, by name, as its chip would. |
| 6218 | 4 | `public void rankingsPrice(String prices)` | The prices picked, by name, as its chip would (they move only the saved cities' rows, and are locked in other cases). |
| 6224 | 4 | `public void rankingsConvert(String convert)` | The conversion picked, by name, as its chip would. |
| 6230 | 3 | `public void rankingsFilter(String filter)` | The filter picked, by name, as its chip would. |
| 6235 | 3 | `public void rankingsAround(boolean around)` | Full list or Around you, as its chip would put it. |
| 6240 | 3 | `public void rankingsAtAge(boolean atAge)` | Your cities at Now (false) or Your age (true), as its chip would put it. |
| 6245 | 3 | `public void rankingsBrowseAll(boolean all)` | The measures column folded to the pinned and the group shown (false) or opened on every group (true), as "Browse all" would put it. |
| 6250 | 4 | `public void rankingsPin(String key, boolean on)` | A measure pinned or unpinned, by its key, as the pin on its line would. |
| 6256 | 3 | `public void rankingsDrawer(String place)` | A place's drawer opened, by its id (a nation's or a region's in the file, "city", or a saved city's "saved:" and its slot), as its row or a neighbour on the card would; null closes it. |
| 6261 | 14 | `public List<String> rankingsDrawers()` | The ids a drawer can be opened on: the city, the file's first nation and first region, and the saved cities the screen has read. |
| 6280 | 5 | `public boolean rankingsSaveSlot10()` | The city saved into slot 10 of the folder it plays in, so that the Your cities board has a row to read. |
| 6287 | 3 | `public void rankingsRead()` | A read of the saved cities started on the screen's worker, as an entry to the tab starts one: its answer comes back through the FX thread (see rankingsReadLanded()). |
| 6292 | 4 | `public boolean rankingsReadLanded()` | Whether a read has landed: none is on the worker and the screen holds a snapshot. |
| 6298 | 4 | `public String rankingsSavedLeft()` | What the screen's snapshot left off the board, by why (SavedCities.left()), or "no snapshot" before a read has landed (FB6, KS1-Saved's trace). |
| 6304 | 4 | `public String rankingsReadState()` | The read's state on the screen, for a read that has not landed: on the worker or not, and a snapshot held or none. |
| 6310 | 4 | `public int rankingsSavedOnBoard()` | How many saved cities the screen's snapshot puts on the board (0 before the first read has landed). |
| 6316 | 3 | `public void rankingsUnread()` | The snapshot of the saved cities let go, as a tab not yet entered has it ("Your cities (reading...)" and no saved row). |
| 6321 | 4 | `public void showRankings()` | The Rankings tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 6327 | 3 | `public void forgetRankings()` | The Rankings tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### HOUSEHOLD MONEY (KP7, slice A): People's second page, kept and built new, the hands on what reshapes it (the view, a ... (lines 6331-6449)

| line | len | member | says |
|---:|---:|---|---|
| 6338 | 3 | `public Page householdMoney()` | Household money as it opens: no cell open, the matrix on Left over, the open books on The flow, the city's month's statement folded. |
| 6343 | 14 | `public Page householdMoney(String name)` | ...under a name of the harness's own. |
| 6359 | 3 | `public static List<String> householdViews()` | The matrix's two views, in the switch's order: Left over, Months of cover (UX20: they were One household and All of them before the matrix). |
| 6364 | 3 | `public void householdView(String view)` | The view picked, as the switch's chip would put it (the next draw shows it). |
| 6373 | 16 | `public List<String> householdCells()` | The cells of the grid that can be opened on the city as it is, by the key the grid opens them under, in the grid's order: a family's cell in each adult stage ("tier:SHAPE", the young append ":YOUNG"), then the rows be... |
| 6391 | 4 | `public void householdCell(String key)` | A cell of the grid opened by its key (see householdCells()), or none ("" - the quiet books), as a click on it would (the next draw shows it). |
| 6397 | 3 | `public String householdOpenCell()` | The cell the grid has open now: a draw closes one whose households have gone, so this is the answer after a draw. |
| 6402 | 3 | `public void householdStatement(boolean open)` | The city's month's statement ("the month as a statement") opened or closed, as a click on its toggle would. |
| 6407 | 7 | `public void householdDebt(String tier, String stage, boolean adult, boolean annual)` | HC2's visible debt-survey filters, with its comparison opened as its details chip does. |
| 6419 | 4 | `public void householdColumnWidth(double width)` | The menu column laid out `width` wide (its side padding takes the rest of WIDTH) or, for 0 or less, at WIDTH again: the books sit beside the grid from PeopleScreen.BESIDE and stack under it below that. |
| 6425 | 7 | `public Boolean householdBeside()` | Whether the open cell's books sit beside the grid on the page as laid out, or null when the page has no books pane. |
| 6434 | 4 | `public void showHousehold()` | Household money shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 6440 | 3 | `public void forgetHousehold()` | Household money forgotten, as another city opened would leave it: nothing kept (People's page too, which shares the screen's forget()). |
| 6445 | 4 | `public ScrollPane householdScroller()` | The window's scroller used by Household money's real redraw (HS3). |

### UX20 (H-A2): PEOPLE'S HEAD, ALARMS AND GROUPS; HOUSEHOLD MONEY'S MATRIX, ITS SWITCH, AND THE BOOKS OF A HOUSEHOLD OR ... (lines 6450-6629)

| line | len | member | says |
|---:|---:|---|---|
| 6468 | 25 | `public java.util.Map<String, Node> peopleParts()` | People's kept parts as the page draws them now, by name and in the page's order: "head" (the head card), "alarm:KIND" for each alarm row the page draws (or "alarm:well" for its one line when nothing is wrong), then ea... |
| 6495 | 1 | **type** `public record GridCell(int row, int column, int span, Node node, String words)` | One child of the matrix's grid: where it sits (and how many columns it spans: a band's head spans the row), the node, and the words on it and under it. |
| 6498 | 10 | `private javafx.scene.layout.GridPane matrixGrid()` | The matrix grid ("every household" is its foot row's name), or null when the page has none drawn. |
| 6510 | 16 | `public List<GridCell> householdMatrix()` | Every child of the matrix's grid in the grid's order (row, then column): heads, row names, cells and the foot; empty when the page has no matrix. |
| 6531 | 20 | `public static java.util.Map<String, GridCell> householdMatrixByName(List<GridCell> cells)` | The matrix's children by what they are rather than where they sit: "band / row name / column", the band being the head that spans the row above them (rows come and go with the households, so a row's place moves while ... |
| 6553 | 5 | `public List<javafx.scene.control.Button> chips(String...names)` | The chips of a two-way strip by their words, in the order asked; a chip the page does not show is null in its place. |
| 6560 | 3 | `public List<javafx.scene.control.Button> householdSwitch()` | The matrix's switch: Left over, Months of cover. |
| 6565 | 1 | `public static String leftViewName()` | The words of the matrix's two views and of the books' two halves, as the page's chips say them. |
| 6567 | 1 | `public static String coverViewName()` |  |
| 6569 | 1 | `public static String flowHalf()` |  |
| 6571 | 1 | `public static String statementHalf()` |  |
| 6574 | 3 | `public List<javafx.scene.control.Button> booksSwitch()` | The books' switch: The flow, The statement. |
| 6579 | 11 | `public static String lit(List<javafx.scene.control.Button> chips)` | The words of the chip a strip lights (its chosen chip has the accent edge), or null when none is lit or a chip is missing. |
| 6592 | 3 | `public boolean householdCoverView()` | Whether the matrix shows months of cover, as the screen holds it. |
| 6597 | 3 | `public boolean householdStatementHalf()` | Whether the open books show the statement half, as the screen holds it. |
| 6602 | 3 | `public void householdBooksHalf(String half)` | The books' half picked, as a click on its chip would put it (the next draw shows it): "The flow" or "The statement". |
| 6607 | 8 | `public List<String> householdTiers()` | The keys a tier's books open under, one per tier with households ("tier:" and its row), as a click on a tier's head would open them. |
| 6617 | 5 | `public VBox householdBooks()` | The open books' card: the column that holds the switch of the two halves, or null when no household's or tier's books are open on the page. |
| 6624 | 5 | `public static List<Node> nodesUnder(Node root)` | A node and every node under it (the harness's own count of what a draw handed back). |

### THE CONSTRUCTION TAB AND THE SPEED'S READING (UP7) (lines 6630-6799)

| line | len | member | says |
|---:|---:|---|---|
| 6643 | 6 | `public double drawFrameKept(boolean inCity, boolean open)` | The tab drawn kept, from its pool (the first draw makes every node): the draw's own milliseconds. |
| 6651 | 3 | `public boolean frameOpen()` | Whether the construction panel is open now, as the tab's click leaves it. |
| 6656 | 3 | `public int[] frameCounts()` | The nodes the last draw made new and handed back: {made, kept}. |
| 6661 | 3 | `public List<Node> frameKids()` | The tab's boxed nodes, in order: the same objects from one kept draw to the next. |
| 6666 | 3 | `public Node tab()` | The construction tab, made once. |
| 6671 | 3 | `public Label tabCount()` | The tab's count (the kinds of building on site). |
| 6679 | 7 | `public void showFreshFrame(boolean inCity, boolean open) throws Exception` | The tab built new in place of the kept one - the pool swapped for an empty one, so every node is made again, as every redraw did before UP7 - and laid out. |
| 6688 | 8 | `public void restoreKeptFrame() throws Exception` | The kept nodes and pool back where they were, and laid out. |
| 6698 | 3 | `public double[] framePasses() throws Exception` | The scene's CSS and layout, as a frame's pulse runs them: {CSS ms, layout ms}. |
| 6703 | 5 | `public List<String> frameSignature()` | The tab's signature, a line a node (see signature()); the box itself is signed too: its style, its tooltip, its handlers. |
| 6710 | 3 | `public int[] framePixels()` | The tab's pixels, as pixels() gives them. |
| 6715 | 3 | `public String spoilFrame()` | The tab's count made wrong by hand: the first label with a digit gets a "9" in front (see spoil()); what it said, or null. |
| 6723 | 3 | `public Sets frameSets(boolean inCity, boolean open)` | A second draw of the tab, the city unchanged, with a listener on every node of it (redrawSets): what it wrote. |
| 6728 | 3 | `public void pace(ClockPace pace)` | The header's pace swapped for this one: a ClockPace on a clock KeptCheck moves by hand puts the speed's reading in a known state. |
| 6733 | 3 | `public static double[] speedRungs()` | The speed ladder's rungs, in times real speed, lowest first: the index speed(int) takes. |
| 6738 | 3 | `public static String speedWords(int rung)` | A rung's words as the header writes them ("0.25×", "50×"). |
| 6743 | 3 | `public Label speedLabel()` | The header's speed reading, kept: the same label from one draw to the next. |
| 6748 | 3 | `public double speedWidth()` | The one width the reading holds, as the window measures it. |
| 6753 | 3 | `public void paintSpeed()` | The reading repainted in place, as the clock does between redraws. |
| 6758 | 3 | `public static double speedTextWidth(String text)` | A string's width in the reading's own font (the figures' face, 11 px), as the window measures the reading's widest text. |
| 6763 | 4 | `public boolean speedClipped()` | Whether the reading's words are cut short: the text its skin draws is not the text it was given. |
| 6772 | 12 | `public double[] speedOldWay(String text) throws Exception` | A label made as the reading was before UP7 - min width 34, the same style, this text - laid out alone on a scene of its own, as a row lays it out: {its width, its preferred height}. |
| 6786 | 3 | `public double speedHeight()` | The reading's preferred height, as laid out. |
| 6791 | 3 | `public Sets speedSets(Runnable draw)` | What the reading and the nodes round it wrote while `draw` ran, by redrawSets (the header's second draw, or paintSpeed()). |
| 6796 | 3 | `public double headerChildX(int i)` | The x of the header's i-th child, as laid out. |

### FB2: THE CAUSAL FIXTURES OF THE REPAIRS (KL1, KS1-UI, BF1-K) (lines 6800-7532)

| line | len | member | says |
|---:|---:|---|---|
| 6811 | 6 | `private Pane probeHost(Node n, double w, double h)` | A node on a scene of its own, themed as the bench's pages are, so that its CSS and layout can be run. |
| 6819 | 4 | `private Pane probeFixed(Region n, double w, double h)` | ...with the node left to be sized by hand: a plain Pane autosizes its managed children to their preferred sizes at every layout. |
| 6824 | 5 | `private static List<String> signLines(Node n)` |  |
| 6831 | 2 | **type** `public record BlankLabels(String name, List<List<String>> signatures, boolean rendered, boolean identities,...` | FS5H: actual native signatures through rendered words, empty words, an unchanged draw and raw CountUp text return. |
| 6834 | 54 | `public List<BlankLabels> blankLabelsProbe() throws Exception` |  |
| 6889 | 16 | `private static Node blankLabelNode(int kind, boolean blank, javafx.scene.text.Text graphic, java.lang.reflect.Method schedule)` |  |
| 6906 | 10 | `private Pane blankLabelHost(Node node, boolean scroll)` |  |
| 6917 | 3 | `private static void blankLabelPasses(Pane host) throws Exception` |  |
| 6922 | 3 | `private static ham.citybuildersim.Buyback.Result ladderQuote(double scale, boolean taken)` | A quote of the buyback ladder: six slices of Buyback.Holder's four, their faces times `scale`, the face taken (when `taken`) too. |
| 6927 | 10 | `private static ham.citybuildersim.Buyback.Result ladderQuote(double scale, boolean taken, int only, double add)` | ...with `add` more face on slice `only` (none: -1). |
| 6945 | 29 | `public int[] ladderProbe() throws Exception` | KL1: a kept BuybackLadder told a quote and then the same quote with every face moved by 1.4e-8 of itself (what GW1's city moved them by in months 2 and 6 with nothing typed), with nothing taken and with part of it tak... |
| 6980 | 21 | `public List<List<String>> headerTileProbe() throws Exception` | KS1-UI: a header tile told the same words at widths that make it show its longest wording, then the next, then the shortest, and back (the RATE tile's "D$1,000,000,000.00 per US$" at the rate's ceiling is the longest ... |
| 7007 | 20 | `public List<List<String>> segmentBarProbe() throws Exception` | HW1's Your rate, mended under KS1-UI: a SegmentBar whose dial tick is named when the rate is away from the dial and not when it is near (FinancesScreen.realCard's `near ? |
| 7033 | 43 | `public int[][] partnersChartProbe(int levels) throws Exception` | BF1-K: Partners' chart told where the next buyers join, then other places (a fraction of a pixel on), then the first again: for each telling, how the kept chart's picture and a chart built new's, told the last, part -... |
| 7082 | 25 | `public List<List<String>> fundRowsProbe() throws Exception` | BF1-K: Fund Search's rows told securities whose price, move and held words come and go (a bond has a price and none held, a share held has both...) at the same places, as FP1's rows are kept in their place when the ma... |
| 7108 | 9 | `private static Node foundRows(FundScreen fs, Game g, String[][] state)` |  |
| 7119 | 2 | **type** `public record GutterProof(boolean controls, boolean dimensions, boolean pixels, boolean retained, boolean u...` | The independently caused native gutter boundary, including both prior scrollbar histories. |
| 7122 | 7 | **type** `private static final class GutterGraph` |  |
| 7130 | 2 | **type** `private record GutterShot(List<String> signature, int[] pixels, Bounds viewport, Bounds page, double conten...` |  |
| 7134 | 75 | `public GutterProof governmentGutterProbe() throws Exception` | An isolated bench calls the real frameOver; controls alone replace its policy with AS_NEEDED. |
| 7210 | 25 | `private void gutterDraw(GutterGraph graph, String text, double height, ScrollPane.ScrollBarPolicy control, Method frameOver, ja...` |  |
| 7236 | 3 | `private static void gutterFill(Region filler, double height)` |  |
| 7240 | 7 | `private GutterShot gutterShot(GutterGraph graph)` |  |
| 7249 | 1 | **type** `public record RowsProbe(List<List<String>> signatures, int[] made, int[] madeAgain)` | KS1-Gov's probe: what each state's draw made new and what its unchanged redraw made, and the page's signature, kept beside built new. |
| 7259 | 33 | `public RowsProbe governmentRowsProbe() throws Exception` | KS1-Gov: the pieces the Government Overview's lines come and go in - the ring's arcs and its key's rows (a slice a line), the bridge's steps (a step a line, the ones at nothing left out) and the treasury statement's r... |
| 7299 | 2 | **type** `public record WalkAxisMove(double fromAxis, double keptAxis, double freshAxis, String signatureDifference, ...` | KPZ1's probe of one move: a waterfall's rows kept from one walk and handed another, beside the other walk built new - where the axis stood after the first walk, the kept axis's translateX and the fresh one's, the firs... |
| 7303 | 1 | **type** `public record WalkAxisProbe(WalkAxisMove neverBelow, WalkAxisMove zeroRange, WalkAxisMove control, WalkAxis...` | KPZ1's probe: a walk below zero kept and handed one that never is and a zero range, each beside the walk built new, and the two controls that do part. |
| 7306 | 1 | **type** `private record WalkSame(String signature, String bits, String bounds, boolean pixels)` | What one comparison of a kept waterfall page with one built new found: signature, bits, bounds, pixels. |
| 7327 | 5 | `public WalkAxisProbe walkAxisProbe() throws Exception` | KPZ1: the Bank's Profit page draws a waterfall's rows (WalkRows) whose one-pixel axis stands at the walk's zero line. |
| 7334 | 4 | `private static List<Pieces.Step> walkOf(double takings, double costs)` | A walk of the names every month has - takings, costs, the profit as a total - the takings and the costs in units of WALK_UNIT. |
| 7339 | 3 | `private static Node walkPage(List<Pieces.Step> steps)` |  |
| 7343 | 30 | `private WalkAxisMove walkAxisMove(List<Pieces.Step> from, List<Pieces.Step> to, List<Pieces.Step> built, boolean nudge) throws ...` |  |
| 7374 | 4 | `private static WalkSame walkAgainst(Pane kept, Pane fresh)` |  |
| 7380 | 6 | `private static String lineDifference(List<String> kept, List<String> fresh)` | The first line of a signature that parts from the other's, both told, or how many lines each has; null where the two are one. |
| 7388 | 5 | `private static Region walkAxisOf(Node n)` | The one-pixel axis of a waterfall's first row: the first region under the node that is styled in the axis's edge colour. |
| 7394 | 10 | `private static Region findWalkAxis(Node n)` |  |
| 7409 | 19 | `private static String bitDifference(Node kept, Node fresh, String path, int at, boolean bounds)` | The first node, walked in one order through two trees, whose look and size (or, for bounds, its boundsInParent) parts from the other's by a bit of a double (-0.0 is not 0.0), as "path property kept against built new";... |
| 7429 | 13 | `private static double[] bitsOf(Node n, boolean bounds)` |  |
| 7443 | 16 | `private static Node governmentRows(String[] lines, String[] steps)` |  |
| 7471 | 19 | `public int[] parkedCullProbe()` |  |
| 7492 | 2 | **type** `public record LadderQuantum(double quantum, double tinyPx, double bigPx, boolean tinyKept, boolean tinyEqua...` | KL1's quantum probe: what a face's drift does to a bar, against the picture's own quantum. |
| 7500 | 32 | `public LadderQuantum ladderQuantumProbe() throws Exception` | KL1: one holder's face moved so that its bar moves by a hundredth of a pixel (under FinancesScreen.BuybackLadder.PIXEL_QUANTUM: the ladder is the picture it was, the nodes it held) and by half a pixel (over it: it is ... |

