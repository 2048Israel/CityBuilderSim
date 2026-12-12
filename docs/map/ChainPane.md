# ChainPane.java - 185 lines · 15 methods · 1 constants · interface

`ham/citybuildersim/ui/ChainPane.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Every sector on the one picture (UX26), on SankeyPane's drawer and camera.
> WHY. The stage list could name a business's purchases but could show neither its works nor a good's whole path.
> The chain model owns every figure; this pane only paints it. Camera and abroad state belong to the open view.

**Uses:** [ChainView](ChainView.md) (20), [Palette](Palette.md) (18), [Kept](Kept.md) (17), [SankeyPane](SankeyPane.md) (9), [Sankey](Sankey.md) (9), [Icons](Icons.md) (2), [SectorView](SectorView.md) (2), [Formats](Formats.md) (1), [IndustryView](IndustryView.md) (1)

**Used by (4):** [BooksBench](BooksBench.md), [ChainPaneCheck](ChainPaneCheck.md), [KeptBench](KeptBench.md), [SectorScreen](SectorScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 25 | `ChainPane.AFTER_LOAD` | `"Who sold to whom is drawn once a month has run."` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 29 | `public final SankeyPane.Camera camera` |  |
| 30 | `public boolean onlyAbroad` |  |
| 31 | `private SankeyPane clickDrawer` |  |
| 39 | `private final Kept.Pool pool` |  |
| 40 | `private ChainView.Chain chain` |  |
| 41 | `private State state` |  |
| 42 | `private SankeyPane drawer` |  |
| 43 | `private Label foot` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 162 | **type** `public final class ChainPane extends VBox` | Every sector on the one picture (UX26), on SankeyPane's drawer and camera. |
| 28 | 10 | **type** `public static final class State` | Session state, never saved and never reset by a redraw. |
| 32 | 5 | `public void reset()` _(in ChainPane.State)_ |  |
| 45 | 1 | `private ChainPane()` |  |
| 47 | 1 | `protected double computeMinWidth(double height)` |  |
| 49 | 7 | `protected void layoutChildren()` |  |
| 57 | 3 | `public static ChainPane of(ChainView.Chain chain, double width, double height, State state, Consumer<String> open)` |  |
| 61 | 36 | `public static ChainPane of(ChainView.Chain chain, double width, double height, State state, Consumer<String> open, java.util.fu...` |  |
| 99 | 7 | `public void navigationContext(Object context, java.util.function.BooleanSupplier active)` | This live page's navigation context; test-only panes need not opt in. |
| 107 | 7 | `private List<ChainView.Edge> edges(Sankey.Link link)` |  |
| 115 | 4 | `private void light(Sankey.Link link)` |  |
| 120 | 5 | `private String tip(Sankey.Link link)` |  |
| 126 | 3 | `private String label(String key)` |  |
| 130 | 1 | `public SankeyPane drawer()` |  |
| 131 | 1 | `public String foot()` |  |
| 132 | 1 | `public boolean onlyAbroad()` |  |
| 135 | 50 | **type** `private record Paint(Map<String, ChainView.Node> nodes) implements SankeyPane.NodePainter` | The paint stamp is the nodes' data, so a new equal snapshot paints nothing. |
| 136 | 48 | `public List<Node> paint(Sankey.Node node, Sankey.Box box)` _(in ChainPane.Paint)_ |  |

