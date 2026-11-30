# WM1 - the window's margin call is judged when it can be made: notes

Built by Claude (WM1, headless, started by the orchestrator) on `batch/WM1`, cut from origin/main `ede9a6184` (0.9.226), origin/main
`4bda8ecc3` (0.9.227), `ddbe3a946` (0.9.228), `ca3527fc8` (0.9.229), `126953b8a` (0.9.230), `29afb5583` (0.9.232) and `4a915970b` (0.9.234) merged. The brief is `docs/queue/WM1.md` and the orchestrator's widening (2026-11-29): every cause of a
reprice after the month's last settle, not the peg's break alone. Line numbers are 0.9.227's.

## 1. What can move the cap after the last settle, and why the rule covers each

The cap is `Bank.windowCreditLimit()` (Bank.java:3620): `windowCollateral()` (3596: business loans x0.70, family loans x0.15, the bank's
city paper at `DebtManager.bankCollateralValue()` (2604) x0.95) times `WINDOW_LIMIT`. The window is settled twice a month in
`Game.nextMonth`, at 14957 and at 15176, and the money audit is struck at 15179. The statements after 15176 that can move it:

| statement | what it moves in the cap | seen |
|---|---|---|
| 15254 `foreign.repriceCurrency()` | a peg or gold break unties the dial (`isTied`, `ruleHoldsTheDial`): the curve's path | ASH4 m148; ZERO_HOT seed 15 m82 (the baseline's own) |
| 15301 `debtManager.revalueForeign()` | the foreign debt's D$ principal in `getPricedDebt()`: both spreads and the curve; its other moneys' crosses too | BPM1 m286 and m213; ASH4-A m2366 |
| 15312 `checkForeignSolvency()` to `defaultOnForeignDebt()` | foreign principal written off: the cap goes up | no run |
| 15325 `priceIndex.takeMonth()` | a linker's index ratio, if the bank holds one; and, once, the `hasRate()` flip that takes the path from `expectedPath` to `ruledPath` under the autopilot | no run |
| 15417 `recordMonth()` | the month's `getRate()` joins the history, so `rateVolatility()` (21626) and a callable's value, if the bank holds one | BankRulesCheck's rate rise |

Nothing else after 15176 writes a term of the cap: the sector and family books, the allowances, the dials, the domestic faces, GDP, tax
and the overdraft are all written before it. `settleForeignFunding`, `MoneyAudit.strike`, `foreign.takeMonth`, `handTheWorldToTheD`, the
partner tally, the map and the autosave write none of it. An Explore agent traced it and I checked the five rows' lines.

