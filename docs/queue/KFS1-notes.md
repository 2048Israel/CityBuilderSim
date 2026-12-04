# KFS1: Kept and Sankey premises a moved city leaves uncaused

Builder: Claude (Opus), headless, started by the orchestrator 2026-12-03 20:50.
Branch `batch/KFS1`, cut from main `ca6bf1842` (0.9.270, HCT1's merge).
The brief is QUEUE.md's KFS1 row; HCT1's dry run found the reds
(`docs/queue/HCT1-notes.md`, "KFS1: the dry run's three Kept findings" and
"KFS1(c)"). Interface and harness only: no model change, no save change.

## What was found

HCT1 moved the played city, and four premises the city had supplied by
chance stopped holding. Each is now caused by a fixture through the game's
own paths. No bound is widened and no assertion is dropped.

**(a) The bond book's size: KeptCheck, "bond 3505's book, its levels opened adds to the page"**
(344 lines, then 317). `pageReshapedCaused` measures the closed page for an
`opens` choice from `previousSize`, the size the previous choice drew, which
was a month earlier (`month(g)` runs between the two choices). The month
changes the book's own lines, so the comparison set last month's closed book
against this month's open one. `Choice` already has a `baseline` hand for this
case: it closes the tested fold in the same month before the strict
adds-to-page comparison. Its precedent is the income note at
`KeptCheck.java:3590`. The fix is one line: the bond book's "levels opened"
choice gets the baseline `financesFold("bond:levels", false)`. The law,
`grown > closedSize`, is unchanged.

**(b) The chart's panes: KeptCheck, "a door to the debt card" / "a door to the
forces card: the redraw and the next equal a page built new"** (the kept chip
lights "own", the fresh chip "left"). The own-pane rule has hysteresis
(UX23-C's review, P3). A line splits off below `OWN_PANE_SHARE` (a third) and
rejoins only at `OWN_PANE_REJOIN` (.4). Its memory, `TimeChart.apartKeys`, was
a field of the chart's node. A chart made new for the same key started with
none, so it joined a line between a third and .4 that the kept chart held
apart. This is the cause the brief gives, confirmed in the source.

★ **The call: the memory moves to the chart's session setup, not the series
alone, and Kept's law stays as it is.**

- `ChartModel.Setup` is already where the game keeps "the chart the player
  left" by key for the session: its window, the player's places, the index,
  the hidden lines and the picker. Its own javadoc says a chart made new (the
  page drawn afresh, the screen left and come back to, a small chart opened
  full size) "finds its setup by its key and is the chart the player left".
- With the pane memory on the node, the game broke that promise. A player who
  left a screen and came back could see a line jump from its own pane onto the
  shared axis, with nothing in the data changed. The Kept red is that defect,
  seen by the bench.
- Held in the setup, a chart made new lays its panes as the one the player
  left. A redraw still equals a page built new, with no exception, so Kept's
  law does not change and no stranger's review is owed for it. Threading does
  not move: the setup is read and written on the FX thread only, as its other
  fields are.
- I did not choose "from the series alone". A hysteresis is path-dependent by
  definition. A rule with no memory reproduces it only by replaying the lay
  over past windows month by month. `layFrame()` runs at every paint of every
  chart, so that would cost about K lays per paint. It would also change the
  panes every screen draws today, and it would still forget a pan or a zoom.
  The setup keeps the behaviour the review asked for and costs nothing.
- Nor did I choose "state the law a redraw keeps". That would write into
  Kept's law an exception for the very defect a player sees.

The details:

- A small chart and its full-size twin share a key but not their shown lines,
  because a big chart leaves out the lines the legend hides. Each keeps its own
  memory: `Setup.apart(boolean main)`.
- A keyless chart builds a `Setup` of its own, so its memory stays its own, as
  before.
- When another city is opened (`ChartModel.windowsBackOnRange()`), the memory
  goes with the windows. It was laid on the other city's months, so the new
  city's charts lay as at the start of the session.
- ChartCheck section 15 proves it with a new fixture,
  `ChartBench.screenShareMadeNew`. A keyed chart splits a line off under the
  third. A chart made new for the key, with the line now between the third and
  OWN_PANE_REJOIN, keeps the pane. A chart of a key never laid joins it:
  `[2, 2, 1]`. Shown red by mutation: with main's `TimeChart` put back, the same
  fixture gives `[2, 1, 1]` and the assertion FAILs.

**(c) The Sankey's two signs: SankeyCheck, "the young town ran months with a deficit and months with a
surplus"** (6 and 0). Section 3 counted `ForeignAccounts.balance()` over 24
played months and caused neither sign. It now causes both through the policy
rate, a lever the player has.

- For the first half the city pays over the world by `CapitalFlows.MAX_SPREAD`
  (`worldRate() + countryPremium() + MAX_SPREAD`, capped at
  `MAX_POLICY_RATE`). Hot money arrives, a surplus; the precedent is
  LongPlaytest's "a city paying over the world".
- For the second half the rate falls to `MIN_POLICY_RATE`. That money leaves
  and savers send theirs abroad, a deficit.
- The rate goes back to what it was afterwards, for the city of millions and
  sections 4 and 5.
- This is the real economics of carry money: a rate over the world's draws
  capital in, and a cut sends it out.
- Two new assertions name the cause: "...the surplus caused: paying over the
  world drew hot money in ($Xk) and a month closed in surplus (n)" and
  "...the deficit caused: the rate at its floor, that money left ($Yk) and a
  month closed in deficit (n)".
- The original assertion is unchanged. Every closing band, width, foot and
  tone law still runs on every month, now on both signs.

An earlier draft cut the rate to its floor first and raised it second. It got
2 deficits in the first half, but these were the town's own trade deficits,
not the rate's: the floor drew nothing out, because the town held no hot
money. Reordered, every sample in each half has its half's sign.

## The trace: unchanged, by the compiled classes

There is no model change. Main's classes (`target/main-control`, a detached
worktree at `ca6bf1842`) and the branch's (`213d0e911`, every source change; since
then only the notes, the known reds and a merge of UX27) were compiled from source and
compared with `diff -rq`. 25 class files differ:

