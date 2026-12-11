# BuildingLook.java - 309 lines · 22 methods · 8 constants · interface

`ham/citybuildersim/ui/BuildingLook.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> What a building looks like wherever it is named: its icon and its colour, asked in one place.
> 
> WHY THIS EXISTS
> 
> Every kind on Build was the same tall card of words: 174 of them told apart by their names alone, an icon only for the
> fourteen categories and the sixteen goods, and one colour for the lot. Jerus's UX1 asked for "an icon and colour per
> building". Build (UX7), the map's card (UX5) and Construction each need the same answer, so it is here and not in any of
> them: ask of(building), and draw its icon with Pieces.icon in its colour.
> 
> THE ICON
> 
> An object per kind: the thing the building works with or looks like, on Icons' grid. A kind that is another at a different
> size wears the other's outline over a bar, a short one under the smaller and a long one under the larger, so two sizes of
> a vessel read as one thing in two sizes and not as two things. A group has a base glyph besides, its best known member's.
> 
> THE COLOUR
> 
> A hue per family and a shade per kind. The families are UX1's five of Industry's groups, the city's own five categories
> (the people area's teal, as their screens) and the market's other eight (the business area's violet); a kind takes one of
> its family's five steps by its place in its group, darkest first, and a kind alone in its group the middle one, which is
> the family's own colour. Palette holds the steps and what they promise. Two groups of one family share steps, and two
> kinds of a long group one step; the icon is what tells them apart then, and no two kinds share an icon.
> 
> A BUILDING ADDED LATER, with no line in the table, gets its group's base glyph and its family's colour: it draws, and looks
> like its group. BuildingDataCheck reds once two kinds of a group share both, which is when the line is owed. The table is by
> id, which is permanent; the groups are by the heading BuildCard compares a building under.

**Uses:** [Icons](Icons.md) (222), [Palette](Palette.md) (7), [BuildingsTemplate](BuildingsTemplate.md) (5), [BuildAdvice](BuildAdvice.md) (4), [BuildCard](BuildCard.md) (2)

**Used by (13):** [BottomConsole](BottomConsole.md), [BuildCardCheck](BuildCardCheck.md), [BuildCatalogue](BuildCatalogue.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [BuildTiles](BuildTiles.md), [BuildingDataCheck](BuildingDataCheck.md), [ConstructionScreen](ConstructionScreen.md), [KeptBench](KeptBench.md), [MapCards](MapCards.md), [MapHooksCheck](MapHooksCheck.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md)

## Sections

| line | section |
|---:|---|
| 43 | THE FAMILIES |
| 99 | THE LOOK |
| 141 | THE TABLE |
| 206 | · · the city's own |
| 230 | · · the market's other eight |
| 249 | · · industry: food |
| 254 | · · industry: metals |
| 265 | · · industry: making |
| 269 | · · industry: materials |
| 279 | · · industry: energy |

## Enum constants

| line | constant | says |
|---:|---|---|
| 49 | `BuildingLook.Family.FOOD` |  |
| 50 | `BuildingLook.Family.METALS` |  |
| 51 | `BuildingLook.Family.MAKING` |  |
| 52 | `BuildingLook.Family.MATERIALS` |  |
| 53 | `BuildingLook.Family.ENERGY` |  |
| 54 | `BuildingLook.Family.CITY` |  |
| 55 | `BuildingLook.Family.MARKET` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 153 | `BuildingLook.SHORT_BAR` | `" M10 22h4"` | The bar under a kind that is the smaller of its sizes, on the grid's last line. |
| 156 | `BuildingLook.LONG_BAR` | `" M3 22h18"` | The bar under a kind that is the larger. |
| 159 | `BuildingLook.SIZED` | `.8` | What an outline over a size's bar is drawn at, of the grid. |
| 162 | `BuildingLook.SIZED_RIGHT` | `2.4` | How far right such an outline stands, so it is centred over the bar. |
| 165 | `BuildingLook.SIZED_DOWN` | `-.4` | How far down it stands: a little up, so it clears the bar. |
| 204 | `BuildingLook.TABLE` | `{ group("Power", Icons.UTILITIES, plain(172, Icons.BOILER_HOUSE), plain(9, Ic...` | The table. |
| 293 | `BuildingLook.LINES` | `new LinkedHashMap<>()` | The table's lines by group. |
| 296 | `BuildingLook.KINDS` | `new LinkedHashMap<>()` | The table's kinds by id. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 57 | `private final String label` |  |
| 58 | `private final String[] steps` |  |
| 59 | `private final List<String> groups` |  |
| 169 | `final int id` |  |
| 170 | `final String icon` |  |
| 171 | `int place, of` |  |
| 181 | `final String group, base` |  |
| 182 | `final Kind[] kinds` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 39 | 271 | **type** `public final class BuildingLook` | What a building looks like wherever it is named: its icon and its colour, asked in one place. |
| 41 | 1 | `private BuildingLook()` |  |

### THE FAMILIES (lines 43-98)

| line | len | member | says |
|---:|---:|---|---|
| 48 | 36 | **type** `public enum Family` | A family of groups and the five steps of its hue: UX1's five of Industry's (which UX7 folds by), the city's own, and the market's other eight. |
| 61 | 5 | `Family(String label, String[] steps, String...groups)` _(in BuildingLook.Family)_ |  |
| 68 | 1 | `public String label()` _(in BuildingLook.Family)_ | The family's name, as a heading would say it. |
| 71 | 1 | `public String colour()` _(in BuildingLook.Family)_ | The family's own colour: its middle step. |
| 74 | 1 | `public List<String> steps()` _(in BuildingLook.Family)_ | The family's five steps, darkest first. |
| 77 | 1 | `public List<String> groups()` _(in BuildingLook.Family)_ | The groups of an Industry family, by BuildCard's headings; none for CITY and MARKET, which the category tells. |
| 80 | 3 | `String shade(int place, int of)` _(in BuildingLook.Family)_ | The shade of a group's kind, by its place among its `of` kinds: the steps shared out over them, darkest first, and the family's own for one alone. |
| 86 | 6 | `public static Family family(BuildingsTemplate t)` | The family of a building: its group's among Industry's five, else whether its category is one the city builds. |
| 94 | 4 | `public static Family family(String group)` | The Industry family a group is in, by BuildCard's heading; null for a group that is none of theirs. |

### THE LOOK (lines 99-140)

| line | len | member | says |
|---:|---:|---|---|
| 104 | 1 | **type** `public record Look(String icon, String colour)` | A building's icon (path data for Pieces.icon) and its colour. |
| 107 | 5 | `public static Look of(BuildingsTemplate t)` | What a building looks like; its group's base glyph in its family's colour when the table has no line for it. |
| 114 | 1 | `public static String icon(BuildingsTemplate t)` | A building's icon. |
| 117 | 1 | `public static String colour(BuildingsTemplate t)` | A building's colour. |
| 120 | 6 | `public static String groupIcon(BuildingsTemplate t)` | The base glyph of a building's group; its category's icon for a group the table has no line for (a new school's, whose level is its group). |
| 128 | 5 | `public static Map<Integer, String> listed()` | Every id the table has an icon for, and the heading of its line, in the table's order. |
| 135 | 5 | `public static Map<String, String> bases()` | Every group the table has a base glyph for, and the glyph, in its order. |

### THE TABLE (lines 141-309)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 10 | **type** `private static final class Kind` | A kind in the table: its id, its icon, and its place among its line's. |
| 173 | 4 | `Kind(int id, String icon)` _(in BuildingLook.Kind)_ |  |
| 180 | 10 | **type** `private static final class Line` | A line of the table: a group, its base glyph and its kinds. |
| 184 | 5 | `Line(String group, String base, Kind[] kinds)` _(in BuildingLook.Line)_ |  |
| 191 | 1 | `private static Line group(String heading, String base, Kind...kinds)` |  |
| 193 | 1 | `private static Kind plain(int id, String outline)` |  |
| 195 | 1 | `private static Kind small(int id, String outline)` |  |
| 197 | 1 | `private static Kind large(int id, String outline)` |  |
| 199 | 3 | `private static String sized(String outline, String bar)` |  |
| 298 | 11 | `static { ... }` |  |

