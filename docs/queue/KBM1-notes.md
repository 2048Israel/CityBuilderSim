# KBM1: KeptCheck causes its own bond market

Started from main `15f0a02f3` (0.9.308). The requirement is KBM1's
QUEUE.md row, its brief (docs/queue/MED4-notes.md section 5a) and the 15
rows of docs/notes/known-reds.txt that name KBM1. Test-only: three harness
files change (KeptCheck, the new KeptBondMarket, KeptPaperFixture's window
made package-visible); no model, save or screen file. Untagged.

Outcome: an untagged, test-only mend. On the box, at 2978501c0 (main
0.9.309 merged), the pick of 24 passed (27 with what the names pull in),
and KeptCheck had 0 FAIL on main's path, the fixture doing nothing there.
On MED4's empty-market tree KeptCheck with KBM1's files has all 15 rows
green, and one red left: KLB1's "a plot bought", a known row on that
tree; there they were red on MED4's own dry run, Sk65M83w. With the
plan's bond room mutated to nothing, all 15 are red under KBM1's first
fixture (the market not caused). `--fast` green, Stale 0 firm; the
default CSVs unchanged by construction. REV-KBM1: SHIP, no P1; its
finding 1, the hand settles at 62 and KF63 outside any window, is KSW1.

## Account against main

On today's main KeptCheck is green on the box (NRG1's gate U2lrBtSm,
KCP1's wuZqcniu): its played city reaches section 60 with 255 bonds
outstanding, the fund holds B:3963 for 118 months, Search lists 384
securities, KF63 settles 113 units, the panel opens 207 bonds. So the 15
rows are not red on main: they are red on a played city whose bond market
is empty, which RES5's dry run (TzfBbUMG) and MED4's (Sk65M83w) reached.
MED4's record: section 60 at m2295 had 0 bonds, the wholesale spread 0.0,
the fund 13 lots and 17 securities; section 62's bond null. The fixtures
read the market the city happened to have; where it had none, nothing
caused one (searchPagesLong copied an existing bond's issuer and coupon,
so on an empty market it sold nothing).

What KBM1 owes is a fixture that causes the market where it lacks one,
through the model's routes, and changes nothing where the market is
already there: main's path must stay main's.

## What was built

- **KeptBondMarket** (new, beside KeptPaperFixture). `cause(g, at, bonds,
  outside, listed)` sells minimum-size native business bonds through
  `BondMarket.issue` until a page's premise holds: `bonds` bonds running
  past `LASTS` (half a term, 60 months), where `outside` one the world or
  the bank holds and the fund does not, and more than `listed` securities
  in Search. Where the premise already holds (main's played city) it does
  nothing, not even ask a quote.
  - The issuer is the sector with the most equity on its books among those
    the market quotes a funded minimum-size coupon (`quoteCoupon` finite),
    else the largest with books; the coupon is `quoteCoupon(key, face, 0)`,
    the market's clearing yield for that issuer: neither is copied.
  - Each issue is a `Plan` in the shape `BondMarket.plan` gives a
    bond-only issue at that coupon, built directly (KeptBondMarket.issue):
    plan()'s own tests, within the bank's limit and cheaper than the loan,
    are not asked; the market's quote and its book decide that it fills
    (REV-KBM1 finding 3). The proceeds are credited to the issuer's till once, as
    `Game.sectorInvestor` credits them; its contract, proceeds and each
    holder's cash counterpart are checked (searchIssue's two checks, kept).
  - Each issue closes in KPB1's between-month window
    (`KeptPaperFixture.FundingWindow`): MoneyAudit's pools and the
    households' identity at the original tolerances, the households' and
    the world's purchases booked as KPB1's `bankControl` books them.
  - `bankRoom`: where the market quotes no funded coupon because the
    bank's capital is what the book lacks (MED4's path at section 62:
    equity 9.146e14 against a target of 1.179e15, so `bankBuys` is false and
    no issue fills without it), the bank's new shares are sold first through
    `Game.capitaliseBank` (households first, the world for the rest), the
    model's own route, enough to stand at its target with the capital one
    issue's bank part asks; the books closed around the offering. Where
    capital is not what is missing (insolvent, the project headroom or the
    credit's room short of the issue) it raises nothing and the premise
    line is red with the book's reasons printed (`bids`).
- **KeptCheck**: `cause` before section 60 (`LASTING`, 2), in section 62's
  FS5 fallback only, where the fund holds no lasting bond (1, outside),
  before KF63's let-go choices (1, outside), in `searchPagesLong` (1, more
  than 2 x SEARCH_ROWS listed) and before the panel's section 60
  (`LASTING`). `searchIssue` is `KeptBondMarket.issue`. Section 62's FS5
  fallback buys the longest-running bond the world or the bank holds
  (`soldBond`) at its model price for half that holder's face; where no
  seller came in its month the holder sells into the hand's bid as KF63's
  does (`settleFundBid`), and the next month's step withdraws the order
  (`TreasuryFund.closePosted`), so no BUY is open for the held watch.

