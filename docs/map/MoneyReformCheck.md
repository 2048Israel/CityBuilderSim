# MoneyReformCheck.java - 2,801 lines · 89 methods · 7 constants · harnesses

`ham/citybuildersim/MoneyReformCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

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
>  15. the gate (REV-CUR1 delta 7 to 10): every call from outside the money classes (the city, Borrow, the funding quote, the bank, the
>      exchange, the order book, the fund, an investor) into them pinned by its target's owner, name and full descriptor, read off
>      the class files: a door marked Gated, a read with why, or a bare form with why and the classes that call it; any other is red.
>      Each door refuses a gesture, a draft or a quote a reform has gone from, and counts no gate passed; a funding quote for nothing
>      too. Each read is proved by its code: no path from it writes a field the money's print reads (delta 10).

**Uses:** [MoneyReform](MoneyReform.md) (53), [LongPlaytest](LongPlaytest.md) (47), [Game](Game.md) (41), [GapFunding](GapFunding.md) (30), [Nations](Nations.md) (19), [Borrowing](Borrowing.md) (17), [Auction](Auction.md) (15), [MoneyDraft](MoneyDraft.md) (14), [GameFiles](GameFiles.md) (11), [MoneyAudit](MoneyAudit.md) (10), [CityCalendar](CityCalendar.md) (8), [HistorySave](HistorySave.md) (7), [Inbox](Inbox.md) (7), [DebtMoneysCheck](DebtMoneysCheck.md) (7), [VaultView](VaultView.md) (5), [YearBook](YearBook.md) (5), [PriceLevel](PriceLevel.md) (5), [DebtQuote](DebtQuote.md) (4), [CentralBank](CentralBank.md) (4), [WorldData](WorldData.md) (4), [DebtManager](DebtManager.md) (3), [ForeignAccounts](ForeignAccounts.md) (2), [MoneyBench](MoneyBench.md) (2), [BorrowCheck](BorrowCheck.md) (2), [Debt](Debt.md) (2), [Buyback](Buyback.md) (2), [Bank](Bank.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [WorldMoneys](WorldMoneys.md) (2), [AuctionTally](AuctionTally.md) (1)... and 12 more

**Used by (1):** [BorrowScreenCheck](BorrowScreenCheck.md)

## Sections

| line | section |
|---:|---|
| 85 | · · 1. the dates |
| 103 | · · 2. the count |
| 144 | · · 3. off |
| 152 | · · 4. shown and typed |
| 171 | · · 5. the real world |
| 174 | · · 6. the save |
| 188 | · · 7. a page says today's units |
| 793 | · 15. the gate is the guarantee: every call into the money classes from outside them is pinned (REV-CUR1 delta 7 to 10,... |
| 1336 | · 15's proof: what a method can write, read off the class files (REV-CUR1 delta 10, 2026-12-15) |
| 2183 | · 15's list: every call from outside the money classes into them, by its target (REV-CUR1 delta 9, 10, 2026-12-15) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 802 | `MoneyReformCheck.OWNERS` | `List.of(Game.class, Borrowing.class, GapFunding.class, Bank.class, Exchange.c...` | The money classes, and their nested ones: the city, Borrow's and the funding quote's issues, the bank, the exchange, the order book, the fund, an investor. |
| 1349 | `MoneyReformCheck.Flow.PRINT` | `"ham/citybuildersim/Game.moneyPrint:()[D"` | The window's money print: the fields it reads, on any path, are the money. |
| 1355 | `MoneyReformCheck.Flow.PRICES` | `java.util.Set.of("ham/citybuildersim/Game.bankVolatility:()D", "ham/citybuild...` | The market's prices the print values the holdings at, and their inputs, not followed: a bond's model price, the bank's share mark and volatility, the policy rate, a debt's sum in the local money, the exchange rates. |
| 1360 | `MoneyReformCheck.Flow.MONEY` | `1, FRESH = 2, FIELD = 4, MADE = 8, P = 4` | A value's marks: a money field's collection or array, made here, read off a field, a callback made here; its parameters' from bit P. |
| 1362 | `MoneyReformCheck.Flow.LOW` | `0xffffffffL` | The marks' own half of a value; the half above is where it came from (Flow.originOf). |
| 1364 | `MoneyReformCheck.Flow.MUTATE` | `java.util.regex.Pattern.compile("add\|addAll\|addFirst\|addLast\|offer\|offerFirst...` | The JDK's methods that write the collection, map, array or box they are called on (or, static, the one handed first; arraycopy's third). |
| 2188 | `MoneyReformCheck.EDGES` | `""" = door: a door(Game.Gated): takes the gesture's epoch, a draft or a quote...` | Every pinned edge, grouped by why: "= kind: why", then a door's or a read's signatures, or a bare form's "signature : its callers". |

## Fields (state)

| line | field | says |
|---:|---|---|
| 68 | `static int fails` |  |
| 69 | `static PrintStream out` |  |
| 1372 | `String name, sup` |  |
| 1373 | `final List<String> ifaces` |  |
| 1374 | `final Map<String, Integer> fields` |  |
| 1375 | `final Map<String, Meth> methods` |  |
| 1376 | `Object[] pool` |  |
| 1377 | `int[] tag` |  |
| 1378 | `final List<int[]> bsm` |  |
| 1382 | `Cls cls` |  |
| 1383 | `String name, desc` |  |
| 1384 | `int flags, maxStack, maxLocals` |  |
| 1385 | `byte[] code` |  |
| 1386 | `int[] handlers` |  |
| 1388 | `int ret, mutates, runs` | The summary: what it returns (marks), the parameters it writes or runs, the fields it may keep a parameter in or return. |
| 1389 | `final Map<String, Integer> keeps` |  |
| 1390 | `final Set<String> retFields` |  |
| 1391 | `String why` |  |
| 1393 | `Set<String> reads` | Read off its code once: the fields it reads, the methods it calls, the callbacks it makes. |
| 1394 | `Set<Meth> calls, made` |  |
| 1398 | `final Map<String, Cls> classes` |  |
| 1399 | `final Map<String, Set<String>> below` |  |
| 1400 | `final Map<String, Boolean> functional` |  |
| 1401 | `final Set<String> money` |  |
| 1403 | `final Map<String, Set<Meth>> held` | The callbacks stored in a field, by the field, and each callback's types. |
| 1404 | `final Map<Meth, Set<String>> ifaceOf` |  |
| 1405 | `final Map<Meth, Set<Meth>> callers` |  |
| 1406 | `final Map<String, Set<Meth>> users` |  |
| 1407 | `final List<String> grown` |  |
| 1557 | `boolean settling` | Set while settling: a call passes on no cause, so each method's cause is its own. |
| 1713 | `final Map<String, Long> pending` | One run's stores of callbacks into fields, and the callbacks it runs off fields (by type, with the fields they came from): settled when the run ends. |
| 1714 | `final Map<String, Long> runOff` |  |
| 1717 | `final List<String> srcList` | The fields of the method being run that a value may have come from, each its bit above the marks (exact to 32 fields, shared past). |
| 1718 | `final Map<String, Integer> srcAt` |  |
| 2036 | `final Map<String, Set<String>> descendantsOf` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 66 | 2736 | **type** `public class MoneyReformCheck` | The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and how often it fires on the real world, without a city. |
| 71 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 76 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 82 | 131 | `public static void main(String[] args) throws Exception` |  |
| 219 | 32 | `static void pageInTodaysUnits()` | A founded city's vault page (VaultView, the table the trade page draws) before and after the dollar drops two zeros: every US$ figure is the model's over a hundred, the city's money a US$ a hundred times more, the vau... |
| 256 | 13 | `static void yearBookUnits()` | The year book's foreign series in today's units (REV-CUR1 15): a nation's money to the dollar moves when the dollar alone drops zeros (it was left as it was unless the nation's own money had), and the US price level, ... |
| 275 | 13 | `static void ratesNeverNought()` | A rate in the history never records as nought (REV-CUR1 3; EP1b's century file): four places from a tenth up, as before to the bit, and RATE_DIGITS significant figures under it, so the early euro and yuan in today's m... |
| 294 | 22 | `static void playtestInFoundingMoney()` | LongPlaytest's own floors and audit cents in founding money (REV-CUR1 4 and 11): its households' chain flags the same real gap in either unit, where the cent and the floor under the move in today's money let a reforme... |
| 322 | 67 | `static void reformSites()` | The reform's own sites, each on a line of its own (REV-CUR1 delta 2: 1, 3, 6, 7 and 12), each red with its site alone taken out: a founded city reformed by a hundred, its treasury's advances, the smallest issue's floo... |
| 395 | 28 | `static void playtestSites()` | The playtest's own founding-money sites, each through its function (REV-CUR1 delta 2, 12): a founded city reformed by a thousand, where its rate to the dollar stands under the old flat cent, so a cent left in today's ... |
| 429 | 40 | `static void playtestWindow()` | The playtest's watch on the window across a reform (CUR1: the 80's seeds 3, 5, 11 and 13 at m1801). |
| 476 | 58 | `static void playtestWindowCents()` | The playtest's window audit reads every cent in founding money, in the unit its figures were read in (REV-CUR1 delta 12, 2: a write-off of ten cents flagged before a reform by a hundred and passed after it). |
| 536 | 5 | `static void writeOff(CentralBank cb, double x)` | Principal written down by this much with no repayment, the books cut as a lost loan cuts them (BankRulesCheck's write-off). |
| 543 | 4 | `static void cleanMonth(CentralBank cb, LongPlaytest.WindowWatch watch)` | A month's lines cleared and the watch reading the window afresh, as a turned month leaves them. |
| 549 | 7 | `static boolean windowSays(Game g, String finding)` | Whether the playtest's audit of the bank's funding says this of the city now. |
| 565 | 28 | `static void quotesInTheirOwnUnit()` | A sale's proceeds round in its own money's unit, at any unit permitted (REV-CUR1 delta 12, 1): the city's at the city's cent, a foreign sale's at its founding unit's, where the model keeps it whatever the city's reforms. |
| 595 | 6 | `static void sameCash(String label, double now, double before)` | Two sums of cash agree to a millionth of a millionth of their size; the line prints what parts them. |
| 607 | 29 | `static void foreignAlone()` | The twins' window (REV-CUR1 delta 3, D): made-up twin months, the reformed copy's money a hundredth from the date, parted by twice the billionth in one month at a time. |
| 637 | 74 | `static void modelGates()` |  |
| 713 | 14 | `static double offer(Game g, double share)` | The bank asking the treasury for capital, under its minimum and on its plan, with the treasury holding `share` of what it asks. |
| 728 | 64 | `static void pressGates()` |  |

### 15. the gate is the guarantee: every call into the money classes from outside them is pinned (REV-CUR1 delta 7 to 10,... (lines 793-1335)

| line | len | member | says |
|---:|---:|---|---|
| 806 | 4 | **type** `record Edge(String sig, String kind, String why, java.util.Set<String> callers)` | One pinned edge: its target's signature, a door, a read or a bare form, why, and for a bare form the classes that call it. |
| 807 | 1 | `boolean door()` _(in MoneyReformCheck.Edge)_ |  |
| 808 | 1 | `boolean bare()` _(in MoneyReformCheck.Edge)_ |  |
| 812 | 21 | `static Map<String, Edge> edges(List<String> twice)` | EDGES as edges by signature: a "= kind: why" line heads each group; a door's or a read's lines hold signatures, a bare form's one each, "sig : callers". |
| 839 | 21 | `static Map<String, java.lang.reflect.Member> members(List<String> shared)` | Every method, constructor and field of the owners and their nested classes, inherited public ones too, by its pin: the owner, the name and the full descriptor. |
| 862 | 6 | `private static void pinOnce(Map<String, java.lang.reflect.Member> all, Map<String, String> whose, List<String> shared, String p...` | A member on its pin; a second member, by another owner, name or descriptor, on the same pin is named in `shared`. |
| 873 | 12 | `static String pin(String owner, String name, String desc)` | A member's pin: its owner, its name and its full descriptor, the tree's types below the package and nested ones with their enclosing type, the JDK's qualified (Game.quote(Borrowing.Ask)DebtQuote, Bank.cash=double). |
| 887 | 10 | `static String type(String d)` | One type of a descriptor, as a pin names it. |
| 899 | 4 | `static String typeName(String internal)` | A class's name in a pin: the tree's below the package, sectors.Mining, Borrowing.Ask; the JDK's whole, java.util.List. |
| 905 | 5 | `static String edgeSig(String ref)` | A call read off a class file, owner/name:descriptor (a field's owner/name=descriptor), by its pin. |
| 912 | 6 | `static boolean owned(String path)` | Whether a class file's path (below the package) is one of the money classes or nested in one. |
| 919 | 130 | `static void gateGuard() throws Exception` |  |
| 1050 | 47 | `private static void heldBuildAndRefit()` |  |
| 1104 | 34 | `static void readsProved(Map<String, Edge> pinned, Map<String, java.lang.reflect.Member> members, List<java.lang.reflect.Method>...` | Every pinned read proved by its code, not tried (REV-CUR1 delta 10): no path from it, through any override, callee or callback it may run, writes a field the window's money print reads (Flow). |
| 1140 | 3 | `static String pin(java.lang.reflect.Executable x)` | A method or a constructor by its pin, as EDGES names it. |
| 1148 | 26 | `static Object[] staleArgs(java.lang.reflect.Method m, int stale, int now, Game g, GapFunding.Quote quote)` | Arguments for a door: its first int, the epoch, `stale` (else its draft's, or its quote's, struck before the reform); the rest plain, never read by a gate that refuses. |
| 1176 | 5 | `static String descriptor(java.lang.reflect.Executable x)` | A method's or a constructor's descriptor, as a class file names it. |
| 1182 | 8 | `static String descriptor(Class<?> c)` |  |
| 1192 | 21 | `static java.util.Map<String, byte[]> classes(String dir, boolean deep) throws Exception` | The class files under `dir` by their path below it, listed in the classes' folder or their jar and read as loaded; `deep`, its packages' too. |
| 1215 | 6 | `private static byte[] loaded(String resource) throws java.io.IOException` | A class file as the class loader finds it, the first on the class path: what runs, not what sits beside this check. |
| 1222 | 5 | `private static boolean bench(String classFile)` |  |
| 1229 | 29 | `static List<String> calls(byte[] classFile, boolean fields) throws java.io.IOException` | The methods a class file calls, owner.name:descriptor, read off its constant pool; with `fields`, the fields it reads or sets too, owner.name=descriptor. |
| 1259 | 18 | `static void twinWindow()` |  |
| 1279 | 56 | `static void realWorld() throws Exception` | Historical and three Random seeds over 300 years, the rule as Game.reformTheMoneys() runs it, counted. |

### 15's proof: what a method can write, read off the class files (REV-CUR1 delta 10, 2026-12-15) (lines 1336-2182)

| line | len | member | says |
|---:|---:|---|---|
| 1347 | 835 | **type** `static final class Flow` | What a method can write, read off the tree's class files: whether any path from it writes a field the window's money print reads. |
| 1371 | 9 | **type** `static final class Cls` _(in MoneyReformCheck.Flow)_ |  |
| 1381 | 16 | **type** `static final class Meth` _(in MoneyReformCheck.Flow)_ |  |
| 1395 | 1 | `String id()` _(in MoneyReformCheck.Flow.Meth)_ |  |
| 1409 | 21 | `Flow(Map<String, byte[]> files) throws java.io.IOException` _(in MoneyReformCheck.Flow)_ |  |
| 1431 | 1 | `void addMoney(String f)` _(in MoneyReformCheck.Flow)_ |  |
| 1433 | 4 | `void hold(String f, Collection<Meth> ts)` _(in MoneyReformCheck.Flow)_ |  |
| 1439 | 3 | `boolean cursor(String f)` _(in MoneyReformCheck.Flow)_ | An iterator's own fields are its place in a walk, not money. |
| 1444 | 13 | `boolean below(String c, String t)` _(in MoneyReformCheck.Flow)_ | Whether class `c` is `t` or below it in the tree. |
| 1459 | 3 | `boolean carries(String desc)` _(in MoneyReformCheck.Flow)_ | Whether a value of this type can be or hold a callback: a functional interface, or a collection, array or Object. |
| 1464 | 8 | `boolean holds(String desc)` _(in MoneyReformCheck.Flow)_ | Whether a field of this type holds values of its own: an array, the JDK's collections, maps and boxes, the tree's own collections. |
| 1473 | 22 | `Set<String> supertypes(String c)` _(in MoneyReformCheck.Flow)_ |  |
| 1497 | 3 | `boolean functional(String t)` _(in MoneyReformCheck.Flow)_ | An interface with one abstract method: a call on it runs a callback. |
| 1502 | 21 | `static String abstractMethod(String t)` _(in MoneyReformCheck.Flow)_ | A functional interface's one abstract method, name:descriptor, or null. |
| 1525 | 14 | `void moneyFrom(String root, Set<String> prices)` _(in MoneyReformCheck.Flow)_ | The fields `root` reads on any path, its callbacks' too: the money. |
| 1541 | 4 | `static boolean harness(String path)` _(in MoneyReformCheck.Flow)_ | The harness's own code, which the game never runs: the checks, benches, probes and fixtures, the long playtest, the tools. |
| 1547 | 8 | `static String paramType(Meth t, int i)` _(in MoneyReformCheck.Flow)_ | The declared type of a method's i-th argument, `this` first for an instance method; null for a primitive. |
| 1560 | 11 | `void settle()` _(in MoneyReformCheck.Flow)_ | After the solve: each method's own writes in the settled state, then every caller of a writer, so no cycle of calls keeps a cause alive that has gone. |
| 1573 | 19 | `void solve()` _(in MoneyReformCheck.Flow)_ | Every method's summary, to a fixed point: a method runs again when a callee's summary, the money or a field's callbacks it reads grow. |
| 1593 | 5 | `Meth method(String id)` _(in MoneyReformCheck.Flow)_ |  |
| 1600 | 10 | `String path(Meth m)` _(in MoneyReformCheck.Flow)_ | The chain from `m` to its first money write. |
| 1614 | 37 | `void scan(Meth m)` _(in MoneyReformCheck.Flow)_ | Read off a method's code once: the fields it reads, the methods it calls, the callbacks it makes (lambdas, references, functional objects). |
| 1652 | 1 | `void bad(Meth m, String why)` _(in MoneyReformCheck.Flow)_ |  |
| 1654 | 4 | `void call(Meth m, Meth t)` _(in MoneyReformCheck.Flow)_ |  |
| 1660 | 6 | `Set<String> sources(Meth m)` _(in MoneyReformCheck.Flow)_ | The fields a callback `m` runs off a field may have come from: those it reads, and those its callees return. |
| 1668 | 4 | `void storeInto(Meth m, String f, long v, Set<String> src)` _(in MoneyReformCheck.Flow)_ | A value stored in field `f` (or in a collection read off it): the callbacks it may be are held there. |
| 1674 | 1 | `static long param(int i)` _(in MoneyReformCheck.Flow)_ | A parameter's bit in a mark, none past the 27th. |
| 1677 | 1 | `static int params(long v)` _(in MoneyReformCheck.Flow)_ | The parameters' bits of a mark, as a summary keeps them. |
| 1680 | 25 | `long apply(Meth m, Meth t, long[] args, String[] types, Set<String> src)` _(in MoneyReformCheck.Flow)_ | One call's effect on `m`: the callee's writes, the parameters it writes, keeps or runs, what it returns. |
| 1707 | 4 | `void runs(Meth m, long v, String type, Set<String> src)` _(in MoneyReformCheck.Flow)_ | `m` runs callback `v` of type `type`: one handed in is its caller's, one made here counts already, one read off a field may be any held in the fields it came from. |
| 1720 | 4 | `long originOf(String f)` _(in MoneyReformCheck.Flow)_ |  |
| 1726 | 5 | `List<String> fieldsOf(long v)` _(in MoneyReformCheck.Flow)_ | The fields a value may have come from. |
| 1733 | 5 | `Set<Meth> heldFrom(long v)` _(in MoneyReformCheck.Flow)_ | The callbacks held in the fields a value may have come from. |
| 1739 | 187 | `void run(Meth m)` _(in MoneyReformCheck.Flow)_ |  |
| 1929 | 42 | `static int[] effect(int op)` _(in MoneyReformCheck.Flow)_ | Pops and pushes, in slots, of the instructions with no marks to carry. |
| 1972 | 13 | `static void merge(long[][] inL, long[][] inS, int[] inSp, int at, long[] L, long[] S, int sp, Deque<Integer> work)` _(in MoneyReformCheck.Flow)_ |  |
| 1989 | 12 | `Set<Meth> targets(int op, Cls in, int index)` _(in MoneyReformCheck.Flow)_ | A call's targets in the tree: the method it names, found up from its owner, and for a virtual call every override below it (a functional interface's call runs a callback: Flow.runs) |
| 2003 | 11 | `Set<Meth> implementations(String owner, String name, String desc)` _(in MoneyReformCheck.Flow)_ | What a call to owner.name:desc may run in the tree: the method found up from the owner, and every override below it. |
| 2016 | 5 | `Set<Meth> handle(Cls in, int index)` _(in MoneyReformCheck.Flow)_ | What a method handle runs: its method, and for a virtual one every override. |
| 2022 | 13 | `Meth resolve(String owner, String name, String desc)` _(in MoneyReformCheck.Flow)_ |  |
| 2038 | 12 | `Set<String> descendants(String c)` _(in MoneyReformCheck.Flow)_ |  |
| 2052 | 12 | `String field(Cls in, int index)` _(in MoneyReformCheck.Flow)_ | A field reference as its declaring class names it, owner.name=desc, or null for the JDK's. |
| 2066 | 5 | `static String[] ref(Cls in, int index)` _(in MoneyReformCheck.Flow)_ | A member reference's owner, name and descriptor. |
| 2074 | 72 | `static Cls parse(byte[] b) throws java.io.IOException` _(in MoneyReformCheck.Flow)_ | ----- the class file ----- |
| 2147 | 12 | `static List<String> params(String desc)` _(in MoneyReformCheck.Flow)_ |  |
| 2160 | 1 | `static int size(String t)` _(in MoneyReformCheck.Flow)_ |  |
| 2162 | 1 | `static int u2(byte[] b, int at)` _(in MoneyReformCheck.Flow)_ |  |
| 2164 | 1 | `static int s4(byte[] b, int at)` _(in MoneyReformCheck.Flow)_ |  |
| 2167 | 12 | `static int length(byte[] code, int pc)` _(in MoneyReformCheck.Flow)_ | An instruction's length in bytes. |

