# DemoCap.java - 152 lines · 16 methods · 5 constants · model

`ham/citybuildersim/DemoCap.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The demo's cap: in the demo build the clock stops at January 1950, fifty years after every city's
> founding, and the closing screen says so; the paid build has no cap. No JavaFX: ui.DemoEndScreen draws
> the closing screen and writes none of its words, and Game.ourMonth and the window's clock ask stops().
> 
> WHY THIS EXISTS. Jerus, 2026-12-11, from the desk chat: Early Access launches in late January 2027,
> "yes i think late january and then cap the demo", the cap year 1950 his own suggestion. Until then the
> free demo was the whole game, and the launch note (LN2) already told players it would stop at 1950.
> 
> THE SWITCH IS IN THE BUILD. The game checks no Steam licence, so the cap cannot ask Steam whether the
> player bought it. The demo build carries a marker inside its jar (MARKER_PATH), which only
> "Build EXE.bat demo" puts there (docs/steam/demo.md); the paid build, every Maven build and every
> harness's classpath have none. ★ Inside the jar and not a -D line in the exe's .cfg beside it: a line
> of text a player can open is one deletion from the full game. CityBuilderSim.main reads it, and
> nothing else does: no harness, bench, LongPlaytest or the 80 runs as the demo unless it sets the
> switch itself (demoBuild(boolean), package-private, DemoCapCheck's alone).
> 
> NOTHING SAVED. The cap is the build's, never the city's: a city saved at the cap in the demo loads in
> the paid build and plays on, and the two share the exe's name and %APPDATA%\CityBuilderSim.

**Uses:** [CityCalendar](CityCalendar.md) (9), [GameVersion](GameVersion.md) (2), [HistorySave](HistorySave.md) (2)

**Used by (5):** [CityBuilderSim](CityBuilderSim.md), [DemoCapCheck](DemoCapCheck.md), [DemoEndScreen](DemoEndScreen.md), [Game](Game.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 86 | · the words, the closing screen's and the clock's |
| 119 | · the city's fifty years, the closing screen's table |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `DemoCap.CAP_YEAR` | `1950` | The year the demo's clock stops in (Jerus, 2026-12-11): every city starts in January 1900, so fifty years. |
| 33 | `DemoCap.CAP_MONTH` | `(CAP_YEAR - CityCalendar.EPOCH_YEAR) * 12 + 1` | The month the demo's clock stops at: the game's month index of January CAP_YEAR (601), the first month it never plays. |
| 36 | `DemoCap.STEAM_APP` | `5571850` | The full game's Steam app (Jerus, 2026-11-05). |
| 39 | `DemoCap.STORE_ADDRESS` | `"https://store.steampowered.com/app/" + STEAM_APP` | The full game's store page, which the closing screen opens; no harness opens it (DemoEndScreen.open). |
| 42 | `DemoCap.MARKER_PATH` | `"ham/citybuildersim/demo-build"` | The marker the demo build's jar carries, a resource path; "Build EXE.bat demo" adds it, and nothing else in the tree names a file there. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `private static volatile boolean demoBuild` | Whether this JVM runs as the demo build: set by CityBuilderSim.main from its jar, or by DemoCapCheck. |
| 48 | `private static volatile boolean playersGame` | Whether this is a player's game: CityBuilderSim.main's alone, so only a player's window opens the store. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 25 | 128 | **type** `public final class DemoCap` | The demo's cap: in the demo build the clock stops at January 1950, fifty years after every city's founding, and the closing screen says so; the paid build has no cap. |
| 27 | 1 | `private DemoCap()` |  |
| 51 | 4 | `static void playersGame()` | A player's game: marked so, and the demo build if its jar carries the marker. |
| 57 | 3 | `static void asPlayersGame(boolean on)` | The player's-game flag alone, set and cleared by a harness; package-private, DemoCapCheck's alone (its browser counted, never a real one). |
| 62 | 3 | `public static boolean isPlayersGame()` | Whether this JVM is a player's game. |
| 67 | 3 | `static boolean marked(ClassLoader loader)` | Whether the jar (or folder) this loader reads carries the demo's marker. |
| 72 | 3 | `static void demoBuild(boolean on)` | The switch set by a harness; package-private, DemoCapCheck's alone. |
| 77 | 3 | `public static boolean isDemoBuild()` | Whether this JVM runs as the demo build. |
| 82 | 3 | `public static boolean stops(int month)` | Whether the clock stops at this month: the demo build, and the month at the cap or past it (a city an older demo played on). |

### the words, the closing screen's and the clock's (lines 86-118)

| line | len | member | says |
|---:|---:|---|---|
| 89 | 3 | `public static String clockWords()` | The line under the clock while it is held at the cap, and the play button's tip there. |
| 94 | 3 | `public static String title()` | The closing screen's heading. |
| 103 | 10 | `public static List<String> paragraphs(String city, int month)` | The closing screen's paragraphs, in order: the city's fifty years and the demo stopping, the save carrying over to the full game (LaunchNote's words), and what stays open. |
| 115 | 3 | `public static String storeLine()` | The store's line under the paragraphs: where the button goes, in words. |

### the city's fifty years, the closing screen's table (lines 119-152)

| line | len | member | says |
|---:|---:|---|---|
| 122 | 1 | **type** `public record Row(String what, double then, double now, boolean money)` | One row of the table: what it is, at the founding and now, and whether it is money (thousands, the model's unit) or people. |
| 125 | 9 | `public static List<Row> fiftyYears(HistorySave h)` | The table's rows, from the city's history: its first entry and its last. |
| 136 | 3 | `public static List<String> columns(int month)` | The table's columns' heads: the founding's date and the city's own (the cap's, unless an older demo played past it). |
| 140 | 7 | `private static void add(List<Row> out, HistorySave h, String series, String what, boolean money)` |  |
| 149 | 3 | `public static void main(String[] args)` | For "Build EXE.bat": prints "demo" when the jar it runs from carries the marker, else "full". |

