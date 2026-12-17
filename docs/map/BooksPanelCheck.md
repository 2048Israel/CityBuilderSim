# BooksPanelCheck.java - 2,037 lines · 78 methods · 15 constants · harnesses

`ham/citybuildersim/BooksPanelCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Sectors and Government hold in the panel: what a business keeps and what the government takes in are read there, every
> headline is the sum of the rows under it, and nothing runs out, is cut or is written over.
> 
> WHY (UX10, 2026-12-01). Study UX1's audit of the two tabs (docs/studies/ux1/audit-3-sectors-government-finances.md):
> a list that gave a third of itself to businesses with nothing built and its smallest type to why one was losing; a
> deficit of 111% of revenue written in green; "tax take 4.7%" over rows that summed to 8.6%; pills that ran out past
> their card and a button over the figure beside it. The pages were 1,480 px wide and the panel is 560.
> 
> WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.BooksBench), and from 2 on the same town
> with a building stocked in every business that had none, fourteen months later:
> 
>   1. THE LIST (UX21): three tabs; the gate that holds most of the plants and the investors' shared word each said once and on
>      no row; a row a business with something standing or on site, its figures the model's, in the three orders; the rest folded by
>      why, each an icon that opens its books; what a plant runs at in the size a player reads;
>      and KEPT the sum of every business's.
>   2. THE GOVERNMENT'S HEADLINES ARE THEIR ROWS': Revenue's and Spending's headline, the total under their rows, the
>      Overview's head and its flow card's are getTotalRevenue() and getTotalExpenses() and the rows' sum, and a
>      headline's share of GDP is its rows' shares summed; the balance is revenue less spending and the gains the books carry, each on a line; NET INCOME
>      and its steps are the balance and the balance and its steps are CASH CHANGE; REVENUE is the last twelve months' on
>      every page that says it; DEBT is the debt card's; and (UX20) the new pages say the model's: the flow's head and its closing band, the walk's three, each tax's
>      rate and the non-taxes apart, Spending's lines, the debt's statement, and Sectors' The economy, whose four tiles are GDP's four parts,
>      whose imports are the accounts' and whose alarms stand by their conditions.
>   3. A DEFICIT IS NEVER GREEN, nor a month's surplus in a year that was a deficit: every balance and level NEEDS YOU
>      has, and a city that stops taxing.
>   4. GDP FROM ANYWHERE: the top strip's GDP, Government's AGAINST THE ECONOMY and Finances' debt against output open Sectors' The economy.
>   5. ONE BUSINESS (UX21): three pages by their tabs, The month, The books and Investors; today's five page names stay doors (Operations
>      lands on The month, Income, Balance sheet and Cash & debt on The books at their statement); the investors' status line is on
>      Investors alone; the head says its family, the group "as on Build" and the Build door; four figures - KEPT, MARGIN, CASH in days,
>      OWES with the rate - in the model's words; The month has the six gates as tiles, the binding one lit, and a row for each building
>      the business owns; what it owns its total assets, and no pill with nothing in it - with a plant and without one.
>      Investors (S5c): the word at its head with its Construction door, a row for each building with its gate in both forms, four figures
>      for shareholders the record's (SectorBooks.shareFigures()), the share as a ladder of five marks the register's and the exchange's,
>      who holds it as a key that comes to the whole, and Order book opening the rows and the history in place.
>   6. THE STATEMENT VIEW CARRIES EVERY LINE (UX21): for every business with a plant, on both towns, in the panel and wide,
>      every shown row of profit or loss, financial position, cash flows and changes in equity is on The books' Statement
>      view under its label with this month's and last month's figure; the sheet balances; a chip lands on each statement.
>   7. THE PICTURE (UX21): the page's Sankey is SectorStatements.sankey(), its revenue, cost and profit nodes the income
>      statement's rows where the flow foots (SankeyCheck section 8 holds the footing on played months); every band's door
>      opens the Statement view at its statement; the sheet card and the cash card say the model's figures; its switch reads
>      Picture | Statement (UX22's words, as the bank's Its books) and Investors' Summary | Statement, in the panel and wide.
>   8. A DRAW LEAVES THE PAGE: Revenue's assessed claims are in a fold a player opens, and no line of the developer's.
>   9. IT FITS: in the panel nothing past the page or its card, no words cut, no words over words, on every page of the
>      two tabs and Sectors' The economy (wide too), every business's, its statements' and Freight's divisions', folded and with every fold open.
>  10. ...and WIDE, where the audit found them: Investors with a piece to fit (the pill was over VALUE ADDED), and The
>      books' Picture.
>  11. THE LADDER REDRAWN IS THE LADDER BUILT NEW (HF1): a share's ladder redrawn the month a mark went off the book holds
>      no bounds of the month before in its hidden tick, label or band (KeptCheck read the Investors pages apart by them).
> 
> {@code -Dpanel.only=1,4} runs the named sections alone.

**Uses:** [BooksBench](BooksBench.md) (167), [SectorStatements](SectorStatements.md) (56), [SectorsView](SectorsView.md) (49), [Sector](Sector.md) (29), [ChainView](ChainView.md) (29), [FollowBench](FollowBench.md) (21), [SectorBooks](SectorBooks.md) (21), [SectorFlow](SectorFlow.md) (15), [BudgetLines](BudgetLines.md) (15), [BuildingsTemplate](BuildingsTemplate.md) (10), [OrderBook](OrderBook.md) (10), [Sankey](Sankey.md) (9), [NationalAccounts](NationalAccounts.md) (8), [BuildCard](BuildCard.md) (7), [Currency](Currency.md) (6), [Equity](Equity.md) (5), [Game](Game.md) (4), [Sectors](Sectors.md) (3), [TaxPolicy](TaxPolicy.md) (3), [Investor](Investor.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [Formats](Formats.md) (2), [Retail](Retail.md) (2), [BuildingsStacks](BuildingsStacks.md) (2), [FreightView](FreightView.md) (2), [EconomyManager](EconomyManager.md) (1), [OutwardInvestment](OutwardInvestment.md) (1), [LongPlaytest](LongPlaytest.md) (1), [Auction](Auction.md) (1)... and 5 more

## Sections

| line | section |
|---:|---|
| 321 | 1. the list |
| 531 | · the chain, under its tab |
| 793 | 2. the government's headlines |
| 895 | · UX20: what Government's new pages and Sectors' The economy say, against the model |
| 1233 | 3. the tone |
| 1273 | 4. GDP |
| 1299 | 5. one business |
| 1438 | 5. Investors (S5c) |
| 1721 | 6. the Statement view carries every line |
| 1794 | 7. the Picture |
| 1890 | 6. it fits |
| 1963 | 7. wide |
| 2011 | 8. a draw |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 71 | `BooksPanelCheck.FAULTS_SHOWN` | `Integer.getInteger("panel.max", 4)` | How many of a page's faults a failing line prints. |
| 74 | `BooksPanelCheck.ROW_OFF` | `.005, HEADLINE_OFF =.05` | A row's share of GDP is written to two places: what one may be off by, and a headline's to one. |
| 77 | `BooksPanelCheck.SAME` | `1e-6` | Two sums of a budget's doubles are the same to this (founding thousands: under a cent). |
| 80 | `BooksPanelCheck.OWNED_OFF` | `8 * BooksBench.NOTHING` | A part of what a business owns that is too small for a line has none: what its eight parts may come to. |
| 83 | `BooksPanelCheck.CITY_BUILDS` | `{ { "Elementary School", "3" }, { "High School", "1" }, { "Police Station", "...` | What the city itself runs in the stocked town: lines of Spending, and more than one month's taxes. |
| 86 | `BooksPanelCheck.BORROWS` | `2000` | What the stocked town borrows (founding thousands). |
| 89 | `BooksPanelCheck.GAIN` | `40` | An exchange gain the books carry (founding thousands). |
| 92 | `BooksPanelCheck.CUSTODY` | `25` | ...a gain on the city's own paper come to it unclaimed, which no month of the town has (founding thousands). |
| 95 | `BooksPanelCheck.FOLDS` | `40` | How many folds of a page are opened, which is more than any page has. |
| 97 | `BooksPanelCheck.GOV_PAGES` | `List.of("Overview", "Revenue", "Spending")` |  |
| 98 | `BooksPanelCheck.PAGES` | `List.of("Operations", "Income", "Balance sheet", "Cash & debt", "Investors")` |  |
| 795 | `BooksPanelCheck.SHARE_OF_GDP` | `Pattern.compile("([−-]?[0-9.]+)% of(?:annual \|annualised)?GDP")` |  |
| 939 | `BooksPanelCheck.RATE` | `Pattern.compile("[0-9]+\\.[0-9]{2}%")` | A tax's rate as a row writes it: two decimals and a per cent, and nothing else in the cell. |
| 1055 | `BooksPanelCheck.GDP_FIELDS` | `{ "consumptionGoods", "consumptionHousing", "investmentConstruction", "invest...` | The private figures of the accounts that make GDP and its imports, by their field's names. |
| 1302 | `BooksPanelCheck.DOORS` | `{ { "Operations", "The month", null }, { "Income", "The books", "Income" }, {...` | Today's five page names, which stay doors, and where each lands: the page of the three, and the statement of The books it lands at (null for none). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 67 | `static PrintStream out` |  |
| 68 | `static int fails` |  |
| 100 | `static Game g` |  |
| 101 | `static BooksBench b` |  |
| 534 | `static int sawAll` | How many breaks, over the cities read so far, are all abroad and how many are only part: the fixture the break's words are held on. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 65 | 1973 | **type** `public class BooksPanelCheck` | Sectors and Government hold in the panel: what a business keeps and what the government takes in are read there, every headline is the sum of the rows under it, and nothing runs out, is cut or is written over. |
| 103 | 29 | `public static void main(String[] args) throws Exception` |  |
| 133 | 1 | `static void check(String label, boolean ok)` |  |
| 135 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 140 | 4 | `static boolean runs(int section)` |  |
| 146 | 114 | `static void dividendFromTheTill() throws Exception` | The Investors dividend strip on the stocked city's books. |
| 262 | 10 | `static void ladderRedrawn() throws Exception` | 11: the ladder redrawn with marks gone off the book against the ladder drawn new with those marks; no city needed. |
| 274 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` | Run with the game's narration discarded. |
| 281 | 11 | `static void town() throws Exception` | The playtest's young town, with nothing built in a third of its businesses. |
| 294 | 24 | `static void stocked() throws Exception` | ...then a building in every business with none, and fourteen months: a year of its own to compare with. |
| 319 | 1 | `static NationalAccounts na()` |  |

### 1. the list (lines 321-530)

| line | len | member | says |
|---:|---:|---|---|
| 323 | 18 | `static void theList() throws Exception` |  |
| 343 | 5 | `static List<SectorsView.Row> shown(SectorsView.Order order)` | The sectors with something standing or on site are the list's rows; the model's reading of the books, in an order. |
| 349 | 1 | `static boolean aRow(SectorsView.Row r)` |  |
| 351 | 5 | `static List<String> keysOf(List<SectorsView.Row> rows)` |  |
| 358 | 5 | `static List<String> rowKeys() throws Exception` | The keys of the rows drawn, in the order drawn. |
| 364 | 1 | `static String pct(double share)` |  |
| 367 | 5 | `static String runsOf(SectorsView.Row r)` | What a row says it runs at, from the row's own getters: the grocers' handed over, a landlord's homes let, a plant's rate, or what is on site with nothing standing. |
| 374 | 4 | `static String moveOf(SectorsView.Row r)` | What a row says it moved on last month (the model counts in thousands). |
| 380 | 108 | `static void list(String when) throws Exception` | The list as drawn is SectorsView's: rows with their figures, the gate and the word said once, the rest folded by why. |
| 490 | 28 | `static void orders(String when) throws Exception` | The three sorts: the rows in the order the model sorts them, Build's families as heads only by family. |
| 520 | 10 | `static void tabs() throws Exception` | The three tabs: The economy its page (UX20), the chain a page of its own, the list back; each with the three tabs over it. |

### the chain, under its tab (lines 531-792)

| line | len | member | says |
|---:|---:|---|---|
| 537 | 7 | `static void chainDefault() throws Exception` | UX26 opens The chain on its Picture, in Wide; no view chip has been pressed yet. |
| 546 | 12 | `static void chainFigures(String when) throws Exception` | UX26 replaces the chain's old four headlines on both views with these three sale-record figures and notes. |
| 560 | 10 | `static void chainBoth(String when) throws Exception` | The chain in the panel and then wide: the same page at the two widths. |
| 572 | 9 | `static void backToChain(String view, boolean wide) throws Exception` | Back on the same chain view and width after a door took the page away: the rail lands on The list, so the tab and view are pressed again. |
| 583 | 4 | `static double fillOf(SectorsView.Row r)` | What a row says it ran at as a share, from the row's own getters (the bar's fill under the list's row too): the grocers' handed over, a landlord's homes let, a plant's rate. |
| 589 | 5 | `static List<String> idsOf(String prefix) throws Exception` | The ids (whole) of the nodes on the page whose ids start so, in the order drawn. |
| 596 | 4 | `static String said(ChainView.Break k)` | The investors' word as the chain's break says it: "Holding: " goes. |
| 602 | 106 | `static void chain(String when, boolean wide) throws Exception` | By stage as drawn is ChainView's: the sale-record figures, a row a standing link, an icon a bare one and a line a break. |
| 710 | 28 | `static void chainBreaks(String when, ChainView.Chain chain, String view, boolean wide) throws Exception` | The unchanged break list and its maker door on Picture and By stage, returning to the same view and width. |
| 740 | 18 | `static void chainEmpty() throws Exception` | With no month recorded the chain says so and draws no row: every business's month taken away, then put back. |
| 761 | 6 | `static SectorBooks.SectorMonth swap(String key, SectorBooks.SectorMonth month) throws Exception` | A business's month put in another's place (null takes it away, as a business with nothing recorded), and the month that stood there. |
| 769 | 7 | `static void custody(double gain) throws Exception` | The gain on the city's own paper come to it, as the accounts have it for the month. |
| 779 | 6 | `static double custodyInHistory(double gain) throws Exception` | ...and as History has it for the last month, with what stood there. |
| 787 | 5 | `static String after(String caption) throws Exception` | The figure under a caption on the page: the next words after it. |

### 2. the government's headlines (lines 793-894)

| line | len | member | says |
|---:|---:|---|---|
| 797 | 4 | `static double shareIn(String words)` |  |
| 802 | 92 | `static void theHeadlines() throws Exception` |  |

### UX20: what Government's new pages and Sectors' The economy say, against the model (lines 895-1232)

| line | len | member | says |
|---:|---:|---|---|
| 898 | 39 | `static void levyRates() throws Exception` | TXR1: put collections on all four lines so the check reads their rendered rate cells. |
| 945 | 28 | `static void overviewSays(double revenue, double spending, double balance) throws Exception` | The Overview's month, with the gains the books carry in it: BudgetLines' lines come to what the head and the flow card say, the flow closes on the balance and the gains join it, and the walk's three tiles are the mode... |
| 975 | 35 | `static void revenueRows() throws Exception` | Revenue: the taxes first, each with its rate (TaxPolicy's getters), and what is not a tax apart under its own head. |
| 1012 | 19 | `static void spendingRows() throws Exception` | Spending: BudgetLines' lines a row each with its figure, those with nothing in them one line, and Infrastructure's cost as a line. |
| 1033 | 14 | `static void debtSays() throws Exception` | THE DEBT as a statement: what is owed, and the month's cost in lines that come to the budget's interest line. |
| 1049 | 4 | `static String figureAfter(List<String> cells, String caption)` | The words after one entry of a node's cells, or a note of what is missing. |
| 1059 | 7 | `static double account(String field, double value) throws Exception` | A figure of the accounts put as a case needs it, and the figure that stood there. |
| 1072 | 52 | `static void theEconomy() throws Exception` | Sectors' The economy: its four tiles are the accounts' four parts and their parts are theirs, the four come to GDP, the month's bar and the imports are the accounts' too, and the two alarms stand by their conditions: ... |
| 1126 | 10 | `static boolean inOrder(String[] buyers, double[] bought, List<String> rows)` | Whether the buyers stand in the rows from the biggest figure down (a tie in either order). |
| 1138 | 36 | `static void alarms() throws Exception` | Four months of output made to order, each a way the two alarms are on or off; the accounts' own month put back after. |
| 1176 | 5 | `static double readField(String field) throws Exception` | One of the accounts' private figures. |
| 1183 | 33 | `static void listed(String page, double total, String verb) throws Exception` | One of the two lists: its headline, its rows, its total, the Overview's head and the flow card's. |
| 1218 | 8 | `static boolean nextTo(String words, String figure) throws Exception` | Whether words stand on the page with a figure within the next two after them. |
| 1228 | 4 | `static String said(String start) throws Exception` | The first line on the page that starts so. |

### 3. the tone (lines 1233-1272)

| line | len | member | says |
|---:|---:|---|---|
| 1235 | 37 | `static void theTone() throws Exception` |  |

### 4. GDP (lines 1273-1298)

| line | len | member | says |
|---:|---:|---|---|
| 1275 | 23 | `static void gdp() throws Exception` |  |

### 5. one business (lines 1299-1437)

| line | len | member | says |
|---:|---:|---|---|
| 1305 | 132 | `static void oneBusiness() throws Exception` |  |

### 5. Investors (S5c) (lines 1438-1720)

| line | len | member | says |
|---:|---:|---|---|
| 1446 | 182 | `static void investors() throws Exception` | Investors, in the panel and wide, for every business with a month on its books: the word at the page's head with its Construction door, a row for each of BuildCard.sectorBuildings() with its gate in both forms, the fo... |
| 1630 | 1 | `static boolean near(double a, double c)` | Two figures are the same to rounding, or both nothing (NaN). |
| 1633 | 4 | `static int indexStarting(List<String> words, String start)` | The first line of words that starts so, or -1. |
| 1639 | 7 | `static double othersLeast(Sector s)` | The least of a plant's gates other than the roads' (the road is the fourth of the six); 0 for a business with no plant standing, and for the landlords, whose ring is their homes let. |
| 1648 | 5 | `static List<BuildingsTemplate> buildingsOf(Sector s)` | The building templates a business owns, as the model says it (Sectors.ownerOf()), in the catalogue's order. |
| 1655 | 14 | `static String figuresOf(Sector s, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, String page) throws Exception` | What is wrong with the four figures on the page on show for a business, in the getters' words (empty when nothing is). |
| 1671 | 11 | `static String headOf(Sector s) throws Exception` | What is wrong with a business's head on the page on show: its name, its family where it has one, the group "as on Build" and the Build door. |
| 1684 | 26 | `static String monthOf(Sector s) throws Exception` | What is wrong with The month's six tiles and its building rows on the page on show for a business. |
| 1713 | 7 | `static String booksOf(Sector s, String landed) throws Exception` | What is wrong with The books on the page on show, in the Picture: its three cards in their order, and the scroll landed where the door said. |

### 6. the Statement view carries every line (lines 1721-1793)

| line | len | member | says |
|---:|---:|---|---|
| 1724 | 4 | `static void books(String city) throws Exception` | Sections 6 and 7 on one city: the Statement view's lines (6), then the Picture (7). |
| 1730 | 7 | `static boolean says(List<String> parts, String label, String now, String then)` | Whether a row's parts, as drawn, say its label, then this month's figure and then last month's. |
| 1739 | 24 | `static String linesOf(Sector s, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, int[] count) throws Exception` | What is missing on the page from the four statements of a business: every row that is shown() and not left off, under its label with the figures StatementView writes. |
| 1764 | 29 | `static void statements(String city) throws Exception` |  |

### 7. the Picture (lines 1794-1889)

| line | len | member | says |
|---:|---:|---|---|
| 1796 | 1 | `static boolean near(double a, double b, double of)` |  |
| 1798 | 91 | `static void thePicture(String city) throws Exception` |  |

### 6. it fits (lines 1890-1962)

| line | len | member | says |
|---:|---:|---|---|
| 1892 | 55 | `static void itFits() throws Exception` |  |
| 1948 | 3 | `static void fits(String what) throws Exception` |  |
| 1952 | 5 | `static String faultsOf(String page) throws Exception` |  |
| 1958 | 4 | `static String faults() throws Exception` |  |

### 7. wide (lines 1963-2010)

| line | len | member | says |
|---:|---:|---|---|
| 1965 | 39 | `static void wide() throws Exception` |  |
| 2005 | 5 | `static String over(String page) throws Exception` |  |

### 8. a draw (lines 2011-2037)

| line | len | member | says |
|---:|---:|---|---|
| 2013 | 11 | `static void aDraw() throws Exception` |  |
| 2025 | 7 | `static void claims(String when, boolean fold) throws Exception` |  |
| 2033 | 4 | `static String foldSaying(String word) throws Exception` |  |

