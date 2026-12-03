# PeopleScreen.java - 5,887 lines · 257 methods · 46 constants · interface

`ham/citybuildersim/ui/PeopleScreen.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The People tab and its second page, Household money.
> 
> Since 0.7.27 in the style Build got in 0.7.24 and 0.7.25 and the land
> office in 0.7.26 (Jerus, on the screens not yet redone: "the others are
> still full of text and the design could be more intuitive and fun").
> People is one scrolling page that leads with pictures - the age pyramid
> with a settled city's shape as a ghost, the month as a waterfall, why
> people come as a bridge, care as Build's rings, the homes as a gauge, the
> households as a mosaic of who lives in them, the people outside the
> families as tiles, and the skill ladder as bars - with every table behind
> "details" and every paragraph behind an (i). Household money is a page of
> its own, joined to People by a two-chip strip in the head: the grid of
> household cells with the open cell's books beside it, the city's month as
> a waterfall, and what the households have put by.
> 
> Nothing the old page printed is gone: the design study's inventory (the
> project's spec-people-0727.md, section 1) says where each figure and each
> paragraph went. What the page says is worked out in methods that make no
> node - peopleCells(), homes(), bridge(), outsideTiles(),
> ladder(), verdict(), cityMonth() and the rest - so a probe can read every
> word on a played city without the toolkit; the drawing methods lay them
> out.
> 
> Split out of UserInterface on 2026-09-18. The panels the grid opens into
> (THE MONEY BLOCKS BOTH PANELS SHARE) and the tier table's bar are as they
> were, but for the fees named apart and the rows below the rule measured
> against a basket (0.7.27). The page reveals the open cell itself now:
> revealTop and revealBottom are its own, read by its own scroll.
> 
> Since 0.8.26 (study UP4, docs/studies/spec-screens-in-place.md) the People
> page is kept between redraws, the study's pilot: drawPage() runs through
> Kept over the nodes it made last month (UserInterface.keepMenu()), so a
> month that lands sets its figures on the page on show instead of building
> another. Since KP7 Household money has a pool of its own too. KeptCheck
> holds both kept pages to ones built new.

**Uses:** [Palette](Palette.md) (649), [Kept](Kept.md) (388), [PanelPieces](PanelPieces.md) (82), [AgeBand](AgeBand.md) (65), [Pieces](Pieces.md) (59), [Household](Household.md) (41), [HouseholdAccounts](HouseholdAccounts.md) (38), [PayTier](PayTier.md) (35), [HouseholdBalance](HouseholdBalance.md) (32), [FamilyModel](FamilyModel.md) (28), [FamilyStructure](FamilyStructure.md) (27), [WageBand](WageBand.md) (23), [AdultStage](AdultStage.md) (22), [Migration](Migration.md) (20), [CityNeeds](CityNeeds.md) (14), [CareType](CareType.md) (11), [Unemployment](Unemployment.md) (11), [PopulationManager](PopulationManager.md) (10), [Icons](Icons.md) (10), [UnemployedHousehold](UnemployedHousehold.md) (8), [JobType](JobType.md) (7), [PopulationCohorts](PopulationCohorts.md) (6), [LabourMarket](LabourMarket.md) (6), [EducationType](EducationType.md) (6), [Formats](Formats.md) (5), [Statement](Statement.md) (5), [Equity](Equity.md) (5), [BuildAdvice](BuildAdvice.md) (4), [BuildScreen](BuildScreen.md) (3), [SummaryScreen](SummaryScreen.md) (3)... and 21 more

**Used by (6):** [HouseholdDebtPanel](HouseholdDebtPanel.md), [KeptBench](KeptBench.md), [PanelBench](PanelBench.md), [Pieces](Pieces.md), [SectorScreen](SectorScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 64 | PEOPLE (0.7.27) |
| 145 | · what the page remembers between draws |
| 217 | · THE PANEL'S FRAME (UX9, 2026-12-01) |
| 378 | THE WORDS. Everything the page says, worked out without a node, each |
| 500 | · homes |
| 571 | · the month |
| 709 | · why they come |
| 815 | · outside the families |
| 909 | · work |
| 981 | THE DRAWING |
| 1073 | · the vitals |
| 1148 | · the pyramid |
| 1288 | · the month |
| 1489 | · why they come |
| 1690 | · care |
| 1747 | · homes |
| 1798 | · households |
| 2404 | · outside the families |
| 2631 | · work |
| 2905 | THE TABLES BEHIND "details", and the pieces they share with the |
| 3256 | HOUSEHOLD MONEY: CAN THE PEOPLE OF THIS CITY AFFORD TO LIVE IN IT? |
| 3552 | HOUSEHOLD MONEY, DRAWN |
| 3784 | · THE PANEL'S FORM OF THE PAGE (UX9, 2026-12-01) |
| 4325 | HOUSEHOLD MONEY BY LIFE STAGE (HS3): the month's transfers and taxes. |
| 4797 | · · the retired |
| 4810 | · · and outside the families |
| 5110 | THE MONEY BLOCKS BOTH PANELS SHARE |
| 5532 | · · the month |
| 5777 | THE TIER TABLE, AS A TABLE. |
| 5883 | · Small helpers so the report screens stay readable. Shared by the sector |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 124 | `PeopleScreen.OUT_OF_WORK_SHORT` | `CityNeeds.JOBLESS_SHORT` | Under this share out of work, nobody is spare: amber, "jobs going unfilled". |
| 127 | `PeopleScreen.OUT_OF_WORK_HIGH` | `CityNeeds.JOBLESS_HIGH` | Over this share out of work, high: amber (Toronto runs 8.0% and Madrid 9.0%, the high end of the big rich-country cities). |
| 130 | `PeopleScreen.OUT_OF_WORK_FAR` | `CityNeeds.JOBLESS_FAR` | Over this, a city in trouble: red, and the share at which nobody moves here for work (Migration.ARRIVALS_STOP_OUT_OF_WORK). |
| 212 | `PeopleScreen.PANEL_PAGES` | `{ "People", "Household money" }` | The two pages of People, as the panel's tabs and the wide head's chips: the page itself, then Household money. |
| 346 | `PeopleScreen.COUNT_MILLIS` | `600` | How long the headcount counts and the month's bars grow when a month lands (Jerus's "fun": the number moves). |
| 369 | `PeopleScreen.STILL_FAKED` | `"What this model does not do yet:\n" + "· Nobody has an age.Each band holds a...` | What the model does not do yet: the four lines of the old page's eight that are still true (0.7.27). |
| 661 | `PeopleScreen.BORN` | `Palette.PEOPLE_LIGHT, MOVED_IN = Palette.PEOPLE` | The born and the arrived: the people teal's light step and the teal. |
| 668 | `PeopleScreen.DIED_OF_AGE` | `Palette.PEOPLE_DARK, DIED_OF_ILLNESS = Palette.BUSINESS, DIED_KILLED = Palett...` | The dead by cause: of age the dark teal, of illness the violet, the killed the pink, the aged out a light blue, and since R0b the causes of 1900 (typhoid, TB, childbirth and the rest) CATEGORIES' sand, the fifth colou... |
| 672 | `PeopleScreen.LEFT_WORK` | `Palette.PEOPLE_DARK, LEFT_BROKE = Palette.MONEY, LEFT_CRIME = Palette.BUILDING` | The leavers by why: for want of work the dark teal, broke the blue, driven out by crime the pink. |
| 994 | `PeopleScreen.CARD` | `"-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";" + "...` | The Build card ground every card on both pages stands on. |
| 1151 | `PeopleScreen.PYRAMID_HALF` | `200` | How wide half of the widest band is drawn, at most. |
| 1492 | `PeopleScreen.WHY_INFO` | `"The city draws people the way Migration strikes it each month: every post " ...` | WHY PEOPLE COME's (i): what the bridge is. |
| 1532 | `PeopleScreen.JOBS_PULL_TIP` | `"What the rent and the crime make of the jobs' draw, never above ×1: a dear o...` | What the rent and the crime make of the jobs' draw, never above ×1: the chip's tip, the panel line's. |
| 1536 | `PeopleScreen.SENIOR_TIP` | `"Good senior care lifts the homes' draw only - a quarter of what brings peopl...` | Good senior care lifts the homes' draw only: its chip's tip, the panel line's. |
| 1548 | `PeopleScreen.ROOM_TIP` | `"The people the city's homes comfortably hold - people, not homes - weighted ...` | The homes' box's tip. |
| 1952 | `PeopleScreen.TILE_MIN` | `64` | The narrowest a tile is drawn; anything smaller folds into "+n more". |
| 1955 | `PeopleScreen.TILE_TEXT` | `TILE_MIN - 13` | The room a tile has for words at its narrowest: TILE_MIN less its padding and the gap between tiles; a short name wraps to two lines in it. |
| 1958 | `PeopleScreen.STRIPS` | `{ "retired", "families", "outside" }` | The mosaic's three strips' names, in the order mosaic() returns them. |
| 1961 | `PeopleScreen.HOUSEHOLDS_WIDE` | `"The treemap and every household by shape and pay tier"` | What the matrix's line says in the panel, where the treemap and the table are Wide's (UX9). |
| 2023 | `PeopleScreen.SHAPES_ACROSS` | `2` | The shape rows a panel strip has across. |
| 2053 | `PeopleScreen.DOTS_WIDE` | `6 * 11` | The width the members' dots are given in a panel row, so the names stand in a line: six dots and their gaps. |
| 2157 | `PeopleScreen.Strip.UNUSED` | `" "` | What the "+n more" label says while nothing folds: a space, never nothing (PT1-M4). |
| 2228 | `PeopleScreen.Strip.TILE_TALL` | `66` | How tall a strip is. |
| 2407 | `PeopleScreen.OUTSIDE_INFO` | `"Families are built from the adults who work, and their children." + "Everybo...` | OUTSIDE THE FAMILIES' (i): who they are, the old page's words. |
| 2749 | `PeopleScreen.WORK_WIDE` | `"The skill ladder, the licensed professions and every post in the city are ta...` | What the panel's one line says for the work's three tables (UX9). |
| 2784 | `PeopleScreen.LADDER_INFO` | `"open = posts this band can be put into(licensed posts are on the " + "chips ...` | The ladder's (i): the old legend. |
| 3313 | `PeopleScreen.IN_DOLLARS` | `"Every figure on this page is in dollars, not the thousands the rest of the "...` | The page's (i): what its money is counted in. |
| 3318 | `PeopleScreen.PAID_IN_ORDER` | `"The order is fixed: the payslip first, then rent, then the fees and the card...` | The order a household pays in, and what happens when it comes up short: the verdict's (i). |
| 3325 | `PeopleScreen.WITHOUT_ENOUGH` | `"Kinds of working household: a family shape at a pay tier and an adult stage,...` | WITHOUT ENOUGH's tooltip: what a kind of working household is, and what short of enough means. |
| 3557 | `PeopleScreen.BESIDE` | `1200` | The narrowest page that sets the open cell's books beside the grid; under it they stack. |
| 3619 | `PeopleScreen.COMMON_HOUSEHOLD` | `"The most common household; click a cell for another"` | What stands over the books of the household shown with no cell open: said so, with where to go for another. |
| 3722 | `PeopleScreen.VERDICT_WIDE` | `900` | How wide the verdict's sentence runs in Wide before it wraps. |
| 3782 | `PeopleScreen.KINDS_ACROSS` | `3` | How many kinds stand across in the fold of who goes hungry. |
| 3860 | `PeopleScreen.GRID_WIDE` | `"Every kind of household by pay tier is a table"` | What the panel says where the grid's table stands: one Open wide. |
| 3937 | `PeopleScreen.MONTH_WIDE` | `"The month as a chart, from the wages to what was saved"` | What stands for the two things of the lower half that keep their wide form in the panel: each one line and Open wide. |
| 3938 | `PeopleScreen.DEBT_WIDE` | `"Debt by kind, with the income and payment burdens, is a table of eight columns"` |  |
| 3941 | `PeopleScreen.SHORT_NAME` | `110` | The room a kind's name keeps in a row of the panel's one-line form, so it wraps at words and is never crushed by the figures beside it. |
| 4039 | `PeopleScreen.VERDICT_CHIP` | `96` | The room the verdict's chip takes in the panel ("on savings", the longest word, and its gap). |
| 4103 | `PeopleScreen.QUIET_BOOKS` | `"Click a cell to open its books"` | The quiet card's first line. |
| 4345 | `PeopleScreen.LIFE_NOTE` | `"Estates transfer existing wealth.Investment taxes are paid from investment r...` | What stands under the estates and taxes in both forms. |
| 4442 | `PeopleScreen.CARS_INFO` | `"Bought out of savings past the same cushion a share is, so income " + "decid...` | The cars' (i): the old note. |
| 4535 | `PeopleScreen.BAR_ROOM` | `new javafx.geometry.Insets(8, 0, 0, 0)` | The room over the flow bar in a cell's statement: one object (KP2b), set where it is not that already (Pieces.vMargin). |
| 4537 | `PeopleScreen.TIER_COL` | `96` | How wide a tier column is, and the household's name column: wide enough for a cell and a head at the label's size (UX9; the page is 1,440 across). |
| 4538 | `PeopleScreen.SHAPE_COL` | `244` |  |
| 4545 | `PeopleScreen.MATRIX_COLUMNS` | `"people.matrixColumns"` | The key a matrix grid keeps its columns under - the household's name, then the tiers with earners - made once for each count in the grid's life (KP2b) and added to it at each draw as one list. |
| 4766 | `PeopleScreen.BELOW_THE_RULE` | `"Below the rule: the retired, on a pension and no wage; the out of work, " + ...` | The section captions' (i): who is below the rule, and what their one cell says. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 60 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 152 | `private int shownMonth` | The month at the last draw of the page being watched, or -1: a month landing on it counts LIVING HERE up. |
| 155 | `boolean yearView` | Whether the month's waterfall shows the last twelve months, from the history, instead. |
| 158 | `final java.util.Set<String> detailsOpen` | Which "details" are open, by name; kept while the game runs, as the page's place is. |
| 161 | `private Region monthCard, homesCard, workCard` | The cards the vitals' doors scroll to, as last drawn. |
| 164 | `final Kept.Pool pool` | The People page's kept nodes (Kept; study UP4): the page is drawn over them on each redraw. |
| 170 | `final Kept.Pool moneyPool` | Household money's kept nodes (KP7): a pool of its own, since the two pages are two screens to keepMenu() - an arrival at either forgets the pool it draws from, and People's nodes are never handed to Household money's. |
| 215 | `private javafx.scene.control.ScrollPane panelBody` | The scroller of the page drawn in the panel (PanelPieces.body), which the cells' doors scroll; null before the first panel draw. |
| 1248 | `private double share, settled, widest` |  |
| 1249 | `private final Region bar` |  |
| 2084 | `private int[] shown` |  |
| 2142 | `private List<Piece> pieces` |  |
| 2143 | `private double total, widest` |  |
| 2145 | `private double[] counts` | The households' counts at the last set(), or null before the first. |
| 2146 | `private final List<TileNodes> tiles` |  |
| 2147 | `private final VBox more` |  |
| 2148 | `private final Label moreLabel` |  |
| 2149 | `private final Tooltip moreTip` |  |
| 2305 | `final String shape` |  |
| 2306 | `final VBox box` |  |
| 2307 | `final Label name` |  |
| 2308 | `final Tooltip tip` |  |
| 2310 | `final HBox ramp` | Under a family's tile, else null. |
| 2868 | `private double open, queue, scale` |  |
| 2869 | `private final Region q` |  |
| 3254 | `boolean householdPerFamily` | Whether the per-tier table shows one family or the whole city. |
| 3303 | `String openCell` | Which cell is open: "tier:shape", with ":YOUNG" for that stage, or "OUT:" and a ledger's key. |
| 3306 | `boolean revealOpened` | Set by a click that opens a cell, so the panel it opened is brought into view. |
| 3309 | `javafx.scene.Node revealTop` | What this draw should bring into view, once, when the books stack under the grid: the grid's top and the panel's foot. |
| 3310 | `javafx.scene.Node revealBottom` |  |
| 3560 | `private Books books` | The books' pane as last drawn, for the scroll to hold the panel at the top of the view. |
| 3563 | `final HouseholdDebtPanel debtPanel` | HC2's survey filters persist with this page, independently of the open household. |
| 3566 | `private boolean booksHooked` | Whether the scroll listener is on the menu's scroller yet: once, for the window's life. |
| 3622 | `private String shownCell` | The key whose books this draw shows: the cell open, or with none open the most common household's (never kept in openCell). |
| 4121 | `private VBox grid` |  |
| 4122 | `private javafx.scene.Node panel` |  |
| 4581 | `private List<Integer> shownTiers` | The tiers drawn as columns in this draw of the grid, by index, set by affordabilityGrid() and read by the rows it draws under. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 5831 | **type** `final class PeopleScreen` | The People tab and its second page, Household money. |
| 62 | 1 | `PeopleScreen(UserInterface ui)` |  |

