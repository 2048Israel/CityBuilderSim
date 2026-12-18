# ReformDials.java - 495 lines · 29 methods · 5 constants · model

`ham/citybuildersim/ReformDials.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The paths a policy amount takes from a real step button to the proposed value in the new currency.

**Uses:** [KeptBench](KeptBench.md) (41), [ForeignAccounts](ForeignAccounts.md) (12), [DecisionLog](DecisionLog.md) (12), [Game](Game.md) (10), [Denomination](Denomination.md) (7), [MoneyWordsCheck](MoneyWordsCheck.md) (6), [Currency](Currency.md) (5), [ResearchView](ResearchView.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [TaxPolicy](TaxPolicy.md) (4), [Formats](Formats.md) (4), [PriceIndex](PriceIndex.md) (3), [Founding](Founding.md) (2), [LandManager](LandManager.md) (2), [LongTermBond](LongTermBond.md) (2), [GoodsMarket](GoodsMarket.md) (2), [Good](Good.md) (2), [Sectors](Sectors.md) (2), [BooksBench](BooksBench.md) (2), [GameFiles](GameFiles.md) (1), [LabourMarket](LabourMarket.md) (1), [Debt](Debt.md) (1), [BusinessInvestment](BusinessInvestment.md) (1), [BuildCard](BuildCard.md) (1)

**Used by (1):** [MoneyWordsCheck](MoneyWordsCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `ReformDials.FIELD` | `Field.ENGINEERING` |  |
| 29 | `ReformDials.KRONA` | `Pattern.compile("([−-]?)([0-9][0-9,.]*)(?:[kMBT])? kr\\b")` |  |
| 30 | `ReformDials.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 33 | `ReformDials.EXCHANGE_STEP` | `.01` | The peg, band centre and mint each advertise a one-percent step. |
| 36 | `ReformDials.FIXTURE_RATE` | `20` | The fixture's exchange rate in founding currency per US dollar. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 25 | 471 | **type** `final class ReformDials` | The paths a policy amount takes from a real step button to the proposed value in the new currency. |
| 26 | 1 | `private ReformDials()` |  |
| 38 | 4 | **type** `private record Grid(double min, double max, double step)` |  |
| 39 | 1 | `Grid dividedBy(double factor)` _(in ReformDials.Grid)_ |  |
| 40 | 1 | `double at(int steps)` _(in ReformDials.Grid)_ |  |
| 43 | 1 | **type** `private record Dial(String name, String key, KeptBench.Page page, Supplier<Slider> slider, Grid founding)` |  |
| 45 | 12 | `static void run() throws Exception` |  |
| 58 | 20 | `private static Game city()` |  |
| 79 | 64 | `private static void checkReform(double factor)` |  |
| 144 | 53 | `private static void checkCashSteps(Game game, KeptBench bench, double factor)` |  |
| 198 | 3 | `private static boolean isStep(String label, double amount)` |  |
| 202 | 5 | `private static ActionButton action(KeptBench bench, String prefix)` |  |
| 208 | 13 | `private static void checkBuybackPresets(Game game, KeptBench bench)` |  |
| 222 | 8 | `private static void checkBuybackPreset(KeptBench bench, KeptBench.Page page, String chip, double expected, String shown)` |  |
| 231 | 14 | `private static void checkFundingGap(Game game, KeptBench bench)` |  |
| 246 | 24 | `private static void checkInvestorEstimate(Game game, KeptBench bench)` |  |
| 271 | 6 | `private static void quoteGoldAtOneDollar(ForeignAccounts exchange)` |  |
| 278 | 89 | `private static void checkUnitLimit(Game game, KeptBench bench, double factor, Grid fuel)` |  |
| 368 | 7 | `private static void checkHistory(DecisionLog history, int before, String kind, String expected)` |  |
| 376 | 1 | `private static Grid grid(double min, double max, int steps)` |  |
| 377 | 1 | `private static Grid grid(ResearchView.Dial dial)` |  |
| 379 | 8 | `private static Dial policyDial(KeptBench bench, String name, String key, String area, String page, String title, Grid grid)` |  |
| 388 | 5 | `private static void fresh(KeptBench bench, KeptBench.Page page)` |  |
| 394 | 31 | `private static void checkDial(KeptBench bench, String when, double factor, Dial dial)` |  |
| 426 | 7 | `private static Button button(Slider bar, String text)` |  |
| 434 | 4 | `private static String reading(Slider bar)` |  |
| 439 | 14 | `private static boolean positiveStep(Slider bar)` |  |
| 454 | 4 | `private static boolean positiveAmount(String step)` |  |
| 459 | 18 | `private static void checkExchange(KeptBench bench, KeptBench.Page page, String when, String name, String key, double current, d...` |  |
| 478 | 8 | `private static String exchangeReading(KeptBench bench, String chip)` |  |
| 487 | 4 | `private static boolean positive(String words)` |  |
| 492 | 3 | `private static boolean close(double actual, double expected)` |  |

