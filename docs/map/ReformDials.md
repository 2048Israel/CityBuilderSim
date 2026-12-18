# ReformDials.java - 522 lines · 31 methods · 5 constants · model

`ham/citybuildersim/ReformDials.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The paths a policy amount takes from a real step button to the proposed value in the new currency.

**Uses:** [KeptBench](KeptBench.md) (44), [Game](Game.md) (13), [ForeignAccounts](ForeignAccounts.md) (12), [DecisionLog](DecisionLog.md) (12), [Denomination](Denomination.md) (11), [MoneyWordsCheck](MoneyWordsCheck.md) (7), [PriceIndex](PriceIndex.md) (6), [Currency](Currency.md) (5), [ResearchView](ResearchView.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [TaxPolicy](TaxPolicy.md) (4), [Formats](Formats.md) (4), [Founding](Founding.md) (3), [GameFiles](GameFiles.md) (2), [LandManager](LandManager.md) (2), [LongTermBond](LongTermBond.md) (2), [GoodsMarket](GoodsMarket.md) (2), [Good](Good.md) (2), [BooksBench](BooksBench.md) (2), [LabourMarket](LabourMarket.md) (1), [Debt](Debt.md) (1), [BusinessInvestment](BusinessInvestment.md) (1), [BuildCard](BuildCard.md) (1), [Sectors](Sectors.md) (1)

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
| 25 | 498 | **type** `final class ReformDials` | The paths a policy amount takes from a real step button to the proposed value in the new currency. |
| 26 | 1 | `private ReformDials()` |  |
| 38 | 4 | **type** `private record Grid(double min, double max, double step)` |  |
| 39 | 1 | `Grid dividedBy(double factor)` _(in ReformDials.Grid)_ |  |
| 40 | 1 | `double at(int steps)` _(in ReformDials.Grid)_ |  |
| 43 | 1 | **type** `private record Dial(String name, String key, KeptBench.Page page, Supplier<Slider> slider, Grid founding)` |  |
| 45 | 13 | `static void run() throws Exception` |  |
| 59 | 20 | `private static Game city()` |  |
| 80 | 64 | `private static void checkReform(double factor)` |  |
| 145 | 53 | `private static void checkCashSteps(Game game, KeptBench bench, double factor)` |  |
| 199 | 3 | `private static boolean isStep(String label, double amount)` |  |
| 203 | 5 | `private static ActionButton action(KeptBench bench, String prefix)` |  |
| 209 | 13 | `private static void checkBuybackPresets(Game game, KeptBench bench)` |  |
| 223 | 8 | `private static void checkBuybackPreset(KeptBench bench, KeptBench.Page page, String chip, double expected, String shown)` |  |
| 232 | 14 | `private static void checkFundingGap(Game game, KeptBench bench)` |  |
| 247 | 24 | `private static void checkInvestorEstimate(Game game, KeptBench bench)` |  |
| 272 | 6 | `private static void quoteGoldAtOneDollar(ForeignAccounts exchange)` |  |
| 279 | 12 | `private static PriceIndex raisePrices(Game game)` |  |
| 292 | 81 | `private static void checkUnitLimit(Game game, KeptBench bench, double factor, Grid fuel)` |  |
| 375 | 19 | `private static void checkNoFactorFits()` | At half a unit to the dollar the last power of ten can leave a gap below the limit. |
| 395 | 7 | `private static void checkHistory(DecisionLog history, int before, String kind, String expected)` |  |
| 403 | 1 | `private static Grid grid(double min, double max, int steps)` |  |
| 404 | 1 | `private static Grid grid(ResearchView.Dial dial)` |  |
| 406 | 8 | `private static Dial policyDial(KeptBench bench, String name, String key, String area, String page, String title, Grid grid)` |  |
| 415 | 5 | `private static void fresh(KeptBench bench, KeptBench.Page page)` |  |
| 421 | 31 | `private static void checkDial(KeptBench bench, String when, double factor, Dial dial)` |  |
| 453 | 7 | `private static Button button(Slider bar, String text)` |  |
| 461 | 4 | `private static String reading(Slider bar)` |  |
| 466 | 14 | `private static boolean positiveStep(Slider bar)` |  |
| 481 | 4 | `private static boolean positiveAmount(String step)` |  |
| 486 | 18 | `private static void checkExchange(KeptBench bench, KeptBench.Page page, String when, String name, String key, double current, d...` |  |
| 505 | 8 | `private static String exchangeReading(KeptBench bench, String chip)` |  |
| 514 | 4 | `private static boolean positive(String words)` |  |
| 519 | 3 | `private static boolean close(double actual, double expected)` |  |