### PEOPLE (0.7.27) (lines 64-144)

| line | len | member | says |
|---:|---:|---|---|
| 133 | 1 | `static String outOfWorkTone(double jobless)` | The out-of-work rate's verdict: red far too high, amber high or short of hands, green between. |
| 136 | 3 | `static String goingShortTone(double hunger)` | GOING SHORT's verdict, on the share of people eating less than a basket (HouseholdBalance.getHungerRate()): NEEDS YOU's FOOD row's lines since UX4 (amber over 1%, red over 10% until then), as the sidebar's Food circle... |
| 141 | 3 | `static String sickTone(double sick)` | OFF SICK's verdict: red over 12% of the workforce, amber over 6%. |

### what the page remembers between draws (lines 145-216)

| line | len | member | says |
|---:|---:|---|---|
| 173 | 6 | `void forget()` | A new city or a load: nothing has just landed, and nothing of the last city's pages is kept. |
| 181 | 5 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): no household of the last one's is open. |
| 187 | 9 | `void showPopulationInfoMenu()` |  |
| 202 | 5 | `void drawPage(boolean landed)` | The People page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 209 | 1 | `boolean narrow()` | Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page's methods ask this too. |

### THE PANEL'S FRAME (UX9, 2026-12-01) (lines 217-377)

| line | len | member | says |
|---:|---:|---|---|
| 228 | 40 | `private void drawPanelPage(boolean landed)` | The page drawn in the panel: PanelPieces' head over its body. |
| 270 | 13 | `private void settle(boolean landed, javafx.scene.Node vitals, Pieces.Waterfall[] grow)` | The page's two moving parts as the month turns: the headcount counts and the bars grow on a month that landed, and a count still running is stopped otherwise. |
| 285 | 59 | `private void drawWidePage(boolean landed)` | The wide page: today's, the frame over the page's own scroller. |
| 349 | 12 | `javafx.scene.layout.FlowPane pageChips(boolean onPeople)` | The two-chip strip in both pages' wide heads: People, then Household money, the open one marked and no arrows (UX9: the way back is the path line's). |

