# HouseholdBooks.java - 175 lines · 36 methods · 4 constants · model

`ham/citybuildersim/HouseholdBooks.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Uses:** [Household](Household.md) (16), [HouseholdBalance](HouseholdBalance.md) (8), [HouseholdAccounts](HouseholdAccounts.md) (5), [Statement](Statement.md) (2), [FamilyModel](FamilyModel.md) (2), [PayTier](PayTier.md) (1)

**Used by (10):** [GroceryCheck](GroceryCheck.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdJournal](HouseholdJournal.md), [MoneyWordsCheck](MoneyWordsCheck.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md)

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
| 34 | `private final double moneyUnit` |  |
| 35 | `private final double income, tax, takeHome, bills, fees, shopping, left, worth, shortfall, cover` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 158 | **type** `public final class HouseholdBooks` | The figures a household's books draw on People's Household money (HHS1), docked beside the panel and in Wide: the shares of take-home, the months owed, the ledger's gap from the month derived from the tier's totals, a... |
| 37 | 16 | `private HouseholdBooks(Household ledger, boolean family, double income, double tax, double takeHome, double bills, double fees,...` |  |
| 58 | 4 | `public static HouseholdBooks of(HouseholdBalance bal, HouseholdAccounts.Statement s, Household ledger, double cover, double mon...` | A family's books: the month is its statement (income, tax, rent, fees, shopping, left), the ledger its cell's, `cover` the model's months of cover for the cell (HouseholdBalance.monthsOfCover(), the matrix's own), the... |
| 65 | 3 | `public static HouseholdBooks outside(HouseholdBalance bal, HouseholdAccounts hh, FamilyModel families, Household ledger)` | The pensioner's ledger against estimated shopping or an outside ledger against a full basket. |
| 69 | 5 | `public static HouseholdBooks outside(HouseholdBalance bal, HouseholdAccounts hh, FamilyModel families, Household ledger, double...` |  |
| 76 | 3 | `public static double worthOf(HouseholdBalance bal, Household c)` | What one of them is worth with every debt off: financialAssets() less the cards (debt()) and the student loan (studentDebt()). |
| 81 | 3 | `public static double paperAndAbroad(HouseholdBalance bal, Household cell)` | The other financial holdings at the same marks as financialAssets(). |
| 86 | 4 | `public static double basketsShare(Household c)` | Share of the baskets needed at the last sale that the household got. |
| 92 | 9 | `public static double meanWorth(HouseholdBalance bal, PayTier tier)` | The working tier's mean, each stage and shape counted by households, including those with negative worth. |
| 106 | 3 | `public static double coverOf(double savings, double month)` | Months of cover by HouseholdBalance.monthsOfCover()'s own rule, for a ledger with no matrix cell: what they have put by over what the month leaves below nothing; infinite where it leaves nothing short, 0 short with no... |
| 110 | 1 | `public Household ledger()` |  |
| 112 | 1 | `public boolean family()` | True for a family's books (a statement behind them), false for a kind outside the families. |
| 113 | 1 | `public double income()` |  |
| 114 | 1 | `public double tax()` |  |
| 116 | 1 | `public double takeHome()` | What the shares are of: the statement's take-home (Statement.takeHome()), or the ledger's money to spend outside the families. |
| 118 | 1 | `public double bills()` | Rent for a family; Household.bills() (rent, fees and interest) outside the families. |
| 119 | 1 | `public double fees()` |  |
| 121 | 1 | `public double shopping()` | The statement's shopping for a family; the plan (Household.planned()) outside the families. |
| 123 | 1 | `public double left()` | What the month leaves, measured against a full basket outside the families. |
| 125 | 1 | `public double worth()` | What one of them is worth, every debt off (worthOf()): the savings and holdings at their marks, less the cards and the student loan. |
| 127 | 1 | `public double shortfall()` | What the month leaves them short, 0 where it is not: the statement's for a family, the matrix's or the grid's outside the families. |
| 129 | 1 | `public double cover()` | How many months what they have put by carries that shortfall: infinite where never short, NaN where nobody lives (monthsOfCover()). |
| 131 | 1 | `private double part(double part, double whole)` |  |
| 134 | 1 | `public double taxShare()` | Tax and contributions over what they earn; NaN with nothing earned. |
| 136 | 1 | `public double billsShare()` | The bills (rent, for a family) over take-home; NaN with no take-home. |
| 137 | 1 | `public double feesShare()` |  |
| 138 | 1 | `public double shoppingShare()` |  |
| 140 | 1 | `public double keepShare()` | What the month leaves over take-home; NaN outside the families, or with no take-home. |
| 142 | 1 | `public double monthsOwed()` | What they owe lenders (Household.debt()) in months of take-home; NaN with no take-home. |
| 145 | 1 | `public double ledgerTakeHome()` | The ledger's own take-home, as it was written during the month (Household.disposable()). |
| 147 | 1 | `public double ledgerApart()` | How far the ledger's take-home is from the month's (either way): 0 outside the families, where the two are one. |
| 149 | 1 | `public boolean ledgerDiffers()` | True where the two differ by more than a rounding: a dollar, or GAP_SHARE of take-home if that is more. |
| 152 | 1 | `public static boolean planBelowWant(Household c, double moneyUnit)` | A ledger's plan held more than half a dollar below its want (Household.planned() against want()). |
| 154 | 1 | `public static boolean groceriesShort(Household c)` | Fewer baskets got at the last sale than were needed (groceriesGot() under groceriesNeed()). |
| 157 | 5 | `public static double householdsShare(HouseholdBalance bal, Household cell)` | A cell's households over every cell's; NaN in a city with none. |
| 164 | 5 | `public static double peopleShare(HouseholdBalance bal, Household cell)` | A cell's people over every cell's; NaN in a city with none. |
| 171 | 4 | `public static double tierTakeHome(HouseholdAccounts hh, int row)` | All of the tier's receipts after taxes, including board and food help. |

