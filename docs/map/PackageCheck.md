# PackageCheck.java - 922 lines · 46 methods · 7 constants · harnesses

`ham/citybuildersim/PackageCheck.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> Banks selling loans: a package's price, its buyers' appetite and the money it moves (LP1).
> WHY: until LP1 a loan stayed on the bank's book from its advance to its last payment; a package sells a month's
> loans to a buyer for a price (spec-credit-housing.md 2.5), and the price, the appetite and every dollar that
> moves with a sale must be the study's and must close.
> What this has to prove:
> 1. part 1's prices to the cent (packages.py, out/packages.txt);
> 2. a pass-through's cash sums to its loans';
> 3. insured losses land on the treasury;
> 4. laxity raises defaults by LAX_PD x lambda;
> 5. buyers stop past half over their reference;
> 6. the money: a sale, the servicing, the buyers' cash and the losses each on one line, the audit closed, the
>    bank's book and capital the same across a sale but for what it books;
> 7. the crunch, against the study's table (a bank that sells and one that keeps everything, through a price fall);
>    saves are SaveFileCheck's.

**Uses:** [LoanPackage](LoanPackage.md) (187), [Game](Game.md) (24), [Bank](Bank.md) (23), [Household](Household.md) (11), [HomeMarket](HomeMarket.md) (10), [PayTier](PayTier.md) (9), [SaveFileCheck](SaveFileCheck.md) (8), [MoneyAudit](MoneyAudit.md) (7), [HomeContracts](HomeContracts.md) (6), [ParkingCheck](ParkingCheck.md) (6), [HomeMarketCheck](HomeMarketCheck.md) (6), [HomeLoan](HomeLoan.md) (5), [CreditRules](CreditRules.md) (4), [TreasuryFund](TreasuryFund.md) (2), [ForeignAccounts](ForeignAccounts.md) (2), [TreasuryJournal](TreasuryJournal.md) (2), [CardCheck](CardCheck.md) (2), [BankCheck](BankCheck.md) (1), [HouseholdBalance](HouseholdBalance.md) (1), [WorkingHousehold](WorkingHousehold.md) (1)

## Sections

| line | section |
|---:|---|
| 565 | 4, 5 (played) and 7: a bank that sells and a bank that keeps |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 126 | `PackageCheck.TIGHT` | `1e-9` | Held a good deal under the audit's cent: a cent of this village's thousands (MoneyAudit.CENT) is more than one of its packages' whole payment, and these sums are exact to rounding. |
| 735 | `PackageCheck.WALK_MONTHS` | `30` | The most months section 5 plays on after the arrears, a walk through the buyers' bands taking about LEARN x (STAY_AWAY - 1) of them. |
| 795 | `PackageCheck.FALL_TO` | `0.9` | The prices of every class of home fall to this share of what they were, as a tenth is the study's rate shock (spec-credit-housing.md 2.5). |
| 798 | `PackageCheck.FALL_MONTHS` | `1` | The months after the price fall that homes are in arrears (the market's arrears, whose defaults are the market's). |
| 801 | `PackageCheck.FALL_SHARE` | `0.1` | The share of every household's homes in arrears in those months: a tenth, a shock the keeping bank rides out (with every home behind for three months its own capital goes, and its lending with it). |
| 804 | `PackageCheck.BEFORE_MONTHS` | `18` | The months played from a settled city (twin()) before the fall, so the lending before it is the mean of some. |
| 807 | `PackageCheck.AFTER_MONTHS` | `12` | The months played after the fall: a year, in which the buyers' expectation of a burst of defaults, a mean over LEARN months, holds. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 25 | `static int fails` |  |
| 144 | `int number` |  |
| 145 | `LoanPackage.Book was, now` |  |
| 147 | `final Map<Integer, Double> pays` | By package id: its contract's level payment per dollar first lent as the month opened, and what a dollar first lent owed when it closed (NaN: no contract). |
| 148 | `final Map<Integer, LoanPackage.Sold> after` |  |
| 149 | `int dropped, droppedMortgages` |  |
| 151 | `double droppedHeld` | What the packages dropped in the month held (their balance and claim on the pool as it opened). |
| 152 | `double equity1, opening, income, capital` |  |
| 153 | `double gains, servicing, passedInterest, passedLosses` |  |
| 154 | `double fundBought, fundInterest, fundPrincipal, fundLosses, abroadBought, abroadInterest, abroadPrincipal, ...` |  |
| 155 | `double lossInsured, claimsPaid, journal` |  |
| 157 | `double homeWritten, cardWritten, provisions` | The month's losses on the household loans (the uninsured mortgages written off and the cards charged off), and the bank's provision line. |
| 159 | `final double[] intake` | The home market's, by home kind (uninsured 0, insured 1): the loans taken in, the defaults among them, the loans written off, and the pool as the month left it. |
| 161 | `final List<LoanPackage.Sold> ended` | The packages paid off and dropped in the month, as they stood when it opened. |
| 162 | `double residual, auditSize` |  |
| 811 | `final List<Month> months` |  |
| 812 | `int fall, seenAtFall` |  |
| 813 | `double retention` |  |
| 815 | `double loans, home, cards, passed, claims, provisions, offered` | The new loans of all three kinds, the losses on the household loans (the mortgages written off, the cards charged off) and what the buyers bore of them, the insured losses (the treasury's), the provision line, and wha... |
| 817 | `int away, awayAfter` | The months the buyers stayed away: loans made, an offer the bank would make (it keeps less than all: a bank that keeps everything would offer none) and none offered; all of them, and after the fall. |
| 819 | `double before, least` | The mean of the months' new lending before the fall, and its least month after it. |
| 820 | `int leastMonth` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 24 | 899 | **type** `public final class PackageCheck` | Banks selling loans: a package's price, its buyers' appetite and the money it moves (LP1). |
| 26 | 3 | `static void check(String label, boolean pass)` |  |
| 29 | 3 | `static void close(String label, double got, double want, double tolerance)` |  |
| 32 | 3 | `static boolean refused(Runnable call)` |  |
| 37 | 3 | `static LoanPackage.Flows mortgages(double cpr, double cdr, double recovery)` | A five-year mortgage package at part 1's terms: coupon 4.55%, 25-year amortization, 60-month term. |
| 41 | 4 | `static LoanPackage.Flows cards(double cdr)` | A card pool at part 1b's terms: 21%, a 6-month amortization, 24 months. |
| 47 | 52 | `static void prices()` | The study's prices (out/packages.txt, typed): rows by buyer yield, columns CDR 0, 0.3, 1, 3%. |
| 101 | 23 | `static void appetite()` | The buyers' rule: all of an offer while defaults are within PAY_LESS of the reference, none from STAY_AWAY. |
| 129 | 5 | `static double tol(double...sizes)` | How far two sums of money of about these sizes may miss: TIGHT, or a part in a trillion of their size, where that is more; always inside the audit's cent. |
| 136 | 5 | `static HomeContracts.Contract contractOf(HomeContracts contracts, LoanPackage.Sold p)` | A mortgage package's contract as the month finds it, or null (a card package has none; a contract repaid, or another month's under a used-again id, is gone). |
| 143 | 135 | **type** `static final class Month` | One played month, read before and after: the bank's book of packages, its lines, the buyers' and the home market's tallies, the treasury's claims and the audit's residual. |
| 165 | 45 | `Month(Game g, boolean order)` _(in PackageCheck.Month)_ | Plays one month, the fund paid into and ordering packages first when `order` (as the selling city's months do), and reads what it did. |
| 212 | 1 | `boolean noneDropped()` _(in PackageCheck.Month)_ | Whether no package was paid off and dropped in the month (a dropped package's last cash is in the month's tallies and in no record left to read). |
| 220 | 14 | `double[] ended(LoanPackage.Buyer buyer)` _(in PackageCheck.Month)_ | What the card packages that ended in the month were paid (interest - servicing + principal) and bore, as a buyer's: no record of their last month is left. |
| 236 | 4 | `boolean plain(LoanPackage.Sold p)` _(in PackageCheck.Month)_ | A mortgage package that went through the month on its contract alone: still live, its contract still owing, its term not ending in it. |
| 242 | 6 | `double claim(LoanPackage.Sold p)` _(in PackageCheck.Month)_ | The package's claim on the home market's pool as the month's pool step found it: what it had there, and what of its loans left their contract in the month, at what a dollar then owed. |
| 250 | 1 | `double pool(boolean insured)` _(in PackageCheck.Month)_ | The pool of a kind the step shared: the loans for sale it was left, and what came in; and what the month's sales of them settled. |
| 251 | 1 | `double settled(boolean insured)` _(in PackageCheck.Month)_ |  |
| 254 | 7 | `double share(LoanPackage.Sold p)` _(in PackageCheck.Month)_ | The share of the pool of its kind a package's claim is. |
| 263 | 4 | `double poolPrincipal(LoanPackage.Sold p)` _(in PackageCheck.Month)_ | What a plain package was paid in the month out of the pool: its principal, less the scheduled part (its dollars first lent times what a dollar first lent stopped owing). |
| 269 | 8 | `double lossesBorne(LoanPackage.Kind kind)` _(in PackageCheck.Month)_ | The losses all the live packages bore in the month, of a kind or (null) all. |
| 280 | 1 | `static void fallBehind(Game g)` | Every household's homes in arrears, in full: what defaults is the share of them that the market takes (HomeMarket.DEFAULT_RATE). |
| 283 | 5 | `static void fallBehind(Game g, double share)` | ...or this share of them. |
| 290 | 6 | `static void crash(Game g, double to)` | The prices of every class of home fall to this share of what they were. |
| 298 | 85 | `static void passThrough(List<Month> months, Game g)` | Section 2: what the buyers are paid is what the loans pay. |
| 385 | 15 | `static List<Month> afterAFall(Game g)` | Section 3: a fall in the homes' prices with every household behind, until an insured loan has been sold short with packages holding a claim, and an uninsured one has. |
| 402 | 6 | `static boolean insuredShort(Month m)` | An insured loan was sold short in the month, the packages' loans among the pool's, and no mortgage package was paid off and dropped (a pool claim of one would be out of the records). |
| 410 | 3 | `static boolean uninsuredShort(Month m)` | An uninsured loan was written off in the month, and its packages bore a share. |
| 414 | 61 | `static void shortSales(List<Month> months)` |  |
| 477 | 87 | `static void money(List<Month> months, List<Month> fall, Game unit)` | Section 6: a sale, the month's four lines, the buyers' purchases and the audit. |

### 4, 5 (played) and 7: a bank that sells and a bank that keeps (lines 565-922)

| line | len | member | says |
|---:|---:|---|---|
| 573 | 1 | `static Game twin(String label, double retention)` | A played city whose bank keeps this share of each loan it sells (the dial's own, or 1: it keeps every loan, sells none, and its lambda stays 0): SaveFileCheck.sellingCity's recipe (the owners' village with its househo... |
| 581 | 14 | `static Game twin(String label, double retention, boolean settle)` | ...and, where `settle`, with the months played on from the village, before the households buy, until the cities differ by the dial alone: the founding's months (the builder plays eighteen before it hands the city over... |
| 597 | 4 | `static boolean soldBefore(Game g, int month)` | Whether a live uninsured or card package was sold in or before this month. |
| 603 | 1 | `static int seen(Game g)` | How many months of default rates the bank's buyers have seen (the same of every kind). |
| 610 | 19 | `static double[] intakeRates(Game g)` | What the home market struck the defaults of the homes in arrears at: every home in arrears in full (fallBehind), then one intake of defaults, and the share of its arrears that defaulted, of each position that lost any... |
| 631 | 87 | `static void laxity(Game selling, Game keeping)` | Section 4: a bank that sells loans makes worse ones and approves more of them; one that keeps all of its loans does neither. |
| 720 | 3 | `static void fallBehindCards(Game g)` | Every household's card balance late in full, as fallBehind() puts its homes in arrears: the month's charge-offs are the late stock's share of the card book. |
| 725 | 3 | `static boolean staysAway(LoanPackage.Book b, LoanPackage.Kind kind)` | The buyers' expected rate of a kind is past STAY_AWAY x their reference (read as at least REFERENCE_FLOOR). |
| 730 | 3 | `static boolean paysLess(LoanPackage.Book b, LoanPackage.Kind kind)` | ...and past PAY_LESS x it but not STAY_AWAY x it. |
| 738 | 4 | `static String view(LoanPackage.Book b, LoanPackage.Kind kind)` | One month of a kind as the buyers saw it: what they expected over their reference, their appetite, the loans made and what was offered of them. |
| 744 | 49 | `static void appetitePlayed()` | Section 5, played: a city that sells, played past LEARN months of defaults seen, then every household behind on its home and its card, and the months after. |
| 810 | 32 | **type** `static final class Run` | One bank's months through section 7: the months played, the first after the fall at `fall`, and what they sum to. |
| 822 | 3 | `static double lending(Month m)` _(in PackageCheck.Run)_ |  |
| 826 | 1 | `double losses()` _(in PackageCheck.Run)_ |  |
| 827 | 1 | `double bankShare()` _(in PackageCheck.Run)_ |  |
| 829 | 12 | `void sum()` _(in PackageCheck.Run)_ |  |
| 848 | 15 | `static Run run(String label, double retention)` | A settled city (twin()) played through the crunch: BEFORE_MONTHS months, then the prices fall to FALL_TO and FALL_SHARE of every household's homes are in arrears for FALL_MONTHS, and AFTER_MONTHS in all after the fall. |
| 865 | 38 | `static void crunch()` | Section 7: a bank that keeps everything and one that sells, through the same fall, against the study's table. |
| 904 | 18 | `public static void main(String[] args)` |  |

