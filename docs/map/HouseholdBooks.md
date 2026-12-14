# HouseholdBooks.java - 125 lines · 28 methods · 4 constants · model

`ham/citybuildersim/HouseholdBooks.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The figures a household's books draw on People's Household money (HHS1), docked beside the panel and in Wide: the shares of
> take-home, the months owed, the ledger's gap from the month derived from the tier's totals, a tier's take-home, the plan held
> below the want, and a cell's part of the city's households and people.
> 
> WHY (REV-HHS1 delta 3's 1). Until then PeopleScreen worked these out itself: each share a division of two figures in dollars, the
> months owed the debt over the take-home, the gap a subtraction, a tier's take-home a sum of two of its rows, the plan's cap a
> comparison of two money figures. The house rule is that a screen formats and the model says; every figure here is a public
> getter's (Household, HouseholdAccounts.Statement, HouseholdAccounts' rows, HouseholdBalance's cells) put together, never a
> formula of the month's own. The screen's arithmetic left is formatting: a share as a percentage, model money as dollars, a bar
> part's width, and whether a figure rounds to nothing.
> 
> Money is the model's, thousands a household. Pure: it reads the city and changes nothing.

**Uses:** [Household](Household.md) (12), [HouseholdAccounts](HouseholdAccounts.md) (2), [HouseholdBalance](HouseholdBalance.md) (2), [Statement](Statement.md) (1)

**Used by (2):** [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 20 | `HouseholdBooks.HALF_DOLLAR` | `.0005` | Half a dollar, in the model's thousands: a plan this much below the want, or a bill this much unfunded, is not a rounding. |
| 23 | `HouseholdBooks.DOLLAR` | `.001` | A dollar, in the model's thousands: the least two take-homes may differ by and be two figures (the gap's rule, with GAP_SHARE). |
| 26 | `HouseholdBooks.GAP_SHARE` | `.01` | The part of take-home two take-homes may differ by and still be one figure, read with DOLLAR (whichever is larger). |
| 29 | `HouseholdBooks.NO_WHOLE` | `1e-12` | A whole below this has nothing to be a part of: the share is NaN (the screen's dash). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 31 | `private final Household ledger` |  |
| 32 | `private final boolean family` |  |
| 33 | `private final double income, tax, takeHome, bills, fees, shopping, left` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 109 | **type** `public final class HouseholdBooks` | The figures a household's books draw on People's Household money (HHS1), docked beside the panel and in Wide: the shares of take-home, the months owed, the ledger's gap from the month derived from the tier's totals, a... |
| 35 | 12 | `private HouseholdBooks(Household ledger, boolean family, double income, double tax, double takeHome, double bills, double fees,...` |  |
| 49 | 3 | `public static HouseholdBooks of(HouseholdAccounts.Statement s, Household ledger)` | A family's books: the month is its statement (income, tax, rent, fees, shopping, left), the ledger its cell's. |
| 58 | 3 | `public static HouseholdBooks outside(Household ledger)` | The books of a kind outside the families: no statement, so the month is the ledger's own. |
| 62 | 1 | `public Household ledger()` |  |
| 64 | 1 | `public boolean family()` | True for a family's books (a statement behind them), false for a kind outside the families. |
| 65 | 1 | `public double income()` |  |
| 66 | 1 | `public double tax()` |  |
| 68 | 1 | `public double takeHome()` | What the shares are of: the statement's take-home (Statement.takeHome()), or the ledger's money to spend outside the families. |
| 70 | 1 | `public double bills()` | Rent for a family; Household.bills() (rent, fees and interest) outside the families. |
| 71 | 1 | `public double fees()` |  |
| 73 | 1 | `public double shopping()` | The statement's shopping for a family; the plan (Household.planned()) outside the families. |
| 75 | 1 | `public double left()` | What the month leaves; NaN outside the families. |
| 77 | 1 | `private static double part(double part, double whole)` |  |
| 80 | 1 | `public double taxShare()` | Tax and contributions over what they earn; NaN with nothing earned. |
| 82 | 1 | `public double billsShare()` | The bills (rent, for a family) over take-home; NaN with no take-home. |
| 83 | 1 | `public double feesShare()` |  |
| 84 | 1 | `public double shoppingShare()` |  |
| 86 | 1 | `public double keepShare()` | What the month leaves over take-home; NaN outside the families, or with no take-home. |
| 88 | 1 | `public double monthsOwed()` | What they owe lenders (Household.debt()) in months of take-home; NaN with no take-home. |
| 91 | 1 | `public double ledgerTakeHome()` | The ledger's own take-home, as it was written during the month (Household.disposable()). |
| 93 | 1 | `public double ledgerApart()` | How far the ledger's take-home is from the month's (either way): 0 outside the families, where the two are one. |
| 95 | 1 | `public boolean ledgerDiffers()` | True where the two differ by more than a rounding: a dollar, or GAP_SHARE of take-home if that is more. |
| 98 | 1 | `public static boolean planBelowWant(Household c)` | A ledger's plan held more than half a dollar below its want (Household.planned() against want()). |
| 100 | 1 | `public static boolean planCapped(Household c)` | A ledger's plan held below the want with no bill left unfunded: Household.plan() stopped it at what they could pay for. |
| 102 | 1 | `public static boolean groceriesShort(Household c)` | Fewer baskets got at the last sale than were needed (groceriesGot() under groceriesNeed()). |
| 105 | 5 | `public static double householdsShare(HouseholdBalance bal, Household cell)` | A cell's households over every cell's; NaN in a city with none. |
| 112 | 5 | `public static double peopleShare(HouseholdBalance bal, Household cell)` | A cell's people over every cell's; NaN in a city with none. |
| 122 | 3 | `public static double tierTakeHome(HouseholdAccounts hh, int row)` | A pay tier's take-home: the row's take-home before the food vouchers (getRowDisposable()) and the vouchers (getRowFoodAssistance()), which the accounts keep apart; the flow's take-home band is the same sum. |

