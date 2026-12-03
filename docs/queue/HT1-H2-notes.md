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
