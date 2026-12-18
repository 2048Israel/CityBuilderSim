# PolicyPreview.java - 853 lines · 65 methods · 2 constants · model

`ham/citybuildersim/PolicyPreview.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> What a staged set of the Policy tab's dials would do, by the model's own
> arithmetic (0.7.36): the tax take under another policy, line by line, and
> THE BUDGET before and after it - advice, not a model change.
> 
> WHY. Every dial on the Policy tab is a proposal until it is applied, and
> the tab shows what it would do first ("a before/after preview once you've
> moved the dial", Jerus's call in 0.6.x). Nine of those "afters" were the
> screen's own arithmetic: the tax total summed in the screen with a clamp
> copied from TaxPolicy (and missing the bank's tax), the pension and the
> premiums scaled by the ratio of two rates (so a dial at zero previewed
> nothing), the EI bill scaled from the one the treasury paid rather than
> restruck on the pool, the savers' rate a share of the dial beside the rate
> the bank chose. CLAUDE.md's rule is that a screen recomputes nothing, and a
> rule changed in the model would not have changed on the tab. The Policy
> spec (runs/spec-policy-0735.md, its section 6.2 and D2) moved every one of
> them here and onto the classes that own the arithmetic.
> 
> HOW. The staged set is put through a detached copy of the city's policy
> (TaxPolicy.copy()), so its own setters clamp it; each line is then the
> owner's read at the copy - EconomyManager's tax take and payroll lines,
> Bank.taxAt() through Game.bankTaxUnder(), Unemployment.benefitsAt(),
> Healthcare's fees at one, Education.billedAt(), the grant's bill and the
> loan's interest - and the same read at the live policy is the line's
> "before". THE BUDGET is last month's balance (NationalAccounts.getBalance())
> plus the sum of every line's after less its before: struck the same way
> twice, so the difference is the answer even where a line's "before" is not
> last month's booked figure to the dollar (the bank's tax is NEXT month's,
> charged in arrears; the sales tax is scaled, D11). At the live policy each
> sector's and band's tax line is the month's booked figure (property's on
> the roll as it stands): PolicyPreviewCheck holds it.
> 
> AND ONE DIAL OFF THE POLICY TAB (0.7.48, C2): the fund's withdrawal, on
> Finances > The city's fund > Rules & cash - what it would pay next month,
> from its cash and from its market book, and the fund a year on
> (fundWithdrawalAt()), struck as TreasuryFund.payTransfer() strikes it.
> 
> AND ZONING (0.7.107, batch Z1): a zone's held ground, what it keeps from
> everyone, the price it gives up and its tax relief (zoneAt()), and the
> forest law's three kinds and its wood (forestAt()), each before and after
> on a staged Zoning.copy().
> 
> AND THE RULE'S STRICTNESS (0.7.52): at any step of the dial beside the
> inflation target, what the bank would aim at, what the rule sets on
> target and what it would advise at this year's inflation (ruleAt()),
> struck by DebtManager.ruleRate() at that step; CentralBankCheck 21
> holds it, the preview at the step in force being the rule's own.
> 
> WHAT NONE OF IT KNOWS is who changes what they do. A business taxed
> harder earns less, a dearer clinic turns people away, a cheaper school
> fills; that arrives in the month's own books, and every card on the tab
> says so behind its (i). Pure: it reads the city and changes nothing.

**Uses:** [Game](Game.md) (51), [TaxPolicy](TaxPolicy.md) (20), [EconomyManager](EconomyManager.md) (10), [TreasuryFund](TreasuryFund.md) (10), [HomeLoan](HomeLoan.md) (10), [WageBand](WageBand.md) (8), [LabourMarket](LabourMarket.md) (7), [JobType](JobType.md) (7), [Ports](Ports.md) (6), [Sectors](Sectors.md) (6), [Zoning](Zoning.md) (5), [DebtManager](DebtManager.md) (5), [Healthcare](Healthcare.md) (4), [Freight](Freight.md) (4), [Sector](Sector.md) (3), [LandManager](LandManager.md) (3), [HouseholdBalance](HouseholdBalance.md) (2), [Retail](Retail.md) (2), [PortDivision](PortDivision.md) (2), [BuildingType](BuildingType.md) (2), [ResearchCatalog](ResearchCatalog.md) (2), [Bank](Bank.md) (2), [Unemployment](Unemployment.md) (1), [Research](Research.md) (1), [EducationType](EducationType.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1), [Resource](Resource.md) (1), [PriceIndex](PriceIndex.md) (1), [CreditRules](CreditRules.md) (1)

**Used by (27):** [BankStanceCheck](BankStanceCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralDials](CentralDials.md), [CreditRulesPane](CreditRulesPane.md), [DiscoveryCheck](DiscoveryCheck.md), [FloorView](FloorView.md), [FundCheck](FundCheck.md), [FundScreen](FundScreen.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroceryCheck](GroceryCheck.md), [HealthCheck](HealthCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PromisesFlow](PromisesFlow.md), [PromisesFlowCheck](PromisesFlowCheck.md), [ReadPathCheck](ReadPathCheck.md), [ZoningScreen](ZoningScreen.md), [ZoningView](ZoningView.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 64 | THE TAX TAKE UNDER A POLICY (M2) |
| 119 | THE BUDGET (M8) |
| 175 | THE FUEL DUTY (0.7.103, batch P4; Jerus's A7) |
| 206 | THE PORT DUES (FR4; the dial is FR3's) |
| 281 | THE POLICY RATE, THE FLOOR AND THE PENSIONER |
| 495 | THE PROMISES, THE CLINIC AND THE SCHOOLS |
| 671 | THE FUND'S WITHDRAWAL (0.7.48, C2) |
| 717 | ZONING (0.7.107, batch Z1; the project's spec-zoning.md 4) |
| 787 | THE RULE'S STRICTNESS (0.7.52) |
| 810 | THE LENDING RULES (HO4) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 836 | `PolicyPreview.UNIT_BUYER` | `new HomeLoan.Buyer(1, 1, 0, 0, 1, 0, 0)` | A buyer with a gross and a take-home of 1 a month and nothing else to pay, and a home of price 1 that costs nothing to keep: the kernel's terms per unit. |
| 837 | `PolicyPreview.UNIT_HOME` | `new HomeLoan.Offer(1, new HomeLoan.Carry(0, 0, 0, 0, 0))` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 60 | 794 | **type** `public final class PolicyPreview` | What a staged set of the Policy tab's dials would do, by the model's own arithmetic (0.7.36): the tax take under another policy, line by line, and THE BUDGET before and after it - advice, not a model change. |
| 62 | 1 | `private PolicyPreview()` |  |

### THE TAX TAKE UNDER A POLICY (M2) (lines 64-118)

| line | len | member | says |
|---:|---:|---|---|
| 74 | 29 | **type** `public record TaxTake(Map<String, Double> profit, Map<String, Double> sales, Map<String, Double> property, ...` | The tax a month every line would raise under one policy, struck on this month's books: profit, sales and property by sector key, wage by band, the bank's profit tax at the policy's retail rate (next month's bill - Ban... |
| 78 | 1 | `public double profit(String key)` _(in PolicyPreview.TaxTake)_ | One sector's line of a kind, 0 for a sector the map does not hold. |
| 79 | 1 | `public double sales(String key)` _(in PolicyPreview.TaxTake)_ |  |
| 80 | 1 | `public double property(String key)` _(in PolicyPreview.TaxTake)_ |  |
| 81 | 1 | `public double wage(WageBand band)` _(in PolicyPreview.TaxTake)_ |  |
| 84 | 1 | `public double profitTotal()` _(in PolicyPreview.TaxTake)_ | Every sector's profit tax and the bank's: the Profit page's head, which NationalAccounts' business line includes the bank in (the spec's B5). |
| 85 | 1 | `public double salesTotal()` _(in PolicyPreview.TaxTake)_ |  |
| 87 | 1 | `public double propertyTotal()` _(in PolicyPreview.TaxTake)_ | Every sector's and the owners' of homes, which the budget's property tax has too (NationalAccounts.getPropertyTax()); the buyers' closing tax is a price's, at no dial's rate. |
| 88 | 5 | `public double wageTotal()` _(in PolicyPreview.TaxTake)_ |  |
| 95 | 1 | `public double total()` _(in PolicyPreview.TaxTake)_ | The four taxes together. |
| 97 | 5 | `private static double sum(Map<String, Double> m)` _(in PolicyPreview.TaxTake)_ |  |
| 105 | 13 | `public static TaxTake taxTake(Game g, TaxPolicy p)` | The tax take under `p`: every sector's three lines, every band's wage tax and the bank's, each its owner's read. |

### THE BUDGET (M8) (lines 119-174)

| line | len | member | says |
|---:|---:|---|---|
| 124 | 3 | **type** `public record Budget(double before, double after)` | THE BUDGET a month, before and after: last month's balance, and the same plus what the staged set would change. |
| 125 | 1 | `public double change()` _(in PolicyPreview.Budget)_ |  |
| 145 | 29 | `public static double change(Game g, TaxPolicy live, TaxPolicy after, double shareNow, double shareThen)` | What a staged set would change in the budget a month: every line it reaches, its read under `after` less the same read under `live`, revenue up and spending down. |

### THE FUEL DUTY (0.7.103, batch P4; Jerus's A7) (lines 175-205)

| line | len | member | says |
|---:|---:|---|---|
| 180 | 4 | `public static double fuelLitres(Game g)` | The litres the drivers bought at the pump last month, at the stations and past them: what a duty is struck on (sectors.Retail). |
| 193 | 4 | `public static double fuelDutyAt(Game g, TaxPolicy p)` | What the fuel duty would raise a month under a policy: the month's litres at the pump at its duty a litre as charged (TaxPolicy .chargedFuelDuty()) - at the city's own dial what the month took, to the bit (EconomyMana... |
| 199 | 6 | `public static double pumpPriceAt(Game g, TaxPolicy p)` | ...and a litre at the pump under it: the sign's price today without the city's duty, and the policy's on top. |

### THE PORT DUES (FR4; the dial is FR3's) (lines 206-280)

| line | len | member | says |
|---:|---:|---|---|
| 211 | 7 | `public static double portTonnes(Game g)` | The tonnes that crossed the city's berths last month and were billed, all kinds: what the dues are struck on (sectors.PortDivision). |
| 230 | 11 | `public static double portDuesAt(Game g, TaxPolicy p)` | What the port dues would raise a month under a policy: the month's tonnes across the berths, kind by kind, at the kind's default due a tonne (the dial not in it, as the month was billed) times the policy's dial - the ... |
| 248 | 6 | `public static double handlingQuoteAt(Game g, Ports.Cargo kind, TaxPolicy p)` | ...and what a tonne of a kind pays to cross a berth under it: the crew's quote in force and the kind's due at the policy's dial (PortDivision .getQuote()'s own sum, so at the city's dial it is the quote to the bit); n... |
| 256 | 4 | `public static boolean hasBerth(Game g, Ports.Cargo kind)` | Whether a kind has a berth to charge on: the division billed it a default due last month (PortDivision.getDuesRate()). |
| 262 | 6 | `public static Budget budget(Game g, TaxPolicy after, double shareThen)` | THE BUDGET under `after` with the city's share of tuition at `shareThen`: last month's balance, and that plus change(). |
| 270 | 4 | `public static double tuitionPaid(Game g, TaxPolicy p, double share)` | What households would pay for tuition a month at a policy's scales and a share the city waives: Education.billedAt() less the waiver. |
| 276 | 4 | `public static double tuitionWaived(Game g, TaxPolicy p, double share)` | ...and what the city would waive of it. |

### THE POLICY RATE, THE FLOOR AND THE PENSIONER (lines 281-494)

| line | len | member | says |
|---:|---:|---|---|
| 286 | 3 | `public static double realDepositRateAt(Game g, double policy)` | What savers would earn after inflation next month at this dial (M7): the bank's own choice at it, less the inflation savers expect - Game.realDepositRate()'s rule since 0.7.42, so at the dial in force it parts from th... |
| 291 | 3 | `public static double spendFactorAt(Game g, double policy)` | ...and the share of their spending above a basket a head the households would plan at it: HouseholdBalance.spendFactor() on that. |
| 302 | 1 | **type** `public record FloorMove(double workers, double payNow, double payThen, double billNow, double billThen)` | What a real floor at `floor` does to the wages, once they have walked there (about a year at ADJUST_RATE), WG1: the floor lifts only the wages under it (LabourMarket.targetWageAt() has it only in its max()), so it mov... |
| 305 | 7 | `private static double[] targetsAt(Game g, double floor)` | Every job's target wage at a real floor, by JobType ordinal: LabourMarket.targetWageAt(), the figure the wages walk to. |
| 314 | 3 | `static boolean floorMoves(double now, double then)` | Whether a job's target at a staged floor (`then`) parts from its target at the floor in force (`now`) by over 1e-9, relative: the one rule floorMoveAt() counts a job as moved by, and FloorView marks it by (WS1). |
| 323 | 18 | `public static FloorMove floorMoveAt(Game g, double floor)` | The floor's own move at a staged real floor: see FloorMove. |
| 359 | 2 | **type** `public record FloorHold(double floorNow, double floorThen, double workers, double payToday, double payNext,...` | What a real floor at `floor` does NEXT MONTH (WGB1): the floor the month strikes from it, and each job's wage after the month's step at it. |
| 370 | 9 | `public static double floorNextAt(Game g, double floor)` | The floor in next month's money with the dial set to the real floor `floor` today (WGB1): the month's own functions in the month's order (Game.strikeTheFloor() between the dial and the wages' walk). |
| 386 | 4 | `public static double wageNextAt(Game g, JobType job, double floor)` | A job's wage next month with the dial set to the real floor `floor` today (WGB1): advanceMonth()'s step (LabourMarket.wageStep()) from its wage, toward its own target (marketTarget()) at next month's cost of living (G... |
| 397 | 7 | `public static double floorCappedAt(Game g, double floor)` | The real floor a dial at `floor` holds, in founding money at today's cost of living (REV-WGB1): under the tie to the average wage, the floor the tie strikes from it (LabourMarket.floorSetAt(), tieShareSetAt(), floorSt... |
| 406 | 35 | `public static FloorHold floorHoldAt(Game g, double floor)` | The floor's hold next month at a staged real floor: see FloorHold. |
| 443 | 4 | `public static double wageBillMoveAt(Game g, double floor)` | The city's whole wage bill once wages have walked to a real floor at `floor`, over what it is at the floor in force: FloorMove.billThen() over billNow(), 1 when there is no bill. |
| 452 | 6 | `public static double floorJobCover(Game g)` | What a full-time job at the floor takes home over what living alone costs (WG1): the cash floor less the payslip's share at the lowest band (the wage tax and the three premiums, TaxPolicy.payslipShare()) over Househol... |
| 464 | 3 | `public static double cityPayroll(Game g)` | What the city's own staff - teachers, doctors and nurses, and the research posts its grants buy (R3b: city-paid jobs, EconomyManager.getResearchPayroll()) - cost a month at today's wages: the figure cityPayrollAt() mo... |
| 475 | 5 | `public static double cityPayrollAt(Game g, double floor)` | What the city's own staff - teachers, doctors and nurses, and the research posts its grants buy (R3b) - would cost a month once wages have walked to a real floor at `floor` (WG1): cityPayroll() plus what the staff's p... |
| 482 | 12 | `private static double staffPay(Game g, double[] wage)` | The city's staff's pay a month at `wage` a job type: the schools', the care's and the research posts', today's posts, at the fills the month's own sums use. |

### THE PROMISES, THE CLINIC AND THE SCHOOLS (lines 495-670)

| line | len | member | says |
|---:|---:|---|---|
| 509 | 4 | **type** `public record Promises(double pensionGap, double eiPastPremiums, double subsidies, double grants, double fo...` | What the promises cost the treasury in a month, net of what they collect: the pension's gap, the sectors kept alive, EI past its premiums, the students' grants and - since 0.7.43 - the food vouchers paid at the month'... |
| 511 | 1 | `public double total()` _(in PolicyPreview.Promises)_ |  |
| 515 | 5 | `public static Promises promises(Game g)` | ...this month's. |
| 534 | 3 | `public static double foodAssistanceAt(Game g, double share)` | What the food vouchers would have cost at the last sale at a dial of the caller's (0.7.43): each eligible household's voucher at that share of its baskets at the price that sale charged, up to the baskets it got - Hou... |
| 539 | 3 | `public static double foodAssistanceHouseholds(Game g)` | ...and the households a voucher would go to at that price, at any dial over 0. |
| 544 | 3 | `public static double foodAssistanceHouseholdsAt(Game g, double share)` | ...the same at a dial of the caller's (0.7.45): none at 0, every eligible household at any dial over it. |
| 549 | 3 | `public static double foodAssistanceBasketsAt(Game g, double share)` | ...and the baskets the vouchers would have paid for at it (0.7.45): foodAssistanceAt() over the price. |
| 554 | 3 | `public static double lastSalePrice(Game g)` | The price a basket was charged at the last sale, which the vouchers were struck at (Retail.getChargedPrice()). |
| 559 | 5 | `public static double careTreasuryShare(Game g)` | What the treasury paid towards care this month: the service's cost less the fees it collected, the funerals' and the health premium (the Health page's "the treasury's share"). |
| 566 | 3 | `public static double careWaiverCost(Game g, TaxPolicy policy)` | Cost of covering eligible patients at the proposed fee, on this month's places. |
| 570 | 3 | `public static double careWaiverCost(Game g, double feeScale, boolean waive)` |  |
| 575 | 5 | `public static double patientFeesAt(Game g, double feeScale)` | Patient fees at full service, with the city paying the waived portion (B13). |
| 582 | 5 | `public static double careTreasuryShareAt(Game g, double feeScale, double premiumRate)` | The treasury's share at full service on both sides of a fee or premium change. |
| 595 | 7 | `public static double schoolBurden(Game g, EducationType kind, double scale, double share)` | What a place on a course costs a family as a share of a month's wage at a tuition scale and a city share of the caller's: the fee at the scale, less the share, over the best wage somebody who could take the course ear... |
| 604 | 5 | `public static double farmlandOnRoll(Game g, TaxPolicy p)` | The fields' ground on the property roll under a policy (the farmland relief, T15): today's land price on the share the policy assesses. |
| 611 | 6 | `public static double farmlandForgone(Game g, TaxPolicy p)` | ...and the tax a month the relief forgoes on the rest of it, at the fields' own monthly rate. |
| 619 | 4 | `public static double eiTreasuryAt(Game g, double premiumRate, double benefitRate)` | What EI and the grants take from the treasury a month at a premium and a benefit rate of the caller's: the pool's bill at the rate and the grants, less the premiums off the wage bill. |
| 630 | 5 | `public static double promisesCostUnder(Game g, TaxPolicy p)` | What the promises the opening sets would cost the treasury a month under a policy, every dial of it together (UX23, Checks to settle 1): the pension's gap, EI past its premiums (promises()' rule, at the rate and premi... |
| 637 | 4 | `public static double promisesRaisedUnder(Game g, TaxPolicy p)` | ...and what the pension contribution and the EI premium raise for them off the wage bill under it. |
| 643 | 4 | `public static double pensionGapUnder(Game g, TaxPolicy p)` | The pension's gap under a policy: the pensions at its rate less the contributions at its rate off the wage bill - getPensionShortfall()'s rule (M3, M4). |
| 649 | 5 | `public static double pensionCoverageUnder(Game g, TaxPolicy p)` | ...and what the contributions cover of the pensions under it - getPensionCoverage()'s rule; 1 with nothing owed. |
| 665 | 5 | `public static double pensionerHasUnder(Game g, TaxPolicy after)` | What one pensioner household would have to spend under `after` (M11): the retired row, whose income is the pension bill, with the bill moved by what the dial's move would change it by at today's seniors - HouseholdBal... |

### THE FUND'S WITHDRAWAL (0.7.48, C2) (lines 671-716)

| line | len | member | says |
|---:|---:|---|---|
| 682 | 1 | **type** `public record Withdrawal(double due, double fromCash, double toSell, double unpaid, double yearOn)` | What the fund's withdrawal would pay the treasury next month at a dial of the caller's, on the fund as it stands: the due; what its cash would pay of it; the rest - over the default sold from its market book (toSell),... |
| 698 | 18 | `public static Withdrawal fundWithdrawalAt(Game g, double rate)` | ...struck as TreasuryFund.payTransfer() strikes it: the due at the rate's whole steps on the value after last month's toRaise (TreasuryFund.valueAfterToRaise(value)) and the idle cash (Game.fundIdleCash(), RB1, RB2) -... |

### ZONING (0.7.107, batch Z1; the project's spec-zoning.md 4) (lines 717-786)

| line | len | member | says |
|---:|---:|---|---|
| 741 | 2 | **type** `public record ZoneAt(String sector, double sizeSqFt, double usedSqFt, double heldSqFt, double priceShare, d...` | One zone under a zoning, on the land as it stands: its size and what its sector has built in it, square feet; what it holds of the free ground; its price share; the held ground at the going price; the price given up s... |
| 745 | 14 | `public static ZoneAt zoneAt(Game g, Zoning z, String sector)` | ...struck from LandManager.heldUnder() and the roll's rule: the relief is the zone's built ground (never more than the sector stands on) at the roll's price less the zone's, on the share the roll carries, at the secto... |
| 761 | 6 | `public static double zoningTaxChange(Game g, Zoning after)` | What a staged zoning would change in the property tax a month: every zone's relief at the city's own zoning less at the staged one's. |
| 775 | 2 | **type** `public record ForestAt(double protectedSqFt, double workingSqFt, double openSqFt, double freeForAnyone, dou...` | The forest law under a zoning, on the land as it stands: the protected, working and open forest and the ground free for anyone, square feet; the wood it keeps standing for ever and the wood that may be cut, cubic metr... |
| 779 | 7 | `public static ForestAt forestAt(Game g, Zoning z)` | ...struck by LandManager.groundUnder(). |

### THE RULE'S STRICTNESS (0.7.52) (lines 787-809)

| line | len | member | says |
|---:|---:|---|---|
| 799 | 1 | **type** `public record RuleAt(DebtManager.Strictness step, String aims, double onTarget, double advised)` | What the rule would do at one step of the strictness dial, at the city's target: the step; what it aims at, in words (DebtManager.aimWords(): "aims under 2.0%, at 1.0%", "acts only past 4.0% (or under 2.0%)"); the rat... |
| 802 | 7 | `public static RuleAt ruleAt(Game g, DebtManager.Strictness step)` | ...struck by DebtManager.ruleRate() and advisedPolicyRate() at that step; at the step in force, the rule's own to the bit. |

### THE LENDING RULES (HO4) (lines 810-853)

| line | len | member | says |
|---:|---:|---|---|
| 832 | 2 | **type** `public record Credit(double cardRate, double minimumShare, double down, boolean insured, double premium, do...` | cardRate: the card's rate a year for a holder who owes nothing (its own months owed add RISK_SLOPE, under the same cap); minimumShare: the share of a balance due each month at that rate; down: the smallest down paymen... |
| 840 | 13 | `public static Credit creditAt(Game g, CreditRules r)` | ...under these rules, at the policy rate in force. |

