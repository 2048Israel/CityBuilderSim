# BooksPanelCheck.java - 974 lines · 43 methods · 14 constants · harnesses

`ham/citybuildersim/BooksPanelCheck.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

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
>   1. THE LIST: a row a business, those losing money first and the worst of them at the top, in red; the rest in Build's
>      market order; those with nothing standing on one line that opens; what a plant runs at in the size a player reads;
>      and KEPT the sum of every business's.
>   2. THE GOVERNMENT'S HEADLINES ARE THEIR ROWS': Revenue's and Spending's headline, the total under their rows, the
>      Overview's head and its flow card's are getTotalRevenue() and getTotalExpenses() and the rows' sum, and a
>      headline's share of GDP is its rows' shares summed; the balance is revenue less spending and the gains the books carry, each on a line; EARNED
>      and its steps are the balance and the balance and its steps are BANKED; TAX TAKE is the last twelve months' on
>      every page that says it; OWED is the debt card's; and (UX20) the new pages say the model's: the flow's head and its closing band, the walk's three, each tax's
>      rate and the non-taxes apart, Spending's lines, the debt's statement, and Sectors' The economy, whose four tiles are GDP's four parts,
>      whose imports are the accounts' and whose alarms stand by their conditions.
>   3. A DEFICIT IS NEVER GREEN, nor a month's surplus in a year that was a deficit: every balance and level NEEDS YOU
>      has, and a city that stops taxing.
>   4. GDP FROM ANYWHERE: the top strip's GDP, Government's AGAINST THE ECONOMY and Finances' debt against output open Sectors' The economy.
>   5. ONE BUSINESS: its investors' banner once on every page, its Investors page opened by its tab alone, what it owns
>      its total assets, and no pill with nothing in it - with a plant and without one.
>   6. IT FITS: in the panel nothing past the page or its card, no words cut, no words over words, on every page of the
>      two tabs and Sectors' The economy (wide too), every business's, its statements' and Freight's divisions', folded and with every fold open.
>   7. ...and WIDE, where the audit found them: Investors with a piece to fit (the pill was over VALUE ADDED), and Cash &
>      debt's gauge (its labels met).
>   8. A DRAW LEAVES THE PAGE: Revenue's assessed claims are in a fold a player opens, and no line of the developer's.
> 
> {@code -Dpanel.only=1,4} runs the named sections alone.

**Uses:** [BooksBench](BooksBench.md) (100), [BudgetLines](BudgetLines.md) (15), [FollowBench](FollowBench.md) (12), [Sector](Sector.md) (9), [SectorBooks](SectorBooks.md) (8), [NationalAccounts](NationalAccounts.md) (7), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [TaxPolicy](TaxPolicy.md) (2), [FreightView](FreightView.md) (2), [Game](Game.md) (1), [LongPlaytest](LongPlaytest.md) (1), [Auction](Auction.md) (1), [HistorySave](HistorySave.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [Equipment](Equipment.md) (1)

## Sections

| line | section |
|---:|---|
| 172 | 1. the list |
| 307 | 2. the government's headlines |
| 408 | · UX20: what Government's new pages and Sectors' The economy say, against the model |
| 705 | 3. the tone |
| 745 | 4. GDP |
| 771 | 5. one business |
| 834 | 6. it fits |
| 900 | 7. wide |
| 948 | 8. a draw |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 55 | `BooksPanelCheck.FAULTS_SHOWN` | `Integer.getInteger("panel.max", 4)` | How many of a page's faults a failing line prints. |
| 58 | `BooksPanelCheck.ROW_OFF` | `.005, HEADLINE_OFF =.05` | A row's share of GDP is written to two places: what one may be off by, and a headline's to one. |
| 61 | `BooksPanelCheck.SAME` | `1e-6` | Two sums of a budget's doubles are the same to this (founding thousands: under a cent). |
| 64 | `BooksPanelCheck.OWNED_OFF` | `8 * BooksBench.NOTHING` | A part of what a business owns that is too small for a line has none: what its eight parts may come to. |
| 67 | `BooksPanelCheck.CITY_BUILDS` | `{ { "Elementary School", "3" }, { "High School", "1" }, { "Police Station", "...` | What the city itself runs in the stocked town: lines of Spending, and more than one month's taxes. |
| 70 | `BooksPanelCheck.BORROWS` | `2000` | What the stocked town borrows (founding thousands). |
| 73 | `BooksPanelCheck.GAIN` | `40` | An exchange gain the books carry (founding thousands). |
| 76 | `BooksPanelCheck.CUSTODY` | `25` | ...a gain on the city's own paper come to it unclaimed, which no month of the town has (founding thousands). |
| 79 | `BooksPanelCheck.FOLDS` | `40` | How many folds of a page are opened, which is more than any page has. |
| 81 | `BooksPanelCheck.GOV_PAGES` | `List.of("Overview", "Revenue", "Spending")` |  |
| 82 | `BooksPanelCheck.PAGES` | `List.of("Operations", "Income", "Balance sheet", "Cash & debt", "Investors")` |  |
| 309 | `BooksPanelCheck.SHARE_OF_GDP` | `Pattern.compile("([−-]?[0-9.]+)% of(?:annual \|annualised)?GDP")` |  |
| 411 | `BooksPanelCheck.RATE` | `Pattern.compile("[0-9]+\\.[0-9]{2}%")` | A tax's rate as a row writes it: two decimals and a per cent, and nothing else in the cell. |
| 527 | `BooksPanelCheck.GDP_FIELDS` | `{ "consumptionGoods", "consumptionHousing", "investmentConstruction", "invest...` | The private figures of the accounts that make GDP and its imports, by their field's names. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 51 | `static PrintStream out` |  |
| 52 | `static int fails` |  |
| 84 | `static Game g` |  |
| 85 | `static BooksBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 49 | 926 | **type** `public class BooksPanelCheck` | Sectors and Government hold in the panel: what a business keeps and what the government takes in are read there, every headline is the sum of the rows under it, and nothing runs out, is cut or is written over. |
| 87 | 24 | `public static void main(String[] args) throws Exception` |  |
| 112 | 1 | `static void check(String label, boolean ok)` |  |
| 114 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 119 | 4 | `static boolean runs(int section)` |  |
| 125 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` | Run with the game's narration discarded. |
| 132 | 11 | `static void town() throws Exception` | The playtest's young town, with nothing built in a third of its businesses. |
| 145 | 24 | `static void stocked() throws Exception` | ...then a building in every business with none, and fourteen months: a year of its own to compare with. |
| 170 | 1 | `static NationalAccounts na()` |  |

### 1. the list (lines 172-306)

| line | len | member | says |
|---:|---:|---|---|
| 174 | 36 | `static void theList() throws Exception` |  |
| 212 | 5 | `static double keptBy(List<String> keys)` | What these kept, summed. |
| 220 | 6 | `static SectorBooks.SectorMonth swap(String key, SectorBooks.SectorMonth month) throws Exception` | A business's month put in another's place (null takes it away, as a business with nothing recorded), and the month that stood there. |
| 228 | 7 | `static void custody(double gain) throws Exception` | The gain on the city's own paper come to it, as the accounts have it for the month. |
| 238 | 6 | `static double custodyInHistory(double gain) throws Exception` | ...and as History has it for the last month, with what stood there. |
| 246 | 30 | `static void rows(String when) throws Exception` | The rows drawn are the ranking's, each with its figure, and the strip's figure is their sum. |
| 278 | 21 | `static void redOf(String when) throws Exception` | Red where it lost and only there; the reason at the size a player reads. |
| 301 | 5 | `static String after(String caption) throws Exception` | The figure under a caption on the page: the next words after it. |

### 2. the government's headlines (lines 307-407)

| line | len | member | says |
|---:|---:|---|---|
| 311 | 4 | `static double shareIn(String words)` |  |
| 316 | 91 | `static void theHeadlines() throws Exception` |  |

### UX20: what Government's new pages and Sectors' The economy say, against the model (lines 408-704)

| line | len | member | says |
|---:|---:|---|---|
| 417 | 28 | `static void overviewSays(double revenue, double spending, double balance) throws Exception` | The Overview's month, with the gains the books carry in it: BudgetLines' lines come to what the head and the flow card say, the flow closes on the balance and the gains join it, and the walk's three tiles are the mode... |
| 447 | 35 | `static void revenueRows() throws Exception` | Revenue: the taxes first, each with its rate (TaxPolicy's getters), and what is not a tax apart under its own head. |
| 484 | 19 | `static void spendingRows() throws Exception` | Spending: BudgetLines' lines a row each with its figure, those with nothing in them one line, and Infrastructure's cost as a line. |
| 505 | 14 | `static void debtSays() throws Exception` | THE DEBT as a statement: what is owed, and the month's cost in lines that come to the budget's interest line. |
| 521 | 4 | `static String figureAfter(List<String> cells, String caption)` | The words after one entry of a node's cells, or a note of what is missing. |
| 531 | 7 | `static double account(String field, double value) throws Exception` | A figure of the accounts put as a case needs it, and the figure that stood there. |
| 544 | 52 | `static void theEconomy() throws Exception` | Sectors' The economy: its four tiles are the accounts' four parts and their parts are theirs, the four come to GDP, the month's bar and the imports are the accounts' too, and the two alarms stand by their conditions: ... |
| 598 | 10 | `static boolean inOrder(String[] buyers, double[] bought, List<String> rows)` | Whether the buyers stand in the rows from the biggest figure down (a tie in either order). |
| 610 | 36 | `static void alarms() throws Exception` | Four months of output made to order, each a way the two alarms are on or off; the accounts' own month put back after. |
| 648 | 5 | `static double readField(String field) throws Exception` | One of the accounts' private figures. |
| 655 | 33 | `static void listed(String page, double total, String verb) throws Exception` | One of the two lists: its headline, its rows, its total, the Overview's head and the flow card's. |
| 690 | 8 | `static boolean nextTo(String words, String figure) throws Exception` | Whether words stand on the page with a figure within the next two after them. |
| 700 | 4 | `static String said(String start) throws Exception` | The first line on the page that starts so. |

### 3. the tone (lines 705-744)

| line | len | member | says |
|---:|---:|---|---|
| 707 | 37 | `static void theTone() throws Exception` |  |

### 4. GDP (lines 745-770)

| line | len | member | says |
|---:|---:|---|---|
| 747 | 23 | `static void gdp() throws Exception` |  |

### 5. one business (lines 771-833)

| line | len | member | says |
|---:|---:|---|---|
| 773 | 60 | `static void oneBusiness() throws Exception` |  |

### 6. it fits (lines 834-899)

| line | len | member | says |
|---:|---:|---|---|
| 836 | 48 | `static void itFits() throws Exception` |  |
| 885 | 3 | `static void fits(String what) throws Exception` |  |
| 889 | 5 | `static String faultsOf(String page) throws Exception` |  |
| 895 | 4 | `static String faults() throws Exception` |  |

### 7. wide (lines 900-947)

| line | len | member | says |
|---:|---:|---|---|
| 902 | 39 | `static void wide() throws Exception` |  |
| 942 | 5 | `static String over(String page) throws Exception` |  |

### 8. a draw (lines 948-974)

| line | len | member | says |
|---:|---:|---|---|
| 950 | 11 | `static void aDraw() throws Exception` |  |
| 962 | 7 | `static void claims(String when, boolean fold) throws Exception` |  |
| 970 | 4 | `static String foldSaying(String word) throws Exception` |  |

