# PanelBench.java - 2,468 lines · 287 methods · 7 constants · interface

`ham/citybuildersim/ui/PanelBench.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The pages of a tab in the real window, in the panel and wide, read from outside for PanelPagesCheck (UX9): every
> page the walk draws (PagePictures), opened as the player opens it, and what a page must not do read off its nodes -
> a thing past the panel's side, words cut to "…", words over words, type too small to read.
> 
> <p>WHY. A page drawn in 560 px fails by being clipped, not by throwing, and a picture looked at once does not hold it
> so. The readings are the layout's own (each node's box in the scene after its pulses), so a page added to a tab is
> read the day it is added, with no list to keep.

**Uses:** [PeopleScreen](PeopleScreen.md) (108), [FrameBench](FrameBench.md) (86), [PagePictures](PagePictures.md) (67), [ServicesScreen](ServicesScreen.md) (29), [Money](Money.md) (26), [CityNeeds](CityNeeds.md) (12), [Palette](Palette.md) (11), [Kept](Kept.md) (11), [LandScreen](LandScreen.md) (11), [InfrastructureScreen](InfrastructureScreen.md) (9), [DebtStatistics](DebtStatistics.md) (9), [HouseholdAccounts](HouseholdAccounts.md) (8), [FamilyStructure](FamilyStructure.md) (8), [WageBand](WageBand.md) (7), [Pieces](Pieces.md) (7), [SankeyPane](SankeyPane.md) (7), [LandMap](LandMap.md) (7), [PanelPieces](PanelPieces.md) (6), [PageDock](PageDock.md) (6), [CareType](CareType.md) (5), [AdultStage](AdultStage.md) (5), [PayTier](PayTier.md) (5), [LandParcel](LandParcel.md) (5), [HouseholdDebtPanel](HouseholdDebtPanel.md) (3), [Game](Game.md) (2), [TimeChart](TimeChart.md) (2), [BuildScreen](BuildScreen.md) (2), [Currency](Currency.md) (2), [HouseholdBooks](HouseholdBooks.md) (2), [PolicyScreen](PolicyScreen.md) (2)... and 17 more

**Used by (3):** [DrawnEdgeCheck](DrawnEdgeCheck.md), [KeptCheck](KeptCheck.md), [PanelPagesCheck](PanelPagesCheck.md)

## Sections

| line | section |
|---:|---|
| 111 | WHAT A PAGE MUST NOT DO |
| 255 | WHAT A PAGE SAYS |
| 416 | Services > Utilities and Safety (UX9, slice A3) |
| 481 | Infrastructure (UX9, slice B1) |
| 555 | PEOPLE (batch UX9, slice C1a) |
| 736 | PEOPLE'S SECOND HALF (slice C1b): the households, the outside, the pool, the work |
| 885 | HOUSEHOLD MONEY (slice C2a): the five figures, the verdict, the grid and the open household's books |
| 929 | · the household's books docked beside the panel (HHS1, docs/queue/HHS1.md) |
| 1164 | · UX20's comparisons on the docked books (REV-HHS1 8: KeptCheck holds the card, the switch, the camera and a fresh draw... |
| 1525 | HOUSEHOLD MONEY, THE LOWER HALF (batch UX9, slice C2b) |
| 1747 | THE LAND OFFICE (slice D1) |
| 2122 | UX20, SLICE H-A1: People's head, alarms and groups; Household money's matrix, its books and its flow (new readers; no... |
| 2420 | UX20, slice H-B: Services > Health and Education's new pages |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 54 | `PanelBench.SIDE_PX` | `1.0` | How far past the sheet's side a node may lie (px): the layout's rounding. |
| 57 | `PanelBench.OVERLAP_PX` | `3.0` | How far two words' boxes may share each way (px): a line's leading and the rounding. |
| 60 | `PanelBench.LEAST_TYPE` | `Palette.SIZE_CAPTION` | The least type on a panel page (px): the palette's caption. |
| 63 | `PanelBench.LEAST_CELL` | `Palette.SIZE_LABEL, LEAST_PARAGRAPH = Palette.SIZE_BODY` | The least type in a table's cells, and in a paragraph of three lines or more (px): the palette's label and its body. |
| 66 | `PanelBench.PARAGRAPH_LINES` | `3` | The lines that make words a paragraph. |
| 69 | `PanelBench.TABLE_COLUMNS` | `4` | The columns that make a grid of words a table. |
| 192 | `PanelBench.NARROWED` | `30` | The width faultsNarrowed() holds words to: the ellipsis and a letter. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 72 | `public final FrameBench frame` | The window the pages are in, and its presses. |
| 73 | `private final Game g` |  |
| 74 | `private List<PagePictures.Page> pages` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 2436 | **type** `public final class PanelBench` | The pages of a tab in the real window, in the panel and wide, read from outside for PanelPagesCheck (UX9): every page the walk draws (PagePictures), opened as the player opens it, and what a page must not do read off ... |
| 35 | 16 | `public static void serviceReadings(java.util.function.BiConsumer<String, Boolean> check)` |  |
| 76 | 5 | `public PanelBench(Game g) throws Exception` |  |
| 83 | 1 | `public static java.util.Set<String> panelScreens()` | The screens drawn in the panel (Frame.NARROW). |
| 86 | 1 | `public static String buildFor()` | The build button's words, and "Open wide"'s. |
| 87 | 1 | `public static String openWide()` |  |
| 90 | 8 | `public List<String> pages(String tab)` | The walk's names of a tab's pages ("services-health-overview"), the wide forms left out. |
| 100 | 7 | `public void open(String name) throws Exception` | A page of the walk opened, as the player's press opens it. |
| 109 | 1 | `public void wide() throws Exception` | The page on show laid wide (Wide pressed). |

### WHAT A PAGE MUST NOT DO (lines 111-254)

| line | len | member | says |
|---:|---:|---|---|
| 119 | 7 | `public List<String> faults() throws Exception` | The faults of the page on show, each a line: past the sheet's side, words cut, words over words, type too small; and the same of the household's books where they stand docked beside the panel (HHS1), their sides the d... |
| 128 | 3 | `public List<String> dockFaults() throws Exception` | The faults of the docked household books alone (HHS1): faults() as the dock's own, its sides the dock scroller's; none with nothing docked. |
| 133 | 30 | `private List<String> faultsIn(Node root, Node edges)` | faults() of what stands under `root`, its sides `edges`'s (on the screen's thread). |
| 165 | 4 | `private static boolean cut(Labeled l, Text drawn)` | Whether a control draws less than its words: its own ellipsis ("..." where none is set, not "…"), or nothing at all where not even that fits. |
| 171 | 19 | `public List<String> faultsNarrowed() throws Exception` | The faults with the first words of the page held to NARROWED pixels: what faults() must see. |
| 195 | 4 | `private static Text inner(Labeled l)` | A control's drawn text (its skin's), or null before its skin. |
| 200 | 7 | `private static void side(Node n, Bounds sheet, List<String> out)` |  |
| 208 | 13 | `private static void overlaps(List<Node> words, List<String> out)` |  |
| 223 | 8 | `private static Bounds seen(Node n)` | A text's box in the scene; null where it is under a head that scrolled over it, which the scroller clips. |
| 233 | 10 | `private static boolean inTable(Node n)` | Whether a text is a cell of a grid of at least TABLE_COLUMNS columns. |
| 244 | 4 | `private static String brief(Text t)` |  |
| 249 | 5 | `private static String name(Node n)` |  |

### WHAT A PAGE SAYS (lines 255-415)

| line | len | member | says |
|---:|---:|---|---|
| 260 | 11 | `public List<String> words() throws Exception` | Every word on the page on show, in drawing order. |
| 273 | 4 | `public boolean says(String part) throws Exception` | Whether the page on show says this anywhere. |
| 279 | 13 | `public double downPage(String part) throws Exception` | How far down the sheet the first words holding this part stand (px from the sheet's top), or -1. |
| 294 | 10 | `public List<String> buildButtons() throws Exception` | The words of every pill in the building pink on the page on show: the build buttons. |
| 306 | 1 | `public void pressOpenWide() throws Exception` | The "Open wide" button of the page on show clicked (its first). |
| 309 | 11 | `public int pictures() throws Exception` | How many charts, rings and bars the page on show draws: canvases, and the game's own picture classes. |
| 322 | 10 | `public List<String> figureWords() throws Exception` | The labels of the page's figures row (PanelPieces.figures), in order: each cell's label, figure, note and change. |
| 334 | 10 | `public String figureStyle(String text) throws Exception` | The style of the label in the figures row that reads exactly this (its colour is in it), or null. |
| 346 | 1 | **type** `public record Card(String ring, double arc, String tone, String buys, String buysWords, boolean warns)` | What Death care's card says, as the screen works it out: the ring's figure and how much of it is drawn, its colour, what it buys. |
| 349 | 6 | `public Card deathCard() throws Exception` | Death care's card now, from the same NEEDS YOU rows the screen reads. |
| 357 | 1 | `public boolean groundFull() throws Exception` | Whether the city's ground has no plot free (the screen's own reading), and the colour the screen gives a full one. |
| 359 | 1 | `public String groundFullTone() throws Exception` |  |
| 362 | 1 | `public static String groundFullWords()` | The screen's own words for a ground with no plot free, a cause table with no cause, and a books page with nothing in it. |
| 364 | 1 | `public static String diseasesGone()` |  |
| 366 | 1 | `public static String nothingSpent()` |  |
| 368 | 1 | `public static String noCareBooks()` |  |
| 371 | 1 | **type** `public record Ring(String figure, double arc, String tone)` | A ring as it is drawn or worked out: its figure, how much of it is drawn and its colour ("#rrggbb"). |
| 374 | 6 | `public Ring buildRing(ham.citybuildersim.BuildAdvice.Measure m) throws Exception` | The ring Build draws of a measure (BuildScreen.ringWords(), UX4's one reading). |
| 382 | 10 | `public Ring ringOf(String name) throws Exception` | The ring drawn in the row whose name is this, on the page on show: the nearest one round the name; null with none. |
| 393 | 9 | `private static Ring ringIn(Node in)` |  |
| 404 | 1 | `public String alertStyle(String heading) throws Exception` | The colour an alert's head on the page on show is drawn in, the head saying this in capitals; null with none. |
| 407 | 1 | `public static String noSchool()` | The screen's own words for a city with no school (a figure's note), its books with nothing in them, and its ladder with no seat. |
| 409 | 1 | `public static String noSchoolBooks()` |  |
| 412 | 1 | `public static String foundingBooks()` | ...and where the founding schools (EDU2) are all the city has. |
| 414 | 1 | `public String noLadder() throws Exception` |  |

### Services > Utilities and Safety (UX9, slice A3) (lines 416-480)

| line | len | member | says |
|---:|---:|---|---|
| 419 | 1 | **type** `public record Fig(String label, String value, String note, String tone)` | A figure of a system's row as the screen works it: its label, value, note and tone. |
| 422 | 9 | `public List<Fig> kpis(String area) throws Exception` | The four figures of a system (Services' own Kpis), from the same NEEDS YOU rows the screen reads. |
| 433 | 3 | `public int areaLevel(String area) throws Exception` | The level of a system's dot (0 green, 1 amber, 2 red), as the chip draws it. |
| 438 | 1 | **type** `public record Power(String figure, String tone, String words, String note, boolean left)` | The power as the page tells it (ServicesScreen.powerStory()): the ring's figure and tone, its words, the figure's note, and whether the dispatch left load unserved. |
| 440 | 6 | `public Power power() throws Exception` |  |
| 448 | 1 | `public String foundingWords() throws Exception` | The screen's own words: the founding constabulary (null while a station is paid or none is on shift), the one forecast, the prison line. |
| 450 | 1 | `public String foundingShort() throws Exception` |  |
| 452 | 1 | `public String forecastWords() throws Exception` |  |
| 454 | 1 | `public String noPrisonWords() throws Exception` |  |
| 456 | 1 | `public boolean noPrison() throws Exception` |  |
| 459 | 1 | `public static String energy(double kwh)` | A month's energy as the Utilities page writes it. |
| 461 | 1 | `public static String utilityBooksNothing()` |  |
| 463 | 1 | `public static String safetyBooksNotRun()` |  |
| 465 | 1 | `public static String safetyBooksNothing()` |  |
| 468 | 3 | `public double outerTravel() throws Exception` | How far the page's outer scroller can travel (px): 0 while the body scrolls under a head that stays. |
| 473 | 7 | `public List<Double> travels() throws Exception` | Every scroller of the page on show that can travel up or down: its travel (px). |

### Infrastructure (UX9, slice B1) (lines 481-554)

| line | len | member | says |
|---:|---:|---|---|
| 484 | 7 | `public int sliders() throws Exception` | How many sliders the page on show draws: the fare's dial is the one control of its kind on Infrastructure. |
| 493 | 11 | `public double typeSize(String part) throws Exception` | The size (px) of the type of the first words on the page that hold this part, or -1. |
| 506 | 12 | `public double fromRight(String text) throws Exception` | How far the right edge of the first words on the page that read exactly this lies from the sheet's right edge (px), or -1 where there are none. |
| 520 | 1 | `public static String roadsUpkeep()` | The screen's own words: Infrastructure's books with nothing in them, a transit line with none standing, a net's label. |
| 522 | 1 | `public static String noTransit()` |  |
| 523 | 1 | `public static String netLabel()` |  |
| 526 | 9 | `public String styleOf(String text) throws Exception` | The style of the first label on the page on show that reads exactly this (its colour is in it), or null (UX9: a berth's name and the word "full"). |
| 537 | 4 | `public String openInfrastructure(String page) throws Exception` | Infrastructure opened by the screen's own door (open(page)) on a page by name, whatever the name (UX21: "Books" is no page now and lands on the first), and the page it shows. |
| 543 | 3 | `public void openDivision(String division) throws Exception` | Infrastructure's Freight page opened on one of its divisions, as the strip's chip opens it (UX9). |
| 548 | 1 | `public static List<String> divisions()` | The division strip's chips, in order, and the lines the Freight and Ports pages say with nothing built (UX9). |
| 549 | 1 | `public static String noDepot()` |  |
| 550 | 1 | `public static String noTrack()` |  |
| 551 | 1 | `public static String noTerminal()` |  |
| 552 | 1 | `public static String fullWord()` |  |
| 553 | 1 | `public static String bandHead()` |  |

### PEOPLE (batch UX9, slice C1a) (lines 555-735)

| line | len | member | says |
|---:|---:|---|---|
| 560 | 58 | `public static void peopleReadings(java.util.function.BiConsumer<String, Boolean> check)` | Read the same labels as both forms for cases the played town need not reach. |
| 620 | 1 | **type** `public record Vital(String label, String value, String note, String tone, String tip)` | One of People's seven figures as the screen works it out: label, figure, note, tone and tooltip. |
| 623 | 7 | `public List<Vital> vitals() throws Exception` | People's figures now, from the cells both forms draw (PeopleScreen.peopleCells()). |
| 632 | 6 | `public double orphansGot() throws Exception` | The orphans' share of a basket at the last sale, the model's (HouseholdBalance.GroceryRow.gotShare()) as their row holds it, or NaN with no row (SCW1, BSK1). |
| 640 | 1 | `public static String basketShare(double share)` | A share of a basket in a row's words (PolicyScreen.basketShare(); SCW1, BSK1). |
| 643 | 6 | `public String[] orphansRow() throws Exception` | The orphans' row of Household money's "who goes short" as the screen reads it: {what they got in words, the food voucher chip}, or null. |
| 651 | 1 | `public String orphansTip() throws Exception` | The orphans' tooltip in full, and the unhoused's, as the screen words them. |
| 653 | 1 | `public String unhousedTip() throws Exception` |  |
| 656 | 1 | `public static String goingShortTone(double hunger)` | GOING SHORT's verdict on a share, as the page reads it, and the whole of its words for the tooltip. |
| 658 | 1 | `public String goingShortWords() throws Exception` |  |
| 661 | 1 | `public static String people(double v)` | The figure a count is written as on the page (Money.people). |
| 664 | 3 | `public double unhoused() throws Exception` | The unhoused by age, summed: the people with no door (the page's NO HOME). |
| 669 | 15 | `public List<String[]> careRings() throws Exception` | The served rings of the four cares as Services draws them: the figure each says, and the tone. |
| 686 | 9 | `public List<String> stylesOf(String text) throws Exception` | The styles of every shown label that reads exactly this, in drawing order: a ring's figure carries its tone. |
| 697 | 13 | `public String valueStyle(String cell) throws Exception` | The style of the figure of the cell of the figures row that has this label (its colour is in it), or null. |
| 712 | 11 | `public double leastType(String start) throws Exception` | The smallest type (px) of the shown labels whose words start with this, or -1 where there is none. |
| 725 | 1 | `public boolean drawStruck() throws Exception` | Whether the month's draw has been struck (the bridge has figures to show). |
| 728 | 7 | `public List<String> bridgeFigures() throws Exception` | The figures WHY PEOPLE COME shows, as the screen writes them: the jobs' draw, the homes' draw, the city's draw, the four pulls. |

### PEOPLE'S SECOND HALF (slice C1b): the households, the outside, the pool, the work (lines 736-884)

| line | len | member | says |
|---:|---:|---|---|
| 741 | 1 | **type** `public record HouseholdShape(String name, String count, boolean ramp)` | A household shape of the mosaic as the model counts it: its short name, its count as the page writes it, and whether it has a tier ramp. |
| 744 | 9 | `public List<HouseholdShape> shapes() throws Exception` | Every shape of mosaic()'s three strips, the retired, the families and the outside. |
| 755 | 8 | `public List<HouseholdShape> homesShapes() throws Exception` | The shapes the homes group names: mosaic()'s retired and families strips (the outside strip is the OUTSIDE group's tiles). |
| 765 | 16 | `public int rowsHolding(String name, String count) throws Exception` | How many shown nodes hold, among their own children, a label reading exactly `name` and one reading exactly `count`: a shape's row or tile. |
| 783 | 17 | `public List<String> ellipses() throws Exception` | The words on the page on show, drawn or written, that end in an ellipsis. |
| 802 | 11 | `public List<Double> downPageAll(String exact) throws Exception` | How far down the sheet each shown label reading exactly this stands (px from the sheet's top), in drawing order. |
| 815 | 9 | `public List<String[]> rungs() throws Exception` | The ladder's rungs as the model has them: the band's name, its figures, its chance chip and its pay chip, as the page writes them. |
| 826 | 19 | `public double typeOfSplit(String name, String split) throws Exception` | The type size (px) of the words `split` that stand in the same tile or row as the label `name`, or -1: the outside tile's own words, not the same words elsewhere. |
| 847 | 1 | `public List<String> poolSmallWords() throws Exception` | The pool's small lines as they start. |
| 850 | 7 | `public List<String[]> outsideTiles() throws Exception` | The outside tiles as the model has them: name and split. |
| 859 | 1 | `public static String flatshares(double n)` | "1 flatshare" and "5 flatshares", as the homes card and its line say them. |
| 862 | 1 | `public static String householdsWide()` | The households card's one line for the tables behind Wide. |
| 865 | 1 | `public static String workWide()` | The work card's one line for the tables behind Wide. |
| 868 | 7 | `public static List<String> everyShapeName()` | The short name of every shape a household tile or row can carry: the family shapes and the outside strip's. |
| 877 | 7 | `public static int tileLines(String name)` | How many rows a shape of this name takes, as TILE_MIN wide lets its label wrap: the lines its short name needs at the narrowest tile. |

### HOUSEHOLD MONEY (slice C2a): the five figures, the verdict, the grid and the open household's books (lines 885-928)

| line | len | member | says |
|---:|---:|---|---|
| 890 | 7 | `public List<Vital> moneyVitals() throws Exception` | Household money's five figures from the cells both forms draw (PeopleScreen.moneyCells()). |
| 899 | 1 | `public String goingShortNote() throws Exception` | GOING SHORT's short note, as People's figure says it. |
| 902 | 1 | **type** `public record Said(String words, String word, String tone, String whole, int kinds, int shortKinds, List<St...` | The verdict as the screen works it out: its sentence, chip word and tone, the kinds counted, and the kinds below the rule that go hungry or live on savings ({label, the fold's words, households as a row says them, key}). |
| 904 | 9 | `public Said said() throws Exception` |  |
| 915 | 1 | `public String hungerFigure() throws Exception` | WHO GOES WITHOUT's own figure, the words the verdict's last clause is. |
| 918 | 7 | `public void openCell(String key) throws Exception` | A cell of the grid opened, as a click on it opens it ("" for none); the page is drawn again. |
| 927 | 1 | `public String openKey() throws Exception` | The cell the page has open now (empty for none: the wide page then shows the common household's books without writing it). |

### the household's books docked beside the panel (HHS1, docs/queue/HHS1.md) (lines 929-1163)

| line | len | member | says |
|---:|---:|---|---|
| 932 | 3 | `private boolean booksDocked()` | Whether Household money is on show with cards docked beside the panel (PageDock): the household's books, which the page's sweeps take as its own. |
| 937 | 4 | `private void walkPage(Node root, java.util.function.Consumer<Node> each)` | Every node under `root`, then, with the household's books docked beside the panel, the dock's: the books are the page's, though the stage holds them. |
| 943 | 1 | `public static String booksDock()` | The docked books' words, as the page names them (HHS1): the dock's key, the ×'s accessible text, a tier's key, the basket's lines and their note, the four figures on top. |
| 944 | 1 | `public static String closeBooks()` |  |
| 945 | 1 | `public static String tierKey()` |  |
| 946 | 1 | `public static String fullBasket()` |  |
| 947 | 1 | `public static String wantedToSpend()` |  |
| 948 | 1 | `public static String plannedToSpend()` |  |
| 949 | 1 | `public static String atTheShops()` |  |
| 950 | 1 | `public static String planAndShops()` |  |
| 951 | 1 | `public static String tile(int i)` |  |
| 952 | 1 | `public static String basketsGot()` |  |
| 953 | 1 | `public static String ofTakeHome()` |  |
| 954 | 1 | `public static String planShare()` |  |
| 955 | 1 | `public static String shoppingShare()` |  |
| 956 | 1 | `public static String cappedPlan()` |  |
| 958 | 1 | `public static String booksShare(double share)` | A share as the books say one, and a run of months (PeopleScreen.pct() as booksShare(), monthsRun()): the screen's formatting of HouseholdBooks' figures. |
| 960 | 1 | `public static String owedOnCards()` | The docked books' names REV-HHS1-c gave: debt()'s one name, the card share's line, the worth's line, the holdings' block. |
| 961 | 1 | `public static String holdACard()` |  |
| 962 | 1 | `public static String worth()` |  |
| 963 | 1 | `public static String paperHead()` |  |
| 965 | 1 | `public static String shortNote(ham.citybuildersim.HouseholdBooks books)` | The books' note of a short month with the months of savings behind it, as the screen words it (PeopleScreen.shortNote()); null with none. |
| 966 | 1 | `public static String monthsRun(double months)` |  |
| 967 | 1 | `public static String studentHead()` |  |
| 970 | 1 | `public String dockPage() throws Exception` | The key the cards docked beside the panel stand under (PageDock.page()), or null with none on show. |
| 973 | 12 | `public List<String> dockWords() throws Exception` | The words of the household's books docked beside the panel, in drawing order; empty with none docked. |
| 987 | 3 | `public String docked() throws Exception` | The page docked beside the panel and on show, or null (KeptCheck 114 reads the household's books by it, as it reads Who pays by PolicyBench's). |
| 992 | 8 | `public double[] dockScroll() throws Exception` | The dock's scroll: {px from its top, its run, its window's height}; null with nothing docked. |
| 1002 | 7 | `public void dockScrollTo(double px) throws Exception` | The dock scrolled to a pixel, as the wheel does (its value is a fraction of the run). |
| 1011 | 20 | `public int[] monthKeeps() throws Exception` | How many nodes are the ones they had across a month played and drawn: {the panel's, those kept, the dock's, those kept}. |
| 1037 | 23 | `public List<String> dockSpills() throws Exception` | Words under the docked books that run past a box of fixed width they stand in (REV-HHS1 7): a column of the three, a half of the statement, a tile, the card - a box whose least, most and own width are one. |
| 1062 | 1 | `public static double dockLeastWidth()` | The dock's least width, the borrow quote's (PageDock.WIDTH): what the household's books get where the window leaves less across. |
| 1069 | 16 | `public List<List<String>> dockAtLeast() throws Exception` | The open cell's books drawn new at the dock's least width (PageDock.WIDTH, the borrow quote's: what the books get where the window leaves less across), laid in the dock in place of the kept card: {its dockSpills(), it... |
| 1090 | 21 | `public String dockBlocks() throws Exception` | The docked books' blocks as laid, the card's own children's heights in order, then the three columns' own heights (each its rows', not the row's stretch): a measure for the record (sections 12c and 12d print it), not ... |
| 1116 | 17 | `public Object[] dockBlockAt(String head) throws Exception` | Where a block of the docked books' columns stands: {the column it is in, 0 to 2, and its head's node}, found by the head's words; null where no column has it (REV-HHS1-c round 2's 1: a block keeps its column, as the s... |
| 1138 | 25 | `public List<String> dockWidest() throws Exception` | The docked books' boxes of fixed width (dockSpills()'s), each as "W px: \"words\" N px in": its width and the words that reach furthest across it from its left edge, the widest first; a measure for the record (section... |

### UX20's comparisons on the docked books (REV-HHS1 8: KeptCheck holds the card, the switch, the camera and a fresh draw... (lines 1164-1524)

| line | len | member | says |
|---:|---:|---|---|
| 1167 | 3 | `public Node dockCard() throws Exception` | The docked books' card, the dock's first, or null with no books docked. |
| 1172 | 7 | `public SankeyPane dockPane() throws Exception` | The docked books' flow, or null where none is drawn (the statement half, a kind with no flow). |
| 1181 | 10 | `public List<javafx.scene.control.Button> dockSwitch() throws Exception` | The docked books' switch of the halves: its two buttons, The flow's and The statement's, in order (none with no books docked). |
| 1193 | 3 | `public boolean dockStatementOn() throws Exception` | Whether the screen holds the books on their statement half (PeopleScreen.statementView). |
| 1198 | 7 | `public List<Node> dockNodes() throws Exception` | Every node under the docked books' card, the card first; none with no books docked. |
| 1210 | 12 | `public Object[] putDockCamera() throws Exception` | The docked flow's camera put by hand as UX20 puts Wide's - zoomed 2.5 times at a third across and half down, then panned 37 and 21 - and the page drawn again: {whether that redraw held the zoom, the camera as put}; nu... |
| 1224 | 4 | `public String dockCamera() throws Exception` | The docked flow's camera as it stands, or null with no flow docked. |
| 1234 | 13 | `public String dockAgainstNew() throws Exception` | The docked books against a draw of them built new (REV-HHS1 8, KeptCheck's againstNew on the dock): the kept cards' signature, then the cards drawn from a pool of nothing at the same width and laid out, their signatur... |
| 1253 | 12 | `public double[] dockFit() throws Exception` | The dock as laid out, in the stage's frame: {its cards' height at their width, the room it has (PageDock.room()), the scroller's height, 1 where its cards are taller than its view (it scrolls) else 0, the scroller's l... |
| 1267 | 11 | `public double dockType() throws Exception` | The least type (px) of the docked books' words, leaving out what a Sankey drawer draws (UX24's own); -1 with none docked. |
| 1280 | 21 | `public boolean pressInDock(String words) throws Exception` | The node in the docked books that says `words` or carries them as its accessible text, clicked as the mouse clicks it; false with none. |
| 1303 | 8 | `public double[] panelScroll() throws Exception` | How far down the panel's own scroller stands (px from its top: vvalue of the run it can travel), and the run; null where the page is not in the panel. |
| 1316 | 21 | `public String wordInView() throws Exception` | The topmost words wholly in the panel scroller's window that its page says once (HHS1): what the eye holds while the list stays where it was (KAN1's law, Kept); null where the page is not in the panel or no such words... |
| 1339 | 11 | `public double wordY(String text) throws Exception` | Where the panel's words `text` stand on screen now (their top, scene px), or NaN where the panel shows no such words. |
| 1352 | 8 | `public void scrollPanel(double pixel) throws Exception` | The panel's scroller set to `pixel` from its top, and laid out. |
| 1362 | 3 | `public String commonCell() throws Exception` | The key of the most common household, as the default books are drawn for. |
| 1367 | 14 | `public List<String> familyCells() throws Exception` | The first working household's cell with households in it at a given stage-less key, in the grid's order: its key. |
| 1383 | 17 | `public List<String> emptyCells() throws Exception` | Keys of cells with no household in them: a family's cell nobody is in, a row below the rule nobody is in (or that is none), and no cell at all. |
| 1402 | 1 | `public void redraw() throws Exception` | The page on show drawn again, as a month's redraw does. |
| 1405 | 1 | `public static String quietBooks()` | What the wide page says where no cell is open and no books are shown. |
| 1408 | 11 | `public List<String[]> others() throws Exception` | The rows below the rule as the model has them, retired first: {label, "N of them", the month as a row says it, key, section}. |
| 1421 | 7 | `public List<String> tierHeads() throws Exception` | The tiers the grid heads with a column, by name, and the one line that names those it leaves out (null when none). |
| 1429 | 3 | `public String noEarners() throws Exception` |  |
| 1434 | 7 | `public List<String> everyTier() throws Exception` | Every tier's name, those with a column or not. |
| 1443 | 23 | `public List<String> statementWords(String key) throws Exception` | What the books of a cell must say, as the model has it: the lines' names and figures. |
| 1468 | 17 | `public double leastTypeBetween(String from, String to) throws Exception` | The smallest type (px) of the shown labels standing between the first words that hold `from` and the first that hold `to` (down the sheet), or -1. |
| 1487 | 1 | `public static String commonHousehold()` | What stands over the default books. |
| 1490 | 10 | `public boolean clickable(String exact) throws Exception` | Whether a label that reads exactly this is on the page on show and clickable (it has a mouse handler or a parent that has). |
| 1502 | 9 | `public List<Double> chipsAcross(String exact) throws Exception` | The "Household money" page's two tabs / chips in the order they stand: the shown labels reading exactly "People" and "Household money" and their y. |
| 1513 | 1 | `public boolean perFamily() throws Exception` | Whether the page counts one household of a kind (true) or all of them. |
| 1516 | 8 | `public void foldWho(boolean open) throws Exception` | The fold "who they are" opened or shut, as a click on its toggle would. |

### HOUSEHOLD MONEY, THE LOWER HALF (batch UX9, slice C2b) (lines 1525-1746)

| line | len | member | says |
|---:|---:|---|---|
| 1530 | 10 | `public void chip(String says) throws Exception` | The chip (a button of a chip strip) that says this, pressed: a chip is a Button with an action, not a node with a click. |
| 1542 | 13 | `public void pressRow(String says) throws Exception` | The page's row that says this, clicked: the first words that say it with a click of their own on them or above (the open household's books say its name too, with none). |
| 1557 | 7 | `public List<String> gridWords() throws Exception` | The wide grid's own words (the households' kinds down the side, the tiers across): the labels under the pane the books stand beside, left out of the books and the rest of the page. |
| 1566 | 7 | `public double gridType() throws Exception` | The smallest type (px) of the wide grid's own labels, or -1 when it is not on the page. |
| 1574 | 9 | `private void gridLabels(java.util.function.Consumer<Labeled> each)` |  |
| 1585 | 8 | `public void fold(String name, boolean open) throws Exception` | A fold of Household money opened or shut by its name ("statement", "debt", "who"), as a click on its toggle would; the page is drawn again. |
| 1595 | 1 | **type** `public record ShortFact(String name, String gotWords, String chip, double got)` | One kind of household in WHO GOES SHORT: its name, the words for what it got, its voucher words and its share. |
| 1598 | 7 | `public List<ShortFact> shortRows() throws Exception` | WHO GOES SHORT's rows as the screen works them out (PeopleScreen.shortRows()). |
| 1607 | 1 | `public static String sameShare()` | The words that say every kind got the same share (the rows are a line each). |
| 1610 | 1 | **type** `public record MonthFact(String label, String shortName, double dollars, boolean total, boolean nothing)` | One line of the city's month as the statement has it: its words, its short name, its dollars, whether it is a total or nothing. |
| 1613 | 7 | `public List<MonthFact> monthLines() throws Exception` | The city's month's lines as the screen works them out (PeopleScreen.monthLines()). |
| 1622 | 7 | `public List<Object[]> lifeMoney() throws Exception` | The estates and investment taxes lines as the screen has them: {the line's words, its name in the line of nothing, dollars}. |
| 1631 | 11 | `public List<String[]> chartSteps() throws Exception` | The steps of the waterfall drawn on the page on show ({name, dollars, "total" or ""}), empty when none is drawn. |
| 1644 | 1 | `public int monthSteps() throws Exception` | How many steps the model's month has, whole (PeopleScreen.cityMonth()). |
| 1647 | 3 | `public List<String> nothingSteps() throws Exception` | The names of the model's month's steps with nothing in them, as the chart's line names them. |
| 1652 | 1 | `public static String monthWide()` | The words of the lower half's two lines that stand for a chart and a table. |
| 1653 | 1 | `public static String debtWide()` |  |
| 1656 | 15 | `public List<String> wordsBetween(String from, String to) throws Exception` | The shown words standing between the first words that hold `from` and the first that hold `to` (down the sheet); empty when `from` is not on the page. |
| 1673 | 11 | `public String[] cellOf(String label) throws Exception` | The figure and the line under a figure that says this label, in the panel's strip or in Wide's card: {value, note} (note empty for none); null when no such figure is shown. |
| 1685 | 5 | `private static String firstWords(Node n)` |  |
| 1692 | 7 | `public List<String[]> putBy() throws Exception` | WHAT THEY HAVE PUT BY's four figures as the screen works them out: {label, figure, line}. |
| 1701 | 9 | `public List<String> putByChips() throws Exception` | The words of the chips under the put-by figures as the screen makes them (new nodes outside a draw), in order. |
| 1712 | 6 | `public List<String> debtState() throws Exception` | The debt survey's filters as they stand: tier, stage, "adult" or "household", "annual" or "month". |
| 1724 | 17 | `public String[] debtFigures() throws Exception` | The three debt figures of the survey as the model has them under the filters now: holding a card balance, the debt service ratio and late card balances, as the page writes a share. |
| 1742 | 1 | `private static String share(double v)` |  |
| 1745 | 1 | `public boolean hasSurvey() throws Exception` | Whether a yearly survey stands on file (the "Latest yearly survey" chip then shows it, and otherwise the month). |

### THE LAND OFFICE (slice D1) (lines 1747-2121)

| line | len | member | says |
|---:|---:|---|---|
| 1752 | 1 | `public static String km2(double km2)` | A size in km² as the office writes the city's: "107.8 km²" (LandScreen.km2Figure()). |
| 1755 | 3 | `public String priceWords(ham.citybuildersim.LandParcel p)` | An offer's price as the office writes it in the money the toggle pays in: today's local price converting, its dollar price from the vault. |
| 1760 | 4 | `public String gapWords(ham.citybuildersim.LandParcel p)` | The money a short offer is short of, in the money the toggle pays in, as the funding page words it: the model's gap. |
| 1766 | 6 | `public String[] best() throws Exception` | The best N as the model says it (D2): its count, how many are listed, the total in the toggle's money, the other money and the button's words. |
| 1774 | 14 | `public List<String> worthWords() throws Exception` | The figures the worth cards say, from the model (D2): the margin's chip and its two bars, the ground's share of a House and a Bakery, and the ore card's lines while the city owns any ore or oil. |
| 1790 | 8 | `public List<String> stripWords() throws Exception` | The strip's figures the figures row does not hold, label and value each (LandScreen.strip(): who waits, what the world asks, what investors pay). |
| 1800 | 1 | `public String[] groundWords() throws Exception` | The ground's words for the best N now, as groundFigures() has them: the free now and its room, and what the best N leaves and its room (the last two empty with none listed). |
| 1803 | 11 | `public double[] buttonSize(String says) throws Exception` | The size of the first visible button of the sheet that says this, width and height, or null. |
| 1816 | 1 | `public boolean oreEmpty() throws Exception` | Whether the Ore card has nothing to say (no ore, no oil owned): the panel gives it one line. |
| 1819 | 3 | `public void landZoning(String page) throws Exception` | The Land office's Zoning tab opened by the screen's own door (openZoning(page): null the ground, "zone:Agriculture" a zone's page), as the build screen's zoned line opens it. |
| 1824 | 5 | `public List<Integer> funding(int n) throws Exception` | The funding page for the best `n` opened (the office itself where the city can pay them); the plots' ids. |
| 1831 | 8 | `public List<String> fundingFacts(List<Integer> ids) throws Exception` | What the funding page says for these plots, from the model: the gap in money and the loans' names. |
| 1841 | 7 | `public List<String> sideLabels() throws Exception` | The side chips' words, by side, and the sectors that wait for ground by name: what the office says of them. |
| 1849 | 1 | `public List<String> waiting() throws Exception` |  |
| 1852 | 1 | `public int[] picked() throws Exception` | The side and the place the office has picked (-1 for none). |
| 1855 | 1 | `public static String mapDoor()` | The words the Pick on the map button, the map door, says. |
| 1858 | 13 | `public void enterRow(String says) throws Exception` | The pointer put on the row that says this: its own hand on entering (an offer's lights it on the map). |
| 1873 | 1 | `public int[] litOffer() throws Exception` | The offer the map draws lit for a row, {side, place}; -1 and -1 with none. |
| 1876 | 1 | `public static String fundIt()` | The words of the one pill when the money is short. |
| 1879 | 3 | `public void landShort(String paper, int bought, int asked) throws Exception` | A buy that fell short, said by the door the "Not bought" page had (UX21 S7b: it shows the office, with the red line, on the ground). |
| 1884 | 3 | `public boolean[] landSays() throws Exception` | What the office still says of a short buy, and whether it says a funding is unfolded: {a short buy, a funding}. |
| 1889 | 7 | `public void landSettled() throws Exception` | The office let go of the short buy and the funding it was saying (the next buy or the month's turn does it), and drawn again. |
| 1901 | 18 | `public boolean clickOffer(int side, int place) throws Exception` | A click on the free ground of an offer, on the map beside the panel (MapView.clickOnPlot()): of the plots in its box the first whose owner is that offer (LandMap.pick()). |
| 1921 | 11 | `public List<String[]> quickPickLabels() throws Exception` | (LND1-B) The Land office's "Pick it for me" choices: { "+area", "price" } each, in the active pay toggle's money. |
| 1934 | 1 | `public boolean hasPick() throws Exception` | (LND1-B) Whether the main map currently has an active land pick. |
| 1937 | 1 | `public List<Integer> pickIds() throws Exception` | (LND1-B) The parcel ids of the active land pick (empty while none or pricing). |
| 1940 | 14 | `public long[] pickablePlot() throws Exception` | (LND1-B) The coordinates of one free pickable plot bordering the city (first dry listed offer's free cell), or null. |
| 1956 | 5 | `public boolean clickMapPlot(long x, long y) throws Exception` | (LND1-B) Clicks a plot on the main map beside the panel (MapView.clickOnPlot()). |
| 1963 | 1 | `public boolean landNumbersOpen() throws Exception` | (LND1-B) Whether "Prices and every number" is currently unfolded. |
| 1966 | 8 | `public String gapWords(List<Integer> ids) throws Exception` | (LND1-B) Exact formatted shortfall for a list of picked parcel ids in the active pay mode. |
| 1976 | 3 | `public String pickPriceWords(List<Integer> ids) throws Exception` | (LND1-B) Exact formatted price for a list of picked parcel ids in the active pay mode. |
| 1981 | 6 | `public String pickAfterWords(List<Integer> ids) throws Exception` | (LND1-B) Exact formatted remaining balance after buying `ids` in the active pay mode. |
| 1989 | 3 | `public String vaultUsdWords() throws Exception` | (LND1-B) Exact formatted Vault USD balance as drawn in the VAULT figure tile. |
| 1994 | 6 | `public String cheapestRateWords() throws Exception` | (LND1-B) Exact cheapest dry-land rate as drawn in THE CHEAPEST tile, or "none". |
| 2002 | 15 | `public String landRowValue(String label) throws Exception` | (LND1-B) Exact value text in the Your pick HBox row whose left label equals {@code label} (e.g. "Short by", "Cash after", "Vault after"). |
| 2019 | 13 | `public List<String> quickPickCardTexts() throws Exception` | (LND1-B) Rendered quick-pick card texts ("+area") currently shown in the Land office panel. |
| 2034 | 12 | `public List<String> landButtonSubs() throws Exception` | (LND1-B) All non-empty subtitle lines on shown ActionButtons in the Land office panel (Few words: must be empty). |
| 2048 | 13 | `public String landBuyTooltip() throws Exception` | (LND1-B) Tooltip text on the active Your pick Buy button, or null. |
| 2063 | 22 | `public boolean clickBuyButtonRaw() throws Exception` | (LND1-B) Presses the active Your pick Buy button (firing its exact onMouseClicked handler without forcing a prior redraw). |
| 2087 | 3 | `public void openGameMenuPage() throws Exception` | (LND1-B) Opens the Settings game menu page (UserInterface.isGameMenu == true) from the current screen. |
| 2092 | 13 | `public boolean quickPicksEnabled() throws Exception` | (LND1-B) Whether any quick-pick button in the panel is currently clickable (enabled). |
| 2107 | 14 | `public boolean clickCity() throws Exception` | A click on a plot of the city's own ground, on the map beside the panel: true when the map took it as a pick (it must not). |

### UX20, SLICE H-A1: People's head, alarms and groups; Household money's matrix, its books and its flow (new readers; no... (lines 2122-2419)

| line | len | member | says |
|---:|---:|---|---|
| 2127 | 5 | `private static List<String> iconsIn(Node n)` | The SVG paths of the icons drawn in a subtree. |
| 2134 | 7 | `private Labeled firstLabel(String text, boolean start)` | The first shown label that reads exactly this (or, `start`, starts with it), or null. |
| 2143 | 10 | `public List<String> iconsBeside(String text, boolean start) throws Exception` | The icons of the nearest row or column that holds the first shown label reading exactly this (or starting with it): within three levels above it, empty when it has none. |
| 2155 | 9 | `public String tipNear(String exact) throws Exception` | The tooltip of the nearest node at or above the first shown label that reads exactly this, or null. |
| 2166 | 1 | **type** `public record AlarmFacts(String kind, int level, String icon, String tone, String figure, String line, Stri...` | One of the town's alarms as People finds them (PeopleScreen.alarms()): the page draws the first three. |
| 2168 | 7 | `public List<AlarmFacts> alarms() throws Exception` |  |
| 2177 | 12 | `public void pressStarting(String start) throws Exception` | The first shown label that starts with these words, clicked through the nearest node above it with a click of its own (a door, "light the homes on the map"). |
| 2191 | 3 | `public String[] servicesAt() throws Exception` | Where Services stands, {the screen, the system, the page}, and where Policy does. |
| 2195 | 3 | `public String[] policyAt() throws Exception` |  |
| 2200 | 1 | `public static String overviewPage()` | Services' overview page, as a door names it. |
| 2203 | 1 | `public ham.citybuildersim.MapBuildings.Lit litNow() throws Exception` | What the map has lit (null for none), and the words of its legend. |
| 2205 | 8 | `public List<String> legendWords() throws Exception` |  |
| 2215 | 1 | **type** `public record MatrixRow(int line, boolean band, String name, List<String> icons, List<String> cells, List<S...` | One row of the matrix grid as drawn: its line, whether it is a band's head, its name and icons, then each tier column's words, tooltip and style. |
| 2218 | 1 | **type** `public record MatrixHead(int column, String name, String wage, List<String> icons)` | A tier's head over its column: its words, its wage line and its icons. |
| 2220 | 8 | `private GridPane matrixGrid()` |  |
| 2229 | 1 | `private static int at(Integer i)` |  |
| 2231 | 27 | `public List<MatrixRow> matrixRows() throws Exception` |  |
| 2259 | 13 | `public List<MatrixHead> matrixHeads() throws Exception` |  |
| 2274 | 8 | `public void pressMatrix(int line, int column) throws Exception` | A cell of the matrix clicked as the mouse clicks it (its line, its column in the grid), or a tier's head (line 0). |
| 2284 | 1 | `public String matrixView() throws Exception` | Whether the matrix shows its months of cover, and the words a cell says of a number of months (null for none: blank). |
| 2285 | 1 | `public boolean coverView() throws Exception` |  |
| 2287 | 1 | `public static String coverWords(double months)` |  |
| 2290 | 1 | `public static String matrixShapeName(ham.citybuildersim.FamilyStructure shape, boolean wide)` | A shape's name as the matrix's rows say it: whole in Wide, short in the panel. |
| 2293 | 4 | `public static String washOf(boolean red)` | The start of the wash's rgba for the verdict's red, or its green: a cell's style holds it when the cell is on that side of the scale. |
| 2299 | 1 | `public String costWords(double dollars) throws Exception` | The cost words as a statement line says a figure of dollars. |
| 2302 | 16 | `public double leastTypeOutsideFlow(String from, String to) throws Exception` | The smallest type (px) of the shown labels from the first that starts with `from` down to the first that starts with `to` (-1: none), leaving out what a Sankey drawer draws. |
| 2320 | 13 | `public double booksTypeWide() throws Exception` | The smallest type (px) of the books beside Wide's matrix (the second half of the page's Books pane), leaving out what a Sankey drawer draws; -1 where there are none. |
| 2335 | 4 | `private static boolean inFlow(Node n)` | Whether a node is drawn by a Sankey drawer (UX24's own labels, SankeyCheck's to guard). |
| 2341 | 1 | `public static String worthViewName()` | The matrix's three views and the books' two halves, as the switches name them. |
| 2342 | 1 | `public static String coverViewName()` |  |
| 2343 | 1 | `public static String leftViewName()` |  |
| 2344 | 1 | `public static String flowHalf()` |  |
| 2345 | 1 | `public static String statementHalf()` |  |
| 2348 | 1 | `public boolean peopleFoldOpen(String key) throws Exception` | Whether a fold of People's Wide page ("today-homes") is open. |
| 2351 | 8 | `public void foldPeople(String key, boolean open) throws Exception` | A fold of People's Wide page ("today-work") opened or shut, as a click on its toggle would; the page is drawn again. |
| 2364 | 12 | `public boolean pressFlowNode(String key) throws Exception` | The box of the shown flow's node with this key (HouseholdFlow's keys) clicked once, as the player's click opens its door (REV-UX20, P2). |
| 2378 | 1 | `public String governmentPage() throws Exception` | The Government page open (GovernmentScreen's govPage), whatever screen is on show. |
| 2384 | 13 | `public double[] homesInView() throws Exception` | Where People's homes group stands in its scroller (REV-UX20, P2): {its top's distance below the viewport's top, the viewport's height, the scroller's vvalue}; null when the group is not on show. |
| 2399 | 11 | `public String homesTitle() throws Exception` | The first words the group homesInView() measures says, its head's title (REV-UX20's delta look: the field is the homes group, not another); null when it is not on show. |
| 2412 | 7 | `public boolean hasFlow() throws Exception` | Whether the page on show carries a Sankey drawing. |

### UX20, slice H-B: Services > Health and Education's new pages (lines 2420-2468)

| line | len | member | says |
|---:|---:|---|---|
| 2425 | 1 | `public boolean inPanel() throws Exception` | Whether the page on show is drawn in the panel (and not laid wide). |
| 2428 | 1 | `public static String pct(double share)` | A share as Services writes it ("86%"), and a factor ("x0.0262"). |
| 2430 | 1 | `public static String times(double factor)` |  |
| 2433 | 3 | `public void openServices(String area, String page) throws Exception` | A system's page opened by the door a link's code uses (ServicesScreen.open): a page name of today, or an old one that has gone to a new home. |
| 2438 | 1 | `public static int wouldComeRows()` | The most unbuilt schools the Education overview's group draws as rows (the rest are one line). |
| 2441 | 1 | `public static List<String> policyWagePages()` | The pages of Policy > Wages. |
| 2444 | 16 | `public int picturesBelow(String label) throws Exception` | How many charts, rings and bars the page on show draws below the first label that reads exactly this (the sheet's figures row, above its tabs, draws its own); -1 with no such label. |
| 2462 | 6 | `public double peopleWorkOpen(ham.citybuildersim.WageBand band) throws Exception` | The posts open to a band as People > Work's ladder has them (PeopleScreen.ladder(): the rung's open), or -1. |

