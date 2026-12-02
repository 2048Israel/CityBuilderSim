# WM2 — the same-month margin call

Builder WM2 on `batch/WM2`, starting at `62a04e49b` (0.9.249).
Requirement: QUEUE WM2 and WM1 notes, sections 1–8.

## Reality and finding

The Eurosystem revalues collateral daily; when the value after haircuts no
longer covers outstanding credit, it calls the margin that day. Civic Ledger's
monthly foreign settle should therefore call a foreign reprice in month m during m.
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

★ Place the extra settle after `handOnExpectations()`: foreign revaluation and
solvency, then the CPI's first-rate flip and the expectation-driven curve, have
all run. Keep `bank.settleForeignFunding()` out of it: it would create a new
foreign borrowing after the currency consumed its audit. No second interest
bill and no second call to `foreign.takeMonth()`.

★ Preserve the separate callable-history control. `recordMonth()` later adds
the rate's rounded point to history and can move a callable's collateral.
WM2's queued scope is the foreign settle; this distinct later reprice remains
judged under WM1's own-settle law and called at the next settle. No history
preview or ordering change is introduced or claimed by this batch.

★ Retain `ownersWipedAbroadThisMonth` until both strikes have read it. Clearing
it after the first would lose a resolution's foreign valuation in the second.
The rescue fixture issues and finances real foreign shares if needed, takes a
real bank loss between presses, then resolves the bank while its old shares
still have a positive quote. Both audits must retain the valuation and its
no-cash counterpart; the following month must not repeat it.

★ Keep every WM1 unlawful-lending, missed-call and principal-write-off law.
The new settle pays the peg's excess, so the four missed-call/write-off fixtures
use WM1's existing later callable-history fall to cause an actual remaining
claim. Their assertions are unchanged. The real-month bad lender now corrupts
settle index 2, the third and final one, preserving its original last-settle
premise. Call counters sum all three observed settles. The first branch run
showed nine obsolete fixture failures, all from the now-paid peg claim; the
mended BankRulesCheck passed before the additional rescue coverage.

The mechanism trace was delegated to a foreground helper after the MemWatch
request stayed queued; the request later started, and that helper was narrowed
to a read-only diff/fixture review. Neither ran a JVM. Builder keeps placement,
diff review, records, checks and commits.

## Checks

Initial `--fast`: exit 0, compile 78 s, maps, Stale and tree green.
Main model `62a04e49b`, regression harness `1efffdca0`: all old BankRulesCheck
assertions green, exactly the three new WM2 timing assertions red. In the
unchanged peg fixture, month **6** closes after two settles with principal
**1037.849299754513**, repriced cap **389.766393787152**, deferred **0**.
Month **7** first opens on that principal against **384.958503477494** and
repays **652.890796277019**, deferring **0**. One month-6 measure:
**0.113485 s**. The runner used the laptop (box occupied by DM5), 76% committed;
logs `target/WM2-main-red.txt`, `target/checks/BankRulesCheck.log`.

No conservation, money, save, or Kept assertion is weakened. Data paths point to main's
earth-2.bin and world-1.bin; fixtures use scratch folders.
No saved field, format, key, restore path or enum order changes. Existing
BankRulesCheck's native/missing-key save checks remain intact; the named
save/load/continuation checks and gate supply the old-save regression coverage.

## For the manual

The central bank calls a shortfall caused by the month's foreign repricing in
that month. If reserves cannot repay it, the unpaid amount remains owed.
