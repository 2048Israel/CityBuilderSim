# MoneyReformCheck.java - 260 lines · 5 methods · 0 constants · harnesses

`ham/citybuildersim/MoneyReformCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and
> how often it fires on the real world, without a city. The city's half, that
> the automatic reform is a change of units and nothing else, is
> DenominationCheck's twin (its section 3b).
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

**Uses:** [MoneyReform](MoneyReform.md) (44), [Nations](Nations.md) (15), [CityCalendar](CityCalendar.md) (8), [VaultView](VaultView.md) (5), [WorldData](WorldData.md) (4), [Game](Game.md) (2), [WorldMoneys](WorldMoneys.md) (2), [GameFiles](GameFiles.md) (1), [ForeignAccounts](ForeignAccounts.md) (1)

## Sections

| line | section |
|---:|---|
| 53 | · · 1. the dates |
| 71 | · · 2. the count |
| 112 | · · 3. off |
| 120 | · · 4. shown and typed |
| 139 | · · 5. the real world |
| 142 | · · 6. the save |
| 156 | · · 7. a page says today's units |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `static int fails` |  |
| 37 | `static PrintStream out` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 34 | 227 | **type** `public class MoneyReformCheck` | The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and how often it fires on the real world, without a city. |
| 39 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 44 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 50 | 117 | `public static void main(String[] args) throws Exception` |  |
| 173 | 29 | `static void pageInTodaysUnits()` | A founded city's vault page (VaultView, the table the trade page draws) before and after the dollar drops two zeros: every US$ figure is the model's over a hundred, the city's money a US$ a hundred times more, the vau... |
| 204 | 56 | `static void realWorld() throws Exception` | Historical and three Random seeds over 300 years, the rule as Game.reformTheMoneys() runs it, counted. |

