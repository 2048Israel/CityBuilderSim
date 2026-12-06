# ChainPane.java - 171 lines · 14 methods · 1 constants · interface

`ham/citybuildersim/ui/ChainPane.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> Every sector on the one picture (UX26), on SankeyPane's drawer and camera.
> WHY. The stage list could name a business's purchases but could show neither its works nor a good's whole path.
> The chain model owns every figure; this pane only paints it. Camera and abroad state belong to the open view.

**Uses:** [ChainView](ChainView.md) (20), [Palette](Palette.md) (18), [Kept](Kept.md) (17), [Sankey](Sankey.md) (9), [SankeyPane](SankeyPane.md) (8), [Icons](Icons.md) (2), [SectorView](SectorView.md) (2), [Formats](Formats.md) (1), [IndustryView](IndustryView.md) (1)

**Used by (2):** [ChainPaneCheck](ChainPaneCheck.md), [SectorScreen](SectorScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 25 | `ChainPane.AFTER_LOAD` | `"Who sold to whom is drawn once a month has run."` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 29 | `public final SankeyPane.Camera camera` |  |
| 30 | `public boolean onlyAbroad` |  |
| 34 | `private final Kept.Pool pool` |  |
| 35 | `private ChainView.Chain chain` |  |
| 36 | `private State state` |  |
| 37 | `private SankeyPane drawer` |  |
| 38 | `private Label foot` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 148 | **type** `public final class ChainPane extends VBox` | Every sector on the one picture (UX26), on SankeyPane's drawer and camera. |
| 28 | 5 | **type** `public static final class State` | Session state, never saved and never reset by a redraw. |
| 31 | 1 | `public void reset()` _(in ChainPane.State)_ |  |
| 40 | 1 | `private ChainPane()` |  |
| 42 | 1 | `protected double computeMinWidth(double height)` |  |
| 44 | 7 | `protected void layoutChildren()` |  |
| 52 | 3 | `public static ChainPane of(ChainView.Chain chain, double width, double height, State state, Consumer<String> open)` |  |
| 56 | 36 | `public static ChainPane of(ChainView.Chain chain, double width, double height, State state, Consumer<String> open, java.util.fu...` |  |
| 93 | 7 | `private List<ChainView.Edge> edges(Sankey.Link link)` |  |
| 101 | 4 | `private void light(Sankey.Link link)` |  |
| 106 | 5 | `private String tip(Sankey.Link link)` |  |
| 112 | 3 | `private String label(String key)` |  |
| 116 | 1 | `public SankeyPane drawer()` |  |
| 117 | 1 | `public String foot()` |  |
| 118 | 1 | `public boolean onlyAbroad()` |  |
| 121 | 50 | **type** `private record Paint(Map<String, ChainView.Node> nodes) implements SankeyPane.NodePainter` | The paint stamp is the nodes' data, so a new equal snapshot paints nothing. |
| 122 | 48 | `public List<Node> paint(Sankey.Node node, Sankey.Box box)` _(in ChainPane.Paint)_ |  |

