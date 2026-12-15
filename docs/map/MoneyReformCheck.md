# MoneyReformCheck.java - 1,516 lines · 33 methods · 2 constants · harnesses

`ham/citybuildersim/MoneyReformCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and
> how often it fires on the real world, without a city. The city's half, that
> the automatic reform is a change of units and nothing else, is
> LongPlaytest's twins across the real date (REV-CUR1 2).
> 
> WHY THIS EXISTS. Jerus, 2026-12-13: "every 150 years or something, if one
> keeps it enabled in settings, all the currencies including yours adjust".
> What this has to prove:
>   1. the shared dates fall every 150 years from the founding's month 1,
>      January 2050 for the 1900 city, and nowhere else;
>   2. a money drops the whole powers of ten in its prices against the
>      founding, at DATE_AT and past it at a date, at EARLY_AT between them;
>      under them it keeps its unit, and nothing is ever multiplied up;
>   3. off, nothing happens;
>   4. a figure shown and a figure typed are the same value: every pair of a
>      rate and an amount reads the same in the city's money after a reform;
>   5. on the real world (Historical, and Random's seeds), counted: how many
>      moneys each date reforms and which reform early, and after a date
>      every money stands under DATE_AT times its founding;
>   6. the save carries the switch and the zeros;
>   7. a page says today's units: the vault's page after the dollar's reform
>      shows the model's US$ over the unit and the city's money untouched,
>      while the model's own figures do not move.
>   8. after the review (REV-CUR1 15, 4 and 11, 3): the year book's foreign
>      series in today's units, the playtest's floors in founding money, and
>      a rate in the history kept to its figures at any size, never nought.
>   9. the reform's own sites after the second review (REV-CUR1 delta 2), each on a line of its
>      own: the treasury's advances, the smallest issue's floor, a burial's saving, the shed's points
>      and a loan abroad written in today's dollars.
>  10. the playtest's own founding-money sites, each through its function on a city reformed by a
>      thousand: the rate's floor both ways, the borrowing floor, the defaults' floor, the audit cent.
>  11. the third review (REV-CUR1 delta 3): in section 9's city, a sector's subsidy, the repairs share and the
>      auctions' faces scale; an action drawn before the reform is refused with one notice (Game.inMoneyOf());
>      and the twins' window flags a parting in every month the playtest holds, the year's last too.
>  12. another nation's money dropping alone leaves the money's epoch, so nothing typed is refused; the yen's raises it.
>  13. every money-moving call a screen makes takes its sum as a draft (REV-CUR1 delta 4): one drawn before a reform moves
>      nothing - the fund, the vault, Borrow, the funding quote and its pair, a buyback - and the inbox says why.
>      Borrow's issue refuses a draft that is not its ask's sum, or one cleared to nothing (REV-CUR1 delta 5, 7).
>  14. the bank's offer (Issue and accept on the bond, on the bill, Accept with the cash), the overdraft and Call it take the
>      money of their press (REV-CUR1 delta 6, B): each pressed before a reform moves nothing, and says why; each pressed now runs.
>  15. the gate (REV-CUR1 delta 7 to 9): every call from outside the money classes (the city, Borrow, the funding quote, the bank, the
>      exchange, the order book, the fund, an investor) into them pinned by its target, read off the class files: a door marked Gated,
>      a read with why, or a bare form with why and the classes that call it; any other is red. Each door refuses a gesture, a draft
>      or a quote a reform has gone from, and counts no gate passed; a funding quote for nothing too; no read moves the money's print.

**Uses:** [MoneyReform](MoneyReform.md) (53), [GapFunding](GapFunding.md) (28), [Game](Game.md) (27), [LongPlaytest](LongPlaytest.md) (24), [Nations](Nations.md) (19), [Borrowing](Borrowing.md) (17), [MoneyDraft](MoneyDraft.md) (14), [Auction](Auction.md) (13), [CityCalendar](CityCalendar.md) (8), [GameFiles](GameFiles.md) (8), [HistorySave](HistorySave.md) (7), [Inbox](Inbox.md) (7), [VaultView](VaultView.md) (5), [YearBook](YearBook.md) (5), [MoneyAudit](MoneyAudit.md) (5), [PriceLevel](PriceLevel.md) (5), [WorldData](WorldData.md) (4), [DebtManager](DebtManager.md) (3), [Bank](Bank.md) (3), [ForeignAccounts](ForeignAccounts.md) (2), [MoneyBench](MoneyBench.md) (2), [BorrowCheck](BorrowCheck.md) (2), [Debt](Debt.md) (2), [Buyback](Buyback.md) (2), [Exchange](Exchange.md) (2), [TreasuryFund](TreasuryFund.md) (2), [Investor](Investor.md) (2), [WorldMoneys](WorldMoneys.md) (2), [AuctionTally](AuctionTally.md) (1), [BondMarket](BondMarket.md) (1)... and 5 more

**Used by (1):** [BorrowScreenCheck](BorrowScreenCheck.md)

## Sections

| line | section |
|---:|---|
| 76 | · · 1. the dates |
| 94 | · · 2. the count |
| 135 | · · 3. off |
| 143 | · · 4. shown and typed |
| 162 | · · 5. the real world |
| 165 | · · 6. the save |
| 179 | · · 7. a page says today's units |
| 592 | · 15. the gate is the guarantee: every call into the money classes from outside them is pinned (REV-CUR1 delta 7 to 9, ... |
| 1069 | · 15's list: every call from outside the money classes into them, by its target (REV-CUR1 delta 9, 2026-12-15) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 599 | `MoneyReformCheck.OWNERS` | `List.of(Game.class, Borrowing.class, GapFunding.class, Bank.class, Exchange.c...` | The money classes, and their nested ones: the city, Borrow's and the funding quote's issues, the bank, the exchange, the order book, the fund, an investor. |
| 1074 | `MoneyReformCheck.EDGES` | `""" = door: a door(Game.Gated): takes the gesture's epoch, a draft or a quote...` | Every pinned edge, grouped by why: "= kind: why", then a door's or a read's signatures, or a bare form's "signature : its callers". |

## Fields (state)

| line | field | says |
|---:|---|---|
| 59 | `static int fails` |  |
| 60 | `static PrintStream out` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 1460 | **type** `public class MoneyReformCheck` | The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and how often it fires on the real world, without a city. |
| 62 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 67 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 73 | 127 | `public static void main(String[] args) throws Exception` |  |
| 206 | 32 | `static void pageInTodaysUnits()` | A founded city's vault page (VaultView, the table the trade page draws) before and after the dollar drops two zeros: every US$ figure is the model's over a hundred, the city's money a US$ a hundred times more, the vau... |
| 243 | 13 | `static void yearBookUnits()` | The year book's foreign series in today's units (REV-CUR1 15): a nation's money to the dollar moves when the dollar alone drops zeros (it was left as it was unless the nation's own money had), and the US price level, ... |
| 262 | 13 | `static void ratesNeverNought()` | A rate in the history never records as nought (REV-CUR1 3; EP1b's century file): four places from a tenth up, as before to the bit, and RATE_DIGITS significant figures under it, so the early euro and yuan in today's m... |
| 281 | 22 | `static void playtestInFoundingMoney()` | LongPlaytest's own floors and audit cents in founding money (REV-CUR1 4 and 11): its households' chain flags the same real gap in either unit, where the cent and the floor under the move in today's money let a reforme... |
| 309 | 57 | `static void reformSites()` | The reform's own sites, each on a line of its own (REV-CUR1 delta 2: 1, 3, 6, 7 and 12), each red with its site alone taken out: a founded city reformed by a hundred, its treasury's advances, the smallest issue's floo... |
| 372 | 28 | `static void playtestSites()` | The playtest's own founding-money sites, each through its function (REV-CUR1 delta 2, 12): a founded city reformed by a thousand, where its rate to the dollar stands under the old flat cent, so a cent left in today's ... |
| 406 | 29 | `static void foreignAlone()` | The twins' window (REV-CUR1 delta 3, D): made-up twin months, the reformed copy's money a hundredth from the date, parted by twice the billionth in one month at a time. |
| 436 | 74 | `static void modelGates()` |  |
| 512 | 14 | `static double offer(Game g, double share)` | The bank asking the treasury for capital, under its minimum and on its plan, with the treasury holding `share` of what it asks. |
| 527 | 64 | `static void pressGates()` |  |

### 15. the gate is the guarantee: every call into the money classes from outside them is pinned (REV-CUR1 delta 7 to 9, ... (lines 592-1068)

| line | len | member | says |
|---:|---:|---|---|
| 603 | 4 | **type** `record Edge(String sig, String kind, String why, java.util.Set<String> callers)` | One pinned edge: its target's signature, a door, a read or a bare form, why, and for a bare form the classes that call it. |
| 604 | 1 | `boolean door()` _(in MoneyReformCheck.Edge)_ |  |
| 605 | 1 | `boolean bare()` _(in MoneyReformCheck.Edge)_ |  |
| 609 | 21 | `static Map<String, Edge> edges(List<String> twice)` | EDGES as edges by signature: a "= kind: why" line heads each group; a door's or a read's lines hold signatures, a bare form's one each, "sig : callers". |
| 632 | 14 | `static Map<String, java.lang.reflect.Member> members()` | Every method, constructor and field of the owners and their nested classes, inherited public ones too, by its signature as EDGES names it. |
| 647 | 5 | `static String params(Class<?>[] ps)` |  |
| 654 | 29 | `static String edgeSig(String ref)` | A call read off a class file, owner/name:descriptor (a field's owner/name=descriptor), as EDGES names it. |
| 685 | 6 | `static boolean owned(String path)` | Whether a class file's path (below the package) is one of the money classes or nested in one. |
| 692 | 132 | `static void gateGuard() throws Exception` |  |
| 826 | 24 | `static int driveReads(Game g, Map<String, Edge> pinned, Map<String, java.lang.reflect.Member> members, List<String> moved)` | The pinned reads on the city, the bank, the exchange, the fund and the government's investor, run with plain arguments, the settings last; those that moved the print go in `moved`. |
| 852 | 18 | `static Object[] plainArgs(java.lang.reflect.Method m, Game g)` | Plain arguments for a read: nought, one, false, the US$, an enum's first, nothing empty, the city; null for the rest. |
| 872 | 6 | `static String sig(java.lang.reflect.Method m)` | A method as the pinned list names it: its owner's and its parameters' simple names. |
| 883 | 24 | `static Object[] staleArgs(java.lang.reflect.Method m, int stale, int now, Game g, GapFunding.Quote quote)` | Arguments for a door: its first int, the epoch, `stale` (else its draft's, or its quote's, struck before the reform); the rest plain, never read by a gate that refuses. |
| 909 | 5 | `static String descriptor(java.lang.reflect.Method m)` | A method's descriptor, as a class file names it. |
| 915 | 8 | `static String descriptor(Class<?> c)` |  |
| 925 | 21 | `static java.util.Map<String, byte[]> classes(String dir, boolean deep) throws Exception` | The class files under `dir` by their path below it, listed in the classes' folder or their jar and read as loaded; `deep`, its packages' too. |
| 948 | 6 | `private static byte[] loaded(String resource) throws java.io.IOException` | A class file as the class loader finds it, the first on the class path: what runs, not what sits beside this check. |
| 955 | 5 | `private static boolean bench(String classFile)` |  |
| 962 | 29 | `static List<String> calls(byte[] classFile, boolean fields) throws java.io.IOException` | The methods a class file calls, owner.name:descriptor, read off its constant pool; with `fields`, the fields it reads or sets too, owner.name=descriptor. |
| 992 | 18 | `static void twinWindow()` |  |
| 1012 | 56 | `static void realWorld() throws Exception` | Historical and three Random seeds over 300 years, the rule as Game.reformTheMoneys() runs it, counted. |

