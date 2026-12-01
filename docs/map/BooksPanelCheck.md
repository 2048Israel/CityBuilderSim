# BooksPanelCheck.java - 600 lines · 29 methods · 11 constants · harnesses

`ham/citybuildersim/BooksPanelCheck.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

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
>      ring's centre and the Overview's bar are getTotalRevenue() and getTotalExpenses() and the rows' sum, and a
>      headline's share of GDP is its rows' shares summed; the balance is revenue less spending and the gains the books carry, each on a line; EARNED
>      and its steps are the balance and the balance and its steps are BANKED; TAX TAKE is the last twelve months' on
>      every page that says it; OWED is the debt card's; the output's four parts are GDP.
>   3. A DEFICIT IS NEVER GREEN, nor a month's surplus in a year that was a deficit: every balance and level NEEDS YOU
>      has, and a city that stops taxing.
>   4. GDP FROM ANYWHERE: the top strip's GDP opens Government's Output, whose figure it is.
>   5. ONE BUSINESS: its investors' banner once on every page, its Investors page opened by its tab alone, what it owns
>      its total assets, and no pill with nothing in it - with a plant and without one.
>   6. IT FITS: in the panel nothing past the page or its card, no words cut, no words over words, on every page of the
>      two tabs, every business's, its statements' and Freight's divisions', folded and with every fold open.
>   7. ...and WIDE, where the audit found them: Investors with a piece to fit (the pill was over VALUE ADDED), and Cash &
>      debt's gauge (its labels met).
>   8. A DRAW LEAVES THE PAGE: Revenue's assessed claims are in a fold a player opens, and no line of the developer's.
> 
> {@code -Dpanel.only=1,4} runs the named sections alone.

**Uses:** [BooksBench](BooksBench.md) (34), [FollowBench](FollowBench.md) (8), [Sector](Sector.md) (7), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [NationalAccounts](NationalAccounts.md) (2), [FreightView](FreightView.md) (2), [Game](Game.md) (1), [LongPlaytest](LongPlaytest.md) (1), [Auction](Auction.md) (1), [TaxPolicy](TaxPolicy.md) (1), [SectorBooks](SectorBooks.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [Equipment](Equipment.md) (1)

## Sections

| line | section |
|---:|---|
| 167 | 1. the list |
| 256 | 2. the government's headlines |
| 384 | 3. the tone |
| 424 | 4. GDP |
| 440 | 5. one business |
| 469 | 6. it fits |
| 526 | 7. wide |
| 574 | 8. a draw |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 53 | `BooksPanelCheck.FAULTS_SHOWN` | `Integer.getInteger("panel.max", 4)` | How many of a page's faults a failing line prints. |
| 56 | `BooksPanelCheck.ROW_OFF` | `.005, HEADLINE_OFF =.05` | A row's share of GDP is written to two places: what one may be off by, and a headline's to one. |
| 59 | `BooksPanelCheck.SAME` | `1e-6` | Two sums of a budget's doubles are the same to this (founding thousands: under a cent). |
| 62 | `BooksPanelCheck.OWNED_OFF` | `8 * BooksBench.NOTHING` | A part of what a business owns that is too small for a line has none: what its eight parts may come to. |
| 65 | `BooksPanelCheck.CITY_BUILDS` | `{ { "Elementary School", "3" }, { "High School", "1" }, { "Police Station", "...` | What the city itself runs in the stocked town: lines of Spending, and more than one month's taxes. |
| 68 | `BooksPanelCheck.BORROWS` | `2000` | What the stocked town borrows (founding thousands). |
| 71 | `BooksPanelCheck.GAIN` | `40` | An exchange gain the books carry (founding thousands). |
| 74 | `BooksPanelCheck.FOLDS` | `40` | How many folds of a page are opened, which is more than any page has. |
| 76 | `BooksPanelCheck.GOV_PAGES` | `List.of("Overview", "Revenue", "Spending", "Output")` |  |
| 77 | `BooksPanelCheck.PAGES` | `List.of("Operations", "Income", "Balance sheet", "Cash & debt", "Investors")` |  |
| 258 | `BooksPanelCheck.SHARE_OF_GDP` | `Pattern.compile("([−-]?[0-9.]+)% of(?:annual \|annualised)?GDP")` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `static PrintStream out` |  |
| 50 | `static int fails` |  |
| 79 | `static Game g` |  |
| 80 | `static BooksBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 47 | 554 | **type** `public class BooksPanelCheck` | Sectors and Government hold in the panel: what a business keeps and what the government takes in are read there, every headline is the sum of the rows under it, and nothing runs out, is cut or is written over. |
| 82 | 24 | `public static void main(String[] args) throws Exception` |  |
| 107 | 1 | `static void check(String label, boolean ok)` |  |
| 109 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 114 | 4 | `static boolean runs(int section)` |  |
| 120 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` | Run with the game's narration discarded. |
| 127 | 11 | `static void town() throws Exception` | The playtest's young town, with nothing built in a third of its businesses. |
| 140 | 24 | `static void stocked() throws Exception` | ...then a building in every business with none, and fourteen months: a year of its own to compare with. |
| 165 | 1 | `static NationalAccounts na()` |  |

### 1. the list (lines 167-255)

| line | len | member | says |
|---:|---:|---|---|
| 169 | 24 | `static void theList() throws Exception` |  |
| 195 | 30 | `static void rows(String when) throws Exception` | The rows drawn are the ranking's, each with its figure, and the strip's figure is their sum. |
| 227 | 21 | `static void redOf(String when) throws Exception` | Red where it lost and only there; the reason at the size a player reads. |
| 250 | 5 | `static String after(String caption) throws Exception` | The figure under a caption on the page: the next words after it. |

### 2. the government's headlines (lines 256-383)

| line | len | member | says |
|---:|---:|---|---|
| 260 | 4 | `static double shareIn(String words)` |  |
| 265 | 68 | `static void theHeadlines() throws Exception` |  |
| 335 | 32 | `static void listed(String page, double total, String verb) throws Exception` | One of the two lists: its headline, its rows, its total, the Overview's ring and bar. |
| 369 | 8 | `static boolean nextTo(String words, String figure) throws Exception` | Whether words stand on the page with a figure within the next two after them. |
| 379 | 4 | `static String said(String start) throws Exception` | The first line on the page that starts so. |

### 3. the tone (lines 384-423)

| line | len | member | says |
|---:|---:|---|---|
| 386 | 37 | `static void theTone() throws Exception` |  |

### 4. GDP (lines 424-439)

| line | len | member | says |
|---:|---:|---|---|
| 426 | 13 | `static void gdp() throws Exception` |  |

### 5. one business (lines 440-468)

| line | len | member | says |
|---:|---:|---|---|
| 442 | 26 | `static void oneBusiness() throws Exception` |  |

### 6. it fits (lines 469-525)

| line | len | member | says |
|---:|---:|---|---|
| 471 | 39 | `static void itFits() throws Exception` |  |
| 511 | 3 | `static void fits(String what) throws Exception` |  |
| 515 | 5 | `static String faultsOf(String page) throws Exception` |  |
| 521 | 4 | `static String faults() throws Exception` |  |

### 7. wide (lines 526-573)

| line | len | member | says |
|---:|---:|---|---|
| 528 | 39 | `static void wide() throws Exception` |  |
| 568 | 5 | `static String over(String page) throws Exception` |  |

### 8. a draw (lines 574-600)

| line | len | member | says |
|---:|---:|---|---|
| 576 | 11 | `static void aDraw() throws Exception` |  |
| 588 | 7 | `static void claims(String when, boolean fold) throws Exception` |  |
| 596 | 4 | `static String foldSaying(String word) throws Exception` |  |

