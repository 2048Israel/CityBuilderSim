# MoneyText.java - 209 lines · 38 methods · 1 constants · model

`ham/citybuildersim/MoneyText.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> A saved line of prose with amounts that are formatted in the city's current money on read.
> WHY (MKT1): currency reform changes the unit in which earlier decisions and reports are read.

**Uses:** [Currency](Currency.md) (6), [Formats](Formats.md) (4)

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
| 137 | `MoneyText.Writer.END` | `'\uE001'` | Private-use characters survive String.trim() when the amount ends a line. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `private final String before` |  |
| 50 | `private final Double value` |  |
| 51 | `private final Style style` |  |
| 69 | `private final Part[] parts` |  |
| 70 | `private final String tail` |  |
| 138 | `private String prefix` |  |
| 139 | `private Map<String, MoneyText> tokens` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 195 | **type** `public final class MoneyText` | A saved line of prose with amounts that are formatted in the city's current money on read. |
| 16 | 30 | **type** `private enum Style` |  |
| 19 | 9 | `String render(double value, Currency own)` _(in MoneyText.Style)_ |  |
| 30 | 15 | `String renderForTrace(double value, Currency own)` _(in MoneyText.Style)_ | The historical formatting of amounts in the bank and housing traces. |
| 48 | 20 | **type** `private static final class Part` | Each amount carries its preceding literal. |
| 53 | 1 | `private Part()` _(in MoneyText.Part)_ |  |
| 55 | 5 | `private Part(String before, Double value, Style style)` _(in MoneyText.Part)_ |  |
| 61 | 4 | `public boolean equals(Object other)` _(in MoneyText.Part)_ |  |
| 66 | 1 | `public int hashCode()` _(in MoneyText.Part)_ |  |
| 72 | 1 | `private MoneyText()` |  |
| 74 | 4 | `private MoneyText(Part[] parts, String tail)` |  |
| 79 | 1 | `public static MoneyText text(String line)` |  |
| 81 | 1 | `boolean hasAmounts()` |  |
| 83 | 1 | `public boolean isEmpty()` |  |
| 85 | 1 | `public String render()` |  |
| 87 | 1 | `public String render(Currency own)` |  |
| 89 | 1 | `String renderForTrace(Currency own)` |  |
| 91 | 14 | `private String render(Currency own, boolean trace)` |  |
| 106 | 1 | `public MoneyText scaled(double scale)` |  |
| 108 | 1 | `public MoneyText copy()` |  |
| 110 | 13 | `private MoneyText duplicate(Double scale)` |  |
| 124 | 3 | `public boolean equals(Object other)` |  |
| 128 | 1 | `public int hashCode()` |  |
| 130 | 1 | `private static String literal(String fragment)` |  |
| 132 | 1 | `private static Double finite(double value)` |  |
| 135 | 74 | **type** `public static final class Writer` | Composes lines using ordinary string operations before keeping their numeric amounts. |
| 141 | 1 | `public String sum(double value)` _(in MoneyText.Writer)_ |  |
| 142 | 1 | `public String amount(double value)` _(in MoneyText.Writer)_ |  |
| 143 | 1 | `public String price(double value)` _(in MoneyText.Writer)_ |  |
| 144 | 1 | `public String paid(double value, long count)` _(in MoneyText.Writer)_ |  |
| 145 | 1 | `public String rate(double value)` _(in MoneyText.Writer)_ |  |
| 146 | 1 | `public String cents(double value)` _(in MoneyText.Writer)_ |  |
| 147 | 1 | `public String fourPlaces(double value)` _(in MoneyText.Writer)_ |  |
| 148 | 1 | `public String exchangeRate(double value)` _(in MoneyText.Writer)_ |  |
| 149 | 1 | `public String wholeThousands(double value)` _(in MoneyText.Writer)_ |  |
| 150 | 1 | `public String tenthThousands(double value)` _(in MoneyText.Writer)_ |  |
| 151 | 1 | `public String cash(double value)` _(in MoneyText.Writer)_ |  |
| 153 | 4 | `public String embed(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 158 | 3 | `private String number(double value, Style style)` _(in MoneyText.Writer)_ |  |
| 162 | 9 | `private String token(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 173 | 23 | `public MoneyText keep(String line)` _(in MoneyText.Writer)_ | Resolves this writer's markers and flattens embedded lines into the saved amounts. |
| 197 | 11 | `private static void append(MoneyText piece, StringBuilder before, List<Part> parts)` _(in MoneyText.Writer)_ |  |

