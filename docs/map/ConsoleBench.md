# ConsoleBench.java - 635 lines · 32 methods · 0 constants · interface

`ham/citybuildersim/ui/ConsoleBench.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> The bottom console in the real window, read and pressed for UiSteadyCheck (UX14).
> WHY. The wings must keep the map and the page's place, which a console on a scene of its own cannot prove.

**Uses:** [FrameBench](FrameBench.md) (24), [BottomConsole](BottomConsole.md) (18), [Money](Money.md) (13), [Borrowing](Borrowing.md) (12), [Game](Game.md) (8), [PagePictures](PagePictures.md) (7), [Auction](Auction.md) (7), [MoneyAudit](MoneyAudit.md) (7), [GamePrefs](GamePrefs.md) (6), [Kept](Kept.md) (6), [BookDesk](BookDesk.md) (6), [BorrowBench](BorrowBench.md) (5), [Frame](Frame.md) (4), [Debt](Debt.md) (4), [FinancesScreen](FinancesScreen.md) (4), [Rollover](Rollover.md) (4), [CityCalendar](CityCalendar.md) (3), [BorrowCheck](BorrowCheck.md) (3), [FollowBench](FollowBench.md) (3), [Buyback](Buyback.md) (2), [ShortTermTBill](ShortTermTBill.md) (2), [BuildScreen](BuildScreen.md) (1), [DebtMoneysCheck](DebtMoneysCheck.md) (1), [DebtQuote](DebtQuote.md) (1), [FinanceSheets](FinanceSheets.md) (1), [InflationLinkedBond](InflationLinkedBond.md) (1)

**Used by (1):** [UiSteadyCheck](UiSteadyCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 60 | `final PrintStream out` |  |
| 61 | `int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 30 | 606 | **type** `public final class ConsoleBench` | The bottom console in the real window, read and pressed for UiSteadyCheck (UX14). |
| 31 | 1 | `private ConsoleBench()` |  |
| 34 | 24 | `public static int run(Game game, PrintStream out) throws Exception` | The console's sections; the focused run uses the same fixture and assertions as the whole walk. |
| 59 | 9 | **type** `private static final class Checks` |  |
| 62 | 1 | `Checks(PrintStream out)` _(in ConsoleBench.Checks)_ |  |
| 63 | 4 | `void that(String label, boolean ok)` _(in ConsoleBench.Checks)_ |  |
| 69 | 1 | **type** `private interface Work` |  |
| 69 | 1 | `void run() throws Exception` _(in ConsoleBench.Work)_ |  |
| 71 | 7 | `private static void section(Checks checks, String name, Work work)` |  |
| 80 | 10 | `private static void settle(FrameBench bench) throws Exception` | Let the same pulses that lay the real window finish; no private drawing shortcut. |
| 91 | 1 | `private static BottomConsole console(FrameBench bench)` |  |
| 93 | 11 | `private static void click(FrameBench bench, Supplier<Node> node) throws Exception` |  |
| 106 | 10 | `private static Node control(Node root, String text)` | Labels are found as the player reads them; a setting's words can stand inside its clickable cell. |
| 117 | 3 | `private static boolean actionable(Node node)` |  |
| 121 | 3 | `private static void press(FrameBench bench, Supplier<Node> root, String text) throws Exception` |  |
| 125 | 9 | `private static void enter(FrameBench bench, Supplier<TextField> field, String text) throws Exception` |  |
| 135 | 4 | `private static TextField entry(Node root, String prompt)` |  |
| 140 | 4 | `private static boolean clear(double[] a, double[] b)` |  |
| 145 | 5 | `private static List<Node> nodes(Node root)` |  |
| 151 | 5 | `private static boolean same(double[] before, double[] after)` |  |
| 157 | 38 | `private static void layout(FrameBench bench, Checks checks) throws Exception` |  |
| 196 | 75 | `private static void figures(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 272 | 54 | `private static void checkFigures(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 328 | 13 | `private static void fresh(FrameBench bench, Checks checks, String what) throws Exception` | A new pool's draw is compared as the player sees it, including its controls' geometry and state. |
| 342 | 5 | `private static List<String> words(Node root)` |  |
| 348 | 4 | `private static double[] scrollReading(BottomConsole console)` |  |
| 353 | 10 | `private static List<String> snapshot(Node root)` |  |
| 364 | 69 | `private static void actions(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 435 | 24 | `private static Game moneyFixture(String label) throws Exception` | Reuse BorrowCheck's bidders and town rather than copying how a bank is given room. |
| 460 | 1 | **type** `private record Books(double cash, double debt, double face, double receipt, double buyFace, double buyPaid,...` |  |
| 462 | 7 | `private static void money(Checks checks) throws Exception` |  |
| 470 | 1 | `private static boolean cent(double a, double b)` |  |
| 472 | 94 | `private static Books book(boolean console, Checks checks) throws Exception` |  |
| 567 | 12 | `private static void picture(FrameBench bench, String suffix) throws Exception` |  |
| 581 | 27 | `private static void discountBill(Checks checks) throws Exception` | A separate display fixture: a bill really sold at discount, with no coupon and a positive booked yield. |
| 610 | 25 | `private static void beforePicture(FrameBench bench) throws Exception` | The same city's visual before: only UX14's added layers are temporarily put away, no earlier build claimed. |

