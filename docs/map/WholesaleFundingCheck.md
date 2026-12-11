# WholesaleFundingCheck.java - 761 lines · 22 methods · 26 constants · harnesses

`ham/citybuildersim/WholesaleFundingCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The bank's own wholesale spread, a twelve-month ladder and a market closed to an insolvent bank (BFW1), and the
> increment on the window's overdue principal (BWP1).
> WHY: on main a bank at 0.4% capital against a 10.5% target paid foreign lenders the sovereign's rate, as one over its
> target did; the whole stock repriced at each month's quote; and a bank in resolution was lent whatever it asked. The window's
> principal its reserves could not take back (CentralBank.getWindowDeferred()) paid the base rate and nothing for being
> overdue. What this has to prove:
> 
>   1. The spread: none at or over the capital target; WHOLESALE_CAPITAL_SPREAD a point at three thinner levels, rising
>      as capital thins; the whole target's worth at no capital and no more under it; the offer is the quote and the
>      spread; the funds-transfer price moves by the spread times the foreign share.
>   2. The ladder, the market open: a stock lent from nothing is locked at the offer; a month later a twelfth rolls at
>      the new offer and the rest keeps its rate; new money is struck at the offer; a repayment under the twelfth
>      reprices only the rest, one over it leaves the rate; a second settle in a month rolls nothing again; each month's
>      foreign bill is the opening stock at the opening locked rate over twelve.
>   3. Closure, for a bank insolvent and a bank in resolution: asking for more, the stock does not rise, the refused rise
>      is counted and none is lent; the stock still falls when the need falls; the stayed stock's interest is still
>      charged; the window is asked for what the market refused, up to its credit limit; a recapitalised bank borrows
>      again at the offer.
>   4. Conservation through opening, refinancing, repayment and closure: the gross pool moves by the declared flows to
>      a cent, and nothing owed is erased.
>   5. The overdue principal: its increment is the principal times WINDOW_ARREARS_PENALTY over twelve, added once to the
>      bill, its base rate booked once; the central bank's interest is the bank's bill; partial repayment lowers the next
>      month's increment, full repayment ends it; none is charged in the month a settle first defers principal, nor in
>      resolution; repayment stays within reserves; the pool and M0 close.
>   6. Saved: the funding array round-trips to the bit and an old seven-number one reads its rate as quote and locked
>      rate; the month's lines carry the increment as their last number; a played city saved and loaded runs on as
>      the unsaved city does.
>   7. A played city: 120 months of the same seed, the money audit closes each month and each month's foreign bill is the
>      closing stock at the closing locked rate over twelve; the ladder's figures are printed for the notes.

**Uses:** [Bank](Bank.md) (47), [CentralBank](CentralBank.md) (19), [BankRulesCheck](BankRulesCheck.md) (15), [BankRules](BankRules.md) (9), [Game](Game.md) (7), [MoneyAudit](MoneyAudit.md) (3), [GameFiles](GameFiles.md) (3), [Founding](Founding.md) (1), [Nations](Nations.md) (1), [TreasuryFund](TreasuryFund.md) (1), [HomeMarketCheck](HomeMarketCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 133 | · 1 |
| 181 | · 2 |
| 291 | · 3 |
| 381 | · 4 |
| 433 | · 5 |
| 604 | · 6 |
| 703 | · 7 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 39 | `WholesaleFundingCheck.out` | `System.out` |  |
| 48 | `WholesaleFundingCheck.CENT` | `MoneyAudit.CENT` | Dollar figures agree to the cent when they differ by no more than this. |
| 50 | `WholesaleFundingCheck.EPS` | `1e-12` | Rates and ratios agree when they differ by no more than this. |
| 52 | `WholesaleFundingCheck.MONTHS_A_YEAR` | `12` | The months in a year, over which a yearly rate is billed. |
| 54 | `WholesaleFundingCheck.LOANS` | `1_000_000` | The loan book of the bare bank every fixture borrows against, in dollars. |
| 56 | `WholesaleFundingCheck.POLICY` | `.10` | The policy rate the window's bill is struck at. |
| 58 | `WholesaleFundingCheck.LADDER_SHARE` | `.5` | The capital the ladder's bank holds, as a share of its target: thin enough that the spread is open, solvent. |
| 60 | `WholesaleFundingCheck.OVER_SHARE` | `1.5` | The capital the spread is read at over the target, as a share of it. |
| 62 | `WholesaleFundingCheck.THINNER` | `{.75,.5,.25 }` | The capital shares the spread is read at under the target, thickest first. |
| 64 | `WholesaleFundingCheck.BELOW_NOTHING` | `{ -.5, - 5 }` | The capital shares, under nothing, that cost the whole target's worth and no more. |
| 66 | `WholesaleFundingCheck.QUOTES` | `{.06,.08,.05,.07,.09,.04,.12,.10,.03 }` | The foreign lenders' quote in each month of a fixture, a new one every month. |
| 68 | `WholesaleFundingCheck.NEW_SHARE` | `.005` | The new money asked in a fixture's month, as a share of its loan book. |
| 70 | `WholesaleFundingCheck.LATE_SHARE` | `.002` | The new money asked of a second settle in a month, as a share of its loan book. |
| 72 | `WholesaleFundingCheck.SHORTFALL_SHARE` | `.02` | What a bank is short of nothing by when its capital is gone, as a share of its loan book. |
| 74 | `WholesaleFundingCheck.REPAID_SHARE` | `.25` | The share of its stock a closed bank repays in the month its need falls. |
| 76 | `WholesaleFundingCheck.SMALL_REPAYMENT` | `.5` | The share of the maturing twelfth a small repayment is. |
| 78 | `WholesaleFundingCheck.LIMIT_SHARE` | `.5` | The share of what is asked, or of what the window holds, that the window's limit is set to, so that it binds. |
| 80 | `WholesaleFundingCheck.CONSERVED_REPAYMENT` | `.05` | The share of its stock a bank repays in the conservation fixture's repayment month. |
| 82 | `WholesaleFundingCheck.FIXTURE_NEED` | `100` | What the window's first-deferral fixture borrows past its deposits, in dollars: the need BankRulesCheck.deferredWindow starts from. |
| 84 | `WholesaleFundingCheck.LARGE_REPAYMENT` | `2.5` | The number of maturing twelfths a large repayment is. |
| 86 | `WholesaleFundingCheck.RECAPITALISED_BOOK` | `3` | The loan book a recapitalised bank is carried by, as a multiple of the one it was thin on. |
| 88 | `WholesaleFundingCheck.FOREIGN_SHARE` | `.4` | The foreign share of the funds-transfer price's fixture. |
| 90 | `WholesaleFundingCheck.PARTIAL_SHARE` | `.25` | Of what the central bank holds in reserves a partial repayment leaves, the share the fixture hands it: a quarter of the principal. |
| 92 | `WholesaleFundingCheck.SEED` | `22` | The seed of the played city, and of the city saved. |
| 94 | `WholesaleFundingCheck.MONTHS` | `120` | The months the played city runs. |
| 96 | `WholesaleFundingCheck.SAVE_MONTHS` | `120` | The most months the saved city is played before its books are read, looking for a stock and a window together. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `static int fails, checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 725 | **type** `public final class WholesaleFundingCheck` | The bank's own wholesale spread, a twelve-month ladder and a market closed to an insolvent bank (BFW1), and the increment on the window's overdue principal (BWP1). |
| 41 | 5 | `static void check(String label, boolean ok)` |  |
| 98 | 1 | `static boolean near(double a, double b, double tolerance)` |  |
| 101 | 6 | `static Bank thin(double shareOfTarget)` | A bare bank with a loan book and capital at the given share of its target, no deposits: it owes the rest. |
| 109 | 8 | `static CentralBank windowFor(Bank b)` | The central bank beside a bare bank as Game wires them: its capacity the bank's credit limit, its claim and its interest due the bank's to read. |
| 119 | 1 | `static double pool(Bank b, CentralBank cb)` | What the bank's funding is, gross: its cash, the window's advance and the foreign stock. |
| 122 | 5 | `static double declared(Bank b, CentralBank cb)` | The change in that pool a month declares (BankRulesCheck.windowInterestLaw's own line), from a month's flows. |
| 129 | 3 | `static double m0Declared(CentralBank cb)` | The change in M0 the same month declares: advances and interest paid on reserves made it, repayments and interest collected destroyed it. |

### 1 (lines 133-180)

| line | len | member | says |
|---:|---:|---|---|
| 135 | 45 | `static void spread()` |  |

### 2 (lines 181-290)

| line | len | member | says |
|---:|---:|---|---|
| 183 | 107 | `static void ladder()` |  |

### 3 (lines 291-380)

| line | len | member | says |
|---:|---:|---|---|
| 293 | 87 | `static void closure(String name, boolean resolution)` |  |

### 4 (lines 381-432)

| line | len | member | says |
|---:|---:|---|---|
| 384 | 13 | `static double month(Bank b, CentralBank cb, double quote, double cashMove, boolean resolve)` | One month as Game closes it, with the month's lending or repaying (a move of cash) before the funding and a resolution if asked. |
| 398 | 8 | `static void step(String name, Bank b, CentralBank cb, double quote, double cashMove, boolean resolve)` |  |
| 407 | 25 | `static void conservation()` |  |

### 5 (lines 433-603)

| line | len | member | says |
|---:|---:|---|---|
| 436 | 7 | `static double[] windowLaw(Bank b, double held, double deferred, double due)` | The window's bill by the law of RES3 and BWP1: {principal overdue, its increment, its base cost, the whole bill}. |
| 445 | 4 | `static void closeWindow(Bank b, CentralBank cb)` | A month's close of the window alone, as Game does it with nothing to fund abroad. |
| 450 | 4 | `static void settleWindow(Bank b, CentralBank cb)` |  |
| 456 | 5 | `static BankRulesCheck.WindowFixture overdue()` | The deferred-principal fixture with the window's collateral share at nothing, so no bill is refinanced into principal and what is not collected stays owed. |
| 462 | 141 | `static void pastDue()` |  |

### 6 (lines 604-702)

| line | len | member | says |
|---:|---:|---|---|
| 606 | 6 | `static Game found(String label)` |  |
| 613 | 89 | `static void saved() throws Exception` |  |

### 7 (lines 703-761)

| line | len | member | says |
|---:|---:|---|---|
| 705 | 43 | `static void played()` |  |
| 749 | 12 | `public static void main(String[] args) throws Exception` |  |

