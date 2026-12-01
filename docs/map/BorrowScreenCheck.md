# BorrowScreenCheck.java - 529 lines · 22 methods · 2 constants · harnesses

`ham/citybuildersim/BorrowScreenCheck.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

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
>   4. A QUOTE THAT MOVED IS NOT BOOKED. A month between the draw and the press books nothing, says so, and shows today's, which books.
> 
>   5. THE AMOUNT: every preset sets the model's figure, what is typed is asked for, what cannot be read is refused and leaves the ask,
>      and emptied nothing is asked.
> 
>   6. WHAT IS NOT TO BE HAD has no press and says why: the home kinds abroad, the call on a bond too short for one, the window shut, an
>      ask past every bid, which offers what they cover, and a sale that raises nothing.
> 
>   7. WHERE THEY STAND. The quote is docked beside the panel with its button whole in the window, and inside the page when it is wide;
>      the ticket is inside the stage, clear of the needs bar and of the construction panel, at that size, 1536x864 and 1280x720, with no word
>      cut short, and the toasts over it. Esc, its mark and a page close it; the menu only hides it.
> 
>   8. A DRAW IN THE SAME MONTH sets no style, text, graphic, padding or width again, on the docked quote (the page in the window is
>      KeptCheck 92's) or on the ticket.
> 
>   9. ANOTHER CITY starts with nothing asked and the ticket closed, More as the player left it; a replay's other month of the city keeps
>      the ask and the ticket.

**Uses:** [Borrowing](Borrowing.md) (49), [BorrowBench](BorrowBench.md) (33), [BorrowCheck](BorrowCheck.md) (29), [DebtQuote](DebtQuote.md) (6), [Auction](Auction.md) (3), [FrameBench](FrameBench.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [Game](Game.md) (1), [CallTree](CallTree.md) (1), [WorldMoneys](WorldMoneys.md) (1), [DebtMoneysCheck](DebtMoneysCheck.md) (1), [FollowBench](FollowBench.md) (1), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 125 | · 1. every option pressed and quoted |
| 208 | · 2. the button books what is shown |
| 268 | · what stands where |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 60 | `BorrowScreenCheck.FLOOD` | `100_000` | An ask this many times the one that sells whole is past every bid. |
| 63 | `BorrowScreenCheck.out` | `System.out` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `static int fails` |  |
| 99 | `static Game g` |  |
| 100 | `static BorrowBench b` |  |
| 129 | `int options` |  |
| 130 | `final List<String> wrong` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 473 | **type** `public class BorrowScreenCheck` | The borrow screen writes the model's figures and books them: its page (in the panel and wide) and the ticket over the map, in the game's own window (ui/BorrowScreen, ui/BorrowTicket). |
| 65 | 4 | `static void check(String label, boolean ok)` |  |
| 70 | 4 | `static void check(String label, boolean ok, String said)` |  |
| 75 | 15 | `public static void main(String[] args) throws Exception` |  |
| 92 | 1 | **type** `interface Work` | What the model prints while a month is played or a sale booked is kept out of the check's. |
| 92 | 1 | `void run() throws Exception` _(in BorrowScreenCheck.Work)_ |  |
| 94 | 4 | `static void quietly(Work work) throws Exception` |  |
| 103 | 4 | `static void ready()` | The bidders handed what fills a sale, and the window abroad open. |
| 109 | 9 | `static List<List<String>> missing(On on, Borrowing.Ask a, DebtQuote q) throws Exception` | Each surface's lines of one quote that are not on it, as the harness struck the quote: none where it writes the model's figures. |
| 120 | 4 | `static boolean now(Borrowing.Effect e)` | The effect's before is the city's own getters now. |

### 1. every option pressed and quoted (lines 125-207)

| line | len | member | says |
|---:|---:|---|---|
| 128 | 6 | **type** `static class Tally` | What went wrong with the options pressed on one surface, the first few. |
| 131 | 1 | `void note(String what)` _(in BorrowScreenCheck.Tally)_ |  |
| 132 | 1 | `String first()` _(in BorrowScreenCheck.Tally)_ |  |
| 136 | 30 | `static void option(On on, Tally t, String kind, String money, int term, boolean callable) throws Exception` | The option on show is the one pressed for, and is written as Game quotes it. |
| 168 | 39 | `static Tally options(On on) throws Exception` | Every option on one surface: the kinds, their terms and the call at home, then every money's bills and bonds. |

### 2. the button books what is shown (lines 208-267)

| line | len | member | says |
|---:|---:|---|---|
| 210 | 1 | `static Borrowing.Ask home(String kind, int term, boolean callable)` |  |
| 211 | 1 | `static Borrowing.Ask abroad(String kind, String money, int term, boolean hold)` |  |
| 214 | 32 | `static String press(On on, Borrowing.Ask a) throws Exception` | The ask set, read and Borrow pressed: null where the books are what the quote on show said, else what is not. |
| 247 | 12 | `static void books(On on) throws Exception` |  |
| 260 | 7 | `static void month() throws Exception` |  |

### what stands where (lines 268-529)

| line | len | member | says |
|---:|---:|---|---|
| 270 | 3 | `static boolean inside(double[] box, double[] in)` |  |
| 274 | 3 | `static boolean apart(double[] a, double[] c)` |  |
| 278 | 1 | `static String box(double[] d)` |  |
| 280 | 33 | `static void stands(String at) throws Exception` |  |
| 315 | 214 | `static void run() throws Exception` | Every check, in the order the header lists them. |

