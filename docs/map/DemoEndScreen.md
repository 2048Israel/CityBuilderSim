# DemoEndScreen.java - 137 lines · 7 methods · 3 constants · interface

`ham/citybuildersim/ui/DemoEndScreen.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The demo's closing screen (CAP1): what the demo build shows when its clock reaches January 1950, and
> again at each press of play there. The city's fifty years, the save carrying over to the full game,
> and the store page; then back to the city, every screen and the history open, the months stopped.
> Every word is DemoCap's; this draws them.
> 
> WHY. Jerus, 2026-12-11: the free demo stops at 1950 once Early Access is out. A clock that stops with
> one line under it would read as a bug; this says why, and where the city goes on.
> 
> A GAME MENU (UserInterface.GAME_MENUS): drawn in the middle column over a city, the clock idle while it
> is up, Esc to the main menu as every other. "Read the city" goes back to the screen it covered.

**Uses:** [Kept](Kept.md) (9), [DemoCap](DemoCap.md) (9), [Palette](Palette.md) (7), [UserInterface](UserInterface.md) (3), [FeedbackScreen](FeedbackScreen.md) (3), [Money](Money.md) (2), [LaunchNoteScreen](LaunchNoteScreen.md) (1), [GameLog](GameLog.md) (1)

**Used by (2):** [LaunchNoteBench](LaunchNoteBench.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 31 | `DemoEndScreen.SCREEN` | `"showDemoEnd"` | This screen's name for clearMenu(), isGameMenu() and coldMenu(). |
| 34 | `DemoEndScreen.WORDS` | `LaunchNoteScreen.WORDS` | How wide the words run, LaunchNoteScreen's measure: a line in one look at 1536 wide and at 1920. |
| 37 | `DemoEndScreen.opened` | `new CopyOnWriteArrayList<>()` | Every address the store button was asked to open this run, the player's or not: DemoCapCheck reads it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `private final UserInterface ui` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 28 | 110 | **type** `final class DemoEndScreen` | The demo's closing screen (CAP1): what the demo build shows when its clock reaches January 1950, and again at each press of play there. |
| 41 | 3 | `DemoEndScreen(UserInterface ui)` |  |
| 46 | 33 | `void show()` | The closing screen drawn: heading, the city's fifty years, the table, the store's line, then Save, the store and back to the city. |
| 81 | 19 | `private GridPane table(int month)` | The city's fifty years: a row a figure, its founding's and its now (DemoCap.fiftyYears). |
| 101 | 3 | `private static String figure(DemoCap.Row row, double v)` |  |
| 105 | 9 | `private static Label cell(String text, boolean head, boolean right)` |  |
| 115 | 8 | `private static Label paragraph(String p)` |  |
| 128 | 9 | `static void open(UserInterface ui, String address)` | The store page asked for: noted, and opened in the player's browser only in a player's game (DemoCap.isPlayersGame, CityBuilderSim.main's alone), so no harness or bench opens a browser. |

