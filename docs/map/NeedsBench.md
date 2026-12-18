# NeedsBench.java - 289 lines · 37 methods · 0 constants · interface

`ham/citybuildersim/ui/NeedsBench.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The needs sidebar in the real window, with the handles NeedsBarCheck reads and presses (UX4): FrameBench's window, the
> sidebar's rows as they are drawn, and the other screens' rings of the same needs.
> 
> <p>WHY. NeedsBar, BuildScreen and ServicesScreen are the interface's own; the harness is the model's package.

**Uses:** [CityNeeds](CityNeeds.md) (16), [FrameBench](FrameBench.md) (13), [NeedsBar](NeedsBar.md) (6), [BuildAdvice](BuildAdvice.md) (6), [GoalCard](GoalCard.md) (4), [FirstGoal](FirstGoal.md) (4), [ServicesScreen](ServicesScreen.md) (4), [BuildScreen](BuildScreen.md) (3), [Palette](Palette.md) (2), [Kept](Kept.md) (2), [CareType](CareType.md) (2), [MapView](MapView.md) (1), [LandQuickPicks](LandQuickPicks.md) (1), [Frame](Frame.md) (1), [SummaryScreen](SummaryScreen.md) (1), [EducationType](EducationType.md) (1)

**Used by (1):** [NeedsBarCheck](NeedsBarCheck.md)

## Sections

| line | section |
|---:|---|
| 35 | · the bar |
| 160 | · the first goal under the bar (FG1, GoalCard) |
| 242 | · the same needs on the other screens |

## Fields (state)

| line | field | says |
|---:|---|---|
| 24 | `private final FrameBench f` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 22 | 268 | **type** `public final class NeedsBench` | The needs sidebar in the real window, with the handles NeedsBarCheck reads and presses (UX4): FrameBench's window, the sidebar's rows as they are drawn, and the other screens' rings of the same needs. |
| 26 | 1 | `public NeedsBench(FrameBench window)` |  |
| 28 | 1 | `public static double barWidth()` |  |
| 29 | 1 | `public static double off()` |  |
| 30 | 1 | `public static double ringSide()` |  |
| 33 | 1 | `public static String colour(int level)` | A verdict's colour as a ring is stroked with it. |

### the bar (lines 35-159)

| line | len | member | says |
|---:|---:|---|---|
| 38 | 2 | **type** `public record Drawn(CityNeeds.Circle circle, int node, double[] row, double[] ring, double arc, String colo...` | One circle as it is drawn: its row's node, the row's and the ring's boxes in the scene, how much of the ring is drawn, its colour, its word, its figure and its hover, and whether either of them is cut. |
| 42 | 1 | `public double[] bar() throws Exception` | The sidebar's box in the scene, or null while it is not shown. |
| 45 | 1 | `public List<CityNeeds.Ring> rings() throws Exception` | The circles it was last drawn from. |
| 48 | 1 | `public CityNeeds.Circle lit() throws Exception` | The circle lit, or null. |
| 51 | 9 | `public List<CityNeeds.Circle> drawnLit() throws Exception` | The circles drawn lit: their row's ground and the bar at its edge. |
| 62 | 27 | `public List<Drawn> drawn() throws Exception` | The rows as drawn, in the bar's order. |
| 91 | 9 | `public double[] longest() throws Exception` | The longest figure in the bar's own face: {how wide CityNeeds.FIGURE characters are, how wide a row's words may be, the face's size}. |
| 102 | 1 | `public double[] headRoom() throws Exception` | What the land office's head takes of the ground while it is out: {down, in from the side}. |
| 104 | 1 | `private MapView map()` |  |
| 107 | 5 | `public double[] over(int which) throws Exception` | The map's picture: the canvas, with its key and its three cards over it - the key (0), the buying card (1), a nation's (2) and the hover's (3) - in the scene; null where not shown. |
| 114 | 8 | `public void point(double fromRight, double part) throws Exception` | The pointer moved over the map, so many px left of its right edge and down the picture at such a part of its height. |
| 124 | 6 | `public void pickEvery() throws Exception` | Lays the first quick pick onto the map, as pressing a "Pick it for me" button does (LND1-B). |
| 132 | 1 | `public void click(CityNeeds.Circle c) throws Exception` | A circle clicked as the mouse does. |
| 135 | 6 | `public String door(CityNeeds.Circle c) throws Exception` | The page the click should open: the door's name. |
| 143 | 7 | `public String page() throws Exception` | The page on show, as a door's name: its path's crumbs, a ring of Build's and a screen's own first page left out. |
| 152 | 7 | `public BuildAdvice.Measure measure() throws Exception` | The ring the Build category last opened is on, or null for one with no rings. |

### the first goal under the bar (FG1, GoalCard) (lines 160-241)

| line | len | member | says |
|---:|---:|---|---|
| 163 | 1 | `public static double goalGap()` | The gap between the bar's foot and the goal card. |
| 166 | 1 | `public static double goalRoom()` | The room the card's words have: the bar's width less the card's padding either side. |
| 169 | 3 | `public double[] console() throws Exception` | The bottom console's shell in the scene (the card itself, not the overlay it stands in), or null while it is not shown. |
| 174 | 1 | `public boolean goalAside() throws Exception` | Whether the goal card stands aside for the map's key now. |
| 180 | 1 | **type** `public record Goal(double[] box, int node, List<String> words, boolean cut, String tip, double filled, Firs...` | The goal card as drawn: its box in the scene (null while not shown), its words (head, name, figure, the city's own), whether any of them is cut or stands past the card, its hover, the bar's fill over its room, and the... |
| 182 | 1 | `public Goal goal() throws Exception` |  |
| 185 | 19 | `private Goal goalNow()` | The goal card as drawn now, read on the FX thread. |
| 210 | 13 | `public List<Goal> goalsAs(List<FirstGoal.Goal> goals) throws Exception` | Each fixture goal drawn in the card in turn and read as drawn, in one visit to the FX thread: the card drawn, the scene's CSS and layout run as a pulse runs them, then read (NeedsBarCheck 10's walk of all 63 goals; a ... |
| 225 | 7 | `public void goalAs(FirstGoal.Goal g) throws Exception` | A fixture's goal drawn in the card alone in place of the city's; null puts the city's back with a whole redraw. |
| 234 | 1 | `public void goalClick() throws Exception` | The card clicked as the mouse does. |
| 237 | 4 | `public String[] rankings() throws Exception` | Where the Rankings stand: {the screen on show, the measure, the place whose drawer is open, the board}. |

### the same needs on the other screens (lines 242-289)

| line | len | member | says |
|---:|---:|---|---|
| 245 | 1 | **type** `public record Seen(String figure, double arc, String colour, String words)` | A ring of another screen: its figure, how much of it is drawn, its colour and the words under it. |
| 247 | 1 | `private List<CityNeeds.Need> all()` |  |
| 250 | 6 | `public Seen build(BuildAdvice.Measure m) throws Exception` | Build's ring of a measure. |
| 258 | 1 | `public CityNeeds.Need tile(String category) throws Exception` | The need a Build category's tile shows, or null while it shows its tick. |
| 261 | 7 | `public Seen care(CareType care) throws Exception` | Services' ring of a care; of NONE, death care's. |
| 270 | 6 | `public Seen school(EducationType t) throws Exception` | Services' ring of a school. |
| 278 | 8 | `public Seen utility(String key) throws Exception` | Services' figure of a utility, "power" or "water" (a bar, with no ring of its own: its arc is NaN). |
| 288 | 1 | `public CityNeeds.Need system(String area) throws Exception` | The need a Services system's dot shows. |

