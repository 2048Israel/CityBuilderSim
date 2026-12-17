# Levers.java - 182 lines · 5 methods · 1 constants · interface

`ham/citybuildersim/ui/Levers.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The pieces a policy lever is drawn with: the dial card (dialCard(), 0.7.36)
> - the dial on a card with what it does beside it, which every dial on the
> Policy tab, since 0.7.38 the fare on Infrastructure and since 0.7.48 the
> fund's withdrawal on Finances are drawn with -
> and the arithmetic of snapping a slider to its step. The dial itself is
> Ladder (0.7.6), which knows nothing of the staged set; the wiring to it
> and the apply bar stay with the policy screen, because they read and
> write that set. The lever's head, the would-be rows and the preview's
> caveat sentence, which the cards replaced, went in 0.7.38 with their
> last caller.

**Uses:** [Kept](Kept.md) (19), [Palette](Palette.md) (17), [Ladder](Ladder.md) (2)

**Used by (5):** [CentralDials](CentralDials.md), [FundScreen](FundScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [OpeningPolicies](OpeningPolicies.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 37 | THE DIAL CARD (0.7.36) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 81 | `Levers.EFFECTS` | `420` | How wide the effects column is held beside the ladder. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 27 | 156 | **type** `public final class Levers` | The pieces a policy lever is drawn with: the dial card (dialCard(), 0.7.36) - the dial on a card with what it does beside it, which every dial on the Policy tab, since 0.7.38 the fare on Infrastructure and since 0.7.4... |
| 29 | 3 | `public static double snapped(double value, double min, double step)` |  |
| 33 | 3 | `public static boolean moved(double value, double from, double step)` |  |

### THE DIAL CARD (0.7.36) (lines 37-182)

| line | len | member | says |
|---:|---:|---|---|
| 65 | 14 | **type** `public record DialCard(String svg, String colour, String name, String info, String reading, String status, ...` | One dial card: its icon and the icon's colour; its name and the (i) behind it (null: none); the reading in large type and a line of status under it (either null: none); anything that sits over the ladder - its chips, ... |
| 72 | 6 | `public DialCard(String svg, String colour, String name, String info, String reading, String status, java.util.List<? extends ja...` _(in Levers.DialCard)_ | A card whose status stands as drawn: every card but a sector's own rate. |
| 89 | 5 | `public static VBox dialCard(DialCard d, double ladderWidth, boolean stacked)` | The card: the dial at the left `ladderWidth` wide and its effects at the right, or - `stacked`, in a narrow column - the effects under the dial. |
| 95 | 87 | `private static VBox drawCard(DialCard d, double ladderWidth, boolean stacked)` |  |

