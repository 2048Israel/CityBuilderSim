# BudgetLines.java - 142 lines · 8 methods · 4 constants · model

`ham/citybuildersim/BudgetLines.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The budget's lines as Government's Revenue and Spending list them (UX20, docs/queue/UX20.md 4 and 8): every
> line a figure NationalAccounts keeps, in the order the pages have always drawn them, and which of what came in
> is a tax.
> 
> <p>WHY. The two lists were the screen's (GovernmentScreen.revenueNames(), revenueAmounts(), spendingNames(),
> spendingAmounts(), 0.7.31 to 0.9.262), and UX20 draws the month as a flow (GovernmentFlow) and puts what is not a
> tax apart (mockup 10). Three readers of one list want it in the model, where a check reads it without the toolkit
> and the flow, the rows and the head cannot list different lines. The lists add up to the totals under them
> (NationalAccounts.getTotalRevenue(), getTotalExpenses()); BooksPanelCheck holds that.
> 
> <p>Pure: reads the accounts handed in and changes nothing.

**Uses:** [NationalAccounts](NationalAccounts.md) (7)

**Used by (10):** [BooksPanelCheck](BooksPanelCheck.md), [CityNeeds](CityNeeds.md), [GovernmentFlow](GovernmentFlow.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyScreen](PolicyScreen.md), [SankeyCheck](SankeyCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 27 | `BudgetLines.REVENUE` | `List.of("Business tax", "Sales tax", "Wage tax", "Property tax", "Pension con...` | Revenue's line names, in the order the list and the ring have always kept (a new line goes on the end). |
| 41 | `BudgetLines.TAXES` | `Set.of("Business tax", "Sales tax", "Wage tax", "Property tax", "Pension cont...` | Which of Revenue's lines are taxes: what a rate on Policy › Taxes levies, on profit, sales, pay, property, a gain, a dividend, fuel or a berth. |
| 46 | `BudgetLines.SPENDING` | `List.of("Pensions", "EI", "Student grants", "Healthcare", "Education", "Polic...` | Spending's line names, in the order the list and the ring have always kept. |
| 133 | `BudgetLines.RETIRED_GAIN` | `"Gain(loss) on debt retired", EXCHANGE_GAIN = "Exchange gain(loss) on foreign...` | The gains the month's result carries below the operating lines, no cash (NationalAccounts.getBalance()): their names. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 123 | **type** `public final class BudgetLines` | The budget's lines as Government's Revenue and Spending list them (UX20, docs/queue/UX20.md 4 and 8): every line a figure NationalAccounts keeps, in the order the pages have always drawn them, and which of what came i... |
| 21 | 1 | `private BudgetLines()` |  |
| 24 | 1 | **type** `public record Line(String name, double amount, boolean tax)` | One line: its name as the pages print it, its month's amount in the game's thousands, and whether it is a tax. |
| 53 | 22 | `public static List<Double> revenueAmounts(NationalAccounts na)` | Revenue's amounts, a line each in REVENUE's order: together NationalAccounts.getTotalRevenue(). |
| 77 | 24 | `public static List<Double> spendingAmounts(NationalAccounts na)` | Spending's amounts, a line each in SPENDING's order: together NationalAccounts.getTotalExpenses(). |
| 103 | 6 | `public static List<Line> revenue(NationalAccounts na)` | Revenue's lines, named and marked, in REVENUE's order. |
| 111 | 6 | `public static List<Line> spending(NationalAccounts na)` | Spending's lines, in SPENDING's order (none is a tax). |
| 119 | 5 | `public static double taxes(NationalAccounts na)` | What the taxes took in this month: Revenue's tax lines together. |
| 126 | 5 | `public static double notTaxes(NationalAccounts na)` | ...and what came in that is not a tax: the rest of getTotalRevenue(). |
| 137 | 5 | `public static List<Line> gains(NationalAccounts na)` | ...and their amounts, in that order: getBalance() less what came in and plus what was paid out. |

