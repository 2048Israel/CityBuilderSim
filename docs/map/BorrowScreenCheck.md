# BorrowScreenCheck.java - 968 lines · 36 methods · 4 constants · harnesses

`ham/citybuildersim/BorrowScreenCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The borrow screen writes the model's figures and books them: its page (in the panel and wide) and the ticket over the map, in the
> game's own window (ui/BorrowScreen, ui/BorrowTicket).
> 
> WHY (UX15, 2026-12-01). Jerus, 2026-11-29: "a new much better borrow screen, that shows the info, but is also very intuitive and easy
> to borrow fast, yet all availbe options iwth icons and stuff", and "i love ticket.png image for its wuick borrow". Two surfaces are
> drawn from one model (Borrowing, BorrowCheck's), and a screen can still be wrong where a model is right: a tile that asks for another
> term, a line that writes the wrong figure, a button that books what is no longer shown, a ticket that covers what stands beside it.
> 
> WHAT THIS HAS TO PROVE, on a trading town three months old in the real window, 1920x1080 where the screen has it (ui.BorrowBench):
> 
>   1. EVERY OPTION IS PRESSED AND QUOTED. On each surface, each kind's tile, each term's, Callable, Abroad and each money's chip
>      pressed ask for what they say; the quote on show is written from Game's own quote for those terms - the rate, what is received,
>      each month, the interest in all - and from the city's own debt, its debt to GDP, its rate and its rating before and after; and
>      the figure on every term and money is the quote's for it; and no word is cut short.
> 
>   2. THE BUTTON BOOKS WHAT IS SHOWN, on each surface, for every kind, a callable bond and paper abroad spent and held: the cash, the
>      debt, its share of GDP, the rate, the rating and the pieces are to the cent what the quote said, and the surface says it. The
>      month after closes in the money audit.
> 
>   3. ONE SCREEN, TWO DOORS. The ask on the ticket is the page's and the page's the ticket's, through the ticket's link, the page's
>      door, Finances' hub's and the method a console calls.
> 
>   4. A QUOTE THAT MOVED UNDER THE PRESS is booked at today's where that is no worse within Borrowing.PRESS_TOLERANCE, and says so. Past it
>      nothing is booked: it says so until the next press, a month or not, shows today's, and the button is off for a beat, so a hand's
>      second click books no quote unread; the press after it books.
> 
>   5. THE AMOUNT: every preset sets the model's figure, what is typed is asked for, what cannot be read is refused and leaves the ask,
>      and emptied nothing is asked. Typed and not entered when Borrow is pressed, it is asked for and its quote shown, and nothing is booked.
> 
>   6. WHAT IS NOT TO BE HAD has no press and says why: the home kinds abroad, the call on a bond too short for one, the window shut, an
>      ask past every bid, which offers what they cover, and a sale that raises nothing.
> 
>   7. WHERE THEY STAND. The quote is docked beside the panel with its button whole in the window, and inside the page when it is wide;
>      the ticket is inside the stage, clear of the needs bar and of the construction panel, at that size, 1536x864 and 1280x720, with no word
>      cut short, and the toasts over it. Esc, its mark and a page close it; the menu only hides it.
> 
>   8. A DRAW IN THE SAME MONTH sets no style, text, graphic, padding or width again, on the docked quote (the page in the window is
>      KeptCheck 92's) or on the ticket; and the months the clock lands keep every node of either.
> 
>   9. ANOTHER CITY starts with nothing asked and the ticket closed, More as the player left it; a replay's other month of the city keeps
>      the ask and the ticket.
> 
>  10. THE PRESS AT SPEED. The window's own clock at 10x, 20x and 50x, the mouse down on Borrow and up again: no month lands between them,
>      a press books nothing only where today's quote is past the tolerance of the one drawn, and most book.
>  11. A REFORM DROPS THE MONEY TYPED and not yet sent, each draft on a line of its own: Borrow's, Trade's, a staged lever, the fund's
>      transfer, ticket and loans, and a buyback's face (REV-CUR1 13, delta 2 4); another nation's drop alone keeps them (delta 3, A).
>  12. A STAGED PEG HELD DOWN lands no month until it is let go, as Borrow does (REV-CUR1 delta 2, 5).
>  13. A REFORM UNDER A HELD PRESS refuses what was drawn in the old money (REV-CUR1 delta 3, A): the book's and the console's Buy back
>      buy nothing and the inbox says why, the fund's Place it places nothing, the peg's step stages nothing (the last two doing their
>      work when pressed in the money they were drawn in); and a focused buyback box holds none of the old digits.
>  14. A SUM PUT BACK AFTER A REFORM by a press held across it is dropped and the inbox says why (REV-CUR1 delta 4): Borrow's preset, the fund
>      ticket's "by amount" and "Pay in", the vault's step to cover; a reform clears the review, "Choose an amount" opens none; the wage
>      floor's dial, the page drawn again under the hand, stages nothing.

**Uses:** [Borrowing](Borrowing.md) (63), [BorrowBench](BorrowBench.md) (57), [BorrowCheck](BorrowCheck.md) (36), [DebtQuote](DebtQuote.md) (13), [FollowBench](FollowBench.md) (8), [Debt](Debt.md) (6), [ForeignAccounts](ForeignAccounts.md) (6), [Auction](Auction.md) (3), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [FrameBench](FrameBench.md) (1), [Game](Game.md) (1), [CallTree](CallTree.md) (1), [WorldMoneys](WorldMoneys.md) (1), [DebtMoneysCheck](DebtMoneysCheck.md) (1), [Founding](Founding.md) (1), [EdgeBench](EdgeBench.md) (1), [BookDesk](BookDesk.md) (1), [Buyback](Buyback.md) (1), [Inbox](Inbox.md) (1)

## Sections

| line | section |
|---:|---|
| 139 | · 1. every option pressed and quoted |
| 222 | · 2. the button books what is shown |
| 341 | · the press at speed |
| 382 | · what stands where |
| 786 | · 13. a reform under a held press (REV-CUR1 delta 3, A) |
| 877 | · 14. a sum put back after a reform (REV-CUR1 delta 4, 3 to 6) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 74 | `BorrowScreenCheck.FLOOD` | `100_000` | An ask this many times the one that sells whole is past every bid. |
| 77 | `BorrowScreenCheck.out` | `System.out` |  |
| 344 | `BorrowScreenCheck.PRESSES` | `6` | Presses a speed is tried with on each surface, and how long the mouse is down for one (ms): longer than a month at the top speed. |
| 345 | `BorrowScreenCheck.HELD_MS` | `150` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 76 | `static int fails` |  |
| 113 | `static Game g` |  |
| 114 | `static BorrowBench b` |  |
| 143 | `int options` |  |
| 144 | `final List<String> wrong` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 71 | 898 | **type** `public class BorrowScreenCheck` | The borrow screen writes the model's figures and books them: its page (in the panel and wide) and the ticket over the map, in the game's own window (ui/BorrowScreen, ui/BorrowTicket). |
| 79 | 4 | `static void check(String label, boolean ok)` |  |
| 84 | 4 | `static void check(String label, boolean ok, String said)` |  |
| 89 | 15 | `public static void main(String[] args) throws Exception` |  |
| 106 | 1 | **type** `interface Work` | What the model prints while a month is played or a sale booked is kept out of the check's. |
| 106 | 1 | `void run() throws Exception` _(in BorrowScreenCheck.Work)_ |  |
| 108 | 4 | `static void quietly(Work work) throws Exception` |  |
| 117 | 4 | `static void ready()` | The bidders handed what fills a sale, and the window abroad open. |
| 123 | 9 | `static List<List<String>> missing(On on, Borrowing.Ask a, DebtQuote q) throws Exception` | Each surface's lines of one quote that are not on it, as the harness struck the quote: none where it writes the model's figures. |
| 134 | 4 | `static boolean now(Borrowing.Effect e)` | The effect's before is the city's own getters now. |

### 1. every option pressed and quoted (lines 139-221)

| line | len | member | says |
|---:|---:|---|---|
| 142 | 6 | **type** `static class Tally` | What went wrong with the options pressed on one surface, the first few. |
| 145 | 1 | `void note(String what)` _(in BorrowScreenCheck.Tally)_ |  |
| 146 | 1 | `String first()` _(in BorrowScreenCheck.Tally)_ |  |
| 150 | 30 | `static void option(On on, Tally t, String kind, String money, int term, boolean callable) throws Exception` | The option on show is the one pressed for, and is written as Game quotes it. |
| 182 | 39 | `static Tally options(On on) throws Exception` | Every option on one surface: the kinds, their terms and the call at home, then every money's bills and bonds. |

### 2. the button books what is shown (lines 222-340)

| line | len | member | says |
|---:|---:|---|---|
| 224 | 1 | `static Borrowing.Ask home(String kind, int term, boolean callable)` |  |
| 225 | 1 | `static Borrowing.Ask abroad(String kind, String money, int term, boolean hold)` |  |
| 228 | 32 | `static String press(On on, Borrowing.Ask a) throws Exception` | The ask set, read and Borrow pressed: null where the books are what the quote on show said, else what is not. |
| 262 | 5 | `static boolean pressBooks(On on, DebtQuote q) throws Exception` | Whether Borrow pressed brings in what that quote says. |
| 268 | 12 | `static void books(On on) throws Exception` |  |
| 282 | 7 | `static boolean strip(On on, Borrowing.Effect e) throws Exception` | Whether the page's strip writes the city as the quote's effect has it before the sale, says which debt that is, and what it pays already. |
| 291 | 18 | `static void reopened() throws Exception` | A line reopened is quoted for the months it has left, by name on each surface. |
| 310 | 7 | `static void month() throws Exception` |  |
| 319 | 1 | **type** `record Moved(Borrowing.Ask ask, DebtQuote old, DebtQuote now, double cash, double debt, int pieces, boolean...` | A press the city moved under: the ask, the quote pressed and today's, the books at the press, and whether the button was off for the click after it. |
| 322 | 18 | `static Moved moved(On on, double dial) throws Exception` | A floating-rate note asked for on a surface - its rate follows the dial - the dial moved under the press of it, and the press. |

### the press at speed (lines 341-381)

| line | len | member | says |
|---:|---:|---|---|
| 348 | 33 | `static void atSpeed(On on, double speed, int book) throws Exception` | Presses at a speed: at least `book` of them must book, and one that does not must have been past the tolerance, as BorrowCheck works it out. |

### what stands where (lines 382-785)

| line | len | member | says |
|---:|---:|---|---|
| 384 | 3 | `static boolean inside(double[] box, double[] in)` |  |
| 388 | 3 | `static boolean apart(double[] a, double[] c)` |  |
| 392 | 1 | `static String box(double[] d)` |  |
| 394 | 33 | `static void stands(String at) throws Exception` |  |
| 429 | 356 | `static void run() throws Exception` | Every check, in the order the header lists them. |

### 13. a reform under a held press (REV-CUR1 delta 3, A) (lines 786-876)

| line | len | member | says |
|---:|---:|---|---|
| 789 | 12 | `static Debt takable()` | The line the treasury could buy most of at rest, as FinancesPanelCheck picks it. |
| 803 | 1 | `static long boughtBack()` | The buybacks the decision log holds. |
| 806 | 1 | `static boolean refused()` | Whether the inbox says the money was reformed under a press. |
| 808 | 1 | **type** `interface Held` |  |
| 808 | 1 | `int[] run() throws Exception` _(in BorrowScreenCheck.Held)_ |  |
| 811 | 6 | `static int[] across(Held press) throws Exception` | A press held while the next month's real reform lands (one zero off the city's money, Game.reformTheMoneysNextMonthForTest()). |
| 818 | 1 | `static boolean reformed(int[] held)` |  |
| 820 | 56 | `static void heldAcrossReform() throws Exception` |  |

### 14. a sum put back after a reform (REV-CUR1 delta 4, 3 to 6) (lines 877-968)

| line | len | member | says |
|---:|---:|---|---|
| 880 | 1 | `static void drawn() throws Exception` | A draw of the page on show, as the next frame makes it: a draft stale by then is dropped and the inbox says why. |
| 882 | 86 | `static void putBackAcrossReform() throws Exception` |  |

