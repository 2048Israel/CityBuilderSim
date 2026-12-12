# GovernmentPanel.java - 225 lines · 9 methods · 3 constants · interface

`ham/citybuildersim/ui/GovernmentPanel.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The Government tab drawn in the panel beside the map (UX10, mockup 4): the five figures, the three pages' chips, and
> the page in one column, each of its cards the wide page's own at the panel's width.
> 
> <p>WHY. The tab was drawn 1,480 px wide: two rings with the balance between them, a bridge of three tiles and two
> columns of steps, lists of six columns, cards three and four abreast. In the panel the figures are the same and come
> from the same methods ({@link GovernmentScreen#kpis}, {@link GovernmentScreen.Budget}); what stood side by side is
> stacked, the answer first, and a list's row takes two lines: what it is and what it came to, then its bar and its
> shares. The page's name and the way back are the frame's path line's, so no head is drawn over it.

**Uses:** [Kept](Kept.md) (41), [Palette](Palette.md) (33), [GovernmentScreen](GovernmentScreen.md) (15), [Pieces](Pieces.md) (12), [PanelPieces](PanelPieces.md) (7), [NationalAccounts](NationalAccounts.md) (3), [CityNeeds](CityNeeds.md) (3), [EconomyManager](EconomyManager.md) (2), [PolicyScreen](PolicyScreen.md) (1)

**Used by (1):** [GovernmentScreen](GovernmentScreen.md)

## Sections

| line | section |
|---:|---|
| 95 | · the bridge, walked downward |
| 135 | · a list's rows, two lines each |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `GovernmentPanel.ROW_SHARES` | `232, ROW_DOOR = 84` | How wide a list row's two shares are, and its door: the bar is what they leave, the same length in every row, so the bars compare. |
| 38 | `GovernmentPanel.BRIDGE_FOLD` | `5` | How many steps a column of the bridge shows before the rest fold: the wide page's. |
| 41 | `GovernmentPanel.ROW_RATE` | `56` | How much room a tax's rate takes at the foot of its row, before its door (UX20). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `private final GovernmentScreen gov` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 194 | **type** `final class GovernmentPanel` | The Government tab drawn in the panel beside the map (UX10, mockup 4): the five figures, the three pages' chips, and the page in one column, each of its cards the wide page's own at the panel's width. |
| 45 | 3 | `GovernmentPanel(GovernmentScreen gov)` |  |
| 50 | 17 | `void draw(EconomyManager em, NationalAccounts na, List<CityNeeds.Need> all)` | The page on show: the figures and the chips, which stay, and the page under them in its scroller. |
| 69 | 10 | `Region figures(NationalAccounts na, List<CityNeeds.Need> all)` | The five figures in one row, the wide strip's own, each with the note that fits a fifth of the panel. |
| 81 | 8 | `HBox doors()` | The tab's (i) and the two doors every page of it has, at the page's foot: the wide head's. |
| 91 | 3 | `private void overview(VBox page, EconomyManager em, NationalAccounts na, List<CityNeeds.Need> all)` | The Overview: the screen's own, at the panel's width (UX20: the head, the alarm, the three counts, the month as a flow, the central bank's line, the year against the economy). |

### the bridge, walked downward (lines 95-134)

| line | len | member | says |
|---:|---:|---|---|
| 98 | 18 | `VBox bridge(List<Anchor> anchors, List<List<BridgeStep>> steps)` | FROM EARNED TO BANKED as a walk down the panel: the three figures, and between each pair the steps. |
| 118 | 16 | `private VBox anchor(Anchor a)` | One figure the walk passes: its caption at the left, the figure at the right, its line and chips under it. |

### a list's rows, two lines each (lines 135-225)

| line | len | member | says |
|---:|---:|---|---|
| 138 | 12 | `VBox list(List<RankRow> rows, double scale)` | Revenue's and Spending's lines, ranked: the wide list's own rows, each on two lines. |
| 151 | 74 | `private List<Node> row(RankRow r, double pos, double neg)` |  |

