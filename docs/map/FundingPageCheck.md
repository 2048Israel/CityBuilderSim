# FundingPageCheck.java - 744 lines · 68 methods · 7 constants · harnesses

`ham/citybuildersim/FundingPageCheck.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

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

**Uses:** [GapFunding](GapFunding.md) (50), [FundingBench](FundingBench.md) (41), [GapFundingCheck](GapFundingCheck.md) (24), [Borrowing](Borrowing.md) (13), [BuildingsTemplate](BuildingsTemplate.md) (12), [Game](Game.md) (9), [DebtQuote](DebtQuote.md) (7), [BorrowCheck](BorrowCheck.md) (6), [Auction](Auction.md) (6), [CentralBank](CentralBank.md) (5), [DebtMoneysCheck](DebtMoneysCheck.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [LandMap](LandMap.md) (2), [FrameBench](FrameBench.md) (1), [FollowBench](FollowBench.md) (1), [BuildingManager](BuildingManager.md) (1), [TreasuryCheck](TreasuryCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 133 | · the fixtures: a town and its window, a page opened on a short order |
| 297 | · what the harness reads of a card |
| 333 | · 1. the press opens today's page |
| 367 | · 2. the dropdown |
| 455 | · 3. each card's button books what its card shows |
| 492 | · 4. the overdraft |
| 567 | · 5. only what the cash covers |
| 683 | · 6. more ways to borrow |
| 712 | · 7. the months after close in the money audit |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 55 | `FundingPageCheck.CENT` | `BorrowCheck.CENT` | The model's unit is a thousand, so a cent is a hundred-thousandth of it. |
| 58 | `FundingPageCheck.ORDER` | `GapFundingCheck.ORDER` | How many of the order the fixture asks for: several, so the cash can cover some and not all. |
| 61 | `FundingPageCheck.BOND_TERM` | `10` | Jerus's terms off the default, for the books: a bond of 10 years and a bill of 12 months (each is one the dropdown offers, and neither is today's). |
| 62 | `FundingPageCheck.BILL_TERM` | `12` |  |
| 65 | `FundingPageCheck.MONTHS` | `2` | The months played after each press, for section 7. |
| 715 | `FundingPageCheck.audited` | `new LinkedHashMap<>()` | What each press was followed by: the months played after it, and whether each closed in the audit. |
| 718 | `FundingPageCheck.BOND` | `"the bond's button", BILL = "the bill's button", OVERDRAFT = "the overdraft's...` | The press kinds sections 3 to 5 follow with months, in the words they are filed under. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `static int fails` |  |
| 50 | `static int asserted` |  |
| 51 | `static PrintStream out` |  |
| 52 | `static PrintStream quiet` |  |
| 153 | `final Win w` |  |
| 154 | `final Game g` |  |
| 155 | `final FundingBench b` |  |
| 157 | `final String name, screen` | What the page is called in a line, and the screen it is on. |
| 197 | `final BuildingsTemplate house` |  |
| 198 | `final LinkedHashMap<BuildingsTemplate, Long> run` |  |
| 199 | `boolean cards` |  |
| 233 | `final List<Integer> ids` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 47 | 698 | **type** `public final class FundingPageCheck` | The two funding pages are wired to the model behind them: Build's page and the land office's, in the game's own window (ui/BuildScreen, ui/LandScreen; ui/FundingBench). |
| 67 | 5 | `static void check(String label, boolean ok)` |  |
| 73 | 6 | `static void cent(String label, double actual, double expected)` |  |
| 80 | 6 | `static void bit(String label, double actual, double expected)` |  |
| 88 | 1 | **type** `interface Work<T>` | A step that may fail to run at all: the section it is in is reported failed, and the next section runs. |
| 88 | 1 | `T run() throws Exception` _(in FundingPageCheck.Work)_ |  |
| 90 | 32 | `public static void main(String[] args)` |  |
| 123 | 9 | `static void section(String n, Work<Void> work)` |  |

### the fixtures: a town and its window, a page opened on a short order (lines 133-296)

