# GovernmentFlow.java - 152 lines · 9 methods · 8 constants · model

`ham/citybuildersim/GovernmentFlow.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Government's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 14): each tax and income, Revenue's
> lines, into what was taken in; out to each line of spending, Spending's, and to the month's result, the surplus
> or the deficit, a closing band. The gains the result carries and no cash paid (BudgetLines.gains()) join the
> surplus alone, in their own tone, when the month kept money; otherwise they stand with the lines.
> 
> <p>WHY. The overview drew where the money came from and where it went as two bars (GovernmentScreen.budgetCard(),
> 0.7.31 to 0.9.262), and the reader added them up; Jerus asked for flows ("diagrams like sankey diagrams", 12-02).
> Every band is a BudgetLines figure, the closing band is worked out by Sankey.Builder.close() and nowhere else,
> and the parts come to NationalAccounts.getBalance(), the figure the overview's head prints (SankeyCheck).
> 
> <p>THE SIGNS. A Sankey draws nothing negative: a revenue line below nothing (a capital loss refunded) is paid out
> of what was taken in, a spending line below nothing comes in, and a gain below nothing (an exchange loss) is paid
> out. So every band is a positive figure on the side its sign sends it, and the result still comes to the balance.
> 
> <p>Tones by kind, never a verdict: money in is the money blue (MONEY and its steps), money out the spending
> orange (ui.Palette.MONEY_OUT, mockup 9's "money in blue, money out amber"), a gain no cash ORE.
> 
> <p>Pure: reads the accounts handed in and changes nothing.

**Uses:** [Sankey](Sankey.md) (20), [BudgetLines](BudgetLines.md) (12), [NationalAccounts](NationalAccounts.md) (2)

**Used by (3):** [GovernmentScreen](GovernmentScreen.md), [ReformFlowTwin](ReformFlowTwin.md), [SankeyCheck](SankeyCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `GovernmentFlow.TAKEN` | `"taken"` | What was taken in: every revenue band runs into it, every spending band out of it. |
| 31 | `GovernmentFlow.SURPLUS` | `"The month's surplus", DEFICIT = "The month's deficit"` | The month's result, as the overview's head names it. |
| 33 | `GovernmentFlow.IN` | `"in:", OUT = "out:", GAIN = "gain:"` | A node's key for a revenue line, a spending line and a gain: the prefix and the line's name. |
| 35 | `GovernmentFlow.HEADS` | `List.of("CAME IN", "", "WENT OUT")` | The heads over its three columns. |
| 37 | `GovernmentFlow.REVENUE_DOOR` | `"Revenue", SPENDING_DOOR = "Spending"` | The doors a tap opens: the screen's own words for its two pages. |
| 58 | `GovernmentFlow.SHORT` | `java.util.Map.ofEntries(java.util.Map.entry("Pension contributions", "Contrib...` | The words a long line is drawn under (the panel's labels are 120 px wide, a name and its figure; a name over one line is cut): a line not here is drawn as BudgetLines names it. |
| 87 | `GovernmentFlow.IN_TONES` | `{ "MONEY", "MONEY_LIGHT", "MONEY_DARK" }` | The tones the lines take in turn, in and out. |
| 88 | `GovernmentFlow.OUT_TONES` | `{ "MONEY_OUT", "MONEY_OUT_LIGHT", "MONEY_OUT_DARK" }` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 25 | 128 | **type** `public final class GovernmentFlow` | Government's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 14): each tax and income, Revenue's lines, into what was taken in; out to each line of spending, Spending's, and to the month's result, th... |
| 26 | 1 | `private GovernmentFlow()` |  |
| 40 | 1 | `public static String door(String page, String line)` | A node's door as the screen is told it: the page and the line's name ("Revenue:Business tax"), so a tap opens the line's own row. |
| 43 | 4 | `public static String pageOf(String door)` | The page a door names. |
| 49 | 4 | `public static String lineOf(String door)` | ...and the line on it, or null for a door that names only the page. |
| 78 | 1 | `private static String shown(String name)` | What a line is drawn as. |
| 81 | 4 | `private static String said(String name, String more)` | What a node says under the pointer: the whole name where it is drawn short, then what else there is to say. |
| 91 | 1 | `public static Sankey of(NationalAccounts na)` | The month's flow from the accounts. |
| 93 | 52 | `public static Sankey of(NationalAccounts na, double moneyUnit)` |  |
| 147 | 5 | `public static double result(Sankey s)` | The month's result as the flow draws it: the surplus node's figure, or the deficit's below nothing; NationalAccounts.getBalance() within a cent. |

