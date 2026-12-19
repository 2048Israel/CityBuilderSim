# MoneyReform.java - 209 lines · 26 methods · 4 constants · model

`ham/citybuildersim/MoneyReform.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The moneys reforming themselves (CUR1): one shared date every 150 years from
> the founding, when every money, the city's and each nation's, drops the
> whole powers of ten its prices have gained, and the units each foreign money
> is shown and typed in since.
> 
> WHY THIS EXISTS. Jerus, 2026-12-13, desk chat: "whenever foreign currencies
> are quite devauled due to time they should reform automatically", then
> "Basically say every 150 years or something, if one keeps it enabled in
> settings, all the currencies including yours adjust, thus not affecting any
> charts too much". Until then a reform was the player's button alone
> (Denomination), the city's money only: two centuries on, every nation's money
> read in the hundreds or millions to the dollar and the in-game dollar's own
> prices had gained two zeros, and a reform of the city's money alone moved the
> exchange rate's whole chart by the factor.
> 
> THE RULE. A money's prices, in today's unit, against the founding's: the
> city's own price index (PriceIndex, 1 at the founding and divided by every
> reform); a nation's money's, what it pays for the in-game dollar's basket,
> its rate to the dollar over its founding rate times the dollar's price level
> (WorldEconomy), the desk chat's probe's measure. At each date (January 2050,
> 2200, ... for the city founded in January 1900, CityCalendar's month 1) a
> money at DATE_AT or more drops the whole powers of ten in that figure, so it
> stands between 1 and 10 times the founding's again; one under DATE_AT keeps
> its unit. A nation's money that passes EARLY_AT drops its zeros at once,
> without waiting (the call is in docs/queue/CUR1-notes.md: on Historical the
> Zimbabwe dollar reaches 4.9e16 to the dollar in 2008 and Venezuela's bolivar
> gains thirteen zeros in 2000-2025, and every real money that went past a
> thousandfold reformed within years). Nothing happens while the switch is off.
> 
> WHERE THE UNITS LIVE. The city's reform is Game.reformCurrency(), which
> divides every figure in the city's money. A foreign money's is a unit kept
> here: the model keeps every foreign figure in the money's founding unit - the
> vault's yen, a debt's euros, a plot's US dollars, every rate to the dollar -
> and a screen shows and reads them through shownUsd(), shownRate() and their
> siblings. Not dividing the model's foreign figures is the call, and its
> reason is the in-game US dollar: it is the unit every foreign price in the
> game is struck in (WorldEconomy's level times a founding-dollar constant),
> held by the vault, the land market, the households abroad, the world market
> and two dozen US$ constants, so dividing it in the model would have turned
> the world's constants into state as Denomination did the city's. Kept in
> founding units, nothing real on the world's side can move by construction,
> and a double carries the same fifteen figures at 4.9e16 as at 4.9.

**Uses:** [WorldMoneys](WorldMoneys.md) (2), [Nations](Nations.md) (1)

**Used by (23):** [BorrowScreen](BorrowScreen.md), [BuildScreen](BuildScreen.md), [FinancesScreen](FinancesScreen.md), [Game](Game.md), [GovernmentScreen](GovernmentScreen.md), [Inbox](Inbox.md), [LandClassView](LandClassView.md), [LandMap](LandMap.md), [LandReads](LandReads.md), [LandScreen](LandScreen.md), [LongPlaytest](LongPlaytest.md), [MapView](MapView.md), [MoneyBench](MoneyBench.md), [MoneyReformCheck](MoneyReformCheck.md), [NewGameCheck](NewGameCheck.md), [PartnersView](PartnersView.md), [PolicyScreen](PolicyScreen.md), [SummaryScreen](SummaryScreen.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [VaultView](VaultView.md), [YearBook](YearBook.md)

## Sections

| line | section |
|---:|---|
| 98 | · the dates and the count |
| 117 | · the units |
| 165 | · what a screen shows, and what the player types |
| 197 | · carrying |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 55 | `MoneyReform.EVERY_YEARS` | `150` | Years between the shared dates (Jerus: "every 150 years or something"). |
| 58 | `MoneyReform.EVERY_MONTHS` | `EVERY_YEARS * 12` | The months between the shared dates. |
| 61 | `MoneyReform.DATE_AT` | `10` | A money's prices in today's unit, against the founding's, at or past which it drops its zeros at a date: one up less than tenfold keeps its unit. |
| 64 | `MoneyReform.EARLY_AT` | `1000` | A nation's money's prices in today's unit, against the founding's, at or past which it drops its zeros at once (est.: a real money past a thousandfold reformed within years). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 86 | `private boolean on` | Whether the moneys reform themselves (Settings; on by default, saved with the city). |
| 89 | `private final Map<String, Integer> zeros` | The zeros each foreign money has dropped since the founding: its unit is ten to that many founding units. |
| 92 | `private transient Reform last` | The last reform this session made, for the inbox's notice (the notice itself is kept with the inbox). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 52 | 158 | **type** `public final class MoneyReform` | The moneys reforming themselves (CUR1): one shared date every 150 years from the founding, when every money, the city's and each nation's, drops the whole powers of ten its prices have gained, and the units each forei... |
| 67 | 10 | **type** `public record Reform(int month, boolean date, int cityZeros, Map<String, Integer> zeros)` | One reform: the month it took effect, whether it was a shared date, the zeros the city's money dropped, and each foreign money's. |
| 69 | 1 | `public boolean any()` _(in MoneyReform.Reform)_ | Whether anything dropped a zero. |
| 75 | 1 | `public boolean touchesTheCity()` _(in MoneyReform.Reform)_ | Whether it moves a money the player's figures are typed in: the city's own, or one of the eight it borrows, trades and pegs in (WorldMoneys.EIGHT). |
| 79 | 5 | `public static Map<String, Integer> dealtIn(Map<String, Integer> zeros)` | The zeros of the eight moneys the city deals in, of these: what a sum typed in one of them was typed against. |
| 94 | 1 | `public boolean isOn()` |  |
| 95 | 1 | `public void setOn(boolean on)` |  |
| 96 | 1 | `public Reform getLast()` |  |

### the dates and the count (lines 98-116)

| line | len | member | says |
|---:|---:|---|---|
| 101 | 3 | `public static boolean isDate(int month)` | Whether a month (CityCalendar's) is a shared date: 150 years, 300, ... |
| 106 | 4 | `public static int nextDate(int month)` | The first shared date after a month. |
| 112 | 4 | `public static int zerosIn(double level, double at)` | The whole powers of ten in a money's prices against its founding's, if they stand at `at` or more; else none (and none for a figure that is not one). |

### the units (lines 117-164)

| line | len | member | says |
|---:|---:|---|---|
| 120 | 4 | `public int zerosOf(String code)` | The zeros a foreign money has dropped since the founding. |
| 126 | 4 | `public double unit(String code)` | How many founding units of a foreign money one of today's is: 1 until it reforms. |
| 132 | 1 | `public double usdUnit()` | The in-game US dollar's unit. |
| 135 | 1 | `public Map<String, Integer> zeros()` | Every foreign money that has reformed, and its zeros. |
| 148 | 16 | `public Reform step(int month, boolean date, int cityZeros, Map<String, Double> levels)` | The month's step for the foreign moneys, and the record of it. |

### what a screen shows, and what the player types (lines 165-196)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 1 | `public double shownUsd(double usd)` | A figure in founding US dollars, in today's. |
| 171 | 1 | `public double shownIn(String code, double amount)` | A figure in a foreign money's founding units, in today's. |
| 174 | 1 | `public double shownRate(String code, double perUsd)` | A money's rate, founding units to the founding dollar, in today's units to today's dollar. |
| 177 | 1 | `public double shownUsdPer(String code, double usdPerUnit)` | US dollars for one unit of a money, founding to founding, in today's. |
| 180 | 1 | `public double shownLocalPerUsd(double localPerUsd)` | The city's money for one founding US dollar, for one of today's. |
| 183 | 1 | `public double shownLocalPer(String code, double localPer)` | The city's money for one founding unit of a money, for one of today's. |
| 186 | 1 | `public double typedUsd(double usd)` | A figure the player typed in today's US dollars, in founding ones. |
| 189 | 1 | `public double typedIn(String code, double amount)` | A figure the player typed in today's units of a money, in founding ones. |
| 192 | 1 | `public double typedLocalPerUsd(double localPerUsd)` | A rate the player typed, the city's money for one of today's US dollars, for one founding dollar. |
| 195 | 1 | `public double typedLocalPer(String code, double localPer)` | A rate the player typed, the city's money for one of today's units of a money, for one founding unit. |

### carrying (lines 197-209)

| line | len | member | says |
|---:|---:|---|---|
| 200 | 1 | `public Map<String, Integer> toSave()` | The zeros by money, for the save (a copy). |
| 203 | 6 | `public void restore(Boolean savedOn, Map<String, Integer> saved)` | Puts back what the save kept; null (a save from before CUR1) is a world in founding units. |

