# ChainPictureCheck.java - 213 lines · 12 methods · 2 constants · harnesses

`ham/citybuildersim/ChainPictureCheck.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> The whole chain's picture held to the sale record and every sector's own View (UX26).
> WHY. A plausible diagram can omit a trade, inflate a hairline or carry books' money as a sale record.
> Both fixtures are played, including the full 2,400-month city, and every trade is checked independently.

**Uses:** [ChainView](ChainView.md) (47), [Sankey](Sankey.md) (13), [Sectors](Sectors.md) (11), [RefineryView](RefineryView.md) (10), [Game](Game.md) (8), [Good](Good.md) (7), [Trade](Trade.md) (6), [LongPlaytest](LongPlaytest.md) (5), [ChainPaneCheck](ChainPaneCheck.md) (4), [SectorView](SectorView.md) (4), [SectorFlow](SectorFlow.md) (4), [Formats](Formats.md) (3), [Sector](Sector.md) (3), [Refining](Refining.md) (3), [GameFiles](GameFiles.md) (2), [PortDivision](PortDivision.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [FollowBench](FollowBench.md) (1), [GoodsMarket](GoodsMarket.md) (1), [Haulage](Haulage.md) (1), [FreightView](FreightView.md) (1)

**Used by (1):** [ChainPaneCheck](ChainPaneCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 16 | `ChainPictureCheck.loadedPictures` | `new ArrayList<>()` |  |
| 17 | `ChainPictureCheck.out` | `System.out, quiet = new PrintStream(OutputStream.nullOutputStream())` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 15 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 200 | **type** `public final class ChainPictureCheck` | The whole chain's picture held to the sale record and every sector's own View (UX26). |
| 18 | 4 | `public static void check(String label, boolean ok, Object detail)` |  |
| 22 | 1 | `static boolean cent(double a, double b)` |  |
| 23 | 1 | `static void silently(Runnable action)` |  |
| 25 | 26 | `public static void main(String[] args) throws Exception` |  |
| 53 | 5 | `static void resetProbe() throws ReflectiveOperationException` | Each city must start the fixture player's advisor cadence at the same place as its standalone PagePictures run. |
| 59 | 1 | **type** `record Pair(String from, String to, Good good)` |  |
| 60 | 7 | `static String party(String raw, boolean seller)` |  |
| 68 | 77 | `static void run(String name, Game game)` |  |
| 146 | 20 | `static void named(Game g, ChainView.Chain c)` |  |
| 167 | 15 | `static void widths(ChainView.Chain c, Sankey s)` |  |
| 183 | 10 | `static void refinery(Game g)` |  |
| 195 | 11 | `static void refineryFixture(Game g)` | A partial run is supplied explicitly: returning a raw rate or litres must fail even on a city with idle units. |
| 207 | 6 | `static void returns()` |  |

