# MenuGlobe.java - 924 lines · 56 methods · 13 constants · interface

`ham/citybuildersim/ui/MenuGlobe.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Uses:** [World](World.md) (16), [Palette](Palette.md) (14), [EarthProj](EarthProj.md) (13), [GlobeFrame](GlobeFrame.md) (12), [GlobePicture](GlobePicture.md) (11), [EarthData](EarthData.md) (3), [MapFrame](MapFrame.md) (3), [SavedPlaces](SavedPlaces.md) (2), [TileRaster](TileRaster.md) (2), [EarthSite](EarthSite.md) (1), [MapTiles](MapTiles.md) (1)

**Used by (6):** [FirstHourBench](FirstHourBench.md), [FollowBench](FollowBench.md), [FoundingScreen](FoundingScreen.md), [OpeningBench](OpeningBench.md), [PagePictures](PagePictures.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 116 | · founding mode (GLB1-B) |
| 416 | FOUNDING MODE (GLB1-B): the founding page's globe, moved here |
| 592 | · the two tiers |
| 755 | · flights |
| 791 | · W, A, S and D (the founding page's, as the map's: MapFrame.keyVelocity()) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 74 | `MenuGlobe.PICK_KM_PX` | `0.3` | How close a pick from the search or Random spot opens: 0.3 km a pixel, the 5 km round the site 33 pixels across. |
| 77 | `MenuGlobe.LEAST_KM_PX` | `5 * World.PLOT_M / 1000.0` | The closest view in founding mode: 150 m a pixel, five plots (the founding globe's closest since spec-earth 2). |
| 80 | `MenuGlobe.NORTH_UP_KM_PX` | `GlobeFrame.HANDOFF_KM * Math.pow(GlobeFrame.ZOOM_STEP, GlobeFrame.ROLL_NOTCHES)` | The widest scale the camera's globe is still north up and never its plane: GlobeFrame.HANDOFF_KM x ZOOM_STEP^ROLL_NOTCHES, 0.75 km a pixel, where its roll starts to ease (GLB1-B: a big canvas's half pixel is under it). |
| 83 | `MenuGlobe.CENTRE_LIGHT` | `.16 +.92 * Math.pow(.77,.8)` | The close ground's light, as paint() gives the disc's centre (a = b = 0, z = 1): the wide pass's, so the handoff does not flash. |
| 86 | `MenuGlobe.NOTCH` | `40` | What a notch of the wheel scrolls, deltaY, as the platform gives it: a + or - button or key zooms by two of them, as main's founding globe's did. |
| 89 | `MenuGlobe.WHEEL_DIVISOR` | `220` | The wheel zooms by e to the deltaY over this, so a notch is a zoom of 1.2. |
| 92 | `MenuGlobe.ZOOMS_MARGIN` | `8` | The zoom buttons' gap from the pane's top and right edges, as main's founding globe had it. |
| 94 | `MenuGlobe.COLOURS` | `GlobePicture.colours(false)` |  |
| 95 | `MenuGlobe.RADIUS` | `EarthProj.RADIUS_M / 1000` |  |
| 97 | `MenuGlobe.MOVING_PIXELS` | `640 * 360` | Around the cost of the small founding globe on four workers (GLB1-A notes). |
| 99 | `MenuGlobe.CLOSE_PIXELS` | `500_000` | The close ground at rest is drawn at this many pixels, not the 4,000,000 the globe is: its terrain costs 0.2 microseconds a pixel on 20 cores, so a frame at rest stays under the 150 ms that a drag waits for (GLB1-B's ... |
| 101 | `MenuGlobe.FAR_PIXEL_KM` | `500_000` | The far rule (the wide view below the picture's scale) is drawn at rest at FAR_PIXEL_KM / kmPx pixels, pixels times km a pixel: 500,000 kept a 1920 x 1080 frame between 100 and 340 ms from 0.8 to 2.5 km a pixel on thi... |
| 420 | `MenuGlobe.FOUNDABLE` | `Color.web(Palette.ACCENT_LIGHT), NOT_FOUNDABLE = Color.web(Palette.BAD_SOFT)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 102 | `private final ImageView earth` |  |
| 103 | `private final Region shade` |  |
| 104 | `private final Pane marks` |  |
| 105 | `private final List<Pin> pins` |  |
| 106 | `private final PauseTransition rest` |  |
| 107 | `private final BiConsumer<MenuGlobe, City> choose` |  |
| 108 | `private EarthData data` |  |
| 109 | `private GlobeFrame camera, drawn` |  |
| 110 | `private boolean busy, pending, moving, touched, read` |  |
| 113 | `private double startX, startY, left, fit` |  |
| 114 | `private Transition flight` |  |
| 118 | `private Site site` |  |
| 119 | `private boolean pickable` |  |
| 121 | `private boolean locked` | The page's spot stands and the globe is to look at (step 2, the dive): a click picks nothing. |
| 123 | `private boolean diving` | The page's dive is under way, and what to run if it ends without landing. |
| 124 | `private Runnable diveLost` |  |
| 125 | `private double pressX, pressY` |  |
| 127 | `private double[] closeView` | The view the picture shown was drawn for when it is the close tier's: its centre's latitude and longitude, its full-size km a pixel, and the pixel its centre is at (x, y); null when it is the globe's (drawn). |
| 129 | `private World.Key askedKey, shownKey` | The world the page named for the last picture asked for, and for the picture on show (null where none was: the globe at the title, a far view the texture draws). |
| 130 | `private double spotLat` |  |
| 131 | `private final Circle spotDot` |  |
| 132 | `private final Circle siteRing` |  |
| 133 | `private final Line siteAcross` |  |
| 135 | `private boolean keyW, keyA, keyS, keyD` | W, A, S and D held, and when they last turned the view. |
| 136 | `private long keyNanos` |  |
| 138 | `private AnimationTimer keys` | The frames that turn the view while a key is held: made at the first key (an AnimationTimer needs the toolkit, which a harness's window has not started). |
| 140 | `private final VBox zooms` | The + and - buttons, in the pane only while the page's globe is this one (found()), and the keys that zoom, heard on the scene while it is. |
| 141 | `private final EventHandler<KeyEvent> zoomKeys` |  |
| 145 | `private Scene keyScene` |  |
| 838 | `final City city` |  |
| 839 | `final Button name` |  |
| 840 | `final Circle dot` |  |
| 841 | `final Line stem` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 63 | 862 | **type** `final class MenuGlobe extends Pane` | The title screen's Earth. |
| 65 | 7 | **type** `interface Site` | What the founding page lets the globe ask of it. |
| 67 | 1 | `void picked(double lat, double lon)` _(in MenuGlobe.Site)_ | A click on the planet that was not a drag: the place under it, degrees. |
| 70 | 1 | `World.Key key(double lat, double lon)` _(in MenuGlobe.Site)_ | The Earth world a view centred at (lat, lon) is drawn on: the spot's own while the view is centred on it, else the default world's. |
| 112 | 1 | `int pinCount()` |  |

### founding mode (GLB1-B) (lines 116-415)

| line | len | member | says |
|---:|---:|---|---|
| 147 | 97 | `MenuGlobe(List<SavedPlaces.Slot> slots, BiConsumer<MenuGlobe, City> choose)` |  |
| 245 | 3 | `private void face(City city)` |  |
| 249 | 28 | `protected void layoutChildren()` |  |
| 278 | 5 | `private void move()` |  |
| 284 | 40 | `private void request()` |  |
| 325 | 4 | `private void finished()` |  |
| 330 | 19 | `private void show(GlobeFrame view, double[] seen, World.Key key, int[] pixels, int w, int h)` |  |
| 355 | 34 | `private static int[] paint(GlobePicture picture, GlobeFrame view, int w, int h, World.Key key, boolean ground)` | The prototype's light from the upper left, a blue limb, and a dark sea until the first texture is ready. |
| 390 | 3 | `private static int rgb(double r, double g, double b)` |  |
| 394 | 21 | `void fly(City city, Runnable landed)` |  |

### FOUNDING MODE (GLB1-B): the founding page's globe, moved here (lines 416-591)

| line | len | member | says |
|---:|---:|---|---|
| 423 | 23 | `void found(Site now)` | Founding mode on for a page, or off with null: the pins are shown again, and the view no closer than the title lets it be. |
| 448 | 5 | `void pickable(boolean on)` | Whether a click picks a place and the marks show: false on a generated world, which has no Earth to pick on. |
| 455 | 4 | `void rekey()` | The page's world may have changed (a seed typed, rolled): the ground is drawn again if the view is now on another world than the last picture was asked for (REV-GLB1-B round 1, 5). |
| 461 | 10 | `void marks(double spotLat, double spotLon, double siteLat, double siteLon, double ringKm, boolean foundable)` | The marks of the page's spot and its site (NaN for none): the site's ring has the radius ringKm and is the accent where `foundable`, else the warning. |
| 473 | 5 | `void centre(double lat, double lon, boolean closer)` | The view flown to a place over 520 ms, as fly() does, and (`closer`) to PICK_KM_PX if it is wider than that. |
| 484 | 14 | `void dive(double lat, double lon, Runnable landed, Runnable lost)` | Start's dive: the view flown in to a place over 700 ms, down to LEAST_KM_PX, across the handoff into the ground, and `landed` run on the FX thread - or, when the dive ends without landing (its flight stopped, the glob... |
| 500 | 7 | `private void diveLost()` | Lets the page know its dive ended without landing. |
| 509 | 1 | `void lock(boolean on)` | The page's spot stands and the globe is to look at (step 2, the dive): a click picks nothing while it is locked. |
| 516 | 8 | `double[] latLonAt(double x, double y)` | The place under a point of this pane, through the picture on show, degrees; null off the planet, and outside the picture, where no ground is on show (REV-GLB1-B round 1, 10). |
| 526 | 1 | `private double stretchX()` | How far the picture on show is stretched across and down to fill the camera's size now: 1 once the picture is the size's own. |
| 528 | 1 | `private double stretchY()` |  |
| 531 | 4 | `double[] at(double lat, double lon)` | Where a place is drawn, in this pane's coordinates; null where it is not seen. |
| 537 | 1 | `double kmPx()` | The camera's scale, km a pixel; NaN before there is one. |
| 540 | 1 | `double widest()` | The widest scale the camera has, km a pixel (the whole planet in its picture); NaN before there is one. |
| 543 | 1 | `World.Key shownKey()` | The world the picture on show was drawn on, as the page named it; null where it named none. |
| 546 | 1 | `boolean flying()` | Whether a flight (a centring or the dive) is under way. |
| 549 | 5 | `private double[] drawnAt(double lat, double lon)` | Where a place lies in the picture shown, in its own pixels: through the view it was drawn for; null where it is not seen. |
| 556 | 28 | `private void placeMarks()` | The marks laid through the view last drawn, so they sit on the picture shown in both tiers; none for NaN, off the picture, or while nothing is pickable. |
| 586 | 5 | `private double[] markAt(double lat, double lon)` | A mark's place in this pane: null for NaN, for a place not seen, and for one off the picture. |

### the two tiers (lines 592-754)

| line | len | member | says |
|---:|---:|---|---|
| 595 | 3 | `private double handoff()` | The scale from which the view is drawn through the map's globe: wider is WIDE, closer CLOSE. |
| 600 | 1 | `private boolean isWide()` | Whether the camera is wide: drawn through the map's globe. |
| 603 | 3 | `private double snapped(double km)` | A scale as drawn: close, a whole number of plots a pixel, five at least. |
| 608 | 5 | `private double rulePixels(int width, int height)` | The pixels the far rule is drawn at, at rest: FAR_PIXEL_KM / kmPx; 0 where that leaves its image's km a pixel at the picture's scale or past, where GlobePicture.view() would draw the texture anyway, so the texture is ... |
| 615 | 1 | `private static long plots(double kmPx)` | The plots a pixel of a scale, rounded: what ground() draws at. |
| 621 | 28 | `private void zoom(double x, double y, double by, boolean centred)` | A zoom by a factor (under one closer) at a point of the picture: the point under it stays under it - through the globe while wide, round the view's centre close - or, `centred`, on the view's centre, which stays the c... |
| 654 | 7 | `private boolean wheel(double x, double y, double deltaY, boolean centred)` | The wheel's zoom by a scroll of deltaY (positive closer) at a point of this pane, or `centred` on the view's centre: bounded by the closest and the widest view the page lets it be. |
| 663 | 3 | `private void step(int steps)` | A + (positive) or - button or key: two wheel notches a step, on the view's centre, bounded as the wheel is. |
| 668 | 10 | `private boolean zoomKey(KeyCode code)` | A key of the zoom - + (also =, and the numpad's) closer, - (and the numpad's) wider; whether the key was one. |
| 680 | 7 | `private void listenKeys()` | The keys of the zoom heard on the scene while this is the founding page's globe, and on none else: the page has them as well as the globe. |
| 689 | 8 | `private static Button zoomButton(String words, String tip)` | A zoom button as main's founding globe had it. |
| 699 | 4 | `private void turn(double x0, double y0, double x1, double y1)` | The view turned by the pointer from (x0, y0) to (x1, y1): the point grabbed stays under it - the globe's drag while wide, the plane round the view's centre slid close. |
| 705 | 7 | `private void slide(double dx, double dy)` | Close, the ground slid by (dx, dy) pixels: the new centre is the point that lay (dx, dy) back from it, on the plane round the old. |
| 714 | 4 | `private static double[] planeLatLonAt(double lat, double lon, double kmPx, double cx, double cy, double px, double py)` | The latitude and longitude at pixel (px, py) of a view of the plane round (lat, lon), km a pixel, whose centre is pixel (cx, cy); null off the planet. |
| 720 | 5 | `private static double[] planeAt(double lat, double lon, double kmPx, double cx, double cy, double atLat, double atLon)` | Where a latitude and longitude lie in that view; null where it is not seen. |
| 734 | 20 | `static int[] ground(World.Key key, double lat0, double lon0, double kmPx, int w, int h)` | The ground close, w x h pixels, a whole number of plots a pixel: the city's own far view (MapTiles.nodeTerrain()) on the Earth world `key` names - centred at (lat0, lon0), the view's centre, so the world's middle plot... |

### flights (lines 755-790)

| line | len | member | says |
|---:|---:|---|---|
| 758 | 25 | `private void travel(double lat, double lon, double toKm, double millis, Runnable landed)` | A flight to a place at a scale: the position by the zoom's own curve (the place keeps its pixel while the scale falls geometrically), the scale geometric, `landed` run at the end. |
| 784 | 6 | `private void endFlight()` |  |

### W, A, S and D (the founding page's, as the map's: MapFrame.keyVelocity()) (lines 791-924)

| line | len | member | says |
|---:|---:|---|---|
| 794 | 17 | `private boolean held(KeyCode code, boolean down)` | A key down or up on the focused globe: true when it was one of the four. |
| 813 | 3 | `private void letGo()` | The focus gone: the keys let go, whose key-ups it would not hear. |
| 818 | 18 | `private void keysFrame()` | A frame of the keys held: the view turned by MapFrame.keyVelocity() over the time since the last - the globe's keyPan() while wide, the ground slid close. |
| 837 | 87 | **type** `private final class Pin` |  |
| 843 | 34 | `Pin(City city, boolean first)` _(in MenuGlobe.Pin)_ |  |
| 878 | 5 | `void hide()` _(in MenuGlobe.Pin)_ |  |
| 884 | 39 | `void place(List<Bounds> labels)` _(in MenuGlobe.Pin)_ |  |

