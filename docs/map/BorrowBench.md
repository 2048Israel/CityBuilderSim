# BorrowBench.java - 1,617 lines · 205 methods · 1 constants · interface

`ham/citybuildersim/ui/BorrowBench.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map,
> read as the player reads them - the words on show - and pressed as the player presses them.
> 
> <p>WHY. BorrowCheck proves the model behind the screen; nothing proved that what the screen writes is that model's, or that a press on
> its tiles asks for what the tile says. This is FrameBench's window with the two surfaces' readings: their words in order, the press
> that finds a word and clicks what it stands on, and the words a quote must be written with, made from a quote the harness strikes
> itself.

**Uses:** [FrameBench](FrameBench.md) (26), [BorrowScreen](BorrowScreen.md) (22), [PagePictures](PagePictures.md) (18), [PolicyScreen](PolicyScreen.md) (17), [FundScreen](FundScreen.md) (12), [Borrowing](Borrowing.md) (11), [Pieces](Pieces.md) (11), [Money](Money.md) (8), [DebtQuote](DebtQuote.md) (7), [FinancesScreen](FinancesScreen.md) (6), [TradeScreen](TradeScreen.md) (6), [UserInterface](UserInterface.md) (5), [Debt](Debt.md) (4), [Kept](Kept.md) (4), [BuildScreen](BuildScreen.md) (2), [Game](Game.md) (1), [FollowBench](FollowBench.md) (1), [MoneyDraft](MoneyDraft.md) (1), [Auction](Auction.md) (1), [BankScreen](BankScreen.md) (1), [FundLedger](FundLedger.md) (1), [CentralBankScreen](CentralBankScreen.md) (1), [KeptBench](KeptBench.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [BuildingType](BuildingType.md) (1)

**Used by (6):** [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [SingleEdgesBench](SingleEdgesBench.md), [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 68 | · the ways in |
| 92 | · what is on show |
| 175 | · the hand |
| 433 | · A REFORM UNDER A HELD PRESS (REV-CUR1 delta 3, A, 2026-12-14) |
| 822 | · a sum put back after a reform (REV-CUR1 delta 4) |
| 854 | · the press sweep (REV-CUR1 delta 5): every money control held across a reform, in each of holding()'s ways |
| 948 | · a draft kept across a reform, the page opened again (MKT1's review, delta 6) |
| 961 | · the bank's offer and the call (REV-CUR1 delta 6, 4 and 5) |
| 1109 | · a press whose release was lost, and a box edited across a reform (REV-CUR1 delta 6, 2 and 3) |
| 1547 | · what a choice is called, and what a quote must be written with |

## Enum constants

| line | constant | says |
|---:|---|---|
| 31 | `BorrowBench.On.PANEL` |  |
| 31 | `BorrowBench.On.WIDE` |  |
| 31 | `BorrowBench.On.TICKET` |  |
| 585 | `BorrowBench.Hold.MOUSE` |  |
| 585 | `BorrowBench.Hold.SPACE` |  |
| 585 | `BorrowBench.Hold.KEYS` |  |
| 585 | `BorrowBench.Hold.SECOND` |  |
| 585 | `BorrowBench.Hold.RIGHT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 587 | `BorrowBench.Hold.CROSSING` | `List.of(MOUSE, SPACE, KEYS, SECOND)` | The ways a press of the hand's own button crosses a reform: RIGHT is swept apart, on what hears the other button. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `public final FrameBench frame` | The window the surfaces stand in. |
| 35 | `private final UserInterface ui` |  |
| 253 | `private Button held` |  |
| 285 | `static javafx.scene.input.MouseButton handButton` | The button the hand presses: the primary, the other alone while a RIGHT hold is under way (REV-CUR1 delta 7, 1). |
| 590 | `private Hold holding` |  |
| 591 | `private Runnable reformNow, between` |  |
| 593 | `private java.util.function.Supplier<Node> lastFind` | What finds the control the last hold pressed, on the page as it stands (freshPressPasses()). |
| 595 | `private Node holdingDown` | The node the hand is on in the hold under way (crossReform()), and whether, a button, it stood armed once the reform had landed. |
| 596 | `private Boolean armedAtReform` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 1590 | **type** `public final class BorrowBench` | The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map, read as the player reads them - the words on show - and pressed as the player presses ... |
| 31 | 1 | **type** `public enum On` | Where a quote is read and a choice pressed: the page in the panel (its quote docked over the map), the page wide, the ticket. |
| 37 | 4 | `public BorrowBench(Game g) throws Exception` |  |
| 42 | 1 | `private static<T> T fx(Callable<T> c) throws Exception` |  |
| 45 | 11 | `private void settle() throws Exception` | Two pulses and their layout: enough for a draw, the window's own arrival left out (FrameBench.act()). |
| 57 | 4 | `private void act(Runnable r) throws Exception` |  |
| 63 | 1 | `public void behind(Runnable r) throws Exception` | A change to the model with no draw after it, as a skip leaves the city before a page is opened by hand. |
| 66 | 1 | `public void openBare() throws Exception` | Borrow drawn by its own screen alone, no redraw of the window around it (the frame's widening is one): a tab opened by hand. |

### the ways in (lines 68-91)

| line | len | member | says |
|---:|---:|---|---|
| 71 | 13 | `public void open(On on) throws Exception` | A surface opened: Finances > Borrow as the rail's pages open, in the panel or wide; the ticket by the method the console calls. |
| 86 | 5 | `public void hub() throws Exception` | Finances' hub. |

### what is on show (lines 92-174)

| line | len | member | says |
|---:|---:|---|---|
| 94 | 1 | `private Node root(On on)` |  |
| 96 | 1 | `private Node quoteRoot(On on)` |  |
| 98 | 5 | `private static List<String> words(Node n)` |  |
| 105 | 1 | `public List<String> says(On on) throws Exception` | The words on a surface, in order: the page's controls, or the ticket whole. |
| 108 | 1 | `public List<String> quoteSays(On on) throws Exception` | The words of its quote, in order: the dock's, the wide page's, the ticket's. |
| 111 | 1 | `public String amount(On on) throws Exception` | What the amount's box holds on a surface; null with no box. |
| 113 | 5 | `private TextField field(On on)` |  |
| 120 | 1 | `public Borrowing.Ask ask() throws Exception` | The ask as the screen holds it. |
| 123 | 3 | `public DebtQuote shown() throws Exception` | The quote on show, as the last draw struck it; null for none. |
| 128 | 1 | `public boolean more() throws Exception` | Whether More stands open on the page. |
| 131 | 1 | `public double[] ticketBox() throws Exception` | The ticket's box in the scene, {x, y, width, height}; null while it is not shown. |
| 134 | 1 | `public double[] dockBox() throws Exception` | ...the docked quote's. |
| 137 | 1 | `public double[] needsBox() throws Exception` | ...the needs bar's. |
| 140 | 3 | `public double[] buttonBox(On on) throws Exception` | ...a surface's button's. |
| 145 | 14 | `public List<String> cut(On on) throws Exception` | The words a surface and its quote cannot show whole: cut short with either ellipsis, or emptied. |
| 161 | 4 | `static boolean cut(Labeled l, javafx.scene.text.Text drawn)` | Whether the skin draws less than the control's words. |
| 167 | 1 | `public boolean ticketOut() throws Exception` | Whether the ticket is out over the map. |
| 170 | 1 | `public double toastsLifted() throws Exception` | How far the toasts stand lifted over the stage's foot. |
| 173 | 1 | `public double consoleLift() throws Exception` | How far the console lifts the toasts where it reaches their corner (0 where it does not; UXE1): what they stand over with the ticket closed. |

### the hand (lines 175-432)

| line | len | member | says |
|---:|---:|---|---|
| 178 | 7 | `public void press(On on, String says) throws Exception` | What carries these words pressed as the mouse presses it: the node on the surface that says them and has a hand, or stands on one - the last, as the amount names its money too. |
| 187 | 1 | `public boolean pressable(On on, String says) throws Exception` | Whether those words stand on something that can be pressed: a choice not on offer has no hand. |
| 189 | 10 | `private static List<Node> hands(Node root, String says)` |  |
| 201 | 9 | `public boolean borrow(On on) throws Exception` | Borrow pressed on a surface: its button, as a click fires it. |
| 211 | 8 | `private Button button(On on)` |  |
| 221 | 1 | `public boolean canBorrow(On on) throws Exception` | Whether a surface's button can be pressed now; false with none. |
| 224 | 8 | `public long waitForButton(On on, long most) throws Exception` | A surface's button waited for until it can be pressed, its beat over: how long that took (ms), or -1 past `most`. |
| 234 | 1 | `public static String typedWords()` | What a press that booked nothing says, when it took an amount typed; how long the button is off after one (ms). |
| 235 | 1 | `public static double idleMs()` |  |
| 238 | 1 | `public static String movedWords(DebtQuote shown, DebtQuote booked)` | What a surface says of a sale booked at another quote than the one pressed. |
| 241 | 8 | `public void clock(double speed) throws Exception` | The clock run at a speed of the ladder, or stopped at 0. |
| 251 | 1 | `public static double topSpeed()` | The clock's fastest rung. |
| 256 | 8 | `public DebtQuote handDown(On on) throws Exception` | The mouse put down on a surface's button, as it is drawn: what the press will book, or null where it is off. |
| 266 | 9 | `public boolean handUp() throws Exception` | ...and let go, on the same button: whether it booked - the amount asked is spent. |
| 276 | 1 | `public static String money(double thousands)` |  |
| 279 | 1 | `public static String owedWords()` | What the strip says of the debt it names. |
| 282 | 1 | `public static String speed(double speed)` | A speed as the harness writes it, "50x". |
| 287 | 6 | `static javafx.scene.input.MouseEvent hand(Node n, javafx.event.EventType<javafx.scene.input.MouseEvent> type, boolean down)` |  |
| 295 | 7 | `public List<Node> nodes(On on) throws Exception` | Every node a surface's quote - and the ticket whole - is drawn on, as they stand. |
| 304 | 1 | `public static String name(Node n)` | A node's kind and what it says, for a check's words. |
| 307 | 7 | `public void typeOnly(On on, String words) throws Exception` | An amount typed in a surface's box, and left there: no Enter. |
| 319 | 13 | `public boolean borrowAfter(On on, Runnable between) throws Exception` | Borrow pressed as it was drawn, after `between` has run and before any draw - the button's hand on a city that moved under it -, and again at once, as a hand's second click lands. |
| 334 | 8 | `public void type(On on, String words) throws Exception` | An amount typed in a surface's box and Enter pressed. |
| 344 | 13 | `public void set(Borrowing.Ask ask) throws Exception` | The ask set to the last bit by the screen's own picks, and the surface on show drawn. |
| 359 | 1 | `public void amount(double thousands) throws Exception` | The amount set to the last bit, the choices as they stand: no box can write it. |
| 362 | 1 | `public void cap(Auction.Cap cap) throws Exception` | The highest yield the player takes, set as the cap's chips set it. |
| 365 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand, and the window drawn: a month, a window shut. |
| 368 | 15 | `public void draft(double thousands) throws Exception` | The money typed and not yet sent, as a hand leaves it (REV-CUR1 13, delta 2 4): a Borrow ask and its typing, a Trade amount, a staged Policy lever, the fund's transfer, ticket and loans, and a buyback's face and limit. |
| 385 | 2 | **type** `public record Drafts(double ask, String typed, String refused, double exchange, boolean staged, double fund...` | What is left of it: the ask, the typing, the refusal under the box, the Trade amount, whether a lever stands staged, the fund's transfer, ticket and loans, and the buyback's face and limit as typed. |
| 388 | 5 | `public Drafts drafts() throws Exception` |  |
| 399 | 33 | `public double[] holdPegFoot(double speed, long ms) throws Exception` | Policy's currency page with the peg staged a step weaker than it stands (REV-CUR1 delta 2, 5), the foot's apply button held down while the clock runs at this speed for this long, then let go as the pointer does (press... |

### A REFORM UNDER A HELD PRESS (REV-CUR1 delta 3, A, 2026-12-14) (lines 433-821)

| line | len | member | says |
|---:|---:|---|---|
| 436 | 3 | `public void bookBuyback(ham.citybuildersim.Debt line) throws Exception` | The book's buyback ticket on a line, in the panel, all on offer asked. |
| 441 | 3 | `public void consoleBuyback(ham.citybuildersim.Debt line) throws Exception` | ...or the console's buyback form on it, over the map. |
| 449 | 17 | `public String fundAtReview(double amount) throws Exception` | The first security the market lists whose ticket, at its review buying this much, can place it (a month of the fund's own rule can fill a company to its cap): its key, or null where none can. |
| 468 | 11 | `public String fundButtons() throws Exception` | The fund ticket's action buttons on the stage, each its words and whether it is on show, for a check's words. |
| 481 | 1 | `public int fundWaiting() throws Exception` | The orders the fund waits to place at its next step. |
| 484 | 1 | `public void currencyPage() throws Exception` | Policy's currency page, where the peg's steps are. |
| 487 | 1 | `public boolean pegStaged() throws Exception` | Whether a peg stands staged. |
| 490 | 8 | `public void typeFace(String words) throws Exception` | The buyback's face typed in its box on the book's ticket, the box keeping the focus: no Enter. |
| 500 | 1 | `public boolean faceFocused() throws Exception` | That box as it stands: whether it has the focus, and what it says. |
| 501 | 1 | `public String faceBox() throws Exception` |  |
| 503 | 1 | `private static boolean buyBack(Node n)` |  |
| 504 | 1 | `private static boolean placeIt(Node n)` |  |
| 505 | 1 | `private static boolean pegStep(Node n)` |  |
| 507 | 1 | `private Node book()` |  |
| 508 | 1 | `private Node scene()` |  |
| 511 | 1 | `private Node[] roots()` | Every root the window draws a page in, searched where no root is named: the scene, the dock, the sheet, the ticket and the menu. |
| 514 | 1 | `public int[] holdBookBuyBack() throws Exception` | Each held press: the book's Buy back, the console's, the fund's Place it, and the peg's devalue step; null where it is not on show, else the money's epoch at the press, once the reform crossed under the hand, and at t... |
| 515 | 1 | `public int[] holdConsoleBuyBack() throws Exception` |  |
| 516 | 1 | `public int[] holdPlaceIt() throws Exception` |  |
| 517 | 1 | `public int[] holdPegStep() throws Exception` |  |
| 520 | 1 | `public boolean placeIt() throws Exception` | The same presses in the money they were drawn in, as a click: whether one was on show. |
| 521 | 1 | `public boolean pegStep() throws Exception` |  |
| 528 | 20 | `private void untilReformed(int from, int tries) throws Exception` | The clock run at its top speed until the money's epoch moves from `from` (a reform the harness armed), `tries` looks of 25 ms at most, and stopped in the pulse the reform's month lands in: a timer started after the wi... |
| 550 | 6 | `public int[] runToReform() throws Exception` | The clock run at its top speed until the money's epoch moves (a reform the harness armed), and stopped: the epoch before and after. |
| 557 | 7 | `private Node first(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which)` |  |
| 565 | 12 | `private boolean pressOn(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) throws Exception` |  |
| 584 | 5 | **type** `public enum Hold` | How a held press crosses its reform (REV-CUR1 delta 5): the mouse alone; Space pressed and let go with the hand still down, the clock stopped and the page drawn again under it; and an arrow pressed and let go mid-hold... |
| 602 | 1 | `public Boolean armedAtReform()` | Whether the button the last hold pressed stood armed once the reform had landed under the hand, before the release (REV-CUR1 delta 6, A: a reform cancels every live press, and a button let go stands up); null where it... |
| 608 | 5 | `public void holding(Hold h, Runnable reformNow, Runnable between)` | The way the holds that follow cross their reform; `reformNow`, run where the press holds the clock (HOLDS_CLOCK: no month lands under it), lands the reform at once; `between`, if any, runs once the reform has landed, ... |
| 619 | 29 | `private int[] holdAcrossReform(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) throws Exception` | The mouse put down on the first node on show that answers, the reform landed (the clock run at its top speed until the money's epoch moves, a reform the harness armed for the next month; at once where the press holds ... |
| 650 | 6 | `private void down(Node n)` | The mouse down on `n` as the pointer puts it, the focus to it where it takes focus (else off any box); in KEYS, an arrow then pressed and let go. |
| 658 | 4 | `private void arrow()` | RIGHT pressed and let go at the focus, as the keyboard sends it: the scene takes the press for the clock's speed, the release goes on to the focus. |
| 663 | 5 | `private void key(javafx.event.EventType<javafx.scene.input.KeyEvent> type, javafx.scene.input.KeyCode code)` |  |
| 670 | 20 | `private int crossReform(int from, boolean holds) throws Exception` | The reform landed with the hand down: at once where the press holds the clock, else the clock at its top speed until the money's epoch moves. |
| 695 | 10 | `private void beforeRelease(Node at, List<Node> stood)` | Just before the release, the hand still down: MOUSE and RIGHT stop the clock; SPACE, KEYS and SECOND press and let go Space at the focus (the clock stops, the page is drawn again under the hand); SECOND then clicks th... |
| 710 | 14 | `static void second(Node pressed, List<Node> stoodIn)` | The other button pressed, let go and clicked with the first still down (REV-CUR1 delta 6, 1), where JavaFX sends them while a press is in progress: to the node pressed while it is on show, else to the nearest it stood... |
| 729 | 18 | `static boolean passes(Node n)` | `n` pressed afresh as the pointer presses it (pressed, released, clicked), a bench filter on it - added after the page's own, it hears them last - taking each there so that nothing runs: whether all three reached it u... |
| 752 | 8 | `public Boolean freshPressPasses() throws Exception` | The control the last hold pressed, found again on the page as it stands, pressed afresh (passes()): whether the press, its release and its click reach it (REV-CUR1 delta 6: every control works normally after a reform)... |
| 766 | 26 | `public boolean pressAfresh() throws Exception` | The control the last hold pressed, found again on the page as it stands, pressed afresh by the mouse and let go on it a moment later (a dial's thumb dragged two steps between): what a press does once a reform is over ... |
| 798 | 10 | `static void release(Node pressed, List<Node> stoodIn, boolean click)` | The release of a press on `pressed`, and the click the scene makes of it (`click`), where JavaFX 21 sends them (REV-CUR1 delta 6, 7): to it while it is on show, else to the nearest node it stood in at the press that s... |
| 810 | 5 | `static List<Node> stoodIn(Node n)` | The nodes `n` stands in as a press takes it, nearest first. |
| 817 | 4 | `private static boolean holdsClock(Node n)` | Whether the press on `n` holds the clock (UserInterface.HOLDS_CLOCK on it or what it stands on). |

### a sum put back after a reform (REV-CUR1 delta 4) (lines 822-853)

| line | len | member | says |
|---:|---:|---|---|
| 829 | 1 | `public int[] holdPreset() throws Exception` | Each press that puts a sum back, held while the next month's reform lands and let go on the page drawn before it: Borrow's "a month's spending" preset, the fund ticket's "by quantity" and "by amount", its "Pay in" lin... |
| 830 | 1 | `public int[] holdByQuantity() throws Exception` |  |
| 831 | 1 | `public int[] holdByAmount() throws Exception` |  |
| 832 | 1 | `public int[] holdPayIn() throws Exception` |  |
| 833 | 1 | `public int[] holdVaultStep() throws Exception` |  |
| 835 | 1 | `public boolean pressPreset() throws Exception` | The same presses let go at once, in the money they were drawn in: whether each was on show. |
| 836 | 1 | `public boolean pressByAmount() throws Exception` |  |
| 837 | 1 | `public boolean pressPayIn() throws Exception` |  |
| 838 | 1 | `public boolean pressVaultStep() throws Exception` |  |
| 840 | 4 | `private static boolean monthPreset(Node n)` |  |
| 844 | 1 | `private static boolean byQuantity(Node n)` |  |
| 845 | 1 | `private static boolean byAmount(Node n)` |  |
| 846 | 4 | `private static boolean payInLink(Node n)` |  |
| 850 | 3 | `private static boolean vaultStep(Node n)` |  |

### the press sweep (REV-CUR1 delta 5): every money control held across a reform, in each of holding()'s ways (lines 854-947)

| line | len | member | says |
|---:|---:|---|---|
| 861 | 1 | `public int[] holdBorrow() throws Exception` | Borrow's button, the fund's Pay in and Draw out, its order of the bank's loans, the exchange's button, the peg's apply at the currency foot, the reform's Issue, a buyback's "a quarter" and the order ticket's first + s... |
| 862 | 1 | `public int[] holdFundPayIn() throws Exception` |  |
| 863 | 1 | `public int[] holdFundDrawOut() throws Exception` |  |
| 864 | 1 | `public int[] holdLoans() throws Exception` |  |
| 865 | 1 | `public int[] holdExchange() throws Exception` |  |
| 866 | 1 | `public int[] holdPegApply() throws Exception` |  |
| 867 | 1 | `public int[] holdIssueCurrency() throws Exception` |  |
| 868 | 1 | `public int[] holdQuarter() throws Exception` |  |
| 869 | 1 | `public int[] holdTicketStep() throws Exception` |  |
| 876 | 22 | `public double[] issueRestaged(double factor) throws Exception` | The Issue held while the page is drawn again under the hand with `factor` staged in place of the one it was pressed for, no reform between (Space or a month draws the page as it stands), then let go as the pointer doe... |
| 903 | 20 | `public Double issueAfterStrayKey(double factor) throws Exception` | A key pressed on the Issue and let go after the focus moved on (its release never comes back to the button), `factor` staged and the page drawn again, then the Issue clicked: null with no Issue on show, else the unit'... |
| 925 | 8 | `private Node ticketCard()` | The order ticket's own card: the nearest container of its button that holds a + step (the page has other + chips). |
| 934 | 4 | `public int[] holdExchangeChoose() throws Exception` | The exchange's button with nothing asked, which chooses an amount (Look.CHOOSE), held the same way. |
| 940 | 1 | `public boolean pressBorrow() throws Exception` | The same presses let go at once, in the money they were drawn in: whether each was on show. |
| 941 | 1 | `public boolean pressFundPayIn() throws Exception` |  |
| 942 | 1 | `public boolean pressExchange() throws Exception` |  |
| 943 | 1 | `public boolean pressIssueCurrency() throws Exception` |  |
| 946 | 1 | `public boolean pressHalf() throws Exception` | A buyback's "a half" pressed in its own money: part of the line asked. |

### a draft kept across a reform, the page opened again (MKT1's review, delta 6) (lines 948-960)

| line | len | member | says |
|---:|---:|---|---|
| 951 | 1 | `public void exchangePage() throws Exception` | The pages a draft is typed on, opened again with nothing typed: Trade's exchange, the fund's transfer, a security's ticket or the loans. |
| 952 | 1 | `public void fundRules() throws Exception` |  |
| 953 | 3 | `public void fundSecurity(String key) throws Exception` |  |
| 958 | 1 | `public boolean pressBookBuyBack() throws Exception` | The book's Buy back, and a go button by its words, pressed as a click presses them: whether one was on show. |
| 959 | 1 | `public boolean pressGo(String start) throws Exception` |  |

### the bank's offer and the call (REV-CUR1 delta 6, 4 and 5) (lines 961-1108)

| line | len | member | says |
|---:|---:|---|---|
| 964 | 1 | `public void bankCapital() throws Exception` | The commercial bank's Capital page, where its offer to the city stands. |
| 967 | 1 | `public boolean shown(java.util.function.Predicate<Node> which) throws Exception` | Whether a node answering `which` is on show. |
| 970 | 1 | `public int[] holdAny(java.util.function.Predicate<Node> which) throws Exception` | The first node on show answering `which` held across a reform, as the holds above. |
| 973 | 10 | `public List<String> buttonsSaying(String start) throws Exception` | What every button whose words start so says, "(held)" where it is disabled, "(not on show)" where it is not: what a fixture saw. |
| 985 | 3 | `public static java.util.function.Predicate<Node> buttonSays(String start)` | A live button whose words start so: the offer's "Accept", a callable line's "Call it". |
| 990 | 1 | `public void redrawHere()` | The window drawn again in place, on the FX thread: inside an action (watched()), as a handler that redraws its page. |
| 996 | 16 | `public List<String> watched(Runnable moves) throws Exception` | `moves` run by an action fired on the window's page, as a key fires a button (REV-CUR1 delta 7): what the watch set down for it (Kept.ungated()), what it had seen before cleared first. |
| 1017 | 14 | `public boolean loseRelease(javafx.scene.input.MouseButton button) throws Exception` | Button `button` put down on the page's root and let go off the window, so its release never reaches it (REV-CUR1 delta 7's gesture): whether the window holds the button down after. |
| 1036 | 18 | `public boolean loseKeyRelease(javafx.scene.input.KeyCode code) throws Exception` | Key `code` put down on the page as the game loses the focus to another program, which takes its release, and the focus back (REV-CUR1 delta 7's gesture): whether the window took the focus both ways. |
| 1056 | 15 | `public int keyGesture(javafx.scene.input.KeyCode code) throws Exception` | Key `code` pressed and let go on the page: the epoch of the gesture its press is delivered in (Kept.gesture()). |
| 1078 | 19 | `public boolean[] fundWorthAcrossMonth() throws Exception` | The fund's page on show, wide, and drawn with the clock stopped (a month a figure can follow), then a month run and the page drawn again, the reform the harness armed landing in it (REV-CUR1 delta 7, 12), read in the ... |
| 1099 | 6 | `public void stagePolicyRate() throws Exception` | The policy rate staged on the central bank's dials, a step up, beside whatever else is staged (REV-CUR1 delta 7, 11). |
| 1107 | 1 | `public boolean staged(String key) throws Exception` | Whether Policy holds `key` staged. |

### a press whose release was lost, and a box edited across a reform (REV-CUR1 delta 6, 2 and 3) (lines 1109-1546)

| line | len | member | says |
|---:|---:|---|---|
| 1111 | 1 | `private static boolean quarter(Node n)` |  |
| 1118 | 1 | `public boolean buyBackAfterLostRelease(ham.citybuildersim.Debt line, boolean focusLeaves) throws Exception` | The book's Buy back on a line, all of it asked, pressed and its release lost - heard by the window, not the button; where `focusLeaves`, the window's focus gone mid-press and back, the release never heard at all - the... |
| 1121 | 33 | `public boolean buyBackAfterLostRelease(ham.citybuildersim.Debt line, boolean focusLeaves, boolean fired) throws Exception` | ...Buy back pressed again by a real click, or, where `fired`, its action fired as a key fires it (REV-CUR1 delta 7, 3: the focus kept, the release lost). |
| 1156 | 8 | `private void focused(boolean on)` | The window's focus set, as the system sets it moving to another window and back. |
| 1169 | 33 | `public String[] editAcrossReform(java.util.function.Supplier<TextField> box) throws Exception` | A box held down with the mouse while the next month's reform lands (REV-CUR1 delta 6, 3), a digit typed before the release, then let go and Enter pressed: what the box says once the digit is in, and what it says after... |
| 1204 | 10 | `public String put(java.util.function.Supplier<TextField> box, String words) throws Exception` | `words` put in a box as typing puts them, the focus on it, no Enter: what it says then. |
| 1215 | 5 | `private static void digit(Node at, javafx.event.EventType<javafx.scene.input.KeyEvent> type)` |  |
| 1225 | 28 | `public String[] heldKeyAcrossReform(java.util.function.Supplier<TextField> box) throws Exception` | A digit key pressed in a box and held while the next month's reform lands, its repeats coming after, then let go (REV-CUR1 delta 6, A): what the box says as the reform drew it, and after the repeats. |
| 1258 | 23 | `public boolean[] rightClickFloor() throws Exception` | Policy's wage floor dial clicked with the other button alone on its track, far from its thumb (REV-CUR1 delta 6, 1): whether a floor stands staged after, and whether the thumb moved; null with no dial. |
| 1283 | 1 | `public TextField borrowBox()` | Borrow's amount box on the page, and the buyback's face box. |
| 1284 | 1 | `public TextField faceField()` |  |
| 1287 | 9 | `public java.util.List<String> buyBackSays() throws Exception` | What every Buy back on show says, and "(held)" where it is disabled: what a fixture saw. |
| 1298 | 9 | `public java.util.List<String> goWords() throws Exception` | What every action button on show says, its look first: what a fixture saw. |
| 1309 | 1 | `public boolean goShown(String start) throws Exception` | Whether a live action button on show begins with these words. |
| 1311 | 3 | `private static boolean borrowButton(Node n)` |  |
| 1314 | 3 | `private static boolean goSays(Node n, String start)` |  |
| 1317 | 3 | `private static boolean ticketStep(Node n)` |  |
| 1322 | 7 | `public void fundTransfer(double ask) throws Exception` | The fund's transfer ("Rules & cash") with this much asked: its Pay in and Draw out on show. |
| 1331 | 8 | `public void fundLoans(double amount) throws Exception` | The fund's loans from the bank, this much on the ticket. |
| 1341 | 10 | `public void exchange(double amount) throws Exception` | Trade's exchange buying this much of the vault's money. |
| 1353 | 7 | `public void reformPicked(double factor) throws Exception` | The central bank's dials, the currency reform's factor picked. |
| 1362 | 1 | `public boolean floorStaged() throws Exception` | Whether a wage floor stands staged on Policy. |
| 1365 | 8 | `public void pegFoot() throws Exception` | Policy's currency page with the peg staged a step weaker than it stands: the foot's apply button on show. |
| 1375 | 1 | `public void fundTicketAt(String key, double figure) throws Exception` | The fund's order ticket on a security, buying by amount, with this much asked. |
| 1378 | 1 | `public boolean vaultStepShown() throws Exception` | Whether the vault's step to cover is on show. |
| 1381 | 1 | `public void vaultPage() throws Exception` | Trade's vault page, where the steps to cover are. |
| 1384 | 13 | `public boolean fundTicket(String key, double figure, boolean byAmount, boolean review) throws Exception` | The fund's ticket on a security, buying by amount, by amount or by quantity, at its first press or at its review: whether its button is on show. |
| 1399 | 1 | `public boolean pressTicket() throws Exception` | The fund ticket's button pressed as a click presses it, whatever it says: whether it was on show. |
| 1402 | 3 | `public String ticketSays() throws Exception` | What the fund ticket's button says now, or null. |
| 1406 | 5 | `private static boolean ticketPress(Node n)` |  |
| 1413 | 1 | `public boolean fundReview() throws Exception` | Whether the fund's order is at its review. |
| 1416 | 1 | `public void floorPage() throws Exception` | Policy's wage floor page opened and drawn. |
| 1419 | 5 | `private Node firstDial()` | The first dial on show: on the floor's page, its dial. |
| 1426 | 5 | `public boolean stageFloor() throws Exception` | The floor's dial dragged two steps and let go as the hand does, no reform under it (pressAfresh()): whether a floor stands staged. |
| 1437 | 16 | `public int[] keyHeldOnFloorAcrossReform(javafx.scene.input.KeyCode code) throws Exception` | The floor's dial given the focus, `code` pressed on it and held while the next month's reform lands, then let go (REV-CUR1 delta 6, A: a key held on a control is input in flight): the epochs at the press and once the ... |
| 1460 | 52 | `public int[] holdFloorAcrossReform() throws Exception` | Policy's wage floor dial pressed, dragged two steps and held while the next month's reform lands, then let go in the way holding() says (REV-CUR1 delta 4, 6; delta 5, 6: in KEYS the clock's speed changed mid-drag, its... |
| 1514 | 3 | `public List<String> setsAgain(On on) throws Exception` | What one more draw in the same month sets again on the docked quote, or on the ticket (KeptBench.redrawSets()): a line each, none where it sets nothing. |
| 1519 | 9 | `public void closeTicket() throws Exception` | The close mark at the ticket's head pressed. |
| 1530 | 8 | `public void anotherCity() throws Exception` | The window on another city, as a load lands: what the screens keep of the last one put back. |
| 1540 | 6 | `public void replayMonth() throws Exception` | A replay's other month of the city on show (UserInterface.replayAnotherMonth()): the frame's nodes let go, and the window drawn. |

### what a choice is called, and what a quote must be written with (lines 1547-1617)

| line | len | member | says |
|---:|---:|---|---|
| 1549 | 1 | `public static String kindTile(String kind)` |  |
| 1550 | 1 | `public static String termTile(Borrowing.Ask ask, int term)` |  |
| 1551 | 1 | `public static String termFigure(Borrowing.TermChoice t, Borrowing.Ask ask)` |  |
| 1552 | 1 | `public static String moneyChip(String code)` |  |
| 1553 | 1 | `public static String homeSegment()` |  |
| 1554 | 1 | `public static String homeTile()` |  |
| 1555 | 1 | `public static String percent(double rate)` |  |
| 1556 | 1 | `public static String in(Borrowing.Ask ask, double thousands)` |  |
| 1557 | 1 | `public static String amountText(double amount)` |  |
| 1558 | 1 | `public static String noAsk()` |  |
| 1559 | 1 | `public static String refusal(String typed)` |  |
| 1562 | 6 | `public static String runs(Borrowing.Ask a, DebtQuote q)` | What the paper of a quote runs, in words: the months its sale says - a line reopened, those it has left -, a bill's in months. |
| 1570 | 12 | `public static List<List<String>> pageLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | The quote's lines on the page, each its name and what stands beside it, from a quote and what it does to the city as the harness struck them. |
| 1584 | 9 | `public static List<List<String>> ticketLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | ...and on the ticket. |
| 1598 | 7 | `public List<Double> buyWithReceipt(ham.citybuildersim.BuildingsTemplate t, long n) throws Exception` | `n` of `t` bought as the Build page's go places a run (BuildScreen.placeInTurn(), its receipt noted), in the gesture's money: each receipt's total in today's money as the card reads it, newest first. |
| 1607 | 7 | `public List<Double> receiptTotals() throws Exception` | The receipts' totals in today's money, newest first, as the card reads them. |
| 1616 | 1 | `public void shut() throws Exception` | The stage put away. |

