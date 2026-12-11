# Settings.java - 161 lines · 7 methods · 4 constants · interface

`ham/citybuildersim/ui/Settings.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> A setting drawn as a setting (batch UX11): a choice of a few as rows with a ring, the one chosen filled, and what
> each does under its name; and a short choice as one switch of joined cells.
> 
> <p>WHY. Finances drew every setting as the page's own tabs, underlined words in a strip: the rollover's three modes,
> the highest yield it will take, what happens when the bank fails, the search's filters. A tab says "another page is
> behind this", and a press on one of these changed what the treasury does next month. A tab is
> {@link Pieces#chipStrip} or {@link PanelPieces#tabs}; a setting is one of these two.

**Uses:** [Kept](Kept.md) (25), [Palette](Palette.md) (23), [Pieces](Pieces.md) (3), [FinancesScreen](FinancesScreen.md) (1)

**Used by (9):** [CapChips](CapChips.md), [FinancesBench](FinancesBench.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [KeptBench](KeptBench.md), [Rankings](Rankings.md), [RankingsBench](RankingsBench.md), [RankingsCheck](RankingsCheck.md), [RankingsScreen](RankingsScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `Settings.RING` | `14, DOT = 6` | The ring's side, and the dot's in the chosen one. |
| 33 | `Settings.SIDE` | `6` | The words' room at an option's sides. |
| 36 | `Settings.NAME` | `"setting.option"` | The key in an option's properties for its name, for a bench to find it by. |
| 137 | `Settings.GROUND` | `"-fx-padding: 2; -fx-background-color: " + Palette.PANEL + "; -fx-background-...` | The ground a switch's options lie on. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 27 | 135 | **type** `final class Settings` | A setting drawn as a setting (batch UX11): a choice of a few as rows with a ring, the one chosen filled, and what each does under its name; and a short choice as one switch of joined cells. |
| 38 | 1 | `private Settings()` |  |
| 44 | 11 | `static VBox rows(String title, String info, String[] names, String current, String[] lines, String[] tips, Consumer<String> pick)` | A choice as rows: the title with its (i), and a row an option - its ring, its name, its line - with its whole words on hover. |
| 56 | 48 | `private static HBox row(String name, String line, String tip, boolean on, Consumer<String> pick)` |  |
| 105 | 9 | `private static void square(Region r, double side)` |  |
| 116 | 8 | `static HBox cells(String[] names, String current, Consumer<String> pick)` | A short choice as one switch: its options side by side on one ground, the chosen one raised on it. |
| 126 | 9 | `static FlowPane flowing(String[] names, String current, double wide, Consumer<String> pick)` | ...of more options than a row of the panel holds: they run on to the next row. |
| 140 | 21 | `private static List<Node> options(String[] names, String current, Consumer<String> pick)` |  |

