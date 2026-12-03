# MoneyPagesCheck.java - 1,940 lines · 76 methods · 10 constants · harnesses

`ham/citybuildersim/MoneyPagesCheck.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other,
> and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDials, ui/Danger, ui/TradePanel).
> 
> WHY (UX12, 2026-12-01). Study UX1's audit 4 (docs/studies/ux1): sixteen Bank pages with one alert on each, nine central bank tabs
> holding about two pages, its dials on three pages drawn three ways, an equity of minus 214% in grey and a profit in green beside a
> return of minus 405%. The pages were 1,480 px wide and the panel is 560. A page fails there by being cut and a control by saying
> what the model does not hold; neither throws.
> 
> WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.MoneyBench):
> 
>   1. NOTHING YET IS ONE LINE. In a city a month old the central bank's Holdings is one line with a door to the dial and no table, its
>      income of nothing one line, and neither Holdings nor History is a chip until it has something; a door to it still lands on it.
> 
>   2. IT FITS, in the panel and wide, at 1920 x 1080 and at the laptop's 1536 x 864, after a month, in a city of millions, with its banks in
>      danger, on a peg and in a band: every page of the two tabs opens in the panel, and Trade's with the choices that change what is on it
>      (the river, by business, every line, the year, an ask, a sale, a nation nothing was traded with); nothing stands past its side, no
>      words are cut short and none lie over others.
> 
>   3. THE DIALS, each one control. Its ends and its step are the model's, its thumb and its reading the value the model holds, on the
>      step or off it; one step moves the model one step (a staged dial its staged value alone, until Apply), a drag says what it will
>      set and sets it, and a step past an end is not offered. A choice lights the one in force and no other. What the rule or the law
>      refuses has no control or a shut one: a tied rate has no slider, gold with no price is shut, the auction share while the law
>      forbids buying. Under a peg and on gold the card says whose hand the rate is in and whose the spread is, as the model strikes it, and
>      in a band what the rule in force wants. "Leave it as it is" and Apply drop the card's own staging and nothing else's.
> 
>   4. THE DOORS. The policy rate's door, the figures' and every dial's land with the dial's card in view; a page named as it was before
>      (the nine tabs) lands on a page there is; the alerts' links land on the bank's pages.
> 
>   5. DANGER, from both sides of each of the model's lines (Danger), and on the pages: the central bank's equity, its loss, the year's
>      inflation in the header's own colour, the smoothed one off its target, trust, the advances at their ceiling, the two ratios, the
>      bank's profit and the money from abroad.
> 
>   6. ONE ALERT, ONCE: with the bank under its minimum no page of the central bank says it in a card, and the page that measures it says
>      it beside its gauge; with it failed, its funding's legend has the capital under nothing in red, its rescue is a card on the choice,
>      the Overview and Capital & owners, and one line with a door to it on the bank's other pages.
> 
>   7. KEPT: a redraw of the same month makes no node of a page in the panel, a month keeps nine in ten, and the page is equal to one
>      built new: in the panel, wide and back, and with a line of it come and gone.
> 
>   8. TRADE'S FIGURES AND DOORS. Its five figures are the model's, in the panel and wide; each is a door to its page, as the chips, a
>      partner's row, the gauges, "Buy reserves", the alerts' links and the map's "Its trade with us" are, and lands with the card it names
>      in view. "Open wide" opens the wide page with the table it names on show. A nation's figures say a fall in prices and leave out what
>      the world file does not have.
> 
>   9. THE HOME BOOK (HO1) HAS ITS LINES: Lending's card of the families has what they owe on credit lines and on homes, and the two are the
>      book the balance sheet's line has; without a home loan it has the book alone.
> 
>  10. THE BANK'S SWITCH REACHES ITS THREE PLACES (UX22): the commercial bank, the central bank and the bond market, in the panel and wide; the
>      choice page is gone; the bond market lists every issue with its figures and docks a bond's book; Finances' hub line has two doors there. It
>      holds what FinancesPanelCheck asserted of Finances' Money and bond market pages before they moved: Money's figures on the central bank's Money page,
>      the bond market's four figures, its tables adding up and equal to their headlines, the box that finds a bond, a bond's book.
> 
>  11. THE COMMERCIAL BANK'S OVERVIEW AND LENDING (UX22): the Overview's verdict, four figures and the ladder's rates are the model's, what to watch lines what the
>      model flags, its six doors open their pages, the trading desk is docked in the panel and a card of the wide page's column; Lending's four figures are the model's,
>      its rows every borrower worst first with the model's stage and the leverage bar's lines at its two constants, a row pressed docks its card, and the switch
>      "Its buildings lit" lights exactly the stage-2 sectors' buildings in amber and puts them out, with a borrower in stage 2 and with none.
> 
> {@code -Dmoney.only=3,5} runs the named sections alone.

**Uses:** [MoneyBench](MoneyBench.md) (302), [ForeignAccounts](ForeignAccounts.md) (36), [DebtManager](DebtManager.md) (32), [Danger](Danger.md) (31), [Bank](Bank.md) (29), [FinancesBench](FinancesBench.md) (17), [HoldingsRules](HoldingsRules.md) (16), [KeptBench](KeptBench.md) (16), [SectorStatements](SectorStatements.md) (14), [CorporateBond](CorporateBond.md) (13), [FollowBench](FollowBench.md) (10), [CentralBank](CentralBank.md) (10), [Sankey](Sankey.md) (9), [KeptCheck](KeptCheck.md) (8), [Money](Money.md) (8), [BusinessDebtManager](BusinessDebtManager.md) (8), [MapBuildings](MapBuildings.md) (7), [Expectations](Expectations.md) (5), [PartnerTrade](PartnerTrade.md) (5), [PartnersView](PartnersView.md) (5), [BondMarket](BondMarket.md) (5), [BankSheetFlow](BankSheetFlow.md) (5), [NationsMap](NationsMap.md) (5), [RendererBench](RendererBench.md) (4), [BankRules](BankRules.md) (4), [PriceIndex](PriceIndex.md) (4), [CityCalendar](CityCalendar.md) (4), [Sectors](Sectors.md) (4), [LongPlaytest](LongPlaytest.md) (3), [CapitalFlows](CapitalFlows.md) (3)... and 12 more

**Used by (1):** [SankeyCheck](SankeyCheck.md)

## Sections

| line | section |
|---:|---|
| 198 | 1. nothing yet |
| 242 | 2. it fits |
| 324 | 3. the dials |
| 587 | 4. the doors |
| 627 | 5. danger |
| 786 | 6. one alert, once |
| 831 | 7. kept |
| 923 | 10. the Bank's switch and the bond market (UX22) |
| 991 | · what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) |
| 1239 | 11. the commercial bank's Overview and Lending (UX22) |
| 1268 | 12. the commercial bank's books |
| 1674 | 9. what the bank lent on the families' homes (HO1) |
| 1735 | 8. Trade's figures and its doors |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 90 | `MoneyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 93 | `MoneyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 96 | `MoneyPagesCheck.SAME` | `1e-9` | Two of the model's figures are the same to this: a double's own rounding. |
| 99 | `MoneyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 301 | `MoneyPagesCheck.TIMES` | `10_000` | How many of each of its buildings the city of millions has. |
| 770 | `MoneyPagesCheck.TREASURY` | `1, CURRENCY = 4, MONTHS_SEEN = 4, YEAR = 5` | Slots of CentralBank.toSaveArray() and PriceIndex.toSaveArray(), asserted by the fixtures they cause. |
| 826 | `MoneyPagesCheck.WHOLE` | `List.of("bank/Overview", "bank/Its books", "bank/Its books/statement")` | The pages that draw the bank's action cards whole, a word of the rescue's card alone, and the failure's title. |
| 827 | `MoneyPagesCheck.RESCUE` | `"OF IT, THE CAPITAL TO REOPEN", FAILED = "The bank has failed"` |  |
| 1738 | `MoneyPagesCheck.FIVE` | `{ { "SOLD ABROAD", MoneyBench.GOODS }, { "BOUGHT ABROAD", MoneyBench.GOODS },...` | Where each of the five figures leads. |
| 1742 | `MoneyPagesCheck.WIDE` | `{ { MoneyBench.MONTH, "The balance of payments", "details ▾ the balance of pa...` | What each "Open wide" of the two tabs opens on the wide page: its page, how its line starts, and how the fold's own line starts when it is open ("" where the table is under no fold); # is the count the line starts with. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 79 | `static int fails` |  |
| 80 | `static PrintStream out` |  |
| 101 | `static Game g` |  |
| 102 | `static MoneyBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 77 | 1864 | **type** `public class MoneyPagesCheck` | The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other, and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDial... |
| 82 | 1 | `static void check(String label, boolean ok)` |  |
| 84 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 104 | 20 | `public static void main(String[] args) throws Exception` |  |
| 125 | 4 | `static boolean runs(int section)` |  |
| 130 | 30 | `static void run() throws Exception` |  |
| 162 | 17 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 180 | 1 | **type** `interface Work` |  |
| 180 | 1 | `void run() throws Exception` _(in MoneyPagesCheck.Work)_ |  |
| 183 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 193 | 1 | `static void month() throws Exception` |  |
| 196 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |

### 1. nothing yet (lines 198-241)

| line | len | member | says |
|---:|---:|---|---|
| 200 | 27 | `static void nothingYet() throws Exception` |  |
| 229 | 6 | `static Runnable put(CentralBank cb, double[] to) throws Exception` | The central bank put as an array says; what it returns puts it back (its two dials are kept outside the array). |
| 236 | 5 | `static void restore(CentralBank cb, double[] to, double share, double months)` |  |

### 2. it fits (lines 242-323)

| line | len | member | says |
|---:|---:|---|---|
| 244 | 49 | `static void fits() throws Exception` |  |
| 295 | 4 | `static void river(String city) throws Exception` | The river's bands are the ones the panel's river is tried with. |
| 304 | 14 | `static void everyPage(String city, boolean played, Runnable put) throws Exception` | The city put as it is told (with a month played on it, or as it stands), and every page of it in the panel and wide at the laptop's window. |
| 319 | 4 | `static void whole(String page) throws Exception` |  |

### 3. the dials (lines 324-586)

| line | len | member | says |
|---:|---:|---|---|
| 327 | 1 | **type** `interface Held` | A dial of the model's: what it holds, and the words for a value of it. |
| 327 | 1 | `double now()` _(in MoneyPagesCheck.Held)_ |  |
| 328 | 1 | **type** `interface Says` |  |
| 328 | 1 | `String of(double v)` _(in MoneyPagesCheck.Says)_ |  |
| 330 | 158 | `static void dials() throws Exception` |  |
| 490 | 32 | `static void hands(ForeignAccounts.Regime way) throws Exception` | Under a regime that ties the rate: the hand pressed is the one lit, and the words give the spread to whom the model does. |
| 523 | 4 | `static boolean pressed(ForeignAccounts.Regime r) throws Exception` |  |
| 529 | 6 | `static void regimes(String what, ForeignAccounts.Regime lit) throws Exception` | One way of the five is lit: the one named. |
| 536 | 1 | `static boolean onStep(double v, double step)` |  |
| 539 | 10 | `static void stands(String what, String card, String under, double min, double max, double step, Held held, Says says) throws Ex...` | A dial stands as the model has it: its ends, its step, its thumb and its reading. |
| 551 | 8 | `static void ends(String what, String card, String under, double min, double max, java.util.function.DoubleConsumer set) throws ...` | At an end of the model's the step past it is not offered, and the other is. |
| 561 | 25 | `static void atOnce(String what, String card, String under, double min, double max, double step, Held held, java.util.function.D...` | A dial set at once: as the model has it, one step at a time, dragged, off its step, and at its ends. |

### 4. the doors (lines 587-626)

| line | len | member | says |
|---:|---:|---|---|
| 590 | 5 | `static boolean lands(String dial) throws Exception` | A door that names a dial's card lands with the card in view. |
| 596 | 30 | `static void doors() throws Exception` |  |

### 5. danger (lines 627-785)

| line | len | member | says |
|---:|---:|---|---|
| 630 | 3 | `static void line(String what, String under, String wantUnder, String over, String wantOver)` | A line of the model's from both sides: the colour each side has. |
| 634 | 3 | `static String name(String tone)` |  |
| 639 | 9 | `static void shown(String what, String page, String label, String tone) throws Exception` | A figure of the page's top row is in its tone. |
| 649 | 119 | `static void danger() throws Exception` |  |
| 773 | 9 | `static void yearOf(PriceIndex px, double[] saved, double rise)` | A price index whose year's rise is this. |
| 784 | 1 | `static double equityAt(Bank bank, double cash)` | The bank's equity at a cash, by the model: its equity now less what its cash is over it. |

### 6. one alert, once (lines 786-830)

| line | len | member | says |
|---:|---:|---|---|
| 788 | 36 | `static void onceOnly() throws Exception` |  |
| 829 | 1 | `static int count(List<String> words, String said)` |  |

### 7. kept (lines 831-922)

| line | len | member | says |
|---:|---:|---|---|
| 833 | 59 | `static void kept(int expectedPages) throws Exception` |  |
| 894 | 19 | `static void comesAndGoes(KeptBench bench) throws Exception` | A nation nothing was traded with, then something, then nothing again: its card and its line are scopes of their own. |
| 914 | 8 | `static int stranger() throws Exception` |  |

### 10. the Bank's switch and the bond market (UX22) (lines 923-990)

| line | len | member | says |
|---:|---:|---|---|
| 931 | 59 | `static void switchPlaces() throws Exception` | 10. |

### what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) (lines 991-1238)

| line | len | member | says |
|---:|---:|---|---|
| 993 | 5 | `static CorporateBond largest()` |  |
| 999 | 1 | `static boolean same(double a, double c)` |  |
| 1001 | 1 | `static void close(String label, double a, double c)` |  |
| 1004 | 5 | `static FinancesBench.Table table() throws Exception` | The widest table on the page on show: the issues' (the picker's, in the panel, is the only one). |
| 1010 | 4 | `static FinancesBench.Line row(FinancesBench.Table t, String id)` |  |
| 1016 | 5 | `static List<String> rows(FinancesBench.Table t)` | The ids of a table's rows: "bonds:Retail" for a business, "bond:12" for a bond. |
| 1023 | 5 | `static List<String> bondRows()` | The row every bond has when the issues are laid by their due dates. |
| 1030 | 6 | `static void adds(String what, FinancesBench.Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 1038 | 11 | `static void issues(String what, int rows) throws Exception` | The issues' table adds up to the market's own figures, a row each. |
| 1051 | 4 | `static void is(String page, FinancesBench.Head h, String id, double model, String words)` | A figure is the model's, and the words it is drawn in are that figure's. |
| 1057 | 7 | `static void bondFits(String what) throws Exception` | The bond market's page in the panel fits its width, and draws the four figures of its head. |
| 1071 | 160 | `static void moved() throws Exception` | The figures of Finances' Money page, as the central bank's Money page draws them (M2, M0, what it holds, its equity, and the parts of M2 it gained in UX22), and everything FinancesPanelCheck asserted of Finances' bond... |
| 1233 | 5 | `static boolean monthKeeps() throws Exception` | A month stepped and the Bank still where it was: the redraw's check. |

### 11. the commercial bank's Overview and Lending (UX22) (lines 1239-1267)

| line | len | member | says |
|---:|---:|---|---|
| 1248 | 19 | `static void overviewAndLending() throws Exception` | 11. |

### 12. the commercial bank's books (lines 1268-1673)

| line | len | member | says |
|---:|---:|---|---|
| 1276 | 25 | `static void books() throws Exception` | Profit, Balance sheet and Capital & owners are one page, Its books, with a switch Picture \| Statement (UX22; mockups 11, 16 and 18): in the panel and laid wide, each old name lands on its part, each jump chip does, th... |
| 1303 | 16 | `static void booksLand(String form) throws Exception` | Each old name lands on Its books at its part, from the Overview's doors and from a name opened by the screen's own door; each jump chip does too. |
| 1321 | 64 | `static void picture(Bank bank, boolean wide, String form) throws Exception` | The Picture: the waterfall, the sheet as the model's Sankey, the year ago, both capital ratios, its owners and its record. |
| 1387 | 65 | `static void statements(Bank bank, boolean wide, String form) throws Exception` | The Statement: every row the statement keeps, each statement's comparison column, and every row with "lines at nothing" open. |
| 1454 | 5 | `static String missing(List<String> want, List<String> drawn)` | The ids of a list that a page does not draw, for a check's line. |
| 1461 | 15 | `static void kept(Bank bank) throws Exception` | The switch and the jump chips keep their choice through the clock's redraw, and a switch back draws the Picture again. |
| 1478 | 5 | `static java.util.Set<String> stageTwo(Bank bank)` | The sectors in stage 2, by the model's own count. |
| 1485 | 7 | `static String stagedSector()` | The first sector of the registry with works standing on the map: one the map by credit stage can light. |
| 1494 | 60 | `static void overview(Bank bank) throws Exception` | The Overview: the verdict on the gauge, four figures, what to watch, six doors, the ladder, the desk. |
| 1556 | 60 | `static void lendingRows(Bank bank, BusinessDebtManager credit, String staged) throws Exception` | Lending: four figures, a row a borrower worst first, the worst docked, a row pressed docks its card. |
| 1618 | 15 | `static boolean worstFirst(List<String> rows, Bank bank, BusinessDebtManager credit)` | Whether rows are in the order stage 2 first, then shut out, then the more leveraged. |
| 1635 | 38 | `static void mapByStage(Bank bank, String staged) throws Exception` | The map by credit stage: the switch lights the stage-2 sectors' buildings in amber and puts them out; with none in stage 2 it lights nothing. |

### 9. what the bank lent on the families' homes (HO1) (lines 1674-1734)

| line | len | member | says |
|---:|---:|---|---|
| 1675 | 28 | `static void homes() throws Exception` |  |
| 1708 | 16 | `static void sheetNote(boolean wide, String note, String what, String form) throws Exception` | The balance sheet's line of the families: on the panel's Statement view, named as the key names it (its note is that view's (i)); wide, its note opened on the sheet line by line: the two parts and what is insured, or ... |
| 1726 | 1 | `static String families() throws Exception` | What the page says of the families and the households, for a check's line. |
| 1729 | 5 | `static String after(String word) throws Exception` | The word after this one on the page. |

### 8. Trade's figures and its doors (lines 1735-1940)

| line | len | member | says |
|---:|---:|---|---|
| 1752 | 158 | `static void trade() throws Exception` |  |
| 1912 | 8 | `static int repeats(String line)` | How many of a line's parts "a (b)" have b the same as a: a figure said twice. |
| 1922 | 5 | `static void vault(double local)` | The vault put at this much of the city's money. |
| 1929 | 9 | `static String owe(String code) throws Exception` | The city owing in a money, by the desk abroad, and the proceeds not kept: what it said. |
| 1939 | 1 | `static String name(int nation)` |  |

