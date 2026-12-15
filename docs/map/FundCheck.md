# FundCheck.java - 3,021 lines · 61 methods · 5 constants · harnesses

`ham/citybuildersim/FundCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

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

**Uses:** [TreasuryFund](TreasuryFund.md) (163), [Equity](Equity.md) (148), [Game](Game.md) (122), [Bank](Bank.md) (88), [Exchange](Exchange.md) (60), [OrderBook](OrderBook.md) (34), [GovernmentView](GovernmentView.md) (27), [PriceLevel](PriceLevel.md) (22), [Notice](Notice.md) (21), [Household](Household.md) (18), [Founding](Founding.md) (17), [MoneyAudit](MoneyAudit.md) (15), [Inbox](Inbox.md) (15), [Alerts](Alerts.md) (13), [ShortSellingCheck](ShortSellingCheck.md) (12), [HouseholdBalance](HouseholdBalance.md) (11), [Formats](Formats.md) (10), [FundLedger](FundLedger.md) (9), [CityCalendar](CityCalendar.md) (8), [LongTermBond](LongTermBond.md) (7), [GameFiles](GameFiles.md) (6), [PolicyPreview](PolicyPreview.md) (6), [CityLand](CityLand.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [Sectors](Sectors.md) (4), [LandMarket](LandMarket.md) (4), [CorporateBond](CorporateBond.md) (3), [BondMarket](BondMarket.md) (3), [LandManager](LandManager.md) (3), [TreasuryLine](TreasuryLine.md) (3)... and 12 more

**Used by (1):** [FundLedgerCheck](FundLedgerCheck.md)

## Sections

| line | section |
|---:|---|
| 202 | · the city |
| 279 | 1. automatic |
| 360 | 2. the button, and 3. dilution |
| 484 | 4. the preferred |
| 631 | 4b. what the city holds in its bank |
| 1255 | 5. the repayment |
| 1478 | 6. the offer |
| 1576 | 7. the dial |
| 1618 | 8. the rule |
| 1787 | 8b. the city's mark (0.7.48, C4) |
| 1853 | 9. the transfer |
| 1896 | 9b. the withdrawal dial (0.7.48, C1) |
| 2217 | 9c. the idle cash (RB1) |
| 2327 | 9d. the idle cash after last month's toRaise (RB1-R) |
| 2413 | 9e. a real run at the default dial (RB1-R) |
| 2633 | 9f. the value after last month's toRaise (RB2) |
| 2695 | 10. the hand |
| 2828 | 11. the save |
| 2885 | 12. Insane |
| 2949 | 13. Insane, never borrowing (0.7.15) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 154 | `FundCheck.FOUNDING_MONTHS` | `72` | The months the fixture town is played before it is saved: a stage of the founding, never a month picked because the town's path passes at it (PK1). |
| 1215 | `FundCheck.MAIN_YEARS` | `194329910.9` | The government's wealth in years of its revenue as main's undiluted warrants made it in his city (REV-FWR1). |
| 2330 | `FundCheck.BOND_ROOM_MARGIN` | `3` | How many times the bond room before the month 9d lifts the fund's first month's due (all of it short) to, so the room a month on, which may be over it by the month's new bonds, is still under the toRaise. |
| 2421 | `FundCheck.MONTHS_9E` | `240` | How many months 9e plays: 240 is twenty years, 5 seconds; the counts (the cap sale in 230 months, the idle transfer in 90) would allow 120 with margin, and the longer run gives the fixed point more buybacks to be held... |
| 2424 | `FundCheck.PROBE_MONTHS_9E` | `24` | How many months 9e's probe of a copy plays to see which company buys its own shares back (the one the fund is then placed in). |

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
| 111 | 2911 | **type** `public class FundCheck` | Proves the city's fund, the bank's rescue for its shares, the preferred a standing bank asks for, and the Insane founding (0.7.14). |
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

### 4. the preferred (lines 484-630)

| line | len | member | says |
|---:|---:|---|---|
| 486 | 117 | `static void thePreferred()` |  |
| 609 | 12 | `static double[] twoBlocks(int apart)` | The review's bank (100 shares, a share at 2) with two blocks of 10 warrants at a strike of 1, the second written `apart` months after the first, exercised at the first's expiry: {the shares the city nets, the first bl... |
| 626 | 4 | `static double cashExercise(double n, double price, double m, double strike)` | A cash exercise worked in its steps: the holder pays `m` x the strike for `m` new shares, the bank of `n` shares at `price` is then worth n price + m strike across n + m shares, and it buys back what it was paid at th... |

### 4b. what the city holds in its bank (lines 631-1254)

| line | len | member | says |
|---:|---:|---|---|
| 634 | 5 | `static void quoteAt(Exchange x, double price)` | The bank's quote put at `price` between two presses: its book emptied, its last trade and its fair value there, so the quote and the city's mark are both `price` (FWR1). |
| 641 | 6 | `static Game load(int slot)` | A loaded copy of a scratch slot, as the city is loaded (copy()). |
| 652 | 5 | `static double warrantsByHand(Game g, double price)` | The city's warrants on its bank worked out here, apart from Bank's code (REV-FWR1 8): every block still out a Black-Scholes call on the share at `price`, no dearer than the share, and Hull's dilution over the shares t... |
| 659 | 10 | `static double callsByHand(Game g, double price)` | ...the calls alone, undiluted: what main's code marked the warrants at before FWR1. |
| 671 | 4 | `static double fundByHand(Game g)` | What the fund holds, its warrants worked here (warrantsByHand()) and the rest at the city's marks: the value its transfer is struck on. |
| 681 | 4 | `static double mostOwed(Game g)` | The line an older save's pending transfer is reduced to at its load, worked here from the dials (REV-FWR1 delta 3 1, 2): the larger of the dial's top step and IDLE_TRANSFER_SHARE, of the fund at the city's marks (fund... |
| 687 | 5 | `static double dueByHand(Game g, double value)` | A month's transfer at the fund's dial on a fund of `value`, worked here from the dials: the dial's share of what is invested and the larger of the dial and IDLE_TRANSFER_SHARE of the idle cash. |
| 700 | 13 | `static void hisTest(Game g, String event, java.util.List<String> broken)` | HIS TEST AT ONE EVENT (Jerus, 2026-12-14; REV-FWR1 8): on the register as it stands, everything the city holds in its bank, its shares at the city's mark, its preferred at par and its warrants at the fund's mark, is w... |
| 726 | 484 | `static void theHoldingsInTheBank()` | 4b. |
| 1212 | 1 | `static double fair4b()` | The most of the other owners' shares the warrants could ever take: M / (N + M) at M = WARRANT_MAX_SHARE x N. |
| 1221 | 16 | `static void mainLetters(Game g, String promise)` | Main's letters on main's figures, as an older save carries them (REV-FWR1 delta 4 2): the bank's offer promising `promise`, the wealth letter at MAIN_YEARS, idle cash, and the WEALTH alert's month taken at that figure. |
| 1239 | 8 | `static double wealthTrendLast(Game g)` | The WEALTH alert's figure for its newest month, as the card's line keeps it: not a number with none. |
| 1249 | 5 | `static Notice standingWealth(Game g)` | The government's standing wealth letter (Inbox's), or null. |

### 5. the repayment (lines 1255-1477)

| line | len | member | says |
|---:|---:|---|---|
| 1261 | 12 | `static Game repaymentFixture(double par, boolean cityFifth, double ofTarget)` | Section 5's city with the par issued at its third anniversary: the city given a fifth of the common after it when `cityFifth`, and the bank's equity taken to `ofTarget` of its target. |
| 1278 | 6 | `static double sharesAfterOffering(Game twin, double amount, double savings)` | The bank's shares in issue after `twin` offers `amount` of new common alone at the city's mark, as the repayment's offerings sell (REV-FWR1 delta 3 5), its households handed savings to take `savings`. |
| 1293 | 7 | `static void handSavingsToTake(Game g, double amount)` | HOUSEHOLDS THAT WOULD TAKE THE WHOLE OFFERING THEMSELVES (FS13, 2026-11-20; PK1). |
| 1307 | 170 | `static void theRepayment()` | THE PREFERRED REPAID AT ITS THIRD ANNIVERSARY (Jerus: "Sell new shares to repay"): whole, at par with its unpaid dividends, from the bank's capital over its target and then an offering of new common to the public; the... |

### 6. the offer (lines 1478-1575)

| line | len | member | says |
|---:|---:|---|---|
| 1481 | 3 | `static void takeToHalfItsMinimumPlus(Bank bank, double lower)` | The bank taken to half its own minimum, as the move leaves it, and `lower` more. |
| 1490 | 14 | `static double startThatLeavesUnder(Game g, double lower)` | The `lower`, from the guess given, that a month leaves the bank standing and under its minimum (FS13, 2026-11-20): tried on reloads of `g` saved as it stands, each one taken to half its minimum plus the guess and play... |
| 1505 | 70 | `static void theOffer()` |  |

### 7. the dial (lines 1576-1617)

| line | len | member | says |
|---:|---:|---|---|
| 1578 | 39 | `static void theDial()` |  |

### 8. the rule (lines 1618-1786)

| line | len | member | says |
|---:|---:|---|---|
| 1627 | 9 | `static void emptyTheDesk(Game g)` | THE DESK HOLDS NOTHING, CAUSED (FS13, 2026-11-20; PK1). |
| 1642 | 15 | `static boolean handTheHouseholds(Game g, int c, double share)` | THE HOUSEHOLDS HOLD AT LEAST `share` OF A COMPANY, CAUSED (FS13, 2026-11-20; PK1): what they lack is taken from the desk's inventory and then from the world's, as holdings handed over whole - the cells' count a househ... |
| 1658 | 128 | `static void theRule()` |  |

### 8b. the city's mark (0.7.48, C4) (lines 1787-1852)

| line | len | member | says |
|---:|---:|---|---|
| 1789 | 63 | `static void theStaleMark()` |  |

### 9. the transfer (lines 1853-1895)

| line | len | member | says |
|---:|---:|---|---|
| 1860 | 5 | `static double placeablePayIn(Game g, double wanted)` | A pay-in the rule can place (RB1): `wanted` when the fund's cash with it is within the room its share bids and its bond bids have left (Exchange.fundShareRoom() and BondMarket.fundBondRoom(): none of the cash is idle,... |
| 1866 | 29 | `static void theTransfer()` |  |

### 9b. the withdrawal dial (0.7.48, C1) (lines 1896-2216)

| line | len | member | says |
|---:|---:|---|---|
| 1908 | 18 | `static boolean giveTheDeskRoom(Game g, int[] companies)` | THE DESK'S ROOM TO BUY EVERY SHARE OF A COMPANY THAT IS NOT ITS OWN, CAUSED (FS13, 2026-11-20; PK1). |
| 1935 | 33 | `static int[] holdTwoAndARescueBook(Game g)` | A FUND HOLDING TWO COMPANIES ON ITS MARKET BOOK AND A RESCUE BOOK SIX TIMES THAT, WITH NO CASH: each company's households hand it 5% of the company (a fixture of a holding, not a trade, as section 8's band) and the ba... |
| 1970 | 7 | `static void withdrawalRoom(Game g, int[] companies, String when)` | Print the native gates, so a missing bid cannot be mistaken for a cash shortage. |
| 1979 | 3 | `static double splitUnit(Game g, int c)` | The factor the step's split or consolidation left on a company's count of shares (Exchange.getSplit()), 1 when it had none: what a count read before the step is multiplied by to be read after it. |
| 1984 | 3 | `static double soldOrAsked(Game g, int c, double before)` | What the rule has on a company's book or sold off it since `before` shares: the step's sale, filled or resting. |
| 1996 | 61 | `static void whatItEarns()` | WHAT IT EARNS (UX22, docs/queue/UX22.md, "Two model changes"): the fund's second withdrawal rule pays the treasury the month's dividends and coupons, so it never draws down. |
| 2058 | 158 | `static void theWithdrawal()` |  |

### 9c. the idle cash (RB1) (lines 2217-2326)

| line | len | member | says |
|---:|---:|---|---|
| 2225 | 101 | `static void theIdleCash()` | THE CASH PAST THE ROOM ITS CAPS LEAVE (RB1). |

### 9d. the idle cash after last month's toRaise (RB1-R) (lines 2327-2412)

| line | len | member | says |
|---:|---:|---|---|
| 2339 | 73 | `static void theIdleCashAfterToRaise()` | THE CASH THE TOP OF THE MONTH PAYS LAST MONTH'S toRaise FROM IS NOT IDLE (RB1-R). |

### 9e. a real run at the default dial (RB1-R) (lines 2413-2632)

| line | len | member | says |
|---:|---:|---|---|
| 2427 | 6 | `static double unencumberedShares(HouseholdBalance balance, int company)` | Actual free units: a cell's per-household shares less its tagged subset, times its positive count. |
| 2435 | 25 | `static boolean causeFreeSecuredDonor(Game g, int company, double take)` | A paired opening secured claim, leaving enough genuinely free units for the measured gift. |
| 2461 | 6 | `static boolean sameBits(double[] before, double[] after)` |  |
| 2480 | 152 | `static void theRealRun()` | A REAL RUN AT THE DEFAULT DIAL: THE CAP SALE AND THE IDLE TRANSFER FIRE, AND NO HOLDING PASSES THE FIXED POINT (RB1-R). |

### 9f. the value after last month's toRaise (RB2) (lines 2633-2694)

| line | len | member | says |
|---:|---:|---|---|
| 2635 | 59 | `static void theValueAfterToRaise()` |  |

### 10. the hand (lines 2695-2827)

| line | len | member | says |
|---:|---:|---|---|
| 2698 | 21 | `static Game handCity(String label)` | A fixed issuer with opening capital, listed natively before the hand's interval (FS13H). |
| 2720 | 107 | `static void theHand()` |  |

### 11. the save (lines 2828-2884)

| line | len | member | says |
|---:|---:|---|---|
| 2830 | 54 | `static void theSave()` |  |

### 12. Insane (lines 2885-2948)

| line | len | member | says |
|---:|---:|---|---|
| 2887 | 61 | `static void insane()` |  |

### 13. Insane, never borrowing (0.7.15) (lines 2949-3021)

| line | len | member | says |
|---:|---:|---|---|
| 2959 | 62 | `static void insaneOnAdvances()` | Jerus, asked whether play should work before the city borrows: "Play works from day one. |

