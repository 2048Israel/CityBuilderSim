# SummaryScreen.java - 1,561 lines · 33 methods · 8 constants · interface

`ham/citybuildersim/ui/SummaryScreen.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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

**Uses:** [CityNeeds](CityNeeds.md) (51), [Kept](Kept.md) (48), [Palette](Palette.md) (30), [CareType](CareType.md) (14), [BuildScreen](BuildScreen.md) (7), [BuildAdvice](BuildAdvice.md) (7), [ForeignAccounts](ForeignAccounts.md) (7), [PolicyScreen](PolicyScreen.md) (5), [Health](Health.md) (5), [LandManager](LandManager.md) (5), [Crime](Crime.md) (5), [UserInterface](UserInterface.md) (3), [Money](Money.md) (3), [PopulationManager](PopulationManager.md) (3), [PopulationCohorts](PopulationCohorts.md) (3), [PeopleScreen](PeopleScreen.md) (3), [Healthcare](Healthcare.md) (3), [WageBand](WageBand.md) (3), [EducationType](EducationType.md) (3), [InfrastructureManager](InfrastructureManager.md) (2), [EconomyManager](EconomyManager.md) (2), [BuildingManager](BuildingManager.md) (2), [UtilitiesHandler](UtilitiesHandler.md) (2), [LabourMarket](LabourMarket.md) (2), [Currency](Currency.md) (2), [CapitalFlows](CapitalFlows.md) (2), [Pieces](Pieces.md) (1), [FinancesScreen](FinancesScreen.md) (1), [TradeScreen](TradeScreen.md) (1), [Bank](Bank.md) (1)... and 7 more

**Used by (10):** [BankScreen](BankScreen.md), [BuildScreen](BuildScreen.md), [FinancesScreen](FinancesScreen.md), [GovernmentScreen](GovernmentScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [PeopleScreen](PeopleScreen.md), [ServicesScreen](ServicesScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 47 | HEADROOM, NOT SATISFACTION |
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

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 164 | `SummaryScreen.PANEL_LABEL` | `Palette.TEXT_LABEL` |  |
| 165 | `SummaryScreen.PANEL_VALUE` | `Palette.TEXT_HEAD` |  |
| 166 | `SummaryScreen.PANEL_GOOD` | `Palette.GOOD` |  |
| 167 | `SummaryScreen.PANEL_WARN` | `Palette.WARN` |  |
| 168 | `SummaryScreen.PANEL_BAD` | `Palette.BAD` |  |
| 175 | `SummaryScreen.DEBT_GDP_LABEL` | `"Debt/GDP, bonds and bills"` | ECONOMY's debt to GDP, named for what it counts (0.7.129): the city's bonds and bills, DebtManager.getAllPrincipal(). |
| 432 | `SummaryScreen.PANEL_SECTIONS` | `{ "econ", "bank", "trade", "tax", "labour", "school", "people", "health", "sa...` | Every section key, so open-all does not have to be kept in step by hand. |
| 528 | `SummaryScreen.WORDS` | `new CityNeeds.Words() { @ Override public String people(double count) { retur...` | The interface's own words for a figure, which the needs are read in (CityNeeds.Words). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 162 | `final java.util.Set<String> panelOpen` | Which sections and rows the player has opened. |
| 321 | `boolean needsView` | THE CHIP OPENS ON NEEDS YOU (0.7.24, after the PC check). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 40 | 1522 | **type** `final class SummaryScreen` | The left panel's content: the summary and the dashboard - the vitals, the alert block, the six lines that are always worth a glance or the thirteen folded sections - and the problem list that decides what goes red, dr... |
| 45 | 1 | `SummaryScreen(UserInterface ui)` |  |

### HEADROOM, NOT SATISFACTION (lines 47-126)

| line | len | member | says |
|---:|---:|---|---|
| 65 | 13 | `HBox utilityLine(String label, double served, double consumption, double production)` | What a network serves (0.7.41; it was "% used"), in the one verdict: amber from a third in hand, red once it serves no more than it is asked. |
| 96 | 6 | `HBox roadLine()` | Roads, in NEEDS YOU's colour for them (0.7.29) - in the one verdict on what the road serves since 0.7.41. |
| 104 | 4 | `String roadColour()` | The road's verdict: since 0.7.41 the one verdict on what it serves, as every road gauge has it (it was NEEDS YOU's ROADS row's level, amber while road sites were on the way). |
| 121 | 5 | `String roadSummary()` | Roads on the city overview, in one cell: "62% served · 56% flow" (0.7.29; "162% full" until 0.7.41). |

### CITY OVERVIEW PANEL (lines 127-138)

### THE LEFT PANEL (lines 139-276)

| line | len | member | says |
|---:|---:|---|---|
| 170 | 3 | `HBox statLine(String label, String value)` |  |
| 184 | 24 | `HBox statLine(String label, String value, String tone)` | One row: what it is on the left, what it reads on the right. |
| 222 | 47 | `VBox panelSection(String key, String heading, String summary, String tone, java.util.function.Supplier<VBox> detail)` | A row that hides something, and says so. |
| 271 | 5 | `VBox panelBody(javafx.scene.Node...rows)` | A section's detail, built from rows. |

### SUMMARY, OR DASHBOARD (lines 277-447)

| line | len | member | says |
|---:|---:|---|---|
| 324 | 3 | `boolean dashboardShown()` | Whether the panel draws as Dashboard now: the stored mode, unless the chip opened it on NEEDS YOU. |
| 328 | 12 | `HBox panelModeSwitch()` |  |
| 341 | 18 | `Label panelModeChip(String text, boolean on, boolean dashboard)` |  |
| 375 | 27 | `VBox summaryRow(String heading, String value, String tone, Runnable go)` | One row of the summary: what it is, and what it reads. |
| 404 | 18 | `HBox panelFoldAll()` | Open everything, or close it. |
| 423 | 7 | `Label foldLink(String text, Runnable act)` |  |
| 438 | 9 | `Label panelNote(String text)` | A caption inside an open section - a sub-heading, or a note. |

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

