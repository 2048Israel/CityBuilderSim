# StepsCheck.java - 445 lines · 13 methods · 0 constants · harnesses

`ham/citybuildersim/StepsCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> Magnitude controls follow the figure and bond lots follow the month's money.
> 
> WHAT THIS HAS TO PROVE (SZ1):
> 1. Empty, small, large and billion-sized figures follow one leading-digit
>    rule, with no duplicate step and no step below the caller's least.
> 2. Every instrument's dial is priced at 1900, reference and hyperinflated
>    levels, with positive round lots and the minimum-issue cap caused.
> 3. The city's live lot API reads its price index, currency unit and minimum.
> 4. Real presses on a large building card and a large fund transfer move
>    large figures, and the card's next labels follow the new magnitude.
> 5. (UX7) On Build's page a count typed on a tile that is folded or filtered
>    away is an order of the page: the bar, its keys' caption, Enter and
>    Backspace have it; what empties a page is said; a ring opened from
>    another screen is on show whatever was filtered; a billion of three
>    kinds is three billion.
> Restoring the old fixed lots or fixed UI steps must fail this harness.

**Uses:** [BondMarket](BondMarket.md) (16), [BuildTiles](BuildTiles.md) (14), [Ladder](Ladder.md) (13), [MagnitudeSteps](MagnitudeSteps.md) (11), [BuildAdvice](BuildAdvice.md) (11), [Game](Game.md) (8), [KeptBench](KeptBench.md) (8), [Denomination](Denomination.md) (7), [PriceIndex](PriceIndex.md) (7), [PriceLevel](PriceLevel.md) (7), [CityNeeds](CityNeeds.md) (6), [BuildCard](BuildCard.md) (3), [Rollover](Rollover.md) (3), [Auction](Auction.md) (3), [GameFiles](GameFiles.md) (2), [Founding](Founding.md) (1), [DebtQuote](DebtQuote.md) (1), [KeptCheck](KeptCheck.md) (1)

## Fields (state)

| line | field | says |
|---:|---|---|
| 35 | `static int fails` |  |
| 36 | `static PrintStream out` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 34 | 412 | **type** `public final class StepsCheck` | Magnitude controls follow the figure and bond lots follow the month's money. |
| 38 | 4 | `static void check(String label, boolean ok)` |  |
| 43 | 4 | `static void close(String label, double actual, double expected)` |  |
| 48 | 3 | `static void countSteps(String label, double value, double...expected)` |  |
| 52 | 22 | `static void moneySteps()` |  |
| 76 | 37 | `static void ladderGrids() throws ClassNotFoundException` | The slider and button-only paths both require a grid with an explicit unit. |
| 114 | 5 | `static boolean round(double lot)` |  |
| 120 | 5 | `static<T> T fx(java.util.concurrent.Callable<T> call) throws Exception` |  |
| 127 | 9 | `static void uniformPrices(Game game, double level, int month)` | Every component changes equally, so the model's actual basket has this price ratio regardless of its weights. |
| 137 | 1 | `static long site(Game g, String name)` |  |
| 140 | 4 | `static boolean goes(Game g, BuildTiles.Tile t)` | Whether a run of five of a kind is placed at once: its ground, its licences and the cash are there. |
| 146 | 134 | `static void hiddenOrders(Game game) throws Exception` | Section 5: Build's page in the panel, its families folded and its filters pressed as a player presses them. |
| 281 | 6 | `static<T> T quiet(java.util.concurrent.Callable<T> call) throws Exception` |  |
| 288 | 157 | `public static void main(String[] args) throws Exception` |  |

