# FundingPageCheck.java - 866 lines · 74 methods · 8 constants · harnesses

`ham/citybuildersim/FundingPageCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The two funding pages are wired to the model behind them: Build's page and the land office's, in the game's own window
> (ui/BuildScreen, ui/LandScreen; ui/FundingBench).
> 
> WHY (UX16, 2026-12-03). Jerus, 2026-11-27, on the page "buy on credit" opens: "should also be updated and show a few more options", and
> "a quick (change duration) dropdown". GapFundingCheck proves the model - GapFunding's ways and terms, the overdraft's room, what the cash
> covers - and a screen can still be wrong where a model is right: a card quoted at another term than the one it names, a dropdown that
> moves a field and not the page, a button that books what is no longer shown, an overdraft pressed with no room, a door that opens the
> borrow screen on another ask. Every figure a card shows is the model's for the term it names, and every button books exactly what its
> card shows - on both pages.
> 
> What this has to prove (BorrowCheck's trading town, its bidders handed what fills a sale, a house run short by half, five plots short by
> half; each page in a window of its own):
> 
>   1. The press opens today's page: a short run, a short purchase, is not placed and books nothing; the cards stand at GapFunding's
>      default terms and their quotes are the old page's to the bit (Game's own, and the land office's LandMap.card()'s), written on the page.
>   2. The dropdown: each term picked, through the chips the player presses, re-quotes its card at that term - GapFunding.paper() at the
>      page's cap, to the bit, written on the page - and the other card keeps its own; the pick survives the page drawn again as a month's
>      redraw draws it; a new press opens at today's terms again; the land office's map card stays at today's whatever its page's
>      dropdowns say.
>   3. Each card's button books exactly its card's quote, at a term off the default: the principal up by its face, the cash by its cash
>      less the order paid, the coupon a month by its own, the city's debt by its face, to the cent; and the order is placed.
>   4. The overdraft: the card's figures are GapFunding.overdraft()'s; its button places the order with the cash under by what the card
>      says it adds, the city's debt up by it, nothing issued, and nothing else goes under; with the room short, or the ceiling reached,
>      its button is held and a press places nothing.
>   5. Only what the cash covers: its press places exactly what the model says the cash covers, nothing borrowed, and on Build what is
>      left of a cut order is back on its card when the run came from the cards.
>   6. More ways to borrow: its press shows Finances' Borrow page with the borrow screen's ask GapFunding.moreAsk() for the page's gap and
>      the bond's term the dropdown names.
>   7. The months after each press close in the money audit, to its tolerance.
>   8. The line under each paper card (WGB1, Jerus's borrowing screenshots of 2026-12-14): the stop set against the same paper at the
>      same term with nothing asked - Borrow's fair yield for the term at no face, to the bit - so the points it lays on the ask are the
>      ask's and not the term's; it says when a shorter term is the saving, or when to ask for less, and its colour is the ask's cost.

**Uses:** [GapFunding](GapFunding.md) (53), [FundingBench](FundingBench.md) (43), [DebtQuote](DebtQuote.md) (36), [GapFundingCheck](GapFundingCheck.md) (24), [Borrowing](Borrowing.md) (13), [BuildingsTemplate](BuildingsTemplate.md) (12), [Auction](Auction.md) (12), [Game](Game.md) (9), [BorrowCheck](BorrowCheck.md) (6), [Palette](Palette.md) (6), [CentralBank](CentralBank.md) (5), [Pieces](Pieces.md) (4), [DebtMoneysCheck](DebtMoneysCheck.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [LandMap](LandMap.md) (2), [FrameBench](FrameBench.md) (1), [FollowBench](FollowBench.md) (1), [BuildingManager](BuildingManager.md) (1), [TreasuryCheck](TreasuryCheck.md) (1)

**Used by (1):** [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 141 | · the fixtures: a town and its window, a page opened on a short order |
| 310 | · what the harness reads of a card |
| 346 | · 1. the press opens today's page |
| 381 | · 2. the dropdown |
| 469 | · 3. each card's button books what its card shows |
| 506 | · 4. the overdraft |
| 581 | · 5. only what the cash covers |
| 697 | · 6. more ways to borrow |
| 726 | · 7. the months after close in the money audit |
| 759 | · 8. the credit line under each card (WGB1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 62 | `FundingPageCheck.CENT` | `BorrowCheck.CENT` | The model's unit is a thousand, so a cent is a hundred-thousandth of it. |
| 65 | `FundingPageCheck.ORDER` | `GapFundingCheck.ORDER` | How many of the order the fixture asks for: several, so the cash can cover some and not all. |
| 68 | `FundingPageCheck.BOND_TERM` | `10` | Jerus's terms off the default, for the books: a bond of 10 years and a bill of 12 months (each is one the dropdown offers, and neither is today's). |
| 69 | `FundingPageCheck.BILL_TERM` | `12` |  |
| 72 | `FundingPageCheck.MONTHS` | `2` | The months played after each press, for section 7. |
| 729 | `FundingPageCheck.audited` | `new LinkedHashMap<>()` | What each press was followed by: the months played after it, and whether each closed in the audit. |
| 732 | `FundingPageCheck.BOND` | `"the bond's button", BILL = "the bill's button", OVERDRAFT = "the overdraft's...` | The press kinds sections 3 to 5 follow with months, in the words they are filed under. |
| 773 | `FundingPageCheck.askLines` | `new LinkedHashMap<>()` | Section 8's verdicts on each page's credit lines, filed while section 1 has the page open (no town of its own: the suite's budget). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `static int fails` |  |
| 57 | `static int asserted` |  |
| 58 | `static PrintStream out` |  |
| 59 | `static PrintStream quiet` |  |
| 161 | `final Win w` |  |
| 162 | `final Game g` |  |
| 163 | `final FundingBench b` |  |
| 165 | `final String name, screen` | What the page is called in a line, and the screen it is on. |
| 208 | `final BuildingsTemplate house` |  |
| 209 | `final LinkedHashMap<BuildingsTemplate, Long> run` |  |
| 210 | `boolean cards` |  |
| 244 | `final List<Integer> ids` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 54 | 813 | **type** `public final class FundingPageCheck` | The two funding pages are wired to the model behind them: Build's page and the land office's, in the game's own window (ui/BuildScreen, ui/LandScreen; ui/FundingBench). |
| 74 | 5 | `static void check(String label, boolean ok)` |  |
| 80 | 6 | `static void cent(String label, double actual, double expected)` |  |
| 87 | 6 | `static void bit(String label, double actual, double expected)` |  |
| 95 | 1 | **type** `interface Work<T>` | A step that may fail to run at all: the section it is in is reported failed, and the next section runs. |
| 95 | 1 | `T run() throws Exception` _(in FundingPageCheck.Work)_ |  |
| 97 | 33 | `public static void main(String[] args)` |  |
| 131 | 9 | `static void section(String n, Work<Void> work)` |  |

### the fixtures: a town and its window, a page opened on a short order (lines 141-309)

| line | len | member | says |
|---:|---:|---|---|
| 144 | 3 | **type** `record Win(Game g, FundingBench b)` | A town and the window on it. |
| 145 | 1 | `GapFundingCheck.Books books()` _(in FundingPageCheck.Win)_ |  |
| 148 | 4 | `static Win open(String label) throws Exception` |  |
| 154 | 4 | `static long built(Game g, BuildingsTemplate t)` | Finished and building, of this building: what a placed order adds to. |
| 160 | 45 | **type** `abstract static class Page` | One funding page, as the harness meets it: how a press opens it, what its screen computes, and what the model says of the same order. |
| 167 | 7 | `Page(Win w, String name, String screen)` _(in FundingPageCheck.Page)_ |  |
| 176 | 1 | `abstract void opens() throws Exception` _(in FundingPageCheck.Page)_ | A new press on the order: the page opens, the order is not placed. |
| 178 | 1 | `abstract List<FundingBench.Card> cards() throws Exception` _(in FundingPageCheck.Page)_ | The paper cards the screen computes now, the bond's first. |
| 180 | 1 | `abstract double gap()` _(in FundingPageCheck.Page)_ | What the order is short of, by the model. |
| 182 | 1 | `abstract double invoice()` _(in FundingPageCheck.Page)_ | What the order costs, by the model: the run's invoice, the plots' price. |
| 184 | 1 | `abstract Auction.Cap cap() throws Exception` _(in FundingPageCheck.Page)_ | The cap the page's previews are quoted at. |
| 186 | 1 | `abstract int[] terms() throws Exception` _(in FundingPageCheck.Page)_ | The terms the page holds: {the bill's months, the bond's years}. |
| 188 | 1 | `abstract Way unfolded() throws Exception` _(in FundingPageCheck.Page)_ | Which dropdown is unfolded. |
| 190 | 1 | `abstract GapFunding.Quote overdraft() throws Exception` _(in FundingPageCheck.Page)_ | The overdraft card's quote, as the screen computes it. |
| 192 | 1 | `abstract long placed()` _(in FundingPageCheck.Page)_ | How much of the order stands placed: houses ordered, plots bought. |
| 194 | 1 | `abstract long total()` _(in FundingPageCheck.Page)_ | How much was asked. |
| 196 | 1 | `abstract DebtQuote old(Way way) throws Exception` _(in FundingPageCheck.Page)_ | The old page's quote for this paper, at today's term. |
| 198 | 1 | `abstract boolean refusesAnother() throws Exception` _(in FundingPageCheck.Page)_ | Whether another short order is refused, nothing booked. |
| 201 | 1 | `boolean onPage() throws Exception` _(in FundingPageCheck.Page)_ | Whether the page's funding is on show: Build's page is a screen of its own. |
| 203 | 1 | `void close() throws Exception` _(in FundingPageCheck.Page)_ |  |
| 207 | 34 | **type** `static final class BuildPage extends Page` | Build's page: a run of ORDER houses placed as the card's Build places it. |
| 212 | 5 | `BuildPage(Win w, BuildingsTemplate house, LinkedHashMap<BuildingsTemplate, Long> run)` _(in FundingPageCheck.BuildPage)_ |  |
| 218 | 3 | `void opens() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 221 | 1 | `List<FundingBench.Card> cards() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 222 | 1 | `double gap()` _(in FundingPageCheck.BuildPage)_ |  |
| 223 | 1 | `double invoice()` _(in FundingPageCheck.BuildPage)_ |  |
| 224 | 1 | `Auction.Cap cap() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 225 | 1 | `int[] terms() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 226 | 1 | `Way unfolded() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 227 | 1 | `GapFunding.Quote overdraft() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 228 | 1 | `long placed()` _(in FundingPageCheck.BuildPage)_ |  |
| 229 | 1 | `long total()` _(in FundingPageCheck.BuildPage)_ |  |
| 230 | 5 | `DebtQuote old(Way way) throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 235 | 5 | `boolean refusesAnother() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 243 | 31 | **type** `static final class LandPage extends Page` | The land office's page: five plots bought as the map's card's Buy buys them. |
| 246 | 4 | `LandPage(Win w, List<Integer> ids)` _(in FundingPageCheck.LandPage)_ |  |
| 252 | 1 | `boolean onPage() throws Exception` _(in FundingPageCheck.LandPage)_ | The funding unfolds in the land office (UX21 S7b: it was a screen of its own): the office on show with these plots' funding open on it. |
| 253 | 1 | `void opens() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 254 | 1 | `List<FundingBench.Card> cards() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 255 | 1 | `double gap()` _(in FundingPageCheck.LandPage)_ |  |
| 256 | 1 | `double invoice()` _(in FundingPageCheck.LandPage)_ |  |
| 257 | 1 | `Auction.Cap cap()` _(in FundingPageCheck.LandPage)_ |  |
| 258 | 1 | `int[] terms() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 259 | 1 | `Way unfolded() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 260 | 1 | `GapFunding.Quote overdraft() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 261 | 1 | `long placed()` _(in FundingPageCheck.LandPage)_ |  |
| 262 | 1 | `long total()` _(in FundingPageCheck.LandPage)_ |  |
| 263 | 5 | `DebtQuote old(Way way)` _(in FundingPageCheck.LandPage)_ |  |
| 268 | 5 | `boolean refusesAnother() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 276 | 3 | `static boolean bought(Game g, int id)` | True when this plot is no longer on the shelf: it was bought. |
| 281 | 13 | `static Page page(boolean land, String label, double share) throws Exception` | A page on a short order, its window open: the cash covers this share of the order's invoice. |
| 296 | 1 | **type** `interface PageWork` | The work taking a page, and handing nothing back. |
| 296 | 1 | `void run(Page p) throws Exception` _(in FundingPageCheck.PageWork)_ |  |
| 299 | 10 | `static void bothPages(String label, double share, PageWork work) throws Exception` | Both pages, one after the other, each closed when its work is done. |

### what the harness reads of a card (lines 310-345)

| line | len | member | says |
|---:|---:|---|---|
| 312 | 4 | `static FundingBench.Card cardOf(List<FundingBench.Card> cards, Way way)` |  |
| 317 | 3 | `static Press pressOf(Way way)` |  |
| 322 | 3 | `static String chip(Way way, int term)` | What a card's dropdown chip says: the term picked and a folded arrow. |
| 327 | 4 | `static boolean shows(List<String> says, FundingBench.Card c)` | The card as the page draws it: its name, rate line, ending, and the face and the cash it brings, each on the sheet. |
| 333 | 8 | `static boolean line(List<String> says, String...parts)` | Whether one line on the sheet carries every one of these figures. |
| 342 | 3 | `static int slot(Way way)` |  |

### 1. the press opens today's page (lines 346-380)

| line | len | member | says |
|---:|---:|---|---|
| 348 | 32 | `static Void today() throws Exception` |  |

### 2. the dropdown (lines 381-468)

| line | len | member | says |
|---:|---:|---|---|
| 383 | 85 | `static Void dropdown() throws Exception` |  |

### 3. each card's button books what its card shows (lines 469-505)

| line | len | member | says |
|---:|---:|---|---|
| 471 | 34 | `static Void eachBooks() throws Exception` |  |

### 4. the overdraft (lines 506-580)

| line | len | member | says |
|---:|---:|---|---|
| 509 | 5 | `static void roomFor(Page p, double adds) throws Exception` | The central bank's ceiling set so that its room holds the order twice over: months of the trailing revenue, as GapFundingCheck sets it. |
| 515 | 65 | `static Void overdraft() throws Exception` |  |

### 5. only what the cash covers (lines 581-696)

| line | len | member | says |
|---:|---:|---|---|
| 583 | 113 | `static Void cashCovers() throws Exception` |  |

### 6. more ways to borrow (lines 697-725)

| line | len | member | says |
|---:|---:|---|---|
| 699 | 26 | `static Void more() throws Exception` |  |

### 7. the months after close in the money audit (lines 726-758)

| line | len | member | says |
|---:|---:|---|---|
| 735 | 6 | `static void played(Page p, String kind) throws Exception` | Months played on the town after a press of this kind, each audited, filed for section 7. |
| 742 | 16 | `static Void audit()` |  |

### 8. the credit line under each card (WGB1) (lines 759-866)

| line | len | member | says |
|---:|---:|---|---|
| 762 | 4 | `static double askedOf(String line)` | A credit line's "+X pts for asking this much", read back off the page: 0 for "unchanged by this ask", NaN when it says neither. |
| 768 | 3 | `static String askVerdict(double askedPoints)` | The colour a credit line should be in, by what the size of the ask costs: DebtQuote's two dials, Palette's three verdicts. |
| 776 | 47 | `static void fileAskLines(Page p, List<FundingBench.Card> cards, List<String> says) throws Exception` | Files section 8's verdicts on the page open now: each paper card's credit line against the same paper at the same term with nothing asked. |
| 824 | 42 | `static Void askLine() throws Exception` |  |

