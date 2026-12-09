# RateCase.java - 98 lines · 9 methods · 1 constants · model

`ham/citybuildersim/RateCase.java` - generated 2026-12-09 by CodeMap; line numbers are as of that run.

> The homes' power tariff (PW8): what a household pays a kWh its home is delivered, set once a year by a rate case on the test year
> past, each month's kWh delivered at the tariff's rule (UtilitiesHandler.getTariffPricePerKwh(): the offer of the dearest plant that ran
> and the wires, never a short half-block's VOLL; with no plant past the founding grid run, the cost of service as kept, the scarcity out).
> 
> WHY: PW8 first billed the homes at the struck commerce price, the month's energy clearing price and both wires. A month the grid runs
> short clears its short half-blocks at VOLL, and main's grid runs short from 1964 (the wires carry the founding 10 MW against an
> 11.4-11.8 MW draw, the book serving .87 to .91 of the load asked), so a household paid 15-33% of its spending on power, against
> the CEX's 2.3% (BLS, 2023: electricity $1,754 of $77,280), and a senior was priced out of care (CausesOfDeathCheck, 1981). A home
> pays a regulated tariff that a month's wholesale scarcity never reaches. The rule is a marginal-cost tariff, Boiteux's, which EDF's
> Tarif Vert set on the cost of the marginal plant from 1956, not on the accounts: the game's plants and founding grid carry no capital,
> so a cost of service as kept priced 75% of the playtest's kWh at nothing (the orchestrator's call (C), 2026-12-08). The utility's
> income still rises by exactly what the homes are billed: only the price a kWh is the rate case's.
> 
> The utility's month goes into the test year at the strike; once it holds a test year, the case sets the tariff to the year's
> kWh-weighted price and a new test year begins. Before the first case the tariff is the months kept so far (an interim rate), so a
> founded city's first year pays too. A test year that delivered nothing leaves the tariff where it was.

**Used by (4):** [HomeMarketCheck](HomeMarketCheck.md), [HomePower](HomePower.md), [HomePowerCheck](HomePowerCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `RateCase.TEST_YEAR_MONTHS` | `12` | Months in a test year, and so the least time between two cases: a commission sets the residential rate on a twelve-month test year and holds it until the next case (a historical test year is the twelve months ending b... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 31 | `private double tariff` | The tariff the last case set, city money a kWh delivered; NaN until the first case. |
| 33 | `private double cost, kwh` | The test year so far: its kWh delivered at the tariff's rule, city money, the kWh themselves, and how many months it holds. |
| 34 | `private int months` |  |
| 68 | `Double tariff` |  |
| 69 | `double cost, kwh` |  |
| 70 | `int months` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 78 | **type** `public final class RateCase` | The homes' power tariff (PW8): what a household pays a kWh its home is delivered, set once a year by a rate case on the test year past, each month's kWh delivered at the tariff's rule (UtilitiesHandler.getTariffPriceP... |
| 41 | 9 | `public void record(double monthCost, double deliveredKwh)` | Records one month of the test year: its kWh delivered at the tariff's rule, and the kWh. |
| 52 | 4 | `public double tariff()` | City money a kWh delivered: the last case's tariff, or before any, the months kept so far at their price (nothing if none delivered). |
| 58 | 1 | `public boolean heard()` | True once a case has set the tariff. |
| 61 | 1 | `public int monthsKept()` | Months recorded into the test year under way. |
| 64 | 1 | `public double bill(double kwhDelivered)` | What kWh delivered cost a home at the tariff. |
| 67 | 10 | **type** `public static final class State` | What a save carries: the tariff and the test year so far (a save from before the tariff carries none and starts an interim year). |
| 71 | 5 | `public State copy()` _(in RateCase.State)_ |  |
| 78 | 6 | `public State forSave()` |  |
| 86 | 6 | `public void restore(State saved)` | Puts a save's case back; null starts an interim test year with nothing kept. |
| 94 | 4 | `public void redenominate(double scale)` | A currency reform: the tariff and the test year's cost are money, its kWh are not. |

