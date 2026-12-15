# MoneyText.java - 333 lines · 55 methods · 3 constants · model

`ham/citybuildersim/MoneyText.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Formats figures in the city's current money, including amounts in saved prose.
> WHY (MKT1): currency reform changes the unit in which earlier decisions and reports are read.

**Uses:** [Formats](Formats.md) (18), [Currency](Currency.md) (17)

**Used by (29):** [Agriculture](Agriculture.md), [AutoBuilder](AutoBuilder.md), [Bank](Bank.md), [BorrowScreen](BorrowScreen.md), [BuildCardCheck](BuildCardCheck.md), [BusinessInvestment](BusinessInvestment.md), [DataSave](DataSave.md), [DecisionLog](DecisionLog.md), [EquipmentFit](EquipmentFit.md), [ExtractionSector](ExtractionSector.md), [FinancesScreen](FinancesScreen.md), [FoodProcessing](FoodProcessing.md), [Formats](Formats.md), [FormatsCheck](FormatsCheck.md), [Game](Game.md), [HistoryScreen](HistoryScreen.md), [Inbox](Inbox.md), [Manufacturing](Manufacturing.md), [Money](Money.md), [Mortgage](Mortgage.md), [Notice](Notice.md), [PolicyScreen](PolicyScreen.md), [ProcessingSector](ProcessingSector.md), [Refining](Refining.md), [ReformPayments](ReformPayments.md), [SectorScreen](SectorScreen.md), [SpreadPlanner](SpreadPlanner.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 142 | `MoneyText.Style.SUM` |  |
| 142 | `MoneyText.Style.AMOUNT` |  |
| 142 | `MoneyText.Style.PRICE` |  |
| 142 | `MoneyText.Style.RATE` |  |
| 142 | `MoneyText.Style.CENTS` |  |
| 142 | `MoneyText.Style.FOUR_PLACES` |  |
| 142 | `MoneyText.Style.EXCHANGE_RATE` |  |
| 142 | `MoneyText.Style.WHOLE_THOUSANDS` |  |
| 142 | `MoneyText.Style.TENTH_THOUSANDS` |  |
| 142 | `MoneyText.Style.CASH` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 20 | `MoneyText.MOST_TICK_PLACES` | `15` | The most decimals a gridline prints: a dollar on an axis of trillions needs twelve. |
| 22 | `MoneyText.TRACE_CASH` | `ThreadLocal.withInitial(() -> { NumberFormat cash = NumberFormat.getNumberIns...` |  |
| 261 | `MoneyText.Writer.END` | `'\uE001'` | Private-use characters survive String.trim() when the amount ends a line. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 173 | `private final String before` |  |
| 174 | `private final Double value` |  |
| 175 | `private final Style style` |  |
| 193 | `private final Part[] parts` |  |
| 194 | `private final String tail` |  |
| 262 | `private String prefix` |  |
| 263 | `private Map<String, MoneyText> tokens` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 316 | **type** `public final class MoneyText` | Formats figures in the city's current money, including amounts in saved prose. |
| 30 | 1 | `static String sum(double thousands, Currency own)` | A total in model thousands. |
| 33 | 9 | `public static String dollars(double dollars, Currency own)` | A total in dollars, using price precision for fractional amounts below 10,000. |
| 44 | 4 | `static String price(double thousands, Currency own)` | A unit price in model thousands. |
| 49 | 3 | `static String paid(double thousands, long count, Currency own)` |  |
| 54 | 5 | `public static String signed(double thousands, boolean negate)` | A movement, with the direction optionally reversed. |
| 61 | 1 | `public static String write(String figure)` | Places the city's sign around an already formatted figure. |
| 63 | 3 | `static String signedFigure(double value, String figure, Currency own)` |  |
| 68 | 3 | `public static String input(double modelThousands)` | Editable dollars for a value in model thousands, with every digit needed to read it back. |
| 73 | 10 | `public static double parseInput(String localDollars)` | Parses editable dollars into the model's thousands without rounding in dollars first. |
| 85 | 7 | `static String cell(double thousands, Formats.Unit unit)` | A bare figure rounded to the precision of a statement column. |
| 94 | 13 | `static String tick(double size, double step, double top)` | A bare gridline in the unit of the highest tick and to the precision of the step. |
| 109 | 3 | `public static String localTick(double size, double step, double top)` | A gridline in local dollars, labelled to the precision of the tick spacing. |
| 114 | 1 | `static String rate(double rate)` | Dollars per unit of foreign money. |
| 117 | 1 | `public static String localRate(double rate)` | An exchange rate or mint price with the sign of the current local currency. |
| 120 | 1 | `public static String localRate(double rate, Currency own)` | An exchange rate or mint price with the sign of the given local currency. |
| 122 | 9 | `private static String rate(double rate, double preciseBelow)` |  |
| 133 | 7 | `static String cashForTrace(double thousands, Currency own)` | Historical planner diagnostic formatting used in the trace. |
| 141 | 29 | **type** `private enum Style` |  |
| 144 | 8 | `String render(double value, Currency own)` _(in MoneyText.Style)_ |  |
| 154 | 15 | `String renderForTrace(double value, Currency own)` _(in MoneyText.Style)_ | The historical formatting of amounts in the bank and housing traces. |
| 172 | 20 | **type** `private static final class Part` | Each amount carries its preceding literal. |
| 177 | 1 | `private Part()` _(in MoneyText.Part)_ |  |
| 179 | 5 | `private Part(String before, Double value, Style style)` _(in MoneyText.Part)_ |  |
| 185 | 4 | `public boolean equals(Object other)` _(in MoneyText.Part)_ |  |
| 190 | 1 | `public int hashCode()` _(in MoneyText.Part)_ |  |
| 196 | 1 | `private MoneyText()` |  |
| 198 | 4 | `private MoneyText(Part[] parts, String tail)` |  |
| 203 | 1 | `public static MoneyText text(String line)` |  |
| 205 | 1 | `boolean hasAmounts()` |  |
| 207 | 1 | `public boolean isEmpty()` |  |
| 209 | 1 | `public String render()` |  |
| 211 | 1 | `public String render(Currency own)` |  |
| 213 | 1 | `String renderForTrace(Currency own)` |  |
| 215 | 14 | `private String render(Currency own, boolean trace)` |  |
| 230 | 1 | `public MoneyText scaled(double scale)` |  |
| 232 | 1 | `public MoneyText copy()` |  |
| 234 | 13 | `private MoneyText duplicate(Double scale)` |  |
| 248 | 3 | `public boolean equals(Object other)` |  |
| 252 | 1 | `public int hashCode()` |  |
| 254 | 1 | `private static String literal(String fragment)` |  |
| 256 | 1 | `private static Double finite(double value)` |  |
| 259 | 74 | **type** `public static final class Writer` | Composes lines using ordinary string operations before keeping their numeric amounts. |
| 265 | 1 | `public String sum(double value)` _(in MoneyText.Writer)_ |  |
| 266 | 1 | `public String amount(double value)` _(in MoneyText.Writer)_ |  |
| 267 | 1 | `public String price(double value)` _(in MoneyText.Writer)_ |  |
| 268 | 1 | `public String paid(double value, long count)` _(in MoneyText.Writer)_ |  |
| 269 | 1 | `public String rate(double value)` _(in MoneyText.Writer)_ |  |
| 270 | 1 | `public String cents(double value)` _(in MoneyText.Writer)_ |  |
| 271 | 1 | `public String fourPlaces(double value)` _(in MoneyText.Writer)_ |  |
| 272 | 1 | `public String exchangeRate(double value)` _(in MoneyText.Writer)_ |  |
| 273 | 1 | `public String wholeThousands(double value)` _(in MoneyText.Writer)_ |  |
| 274 | 1 | `public String tenthThousands(double value)` _(in MoneyText.Writer)_ |  |
| 275 | 1 | `public String cash(double value)` _(in MoneyText.Writer)_ |  |
| 277 | 4 | `public String embed(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 282 | 3 | `private String number(double value, Style style)` _(in MoneyText.Writer)_ |  |
| 286 | 9 | `private String token(MoneyText line)` _(in MoneyText.Writer)_ |  |
| 297 | 23 | `public MoneyText keep(String line)` _(in MoneyText.Writer)_ | Resolves this writer's markers and flattens embedded lines into the saved amounts. |
| 321 | 11 | `private static void append(MoneyText piece, StringBuilder before, List<Part> parts)` _(in MoneyText.Writer)_ |  |

