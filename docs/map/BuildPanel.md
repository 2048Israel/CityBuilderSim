# BuildPanel.java - 788 lines · 41 methods · 16 constants · interface

`ham/citybuildersim/ui/BuildPanel.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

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

**Uses:** [Kept](Kept.md) (124), [Palette](Palette.md) (99), [BuildTiles](BuildTiles.md) (43), [BuildScreen](BuildScreen.md) (17), [BuildAdvice](BuildAdvice.md) (17), [Pieces](Pieces.md) (11), [CityNeeds](CityNeeds.md) (8), [BuildCard](BuildCard.md) (7), [BuildingLook](BuildingLook.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (3), [UserInterface](UserInterface.md) (2), [Money](Money.md) (2), [Icons](Icons.md) (1)

**Used by (4):** [BuildCatalogue](BuildCatalogue.md), [BuildScreen](BuildScreen.md), [KeptBench](KeptBench.md), [PlaceBench](PlaceBench.md)

## Sections

| line | section |
|---:|---|
| 88 | WHAT THE PLAYER CHOSE, for as long as the city is open |
| 133 | THE PAGE: a head that stays, the tiles in their scroller, the foot |
| 191 | THE CATEGORIES: fourteen icons, in two labelled sets |
| 303 | THE FILTERS, THE SORT AND THE KEY |
| 408 | THE TILES |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 55 | `BuildPanel.INNER` | `516` | What the panel's page is wide inside its margins: 560 less them and the scroller's bar. |
| 58 | `BuildPanel.CELL` | `62` | A tile's column: its square, and its name wrapped under it. |
| 61 | `BuildPanel.SQUARE` | `52` | A tile's square. |
| 64 | `BuildPanel.HALF` | `252` | A group of four or fewer is half the page wide, so two stand side by side; a larger one is the whole of it. |
| 67 | `BuildPanel.BETWEEN` | `INNER - 2 * HALF` | Between two groups side by side. |
| 70 | `BuildPanel.BUTTON` | `32` | A category's button. |
| 73 | `BuildPanel.BODY_LEAST` | `120` | The height the tiles ask for before they grow into what the head and the foot leave. |
| 76 | `BuildPanel.FLUSH` | `new Insets(0, 0, - 14, 0)` | The page's margin: the window's own padding under every page, taken back. |
| 78 | `BuildPanel.HEAD` | `new Insets(6, 16, 8, 16), BODY = new Insets(8, 12, 14, 16), FOOT = new Insets...` |  |
| 131 | `BuildPanel.SHOWS` | `List.of(BuildTiles.Show.NEEDED, BuildTiles.Show.STAFF, BuildTiles.Show.ALL)` | The filters, in the order they stand in. |
| 196 | `BuildPanel.CATEGORY` | `"build.category", TILE = "build.tile", MEASURE = "build.measure", FAMILY = "b...` | The keys a category's button, a tile, a city group's head and a family's header carry their own under, for the checks. |
| 199 | `BuildPanel.CITYS_JOB` | `"THE CITY'S JOB", MARKETS = "THE MARKET'S"` | The two sets' labels. |
| 243 | `BuildPanel.INVESTORS_BUILD` | `"Investors put these up whenever they pay.Building one yourself spends the ci...` | What building one of a market's kinds is, for the city: under its set's label. |
| 292 | `BuildPanel.DOT` | `new Insets(2)` |  |
| 650 | `BuildPanel.TRIANGLE` | `"M5 0L10 9H0Z", STAR = "M5.5 0L7.1 3.7L11 4.1L8.1 6.8L8.9 10.6L5.5 8.6L2.1 10...` | The mark for a kind its owner would lose on, and for the most per dollar of those that pay. |
| 741 | `BuildPanel.MARK` | `new Insets(3), COUNTS = new Insets(0, 3, 3, 4)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 80 | `private final UserInterface ui` |  |
| 81 | `private final BuildScreen build` |  |
| 93 | `String picked` | The building picked, by name: the foot's card. |
| 96 | `BuildTiles.Show show` | Which tiles are shown, and whether the city's own alone. |
| 97 | `boolean mine` |  |
| 100 | `BuildTiles.Sort sort` | Their order. |
| 103 | `String find` | What the catalogue's box looks for in their names. |
| 106 | `final Set<BuildingLook.Family> folded` | The families folded. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 52 | 737 | **type** `final class BuildPanel` | A Build category's page: its head - the fourteen categories as icons in two labelled sets, the filters and the sort - its tiles, a building each, under their groups and families, and the box of the one card at its foo... |
| 83 | 4 | `BuildPanel(UserInterface ui, BuildScreen build)` |  |

### WHAT THE PLAYER CHOSE, for as long as the city is open (lines 88-132)

| line | len | member | says |
|---:|---:|---|---|
| 109 | 5 | `void reveal(BuildingsTemplate t)` | A building picked that must be on show: its family unfolded, and the filters put away. |
| 116 | 5 | `void unfilter()` | The filters put away, for what another screen's door opens the page on. |
| 123 | 6 | `void leaveCity()` | Another city: nothing picked, nothing folded or filtered, the game's order. |

### THE PAGE: a head that stays, the tiles in their scroller, the foot (lines 133-190)

| line | len | member | says |
|---:|---:|---|---|
| 138 | 28 | `void lay(VBox head, Region fresh, Region body, VBox foot)` | The page put in the window: what stays at its top, what scrolls, with what is new on it over that (null for none), and the foot (null for none). |
| 168 | 12 | `VBox head(String current, BuildAdvice.Category c, BuildTiles.Page whole, List<CityNeeds.Need> needs, boolean narrow)` | The head: the categories, and on a category's page what it may be narrowed by. |
| 182 | 8 | `VBox foot(Node...kids)` | The foot's box, for what stands in it. |

### THE CATEGORIES: fourteen icons, in two labelled sets (lines 191-302)

| line | len | member | says |
|---:|---:|---|---|
| 201 | 40 | `private Region categories(String current, List<CityNeeds.Need> needs, boolean narrow)` |  |
| 246 | 5 | `private static void whose(Label set, String words)` |  |
| 253 | 38 | `private StackPane category(String name, boolean market, boolean on, List<CityNeeds.Need> needs, List<BuildingsTemplate> fresh)` | A category's button: its icon, edged in its set's colour; on the city's, its need's state as a dot (UX4's reading, the Overview tile's). |
| 294 | 8 | `private static Region dot(String colour, double size)` |  |

### THE FILTERS, THE SORT AND THE KEY (lines 303-407)

| line | len | member | says |
|---:|---:|---|---|
| 307 | 45 | `private Region filters(BuildAdvice.Category c, BuildTiles.Page whole, boolean narrow)` |  |
| 353 | 8 | `private Label segment(String words, long n, boolean on, Runnable go)` |  |
| 363 | 16 | `private VBox sorts(BuildTiles.Sort now)` | The sorts, for the popover under the chip. |
| 381 | 18 | `private FlowPane legend(BuildAdvice.Category c)` | What the counts' colours, the marks and the dashed edge mean: each in the look a tile has it in. |
| 400 | 7 | `private static HBox keyed(Node sign, String words)` |  |

### THE TILES (lines 408-788)

| line | len | member | says |
|---:|---:|---|---|
| 413 | 19 | `VBox tiles(BuildAdvice.Category c, BuildTiles.Page whole, BuildTiles.Page shown, List<CityNeeds.Need> needs, BuildAdvice.Measur...` | The page's tiles: its families where it has more than one, each under its header, else its groups. |
| 434 | 7 | `Label noneShown(BuildAdvice.Category c, boolean narrow)` | What a page says with every tile filtered out (BuildTiles.noneShown()): the city's own is a market page's filter, the search the catalogue's. |
| 446 | 41 | `HBox family(BuildTiles.Fold fold, boolean open)` | A family's header: its colour, its name, how many groups and kinds, and at its right its counts; folded, the group it is shortest of too. |
| 488 | 1 | `static String counted(long n, String what)` |  |
| 491 | 10 | `static HBox counts(long citys, long markets, BuildCard.OnSite site)` | A family's counts: what stands of the city's and of the market's, and what is on site of either. |
| 503 | 1 | `static Label count(long n, String colour)` | A count in its owner's colour. |
| 505 | 7 | `private static Label pill(String words, String colour, boolean any)` |  |
| 514 | 1 | `static Label coming(long n, String colour)` | What is on site of it, in the colour of whoever ordered it: "+2". |
| 516 | 6 | `private static Label plus(String words, String colour)` |  |
| 523 | 1 | `static String shortCount(long n)` |  |
| 526 | 8 | `private FlowPane groups(BuildAdvice.Category c, BuildTiles.Fold f, List<CityNeeds.Need> needs, BuildAdvice.Measure on)` | A family's groups, two abreast where they are small. |
| 535 | 14 | `private VBox group(BuildAdvice.Category c, BuildTiles.Cluster k, List<CityNeeds.Need> needs, BuildAdvice.Measure on)` |  |
| 551 | 7 | `private VBox groupHead(BuildTiles.Cluster k)` | A market group's head: its name, and what the city used of what it makes against what is made here. |
| 559 | 7 | `static Label title(String words, String colour)` |  |
| 568 | 13 | `HBox supplyLine(BuildTiles.Cluster k, String before, boolean wrap)` | The supply line: a small bar of what is made here of what the city used, and the two figures; a group with no such pair, its note alone. |
| 583 | 3 | `static String supplyTone(BuildCard.Supply s)` | Green when what is made here is what the city used, amber from half of it, red under. |
| 588 | 22 | `String supplyWords(BuildTiles.Cluster k)` | "22,800 made of 61,400 t of steel used"; a group with no such pair says its note, or what it is for. |
| 612 | 28 | `private VBox ringHead(BuildAdvice.Category c, BuildTiles.Cluster k, List<CityNeeds.Need> needs, boolean on)` | A city group's head: its measure, what it serves in the verdict's colour, how far short, what is on site, and the way to the why. |
| 642 | 6 | `Label whyDoor(BuildAdvice.Measure m)` | The way to the why of a ring's reading. |
| 653 | 87 | `VBox tile(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile t)` | A building's tile: its square with its icon, its counts and its marks, and its name under it. |
| 744 | 12 | `static Region mark(String svg, String colour, double wide, double tall)` | A filled mark in a box of its own size. |
| 758 | 9 | `String tipWords(BuildTiles.Tile t)` | What a tile says to the pointer: its name, what stands and is on site, and its marks in words. |
| 769 | 4 | `static String countWords(BuildTiles.Tile t)` | "9 standing, the market's · 2 on site, 1 yours". |
| 775 | 5 | `static String siteWords(BuildTiles.Tile t)` | "2 on site", and whose where it is not the kind's owner's alone: "2 on site, 1 yours". |
| 782 | 6 | `void pick(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile t)` | A tile clicked: its building's card at the foot, its group's measure the order bar's, and - while one is being placed - the ghost its. |

