# NeedsBench.java - 150 lines · 20 methods · 0 constants · interface

`ham/citybuildersim/ui/NeedsBench.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The needs sidebar in the real window, with the handles NeedsBarCheck reads and presses (UX4): FrameBench's window, the
> sidebar's rows as they are drawn, and the other screens' rings of the same needs.
> 
> <p>WHY. NeedsBar, BuildScreen and ServicesScreen are the interface's own; the harness is the model's package.

**Uses:** [CityNeeds](CityNeeds.md) (12), [FrameBench](FrameBench.md) (7), [BuildAdvice](BuildAdvice.md) (6), [NeedsBar](NeedsBar.md) (5), [ServicesScreen](ServicesScreen.md) (4), [BuildScreen](BuildScreen.md) (3), [CareType](CareType.md) (2), [Kept](Kept.md) (1), [Frame](Frame.md) (1), [SummaryScreen](SummaryScreen.md) (1), [EducationType](EducationType.md) (1)

**Used by (1):** [NeedsBarCheck](NeedsBarCheck.md)

## Sections

| line | section |
|---:|---|
| 34 | · the bar |
| 103 | · the same needs on the other screens |

## Fields (state)

| line | field | says |
|---:|---|---|
| 23 | `private final FrameBench f` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 21 | 130 | **type** `public final class NeedsBench` | The needs sidebar in the real window, with the handles NeedsBarCheck reads and presses (UX4): FrameBench's window, the sidebar's rows as they are drawn, and the other screens' rings of the same needs. |
| 25 | 1 | `public NeedsBench(FrameBench window)` |  |
| 27 | 1 | `public static double barWidth()` |  |
| 28 | 1 | `public static double off()` |  |
| 29 | 1 | `public static double ringSide()` |  |
| 32 | 1 | `public static String colour(int level)` | A verdict's colour as a ring is stroked with it. |

### the bar (lines 34-102)

| line | len | member | says |
|---:|---:|---|---|
| 37 | 2 | **type** `public record Drawn(CityNeeds.Circle circle, int node, double[] row, double[] ring, double arc, String colo...` | One circle as it is drawn: its row's node, the row's and the ring's boxes in the scene, how much of the ring is drawn, its colour, its word, its figure and its hover. |
| 41 | 1 | `public double[] bar() throws Exception` | The sidebar's box in the scene, or null while it is not shown. |
| 44 | 1 | `public List<CityNeeds.Ring> rings() throws Exception` | The circles it was last drawn from. |
| 47 | 1 | `public CityNeeds.Circle lit() throws Exception` | The circle lit, or null. |
| 50 | 23 | `public List<Drawn> drawn() throws Exception` | The rows as drawn, in the bar's order. |
| 75 | 1 | `public void click(CityNeeds.Circle c) throws Exception` | A circle clicked as the mouse does. |
| 78 | 6 | `public String door(CityNeeds.Circle c) throws Exception` | The page the click should open: the door's name. |
| 86 | 7 | `public String page() throws Exception` | The page on show, as a door's name: its path's crumbs, a ring of Build's and a screen's own first page left out. |
| 95 | 7 | `public BuildAdvice.Measure measure() throws Exception` | The ring the Build category last opened is on, or null for one with no rings. |

### the same needs on the other screens (lines 103-150)

| line | len | member | says |
|---:|---:|---|---|
| 106 | 1 | **type** `public record Seen(String figure, double arc, String colour, String words)` | A ring of another screen: its figure, how much of it is drawn, its colour and the words under it. |
| 108 | 1 | `private List<CityNeeds.Need> all()` |  |
| 111 | 6 | `public Seen build(BuildAdvice.Measure m) throws Exception` | Build's ring of a measure. |
| 119 | 1 | `public CityNeeds.Need tile(String category) throws Exception` | The need a Build category's tile shows, or null while it shows its tick. |
| 122 | 7 | `public Seen care(CareType care) throws Exception` | Services' ring of a care; of NONE, death care's. |
| 131 | 6 | `public Seen school(EducationType t) throws Exception` | Services' ring of a school. |
| 139 | 8 | `public Seen utility(String key) throws Exception` | Services' figure of a utility, "power" or "water" (a bar, with no ring of its own: its arc is NaN). |
| 149 | 1 | `public CityNeeds.Need system(String area) throws Exception` | The need a Services system's dot shows. |

