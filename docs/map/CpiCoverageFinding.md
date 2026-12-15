# CpiCoverageFinding.java - 370 lines · 14 methods · 3 constants · model

`ham/citybuildersim/CpiCoverageFinding.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Nine-component CPI coverage, comparable prices, and native saved observations.
> WHY: closing fleets cannot recover purchases, and a pump/queue unit-value average
> can move with unchanged prices. Exercise both actual transactions and index math.

**Uses:** [PriceIndex](PriceIndex.md) (73), [CpiReferenceFinding](CpiReferenceFinding.md) (14), [Game](Game.md) (11), [HistorySave](HistorySave.md) (9), [Good](Good.md) (9), [Motoring](Motoring.md) (7), [Household](Household.md) (3), [GameFiles](GameFiles.md) (2), [JobType](JobType.md) (2), [OptionalReads](OptionalReads.md) (1), [SaveInputs](SaveInputs.md) (1), [HouseholdBalance](HouseholdBalance.md) (1), [Founding](Founding.md) (1)

**Used by (1):** [MonetaryCheck](MonetaryCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 16 | `CpiCoverageFinding.FEES` | `{ 2, 1,.5,.1 }, FEE_SPEND = { 5, 3, 2, 0 }` |  |
| 17 | `CpiCoverageFinding.SAVED_AT` | `Pattern.compile("(\"savedAt\"\\s*:\\s*)[0-9]+")` |  |
| 18 | `CpiCoverageFinding.SAVE_PAIR_TOKEN` | `Pattern.compile("(\"savePairToken\"\\s*:\\s*\")[^\"]+(\")")` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `private static int nativeRead` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 356 | **type** `public final class CpiCoverageFinding` | Nine-component CPI coverage, comparable prices, and native saved observations. |
| 21 | 1 | `private static void check(String label, boolean ok)` |  |
| 22 | 1 | `private static void close(String label, double actual, double expected)` |  |
| 23 | 1 | `private static void quietly(Runnable action)` |  |
| 25 | 5 | `private static PriceIndex based(double[] prices, double[] spend)` |  |
| 31 | 81 | `private static void priceMath()` |  |
| 113 | 2 | **type** `private record Guards(Motoring.NewTrade cars, Motoring.PetrolPrices petrol, double fuel, double litres, dou...` |  |
| 116 | 7 | `private static Guards guards(Game g)` |  |
| 125 | 6 | `private static List<Double> currentInputs(Game g)` | The changed current acquisition inputs, whose existing ledgers/observations must also survive a load. |
| 132 | 34 | `private static void readsAndHistory(Game g)` |  |
| 168 | 35 | `private static void normalFuelPeriods(Game g)` | Two ordinary complete months distinguish the struck and current acquisition books. |
| 205 | 16 | `private static String nativeText(GameFiles files, boolean history) throws Exception` | Preserve all serialized text except the current job's pair token and wall-clock timestamp; cityId stays exact. |
| 223 | 35 | `private static void cachedInputs(Game g, String label, String role) throws Exception` | Bounded read-only evidence for money inputs not represented by the native save's cached totals. |
| 259 | 39 | `private static void nativeTwins(Game g, GameFiles files, String label) throws Exception` |  |
| 299 | 65 | `static int run() throws Exception` |  |
| 365 | 5 | `public static void main(String[] args) throws Exception` |  |

