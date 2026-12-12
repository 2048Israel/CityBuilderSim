# FundLedgerCheck.java - 1,253 lines · 30 methods · 2 constants · harnesses

`ham/citybuildersim/FundLedgerCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Proves the city's fund's cost basis (FundLedger, 0.7.39): average cost, what sales, maturities, write-downs and a rescue realize, income apart, through a split, a reform and a save, and that the ledger and the fund's own counters tell one story over a played run. Not part of the game.
> 
> WHY THIS EXISTS. Until 0.7.39 the fund knew what it was worth and every
> flow in and out of it, but not what any holding had cost: Jerus, "the city
> fund should show pnl and acb and all that". The ledger is hooked where the
> holdings move (Exchange's and BondMarket's settles, a maturity, a
> write-down, a dividend, the rescue) and nowhere else, so a path that moves
> a holding without a hook is exactly what section 6's identity is for. The
> project's spec-fund-0739.md, 3.7.
> 
> What it has to prove, a section each:
> 
>   1. Average cost, on the book (a seller caused on it): 100 bought at 2 and
>      100 at 4 cost 600, 3 a share; 50 sold at 5 take 150 of cost out and
>      realize 100; the average stays 3.
>   2. The books: the rule's buys and the hand's pool into one lot; the
>      rescue takes the fund's market-book bank shares for nothing (their
>      cost a realized loss); a hand sale takes the market lot first and
>      then the rescue lot, each at its own cost, and the rescue lot's cost
>      is TreasuryFund.getRescueCost() after.
>   3. Bonds: a coupon is income, not cost; a default at
>      BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT realizes that share of the
>      cost; a write-down that keeps the whole face realizes nothing; a
>      maturity realizes the face less the cost. A lot written to dust keeps
>      the month it closed in at its issuer's later defaults, with every
>      money figure and no row; bought again, it is written down as any other.
>   4. A split at Exchange.SPLIT_AT: the cost stands and the average a share
>      falls by the factor. A reform: every money figure in the ledger by
>      the reform's scale, share counts not.
>   5. A save: the ledger round-trips exactly; an older save's (none) is
>      seeded at market value, flagged with the month, the rescue lot from
>      the counters - a save with a rescue book, loaded with its ledger taken
>      out, gets its rescue lot at TreasuryFund.getRescueCost() exactly and
>      untagged, the same lot a city that tracked it all along has, and its
>      market lots at market value, tagged.
>   6. The identity over a played run: realized + the change in unrealized =
>      the change in what the shares and bonds are worth + what sales and
>      maturities brought in - what purchases and rescues cost, every month,
>      and the ledger's purchases and proceeds the fund's counters'.
>   7. Since it began, by kind, adds up to the fund's gain.
>   8. The hand (0.7.39): a buy no further than the 10% cap, counting every
>      buy of the fund's on the company, the rule's bid making way for the
>      hand's at the step and between steps - the rule's bid and two orders,
>      every one of them filled, leave the fund at the cap and no further,
>      and the ticket's quote reckons the room the same way; its cash held
>      from the rule; its order a row from the step that posts it to the step
>      that withdraws it, with what lapsed.
> 
> Every city here plays with the owner line off (BO1-S, ShortSellingCheck.lineOff): the fund buys
> the households' shares, and in this harness's town of nine adults, under OwnerHousehold.OWNER_ADULT_SHARE,
> no company lists and no household holds one. The line's own claims are OwnerCheck's.
> 
> THE FIXTURE'S TOWN (FS13, 2026-11-20; PK1): a town whose bank is built at its founding (a Commercial Bank
> in the founding's order, its capital sold as shares, the households first and the world for the rest),
> played FOUNDING_MONTHS and saved. It is a stage of the founding and no more: every premise a section
> needs of it is caused and not read off what the months left - the households' holding of the company the
> sections trade in and of the bank (copy(): FundCheck.handTheHouseholds(), HOUSEHOLD_HOLDING of each), the
> desk's inventory handed away before the sections that play a step on a rule's bid (handCopy()), the seller
> on every book, the split's trigger sized from the wage at the month it is traded.

**Uses:** [FundLedger](FundLedger.md) (72), [Exchange](Exchange.md) (68), [OrderBook](OrderBook.md) (67), [TreasuryFund](TreasuryFund.md) (46), [Equity](Equity.md) (41), [Game](Game.md) (39), [BondMarket](BondMarket.md) (18), [FundView](FundView.md) (16), [Household](Household.md) (8), [FundCheck](FundCheck.md) (5), [CorporateBond](CorporateBond.md) (5), [ShortSellingCheck](ShortSellingCheck.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (2), [GameFiles](GameFiles.md) (2), [Bank](Bank.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (2), [EconomyManager](EconomyManager.md) (1), [Sectors](Sectors.md) (1)

**Used by (2):** [CapitalGainsCheck](CapitalGainsCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md)

## Sections

| line | section |
|---:|---|
| 163 | · the city |
| 239 | 1. average cost |
| 291 | 2. the books |
| 390 | 3. bonds |
| 550 | 3b. a closed lot keeps its month |
| 614 | 4. a split, and a reform |
| 670 | 5. the save |
| 838 | 6 and 7. the identity, and by kind |
| 921 | 8. the hand |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 108 | `FundLedgerCheck.FOUNDING_MONTHS` | `72` | The months the fixture town is played before it is saved: a stage of the founding, never a month picked because the town's path passes at it (PK1). |
| 114 | `FundLedgerCheck.HOUSEHOLD_HOLDING` | `2 * TreasuryFund.OWNERSHIP_LIMIT` | The share of the company the sections trade in, and of the bank, that the base hands the households: twice the fund's cap on a company, so the households can sell the fund the whole of the room under it (section 8's f... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 72 | `static int fails` |  |
| 73 | `static PrintStream out` |  |
| 74 | `static PrintStream quiet` |  |
| 105 | `static GameFiles files` |  |
| 111 | `static Game.BuildResult bankBuilt` | What the founding's order for the bank answered: the fixture fails if it was not a built bank. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 70 | 1184 | **type** `public class FundLedgerCheck` | Proves the city's fund's cost basis (FundLedger, 0.7.39): average cost, what sales, maturities, write-downs and a rescue realize, income apart, through a split, a reform and a save, and that the ledger and the fund's ... |
| 76 | 4 | `static void check(String label, boolean ok)` |  |
| 81 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 91 | 4 | `static void quietly(Runnable r)` |  |
| 96 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 103 | 1 | `static void play(Game g)` |  |
| 122 | 9 | `static Game copy()` | A copy of the fixture city, loaded from its save: every section starts from the same city, and the holding the sections sell from is CAUSED (FS13, 2026-11-20; PK1) and not what the founding's months left: the househol... |
| 137 | 5 | `static Game handCopy()` | A copy whose desk holds nothing, for the sections that play a step on the rule's bid (section 8): a rule's bid at the desk's ask is met by the desk's inventory first, so a bid the section sizes rests only where the de... |
| 144 | 8 | `static Household holder(Game g, int c)` | The household cell holding the most of a company's shares: a seller the fixture can cause on the book (copy() hands the households their holding of the company and the bank). |
| 153 | 5 | `static double filled(List<OrderBook.Fill> fills)` |  |
| 159 | 62 | `public static void main(String[] args)` |  |
| 228 | 10 | `static int heldCompany(Game g)` | THE COMPANY THE SECTIONS TRADE IN (FS13, 2026-11-20; PK1): the listed company, the bank apart, with the largest market cap (Exchange.marketCap()) - the model's own measure of the town's companies and not what the hous... |

### 1. average cost (lines 239-290)

| line | len | member | says |
|---:|---:|---|---|
| 241 | 49 | `static void averageCost()` |  |

### 2. the books (lines 291-389)

| line | len | member | says |
|---:|---:|---|---|
| 293 | 96 | `static void theBooks()` |  |

### 3. bonds (lines 390-549)

| line | len | member | says |
|---:|---:|---|---|
| 392 | 14 | `static BondMarket.Readings readings(int month)` |  |
| 407 | 142 | `static void bonds()` |  |

### 3b. a closed lot keeps its month (lines 550-613)

| line | len | member | says |
|---:|---:|---|---|
| 553 | 3 | `static List<Double> moneyOf(FundLedger.Lot l)` | A lot's money, to be compared to the bit. |
| 562 | 51 | `static void closedKeepsItsMonth()` | A LOT WRITTEN OFF KEEPS THE MONTH IT CLOSED IN (OX2, REV-OX2's third look). |

### 4. a split, and a reform (lines 614-669)

| line | len | member | says |
|---:|---:|---|---|
| 616 | 53 | `static void splitAndReform()` |  |

### 5. the save (lines 670-837)

| line | len | member | says |
|---:|---:|---|---|
| 672 | 58 | `static void theSave()` |  |
| 743 | 94 | `static void olderSaveWithARescueBook()` | AN OLDER SAVE WITH A RESCUE BOOK (0.7.39, after its docs pass): the path a city that resolved its bank before 0.7.39 takes at its first load - Jerus's long city, if it has. |

### 6 and 7. the identity, and by kind (lines 838-920)

| line | len | member | says |
|---:|---:|---|---|
| 840 | 10 | **type** `record Snap(double mv, double acb, double realized, double bought, double sold, double principal, double re...` |  |
| 842 | 7 | `static Snap of(Game g)` _(in FundLedgerCheck.Snap)_ |  |
| 852 | 5 | `static double residual(Snap s0, Snap s)` | The identity's residual between two snapshots: realized + the change in unrealized, less the change in value + proceeds - purchases - rescues. |
| 858 | 62 | `static void theIdentity()` |  |

### 8. the hand (lines 921-1253)

| line | len | member | says |
|---:|---:|---|---|
| 923 | 63 | `static void theHand()` |  |
| 988 | 8 | `static Game fundAtTheCap(int c)` | A city whose fund holds the cap of company c and has a buy of the hand's for it waiting for the next step. |
| 1004 | 13 | `static int companyAtTheCap(int c0)` | The company a fund at the cap is still at the cap of when the step is over: section 8's, or the first other whose step leaves the fund's holding alone, or -1 where none does (FS13). |
| 1019 | 7 | `static double capsOf(Game g)` | The market caps of every company with shares and a fair value, on a city. |
| 1028 | 10 | `static double ruleAloneFor(int c)` | What the rule alone bids for company c at the step, given money for about a hundredth of the market and four orders' worth of 4% of c (theCapCountsEveryBuy()'s twin): its shares resting on c's book. |
| 1050 | 181 | `static void theCapCountsEveryBuy(int c0)` | THE CAP COUNTS EVERY BUY OF THE FUND'S ON THE COMPANY (0.7.39, closed after its docs pass): what it holds, its own bids on the book - the rule's and the hand's - and the hand's buys still waiting, as if every one fill... |
| 1233 | 20 | `static boolean fillTheFundsBids(Game g, int c)` | Every bid of the fund's on a company's book filled, at its price: the others' bids withdrawn, households selling into the fund's. |

