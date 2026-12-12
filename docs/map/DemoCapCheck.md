# DemoCapCheck.java - 318 lines · 7 methods · 5 constants · harnesses

`ham/citybuildersim/DemoCapCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> CAP1's harness: the demo build's clock stops at January 1950, in the real window on a played city
> on scratch, and the paid build plays on, a save made at the cap included.
> 
> What it has to prove:
>   1. The switch is the build's: off in every JVM that does not set it (this one's classpath has no
>      marker, and the paid build's resources none); read from the jar's marker; only CityBuilderSim.main
>      reads it and only this harness sets it; "Build EXE.bat demo" alone puts the marker in, and both
>      builds have DemoCap's main say which they are. The cap is January 1950, fifty years after the
>      founding; stops() holds only in the demo build, at the cap and past it. The store address is the
>      full game's app, and docs/steam/demo.md gives the steps.
>   2. In the demo build the window's own clock, run by its play button at the top speed, stops at
>      January 1950 with the closing screen up: the city's fifty years, the save carrying over, the
>      store's line, and the line under the clock, none cut short.
>   3. The closing screen fits at 1536 x 864 and 1920 x 1080.
>   4. No month past the cap: play there brings the closing screen back and no month; Game's own month
>      and a skip are refused too.
>   5. The store button notes the store's address and opens no browser outside a player's game.
>   6. Every screen stays open to read: back to the city, the History tab, still January 1950; Save this
>      city opens the save menu and writes nothing.
>   7. A save made at the cap: in the demo build it loads at the cap and stays there; in the paid build it
>      loads and plays on past 1950, into 1951.
>   8. A new city in the demo build is founded and its clock runs, under the same cap.
> 
> Saves on scratch only (GameFiles.scratch, slot 10): never slots 1-9, never a player's saves. No
> browser is opened and nothing posts anywhere.

**Uses:** [DemoCap](DemoCap.md) (53), [CityCalendar](CityCalendar.md) (14), [Game](Game.md) (10), [LaunchNoteBench](LaunchNoteBench.md) (9), [GameFiles](GameFiles.md) (3), [GamePrefs](GamePrefs.md) (2), [LongPlaytest](LongPlaytest.md) (1), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 81 | · 1 |
| 163 | · 2 to 8 |
| 295 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `DemoCapCheck.out` | `System.out` |  |
| 50 | `DemoCapCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows the closing screen must fit (LaunchNoteCheck's). |
| 53 | `DemoCapCheck.LEAD` | `12` | How many months before the cap the played city is handed to the window's clock. |
| 56 | `DemoCapCheck.SLOT` | `10` | The scratch slot the cap's save goes to: the harnesses' slot, never one of 1-9. |
| 59 | `DemoCapCheck.CLOCK_MS` | `180_000` | How long the window's clock may take to reach the cap from the played city (ms): twelve months at the top rung. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 43 | 276 | **type** `public class DemoCapCheck` | CAP1's harness: the demo build's clock stops at January 1950, in the real window on a played city on scratch, and the paid build plays on, a save made at the cap included. |
| 61 | 19 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 81-162)

| line | len | member | says |
|---:|---:|---|---|
| 83 | 79 | `static void theSwitch() throws Exception` |  |

### 2 to 8 (lines 163-294)

| line | len | member | says |
|---:|---:|---|---|
| 165 | 129 | `static void inTheWindow() throws Exception` |  |

### the machinery (lines 295-318)

| line | len | member | says |
|---:|---:|---|---|
| 298 | 7 | `static String mainSays()` | What DemoCap's main prints, as Build EXE.bat reads it. |
| 306 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 312 | 1 | `static void check(String label, boolean ok)` |  |
| 314 | 4 | `static void check(String label, boolean ok, String detail)` |  |

