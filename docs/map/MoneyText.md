# MoneyText.java - 193 lines · 36 methods · 1 constants · model

`ham/citybuildersim/MoneyText.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> A saved line of prose with amounts that are formatted in the city's current money on read.
> WHY (MKT1): currency reform changes the unit in which earlier decisions and reports are read.

**Uses:** [Currency](Currency.md) (3), [Formats](Formats.md) (2)

**Used by (16):** [Agriculture](Agriculture.md), [AutoBuilder](AutoBuilder.md), [Bank](Bank.md), [BusinessInvestment](BusinessInvestment.md), [DataSave](DataSave.md), [DecisionLog](DecisionLog.md), [EquipmentFit](EquipmentFit.md), [FoodProcessing](FoodProcessing.md), [Game](Game.md), [Inbox](Inbox.md), [Manufacturing](Manufacturing.md), [Mortgage](Mortgage.md), [Notice](Notice.md), [ProcessingSector](ProcessingSector.md), [Refining](Refining.md), [SpreadPlanner](SpreadPlanner.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 18 | `MoneyText.Style.SUM` |  |
| 18 | `MoneyText.Style.AMOUNT` |  |
| 18 | `MoneyText.Style.PRICE` |  |
| 18 | `MoneyText.Style.RATE` |  |
| 18 | `MoneyText.Style.CENTS` |  |
| 18 | `MoneyText.Style.FOUR_PLACES` |  |
| 18 | `MoneyText.Style.EXCHANGE_RATE` |  |
| 18 | `MoneyText.Style.WHOLE_THOUSANDS` |  |
| 18 | `MoneyText.Style.TENTH_THOUSANDS` |  |
| 18 | `MoneyText.Style.GROUPED_THOUSANDS` |  |
| 18 | `MoneyText.Style.CASH` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 120 | `MoneyText.Writer.END` | `'\uE001'` | Private-use characters survive String.trim() when the amount ends a line. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `private final String before` |  |
| 41 | `private final Double value` |  |
| 42 | `private final Style style` |  |
| 60 | `private final Part[] parts` |  |
| 61 | `private final String tail` |  |
| 121 | `private String prefix` |  |
| 122 | `private Map<String, MoneyText> tokens` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 178 | **type** `public final class MoneyText` | A saved line of prose with amounts that are formatted in the city's current money on read. |
| 17 | 20 | **type** `private enum Style` |  |
| 20 | 16 | `String render(double value, Currency own)` _(in MoneyText.Style)_ |  |
| 39 | 20 | **type** `private static final class Part` | Each amount carries its preceding literal. |
| 44 | 1 | `private Part()` _(in MoneyText.Part)_ |  |
| 46 | 5 | `private Part(String before, Double value, Style style)` _(in MoneyText.Part)_ |  |
| 52 | 4 | `public boolean equals(Object other)` _(in MoneyText.Part)_ |  |
| 57 | 1 | `public int hashCode()` _(in MoneyText.Part)_ |  |
| 63 | 1 | `private MoneyText()` |  |
| 65 | 4 | `private MoneyText(Part[] parts, String tail)` |  |
| 70 | 1 | `public static MoneyText text(String line)` |  |
| 72 | 1 | `boolean hasAmounts()` |  |
| 74 | 1 | `public boolean isEmpty()` |  |
| 76 | 1 | `public String render()` |  |
| 78 | 10 | `public String render(Currency own)` |  |
| 89 | 1 | `public MoneyText scaled(double scale)` |  |
| 91 | 1 | `public MoneyText copy()` |  |
| 93 | 13 | `private MoneyText duplicate(Double scale)` |  |
| 107 | 3 | `public boolean equals(Object other)` |  |
| 111 | 1 | `public int hashCode()` |  |
| 113 | 1 | `private static String literal(String fragment)` |  |
| 115 | 1 | `private static Double finite(double value)` |  |
| 118 | 75 | **type** `public static final class Writer` | Composes lines using ordinary string operations before keeping their numeric amounts. |
| 124 | 1 | `public String sum(double value)` _(in MoneyText.Writer)_ |  |
| 125 | 1 | `public String amount(double value)` _(in MoneyText.Writer)_ |  |
| 126 | 1 | `public String price(double value)` _(in MoneyText.Writer)_ |  |
| 127 | 1 | `public String paid(double value, long count)` _(in MoneyText.Writer)_ |  |
| 128 | 1 | `public String rate(double value)` _(in MoneyText.Writer)_ |  |
| 129 | 1 | `public String cents(double value)` _(in MoneyText.Writer)_ |  |
| 130 | 1 | `public String fourPlaces(double value)` _(in MoneyText.Writer)_ |  |
| 131 | 1 | `public String exchangeRate(double value)` _(in MoneyText.Writer)_ |  |
| 132 | 1 | `public String wholeThousands(double value)` _(in MoneyText.Writer)_ |  |
| 133 | 1 | `public String tenthThousands(double value)` _(in MoneyText.Writer)_ |  |
| 134 | 1 | `public String groupedThousands(double value)` _(in MoneyText.Writer)_ |  |
| 135 | 1 | `public String cash(double value)` _(in MoneyText.Writer)_ |  |
| 137 | 4 | `public String embed(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 142 | 3 | `private String number(double value, Style style)` _(in MoneyText.Writer)_ |  |
| 146 | 9 | `private String token(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 157 | 23 | `public MoneyText keep(String line)` _(in MoneyText.Writer)_ | Resolves this writer's markers and flattens embedded lines into the saved amounts. |
| 181 | 11 | `private static void append(MoneyText piece, StringBuilder before, List<Part> parts)` _(in MoneyText.Writer)_ |  |

