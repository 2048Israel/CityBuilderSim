# AshbourneMendsCheck.java - 962 lines · 30 methods · 28 constants · harnesses

`ham/citybuildersim/AshbourneMendsCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Four small mends from Ashbourne, and the founding year's hunger (ASH3; Jerus's Ashbourne findings 13, 15, 10 and 6,
> docs/queue/ASH-findings.md, and HG2, HG1's left-over).
> 
> WHAT THIS HAS TO PROVE, in the order of the sections; each fixture CAUSES its condition on a city of its own
> (GameFiles.scratch(), never a save slot of his) and asserts against the model's own constants:
> 
>   1. THE BUYBACK SHOWS THE BANK'S LOSS (finding 13). With the city's paper fair under what the commercial bank carries
>      it at, the buyback's quote and the central bank's holdings dial each give the bank's loss on the slices they would
>      take and its capital ratio after, from public getters, and the trade books exactly that loss.
> 
>   2. A LICENCE WAIT IS ITS SCHOOL'S DEMAND (finding 15). A sector held for want of licences makes the school that
>      grants them wanted: the need the advice quotes for it is the wait, where it read nothing before.
> 
>   3. THE ROLLOVER NETS AGAINST THE OPERATING BALANCE (finding 10). A year whose budget is a deficit only by what the
>      city built nets a maturity against its operating surplus (Game.operatingSurplusOverLastYear()), which is the
>      surplus with the year's capital spending (HistorySave's "cityCapital") added back; the old reading would net
>      nothing; and the reading comes back from a save.
> 
>   4. RETAIL WEIGHS EVERY FORMAT, WITH ITS HEADROOM TO SPARE, AND A SHORT SHELF PRICES ITS SHORTAGE (finding 6).
>      In a played town, in every month some format's forecast is short, every format is weighed; the shortage is read
>      as TARGET_HEADROOM says, an order while the shops still have less than it to spare; and a short shelf under a
>      floor its rising costs lift rises above that floor where it used to catch up to it alone. BOTH SIDES: a shelf
>      with nothing short catches up to its floor as before.
> 
>   5. THE FOUNDING YEAR IS FED (HG2). A default-founded town, which goes hungry for want of a shop, has its shelf
>      holding stock and its households short of it under CityNeeds.HUNGER_YELLOW within FOUNDED_FED_BOUND months: the
>      gate reads the shop the town goes without by the share of its job (Sector.jobShareAtTheFill()). BOTH SIDES on
>      the reading: a job no smaller than the nameplate reads the share of the posts, and a town not short reads it too.
> 
>   5b. THE ORDER THAT CLOSES THE GAP IS ASKED ON ITS OWN (REV-ASH3). The share of the job lifts only the count that
>      closes the town's gap, so where one stall fails the gate the closing pair can pass: Sector.staffableCount() finds,
>      for every order, the largest count the gate passes with each count asked, and Retail.plan() orders the pair. And
>      the money never cuts the pair to the one store the gate refused (the second look): put to Game.consider() under a
>      borrowing ban with a till for one stall (the slice that carries its interest) and with the bank lending nothing
>      more (the door's halving), none is built. BOTH SIDES: a worker fewer, the pair fails and the planner holds; with
>      workers enough that one stall passes, the ban's slice of one is built; a sector with no closing count is unchanged.
> 
>   5c. EVERY COUNT BUILT PASSES EVERY GATE, EACH ASKED (REV-ASH3's third look). Neither the staffing gate nor the money
>      is downward-closed, so no count is inferred from a neighbour's answer: put to Game.consider(), an order of 12 whose
>      staffing gate passes 1 to 4 and 12 and whose money passes 5 to 10 (EP1's bond window, through Game.setOrderGate())
>      builds none, where the slice cut to a count the staffing gate passed bought 4 that fail their interest; and with
>      the bank lending nothing more the door's halving holds the window's 10, not the 5 the till pays for. BOTH SIDES:
>      with the staffing gate passing to the window's top, the window's top is built.
> 
>   6. THE MONEY AUDIT is exact to the cent in every month every city here played.

**Uses:** [Game](Game.md) (36), [BuildingsTemplate](BuildingsTemplate.md) (21), [Retail](Retail.md) (21), [BusinessInvestment](BusinessInvestment.md) (18), [OrderDoorCheck](OrderDoorCheck.md) (18), [BuildAdvice](BuildAdvice.md) (14), [CityNeeds](CityNeeds.md) (11), [HungerCheck](HungerCheck.md) (10), [TreasuryCheck](TreasuryCheck.md) (9), [BuybackCheck](BuybackCheck.md) (9), [Debt](Debt.md) (9), [JobType](JobType.md) (9), [Sector](Sector.md) (7), [DebtManager](DebtManager.md) (5), [Rollover](Rollover.md) (5), [Buyback](Buyback.md) (4), [WorksValue](WorksValue.md) (4), [Bank](Bank.md) (3), [PopulationManager](PopulationManager.md) (3), [Founding](Founding.md) (3), [CentralBank](CentralBank.md) (2), [WageBand](WageBand.md) (2), [EducationType](EducationType.md) (2), [EconomyManager](EconomyManager.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (2), [SpreadPlanner](SpreadPlanner.md) (2), [HoldingsRules](HoldingsRules.md) (1), [BusinessServices](BusinessServices.md) (1), [BuildAdviceCheck](BuildAdviceCheck.md) (1), [AgeBand](AgeBand.md) (1)... and 3 more

**Used by (3):** [HomeMarketCheck](HomeMarketCheck.md), [HousingViewCheck](HousingViewCheck.md), [PackageCheck](PackageCheck.md)

## Sections

| line | section |
|---:|---|
| 119 | 1. the buyback shows the bank's loss |
| 288 | 2. a licence wait is its school's demand |
| 394 | 3. the rollover nets against the operating balance |
| 454 | 4. Retail weighs every format; a short shelf prices its shortage |
| 550 | 5. the founding year is fed |
| 609 | 5b. the order that closes the gap is asked on its own (REV-ASH3) |
| 747 | 5c. a bond's window under the closing count: every count built passes every gate (REV-ASH3's third look) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 75 | `AshbourneMendsCheck.FOUNDED_FED_BOUND` | `10` | The most months played from its founding for a default town's shelf to hold stock: HG2's town took 15-17. |
| 77 | `AshbourneMendsCheck.FOUNDED_SCAN` | `24` | The months section 5 plays at most looking for it. |
| 79 | `AshbourneMendsCheck.FORMATS_MONTHS` | `120` | The months section 4's played town is weighed in. |
| 81 | `AshbourneMendsCheck.COST_GROWTH` | `.02` | How fast section 4's shelf's stock grows dearer, a month, and how many months it is short. |
| 82 | `AshbourneMendsCheck.SHORT_MONTHS` | `6` |  |
| 84 | `AshbourneMendsCheck.NOTE_OF_SURPLUS` | `.5` | The note section 3's city falls due on, as a share of its operating surplus when issued. |
| 87 | `AshbourneMendsCheck.MANY_ROADS` | `1_000` | Section 3's search for the fewest roads that cost more than its year's surplus stops here. |
| 89 | `AshbourneMendsCheck.CONVENIENCE` | `"Convenience Store", SMALL_GROCERY = "Small Grocery Store"` |  |
| 91 | `AshbourneMendsCheck.audit` | `new HungerCheck.Audit()` |  |
| 122 | `AshbourneMendsCheck.RATE_STEP` | `.02` | How far the policy rate is moved a step looking for the bank's slice to be worth less, or more, than its book carries it at; and the most steps. |
| 123 | `AshbourneMendsCheck.MOST_RATE_STEPS` | `60` |  |
| 125 | `AshbourneMendsCheck.CENT` | `1e-5` | A cent, in the thousands the model counts in. |
| 127 | `AshbourneMendsCheck.DIAL_UP` | `.3` | The share of the term paper section 1 sets the central bank's dial to when it buys, and the pace (a share of it a month) it sells back at. |
| 128 | `AshbourneMendsCheck.SELL_PACE` | `.02` |  |
| 291 | `AshbourneMendsCheck.GRADUATES` | `1000` | The degree-holders section 2's town has to enrol in a school above them: many more than the wait, so it is the posts that bind and not the students. |
| 293 | `AshbourneMendsCheck.LICENCE_PREMIUM` | `3` | What an engineer's licence pays over a diploma, as a multiple: the return that makes the Institute of Technology's students willing (BuildAdviceCheck's controlled return). |
| 295 | `AshbourneMendsCheck.LICENCES_WRITTEN` | `20` | The licences written into the town whose office stands, to move its vacancy under a held answer. |
| 296 | `AshbourneMendsCheck.OFFICE` | `"Engineering Services Office"` |  |
| 612 | `AshbourneMendsCheck.STALL_OF_GAP` | `.95` | Section 5b's stall's nameplate as a share of the town's gap: under it, so two stalls close it. |
| 614 | `AshbourneMendsCheck.MOST_WORKERS_ADDED` | `60` | The most diploma workers section 5b adds to its town looking for one stall failing the gate and the closing pair passing. |
| 616 | `AshbourneMendsCheck.ORDERS_PAST_CLOSING` | `3` | How far past the closing count section 5b's orders are counted, each against every count asked one by one. |
| 648 | `AshbourneMendsCheck.TILL_STALLS` | `1.5` | The stalls' till, in stalls at the door: one paid for and not the pair. |
| 650 | `AshbourneMendsCheck.BAN_MONTHS` | `12` | The months of the borrowing ban section 5b puts the shops under. |
| 652 | `AshbourneMendsCheck.STALL_EARNS` | `2` | What section 5b's stall earns on its cost, as a multiple of what a Convenience Store earns on its own: enough to carry its interest. |
| 750 | `AshbourneMendsCheck.WINDOW_CLOSES` | `12` | Section 5c's order, its closing count (the review's case: EP1's window under a shop's closing count). |
| 752 | `AshbourneMendsCheck.WINDOW_STAFFED` | `4, WINDOW_FROM = 5, WINDOW_TO = 10` | ...the counts under it its staffing gate passes, from one; and the window a bond opens above them, its interest carried from WINDOW_FROM to WINDOW_TO (EP1's month 1226: 1 to 4 failing, 5 to 10 passing). |
| 754 | `AshbourneMendsCheck.WINDOW_DEARER` | `1e6` | How many times its whole cost the window's gate strikes a count outside the window on: nothing a stall earns carries that. |
| 756 | `AshbourneMendsCheck.HALVING_FROM` | `6` | Where the window of section 5c's halving opens: a count above half its top, so the half the door's halving reaches fails its interest. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 57 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 55 | 908 | **type** `public class AshbourneMendsCheck` | Four small mends from Ashbourne, and the founding year's hunger (ASH3; Jerus's Ashbourne findings 13, 15, 10 and 6, docs/queue/ASH-findings.md, and HG2, HG1's left-over). |
| 59 | 4 | `static void check(String label, boolean ok)` |  |
| 64 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 69 | 4 | `static void close(String label, double actual, double expected, double tol)` |  |
| 93 | 20 | `public static void main(String[] args)` |  |
| 114 | 1 | `static BuildingsTemplate template(Game g, String name)` |  |
| 117 | 1 | `static void play(Game g)` | One month of the clock, its audit taken. |

### 1. the buyback shows the bank's loss (lines 119-287)

| line | len | member | says |
|---:|---:|---|---|
| 130 | 53 | `static void buyback()` |  |
| 185 | 1 | `static Buyback.Result quote(Game g, Debt d)` | The quote for everything on offer of the piece, at any price. |
| 188 | 3 | `static double bankByHand(Debt d, Buyback.Result q)` | What the bank is paid for its face of this quote less what its book carries that face at: the discount not yet earned on it comes off the face. |
| 197 | 34 | `static void weighBuyback(String label, Game g, Debt d, boolean loss)` | A buyback of one line struck at the rates that make the bank's slice worth less (or more) than its book carries it at, and paid. |
| 237 | 28 | `static void weighDial(String label, Game g, int direction)` | The dial's move at the next press, read before it and then booked (Game.openMarketOperation(), which the press runs and which is run here by itself on the city as it stands, so nothing else of the month moves the bank... |
| 267 | 9 | `static void refreshBank(Game g)` | The press's refresh of the bank's book (Game.refreshBank(), private): the weights, the unearned discount and the book re-read off the paper and the loans. |
| 278 | 9 | `static void openMarketOperation(Game g)` | The holdings step of the press (Game.openMarketOperation(), private), run on its own. |

### 2. a licence wait is its school's demand (lines 288-393)

| line | len | member | says |
|---:|---:|---|---|
| 299 | 6 | `static void graduates(Game g, JobType licence)` | The town's degree-holders, the engineers' wage and the fees paid, put back (a month rewrites the workforce and may reprice the wage). |
| 306 | 1 | `static boolean sameBits(double a, double b)` |  |
| 308 | 85 | `static void licenceWait()` |  |

### 3. the rollover nets against the operating balance (lines 394-453)

| line | len | member | says |
|---:|---:|---|---|
| 396 | 57 | `static void rollover()` |  |

### 4. Retail weighs every format; a short shelf prices its shortage (lines 454-549)

| line | len | member | says |
|---:|---:|---|---|
| 456 | 4 | `static int indexOf(List<BuildingsTemplate> formats, String name)` |  |
| 461 | 58 | `static void formats()` |  |
| 520 | 29 | `static void shelf()` |  |

### 5. the founding year is fed (lines 550-608)

| line | len | member | says |
|---:|---:|---|---|
| 552 | 56 | `static void founding()` |  |

### 5b. the order that closes the gap is asked on its own (REV-ASH3) (lines 609-746)

| line | len | member | says |
|---:|---:|---|---|
| 619 | 6 | `static double mostForecast(Game g, Retail r)` | The most baskets any shop format's forecast wants (Retail.forecasts()): none until the households have shopped. |
| 627 | 5 | `static long everyCount(Sector s, BuildingsTemplate t, long wanted)` | The largest count up to `wanted` the gate passes, every count asked: what staffableCount() must find. |
| 634 | 12 | `static BusinessInvestment.Decision planWithOnly(Game g, Retail r, BuildingsTemplate stall)` | The planner asked with `stall` the town's one shop format; the town's own formats put back after. |
| 655 | 6 | `static long builtOf(Game g, BuildingsTemplate t)` | The template's buildings, standing and on site. |
| 663 | 4 | `static double brings(Game g, BuildingsTemplate t, long n)` | What reaches the shops' till before the door on an order of n: the register's raise and what they hold abroad (as OrderDoorCheck's). |
| 674 | 72 | `static void moneyCuts(Game g, Retail r, BuildingsTemplate cs, BuildingsTemplate stall, BusinessInvestment.Decision d, int added...` | The planner's pair put to Game.consider() as the month puts it, with a till that pays for TILL_STALLS stalls at the door: under a borrowing ban, where the slice that carries its interest is the one its own cash buys, ... |

### 5c. a bond's window under the closing count: every count built passes every gate (REV-ASH3's third look) (lines 747-962)

| line | len | member | says |
|---:|---:|---|---|
| 764 | 12 | `static ham.citybuildersim.sectors.SpreadPlanner.MoneyGate windowGate(BusinessInvestment bi, BuildingsTemplate t, long from, lon...` | EP1's window by count, through the seam the game has for another money rule (Game.setOrderGate(); OrderSearchCheck.windowGate() makes it of a till and a bank's room): a count from `from` to `to` is struck on nothing, ... |
| 786 | 91 | `static void bondWindow(Game g, BuildingsTemplate stall)` | The review's case put to Game.consider(): an order of WINDOW_CLOSES stalls whose staffing gate (the planner's, BusinessInvestment.Decision.staffedBy(), here passing 1 to WINDOW_STAFFED and the closing count) and whose... |
| 878 | 84 | `static void closingCount()` |  |

