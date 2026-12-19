# CurrencyTable.java - 154 lines · 9 methods · 2 constants · interface

`ham/citybuildersim/ui/CurrencyTable.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The country quotes behind More options. Only the founding page uses a country's name and sign as a template.

**Uses:** [Palette](Palette.md) (11), [FoundingMoney](FoundingMoney.md) (9), [Currency](Currency.md) (8), [SignFont](SignFont.md) (1), [Nations](Nations.md) (1)

**Used by (1):** [FoundingScreen](FoundingScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 24 | `CurrencyTable.ROWS` | `7` |  |
| 26 | `CurrencyTable.Choices.ENTRIES` | `entries()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 87 | `private final VBox rows` |  |
| 88 | `private final Button previous` |  |
| 89 | `private final Label count` |  |
| 90 | `private final TextField search` |  |
| 91 | `private final Consumer<Entry> pick` |  |
| 92 | `private int page` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 132 | **type** `final class CurrencyTable` | The country quotes behind More options. |
| 25 | 3 | **type** `private static final class Choices` |  |
| 29 | 1 | `static void prepare()` |  |
| 31 | 17 | **type** `record Entry(FoundingMoney.Quote quote, String name, String sign)` |  |
| 32 | 9 | `Currency forCity(String city)` _(in CurrencyTable.Entry)_ |  |
| 42 | 5 | `String words()` _(in CurrencyTable.Entry)_ |  |
| 50 | 4 | `static String decimal(double rate)` | An untouched quote keeps all the source precision behind the four significant figures. |
| 55 | 4 | `static Entry at(String country, double lat, double lon)` |  |
| 60 | 26 | `private static Map<FoundingMoney.Quote, Entry> entries()` |  |
| 94 | 12 | `CurrencyTable(Consumer<Entry> pick)` |  |
| 107 | 10 | `VBox body()` |  |
| 118 | 36 | `private void fill()` |  |

