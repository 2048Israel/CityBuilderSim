# KeptBench.java - 7,951 lines · 801 methods · 19 constants · interface

`ham/citybuildersim/ui/KeptBench.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Uses:** [Kept](Kept.md) (181), [Pieces](Pieces.md) (64), [FinancesScreen](FinancesScreen.md) (53), [Game](Game.md) (44), [SankeyPane](SankeyPane.md) (44), [Palette](Palette.md) (41), [SectorScreen](SectorScreen.md) (41), [FundScreen](FundScreen.md) (38), [TimeChart](TimeChart.md) (33), [PeopleScreen](PeopleScreen.md) (32), [BuildingsTemplate](BuildingsTemplate.md) (32), [BuildScreen](BuildScreen.md) (31), [Sankey](Sankey.md) (24), [RankingsScreen](RankingsScreen.md) (23), [BuildAdvice](BuildAdvice.md) (22), [UserInterface](UserInterface.md) (19), [TradeScreen](TradeScreen.md) (19), [ResearchScreen](ResearchScreen.md) (19), [FreightView](FreightView.md) (17), [PolicyScreen](PolicyScreen.md) (17), [Auction](Auction.md) (15), [Rankings](Rankings.md) (15), [ServicesScreen](ServicesScreen.md) (13), [BankScreen](BankScreen.md) (12), [LandScreen](LandScreen.md) (12), [Buyback](Buyback.md) (12), [BuildPanel](BuildPanel.md) (11), [HistoryScreen](HistoryScreen.md) (10), [GovernmentScreen](GovernmentScreen.md) (10), [PartnersView](PartnersView.md) (9)... and 68 more

**Used by (26):** [AlertsBench](AlertsBench.md), [BorrowBench](BorrowBench.md), [ConsoleBench](ConsoleBench.md), [CurrencyCheck](CurrencyCheck.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FormatsCheck](FormatsCheck.md), [FundingPageCheck](FundingPageCheck.md), [HistoryCheck](HistoryCheck.md), [KeptAnchorBench](KeptAnchorBench.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [KeptSizesBench](KeptSizesBench.md), [KeptTextBench](KeptTextBench.md), [KeptTimingCheck](KeptTimingCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NewUnitCheck](NewUnitCheck.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [PolicyBench](PolicyBench.md), [ReformDials](ReformDials.md), [SankeyPaneSections](SankeyPaneSections.md), [SectorPictureCheck](SectorPictureCheck.md), [ShortSellingCheck](ShortSellingCheck.md), [StepsCheck](StepsCheck.md)

## Sections

| line | section |
|---:|---|
| 224 | THE CHROME (UP2): the header and the rail, kept and built new |
| 415 | THE TWO PANELS (UP2, slice 2b): the city panel and the construction panel |
| 602 | CITY HISTORY (KP1): the page kept and built new, and the hands on its choices |
| 858 | · the hands on what reshapes the page |
| 1019 | · the pointer on the big chart |
| 1048 | · the real show methods, for what the clock decides (the count-up) |
| 1123 | INFRASTRUCTURE, SERVICES AND THE LAND OFFICE (KP2): the three pages kept and built new, |
| 2189 | · the hands on what reshapes the pages |
| 2231 | · UX20 (H-K1): Services' tabs, the parts of a page, its folds' toggles and After school's switch |
| 2437 | · the controls (the rule: a control keeps the player's hand) |
| 2598 | BUILD AND THE CONSTRUCTION PAGE (KP3): the Build screen's pages and the construction page, kept and built new, |
| 2864 | · pressed, as the player's pointer and keys do (UX7) |
| 3409 | · the construction page |
| 3471 | · the first text field on a page: the yield box on the Overview, the find box on Demolish |
| 3501 | · the pointer over what a hover styles |
| 3637 | THE BANK (KP5): the Overview and the six pages behind it, in both views, kept and built new, the hands on what |
| 3747 | FINANCES (KP5): the hub and the six areas' pages, kept and built new, the hands on what reshapes them (an area and a |
| 3889 | · Borrow, the bond market's book, the city's fund (KP5, slice C) |
| 3977 | · the fund's words, read without a window (LF1c): a harness reads them on a played city |
| 4156 | · the foreign default menu and the debt result menu (KP5, slice C) |
| 4199 | THE MONEY SCREENS' HANDS (KP5, slice D): what KeptCheck's sections 55 to 68 reach that the slices' hands did not - the |
| 4235 | · the boxes, given the focus and pressed under |
| 4341 | · the pictures, and how often they draw |
| 4434 | · the animations a month starts |
| 4556 | SECTORS (KP4): the list and a business's five pages, kept and built new, the hands on what reshapes them, the |
| 4714 | · UX21 S8b: a business's The books |
| 4766 | · the pictures |
| 4809 | · UX25: a sector's picture's hands |
| 4840 | · UX24: the Sankey drawer's hands |
| 5060 | · the count-up and the sweep |
| 5156 | · the controls (the two dials of the oil reserve) |
| 5415 | TRADE & THE WORLD (KP6, slice B): the six pages and a nation's page behind Partners, kept and built new, the hands on |
| 5577 | THE GOVERNMENT TAB (KP6, slice A): its four pages, kept and built new, the hands on what reshapes them (a page picked, a |
| 5657 | UX20 (H-K2): SECTORS' THE ECONOMY, and the hands that hold the redone Government pages and The economy through a month |
| 5725 | POLICY AND ZONING (KP6, slice C): the hub and every page of the five areas, kept and built new, the hands on what res... |
| 5948 | THE RESEARCH AREA AND CITY HISTORY'S FLAGS (R5, slice B1): the pure helpers the Found page and the History flags are ... |
| 5953 | · the Overview, Funding and the schools' lines (R3b, slice B) |
| 6097 | THE HANDS THE KP6 HARNESS ADDS (KP6, slice D): what Trade counts up, and the width of its charts |
| 6188 | THE CLOCK ON EVERY RAIL SCREEN (KP7, slice D): the window's count of screens rebuilt in place, what the clock does after |
| 6497 | THE RANKINGS TAB (KP7, slice B): the tab as it opens, kept and built new, the hands on what reshapes it (a board, the... |
| 6704 | HOUSEHOLD MONEY (KP7, slice A): People's second page, kept and built new, the hands on what reshapes it (the view, a ... |
| 6823 | THEIR HOMES (HO5): what Household money's section and Lending's two cards of the families say of the city now, read a... |
| 6868 | UX20 (H-A2): PEOPLE'S HEAD, ALARMS AND GROUPS; HOUSEHOLD MONEY'S MATRIX, ITS SWITCH, AND THE BOOKS OF A HOUSEHOLD OR ... |
| 7049 | THE CONSTRUCTION TAB AND THE SPEED'S READING (UP7) |
| 7219 | FB2: THE CAUSAL FIXTURES OF THE REPAIRS (KL1, KS1-UI, BF1-K) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 64 | `KeptBench.WIDTH` | `1456` | The width the page is laid out at: the menu column's in a 1600-pixel window (the study's renders). |
| 90 | `KeptBench.HEADER_WIDTH` | `1600` | The window's width in KeptCheck's pictures: the header is laid out across it. |
| 93 | `KeptBench.RAIL_HEIGHT` | `900` | The window's height: the rail is laid out down it. |
| 100 | `KeptBench.PANEL_HEIGHT` | `900` | The two panels' scenes (UP2, slice 2b): the city panel's 290 wide, the construction panel's 280 (the inbox's list, a third, went with UX23). |
| 767 | `KeptBench.SETTLED_HEIGHT` | `"keptbench.settledHeight"` | The key a scroller keeps the height its content had when the page was last settled, in its properties. |
| 796 | `KeptBench.SETTLE_PASSES` | `10, QUIET_PASSES = 2` | The most layout passes settle() runs, and the quiet ones in a row it takes to stop. |
| 1169 | `KeptBench.PEOPLE_FOLDS` | `List.of("today-who", "today-month", "today-why", "today-homes", "today-work",...` | People's folds, in the page's order. |
| 1639 | `KeptBench.SETS_NAMED` | `Integer.getInteger("keptbench.named", 12)` | The most sources redrawSets names. |
| 2066 | `KeptBench.RENDER_RELEASE_SECONDS` | `60` | REV-FS5: a missing render callback must fail the check rather than wait forever. |
| 3039 | `KeptBench.STOPPED` | `List.of("deposit", "coast", "river", "bridge", "licence", "land", "water")` | The stopped pages' kinds, by the way the model refuses an order. |
| 3369 | `KeptBench.FUNDING_CAP_TITLE` | `"THE HIGHEST YIELD YOU WILL TAKE"` | The title over the funding page's cap chips, as BuildScreen.shortAnswers() writes it. |
| 3504 | `KeptBench.ABSENT` | `"absent"` | What hoverKept() says when the page has no node of the kind asked for. |
| 3724 | `KeptBench.CENTRAL_DIALS` | `CentralBankScreen.DIALS` | The central bank's The dials page (UX22): the policy rate, the target, how strictly, the holdings, the advances, the currency and its reform - central(name, CENTRAL_DIALS) draws it. |
| 5321 | `KeptBench.PRECISE` | `Boolean.getBoolean("keptbench.precise")` | Whether a signature writes a node's place and size to four decimals instead of one (-Dkeptbench.precise=true). |
| 5745 | `KeptBench.TAXES_TOGETHER` | `PolicyScreen.TOGETHER` | The line Taxes keeps open while the together row's card is open under it (PolicyScreen.TOGETHER, TXS1; it replaced the Unlink door's line): policy(...)'s `open`. |
| 6878 | `KeptBench.PEOPLE_GROUPS` | `List.of("POPULATION BY AGE", "THIS MONTH", "MIGRATION", "HOMES AND HOUSEHOLDS...` | People's six groups, each by the title its head carries (PanelPieces.groupHead upper-cases it): the month's is the year's too while the year view is on. |
| 7728 | `KeptBench.WALK_UNIT` | `100, WALK_FIGURE_ROOM = 100` | The money the walks of walkAxisProbe() are made of, and the width a page gives a figure beside the name and the bar. |
| 7731 | `KeptBench.LOOK_PROPERTIES` | `{ "translateX", "translateY", "translateZ", "layoutX", "layoutY", "scaleX", "...` | The names of what bitDifference() compares: a node's look, a region's size beyond it, a node's bounds in its parent. |
| 7886 | `KeptBench.RECURRING_LINES` | `{ "Raised by issuing paper", "Principal repaid", "Interest that was no cash",...` | KS1-Gov: the rows a scope parks are the ones last asked for. |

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
| 606 | `private List<Node> keptHistory` |  |
| 607 | `private Kept.Pool keptHistoryPool` |  |
| 609 | `private Kept.Pool[] keptChipPools` | What a page built new took from the charts the kept page holds: their pools, their chips, and where they sat. |
| 610 | `private List<List<Node>> keptLegend` |  |
| 612 | `private List<List<Node>> keptTopics` | ...and the picker's topics and groups (UX23-C), drawn in the same pool as the chips. |
| 613 | `private javafx.scene.Parent[] chartParents` |  |
| 614 | `private int[] chartAt` |  |
| 828 | `private int graphicMoves` |  |
| 1132 | `private final String name, screen` |  |
| 1133 | `private final java.util.function.Supplier<Kept.Pool> pool` |  |
| 1134 | `private final java.util.function.ToDoubleFunction<Kept.Pool> draw` |  |
| 1135 | `private final Runnable home` |  |
| 1752 | `private List<Node> keptPage` | What the kept page held when a page was built new in its place: its top nodes, and what every box under it held. |
| 1753 | `private java.util.Map<Pane, List<Node>> keptBoxes` |  |
| 1754 | `private Object keptReferenceOwner, keptScreenBody` |  |
| 1755 | `private java.util.Map<String, Node> keptScreenTargets` |  |
| 1828 | `private List<Node> retainedComparisonControl` | An actual temporary page held deliberately by the release guard's negative control. |
| 1895 | `private final WritableImage tiny` |  |
| 1896 | `private final javafx.scene.SnapshotParameters tinyView` |  |
| 4165 | `private ham.citybuildersim.DebtQuote bookedQuote` | What the last booking the bench made quoted and said: the receipt's two inputs. |
| 4166 | `private String bookedSummary, bookedMoney` |  |
| 4167 | `private boolean bookedForeign` |  |
| 4373 | `private final java.util.Map<Pane, int[]> repaintCounts` | A picture owns its counter; observing one must not keep it and its retired page alive. |
| 5177 | `private static Method doCSSPass` |  |
| 5178 | `private static java.lang.reflect.Field scenePulseListener, registeredScenePulseListeners` |  |
| 5324 | `private static boolean preciseNow` | Whether a picture's signature is being written (KeptCheck 64): to four decimals, so that a bar that moved by a hair is told from one that did not. |
| 7542 | `final Kept.Pool pool` |  |
| 7543 | `VBox frame, page` |  |
| 7544 | `Label label` |  |
| 7545 | `Region filler` |  |
| 7546 | `ScrollPane body` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 7891 | **type** `public final class KeptBench` | The game's kept screens on scenes of their own, without a stage, for KeptCheck and KeptTimingCheck. |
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

### THE TWO PANELS (UP2, slice 2b): the city panel and the construction panel (lines 415-601)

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
| 497 | 3 | `public static List<Node> lettersNodes(AlertsBench alerts) throws Exception` | The native Letters page's nodes, walked by the same identity measure as the other kept pages. |
| 502 | 1 | **type** `public record LettersComparison(List<String> kept, List<String> fresh, int[] keptPixels, int[] freshPixels)` | Both readings of the native page; KeptCheck applies its usual signature and pixel laws. |
| 508 | 26 | `public static LettersComparison lettersAgainstNew(AlertsBench alerts) throws Exception` | The actual Letters page against the same screen code drawn with an empty pool in its native frame. |
| 536 | 4 | `public void cityMode(boolean dashboard, boolean needsView)` | The city panel's mode: Dashboard or Summary, and whether the header's chip opened it on NEEDS YOU (which draws Summary). |
| 542 | 4 | `public void section(String key, boolean open)` | One dashboard section opened or folded, as its header's click would. |
| 548 | 4 | `public void sectionsAll(boolean open)` | "Open all" or "close all", as the dashboard's links do. |
| 554 | 7 | `public Node firstHoverInCityPanel()` | The first node of the city panel with a hover look given by code (a summary row), or null. |
| 562 | 11 | `private static Node firstHover(Node n)` |  |
| 575 | 4 | `public ScrollPane cityScroller()` | The city panel's scroller (kept: the same object from one draw to the next). |
| 581 | 3 | `public void forgetChrome()` | Every kept node of the chrome let go, as anotherCity() lets them go: the next draw makes them all new. |
| 586 | 3 | `public Node headerChild(int i)` | The header's i-th child (the clock, the money block, the row of tiles, the rating and inbox). |
| 591 | 3 | `public Node railChild(int i)` | The rail's i-th child (a destination's button, or the gap, the minimap, Menu). |
| 596 | 5 | `public static void hover(Node n, boolean on) throws ReflectiveOperationException` | The pointer put over a node, or taken off it, as the scene's own mouse handling does (Node.setHover). |

### CITY HISTORY (KP1): the page kept and built new, and the hands on its choices (lines 602-857)

| line | len | member | says |
|---:|---:|---|---|
| 621 | 4 | `private void historyStage()` | City History's stage: the screen's name (its scroller is filed under it), the first-visit preset (showHistoryMenu() hands it over, and the bench draws the page itself), the window's scroller the page's height reads, a... |
| 627 | 7 | `private void historyEnsure()` | ...without naming the screen on show: the real show methods name it themselves, and arriving is not being there. |
| 636 | 8 | `private void ensureWindow()` | The window a page reads: the stand-in scroller its height follows, and the stack a full screen goes in. |
| 646 | 6 | `public double drawHistoryKept()` | City History drawn kept from its pool (the first draw makes every node): the draw's own milliseconds. |
| 654 | 3 | `public int[] historyCounts()` | The nodes the last kept draw of City History made new and handed back: {made, kept}. |
| 659 | 3 | `public List<Node> historyTop()` | The page's top nodes (the frame and its scroller), kept or not: the same objects from one kept draw to the next. |
| 664 | 5 | `public List<Node> historyCharts()` | The charts the page holds, for scene and parent checks: the big chart alone (the two pinned ones went with UX23's page). |
| 676 | 38 | `public double[] showFreshHistory() throws Exception` | City History built new in place of the kept page - its pool and the big chart's chips' pool swapped for empty ones, so every node is made again, as every redraw was before KP1 - and laid out: {its draw ms, CSS ms, lay... |
| 716 | 29 | `public void restoreKeptHistory() throws Exception` | The kept page back in the column with its pool, the charts back in the boxes that held them, and laid out. |
| 749 | 16 | `public void settle() throws Exception` | Repeat layout until quiet, including a scroller whose changed content invalidated its bars. |
| 769 | 7 | `private List<ScrollPane> scrollersOnPage()` |  |
| 777 | 17 | `private void settlePasses() throws Exception` |  |
| 799 | 3 | `public String spoilHistory()` | One figure on City History made wrong: the first label whose words hold a digit gets a "9" in front (see spoil()). |
| 806 | 3 | `public void finishPageAnimations()` | Finish page animations and their handlers before layout, as a real pulse does on a window. |
| 810 | 8 | `private static void finishOne(Node n)` |  |
| 820 | 7 | `private static void each(Node n, java.util.function.Consumer<Node> f)` | `f` on a node and everything under it, through the scroller's content and a label's graphic too. |
| 831 | 10 | `public int watchGraphics()` | Every graphic of a label on the page now watched for entering or leaving the scene: how many are watched. |
| 843 | 5 | `public int graphicMoves()` | How many times a watched graphic left or entered the scene since this was last asked. |
| 850 | 7 | `private<T extends Node> T first(Class<T> type)` | The first node of this class under the page, or null. |

### the hands on what reshapes the page (lines 858-1018)

| line | len | member | says |
|---:|---:|---|---|
| 861 | 4 | `public void historyPick(String key, boolean on)` | A line ticked or unticked, as its chip would (the next draw shows it). |
| 867 | 5 | `public void historyPickOnly(String...keys)` | Exactly these lines drawn, none hidden (what "clear all" and a preset leave). |
| 874 | 3 | `public static int historyPresets()` | How many presets there are. |
| 879 | 3 | `public void historyPreset(int i)` | The i-th preset pressed, as its chip would (the lines it names, none hidden). |
| 884 | 3 | `public String historyGroupOf(String key)` | The picker's group (by name) a line is in. |
| 889 | 4 | `public void historyGroup(String group, boolean open)` | A group of the big chart's picker opened or closed, as its heading would (the chart's setup keeps it; the next draw shows it; UX23-C). |
| 895 | 4 | `public void historyFold(String key, boolean open)` | A fold of the page opened or closed ("hard times", "goods"), as its toggle would. |
| 901 | 4 | `public String historyLog(boolean on)` | The big chart on a log scale or off, as the chip would; why it cannot be drawn, or null when it can. |
| 907 | 3 | `public void historyLayers(boolean on)` | Real GDP's layers on or off, as the chip would. |
| 912 | 7 | `public boolean historyLegendClick(int i)` | The legend chip i of the big chart clicked, as the pointer would (it hides or shows the line); false when it has none. |
| 921 | 6 | `public void historyPicker(boolean open, String typed)` | The big chart's picker opened or closed, as "+ a series" would, and its search box typed into (UX23-C). |
| 929 | 4 | `public boolean historyPickerShown()` | Whether the big chart's picker is drawn open (UX23-C). |
| 935 | 4 | `public String historyPickerTyped()` | What the big chart's picker's search box says (UX23-C). |
| 941 | 4 | `public List<Node> historyPickerNodes()` | The open picker's nodes: its box, topics, groups and rows (UX23-C). |
| 947 | 4 | `public int historyChartMade()` | How many nodes the big chart's own pool (its legend and picker) made at its last draw (UX23-C). |
| 953 | 4 | `public List<String> historyPickerRows()` | The series the open picker shows a row for (UX23-C). |
| 959 | 4 | `public List<Node> historyLegend()` | The big chart's legend chips, as they are now. |
| 965 | 3 | `public static Object tooltipOf(Node n)` | The tooltip installed on a node (the object, to see it is the same one from month to month), or null. |
| 970 | 4 | `public List<Node> historyRanges()` | The big chart's range buttons, as they are now. |
| 976 | 3 | `public int historyHidden()` | How many lines the legend has switched off. |
| 981 | 3 | `public void historyWindow(double from, double to)` | The chart's window moved to these months, as a drag or an episode's row would. |
| 986 | 3 | `public void historyRange(int months)` | The chart's window on one of its ranges (a number of months, as ChartModel.RANGES gives them, or ChartModel.ALL), as a range button would. |
| 991 | 3 | `public int[] historyWindow()` | The window as it is: {first month shown, last month shown}. |
| 996 | 4 | `public int[] historyBounds()` | The history's ends: {first month, last month}. |
| 1002 | 6 | `public double[] historyEpisodeSpan()` | The first named episode's span with a year either side, as moveChartTo(episode) would put the window, or null when the city has none. |
| 1010 | 3 | `public void historyFull(boolean on)` | The chart's full screen on or off, as its button would (the page is drawn by the caller). |
| 1015 | 3 | `public void historyBook(String said)` | The year book's card shown (with this said) or put away (null), without writing a book. |

### the pointer on the big chart (lines 1019-1047)

| line | len | member | says |
|---:|---:|---|---|
| 1022 | 7 | `public boolean historyHoverPlot()` | The pointer moved over the big chart's plot, as the toolkit would: a MOUSE_MOVED fired on the canvas; whether the chart now shows its crosshair. |
| 1031 | 4 | `public boolean historyHovering()` | Whether the big chart shows its crosshair. |
| 1036 | 4 | `private static void fireMouse(Node target, javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double y, java...` |  |
| 1041 | 6 | `private static javafx.scene.input.MouseEvent mouse(javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double...` |  |

### the real show methods, for what the clock decides (the count-up) (lines 1048-1122)

| line | len | member | says |
|---:|---:|---|---|
| 1051 | 3 | `public static double[] speedLadder()` | The speed ladder, as the clock steps along it. |
| 1056 | 3 | `public static double countUpTop()` | The fastest speed a figure still counts up at. |
| 1061 | 3 | `public void showPeople()` | People shown, as the rail's tab or a month landing shows it: the real show method (the chrome, then the page kept). |
| 1066 | 4 | `public void showHistory()` | City History shown, as the rail's tab or a month landing shows it. |
| 1072 | 3 | `public void forgetPeople()` | People forgotten, as another city opened would leave it: nothing kept, nothing just landed. |
| 1077 | 3 | `public void forgetHistory()` | City History forgotten, as another city opened would leave it. |
| 1082 | 4 | `public javafx.animation.Animation peopleCount()` | The count-up last started on LIVING HERE's figure on People, or null. |
| 1088 | 4 | `public javafx.animation.Animation readingCount()` | The count-up last started on the figure of the line's card on City History (the first card: its range bar's), or null. |
| 1094 | 6 | `private Label readingFigure()` | The figure of the first line's card on City History: the first child of the card's figures row, found by the card's range bar. |
| 1101 | 9 | `private Label livingHere()` |  |
| 1112 | 4 | `public boolean headcountMoved()` | Whether last month's headcount differs from this month's, as LIVING HERE's count-up reads them (it counts nothing from the same figure). |
| 1118 | 4 | `public String[] readingFigures(String key)` | The figure of the first line's card on the page now, and the figure the model gives that line now: they differ when a month has landed that the page has not drawn. |

### INFRASTRUCTURE, SERVICES AND THE LAND OFFICE (KP2): the three pages kept and built new, (lines 1123-2188)

| line | len | member | says |
|---:|---:|---|---|
| 1131 | 20 | **type** `public final class Page` | A screen, its retained pool, its drawing code and the hand that opens its home. |
| 1137 | 8 | `private Page(String name, String screen, java.util.function.Supplier<Kept.Pool> pool, java.util.function.ToDoubleFunction<Kept....` _(in KeptBench.Page)_ |  |
| 1147 | 3 | `public String name()` _(in KeptBench.Page)_ | What the harness's lines call the page. |
| 1153 | 5 | `private double timed(Kept.Pool pool, Runnable page)` | The draw's own milliseconds, for a page's code run as a kept draw from this pool. |
| 1160 | 7 | `public Page people(String name)` | People, under a name of the harness's own (the tab KeptCheck's first sections draw by drawKept(); a Page of it for the panel, UX9). |
| 1172 | 3 | `public void peopleFold(String name, boolean open)` | One of People's folds opened or closed, as a click on its toggle would. |
| 1177 | 3 | `public static List<String> infraPages()` | Infrastructure's pages, in the strip's order. |
| 1182 | 12 | `public Page infrastructure()` | Infrastructure's tab: the page `infraPage` (and on Freight `freightDivision`) names, over its fold state. |
| 1196 | 12 | `public Page infrastructureAt(String mode)` | Infrastructure's tab opened on one of its four modes (UX21 S8a): as infrastructure(), but its home is `mode` ("Roads", "Transit", "Freight" or "Ports"). |
| 1210 | 13 | `public Page services()` | Services' tab: the sub-page `serviceArea` and `servicePage` name, over its fold state. |
| 1225 | 15 | `public Page land()` | The land office: its side and place, the best-N count and its fold as the screen has them; the map is the screen's own. |
| 1245 | 16 | `public Page landZoning(String page)` | The land office's Zoning tab at a page (UX21 S7a): null for the ground, or a zone's ("zone:Agriculture"). |
| 1263 | 12 | `public Page landFunding(List<Integer> ids)` | The land office with these plots' funding unfolded, as showLandFunding() states it (Game.landNeedsFunding() holds for them): in their row for one plot, under THE BEST OFFERS for several. |
| 1277 | 12 | `public Page landFellShort(String paper, int bought, int asked)` | The land office with a buy that fell short said, as showFellShort() states it: `bought` of `asked` plots, the loan `paper` taken (null: the vault's dollars), as the red line under THE BEST OFFERS. |
| 1291 | 16 | `public Page landZoning(String name, String page)` | landZoning(page) under a name of the harness's own (UX21 S8a): the ground and a zone's page are two pages of the one tab, and the harness's lines say which. |
| 1312 | 8 | `public Page landZoningHeld(String name, String page)` | landZoning(name, page) whose home leaves the Zoning tab on its page, the picker folded, nothing staged (UX23): a dial held there is drawn after the home by the office's own show method, and landZoning's home forgets t... |
| 1326 | 17 | `public Page landZoningTab()` | The land office's Zoning tab on whatever page it stands at (UX21 S8a): landZoning(page) draws the page it was made for, so a choice cannot move it; this one's draw leaves the page to the hands (landZoningOpen, landZon... |
| 1345 | 4 | `public void landZoningOpen(String page)` | The Zoning tab put on a page, as its door would (null: the ground; a zone's, "zone:Agriculture"), a proposal about another page dropped; the next draw shows it. |
| 1351 | 3 | `public void landBuyTab()` | The office on its Buy ground tab again, as the tab chip would leave it (the Zoning tab's page and lines stay as they are); the next draw shows it. |
| 1356 | 3 | `public void landZoningLine(String key, boolean open)` | A line of the Zoning tab (its sector picker, "zoning:pick") unfolded or folded, as a click on it would. |
| 1361 | 3 | `public void landTermOpen(String way)` | The funding dropdown of one way ("bond" or "bill") unfolded on the office's funding, or none (null): the term a row's card is quoting. |
| 1366 | 13 | `public boolean landTermUnfolded(String way)` | Whether that way's term chooser lies unfolded on the page last drawn: its chip reads "▴" and a chip for each of its terms is under it (REV-CUR1 delta 4, 7). |
| 1381 | 7 | `public double drawKept(Page p)` | A page drawn kept from its screen's own pool (an arrival from another screen forgets it first, as keepMenu does): the draw's own milliseconds. |
| 1390 | 3 | `public void home(Page p)` | A page back on the page it opens on, nothing kept: the next draw makes every node. |
| 1401 | 1 | **type** `public record Sets(int count, int ignored, List<String> first)` | What one kept draw set on the nodes it handed back (KP2b/KP2c): style, text, graphic, padding, preferred size, disabling, constraints, and size/margin layout requests, including requests made by an equal raw JavaFX se... |
| 1413 | 3 | `public Sets redrawSets(Page p, java.util.Set<String> unmended)` | One more kept draw of a page, the city unchanged (no month between), with a listener on every node of the page before it: on its style; on a label's or a text's words and a label's graphic; on a region's padding and p... |
| 1421 | 51 | `public static Sets redrawSets(Node root, Runnable draw, java.util.Set<String> unmended)` | ...the same for any root and any draw (UP7): the listeners go on `root` and everything under it (a label, a box and its children), `draw` runs - a screen's refresh, the header's, the speed's repaint - and they come off. |
| 1474 | 3 | `public Sets redrawSets(Page p)` | ...with nothing unmended. |
| 1479 | 40 | `public boolean[] drawEndState() throws Exception` | KP2c's draw-end fixture: equal constraints and a greyed button stay put; omissions reset once. |
| 1521 | 14 | `public boolean foreignVitalsCell()` | A non-limitCell maker reapplies its own style before vitalsBar on each draw (KP2b's review). |
| 1537 | 40 | `public boolean[] keptPageInteractions() throws Exception` | Real pages twice kept: retold pictures and controls must give their own optional state each draw. |
| 1578 | 4 | `private static boolean rowsHandlers(Node n)` |  |
| 1584 | 18 | `public int[] sizeAndMarginSets() throws Exception` | Equal raw JavaFX setters cause layout, and the same redraw through the screens' helpers does not. |
| 1604 | 9 | `public int comparisonRoots()` | Saved comparison roots must end with the restore; they otherwise hold whole retired pages. |
| 1615 | 5 | `public java.lang.ref.WeakReference<Pane> retiredPicture()` | An unattached picture counted by the bench: only the diagnostic map could keep it alive. |
| 1622 | 9 | `public java.lang.ref.WeakReference<Node> retiredChrome() throws Exception` | A rendered temporary header child retired by restore: a no-stage scene must drain its dirty list too. |
| 1633 | 4 | `public static void releaseElsewhere(Node n)` | A physical release caught by the scene while a disabled slider cannot hear its own handler. |
| 1641 | 11 | `private static void watchSets(Node n, String what, javafx.beans.value.ObservableValue<?> property, int[] count, java.util.Map<S...` |  |
| 1653 | 7 | `private static void watchList(Node n, String what, javafx.collections.ObservableList<?> list, int[] count, java.util.Map<String...` |  |
| 1661 | 12 | `private static void heardSet(Node n, String what, Object was, Object now, int[] count, java.util.Map<String, Object[]> sources,...` |  |
| 1678 | 12 | `private static String[] whereSet()` | Where the write that is being counted comes from: {the two nearest lines of the game's own code on the stack that are not the bench's, "Pieces.java:132 < Kept.java:61"; the file of the nearest that is not Kept's, the ... |
| 1692 | 12 | `private static String differ(Object was, Object now)` | What changed between two values, as the report writes it: from where they part, each cut. |
| 1706 | 7 | `private static String describeSet(Node n)` | A node as the report of redrawSets names it: its class, its words (cut) and its first style class. |
| 1720 | 19 | `public List<List<String>> berthRowGoesToNone() throws Exception` | A berth kind's row, as the Ports page draws it (SectorScreen.berthRow in the scope berthScope() names), drawn kept with two berths standing and then with none, and the same row built new with none (KP2b): the signatur... |
| 1741 | 4 | `public int[] counts(Page p)` | The nodes the last kept draw of the page made new and handed back: {made, kept}. |
| 1747 | 3 | `public List<Node> pageTop()` | The page's top nodes, kept or not: the same objects from one kept draw to the next. |
| 1759 | 18 | `private void screenReferences(Object owner, boolean save) throws ReflectiveOperationException` | FS5: Bank and Government fresh draws overwrite their body/target owners. |
| 1782 | 21 | `public double[] showFresh(Page p) throws Exception` | Draw with an empty pool, saving the kept boxes and proven screen owners for exact restore. |
| 1805 | 18 | `public void restoreKeptPage() throws Exception` | The kept page and its captured owners back, without a redraw that could heal a faulty kept value. |
| 1824 | 2 | **type** `public record ReleasedComparison(List<java.lang.ref.WeakReference<Node>> fresh, boolean signature, boolean ...` |  |
| 1831 | 4 | `public void clearComparisonReleaseControl()` | Drop only the negative control's deliberately retained roots. |
| 1837 | 3 | `public ReleasedComparison retiredGovernmentComparisons() throws Exception` | Eight comparisons of an already active Government page; the last deliberately aborts after making its fresh graph. |
| 1842 | 4 | `public ReleasedComparison retiredGovernmentComparisons(boolean retain) throws Exception` | The same release fixture, optionally retaining its first actual fresh page as a leak control. |
| 1848 | 4 | `public ReleasedComparison retiredBankComparisons(boolean retain) throws Exception` | The same ordinary/aborted/leaked-page fixture for the Bank's proven body and target owners. |
| 1853 | 41 | `private ReleasedComparison retiredComparisons(Page page, boolean retain) throws Exception` |  |
| 1901 | 3 | `public void release()` | KP5: one-pixel snapshots drain dirty-node lists on scenes that have no window to pulse them. |
| 1905 | 4 | `private void release(Scene...scenes)` |  |
| 1915 | 3 | `public long[] canvasTargets()` | FS5/GB5: {canvases, targets, heap targets, heap bytes} reachable from the UI and its scenes. |
| 1920 | 5 | `public java.util.Set<Object> canvasTargetIdentities()` | Actual live Canvas textures: the cache purge must preserve these exact objects. |
| 1926 | 41 | `private List<Node> retainedNodes()` |  |
| 1969 | 3 | `public java.util.Set<Object> bitmapCaches() throws ReflectiveOperationException` | Reconstructible bitmap caches on the exact retained node graph, including skin viewport children. |
| 1973 | 13 | `private static java.util.Set<Object> bitmapCaches(List<Node> nodes) throws ReflectiveOperationException` |  |
| 1987 | 47 | `private long[] canvasTargetsProbe(java.util.Set<Object> identities)` |  |
| 2036 | 8 | `public static String renderer()` | The renderer Prism draws with (its pipeline's class: SWPipeline in software, D3DPipeline on Direct3D, ES2Pipeline), or why it could not be asked. |
| 2051 | 3 | `public static int[] releaseIdleEffectImages() throws Exception` | FS5: release only reusable, unlocked Decora images before weighing live UI ownership. |
| 2056 | 3 | `public static int[] invalidateBitmapImages(java.util.Set<Object> caches) throws Exception` | Release only reconstructible node bitmaps, leaving their nodes, cached flags and Canvas drawing buffers intact. |
| 2061 | 3 | `public static int[] releaseRendererImages(java.util.Set<Object> caches) throws Exception` | Normalize reconstructible node bitmaps and idle pool images before the fixed object budget. |
| 2068 | 56 | `private static int[] releaseRendererImages(java.util.Set<Object> caches, boolean pruneIdle) throws Exception` |  |
| 2126 | 4 | **type** `public record FixtureLifecycle(java.lang.ref.WeakReference<KeptBench> bench, java.lang.ref.WeakReference<?>...` | The actual fixture UI remains usable after its bench ends, then must release when its owner drops. |
| 2128 | 1 | `public void drop()` _(in KeptBench.FixtureLifecycle)_ |  |
| 2131 | 12 | `public static FixtureLifecycle retiredRendererFixture() throws Exception` |  |
| 2145 | 6 | **type** `public record BitmapPicture(javafx.scene.layout.StackPane root, ScrollPane pane, Label label)` | A real skin viewport's reconstructible bitmap, containing a non-reconstructible Canvas drawing. |
| 2146 | 1 | `public int[] pixels() throws Exception` _(in KeptBench.BitmapPicture)_ |  |
| 2147 | 1 | `public Node viewport()` _(in KeptBench.BitmapPicture)_ |  |
| 2148 | 1 | `public java.util.Set<Object> caches() throws ReflectiveOperationException` _(in KeptBench.BitmapPicture)_ |  |
| 2149 | 1 | `public void state(String text)` _(in KeptBench.BitmapPicture)_ |  |
| 2153 | 15 | `public BitmapPicture bitmapCachePicture() throws Exception` | ScrollPaneSkin itself enables the viewport bitmap cache; no production cache flag is changed. |
| 2170 | 7 | `private static void boxesOf(Node n, java.util.Map<Pane, List<Node>> out)` | Every box (Pane) under a node and the children it holds now. |
| 2179 | 3 | `public String spoilPage()` | One figure on the page made wrong (see spoil()). |
| 2184 | 4 | `private static void fold(java.util.Set<String> open, String key, boolean on)` | A fold's key put in a set or taken out of it. |

### the hands on what reshapes the pages (lines 2189-2230)

| line | len | member | says |
|---:|---:|---|---|
| 2192 | 4 | `public void infraOpen(String page, String division)` | Infrastructure on one of its pages (and on Freight, a division), as its strip would (the show method normalises the two; the draw does not). |
| 2198 | 3 | `public void infraFold(String name, boolean open)` | One of Infrastructure's folds ("roads", "transit", "railway", "freight") opened or closed. |
| 2203 | 7 | `public static List<String[]> servicesPages()` | Every sub-page of Services as {system, page}, in the strips' order. |
| 2212 | 4 | `public void servicesOpen(String area, String page)` | Services on one sub-page, as the two strips would. |
| 2218 | 7 | `public boolean servicesFoldStands(String key)` | Whether the page has what this fold lays out: the ladder's table where a stage has a seat, the prisons' statement where one stands (UX9: else the page is one line); the rest always. |
| 2227 | 3 | `public void servicesFold(String key, boolean open)` | One of Services' folds ("health:sick", "safety:police"...) opened or closed. |

### UX20 (H-K1): Services' tabs, the parts of a page, its folds' toggles and After school's switch (lines 2231-2436)

| line | len | member | says |
|---:|---:|---|---|
| 2234 | 3 | `public static String servicesBooks()` | The page every system's books sheet is (Services' "Books"), a page no tab lists: the door "The books, wide" opens it. |
| 2242 | 1 | **type** `public record Tab(String area, Node chip, Label name, Label figure, Node dot, String words, boolean dotShow...` | One of Services' four system tabs as the page drew it: its chip, its name, its worst figure and its dot, with what the model says the figure and the dot are now (ServicesScreen.areaWorstFigure() over CityNeeds.measure... |
| 2245 | 20 | `public List<Tab> servicesTabs()` | The tabs of the strip the page has drawn, one per system in the strip's order; a tab the page does not show is left out. |
| 2267 | 7 | `public ScrollPane servicesScroller()` | The scroller of the Services page as drawn (the outermost one in the page), or null when there is none. |
| 2281 | 20 | `public java.util.Map<String, Node> servicesParts()` | The page's parts by name, in the page's order: each child of the page's box (what the scroller holds, under its padding), named by its class and the first words on it with no figure in them (a group's title, a card's ... |
| 2303 | 7 | `public List<Labeled> foldToggles()` | Every fold's toggle on the page (the line a click opens or closes), in the page's order. |
| 2312 | 3 | `public static boolean foldOpen(Labeled toggle)` | Whether a fold's toggle says it is open. |
| 2317 | 3 | `public List<javafx.scene.control.Button> afterSchoolSwitch()` | The two chips of After school's switch of the adult's working life (Young adults, Established adults), as the page draws them. |
| 2322 | 9 | `public void afterSchoolStage(ham.citybuildersim.AdultStage stage)` | After school's switch put on a stage as a click on its chip would (the screen's field; the next draw shows it). |
| 2333 | 9 | `public ham.citybuildersim.AdultStage afterSchoolStage()` | The stage After school's switch is on, as the screen holds it. |
| 2344 | 4 | `public void landSide(int side)` | The land office's side (0 north to 3 west) picked, as its chip or the map would: no place on it yet. |
| 2350 | 3 | `public void landPlace(int place)` | The offer at a place (0 to 5) on the side shown picked, as its row would. |
| 2355 | 3 | `public int landSide()` | The side the office shows. |
| 2360 | 3 | `public void landCount(int n)` | How many offers "Buy the best N" is set to buy (the draw holds it inside what is listed). |
| 2365 | 3 | `public void landDetails(boolean open)` | The office's "details" fold opened or closed. |
| 2370 | 3 | `public void landPay(boolean fromVault)` | How the office pays: from the vault (true) or by converting cash (false), as its toggle sets it. |
| 2375 | 3 | `public boolean landPaidFromVault()` | Whether the office pays from the vault. |
| 2380 | 3 | `public int landListed()` | How many offers are listed. |
| 2385 | 8 | `public List<Integer> landFundingIds()` | The first count of the best offers the city cannot pay for as it stands, or null when none needs funding or none has dry ground. |
| 2395 | 6 | `public String landBuy()` | The best offer bought through the model, as its row's Buy would (the receipt shows until the month turns); why not, or null when it was. |
| 2406 | 9 | `public int landBuyUntilShort(int limit)` | Offers bought, the best first through the model (Game.buyLandParcels(), as a row's Buy), until the city cannot pay for the best one as it stands, so that the funding page exists: how many it took, or -1 when the limit... |
| 2417 | 3 | `public int landWaiting()` | How many sectors wait on ground (the office's waiting card lists them). |
| 2422 | 4 | `public boolean landReceipt()` | Whether the land office holds a receipt now. |
| 2428 | 3 | `public boolean landOreEmpty()` | Whether the city owns no ore and no oil: the office draws one line, "Ore and oil: none owned", where it would draw the Ore card (UX9). |
| 2433 | 3 | `public boolean landLandmasses()` | Whether the city owns ground on a second landmass, so that the office lists its ground by landmass (a table kept since KP4: SectorScreen.oilTable, whose rows are scopes). |

### the controls (the rule: a control keeps the player's hand) (lines 2437-2597)

| line | len | member | says |
|---:|---:|---|---|
| 2440 | 4 | `public void showInfrastructure()` | Infrastructure shown, as the rail's tab or a month landing shows it: the real show method (the chrome, then the page kept). |
| 2446 | 3 | `public javafx.scene.control.Slider slider()` | The first slider on the page - Transit's fare - or null. |
| 2451 | 3 | `public static boolean held(Node n)` | Whether the player holds a node (Kept.held). |
| 2456 | 4 | `public static Label readingOf(javafx.scene.control.Slider s)` | The reading beside a slider, as the latest draw made it (the label the slider's listener writes). |
| 2462 | 4 | `public static double shownBy(javafx.scene.control.Slider s)` | What the dial's ladder says its thumb shows, as the latest draw built it (Ladder.shown()). |
| 2468 | 3 | `public static void press(Node n)` | A primary press on a node, as the pointer's. |
| 2473 | 3 | `public static void release(Node n)` | ...and the release (the node's own release handler runs: for the fare dial, it stages the thumb and redraws the screen). |
| 2478 | 3 | `public double stagedFare()` | The staged fare, or NaN when none is. |
| 2483 | 3 | `public void unstageFare()` | The fare put back as it is, as the card's "Leave it as it is" does (it drops the proposal). |
| 2488 | 3 | `public void stageFare(double value)` | The fare staged at a value, as a release on the dial stages it. |
| 2496 | 7 | `private javafx.scene.control.TextField filter()` | The filter box of City History as it is now, or null when the page has none: the page's first text field outside its charts (since UX23-C the big chart has boxes of its own, From, To and its picker's search). |
| 2505 | 4 | `private static boolean inChart(Node n)` | Whether a node stands inside a TimeChart (UX23-C). |
| 2515 | 17 | `public String historyFromFocus(String text) throws ReflectiveOperationException` | The big chart's From box given the focus and then, unless `text` is null, words typed into it, as the player would (UX23-C): the focus by requestFocus, or by reflection where the scene has no window. |
| 2534 | 4 | `public Object[] historyFromState()` | The big chart's From box: the node, its text and whether it has the focus (UX23-C). |
| 2540 | 7 | `public void historyFromBlur() throws ReflectiveOperationException` | The From box left, its focus taken off with whatever it holds, as the player leaves it (UX23-C). |
| 2549 | 4 | `public String historyFromShown()` | The big chart's window's first month as its From box writes it, and whether the window is on its range (UX23-C). |
| 2554 | 4 | `public boolean historyWindowOnRange()` |  |
| 2560 | 3 | `public int historyRangeOn()` | The range the big chart's window was last put on, in months (UX23-C; historyRange() puts it on one). |
| 2568 | 4 | `private javafx.scene.control.TextField search()` | The box the player types in on City History, which since UX23 is the big chart's picker's search field (the page's own filter box went): null where the page has no chart. |
| 2578 | 3 | `public String historyFilterFocus(String text) throws ReflectiveOperationException` | Words typed into City History's picker search and the box given the focus: how it got it - "requestFocus" when the scene took it, "setFocused by reflection" when this scene has no window to give it (a scene with no st... |
| 2583 | 4 | `public void historyFilterBlur() throws ReflectiveOperationException` | The focus taken off City History's picker search, as another click would. |
| 2589 | 3 | `public Object[] historyFilterState()` | City History's picker search: the node, its text, its caret and whether it has the focus. |
| 2594 | 3 | `public String historyFilterSet(String text)` | Kept.text on City History's picker search: the text it holds after. |

### BUILD AND THE CONSTRUCTION PAGE (KP3): the Build screen's pages and the construction page, kept and built new, (lines 2598-2863)

| line | len | member | says |
|---:|---:|---|---|
| 2604 | 6 | `public static List<String> buildPages()` | The pages the Build tab has: the Overview, then the categories in the strip's order. |
| 2612 | 4 | `public static boolean buildIsCity(String name)` | Whether a Build page is one of the city's five (rings, and a card on each), else the Overview or a market category. |
| 2618 | 5 | `public static List<String> buildRings(String category)` | The rings a city category has, by their labels in the page's order (none for the Overview and the market's). |
| 2632 | 3 | `public Page build(String name, String start, java.util.Map<String, Long> orders)` | The Build screen as BuildScreen has it: whichever page `buildCategory` names, the Overview or a category, set up as its show method sets it up and drawn by its draw; a page other than the one the pool last drew is the... |
| 2637 | 19 | `public Page build(String name, String start, java.util.Map<String, Long> orders, java.util.Set<String> pins)` | ...with the details of these buildings opened, the first of them picked. |
| 2658 | 3 | `public void buildOpen(String name)` | The Build screen on a page, as a tile or the strip's chip opens it (the next draw is the arrival). |
| 2663 | 3 | `public String buildPage()` | The page the Build screen is on. |
| 2668 | 3 | `public void buildRing(String category, int i)` | The ring at a place on a city category picked, as its card's click does (the click then draws the page again). |
| 2673 | 3 | `public void buildAuto(boolean on)` | Automatic building turned on or off through the model, as its switch does. |
| 2678 | 3 | `public boolean buildAuto()` | Whether automatic building is on. |
| 2683 | 5 | `public List<String> buildCardNames()` | The names of the buildings with a card on the page as the last draw laid it, in the page's order (the keyboard's list). |
| 2690 | 7 | `private List<Region> tileNodes()` | The buildings' tiles on the page now - the catalogue's rows in its wide form - in the order the page laid them out (BuildPanel.TILE). |
| 2699 | 7 | `private static<T extends Node> T find(Node root, Class<T> type, java.util.function.Predicate<T> test)` | The first node of a class under a root that passes a test, or null. |
| 2708 | 5 | `public List<String> buildTileNames()` | The buildings with a tile on the page, in the order it lays them out. |
| 2715 | 3 | `public boolean buildShowsNew(BuildingsTemplate t)` | Whether the Build screen shows NEW on a template's tile now (R5): its one rule, which the tile, the category's dot and the strip all ask. |
| 2720 | 3 | `public static boolean buildShowsNew(boolean modelNew, Integer firstDrawn, int month)` | The rule alone (R5): NEW while the model says so and the card was not first drawn in an earlier month than `month`. |
| 2725 | 3 | `public Integer buildNewSeen(BuildingsTemplate t)` | The month a template's card was first drawn in while it was NEW (R5), or null for one the screen has not drawn. |
| 2730 | 3 | `public List<BuildingsTemplate> buildShownNew()` | The templates that show NEW on the Build screen now (R5), in the templates' order. |
| 2735 | 7 | `public int buildNewChips()` | How many NEW marks the Build page shows (R5): the tiles that say NEW in their corners, and the card picked. |
| 2744 | 4 | `public String buildNewStrip()` | The words of the strip under the Build page's head that says what is new on the page (R5), or null when there is none. |
| 2750 | 7 | `public int buildNewStrips()` | How many of those strips the page has (UX7). |
| 2759 | 10 | `public List<String> buildNewDots()` | The category buttons at the Build page's head that carry the discovery's dot (R5), ringed so that it is told from a need's, by their names. |
| 2771 | 8 | `public int buildNewEdges()` | How many tiles on the Build page have the discovery's violet for their square's edge (R5). |
| 2781 | 4 | `public boolean buildPick(int tile)` | A building's tile picked, as its click does (the click then draws the page again). |
| 2787 | 4 | `public boolean buildPick(String building)` | ...or by its name, wherever it is on the screen; none for null. |
| 2793 | 3 | `public String buildPicked()` | The building picked, whose card is at the page's foot; null for none. |
| 2798 | 8 | `public boolean buildClick(String building)` | A click on a tile, as the pointer's, which draws the page again. |
| 2808 | 3 | `public javafx.scene.control.TextField buildField()` | The count's field on the card at the page's foot; null with no card there. |
| 2813 | 6 | `public boolean buildType(String words)` | A count typed in the foot's field, with its actual repricing and order-bar refill. |
| 2821 | 7 | `public boolean buildArrow(boolean up)` | The arrow up or down in the foot's count, as the player's key. |
| 2830 | 6 | `public String buildMark(int tile)` | The "×n" in a tile's corner, as the page shows it now; null with none dialled. |
| 2838 | 4 | `public void buildShow(String filter, boolean mine)` | The filters as the player sets them (the press then draws the page again): by the filter's name, and whether the city's own alone. |
| 2844 | 3 | `public void buildSort(String by)` | The sort, as the player sets it, by its name. |
| 2849 | 4 | `public void buildFold(boolean all)` | Every family folded, or none. |
| 2855 | 3 | `public static List<String> buildFilters()` | What the filter may be. |
| 2860 | 3 | `public static List<String> buildSorts()` | ...and the sort. |

### pressed, as the player's pointer and keys do (UX7) (lines 2864-3408)

| line | len | member | says |
|---:|---:|---|---|
| 2867 | 3 | `public boolean buildPressFamily(String name)` | A family's header clicked, by its name: folds or unfolds it. |
| 2872 | 4 | `public boolean buildFamilySays(String name, String words)` | Whether a family's header says words, in a label of its own. |
| 2878 | 3 | `public boolean buildPress(String words)` | A filter clicked - "All", "Needed now", "Can staff", "The city's own" - or a column's head of the catalogue, by the words it starts with. |
| 2882 | 5 | `private static boolean clicked(Node n)` |  |
| 2889 | 1 | `public boolean buildEnter()` | Enter on the page (UserInterface's key filter): whether there was anything to build. |
| 2892 | 1 | `public boolean buildBackspace()` | ...and Backspace: whether anything was cleared. |
| 2895 | 4 | `public boolean buildHint()` | Whether the keys' caption is on the page. |
| 2901 | 7 | `public List<String> buildPresses()` | What the page's buttons say, each Build among them: the card's and the order bar's. |
| 2910 | 1 | `public void buildOpenOn(String category, int i)` | A ring opened from another screen's door (BuildScreen.openOn()), by its place on a city category. |
| 2913 | 3 | `public long buildOrdered(String building)` | The count a building has dialled up on its card. |
| 2918 | 3 | `public boolean buildBarShows(String words)` | Whether the page shows a label with exactly these words (the order bar's line of the order, "3 × Walk-in Clinic"). |
| 2923 | 4 | `public void buildDetails(String building, boolean open)` | A building's details opened under its card, or put away, as the card's (i) does (the click then draws the page again). |
| 2929 | 6 | `public boolean buildInfo()` | A click on the card's (i), as the pointer's, which draws the page again. |
| 2937 | 3 | `public int buildBarFills()` | How many times the order bar has been filled since the screen was made (BuildScreen.barFills). |
| 2947 | 1 | **type** `public record BuildOrder(BuildingsTemplate template, Runnable reprice, Node button, javafx.scene.control.Te...` | The order on the Build page's card as the last draw laid it (QN1, NewUnitCheck 7; UX7: the card of the building picked, at the page's foot): the building it orders, its reprice, its Build button and its count's field ... |
| 2950 | 10 | `public BuildOrder buildOrder(String building)` | The order on the card of this building, as the last draw laid it; null unless it is the one picked. |
| 2962 | 3 | `public static void click(Node n)` | A primary click on a node, as the pointer's: a Build button's press runs on the click (Pieces.ActionButton). |
| 2967 | 3 | `public boolean buildBarSays(String part)` | Whether the page shows a label whose words contain these (the order bar's posts, "600 unskilled workers"). |
| 2972 | 8 | `public List<String> buildStaffFigure()` | The heading, number and breakdown in the selected Build card's staff figure. |
| 2982 | 6 | `public String buildOrderNeeds()` | The order bar's needs label, under the combined price. |
| 2990 | 5 | `public boolean buildCardNeedsSays(String posts)` | Whether the selected card's open needs line starts with these posts. |
| 2997 | 6 | `public String buildStatValue(String name)` | The value next to the named stat in the open Build card. |
| 3005 | 3 | `public long buildDialled(String building)` | What is dialled up of a building now (BuildScreen.orderQty). |
| 3010 | 3 | `public String buildHeroDetail(ham.citybuildersim.BuildCard.Figures f)` | The words under a card's hero figure (BuildScreen.heroDetail()): a maker's other goods and what it is made from. |
| 3015 | 3 | `public String buildGroupSubtitle(ham.citybuildersim.BuildCard.Group group)` | The words beside a market group's heading (BuildScreen.groupSubtitle()): what a maker group makes and what from. |
| 3020 | 3 | `public List<String> buildWhatItDoes(ham.citybuildersim.BuildCard.Figures f)` | A card's sentences, as its details lay them (BuildScreen.whatItDoes(t, unit)): of the card's new unit. |
| 3025 | 3 | `public boolean buildPinned(String building)` | Whether the stat card of a building is pinned open. |
| 3030 | 7 | `public void showBuild()` | The Build screen shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 3041 | 12 | `private static Game.BuildResult refusalOf(String kind)` |  |
| 3055 | 11 | `private boolean namesRefusal(String kind, BuildingsTemplate t)` | Whether a building is of the kind that can meet this refusal at all (it names the page): a mine for ore, a plant or terminal for the sea... |
| 3073 | 13 | `public Object[] stoppedFor(String kind)` | A building and a count the model refuses for this reason (Game.buildRunStop(), the check an order passes before money), found by trying every building at a few counts: {the building, the count, true}. |
| 3088 | 25 | `public Page buildStopped(String kind, BuildingsTemplate t, int quantity)` | The page a build is stopped on, for this kind (STOPPED), this building and count, as it is drawn when the order came from the building's own category. |
| 3119 | 12 | `public Object[] fundingRun()` | A run the city cannot pay for, for the funding page: the first building and count (a few, the smallest first) such that the model lets some of it ahead and the part it funds costs more than the cash; {the building, th... |
| 3140 | 24 | `public Object[] fundingRunShort(double shortBy)` | A run the market cannot lend for, for the funding page with its shortfall (FB6, KBF1): fundingRun()'s building first and then the others, each at ten times the count until the model lets none of it ahead, the first wh... |
| 3173 | 58 | `public Object[] fundingRunCovered(double coverBy)` | The usual funding page's run, an offer covering the gap (REV-FB6-1): fundingRun()'s building first and then the others, each at ten times the count until the model lets none of it ahead, the first with a gap whose two... |
| 3233 | 62 | `public Object[] causeFundingRunCovered(double coverBy, java.util.function.DoubleConsumer setOpeningCash)` | Opening inputs for a real eligible covered run; native quotes/caps/minimums are unchanged. |
| 3296 | 1 | **type** `public record FundingCoverage(boolean okay, String detail)` |  |
| 3299 | 3 | `public FundingCoverage fundingCoverage(BuildingsTemplate t, int q, double coverBy)` | Read current inputs/quotes only; never re-cause cash, rates, bids or an order after the watched month. |
| 3304 | 3 | `public FundingCoverage fundingCoverageAfterMonth(BuildingsTemplate t, int q, double coverBy)` | After the real watched month, cash may cover the invoice; a borrowing shortfall need not persist. |
| 3308 | 28 | `private FundingCoverage fundingCoverage(BuildingsTemplate t, int q, double coverBy, boolean allowPaidByCash)` |  |
| 3338 | 5 | `private static double coveredGap(Game g, BuildingsTemplate t, int q)` | A run's funding gap as fundingRunCovered() reads it: the gap on the part the model lets ahead, or NaN when it lets none. |
| 3345 | 12 | `private static boolean covers(Game g, double sum, Auction.Cap cap, List<String> rejected, int[] counts, String where)` | Whether both the funding page's offers, quoted at its cap as runOffers() quotes them, would raise this sum. |
| 3358 | 9 | `private static String fundingQuoteOperands(Game g, ham.citybuildersim.DebtQuote q)` |  |
| 3372 | 4 | `public List<String> fundingShortWords(BuildingsTemplate t, int quantity)` | The funding page's shortfall lines for a run, as its answers draw them (BuildScreen.shortWords() over runOffers()): none when both offers cover it. |
| 3378 | 5 | `private static BuildScreen.RunFrom fundingFrom(BuildingsTemplate t)` | Where a run of one building is placed from, as buildFunding() draws it. |
| 3385 | 11 | `public Page buildFunding(BuildingsTemplate t, int quantity)` | The build funding page for a run of one order (the run must have a gap: fundingRun() finds one). |
| 3398 | 10 | `public Page buildFellShort(BuildingsTemplate built, int builtCount, BuildingsTemplate left, int leftCount, String paper)` | The page for when the loan went through and an order was still not built: `built` of one building and `left` of another, the loan `paper` ("20-year bond"). |

### the construction page (lines 3409-3470)

| line | len | member | says |
|---:|---:|---|---|
| 3412 | 3 | `public Page construction()` | The construction page, on the tab the screen is on; it opens on Sites with nothing picked and the find box empty. |
| 3417 | 13 | `public Page construction(String opensOn)` | ...opening on a tab ("Sites", "Timeline" or "Demolish"), with nothing picked and the find box empty. |
| 3432 | 4 | `public void constructionTab(String tab)` | The construction page on a tab ("Sites", "Timeline" or "Demolish"), as its tab chip opens it (the next draw is the page). |
| 3438 | 6 | `public void constructionPick(String name, boolean shell, int count)` | A building on the Demolish tab picked, as its row's click picks it, and how many of it to bring down. |
| 3446 | 3 | `public void constructionFilter(String filter)` | The screen's own find filter set, as a change that is not the player's typing (the box is then set by the next draw, never while it has the focus). |
| 3451 | 8 | `public String constructionPickable(boolean buyOut)` | The first building the city may demolish (buyOut false) or must buy out first (buyOut true) and has standing, by name; null when it has none. |
| 3461 | 4 | `public void showConstruction()` | The construction page shown through its real show method, on its tab (the chrome, then the page kept). |
| 3467 | 3 | `public int sitesOn()` | How many sites the city has on (the rows of the Sites tab and the bars of the timeline). |

### the first text field on a page: the yield box on the Overview, the find box on Demolish (lines 3471-3500)

| line | len | member | says |
|---:|---:|---|---|
| 3474 | 3 | `public String fieldFocus(String text) throws ReflectiveOperationException` | Text typed into the page's first text field and the box given the focus (see boxFocus()): how it got the focus. |
| 3479 | 4 | `public void fieldBlur() throws ReflectiveOperationException` | The focus taken off the page's first text field. |
| 3485 | 3 | `public Object[] fieldState()` | The page's first text field: the node, its text, its caret and whether it has the focus; null when it has none. |
| 3490 | 5 | `public String fieldType(String text)` | Text typed into the page's first text field as keys would, its listener running (outside a draw); the text it holds after. |
| 3497 | 3 | `public String fieldSet(String text)` | Kept.text on the page's first text field: the text it holds after. |

### the pointer over what a hover styles (lines 3501-3636)

| line | len | member | says |
|---:|---:|---|---|
| 3515 | 52 | `public Node hoverTarget(String kind)` | The first node of a kind on the page, or null: "rowGoes" (City History's row that moves the chart), "door" (Pieces.door: words and a "›"), "limitCell" (a vitals cell that is a door), "landRow" (an offer's row), "oreCa... |
| 3574 | 20 | `public String hoverKept(String kind, Runnable redraw) throws Exception` | The pointer put over the first node of a kind, the page drawn kept again (`redraw`), and the node looked at; then the pointer taken off and the page drawn again. |
| 3596 | 3 | `private static Node look(Node n)` | The node whose style a hover sets: the node itself, or the square of a building's tile (UX7). |
| 3606 | 21 | `public String hoverCrumb(Runnable redraw) throws Exception` | The pointer put over the crumb on a business's page ("Sectors ›", whose hover is its tooltip), the page drawn kept again (`redraw`), and the crumb looked at; then the pointer taken off and the page drawn again. |
| 3629 | 3 | `private Node crumb()` | The crumb on a business's page: the label that goes back to the list. |
| 3633 | 3 | `private static String clip(String s)` |  |

### THE BANK (KP5): the Overview and the six pages behind it, in both views, kept and built new, the hands on what (lines 3637-3746)

| line | len | member | says |
|---:|---:|---|---|
| 3643 | 3 | `public Page bank()` | The Bank tab on its Overview: nothing opened, the waterfall on this month, the Summary view. |
| 3652 | 9 | `public Page bank(String name, String area, String page, boolean statement)` | The Bank tab as a Page, as the screen draws it from its pool (the Overview when `area` is null, else the page `page` names behind it, in the Summary or the Statement view - which only Profit and Balance sheet have): i... |
| 3666 | 10 | `public Page central(String name, String page)` | The Bank tab on its other places as a Page, as the screen draws it from its pool (CBK1; UX22): the bond market when `page` is null, else the central bank's page `page` names (one of centralPages()), with nothing opene... |
| 3678 | 3 | `public void centralPick(String page)` | A chip of the central bank picked, as a click on it would: the page at its top (BankScreen.openCentral). |
| 3683 | 3 | `public void bankHomePick()` | "Bank" in a bank's head picked, as a click on it would: the commercial bank's Overview at its top (BankScreen.openOverview; the choice of the two banks until UX22). |
| 3688 | 3 | `public static List<String> bankPages()` | The six pages behind the Overview, in the chip strip's order. |
| 3693 | 3 | `public static List<String> bankFolds()` | The keys of the six pages' "details" folds, in the pages' order. |
| 3698 | 7 | `public void bankOpen(String area, String page, boolean statement)` | The screen on its Overview (`area` null), or on a page behind it in a view, as a chip or the switch would put it (the next draw shows it). |
| 3707 | 3 | `public void bankBonds()` | The Bank tab on its bond market, the switch's third place, as the switch would put it (the next draw shows it). |
| 3712 | 5 | `public void centralOpen(String page)` | The Bank tab on one page of the central bank, as a chip would put it (the next draw shows it). |
| 3719 | 3 | `public static List<String> centralPages()` | The central bank's pages, in the chip strip's order. |
| 3727 | 3 | `public void bankLine(String key, boolean open)` | A fold ("details"), a statement line or a borrower's sectors opened or closed, by its key, as a click on it would. |
| 3732 | 3 | `public void bankYear(boolean year)` | The Profit page's waterfall on the last twelve months or on this month, as its chip would put it. |
| 3737 | 4 | `public void showBank()` | The Bank tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 3743 | 3 | `public void forgetBank()` | The Bank tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### FINANCES (KP5): the hub and the six areas' pages, kept and built new, the hands on what reshapes them (an area and a (lines 3747-3888)

| line | len | member | says |
|---:|---:|---|---|
| 3754 | 3 | `public Page finances()` | The Finances tab on its hub: nothing opened, nothing folded open. |
| 3763 | 16 | `public Page finances(String name, String area, String page)` | The Finances tab as a Page, as the screen draws it from its pool (the hub when `area` is null, else the area and the page `page` names, or its first page when `page` is null): it opens with nothing folded open, no lin... |
| 3781 | 3 | `public static List<String> financeAreas()` | The six areas, in the hub's order. |
| 3786 | 3 | `public static List<String> financePages(String area)` | An area's pages, in its chip strip's order (the book's one page, Money's one, the fund's four). |
| 3791 | 3 | `public static List<String> financeFolds()` | What opens on the bond market's pages: every bond a row of the issues' table ("By due date"), and a bond's bids and asks as tables. |
| 3799 | 8 | `public void financesOpen(String area, String page)` | The screen on its hub (`area` null), or on an area and a page as a chip or a door would put it (the next draw shows it): the fund on no security, no line's page and no Close it now open. |
| 3809 | 6 | `public void financesYear(int year, boolean on)` | The book opened on a calendar year's lines, or with `on` every line from it on, as a column of the ladder would (the next draw shows it). |
| 3817 | 1 | `public void financesBondAsked(String words)` | Words asked in the bonds' box, as typed (the next draw shows them). |
| 3820 | 3 | `public List<ham.citybuildersim.Debt> financesPieces()` | The pieces of paper on the city's books, as the book lists them (the desk sorts them by when they fall due). |
| 3825 | 13 | `public void financesLine(ham.citybuildersim.Debt piece)` | A piece's own page opened under The book, as its desk row would (the next draw shows it); null puts the book back. |
| 3843 | 10 | `public void financesClose(ham.citybuildersim.Debt piece)` | Close it now opened on a piece, as its Close it now button would (the next draw shows it): its two boxes empty, and the back door to the line's page when that was open on the same piece. |
| 3855 | 4 | `public void financesTyped(int which, String text)` | What is typed in Close it now's two boxes (1 the face to buy back, 2 the most to pay), as the page keeps it: the next draw puts it in the box. |
| 3861 | 3 | `public javafx.scene.control.TextField[] financesCloseBoxes()` | Close it now's two boxes as the last draw made them (null before one has drawn them). |
| 3869 | 3 | `public void financesRolloverCap(boolean open)` | The hub's standing order "the highest yield it will take" opened, or every standing order closed, as a press on its chip would (UX22: the rollover's yield box is on that order's card, and the card shows only while it ... |
| 3874 | 3 | `public void financesFold(String key, boolean open)` | A "details" fold on a Finances page opened or closed, by its key, as a click on it would. |
| 3879 | 4 | `public void showFinances()` | The Finances tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 3885 | 3 | `public void forgetFinances()` | The Finances tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### Borrow, the bond market's book, the city's fund (KP5, slice C) (lines 3889-3976)

| line | len | member | says |
|---:|---:|---|---|
| 3892 | 5 | `public static List<String> borrowKinds()` | The kinds of paper Borrow offers, by key, in its tiles' order. |
| 3899 | 5 | `public static List<Integer> borrowTerms(String kind)` | The terms a kind is sold at (a bill's in months, a bond's in years). |
| 3906 | 3 | `public static List<String> borrowMoneys()` | The eight moneys the paper abroad may be asked in, by code. |
| 3915 | 13 | `public void financesBorrow(String kind, int term, String money, double ask, boolean callable, boolean hold)` | Borrow's choices as its tiles, columns, chips and switches would set them (the next draw shows them): the kind of paper, its term, the money it is asked in (abroad), the ask (0: none), whether a bond is asked callable... |
| 3930 | 3 | `public void financesMore(boolean open)` | Borrow's rarer settings (More) open or folded, as a press on their row would. |
| 3935 | 6 | `public void financesAskTyped(String typed, String refused)` | What is typed in Borrow's ask box and not yet set, over the ask as it stands (null: nothing typed), and what the box said of an entry it could not read. |
| 3943 | 3 | `public javafx.scene.control.TextField financesAskBox()` | Borrow's ask box as the last draw made it (null before one has). |
| 3948 | 3 | `public void financesCap(boolean fill, double value)` | The highest yield the sale will take, as its chips would set it. |
| 3953 | 7 | `public List<Integer> bondIds()` | The numbers of the businesses' bonds outstanding, the largest first (the bond market's book names one). |
| 3962 | 6 | `public void financesBondBook(int id)` | A bond's book opened on the Bank's bond market, as a click on its issuer's row would (the next draw shows it). |
| 3970 | 6 | `public List<String> fundSecurities()` | The securities the fund's Search lists with nothing typed, by lot key (the shares by value, then the bonds): the pages it may open. |

### the fund's words, read without a window (LF1c): a harness reads them on a played city (lines 3977-4155)

| line | len | member | says |
|---:|---:|---|---|
| 3980 | 8 | `public static List<String> fundActivityWords(Game g)` | What the fund's Activity page says on each line of its record, newest first, the rule's folded lines opened. |
| 3990 | 1 | **type** `public record FundLine(int month, String what, String money, String realized, List<FundLine> inside)` | One line of the fund's record as its page draws it: the month, what it says, its money and realized figures, and the lines it opens to. |
| 3993 | 3 | `public static List<FundLine> fundLines(Game g, String key)` | The lines of the fund's record, newest first, as Activity draws them (`key` null) or as the security under a lot key does (FAR1). |
| 3997 | 3 | `private static FundLine fundLine(FundScreen.Act a)` |  |
| 4002 | 1 | `public static String fundMoney(Game g, double thousands)` | An amount as the fund's pages write it. |
| 4005 | 1 | `public javafx.scene.control.Label labelOf(String words)` | The first label on the page that says this, or null. |
| 4008 | 5 | `public static List<String[]> fundPositionLines(Game g, String key)` | The label and the figure on each line of a security's YOUR POSITION, by its lot key. |
| 4015 | 1 | `public static String fundHeroIncomeNote(Game g)` | What the INCOME LAST MONTH card says under its figure on this city's fund. |
| 4018 | 1 | `public static String fundIncomeNote(double transferLastMonth, double incomeLastMonth)` | ...and the note itself, by the transfer last month and the income: how much it covered, or with no transfer to cover what the income is made of. |
| 4021 | 1 | `public static String fundIncomeLabel(String kind)` | The label of a lot's income on its page, by the lot's kind (FundView.SHARE, RESCUE, BOND, PREFERRED, WARRANTS). |
| 4024 | 1 | `public static String fundWrittenOffWords(String name, boolean bond)` | The record's line for a security written off with what it was: a bond's face, or a company's shares. |
| 4027 | 1 | `public static String[] tradeValuationWords(double change, String shown)` | The Trade screen's words for a valuation change (the month's) and for what has been written off since founding: the chip, the sentence behind it, and the statement's note (LF1c). |
| 4028 | 1 | `public static String[] tradeForgivenWords(double forgiven, String shown)` |  |
| 4031 | 5 | `public List<String> fundHoldings()` | The lots the fund holds, by key. |
| 4038 | 6 | `public void fundPage(String page)` | The fund on one of its four pages (the next draw shows it): no security open. |
| 4046 | 9 | `public void fundOpen(String key, String from)` | A security's page opened by its lot key, as a row would (the next draw shows it), from the page named; the ticket for it fresh. |
| 4057 | 9 | `public void fundTicket(boolean buy, boolean byAmount, double amount, String priceKind, int steps, boolean review)` | The ticket on the security open set as its chips, steps and press would: buy or sell, by amount or by quantity, the figure, the price's kind and steps, and whether it is at its review. |
| 4068 | 3 | `public static List<String> fundPriceKinds()` | The ticket's price kinds, in the chips' words: fair, bid, ask, last and the player's own. |
| 4073 | 5 | `public void fundSearch(String query, String filter)` | Search's words and chip, as the box and the chips would set them (the next draw shows them). |
| 4080 | 3 | `public static List<String> fundFilters()` | Search's chips. |
| 4085 | 5 | `public void fundActivity(String group, int months)` | Activity's chip and how many months it shows. |
| 4092 | 3 | `public static List<String> fundGroups()` | Activity's chips. |
| 4097 | 3 | `public javafx.scene.control.TextField fundSearchBox()` | The fund's search box as the last draw made it (null before one has). |
| 4102 | 3 | `public void fundFold(String key, boolean open)` | A fold or an opened row of the fund, by its key ("fund:closed", "fund:life", "fund:issuer:...", "fund:small:...", "fund:act:..."), as a click on it would. |
| 4107 | 3 | `public static List<String> fundFolds()` | The keys of the fund's folds and opened rows that exist before anything is held: the closed lots' and the Rules & cash page's. |
| 4112 | 3 | `public void fundAsk(double ask)` | What the fund's PAY IN, DRAW OUT asks for, as its steps would set it. |
| 4117 | 3 | `public double fundAsk()` | The amount after a press on PAY IN, DRAW OUT's actual steps. |
| 4122 | 9 | `public List<String> fundStepLabels()` | The positive cash-step labels of PAY IN, DRAW OUT on the fund page, as the player sees them. |
| 4133 | 6 | `private static boolean inCard(Node n, String title)` | Whether a node stands in the card captioned with these words: a card's first row is its caption, its title the caption's first label (FinancesScreen.caption). |
| 4141 | 1 | `public static double fundMoneyStep()` | The order ticket's or PAY IN, DRAW OUT's least money step, in the model's thousands. |
| 4147 | 3 | `public void fundOnShow(boolean here)` | Whether the fund's tab was on show before the next draw, as the show method tells it (FinancesScreen sets it): only then does the worth count on and a holding's payment pop when the month has moved, and (UserInterface... |
| 4152 | 3 | `public List<String> fundOpenRows()` | What the fund has opened so far (folds, grouped lines, bond issuers), for the harness to open every one of them. |

### the foreign default menu and the debt result menu (KP5, slice C) (lines 4156-4198)

| line | len | member | says |
|---:|---:|---|---|
| 4159 | 4 | `public Page foreignDefault()` | The foreign default menu: the page that asks twice before the city walks away from what it owes abroad. |
| 4174 | 9 | `public String financesBook(String kind, int term, double ask, boolean foreign, String money)` | Paper sold as the Borrow page's own button sells it, through the same calls (the quote struck on the city as it stands, then the booking the quote's card hands it to): the receipt's inputs are kept for the debt result... |
| 4185 | 6 | `public void financesBookedNothing(String summary)` | The receipt for nothing issued: no quote, the booking's words only (null: the page's own "Nothing issued."). |
| 4193 | 5 | `public Page debtResult()` | The debt result menu, drawn on what financesBook() last quoted and said. |

### THE MONEY SCREENS' HANDS (KP5, slice D): what KeptCheck's sections 55 to 68 reach that the slices' hands did not - the (lines 4199-4234)

| line | len | member | says |
|---:|---:|---|---|
| 4206 | 4 | `public ScrollPane pageScroller()` | The page's scroller (a Bank, Finances or fund page is a frame over a scroller), or null. |
| 4212 | 3 | `public void bankPick(String chip)` | A chip of the Bank tab picked, as a click on it would: "Overview" or one of the six pages, at its top (BankScreen.pick). |
| 4217 | 3 | `public void bankPickView(boolean statement)` | The Bank's Summary \| Statement switch picked, as a click on it would (BankScreen.pickView). |
| 4222 | 3 | `public void financesPick(String area, String page)` | A chip of the Finances tab picked, as a click on it would: the area's page at its top (FinancesScreen.open, no anchor). |
| 4230 | 4 | `public String financesSell(String kind, int term, double ask, boolean callable)` | Paper sold at home as the Borrow page's own button sells it (Borrowing.issue() of the quote it struck, at the default highest yield): what the booking said. |

### the boxes, given the focus and pressed under (lines 4235-4340)

| line | len | member | says |
|---:|---:|---|---|
| 4238 | 7 | `public List<javafx.scene.control.TextField> textFields()` | Every text field on the page, in the page's order. |
| 4247 | 3 | `public javafx.scene.control.TextField yieldBox()` | The yield box of a cap's chips ("type a yield, 4.5": the rollover's on the hub, Borrow's at home) on the page now, or null. |
| 4255 | 15 | `public static String boxFocus(javafx.scene.control.TextField box, String text) throws ReflectiveOperationException` | Words typed into a box and the box given the focus (see historyFilterFocus()): how it got it - "requestFocus" when the scene took it, "setFocused by reflection" when this scene has no window to give it, or why it coul... |
| 4272 | 5 | `public static void boxBlur(javafx.scene.control.TextField box) throws ReflectiveOperationException` | The focus taken off a box, as another click would. |
| 4279 | 3 | `public static Object[] boxState(javafx.scene.control.TextField box)` | A box: the node, its text, its caret and whether it has the focus. |
| 4284 | 4 | `public static String boxType(javafx.scene.control.TextField box, String text)` | Text typed into a box as keys would, its listener running (outside a draw); the text it holds after. |
| 4290 | 4 | `public static String boxSet(javafx.scene.control.TextField box, String text)` | Kept.text on a box: the text it holds after. |
| 4299 | 7 | `public boolean pressChip(String words)` | A chip pressed on the page, as the pointer would press it: the first button or label with exactly these words that can be pressed (a chip strip's Button is fired, a step chip's Label is clicked). |
| 4308 | 5 | `public String chipWith(java.util.function.Predicate<String> test)` | The words of the first chip or step on the page that pass a test (its label), or null. |
| 4315 | 4 | `private static javafx.scene.Node tableRow(javafx.scene.Node n)` | The row of a table that opens something and holds this, whose press is the row's (UX11); null for none. |
| 4324 | 11 | `public int fundUnfold()` | Every foldable row of the fund's page clicked open, as the pointer would (a holding's bond issuer "▸ ...", the "and N more under ..." row, an activity line that groups): how many were opened. |
| 4337 | 3 | `public void fundFoldsClosed()` | Every fold and row the fund has opened closed again (its page drawn on the next draw). |

### the pictures, and how often they draw (lines 4341-4433)

| line | len | member | says |
|---:|---:|---|---|
| 4344 | 3 | `public static List<String> pictureKinds()` | The kinds of picture KeptCheck's section 64 watches. |
| 4348 | 14 | `private static boolean isPicture(String kind, Node n)` |  |
| 4364 | 7 | `public List<Pane> pictures(String kind)` | Every picture of a kind on the page now, in the page's order. |
| 4381 | 18 | `public int repaints(Pane picture)` | How many times a picture has drawn itself since the bench first asked about it (0 at that first asking): a chart counts its frames (TimeChart.paints); a picture that clears its children and builds them again when it d... |
| 4401 | 4 | `public static String figuresOf(Pane picture)` | What a bar was last told (RankBar): its figures, for comparing one month with the next; the picture's signature for any other. |
| 4407 | 5 | `public static String layoutReason(Pane picture)` | Why a picture is waiting for a layout: itself, or which of its parts, and the figures it was last told. |
| 4414 | 3 | `public static boolean layoutRequested(Pane picture)` | Whether a picture has asked to be laid out again (a bar told a figure that moved: RankBar.set). |
| 4422 | 11 | `public static String pictureSignature(Node picture)` | What a picture and everything in it show now, a line a node: two pictures with the same lines draw the same. |

### the animations a month starts (lines 4434-4555)

| line | len | member | says |
|---:|---:|---|---|
| 4437 | 8 | `public List<javafx.animation.Animation> pageAnimations()` | Every animation a kept draw has played (Kept.play) on a node of the page: the last on each node. |
| 4447 | 4 | `public boolean animating()` | Whether any animation of the page is running. |
| 4453 | 7 | `public int notAtRest()` | How many nodes of the page that were popped are not at rest (a scale other than 1). |
| 4462 | 4 | `public Node bankProfitFigure()` | The PROFIT figure on the page (the Overview's scorecard, or a page's status strip): the node under the word, or null. |
| 4467 | 5 | `private static boolean saysProfit(Node first)` |  |
| 4474 | 5 | `public Pieces.SegmentBar bankGauge()` | The Overview's capital gauge: the bar in the card that opens "CAPITAL", or null. |
| 4484 | 8 | `public boolean bankGaugeMoved()` | Whether the capital gauge would grow on the month that has just landed, by the screen's own reading: the measure that binds is the risk-weighted one, it is finite, and the ratio of the month before (the history's last... |
| 4494 | 11 | `public double[] gaugeNumbers()` | The gauge's figure now, the risk-weighted ratio of the month before it (the history's second last), and the scale the bar is drawn on: for a failure to say what it saw. |
| 4507 | 7 | `public List<Integer> bondIdsLasting()` | The numbers of the businesses' bonds outstanding, the ones that fall due last first (the largest first among those): books that outlast a long section. |
| 4516 | 4 | `public String fundWorth()` | The fund's worth as the hero says it (the page's one 28-point figure), or null. |
| 4522 | 3 | `public static String yieldText(Auction.Cap cap)` | The yield box's text for a cap, as a page built new shows it (CapChips.yieldText): 0.045 is "4.500" (KP2b). |
| 4527 | 3 | `public static Auction.Cap yieldCapOf(String typed)` | The cap a typed yield names, as Enter in the yield box sets it (CapChips.fromWords, in per cent): "4.5" is the cap at 4.5% (KP2b). |
| 4532 | 3 | `public Auction.Cap borrowCap()` | The highest yield Borrow's sale will take, as the page keeps it (KP2b). |
| 4537 | 3 | `public void financesCapDefault()` | The highest yield the sale will take put back to what Borrow opens with (fair and the tail). |
| 4542 | 7 | `public int paidLines()` | How many holdings the fund's page says paid something in the month just landed ("Income +D$26k this month"). |
| 4551 | 4 | `public void forgetMoney()` | The Bank tab forgotten and the Finances tab forgotten, as another city opened would leave them. |

### SECTORS (KP4): the list and a business's five pages, kept and built new, the hands on what reshapes them, the (lines 4556-4713)

| line | len | member | says |
|---:|---:|---|---|
| 4563 | 3 | `public Page sectors()` | The list the Sectors tab opens on: folded to its first row (Show more), nothing opened, the Summary view. |
| 4571 | 14 | `public Page sectors(String name, String key, String page, boolean statement)` | The Sectors tab as a Page, as the screen draws it from its pool (the list when `key` is null, else the business and its page, in the Summary or the Statement view): it opens with nothing folded open or noted, the stat... |
| 4587 | 3 | `public static List<String> sectorPages()` | The five pages of a business, in the strip's order. |
| 4592 | 5 | `public static List<String> freightDivisions()` | Freight's divisions by the words on their chips: All, Haulage, Rail, Ports. |
| 4599 | 6 | `public void sectorsOpen(String key, String page, boolean statement)` | The screen on the list (`key` null), or on a business's page in a view, as a card's click, a chip or the switch would put it (the next draw shows it). |
| 4607 | 3 | `public void sectorsMore(boolean more)` | The list sorted by what the businesses kept (the old Show more: UX21 took the card's second row away) or by family (Show less). |
| 4612 | 3 | `public void sectorsNothing(boolean open)` | The list sorted by what the businesses run at (the old open line for the businesses with nothing built: UX21 folds them by why) or by family. |
| 4617 | 3 | `public static List<String> sectorsTops()` | The Sectors tab's three top pages by the words on their tabs (UX21 S8a): The economy, The list, The chain. |
| 4622 | 3 | `public static List<String> sectorsOrders()` | The list's three orders by the words on their chips (UX21 S8a): By family, By what it kept, By what it runs at. |
| 4627 | 3 | `public static List<String> sectorsChainViews()` | The chain's views by the words on their chips (UX21 S8a). |
| 4632 | 3 | `public void sectorsShareBook(String key, boolean open)` | The order book behind the Investors page's ITS SHARE card (UX21 S5c: "Order book ▸") of a business unfolded or folded, as a click on its switch would; a business with no shares has none. |
| 4637 | 4 | `public void sectorsTop(String top)` | The screen on a top page (by its tab's words), no business open, as a tab would put it; the next draw shows it. |
| 4643 | 3 | `public void sectorsOrder(String word)` | The list in one of its orders (by the words on its chip: sectorsOrders()), as the chip would sort it. |
| 4648 | 3 | `public void sectorsChainView(String view)` | The chain on one of its views (by the words on its chip: sectorsChainViews()). |
| 4653 | 5 | `public void sectorsDivision(String label)` | Freight's Operations page on one of its divisions, by the words on its chip. |
| 4663 | 9 | `public void sectorsFold(String kind, String key, boolean open)` | One of the pages' folds opened or closed: "every" (the fold of every line, on a business's Operations page), "foods" (the goods a column folds into one row, on the shops' and the kitchens'), "book" (the order book, on... |
| 4674 | 6 | `public void sectorsNotes(String key, boolean open)` | Every note of a business's four statements opened or closed, as the toolbar's "open every note" would. |
| 4682 | 3 | `public void sectorsNote(String key, String table, int note, boolean open)` | One note of one statement of a business opened or closed, as a click on its line would. |
| 4692 | 15 | `public int sectorsNoteOf(String key)` | The first note of a business's income statement a click opens on lines this month, or 0 when none does: its line drawn (shown, and not nil in the statement's columns) and its note not empty, the statement's own test f... |
| 4709 | 4 | `public void sectorsColumns(boolean change, boolean share)` | The statements' change and common-size columns on or off, as the toolbar's two chips would. |

### UX21 S8b: a business's The books (lines 4714-4765)

| line | len | member | says |
|---:|---:|---|---|
| 4717 | 3 | `public void sectorsCashFold(String key, boolean open)` | A business's statement of cash flows unfolded from its bottom lines, or folded to them, as a click on its toggle would (the key SectorScreen.foldKey makes). |
| 4722 | 4 | `public void sectorsDoor(String key, String name)` | A business's page opened by a name of today's five through the screen's real door (openSectorBooks): "Cash & debt" lands The books at its statement and its scroll lands there once the page is laid out. |
| 4728 | 3 | `public String sectorsBooksAt()` | The statement a door landed The books at (null before one did), and the part of the page its scroll landed on (null before one has). |
| 4732 | 3 | `public String sectorsBooksLanded()` |  |
| 4737 | 3 | `public ScrollPane sectorsScroller()` | The open business's page scroller (null with none drawn). |
| 4742 | 3 | `public Node sectorsBooksNode(String id)` | The node on the page with this id (a card of The books: "sector.books.cashflows"), or null. |
| 4747 | 7 | `public static List<String> wordsUnder(Node root)` | Every word under a node, in the order it is laid out (a card's labels). |
| 4756 | 4 | `public void showSectors()` | The Sectors tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 4762 | 3 | `public void forgetSectors()` | The Sectors tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### the pictures (lines 4766-4808)

| line | len | member | says |
|---:|---:|---|---|
| 4769 | 3 | `public Pane refineryPicture()` | The refinery's picture on the page, or null. |
| 4774 | 3 | `public Pane industryPane()` | A materials industry's picture on the page, or null. |
| 4779 | 3 | `public Pane housingPane()` | The landlords' homes picture on the page (REU1), or null. |
| 4784 | 7 | `public List<Pane> legBars()` | Every leg's bar on the page. |
| 4793 | 8 | `public static Object painted(Node picture)` | What a picture last painted, by identity (null before a first paint): another object only where the month's view moved or the width did. |
| 4803 | 5 | `public static List<Node> partsOf(Pane picture)` | What a picture (or a bar) holds now, in its order. |

### UX25: a sector's picture's hands (lines 4809-4839)

| line | len | member | says |
|---:|---:|---|---|
| 4812 | 7 | `public List<Pane> sectorPanes()` | Every sector's picture on the page (SectorScreen.SectorPane: first on The month of a business with no other picture). |
| 4821 | 3 | `public SankeyPane.Camera sectorCamera()` | The sector pictures' camera: the screen's one, on the business shown (UX24's Camera). |
| 4826 | 3 | `public static ham.citybuildersim.IndustryPicture.Picture sectorPainted(Pane pane)` | What a sector's picture last painted (null before its first paint, or for another pane). |
| 4831 | 3 | `public static double[] sectorView(Pane pane)` | A sector's picture's window, px: {width, height}. |
| 4836 | 3 | `public static void sectorWheel(Pane pane, double x, double y, double factor)` | The wheel turned on a sector's picture at (x, y), zooming it by `factor`, as the pointer would. |

### UX24: the Sankey drawer's hands (lines 4840-5059)

| line | len | member | says |
|---:|---:|---|---|
| 4843 | 2 | **type** `public record SankeyTagOwnership(boolean condition, int[] graphics, int[] detached, boolean samePane, boole...` | An iconless first-column refund comes and goes while the sector icons stay put. |
| 4846 | 33 | `public static SankeyTagOwnership sankeyTagOwnership() throws Exception` |  |
| 4880 | 12 | `private static SankeyPane tagOwnershipPane(Kept.Pool pool, boolean returned)` |  |
| 4893 | 8 | `private static boolean tagKeys(SankeyPane pane, boolean returned)` |  |
| 4902 | 12 | `private static int[] tagGraphicOwners(Node node)` |  |
| 4916 | 7 | `public List<Pane> sankeyPanes()` | Every Sankey drawn on the page (ui.SankeyPane: Trade's river, a business's Operations). |
| 4925 | 9 | `public Page tradeRiverPage(String name)` | Trade's Overview with its month card on the river (UX22: The month is the Overview's card), as the card's chip would open it: at fit. |
| 4936 | 4 | `public void tradeRiverChip()` | The river's chip on the Month page picked, as the pointer would (it fits the river, and the screen is shown again). |
| 4942 | 3 | **type** `public record SankeyPresentation(int globes, int hatched, int unrelatedBoxes, int unrelatedLabels, int dimB...` | UX26's chain presentation must be opt-in on the shared drawer, including a pooled caller change. |
| 4946 | 68 | `public static SankeyPresentation sankeyPresentation(Game game) throws Exception` |  |
| 5015 | 13 | `private static SankeyPane presentationPlain(Kept.Pool pool, ham.citybuildersim.Sankey s, SankeyPane.Camera camera, java.util.fu...` |  |
| 5029 | 8 | `private static boolean globePaint(SankeyPane pane, boolean hatch)` |  |
| 5038 | 3 | `private static boolean allNodeOpacity(SankeyPane pane, double opacity)` |  |
| 5042 | 11 | `private static boolean nodeLight(SankeyPane pane, java.util.Collection<ham.citybuildersim.Sankey.Link> links)` |  |
| 5055 | 4 | `public static void sankeyClick(Pane sankey, String key, int clicks)` | A node's box on a Sankey clicked, once or twice, as the pointer would: a door opens, a double-click focuses. |

### the count-up and the sweep (lines 5060-5155)

| line | len | member | says |
|---:|---:|---|---|
| 5063 | 5 | `public Label sectorsKept()` | The KEPT figure on the page now: the list's first cell, or the open business's. |
| 5070 | 3 | `private static boolean isKept(Label l)` | Whether a label says KEPT, or "KEPT  ›" (the cell that is a door says its name and a chevron). |
| 5075 | 4 | `private static boolean saysKept(Node first)` | Whether a cell's first node is its "KEPT" label, or the row that holds it beside an (i). |
| 5081 | 11 | `public List<Label> sectorsCardFigures()` | The net income each card on the list shows, in the order the grid has them: its figure's label. |
| 5098 | 17 | `public String[][] sectorsWords(String key)` | The words the figures read this month, from the model as the screen reads it, with last month's beside: {the list's KEPT, then the open business's KEPT}, each as {last month's, this month's}, and the cards' as {last, ... |
| 5117 | 4 | `public static boolean counting(Node figure)` | Whether a count-up is running on a figure now (one was started and has not finished or been stopped). |
| 5123 | 3 | `public static javafx.animation.Animation countOf(Node figure)` | The count-up last started on a figure: the animation object, or null. |
| 5128 | 3 | `public boolean hasFall()` | Whether the page has an income waterfall. |
| 5133 | 4 | `public javafx.animation.Animation fallGrowth()` | The growth last started on the page's income waterfall (a new month that animates starts one), or null. |
| 5139 | 7 | `public javafx.animation.Animation ringSweep()` | The sweep last started on a ring of the page (the plant's), or null. |
| 5148 | 7 | `public boolean hasRing()` | Whether the page has a ring with an arc to sweep (a plant that runs). |

### the controls (the two dials of the oil reserve) (lines 5156-5414)

| line | len | member | says |
|---:|---:|---|---|
| 5159 | 7 | `public List<javafx.scene.control.Slider> sliders()` | Every slider on the page, in the page's order: the oil reserve's FILL dial first, then its RELEASE dial. |
| 5168 | 3 | `public double staged(String key)` | What a policy dial has staged under its key ("reserveFill", "reserveRelease"), or NaN when nothing is. |
| 5173 | 3 | `public void unstage(String key)` | A policy dial's staged value dropped. |
| 5187 | 41 | `private static void scenePulse(Scene sc) throws ReflectiveOperationException` | Dispatch this Scene's complete framework pulse through Toolkit, including its pre/CSS/layout/post phases, bounds and synchronization (OpenJFX 21, Scene.ScenePulseListener.pulse()). |
| 5236 | 3 | `public double[] passes() throws Exception` | The scene's CSS and layout, as a frame's pulse runs them (Scene.doCSSPass and doLayoutPass, which touch only what is dirty), followed by its full Scene/Toolkit lifecycle: {CSS ms, layout ms}. |
| 5240 | 19 | `public static double[] passes(Scene sc, javafx.scene.Parent root) throws Exception` |  |
| 5261 | 9 | `public int[] pixels()` | The page as pixels, ARGB, row by row: the menu column's snapshot, with its width and height first. |
| 5277 | 5 | `public List<String> signature()` | The page as it is now, a line a node in the order its code made them: the node's class; its words; its inline style; the values code set on it (the styleable ones whose origin is code); whether it has a click, a hover... |
| 5288 | 19 | `public List<String> shortRowsReshaped()` | WHO GOES SHORT's rows in the panel in the two shapes a month can draw them in - every kind at one share, a line each; the kinds parted, a bar each - kept from the one into the other and back, beside the same rows buil... |
| 5309 | 3 | `public List<String> equipmentCard(ham.citybuildersim.ResearchView.PieceRow row)` | A single building's equipment row, isolated from other users of the same piece. |
| 5314 | 5 | `public static List<String> signatureOf(Node root)` | Any node's signature as signature() writes a page's, a line a node, the node first (KMW1's pages, KeptSizesBench). |
| 5326 | 3 | `private static void sign(Node n, String path, List<String> out)` |  |
| 5335 | 30 | `private static void sign(Node n, String path, List<String> out, boolean unlaid)` | One node and what is under it. |
| 5372 | 12 | `private static String codeSet(Styleable n)` | Every styleable value a node has now, by property, where it is not the property's initial value: what code set and what its style made of it, both pages styled and laid out alike. |
| 5386 | 11 | `private static String shape(Node n)` | A shape's own geometry, which no style sets. |
| 5399 | 15 | `private static String pathOf(javafx.scene.shape.Path p)` | A path's elements as figures: each element's kind and its end point (and a curve's controls). |

### TRADE & THE WORLD (KP6, slice B): the six pages and a nation's page behind Partners, kept and built new, the hands on (lines 5415-5576)

| line | len | member | says |
|---:|---:|---|---|
| 5422 | 3 | `public Page trade()` | The Trade tab on its Overview: nothing folded open, the steps, goods rather than businesses, the exchange buying and asking nothing. |
| 5430 | 16 | `public Page trade(String name, String page)` | The Trade tab as a Page, as the screen draws it from its pool: the page `page` names (one of tradePages()), and on Partners the nation tradeNationPick() names - it opens with nothing folded open, the steps, goods, the... |
| 5448 | 8 | `public Page tradeNation(String name, int nation)` | A nation's page behind Partners (the number from 1: tradePartners() names some), as the table's link would open it. |
| 5458 | 3 | `public static List<String> tradePages()` | The four pages, in the strip's order (UX22; six until then). |
| 5463 | 9 | `public static List<String> tradeFolds(String page)` | The keys of the "details" folds and "more" lines a page of the tab has, outermost first (a fold inside a fold needs the one it is in open). |
| 5474 | 3 | `public static String tradeNationFold(int nation)` | The key of the fold of the rest of a nation's goods on its page. |
| 5479 | 6 | `public void tradeOpen(String page)` | The screen on a page, as a chip would put it (the next draw shows it): a nation's page only by tradeNationPick(). |
| 5487 | 5 | `public void tradeNationPick(int nation)` | The screen on a nation's page behind Partners, as a row's link would put it (the next draw shows it); 0 is the table. |
| 5494 | 6 | `public List<Integer> tradePartners(int limit)` | The nations the month's table ranks first, at most `limit`, by number: the ones a row, a strip card or a link opens. |
| 5502 | 6 | `public List<ham.citybuildersim.Good> tradeGoods()` | The goods the Partners board offers, those the city sold first. |
| 5510 | 3 | `public void tradeGood(ham.citybuildersim.Good good)` | The Partners board of a good, as its chip would pick it. |
| 5515 | 3 | `public void tradeSpan(boolean year)` | The Partners table of the year so far or of the month, as its chip would pick it. |
| 5520 | 3 | `public void tradeLine(String key, boolean open)` | A fold, or a "more" line, opened or closed by its key, as a click on it would. |
| 5525 | 3 | `public void tradeRiver(boolean river)` | The Month page on the river or on the steps, as its chip would put it. |
| 5530 | 3 | `public void tradeByBusiness(boolean business)` | What we trade by business or by good, as its chip would put it. |
| 5535 | 8 | `public void tradeBuying(boolean buying)` | The exchange buying or selling, as its toggle would put it (an ask the other way cleared). |
| 5545 | 3 | `public void tradeAsk(double thousands)` | The exchange asked for this much (thousands of the city's money; the card keeps it to what there is to deal). |
| 5550 | 4 | `public String[] tradePastBound()` | The words of the exchange's warning past the bound for the ask now made - title, line, what is behind its (i) - or null under the bound (XI2; pure). |
| 5556 | 3 | `public void tradeMoney(String code)` | The exchange dealing in one of the eight moneys by its code (null: the mix when buying, the largest holding when selling). |
| 5561 | 4 | `public void tradeDoor(String page, String target)` | A door of the tab to a page and a card on it (TradeScreen.open(page, target)): the real open, which draws the screen through its show method. |
| 5567 | 4 | `public void showTrade()` | The Trade tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 5573 | 3 | `public void forgetTrade()` | The Trade tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### THE GOVERNMENT TAB (KP6, slice A): its four pages, kept and built new, the hands on what reshapes them (a page picked, a (lines 5577-5656)

| line | len | member | says |
|---:|---:|---|---|
| 5583 | 3 | `public Page government()` | The Government tab on its Overview: nothing folded open, no line opened. |
| 5591 | 8 | `public Page government(String name, String page)` | The Government tab as a Page, as the screen draws it from its pool, on the page `page` names (its first page when null): it opens with nothing folded open and no line opened. |
| 5601 | 3 | `public static List<String> governmentPages()` | The tab's four pages, in the chip strip's order. |
| 5606 | 3 | `public static List<String> governmentFolds()` | The keys of the folds the pages hold: the treasury's month, the paper, the bridge's two columns' "N more", and (UX10) the claims and the three ways of giving back (UX20: the output's months recorded left with Output). |
| 5611 | 9 | `public static List<String> governmentLines(String page)` | The lines of Revenue or Spending that open into who pays (the other pages have none). |
| 5622 | 3 | `public void governmentOpen(String page)` | The screen on the page `page` names, as a chip would put it (the next draw shows it). |
| 5627 | 3 | `public void governmentFold(String key, boolean open)` | A fold ("details" or a bridge column's "N more"), by its key, opened or closed, as a click on it would. |
| 5632 | 3 | `public void governmentLine(String page, String line, boolean open)` | A line of Revenue or Spending opened or closed into who pays, by its name, as a click on its row would. |
| 5637 | 3 | `public void governmentPick(String page)` | A chip of the Government tab picked, as a click on it would: the page, at its top (GovernmentScreen.open, no line). |
| 5642 | 3 | `public void governmentDoor(String page, String line)` | A door of the tab used, as its click would: the page opened with `line` opened and scrolled to (a budget line's name, or the Overview's BRIDGE or BALANCE). |
| 5647 | 4 | `public void showGovernment()` | The Government tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 5653 | 3 | `public void forgetGovernment()` | The Government tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### UX20 (H-K2): SECTORS' THE ECONOMY, and the hands that hold the redone Government pages and The economy through a month (lines 5657-5724)

| line | len | member | says |
|---:|---:|---|---|
| 5666 | 15 | `public Page economy(String name)` | Sectors' The economy (UX20: it was Government's Output) as a Page, as the first chip of the Sectors row puts it: no business open, drawn from the Sectors screen's pool in the panel's form ("panel/economy") or Wide's (... |
| 5683 | 10 | `public void showEconomy()` | The economy shown through Sectors' real show path, with the Page adapter's temporary selection. |
| 5695 | 5 | `public static List<String> governmentAllFolds()` | Every fold the three Government pages hold: governmentFolds() and the Overview's "the bridge, line by line" ("bridge lines"), which it leaves out. |
| 5702 | 3 | `public ScrollPane shownScroller()` | The scroller of the page on show, whichever screen drew it (servicesScroller() reads the window's page, not Services'): Government's, Sectors' The economy, either form. |
| 5707 | 3 | `public java.util.Map<String, Node> shownParts()` | The parts of the page on show, by name and in the page's order (servicesParts() reads the window's page, not Services'): what a card or group is called by its first words. |
| 5712 | 7 | `public List<Node> shownCharts()` | The time charts on the page on show (the rolling year of The economy, wide only), in the page's order. |
| 5721 | 3 | `public void governmentFlowFit()` | The Overview's flow looked at from fit (the camera is the screen's, held by a month; a page's first look starts there). |

### POLICY AND ZONING (KP6, slice C): the hub and every page of the five areas, kept and built new, the hands on what res... (lines 5725-5947)

| line | len | member | says |
|---:|---:|---|---|
| 5731 | 3 | `public Page policy()` | The Policy tab on its hub: nothing opened, nothing staged. |
| 5740 | 3 | `public Page policy(String name, String area, String page)` | The Policy tab as a Page, as the screen draws it from its pool (the hub when `area` is null, else the area and the page `page` names, or the area's first page when `page` is null; a zone's page of Zoning is "zone:" an... |
| 5748 | 10 | `public Page policy(String name, String area, String page, String[] open)` | ...with the lines `open` opened after it (a fold, or Taxes' "taxes:together", which draws the together card under its row). |
| 5760 | 10 | `public static List<String[]> policyPages()` | Every fixed page of the five areas as {area, page}, in the tabs' order, then those of the old doors (Money's one: Zoning left for the land office with UX21, see landZoning()). |
| 5772 | 3 | `public static String[] policyHomeOf(String area, String page)` | The area and page an old door's names stand for now (PolicyScreen.homeOf): Research's Funding is Research's one page. |
| 5777 | 3 | `public static String policyZonePage(String sector)` | The page of the zone of a sector, as the area's tabs name it. |
| 5782 | 3 | `public static List<String> policySectors()` | Every sector's key, in the registry's order: each has a zone's page, zoned or not. |
| 5787 | 6 | `public void policyOpen(String area, String page)` | Policy on an area and page (`area` null: the hub), as a door or a tab would put it; the staged set dropped (the next draw shows it). |
| 5795 | 5 | `public void policyPick(String area, String page)` | A door of the tab pressed (PolicyScreen.open): the area and page at their top, through the real show method. |
| 5802 | 5 | `public void policyPickHub()` | The hub's door pressed (PolicyScreen.openHub). |
| 5809 | 3 | `public void policyLine(String key, boolean open)` | A fold, a payer's own dial, a course's own price or the folded zero payers (by its key) opened or closed, as a click on it would. |
| 5814 | 3 | `public java.util.Set<String> policyLines()` | The keys of the lines open now: what a page's folds hold. |
| 5819 | 3 | `public void policyStage(String key, double value)` | A change staged under a lever's key, as a release on its dial stages it (the next draw shows it). |
| 5824 | 3 | `public void policyUnstage(String key)` | A staged change taken back, as the tray's × does. |
| 5829 | 3 | `public void policyDrop()` | Everything staged dropped, as "Discard" or "Leave it as it is" does. |
| 5834 | 3 | `public java.util.Map<String, Double> policyStaged()` | What is staged now, by key, in the order it was staged. |
| 5839 | 3 | `public List<String> policyLevers()` | The keys of the dials the page on show has registered, in the order drawn: what the tray can name and apply. |
| 5844 | 4 | `public Node policyTray()` | The tray under the page, or null with nothing staged to show: the page's third top node. |
| 5850 | 7 | `public List<javafx.scene.control.Slider> policySliders()` | Every slider on the page, in the page's order (the dials': the first is the first card's). |
| 5859 | 7 | `public javafx.scene.control.Slider researchSlider(String leverKey)` | The slider of a research lever's line (a field's grant or prize, by the key it is staged under: researchGrantKey, researchPrizeKey), or null where the page draws none. |
| 5868 | 7 | `public List<String> researchLeverLines()` | The research lever lines the page draws (a field's grant and prize), by the key each is staged under, in the order drawn: a field has them only where a problem is in reach or one is set. |
| 5877 | 7 | `public int policyArrows()` | How many "→" arrows the page shows: one a dial card's effect that has moved, so a card drawn at its thumb shows its after. |
| 5886 | 8 | `public List<Node> policyDoors()` | The clickable hub cards and tax rows whose hover style must survive the next draw. |
| 5896 | 7 | `public List<Node> estimateAndDial(String payer, Node held)` | The payer's visible estimate and a held slider in page order (TXS2). |
| 5905 | 3 | `public static String strictLine(Game g, double thumb)` | What HOW STRICT's line says for a thumb at a place on the dial (KP2b): the words under the dial at that step, as the screen's own function makes them. |
| 5910 | 3 | `public boolean pageSays(String words)` | Whether a label on the page says exactly these words (KP2b). |
| 5915 | 3 | `public static String policyZoneTaxKey(ham.citybuildersim.Zoning.Tax tax, String sector)` | The key a zone's tax dial stages under, as Policy's Taxes rows have it: the same dial, the sector's own offset (KP2b). |
| 5920 | 4 | `public boolean policyZone(String sector, double share)` | A sector zoned through the model (a share of the dry ground, at the going price), as the zone's page applies it; false while zoning is shut. |
| 5926 | 3 | `public void policyUnzone(String sector)` | A zone taken off through the model. |
| 5931 | 5 | `public List<String> policyZoned()` | The sectors with a zone now. |
| 5938 | 4 | `public void showPolicy()` | The Policy tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 5944 | 3 | `public void forgetPolicy()` | The Policy tab forgotten, as another city opened would leave it: nothing kept. |

### THE RESEARCH AREA AND CITY HISTORY'S FLAGS (R5, slice B1): the pure helpers the Found page and the History flags are ... (lines 5948-5952)

### the Overview, Funding and the schools' lines (R3b, slice B) (lines 5953-6096)

| line | len | member | says |
|---:|---:|---|---|
| 5956 | 3 | `public static String researchGrantKey(ham.citybuildersim.ResearchCatalog.Field f)` | The key a field's grant is staged under on Policy > Research > Funding. |
| 5961 | 3 | `public static String researchPrizeKey(ham.citybuildersim.ResearchCatalog.Field f)` | ...and its prize. |
| 5966 | 3 | `public static String researchPostsWords(List<ham.citybuildersim.ResearchView.SchoolPosts> posts)` | What a kind of school's card says of the research posts it carries (ResearchScreen.postsWords()), or null for none. |
| 5971 | 3 | `public static String researchFindsWords(ham.citybuildersim.ResearchView.FieldReach r)` | What a field's head says of its finds under its schools (ResearchScreen.findsWords()): "2 found here, 8 from abroad". |
| 5976 | 3 | `public static boolean researchDrawsLevers(ham.citybuildersim.ResearchView.FieldReach r, ham.citybuildersim.ResearchView.Funding...` | Whether the page draws a field's prize and grant lines (ResearchScreen.drawsLevers()): a problem in reach, or a lever set. |
| 5981 | 3 | `public static String researchGrantSub(ham.citybuildersim.ResearchView.Funding fu)` | The line under a field's grant dial where a school hosts the field (ResearchScreen.grantSub()). |
| 5986 | 3 | `public static String researchPrizeSub(ham.citybuildersim.ResearchView.Funding fu, boolean researching)` | The line under a field's prize dial where no lab's threshold is marked on it (ResearchScreen.prizeSub()). |
| 5991 | 3 | `public static String researchSay(ham.citybuildersim.ResearchView.Card card)` | The sentence a Funding card ends in for this read of the field (ResearchScreen.sayWords()). |
| 5996 | 9 | `public boolean policyDoorClick(String title)` | A door card of the page (policyDoors()) that has a label with these words, clicked as a press on it would: false if there is none. |
| 6007 | 4 | `public String policyWhere()` | Where Policy is: the area and page the screen has open, "Research/Overview" (the hub: "/"). |
| 6013 | 3 | `public void policyApplyStaged()` | Everything staged applied through the tray's own path (PolicyScreen.applyStaged()), as Apply does; the next draw shows it. |
| 6018 | 5 | `public List<String> policyTrayWords()` | The tray's chips as the tray words them ("Engineering grant $1.2M → $1.4M"), in the order staged. |
| 6025 | 3 | `public static List<String> governmentSpendingNames()` | The names of the lines of the Government tab's Spending list, in order (GovernmentScreen.spendingNames()). |
| 6030 | 3 | `public List<Double> governmentSpendingAmounts()` | The amounts of those lines in this month's accounts, in the same order (GovernmentScreen.spendingAmounts()). |
| 6035 | 3 | `public static String[] governmentPlace(String line)` | Where a budget line of the Government tab is decided on Policy, {area, page}, or null (GovernmentScreen.policyPlace()). |
| 6040 | 3 | `public static int[] researchLevels(int[] months, int first, int last, double plotWidth)` | How high each dot of a timeline row stands (ResearchScreen.levels()) for the months given, at the width a plot is given: the dot and its gap are the screen's. |
| 6045 | 3 | `public static double researchSlot()` | What two dots must be apart not to stack, in pixels (the dot and its gap). |
| 6050 | 3 | `public static int[] researchTicks(int first, int last, double plotWidth)` | The months the timeline's year ticks stand at (ResearchScreen.yearTicks()), and the least width between two of them. |
| 6055 | 3 | `public static double researchTickRoom()` | The least width between two year ticks of the timeline, in pixels. |
| 6060 | 3 | `public static double researchX(int month, int first, int last, double plotWidth)` | Where a month stands across a plot (ResearchScreen.xOf()). |
| 6065 | 11 | `public List<double[]> researchDots()` | Every dot of the Found page's timeline, in the order drawn: {its left, top, width and height in its pane, then the pane's width and height}. |
| 6078 | 3 | `public static String flagCounts(int decisions, int discoveries)` | A flag's head counts, decisions and discoveries apart (TimeChart.flagCounts()). |
| 6083 | 3 | `public static String flagColour(String kind)` | The colour a flag of this kind is drawn in (TimeChart.flagColour()). |
| 6088 | 3 | `public static List<ham.citybuildersim.DecisionLog.Entry> decisionsInView(List<ham.citybuildersim.ChartModel.Flag> flags, int fr...` | The decisions of a window of flags, newest first, a discovery's left out (HistoryScreen.decisionsInView()). |
| 6093 | 3 | `public static int decisionsIn(ham.citybuildersim.ChartModel.Flag flag)` | How many decisions a flag holds, its discoveries left out (HistoryScreen.decisionsIn()). |

### THE HANDS THE KP6 HARNESS ADDS (KP6, slice D): what Trade counts up, and the width of its charts (lines 6097-6187)

| line | len | member | says |
|---:|---:|---|---|
| 6102 | 7 | `private static String headOf(VBox cell)` | The head word of a limit cell (Pieces.limitCell): its first child's words, whether that is a label or a row that starts with one. |
| 6111 | 8 | `public List<Label> tradeFigures()` | The two figures of Trade's strip that count up from last month's when a month lands: SOLD ABROAD's and BOUGHT ABROAD's, in that order (empty when the page has no such cells). |
| 6124 | 13 | `public String[][] tradeWords()` | The words the strip's two counted figures read, from the model as the screen reads them (TradeScreen.countFrom): {SOLD ABROAD, BOUGHT ABROAD}, each {last month's, this month's}; last month's is null while History hold... |
| 6139 | 7 | `public List<Pieces.MirrorRows> tradeBars()` | The mirror-row pictures on the page (the bars of what the city bought and sold abroad), in the page's order: the ones that grow out of their axis when a month lands. |
| 6148 | 8 | `public java.util.Map<Node, Tooltip> tooltips()` | Every tooltip on the page by the node that carries it, by identity: Kept.tip keeps a node's own tooltip from draw to draw, Tooltip.install on a draw's node makes a new one each time. |
| 6158 | 5 | `public java.util.Set<Node> nodesOnPage()` | Every node on the page, by identity. |
| 6165 | 7 | `public List<String> policyPayers(String tax)` | The keys of a tax's payers that show a row with a dial of their own (a payer's fold is "payer:" and its key), in the ranking's order: the first is the row at the top. |
| 6174 | 4 | `public String[] hunger()` | What WHO GOES WITHOUT (Pieces.whoGoesWithout) says now: {its figure's words, whether the door to the shops is "drawn" or "not drawn"}. |
| 6180 | 7 | `public List<double[]> chartWidths()` | Every time chart on the page with the width of the box it sits in: {the chart's width, the box's width}, in the page's order. |

### THE CLOCK ON EVERY RAIL SCREEN (KP7, slice D): the window's count of screens rebuilt in place, what the clock does after (lines 6188-6496)

| line | len | member | says |
|---:|---:|---|---|
| 6194 | 3 | `public int rebuiltInPlace()` | How many draws rebuilt the screen on show in place - the same screen drawn again with its page emptied - since the window was made (UserInterface.rebuiltInPlace). |
| 6199 | 3 | `public void clockRedraw()` | What the clock does after a month lands: the screen on show drawn again by its own redraw (UserInterface.redraw(), the call the clock's drawPaced() makes). |
| 6204 | 3 | `public String screenShowing()` | The name the screen on show gives the window: the one its show method passes to clearMenu() or keepMenu(). |
| 6213 | 11 | `public int[] rebuildProbe()` | The condition that moves rebuiltInPlace, caused: a page drawn the old way (clearMenu() and a page put in the menu column) twice under one name, then People shown through its real show method, an arrival from that name. |
| 6226 | 20 | `private Kept.Pool poolOnShow()` | The pool of the screen on show, by the name it gives the window, or null for a screen this does not know (a page drawn the old way, a menu). |
| 6251 | 4 | `public int[] drawnOnShow()` | The nodes the last kept draw of the screen on show made new and handed back: {made, kept}, or null where the screen on show draws through no pool this knows. |
| 6257 | 4 | `public void showLand()` | The land office shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 6263 | 4 | `public void showServices()` | The Services tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 6269 | 6 | `public Page withHome(Page p, String name, Runnable more)` | The page `p` under a name of the harness's own, with `more` run after its home as well: the harness's state on top of what the page opens on (a cell open, the measures column unfolded). |
| 6281 | 20 | `private String hoverLook(java.util.function.Supplier<Node> target, Runnable redraw) throws Exception` | The pointer put over the node `target` finds, the page drawn kept again (`redraw`), and the node looked at; then the pointer taken off and the page drawn again (the same as hoverKept(), for a node the kinds there do n... |
| 6309 | 29 | `public int[] canvasPixels()` | The page's canvases as one picture, in the order the page holds them, one under another ({width, height, then the pixels}, KeptCheck.alike()'s form; the empty part of a narrower canvas's row is nought): what no signat... |
| 6340 | 4 | `private Node rankingsLine()` | The first measure line on the Rankings tab's measures column that is not the one shown (the shown one is lit and has no hover): an HBox with a mouse-entered and a mouse-exited. |
| 6346 | 3 | `public String hoverRankingsLine(Runnable redraw) throws Exception` | The Rankings tab's measure line under the pointer: hoverKept()'s test, on the first line that is not lit (see hoverLook()). |
| 6351 | 3 | `private Pane rankingsRows()` | The table's picture (the rows are painted on canvases, with one region under them for the row the pointer is over), or null. |
| 6361 | 29 | `public String hoverRankingsRows(Runnable redraw) throws Exception` | The pointer moved over the first row of the Rankings table that lights under it, the page drawn kept again (`redraw`): the picture is the same node and the same row is lit, with no mouse-moved sent (a pointer that has... |
| 6396 | 22 | `public String rankingsRowsCursor(Runnable redraw) throws Exception` | The table's picture drawn kept once more, the city unchanged (KP2b): how many times its cursor was written by the draw, and the cursor after it. |
| 6420 | 4 | `private ScrollPane rankingsScroller(Pane rows)` | The scroller the table's picture sits in, or null. |
| 6433 | 51 | `public String hoverRankingsScroll(Runnable redraw) throws Exception` | The pointer over a row of the Rankings table while the page scrolls under it (KP2b): a wheel scrolls the page, the rows move under the pointer, and JavaFX sends the table no mouse-moved (it re-picks at a pulse and sen... |
| 6486 | 10 | `private static String bandNow(Pane rows, Region lit, double sceneY, boolean[] lights, double before)` | The band against the row under a pointer at this place in the scene: null when it is lit on that row (or not lit, where that row does not light), else the difference. |

### THE RANKINGS TAB (KP7, slice B): the tab as it opens, kept and built new, the hands on what reshapes it (a board, the... (lines 6497-6703)

| line | len | member | says |
|---:|---:|---|---|
| 6508 | 15 | `public Page rankings()` | The Rankings tab as a Page, as the screen draws it from its pool: it opens on GDP and the full list, Real world 2025 in the real US dollar, per year and at this month's rate, the first six measures pinned, nothing fol... |
| 6525 | 5 | `public static List<String> rankingsMeasures()` | The measures of the file, by their key, in the file's order: the ones the tab can show. |
| 6532 | 4 | `public static boolean rankingsSourced(String key)` | Whether the measure ranks on Real world 2025 against real places (false: only the player's cities rank on it). |
| 6538 | 3 | `public static List<String> rankingsBoards()` | The boards, by name: Real world 2025 and Your world. |
| 6543 | 3 | `public static List<String> rankingsMoneys()` | The moneys, by name: the city's, the game's US dollar and the real one. |
| 6548 | 3 | `public static List<String> rankingsPrices()` | The prices, by name: per year and static. |
| 6553 | 3 | `public static List<String> rankingsConverts()` | The conversions, by name: this month's rate, constant 2015 and PPP. |
| 6558 | 3 | `public static List<String> rankingsFilters()` | The filters of the table, by name: All, Nations, Cities, Your size and Your cities. |
| 6562 | 5 | `private static List<String> enumNames(Enum<?>[] values)` |  |
| 6569 | 3 | `public boolean rankingsHasNations()` | Whether the city has nations of its own, so that Your world is a board it can show (else the screen draws Real world 2025 in its place). |
| 6574 | 3 | `public void rankingsMeasure(String key)` | The measure shown, by its key, as a line on the measures column or a pinned rank on the card would show it. |
| 6579 | 4 | `public void rankingsBoard(String board)` | The board picked, by name, as its chip would (the money, the prices and the conversion as they are). |
| 6585 | 4 | `public void rankingsMoney(String money)` | The money picked, by name, as its chip would. |
| 6591 | 4 | `public void rankingsPrice(String prices)` | The prices picked, by name, as its chip would (they move only the saved cities' rows, and are locked in other cases). |
| 6597 | 4 | `public void rankingsConvert(String convert)` | The conversion picked, by name, as its chip would. |
| 6603 | 3 | `public void rankingsFilter(String filter)` | The filter picked, by name, as its chip would. |
| 6608 | 3 | `public void rankingsAround(boolean around)` | Full list or Around you, as its chip would put it. |
| 6613 | 3 | `public void rankingsAtAge(boolean atAge)` | Your cities at Now (false) or Your age (true), as its chip would put it. |
| 6618 | 3 | `public void rankingsBrowseAll(boolean all)` | The measures column folded to the pinned and the group shown (false) or opened on every group (true), as "Browse all" would put it. |
| 6623 | 4 | `public void rankingsPin(String key, boolean on)` | A measure pinned or unpinned, by its key, as the pin on its line would. |
| 6629 | 3 | `public void rankingsDrawer(String place)` | A place's drawer opened, by its id (a nation's or a region's in the file, "city", or a saved city's "saved:" and its slot), as its row or a neighbour on the card would; null closes it. |
| 6634 | 14 | `public List<String> rankingsDrawers()` | The ids a drawer can be opened on: the city, the file's first nation and first region, and the saved cities the screen has read. |
| 6653 | 5 | `public boolean rankingsSaveSlot10()` | The city saved into slot 10 of the folder it plays in, so that the Your cities board has a row to read. |
| 6660 | 3 | `public void rankingsRead()` | A read of the saved cities started on the screen's worker, as an entry to the tab starts one: its answer comes back through the FX thread (see rankingsReadLanded()). |
| 6665 | 4 | `public boolean rankingsReadLanded()` | Whether a read has landed: none is on the worker and the screen holds a snapshot. |
| 6671 | 4 | `public String rankingsSavedLeft()` | What the screen's snapshot left off the board, by why (SavedCities.left()), or "no snapshot" before a read has landed (FB6, KS1-Saved's trace). |
| 6677 | 4 | `public String rankingsReadState()` | The read's state on the screen, for a read that has not landed: on the worker or not, and a snapshot held or none. |
| 6683 | 4 | `public int rankingsSavedOnBoard()` | How many saved cities the screen's snapshot puts on the board (0 before the first read has landed). |
| 6689 | 3 | `public void rankingsUnread()` | The snapshot of the saved cities let go, as a tab not yet entered has it ("Your cities (reading...)" and no saved row). |
| 6694 | 4 | `public void showRankings()` | The Rankings tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 6700 | 3 | `public void forgetRankings()` | The Rankings tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. |

### HOUSEHOLD MONEY (KP7, slice A): People's second page, kept and built new, the hands on what reshapes it (the view, a ... (lines 6704-6822)

| line | len | member | says |
|---:|---:|---|---|
| 6711 | 3 | `public Page householdMoney()` | Household money as it opens: no cell open, the matrix on Left over, the open books on The flow, the city's month's statement folded. |
| 6716 | 14 | `public Page householdMoney(String name)` | ...under a name of the harness's own. |
| 6732 | 3 | `public static List<String> householdViews()` | The matrix's three views, in the switch's order: Left over, Net worth, Months of cover (UX20: they were One household and All of them before the matrix). |
| 6737 | 3 | `public void householdView(String view)` | The view picked, as the switch's chip would put it (the next draw shows it). |
| 6746 | 16 | `public List<String> householdCells()` | The cells of the grid that can be opened on the city as it is, by the key the grid opens them under, in the grid's order: a family's cell in each adult stage ("tier:SHAPE", the young append ":YOUNG"), then the rows be... |
| 6764 | 4 | `public void householdCell(String key)` | A cell of the grid opened by its key (see householdCells()), or none ("" - the quiet books), as a click on it would (the next draw shows it). |
| 6770 | 3 | `public String householdOpenCell()` | The cell the grid has open now: a draw closes one whose households have gone, so this is the answer after a draw. |
| 6775 | 3 | `public void householdStatement(boolean open)` | The city's month's statement ("the month as a statement") opened or closed, as a click on its toggle would. |
| 6780 | 7 | `public void householdDebt(String tier, String stage, boolean adult, boolean annual)` | HC2's visible debt-survey filters, with its comparison opened as its details chip does. |
| 6792 | 4 | `public void householdColumnWidth(double width)` | The menu column laid out `width` wide (its side padding takes the rest of WIDTH) or, for 0 or less, at WIDTH again: the books sit beside the grid from PeopleScreen.BESIDE and stack under it below that. |
| 6798 | 7 | `public Boolean householdBeside()` | Whether the open cell's books sit beside the grid on the page as laid out, or null when the page has no books pane. |
| 6807 | 4 | `public void showHousehold()` | Household money shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). |
| 6813 | 3 | `public void forgetHousehold()` | Household money forgotten, as another city opened would leave it: nothing kept (People's page too, which shares the screen's forget()). |
| 6818 | 4 | `public ScrollPane householdScroller()` | The window's scroller used by Household money's real redraw (HS3). |

### THEIR HOMES (HO5): what Household money's section and Lending's two cards of the families say of the city now, read a... (lines 6823-6867)

| line | len | member | says |
|---:|---:|---|---|
| 6828 | 5 | `public List<String[]> homeFigures()` | THEIR HOMES' four figures as the screen says them of the city now (PeopleScreen.homeFigures over HousingView.homes()): each one's label, value and note. |
| 6835 | 7 | `public List<String[]> homeStageWords()` | THEIR HOMES' stage rows as the screen says them of the city now: each row's name and what it says at its right (PeopleScreen.stageWords). |
| 6844 | 4 | `public List<String> homeSentences()` | THEIR HOMES' two sentences as the screen says them of the city now: the owners' book (PeopleScreen.ownersBook), then the month's movers (movingOn). |
| 6850 | 8 | `public List<String> shownWords()` | Every word on the page on show, in the page's order (a Labeled's text, a Text's), as a reader of the page would meet them. |
| 6860 | 7 | `public Node shownNode(String words)` | The first node on the page on show that says exactly these words, or null. |

### UX20 (H-A2): PEOPLE'S HEAD, ALARMS AND GROUPS; HOUSEHOLD MONEY'S MATRIX, ITS SWITCH, AND THE BOOKS OF A HOUSEHOLD OR ... (lines 6868-7048)

| line | len | member | says |
|---:|---:|---|---|
| 6886 | 25 | `public java.util.Map<String, Node> peopleParts()` | People's kept parts as the page draws them now, by name and in the page's order: "head" (the head card), "alarm:KIND" for each alarm row the page draws (or "alarm:well" for its one line when nothing is wrong), then ea... |
| 6913 | 1 | **type** `public record GridCell(int row, int column, int span, Node node, String words)` | One child of the matrix's grid: where it sits (and how many columns it spans: a band's head spans the row), the node, and the words on it and under it. |
| 6916 | 10 | `private javafx.scene.layout.GridPane matrixGrid()` | The matrix grid ("every household" is its foot row's name), or null when the page has none drawn. |
| 6928 | 16 | `public List<GridCell> householdMatrix()` | Every child of the matrix's grid in the grid's order (row, then column): heads, row names, cells and the foot; empty when the page has no matrix. |
| 6949 | 20 | `public static java.util.Map<String, GridCell> householdMatrixByName(List<GridCell> cells)` | The matrix's children by what they are rather than where they sit: "band / row name / column", the band being the head that spans the row above them (rows come and go with the households, so a row's place moves while ... |
| 6971 | 5 | `public List<javafx.scene.control.Button> chips(String...names)` | The chips of a two-way strip by their words, in the order asked; a chip the page does not show is null in its place. |
| 6978 | 3 | `public List<javafx.scene.control.Button> householdSwitch()` | The matrix's switch: Left over, Net worth, Months of cover. |
| 6983 | 1 | `public static String leftViewName()` | The words of the matrix's three views and of the books' two halves, as the page's chips say them. |
| 6985 | 1 | `public static String worthViewName()` |  |
| 6986 | 1 | `public static String coverViewName()` |  |
| 6988 | 1 | `public static String flowHalf()` |  |
| 6990 | 1 | `public static String statementHalf()` |  |
| 6993 | 3 | `public List<javafx.scene.control.Button> booksSwitch()` | The books' switch: The flow, The statement. |
| 6998 | 11 | `public static String lit(List<javafx.scene.control.Button> chips)` | The words of the chip a strip lights (its chosen chip has the accent edge), or null when none is lit or a chip is missing. |
| 7011 | 3 | `public String householdMatrixView()` | The selected view of the matrix, as the screen holds it. |
| 7016 | 3 | `public boolean householdStatementHalf()` | Whether the open books show the statement half, as the screen holds it. |
| 7021 | 3 | `public void householdBooksHalf(String half)` | The books' half picked, as a click on its chip would put it (the next draw shows it): "The flow" or "The statement". |
| 7026 | 8 | `public List<String> householdTiers()` | The keys a tier's books open under, one per tier with households ("tier:" and its row), as a click on a tier's head would open them. |
| 7036 | 5 | `public VBox householdBooks()` | The open books' card: the column that holds the switch of the two halves, or null when no household's or tier's books are open on the page. |
| 7043 | 5 | `public static List<Node> nodesUnder(Node root)` | A node and every node under it (the harness's own count of what a draw handed back). |

### THE CONSTRUCTION TAB AND THE SPEED'S READING (UP7) (lines 7049-7218)

| line | len | member | says |
|---:|---:|---|---|
| 7062 | 6 | `public double drawFrameKept(boolean inCity, boolean open)` | The tab drawn kept, from its pool (the first draw makes every node): the draw's own milliseconds. |
| 7070 | 3 | `public boolean frameOpen()` | Whether the construction panel is open now, as the tab's click leaves it. |
| 7075 | 3 | `public int[] frameCounts()` | The nodes the last draw made new and handed back: {made, kept}. |
| 7080 | 3 | `public List<Node> frameKids()` | The tab's boxed nodes, in order: the same objects from one kept draw to the next. |
| 7085 | 3 | `public Node tab()` | The construction tab, made once. |
| 7090 | 3 | `public Label tabCount()` | The tab's count (the kinds of building on site). |
| 7098 | 7 | `public void showFreshFrame(boolean inCity, boolean open) throws Exception` | The tab built new in place of the kept one - the pool swapped for an empty one, so every node is made again, as every redraw did before UP7 - and laid out. |
| 7107 | 8 | `public void restoreKeptFrame() throws Exception` | The kept nodes and pool back where they were, and laid out. |
| 7117 | 3 | `public double[] framePasses() throws Exception` | The scene's CSS and layout, as a frame's pulse runs them: {CSS ms, layout ms}. |
| 7122 | 5 | `public List<String> frameSignature()` | The tab's signature, a line a node (see signature()); the box itself is signed too: its style, its tooltip, its handlers. |
| 7129 | 3 | `public int[] framePixels()` | The tab's pixels, as pixels() gives them. |
| 7134 | 3 | `public String spoilFrame()` | The tab's count made wrong by hand: the first label with a digit gets a "9" in front (see spoil()); what it said, or null. |
| 7142 | 3 | `public Sets frameSets(boolean inCity, boolean open)` | A second draw of the tab, the city unchanged, with a listener on every node of it (redrawSets): what it wrote. |
| 7147 | 3 | `public void pace(ClockPace pace)` | The header's pace swapped for this one: a ClockPace on a clock KeptCheck moves by hand puts the speed's reading in a known state. |
| 7152 | 3 | `public static double[] speedRungs()` | The speed ladder's rungs, in times real speed, lowest first: the index speed(int) takes. |
| 7157 | 3 | `public static String speedWords(int rung)` | A rung's words as the header writes them ("0.25×", "50×"). |
| 7162 | 3 | `public Label speedLabel()` | The header's speed reading, kept: the same label from one draw to the next. |
| 7167 | 3 | `public double speedWidth()` | The one width the reading holds, as the window measures it. |
| 7172 | 3 | `public void paintSpeed()` | The reading repainted in place, as the clock does between redraws. |
| 7177 | 3 | `public static double speedTextWidth(String text)` | A string's width in the reading's own font (the figures' face, 11 px), as the window measures the reading's widest text. |
| 7182 | 4 | `public boolean speedClipped()` | Whether the reading's words are cut short: the text its skin draws is not the text it was given. |
| 7191 | 12 | `public double[] speedOldWay(String text) throws Exception` | A label made as the reading was before UP7 - min width 34, the same style, this text - laid out alone on a scene of its own, as a row lays it out: {its width, its preferred height}. |
| 7205 | 3 | `public double speedHeight()` | The reading's preferred height, as laid out. |
| 7210 | 3 | `public Sets speedSets(Runnable draw)` | What the reading and the nodes round it wrote while `draw` ran, by redrawSets (the header's second draw, or paintSpeed()). |
| 7215 | 3 | `public double headerChildX(int i)` | The x of the header's i-th child, as laid out. |

### FB2: THE CAUSAL FIXTURES OF THE REPAIRS (KL1, KS1-UI, BF1-K) (lines 7219-7951)

| line | len | member | says |
|---:|---:|---|---|
| 7230 | 6 | `private Pane probeHost(Node n, double w, double h)` | A node on a scene of its own, themed as the bench's pages are, so that its CSS and layout can be run. |
| 7238 | 4 | `private Pane probeFixed(Region n, double w, double h)` | ...with the node left to be sized by hand: a plain Pane autosizes its managed children to their preferred sizes at every layout. |
| 7243 | 5 | `private static List<String> signLines(Node n)` |  |
| 7250 | 2 | **type** `public record BlankLabels(String name, List<List<String>> signatures, boolean rendered, boolean identities,...` | FS5H: actual native signatures through rendered words, empty words, an unchanged draw and raw CountUp text return. |
| 7253 | 54 | `public List<BlankLabels> blankLabelsProbe() throws Exception` |  |
| 7308 | 16 | `private static Node blankLabelNode(int kind, boolean blank, javafx.scene.text.Text graphic, java.lang.reflect.Method schedule)` |  |
| 7325 | 10 | `private Pane blankLabelHost(Node node, boolean scroll)` |  |
| 7336 | 3 | `private static void blankLabelPasses(Pane host) throws Exception` |  |
| 7341 | 3 | `private static ham.citybuildersim.Buyback.Result ladderQuote(double scale, boolean taken)` | A quote of the buyback ladder: six slices of Buyback.Holder's four, their faces times `scale`, the face taken (when `taken`) too. |
| 7346 | 10 | `private static ham.citybuildersim.Buyback.Result ladderQuote(double scale, boolean taken, int only, double add)` | ...with `add` more face on slice `only` (none: -1). |
| 7364 | 29 | `public int[] ladderProbe() throws Exception` | KL1: a kept BuybackLadder told a quote and then the same quote with every face moved by 1.4e-8 of itself (what GW1's city moved them by in months 2 and 6 with nothing typed), with nothing taken and with part of it tak... |
| 7399 | 21 | `public List<List<String>> headerTileProbe() throws Exception` | KS1-UI: a header tile told the same words at widths that make it show its longest wording, then the next, then the shortest, and back (the RATE tile's "D$1,000,000,000.00 per US$" at the rate's ceiling is the longest ... |
| 7426 | 20 | `public List<List<String>> segmentBarProbe() throws Exception` | HW1's Your rate, mended under KS1-UI: a SegmentBar whose dial tick is named when the rate is away from the dial and not when it is near (FinancesScreen.realCard's `near ? |
| 7452 | 43 | `public int[][] partnersChartProbe(int levels) throws Exception` | BF1-K: Partners' chart told where the next buyers join, then other places (a fraction of a pixel on), then the first again: for each telling, how the kept chart's picture and a chart built new's, told the last, part -... |
| 7501 | 25 | `public List<List<String>> fundRowsProbe() throws Exception` | BF1-K: Fund Search's rows told securities whose price, move and held words come and go (a bond has a price and none held, a share held has both...) at the same places, as FP1's rows are kept in their place when the ma... |
| 7527 | 9 | `private static Node foundRows(FundScreen fs, Game g, String[][] state)` |  |
| 7538 | 2 | **type** `public record GutterProof(boolean controls, boolean dimensions, boolean pixels, boolean retained, boolean u...` | The independently caused native gutter boundary, including both prior scrollbar histories. |
| 7541 | 7 | **type** `private static final class GutterGraph` |  |
| 7549 | 2 | **type** `private record GutterShot(List<String> signature, int[] pixels, Bounds viewport, Bounds page, double conten...` |  |
| 7553 | 75 | `public GutterProof governmentGutterProbe() throws Exception` | An isolated bench calls the real frameOver; controls alone replace its policy with AS_NEEDED. |
| 7629 | 25 | `private void gutterDraw(GutterGraph graph, String text, double height, ScrollPane.ScrollBarPolicy control, Method frameOver, ja...` |  |
| 7655 | 3 | `private static void gutterFill(Region filler, double height)` |  |
| 7659 | 7 | `private GutterShot gutterShot(GutterGraph graph)` |  |
| 7668 | 1 | **type** `public record RowsProbe(List<List<String>> signatures, int[] made, int[] madeAgain)` | KS1-Gov's probe: what each state's draw made new and what its unchanged redraw made, and the page's signature, kept beside built new. |
| 7678 | 33 | `public RowsProbe governmentRowsProbe() throws Exception` | KS1-Gov: the pieces the Government Overview's lines come and go in - the ring's arcs and its key's rows (a slice a line), the bridge's steps (a step a line, the ones at nothing left out) and the treasury statement's r... |
| 7718 | 2 | **type** `public record WalkAxisMove(double fromAxis, double keptAxis, double freshAxis, String signatureDifference, ...` | KPZ1's probe of one move: a waterfall's rows kept from one walk and handed another, beside the other walk built new - where the axis stood after the first walk, the kept axis's translateX and the fresh one's, the firs... |
| 7722 | 1 | **type** `public record WalkAxisProbe(WalkAxisMove neverBelow, WalkAxisMove zeroRange, WalkAxisMove control, WalkAxis...` | KPZ1's probe: a walk below zero kept and handed one that never is and a zero range, each beside the walk built new, and the two controls that do part. |
| 7725 | 1 | **type** `private record WalkSame(String signature, String bits, String bounds, boolean pixels)` | What one comparison of a kept waterfall page with one built new found: signature, bits, bounds, pixels. |
| 7746 | 5 | `public WalkAxisProbe walkAxisProbe() throws Exception` | KPZ1: the Bank's Profit page draws a waterfall's rows (WalkRows) whose one-pixel axis stands at the walk's zero line. |
| 7753 | 4 | `private static List<Pieces.Step> walkOf(double takings, double costs)` | A walk of the names every month has - takings, costs, the profit as a total - the takings and the costs in units of WALK_UNIT. |
| 7758 | 3 | `private static Node walkPage(List<Pieces.Step> steps)` |  |
| 7762 | 30 | `private WalkAxisMove walkAxisMove(List<Pieces.Step> from, List<Pieces.Step> to, List<Pieces.Step> built, boolean nudge) throws ...` |  |
| 7793 | 4 | `private static WalkSame walkAgainst(Pane kept, Pane fresh)` |  |
| 7799 | 6 | `private static String lineDifference(List<String> kept, List<String> fresh)` | The first line of a signature that parts from the other's, both told, or how many lines each has; null where the two are one. |
| 7807 | 5 | `private static Region walkAxisOf(Node n)` | The one-pixel axis of a waterfall's first row: the first region under the node that is styled in the axis's edge colour. |
| 7813 | 10 | `private static Region findWalkAxis(Node n)` |  |
| 7828 | 19 | `private static String bitDifference(Node kept, Node fresh, String path, int at, boolean bounds)` | The first node, walked in one order through two trees, whose look and size (or, for bounds, its boundsInParent) parts from the other's by a bit of a double (-0.0 is not 0.0), as "path property kept against built new";... |
| 7848 | 13 | `private static double[] bitsOf(Node n, boolean bounds)` |  |
| 7862 | 16 | `private static Node governmentRows(String[] lines, String[] steps)` |  |
| 7890 | 19 | `public int[] parkedCullProbe()` |  |
| 7911 | 2 | **type** `public record LadderQuantum(double quantum, double tinyPx, double bigPx, boolean tinyKept, boolean tinyEqua...` | KL1's quantum probe: what a face's drift does to a bar, against the picture's own quantum. |
| 7919 | 32 | `public LadderQuantum ladderQuantumProbe() throws Exception` | KL1: one holder's face moved so that its bar moves by a hundredth of a pixel (under FinancesScreen.BuybackLadder.PIXEL_QUANTUM: the ladder is the picture it was, the nodes it held) and by half a pixel (over it: it is ... |

