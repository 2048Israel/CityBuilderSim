# CreditCrunchCheck.java - 1,268 lines · 34 methods · 20 constants · harnesses

`ham/citybuildersim/CreditCrunchCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> A credit crunch and the city's homes (MC1, 2026-11-20): a bank whose
> leverage ratio binds, standing in its band between its leverage minimum and
> its target, the landlords' insured mortgages refused at its door for its
> capital, and the owners asked for what the till lacks on the order.
> 
> WHY: CU2's 80-run ensemble found SHOCK seed 13 with up to 174 households
> with neither a home nor one to double up in (m738-776, F1's one finding):
> every month from m705 to m772 the landlords' plan asked for 20-33 Low-Rise
> Apartments, and the door refused each order for the bank's capital
> (BusinessDebtManager.canFundMortgage(), MORTGAGE_CAPITAL) while its leverage
> ratio bound. One block was built in 70 months. The owners were asked only
> for the down payment, which buys nothing when the bank lends nothing; HN1's
> door buys outright only what the till already holds. Now, while the bank's
> capital rule has no room for the order's mortgage, the owners are asked for
> what the till lacks on the order (Game.consider(), ...AND THE WHOLE ORDER
> WHILE THE BANK IS SHORT; docs/queue/MC1-notes.md has the three candidates).
> This harness builds the crunch itself rather than waiting for a played path
> to reach one: a desk and a bank by hand for the test, and a played city
> whose bank its restore setters hold halfway down its leverage band, its
> homes cut at the start to the doubling valve's last few households.
> 
> WHY THE HOLD MOVES CASH AND DEPOSITS FROM ABROAD TOGETHER (FS9: the
> played city moved under it with HN1-A, seed 13 standing at 483
> households at m150 where it stood at 930): the desks' capital rule is
> struck inside the month, in Game.startOfMonthUpdate() (strikeBankBonds(),
> lendingGrowthLimit(), lendsOnlyToKeepBorrowersGoing(), leverageBinds()),
> and the bank's equity and exposure hardly move between the hold before
> the month and that strike. What had moved was the book: it weighs nearly
> all of the bank's exposure, so the risk-based requirement (CAPITAL_RATIO
> of the weighted book) was the larger of the two, and a hold by cash alone
> set the leverage ratio to the band while the leverage requirement did not
> bind: the rule was the risk weights', the bank under its risk minimum
> and lending only to keep borrowers going, most months. The hold now
> brings the exposure to BINDS_BY times what the risk weights ask (cash,
> funded by deposits from abroad, which weigh nothing) and sets the equity
> by the deposits, so the leverage requirement is the larger and the ratio
> stands in its band at the strike. Game.nextMonth() sets the deposits
> from abroad back to the hot money's stock after the strike, so the bank
> a month ends on is not the one its rule was struck on: section 4 holds
> and strikes again before its order.
> 
> What this has to prove:
>   1. the door's capital test asked first (mortgageShortOfCapital()) says
>      what the door says, records nothing, and is no while the risk weights
>      bind, the lender is shut, the landlord is banned or past its default
>      point; the owners are asked for the whole order (ownersAskOnMortgage())
>      only while it says short, on the loan the door is asked for once the
>      down payment is in, never on the cost less a till under the down
>      payment (REV-MC1);
>   2. the fixture: a played city whose bank's leverage requirement is the
>      larger and its ratio held in its band before every month of the crunch
>      (so the rule the month strikes is the band's), its landlords asking for homes the
>      lender's own test passes and the bank has no capital to lend on (the tenants
>      given the means until they have: HO1, fundTheTenants()), ground for GROUND_BLOCKS of their blocks
>      stood before every month (FS9: HT1's path left them none for 25 months),
>      its households doubled up to within a few of the valve's ceiling;
>   3. through the crunch the owners put in what the till lacked, homes are
>      built, no month leaves more households with no home
>      (FamilyModel.getStillUnplaced()) than the crunch's first, each month over
>      WATCH is one the bank was short for the landlords' order, and once the
> ... (15 more lines in the source)

**Uses:** [Game](Game.md) (46), [Bank](Bank.md) (43), [LongPlaytest](LongPlaytest.md) (35), [MoneyAudit](MoneyAudit.md) (23), [BusinessDebtManager](BusinessDebtManager.md) (22), [Equity](Equity.md) (21), [Mortgage](Mortgage.md) (20), [BuildingsTemplate](BuildingsTemplate.md) (15), [GameFiles](GameFiles.md) (6), [FamilyModel](FamilyModel.md) (5), [TreasuryFund](TreasuryFund.md) (4), [BankRules](BankRules.md) (3), [BusinessInvestment](BusinessInvestment.md) (3), [DebtManager](DebtManager.md) (3), [LandParcel](LandParcel.md) (2), [HousingMarket](HousingMarket.md) (2), [EconomyManager](EconomyManager.md) (2), [Sectors](Sectors.md) (1), [BuildingManager](BuildingManager.md) (1), [Household](Household.md) (1), [Exchange](Exchange.md) (1), [Investor](Investor.md) (1), [Founding](Founding.md) (1)

## Sections

| line | section |
|---:|---|
| 180 | 1. THE DOOR'S CAPITAL TEST, ASKED FIRST - a desk and a bank by hand |
| 422 | 2-3. A PLAYED CITY, ITS BANK HELD IN ITS BAND |
| 797 | 4. AN ORDER THE OWNERS' ISSUE FALLS SHORT OF - caused at TO |
| 1178 | THE FOUNDING AND THE RHYTHM - the ensemble's foundAndPlay(), as |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 92 | `CreditCrunchCheck.RE` | `Sectors.REAL_ESTATE` |  |
| 185 | `CreditCrunchCheck.OWED` | `1_000_000, OWNED = 100_000_000` | What the landlords owe before the month, and what they own: room to spare under the default point. |
| 427 | `CreditCrunchCheck.SEED` | `13` | The ensemble's seed CU2 found the crunch on (SHOCK seed 13, the AUTO2 path before its shock). |
| 429 | `CreditCrunchCheck.FROM` | `150, TO = 270` | The crunch, months already run: from the city's first years of growth, before its bank's leverage first binds on its own. |
| 431 | `CreditCrunchCheck.HOLD` | `.5` | Where the bank is held: halfway from its leverage minimum to its target. |
| 433 | `CreditCrunchCheck.MARGIN` | `12` | ★ The households the placement may still take when the crunch starts: the homes cut to the doubling valve's last few. |
| 435 | `CreditCrunchCheck.TARGET` | `.02` | The ensemble's AUTO2: the autopilot at this target, every month (Ensemble.TARGET). |
| 442 | `CreditCrunchCheck.months` | `new ArrayList<>()` |  |
| 455 | `CreditCrunchCheck.BINDS_BY` | `1.25` | ★ How far over the risk-based requirement the hold puts the leverage requirement: the book may weigh a quarter more by the strike. |
| 507 | `CreditCrunchCheck.GROUND_BLOCKS` | `CreditCrunchCheck.ORDER` | ★ The ground stood before each crunch month, in blocks of Low-Rise Apartments: section 4's order, so the landlords never wait on land. |
| 556 | `CreditCrunchCheck.WATCH` | `1` | The households placed nowhere that LongPlaytest's watch flags past (its audit's "households with no home"): one, the rounding. |
| 617 | `CreditCrunchCheck.TENANT_MONTHS` | `2 * HousingMarket.SAVINGS_MONTHS` | ★ The most months' take-home the tenants are given for the landlords to be asked for homes the lender passes: HousingMarket funds a year's housing out of savings. |
| 802 | `CreditCrunchCheck.ORDER` | `6` | ★ The order caused (REV-FB15): main's seed 13 asked for up to six blocks while its bank was short (m190-194). |
| 804 | `CreditCrunchCheck.TILL` | `1.5` | ★ The till the order meets, in the door's price of one block: one block outright, whatever the issue brings. |
| 806 | `CreditCrunchCheck.MAX_PLOTS` | `60` | The plots the fixture may buy for the order's ground. |
| 817 | `CreditCrunchCheck.ORDER_RATE` | `.08` | ★ The insured mortgage rate the order is read at (R1g): a calm market's, so the lender's test passes more of the order than the till buys outright and what trims it is the bank's capital. |
| 819 | `CreditCrunchCheck.RATE_STEP` | `.01` | The step the insured rate is lowered by from ORDER_RATE until the lender passes more than the till buys outright (ASH3). |
| 821 | `CreditCrunchCheck.RATE_FLOOR` | `.02` | The lowest insured rate section 4 holds the order at (ASH3): 2%, about the lowest US insured mortgage rate of 2020-21. |
| 823 | `CreditCrunchCheck.BANK_OFFERS` | `24` | The most bank offers the owners make before the landlords ask (ASH3), each with their whole offering budget: each leaves about three quarters of it, so 24 bring a budget down by a thousand times. |
| 840 | `CreditCrunchCheck.TWIN_SLOT` | `1` | The scratch slot of the twin's save. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 89 | `static PrintStream out` |  |
| 90 | `static int fails` |  |
| 443 | `static long askedThisMonth` |  |
| 444 | `static boolean shortThisMonth` |  |
| 446 | `static double lenderCost` | What the lender's watch read the last order at, its whole cost (Game.lenderReads()' costOf). |
| 448 | `static long lenderPassed` | ...and the lender's own reading of it (R1g): how many its test passed, the rent a unit it read, at the rate it tested. |
| 449 | `static double lenderNoi` |  |
| 450 | `static double roomAtStart` |  |
| 451 | `static double singleDoorRoom` |  |
| 452 | `static long cutHomes` |  |
| 457 | `static double heldRatio` | The leverage ratio the last hold left, which is what the month's rule is struck on (the month's end reads the hot money's reset). |
| 509 | `static int groundMonths, groundPlots` | The crunch months that began with ground for GROUND_BLOCKS blocks, and the plots bought for it. |
| 619 | `static int tenantMonths` | The months' take-home given so far; whether a qualified order has met the bank's want of capital, in the month and yet. |
| 620 | `static boolean qualifiedThisMonth, qualifiedYet` |  |
| 838 | `static GameFiles crunchFiles` | The played crunch's scratch files, where section 4 saves the city its twin is loaded from (MED2). |
| 1184 | `static boolean stuck` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 87 | 1182 | **type** `public final class CreditCrunchCheck` | A credit crunch and the city's homes (MC1, 2026-11-20): a bank whose leverage ratio binds, standing in its band between its leverage minimum and its target, the landlords' insured mortgages refused at its door for its... |
| 94 | 4 | `static void check(String label, boolean ok)` |  |
| 99 | 10 | `public static void main(String[] args) throws Exception` |  |
| 111 | 68 | `static void theSavedDialRescues() throws Exception` | The saved leverage dial's two bounds: the native exit proves the quote, without copying its algebra. |

### 1. THE DOOR'S CAPITAL TEST, ASKED FIRST - a desk and a bank by hand (lines 180-421)

| line | len | member | says |
|---:|---:|---|---|
| 193 | 10 | `static Bank bankAt(double x, double exposure)` | A bank of one branch whose whole exposure is its cash, funded by deposits from abroad: nothing weighs, so its leverage requirement is the larger, and its leverage ratio stands where its liabilities put it - x of the w... |
| 205 | 3 | `static double shortfallFor(double principal)` | The landlords' shortfall whose mortgage's principal is this (Mortgage.loanFor(), the premium added). |
| 210 | 10 | `static BusinessDebtManager deskUnder(Bank bank)` | The landlords' desk, owing OWED on an insured mortgage, under that bank's rule for the month. |
| 222 | 4 | `static boolean door(BusinessDebtManager desk, double principal)` | The door's answer on a mortgage of this principal, on a building costing plenty more. |
| 227 | 77 | `static void theTestAskedFirst()` |  |
| 306 | 9 | `static Bank failedBank(double cash, double book, double weighted)` | A failed bank whose cash and books are explicit; no failure or recovery flag is forced. |
| 316 | 3 | `static boolean cents(double amount)` |  |
| 321 | 100 | `static void theRescue() throws Exception` | MA2: a resolution must fund its own effect on leverage exposure, with no forced thaw or unbooked cash. |

### 2-3. A PLAYED CITY, ITS BANK HELD IN ITS BAND (lines 422-796)

| line | len | member | says |
|---:|---:|---|---|
| 438 | 3 | **type** `record Month(int month, double unplaced, double seekersUnhoused, double doubled, double households, long ho...` | One crunch month as it ended. |
| 466 | 3 | `static void holdInBand(Bank bank)` | The restore setters: the bank's cash and its deposits from abroad moved, its book as it is, so that its leverage requirement is the larger (BINDS_BY over the risk-based one: the cash and the deposits both come in at n... |
| 471 | 9 | `static void holdInBand(Bank bank, double dueBeforeTheRule)` | ...with what the bank pays out of its cash before the rule is struck held in it too, so that the rule finds it HOLD of its band up. |
| 492 | 13 | `static double holdInBand(Game g)` | The played month's hold: the bank HOLD of its band up as the month's rule reads it, after the profit tax the month's top charges from its cash first (Bank.chargeTax(), in the audit window, before startOfMonthUpdate() ... |
| 517 | 30 | `static void standGround(Game g)` | The city buys the cheapest plots (Game.buyLandBlock(), the player's own purchase, MAX_PLOTS at most a month) until the landlords' zone holds GROUND_BLOCKS blocks. |
| 549 | 5 | `static double seekersUnhoused(FamilyModel fm)` | The seekers' households (FamilyModel.Seeker) past their own ceiling, two to a door up to half the group: no door. |
| 559 | 4 | `static double room(Game g)` | The households the placement could still take against the homes standing. |
| 565 | 50 | `static void cutToTheValve(Game g)` | The landlords' homes retired, larger mixes before single doors, while MARGIN households of room remain. |
| 630 | 5 | `static void fundTheTenants(Game g)` | The order caused: until the landlords have asked for homes the lender's own test passes and the bank has no capital to lend on, every household is given a month's take-home before each crunch month, TENANT_MONTHS time... |
| 637 | 4 | `static void giveTakeHome(Game g)` | Every household given a month's take-home: how fundTheTenants() and section 4's order (MED2) fund the tenants. |
| 642 | 154 | `static void thePlayedCrunch() throws Exception` |  |

### 4. AN ORDER THE OWNERS' ISSUE FALLS SHORT OF - caused at TO (lines 797-1177)

| line | len | member | says |
|---:|---:|---|---|
| 826 | 10 | `static long passesAtTheFloor(Game g, BuildingsTemplate block) throws Exception` | How many of ORDER the lender's own test passes at RATE_FLOOR on a till of TILL blocks, the insured rate put back after (MED2). |
| 846 | 18 | `static long passesOnATwin(Game g, BuildingsTemplate block) throws Exception` | What passesAtTheFloor() reads on a twin of the city (MED2): saved, loaded, its vacant doors retired, its yard emptied and its land refreshed as section 4 does before the order, so the city itself is left as it was. |
| 866 | 13 | `static long retireVacant(Game g)` | Every home the landlords may retire, retired, its ground released: the doors it removed (section 4's replacement demand). |
| 881 | 1 | `static double held(EconomyManager em)` | The till and the dollars abroad of the landlords, what the order's own funds are read from (section 4). |
| 884 | 12 | `static long lenderPasses(Game g, BuildingsTemplate block, double cash) throws Exception` | How many of ORDER the lender's own test passes now, read and not asked: Game.lenderReads(), as consider() reads it, at this cash. |
| 913 | 176 | `static void theShortIssue(Game g) throws Exception` | Since FB15 the played crunch asks for one block at a time while the bank is short, and an order of one has no half to trim to: the door's trim for the capital where the owners' issue fell short (MC1, HN1) would be wat... |
| 1091 | 53 | `static void ownersBuyBankCapital(Game g) throws Exception` | Owners commit one native offering budget to bank shares before the landlords ask; cash, shares and basis all settle. |
| 1146 | 8 | `static double bookOfferPrice(Game g) throws Exception` | The bank's offer price off its book, as Equity.offer() prices a listing with no market price: Equity.priceOf() on the bank's equity, at the world's base rate (Game.capitaliseBank()). |
| 1156 | 12 | `static void strikeTheRule(Game g) throws Exception` | The desks' capital rule struck from the bank as it stands, by the calls Game.startOfMonthUpdate() makes (strikeBankBonds() is its own). |
| 1170 | 3 | `static double door(Game g, BuildingsTemplate t, long n)` | What buildFor() charges for n: the builders' quote and the ground at its zone's price (Game.doorPriceOf() since FB15). |
| 1174 | 3 | `static boolean ground(Game g, BuildingsTemplate t, long n)` |  |

### THE FOUNDING AND THE RHYTHM - the ensemble's foundAndPlay(), as (lines 1178-1268)

| line | len | member | says |
|---:|---:|---|---|
| 1186 | 12 | `static void run(Game g, int months, Runnable after, Runnable before)` |  |
| 1199 | 69 | `static void foundAndPlay(Game g, Runnable after, Runnable before)` |  |

