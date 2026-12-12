# ConsoleBench.java - 958 lines · 47 methods · 0 constants · interface

`ham/citybuildersim/ui/ConsoleBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The bottom console in the real window, read and pressed for UiSteadyCheck (UX14).
> WHY. The wings must keep the map and the page's place, which a console on a scene of its own cannot prove.

**Uses:** [BottomConsole](BottomConsole.md) (61), [FrameBench](FrameBench.md) (43), [Game](Game.md) (15), [Money](Money.md) (15), [PagePictures](PagePictures.md) (14), [Borrowing](Borrowing.md) (12), [GamePrefs](GamePrefs.md) (10), [BuildCard](BuildCard.md) (8), [FinancesScreen](FinancesScreen.md) (7), [Auction](Auction.md) (7), [MoneyAudit](MoneyAudit.md) (7), [FollowBench](FollowBench.md) (6), [Frame](Frame.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (6), [Kept](Kept.md) (6), [BookDesk](BookDesk.md) (6), [CityCalendar](CityCalendar.md) (5), [BorrowBench](BorrowBench.md) (5), [Debt](Debt.md) (4), [Rollover](Rollover.md) (4), [Pieces](Pieces.md) (3), [BorrowCheck](BorrowCheck.md) (3), [LongPlaytest](LongPlaytest.md) (2), [FinanceFigures](FinanceFigures.md) (2), [KeptBench](KeptBench.md) (2), [Buyback](Buyback.md) (2), [FinanceSheets](FinanceSheets.md) (2), [ShortTermTBill](ShortTermTBill.md) (2), [GameFiles](GameFiles.md) (1), [BuildScreen](BuildScreen.md) (1)... and 4 more

**Used by (1):** [UiSteadyCheck](UiSteadyCheck.md)

## Sections

| line | section |
|---:|---|
| 238 | · UX27: the doors drawn to UX14's mock-01 |

## Fields (state)

| line | field | says |
|---:|---|---|
| 82 | `final PrintStream out` |  |
| 83 | `int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 925 | **type** `public final class ConsoleBench` | The bottom console in the real window, read and pressed for UiSteadyCheck (UX14). |
| 35 | 1 | `private ConsoleBench()` |  |
| 38 | 42 | `public static int run(Game walk, PrintStream out) throws Exception` | The console's sections; the focused run uses the same fixture and assertions as the whole walk. |
| 81 | 9 | **type** `private static final class Checks` |  |
| 84 | 1 | `Checks(PrintStream out)` _(in ConsoleBench.Checks)_ |  |
| 85 | 4 | `void that(String label, boolean ok)` _(in ConsoleBench.Checks)_ |  |
| 91 | 1 | **type** `private interface Work` |  |
| 91 | 1 | `void run() throws Exception` _(in ConsoleBench.Work)_ |  |
| 93 | 7 | `private static void section(Checks checks, String name, Work work)` |  |
| 102 | 10 | `private static void settle(FrameBench bench) throws Exception` | Let the same pulses that lay the real window finish; no private drawing shortcut. |
| 113 | 1 | `private static BottomConsole console(FrameBench bench)` |  |
| 115 | 15 | `private static void click(FrameBench bench, Supplier<Node> node) throws Exception` |  |
| 132 | 10 | `private static Node control(Node root, String text)` | Labels are found as the player reads them; a setting's words can stand inside its clickable cell. |
| 143 | 4 | `private static boolean actionable(Node node)` |  |
| 148 | 3 | `private static void press(FrameBench bench, Supplier<Node> root, String text) throws Exception` |  |
| 153 | 3 | `private static Node named(Node root, String words)` | An icon button is found as a reader of the screen finds it, by the words it is named with (UX27: the chooser, a card's close). |
| 157 | 3 | `private static void pressNamed(FrameBench bench, Supplier<Node> root, String words) throws Exception` |  |
| 161 | 9 | `private static void enter(FrameBench bench, Supplier<TextField> field, String text) throws Exception` |  |
| 171 | 4 | `private static TextField entry(Node root, String prompt)` |  |
| 176 | 4 | `private static boolean clear(double[] a, double[] b)` |  |
| 181 | 5 | `private static List<Node> nodes(Node root)` |  |
| 187 | 5 | `private static boolean same(double[] before, double[] after)` |  |
| 193 | 44 | `private static void layout(FrameBench bench, Checks checks) throws Exception` |  |

### UX27: the doors drawn to UX14's mock-01 (lines 238-958)

| line | len | member | says |
|---:|---:|---|---|
| 241 | 51 | `private static void doors(FrameBench bench, Checks checks) throws Exception` | The doors are one size on one line, clear of the window's foot, and answer the pointer and the press, then rest again. |
| 298 | 41 | `private static void inset(FrameBench bench, Checks checks) throws Exception` | No word or door within PAD of an edge (Jerus, 2026-12-03: "some words are right on the edge, and sometimes outside, which is unprofessional"): at 1920 and the laptop's 1536, the wings as they open, folded, each card, ... |
| 340 | 5 | `private static void clean(FrameBench bench, Checks checks, String what) throws Exception` |  |
| 347 | 9 | `private static boolean pushed(BottomConsole c, String words, double dy)` | The check finds the label with these words once it is moved by dy, and nothing once it is back. |
| 358 | 4 | `private static List<StackPane> squares(BottomConsole c)` | The quick-build tiles' squares, as the left wing shows them: each carries its building's look. |
| 364 | 11 | `private static boolean answers(Node hand, Node painted) throws ReflectiveOperationException` | A control's look at rest, under the pointer and pressed, read off the node its dress paints; then at rest again. |
| 376 | 5 | `private static void pressed(Node n, boolean on) throws ReflectiveOperationException` |  |
| 382 | 18 | `private static boolean laptopFigures(BottomConsole console)` |  |
| 401 | 4 | `private static boolean within(double[] inner, double[] outer)` |  |
| 406 | 75 | `private static void figures(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 482 | 61 | `private static void checkFigures(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 545 | 13 | `private static void fresh(FrameBench bench, Checks checks, String what) throws Exception` | A new pool's draw is compared as the player sees it, including its controls' geometry and state. |
| 561 | 5 | `private static boolean pieceReads(List<String> shown, String head, List<String> lines)` | Whether a piece of the debt card headed {@code head} reads {@code lines} in this order after its head, as its cells read them (each a caption, its figure and its note), within the piece's own dozen and a half texts. |
| 567 | 5 | `private static List<String> words(Node root)` |  |
| 573 | 4 | `private static double[] scrollReading(BottomConsole console)` |  |
| 578 | 10 | `private static List<String> snapshot(Node root)` |  |
| 589 | 58 | `private static void actions(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 649 | 64 | `private static void quickBuild(Checks checks) throws Exception` | The two real controls order one on identical played towns; no funded quote or building law is copied here. |
| 714 | 1 | **type** `private record BuildOrder(double cash, long yours, long[] queue)` |  |
| 716 | 3 | `private static BuildOrder buildOrder(Game city, BuildingsTemplate t)` |  |
| 721 | 24 | `private static Game moneyFixture(String label) throws Exception` | Reuse BorrowCheck's bidders and town rather than copying how a bank is given room. |
| 746 | 1 | **type** `private record Books(double cash, double debt, double face, double receipt, double buyFace, double buyPaid,...` |  |
| 748 | 7 | `private static void money(Checks checks) throws Exception` |  |
| 756 | 1 | `private static boolean cent(double a, double b)` |  |
| 758 | 113 | `private static Books book(boolean console, Checks checks) throws Exception` |  |
| 873 | 15 | `private static void nonzeroRatio(Game city, FrameBench bench, Checks checks, String at) throws Exception` | The real issue causes nonzero debt; the wing must follow its public ratio through the partial buyback too. |
| 889 | 12 | `private static void picture(FrameBench bench, String suffix) throws Exception` |  |
| 903 | 28 | `private static void discountBill(Checks checks) throws Exception` | A separate display fixture: a bill really sold at discount, with no coupon and a positive booked yield. |
| 933 | 25 | `private static void beforePicture(FrameBench bench) throws Exception` | The same city's visual before: only UX14's added layers are temporarily put away, no earlier build claimed. |

