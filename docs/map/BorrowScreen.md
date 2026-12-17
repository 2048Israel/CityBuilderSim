# BorrowScreen.java - 1,543 lines · 119 methods · 9 constants · interface

`ham/citybuildersim/ui/BorrowScreen.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The borrow screen (UX15): an amount, a term, a kind and one button, with the quote and what it does to the city beside them.
> 
> WHY. Finances' Borrow was a page of two long cards: five instruments as paragraphs, the amount set by a row of steps, the quote in a
> card beside it and the auction, the ladder and the bank's room under both, so that borrowing at all was a scroll and eight reads.
> Jerus, 2026-11-29: "a new much better borrow screen, that shows the info, but is also very intuitive and easy to borrow fast, yet all
> availbe options iwth icons and stuff"; he picked two of the mockups in docs/studies/ux15: ★A, the page - this class's page() - and B,
> the ticket (BorrowTicket), "i love ticket.png image for its wuick borrow". Both are drawn from the pieces here and both stand on
> {@link Borrowing}: one ask (the fields FinancesScreen keeps of it), one quote, one door that books it (at speed, today's, within a tolerance).
> 
> Every figure is the model's: the quote DebtManager's and Game's through Borrowing.quote(), what it does to the city
> Borrowing.effect(), the presets Borrowing.presets(), the terms Borrowing.terms(). Nothing is worked out here but how it is written.
> The page is the panel's narrow form, its quote docked at the panel's right over the map (Frame.borrowDock); wide, the quote is the
> page's second column. What is rarely set - the highest yield, the finer steps, the bids, the ladder - is under More.

**Uses:** [Palette](Palette.md) (210), [Kept](Kept.md) (191), [Borrowing](Borrowing.md) (122), [FinancesScreen](FinancesScreen.md) (89), [Money](Money.md) (18), [Icons](Icons.md) (15), [MoneyDraft](MoneyDraft.md) (12), [BuildScreen](BuildScreen.md) (12), [DebtQuote](DebtQuote.md) (10), [Auction](Auction.md) (9), [UserInterface](UserInterface.md) (6), [Currency](Currency.md) (5), [DebtManager](DebtManager.md) (5), [CityCalendar](CityCalendar.md) (5), [ForeignAccounts](ForeignAccounts.md) (5), [Game](Game.md) (3), [CallTree](CallTree.md) (3), [MoneyText](MoneyText.md) (2), [MagnitudeSteps](MagnitudeSteps.md) (2), [MoneyReform](MoneyReform.md) (1), [Sound](Sound.md) (1), [Pieces](Pieces.md) (1), [Debt](Debt.md) (1), [Ladder](Ladder.md) (1), [Formats](Formats.md) (1)

**Used by (6):** [BorrowBench](BorrowBench.md), [BorrowTicket](BorrowTicket.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [PageDock](PageDock.md), [PanelPieces](PanelPieces.md)

## Sections

| line | section |
|---:|---|
| 77 | THE ASK, AND ONE LOOK AT IT |
| 367 | THE PAGE (★A) |
| 433 | · the strip: what the city has and owes |
| 506 | · how much |
| 681 | · for how long |
| 754 | · what kind |
| 869 | · where |
| 972 | · more |
| 1053 | THE QUOTE |
| 1353 | · the quote in four lines, for the ticket |
| 1431 | · the pieces |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 58 | `BorrowScreen.QUOTE_WIDTH` | `392` | The docked quote's width. |
| 61 | `BorrowScreen.GAP` | `16` | The gap between the page's parts. |
| 64 | `BorrowScreen.BAR` | `34, BAR_LEAST = 6` | How tall a term's bar is drawn at the most and at the least. |
| 67 | `BorrowScreen.MARGIN_SCALE` | `0.0025` | A floater's margins are drawn against no less than this (25 basis points), so a margin near nothing stays a low bar. |
| 95 | `BorrowScreen.IDLE_MS` | `800` | How long the button is off after a press that booked nothing (ms): the second press of a hand already on its way books no quote unread. |
| 360 | `BorrowScreen.TYPED` | `"What you typed is asked for now, and this is its quote: press again to borro...` | What a press says that took an amount typed and not yet set. |
| 411 | `BorrowScreen.ROOM` | `new Insets(4, 18, UserInterface.PAGE_FOOT, 18)` | The room round the page: every wide page's (Pieces.widePage()), and a little over its first title. |
| 466 | `BorrowScreen.OWED` | `"all that is owed"` | Which debt the strip's OWED is, and the quote's: all of it, where Finances' own OWED is the paper at face. |
| 1340 | `BorrowScreen.REST` | `String.format("What is quoted is what is booked.If it moves as you press, tod...` | Under the button at rest: what it commits, and how far the quote may move under the press. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 69 | `private final UserInterface ui` |  |
| 70 | `private final FinancesScreen fin` |  |
| 83 | `private Picked picked` |  |
| 86 | `String said` | What the last press of Borrow said, under the button until the next press or the next ask; null for nothing. |
| 88 | `private boolean refused` | Whether that was a refusal: the quote had moved, or nothing was raised. |
| 90 | `private Borrowing.Ask saidOf` | The ask it was said of. |
| 92 | `private long idleUntil` | The button is off until then (System.nanoTime()): a press that booked nothing has just put another quote under the pointer. |
| 113 | `Look shown` | The look the last draw was made from, for the checks: what is on the screen. |
| 217 | `private TextField askBox` | The box the ask is typed into, as last drawn. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 55 | 1489 | **type** `final class BorrowScreen` | The borrow screen (UX15): an amount, a term, a kind and one button, with the quote and what it does to the city beside them. |
| 72 | 4 | `BorrowScreen(UserInterface ui, FinancesScreen fin)` |  |

