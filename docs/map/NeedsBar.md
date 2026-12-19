# NeedsBar.java - 307 lines · 14 methods · 7 constants · interface

`ham/citybuildersim/ui/NeedsBar.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The needs sidebar (UX4, 2026-11-30): the city's eleven needs as small circles and words at the window's right edge,
> {@link #WIDTH} px wide over the map - People, Services and the ground, each need a ring that is how far it is met, its
> mark inside, its word and a short figure beside it. A circle's hover is its figure and its line, its click opens its
> page, and the one whose page is open is lit. Under the wide sheet only the circles stand, in the map's gutter.
> 
> <p>WHY. UX1's brief: "the needs as a sidebar of small circles and words (housing, streets and the like)". What was: the
> header's chip with a count, and a drawer to open; and the same need read three ways that disagreed (the drawer, Build's
> rings, the Services rings). Nothing is worked out here: the circles are CityNeeds.rings(), the verdict every other ring
> reads, and this draws them.

**Uses:** [CityNeeds](CityNeeds.md) (26), [BuildAdvice](BuildAdvice.md) (20), [Kept](Kept.md) (17), [Icons](Icons.md) (11), [Palette](Palette.md) (9), [Pieces](Pieces.md) (3), [UserInterface](UserInterface.md) (2), [SummaryScreen](SummaryScreen.md) (2), [Frame](Frame.md) (2), [MapView](MapView.md) (1), [BuildScreen](BuildScreen.md) (1), [PolicyScreen](PolicyScreen.md) (1)

**Used by (7):** [AlertRow](AlertRow.md), [BorrowTicket](BorrowTicket.md), [Frame](Frame.md), [GoalCard](GoalCard.md), [NeedsBench](NeedsBench.md), [PageDock](PageDock.md), [PanelBench](PanelBench.md)

## Sections

| line | section |
|---:|---|
| 208 | · the pages |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 37 | `NeedsBar.WIDTH` | `112` | The bar's width over the map. |
| 40 | `NeedsBar.OFF` | `10` | How far the bar stands off the stage's edges. |
| 43 | `NeedsBar.ROW` | `31` | A row's height: a circle, and its word over its figure. |
| 46 | `NeedsBar.RING` | `24` | A circle's side. |
| 49 | `NeedsBar.STROKE` | `3` | A circle's ring, its stroke. |
| 52 | `NeedsBar.FIGURE` | `9.5` | A figure's size: CityNeeds.FIGURE of Plex Mono's characters are 68 px, what a row leaves beside its circle. |
| 55 | `NeedsBar.MARK` | `11` | The mark inside a circle, its side. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 57 | `private final UserInterface ui` |  |
| 60 | `final VBox box` | The bar: a title and the rows, at the stage's top right. |
| 62 | `private final Kept.Pool pool` |  |
| 65 | `final Map<Circle, Region> rows` | Each circle's row as it is drawn now, for the checks. |
| 68 | `private List<CityNeeds.Ring> rings` | The circles as they were last read. |
| 71 | `private Circle lit` | The circle lit: the one whose page is open; null with none. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 274 | **type** `final class NeedsBar` | The needs sidebar (UX4, 2026-11-30): the city's eleven needs as small circles and words at the window's right edge, {@link #WIDTH} px wide over the map - People, Services and the ground, each need a ring that is how f... |
| 73 | 8 | `NeedsBar(UserInterface ui)` |  |
| 89 | 18 | `void place(MapView map, boolean shown, boolean folded)` | The bar for the frame as it is laid now, with every redraw: read and drawn while it is shown, and set where it stands. |
| 108 | 25 | `private void draw(boolean folded)` |  |
| 135 | 11 | `private static Region line(boolean folded)` | The hairline between two areas. |
| 148 | 39 | `private HBox row(CityNeeds.Ring r, boolean folded)` | One need: its circle and, with the bar whole, its word over its figure. |
| 189 | 1 | `static String tone(CityNeeds.Ring r)` | A circle's colour: its verdict's, as every ring of it. |
| 192 | 15 | `static String mark(Circle c)` | A circle's mark: UX6's icons. |

### the pages (lines 208-307)

| line | len | member | says |
|---:|---:|---|---|
| 211 | 15 | `static CityNeeds.Go door(CityNeeds.Ring r)` | Where a circle goes: its need's own door (CityNeeds' Go), or with nothing asked of it yet the first of its kind's. |
| 228 | 16 | `static String pageWords(CityNeeds.Ring r)` | ...and the page's name, for the hover. |
| 246 | 10 | `void open(Circle c)` | A circle's page opened: Build's on the ring its need is, else its door's as NEEDS YOU opens it. |
| 258 | 1 | `List<CityNeeds.Ring> rings()` | The circles as they were last read, for the checks. |
| 261 | 1 | `Circle lit()` | The circle lit, or null, for the checks. |
| 264 | 30 | `private Circle litNow(List<CityNeeds.Need> all)` | The circle whose page is open: the page its click opens, or the Services pages of its system. |
| 296 | 11 | `private static String category(CityNeeds.Go go)` | The Build category a door opens, or null. |

