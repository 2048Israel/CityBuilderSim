# BuildTiles.java - 306 lines · 35 methods · 2 constants · interface

`ham/citybuildersim/ui/BuildTiles.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> What a Build page lays out, worked out without drawing it: the category's families, their groups and a tile a building, each tile
> with the city's count told from the market's, its marks, and which filter it passes; and the filters and the sorts (UX7).
> 
> WHY THIS EXISTS
> 
> Build was one tall card of words per building, 78 of them on Industry, fourteen screens of them. "you have N" counted the city's
> and the market's as one, and the card that "adds the most per $" could be the one its owner would lose most on. UX1's P4 A draws a
> tile a building instead, told apart by its icon, its colour and whose it is. The panel's page, the wide catalogue and the checks
> read this one answer.
> 
> WHERE THE FIGURES COME FROM
> 
> Nothing is figured here: each is BuildCard's, asked once a draw - a kind's figures (of()), its investors' line (investors(), each
> weighed once), its group's supply (supply()), what is on site by payer (onSite()) - and a family's counts are the sum of its
> tiles'. The families are BuildingLook's and the groups BuildCard's.
> 
> WHOSE
> 
> A kind has one owner (MapBuildings.ownerOf()): the model keeps no owner per building, and what the city orders of a market kind is
> its sector's once it stands. So a tile has the city's count or the market's for what stands, and both for what is on site.
> 
> A pure read, with no toolkit in it: BuildCardCheck reads it.

**Uses:** [BuildCard](BuildCard.md) (31), [BuildAdvice](BuildAdvice.md) (6), [BuildingLook](BuildingLook.md) (5), [CityNeeds](CityNeeds.md) (3), [JobType](JobType.md) (2), [Game](Game.md) (2), [HousingMarket](HousingMarket.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (9):** [BottomConsole](BottomConsole.md), [BuildCardCheck](BuildCardCheck.md), [BuildCatalogue](BuildCatalogue.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [EdgeBench](EdgeBench.md), [KeptBench](KeptBench.md), [StepsCheck](StepsCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 46 | `BuildTiles.Show.ALL` |  |
| 48 | `BuildTiles.Show.NEEDED` | Those of which the city is short of what it makes (BuildCard.needed()). |
| 50 | `BuildTiles.Show.STAFF` | BuildCard.staffed tests service output for public buildings and staffing for private ones. |
| 59 | `BuildTiles.Sort.ORDER` |  |
| 61 | `BuildTiles.Sort.PRICE` | Its price in months of what it adds (or per unit of what it gives), the least first. |
| 63 | `BuildTiles.Sort.SHORTFALL` | The groups the city is shortest of first. |
| 65 | `BuildTiles.Sort.STANDING` | The kinds most of which stand first. |
| 67 | `BuildTiles.Sort.NAME` | The catalogue's other columns: by name, the dearest first, the one its owner would make most on first, the most posts first. |
| 67 | `BuildTiles.Sort.COST` |  |
| 67 | `BuildTiles.Sort.OWNER` |  |
| 67 | `BuildTiles.Sort.POSTS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 74 | `BuildTiles.Sort.PANEL` | `List.of(ORDER, PRICE, SHORTFALL, STANDING)` | Those the panel's menu offers; the rest are the catalogue's columns. |
| 250 | `BuildTiles.OWN` | `"City orders"` | "City orders", the toggle's name. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 52 | `private final String label` |  |
| 69 | `private final String label` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 40 | 267 | **type** `public final class BuildTiles` | What a Build page lays out, worked out without drawing it: the category's families, their groups and a tile a building, each tile with the city's count told from the market's, its marks, and which filter it passes; an... |
| 42 | 1 | `private BuildTiles()` |  |
| 45 | 11 | **type** `public enum Show` | Which tiles a page shows. |
| 53 | 1 | `Show(String label)` _(in BuildTiles.Show)_ |  |
| 54 | 1 | `public String label(boolean publicWorks)` _(in BuildTiles.Show)_ |  |
| 58 | 39 | **type** `public enum Sort` | The order of a page's tiles in their groups, and of the groups in their families; the families keep their own. |
| 70 | 1 | `Sort(String label)` _(in BuildTiles.Sort)_ |  |
| 71 | 1 | `public String label()` _(in BuildTiles.Sort)_ |  |
| 80 | 3 | `public Sort on(boolean narrow, boolean market)` _(in BuildTiles.Sort)_ | The order this one puts a page in: the catalogue's own columns order the catalogue alone, since the panel's menu has none of them to show or undo, and its owner's month a market page, a city one having no such column;... |
| 85 | 11 | `Comparator<Tile> tiles()` _(in BuildTiles.Sort)_ | A group's tiles in its order; null where it leaves them as they are. |
| 110 | 30 | **type** `public record Tile(BuildCard.Figures figures, BuildCard.Investors investors, boolean citys, BuildCard.OnSit...` | One building's tile. |
| 113 | 1 | `public BuildingsTemplate template()` _(in BuildTiles.Tile)_ |  |
| 114 | 1 | `public String name()` _(in BuildTiles.Tile)_ |  |
| 117 | 1 | `public long citysStanding()` _(in BuildTiles.Tile)_ | How many of the city's stand, and how many of the market's: one of the two is none. |
| 118 | 1 | `public long marketsStanding()` _(in BuildTiles.Tile)_ |  |
| 121 | 1 | `public boolean none()` _(in BuildTiles.Tile)_ | None stands, whatever is on site: drawn dashed. |
| 124 | 1 | `public boolean buysByEstimate()` _(in BuildTiles.Tile)_ | Whether the investors' estimate is what its owner buys it by (BuildCard.buysByEstimate()). |
| 127 | 5 | `public long posts()` _(in BuildTiles.Tile)_ | The posts one opens with. |
| 134 | 1 | `public boolean mine()` _(in BuildTiles.Tile)_ | The city has something of its own in it: the kind is its own, or it has an order on its site. |
| 136 | 3 | `boolean shown(Show show, boolean mine)` _(in BuildTiles.Tile)_ |  |
| 150 | 11 | **type** `public record Cluster(BuildCard.Group group, BuildAdvice.Measure measure, int level, BuildCard.Supply suppl...` | A group of tiles under one heading. |
| 151 | 1 | `public String title()` _(in BuildTiles.Cluster)_ |  |
| 154 | 4 | `double lack()` _(in BuildTiles.Cluster)_ | How short the city is of it, 0 to 1: what the sort by the shortfall orders the groups by. |
| 159 | 1 | `private Cluster with(List<Tile> now)` _(in BuildTiles.Cluster)_ |  |
| 163 | 22 | **type** `public record Fold(BuildingLook.Family family, List<Cluster> clusters)` | A family of groups: Industry's five, and on every other page the one the category is. |
| 164 | 1 | `public int kinds()` _(in BuildTiles.Fold)_ |  |
| 165 | 1 | `public long citys()` _(in BuildTiles.Fold)_ |  |
| 166 | 1 | `public long markets()` _(in BuildTiles.Fold)_ |  |
| 167 | 5 | `public BuildCard.OnSite onSite()` _(in BuildTiles.Fold)_ |  |
| 172 | 5 | `public List<Tile> tiles()` _(in BuildTiles.Fold)_ |  |
| 179 | 5 | `public Cluster shortest()` _(in BuildTiles.Fold)_ | The group it is shortest of, for its line while it is folded: the least made here of what was used; null where none is short. |
| 187 | 44 | **type** `public record Page(BuildAdvice.Category category, List<Fold> folds)` | A category's page. |
| 188 | 5 | `public List<Tile> tiles()` _(in BuildTiles.Page)_ |  |
| 195 | 4 | `public Tile tile(String name)` _(in BuildTiles.Page)_ | A kind's tile, and the group it is in; null for a name that is not on the page. |
| 199 | 4 | `public Cluster clusterOf(Tile tile)` _(in BuildTiles.Page)_ |  |
| 205 | 1 | `public long count(Show show, boolean mine)` _(in BuildTiles.Page)_ | How many tiles a filter shows. |
| 208 | 1 | `public boolean inFolds()` _(in BuildTiles.Page)_ | Whether its families are folds of their own: more than the one the category is. |
| 211 | 19 | `public Page shown(Show show, boolean mine, Sort sort, String find)` _(in BuildTiles.Page)_ | The page as it is shown: the tiles a filter passes - and whose names hold the words looked for - in the sort's order, an emptied group and family left out. |
| 233 | 15 | `public static String noneShown(Show show, boolean mine, String find, boolean publicWorks)` | What a page with every tile hidden says: what hides them, the one filter in its own words, and more than one by their names. |
| 253 | 4 | `private static double price(Tile t)` | A tile's first bar, for the sort: nothing that cannot be priced comes before what can. |
| 259 | 24 | `public static Page of(Game game, BuildAdvice.Category c, List<CityNeeds.Need> all)` | A category's page, whole: every kind known, in the game's order. |
| 284 | 22 | `private static Cluster cluster(Game game, BuildCard.Group group, BuildAdvice.Measure m, int level, HousingMarket.Forecast homes...` |  |

