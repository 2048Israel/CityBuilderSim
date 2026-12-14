# BorrowBench.java - 1,036 lines · 163 methods · 0 constants · interface

`ham/citybuildersim/ui/BorrowBench.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map,
> read as the player reads them - the words on show - and pressed as the player presses them.
> 
> <p>WHY. BorrowCheck proves the model behind the screen; nothing proved that what the screen writes is that model's, or that a press on
> its tiles asks for what the tile says. This is FrameBench's window with the two surfaces' readings: their words in order, the press
> that finds a word and clicks what it stands on, and the words a quote must be written with, made from a quote the harness strikes
> itself.

**Uses:** [FrameBench](FrameBench.md) (22), [BorrowScreen](BorrowScreen.md) (22), [PagePictures](PagePictures.md) (15), [PolicyScreen](PolicyScreen.md) (13), [Borrowing](Borrowing.md) (11), [Pieces](Pieces.md) (11), [Money](Money.md) (8), [FundScreen](FundScreen.md) (8), [DebtQuote](DebtQuote.md) (7), [FinancesScreen](FinancesScreen.md) (6), [UserInterface](UserInterface.md) (5), [TradeScreen](TradeScreen.md) (4), [Debt](Debt.md) (2), [Game](Game.md) (1), [FollowBench](FollowBench.md) (1), [MoneyDraft](MoneyDraft.md) (1), [Auction](Auction.md) (1), [FundLedger](FundLedger.md) (1), [CentralBankScreen](CentralBankScreen.md) (1), [KeptBench](KeptBench.md) (1)

**Used by (6):** [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [SingleEdgesBench](SingleEdgesBench.md), [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 68 | · the ways in |
| 92 | · what is on show |
| 175 | · the hand |
| 429 | · A REFORM UNDER A HELD PRESS (REV-CUR1 delta 3, A, 2026-12-14) |
| 663 | · a sum put back after a reform (REV-CUR1 delta 4) |
| 695 | · the press sweep (REV-CUR1 delta 5): every money control held across a reform, in each of holding()'s ways |
| 987 | · what a choice is called, and what a quote must be written with |

## Enum constants

| line | constant | says |
|---:|---|---|
| 31 | `BorrowBench.On.PANEL` |  |
| 31 | `BorrowBench.On.WIDE` |  |
| 31 | `BorrowBench.On.TICKET` |  |
| 554 | `BorrowBench.Hold.MOUSE` |  |
| 554 | `BorrowBench.Hold.SPACE` |  |
| 554 | `BorrowBench.Hold.KEYS` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `public final FrameBench frame` | The window the surfaces stand in. |
| 35 | `private final UserInterface ui` |  |
| 253 | `private Button held` |  |
| 556 | `private Hold holding` |  |
| 557 | `private Runnable reformNow, between` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 1009 | **type** `public final class BorrowBench` | The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map, read as the player reads them - the words on show - and pressed as the player presses ... |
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

### the hand (lines 175-428)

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
| 284 | 5 | `private static javafx.scene.input.MouseEvent hand(Node n, javafx.event.EventType<javafx.scene.input.MouseEvent> type, boolean d...` |  |
| 291 | 7 | `public List<Node> nodes(On on) throws Exception` | Every node a surface's quote - and the ticket whole - is drawn on, as they stand. |
| 300 | 1 | `public static String name(Node n)` | A node's kind and what it says, for a check's words. |
| 303 | 7 | `public void typeOnly(On on, String words) throws Exception` | An amount typed in a surface's box, and left there: no Enter. |
| 315 | 13 | `public boolean borrowAfter(On on, Runnable between) throws Exception` | Borrow pressed as it was drawn, after `between` has run and before any draw - the button's hand on a city that moved under it -, and again at once, as a hand's second click lands. |
| 330 | 8 | `public void type(On on, String words) throws Exception` | An amount typed in a surface's box and Enter pressed. |
| 340 | 13 | `public void set(Borrowing.Ask ask) throws Exception` | The ask set to the last bit by the screen's own picks, and the surface on show drawn. |
| 355 | 1 | `public void amount(double thousands) throws Exception` | The amount set to the last bit, the choices as they stand: no box can write it. |
| 358 | 1 | `public void cap(Auction.Cap cap) throws Exception` | The highest yield the player takes, set as the cap's chips set it. |
| 361 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand, and the window drawn: a month, a window shut. |
| 364 | 15 | `public void draft(double thousands) throws Exception` | The money typed and not yet sent, as a hand leaves it (REV-CUR1 13, delta 2 4): a Borrow ask and its typing, a Trade amount, a staged Policy lever, the fund's transfer, ticket and loans, and a buyback's face and limit. |
| 381 | 2 | **type** `public record Drafts(double ask, String typed, String refused, double exchange, boolean staged, double fund...` | What is left of it: the ask, the typing, the refusal under the box, the Trade amount, whether a lever stands staged, the fund's transfer, ticket and loans, and the buyback's face and limit as typed. |
| 384 | 5 | `public Drafts drafts() throws Exception` |  |
| 395 | 33 | `public double[] holdPegFoot(double speed, long ms) throws Exception` | Policy's currency page with the peg staged a step weaker than it stands (REV-CUR1 delta 2, 5), the foot's apply button held down while the clock runs at this speed for this long, then let go as the pointer does (press... |

### A REFORM UNDER A HELD PRESS (REV-CUR1 delta 3, A, 2026-12-14) (lines 429-662)

| line | len | member | says |
|---:|---:|---|---|
| 432 | 3 | `public void bookBuyback(ham.citybuildersim.Debt line) throws Exception` | The book's buyback ticket on a line, in the panel, all on offer asked. |
| 437 | 3 | `public void consoleBuyback(ham.citybuildersim.Debt line) throws Exception` | ...or the console's buyback form on it, over the map. |
| 445 | 17 | `public String fundAtReview(double amount) throws Exception` | The first security the market lists whose ticket, at its review buying this much, can place it (a month of the fund's own rule can fill a company to its cap): its key, or null where none can. |
| 464 | 11 | `public String fundButtons() throws Exception` | The fund ticket's action buttons on the stage, each its words and whether it is on show, for a check's words. |
| 477 | 1 | `public int fundWaiting() throws Exception` | The orders the fund waits to place at its next step. |
| 480 | 1 | `public void currencyPage() throws Exception` | Policy's currency page, where the peg's steps are. |
| 483 | 1 | `public boolean pegStaged() throws Exception` | Whether a peg stands staged. |
| 486 | 8 | `public void typeFace(String words) throws Exception` | The buyback's face typed in its box on the book's ticket, the box keeping the focus: no Enter. |
| 496 | 1 | `public boolean faceFocused() throws Exception` | That box as it stands: whether it has the focus, and what it says. |
| 497 | 1 | `public String faceBox() throws Exception` |  |
| 499 | 1 | `private static boolean buyBack(Node n)` |  |
| 500 | 1 | `private static boolean placeIt(Node n)` |  |
| 501 | 1 | `private static boolean pegStep(Node n)` |  |
| 503 | 1 | `private Node book()` |  |
| 504 | 1 | `private Node scene()` |  |
| 507 | 1 | `private Node[] roots()` | Every root the window draws a page in, searched where no root is named: the scene, the dock, the sheet, the ticket and the menu. |
| 510 | 1 | `public int[] holdBookBuyBack() throws Exception` | Each held press: the book's Buy back, the console's, the fund's Place it, and the peg's devalue step; null where it is not on show, else the money's epoch at the press, once the reform crossed under the hand, and at t... |
| 511 | 1 | `public int[] holdConsoleBuyBack() throws Exception` |  |
| 512 | 1 | `public int[] holdPlaceIt() throws Exception` |  |
| 513 | 1 | `public int[] holdPegStep() throws Exception` |  |
| 516 | 1 | `public boolean placeIt() throws Exception` | The same presses in the money they were drawn in, as a click: whether one was on show. |
| 517 | 1 | `public boolean pegStep() throws Exception` |  |
| 520 | 7 | `public int[] runToReform() throws Exception` | The clock run at its top speed until the money's epoch moves (a reform the harness armed), and stopped: the epoch before and after. |
| 528 | 7 | `private Node first(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which)` |  |
| 536 | 12 | `private boolean pressOn(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) throws Exception` |  |
| 554 | 1 | **type** `public enum Hold` | How a held press crosses its reform (REV-CUR1 delta 5): the mouse alone; Space pressed and let go with the hand still down, the clock stopped and the page drawn again under it; and an arrow pressed and let go mid-hold... |
| 563 | 5 | `public void holding(Hold h, Runnable reformNow, Runnable between)` | The way the holds that follow cross their reform; `reformNow`, run where the press holds the clock (HOLDS_CLOCK: no month lands under it), lands the reform at once; `between`, if any, runs once the reform has landed, ... |
| 574 | 24 | `private int[] holdAcrossReform(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) throws Exception` | The mouse put down on the first node on show that answers, the reform landed (the clock run at its top speed until the money's epoch moves, a reform the harness armed for the next month; at once where the press holds ... |
| 600 | 6 | `private void down(Node n)` | The mouse down on `n` as the pointer puts it, the focus to it where it takes focus (else off any box); in KEYS, an arrow then pressed and let go. |
| 608 | 4 | `private void arrow()` | RIGHT pressed and let go at the focus, as the keyboard sends it: the scene takes the press for the clock's speed, the release goes on to the focus. |
| 613 | 5 | `private void key(javafx.event.EventType<javafx.scene.input.KeyEvent> type, javafx.scene.input.KeyCode code)` |  |
| 620 | 15 | `private int crossReform(int from, boolean holds) throws Exception` | The reform landed with the hand down: at once where the press holds the clock, else the clock at its top speed until the money's epoch moves. |
| 637 | 9 | `private void beforeRelease()` | Just before the release, the hand still down: MOUSE stops the clock; SPACE and KEYS press and let go Space at the focus (the clock stops, the page is drawn again under the hand). |
| 651 | 5 | `static void movedOn(Node released, Node root)` | The pointer moved on after a release, as it does in play: a release on a control the redraw took from the scene never reaches the scene's filters, and the move lets the window's hold on the clock go (UserInterface.let... |
| 658 | 4 | `private static boolean holdsClock(Node n)` | Whether the press on `n` holds the clock (UserInterface.HOLDS_CLOCK on it or what it stands on). |

### a sum put back after a reform (REV-CUR1 delta 4) (lines 663-694)

| line | len | member | says |
|---:|---:|---|---|
| 670 | 1 | `public int[] holdPreset() throws Exception` | Each press that puts a sum back, held while the next month's reform lands and let go on the page drawn before it: Borrow's "a month's spending" preset, the fund ticket's "by quantity" and "by amount", its "Pay in" lin... |
| 671 | 1 | `public int[] holdByQuantity() throws Exception` |  |
| 672 | 1 | `public int[] holdByAmount() throws Exception` |  |
| 673 | 1 | `public int[] holdPayIn() throws Exception` |  |
| 674 | 1 | `public int[] holdVaultStep() throws Exception` |  |
| 676 | 1 | `public boolean pressPreset() throws Exception` | The same presses let go at once, in the money they were drawn in: whether each was on show. |
| 677 | 1 | `public boolean pressByAmount() throws Exception` |  |
| 678 | 1 | `public boolean pressPayIn() throws Exception` |  |
| 679 | 1 | `public boolean pressVaultStep() throws Exception` |  |
| 681 | 4 | `private static boolean monthPreset(Node n)` |  |
| 685 | 1 | `private static boolean byQuantity(Node n)` |  |
| 686 | 1 | `private static boolean byAmount(Node n)` |  |
| 687 | 4 | `private static boolean payInLink(Node n)` |  |
| 691 | 3 | `private static boolean vaultStep(Node n)` |  |

### the press sweep (REV-CUR1 delta 5): every money control held across a reform, in each of holding()'s ways (lines 695-986)

| line | len | member | says |
|---:|---:|---|---|
| 702 | 1 | `public int[] holdBorrow() throws Exception` | Borrow's button, the fund's Pay in and Draw out, its order of the bank's loans, the exchange's button, the peg's apply at the currency foot, the reform's Issue, a buyback's "a quarter" and the order ticket's first + s... |
| 703 | 1 | `public int[] holdFundPayIn() throws Exception` |  |
| 704 | 1 | `public int[] holdFundDrawOut() throws Exception` |  |
| 705 | 1 | `public int[] holdLoans() throws Exception` |  |
| 706 | 1 | `public int[] holdExchange() throws Exception` |  |
| 707 | 1 | `public int[] holdPegApply() throws Exception` |  |
| 708 | 1 | `public int[] holdIssueCurrency() throws Exception` |  |
| 709 | 1 | `public int[] holdQuarter() throws Exception` |  |
| 710 | 1 | `public int[] holdTicketStep() throws Exception` |  |
| 717 | 22 | `public double[] issueRestaged(double factor) throws Exception` | The Issue held while the page is drawn again under the hand with `factor` staged in place of the one it was pressed for, no reform between (Space or a month draws the page as it stands), then let go as the pointer doe... |
| 744 | 20 | `public Double issueAfterStrayKey(double factor) throws Exception` | A key pressed on the Issue and let go after the focus moved on (its release never comes back to the button), `factor` staged and the page drawn again, then the Issue clicked: null with no Issue on show, else the unit'... |
| 766 | 8 | `private Node ticketCard()` | The order ticket's own card: the nearest container of its button that holds a + step (the page has other + chips). |
| 775 | 4 | `public int[] holdExchangeChoose() throws Exception` | The exchange's button with nothing asked, which chooses an amount (Look.CHOOSE), held the same way. |
| 781 | 1 | `public boolean pressBorrow() throws Exception` | The same presses let go at once, in the money they were drawn in: whether each was on show. |
| 782 | 1 | `public boolean pressFundPayIn() throws Exception` |  |
| 783 | 1 | `public boolean pressExchange() throws Exception` |  |
| 784 | 1 | `public boolean pressIssueCurrency() throws Exception` |  |
| 787 | 1 | `public boolean pressHalf() throws Exception` | A buyback's "a half" pressed in its own money: part of the line asked. |
| 790 | 9 | `public java.util.List<String> buyBackSays() throws Exception` | What every Buy back on show says, and "(held)" where it is disabled: what a fixture saw. |
| 801 | 9 | `public java.util.List<String> goWords() throws Exception` | What every action button on show says, its look first: what a fixture saw. |
| 812 | 1 | `public boolean goShown(String start) throws Exception` | Whether a live action button on show begins with these words. |
| 814 | 3 | `private static boolean borrowButton(Node n)` |  |
| 817 | 3 | `private static boolean goSays(Node n, String start)` |  |
| 820 | 3 | `private static boolean ticketStep(Node n)` |  |
| 825 | 7 | `public void fundTransfer(double ask) throws Exception` | The fund's transfer ("Rules & cash") with this much asked: its Pay in and Draw out on show. |
| 834 | 8 | `public void fundLoans(double amount) throws Exception` | The fund's loans from the bank, this much on the ticket. |
| 844 | 10 | `public void exchange(double amount) throws Exception` | Trade's exchange buying this much of the vault's money. |
| 856 | 7 | `public void reformPicked(double factor) throws Exception` | The central bank's dials, the currency reform's factor picked. |
| 865 | 1 | `public boolean floorStaged() throws Exception` | Whether a wage floor stands staged on Policy. |
| 868 | 8 | `public void pegFoot() throws Exception` | Policy's currency page with the peg staged a step weaker than it stands: the foot's apply button on show. |
| 878 | 1 | `public void fundTicketAt(String key, double figure) throws Exception` | The fund's order ticket on a security, buying by amount, with this much asked. |
| 881 | 1 | `public boolean vaultStepShown() throws Exception` | Whether the vault's step to cover is on show. |
| 884 | 1 | `public void vaultPage() throws Exception` | Trade's vault page, where the steps to cover are. |
| 887 | 13 | `public boolean fundTicket(String key, double figure, boolean byAmount, boolean review) throws Exception` | The fund's ticket on a security, buying by amount, by amount or by quantity, at its first press or at its review: whether its button is on show. |
| 902 | 1 | `public boolean pressTicket() throws Exception` | The fund ticket's button pressed as a click presses it, whatever it says: whether it was on show. |
| 905 | 3 | `public String ticketSays() throws Exception` | What the fund ticket's button says now, or null. |
| 909 | 5 | `private static boolean ticketPress(Node n)` |  |
| 916 | 1 | `public boolean fundReview() throws Exception` | Whether the fund's order is at its review. |
| 924 | 28 | `public int[] holdFloorAcrossReform() throws Exception` | Policy's wage floor dial pressed, dragged two steps and held while the next month's reform lands, then let go in the way holding() says (REV-CUR1 delta 4, 6; delta 5, 6: in KEYS the clock's speed changed mid-drag, its... |
| 954 | 3 | `public List<String> setsAgain(On on) throws Exception` | What one more draw in the same month sets again on the docked quote, or on the ticket (KeptBench.redrawSets()): a line each, none where it sets nothing. |
| 959 | 9 | `public void closeTicket() throws Exception` | The close mark at the ticket's head pressed. |
| 970 | 8 | `public void anotherCity() throws Exception` | The window on another city, as a load lands: what the screens keep of the last one put back. |
| 980 | 6 | `public void replayMonth() throws Exception` | A replay's other month of the city on show (UserInterface.replayAnotherMonth()): the frame's nodes let go, and the window drawn. |

### what a choice is called, and what a quote must be written with (lines 987-1036)

| line | len | member | says |
|---:|---:|---|---|
| 989 | 1 | `public static String kindTile(String kind)` |  |
| 990 | 1 | `public static String termTile(Borrowing.Ask ask, int term)` |  |
| 991 | 1 | `public static String termFigure(Borrowing.TermChoice t, Borrowing.Ask ask)` |  |
| 992 | 1 | `public static String moneyChip(String code)` |  |
| 993 | 1 | `public static String homeSegment()` |  |
| 994 | 1 | `public static String homeTile()` |  |
| 995 | 1 | `public static String percent(double rate)` |  |
| 996 | 1 | `public static String in(Borrowing.Ask ask, double thousands)` |  |
| 997 | 1 | `public static String amountText(double amount)` |  |
| 998 | 1 | `public static String noAsk()` |  |
| 999 | 1 | `public static String refusal(String typed)` |  |
| 1002 | 6 | `public static String runs(Borrowing.Ask a, DebtQuote q)` | What the paper of a quote runs, in words: the months its sale says - a line reopened, those it has left -, a bill's in months. |
| 1010 | 12 | `public static List<List<String>> pageLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | The quote's lines on the page, each its name and what stands beside it, from a quote and what it does to the city as the harness struck them. |
| 1024 | 9 | `public static List<List<String>> ticketLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | ...and on the ticket. |
| 1035 | 1 | `public void shut() throws Exception` | The stage put away. |

