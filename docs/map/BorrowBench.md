# BorrowBench.java - 318 lines · 51 methods · 0 constants · interface

`ham/citybuildersim/ui/BorrowBench.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map,
> read as the player reads them - the words on show - and pressed as the player presses them.
> 
> <p>WHY. BorrowCheck proves the model behind the screen; nothing proved that what the screen writes is that model's, or that a press on
> its tiles asks for what the tile says. This is FrameBench's window with the two surfaces' readings: their words in order, the press
> that finds a word and clicks what it stands on, and the words a quote must be written with, made from a quote the harness strikes
> itself.

**Uses:** [BorrowScreen](BorrowScreen.md) (20), [FrameBench](FrameBench.md) (16), [Borrowing](Borrowing.md) (10), [PagePictures](PagePictures.md) (8), [Money](Money.md) (7), [FinancesScreen](FinancesScreen.md) (5), [DebtQuote](DebtQuote.md) (3), [UserInterface](UserInterface.md) (1), [Game](Game.md) (1), [FollowBench](FollowBench.md) (1), [Auction](Auction.md) (1)

**Used by (1):** [BorrowScreenCheck](BorrowScreenCheck.md)

## Sections

| line | section |
|---:|---|
| 61 | · the ways in |
| 85 | · what is on show |
| 159 | · the hand |
| 277 | · what a choice is called, and what a quote must be written with |

## Enum constants

| line | constant | says |
|---:|---|---|
| 30 | `BorrowBench.On.PANEL` |  |
| 30 | `BorrowBench.On.WIDE` |  |
| 30 | `BorrowBench.On.TICKET` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `public final FrameBench frame` | The window the surfaces stand in. |
| 34 | `private final UserInterface ui` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 27 | 292 | **type** `public final class BorrowBench` | The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map, read as the player reads them - the words on show - and pressed as the player presses ... |
| 30 | 1 | **type** `public enum On` | Where a quote is read and a choice pressed: the page in the panel (its quote docked over the map), the page wide, the ticket. |
| 36 | 4 | `public BorrowBench(Game g) throws Exception` |  |
| 41 | 1 | `private static<T> T fx(Callable<T> c) throws Exception` |  |
| 44 | 11 | `private void settle() throws Exception` | Two pulses and their layout: enough for a draw, the window's own arrival left out (FrameBench.act()). |
| 56 | 4 | `private void act(Runnable r) throws Exception` |  |

### the ways in (lines 61-84)

| line | len | member | says |
|---:|---:|---|---|
| 64 | 13 | `public void open(On on) throws Exception` | A surface opened: Finances > Borrow as the rail's pages open, in the panel or wide; the ticket by the method the console calls. |
| 79 | 5 | `public void hub() throws Exception` | Finances' hub. |

### what is on show (lines 85-158)

| line | len | member | says |
|---:|---:|---|---|
| 87 | 1 | `private Node root(On on)` |  |
| 89 | 1 | `private Node quoteRoot(On on)` |  |
| 91 | 5 | `private static List<String> words(Node n)` |  |
| 98 | 1 | `public List<String> says(On on) throws Exception` | The words on a surface, in order: the page's controls, or the ticket whole. |
| 101 | 1 | `public List<String> quoteSays(On on) throws Exception` | The words of its quote, in order: the dock's, the wide page's, the ticket's. |
| 104 | 1 | `public String amount(On on) throws Exception` | What the amount's box holds on a surface; null with no box. |
| 106 | 5 | `private TextField field(On on)` |  |
| 113 | 1 | `public Borrowing.Ask ask() throws Exception` | The ask as the screen holds it. |
| 116 | 3 | `public DebtQuote shown() throws Exception` | The quote on show, as the last draw struck it; null for none. |
| 121 | 1 | `public boolean more() throws Exception` | Whether More stands open on the page. |
| 124 | 1 | `public double[] ticketBox() throws Exception` | The ticket's box in the scene, {x, y, width, height}; null while it is not shown. |
| 127 | 1 | `public double[] dockBox() throws Exception` | ...the docked quote's. |
| 130 | 1 | `public double[] needsBox() throws Exception` | ...the needs bar's. |
| 133 | 3 | `public double[] buttonBox(On on) throws Exception` | ...a surface's button's. |
| 138 | 14 | `public List<String> cut(On on) throws Exception` | The words a surface and its quote cannot show whole: cut short with an ellipsis. |
| 154 | 1 | `public boolean ticketOut() throws Exception` | Whether the ticket is out over the map. |
| 157 | 1 | `public double toastsLifted() throws Exception` | How far the toasts stand lifted over the stage's foot. |

### the hand (lines 159-276)

| line | len | member | says |
|---:|---:|---|---|
| 162 | 7 | `public void press(On on, String says) throws Exception` | What carries these words pressed as the mouse presses it: the node on the surface that says them and has a hand, or stands on one - the last, as the amount names its money too. |
| 171 | 1 | `public boolean pressable(On on, String says) throws Exception` | Whether those words stand on something that can be pressed: a choice not on offer has no hand. |
| 173 | 10 | `private static List<Node> hands(Node root, String says)` |  |
| 185 | 9 | `public boolean borrow(On on) throws Exception` | Borrow pressed on a surface: its button, as a click fires it. |
| 195 | 8 | `private Button button(On on)` |  |
| 205 | 8 | `public void borrowAfter(On on, Runnable between) throws Exception` | Borrow pressed as it was drawn, after `between` has run and before any draw: the button's hand on a city that moved under it. |
| 215 | 8 | `public void type(On on, String words) throws Exception` | An amount typed in a surface's box and Enter pressed. |
| 225 | 13 | `public void set(Borrowing.Ask ask) throws Exception` | The ask set to the last bit by the screen's own picks, and the surface on show drawn. |
| 240 | 1 | `public void amount(double thousands) throws Exception` | The amount set to the last bit, the choices as they stand: no box can write it. |
| 243 | 1 | `public void cap(Auction.Cap cap) throws Exception` | The highest yield the player takes, set as the cap's chips set it. |
| 246 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand, and the window drawn: a month, a window shut. |
| 249 | 9 | `public void closeTicket() throws Exception` | The close mark at the ticket's head pressed. |
| 260 | 8 | `public void anotherCity() throws Exception` | The window on another city, as a load lands: what the screens keep of the last one put back. |
| 270 | 6 | `public void replayMonth() throws Exception` | A replay's other month of the city on show (UserInterface.replayAnotherMonth()): the frame's nodes let go, and the window drawn. |

### what a choice is called, and what a quote must be written with (lines 277-318)

| line | len | member | says |
|---:|---:|---|---|
| 279 | 1 | `public static String kindTile(String kind)` |  |
| 280 | 1 | `public static String termTile(Borrowing.Ask ask, int term)` |  |
| 281 | 1 | `public static String termFigure(Borrowing.TermChoice t, Borrowing.Ask ask)` |  |
| 282 | 1 | `public static String moneyChip(String code)` |  |
| 283 | 1 | `public static String homeSegment()` |  |
| 284 | 1 | `public static String homeTile()` |  |
| 285 | 1 | `public static String percent(double rate)` |  |
| 286 | 1 | `public static String in(Borrowing.Ask ask, double thousands)` |  |
| 287 | 1 | `public static String amountText(double amount)` |  |
| 288 | 1 | `public static String noAsk()` |  |
| 289 | 1 | `public static String refusal(String typed)` |  |
| 292 | 12 | `public static List<List<String>> pageLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | The quote's lines on the page, each its name and what stands beside it, from a quote and what it does to the city as the harness struck them. |
| 306 | 9 | `public static List<List<String>> ticketLines(Borrowing.Ask a, DebtQuote q, Borrowing.Effect e)` | ...and on the ticket. |
| 317 | 1 | `public void shut() throws Exception` | The stage put away. |

