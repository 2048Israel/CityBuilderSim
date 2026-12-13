# SCW1 - what a player sees wrong on a screen: notes

The batch's record beside its brief, `SCW1.md`: row 10 of the queue cut to 12
(Jerus, 2026-12-11, "Yes, cut it"), two parts, UIW1's five items and MFT1.
UIW1's brief also names SRP1; it is not in this row's five, so it is left
where it was. Every item was found on main (0.9.320) before it was mended;
none had been mended by a later batch.

## What was found, and where it began

- **FC2-N, "at NaN%".** `Game.Slices.passes` under a borrowing ban returns
  before the slice's rate is read, so a banned company's refusal kept
  `firstRate` at NaN and `consider()` printed it. The countdown's own twin in
  `OrderSearchCheck.investedByCount` had the same shape.
- **TXR1, four rates missing on Revenue.** `GovernmentScreen.rateOf` knew the
  seven taxes that are a share of something; fuel duty, port dues, capital
  gains tax and dividend tax fell through to a blank cell.
- **NZF1, "$0.00000000000000048".** `Game.payDividends` paid out whatever the
  till held when a dividend fell due. A till drawn down to a rounding residue
  (two ulps of the month's borrowing: one young town's Real Estate paid
  $1.8e-15 in month 18) paid it out, and the Investors page printed the
  figure in full, as `Formats.priceFigure` prints any figure under a dollar.
  The figure was true; the payment was not a dividend.
- **BSK1, "fed .00 of a basket".** `PolicyScreen.basketShare` printed a share
  under one with `%.2f`'s leading zero dropped, and a share under 0.005 as
  ".00". The orphans' row in the run read "got .17".
- **FRP1, crews and revenue but no picture.** `SectorPicture.blocks()` draws
  works that stand or are on site. A sector whose buildings are all retired
  but which still has workers and takings (Freight in the fixture: its
  terminal retired, ore still shipped) drew nothing and said only "has
  nothing standing."
- **MFT1, the version line over Quit at 1536 x 864.** The main menu over a
  city put its column at a fixed top and the version line at the foot. At
  that size the column ran past the line.

## What was built

- **FC2-N** (`Game.Slices.passes`, and the same line in `OrderSearchCheck`):
  under a ban the refusal's rate is the first slice asked, one its till pays
  for, at the rate its own risk costs it with no new debt
  (`credit.projectRate(sector, 0)`). `consider()` says "borrows" only when the
  order costs more than the till and borrowing is not blocked.
- **TXR1** (`GovernmentScreen.rateOf`): fuel duty in dollars a litre
  (`Money.unitPrice(chargedFuelDuty()) + "/L"`, or "none"), port dues as
  Policy writes them (`PolicyScreen.times`, or "none"), capital gains tax as
  its inclusion ("50% incl."), and dividend tax as `DIVIDEND_RATE_WORDS`,
  "per holder". Wide Revenue gives the rates 86 px, including the room
  needed for a per-litre duty with a three-letter currency sign.
- **NZF1** (`Game.payDividends`, `Sector`, `SectorBooks`): a company marks a
  residual amount only after the lender funds a specific invoice's shortfall
  and the full invoice is paid. A positive remainder within eight steps at
  the scale of that invoice stays in the till. Genuine cash and recalls
  are eligible for dividends at their full value. Investors reads what the
  company paid, including the Fund's share and excluding payments from shorts.
  Existing save records already carry the gross dividend in the cash-flow
  statement, which also supplies the corrected amount on load.
- **BSK1** (`PolicyScreen.basketShare`): "got every basket" at .995 and over,
  "got no basket" for nothing, "got almost no basket" for a share under
  .005, otherwise "got 0.58 of a basket", zero kept.
- **FRP1** (`SectorPicture.emptyWords`): a sector with no building standing
  or on site, but with at least half a worker or any takings this month,
  says "has no building of its own standing, so no works to draw: 1,234
  workers work for it, and it took in <the month's takings> this month (its books show
  it)." Both figures are the model's (`getWorkers()`,
  `statement().revenue`, printed through `IndustryView.money`).
