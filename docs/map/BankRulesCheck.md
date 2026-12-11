# BankRulesCheck.java - 1,568 lines · 49 methods · 9 constants · harnesses

`ham/citybuildersim/BankRulesCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The window against collateral and the bank's rules as the player's dials.
> WHY (CBK3): a capital-only equity desk could be financed without limit at
> the window. Numbered sections cause collateral, funding and credit limits;
> the optional evidence run plays a second copy of the supplied autosave.
> Sections 3f to 3i (WM1/WM2): a collateral reprice is no unlawful loan;
> foreign repricing is called that month, with each call proved met or owed.

**Uses:** [LongPlaytest](LongPlaytest.md) (70), [MoneyAudit](MoneyAudit.md) (68), [CentralBank](CentralBank.md) (53), [BankRules](BankRules.md) (43), [Game](Game.md) (42), [Bank](Bank.md) (41), [LongTermBond](LongTermBond.md) (26), [GameFiles](GameFiles.md) (18), [DebtManager](DebtManager.md) (18), [CallTree](CallTree.md) (8), [ForeignAccounts](ForeignAccounts.md) (8), [YieldCurve](YieldCurve.md) (7), [SectorStatements](SectorStatements.md) (6), [ForeignCheck](ForeignCheck.md) (6), [Equity](Equity.md) (6), [Mortgage](Mortgage.md) (6), [Exchange](Exchange.md) (5), [TempDirs](TempDirs.md) (4), [Sectors](Sectors.md) (4), [CentralBankCheck](CentralBankCheck.md) (4), [Debt](Debt.md) (3), [ShortTermTBill](ShortTermTBill.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (2), [GameVersion](GameVersion.md) (1), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (1), [Founding](Founding.md) (1)

**Used by (5):** [CentralBankCheck](CentralBankCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [SaveFileCheck](SaveFileCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md)

## Sections

| line | section |
|---:|---|
| 701 | THE MARGIN CALL (WM1, 2026-11-29) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 18 | `BankRulesCheck.out` | `System.out` |  |
| 19 | `BankRulesCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 711 | `BankRulesCheck.HALF_THE_COLLATERAL` | `.5` | The share of the collateral the player's dial lets the window lend in these cities, so that the cap and not the request strikes the window. |
| 713 | `BankRulesCheck.SETTLE_LENDS` | `.5, CAP_FALLS_UNDER_THE_LOAN =.4, CAP_FALLS_TO_JUST_OVER_IT =.52, LENT_AFTER ...` | Of a cap: what a settle lends under it, where the cap falls to (under that loan, or just over it), and what is lent after the fall. |
| 715 | `BankRulesCheck.GREAT_PAPER` | `4e12, LATE_LOAN =.25` | The city's paper in the bank's hands at a size where the tolerance hides dollars, and the loan made late there. |
| 717 | `BankRulesCheck.OWN_SHARE` | `.05` | The bank's own funds against the bond it holds: the rest of the price is borrowed. |
| 719 | `BankRulesCheck.BOND_OUTPUT_MONTHS` | `24, BOND_OVER_DEPOSITS = 3, BOND_COUPON =.05` | The bond the bank holds: its face in months of the city's output and in times its depositors could fund, so it is the window that funds it; and its coupon. |
| 721 | `BankRulesCheck.BOND_MONTHS` | `240` | ...its months, long, so a point on the curve is worth something. |
| 723 | `BankRulesCheck.DOLLAR_SHARE` | `.25` | The dollar debt beside it, a share of it: enough to move the spread, and short of where the spread stops rising. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 17 | `static int fails` |  |
| 921 | `private final int settle` |  |
| 922 | `private final Runnable breaks` |  |
| 923 | `private int closes` |  |
| 1208 | `final Game city` |  |
| 1209 | `MoneyAudit.Result beforeCall` |  |
| 1210 | `MoneyAudit.Households householdsBeforeCall` |  |
| 1211 | `int opened` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 16 | 1553 | **type** `public final class BankRulesCheck` | The window against collateral and the bank's rules as the player's dials. |
| 21 | 4 | `static void check(String label, boolean ok)` |  |
| 26 | 5 | `static void silently(Runnable action)` |  |
| 33 | 15 | `static boolean dueLiabilityRowsFoot(Bank bank)` | Add the displayed liability rows themselves; the model's enum list cannot stand in for a missing visible row. |
| 49 | 1 | **type** `record WindowFixture(Bank bank, CentralBank window)` |  |
| 52 | 1 | `static WindowFixture deferredWindow()` | Native collateral and stable capital; the earlier repayment leaves a real principal claim, not a fresh advance. |
| 54 | 20 | `static WindowFixture deferredWindow(boolean fullCollateral)` |  |
| 75 | 61 | `static void windowInterestLaw()` |  |
| 137 | 47 | `static void windowArrearsLaw()` |  |
| 186 | 15 | `static double[] withoutWindowInterestDue(double[] saved)` | A native format-67 array fixture before CBK3's appended flow, sheet column and receivable stock. |
| 202 | 46 | `static void interestCollateralLaw()` |  |
| 249 | 67 | `static boolean windowInterestSaveChecks() throws Exception` |  |
| 318 | 58 | `static boolean saveChecks() throws Exception` | Real writer and loader, including an otherwise identical save with the new keys absent. |
| 378 | 45 | `static void evidence(Path source) throws Exception` | Reads only the supplied evidence folder; all play and autosaves use a fresh scratch. |
| 424 | 4 | `static boolean coldCollateralSameBits(double a, double b)` |  |
| 430 | 9 | `static int coldCollateralTreeSteps(DebtManager manager) throws ReflectiveOperationException` | Read only the existing cache to prove that excluded horizons were not fitted; no model test API. |
| 441 | 35 | `static DebtManager coldCollateralBook(double policy, int[] volatilityReads, boolean eligible)` | Independent pieces in insertion order: three increasing eligible maxima, then excluded longer pieces. |
| 478 | 19 | `static double coldCollateralReference(DebtManager manager, boolean proveOptionality)` | The old public per-paper valuation path, in its original accumulation order. |
| 498 | 52 | `static void coldCallableCollateral() throws ReflectiveOperationException` |  |
| 551 | 34 | `static void coldCallableTreePrefixes()` |  |
| 587 | 113 | `static void rolloverLaw() throws Exception` | Actual capital actions do not forgive debt; new credit and the next rollover use the live cap. |

