# ConstructionScreen.java - 1,678 lines · 77 methods · 12 constants · interface

`ham/citybuildersim/ui/ConstructionScreen.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The construction page (0.7.22; one page in the panel since UX23): the builders in four figures, the queue on a
> gauge of its own, every site once in one list with its order, its crews, its finish on a time line the sites
> share and its money, and the player's hand on it - priority, rush, foreign crews, cancel, restart - and Pull
> down, where the city's buildings come down and a business's or a landlord's are bought out first.
> 
> WHY. Jerus, on the play-through of 0.7.19: "whats getting built and all,
> and what you already are building, and like not just a blue loading
> screen" - the right panel's list of progress bars was all a player had -
> and then "not only repirotize and cancel but also destroy buildings, like
> you yourself destroy buildings". Built to the mockups he saw
> (Construction.dc.html, Demolish.dc.html); every figure the mockups left
> in brackets is the model's, read through its public getters: the plan
> the month will apply (BuildingManager.plan()), each site's months left at
> its pace (Game.sitePaceMonths(), ASH1), and the quotes (Game.quoteDemolition(),
> quoteBuyOut(), quoteRestart()). The rules and their sources are
> ConstructionControl's; the page says them in a line and an (i). Since
> 0.7.129, while the dead wait and the city's death care is served first
> (BuildingManager, DEATH CARE FIRST WHILE THE DEAD WAIT), the plan's own
> line says so under the caption, and the arrows move a site within its
> group - the death care at the top, the rest below - never across. Since
> 0.7.130, while a depot on site would be starved by the crews' rule the
> builders build it first, off the top of their month, and the death care
> beside it at the same priority
> (BuildingManager, THE BUILDERS' OWN DEPOTS FIRST): the plan's line says
> that instead, and a depot of the city's own heads its order with the
> death care. UX23 (mockup 10): the page went into the panel; Sites and Timeline, which drew
> the same sites twice, are one list with each site's finish a bar on one time line; Demolish is
> Pull down, a level of its own that the head opens (the map card's Pull down is a later slice's).
> The old names still land: "Timeline" on the list, "Demolish" on Pull down (homeOf()).
> 
> Reached from the right panel's "Open" and from Build's head; a build
> card's "N on site", or a site's name on the right panel, opens it at that
> site. The cancel, the demolition and the buy-out ask first, with the
> money in the dialog (UserInterface.confirm()).

**Uses:** [Palette](Palette.md) (189), [Kept](Kept.md) (171), [Game](Game.md) (35), [Formats](Formats.md) (26), [ConstructionControl](ConstructionControl.md) (22), [BuildingsTemplate](BuildingsTemplate.md) (19), [BuildingManager](BuildingManager.md) (17), [PanelPieces](PanelPieces.md) (8), [BuildingsStacks](BuildingsStacks.md) (4), [BuildersShort](BuildersShort.md) (4), [BuildingLook](BuildingLook.md) (4), [LandManager](LandManager.md) (4), [UserInterface](UserInterface.md) (3), [Sectors](Sectors.md) (2), [Icons](Icons.md) (2), [Pieces](Pieces.md) (2), [SafetyType](SafetyType.md) (2), [BuildScreen](BuildScreen.md) (1), [BusinessInvestment](BusinessInvestment.md) (1), [Ports](Ports.md) (1), [PageDock](PageDock.md) (1), [EducationType](EducationType.md) (1), [CareType](CareType.md) (1), [Sector](Sector.md) (1)

**Used by (9):** [AlertsBench](AlertsBench.md), [ConsoleBench](ConsoleBench.md), [ConstructionBench](ConstructionBench.md), [Frame](Frame.md), [KeptBench](KeptBench.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [PagePictures](PagePictures.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 180 | THE BUILDERS: what they do a month, everything owed on site, the |
| 246 | THE QUEUE: its own gauge - one bar from nothing, the queue now marked |
| 429 | THE SITES |
| 1077 | PULL DOWN: the city's buildings by kind, the businesses' and the |
| 1431 | THE CONFIRMATIONS, with the money in them (UserInterface.confirm()). |
| 1590 | THE PIECES this page is drawn with. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 62 | `ConstructionScreen.SCREEN` | `"showConstruction"` | The screen's name, for clearMenu() and the rail (the Build tab owns it). |
| 65 | `ConstructionScreen.LIST` | `"Sites", PULL_DOWN = "Pull down"` | The page's two levels (UX23): the list of sites, which is the page, and Pull down; the old tab names are homeOf()'s. |
| 68 | `ConstructionScreen.AWAY` | `"× Pull down"` | What the path line's button reads while Pull down is docked beside the panel (UX23, slice 18): it puts it away. |
| 71 | `ConstructionScreen.PULL_DOCK` | `"construction-pull-down", STAGED_DOCK = "construction-pull-down-staged"` | The dock's page keys (PageDock.show; the Kept scopes of its cards are keyed by it): Pull down's picker, and its staging card, each its own, since two states never share a scope (KeptCheck 42). |
| 79 | `ConstructionScreen.ROW` | `"construction.row", GROUP = "construction.group", HEAD = "construction.head",...` | What the page's nodes carry for a bench to read them by (Node.getProperties()): a row's site and its group, a group's head, a payer's tag, a finish bar's months, a mark's months. |
| 254 | `ConstructionScreen.GAUGE_PAST` | `1.2` | How far past the farther of its two ticks and the queue the gauge's bar runs, as a multiple of it: so neither tick nor the queue sits on the bar's end. |
| 328 | `ConstructionScreen.BAR_BAND` | `10` | How tall the page's bars are: the gauge's queue and each site's and stopped shell's progress. |
| 337 | `ConstructionScreen.Gauge.TOP` | `18, ROW = 14, GAP_BELOW = 6, APART = 6` |  |
| 442 | `ConstructionScreen.FINISH_W` | `150, MONEY_W = 92, ICON = 32` | The widths, in pixels: a site's finish bar on the shared time line, its money, and the building's icon. |
| 445 | `ConstructionScreen.TIMELINE_MAX` | `600` | The longest the time line runs, in months: fifty years; a site later than that runs off its end. |
| 1436 | `ConstructionScreen.PAVING_WORDS` | `"%,d paving · no stop"` | The Paved Road site's words while it paves gravel roads (0.7.70), where Cancel would be: how many, and that it runs on. |
| 1439 | `ConstructionScreen.PAVING_TIP` | `"Some of these Paved Roads pave gravel roads, which carry their traffic until...` | ...and why. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 83 | `private final UserInterface ui` |  |
| 88 | `String tab` | The open level - Sites (the list) or Pull down - kept for the session; the old names Timeline and Demolish are read as homeOf() reads them. |
| 91 | `String focus` | The site the page was opened at from a build card or the right panel's site name, drawn raised until another tab is opened. |
| 94 | `String pick` | Pull down's staging: what is picked - a template's name, or a shell's - and how many. |
| 95 | `boolean pickShell` |  |
| 96 | `long count` |  |
| 97 | `String filter` |  |
| 128 | `final Kept.Pool pool` | The Construction tab's kept nodes (Kept; study UP4, KP3): the page is drawn over them on each redraw, each level in a scope of its own. |
| 338 | `private final Region zone` |  |
| 339 | `private final Label nowSays` |  |
| 340 | `private double queue` |  |
| 651 | `private final List<Label> labels` |  |
| 652 | `private double axis` |  |
| 701 | `private final Region bar` |  |
| 702 | `private final Label end` |  |
| 703 | `private final List<Region> ticks` |  |
| 704 | `private double months` |  |
| 1089 | `private boolean docking` | Whether a card of the dock is being drawn: what the page lays for the page's width is laid for the dock's. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 59 | 1620 | **type** `final class ConstructionScreen` | The construction page (0.7.22; one page in the panel since UX23): the builders in four figures, the queue on a gauge of its own, every site once in one list with its order, its crews, its finish on a time line the sit... |
| 74 | 3 | `static String homeOf(String tab)` | Where a name of the page's old tabs lands (UX23): Demolish on Pull down, and Timeline, Sites and any other on the list. |
| 85 | 1 | `ConstructionScreen(UserInterface ui)` |  |
| 100 | 4 | `void show()` | The page, on the level it was left on. |
| 106 | 5 | `void showSite(String key)` | ...at one site, from a build card's "N on site" or a site's name on the right panel. |
| 113 | 7 | `void pullDownOn(BuildingsTemplate t)` | Pull down with a kind picked and staged, nothing pulled down (UX23: the map card's Pull down): the staging card asks Demolish before anything is. |
| 121 | 5 | `void showTab(String which)` |  |
| 131 | 3 | `void forget()` | A new city or a load: nothing of the last city's page is kept. |
| 136 | 7 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): nothing of it is picked to come down, and no site is open. |
| 144 | 5 | `private void draw()` |  |
| 156 | 23 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck, on the level the screen is on (the list or Pull down; an... |

### THE BUILDERS: what they do a month, everything owed on site, the (lines 180-245)

| line | len | member | says |
|---:|---:|---|---|
| 186 | 25 | `private VBox builders()` |  |
| 218 | 5 | `static double queueMonths(Game g)` | The queue in months: the model's months queued at home (BuildingManager.monthsQueued(), what the price of a point and the foreign crews' threshold are priced by), which the Building chip says too; NaN, "stalled", wher... |
| 225 | 5 | `static String queueWords(Game g)` | The Building chip's words for the queue, "14 mo": a whole month from ten, a tenth under; "" where nothing is queued or the builders are stalled (the page says so). |
| 232 | 13 | `private static String queueInfo(Game g)` | What the queue's (i) says. |

