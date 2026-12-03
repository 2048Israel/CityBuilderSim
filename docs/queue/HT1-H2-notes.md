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
- **KeptCheck**: see its section.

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
