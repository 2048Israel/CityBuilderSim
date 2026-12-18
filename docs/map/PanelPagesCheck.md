# PanelPagesCheck.java - 4,687 lines · 123 methods · 30 constants · harnesses

`ham/citybuildersim/PanelPagesCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> People, Services, Infrastructure and the Land office hold in the panel: every page of the four opens beside the map at
> the panel's width, keeps every word inside it and readable, and says the same of the city as the model does.
> 
> WHY (UX9, 2026-12-01). Study UX1's audit of the four tabs (docs/studies/ux1/audit-2-people-services.md): pages
> drawn for 1,480 px, alarms 1,470 px down in body text, books pages that were one chart and "details", charts of zeros
> for a building never built, three build buttons with four sets of words, one street need that lit Utilities' dot, and
> pages that contradicted themselves. A page in 560 px fails by being cut, not by throwing.
> 
> WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.PanelBench):
> 
>   1. EVERY PAGE OPENS IN THE PANEL, at PANEL_WIDTH beside the rail, the outer scroller still (one bar, the body's);
>      Wide lays it over the map, and Esc folds it back. At 1920 x 1080 and at the laptop's 1536 x 864.
> 
>   2. IT FITS AND READS, in the panel and wide: nothing past the sheet's side, no words cut to "…", no words over words,
>      no type under the caption's, none under the label's in a table, none under the body's in a paragraph.
> 
>   3. ONE BUILD BUTTON: every pill in the building pink says "Build for it".
> 
>   4. A MONTH LANDS on every page of the four in the panel, and the page still fits.
> 
>   5. SERVICES > HEALTH (slice A1, rewritten for UX20's mockups 4 and 5 by H-B): each page is opened by its screen's own door and fits, in both
>      windows, in the panel and wide; each page's head says the model's own figures (the getter in each label: the sick rate, the least served
>      care, the ground, the bill, what fees give back; Sickness', Healthcare's); a care at 1% is the head's big figure in the bad tone and the
>      Health tab's worst figure; a full cemetery is a warning in the card, the head, the alarm and the notices, red only while somebody lies
>      unburied, and with the ovens near full both facts are said (People says them by its worst three alarms and its care line); the causes
>      table lists exactly the causes the model says belong to the era; Health has no Books tab: its sheet is opened wide by the overview's
>      last line, "The books, wide" (and by the old door Health > Books), with the chart above the statement's lines and no click; and a
>      system with nothing spent shows one line and no picture below the sheet's tabs.
> 
>   6. SERVICES > EDUCATION (slice A2, rewritten for UX20's mockup 6 by H-B): each page (Overview, Schools, After school) is opened by its
>      own door and fits; the old doors (Basic ladder, College, University, Professions, Books) open their new homes and Policy > Wages has
>      no "The ladder"; each step of the basic ladder is its own seat's price (Education.feeFor()) split households and city by the subsidy's
>      dial; After school's posts are People > Work's and its "openings for graduates" are CityNeeds.hires(); the bill is getGrossCost(), the
>      tuition getFees() and the net's word follows its sign, in the money line and on the sheet, whose "tuition back" bar holds only the
>      households' share; a city with only its founding schools (EDU2) never says no school stands, nor that a share of no cost came back; a
>      city with no school at all says "no school stands" in the head, in the bad tone, and in one line on Schools and the sheet, with no
>      chart; "held up by" is said only while a stage is short and names it; a school somebody would come to has its Build and one nobody
>      would says so; the sheet's lines are there with no click.
> 
>   7. SERVICES > UTILITIES (slice A3): the road is Infrastructure's - with the streets listed short the Utilities dot is the power's
>      and water's own and no word of the road is on its pages; a dispatch that left load unserved is one story, the ring the smaller of
>      the peak hour's share and the share delivered, never "enough" over it, the dispatch's head saying the same; the books' lines are
>      on the page with no click, named the same in every town, with the sum of both and the $0 sales said.
> 
>   8. SERVICES > SAFETY (slice A3): the crime figure is not green over Canada's rate, nor "caught, not held", nor the dot; no fraction
>      of a person; no prison is one line and no chart; the police cost $0 only while the founding constabulary is said to be on shift;
>      the forecast stands beside the officers' one Build button; many cells and few prisoners say the spare.
> 
>   9. INFRASTRUCTURE > ROADS, TRANSIT, BOOKS (slice B1): FLOW's note in the first row says the share every business works at,
>      in the road's tone, in both forms, and no small line under the headline says it again; the second strip is gone and the trips with
>      nothing in them are one line; the works on site are the body's size; with no transit built the page is exactly one line and the one
>      build button, no dial and no zeros, and the fare is there once a line is on site or stands; the net has one label with its sign in
>      the figure, the statement's figures stand at the card's right, and no multiplier is drawn whatever the price level has drifted to; the
>      Books page says the upkeep of the roads and the lines (the model's one bill, and under transit's net that its repairs are there), transit's
>      costs and fares, the ports' dues and upkeep and their sum, every line on the page, and Services' books do not say the roads' upkeep.
> 
>  10. INFRASTRUCTURE > FREIGHT, PORTS (slice B2): Freight's table lists the goods the city can move in its era (FreightView.inPlay: the
>      town's jet fuel is not there), its heading clear above the first row, in both forms, with no word over word; the division strip is
>      All, Haulage, Rail and the Ports page has none; no depot and no track are one line and the one build button, no chart of zeros; no sea
>      terminal is one line, no bars, no berth rows, no table; a first terminal on site is listed with what is on site and no table, and a month's
> ... (44 more lines in the source)

**Uses:** [PanelBench](PanelBench.md) (342), [Money](Money.md) (158), [CityNeeds](CityNeeds.md) (96), [EducationType](EducationType.md) (62), [Palette](Palette.md) (54), [CareType](CareType.md) (42), [AdultStage](AdultStage.md) (35), [FollowBench](FollowBench.md) (32), [FamilyStructure](FamilyStructure.md) (32), [PayTier](PayTier.md) (30), [FreightView](FreightView.md) (29), [BuildingsTemplate](BuildingsTemplate.md) (25), [CausesOfDeath](CausesOfDeath.md) (24), [HouseholdAccounts](HouseholdAccounts.md) (24), [BuildAdvice](BuildAdvice.md) (21), [Household](Household.md) (17), [SafetyType](SafetyType.md) (16), [HouseholdFlow](HouseholdFlow.md) (16), [HouseholdBooks](HouseholdBooks.md) (16), [Healthcare](Healthcare.md) (15), [Icons](Icons.md) (15), [Ports](Ports.md) (13), [Alerts](Alerts.md) (12), [AgeBand](AgeBand.md) (8), [Crime](Crime.md) (8), [Good](Good.md) (7), [HouseholdBalance](HouseholdBalance.md) (7), [BuildingManager](BuildingManager.md) (6), [LandManager](LandManager.md) (6), [Statement](Statement.md) (6)... and 42 more

**Used by (1):** [DrawnEdgeCheck](DrawnEdgeCheck.md)

## Sections

| line | section |
|---:|---|
| 250 | 1 to 3: every page, in both windows and both forms |
| 298 | 14. the same pages in other cities |
| 365 | 5. Services > Health (UX20: mockups 4 and 5; Health has no Books tab, its sheet is the overview's last line) |
| 724 | 6. Services > Education (UX20: mockup 6; Education has no Books tab, its sheet is the overview's last line) |
| 1136 | 7. Services > Utilities |
| 1395 | 8. Services > Safety |
| 1593 | 9. Infrastructure > Roads, Transit: the four modes (UX21; the five tiles and the Books are gone) |
| 1840 | 10. Infrastructure > Freight, Ports (slice B2; UX21 S6b: one Freight page and the Ports) |
| 2141 | 11. People |
| 2538 | 12. People > Household money |
| 4226 | 13. The Land office |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 135 | `PanelPagesCheck.TABS` | `List.of("people", "services", "infrastructure", "land")` | The four tabs, by the walk's names. |
| 138 | `PanelPagesCheck.PX` | `1.5` | Two layout positions or sizes are the same to this (px): a layout's rounding. |
| 141 | `PanelPagesCheck.ALARM_ROW` | `40` | A door stands on a drawn alarm's row when it is within this of the alarm's line down the page (px): an alarm row's height. |
| 144 | `PanelPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 239 | `PanelPagesCheck.NOT_YET` | `java.util.Set.of()` | The pages whose slice is not done, which open wide and have no panel form yet (Frame.NARROW): the walk leaves them out until it is. |
| 301 | `PanelPagesCheck.MILLIONS` | `1e6` | The people a city of millions has at the least. |
| 304 | `PanelPagesCheck.TIMES` | `10_000` | The multiple of the young town the big one is: its people in the millions and its money with them. |
| 307 | `PanelPagesCheck.EACH` | `400` | How many of each of the city's own buildings it has besides. |
| 367 | `PanelPagesCheck.OVERVIEW` | `"services-health-overview", GENERAL = "services-health-general-care", CHILDCA...` |  |
| 371 | `PanelPagesCheck.HEALTH_PAGES` | `{ { OVERVIEW, "Overview" }, { GENERAL, "General care" }, { CHILDCARE, "Childc...` | Health's pages: the walk's name and the page the system's own strip names. |
| 400 | `PanelPagesCheck.DEAD` | `9` | The dead of the fixtures' months under a full ground. |
| 726 | `PanelPagesCheck.E_OVERVIEW` | `"services-education-overview", E_SCHOOLS = "services-education-schools", E_AF...` |  |
| 729 | `PanelPagesCheck.EDUCATION_PAGES` | `{ { E_OVERVIEW, "Overview" }, { E_SCHOOLS, "Schools" }, { E_AFTER, "After sch...` | Education's pages: the walk's name and the page the system's own strip names. |
| 1138 | `PanelPagesCheck.U_OVERVIEW` | `"services-utilities-overview", U_POWER = "services-utilities-power", U_WATER ...` |  |
| 1141 | `PanelPagesCheck.U_BOOKS` | `"services-utilities-books"` | The sheet's name in a label: Utilities has no Books page of the walk, it is opened by the money line's "Accounts" (booksOf). |
| 1187 | `PanelPagesCheck.UTILITIES_PAGES` | `{ { U_OVERVIEW, "Overview" }, { U_POWER, "Power" }, { U_WATER, "Water" } }` | Utilities' pages: the walk's name and the page the system's own strip names. |
| 1397 | `PanelPagesCheck.S_OVERVIEW` | `"services-safety-overview"` |  |
| 1400 | `PanelPagesCheck.S_POLICE` | `"services-safety-police", S_PRISONS = "services-safety-prisons", S_BOOKS = "s...` | Safety is one page (UX20): the names of its old Police, Prisons and Books pages stand for their old doors, which open the overview and the sheet. |
| 1403 | `PanelPagesCheck.SAFETY_PAGES` | `{ { S_OVERVIEW, "Overview" } }` | Safety's pages: the walk's name and the page the system's own strip names. |
| 1595 | `PanelPagesCheck.I_ROADS` | `"infrastructure-roads", I_TRANSIT = "infrastructure-transit"` |  |
| 1842 | `PanelPagesCheck.I_FREIGHT` | `"infrastructure-freight", I_PORTS = "infrastructure-ports"` |  |
| 2155 | `PanelPagesCheck.TEENS_AN_ADULT` | `2` | Teens to each adult of the town the orphan fixture puts in it: more than its families' shapes hold. |
| 2168 | `PanelPagesCheck.GROUND_ALERT` | `"Every burial plot is taken: the ground is full"` | The head of People's alert on a full ground. |
| 2195 | `PanelPagesCheck.GROUPS` | `{ { "POPULATION BY AGE", Icons.POPULATION }, { "THIS MONTH", Icons.ARRIVE }, ...` | The groups' heads in the page's order, each with the icon the page gives it. |
| 2199 | `PanelPagesCheck.NOTHING_NEEDS` | `"Nothing needs you here"` | The line People draws when no alarm stands. |
| 2683 | `PanelPagesCheck.retiredShown` | `new java.util.HashMap<>()` | The retired rows' cells as matrixCells() last read them, by form and view ("panel:left", "wide:cover"...), for retiredViewsAgree(). |
| 3175 | `PanelPagesCheck.DOCK_WINDOWS` | `{ { 1536, 958 }, { 1536, 864 } }` | The windows the docked books are measured in (HHS1): Jerus's own, the picture's (2026-12-13), and the laptop's. |
| 3178 | `PanelPagesCheck.DOCK_SHORT` | `24` | How far short of the Needs column the docked books may end and still stand "from the panel to the Needs column" (px): the alert row's gap and the dock's room for its bar. |
| 3607 | `PanelPagesCheck.NARROWED` | `1400` | The narrower window 12d narrows Jerus's to with the books open and no month drawn (REV-HHS1-c 4). |
| 4236 | `PanelPagesCheck.GAP_CHARACTERS` | `14` | "short US$98.4k": the longest a row's gap is, in characters. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 124 | `static int fails` |  |
| 125 | `static PrintStream out` |  |
| 162 | `static Game g` |  |
| 163 | `static PanelBench b` |  |
| 3428 | `private final java.util.ArrayDeque<Runnable> undo` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 122 | 4566 | **type** `public class PanelPagesCheck` | People, Services, Infrastructure and the Land office hold in the panel: every page of the four opens beside the map at the panel's width, keeps every word inside it and readable, and says the same of the city as the m... |
| 127 | 1 | `static void check(String label, boolean ok)` |  |
| 129 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 146 | 15 | `public static void main(String[] args) throws Exception` |  |
| 166 | 4 | `static List<String> tabs()` | The tabs this run holds: all four, or -Dpanel.tabs's. |
| 171 | 1 | `static boolean holds(String tab)` |  |
| 174 | 9 | `static void month() throws Exception` | A month played, its report to the console kept out of the check's. |
| 184 | 32 | `static void run() throws Exception` |  |
| 218 | 1 | `static void fresh() throws Exception` | The playtest's young town in a window of its own: each part of the check has its fixtures on a city no other part has moved. |
| 221 | 16 | `static void fresh(java.util.function.Function<GameFiles, Game> founded) throws Exception` | ...or another city, founded on the scratch folder it is given. |
| 242 | 7 | `static boolean wanted(String page)` | A page this run walks: all of a tab's, or those whose name starts with a -Dpanel.pages prefix (a slice's own run). |

