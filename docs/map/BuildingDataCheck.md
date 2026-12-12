# BuildingDataCheck.java - 1,436 lines · 17 methods · 6 constants · harnesses

`ham/citybuildersim/BuildingDataCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The migration's safety net: buildings.json must produce exactly the templates
> the hardcoded definitions did.
> 
> Run against the real Gson, not a stub, because the whole risk of moving data
> out of code is that the two quietly disagree - a field that silently reads
> zero, an id that lands on the wrong building, a job tier that never loads.
> Field-by-field equality against the built-ins is the only check that catches
> that.
> 
> Since UX6 it holds the catalogue's look as well (look()): a building added to
> the file is a building a screen draws, so its icon and its colour are read
> here, beside its numbers.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (72), [Good](Good.md) (23), [BuildingType](BuildingType.md) (18), [HeavyIndustry](HeavyIndustry.md) (18), [BuildingLook](BuildingLook.md) (16), [Sectors](Sectors.md) (14), [Resource](Resource.md) (14), [CopperMining](CopperMining.md) (14), [JobType](JobType.md) (13), [BuildCard](BuildCard.md) (11), [Mining](Mining.md) (10), [CoalMining](CoalMining.md) (10), [Substations](Substations.md) (8), [BuildAdvice](BuildAdvice.md) (8), [PriceLevel](PriceLevel.md) (7), [BuildingManager](BuildingManager.md) (7), [Refining](Refining.md) (7), [Game](Game.md) (7), [WoodProducts](WoodProducts.md) (7), [Recipe](Recipe.md) (6), [Quarrying](Quarrying.md) (6), [Forestry](Forestry.md) (6), [CementConcrete](CementConcrete.md) (6), [Icons](Icons.md) (6), [Manufacturing](Manufacturing.md) (5), [Palette](Palette.md) (5), [BuildingCatalog](BuildingCatalog.md) (3), [EducationType](EducationType.md) (3), [SafetyType](SafetyType.md) (3), [GoldMining](GoldMining.md) (3)... and 14 more

## Sections

| line | section |
|---:|---|
| 168 | · · what the code says |
| 173 | · · what the file says |
| 212 | · · every field of every building |
| 387 | · · care types line up with the category |
| 440 | · · the sea is drawn by water works, and one of them (0.7.59) |
| 467 | · · fuel (0.7.62, batch K; spec-land 2.7) |
| 501 | · · the refinery's units (0.7.80, batch O4; spec-oil 2.3) |
| 550 | · · the phase-1 buyers and the forecourt (0.7.83, batch O6) |
| 602 | · · the oil storage (0.7.85, batch O8; spec-oil 2.8) |
| 635 | · · the ports (0.7.86, batch O9; spec-oil 2.9) |
| 657 | · · the oil at sea (0.7.91, batch O10; spec-oil 2.7, 2.11) |
| 701 | · · the site each stands on (0.7.110, batch I1) |
| 822 | · · a works' own power and its consumables (0.7.112, batch I2) |
| 883 | · · the old steel a yard takes, and the year each row first existed (0.7.123, batch I4) |
| 1008 | · · the raw coal a preparation plant washes (0.7.126, batch I6) |
| 1025 | · · and every profession has exactly one school |
| 1044 | · · every list of recipes is one the model can run (R1c) |
| 1078 | · · ids are unique, which the saves depend on |
| 1091 | · · the manager actually uses the file |
| 1103 | · · what each looks like |
| 1137 | THE ICON AND THE COLOUR (UX6, 2026-11-30) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 64 | `BuildingDataCheck.HISTORICAL_CREWS` | `""" 2 PB2=1/1 B5=0/0 3 electric-drive=0/0 5 PB2=4/2 B5=2/0 7 electric-drive=0...` | Basic crew totals by recipe, and per-building crew deltas at full and half absence, from dceca0dc5. |
| 1148 | `BuildingDataCheck.LEGIBLE` | `4` | How light a colour is against a ground, at the least, to be a line or an icon's stroke (WCAG's ratio; the chart lines' rule). |
| 1151 | `BuildingDataCheck.FAMILIES_APART` | `6` | How far apart two families' own colours stand, in hundredths of OKLab: told apart side by side, with their groups' names beside them. |
| 1154 | `BuildingDataCheck.FROM_A_VERDICT` | `5` | How far from a verdict every building's colour stands, in hundredths of OKLab. |
| 1157 | `BuildingDataCheck.STEP` | `4.5` | How much lighter each step of a family is than the one before, in hundredths of OKLab's lightness. |
| 1160 | `BuildingDataCheck.TELL_APART` | `12` | How many pixels of ink two kinds' icons differ by at 20 px, of the hundred or so each draws. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 32 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 30 | 1407 | **type** `public class BuildingDataCheck` | The migration's safety net: buildings.json must produce exactly the templates the hardcoded definitions did. |
| 34 | 7 | `static void check(String label, double actual, double expected)` |  |
| 43 | 4 | `static BuildingsTemplate byId(List<BuildingsTemplate> data, int id)` | The building with this id in a list of templates, or null. |
| 48 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 54 | 3 | `static boolean near(double a, double b)` | Two money figures built differently (a sum of a price and a price times units, against the study's product) are the same to a billionth: floating point only. |
| 59 | 3 | `static double todays(double atFounding)` | A building's cash in the thousands of today's prices, as the data file writes it: the pinned figures below are the study's (EP1: priced at the founding's level, times PriceLevel.FACTOR). |
| 119 | 3 | `private static int basicCrew(Recipe recipe)` |  |
| 123 | 42 | `private static void historicalCrews(List<BuildingsTemplate> data)` |  |
| 166 | 946 | `public static void main(String[] args)` |  |
| 1114 | 22 | `static void sectorIcons()` | Every sector its own icon on the Sectors list (UX21): a new sector without a line in Icons.ofSector falls to the generic one and is red here, and so is one that wears another sector's. |

### THE ICON AND THE COLOUR (UX6, 2026-11-30) (lines 1137-1436)

| line | len | member | says |
|---:|---:|---|---|
| 1162 | 186 | `static void look(List<BuildingsTemplate> data)` |  |
| 1350 | 23 | `static List<double[]> strokes(String path)` | An SVG path's strokes as JavaFX reads them, each a straight piece from (x, y) to (x, y), its curves flattened to a hundredth of the grid; null for one SVGPath cannot read. |
| 1375 | 10 | `static double[] box(List<double[]> strokes)` | The box an outline's strokes lie in: its left, top, right and bottom. |
| 1387 | 16 | `static float[] ink(List<double[]> strokes)` | The ink of an outline at 20 px, two units wide with round ends as Pieces.icon strokes it: each pixel's part covered, at nine points a pixel. |
| 1405 | 8 | `static double[] light(String colour)` | A colour's red, green and blue, as light and not as the byte. |
| 1415 | 5 | `static double contrast(String a, String b)` | WCAG's contrast of two colours, from 1 to 21. |
| 1422 | 8 | `static double[] oklab(String colour)` | A colour in OKLab: its lightness from 0 to 1, and its two axes of hue. |
| 1432 | 4 | `static double apart(String a, String b)` | How far apart two colours look, in hundredths of OKLab. |

