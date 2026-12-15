# HouseholdBooks.java - 168 lines · 36 methods · 4 constants · model

`ham/citybuildersim/HouseholdBooks.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The figures a household's books draw on People's Household money (HHS1), docked beside the panel and in Wide: the shares of
> take-home, the months owed, the ledger's gap from the month derived from the tier's totals, a tier's take-home, the plan held
> below the want, a cell's part of the city's households and people, what one of them is worth with every debt off, and the month's
> shortfall with the months of savings behind it.
> 
> WHY (REV-HHS1 delta 3's 1). Until then PeopleScreen worked these out itself: each share a division of two figures in dollars, the
> months owed the debt over the take-home, the gap a subtraction, a tier's take-home a sum of two of its rows, the plan's cap a
> comparison of two money figures. The house rule is that a screen formats and the model says; every figure here is a public
> getter's (Household, HouseholdAccounts.Statement, HouseholdAccounts' rows, HouseholdBalance's cells) put together, never a
> formula of the month's own. The screen's arithmetic left is formatting: a share as a percentage, model money as dollars, a bar
> part's width, and whether a figure rounds to nothing.
> 
> Money is the model's, thousands a household. Pure: it reads the city and changes nothing.

**Uses:** [Household](Household.md) (16), [HouseholdBalance](HouseholdBalance.md) (7), [HouseholdAccounts](HouseholdAccounts.md) (4), [Statement](Statement.md) (2), [FamilyModel](FamilyModel.md) (1), [PayTier](PayTier.md) (1), [HouseholdJournal](HouseholdJournal.md) (1)

**Used by (8):** [GroceryCheck](GroceryCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdJournal](HouseholdJournal.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 21 | `HouseholdBooks.HALF_DOLLAR` | `.0005` | Half a dollar, in the model's thousands: a plan this much below the want, or a bill this much unfunded, is not a rounding. |
| 24 | `HouseholdBooks.DOLLAR` | `.001` | A dollar, in the model's thousands: the least two take-homes may differ by and be two figures (the gap's rule, with GAP_SHARE). |
| 27 | `HouseholdBooks.GAP_SHARE` | `.01` | The part of take-home two take-homes may differ by and still be one figure, read with DOLLAR (whichever is larger). |
| 30 | `HouseholdBooks.NO_WHOLE` | `1e-12` | A whole below this has nothing to be a part of: the share is NaN (the screen's dash). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 32 | `private final Household ledger` |  |
| 33 | `private final boolean family` |  |
| 34 | `private final double income, tax, takeHome, bills, fees, shopping, left, worth, shortfall, cover` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 151 | **type** `public final class HouseholdBooks` | The figures a household's books draw on People's Household money (HHS1), docked beside the panel and in Wide: the shares of take-home, the months owed, the ledger's gap from the month derived from the tier's totals, a... |
| 36 | 15 | `private HouseholdBooks(Household ledger, boolean family, double income, double tax, double takeHome, double bills, double fees,...` |  |
| 56 | 4 | `public static HouseholdBooks of(HouseholdBalance bal, HouseholdAccounts.Statement s, Household ledger, double cover)` | A family's books: the month is its statement (income, tax, rent, fees, shopping, left), the ledger its cell's, `cover` the model's months of cover for the cell (HouseholdBalance.monthsOfCover(), the matrix's own), the... |
| 63 | 5 | `public static HouseholdBooks outside(HouseholdBalance bal, HouseholdAccounts hh, FamilyModel families, Household ledger)` | The pensioner's ledger against estimated shopping or an outside ledger against a full basket. |
| 70 | 3 | `public static double worthOf(HouseholdBalance bal, Household c)` | What one of them is worth with every debt off: financialAssets() less the cards (debt()) and the student loan (studentDebt()). |
| 75 | 3 | `public static double paperAndAbroad(HouseholdBalance bal, Household cell)` | The other financial holdings at the same marks as financialAssets(). |
| 80 | 1 | `public static double basketsShare(Household c)` | Share of the baskets needed at the last sale that the household got. |
| 83 | 9 | `public static double meanWorth(HouseholdBalance bal, PayTier tier)` | The working tier's mean, each stage and shape counted by households, including those with negative worth. |
| 97 | 3 | `public static double coverOf(double savings, double month)` | Months of cover by HouseholdBalance.monthsOfCover()'s own rule, for a ledger with no matrix cell: what they have put by over what the month leaves below nothing; infinite where it leaves nothing short, 0 short with no... |
| 101 | 1 | `public Household ledger()` |  |
| 103 | 1 | `public boolean family()` | True for a family's books (a statement behind them), false for a kind outside the families. |
| 104 | 1 | `public double income()` |  |
| 105 | 1 | `public double tax()` |  |
| 107 | 1 | `public double takeHome()` | What the shares are of: the statement's take-home (Statement.takeHome()), or the ledger's money to spend outside the families. |
| 109 | 1 | `public double bills()` | Rent for a family; Household.bills() (rent, fees and interest) outside the families. |
| 110 | 1 | `public double fees()` |  |
| 112 | 1 | `public double shopping()` | The statement's shopping for a family; the plan (Household.planned()) outside the families. |
| 114 | 1 | `public double left()` | What the month leaves, measured against a full basket outside the families. |
| 116 | 1 | `public double worth()` | What one of them is worth, every debt off (worthOf()): the savings and holdings at their marks, less the cards and the student loan. |
| 118 | 1 | `public double shortfall()` | What the month leaves them short, 0 where it is not: the statement's for a family, the matrix's or the grid's outside the families. |
| 120 | 1 | `public double cover()` | How many months what they have put by carries that shortfall: infinite where never short, NaN where nobody lives (monthsOfCover()). |
| 122 | 1 | `private static double part(double part, double whole)` |  |
| 125 | 1 | `public double taxShare()` | Tax and contributions over what they earn; NaN with nothing earned. |
| 127 | 1 | `public double billsShare()` | The bills (rent, for a family) over take-home; NaN with no take-home. |
| 128 | 1 | `public double feesShare()` |  |
| 129 | 1 | `public double shoppingShare()` |  |
| 131 | 1 | `public double keepShare()` | What the month leaves over take-home; NaN outside the families, or with no take-home. |
| 133 | 1 | `public double monthsOwed()` | What they owe lenders (Household.debt()) in months of take-home; NaN with no take-home. |
| 136 | 1 | `public double ledgerTakeHome()` | The ledger's own take-home, as it was written during the month (Household.disposable()). |
| 138 | 1 | `public double ledgerApart()` | How far the ledger's take-home is from the month's (either way): 0 outside the families, where the two are one. |
| 140 | 1 | `public boolean ledgerDiffers()` | True where the two differ by more than a rounding: a dollar, or GAP_SHARE of take-home if that is more. |
| 143 | 1 | `public static boolean planBelowWant(Household c)` | A ledger's plan held more than half a dollar below its want (Household.planned() against want()). |
| 145 | 1 | `public static boolean planCapped(Household c)` | A ledger's plan held below the want with no bill left unfunded: Household.plan() stopped it at what they could pay for. |
| 147 | 1 | `public static boolean groceriesShort(Household c)` | Fewer baskets got at the last sale than were needed (groceriesGot() under groceriesNeed()). |
| 150 | 5 | `public static double householdsShare(HouseholdBalance bal, Household cell)` | A cell's households over every cell's; NaN in a city with none. |
| 157 | 5 | `public static double peopleShare(HouseholdBalance bal, Household cell)` | A cell's people over every cell's; NaN in a city with none. |
| 164 | 4 | `public static double tierTakeHome(HouseholdAccounts hh, int row)` | All of the tier's receipts after taxes, including board and food help. |

