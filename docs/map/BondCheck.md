# BondCheck.java - 2,185 lines · 60 methods · 1 constants · harnesses

`ham/citybuildersim/BondCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Corporate bonds (0.7.12): the bond, how it is sold, when a sector takes it
> over the bank, who loses what in a default, what the bank charges for
> concentration, who buys and sells, and the save.
> 
> WHAT THIS HAS TO PROVE (Jerus, 2026-09-24: "Cheapest, within the bank's
> limit", "No limit, just price it", "Bank notes rank first", "Order book for
> both"):
> 
>   1. THE BOND'S ARITHMETIC: priced at its own coupon it is worth its face;
>      its price falls as the yield rises; the coupons a month are a twelfth
>      of the coupon on the face each holder had, exactly; at maturity every
>      holder is paid its face.
>   2. BOOKBUILDING: the coupon is the lowest yield at which the bids fill the
>      issue; what the bids will not fill at a price no dearer than the loan
>      is a bank loan; and at a loan rate under every bid, all of it is.
>   3. THE CHOICE: a small amount goes to the bank, a large one to a bond,
>      and the crossover comes from the fixed cost, the underwriter's spread,
>      the loan's price and the book's yield alone - printed.
>   4. THE ORDER BOOK in a played month: after the market's step no book is
>      crossed, the sellers who waited are counted, and the audit closes
>      through months of trading. (The book's own rules are OrderBookCheck's.)
>   5. RECOVERIES BY INSTRUMENT (round 2, Jerus: "Real averages by type",
>      in place of round 1's "Bank notes rank first"): a slice takes a
>      loan's loss off the loans and a bond's off the bonds, whatever the
>      mix; the backstop on a sector with nothing left writes both off whole;
>      the loss reaches every holder class; the world's is declared across
>      the border; the allowance, a loan's price and a bond's value read the
>      same pair. And the recoveries against Moody's and S&P's ranges,
>      printed.
>   6. CONCENTRATION: Basel's IRB capital reproduces Basel's published risk
>      weights; a sector's charge rises with its share and falls as the book
>      diversifies; the Euler shares add back to the add-on; the charge is in
>      the loan's price through the capital charge, and the add-on in the
>      bank's requirement, its weight table still footing (BankCheck 13).
>   7. EACH PARTICIPANT on a fixture that causes it: a household bids when the
>      expected return beats the deposit rate, and a household short of money
>      sells into a resting bid - or waits; the bank bids only at or over its
>      loan-equivalent yield, never under its target, and asks to raise
>      capital; a company never bids for its own bonds; the world's purchase
>      is a financial inflow the currency reads and its coupons an income
>      outflow, and it does not bid while its money is running.
>   8. SAVE AND LOAD: bonds, holdings and resting orders round-trip and the
>      reloaded city plays the same month; a save from before 0.7.12 loads
>      with no bonds and plays. Each cell's own bonds round-trip by the
>      cell's name, and a round-1 save - one pool, a claim per cell - loads
>      into the cells by those claims.
>   9. EACH HOUSEHOLD TYPE TRADES (round 2, Jerus: "Each household type
>      trades"): a cell with money past its cushion bids and a cell holding
>      more than its money calls for asks, and they trade with each other -
>      a transfer inside the households that no pool line sees; and a cell
>      short of money sells into a rich cell's resting bid in the waterfall.
>  10. BUY ONLY WHAT IT CAN PAY FOR (round 6, Jerus: "Buy only what it can
>      pay for"; section 5d): a sector under its ceiling places its orders
>      whole; one over it and short of cash buys only what its cash and the
>      credit it can get cover, and does not default on the stock it did not
>      buy; the same sector still defaults on a bill it cannot avoid, and
>      buys nothing that month but the stock its suppliers will wait for,
>      all of it on their credit (0.7.44); the audit closes.
>  11. CAN'T PAY MEANS DEFAULT, IN PLAY (rounds 4 and 5; section 5c): a bank
>      short of capital still covers a healthy sector's short month - the
> ... (25 more lines in the source)

**Uses:** [BusinessDebtManager](BusinessDebtManager.md) (74), [BondMarket](BondMarket.md) (72), [CorporateBond](CorporateBond.md) (63), [Bank](Bank.md) (62), [OrderBook](OrderBook.md) (54), [Game](Game.md) (40), [Household](Household.md) (18), [HouseholdBalance](HouseholdBalance.md) (16), [PayTier](PayTier.md) (16), [Sectors](Sectors.md) (13), [MoneyAudit](MoneyAudit.md) (12), [FamilyStructure](FamilyStructure.md) (10), [Sector](Sector.md) (10), [EconomyManager](EconomyManager.md) (8), [Good](Good.md) (6), [PriceLevel](PriceLevel.md) (5), [Statement](Statement.md) (4), [OutwardInvestment](OutwardInvestment.md) (3), [GameFiles](GameFiles.md) (2), [DebtManager](DebtManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [BondFacesCheck](BondFacesCheck.md) (2), [Founding](Founding.md) (1), [BuildingManager](BuildingManager.md) (1), [LongPlaytest](LongPlaytest.md) (1), [TempDirs](TempDirs.md) (1), [PriceLevelCheck](PriceLevelCheck.md) (1), [BankCheck](BankCheck.md) (1), [Retail](Retail.md) (1), [BusinessLoan](BusinessLoan.md) (1)... and 3 more

**Used by (3):** [GroceryCheck](GroceryCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [SupplierCreditCheck](SupplierCreditCheck.md)

## Sections

| line | section |
|---:|---|
| 244 | 1. THE ARITHMETIC |
| 284 | 2. BOOKBUILDING |
| 370 | 3. THE CHOICE |
| 418 | 7a. A BOND SOLD IN THE MONTH |
| 477 | 1b. THE COUPONS |
| 506 | 4. THE BOOK IN PLAY |
| 539 | 7. THE PARTICIPANTS |
| 772 | 5c. CAN'T PAY MEANS DEFAULT |
| 986 | 5d. BUY ONLY WHAT IT CAN PAY FOR |
| 1209 | 5. RECOVERIES BY INSTRUMENT |
| 1373 | 6. CONCENTRATION |
| 1480 | 8. SAVE AND LOAD |
| 1648 | 9. EACH HOUSEHOLD TYPE TRADES |
| 1766 | 9b. DEFER ONLY THE MONTH'S HOUSEHOLD FOLDS |
| 2052 | 1c. MATURITY |
| 2094 | 9c. THE KNOWN ORDER IN PLAY (AP8) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 144 | `BondCheck.ISSUER` | `Sectors.CONSTRUCTION` | The sector every played fixture's bond is issued by: sound, owing nothing, with plant to borrow against. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 105 | `static int fails` |  |
| 106 | `static PrintStream out` |  |
| 107 | `static PrintStream quiet` |  |
| 108 | `static int closedMonths, brokenMonths` |  |
| 984 | `static String interimSector` | The sector §5c lent an interim loan to, for the save's round trip (§8). |
| 1659 | `final HouseholdBalance hb` |  |
| 1660 | `final BondMarket bm` |  |
| 1661 | `final Household poor, rich` |  |
| 1662 | `final CorporateBond bond` |  |
| 1770 | `Household seller` |  |
| 1771 | `int id` |  |
| 1772 | `double before` |  |
| 1773 | `boolean armed, thrown` |  |
| 1774 | `final RuntimeException failure` |  |
| 1794 | `final RecountBalance hb` |  |
| 1795 | `final BondMarket bm` |  |
| 1796 | `final Household[] cells` |  |
| 1797 | `int month` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 103 | 2083 | **type** `public class BondCheck` | Corporate bonds (0.7.12): the bond, how it is sold, when a sector takes it over the bank, who loses what in a default, what the bank charges for concentration, who buys and sells, and the save. |
| 110 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 116 | 4 | `static boolean fixture(String label, boolean ok)` | A premise the fixture itself set up, asserted: a failure is counted, and the caller stops its section where it could not go on (FS14). |
| 121 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 131 | 5 | `static void cents(String label, double line, double figure)` | An audit line against the figure it declares, within the model's cent. |
| 137 | 5 | `static void quietly(Runnable r)` |  |
| 147 | 32 | `static Game city(Path root, String name, int months)` | A city with households who save, a bank, sectors that owe it and sectors that do not: founded, built, played two years. |
| 181 | 10 | `static MoneyAudit.Result play(Game g)` | One played month, and whether its audit closed. |
| 192 | 3 | `static boolean closes(MoneyAudit.Result r)` |  |
| 197 | 3 | `static double line(MoneyAudit.Result r, String label)` | One line of a month's audit, by its label: what MoneyAudit declared under it, as it recorded it (EP2: Result.figure()), 0 when it declared nothing. |
| 201 | 42 | `public static void main(String[] args) throws Exception` |  |

### 1. THE ARITHMETIC (lines 244-283)

| line | len | member | says |
|---:|---:|---|---|
| 246 | 37 | `static void arithmetic()` |  |

### 2. BOOKBUILDING (lines 284-369)

| line | len | member | says |
|---:|---:|---|---|
| 286 | 83 | `static void bookbuilding(Game g)` |  |

### 3. THE CHOICE (lines 370-417)

| line | len | member | says |
|---:|---:|---|---|
| 372 | 45 | `static void theChoice(Game g)` |  |

### 7a. A BOND SOLD IN THE MONTH (lines 418-476)

| line | len | member | says |
|---:|---:|---|---|
| 420 | 34 | `static CorporateBond issuedInTheMonth(Game g)` |  |
| 464 | 12 | `static void theBankHoldsSome(Game g)` | The bank holds some of every bond, caused. |

### 1b. THE COUPONS (lines 477-505)

| line | len | member | says |
|---:|---:|---|---|
| 479 | 26 | `static void coupons(Game g)` |  |

### 4. THE BOOK IN PLAY (lines 506-538)

| line | len | member | says |
|---:|---:|---|---|
| 508 | 30 | `static void theBookInPlay(Game g)` |  |

### 7. THE PARTICIPANTS (lines 539-771)

| line | len | member | says |
|---:|---:|---|---|
| 541 | 67 | `static void participants(Game g, CorporateBond bond)` |  |
| 613 | 41 | `static void companies(Game g)` | The companies, in a city of their own before anything borrows: the one that owes nothing bids for another's bonds and never its own. |
| 656 | 26 | `static void underItsTarget()` | A market of its own around a bank rebuilding its capital. |
| 684 | 6 | `static void worldRunning()` | The world's rule while its money is running: no bid. |
| 691 | 14 | `static BondMarket.Readings readings(boolean running)` |  |
| 707 | 64 | `static void shortOfMoney(Game g, CorporateBond bond)` | A household cell short of money asks at the price its own borrowing rate makes the buyer's yield: into a bid at or over it, it sells at the bid's price; under every bid, it waits. |

### 5c. CAN'T PAY MEANS DEFAULT (lines 772-985)

| line | len | member | says |
|---:|---:|---|---|
| 781 | 3 | `static boolean standsInPlant(EconomyManager em, String sector)` | Whether a sector's assets stand in plant (land and buildings), which no waterfall sells: the section's three sectors are each short past what the waterfall raises, so each must have something under its assets to stay ... |
| 786 | 8 | `static String heaviestHolder(BusinessDebtManager credit, BondMarket bm, EconomyManager em)` | The company holding the most of the other sectors' bonds, or null if none holds any (5c's Y, and what it is handed). |
| 796 | 9 | `static String widestUnderTheCeiling(BusinessDebtManager credit, String y, EconomyManager em)` | The largest sector, by its assets, that owes under the shortfall desk's ceiling and is not y, the issuer or barred (5c's W). |
| 816 | 166 | `static void cantPayInPlay(Game g)` | 0.7.12 round 4 (Jerus: "Can't pay means default"): a sector whose till the month leaves short first sells what it holds, by the households' waterfall rule - the other sectors' bonds, into the bids resting - then asks ... |

### 5d. BUY ONLY WHAT IT CAN PAY FOR (lines 986-1208)

| line | len | member | says |
|---:|---:|---|---|
| 997 | 190 | `static void buyOnlyWhatItCanPayFor(Path root)` | 0.7.12 round 6 (Jerus: "Buy only what it can pay for"; Kashyap, Lamont & Stein, QJE 109(3), 1994): a sector's orders for stock - the shops' shelves and every fleet - are limited to its cash plus the credit it can get ... |
| 1189 | 13 | `static double[] stockBought(Sector s)` | What a sector bought of its stock in the month just played: {its value, the units it asked for, the units it got}. |
| 1203 | 5 | `static void check0(String label, double actual)` |  |

### 5. RECOVERIES BY INSTRUMENT (lines 1209-1372)

| line | len | member | says |
|---:|---:|---|---|
| 1211 | 83 | `static void seniorityOnTheLender()` |  |
| 1295 | 77 | `static void seniorityInPlay(Game g)` |  |

### 6. CONCENTRATION (lines 1373-1479)

| line | len | member | says |
|---:|---:|---|---|
| 1375 | 94 | `static void concentration(Game g)` |  |
| 1470 | 9 | `static double concentrationAt(Bank b, double a, double b2, double c)` |  |

### 8. SAVE AND LOAD (lines 1480-1647)

| line | len | member | says |
|---:|---:|---|---|
| 1482 | 125 | `static void saveAndLoad(Game g, Path root) throws Exception` |  |
| 1608 | 5 | `static int resting(BondMarket bm)` |  |
| 1614 | 12 | `static boolean sameBonds(BondMarket a, BondMarket b)` |  |
| 1627 | 10 | `static boolean sameBooks(BondMarket a, BondMarket b)` |  |
| 1638 | 9 | `static boolean sameOrders(List<OrderBook.Order> a, List<OrderBook.Order> b)` |  |

### 9. EACH HOUSEHOLD TYPE TRADES (lines 1648-1765)

| line | len | member | says |
|---:|---:|---|---|
| 1658 | 43 | **type** `static final class TwoCells` | Two cells and one bond, on a market of their own: skilled couples with $88k each past their cushion and no bonds, and unskilled couples with nothing saved holding the households' face. |
| 1664 | 36 | `TwoCells(double face, double poorHolds)` _(in BondCheck.TwoCells)_ |  |
| 1702 | 21 | `static void priceTick()` |  |
| 1724 | 41 | `static void eachTypeTrades()` |  |

### 9b. DEFER ONLY THE MONTH'S HOUSEHOLD FOLDS (lines 1766-2051)

| line | len | member | says |
|---:|---:|---|---|
| 1769 | 16 | **type** `static final class RecountBalance extends HouseholdBalance` | A fixture-only failed buyer lookup, inside Settle after the seller has actually changed. |
| 1776 | 8 | `public Household cellByKey(String key)` _(in BondCheck.RecountBalance)_ |  |
| 1793 | 53 | **type** `static final class RecountMarket` | Two sellers precede two buyers on three nonconsecutive ids. |
| 1799 | 39 | `RecountMarket(boolean eager)` _(in BondCheck.RecountMarket)_ |  |
| 1839 | 6 | `void armFailure()` _(in BondCheck.RecountMarket)_ |  |
| 1847 | 5 | `static boolean rawSame(double...values)` |  |
| 1853 | 5 | `static boolean rawArray(double[] a, double[] b)` |  |
| 1859 | 9 | `static boolean rawOrders(List<OrderBook.Order> a, List<OrderBook.Order> b)` |  |
| 1869 | 13 | `static double[] bondAuditFlows(BondMarket b)` |  |
| 1884 | 34 | `static void recountTwins(String label, RecountMarket a, RecountMarket b)` | Compare the actual model reads, without tolerance or recounting either twin for the assertion. |
| 1919 | 39 | `static void eagerOutside(String label, RecountMarket a, RecountMarket b)` |  |
| 1960 | 5 | `static double foldOf(Household c)` | A cell's total bonds, folded here in id order. |
| 1966 | 9 | `static boolean rawFills(List<OrderBook.Fill> a, List<OrderBook.Fill> b)` |  |
| 1987 | 64 | `static void deferredBondRecounts()` | Mutation witnesses: remove finally's recountBonds and the raw aggregates fail; omit the seller's touched identity and the two seller totals fail; omit the buyer's identity and the two buyer totals fail. |

### 1c. MATURITY (lines 2052-2093)

| line | len | member | says |
|---:|---:|---|---|
| 2054 | 5 | `static CorporateBond largestTheFundHoldsNone(BondMarket bm)` |  |
| 2060 | 33 | `static void maturity(Game g)` |  |

### 9c. THE KNOWN ORDER IN PLAY (AP8) (lines 2094-2185)

| line | len | member | says |
|---:|---:|---|---|
| 2097 | 12 | `static String marketBits(Game g)` | The played city's bond market to the bit: every bond's holders and its book, and the households' paper and savings. |
| 2111 | 9 | `static Game reloaded(Game g, int slot, OrderBook.Probe probe)` | A copy of the played city from its scratch slot, every book of its market under `probe`. |
| 2128 | 21 | `static void cellsAsTheTreeHeldThem(Game g)` | 9d (OBK1): the played city's cells hold their bonds in two arrays (BondFaces), not the TreeMap they were in; each cell's walk, its faces and its recounted total are what a TreeMap of the same holdings gives, to the bit. |
| 2150 | 35 | `static void knownOrderInPlay(Game g, OrderBook.Probe inPlay)` |  |

