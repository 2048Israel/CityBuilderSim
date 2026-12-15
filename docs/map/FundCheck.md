# FundCheck.java - 2,469 lines · 47 methods · 4 constants · harnesses

`ham/citybuildersim/FundCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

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

**Uses:** [TreasuryFund](TreasuryFund.md) (150), [Equity](Equity.md) (111), [Game](Game.md) (100), [Bank](Bank.md) (57), [Exchange](Exchange.md) (53), [OrderBook](OrderBook.md) (31), [PriceLevel](PriceLevel.md) (22), [Household](Household.md) (18), [Founding](Founding.md) (17), [ShortSellingCheck](ShortSellingCheck.md) (12), [MoneyAudit](MoneyAudit.md) (11), [HouseholdBalance](HouseholdBalance.md) (11), [FundLedger](FundLedger.md) (9), [GameFiles](GameFiles.md) (6), [PolicyPreview](PolicyPreview.md) (6), [LongTermBond](LongTermBond.md) (5), [CityLand](CityLand.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [CityCalendar](CityCalendar.md) (4), [Sectors](Sectors.md) (4), [LandMarket](LandMarket.md) (4), [CorporateBond](CorporateBond.md) (3), [BondMarket](BondMarket.md) (3), [LandManager](LandManager.md) (3), [TreasuryLine](TreasuryLine.md) (3), [CentralBank](CentralBank.md) (2), [JobType](JobType.md) (2), [FundView](FundView.md) (2), [NationalAccounts](NationalAccounts.md) (2), [WorldEconomy](WorldEconomy.md) (2)... and 6 more

**Used by (1):** [FundLedgerCheck](FundLedgerCheck.md)

## Sections

| line | section |
|---:|---|
| 202 | · the city |
| 279 | 1. automatic |
| 360 | 2. the button, and 3. dilution |
| 484 | 4. the preferred |
| 577 | 4b. what the city holds in its bank |
| 735 | 5. the repayment |
| 926 | 6. the offer |
| 1024 | 7. the dial |
| 1066 | 8. the rule |
| 1235 | 8b. the city's mark (0.7.48, C4) |
| 1301 | 9. the transfer |
| 1344 | 9b. the withdrawal dial (0.7.48, C1) |
| 1665 | 9c. the idle cash (RB1) |
| 1775 | 9d. the idle cash after last month's toRaise (RB1-R) |
| 1861 | 9e. a real run at the default dial (RB1-R) |
| 2081 | 9f. the value after last month's toRaise (RB2) |
| 2143 | 10. the hand |
| 2276 | 11. the save |
| 2333 | 12. Insane |
| 2397 | 13. Insane, never borrowing (0.7.15) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 154 | `FundCheck.FOUNDING_MONTHS` | `72` | The months the fixture town is played before it is saved: a stage of the founding, never a month picked because the town's path passes at it (PK1). |
| 1778 | `FundCheck.BOND_ROOM_MARGIN` | `3` | How many times the bond room before the month 9d lifts the fund's first month's due (all of it short) to, so the room a month on, which may be over it by the month's new bonds, is still under the toRaise. |
| 1869 | `FundCheck.MONTHS_9E` | `240` | How many months 9e plays: 240 is twenty years, 5 seconds; the counts (the cap sale in 230 months, the idle transfer in 90) would allow 120 with margin, and the longer run gives the fixed point more buybacks to be held... |
| 1872 | `FundCheck.PROBE_MONTHS_9E` | `24` | How many months 9e's probe of a copy plays to see which company buys its own shares back (the one the fund is then placed in). |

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
| 111 | 2359 | **type** `public class FundCheck` | Proves the city's fund, the bank's rescue for its shares, the preferred a standing bank asks for, and the Insane founding (0.7.14). |
| 117 | 4 | `static void check(String label, boolean ok)` |  |
| 122 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 132 | 4 | `static void quietly(Runnable r)` |  |
| 137 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 145 | 5 | `static boolean play(Game g)` | One month, pressed, and whether its audit closed: the playtest's own test (LongPlaytest.audit()). |
| 160 | 6 | `static Game copy()` | A copy of the fixture city, loaded from its save: every scenario starts from the same city. |
| 168 | 3 | `static void takeEquityTo(Bank bank, double equity)` | Takes the bank to `equity` by losing money between two presses - a loss nobody is paid for, which the next strike does not see. |
| 189 | 8 | `static void takeEquityToOwn(Bank bank, java.util.function.ToDoubleFunction<Bank> level)` | ...TO A LEVEL OF ITS OWN MEASURE, AS THE MOVE LEAVES IT - RE-CAUSED (0.7.19). |
| 198 | 80 | `public static void main(String[] args)` |  |

### 1. automatic (lines 279-359)

| line | len | member | says |
|---:|---:|---|---|
| 281 | 71 | `static void resolvedAutomatically()` |  |
| 353 | 6 | `static boolean journalHas(Game g, String label, double amount)` |  |

### 2. the button, and 3. dilution (lines 360-483)

| line | len | member | says |
|---:|---:|---|---|
| 362 | 121 | `static void resolvedOnTheButton()` |  |

### 4. the preferred (lines 484-576)

| line | len | member | says |
|---:|---:|---|---|
| 486 | 90 | `static void thePreferred()` |  |

### 4b. what the city holds in its bank (lines 577-734)

| line | len | member | says |
|---:|---:|---|---|
| 580 | 5 | `static void quoteAt(Exchange x, double price)` | The bank's quote put at `price` between two presses: its book emptied, its last trade and its fair value there, so the quote and the city's mark are both `price` (FWR1). |
| 587 | 6 | `static Game load(int slot)` | A loaded copy of a scratch slot, as the city is loaded (copy()). |
| 604 | 130 | `static void theHoldingsInTheBank()` | 4b. |

### 5. the repayment (lines 735-925)

| line | len | member | says |
|---:|---:|---|---|
| 745 | 7 | `static void handSavingsToTake(Game g, double amount)` | HOUSEHOLDS THAT WOULD TAKE THE WHOLE OFFERING THEMSELVES (FS13, 2026-11-20; PK1). |
| 759 | 166 | `static void theRepayment()` | THE PREFERRED REPAID AT ITS THIRD ANNIVERSARY (Jerus: "Sell new shares to repay"): whole, at par with its unpaid dividends, from the bank's capital over its target and then an offering of new common to the public; the... |

### 6. the offer (lines 926-1023)

| line | len | member | says |
|---:|---:|---|---|
| 929 | 3 | `static void takeToHalfItsMinimumPlus(Bank bank, double lower)` | The bank taken to half its own minimum, as the move leaves it, and `lower` more. |
| 938 | 14 | `static double startThatLeavesUnder(Game g, double lower)` | The `lower`, from the guess given, that a month leaves the bank standing and under its minimum (FS13, 2026-11-20): tried on reloads of `g` saved as it stands, each one taken to half its minimum plus the guess and play... |
| 953 | 70 | `static void theOffer()` |  |

### 7. the dial (lines 1024-1065)

| line | len | member | says |
|---:|---:|---|---|
| 1026 | 39 | `static void theDial()` |  |

### 8. the rule (lines 1066-1234)

| line | len | member | says |
|---:|---:|---|---|
| 1075 | 9 | `static void emptyTheDesk(Game g)` | THE DESK HOLDS NOTHING, CAUSED (FS13, 2026-11-20; PK1). |
| 1090 | 15 | `static boolean handTheHouseholds(Game g, int c, double share)` | THE HOUSEHOLDS HOLD AT LEAST `share` OF A COMPANY, CAUSED (FS13, 2026-11-20; PK1): what they lack is taken from the desk's inventory and then from the world's, as holdings handed over whole - the cells' count a househ... |
| 1106 | 128 | `static void theRule()` |  |

### 8b. the city's mark (0.7.48, C4) (lines 1235-1300)

| line | len | member | says |
|---:|---:|---|---|
| 1237 | 63 | `static void theStaleMark()` |  |

### 9. the transfer (lines 1301-1343)

| line | len | member | says |
|---:|---:|---|---|
| 1308 | 5 | `static double placeablePayIn(Game g, double wanted)` | A pay-in the rule can place (RB1): `wanted` when the fund's cash with it is within the room its share bids and its bond bids have left (Exchange.fundShareRoom() and BondMarket.fundBondRoom(): none of the cash is idle,... |
| 1314 | 29 | `static void theTransfer()` |  |

### 9b. the withdrawal dial (0.7.48, C1) (lines 1344-1664)

| line | len | member | says |
|---:|---:|---|---|
| 1356 | 18 | `static boolean giveTheDeskRoom(Game g, int[] companies)` | THE DESK'S ROOM TO BUY EVERY SHARE OF A COMPANY THAT IS NOT ITS OWN, CAUSED (FS13, 2026-11-20; PK1). |
| 1383 | 33 | `static int[] holdTwoAndARescueBook(Game g)` | A FUND HOLDING TWO COMPANIES ON ITS MARKET BOOK AND A RESCUE BOOK SIX TIMES THAT, WITH NO CASH: each company's households hand it 5% of the company (a fixture of a holding, not a trade, as section 8's band) and the ba... |
| 1418 | 7 | `static void withdrawalRoom(Game g, int[] companies, String when)` | Print the native gates, so a missing bid cannot be mistaken for a cash shortage. |
| 1427 | 3 | `static double splitUnit(Game g, int c)` | The factor the step's split or consolidation left on a company's count of shares (Exchange.getSplit()), 1 when it had none: what a count read before the step is multiplied by to be read after it. |
| 1432 | 3 | `static double soldOrAsked(Game g, int c, double before)` | What the rule has on a company's book or sold off it since `before` shares: the step's sale, filled or resting. |
| 1444 | 61 | `static void whatItEarns()` | WHAT IT EARNS (UX22, docs/queue/UX22.md, "Two model changes"): the fund's second withdrawal rule pays the treasury the month's dividends and coupons, so it never draws down. |
| 1506 | 158 | `static void theWithdrawal()` |  |

### 9c. the idle cash (RB1) (lines 1665-1774)

| line | len | member | says |
|---:|---:|---|---|
| 1673 | 101 | `static void theIdleCash()` | THE CASH PAST THE ROOM ITS CAPS LEAVE (RB1). |

### 9d. the idle cash after last month's toRaise (RB1-R) (lines 1775-1860)

| line | len | member | says |
|---:|---:|---|---|
| 1787 | 73 | `static void theIdleCashAfterToRaise()` | THE CASH THE TOP OF THE MONTH PAYS LAST MONTH'S toRaise FROM IS NOT IDLE (RB1-R). |

### 9e. a real run at the default dial (RB1-R) (lines 1861-2080)

| line | len | member | says |
|---:|---:|---|---|
| 1875 | 6 | `static double unencumberedShares(HouseholdBalance balance, int company)` | Actual free units: a cell's per-household shares less its tagged subset, times its positive count. |
| 1883 | 25 | `static boolean causeFreeSecuredDonor(Game g, int company, double take)` | A paired opening secured claim, leaving enough genuinely free units for the measured gift. |
| 1909 | 6 | `static boolean sameBits(double[] before, double[] after)` |  |
| 1928 | 152 | `static void theRealRun()` | A REAL RUN AT THE DEFAULT DIAL: THE CAP SALE AND THE IDLE TRANSFER FIRE, AND NO HOLDING PASSES THE FIXED POINT (RB1-R). |

### 9f. the value after last month's toRaise (RB2) (lines 2081-2142)

| line | len | member | says |
|---:|---:|---|---|
| 2083 | 59 | `static void theValueAfterToRaise()` |  |

### 10. the hand (lines 2143-2275)

| line | len | member | says |
|---:|---:|---|---|
| 2146 | 21 | `static Game handCity(String label)` | A fixed issuer with opening capital, listed natively before the hand's interval (FS13H). |
| 2168 | 107 | `static void theHand()` |  |

### 11. the save (lines 2276-2332)

| line | len | member | says |
|---:|---:|---|---|
| 2278 | 54 | `static void theSave()` |  |

### 12. Insane (lines 2333-2396)

| line | len | member | says |
|---:|---:|---|---|
| 2335 | 61 | `static void insane()` |  |

### 13. Insane, never borrowing (0.7.15) (lines 2397-2469)

| line | len | member | says |
|---:|---:|---|---|
| 2407 | 62 | `static void insaneOnAdvances()` | Jerus, asked whether play should work before the city borrows: "Play works from day one. |

