# HT1-H2 — The remaining harness premises caused natively

Harness-only batch under HT1-H, untagged (`--no-tag`, no version), on
`batch/HT1-H2` from origin/main `fda9674de` (0.9.257). Claude (Opus),
started headless by the orchestrator 2026-12-02 21:10. No model, save
format, version, ensemble or manual change. Briefs: `docs/queue/HT1-H2.md`,
`docs/queue/HT1-H-notes.md`.

## The reds reproduced on main (fda9674de)

`./batch-check.sh HoldersCheck OrderDoorCheck KeptCheck` (the box took
KPZ1's gate, so it ran on the laptop, one at a time).

- **HoldersCheck**, exit 4 at the four keys. At m62 the households hold
  170.04 of 292.48, the bank 122.44. Desk m63-65: 0.194107236354 /
  0.207882462241 / 0.146557656716; departures m63-66: 0.0818573613806 /
  0.0610778120057 / 0.0520532443857 / 0.0957848127136; bank face m63-66:
  49.5057311234 / 0.188728232498 / 0.134077268630 / 0. The bank clears only
  at m66, when the central bank holds 100%. These are HT1-H's HO1 figures to the bit.
- **OrderDoorCheck**, exit 1 at its one key. m200: door 180.613410339 /
  407.690142291, NOI -0.566006960556 at a tested rate 0.0473438468426,
  lender 0/1 and 0/2; every other part of the edge true. The closed-card
  control is the same: NOI -0.585268084863, 0/1 and 0/2.
- **KeptCheck**, 2 FAILED on the laptop, neither at the paper. Both
  were KPZ1's waterfall rows, since mended in KPZ1. The panel entry, at
  m6127, sold 6 of 6, and so did the line choices; both panel sales held
  and the line that lasts opened. The paper red is the gate box's: CRL2's
  dry run (`cbs-gate-CRL2-yKmFRHsc`) refused all six at m6298, 5.61e15
  sold of a 1.32e16 minimum with the bank's room at face 0, and KPZ1's
  box dry run carried the same row. KPZ1 filed six more rows under HT1-H2
  from the laptop on 0.9.255 (refused at 6126, 6228 and 6286). On 0.9.257
  the laptop does not reproduce them (log kept: `target/repro-main-KeptCheck.log`).

## OrderDoorCheck: what binds (helper's probe, target/ht1h2-probe)

At m200 the forecast lets a new block for nothing: `forecast.income(t,n)`
is 0 for n = 1, 2, 3, so NOI is minus the carry. Carry 0.566 = repairs
0.168 + property tax 0.271 + payroll 0.120 + water 0.008. The forecast's
unmet demand is 449.064 households (`hosted()`); all have a housing budget of
0 but 1.61 young singles at 0.0108, under the block's ask of 0.0160939 a
flat; 352.09 are `UNEMPLOYED:OFF_EI`. Migration's target 2848.73 is under
the 2888.16 here, so nobody arrives. The landlords hold 429.84 of their
866.83 homes empty. The lender needs NOI 0.906646 for one block and 1.024676
each for two. A block full at today's ask would make 1.0139, an NOI of 0.448.
With the property tax at its floor (`setPropertyOffset(-0.10)`, the tax
screen's setter) NOI is -0.295, and both tests still fail. Capital and DTI do
not bind. The brief's lead (the bank's income test refuses the second
order) was an older reading: today neither order passes, for the rent.
Reality agrees with the model: no lender finances a new rental block where
half the stock stands empty and the tenants who want homes have no income.

## HoldersCheck: why the desk is never quiet (helper's trace)

- A cell with a spending gap covers it from savings, less a lognormal
  shortfall E[(gap-X)+], X around its savings with σ 1.5
  (Household.java:1349-1375, CellSpread). That shortfall is sold to the desk
  from its paper whenever the gap is positive, and is zero only when the gap
  is under about 1e-24 of the savings.
- Orphans, the jobless past insurance, prisoners and owner families have no
  disposable income (`earningWeight` 0), so every one of them that eats runs
  a gap. Food aid lands in savings, not disposable.
- Estates pass paper to orphans by headcount (HouseholdBalance.java:3244).
- Leavers sell on the way out (2410-2421).
- `sellPaperToDesk` has no minimum and the desk no budget gate.
- No public input steers the settle's allotment away from cells with no
  income.

So no native input makes a populated town's desk quiet for the months
watched. Reality agrees with the model: households keep selling bonds while
a central bank buys.

## HoldersCheck: the law restated, by the orchestrator's call (a)

The orchestrator's answer (mail 20261202-222341-033): "Check reality is
the rule for this case, and it outranks the brief's 'no restating'." The
old premise, a quiet desk for the four months watched, cannot arise in a
populated town (the trace above). Real central banks buy while the
households sell too. The Fed bought Treasuries at up to $75 billion a day
in March 2020, and on through June, while households and funds sold into
the dash for cash. The Bank of Canada's Government of Canada Bond Purchase
Program (GBPP, March 2020 to October 2021) bought at least $5 billion a
week on the secondary market, from dealers selling what their clients
sold. Neither waited for a quiet market.

What section 9 (`theWholeBook`) asserts now:

- **Fixture: the desk sells.** Households sold the bank's desk paper in
  the months watched, short of money or leaving (m63-64 here).
- **The law, unchanged:** while the bank has term paper to sell, it is all
  the central bank buys, with nothing from the households that month.
- **The restated law:** once the step passes the bank's holding, the
  central bank takes all of it at the month's top, before any household's,
  paid at its market value, and still short of the whole. At m64 the step
  of 73.1207853564 took the bank's 49.5057311234, paid 51.6526074487 for
  51.6526074487 of worth, and the central bank reached 50%, not 100%.
- **Every holder counted:**
  - The bank's face after the step is what the desk bought afterwards
    (from the bank's own side, `HoldersCheck.Book`).
  - The households lost exactly the step's rest, their desk sales and
    their estates' custody, within 1e-9 of the face.
  - At m64 the desk bought 0.188335315903 of face from the households
    and 0.000392916594955 from the world, whose paper leaves with its
    money (`worldPaperLeavesWithTheMoney`).
  - The first restated run, which left the world out, missed by exactly
    that world sliver (0.000326 at m65), so it now has its own term.
- **The household-step month (m65), exact:**
  - The fixture asserts the desk sold that month too: 0.146557656716 of
    cash for 0.133751350089 of face, plus 0.000325918541 of face from the
    world.
  - The central bank took the step's rest, 73.1207853564 − 0.188728232498,
    off the households' face, after subtracting the desk's sales and the
    custody, within 1e-6 (unchanged). The cells' paper moved by the same.
  - The book, the price, the gain, the audit, M0 and both paper books are
    unchanged.
- **Unchanged:** the middle save, the twin, the continuation and the end
  of the dial (100% at m66).
- **Removed:** the second `setSpare(hb)` after the fixture asserts. It only
  hid the desk's sales and stopped none, and removing it changed no
  figure.

No tolerance was widened. The four keys read, in order:
"fixture: in those months households sold the bank's desk paper...",
"...until the step passes the bank's holding: it took all of it at the
month's top...", "...and the households lost to it only the step's
rest...", "fixture: that month too the households sold the desk paper,
after the step". The old "...and the step came from the households" and
"in the middle - the households still hold some" pass as they stand.

**The mutation.** A scratch copy of `Game.openMarketOperation` asked the
households first (`if (move > 0 && buyPaperFromHouseholds(move) >= move -
1e-12) return;` before the bank's slice), compiled apart into
`target/ht1h2-mutant` and never committed. The restated HoldersCheck went
red, exit 7:

- "while the bank has term paper to sell, it is all the central bank buys";
- "...until the step passes the bank's holding...";
- "...and the households lost to it only the step's rest...";
- four fixtures (no household paper was left to sell by m65).

The households held 0 at m65, and the central bank reached 100% at m66
from the bank's last 49.59.

**Three greens** on the laptop, on the committed `3aa2ebdb8`'s harness
(`target/holders-restated-2/3/4.txt`): exit 0 each, the figures identical
run to run. The four HT1-H2 rows in `known-reds.txt` retire at the gate
(`tools/known-reds.sh` vetoes the batch's own id).

## OrderDoorCheck: (a) tried, (c) taken

The orchestrator's call was (a): rebuild section 1's city as a constructed
town where jobs well outnumber homes, so that paying demand causes the edge.
If that failed, (c): leave the key open under a queued successor naming the
cause. Never (b), the hand-given take-home. (a) failed, so this batch takes
(c): **HT1-H3**, with the key re-filed under it. `OrderDoorCheck.java` is
unchanged.

The probe (`target/ht1h2-town/OrderDoorTown.java`, scratch, never committed)
founds the town as the ensemble's player does: seed 12, the dials of
`foundAndPlay`, `startAutomaticWorks`, and the village bought through
`LongPlaytest.villageBuild`. It plays the player's months (`run`) and reads
every condition of the edge every third month. The Contact Centre and the
Engineering Services Office were refused by the village's purse, so the
posts came from stores, depots and yards.

| town | month | people / posts / beds | register | a block lets for | NOI | test rate | lender |
|---|---|---|---|---|---|---|---|
| 1: 40 Houses, 5 stores, 2 farms, 1 depot | m18 | 207 / 159 / 466 | BAD | 0.078 | -0.618 | 5.63% | 0/1, 0/2 |
| | m57 | 357 / 162 / 566 | GOOD | 0.859 | 0.298 | 2.14% | 0/1, 0/2 |
| | m72 | 367 / 162 / 566 | NORMAL | 0.130 | -0.431 | 2.61% | 0/1, 0/2 |
| 2: 24 Houses, 6 stores, 2 farms, 3 depots, 4 yards | m18 | 287 / 271 / 652 | BAD | 1.138 | 0.429 | 5.61% | 0/1, 0/2 |
| | m27 | 422 / 218 / 918 | GOOD | 0.684 | 0.015 | 3.67% | 0/1, 0/2 |
| | m72 | 571 / 218 / 1,176 | NORMAL | 0.724 | 0.167 | 4.27% | 0/1, 0/2 |

Why no town reaches the edge:

- **The landlords build first.** Paying demand never outruns the homes for
  long. The landlords' own plan builds Houses at their own hurdle, which
  needs no lender, as soon as the newcomers come. Beds went 196 to 1,176 in
  town 2, ahead of the people (564). So a new block's rent roll is read on
  what the Houses leave.
- **Posts follow demand.** Posts are staffed to what the town buys, so
  building workplaces does not make jobs outrun homes. Town 2's village had
  three depots and four yards beside 24 Houses; its posts never passed 286
  while its beds rose to 1,176.
- **The register and the lender pull apart.** Where a block did let (town
  1, m45-66, NOI up to 0.30 at a 2% test rate), the landlords were
  profitable and rising, so their register read GOOD. Section 1's "raises
  nothing" admits only NORMAL or BAD, because section 2 needs the owners
  asked for the down payment and no more. Where the register was BAD or
  NORMAL, a block let for too little.
- **The best was still short.** The best reading, town 2 at m18 (register
  BAD, a full block letting for 1.138, carry 0.709, NOI 0.429), was under
  the 0.907 seed 12's lender needed at a lower door (180.6) and rate (4.73%).

So the cause the successor carries is **a city where no lender finances a
block.** Across seed 12 to m200 and both towns, no month passed the lender's
1.2 cover on a Low-Rise at the door's price; `tested orders asked 0`
throughout. Reality agrees: a lender writes a rental block only on rents
that cover its debt service by about 1.2 to 1.25. Where cheaper homes keep
rents down, new blocks do not pencil out and are not built. Whether the
game should ever reach that cover, and on what city, is HT1-H3's question.
It may be Jerus's (★ below).

## The calls

1. **HoldersCheck's law restated** (taken by the orchestrator, check
   reality). The old premise asked for a desk that no populated town keeps
   quiet. The restated law is the real one, kept exact, and the
   households-first mutant shows it red. Recommendation: keep.
2. ★ **OrderDoorCheck under HT1-H3.** No city this batch could cause has a
   lender that finances a Low-Rise. The model may be right: blocks do not
   pencil out where cheaper homes hold rents down. But it means a landlord's
   mortgage (HN1-A) is a path no played city takes. Jerus's question: should
   a lender ever finance a block in a city like these, and if so, on what
   rents? Recommendation: HT1-H3 first looks for a native city where one
   does: a larger town, ground the landlords cannot get for Houses, and a
   lower policy rate. Only if none is found does the question go to Jerus.
   Never the hand-given take-home.
3. **KeptCheck's capital minimum eased.** The regulator's dial is the
   player's own (the bank rules pane), and easing it to give banks room for
   the treasury's paper is what regulators do. Recommendation: keep. The
   alternative, a fixture month searched for, is what broke when CRL2 added
   two months.

## For the manual

Nothing player-facing changed. Two facts the manual may want, when it is
next edited (not this batch's):
- When the central bank buys, it takes the commercial bank's term paper
  first, all of it, at the market's price, before any household's.
- Easing the capital minimum on the bank rules pane gives the bank room to
  bid for the city's paper at auction. With no room, a sale the other
  bidders cannot fill to the smallest issue is refused.

## KeptCheck: the panel's room, caused

The panel (`financesInThePanel`) is the last section, and it sells PAPER
twice: at its entry, with the longest noncallable Term and Linked, and
again before its line choices. On the box at m6298 the bank had no room
left under its capital minimum, so every sale too small for the other
bidders was refused, as the model should refuse it.

`KeptCheck.roomForThePanelsPaper` now causes the room the way a
regulator would. Before each of the two sales the capital minimum is eased
to its floor, `BankRules.Dial.CAPITAL_MINIMUM.min` (0.04), through
`BankRules.set()`, the bank rules pane's own setter. The fixture then
asserts that the bank's room covers every sale that follows at
`sellPaper()`'s ask (eight at the entry, six before the line choices).
Each time it prints the room before and after, the equity and the
weighted book. The six-kind law and every sale, settle and holding
assertion stay as they were.

On the laptop (`./batch-check.sh --here KeptCheck HoldersCheck
OrderDoorCheck`, 0.9.258):

- **At the entry, m6127:** the room was 1.885e20 at 0.08 and 5.396e20 at
  0.04; the eight sales need 4.764e17. 6 of 6 sold, and the Term and
  Linked settled and stayed live.
- **Before the line choices, m6285:** the room was 2.505e20 (still at
  0.04); the six sales need 4.304e17. 6 of 6 sold, and 12 lasting lines
  opened.
- **The rest:** KeptCheck has no FAIL. HoldersCheck passed, its fourth
  green. OrderDoorCheck is the one known red, under HT1-H3.

The laptop's bank was never short, so the laptop proves only that the
fixture holds where there is room. The box, where main's bank stood at
its minimum, is the proof that counts.

On the box (`./batch-check.sh KeptCheck HoldersCheck SankeyCheck` on
bc08269e5, 0.9.263 merged, Monocle, 491 s), all three passed, exit 0:

- **At the entry, m6140:** the room was 9.120e19 at 0.08 and 3.291e20 at
  0.04 (equity 4.378e18, weighted book 4.361e19). 6 of 6 sold, every
  piece settled into paid holdings, and the Term and Linked stayed live.
- **Before the line choices, m6298:** the room was 4.843e20 at 0.04
  (equity 6.251e18, weighted book 5.943e19). 6 of 6 sold, and 12 lasting
  lines opened.

This city's bank had room at the entry even at 0.08. Main's gate of MTI1
(cd4952360, the box, the whole suite) still has KeptCheck's "(0 of 6)"
red: the months that bank stood at its minimum are main's, not this
run's. The fixture asserts the room after the easing either way, so a
bank short even at 0.04 turns it red, never vacuous.

**Three greens of the seven KeptCheck keys:** the laptop's named run
(0.9.258), the laptop's run of the merged tree (e3fc546dc, 0.9.260) and
the box (bc08269e5, 0.9.263).

**Not this batch's:** the laptop's run of e3fc546dc had one other red.
BF1-K's "Partners' chart told other places for the buyers to join is the
same picture as one built new, to the pixel" read 0 0 0 0 4 (4 pixels
in the fifth telling). The probe (`KeptBench.partnersChartProbe`) draws
fixed numbers and reads no city, it runs before the panel's fixture, and
no file this batch changes is on its path. Main's laptop control
(fda9674de) read 0, the box read 0 on this batch, and main's box gate of
MTI1 passed it. It is a laptop render under load (a dozen builders),
like WG1-R's 0 0 3 0 0, so it gets no known-reds row: one would hide the
gate's own reading.

## The dry run

`sh tools/gate.sh HT1-H2 --dry-run --no-tag` on 93df0a878 (0.9.266 merged),
on the gate box, run `/home/jerus/cbs/runs/cbs-gate-HT1-H2-Rf2oI01S`: the
pick of 30 in 1,056 s, gate exit 0, known reds only, each main's:

- MapCheck's streets as one network (MSNC1);
- KeptCheck's Policy Taxes › Profit policyRow (HT1-H3, moved there by LQ2);
- MoneyPagesCheck's central bank Money redraw (KNC1).

HoldersCheck and every vetoed KeptCheck key passed, and BF1-K's Partners'
chart line read green, as it does on the box.
