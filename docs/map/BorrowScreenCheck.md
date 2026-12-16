# BorrowScreenCheck.java - 1,703 lines · 70 methods · 7 constants · harnesses

`ham/citybuildersim/BorrowScreenCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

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
>  15. THE PRESS SWEEP (REV-CUR1 delta 5): every money control the screens arm, held while a reform lands - the mouse alone, Space pressed
>      under the hand, an arrow let go mid-hold then Space - moves no money and puts back no sum, and its press tells the inbox why.
>      A button held while the page is drawn again, no reform between, runs at its release the go it was pressed with.
>      A key let go after the focus moved on leaves no press behind: the next click runs the go the page shows.

**Uses:** [BorrowBench](BorrowBench.md) (77), [Borrowing](Borrowing.md) (68), [BorrowCheck](BorrowCheck.md) (39), [Debt](Debt.md) (17), [DebtQuote](DebtQuote.md) (14), [FollowBench](FollowBench.md) (11), [ForeignAccounts](ForeignAccounts.md) (10), [Game](Game.md) (6), [Auction](Auction.md) (4), [DebtManager](DebtManager.md) (3), [Kept](Kept.md) (3), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [BookDesk](BookDesk.md) (2), [Buyback](Buyback.md) (2), [PriceIndex](PriceIndex.md) (2), [FrameBench](FrameBench.md) (1), [CallTree](CallTree.md) (1), [WorldMoneys](WorldMoneys.md) (1), [DebtMoneysCheck](DebtMoneysCheck.md) (1), [Founding](Founding.md) (1), [EdgeBench](EdgeBench.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [GapFundingCheck](GapFundingCheck.md) (1), [FundLedger](FundLedger.md) (1), [Inbox](Inbox.md) (1), [Denomination](Denomination.md) (1), [MoneyReformCheck](MoneyReformCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 143 | · 1. every option pressed and quoted |
| 226 | · 2. the button books what is shown |
| 401 | · the press at speed |
| 442 | · what stands where |
| 841 | · 17. the watch (REV-CUR1 delta 7, 2026-12-15) |
| 974 | · 16. a draft left across a reform, its page opened again (MKT1's review on main's screens, 2026-12-14) |
| 1055 | · 13. a reform under a held press (REV-CUR1 delta 3, A) |
| 1146 | · 14. a sum put back after a reform (REV-CUR1 delta 4, 3 to 6) |
| 1244 | · 15. the press sweep (REV-CUR1 delta 5) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 78 | `BorrowScreenCheck.FLOOD` | `100_000` | An ask this many times the one that sells whole is past every bid. |
| 81 | `BorrowScreenCheck.out` | `System.out` |  |
| 404 | `BorrowScreenCheck.PRESSES` | `6` | Presses a speed is tried with on each surface, and how long the mouse is down for one (ms): longer than a month at the top speed. |
| 405 | `BorrowScreenCheck.HELD_MS` | `150` |  |
| 1278 | `BorrowScreenCheck.SWEEP_UNIT_LIMIT` | `1e4` | How far the sweep's reforms may take a town's money below its own: a real reform follows prices up and takes zeros off, the sweep's take them with no rise, so past this a wage or a peg is a few millionths and a dial's... |
| 1353 | `BorrowScreenCheck.OFFER_BOND` | `BorrowBench.buttonSays("Issue the " + Game.BUILD_BOND_YEARS + "-year bond and...` | The bank's offer's three buttons, and a callable line's call (REV-CUR1 delta 6, 4 and 5). |
| 1405 | `BorrowScreenCheck.RIGHT_HEARD` | `java.util.Set.of("Borrow's \"a month's spending\"", "the ticket's \"Pay in\""...` | The swept controls that hear the other button: a chip or a link, its click any button's. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 80 | `static int fails` |  |
| 117 | `static Game g` |  |
| 118 | `static BorrowBench b` |  |
| 147 | `int options` |  |
| 148 | `final List<String> wrong` |  |
| 1259 | `static int sweepTowns` |  |
| 1262 | `static String why` | What a fixture saw, said where it fails. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 75 | 1629 | **type** `public class BorrowScreenCheck` | The borrow screen writes the model's figures and books them: its page (in the panel and wide) and the ticket over the map, in the game's own window (ui/BorrowScreen, ui/BorrowTicket). |
| 83 | 4 | `static void check(String label, boolean ok)` |  |
| 88 | 4 | `static void check(String label, boolean ok, String said)` |  |
| 93 | 15 | `public static void main(String[] args) throws Exception` |  |
| 110 | 1 | **type** `interface Work` | What the model prints while a month is played or a sale booked is kept out of the check's. |
| 110 | 1 | `void run() throws Exception` _(in BorrowScreenCheck.Work)_ |  |
| 112 | 4 | `static void quietly(Work work) throws Exception` |  |
| 121 | 4 | `static void ready()` | The bidders handed what fills a sale, and the window abroad open. |
| 127 | 9 | `static List<List<String>> missing(On on, Borrowing.Ask a, DebtQuote q) throws Exception` | Each surface's lines of one quote that are not on it, as the harness struck the quote: none where it writes the model's figures. |
| 138 | 4 | `static boolean now(Borrowing.Effect e)` | The effect's before is the city's own getters now. |

### 1. every option pressed and quoted (lines 143-225)

| line | len | member | says |
|---:|---:|---|---|
| 146 | 6 | **type** `static class Tally` | What went wrong with the options pressed on one surface, the first few. |
| 149 | 1 | `void note(String what)` _(in BorrowScreenCheck.Tally)_ |  |
| 150 | 1 | `String first()` _(in BorrowScreenCheck.Tally)_ |  |
| 154 | 30 | `static void option(On on, Tally t, String kind, String money, int term, boolean callable) throws Exception` | The option on show is the one pressed for, and is written as Game quotes it. |
| 186 | 39 | `static Tally options(On on) throws Exception` | Every option on one surface: the kinds, their terms and the call at home, then every money's bills and bonds. |

### 2. the button books what is shown (lines 226-400)

| line | len | member | says |
|---:|---:|---|---|
| 228 | 1 | `static Borrowing.Ask home(String kind, int term, boolean callable)` |  |
| 229 | 1 | `static Borrowing.Ask abroad(String kind, String money, int term, boolean hold)` |  |
| 232 | 32 | `static String press(On on, Borrowing.Ask a) throws Exception` | The ask set, read and Borrow pressed: null where the books are what the quote on show said, else what is not. |
| 266 | 5 | `static boolean pressBooks(On on, DebtQuote q) throws Exception` | Whether Borrow pressed brings in what that quote says. |
| 272 | 12 | `static void books(On on) throws Exception` |  |
| 286 | 7 | `static boolean strip(On on, Borrowing.Effect e) throws Exception` | Whether the page's strip writes the city as the quote's effect has it before the sale, says which debt that is, and what it pays already. |
| 295 | 49 | `static void overdrawnStrip(On on) throws Exception` | Cash publishes the market before the draw. |
| 345 | 4 | `static boolean sameMarket(double[] a, double[] b)` |  |
| 351 | 18 | `static void reopened() throws Exception` | A line reopened is quoted for the months it has left, by name on each surface. |
| 370 | 7 | `static void month() throws Exception` |  |
| 379 | 1 | **type** `record Moved(Borrowing.Ask ask, DebtQuote old, DebtQuote now, double cash, double debt, int pieces, boolean...` | A press the city moved under: the ask, the quote pressed and today's, the books at the press, and whether the button was off for the click after it. |
| 382 | 18 | `static Moved moved(On on, double dial) throws Exception` | A floating-rate note asked for on a surface - its rate follows the dial - the dial moved under the press of it, and the press. |

### the press at speed (lines 401-441)

| line | len | member | says |
|---:|---:|---|---|
| 408 | 33 | `static void atSpeed(On on, double speed, int book) throws Exception` | Presses at a speed: at least `book` of them must book, and one that does not must have been past the tolerance, as BorrowCheck works it out. |

### what stands where (lines 442-840)

| line | len | member | says |
|---:|---:|---|---|
| 444 | 3 | `static boolean inside(double[] box, double[] in)` |  |
| 448 | 3 | `static boolean apart(double[] a, double[] c)` |  |
| 452 | 1 | `static String box(double[] d)` |  |
| 454 | 33 | `static void stands(String at) throws Exception` |  |
| 489 | 351 | `static void run() throws Exception` | Every check, in the order the header lists them. |

### 17. the watch (REV-CUR1 delta 7, 2026-12-15) (lines 841-973)

| line | len | member | says |
|---:|---:|---|---|
| 849 | 124 | `static void watched() throws Exception` | The watch the window keeps round every input (Kept.ungated()): a press, a key or an action that moved the city's money with no money-moving call passing the gate is set down. |

### 16. a draft left across a reform, its page opened again (MKT1's review on main's screens, 2026-12-14) (lines 974-1054)

| line | len | member | says |
|---:|---:|---|---|
| 977 | 1 | **type** `interface Cleared` | What the page opened again shows of the old draft: true when none of it. |
| 977 | 1 | `boolean of(BorrowBench.Drafts d) throws Exception` _(in BorrowScreenCheck.Cleared)_ |  |
| 984 | 3 | **type** `record Left(String name, Shown set, Shown reopen, Cleared cleared, Shown press, Reading spent, boolean onShow)` | A draft as the player leaves it: typed on its page, the page left, then opened again and pressed; what the press spends. |
| 985 | 1 | `Left(String name, Shown set, Shown reopen, Cleared cleared, Shown press, Reading spent)` _(in BorrowScreenCheck.Left)_ |  |
| 989 | 65 | `static void draftsAcrossReform() throws Exception` | Each draft the screens keep, typed and left while the money reforms by its button or by the month: reset, told, and the press after spends none of it. |

### 13. a reform under a held press (REV-CUR1 delta 3, A) (lines 1055-1145)

| line | len | member | says |
|---:|---:|---|---|
| 1058 | 12 | `static Debt takable()` | The line the treasury could buy most of at rest, as FinancesPanelCheck picks it. |
| 1072 | 1 | `static long boughtBack()` | The buybacks the decision log holds. |
| 1075 | 1 | `static boolean refused()` | Whether the inbox says the money was reformed under a press. |
| 1077 | 1 | **type** `interface Held` |  |
| 1077 | 1 | `int[] run() throws Exception` _(in BorrowScreenCheck.Held)_ |  |
| 1080 | 6 | `static int[] across(Held press) throws Exception` | A press held while the next month's real reform lands (one zero off the city's money, Game.reformTheMoneysNextMonthForTest()). |
| 1087 | 1 | `static boolean reformed(int[] held)` |  |
| 1089 | 56 | `static void heldAcrossReform() throws Exception` |  |

