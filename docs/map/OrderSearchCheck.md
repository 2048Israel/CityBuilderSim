# OrderSearchCheck.java - 1,139 lines · 34 methods · 17 constants · harnesses

`ham/citybuildersim/OrderSearchCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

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
> Mortgage, THE LANDLORD'S ORDER IS A RUN FROM ONE). The trim can pass in
> separate windows. It searches from the largest, bounding a range only
> where even its highest earnings cannot pay its lowest interest (Game, THE LARGEST SLICE).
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

**Uses:** [Game](Game.md) (70), [LongPlaytest](LongPlaytest.md) (33), [BusinessInvestment](BusinessInvestment.md) (26), [BuildingsTemplate](BuildingsTemplate.md) (21), [Mortgage](Mortgage.md) (21), [GameFiles](GameFiles.md) (8), [ScaleCheck](ScaleCheck.md) (7), [BusinessDebtManager](BusinessDebtManager.md) (4), [SpreadPlanner](SpreadPlanner.md) (4), [BuildingManager](BuildingManager.md) (2), [EconomyManager](EconomyManager.md) (2), [JobType](JobType.md) (2), [TreasuryFund](TreasuryFund.md) (2), [LandManager](LandManager.md) (2), [TempDirs](TempDirs.md) (1), [InvestCheck](InvestCheck.md) (1), [StackCrew](StackCrew.md) (1), [Sectors](Sectors.md) (1), [DecisionLog](DecisionLog.md) (1)

**Used by (5):** [BuildCardCheck](BuildCardCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CreditCheck](CreditCheck.md), [InvestCheck](InvestCheck.md), [ShortSellingCheck](ShortSellingCheck.md)

## Sections

| line | section |
|---:|---|
| 345 | · 1. a long run, every order watched |
| 380 | · 2. the same city, a thousand times over |
| 538 | 3. the trim's search on its own |
| 606 | 4. Mortgage.decide() on a grid |
| 670 | 5. a window a bond opens, caused (OS1) |
| 821 | 6. the order's size is the gap and the plots (BA1) |
| 897 | THE WATCH: every order the game decides, asked of the countdown too |
| 1025 | THE COUNTDOWNS, AS THEY STOOD IN 0.7.53 (and the size's, as BA1's formula counts it) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 78 | `OrderSearchCheck.LONG_MONTHS` | `1200` | Months the playtest's city plays with every order watched... |
| 81 | `OrderSearchCheck.DEAR_MONTHS` | `120` | ...then this many more with the policy rate held at DEAR_RATE, so the mortgage lender trims and refuses. |
| 83 | `OrderSearchCheck.DEAR_RATE` | `.15` | ...and the policy rate those months are held at. |
| 125 | `OrderSearchCheck.COPY_MONTH` | `500` | The copy of that city: the month it is copied at, how many times over, and how many months it plays. |
| 128 | `OrderSearchCheck.ROOM_GIVEN_PLOTS` | `1000` | BA1: the plots of the smallest building the city is given the ground for in section 6, which the long run's builders have left it none (orderSizes()). |
| 130 | `OrderSearchCheck.COPY_TIMES` | `1000` | ...how many times over it is copied... |
| 132 | `OrderSearchCheck.COPY_MONTHS` | `24` | ...and the months the copy plays. |
| 141 | `OrderSearchCheck.COPY_RATE` | `DEAR_RATE` | The policy rate the copy's months are held at (FR8, 2026-10-28): the long run's dear stretch's, DEAR_RATE. |
| 157 | `OrderSearchCheck.TWIN_RATE` | `.40` | The policy rate the twin's months are held at (FW9, 2026-10-25). |
| 453 | `OrderSearchCheck.TWIN_TILLS` | `{ 0,.25,.5 }` | Cash boundaries cause a refusal and deep trims on the native interest search. |
| 456 | `OrderSearchCheck.TWIN_LEAST_ORDER` | `4 * Game.COUNTDOWN_SLICES` | Four counted ranges make the quarter-funded order a deep trim. |
| 673 | `OrderSearchCheck.WINDOW_ORDER` | `94` | The order the window is caused in: Retail's Convenience Stores, more than the counted slices and past the doubling's steps (94, 78, 76, 72, 64, 48, 16, 1) of the window. |
| 675 | `OrderSearchCheck.WINDOW_TILLS` | `{ 2, 4 }` | The slices the till pays for, which fail at the sector's own rate: two and four, so the doubling's last step (slice 1) is not in the window... |
| 677 | `OrderSearchCheck.WINDOW_ROOMS` | `{ 3, 6, 9 }` | ...and how many slices past the till the bank's room reaches, which a bond raises whole and may pass: a window of that many at most. |
| 679 | `OrderSearchCheck.WINDOW_PROFIT_FROM` | `.005` | The profit of a building the sweep starts at, as a share of a twelfth of its cost (a building that earns its cost a year at 100%)... |
| 681 | `OrderSearchCheck.WINDOW_PROFIT_TO` | `1` | ...ends at... |
| 683 | `OrderSearchCheck.WINDOW_PROFIT_STEP` | `1.04` | ...and steps by. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 73 | `static int fails` |  |
| 74 | `static PrintStream out` |  |
| 75 | `static PrintStream quiet` |  |
| 902 | `final Game g` |  |
| 903 | `int invested, investedDiffer, trimmed, refused, searched` |  |
| 903 | `long deepest, largestInvested` |  |
| 904 | `int mostDeskCalls, mostCountDeskCalls, overBound` |  |
| 905 | `int mortgaged, mortgagedDiffer, mortgagedTrimmed, mortgagedRefused` |  |
| 905 | `long largestMortgage` |  |
| 907 | `int carried, mortgageCarried` | BA1: orders whose whole size carried an interest over its cost's own (the carry over 1), judged on their interest and on a mortgage; the most the carry grew a cost by. |
| 908 | `double mostCarry` |  |
| 910 | `int mortgageUnnamed` | BA1: landlords' orders whose building the hook's costs did not name to one template. |
| 911 | `String firstDiffer` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 71 | 1069 | **type** `public class OrderSearchCheck` | The order searches against the countdowns they replaced (0.7.54; the order's size is a formula since BA1). |
| 159 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 164 | 5 | `static void same(String label, long actual, long expected)` |  |
| 170 | 5 | `static void quietly(Runnable r)` |  |
| 176 | 17 | `public static void main(String[] args) throws Exception` |  |
| 195 | 54 | `static void retailBounds() throws Exception` | The native search and a countdown over every prefix of a rounded Retail earnings window. |
| 250 | 29 | `private static void noSiteOutput(Game game, BuildingsTemplate shop)` |  |
| 280 | 43 | `private static void nativeEarningsBounds(Game game)` |  |
| 324 | 18 | `private static void historyIndependentSearch(Game game, BuildingsTemplate shop)` |  |
| 343 | 108 | `static void run(Path root) throws Exception` |  |
| 459 | 14 | `static void tillsAsTheLine(Game twin, Watch w)` | Explicit Convenience Store orders, no earnings, each audited by the retained countdown. |
| 480 | 30 | `static void playtestCity(Game g, int months, PrintStream quiet)` | The default playtest's city (LongPlaytest.main's seed 0): its founding by hand, then its rhythm to `months` (playtestRhythm()), all of it told to `quiet`. |
| 512 | 25 | `static void playtestRhythm(Game g, int months, PrintStream quiet)` | ...and the playtest's rhythm to `months`: a skip of its lengths, the schools, the advisor's moves and two months. |

### 3. the trim's search on its own (lines 538-605)

| line | len | member | says |
|---:|---:|---|---|
| 540 | 65 | `static void search()` |  |

### 4. Mortgage.decide() on a grid (lines 606-669)

| line | len | member | says |
|---:|---:|---|---|
| 608 | 61 | `static void grid()` |  |

### 5. a window a bond opens, caused (OS1) (lines 670-820)

| line | len | member | says |
|---:|---:|---|---|
| 695 | 10 | `static ham.citybuildersim.sectors.SpreadPlanner.MoneyGate windowGate(double room)` | THE WINDOW'S GATE (OS1). |
| 717 | 87 | `static void window(Path root) throws Exception` | THE WINDOW, CAUSED (OS1, 2026-11-01). |
| 805 | 15 | `static void emptyOrders(Game g, BuildingsTemplate store, double income)` |  |

### 6. the order's size is the gap and the plots (BA1) (lines 821-896)

| line | len | member | says |
|---:|---:|---|---|
| 831 | 65 | `static void orderSizes(Game g)` | ORDER SIZE, A FORMULA (BA1). |

### THE WATCH: every order the game decides, asked of the countdown too (lines 897-1024)

| line | len | member | says |
|---:|---:|---|---|
| 901 | 123 | **type** `static final class Watch implements BusinessInvestment.OrderWatch` |  |
| 913 | 1 | `Watch(Game g)` _(in OrderSearchCheck.Watch)_ |  |
| 916 | 3 | `public void invested(BusinessInvestment.Decision d, double cash, double perUnitProfit, Game.Afford found)` _(in OrderSearchCheck.Watch)_ |  |
| 921 | 3 | `public void invested(BusinessInvestment.Decision d, double cash, LongToDoubleFunction earns, Game.Afford found)` _(in OrderSearchCheck.Watch)_ |  |
| 925 | 29 | `private void compare(BusinessInvestment.Decision d, Game.Afford found, Game.Afford byCount)` _(in OrderSearchCheck.Watch)_ |  |
| 956 | 22 | `public void mortgaged(long asked, LongToDoubleFunction costOf, LongToDoubleFunction noiOf, double cash, double noiPerUnit, doub...` _(in OrderSearchCheck.Watch)_ |  |
| 985 | 18 | `LongToDoubleFunction carryOfTheOrder(long asked, LongToDoubleFunction costOf)` _(in OrderSearchCheck.Watch)_ | The carry the game grew the landlord's shortfall by (Game.lenderReads(): BusinessInvestment.carryOf() of the building at the insured rate). |
| 1004 | 1 | `void note(String s)` _(in OrderSearchCheck.Watch)_ |  |
| 1006 | 11 | `void report(String what)` _(in OrderSearchCheck.Watch)_ |  |
| 1018 | 5 | `void verdicts(String what)` _(in OrderSearchCheck.Watch)_ |  |

### THE COUNTDOWNS, AS THEY STOOD IN 0.7.53 (and the size's, as BA1's formula counts it) (lines 1025-1139)

| line | len | member | says |
|---:|---:|---|---|
| 1034 | 7 | `static int sizedByCount(BusinessInvestment plans, BuildingsTemplate template, double shortfall, double capacityPerUnit)` | BusinessInvestment.orderSize()'s count (BA1): up from one, the first number of buildings whose capacity covers the shortfall, never more than the plots, and one for a building with no capacity to count. |
| 1043 | 4 | `static Mortgage.Decision decidedByCount(long asked, LongToDoubleFunction costOf, double cash, double noiPerUnit, double annualR...` | Mortgage.decide()'s count: down from what was asked, the lender's test on the shortfall grown by the order's carry (BA1; n -> 1 for none). |
| 1049 | 23 | `static Mortgage.Decision decidedByCount(long asked, LongToDoubleFunction costOf, double cash, LongToDoubleFunction noiOf, doubl...` | ...with each count's own rent roll, noiOf(n) a building's rent less its carry in an order of n. |
| 1081 | 4 | `static Game.Afford investedByCount(Game g, BusinessInvestment.Decision decision, double cash, double perUnitProfit)` | Game.consider()'s countdown: down from the whole order, the bond desk asked for every slice that borrows - and since 0.7.113 each slice asked the test on what the game's rule tests (Game.orderGate()): its whole cost, ... |
| 1086 | 3 | `static Game.Afford investedByCountNative(Game g, BusinessInvestment.Decision decision, double cash, LongToDoubleFunction earns)` |  |
| 1090 | 3 | `static double doorCost(Game game, BuildingsTemplate t, long n)` |  |
| 1094 | 45 | `private static Game.Afford investedByCount(Game g, BusinessInvestment.Decision decision, double cash, LongToDoubleFunction earn...` |  |

