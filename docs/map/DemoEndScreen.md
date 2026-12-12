# DemoEndScreen.java - 145 lines · 7 methods · 3 constants · interface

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

**Uses:** [Kept](Kept.md) (9), [DemoCap](DemoCap.md) (9), [Palette](Palette.md) (7), [UserInterface](UserInterface.md) (4), [FeedbackScreen](FeedbackScreen.md) (3), [Money](Money.md) (2), [LaunchNoteScreen](LaunchNoteScreen.md) (1), [GameLog](GameLog.md) (1)

**Used by (2):** [LaunchNoteBench](LaunchNoteBench.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `DemoEndScreen.SCREEN` | `"showDemoEnd"` | This screen's name for clearMenu(), isGameMenu() and coldMenu(). |
| 35 | `DemoEndScreen.WORDS` | `LaunchNoteScreen.WORDS` | How wide the words run, LaunchNoteScreen's measure: a line in one look at 1536 wide and at 1920. |
| 38 | `DemoEndScreen.opened` | `new CopyOnWriteArrayList<>()` | Every address the store button was asked to open this run, the player's or not: DemoCapCheck reads it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `static volatile BiConsumer<UserInterface, String> browser` | The one door to the player's browser, HostServices.showDocument: open() goes through it and nothing else does. |
| 47 | `private final UserInterface ui` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 29 | 117 | **type** `final class DemoEndScreen` | The demo's closing screen (CAP1): what the demo build shows when its clock reaches January 1950, and again at each press of play there. |
| 49 | 3 | `DemoEndScreen(UserInterface ui)` |  |
| 54 | 33 | `void show()` | The closing screen drawn: heading, the city's fifty years, the table, the store's line, then Save, the store and back to the city. |
| 89 | 19 | `private GridPane table(int month)` | The city's fifty years: a row a figure, its founding's and its now (DemoCap.fiftyYears). |
| 109 | 3 | `private static String figure(DemoCap.Row row, double v)` |  |
| 113 | 9 | `private static Label cell(String text, boolean head, boolean right)` |  |
| 123 | 8 | `private static Label paragraph(String p)` |  |
| 136 | 9 | `static void open(UserInterface ui, String address)` | The store page asked for: noted, and handed to the browser only in a player's game (DemoCap.isPlayersGame, CityBuilderSim.main's alone), so no harness or bench opens a browser. |