- **MFT1** (`UserInterface`'s main menu, `place` and `tightenMenu`): the
  version moves into the left margin if the column reaches the footer.
  The column keeps its full spacing at 1536 x 864 and fits the window
  independently of the version on shorter windows.

## Calls taken

- ★ **TXR1's four forms are the ones Policy uses** for the same dials, so a
  player reads one figure in two places. Dividend tax has no single rate (it
  is each holder's own), so its cell says so in words rather than carry a
  figure that is not the tax.
- ★ **BSK1 in words at the ends.** "got almost no basket" for a share under
  half a hundredth, never ".00" or "0.00": the share is real, two places
  would round it to nothing. A longer phrase ("got under 0.01 of a basket")
  was cut by the row's width in a city of millions, which PanelPagesCheck
  showed.
- ★ **FRP1 says why, and draws no picture.** Drawing a block for crews with
  no building would need works with no template on the card, and the money
  form's invariants (every block a building's) re-proved for it. The card
  states the condition and the two figures; the books carry the rest.
- ★ **MFT1 uses the left margin.** The label has room between the window's
  left edge and the column. At 1920 x 1080 it fits under the column as before.
- ★ **NZF1 mended at its source.** The brief's "never round away a real
  value" ruled out a format fix. The invoice and the loan's shortfall give
  the expected zero after paying. The telltale small balance is tracked at
  that debit, separate from money received afterward.
- **FC2-N's rate is the till's.** Under a ban no slice borrows, so the rate
  a refusal can honestly name is the one it would pay with no new debt.
  `CreditCheck` exercises the advisor's entire refusal with that rate.

## Checks

The fault assertions were red on main and green here. The equal-sized real
receipt and the full-HD layout also pass on main as controls. No harness was added.

- `CreditCheck` causes a banned order to carry at prime and fail at its own
  cash-only rate. The advisor's actual refusal says 28.00%; main wrote NaN%.
- `BooksPanelCheck` posts collections against all four levies and reads their
  rows. Wide Revenue fits the full CAD duty per litre.
- `BooksPanelCheck` stages an invoice funded by a mortgage and checks its
  residue stays in the till, Investors says $0, and a recall of the same
  amount from an exactly emptied till still pays. A dividend split between
  the Fund and other holders shows the full company payment in Investors.
- `PanelPagesCheck` 11: the orphans' row says what they got as the model
  has it, and four literals (0, .58, .003, 1).
- `SectorPictureCheck` 9 (new section): Freight's buildings retired, ore
  shipped for a month: nothing standing or on site, workers and takings,
  no picture, and the card names both figures.
- `LaunchNoteCheck` 9: the version clears Quit at 1536 x 864, 1366 x 768,
  1366 x 690 and 1366 x 625, keeps the mockups' layout at 1920 x 1080,
  and clears Quit on return to 1536 x 864.

### Review and desk findings (December 12)

REV-SCW1's four P1s are covered above. `target/scw1-review-named.txt` holds
the green BooksPanelCheck, AlertsCheck, FirstHourCheck, NeedsBarCheck and
InboxCheck from the first review run. `target/scw1-review-green.txt` holds
the rerun with CreditCheck, LaunchNoteCheck and the amended NeedsBarCheck.
The before run is `target/scw1-review-red.txt`, from a scratch worktree on
`dceca0dc5` plus the new harnesses and the declarations they compile against.

- DS-FIRST #5: the tour's final stop says Done before Space and explains
  the speed arrows. The optional Borrow advice says when it applies.
  `FirstHourCheck` checks both phrases.
- DS-FIRST #13: the influenza alert reads the wave's share of the workforce
  and links to Services: Health. An ordinary outbreak can still link to
  building care, including during the wave. The letter names the calendar
  and a positive modeled toll below half a person. `AlertsCheck` holds each.
- DS-SCREENS #1 and #17: confirmations keep keyboard focus and return it on
  close. A letter without a destination has no action button. The main menu
  and Letters checks in `LaunchNoteCheck` exercise Shift+Tab, Esc and a
  technology letter alongside a letter with a destination.
- DS-SCREENS #3 is left for a separate change. It needs the actual scheduled
  principal installments in the Finances landing, debt list and year filter,
  and the console's reading, plus checks across those views.

Default LongPlaytest passed on `ed439b3dc` and `dceca0dc5`. Both finished
at month 2,405. Before the review mends, SCW1 ended with 4,077,101 people,
$18.7T cash and $346.7B GDP/month, against 6,289,853 people, $5.8T cash and
$485.1B GDP/month on main. Logs are `target/scw1-trace-ed439b3dc.log` and
`target/scw1-trace-dceca0dc5.log`. The review-directed ensemble uses the mends.
The fixed `816c9ff76` trace matches `dceca0dc5` through month 2,405. Their
only log differences are timings and console timestamps. Both end at
6,289,853 people, $5.8T cash, $485.1B monthly GDP, and 2,524,766 jobs.
The fixed trace is kept in `target/scw1-trace-816c9ff76.log`.

The box completed all 80 review runs of `816c9ff76` against the then current
0.9.320 baseline. All ten M1 and F1 rows passed, with zero failed money
months and zero findings across the five policies. AUTO2 reached 40,000
people at median month 758, ended with median population 6,420,677 and had
median annual inflation of 2.65%. Each matches the baseline. The first
run's score and baseline are in `target/ensemble/SCW1-pre-SCT1`.

The seven named harnesses passed on the merged FG1 base (`target/scw1-final-named.txt`).
They were LaunchNoteCheck, PanelPagesCheck, BooksPanelCheck, CreditCheck,
SupplierCreditCheck, OrderSearchCheck and SectorPictureCheck. The gate box
yielded its run to the SCT1 dry run, and the checks passed on the laptop.
After the menu's padding was kept through CSS and hover (`b307c1ec9`),
`--fast` and LaunchNoteCheck passed again (`target/scw1-menu-fast.txt`,
`target/scw1-menu-check.txt`). The map generation and Stale passed with
zero firm findings.

The changed test sections measured 1.60 s for menu resizes and overlap reads,
1.76 s for confirmations and letters, 0.40 s for the four levy rows, 0.42 s for
the dividend cases and 0.16 s for Freight's next month. About 4.4 s total.
`target/scw1-review-fast.txt` and `target/scw1-review-timing.txt` are green.

Main's PTW1 and SCT1 arrived while the first ensemble waited on the box.
Merging main `97870b40e` keeps SCT1's chain checks as section 9 and Freight's
FRP1 check as section 10 in SectorPictureCheck. Both passed on the box.
`target/scw1-merged-fast.txt` has zero firm Stale findings.
`target/scw1-merged-suite.txt` records only the two existing KAN1 Lending
foot-scroll reds, with the same assertions as SCT1's gate on main.

### Delta review

- Deposit interest still reaches the till and the books in full. The portion
  earned by the invoice residue stays with that residue. The mortgage fixture
  credits interest through the month's allocation step. Before the mend the
  company paid 4.44089209850063 × 10⁻¹⁹ thousand and its holders received
  it. Afterward the company pays zero, every class of holder receives zero,
  and the till retains the credited interest. The equal-sized genuine
  recall still pays out in full.
- The expanded Order book reads the company's gross dividend from the same
  closed books as the per-share figure. The fixture opens the fold and
  distinguishes what the company paid from the part households and foreign
  holders received.
- The influenza alert's detail names 8.8% of the workforce off sick with the
  wave and 33.0% off sick from all causes. Its 30.0% and 50.0% thresholds, trend
  and dismissal read the all-cause series.
- The tutorial says Done resumes a city that was running. A city that was
  paused still gets the Space instruction. The clock check reads both final
  cards and checks the clock after Done.

The failures are in `target/scw1-delta-red-{BooksPanelCheck,FirstHourCheck,AlertsCheck}.log`.
The corresponding `scw1-delta-green-*.log` files are green, as are NeedsBarCheck
and `target/scw1-delta-fast.txt`. The expanded dividend cases took 0.525 s
in the full named run. Allow three more seconds for the alert detail and
two tutorial card reads.

The merged box ensemble at `e1e82f2c7` against the published 0.9.324 baseline
completed 80/80. Across five policies M1 is zero failed money months and zero
unread, and F1 is zero findings. AUTO2 medians match the baseline at 6,397,245
final people, 2.58% annual inflation, and month 758 to 40,000. The box returned
its logs and score to `target/ensemble/SCW1`.

After the delta mends, the default LongPlaytest at `013aa453a` matches main
`97870b40e` apart from timings and console timestamps. Both passed and ended
at month 2,405 with 3,805,288 people, $3.8T cash, $256.9B monthly GDP, and
1,495,568 jobs. See `target/scw1-trace-013aa453a.log` and
`target/scw1-trace-97870b40e.log`. The merged 80 remains the batch baseline.

### Dry run and ReloadCheck

The December 13 dry run of branch `ffedf21e8` on main `97870b40e` stopped
on ReloadCheck 3d. Its kept log is in
`C:/Users/Jerus/AppData/Local/Temp/cbs-kept-SCW1/cbs-gate-SCW1-AEQEuwDt`.
The two fixture assertions found zero of the planted share records. All 194
live and loaded share fields at the caused checkpoint already agreed.

The fixture gave the share arrays two synthetic dividends while leaving the
closed accounts at their played amounts. SCW1's restore reads the company's
gross payout from the matching closed accounts, so it replaced the dividend
slot in the fixture's live setup before the save. Every ownership quantity
survived. The fixture now supplies distinct gross amounts in those two
accounts, with the corresponding opening cash, and supplies smaller,
distinct holder amounts in the legacy share-array slot. This exercises the
gross amount taken from the books and all seven saved share figures. The
other books and every reload and money assertion run as before.

ReloadCheck passed by name. Both fixture assertions found one planted record
in each month, and all 194 share fields at the caused point matched again.
`target/scw1-reload-green.log` holds the results. The fast check has zero firm
Stale findings. This amend changes only the test and its documentation.
The LongPlaytest trace and ensemble recorded above still apply.

## Pictures

The 20 window PNGs are under `Documents/Civic Ledger/trailer-pictures/SCW1`,
before and after at both 1536 x 864 and 1920 x 1080. Both sides use FG1 main
`dceca0dc5` and scratch cities. The menu and Investors pairs were recaptured
after the review mends. Revenue, Household money and Freight's cards use the
original captures, from `b307c1ec9`.

- Main menu over a city. The version line clears Quit at 1536 x 864. The
  full-HD pair is byte-identical.
- Revenue, with receipts staged in the four levy rows on both sides.
- Household money, with the orphans' basket row brought into view.
- Real Estate Investors, scrolled to the dividend per share. The same
  mortgage-funded invoice left a rounding residue of `2.22045e-16`
  thousands on each tree. Main paid it out, and SCW1 paid zero.
- Freight's month without its own buildings, with 145 workers and $1.16M
  in takings on both sides. The Industry card now names them.

FC2-N is proved by the credit and order-search fixtures.

## For the manual

- Revenue's tax table now gives every tax a rate: fuel duty in dollars a
  litre, port dues as Policy writes them, capital gains tax as its
  inclusion, dividend tax "per holder".
- A business whose till holds only a rounding residue pays no dividend that
  month.
- People's orphans row: "got 0.58 of a basket", "got almost no basket",
  "got no basket", "got every basket".
- A sector with workers and takings but no building of its own says so on
  its Industry card in place of a picture.
- The main menu fits small windows: down to 1366 x 690 Quit stays clear of
  the version line.

## Hand-over to Codex (12-12)

Jerus, 11:17: Claude over budget, the batch moves to Codex (the
orchestrator's mail, 11:27). Branch `batch/SCW1`, this worktree.

**Done.** All six mends and their checks are committed (6401b82f7,
38a974097): the code is meant to be final. `./batch-check.sh --fast` on
38a974097: exit 0 (compile, maps, Stale 0 firm, tree). The maps regenerated
by that run are committed with this hand-over. The notes above are whole
except "Seconds added" and "Pictures".

**Measured on 38a974097** (laptop, the box gating FG1): CreditCheck,
SupplierCreditCheck and OrderSearchCheck all OK, the two FC2-N assertions
included. SectorPictureCheck ran 27 min with no line past its header and was
stopped at the hand-over, by its ids: no verdict yet. LaunchNoteCheck,
PanelPagesCheck and BooksPanelCheck were green on the earlier commit
(target/named1.txt) apart from the reds 38a974097 mends: the menu at
1366 x 700 (now the third stage, sizes 1366 x 768 and 1366 x 690), the
stocked town's missing levy rows (now the page's own `rateOf`), and "got
under 0.01 of a basket" cut (now "got almost no basket"). Not yet run on
38a974097. Red before: each new assertion fails on main's code (FC2-N NaN;
TXR1 blank cells; NZF1 the Real Estate residue; BSK1 "got .17"; FRP1 "has
nothing standing."; MFT1 Quit over "0.9.320" at 1536 x 864).

**Half-done.** Nothing in the source. The pictures are set up, not taken:
- `C:/Users/Jerus/scratch-scw1-before` is a spare worktree of main at
  0c8d51dbd (CAP1, 0.9.321), compiled (`mvn -q -o compile`). If main moves,
  check it out at the new main and compile again: the pair is taken on one
  main, after the last merge. Remove it (`git worktree remove`) at the end.
- `C:/Users/Jerus/scratch-scw1-pics/src/ham/citybuildersim/ScwMenu.java`,
  a driver for both trees through `LaunchNoteBench`'s public calls. It founds
  a city on a scratch folder, opens the main menu over it and writes
  `<PREFIX>-city-menu-1536x864.png` and `-1920x1080.png`. Args: OUT PREFIX.
  Compile it with javac against the tree's `target/classes` plus
  `target/classpath.txt`, then run it with the earth and world options.

**Next three steps.**
1. Merge origin/main (CAP1 touches Game, ui/UserInterface and
   ui/LaunchNoteBench, not the same lines as far as read). Run `--fast`,
   then `./batch-check.sh LaunchNoteCheck PanelPagesCheck BooksPanelCheck
   CreditCheck OrderSearchCheck SectorPictureCheck` in the background. Write
   the seconds that SectorPictureCheck 9 (one month of the freight fixture)
   and LaunchNoteCheck 9 (four resizes) add into "Seconds added" and the
   ship file's `suite:` line, with what they replace, if anything.
2. Pictures, scratch cities only, into `Documents/Civic Ledger/
   trailer-pictures/SCW1`: the menu (ScwMenu, before and after), then
   `ui.PagePictures playtest <month> 0 OUT government-revenue people
   sectors-<slug>-investors`, with `-Dpictures.sector=<SimpleName>`, at
   `-Dpictures.width=1536 -Dpictures.height=864` and at the default 1920.
   FC2-N, NZF1 and FRP1 need conditions that a played city rarely holds, so
   say in the notes which pictures show them. Their fixtures are the proof.
3. Write `docs/queue/SCW1-ship.md` (draft below) and check it with
   `sh tools/known-reds.sh SCW1 docs/queue/SCW1-ship.md`. Push it
   provisional, then run `sh tools/pick.sh origin/main HEAD`: ALL is
   expected (Game, SectorPicture). Mail "SCW1 mends at <commit>". After the
   review's SHIP, run the ensemble (NZF1 withholds dust dividends, so the
   trace may move). Then ask "SCW1 dry run?", and after it, ready.

**Calls taken:** the ★ list above. The FRP1 card is in words; MFT1 fits in
three stages; NZF1 is mended at its source with 0.7.17's floor.
`consider()`'s "borrows" wording under a ban is not asserted.

Draft changelog paragraph for the ship file:
`### 0.9.325 — SCW1, what a player sees wrong on a screen — 2026-12-12, ready, see docs/queue/SCW1-notes.md`
Six things a page printed wrong. Under a borrowing ban, a refused
investment said "at NaN%"; it now names the rate the business's own till
would pay. Revenue's tax table gives every tax a rate: fuel duty a litre,
port dues and the capital gains inclusion as Policy writes them, and
dividend tax "per holder". A business whose till holds only a rounding
residue pays no dividend that month, so Investors no longer prints
"$0.00000000000000048". The orphans' row says "got 0.58 of a basket", "got
almost no basket" or "got no basket", never ".00". A sector with workers and
takings but no building of its own says so on its Industry card instead of
drawing nothing. The main menu over a city fits small windows: down to
1366 x 690, Quit stays clear of the version line.
`## cost`, rise and content 0 yardsticks: the month gains one comparison a
company in payDividends and one rate read under a ban, and no new simulation.
