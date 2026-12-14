# BorrowBench.java - 506 lines · 74 methods · 0 constants · interface

`ham/citybuildersim/ui/BorrowBench.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map,
> read as the player reads them - the words on show - and pressed as the player presses them.
> 
> <p>WHY. BorrowCheck proves the model behind the screen; nothing proved that what the screen writes is that model's, or that a press on
> its tiles asks for what the tile says. This is FrameBench's window with the two surfaces' readings: their words in order, the press
> that finds a word and clicks what it stands on, and the words a quote must be written with, made from a quote the harness strikes
> itself.

**Uses:** [BorrowScreen](BorrowScreen.md) (22), [FrameBench](FrameBench.md) (16), [Borrowing](Borrowing.md) (11), [PagePictures](PagePictures.md) (9), [Money](Money.md) (8), [DebtQuote](DebtQuote.md) (7), [FinancesScreen](FinancesScreen.md) (5), [UserInterface](UserInterface.md) (4), [PolicyScreen](PolicyScreen.md) (4), [Pieces](Pieces.md) (2), [Game](Game.md) (1), [FollowBench](FollowBench.md) (1), [Auction](Auction.md) (1), [KeptBench](KeptBench.md) (1)

**Used by (4):** [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [SingleEdgesBench](SingleEdgesBench.md), [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 62 | · the ways in |
| 86 | · what is on show |
| 169 | · the hand |
| 457 | · what a choice is called, and what a quote must be written with |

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
| 247 | `private Button held` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 479 | **type** `public final class BorrowBench` | The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map, read as the player reads them - the words on show - and pressed as the player presses ... |
| 31 | 1 | **type** `public enum On` | Where a quote is read and a choice pressed: the page in the panel (its quote docked over the map), the page wide, the ticket. |
| 37 | 4 | `public BorrowBench(Game g) throws Exception` |  |
| 42 | 1 | `private static<T> T fx(Callable<T> c) throws Exception` |  |
| 45 | 11 | `private void settle() throws Exception` | Two pulses and their layout: enough for a draw, the window's own arrival left out (FrameBench.act()). |
| 57 | 4 | `private void act(Runnable r) throws Exception` |  |

### the ways in (lines 62-85)

| line | len | member | says |
|---:|---:|---|---|
| 65 | 13 | `public void open(On on) throws Exception` | A surface opened: Finances > Borrow as the rail's pages open, in the panel or wide; the ticket by the method the console calls. |
| 80 | 5 | `public void hub() throws Exception` | Finances' hub. |

### what is on show (lines 86-168)

| line | len | member | says |
|---:|---:|---|---|
| 88 | 1 | `private Node root(On on)` |  |
| 90 | 1 | `private Node quoteRoot(On on)` |  |
| 92 | 5 | `private static List<String> words(Node n)` |  |
| 99 | 1 | `public List<String> says(On on) throws Exception` | The words on a surface, in order: the page's controls, or the ticket whole. |
| 102 | 1 | `public List<String> quoteSays(On on) throws Exception` | The words of its quote, in order: the dock's, the wide page's, the ticket's. |
| 105 | 1 | `public String amount(On on) throws Exception` | What the amount's box holds on a surface; null with no box. |
| 107 | 5 | `private TextField field(On on)` |  |
| 114 | 1 | `public Borrowing.Ask ask() throws Exception` | The ask as the screen holds it. |
| 117 | 3 | `public DebtQuote shown() throws Exception` | The quote on show, as the last draw struck it; null for none. |
| 122 | 1 | `public boolean more() throws Exception` | Whether More stands open on the page. |
| 125 | 1 | `public double[] ticketBox() throws Exception` | The ticket's box in the scene, {x, y, width, height}; null while it is not shown. |
| 128 | 1 | `public double[] dockBox() throws Exception` | ...the docked quote's. |
| 131 | 1 | `public double[] needsBox() throws Exception` | ...the needs bar's. |
| 134 | 3 | `public double[] buttonBox(On on) throws Exception` | ...a surface's button's. |
| 139 | 14 | `public List<String> cut(On on) throws Exception` | The words a surface and its quote cannot show whole: cut short with either ellipsis, or emptied. |
| 155 | 4 | `static boolean cut(Labeled l, javafx.scene.text.Text drawn)` | Whether the skin draws less than the control's words. |
| 161 | 1 | `public boolean ticketOut() throws Exception` | Whether the ticket is out over the map. |
| 164 | 1 | `public double toastsLifted() throws Exception` | How far the toasts stand lifted over the stage's foot. |
| 167 | 1 | `public double consoleLift() throws Exception` | How far the console lifts the toasts where it reaches their corner (0 where it does not; UXE1): what they stand over with the ticket closed. |

### the hand (lines 169-456)

| line | len | member | says |
|---:|---:|---|---|
| 172 | 7 | `public void press(On on, String says) throws Exception` | What carries these words pressed as the mouse presses it: the node on the surface that says them and has a hand, or stands on one - the last, as the amount names its money too. |
| 181 | 1 | `public boolean pressable(On on, String says) throws Exception` | Whether those words stand on something that can be pressed: a choice not on offer has no hand. |
| 183 | 10 | `private static List<Node> hands(Node root, String says)` |  |
| 195 | 9 | `public boolean borrow(On on) throws Exception` | Borrow pressed on a surface: its button, as a click fires it. |
| 205 | 8 | `private Button button(On on)` |  |
| 215 | 1 | `public boolean canBorrow(On on) throws Exception` | Whether a surface's button can be pressed now; false with none. |
| 218 | 8 | `public long waitForButton(On on, long most) throws Exception` | A surface's button waited for until it can be pressed, its beat over: how long that took (ms), or -1 past `most`. |
| 228 | 1 | `public static String typedWords()` | What a press that booked nothing says, when it took an amount typed; how long the button is off after one (ms). |
| 229 | 1 | `public static double idleMs()` |  |
| 232 | 1 | `public static String movedWords(DebtQuote shown, DebtQuote booked)` | What a surface says of a sale booked at another quote than the one pressed. |
| 235 | 8 | `public void clock(double speed) throws Exception` | The clock run at a speed of the ladder, or stopped at 0. |
| 245 | 1 | `public static double topSpeed()` | The clock's fastest rung. |
| 250 | 8 | `public DebtQuote handDown(On on) throws Exception` | The mouse put down on a surface's button, as it is drawn: what the press will book, or null where it is off. |
| 260 | 9 | `public boolean handUp() throws Exception` | ...and let go, on the same button: whether it booked - the amount asked is spent. |
| 270 | 1 | `public static String money(double thousands)` |  |
| 273 | 1 | `public static String owedWords()` | What the strip says of the debt it names. |
| 276 | 1 | `public static String speed(double speed)` | A speed as the harness writes it, "50x". |
| 278 | 5 | `private static javafx.scene.input.MouseEvent hand(Node n, javafx.event.EventType<javafx.scene.input.MouseEvent> type, boolean d...` |  |
| 285 | 7 | `public List<Node> nodes(On on) throws Exception` | Every node a surface's quote - and the ticket whole - is drawn on, as they stand. |
| 294 | 1 | `public static String name(Node n)` | A node's kind and what it says, for a check's words. |
| 297 | 7 | `public void typeOnly(On on, String words) throws Exception` | An amount typed in a surface's box, and left there: no Enter. |
| 309 | 13 | `public boolean borrowAfter(On on, Runnable between) throws Exception` | Borrow pressed as it was drawn, after `between` has run and before any draw - the button's hand on a city that moved under it -, and again at once, as a hand's second click lands. |
| 324 | 8 | `public void type(On on, String words) throws Exception` | An amount typed in a surface's box and Enter pressed. |
| 334 | 13 | `public void set(Borrowing.Ask ask) throws Exception` | The ask set to the last bit by the screen's own picks, and the surface on show drawn. |
| 349 | 1 | `public void amount(double thousands) throws Exception` | The amount set to the last bit, the choices as they stand: no box can write it. |
| 352 | 1 | `public void cap(Auction.Cap cap) throws Exception` | The highest yield the player takes, set as the cap's chips set it. |
| 355 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand, and the window drawn: a month, a window shut. |
| 358 | 15 | `public void draft(double thousands) throws Exception` | The money typed and not yet sent, as a hand leaves it (REV-CUR1 13, delta 2 4): a Borrow ask and its typing, a Trade amount, a staged Policy lever, the fund's transfer, ticket and loans, and a buyback's face and limit. |
| 375 | 2 | **type** `public record Drafts(double ask, String typed, String refused, double exchange, boolean staged, double fund...` | What is left of it: the ask, the typing, the refusal under the box, the Trade amount, whether a lever stands staged, the fund's transfer, ticket and loans, and the buyback's face and limit as typed. |
| 378 | 5 | `public Drafts drafts() throws Exception` |  |
| 389 | 33 | `public double[] holdPegFoot(double speed, long ms) throws Exception` | Policy's currency page with the peg staged a step weaker than it stands (REV-CUR1 delta 2, 5), the foot's apply button held down while the clock runs at this speed for this long, then let go as the pointer does (press... |
| 424 | 3 | `public List<String> setsAgain(On on) throws Exception` | What one more draw in the same month sets again on the docked quote, or on the ticket (KeptBench.redrawSets()): a line each, none where it sets nothing. |
| 429 | 9 | `public void closeTicket() throws Exception` | The close mark at the ticket's head pressed. |
| 440 | 8 | `public void anotherCity() throws Exception` | The window on another city, as a load lands: what the screens keep of the last one put back. |
| 450 | 6 | `public void replayMonth() throws Exception` | A replay's other month of the city on show (UserInterface.replayAnotherMonth()): the frame's nodes let go, and the window drawn. |

### what a choice is called, and what a quote must be written with (lines 457-506)

| line | len | member | says |
|---:|---:|---|---|
| 459 | 1 | `public static String kindTile(String kind)` |  |
| 460 | 1 | `public static String termTile(Borrowing.Ask ask, int term)` |  |
| 461 | 1 | `public static String termFigure(Borrowing.TermChoice t, Borrowing.Ask ask)` |  |
| 462 | 1 | `public static String moneyChip(String code)` |  |
| 463 | 1 | `public static String homeSegment()` |  |
| 464 | 1 | `public static String homeTile()` |  |
| 465 | 1 | `public static String percent(double rate)` |  |
| 466 | 1 | `public static String in(Borrowing.Ask ask, double thousands)` |  |
| 467 | 1 | `public static String amountText(double amount)` |  |
| 468 | 1 | `public static String noAsk()` |  |
| 469 | 1 | `public static String refusal(String typed)` |  |
| 472 | 6 | `public static String runs(Borrowing.Ask a, DebtQuote q)` | What the paper of a quote runs, in words: the months its sale says - a line reopened, those it has left -, a bill's in months. |
| 480 | 12 | `public static List<List<String>> pageLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | The quote's lines on the page, each its name and what stands beside it, from a quote and what it does to the city as the harness struck them. |
| 494 | 9 | `public static List<List<String>> ticketLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | ...and on the ticket. |
| 505 | 1 | `public void shut() throws Exception` | The stage put away. |