### 14. a sum put back after a reform (REV-CUR1 delta 4, 3 to 6) (lines 1146-1243)

| line | len | member | says |
|---:|---:|---|---|
| 1149 | 1 | `static void drawn() throws Exception` | A draw of the page on show, as the next frame makes it: a draft stale by then is dropped and the inbox says why. |
| 1151 | 92 | `static void putBackAcrossReform() throws Exception` |  |

### 15. the press sweep (REV-CUR1 delta 5) (lines 1244-1703)

| line | len | member | says |
|---:|---:|---|---|
| 1246 | 1 | **type** `interface Shown` |  |
| 1246 | 1 | `boolean put() throws Exception` _(in BorrowScreenCheck.Shown)_ |  |
| 1247 | 1 | **type** `interface Reading` |  |
| 1247 | 1 | `double read() throws Exception` _(in BorrowScreenCheck.Reading)_ |  |
| 1255 | 3 | **type** `record Swept(String name, Shown show, Held hold, Reading reading, boolean draft, Runnable landed)` | One money control of the sweep: what it is, what puts it on show (false where this city cannot), its hold, and what it must leave as the reform left it: the city's money it moves, read straight off the model, or, for ... |
| 1256 | 1 | `Swept(String name, Shown show, Held hold, Reading reading, boolean draft)` _(in BorrowScreenCheck.Swept)_ |  |
| 1265 | 8 | `static void sweepTown() throws Exception` | A town of the sweep's own, fresh: ready, the fund with free cash, a line to buy back. |
| 1284 | 4 | `static void roomForReforms() throws Exception` | This town while its money has room for two more reforms (Denomination.canLop(): the reform's, and the Issue's were it let through) and is within SWEEP_UNIT_LIMIT of its own, else a fresh one. |
| 1290 | 4 | `static boolean fundCash() throws Exception` | The fund with free cash to order with. |
| 1296 | 16 | `static Debt lineToBuy() throws Exception` | A line the treasury can buy back, ten-year paper issued first where the town has none, and the cash to pay for all of it. |
| 1314 | 14 | `static Debt settled()` | The line a part of which the treasury can buy back now: holders offer it, and its buyers have paid for all of it. |
| 1330 | 8 | `static boolean partBuyback(boolean console) throws Exception` | A buyback's ticket, the book's or the console's, with half the line asked by its own chip. |
| 1340 | 1 | `static String fundKey() throws Exception` | A security the fund can buy, its ticket opened. |
| 1343 | 8 | `static void pricesRisen()` | Prices put past where the reform unlocks (Denomination.UNLOCK_AT), as MoneyPagesCheck puts them: the reform's row has its button. |
| 1362 | 5 | `static void offerThatSells(double share)` | The bank asking for capital with the treasury holding `share` of it, as MoneyReformCheck.offer() asks, and the paper that would pay for the rest selling: the households cover an issue only at a yield of 1 / HOUSEHOLD_... |
| 1369 | 5 | `static boolean unsold()` | True while the bond or the bill that would cover the bank's ask comes up short at auction. |
| 1376 | 9 | `static boolean bankOffer(double share, java.util.function.Predicate<javafx.scene.Node> which) throws Exception` | The bank asking the city for capital, the treasury holding `share` of it (MoneyReformCheck.offer()), and its Capital page open: whether `which` is on show. |
| 1387 | 1 | `static double offerTaken()` | What taking the bank's offer moves: the preferred the city holds, and the paper it issued to pay for it. |
| 1390 | 13 | `static boolean callable() throws Exception` | A callable line the treasury can call now, as MoneyReformCheck makes one, the cash to pay for it, and its book open on it: whether its Call it is on show. |
| 1409 | 57 | `static List<Swept> swept()` | Each money control the screens arm, the city's money it moves or the sum it puts back. |
| 1471 | 1 | `static boolean same(double a, double b)` | Whether two readings of the same figure agree, to a part in a billion of the larger: relative, since a peg after many reforms is a small fraction of a unit and a part of one would swallow its move. |
| 1474 | 1 | `static String digits(String s)` | The digits of what a box or a draft says, its marks dropped: "1,234" is "1234". |
| 1476 | 9 | `static String words(BorrowBench.Hold way)` |  |
| 1493 | 14 | `static void pressSweep() throws Exception` | Every money control held while a reform lands, in each way a press can cross it (REV-CUR1 delta 5): the mouse alone, Space pressed with the hand still down (the clock stops and the page is drawn again under it), and a... |
| 1509 | 51 | `static void sweepControls(List<Swept> controls, List<BorrowBench.Hold> ways) throws Exception` | Each of `controls` held across a reform in each of `ways`, as pressSweep() says. |
| 1562 | 28 | `static void heldGo() throws Exception` | A held press's own go, the page drawn under the hand with no reform, and a key let go after the focus moved on. |
| 1592 | 23 | `static void lostRelease() throws Exception` | Buy back after its release was lost, by the window or with its focus (REV-CUR1 delta 6, 2). |
| 1617 | 36 | `static void boxesAcrossReform() throws Exception` | Borrow's amount box and the buyback's face box edited across a reform (REV-CUR1 delta 6, 3). |
| 1655 | 14 | `static void heldKey() throws Exception` | A digit key held in a box across a reform (REV-CUR1 delta 6, A). |
| 1671 | 21 | `static void keyOnDial() throws Exception` | A key held on the floor's dial across a reform (REV-CUR1 delta 6, A). |
| 1694 | 8 | `static void otherButton() throws Exception` | The floor's dial clicked with the other button alone (REV-CUR1 delta 6, 1). |

