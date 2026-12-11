# BuildCatalogue.java - 279 lines · 12 methods · 4 constants · interface

`ham/citybuildersim/ui/BuildCatalogue.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> What Wide opens on a Build category: every kind at once in a table, by family and group, in the same columns, and sorted by any of them
> (UX7; UX1's mockup 10).
> 
> WHY THIS EXISTS
> 
> The panel's tiles say what a building is and whose; to set sixty of them side by side - what each makes, its price, its price in months
> of what it adds, what its owner would make on it - is a table's work, and the sheet has the width for two of them abreast. A row is
> picked as a tile is, and the one card at the foot is the panel's (BuildScreen.chosen()).
> 
> The figures are BuildTiles', the panel's own: nothing is figured here.

**Uses:** [Palette](Palette.md) (41), [Kept](Kept.md) (40), [BuildTiles](BuildTiles.md) (22), [BuildPanel](BuildPanel.md) (9), [BuildScreen](BuildScreen.md) (6), [BuildAdvice](BuildAdvice.md) (5), [CityNeeds](CityNeeds.md) (4), [UserInterface](UserInterface.md) (2), [BuildCard](BuildCard.md) (2), [BuildingLook](BuildingLook.md) (2), [Pieces](Pieces.md) (2), [Money](Money.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (1):** [BuildScreen](BuildScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 37 | `BuildCatalogue.GROUP` | `108, NAME = 196, COUNT = 60, MAKES = 146, COST = 66, PRICE = 92, OWNER = 84, ...` | The columns' widths, in order: the group, the building, the city's, the market's, what it makes, all in, its price, its owner's month, its posts. |
| 40 | `BuildCatalogue.WIDE` | `GROUP + NAME + 2 * COUNT + MAKES + COST + PRICE + OWNER + POSTS, APART = 18` | A table's width, and the room between two. |
| 43 | `BuildCatalogue.ROW` | `20` | A row's height. |
| 140 | `BuildCatalogue.PADDED` | `" -fx-padding: 0 5 0 5;"` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `private final UserInterface ui` |  |
| 46 | `private final BuildScreen build` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 34 | 246 | **type** `final class BuildCatalogue` | What Wide opens on a Build category: every kind at once in a table, by family and group, in the same columns, and sorted by any of them (UX7; UX1's mockup 10). |
| 48 | 4 | `BuildCatalogue(UserInterface ui, BuildScreen build)` |  |
| 54 | 34 | `Region sheet(BuildAdvice.Category c, BuildTiles.Page whole, BuildTiles.Page shown, List<CityNeeds.Need> needs)` | The table: one column of groups, or two abreast where the sheet has the room, split where their rows are even. |
| 90 | 3 | **type** `private record Part(BuildTiles.Fold fold, BuildTiles.Cluster cluster, boolean open)` | A family's header, or a group of it. |
| 91 | 1 | `int rows()` _(in BuildCatalogue.Part)_ |  |
| 94 | 11 | `private VBox table(BuildAdvice.Category c, List<Part> parts, List<CityNeeds.Need> needs)` |  |
| 107 | 16 | `private HBox columns(BuildAdvice.Category c)` | The columns' names: a click sorts by one, a second puts the game's order back. |
| 124 | 15 | `private Label column(String words, double wide, Pos at, BuildTiles.Sort by, String tip)` |  |
| 142 | 8 | `private static Label cell(String words, double wide, Pos at)` |  |
| 152 | 34 | `private HBox group(BuildAdvice.Category c, BuildTiles.Cluster k, List<CityNeeds.Need> needs)` | A group: its name and its supply - a ring's reading, on the city's - down the side of its rows. |
| 188 | 4 | `private String measureWords(BuildTiles.Cluster k, List<CityNeeds.Need> needs)` | A ring's reading, for the side of its rows. |
| 194 | 68 | `private HBox row(BuildAdvice.Category c, BuildTiles.Cluster k, BuildTiles.Tile t, double scale)` | A building's row. |
| 264 | 7 | `private static HBox counted(long coming, long standing, String colour)` | A count's cell: what is on site of it, and what stands. |
| 272 | 7 | `private static void fixed(HBox box, double wide)` |  |

