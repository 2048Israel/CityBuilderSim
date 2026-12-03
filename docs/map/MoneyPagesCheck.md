# MoneyPagesCheck.java - 1,496 lines · 63 methods · 10 constants · harnesses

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
> {@code -Dmoney.only=3,5} runs the named sections alone.

**Uses:** [MoneyBench](MoneyBench.md) (234), [ForeignAccounts](ForeignAccounts.md) (36), [DebtManager](DebtManager.md) (32), [Danger](Danger.md) (29), [FinancesBench](FinancesBench.md) (17), [HoldingsRules](HoldingsRules.md) (16), [KeptBench](KeptBench.md) (16), [CorporateBond](CorporateBond.md) (13), [FollowBench](FollowBench.md) (10), [CentralBank](CentralBank.md) (10), [Bank](Bank.md) (9), [KeptCheck](KeptCheck.md) (8), [Money](Money.md) (8), [Expectations](Expectations.md) (5), [PartnerTrade](PartnerTrade.md) (5), [PartnersView](PartnersView.md) (5), [BondMarket](BondMarket.md) (5), [NationsMap](NationsMap.md) (5), [RendererBench](RendererBench.md) (4), [BankRules](BankRules.md) (4), [PriceIndex](PriceIndex.md) (4), [CityCalendar](CityCalendar.md) (4), [LongPlaytest](LongPlaytest.md) (3), [CapitalFlows](CapitalFlows.md) (3), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [CityNeeds](CityNeeds.md) (2), [DebtMoneysCheck](DebtMoneysCheck.md) (2), [Game](Game.md) (1), [FrameBench](FrameBench.md) (1)... and 5 more

**Used by (1):** [SankeyCheck](SankeyCheck.md)

## Sections

