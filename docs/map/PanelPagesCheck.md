# PanelPagesCheck.java - 2,205 lines · 56 methods · 17 constants · harnesses

`ham/citybuildersim/PanelPagesCheck.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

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
>   5. SERVICES > HEALTH (slice A1): the figures row holds the served share of the least served care, a care at 1% is in it
>      in the bad tone and again in its page's first card; a full cemetery is a warning in the card, the figure and the
>      page's words, red only while somebody lies unburied, and with the ovens near full both notices are said; the causes table lists exactly the causes the model says belong to the era (a death of one that does
>      not belong brings it in); the books page shows its statement's lines with no click, the chart above them; and a
>      system with nothing spent shows one line and no picture.
> 
>   6. SERVICES > EDUCATION (slice A2): a city whose schools are all gone says "no school stands" in its first figure, in the
>      bad tone, and in one line on the ladder and the books page, with no chart; "held up by" is said only while a stage is
>      short and names it; the served ring of a school reads the model's served share; a course where nobody would come has
>      no build button; the seat's price stands once on Professions; the books' lines are on the page with no click.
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
>      tonnes with no berth (the last one gone) are its kind's row and the table's; a terminal standing is calm with room, and at its room its kind's name and the
>      word "full" are the warning's tone in both forms; a kind with no berth and no tonne is not listed; handling billed and dues are two
>      figures with a label each.
> 
>  11. PEOPLE (slice C1a): the figures are seven, with going short, orphans and no home beside the five, each the model's figure and its verdict
>      (living here never red; going short's note short and its split in its tooltip; orphans' note the words of Household money's own row, its
>      tooltip the voucher and the two constants the unhoused's sickness and mortality are; no home the unhoused sum), in both forms; no
>      "Nobody feeds" anywhere; WHY PEOPLE COME says every figure of the model's bridge, the formula's chips 10 px or more wide; the four care rings are
> ... (40 more lines in the source)

**Uses:** [PanelBench](PanelBench.md) (133), [Money](Money.md) (48), [CityNeeds](CityNeeds.md) (45), [Palette](Palette.md) (37), [EducationType](EducationType.md) (31), [CareType](CareType.md) (26), [FollowBench](FollowBench.md) (20), [BuildingsTemplate](BuildingsTemplate.md) (18), [BuildAdvice](BuildAdvice.md) (17), [CausesOfDeath](CausesOfDeath.md) (16), [FreightView](FreightView.md) (16), [SafetyType](SafetyType.md) (11), [LandParcel](LandParcel.md) (11), [Healthcare](Healthcare.md) (10), [BuildingManager](BuildingManager.md) (6), [AgeBand](AgeBand.md) (6), [Crime](Crime.md) (6), [LandManager](LandManager.md) (6), [CityLand](CityLand.md) (6), [Alerts](Alerts.md) (5), [TaxPolicy](TaxPolicy.md) (5), [FrameBench](FrameBench.md) (4), [PopulationCohorts](PopulationCohorts.md) (4), [Ports](Ports.md) (4), [Good](Good.md) (4), [HouseholdAccounts](HouseholdAccounts.md) (4), [PayTier](PayTier.md) (4), [GameFiles](GameFiles.md) (3), [BuildingType](BuildingType.md) (3), [Traffic](Traffic.md) (3)... and 19 more

## Sections

| line | section |
|---:|---|
| 242 | 1 to 3: every page, in both windows and both forms |
| 290 | 14. the same pages in other cities |
| 357 | 5. Services > Health |
| 556 | 6. Services > Education |
| 731 | 7. Services > Utilities |
| 825 | 8. Services > Safety |
| 943 | 9. Infrastructure > Roads, Transit, Books |
| 1135 | 10. Infrastructure > Freight, Ports (slice B2) |
| 1292 | 11. People |
| 1441 | 12. People > Household money |
| 1972 | 13. The Land office |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 130 | `PanelPagesCheck.TABS` | `List.of("people", "services", "infrastructure", "land")` | The four tabs, by the walk's names. |
| 133 | `PanelPagesCheck.PX` | `1.5` | Two layout positions or sizes are the same to this (px): a layout's rounding. |
| 136 | `PanelPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 231 | `PanelPagesCheck.NOT_YET` | `java.util.Set.of()` | The pages whose slice is not done, which open wide and have no panel form yet (Frame.NARROW): the walk leaves them out until it is. |
| 293 | `PanelPagesCheck.MILLIONS` | `1e6` | The people a city of millions has at the least. |
| 296 | `PanelPagesCheck.TIMES` | `10_000` | The multiple of the young town the big one is: its people in the millions and its money with them. |
| 299 | `PanelPagesCheck.EACH` | `400` | How many of each of the city's own buildings it has besides. |
| 359 | `PanelPagesCheck.OVERVIEW` | `"services-health-overview", GENERAL = "services-health-general-care", CHILDCA...` |  |
| 389 | `PanelPagesCheck.DEAD` | `9` | The dead of the fixtures' months under a full ground. |
| 558 | `PanelPagesCheck.E_OVERVIEW` | `"services-education-overview", E_LADDER = "services-education-basic-ladder", ...` |  |
| 733 | `PanelPagesCheck.U_OVERVIEW` | `"services-utilities-overview", U_BOOKS = "services-utilities-books"` |  |
| 827 | `PanelPagesCheck.S_OVERVIEW` | `"services-safety-overview", S_POLICE = "services-safety-police", S_PRISONS = ...` |  |
| 945 | `PanelPagesCheck.I_ROADS` | `"infrastructure-roads", I_TRANSIT = "infrastructure-transit", I_BOOKS = "infr...` |  |
| 1137 | `PanelPagesCheck.I_FREIGHT` | `"infrastructure-freight", I_PORTS = "infrastructure-ports"` |  |
| 1306 | `PanelPagesCheck.TEENS_AN_ADULT` | `2` | Teens to each adult of the town the orphan fixture puts in it: more than its families' shapes hold. |
| 1319 | `PanelPagesCheck.GROUND_ALERT` | `"Every burial plot is taken: the ground is full"` | The head of People's alert on a full ground. |
| 1982 | `PanelPagesCheck.GAP_CHARACTERS` | `14` | "short US$98.4k": the longest a row's gap is, in characters. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 119 | `static int fails` |  |
| 120 | `static PrintStream out` |  |
| 154 | `static Game g` |  |
| 155 | `static PanelBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 117 | 2089 | **type** `public class PanelPagesCheck` | People, Services, Infrastructure and the Land office hold in the panel: every page of the four opens beside the map at the panel's width, keeps every word inside it and readable, and says the same of the city as the m... |
| 122 | 1 | `static void check(String label, boolean ok)` |  |
| 124 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 138 | 15 | `public static void main(String[] args) throws Exception` |  |
| 158 | 4 | `static List<String> tabs()` | The tabs this run holds: all four, or -Dpanel.tabs's. |
| 163 | 1 | `static boolean holds(String tab)` |  |
| 166 | 9 | `static void month() throws Exception` | A month played, its report to the console kept out of the check's. |
| 176 | 32 | `static void run() throws Exception` |  |
| 210 | 1 | `static void fresh() throws Exception` | The playtest's young town in a window of its own: each part of the check has its fixtures on a city no other part has moved. |
| 213 | 16 | `static void fresh(java.util.function.Function<GameFiles, Game> founded) throws Exception` | ...or another city, founded on the scratch folder it is given. |
| 234 | 7 | `static boolean wanted(String page)` | A page this run walks: all of a tab's, or those whose name starts with a -Dpanel.pages prefix (a slice's own run). |

### 1 to 3: every page, in both windows and both forms (lines 242-289)

| line | len | member | says |
|---:|---:|---|---|
| 244 | 25 | `static void walk() throws Exception` |  |
| 270 | 19 | `static void page(String page, double[] w) throws Exception` |  |

### 14. the same pages in other cities (lines 290-356)

| line | len | member | says |
|---:|---:|---|---|
| 302 | 16 | `static void fits(String city) throws Exception` | Every page of the tabs, in the panel and wide: its words whole, inside it and readable, its build buttons one wording. |
| 320 | 23 | `static void otherCities() throws Exception` | The 1900 city, with its era's causes and goods; and a city of millions, the young town's buildings and people TIMES over and EACH of every building of care, school, safety, road, line and port, with the long figures o... |
| 345 | 4 | `static void held(String what) throws Exception` | Section 2 on the page on show. |
| 351 | 5 | `static void build(String what) throws Exception` | Section 3 on the page on show. |

### 5. Services > Health (lines 357-555)

| line | len | member | says |
|---:|---:|---|---|
| 362 | 3 | `static List<CityNeeds.Need> needs() throws Exception` |  |
| 367 | 8 | `static void careMonth(Healthcare hc, double payroll, double upkeep, double[] offered, double[] affordable, double dead) throws ...` | One of the model's months of care: payroll and upkeep as they stand, the dead and the plots as given, nobody turned away. |
| 377 | 4 | `static boolean standing(java.util.function.Predicate<BuildingsTemplate> which)` | A building of these stands in the town. |
| 383 | 4 | `static boolean saysAny(String part) throws Exception` | The page on show says this in some words, whatever their case (an alert's head is in capitals). |
| 392 | 8 | `static void ovens(Healthcare hc, double share) throws Exception` | A month's dead under a ground with no plot free, with ovens this share of whose room they are (2: half of them have none). |
| 402 | 4 | `static void quietGround(Healthcare hc) throws Exception` | The unburied taken by ovens enough for all of them, then a month with nobody dead: the ground full and quiet. |
| 407 | 148 | `static void health() throws Exception` |  |

### 6. Services > Education (lines 556-730)

| line | len | member | says |
|---:|---:|---|---|
| 563 | 8 | `static List<BuildingsTemplate> schools(EducationType only)` | Every school of this kind (any, with null) the city can build, from the model's own list of buildings. |
| 573 | 18 | `static void retire(EducationType only) throws Exception` | Every school of this kind (any, with null) demolished by the model's own means (BuildingManager.retire), then a month, so the model measures what is left. |
| 593 | 3 | `static long saying(String part) throws Exception` | How many words on the page on show hold this part. |
| 598 | 3 | `static String served(EducationType t) throws Exception` | The served share the model reads of a school, written as the page writes it. |
| 603 | 10 | `static void raise(EducationType kind, long quantity) throws Exception` | A school of this kind built on the spot (no construction), the treasury filled for it, quietly. |
| 614 | 116 | `static void education() throws Exception` |  |

### 7. Services > Utilities (lines 731-824)

| line | len | member | says |
|---:|---:|---|---|
| 736 | 4 | `static void stand(BuildingsTemplate t, long quantity) throws Exception` | A building of the catalogue stood on the spot by the model's own means (BuildingManager.addStack, no construction), finished, and the page redrawn. |
| 745 | 8 | `static void crimeMonth(double population, double cover) throws Exception` | A month of the model's own crime (Crime.advanceMonth), struck for a town of this many people with this share more of its adults out of work past their EI than Canada's, no cells, the officers the buildings give: the c... |
| 755 | 4 | `static boolean noRoad() throws Exception` | The page on show says nothing of the road: no word of it, in the panel and wide. |
| 760 | 64 | `static void utilities() throws Exception` |  |

### 8. Services > Safety (lines 825-942)

| line | len | member | says |
|---:|---:|---|---|
| 831 | 4 | `static boolean fractions() throws Exception` | A page's words with a fraction of a person in them ("15.7 caught"). |
| 836 | 106 | `static void safety() throws Exception` |  |

### 9. Infrastructure > Roads, Transit, Books (lines 943-1134)

| line | len | member | says |
|---:|---:|---|---|
| 948 | 1 | `static String percent(double share)` | A share as the pages write it: a whole per cent. |
| 951 | 5 | `static boolean rawMultiplier() throws Exception` | A multiplier drawn before its figure over a sane size ("x30698.129", "×30.7k"): the price level's drift written as a factor. |
| 958 | 10 | `static void order(BuildingsTemplate t, long quantity) throws Exception` | A building ordered by the model's own means (Game.buildStack): it is on site until the months finish it. |
| 970 | 1 | `static boolean once(String part) throws Exception` | The page on show says this line exactly once (the words of a line that wraps are one label). |
| 972 | 162 | `static void infrastructure() throws Exception` |  |

### 10. Infrastructure > Freight, Ports (slice B2) (lines 1135-1291)

| line | len | member | says |
|---:|---:|---|---|
| 1140 | 11 | `static void berthTonnes(Ports.Cargo kind, double tonnes) throws Exception` | The month's tonnes of a kind of berth set through the division's own save and restore, the way a load puts them back: the condition at a berth's room, not a figure drawn. |
| 1152 | 139 | `static void freightAndPorts() throws Exception` |  |

### 11. People (lines 1292-1440)

| line | len | member | says |
|---:|---:|---|---|
| 1295 | 4 | `static PanelBench.Vital vital(List<PanelBench.Vital> all, String label)` | The cells of People's figures row, by label: the page's seven. |
| 1301 | 3 | `static boolean deathRingFull(PanelBench.Card card) throws Exception` | Death care's card as Services works it out says full, in the ground's own colour, its ring the dead dealt with. |
| 1309 | 8 | `static void orphan() throws Exception` | Puts more teens in the town than its families hold, and lets a sale measure them: the children no family takes are the orphans. |
| 1321 | 119 | `static void people() throws Exception` |  |

### 12. People > Household money (lines 1441-1971)

| line | len | member | says |
|---:|---:|---|---|
| 1444 | 13 | `static int[] workingKinds()` | What the model says of the kinds of working household: how many have households, and how many end the month short of nothing. |
| 1458 | 212 | `static void household() throws Exception` |  |
| 1675 | 193 | `static void householdLower(boolean wide) throws Exception` | Section 12, slice C2b: Household money's lower half in one form (the page is opened here): who goes short and why, the city's month, what they have put by, and the household debt with its filters. |
| 1870 | 5 | `static List<String[]> concat(List<String[]> a, List<String[]> c)` |  |
| 1877 | 94 | `static void peopleBelow(boolean wide) throws Exception` | Section 11, slice C1b: People's households, outside, pool and work in one form, on the page on show. |

### 13. The Land office (lines 1972-2205)

| line | len | member | says |
|---:|---:|---|---|
| 1975 | 5 | `static List<LandParcel> offers()` | The offers of every side, as the market lists them. |
| 1984 | 199 | `static void land() throws Exception` |  |
| 2185 | 8 | `static int heads(String page) throws Exception` | How many build buttons a page shows wide, in the head and in its cards; the page is left folded back to the panel. |
| 2195 | 6 | `static boolean alertHolds(Alerts.Kind kind) throws Exception` | Whether the Alerts model holds this kind of alert now. |
| 2202 | 3 | `static String first(List<String> lines, int n)` |  |

