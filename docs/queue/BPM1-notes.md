# BPM1 notes: the bank's purchased bond premiums carried

Builder: Claude (Opus), headless, batch/BPM1 cut from origin/main 2bff65900 (0.9.224). Brief: `docs/queue/BPM1.md`.

## 1. The holders, as main has them (mapped before any code)

Each holder's own discount on a line lives on `Debt` (`bankDiscount`, `householdDiscount`, `centralBankDiscount`,
`firmDiscount`, `worldDiscount`), saved with the piece through Gson (`DataSave` key `debts`).

| holder | carried at | a purchase at a premium (price over face) | a discount | at maturity / sale / buyback |
|---|---|---|---|---|
| the commercial bank | face (`cityBook`) less its unearned discount (`unearnedDiscount`, a liability, re-derived at every refresh from `DebtManager.bankUnearnedDiscount()`, the sum of each line's `bankDiscount`) | **lost to equity the month it buys**: the auction's settle floors `bankDiscount` at nothing (`Debt.settled()`), so `Game.restrikeBankDiscount()` books the premium past its own discount to `discountRestruck`; the desk (`Bank.takePaperOntoTheBook()`) floors the unearned it takes at nothing and books `face - seller's discount - price` to `paperGains`, so it also books a *gain* when it buys below the seller's carried figure; buying back from the central bank the same (`buyPaperFromCentralBank()`) | carried, accreted **straight-line** (`Debt.accretionOf()`: own / remaining months), into interest income (`Bank.takeDiscount()`: `interestEarned`, `discountAccreted`) | the remainder accretes in the last month; a sale or buyback books price less (face less the slice's discount) to `paperGains` / `buybackGains`; ten floors at nothing in `Bank` and five in `Debt` keep the discount from going under |
| the central bank | face (`paperHeld`) | its month's loss, `paperGains += face - price` (`CentralBank.buyPaper()`), into `monthProfit()` (the remittance, or `lossCarried`) | its month's gain, the same line | QT sale: `price - face`; principal and buyback at face. Its `centralBankDiscount` on the line accretes but is booked nowhere |
| households | face (`HouseholdBalance`: paper at face, its market value face x `paperRatio`) | the price paid: their own discount takes `max(0, own + face - cash)` (`Debt.takeAtSettle()`), booked nowhere | the same field, accreted, booked nowhere (read by the estate custody, HT1) | coupons are investment income, principal at face, a desk sale at face x ratio |
| firms | face (`OutwardInvestment.paper` by sector) | as the households' (`Game.firmsTakeTheirShare()`) | booked nowhere | sold at face x ratio |
| the world | face (`CapitalFlows.paper`) | as the households' (`Game.worldTakesItsShare()`) | booked nowhere (`MoneyAudit`: "inside the principal, a simplification") | the desk buys it at each line's market value |
| the treasury (the issuer) | its liability at carrying value (`Debt.carryingValue`), the **effective-interest method** (`Debt.amortise()`, `effectiveRateOf()` by bisection on the schedule owed) | the proceeds, premium included, re-solving one blended rate at a reopening (`Debt.reopen()`) | the same | carrying closes to nothing in the last month; a buyback scales it |

So the defect is the bank's alone among the holders that keep a capital: its discount is carried and earned over the life,
its premium is lost the day it buys. The central bank marks both ways at purchase (symmetric, no floor); the households, firms
and world carry at face and keep no equity bridge; the treasury's book already uses the interest method.

## 2. The real law (checked; cited)

- **A premium or discount is a yield adjustment over the life, by the interest method.** The OCC's *Bank Accounting Advisory
  Series* (August 2026), topic 1A, question 16: "Premiums and discounts generally should be accounted for as adjustments to
  the yield of the security. ASC 310-20-35-18 generally requires institutions to follow the interest method when amortizing a
  premium or accreting a discount on a security. A premium must be amortized, and a discount must be accreted, from the date
  of purchase to the maturity date, not an earlier call date, unless the security meets one of the exceptions described in
  question 17." (p. 8; read from the PDF itself, `target/occ/baas.txt` on the build machine.)
- **The exceptions, question 17:** prepayments (ASC 310-20-35-26, for MBS-like pools: the city's lines do not prepay, so it
  does not arise), and calls (ASC 310-20-35-33): a premium on a security "callable at fixed prices and on preset dates" is
  amortized "to the next call date", the amount "by which the amortized cost exceeds the amount repayable at the next call
  date". The OCC's example: bought at 110, callable at 107, the 3 to the call date and the remaining 7 over the rest of the
  life if it is not called. The city's callable lines are callable whole at 100 from their first call month (`LongTermBond`,
  CD4), so the whole premium goes to the first call month, and at once on paper already callable. A discount accretes to
  maturity either way.
- **Straight-line against the interest method.** The interest method (a level yield on the carrying amount) is the rule;
  another method is allowed only where "the results obtained are not materially different" (ASC 835-30-35-4). At the
  premiums the played city reaches (1.8 to 2.5 times face on reopenings of lines first sold at the peak, ASH2's replays),
  straight-line is materially different: on a twenty-year line at a 27% coupon bought at a 9% yield (about 2.6 times face),
  straight-line books about 7% on the carrying amount in the first year and about 17% in the last; the interest method books
  9% every month. The same holds for main's discounts (a 5% line bought at a 10% yield: straight-line 12.5% in its first year).
- **Held to maturity against available for sale.** At amortized cost (HTM) a market move lands nowhere, neither in earnings
  nor in capital, until the security is sold; available for sale is carried at fair value with the unrealized gain or loss in
  other comprehensive income, outside earnings until sold (the OCC series, 1A question 1: AFS "recorded at fair value. Any
  change in fair value ... is recorded as an unrealized holding gain or loss in other comprehensive income ... excluded from
  earnings until the security is sold"). The bank's book of city paper is held to maturity as ever (`Bank.paperSaleGain()`:
  "nothing here marks the rest of the book to the market"); the window prices its collateral at market apart
  (`Bank.setGovernmentCollateral`). Neither treatment books a loss on the day a bond is bought at its market price.