### THE MARGIN CALL (WM1, 2026-11-29) (lines 701-1568)

| line | len | member | says |
|---:|---:|---|---|
| 726 | 19 | `static Game windowTown(String label, int months)` | A small town with a branch standing and the market quiet, played this many months. |
| 747 | 8 | `static void month(Game g)` | A month, its settles alone left on the watch. |
| 757 | 7 | `static void bankHolds(Game g, LongTermBond bond)` | The bond stood in the bank's hands between two presses, bought with borrowed money but for OWN_SHARE of it, and the player's window limit at half the collateral. |
| 765 | 3 | `static double bondFace(Game g)` |  |
| 770 | 1 | `static java.util.Set<String> auditOf(Game g)` | The findings this month's funding audit raises, read apart from any other run's, whose own are put back. |
| 773 | 16 | `static java.util.Map<String, Integer> timesSaid(Game g)` | ...and how many times it raises each. |
| 791 | 5 | `static java.util.Set<String> auditUntilWm1(Game g)` | ...and what the audit said of the same month until WM1: the window against its collateral as the month's end left it, nobody having watched a settle. |
| 797 | 4 | `static boolean moneyExact(Game g)` |  |
| 802 | 1 | `static boolean sameBits(double a, double b)` |  |
| 805 | 1 | **type** `record Repricing(String name, Game city, Runnable cause, java.util.function.BooleanSupplier happened, Runna...` | A city about to reprice: what makes it happen before the press, whether it did, and the cause alone undone and put back for the cap to be read between. |
| 808 | 16 | `static Repricing pegBreak(String label)` | The peg that breaks by its vault, with inflation struck: the curve leaves the tied dial for the rule's path (ASH4's m148). |
| 826 | 17 | `static Repricing dollarsRevalued(String label)` | The dollar debt told a weaker D$ after the settle: what the city owes, and so its spread and its curve (BPM1's m286 and m213). |
| 845 | 13 | `static Repricing rateRise(String label)` | A rate raised at a stroke: the month's point enters the rate's own history at its end, and a callable bond is worth what that history's volatility leaves it. |
| 860 | 53 | `static void repricedThenCalled(Repricing r, double reservesLeft)` | The month of the reprice and the month that calls it, judged; drained, the central bank's reserves are spent before the call but for this share of it. |
| 914 | 4 | `static void repricedWindowLaw()` |  |
| 920 | 18 | **type** `static final class BrokenLender extends LongPlaytest.WindowWatch` | A lender that breaks its own rule: the settle closes as the model has it, and this lands before the watch reads what it closed on. |
| 926 | 6 | `BrokenLender(Game g, int settle, Runnable breaks)` _(in BankRulesCheck.BrokenLender)_ | Breaks at the close of this settle of the month, counted from nothing. |
| 933 | 4 | `public void settle(boolean closed)` _(in BankRulesCheck.BrokenLender)_ |  |
| 940 | 6 | `static void lendPast(Game g, double x)` | Lends at the window past every limit: the capacity callback broken, then put back. |
| 948 | 6 | `static void settlePast(Game g, double owed)` | ...and settles past them. |
| 955 | 35 | `static void lentPastLaw() throws ReflectiveOperationException` |  |
| 995 | 102 | `static void lentIntoAFall(Game g) throws ReflectiveOperationException` | REV-WM1: a settle that leaves headroom under its own cap is no cover for what is lent after the collateral has fallen. |
| 1102 | 45 | `static void lentAtScale(Game g) throws ReflectiveOperationException` | REV-WM1: in a city so large that MoneyAudit.tolerance() hides dollars, a loan of LATE_LOAN past a fallen cap is still lending past it: posted as an advance, counted as funded out of what was owed, or written up with n... |
| 1148 | 57 | `static void callMissedLaw() throws ReflectiveOperationException` |  |
| 1207 | 16 | **type** `static final class SameMonthWatch extends LongPlaytest.WindowWatch` | Reads the audit the currency consumed, at the opening of the third settle. |
| 1213 | 1 | `SameMonthWatch(Game city)` _(in BankRulesCheck.SameMonthWatch)_ |  |
| 1215 | 7 | `public void settle(boolean closed)` _(in BankRulesCheck.SameMonthWatch)_ |  |
| 1225 | 6 | `static double[] cityEdge(MoneyAudit.Result a)` | Every foreign component, including both gross sides: net equality cannot hide a new edge flow. |
| 1232 | 5 | `static boolean sameHouseholds(MoneyAudit.Households a, MoneyAudit.Households b)` |  |
| 1239 | 34 | `static void resolutionAcrossStrikes()` | A genuine rescue with foreign owners makes clearing between strikes observable. |
| 1275 | 65 | `static void sameMonthRepriced(Repricing r, boolean shortReserves)` | The fall is caused by the same WM1 fixtures; no cap or collateral is mocked. |
| 1341 | 7 | `static void sameMonthCallLaw()` |  |
| 1349 | 219 | `public static void main(String[] args) throws Exception` |  |

