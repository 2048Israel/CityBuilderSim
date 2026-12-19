# PolicyPreviewCheck.java - 2,146 lines · 43 methods · 14 constants · harnesses

`ham/citybuildersim/PolicyPreviewCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The Policy tab's previews (0.7.36): PolicyPreview and the reads it is made
> of, held to the month's own books in a played city.
> 
> WHY. Every dial on the Policy tab shows what it would do before it is
> applied, and since 0.7.36 every "after" is a model read on the class that
> owns the arithmetic, asked of a detached copy of the policy the staged set
> was put through (the project's spec-policy-0735.md, D2). A read that did
> not reproduce the month's own figure at the city's own dials, a copy that
> wrote into the city's decision log, or a preview that differed from what
> the model computes once the same dials are applied would be a confident
> wrong answer on the screen where the player decides the budget. It is
> advice, not a model change, so nothing in the default playtest reaches it:
> this is the only place it is played.
> 
> What this has to prove:
>   1. THE COPY is every dial, detached: its own setters clamp as the city's
>      do, a move on it moves nothing in the city, and it records no decision.
>   2. AT THE CITY'S OWN POLICY every line is the month's: each sector's
>      profit tax its booked tax, its sales tax its net, the wage tax by
>      band summed to getWageTax(), property each sector's charge at the roll
>      as it stands, the contribution and both premiums off the wage bill,
>      the pensions, the EI bill on the pool, the pensioner household, the
>      central bank's compression and ceiling, the floor in today's money -
>      and THE BUDGET moves by nothing.
>   3. THE BUDGET is last month's balance plus each line's move: a tax-only
>      set moves it by the take's move, the pension by the pensions', the
>      clinic's fee by the fees at one - and since 0.7.103 (Jerus's A7) the
>      fuel duty by the month's litres at the pump at the duty charged, at
>      the city's own dial the month's duty.
>   4. THE OTHER READS: the savers' rate the bank would choose, between where
>      it is and where it heads; the compression and the ceiling at another
>      setting; the floor's cash and founding figures one way and back; the
>      floor lifting only the wages under it (WG1: the posts filled in the jobs
>      it reaches, none when it stays under every target, the city's own payroll
>      job by job, the job cover).
>   5. AFTER A LOAD the take at the city's own policy is the saved month's.
>   6. APPLIED, THE PREVIEW IS THE MODEL: the same dials set on the city
>      read as the copy did; the take struck on the copy is the take struck
>      on the city after, on the same books; a month on, the EI bill the
>      treasury paid at the top of it and the bank's tax charged there are
>      the previews struck before it, to the cent, and each payroll line is
>      the month's own at the new dials (6b: section 2 again, there).
>   7. A DIAL AT ZERO previews something (the spec's B9): the old screen
>      scaled today's figure by the ratio of two rates and read nothing from
>      a contribution, a pension, a premium or a benefit at zero.
>   8. THE FUND'S WITHDRAWAL (0.7.48, C2): at the dial in force the
>      preview's due is next month's, struck when it comes; and a year on,
>      earning nothing, the fund is its value times (1 - the rate) to the
>      twelfth, which is what twelve of the model's own withdrawals leave. With
>      cash paid in past what the rule can place (RB1), the same two on the
>      idle cash's withdrawal, the larger of the dial and a 24th.
>   9. ZONING'S BEFORE AND AFTER (0.7.107, batch Z1): a zone and a forest
>      law staged on a copy move nothing in the city, and applied read as
>      the copy did - what the zone holds, what that ground would fetch, the
>      price given up, the forest's three kinds and the ground free for
>      anyone; and a zone's tax relief is the property tax un-zoning it
>      would raise.
>  10. THE PORT DUES (FR4; the dial is FR3's): in a city whose berth has
>      worked, the dues previewed at the city's own dial are the month's,
>      Freight's and the treasury's, to the bit; at 2 twice that, which is
> ... (14 more lines in the source)

**Uses:** [PolicyPreview](PolicyPreview.md) (128), [FloorView](FloorView.md) (92), [Game](Game.md) (66), [JobType](JobType.md) (58), [LabourMarket](LabourMarket.md) (57), [HomeLoan](HomeLoan.md) (56), [Formats](Formats.md) (38), [Money](Money.md) (29), [Sectors](Sectors.md) (28), [TaxPolicy](TaxPolicy.md) (27), [PolicyBench](PolicyBench.md) (24), [TreasuryFund](TreasuryFund.md) (23), [WageBand](WageBand.md) (21), [CreditRules](CreditRules.md) (14), [Bank](Bank.md) (11), [GameFiles](GameFiles.md) (10), [Ports](Ports.md) (8), [EconomyManager](EconomyManager.md) (7), [HouseholdAccounts](HouseholdAccounts.md) (7), [CentralBank](CentralBank.md) (7), [WorldMeasures](WorldMeasures.md) (7), [PriceLevel](PriceLevel.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (5), [PopulationManager](PopulationManager.md) (5), [Zoning](Zoning.md) (5), [Unemployment](Unemployment.md) (4), [BuildingType](BuildingType.md) (4), [LandlordPortCheck](LandlordPortCheck.md) (4), [LongPlaytest](LongPlaytest.md) (3), [Sector](Sector.md) (3)... and 14 more

**Used by (2):** [GovernmentViewCheck](GovernmentViewCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md)

## Sections

| line | section |
|---:|---|
| 297 | 1. THE COPY |
| 350 | 2. AT THE CITY'S OWN POLICY |
| 428 | 7. A DIAL AT ZERO |
| 481 | 6. APPLIED, THE PREVIEW IS THE MODEL |
| 546 | 3. THE BUDGET |
| 666 | 4. THE OTHER READS |
| 873 | 11. THE MINIMUM-WAGE PAGE (WS1) |
| 1769 | 8. THE FUND'S WITHDRAWAL (0.7.48) |
| 1848 | 5. AFTER A LOAD |
| 1868 | 9. ZONING'S BEFORE AND AFTER (0.7.107) |
| 1924 | 10. THE PORT DUES (FR4) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 101 | `PolicyPreviewCheck.CENT` | `1e-5` | Money is in thousands, so this is a cent. |
| 187 | `PolicyPreviewCheck.ORDERS` | `{ { "House", "800" }, { "Convenience Store", "12" }, { "Diner", "2" }, { "Con...` | The fixture's orders (the houses 800 since PT1-M4: see city()). |
| 284 | `PolicyPreviewCheck.EI_POOL_ROUNDS` | `6` | The most employers anEiPool() closes before it gives up on a pool (IC1): the city with a post for everyone is closed into one in two or three. |
| 484 | `PolicyPreviewCheck.BANK_PROFIT` | `10_000` | FS17: the profit the bank is given to be taxed on in section 6 (D$ thousands, founding money): the month just closed's, as Bank.chargeTax() reads it at the top of the next. |
| 549 | `PolicyPreviewCheck.BUDGET_FUEL_DUTY` | `.0000215 * PriceLevel.FACTOR` | FS17: the fuel duty the budget twin's city charges, a dial set by hand (a tenth of the 21.5 cents the section stages over it), so the month's duty is a line with something in it. |
| 552 | `PolicyPreviewCheck.TWIN_SLOT` | `10` | Each scenario owns a private namespace: 0 bootstraps it, and 10 is its tested public checkpoint. |
| 669 | `PolicyPreviewCheck.HAND_DEPOSITS` | `1_000` | FS17: the deposits the bank is given by hand where a section needs depositors, each book's share (D$ thousands, founding money). |
| 712 | `PolicyPreviewCheck.LADDER_POSTS` | `100` | FS17: the posts every job has on the hand-made ladder (the city's workforce is thousands, so every post is filled), and the one job the ladder gives none. |
| 713 | `PolicyPreviewCheck.LADDER_NO_POSTS` | `JobType.UNIV_POLICY` |  |
| 1334 | `PolicyPreviewCheck.HOLD_SLOT` | `TWIN_SLOT` | REV-WGB1: the slot of the scratch folder the floor's real months are played from, a copy of the played city loaded fresh for each. |
| 1343 | `PolicyPreviewCheck.HOLD_TOLERANCE` | `.01` | REV-WGB1: how far the preview of next month may sit from the month PLAYED, and only there: the month refreshes the posts, the supply and the licences before the wages walk (SimulationEngine.updatePopulation(), Game.re... |
| 1927 | `PolicyPreviewCheck.PORT_SEA_SHARE` | `.5` | FS17: the share of the chain's dry bulk the berths are handed (LandlordPortCheck.handShares()), and the most months the berth is worked for a crew to be hired and a quote struck. |
| 1928 | `PolicyPreviewCheck.PORT_MONTHS` | `6` |  |
| 2022 | `PolicyPreviewCheck.NOTHING_TO_KEEP` | `new HomeLoan.Carry(0, 0, 0, 0, 0)` | A home that costs nothing to keep, so that the kernel's GDS and TDS multiples are the stressed payment alone over the rule's share of gross. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 91 | `static int fails` |  |
| 92 | `static PrintStream out` |  |
| 93 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 89 | 2058 | **type** `public class PolicyPreviewCheck` | The Policy tab's previews (0.7.36): PolicyPreview and the reads it is made of, held to the month's own books in a played city. |
| 95 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 103 | 1 | `static boolean near(double a, double b)` |  |
| 105 | 5 | `static void quietly(Runnable r)` |  |
| 153 | 32 | `static Game city(Path root)` | A played city with every line of the Policy tab in it: homes, shops, a diner and builders; a mine, a foundry and a fabrication shop; power, water and roads; a commercial bank (its profit tax), clinics (their fees) and... |
| 193 | 25 | `public static void main(String[] args) throws Exception` |  |
| 225 | 21 | `static void anEiPool(Game g)` | An EI pool that stays, caused. |
| 248 | 10 | `static BuildingsTemplate largestEmployer(Game g)` | The city's largest employer by its posts, or null when it has none. |
| 264 | 18 | `static boolean layOff(Game g)` | FS17: retires half of the largest employer, and of the next largest after it, until the posts retired are more than twice the city's vacancies (the posts it has, PopulationManager.getJobs(), less the posts filled, get... |
| 287 | 9 | `static void printCity(Game g)` | The city as the previews read it, for the record. |

### 1. THE COPY (lines 297-349)

| line | len | member | says |
|---:|---:|---|---|
| 299 | 50 | `static void theCopy(Game g)` |  |

### 2. AT THE CITY'S OWN POLICY (lines 350-427)

| line | len | member | says |
|---:|---:|---|---|
| 352 | 69 | `static void atTheCitysOwn(Game g, String section)` |  |
| 422 | 5 | `static double sum(java.util.Map<String, Double> m)` |  |

### 7. A DIAL AT ZERO (lines 428-480)

| line | len | member | says |
|---:|---:|---|---|
| 430 | 50 | `static void aDialAtZero(Game g)` |  |

### 6. APPLIED, THE PREVIEW IS THE MODEL (lines 481-545)

| line | len | member | says |
|---:|---:|---|---|
| 486 | 59 | `static void appliedIsTheModel(Game g)` |  |

### 3. THE BUDGET (lines 546-665)

| line | len | member | says |
|---:|---:|---|---|
| 554 | 3 | `static GameFiles twinFiles(Path root, String scenario)` |  |
| 559 | 14 | `static Game seedTwin(Path root, Game city, String scenario)` | Seed only: the scenario's tested save and reload below still use the public Game operations. |
| 574 | 5 | `static void saveTwin(Game source, String scenario)` |  |
| 585 | 14 | `static Game budgetTwin(Path root, Game city)` | FS17: a twin of the played city whose every policy line has its base set by hand and is struck by a month at it: the dials put back to the model's defaults (TaxPolicy.reset(), as city() does) and the fuel duty, which ... |
| 600 | 65 | `static void theBudget(Path root, Game city)` |  |

### 4. THE OTHER READS (lines 666-872)

| line | len | member | says |
|---:|---:|---|---|
| 671 | 39 | `static void theOtherReads(Path root, Game g)` |  |
| 723 | 24 | `static Game laddered(Path root, Game city, String scenario)` | FS17: a twin of the played city (saved to a slot of the scratch folder and loaded) whose wage ladder is made by hand, so the sections that read the floor against the ladder cause what they read: every job has LADDER_P... |
| 749 | 6 | `static void ladderMonth(Game twin)` | FS17: the labour market's own month on the ladder's figures, every band's posts at par with its supply: the wages walk to their bases and none stays under the floor in force. |
| 766 | 106 | `static void theFloorsMove(Path root, Game city)` | THE FLOOR LIFTS ONLY THE WAGES UNDER IT (WG1; it moved every wage by its own ratio until then): a job's target at a floor is its own, or the floor in today's money where that is more (LabourMarket.targetWageAt() has t... |

### 11. THE MINIMUM-WAGE PAGE (WS1) (lines 873-1768)

| line | len | member | says |
|---:|---:|---|---|
| 876 | 3 | `static boolean same(double a, double b)` | Equal to a part in a billion, or to a billionth outright: the shares and sums of a played city. |
| 881 | 9 | `static double filledWhere(Game g, java.util.function.Predicate<JobType> which)` | The posts filled in the jobs that pass `which`, as PopulationManager.getJobsFilled() counts them (posts x fill rate, unrounded): the hand sum. |
| 898 | 310 | `static void theMinimumWagePage(Path root, Game city)` | THE MINIMUM-WAGE PAGE'S FIGURES (WS1): FloorView is what the page draws and the screen recomputes nothing, so every figure is held to a hand sum of the model's own getters in the played city, and each state the page's... |
| 1222 | 110 | `static void theFloorsHold(Path root, Game city, Game twin)` | THE FLOOR'S HOLD NEXT MONTH (WGB1, Jerus's screenshot 2026-12-14: nobody out of work, unskilled work paid $20 and heading past $22, a floor staged at $21, and the page said "Workers lifted 0" while the next month paid... |
| 1346 | 6 | `static Game holdCopy(Path root)` | A fresh copy of the played city, from HOLD_SLOT. |
| 1357 | 8 | `static Game pricedCopy(Path root)` | REV-WGB1: a fresh copy priced on today's posts (Game.repriceLabour(), the wages told): the multiples the preview reads are then those of the posts, supply and licences as they stand, the figures the month on fixed fig... |
| 1367 | 6 | `static void setWages(Game t, JobType[] which, double[] to)` | Some jobs' wages set by hand in a copy (the rest as played), the population manager told. |
| 1375 | 3 | `static double apart(double a, double b)` | Relative distance, over the larger. |
| 1380 | 7 | `static double[] filledIn(Game g)` | The posts filled in each job of a city today, by ordinal (posts x fill, as getJobsFilled() counts them); 0 for a job with no posts. |
| 1389 | 5 | `static double billOf(double[] filled, LabourMarket lm)` | The bill at those posts filled and a labour market's wages. |
| 1396 | 5 | `static boolean sameRows(java.util.List<String[]> a, java.util.List<String[]> b)` | Whether two lists of the card's rows (PolicyBench.floorRows()) read the same, row by row. |
| 1403 | 4 | `static String[] rowOf(java.util.List<String[]> rows, String label)` | The row of the card's rows with that label, or null. |
| 1420 | 348 | `static void theMonthHolds(Path root, Game city)` | REV-WGB1: THE PREVIEW AGAINST THE MONTH, on fresh copies of the played city priced on today's posts (pricedCopy()), four wages set by hand around a staged floor whose next month's figure F' is half-way between the tar... |

### 8. THE FUND'S WITHDRAWAL (0.7.48) (lines 1769-1847)

| line | len | member | says |
|---:|---:|---|---|
| 1771 | 76 | `static void theWithdrawal(Game g)` |  |

### 5. AFTER A LOAD (lines 1848-1867)

| line | len | member | says |
|---:|---:|---|---|
| 1850 | 18 | `static void afterALoad(Path root, Game g)` |  |

### 9. ZONING'S BEFORE AND AFTER (0.7.107) (lines 1868-1923)

| line | len | member | says |
|---:|---:|---|---|
| 1870 | 53 | `static void zoning(Game g)` |  |

### 10. THE PORT DUES (FR4) (lines 1924-2146)

| line | len | member | says |
|---:|---:|---|---|
| 1935 | 9 | `static Game portCity(String label)` | A city with a Bulk Terminal handed to it, the berths' share in force by hand (LandlordPortCheck.seaHanded()), and months played until its berth has a crew and a bulk quote is struck, the share handed again before each... |
| 1945 | 68 | `static void portDues()` |  |
| 2015 | 5 | `static PolicyPreview.Credit credited(Game g, CreditRules.Dial dial, double value)` | The preview of the city's own rules with one of them moved on a copy: the city's rules are never the ones moved. |
| 2029 | 117 | `static void lendingRules(Game g)` | HO4: what the Policy tab's Bank rules page shows for the card and a first home is the model's own arithmetic at the rules in force, and each rule moves it as the model's does. |