### THE WORDS. Everything the page says, worked out without a node, each (lines 378-499)

| line | len | member | says |
|---:|---:|---|---|
| 384 | 1 | **type** `record Cell(String label, String value, String note, String tone, String where)` | One of the vitals: what it reads, its note, its verdict and where its door goes. |
| 387 | 37 | `Cell[] peopleCells()` | The seven vitals: living here, out of work, the homes, off sick, going short, orphans, no home. |
| 426 | 5 | `double[] unhousedByBand()` | The people with no door, by age: the children and others the families left (FamilyModel) and the adults who lost their home (Unemployment). |
| 433 | 4 | `ShortRow orphansRow()` | The orphans' row of Household money's "who goes short": what they ate at the last sale and whether a voucher feeds them; null with no orphan counted. |
| 442 | 8 | `String orphansWords(ShortRow fed)` | What is true of the orphans in the model, in full: nobody's wage feeds them, food assistance (when the dial is on) does, and they get sick and die as often as the unhoused (Unemployment's two constants). |
| 452 | 6 | `String unhousedWords()` | What is true of the people with no home: they get sick and die faster (Unemployment's two constants). |
| 460 | 9 | `static String outOfWorkNote(double jobless, double unemployed, long unfilled)` | OUT OF WORK's note: the count, and the verdict the old page printed under it. |
| 474 | 10 | `String goingShortNote()` | GOING SHORT's note, short enough for its cell (UX9): the money half when there is one, else what the shops handed over. |
| 486 | 1 | `String goingShortWords()` | GOING SHORT's whole, which of the two hungers it is and who was not measured: Pieces' note, for the tooltip. |
| 489 | 3 | `static String goingShortToneOf(HouseholdBalance bal)` | GOING SHORT's colour: no reading (HouseholdBalance.isHungerMeasured()) is no verdict. |
| 494 | 5 | `static String shareWords(double share)` | A share in words, "under 1%" when it rounds to nothing but is not nothing. |

### homes (lines 500-570)

| line | len | member | says |
|---:|---:|---|---|
| 512 | 12 | **type** `record Homes(double built, double needed, double spare, double onSite, double shares, double doubled, boole...` | The homes, in one verdict (0.7.27). |
| 515 | 5 | `String cellNote()` _(in PeopleScreen.Homes)_ | SPARE HOMES' note: the old cell's words. |
| 522 | 1 | `boolean isShort()` _(in PeopleScreen.Homes)_ | Fewer doors than households by a whole one or more: the gauge's last segment, the verdict's colour unless everybody is housed (by sharing). |
| 526 | 1 | `static boolean isOne(double n)` | Whether a count of households reads "1": the one that takes the singular (UX9: "1 flatshares" was said). |
| 529 | 1 | `static String flatshares(double n)` | "1 flatshare", "5 flatshares". |
| 532 | 1 | `static String households(double n)` | "1 household", "5 households". |
| 534 | 36 | `Homes homes()` |  |

### the month (lines 571-708)

| line | len | member | says |
|---:|---:|---|---|
| 581 | 4 | **type** `record Month(boolean year, boolean available, double start, double end, double born, double died, double in...` | The month's flows, or the year's (yearView): where the headcount started, the four flows with what made up the dead and the leavers, and where it ended. |
| 583 | 1 | `double net()` _(in PeopleScreen.Month)_ |  |
| 586 | 49 | `Month month(boolean year)` |  |
| 637 | 5 | `static void unsplit(List<Slice> parts, double total)` | Whatever of a total its parts do not account for, as a grey part of its own: an older save's month. |
| 648 | 3 | `boolean drawStruck()` | Whether Migration struck (or the save carried) this month's draw: a city with people draws somebody. |
| 652 | 1 | `private static double finite(double v)` |  |
| 675 | 16 | `List<String[]> monthEvents()` | The month's events, as chips in the card's head: each a state of the model, nothing random. |
| 693 | 15 | `String milestone()` | "100,000 people in March 2031": the last of 1k, 10k, 100k and 1M the history's population crossed in the last twelve months, or null. |

### why they come (lines 709-814)

| line | len | member | says |
|---:|---:|---|---|
| 719 | 3 | **type** `record Bridge(double jobs, double perJob, double jobDraw, double jobsPull, double homesFor, double homeDraw...` | The draw as Migration struck it: the jobs' half and its pull (the rent's and the crime's, never above 1), the homes' half and its pulls (senior care, the rent, the crime), the target, and the city against it, with the... |
| 723 | 74 | `Bridge bridge()` |  |
| 799 | 6 | `static String firstSentence(String text)` | A paragraph's first sentence: what a card shows, the rest behind its (i). |
| 807 | 4 | `static String roomWords(double draws, double living)` | "1,158 room to grow", or "more than it draws by 5,989". |
| 813 | 1 | `static String times(double x)` | A multiplier: "×1.01". |

### outside the families (lines 815-908)

| line | len | member | says |
|---:|---:|---|---|
| 818 | 1 | **type** `record Tile(String name, String icon, double count, String split, String tone, String series, String where)` | One of the five tiles: its name, icon, count, its split, the history series its sparkline draws, and its door. |
| 820 | 26 | `List<Tile> outsideTiles()` |  |
| 848 | 10 | `static String byBand(double[] perBand)` | "21 babies · 1 child · 27 teens": who, by age, where there is anybody; "nobody" where there is not. |
| 860 | 10 | `static String oneOf(AgeBand b)` | One of a band: "baby", "child", "teen". |
| 872 | 5 | **type** `record Pool(List<Slice> in, List<Slice> out, double droppedOffEi, double paid, double premiums, double perC...` | The pool's month: in, out, and the EI line under it. |
| 874 | 1 | `double inTotal()` _(in PeopleScreen.Pool)_ |  |
| 875 | 1 | `double outTotal()` _(in PeopleScreen.Pool)_ |  |
| 878 | 30 | `Pool pool()` |  |

### work (lines 909-980)

| line | len | member | says |
|---:|---:|---|---|
| 912 | 1 | **type** `record Rung(WageBand band, double open, double queue, double chance, double premium, double reach)` | One rung of the skill ladder: the posts this band can be put into, everyone queueing for them, the chance, the pay and how far it reaches. |
| 914 | 16 | `List<Rung> ladder()` |  |
| 932 | 3 | `static String payTone(double premium)` | The pay chip's verdict: red over 1.05x, the city paying over the odds to staff a band (as the ladder's rows were). |
| 937 | 23 | `String[] labourWords()` | The labour line: surplus, shortage or balance, in the old page's words. |
| 962 | 18 | `String pulledWords()` | The pay chips' (i): what paying over the going rate is pulling, in the old page's words. |

