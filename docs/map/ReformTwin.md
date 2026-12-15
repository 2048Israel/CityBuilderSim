# ReformTwin.java - 278 lines · 15 methods · 2 constants · model

`ham/citybuildersim/ReformTwin.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Domestic debt and the month's history agree across currency reforms.

**Uses:** [Game](Game.md) (15), [Auction](Auction.md) (9), [HistorySave](HistorySave.md) (9), [AuctionCheck](AuctionCheck.md) (7), [DebtQuote](DebtQuote.md) (7), [Debt](Debt.md) (5), [TimeSkipReport](TimeSkipReport.md) (5), [DebtManager](DebtManager.md) (4), [Rollover](Rollover.md) (4), [PriceLevel](PriceLevel.md) (3), [InflationLinkedBond](InflationLinkedBond.md) (2), [Equity](Equity.md) (2), [DenominationCheck](DenominationCheck.md) (1), [ReformFlowTwin](ReformFlowTwin.md) (1), [Denomination](Denomination.md) (1), [GameFiles](GameFiles.md) (1), [FittingCheck](FittingCheck.md) (1), [NationalAccounts](NationalAccounts.md) (1), [Sector](Sector.md) (1), [ShortTermTBill](ShortTermTBill.md) (1)

**Used by (1):** [DenominationCheck](DenominationCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 75 | `ReformTwin.Paper.NOTE` |  |
| 75 | `ReformTwin.Paper.SERIAL` |  |
| 75 | `ReformTwin.Paper.TERM` |  |
| 75 | `ReformTwin.Paper.FLOAT` |  |
| 75 | `ReformTwin.Paper.LINKED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 21 | `ReformTwin.UNITS` | `{ 1e3, 1e9, Denomination.MAX_UNIT }` |  |
| 22 | `ReformTwin.BAND` | `1e-9` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 268 | **type** `final class ReformTwin` | Domestic debt and the month's history agree across currency reforms. |
| 13 | 1 | `private ReformTwin()` |  |
| 15 | 5 | `static void check()` |  |
| 24 | 30 | `private static void checkDomesticIssues()` |  |
| 55 | 8 | `private static Game debtCity(String name)` |  |
| 64 | 9 | `private static boolean reformTo(Game city, double unit)` |  |
| 74 | 23 | **type** `private enum Paper` |  |
| 77 | 9 | `DebtQuote quote(Game city, double amount, double lot, Auction.Cap cap)` _(in ReformTwin.Paper)_ |  |
| 87 | 9 | `String book(Game city, double amount, double lot, Auction.Cap cap)` _(in ReformTwin.Paper)_ |  |
| 98 | 1 | **type** `private record Issue(DebtQuote quote, double cash, double principal, double unsettled)` |  |
| 100 | 9 | `private static Issue issue(Game city, Paper paper, double amount, Auction.Cap cap)` |  |
| 110 | 3 | `private static double unsettled(DebtManager debt)` |  |
| 114 | 16 | `private static void compareIssue(String label, Issue plain, Issue reformed, double unit)` |  |
| 131 | 20 | `private static void noSale(String label, Game city, double asked)` |  |
| 152 | 53 | `private static void checkRecordedHistory(Game city)` |  |
| 206 | 17 | `private static void checkRollovers()` |  |
| 224 | 50 | `private static TimeSkipReport.AutoSale roll(String label, Game city, boolean shouldSell)` |  |
| 275 | 3 | `private static void money(String label, double plain, double reformed, double unit)` |  |

