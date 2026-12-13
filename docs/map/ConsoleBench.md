# ConsoleBench.java - 1,344 lines · 61 methods · 0 constants · interface

`ham/citybuildersim/ui/ConsoleBench.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The bottom console in the real window, read and pressed for UiSteadyCheck (UX14).
> WHY. The wings must keep the map and the page's place, which a console on a scene of its own cannot prove.

**Uses:** [BottomConsole](BottomConsole.md) (66), [FrameBench](FrameBench.md) (52), [Frame](Frame.md) (41), [Game](Game.md) (23), [PagePictures](PagePictures.md) (18), [Money](Money.md) (16), [Borrowing](Borrowing.md) (12), [Debt](Debt.md) (11), [GamePrefs](GamePrefs.md) (10), [FinancesScreen](FinancesScreen.md) (9), [Rollover](Rollover.md) (9), [BuildCard](BuildCard.md) (8), [CityCalendar](CityCalendar.md) (7), [Auction](Auction.md) (7), [MoneyAudit](MoneyAudit.md) (7), [FollowBench](FollowBench.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (6), [Kept](Kept.md) (6), [ShortTermTBill](ShortTermTBill.md) (6), [BookDesk](BookDesk.md) (6), [BorrowBench](BorrowBench.md) (5), [ConstructionScreen](ConstructionScreen.md) (4), [Pieces](Pieces.md) (3), [BorrowCheck](BorrowCheck.md) (3), [LongPlaytest](LongPlaytest.md) (2), [FinanceFigures](FinanceFigures.md) (2), [KeptBench](KeptBench.md) (2), [KeptScrollReading](KeptScrollReading.md) (2), [Buyback](Buyback.md) (2), [FinanceSheets](FinanceSheets.md) (2)... and 9 more

**Used by (1):** [UiSteadyCheck](UiSteadyCheck.md)

## Sections

| line | section |
|---:|---|
| 263 | · UX27: the doors drawn to UX14's mock-01 |

## Fields (state)

| line | field | says |
|---:|---|---|
| 88 | `final PrintStream out` |  |
| 89 | `int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 35 | 1310 | **type** `public final class ConsoleBench` | The bottom console in the real window, read and pressed for UiSteadyCheck (UX14). |
| 36 | 1 | `private ConsoleBench()` |  |
| 39 | 47 | `public static int run(Game walk, PrintStream out) throws Exception` | The console's sections; the focused run uses the same fixture and assertions as the whole walk. |
| 87 | 9 | **type** `private static final class Checks` |  |
| 90 | 1 | `Checks(PrintStream out)` _(in ConsoleBench.Checks)_ |  |
| 91 | 4 | `void that(String label, boolean ok)` _(in ConsoleBench.Checks)_ |  |
| 97 | 1 | **type** `private interface Work` |  |
| 97 | 1 | `void run() throws Exception` _(in ConsoleBench.Work)_ |  |
| 99 | 7 | `private static void section(Checks checks, String name, Work work)` |  |
| 108 | 10 | `private static void settle(FrameBench bench) throws Exception` | Let the same pulses that lay the real window finish; no private drawing shortcut. |
| 120 | 17 | `private static void postLayout(FrameBench bench) throws Exception` | Observe a real Scene post-layout pulse, including repacking draws the frame makes during layout. |
| 138 | 1 | `private static BottomConsole console(FrameBench bench)` |  |
| 140 | 15 | `private static void click(FrameBench bench, Supplier<Node> node) throws Exception` |  |
| 157 | 10 | `private static Node control(Node root, String text)` | Labels are found as the player reads them; a setting's words can stand inside its clickable cell. |
| 168 | 4 | `private static boolean actionable(Node node)` |  |
| 173 | 3 | `private static void press(FrameBench bench, Supplier<Node> root, String text) throws Exception` |  |
| 178 | 3 | `private static Node named(Node root, String words)` | An icon button is found as a reader of the screen finds it, by the words it is named with (UX27: the chooser, a card's close). |
| 182 | 3 | `private static void pressNamed(FrameBench bench, Supplier<Node> root, String words) throws Exception` |  |
| 186 | 9 | `private static void enter(FrameBench bench, Supplier<TextField> field, String text) throws Exception` |  |
| 196 | 4 | `private static TextField entry(Node root, String prompt)` |  |
| 201 | 4 | `private static boolean clear(double[] a, double[] b)` |  |
| 206 | 5 | `private static List<Node> nodes(Node root)` |  |
| 212 | 5 | `private static boolean same(double[] before, double[] after)` |  |
| 218 | 44 | `private static void layout(FrameBench bench, Checks checks) throws Exception` |  |

### UX27: the doors drawn to UX14's mock-01 (lines 263-1344)

| line | len | member | says |
|---:|---:|---|---|
| 266 | 51 | `private static void doors(FrameBench bench, Checks checks) throws Exception` | The doors are one size on one line, clear of the window's foot, and answer the pointer and the press, then rest again. |
| 323 | 41 | `private static void inset(FrameBench bench, Checks checks) throws Exception` | No word or door within PAD of an edge (Jerus, 2026-12-03: "some words are right on the edge, and sometimes outside, which is unprofessional"): at 1920 and the laptop's 1536, the wings as they open, folded, each card, ... |
| 365 | 5 | `private static void clean(FrameBench bench, Checks checks, String what) throws Exception` |  |
| 372 | 9 | `private static boolean pushed(BottomConsole c, String words, double dy)` | The check finds the label with these words once it is moved by dy, and nothing once it is back. |
| 383 | 4 | `private static List<StackPane> squares(BottomConsole c)` | The quick-build tiles' squares, as the left wing shows them: each carries its building's look. |
| 389 | 11 | `private static boolean answers(Node hand, Node painted) throws ReflectiveOperationException` | A control's look at rest, under the pointer and pressed, read off the node its dress paints; then at rest again. |
| 401 | 5 | `private static void pressed(Node n, boolean on) throws ReflectiveOperationException` |  |
| 407 | 18 | `private static boolean laptopFigures(BottomConsole console)` |  |
| 426 | 4 | `private static boolean within(double[] inner, double[] outer)` |  |
| 431 | 75 | `private static void figures(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 507 | 61 | `private static void checkFigures(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 570 | 13 | `private static void fresh(FrameBench bench, Checks checks, String what) throws Exception` | A new pool's draw is compared as the player sees it, including its controls' geometry and state. |
| 586 | 5 | `private static boolean pieceReads(List<String> shown, String head, List<String> lines)` | Whether a piece of the debt card headed {@code head} reads {@code lines} in this order after its head, as its cells read them (each a caption, its figure and its note), within the piece's own dozen and a half texts. |
| 592 | 5 | `private static List<String> words(Node root)` |  |
| 598 | 4 | `private static double[] scrollReading(BottomConsole console)` |  |
| 604 | 91 | `private static void places(Game game, FrameBench bench, Checks checks) throws Exception` | A card arrives at its heading; the two sibling logs keep a reader across their real redraw. |
| 697 | 30 | `private static void repeatedArrivals(FrameBench bench, Checks checks) throws Exception` | An arrival remains an arrival when another draw or the panel's repacking precedes its first layout. |
| 728 | 9 | `private static void debtArrival(FrameBench bench, Checks checks, String at) throws Exception` |  |
| 739 | 60 | `private static void quietDebtCountdown(Game game, FrameBench bench, Checks checks) throws Exception` | Equal issue-yield notes leave the changing countdown as the first unique mark on its visible line. |
| 801 | 34 | `private static void debtFoot(Game game, FrameBench bench, Checks checks) throws Exception` | The same debt card gains a longer real rollover plan beneath a reader already at its foot. |
| 837 | 40 | `private static void firstOverflowLogs(Game game, FrameBench bench, Checks checks, ScrollPane[] capped) throws Exception` | Cross from fitting to overflowing content, where an unchanged capped run cannot conceal a lost hold. |
| 879 | 55 | `private static void quietLogAge(Game game, FrameBench bench, Checks checks) throws Exception` | A unique relative age can become another entry's words without any row being inserted or removed. |
| 935 | 3 | `private static Node logWord(ScrollPane pane, String text)` |  |
| 939 | 1 | `private static double wordTop(Node word)` |  |
| 941 | 1 | **type** `private record LogPlace(ScrollPane pane, Node content, KeptScrollReading reading, int count, double height,...` |  |
| 943 | 4 | `private static LogPlace logPlace(ScrollPane pane, int count)` |  |
| 948 | 4 | `private static void logEntry(Game game, int n)` |  |
| 953 | 4 | `private static ScrollPane constructionLog(FrameBench bench, String prefix)` |  |
| 958 | 5 | `private static boolean inside(ScrollPane pane, Node word)` |  |
| 964 | 10 | `private static List<String> snapshot(Node root)` |  |
| 975 | 58 | `private static void actions(Game game, FrameBench bench, Checks checks) throws Exception` |  |
| 1035 | 64 | `private static void quickBuild(Checks checks) throws Exception` | The two real controls order one on identical played towns; no funded quote or building law is copied here. |
| 1100 | 1 | **type** `private record BuildOrder(double cash, long yours, long[] queue)` |  |
| 1102 | 3 | `private static BuildOrder buildOrder(Game city, BuildingsTemplate t)` |  |
| 1107 | 24 | `private static Game moneyFixture(String label) throws Exception` | Reuse BorrowCheck's bidders and town rather than copying how a bank is given room. |
| 1132 | 1 | **type** `private record Books(double cash, double debt, double face, double receipt, double buyFace, double buyPaid,...` |  |
| 1134 | 7 | `private static void money(Checks checks) throws Exception` |  |
| 1142 | 1 | `private static boolean cent(double a, double b)` |  |
| 1144 | 113 | `private static Books book(boolean console, Checks checks) throws Exception` |  |
| 1259 | 15 | `private static void nonzeroRatio(Game city, FrameBench bench, Checks checks, String at) throws Exception` | The real issue causes nonzero debt; the wing must follow its public ratio through the partial buyback too. |
| 1275 | 12 | `private static void picture(FrameBench bench, String suffix) throws Exception` |  |
| 1289 | 28 | `private static void discountBill(Checks checks) throws Exception` | A separate display fixture: a bill really sold at discount, with no coupon and a positive booked yield. |
| 1319 | 25 | `private static void beforePicture(FrameBench bench) throws Exception` | The same city's visual before: only UX14's added layers are temporarily put away, no earlier build claimed. |

