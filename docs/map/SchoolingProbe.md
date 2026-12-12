# SchoolingProbe.java - 63 lines · 2 methods · 0 constants · interface

`ham/citybuildersim/ui/SchoolingProbe.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Reads the qualification ladder's actual drawing inputs without starting a JavaFX window.
> WHY (WG3/WS2). A correct after-cost model would still mislead if a bar read
> gross pay, clipped a negative value, or displayed a different verdict.
> 
> <p>UX20: the ladder's page is Services' Education > After school (it was Policy > Wages > The ladder); the inputs are
> ServicesScreen.rungFacts(), the step the page draws, and the posts under a step are People > Work's.

**Uses:** [ServicesScreen](ServicesScreen.md) (6), [SchoolingLadder](SchoolingLadder.md) (5), [Money](Money.md) (4), [PolicyScreen](PolicyScreen.md) (3), [PopulationManager](PopulationManager.md) (1), [WageBand](WageBand.md) (1)

**Used by (1):** [SchoolingPageCheck](SchoolingPageCheck.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 46 | **type** `public final class SchoolingProbe` | Reads the qualification ladder's actual drawing inputs without starting a JavaFX window. |
| 19 | 1 | `private SchoolingProbe()` |  |
| 21 | 42 | `public static List<String> differences(SchoolingLadder.View view, PopulationManager people)` |  |

