# PlaceBench.java - 407 lines · 47 methods · 3 constants · interface

`ham/citybuildersim/ui/PlaceBench.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> Placing on the map in the real window, for MapHooksCheck 14: a tile picked on Build's page and its card's button pressed, the pointer
> put on the map, and what the ghost says there (UX7).
> 
> <p>WHY BESIDE MapBench. MapBench presses the map's own hooks; this presses Build's page and the kind being placed, on the same window.

**Uses:** [MapView](MapView.md) (8), [PlaceGhost](PlaceGhost.md) (6), [MapTiles](MapTiles.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (3), [MapFrame](MapFrame.md) (3), [World](World.md) (3), [MapBench](MapBench.md) (2), [Frame](Frame.md) (2), [Palette](Palette.md) (2), [BuildingVisual](BuildingVisual.md) (2), [PagePictures](PagePictures.md) (2), [UserInterface](UserInterface.md) (1), [FollowBench](FollowBench.md) (1), [BuildScreen](BuildScreen.md) (1), [BuildAdvice](BuildAdvice.md) (1), [BuildPanel](BuildPanel.md) (1), [Pieces](Pieces.md) (1)

**Used by (1):** [MapHooksCheck](MapHooksCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 24 | `PlaceBench.STEP` | `9` | Between two points of the view the ghost is put on (px). |
| 27 | `PlaceBench.PAINT_MS` | `180_000` | How long the map's worker is given to paint what is in view (ms). |
| 30 | `PlaceBench.FRAME_MS` | `60_000, LOOK_MS = 5` | The longest the map's pulses are waited for to draw what was asked of them, and between two looks (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 35 | `public final MapBench map` |  |
| 36 | `private final UserInterface ui` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 387 | **type** `public final class PlaceBench` | Placing on the map in the real window, for MapHooksCheck 14: a tile picked on Build's page and its card's button pressed, the pointer put on the map, and what the ghost says there (UX7). |
| 33 | 1 | **type** `public interface Want` | What a point of the view is looked for by: the tag's words, and whether it fits there. |
| 33 | 1 | `boolean of(String words, boolean fits)` _(in PlaceBench.Want)_ |  |
| 38 | 4 | `public PlaceBench(MapBench map)` |  |
| 43 | 1 | `private<T> T fx(Callable<T> c) throws Exception` |  |
| 46 | 1 | `public static String placeWords()` | What the page's buttons say, and what the tag does. |
| 47 | 1 | `public static String fitsWords()` |  |
| 50 | 1 | `public String placing() throws Exception` | The kind being placed, or null. |
| 53 | 1 | `public boolean onMap() throws Exception` | Whether the map draws it at the pointer and hands it a click. |
| 56 | 9 | `public void pick(BuildingsTemplate t) throws Exception` | A kind's page opened and its tile picked, as Build's path is pressed. |
| 67 | 10 | `public boolean tile(String name) throws Exception` | A kind's tile on the page clicked; false when the page has none. |
| 78 | 9 | `private static Node tile(Node n, String name)` |  |
| 89 | 10 | `public boolean place() throws Exception` | The card's "Place on the map" pressed, at the page's foot. |
| 100 | 8 | `private static Node button(Node n)` |  |
| 110 | 3 | `public void start(String building) throws Exception` | Started from anywhere, as the console will (UX14); by its name, the city on show's. |
| 113 | 4 | `public void start(BuildingsTemplate t) throws Exception` |  |
| 119 | 10 | `public void painted() throws Exception` | The view once a frame of it as the city now stands is drawn and its tiles are painted. |
| 131 | 1 | `public String words(double sx, double sy) throws Exception` | What the tag says with the pointer at a point of the map. |
| 132 | 1 | `public boolean fits(double sx, double sy) throws Exception` |  |
| 135 | 12 | `public double[] find(Want want) throws Exception` | A point of the map clear of the panel where the tag says what is wanted, or null. |
| 149 | 8 | `public java.util.Map<String, Integer> tags() throws Exception` | What the tag says over the view, each words and how many points: a check's account of a view where what it wants is nowhere. |
| 159 | 10 | `public void hover(double sx, double sy) throws Exception` | The pointer put on a point of the map, as the mouse does. |
| 171 | 1 | `public boolean crosshair() throws Exception` | Whether the pointer is the one a kind is placed by. |
| 174 | 8 | `public void leave() throws Exception` | The pointer taken off the map, as the mouse does. |
| 184 | 10 | `private void frame() throws Exception` | The frame that was asked for, drawn: no draw is owed (MapView.dirty), and the pointer's last move is read (MapView.hoverAt). |
| 196 | 12 | `public void clicks(double sx, double sy, int times) throws Exception` | A point pressed and let go as many times over as a quick hand does it: the window counts the presses, 1, 2 and on, and a release has no count, as a sitting followed fires it (Reenactor.release()). |
| 210 | 4 | `public static int edge(boolean fits)` | The colours its edge is drawn in: where it goes, and where it does not. |
| 216 | 8 | `public double[] boxAt(double sx, double sy) throws Exception` | Its footprint's box on the canvas with the pointer at a point, {left, top, right, bottom}. |
| 226 | 14 | `public double[] room() throws Exception` | The map's room clear of what stands over it: {left, foot, right, and the ticket's left and right, over whose width alone the foot is its top}. |
| 242 | 5 | `public static double[] tagAt(double sx, double sy, double wide, double left, double right, double foot, double[] ticket)` | Where its tag stands with the pointer at a point, {left, top, right, foot}, in a room of a width and a foot with a ticket {left, top, right} at its foot, or null. |
| 249 | 4 | `public void ticket() throws Exception` | The borrow ticket opened over the bare ground, and whether it is out. |
| 253 | 1 | `public boolean ticketOut() throws Exception` |  |
| 256 | 1 | `public String category() throws Exception` | The category Build is on, which its rail button opens. |
| 259 | 11 | `public boolean type(String words) throws Exception` | The card's count on the page's foot typed into, the focus left in it; whether the window says a field is being typed in. |
| 272 | 1 | `public boolean typing() throws Exception` | Whether the focus is in a field. |
| 275 | 10 | `private static Node field(Node n)` | The last field of the page: the card's count at its foot. |
| 288 | 8 | `public void anotherCity() throws Exception` | Another city opened by the player, as a founding and a load that went through begin it (UserInterface.leaveTheLastCity(), anotherCity()). |
| 298 | 6 | `public boolean ofThisCity() throws Exception` | Whether the kind being placed is the city on show's own. |
| 306 | 4 | `public void enter(java.nio.file.Path folder) throws Exception` | A recording entered from the window, and one of its months shown, loaded whole: false when it did not come. |
| 310 | 9 | `public boolean showMonth(int month) throws Exception` |  |
| 321 | 7 | `public Object underRead() throws Exception` | What the map last read under the ghost, the thing itself: the same one from frame to frame while nothing it is read off has moved. |
| 330 | 8 | `public void forgetUnder() throws Exception` | ...and let go, so the next look reads the plots themselves. |
| 340 | 15 | `public boolean[] underNow(Object read) throws Exception` | Whether a reading of underRead()'s is of the map's own tiles, {the map's tiles, as their inputs are now}. |
| 355 | 5 | `private static Object part(Object record, String name) throws Exception` |  |
| 362 | 10 | `public void frames(int n) throws Exception` | Frames drawn with nothing moved. |
| 374 | 6 | `public long[] plotAt(double sx, double sy) throws Exception` | The plot of the plane under a point of the canvas. |
| 382 | 13 | `public boolean groundGone(double sx, double sy) throws Exception` | Every tile's ground let go, and the pointer at a point: whether it says that the map is being drawn, does not fit, and has the ground still not in hand (MWT1). |
| 397 | 1 | `public String typed() throws Exception` | What the card's count has typed in it. |
| 399 | 8 | `private static Canvas canvas(Node n)` |  |