| line | section |
|---:|---|
| 191 | 1. nothing yet |
| 235 | 2. it fits |
| 317 | 3. the dials |
| 580 | 4. the doors |
| 620 | 5. danger |
| 779 | 6. one alert, once |
| 824 | 7. kept |
| 917 | 10. the Bank's switch and the bond market (UX22) |
| 985 | · what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) |
| 1233 | 9. what the bank lent on the families' homes (HO1) |
| 1291 | 8. Trade's figures and its doors |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 85 | `MoneyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 88 | `MoneyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 91 | `MoneyPagesCheck.SAME` | `1e-9` | Two of the model's figures are the same to this: a double's own rounding. |
| 94 | `MoneyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 294 | `MoneyPagesCheck.TIMES` | `10_000` | How many of each of its buildings the city of millions has. |
| 763 | `MoneyPagesCheck.TREASURY` | `1, CURRENCY = 4, MONTHS_SEEN = 4, YEAR = 5` | Slots of CentralBank.toSaveArray() and PriceIndex.toSaveArray(), asserted by the fixtures they cause. |
| 819 | `MoneyPagesCheck.WHOLE` | `List.of("bank/Overview", "bank/Capital & owners")` | The pages that draw the bank's action cards whole, a word of the rescue's card alone, and the failure's title. |
| 820 | `MoneyPagesCheck.RESCUE` | `"OF IT, THE CAPITAL TO REOPEN", FAILED = "The bank has failed"` |  |
| 1294 | `MoneyPagesCheck.FIVE` | `{ { "SOLD ABROAD", MoneyBench.GOODS }, { "BOUGHT ABROAD", MoneyBench.GOODS },...` | Where each of the five figures leads. |
| 1298 | `MoneyPagesCheck.WIDE` | `{ { MoneyBench.MONTH, "The balance of payments", "details ▾ the balance of pa...` | What each "Open wide" of the two tabs opens on the wide page: its page, how its line starts, and how the fold's own line starts when it is open ("" where the table is under no fold); # is the count the line starts with. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 74 | `static int fails` |  |
| 75 | `static PrintStream out` |  |
| 96 | `static Game g` |  |
| 97 | `static MoneyBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 72 | 1425 | **type** `public class MoneyPagesCheck` | The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other, and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDial... |
| 77 | 1 | `static void check(String label, boolean ok)` |  |
| 79 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 99 | 20 | `public static void main(String[] args) throws Exception` |  |
| 120 | 4 | `static boolean runs(int section)` |  |
| 125 | 28 | `static void run() throws Exception` |  |
| 155 | 17 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 173 | 1 | **type** `interface Work` |  |
| 173 | 1 | `void run() throws Exception` _(in MoneyPagesCheck.Work)_ |  |
| 176 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 186 | 1 | `static void month() throws Exception` |  |
| 189 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |

### 1. nothing yet (lines 191-234)

| line | len | member | says |
|---:|---:|---|---|
| 193 | 27 | `static void nothingYet() throws Exception` |  |
| 222 | 6 | `static Runnable put(CentralBank cb, double[] to) throws Exception` | The central bank put as an array says; what it returns puts it back (its two dials are kept outside the array). |
| 229 | 5 | `static void restore(CentralBank cb, double[] to, double share, double months)` |  |

### 2. it fits (lines 235-316)

| line | len | member | says |
|---:|---:|---|---|
| 237 | 49 | `static void fits() throws Exception` |  |
| 288 | 4 | `static void river(String city) throws Exception` | The river's bands are the ones the panel's river is tried with. |
| 297 | 14 | `static void everyPage(String city, boolean played, Runnable put) throws Exception` | The city put as it is told (with a month played on it, or as it stands), and every page of it in the panel and wide at the laptop's window. |
| 312 | 4 | `static void whole(String page) throws Exception` |  |

### 3. the dials (lines 317-579)

| line | len | member | says |
|---:|---:|---|---|
| 320 | 1 | **type** `interface Held` | A dial of the model's: what it holds, and the words for a value of it. |
| 320 | 1 | `double now()` _(in MoneyPagesCheck.Held)_ |  |
| 321 | 1 | **type** `interface Says` |  |
| 321 | 1 | `String of(double v)` _(in MoneyPagesCheck.Says)_ |  |
| 323 | 158 | `static void dials() throws Exception` |  |
| 483 | 32 | `static void hands(ForeignAccounts.Regime way) throws Exception` | Under a regime that ties the rate: the hand pressed is the one lit, and the words give the spread to whom the model does. |
| 516 | 4 | `static boolean pressed(ForeignAccounts.Regime r) throws Exception` |  |
| 522 | 6 | `static void regimes(String what, ForeignAccounts.Regime lit) throws Exception` | One way of the five is lit: the one named. |
| 529 | 1 | `static boolean onStep(double v, double step)` |  |
| 532 | 10 | `static void stands(String what, String card, String under, double min, double max, double step, Held held, Says says) throws Ex...` | A dial stands as the model has it: its ends, its step, its thumb and its reading. |
| 544 | 8 | `static void ends(String what, String card, String under, double min, double max, java.util.function.DoubleConsumer set) throws ...` | At an end of the model's the step past it is not offered, and the other is. |
| 554 | 25 | `static void atOnce(String what, String card, String under, double min, double max, double step, Held held, java.util.function.D...` | A dial set at once: as the model has it, one step at a time, dragged, off its step, and at its ends. |

### 4. the doors (lines 580-619)

| line | len | member | says |
|---:|---:|---|---|
| 583 | 5 | `static boolean lands(String dial) throws Exception` | A door that names a dial's card lands with the card in view. |
| 589 | 30 | `static void doors() throws Exception` |  |

### 5. danger (lines 620-778)

| line | len | member | says |
|---:|---:|---|---|
| 623 | 3 | `static void line(String what, String under, String wantUnder, String over, String wantOver)` | A line of the model's from both sides: the colour each side has. |
| 627 | 3 | `static String name(String tone)` |  |
| 632 | 9 | `static void shown(String what, String page, String label, String tone) throws Exception` | A figure of the page's top row is in its tone. |
| 642 | 119 | `static void danger() throws Exception` |  |
| 766 | 9 | `static void yearOf(PriceIndex px, double[] saved, double rise)` | A price index whose year's rise is this. |
| 777 | 1 | `static double equityAt(Bank bank, double cash)` | The bank's equity at a cash, by the model: its equity now less what its cash is over it. |

### 6. one alert, once (lines 779-823)

| line | len | member | says |
|---:|---:|---|---|
| 781 | 36 | `static void onceOnly() throws Exception` |  |
| 822 | 1 | `static int count(List<String> words, String said)` |  |

### 7. kept (lines 824-916)

| line | len | member | says |
|---:|---:|---|---|
| 826 | 60 | `static void kept(int expectedPages) throws Exception` |  |
| 888 | 19 | `static void comesAndGoes(KeptBench bench) throws Exception` | A nation nothing was traded with, then something, then nothing again: its card and its line are scopes of their own. |
| 908 | 8 | `static int stranger() throws Exception` |  |

### 10. the Bank's switch and the bond market (UX22) (lines 917-984)

| line | len | member | says |
|---:|---:|---|---|
| 925 | 59 | `static void switchPlaces() throws Exception` | 10. |

### what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) (lines 985-1232)

| line | len | member | says |
|---:|---:|---|---|
| 987 | 5 | `static CorporateBond largest()` |  |
| 993 | 1 | `static boolean same(double a, double c)` |  |
| 995 | 1 | `static void close(String label, double a, double c)` |  |
| 998 | 5 | `static FinancesBench.Table table() throws Exception` | The widest table on the page on show: the issues' (the picker's, in the panel, is the only one). |
| 1004 | 4 | `static FinancesBench.Line row(FinancesBench.Table t, String id)` |  |
| 1010 | 5 | `static List<String> rows(FinancesBench.Table t)` | The ids of a table's rows: "bonds:Retail" for a business, "bond:12" for a bond. |
| 1017 | 5 | `static List<String> bondRows()` | The row every bond has when the issues are laid by their due dates. |
| 1024 | 6 | `static void adds(String what, FinancesBench.Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 1032 | 11 | `static void issues(String what, int rows) throws Exception` | The issues' table adds up to the market's own figures, a row each. |
| 1045 | 4 | `static void is(String page, FinancesBench.Head h, String id, double model, String words)` | A figure is the model's, and the words it is drawn in are that figure's. |
| 1051 | 7 | `static void bondFits(String what) throws Exception` | The bond market's page in the panel fits its width, and draws the four figures of its head. |
| 1065 | 160 | `static void moved() throws Exception` | The figures of Finances' Money page, as the central bank's Money page draws them (M2, M0, what it holds, its equity, and the parts of M2 it gained in UX22), and everything FinancesPanelCheck asserted of Finances' bond... |
| 1227 | 5 | `static boolean monthKeeps() throws Exception` | A month stepped and the Bank still where it was: the redraw's check. |

### 9. what the bank lent on the families' homes (HO1) (lines 1233-1290)

| line | len | member | says |
|---:|---:|---|---|
| 1234 | 28 | `static void homes() throws Exception` |  |
| 1267 | 13 | `static void sheetNote(boolean wide, String note, String what, String form) throws Exception` | The balance sheet's line of the families: on the panel's Statement view, named as the key names it (its note is that view's (i)); wide, its note opened on the sheet line by line: the two parts and what is insured, or ... |
| 1282 | 1 | `static String families() throws Exception` | What the page says of the families and the households, for a check's line. |
| 1285 | 5 | `static String after(String word) throws Exception` | The word after this one on the page. |

### 8. Trade's figures and its doors (lines 1291-1496)

| line | len | member | says |
|---:|---:|---|---|
| 1308 | 158 | `static void trade() throws Exception` |  |
| 1468 | 8 | `static int repeats(String line)` | How many of a line's parts "a (b)" have b the same as a: a figure said twice. |
| 1478 | 5 | `static void vault(double local)` | The vault put at this much of the city's money. |
| 1485 | 9 | `static String owe(String code) throws Exception` | The city owing in a money, by the desk abroad, and the proceeds not kept: what it said. |
| 1495 | 1 | `static String name(int nation)` |  |

