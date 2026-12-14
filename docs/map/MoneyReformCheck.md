# MoneyReformCheck.java - 331 lines · 8 methods · 0 constants · harnesses

`ham/citybuildersim/MoneyReformCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and
> how often it fires on the real world, without a city. The city's half, that
> the automatic reform is a change of units and nothing else, is
> LongPlaytest's twins across the real date (REV-CUR1 2).
> 
> WHY THIS EXISTS. Jerus, 2026-12-13: "every 150 years or something, if one
> keeps it enabled in settings, all the currencies including yours adjust".
> What this has to prove:
>   1. the shared dates fall every 150 years from the founding's month 1,
>      January 2050 for the 1900 city, and nowhere else;
>   2. a money drops the whole powers of ten in its prices against the
>      founding, at DATE_AT and past it at a date, at EARLY_AT between them;
>      under them it keeps its unit, and nothing is ever multiplied up;
>   3. off, nothing happens;
>   4. a figure shown and a figure typed are the same value: every pair of a
>      rate and an amount reads the same in the city's money after a reform;
>   5. on the real world (Historical, and Random's seeds), counted: how many
>      moneys each date reforms and which reform early, and after a date
>      every money stands under DATE_AT times its founding;
>   6. the save carries the switch and the zeros;
>   7. a page says today's units: the vault's page after the dollar's reform
>      shows the model's US$ over the unit and the city's money untouched,
>      while the model's own figures do not move.
>   8. after the review (REV-CUR1 15, 4 and 11, 3): the year book's foreign
>      series in today's units, the playtest's floors in founding money, and
>      a rate in the history kept to its figures at any size, never nought.

**Uses:** [MoneyReform](MoneyReform.md) (47), [Nations](Nations.md) (17), [LongPlaytest](LongPlaytest.md) (9), [CityCalendar](CityCalendar.md) (8), [HistorySave](HistorySave.md) (7), [VaultView](VaultView.md) (5), [YearBook](YearBook.md) (5), [MoneyAudit](MoneyAudit.md) (5), [Game](Game.md) (4), [WorldData](WorldData.md) (4), [GameFiles](GameFiles.md) (2), [PriceLevel](PriceLevel.md) (2), [WorldMoneys](WorldMoneys.md) (2), [ForeignAccounts](ForeignAccounts.md) (1)

## Sections

| line | section |
|---:|---|
| 56 | · · 1. the dates |
| 74 | · · 2. the count |
| 115 | · · 3. off |
| 123 | · · 4. shown and typed |
| 142 | · · 5. the real world |
| 145 | · · 6. the save |
| 159 | · · 7. a page says today's units |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `static int fails` |  |
| 40 | `static PrintStream out` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 37 | 295 | **type** `public class MoneyReformCheck` | The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and how often it fires on the real world, without a city. |
| 42 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 47 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 53 | 120 | `public static void main(String[] args) throws Exception` |  |
| 179 | 29 | `static void pageInTodaysUnits()` | A founded city's vault page (VaultView, the table the trade page draws) before and after the dollar drops two zeros: every US$ figure is the model's over a hundred, the city's money a US$ a hundred times more, the vau... |
| 213 | 13 | `static void yearBookUnits()` | The year book's foreign series in today's units (REV-CUR1 15): a nation's money to the dollar moves when the dollar alone drops zeros (it was left as it was unless the nation's own money had), and the US price level, ... |
| 232 | 13 | `static void ratesNeverNought()` | A rate in the history never records as nought (REV-CUR1 3; EP1b's century file): four places from a tenth up, as before to the bit, and RATE_DIGITS significant figures under it, so the early euro and yuan in today's m... |
| 251 | 22 | `static void playtestInFoundingMoney()` | LongPlaytest's own floors and audit cents in founding money (REV-CUR1 4 and 11): its households' chain flags the same real gap in either unit, where the cent and the floor under the move in today's money let a reforme... |
| 275 | 56 | `static void realWorld() throws Exception` | Historical and three Random seeds over 300 years, the rule as Game.reformTheMoneys() runs it, counted. |

