# ChainPaneCheck.java - 126 lines · 7 methods · 0 constants · interface

`ham/citybuildersim/ui/ChainPaneCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The combined picture on the real drawer, kept and built new at the same camera (UX26).

**Uses:** [ChainPane](ChainPane.md) (21), [ChainView](ChainView.md) (20), [ChainPictureCheck](ChainPictureCheck.md) (12), [Kept](Kept.md) (8), [Sankey](Sankey.md) (4), [FollowBench](FollowBench.md) (3), [SectorView](SectorView.md) (3), [Game](Game.md) (2), [SankeyPane](SankeyPane.md) (2)

**Used by (1):** [ChainPictureCheck](ChainPictureCheck.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 112 | **type** `public final class ChainPaneCheck` | The combined picture on the real drawer, kept and built new at the same camera (UX26). |
| 16 | 1 | `private ChainPaneCheck()` |  |
| 18 | 5 | `private static ChainPane draw(Kept.Pool pool, ChainView.Chain c, ChainPane.State state)` |  |
| 24 | 10 | `private static int[] pixels(ChainPane pane)` |  |
| 35 | 46 | `public static void run(Game game) throws Exception` |  |
| 82 | 6 | `private static int differing(int[] a, int[] b)` |  |
| 89 | 9 | `public static void afterLoad(ChainView.Chain empty) throws Exception` |  |
| 100 | 26 | `public static void stocksWithoutWorks(Game game) throws Exception` | Works and stocks are independent: a real View's tank must survive an empty works list. |