### THE ASK, AND ONE LOOK AT IT (lines 77-366)

| line | len | member | says |
|---:|---:|---|---|
| 82 | 1 | **type** `private record Picked(String preset, double figure, double ask)` | The preset pressed last, what it stood at and the ask it set: lit while both still stand. |
| 98 | 4 | `Borrowing.Ask ask()` | The ask as it stands, as the market can take it (Borrowing.fitted()): what both surfaces show, quote and book. |
| 104 | 7 | **type** `record Look(Borrowing.Ask ask, FinancesScreen.Instrument kit, boolean shut, DebtQuote quote, Auction.Result...` | One look at the ask: its kind, whether the window abroad is shut to it, its quote (null: nothing asked), the sale at auction (null abroad) and what it does to the city (with no quote that sells, the city as it is: wha... |
| 105 | 1 | `boolean sells()` _(in BorrowScreen.Look)_ |  |
| 106 | 1 | `boolean raises()` _(in BorrowScreen.Look)_ |  |
| 109 | 1 | `int months()` _(in BorrowScreen.Look)_ | The months the paper runs: a line reopened, the months it has left. |
| 115 | 10 | `Look look()` |  |
| 127 | 3 | `static String in(Borrowing.Ask ask, double thousands)` | A figure in the ask's money. |
| 131 | 1 | `private static DoubleFunction<String> in(Borrowing.Ask ask)` |  |
| 134 | 1 | `private MoneyReform mr()` | The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit, and this screen shows and reads them in today's. |
| 137 | 1 | `private double today(Borrowing.Ask ask, double thousands)` | A figure of the ask's money, founding to today's unit: abroad it is a foreign money's, at home the city's own, which the model divides itself. |
| 140 | 1 | `private String shown(Borrowing.Ask ask, double thousands)` | in() of a figure in today's unit: what the page shows. |
| 143 | 1 | `private double askToday()` | The amount asked, in today's unit of the money asked in: what the box shows as the ask. |
| 146 | 1 | `private double typedAmount(double amount)` | An amount typed in today's unit of the money asked in, in the model's founding one (NaN, a word not read, stays NaN). |
| 149 | 3 | `static String mark(Borrowing.Ask ask)` | The mark of the ask's money. |
| 154 | 3 | `static String amountText(double amount)` | The ask as its box writes it: "555.7B", no mark; empty with nothing asked. |
| 159 | 4 | `private String exact(Borrowing.Ask ask)` | The ask in full in its currency's current unit. |
| 169 | 1 | `void askFor(Borrowing.Ask a, int epoch)` | A whole ask taken from outside the screen (UX16: Build's funding page's "More ways to borrow"): its kind, term, amount, cap and the rest become the screen's, as take() takes them, but undrawn: the caller opens Borrow ... |
| 172 | 4 | `private void take(Borrowing.Ask to, int epoch)` | The ask moved to `to`'s: what was typed and said is dropped, and the surface on show is drawn on it. |
| 178 | 13 | `private void adopt(Borrowing.Ask to, int epoch)` | The ask moved to `to`'s, what was typed and said dropped; nothing drawn. |
| 193 | 1 | `private void change(UnaryOperator<Borrowing.Ask> how)` | The ask changed in all but its amount, which keeps its money. |
| 196 | 5 | `private void unsay()` | What was typed and not set, what the box refused and what the last press said, all dropped. |
| 202 | 5 | `private void say(String words, boolean refusal)` |  |
| 209 | 4 | `void redraw()` | The surface on show drawn again: the ticket over the map, or the page. |
| 214 | 1 | `private boolean onTicket()` |  |
| 220 | 1 | `private MoneyDraft askDraft(double amount)` | A sum typed into the ask's box, in the money its digits were begun in (Kept.drafted(): REV-CUR1 delta 7). |
| 223 | 1 | `void setAmount(MoneyDraft amount)` | The amount set by a step, a preset or clear. |
| 226 | 4 | `MoneyDraft base()` | What a step starts from: what is typed and not yet set, when it reads as an amount, else the ask. |
| 232 | 1 | `private void scale(double by)` | The amount scaled, or moved by a step of its own size. |
| 234 | 1 | `private void step(double by, int epoch)` | A step worked out in `epoch`: the draw that showed it, or now. |
| 237 | 6 | `void press(Borrowing.Preset p, int epoch)` | A preset pressed: its ask set, and the preset lit while its figure stands. |
| 244 | 3 | `private boolean lit(Borrowing.Preset p, Borrowing.Ask ask)` |  |
| 249 | 6 | `void pickKind(String kind)` | A kind picked: its term the nearest to the one asked in years, a bill's six months and from a bill ten years. |
| 256 | 3 | `void pickTerm(int term)` |  |
| 260 | 3 | `void pickCallable(boolean on)` |  |
| 264 | 3 | `void pickHold(boolean on)` |  |
| 269 | 7 | `void pickMoney(String money)` | The money picked, null the city's own at home: the amount is carried across at the month's rates. |
| 278 | 3 | `void pickWhere(boolean abroad)` | At home or abroad: abroad in the money last borrowed in there. |
| 283 | 9 | `void arrive(boolean abroad)` | A door onto the page at home or abroad (FinancesScreen.open()): the amount, where the other was on show, is carried across. |
| 294 | 19 | `void leaveCity()` | Another city opened (FinancesScreen.leaveCity()), not a replay's other month of one: nothing asked, nothing typed, nothing said, the choices the screen opens with. |
| 315 | 1 | `private boolean idle()` | Whether the button is off for the beat after a press that booked nothing. |
| 318 | 8 | `private void refuse(String words)` | A press that booked nothing: what it says, and the button off for a beat, then drawn on again. |
| 333 | 25 | `void book(Look at, int press)` | Borrow pressed: the quote on show booked - or, where a month turned under the press, today's, when it is no worse for the city within a tolerance (Borrowing.issue()), and it says so. |
| 363 | 3 | `static String movedWords(DebtQuote shown, DebtQuote now)` | What is said of a sale booked at today's quote and not the one pressed. |

### THE PAGE (★A) (lines 367-432)

| line | len | member | says |
|---:|---:|---|---|
| 372 | 1 | `private boolean docked()` | Whether the page is drawn in the panel, its quote docked over the map: the frame's form for it. |
| 375 | 34 | `void draw(boolean abroad)` | The page drawn: what FinancesScreen.drawPage() runs for Borrow, inside the page's own scope. |
| 414 | 18 | `private void controls(VBox p, Look at)` | HOW MUCH, FOR HOW LONG, WHAT KIND and WHERE; with the window abroad shut, why it is and what is owed there. |

### the strip: what the city has and owes (lines 433-505)

| line | len | member | says |
|---:|---:|---|---|
| 440 | 24 | `private Node strip(Look at)` | CASH, OWED, THE RATE and NEXT DUE, each with a line under it, and the coupon under the four; all but the cash open their pages. |
| 469 | 16 | `private Node coupon()` | The coupon the city pays already, under the four: in cash next month, its share of a month's take, and what pays at maturity instead. |
| 486 | 19 | `private Node cell(String name, String figure, String tone, String note, boolean edge, String tip, Runnable go)` |  |

### how much (lines 506-680)

| line | len | member | says |
|---:|---:|---|---|
| 508 | 18 | `private Node howMuch(Look at)` |  |
| 528 | 3 | `private double leadStep(Borrowing.Ask ask)` | One unit of the amount's leading digit, never under a lot (MagnitudeSteps): what − and + move it by. |
| 532 | 9 | `private Node stepButton(String svg, String words, Runnable go)` |  |
| 547 | 63 | `Node amountBox(Look at, boolean small)` | The amount's box: the money's mark, the field, and at its right the amount to the last unit (with nothing asked, how to type it). |
| 617 | 7 | `private void commit(TextField field, boolean enter)` | What is in the field, set as the ask - or, when it cannot be read, said under it with the ask left as it was; emptied, nothing is asked. |
| 626 | 20 | `private boolean takeTyped(String typed)` | What is typed taken as the ask, or refused; true when the ask or what the box says moved. |
| 648 | 6 | `Node presets(Look at)` | The amounts worth asking for, each with its figure; one that is nothing today dashed, with why. |
| 655 | 25 | `private Node presetChip(Borrowing.Preset p, Borrowing.Ask ask)` |  |

### for how long (lines 681-753)

| line | len | member | says |
|---:|---:|---|---|
| 683 | 17 | `private Node howLong(Look at)` |  |
| 702 | 4 | `String termsSay(Borrowing.Ask ask)` | What the figures on the terms are: "each term's fair yield, with this ask on the books". |
| 708 | 1 | `String refusal()` | What the box says of an entry it could not read; null for none. |
| 711 | 3 | `static String termFigure(Borrowing.TermChoice t, Borrowing.Ask ask)` | A term's figure: a yield, a floater's margin over the dial, a linker's real coupon. |
| 715 | 1 | `static String termName(Borrowing.Ask ask, int term)` |  |
| 717 | 22 | `private Node termTile(Borrowing.TermChoice t, Borrowing.Ask ask, double most)` |  |
| 741 | 12 | `String termWords(Borrowing.TermChoice t, Borrowing.Ask ask)` | A term in a sentence: what prices the paper there, the line it would reopen, the inflation a linker prices in, and what the central bank's holdings take off it. |

### what kind (lines 754-868)

| line | len | member | says |
|---:|---:|---|---|
| 757 | 9 | `static String kindIcon(String kind)` | A kind's icon. |
| 768 | 9 | `static String kindName(String kind)` | A kind's name, one of it. |
| 779 | 10 | `static String kindLine(String kind, boolean abroad)` | What a kind is, after its terms: "1–12 months, at a discount". |
| 790 | 15 | `private Node whatKind(Look at)` |  |
| 806 | 15 | `private Node kindTile(Borrowing.Choice c, Borrowing.Ask ask)` |  |
| 823 | 32 | `private Node callableRow(Look at)` | Callable: a switch, its icon and what it means - on, from when the call is and what it adds to the coupon. |
| 857 | 11 | `String callWords(Look at)` | What the call is, in a line: the quote's own once there is one, why it cannot be, or what it would be. |

### where (lines 869-971)

| line | len | member | says |
|---:|---:|---|---|
| 871 | 17 | `private Node where(Look at)` |  |
| 889 | 13 | `private Node segment(String svg, String words, boolean on, boolean offered, Runnable go, String tip)` |  |
| 904 | 7 | `Node moneys(Look at)` | The eight moneys with their rates at the term asked, the one borrowed in lit; at home they are quiet, and a press borrows abroad in that one. |
| 912 | 27 | `private Node moneyChip(Borrowing.MoneyChoice m, Borrowing.Ask ask, boolean open)` |  |
| 941 | 15 | `private Node risk(Borrowing.Ask ask)` | What owing in that money risks, in the model's figures: today's rate, what a fall of the city's money does, and what is already owed in it. |
| 958 | 13 | `private Node hold(Borrowing.Ask ask)` | Spend what comes in, or keep it as reserves. |

### more (lines 972-1052)

| line | len | member | says |
|---:|---:|---|---|
| 975 | 21 | `private Node more(Look at, boolean narrow)` | The rarer settings, one press away: the row that opens them, and they under it. |
| 997 | 7 | `static String capWords(Auction.Cap cap)` |  |
| 1005 | 29 | `private List<Node> inside(Look at, boolean narrow)` |  |
| 1036 | 16 | `private Node steps(Borrowing.Ask ask)` | ÷10 and ×10, and one unit of the amount's leading digit and a tenth of it each way. |

### THE QUOTE (lines 1053-1352)

| line | len | member | says |
|---:|---:|---|---|
| 1058 | 9 | `static String paperName(Borrowing.Ask ask)` | What the paper is called: "10-year bond", "6-month bill", "10-year callable bond". |
| 1069 | 3 | `static String paperWords(Borrowing.Ask ask)` | ...and where: ", at home", ", in euros". |
| 1074 | 3 | `static String termWords(Borrowing.Ask ask)` | "for 10 years", "for 6 months". |
| 1079 | 3 | `static String span(Borrowing.Ask ask)` | "10 years", "1 month": the term asked. |
| 1084 | 3 | `static String span(Look at)` | ...and what the paper quoted runs: a line reopened has its own months left, "9 years 4 months". |
| 1089 | 5 | `static String span(Borrowing.Ask ask, int months)` | A bill's months are months, a bond's years and the months over them. |
| 1096 | 3 | `private static String tone(Look at)` | The quote's colour: how the sale went - good at fair, amber with a tail, red short or at the highest yield; the world's price is good. |
| 1104 | 58 | `private VBox quoteCard(Look at, boolean dock)` | THE QUOTE: the rate, what the treasury receives, each month's cost and the interest in all; what it does to the city; who buys it; and the button, which books exactly this. |
| 1164 | 5 | **type** `static final class QuoteScroll extends ScrollPane` | The docked quote's body: as tall as its content at the dock's width while the window has the room, and scrolling where it has not. |
| 1165 | 3 | `protected double computePrefHeight(double width)` _(in BorrowScreen.QuoteScroll)_ |  |
| 1171 | 13 | `String nothing(Look at)` | Why there is no quote to press: nothing asked, the window abroad shut, no bid, a tiny sale; null where one sells. |
| 1185 | 33 | `private void quoted(VBox b, Look at)` |  |
| 1219 | 1 | `static String ratio(Borrowing.Effect e, double ratio)` |  |
| 1222 | 5 | `private static String rateWords(Borrowing.Effect e)` | What the borrowing does to the standing rate, in basis points. |
| 1229 | 10 | `private String howWords(Look at)` | How the sale went, and what the paper is: "Stops at fair, covered 1.58×. |
| 1241 | 10 | `private String warning(Look at)` | A sale the bids do not cover, or one that raises nothing after its fee; null where neither. |
| 1253 | 17 | `private String receiveWords(Look at)` | What the cash is for, and when it is owed back. |
| 1271 | 10 | `private String monthWords(Look at)` |  |
| 1282 | 10 | `private static String allWords(Look at)` |  |
| 1294 | 15 | `private Node buyers(Look at)` | WHO BUYS IT: the sale's buyers on a bar with their shares; abroad, the world at its price. |
| 1311 | 5 | `private String callLine(Look at)` | The call's line for the auction's card; null for paper that cannot be called. |
| 1318 | 20 | `Button borrowButton(Look at)` | The button: "Borrow D$598.1B for 10 years", which books the quote on show. |
| 1343 | 9 | `private Label footWords(Look at)` | Under the button: what the last press said, or what the button does. |

### the quote in four lines, for the ticket (lines 1353-1430)

| line | len | member | says |
|---:|---:|---|---|
| 1356 | 43 | `VBox quoteShort(Look at)` | The ticket's quote: the rate and what is received, the month and the interest in all, debt to GDP and the rating, and the button. |
| 1400 | 8 | `private static String shortMonth(Borrowing.Ask ask)` |  |
| 1410 | 6 | `private HBox pairs(String...parts)` | Words and figures in a line: the second part is a figure. |
| 1417 | 6 | `private static Label quiet(String words)` |  |
| 1424 | 6 | `private static Label strongFigure(String text, String tone)` |  |

### the pieces (lines 1431-1543)

| line | len | member | says |
|---:|---:|---|---|
| 1434 | 17 | `private static Node head(String title, String info, String says, Node act)` | A part's title, its (i), and at the right what it says or an act. |
| 1452 | 6 | `static Label caps(String words, String tone)` |  |
| 1459 | 8 | `private static Region dot(String tone)` |  |
| 1469 | 12 | `private static Node section(String title, String says)` | A title inside the quote, over a hairline, with what it says after it. |
| 1483 | 6 | `private static Node line(String name, String figure, String tone, String under)` | A line of the quote: its name, its figure at the right, and what it means under them. |
| 1491 | 11 | `private static Node move(String name, String was, String now, String tone, String under)` | ...that is a before and an after. |
| 1503 | 13 | `private static Node row(String name, Node figure, String under)` |  |
| 1518 | 4 | `static void choice(Region r, String padding, boolean on, Runnable go)` | A choice's ground: lit where it is the one chosen. |
| 1524 | 3 | `static void spent(Region r, String padding)` | ...and one that is not on offer. |
| 1529 | 8 | `static void press(Region r, String rest, String edge, String over, Runnable go)` | A press: its look at rest and under the pointer, and what it does. |
| 1538 | 5 | `static void tip(Node n, String words)` |  |

