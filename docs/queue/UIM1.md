# UIM1: the money pages

A combined batch, folded at the queue's merge (QM1, 2026-12-09; Jerus, 12-09: "yes small into one batch. see what that
does"). One batch for one session; each member's row stands below as QUEUE.md had it, and its own brief stays the detail.
It ships as UIM1: `ship.sh` deletes the UIM1 row, and every known-reds row of a member names UIM1 now, so it retires
with this batch. A follow-up in this area that passes the filter (`docs/contract.md`, section 1) is added to this brief
as a member, not queued as a row of its own. The links in the rows below are QUEUE.md's, from the repository's root.

- **What it is:** the interface and its checks: no model move, no ensemble (HO6 is a survey's statistic; no save change).
- **Order of work:** HO6 (the survey's figure), then HO7 (MoneyPagesCheck 17 and BankScreen), then KNC1 (MoneyPagesCheck's month reading).
- **Known reds now UIM1's:** 1 row: KNC1's MoneyPagesCheck.
- **Members:** KNC1, HO6, HO7.

## The members

### KNC1

Its brief: docs/queue/KNC1.md

> (after LQ2, before UX22) The central bank Money page keeps the nodes its content still needs: reproduce MoneyPagesCheck's 160 of 258 month reading, identify the actual node/scope and legitimate row changes, then mend the main cause with a caused retention section

### HO6

Its brief: [HO5 notes 3](docs/queue/HO5-notes.md)

> The debt survey's mortgages: DebtStatistics.amount and holding return 0 for Kind.MORTGAGE ("owner mortgages arrive with HO1"), and DebtStatisticsCheck asserts "owner mortgages await HO1", so Household money's debt survey says no family owes on a home while THEIR HOMES, below it, says they do. Read Household.homePositions() (balance by key, owners by cell) into the survey's amount and holding, with HO5's Owning as the cross-check; restate DebtStatisticsCheck's line. Model statistic, no save change

### HO7

Its brief: [HO5 notes 1](docs/queue/HO5-notes.md)

> Lending's books, pinned both ways and caused, not planted (REV-HO5's last look, three P3s): MoneyPagesCheck 17 pins `BankScreen.cardBookShows` and `mortgageBookShows` in both directions (a discharge alone draws the cards' card only; owners who owe nothing on their homes draw no mortgage card); its month of lending causes the default sale and the claim through a package-private HomeMarket hook or `HousingViewCheck.defaultSold`'s close, in place of the reflection on HomeMarket's flows and the hard-coded "homes default" key; "Homes behind" in the panel shows on `BankScreen.SOME_HOMES`, as "Homes sold in default this month" does, so a sliver no longer prints "0.0 · x%". Test and UI only, no save change