**The rule covers every row, and any row added later.** `advancesToBank` and `windowDeferred` are written by `settleWindow`,
`advanceToBank`, `repayFromBank` and `chargeWindow` (called in a month only at 14956, 14957 and 15176; no press calls them), and by
`restore`, `reset` and `redenominate`. So from the last settle to the audit the loan cannot move and only the cap can. The window now is
judged against the cap read at that settle, which no later reprice reaches, whatever the statement. Should a faulty lender lend after it
all the same, that is judged against the collateral as it stands (section 2, REV-WM1's item 1).

**The fast rise, put right.** ASH4-A's m2366 to m2372 was read as a fast rise of the rate. The dial moves before the settle, so its rise is in
the cap already. Replayed with fx and the dollar debt as columns (section 5), the months over are exactly the months the D$
weakened (2366, 2367, 2368, 2370, 2372); in 2369 and 2371 it strengthened and the window stood under its cap. US$1,038,700 of dollar
principal was outstanding. So it is 15301 again, the rise in the dial only making the cap bind. This is read off the columns, not
shown by undoing the one statement, so the fixture for a rate rise uses the row that does move with it (15417, a callable).

## 2. What was built

- **`CentralBank.windowProbeForTest`**, a package-private `WindowProbe`, null outside a harness: told as a settle opens and as it closes, and
  of each advance as it is posted (`issueWindowAdvance`, the one place that makes one). Nothing is read for it, so a game plays the same (section 4).
- **`LongPlaytest.WindowWatch`**: each settle as it is struck. What stood, the cap read beside the lender from the bank's own books (never
  from the lender's capacity, which is what is audited), what it left lent and owed, the reserves left, and any principal that moved with
  no line to show for it. `run()` attaches it before its first month, so `main` (the ensemble's AUTO2) and `runPlayer` (its other policies)
  are watched, as is every harness that plays by `run()`.
- **`auditWindowSettle`**, called by `auditBankFunding` for each settle of the month. The window left inside the cap its settle read (CBK3's
  label, unchanged); a call not met and not owed, `the window's margin call was neither met nor owed`; `...deferred while reserves could
  pay it`; `the window's principal moved with no advance and no repayment`. The month's end is judged against the cap the
  window was last struck under while it stands as that left it; grown past it by a cent, or written up by one, with no advance to show for it,
  against the collateral as it stands too (`answersTo`).
- **`auditWindowAdvance`**: each advance outside a settle is judged on the cap read as it was lent, with main's cent and no tolerance of size. The
  settle that takes it back, or a repayment, is no cover for it; a fall after it is no breach of it. The model's lender makes none.
- Three counters are printed at the end of a run: months closed over the repriced collateral, calls, and what they took and left.
- A window nobody watched is judged as main judged it, against its collateral as it stands.

## 3. Calls

- ★ **The probe is in `CentralBank`, not `Game`.** Both settles go through it, and BPM1 held `Game.java`.
- ★ **The cap is read beside the lender.** `getWindowCapacity()` would judge the lender by its own answer (mutation M6: 3 reds).
- ★ **An advance answers to the cap of its own moment (REV-WM1, first look item 1 and both items of the second).** The settle's cap is no cover
  for what is lent after it: settle cap 100, loan 50, a reprice to 40, a faulty advance of 5 stood inside the settle's 100 and was let by. The
  first mend read the lines at the next settle or the audit, so it flagged an advance lent lawfully before the fall and, its tolerance being
  relative, let by $0.25k lent past a fallen cap on a window of $950bn. The watch is now told of each advance as it is made, reads the cap there and
  then, and keeps each as made, so no difference of totals is taken and main's cent stands at any size.
- ★ **The principal is followed to the audit and across the months.** A shortfall "met" by forgiving it would pass a check that looks only
  at the settle that follows. `drift()` reads the principal against the month's two lines. Within a `run()` the whole span is covered; each
  `run()` re-attaches, so between two calls nothing is read, and only a load or a reform can move the window there.
- ★ **The call is what stood past the collateral at the settle's opening.** A bank that wants less repays more than its call, and that is not a call.
- ★ **The finding's label is CBK3's, unchanged**, so the known-reds row and the ensembles' history read on. The other three are new and only
  a misbehaving lender raises them.
- **Not loosened.** A window lent past its own settle's cap is still flagged, and one main's month-end reading would have let by (its cap rose
  after) is flagged now too (BankRulesCheck 3g, with `lentIntoAFall` for the headroom). What is no longer flagged is a window lent inside its cap whose collateral then fell, and
  there the next settle must show the call met or owed (3h). The month-end check stays for a window that grew after its last settle with no advance to show for it.
- `evidence()` in BankRulesCheck (a hand-run probe of one autosave) and GoldStandardCheck:1200 (a city with no reprice in the month)
  still read the live cap. Left as they are.

## 4. The trace does not move; the 80-run ensemble on the mended head

The orchestrator's call on REV-WM1's item 2 (F1's baseline counts are an allowance): one 80-run ensemble on the mended head, so its F1 counts
become the next allowance. **Verdict: PASS, hard 10/10, 24 of 26 criteria, changed verdicts none, 80 of 80 runs** (label WM1, classes of `d8a0b53d6`, box,
Java 21.0.13, against `docs/ensemble/0.9.228.md`; `docs/ensemble/WM1.md` is its baseline and becomes the version's at the merge). It is the second: the
first, on `d5056f6ef` before REV-WM1's second look, gave the same verdict and the same CSVs. It gave way to two gates and resumed on its own snapshot.

- **F1 is 0/16 in every policy, 0 of 80 runs**: no finding of any kind. 0.9.228 had 2/16 in ZERO_HOT (seed 3 from m204, seed 15 at m82), both this
  line. Nothing is left to name.
- **The trace equals 0.9.228's in all 78 other columns on all 80 CSVs** (MKR1's, c0b10ccb4, whose source is 0.9.228's): 78 of 80 byte for byte, and
  ZERO_HOT seeds 3 and 15 differ in `findings_new`, `findings_distinct` and `finding` alone. This is the proof that WM1 is audit-only; seed 15's m82,
  the peg break, is in it.
- Before that, on the box: WM1's `LongPlaytest` and `CentralBank` on BPM1's `7a2453013` (0.9.227's source), AUTO2, ZERO_SLACK, ZERO_HOT, SHOCK and HIGH of seeds 3
  and 4, each against BPM1's own CSV: all ten equal in all 78 other columns. ASH4-A's `427263b27` with WM1, AUTO2 seed 4: equal to ASH4-A-2's CSV
  in all 78, the finding gone.

## 5. The runs the brief named

Over the repriced cap at the month's end, from the extra columns; each was a finding on main's audit and is none on WM1's.

| run | months over | by |
|---|---|---|
| BPM1, AUTO2 seed 4 | 286 to 290 | 0.0038, 0.045, 0.046, 0.088, 0.160 |
| BPM1, ZERO_HOT seed 3 | 213, 214, 218 to 221 | 0.11 to 0.55 |
| ASH4-A, AUTO2 seed 4 | 2366, 2367, 2368, 2370, 2372 | 35 to 577 |
| the 80 runs, ZERO_HOT seed 15 | 82 | 0.9.228's finding, gone; every other column equal |
| the 80 runs, ZERO_HOT seed 3 | 204 and nine more | 0.9.228's finding, gone; every other column equal |

The BPM1 rows are the months and sizes its notes traced (0.003753 and 0.136235). Nothing was owed past any of them (deferred 0 at each
following month's end), and no settle of the three runs raised a finding, so each call was met or owed to the cent.

## 6. The checks

- **BankRulesCheck: 0 failures**, on the branch and on the merge (about 85 s). Sections 3f to 3h, each on its own scratch city.
  3f: the peg's break at m6 (struck at 1,038.77 under 1,038.77, 390.03 at the close; m7 repaid 653.80); the same with the reserves short (repaid
  255.60, owed 398.20, reserves 0); the dollar debt's revaluation at m18 (11,330.55 under 11,330.55, 11,160.78 at the close; m19 repaid
  144.93); a rate rise through a callable (10,380.60, 8,497.24; m19 repaid 1,872.33). Each: undone alone, the cause puts the cap back to the
  bit; main's reading flags the month and WM1's does not; the next settle's call is met or owed to the cent; the money is exact; it is counted.
  3g: half a cent past is inside and two cents past is flagged; a window lent past its settle's cap though the month's end covers it; lent after
  the settle; a real month whose last settle lends $100k past; and `lentIntoAFall`, on a settle that lends half its cap: the cap fallen under the
  loan and to just over it, with 5% of the cap lent after the fall; lent and repaid; lent before the settle that takes it back; the deferred
  tranche counted as funded again. Each stands inside the settle's cap (red without the mend). Its controls are the same advance by the model's
  own lender inside the cap of its moment: the cap falling before the settle that calls it, falling after the last settle (main's audit flags it), and risen past
  its settle's. `lentAtScale`: a window of $950bn, whose tolerance is 0.95: 0.25 lent past a fallen cap, lent and repaid, counted as funded out of what
  was owed, written up, written up and repaid, a finding each, and two controls that say nothing. **Run against f6e96ec3e's audit, 8 of these are red.** 3h: lent straight back, put off with the reserves there, written off between
  the months, written off after the last settle: a finding each, and each month's end is inside its cap, so main's audit let it by.
- **Twenty-four mutations**, each run on the twice-mended head, all red: main's audit 25 reds; the settles unjudged 10, the first unjudged 7; SPARED
  removed 1; WRITTEN_OFF at the settle removed 1, at the audit 1; MISSED removed 1; LENT_PAST at the settle removed 3; the month-end check removed 22,
  said twice 2; the cap read from the lender at a settle 3, at an advance 7; the window as struck judged as repriced too 11; grown or written up
  judged by the struck cap alone 4, the growth unread 2, read to the relative tolerance 1, the write-up unread 1, to the tolerance 1; an advance unflagged 7,
  untold 6, flagged to the tolerance 2, judged on the cap of the settle before it 7, striking nothing 3, a settle's own judged apart 2.
- `--fast` exit 0 on the merge. One at a time on the merge: BankRulesCheck, BankCheck, YoungBankCheck, SaveFileCheck, SaveSlotCheck, ReloadCheck,
  ReplayCheck, DeterminismCheck, GroundSkipCheck (exit 3, known red only), GovernmentPlayerCheck, CentralBankStatementCheck,
  CentralBankPaceCheck, GoldStandardCheck, CurrencyRegimeCheck, ForeignDebtCheck, BondPremiumCheck, EnsembleCheck and CreditCrunchCheck: green. LongPlaytest reached m2327 with
  no finding said and was cut by its 1,740 s limit on the loaded laptop (eight builders; not a red of the code); AUTO2 seeds 3 and 4 ran
  its 2,400 months to the end on the box, and a 150-month run prints the new summary line. The gate runs the whole suite.
- The pick against origin/main is 110 harnesses of 274, not ALL, and `review needed - money: CentralBank.java`. CentralBankCheck takes about 70 minutes
  here and is left to the gate: the settles' code has two null tests more.

## 7. Records this makes untrue

- The known-reds row `LongPlaytest | the window lent beyond eligible collateral after haircuts | WM1` is retired by WM1's own id at the gate.
- 0.9.224 to 0.9.228's F1 rows each held this line in some policy (0.9.228: ZERO_HOT 2/16, seeds 3 and 15; 0.9.227: that and 1/16 in the other four).
  WM1's baseline reads 0/16 in each, so a new finding in a policy fails F1 again. `tools/ensemble/score.py` is untouched, by the orchestrator's call.

## 8. The same-month call, queued as WM2

The reprice reads the struck audit (`foreign.takeMonth(lastMoneyAudit)`, 15193), so it cannot go before the last settle as it stands. It can be
made by settling once more after 15312 and striking the audit again: a window repaid crosses no edge of the city (it moves between the bank's
reserves and the central bank's advance), so the second strike should read the same month. That is argued, not shown. It moves every trace,
because a bank that repays this month draws the next month's deposits otherwise, and needs the ensemble.

## 9. For the manual

Nothing. The game plays as it did; what changed is how the playtest judges it.
