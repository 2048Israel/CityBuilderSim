# ReformPayments.java - 270 lines · 15 methods · 0 constants · model

`ham/citybuildersim/ReformPayments.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Payments at currency units that exposed the issue floor and the shortfall tolerances.

**Uses:** [PriceIndex](PriceIndex.md) (14), [Game](Game.md) (13), [Rollover](Rollover.md) (4), [Denomination](Denomination.md) (3), [DenominationCheck](DenominationCheck.md) (2), [FittingCheck](FittingCheck.md) (2), [Debt](Debt.md) (2), [AuctionCheck](AuctionCheck.md) (2), [TimeSkipReport](TimeSkipReport.md) (2), [Buyback](Buyback.md) (2), [GameFiles](GameFiles.md) (1), [ShortTermTBill](ShortTermTBill.md) (1), [DebtQuote](DebtQuote.md) (1), [Auction](Auction.md) (1), [BuybackCheck](BuybackCheck.md) (1), [LongTermBond](LongTermBond.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [Founding](Founding.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [Equipment](Equipment.md) (1), [MoneyText](MoneyText.md) (1), [Investor](Investor.md) (1)

**Used by (1):** [DenominationCheck](DenominationCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 251 | `private final String sector` |  |
| 252 | `private double cash` |  |
| 253 | `private double shortfall` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 260 | **type** `final class ReformPayments` | Payments at currency units that exposed the issue floor and the shortfall tolerances. |
| 13 | 1 | `private ReformPayments()` |  |
| 15 | 6 | `static void check()` |  |
| 22 | 6 | `private static Game found(String label)` |  |
| 29 | 46 | `private static void rollover()` |  |
| 76 | 43 | `private static void buyback()` |  |
| 120 | 53 | `private static void bakery()` |  |
| 175 | 62 | `static void priceBasket(Game city, Game comparison)` | Keep the existing save fixture's real observations and control the following price changes. |
| 238 | 5 | `private static double[] scaled(double[] values, double scale)` |  |
| 245 | 3 | `private static void money(String label, double actual, double expected, double unit)` | Compare actual and expected local money at the equivalent precision in founding money. |
| 250 | 20 | **type** `private static final class CashOnlyPayer implements Investor` | An investor with no credit line, recording the actual amount the construction action asks to borrow. |
| 255 | 1 | `private CashOnlyPayer(String sector)` _(in ReformPayments.CashOnlyPayer)_ |  |
| 257 | 1 | `public String getName()` _(in ReformPayments.CashOnlyPayer)_ |  |
| 258 | 1 | `public double getCash()` _(in ReformPayments.CashOnlyPayer)_ |  |
| 259 | 1 | `public void spend(double amount)` _(in ReformPayments.CashOnlyPayer)_ |  |
| 261 | 4 | `public boolean canBorrow(double amount)` _(in ReformPayments.CashOnlyPayer)_ |  |
| 266 | 3 | `public void borrow(double amount, int month)` _(in ReformPayments.CashOnlyPayer)_ |  |