- the harnesses: KeptCheck and its nested classes, SankeyCheck and
  SankeyCheck$Tally, ChartCheck and ChartCheck$1;
- the bench and the interface: `ui/ChartBench`, `ui/ChartBench$Read`,
  `ui/TimeChart`;
- `ChartModel` and `ChartModel$Setup`.

Every other class is byte-identical, LongPlaytest and Game included.
ChartModel's changed members, `Setup.apart` and `windowsBackOnRange`, are
reached only from `ui.TimeChart` and `ui.HistoryScreen` (grep:
`ChartModel.Setup|setup(|windowsBackOnRange` outside ChartModel is the
interface and ChartCheck alone). The headless playtest builds no interface,
so its trace is byte for byte main's, and no 80 is owed.

## Found in passing: FDR1, queued

To find a surplus lever, I had a helper trace `balance()`'s terms. It found
that a loan taken abroad between presses never reaches the financial account.
`Game.handleForeignLogic` adds the loan to `foreignDebtRaisedThisMonth`. The
top of `nextMonth()` zeroes that counter before the strike reads it, so
MoneyAudit's "+ city ForeignDebtRaised" is always zero. This is the flaw the
comment at `Game.java` ~20963 records for the domestic counter, which
`treasuryRaised` mended on 2026-09-18.

A probe confirmed it (`target/kfs1-probe`, not committed). The probe city was
at month 26, and the loan was ask 50,000, 43,164.55 local:

- The foreign debt rose by the full loan, but `financialIn` did not move, and
  the line read 0.00.
- The cash shows only as a jump in the audit's opening pool (`before` 45,295.27
  against the prior `after` of 2,130.72). Nothing reads that jump.
- The loan's interest is audited and its principal is not.
- Money is still conserved, because the cash is in `before`.

This is a real defect in the balance of payments, a model one, so it is
queued as FDR1 in the ship file and not built here.

## Shared pieces (other batches in KeptCheck and the chart)

- KeptCheck: one `Choice` in section 60's bond market gains the baseline
  argument. No shared method is changed.
