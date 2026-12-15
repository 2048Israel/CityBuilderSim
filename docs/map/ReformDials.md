# ReformDials.java - 317 lines · 21 methods · 5 constants · model

`ham/citybuildersim/ReformDials.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The paths a policy amount takes from a real step button to the proposed value in the new currency.

**Uses:** [KeptBench](KeptBench.md) (18), [ForeignAccounts](ForeignAccounts.md) (12), [DecisionLog](DecisionLog.md) (9), [Game](Game.md) (6), [Currency](Currency.md) (5), [ResearchView](ResearchView.md) (5), [TaxPolicy](TaxPolicy.md) (4), [Denomination](Denomination.md) (3), [MoneyWordsCheck](MoneyWordsCheck.md) (2), [Founding](Founding.md) (2), [Formats](Formats.md) (2), [GameFiles](GameFiles.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [LandManager](LandManager.md) (1), [LabourMarket](LabourMarket.md) (1)

**Used by (1):** [MoneyWordsCheck](MoneyWordsCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 23 | `ReformDials.FIELD` | `Field.ENGINEERING` |  |
| 24 | `ReformDials.KRONA` | `Pattern.compile("([−-]?)([0-9][0-9,.]*)(?:[kMBT])? kr\\b")` |  |
| 25 | `ReformDials.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 28 | `ReformDials.EXCHANGE_STEP` | `.01` | The peg, band centre and mint each advertise a one-percent step. |
| 31 | `ReformDials.FIXTURE_RATE` | `20` | The fixture's exchange rate in founding currency per US dollar. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 298 | **type** `final class ReformDials` | The paths a policy amount takes from a real step button to the proposed value in the new currency. |
| 21 | 1 | `private ReformDials()` |  |
| 33 | 4 | **type** `private record Grid(double min, double max, double step)` |  |
| 34 | 1 | `Grid dividedBy(double factor)` _(in ReformDials.Grid)_ |  |
| 35 | 1 | `double at(int steps)` _(in ReformDials.Grid)_ |  |
| 38 | 1 | **type** `private record Dial(String name, String key, KeptBench.Page page, Supplier<Slider> slider, Grid founding)` |  |
| 40 | 12 | `static void run() throws Exception` |  |
| 53 | 20 | `private static Game city()` |  |
| 74 | 58 | `private static void checkReform(double factor)` |  |
| 133 | 6 | `private static void quoteGoldAtOneDollar(ForeignAccounts exchange)` |  |
| 140 | 56 | `private static void checkUnitLimit(Game game, double factor, Grid fuel)` |  |
| 197 | 7 | `private static void checkHistory(DecisionLog history, int before, String kind, String expected)` |  |
| 205 | 1 | `private static Grid grid(double min, double max, int steps)` |  |
| 206 | 1 | `private static Grid grid(ResearchView.Dial dial)` |  |
| 208 | 8 | `private static Dial policyDial(KeptBench bench, String name, String key, String area, String page, String title, Grid grid)` |  |
| 217 | 5 | `private static void fresh(KeptBench bench, KeptBench.Page page)` |  |
| 223 | 31 | `private static void checkDial(KeptBench bench, String when, double factor, Dial dial)` |  |
| 255 | 7 | `private static Button button(Slider bar, String text)` |  |
| 263 | 4 | `private static String reading(Slider bar)` |  |
| 268 | 12 | `private static boolean positiveStep(Slider bar)` |  |
| 281 | 18 | `private static void checkExchange(KeptBench bench, KeptBench.Page page, String when, String name, String key, double current, d...` |  |
| 300 | 8 | `private static String exchangeReading(KeptBench bench, String chip)` |  |
| 309 | 4 | `private static boolean positive(String words)` |  |
| 314 | 3 | `private static boolean close(double actual, double expected)` |  |

