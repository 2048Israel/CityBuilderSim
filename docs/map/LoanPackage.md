# LoanPackage.java - 595 lines · 49 methods · 23 constants · model

`ham/citybuildersim/LoanPackage.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> A package of a bank's household loans sold as a pass-through: the buyer is paid the loans' interest less the
> bank's servicing fee and their principal as it is paid and prepaid, and bears their defaults less what is
> recovered (LP1).
> WHY: until LP1 a loan stayed on the bank's book from its advance to its last payment, so a bank's lending was
> bounded by its own capital and no one else's money ever funded a home (spec-credit-housing.md 2.5). A package
> lets the bank pass a month's loans of one kind to a buyer for a price; the price is packages.py part 1's, a
> bond's: the cash flows discounted at the buyer's yield, which is why a package of loans that default more sells
> for less. This class is the pure half, the price and the buyers' appetite; a sold package is a {@link Sold}.

**Uses:** [HomeContracts](HomeContracts.md) (14), [Game](Game.md) (4), [HomeMarket](HomeMarket.md) (2), [HouseholdBalance](HouseholdBalance.md) (1), [Bank](Bank.md) (1), [TreasuryFund](TreasuryFund.md) (1), [DebtManager](DebtManager.md) (1), [YieldCurve](YieldCurve.md) (1)

**Used by (3):** [Bank](Bank.md), [Game](Game.md), [PackageCheck](PackageCheck.md)

## Sections

| line | section |
|---:|---|
| 310 | · what it reads |
| 392 | · the month |

## Enum constants

| line | constant | says |
|---:|---|---|
| 22 | `LoanPackage.Kind.INSURED` |  |
| 22 | `LoanPackage.Kind.UNINSURED` |  |
| 22 | `LoanPackage.Kind.CARDS` |  |
| 25 | `LoanPackage.Buyer.FUND` |  |
| 25 | `LoanPackage.Buyer.ABROAD` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `LoanPackage.SERVICING_MORTGAGE` | `0.0025` | The bank's servicing fee on a mortgage package, a yearly share of its balance (est.). |
| 30 | `LoanPackage.SERVICING_CARDS` | `0.02` | The bank's servicing fee on a package of card balances, a yearly share of its balance (est.). |
| 32 | `LoanPackage.RECOVERY` | `0.75` | The share of an uninsured mortgage's balance recovered when it defaults (est., packages.py part 1). |
| 34 | `LoanPackage.CARD_RECOVERY` | `0.05` | The share of a defaulted card balance recovered (est., packages.py part 1b). |
| 36 | `LoanPackage.PREPAY_CPR` | `0.08` | The yearly share of a mortgage package's balance prepaid, as the price assumes (est., packages.py part 1). |
| 38 | `LoanPackage.CARD_CPR` | `0.9` | The yearly share of a card pool's balance paid down, as the price assumes (packages.py 1b: near a fifth of it a month). |
| 40 | `LoanPackage.CARD_AMORTIZATION` | `6` | The months a card pool's balance is amortized over once its revolving period ends (packages.py 1b's card pool). |
| 42 | `LoanPackage.CARD_LIFE` | `24` | The months a card package lasts before the bank buys it back at par (packages.py 1b's card pool). |
| 44 | `LoanPackage.SPREAD_INSURED` | `0.0020` | The yield a buyer asks over the benchmark on an insured package (CMB purchase spreads 12-29 bp, Bank of Canada 2026, S23). |
| 46 | `LoanPackage.SPREAD_UNINSURED` | `0.0100` | The yield a buyer asks over the benchmark on an uninsured mortgage package (est.). |
| 48 | `LoanPackage.SPREAD_CARDS` | `0.0150` | The yield a buyer asks over the benchmark on a package of card balances (est.). |
| 50 | `LoanPackage.LAX_PD` | `0.25` | The rise in defaults on a loan whose risk the bank passes on whole, per unit of laxity (Keys et al. |
| 52 | `LoanPackage.LAX_VOLUME` | `0.30` | The rise in a bank's approvals per unit of laxity (est.). |
| 54 | `LoanPackage.LEARN` | `24` | The months of defaults a buyer prices a package on (packages.py part 2, est.). |
| 56 | `LoanPackage.REFERENCE` | `120` | The months of defaults a buyer reads as its reference for what is usual (packages.py part 2, est.). |
| 58 | `LoanPackage.PAY_LESS` | `1.25` | The multiple of its reference that recent defaults reach before buyers begin to buy less (packages.py part 2, est.). |
| 60 | `LoanPackage.STAY_AWAY` | `1.5` | The multiple of its reference that recent defaults reach before buyers buy none (packages.py part 2, est.). |
| 62 | `LoanPackage.REFERENCE_FLOOR` | `0.001` | The least yearly default rate a reference is read as, so a city that has seen none does not divide by zero. |
| 64 | `LoanPackage.OFFER_SHARE` | `0.5` | The share of a month's new loans of a kind the bank offers for sale (est., the study's "sells half" row). |
| 66 | `LoanPackage.FUND_SHARE` | `0.10` | The share of its value the fund holds in insured packages by its rule (est.). |
| 247 | `LoanPackage.Book.YEAR` | `12` | The months of new loans and of sales that a kind's laxity is read over. |
| 249 | `LoanPackage.Book.CENT` | `0.01` | What is left of a package that is paid at par and dropped: under a cent of it, of balance and of claim on the market's pool. |
| 251 | `LoanPackage.Book.TINY` | `1e-9` | The least a balance is read as, so a book with no loans does not divide by zero. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 180 | `public int id` | This package's number among the city's sold packages. |
| 181 | `public Kind kind` |  |
| 182 | `public Buyer buyer` |  |
| 184 | `public int contract` | The HomeContracts id of the loans it was made of; -1 for cards. |
| 186 | `public int month` | The month it was lent and sold. |
| 188 | `public double share` | Its share of the contract's dollars first lent; for cards 0. |
| 190 | `public double price` | What the buyer paid, per 100 of balance. |
| 192 | `public double rate` | The coupon when it was sold. |
| 194 | `public double lax` | The laxity it was lent at. |
| 196 | `public double cityLent` | The city's dollars first lent on its contract, as the last step left them: what the next step's reads are measured against. |
| 198 | `public int termLeft` | The months until the bank buys it back at par. |
| 200 | `public double lent` | Its share times the city's dollars first lent on its contract, last month. |
| 202 | `public double owes` | What a dollar first lent owed, last month. |
| 204 | `public double balance` | Its performing balance now: lent x owes; for cards its share of the card book. |
| 206 | `public double inMarket` | Its claim on the home market's pool of loans for sale. |
| 208 | `public double interest` | The interest the buyer has been paid, over the package's life. |
| 210 | `public double principal` | The principal the buyer has been paid, over the package's life. |
| 212 | `public double losses` | The losses the buyer has borne, over the package's life. |
| 214 | `public double servicing` | The servicing the bank has kept, over the package's life. |
| 216 | `public double paid` | What the buyer paid for it, in dollars. |
| 232 | `public int id, month` | The uninsured contract's id and the month it was made in (an id is used again once every contract is repaid, so the month says which). |
| 233 | `public double lambda` |  |
| 254 | `public List<Sold> live` | The packages the bank has sold and still has a claim on, oldest first. |
| 256 | `public int nextId` | The number the next package takes. |
| 258 | `public double[][] lentRing` | The month's new loans of each kind and what was sold of them, a ring of YEAR months at ringAt. |
| 259 | `public int ringAt` |  |
| 261 | `public double[][] cdrRing` | The yearly default rate seen each month, a ring of REFERENCE months of each kind at cdrAt, and how many of them have been seen. |
| 262 | `public int[] cdrCount` |  |
| 263 | `public int cdrAt` |  |
| 265 | `public double[] marketBefore` | The loans the home market held for sale of each home kind (uninsured 0, insured 1), as the last step left them. |
| 267 | `public List<Lax> laxity` | The laxity of every live uninsured contract made since this feature: pruned as the contract is repaid. |
| 269 | `public double[] bookLax` | The balance-weighted laxity of the live uninsured contracts, as the last step struck it (by Kind.ordinal(); only UNINSURED is read). |
| 272 | `public double[] monthLent` | The month's new loans of each kind, what was offered of them, its proceeds and its gain over their balance (cleared by startMonth()). |
| 274 | `public double[][] monthSoldTo` | ...what was sold of them to each buyer, and the last price a buyer paid, per 100 (kind, then buyer). |
| 276 | `public double[] monthInterest` | ...and what each buyer was paid or paid by the packages: the gross interest, the servicing the bank kept of it, the principal, the losses borne, and what it bought for. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 578 | **type** `public final class LoanPackage` | A package of a bank's household loans sold as a pass-through: the buyer is paid the loans' interest less the bank's servicing fee and their principal as it is paid and prepaid, and bears their defaults less what is re... |
| 19 | 1 | `private LoanPackage()` |  |
| 22 | 1 | **type** `public enum Kind` | What the loans are: mortgages the city insures, mortgages it does not, or card balances. |
| 25 | 1 | **type** `public enum Buyer` | Who bought the package: the city's own fund, or a buyer abroad. |
| 69 | 3 | `static double servicing(Kind kind)` | The bank's yearly servicing fee on a package of this kind. |
| 74 | 7 | `static double recovery(Kind kind)` | The share of a defaulted balance the buyer gets back: the city's guarantee makes an insured default a repayment at par. |
| 83 | 7 | `static double spread(Kind kind)` | The yield a buyer asks over the benchmark on a package of this kind. |
| 92 | 1 | **type** `public record Flows(double[] cash, double[] principal)` | A package's monthly cash to the buyer, and the fall in its balance each month (what was repaid, prepaid and defaulted). |
| 94 | 3 | `private static void need(boolean ok, String what, double value)` |  |
| 98 | 3 | `private static void finiteNonNegative(String what, double value)` |  |
| 103 | 5 | `static double smm(double cpr)` | The monthly rate that, compounded for twelve months, is a yearly one (packages.py smm). |
| 114 | 32 | `static Flows cashFlows(double coupon, double servicing, int months, double cpr, double cdr, double recovery, double balance, in...` | The buyer's monthly cash flows on a pool: interest net of servicing, scheduled principal, prepayment, and what defaults recover; the same loop as packages.py cash_flows, in the same order. |
| 148 | 9 | `static double price(double[] cash, double yearly)` | What a buyer asking this yearly yield pays for these monthly cash flows (packages.py price): each discounted by the month's yield. |
| 159 | 8 | `static double averageLifeMonths(double[] principal)` | The months to a package's average dollar of principal (packages.py wal, in months); 0 where none is repaid. |
| 172 | 4 | `static double appetite(double expect, double reference)` | The share of its usual offer the buyers will take: all of it while recent defaults are no more than PAY_LESS over the reference, none from STAY_AWAY over it, and a straight line between (packages.py part 2). |
| 178 | 50 | **type** `public static final class Sold` | The record of one sold package: who bought it, on what terms, and what has passed between since. |
| 219 | 8 | `public Sold copy()` _(in LoanPackage.Sold)_ | A copy of this record, for a caller that changes the copy. |
| 230 | 8 | **type** `public static final class Lax` | The laxity a contract's loans were made at: the share of the kind's loans that had been sold when they were lent. |
| 235 | 1 | `public Lax()` _(in LoanPackage.Lax)_ |  |
| 236 | 1 | `Lax(int id, int month, double lambda)` _(in LoanPackage.Lax)_ |  |
| 245 | 350 | **type** `public static final class Book` | The bank's book of sold packages and what its buyers remember (LP1): the live packages, the months of new loans and of sales that make a kind's laxity, the yearly default rates the buyers price on, what the home marke... |
| 280 | 7 | `public void reset()` _(in LoanPackage.Book)_ | Forgets everything: a new city's. |
| 289 | 12 | `public void redenominate(double scale)` _(in LoanPackage.Book)_ | Scales every sum of money it keeps by a redenomination's factor, as the bank's own are (Bank.redenominate). |
| 303 | 6 | `public void startMonth()` _(in LoanPackage.Book)_ | Clears the month's tallies, at the top of the month. |
| 313 | 5 | `public double soldBalance(Kind kind)` _(in LoanPackage.Book)_ | What the buyers have bought of a kind and the bank no longer holds: the live packages' balances and their claims on the market's pool. |
| 320 | 5 | `public double heldBy(Buyer buyer)` _(in LoanPackage.Book)_ | What a buyer holds, at par: its packages' balances and their claims on the market's pool. |
| 327 | 5 | `public List<Sold> packages()` _(in LoanPackage.Book)_ | The packages the bank still has a claim on, copies, oldest first. |
| 334 | 5 | `public double lambda(Kind kind)` _(in LoanPackage.Book)_ | The share of a kind's new loans that were sold over the last YEAR months (0 where none were made): the laxity the next loans are made at. |
| 341 | 1 | `public double bookLaxity(Kind kind)` _(in LoanPackage.Book)_ | The balance-weighted laxity of the uninsured loans on the books (city dollars first lent times what each owes), as the last step struck it; 0 for the other kinds. |
| 344 | 1 | `public double expect(Kind kind)` _(in LoanPackage.Book)_ | The yearly default rate the buyers expect of a kind: the mean of the last LEARN months seen (fewer while fewer are seen), 0 where none. |
| 347 | 1 | `public double reference(Kind kind)` _(in LoanPackage.Book)_ | The yearly default rate the buyers read as usual: the mean of every month in the ring, up to REFERENCE of them, 0 where none. |
| 350 | 4 | `public double appetite(Kind kind)` _(in LoanPackage.Book)_ | The share of its usual offer the buyers take of a kind: all of an insured one, and of any while LEARN months or fewer have been seen; else by what they expect against their reference. |
| 356 | 1 | `public double lentMonth(Kind kind)` _(in LoanPackage.Book)_ | The month's new loans of a kind: what the households were lent, net of what left them since. |
| 358 | 1 | `public double offered(Kind kind)` _(in LoanPackage.Book)_ | What the bank offered for sale of the month's new loans of a kind: its share, less what it keeps, times the buyers' appetite. |
| 360 | 1 | `public double proceeds(Kind kind)` _(in LoanPackage.Book)_ | What the month's sales of a kind brought in. |
| 362 | 1 | `public double gains(Kind kind)` _(in LoanPackage.Book)_ | What the month's sales of a kind brought in over (or under) the balance they took off the bank's book. |
| 364 | 1 | `public double soldTo(Kind kind, Buyer buyer)` _(in LoanPackage.Book)_ | The balance sold of a kind to a buyer this month. |
| 366 | 1 | `public double lastPrice(Kind kind, Buyer buyer)` _(in LoanPackage.Book)_ | The last price per 100 a buyer paid for a kind this month (0 where it bought none). |
| 368 | 1 | `public double interestPaid(Buyer buyer)` _(in LoanPackage.Book)_ | The loans' gross interest the bank passed to a buyer this month, before its servicing fee. |
| 370 | 1 | `public double servicingKept(Buyer buyer)` _(in LoanPackage.Book)_ | The servicing fee the bank kept of a buyer's interest this month. |
| 372 | 1 | `public double principalPaid(Buyer buyer)` _(in LoanPackage.Book)_ | The principal the bank passed to a buyer this month: scheduled, prepaid, the pool's, and what it bought back at par. |
| 374 | 1 | `public double lossesBorne(Buyer buyer)` _(in LoanPackage.Book)_ | The losses a buyer bore this month. |
| 376 | 1 | `public double boughtBy(Buyer buyer)` _(in LoanPackage.Book)_ | What a buyer paid for the month's packages. |
| 378 | 6 | `private double mean(Kind kind, int months)` _(in LoanPackage.Book)_ |  |
| 386 | 5 | `private void observe(Kind kind, double rate)` _(in LoanPackage.Book)_ | Notes a kind's yearly default rate for the month just ended. |
| 395 | 17 | `public void month(Game g)` _(in LoanPackage.Book)_ | The month's step, after the home market's (Game.startOfMonthUpdate): the pass-through, the pool's, the defaults seen, the new loans sold. |
| 414 | 5 | `private void owed(Sold p, double interest, double servicing, double principal, double losses, double[][] paid)` _(in LoanPackage.Book)_ | What a buyer is owed of a package: tallied on the package and in the buyer's totals (interest, servicing, principal, losses). |
| 421 | 4 | `private static boolean gone(HomeContracts contracts, Sold p)` _(in LoanPackage.Book)_ | Whether a mortgage package's contract is repaid (or its id is another month's, used again once every contract is repaid). |
| 427 | 24 | `private void passThrough(HomeContracts contracts, double[][] cityLent, double[][] paid)` _(in LoanPackage.Book)_ | Step a: each package's month, read off its contract and the city's dollars still lent on it. |
| 453 | 22 | `private void pool(HomeMarket market, double[][] paid)` _(in LoanPackage.Book)_ | Step b: the home market's pool of loans for sale, by home kind: what it settled this month, shared among the claims on it. |
| 480 | 20 | `private void settleUp(Game g, double[][] paid)` _(in LoanPackage.Book)_ | Step c: a package with under a cent on a loan and in the pool, past its term or on a repaid contract, is paid what is left at par and dropped; then the pass-through is booked, by the bank and by each buyer. |
| 502 | 46 | `private void sell(Game g, HomeContracts contracts, double[][] cityLent)` _(in LoanPackage.Book)_ | Step e: the month's new loans of each mortgage kind, offered for sale at the buyers' prices; the laxity they were made at is noted. |
| 550 | 15 | `private double place(Game g, Kind kind, Buyer buyer, HomeContracts.Contract c, double cityLent, double piece, double price, dou...` _(in LoanPackage.Book)_ | Sells a piece of a contract's loans (a balance) to a buyer at a price per 100, books it, and returns the balance sold. |
| 567 | 4 | `private void noteLax(HomeContracts.Contract c, double lambda)` _(in LoanPackage.Book)_ | Notes the laxity an uninsured contract was made at, once. |
| 573 | 6 | `private void pruneLax(HomeContracts contracts)` _(in LoanPackage.Book)_ | Drops the laxity of the contracts that are repaid. |
| 581 | 13 | `private double weighLax(HomeContracts contracts, double[] lentOn)` _(in LoanPackage.Book)_ | The laxity of the live uninsured contracts weighted by what is owed on each (city dollars first lent times what a dollar owes); a contract made before it was noted counts at none. |

