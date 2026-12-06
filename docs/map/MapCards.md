# MapCards.java - 556 lines · 32 methods · 4 constants · interface

`ham/citybuildersim/ui/MapCards.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> What stands over the map on the ground (UX5): the small card of the building clicked, beside it, and the legend of the
> buildings a page has lit, at the map's top left under the alert row.
> 
> <p>WHY. UX1's study (docs/queue/UX1-notes.md, mockups 2, 5 and 9): the map is the ground of every screen, so a click on it
> should say what was clicked, and a page about some of the city's buildings should show where they are. Frame lays the pages;
> this holds what is the map's own - which building's card is open and which set is lit - and draws both kept (Kept), so a
> month sets their figures and moves neither.
> 
> <p>THE CARD is the plain ground's: with the land office's tools a click is its offers'. It follows its building as the map is
> moved, hides while the building is off the view, and is put away by Esc, its ×, a click on no building, another city, the
> office's tools and a replay's picture alone. Its figures are MapBuildings.card()'s.
> 
> <p>THE LIT SET is the page's on show: in the panel it lights while the page is open. Every page opens wide today (Frame), over
> the map, so a page with a set has "On the map" on its path line: the map comes forward with the set lit and the legend leads
> back to the page. Esc, the legend's × or another page puts it away.

**Uses:** [Palette](Palette.md) (54), [Kept](Kept.md) (53), [MapBuildings](MapBuildings.md) (34), [BuildAdvice](BuildAdvice.md) (15), [Money](Money.md) (9), [Pieces](Pieces.md) (6), [ServicesScreen](ServicesScreen.md) (5), [BuildCard](BuildCard.md) (5), [AlertRow](AlertRow.md) (4), [CityMap](CityMap.md) (4), [MapView](MapView.md) (4), [UserInterface](UserInterface.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Sector](Sector.md) (2), [Ports](Ports.md) (2), [Frame](Frame.md) (2), [BuildingLook](BuildingLook.md) (2), [CityNeeds](CityNeeds.md) (1), [Game](Game.md) (1), [MapFrame](MapFrame.md) (1), [MapLit](MapLit.md) (1), [BuildScreen](BuildScreen.md) (1), [SectorScreen](SectorScreen.md) (1), [BankScreen](BankScreen.md) (1)

**Used by (3):** [Frame](Frame.md), [MapBench](MapBench.md), [MapLenses](MapLenses.md)

## Sections

| line | section |
|---:|---|
| 101 | THE STATE |
| 190 | WHAT A PAGE LIGHTS |
| 263 | LAID WITH THE FRAME |
| 333 | THE CARD |
| 470 | THE LIT SET'S LEGEND |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 46 | `MapCards.CARD_WIDTH` | `264, LEGEND_WIDTH = 224` | The card's width, and the lit legend's. |
| 49 | `MapCards.CARD_GAP` | `12, EDGE = 8` | How far off its building the card stands, and how near the view's edge it comes. |
| 52 | `MapCards.TOP` | `AlertRow.TOP + AlertRow.MARK + AlertRow.GAP` | How far down the ground both boxes keep clear: the alert row's band (AlertRow), held with no alert up too, so one that comes or goes moves neither. |
| 55 | `MapCards.LEGEND_ROWS` | `6` | The most kinds the lit legend names: the rest are counted on a line. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 57 | `private final UserInterface ui` |  |
| 60 | `final VBox card` | The two boxes, laid by hand in the map's pane (MapView.buildPane()): made once, their contents drawn kept. |
| 62 | `final Kept.Pool cardPool` |  |
| 65 | `private CityMap.Standing open` | The building whose card is open, or null. |
| 68 | `private Supplier<MapBuildings.Lit> held` | The set lit by hand: read again at every draw, so its counts are this month's; and the words and the way back to the page that asked. |
| 69 | `private String backWords` |  |
| 70 | `private Runnable back` |  |
| 73 | `private MapBuildings.Lit lit` | What is lit now, or null. |
| 76 | `private double left` | Where the map's own part of the ground starts, beside the panel: what both boxes stand clear of. |
| 79 | `private MapView hooked` | The map the hooks were put on. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 43 | 514 | **type** `final class MapCards` | What stands over the map on the ground (UX5): the small card of the building clicked, beside it, and the legend of the buildings a page has lit, at the map's top left under the alert row. |
| 81 | 13 | `MapCards(UserInterface ui)` |  |
| 95 | 5 | `private static void width(Region r, double w)` |  |

### THE STATE (lines 101-189)

| line | len | member | says |
|---:|---:|---|---|
| 106 | 1 | `CityMap.Standing opened()` | The building whose card is open, or null. |
| 109 | 1 | `MapBuildings.Lit lit()` | What is lit, or null. |
| 112 | 4 | `void clicked(CityMap.Standing s)` | A click on the plain ground: a building's card, or none. |
| 118 | 5 | `void close()` | The card closed. |
| 125 | 9 | `private boolean escape()` | Esc on the plain ground: the card closes, else a set lit by hand goes out; false with none. |
| 136 | 9 | `void light(Supplier<MapBuildings.Lit> set, String words, Runnable backTo)` | Lights a set on the ground by hand: the map comes forward with it, and its legend leads back to what asked. |
| 147 | 5 | `boolean lightNeed(CityNeeds.Need need)` | Lights what would answer a need (the sidebar's, UX4): the model has no need's figure by district, so no district is tinted (MapBuildings.need()). |
| 154 | 3 | `void relight()` | (UXM1) The page's set read again where the frame stands, with nothing else redrawn: a row under the pointer lights the map, or leaves it. |
| 159 | 6 | `void putOut()` | The set lit by hand put out. |
| 167 | 8 | `void redrawn()` | A replay's other month of the same city (UserInterface.replayAnotherMonth()): what is open and lit stands, on nodes of the new month's. |
| 177 | 12 | `void forget()` | Another city: nothing of the last one's is open or lit. |

### WHAT A PAGE LIGHTS (lines 190-262)

| line | len | member | says |
|---:|---:|---|---|
| 195 | 39 | `MapBuildings.Lit pageSet()` | The set of the page on show, or null where it is about no building: a business's works, a system's kinds, the lines' and ports', the kind picked on Build and those on its order. |
| 236 | 10 | `private static List<BuildAdvice.Measure> measures(String area, String page)` | The measures a system's page is about - every one of the system's with no page given - by the page that explains each (ServicesScreen.pageFor()). |
| 248 | 4 | `boolean pageLights()` | Whether the page on show has buildings to show on the map: what "On the map" stands on the path line for. |
| 254 | 8 | `void showPage(Frame.Crumb here)` | "On the map" pressed: the page's set lit on the ground, the legend leading back to the level the page is at. |

### LAID WITH THE FRAME (lines 263-332)

| line | len | member | says |
|---:|---:|---|---|
| 268 | 20 | `void place(String mode)` | With the frame at every draw: what is lit for the mode it is laid in, and both boxes drawn for this month. |
| 289 | 1 | `private boolean filming()` |  |
| 291 | 15 | `private void draw()` |  |
| 308 | 24 | `private void follow()` | Both boxes where they stand in the frame drawn last: the card beside its building, the legend at the map's top left under the alert row. |

### THE CARD (lines 333-469)

| line | len | member | says |
|---:|---:|---|---|
| 337 | 1 | `private static String ownerColour(MapBuildings.Owner o)` |  |
| 340 | 7 | `static String ownerWords(MapBuildings.Card c)` | Whose it is, as the card says it: the city's, a sector's by its name, or the bank's. |
| 349 | 3 | `static String figureWords(BuildCard.Figures f)` | The figure the card gives for what it does, in the words Build's card gives it in (BuildScreen.heroRow()). |
| 353 | 75 | `private List<Node> cardKids(BuildingsTemplate t)` |  |
| 429 | 5 | `private static Region spacer()` |  |
| 435 | 11 | `private static Label cross(String tip, Runnable go)` |  |
| 448 | 1 | **type** `record Door(String words, Runnable go)` | A card's link: its words and what it opens. |
| 451 | 18 | `Door doorOf(MapBuildings.Card c)` | The page a building's card opens: its sector's books, the bank, the system that a city's building is of - or, where no page is about it, its card on Build. |

### THE LIT SET'S LEGEND (lines 470-556)

| line | len | member | says |
|---:|---:|---|---|
| 474 | 39 | `private List<Node> legendKids()` |  |
| 515 | 16 | `private List<Node> toneLines(MapBuildings.Lit set)` | The key of a set lit in a tone of the page's (UX22): the lines the page says (BankScreen.creditLegend()), the first in the tone, which sectors are lit and that the rest are not. |
| 533 | 17 | `private static HBox kindRow(MapBuildings.Kind k)` | A kind's row: its owner's colour, its name and how many stand. |
| 551 | 5 | `private static Label muted(String words)` |  |

