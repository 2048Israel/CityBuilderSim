# NeedsBarCheck.java - 925 lines · 37 methods · 3 constants · harnesses

`ham/citybuildersim/NeedsBarCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The needs sidebar says what the city's needs are: every need's ring, colour, word and figure agree with how much of it
> is met, and the sidebar, Build's rings and the Services rings say the same (UX4).
> 
> WHY (UX4, 2026-11-30). UX1's audit found the needs drawn three ways that disagreed: "served" under a 0% ring, a red ring
> that read 104%, a full green ring over 71 officers short, power "362% served" over hours nobody was served. One verdict
> since (CityNeeds' Need.met()), drawn by the sidebar (ui.NeedsBar) and read by every other ring of a need; nothing held
> the rings to it.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. EVERY KIND'S VERDICT, on rows built from nothing met to three times over: short, tight and met each reached; a
>      ring whole exactly when the need is met and a gap in it that shows when it is short; red only short; "served"
>      said only of a whole ring, "short" only of an open one, "tight" of neither green nor red; the colour the verdict's.
> 
>   2. A CIRCLE SAYS ITS STATE: its figure carries the word while it is not enough, never reads 100% or more under an
>      open ring nor under 100% inside a whole one, and its hover opens with the circle's word. Both with a building on
>      site, which eases the list to amber and changes neither the colour nor the figure; crime above Canada's and a caught
>      person not held are amber before the list names them; power that left load unserved reads the share delivered (UX17).
> 
>   3. ONE NEED SPEAKS FOR A CIRCLE: the worst verdict, of equals the least met, of those the first in order.
> 
>   4. THE TOWN'S ELEVEN, in order and in their areas, each the least of its own rows; the land's ground caused short,
>      tight and met, and the circle goes with it.
> 
>   In the real window (ui.FrameBench at 1920x1080, the playtest's young town):
> 
>   5. THE BAR STANDS AT THE WINDOW'S RIGHT EDGE over the map, WIDTH wide under the strip and clear of the zoom, at
>      1920x1080 and at 1536x864; its rows are the eleven, drawn as CityNeeds says them; beside the construction panel
>      while that is out; under the wide sheet its circles stand in the gutter at the same heights; none of it on the
>      game menu or in cinematic mode.
> 
>   6. A CLICK OPENS THE NEED'S PAGE, the one its Go names, Utilities on its own ring, and that circle is lit; on the map
>      none is.
> 
>   7. ONE READING: Build's ring of every measure a row watches, its tile and what its page opens on, Services' rings and
>      its systems' dots, are the row's verdict - colour, arc and figure - and none says "served" over an open ring.
> 
>   8. A REDRAW AND A MONTH MOVE NO CIRCLE: the same nodes, in the same places.
> 
>   9. WHO THE CITY DOES NOT REACH (the review's): care with beds to spare and a fee half its people cannot pay is served as
>      the month applies it, on every ring; the dead nobody dealt with read nothing; a cemetery that fills with the dead
>      waiting is one need on the sidebar, the tile, the page it opens and Services' card, the advice's order as it was.
> 
>  10. THE FIRST GOAL UNDER THE BAR (FG1, ui.GoalCard; FirstGoalCheck holds the goal itself): a card of the bar's width
>      GoalCard.GAP under its foot, clear of the zoom and the console, never under the map's key (aside while the key covers
>      its place, back when it folds), at 1920x1080 and 1536x864, naming
>      FirstGoal's goal on the header's people in FirstGoal's words; every city region's words, and past the top, whole in
>      it; a click opens the Rankings on people with the region open; away under the wide sheet, on the menu and in
>      cinematic mode, beside the construction panel with the bar; a redraw keeps its node; the tour's last stop says the
>      same goal.

**Uses:** [CityNeeds](CityNeeds.md) (291), [CareType](CareType.md) (51), [NeedsBench](NeedsBench.md) (49), [BuildAdvice](BuildAdvice.md) (41), [FirstGoal](FirstGoal.md) (24), [EducationType](EducationType.md) (23), [FrameBench](FrameBench.md) (13), [FollowBench](FollowBench.md) (11), [Game](Game.md) (8), [FirstHour](FirstHour.md) (4), [InfrastructureManager](InfrastructureManager.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [LandManager](LandManager.md) (2), [WorldMeasures](WorldMeasures.md) (2), [Healthcare](Healthcare.md) (2), [Health](Health.md) (2), [LongPlaytest](LongPlaytest.md) (1), [BuildingManager](BuildingManager.md) (1), [Money](Money.md) (1)

## Sections

| line | section |
|---:|---|
| 104 | · the fixtures |
| 183 | · 1. every kind's verdict |
| 271 | · 2. a circle says its state |
| 333 | · 2b. amber before the list names it (UX17) |
| 352 | · 3. one need speaks for a circle |
| 371 | · the window |
| 432 | · 4. the town's eleven |
| 492 | · 5. the bar |
| 578 | · 10. the first goal |
| 694 | · 6. the pages |
| 736 | · 7. one reading |
| 803 | · 9. who the city does not reach |
| 890 | · 8. still |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 79 | `NeedsBarCheck.PX` | `1.5` | Two layout positions are the same to this (px): a layout's rounding. |
| 82 | `NeedsBarCheck.STILL_PX` | `0.5` | How far a circle may move on a redraw or a month that changes no need (px): UiSteadyCheck's half a pixel. |
| 85 | `NeedsBarCheck.LAPTOP_W` | `1536, LAPTOP_H = 864` | The laptop's window: 1920 x 1080 at Windows' 125%. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 68 | `static int fails` |  |
| 69 | `static PrintStream out` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 66 | 860 | **type** `public class NeedsBarCheck` | The needs sidebar says what the city's needs are: every need's ring, colour, word and figure agree with how much of it is met, and the sidebar, Build's rings and the Services rings say the same (UX4). |
| 71 | 1 | `static void check(String label, boolean ok)` |  |
| 73 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 87 | 16 | `public static void main(String[] args) throws Exception` |  |

### the fixtures (lines 104-182)

| line | len | member | says |
|---:|---:|---|---|
| 107 | 5 | `static CityNeeds.Need row(CityNeeds.Kind kind, CityNeeds.Go go, CareType care, EducationType school, double value, double yello...` | A row as measure() lists it: the level its own lines give its value. |
| 114 | 38 | `static CityNeeds.Need at(CityNeeds.Kind kind, CareType care, double x)` | A row of this kind with this much of what is asked of it met: a city with 1,000 asked of it and x thousand supplied, or the figure the kind is judged on at that. |
| 154 | 3 | **type** `record Subject(CityNeeds.Kind kind, CareType care)` | A kind and a care: a fixture's subject. |
| 155 | 1 | `public String toString()` _(in NeedsBarCheck.Subject)_ |  |
| 159 | 8 | `static List<Subject> subjects()` | Every kind a circle reads but the jobs (which have a short end and a high one: theVerdicts() reads them by joblessLevel()). |
| 169 | 4 | `static CityNeeds.Need jobs(double jobless)` | The jobs' row at a share out of work. |
| 174 | 5 | `static List<CityNeeds.Need> sweep(Subject s)` |  |
| 181 | 1 | `static CityNeeds.Need onSite(CityNeeds.Need n)` | The same row with a building on site that eases the list one step, red to amber, as CityNeeds.onTheWay() does. |

### 1. every kind's verdict (lines 183-270)

| line | len | member | says |
|---:|---:|---|---|
| 186 | 17 | `static String wrong(CityNeeds.Need n)` | What is wrong with a verdict, or null. |
| 204 | 66 | `static void theVerdicts()` |  |

### 2. a circle says its state (lines 271-332)

| line | len | member | says |
|---:|---:|---|---|
| 273 | 4 | `static CityNeeds.Circle circleOf(CityNeeds.Need n)` |  |
| 279 | 9 | `static double percent(String figure)` | The whole per cent a figure opens with, or NaN. |
| 289 | 43 | `static void theCircles()` |  |

### 2b. amber before the list names it (UX17) (lines 333-351)

| line | len | member | says |
|---:|---:|---|---|
| 335 | 16 | `static void theUnlisted()` |  |

### 3. one need speaks for a circle (lines 352-370)

| line | len | member | says |
|---:|---:|---|---|
| 354 | 16 | `static void theLeast()` |  |

### the window (lines 371-431)

| line | len | member | says |
|---:|---:|---|---|
| 373 | 9 | `static void quietly(FrameBench b) throws Exception` |  |
| 383 | 1 | `static boolean near(double a, double b, double by)` |  |
| 385 | 5 | `static boolean within(double[] a, double[] b, double by)` |  |
| 391 | 1 | `static String box(double[] b)` |  |
| 393 | 4 | `static boolean inside(double[] in, double[] of)` |  |
| 398 | 3 | `static boolean clear(double[] a, double[] b)` |  |
| 402 | 29 | `static void theWindow() throws Exception` |  |

### 4. the town's eleven (lines 432-491)

| line | len | member | says |
|---:|---:|---|---|
| 435 | 51 | `static void theTown(Game g, FrameBench f) throws Exception` | Runs on the FX thread, where the window's own draws of this city run. |
| 487 | 4 | `static boolean sameRow(CityNeeds.Need a, CityNeeds.Need b)` |  |

### 5. the bar (lines 492-577)

| line | len | member | says |
|---:|---:|---|---|
| 494 | 83 | `static void theBar(FrameBench f, NeedsBench b) throws Exception` |  |

### 10. the first goal (lines 578-693)

| line | len | member | says |
|---:|---:|---|---|
| 581 | 93 | `static void theGoal(Game g, FrameBench f, NeedsBench b) throws Exception` | Runs after theBar(): the window at 1920x1080 on the ground. |
| 676 | 17 | **type** `static final class OnFx` | The city's figures the section reads, on the FX thread where the window's draws read them. |
| 677 | 5 | `static long people(Game g) throws Exception` _(in NeedsBarCheck.OnFx)_ |  |
| 683 | 9 | `static String lastStop(Game g) throws Exception` _(in NeedsBarCheck.OnFx)_ |  |

### 6. the pages (lines 694-735)

| line | len | member | says |
|---:|---:|---|---|
| 696 | 39 | `static void thePages(Game g, FrameBench f, NeedsBench b) throws Exception` |  |

### 7. one reading (lines 736-802)

| line | len | member | says |
|---:|---:|---|---|
| 738 | 64 | `static void theOneReading(Game g, FrameBench f, NeedsBench b) throws Exception` |  |

### 9. who the city does not reach (lines 803-889)

| line | len | member | says |
|---:|---:|---|---|
| 805 | 80 | `static void theUnreached(Game g, FrameBench f, NeedsBench b) throws Exception` |  |
| 886 | 3 | `static String same(String what, NeedsBench.Seen a, NeedsBench.Seen b)` |  |

### 8. still (lines 890-925)

| line | len | member | says |
|---:|---:|---|---|
| 892 | 16 | `static void theStill(FrameBench f, NeedsBench b) throws Exception` |  |
| 910 | 9 | `static boolean alike(List<NeedsBench.Drawn> a, List<NeedsBench.Drawn> b)` | Drawn the same: the arcs, the colours and the words. |
| 920 | 5 | `static boolean still(List<NeedsBench.Drawn> a, List<NeedsBench.Drawn> b)` |  |

