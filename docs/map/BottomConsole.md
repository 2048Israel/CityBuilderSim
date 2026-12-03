# BottomConsole.java - 386 lines · 23 methods · 10 constants · interface

`ham/citybuildersim/ui/BottomConsole.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The map's crowned bottom console (UX14): two independent wings and one fold handle.
> WHY. Building and the city's paper were journeys through a page. These are second doors to the same tiles,
> orders of one, borrowing ticket and finance forms; the clock and Treasury already stand in the top strip.

**Uses:** [Kept](Kept.md) (40), [Palette](Palette.md) (24), [BuildAdvice](BuildAdvice.md) (14), [Money](Money.md) (12), [Frame](Frame.md) (7), [BuildTiles](BuildTiles.md) (4), [Debt](Debt.md) (4), [MapBuildings](MapBuildings.md) (4), [CityNeeds](CityNeeds.md) (3), [BuildScreen](BuildScreen.md) (3), [CityCalendar](CityCalendar.md) (3), [BookDesk](BookDesk.md) (3), [UserInterface](UserInterface.md) (2), [CapChips](CapChips.md) (2), [Game](Game.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [FinancesScreen](FinancesScreen.md) (2), [FinanceFigures](FinanceFigures.md) (2), [SummaryScreen](SummaryScreen.md) (1), [BuildCard](BuildCard.md) (1), [BuildingType](BuildingType.md) (1), [FinanceSheets](FinanceSheets.md) (1), [InflationLinkedBond](InflationLinkedBond.md) (1)

**Used by (2):** [ConsoleBench](ConsoleBench.md), [Frame](Frame.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `BottomConsole.CROWN` | `110, END = 82, SHARE =.60, KNOB = 38` | The shell's crown and ends, and its share of the window (Jerus's confirmed mock-03). |
| 30 | `BottomConsole.SIDE` | `16, ABOVE = 12` | Space beside the panel and zoom, and between the shell and a card. |
| 32 | `BottomConsole.CARD_HEIGHT` | `474` | Cards take their content's height, up to this much, leaving the map around a short list. |
| 34 | `BottomConsole.FIGURE_WIDTH` | `72` | A quick-build tile or plain figure takes this much wing width before another is shown. |
| 36 | `BottomConsole.GAUGE_WIDTH` | `100` | A gauge takes this much wing width before another is shown. |
| 38 | `BottomConsole.BUYBACK_MIN_WIDTH` | `240` | The buyback door appears when the money wing has this much width. |
| 40 | `BottomConsole.ROLLOVER_MIN_WIDTH` | `350` | The rollover door appears when the money wing has this much width. |
| 42 | `BottomConsole.INFLATION_SPAN` | `.10` | The inflation gauge spans this many rate points on either side of the player's target. |
| 44 | `BottomConsole.UNEMPLOYMENT_MAX` | `.30` | The unemployment gauge reaches its full arc at this share of the labour force. |
| 46 | `BottomConsole.RATE_MAX` | `.15` | The borrowing and policy-rate gauges reach their full arcs at this yearly rate. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 47 | `private final UserInterface ui` |  |
| 48 | `private final Frame frame` |  |
| 49 | `final Pane box` |  |
| 50 | `final Pane shell` |  |
| 51 | `private final SVGPath outline` |  |
| 52 | `final HBox wings` |  |
| 53 | `final Label knob` |  |
| 54 | `final VBox card` |  |
| 55 | `final ScrollPane scroll` |  |
| 56 | `final Kept.Pool pool` |  |
| 57 | `final CapChips rollover` |  |
| 58 | `boolean folded` |  |
| 59 | `private boolean on, panel` |  |
| 60 | `private double available, lastWidth` |  |
| 61 | `private String surface` |  |
| 62 | `private List<CityNeeds.Need> needs` |  |
| 63 | `private List<BuildAdvice.Suggestion> advice` |  |
| 64 | `private boolean buildsRead` |  |
| 65 | `private final Map<String, BuildTiles.Page> tiles` |  |
| 378 | `private final Arc track` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 26 | 361 | **type** `final class BottomConsole` | The map's crowned bottom console (UX14): two independent wings and one fold handle. |
| 67 | 39 | `BottomConsole(UserInterface ui, Frame frame)` |  |
| 108 | 9 | `void place(boolean shown, boolean inPanel)` | With the frame, on the plain ground or beside the panel; never over a wide page or a film. |
| 118 | 28 | `private void lay()` |  |
| 147 | 1 | `void fold()` |  |
| 148 | 1 | `boolean escape()` |  |
| 149 | 1 | `boolean showingCard()` |  |
| 152 | 6 | `void forget(boolean keep)` | A new city forgets purchases and the old city's form; a replay redraw keeps the chosen surface. |
| 159 | 15 | `void open(String next)` |  |
| 175 | 4 | `void buyback(Debt debt)` |  |
| 180 | 16 | `void draw()` |  |
| 197 | 26 | `private VBox wing(boolean left)` |  |
| 224 | 1 | `static String title(ConsoleWing wing)` |  |
| 226 | 8 | `private void readBuilds()` |  |
| 235 | 27 | `private HBox quick()` |  |
| 263 | 19 | `private HBox figures(boolean left, boolean gauges)` |  |
| 283 | 1 | **type** `record Reading(String label, double raw, String value, String note, double low, double high)` |  |
| 286 | 13 | `static Reading reading(Game g, ConsoleFigure key, Debt due)` | Only public model readings: the ratio is Game's getter, with the same annual output as the strip. |
| 300 | 15 | `private void drawCard()` |  |
| 316 | 17 | `private void debt(VBox content)` |  |
| 334 | 14 | `private void settings(VBox content, boolean left)` |  |
| 349 | 19 | `private FlowPane lensButtons(boolean all)` |  |
| 369 | 6 | `static Label door(String text, String tip, Runnable run)` |  |
| 377 | 9 | **type** `static final class Gauge extends Region` | A semicircle picture: its two arcs are made once, its readings set by the kept draw. |
| 379 | 5 | `Gauge()` _(in BottomConsole.Gauge)_ |  |
| 384 | 1 | `void set(double raw, double low, double high)` _(in BottomConsole.Gauge)_ |  |

