# MoneyText.java - 348 lines · 56 methods · 4 constants · model

`ham/citybuildersim/MoneyText.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Formats figures in the city's current money, including amounts in saved prose.
> WHY (MKT1): currency reform changes the unit in which earlier decisions and reports are read.

**Uses:** [Formats](Formats.md) (19), [Currency](Currency.md) (18)

**Used by (32):** [Agriculture](Agriculture.md), [AlertsCheck](AlertsCheck.md), [AutoBuilder](AutoBuilder.md), [Bank](Bank.md), [BorrowScreen](BorrowScreen.md), [BuildCardCheck](BuildCardCheck.md), [BusinessInvestment](BusinessInvestment.md), [DataSave](DataSave.md), [DebtQuote](DebtQuote.md), [DecisionLog](DecisionLog.md), [EquipmentFit](EquipmentFit.md), [ExtractionSector](ExtractionSector.md), [FinancesScreen](FinancesScreen.md), [FoodProcessing](FoodProcessing.md), [Formats](Formats.md), [FormatsCheck](FormatsCheck.md), [Game](Game.md), [HistoryScreen](HistoryScreen.md), [Inbox](Inbox.md), [Manufacturing](Manufacturing.md), [Money](Money.md), [Mortgage](Mortgage.md), [NationsMap](NationsMap.md), [Notice](Notice.md), [PolicyScreen](PolicyScreen.md), [ProcessingSector](ProcessingSector.md), [Refining](Refining.md), [ReformPayments](ReformPayments.md), [SectorScreen](SectorScreen.md), [SpreadPlanner](SpreadPlanner.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 157 | `MoneyText.Style.SUM` |  |
| 157 | `MoneyText.Style.AMOUNT` |  |
| 157 | `MoneyText.Style.PRICE` |  |
| 157 | `MoneyText.Style.RATE` |  |
| 157 | `MoneyText.Style.CENTS` |  |
| 157 | `MoneyText.Style.FOUR_PLACES` |  |
| 157 | `MoneyText.Style.EXCHANGE_RATE` |  |
| 157 | `MoneyText.Style.WHOLE_THOUSANDS` |  |
| 157 | `MoneyText.Style.TENTH_THOUSANDS` |  |
| 157 | `MoneyText.Style.CASH` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 20 | `MoneyText.MOST_TICK_PLACES` | `15` | The most decimals a gridline prints: a dollar on an axis of trillions needs twelve. |
| 22 | `MoneyText.QUOTE_AMOUNT` | `ThreadLocal.withInitial(() -> { NumberFormat amount = NumberFormat.getNumberI...` |  |
| 28 | `MoneyText.TRACE_CASH` | `ThreadLocal.withInitial(() -> { NumberFormat cash = NumberFormat.getNumberIns...` |  |
| 276 | `MoneyText.Writer.END` | `'\uE001'` | Private-use characters survive String.trim() when the amount ends a line. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 188 | `private final String before` |  |
| 189 | `private final Double value` |  |
| 190 | `private final Style style` |  |
| 208 | `private final Part[] parts` |  |
| 209 | `private final String tail` |  |
| 277 | `private String prefix` |  |
| 278 | `private Map<String, MoneyText> tokens` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 331 | **type** `public final class MoneyText` | Formats figures in the city's current money, including amounts in saved prose. |
| 36 | 1 | `static String sum(double thousands, Currency own)` | A total in model thousands. |
| 39 | 9 | `public static String dollars(double dollars, Currency own)` | A total in dollars, using price precision for fractional amounts below 10,000. |
| 50 | 4 | `static String price(double thousands, Currency own)` | A unit price in model thousands. |
| 55 | 3 | `static String paid(double thousands, long count, Currency own)` |  |
| 60 | 7 | `static String quoteAmount(double thousands, Currency own)` | A detailed quote in model thousands, grouped in dollars with up to two decimals and finer precision below a dollar. |
| 69 | 5 | `public static String signed(double thousands, boolean negate)` | A movement, with the direction optionally reversed. |
| 76 | 1 | `public static String write(String figure)` | Places the city's sign around an already formatted figure. |
| 78 | 3 | `static String signedFigure(double value, String figure, Currency own)` |  |
| 83 | 3 | `public static String input(double modelThousands)` | Editable dollars for a value in model thousands, with every digit needed to read it back. |
| 88 | 10 | `public static double parseInput(String localDollars)` | Parses editable dollars into the model's thousands without rounding in dollars first. |
| 100 | 7 | `static String cell(double thousands, Formats.Unit unit)` | A bare figure rounded to the precision of a statement column. |
| 109 | 13 | `static String tick(double size, double step, double top)` | A bare gridline in the unit of the highest tick and to the precision of the step. |
| 124 | 3 | `public static String localTick(double size, double step, double top)` | A gridline in local dollars, labelled to the precision of the tick spacing. |
| 129 | 1 | `static String rate(double rate)` | Dollars per unit of foreign money. |
| 132 | 1 | `public static String localRate(double rate)` | An exchange rate or mint price with the sign of the current local currency. |
| 135 | 1 | `public static String localRate(double rate, Currency own)` | An exchange rate or mint price with the sign of the given local currency. |
| 137 | 9 | `private static String rate(double rate, double preciseBelow)` |  |
| 148 | 7 | `static String cashForTrace(double thousands, Currency own)` | Historical planner diagnostic formatting used in the trace. |
| 156 | 29 | **type** `private enum Style` |  |
| 159 | 8 | `String render(double value, Currency own)` _(in MoneyText.Style)_ |  |
| 169 | 15 | `String renderForTrace(double value, Currency own)` _(in MoneyText.Style)_ | The historical formatting of amounts in the bank and housing traces. |
| 187 | 20 | **type** `private static final class Part` | Each amount carries its preceding literal. |
| 192 | 1 | `private Part()` _(in MoneyText.Part)_ |  |
| 194 | 5 | `private Part(String before, Double value, Style style)` _(in MoneyText.Part)_ |  |
| 200 | 4 | `public boolean equals(Object other)` _(in MoneyText.Part)_ |  |
| 205 | 1 | `public int hashCode()` _(in MoneyText.Part)_ |  |
| 211 | 1 | `private MoneyText()` |  |
| 213 | 4 | `private MoneyText(Part[] parts, String tail)` |  |
| 218 | 1 | `public static MoneyText text(String line)` |  |
| 220 | 1 | `boolean hasAmounts()` |  |
| 222 | 1 | `public boolean isEmpty()` |  |
| 224 | 1 | `public String render()` |  |
| 226 | 1 | `public String render(Currency own)` |  |
| 228 | 1 | `String renderForTrace(Currency own)` |  |
| 230 | 14 | `private String render(Currency own, boolean trace)` |  |
| 245 | 1 | `public MoneyText scaled(double scale)` |  |
| 247 | 1 | `public MoneyText copy()` |  |
| 249 | 13 | `private MoneyText duplicate(Double scale)` |  |
| 263 | 3 | `public boolean equals(Object other)` |  |
| 267 | 1 | `public int hashCode()` |  |
| 269 | 1 | `private static String literal(String fragment)` |  |
| 271 | 1 | `private static Double finite(double value)` |  |
| 274 | 74 | **type** `public static final class Writer` | Composes lines using ordinary string operations before keeping their numeric amounts. |
| 280 | 1 | `public String sum(double value)` _(in MoneyText.Writer)_ |  |
| 281 | 1 | `public String amount(double value)` _(in MoneyText.Writer)_ |  |
| 282 | 1 | `public String price(double value)` _(in MoneyText.Writer)_ |  |
| 283 | 1 | `public String paid(double value, long count)` _(in MoneyText.Writer)_ |  |
| 284 | 1 | `public String rate(double value)` _(in MoneyText.Writer)_ |  |
| 285 | 1 | `public String cents(double value)` _(in MoneyText.Writer)_ |  |
| 286 | 1 | `public String fourPlaces(double value)` _(in MoneyText.Writer)_ |  |
| 287 | 1 | `public String exchangeRate(double value)` _(in MoneyText.Writer)_ |  |
| 288 | 1 | `public String wholeThousands(double value)` _(in MoneyText.Writer)_ |  |
| 289 | 1 | `public String tenthThousands(double value)` _(in MoneyText.Writer)_ |  |
| 290 | 1 | `public String cash(double value)` _(in MoneyText.Writer)_ |  |
| 292 | 4 | `public String embed(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 297 | 3 | `private String number(double value, Style style)` _(in MoneyText.Writer)_ |  |
| 301 | 9 | `private String token(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 312 | 23 | `public MoneyText keep(String line)` _(in MoneyText.Writer)_ | Resolves this writer's markers and flattens embedded lines into the saved amounts. |
| 336 | 11 | `private static void append(MoneyText piece, StringBuilder before, List<Part> parts)` _(in MoneyText.Writer)_ |  |

