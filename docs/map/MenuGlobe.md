# MenuGlobe.java - 769 lines · 43 methods · 10 constants · interface

`ham/citybuildersim/ui/MenuGlobe.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The title screen's Earth. The founding camera, the map's own texture and one
> button for each city, projected through the very frame on show.
> 
> WHY (GLB1-A): a full-size globe takes longer than a pulse to paint. Keep only
> the next view while one is drawing. During a drag use a smaller image, never
> smaller hit targets. At rest spend the pixels on the coast again.
> 
> WHY (GLB1-B): founding a city is this globe in another mode (found()): no
> pins, a click picks a place, and the view may come down to 150 m a pixel. Two
> tiers by the camera's scale, as the founding page's own globe had: WIDE, the
> map's globe through GlobePicture.view(), and CLOSE, the ground drawn round
> the view's centre on its plane. One camera, one worker, one frame in flight.

**Uses:** [EarthProj](EarthProj.md) (13), [World](World.md) (12), [GlobeFrame](GlobeFrame.md) (12), [GlobePicture](GlobePicture.md) (11), [Palette](Palette.md) (11), [EarthData](EarthData.md) (3), [MapFrame](MapFrame.md) (3), [SavedPlaces](SavedPlaces.md) (2), [TileRaster](TileRaster.md) (2), [EarthSite](EarthSite.md) (1), [MapTiles](MapTiles.md) (1)

**Used by (4):** [FirstHourBench](FirstHourBench.md), [FollowBench](FollowBench.md), [FoundingScreen](FoundingScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 100 | · founding mode (GLB1-B) |
| 374 | FOUNDING MODE (GLB1-B): the founding page's globe, moved here |
| 493 | · the two tiers |
| 601 | · flights |
| 636 | · W, A, S and D (the founding page's, as the map's: MapFrame.keyVelocity()) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 67 | `MenuGlobe.PICK_KM_PX` | `0.3` | How close a pick from the search or Random spot opens: 0.3 km a pixel, the 5 km round the site 33 pixels across. |
| 70 | `MenuGlobe.LEAST_KM_PX` | `5 * World.PLOT_M / 1000.0` | The closest view in founding mode: 150 m a pixel, five plots (the founding globe's closest since spec-earth 2). |
| 73 | `MenuGlobe.NORTH_UP_KM_PX` | `GlobeFrame.HANDOFF_KM * Math.pow(GlobeFrame.ZOOM_STEP, GlobeFrame.ROLL_NOTCHES)` | The widest scale the camera's globe is still north up and never its plane: GlobeFrame.HANDOFF_KM x ZOOM_STEP^ROLL_NOTCHES, 0.75 km a pixel, where its roll starts to ease (GLB1-B: a big canvas's half pixel is under it). |
| 76 | `MenuGlobe.CENTRE_LIGHT` | `.16 +.92 * Math.pow(.77,.8)` | The close ground's light, as paint() gives the disc's centre (a = b = 0, z = 1): the wide pass's, so the handoff does not flash. |
| 78 | `MenuGlobe.COLOURS` | `GlobePicture.colours(false)` |  |
| 79 | `MenuGlobe.RADIUS` | `EarthProj.RADIUS_M / 1000` |  |
| 81 | `MenuGlobe.MOVING_PIXELS` | `640 * 360` | Around the cost of the small founding globe on four workers (GLB1-A notes). |
| 83 | `MenuGlobe.CLOSE_PIXELS` | `500_000` | The close ground at rest is drawn at this many pixels, not the 4,000,000 the globe is: its terrain costs 0.2 microseconds a pixel on 20 cores, so a frame at rest stays under the 150 ms that a drag waits for (GLB1-B's ... |
| 85 | `MenuGlobe.FAR_PIXEL_KM` | `500_000` | The far rule (the wide view below the picture's scale) is drawn at rest at FAR_PIXEL_KM / kmPx pixels, pixels times km a pixel: 500,000 kept a 1920 x 1080 frame between 100 and 340 ms from 0.8 to 2.5 km a pixel on thi... |
| 378 | `MenuGlobe.FOUNDABLE` | `Color.web(Palette.ACCENT_LIGHT), NOT_FOUNDABLE = Color.web(Palette.BAD_SOFT)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 86 | `private final ImageView earth` |  |
| 87 | `private final Region shade` |  |
| 88 | `private final Pane marks` |  |
| 89 | `private final List<Pin> pins` |  |
| 90 | `private final PauseTransition rest` |  |
| 91 | `private final BiConsumer<MenuGlobe, City> choose` |  |
| 92 | `private EarthData data` |  |
| 93 | `private GlobeFrame camera, drawn` |  |
| 94 | `private boolean busy, pending, moving, touched, read` |  |
| 97 | `private double startX, startY, left, fit` |  |
| 98 | `private Transition flight` |  |
| 102 | `private Site site` |  |
| 103 | `private boolean pickable` |  |
| 104 | `private double pressX, pressY` |  |
| 106 | `private double[] closeView` | The view the picture shown was drawn for when it is the close tier's: its centre's latitude and longitude, its full-size km a pixel, and the pixel its centre is at (x, y); null when it is the globe's (drawn). |
| 107 | `private double spotLat` |  |
| 108 | `private final Circle spotDot` |  |
| 109 | `private final Circle siteRing` |  |
| 110 | `private final Line siteAcross` |  |
| 112 | `private boolean keyW, keyA, keyS, keyD` | W, A, S and D held, and when they last turned the view. |
| 113 | `private long keyNanos` |  |
| 115 | `private AnimationTimer keys` | The frames that turn the view while a key is held: made at the first key (an AnimationTimer needs the toolkit, which a harness's window has not started). |
| 683 | `final City city` |  |
| 684 | `final Button name` |  |
| 685 | `final Circle dot` |  |
| 686 | `final Line stem` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 56 | 714 | **type** `final class MenuGlobe extends Pane` | The title screen's Earth. |
| 58 | 7 | **type** `interface Site` | What the founding page lets the globe ask of it. |
| 60 | 1 | `void picked(double lat, double lon)` _(in MenuGlobe.Site)_ | A click on the planet that was not a drag: the place under it, degrees. |
| 63 | 1 | `World.Key key(double lat, double lon)` _(in MenuGlobe.Site)_ | The Earth world a view centred at (lat, lon) is drawn on: the spot's own while the view is centred on it, else the default world's. |
| 96 | 1 | `int pinCount()` |  |

### founding mode (GLB1-B) (lines 100-373)

| line | len | member | says |
|---:|---:|---|---|
| 117 | 92 | `MenuGlobe(List<SavedPlaces.Slot> slots, BiConsumer<MenuGlobe, City> choose)` |  |
| 210 | 3 | `private void face(City city)` |  |
| 214 | 23 | `protected void layoutChildren()` |  |
| 238 | 5 | `private void move()` |  |
| 244 | 39 | `private void request()` |  |
| 284 | 4 | `private void finished()` |  |
| 289 | 18 | `private void show(GlobeFrame view, double[] seen, int[] pixels, int w, int h)` |  |
| 313 | 34 | `private static int[] paint(GlobePicture picture, GlobeFrame view, int w, int h, World.Key key, boolean ground)` | The prototype's light from the upper left, a blue limb, and a dark sea until the first texture is ready. |
| 348 | 3 | `private static int rgb(double r, double g, double b)` |  |
| 352 | 21 | `void fly(City city, Runnable landed)` |  |

### FOUNDING MODE (GLB1-B): the founding page's globe, moved here (lines 374-492)

| line | len | member | says |
|---:|---:|---|---|
| 381 | 18 | `void found(Site now)` | Founding mode on for a page, or off with null: the pins are shown again, and the view no closer than the title lets it be. |
| 401 | 4 | `void pickable(boolean on)` | Whether a click picks a place and the marks show: false on a generated world, which has no Earth to pick on. |
| 407 | 9 | `void marks(double spotLat, double spotLon, double siteLat, double siteLon, double ringKm, boolean foundable)` | The marks of the page's spot and its site (NaN for none): the site's ring has the radius ringKm and is the accent where `foundable`, else the warning. |
| 418 | 5 | `void centre(double lat, double lon, boolean closer)` | The view flown to a place over 520 ms, as fly() does, and (`closer`) to PICK_KM_PX if it is wider than that. |
| 425 | 7 | `void dive(double lat, double lon, Runnable landed)` | Start's dive: the view flown in to a place over 700 ms, down to LEAST_KM_PX, across the handoff into the ground, and `landed` run on the FX thread. |
| 434 | 5 | `double[] latLonAt(double x, double y)` | The place under a point of this pane, through the view the picture shown was drawn for, degrees; null off the planet. |
| 441 | 4 | `double[] at(double lat, double lon)` | Where a place is drawn, in this pane's coordinates; null where it is not seen. |
| 447 | 1 | `double kmPx()` | The camera's scale, km a pixel; NaN before there is one. |
| 450 | 5 | `private double[] drawnAt(double lat, double lon)` | Where a place lies in the picture shown, in its own pixels: through the view it was drawn for; null where it is not seen. |
| 457 | 28 | `private void placeMarks()` | The marks laid through the view last drawn, so they sit on the picture shown in both tiers; none for NaN, off the picture, or while nothing is pickable. |
| 487 | 5 | `private double[] markAt(double lat, double lon)` | A mark's place in this pane: null for NaN, for a place not seen, and for one off the picture. |

### the two tiers (lines 493-600)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 3 | `private double handoff()` | The scale from which the view is drawn through the map's globe: wider is WIDE, closer CLOSE. |
| 501 | 1 | `private boolean isWide()` | Whether the camera is wide: drawn through the map's globe. |
| 504 | 3 | `private double snapped(double km)` | A scale as drawn: close, a whole number of plots a pixel, five at least. |
| 509 | 5 | `private double rulePixels(int width, int height)` | The pixels the far rule is drawn at, at rest: FAR_PIXEL_KM / kmPx; 0 where that leaves its image's km a pixel at the picture's scale or past, where GlobePicture.view() would draw the texture anyway, so the texture is ... |
| 516 | 1 | `private static long plots(double kmPx)` | The plots a pixel of a scale, rounded: what ground() draws at. |
| 519 | 24 | `private void zoom(double x, double y, double by)` | A zoom by a factor (under one closer) at a point of the picture: the point under it stays under it - through the globe while wide, round the view's centre close. |
| 545 | 4 | `private void turn(double x0, double y0, double x1, double y1)` | The view turned by the pointer from (x0, y0) to (x1, y1): the point grabbed stays under it - the globe's drag while wide, the plane round the view's centre slid close. |
| 551 | 7 | `private void slide(double dx, double dy)` | Close, the ground slid by (dx, dy) pixels: the new centre is the point that lay (dx, dy) back from it, on the plane round the old. |
| 560 | 4 | `private static double[] planeLatLonAt(double lat, double lon, double kmPx, double cx, double cy, double px, double py)` | The latitude and longitude at pixel (px, py) of a view of the plane round (lat, lon), km a pixel, whose centre is pixel (cx, cy); null off the planet. |
| 566 | 5 | `private static double[] planeAt(double lat, double lon, double kmPx, double cx, double cy, double atLat, double atLon)` | Where a latitude and longitude lie in that view; null where it is not seen. |
| 580 | 20 | `static int[] ground(World.Key key, double lat0, double lon0, double kmPx, int w, int h)` | The ground close, w x h pixels, a whole number of plots a pixel: the city's own far view (MapTiles.nodeTerrain()) on the Earth world `key` names - centred at (lat0, lon0), the view's centre, so the world's middle plot... |

### flights (lines 601-635)

| line | len | member | says |
|---:|---:|---|---|
| 604 | 25 | `private void travel(double lat, double lon, double toKm, double millis, Runnable landed)` | A flight to a place at a scale: the position by the zoom's own curve (the place keeps its pixel while the scale falls geometrically), the scale geometric, `landed` run at the end. |
| 630 | 5 | `private void endFlight()` |  |

### W, A, S and D (the founding page's, as the map's: MapFrame.keyVelocity()) (lines 636-769)

| line | len | member | says |
|---:|---:|---|---|
| 639 | 17 | `private boolean held(KeyCode code, boolean down)` | A key down or up on the focused globe: true when it was one of the four. |
| 658 | 3 | `private void letGo()` | The focus gone: the keys let go, whose key-ups it would not hear. |
| 663 | 18 | `private void keysFrame()` | A frame of the keys held: the view turned by MapFrame.keyVelocity() over the time since the last - the globe's keyPan() while wide, the ground slid close. |
| 682 | 87 | **type** `private final class Pin` |  |
| 688 | 34 | `Pin(City city, boolean first)` _(in MenuGlobe.Pin)_ |  |
| 723 | 5 | `void hide()` _(in MenuGlobe.Pin)_ |  |
| 729 | 39 | `void place(List<Bounds> labels)` _(in MenuGlobe.Pin)_ |  |

