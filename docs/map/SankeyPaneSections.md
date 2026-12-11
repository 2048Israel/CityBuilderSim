# SankeyPaneSections.java - 337 lines · 15 methods · 3 constants · model

`ham/citybuildersim/SankeyPaneSections.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> SankeyCheck's sections 4 and 5: ui.SankeyPane on the page, kept across the clock's redraw, and its camera.
> 
> WHY (UX24, 2026-12-03). The pane needs the toolkit and a city with pages; sections 1 to 3 need neither, so these two stand
> in a class of their own and SankeyCheck runs them last. They borrow KeptCheck's picture months (picturesKept, againstNewHeld)
> rather than copy them, so the pane is held to what the refinery's and the industries' pictures are held to.

**Uses:** [KeptBench](KeptBench.md) (21), [SankeyPane](SankeyPane.md) (16), [Sankey](Sankey.md) (14), [SankeyCheck](SankeyCheck.md) (12), [KeptCheck](KeptCheck.md) (8), [Game](Game.md) (7), [Sector](Sector.md) (3), [LongPlaytest](LongPlaytest.md) (1), [GameFiles](GameFiles.md) (1), [SectorBooks](SectorBooks.md) (1), [SectorStatements](SectorStatements.md) (1), [SectorFlow](SectorFlow.md) (1)

**Used by (1):** [SankeyCheck](SankeyCheck.md)

## Sections

| line | section |
|---:|---|
| 90 | 4. THE PANE IS KEPT |
| 128 | 5. THE CAMERA |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `SankeyPaneSections.ZOOMS` | `{ 1, 2, 4 }` | The zooms every width is footed at: fit, 200% and 400%. |
| 33 | `SankeyPaneSections.HAIRLINE_ZOOMS` | `{ 1, 1.25, 1.5625, 2, 2.5, 3, 4, 5, 6, 8 }` | The zooms the hairline count is read at, fit to the most: it never rises along them. |
| 36 | `SankeyPaneSections.PX` | `.5` | A px, for a box in view. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 24 | 314 | **type** `final class SankeyPaneSections` | SankeyCheck's sections 4 and 5: ui.SankeyPane on the page, kept across the clock's redraw, and its camera. |
| 26 | 2 | `private SankeyPaneSections()` |  |
| 39 | 18 | `static void run() throws Exception` | Sections 4 and 5, the toolkit started (SankeyCheck.main starts it). |
| 59 | 9 | `static Game town() throws Exception` | The playtest's young town, founded on scratch of its own (section 3's became the city of millions). |
| 70 | 4 | `static int links(Game g, Sector s)` | The links of a sector's money Sankey this month, as The books' Picture draws it (SectorScreen.moneyCard's own call). |
| 76 | 7 | `static List<String> busiest(Game g)` | The sectors whose books' Picture draws the most links this month, the most first. |
| 85 | 4 | `static Pane pane(KeptBench bench)` | The first Sankey on the page, or null. |

### 4. THE PANE IS KEPT (lines 90-127)

| line | len | member | says |
|---:|---:|---|---|
| 94 | 33 | `static void kept(Game g, KeptBench bench, KeptBench.Page river, KeptBench.Page picture) throws Exception` |  |

### 5. THE CAMERA (lines 128-337)

| line | len | member | says |
|---:|---:|---|---|
| 132 | 101 | `static void camera(Game g, KeptBench bench, KeptBench.Page river, KeptBench.Page picture, String key, String other, String book...` |  |
| 235 | 9 | `static String fitFault(Pane p)` | Null where the pane stands at fit with every box inside its view, else what is not. |
| 246 | 8 | `static String inView(SankeyPane s, String key)` | Null where this node's box, as painted, stands inside the view at the camera, else where it stands. |
| 256 | 13 | `static String ownFault(Sankey.Layout L)` | Null where hairline() counts and sums exactly the bands under MIN_PX at the layout's scale, each drawn MIN_PX thick. |
| 271 | 11 | `static String hairlineRise(Sankey s, double w, double h)` | Null where the hairline count does not rise along HAIRLINE_ZOOMS, else where it does. |
| 284 | 11 | `static void tagOwnership() throws Exception` | A real rendered, model-free transition that used to leave Label.graphic detached from its skin. |
| 297 | 13 | `static void presentation(Game g) throws Exception` | The real river retains its ordinary presentation while the chain opts in. |
| 312 | 25 | `static void hairlineFixture() throws Exception` | A Sankey with a band too thin to see at fit: the zoom opens it, and the pane's count is its layout's. |

