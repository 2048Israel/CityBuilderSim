# BuildMenuCheck.java - 433 lines · 4 methods · 2 constants · harnesses

`ham/citybuildersim/BuildMenuCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Verifies that every building in the game can describe itself. Not part of the
> game.
> 
> WHY THIS EXISTS
> 
> The build menu's info card carries no written text at all - every sentence on
> it is derived from the building's own fields, so that no description can ever
> describe a building as it was two rebalances ago. That buys accuracy at the
> cost of a specific new failure: production1 is tonnes of ore in a mine,
> construction points in a depot, kilowatts in a power plant and units of food
> in a mill, and capacity is people in a house, shelf stock in a shop,
> warehouse space in a mill and treatments in a clinic. A card that reads the
> wrong one produces a confident sentence about the wrong number, which is
> worse than no sentence at all - and it produces it silently, because the
> string still formats.
> 
> So this prints the description of every building, which is how a person
> checks the mapping, and asserts the things a person would not notice: that
> every building says SOMETHING, that no sentence carries a null or a NaN, and
> that every JobType has a label. The last one is the trap with a fuse on it -
> add a JobType and the card silently falls back to printing the enum constant
> at a player.
> 
> It exits 1 on any failure (BMD1): until 2026-11-30 it printed "4 check(s)
> failed" for the Research Labs' empty cards and ended 0, so the suite, the
> gate and the judge all read it green.

**Uses:** [BuildAdvice](BuildAdvice.md) (14), [BuildingsTemplate](BuildingsTemplate.md) (9), [BuildTiles](BuildTiles.md) (7), [Currency](Currency.md) (7), [Game](Game.md) (5), [UserInterface](UserInterface.md) (4), [BuildCard](BuildCard.md) (4), [BridgeWorks](BridgeWorks.md) (4), [TaxPolicy](TaxPolicy.md) (4), [PowerDispatch](PowerDispatch.md) (3), [ResearchCatalog](ResearchCatalog.md) (3), [GameFiles](GameFiles.md) (2), [CareType](CareType.md) (2), [Money](Money.md) (2), [Formats](Formats.md) (2), [BuildingType](BuildingType.md) (2), [JobType](JobType.md) (2), [Markets](Markets.md) (2), [Good](Good.md) (2), [Research](Research.md) (1), [BuildingManager](BuildingManager.md) (1), [NewUnit](NewUnit.md) (1), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 190 | · · A BROKEN DESCRIPTION IS A FAULT (BMD1) |
| 210 | · · WHAT A LAB SAYS (BMD1) |
| 243 | · · EVERY JOB TYPE HAS A NAME |
| 272 | · · THE TWO PRICES AGREE WITH THE TILL |
| 352 | · · THE RECEIPT SERIAL COUNTS |
| 393 | · · THE BUILD TAB'S PAGES (0.7.24) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 50 | `BuildMenuCheck.NOTHING` | `Pattern.compile("^(?:Adds\|Carries\|Desalinates\|Generates\|Grows\|Handles\|Hauls\|H...` | A sentence whose first figure is nothing: "Carries 0 trips a month.", "Generates 0.0 kW of electricity." (BMD1: what the transit lines and the substations said). |
| 57 | `BuildMenuCheck.OF_ITSELF` | `Pattern.compile(".*\\b(\\w+) of \\1\\b.*")` | A count of a thing of itself: "120 cars of cars a month" (BMD1). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `private static int failures` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 396 | **type** `public class BuildMenuCheck` | Verifies that every building in the game can describe itself. |
| 42 | 6 | `private static void check(boolean condition, String what)` |  |
| 68 | 13 | `static List<String> faults(BuildingsTemplate t, List<String> lines)` | What is wrong with one building's sentences, empty for none. |
| 83 | 11 | `private static void lab(Game game, BuildingsTemplate t, String state, String says)` | A Research Lab's card in one state of its field's prize: its posts, its field, its owner and the prize, and the state's own sentence. |
| 95 | 338 | `public static void main(String[] args)` |  |

