# MoneyPagesCheck.java - 2,349 lines · 84 methods · 10 constants · harnesses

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
>  13. THE CENTRAL BANK'S OVERVIEW AND ITS DIALS (UX22): the Overview's verdict says inflation and the target as the model has them in Danger.inflation's colour, four figures, its sheet and
>      month in three lines, six cells of what it sets (what it lends the city against its ceiling the model's, red at the ceiling), Money docked in the panel and a card of the wide
>      page's column, Inflation & trust no page and its door landing on the card; the dials' verdict, the market's path, the regime as the model's (staged, then applied, as Policy's),
> ... (9 more lines in the source)

**Uses:** [MoneyBench](MoneyBench.md) (453), [ForeignAccounts](ForeignAccounts.md) (43), [Danger](Danger.md) (37), [DebtManager](DebtManager.md) (35), [Bank](Bank.md) (29), [KeptBench](KeptBench.md) (20), [SectorStatements](SectorStatements.md) (18), [FinancesBench](FinancesBench.md) (17), [HoldingsRules](HoldingsRules.md) (16), [CentralBank](CentralBank.md) (13), [CorporateBond](CorporateBond.md) (13), [FollowBench](FollowBench.md) (10), [Money](Money.md) (9), [Sankey](Sankey.md) (9), [KeptCheck](KeptCheck.md) (8), [BusinessDebtManager](BusinessDebtManager.md) (8), [Game](Game.md) (7), [MapBuildings](MapBuildings.md) (7), [PriceIndex](PriceIndex.md) (6), [Expectations](Expectations.md) (6), [PartnerTrade](PartnerTrade.md) (5), [PartnersView](PartnersView.md) (5), [BondMarket](BondMarket.md) (5), [CityCalendar](CityCalendar.md) (5), [BankSheetFlow](BankSheetFlow.md) (5), [NationsMap](NationsMap.md) (5), [RendererBench](RendererBench.md) (4), [BankRules](BankRules.md) (4), [Sectors](Sectors.md) (4), [CentralBankStatements](CentralBankStatements.md) (4)... and 14 more

**Used by (1):** [SankeyCheck](SankeyCheck.md)

## Sections

| line | section |
|---:|---|
| 211 | 1. nothing yet |
| 256 | 2. it fits |
| 338 | 3. the dials |
| 601 | 4. the doors |
| 641 | 5. danger |
| 800 | 6. one alert, once |
| 845 | 7. kept |
| 940 | 10. the Bank's switch and the bond market (UX22) |
| 1008 | · what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) |
| 1256 | 11. the commercial bank's Overview and Lending (UX22) |
| 1285 | 12. the commercial bank's books |
| 1691 | 13. the central bank's Overview and its dials (UX22) |
| 1909 | 14. the central bank's books: one page, Picture \| Statement (UX22) |
| 2083 | 9. what the bank lent on the families' homes (HO1) |
| 2144 | 8. Trade's figures and its doors |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 101 | `MoneyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 104 | `MoneyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 107 | `MoneyPagesCheck.SAME` | `1e-9` | Two of the model's figures are the same to this: a double's own rounding. |
| 110 | `MoneyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 315 | `MoneyPagesCheck.TIMES` | `10_000` | How many of each of its buildings the city of millions has. |
| 784 | `MoneyPagesCheck.TREASURY` | `1, CURRENCY = 4, MONTHS_SEEN = 4, YEAR = 5` | Slots of CentralBank.toSaveArray() and PriceIndex.toSaveArray(), asserted by the fixtures they cause. |
| 840 | `MoneyPagesCheck.WHOLE` | `List.of("bank/Overview", "bank/Its books", "bank/Its books/statement")` | The pages that draw the bank's action cards whole, a word of the rescue's card alone, and the failure's title. |
| 841 | `MoneyPagesCheck.RESCUE` | `"OF IT, THE CAPITAL TO REOPEN", FAILED = "The bank has failed"` |  |
| 2147 | `MoneyPagesCheck.FIVE` | `{ { "SOLD ABROAD", MoneyBench.GOODS }, { "BOUGHT ABROAD", MoneyBench.GOODS },...` | Where each of the five figures leads. |
| 2151 | `MoneyPagesCheck.WIDE` | `{ { MoneyBench.MONTH, "The balance of payments", "details ▾ the balance of pa...` | What each "Open wide" of the two tabs opens on the wide page: its page, how its line starts, and how the fold's own line starts when it is open ("" where the table is under no fold); # is the count the line starts with. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 90 | `static int fails` |  |
| 91 | `static PrintStream out` |  |
| 112 | `static Game g` |  |
| 113 | `static MoneyBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 88 | 2262 | **type** `public class MoneyPagesCheck` | The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other, and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDial... |
| 93 | 1 | `static void check(String label, boolean ok)` |  |
| 95 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 115 | 20 | `public static void main(String[] args) throws Exception` |  |
| 136 | 4 | `static boolean runs(int section)` |  |
| 141 | 32 | `static void run() throws Exception` |  |
| 175 | 17 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 193 | 1 | **type** `interface Work` |  |
| 193 | 1 | `void run() throws Exception` _(in MoneyPagesCheck.Work)_ |  |
| 196 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 206 | 1 | `static void month() throws Exception` |  |
| 209 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |

### 1. nothing yet (lines 211-255)

| line | len | member | says |
|---:|---:|---|---|
| 213 | 28 | `static void nothingYet() throws Exception` |  |
| 243 | 6 | `static Runnable put(CentralBank cb, double[] to) throws Exception` | The central bank put as an array says; what it returns puts it back (its two dials are kept outside the array). |
| 250 | 5 | `static void restore(CentralBank cb, double[] to, double share, double months)` |  |

### 2. it fits (lines 256-337)

| line | len | member | says |
|---:|---:|---|---|
| 258 | 49 | `static void fits() throws Exception` |  |
| 309 | 4 | `static void river(String city) throws Exception` | The river's bands are the ones the panel's river is tried with. |
| 318 | 14 | `static void everyPage(String city, boolean played, Runnable put) throws Exception` | The city put as it is told (with a month played on it, or as it stands), and every page of it in the panel and wide at the laptop's window. |
| 333 | 4 | `static void whole(String page) throws Exception` |  |

### 3. the dials (lines 338-600)

| line | len | member | says |
|---:|---:|---|---|
| 341 | 1 | **type** `interface Held` | A dial of the model's: what it holds, and the words for a value of it. |
| 341 | 1 | `double now()` _(in MoneyPagesCheck.Held)_ |  |
| 342 | 1 | **type** `interface Says` |  |
| 342 | 1 | `String of(double v)` _(in MoneyPagesCheck.Says)_ |  |
| 344 | 158 | `static void dials() throws Exception` |  |
| 504 | 32 | `static void hands(ForeignAccounts.Regime way) throws Exception` | Under a regime that ties the rate: the hand pressed is the one lit, and the words give the spread to whom the model does. |
| 537 | 4 | `static boolean pressed(ForeignAccounts.Regime r) throws Exception` |  |
| 543 | 6 | `static void regimes(String what, ForeignAccounts.Regime lit) throws Exception` | One way of the five is lit: the one named. |
| 550 | 1 | `static boolean onStep(double v, double step)` |  |
| 553 | 10 | `static void stands(String what, String card, String under, double min, double max, double step, Held held, Says says) throws Ex...` | A dial stands as the model has it: its ends, its step, its thumb and its reading. |
| 565 | 8 | `static void ends(String what, String card, String under, double min, double max, java.util.function.DoubleConsumer set) throws ...` | At an end of the model's the step past it is not offered, and the other is. |
| 575 | 25 | `static void atOnce(String what, String card, String under, double min, double max, double step, Held held, java.util.function.D...` | A dial set at once: as the model has it, one step at a time, dragged, off its step, and at its ends. |

### 4. the doors (lines 601-640)

| line | len | member | says |
|---:|---:|---|---|
| 604 | 5 | `static boolean lands(String dial) throws Exception` | A door that names a dial's card lands with the card in view. |
| 610 | 30 | `static void doors() throws Exception` |  |

### 5. danger (lines 641-799)

| line | len | member | says |
|---:|---:|---|---|
| 644 | 3 | `static void line(String what, String under, String wantUnder, String over, String wantOver)` | A line of the model's from both sides: the colour each side has. |
| 648 | 3 | `static String name(String tone)` |  |
| 653 | 9 | `static void shown(String what, String page, String label, String tone) throws Exception` | A figure of the page's top row is in its tone. |
| 663 | 119 | `static void danger() throws Exception` |  |
| 787 | 9 | `static void yearOf(PriceIndex px, double[] saved, double rise)` | A price index whose year's rise is this. |
| 798 | 1 | `static double equityAt(Bank bank, double cash)` | The bank's equity at a cash, by the model: its equity now less what its cash is over it. |

### 6. one alert, once (lines 800-844)

| line | len | member | says |
|---:|---:|---|---|
| 802 | 36 | `static void onceOnly() throws Exception` |  |
| 843 | 1 | `static int count(List<String> words, String said)` |  |

### 7. kept (lines 845-939)

| line | len | member | says |
|---:|---:|---|---|
| 847 | 62 | `static void kept(int expectedPages) throws Exception` |  |
| 911 | 19 | `static void comesAndGoes(KeptBench bench) throws Exception` | A nation nothing was traded with, then something, then nothing again: its card and its line are scopes of their own. |
| 931 | 8 | `static int stranger() throws Exception` |  |

### 10. the Bank's switch and the bond market (UX22) (lines 940-1007)

| line | len | member | says |
|---:|---:|---|---|
| 948 | 59 | `static void switchPlaces() throws Exception` | 10. |

### what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) (lines 1008-1255)

| line | len | member | says |
|---:|---:|---|---|
| 1010 | 5 | `static CorporateBond largest()` |  |
| 1016 | 1 | `static boolean same(double a, double c)` |  |
| 1018 | 1 | `static void close(String label, double a, double c)` |  |
| 1021 | 5 | `static FinancesBench.Table table() throws Exception` | The widest table on the page on show: the issues' (the picker's, in the panel, is the only one). |
| 1027 | 4 | `static FinancesBench.Line row(FinancesBench.Table t, String id)` |  |
| 1033 | 5 | `static List<String> rows(FinancesBench.Table t)` | The ids of a table's rows: "bonds:Retail" for a business, "bond:12" for a bond. |
| 1040 | 5 | `static List<String> bondRows()` | The row every bond has when the issues are laid by their due dates. |
| 1047 | 6 | `static void adds(String what, FinancesBench.Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 1055 | 11 | `static void issues(String what, int rows) throws Exception` | The issues' table adds up to the market's own figures, a row each. |
| 1068 | 4 | `static void is(String page, FinancesBench.Head h, String id, double model, String words)` | A figure is the model's, and the words it is drawn in are that figure's. |
| 1074 | 7 | `static void bondFits(String what) throws Exception` | The bond market's page in the panel fits its width, and draws the four figures of its head. |
| 1088 | 160 | `static void moved() throws Exception` | The figures of Finances' Money page, as the central bank's Money page draws them (M2, M0, what it holds, its equity, and the parts of M2 it gained in UX22), and everything FinancesPanelCheck asserted of Finances' bond... |
| 1250 | 5 | `static boolean monthKeeps() throws Exception` | A month stepped and the Bank still where it was: the redraw's check. |

### 11. the commercial bank's Overview and Lending (UX22) (lines 1256-1284)

| line | len | member | says |
|---:|---:|---|---|
| 1265 | 19 | `static void overviewAndLending() throws Exception` | 11. |

### 12. the commercial bank's books (lines 1285-1690)

| line | len | member | says |
|---:|---:|---|---|
| 1293 | 25 | `static void books() throws Exception` | Profit, Balance sheet and Capital & owners are one page, Its books, with a switch Picture \| Statement (UX22; mockups 11, 16 and 18): in the panel and laid wide, each old name lands on its part, each jump chip does, th... |
| 1320 | 16 | `static void booksLand(String form) throws Exception` | Each old name lands on Its books at its part, from the Overview's doors and from a name opened by the screen's own door; each jump chip does too. |
| 1338 | 64 | `static void picture(Bank bank, boolean wide, String form) throws Exception` | The Picture: the waterfall, the sheet as the model's Sankey, the year ago, both capital ratios, its owners and its record. |
| 1404 | 65 | `static void statements(Bank bank, boolean wide, String form) throws Exception` | The Statement: every row the statement keeps, each statement's comparison column, and every row with "lines at nothing" open. |
| 1471 | 5 | `static String missing(List<String> want, List<String> drawn)` | The ids of a list that a page does not draw, for a check's line. |
| 1478 | 15 | `static void kept(Bank bank) throws Exception` | The switch and the jump chips keep their choice through the clock's redraw, and a switch back draws the Picture again. |
| 1495 | 5 | `static java.util.Set<String> stageTwo(Bank bank)` | The sectors in stage 2, by the model's own count. |
| 1502 | 7 | `static String stagedSector()` | The first sector of the registry with works standing on the map: one the map by credit stage can light. |
| 1511 | 60 | `static void overview(Bank bank) throws Exception` | The Overview: the verdict on the gauge, four figures, what to watch, six doors, the ladder, the desk. |
| 1573 | 60 | `static void lendingRows(Bank bank, BusinessDebtManager credit, String staged) throws Exception` | Lending: four figures, a row a borrower worst first, the worst docked, a row pressed docks its card. |
| 1635 | 15 | `static boolean worstFirst(List<String> rows, Bank bank, BusinessDebtManager credit)` | Whether rows are in the order stage 2 first, then shut out, then the more leveraged. |
| 1652 | 38 | `static void mapByStage(Bank bank, String staged) throws Exception` | The map by credit stage: the switch lights the stage-2 sectors' buildings in amber and puts them out; with none in stage 2 it lights nothing. |

### 13. the central bank's Overview and its dials (UX22) (lines 1691-1908)

| line | len | member | says |
|---:|---:|---|---|
| 1694 | 4 | `static boolean says(List<String> words, String...these)` | What the page says on its Overview in the panel and wide: the words of the model's own figures, each looked for as the screen writes them. |
| 1708 | 200 | `static void centralOverviewAndDials() throws Exception` | 13. |

### 14. the central bank's books: one page, Picture | Statement (UX22) (lines 1909-2082)

| line | len | member | says |
|---:|---:|---|---|
| 1918 | 24 | `static void centralBooks() throws Exception` | Income, Balance sheet and Money are one page of the central bank, Its books, with the switch Picture \| Statement (UX22, mockup 17 of study UX19C): an old name of the three, and each figure at the top that was a door t... |
| 1944 | 24 | `static void centralLands(boolean wide, String form) throws Exception` | Each old name lands on Its books, and each figure that was a door to one of the three lands on its part; each jump chip does too and lights. |
| 1970 | 20 | `static void centralPicture(CentralBank cb, boolean wide, String form) throws Exception` | The Picture: what the three pages drew over their statements - their ratios, and the money's cards - and no statement. |
| 1992 | 64 | `static void centralStatements(boolean wide, String form) throws Exception` | The Statement: the three statements, each row the statement keeps drawn with today's figure, each against its comparison, and the lines at nothing. |
| 2058 | 7 | `static boolean openNil(String key)` | Whether one of the central bank's statements' "lines at nothing" is open. |
| 2067 | 15 | `static void centralKept() throws Exception` | The switch and the jump chips keep their choice through the clock's redraw, and a switch back draws the Picture again. |

### 9. what the bank lent on the families' homes (HO1) (lines 2083-2143)

| line | len | member | says |
|---:|---:|---|---|
| 2084 | 28 | `static void homes() throws Exception` |  |
| 2117 | 16 | `static void sheetNote(boolean wide, String note, String what, String form) throws Exception` | The balance sheet's line of the families: on the panel's Statement view, named as the key names it (its note is that view's (i)); wide, its note opened on the sheet line by line: the two parts and what is insured, or ... |
| 2135 | 1 | `static String families() throws Exception` | What the page says of the families and the households, for a check's line. |
| 2138 | 5 | `static String after(String word) throws Exception` | The word after this one on the page. |

### 8. Trade's figures and its doors (lines 2144-2349)

| line | len | member | says |
|---:|---:|---|---|
| 2161 | 158 | `static void trade() throws Exception` |  |
| 2321 | 8 | `static int repeats(String line)` | How many of a line's parts "a (b)" have b the same as a: a figure said twice. |
| 2331 | 5 | `static void vault(double local)` | The vault put at this much of the city's money. |
| 2338 | 9 | `static String owe(String code) throws Exception` | The city owing in a money, by the desk abroad, and the proceeds not kept: what it said. |
| 2348 | 1 | `static String name(int nation)` |  |

