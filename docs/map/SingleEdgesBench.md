# SingleEdgesBench.java - 231 lines · 11 methods · 0 constants · interface

`ham/citybuildersim/ui/SingleEdgesBench.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The single-screen edge words as their actual painters drew them (UXE2).
> WHY. A canvas can clip words without producing an ellipsis or a node outside its parent;
> the endpoint fixtures read the painters' draw commands, and the date ticks' actual skin text.

**Uses:** [ResearchScreen](ResearchScreen.md) (11), [FinancesScreen](FinancesScreen.md) (11), [RankingsScreen](RankingsScreen.md) (9), [ResearchView](ResearchView.md) (7), [FollowBench](FollowBench.md) (5), [FrameBench](FrameBench.md) (5), [Palette](Palette.md) (4), [ResearchCatalog](ResearchCatalog.md) (2), [CityCalendar](CityCalendar.md) (2), [Rankings](Rankings.md) (2), [Debt](Debt.md) (2), [PagePictures](PagePictures.md) (2), [LandMap](LandMap.md) (2), [MapFrame](MapFrame.md) (2), [FinancesBench](FinancesBench.md) (1), [BorrowBench](BorrowBench.md) (1), [Game](Game.md) (1), [Landmasses](Landmasses.md) (1), [LandmassView](LandmassView.md) (1), [BuildAdvice](BuildAdvice.md) (1), [IslandChip](IslandChip.md) (1)

**Used by (1):** [DrawnEdgeCheck](DrawnEdgeCheck.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 33 | 199 | **type** `public final class SingleEdgesBench` | The single-screen edge words as their actual painters drew them (UXE2). |
| 34 | 1 | `private SingleEdgesBench()` |  |
| 37 | 2 | **type** `public record Word(String what, String text, double dot, double x, double y, double width, double height, d...` | One whole word and its edge: the plot for Research and dates, the canvas for ranks. |
| 41 | 20 | `public static List<Word> research(double width) throws Exception` | A real catalogue discovery found eighteen months early, at both ends of the timeline. |
| 63 | 13 | `public static List<Word> ranks(double width, int rank) throws Exception` | Both ranks at the real board's largest possible end, including every saved city. |
| 78 | 13 | `public static List<Word> dates(double width, int months) throws Exception` | January at the first and last price-path tick, at monthly and yearly scales. |
| 92 | 12 | `private static List<Word> dateWords(FinancesScreen.PathChart chart)` |  |
| 106 | 22 | `public static void openPricePath(FrameBench frame, Debt line) throws Exception` | The caused line's price path, opened and scrolled into view in the real ticket at this window size. |
| 130 | 6 | `public static void closePricePath(FrameBench frame, Debt line) throws Exception` | Retire only the test-owned line after all its reads, before another fixture advances a month. |
| 138 | 15 | `public static List<Word> onPage(FrameBench frame) throws Exception` | The same words on actual pages and docked tickets, after the real window has resized. |
| 155 | 30 | `public static List<String> cuts() throws Exception` | Each rule on caused JavaFX skins: its default ellipsis, a single glyph, and no room for even that. |
| 187 | 3 | **type** `public record ChipRead(String[] words, double anchorY, double canvasHeight, int completeInk, int visibleInk)` | The island's actual glyph ink, against a fully visible control at the same pixel phase. |
| 188 | 1 | `public boolean whole()` _(in SingleEdgesBench.ChipRead)_ |  |
| 192 | 39 | `public static List<ChipRead> islandInk(Game game, double width, double height) throws Exception` | A caused unlinked island panned to the centre and each vertical edge; the painter supplies all pixels. |

