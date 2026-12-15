# MoneyText.java - 190 lines · 35 methods · 1 constants · model

`ham/citybuildersim/MoneyText.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> A saved line of prose with amounts that are formatted in the city's current money on read.
> WHY (MKT1): currency reform changes the unit in which earlier decisions and reports are read.

**Uses:** [Currency](Currency.md) (3), [Formats](Formats.md) (2)

**Used by (19):** [Agriculture](Agriculture.md), [AutoBuilder](AutoBuilder.md), [Bank](Bank.md), [BuildCardCheck](BuildCardCheck.md), [BusinessInvestment](BusinessInvestment.md), [DataSave](DataSave.md), [DecisionLog](DecisionLog.md), [EquipmentFit](EquipmentFit.md), [ExtractionSector](ExtractionSector.md), [FoodProcessing](FoodProcessing.md), [Game](Game.md), [Inbox](Inbox.md), [Manufacturing](Manufacturing.md), [Mortgage](Mortgage.md), [Notice](Notice.md), [ProcessingSector](ProcessingSector.md), [Refining](Refining.md), [SectorScreen](SectorScreen.md), [SpreadPlanner](SpreadPlanner.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 17 | `MoneyText.Style.SUM` |  |
| 17 | `MoneyText.Style.AMOUNT` |  |
| 17 | `MoneyText.Style.PRICE` |  |
| 17 | `MoneyText.Style.RATE` |  |
| 17 | `MoneyText.Style.CENTS` |  |
| 17 | `MoneyText.Style.FOUR_PLACES` |  |
| 17 | `MoneyText.Style.EXCHANGE_RATE` |  |
| 17 | `MoneyText.Style.WHOLE_THOUSANDS` |  |
| 17 | `MoneyText.Style.TENTH_THOUSANDS` |  |
| 17 | `MoneyText.Style.CASH` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 118 | `MoneyText.Writer.END` | `'\uE001'` | Private-use characters survive String.trim() when the amount ends a line. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final String before` |  |
| 39 | `private final Double value` |  |
| 40 | `private final Style style` |  |
| 58 | `private final Part[] parts` |  |
| 59 | `private final String tail` |  |
| 119 | `private String prefix` |  |
| 120 | `private Map<String, MoneyText> tokens` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 176 | **type** `public final class MoneyText` | A saved line of prose with amounts that are formatted in the city's current money on read. |
| 16 | 19 | **type** `private enum Style` |  |
| 19 | 15 | `String render(double value, Currency own)` _(in MoneyText.Style)_ |  |
| 37 | 20 | **type** `private static final class Part` | Each amount carries its preceding literal. |
| 42 | 1 | `private Part()` _(in MoneyText.Part)_ |  |
| 44 | 5 | `private Part(String before, Double value, Style style)` _(in MoneyText.Part)_ |  |
| 50 | 4 | `public boolean equals(Object other)` _(in MoneyText.Part)_ |  |
| 55 | 1 | `public int hashCode()` _(in MoneyText.Part)_ |  |
| 61 | 1 | `private MoneyText()` |  |
| 63 | 4 | `private MoneyText(Part[] parts, String tail)` |  |
| 68 | 1 | `public static MoneyText text(String line)` |  |
| 70 | 1 | `boolean hasAmounts()` |  |
| 72 | 1 | `public boolean isEmpty()` |  |
| 74 | 1 | `public String render()` |  |
| 76 | 10 | `public String render(Currency own)` |  |
| 87 | 1 | `public MoneyText scaled(double scale)` |  |
| 89 | 1 | `public MoneyText copy()` |  |
| 91 | 13 | `private MoneyText duplicate(Double scale)` |  |
| 105 | 3 | `public boolean equals(Object other)` |  |
| 109 | 1 | `public int hashCode()` |  |
| 111 | 1 | `private static String literal(String fragment)` |  |
| 113 | 1 | `private static Double finite(double value)` |  |
| 116 | 74 | **type** `public static final class Writer` | Composes lines using ordinary string operations before keeping their numeric amounts. |
| 122 | 1 | `public String sum(double value)` _(in MoneyText.Writer)_ |  |
| 123 | 1 | `public String amount(double value)` _(in MoneyText.Writer)_ |  |
| 124 | 1 | `public String price(double value)` _(in MoneyText.Writer)_ |  |
| 125 | 1 | `public String paid(double value, long count)` _(in MoneyText.Writer)_ |  |
| 126 | 1 | `public String rate(double value)` _(in MoneyText.Writer)_ |  |
| 127 | 1 | `public String cents(double value)` _(in MoneyText.Writer)_ |  |
| 128 | 1 | `public String fourPlaces(double value)` _(in MoneyText.Writer)_ |  |
| 129 | 1 | `public String exchangeRate(double value)` _(in MoneyText.Writer)_ |  |
| 130 | 1 | `public String wholeThousands(double value)` _(in MoneyText.Writer)_ |  |
| 131 | 1 | `public String tenthThousands(double value)` _(in MoneyText.Writer)_ |  |
| 132 | 1 | `public String cash(double value)` _(in MoneyText.Writer)_ |  |
| 134 | 4 | `public String embed(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 139 | 3 | `private String number(double value, Style style)` _(in MoneyText.Writer)_ |  |
| 143 | 9 | `private String token(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 154 | 23 | `public MoneyText keep(String line)` _(in MoneyText.Writer)_ | Resolves this writer's markers and flattens embedded lines into the saved amounts. |
| 178 | 11 | `private static void append(MoneyText piece, StringBuilder before, List<Part> parts)` _(in MoneyText.Writer)_ |  |

