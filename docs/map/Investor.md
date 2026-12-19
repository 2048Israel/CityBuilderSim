# Investor.java - 49 lines · 7 methods · 0 constants · model

`ham/citybuildersim/Investor.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Whoever is paying for a building.
> 
> Before this existed, processBuildOrder() ended in `cash -= totalCost` - the
> city paid for everything, and that one line was the only thing in the whole
> build path that cared who was buying. Materials, the construction queue and
> addStack() are all indifferent. So making businesses build their own premises
> is a matter of naming the payer, not of duplicating the build path.

**Used by (21):** [BankFailureCheck](BankFailureCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BuildCardCheck](BuildCardCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessInvestment](BusinessInvestment.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CurrencyCheck](CurrencyCheck.md), [ER1Check](ER1Check.md), [FittingCheck](FittingCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [Forestry](Forestry.md), [Game](Game.md), [HousingMarketCheck](HousingMarketCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [OilCheck](OilCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [ReformPayments](ReformPayments.md), [ResearchCheck](ResearchCheck.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 38 | **type** `public interface Investor` | Whoever is paying for a building. |
| 14 | 1 | `String getName()` |  |
| 16 | 1 | `double getCash()` |  |
| 19 | 1 | `void spend(double amount)` | Take the money. |
| 22 | 3 | `default void spendAfterFundingShortfall(double amount)` | Pay an invoice just funded by borrowing precisely its shortfall. |
| 34 | 1 | `boolean canBorrow(double amount)` | Whether this investor can raise `amount` beyond its cash. |
| 37 | 1 | `void borrow(double amount, int month)` | Raise `amount` on credit. |
| 46 | 3 | `default void receive(double amount)` | Money coming the other way - selling a plot back to the city when the business scraps a building it can no longer afford to hold. |