### THE QUEUE: its own gauge - one bar from nothing, the queue now marked (lines 246-428)

| line | len | member | says |
|---:|---:|---|---|
| 257 | 5 | `static double gaugeEnd(double queue, double knee, double foreign)` | The months the gauge's bar runs to: the knee and the half-premium months as the page always drew it, or past the farther tick and the queue if they reach beyond. |
| 263 | 57 | `private VBox queue()` |  |
| 336 | 92 | **type** `private static final class Gauge extends Pane` | The queue's gauge: one bar from 0, the queue marked now on it and two ticks - where a point's price starts to rise, and where the foreign crews come in (none when there is no foreign trade). |
| 342 | 21 | `Gauge()` _(in ConstructionScreen.Gauge)_ |  |
| 365 | 22 | `void set(double queue, double span, double kneeAt, double foreignAt, String colour, String nowWords, String kneeWords, String f...` _(in ConstructionScreen.Gauge)_ | The gauge's figures: the queue in months (NaN: stalled), the bar's end, the knee and the foreign crews' months (NaN: none), the fill's colour and the words. |
| 388 | 1 | `protected double computePrefWidth(double height)` _(in ConstructionScreen.Gauge)_ |  |
| 390 | 1 | `private double at(double months, double w)` _(in ConstructionScreen.Gauge)_ |  |
| 392 | 26 | `protected void layoutChildren()` _(in ConstructionScreen.Gauge)_ |  |
| 420 | 7 | `private void below(Label l, double x, double[] rowEnd)` _(in ConstructionScreen.Gauge)_ | A label under the bar, from x on (the bar's end: ending at it), on the first row it clears the last label of. |

### THE SITES (lines 429-1076)

| line | len | member | says |
|---:|---:|---|---|
| 448 | 7 | `static boolean citysByPayers(BuildingManager bm, String key)` | Whether a site is the city's by who pays for it (BuildingsStacks.payers()): a demolition, or every payer the City (and one with no contract counts as its own, as its tag always said). |
| 457 | 7 | **type** `record Groups(List<String> ordered, List<String> abroad, List<String> others)` | The sites' groups as the page lists them: the city's in the order its crews serve them, then its own that only the foreign crews are on, then the others. |
| 458 | 5 | `List<String> city()` _(in ConstructionScreen.Groups)_ |  |
| 465 | 8 | `static Groups groupsOf(BuildingManager bm)` |  |
| 474 | 78 | `private VBox sites()` |  |
| 554 | 7 | `private Label groupHead(String text, String kind)` | A group's head: its words, and the kind the bench reads it by. |
| 563 | 20 | `private VBox sitesTop(Game g, ConstructionControl control)` | The table's top: its caption, the (i) and, once an order is set, the way back to the crews' rule; a line on the crews' order under. |
| 585 | 36 | `private static String crewsInfo()` | What the sites' (i) says. |
| 623 | 13 | `private HBox headerRow(double axis)` | The header over the rows: the years of the shared time line over the finish bars, and what the money column is. |
| 638 | 7 | `static int[] marksOf(double axis)` | The marks of the time line, in years, for an axis of this many months: now, then every year (every 2, 5, 10 or 20 once the line is long) so that no more than five are written. |
| 650 | 44 | **type** `private static final class Years extends Pane` | The years written over the finish bars: now, +1 yr, +2 yr... |
| 654 | 8 | `Years()` _(in ConstructionScreen.Years)_ |  |
| 663 | 21 | `void set(double axis)` _(in ConstructionScreen.Years)_ |  |
| 685 | 8 | `protected void layoutChildren()` _(in ConstructionScreen.Years)_ |  |
| 700 | 49 | **type** `private static final class Finish extends Pane` | One site's finish: a bar from now to when it finishes at today's queue, on the axis every site's bar shares, with a hairline at each year; the city's in its blue and everybody else's in the business violet; a stalled ... |
| 706 | 11 | `Finish()` _(in ConstructionScreen.Finish)_ |  |
| 718 | 18 | `void set(double months, double axis, String colour)` _(in ConstructionScreen.Finish)_ |  |
| 737 | 11 | `protected void layoutChildren()` _(in ConstructionScreen.Finish)_ |  |
| 751 | 5 | `static String ordinal(int n)` | A place in a list, as the order says it: 1st, 2nd, 3rd, 4th, 11th, 21st. |
| 758 | 9 | `private static StackPane iconTile(BuildingsTemplate t)` | A building's icon in its tile: the building's own, or the crane's where the model has none for it. |
| 774 | 223 | `private Node siteRow(String key, int rank, int ranks, boolean city, BuildingManager.Plan plan, BuildingManager.Plan pace, doubl...` | One site on site: a stack or a demolition. |
| 999 | 5 | `private Label tag(String words, String colour)` | A payer's tag: its words in the group's colour, and the words the bench reads it by. |
| 1006 | 70 | `private Node shellRow(ConstructionControl.Shell shell)` | A stopped shell: what it holds, and Restart or Demolish. |

### PULL DOWN: the city's buildings by kind, the businesses' and the (lines 1077-1430)

| line | len | member | says |
|---:|---:|---|---|
| 1086 | 1 | `boolean docked()` | Whether Pull down is docked beside the panel (UX23, slice 18): its level is on and the panel is the form drawn; wide it is the page. |
| 1096 | 14 | `private void dockPullDown()` | Pull down docked: its head with the way it was reached ("Construction › Pull down") and a ×, and under it what the page is - the picker (the line, the find box, the kinds) or, once a kind is picked, its staging card i... |
| 1112 | 7 | `private void settlePick()` | A pick that has gone (the building came down, the shell was restarted) is let go. |
| 1120 | 33 | `private VBox pullDown()` |  |
| 1155 | 34 | `private void fillPicker(VBox list)` | The picker's rows: the city's own by kind, most first, then the businesses' and the landlords' for a buy-out, then the shells. |
| 1190 | 7 | `private Label listHead(String text, String kind)` |  |
| 1198 | 1 | `private Node pickRow(BuildingsTemplate t, long n, boolean shell)` |  |
| 1200 | 40 | `private Node pickRow(BuildingsTemplate t, long n, boolean shell, String name)` |  |
| 1241 | 13 | `private VBox stagingCard()` |  |
| 1256 | 124 | `private List<Node> pickedParts(BuildingsTemplate t, ConstructionControl.Shell shell)` | The staging card's parts for a pick: its head with the count, what it would do, the buttons, the rules. |
| 1382 | 20 | `private HBox rulesLine()` | The rules behind the card, a line and an (i). |
| 1403 | 7 | `private static String placesWord(BuildingsTemplate t)` |  |
| 1412 | 18 | `private HBox effect(String label, String value, String note, String tone)` | One line of the staging card: what, its figure, and a note under it. |

### THE CONFIRMATIONS, with the money in them (UserInterface.confirm()). (lines 1431-1589)

| line | len | member | says |
|---:|---:|---|---|
| 1442 | 13 | `private void confirmCancel(String key)` |  |
| 1460 | 21 | `private void confirmAbroad(String key)` | The city hands one of its sites to the foreign crews (FC2b): the card as the model strikes it now, said before it is paid. |
| 1483 | 5 | `private static String abroadTip(Game.AbroadCard card)` | What the Foreign crews button says it does (FC2b), from the card's own getters. |
| 1490 | 5 | `private static String againstHome(Game.AbroadCard card)` | The months abroad against the months at home, and the months saved (FC2b): "3 months against 10 months at home, 7 months sooner", or where home never finishes, that. |
| 1497 | 5 | `private static String wholeMonths(double months)` | The months the foreign crews' figures are worded in (FC2b): "1 month", "3 months", "never" for endless. |
| 1504 | 3 | `private static String soonerWords(double monthsSaved)` | The months a handover saves, as the card's caption says them: "3 months sooner", or "never done at home" where the wait at home is endless. |
| 1509 | 3 | `private static String plusMoney(double thousands)` | A sum the city pays over, with its plus (in thousands): "+$1.2M", and "-$40K" when it is a saving. |
| 1513 | 15 | `private void confirmDemolition(BuildingsTemplate t, long n, Game.DemolitionQuote q)` |  |
| 1529 | 19 | `private void confirmBuyOut(BuildingsTemplate t, long n, Game.BuyOutQuote q)` |  |
| 1549 | 18 | `private void confirmRestart(ConstructionControl.Shell shell)` |  |
| 1568 | 16 | `private void confirmShellDemolition(ConstructionControl.Shell shell)` |  |
| 1586 | 3 | `private void refused(String why)` | A hand the model refused, said where the player is looking. |

### THE PIECES this page is drawn with. (lines 1590-1678)

| line | len | member | says |
|---:|---:|---|---|
| 1595 | 6 | `static String payerLabel(Game g, String payer)` | Who placed an order, in the player's words: the city, the landlords, or the business by its name. |
| 1605 | 6 | `private static Label sectionCaption(String text)` | Kept (KP3): every node of the page comes through Kept (new outside a draw), and each helper sets what it sets on both sides of its conditions, so a label or a button handed back from another place is made what a new o... |
| 1612 | 6 | `private static Label head(String text)` |  |
| 1619 | 6 | `private static Label caption(String text)` |  |
| 1626 | 6 | `private static Label figureLabel(String text, String tone)` |  |
| 1635 | 9 | `private static Button action(String text, String tone, Runnable act)` | The chip and its tint are Pieces.chip() and Pieces.tint() since 0.7.27. |
| 1645 | 8 | `private static Label arrow(String glyph, boolean live, Runnable act)` |  |
| 1654 | 3 | `private static void tip(Node node, String text)` |  |
| 1658 | 10 | `private static Region cell(Node content, double width)` |  |
| 1669 | 9 | `private static Region grow(Node content)` |  |

