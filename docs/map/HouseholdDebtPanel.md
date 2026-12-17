# HouseholdDebtPanel.java - 171 lines · 7 methods · 2 constants · interface

`ham/citybuildersim/ui/HouseholdDebtPanel.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The debt survey on Household money, after HS3's stage page (HC1/HC2).

**Uses:** [Palette](Palette.md) (24), [DebtStatistics](DebtStatistics.md) (19), [Kept](Kept.md) (19), [PayTier](PayTier.md) (5), [PanelPieces](PanelPieces.md) (5), [PeopleScreen](PeopleScreen.md) (5), [Game](Game.md) (2), [Pieces](Pieces.md) (1)

**Used by (2):** [PanelBench](PanelBench.md), [PeopleScreen](PeopleScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 107 | `HouseholdDebtPanel.TOGGLE_UNIT` | `190, TOGGLE_YEAR = 270` | How wide the two toggles' chips run before they wrap: the unit's two and the survey's two, so the row fits the panel's card. |
| 123 | `HouseholdDebtPanel.WIDE_STRIP` | `900, CAPTION_COL = 64` | How wide Wide's chips run before they wrap, and the column its filters' captions stand in. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 18 | `String tier` |  |
| 19 | `boolean adult, annual` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 155 | **type** `final class HouseholdDebtPanel` | The debt survey on Household money, after HS3's stage page (HC1/HC2). |
| 22 | 14 | `DebtStatistics.Snapshot snapshot(Game game)` | Read the selected population and year from the model's own statistics. |
| 37 | 9 | `static String stageName(DebtStatistics.Stage s)` |  |
| 51 | 54 | `VBox draw(Game game, Runnable redraw, boolean details, boolean narrow)` | Cards lead with the share affected; the full comparison remains behind details. |
| 110 | 11 | `private static javafx.scene.Node filterRow(String caption, javafx.scene.layout.FlowPane strip, boolean narrow)` | A filter's strip of chips under (the panel) or beside (Wide) a small caption that names it, wrapped to the room it has. |
| 126 | 36 | `VBox table(DebtStatistics.Snapshot s)` | Each kind's amounts are among holders; the late rates name their denominator. |
| 163 | 6 | `private static Label heading(String text)` |  |
| 170 | 1 | `private static String pct(double value)` |  |

