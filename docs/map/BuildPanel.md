# BuildPanel.java - 828 lines · 45 methods · 16 constants · interface

`ham/citybuildersim/ui/BuildPanel.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> A Build category's page: its head - the fourteen categories as icons in two labelled sets, the filters and the sort - its
> tiles, a building each, under their groups and families, and the box of the one card at its foot (UX7; UX1's P4 A, mockup 9).
> 
> WHY THIS EXISTS
> 
> A category was a page of cards, 300 px each with every figure on its face: 63 of them on Industry in a city fifty years old,
> fourteen screens of them, one icon for them all, and "you have N" counting the city's and the market's as one. Here a building is a
> tile with its own icon and colour (BuildingLook), its count in its owner's colour, and what matters of it said by two marks: ▲ its
> owner would lose on it, ★ the most per dollar of those that pay. What its card said is on the one card at the page's foot
> (BuildScreen.chosen()) for the tile picked.
> 
> WHAT IS WHOSE
> 
> Pink, the building colour, is the city's and violet, the business colour, the market's: on the sets, the tiles' counts, a
> family's and the card's. What stands is its kind's owner's (MapBuildings.ownerOf()); what is on site is told by who pays.
> 
> Laid out as a head that stays, the tiles in a scroller of their own, and the foot under it: in the panel, and the same over
> the map with the catalogue (BuildCatalogue) in the tiles' place. Drawn kept (Kept), every tile a scope keyed by its building.

**Uses:** [Kept](Kept.md) (126), [Palette](Palette.md) (99), [BuildTiles](BuildTiles.md) (46), [BuildAdvice](BuildAdvice.md) (20), [BuildScreen](BuildScreen.md) (18), [Pieces](Pieces.md) (11), [BuildingLook](BuildingLook.md) (9), [CityNeeds](CityNeeds.md) (8), [BuildCard](BuildCard.md) (8), [BuildingsTemplate](BuildingsTemplate.md) (3), [UserInterface](UserInterface.md) (2), [Alerts](Alerts.md) (2), [Money](Money.md) (2), [Icons](Icons.md) (1)

**Used by (4):** [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildScreen](BuildScreen.md), [KeptBench](KeptBench.md)

## Sections

| line | section |
|---:|---|
| 90 | WHAT THE PLAYER CHOSE, for as long as the city is open |
| 136 | THE PAGE: a head that stays, the tiles in their scroller, the foot |
| 194 | THE CATEGORIES: fourteen icons, in two labelled sets |
| 306 | THE FILTERS, THE SORT AND THE KEY |
| 415 | THE TILES |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 56 | `BuildPanel.INNER` | `516` | What the panel's page is wide inside its margins: 560 less them and the scroller's bar. |
| 59 | `BuildPanel.CELL` | `62` | A tile's column: its square, and its name wrapped under it. |
| 62 | `BuildPanel.SQUARE` | `52` | A tile's square. |
| 65 | `BuildPanel.HALF` | `252` | A group of four or fewer is half the page wide, so two stand side by side; a larger one is the whole of it. |
| 68 | `BuildPanel.BETWEEN` | `INNER - 2 * HALF` | Between two groups side by side. |
| 71 | `BuildPanel.BUTTON` | `32` | A category's button. |
| 74 | `BuildPanel.BODY_LEAST` | `120` | The height the tiles ask for before they grow into what the head and the foot leave. |
| 77 | `BuildPanel.FLUSH` | `new Insets(0, 0, - 14, 0)` | The page's margin: the window's own padding under every page, taken back. |
| 79 | `BuildPanel.HEAD` | `new Insets(6, 16, 8, 16), BODY = new Insets(8, 12, 14, 16), FOOT = new Insets...` |  |
| 134 | `BuildPanel.SHOWS` | `List.of(BuildTiles.Show.NEEDED, BuildTiles.Show.STAFF, BuildTiles.Show.ALL)` | The filters, in the order they stand in. |
| 199 | `BuildPanel.CATEGORY` | `"build.category", TILE = "build.tile", MEASURE = "build.measure", FAMILY = "b...` | The keys a category's button, a tile, a city group's head and a family's header carry their own under, for the checks. |
| 202 | `BuildPanel.CITYS_JOB` | `"PUBLIC SERVICES", MARKETS = "PRIVATE INVESTMENT"` | The two sets' labels. |
| 246 | `BuildPanel.INVESTORS_BUILD` | `"Investors build when they expect a profit.If you build instead, the city pay...` | What building one of a market's kinds is, for the city: under its set's label. |
| 295 | `BuildPanel.DOT` | `new Insets(2)` |  |
| 668 | `BuildPanel.TRIANGLE` | `"M5 0L10 9H0Z", STAR = "M5.5 0L7.1 3.7L11 4.1L8.1 6.8L8.9 10.6L5.5 8.6L2.1 10...` | The mark for a kind its owner would lose on, and for the most per dollar of those that pay. |
| 777 | `BuildPanel.MARK` | `new Insets(3), COUNTS = new Insets(0, 3, 3, 4)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 81 | `private final UserInterface ui` |  |
| 82 | `private final BuildScreen build` |  |
| 83 | `private final BuildAdvice.Category infrastructure` |  |
| 95 | `String picked` | The building picked, by name: the foot's card. |
| 98 | `BuildTiles.Show show` | Which tiles are shown, and whether the city's own alone. |
| 99 | `boolean mine` |  |
| 102 | `BuildTiles.Sort sort` | Their order. |
| 105 | `String find` | What the catalogue's box looks for in their names. |
| 108 | `final Set<BuildingLook.Family> folded` | The families folded. |
| 767 | `private final java.util.Map<BuildingLook.Family, Runnable> typed` | What each family's header on show says its count with; each draw of a category starts it again (forgetHeads()). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 776 | **type** `final class BuildPanel` | A Build category's page: its head - the fourteen categories as icons in two labelled sets, the filters and the sort - its tiles, a building each, under their groups and families, and the box of the one card at its foo... |
| 85 | 4 | `BuildPanel(UserInterface ui, BuildScreen build)` |  |

### WHAT THE PLAYER CHOSE, for as long as the city is open (lines 90-135)

| line | len | member | says |
|---:|---:|---|---|
| 111 | 5 | `void reveal(BuildingsTemplate t)` | A building picked that must be on show: its family unfolded, and the filters put away. |
| 118 | 5 | `void unfilter()` | The filters put away, for what another screen's door opens the page on. |
| 125 | 7 | `void leaveCity()` | Another city: nothing picked, nothing folded or filtered, the game's order. |

### THE PAGE: a head that stays, the tiles in their scroller, the foot (lines 136-193)

| line | len | member | says |
|---:|---:|---|---|
| 141 | 28 | `void lay(VBox head, Region fresh, Region body, VBox foot)` | The page put in the window: what stays at its top, what scrolls, with what is new on it over that (null for none), and the foot (null for none). |
| 171 | 12 | `VBox head(String current, BuildAdvice.Category c, BuildTiles.Page whole, List<CityNeeds.Need> needs, boolean narrow)` | The head: the categories, and on a category's page what it may be narrowed by. |
| 185 | 8 | `VBox foot(Node...kids)` | The foot's box, for what stands in it. |

### THE CATEGORIES: fourteen icons, in two labelled sets (lines 194-305)

| line | len | member | says |
|---:|---:|---|---|
| 204 | 40 | `private Region categories(String current, List<CityNeeds.Need> needs, boolean narrow)` |  |
| 249 | 5 | `private static void whose(Label set, String words)` |  |
| 256 | 38 | `private StackPane category(String name, boolean market, boolean on, List<CityNeeds.Need> needs, List<BuildingsTemplate> fresh)` | A category's button: its icon, edged in its set's colour; on the city's, its need's state as a dot (UX4's reading, the Overview tile's). |
| 297 | 8 | `private static Region dot(String colour, double size)` |  |

### THE FILTERS, THE SORT AND THE KEY (lines 306-414)

| line | len | member | says |
|---:|---:|---|---|
| 310 | 49 | `private Region filters(BuildAdvice.Category c, BuildTiles.Page whole, boolean narrow)` |  |
| 360 | 8 | `private Label segment(String words, long n, boolean on, Runnable go)` |  |
| 370 | 16 | `private VBox sorts(BuildTiles.Sort now)` | The sorts, for the popover under the chip. |
| 388 | 18 | `private FlowPane legend(BuildAdvice.Category c)` | What the counts' colours, the marks and the dashed edge mean: each in the look a tile has it in. |
| 407 | 7 | `private static HBox keyed(Node sign, String words)` |  |

### THE TILES (lines 415-828)

| line | len | member | says |
|---:|---:|---|---|
| 420 | 19 | `VBox tiles(BuildAdvice.Category c, BuildTiles.Page whole, BuildTiles.Page shown, List<CityNeeds.Need> needs, BuildAdvice.Measur...` | The page's tiles: its families where it has more than one, each under its header, else its groups. |
| 441 | 7 | `Label noneShown(BuildAdvice.Category c, boolean narrow)` | What a page says with every tile filtered out (BuildTiles.noneShown()): the city's own is a market page's filter, the search the catalogue's. |
| 453 | 52 | `HBox family(BuildTiles.Fold fold, boolean open)` | A family's header: its colour, its name, how many groups and kinds, and at its right its counts; folded, the group it is shortest of and how many are dialled of it too. |
| 506 | 1 | `static String counted(long n, String what)` |  |
| 509 | 10 | `static HBox counts(long citys, long markets, BuildCard.OnSite site)` | A family's counts: what stands of the city's and of the market's, and what is on site of either. |
| 521 | 1 | `static Label count(long n, String colour)` | A count in its owner's colour. |
| 523 | 7 | `private static Label pill(String words, String colour, boolean any)` |  |
| 532 | 1 | `static Label coming(long n, String colour)` | What is on site of it, in the colour of whoever ordered it: "+2". |
| 534 | 6 | `private static Label plus(String words, String colour)` |  |
| 541 | 1 | `static String shortCount(long n)` |  |
| 544 | 8 | `private FlowPane groups(BuildAdvice.Category c, BuildTiles.Fold f, List<CityNeeds.Need> needs, BuildAdvice.Measure on)` | A family's groups, two abreast where they are small. |
| 553 | 14 | `private VBox group(BuildAdvice.Category c, BuildTiles.Cluster k, List<CityNeeds.Need> needs, BuildAdvice.Measure on)` |  |
| 569 | 7 | `private VBox groupHead(BuildTiles.Cluster k)` | A market group's head: its name, and what the city used of what it makes against what is made here. |
| 577 | 7 | `static Label title(String words, String colour)` |  |
| 586 | 13 | `HBox supplyLine(BuildTiles.Cluster k, String before, boolean wrap)` | The supply line: a small bar of what is made here of what the city used, and the two figures; a group with no such pair, its note alone. |
| 601 | 3 | `static String supplyTone(BuildCard.Supply s)` | Green when what is made here is what the city used, amber from half of it, red under. |
| 606 | 22 | `String supplyWords(BuildTiles.Cluster k)` | "22,800 made of 61,400 t of steel used"; a group with no such pair says its note, or what it is for. |
| 630 | 28 | `private VBox ringHead(BuildAdvice.Category c, BuildTiles.Cluster k, List<CityNeeds.Need> needs, boolean on)` | A city group's head: its measure, what it serves in the verdict's colour, how far short, what is on site, and the way to the why. |
| 660 | 6 | `Label whyDoor(BuildAdvice.Measure m)` | The way to the why of a ring's reading. |
| 671 | 85 | `VBox tile(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile t)` | A building's tile: its square with its icon, its counts and its marks, and its name under it. |
| 758 | 7 | `private static Label dialled()` | How many are dialled, as a tile's corner and a folded family's header say it. |
| 769 | 1 | `void forgetHeads()` |  |
| 772 | 4 | `void typedIn(BuildingLook.Family f)` | A count typed of a kind with no tile drawn: its family's header says it, if it is folded. |
| 780 | 12 | `static Region mark(String svg, String colour, double wide, double tall)` | A filled mark in a box of its own size. |
| 793 | 3 | `static String bestWords(BuildTiles.Tile t)` |  |
| 798 | 10 | `String tipWords(BuildTiles.Tile t)` | What a tile says to the pointer: its name, what stands and is on site, and its marks in words. |
| 810 | 4 | `static String countWords(BuildTiles.Tile t)` | "9 standing, the market's · 2 on site, 1 yours". |
| 816 | 5 | `static String siteWords(BuildTiles.Tile t)` | "2 on site", and whose where it is not the kind's owner's alone: "2 on site, 1 yours". |
| 823 | 5 | `void pick(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile t)` | A tile clicked: its building's card at the foot, and its group's measure the order bar's. |

