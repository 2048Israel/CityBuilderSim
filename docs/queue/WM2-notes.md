# WM2 — the same-month margin call

Builder WM2 on `batch/WM2`, starting at `62a04e49b` (0.9.249).
Requirement: QUEUE WM2 and WM1 notes, sections 1–8.

## Reality and finding

The Eurosystem revalues collateral daily; when the value after haircuts no
longer covers outstanding credit, it calls the margin that day. Civic Ledger's
monthly step should therefore call a fall in month m during month m.
Sources: [ECB collateral manual, sections 11.1–11.4](https://www.ecb.europa.eu/pub/pdf/other/ecb.collateralmanagementeurosystemcreditoperations_202603.en.pdf),
[monetary-policy guideline, Article 140](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX%3A02014O0060-20250616).
The model already permits an unpayable call to remain owed; this batch changes
when that call is made.

## Calls

★ Keep the currency's first audit before its repricing. Re-settle after the
late reprices, then strike the money and households audits again. The required
bit equality concerns every foreign/city-edge component: a window repayment
is domestic monetary destruction, so its MONEY line must change, while it
cannot change what the currency read as the month's balance of payments.

The independent mechanism trace is delegated to WM2-mechanism in a detached
worktree. Builder keeps placement, diff review, records, checks and commits.

## Checks

Initial `--fast` and main reproduction are in progress. No conservation,
money, save, or Kept assertion is weakened. Data paths point to main's
earth-2.bin and world-1.bin; fixtures use scratch folders.

## For the manual

The central bank calls a shortfall in eligible collateral in the month the
collateral falls. If reserves cannot repay it, the unpaid amount remains owed.