## Calls

- ★ **Top up to the premise, never a fixed number of issues.** On main's
  city every premise already holds and `cause` sells nothing, so main's
  path, its months and its figures are unchanged; on an empty market it
  sells what the page needs. Recommended and taken.
- ★ **Each page asks only what it uses.** Section 60 and the panel open the
  books of the two bonds that fall due last (`LASTING`); Search needs its
  list long; section 62 needs one bond to buy and KF63 one seller, each
  held by the world or the bank and not the fund. A single premise for all
  went wrong twice: a count of two at 62 met the bank's project headroom on
  MED4's path (1.274e13 against a face of 5.28e13), and on main's city
  section 62 asked for a bond outside the fund though the fund already
  held a lasting one, ran a bank offering and moved the city (section 111
  red). So 62 causes only inside its fallback.
- ★ **The issuer by equity among quoted sectors.** Corporate bonds are the
  large firms' paper; the market's own quote decides who can borrow.
- ★ **The bank's capital through `capitaliseBank`**, the route the model
  uses for branches and preferred redemption, never a field set or a floor
  lowered. Only where capital is what the book lacks.
- ★ **FundingWindow reused**, widened from private to package: one window,
  one set of tolerances, for KPB1's paper and KBM1's bonds.
- **62's fallback settled as KF63's**: a hand bid the market does not fill
  in its month is sold into by its holder on the bond's own book
  (`tradeForCheck`), so the lot, the cash, the ledger and the fill move as
  a trade moves them. The order's row closes at the next step, as a
  player's would. Neither this settle nor KF63's on main is closed in a
  FundingWindow: the fund's cash goes to the world or the bank between
  months with MoneyAudit and the households' identity not asserted across
  it (REV-KBM1 finding 1). Queued as **KSW1** (062b5566c): each closed in
  KeptPaperFixture's window at the original tolerances, red by a mutation
  that leaks a cent.

## Checks

### Red before: the market emptied (laptop)

A scratch worktree at 45b5322dd (the first KBM1 fixture) with one line
mutated, `BondMarket.plan`'s `bondRoom = 0` (every plan bank-only, no
business bond issued from the founding), ran `./batch-check.sh --here
KeptCheck`: **27 FAIL**, every one of the 15 KBM1 rows among them ("every
bond a row ... (74 lines, then 74)", "the fund holds a bond, null",
"28 securities against 2 x SEARCH_ROWS = 80", Show more pages 2 and 3,
the expanded Search, the row positions, shares replaced by bonds, the
let-go month's three pages and its two fixtures, "bonds to open in the
panel (0)"), with the fixture's own premise lines red at 60, 62, Search,
KF63 and the panel. The rest are the mutation's: KPB1's four bank-floor
lines (a bank that never buys paper) and two picture lines. A first
mutation, in `Game.borrow`, still left 162 bonds (the shortfall desk
issues through `plan` too) and was stopped by its own PID. Log kept
locally as target/kbm1-evidence/mutated-KeptCheck.log.

What it proves and what not (REV-KBM1 finding 2): it ran at 45b5322dd,
before `bankRoom` (7d4ce6cc0) and the per-page counts, and that fixture
found no funded quote and caused nothing. So it shows the 15 rows red on
an empty market with the market not caused, not the final fixture under
the mutation. The final fixture's red-before on the empty-market tree
itself is MED4's own dry run there, **Sk65M83w** (26e9c2edb: section 60
with 0 bonds, 62's bond null), against which the port's runs below are
the green after.

### Green after: MED4's empty-market tree (box)

MED4's dry-run tree 26e9c2edb, where RES5 and MED4 met the empty market,
with KBM1's three files carried over (a local scratch branch, never
pushed), named `./batch-check.sh KeptCheck` on the box, three runs:

1. 573 s: 3 FAIL. 13 of 15 rows green; section 62 had no funded quote
   (the bank under its target buffer buys no business bond), so its fund
   bond was null. Added `bankRoom`.
2. 574 s: the bank's offering raised 2.718e14 from home (equity 9.146e14
   to 1.186e15 against 1.179e15) and B:2128 was held 119 months; reds: a
   second issue at 62 the project headroom refused (1.274e13 against a
   face of 5.28e13), and the held watch's open BUY (62's hand bid still
   posted). Added the per-page counts and the step that withdraws it.
