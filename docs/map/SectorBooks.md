# SectorBooks.java - 1,089 lines · 61 methods · 3 constants · model

`ham/citybuildersim/SectorBooks.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> A month of books for every business in the city, and last month's too.
> 
> WHY THIS EXISTS AT ALL. Six sectors used to keep their own figures in five
> different handlers, in five different shapes, and none of them could show
> LAST month at all. So: one shape, read once a month, kept for two months.
> What the sector screens draw is this. Since the sector template
> (2026-09-11) every sector strikes its statement in this shape itself - see
> Sector.Statement - and this class adds the flows the city recorded
> against its name (credit, subsidy, the owners, the money abroad) and keeps
> the comparative column.
> 
> NOTHING HERE FEEDS BACK. This class reads the model and is read by screens.
> No handler asks it a question, no decision depends on it, and deleting it
> would change nothing about how the city runs. That is the whole design
> constraint: a reporting layer that can affect the thing it reports is not a
> reporting layer, it is a bug waiting for a save/load to expose it.
> 
> IT IS SAVED, and that is not decoration. A statement whose comparative column
> is blank until you have played a month is a statement that is blank exactly
> when a returning player opens it - which is the same trap the schools fell
> into. Two months of six small records is a few hundred bytes.

**Uses:** [Debt](Debt.md) (18), [Good](Good.md) (11), [Equity](Equity.md) (8), [BusinessDebtManager](BusinessDebtManager.md) (7), [Sector](Sector.md) (5), [Game](Game.md) (4), [EconomyManager](EconomyManager.md) (2), [Sectors](Sectors.md) (2), [Exchange](Exchange.md) (1), [Statement](Statement.md) (1), [BalanceSheet](BalanceSheet.md) (1)

**Used by (45):** [BankCheck](BankCheck.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CentralBankCheck](CentralBankCheck.md), [CreditCheck](CreditCheck.md), [CrimeCheck](CrimeCheck.md), [DataSave](DataSave.md), [Game](Game.md), [GovernmentScreen](GovernmentScreen.md), [HistoryCheck](HistoryCheck.md), [HoldersCheck](HoldersCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [KeptBench](KeptBench.md), [KeptBondMarket](KeptBondMarket.md), [KeptCheck](KeptCheck.md), [LandClassCheck](LandClassCheck.md), [LandClassRenders](LandClassRenders.md), [LandClassView](LandClassView.md), [LongPlaytest](LongPlaytest.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [ManufacturingCheck](ManufacturingCheck.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MortgageCheck](MortgageCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PrizeCheck](PrizeCheck.md), [ReformFlowTwin](ReformFlowTwin.md), [ReloadCheck](ReloadCheck.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [ScaleCheck](ScaleCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPanel](SectorPanel.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorStatements](SectorStatements.md), [SectorView](SectorView.md), [SectorsView](SectorsView.md), [SectorsViewCheck](SectorsViewCheck.md), [SupplierCreditCheck](SupplierCreditCheck.md)

## Sections

| line | section |
|---:|---|
| 595 | THE TWO MONTHS |
| 641 | THE MONTH |
| 839 | SAVE AND RESTORE |
| 1034 | A REFORM |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 511 | `SectorBooks.Debt.KINDS` | `BusinessDebtManager.DEBT_KINDS` | The four kinds, as the statements name them: BusinessDebtManager.DEBT_KINDS. |
| 880 | `SectorBooks.DEBT_ROWS` | `12` | The rows a saved Debt is written as: six arrays, then moved's three and movedAtClose's three. |
| 925 | `SectorBooks.SHARES_SLOTS` | `7` | The slots a saved Shares is written as: shares, outstanding, price, fair value, traded (1 or 0), dividend, dividend a year. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 599 | `private final Map<String, SectorMonth> now` |  |
| 600 | `private final Map<String, SectorMonth> before` |  |
| 603 | `private final Map<String, Double> lastCash` | Closing cash from the month just recorded, which is next month's opening. |
| 606 | `private final Map<String, Debt> debtNow` | R1 and R2 for this month and last, and each company's share (0.7.74): saved since FW2 and FW6 - see Debt and Shares. |
| 607 | `private final Map<String, Shares> sharesNow` |  |
| 610 | `private final Map<String, Map<Good, double[]>> stockAtClose` | Each business's stock by good as the month closed, {units, price} (0.7.75, R6): next month's revaluation is last month's units at its prices. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 1059 | **type** `public final class SectorBooks` | A month of books for every business in the city, and last month's too. |
| 40 | 442 | **type** `public record SectorMonth(String sector, int month, double revenue, double inputs, double payroll, double e...` | One sector's month. |
| 327 | 3 | `public double equity()` _(in SectorBooks.SectorMonth)_ | What the sheet says the owners have. |
| 332 | 3 | `public double totalLiabilities()` _(in SectorBooks.SectorMonth)_ | What it owes: its loans and bonds, and since 0.7.44 its suppliers. |
| 336 | 5 | `public double totalAssets()` _(in SectorBooks.SectorMonth)_ |  |
| 343 | 3 | `public double operatingCost()` _(in SectorBooks.SectorMonth)_ | Everything above operating income: goods bought, payroll, utilities, repairs. |
| 356 | 19 | `public double unexplained()` _(in SectorBooks.SectorMonth)_ | What the cash flow statement adds up to, against what the cash actually is. |
| 377 | 9 | `public double unexplainedScale()` _(in SectorBooks.SectorMonth)_ | The size of the figures unexplained() is made of, every one of them as a magnitude: what MoneyAudit.tolerance() reads it against (0.7.54). |
| 394 | 6 | `public double businessNetIncome()` _(in SectorBooks.SectorMonth)_ | Its net income without the coupon on its dollars abroad, after the tax that coupon carried: what the business itself earned, the figure the share register values it on (EM1), its money counted at face beside it (HD2). |
| 402 | 3 | `public double foreignInterestAfterTax()` _(in SectorBooks.SectorMonth)_ | What the coupon on its dollars abroad left it after its tax: netIncome() less businessNetIncome(). |
| 406 | 3 | `public double margin()` _(in SectorBooks.SectorMonth)_ |  |
| 411 | 19 | `public static SectorMonth none(String sector)` _(in SectorBooks.SectorMonth)_ | An empty month, for a sector that has not been recorded yet. |
| 432 | 3 | `public double retained()` _(in SectorBooks.SectorMonth)_ | Its equity less its share capital: what it kept and what the model revalued (R3). |
| 437 | 3 | `public boolean hasLandByRelief()` _(in SectorBooks.SectorMonth)_ | Whether the sheet valued its land by the ground it stands on (landByRelief is read and has all six figures). |
| 442 | 3 | `public double landSqFtOf(int c)` _(in SectorBooks.SectorMonth)_ | Its land on one class of ground, square feet: c is 0 flat, 1 foothill, 2 steep and very steep (the slope class, which only works stand on). |
| 447 | 3 | `public double landPriceOf(int c)` _(in SectorBooks.SectorMonth)_ | ...and the price a square foot of that class was valued at. |
| 452 | 6 | `public double landByClassValue()` _(in SectorBooks.SectorMonth)_ | The sheet's land by class, each at its price: landSqFtOf(c) x landPriceOf(c) summed; the one-price figure (landSqFt() x landPrice()) where the month did not read it. |
| 460 | 3 | `public boolean landOnHills()` _(in SectorBooks.SectorMonth)_ | Whether any of its land stands on foothill or steep ground. |
| 465 | 12 | `SectorMonth withPaidIn(double capital, boolean derived)` _(in SectorBooks.SectorMonth)_ | The same month with its share capital put: a save from before 0.7.75, derived at the load (derivePaidIn()). |
| 478 | 3 | `public boolean isEmpty()` _(in SectorBooks.SectorMonth)_ |  |
| 507 | 37 | **type** `public record Debt(double[] interest, double[] owed, double[] withinYear, double[] withinFive, double[] rat...` | R1 AND R2 (0.7.74, the sector statements): one business's interest by instrument as its statement was struck, and what it owes by kind with what of it falls due within a year and within five, as its sheet was read - e... |
| 513 | 1 | `public double interestTotal()` _(in SectorBooks.Debt)_ |  |
| 514 | 1 | `public double owedTotal()` _(in SectorBooks.Debt)_ |  |
| 515 | 1 | `public double withinYearTotal()` _(in SectorBooks.Debt)_ |  |
| 516 | 1 | `public double withinFiveTotal()` _(in SectorBooks.Debt)_ |  |
| 518 | 6 | `private static double sum(double[] a)` _(in SectorBooks.Debt)_ |  |
| 525 | 4 | `Debt scaled(double s)` _(in SectorBooks.Debt)_ |  |
| 530 | 6 | `private static double[][] times(double[][] a, double s)` _(in SectorBooks.Debt)_ |  |
| 537 | 6 | `private static double[] times(double[] a, double s)` _(in SectorBooks.Debt)_ |  |
| 554 | 7 | **type** `public record Shares(double shares, double outstanding, double price, double fair, boolean traded, double d...` | One company's share as its month closed (0.7.74, the investor report): its shares, those outside the bank's desk, the last trade or fair value with whether it has traded, the register's fair value, the month's dividen... |
| 557 | 3 | `Shares scaled(double s)` _(in SectorBooks.Shares)_ |  |
| 579 | 2 | **type** `public record ShareFigures(double shares, double earnings, double dividend, double payout, double book, dou...` | A share's figures as the investor report and the Investors page say them, worked out from one month of the books and the share as that month closed (UX21 S5c; the Sectors screen worked them out itself until then). |
| 586 | 8 | `public static ShareFigures shareFigures(Shares s, SectorMonth m)` | One share's figures for one month, or null where it has none to give: no shares counted (a load from before FW6, a company that is not listed), no month recorded, or no shares in it. |

### THE TWO MONTHS (lines 595-640)

| line | len | member | says |
|---:|---:|---|---|
| 613 | 1 | `public Debt debt(String key)` | This month's R1 and R2 for one business, or null while not counted (a load, a founding). |
| 615 | 1 | `public Debt debtBefore(String key)` | ...and last month's. |
| 617 | 1 | `public Shares shares(String key)` | One company's share as this month closed, or null while not counted. |
| 619 | 1 | `public Shares sharesBefore(String key)` | ...and as last month closed. |
| 621 | 1 | `public SectorMonth get(Sector sector)` |  |
| 622 | 1 | `public SectorMonth previous(Sector sector)` |  |
| 624 | 3 | `public SectorMonth get(String key)` |  |
| 628 | 3 | `public SectorMonth previous(String key)` |  |
| 632 | 4 | `public boolean hasComparatives()` |  |
| 637 | 3 | `public boolean isEmpty()` |  |

### THE MONTH (lines 641-838)

| line | len | member | says |
|---:|---:|---|---|
| 650 | 24 | `public void takeMonth(Game game)` |  |
| 676 | 15 | `private static Debt readDebt(Game game, String key)` | R1 and R2 as the month's books read them (0.7.74): EconomyManager's splits, copied - null when it kept neither. |
| 692 | 5 | `private static double[][] copy(double[][] a)` |  |
| 699 | 8 | `private static Shares readShares(Game game, String key, double paid)` | A company's share as the month closes (0.7.74): null for one that is not listed or has no shares. |
| 718 | 95 | `private SectorMonth read(Game game, Sector sector)` | One sector's figures, off the statement it struck this month and the flows the city recorded against its name. |
| 823 | 15 | `public void derivePaidIn(Equity register)` | A SAVE FROM BEFORE 0.7.75 KEPT NO SHARE CAPITAL (R3): its two months read nothing there. |

### SAVE AND RESTORE (lines 839-1033)

| line | len | member | says |
|---:|---:|---|---|
| 852 | 1 | `public java.util.List<SectorMonth> thisMonth()` |  |
| 853 | 1 | `public java.util.List<SectorMonth> lastMonth()` |  |
| 855 | 3 | `private static java.util.List<SectorMonth> list(Map<String, SectorMonth> from)` |  |
| 870 | 8 | `public Map<String, double[][]> debtToSave(boolean thisMonth)` | R1 and R2 as the books took them, this month's or last month's (FW2, 2026-10-24), for the save: each sector's record as DEBT_ROWS rows of fresh arrays - interest, owed, within a year, within five, rate, runs to, then ... |
| 882 | 12 | `private static double[][] rowsOf(Debt d)` |  |
| 895 | 10 | `private static Debt debtOf(double[][] rows)` |  |
| 906 | 4 | `private static boolean finite(double[][] rows)` |  |
| 917 | 6 | `public void restoreDebt(Map<String, double[][]> saved, Map<String, double[][]> savedBefore)` | ...and put back by the load path after restoreFrom() (FW2): a loaded city's sheets split their debt, and its income statements their interest, as the saved city's did. |
| 932 | 12 | `public Map<String, double[]> sharesToSave(boolean thisMonth)` | Each company's share as the books took it, this month's or last month's (FW6, 2026-10-25), for the save: the record's figures in SHARES_SLOTS slots, as fresh arrays. |
| 949 | 12 | `public void restoreShares(Map<String, double[]> saved, Map<String, double[]> savedBefore)` | ...and put back by the load path after restoreFrom() (FW6): the Sectors screen's share report reads this month and last as the saved city's did, not "not counted" for two months. |
| 962 | 5 | `private static Shares sharesOf(double[] a, SectorMonth month)` |  |
| 974 | 12 | `public Map<String, Map<String, double[]>> stockToSave()` | Each business's stock by good as the month closed, for the save (FW6, 2026-10-25): {units, price} by the good's name, as fresh arrays, a business with no stock as an empty map (it was counted: its next revaluation is ... |
| 992 | 14 | `public void restoreStock(Map<String, Map<String, double[]>> saved)` | ...and put back by the load path after restoreFrom() (FW6): the month after a load counts its revaluation, last month's units at this month's prices, as the city that kept running does. |
| 1007 | 26 | `public void restoreFrom(java.util.List<SectorMonth> saved, java.util.List<SectorMonth> savedBefore)` |  |

### A REFORM (lines 1034-1089)

| line | len | member | says |
|---:|---:|---|---|
| 1045 | 10 | `public void redenominate(double scale)` |  |
| 1056 | 25 | `private static SectorMonth scaled(SectorMonth m, double s)` |  |
| 1083 | 6 | `private static double[] scaledByRelief(double[] v, double s)` | The land by class with its three prices rescaled and its three areas left (ET3); null stays null. |