- `ChartModel.Setup` gains `apart(boolean main)`, added beside its other
  fields. `windowsBackOnRange()` also clears it.
- `ui/TimeChart`: `layFrame()` reads and writes `setup.apart(main)` in place of
  the node's field. This holds for every chart, and it is the change (b) asks
  for.
- `ui/ChartBench` gains `screenShareMadeNew`, beside `screenShareAsMonthsLand`.
- No change to KeptBench, ui/Kept or ui/Pieces.

## The checks

- ChartCheck, here: green. The new assertion reads `[2, 2, 1]`.
- SankeyCheck, here: green. Months 20 to 45: 4 with a deficit, 3 with a
  surplus. Paying over the world drew $355,516k in, and 3 months closed in
  surplus. At the floor $328,094k left, and 4 months closed in deficit.
- Main's control on the gate box (KeptCheck, SankeyCheck, ChartCheck at
  `ca6bf1842`, 0.9.270, from a detached worktree; exit 3, known reds only)
  reproduces all four with HCT1's figures:
  - "bond 3505's book, its levels opened adds to the page (344 lines, then
    317)" FAIL. Bond 3506 passes at 289 then 317.
  - The two doors' "the redraw and the next equal a page built new" FAIL.
  - "the young town ran months with a deficit and months with a surplus ...
    (6 and 0)" FAIL.
  - Nothing else: KeptCheck's last line is "3 FAILED", and ChartCheck is
    green.
- The branch on the gate box (the same three harnesses at `ef9222b4e`,
  main 0.9.271 merged): exit 0, every assertion green, KeptCheck whole.
  - Bond 3505's book reads 300 lines closed in the same month, then 317
    open. The book itself shrank from 344 to 300 over the month, which is the
    cross-month premise the old comparison borrowed. Bond 3506 reads 300 then
    317.
  - Both doors are OK.
  - Sankey: 4 deficits and 3 surpluses, with the same figures as the laptop.
  - Logs: `target/kfs1-KeptCheck-box.log` and `target/kfs1-SankeyCheck-box.log`,
    not committed.
- The four KFS1 rows are taken out of `docs/notes/known-reds.txt`.
- The pick, `sh tools/pick.sh origin/main HEAD`: 24 harnesses (BankCheck
  BorrowScreenCheck ChartCheck ChartFitCheck ForeignDebtCheck FrameCheck
  HistoryCheck HousingChoiceCheck KeptCheck KeptTimingCheck LongPlaytest
  MapCheck MoneyPagesCheck MoneyWordsCheck NewUnitCheck PlaytestFixCheck
  ReadPathCheck ResearchViewCheck SankeyCheck SaveFileCheck StepsCheck
  TimingCheck ToastCheck UiSteadyCheck). Review line: "not needed - no money,
  saves or threading in the diff". The pick is not ALL, so no dry run is owed.
  Every picked harness is green (exit 0, or 3 on main's known reds alone).
  Dry runs and ensembles back to back displaced the whole pick on the box
  four times, so it ran as sets:
  - On the gate box: KeptCheck, SankeyCheck and ChartCheck, exit 0, above.
  - On the laptop, from a detached worktree at `ef9222b4e`: the other
    nineteen, with BridgeMapCheck by substring. Exit 3: only MoneyPagesCheck's
    four Partners lines, UX22's known reds. MapCheck's seven timing
    assertions are soft.
  - LongPlaytest, green, and BankCheck with CentralBankCheck and
    YoungBankCheck by substring, green, on the laptop at `7accc7ad5`, which
    has the same source. All of these commits carry every source change and
    UX27's merge.
    LongPlaytest and BankCheck do not use the played-city fixtures that are
    tuned to the box.
  - `./batch-check.sh --fast` is green.

## For the manual

A chart keeps a line in its own pane when the player leaves the screen and
comes back, or opens the chart full size. Before, a line moving between a
third and four tenths as far as the line it left could jump back onto the
shared axis when the page was drawn afresh. Opening another city clears that
memory, as it already resets the charts' windows. (The manual itself is not
this batch's.)
