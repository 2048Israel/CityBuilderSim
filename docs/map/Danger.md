# Danger.java - 100 lines · 14 methods · 1 constants · interface

`ham/citybuildersim/ui/Danger.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> What colour a figure of the two banks is drawn in when it is a danger (UX12): every line here asks the model where
> its own minimum, floor or target stands (this year's inflation, the header), and none holds a number of its own.
> 
> <p>WHY. UX1's audit 4, worst problem 5, on the big city: the central bank's equity of minus 214% of its assets was a
> grey ratio at the foot of a list, inflation three points under its target was white, a leverage ratio under its
> minimum was white beside its gauge, a profit was green beside a return of minus 405%, trust a point over its floor was
> white, and money from abroad of 1% of the bank's funding was an amber card. A colour here means what the model means
> by it: red is past a line the model itself acts on, amber is over the line and short of it, and the head's white is
> neither. One figure is the header's too, this year's inflation, and has the header's colour.

**Uses:** [Palette](Palette.md) (12), [Expectations](Expectations.md) (5), [Bank](Bank.md) (3), [CentralBank](CentralBank.md) (2), [PriceIndex](PriceIndex.md) (2), [DebtManager](DebtManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [UserInterface](UserInterface.md) (1), [CityNeeds](CityNeeds.md) (1), [ForeignAccounts](ForeignAccounts.md) (1)

**Used by (5):** [BankScreen](BankScreen.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `Danger.NONE` | `Palette.TEXT_HEAD` | A figure in no danger. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 78 | **type** `public final class Danger` | What colour a figure of the two banks is drawn in when it is a danger (UX12): every line here asks the model where its own minimum, floor or target stands (this year's inflation, the header), and none holds a number o... |
| 25 | 1 | `private Danger()` |  |
| 31 | 1 | `public static String equity(CentralBank cb)` | The central bank's equity: red below nothing, which is every dollar it has made against assets worth less (CentralBank.equity()). |
| 34 | 1 | `public static String centralProfit(double profit)` | A profit or a loss of the central bank's: red for a loss, and never green - what it earns is the treasury's. |
| 40 | 3 | `public static String inflation(PriceIndex prices, double target)` | Inflation over the year against its target, in the header's own colour (UserInterface.inflationColour(): Jerus's 3 and 5 points and the alarm on falling prices), since the header shows the same figure on every page. |
| 49 | 3 | `public static String smoothed(Expectations e, PriceIndex prices, double target)` | The inflation smoothed over a year that trust is judged on (Expectations.missFrom()), by the lines it is judged by: amber past Expectations.TOLERANCE, where it stops counting as on target, and red past MISS_SCALE more... |
| 54 | 3 | `public static String off(double miss)` | ...the same two lines for any miss, a fraction a year. |
| 59 | 1 | `public static String trust(Expectations e)` | Trust in the central bank: amber under CityNeeds.TRUST_RED, from which people expect what prices did rather than what the bank says - so near its floor too, Expectations.KMIN being under it. |
| 62 | 1 | `public static String advances(CentralBank cb)` | The treasury's advances: red at their ceiling (CentralBank.ceilingBound()), where the next is refused. |
| 65 | 1 | `public static boolean pastTheDial(double ruleRate)` | The gap between the rule and the dial that the dial's end leaves: amber when the rule asks for a rate past an end (DebtManager.MIN_POLICY_RATE, MAX_POLICY_RATE). |
| 68 | 3 | `public static String ratio(double ratio, double minimum, double target)` | A ratio of the commercial bank's against the model's own minimum and target for it: red under the one, amber under the other. |
| 73 | 3 | `public static String capital(Bank bank)` | The bank's equity over its weighted book, against capitalMinimum() and capitalTarget(). |
| 78 | 3 | `public static String leverage(Bank bank)` | The bank's equity over everything it holds, against leverageMinimum() and leverageTarget(). |
| 83 | 8 | `public static String profit(Bank bank, double profit)` | A profit of the commercial bank's: red for a loss; green only where the bank is paying or returning (Bank.payoutStance()), so never beside a capital it is rebuilding, is under its minimum for, or has lost. |
| 96 | 4 | `public static String foreignFunding(CapitalFlows hot, ForeignAccounts fx)` | The money from abroad in the bank's funding: red while it is leaving (CapitalFlows.isStopped()) or the vault holds less against it than CapitalFlows.PANIC_BACKING, the two things the alert is raised for (Alerts.Kind.M... |

