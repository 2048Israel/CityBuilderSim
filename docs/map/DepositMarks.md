# DepositMarks.java - 421 lines · 40 methods · 6 constants · model

`ham/citybuildersim/DepositMarks.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The deposits the land office's map marks when it is zoomed far out: which to find for a view, which of them to draw, and the mark each is
> drawn with - what ui/MapView draws its icons by and MapCheck holds, without the toolkit.
> 
> WHY THIS EXISTS (LM1, 2026-11-11; Jerus, 2026-11-02: "i know its for optimization... but that makes it super hard to find resources").
> The map shows a deposit three ways: at L0 the tiles shade its sites; at L1 and L2 a dot a field in and about the city's land and offers
> (MapView.deposits()); and at FAR - an L2 view holding more than MapFrame.NEAR_TILES_MOST tiles, which at the expanded map's size is a
> 2 km scale bar of 70 to 75 px or less, a plot a pixel or less - nothing at all. A player scouting round his city, the very zoom at which
> he looks for iron or oil, saw no deposit until he zoomed in a notch. So at FAR the map draws one small icon a deposit at its centre
> plot, in the resource's colour with its mark in it (Fe, O, St, C, Cu, U, Au): a few dozen to a few hundred draws, never the tiles' shading.
> Finding the deposits asks the world for every cell the view touches, so it is done for a box twice the view (Search) and again only when
> the view leaves it, the scale halves or doubles, or the land changes - a drag or a wheel notch costs the thinning alone; and the
> thinning keeps one icon in each ICON_PX square, the one with the most sites, so a far zoom-out never piles thousands of icons on
> the screen. Past ICON_CELLS_MOST world cells across, the view is wider than a scouting zoom (one to four cells) and no icon is drawn.
> 
> The squares of the thinning are ICON_PX pixels across on the screen but lie on the ground, not on the view (squareOf()): a drag
> moves every deposit and every square with it, so the icons kept do not change while the view pans.

**Uses:** [CityLand](CityLand.md) (28), [Deposit](Deposit.md) (21), [Resource](Resource.md) (14), [World](World.md) (13), [MapFrame](MapFrame.md) (7), [LandMap](LandMap.md) (2)

**Used by (5):** [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MapWaitCheck](MapWaitCheck.md)

## Sections

| line | section |
|---:|---|
| 123 | THE WORLD'S PART READ AWAY FROM THE SCREEN (MWT1, 2026-11-30) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `DepositMarks.ICON_PX` | `12` | An icon's side: 12 px - a disc in the resource's colour with its mark in the caption font, two letters at most, and the width of a thinning square. |
| 32 | `DepositMarks.ICON_CELLS_MOST` | `16` | The widest view that draws icons, in world cells (World.CELL plots, about 61 km): 16 - a city's scouting zoom is one to four cells, and past this the view is a continent and every deposit would be a speck. |
| 35 | `DepositMarks.DEPOSITS_MOST` | `4000` | The most deposits one search holds of each resource: 4,000 (MapView's FIELDS_MOST) - far more than a scouting view holds, and counted by resource so that iron, the commonest by far, never crowds oil or coal out of a w... |
| 38 | `DepositMarks.SEARCH_TIMES` | `2` | The box a search covers is this many times the view's size each way: 2 - a drag of half a screen finds the deposits already in hand. |
| 41 | `DepositMarks.RESCALE_MOST` | `2` | A view whose scale differs from the search's by more than this factor searches again: 2 - zoomed in far enough, the list is mostly off the screen; zoomed out, the box is too small to find all. |
| 44 | `DepositMarks.LIGHT_ABOVE` | `0.5` | A colour whose luminance (Rec. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 149 | `private final World.Key world` |  |
| 150 | `private final boolean old` |  |
| 151 | `private final long key` |  |
| 152 | `private final int x0, y0, across, down` |  |
| 154 | `private List<Cells> hand` | Those in hand when these were asked for, until these are read: what they hold is not read again. |
| 155 | `private CityLand.CellFields[][] of` |  |
| 157 | `private volatile boolean wanted` | Whether they are still wanted: a read begun after they are not is not made. |
| 159 | `private boolean failed` | Whether they came back unread. |
| 219 | `private List<Cells> hand` | Those in hand: those last read; while a replay's move is held (pin()), every one read since. |
| 221 | `private final List<Cells> asked` | Those being read, and those that failed (they stand until the land's key or the box moves, so a file that will not read is not asked for every frame): the last asked for alone, but while a move is held. |
| 222 | `private boolean pinned` |  |
| 299 | `private final Reads reads` |  |
| 300 | `private boolean boxed, have` |  |
| 301 | `private double x0, y0, x1, y1, scale` |  |
| 302 | `private CityLand land` |  |
| 303 | `private long key` |  |
| 304 | `private List<Deposit> found` |  |
| 305 | `private int searches` |  |
| 375 | `private final Reads reads` |  |
| 376 | `private CityLand land` |  |
| 377 | `private boolean have` |  |
| 378 | `private long key` |  |
| 379 | `private List<Deposit> found` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 26 | 396 | **type** `public final class DepositMarks` | The deposits the land office's map marks when it is zoomed far out: which to find for a view, which of them to draw, and the mark each is drawn with - what ui/MapView draws its icons by and MapCheck holds, without the... |
| 46 | 1 | `private DepositMarks()` |  |
| 49 | 12 | `public static String mark(Resource r)` | The mark a resource's icon carries: Iron "Fe", Oil "O", Stone "St", Coal "C", Copper "Cu", Uranium "U", Gold "Au"; empty for forest, which has no fields. |
| 63 | 5 | `public static boolean darkInk(Resource r)` | Whether the mark is written dark (the light colours: stone, uranium, copper) rather than white (iron, oil, coal): by the luminance of Resource.colour(). |
| 70 | 3 | `public static boolean tooWide(double x0, double y0, double x1, double y1)` | Whether a box of plots is wider than ICON_CELLS_MOST cells either way. |
| 75 | 3 | `public static boolean tooWide(MapFrame f)` | ...and whether the view is: the plots it holds across and down, as a box. |
| 84 | 4 | `public static List<Deposit> inBox(CityLand land, double x0, double y0, double x1, double y1)` | Every field of every resource that lies in fields (inFields()) whose centre is in a box of plots, as the city sees them (LandMap.fieldsIn()), resource by resource in Resource's order, at most DEPOSITS_MOST of each; em... |
| 89 | 8 | `private static List<Deposit> find(CityLand land, double x0, double y0, double x1, double y1)` |  |
| 99 | 4 | `public static long squareOf(Deposit d, MapFrame f)` | The thinning's square a deposit's centre falls in on a view's scale, ICON_PX pixels across, on the ground (see the class's note): one number a square. |
| 109 | 13 | `public static List<Deposit> thin(List<Deposit> found, MapFrame f)` | The deposits to draw in a view, from those found: each mapped to the screen through the frame, those whose icon is wholly off the screen left out, and in each square (squareOf()) the one with the most sites kept - on ... |

### THE WORLD'S PART READ AWAY FROM THE SCREEN (MWT1, 2026-11-30) (lines 123-421)

| line | len | member | says |
|---:|---:|---|---|
| 145 | 1 | **type** `public interface Away` | What reads the world away from the screen's thread: runs `world` there, then `back` on the screen's - whether it failed or not - and has the view drawn again. |
| 145 | 1 | `void read(Runnable world, Runnable back)` _(in DepositMarks.Away)_ |  |
| 148 | 67 | **type** `private static final class Cells` | The world's part of a search: each cell's fields under a box, resource by resource. |
| 162 | 11 | `Cells(CityLand land, long key, int[] under, List<Cells> hand)` _(in DepositMarks.Cells)_ | For the cells `under` a box (CityLand.cellsUnder(): a rectangle, row by row), of the city's world, the old world's too where the city holds ground under it; asked while the land's key was `key`. |
| 175 | 16 | `void read()` _(in DepositMarks.Cells)_ | Reads them from the world, in the order a search asks for them: any thread. |
| 193 | 1 | `boolean isRead()` _(in DepositMarks.Cells)_ | Whether read() ran to its end. |
| 195 | 4 | `private CityLand.CellFields inHand(Resource r, int cell)` _(in DepositMarks.Cells)_ |  |
| 201 | 1 | `boolean of(CityLand land)` _(in DepositMarks.Cells)_ | Whether they are this city's world's, the old world's with it where the city holds ground under it. |
| 204 | 4 | `boolean holds(int cell)` _(in DepositMarks.Cells)_ | Whether a cell is among them. |
| 210 | 1 | `boolean hold(CityLand land, int[] under)` _(in DepositMarks.Cells)_ | Whether the cells `under` a box are among them, for this city. |
| 213 | 1 | `CityLand.CellFields fields(Resource r, int cell)` _(in DepositMarks.Cells)_ | A cell's fields, of those read. |
| 217 | 74 | **type** `private static final class Reads` | The cells read for a search, and those asked for: the screen's thread's. |
| 225 | 23 | `boolean under(CityLand land, long key, double x0, double y0, double x1, double y1, Away away)` _(in DepositMarks.Reads)_ | Whether the cells under a box are in hand; else they are asked of `away`, once. |
| 249 | 6 | `private boolean held(CityLand land, int[] under)` _(in DepositMarks.Reads)_ |  |
| 256 | 4 | `private Cells in(CityLand land, int cell)` _(in DepositMarks.Reads)_ |  |
| 261 | 9 | `private void take(Cells got)` _(in DepositMarks.Reads)_ |  |
| 272 | 4 | `private void letGo()` _(in DepositMarks.Reads)_ | None of those asked for is wanted. |
| 278 | 7 | `void pin(boolean on)` _(in DepositMarks.Reads)_ | While on, everything read is held, and everything asked for is wanted; off, the last read alone, and a view asks again for what it wants. |
| 287 | 3 | `List<Deposit> find(CityLand land, Resource r, double bx0, double by0, double bx1, double by1, int most)` _(in DepositMarks.Reads)_ | The fields of a resource in a box as this city sees them: LandMap.fieldsIn(), from the cells in hand (under() said they are). |
| 298 | 74 | **type** `public static final class Search` | The deposits found for a view, kept: a search is made for a box SEARCH_TIMES the view's size and made again only when the view leaves that box, its scale is more than RESCALE_MOST times or under 1/RESCALE_MOST of the ... |
| 308 | 1 | `public List<Deposit> forView(CityLand land, long key, MapFrame f)` _(in DepositMarks.Search)_ | The deposits in the view's box and about it, found afresh only when the view or the land has moved off the last search; empty past ICON_CELLS_MOST cells (nothing is searched). |
| 311 | 30 | `public List<Deposit> forView(CityLand land, long key, MapFrame f, Away away)` _(in DepositMarks.Search)_ | ...with the world read by `away` (null: here): the deposits found last for this city while it is. |
| 343 | 5 | `private static double[] box(MapFrame f)` _(in DepositMarks.Search)_ | The box a search at a view is made for: SEARCH_TIMES the view's, about its middle. |
| 350 | 5 | `public boolean loaded(CityLand land, long key, MapFrame f, Away away)` _(in DepositMarks.Search)_ | Whether the cells a search made at this view would ask of the world are in hand; else they are asked for: a replay's move as it loads. |
| 357 | 1 | `public void pin(boolean on)` _(in DepositMarks.Search)_ | While on (a replay's move held), every cell read stays in hand. |
| 360 | 1 | `public List<Deposit> found()` _(in DepositMarks.Search)_ | The deposits in hand: what forView() last answered. |
| 363 | 1 | `public int searches()` _(in DepositMarks.Search)_ | How many searches it has made. |
| 366 | 5 | `public void forget()` _(in DepositMarks.Search)_ | Forgets the last search (a new game, a replay): the next view searches. |
| 374 | 47 | **type** `public static final class Near` | The deposits in a box about the city's land, kept until the land or its key moves: the dots of the middle views (MapView.deposits()), the world read as Search reads it. |
| 382 | 1 | `public boolean holds(CityLand land, long key)` _(in DepositMarks.Near)_ | Whether the deposits in hand are this city's, found at this key: find() has nothing to do. |
| 385 | 12 | `public List<Deposit> find(CityLand land, long key, double x0, double y0, double x1, double y1, int most, Away away)` _(in DepositMarks.Near)_ | The deposits in a box, at most `most` in all, resource by resource in Resource's order; those found last for this city while the world is read by `away` (null: read here). |
| 399 | 1 | `public void pin(boolean on)` _(in DepositMarks.Near)_ | While on (a replay's move held), every cell read stays in hand. |
| 402 | 1 | `public List<Deposit> found()` _(in DepositMarks.Near)_ | The deposits in hand. |
| 405 | 1 | `public List<Deposit> none(CityLand land, long key)` _(in DepositMarks.Near)_ | Keeps none for this city at this key: where a box is too wide to search. |
| 407 | 6 | `private List<Deposit> keep(CityLand land, long key, List<Deposit> all)` _(in DepositMarks.Near)_ |  |
| 415 | 5 | `public void forget()` _(in DepositMarks.Near)_ | Forgets what was found (a new game, a replay); the world's cells in hand stay. |

