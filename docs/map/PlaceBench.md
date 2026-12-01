# PlaceBench.java - 168 lines · 21 methods · 2 constants · interface

`ham/citybuildersim/ui/PlaceBench.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> Placing on the map in the real window, for MapHooksCheck 14: a tile picked on Build's page and its card's button pressed, the pointer
> put on the map, and what the ghost says there (UX7).
> 
> <p>WHY BESIDE MapBench. MapBench presses the map's own hooks; this presses Build's page and the kind being placed, on the same window.

**Uses:** [MapBench](MapBench.md) (2), [PlaceGhost](PlaceGhost.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [UserInterface](UserInterface.md) (1), [FollowBench](FollowBench.md) (1), [BuildScreen](BuildScreen.md) (1), [BuildAdvice](BuildAdvice.md) (1), [BuildPanel](BuildPanel.md) (1), [Pieces](Pieces.md) (1), [MapFrame](MapFrame.md) (1), [Frame](Frame.md) (1)

**Used by (1):** [MapHooksCheck](MapHooksCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 24 | `PlaceBench.STEP` | `9` | Between two points of the view the ghost is put on (px). |
| 27 | `PlaceBench.PAINT_MS` | `180_000` | How long the map's worker is given to paint what is in view (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 32 | `public final MapBench map` |  |
| 33 | `private final UserInterface ui` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 148 | **type** `public final class PlaceBench` | Placing on the map in the real window, for MapHooksCheck 14: a tile picked on Build's page and its card's button pressed, the pointer put on the map, and what the ghost says there (UX7). |
| 30 | 1 | **type** `public interface Want` | What a point of the view is looked for by: the tag's words, and whether it fits there. |
| 30 | 1 | `boolean of(String words, boolean fits)` _(in PlaceBench.Want)_ |  |
| 35 | 4 | `public PlaceBench(MapBench map)` |  |
| 40 | 1 | `private<T> T fx(Callable<T> c) throws Exception` |  |
| 43 | 1 | `public static String placeWords()` | What the page's buttons say, and what the tag does. |
| 44 | 1 | `public static String fitsWords()` |  |
| 47 | 1 | `public String placing() throws Exception` | The kind being placed, or null. |
| 50 | 1 | `public boolean onMap() throws Exception` | Whether the map draws it at the pointer and hands it a click. |
| 53 | 9 | `public void pick(BuildingsTemplate t) throws Exception` | A kind's page opened and its tile picked, as Build's path is pressed. |
| 64 | 10 | `public boolean tile(String name) throws Exception` | A kind's tile on the page clicked; false when the page has none. |
| 75 | 9 | `private static Node tile(Node n, String name)` |  |
| 86 | 10 | `public boolean place() throws Exception` | The card's "Place on the map" pressed, at the page's foot. |
| 97 | 8 | `private static Node button(Node n)` |  |
| 107 | 4 | `public void start(BuildingsTemplate t) throws Exception` | Started from anywhere, as the console will (UX14). |
| 113 | 3 | `public void painted() throws Exception` | The view once its tiles are painted. |
| 118 | 1 | `public String words(double sx, double sy) throws Exception` | What the tag says with the pointer at a point of the map. |
| 119 | 1 | `public boolean fits(double sx, double sy) throws Exception` |  |
| 122 | 12 | `public double[] find(Want want) throws Exception` | A point of the map clear of the panel where the tag says what is wanted, or null. |
| 136 | 8 | `public java.util.Map<String, Integer> tags() throws Exception` | What the tag says over the view, each words and how many points: a check's account of a view where what it wants is nowhere. |
| 146 | 10 | `public void hover(double sx, double sy) throws Exception` | The pointer put on a point of the map, as the mouse does. |
| 158 | 1 | `public boolean crosshair() throws Exception` | Whether the pointer is the one a kind is placed by. |
| 160 | 8 | `private static Canvas canvas(Node n)` |  |

