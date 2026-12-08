<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-HO5-uboZVNdA -->
<!-- readiness: provisional -->
## changelog
### {next} — HO5, The home market and the household's books on the screens — 2026-12-08, ready, see docs/queue/HO5-notes.md
Household money gains THEIR HOMES under the families' debt: how many own and rent, what a home costs at the month's price,
how many years of a household's gross pay that is, the month's sales and how many months the homes for sale would take to
sell, who owns by stage of life against the share who would, what the owners owe against what their homes are worth, and
the owners who traded up or down. The Bank's Lending gains the families' two books under the borrowers, THE FAMILIES'
CARDS and THE FAMILIES' MORTGAGES: each book, its rate, what is late or behind, and the month's lending, repaying and
losses. Every figure comes from HousingView.homes(), REU1's view extended to the owners, the market and the bank's books,
and both pages keep their nodes and scroll across the month (KeptCheck 115). HousingViewCheck 11-13 pin each figure to
its getter on a city that causes it; MoneyPagesCheck 17 the books' words. UI only: the trace does not move.
## queued
| HO6 | The debt survey's mortgages: DebtStatistics.amount and holding return 0 for Kind.MORTGAGE ("owner mortgages arrive with HO1"), and DebtStatisticsCheck asserts "owner mortgages await HO1", so Household money's debt survey says no family owes on a home while THEIR HOMES, below it, says they do. Read Household.homePositions() (balance by key, owners by cell) into the survey's amount and holding, with HO5's Owning as the cross-check; restate DebtStatisticsCheck's line. Model statistic, no save change | [HO5 notes 3](docs/queue/HO5-notes.md) |
| HO7 | Lending's books, pinned both ways and caused, not planted (REV-HO5's last look, three P3s): MoneyPagesCheck 17 pins `BankScreen.cardBookShows` and `mortgageBookShows` in both directions (a discharge alone draws the cards' card only; owners who owe nothing on their homes draw no mortgage card); its month of lending causes the default sale and the claim through a package-private HomeMarket hook or `HousingViewCheck.defaultSold`'s close, in place of the reflection on HomeMarket's flows and the hard-coded "homes default" key; "Homes behind" in the panel shows on `BankScreen.SOME_HOMES`, as "Homes sold in default this month" does, so a sliver no longer prints "0.0 · x%". Test and UI only, no save change | [HO5 notes 1](docs/queue/HO5-notes.md) |
