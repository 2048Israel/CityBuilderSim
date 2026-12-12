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
  "per holder".
- **NZF1** (`Game.payDividends`): a partial payment at or below the share
  floor times the share count counts as roundoff only within eight
  floating-point steps of zero at the scale of the month's premises spending.
  The residue stays in the till. Real small dividends still pay out and
  the Investors page reads the actual payment.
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
  column is fitted between a top of at least `MENU_TOP_LEAST` and the
  version line, in three stages, each only when the last was not enough.
  The gaps close (12 to 4 between buttons, 30 to 8 under the strapline),
  then the buttons give up spare height and some vertical padding, then
  the version line can come down from 36 to 8 px off the foot. At 1920 x
  1080 the menu's before and after PNGs have the same SHA-256.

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
- ★ **MFT1 fits in stages, gaps first.** The mockups' spacing is kept
  wherever it fits, so the 1920 x 1080 menu is unchanged; the faces shrink
  only after the gaps are closed, and the version line moves only when the
  faces alone leave too little room.
- ★ **NZF1 mended at its source.** The brief's "never round away a real
  value" ruled out a format fix; the payment was the fault. The floor is
  the one the year's dividend per share already used. The partial-payment
  and eight-step spending bounds distinguish the rounding residue from a
  genuine small payment below the floor.
- **FC2-N's rate is the till's.** Under a ban no slice borrows, so the rate
  a refusal can honestly name is the one it would pay with no new debt.
  The wording change in `consider()` (no "borrows" under a ban) is not
  asserted.

## Checks

Each new assertion was red on main and green here; no harness added.

- `CreditCheck`, "what a banned refusal names (SCW1, FC2-N)": a banned order
  of three shops, a till of two, through the side-effect-free `sliceFor` at
  no profit: the rate is a figure and equals the till's rate.
- `BooksPanelCheck` 3 (revenue rows): each of the four levies says its dial
  in its rate cell as Policy states it, read through the page's own
  `rateOf` (the stocked town draws only the rows a month collected).
- `BooksPanelCheck` 5 (Investors): two decimal receipts that cover a bill
  leave a rounding residue when the bill is subtracted. At the payout the
  residue stays in Real Estate's till and the dividend per share says $0.
  A genuine small payment below the share floor pays out in full and is
  visible on the same page. The earlier decimal-pattern check also caught
  valid small exchange quotes and was dropped.
- `PanelPagesCheck` 11: the orphans' row says what they got as the model
  has it, and four literals (0, .58, .003, 1).
- `SectorPictureCheck` 9 (new section): Freight's buildings retired, ore
  shipped for a month: nothing standing or on site, workers and takings,
  no picture, and the card names both figures.
- `LaunchNoteCheck` 9: nothing over Quit at 1536 x 864, 1366 x 768 and
  1366 x 690 (gaps closed below the mockups' at the last two), the mockups'
  gap back at 1920 x 1080, and nothing over Quit on return to 1536 x 864.

The seven named harnesses passed on the merged FG1 base (`target/scw1-final-named.txt`).
They were LaunchNoteCheck, PanelPagesCheck, BooksPanelCheck, CreditCheck,
SupplierCreditCheck, OrderSearchCheck and SectorPictureCheck. The gate box
yielded its run to the SCT1 dry run, and the checks passed on the laptop.
After the menu's padding was kept through CSS and hover (`b307c1ec9`),
`--fast` and LaunchNoteCheck passed again (`target/scw1-menu-fast.txt`,
`target/scw1-menu-check.txt`). The map generation and Stale passed with
zero firm findings.

Measured additions on the laptop were 1.36 s for four menu resizes and
overlap reads, 0.41 s for the two dividend cases, and 0.16 s for retiring
Freight's buildings and playing the next month. About 1.9 s total, with no
new harness and no existing fixture removed.

## Pictures

The 20 window PNGs are under `Documents/Civic Ledger/trailer-pictures/SCW1`,
before and after at both 1536 x 864 and 1920 x 1080. Both sides use FG1 main
`dceca0dc5` and scratch cities. The after code is `b307c1ec9`.

- Main menu over a city. The version line clears Quit at 1536 x 864. The
  full-HD pair is byte-identical.
- Revenue, with receipts staged in the four levy rows on both sides.
- Household money, with the orphans' basket row brought into view.
- Real Estate Investors, scrolled to the dividend per share. The same
  staged rounding residue paid `1.42109e-14` thousands on main and zero
  on SCW1.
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
`### {next} — SCW1, what a player sees wrong on a screen — 2026-12-12, ready, see docs/queue/SCW1-notes.md`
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
