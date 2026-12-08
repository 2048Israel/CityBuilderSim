# LoanPackage.java - 221 lines · 12 methods · 20 constants · model

`ham/citybuildersim/LoanPackage.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> A package of a bank's household loans sold as a pass-through: the buyer is paid the loans' interest less the
> bank's servicing fee and their principal as it is paid and prepaid, and bears their defaults less what is
> recovered (LP1).
> WHY: until LP1 a loan stayed on the bank's book from its advance to its last payment, so a bank's lending was
> bounded by its own capital and no one else's money ever funded a home (spec-credit-housing.md 2.5). A package
> lets the bank pass a month's loans of one kind to a buyer for a price; the price is packages.py part 1's, a
> bond's: the cash flows discounted at the buyer's yield, which is why a package of loans that default more sells
> for less. This class is the pure half, the price and the buyers' appetite; a sold package is a {@link Sold}.

**Used by (1):** [PackageCheck](PackageCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 17 | `LoanPackage.Kind.INSURED` |  |
| 17 | `LoanPackage.Kind.UNINSURED` |  |
| 17 | `LoanPackage.Kind.CARDS` |  |
| 20 | `LoanPackage.Buyer.FUND` |  |
| 20 | `LoanPackage.Buyer.ABROAD` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 23 | `LoanPackage.SERVICING_MORTGAGE` | `0.0025` | The bank's servicing fee on a mortgage package, a yearly share of its balance (est.). |
| 25 | `LoanPackage.SERVICING_CARDS` | `0.02` | The bank's servicing fee on a package of card balances, a yearly share of its balance (est.). |
| 27 | `LoanPackage.RECOVERY` | `0.75` | The share of an uninsured mortgage's balance recovered when it defaults (est., packages.py part 1). |
| 29 | `LoanPackage.CARD_RECOVERY` | `0.05` | The share of a defaulted card balance recovered (est., packages.py part 1b). |
| 31 | `LoanPackage.PREPAY_CPR` | `0.08` | The yearly share of a mortgage package's balance prepaid, as the price assumes (est., packages.py part 1). |
| 33 | `LoanPackage.CARD_CPR` | `0.9` | The yearly share of a card pool's balance paid down, as the price assumes (packages.py 1b: near a fifth of it a month). |
| 35 | `LoanPackage.CARD_AMORTIZATION` | `6` | The months a card pool's balance is amortized over once its revolving period ends (packages.py 1b's card pool). |
| 37 | `LoanPackage.CARD_LIFE` | `24` | The months a card package lasts before the bank buys it back at par (packages.py 1b's card pool). |
| 39 | `LoanPackage.SPREAD_INSURED` | `0.0020` | The yield a buyer asks over the benchmark on an insured package (CMB purchase spreads 12-29 bp, Bank of Canada 2026, S23). |
| 41 | `LoanPackage.SPREAD_UNINSURED` | `0.0100` | The yield a buyer asks over the benchmark on an uninsured mortgage package (est.). |
| 43 | `LoanPackage.SPREAD_CARDS` | `0.0150` | The yield a buyer asks over the benchmark on a package of card balances (est.). |
| 45 | `LoanPackage.LAX_PD` | `0.25` | The rise in defaults on a loan whose risk the bank passes on whole, per unit of laxity (Keys et al. |
| 47 | `LoanPackage.LAX_VOLUME` | `0.30` | The rise in a bank's approvals per unit of laxity (est.). |
| 49 | `LoanPackage.LEARN` | `24` | The months of defaults a buyer prices a package on (packages.py part 2, est.). |
| 51 | `LoanPackage.REFERENCE` | `120` | The months of defaults a buyer reads as its reference for what is usual (packages.py part 2, est.). |
| 53 | `LoanPackage.PAY_LESS` | `1.25` | The multiple of its reference that recent defaults reach before buyers begin to buy less (packages.py part 2, est.). |
| 55 | `LoanPackage.STAY_AWAY` | `1.5` | The multiple of its reference that recent defaults reach before buyers buy none (packages.py part 2, est.). |
| 57 | `LoanPackage.REFERENCE_FLOOR` | `0.001` | The least yearly default rate a reference is read as, so a city that has seen none does not divide by zero. |
| 59 | `LoanPackage.OFFER_SHARE` | `0.5` | The share of a month's new loans of a kind the bank offers for sale (est., the study's "sells half" row). |
| 61 | `LoanPackage.FUND_SHARE` | `0.10` | The share of its value the fund holds in insured packages by its rule (est.). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 175 | `public int id` | This package's number among the city's sold packages. |
| 176 | `public Kind kind` |  |
| 177 | `public Buyer buyer` |  |
| 179 | `public int contract` | The HomeContracts id of the loans it was made of; -1 for cards. |
| 181 | `public int month` | The month it was lent and sold. |
| 183 | `public double share` | Its share of the contract's dollars first lent; for cards 0. |
| 185 | `public double price` | What the buyer paid, per 100 of balance. |
| 187 | `public double rate` | The coupon when it was sold. |
| 189 | `public double lax` | The laxity it was lent at. |
| 191 | `public int termLeft` | The months until the bank buys it back at par. |
| 193 | `public double lent` | Its share times the city's dollars first lent on its contract, last month. |
| 195 | `public double owes` | What a dollar first lent owed, last month. |
| 197 | `public double balance` | Its performing balance now: lent x owes; for cards its share of the card book. |
| 199 | `public double inMarket` | Its claim on the home market's pool of loans for sale. |
| 201 | `public double interest` | The interest the buyer has been paid, over the package's life. |
| 203 | `public double principal` | The principal the buyer has been paid, over the package's life. |
| 205 | `public double losses` | The losses the buyer has borne, over the package's life. |
| 207 | `public double servicing` | The servicing the bank has kept, over the package's life. |
| 209 | `public double paid` | What the buyer paid for it, in dollars. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 209 | **type** `public final class LoanPackage` | A package of a bank's household loans sold as a pass-through: the buyer is paid the loans' interest less the bank's servicing fee and their principal as it is paid and prepaid, and bears their defaults less what is re... |
| 14 | 1 | `private LoanPackage()` |  |
| 17 | 1 | **type** `public enum Kind` | What the loans are: mortgages the city insures, mortgages it does not, or card balances. |
| 20 | 1 | **type** `public enum Buyer` | Who bought the package: the city's own fund, or a buyer abroad. |
| 64 | 3 | `static double servicing(Kind kind)` | The bank's yearly servicing fee on a package of this kind. |
| 69 | 7 | `static double recovery(Kind kind)` | The share of a defaulted balance the buyer gets back: the city's guarantee makes an insured default a repayment at par. |
| 78 | 7 | `static double spread(Kind kind)` | The yield a buyer asks over the benchmark on a package of this kind. |
| 87 | 1 | **type** `public record Flows(double[] cash, double[] principal)` | A package's monthly cash to the buyer, and the fall in its balance each month (what was repaid, prepaid and defaulted). |
| 89 | 3 | `private static void need(boolean ok, String what, double value)` |  |
| 93 | 3 | `private static void finiteNonNegative(String what, double value)` |  |
| 98 | 5 | `static double smm(double cpr)` | The monthly rate that, compounded for twelve months, is a yearly one (packages.py smm). |
| 109 | 32 | `static Flows cashFlows(double coupon, double servicing, int months, double cpr, double cdr, double recovery, double balance, in...` | The buyer's monthly cash flows on a pool: interest net of servicing, scheduled principal, prepayment, and what defaults recover; the same loop as packages.py cash_flows, in the same order. |
| 143 | 9 | `static double price(double[] cash, double yearly)` | What a buyer asking this yearly yield pays for these monthly cash flows (packages.py price): each discounted by the month's yield. |
| 154 | 8 | `static double averageLifeMonths(double[] principal)` | The months to a package's average dollar of principal (packages.py wal, in months); 0 where none is repaid. |
| 167 | 4 | `static double appetite(double expect, double reference)` | The share of its usual offer the buyers will take: all of it while recent defaults are no more than PAY_LESS over the reference, none from STAY_AWAY over it, and a straight line between (packages.py part 2). |
| 173 | 48 | **type** `public static final class Sold` | The record of one sold package: who bought it, on what terms, and what has passed between since. |
| 212 | 8 | `public Sold copy()` _(in LoanPackage.Sold)_ | A copy of this record, for a caller that changes the copy. |