### THE DRAWING (lines 981-1072)

| line | len | member | says |
|---:|---:|---|---|
| 986 | 6 | `static VBox card(double gap)` | A card on the Build card ground: RAISED, radius 8, a 1 px EDGE. |
| 998 | 13 | `static HBox cardHead(String title, String info, javafx.scene.Node...right)` | A card's own small heading, in the section heads' grey, and whatever sits at its right. |
| 1013 | 7 | `static Label words(String text, int size, String colour)` | Words that wrap, at a size, in a colour. |
| 1022 | 6 | `static Label figure(String text, int size, String colour)` | A figure, in the mono face, at a size, in a colour. |
| 1033 | 13 | `VBox details(String name, String caption, javafx.scene.Node...inside)` | "details ▸": a fold the player opens, remembered by `name` while the game runs - every table on the page is behind one. |
| 1048 | 10 | `void scrollTo(javafx.scene.Node target)` | The page brought to a card: the scroller it is in (the panel's body, or the menu's) set so the card sits near the top. |
| 1060 | 5 | `void toServices(String area, String page)` | Services on one of its pages: an area and a page of it, as its strips name them. |
| 1067 | 5 | `void toBooks(String cellKey)` | Household money with a cell open: its key as openCell keeps it. |

### the vitals (lines 1073-1147)

| line | len | member | says |
|---:|---:|---|---|
| 1076 | 13 | `VBox vitals()` | The seven cells, each a door: the waterfall, the Work card, the Homes card, Services, Household money, the orphans' books, the unhoused's. |
| 1091 | 11 | `private Runnable[] vitalDoors()` | Where each of peopleCells()' doors goes, in their order. |
| 1104 | 10 | `javafx.scene.layout.GridPane panelFigures()` | The seven cells as the panel's figures: two rows of four and three (PanelPieces.figures), the same words and doors. |
| 1120 | 15 | `void countUp(javafx.scene.Node vitals)` | LIVING HERE counts from last month's headcount to this one's (the history's population a month back to the model's now) over COUNT_MILLIS - only on a month that landed while the page was watched. |
| 1137 | 10 | `static Label headcount(javafx.scene.Node vitals)` | LIVING HERE's figure in the vitals as drawn (the wide bar's, or the panel's figures), or null. |

### the pyramid (lines 1148-1287)

