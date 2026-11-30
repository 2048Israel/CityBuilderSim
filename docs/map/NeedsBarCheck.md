# NeedsBarCheck.java - 646 lines · 31 methods · 3 constants · harnesses

`ham/citybuildersim/NeedsBarCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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
>      open ring nor under 100% inside a whole one, and its hover opens with the circle's word.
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

**Uses:** [CityNeeds](CityNeeds.md) (221), [NeedsBench](NeedsBench.md) (34), [CareType](CareType.md) (33), [BuildAdvice](BuildAdvice.md) (26), [EducationType](EducationType.md) (21), [FrameBench](FrameBench.md) (11), [Game](Game.md) (4), [FollowBench](FollowBench.md) (3), [InfrastructureManager](InfrastructureManager.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [LandManager](LandManager.md) (2), [LongPlaytest](LongPlaytest.md) (1)

## Sections

| line | section |
|---:|---|
| 89 | · the fixtures |
| 165 | · 1. every kind's verdict |
| 221 | · 2. a circle says its state |
| 283 | · 3. one need speaks for a circle |
| 302 | · the window |
| 361 | · 4. the town's eleven |
| 420 | · 5. the bar |
| 503 | · 6. the pages |
| 545 | · 7. one reading |
| 614 | · 8. still |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 65 | `NeedsBarCheck.PX` | `1.5` | Two layout positions are the same to this (px): a layout's rounding. |
| 68 | `NeedsBarCheck.STILL_PX` | `0.5` | How far a circle may move on a redraw or a month that changes no need (px): UiSteadyCheck's half a pixel. |
| 71 | `NeedsBarCheck.LAPTOP_W` | `1536, LAPTOP_H = 864` | The laptop's window: 1920 x 1080 at Windows' 125%. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `static int fails` |  |
| 55 | `static PrintStream out` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 52 | 595 | **type** `public class NeedsBarCheck` | The needs sidebar says what the city's needs are: every need's ring, colour, word and figure agree with how much of it is met, and the sidebar, Build's rings and the Services rings say the same (UX4). |
| 57 | 1 | `static void check(String label, boolean ok)` |  |
| 59 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 73 | 15 | `public static void main(String[] args) throws Exception` |  |

### the fixtures (lines 89-164)

| line | len | member | says |
|---:|---:|---|---|
| 92 | 5 | `static CityNeeds.Need row(CityNeeds.Kind kind, CityNeeds.Go go, CareType care, EducationType school, double value, double yello...` | A row as measure() lists it: the level its own lines give its value. |
| 99 | 38 | `static CityNeeds.Need at(CityNeeds.Kind kind, CareType care, double x)` | A row of this kind with this much of what is asked of it met: a city with 1,000 asked of it and x thousand supplied, or the figure the kind is judged on at that. |
| 139 | 3 | **type** `record Subject(CityNeeds.Kind kind, CareType care)` | A kind and a care: a fixture's subject. |
| 140 | 1 | `public String toString()` _(in NeedsBarCheck.Subject)_ |  |
| 144 | 8 | `static List<Subject> subjects()` | Every kind a circle reads but the jobs (which have a short end and a high one: theVerdicts() reads them by joblessLevel()). |
| 154 | 4 | `static CityNeeds.Need jobs(double jobless)` | The jobs' row at a share out of work. |
| 159 | 5 | `static List<CityNeeds.Need> sweep(Subject s)` |  |

### 1. every kind's verdict (lines 165-220)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 17 | `static String wrong(CityNeeds.Need n)` | What is wrong with a verdict, or null. |
| 186 | 34 | `static void theVerdicts()` |  |

### 2. a circle says its state (lines 221-282)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 4 | `static CityNeeds.Circle circleOf(CityNeeds.Need n)` |  |
| 229 | 9 | `static double percent(String figure)` | The whole per cent a figure opens with, or NaN. |
| 239 | 43 | `static void theCircles()` |  |

### 3. one need speaks for a circle (lines 283-301)

| line | len | member | says |
|---:|---:|---|---|
| 285 | 16 | `static void theLeast()` |  |

### the window (lines 302-360)

| line | len | member | says |
|---:|---:|---|---|
| 304 | 9 | `static void quietly(FrameBench b) throws Exception` |  |
| 314 | 1 | `static boolean near(double a, double b, double by)` |  |
| 316 | 5 | `static boolean within(double[] a, double[] b, double by)` |  |
| 322 | 1 | `static String box(double[] b)` |  |
| 324 | 4 | `static boolean inside(double[] in, double[] of)` |  |
| 329 | 3 | `static boolean clear(double[] a, double[] b)` |  |
| 333 | 27 | `static void theWindow() throws Exception` |  |

### 4. the town's eleven (lines 361-419)

| line | len | member | says |
|---:|---:|---|---|
| 364 | 50 | `static void theTown(Game g, FrameBench f) throws Exception` | Runs on the FX thread, where the window's own draws of this city run. |
| 415 | 4 | `static boolean sameRow(CityNeeds.Need a, CityNeeds.Need b)` |  |

### 5. the bar (lines 420-502)

| line | len | member | says |
|---:|---:|---|---|
| 422 | 80 | `static void theBar(FrameBench f, NeedsBench b) throws Exception` |  |

### 6. the pages (lines 503-544)

| line | len | member | says |
|---:|---:|---|---|
| 505 | 39 | `static void thePages(Game g, FrameBench f, NeedsBench b) throws Exception` |  |

### 7. one reading (lines 545-613)

| line | len | member | says |
|---:|---:|---|---|
| 547 | 62 | `static void theOneReading(Game g, FrameBench f, NeedsBench b) throws Exception` |  |
| 610 | 3 | `static String same(String what, NeedsBench.Seen a, NeedsBench.Seen b)` |  |

### 8. still (lines 614-646)

| line | len | member | says |
|---:|---:|---|---|
| 616 | 13 | `static void theStill(FrameBench f, NeedsBench b) throws Exception` |  |
| 631 | 9 | `static boolean alike(List<NeedsBench.Drawn> a, List<NeedsBench.Drawn> b)` | Drawn the same: the arcs, the colours and the words. |
| 641 | 5 | `static boolean still(List<NeedsBench.Drawn> a, List<NeedsBench.Drawn> b)` |  |

