# FundCheck.java - 2,308 lines · 44 methods · 4 constants · harnesses

`ham/citybuildersim/FundCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Proves the city's fund, the bank's rescue for its shares, the preferred a standing bank asks for, and the Insane founding (0.7.14). Not part of the game.
> 
> WHY THIS EXISTS. Until 0.7.14 the city rescued its bank with a gift - capital
> for no shares, the owners keeping theirs, the hole "absorbed from outside"
> by creditors who were the central bank's window - and could buy nothing of
> its own city's companies. Jerus: "City takes the shares", "Treasury setting,
> auto", "Preferred shares", "Rule plus your hand", "New issues only",
> "Central bank advances it", a dial "default 0, max 300%" of "the year's
> surplus", "Home only", and an Insane start: "0 cash, 0 vault, and a 20y bond
> 3% for the initial land cost". Each is a rule with a source, and each is a
> fixture here that causes the condition rather than waiting for a run to.
> 
> What it has to prove, a section each:
> 
>   1. A failed bank, automatic: resolved the month it fails - every share
>      the city's, taken from the households, the world and the fund's own
>      market book; the city paid the hole and the capital to reopen, from
>      its cash first and the rest advanced by the central bank past its
>      ceiling; the bank open again the same month; nothing from outside the
>      city, the world's loss a valuation; the audit closes. Twelve banks
>      frozen on holes in the trillions are each resolved once, and open.
>   2. On the button: frozen, carrying its hole, until pressed - then the same.
>   3. Dilution: the bank's new shares go to others, the city's stake falls,
>      and the fund never takes a new issue (the book passes it over).
>   4. The preferred, TARP's terms: sized within 1-3% of risk-weighted
>      assets, 3% and the rest left to its own share issues when that does
>      not reach its target; 5%, then 9% from the fifth anniversary; arrears
>      block the common dividend, and nothing is paid under the target; no
>      buybacks and no rise in the common dividend a share for three years;
>      warrants struck at last month's price, exercised at expiry if still
>      out and in the money; cancelled at a failure.
>   5. Repaid at its third anniversary (Jerus: "Sell new shares to repay"):
>      whole, at par with its unpaid dividends, from the bank's capital over
>      its target and then an offering of new common to the public - none
>      to the city, whose stake falls by exactly the dilution; under its
>      target it is repaid all the same and its equity ends where it was;
>      the warrants bought back at their Black-Scholes value after the last
>      block; the equity's parts move by exactly those causes; an offering
>      half taken up pays half and the rest the next month; through a save;
>      a failed bank repays nothing.
>   6. The offer: raised at the month's end, in the inbox; declined, asked
>      again a quarter later; a pending offer survives a save.
>   7. The dial: 0, 100% and 300% of a year's surplus; the one-month floor; a
>      deficit year saves nothing; the surplus used once with the rollover,
>      the dial's share first.
>   8. The rule: 70/30, the 10% limit, the rebalancing band, cash that
>      cannot be placed waits, and a holding over 10% is asked down to the
>      limit and no further; since 0.7.48 (C3) its bid stands at the desk's
>      ask.
>  8b. The city's mark (0.7.48, C4): a holding whose quote is a last trade
>      older than Exchange.STALE_MARK_MONTHS is marked at fair value; one
>      whose book has a bid and an ask resting is marked at that quote
>      however old the last trade (EM2); trading reads the quote.
>   9. The transfer at the default withdrawal, Norway's 3% a year, from cash
>      only.
>  9b. The withdrawal dial (0.7.48, C1; Jerus: "even 0 or 10% a month"): at
>      the default it is the transfer to the bit; whole steps from nothing
>      to MAX_WITHDRAWAL_STEPS; at nothing it pays and sells nothing; over
>      the default what the cash cannot cover is sold from the market book
>      at the step, pro rata - since 0.7.102 asked at the desk's bid (A21),
> ... (41 more lines in the source)

**Uses:** [TreasuryFund](TreasuryFund.md) (150), [Game](Game.md) (95), [Equity](Equity.md) (90), [Bank](Bank.md) (48), [Exchange](Exchange.md) (48), [OrderBook](OrderBook.md) (31), [PriceLevel](PriceLevel.md) (22), [Household](Household.md) (18), [Founding](Founding.md) (17), [ShortSellingCheck](ShortSellingCheck.md) (11), [HouseholdBalance](HouseholdBalance.md) (11), [FundLedger](FundLedger.md) (9), [MoneyAudit](MoneyAudit.md) (8), [GameFiles](GameFiles.md) (6), [PolicyPreview](PolicyPreview.md) (6), [LongTermBond](LongTermBond.md) (5), [CityLand](CityLand.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [CityCalendar](CityCalendar.md) (4), [Sectors](Sectors.md) (4), [LandMarket](LandMarket.md) (4), [CorporateBond](CorporateBond.md) (3), [BondMarket](BondMarket.md) (3), [LandManager](LandManager.md) (3), [TreasuryLine](TreasuryLine.md) (3), [CentralBank](CentralBank.md) (2), [JobType](JobType.md) (2), [FundView](FundView.md) (2), [NationalAccounts](NationalAccounts.md) (2), [WorldEconomy](WorldEconomy.md) (2)... and 6 more

**Used by (1):** [FundLedgerCheck](FundLedgerCheck.md)

## Sections

| line | section |
|---:|---|
| 202 | · the city |
| 278 | 1. automatic |
| 359 | 2. the button, and 3. dilution |
| 483 | 4. the preferred |
| 576 | 5. the repayment |
| 765 | 6. the offer |
| 863 | 7. the dial |
| 905 | 8. the rule |
| 1074 | 8b. the city's mark (0.7.48, C4) |
| 1140 | 9. the transfer |
| 1183 | 9b. the withdrawal dial (0.7.48, C1) |
| 1504 | 9c. the idle cash (RB1) |
| 1614 | 9d. the idle cash after last month's toRaise (RB1-R) |
| 1700 | 9e. a real run at the default dial (RB1-R) |
| 1920 | 9f. the value after last month's toRaise (RB2) |
| 1982 | 10. the hand |
| 2115 | 11. the save |
| 2172 | 12. Insane |
| 2236 | 13. Insane, never borrowing (0.7.15) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 154 | `FundCheck.FOUNDING_MONTHS` | `72` | The months the fixture town is played before it is saved: a stage of the founding, never a month picked because the town's path passes at it (PK1). |
| 1617 | `FundCheck.BOND_ROOM_MARGIN` | `3` | How many times the bond room before the month 9d lifts the fund's first month's due (all of it short) to, so the room a month on, which may be over it by the month's new bonds, is still under the toRaise. |
| 1708 | `FundCheck.MONTHS_9E` | `240` | How many months 9e plays: 240 is twenty years, 5 seconds; the counts (the cap sale in 230 months, the idle transfer in 90) would allow 120 with margin, and the longer run gives the fixed point more buybacks to be held... |
| 1711 | `FundCheck.PROBE_MONTHS_9E` | `24` | How many months 9e's probe of a copy plays to see which company buys its own shares back (the one the fund is then placed in). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 113 | `static int fails` |  |
| 114 | `static PrintStream out` |  |
| 115 | `static PrintStream quiet` |  |
| 151 | `static GameFiles files` |  |
| 157 | `static Game.BuildResult bankBuilt` | What the founding's order for the bank answered: the fixture fails if it was not a built bank. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 111 | 2198 | **type** `public class FundCheck` | Proves the city's fund, the bank's rescue for its shares, the preferred a standing bank asks for, and the Insane founding (0.7.14). |
| 117 | 4 | `static void check(String label, boolean ok)` |  |
| 122 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 132 | 4 | `static void quietly(Runnable r)` |  |
| 137 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 145 | 5 | `static boolean play(Game g)` | One month, pressed, and whether its audit closed: the playtest's own test (LongPlaytest.audit()). |
| 160 | 6 | `static Game copy()` | A copy of the fixture city, loaded from its save: every scenario starts from the same city. |
| 168 | 3 | `static void takeEquityTo(Bank bank, double equity)` | Takes the bank to `equity` by losing money between two presses - a loss nobody is paid for, which the next strike does not see. |
| 189 | 8 | `static void takeEquityToOwn(Bank bank, java.util.function.ToDoubleFunction<Bank> level)` | ...TO A LEVEL OF ITS OWN MEASURE, AS THE MOVE LEAVES IT - RE-CAUSED (0.7.19). |
| 198 | 79 | `public static void main(String[] args)` |  |

### 1. automatic (lines 278-358)

| line | len | member | says |
|---:|---:|---|---|
| 280 | 71 | `static void resolvedAutomatically()` |  |
| 352 | 6 | `static boolean journalHas(Game g, String label, double amount)` |  |

### 2. the button, and 3. dilution (lines 359-482)

| line | len | member | says |
|---:|---:|---|---|
| 361 | 121 | `static void resolvedOnTheButton()` |  |

### 4. the preferred (lines 483-575)

| line | len | member | says |
|---:|---:|---|---|
| 485 | 90 | `static void thePreferred()` |  |

### 5. the repayment (lines 576-764)

| line | len | member | says |
|---:|---:|---|---|
| 586 | 7 | `static void handSavingsToTake(Game g, double amount)` | HOUSEHOLDS THAT WOULD TAKE THE WHOLE OFFERING THEMSELVES (FS13, 2026-11-20; PK1). |
| 600 | 164 | `static void theRepayment()` | THE PREFERRED REPAID AT ITS THIRD ANNIVERSARY (Jerus: "Sell new shares to repay"): whole, at par with its unpaid dividends, from the bank's capital over its target and then an offering of new common to the public; the... |

### 6. the offer (lines 765-862)

| line | len | member | says |
|---:|---:|---|---|
| 768 | 3 | `static void takeToHalfItsMinimumPlus(Bank bank, double lower)` | The bank taken to half its own minimum, as the move leaves it, and `lower` more. |
| 777 | 14 | `static double startThatLeavesUnder(Game g, double lower)` | The `lower`, from the guess given, that a month leaves the bank standing and under its minimum (FS13, 2026-11-20): tried on reloads of `g` saved as it stands, each one taken to half its minimum plus the guess and play... |
| 792 | 70 | `static void theOffer()` |  |

### 7. the dial (lines 863-904)

| line | len | member | says |
|---:|---:|---|---|
| 865 | 39 | `static void theDial()` |  |

### 8. the rule (lines 905-1073)

| line | len | member | says |
|---:|---:|---|---|
| 914 | 9 | `static void emptyTheDesk(Game g)` | THE DESK HOLDS NOTHING, CAUSED (FS13, 2026-11-20; PK1). |
| 929 | 15 | `static boolean handTheHouseholds(Game g, int c, double share)` | THE HOUSEHOLDS HOLD AT LEAST `share` OF A COMPANY, CAUSED (FS13, 2026-11-20; PK1): what they lack is taken from the desk's inventory and then from the world's, as holdings handed over whole - the cells' count a househ... |
| 945 | 128 | `static void theRule()` |  |

### 8b. the city's mark (0.7.48, C4) (lines 1074-1139)

| line | len | member | says |
|---:|---:|---|---|
| 1076 | 63 | `static void theStaleMark()` |  |

### 9. the transfer (lines 1140-1182)

| line | len | member | says |
|---:|---:|---|---|
| 1147 | 5 | `static double placeablePayIn(Game g, double wanted)` | A pay-in the rule can place (RB1): `wanted` when the fund's cash with it is within the room its share bids and its bond bids have left (Exchange.fundShareRoom() and BondMarket.fundBondRoom(): none of the cash is idle,... |
| 1153 | 29 | `static void theTransfer()` |  |

### 9b. the withdrawal dial (0.7.48, C1) (lines 1183-1503)

| line | len | member | says |
|---:|---:|---|---|
| 1195 | 18 | `static boolean giveTheDeskRoom(Game g, int[] companies)` | THE DESK'S ROOM TO BUY EVERY SHARE OF A COMPANY THAT IS NOT ITS OWN, CAUSED (FS13, 2026-11-20; PK1). |
| 1222 | 33 | `static int[] holdTwoAndARescueBook(Game g)` | A FUND HOLDING TWO COMPANIES ON ITS MARKET BOOK AND A RESCUE BOOK SIX TIMES THAT, WITH NO CASH: each company's households hand it 5% of the company (a fixture of a holding, not a trade, as section 8's band) and the ba... |
| 1257 | 7 | `static void withdrawalRoom(Game g, int[] companies, String when)` | Print the native gates, so a missing bid cannot be mistaken for a cash shortage. |
| 1266 | 3 | `static double splitUnit(Game g, int c)` | The factor the step's split or consolidation left on a company's count of shares (Exchange.getSplit()), 1 when it had none: what a count read before the step is multiplied by to be read after it. |
| 1271 | 3 | `static double soldOrAsked(Game g, int c, double before)` | What the rule has on a company's book or sold off it since `before` shares: the step's sale, filled or resting. |
| 1283 | 61 | `static void whatItEarns()` | WHAT IT EARNS (UX22, docs/queue/UX22.md, "Two model changes"): the fund's second withdrawal rule pays the treasury the month's dividends and coupons, so it never draws down. |
| 1345 | 158 | `static void theWithdrawal()` |  |

### 9c. the idle cash (RB1) (lines 1504-1613)

| line | len | member | says |
|---:|---:|---|---|
| 1512 | 101 | `static void theIdleCash()` | THE CASH PAST THE ROOM ITS CAPS LEAVE (RB1). |

### 9d. the idle cash after last month's toRaise (RB1-R) (lines 1614-1699)

| line | len | member | says |
|---:|---:|---|---|
| 1626 | 73 | `static void theIdleCashAfterToRaise()` | THE CASH THE TOP OF THE MONTH PAYS LAST MONTH'S toRaise FROM IS NOT IDLE (RB1-R). |

### 9e. a real run at the default dial (RB1-R) (lines 1700-1919)

| line | len | member | says |
|---:|---:|---|---|
| 1714 | 6 | `static double unencumberedShares(HouseholdBalance balance, int company)` | Actual free units: a cell's per-household shares less its tagged subset, times its positive count. |
| 1722 | 25 | `static boolean causeFreeSecuredDonor(Game g, int company, double take)` | A paired opening secured claim, leaving enough genuinely free units for the measured gift. |
| 1748 | 6 | `static boolean sameBits(double[] before, double[] after)` |  |
| 1767 | 152 | `static void theRealRun()` | A REAL RUN AT THE DEFAULT DIAL: THE CAP SALE AND THE IDLE TRANSFER FIRE, AND NO HOLDING PASSES THE FIXED POINT (RB1-R). |

### 9f. the value after last month's toRaise (RB2) (lines 1920-1981)

| line | len | member | says |
|---:|---:|---|---|
| 1922 | 59 | `static void theValueAfterToRaise()` |  |

### 10. the hand (lines 1982-2114)

| line | len | member | says |
|---:|---:|---|---|
| 1985 | 21 | `static Game handCity(String label)` | A fixed issuer with opening capital, listed natively before the hand's interval (FS13H). |
| 2007 | 107 | `static void theHand()` |  |

### 11. the save (lines 2115-2171)

| line | len | member | says |
|---:|---:|---|---|
| 2117 | 54 | `static void theSave()` |  |

### 12. Insane (lines 2172-2235)

| line | len | member | says |
|---:|---:|---|---|
| 2174 | 61 | `static void insane()` |  |

### 13. Insane, never borrowing (0.7.15) (lines 2236-2308)

| line | len | member | says |
|---:|---:|---|---|
| 2246 | 62 | `static void insaneOnAdvances()` | Jerus, asked whether play should work before the city borrows: "Play works from day one. |

