# BottomConsole.java - 372 lines · 23 methods · 3 constants · interface

`ham/citybuildersim/ui/BottomConsole.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> The map's crowned bottom console (UX14): two independent wings and one fold handle.
> WHY. Building and the city's paper were journeys through a page. These are second doors to the same tiles,
> orders of one, borrowing ticket and finance forms; the clock and Treasury already stand in the top strip.

**Uses:** [Kept](Kept.md) (40), [Palette](Palette.md) (24), [BuildAdvice](BuildAdvice.md) (14), [Money](Money.md) (12), [Frame](Frame.md) (7), [BuildTiles](BuildTiles.md) (4), [Debt](Debt.md) (4), [MapBuildings](MapBuildings.md) (4), [CityNeeds](CityNeeds.md) (3), [CityCalendar](CityCalendar.md) (3), [BookDesk](BookDesk.md) (3), [UserInterface](UserInterface.md) (2), [CapChips](CapChips.md) (2), [Game](Game.md) (2), [BuildScreen](BuildScreen.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [FinancesScreen](FinancesScreen.md) (2), [FinanceFigures](FinanceFigures.md) (2), [SummaryScreen](SummaryScreen.md) (1), [BuildCard](BuildCard.md) (1), [BuildingType](BuildingType.md) (1), [FinanceSheets](FinanceSheets.md) (1), [InflationLinkedBond](InflationLinkedBond.md) (1)

**Used by (2):** [ConsoleBench](ConsoleBench.md), [Frame](Frame.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 27 | `BottomConsole.CROWN` | `110, END = 82, SHARE =.60, KNOB = 38` | The shell's crown and ends, and its share of the window (Jerus's confirmed mock-03). |
| 29 | `BottomConsole.SIDE` | `16, ABOVE = 12` | Space beside the panel and zoom, and between the shell and a card. |
| 31 | `BottomConsole.CARD_HEIGHT` | `474` | Cards take their content's height, up to this much, leaving the map around a short list. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 32 | `private final UserInterface ui` |  |
| 33 | `private final Frame frame` |  |
| 34 | `final Pane box` |  |
| 35 | `final Pane shell` |  |
| 36 | `private final SVGPath outline` |  |
| 37 | `final HBox wings` |  |
| 38 | `final Label knob` |  |
| 39 | `final VBox card` |  |
| 40 | `final ScrollPane scroll` |  |
| 41 | `final Kept.Pool pool` |  |
| 42 | `final CapChips rollover` |  |
| 43 | `boolean folded` |  |
| 44 | `private boolean on, panel` |  |
| 45 | `private double available, lastWidth` |  |
| 46 | `private String surface` |  |
| 47 | `private List<CityNeeds.Need> needs` |  |
| 48 | `private List<BuildAdvice.Suggestion> advice` |  |
| 49 | `private boolean buildsRead` |  |
| 50 | `private final Map<String, BuildTiles.Page> tiles` |  |
| 364 | `private final Arc track` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 25 | 348 | **type** `final class BottomConsole` | The map's crowned bottom console (UX14): two independent wings and one fold handle. |
| 52 | 39 | `BottomConsole(UserInterface ui, Frame frame)` |  |
| 93 | 9 | `void place(boolean shown, boolean inPanel)` | With the frame, on the plain ground or beside the panel; never over a wide page or a film. |
| 103 | 28 | `private void lay()` |  |
| 132 | 1 | `void fold()` |  |
| 133 | 1 | `boolean escape()` |  |
| 134 | 1 | `boolean showingCard()` |  |
| 137 | 6 | `void forget(boolean keep)` | A new city forgets purchases and the old city's form; a replay redraw keeps the chosen surface. |
| 144 | 15 | `void open(String next)` |  |
| 160 | 4 | `void buyback(Debt debt)` |  |
| 165 | 16 | `void draw()` |  |
| 182 | 26 | `private VBox wing(boolean left)` |  |
| 209 | 1 | `static String title(ConsoleWing wing)` |  |
| 211 | 8 | `private void readBuilds()` |  |
| 220 | 27 | `private HBox quick()` |  |
| 248 | 19 | `private HBox figures(boolean left, boolean gauges)` |  |
| 268 | 1 | **type** `record Reading(String label, double raw, String value, String note, double low, double high)` |  |
| 271 | 13 | `static Reading reading(Game g, ConsoleFigure key, Debt due)` | Only public model readings: the ratio is Game's getter, with the same annual output as the strip. |
| 285 | 15 | `private void drawCard()` |  |
| 301 | 17 | `private void debt(VBox content)` |  |
| 319 | 14 | `private void settings(VBox content, boolean left)` |  |
| 334 | 19 | `private FlowPane lensButtons(boolean all)` |  |
| 354 | 7 | `static Label door(String text, String tip, Runnable run)` |  |
| 363 | 9 | **type** `static final class Gauge extends Region` | A semicircle picture: its two arcs are made once, its readings set by the kept draw. |
| 365 | 5 | `Gauge()` _(in BottomConsole.Gauge)_ |  |
| 370 | 1 | `void set(double raw, double low, double high)` _(in BottomConsole.Gauge)_ |  |

