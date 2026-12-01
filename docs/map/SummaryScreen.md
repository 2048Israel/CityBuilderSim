<<<<<<< HEAD
# SummaryScreen.java - 1,561 lines · 33 methods · 8 constants · interface
=======
# SummaryScreen.java - 1,568 lines · 33 methods · 8 constants · interface
>>>>>>> origin/main

`ham/citybuildersim/ui/SummaryScreen.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The left panel's content: the summary and the dashboard - the vitals, the
> alert block, the six lines that are always worth a glance or the thirteen
> folded sections - and the problem list that decides what goes red, drawn
> from CityNeeds.
> 
> Split out of UserInterface on 2026-09-18, with the banners CITY OVERVIEW
> PANEL, THE LEFT PANEL, SUMMARY, OR DASHBOARD, HEADROOM, NOT SATISFACTION,
> THE SUMMARY IS A PROBLEM LIST NOW and SEATS AGAINST WHO WOULD COME exactly
> as they were, the shell's members reached through ui; five since 0.7.24,
> when the last went to the model (below). The shell owns the
> panel itself (cityPanel) and, until UX3, called refreshCityPanel() on the
> clock. Since UX3 no window draws it: what it warned of is the alert row
> (Alerts, AlertRow), UX4 takes its rows for the needs sidebar, and
> KeptCheck draws it on a bench of its own. This
> class owns what is drawn into it, and which sections the player has opened
> (panelOpen). Since 0.7.24 the panel is a drawer the header's "Needs you"
> chip opens (UserInterface, THE FRAME FOLDS AWAY) - always on NEEDS YOU
> (needsView) - and NEEDS YOU is measured in the
> model, CityNeeds - the list, its lines and SEATS AGAINST WHO WOULD COME
> moved there whole - so the Build tab and the chip read the same verdicts.

<<<<<<< HEAD
**Uses:** [CityNeeds](CityNeeds.md) (51), [Kept](Kept.md) (48), [Palette](Palette.md) (30), [CareType](CareType.md) (14), [BuildScreen](BuildScreen.md) (7), [BuildAdvice](BuildAdvice.md) (7), [ForeignAccounts](ForeignAccounts.md) (7), [PolicyScreen](PolicyScreen.md) (5), [Health](Health.md) (5), [LandManager](LandManager.md) (5), [Crime](Crime.md) (5), [UserInterface](UserInterface.md) (3), [Money](Money.md) (3), [PopulationManager](PopulationManager.md) (3), [PopulationCohorts](PopulationCohorts.md) (3), [PeopleScreen](PeopleScreen.md) (3), [Healthcare](Healthcare.md) (3), [WageBand](WageBand.md) (3), [EducationType](EducationType.md) (3), [InfrastructureManager](InfrastructureManager.md) (2), [EconomyManager](EconomyManager.md) (2), [BuildingManager](BuildingManager.md) (2), [UtilitiesHandler](UtilitiesHandler.md) (2), [LabourMarket](LabourMarket.md) (2), [Currency](Currency.md) (2), [CapitalFlows](CapitalFlows.md) (2), [Pieces](Pieces.md) (1), [FinancesScreen](FinancesScreen.md) (1), [TradeScreen](TradeScreen.md) (1), [Bank](Bank.md) (1)... and 7 more
=======
**Uses:** [CityNeeds](CityNeeds.md) (58), [Kept](Kept.md) (48), [Palette](Palette.md) (30), [BuildAdvice](BuildAdvice.md) (11), [ServicesScreen](ServicesScreen.md) (10), [CareType](CareType.md) (9), [BuildScreen](BuildScreen.md) (7), [ForeignAccounts](ForeignAccounts.md) (7), [PolicyScreen](PolicyScreen.md) (5), [Health](Health.md) (5), [LandManager](LandManager.md) (5), [Crime](Crime.md) (5), [UserInterface](UserInterface.md) (3), [Money](Money.md) (3), [PopulationManager](PopulationManager.md) (3), [PopulationCohorts](PopulationCohorts.md) (3), [Healthcare](Healthcare.md) (3), [WageBand](WageBand.md) (3), [EducationType](EducationType.md) (3), [InfrastructureManager](InfrastructureManager.md) (2), [EconomyManager](EconomyManager.md) (2), [BuildingManager](BuildingManager.md) (2), [UtilitiesHandler](UtilitiesHandler.md) (2), [LabourMarket](LabourMarket.md) (2), [Currency](Currency.md) (2), [CapitalFlows](CapitalFlows.md) (2), [Pieces](Pieces.md) (1), [FinancesScreen](FinancesScreen.md) (1), [TradeScreen](TradeScreen.md) (1), [Bank](Bank.md) (1)... and 7 more
>>>>>>> origin/main

**Used by (12):** [BankScreen](BankScreen.md), [BuildScreen](BuildScreen.md), [FinancesScreen](FinancesScreen.md), [GovernmentScreen](GovernmentScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [NeedsBar](NeedsBar.md), [NeedsBench](NeedsBench.md), [PeopleScreen](PeopleScreen.md), [ServicesScreen](ServicesScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 47 | HEADROOM, NOT SATISFACTION |
<<<<<<< HEAD
| 127 | CITY OVERVIEW PANEL |
| 139 | THE LEFT PANEL |
| 277 | SUMMARY, OR DASHBOARD |
| 448 | THE SUMMARY IS A PROBLEM LIST NOW. |
| 734 | · · what needs you |
| 772 | · · the symptoms |
| 837 | · ECONOMY |
| 868 | · BANK |
| 904 | · TRADE - the city's edge, in one line. |
| 939 | · THE TWO POCKETS, AND WHICH MONEY EACH IS IN. |
| 1044 | · TAX |
| 1066 | · LABOUR - and this is the one Jerus asked for by name. |
| 1159 | · SCHOOLS |
| 1197 | · PEOPLE |
| 1215 | · HEALTH |
| 1244 | · SAFETY (2026-09-11) |
| 1274 | · RESOURCES |
| 1305 | · LAND |
| 1344 | · SECTOR CASH |
| 1356 | · BUILDINGS, and this is where the folding pays for itself. |
| 1434 | · THE VITALS, which are never folded away. |
| 1466 | · AND WHATEVER IS ACTUALLY WRONG. |
=======
| 126 | CITY OVERVIEW PANEL |
| 138 | THE LEFT PANEL |
| 276 | SUMMARY, OR DASHBOARD |
| 447 | THE SUMMARY IS A PROBLEM LIST NOW. |
| 733 | · · what needs you |
| 771 | · · the symptoms |
| 839 | · ECONOMY |
| 870 | · BANK |
| 906 | · TRADE - the city's edge, in one line. |
| 941 | · THE TWO POCKETS, AND WHICH MONEY EACH IS IN. |
| 1046 | · TAX |
| 1068 | · LABOUR - and this is the one Jerus asked for by name. |
| 1162 | · SCHOOLS |
| 1200 | · PEOPLE |
| 1218 | · HEALTH |
| 1247 | · SAFETY (2026-09-11) |
| 1277 | · RESOURCES |
| 1309 | · LAND |
| 1348 | · SECTOR CASH |
| 1360 | · BUILDINGS, and this is where the folding pays for itself. |
| 1438 | · THE VITALS, which are never folded away. |
| 1470 | · AND WHATEVER IS ACTUALLY WRONG. |
>>>>>>> origin/main

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 163 | `SummaryScreen.PANEL_LABEL` | `Palette.TEXT_LABEL` |  |
| 164 | `SummaryScreen.PANEL_VALUE` | `Palette.TEXT_HEAD` |  |
| 165 | `SummaryScreen.PANEL_GOOD` | `Palette.GOOD` |  |
| 166 | `SummaryScreen.PANEL_WARN` | `Palette.WARN` |  |
| 167 | `SummaryScreen.PANEL_BAD` | `Palette.BAD` |  |
| 174 | `SummaryScreen.DEBT_GDP_LABEL` | `"Debt/GDP, bonds and bills"` | ECONOMY's debt to GDP, named for what it counts (0.7.129): the city's bonds and bills, DebtManager.getAllPrincipal(). |
| 431 | `SummaryScreen.PANEL_SECTIONS` | `{ "econ", "bank", "trade", "tax", "labour", "school", "people", "health", "sa...` | Every section key, so open-all does not have to be kept in step by hand. |
| 527 | `SummaryScreen.WORDS` | `new CityNeeds.Words() { @ Override public String people(double count) { retur...` | The interface's own words for a figure, which the needs are read in (CityNeeds.Words). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 161 | `final java.util.Set<String> panelOpen` | Which sections and rows the player has opened. |
| 320 | `boolean needsView` | THE CHIP OPENS ON NEEDS YOU (0.7.24, after the PC check). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
<<<<<<< HEAD
| 40 | 1522 | **type** `final class SummaryScreen` | The left panel's content: the summary and the dashboard - the vitals, the alert block, the six lines that are always worth a glance or the thirteen folded sections - and the problem list that decides what goes red, dr... |
=======
| 40 | 1529 | **type** `final class SummaryScreen` | The left panel's content: the summary and the dashboard - the vitals, the alert block, the six lines that are always worth a glance or the thirteen folded sections - and the problem list that decides what goes red, dr... |
>>>>>>> origin/main
| 45 | 1 | `SummaryScreen(UserInterface ui)` |  |

### HEADROOM, NOT SATISFACTION (lines 47-125)

| line | len | member | says |
|---:|---:|---|---|
| 65 | 12 | `HBox utilityLine(String label, CityNeeds.Served s, double consumption, double production)` | What a network serves (0.7.41; it was "% used"), in the one verdict - since UX4 its NEEDS YOU row's (power's the peak hour's; the water's was read on the power's lines). |
| 95 | 6 | `HBox roadLine()` | Roads, in NEEDS YOU's colour for them (0.7.29) - in the one verdict on what the road serves since 0.7.41. |
| 103 | 4 | `String roadColour()` | The road's verdict: since 0.7.41 the one verdict on what it serves, as every road gauge has it (it was NEEDS YOU's ROADS row's level, amber while road sites were on the way). |
| 120 | 5 | `String roadSummary()` | Roads on the city overview, in one cell: "62% served · 56% flow" (0.7.29; "162% full" until 0.7.41). |

### CITY OVERVIEW PANEL (lines 126-137)

### THE LEFT PANEL (lines 138-275)

| line | len | member | says |
|---:|---:|---|---|
| 169 | 3 | `HBox statLine(String label, String value)` |  |
| 183 | 24 | `HBox statLine(String label, String value, String tone)` | One row: what it is on the left, what it reads on the right. |
| 221 | 47 | `VBox panelSection(String key, String heading, String summary, String tone, java.util.function.Supplier<VBox> detail)` | A row that hides something, and says so. |
| 270 | 5 | `VBox panelBody(javafx.scene.Node...rows)` | A section's detail, built from rows. |

### SUMMARY, OR DASHBOARD (lines 276-446)

| line | len | member | says |
|---:|---:|---|---|
| 323 | 3 | `boolean dashboardShown()` | Whether the panel draws as Dashboard now: the stored mode, unless the chip opened it on NEEDS YOU. |
| 327 | 12 | `HBox panelModeSwitch()` |  |
| 340 | 18 | `Label panelModeChip(String text, boolean on, boolean dashboard)` |  |
| 374 | 27 | `VBox summaryRow(String heading, String value, String tone, Runnable go)` | One row of the summary: what it is, and what it reads. |
| 403 | 18 | `HBox panelFoldAll()` | Open everything, or close it. |
| 422 | 7 | `Label foldLink(String text, Runnable act)` |  |
| 437 | 9 | `Label panelNote(String text)` | A caption inside an open section - a sub-heading, or a note. |

<<<<<<< HEAD
### THE SUMMARY IS A PROBLEM LIST NOW. (lines 448-1561)

| line | len | member | says |
|---:|---:|---|---|
| 502 | 8 | **type** `record Watch(String label, String reading, int level, double near, Runnable go, String tip, int verdict)` | One thing being watched. |
| 503 | 3 | `Watch(String label, String reading, int level, double near, Runnable go)` _(in SummaryScreen.Watch)_ |  |
| 506 | 3 | `Watch(String label, String reading, int level, double near, Runnable go, String tip)` _(in SummaryScreen.Watch)_ |  |
| 512 | 6 | `void over(java.util.List<Watch> out, String label, String reading, double value, double yellow, double red, Runnable go)` | Higher is worse. |
| 520 | 6 | `void under(java.util.List<Watch> out, String label, String reading, double value, double yellow, double red, Runnable go)` | Lower is worse. |
| 542 | 10 | `java.util.List<Watch> watchAll()` | Everything with a lever, measured against its own line: CityNeeds' list (0.7.24; it was measured here), each need with the door to the screen that answers it. |
| 559 | 7 | `Runnable financesDoor(CityNeeds.Kind kind)` | Where a Finances row goes (0.7.32, the Finances spec's D17), through FinancesScreen.open() so it lands where it says rather than on the last page the tab had open (its B8): TREASURY on the hub, FALLS DUE on the hub's ... |
| 573 | 47 | `Runnable goTo(CityNeeds.Go go)` | Where a need's row goes: the Build category that answers it, the land office, the builders' books, Finances, the bank, or the Policy page of the promise, the wage floor or the taxes - the doors watchAll() opened befor... |
| 629 | 95 | `java.util.List<Watch> citySymptoms()` | The readings with no dial of their own. |
| 725 | 3 | `void panelSummaryRows(VBox body)` |  |
| 729 | 55 | `private void summaryRows(VBox body)` |  |
| 786 | 18 | `VBox panelHeading(String text)` | A rule and a caption, dividing the panel's two halves. |
| 813 | 3 | `void panelDashboardSections(VBox body)` | The thirteen sections, folded the way the player left them. |
| 817 | 575 | `private void dashboardSections(VBox body)` |  |
| 1398 | 4 | `void refreshCityPanel()` | The city panel, drawn kept (UP2): the nodes the last draw made, this month's figures set on them (ui.cityPool). |
| 1403 | 128 | `private void drawCityPanel()` |  |
| 1544 | 12 | `HBox careLine(String label, CareType care, double needed, double[] staffing)` | One coverage row: the percentage, and the two numbers behind it. |
| 1558 | 3 | `String shorten(String name)` | Keeps building names inside the panel's fixed-width column. |
=======
### THE SUMMARY IS A PROBLEM LIST NOW. (lines 447-1568)

| line | len | member | says |
|---:|---:|---|---|
| 501 | 8 | **type** `record Watch(String label, String reading, int level, double near, Runnable go, String tip, int verdict)` | One thing being watched. |
| 502 | 3 | `Watch(String label, String reading, int level, double near, Runnable go)` _(in SummaryScreen.Watch)_ |  |
| 505 | 3 | `Watch(String label, String reading, int level, double near, Runnable go, String tip)` _(in SummaryScreen.Watch)_ |  |
| 511 | 6 | `void over(java.util.List<Watch> out, String label, String reading, double value, double yellow, double red, Runnable go)` | Higher is worse. |
| 519 | 6 | `void under(java.util.List<Watch> out, String label, String reading, double value, double yellow, double red, Runnable go)` | Lower is worse. |
| 541 | 10 | `java.util.List<Watch> watchAll()` | Everything with a lever, measured against its own line: CityNeeds' list (0.7.24; it was measured here), each need with the door to the screen that answers it. |
| 558 | 7 | `Runnable financesDoor(CityNeeds.Kind kind)` | Where a Finances row goes (0.7.32, the Finances spec's D17), through FinancesScreen.open() so it lands where it says rather than on the last page the tab had open (its B8): TREASURY on the hub, FALLS DUE on the hub's ... |
| 572 | 50 | `Runnable goTo(CityNeeds.Go go)` | Where a need's row goes: the Build category that answers it, the land office, the builders' books, Finances, the bank, or the Policy page of the promise, the wage floor or the taxes - the doors watchAll() opened befor... |
| 631 | 92 | `java.util.List<Watch> citySymptoms()` | The readings with no dial of their own. |
| 724 | 3 | `void panelSummaryRows(VBox body)` |  |
| 728 | 55 | `private void summaryRows(VBox body)` |  |
| 785 | 18 | `VBox panelHeading(String text)` | A rule and a caption, dividing the panel's two halves. |
| 812 | 3 | `void panelDashboardSections(VBox body)` | The thirteen sections, folded the way the player left them. |
| 816 | 580 | `private void dashboardSections(VBox body)` |  |
| 1402 | 4 | `void refreshCityPanel()` | The city panel, drawn kept (UP2): the nodes the last draw made, this month's figures set on them (ui.cityPool). |
| 1407 | 130 | `private void drawCityPanel()` |  |
| 1552 | 11 | `HBox careLine(String label, CareType care, double needed, double[] staffing, List<CityNeeds.Need> rows)` | One coverage row: the percentage, and the two numbers behind it. |
| 1565 | 3 | `String shorten(String name)` | Keeps building names inside the panel's fixed-width column. |
>>>>>>> origin/main

