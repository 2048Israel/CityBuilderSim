# FoundingMoney.java - 79 lines · 7 methods · 4 constants · model

`ham/citybuildersim/FoundingMoney.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The historical quotes offered to a founder (CUR2).
> The city's own path starts in 1900, so even a Random city's opening quote
> comes from the last historical year. Only the initial scale is borrowed.

**Uses:** [WorldData](WorldData.md) (6), [Nations](Nations.md) (6), [ForeignAccounts](ForeignAccounts.md) (1), [Money](Money.md) (1), [Founding](Founding.md) (1)

**Used by (5):** [Currency](Currency.md), [CurrencyTable](CurrencyTable.md), [FoundingScreen](FoundingScreen.md), [NewGameCheck](NewGameCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `FoundingMoney.FILE` | `world()` | Codes alone are needed by generated cities. |
| 35 | `FoundingMoney.RESERVED` | `reservedCodes()` |  |
| 49 | `FoundingMoney.Table.BY_NUMBER` | `read()` |  |
| 50 | `FoundingMoney.Table.COUNTRIES` | `BY_NUMBER.values().stream().sorted(java.util.Comparator.comparing(Quote : : c...` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 64 | **type** `public final class FoundingMoney` | The historical quotes offered to a founder (CUR2). |
| 17 | 1 | `private FoundingMoney()` |  |
| 20 | 1 | **type** `public record Quote(String country, String iso3, String code, double rate)` | A country's model for the city's own money. |
| 22 | 10 | `private static WorldData world()` |  |
| 37 | 8 | `private static Set<String> reservedCodes()` |  |
| 46 | 1 | `static boolean reserved(String code)` |  |
| 48 | 21 | **type** `private static final class Table` |  |
| 53 | 15 | `private static Map<Integer, Quote> read()` _(in FoundingMoney.Table)_ |  |
| 70 | 1 | `public static List<Quote> countries()` |  |
| 73 | 6 | `public static Quote at(String country, double lat, double lon)` | Prefer the place's named country near borders and coasts. |

