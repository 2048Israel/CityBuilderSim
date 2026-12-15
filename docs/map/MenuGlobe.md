# MenuGlobe.java - 331 lines · 13 methods · 3 constants · interface

`ham/citybuildersim/ui/MenuGlobe.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The title screen's Earth. The founding camera, the map's own texture and one
> button for each city, projected through the very frame on show.
> 
> WHY (GLB1-A): a full-size globe takes longer than a pulse to paint. Keep only
> the next view while one is drawing. During a drag use a smaller image, never
> smaller hit targets. At rest spend the pixels on the coast again.

**Uses:** [Palette](Palette.md) (8), [GlobePicture](GlobePicture.md) (7), [GlobeFrame](GlobeFrame.md) (6), [EarthData](EarthData.md) (3), [SavedPlaces](SavedPlaces.md) (2), [EarthProj](EarthProj.md) (1), [GameFiles](GameFiles.md) (1), [EarthSite](EarthSite.md) (1)

**Used by (2):** [FirstHourBench](FirstHourBench.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 45 | `MenuGlobe.COLOURS` | `GlobePicture.colours(false)` |  |
| 46 | `MenuGlobe.RADIUS` | `EarthProj.RADIUS_M / 1000` |  |
| 48 | `MenuGlobe.MOVING_PIXELS` | `640 * 360` | Around the cost of the small founding globe on four workers (GLB1-A notes). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `private final ImageView earth` |  |
| 50 | `private final Region shade` |  |
| 51 | `private final Pane marks` |  |
| 52 | `private final List<Pin> pins` |  |
| 53 | `private final PauseTransition rest` |  |
| 54 | `private final BiConsumer<MenuGlobe, City> choose` |  |
| 55 | `private EarthData data` |  |
| 56 | `private GlobeFrame camera, drawn` |  |
| 57 | `private boolean busy, pending, moving, touched, read` |  |
| 60 | `private double startX, startY, left, fit` |  |
| 61 | `private Transition flight` |  |
| 251 | `final City city` |  |
| 252 | `final Button name` |  |
| 253 | `final Circle dot` |  |
| 254 | `final Line stem` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 44 | 288 | **type** `final class MenuGlobe extends Pane` | The title screen's Earth. |
| 59 | 1 | `int pinCount()` |  |
| 63 | 57 | `MenuGlobe(GameFiles files, List<SavedPlaces.Slot> slots, BiConsumer<MenuGlobe, City> choose)` |  |
| 121 | 3 | `private void face(City city)` |  |
| 125 | 22 | `protected void layoutChildren()` |  |
| 148 | 5 | `private void move()` |  |
| 154 | 21 | `private void request()` |  |
| 176 | 4 | `private void finished()` |  |
| 181 | 14 | `private void show(GlobeFrame view, int[] pixels, int w, int h)` |  |
| 197 | 26 | `private static int[] paint(GlobePicture picture, GlobeFrame view, int w, int h)` | The prototype's light from the upper left, a blue limb, and a dark sea until the first texture is ready. |
| 224 | 3 | `private static int rgb(double r, double g, double b)` |  |
| 228 | 21 | `void fly(City city, Runnable landed)` |  |
| 250 | 81 | **type** `private final class Pin` |  |
| 256 | 34 | `Pin(City city, boolean first)` _(in MenuGlobe.Pin)_ |  |
| 291 | 39 | `void place(List<Bounds> labels)` _(in MenuGlobe.Pin)_ |  |