| line | len | member | says |
|---:|---:|---|---|
| 1158 | 4 | `static String bandColour(AgeBand b)` | A band's colour: who it is, not how it is doing - the dependants the light teal, the working age the teal, the retired the dark (0.7.27; the working bands were GOOD green before, a verdict on nothing). |
| 1164 | 3 | `static String ages(AgeBand b)` | The ages a band holds, as its caption: "18–69", "85–120". |
| 1174 | 71 | `VBox pyramidCard()` | WHO LIVES HERE: the six bands mirrored about an axis, widest at the top's scale, each with the shape a settled city would have as a 1 px outline behind it (PopulationCohorts.equilibriumShare()) - the city's 68% adults... |
| 1247 | 40 | **type** `static final class Mirror extends javafx.scene.layout.Pane` | One band of the pyramid: a bar centred on the axis, `share` of the widest's scale, and the settled share's outline. |
| 1252 | 11 | `Mirror()` _(in PeopleScreen.Mirror)_ | Its three bars, made once in its life (Kept: a kept Mirror is told each month's figures by set()). |
| 1265 | 8 | `void set(double share, double settled, double widest, String colour)` _(in PeopleScreen.Mirror)_ | This band's share, the settled city's, the widest band's, and its colour: laid out again only when one moved. |
| 1274 | 12 | `protected void layoutChildren()` _(in PeopleScreen.Mirror)_ |  |

### the month (lines 1288-1488)

| line | len | member | says |
|---:|---:|---|---|
| 1291 | 3 | `static String signedPeople(double v)` | The people a waterfall column moves, signed: "+142", "−293", "under 1". |
| 1301 | 86 | `VBox monthCard(Pieces.Waterfall[] grow)` | THIS MONTH: the headcount at the start and the end over the columns, and the waterfall - born, died (stacked by cause), moved in, moved out (stacked by why), and the net. |
| 1393 | 6 | `String notStruck()` | What the bridge and the month's popovers say before the month's draw has been struck: a city that has not run its first month, or one saved before 0.7.27 kept the month, read before its first month here. |
| 1401 | 5 | `static List<Slice> negated(List<Slice> parts)` | The same parts taken away: a waterfall's step down is negative, and so are its parts. |
| 1408 | 14 | `VBox skillBar(double[] mix)` | A skill mix as a bar, in whole people, with its table under it. |
| 1424 | 43 | `void arrivalsPopover(javafx.scene.Node anchor)` | Moved in's popover: who arrived by skill, which of them hold a licence, and why. |
| 1469 | 19 | `void departuresPopover(javafx.scene.Node anchor)` | Moved out's popover: who left by skill, and why the educated go first. |

### why they come (lines 1489-1689)

| line | len | member | says |
|---:|---:|---|---|
| 1505 | 17 | `VBox bridgeBox(String caption, String value, String under, String tone, Runnable go, String tip)` | One box of the bridge: a caption over a figure, and what a click on it does. |
| 1524 | 6 | `static Label op(String glyph)` | An operator between the bridge's boxes. |
| 1540 | 6 | `private static String jobsTip(Bridge b)` | The jobs' box's tip: what a post supports, and the door to the Work card. |
| 1552 | 5 | `private static String drawsTip()` | The draw's tip: the month's target, which arrivals chase. |
| 1559 | 1 | `private static String pullsTip(Bridge b)` | The three pulls on the homes' draw together: the tip of the senior, rent and crime chips. |
| 1562 | 8 | `private HBox housingRow(Bridge b)` | The housing ring and its sentence: how much of the draw can find somewhere to live. |
| 1572 | 18 | `private VBox whyBox(Bridge b, double wide)` | The draw's verdict as a chip with its reason and the (i), and under it the trades that are shrinking; `wide` is the room the reason has. |
| 1592 | 8 | `private VBox bridgeNotStruck()` | The card before the month's first draw: one sentence of why there is nothing yet. |
| 1601 | 50 | `VBox bridgeCard()` |  |
| 1657 | 22 | `VBox bridgePanel()` | WHY PEOPLE COME in the panel (UX9): the formula as plain lines, one under another - the jobs' draw, the pull of the rent and the crime, the homes' draw, its three pulls, and the city this good draws - then what is liv... |
| 1681 | 8 | `private static HBox door(HBox line, String tip, Runnable go)` | A line of the panel's formula with its tip, and where a click goes when it goes anywhere. |

### care (lines 1690-1746)

| line | len | member | says |
|---:|---:|---|---|
| 1692 | 54 | `List<javafx.scene.Node> careAlerts()` | Under the rings, only when they fire: death care's two alerts, and the unburied. |

### homes (lines 1747-1797)

| line | len | member | says |
|---:|---:|---|---|
| 1750 | 47 | `VBox homesCard()` | HOMES: households wanting a door against the doors, what is on site, one verdict and one line. |

### households (lines 1798-2403)

| line | len | member | says |
|---:|---:|---|---|
| 1801 | 20 | `static String shortShape(FamilyStructure s)` | A household shape's tile words: short, the full name in its tooltip (0.7.27; the members are drawn). |
| 1829 | 9 | `static HBox members(int[] byBand)` | A household's members, drawn: an adult a full dot, a teen and a child smaller, a baby smaller still, a senior or an elder half filled - in the teal's steps, so "Large family" reads as two adults and four children and ... |
| 1840 | 27 | `static javafx.scene.Node member(AgeBand b)` | One member's glyph. |
| 1869 | 5 | `static int[] membersOf(FamilyStructure s)` | The members of a shape, as members() counts them. |
| 1876 | 5 | `static int[] one(AgeBand b)` | One adult, for the outside strip's tiles: a household of one. |
| 1883 | 1 | **type** `record Piece(String name, String full, double count, int[] members, double[] tiers, String cellKey)` | One tile of the mosaic: its members, its words, how many, its tier mix (families only) and where a click opens. |
| 1886 | 64 | `List<List<Piece>> mosaic()` | The mosaic's three strips: the retired, the families, and the people outside them. |
| 1964 | 30 | `VBox householdsCard()` | HOUSEHOLDS: the mosaic (the panel: a row to a shape), the totals, the (i) and the matrix behind details. |
| 1996 | 18 | `private VBox stripRows(List<List<Piece>> strips)` | The wide mosaic: a strip to a line, its tiles as long as their households. |
| 2016 | 5 | `private static double count(List<Piece> strip)` | The households a strip holds. |
| 2030 | 21 | `private VBox shapeRows(List<List<Piece>> strips)` | The panel's households (UX9): a line to a strip with its count, and under it a row to a shape, two across and the biggest first: its members drawn, its short name whole, its count, and under a family its tier ramp. |
| 2056 | 25 | `private VBox shapeRow(Piece p)` | One shape of household as a row of the panel: its members, its short name, its count, and its tier ramp under a family. |
| 2083 | 19 | **type** `static final class Dots extends HBox` | A household's members, drawn in a row of a width of its own: a picture of the game's own, told who by set(). |
| 2087 | 7 | `Dots()` _(in PeopleScreen.Dots)_ | Its width is made once in its life. |
| 2096 | 5 | `void set(int[] byBand)` _(in PeopleScreen.Dots)_ | Draws these members, only where they are not the ones drawn. |
| 2104 | 11 | `static String tileTip(Piece p)` | What hovering a shape's tile or row says: its full name, its households, its tiers, and where a click goes. |
| 2117 | 13 | `static HBox rampKey()` | The key to the ramp under a family's tile or row: a sample of the six steps and what they are. |
| 2141 | 262 | **type** `static final class Strip extends javafx.scene.layout.Pane` | One strip of the mosaic, laid out at whatever width the card gives it. |
| 2160 | 14 | `Strip()` _(in PeopleScreen.Strip)_ | The "+n more" tile and the strip's size, made once in its life (Kept: a kept Strip is told each month's households by set()). |
| 2181 | 38 | `void set(List<Piece> pieces, double total, double widest, boolean families, PeopleScreen screen)` _(in PeopleScreen.Strip)_ | This strip's households: the tiles of the last draw kept, and filled again, for every shape of household still here (a tile is its shape's: same name, members and tier ramp, wherever the sort now puts it); one for a s... |
| 2221 | 5 | `private static String shapeOf(Piece p, boolean families)` _(in PeopleScreen.Strip)_ | What a tile's nodes are made of: its members, its words, and under a family its tier ramp. |
| 2230 | 68 | `protected void layoutChildren()` _(in PeopleScreen.Strip)_ |  |
| 2304 | 46 | **type** `private static final class TileNodes` _(in PeopleScreen.Strip)_ | One tile's nodes: the members drawn, the short name, the count, and under a family the tier ramp. |
| 2312 | 16 | `TileNodes(Piece p, boolean families, String shape)` _(in PeopleScreen.Strip.TileNodes)_ |  |
| 2330 | 19 | `void fill(Piece p, PeopleScreen screen)` _(in PeopleScreen.Strip.TileNodes)_ | The piece's words, its click and its tooltip set again. |
| 2352 | 4 | `static String hex(javafx.scene.paint.Color c)` _(in PeopleScreen.Strip)_ | A colour as the style sheets write it: "#93e2da". |
| 2358 | 24 | `static HBox ramp(double[] tiers, boolean inDraw)` _(in PeopleScreen.Strip)_ | A family's tiers along its foot: six segments as wide as their households, unskilled light to elite dark. |
| 2384 | 7 | `static String rampShape(double[] tiers)` _(in PeopleScreen.Strip)_ | Which of a ramp's segments exist: the tiers with households, as a mask. |
| 2393 | 9 | `static void fillRamp(HBox r, double[] tiers)` _(in PeopleScreen.Strip)_ | A ramp's segments as wide as their households: the shape stands (rampShape), the widths move. |

### outside the families (lines 2404-2630)

| line | len | member | says |
|---:|---:|---|---|
| 2417 | 33 | `List<javafx.scene.Node> outsideRow()` | The five tiles (the panel: five rows in one card), the pool's month and EI, and the table by age behind details (Wide's, in the panel). |
| 2452 | 16 | `VBox outsideTile(Tile t)` | One tile: its icon, name, count, split, and a sparkline of the last ten years. |
| 2470 | 5 | `String outsideTip(Tile t)` | What hovering an outside tile or row says: its count, its split, the line, where a click goes, and what is true of the orphans and the unhoused. |
| 2480 | 24 | `VBox outsideLine(Tile t, boolean last)` | One outside tile as a row of the panel (UX9): its icon, its name with the count, the split in words under them, and the last ten years' line at the right; a hairline under it but the last. |
| 2506 | 26 | `void openOutside(String name)` | Where an outside tile's click goes: Services for the students and the prisons, the books for the rest. |
| 2534 | 44 | `javafx.scene.Node spark(double[] series, int months, double tall)` | A sparkline of the last `months` of a history series, in the people teal; a dash with no history. |
| 2580 | 33 | `VBox poolCard()` | The pool's month, in against out, and EI: what it paid against what the premiums raised. |
| 2615 | 15 | `VBox poolBar(String caption, List<Slice> parts, double scale)` | One of the pool's two bars, on the two's common scale, with its parts named under it. |

### work (lines 2631-2904)

