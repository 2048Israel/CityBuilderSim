# NeedsBench.java - 201 lines · 27 methods · 0 constants · interface

`ham/citybuildersim/ui/NeedsBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The needs sidebar in the real window, with the handles NeedsBarCheck reads and presses (UX4): FrameBench's window, the
> sidebar's rows as they are drawn, and the other screens' rings of the same needs.
> 
> <p>WHY. NeedsBar, BuildScreen and ServicesScreen are the interface's own; the harness is the model's package.

**Uses:** [CityNeeds](CityNeeds.md) (16), [FrameBench](FrameBench.md) (9), [BuildAdvice](BuildAdvice.md) (6), [NeedsBar](NeedsBar.md) (5), [ServicesScreen](ServicesScreen.md) (4), [BuildScreen](BuildScreen.md) (3), [Palette](Palette.md) (2), [CareType](CareType.md) (2), [Kept](Kept.md) (1), [MapView](MapView.md) (1), [Frame](Frame.md) (1), [SummaryScreen](SummaryScreen.md) (1), [EducationType](EducationType.md) (1)

**Used by (1):** [NeedsBarCheck](NeedsBarCheck.md)

## Sections

| line | section |
|---:|---|
| 34 | · the bar |
| 154 | · the same needs on the other screens |

## Fields (state)

| line | field | says |
|---:|---|---|
| 23 | `private final FrameBench f` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 21 | 181 | **type** `public final class NeedsBench` | The needs sidebar in the real window, with the handles NeedsBarCheck reads and presses (UX4): FrameBench's window, the sidebar's rows as they are drawn, and the other screens' rings of the same needs. |
| 25 | 1 | `public NeedsBench(FrameBench window)` |  |
| 27 | 1 | `public static double barWidth()` |  |
| 28 | 1 | `public static double off()` |  |
| 29 | 1 | `public static double ringSide()` |  |
| 32 | 1 | `public static String colour(int level)` | A verdict's colour as a ring is stroked with it. |

### the bar (lines 34-153)

| line | len | member | says |
|---:|---:|---|---|
| 37 | 2 | **type** `public record Drawn(CityNeeds.Circle circle, int node, double[] row, double[] ring, double arc, String colo...` | One circle as it is drawn: its row's node, the row's and the ring's boxes in the scene, how much of the ring is drawn, its colour, its word, its figure and its hover, and whether either of them is cut. |
| 41 | 1 | `public double[] bar() throws Exception` | The sidebar's box in the scene, or null while it is not shown. |
| 44 | 1 | `public List<CityNeeds.Ring> rings() throws Exception` | The circles it was last drawn from. |
| 47 | 1 | `public CityNeeds.Circle lit() throws Exception` | The circle lit, or null. |
| 50 | 9 | `public List<CityNeeds.Circle> drawnLit() throws Exception` | The circles drawn lit: their row's ground and the bar at its edge. |
| 61 | 27 | `public List<Drawn> drawn() throws Exception` | The rows as drawn, in the bar's order. |
| 90 | 9 | `public double[] longest() throws Exception` | The longest figure in the bar's own face: {how wide CityNeeds.FIGURE characters are, how wide a row's words may be, the face's size}. |
| 101 | 1 | `public double[] headRoom() throws Exception` | What the land office's head takes of the ground while it is out: {down, in from the side}. |
| 103 | 1 | `private MapView map()` |  |
| 106 | 5 | `public double[] over(int which) throws Exception` | The map's picture: the canvas, with its key and its three cards over it - the key (0), the buying card (1), a nation's (2) and the hover's (3) - in the scene; null where not shown. |
| 113 | 8 | `public void point(double fromRight, double part) throws Exception` | The pointer moved over the map, so many px left of its right edge and down the picture at such a part of its height. |
| 123 | 1 | `public void pickEvery() throws Exception` | The land office's "Select every offer", pressed: how many offers its card then holds. |
| 126 | 1 | `public void click(CityNeeds.Circle c) throws Exception` | A circle clicked as the mouse does. |
| 129 | 6 | `public String door(CityNeeds.Circle c) throws Exception` | The page the click should open: the door's name. |
| 137 | 7 | `public String page() throws Exception` | The page on show, as a door's name: its path's crumbs, a ring of Build's and a screen's own first page left out. |
| 146 | 7 | `public BuildAdvice.Measure measure() throws Exception` | The ring the Build category last opened is on, or null for one with no rings. |

### the same needs on the other screens (lines 154-201)

| line | len | member | says |
|---:|---:|---|---|
| 157 | 1 | **type** `public record Seen(String figure, double arc, String colour, String words)` | A ring of another screen: its figure, how much of it is drawn, its colour and the words under it. |
| 159 | 1 | `private List<CityNeeds.Need> all()` |  |
| 162 | 6 | `public Seen build(BuildAdvice.Measure m) throws Exception` | Build's ring of a measure. |
| 170 | 1 | `public CityNeeds.Need tile(String category) throws Exception` | The need a Build category's tile shows, or null while it shows its tick. |
| 173 | 7 | `public Seen care(CareType care) throws Exception` | Services' ring of a care; of NONE, death care's. |
| 182 | 6 | `public Seen school(EducationType t) throws Exception` | Services' ring of a school. |
| 190 | 8 | `public Seen utility(String key) throws Exception` | Services' figure of a utility, "power" or "water" (a bar, with no ring of its own: its arc is NaN). |
| 200 | 1 | `public CityNeeds.Need system(String area) throws Exception` | The need a Services system's dot shows. |

