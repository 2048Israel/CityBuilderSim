# BKH1 — the bank's stance holds across its minimum

Builder: Codex (GPT-6.1-Sol), bus BKH1, branch `batch/BKH1`, starting at
`149f4ad1a` (main 0.9.236). Brief: `docs/queue/BKH1.md`.

## Reality and the proposed rule

[12 U.S.C. 1831o(e)(2)](https://uscode.house.gov/us/usc/119-118/t12/s1831o/)
requires an undercapitalized bank to submit a capital restoration plan.
[12 CFR 324.404(a), (g), (h)(1)(ii)](https://www.ecfr.gov/current/title-12/chapter-III/subchapter-B/part-324/subpart-H/section-324.404)
gives the plan a continuing life: revised capital calculations do not by themselves
require another plan; the approved plan remains in force pending an approved
amendment; its controlling companies' guarantee expires after the supervisor
finds four consecutive calendar quarters of adequate capital.
[12 CFR 324.405(a)(2)](https://www.ecfr.gov/current/title-12/chapter-III/subchapter-B/part-324/subpart-H/section-324.405)
applies the undercapitalization restrictions immediately upon notice.

★ The intended game counterpart is a restoration hold, entered on the first
under-minimum close, released after twelve consecutive adequate monthly closes.
This is an explicit monthly abstraction of the guarantee's four-quarter period,
not a claim that the regulation freezes the published statutory capital category.
Equity and both capital requirements remain unsmoothed. A renewed shortfall
resets the adequate-month count; screen and preview reads never advance it.

## Source and reproduction

The initial source matches the brief's cause: `payoutStance()` computes a fresh
classification at every read, rather than being struck once per month.
`wantsPreferred()` independently repeats the raw minimum comparison. The current
source has no `payoutShareOfProfit()`; its payout reader is `dividendDue()`, which
uses room over the live target directly. `PolicyPreview.realDepositAt()` reads
the bank's pure deposit-rate preview and has no capital-stance write.

The BKH1-trace helper has its own detached worktree at the starting main commit.
It owns the actual Danzik and alternate-equity reproduction and the close-order
trace; its report and the final decision will be recorded here.

## Checks

- Initial `./batch-check.sh --fast`: compile OK, maps regenerated with no diff,
  Stale zero firm findings, tree zero changed. Log: `target/BKH1-fast-initial.txt`.
- Every local JVM start, including Where lookups, is guarded by an immediately
  preceding committed-memory reading below 85%; process IDs are captured.

## For the manual

The bank's capital restoration status is a monthly decision. A temporary rise
above minimum does not end its plan; sustained adequate capital does. The bank's
actual equity and minimum remain visible separately.

## Left for Jerus

Nothing so far. BKH1 builds no queued sibling or manual changes.