3. 579 s, exit 3: **1 FAIL**, KLB1's "a plot bought" (known on that
   tree: main's then-known red, KLB1 since shipped). All 15 rows green:
   section 60 at m2257 2 issues by Real Estate (0 -> 2 lasting); 62 at
   m2397 one offering then 1 issue, the fund holds B:2128 118 months; Search
   at m2426 48 issues, 33 -> 81 listed; KF63 at m2468 nothing needed, the
   hand bid for B:2149 settled 5.6e9 from the world, the settled lot runs 75
   months; the panel at m5746 2 issues. 352 household identities and every
   MoneyAudit pool closed at the original tolerances (0 FAIL among them).
4. 568 s, exit 3, with 9c1e0585c's premise (each page asks only what it
   uses) carried over: the same, line for line: 1 FAIL (KLB1's, a
   known-reds row on 26e9c2edb), all 15 rows green, 8,660 OK.

### Main's path: the branch (box)

f70c5d337, named KeptCheck on the box beside GSS1's set, 1010 s, exit 4:
2 FAIL, both KBM1's own. Section 62 asked for a bond held outside the
fund although the fund already held a lasting one (main's city), found no
quote, ran a bank offering (2.076e9 of 1.615e11 wanted) and still had none;
that offering moved the city, and section 111's plot fixture found the
city short already ("(none)"; green on the port and on main). Mended at
9c1e0585c: 62 causes nothing unless its fallback runs, and "held outside
the fund" is asked only by 62's buy and KF63's seller. On this run every
other cause call did nothing (60: 132 lasting bonds, 485 listed; Search
104 and 387; KF63 100 and 311; the panel 58 and 144).

### The pick

`sh tools/pick.sh origin/main HEAD`: 24 of 318 harnesses for 3 files
(BankCheck BooksPanelCheck BorrowScreenCheck ChartFitCheck FrameCheck
HousingChoiceCheck KeptCheck KeptSizesCheck KeptTextCheck KeptTimingCheck
LongPlaytest MapCheck MoneyPagesCheck MoneyWordsCheck NewUnitCheck
ResearchViewCheck SankeyCheck SaveFileCheck SectorPictureCheck
SectorsViewCheck StepsCheck TimingCheck ToastCheck UiSteadyCheck); the
tool says no review is needed, the orchestrator asked a stranger's.

On the orchestrator's word the light ones ran on the laptop first, at
9c1e0585c, `./batch-check.sh --here` with `-Dcbs.parallel=1` (one JVM at a
time), 19 named (not BankCheck, which pulls CentralBankCheck, nor MapCheck,
which pulls the nightly BridgeMapCheck, nor KeptCheck or the two timing
harnesses): 4,709 s, **18 passed**, 1 red: SankeyCheck's "...kept and fresh
pixels are identical after each transition" (pixels=false, signatures
true). SankeyCheck reads nothing KBM1 changed (only
`KeptCheck.startJavaFx`); the same line is red in GSS1's laptop run today
(509ff0cc2) and green on the box (LP1's, monocle): the laptop's Windows
toolkit, not KBM1. Its verdict is the box's, with the rest.

On the orchestrator's go, after merging origin/main (LP1, 0.9.309,
b24b0ffd6) at 2978501c0, the 24 named on the box (`./batch-check.sh`,
reserved KBM1): 1,504 s, **suite OK - 27 harnesses, 27 passed, 0 failed**
(the 24 and what their names pull: CentralBankCheck, YoungBankCheck,
BridgeMapCheck); Stale 0 firm. SankeyCheck green there. KeptCheck 8,728 OK
and 0 FAIL on main's path: every cause call did nothing (60 at m2253: 90
lasting bonds, 272 listed; Search at m2420: 121 and 267; KF63 at m2462:
147 and 277; the panel at m5743: 78 and 337; 62's fallback not reached,
the fund holding B:3247 for 96 months), section 111's plot fixture green
(1 plot), and each of the 15 KBM1 rows green on its line.

### The default trace

The diff is three harness files (KeptCheck, KeptBondMarket,
KeptPaperFixture); no class the game or LongPlaytest's trace runs
references any of them, and javac's output for every other class is the
same source's. The eight default CSVs are unchanged by construction; no
80 is owed (test-only, as the brief says).

## Review

REV-KBM1 (Claude, night/rev-KBM1-1.txt): **SHIP**, no P1. Its three
findings, mended in these notes and the ship file only, no code:
(1) 62's fallback settle and KF63's are outside any FundingWindow:
queued as KSW1 (062b5566c), named under Calls; (2) the mutation ran at
45b5322dd, before `bankRoom` and the per-page counts: said so under Red
before, the empty-market red-before named as Sk65M83w; (3) the issue's
`Plan` is built directly, so plan()'s tests are not asked: "the Plan
Game.borrow builds" restated as plan()'s shape, not its tests.

## For the manual

No manual edit is part of KBM1 (not this batch's). The change is to a
harness's fixtures: no player-visible screen, model or save change.
