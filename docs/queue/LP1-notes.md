# LP1 - Banks selling loans: notes

Builder: Claude (Opus), batch/LP1 from main 1d854c312 (0.9.302). Brief: QUEUE.md's LP1 row and LP1-R (the retention
dial, LP1's own line), docs/studies/spec-credit-housing.md 2.5, 2.8, 2.9, 3, 5 C5/C6, 6 item 4, 7.

## On main before the batch
Nothing sells: a household loan stays on the bank's book from its advance to its last payment or its write-off. The
study's packages.py is the only model of a sale. HO4's notes leave the retention dial to LP1 (LP1-R).

## The design (decided at the start, 12-08)
- **A package** is one month's contract of a kind (HomeContracts: one month, kind, posted rate, amortization), or one
  month's new card credit, sold to one buyer: a share `s` of the contract's dollars first lent. Its performing balance is
  s x the city's dollars lent on the contract x what a dollar first lent owes (`Contract.owes`): read off the loans
  themselves each month, never a parallel schedule.
- **The pass-through, a month** (after the home market's month, statement 43): the holder is paid the scheduled
  interest on its share's opening balance less servicing (0.25% a year mortgages, 2% cards) and the scheduled principal
  (the bank advances what an owner in arrears has not paid, as a servicer does; the arrears stay the bank's).
  ★ Loans that leave a contract (a default, an estate, a leaver, a trade, a spare) take the holder's share with them
  into the home market's pool of loans for sale, by kind: the holders' claim on the pool is paid its share of what
  the pool settles (principal, the insured claims, interest collected) and bears its share of what is written off.
  So an insured shortfall reaches the holder as the treasury's claim (the city bears it) and an uninsured one as a loss.
- **Cards** have no vintages (one balance a cell): a card package is a share of the card book, paid its share of the
  book's interest and repayments and bearing its share of the charge-offs, for 24 months (the study's 1b), then
  bought back at par. A mortgage package is bought back at par when its contract's five-year term ends (the study's
  "the balance renews off the pool").
- **The price** (packages.py part 1, to the cent): the cash flows at the buyer's yield: the fund at the city's curve
  (DebtManager.curve()) at the package's average life plus the kind's spread, abroad at the world curve plus it.
  ★ Spreads: insured 0.20% (CMB purchases 12-29 bp, S23), uninsured 1.00%, cards 1.50%. Insured priced as guaranteed
  (recovery 100%); uninsured at 75% recovered, cards 5% (the study's).
- **When it sells:** the month's new loans of each kind, `OFFER_SHARE` of them less what it keeps (`RETENTION`, the
  Policy dial, 5%; insured packages keep nothing), at par or better, or below par when its capital rule binds
  (`lendingGrowthLimit()` finite). ★ OFFER_SHARE 0.5: the study's "sells half" row, between Canada's insured pools
  (about a third of mortgages) and the US agency share (64%, S22).
- **Buyers:** the fund by its rule (insured packages within FUND_SHARE 10% of its value, from its own cash) and by the
  player's hand (an order, any kind); abroad the rest (a financial inflow; the interest an income outflow; the
  principal a financial outflow; its losses a valuation change), through ForeignAccounts. Households later (C5).
- **The catch:** laxity lambda = the share of the kind's new loans sold over the last 12 months (net of what is kept).
  Card and uninsured approvals widen by LAX_VOLUME x lambda (30%: the uninsured tier's GDS and TDS, the card access);
  the loans made default LAX_PD x lambda more (25%): the uninsured default rate x (1 + LAX_PD x the book's lambda,
  each contract's taken when it was lent), the card hazard the same on the card book's turnover-weighted lambda.
  ★ Not built: the price fall's x(1 + 4 lambda): the game's defaults come from owners' cash, with no price-fall term
  to multiply. Buyers (uninsured, cards) price on the last 24 months' default rate against the last 120: from a
  quarter over they buy less, linearly to none at half over (packages.py part 2). Insured buyers never stay away.
- **The bank's book:** a sale takes the sold balance off the household book (and its weight) at once, books the gain
  or loss on sale as income, and refreshBank deducts every live package's balance and market claim after. The bank's
  dividend rule already holds its capital at its target over its weighted book, so a bank that sells holds little:
  the study's CAPITAL_ROOM needs no rule here (★).

## What was built, by slice (each reviewed as a stranger's diff)
- **A (Sonnet):** `LoanPackage`'s dials, kinds and pure price, mirroring packages.py; PackageCheck 1 (all 25 of part 1's
  and 1b's prices within half a cent, first run) and 5's rule. Review: nothing changed.
- **B1 (Sonnet; stopped at its turn limit as its checks began, the checks run by me):** `LoanPackage.Book` (the
  pass-through read off `HomeContracts`, the home market's pool, the sale, the buyers' memory, lambda by kind and by
  contract), `HouseholdBalance.lentByContract`, `HomeMarket`'s month tallies by kind (intake, defaults, interest
  collected, written off), `Bank.sellPackage`/`passToHolders` and four income lines appended (PACKAGE_GAINS,
  SERVICING, PASSED_INTEREST, PASSED_LOSSES, saved at the end of the month lines), `refreshBank` less what is sold,
  the fund's `buyPackages`/`receivePackages`/hand order and `Game.fundBuyPackages`, `ForeignAccounts`' month tallies
  and the stock held abroad, `MoneyAudit`'s four abroad lines on the bond market's pattern, `CreditRules.RETENTION`.
  Review changed: ★ an insured package's holders bear no loss at all (the NHA MBS timely-payment guarantee): a
  shortfall the insurer does not pay (a destroyed home, a loan with no title) is the bank's as issuer, not the
  holders' (the slice passed it on); the fund's hand buys only where the bank sells at all (par or better, or the
  capital rule binding), not at any price; the book, the fund's package sums and abroad's are redenominated with the
  bank's (the slice left the book out of `Bank.redenominate`).
