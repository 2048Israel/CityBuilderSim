# ConsoleBench.java - 760 lines · 37 methods · 0 constants · interface

`ham/citybuildersim/ui/ConsoleBench.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> The bottom console in the real window, read and pressed for UiSteadyCheck (UX14).
> WHY. The wings must keep the map and the page's place, which a console on a scene of its own cannot prove.

**Uses:** [FrameBench](FrameBench.md) (35), [BottomConsole](BottomConsole.md) (21), [Game](Game.md) (13), [Money](Money.md) (13), [Borrowing](Borrowing.md) (12), [PagePictures](PagePictures.md) (10), [GamePrefs](GamePrefs.md) (8), [BuildCard](BuildCard.md) (8), [Auction](Auction.md) (7), [MoneyAudit](MoneyAudit.md) (7), [Frame](Frame.md) (6), [Kept](Kept.md) (6), [BookDesk](BookDesk.md) (6), [FinancesScreen](FinancesScreen.md) (5), [FollowBench](FollowBench.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (5), [BorrowBench](BorrowBench.md) (5), [Debt](Debt.md) (4), [Rollover](Rollover.md) (4), [Pieces](Pieces.md) (3), [CityCalendar](CityCalendar.md) (3), [BorrowCheck](BorrowCheck.md) (3), [FinanceFigures](FinanceFigures.md) (2), [Buyback](Buyback.md) (2), [ShortTermTBill](ShortTermTBill.md) (2), [BuildScreen](BuildScreen.md) (1), [BuildAdvice](BuildAdvice.md) (1), [DebtMoneysCheck](DebtMoneysCheck.md) (1), [DebtQuote](DebtQuote.md) (1), [FinanceSheets](FinanceSheets.md) (1)... and 1 more

**Used by (1):** [UiSteadyCheck](UiSteadyCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 68 | `final PrintStream out` |  |
| 69 | `int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 32 | 729 | **type** `public final class ConsoleBench` | The bottom console in the real window, read and pressed for UiSteadyCheck (UX14). |
| 33 | 1 | `private ConsoleBench()` |  |
| 36 | 30 | `public static int run(Game game, PrintStream out) throws Exception` | The console's sections; the focused run uses the same fixture and assertions as the whole walk. |
| 67 | 9 | **type** `private static final class Checks` |  |
| 70 | 1 | `Checks(PrintStream out)` _(in ConsoleBench.Checks)_ |  |
| 71 | 4 | `void that(String label, boolean ok)` _(in ConsoleBench.Checks)_ |  |
| 77 | 1 | **type** `private interface Work` |  |
| 77 | 1 | `void run() throws Exception` _(in ConsoleBench.Work)_ |  |
| 79 | 7 | `private static void section(Checks checks, String name, Work work)` |  |
| 88 | 10 | `private static void settle(FrameBench bench) throws Exception` | Let the same pulses that lay the real window finish; no private drawing shortcut. |
| 99 | 1 | `private static BottomConsole console(FrameBench bench)` |  |
| 101 | 15 | `private static void click(FrameBench bench, Supplier<Node> node) throws Exception` |  |
| 118 | 10 | `private static Node control(Node root, String text)` | Labels are found as the player reads them; a setting's words can stand inside its clickable cell. |
| 129 | 4 | `private static boolean actionable(Node node)` |  |
| 134 | 3 | `private static void press(FrameBench bench, Supplier<Node> root, String text) throws Exception` |  |
| 138 | 9 | `private static void enter(FrameBench bench, Supplier<TextField> field, String text) throws Exception` |  |
| 148 | 4 | `private static TextField entry(Node root, String prompt)` |  |
| 153 | 4 | `private static boolean clear(double[] a, double[] b)` |  |
| 158 | 5 | `private static List<Node> nodes(Node root)` |  |
| 164 | 5 | `private static boolean same(double[] before, double[] after)` |  |
| 170 | 44 | `private static void layout(FrameBench bench, Checks checks) throws Exception` |  |
| 215 | 18 | `private static boolean laptopFigures(BottomConsole console)` |  |
| 234 | 4 | `private static boolean within(double[] inner, double[] outer)` |  |
| 239 | 75 | `private static void figures(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 315 | 54 | `private static void checkFigures(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 371 | 13 | `private static void fresh(FrameBench bench, Checks checks, String what) throws Exception` | A new pool's draw is compared as the player sees it, including its controls' geometry and state. |
| 385 | 5 | `private static List<String> words(Node root)` |  |
| 391 | 4 | `private static double[] scrollReading(BottomConsole console)` |  |
| 396 | 10 | `private static List<String> snapshot(Node root)` |  |
| 407 | 58 | `private static void actions(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 467 | 66 | `private static void quickBuild(Checks checks) throws Exception` | The two real controls order one on identical played towns; no funded quote or building law is copied here. |
| 534 | 1 | **type** `private record BuildOrder(double cash, long yours, long[] queue)` |  |
| 536 | 3 | `private static BuildOrder buildOrder(Game city, BuildingsTemplate t)` |  |
| 541 | 24 | `private static Game moneyFixture(String label) throws Exception` | Reuse BorrowCheck's bidders and town rather than copying how a bank is given room. |
| 566 | 1 | **type** `private record Books(double cash, double debt, double face, double receipt, double buyFace, double buyPaid,...` |  |
| 568 | 7 | `private static void money(Checks checks) throws Exception` |  |
| 576 | 1 | `private static boolean cent(double a, double b)` |  |
| 578 | 96 | `private static Books book(boolean console, Checks checks) throws Exception` |  |
| 676 | 15 | `private static void nonzeroRatio(Game city, FrameBench bench, Checks checks, String at) throws Exception` | The real issue causes nonzero debt; the wing must follow its public ratio through the partial buyback too. |
| 692 | 12 | `private static void picture(FrameBench bench, String suffix) throws Exception` |  |
| 706 | 27 | `private static void discountBill(Checks checks) throws Exception` | A separate display fixture: a bill really sold at discount, with no coupon and a positive booked yield. |
| 735 | 25 | `private static void beforePicture(FrameBench bench) throws Exception` | The same city's visual before: only UX14's added layers are temporarily put away, no earlier build claimed. |