| line | len | member | says |
|---:|---:|---|---|
| 136 | 3 | **type** `record Win(Game g, FundingBench b)` | A town and the window on it. |
| 137 | 1 | `GapFundingCheck.Books books()` _(in FundingPageCheck.Win)_ |  |
| 140 | 4 | `static Win open(String label) throws Exception` |  |
| 146 | 4 | `static long built(Game g, BuildingsTemplate t)` | Finished and building, of this building: what a placed order adds to. |
| 152 | 42 | **type** `abstract static class Page` | One funding page, as the harness meets it: how a press opens it, what its screen computes, and what the model says of the same order. |
| 159 | 7 | `Page(Win w, String name, String screen)` _(in FundingPageCheck.Page)_ |  |
| 168 | 1 | `abstract void opens() throws Exception` _(in FundingPageCheck.Page)_ | A new press on the order: the page opens, the order is not placed. |
| 170 | 1 | `abstract List<FundingBench.Card> cards() throws Exception` _(in FundingPageCheck.Page)_ | The paper cards the screen computes now, the bond's first. |
| 172 | 1 | `abstract double gap()` _(in FundingPageCheck.Page)_ | What the order is short of, by the model. |
| 174 | 1 | `abstract double invoice()` _(in FundingPageCheck.Page)_ | What the order costs, by the model: the run's invoice, the plots' price. |
| 176 | 1 | `abstract Auction.Cap cap() throws Exception` _(in FundingPageCheck.Page)_ | The cap the page's previews are quoted at. |
| 178 | 1 | `abstract int[] terms() throws Exception` _(in FundingPageCheck.Page)_ | The terms the page holds: {the bill's months, the bond's years}. |
| 180 | 1 | `abstract Way unfolded() throws Exception` _(in FundingPageCheck.Page)_ | Which dropdown is unfolded. |
| 182 | 1 | `abstract GapFunding.Quote overdraft() throws Exception` _(in FundingPageCheck.Page)_ | The overdraft card's quote, as the screen computes it. |
| 184 | 1 | `abstract long placed()` _(in FundingPageCheck.Page)_ | How much of the order stands placed: houses ordered, plots bought. |
| 186 | 1 | `abstract long total()` _(in FundingPageCheck.Page)_ | How much was asked. |
| 188 | 1 | `abstract DebtQuote old(Way way) throws Exception` _(in FundingPageCheck.Page)_ | The old page's quote for this paper, at today's term. |
| 190 | 1 | `abstract boolean refusesAnother() throws Exception` _(in FundingPageCheck.Page)_ | Whether another short order is refused, nothing booked. |
| 192 | 1 | `void close() throws Exception` _(in FundingPageCheck.Page)_ |  |
| 196 | 34 | **type** `static final class BuildPage extends Page` | Build's page: a run of ORDER houses placed as the card's Build places it. |
| 201 | 5 | `BuildPage(Win w, BuildingsTemplate house, LinkedHashMap<BuildingsTemplate, Long> run)` _(in FundingPageCheck.BuildPage)_ |  |
| 207 | 3 | `void opens() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 210 | 1 | `List<FundingBench.Card> cards() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 211 | 1 | `double gap()` _(in FundingPageCheck.BuildPage)_ |  |
| 212 | 1 | `double invoice()` _(in FundingPageCheck.BuildPage)_ |  |
| 213 | 1 | `Auction.Cap cap() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 214 | 1 | `int[] terms() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 215 | 1 | `Way unfolded() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 216 | 1 | `GapFunding.Quote overdraft() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 217 | 1 | `long placed()` _(in FundingPageCheck.BuildPage)_ |  |
| 218 | 1 | `long total()` _(in FundingPageCheck.BuildPage)_ |  |
| 219 | 5 | `DebtQuote old(Way way) throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 224 | 5 | `boolean refusesAnother() throws Exception` _(in FundingPageCheck.BuildPage)_ |  |
| 232 | 29 | **type** `static final class LandPage extends Page` | The land office's page: five plots bought as the map's card's Buy buys them. |
| 235 | 4 | `LandPage(Win w, List<Integer> ids)` _(in FundingPageCheck.LandPage)_ |  |
| 240 | 1 | `void opens() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 241 | 1 | `List<FundingBench.Card> cards() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 242 | 1 | `double gap()` _(in FundingPageCheck.LandPage)_ |  |
| 243 | 1 | `double invoice()` _(in FundingPageCheck.LandPage)_ |  |
| 244 | 1 | `Auction.Cap cap()` _(in FundingPageCheck.LandPage)_ |  |
| 245 | 1 | `int[] terms() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 246 | 1 | `Way unfolded() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 247 | 1 | `GapFunding.Quote overdraft() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 248 | 1 | `long placed()` _(in FundingPageCheck.LandPage)_ |  |
| 249 | 1 | `long total()` _(in FundingPageCheck.LandPage)_ |  |
| 250 | 5 | `DebtQuote old(Way way)` _(in FundingPageCheck.LandPage)_ |  |
| 255 | 5 | `boolean refusesAnother() throws Exception` _(in FundingPageCheck.LandPage)_ |  |
| 263 | 3 | `static boolean bought(Game g, int id)` | True when this plot is no longer on the shelf: it was bought. |
| 268 | 13 | `static Page page(boolean land, String label, double share) throws Exception` | A page on a short order, its window open: the cash covers this share of the order's invoice. |
| 283 | 1 | **type** `interface PageWork` | The work taking a page, and handing nothing back. |
| 283 | 1 | `void run(Page p) throws Exception` _(in FundingPageCheck.PageWork)_ |  |
| 286 | 10 | `static void bothPages(String label, double share, PageWork work) throws Exception` | Both pages, one after the other, each closed when its work is done. |

