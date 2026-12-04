# ServicesScreen.java - 5,356 lines · 307 methods · 51 constants · interface

`ham/citybuildersim/ui/ServicesScreen.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (568), [Kept](Kept.md) (396), [CityNeeds](CityNeeds.md) (215), [PanelPieces](PanelPieces.md) (147), [CareType](CareType.md) (113), [Icons](Icons.md) (105), [BuildAdvice](BuildAdvice.md) (70), [EducationType](EducationType.md) (68), [Healthcare](Healthcare.md) (55), [Crime](Crime.md) (44), [Pieces](Pieces.md) (41), [BuildScreen](BuildScreen.md) (40), [Education](Education.md) (30), [AgeBand](AgeBand.md) (29), [PowerView](PowerView.md) (26), [Money](Money.md) (23), [BuildingManager](BuildingManager.md) (23), [Sickness](Sickness.md) (21), [CausesOfDeath](CausesOfDeath.md) (20), [Health](Health.md) (18), [SchoolingLadder](SchoolingLadder.md) (17), [UtilitiesHandler](UtilitiesHandler.md) (17), [SafetyType](SafetyType.md) (15), [PopulationManager](PopulationManager.md) (8), [Migration](Migration.md) (7), [AdultStage](AdultStage.md) (6), [LabourMarket](LabourMarket.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (5), [BuildingType](BuildingType.md) (4), [PopulationCohorts](PopulationCohorts.md) (4)... and 11 more

**Used by (15):** [BuildScreen](BuildScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [GovernmentScreen](GovernmentScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MapCards](MapCards.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md), [PanelPieces](PanelPieces.md), [PeopleScreen](PeopleScreen.md), [SchoolingProbe](SchoolingProbe.md), [SummaryScreen](SummaryScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 44 | SERVICES - WHAT THE CITY PROVIDES, AND HOW WELL IT COVERS. |
| 123 | THE FRAME (0.7.28) |
| 452 | THE PANEL'S FRAME (UX9, 2026-12-01) |
| 503 | THE FOUR FIGURES FOR WHICHEVER SYSTEM IS OPEN. |
| 622 | EVENTS (0.7.28) |
| 707 | · the screen's own pieces |
| 902 | HEALTH |
| 1008 | · the Overview |
| 1112 | · what people die of (R0b) |
| 1259 | · the care cards |
| 1406 | · general care |
| 1547 | · childcare and senior care |
| 1588 | · death care |
| 1688 | HEALTH IN BOTH FORMS (UX20, B1; mockups 4 and 5) |
| 1742 | · the pieces |
| 1832 | · the overview |
| 2027 | · general care |
| 2121 | · childcare and senior care |
| 2189 | · death care |
| 2250 | THE BOOKS' LINES in the panel's width, and the one voice on a full cemetery |
| 2319 | EDUCATION: THE FACTS THE PAGES ASK (UX9, 2026-12-01) |
| 2402 | EDUCATION IN BOTH FORMS (UX20, B2; mockup 6) |
| 2511 | · the alarms |
| 2566 | · the ladder |
| 2733 | · the schools above the ladder |
| 2812 | · the money |
| 2849 | · the pages |
| 3141 | EDUCATION |
| 3224 | · the pipeline |
| 3336 | · the basic ladder |
| 3364 | · a course |
| 3571 | UTILITIES |
| 3847 | SAFETY (2026-09-11) |
| 4101 | THE BOOKS. |
| 4167 | · HEALTH |
| 4273 | · · what it costs |
| 4285 | · · where the money goes |
| 4337 | · EDUCATION |
| 4435 | · · what it costs |
| 4444 | · · where the money goes |
| 4474 | · UTILITIES |
| 4501 | · SAFETY |
| 4586 | UTILITIES AND SAFETY IN BOTH FORMS (UX20, C; mockups 7 and 8) |
| 4797 | · the power's page |
| 4994 | · the water's page |
| 5051 | · Safety, one page |
| 5240 | · the utilities' books, wide |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 87 | `ServicesScreen.OVERVIEW` | `"Overview", BOOKS = "Books"` | The page every system opens on (0.7.28), and the last chip of each, its books. |
| 104 | `ServicesScreen.SERVICE_AREA_HOME` | `"Health"` | Which system, and which part of it - remembered like the build category. |
| 107 | `ServicesScreen.SERVICE_HOME` | `OVERVIEW` | ...and every system opens on its Overview (0.7.28; General care until then). |
| 133 | `ServicesScreen.FRAME_CHROME` | `268` | How much of the stage the fixed frame takes above the page's scroller: the head, the systems, the four figures with their sparklines and changes, the pages, and their gaps. |
| 254 | `ServicesScreen.BOUND_TO_SCROLLER` | `"services.scroller"` | The key in the page's properties for the scroller its width is bound to (drawPage()). |
| 366 | `ServicesScreen.NOTHING_ASKED` | `"nothing asked"` | What a tab says of a system nothing asks anything of. |
| 369 | `ServicesScreen.PANEL_TAB` | `(PanelPieces.WIDE - 3 * 6) / 4` | One tab's width in the panel: the row of four, the gaps between them taken out. |
| 854 | `ServicesScreen.MONEY_NAME` | `130, MONEY_NAME_NARROW = 78` | The width of a money row's name, wide and in the panel. |
| 1011 | `ServicesScreen.SICK_INFO` | `String.format("The bar is today's sick rate split into what makes it, in poin...` | The sick rate's (i): what the bar is, its floor and its cap, and why it is a cost of output and not of wages. |
| 1119 | `ServicesScreen.CAUSES_OF_DEATH_INFO` | `"What people died of in 1900, and how many still do.Each cause " + "follows C...` | What people die of's (i): the seven causes of 1900, that each follows Canada's own history, that a city short of water, food or care dies of them sooner, and that the children's share sits inside childcare's deaths. |
| 1391 | `ServicesScreen.BURIAL_INFO` | `"A household that can save a plot's price over ten years chooses burial; " + ...` | The burial choice (the death care page's note). |
| 1425 | `ServicesScreen.LONG_SICK_INFO` | `String.format("Everybody sick this month, by how long they have been ill: the...` | The long sick's (i): who can die of it, at what chance by age (the elders' too, which the old note left out). |
| 1434 | `ServicesScreen.RECOVERY_INFO` | `String.format("The share of the sick who get better in a month: %.0f%% with n...` | What care cures, in words. |
| 1550 | `ServicesScreen.INFANT_DEATHS_INFO` | `"The largest single effect in the health model — an uncovered city loses babi...` | What each effect of childcare and senior care says behind its (i), on the wide page and in the panel. |
| 1611 | `ServicesScreen.PLOTS_INFO` | `"Plots are consumed permanently — the land never comes back, and a cemetery "...` | Plots are permanent (the ground's note). |
| 1615 | `ServicesScreen.CREMATORIA_INFO` | `"A rate rather than a stock, and it needs almost no land — which makes it " +...` | The crematoria's note. |
| 2278 | `ServicesScreen.GROUND_FULL_WORDS` | `"every plot is taken"` | What a ground with no plot free says under its figure and beside its ring. |
| 2281 | `ServicesScreen.DISEASES_GONE` | `diseasesDownWords()` | What the wide page says where the diseases of 1900 are down to today's level, and which of them still kill (MED2). |
| 2294 | `ServicesScreen.CAUSES_WIDTHS` | `{ 300, 64, 150, 215 }` | The columns of the causes' table: its widths. |
| 2316 | `ServicesScreen.HEALTH_BOOKS_NOTHING` | `"No care building stands; nothing is spent.", HEALTH_BOOKS_NOT_RUN = "Nothing...` |  |
| 2330 | `ServicesScreen.NO_SCHOOL` | `"no school stands"` | What the first figure's note says of a city with no school of any kind (the Alerts' SCHOOLS and COLLEGES marks are on the tab). |
| 2333 | `ServicesScreen.STAGES` | `{ EducationType.ELEMENTARY, EducationType.MIDDLE, EducationType.HIGH }` | The three stages a child passes through, in order. |
| 2372 | `ServicesScreen.WOULD_COME_LEAST` | `.5` | The fewest people who would come to a school for it to be worth a button to build it: half a person, which people() writes as one. |
| 2387 | `ServicesScreen.GAUGES_WORDS` | `"The wage return and who can afford it read off live wages, so they answer th...` | What the two gauges are, said once where a page has several courses (the Professions), and at the foot of a course not built. |
| 2391 | `ServicesScreen.NOBODY_WOULD_COME` | `"Nobody would come, at today's wages and tuition: a school built now would te...` | What a course page says first where nobody would come: the school would teach nobody. |
| 2419 | `ServicesScreen.SCHOOLS` | `"Schools", AFTER_SCHOOL = "After school"` | Education's pages after the overview (UX20): the basic ladder as steps, and the qualification ladder with the schools above it. |
| 2680 | `ServicesScreen.SUBSIDY_INFO` | `"The subsidy is one dial for every course in the city, on the Policy screen, ...` | What the subsidy is, as the seat's price line said it: one dial, and what its ends do. |
| 2785 | `ServicesScreen.WOULD_COME_ROWS` | `4` | The most rows the overview's group draws: the rest are one line. |
| 2880 | `ServicesScreen.QUALIFICATION_INFO` | `"Pay after cost is a whole path: every fee along it after subsidy, and nothin...` | What the qualification ladder is and how it is struck, as Policy's page said it (moved with the page). |
| 3106 | `ServicesScreen.GAUGE_WIDE` | `260, GAUGE_COMPACT = 200` | The widths a course's two gauges are drawn at in the wide page's card and in the professions' cards. |
| 3124 | `ServicesScreen.GAUGE_GAP` | `12` | The gap between two gauges side by side. |
| 3313 | `ServicesScreen.DIPLOMA_INFO` | `"Teens age out at a steady rate and the ones who were in school leave with " ...` | The diplomas' (i): the teens' note, and what the figure is (and is not). |
| 3321 | `ServicesScreen.LADDER_INFO` | `String.format("The ladder serves the minimum of its three stages, not the ave...` | The basic ladder's notes: the minimum of three, and the four-and-three split. |
| 3331 | `ServicesScreen.PROFESSIONS_INFO` | `"A band row on the People screen can say the city has eight hundred " + "grad...` | The professions page's sentence. |
| 3486 | `ServicesScreen.GATES_INFO` | `String.format("The funnel is why that many and not more.Who could enrol holds...` | The gates' (i): why that many and not more, as the old page said it under its five lines. |
| 3498 | `ServicesScreen.COULD_ENROL` | `"Who holds the level this course takes, in the workforce - and for a " + "pro...` | Who could enrol, in words (the old page's note). |
| 3502 | `ServicesScreen.RETURN_INFO_PREFIX` | `"How much better off somebody is for doing it - 0 means not worth it.\n\n"` | The wage return's (i) opens on this, then says what the return is measured against (returnNote()). |
| 3771 | `ServicesScreen.POWER_INFO` | `"Power is counted in kilowatts, a rate - the screens wrote watts until " + "0...` | The power row's (i): the unit, the staff discount, one workforce, who is billed. |
| 3781 | `ServicesScreen.BROWNOUT_INFO` | `"Every industrial and commercial building's output is cut in proportion " + "...` | A brownout's (i), as the grid's old alert said it. |
| 3786 | `ServicesScreen.WATER_INFO` | `"Water is counted in units of 10,000 gallons a month.The people draw " + "the...` | The water row's (i). |
| 3967 | `ServicesScreen.CAUSES_INFO` | `"Every adult at liberty is counted once, at the heaviest reason they have.The...` | The causes' (i). |
| 3973 | `ServicesScreen.STOLEN_INFO` | `"What is stolen goes to the offenders' households.The killings are next" + " ...` | What is stolen, and the injured (the old "what it did" note). |
| 3977 | `ServicesScreen.CAUGHT_INFO` | `"Anybody caught with no staffed cell free stays on the street and keeps" + " ...` | Anybody caught with no cell (the prisons' note). |
| 3982 | `ServicesScreen.OFFICERS_INFO` | `crime -> String.format("%s officers per 100,000 people.Canada has %s; full co...` | The officers against Canada, and the founding constabulary. |
| 4200 | `ServicesScreen.PRICE_DOOR` | `120` | What a "Set the fee" door and its gap take of a price line's width in the panel. |
| 4203 | `ServicesScreen.PRICED_OUT_SHOWN` | `.5` | The fewest people priced out that the books say so of: half a person, which people() writes as one (a figure under it wrote "0 priced out"). |
| 4380 | `ServicesScreen.EDUCATION_BOOKS_NOTHING` | `"No school stands; nothing is spent.", EDUCATION_BOOKS_FOUNDING = "Only the f...` | ...and the one line it is: no school standing, the founding schools alone, or a school standing in a loaded city that has not run a month. |
| 4484 | `ServicesScreen.UTILITY_BOOKS_NOTHING` | `"The plants sell nothing and cost nothing this month."` | ...and the one line it is. |
| 4546 | `ServicesScreen.SAFETY_BOOKS_NOTHING` | `"No police station or prison stands; nothing is spent.", SAFETY_BOOKS_NOT_RUN...` |  |
| 4599 | `ServicesScreen.POWER_PAGE` | `"Power", WATER_PAGE = "Water"` | Utilities' pages after the overview (UX20): the power's and the water's. |
| 4602 | `ServicesScreen.HOMES_ALARM_SHARE` | `.25` | The share of the month's crimes that a reason homes mend (no home, crowding) must make before Safety raises an alarm of its own: a quarter of them. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 105 | `String serviceArea` |  |
| 108 | `String servicePage` |  |
| 118 | `final java.util.Set<String> detailsOpen` | Which "details" folds are open, by name - remembered while the game runs, not saved. |
| 121 | `private final java.util.Set<String> seen` | The events whose system has been opened since they happened, so their "!" goes (by kind and month). |
| 140 | `final Kept.Pool pool` | The services tab's kept nodes (Kept; study UP4, KP2): the page is drawn over last month's on each redraw, each system's sub-page a scope of its own. |
| 180 | `private boolean atTop` | Whether the page just drawn was picked by the player and opens at its top; and the scroller drawPage() last made. |
| 181 | `private javafx.scene.control.ScrollPane scroller` |  |
| 2422 | `private AdultStage schoolingStage` | Which stage of an adult's working life the qualification ladder is struck for: kept across a month, as the page's switch left it (it was Policy's). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 5320 | **type** `final class ServicesScreen` | The services tab: the four systems the city runs for its people - health, education, utilities and safety - each opening on an Overview whose one picture answers the system's question, then the pages behind it and the... |
| 42 | 1 | `ServicesScreen(UserInterface ui)` |  |

### SERVICES - WHAT THE CITY PROVIDES, AND HOW WELL IT COVERS. (lines 44-122)

| line | len | member | says |
|---:|---:|---|---|
| 84 | 1 | **type** `record ServiceArea(String name, String[] pages)` | A system, and the parts of it the second strip offers. |
| 89 | 13 | `static ServiceArea[] serviceAreas()` |  |
| 110 | 6 | `ServiceArea currentArea()` |  |

### THE FRAME (0.7.28) (lines 123-451)

| line | len | member | says |
|---:|---:|---|---|
| 143 | 3 | `void forget()` | A new city or a load: nothing of the last city's page is kept. |
| 148 | 3 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): none of its news has been read. |
| 152 | 26 | `void showServicesStatsMenu()` |  |
| 189 | 6 | `void drawPage(List<CityNeeds.Need> all, List<Event> events)` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck. |
| 197 | 1 | `boolean narrow()` | Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page methods ask this too. |
| 200 | 52 | `private void drawWidePage(ServiceArea area, List<CityNeeds.Need> all, List<Event> events)` | The wide page: today's, the frame over the page's own scroller. |
| 266 | 5 | `void openPage()` | Draw a page the player just picked, at the top of itself. |
| 273 | 7 | `void open(String area, String page)` | One system on one of its pages, at the top of it (0.7.28): every door into Services - the left panel's OFF SICK, Build's "why ›", a card, a part of a bar. |
| 286 | 19 | `static String[] pageFor(BuildAdvice.Measure m)` | The page that explains a Build ring (0.7.28), as {system, page}: Build's "why ›". |
| 306 | 6 | `static String[] areaNames()` |  |
| 313 | 6 | `static ServiceArea currentAreaFor(String name)` |  |
| 321 | 4 | `HBox head()` | The head: "Services › Health" with the people teal's swatch - the title a way back to the system's Overview - and Build's door at the right (a pill since 0.7.34; UX9: the one "Build for it", on the open system's categ... |
| 327 | 9 | `static String buildCategory(String area)` | The Build category a system is built in, or Build's Overview where it has none (UX9). |
| 338 | 8 | `static String areaIcon(String area)` | A system's icon: the Build category's it is built in, Utilities the power's. |
| 348 | 8 | `static boolean answers(String area, CityNeeds.Go go)` | The NEEDS YOU rows a system answers: Health's healthcare, Education's, Utilities' power and water, Safety's (UX9: the road is Infrastructure's, so a red street need does not light Utilities' dot). |
| 358 | 3 | `static CityNeeds.Need areaWorst(String area, List<CityNeeds.Need> all)` | A system's verdict: the worst of the rows it answers, of equals the least met since UX4 (CityNeeds.least(), the sidebar's circle and Build's tile) - by each row's colour since 0.7.41 (Need.verdictLevel(): a served row... |
| 363 | 1 | **type** `record Worst(String words, int level)` | A system's tab words and level (UX20): its worst row's figure as the sidebar writes it, with the row's name where the figure alone would not say which (power or water). |
| 376 | 6 | `static Worst areaWorstFigure(String area, List<CityNeeds.Need> all)` | A system's worst figure and its level (UX20, mockup 4's tabs): the row areaWorst() picks, written by CityNeeds.figure() as the sidebar's circle writes it ("2% · short", "none", "2 unheld") with Utilities' row named, a... |
| 387 | 4 | `int areaLevel(String area, List<CityNeeds.Need> all)` | A system's dot: the worst row's verdict, all of it. |
| 398 | 8 | `javafx.scene.layout.FlowPane areaStrip(List<CityNeeds.Need> all, List<Event> events)` | The systems, as chips (0.7.28): each its icon, its name and a dot in the colour of the worst NEEDS YOU row it answers, and a "!" while something happened there this month that the player has not opened. |
| 408 | 43 | `HBox areaChip(ServiceArea a, List<CityNeeds.Need> all, List<Event> events)` | One system's chip: icon, name, dot (UX9: the panel's row of four draws the same). |

### THE PANEL'S FRAME (UX9, 2026-12-01) (lines 452-502)

| line | len | member | says |
|---:|---:|---|---|
| 462 | 20 | `private void drawPanelPage(ServiceArea area, List<CityNeeds.Need> all, List<Event> events)` | The page drawn in the panel (UX9): PanelPieces' head over its body, the system's page in its column. |
| 484 | 8 | `HBox areaRow(List<CityNeeds.Need> all, List<Event> events)` | The four systems as chips on one line, each its icon, its name and its dot (UX9): areaStrip()'s, in the panel's width. |
| 494 | 8 | `javafx.scene.layout.GridPane panelFigures(List<CityNeeds.Need> all)` | The system's four figures as the panel's one row: each Kpi's label, figure, note and change on last month, a door with its words for a tip (UX9). |

### THE FOUR FIGURES FOR WHICHEVER SYSTEM IS OPEN. (lines 503-621)

| line | len | member | says |
|---:|---:|---|---|
| 522 | 2 | **type** `record Kpi(String label, String value, String note, String tone, String where, Runnable go, String series, ...` | One of the four: its label, figure, note and colour (a verdict only where a NEEDS YOU row judges it), its door - where, and what it opens - the history series its sparkline draws (null: none kept) and how its change o... |
| 525 | 10 | `HBox areaVitals(List<CityNeeds.Need> all)` |  |
| 536 | 8 | `List<Kpi> kpis(String area, List<CityNeeds.Need> all)` |  |
| 546 | 23 | `VBox kpiCell(Kpi k)` | A limit cell with its sparkline at the right of its figure and its change under the note. |
| 571 | 10 | `double[] lastTwo(String series)` | The last two months a series recorded, oldest first; NaN where it has fewer. |
| 583 | 9 | `String change(String series, java.util.function.DoubleFunction<String> written)` | A figure's change on last month, from its history: "▲ 0.1 pts on last month", "no change on last month"; null with under two months kept. |
| 594 | 4 | `static String points(double rate)` | A share of the workforce or a rate, in points: "13.8 pts", "0.03 pts" under a tenth. |
| 600 | 1 | `static String pct(double share)` | A share, as Build's rings write it. |
| 603 | 4 | `static int verdictOf(List<CityNeeds.Need> all, CityNeeds.Kind kind)` | The one verdict on a kind's row (Need.verdictLevel()): 0 with no row of it. |
| 609 | 1 | `static String tone(CityNeeds.Need n)` | A row's verdict colour - the one verdict on what it serves (Need.verdictLevel(), UX17), its struck level where it has no share - or the plain figure's where no row judges it. |
| 612 | 9 | `static CityNeeds.Need need(List<CityNeeds.Need> all, CityNeeds.Kind kind, CareType care, EducationType school)` | The NEEDS YOU row of a kind - for CARE, of a care type; for HIGHER_SCHOOL, of a school - or null. |

### EVENTS (0.7.28) (lines 622-706)

| line | len | member | says |
|---:|---:|---|---|
| 636 | 1 | **type** `record Event(String area, String key, String words, String whole, String tone)` | One event: its system, a key unique to it and its month, the line, its (i) (null: none) and its colour - a verdict, the event is news. |
| 638 | 37 | `List<Event> events()` |  |
| 677 | 14 | `HBox eventLine(String words, String whole, String tone)` | An event, or a state worth a line: a tinted line with its icon, its words wrapping, and its (i). |
| 693 | 3 | `void eventLines(VBox page, String area, List<Event> events)` | This system's events as lines. |
| 701 | 5 | `HBox eventScope(Event e)` | One event's line, in a scope keyed by its kind (its key less the month it began in, "outbreak:412" being "outbreak"), so a line that comes and goes does not move the others' nodes. |

### the screen's own pieces (lines 707-901)

| line | len | member | says |
|---:|---:|---|---|
| 710 | 7 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 719 | 7 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 728 | 3 | `static VBox card(Node...children)` | A card on the Build ground: raised, rounded, a hairline edge. |
| 733 | 21 | `static VBox card(Runnable go, String where, Node...children)` | A plain card or a door, styled once, with its whole look chosen before it is written. |
| 756 | 12 | `static HBox cardHead(String svg, String name, String info, Node right)` | A card's head: its icon in a teal square, its name, and its (i) at the right. |
| 779 | 18 | `VBox details(String name, String caption, java.util.function.Supplier<Node[]> inside)` | A fold: "details ▸ caption", and what is inside when it is open - remembered by name while the game runs (the land office's and the People page's way). |
| 799 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width. |
| 807 | 13 | `HBox priceLine(String text, String whole, String door, String policyPage)` | "fee $10 a visit · Set the fee ›": a price, and the door to the dial on the Policy tab. |
| 827 | 25 | `VBox moneyBars(String topName, List<Slice> top, String bottomName, List<Slice> bottom, Node right)` | Two stacked bars on one money scale, each with its total at the right, a key under them, and the bottom line beside them (0.7.28): the books' cost against what came back, a utility's sales against its wages. |
| 857 | 3 | `static HBox moneyRow(String name, List<Slice> parts, double total, double scale)` | One of moneyBars()'s rows: its name, the bar of its parts, its total. |
| 862 | 17 | `static HBox moneyRow(String name, List<Slice> parts, double total, double scale, double nameWidth)` | ...with its name `nameWidth` wide. |
| 881 | 7 | `static VBox bottomLine(String value, String name, String line, String tone)` | The bottom line beside a books card: a figure, its name and a line under. |
| 890 | 3 | `HBox buildFor(BuildAdvice.Measure m)` | "Build for it ›": Build's category opened on this ring, in the building pink - a pill since 0.7.34 (Pieces.doorPill()). |
| 895 | 6 | `static double sum(double[] values)` | A double[] in one figure - the education arrays are per-type. |

### HEALTH (lines 902-1007)

| line | len | member | says |
|---:|---:|---|---|
| 916 | 45 | `List<Kpi> healthKpis(List<CityNeeds.Need> all)` | The four figures: the sick rate, the thinnest care, the ground (or the unburied), the bill. |
| 963 | 4 | `static CareType thinnest(List<CityNeeds.Need> all)` | The living care least served (UX4: the least met of NEEDS YOU's three rows, CityNeeds.least(); the least coverage the month applied until then): general care first of equals. |
| 969 | 3 | `CityNeeds.Served careMet(CareType care, List<CityNeeds.Need> all)` | A care's verdict as every ring shows it (UX4): its NEEDS YOU row's, as Build's ring. |
| 980 | 11 | `String groundWords()` | The ground in a few words. |
| 993 | 9 | `String groundNote()` | ...and the line under it. |
| 1004 | 3 | `void healthPage(VBox page, List<CityNeeds.Need> all, List<Event> events)` | Health's pages on the wide page (UX20): the panel's drawing, in the wide column (healthPanel). |

### the Overview (lines 1008-1111)

| line | len | member | says |
|---:|---:|---|---|
| 1031 | 29 | `List<Part> sickParts()` | The sick rate's parts, in points, in the order the bar draws them - the floor, what the missing doctors add, hunger, no home, the unburied, an outbreak, violence, the 1918 influenza in its months (R0b) - and anything ... |
| 1062 | 4 | `static double named(Health h)` | Health's named parts, added: what the old breakdown summed. |
| 1068 | 5 | `double sickTrimmed()` | What the cap took off the parts, as a positive rate; 0 when it took nothing. |
| 1075 | 36 | `VBox sickStatement()` | The old breakdown, every line as it was: the fold under the bar. |

### what people die of (R0b) (lines 1112-1258)

| line | len | member | says |
|---:|---:|---|---|
| 1126 | 16 | `static String lowers(CausesOfDeath.Cause cause)` | What takes a cause away, in a few words: the catalogue's finds and the care that blunts it. |
| 1144 | 6 | `void causesOfDeathSection(VBox page)` | The section: its heading, and the table of the causes in a card (the seven of 1900, today's five since MED2). |
| 1157 | 17 | `javafx.scene.layout.GridPane causesOfDeathTable()` | One row a cause: its name over what lowers it, the dead of it in the last twelve months, that as a rate a year (per 100,000 people; mothers per 1,000 births), and what it was in 1900. |
| 1176 | 6 | `static void tableHead(javafx.scene.layout.GridPane table, int size, String...names)` | A table's column names at `size`, aligned as their columns are (Pieces.gridHead's, which are 9 px: too small for a table's heads, UX9). |
| 1184 | 23 | `private void causeRow(javafx.scene.layout.GridPane table, CausesOfDeath.Cause cause, int row, CausesOfDeath causes, double peop...` | One cause's row of the table (UX9: each in a scope of its own, as the causes come and go with the years). |
| 1209 | 15 | `VBox causesOfDeathNotes()` | Under the table: the TB sick while TB kills above today's level, and, once none of 1900's does, that they are down. |
| 1226 | 3 | `boolean diseasesGone()` | Whether the diseases of 1900 are down to today's level, as the model says (CausesOfDeath.diseasesOf1900Down). |
| 1231 | 4 | `boolean tbSickShown()` | Whether the TB sick show: while TB's 1900 excess can kill, or a person is sick of it (MED2). |
| 1237 | 5 | `double yearBirths()` | The births of the last twelve months, from the history's series; 0 when none are kept. |
| 1244 | 3 | `Node careScarceNote()` | At the right of the care's heading: which of the city's healthcare buildings' staff it fills worst (Build's note, on what stands). |
| 1249 | 9 | `String careScarceWords()` | ...its words. |

### the care cards (lines 1259-1405)

| line | len | member | says |
|---:|---:|---|---|
| 1269 | 3 | **type** `record CareWords(String name, String icon, String ring, double arc, String tone, String buys, String buysWo...` | What one care card says, worked out without drawing it (a probe reads it): its ring - its NEEDS YOU row's share and verdict, as Build's ring since UX4 (careMet(); the coverage the month applied, Healthcare.getCoverage... |
| 1273 | 45 | `CareWords careWords(CareType care, List<CityNeeds.Need> all)` |  |
| 1320 | 3 | `static String times(double factor)` | A factor, as the care pages write one: "×36.5", "×0.025". |
| 1325 | 8 | `String careInfo(CareType care, CityNeeds.Served met)` | Who a kind of care serves, and what its ring is (the old page's three notes, and what it serves). |
| 1339 | 8 | `String seniorNeedWords()` | SENIOR CARE'S DENOMINATOR IS PLACES, not people (0.7.28; the page read "People to serve" over a figure of places): a senior needs a fifth of a place, an elder a whole one (CareType.placesPerHead()). |
| 1354 | 9 | `String childNeedWords()` | CHILDCARE'S DENOMINATOR IS PLACES TOO (0.7.139, batch CC1): a baby wants about a third of a place - the share of under-6s in a centre - and a child a little under a fifth, the share of 6-to-12s in a before- or after-s... |
| 1365 | 24 | `CareWords deathWords(List<CityNeeds.Need> all)` | Death care's card: the dead dealt with as its ring, the ground left as what it buys, the plots as its bar. |
| 1398 | 7 | `static javafx.scene.text.Text textRun(String text, double size, String tone, boolean mono)` | A run of text in a flow: a figure in mono, or words. |

### general care (lines 1406-1546)

| line | len | member | says |
|---:|---:|---|---|
| 1409 | 7 | `void outbreakLines(VBox page, List<Event> events)` | The outbreak's events, or its running line where its news is already seen. |
| 1418 | 5 | `double[] longSick()` | The long sick, a bar a slot: everybody ill under a month to a year or more, in people (Sickness.peopleInSlot()). |
| 1443 | 14 | `javafx.scene.layout.GridPane deathChances(int size, double[] widths)` | The death chances by age, with the share of each band past two months and its dead last month. |
| 1466 | 27 | `VBox careFunnel(CareType care, List<CityNeeds.Need> all, double wide)` | Who a kind of care reaches, as a funnel: the people (or, for senior care, the places) it is measured against, the places built, the places staffed, and those it treated - with the people the fee turned away as a step ... |
| 1495 | 4 | `double shortBy(CareType care, List<CityNeeds.Need> all)` | How many of those a kind of care serves it does not reach, from the ring's share (UX9): nobody while the ring is full. |
| 1501 | 21 | `List<FunnelStep> careSteps(CareType care)` | ...its steps, worked out without drawing them. |
| 1529 | 6 | `boolean healthNotRunYet()` | True when a save from before 0.7.46 has been loaded and no month has run since: care that stands treated nobody, by the count (Healthcare's served[] was not saved until A3), while the fees it raised were. |
| 1537 | 9 | `HBox feeLine(CareType care, String per)` | "fee $10 a visit · Set the fee ›": the price of a kind of care, and the dial (Policy › Promises › Health). |

### childcare and senior care (lines 1547-1587)

| line | len | member | says |
|---:|---:|---|---|
| 1564 | 23 | `VBox careStatement(CareType care, List<CityNeeds.Need> all)` | The old page's first block - covers, the people or places it serves, built, staffed, short by - as it was. |

### death care (lines 1588-1687)

| line | len | member | says |
|---:|---:|---|---|
| 1591 | 9 | `HBox deathFeeLine()` | The funeral fees' line, with the door to the dial. |
| 1602 | 7 | `void groundLines(VBox page, List<Event> events)` | The events of the ground: nowhere to put the dead, the plots running out. |
| 1619 | 34 | `void deathNotices(VBox page)` | The two alerts the death care page always had - nowhere to bury them, filling up - as lines, on that page and on Health's Overview. |
| 1655 | 8 | `String outbreakWhole()` | The outbreak's (i), as the old alert said it. |
| 1665 | 22 | `VBox deathStatement()` | The old page's three blocks - this month, the ground, the crematoria - as they were, but for the ground's words. |

### HEALTH IN BOTH FORMS (UX20, B1; mockups 4 and 5) (lines 1688-1741)

| line | len | member | says |
|---:|---:|---|---|
| 1702 | 1 | `private double cardWide()` | A card's width for bars: the panel's, or 0 on the wide page, where a bar fills what holds it. |
| 1705 | 1 | `private double funnelWide()` | The funnel's width: the panel's card, or the wide card's old 560. |
| 1708 | 10 | `void healthPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | One of Health's pages in either form (UX20): its events, its head and alarms, its groups. |
| 1720 | 3 | `private void figuresRow(VBox page, List<CityNeeds.Need> all)` | The system's four figures, as the first thing after the events (the panel's Education, Utilities and Safety, and Health's books sheet). |
| 1728 | 8 | `void openHealthBooks()` | The door to the Health books sheet (UX20): Health has no Books tab, so the sheet is reached from the bill's line and opens wide, with every line it has. |
| 1738 | 3 | `static boolean hiddenPage(String area, String page)` | A page the tabs do not list but a door opens: every system's books sheet (UX20). |

### the pieces (lines 1742-1831)

| line | len | member | says |
|---:|---:|---|---|
| 1745 | 3 | **type** `private record Companion(String name, String value, String tone, String note)` | One of a head's four companions: its name, figure, the figure's tone and its note. |
| 1746 | 1 | `Companion(String name, String value, String note)` _(in ServicesScreen.Companion)_ |  |
| 1750 | 1 | `private static String firstUp(String s)` | A word with its first letter up. |
| 1756 | 27 | `private VBox healthHead(String icon, String caption, String big, String tone, String unit, String sentence, List<Companion> com...` | A page's head (UX20, mockups 4 and 5): its icon and name over the big figure, its unit and the sentence under them, and the companions beside, two across in the panel and up to four on the wide page, each a name over ... |
| 1784 | 11 | `private VBox companion(Companion c)` |  |
| 1797 | 6 | `private VBox healthGroup(String icon, String title, String hint, String info, Node...body)` | A group (UX20): its head with its icon, its (i) where it has one, then what it holds, on one card. |
| 1805 | 6 | `private VBox alarmColumn(List<Node> alarms, String well)` | A page's alarms, one under another, each in its own scope; or the one line when nothing is wrong. |
| 1813 | 3 | `private HBox pageDoor(String text, String icon, String area, String page)` | A door to a page of Services, with the page's icon (Jerus, 12-02: a pictogram wherever a page is named). |
| 1818 | 3 | `private VBox feeFold(String key, String caption, java.util.function.Supplier<HBox> line)` | The fees of a page, folded at its foot, shut until it is opened: the line says what it is and the fold holds today's fee line. |
| 1823 | 8 | `private VBox groundRow(String name, Node bar, String figure, String note, Node door)` | One row of the ground's group: its name and figure over a bar and a note, and its door where it has one. |

### the overview (lines 1832-2026)

| line | len | member | says |
|---:|---:|---|---|
| 1834 | 17 | `private void healthOverviewPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 1853 | 23 | `private VBox overviewHead(List<CityNeeds.Need> all)` | The overview's head (mockup 4): the sick rate, with what drives it, and beside it the least served care, the ground, the bill and what comes back. |
| 1878 | 5 | `private static Part biggestDriver(List<Part> parts)` | The part of the sick rate that is largest among those with a place where they are mended; null when none is above nothing. |
| 1885 | 10 | `private List<Node> overviewAlarms(List<CityNeeds.Need> all)` | The overview's alarms (mockup 4): each living care short of its need, with what it costs in deaths and its Build, then the ground. |
| 1897 | 10 | `private HBox careAlarm(CareType care, CareWords w, CityNeeds.Served met)` | One short care as an alarm: its share served, who it is for, its places against the need and what the shortfall costs, and the page's Build. |
| 1909 | 3 | `private boolean groundAlarming()` | Whether the ground has an alarm: somebody lying unburied, every plot taken, or death care filling up. |
| 1914 | 19 | `private HBox groundAlarm()` | The ground as an alarm (mockup 4): somebody lying unburied, every plot taken, or the crematoria and the ground filling; null when death care is easy. |
| 1935 | 28 | `private VBox sickGroup()` | WHERE THE SICK RATE COMES FROM (mockup 4): one bar of its parts, and the link to where the largest is mended. |
| 1965 | 9 | `private VBox careGroup(List<CityNeeds.Need> all)` | THE FOUR KINDS OF CARE (mockup 4): General care, Childcare, Senior care and Death care as cards, each opening its page. |
| 1979 | 10 | `VBox careCard(CareWords w, boolean short_)` | One care as a card (mockup 4): its ring, its icon and name, what it buys with its range and the places under it, and its Build where it is short; a click opens its page. |
| 1994 | 32 | `private VBox billGroup(List<CityNeeds.Need> all)` | THE BILL (mockup 4), the overview's last line: where the money goes, and the door to the books sheet, wide. |

### general care (lines 2027-2120)

| line | len | member | says |
|---:|---:|---|---|
| 2029 | 33 | `private void generalCarePanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 2068 | 22 | `private List<Node> generalAlarms(CareWords w, List<CityNeeds.Need> all)` | General care's alarms (mockup 5): the staff and the money, not the places. |
| 2092 | 3 | `private static VBox countCell(String value, String words)` | One of the long sick's three counts: its figure over its words. |
| 2097 | 11 | `private VBox longSickGroup()` | The sick by how long they have been ill, the counts and the bars (Wide's; the panel opens it wide). |
| 2110 | 10 | `private VBox effectPanel(String label, boolean lowerIsBetter, double now, double atNone, double atAll, boolean log, java.util.f...` | One effect of childcare or senior care: its name and which way is better, today's figure, and the scale under them. |

### childcare and senior care (lines 2121-2188)

| line | len | member | says |
|---:|---:|---|---|
| 2123 | 38 | `private void livingCarePanel(VBox page, CareType care, List<CityNeeds.Need> all)` |  |
| 2163 | 25 | `private VBox buysScales(CareType care, double c)` | What childcare or senior care buys: each thing drawn from nobody served to everybody, today's dot on it. |

### death care (lines 2189-2249)

| line | len | member | says |
|---:|---:|---|---|
| 2191 | 40 | `private void deathCarePanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 2236 | 13 | `VBox causesOfDeathLine()` | What people die of, in the panel (UX9): the causes with a death in the last twelve months and their counts, the largest first, and what the table is; the table itself is Wide's. |

### THE BOOKS' LINES in the panel's width, and the one voice on a full cemetery (lines 2250-2318)

| line | len | member | says |
|---:|---:|---|---|
| 2255 | 4 | `boolean groundFull()` | The ground has no plot free: a burial ground stands and every plot in it is taken (groundWords()' "full"). |
| 2264 | 6 | `String groundFullTone()` | A full ground's colour: a warning while the city deals with all of its dead (the ovens take them), NEEDS YOU's own step in the month it counts the plots' months left (the last plot's), and red while somebody is lying ... |
| 2272 | 4 | `boolean deathCareFilling()` | Death care is filling up: the ovens near full, whatever the ground, or the ground running out while a plot is free (with none, the full ground's own notice says it). |
| 2284 | 8 | `private static String diseasesDownWords()` | the words of DISEASES_GONE from the model: the causes of 1900 that today's base still names |
| 2297 | 4 | `boolean healthBooksEmpty()` | Health's books with nothing in them: nothing is spent and nothing comes back (UX9). |
| 2303 | 1 | `String healthBooksNothing()` | ...and the one line it is: that nothing stands, or, where something does, that its month cost nothing. |
| 2306 | 1 | `boolean noCareStands()` | No care building of any kind stands (the founding's own plots are no building). |
| 2309 | 6 | `private boolean noneStands(java.util.function.Predicate<BuildingsTemplate> which)` | No building of these stands. |

### EDUCATION: THE FACTS THE PAGES ASK (UX9, 2026-12-01) (lines 2319-2401)

| line | len | member | says |
|---:|---:|---|---|
| 2336 | 1 | `boolean noSchoolStands()` | Whether no school of any kind stands: not one seat built for any course. |
| 2339 | 5 | `double foundingSeats()` | The places of the founding schools (EDU2), every course of them: they were there before the city and cost it nothing. |
| 2346 | 1 | `boolean onlyFoundingSchools()` | Whether the founding schools' are all the places there are: the city has built no school of its own. |
| 2349 | 5 | `boolean noBasicStands()` | Whether no stage of the basic ladder has a seat built. |
| 2356 | 1 | `boolean basicShort()` | Whether a stage of the ladder is short: the narrowest stage's coverage (Education.basicCoverage()) is under all of it. |
| 2359 | 3 | `String heldUpBy()` | "held up by elementary", said only while a stage is short; null while every stage is served. |
| 2364 | 3 | `String noLadderWords()` | The ladder page's one line where no stage has a seat. |
| 2369 | 1 | `boolean unbuilt(EducationType t)` | Whether a school of this kind is not built at all: no seat, nobody in class (gate()'s "built"). |
| 2375 | 1 | `boolean wouldAnyoneCome(EducationType t)` | Whether anybody would come to a school of this kind built today (CityNeeds.wouldCome()). |
| 2381 | 4 | `String postsWords(EducationType t)` | "156 openings for graduates": what a school's graduates would fill (CityNeeds.hires(): the vacancies plus the holders leaving during the course). |
| 2394 | 1 | **type** `record ServedRing(String figure, double arc, String tone)` | A school's served ring as the panel reads it (UX9): its figure, how much of the ring is drawn, its tone. |
| 2397 | 4 | `ServedRing servedRing(EducationType t, List<CityNeeds.Need> all)` | The one served reading of a school, as NEEDS YOU's row and Build's ring show it: seats over who would come, a stage's coverage. |

### EDUCATION IN BOTH FORMS (UX20, B2; mockup 6) (lines 2402-2510)

| line | len | member | says |
|---:|---:|---|---|
| 2425 | 11 | `static String homeOf(String area, String page)` | Where a page of Education that is gone now has gone (UX20): any door that still says one of the old names opens its new home. |
| 2438 | 13 | `void educationPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | One of Education's pages in either form (UX20): its events, its head and alarms, its groups. |
| 2456 | 8 | `void openEducationBooks()` | The door to the Education books sheet (UX20): Education has no Books tab, so the sheet is reached from the bill's line and opens wide, with every line it has. |
| 2466 | 1 | `private EducationType heldStage()` | The stage the ladder is held up by (the narrowest), or null while every stage is served. |
| 2469 | 3 | `private double staffedSeats(EducationType stage)` | The places of one stage that are staffed: what the month teaches in. |
| 2474 | 3 | `private double toTeach(EducationType stage)` | Who a stage has to teach (BuildAdvice's demand for it). |
| 2479 | 1 | `private static String seatsWords(double seats)` | "1 seat", "3 seats". |
| 2482 | 1 | `private static String plus(double dollars)` | A signed sum of money: "+$360k" where it comes in, its own minus where it goes out. |
| 2485 | 9 | `private String ladderSentence()` | What the head says under its figure: where the ladder is held up and what that means for the children. |
| 2496 | 14 | `private VBox educationHead(List<CityNeeds.Need> all)` | The overview's head (mockup 6): the basic ladder served, and why, with the diplomas, the adults in class, the licences and the tuition in. |

### the alarms (lines 2511-2565)

| line | len | member | says |
|---:|---:|---|---|
| 2514 | 10 | `private List<Node> educationAlarms(List<CityNeeds.Need> all, boolean withAfter)` | The overview's alarms (mockup 6): the stage that holds the ladder up, with its Build, then the diploma-holders with no college or university to take them. |
| 2526 | 12 | `private HBox ladderAlarm(EducationType stage, ServedRing r)` | The narrowest stage as an alarm: its staffed seats against who it has to teach, what the other stages teach, and its Build. |
| 2540 | 8 | `private List<EducationType> waitingCourses()` | The courses above the ladder that stand unbuilt while somebody would come to them, the most wanted first: college and university. |
| 2550 | 15 | `private HBox afterSchoolAlarm()` | The diploma-holders with no college or university to go on to, and how many would go, at today's wages and tuition. |

### the ladder (lines 2566-2732)

| line | len | member | says |
|---:|---:|---|---|
| 2569 | 6 | `private static String stepStyle(boolean narrowest, String tone)` | A step's colours: its own verdict while it is the narrowest (red where it is red), the raised card otherwise. |
| 2581 | 34 | `private VBox ladderStep(EducationType stage, List<CityNeeds.Need> all, boolean door)` | One step of the basic ladder (mockup 6): its ring, its icon and name, who it teaches and out of how many, and under them its own seat's price a month and who pays it: the household's share and the city's, the subsidy ... |
| 2617 | 7 | `private static Label centred(Label l)` | A label's words centred under a ring. |
| 2626 | 5 | `private static Label figureCentred(String text, double size, String tone)` | A figure that is never cut, centred over what it stands on. |
| 2633 | 20 | `private VBox diplomaStep()` | The ladder's end as a step (mockup 6): the diplomas the school leavers took this month, or "not recorded yet" after a load. |
| 2655 | 6 | `private static VBox between()` | The chevron between two steps (Icons.RIGHT), centred on the height of the steps. |
| 2663 | 15 | `private HBox subsidyLine(String words)` | The seat share, said once with its door: the subsidy is one dial for every course, and its one home is Policy > Promises. |
| 2685 | 19 | `private VBox ladderGroup(List<CityNeeds.Need> all, boolean onSchools)` | The ladder as a group (mockup 6): the three stages and the diplomas as steps with a chevron between, the seat share under them; a ladder with no seat is one line. |
| 2706 | 5 | `private VBox stagesGroup(List<CityNeeds.Need> all)` | The stages one by one (the Schools page): the ring, the stage's name with its Build, its seats against who it has to teach, and what is in class. |
| 2713 | 19 | `private HBox stageDetail(EducationType stage, List<CityNeeds.Need> all)` | One stage's seats: its ring, its name with "Build for it", its bar at the width beside the ring, its figures. |

### the schools above the ladder (lines 2733-2811)

| line | len | member | says |
|---:|---:|---|---|
| 2736 | 9 | `private int[] coursesBuilt()` | The courses above the ladder, built or not, as a count: (built, all). |
| 2747 | 4 | `private static String yearsWords(EducationType t)` | "4 years", "1 year": a course's length (EducationType.months()). |
| 2753 | 30 | `private VBox wouldComeGroup(List<CityNeeds.Need> all)` | The overview's group of the schools above the ladder not built (mockup 6): ranked by who would come, each with its Build; the rest in one line. |
| 2788 | 23 | `private HBox wouldComeRow(EducationType t, double most)` | One school not built as a row (mockup 6): its icon, name and length, a bar of who would come against the most wanted, the figure, and its Build. |

### the money (lines 2812-2848)

| line | len | member | says |
|---:|---:|---|---|
| 2815 | 4 | `private static String netPhrase(double net)` | The net as a phrase worded by its sign (UX20: the tile and the books printed -getNetCost() under a cost label, so a surplus stood under "cost"). |
| 2825 | 23 | `private VBox educationBillGroup()` | THE MONEY (mockup 6), the overview's last line: the bill (the teachers' wages and the buildings, Education.getGrossCost()), the tuition in (the households', getFees()) and the net, worded surplus or cost by its sign; ... |

### the pages (lines 2849-3140)

| line | len | member | says |
|---:|---:|---|---|
| 2852 | 8 | `private void educationOverviewPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | Education's overview (mockup 6): its events, the head, the alarms with their mends, the ladder in short, what would come above it, and the bill. |
| 2862 | 16 | `private void schoolsPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | The Schools page: the basic ladder as steps, each stage's seats, and the ladder as a table behind its fold. |
| 2896 | 3 | `private static double postsOf(SchoolingLadder.Row row, PopulationManager pm)` | The posts a step of the ladder has, the figure People > Work shows (UX20: three getters gave three figures under the word "posts"): a band's staffable posts (PopulationManager.staffablePostsByBand(): the licensed post... |
| 2905 | 1 | **type** `record RungFacts(double left, double cost, double after, String line, SchoolingLadder.Verdict verdict)` | What one step of the qualification ladder draws, worked out without drawing it (SchoolingProbe reads it, as it read Policy's bars): the bar's two runs (what is left of the pay after the course, what the course costs o... |
| 2907 | 12 | `static RungFacts rungFacts(SchoolingLadder.Row row, SchoolingLadder.View view, PopulationManager pm, String openings)` |  |
| 2921 | 5 | `static double rungScale(SchoolingLadder.View view)` | The ladder's common scale: the most any step pays a month, so every bar is drawn on one. |
| 2928 | 7 | `private static String verdictTone(SchoolingLadder.Verdict v)` | The tone a verdict of the ladder is said in: no posts red, a step under or far above the one below amber, the rest the quiet grey. |
| 2937 | 7 | `private void afterSchoolPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | The After school page: the head, the qualification ladder, and each course's funnel behind a fold. |
| 2946 | 10 | `private VBox afterSchoolHead(SchoolingLadder.View view)` | After school's head (mockup 6): how many of the schools above the ladder are built, what the page says, the diploma-holders and the seat subsidy. |
| 2958 | 21 | `private VBox qualificationGroup(SchoolingLadder.View view, List<CityNeeds.Need> all)` | The qualification ladder (moved from Policy > Wages > The ladder, UX20): each step's pay after its course's cost, its posts and holders, a Young adults / Established switch. |
| 2985 | 51 | `private VBox rung(SchoolingLadder.Row row, SchoolingLadder.View view, double scale, List<CityNeeds.Need> all)` | One step of the qualification ladder: its icon and name, a bar of what it pays a month (what is left after the course's cost in the money blue, what the course costs of it in the spending orange), what is left; under ... |
| 3038 | 18 | `private Node[] courseFold()` | Each course's funnel, its two gauges and everybody part way through (the old College, University and Professions pages), behind one fold. |
| 3062 | 42 | `private VBox courseBody(EducationType course)` | What a course is, in the panel's card: not built, the sentence, who would come and the two gauges as bars - with the door only while somebody would come, and where nobody would, the sentence that says so first (a door... |
| 3109 | 13 | `Region gaugeBars(EducationType course, LabourMarket market, double width, boolean across)` | The two reasons somebody is willing (the wage return, who can afford it) as bars of a share: stacked, or side by side at half the width each. |
| 3127 | 13 | `static VBox shareBar(String name, double share, String info, double width)` | A share as a bar: its name and its (i) over it at the left, its figure at the right; held to one (a return past a doubling is full participation already). |

### EDUCATION (lines 3141-3223)

| line | len | member | says |
|---:|---:|---|---|
| 3161 | 37 | `List<Kpi> educationKpis(List<CityNeeds.Need> all)` |  |
| 3212 | 6 | `boolean educationNotRunYet()` | True when a save has been loaded and no month has run since. |
| 3220 | 3 | `void educationPage(VBox page, List<CityNeeds.Need> all, List<Event> events)` | Education's pages on the wide page (UX20): the panel's drawing, in the wide column (educationPanel). |

### the pipeline (lines 3224-3335)

| line | len | member | says |
|---:|---:|---|---|
| 3234 | 2 | **type** `record SchoolNode(EducationType type, String ring, double arc, String ringTone, String line1, String line2,...` | One school as the pipeline draws it, worked out without drawing it: its ring - since 0.7.41 what it serves in the one verdict on it: a basic stage's coverage, a school above the ladder its seats over who would come (i... |
| 3237 | 34 | `SchoolNode schoolNode(EducationType t, List<CityNeeds.Need> all)` |  |
| 3279 | 1 | **type** `record Gate(String binding, String words)` | Which gate holds a course above the ladder, from the reads the course page draws its funnel from: no seats built (how many would come, and since 0.7.51 the posts for them, CityNeeds.hires()), built and unstaffed, the ... |
| 3281 | 18 | `Gate gate(EducationType t)` |  |
| 3305 | 6 | `static Node lane(List<? extends Node> nodes)` | A lane of nodes that wraps rather than overflowing a narrow window. |

### the basic ladder (lines 3336-3363)

| line | len | member | says |
|---:|---:|---|---|
| 3339 | 24 | `javafx.scene.layout.GridPane ladderTable()` | The old ladder table: stage, to teach, seats, staffed, in class, served ("covered" until 0.7.41). |

### a course (lines 3364-3570)

| line | len | member | says |
|---:|---:|---|---|
| 3367 | 4 | `static String courseHead(EducationType course)` | A course's heading line: its length and who it takes. |
| 3379 | 73 | `VBox courseView(EducationType course, boolean compact)` | The course's picture: the funnel (could enrol, willing, start a month, seats free, enrolling) with the gate that binds outlined, the two gauges (the wage return, who can afford it), and the cohort bars - or, for a cou... |
| 3458 | 26 | `List<FunnelStep> courseSteps(EducationType course)` | A course's gates as funnel steps, worked out without drawing them: who could enrol, of whom willing, who start in a month, the seats free and who enrols - the old page's figures, from the same reads. |
| 3505 | 15 | `static String affordNote(double afford)` | Who can afford it, in words. |
| 3522 | 18 | `String returnNote(EducationType course, LabourMarket market, double back)` | What the wage return is actually comparing, in words. |
| 3542 | 28 | `VBox courseStatement(EducationType course)` | The old course block's lines - the pipeline, the gates, the two things that move it - as they were. |

### UTILITIES (lines 3571-3846)

| line | len | member | says |
|---:|---:|---|---|
| 3595 | 23 | `List<Kpi> utilityKpis(List<CityNeeds.Need> all)` | SERVED (0.7.41): POWER and WATER read what they serve, in the one verdict - they were the share supplied, held to 100%, in NEEDS YOU's colour for the load (ui9's decision 5). |
| 3620 | 1 | `static String energy(double kwh)` | A month's energy in MWh, whole, for a figure (the dispatch's own lines keep their tenths): under half a MWh, its kWh. |
| 3628 | 1 | **type** `record PowerStory(CityNeeds.Served served, String words, String note, boolean left, double delivered)` | The power as the page tells it, once (UX9): `served` is the ring and the figure - the peak hour's share, or the share of the load asked at the grid that the month's dispatch delivered, whichever is smaller (CityNeeds.... |
| 3630 | 15 | `PowerStory powerStory(List<CityNeeds.Need> all)` |  |
| 3646 | 10 | `VBox powerRun(PowerView.Row row)` |  |
| 3657 | 1 | `static String powerMonth(int month)` |  |
| 3658 | 1 | `static String powerEnergy(double kwh)` |  |
| 3659 | 1 | `static String powerPrice(double thousandsPerKwh)` |  |
| 3660 | 5 | `static String powerColour(int id)` |  |
| 3667 | 4 | `static CityNeeds.Served met(CityNeeds.Need n)` | A row's verdict; with no row - nothing built and nothing asked - all of it met. |
| 3673 | 5 | `static String powerWords(CityNeeds.Served power, List<CityNeeds.Need> all)` | The power's words (UX4): the verdict's, and what it is read at - the peak hour, by the wires when they serve the less of it. |
| 3690 | 4 | **type** `record UtilityRow(String name, String icon, String figure, String figureWords, String tone, double could, d...` | One capacity row, worked out without drawing it: its name and icon; the verdict figure - what it serves, unclamped, in the one verdict on it (0.7.41; the share supplied, held to 100%, in NEEDS YOU's colour for the loa... |
| 3695 | 43 | `List<UtilityRow> utilityRows(List<CityNeeds.Need> all)` |  |
| 3746 | 7 | `static String shortWords(double asked, double now, double could, java.util.function.DoubleFunction<String> unit)` | How short or spare a supply is, both ways (spec bug 17: the page's "Short by" was full staff against the draw and its alert was now against the draw, and neither said which): "short 38.9 MW now · 26.6 MW even fully st... |
| 3755 | 9 | `SegmentBar capacityBar(UtilityRow r, double width, double band)` | A capacity row's bar: now solid, at full staff light, the city's ask the white tick. |
| 3766 | 3 | `static String capacityWords(UtilityRow r)` | ...and what it says: now, at full staff, and what the city asks. |
| 3801 | 45 | `VBox utilityStatement(String key)` | A row's old lines, in its fold - kW for watts, and the homes for "resident draw". |

### SAFETY (2026-09-11) (lines 3847-4100)

| line | len | member | says |
|---:|---:|---|---|
| 3862 | 23 | `List<Kpi> safetyKpis(List<CityNeeds.Need> all)` |  |
| 3887 | 4 | `String foundingShort()` | ...in the few words a figure's cell holds (two lines at the label's size): "4 founding officers, not on the payroll". |
| 3897 | 10 | `String foundingWords()` | "4 officers of the founding constabulary, not on the city's payroll" (UX9): said only while officers are on shift and the police cost nothing - the constabulary is not a building and nobody is paid for it (BuildingMan... |
| 3913 | 5 | `double[] policeFigures()` | The officers on shift and the officers full cover takes (UX9), both of the month the crime was struck on, as Crime.getCoverage() - the one over the other - is: the figures row, the ring, the bar and the words are one ... |
| 3920 | 5 | `double[] cellFigures()` | ...and the staffed cells with the cells the month's caught need, the same month's: the prisoners beside them were put in these. |
| 3932 | 13 | `List<Part> crimeParts()` | The crime's reasons as parts of the month's crime: Crime's own split (getCrimes(cause), each cause's share of the pressure), in the causes' order and the categories' colours - never a verdict's. |
| 3950 | 15 | `VBox liveCauses(List<Part> parts, double width, double band, java.util.function.DoubleFunction<String> figure)` | A cause bar of the parts that are something, and the parts that are nothing said in one line under it (UX9): the bar's key greyed "none" entries out beside the live ones, in a row of their own. |
| 3990 | 23 | `VBox causesTable()` | The old "Where it comes from" table: reason, adults, weight, crimes. |
| 4014 | 13 | `private VBox policeStatement(double[] police)` |  |
| 4029 | 3 | `boolean noPrison()` | Whether no prison stands: no cell built and nobody inside. |
| 4034 | 5 | `String noPrisonWords()` | The one line a city with no prison gets (UX9): nothing is spent, and how many of the caught were let go. |
| 4044 | 56 | `void prisonsPage(VBox page)` | Who is inside, and whether the city can hold who the police catch, in both forms (UX9): the cells against the cells needed as one supply bar, with what is spare said; with no prison standing, one line and no bar or ch... |

### THE BOOKS. (lines 4101-4166)

| line | len | member | says |
|---:|---:|---|---|
| 4122 | 3 | `HBox bookRow(String label, double thousands, String tone)` | One line of a set of books: label, figure, and a colour when it matters. |
| 4132 | 3 | `HBox sLine(String label, String value, String tone)` | A statement's line: its name and its figure. |
| 4137 | 1 | `HBox sLine(String label, String value)` | A statement's line with no tone. |
| 4140 | 6 | `VBox sColumn(Node...rows)` | A statement's column: its lines one under another, as wide as the page (the panel's) or as the old statement (STATEMENT). |
| 4148 | 3 | `Node sTotal(String label, String value, String tone)` | A statement's total: a rule, then its figure in full. |
| 4153 | 3 | `Node sHead(String title)` | A statement's block heading. |
| 4158 | 3 | `Node sSub(String title)` | A statement's sub-heading. |
| 4163 | 3 | `Node sNote(String text)` | A note under a statement's lines. |

### HEALTH (lines 4167-4336)

| line | len | member | says |
|---:|---:|---|---|
| 4173 | 25 | `void healthBooksPage(VBox page)` | Health's books, in both forms (UX9): what care costs against what comes back as a chart, and under it the statement, open, every line with its amount. |
| 4206 | 13 | `String pricedOutWords()` | ...and who the price turned away (2026-09-19): the dial is on the Policy tab's Health page; this line says what it did. |
| 4227 | 109 | `VBox healthBooksStatement()` | The old Health books, every line: what care charges for, what it costs, where the money goes. |

### EDUCATION (lines 4337-4473)

| line | len | member | says |
|---:|---:|---|---|
| 4343 | 29 | `void educationBooksPage(VBox page)` | Education's books, in both forms (UX9), as Health's: what the schools cost against what comes back as a chart, and under it the statement, open, every line with its amount. |
| 4374 | 4 | `boolean educationBooksEmpty()` | Whether the schools' books hold nothing: nothing spent, no tuition billed and none forgiven. |
| 4391 | 82 | `VBox educationBooksStatement()` | The old Education books, every line but two: "Tuition the city covers" listed as a cost and the alert that the subsidy was counted twice. |

### UTILITIES (lines 4474-4500)

| line | len | member | says |
|---:|---:|---|---|
| 4477 | 5 | `boolean utilityBooksEmpty()` | Whether the utilities' books hold nothing: nothing sold, no wages, nothing bought. |
| 4490 | 7 | `String powerSalesWords(UtilitiesHandler uh)` | Why power sold nothing while load is billed (UX9), or null while it sold something or billed nothing: sales are the kWh served at the month's clearing price, and the price is nothing while the founding grid, which run... |
| 4499 | 1 | `static double billedShare(double billed, double draw)` | The share of a draw that is billed: the measured share, where the books said "four fifths" (0.7.28). |

### SAFETY (lines 4501-4585)

| line | len | member | says |
|---:|---:|---|---|
| 4508 | 34 | `void safetyBooksPage(VBox page)` | What safety costs, in both forms (UX9): the police against the prisons as two bars, and under them the statement, open, every line with its amount, and what crime took. |
| 4544 | 1 | `String safetyBooksNothing()` | What the safety books say with nothing spent on a station or a cell, one line: that none stands, or, where one does, that its month cost nothing. |
| 4549 | 1 | `private static String capital(String words)` |  |
| 4552 | 19 | `private VBox safetyBooksStatement(double policePay, double policeKeep, double prisonPay, double prisonKeep)` | The books' statement, every line, in both forms; the cost lines only while something is spent. |
| 4576 | 9 | `String perHead(Crime crime, double police, double prisons)` | "$X an officer on shift a year, and $Y a prisoner a year" - the officers past the founding constabulary, which costs nothing; while the police cost nothing it says so instead (foundingWords()), not "$0 an officer" wit... |

### UTILITIES AND SAFETY IN BOTH FORMS (UX20, C; mockups 7 and 8) (lines 4586-4796)

| line | len | member | says |
|---:|---:|---|---|
| 4605 | 1 | `void utilityPage(VBox page, List<CityNeeds.Need> all, List<Event> events)` | The wide page's utilities, as the panel's. |
| 4608 | 1 | `void safetyPage(VBox page, List<CityNeeds.Need> all, List<Event> events)` | The wide page's safety, as the panel's. |
| 4611 | 1 | `void openUtilityBooks()` | The door to the Utilities books sheet (UX20): Utilities has no Books tab, so the sheet is reached from the money line and opens wide. |
| 4614 | 1 | `void openSafetyBooks()` | The door to the Safety books sheet (UX20): Safety has no Books tab, so the sheet is reached from the bill's line and opens wide. |
| 4616 | 8 | `private void openBooksSheet(String area)` |  |
| 4626 | 1 | `private static String tm(double thousands)` | A sum of money in thousands, as a figure: "$7.56B", "-$618M". |
| 4629 | 1 | `static double powerNetOutside(UtilitiesHandler uh)` | What power nets from outside the city: the books' net income (getElectricityIncome() carries the water works' payment to it) less that payment, which is made inside the city and counts nowhere in the treasury. |
| 4632 | 1 | `static double waterNetOutside(UtilitiesHandler uh)` | ...and what water nets from outside: its books' net income (less the same payment) with the payment put back. |
| 4635 | 8 | `void utilityPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | One of Utilities' pages in either form (UX20): the overview, the power's page, the water's, or the books sheet by its door. |
| 4645 | 10 | `private void utilityOverviewPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | The overview (mockup 7): the head, the alarms, power and water as cards, who draws them, how the power ran, and the money. |
| 4657 | 24 | `private VBox utilityHead(List<CityNeeds.Need> all)` | The overview's head: the share of the load delivered, with the power, the water, what the grid left unserved and what they earn beside it. |
| 4683 | 9 | `private List<Node> utilityAlarms(List<CityNeeds.Need> all)` | The overview's alarms (mockup 7): the power short at the peak, by the wires where that is the cause, and the water when it is tight or short; each with its Build. |
| 4694 | 17 | `private HBox powerAlarm(List<CityNeeds.Need> all, PowerStory power)` | The power's alarm: the gap at the peak and its cause, where the model names one: the wires, whose units carry less of the peak than the plants make. |
| 4713 | 7 | `private HBox waterAlarm(UtilityRow r)` | The water's alarm: the units spare while it is tight, or short; its figures and the limit that holds the plants back. |
| 4722 | 5 | `private Node[] supplyCards(List<CityNeeds.Need> all)` | Power and water as cards (mockup 7): each its ring, its bar with the city's ask as the tick, how short or spare it is, and its page on a click. |
| 4728 | 11 | `private VBox supplyCard(UtilityRow r)` |  |
| 4741 | 9 | `private VBox utilityDrawsGroup(List<CityNeeds.Need> all)` | Who draws the power and the water, one bar each: homes are not billed for either, said once. |
| 4752 | 19 | `private VBox powerRanGroup()` | The month's power as one bar (delivered, lost on the wires, unserved) with generation, curtailment and the price as chips. |
| 4773 | 6 | `private static String priceRange(PowerView.View v)` | The prices the month's six blocks cleared at: one where they agree, "from" and "to" where they do not. |
| 4781 | 15 | `private VBox utilityMoneyGroup()` | The money line (mockup 7): what power and water net from outside the city, the internal transfer between them, and the two together; the books open wide from it. |

### the power's page (lines 4797-4993)

| line | len | member | says |
|---:|---:|---|---|
| 4799 | 14 | `private void powerPagePanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 4814 | 16 | `private VBox powerHead(List<CityNeeds.Need> all)` |  |
| 4835 | 24 | `private VBox plantsGroup(String title, String icon, BuildingType category, String none, BuildAdvice.Measure...kinds)` | The plants (or the works) that stand, a row each with its count, and what is on site: the first measure's buildings are the plants, the others' (the grid's units) are listed under them. |
| 4861 | 3 | `private static String noWorks(String what, String made)` | What a page says where none of its buildings stands: that, and what the founding supply makes, where it makes some. |
| 4866 | 10 | `private HBox plantRow(BuildingsTemplate t, long quantity, long widest)` | One kind of building standing: its icon and name, a bar on the widest count, and the count. |
| 4878 | 17 | `private VBox blocksGroup()` | Each block of the month, the load it asked at the grid and what went unserved: "Short in every block" where each did. |
| 4896 | 20 | `private HBox blockRow(PowerView.View v, int half)` |  |
| 4918 | 13 | `private VBox tariffLine()` | The tariff line: what the blocks cleared at, and the months the dispatch, the tariffs and the bills are of. |
| 4933 | 3 | `private Node earnLine(String name, double thousands)` | One line of what a utility earns: its name and the sum, in the money's blue where it comes in and the spending orange where it goes out. |
| 4938 | 18 | `private VBox powerEarnsGroup()` | What power earns from outside the city, line by line, with the sale to the water works as the one separate line under it: an internal transfer. |
| 4961 | 32 | `VBox powerDispatchFold(PowerView.View v)` | What is left of the old dispatch card, folded: the firm capacity against the peak, each plant's run, fuel and receipts in merit order, the tariff's parts and the fuel paid. |

### the water's page (lines 4994-5050)

| line | len | member | says |
|---:|---:|---|---|
| 4996 | 12 | `private void waterPagePanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` |  |
| 5009 | 4 | `private UtilityRow waterRow(List<CityNeeds.Need> all)` |  |
| 5014 | 8 | `private VBox waterHead(List<CityNeeds.Need> all)` |  |
| 5024 | 10 | `private VBox waterSourcesGroup()` | Where the water comes from: the lakes' and the river's fresh water against the sea's, and the limit on the first. |
| 5036 | 14 | `private VBox waterEarnsGroup()` | What water earns from outside the city, with the power it buys of the power utility as the one separate line: an internal transfer. |

### Safety, one page (lines 5051-5239)

| line | len | member | says |
|---:|---:|---|---|
| 5054 | 21 | `void safetyPanel(VBox page, List<CityNeeds.Need> all, List<Event> events)` | Safety's one page (mockup 8): the head, the alarms, where the crime comes from, the police, what it did, the prison where one stands, and the bill. |
| 5077 | 4 | `private Crime.Forecast stationForecast()` | One station's forecast, the model's (Crime.oneMoreStation()): null with no station to build or nobody to police. |
| 5083 | 6 | `String forecastWords()` | One more police station, as the model works it: "One more police station: coverage 89% → 100%, crimes a month 196.8 → 61.3"; null with no station to build or nobody to police. |
| 5091 | 15 | `private VBox hintedGroup(String icon, String title, String hint, String info, Node...body)` | A group whose head says both a quiet hint and has its (i): the hint, then the (i), at the head's right (healthGroup() gives the (i) alone). |
| 5108 | 20 | `private VBox crimeHead(List<CityNeeds.Need> all)` | The head: the crime a month and what makes it, with the police's cover, what they take off, the prison and the bill beside it. |
| 5130 | 10 | `private List<Node> crimeAlarms(List<CityNeeds.Need> all)` | The alarms (mockup 8): the caught let go for want of a prison, and a reason homes mend (no home, crowding) that makes a share of the crime. |
| 5142 | 9 | `private HBox letGoAlarm(List<CityNeeds.Need> all)` | The caught let go: how many, and why (no prison, or the cells full), with the Build of cells. |
| 5153 | 9 | `private HBox homesAlarm(Crime.Cause cause, double made)` | A reason homes mend: its share of the crime, who it is, and the way to mend it, which is homes, not police. |
| 5164 | 5 | `private VBox causesGroup()` | Where the crime comes from, one bar of the reasons; the ones at nothing are said in a line under it. |
| 5171 | 18 | `private VBox policeGroup()` | The police against full cover as one bar, the crimes with none and with these, and a station's forecast on its Build. |
| 5194 | 5 | `private Node forecastChip(Crime.Forecast f)` | A station's forecast, the model's (Crime.oneMoreStation()): "A station: 21.7 → 21.7", the crimes a month now and with one more, beside the page's one Build button, which says "Build for it" as every Build does (PanelP... |
| 5201 | 17 | `private VBox didGroup()` | What it did this month, three tiles (violent, killed, property), the caught and the held under them, the totals since the founding in the group's line. |
| 5220 | 19 | `private VBox safetyBillGroup()` | The bill, the page's last line: what safety costs a month, or that nothing is spent, and the books opened wide. |

### the utilities' books, wide (lines 5240-5356)

| line | len | member | says |
|---:|---:|---|---|
| 5248 | 49 | `void utilityBooksPage(VBox page)` | The utilities' books, in both forms (UX9; UX20): what each plant sells to the outside against what it costs as two bars, the sum of the two, and under them the statement, open, every line with its amount. |
| 5303 | 53 | `VBox utilityBooksStatement()` | The utilities' books, every line (UX9; UX20): kW for watts; the unbilled draw is the homes and the city's own buildings, not "resident draw"; households are not billed; the water's "four fifths" unpaid for is the meas... |

