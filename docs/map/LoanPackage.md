# LoanPackage.java - 888 lines · 67 methods · 23 constants · model

`ham/citybuildersim/LoanPackage.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> A package of a bank's household loans sold as a pass-through: the buyer is paid the loans' interest less the
> bank's servicing fee and their principal as it is paid and prepaid, and bears their defaults less what is
> recovered (LP1).
> WHY: until LP1 a loan stayed on the bank's book from its advance to its last payment, so a bank's lending was
> bounded by its own capital and no one else's money ever funded a home (spec-credit-housing.md 2.5). A package
> lets the bank pass a month's loans of one kind to a buyer for a price; the price is packages.py part 1's, a
> bond's: the cash flows discounted at the buyer's yield, which is why a package of loans that default more sells
> for less. This class is the pure half, the price and the buyers' appetite; a sold package is a {@link Sold}.

**Uses:** [HomeContracts](HomeContracts.md) (18), [Game](Game.md) (7), [HouseholdBalance](HouseholdBalance.md) (3), [YieldCurve](YieldCurve.md) (3), [HomeMarket](HomeMarket.md) (2), [Bank](Bank.md) (2), [TreasuryFund](TreasuryFund.md) (2), [MoneyAudit](MoneyAudit.md) (1), [DebtManager](DebtManager.md) (1)

**Used by (17):** [Bank](Bank.md), [BankCheck](BankCheck.md), [BankScreen](BankScreen.md), [DataSave](DataSave.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FundCheck](FundCheck.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [Game](Game.md), [HomeMarket](HomeMarket.md), [Household](Household.md), [HouseholdBalance](HouseholdBalance.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [PackageCheck](PackageCheck.md), [SaveFileCheck](SaveFileCheck.md), [TreasuryFund](TreasuryFund.md)

## Sections

| line | section |
|---:|---|
| 426 | · what it reads |
| 551 | · the month |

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
| 248 | `LoanPackage.Book.YEAR` | `12` | The months of new loans and of sales that a kind's laxity is read over. |
| 253 | `LoanPackage.Book.CENT` | `MoneyAudit.CENT` | What is left of a package that is paid at par and dropped: under a cent of it (the audit's cent: the books are in thousands), of balance and of claim on the market's pool, in founding money: settleUp divides it by the... |
| 255 | `LoanPackage.Book.TINY` | `1e-9` | The least a balance is read as, in founding money, so an empty book does not divide by zero. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 181 | `public int id` | This package's number among the city's sold packages. |
| 182 | `public Kind kind` |  |
| 183 | `public Buyer buyer` |  |
| 185 | `public int contract` | The HomeContracts id of the loans it was made of; -1 for cards. |
| 187 | `public int month` | The month it was lent and sold. |
| 189 | `public double share` | Its share of the contract's dollars first lent; for cards 0. |
| 191 | `public double price` | What the buyer paid, per 100 of balance. |
| 193 | `public double rate` | The coupon when it was sold. |
| 195 | `public double lax` | The laxity it was lent at. |
| 197 | `public double cityLent` | The city's dollars first lent on its contract, as the last step left them: what the next step's reads are measured against. |
| 199 | `public int termLeft` | The months until the bank buys it back at par. |
| 201 | `public double lent` | Its share times the city's dollars first lent on its contract, last month. |
| 203 | `public double owes` | What a dollar first lent owed, last month. |
| 205 | `public double balance` | Its performing balance now: lent x owes; for cards its share of the card book. |
| 207 | `public double inMarket` | Its claim on the home market's pool of loans for sale. |
| 209 | `public double interest` | The interest the buyer has been paid, over the package's life. |
| 211 | `public double principal` | The principal the buyer has been paid, over the package's life. |
| 213 | `public double losses` | The losses the buyer has borne, over the package's life. |
| 215 | `public double servicing` | The servicing the bank has kept, over the package's life. |
| 217 | `public double paid` | What the buyer paid for it, in dollars. |
| 233 | `public int id, month` | The uninsured contract's id and the month it was made in (an id is used again once every contract is repaid, so the month says which). |
| 234 | `public double lambda` |  |
| 258 | `public List<Sold> live` | The packages the bank has sold and still has a claim on, oldest first. |
| 260 | `public int nextId` | The number the next package takes. |
| 262 | `public double[][] lentRing` | The month's new loans of each kind and what was sold of them, a ring of YEAR months at ringAt: the slot there holds the oldest month till the month's sale opens it (LP1). |
| 263 | `public int ringAt` |  |
| 265 | `public double[][] cdrRing` | The yearly default rate seen each month, a ring of REFERENCE months of each kind at cdrAt, and how many of them have been seen. |
| 266 | `public int[] cdrCount` |  |
| 267 | `public int cdrAt` |  |
| 269 | `public double[] marketBefore` | The loans the home market held for sale of each home kind (uninsured 0, insured 1), as the last step left them. |
| 275 | `public double[][] pending` | What a home destroyed between months settled for the pool (LP1), by home kind (uninsured 0, insured 1) and then: the contracts' loans it took in (the part the owners paid off), the interest it collected past the arrea... |
| 277 | `public List<Lax> laxity` | The laxity of every live uninsured contract made since this feature: pruned as the contract is repaid. |
| 279 | `public double[] bookLax` | The balance-weighted laxity of the live uninsured contracts, as the last step struck it (by Kind.ordinal(); only UNINSURED is read). |
| 281 | `public double cardBefore` | The card book the last step left (what the households owed the bank on their cards): this month's interest, repayments and charge-offs are shared out over it. |
| 283 | `public double cardLax` | The laxity of the card book: its balance-weighted laxity, as the last step struck it. |
| 286 | `public double[] monthLent` | The month's new loans of each kind, what was offered of them, its proceeds and its gain over their balance (cleared by startMonth()). |
| 288 | `public double[][] monthSoldTo` | ...what was sold of them to each buyer, and the last price a buyer paid, per 100 (kind, then buyer). |
| 290 | `public double[] monthInterest` | ...and what each buyer was paid or paid by the packages: the gross interest, the servicing the bank kept of it, the principal, the losses borne, and what it bought for. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 871 | **type** `public final class LoanPackage` | A package of a bank's household loans sold as a pass-through: the buyer is paid the loans' interest less the bank's servicing fee and their principal as it is paid and prepaid, and bears their defaults less what is re... |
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
| 114 | 33 | `static Flows cashFlows(double coupon, double servicing, int months, double cpr, double cdr, double recovery, double balance, in...` | The buyer's monthly cash flows on a pool: interest net of servicing, scheduled principal, prepayment, and what defaults recover; the same loop as packages.py cash_flows, in the same order. |
| 149 | 9 | `static double price(double[] cash, double yearly)` | What a buyer asking this yearly yield pays for these monthly cash flows (packages.py price): each discounted by the month's yield. |
| 160 | 8 | `static double averageLifeMonths(double[] principal)` | The months to a package's average dollar of principal (packages.py wal, in months); 0 where none is repaid. |
| 173 | 4 | `static double appetite(double expect, double reference)` | The share of its usual offer the buyers will take: all of it while recent defaults are no more than PAY_LESS over the reference, none from STAY_AWAY over it, and a straight line between (packages.py part 2). |
| 179 | 50 | **type** `public static final class Sold` | The record of one sold package: who bought it, on what terms, and what has passed between since. |
| 220 | 8 | `public Sold copy()` _(in LoanPackage.Sold)_ | A copy of this record, for a caller that changes the copy. |
| 231 | 8 | **type** `public static final class Lax` | The laxity a contract's loans were made at: the share of the kind's loans that had been sold when they were lent. |
| 236 | 1 | `public Lax()` _(in LoanPackage.Lax)_ |  |
| 237 | 1 | `Lax(int id, int month, double lambda)` _(in LoanPackage.Lax)_ |  |
| 246 | 642 | **type** `public static final class Book` | The bank's book of sold packages and what its buyers remember (LP1): the live packages, the months of new loans and of sales that make a kind's laxity, the yearly default rates the buyers price on, what the home marke... |
| 294 | 8 | `public void reset()` _(in LoanPackage.Book)_ | Forgets everything: a new city's. |
| 304 | 14 | `public void redenominate(double scale)` _(in LoanPackage.Book)_ | Scales every sum of money it keeps by a redenomination's factor, as the bank's own are (Bank.redenominate). |
| 320 | 6 | `public void startMonth()` _(in LoanPackage.Book)_ | Clears the month's tallies, at the top of the month. |
| 332 | 15 | `public Book forSave()` _(in LoanPackage.Book)_ | A deep copy of all of it, for the save (LP1; spec-credit-housing.md 2.9): the live packages, the rings and where they stand, the counts, the market's pool as the last step left it and what a home destroyed since settl... |
| 354 | 48 | `public void restore(Book saved)` _(in LoanPackage.Book)_ | Puts a saved book back, replacing this one: null (a save from before LP1) is reset(), an empty book. |
| 403 | 5 | `private static double[][] copy2(double[][] a)` _(in LoanPackage.Book)_ |  |
| 410 | 9 | `private static double[] fit(String what, double[] saved, int n, boolean mayBeNegative)` _(in LoanPackage.Book)_ | A new array of n figures: what a saved one holds as far as it fits (none: zeros), each of it a number, and not below zero unless it may be. |
| 420 | 5 | `private static double[][] fit2(String what, double[][] saved, int rows, int cols, boolean mayBeNegative)` _(in LoanPackage.Book)_ |  |
| 429 | 5 | `public double soldBalance(Kind kind)` _(in LoanPackage.Book)_ | What the buyers have bought of a kind and the bank no longer holds: the live packages' balances and their claims on the market's pool. |
| 436 | 5 | `public double soldBalanceAll()` _(in LoanPackage.Book)_ | What the buyers are still owed in all: the live packages' balances and their claims on the market's pool, of every kind. |
| 446 | 12 | `public double[] soldShares(Kind kind, HomeContracts contracts)` _(in LoanPackage.Book)_ | LP1: the share of each live contract's loans of a home kind that the live packages own, indexed from contracts.first(insured) like HouseholdBalance.lentByContract(): each package's lent over the city's dollars first l... |
| 460 | 5 | `public double heldBy(Buyer buyer)` _(in LoanPackage.Book)_ | What a buyer holds, at par: its packages' balances and their claims on the market's pool. |
| 467 | 5 | `public double heldBy(Buyer buyer, Kind kind)` _(in LoanPackage.Book)_ | LP4: what a buyer holds of one kind, at par: those packages' balances and their claims on the market's pool. |
| 477 | 3 | `public double fundRoom(double fundValue)` _(in LoanPackage.Book)_ | LP4: the room the fund's rule has for insured packages, given the fund's value: FUND_SHARE of it less what the fund holds of every kind (what its hand bought counts against it), never under nothing. |
| 482 | 5 | `public List<Sold> packages()` _(in LoanPackage.Book)_ | The packages the bank still has a claim on, copies, oldest first. |
| 489 | 5 | `public double lambda(Kind kind)` _(in LoanPackage.Book)_ | The share of a kind's new loans that were sold over the last YEAR completed months (0 where none were made): the laxity the next loans are made at. |
| 496 | 3 | `public double bookLaxity(Kind kind)` _(in LoanPackage.Book)_ | The balance-weighted laxity of the uninsured loans on the books (city dollars first lent times what each owes) and of the card book, as the last step struck them; 0 for insured loans. |
| 501 | 1 | `public double expect(Kind kind)` _(in LoanPackage.Book)_ | The yearly default rate the buyers expect of a kind: the mean of the last LEARN months seen (fewer while fewer are seen), 0 where none. |
| 504 | 1 | `public double reference(Kind kind)` _(in LoanPackage.Book)_ | The yearly default rate the buyers read as usual: the mean of every month in the ring, up to REFERENCE of them, 0 where none. |
| 507 | 4 | `public double appetite(Kind kind)` _(in LoanPackage.Book)_ | The share of its usual offer the buyers take of a kind: all of an insured one, and of any while LEARN months or fewer have been seen; else by what they expect against their reference. |
| 513 | 1 | `public double lentMonth(Kind kind)` _(in LoanPackage.Book)_ | The month's new loans of a kind: what the households were lent, net of what left them since. |
| 515 | 1 | `public double offered(Kind kind)` _(in LoanPackage.Book)_ | What the bank offered for sale of the month's new loans of a kind: its share, less what it keeps, times the buyers' appetite. |
| 517 | 1 | `public double proceeds(Kind kind)` _(in LoanPackage.Book)_ | What the month's sales of a kind brought in. |
| 519 | 1 | `public double proceedsAll()` _(in LoanPackage.Book)_ | What the month's sales of every kind brought in. |
| 521 | 1 | `public double gains(Kind kind)` _(in LoanPackage.Book)_ | What the month's sales of a kind brought in over (or under) the balance they took off the bank's book. |
| 523 | 1 | `public double soldTo(Kind kind, Buyer buyer)` _(in LoanPackage.Book)_ | The balance sold of a kind to a buyer this month. |
| 525 | 1 | `public double lastPrice(Kind kind, Buyer buyer)` _(in LoanPackage.Book)_ | The last price per 100 a buyer paid for a kind this month (0 where it bought none). |
| 527 | 1 | `public double interestPaid(Buyer buyer)` _(in LoanPackage.Book)_ | The loans' gross interest the bank passed to a buyer this month, before its servicing fee. |
| 529 | 1 | `public double servicingKept(Buyer buyer)` _(in LoanPackage.Book)_ | The servicing fee the bank kept of a buyer's interest this month. |
| 531 | 1 | `public double principalPaid(Buyer buyer)` _(in LoanPackage.Book)_ | The principal the bank passed to a buyer this month: scheduled, prepaid, the pool's, and what it bought back at par. |
| 533 | 1 | `public double lossesBorne(Buyer buyer)` _(in LoanPackage.Book)_ | The losses a buyer bore this month. |
| 535 | 1 | `public double boughtBy(Buyer buyer)` _(in LoanPackage.Book)_ | What a buyer paid for the month's packages. |
| 537 | 6 | `private double mean(Kind kind, int months)` _(in LoanPackage.Book)_ |  |
| 545 | 5 | `private void observe(Kind kind, double rate)` _(in LoanPackage.Book)_ | Notes a kind's yearly default rate for the month just ended. |
| 554 | 18 | `public void month(Game g)` _(in LoanPackage.Book)_ | The month's step, after the home market's (Game.startOfMonthUpdate): the pass-through, the pool's, the defaults seen, the new loans sold. |
| 574 | 1 | `private void openSlot(int k)` _(in LoanPackage.Book)_ | LP1: opens the month's slot of a kind in the rings, once its lambda is read and before the month's first loan or sale is added to it. |
| 577 | 5 | `private void owed(Sold p, double interest, double servicing, double principal, double losses, double[][] paid)` _(in LoanPackage.Book)_ | What a buyer is owed of a package: tallied on the package and in the buyer's totals (interest, servicing, principal, losses). |
| 584 | 4 | `private static boolean gone(HomeContracts contracts, Sold p)` _(in LoanPackage.Book)_ | Whether a mortgage package's contract is repaid (or its id is another month's, used again once every contract is repaid). |
| 590 | 30 | `private void passThrough(HomeContracts contracts, double[][] cityLent, double[][] paid)` _(in LoanPackage.Book)_ | Step a: each package's month, read off its contract and the city's dollars still lent on it. |
| 628 | 14 | `private void cardPassThrough(HouseholdBalance hb, double[][] paid)` _(in LoanPackage.Book)_ | Step a for the card packages: a package is a share of the card book (its balance over the book the last step left), paid that share of the interest the households were charged and of what they repaid, and bearing that... |
| 647 | 4 | `void destroyed(boolean insured, double intake, double interest, double writtenOff)` _(in LoanPackage.Book)_ | Adds what a home destroyed settled for the pool of a kind (HomeMarket.destroyed(), between months): the contracts' loans its owners paid off, the interest past the arrears' and the loans it wrote off. |
| 659 | 25 | `private void pool(HomeMarket market, double[][] paid)` _(in LoanPackage.Book)_ | Step b: the home market's pool of loans for sale, by home kind: what it settled this month, shared among the claims on it. |
| 689 | 25 | `private void settleUp(Game g, double[][] paid)` _(in LoanPackage.Book)_ | Step c: a package with under a cent on a loan and in the pool, past its term or on a repaid contract, is paid what is left at par and dropped; then the pass-through is booked, by the bank and by each buyer. |
| 716 | 49 | `private void sell(Game g, HomeContracts contracts, double[][] cityLent)` _(in LoanPackage.Book)_ | Step e: the month's new loans of each mortgage kind, offered for sale at the buyers' prices; the laxity they were made at is noted. |
| 772 | 29 | `private void sellCards(Game g, HouseholdBalance hb, YieldCurve city, YieldCurve world, boolean binds)` _(in LoanPackage.Book)_ | The month's new card credit, offered for sale: the same share, retention and buyers' appetite as the uninsured mortgages', at the price of the book's own yield (its interest over the book the last step left, or the ca... |
| 806 | 3 | `private static double bid(double[] cash, double yearly)` _(in LoanPackage.Book)_ | What a buyer pays per 100 at its yield: the price, a negative curve read as no negative yield; nothing (no bid) where its curve is not a figure, as the city's is in a month whose treasury's cash was not one (CapitalFl... |
| 811 | 9 | `private double place(Game g, Kind kind, Buyer buyer, HomeContracts.Contract c, double cityLent, double piece, double price, dou...` _(in LoanPackage.Book)_ | Sells a piece of a contract's loans (a balance) to a buyer at a price per 100, books it, and returns the balance sold. |
| 822 | 8 | `private double placeCards(Game g, Buyer buyer, double piece, double price, double rate, double lax)` _(in LoanPackage.Book)_ | Sells a piece of the card book (a balance) to a buyer at a price per 100: a package of no contract, no share and no loans of its own, which lasts CARD_LIFE months. |
| 832 | 9 | `private double enter(Game g, Sold s)` _(in LoanPackage.Book)_ | Books a package just made up: it is live, the bank's book and the buyer's holdings take it, and the month's tallies note the sale; returns the balance sold. |
| 843 | 4 | `private void noteLax(HomeContracts.Contract c, double lambda)` _(in LoanPackage.Book)_ | Notes the laxity an uninsured contract was made at, once. |
| 849 | 6 | `private void pruneLax(HomeContracts contracts)` _(in LoanPackage.Book)_ | Drops the laxity of the contracts that are repaid. |
| 860 | 12 | `double[] laxTilt(HomeContracts contracts)` _(in LoanPackage.Book)_ | What each live uninsured contract's loans default at, as a multiple of the base rate, from contracts.first(false): 1 + LAX_PD times the laxity it was made at, 0 where none was noted (LP1: each contract's is taken when... |
| 874 | 13 | `double weighLax(HomeContracts contracts, double[] lentOn)` _(in LoanPackage.Book)_ | The laxity of the live uninsured contracts weighted by what is owed on each (city dollars first lent times what a dollar owes); a contract made before it was noted counts at none. |

