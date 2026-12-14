# BorrowBench.java - 760 lines · 124 methods · 0 constants · interface

`ham/citybuildersim/ui/BorrowBench.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map,
> read as the player reads them - the words on show - and pressed as the player presses them.
> 
> <p>WHY. BorrowCheck proves the model behind the screen; nothing proved that what the screen writes is that model's, or that a press on
> its tiles asks for what the tile says. This is FrameBench's window with the two surfaces' readings: their words in order, the press
> that finds a word and clicks what it stands on, and the words a quote must be written with, made from a quote the harness strikes
> itself.

**Uses:** [BorrowScreen](BorrowScreen.md) (22), [FrameBench](FrameBench.md) (19), [PagePictures](PagePictures.md) (12), [Borrowing](Borrowing.md) (11), [PolicyScreen](PolicyScreen.md) (9), [Money](Money.md) (8), [DebtQuote](DebtQuote.md) (7), [FundScreen](FundScreen.md) (7), [FinancesScreen](FinancesScreen.md) (6), [Pieces](Pieces.md) (6), [UserInterface](UserInterface.md) (4), [Debt](Debt.md) (2), [Game](Game.md) (1), [FollowBench](FollowBench.md) (1), [MoneyDraft](MoneyDraft.md) (1), [Auction](Auction.md) (1), [TradeScreen](TradeScreen.md) (1), [KeptBench](KeptBench.md) (1)

**Used by (4):** [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [SingleEdgesBench](SingleEdgesBench.md), [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 68 | · the ways in |
| 92 | · what is on show |
| 175 | · the hand |
| 429 | · A REFORM UNDER A HELD PRESS (REV-CUR1 delta 3, A, 2026-12-14) |
| 574 | · a sum put back after a reform (REV-CUR1 delta 4) |
| 711 | · what a choice is called, and what a quote must be written with |

## Enum constants

| line | constant | says |
|---:|---|---|
| 31 | `BorrowBench.On.PANEL` |  |
| 31 | `BorrowBench.On.WIDE` |  |
| 31 | `BorrowBench.On.TICKET` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `public final FrameBench frame` | The window the surfaces stand in. |
| 35 | `private final UserInterface ui` |  |
| 253 | `private Button held` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 733 | **type** `public final class BorrowBench` | The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map, read as the player reads them - the words on show - and pressed as the player presses ... |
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

### A REFORM UNDER A HELD PRESS (REV-CUR1 delta 3, A, 2026-12-14) (lines 429-573)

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
| 510 | 1 | `public int[] holdBookBuyBack() throws Exception` | Each held press: the book's Buy back, the console's, the fund's Place it, and the peg's devalue step; null where it is not on show, else the money's epoch at the press and at the release. |
| 511 | 1 | `public int[] holdConsoleBuyBack() throws Exception` |  |
| 512 | 1 | `public int[] holdPlaceIt() throws Exception` |  |
| 513 | 1 | `public int[] holdPegStep() throws Exception` |  |
| 516 | 1 | `public boolean placeIt() throws Exception` | The same presses in the money they were drawn in, as a click: whether one was on show. |
| 517 | 1 | `public boolean pegStep() throws Exception` |  |
| 520 | 7 | `public int[] runToReform() throws Exception` | The clock run at its top speed until the money's epoch moves (a reform the harness armed), and stopped: the epoch before and after. |
| 528 | 7 | `private Node first(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which)` |  |
| 536 | 12 | `private boolean pressOn(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) throws Exception` |  |
| 554 | 19 | `private int[] holdAcrossReform(java.util.function.Supplier<Node> root, java.util.function.Predicate<Node> which) throws Exception` | The mouse put down on the first node on show that answers, the clock run at its top speed until the money's epoch moves (a reform the harness armed for the next month), stopped, and let go as the pointer does (pressed... |

### a sum put back after a reform (REV-CUR1 delta 4) (lines 574-710)

| line | len | member | says |
|---:|---:|---|---|
| 581 | 1 | `public int[] holdPreset() throws Exception` | Each press that puts a sum back, held while the next month's reform lands and let go on the page drawn before it: Borrow's "a month's spending" preset, the fund ticket's "by quantity" and "by amount", its "Pay in" lin... |
| 582 | 1 | `public int[] holdByQuantity() throws Exception` |  |
| 583 | 1 | `public int[] holdByAmount() throws Exception` |  |
| 584 | 1 | `public int[] holdPayIn() throws Exception` |  |
| 585 | 1 | `public int[] holdVaultStep() throws Exception` |  |
| 587 | 1 | `public boolean pressPreset() throws Exception` | The same presses let go at once, in the money they were drawn in: whether each was on show. |
| 588 | 1 | `public boolean pressByAmount() throws Exception` |  |
| 589 | 1 | `public boolean pressPayIn() throws Exception` |  |
| 590 | 1 | `public boolean pressVaultStep() throws Exception` |  |
| 592 | 4 | `private static boolean monthPreset(Node n)` |  |
| 596 | 1 | `private static boolean byQuantity(Node n)` |  |
| 597 | 1 | `private static boolean byAmount(Node n)` |  |
| 598 | 4 | `private static boolean payInLink(Node n)` |  |
| 602 | 3 | `private static boolean vaultStep(Node n)` |  |
| 607 | 1 | `public boolean vaultStepShown() throws Exception` | Whether the vault's step to cover is on show. |
| 610 | 1 | `public void vaultPage() throws Exception` | Trade's vault page, where the steps to cover are. |
| 613 | 13 | `public boolean fundTicket(String key, double figure, boolean byAmount, boolean review) throws Exception` | The fund's ticket on a security, buying by amount, by amount or by quantity, at its first press or at its review: whether its button is on show. |
| 628 | 1 | `public boolean pressTicket() throws Exception` | The fund ticket's button pressed as a click presses it, whatever it says: whether it was on show. |
| 631 | 3 | `public String ticketSays() throws Exception` | What the fund ticket's button says now, or null. |
| 635 | 5 | `private static boolean ticketPress(Node n)` |  |
| 642 | 1 | `public boolean fundReview() throws Exception` | Whether the fund's order is at its review. |
| 648 | 28 | `public int[] holdFloorAcrossReform() throws Exception` | Policy's wage floor dial pressed, dragged two steps and held while the next month's reform lands - as Space pressed mid-drag runs the clock - then let go (REV-CUR1 delta 4, 6): the epochs at the press and the release,... |
| 678 | 3 | `public List<String> setsAgain(On on) throws Exception` | What one more draw in the same month sets again on the docked quote, or on the ticket (KeptBench.redrawSets()): a line each, none where it sets nothing. |
| 683 | 9 | `public void closeTicket() throws Exception` | The close mark at the ticket's head pressed. |
| 694 | 8 | `public void anotherCity() throws Exception` | The window on another city, as a load lands: what the screens keep of the last one put back. |
| 704 | 6 | `public void replayMonth() throws Exception` | A replay's other month of the city on show (UserInterface.replayAnotherMonth()): the frame's nodes let go, and the window drawn. |

### what a choice is called, and what a quote must be written with (lines 711-760)

| line | len | member | says |
|---:|---:|---|---|
| 713 | 1 | `public static String kindTile(String kind)` |  |
| 714 | 1 | `public static String termTile(Borrowing.Ask ask, int term)` |  |
| 715 | 1 | `public static String termFigure(Borrowing.TermChoice t, Borrowing.Ask ask)` |  |
| 716 | 1 | `public static String moneyChip(String code)` |  |
| 717 | 1 | `public static String homeSegment()` |  |
| 718 | 1 | `public static String homeTile()` |  |
| 719 | 1 | `public static String percent(double rate)` |  |
| 720 | 1 | `public static String in(Borrowing.Ask ask, double thousands)` |  |
| 721 | 1 | `public static String amountText(double amount)` |  |
| 722 | 1 | `public static String noAsk()` |  |
| 723 | 1 | `public static String refusal(String typed)` |  |
| 726 | 6 | `public static String runs(Borrowing.Ask a, DebtQuote q)` | What the paper of a quote runs, in words: the months its sale says - a line reopened, those it has left -, a bill's in months. |
| 734 | 12 | `public static List<List<String>> pageLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | The quote's lines on the page, each its name and what stands beside it, from a quote and what it does to the city as the harness struck them. |
| 748 | 9 | `public static List<List<String>> ticketLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | ...and on the ticket. |
| 759 | 1 | `public void shut() throws Exception` | The stage put away. |

