# PackageCheck.java - 1,760 lines · 73 methods · 13 constants · harnesses

`ham/citybuildersim/PackageCheck.java` - generated 2026-12-09 by CodeMap; line numbers are as of that run.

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
> 8. the review's mends: a reform divides the fund's package figures once, and its package interest is part of what it earns; a contract
>    freed while it owed is a claim on the pool, not a repayment at par; a home destroyed settles for the pool, so the holders are paid what its owners
>    paid off and share its rows' interest and losses the month after; a loan owed on a destroyed home stays on its contract's side of the bank's
>    book, the buyers' share of it off that side, and weighs at RISK_HOUSEHOLD in the part the bank holds; the laxity reads the twelve completed months;
>    each uninsured contract defaults at the laxity it was made at, whatever is lent after it;
>    saves are SaveFileCheck's.

**Uses:** [LoanPackage](LoanPackage.md) (248), [Household](Household.md) (94), [Game](Game.md) (49), [Bank](Bank.md) (32), [HomeMarket](HomeMarket.md) (29), [HomeContracts](HomeContracts.md) (23), [SaveFileCheck](SaveFileCheck.md) (23), [MoneyAudit](MoneyAudit.md) (18), [HomeMarketCheck](HomeMarketCheck.md) (14), [PayTier](PayTier.md) (9), [HouseholdBalance](HouseholdBalance.md) (8), [ParkingCheck](ParkingCheck.md) (6), [TreasuryFund](TreasuryFund.md) (5), [HomeLoan](HomeLoan.md) (5), [CreditRules](CreditRules.md) (4), [ForeignAccounts](ForeignAccounts.md) (2), [TreasuryJournal](TreasuryJournal.md) (2), [CardCheck](CardCheck.md) (2), [GameFiles](GameFiles.md) (2), [BuildingManager](BuildingManager.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [BankCheck](BankCheck.md) (1), [WorkingHousehold](WorkingHousehold.md) (1), [FundView](FundView.md) (1), [DenominationCheck](DenominationCheck.md) (1), [HousingInventory](HousingInventory.md) (1), [AshbourneMendsCheck](AshbourneMendsCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 579 | 4, 5 (played) and 7: a bank that sells and a bank that keeps |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 131 | `PackageCheck.TIGHT` | `1e-9` | Held a good deal under the audit's cent: a cent of this village's thousands (MoneyAudit.CENT) is more than one of its packages' whole payment, and these sums are exact to rounding. |
| 767 | `PackageCheck.WALK_MONTHS` | `30` | The most months section 5 plays on after the arrears, a walk through the buyers' bands taking about LEARN x (STAY_AWAY - 1) of them. |
| 827 | `PackageCheck.FALL_TO` | `0.9` | The prices of every class of home fall to this share of what they were, as a tenth is the study's rate shock (spec-credit-housing.md 2.5). |
| 830 | `PackageCheck.FALL_MONTHS` | `1` | The months after the price fall that homes are in arrears (the market's arrears, whose defaults are the market's). |
| 833 | `PackageCheck.FALL_SHARE` | `0.1` | The share of every household's homes in arrears in those months: a tenth, a shock the keeping bank rides out (with every home behind for three months its own capital goes, and its lending with it). |
| 836 | `PackageCheck.BEFORE_MONTHS` | `18` | The months played from a settled city (twin()) before the fall, so the lending before it is the mean of some. |
| 839 | `PackageCheck.AFTER_MONTHS` | `12` | The months played after the fall: a year, in which the buyers' expectation of a burst of defaults, a mean over LEARN months, holds. |
| 941 | `PackageCheck.MENDS_FIGURES` | `{ "bought", "interest", "principal", "losses", "this month's bought", "this m...` |  |
| 1069 | `PackageCheck.BEHIND` | `0.02` | LP1: the share of its contract balance a leaver of the arrears fixture is behind on (principal owed beside the contract). |
| 1071 | `PackageCheck.BEHIND_INTEREST_MONTHS` | `1` | LP1: the months of the contracts' interest a leaver of the arrears fixture owes besides, unpaid. |
| 1073 | `PackageCheck.SALE_MONTHS` | `2` | LP1: the months the arrears fixture plays on: the one the leavers come in, and one more. |
| 1075 | `PackageCheck.ROOM` | `0.9` | LP1: the share of its class's quote that what is owed on a home of a leaver of the arrears fixture may be at most, so that what the sale fetches pays all of it. |
| 1465 | `PackageCheck.MONTHS` | `15` | The months section 8's ring is played on: twelve to fill the ring's year, and three to read it after. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `static int fails` |  |
| 149 | `int number` |  |
| 150 | `LoanPackage.Book was, now` |  |
| 152 | `final Map<Integer, Double> pays` | By package id: its contract's level payment per dollar first lent as the month opened, and what a dollar first lent owed when it closed (NaN: no contract). |
| 154 | `final Map<Integer, Double> freedBy` | By package id: what a dollar first lent on its contract owed when free() dropped it in the month while it still owed (LP1), NaN where it was not freed. |
| 155 | `final Map<Integer, LoanPackage.Sold> after` |  |
| 156 | `int dropped, droppedMortgages` |  |
| 158 | `double droppedHeld` | What the packages dropped in the month held (their balance and claim on the pool as it opened). |
| 159 | `double equity1, opening, income, capital` |  |
| 160 | `double gains, servicing, passedInterest, passedLosses` |  |
| 161 | `double fundBought, fundInterest, fundPrincipal, fundLosses, abroadBought, abroadInterest, abroadPrincipal, ...` |  |
| 162 | `double lossInsured, claimsPaid, journal` |  |
| 164 | `double claimPrincipal, claimInterest, homeRepaid, homeInterest` | LP1: what the home market's sales of the month paid the bank (principal, interest: its CLAIM flows), and the bank's own tallies of what it took on home mortgages. |
| 166 | `double homeWritten, cardWritten, provisions` | The month's losses on the household loans (the uninsured mortgages written off and the cards charged off), and the bank's provision line. |
| 168 | `final double[] intake` | The home market's, by home kind (uninsured 0, insured 1): the loans taken in, the defaults among them, the loans written off, and the pool as the month left it. |
| 170 | `final List<LoanPackage.Sold> ended` | The packages paid off and dropped in the month, as they stood when it opened. |
| 171 | `double residual, auditSize` |  |
| 843 | `final List<Month> months` |  |
| 844 | `int fall, seenAtFall` |  |
| 845 | `double retention` |  |
| 847 | `double loans, home, cards, passed, claims, provisions, offered` | The new loans of all three kinds, the losses on the household loans (the mortgages written off, the cards charged off) and what the buyers bore of them, the insured losses (the treasury's), the provision line, and wha... |
| 849 | `int away, awayAfter` | The months the buyers stayed away: loans made, an offer the bank would make (it keeps less than all: a bank that keeps everything would offer none) and none offered; all of them, and after the fall. |
| 851 | `double before, least` | The mean of the months' new lending before the fall, and its least month after it. |
| 852 | `int leastMonth` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 29 | 1732 | **type** `public final class PackageCheck` | Banks selling loans: a package's price, its buyers' appetite and the money it moves (LP1). |
| 31 | 3 | `static void check(String label, boolean pass)` |  |
| 34 | 3 | `static void close(String label, double got, double want, double tolerance)` |  |
| 37 | 3 | `static boolean refused(Runnable call)` |  |
| 42 | 3 | `static LoanPackage.Flows mortgages(double cpr, double cdr, double recovery)` | A five-year mortgage package at part 1's terms: coupon 4.55%, 25-year amortization, 60-month term. |
| 46 | 4 | `static LoanPackage.Flows cards(double cdr)` | A card pool at part 1b's terms: 21%, a 6-month amortization, 24 months. |
| 52 | 52 | `static void prices()` | The study's prices (out/packages.txt, typed): rows by buyer yield, columns CDR 0, 0.3, 1, 3%. |
| 106 | 23 | `static void appetite()` | The buyers' rule: all of an offer while defaults are within PAY_LESS of the reference, none from STAY_AWAY. |
| 134 | 5 | `static double tol(double...sizes)` | How far two sums of money of about these sizes may miss: TIGHT, or a part in a trillion of their size, where that is more; always inside the audit's cent. |
| 141 | 5 | `static HomeContracts.Contract contractOf(HomeContracts contracts, LoanPackage.Sold p)` | A mortgage package's contract as the month finds it, or null (a card package has none; a contract repaid, or another month's under a used-again id, is gone). |
| 148 | 144 | **type** `static final class Month` | One played month, read before and after: the bank's book of packages, its lines, the buyers' and the home market's tallies, the treasury's claims and the audit's residual. |
| 174 | 48 | `Month(Game g, boolean order)` _(in PackageCheck.Month)_ | Plays one month, the fund paid into and ordering packages first when `order` (as the selling city's months do), and reads what it did. |
| 224 | 1 | `boolean noneDropped()` _(in PackageCheck.Month)_ | Whether no package was paid off and dropped in the month (a dropped package's last cash is in the month's tallies and in no record left to read). |
| 232 | 14 | `double[] ended(LoanPackage.Buyer buyer)` _(in PackageCheck.Month)_ | What the card packages that ended in the month were paid (interest - servicing + principal) and bore, as a buyer's: no record of their last month is left. |
| 248 | 4 | `boolean plain(LoanPackage.Sold p)` _(in PackageCheck.Month)_ | A mortgage package that went through the month on its contract alone: still live, its contract still owing, its term not ending in it. |
| 254 | 8 | `double claim(LoanPackage.Sold p)` _(in PackageCheck.Month)_ | The package's claim on the home market's pool as the month's pool step found it: what it had there, and what of its loans left their contract in the month, at what a dollar then owed. |
| 264 | 1 | `double pool(boolean insured)` _(in PackageCheck.Month)_ | The pool of a kind the step shared: the loans for sale it was left, and what came in (with what a home destroyed since had its owners pay off, LP1); and what the month's sales of them settled. |
| 265 | 1 | `double settled(boolean insured)` _(in PackageCheck.Month)_ |  |
| 268 | 7 | `double share(LoanPackage.Sold p)` _(in PackageCheck.Month)_ | The share of the pool of its kind a package's claim is. |
| 277 | 4 | `double poolPrincipal(LoanPackage.Sold p)` _(in PackageCheck.Month)_ | What a plain package was paid in the month out of the pool: its principal, less the scheduled part (its dollars first lent times what a dollar first lent stopped owing). |
| 283 | 8 | `double lossesBorne(LoanPackage.Kind kind)` _(in PackageCheck.Month)_ | The losses all the live packages bore in the month, of a kind or (null) all. |
| 294 | 1 | `static void fallBehind(Game g)` | Every household's homes in arrears, in full: what defaults is the share of them that the market takes (HomeMarket.DEFAULT_RATE). |
| 297 | 5 | `static void fallBehind(Game g, double share)` | ...or this share of them. |
| 304 | 6 | `static void crash(Game g, double to)` | The prices of every class of home fall to this share of what they were. |
| 312 | 85 | `static void passThrough(List<Month> months, Game g)` | Section 2: what the buyers are paid is what the loans pay. |
| 399 | 15 | `static List<Month> afterAFall(Game g)` | Section 3: a fall in the homes' prices with every household behind, until an insured loan has been sold short with packages holding a claim, and an uninsured one has. |
| 416 | 6 | `static boolean insuredShort(Month m)` | An insured loan was sold short in the month, the packages' loans among the pool's, and no mortgage package was paid off and dropped (a pool claim of one would be out of the records). |
| 424 | 3 | `static boolean uninsuredShort(Month m)` | An uninsured loan was written off in the month, and its packages bore a share. |
| 428 | 61 | `static void shortSales(List<Month> months)` |  |
| 491 | 87 | `static void money(List<Month> months, List<Month> fall, Game unit)` | Section 6: a sale, the month's four lines, the buyers' purchases and the audit. |

### 4, 5 (played) and 7: a bank that sells and a bank that keeps (lines 579-1760)

| line | len | member | says |
|---:|---:|---|---|
| 587 | 1 | `static Game twin(String label, double retention)` | A played city whose bank keeps this share of each loan it sells (the dial's own, or 1: it keeps every loan, sells none, and its lambda stays 0): SaveFileCheck.sellingCity's recipe (the owners' village with its househo... |
| 595 | 14 | `static Game twin(String label, double retention, boolean settle)` | ...and, where `settle`, with the months played on from the village, before the households buy, until the cities differ by the dial alone: the founding's months (the builder plays eighteen before it hands the city over... |
| 611 | 4 | `static boolean soldBefore(Game g, int month)` | Whether a live uninsured or card package was sold in or before this month. |
| 617 | 1 | `static int seen(Game g)` | How many months of default rates the bank's buyers have seen (the same of every kind). |
| 625 | 33 | `static double[] intakeRates(Game g)` | What the home market struck the defaults of the homes in arrears at: every home in arrears in full (fallBehind), then one intake of defaults, and the share of its arrears that defaulted, of each position that lost any... |
| 660 | 90 | `static void laxity(Game selling, Game keeping)` | Section 4: a bank that sells loans makes worse ones and approves more of them; one that keeps all of its loans does neither. |
| 752 | 3 | `static void fallBehindCards(Game g)` | Every household's card balance late in full, as fallBehind() puts its homes in arrears: the month's charge-offs are the late stock's share of the card book. |
| 757 | 3 | `static boolean staysAway(LoanPackage.Book b, LoanPackage.Kind kind)` | The buyers' expected rate of a kind is past STAY_AWAY x their reference (read as at least REFERENCE_FLOOR). |
| 762 | 3 | `static boolean paysLess(LoanPackage.Book b, LoanPackage.Kind kind)` | ...and past PAY_LESS x it but not STAY_AWAY x it. |
| 770 | 4 | `static String view(LoanPackage.Book b, LoanPackage.Kind kind)` | One month of a kind as the buyers saw it: what they expected over their reference, their appetite, the loans made and what was offered of them. |
| 776 | 49 | `static void appetitePlayed()` | Section 5, played: a city that sells, played past LEARN months of defaults seen, then every household behind on its home and its card, and the months after. |
| 842 | 32 | **type** `static final class Run` | One bank's months through section 7: the months played, the first after the fall at `fall`, and what they sum to. |
| 854 | 3 | `static double lending(Month m)` _(in PackageCheck.Run)_ |  |
| 858 | 1 | `double losses()` _(in PackageCheck.Run)_ |  |
| 859 | 1 | `double bankShare()` _(in PackageCheck.Run)_ |  |
| 861 | 12 | `void sum()` _(in PackageCheck.Run)_ |  |
| 880 | 15 | `static Run run(String label, double retention)` | A settled city (twin()) played through the crunch: BEFORE_MONTHS months, then the prices fall to FALL_TO and FALL_SHARE of every household's homes are in arrears for FALL_MONTHS, and AFTER_MONTHS in all after the fall. |
| 897 | 38 | `static void crunch()` | Section 7: a bank that keeps everything and one that sells, through the same fall, against the study's table. |
| 937 | 4 | `static double[] packageFigures(TreasuryFund f)` | The fund's package figures, in the order of MENDS_FIGURES: the life's four sums, the month's four, and the player's order. |
| 947 | 47 | `static void mends()` | 8. |
| 1001 | 66 | `static void freedContract()` | 8. |
| 1078 | 9 | `static LoanPackage.Sold oldestUninsured(Game g)` | The oldest uninsured package whose contract still owes and has payments left (freedContract()'s pick), or null. |
| 1094 | 32 | `static double[] leave(Game g, int id, boolean behind)` | The arrears fixture's leavers: the uninsured positions of the cell with the most households owing on contract `id` that carry a loan on it leave their cell, their homes captured as a leaver's are. |
| 1128 | 5 | `static double[] standingLate(Game g)` | What the home market's cohorts carry of arrears, all kinds: the late loan, the rate weight it bears and the interest owed on it first (LP1). |
| 1135 | 3 | `static boolean sells(HomeMarket hm, Household.HomeKey key, Household.HomePosition pos)` | Whether a position's homes would sell for what is owed on them with room to spare: its contracts' balance a home is under ROOM of its class's quote. |
| 1140 | 4 | `static LoanPackage.Sold byId(LoanPackage.Book book, int id)` | A live package of a saved book by its id, or null. |
| 1152 | 61 | `static void arrearsRecovery()` | 8. |
| 1215 | 10 | `static double contractPart(Game g, int recipe, boolean insured, double x)` | The contracts' loans (balance less late principal) of the households' uninsured or insured positions of a recipe, that a share x of its homes lost would take: what their owners pay off if they pay all. |
| 1235 | 115 | `static void destroyedHome()` | 8. |
| 1352 | 11 | `static double[] homeLoans(Game g)` | The households' loans by their contract's kind, lost homes' debts with them, read off the positions: insured 0, uninsured 1, and the part of each owed on homes that are gone, insured 2, uninsured 3. |
| 1369 | 30 | `static double homeBook(Game g, String when)` | The bank's home mortgage book as the refresh strikes it, read against the positions and the pool (LP1, P1-4): each kind is its contracts' loans (the households', owed on destroyed homes with them, and the pool's) less... |
| 1407 | 56 | `static void destroyedInsured()` | 8. |
| 1473 | 44 | `static void twelveMonths()` | 8. |
| 1519 | 1 | **type** `record Pick(String cell, Household.HomeKey key, int prudent, int lax)` | An uninsured position behind that carries loans on two live contracts: its cell, its key, and the ids of the two, the older first. |
| 1522 | 6 | `static Household.HomePosition exact(Household.HomePosition p)` | A position as it stands, every field and its list of loans exactly (copy() strikes the list in a unit of one). |
| 1530 | 4 | `static boolean sameBits(Household.HomePosition x, Household.HomePosition y)` | Whether two positions are the same to the bit: every field and every loan on every contract. |
| 1535 | 4 | `static Household cellOf(Game g, String key)` |  |
| 1541 | 18 | `static Pick twoContracts(Game g)` | The uninsured position (not on a home lost) with the most homes behind, by households, of those that carry loans on two live contracts; null where none. |
| 1561 | 5 | `static void strikeLax(Game g)` | The book's uninsured laxity struck again, as the month strikes it (Book.sell()), once a fixture has changed the contracts' laxity or loans. |
| 1568 | 8 | `static void noteTwo(Game g, Pick pick)` | Notes the laxity of the uninsured contracts as the fixture has it: the pick's older contract at 0 (prudent), its newer at 1 (lax), no other; struck again. |
| 1581 | 19 | `static int addPrudent(Game g, Pick pick)` | Prudent loans made after the pick's: a new uninsured contract noted at laxity 0, and loans on it, as large in dollars as the city's uninsured loans, to the first other cell's uninsured position that holds homes; the b... |
| 1602 | 4 | **type** `record Taken(Household.HomePosition before, Household.HomePosition after, double prudent, double lax)` | One intake of defaults on a pick, as the month takes them: its position before (exactly) and after, and the share of its loans on each of the two contracts that went. |
| 1604 | 1 | `double behindShare()` _(in PackageCheck.Taken)_ | The share of its homes that were behind. |
| 1607 | 10 | `static Taken takeOnce(Game g, Pick pick)` |  |
| 1619 | 5 | `static double[] spread(double[] tilt)` | What the check of the old path reads: the lowest and highest of the tilts. |
| 1633 | 71 | `static void laxByContract()` | 8. |
| 1710 | 24 | `static int[] againstTakeDefault(Game c, double uninsuredRate)` | Every home in arrears in half, then one intake of defaults, and every position against the same position with takeDefault() taken on it at DEFAULT_RATE (an insured one's) or `uninsuredRate`, as the intake's rates leav... |
| 1735 | 25 | `public static void main(String[] args)` |  |

