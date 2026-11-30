# MapHooksCheck.java - 728 lines · 24 methods · 5 constants · harnesses

`ham/citybuildersim/MapHooksCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The map's hooks hold: a click on a building opens its card with its owner told right and the model's own figures, and a page
> that lights its buildings lights those and nothing else (UX5: MapBuildings, CityMap's WHAT STANDS WHERE, ui/MapLit,
> ui/MapCards).
> 
> WHY (UX5, 2026-11-30). UX1's mockups 2, 5 and 9 make the map the pages' ground, so it has to say what stands on it: whose a
> building is, what it does and costs, and where the buildings a page is about are. A card that names the wrong owner, a figure
> worked out in the screen, or an outline on a building that is not of the set says something false of the city in front of the
> player's eyes, and no other harness reads the map against the model.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. WHOSE. Every kind of the catalog is the city's, a sector's or the bank's, by the model's own ownership: a school and a
>      police station the city's, the Strategic Reserve and a sea terminal the city's though a market page builds them, a
>      fabrication shop Manufacturing's, a house the landlords', a bank branch the bank's.
> 
>   2. THE CARD'S FIGURES ARE THE MODEL'S. For every kind: what it does is BuildCard's of one that stands, its posts the
>      template's, its cost BuildCard.runningCost() where its employer offers every post, its counts the building manager's;
>      and a sector's kinds' filled posts add up to the sector's workers.
> 
>   3. WHAT STANDS WHERE IS WHAT THE MAP PAINTS, plot for plot, on a coast with every kind the map can place: every plot the
>      painter gives a building lies in a box of that kind, every box holds a plot of it, and asking for one kind finds no other.
> 
>   4. A CLICK OPENS THE CARD, in the real window, for every kind the city's map draws: its kind, its owner, its figure, its
>      staff and its cost as the getters have them, beside the building and inside the view, the building outlined.
> 
>   5. THE CARD CLOSES on Esc (which opens no menu), on its ×, on a click on no building, with the land office's tools, when
>      its building is pulled down, and with another city; another building's click replaces it; a month keeps it, sets its
>      figures and keeps the view; its link opens its page.
> 
>   6. A SET LIT IS LIT AND NOTHING ELSE. The buildings outlined are every one of the set in view and no other, and the canvas
>      differs from the same view unlit inside their outlines alone; far out, the districts that hold any are tinted; put out,
>      the picture is the one before.
> 
>   7. A PAGE LIGHTS ITS BUILDINGS. A business's books in the panel light its works while the page is up; laid wide, "On the
>      map" brings the map forward with them lit and a legend that leads back; a system's page, the infrastructure's and Build's
>      order light theirs; a page about no building lights nothing and has no such button; Esc puts a set lit by hand out.
> 
>   8. A NEED LIGHTS THE KINDS THAT ANSWER IT, and no district is tinted by it (the model has no need's figure by district).
> 
>   9. THE KEY FOLDS TO ITS DOOR by the zoom, from its own head too.

**Uses:** [CityMap](CityMap.md) (39), [MapBuildings](MapBuildings.md) (36), [MapBench](MapBench.md) (35), [World](World.md) (23), [BuildingsTemplate](BuildingsTemplate.md) (15), [Game](Game.md) (14), [CityNeeds](CityNeeds.md) (11), [BuildingVisual](BuildingVisual.md) (6), [TilePainter](TilePainter.md) (6), [FrameBench](FrameBench.md) (4), [Sectors](Sectors.md) (4), [BuildCard](BuildCard.md) (4), [MapCheck](MapCheck.md) (4), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [FollowBench](FollowBench.md) (2), [BuildingManager](BuildingManager.md) (2), [LandMap](LandMap.md) (2), [JobType](JobType.md) (2), [Sector](Sector.md) (2), [Founding](Founding.md) (2), [BuildAdvice](BuildAdvice.md) (2), [LongPlaytest](LongPlaytest.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [NewUnit](NewUnit.md) (1), [BuildingCatalog](BuildingCatalog.md) (1), [BuildingLook](BuildingLook.md) (1), [FrameCheck](FrameCheck.md) (1), [MapFrame](MapFrame.md) (1), [Ports](Ports.md) (1)

## Sections

| line | section |
|---:|---|
| 164 | · 1 and 2: the model |
| 243 | · 3: the map against the painter |
| 343 | · 4 and 5: the card in the window |
| 498 | · 6: a set lit |
| 609 | · 7: what a page lights |
| 677 | · 8 and 9 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 69 | `MapHooksCheck.GROUND` | `2 * World.DISTRICT, GROUND_FROM = World.DISTRICT` | The ground bought for the town's kinds: a square of twice GROUND plots a side, from GROUND_FROM plots east of its middle. |
| 72 | `MapHooksCheck.OUTLINE_PX` | `4` | How far past a lit building's box its outline may draw, in pixels: the stroke, and a pixel's blending. |
| 75 | `MapHooksCheck.MIDDLE` | `2, FAR = 0.02` | The middle view's scale and the far one's, in pixels a plot. |
| 78 | `MapHooksCheck.PAINTED_LEAST` | `150, CLICKED_LEAST = 100` | The least kinds the coast's map has to paint for section 3, and the young town's ground has to hold for section 4. |
| 81 | `MapHooksCheck.IDLE_MS` | `8000` | How long the map is given to stop drawing before its picture is taken (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |
| 59 | `static PrintStream out` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 56 | 673 | **type** `public class MapHooksCheck` | The map's hooks hold: a click on a building opens its card with its owner told right and the model's own figures, and a page that lights its buildings lights those and nothing else (UX5: MapBuildings, CityMap's WHAT S... |
| 61 | 1 | `static void check(String label, boolean ok)` |  |
| 63 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 83 | 15 | `public static void main(String[] args) throws Exception` |  |
| 100 | 1 | **type** `interface Act<T>` | Run with the game's own lines to the console kept out of the check's. |
| 100 | 1 | `T run() throws Exception` _(in MapHooksCheck.Act)_ |  |
| 102 | 9 | `static<T> T quiet(Act<T> a) throws Exception` |  |
| 112 | 4 | `static BuildingsTemplate kind(Game g, String name)` |  |
| 117 | 46 | `static void run() throws Exception` |  |

### 1 and 2: the model (lines 164-242)

| line | len | member | says |
|---:|---:|---|---|
| 166 | 25 | `static void whose(Game g)` |  |
| 192 | 50 | `static void figures(Game g)` |  |

### 3: the map against the painter (lines 243-342)

| line | len | member | says |
|---:|---:|---|---|
| 245 | 97 | `static void whatStandsWhere()` |  |

### 4 and 5: the card in the window (lines 343-497)

| line | len | member | says |
|---:|---:|---|---|
| 345 | 3 | `static boolean inside(double[] inner, double[] view)` |  |
| 350 | 3 | `static boolean clear(double[] card, double[] b)` | Whether a card's box {x, y, w, h} and a building's {left, top, right, bottom} have no point in common. |
| 355 | 8 | `static List<CityMap.Standing> oneOfEach(Game g, MapBench b) throws Exception` | One building of each kind the city's map draws. |
| 364 | 1 | `static BuildingsTemplate template(Game g, int type)` |  |
| 366 | 46 | `static void clicks(Game g, MapBench b) throws Exception` |  |
| 414 | 13 | `static boolean openOn(Game g, MapBench b, String name) throws Exception` | The card of a kind opened by a click; whether it opened. |
| 428 | 69 | `static void closes(Game g, MapBench b) throws Exception` |  |

### 6: a set lit (lines 498-608)

| line | len | member | says |
|---:|---:|---|---|
| 500 | 4 | `static boolean of(MapBuildings.Lit set, List<CityMap.Standing> seen)` |  |
| 506 | 5 | `static Set<CityMap.Standing> inView(MapBench b, MapBuildings.Lit set) throws Exception` | The buildings of a set whose boxes are in the view. |
| 513 | 15 | `static CityMap.Standing carried(Game g, MapBench b) throws Exception` | A building in the plan of a district that counts none of its kind, or null. |
| 529 | 79 | `static void lit(Game g, MapBench b) throws Exception` |  |

### 7: what a page lights (lines 609-676)

| line | len | member | says |
|---:|---:|---|---|
| 611 | 65 | `static void pages(Game g, MapBench b) throws Exception` |  |

### 8 and 9 (lines 677-728)

| line | len | member | says |
|---:|---:|---|---|
| 679 | 35 | `static void needs(Game g, MapBench b) throws Exception` |  |
| 715 | 13 | `static void key(MapBench b) throws Exception` |  |

