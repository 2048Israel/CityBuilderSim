# OrderSearchCheck.java - 972 lines · 27 methods · 17 constants · harnesses

`ham/citybuildersim/OrderSearchCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The order searches against the countdowns they replaced (0.7.54; the order's size is a formula since BA1).
> FS6 keeps the every-order played audit; explicit store orders, native sliceFor,
> the mortgage grid and a founded window city cause refusals, carries and deep trims.
> 
> WHY. Three loops sized an order one building at a time: the investment
> desk's trim (Game.consider()), the landlords' mortgage (Mortgage.decide())
> and the order's size (BusinessInvestment.orderSize()). An order grows with
> the city, so the month did too: 4.1 s on average at 1.1 billion people and
> 14.8 s at worst (the project's spec-scale.md, section 4). Each is a search
> now. The size and the mortgage halve, because their tests are proved to
> hold on a run from one (BusinessInvestment, THE WAIT GROWS WITH THE ORDER;
> Mortgage, THE LANDLORD'S ORDER IS A RUN FROM ONE). The trim's test is not,
> so it asks the countdown's own first Game.COUNTDOWN_SLICES slices, then
> doubles down and halves (Game, THE LARGEST SLICE, WITHOUT COUNTING TO IT).
> Since BA1 the size is not a search at all: orderSize() is the gap and the
> plots, with no wait to read (section 6), and the other two tests are asked
> on the cost grown over the order's wait (THE INTEREST ON THE WAIT), a
> carry that rises with the order, so they are still runs from one.
> 
> THE COUNTDOWNS ARE KEPT HERE, as they stood in 0.7.53 (decidedByCount(),
> investedByCount(); sizedByCount() is the count of BA1's formula), and asked
> the same question at the same moment through
> BusinessInvestment.OrderWatch: every order the game decides, before
> anything is built. The trim's question is the game's: on its whole cost
> since 0.7.113 (investedByCount()), grown over the wait since BA1, by the
> carry the game reads (BusinessInvestment.carryOf()); the lender's, on the
> shortfall grown by it (decidedByCount()).
> 
> What this has to prove:
>   1. over a long run of the playtest's city, and a stretch of it at a dear
>      policy rate, every order is the countdown's: the same trim, and for a
>      refusal the same rate at the whole order, the same
>      "at prime" and the same facts for one building; and no order asks the
>      bond desk more than Game.deskCallsMost() times;
>   2. the same in that city a thousand times over, copied at COPY_MONTH:
>      its orders run past a hundred thousand, and decisions below the
>      counted slices are found by the search - and in a twin of it asked the
>      rule to 0.7.112 (0.7.113: on its whole cost an order is all but never
>      trimmed), trims deeper than the counted slices;
>   3. the trim's search on its own: the logarithmic search gives the countdown's
>      answer on every tested prefix, through the int limit, while the exact
>      search also matches it when passing counts have gaps;
>   4. Mortgage.decide() against its count on a grid of tills, incomes,
>      rates and costs, the yard running out part-way included, and (BA1)
>      under three carries: none, and two that rise with the order;
>   5. a window a bond opens (OS1, EP1's gate): an order whose till pays for
>      a few slices that fail at the sector's own rate, whose first slices
>      past the till pass on a bond's cheaper one and whose later ones are
>      past the bank's room and fail, is trimmed to the window's last slice,
>      the countdown's, in a founded city with its room set to cause it
>      and on tests of its own;
>   6. BusinessInvestment.orderSize() (BA1): the gap and the plots - the
>      fewest buildings whose capacity covers the shortfall, at least one and
>      never more plots than the city can sell - against the count up from
>      one, on a grid of shortfalls, capacities and templates, and the int
>      limit saturating where a wrap would have made a negative order.

**Uses:** [Game](Game.md) (52), [LongPlaytest](LongPlaytest.md) (33), [Mortgage](Mortgage.md) (21), [BusinessInvestment](BusinessInvestment.md) (16), [BuildingsTemplate](BuildingsTemplate.md) (15), [GameFiles](GameFiles.md) (8), [SpreadPlanner](SpreadPlanner.md) (4), [BusinessDebtManager](BusinessDebtManager.md) (3), [ScaleCheck](ScaleCheck.md) (2), [TreasuryFund](TreasuryFund.md) (2), [LandManager](LandManager.md) (2), [TempDirs](TempDirs.md) (1)

**Used by (2):** [InvestCheck](InvestCheck.md), [ShortSellingCheck](ShortSellingCheck.md)

## Sections

| line | section |
|---:|---|
| 192 | · 1. a long run, every order watched |
| 227 | · 2. the same city, a thousand times over |
| 385 | 3. the trim's search on its own |
| 453 | 4. Mortgage.decide() on a grid |
| 517 | 5. a window a bond opens, caused (OS1) |
| 668 | 6. the order's size is the gap and the plots (BA1) |
| 744 | THE WATCH: every order the game decides, asked of the countdown too |
| 869 | THE COUNTDOWNS, AS THEY STOOD IN 0.7.53 (and the size's, as BA1's formula counts it) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 75 | `OrderSearchCheck.LONG_MONTHS` | `1200` | Months the playtest's city plays with every order watched... |
| 78 | `OrderSearchCheck.DEAR_MONTHS` | `120` | ...then this many more with the policy rate held at DEAR_RATE, so the mortgage lender trims and refuses. |
| 80 | `OrderSearchCheck.DEAR_RATE` | `.15` | ...and the policy rate those months are held at. |
| 122 | `OrderSearchCheck.COPY_MONTH` | `500` | The copy of that city: the month it is copied at, how many times over, and how many months it plays. |
| 125 | `OrderSearchCheck.ROOM_GIVEN_PLOTS` | `1000` | BA1: the plots of the smallest building the city is given the ground for in section 6, which the long run's builders have left it none (orderSizes()). |
| 127 | `OrderSearchCheck.COPY_TIMES` | `1000` | ...how many times over it is copied... |
| 129 | `OrderSearchCheck.COPY_MONTHS` | `24` | ...and the months the copy plays. |
| 138 | `OrderSearchCheck.COPY_RATE` | `DEAR_RATE` | The policy rate the copy's months are held at (FR8, 2026-10-28): the long run's dear stretch's, DEAR_RATE. |
| 154 | `OrderSearchCheck.TWIN_RATE` | `.40` | The policy rate the twin's months are held at (FW9, 2026-10-25). |
| 300 | `OrderSearchCheck.TWIN_TILLS` | `{ 0,.25,.5 }` | Cash boundaries cause a refusal and deep trims on the native interest search. |
| 303 | `OrderSearchCheck.TWIN_LEAST_ORDER` | `4 * Game.COUNTDOWN_SLICES` | Four counted ranges make the quarter-funded order a deep trim. |
| 520 | `OrderSearchCheck.WINDOW_ORDER` | `94` | The order the window is caused in: Retail's Convenience Stores, more than the counted slices and past the doubling's steps (94, 78, 76, 72, 64, 48, 16, 1) of the window. |
| 522 | `OrderSearchCheck.WINDOW_TILLS` | `{ 2, 4 }` | The slices the till pays for, which fail at the sector's own rate: two and four, so the doubling's last step (slice 1) is not in the window... |
| 524 | `OrderSearchCheck.WINDOW_ROOMS` | `{ 3, 6, 9 }` | ...and how many slices past the till the bank's room reaches, which a bond raises whole and may pass: a window of that many at most. |
| 526 | `OrderSearchCheck.WINDOW_PROFIT_FROM` | `.005` | The profit of a building the sweep starts at, as a share of a twelfth of its cost (a building that earns its cost a year at 100%)... |
| 528 | `OrderSearchCheck.WINDOW_PROFIT_TO` | `1` | ...ends at... |
| 530 | `OrderSearchCheck.WINDOW_PROFIT_STEP` | `1.04` | ...and steps by. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 70 | `static int fails` |  |
| 71 | `static PrintStream out` |  |
| 72 | `static PrintStream quiet` |  |
| 749 | `final Game g` |  |
| 750 | `int invested, investedDiffer, trimmed, refused, searched` |  |
| 750 | `long deepest, largestInvested` |  |
| 751 | `int mostDeskCalls, mostCountDeskCalls, overBound` |  |
| 752 | `int mortgaged, mortgagedDiffer, mortgagedTrimmed, mortgagedRefused` |  |
| 752 | `long largestMortgage` |  |
| 754 | `int carried, mortgageCarried` | BA1: orders whose whole size carried an interest over its cost's own (the carry over 1), judged on their interest and on a mortgage; the most the carry grew a cost by. |
| 755 | `double mostCarry` |  |
| 757 | `int mortgageUnnamed` | BA1: landlords' orders whose building the hook's costs did not name to one template. |
| 758 | `String firstDiffer` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 68 | 905 | **type** `public class OrderSearchCheck` | The order searches against the countdowns they replaced (0.7.54; the order's size is a formula since BA1). |
| 156 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 161 | 5 | `static void same(String label, long actual, long expected)` |  |
| 167 | 5 | `static void quietly(Runnable r)` |  |
| 173 | 16 | `public static void main(String[] args) throws Exception` |  |
| 190 | 108 | `static void run(Path root) throws Exception` |  |
| 306 | 14 | `static void tillsAsTheLine(Game twin, Watch w)` | Explicit Convenience Store orders, no earnings, each audited by the retained countdown. |
| 327 | 30 | `static void playtestCity(Game g, int months, PrintStream quiet)` | The default playtest's city (LongPlaytest.main's seed 0): its founding by hand, then its rhythm to `months` (playtestRhythm()), all of it told to `quiet`. |
| 359 | 25 | `static void playtestRhythm(Game g, int months, PrintStream quiet)` | ...and the playtest's rhythm to `months`: a skip of its lengths, the schools, the advisor's moves and two months. |

### 3. the trim's search on its own (lines 385-452)

| line | len | member | says |
|---:|---:|---|---|
| 387 | 65 | `static void search()` |  |

### 4. Mortgage.decide() on a grid (lines 453-516)

| line | len | member | says |
|---:|---:|---|---|
| 455 | 61 | `static void grid()` |  |

### 5. a window a bond opens, caused (OS1) (lines 517-667)

| line | len | member | says |
|---:|---:|---|---|
| 542 | 10 | `static ham.citybuildersim.sectors.SpreadPlanner.MoneyGate windowGate(double room)` | THE WINDOW'S GATE (OS1). |
| 564 | 87 | `static void window(Path root) throws Exception` | THE WINDOW, CAUSED (OS1, 2026-11-01). |
| 652 | 15 | `static void emptyOrders(Game g, BuildingsTemplate store, double income)` |  |

### 6. the order's size is the gap and the plots (BA1) (lines 668-743)

| line | len | member | says |
|---:|---:|---|---|
| 678 | 65 | `static void orderSizes(Game g)` | ORDER SIZE, A FORMULA (BA1). |

### THE WATCH: every order the game decides, asked of the countdown too (lines 744-868)

| line | len | member | says |
|---:|---:|---|---|
| 748 | 120 | **type** `static final class Watch implements BusinessInvestment.OrderWatch` |  |
| 760 | 1 | `Watch(Game g)` _(in OrderSearchCheck.Watch)_ |  |
| 763 | 3 | `public void invested(BusinessInvestment.Decision d, double cash, double perUnitProfit, Game.Afford found)` _(in OrderSearchCheck.Watch)_ |  |
| 768 | 30 | `public void invested(BusinessInvestment.Decision d, double cash, LongToDoubleFunction earns, Game.Afford found)` _(in OrderSearchCheck.Watch)_ |  |
| 800 | 22 | `public void mortgaged(long asked, LongToDoubleFunction costOf, LongToDoubleFunction noiOf, double cash, double noiPerUnit, doub...` _(in OrderSearchCheck.Watch)_ |  |
| 829 | 18 | `LongToDoubleFunction carryOfTheOrder(long asked, LongToDoubleFunction costOf)` _(in OrderSearchCheck.Watch)_ | The carry the game grew the landlord's shortfall by (Game.lenderReads(): BusinessInvestment.carryOf() of the building at the insured rate). |
| 848 | 1 | `void note(String s)` _(in OrderSearchCheck.Watch)_ |  |
| 850 | 11 | `void report(String what)` _(in OrderSearchCheck.Watch)_ |  |
| 862 | 5 | `void verdicts(String what)` _(in OrderSearchCheck.Watch)_ |  |

### THE COUNTDOWNS, AS THEY STOOD IN 0.7.53 (and the size's, as BA1's formula counts it) (lines 869-972)

| line | len | member | says |
|---:|---:|---|---|
| 878 | 7 | `static int sizedByCount(BusinessInvestment plans, BuildingsTemplate template, double shortfall, double capacityPerUnit)` | BusinessInvestment.orderSize()'s count (BA1): up from one, the first number of buildings whose capacity covers the shortfall, never more than the plots, and one for a building with no capacity to count. |
| 887 | 4 | `static Mortgage.Decision decidedByCount(long asked, LongToDoubleFunction costOf, double cash, double noiPerUnit, double annualR...` | Mortgage.decide()'s count: down from what was asked, the lender's test on the shortfall grown by the order's carry (BA1; n -> 1 for none). |
| 893 | 23 | `static Mortgage.Decision decidedByCount(long asked, LongToDoubleFunction costOf, double cash, LongToDoubleFunction noiOf, doubl...` | ...with each count's own rent roll, noiOf(n) a building's rent less its carry in an order of n. |
| 925 | 3 | `static Game.Afford investedByCount(Game g, BusinessInvestment.Decision decision, double cash, double perUnitProfit)` | Game.consider()'s countdown: down from the whole order, the bond desk asked for every slice that borrows - and since 0.7.113 each slice asked the test on what the game's rule tests (Game.orderGate()): its whole cost, ... |
| 929 | 43 | `private static Game.Afford investedByCount(Game g, BusinessInvestment.Decision decision, double cash, LongToDoubleFunction earns)` |  |

