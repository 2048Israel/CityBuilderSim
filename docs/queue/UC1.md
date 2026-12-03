# UC1 - a binding card cap rations credit (queued by HO4, 2026-12-03)

Found by REV-HO4, the stranger's review of HO4. HO4 made the card's rate cap a Policy
lever (`CreditRules.Dial.CARD_RATE_CAP`, 6% to 60%, 35% by default).

## What the game does

- `Household.cardRate()` charges the bank's price for a holder, capped:
  `min(cap, base + Bank.CARD_SPREAD + HouseholdBalance.RISK_SLOPE x months of income owed)`.
- `Household.cardAccess()` (Household.java, about line 189) and `Bank.cardAccess()` still
  lend to the same share of every pay tier, whatever the cap. The only limits are
  `CARD_BOTTOM_ACCESS` or `CARD_OTHER_ACCESS`, and the charge-off shut-out.
- So a cap under the bank's own price does one thing: the bank keeps lending to everyone
  at a rate it would not choose. At a 6% cap it lends to the riskiest holders below
  their expected loss.

## What the real world does

A usury ceiling that binds rations credit. Lenders stop lending to the borrowers they
can no longer price, the riskier first.

- Rigbi, "The Effects of Usury Laws: Evidence from the Online Loan Market", *Review of
  Economics and Statistics* 95(4), 2013. Online loans had been held under state caps
  that bound; when the caps were lifted, riskier borrowers were funded more often.
- Benmelech and Moskowitz, "The Political Economy of Financial Regulation: Evidence
  from U.S. State Usury Laws in the 19th Century", *Journal of Finance* 65(3), 2010.
  Binding state usury laws cut lending and economic activity. Smaller, riskier
  borrowers lost the most.
- Cuesta and Sepulveda, "Price Regulation in Credit Markets: A Trade-off between
  Consumer Protection and Credit Access" (working paper, SSRN). Chile lowered its
  interest-rate cap in 2013. Lending fell, and the loss was concentrated among the
  riskiest borrowers.

## To build

- The bank's card access falls where its price for a borrower is over the cap. A tier,
  or a cell's share of it, whose price `base + CARD_SPREAD + RISK_SLOPE x months` is over
  the cap is offered no new card and no new draws. Balances already lent run off at the
  cap.
- The figure for who is shut out (a share by tier, or the cell's own months of debt) is
  the batch's call, with its recommendation.
- `PolicyPreview.creditAt` and `CreditRulesPane`'s card line say who the cap shuts out.
- **Checks:**
  - `CardCheck`: a section where the cap is moved under the price of the bottom tier,
    then the top tier. Access falls, by the constant.
  - The month conserves money with the cap moved.
  - Each check shown red by mutation.
- **The trace:** a deep debtor's price can pass 35% today (`RISK_SLOPE`), so the default
  cap may already bind for some holders. If the month at the defaults moves, an
  ensemble is owed.
- **Files:** `Bank` (`cardAccess`), `Household` (`cardAccess`, `cardRate`),
  `HouseholdBalance`, `PolicyPreview`, `ui/CreditRulesPane`, `CardCheck`.
