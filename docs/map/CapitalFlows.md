# CapitalFlows.java - 942 lines · 59 methods · 21 constants · model

`ham/citybuildersim/CapitalFlows.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Hot money: what comes in chasing a spread, and what happens when it leaves.
> 
> THE CARRY TRADE. A city paying 9% when the world pays 2% is an offer, and
> money takes it. Foreign savers move in, fund the city's credit system, and
> everything gets cheaper and easier - more deposits means more capacity means
> more lending means more building. None of it was earned by selling anything.
> 
> AND THE SUDDEN STOP, which is the same sentence read backwards. The money is
> not owed to anybody and has no maturity, so nothing has to go wrong for it to
> leave; the spread merely has to stop being worth the risk. When it goes it
> takes the bank's funding with it, which is the one thing a bank cannot
> replace quickly, and the credit boom unwinds into whatever was built on it.
> Mexico 1994, Thailand and Korea 1997, and every emerging market since.
> 
> WHY THE TWO CHANNELS ARE ONE CHANNEL HERE, because the design called for
> "both, split by where the yield is" and this looks like only half of it:
> 
> In this game the city's bonds are bought BY ITS OWN BANK - that is the whole
> of the circular-capital story, and it is still true. So a foreigner who wants
> the city's bond yield and a foreigner who wants the bank's deposit rate are
> funding the same balance sheet one step apart, and giving them two separate
> pipes would be modelling the same money twice. Both yields therefore compete
> to decide HOW MUCH comes - the money goes where the return is, and the return
> is the better of the two - and all of it arrives as funding for the bank that
> holds both. The split is reported, because the player should see which offer
> is pulling; it is not two flows, because there is one balance sheet.

**Uses:** [PriceLevel](PriceLevel.md) (1)

**Used by (32):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [Auction](Auction.md), [AuctionCheck](AuctionCheck.md), [BankScreen](BankScreen.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [Buyback](Buyback.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [Danger](Danger.md), [FloatLinkCheck](FloatLinkCheck.md), [Game](Game.md), [HoldersCheck](HoldersCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LongPlaytest](LongPlaytest.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReloadCheck](ReloadCheck.md), [SankeyCheck](SankeyCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SummaryScreen](SummaryScreen.md), [TradeScreen](TradeScreen.md)

## Sections

| line | section |
|---:|---|
| 35 | HOW MUCH WANTS TO COME |
| 136 | AND WHAT MAKES IT GO |
| 182 | · state |
| 194 | THE CITY'S PAPER THE WORLD HOLDS (CD2, slice 5, D7; star 2) |
| 278 | THE OTHER DIRECTION (2026-09-12) |
| 339 | · the month |
| 341 | WHAT THE MONEY WOULD DO AT A DIFFERENT PRICE. |
| 388 | · · is anybody panicking |
| 447 | · · what it is worth |
| 476 | · · and it moves |
| 533 | · reading |
| 535 | · * |
| 672 | THE RISK-OFF UNWINDS THEM (XR4, 2026-10-31; spec-exchange-rates 3.8) |
| 784 | · carrying |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 51 | `CapitalFlows.APPETITE` | `3.0` | Foreign money held, per point of excess return, as a multiple of a year's output. |
| 71 | `CapitalFlows.MAX_SPREAD` | `.25` | Excess return above which appetite stops growing: 25 points since 0.7.2, so a 30% dial in a 5% world actually draws money and cutting it sends that money home (provisional, Jerus's number to settle). |
| 74 | `CapitalFlows.ARRIVAL_SPEED` | `.08` | How much of the gap to its target the stock closes in a month, coming in. |
| 77 | `CapitalFlows.DEPARTURE_SPEED` | `.20` | ...and going out, which is faster, because leaving is always faster. |
| 93 | `CapitalFlows.MIN_STOCK` | `1 * PriceLevel.FACTOR` | Below this much foreign money, the flow is not worth modelling. |
| 129 | `CapitalFlows.MATERIAL_MONTHS` | `.5` | Months of output below which the hot money is too small to break anything. |
| 162 | `CapitalFlows.PANIC_BACKING` | `.25` | Reserves needed to back the hot money, as a share of it. |
| 165 | `CapitalFlows.PANIC_DEPRECIATION` | `.12` | A twelve-month fall in the currency past this reads as a run. |
| 168 | `CapitalFlows.PANIC_MONTHS` | `18` | How long a break lasts before money will look at the city again. |
| 180 | `CapitalFlows.PANIC_EXIT` | `.33` | The share that leaves each month while confidence is broken. |
| 320 | `CapitalFlows.CARRY_FULL_SPREAD` | `.02` | At this spread or better, the world wants all the spare book there is. |
| 323 | `CapitalFlows.CARRY_MAX_SHARE` | `.90` | ...and never quite all of it, because a bank at its limit lends to nobody. |
| 326 | `CapitalFlows.CARRY_BORROW_SPEED` | `.06` | How fast the book fills, and empties. |
| 327 | `CapitalFlows.CARRY_REPAY_SPEED` | `.20` |  |
| 697 | `CapitalFlows.RISK_OFF_HOT_UNWIND` | `.05` | The share of the hot money's stock that runs home in a month of a risk-off of size one, scaled by the risk-off's level as it fades: a size-one risk-off takes about a fifth of the stock over the year after it, a size-1... |
| 700 | `CapitalFlows.RISK_OFF_CARRY_UNWIND` | `.50` | The share of the carry book repaid in a month of a risk-off of size one, scaled by the level (est.: the yen carry of July 2024, at a risk-off smaller than one, was mostly gone in six weeks). |
| 707 | `CapitalFlows.RISK_OFF_FELT` | `.05` | The risk-off level under which money no longer runs home, nor is a month of one counted (getRiskOffMonths()) or logged (est.: WorldMoneys.riskOff() fades by half in three months and never reaches 0, so a size-one risk... |
| 751 | `CapitalFlows.FELL_BEFORE` | `"the currency fell ", FELL_AFTER = "% in a year"` | The words a run's reason says of the currency's fall: the one place they are written, and the one place they are read back (stopFall()). |
| 787 | `CapitalFlows.PEAK_STOCK_SLOT` | `24` | Saved slot of the most that was ever here (FB3, FW6-C). |
| 789 | `CapitalFlows.PEAK_SPREAD_SLOT` | `25` | Saved slot of the widest the gap ever got (FB3, FW6-C). |
| 791 | `CapitalFlows.SAVE_SLOTS` | `PEAK_SPREAD_SLOT + 1` | Exact length of toSaveArray(), through the peaks. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `private double minStock` | MIN_STOCK in today's money. |
| 184 | `private double stock` |  |
| 185 | `private double target` |  |
| 186 | `private double spread` |  |
| 187 | `private double arrived` | this month, gross; saved (FX8) |
| 188 | `private double departed` | this month, gross; saved (FX8) |
| 189 | `private int panicUntil` | this month, gross; saved (FX8) |
| 190 | `private String panicReason` |  |
| 191 | `private double depositShare` |  |
| 192 | `private double lifetimeArrived, lifetimeDeparted` |  |
| 222 | `private double paper` | The city's paper the world holds, at face, local money: DebtManager.worldPrincipal() from the other side. |
| 224 | `private double lifetimePaperBought, lifetimePaperSold` | What the world has paid for the paper and been paid for it since founding: lifetime figures, for the run's line and the harness. |
| 329 | `private double carryStock` |  |
| 330 | `private double carryTarget` |  |
| 331 | `private double carrySpread` |  |
| 332 | `private double carryBorrowed` | this month, gross |
| 333 | `private double carryRepaid` | this month, gross |
| 334 | `private double lifetimeCarryBorrowed, lifetimeCarryRepaid, lifetimeCarryInterest` | this month, gross |
| 335 | `private double peakCarryStock, peakCarrySpread` |  |
| 336 | `private double peakStock, peakSpread` |  |
| 337 | `private int stopsSuffered` |  |
| 658 | `private double doubt` | The month's break chance as the last reprice left it (ForeignAccounts.getDoubtShare()), the share of the stock that takes itself home on doubt this month. |
| 660 | `private double doubtDeparted, doubtDepartedLifetime` | What left on doubt this month (inside getDeparted()) and since founding (XR2). |
| 710 | `private double riskOff` | The month's risk-off level, as Game handed it. |
| 712 | `private double riskOffDeparted, riskOffDepartedLifetime` | What ran home in a risk-off this month (inside getDeparted()) and since founding; the carry's repaid on it (inside getCarryRepaid()) and since founding; the months a risk-off unwound anything. |
| 713 | `private double carryRiskRepaid, carryRiskRepaidLifetime` |  |
| 714 | `private int riskOffMonths` |  |
| 716 | `private boolean riskOffCounted` | Whether this month's unwinding has been counted in riskOffMonths already (the carry's month and the hot money's are both in it). |
| 778 | `private int lastMonth` | Told the month, so isStopped() can be asked outside takeMonth(). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 910 | **type** `public class CapitalFlows` | Hot money: what comes in chasing a spread, and what happens when it leaves. |

### HOW MUCH WANTS TO COME (lines 35-135)

| line | len | member | says |
|---:|---:|---|---|
| 105 | 3 | `public void seedConstants(double unit)` | Puts the money constants into the city's current unit. |
| 132 | 3 | `public static double maxStockInMonthsOfOutput()` | The largest position these constants can ever produce, in months of output. |

### AND WHAT MAKES IT GO (lines 136-181)

### state (lines 182-193)

### THE CITY'S PAPER THE WORLD HOLDS (CD2, slice 5, D7; star 2) (lines 194-277)

| line | len | member | says |
|---:|---:|---|---|
| 227 | 1 | `public double getPaper()` | The city's paper the world holds, at face. |
| 229 | 1 | `public double getLifetimePaperBought()` |  |
| 230 | 1 | `public double getLifetimePaperSold()` |  |
| 233 | 5 | `public void takePaper(double cash, double face)` | The world pays this cash at a settle for this face of the city's paper (Game.worldTakesItsShare()). |
| 240 | 4 | `public void paperRepaid(double face)` | Principal repaid, or a bond bought back: this much of its face is gone from the book, paid as the treasury pays it. |
| 246 | 5 | `public void sellPaper(double face, double cash)` | It sold this face to the bank's desk for this cash. |
| 269 | 8 | `public double paperLeaving(double stockBefore, double paperRatio)` | The face of its paper that leaves this month with the hot money, asked after takeMonth(). |

### THE OTHER DIRECTION (2026-09-12) (lines 278-338)

### the month (lines 339-340)

### WHAT THE MONEY WOULD DO AT A DIFFERENT PRICE. (lines 341-532)

| line | len | member | says |
|---:|---:|---|---|
| 361 | 6 | `public double stockAt(double depositRate, double cityRate, double worldRate, double countryPremium, double monthlyGdp)` |  |
| 380 | 152 | `public void takeMonth(double depositRate, double cityRate, double worldRate, double countryPremium, double monthlyGdp, double r...` |  |

### reading (lines 533-534)

### * (lines 535-671)

| line | len | member | says |
|---:|---:|---|---|
| 554 | 64 | `public double carryTakeMonth(double lendingRate, double worldRate, double countryPremium, double headroom)` |  |
| 620 | 5 | `public double carryInterestOn(double lendingRate)` | What the book earns the bank this month, at the rate they borrowed at. |
| 626 | 1 | `public double getCarryStock()` |  |
| 627 | 1 | `public double getCarryTarget()` |  |
| 628 | 1 | `public double getCarrySpread()` |  |
| 629 | 1 | `public double getCarryBorrowed()` |  |
| 630 | 1 | `public double getCarryRepaid()` |  |
| 631 | 1 | `public double getLifetimeCarryBorrowed()` |  |
| 632 | 1 | `public double getLifetimeCarryRepaid()` |  |
| 633 | 1 | `public double getLifetimeCarryInterest()` |  |
| 634 | 1 | `public double getPeakCarryStock()` |  |
| 635 | 1 | `public double getPeakCarrySpread()` |  |
| 638 | 6 | `public double carryTargetAt(double lendingRate, double worldRate, double countryPremium, double headroom)` | What the trade would want at a given spread, for a screen or a forecast. |
| 646 | 1 | `public double getStock()` | Foreign money currently funding the city, in local money. |
| 649 | 1 | `public double getTarget()` | What would be here if it had all arrived. |
| 652 | 1 | `public double getSpread()` | The excess return that is pulling it, net of what the risk costs. |
| 654 | 1 | `public double getArrived()` |  |
| 655 | 1 | `public double getDeparted()` |  |
| 663 | 3 | `public void setDoubt(double share)` | Told the month's doubt before takeMonth(): a share of the stock, 0 to 1. |
| 668 | 1 | `public double getDoubtDeparted()` | What left on doubt this month, inside getDeparted(). |
| 670 | 1 | `public double getDoubtDepartedLifetime()` | ...and since founding. |

### THE RISK-OFF UNWINDS THEM (XR4, 2026-10-31; spec-exchange-rates 3.8) (lines 672-783)

| line | len | member | says |
|---:|---:|---|---|
| 719 | 4 | `public void setRiskOff(double level)` | Told the month's risk-off level (WorldMoneys.riskOff()) before the carry's month and the hot money's; a negative or non-finite level reads 0. |
| 724 | 5 | `private void countTheRiskOffMonth()` |  |
| 731 | 1 | `public double getRiskOffDeparted()` | What ran home in a risk-off this month, inside getDeparted(). |
| 733 | 1 | `public double getRiskOffDepartedLifetime()` | ...and since founding. |
| 735 | 1 | `public double getCarryRiskRepaid()` | What of the carry was repaid in a risk-off this month, inside getCarryRepaid(). |
| 737 | 1 | `public double getCarryRiskRepaidLifetime()` | ...and since founding. |
| 739 | 1 | `public int getRiskOffMonths()` | The months, since founding, in which a risk-off of at least RISK_OFF_FELT unwound any of the hot money or the carry (a month that unwound both counts once; setRiskOff() starts each month). |
| 742 | 1 | `public double netFlow()` | The month's flow, positive when money is coming in. |
| 745 | 1 | `public double getDepositShare()` | Share of the pull that is the bank's deposit rate rather than the city's paper. |
| 747 | 1 | `public boolean isStopped()` |  |
| 748 | 1 | `public String getStopReason()` |  |
| 758 | 10 | `public double stopFall()` | The fall in the currency the stop's reason names, as a share (0.29 for "the currency fell 29% in a year"), or not a number where the run was something else: a default, or the bank that stopped lending. |
| 768 | 1 | `public int getStopsSuffered()` |  |
| 771 | 1 | `public double getPeakStock()` | The most that was ever here, and the widest the gap ever got. |
| 772 | 1 | `public double getPeakSpread()` |  |
| 774 | 1 | `public double getLifetimeArrived()` |  |
| 775 | 1 | `public double getLifetimeDeparted()` |  |
| 779 | 1 | `public void setMonth(int month)` |  |
| 782 | 1 | `public int stopMonthsLeft()` | Months of the stop still to run, or 0. |

### carrying (lines 784-942)

| line | len | member | says |
|---:|---:|---|---|
| 793 | 19 | `public double[] toSaveArray()` |  |
| 813 | 42 | `public void restore(double[] saved)` |  |
| 860 | 3 | `public void setStockForTest(double stock)` | A harness's stock, set by the field's name (HZ1): SaveFileCheck held it at half its target through raw slots of toSaveArray(), which a reordering of that array would have moved to another field without a word. |
| 868 | 6 | `public void placeArrivalForTest(double amount)` | ...and a month's arrival placed, by name (HZ1): the stock, the arrivals since founding and the month's, each grown by it, as takeMonth() leaves them when that much came in. |
| 876 | 5 | `public void startStopForTest(String reason)` | A harness's stop, by name (FB3, FW6-C): starts a break as takeMonth() does when a new one begins, with the reason given, for PANIC_MONTHS from the month last told. |
| 887 | 3 | `public void restoreStopReason(String reason)` | The words the stop gave, put back on load (FW6, 2026-10-25): a String, so it cannot ride in the array above, and a city saved during a stop showed a blank reason on the Trade screen's card for the rest of it (PANIC_MO... |
| 891 | 19 | `public void reset()` |  |
| 912 | 29 | `public void redenominate(double scale)` | Hot money, in the new unit. |

