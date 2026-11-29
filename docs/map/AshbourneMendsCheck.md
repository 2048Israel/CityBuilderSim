# AshbourneMendsCheck.java - 580 lines · 21 methods · 17 constants · harnesses

`ham/citybuildersim/AshbourneMendsCheck.java` - generated 2026-11-28 by CodeMap; line numbers are as of that run.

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
>   6. THE MONEY AUDIT is exact to the cent in every month every city here played.

**Uses:** [Game](Game.md) (26), [Retail](Retail.md) (17), [BuildAdvice](BuildAdvice.md) (14), [CityNeeds](CityNeeds.md) (11), [TreasuryCheck](TreasuryCheck.md) (9), [BuybackCheck](BuybackCheck.md) (9), [Debt](Debt.md) (9), [HungerCheck](HungerCheck.md) (8), [BuildingsTemplate](BuildingsTemplate.md) (7), [DebtManager](DebtManager.md) (5), [JobType](JobType.md) (5), [Rollover](Rollover.md) (5), [Buyback](Buyback.md) (4), [WorksValue](WorksValue.md) (4), [Bank](Bank.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [Sector](Sector.md) (3), [CentralBank](CentralBank.md) (2), [EducationType](EducationType.md) (2), [PopulationManager](PopulationManager.md) (2), [Founding](Founding.md) (2), [HoldingsRules](HoldingsRules.md) (1), [WageBand](WageBand.md) (1), [BusinessServices](BusinessServices.md) (1), [BuildAdviceCheck](BuildAdviceCheck.md) (1), [AgeBand](AgeBand.md) (1), [TaxPolicy](TaxPolicy.md) (1), [HouseholdBalance](HouseholdBalance.md) (1)

## Sections

| line | section |
|---:|---|
| 100 | 1. the buyback shows the bank's loss |
| 269 | 2. a licence wait is its school's demand |
| 375 | 3. the rollover nets against the operating balance |
| 426 | 4. Retail weighs every format; a short shelf prices its shortage |
| 522 | 5. the founding year is fed |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 60 | `AshbourneMendsCheck.FOUNDED_FED_BOUND` | `10` | The most months played from its founding for a default town's shelf to hold stock: HG2's town took 15-17. |
| 62 | `AshbourneMendsCheck.FOUNDED_SCAN` | `24` | The months section 5 plays at most looking for it. |
| 64 | `AshbourneMendsCheck.FORMATS_MONTHS` | `120` | The months section 4's played town is weighed in. |
| 66 | `AshbourneMendsCheck.COST_GROWTH` | `.02` | How fast section 4's shelf's stock grows dearer, a month, and how many months it is short. |
| 67 | `AshbourneMendsCheck.SHORT_MONTHS` | `6` |  |
| 69 | `AshbourneMendsCheck.NOTE_OF_SURPLUS` | `.5` | The note section 3's city falls due on, as a share of its operating surplus when issued. |
| 71 | `AshbourneMendsCheck.CONVENIENCE` | `"Convenience Store", SMALL_GROCERY = "Small Grocery Store"` |  |
| 73 | `AshbourneMendsCheck.audit` | `new HungerCheck.Audit()` |  |
| 103 | `AshbourneMendsCheck.RATE_STEP` | `.02` | How far the policy rate is moved a step looking for the bank's slice to be worth less, or more, than its book carries it at; and the most steps. |
| 104 | `AshbourneMendsCheck.MOST_RATE_STEPS` | `60` |  |
| 106 | `AshbourneMendsCheck.CENT` | `1e-5` | A cent, in the thousands the model counts in. |
| 108 | `AshbourneMendsCheck.DIAL_UP` | `.3` | The share of the term paper section 1 sets the central bank's dial to when it buys, and the pace (a share of it a month) it sells back at. |
| 109 | `AshbourneMendsCheck.SELL_PACE` | `.02` |  |
| 272 | `AshbourneMendsCheck.GRADUATES` | `1000` | The degree-holders section 2's town has to enrol in a school above them: many more than the wait, so it is the posts that bind and not the students. |
| 274 | `AshbourneMendsCheck.LICENCE_PREMIUM` | `3` | What an engineer's licence pays over a diploma, as a multiple: the return that makes the Institute of Technology's students willing (BuildAdviceCheck's controlled return). |
| 276 | `AshbourneMendsCheck.LICENCES_WRITTEN` | `20` | The licences written into the town whose office stands, to move its vacancy under a held answer. |
| 277 | `AshbourneMendsCheck.OFFICE` | `"Engineering Services Office"` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 42 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 40 | 541 | **type** `public class AshbourneMendsCheck` | Four small mends from Ashbourne, and the founding year's hunger (ASH3; Jerus's Ashbourne findings 13, 15, 10 and 6, docs/queue/ASH-findings.md, and HG2, HG1's left-over). |
| 44 | 4 | `static void check(String label, boolean ok)` |  |
| 49 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 54 | 4 | `static void close(String label, double actual, double expected, double tol)` |  |
| 75 | 19 | `public static void main(String[] args)` |  |
| 95 | 1 | `static BuildingsTemplate template(Game g, String name)` |  |
| 98 | 1 | `static void play(Game g)` | One month of the clock, its audit taken. |

### 1. the buyback shows the bank's loss (lines 100-268)

| line | len | member | says |
|---:|---:|---|---|
| 111 | 53 | `static void buyback()` |  |
| 166 | 1 | `static Buyback.Result quote(Game g, Debt d)` | The quote for everything on offer of the piece, at any price. |
| 169 | 3 | `static double bankByHand(Debt d, Buyback.Result q)` | What the bank is paid for its face of this quote less what its book carries that face at: the discount not yet earned on it comes off the face. |
| 178 | 34 | `static void weighBuyback(String label, Game g, Debt d, boolean loss)` | A buyback of one line struck at the rates that make the bank's slice worth less (or more) than its book carries it at, and paid. |
| 218 | 28 | `static void weighDial(String label, Game g, int direction)` | The dial's move at the next press, read before it and then booked (Game.openMarketOperation(), which the press runs and which is run here by itself on the city as it stands, so nothing else of the month moves the bank... |
| 248 | 9 | `static void refreshBank(Game g)` | The press's refresh of the bank's book (Game.refreshBank(), private): the weights, the unearned discount and the book re-read off the paper and the loans. |
| 259 | 9 | `static void openMarketOperation(Game g)` | The holdings step of the press (Game.openMarketOperation(), private), run on its own. |

### 2. a licence wait is its school's demand (lines 269-374)

| line | len | member | says |
|---:|---:|---|---|
| 280 | 6 | `static void graduates(Game g, JobType licence)` | The town's degree-holders, the engineers' wage and the fees paid, put back (a month rewrites the workforce and may reprice the wage). |
| 287 | 1 | `static boolean sameBits(double a, double b)` |  |
| 289 | 85 | `static void licenceWait()` |  |

### 3. the rollover nets against the operating balance (lines 375-425)

| line | len | member | says |
|---:|---:|---|---|
| 377 | 48 | `static void rollover()` |  |

### 4. Retail weighs every format; a short shelf prices its shortage (lines 426-521)

| line | len | member | says |
|---:|---:|---|---|
| 428 | 4 | `static int indexOf(List<BuildingsTemplate> formats, String name)` |  |
| 433 | 58 | `static void formats()` |  |
| 492 | 29 | `static void shelf()` |  |

### 5. the founding year is fed (lines 522-580)

| line | len | member | says |
|---:|---:|---|---|
| 524 | 56 | `static void founding()` |  |

