# ExchangeCheck.java - 1,934 lines · 43 methods · 6 constants · harnesses

`ham/citybuildersim/ExchangeCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> Verifies the exchange on the order book (0.7.12 round 2): what the desk
> posts and what it is not obliged to take, who trades with whom and at what
> price, what a company does with its surplus, a split, and that a city with
> a market in it still adds up and survives a save.
> 
> WHAT THIS HAS TO PROVE (Jerus, 2026-09-24: "Order book for both"; the
> round-2 brief: the dealer's quote is replaced by the book, the desk is one
> participant, the price is the last trade):
> 
>   1. THE PRICE IS THE QUOTE (EM2: the round-2 brief had the last trade,
>      which one print far over a thin book kept for as long as nobody
>      traded; ShortSellingCheck holds the quote's rule): before its first
>      trade a company is priced at fair value; the desk bids and asks half a
>      SPREAD round fair value, within its capital, and never asks what it
>      does not hold; a trade is the book's last trade, fair value stays
>      beside it, the price is the middle of a bid and an ask that both rest,
>      and the desk carries its inventory at the lower of the two.
>   2. NOBODY IS OBLIGED: a bank with no capital posts nothing, and a
>      household short of money with no buyer waits - its ask rests, it
>      borrows, and the step counts it; a live desk takes what its capital
>      carries and not a share more, and the rest of the offer waits.
>  2b. THE DESK'S CAPS (round 3, Jerus: "Put them back"): POSITION_LIMIT in
>      one company and BOOK_LIMIT in all, at fair value, beside its capital;
>      the tightest binds its bid.
>  2c. ITS EXCESS (round 4, "Offer the excess at fair value"): what it holds
>      over its caps it asks at fair value, never under, and the rest at its
>      ask.
>   3. THE LEAVERS sell into the desk's bid on the way out; with nobody
>      bidding their shares rest unfilled and stay abroad with them.
>   4. THE WORLD sells when the yield at the best bid is under its hurdle
>      and bids when the yield at the price beats it; a household's sale into
>      its bid is declared abroad; a company with no record it leaves alone.
>   5. THE HOUSEHOLD CELLS each buy the best yield with their own money,
>      taking what is asked best first and resting the rest at the market,
>      not at their reservation; tied names go to the deepest, and a ulp
>      does not decide it.
>   6. CELL TO CELL: a rich cell's resting bid is where a short cell's
>      shares go - a transfer inside the households, no pool line moved.
>  6b. THE CELLS REBALANCE (round 3, "Yes, same rule"): a cell over its
>      target sells HOME_SPEED of the excess to a cell under it, which buys
>      OUT_SPEED of the gap.
>   7. THE BUYBACK: a company over its target takes what is asked up to fair
>      value plus the tolerance, and the rest of the month's money stays in
>      its till while its bid rests at that limit, where a seller who comes
>      later is met (round 4: no special dividend by any path); the cushion
>      counts its debt service; a bad year or a company at target does nothing.
>  7b. THE FUND PAST ITS CAP (RB1; Jerus, 2026-11-02, "Sell the excess"): a
>      buyback retires shares under the city's fund and lifts it past
>      TreasuryFund.OWNERSHIP_LIMIT; a tenth of the excess is asked at fair
>      value ahead of the world, the buyback and the households, so the
>      buyback meets it before the desk's higher ask; over a run of months the
>      share goes past the limit and never past L x s / (s - b).
>   8. THE SPLIT: counts, resting orders and the last trade move by the
>      factor and nothing anybody owns changes in value.
>   9. THE SAVE: the books with their resting orders, the last trade, fair
>      value and the split factor round-trip; the dealer's old array loads
>      with its quote as the last price.
>  10. A LIVE CITY: every month of share trading closes the audit, the
>      register and the cells agree, the bank carries the desk at the
>      exchange's mark, every price read is the quote (EM2) the book as it
> ... (9 more lines in the source)

**Uses:** [Exchange](Exchange.md) (197), [Equity](Equity.md) (138), [OrderBook](OrderBook.md) (77), [HouseholdBalance](HouseholdBalance.md) (58), [TreasuryFund](TreasuryFund.md) (43), [Bank](Bank.md) (28), [PayTier](PayTier.md) (26), [Sectors](Sectors.md) (18), [FamilyStructure](FamilyStructure.md) (17), [MoneyAudit](MoneyAudit.md) (15), [Household](Household.md) (11), [OutwardInvestment](OutwardInvestment.md) (5), [Game](Game.md) (4), [GameFiles](GameFiles.md) (2), [DebtManager](DebtManager.md) (1), [PriceLevel](PriceLevel.md) (1), [TaxPolicy](TaxPolicy.md) (1), [TempDirs](TempDirs.md) (1)

**Used by (11):** [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [DenominationCheck](DenominationCheck.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [MarketCheck](MarketCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [OwnerCheck](OwnerCheck.md), [PrizeCheck](PrizeCheck.md), [SaveFileCheck](SaveFileCheck.md), [ShortSellingCheck](ShortSellingCheck.md)

## Sections

| line | section |
|---:|---|
| 345 | 7c. the last trade under fair value (RB3) |
| 926 | · 1. the price is the quote |
| 968 | · 2. nobody is obliged |
| 1019 | · 2b. the desk's caps (round 3) |
| 1095 | · 2c. what is over the caps, offered at fair value |
| 1189 | · 3. the leavers |
| 1231 | · 4. the world |
| 1288 | · 5. the household cells |
| 1383 | · 6. cell to cell |
| 1436 | · 6b. the cells rebalance by the bond rule (round 3) |
| 1468 | · 7. the buyback, and the money that stays |
| 1616 | · 7b. the fund past its cap (RB1) |
| 1708 | · 8. the split |
| 1753 | · 9. the save |
| 1790 | · 10. a live city |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 99 | `ExchangeCheck.W` | `DebtManager.WORLD_BASE_RATE` |  |
| 100 | `ExchangeCheck.N` | `Equity.COMPANIES.length` |  |
| 110 | `ExchangeCheck.TODAYS_DOLLAR` | `PriceLevel.FACTOR` | THE FIXTURES' DOLLAR IS TODAY'S (EP1). |
| 117 | `ExchangeCheck.HURDLE` | `W + Equity.FOREIGN_PREMIUM` |  |
| 119 | `ExchangeCheck.DEPOSIT_AT_HURDLE` | `HURDLE - Exchange.HOUSEHOLD_PREMIUM` | A deposit rate at which a cell neither buys nor sells a share returning the required return (EM1): the best alternative plus the premium is that return, and it is inside the band either side. |
| 355 | `ExchangeCheck.LeaversTown.RETAIL` | `Equity.indexOf(Sectors.RETAIL)` | Section 7b's company, as main() names it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 80 | `static int fails` |  |
| 81 | `static PrintStream out` |  |
| 82 | `static PrintStream quiet` |  |
| 194 | `double wage` |  |
| 196 | `final double[] cash` |  |
| 198 | `final double[] debt` | Interest and principal a month (0.7.11, round 2): nothing unless a fixture says so. |
| 199 | `final double[] boughtBack` |  |
| 208 | `final double[] money` | The money it holds, at face, and what that money earns it a year (EM1): nothing unless a fixture says so; worth() sets the first. |
| 250 | `int months` |  |
| 251 | `double worstRelative` |  |
| 356 | `final Equity reg` |  |
| 357 | `final HouseholdBalance owners` |  |
| 358 | `final Exchange ex` |  |
| 359 | `final TreasuryFund fund` |  |
| 360 | `final Firms firms` |  |
| 361 | `final Bank bank` |  |
| 362 | `final double held, inIssue, leavers` |  |
| 397 | `int tradedIn` |  |
| 398 | `double tradedAt` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 78 | 1857 | **type** `public class ExchangeCheck` | Verifies the exchange on the order book (0.7.12 round 2): what the desk posts and what it is not obliged to take, who trades with whom and at what price, what a company does with its surplus, a split, and that a city ... |
| 84 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 89 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 113 | 1 | `static Equity equity()` | A register in the fixtures' dollar. |
| 116 | 1 | `static Exchange exchange()` | An exchange in the fixtures' dollar. |
| 122 | 5 | `static Equity withRecord(int company, double...monthlyIncome)` | A register with twelve months of this income on one company's record, and no dividend paid. |
| 129 | 5 | `static Equity withPaid(int company, double monthlyIncome, double monthlyPaid)` | A register with twelve months of this income and this ordinary dividend actually paid on one company's record - what the participants value a share on since round 2. |
| 135 | 7 | `static void addPaid(Equity e, int company, double monthlyIncome, double monthlyPaid)` |  |
| 144 | 11 | `static Equity withPaid(int a, double incomeA, double paidA, int b, double incomeB, double paidB)` | ...for two companies over the same twelve months: the register closes every company's month together, so each is noted in it. |
| 156 | 1 | `static double[] months(double v)` |  |
| 159 | 5 | `static double[] fading(double yearly)` | A year of profit that is fading - the older six months twice the newer six, so a NORMAL regime - adding up to this much (EM1: a company's value is its earnings capitalised, so a fixture says what it earns a year). |
| 166 | 13 | `static HouseholdBalance savers(double savedEach, double takeHome)` | A hundred debt-free savers at the exchange boundary, with the stated take-home and cash. |
| 180 | 1 | `static Household couple(HouseholdBalance hb)` |  |
| 183 | 8 | `static Bank bankWith(double capital)` | A bank with one branch and this much capital, its month open: a desk posts only for a bank that stands (0.7.12 round 2). |
| 193 | 33 | **type** `static class Firms implements Exchange.Companies` | The companies, as the exchange sees them: a till, a balance sheet, a payroll. |
| 195 | 1 | `public double averageMonthlyWage()` _(in ExchangeCheck.Firms)_ |  |
| 200 | 1 | `public double cashAvailable(int c, double wanted)` _(in ExchangeCheck.Firms)_ |  |
| 201 | 1 | `public double till(int c)` _(in ExchangeCheck.Firms)_ |  |
| 202 | 1 | `public void payBuyback(int c, double x)` _(in ExchangeCheck.Firms)_ |  |
| 203 | 1 | `public double assets(int c)` _(in ExchangeCheck.Firms)_ |  |
| 204 | 1 | `public double equity(int c)` _(in ExchangeCheck.Firms)_ |  |
| 205 | 1 | `public double monthlyOperatingCost(int c)` _(in ExchangeCheck.Firms)_ |  |
| 206 | 1 | `public double monthlyDebtService(int c)` _(in ExchangeCheck.Firms)_ |  |
| 209 | 1 | `public double money(int c)` _(in ExchangeCheck.Firms)_ |  |
| 210 | 1 | `public double moneyIncome(int c)` _(in ExchangeCheck.Firms)_ |  |
| 220 | 5 | `Firms worth(Equity reg, int c, double value, double worldRate)` _(in ExchangeCheck.Firms)_ | Gives the company money enough to be worth `value` on the register's reckoning (EM1): its record's earnings capitalised at the required return, and the rest spare money past its cushion. |
| 228 | 5 | `static void step(Exchange ex, Equity reg, HouseholdBalance hb, Bank bank, Firms firms, double[] book, double worldRate, double ...` | The exchange's step for month m, its flows opened first, as Game runs it. |
| 235 | 6 | `static double freshDeskLimit(Bank bank, double bid, double fair, double floatShares)` | What a desk holding nothing bids for at this price: the tightest of its capital, its two caps at fair value, and the float (round 3). |
| 242 | 5 | `static double[] bookOf(int company, double equity)` |  |
| 249 | 18 | **type** `static final class SplitAudit` | A split-month audit must observe an adjustment before its residual can prove anything (REV-SX1-1). |
| 253 | 10 | `void observe(Exchange exchange, double relative)` _(in ExchangeCheck.SplitAudit)_ |  |
| 264 | 1 | `boolean happened()` _(in ExchangeCheck.SplitAudit)_ |  |
| 265 | 1 | `boolean conserved()` _(in ExchangeCheck.SplitAudit)_ |  |
| 269 | 27 | `static void splitOccurrenceControls(Exchange realSplit)` | A perfectly closed audit without any split must fail the same law the played city uses. |
| 298 | 46 | `static void wageBand()` | A century of rising and falling founding-share prices, with an independently growing wage. |

### 7c. the last trade under fair value (RB3) (lines 345-1934)

| line | len | member | says |
|---:|---:|---|---|
| 353 | 67 | **type** `static final class LeaversTown` | RB3'S TOWN: section 7b's company and its buyback over target; twenty of its hundred owners leaving with their 2,000 shares, held abroad from then (section 3), so the month's leavers ask more than the buyback's money b... |
| 364 | 25 | `LeaversTown(double heldShare, double deskCapital)` _(in ExchangeCheck.LeaversTown)_ |  |
| 391 | 5 | `LeaversTown step(double last)` _(in ExchangeCheck.LeaversTown)_ | The month: the exchange's step, the book having last traded at `last` (NaN: never). |
| 401 | 12 | `LeaversTown stepAged(double last, int age)` _(in ExchangeCheck.LeaversTown)_ | ...the book having traded at `last` in month 1, a share between two who settle nothing, and the step `age` months on (RB3's stale trade). |
| 415 | 1 | `double sold()` _(in ExchangeCheck.LeaversTown)_ | The shares the fund sold in the month, out of its market book. |
| 418 | 1 | `double asked()` _(in ExchangeCheck.LeaversTown)_ | The tenth of the excess the rule asks (TreasuryFund.limitSale()), on the holding and the issue the month began with. |
| 430 | 66 | `static void theLastTradeUnderFair()` | THE BOOK LAST TRADED UNDER FAIR VALUE, AND THE LEAVERS ASK UNDER THE FUND'S FAIR VALUE (RB3; FS13's ★g, FundCheck 9e's town on 60 and 84 months of founding). |
| 498 | 120 | `static void rescueSaleChecks()` | RS1: cause the rescued bank's sale, its unavailable self-bid and both price faults through settlement. |
| 627 | 138 | `static void residueRooms()` | DK1: the desk's two other rooms that are a difference of two money sums - its bank's spare capital, which the capital carry divides, and its book and position over their caps, which it sells - read as none when the di... |
| 775 | 48 | `static void budgetResidue()` | CUR1: what a household cell's buy leaves of its budget after the fill is a subtraction residue, and one at the budget's roundoff buys nothing more. |
| 825 | 86 | `static void anchoredFloorCannotTrade()` | A zero-value mature company stays untradeable when the real-price anchor raises its presentation floor. |
| 912 | 1022 | `public static void main(String[] args) throws Exception` |  |

