# FirstGoalCheck.java - 257 lines · 12 methods · 1 constants · harnesses

`ham/citybuildersim/FirstGoalCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The city's first goal held to what it promises (FG1, Jerus 2026-12-11: "next to pass: <real city region> at N people",
> one step up the Rankings at a time): FirstGoal, on the real world file and on doctored copies of it. Pure - no window,
> no city: the card that draws it and the tour's last stop are NeedsBarCheck's section 10, in the real window.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. THE LADDER IS THE FILE'S: every city region with a people figure, and only those, smallest first, a tie by name;
>      each rung's figure the very object WorldMeasures.Place.figure(MEASURE) returns - read through the getters, never
>      a copy - held for the file, so asked again it is the same list and no redraw sorts it (REV-FG1); and, as a data
>      guard on today's file, the regions the file counts.
> 
>   2. A CITY BETWEEN TWO REGIONS (a fixture: one person past the lower of two neighbouring rungs) names the upper by
>      name and figure: "Next to pass: <region> at <people> people.", the regions passed counted, the people to go one
>      past the figure, the bar between empty and full. A founded city of no one names the smallest region.
> 
>   3. IT MOVES ON WHEN THE CITY PASSES IT: at the region's figure, a tie on the board, it still names it; one person past,
>      the next one up. Walked up the whole ladder, every rung is named in its turn and the count only rises.
> 
>   4. PAST THE TOP NOTHING IS WRONG: no region to pass, every one counted passed, nothing to go, the bar full, the words
>      naming the largest region and no "null" or "NaN" in any of them, and no tour line. A file with no region's people
>      at all gives an empty ladder and words that say so, not an exception.
> 
>   5. IT READS THE FILE IT IS GIVEN: a doctored copy with one region's people changed moves the goal to it; one with a
>      region's people taken out drops it from the ladder (absent, never 0); the held ladder follows the file given.

**Uses:** [FirstGoal](FirstGoal.md) (93), [WorldMeasures](WorldMeasures.md) (17), [WorldDataCheck](WorldDataCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 80 | · 1. the ladder |
| 113 | · 2. between two regions |
| 150 | · 3. moving on |
| 181 | · 4. past the top |
| 205 | · 5. the file it is given |
| 232 | · the doctored copies |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `FirstGoalCheck.out` | `System.out` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 41 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 39 | 219 | **type** `public class FirstGoalCheck` | The city's first goal held to what it promises (FG1, Jerus 2026-12-11: "next to pass: <real city region> at N people", one step up the Rankings at a time): FirstGoal, on the real world file and on doctored copies of it. |
| 44 | 1 | `static void check(String label, boolean ok)` |  |
| 46 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 52 | 8 | `static boolean unmodifiable(List<FirstGoal.Rung> l)` | Whether a list refuses a change (the held ladder is shared by every draw). |
| 61 | 15 | `public static void main(String[] args)` |  |
| 78 | 1 | `static long floor(FirstGoal.Rung r)` | The floor of a figure: the most people a city may have and not have passed it. |

### 1. the ladder (lines 80-112)

| line | len | member | says |
|---:|---:|---|---|
| 82 | 30 | `static List<FirstGoal.Rung> theLadder(WorldMeasures wm)` |  |

### 2. between two regions (lines 113-149)

| line | len | member | says |
|---:|---:|---|---|
| 115 | 34 | `static void between(WorldMeasures wm, List<FirstGoal.Rung> ladder)` |  |

### 3. moving on (lines 150-180)

| line | len | member | says |
|---:|---:|---|---|
| 152 | 28 | `static void movesOn(WorldMeasures wm, List<FirstGoal.Rung> ladder)` |  |

### 4. past the top (lines 181-204)

| line | len | member | says |
|---:|---:|---|---|
| 183 | 21 | `static void pastTheTop(WorldMeasures wm, List<FirstGoal.Rung> ladder)` |  |

### 5. the file it is given (lines 205-231)

| line | len | member | says |
|---:|---:|---|---|
| 207 | 24 | `static void theFileGiven()` |  |

### the doctored copies (lines 232-257)

| line | len | member | says |
|---:|---:|---|---|
| 235 | 11 | `static WorldMeasures doctored(Consumer<JsonObject> change)` | The real file parsed, changed by the change, and read again as a file (WorldMeasuresCheck's way). |
| 248 | 9 | `static List<JsonObject> regions(JsonObject root)` | The file's city regions, as objects to change. |