### 1 to 3: every page, in both windows and both forms (lines 250-297)

| line | len | member | says |
|---:|---:|---|---|
| 252 | 25 | `static void walk() throws Exception` |  |
| 278 | 19 | `static void page(String page, double[] w) throws Exception` |  |

### 14. the same pages in other cities (lines 298-364)

| line | len | member | says |
|---:|---:|---|---|
| 310 | 16 | `static void fits(String city) throws Exception` | Every page of the tabs, in the panel and wide: its words whole, inside it and readable, its build buttons one wording. |
| 328 | 23 | `static void otherCities() throws Exception` | The 1900 city, with its era's causes and goods; and a city of millions, the young town's buildings and people TIMES over and EACH of every building of care, school, safety, road, line and port, with the long figures o... |
| 353 | 4 | `static void held(String what) throws Exception` | Section 2 on the page on show. |
| 359 | 5 | `static void build(String what) throws Exception` | Section 3 on the page on show. |

### 5. Services > Health (UX20: mockups 4 and 5; Health has no Books tab, its sheet is the overview's last line) (lines 365-723)

| line | len | member | says |
|---:|---:|---|---|
| 373 | 3 | `static List<CityNeeds.Need> needs() throws Exception` |  |
| 378 | 8 | `static void careMonth(Healthcare hc, double payroll, double upkeep, double[] offered, double[] affordable, double dead) throws ...` | One of the model's months of care: payroll and upkeep as they stand, the dead and the plots as given, nobody turned away. |
| 388 | 4 | `static boolean standing(java.util.function.Predicate<BuildingsTemplate> which)` | A building of these stands in the town. |
| 394 | 4 | `static boolean saysAny(String part) throws Exception` | The page on show says this in some words, whatever their case (an alert's head is in capitals). |
| 403 | 8 | `static void ovens(Healthcare hc, double share) throws Exception` | A month's dead under a ground with no plot free, with ovens this share of whose room they are (2: half of them have none). |
| 413 | 4 | `static void quietGround(Healthcare hc) throws Exception` | The unburied taken by ovens enough for all of them, then a month with nobody dead: the ground full and quiet. |
| 419 | 1 | `static String dollars(double thousands)` | Money as Services writes it in a head or a line: thousands of the model's, in dollars. |
| 425 | 8 | `static double[] leadingMoney(String figure)` | The money a figure leads with ("$4,235 (US$3,000)": 4235), in dollars, and half the worth of its last digit, what its rounding may hide; null where it leads with none. |
| 435 | 1 | `static String flow(double v)` | A flow as Services writes it ("under 1", "3"). |
| 438 | 9 | `static String groundFigure()` | The ground as Services words it (Healthcare.plotsRemaining(), getBurials(), monthsOfPlotsLeft()): a figure for the head's BURIAL GROUND and Death care's big figure. |
| 449 | 16 | `static void pagesFit(String area, String[][] pages) throws Exception` | A system's pages, each opened by its screen's own door, in both windows, in the panel and Wide: each is the page the strip names and every word of it fits (MoneyPagesCheck's fits). |
| 467 | 4 | `static void booksOf(String overview) throws Exception` | A system's books sheet by its own door: its overview's last line, "Accounts", pressed; the sheet opens wide. |
| 472 | 251 | `static void health() throws Exception` |  |

### 6. Services > Education (UX20: mockup 6; Education has no Books tab, its sheet is the overview's last line) (lines 724-1135)

| line | len | member | says |
|---:|---:|---|---|
| 732 | 4 | `static List<String> stepOf(List<String> words, EducationType stage)` | The words of a stage's step on the ladder from its name: who it teaches, out of how many, its seat's price, what that is, who pays it (seven words with the name). |
| 738 | 23 | `static void unbuiltNotices(String form, List<EducationType> nobody) throws Exception` | One complete notice on each eligible rung, no second or partial notice anywhere else on the page. |
| 763 | 8 | `static List<EducationType> unbuiltCourses(boolean wouldCome)` | A school of the adult courses the city has none of (no seat, nobody in class), and whether somebody would come to one built today. |
| 773 | 7 | `static int coursesBuilt()` | The adult courses the city has built (a seat, or somebody in class). |
| 782 | 3 | `static double peopleWorkPosts(SchoolingLadder.Row row) throws Exception` | The posts a step of the qualification ladder says, the figure People > Work shows: the band's open posts, a licence's own posts. |
| 787 | 3 | `static List<String> stepLines() throws Exception` | After school's lines, one to a step of the ladder, in the ladder's order ("pays $190 · 60 months · fees ... |
| 792 | 11 | `static void books(Education ed, double payroll, double upkeep, double forgave, double tuition) throws Exception` | The month's books put as the model's own restore takes them: payroll, upkeep, what the city forgave and the tuition collected, in thousands; the pipeline left as it stands. |
| 805 | 4 | `static List<String> inOrder(List<String> words, String from, String to)` | The words from the first that reads exactly this up to the first that reads exactly that, in the page's own order (the legend of a bar stands under its figure). |
| 811 | 4 | `static String netWord(double net)` | The word the net of the schools gets by its sign. |
| 817 | 8 | `static List<BuildingsTemplate> schools(EducationType only)` | Every school of this kind (any, with null) the city can build, from the model's own list of buildings. |
| 827 | 18 | `static void retire(EducationType only) throws Exception` | Every school of this kind (any, with null) demolished by the model's own means (BuildingManager.retire), then a month, so the model measures what is left. |
| 847 | 3 | `static long saying(String part) throws Exception` | How many words on the page on show hold this part. |
| 852 | 3 | `static String served(EducationType t) throws Exception` | The served share the model reads of a school, written as the page writes it. |
| 857 | 10 | `static void raise(EducationType kind, long quantity) throws Exception` | A school of this kind built on the spot (no construction), the treasury filled for it, quietly. |
| 868 | 267 | `static void education() throws Exception` |  |

### 7. Services > Utilities (lines 1136-1394)

| line | len | member | says |
|---:|---:|---|---|
| 1144 | 4 | `static void stand(BuildingsTemplate t, long quantity) throws Exception` | A building of the catalogue stood on the spot by the model's own means (BuildingManager.addStack, no construction), finished, and the page redrawn. |
| 1153 | 8 | `static void crimeMonth(double population, double cover) throws Exception` | A month of the model's own crime (Crime.advanceMonth), struck for a town of this many people with this share more of its adults out of work past their EI than Canada's, no cells, the officers the buildings give: the c... |
| 1163 | 4 | `static boolean noRoad() throws Exception` | The page on show says nothing of the road: no word of it, in the panel and wide. |
| 1169 | 4 | `static CityNeeds.Need rowOf(CityNeeds.Kind kind) throws Exception` | NEEDS YOU's row of a kind (null: none this month). |
| 1175 | 7 | `static String ladderTone(EducationType stage) throws Exception` | The style of a stage's name in the wide ladder page's table, which a fold holds: opened for the reading and shut again. |
| 1184 | 1 | `static String toneOf(int level)` | The one verdict's colour on a page: Build's, the sidebar's and the alert's (UX17). |
| 1190 | 5 | `static String afterNth(List<String> words, String label, int n)` | The word after the n-th (from 0) of a label in a page's words, or null. |
| 1196 | 129 | `static void utilities() throws Exception` |  |
| 1332 | 62 | `static void transfer() throws Exception` | The water works' power, which the water's books pay the power's (UtilitiesHandler.getWaterPowerPaid()): a coal plant and twelve water treatment works stood in the young town, and the model's own months run until the w... |

### 8. Services > Safety (lines 1395-1592)

| line | len | member | says |
|---:|---:|---|---|
| 1406 | 4 | `static boolean fractions() throws Exception` | A page's words with a fraction of a person in them ("15.7 caught"). |
| 1411 | 181 | `static void safety() throws Exception` |  |

### 9. Infrastructure > Roads, Transit: the four modes (UX21; the five tiles and the Books are gone) (lines 1593-1839)

| line | len | member | says |
|---:|---:|---|---|
| 1598 | 1 | `static String percent(double share)` | A share as the pages write it: a whole per cent. |
| 1601 | 5 | `static boolean rawMultiplier() throws Exception` | A multiplier drawn before its figure over a sane size ("x30698.129", "×30.7k"): the price level's drift written as a factor. |
| 1608 | 10 | `static void order(BuildingsTemplate t, long quantity) throws Exception` | A building ordered by the model's own means (Game.buildStack): it is on site until the months finish it. |
| 1620 | 1 | `static boolean once(String part) throws Exception` | The page on show says this line exactly once (the words of a line that wraps are one label). |
| 1623 | 4 | `static String roadTone()` | The tone the road's verdict is drawn in, from the model's own verdict on what the road serves. |
| 1629 | 1 | `static String roadAlarm(double flow)` | The sentence the Roads alarm says of the flow, from the model's own: every shop, plant and site works at its share of its output. |
| 1631 | 201 | `static void infrastructure() throws Exception` |  |
| 1834 | 5 | `static boolean spendingDoor() throws Exception` | The cost line's door pressed on the Roads page on show: Government's Spending opened. |

### 10. Infrastructure > Freight, Ports (slice B2; UX21 S6b: one Freight page and the Ports) (lines 1840-2140)

| line | len | member | says |
|---:|---:|---|---|
| 1845 | 11 | `static void berthTonnes(Ports.Cargo kind, double tonnes) throws Exception` | The month's tonnes of a kind of berth set through the division's own save and restore, the way a load puts them back: the condition at a berth's room, not a figure drawn. |
| 1858 | 9 | `static double haulField(String name, double to) throws Exception` | A figure of the month's haulage, read (NaN) or set, as the month strikes it. |
| 1869 | 9 | `static java.util.Map<Ports.Cargo, BuildingsTemplate> berthTemplates()` | The kinds of berth the city knows a template of (the kinds ROOM FOR MORE offers a choice for), in the page's order, each with the first template of it. |
| 1880 | 9 | `static void portsWords(String form, FreightView.PortsPage p, boolean wide) throws Exception` | The Ports page's words on a berth: the ring's calls line, the tiles' and choices' figures, each the model's (FreightView.PortsPage, Ports). |
| 1890 | 250 | `static void freightAndPorts() throws Exception` |  |

### 11. People (lines 2141-2537)

| line | len | member | says |
|---:|---:|---|---|
| 2144 | 4 | `static PanelBench.Vital vital(List<PanelBench.Vital> all, String label)` | The cells of People's figures row, by label: the page's seven. |
| 2150 | 3 | `static boolean deathRingFull(PanelBench.Card card) throws Exception` | Death care's card as Services works it out says full, in the ground's own colour, its ring the dead dealt with. |
| 2158 | 8 | `static void orphan() throws Exception` | Puts more teens in the town than its families hold, and lets a sale measure them: the children no family takes are the orphans. |
| 2171 | 4 | `static boolean pair(List<String> words, String label, String figure)` | True where `label` is followed by `figure` somewhere in the words: a row's name and its figure, wherever else the name stands. |
| 2177 | 4 | `static String after(List<String> words, String label)` | The word after the first word that reads exactly this: a head's caption and its figure, a tile's name and its figure; null for none. |
| 2183 | 10 | `static String doorWords(String door)` | What an alarm's door says on the page, by the door the alarm names (PeopleScreen.alarmDoor). |
| 2202 | 7 | `static boolean door(String form, boolean wide, String words, java.util.function.BooleanSupplier lands) throws Exception` | The page's door pressed, and where it landed read by `lands`; the page is opened again as it was. |
| 2210 | 327 | `static void people() throws Exception` |  |

### 12. People > Household money (lines 2538-4225)

| line | len | member | says |
|---:|---:|---|---|
| 2541 | 13 | `static int[] workingKinds()` | What the model says of the kinds of working household: how many have households, and how many end the month short of nothing. |
| 2556 | 12 | `static List<Integer> matrixTiers()` | The tiers the matrix draws as columns, by index: those with earners or households, and any a retired household retired from. |
| 2570 | 6 | `static List<String> flowLabels(String key)` | The labels of the nodes a household's flow (HouseholdFlow.of) or a tier's (HouseholdFlow.ofTier) draws, by the cell's key. |
| 2578 | 11 | `static Sankey flowOf(String key)` | The month's flow of a family's cell or of a tier ("tier:N"), as the books draw it: HouseholdFlow.of() or ofTier(). |
| 2591 | 9 | `static void flowNamed(String key, String what) throws Exception` | The hub carries gross income or the costs including the shortfall. |
| 2602 | 7 | `static List<Object[]> feeLines(HouseholdAccounts.FeeParts f)` | The eight fee parts of a statement (the homes' power the eighth since PW8, 2026-12-08), by the line each is printed as, from HouseholdAccounts.Statement.feeParts(); the care and school fees are always a line, the othe... |
| 2611 | 30 | `static List<String> statementExpect(String key) throws Exception` | What a household's statement half must say of the model's HouseholdAccounts.statementFor() and Statement.feeParts(): every line's name and figure, the eight fee parts and what is left. |
| 2642 | 3 | `static String bookDollars(double thousands)` |  |
| 2647 | 14 | `static List<String> outsideLines(String key) throws Exception` | The old ledger and the charges in the flow, with the pensioners' actual fees. |
| 2663 | 8 | `static void checkStatementFit(String size, String key) throws Exception` | Measure the actual second tab after switching, including its lower ledger. |
| 2673 | 8 | `static int[] cellAt(List<PanelBench.MatrixRow> rows, List<Integer> tiers, AdultStage stage, FamilyStructure shape, int tier, bo...` | The cell's row and column in the matrix grid for a family cell (its stage, shape and tier), from the rows as drawn: {line, column}, or null. |
| 2690 | 23 | `static void retiredViewsAgree(String form, boolean wide)` | REV-UX20 (P1): a retired cell's two views read one statement. |
| 2720 | 29 | `static void flowDoors(String form, boolean wide, String key) throws Exception` | REV-UX20 (P2): the books' flow's two doors land where they say, with `key`'s books open as a flow. |
| 2751 | 3 | `static void matrixCells(String form, boolean wide, boolean cover) throws Exception` | The families' cells and the retired's of the matrix against the model, in the view the page is in (left over, or months of cover). |
| 2755 | 113 | `static void matrixCells(String form, boolean wide, boolean cover, boolean worth) throws Exception` |  |
| 2869 | 304 | `static void household() throws Exception` |  |
| 3181 | 5 | `static int[] keyAt(List<PanelBench.MatrixRow> rows, List<Integer> tiers, String key)` | A family cell's {line, column} on the panel's matrix, by its key ("tier:SHAPE" or "tier:SHAPE:STAGE"); null where it is not drawn. |
| 3191 | 3 | `static boolean stays(String eye, double at) throws Exception` | Whether the list stayed where it was scrolled: the words that were in its window, `eye`, stand where they stood on screen, `at`, to a pixel (KAN1's law, Kept: a row grown above the window, the open cell's outline amon... |
| 3196 | 4 | `static String styleAt(List<PanelBench.MatrixRow> rows, int[] at)` | The style of the matrix's cell at {line, column}, or "" for none. |
| 3210 | 101 | `static void householdDock(List<String> famCells, List<String> retiredKeys, List<String> outsideKeys) throws Exception` | Section 12b (HHS1, docs/queue/HHS1.md; Jerus 2026-12-13: "a big sidebar such that all the info is in one frame without having to scroll"). |
| 3316 | 24 | `static void dockHalves(String key) throws Exception` | The docked books of the family `key`, open as a flow: its nodes' labels (HouseholdFlow.of); then "Every number", every line of statementFor() and the fee parts with their figures, in two columns; each whole and readab... |
| 3342 | 28 | `static void checkMonth(String key) throws Exception` | The four tiles, the three cards and the single fees band on The month. |
| 3372 | 53 | `static void dockBasket(String key) throws Exception` | The basket's words in the docked books of the family `key`, open, true to their sources, and the four figures on top the model's (section 12b). |
| 3427 | 38 | **type** `static final class Forced` | Fields of a fixture set by name and put back in the reverse order (section 12c): a field, an element of an array field, any other undo. |
| 3430 | 6 | `void field(Object on, String name, Object value) throws Exception` _(in PanelPagesCheck.Forced)_ |  |
| 3437 | 6 | `void element(Object on, String name, int i, double value) throws Exception` _(in PanelPagesCheck.Forced)_ |  |
| 3444 | 1 | `static double get(Object on, String name) throws Exception` _(in PanelPagesCheck.Forced)_ |  |
| 3446 | 1 | `static double at(Object on, String name, int i) throws Exception` _(in PanelPagesCheck.Forced)_ |  |
| 3448 | 1 | `void then(Runnable back)` _(in PanelPagesCheck.Forced)_ |  |
| 3450 | 1 | `void restore()` _(in PanelPagesCheck.Forced)_ |  |
| 3452 | 12 | `static java.lang.reflect.Field find(Class<?> c, String name) throws NoSuchFieldException` _(in PanelPagesCheck.Forced)_ |  |
| 3468 | 15 | `static List<String> forceFees(Forced f, HouseholdAccounts hh, Household own, boolean parking) throws Exception` | Strike a family bill with every fee over $10, except parking where requested. |
| 3493 | 112 | `static void dockFullest(String common) throws Exception` | Section 12c (REV-HHS1 1, 6 and 7): the fullest ledger the game makes, docked. |
| 3610 | 3 | `static void oneFrame(String who) throws Exception` | One docked card on both halves at the window it stands in: one frame, no words over words, none past a column; ends on the flow. |
| 3618 | 17 | `static void oneFrame(String who, boolean mayScroll) throws Exception` | ...or, `mayScroll`, at a window where the brief lets the dock scroll (docs/queue/HHS1.md: "At 1536 x 864 too if it fits; otherwise the dock scrolls there"): one frame, or the dock scrolls and stops above the console, ... |
| 3648 | 250 | `static void dockOrdinary(String common) throws Exception` | Section 12d (REV-HHS1 delta 2's 3): an ordinary family, docked. |
| 3903 | 197 | `static void householdLower(boolean wide) throws Exception` | Section 12, slice C2b: Household money's lower half in one form (the page is opened here): who goes short and why, the city's month, what they have put by, and the household debt with its filters. |
| 4102 | 5 | `static List<String[]> concat(List<String[]> a, List<String[]> c)` |  |
| 4109 | 116 | `static void peopleBelow(boolean wide) throws Exception` | Section 11, slice C1b, on the page of UX20 (slice H-A1): People's homes, outside, pool and work in one form, on the page on show. |

### 13. The Land office (lines 4226-4687)

| line | len | member | says |
|---:|---:|---|---|
| 4229 | 5 | `static List<LandParcel> offers()` | The offers of every side, as the market lists them. |
| 4238 | 395 | `static void land() throws Exception` |  |
| 4635 | 8 | `static int heads(String page) throws Exception` | How many build buttons a page shows wide, in the head and in its cards; the page is left folded back to the panel. |
| 4645 | 6 | `static Alerts.Reading reading(Alerts.Kind kind) throws Exception` | The Alerts model's reading of a kind now, or null. |
| 4653 | 4 | `static String landAlarm() throws Exception` | The style of the Land office's alarm sentence, or "none". |
| 4659 | 1 | `static String valueOf(String cell) throws Exception` | The style of a figures cell's figure, or "none". |
| 4662 | 13 | `static String waits(boolean on) throws Exception` | The landlords are put on the month's list of who waits for ground (Game.getLandBlockedSectors(), which a month's plans fill), or the list is emptied, and the inbox takes the month: the name it is said by. |
| 4677 | 6 | `static boolean alertHolds(Alerts.Kind kind) throws Exception` | Whether the Alerts model holds this kind of alert now. |
| 4684 | 3 | `static String first(List<String> lines, int n)` |  |