### what the harness reads of a card (lines 297-332)

| line | len | member | says |
|---:|---:|---|---|
| 299 | 4 | `static FundingBench.Card cardOf(List<FundingBench.Card> cards, Way way)` |  |
| 304 | 3 | `static Press pressOf(Way way)` |  |
| 309 | 3 | `static String chip(Way way, int term)` | What a card's dropdown chip says: the term picked and a folded arrow. |
| 314 | 4 | `static boolean shows(List<String> says, FundingBench.Card c)` | The card as the page draws it: its name, rate line, ending, and the face and the cash it brings, each on the sheet. |
| 320 | 8 | `static boolean line(List<String> says, String...parts)` | Whether one line on the sheet carries every one of these figures. |
| 329 | 3 | `static int slot(Way way)` |  |

### 1. the press opens today's page (lines 333-366)

| line | len | member | says |
|---:|---:|---|---|
| 335 | 31 | `static Void today() throws Exception` |  |

### 2. the dropdown (lines 367-454)

| line | len | member | says |
|---:|---:|---|---|
| 369 | 85 | `static Void dropdown() throws Exception` |  |

### 3. each card's button books what its card shows (lines 455-491)

| line | len | member | says |
|---:|---:|---|---|
| 457 | 34 | `static Void eachBooks() throws Exception` |  |

### 4. the overdraft (lines 492-566)

| line | len | member | says |
|---:|---:|---|---|
| 495 | 5 | `static void roomFor(Page p, double adds) throws Exception` | The central bank's ceiling set so that its room holds the order twice over: months of the trailing revenue, as GapFundingCheck sets it. |
| 501 | 65 | `static Void overdraft() throws Exception` |  |

### 5. only what the cash covers (lines 567-682)

| line | len | member | says |
|---:|---:|---|---|
| 569 | 113 | `static Void cashCovers() throws Exception` |  |

### 6. more ways to borrow (lines 683-711)

| line | len | member | says |
|---:|---:|---|---|
| 685 | 26 | `static Void more() throws Exception` |  |

### 7. the months after close in the money audit (lines 712-744)

| line | len | member | says |
|---:|---:|---|---|
| 721 | 6 | `static void played(Page p, String kind) throws Exception` | Months played on the town after a press of this kind, each audited, filed for section 7. |
| 728 | 16 | `static Void audit()` |  |

