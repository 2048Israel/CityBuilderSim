# ServicesScreen.java - 4,826 lines · 238 methods · 44 constants · interface

`ham/citybuildersim/ui/ServicesScreen.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> The services tab: the four systems the city runs for its people - health,
> education, utilities and safety - each opening on an Overview whose one
> picture answers the system's question, then the pages behind it and the
> books it keeps, under the four figures for whichever is open.
> 
> WHY. Split out of UserInterface on 2026-09-18, the banners from SERVICES
> to THE BOOKS exactly as they were; redrawn in 0.7.28 in Build's style
> (the project's spec-services-0728.md). Each page was a 560 px statement
> column of label-and-figure rows with a grey paragraph under most of them,
> and more than half the centre stood empty. The pictures lead now - the
> sick rate as its causes over the care the city runs, the schools as a
> pipeline, the utilities as capacity rows, the crime as its causes - the
> tables sit behind "details" and the paragraphs behind an (i). Services
> shows what the city's buildings DO and why; what is on site and what to
> order is Build's, one door away both ways. The Infrastructure tab shared
> this file until 0.7.28 (InfrastructureScreen). The shell reads which
> system and page are open (serviceArea, servicePage) for the rail and the
> scroll memory.

**Uses:** [Palette](Palette.md) (584), [Kept](Kept.md) (388), [CityNeeds](CityNeeds.md) (189), [PanelPieces](PanelPieces.md) (159), [CareType](CareType.md) (101), [EducationType](EducationType.md) (94), [BuildAdvice](BuildAdvice.md) (73), [Healthcare](Healthcare.md) (60), [Icons](Icons.md) (36), [BuildScreen](BuildScreen.md) (34), [AgeBand](AgeBand.md) (34), [Crime](Crime.md) (33), [Sickness](Sickness.md) (28), [Education](Education.md) (27), [BuildingManager](BuildingManager.md) (24), [SafetyType](SafetyType.md) (22), [Health](Health.md) (20), [CausesOfDeath](CausesOfDeath.md) (20), [Money](Money.md) (13), [PowerView](PowerView.md) (12), [Pieces](Pieces.md) (10), [Migration](Migration.md) (10), [UtilitiesHandler](UtilitiesHandler.md) (9), [LabourMarket](LabourMarket.md) (6), [PopulationManager](PopulationManager.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [PopulationCohorts](PopulationCohorts.md) (4), [ResearchScreen](ResearchScreen.md) (3), [ResearchView](ResearchView.md) (3), [UserInterface](UserInterface.md) (2)... and 10 more

**Used by (13):** [BuildScreen](BuildScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [GovernmentScreen](GovernmentScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MapCards](MapCards.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md), [PanelPieces](PanelPieces.md), [SummaryScreen](SummaryScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 44 | SERVICES - WHAT THE CITY PROVIDES, AND HOW WELL IT COVERS. |
| 124 | THE FRAME (0.7.28) |
| 417 | THE PANEL'S FRAME (UX9, 2026-12-01) |
| 468 | THE FOUR FIGURES FOR WHICHEVER SYSTEM IS OPEN. |
| 587 | EVENTS (0.7.28) |
| 672 | · the screen's own pieces |
| 867 | HEALTH |
| 979 | · the Overview |
| 1137 | · what people die of (R0b) |
| 1284 | · the care cards |
| 1457 | · general care |
| 1654 | · childcare and senior care |
| 1751 | · death care |
| 1902 | HEALTH IN THE PANEL (UX9, 2026-12-01) |
| 2114 | THE BOOKS' LINES in the panel's width, and the one voice on a full cemetery |
| 2183 | EDUCATION IN THE PANEL (UX9, 2026-12-01) |
| 2559 | EDUCATION |
| 2658 | · the pipeline |
| 2876 | · the basic ladder |
| 2973 | · a course |
| 3242 | UTILITIES |
| 3680 | SAFETY (2026-09-11) |
| 4110 | THE BOOKS. |
| 4176 | · HEALTH |
| 4282 | · · what it costs |
| 4294 | · · where the money goes |
| 4346 | · EDUCATION |
| 4444 | · · what it costs |
| 4453 | · · where the money goes |
| 4483 | · UTILITIES |
| 4623 | · SAFETY |
| 4708 | UTILITIES AND SAFETY IN THE PANEL (UX9, 2026-12-01) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 87 | `ServicesScreen.OVERVIEW` | `"Overview", BOOKS = "Books"` | The page every system opens on (0.7.28), and the last chip of each, its books. |
| 105 | `ServicesScreen.SERVICE_AREA_HOME` | `"Health"` | Which system, and which part of it - remembered like the build category. |
| 108 | `ServicesScreen.SERVICE_HOME` | `OVERVIEW` | ...and every system opens on its Overview (0.7.28; General care until then). |
| 134 | `ServicesScreen.FRAME_CHROME` | `268` | How much of the stage the fixed frame takes above the page's scroller: the head, the systems, the four figures with their sparklines and changes, the pages, and their gaps. |
| 251 | `ServicesScreen.BOUND_TO_SCROLLER` | `"services.scroller"` | The key in the page's properties for the scroller its width is bound to (drawPage()). |
| 819 | `ServicesScreen.MONEY_NAME` | `130, MONEY_NAME_NARROW = 78` | The width of a money row's name, wide and in the panel. |
| 1005 | `ServicesScreen.SICK_INFO` | `String.format("The bar is today's sick rate split into what makes it, in poin...` | The sick rate's (i): what the bar is, its floor and its cap, and why it is a cost of output and not of wages. |
| 1144 | `ServicesScreen.CAUSES_OF_DEATH_INFO` | `"What people died of in 1900, and how many still do.Each cause " + "follows C...` | What people die of's (i): the seven causes of 1900, that each follows Canada's own history, that a city short of water, food or care dies of them sooner, and that the children's share sits inside childcare's deaths. |
| 1416 | `ServicesScreen.BURIAL_INFO` | `"A household that can save a plot's price over ten years chooses burial; " + ...` | The burial choice (the death care page's note). |
| 1532 | `ServicesScreen.LONG_SICK_INFO` | `String.format("Everybody sick this month, by how long they have been ill: the...` | The long sick's (i): who can die of it, at what chance by age (the elders' too, which the old note left out). |
| 1541 | `ServicesScreen.RECOVERY_INFO` | `String.format("The share of the sick who get better in a month: %.0f%% with n...` | What care cures, in words. |
| 1707 | `ServicesScreen.INFANT_DEATHS_INFO` | `"The largest single effect in the health model — an uncovered city loses babi...` | What each effect of childcare and senior care says behind its (i), on the wide page and in the panel. |
| 1825 | `ServicesScreen.PLOTS_INFO` | `"Plots are consumed permanently — the land never comes back, and a cemetery "...` | Plots are permanent (the ground's note). |
| 1829 | `ServicesScreen.CREMATORIA_INFO` | `"A rate rather than a stock, and it needs almost no land — which makes it " +...` | The crematoria's note. |
| 2142 | `ServicesScreen.GROUND_FULL_WORDS` | `"every plot is taken"` | What a ground with no plot free says under its figure and beside its ring. |
| 2145 | `ServicesScreen.DISEASES_GONE` | `diseasesDownWords()` | What the wide page says where the diseases of 1900 are down to today's level, and which of them still kill (MED2). |
| 2158 | `ServicesScreen.CAUSES_WIDTHS` | `{ 300, 64, 150, 215 }` | The columns of the causes' table: its widths. |
| 2180 | `ServicesScreen.HEALTH_BOOKS_NOTHING` | `"No care building stands; nothing is spent.", HEALTH_BOOKS_NOT_RUN = "Nothing...` |  |
| 2196 | `ServicesScreen.NO_SCHOOL` | `"no school stands"` | What the first figure's note says of a city with no school of any kind (the Alerts' SCHOOLS and COLLEGES marks are on the tab). |
| 2199 | `ServicesScreen.STAGES` | `{ EducationType.ELEMENTARY, EducationType.MIDDLE, EducationType.HIGH }` | The three stages a child passes through, in order. |
| 2238 | `ServicesScreen.WOULD_COME_LEAST` | `.5` | The fewest people who would come to a school for it to be worth a button to build it: half a person, which people() writes as one. |
| 2256 | `ServicesScreen.GAUGES_WORDS` | `"The wage return and who can afford it read off live wages, so they answer th...` | What the two gauges are, said once where a page has several courses (the Professions), and at the foot of a course not built. |
| 2260 | `ServicesScreen.NOBODY_WOULD_COME` | `"Nobody would come, at today's wages and tuition: a school built now would te...` | What a course page says first where nobody would come: the school would teach nobody. |
| 2521 | `ServicesScreen.PRICE_ALIKE` | `1e-9` | Two prices this near are one (a rounding), in the model's thousands. |
| 2524 | `ServicesScreen.GAUGE_WIDE` | `260, GAUGE_COMPACT = 200` | The widths a course's two gauges are drawn at in the wide page's card and in the professions' cards. |
| 2542 | `ServicesScreen.GAUGE_GAP` | `12` | The gap between two gauges side by side. |
| 2853 | `ServicesScreen.DIPLOMA_INFO` | `"Teens age out at a steady rate and the ones who were in school leave with " ...` | The diplomas' (i): the teens' note, and what the figure is (and is not). |
| 2861 | `ServicesScreen.LADDER_INFO` | `String.format("The ladder serves the minimum of its three stages, not the ave...` | The basic ladder's notes: the minimum of three, and the four-and-three split. |
| 2871 | `ServicesScreen.PROFESSIONS_INFO` | `"A band row on the People screen can say the city has eight hundred " + "grad...` | The professions page's sentence. |
| 3113 | `ServicesScreen.GATES_INFO` | `String.format("The funnel is why that many and not more.Who could enrol holds...` | The gates' (i): why that many and not more, as the old page said it under its five lines. |
| 3125 | `ServicesScreen.COULD_ENROL` | `"Who holds the level this course takes, in the workforce - and for a " + "pro...` | Who could enrol, in words (the old page's note). |
| 3129 | `ServicesScreen.RETURN_INFO_PREFIX` | `"How much better off somebody is for doing it - 0 means not worth it.\n\n"` | The wage return's (i) opens on this, then says what the return is measured against (returnNote()). |
| 3604 | `ServicesScreen.POWER_INFO` | `"Power is counted in kilowatts, a rate - the screens wrote watts until " + "0...` | The power row's (i): the unit, the staff discount, one workforce, who is billed. |
| 3614 | `ServicesScreen.BROWNOUT_INFO` | `"Every industrial and commercial building's output is cut in proportion " + "...` | A brownout's (i), as the grid's old alert said it. |
| 3619 | `ServicesScreen.WATER_INFO` | `"Water is counted in units of 10,000 gallons a month.The people draw " + "the...` | The water row's (i). |
| 3904 | `ServicesScreen.CAUSES_INFO` | `"Every adult at liberty is counted once, at the heaviest reason they have.The...` | The causes' (i). |
| 3910 | `ServicesScreen.STOLEN_INFO` | `"What is stolen goes to the offenders' households.The killings are next" + " ...` | What is stolen, and the injured (the old "what it did" note). |
| 3914 | `ServicesScreen.CAUGHT_INFO` | `"Anybody caught with no staffed cell free stays on the street and keeps" + " ...` | Anybody caught with no cell (the prisons' note). |
| 3919 | `ServicesScreen.OFFICERS_INFO` | `crime -> String.format("%s officers per 100,000 people.Canada has %s; full co...` | The officers against Canada, and the founding constabulary. |
| 4209 | `ServicesScreen.PRICE_DOOR` | `120` | What a "Set the fee" door and its gap take of a price line's width in the panel. |
| 4212 | `ServicesScreen.PRICED_OUT_SHOWN` | `.5` | The fewest people priced out that the books say so of: half a person, which people() writes as one (a figure under it wrote "0 priced out"). |
| 4389 | `ServicesScreen.EDUCATION_BOOKS_NOTHING` | `"No school stands; nothing is spent.", EDUCATION_BOOKS_FOUNDING = "Only the f...` | ...and the one line it is: no school standing, the founding schools alone, or a school standing in a loaded city that has not run a month. |
| 4547 | `ServicesScreen.UTILITY_BOOKS_NOTHING` | `"The plants sell nothing and cost nothing this month."` | ...and the one line it is. |
| 4668 | `ServicesScreen.SAFETY_BOOKS_NOTHING` | `"No police station or prison stands; nothing is spent.", SAFETY_BOOKS_NOT_RUN...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 106 | `String serviceArea` |  |
| 109 | `String servicePage` |  |
| 119 | `final java.util.Set<String> detailsOpen` | Which "details" folds are open, by name - remembered while the game runs, not saved. |
| 122 | `private final java.util.Set<String> seen` | The events whose system has been opened since they happened, so their "!" goes (by kind and month). |
| 141 | `final Kept.Pool pool` | The services tab's kept nodes (Kept; study UP4, KP2): the page is drawn over last month's on each redraw, each system's sub-page a scope of its own. |
| 180 | `private boolean atTop` | Whether the page just drawn was picked by the player and opens at its top; and the scroller drawPage() last made. |
| 181 | `private javafx.scene.control.ScrollPane scroller` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 4790 | **type** `final class ServicesScreen` | The services tab: the four systems the city runs for its people - health, education, utilities and safety - each opening on an Overview whose one picture answers the system's question, then the pages behind it and the... |
| 42 | 1 | `ServicesScreen(UserInterface ui)` |  |

### SERVICES - WHAT THE CITY PROVIDES, AND HOW WELL IT COVERS. (lines 44-123)

| line | len | member | says |
|---:|---:|---|---|
| 84 | 1 | **type** `record ServiceArea(String name, String[] pages)` | A system, and the parts of it the second strip offers. |
| 89 | 14 | `static ServiceArea[] serviceAreas()` |  |
| 111 | 6 | `ServiceArea currentArea()` |  |

### THE FRAME (0.7.28) (lines 124-416)

| line | len | member | says |
|---:|---:|---|---|
| 144 | 3 | `void forget()` | A new city or a load: nothing of the last city's page is kept. |
| 149 | 3 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): none of its news has been read. |
| 153 | 25 | `void showServicesStatsMenu()` |  |
| 189 | 6 | `void drawPage(List<CityNeeds.Need> all, List<Event> events)` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 197 | 1 | `boolean narrow()` | Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page methods ask this too. |
| 200 | 49 | `private void drawWidePage(ServiceArea area, List<CityNeeds.Need> all, List<Event> events)` | The wide page: today's, the frame over the page's own scroller. |
| 263 | 5 | `void openPage()` | Draw a page the player just picked, at the top of itself. |
| 270 | 7 | `void open(String area, String page)` | One system on one of its pages, at the top of it (0.7.28): every door into Services - the left panel's OFF SICK, Build's "why ›", a card, a part of a bar. |
| 283 | 19 | `static String[] pageFor(BuildAdvice.Measure m)` | The page that explains a Build ring (0.7.28), as {system, page}: Build's "why ›". |
| 303 | 6 | `static String[] areaNames()` |  |
| 310 | 6 | `static ServiceArea currentAreaFor(String name)` |  |
| 318 | 4 | `HBox head()` | The head: "Services › Health" with the people teal's swatch - the title a way back to the system's Overview - and Build's door at the right (a pill since 0.7.34; UX9: the one "Build for it", on the open system's categ... |
| 324 | 9 | `static String buildCategory(String area)` | The Build category a system is built in, or Build's Overview where it has none (UX9). |
| 335 | 8 | `static String areaIcon(String area)` | A system's icon: the Build category's it is built in, Utilities the power's. |
| 345 | 8 | `static boolean answers(String area, CityNeeds.Go go)` | The NEEDS YOU rows a system answers: Health's healthcare, Education's, Utilities' power and water, Safety's (UX9: the road is Infrastructure's, so a red street need does not light Utilities' dot). |
| 355 | 3 | `static CityNeeds.Need areaWorst(String area, List<CityNeeds.Need> all)` | A system's verdict: the worst of the rows it answers, of equals the least met since UX4 (CityNeeds.least(), the sidebar's circle and Build's tile) - by each row's colour since 0.7.41 (Need.verdictLevel(): a served row... |
| 363 | 4 | `int areaLevel(String area, List<CityNeeds.Need> all)` | A system's dot: the worst row's verdict, all of it. |
| 374 | 8 | `javafx.scene.layout.FlowPane areaStrip(List<CityNeeds.Need> all, List<Event> events)` | The systems, as chips (0.7.28): each its icon, its name and a dot in the colour of the worst NEEDS YOU row it answers, and a "!" while something happened there this month that the player has not opened. |
| 384 | 32 | `HBox areaChip(ServiceArea a, List<CityNeeds.Need> all, List<Event> events)` | One system's chip: icon, name, dot (UX9: the panel's row of four draws the same). |

### THE PANEL'S FRAME (UX9, 2026-12-01) (lines 417-467)

| line | len | member | says |
|---:|---:|---|---|
| 427 | 20 | `private void drawPanelPage(ServiceArea area, List<CityNeeds.Need> all, List<Event> events)` | The page drawn in the panel (UX9): PanelPieces' head over its body, the system's page in its column. |
| 449 | 8 | `HBox areaRow(List<CityNeeds.Need> all, List<Event> events)` | The four systems as chips on one line, each its icon, its name and its dot (UX9): areaStrip()'s, in the panel's width. |
| 459 | 8 | `javafx.scene.layout.GridPane panelFigures(List<CityNeeds.Need> all)` | The system's four figures as the panel's one row: each Kpi's label, figure, note and change on last month, a door with its words for a tip (UX9). |

### THE FOUR FIGURES FOR WHICHEVER SYSTEM IS OPEN. (lines 468-586)

| line | len | member | says |
|---:|---:|---|---|
| 487 | 2 | **type** `record Kpi(String label, String value, String note, String tone, String where, Runnable go, String series, ...` | One of the four: its label, figure, note and colour (a verdict only where a NEEDS YOU row judges it), its door - where, and what it opens - the history series its sparkline draws (null: none kept) and how its change o... |
| 490 | 10 | `HBox areaVitals(List<CityNeeds.Need> all)` |  |
| 501 | 8 | `List<Kpi> kpis(String area, List<CityNeeds.Need> all)` |  |
| 511 | 23 | `VBox kpiCell(Kpi k)` | A limit cell with its sparkline at the right of its figure and its change under the note. |
| 536 | 10 | `double[] lastTwo(String series)` | The last two months a series recorded, oldest first; NaN where it has fewer. |
| 548 | 9 | `String change(String series, java.util.function.DoubleFunction<String> written)` | A figure's change on last month, from its history: "▲ 0.1 pts on last month", "no change on last month"; null with under two months kept. |
| 559 | 4 | `static String points(double rate)` | A share of the workforce or a rate, in points: "13.8 pts", "0.03 pts" under a tenth. |
| 565 | 1 | `static String pct(double share)` | A share, as Build's rings write it. |
| 568 | 4 | `static int verdictOf(List<CityNeeds.Need> all, CityNeeds.Kind kind)` | The one verdict on a kind's row (Need.verdictLevel()): 0 with no row of it. |
| 574 | 1 | `static String tone(CityNeeds.Need n)` | A row's verdict colour - the one verdict on what it serves (Need.verdictLevel(), UX17), its struck level where it has no share - or the plain figure's where no row judges it. |
| 577 | 9 | `static CityNeeds.Need need(List<CityNeeds.Need> all, CityNeeds.Kind kind, CareType care, EducationType school)` | The NEEDS YOU row of a kind - for CARE, of a care type; for HIGHER_SCHOOL, of a school - or null. |

### EVENTS (0.7.28) (lines 587-671)

| line | len | member | says |
|---:|---:|---|---|
| 601 | 1 | **type** `record Event(String area, String key, String words, String whole, String tone)` | One event: its system, a key unique to it and its month, the line, its (i) (null: none) and its colour - a verdict, the event is news. |
| 603 | 37 | `List<Event> events()` |  |
| 642 | 14 | `HBox eventLine(String words, String whole, String tone)` | An event, or a state worth a line: a tinted line with its icon, its words wrapping, and its (i). |
| 658 | 3 | `void eventLines(VBox page, String area, List<Event> events)` | This system's events as lines. |
| 666 | 5 | `HBox eventScope(Event e)` | One event's line, in a scope keyed by its kind (its key less the month it began in, "outbreak:412" being "outbreak"), so a line that comes and goes does not move the others' nodes. |

### the screen's own pieces (lines 672-866)

| line | len | member | says |
|---:|---:|---|---|
| 675 | 7 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 684 | 7 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 693 | 3 | `static VBox card(Node...children)` | A card on the Build ground: raised, rounded, a hairline edge. |
| 698 | 21 | `static VBox card(Runnable go, String where, Node...children)` | A plain card or a door, styled once, with its whole look chosen before it is written. |
| 721 | 12 | `static HBox cardHead(String svg, String name, String info, Node right)` | A card's head: its icon in a teal square, its name, and its (i) at the right. |
| 744 | 18 | `VBox details(String name, String caption, java.util.function.Supplier<Node[]> inside)` | A fold: "details ▸ caption", and what is inside when it is open - remembered by name while the game runs (the land office's and the People page's way). |
| 764 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width. |
| 772 | 13 | `HBox priceLine(String text, String whole, String door, String policyPage)` | "fee $10 a visit · Set the fee ›": a price, and the door to the dial on the Policy tab. |
| 792 | 25 | `VBox moneyBars(String topName, List<Slice> top, String bottomName, List<Slice> bottom, Node right)` | Two stacked bars on one money scale, each with its total at the right, a key under them, and the bottom line beside them (0.7.28): the books' cost against what came back, a utility's sales against its wages. |
| 822 | 3 | `static HBox moneyRow(String name, List<Slice> parts, double total, double scale)` | One of moneyBars()'s rows: its name, the bar of its parts, its total. |
| 827 | 17 | `static HBox moneyRow(String name, List<Slice> parts, double total, double scale, double nameWidth)` | ...with its name `nameWidth` wide. |
| 846 | 7 | `static VBox bottomLine(String value, String name, String line, String tone)` | The bottom line beside a books card: a figure, its name and a line under. |
| 855 | 3 | `HBox buildFor(BuildAdvice.Measure m)` | "Build for it ›": Build's category opened on this ring, in the building pink - a pill since 0.7.34 (Pieces.doorPill()). |
| 860 | 6 | `static double sum(double[] values)` | A double[] in one figure - the education arrays are per-type. |

### HEALTH (lines 867-978)

| line | len | member | says |
|---:|---:|---|---|
| 881 | 45 | `List<Kpi> healthKpis(List<CityNeeds.Need> all)` | The four figures: the sick rate, the thinnest care, the ground (or the unburied), the bill. |
| 928 | 4 | `static CareType thinnest(List<CityNeeds.Need> all)` | The living care least served (UX4: the least met of NEEDS YOU's three rows, CityNeeds.least(); the least coverage the month applied until then): general care first of equals. |
| 934 | 3 | `CityNeeds.Served careMet(CareType care, List<CityNeeds.Need> all)` | A care's verdict as every ring shows it (UX4): its NEEDS YOU row's, as Build's ring. |
| 945 | 11 | `String groundWords()` | The ground in a few words. |
| 958 | 9 | `String groundNote()` | ...and the line under it. |
| 968 | 10 | `void healthPage(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |

### the Overview (lines 979-1136)

| line | len | member | says |
|---:|---:|---|---|
| 981 | 22 | `void healthOverview(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 1025 | 29 | `List<Part> sickParts()` | The sick rate's parts, in points, in the order the bar draws them - the floor, what the missing doctors add, hunger, no home, the unburied, an outbreak, violence, the 1918 influenza in its months (R0b) - and anything ... |
| 1056 | 4 | `static double named(Health h)` | Health's named parts, added: what the old breakdown summed. |
| 1062 | 5 | `double sickTrimmed()` | What the cap took off the parts, as a positive rate; 0 when it took nothing. |
| 1069 | 29 | `HBox sickCard()` | The sick rate's card: the rate itself, big, in OFF SICK's colour, and the bar of its causes. |
| 1100 | 36 | `VBox sickStatement()` | The old breakdown, every line as it was: the fold under the bar. |

### what people die of (R0b) (lines 1137-1283)

| line | len | member | says |
|---:|---:|---|---|
| 1151 | 16 | `static String lowers(CausesOfDeath.Cause cause)` | What takes a cause away, in a few words: the catalogue's finds and the care that blunts it. |
| 1169 | 6 | `void causesOfDeathSection(VBox page)` | The section: its heading, and the table of the causes in a card (the seven of 1900, today's five since MED2). |
| 1182 | 17 | `javafx.scene.layout.GridPane causesOfDeathTable()` | One row a cause: its name over what lowers it, the dead of it in the last twelve months, that as a rate a year (per 100,000 people; mothers per 1,000 births), and what it was in 1900. |
| 1201 | 6 | `static void tableHead(javafx.scene.layout.GridPane table, int size, String...names)` | A table's column names at `size`, aligned as their columns are (Pieces.gridHead's, which are 9 px: too small for a table's heads, UX9). |
| 1209 | 23 | `private void causeRow(javafx.scene.layout.GridPane table, CausesOfDeath.Cause cause, int row, CausesOfDeath causes, double peop...` | One cause's row of the table (UX9: each in a scope of its own, as the causes come and go with the years). |
| 1234 | 15 | `VBox causesOfDeathNotes()` | Under the table: the TB sick while TB kills above today's level, and, once none of 1900's does, that they are down. |
| 1251 | 3 | `boolean diseasesGone()` | Whether the diseases of 1900 are down to today's level, as the model says (CausesOfDeath.diseasesOf1900Down). |
| 1256 | 4 | `boolean tbSickShown()` | Whether the TB sick show: while TB's 1900 excess can kill, or a person is sick of it (MED2). |
| 1262 | 5 | `double yearBirths()` | The births of the last twelve months, from the history's series; 0 when none are kept. |
| 1269 | 3 | `Node careScarceNote()` | At the right of the care's heading: which of the city's healthcare buildings' staff it fills worst (Build's note, on what stands). |
| 1274 | 9 | `String careScarceWords()` | ...its words. |

### the care cards (lines 1284-1456)

| line | len | member | says |
|---:|---:|---|---|
| 1294 | 3 | **type** `record CareWords(String name, String icon, String ring, double arc, String tone, String buys, String buysWo...` | What one care card says, worked out without drawing it (a probe reads it): its ring - its NEEDS YOU row's share and verdict, as Build's ring since UX4 (careMet(); the coverage the month applied, Healthcare.getCoverage... |
| 1298 | 45 | `CareWords careWords(CareType care, List<CityNeeds.Need> all)` |  |
| 1345 | 3 | `static String times(double factor)` | A factor, as the care pages write one: "×36.5", "×0.025". |
| 1350 | 8 | `String careInfo(CareType care, CityNeeds.Served met)` | Who a kind of care serves, and what its ring is (the old page's three notes, and what it serves). |
| 1364 | 8 | `String seniorNeedWords()` | SENIOR CARE'S DENOMINATOR IS PLACES, not people (0.7.28; the page read "People to serve" over a figure of places): a senior needs a fifth of a place, an elder a whole one (CareType.placesPerHead()). |
| 1379 | 9 | `String childNeedWords()` | CHILDCARE'S DENOMINATOR IS PLACES TOO (0.7.139, batch CC1): a baby wants about a third of a place - the share of under-6s in a centre - and a child a little under a fifth, the share of 6-to-12s in a before- or after-s... |
| 1390 | 24 | `CareWords deathWords(List<CityNeeds.Need> all)` | Death care's card: the dead dealt with as its ring, the ground left as what it buys, the plots as its bar. |
| 1423 | 24 | `VBox careCard(CareWords w)` | One care card: head, ring and what it buys, its places as a supply bar, and its two doors. |
| 1449 | 7 | `static javafx.scene.text.Text textRun(String text, double size, String tone, boolean mono)` | A run of text in a flow: a figure in mono, or words. |

### general care (lines 1457-1653)

| line | len | member | says |
|---:|---:|---|---|
| 1466 | 48 | `void generalCarePage(VBox page, List<CityNeeds.Need> all, List<Event> events)` | General care: how many of the sick does care cure, and how many stay ill long enough to die? |
| 1516 | 7 | `void outbreakLines(VBox page, List<Event> events)` | The outbreak's events, or its running line where its news is already seen. |
| 1525 | 5 | `double[] longSick()` | The long sick, a bar a slot: everybody ill under a month to a year or more, in people (Sickness.peopleInSlot()). |
| 1550 | 14 | `javafx.scene.layout.GridPane deathChances(int size, double[] widths)` | The death chances by age, with the share of each band past two months and its dead last month. |
| 1573 | 27 | `VBox careFunnel(CareType care, List<CityNeeds.Need> all, double wide)` | Who a kind of care reaches, as a funnel: the people (or, for senior care, the places) it is measured against, the places built, the places staffed, and those it treated - with the people the fee turned away as a step ... |
| 1602 | 4 | `double shortBy(CareType care, List<CityNeeds.Need> all)` | How many of those a kind of care serves it does not reach, from the ring's share (UX9): nobody while the ring is full. |
| 1608 | 21 | `List<FunnelStep> careSteps(CareType care)` | ...its steps, worked out without drawing them. |
| 1636 | 6 | `boolean healthNotRunYet()` | True when a save from before 0.7.46 has been loaded and no month has run since: care that stands treated nobody, by the count (Healthcare's served[] was not saved until A3), while the fees it raised were. |
| 1644 | 9 | `HBox feeLine(CareType care, String per)` | "fee $10 a visit · Set the fee ›": the price of a kind of care, and the dial (Policy › Promises › Health). |

### childcare and senior care (lines 1654-1750)

| line | len | member | says |
|---:|---:|---|---|
| 1664 | 41 | `void livingCarePage(VBox page, CareType care, List<CityNeeds.Need> all)` | Childcare or senior care: what does it buy? |
| 1721 | 4 | `HBox scaleRow(String label, double now, double atNone, double atAll, boolean log, String whole)` | One effect: its name, the scale, and today's figure with the old note behind its (i). |
| 1727 | 23 | `VBox careStatement(CareType care, List<CityNeeds.Need> all)` | The old page's first block - covers, the people or places it serves, built, staffed, short by - as it was. |

### death care (lines 1751-1901)

| line | len | member | says |
|---:|---:|---|---|
| 1761 | 42 | `void deathCarePage(VBox page, List<CityNeeds.Need> all, List<Event> events)` | Death care, which is the one service in the game that is a STOCK. |
| 1805 | 9 | `HBox deathFeeLine()` | The funeral fees' line, with the door to the dial. |
| 1816 | 7 | `void groundLines(VBox page, List<Event> events)` | The events of the ground: nowhere to put the dead, the plots running out. |
| 1833 | 34 | `void deathNotices(VBox page)` | The two alerts the death care page always had - nowhere to bury them, filling up - as lines, on that page and on Health's Overview. |
| 1869 | 8 | `String outbreakWhole()` | The outbreak's (i), as the old alert said it. |
| 1879 | 22 | `VBox deathStatement()` | The old page's three blocks - this month, the ground, the crematoria - as they were, but for the ground's words. |

### HEALTH IN THE PANEL (UX9, 2026-12-01) (lines 1902-2113)

| line | len | member | says |
|---:|---:|---|---|
| 1913 | 10 | `void healthPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | One of Health's pages in the panel (UX9): its events, the four figures, the page. |
| 1925 | 3 | `private void figuresRow(VBox page, List<CityNeeds.Need> all)` | The system's four figures, as the first thing after the events. |
| 1929 | 28 | `private void healthOverviewPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 1963 | 13 | `VBox careRow(CareWords w, Node...extra)` | A care card as a row (UX9): the served ring, the name with its (i) and "Build for it", the one thing it buys with its range, the places as a bar at the width beside the ring, and its caption; a click opens its page. |
| 1981 | 13 | `VBox causesOfDeathLine()` | What people die of, in the panel (UX9): the causes with a death in the last twelve months and their counts, the largest first, and what the table is; the table itself is Wide's. |
| 1996 | 3 | `private static VBox countCell(String value, String words)` | One of the long sick's three counts: its figure over its words. |
| 2000 | 36 | `private void generalCarePanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 2038 | 10 | `private VBox effectPanel(String label, boolean lowerIsBetter, double now, double atNone, double atAll, boolean log, java.util.f...` | One effect of childcare or senior care in the panel: its name and which way is better, today's figure, and the scale under them. |
| 2049 | 35 | `private void livingCarePanel(VBox page, CareType care, List<CityNeeds.Need> all)` |  |
| 2085 | 28 | `private void deathCarePanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |

### THE BOOKS' LINES in the panel's width, and the one voice on a full cemetery (lines 2114-2182)

| line | len | member | says |
|---:|---:|---|---|
| 2119 | 4 | `boolean groundFull()` | The ground has no plot free: a burial ground stands and every plot in it is taken (groundWords()' "full"). |
| 2128 | 6 | `String groundFullTone()` | A full ground's colour: a warning while the city deals with all of its dead (the ovens take them), NEEDS YOU's own step in the month it counts the plots' months left (the last plot's), and red while somebody is lying ... |
| 2136 | 4 | `boolean deathCareFilling()` | Death care is filling up: the ovens near full, whatever the ground, or the ground running out while a plot is free (with none, the full ground's own notice says it). |
| 2148 | 8 | `private static String diseasesDownWords()` | the words of DISEASES_GONE from the model: the causes of 1900 that today's base still names |
| 2161 | 4 | `boolean healthBooksEmpty()` | Health's books with nothing in them: nothing is spent and nothing comes back (UX9). |
| 2167 | 1 | `String healthBooksNothing()` | ...and the one line it is: that nothing stands, or, where something does, that its month cost nothing. |
| 2170 | 1 | `boolean noCareStands()` | No care building of any kind stands (the founding's own plots are no building). |
| 2173 | 6 | `private boolean noneStands(java.util.function.Predicate<BuildingsTemplate> which)` | No building of these stands. |

### EDUCATION IN THE PANEL (UX9, 2026-12-01) (lines 2183-2558)

| line | len | member | says |
|---:|---:|---|---|
| 2202 | 1 | `boolean noSchoolStands()` | Whether no school of any kind stands: not one seat built for any course. |
| 2205 | 5 | `double foundingSeats()` | The places of the founding schools (EDU2), every course of them: they were there before the city and cost it nothing. |
| 2212 | 1 | `boolean onlyFoundingSchools()` | Whether the founding schools' are all the places there are: the city has built no school of its own. |
| 2215 | 5 | `boolean noBasicStands()` | Whether no stage of the basic ladder has a seat built. |
| 2222 | 1 | `boolean basicShort()` | Whether a stage of the ladder is short: the narrowest stage's coverage (Education.basicCoverage()) is under all of it. |
| 2225 | 3 | `String heldUpBy()` | "held up by elementary", said only while a stage is short; null while every stage is served. |
| 2230 | 3 | `String noLadderWords()` | The ladder page's one line where no stage has a seat. |
| 2235 | 1 | `boolean unbuilt(EducationType t)` | Whether a school of this kind is not built at all: no seat, nobody in class (gate()'s "built"). |
| 2241 | 1 | `boolean wouldAnyoneCome(EducationType t)` | Whether anybody would come to a school of this kind built today (CityNeeds.wouldCome()). |
| 2244 | 4 | `String postsWords(EducationType t)` | "156 posts": the posts a school's graduates would take (CityNeeds.hires()). |
| 2250 | 4 | `String notBuiltWords(EducationType t)` | What a school not built says in its row: how many would come and the posts, or that nobody would. |
| 2263 | 1 | **type** `record ServedRing(String figure, double arc, String tone)` | A school's served ring as the panel reads it (UX9): its figure, how much of the ring is drawn, its tone. |
| 2266 | 4 | `ServedRing servedRing(EducationType t, List<CityNeeds.Need> all)` | The one served reading of a school, as NEEDS YOU's row and Build's ring show it: seats over who would come, a stage's coverage. |
| 2272 | 3 | `private static String pageOf(EducationType t)` | The Education page a school's click opens. |
| 2277 | 15 | `void educationPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | One of Education's pages in the panel (UX9): its events, the four figures, the page. |
| 2293 | 24 | `private void educationOverviewPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 2319 | 13 | `private VBox schoolRow(EducationType t, List<CityNeeds.Need> all)` | A school built, as a row: the served ring, its name with "Build for it", what it holds, and what holds it. |
| 2334 | 8 | `private VBox unbuiltRow(EducationType t)` | A school not built, as a compact row: "not built · N would come, M posts" with its door, or "nobody would come", quiet, with none. |
| 2344 | 5 | `private VBox noLadderRow()` | The ladder with no seat in it: one row, and the door to the first stage. |
| 2351 | 7 | `private VBox diplomaRow()` | The ladder's end as a row: the diplomas the school leavers took this month. |
| 2360 | 27 | `private void basicLadderPanel(VBox page, List<CityNeeds.Need> all)` | The ladder's page: its three stages, each a ring with its bar, in the one card that opens with the seat's price. |
| 2389 | 21 | `private HBox stageBlock(EducationType stage, List<CityNeeds.Need> all)` | One stage of the ladder inside the page's card: its ring, its name with "Build for it", its bar at the width beside the ring, its seats. |
| 2412 | 8 | `private void coursePanel(VBox page, EducationType course, List<CityNeeds.Need> all)` | College's or University's page: its head, one card (the seat's price, then what the course is), and the statement's line. |
| 2426 | 42 | `private VBox courseBody(EducationType course)` | What a course is, in the panel's card: not built, the sentence, who would come and the two gauges as bars - with the door only while somebody would come, and where nobody would, the sentence that says so first (a door... |
| 2470 | 9 | `private void professionsPanel(VBox page, List<CityNeeds.Need> all)` | The Professions page: the four schools as rows, and under them what they share, once. |
| 2481 | 17 | `private VBox professionRow(EducationType course, List<CityNeeds.Need> all)` | One professional school: not built, its words and its two gauges side by side; built, its card as the course page's. |
| 2500 | 19 | `VBox professionsFootnote()` | What the four professional schools have in common, once, in both forms: what the gauges are, and the price of a seat. |
| 2527 | 13 | `Region gaugeBars(EducationType course, LabourMarket market, double width, boolean across)` | The two reasons somebody is willing (the wage return, who can afford it) as bars of a share: stacked, or side by side at half the width each. |
| 2545 | 13 | `static VBox shareBar(String name, double share, String info, double width)` | A share as a bar: its name and its (i) over it at the left, its figure at the right; held to one (a return past a doubling is full participation already). |

### EDUCATION (lines 2559-2657)

| line | len | member | says |
|---:|---:|---|---|
| 2580 | 37 | `List<Kpi> educationKpis(List<CityNeeds.Need> all)` |  |
| 2631 | 6 | `boolean educationNotRunYet()` | True when a save has been loaded and no month has run since. |
| 2638 | 19 | `void educationPage(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |

### the pipeline (lines 2658-2875)

| line | len | member | says |
|---:|---:|---|---|
| 2668 | 2 | **type** `record SchoolNode(EducationType type, String ring, double arc, String ringTone, String line1, String line2,...` | One school as the pipeline draws it, worked out without drawing it: its ring - since 0.7.41 what it serves in the one verdict on it: a basic stage's coverage, a school above the ladder its seats over who would come (i... |
| 2671 | 35 | `SchoolNode schoolNode(EducationType t, List<CityNeeds.Need> all)` |  |
| 2714 | 1 | **type** `record Gate(String binding, String words)` | Which gate holds a course above the ladder, from the reads the course page draws its funnel from: no seats built (how many would come, and since 0.7.51 the posts for them, CityNeeds.hires()), built and unstaffed, the ... |
| 2716 | 20 | `Gate gate(EducationType t)` |  |
| 2737 | 40 | `void educationOverview(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 2783 | 6 | `static Node lane(List<? extends Node> nodes)` | A lane of nodes that wraps rather than overflowing a narrow window. |
| 2790 | 6 | `static Label chevron()` |  |
| 2798 | 34 | `VBox node(SchoolNode n)` | One node of the pipeline: icon, name and ring; two lines; the gate as a chip. |
| 2834 | 17 | `VBox diplomaNode()` | The ladder's end: the diplomas the school leavers took this month (Education.getNewDiplomas(), gross), or "not recorded yet" after a load. |

### the basic ladder (lines 2876-2972)

| line | len | member | says |
|---:|---:|---|---|
| 2886 | 60 | `void basicLadderPage(VBox page, List<CityNeeds.Need> all)` | The three stages a child passes through, and the one holding up the rest. |
| 2948 | 24 | `javafx.scene.layout.GridPane ladderTable()` | The old ladder table: stage, to teach, seats, staffed, in class, served ("covered" until 0.7.41). |

### a course (lines 2973-3241)

| line | len | member | says |
|---:|---:|---|---|
| 2984 | 8 | `void coursePage(VBox page, EducationType course, List<CityNeeds.Need> all)` | One adult course: why that many and not more. |
| 2994 | 4 | `static String courseHead(EducationType course)` | A course's heading line: its length and who it takes. |
| 3006 | 73 | `VBox courseView(EducationType course, boolean compact)` | The course's picture: the funnel (could enrol, willing, start a month, seats free, enrolling) with the gate that binds outlined, the two gauges (the wage return, who can afford it), and the cohort bars - or, for a cou... |
| 3085 | 26 | `List<FunnelStep> courseSteps(EducationType course)` | A course's gates as funnel steps, worked out without drawing them: who could enrol, of whom willing, who start in a month, the seats free and who enrols - the old page's figures, from the same reads. |
| 3132 | 15 | `static String affordNote(double afford)` | Who can afford it, in words. |
| 3149 | 18 | `String returnNote(EducationType course, LabourMarket market, double back)` | What the wage return is actually comparing, in words. |
| 3169 | 22 | `void professionsPage(VBox page, List<CityNeeds.Need> all)` | The four schools that gate a job rather than raise a level, two by two. |
| 3193 | 28 | `VBox courseStatement(EducationType course)` | The old course block's lines - the pipeline, the gates, the two things that move it - as they were. |
| 3229 | 12 | `HBox tuitionLine(EducationType course)` | The price of a seat, and the dial that decides who pays it, in one line (0.7.28: "What a seat costs" and its three lines). |

### UTILITIES (lines 3242-3679)

| line | len | member | says |
|---:|---:|---|---|
| 3266 | 23 | `List<Kpi> utilityKpis(List<CityNeeds.Need> all)` | SERVED (0.7.41): POWER and WATER read what they serve, in the one verdict - they were the share supplied, held to 100%, in NEEDS YOU's colour for the load (ui9's decision 5). |
| 3291 | 1 | `static String energy(double kwh)` | A month's energy in MWh, whole, for a figure (the dispatch's own lines keep their tenths): under half a MWh, its kWh. |
| 3299 | 1 | **type** `record PowerStory(CityNeeds.Served served, String words, String note, boolean left, double delivered)` | The power as the page tells it, once (UX9): `served` is the ring and the figure - the peak hour's share, or the share of the load asked at the grid that the month's dispatch delivered, whichever is smaller (CityNeeds.... |
| 3301 | 15 | `PowerStory powerStory(List<CityNeeds.Need> all)` |  |
| 3317 | 14 | `void utilityPage(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 3333 | 79 | `VBox powerMarket(PowerView.View v)` | The retained dispatch's six supply stacks and its matching prices; the capacity card above remains today's plant. |
| 3414 | 6 | `String dispatchWords(PowerView.View v)` | The dispatch's head (UX9): how much of the load asked at the grid was delivered and how much was left unserved - the card's own story, from the same dispatch. |
| 3421 | 10 | `VBox powerRun(PowerView.Row row)` |  |
| 3432 | 1 | `static String powerMonth(int month)` |  |
| 3433 | 1 | `static String powerEnergy(double kwh)` |  |
| 3434 | 1 | `static String powerPrice(double thousandsPerKwh)` |  |
| 3435 | 5 | `static String powerColour(int id)` |  |
| 3442 | 24 | `static javafx.scene.layout.FlowPane utilityColumns(Region left, Region middle, Region right, double leftWidth, double rightWidth)` | The utility columns wrap when their readable side widths leave no room for the middle, without widening the scrolled page. |
| 3468 | 4 | `static CityNeeds.Served met(CityNeeds.Need n)` | A row's verdict; with no row - nothing built and nothing asked - all of it met. |
| 3474 | 5 | `static String powerWords(CityNeeds.Served power, List<CityNeeds.Need> all)` | The power's words (UX4): the verdict's, and what it is read at - the peak hour, by the wires when they serve the less of it. |
| 3491 | 4 | **type** `record UtilityRow(String name, String icon, String figure, String figureWords, String tone, double could, d...` | One capacity row, worked out without drawing it: its name and icon; the verdict figure - what it serves, unclamped, in the one verdict on it (0.7.41; the share supplied, held to 100%, in NEEDS YOU's colour for the loa... |
| 3496 | 43 | `List<UtilityRow> utilityRows(List<CityNeeds.Need> all)` |  |
| 3547 | 7 | `static String shortWords(double asked, double now, double could, java.util.function.DoubleFunction<String> unit)` | How short or spare a supply is, both ways (spec bug 17: the page's "Short by" was full staff against the draw and its alert was now against the draw, and neither said which): "short 38.9 MW now · 26.6 MW even fully st... |
| 3556 | 9 | `SegmentBar capacityBar(UtilityRow r, double width, double band)` | A capacity row's bar: now solid, at full staff light, the city's ask the white tick. |
| 3567 | 3 | `static String capacityWords(UtilityRow r)` | ...and what it says: now, at full staff, and what the city asks. |
| 3572 | 30 | `VBox utilityCard(UtilityRow r)` | One capacity row: the name and its verdict figure; the bar with who draws it under it; how short, and the door. |
| 3634 | 45 | `VBox utilityStatement(String key)` | A row's old lines, in its fold - kW for watts, and the homes for "resident draw". |

### SAFETY (2026-09-11) (lines 3680-4109)

| line | len | member | says |
|---:|---:|---|---|
| 3695 | 23 | `List<Kpi> safetyKpis(List<CityNeeds.Need> all)` |  |
| 3720 | 4 | `String foundingShort()` | ...in the few words a figure's cell holds (two lines at the label's size): "4 founding officers, not on the payroll". |
| 3730 | 10 | `String foundingWords()` | "4 officers of the founding constabulary, not on the city's payroll" (UX9): said only while officers are on shift and the police cost nothing - the constabulary is not a building and nobody is paid for it (BuildingMan... |
| 3746 | 5 | `double[] policeFigures()` | The officers on shift and the officers full cover takes (UX9), both of the month the crime was struck on, as Crime.getCoverage() - the one over the other - is: the figures row, the ring, the bar and the words are one ... |
| 3753 | 5 | `double[] cellFigures()` | ...and the staffed cells with the cells the month's caught need, the same month's: the prisoners beside them were put in these. |
| 3759 | 8 | `void safetyPage(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 3774 | 14 | `List<Part> crimeParts()` | The crime's reasons as parts of the month's crime: Crime's own split (getCrimes(cause), each cause's share of the pressure), in the causes' order and the categories' colours - never a verdict's. |
| 3790 | 76 | `void crimeOverview(VBox page, List<CityNeeds.Need> all)` | Where the crime comes from, and what the police and the cells are doing about it. |
| 3871 | 15 | `VBox liveCauses(List<Part> parts, double width, double band, java.util.function.DoubleFunction<String> figure)` | A cause bar of the parts that are something, and the parts that are nothing said in one line under it (UX9): the bar's key greyed "none" entries out beside the live ones, in a row of their own. |
| 3888 | 7 | `HBox footDoors(String pageName, BuildAdvice.Measure m)` | A card's two doors: its page, and Build on its ring. |
| 3897 | 5 | `static VBox didLine(String name, String value, String line)` | One line of what the crime did: a count, its name, and a smaller line. |
| 3927 | 23 | `VBox causesTable()` | The old "Where it comes from" table: reason, adults, weight, crimes. |
| 3955 | 22 | `void policePage(VBox page)` | What the police are doing, and what more of them would, in both forms (UX9): with no police against with these, and the officers' card with the forecast of one more station beside its one Build button. |
| 3979 | 21 | `VBox officersCard(double[] police)` | The officers' card: the bar, the line, the founding constabulary's words while they hold, and the forecast beside the one Build button. |
| 4002 | 8 | `String forecastWords()` | One more police station, as the model works it: "One more police station: coverage 89% → 100%, crimes a month 196.8 → 61.3"; null with no station to build or nobody to police. |
| 4011 | 13 | `private VBox policeStatement(double[] police)` |  |
| 4026 | 10 | `HBox crimeRow(String name, double crimes, double scale, String colour)` | One of the police page's two bars: its name, the bar on the shared scale, the crimes a month. |
| 4038 | 3 | `boolean noPrison()` | Whether no prison stands: no cell built and nobody inside. |
| 4043 | 5 | `String noPrisonWords()` | The one line a city with no prison gets (UX9): nothing is spent, and how many of the caught were let go. |
| 4053 | 56 | `void prisonsPage(VBox page)` | Who is inside, and whether the city can hold who the police catch, in both forms (UX9): the cells against the cells needed as one supply bar, with what is spare said; with no prison standing, one line and no bar or ch... |

### THE BOOKS. (lines 4110-4175)

| line | len | member | says |
|---:|---:|---|---|
| 4131 | 3 | `HBox bookRow(String label, double thousands, String tone)` | One line of a set of books: label, figure, and a colour when it matters. |
| 4141 | 3 | `HBox sLine(String label, String value, String tone)` | A statement's line: its name and its figure. |
| 4146 | 1 | `HBox sLine(String label, String value)` | A statement's line with no tone. |
| 4149 | 6 | `VBox sColumn(Node...rows)` | A statement's column: its lines one under another, as wide as the page (the panel's) or as the old statement (STATEMENT). |
| 4157 | 3 | `Node sTotal(String label, String value, String tone)` | A statement's total: a rule, then its figure in full. |
| 4162 | 3 | `Node sHead(String title)` | A statement's block heading. |
| 4167 | 3 | `Node sSub(String title)` | A statement's sub-heading. |
| 4172 | 3 | `Node sNote(String text)` | A note under a statement's lines. |

### HEALTH (lines 4176-4345)

| line | len | member | says |
|---:|---:|---|---|
| 4182 | 25 | `void healthBooksPage(VBox page)` | Health's books, in both forms (UX9): what care costs against what comes back as a chart, and under it the statement, open, every line with its amount. |
| 4215 | 13 | `String pricedOutWords()` | ...and who the price turned away (2026-09-19): the dial is on the Policy tab's Health page; this line says what it did. |
| 4236 | 109 | `VBox healthBooksStatement()` | The old Health books, every line: what care charges for, what it costs, where the money goes. |

### EDUCATION (lines 4346-4482)

| line | len | member | says |
|---:|---:|---|---|
| 4352 | 29 | `void educationBooksPage(VBox page)` | Education's books, in both forms (UX9), as Health's: what the schools cost against what comes back as a chart, and under it the statement, open, every line with its amount. |
| 4383 | 4 | `boolean educationBooksEmpty()` | Whether the schools' books hold nothing: nothing spent, no tuition billed and none forgiven. |
| 4400 | 82 | `VBox educationBooksStatement()` | The old Education books, every line but two: "Tuition the city covers" listed as a cost and the alert that the subsidy was counted twice. |

### UTILITIES (lines 4483-4622)

| line | len | member | says |
|---:|---:|---|---|
| 4490 | 48 | `void utilityBooksPage(VBox page)` | The utilities' books, in both forms (UX9): what each plant sells against what it costs as two bars, the sum of the two, and under them the statement, open, every line with its amount. |
| 4540 | 5 | `boolean utilityBooksEmpty()` | Whether the utilities' books hold nothing: nothing sold, no wages, nothing bought. |
| 4553 | 7 | `String powerSalesWords(UtilitiesHandler uh)` | Why power sold nothing while load is billed (UX9), or null while it sold something or billed nothing: sales are the kWh served at the month's clearing price, and the price is nothing while the founding grid, which run... |
| 4562 | 1 | `static double billedShare(double billed, double draw)` | The share of a draw that is billed: the measured share, where the books said "four fifths" (0.7.28). |
| 4572 | 50 | `VBox utilityBooksStatement()` | The old utilities' books, every line - but: kW for watts; the unbilled draw is the homes and the city's own buildings, not "resident draw"; households are not billed, rather than "have no cash account" (they have bala... |

### SAFETY (lines 4623-4707)

| line | len | member | says |
|---:|---:|---|---|
| 4630 | 34 | `void safetyBooksPage(VBox page)` | What safety costs, in both forms (UX9): the police against the prisons as two bars, and under them the statement, open, every line with its amount, and what crime took. |
| 4666 | 1 | `String safetyBooksNothing()` | What the safety books say with nothing spent on a station or a cell, one line: that none stands, or, where one does, that its month cost nothing. |
| 4671 | 1 | `private static String capital(String words)` |  |
| 4674 | 19 | `private VBox safetyBooksStatement(double policePay, double policeKeep, double prisonPay, double prisonKeep)` | The books' statement, every line, in both forms; the cost lines only while something is spent. |
| 4698 | 9 | `String perHead(Crime crime, double police, double prisons)` | "$X an officer on shift a year, and $Y a prisoner a year" - the officers past the founding constabulary, which costs nothing; while the police cost nothing it says so instead (foundingWords()), not "$0 an officer" wit... |

### UTILITIES AND SAFETY IN THE PANEL (UX9, 2026-12-01) (lines 4708-4826)

| line | len | member | says |
|---:|---:|---|---|
| 4720 | 13 | `void utilityPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | One of Utilities' pages in the panel (UX9): its events, the four figures, the page. |
| 4735 | 11 | `private VBox utilityRow(UtilityRow r)` | A capacity row as the panel's row: the served ring, the name with its (i) and "Build for it", what it says, the bar, who draws it, how short or spare. |
| 4748 | 9 | `void safetyPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | One of Safety's pages in the panel (UX9): the four figures, then the page. |
| 4759 | 61 | `private void crimePanel(VBox page, List<CityNeeds.Need> all)` | Where the crime comes from, and what the police and the cells are doing about it, as rows. |
| 4821 | 5 | `private static HBox rowOf(Node...kids)` |  |

