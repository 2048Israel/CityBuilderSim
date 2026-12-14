# MapCards.java - 808 lines · 47 methods · 5 constants · interface

`ham/citybuildersim/ui/MapCards.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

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
> <p>THE CARD'S SHAPE (UX23, mockup 15). The city's own: what it does in one figure, its staff, its cost and the need it serves, then its ways on - its
> page, "Light it", and "Pull down" (Construction's, the kind picked and nothing pulled down). An investors': how its sector runs, what the sector kept, and the
> ways on to the sector, its statement and every one of the kind lit; no Pull down.
> 
> <p>THE LIT CARD (mockup 16) counts each kind with its share, lights one kind alone from its box (press again: all), and gives the sites still building a row
> of their own; MapLit dims the rest of the map while a set is lit.
> 
> <p>THE LIT SET is the page's on show: in the panel it lights while the page is open. Every page opens wide today (Frame), over
> the map, so a page with a set has "On the map" on its path line: the map comes forward with the set lit and the legend leads
> back to the page. Esc, the legend's × or another page puts it away.

**Uses:** [Kept](Kept.md) (99), [Palette](Palette.md) (91), [MapBuildings](MapBuildings.md) (45), [BuildAdvice](BuildAdvice.md) (15), [Money](Money.md) (13), [Pieces](Pieces.md) (13), [BuildingsTemplate](BuildingsTemplate.md) (8), [BuildScreen](BuildScreen.md) (6), [ServicesScreen](ServicesScreen.md) (5), [BuildCard](BuildCard.md) (5), [AlertRow](AlertRow.md) (4), [CityMap](CityMap.md) (4), [MapView](MapView.md) (4), [Sector](Sector.md) (4), [SectorScreen](SectorScreen.md) (4), [UserInterface](UserInterface.md) (3), [SectorFlow](SectorFlow.md) (3), [Icons](Icons.md) (3), [CityNeeds](CityNeeds.md) (2), [Ports](Ports.md) (2), [Frame](Frame.md) (2), [BuildingLook](BuildingLook.md) (2), [ConstructionScreen](ConstructionScreen.md) (2), [Game](Game.md) (1), [MapFrame](MapFrame.md) (1), [MapLit](MapLit.md) (1), [Retail](Retail.md) (1), [SectorsView](SectorsView.md) (1), [SummaryScreen](SummaryScreen.md) (1), [SectorBooks](SectorBooks.md) (1)... and 2 more

**Used by (3):** [Frame](Frame.md), [MapBench](MapBench.md), [MapLenses](MapLenses.md)

## Sections

| line | section |
|---:|---|
| 120 | THE STATE |
| 214 | WHAT A PAGE LIGHTS |
| 287 | LAID WITH THE FRAME |
| 371 | THE CARD |
| 653 | THE LIT SET'S LEGEND |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 58 | `MapCards.CARD_WIDTH` | `300, LEGEND_WIDTH = 320` | The card's width, and the lit legend's. |
| 61 | `MapCards.CARD_GAP` | `12, EDGE = 8` | How far off its building the card stands, and how near the view's edge it comes. |
| 64 | `MapCards.TOP` | `AlertRow.TOP + AlertRow.MARK + AlertRow.GAP` | How far down the ground both boxes keep clear: the alert row's band (AlertRow), held with no alert up too, so one that comes or goes moves neither. |
| 67 | `MapCards.LEGEND_ROWS` | `6` | The most kinds the lit legend names: the rest are counted on a line. |
| 92 | `MapCards.KIND_BOX` | `"maplit.kind"` | What a kind's box on the lit card carries for a bench to find it by (Node.getProperties()): the kind's type. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 69 | `private final UserInterface ui` |  |
| 72 | `final VBox card` | The two boxes, laid by hand in the map's pane (MapView.buildPane()): made once, their contents drawn kept. |
| 74 | `final Kept.Pool cardPool` |  |
| 77 | `private CityMap.Standing open` | The building whose card is open, or null. |
| 80 | `private Supplier<MapBuildings.Lit> held` | The set lit by hand: read again at every draw, so its counts are this month's; and the words and the way back to the page that asked. |
| 81 | `private String backWords` |  |
| 82 | `private Runnable back` |  |
| 85 | `private MapBuildings.Lit lit` | What is lit now, or null. |
| 88 | `private int alone` | The type of the one kind of the lit set lit alone from its box (UX23), or -1 for all; and the set it was pressed on, so another set lights all of its kinds. |
| 89 | `private String aloneOf` |  |
| 95 | `private double left` | Where the map's own part of the ground starts, beside the panel: what both boxes stand clear of. |
| 98 | `private MapView hooked` | The map the hooks were put on. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 55 | 754 | **type** `final class MapCards` | What stands over the map on the ground (UX5): the small card of the building clicked, beside it, and the legend of the buildings a page has lit, at the map's top left under the alert row. |
| 100 | 13 | `MapCards(UserInterface ui)` |  |
| 114 | 5 | `private static void width(Region r, double w)` |  |

### THE STATE (lines 120-213)

| line | len | member | says |
|---:|---:|---|---|
| 125 | 1 | `CityMap.Standing opened()` | The building whose card is open, or null. |
| 128 | 1 | `MapBuildings.Lit lit()` | What is lit, or null. |
| 131 | 4 | `void clicked(CityMap.Standing s)` | A click on the plain ground: a building's card, or none. |
| 137 | 5 | `void close()` | The card closed. |
| 144 | 1 | `String inputMeaning()` | What Esc means on the plain ground (Frame.inputMeaning()): a building's card open, a set lit by hand. |
| 147 | 9 | `private boolean escape()` | Esc on the plain ground: the card closes, else a set lit by hand goes out; false with none. |
| 158 | 9 | `void light(Supplier<MapBuildings.Lit> set, String words, Runnable backTo)` | Lights a set on the ground by hand: the map comes forward with it, and its legend leads back to what asked. |
| 169 | 5 | `boolean lightNeed(CityNeeds.Need need)` | Lights what would answer a need (the sidebar's, UX4): the model has no need's figure by district, so no district is tinted (MapBuildings.need()). |
| 176 | 3 | `void relight()` | (UXM1) The page's set read again where the frame stands, with nothing else redrawn: a row under the pointer lights the map, or leaves it. |
| 181 | 6 | `void putOut()` | The set lit by hand put out. |
| 189 | 8 | `void redrawn()` | A replay's other month of the same city (UserInterface.replayAnotherMonth()): what is open and lit stands, on nodes of the new month's. |
| 199 | 14 | `void forget()` | Another city: nothing of the last one's is open or lit. |

### WHAT A PAGE LIGHTS (lines 214-286)

| line | len | member | says |
|---:|---:|---|---|
| 219 | 39 | `MapBuildings.Lit pageSet()` | The set of the page on show, or null where it is about no building: a business's works, a system's kinds, the lines' and ports', the kind picked on Build and those on its order. |
| 260 | 10 | `private static List<BuildAdvice.Measure> measures(String area, String page)` | The measures a system's page is about - every one of the system's with no page given - by the page that explains each (ServicesScreen.pageFor()). |
| 272 | 4 | `boolean pageLights()` | Whether the page on show has buildings to show on the map: what "On the map" stands on the path line for. |
| 278 | 8 | `void showPage(Frame.Crumb here)` | "On the map" pressed: the page's set lit on the ground, the legend leading back to the level the page is at. |

### LAID WITH THE FRAME (lines 287-370)

| line | len | member | says |
|---:|---:|---|---|
| 292 | 22 | `void place(String mode)` | With the frame at every draw: what is lit for the mode it is laid in, and both boxes drawn for this month. |
| 316 | 1 | `private MapBuildings.Lit onMap()` | What the map lights: the lit set, or the one kind of it pressed alone. |
| 319 | 7 | `private void aloneToggle(int type)` | A kind's box pressed: that kind alone on the map, or - pressed again - every kind of the set again. |
| 327 | 1 | `private boolean filming()` |  |
| 329 | 15 | `private void draw()` |  |
| 346 | 24 | `private void follow()` | Both boxes where they stand in the frame drawn last: the card beside its building, the legend at the map's top left under the alert row. |

### THE CARD (lines 371-652)

| line | len | member | says |
|---:|---:|---|---|
| 375 | 1 | `private static String ownerColour(MapBuildings.Owner o)` |  |
| 378 | 7 | `static String ownerWords(MapBuildings.Card c)` | Whose it is, as the card's chip says it (mockup 15): the city's, the investors', or the bank's. |
| 387 | 12 | `static String whereWords(MapBuildings.Card c, Door door)` | Under the name (mockup 15): where the city's belongs - the page its door opens, "Education · Basic ladder" - "one of 18 · Construction" for an investors', and the bank's. |
| 401 | 3 | `static String figureWords(BuildCard.Figures f)` | The figure the card gives for what it does, in the words Build's card gives it in (BuildScreen.heroRow()). |
| 406 | 1 | **type** `record Runs(String figure, String words, String cut)` | What an investors' card leads with: how its sector runs, the sector page's plant (SectorFlow.plant()) - the figure, its words and what cuts it most, or null. |
| 409 | 10 | `static Runs runsOf(Sector s)` | How the sector runs: the grocers' share handed over and the landlords' homes let as their rows say them (SectorScreen.runsWords()), else the plant's rate and the gate that cuts most. |
| 420 | 9 | `private List<Node> cardKids(BuildingsTemplate t)` |  |
| 431 | 21 | `private HBox headOf(BuildingsTemplate t, MapBuildings.Card c, Door door)` | The head: the kind's icon, its name and where it belongs under it, the owner as a chip, and the ×. |
| 454 | 73 | `private void citysKids(BuildingsTemplate t, MapBuildings.Card c, Door door, List<Node> kids)` | The city's own, and the bank's: what it does in one big figure, its staff, its cost, the need it serves, and its ways on. |
| 529 | 4 | `private static String afterWords(BuildingsTemplate t, MapBuildings.Card c)` | After the figure: "the city's only school", or "one of 4", and what is on site. |
| 535 | 47 | `private void investorsKids(BuildingsTemplate t, MapBuildings.Card c, Door door, List<Node> kids)` | An investors' building: how its sector runs, what it kept, its account and what it owes (the sector page's figures), and its ways on. |
| 584 | 7 | `private static HBox figureRow(String words, String figure, String colour)` | A line of a label at the left and a figure at the right. |
| 593 | 3 | `private static Label wayChip(String words, Runnable go, Node graphic)` | A way on: the words, a quiet chip. |
| 598 | 6 | `private Label pageChip(MapBuildings.Card c, Door door)` | The card's page: the door's words and what it opens, the card put away. |
| 606 | 5 | `private Label lightChip(String words, BuildingsTemplate t)` | "Light it": the kind lit on the map, every one of it. |
| 612 | 5 | `private static Region spacer()` |  |
| 618 | 11 | `private static Label cross(String tip, Runnable go)` |  |
| 631 | 1 | **type** `record Door(String words, Runnable go)` | A card's link: its words and what it opens. |
| 634 | 18 | `Door doorOf(MapBuildings.Card c)` | The page a building's card opens: its sector's books, the bank, the system that a city's building is of - or, where no page is about it, its card on Build. |

### THE LIT SET'S LEGEND (lines 653-808)

| line | len | member | says |
|---:|---:|---|---|
| 657 | 62 | `private List<Node> legendKids()` |  |
| 721 | 16 | `private List<Node> toneLines(MapBuildings.Lit set)` | The key of a set lit in a tone of the page's (UX22): the lines the page says (BankScreen.creditLegend()), the first in the tone, which sectors are lit and that the rest are not. |
| 739 | 29 | `private HBox kindRow(MapBuildings.Lit set, MapBuildings.Kind k)` | A kind's row: its box (lights it alone), its owner's colour, its name, how many stand and its share of the set as a bar. |
| 770 | 20 | `private HBox siteRow(long onSite)` | The sites still building: a row of their own, its box lighting nothing (they have no place on the map until they open), with the queue's months where the model has them. |
| 792 | 10 | `private static Label tickBox(boolean on, boolean lights)` | A box: ticked where its kind is lit; the pointer a hand only where it lights something. |
| 803 | 5 | `private static Label muted(String words)` |  |

