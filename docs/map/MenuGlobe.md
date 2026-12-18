# MenuGlobe.java - 336 lines · 13 methods · 3 constants · interface

`ham/citybuildersim/ui/MenuGlobe.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The title screen's Earth. The founding camera, the map's own texture and one
> button for each city, projected through the very frame on show.
> 
> WHY (GLB1-A): a full-size globe takes longer than a pulse to paint. Keep only
> the next view while one is drawing. During a drag use a smaller image, never
> smaller hit targets. At rest spend the pixels on the coast again.

**Uses:** [Palette](Palette.md) (8), [GlobePicture](GlobePicture.md) (7), [GlobeFrame](GlobeFrame.md) (6), [EarthData](EarthData.md) (3), [SavedPlaces](SavedPlaces.md) (2), [EarthProj](EarthProj.md) (1), [EarthSite](EarthSite.md) (1)

**Used by (3):** [FirstHourBench](FirstHourBench.md), [FollowBench](FollowBench.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 44 | `MenuGlobe.COLOURS` | `GlobePicture.colours(false)` |  |
| 45 | `MenuGlobe.RADIUS` | `EarthProj.RADIUS_M / 1000` |  |
| 47 | `MenuGlobe.MOVING_PIXELS` | `640 * 360` | Around the cost of the small founding globe on four workers (GLB1-A notes). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 48 | `private final ImageView earth` |  |
| 49 | `private final Region shade` |  |
| 50 | `private final Pane marks` |  |
| 51 | `private final List<Pin> pins` |  |
| 52 | `private final PauseTransition rest` |  |
| 53 | `private final BiConsumer<MenuGlobe, City> choose` |  |
| 54 | `private EarthData data` |  |
| 55 | `private GlobeFrame camera, drawn` |  |
| 56 | `private boolean busy, pending, moving, touched, read` |  |
| 59 | `private double startX, startY, left, fit` |  |
| 60 | `private Transition flight` |  |
| 256 | `final City city` |  |
| 257 | `final Button name` |  |
| 258 | `final Circle dot` |  |
| 259 | `final Line stem` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 43 | 294 | **type** `final class MenuGlobe extends Pane` | The title screen's Earth. |
| 58 | 1 | `int pinCount()` |  |
| 62 | 63 | `MenuGlobe(List<SavedPlaces.Slot> slots, BiConsumer<MenuGlobe, City> choose)` |  |
| 126 | 3 | `private void face(City city)` |  |
| 130 | 22 | `protected void layoutChildren()` |  |
| 153 | 5 | `private void move()` |  |
| 159 | 21 | `private void request()` |  |
| 181 | 4 | `private void finished()` |  |
| 186 | 14 | `private void show(GlobeFrame view, int[] pixels, int w, int h)` |  |
| 202 | 26 | `private static int[] paint(GlobePicture picture, GlobeFrame view, int w, int h)` | The prototype's light from the upper left, a blue limb, and a dark sea until the first texture is ready. |
| 229 | 3 | `private static int rgb(double r, double g, double b)` |  |
| 233 | 21 | `void fly(City city, Runnable landed)` |  |
| 255 | 81 | **type** `private final class Pin` |  |
| 261 | 34 | `Pin(City city, boolean first)` _(in MenuGlobe.Pin)_ |  |
| 296 | 39 | `void place(List<Bounds> labels)` _(in MenuGlobe.Pin)_ |  |