| line | len | member | says |
|---:|---:|---|---|
| 2637 | 110 | `VBox workCard()` | WORK: its five figures, the labour line, the ladder drawn, the professions, three tables behind details (the panel: the figures as the page's row, each rung two lines, and one line for the three tables, which are Wide... |
| 2752 | 4 | `private List<javafx.scene.Node> ladderKey()` | The ladder's key: what the filled bar is, and what the outlined one, in label size. |
| 2763 | 19 | `static String wantedNote(WantedPosts wanted)` | The posts the wages are priced on beyond the open ones (LD1): what the city's businesses wanted and the staffing gate would not let them open for want of these workers (WantedPosts), as a sentence to follow the minimu... |
| 2793 | 3 | `static String capitalised(String s)` | "Doctors" from "doctors". |
| 2797 | 4 | `static VBox mini(String caption, String value, String tone)` | A small figure under a caption, for the Work card's strip. |
| 2803 | 3 | `static String rungFigures(Rung r)` | What a rung says of its bar: "414 open · 689 queue". |
| 2808 | 1 | `static String chanceChip(Rung r)` | A rung's chance chip's words. |
| 2811 | 1 | `static String payChip(Rung r)` | A rung's pay chip's words. |
| 2814 | 5 | `List<String> poolSmallWords()` | The pool's small lines as they start, for the bench to read their type: the two bars' words, the end of EI, the cover. |
| 2821 | 11 | `private HBox rungChips(Rung r, String pulled)` | A rung's chips, chance, pay and reach, and the (i) after them: label size on both forms. |
| 2834 | 15 | `HBox rung(Rung r, double scale, String pulled)` | One rung: its name, the queue as an outline with the open posts filled over it, the figures, the chips. |
| 2851 | 14 | `VBox rungLines(Rung r, double scale, String pulled)` | One rung in the panel (UX9): its name, its figures and its chips with the (i) on a line, and the bar under it at the card's width. |
| 2867 | 37 | **type** `static final class Pair extends javafx.scene.layout.Pane` | The queue as a tinted outline and the open posts filled over it, on one scale. |
| 2872 | 11 | `Pair()` _(in PeopleScreen.Pair)_ | Its three bars, made once in its life (Kept: a kept Pair is told each month's figures by set()). |
| 2885 | 7 | `void set(double open, double queue, double scale)` _(in PeopleScreen.Pair)_ | The posts open, the queue for them, and the scale they share: laid out again only when one moved. |
| 2893 | 10 | `protected void layoutChildren()` _(in PeopleScreen.Pair)_ |  |

### THE TABLES BEHIND "details", and the pieces they share with the (lines 2905-3255)

| line | len | member | says |
|---:|---:|---|---|
| 2911 | 18 | `javafx.scene.layout.GridPane mixTable(double[] mix, double total)` | Who arrived, or who left, by the skill they hold. |
| 2932 | 40 | `javafx.scene.layout.GridPane outsideTable(Unemployment u, FamilyModel families, double[] noDoor)` | Everybody outside the families, by age. |
| 2981 | 81 | `javafx.scene.layout.GridPane shapeMatrix(FamilyModel families)` | Household shape down the side, pay tier across the top. |
| 3068 | 24 | `String oneMarketNote(PopulationManager pm)` | The bands this month's fill joined into one market, in a sentence, or null when none were (0.7.18): workers take the best-paid post they qualify for, so bands paying the same share the shortage. |
| 3094 | 56 | `javafx.scene.layout.GridPane ladderTable(PopulationManager pm, LabourMarket market, double[] studying)` | The skill ladder: what each band has, what it can take, and what it costs. |
| 3152 | 58 | `javafx.scene.layout.GridPane professionTable(PopulationManager pm, LabourMarket market)` | The posts only a licence can fill. |
| 3212 | 32 | `javafx.scene.layout.GridPane jobTable(long[] jobs, long[] vacancies, double[] fillRates, double[] jobWage)` | Every kind of post the city has built, and how well it is staffed. |

### HOUSEHOLD MONEY: CAN THE PEOPLE OF THIS CITY AFFORD TO LIVE IN IT? (lines 3256-3551)

| line | len | member | says |
|---:|---:|---|---|
| 3329 | 27 | `Cell[] moneyCells()` | The five money vitals: what they keep, what rent takes, who goes short, the income behind it, and how many kinds of working household end the month short. |
| 3358 | 3 | `private Runnable moneyDoor(Cell c)` | The door a money vital opens, or null: GOING SHORT's is the shops that feed them. |
| 3370 | 2 | **type** `record Verdict(String tone, String word, String words, String whole, int kinds, int shortKinds, List<Kind> ...` | The verdict over the grid (0.7.27), counting every row drawn: the working households' cells by what their month leaves; the rows below the rule - the retired, the out of work, the students, the orphans, the prison, th... |
| 3374 | 4 | **type** `record Kind(String label, double people, double households, String key)` | A kind of household below the rule that goes hungry or lives on savings: the ledger's label, its people and its households, and the key its cell opens under. |
| 3376 | 1 | `String words()` _(in PeopleScreen.Kind)_ | The kind and its count, as the fold of "who they are" lists it. |
| 3379 | 48 | `Verdict verdict()` |  |
| 3429 | 5 | `static String lowerFirst(String s)` | "out of work, EI run out": a label in a sentence, its first letter only lowered - and not an acronym's. |
| 3445 | 4 | `static boolean hungry(Household own)` | Going hungry, for a row below the rule: the baskets it asked for at the price were fewer than it needs - the money half of the hunger, as getHungryAtFullShelves() counts it, but for the meals eaten out, which that fig... |
| 3451 | 3 | `static double leftAgainstBasket(Household own)` | What a month leaves one of a row below the rule, against a basket (0.7.27; against what it wanted before). |
| 3462 | 6 | `double rowLeft(Household own)` | What the grid's one wide cell says a month leaves one of a row below the rule, in thousands: the retired through their statement, as their pension and their rent make one, and everybody else against a basket. |
| 3470 | 21 | `List<Household> belowTheRule(HouseholdBalance bal, FamilyModel families)` | The rows below the rule, in the grid's order: the retired, then everybody outside the families. |
| 3493 | 5 | `static String gridKey(Household c)` | A family's stage key (the young append ":YOUNG"), or "OUT:" and the ledger's key for the rest. |
| 3506 | 39 | `List<Pieces.Step> cityMonth()` | The city's month, as the waterfall's steps, in dollars: the wages, what comes off them and what is added, take-home, what it is spent on - the bank's account fees a step of their own (0.7.27; the statement left them o... |
| 3547 | 4 | `static String signedMoney(double dollars)` | Money on the waterfall, signed and compact: "−$36.8M". |

### HOUSEHOLD MONEY, DRAWN (lines 3552-3783)

| line | len | member | says |
|---:|---:|---|---|
| 3577 | 6 | `void showHouseholdMenu()` | The residents' own books - the last participant in this economy that did not have any. |
| 3589 | 5 | `void drawHousehold()` | The Household money page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the moneyPool, and what KeptBench runs kept and built new for KeptCheck. |
| 3596 | 21 | `String commonCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The key of the most numerous kind of working household (or, with no family, of the most numerous row below the rule); empty for none. |
| 3625 | 62 | `private void drawWideHousehold()` | The page in Wide: the head with its chips, the five vitals, the verdict, the grid beside the books of a household, then the lower half. |
| 3689 | 8 | `VBox debtCard()` | HC2: the current month or latest annual survey, by tier, stage and counting unit. |
| 3699 | 14 | `private VBox moneyVitals()` | The five money vitals as a bar, centred. |
| 3715 | 5 | `private javafx.scene.layout.GridPane moneyFigures()` | The five money vitals as the panel's figures, in one row (PanelPieces.figures): the same words and the same door. |
| 3725 | 14 | `private HBox verdictRow()` | The verdict over the grid, its chip and its one sentence, and the two chips that say one household or all of them. |
| 3741 | 11 | `private javafx.scene.layout.FlowPane viewsStrip(Pos at, double wrap)` | "One household" and "All of them": what a cell of the grid counts, in both forms. |
| 3757 | 5 | `private VBox kindsFold(Verdict v)` | The kinds that go hungry or live on savings, by name with their people, in a fold of Wide under the verdict (UX9: the verdict says how many in one sentence, and these are who): two or three kinds across, at the label'... |
| 3763 | 6 | `private VBox kindsList(Verdict v)` |  |
| 3771 | 9 | `private VBox kindsGroup(String head, String tone, List<Kind> kinds)` | One group of kinds under its head, in three columns. |

### THE PANEL'S FORM OF THE PAGE (UX9, 2026-12-01) (lines 3784-4324)

| line | len | member | says |
|---:|---:|---|---|
| 3795 | 4 | **type** `record TierLine(int tier, String name, double wage, int kinds, int shortKinds, double homes, double keeps, ...` | One pay tier with earners as the panel's row: its wage, how many of its kinds end the month short, and what its households keep. |
| 3797 | 1 | `String kindsWords()` _(in PeopleScreen.TierLine)_ | "8 of 16 kinds short". |
| 3801 | 18 | `List<TierLine> tierLines(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | Every pay tier with earners, as the grid's columns have them: the model's figures of the tier, one line each. |
| 3821 | 1 | `private String keepsWords()` | What the tier row's figure is: one household's or the whole tier's. |
| 3824 | 1 | `private String tierHint()` | ...and the section's hint over them, in the view it is in. |
| 3827 | 31 | `private HBox tierRow(TierLine t)` | One pay tier as a row: "Unskilled · $23 a wage" and its kinds short at the left, what every household of the tier keeps at the right. |
| 3863 | 3 | `private HBox gridWide()` | The whole line a row of the panel's grid says of the tiers that earn nothing: "No elite earns here". |
| 3871 | 64 | `private void drawPanelHousehold()` | The page in the panel: the five figures, the verdict, the open household's books, then the tiers, the retired, the outside and the lower half stacked (the next slice's cards, each behind Open wide where it will not fit). |
| 3948 | 21 | `VBox panelShortRows(List<ShortRow> rows)` | WHO GOES SHORT's rows in the panel: each kind of household's name and its voucher on one line, a bar of the baskets it got under it with the words for them at its end; every row, as Wide has them. |
| 3971 | 10 | `private VBox shortBar(ShortRow r, double scale)` | One kind's row with its bar: name and voucher over the bar and the baskets it got. |
| 3983 | 5 | `private VBox shortLine(ShortRow r)` | One kind's row on a line: the name, the baskets it got, and its voucher. |
| 3989 | 8 | `private Label shortName(ShortRow r)` |  |
| 3998 | 5 | `private Label shortGot(ShortRow r)` |  |
| 4004 | 7 | `private Label shortChip(ShortRow r)` |  |
| 4012 | 5 | `private static VBox shortRow(javafx.scene.Node...lines)` |  |
| 4019 | 5 | `private VBox panelDebt()` | HOUSEHOLD DEBT in the panel: the filters, the three figures and the month's line; its table by kind is Open wide. |
| 4026 | 11 | `private VBox panelVerdict()` | The verdict in the panel: the chip and its one sentence, and under them the strip that says one household or all of them. |
| 4042 | 14 | `private javafx.scene.Node panelBooks(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, VBox[] opened)` | The open household's books as a card in the panel: its statement under a close link. |
| 4058 | 4 | `private static String yearBasket(Consumption.YearPoint basket)` | The year's basket, in one sentence (both forms). |
| 4064 | 1 | **type** `record ShortRow(int row, String name, double got, String gotWords, String chip)` | One kind of household's groceries at the last sale, worked out without drawing it (pure: the probe reads them). |
| 4067 | 17 | `List<ShortRow> shortRows()` | Every kind of household with anybody in it, the hungriest first: its baskets got per basket needed, and how many hold a food voucher (0.7.45). |
| 4086 | 15 | `VBox goesShortRows()` | ...as ranked bars: a row a kind, its bar the baskets it got per basket needed. |
| 4106 | 7 | `VBox quietBooks()` | With no cell open, the books' place says what goes there. |
| 4120 | 76 | **type** `static final class Books extends javafx.scene.layout.Pane` | The grid and the open cell's books: side by side at BESIDE and wider - the grid at its own width, the books in the rest, held at the top of the view while the grid scrolls past - and the books under the grid below that. |
| 4125 | 1 | `Books()` _(in PeopleScreen.Books)_ | A picture on a kept page (KP7): made empty through Kept.of, and told its two children by set(). |
| 4131 | 5 | `void set(VBox grid, javafx.scene.Node panel)` _(in PeopleScreen.Books)_ | The grid and the books it is told to lay out, put in as its children only where they differ (a layout is asked for then; a month that changes neither the nodes nor which are there lays out as its parts ask). |
| 4137 | 1 | `boolean beside(double w)` _(in PeopleScreen.Books)_ |  |
| 4140 | 3 | `public javafx.geometry.Orientation getContentBias()` _(in PeopleScreen.Books)_ | Its height follows its width: beside or stacked. |
| 4144 | 8 | `protected double computePrefHeight(double width)` _(in PeopleScreen.Books)_ |  |
| 4153 | 1 | `protected double computeMinHeight(double width)` _(in PeopleScreen.Books)_ |  |
| 4155 | 1 | `protected double computePrefWidth(double height)` _(in PeopleScreen.Books)_ |  |
| 4157 | 15 | `protected void layoutChildren()` _(in PeopleScreen.Books)_ |  |
| 4174 | 13 | `private double held(double panelHeight)` _(in PeopleScreen.Books)_ | How far down the books sit so their top stays at the top of the view, within the grid's height. |
| 4189 | 6 | `static javafx.scene.control.ScrollPane scrollerOf(javafx.scene.Node n)` _(in PeopleScreen.Books)_ | The scroll pane this sits in - up through its skin's viewport - or null. |
| 4198 | 11 | `void hookBooks()` | The menu's scroll moves the books with it: one listener, for the window's life, laying the books out again. |
| 4218 | 35 | `void reveal()` | THE GRID AND ITS BOOKS ARE WHAT GETS REVEALED, when they stack: the top of the grid to the top of the view and the panel landing under it, both on screen at once - or, when they do not both fit, the panel's foot, whic... |
| 4255 | 1 | `static boolean nothing(double dollars)` | What a figure of dollars is when the page would write it "$0": under half a dollar either way (signedMoney's own rule). |
| 4258 | 4 | `static String lower(String name)` | A line's name for the sentence that names the lines of nothing: its first letter small, unless it opens an acronym ("EI premiums"). |
| 4264 | 1 | `static String nothingWords(List<String> names)` | The one line that names what is $0 this month, in both forms: the statement's, the chart's and the estates'. |
| 4267 | 1 | **type** `record ChartMonth(List<Pieces.Step> drawn, List<String> nothing)` | The city's month as the chart draws it: the steps with something in them, and the names of the steps with nothing, in the chart's order. |
| 4270 | 9 | `ChartMonth chartMonth()` | cityMonth() without its $0 steps (a total is always drawn), which are named in a line under the chart instead. |
| 4281 | 19 | `VBox cityMonthCard(HouseholdAccounts hh)` | THE CITY'S MONTH in Wide: the chart without its $0 steps, what was saved since the founding, the estates and taxes, and the statement behind details. |
| 4302 | 22 | `private List<javafx.scene.Node> panelMonth(HouseholdAccounts hh)` | THE CITY'S MONTH in the panel: the month's net first, then the statement's lines with something in them, the lines of nothing named in one, and the chart behind Open wide. |

### HOUSEHOLD MONEY BY LIFE STAGE (HS3): the month's transfers and taxes. (lines 4325-5109)

| line | len | member | says |
|---:|---:|---|---|
| 4333 | 1 | **type** `record MoneyLine(String label, double amount)` | The model's month, in dollars; every amount comes from its owning ledger. |
| 4335 | 8 | `List<MoneyLine> lifeMoney()` |  |
| 4349 | 19 | `VBox lifeMoneyLines()` | The estates and investment taxes in Wide: the lines with something in them, the lines of nothing named in one. |
| 4370 | 15 | `VBox lifeMoneyPanel()` | ...and in the panel, as the statement's lines are. |
| 4390 | 4 | **type** `record MonthLine(String label, String shortName, double dollars, String tone, boolean total)` | One line of the city's month as the statement says it: its words, the short name the line for what is nothing uses (and a scope's key), its dollars, the tone of its figure (null: plain) and whether it is a total. |
| 4392 | 1 | `boolean nothing()` _(in PeopleScreen.MonthLine)_ | Whether the page would write it "$0": a total never is left out. |
| 4396 | 34 | `List<MonthLine> monthLines(HouseholdAccounts hh)` | The city's month as the statement it was, with the bank's account fees on a line of their own (0.7.7): every line, the zeros too, the net last. |
| 4432 | 8 | `VBox cityStatement(HouseholdAccounts hh)` | The statement in Wide, whole: every line of monthLines(), the zeros too. |
| 4448 | 6 | `static VBox statCard(String caption, String value, String tone, String line, String info)` | A small figure card: a caption, the figure, a line, and its (i). |
| 4456 | 1 | **type** `record PutBy(String label, String value, String tone, String note, String info)` | One of WHAT THEY HAVE PUT BY's four figures as both forms say it: its label, the figure, its tone, the line under it and its (i) (null for none). |
| 4459 | 16 | `List<PutBy> putBy(HouseholdBalance bal)` | The four figures, from the model's own sums: saved, owed, the month's dividends and the cars. |
| 4477 | 9 | `javafx.scene.layout.GridPane putByCards(HouseholdBalance bal)` | WHAT THEY HAVE PUT BY: saved, owed, the month's dividends, and the cars. |
| 4488 | 5 | `private javafx.scene.layout.GridPane putByFigures(HouseholdBalance bal)` | ...as the panel's figures in one row, with the cars' (i) as the tooltip. |
| 4498 | 35 | `List<javafx.scene.Node> putByChips(HouseholdBalance bal, FamilyModel families, boolean lines)` | The two chips under the figures: who is at the credit ceiling, and who flatshares because one wage won't cover a home - each opens the cell. |
| 4547 | 12 | `private static List<javafx.scene.layout.ColumnConstraints> matrixColumns(int tiers)` |  |
| 4561 | 8 | `List<Integer> earningTiers(HouseholdAccounts hh, FamilyModel families)` | The pay tiers drawn as columns, by index: those with earners in some family, or with households; every tier when none has (a column of dashes is worse than none). |
| 4571 | 8 | `String noEarnersWords(HouseholdAccounts hh, List<Integer> shown)` | The tiers that have no column or row, said once: "No senior professional, professional or elite earns here", or null when every tier earns. |
| 4586 | 106 | `VBox affordabilityGrid(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | Household shape down the side, pay tier across the top, and in every cell what that household has left at the end of the month. |
| 4694 | 24 | `private VBox tierHead(HouseholdAccounts hh, FamilyModel families, int t)` | A tier's head over its column: its name, and under it what one earner of the tier was paid. |
| 4720 | 11 | `private Label tierCell(HouseholdAccounts hh, HouseholdBalance bal, int t)` | "Every household of that tier", one tier's cell: the average of the column above it, ringed when the tier is going short. |
| 4736 | 7 | `private static Label moneyCell(String text, String tone, String more)` | A figure's cell in the grid (gridCell's, right-aligned) with a style of its own after the figure's: set whole, once, since a kept cell is never built on the style it was handed back with (KP7). |
| 4745 | 19 | `int gridSectionRow(javafx.scene.layout.GridPane grid, String key, String caption, int line)` | A rule and a caption across the matrix, with the (i) that says who is below it: a different kind of household. |
| 4781 | 1 | **type** `record Other(String section, String caption, String label, Household own, double perHousehold)` | One row below the rule: the section it is under (its key and its caption), the ledger, and what a month leaves one household of it, in dollars. |
| 4793 | 49 | `List<Other> others(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The retired, the out of work, the students, the orphans, the prison and the owner families, as rows of the same matrix. |
| 4844 | 12 | `int otherRows(javafx.scene.layout.GridPane grid, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, int line)` | The rows below the rule as rows of the grid, each section under its caption. |
| 4858 | 16 | `int otherRow(javafx.scene.layout.GridPane grid, String label, Household own, double perHousehold, double homes, int line)` | One matrix row for a household with no tier: a name, then one wide cell. |
| 4876 | 1 | **type** `private record Tint(double shown, String tone, String wash)` | How a row below the rule reads: what a month leaves one household or all of them, its tone, and the wash behind it. |
| 4892 | 14 | `private Tint tint(Household own, double perHousehold, double homes)` | A ZERO IS NOT A SURPLUS. |
| 4908 | 8 | `private String otherTip(Household own)` | What hovering a row below the rule says. |
| 4918 | 5 | `private void toggleCell(String key)` | A cell clicked: its books open, or close when they are the ones open; the page is drawn again and brings them into view. |
| 4925 | 1 | `private static String ofThem(double homes)` | What "N of them" says of a row's households. |
| 4932 | 29 | `javafx.scene.Node wideCell(Household own, double perHousehold, double homes)` | cashCell's cell, one row wide: the same tint, the same ring, the same click - with the headcount inside it, because the tier columns it spans have nothing of their own to say about this household. |
| 4966 | 31 | `HBox otherPanelRow(Other o)` | A row below the rule in the panel (UX9): the name, how many of them, and what a month leaves one of them, tinted and clicked as the grid's wide cell is, a line each. |
| 5006 | 36 | `Label cashCell(HouseholdAccounts hh, FamilyModel families, FamilyStructure shape, PayTier tier, int tierIndex, AdultStage stage)` | One cell: what this household has left, and how badly. |
| 5058 | 51 | `VBox basketBlock(Household cell)` | What a full basket would have been, what they planned to spend, and where the difference came from. |

### THE MONEY BLOCKS BOTH PANELS SHARE (lines 5110-5776)

| line | len | member | says |
|---:|---:|---|---|
| 5132 | 11 | `private Label note(String text)` | A statement's note under a line, in a scope of its own (Kept, KP7): a note that comes and goes in a panel shifts no other label, and the notes are one kind, so any of them may be handed to any. |
| 5145 | 1 | `double booksWidth()` | How wide the open household's books are drawn: Statement's column, or the panel's own width in the panel (UX9). |
| 5148 | 1 | `double booksBar()` | How wide the flow bar is: the books' inside, less their padding. |
| 5151 | 4 | `String costMoney(double dollars)` | A cost, printed negative - but a cost of nothing reads "$0", never "-$0". |
| 5157 | 7 | `static String stakePct(double share)` | A stake, with enough decimals left on it to still say something. |
| 5172 | 7 | `static String shareOf(double part, double whole)` | What part is of whole - or a dash, when there is no whole to be part of. |
| 5181 | 6 | `static String monthsRun(double months)` | A run of months, said the way a person would say it. |
| 5189 | 9 | `Label panelBlockHead(String text)` | The small heading that divides a statement panel into blocks. |
| 5200 | 20 | `Label panelWho(HouseholdBalance bal, Household cell)` | How many of them there are, how big each one is, and how much of the city that is. |
| 5230 | 233 | `void positionBlock(VBox panel, HouseholdBalance bal, Household own)` | What one of these households HAS, what it OWES, what it OWNS and what all of that leaves it worth. |
| 5472 | 31 | `void ratioBlock(VBox panel, Household own, double income, double tax, String billsLabel, double bills, double fees, double shop...` | The same month again, as shares rather than figures. |
| 5513 | 40 | `VBox outsideStatement(HouseholdBalance bal, String cellKey)` | One of the people outside the families, and what a month does to them. |
| 5559 | 3 | `private void closeGone(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The open cell's key put away where its households have gone, before a page is drawn: the page is then the one with no cell open, at once. |
| 5564 | 10 | `private static boolean stands(String cellKey, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | Whether the cell under `cellKey` has households now, so books to show: statementOf() draws them where this says so. |
| 5576 | 17 | **type** `private record FamilyCell(int row, FamilyStructure shape, AdultStage stage)` | A cell of the grid as its key names it ("tier:SHAPE" or "tier:SHAPE:STAGE"). |
| 5578 | 1 | `PayTier tier()` _(in PeopleScreen.FamilyCell)_ |  |
| 5581 | 11 | `static FamilyCell of(String cellKey)` _(in PeopleScreen.FamilyCell)_ | ...null for a key that names none. |
| 5602 | 174 | `VBox statementOf(String cellKey, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families)` | The month of the cell under `cellKey` (the one open, or the default the page shows with none open), in full; null where it has no households. |

### THE TIER TABLE, AS A TABLE. (lines 5777-5882)

| line | len | member | says |
|---:|---:|---|---|
| 5820 | 26 | `HBox flowBar(double tax, double rent, double fees, double shops, double left, double width)` | Where a household's month went, as one bar. |
| 5848 | 11 | `Region barPart(double width, String colour, String what)` | One segment. |
| 5861 | 21 | `HBox flowKey()` | The key under the bar, so the colours mean something the first time. |

