# FirstGoal.java - 168 lines · 17 methods · 3 constants · model

`ham/citybuildersim/FirstGoal.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The city's first goal (FG1, Jerus 2026-12-11): the next city region of the Rankings' Real world 2025 board to pass in
> people, one step up at a time - "next to pass: Hobart at 60,001 people" - and, once the city has passed it, the one
> above it.
> 
> <p>WHY. A new player half an hour in cannot tell whether the city is doing well (Jerus, 2026-12-11, from the desk chat,
> "Yes, send it"): the header says 609 people, and nothing says whether that is much. The Rankings board already ranks the
> city among the real world's 62 city regions on every measure (WorldMeasures, world-2025.json); this takes the one rung
> above the city on people and names it where a new player sees it - the card under the needs sidebar (ui.GoalCard) and
> the tour's last card (FirstHour.goalLine(), TOUR1's seam). City regions alone, as the brief has it: a city measured
> against cities, not against the nations the board also ranks. Not the founded spot's own growth: the game holds no
> history for a place, only the file's latest figure of each region.
> 
> <p>Pure: every figure through WorldMeasures' getters (Place.figure(MEASURE)), never a copy, so a re-baked file moves the
> goal with it; the city's people are the header's (PopulationManager.getPopulation(): the POPULATION tile's figure, and
> the month's line in the history the board ranks the city by). Nothing is saved: the goal is read again at every draw.

**Uses:** [WorldMeasures](WorldMeasures.md) (11), [Game](Game.md) (1)

**Used by (6):** [FirstGoalCheck](FirstGoalCheck.md), [FirstHour](FirstHour.md), [FirstHourCheck](FirstHourCheck.md), [GoalCard](GoalCard.md), [NeedsBarCheck](NeedsBarCheck.md), [NeedsBench](NeedsBench.md)

## Sections

| line | section |
|---:|---|
| 104 | THE WORDS (the card's and the tour's) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `FirstGoal.MEASURE` | `"people"` | The measure the goal climbs: the Rankings' people (everyone alive; each region's latest figure in the file's window). |
| 107 | `FirstGoal.HEAD` | `"GOAL"` | The card's head while there is a region to pass. |
| 110 | `FirstGoal.HEAD_TOP` | `"CITY REGIONS"` | ...and past the top. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 82 | `private static volatile Held held` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 25 | 144 | **type** `public final class FirstGoal` | The city's first goal (FG1, Jerus 2026-12-11): the next city region of the Rankings' Real world 2025 board to pass in people, one step up at a time - "next to pass: Hobart at 60,001 people" - and, once the city has pa... |
| 26 | 1 | `private FirstGoal()` |  |
| 32 | 7 | **type** `public record Rung(WorldMeasures.Place place, WorldMeasures.Figure figure)` | One rung: a city region and its figure for MEASURE as the file has it (its value, year, mark and source). |
| 34 | 1 | `public String name()` _(in FirstGoal.Rung)_ | The region's name, as the board writes it. |
| 37 | 1 | `public double people()` _(in FirstGoal.Rung)_ | The region's people. |
| 44 | 14 | **type** `public record Goal(Rung next, long people, int passed, int of, Rung top)` | The goal for a city: the rung to pass next (null past the top), the city's people, how many rungs it has passed of how many there are, and the top rung (the largest region; null with no rung at all). |
| 46 | 1 | `public boolean pastTheTop()` _(in FirstGoal.Goal)_ | Whether the city has passed every region on the ladder: no next rung. |
| 49 | 3 | `public long toGo()` _(in FirstGoal.Goal)_ | The people the city still needs to pass the next region (its figure, whole, plus one, less the city's); 0 past the top. |
| 54 | 3 | `public double share()` _(in FirstGoal.Goal)_ | How far the city is to the next region: its people over the region's, 0 to 1; 1 past the top. |
| 65 | 13 | `public static List<Rung> ladder(WorldMeasures wm)` | The ladder: every city region of the file with a figure for MEASURE, smallest first, a tie by name (the board's own order for a tie, Rankings.rank()). |
| 80 | 1 | **type** `private record Held(WorldMeasures wm, List<Rung> ladder)` | The ladder last built and the file it was built from, one slot: a fixture's copy of the file takes it, the next draw's load() takes it back. |
| 85 | 3 | `public static boolean passed(long people, Rung r)` | Whether a city of `people` has passed a rung: more people than its figure (the same figure ties on the board, a shared rank, so it is not passed). |
| 90 | 8 | `public static Goal of(WorldMeasures wm, long people)` | The goal for a city of `people` on the file's ladder: the smallest region it has not passed. |
| 100 | 3 | `public static Goal of(Game g)` | The goal for a live city: its people as the header reads them, on the resources' file. |

### THE WORDS (the card's and the tour's) (lines 104-168)

| line | len | member | says |
|---:|---:|---|---|
| 113 | 3 | `public static String count(double people)` | A count of people as the header writes one: whole, in groups of three ("60,001"). |
| 118 | 4 | `public static String name(Goal g)` | The card's name line: the region to pass, or past the top how many were passed. |
| 124 | 4 | `public static String figure(Goal g)` | The card's figure line: the region's people, or past the top the largest region's name. |
| 130 | 3 | `public static String yours(Goal g)` | The card's foot: the city's own people, beside the bar. |
| 135 | 5 | `public static String line(Goal g)` | The goal in a line: "Exceed the population of Hobart (60,001 people)." |
| 145 | 4 | `public static String tourLine(Goal g)` | The tour's last card's sentence (FirstHour.goalLine()), null past the top: the card under Needs names it from then on. |
| 151 | 17 | `public static String tip(WorldMeasures wm, Goal g)` | The card's hover: the region, its nation, the figure's year and mark, the city's people and what is left, and the click. |

