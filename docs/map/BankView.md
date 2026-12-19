# BankView.java - 42 lines · 5 methods · 0 constants · model

`ham/citybuildersim/BankView.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Detail rows and bar scales on the commercial bank's pages.

**Uses:** [Bank](Bank.md) (8), [Sectors](Sectors.md) (2)

**Used by (2):** [BankScreen](BankScreen.md), [ReformPanelTwin](ReformPanelTwin.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 7 | 36 | **type** `public final class BankView` | Detail rows and bar scales on the commercial bank's pages. |
| 9 | 1 | `private BankView()` |  |
| 12 | 3 | `public static boolean showsMoneyDetail(double amount, double moneyUnit)` | Whether a monetary amount warrants its own detail row. |
| 17 | 3 | `public static boolean showsGains(Bank bank, Bank.Line line, double moneyUnit)` | The income statement carries a gains line when either month had a gain or a loss. |
| 22 | 1 | **type** `public record SectorDebt(String sector, double now, double then)` | A sector's balance on a lending line, this month and a year ago. |
| 25 | 12 | `public static List<SectorDebt> sectorDebts(Bank bank, Bank.Sheet line, boolean known, double moneyUnit)` | The rows in a business loan or interim financing breakdown. |
| 39 | 3 | `public static double moneyBarScale(double first, double second, double moneyUnit)` | Common scale for the bank's branch and payout bars, with room above the larger amount. |

