# PanelBench.java - 1,317 lines · 161 methods · 6 constants · interface

`ham/citybuildersim/ui/PanelBench.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The pages of a tab in the real window, in the panel and wide, read from outside for PanelPagesCheck (UX9): every
> page the walk draws (PagePictures), opened as the player opens it, and what a page must not do read off its nodes -
> a thing past the panel's side, words cut to "…", words over words, type too small to read.
> 
> <p>WHY. A page drawn in 560 px fails by being clipped, not by throwing, and a picture looked at once does not hold it
> so. The readings are the layout's own (each node's box in the scene after its pulses), so a page added to a tab is
> read the day it is added, with no list to keep.

**Uses:** [FrameBench](FrameBench.md) (44), [PeopleScreen](PeopleScreen.md) (40), [PagePictures](PagePictures.md) (38), [Money](Money.md) (25), [ServicesScreen](ServicesScreen.md) (17), [CityNeeds](CityNeeds.md) (12), [InfrastructureScreen](InfrastructureScreen.md) (11), [LandScreen](LandScreen.md) (11), [DebtStatistics](DebtStatistics.md) (9), [Palette](Palette.md) (6), [PanelPieces](PanelPieces.md) (6), [CareType](CareType.md) (5), [FamilyStructure](FamilyStructure.md) (5), [AdultStage](AdultStage.md) (5), [PayTier](PayTier.md) (5), [HouseholdAccounts](HouseholdAccounts.md) (4), [LandMap](LandMap.md) (4), [Kept](Kept.md) (3), [Pieces](Pieces.md) (3), [HouseholdDebtPanel](HouseholdDebtPanel.md) (3), [LandParcel](LandParcel.md) (3), [Game](Game.md) (2), [BuildScreen](BuildScreen.md) (2), [AgeBand](AgeBand.md) (2), [Frame](Frame.md) (1), [TimeChart](TimeChart.md) (1), [BuildAdvice](BuildAdvice.md) (1), [SummaryScreen](SummaryScreen.md) (1), [Household](Household.md) (1), [Statement](Statement.md) (1)... and 1 more

**Used by (1):** [PanelPagesCheck](PanelPagesCheck.md)

## Sections

| line | section |
|---:|---|
| 87 | WHAT A PAGE MUST NOT DO |
| 184 | WHAT A PAGE SAYS |
| 345 | Services > Utilities and Safety (UX9, slice A3) |
| 410 | Infrastructure (UX9, slice B1) |
| 481 | PEOPLE (batch UX9, slice C1a) |
| 591 | PEOPLE'S SECOND HALF (slice C1b): the households, the outside, the pool, the work |
| 730 | HOUSEHOLD MONEY (slice C2a): the five figures, the verdict, the grid and the open household's books |
| 928 | HOUSEHOLD MONEY, THE LOWER HALF (batch UX9, slice C2b) |
| 1153 | THE LAND OFFICE (slice D1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `PanelBench.SIDE_PX` | `1.0` | How far past the sheet's side a node may lie (px): the layout's rounding. |
| 33 | `PanelBench.OVERLAP_PX` | `3.0` | How far two words' boxes may share each way (px): a line's leading and the rounding. |
| 36 | `PanelBench.LEAST_TYPE` | `Palette.SIZE_CAPTION` | The least type on a panel page (px): the palette's caption. |
| 39 | `PanelBench.LEAST_CELL` | `Palette.SIZE_LABEL, LEAST_PARAGRAPH = Palette.SIZE_BODY` | The least type in a table's cells, and in a paragraph of three lines or more (px): the palette's label and its body. |
| 42 | `PanelBench.PARAGRAPH_LINES` | `3` | The lines that make words a paragraph. |
| 45 | `PanelBench.TABLE_COLUMNS` | `4` | The columns that make a grid of words a table. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 48 | `public final FrameBench frame` | The window the pages are in, and its presses. |
| 49 | `private final Game g` |  |
| 50 | `private List<PagePictures.Page> pages` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 27 | 1291 | **type** `public final class PanelBench` | The pages of a tab in the real window, in the panel and wide, read from outside for PanelPagesCheck (UX9): every page the walk draws (PagePictures), opened as the player opens it, and what a page must not do read off ... |
| 52 | 5 | `public PanelBench(Game g) throws Exception` |  |
| 59 | 1 | `public static java.util.Set<String> panelScreens()` | The screens drawn in the panel (Frame.NARROW). |
| 62 | 1 | `public static String buildFor()` | The build button's words, and "Open wide"'s. |
| 63 | 1 | `public static String openWide()` |  |
| 66 | 8 | `public List<String> pages(String tab)` | The walk's names of a tab's pages ("services-health-overview"), the wide forms left out. |
| 76 | 7 | `public void open(String name) throws Exception` | A page of the walk opened, as the player's press opens it. |
| 85 | 1 | `public void wide() throws Exception` | The page on show laid wide (Wide pressed). |

### WHAT A PAGE MUST NOT DO (lines 87-183)

| line | len | member | says |
|---:|---:|---|---|
| 92 | 30 | `public List<String> faults() throws Exception` | The faults of the page on show, each a line: past the sheet's side, words cut, words over words, type too small. |
| 124 | 4 | `private static Text inner(Labeled l)` | A control's drawn text (its skin's), or null before its skin. |
| 129 | 7 | `private static void side(Node n, Bounds sheet, List<String> out)` |  |
| 137 | 13 | `private static void overlaps(List<Node> words, List<String> out)` |  |
| 152 | 8 | `private static Bounds seen(Node n)` | A text's box in the scene; null where it is under a head that scrolled over it, which the scroller clips. |
| 162 | 10 | `private static boolean inTable(Node n)` | Whether a text is a cell of a grid of at least TABLE_COLUMNS columns. |
| 173 | 4 | `private static String brief(Text t)` |  |
| 178 | 5 | `private static String name(Node n)` |  |

### WHAT A PAGE SAYS (lines 184-344)

| line | len | member | says |
|---:|---:|---|---|
| 189 | 11 | `public List<String> words() throws Exception` | Every word on the page on show, in drawing order. |
| 202 | 4 | `public boolean says(String part) throws Exception` | Whether the page on show says this anywhere. |
| 208 | 13 | `public double downPage(String part) throws Exception` | How far down the sheet the first words holding this part stand (px from the sheet's top), or -1. |
| 223 | 10 | `public List<String> buildButtons() throws Exception` | The words of every pill in the building pink on the page on show: the build buttons. |
| 235 | 1 | `public void pressOpenWide() throws Exception` | The "Open wide" button of the page on show clicked (its first). |
| 238 | 11 | `public int pictures() throws Exception` | How many charts, rings and bars the page on show draws: canvases, and the game's own picture classes. |
| 251 | 10 | `public List<String> figureWords() throws Exception` | The labels of the page's figures row (PanelPieces.figures), in order: each cell's label, figure, note and change. |
| 263 | 10 | `public String figureStyle(String text) throws Exception` | The style of the label in the figures row that reads exactly this (its colour is in it), or null. |
| 275 | 1 | **type** `public record Card(String ring, double arc, String tone, String buys, String buysWords, boolean warns)` | What Death care's card says, as the screen works it out: the ring's figure and how much of it is drawn, its colour, what it buys. |
| 278 | 6 | `public Card deathCard() throws Exception` | Death care's card now, from the same NEEDS YOU rows the screen reads. |
| 286 | 1 | `public boolean groundFull() throws Exception` | Whether the city's ground has no plot free (the screen's own reading), and the colour the screen gives a full one. |
| 288 | 1 | `public String groundFullTone() throws Exception` |  |
| 291 | 1 | `public static String groundFullWords()` | The screen's own words for a ground with no plot free, a cause table with no cause, and a books page with nothing in it. |
| 293 | 1 | `public static String diseasesGone()` |  |
| 295 | 1 | `public static String nothingSpent()` |  |
| 297 | 1 | `public static String noCareBooks()` |  |
| 300 | 1 | **type** `public record Ring(String figure, double arc, String tone)` | A ring as it is drawn or worked out: its figure, how much of it is drawn and its colour ("#rrggbb"). |
| 303 | 6 | `public Ring buildRing(ham.citybuildersim.BuildAdvice.Measure m) throws Exception` | The ring Build draws of a measure (BuildScreen.ringWords(), UX4's one reading). |
| 311 | 10 | `public Ring ringOf(String name) throws Exception` | The ring drawn in the row whose name is this, on the page on show: the nearest one round the name; null with none. |
| 322 | 9 | `private static Ring ringIn(Node in)` |  |
| 333 | 1 | `public String alertStyle(String heading) throws Exception` | The colour an alert's head on the page on show is drawn in, the head saying this in capitals; null with none. |
| 336 | 1 | `public static String noSchool()` | The screen's own words for a city with no school (a figure's note), its books with nothing in them, and its ladder with no seat. |
| 338 | 1 | `public static String noSchoolBooks()` |  |
| 340 | 1 | `public String noLadder() throws Exception` |  |
| 343 | 1 | `public static String gaugesWords()` | What the gauges are, said once on the Professions page. |

### Services > Utilities and Safety (UX9, slice A3) (lines 345-409)

| line | len | member | says |
|---:|---:|---|---|
| 348 | 1 | **type** `public record Fig(String label, String value, String note, String tone)` | A figure of a system's row as the screen works it: its label, value, note and tone. |
| 351 | 9 | `public List<Fig> kpis(String area) throws Exception` | The four figures of a system (Services' own Kpis), from the same NEEDS YOU rows the screen reads. |
| 362 | 3 | `public int areaLevel(String area) throws Exception` | The level of a system's dot (0 green, 1 amber, 2 red), as the chip draws it. |
| 367 | 1 | **type** `public record Power(String figure, String tone, String words, String note, boolean left)` | The power as the page tells it (ServicesScreen.powerStory()): the ring's figure and tone, its words, the figure's note, and whether the dispatch left load unserved. |
| 369 | 6 | `public Power power() throws Exception` |  |
| 377 | 1 | `public String foundingWords() throws Exception` | The screen's own words: the founding constabulary (null while a station is paid or none is on shift), the one forecast, the prison line. |
| 379 | 1 | `public String foundingShort() throws Exception` |  |
| 381 | 1 | `public String forecastWords() throws Exception` |  |
| 383 | 1 | `public String noPrisonWords() throws Exception` |  |
| 385 | 1 | `public boolean noPrison() throws Exception` |  |
| 388 | 1 | `public static String energy(double kwh)` | A month's energy as the Utilities page writes it. |
| 390 | 1 | `public static String utilityBooksNothing()` |  |
| 392 | 1 | `public static String safetyBooksNotRun()` |  |
| 394 | 1 | `public static String safetyBooksNothing()` |  |
| 397 | 3 | `public double outerTravel() throws Exception` | How far the page's outer scroller can travel (px): 0 while the body scrolls under a head that stays. |
| 402 | 7 | `public List<Double> travels() throws Exception` | Every scroller of the page on show that can travel up or down: its travel (px). |

### Infrastructure (UX9, slice B1) (lines 410-480)

| line | len | member | says |
|---:|---:|---|---|
| 413 | 7 | `public int sliders() throws Exception` | How many sliders the page on show draws: the fare's dial is the one control of its kind on Infrastructure. |
| 422 | 11 | `public double typeSize(String part) throws Exception` | The size (px) of the type of the first words on the page that hold this part, or -1. |
| 435 | 12 | `public double fromRight(String text) throws Exception` | How far the right edge of the first words on the page that read exactly this lies from the sheet's right edge (px), or -1 where there are none. |
| 449 | 1 | `public static String roadsUpkeep()` | The screen's own words: Infrastructure's books with nothing in them, a transit line with none standing, a net's label. |
| 451 | 1 | `public static String linesRepairs()` |  |
| 453 | 1 | `public static String infraBooksNothing()` |  |
| 454 | 1 | `public static String noTransit()` |  |
| 455 | 1 | `public static String netLabel()` |  |
| 458 | 9 | `public String styleOf(String text) throws Exception` | The style of the first label on the page on show that reads exactly this (its colour is in it), or null (UX9: a berth's name and the word "full"). |
| 469 | 3 | `public void openDivision(String division) throws Exception` | Infrastructure's Freight page opened on one of its divisions, as the strip's chip opens it (UX9). |
| 474 | 1 | `public static List<String> divisions()` | The division strip's chips, in order, and the lines the Freight and Ports pages say with nothing built (UX9). |
| 475 | 1 | `public static String noDepot()` |  |
| 476 | 1 | `public static String noTrack()` |  |
| 477 | 1 | `public static String noTerminal()` |  |
| 478 | 1 | `public static String fullWord()` |  |
| 479 | 1 | `public static String bandHead()` |  |

### PEOPLE (batch UX9, slice C1a) (lines 481-590)

| line | len | member | says |
|---:|---:|---|---|
| 486 | 1 | **type** `public record Vital(String label, String value, String note, String tone, String tip)` | One of People's seven figures as the screen works it out: label, figure, note, tone and tooltip. |
| 489 | 7 | `public List<Vital> vitals() throws Exception` | People's figures now, from the cells both forms draw (PeopleScreen.peopleCells()). |
| 498 | 6 | `public String[] orphansRow() throws Exception` | The orphans' row of Household money's "who goes short" as the screen reads it: {what they got in words, the food voucher chip}, or null. |
| 506 | 1 | `public String orphansTip() throws Exception` | The orphans' tooltip in full, and the unhoused's, as the screen words them. |
| 508 | 1 | `public String unhousedTip() throws Exception` |  |
| 511 | 1 | `public static String goingShortTone(double hunger)` | GOING SHORT's verdict on a share, as the page reads it, and the whole of its words for the tooltip. |
| 513 | 1 | `public String goingShortWords() throws Exception` |  |
| 516 | 1 | `public static String people(double v)` | The figure a count is written as on the page (Money.people). |
| 519 | 3 | `public double unhoused() throws Exception` | The unhoused by age, summed: the people with no door (the page's NO HOME). |
| 524 | 15 | `public List<String[]> careRings() throws Exception` | The served rings of the four cares as Services draws them: the figure each says, and the tone. |
| 541 | 9 | `public List<String> stylesOf(String text) throws Exception` | The styles of every shown label that reads exactly this, in drawing order: a ring's figure carries its tone. |
| 552 | 13 | `public String valueStyle(String cell) throws Exception` | The style of the figure of the cell of the figures row that has this label (its colour is in it), or null. |
| 567 | 11 | `public double leastType(String start) throws Exception` | The smallest type (px) of the shown labels whose words start with this, or -1 where there is none. |
| 580 | 1 | `public boolean drawStruck() throws Exception` | Whether the month's draw has been struck (the bridge has figures to show). |
| 583 | 7 | `public List<String> bridgeFigures() throws Exception` | The figures WHY PEOPLE COME shows, as the screen writes them: the jobs' draw, the homes' draw, the city's draw, the four pulls. |

### PEOPLE'S SECOND HALF (slice C1b): the households, the outside, the pool, the work (lines 591-729)

| line | len | member | says |
|---:|---:|---|---|
| 596 | 1 | **type** `public record HouseholdShape(String name, String count, boolean ramp)` | A household shape of the mosaic as the model counts it: its short name, its count as the page writes it, and whether it has a tier ramp. |
| 599 | 9 | `public List<HouseholdShape> shapes() throws Exception` | Every shape of mosaic()'s three strips, the retired, the families and the outside. |
| 610 | 16 | `public int rowsHolding(String name, String count) throws Exception` | How many shown nodes hold, among their own children, a label reading exactly `name` and one reading exactly `count`: a shape's row or tile. |
| 628 | 17 | `public List<String> ellipses() throws Exception` | The words on the page on show, drawn or written, that end in an ellipsis. |
| 647 | 11 | `public List<Double> downPageAll(String exact) throws Exception` | How far down the sheet each shown label reading exactly this stands (px from the sheet's top), in drawing order. |
| 660 | 9 | `public List<String[]> rungs() throws Exception` | The ladder's rungs as the model has them: the band's name, its figures, its chance chip and its pay chip, as the page writes them. |
| 671 | 19 | `public double typeOfSplit(String name, String split) throws Exception` | The type size (px) of the words `split` that stand in the same tile or row as the label `name`, or -1: the outside tile's own words, not the same words elsewhere. |
| 692 | 1 | `public List<String> poolSmallWords() throws Exception` | The pool's small lines as they start. |
| 695 | 7 | `public List<String[]> outsideTiles() throws Exception` | The outside tiles as the model has them: name and split. |
| 704 | 1 | `public static String flatshares(double n)` | "1 flatshare" and "5 flatshares", as the homes card and its line say them. |
| 707 | 1 | `public static String householdsWide()` | The households card's one line for the tables behind Wide. |
| 710 | 1 | `public static String workWide()` | The work card's one line for the tables behind Wide. |
| 713 | 7 | `public static List<String> everyShapeName()` | The short name of every shape a household tile or row can carry: the family shapes and the outside strip's. |
| 722 | 7 | `public static int tileLines(String name)` | How many rows a shape of this name takes, as TILE_MIN wide lets its label wrap: the lines its short name needs at the narrowest tile. |

### HOUSEHOLD MONEY (slice C2a): the five figures, the verdict, the grid and the open household's books (lines 730-927)

| line | len | member | says |
|---:|---:|---|---|
| 735 | 7 | `public List<Vital> moneyVitals() throws Exception` | Household money's five figures from the cells both forms draw (PeopleScreen.moneyCells()). |
| 744 | 1 | `public String goingShortNote() throws Exception` | GOING SHORT's short note, as People's figure says it. |
| 747 | 1 | **type** `public record Said(String words, String word, String tone, String whole, int kinds, int shortKinds, List<St...` | The verdict as the screen works it out: its sentence, chip word and tone, the kinds counted, and the kinds below the rule that go hungry or live on savings ({label, the fold's words, households as a row says them, key}). |
| 749 | 9 | `public Said said() throws Exception` |  |
| 760 | 1 | `public String hungerFigure() throws Exception` | WHO GOES WITHOUT's own figure, the words the verdict's last clause is. |
| 763 | 7 | `public void openCell(String key) throws Exception` | A cell of the grid opened, as a click on it opens it ("" for none); the page is drawn again. |
| 772 | 1 | `public String openKey() throws Exception` | The cell the page has open now (empty for none: the wide page then shows the common household's books without writing it). |
| 775 | 3 | `public String commonCell() throws Exception` | The key of the most common household, as the default books are drawn for. |
| 780 | 14 | `public List<String> familyCells() throws Exception` | The first working household's cell with households in it at a given stage-less key, in the grid's order: its key. |
| 796 | 11 | `public List<String[]> others() throws Exception` | The rows below the rule as the model has them, retired first: {label, "N of them", the month as a row says it, key, section}. |
| 809 | 1 | **type** `public record TierFacts(String name, String wage, String kinds, String keeps, boolean any)` | A pay tier with earners as the model has it: its name and wage, how many kinds are short, what its households keep as the page writes it. |
| 811 | 10 | `public List<TierFacts> tiers() throws Exception` |  |
| 823 | 7 | `public List<String> tierHeads() throws Exception` | The tiers the grid heads with a column, by name, and the one line that names those it leaves out (null when none). |
| 831 | 3 | `public String noEarners() throws Exception` |  |
| 836 | 7 | `public List<String> everyTier() throws Exception` | Every tier's name, those with a column or not. |
| 845 | 23 | `public List<String> statementWords(String key) throws Exception` | What the books of a cell must say, as the model has it: the lines' names and figures. |
| 870 | 17 | `public double leastTypeBetween(String from, String to) throws Exception` | The smallest type (px) of the shown labels standing between the first words that hold `from` and the first that hold `to` (down the sheet), or -1. |
| 889 | 1 | `public static String gridWide()` | The grid's one line for the table behind Wide, and what stands over the default books. |
| 890 | 1 | `public static String commonHousehold()` |  |
| 893 | 10 | `public boolean clickable(String exact) throws Exception` | Whether a label that reads exactly this is on the page on show and clickable (it has a mouse handler or a parent that has). |
| 905 | 9 | `public List<Double> chipsAcross(String exact) throws Exception` | The "Household money" page's two tabs / chips in the order they stand: the shown labels reading exactly "People" and "Household money" and their y. |
| 916 | 1 | `public boolean perFamily() throws Exception` | Whether the page counts one household of a kind (true) or all of them. |
| 919 | 8 | `public void foldWho(boolean open) throws Exception` | The fold "who they are" opened or shut, as a click on its toggle would. |

### HOUSEHOLD MONEY, THE LOWER HALF (batch UX9, slice C2b) (lines 928-1152)

| line | len | member | says |
|---:|---:|---|---|
| 933 | 10 | `public void chip(String says) throws Exception` | The chip (a button of a chip strip) that says this, pressed: a chip is a Button with an action, not a node with a click. |
| 945 | 13 | `public void pressRow(String says) throws Exception` | The page's row that says this, clicked: the first words that say it with a click of their own on them or above (the open household's books say its name too, with none). |
| 960 | 7 | `public List<String> gridWords() throws Exception` | The wide grid's own words (the households' kinds down the side, the tiers across): the labels under the pane the books stand beside, left out of the books and the rest of the page. |
| 969 | 7 | `public double gridType() throws Exception` | The smallest type (px) of the wide grid's own labels, or -1 when it is not on the page. |
| 977 | 9 | `private void gridLabels(java.util.function.Consumer<Labeled> each)` |  |
| 988 | 8 | `public void fold(String name, boolean open) throws Exception` | A fold of Household money opened or shut by its name ("statement", "debt", "who"), as a click on its toggle would; the page is drawn again. |
| 998 | 1 | **type** `public record ShortFact(String name, String gotWords, String chip, double got)` | One kind of household in WHO GOES SHORT: its name, the words for what it got, its voucher words and its share. |
| 1001 | 7 | `public List<ShortFact> shortRows() throws Exception` | WHO GOES SHORT's rows as the screen works them out (PeopleScreen.shortRows()). |
| 1010 | 1 | `public static String sameShare()` | The words that say every kind got the same share (the rows are a line each). |
| 1013 | 1 | **type** `public record MonthFact(String label, String shortName, double dollars, boolean total, boolean nothing)` | One line of the city's month as the statement has it: its words, its short name, its dollars, whether it is a total or nothing. |
| 1016 | 7 | `public List<MonthFact> monthLines() throws Exception` | The city's month's lines as the screen works them out (PeopleScreen.monthLines()). |
| 1025 | 7 | `public List<Object[]> lifeMoney() throws Exception` | The estates and investment taxes lines as the screen has them: {the line's words, its name in the line of nothing, dollars}. |
| 1034 | 11 | `public List<String[]> chartSteps() throws Exception` | The steps of the waterfall drawn on the page on show ({name, dollars, "total" or ""}), empty when none is drawn. |
| 1047 | 1 | `public int monthSteps() throws Exception` | How many steps the model's month has, whole (PeopleScreen.cityMonth()). |
| 1050 | 3 | `public List<String> nothingSteps() throws Exception` | The names of the model's month's steps with nothing in them, as the chart's line names them. |
| 1055 | 1 | `public static String nothingWords()` | The line that names what is $0 this month, its first words. |
| 1058 | 1 | `public static String monthWide()` | The words of the lower half's two lines that stand for a chart and a table. |
| 1059 | 1 | `public static String debtWide()` |  |
| 1062 | 15 | `public List<String> wordsBetween(String from, String to) throws Exception` | The shown words standing between the first words that hold `from` and the first that hold `to` (down the sheet); empty when `from` is not on the page. |
| 1079 | 11 | `public String[] cellOf(String label) throws Exception` | The figure and the line under a figure that says this label, in the panel's strip or in Wide's card: {value, note} (note empty for none); null when no such figure is shown. |
| 1091 | 5 | `private static String firstWords(Node n)` |  |
| 1098 | 7 | `public List<String[]> putBy() throws Exception` | WHAT THEY HAVE PUT BY's four figures as the screen works them out: {label, figure, line}. |
| 1107 | 9 | `public List<String> putByChips() throws Exception` | The words of the chips under the put-by figures as the screen makes them (new nodes outside a draw), in order. |
| 1118 | 6 | `public List<String> debtState() throws Exception` | The debt survey's filters as they stand: tier, stage, "adult" or "household", "annual" or "month". |
| 1130 | 17 | `public String[] debtFigures() throws Exception` | The three debt figures of the survey as the model has them under the filters now: holding a card balance, the debt service ratio and late card balances, as the page writes a share. |
| 1148 | 1 | `private static String share(double v)` |  |
| 1151 | 1 | `public boolean hasSurvey() throws Exception` | Whether a yearly survey stands on file (the "Latest yearly survey" chip then shows it, and otherwise the month). |

### THE LAND OFFICE (slice D1) (lines 1153-1317)

| line | len | member | says |
|---:|---:|---|---|
| 1158 | 1 | `public static String km2(double km2)` | A size in km² as the office writes the city's: "107.8 km²" (LandScreen.km2Figure()). |
| 1161 | 3 | `public String priceWords(ham.citybuildersim.LandParcel p)` | An offer's price as the office writes it in the money the toggle pays in: today's local price converting, its dollar price from the vault. |
| 1166 | 4 | `public String gapWords(ham.citybuildersim.LandParcel p)` | The money a short offer is short of, in the money the toggle pays in, as the funding page words it: the model's gap. |
| 1172 | 6 | `public String[] best() throws Exception` | The best N as the model says it (D2): its count, how many are listed, the total in the toggle's money, the other money and the button's words. |
| 1180 | 14 | `public List<String> worthWords() throws Exception` | The figures the worth cards say, from the model (D2): the margin's chip and its two bars, the ground's share of a House and a Bakery, and the ore card's lines while the city owns any ore or oil. |
| 1196 | 8 | `public List<String> stripWords() throws Exception` | The strip's figures the figures row does not hold, label and value each (LandScreen.strip(): who waits, what the world asks, what investors pay). |
| 1206 | 1 | `public String[] groundWords() throws Exception` | The ground's words for the best N now, as groundFigures() has them: the free now and its room, and what the best N leaves and its room (the last two empty with none listed). |
| 1209 | 11 | `public double[] buttonSize(String says) throws Exception` | The size of the first visible button of the sheet that says this, width and height, or null. |
| 1222 | 1 | `public boolean oreEmpty() throws Exception` | Whether the Ore card has nothing to say (no ore, no oil owned): the panel gives it one line. |
| 1225 | 5 | `public List<Integer> funding(int n) throws Exception` | The funding page for the best `n` opened (the office itself where the city can pay them); the plots' ids. |
| 1232 | 8 | `public List<String> fundingFacts(List<Integer> ids) throws Exception` | What the funding page says for these plots, from the model: the gap in money and the loans' names. |
| 1242 | 7 | `public List<String> sideLabels() throws Exception` | The side chips' words, by side, and the sectors that wait for ground by name: what the office says of them. |
| 1250 | 1 | `public List<String> waiting() throws Exception` |  |
| 1253 | 1 | `public int[] picked() throws Exception` | The side and the place the office has picked (-1 for none). |
| 1256 | 1 | `public static String mapDoor()` | The words the Pick on the map button, the map door, says. |
| 1259 | 13 | `public void enterRow(String says) throws Exception` | The pointer put on the row that says this: its own hand on entering (an offer's lights it on the map). |
| 1274 | 1 | `public int[] litOffer() throws Exception` | The offer the map draws lit for a row, {side, place}; -1 and -1 with none. |
| 1277 | 1 | `public static String fundIt()` | The words of the one pill when the money is short. |
| 1283 | 18 | `public boolean clickOffer(int side, int place) throws Exception` | A click on the free ground of an offer, on the map beside the panel (MapView.clickOnPlot()): of the plots in its box the first whose owner is that offer (LandMap.pick()). |
| 1303 | 14 | `public boolean clickCity() throws Exception` | A click on a plot of the city's own ground, on the map beside the panel: true when the map took it as an offer's (it must not). |

