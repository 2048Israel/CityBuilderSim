# CpiCoverageFinding.java - 409 lines · 17 methods · 3 constants · model

`ham/citybuildersim/CpiCoverageFinding.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Nine-component CPI coverage, comparable prices, and native saved observations.
> WHY: closing fleets cannot recover purchases, and a pump/queue unit-value average
> can move with unchanged prices. Exercise both actual transactions and index math.

**Uses:** [PriceIndex](PriceIndex.md) (73), [CpiReferenceFinding](CpiReferenceFinding.md) (15), [Game](Game.md) (14), [HistorySave](HistorySave.md) (9), [Good](Good.md) (9), [Motoring](Motoring.md) (7), [Household](Household.md) (3), [GameFiles](GameFiles.md) (3), [JobType](JobType.md) (2), [HouseholdBalance](HouseholdBalance.md) (1), [Founding](Founding.md) (1)

**Used by (1):** [MonetaryCheck](MonetaryCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 20 | `CpiCoverageFinding.FEES` | `{ 2, 1,.5,.1 }, FEE_SPEND = { 5, 3, 2, 0 }` |  |
| 21 | `CpiCoverageFinding.SAVED_AT` | `Pattern.compile("(\"savedAt\"\\s*:\\s*)[0-9]+")` |  |
| 22 | `CpiCoverageFinding.SAVE_PAIR_TOKEN` | `Pattern.compile("(\"savePairToken\"\\s*:\\s*\")[^\"]+(\")")` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 23 | `private static int nativeRead` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 391 | **type** `public final class CpiCoverageFinding` | Nine-component CPI coverage, comparable prices, and native saved observations. |
| 25 | 1 | `private static void check(String label, boolean ok)` |  |
| 26 | 1 | `private static void close(String label, double actual, double expected)` |  |
| 27 | 1 | `private static void quietly(Runnable action)` |  |
| 29 | 5 | `private static PriceIndex based(double[] prices, double[] spend)` |  |
| 35 | 81 | `private static void priceMath()` |  |
| 117 | 2 | **type** `private record Guards(Motoring.NewTrade cars, Motoring.PetrolPrices petrol, double fuel, double litres, dou...` |  |
| 120 | 7 | `private static Guards guards(Game g)` |  |
| 129 | 6 | `private static List<Double> currentInputs(Game g)` | The changed current acquisition inputs, whose existing ledgers/observations must also survive a load. |
| 136 | 34 | `private static void readsAndHistory(Game g)` |  |
| 172 | 35 | `private static void normalFuelPeriods(Game g)` | Two ordinary complete months distinguish the struck and current acquisition books. |
| 209 | 21 | `private static String nativeText(GameFiles files, boolean history) throws Exception` | Preserve every city/history datum except generated write and branch proof; cityId stays exact. |
| 232 | 11 | `private static boolean sameNative(String label, String expected, String actual)` | Raw snapshots above retain the evidence; a failure also names the exact differing root fields. |
| 244 | 5 | `private static void saveNative(Game game, String label)` |  |
| 251 | 35 | `private static void cachedInputs(Game g, String label, String role) throws Exception` | Bounded read-only evidence for money inputs not represented by the native save's cached totals. |
| 287 | 5 | `private static boolean sameTaxPayroll(Game expected, Game actual)` |  |
| 293 | 44 | `private static void nativeTwins(Game g, GameFiles files, String label) throws Exception` |  |
| 338 | 65 | `static int run() throws Exception` |  |
| 404 | 5 | `public static void main(String[] args) throws Exception` |  |

