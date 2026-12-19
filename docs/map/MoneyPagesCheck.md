# MoneyPagesCheck.java - 3,447 lines · 126 methods · 21 constants · harnesses

`ham/citybuildersim/MoneyPagesCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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
> ... (23 more lines in the source)

**Uses:** [MoneyBench](MoneyBench.md) (551), [CentralBankStatements](CentralBankStatements.md) (100), [SectorStatements](SectorStatements.md) (81), [Bank](Bank.md) (74), [ForeignAccounts](ForeignAccounts.md) (70), [LoanPackage](LoanPackage.md) (56), [CentralBank](CentralBank.md) (40), [Danger](Danger.md) (37), [DebtManager](DebtManager.md) (35), [KeptBench](KeptBench.md) (26), [Game](Game.md) (20), [FinancesBench](FinancesBench.md) (20), [Sankey](Sankey.md) (20), [Money](Money.md) (19), [FollowBench](FollowBench.md) (17), [HoldingsRules](HoldingsRules.md) (16), [HousingView](HousingView.md) (15), [CorporateBond](CorporateBond.md) (13), [CapitalFlows](CapitalFlows.md) (8), [KeptCheck](KeptCheck.md) (8), [BusinessDebtManager](BusinessDebtManager.md) (8), [MapBuildings](MapBuildings.md) (7), [PriceIndex](PriceIndex.md) (6), [Expectations](Expectations.md) (6), [PartnerTrade](PartnerTrade.md) (6), [PartnersView](PartnersView.md) (5), [BondMarket](BondMarket.md) (5), [CityCalendar](CityCalendar.md) (5), [BankSheetFlow](BankSheetFlow.md) (5), [NationsMap](NationsMap.md) (5)... and 21 more

**Used by (9):** [AlertsCheck](AlertsCheck.md), [ChainViewCheck](ChainViewCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [GovernmentViewCheck](GovernmentViewCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [RankingsCheck](RankingsCheck.md), [SankeyCheck](SankeyCheck.md), [SectorsViewCheck](SectorsViewCheck.md)

## Sections

| line | section |
|---:|---|
| 352 | 1. nothing yet |
| 421 | 2. it fits |
| 503 | 3. the dials |
| 773 | 4. the doors |
| 813 | 5. danger |
| 972 | 6. one alert, once |
| 1017 | 7. kept |
| 1352 | 10. the Bank's switch and the bond market (UX22) |
| 1421 | · what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) |
| 1669 | 11. the commercial bank's Overview and Lending (UX22) |
| 1698 | 12. the commercial bank's books |
| 2148 | 13. the central bank's Overview and its dials (UX22) |
| 2368 | 14. the central bank's books: one page, Picture \| Statement (UX22) |
| 2564 | 9. what the bank lent on the families' homes (HO1) |
| 2625 | 17. the families' two books on Lending (HO5) |
| 2811 | 18. the loans the bank sold, on Lending (LP1) |
| 2979 | 8. Trade's figures and its doors |
| 3174 | 15. Trade's overview and the vault and the $ (UX22) |
| 3324 | 16. what we trade, by partner (UX22) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 2634 | `MoneyPagesCheck.Shows.ALWAYS` |  |
| 2634 | `MoneyPagesCheck.Shows.MONEY` |  |
| 2634 | `MoneyPagesCheck.Shows.WORDS` |  |
| 2634 | `MoneyPagesCheck.Shows.DESK` |  |
| 2634 | `MoneyPagesCheck.Shows.ABOVE` |  |
| 2634 | `MoneyPagesCheck.Shows.COUNT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 111 | `MoneyPagesCheck.EXPECTED` | `java.util.Map.ofEntries(java.util.Map.entry(CentralBankStatements.I_INCOME_HE...` | REV-WRD1-B: an independent contract for the captions next to the figures. |
| 238 | `MoneyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 241 | `MoneyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 244 | `MoneyPagesCheck.SAME` | `1e-9` | Two of the model's figures are the same to this: a double's own rounding. |
| 247 | `MoneyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 480 | `MoneyPagesCheck.TIMES` | `10_000` | How many of each of its buildings the city of millions has. |
| 956 | `MoneyPagesCheck.TREASURY` | `1, CURRENCY = 4, MONTHS_SEEN = 4, YEAR = 5` | Slots of CentralBank.toSaveArray() and PriceIndex.toSaveArray(), asserted by the fixtures they cause. |
| 1012 | `MoneyPagesCheck.WHOLE` | `List.of("bank/Overview", "bank/Its books", "bank/Its books/statement")` | The pages that draw the bank's action cards whole, a word of the rescue's card alone, and the failure's title. |
| 1013 | `MoneyPagesCheck.RESCUE` | `"CURRENT REOPENING THRESHOLD", FAILED = "The bank has failed"` |  |
| 1152 | `MoneyPagesCheck.MONEY_CENT` | `0.00001` | A cent, in thousands: the money table's footing to the M0 it closes on, whose figures run to the city's millions. |
| 1274 | `MoneyPagesCheck.FIRST_MONEY_LENT` | `50, FIRST_MONEY_MORE = 25` | Lends at the window in a month two back, so the sheet holds an advance while neither month made or retired money and nothing was earned. |
| 2628 | `MoneyPagesCheck.CARDS` | `"CREDIT CARDS", CARDS_OWED = "Card balance", MORTGAGES = "HOME MORTGAGES", MO...` | The two cards' titles on Lending, and the caption under the big figure of each (BankScreen.cardBookCard(), mortgageBookCard()). |
| 2631 | `MoneyPagesCheck.SOMETHING` | `.01` | A figure over this is something on any card; one under SAME is nothing; between, the card's own line of nothing decides and this check asserts only the words of the line if it is drawn. |
| 2739 | `MoneyPagesCheck.CARD_LENT` | `7, CARD_PRINCIPAL = 3, CARD_INTEREST = 1, HOME_LENT = 11, HOME_PRINCIPAL = 5,...` | What the month lent, took and charged, raised by these (thousands) for a state of the bank in which every line of the month has something to say. |
| 2742 | `MoneyPagesCheck.HOMES_DEFAULTED` | `2.5, HOME_CLAIMED = 6` | ...and the month's homes sold in default (a count) and claims on the city's insurance (thousands), raised in HomeMarket's month flows (REV-HO5). |
| 2814 | `MoneyPagesCheck.SOLD` | `"LOANS SOLD", SOLD_OWED = "Due to buyers"` | The card's title and the caption under its big figure (BankScreen.soldLoansCard()). |
| 2822 | `MoneyPagesCheck.SOLD_BALANCE` | `40, SOLD_FOR = 25, SOLD_GAIN = 2, SOLD_SERVICING = 1, SOLD_PASSED = 3, SOLD_L...` | What a state of the bank adds (thousands): a balance of each kind held by each buyer (the fund's, and half of it abroad's), and the month's sale, gain, servicing, interest passed on and losses borne. |
| 2982 | `MoneyPagesCheck.FIVE` | `{ { "SOLD ABROAD", MoneyBench.GOODS }, { "BOUGHT ABROAD", MoneyBench.GOODS },...` | Where each of the Overview's four figures leads (UX22: five stood over every page until then, THE CURRENCY and IN THE VAULT among them). |
| 2985 | `MoneyPagesCheck.WIDE` | `{ { MoneyBench.MONTH, "Balance of payments", "details ▾ Balance of payments" ...` | What each "Open wide" of the two tabs opens on the wide page: its page, how its line starts, and how the fold's own line starts when it is open ("" where the table is under no fold); # is the count the line starts with. |
| 3327 | `MoneyPagesCheck.HELD_BEFORE` | `76` | What the panel's Partners table held each figure column to before it fitted them (PartnersPage's 76 px): a figure wider than this is what it cut. |
| 3330 | `MoneyPagesCheck.WIDE_FIGURE` | `"D$376,361,067,238,000"` | A figure wider than HELD_BEFORE in the table's font: what the city's short way of writing money never gives it, put into a cell to see the columns grow. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 227 | `static int fails` |  |
| 228 | `static PrintStream out` |  |
| 249 | `static Game g` |  |
| 250 | `static MoneyBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 107 | 3341 | **type** `public class MoneyPagesCheck` | The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other, and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDial... |
| 223 | 3 | `static String expectedCaption(SectorStatements.Row row)` |  |
| 230 | 1 | `static void check(String label, boolean ok)` |  |
| 232 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 252 | 20 | `public static void main(String[] args) throws Exception` |  |
| 273 | 4 | `static boolean runs(int section)` |  |
| 278 | 36 | `static void run() throws Exception` |  |
| 316 | 17 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 334 | 1 | **type** `interface Work` |  |
| 334 | 1 | `void run() throws Exception` _(in MoneyPagesCheck.Work)_ |  |
| 337 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 347 | 1 | `static void month() throws Exception` |  |
| 350 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |

### 1. nothing yet (lines 352-420)

| line | len | member | says |
|---:|---:|---|---|
| 354 | 52 | `static void nothingYet() throws Exception` |  |
| 408 | 6 | `static Runnable put(CentralBank cb, double[] to) throws Exception` | The central bank put as an array says; what it returns puts it back (its two dials are kept outside the array). |
| 415 | 5 | `static void restore(CentralBank cb, double[] to, double share, double months)` |  |

### 2. it fits (lines 421-502)

| line | len | member | says |
|---:|---:|---|---|
| 423 | 49 | `static void fits() throws Exception` |  |
| 474 | 4 | `static void river(String city) throws Exception` | The river's bands are the ones the panel's river is tried with. |
| 483 | 14 | `static void everyPage(String city, boolean played, Runnable put) throws Exception` | The city put as it is told (with a month played on it, or as it stands), and every page of it in the panel and wide at the laptop's window. |
| 498 | 4 | `static void whole(String page) throws Exception` |  |

### 3. the dials (lines 503-772)

| line | len | member | says |
|---:|---:|---|---|
| 506 | 1 | **type** `interface Held` | A dial of the model's: what it holds, and the words for a value of it. |
| 506 | 1 | `double now()` _(in MoneyPagesCheck.Held)_ |  |
| 507 | 1 | **type** `interface Says` |  |
| 507 | 1 | `String of(double v)` _(in MoneyPagesCheck.Says)_ |  |
| 509 | 162 | `static void dials() throws Exception` |  |
| 673 | 35 | `static void hands(ForeignAccounts.Regime way) throws Exception` | Under a regime that ties the rate: the hand pressed is the one lit, and the words give the spread to whom the model does. |
| 709 | 4 | `static boolean pressed(ForeignAccounts.Regime r) throws Exception` |  |
| 715 | 6 | `static void regimes(String what, ForeignAccounts.Regime lit) throws Exception` | One way of the five is lit: the one named. |
| 722 | 1 | `static boolean onStep(double v, double step)` |  |
| 725 | 10 | `static void stands(String what, String card, String under, double min, double max, double step, Held held, Says says) throws Ex...` | A dial stands as the model has it: its ends, its step, its thumb and its reading. |
| 737 | 8 | `static void ends(String what, String card, String under, double min, double max, java.util.function.DoubleConsumer set) throws ...` | At an end of the model's the step past it is not offered, and the other is. |
| 747 | 25 | `static void atOnce(String what, String card, String under, double min, double max, double step, Held held, java.util.function.D...` | A dial set at once: as the model has it, one step at a time, dragged, off its step, and at its ends. |

### 4. the doors (lines 773-812)

| line | len | member | says |
|---:|---:|---|---|
| 776 | 5 | `static boolean lands(String dial) throws Exception` | A door that names a dial's card lands with the card in view. |
| 782 | 30 | `static void doors() throws Exception` |  |

### 5. danger (lines 813-971)

| line | len | member | says |
|---:|---:|---|---|
| 816 | 3 | `static void line(String what, String under, String wantUnder, String over, String wantOver)` | A line of the model's from both sides: the colour each side has. |
| 820 | 3 | `static String name(String tone)` |  |
| 825 | 9 | `static void shown(String what, String page, String label, String tone) throws Exception` | A figure of the page's top row is in its tone. |
| 835 | 119 | `static void danger() throws Exception` |  |
| 959 | 9 | `static void yearOf(PriceIndex px, double[] saved, double rise)` | A price index whose year's rise is this. |
| 970 | 1 | `static double equityAt(Bank bank, double cash)` | The bank's equity at a cash, by the model: its equity now less what its cash is over it. |

### 6. one alert, once (lines 972-1016)

| line | len | member | says |
|---:|---:|---|---|
| 974 | 36 | `static void onceOnly() throws Exception` |  |
| 1015 | 1 | `static int count(List<String> words, String said)` |  |

### 7. kept (lines 1017-1351)

| line | len | member | says |
|---:|---:|---|---|
| 1019 | 71 | `static void kept(int expectedPages) throws Exception` |  |
| 1092 | 1 | **type** `record IncomeOpening(boolean money, Set<Node> before, Set<Node> summary, Node part)` | Only a genuinely empty summary can retire when its first real statement arrives: the income's, or (GDV2) the money's. |
| 1094 | 3 | `static SectorStatements.Table centralIncome(Game city)` |  |
| 1098 | 3 | `static boolean earnsOrPays(SectorStatements.Table t)` |  |
| 1103 | 4 | `static boolean madeOrDestroyed(Game city)` | Whether the central bank made or retired money this month or last: CentralBankScreen draws its Money part whole then, a line of words otherwise. |
| 1108 | 4 | `static boolean under(Node node, Node ancestor)` |  |
| 1113 | 6 | `static List<Node> subtree(Node root)` |  |
| 1120 | 3 | `static List<String> words(Node root)` |  |
| 1124 | 3 | `static IncomeOpening incomeOpening(Game city, Set<Node> nodes)` |  |
| 1129 | 3 | `static IncomeOpening moneyOpening(Game city, Set<Node> nodes)` | The Money part's line of words, "No money created or retired in either month", on the Statement, as incomeOpening() has the Profit part's (GDV2). |
| 1133 | 12 | `static IncomeOpening opening(Game city, Set<Node> nodes, boolean money)` |  |
| 1147 | 3 | `static SectorStatements.Table centralMoney(Game city)` | The money table as the Statement draws it, in the city's unit (CentralBankScreen.moneyTable()). |
| 1154 | 3 | `static boolean near(double a, double b)` |  |
| 1161 | 3 | `static int incomeGrowth(Game city, IncomeOpening opening, Set<Node> after, int made)` | A larger, required statement is growth, not discarded rows. |
| 1166 | 3 | `static boolean arrived(Game city, IncomeOpening opening)` | Whether the opening's part has its table this month: the summary it opened on retires. |
| 1174 | 61 | `static int growth(Game city, IncomeOpening opening, IncomeOpening other, Set<Node> after, int made)` | incomeGrowth() for either part (GDV2, REV-GDV2 7): the part's new table verified row by row, figure by figure and to its footing, and every prior node kept but the summaries that retired this month - its own, and the ... |
| 1238 | 34 | `static void firstIncome() throws Exception` | Isolated central-bank unit fixture with supplied collateral and native funded/collected bookings. |
| 1281 | 40 | `static void firstMoney() throws Exception` | THE FIRST MONEY, APART FROM THE PATH (GDV2, REV-GDV2 7): an isolated central bank that lent at the window two months back - an advance on its sheet, both its Money and Profit parts lines of words - then lends more and... |
| 1323 | 19 | `static void comesAndGoes(KeptBench bench) throws Exception` | A nation nothing was traded with, then something, then nothing again: its card and its line are scopes of their own. |
| 1343 | 8 | `static int stranger() throws Exception` |  |

### 10. the Bank's switch and the bond market (UX22) (lines 1352-1420)

| line | len | member | says |
|---:|---:|---|---|
| 1360 | 60 | `static void switchPlaces() throws Exception` | 10. |

### what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) (lines 1421-1668)

| line | len | member | says |
|---:|---:|---|---|
| 1423 | 5 | `static CorporateBond largest()` |  |
| 1429 | 1 | `static boolean same(double a, double c)` |  |
| 1431 | 1 | `static void close(String label, double a, double c)` |  |
| 1434 | 5 | `static FinancesBench.Table table() throws Exception` | The widest table on the page on show: the issues' (the picker's, in the panel, is the only one). |
| 1440 | 4 | `static FinancesBench.Line row(FinancesBench.Table t, String id)` |  |
| 1446 | 5 | `static List<String> rows(FinancesBench.Table t)` | The ids of a table's rows: "bonds:Retail" for a business, "bond:12" for a bond. |
| 1453 | 5 | `static List<String> bondRows()` | The row every bond has when the issues are laid by their due dates. |
| 1460 | 6 | `static void adds(String what, FinancesBench.Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 1468 | 11 | `static void issues(String what, int rows) throws Exception` | The issues' table adds up to the market's own figures, a row each. |
| 1481 | 4 | `static void is(String page, FinancesBench.Head h, String id, double model, String words)` | A figure is the model's, and the words it is drawn in are that figure's. |
| 1487 | 7 | `static void bondFits(String what) throws Exception` | The bond market's page in the panel fits its width, and draws the four figures of its head. |
| 1501 | 160 | `static void moved() throws Exception` | The figures of Finances' Money page, as the central bank's Money page draws them (M2, M0, what it holds, its equity, and the parts of M2 it gained in UX22), and everything FinancesPanelCheck asserted of Finances' bond... |
| 1663 | 5 | `static boolean monthKeeps() throws Exception` | A month stepped and the Bank still where it was: the redraw's check. |

### 11. the commercial bank's Overview and Lending (UX22) (lines 1669-1697)

| line | len | member | says |
|---:|---:|---|---|
| 1678 | 19 | `static void overviewAndLending() throws Exception` | 11. |

### 12. the commercial bank's books (lines 1698-2147)

| line | len | member | says |
|---:|---:|---|---|
| 1706 | 26 | `static void books() throws Exception` | Profit, Balance sheet and Capital & owners are one page, Its books, with a switch Picture \| Statement (UX22; mockups 11, 16 and 18): in the panel and laid wide, each old name lands on its part, each jump chip does, th... |
| 1734 | 25 | `static void jumpSizes() throws Exception` | A chip must still put the same card under the top inset at the least window and a wide one, the city scaled as it is drawn (below 1280 px wide; WIN1 grew the least to 1280 x 720, so neither is now). |
| 1760 | 6 | `static void landing(boolean bank, String part, double scale, String at) throws Exception` |  |
| 1768 | 19 | `static void booksLand(String form) throws Exception` | Each old name lands on Its books at its part, from the Overview's doors and from a name opened by the screen's own door; each jump chip does too. |
| 1789 | 64 | `static void picture(Bank bank, boolean wide, String form) throws Exception` | The Picture: the waterfall, the sheet as the model's Sankey, the year ago, both capital ratios, its owners and its record. |
| 1855 | 65 | `static void statements(Bank bank, boolean wide, String form) throws Exception` | The Statement: every row the statement keeps, each statement's comparison column, and every row with "lines at nothing" open. |
| 1922 | 5 | `static String missing(List<String> want, List<String> drawn)` | The ids of a list that a page does not draw, for a check's line. |
| 1929 | 15 | `static void kept(Bank bank) throws Exception` | The switch and the jump chips keep their choice through the clock's redraw, and a switch back draws the Picture again. |
| 1946 | 5 | `static java.util.Set<String> stageTwo(Bank bank)` | The sectors in stage 2, by the model's own count. |
| 1953 | 7 | `static String stagedSector()` | The first sector of the registry with works standing on the map: one the map by credit stage can light. |
| 1962 | 66 | `static void overview(Bank bank) throws Exception` | The Overview: the verdict on the gauge, four figures, what to watch, six doors, the ladder, the desk. |
| 2030 | 60 | `static void lendingRows(Bank bank, BusinessDebtManager credit, String staged) throws Exception` | Lending: four figures, a row a borrower worst first, the worst docked, a row pressed docks its card. |
| 2092 | 15 | `static boolean worstFirst(List<String> rows, Bank bank, BusinessDebtManager credit)` | Whether rows are in the order stage 2 first, then shut out, then the more leveraged. |
| 2109 | 38 | `static void mapByStage(Bank bank, String staged) throws Exception` | The map by credit stage: the switch lights the stage-2 sectors' buildings in amber and puts them out; with none in stage 2 it lights nothing. |

### 13. the central bank's Overview and its dials (UX22) (lines 2148-2367)

| line | len | member | says |
|---:|---:|---|---|
| 2151 | 4 | `static boolean says(List<String> words, String...these)` | What the page says on its Overview in the panel and wide: the words of the model's own figures, each looked for as the screen writes them. |
| 2165 | 202 | `static void centralOverviewAndDials() throws Exception` | 13. |

### 14. the central bank's books: one page, Picture | Statement (UX22) (lines 2368-2563)

| line | len | member | says |
|---:|---:|---|---|
| 2377 | 40 | `static void centralBooks() throws Exception` | Income, Balance sheet and Money are one page of the central bank, Its books, with the switch Picture \| Statement (UX22, mockup 17 of study UX19C): an old name of the three, and each figure at the top that was a door t... |
| 2419 | 4 | `static boolean either(SectorStatements.Table t, String row)` | Whether a statement's row has something on it, in either column, as the central bank's page reads it (CentralBankScreen.either()). |
| 2425 | 24 | `static void centralLands(boolean wide, String form) throws Exception` | Each old name lands on Its books, and each figure that was a door to one of the three lands on its part; each jump chip does too and lights. |
| 2451 | 20 | `static void centralPicture(CentralBank cb, boolean wide, String form) throws Exception` | The Picture: what the three pages drew over their statements - their ratios, and the money's cards - and no statement. |
| 2473 | 64 | `static void centralStatements(boolean wide, String form) throws Exception` | The Statement: the three statements, each row the statement keeps drawn with today's figure, each against its comparison, and the lines at nothing. |
| 2539 | 7 | `static boolean openNil(String key)` | Whether one of the central bank's statements' "lines at nothing" is open. |
| 2548 | 15 | `static void centralKept() throws Exception` | The switch and the jump chips keep their choice through the clock's redraw, and a switch back draws the Picture again. |

### 9. what the bank lent on the families' homes (HO1) (lines 2564-2624)

| line | len | member | says |
|---:|---:|---|---|
| 2565 | 28 | `static void homes() throws Exception` |  |
| 2598 | 16 | `static void sheetNote(boolean wide, String note, String what, String form) throws Exception` | The balance sheet's line of the families: on the panel's Statement view, named as the key names it (its note is that view's (i)); wide, its note opened on the sheet line by line: the two parts and what is insured, or ... |
| 2616 | 1 | `static String families() throws Exception` | What the page says of the families and the households, for a check's line. |
| 2619 | 5 | `static String after(String word) throws Exception` | The word after this one on the page. |

### 17. the families' two books on Lending (HO5) (lines 2625-2810)

| line | len | member | says |
|---:|---:|---|---|
| 2634 | 1 | **type** `enum Shows` | How a card draws a line: always; a line of money (wide always, in the panel only for something); a line of words (in the panel only for a figure over nothing); a desk line (only for something, in both forms). |
| 2637 | 14 | **type** `record Say(String label, String value, Shows rule, double figure, boolean alone)` | One line of a card as the card writes it for the view's figure: its label, its value, how it is drawn, the figure it is drawn for, and whether it is a line no other card of Lending writes. |
| 2639 | 11 | `Boolean drawn(boolean wide)` _(in MoneyPagesCheck.Say)_ | Whether the card draws it in this form: null where the figure is too near nothing to say which. |
| 2653 | 9 | `static List<Say> cardSays(HousingView.Credit k)` | The card's lines as the view's figures give them. |
| 2664 | 17 | `static List<Say> mortgageSays(HousingView.Credit k, HousingView.Owning o)` | ...and the mortgage book's. |
| 2683 | 9 | `static void mortgageLinesSaid(String state, String form, List<String> card, HousingView.Homes h)` | The mortgage card's two lines of words with no label of their own: a new loan's two rates, and under the loan to value what it divides, the debt on the homes standing over what they are worth. |
| 2694 | 9 | `static List<String> cardWords(List<String> page, String title, String...until)` | The words of a card: from its title to the next card's (or the page's end). |
| 2705 | 19 | `static void cardSaid(String what, String state, String form, boolean wide, List<String> page, List<String> card, String caption...` | One card against the view: the big figure under its caption, then each line it draws as the view's figure is written, and each it leaves out. |
| 2726 | 11 | `static void booksSaid(String state, String form, boolean wide) throws Exception` | What Lending's two cards of the families say now, against the view's figures at this moment. |
| 2746 | 5 | `static java.util.Map<String, Double> marketFlows() throws Exception` | HomeMarket's month flows, which the market adds to as it closes a sale and claims a loss: private, so reached here by reflection, for a state and back. |
| 2752 | 58 | `static void familiesBooks() throws Exception` |  |

### 18. the loans the bank sold, on Lending (LP1) (lines 2811-2978)

| line | len | member | says |
|---:|---:|---|---|
| 2817 | 1 | `static String away(String loans)` | What the card's line of words says of a kind of loan whose buyers stay away (appetite nothing), or take less (BankScreen.buyersSay()). |
| 2819 | 1 | `static String less(String loans)` |  |
| 2825 | 16 | `static List<Say> soldSays(Bank bank)` | The card's lines as the bank's figures give them (the packages' book, and the bank's four lines of the month). |
| 2843 | 6 | `static double[] withSold(double[] lines, double gain, double servicing, double passed, double losses)` | The bank's month lines with LP1's four set: they are the last four of Bank.monthLinesToSave(), and a fixture line below says so if a later line moves them. |
| 2851 | 7 | `static void buyersSeen(LoanPackage.Book s, LoanPackage.Kind kind, double ratio)` | What the buyers of a kind have seen: its yearly default rate at `recent` for the last LEARN months and lower before them, so that what they expect is `ratio` times what they are used to. |
| 2860 | 39 | `static void soldSaid(String state, String form, boolean wide) throws Exception` | What Lending says of the loans the bank sold now, against the bank's figures at this moment. |
| 2900 | 78 | `static void soldLoans() throws Exception` |  |

### 8. Trade's figures and its doors (lines 2979-3173)

| line | len | member | says |
|---:|---:|---|---|
| 2995 | 178 | `static void trade() throws Exception` |  |

### 15. Trade's overview and the vault and the $ (UX22) (lines 3174-3323)

| line | len | member | says |
|---:|---:|---|---|
| 3177 | 1 | `static boolean floor(String starts) throws Exception` | A button of the floor card pressed where the form has it: docked beside the panel, or in the wide page's column. |
| 3180 | 8 | `static void shockLimits(List<String> words, String page)` | The labels on each shock card, independent of the explanatory tooltip and the other gauges on the vault page. |
| 3189 | 125 | `static void tradeOverviewAndVault() throws Exception` |  |
| 3316 | 7 | `static boolean figuresAre(List<String[]> four, boolean wide) throws Exception` | The vault page's four figures stand on it, each the model's. |

### 16. what we trade, by partner (UX22) (lines 3324-3447)

| line | len | member | says |
|---:|---:|---|---|
| 3333 | 8 | `static boolean sameFlow(Sankey got, Sankey want)` | Two Sankeys are the same flow: the same nodes in the same places with the same figures and doors, and the same bands (the drawn one's labels may be shortened). |
| 3342 | 75 | `static void tradeByPartner() throws Exception` |  |
| 3419 | 8 | `static int repeats(String line)` | How many of a line's parts "a (b)" have b the same as a: a figure said twice. |
| 3429 | 5 | `static void vault(double local)` | The vault put at this much of the city's money. |
| 3436 | 9 | `static String owe(String code) throws Exception` | The city owing in a money, by the desk abroad, and the proceeds not kept: what it said. |
| 3446 | 1 | `static String name(int nation)` |  |

