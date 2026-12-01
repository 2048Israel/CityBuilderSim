# HCT1 — the served order of the homes turns on no money unit

Builder: Codex (GPT-6.1-Sol), `batch/HCT1`, based on main `3f045f47b`
(0.9.247). Requirement: HCT1's queue row and the orchestrator's complete brief;
MKR2 notes D2/D3 and HO1's first dry run/counterfactual are the prior findings.

## Finding and calls

Reality first: a currency reform changes the unit on the money axis. It changes
neither the number of homes nor which household can obtain the last home. The
reported difference is a numerical defect, not an economic response to a new price.

The source still has exact nominal budgets in both allocation signatures and
exact nominal rent/recurring costs in both offer signatures. A group's first
rotated cell key determines its position. A final-bit split can therefore move
an entire group. The emergency doubling still includes a vacant paid half where
`n > 0`, even when the vacancy is a subtraction residue.

- ★ Use one common money scale for both matching passes: the widest budget,
  rent or recurring cost in that clearing. Group their ratios to a billionth,
  so changing the currency unit cannot split an otherwise equivalent group.
  These are grouping keys only: actual budgets, asks, bills and quantities stay
  as supplied. Preserve each member's exact hard affordability adjacency when
  grouping, so a rounded key cannot fund a home the household cannot pay for.
- ★ Emergency graph membership uses `FamilyModel.packingRounding` against the
  original source quantity, including the five-to-one group's source and later
  doubling guests. A subtraction residue represents nobody; retaining it as a
  graph node can change everybody else's served order.
- Keep every conservation, money and save guard, including HO1's `stillCrowded`,
  unchanged. No saved field changes and no save format change are needed.
- Delegate main's reproduction and mechanism diagnosis to `HCT1-trace` in its
  own detached worktree through MemWatch; its report is limited to 15 lines.
  The builder keeps the decisions, diff review, records and commits.

## Checks and evidence

- Main `--fast`: compile green (139 s), maps regenerated with no changes,
  Stale 0 firm findings. Baseline named checks and regression mutations pending.
- Main's DenominationCheck reproduced all 19 known reds: twelve HO1 world-city
  rows and seven decade rows, no new red (helper's gate-box suite, 39.1 s).
- The new HousingChoiceCheck section is red on the unchanged model:
  `one ULP of a paid door cannot change either free guest's share` reads .25
  against 0. Its zero-vacancy, real-vacancy, exact resident/rent and conservation
  assertions pass. This is the required old-`n > 0` mutation before the mend.
- New DenominationCheck section causes rationed normal and residual emergency
  allocations with equal budgets reached one ULP apart, and equivalent offers
  with one-ULP rent/recurring differences, over 24 rotations and five money units.
- New HousingChoiceCheck section contrasts no vacancy, a one-ULP paid-door
  residue and a vacancy above the model's own packing bound. It checks free
  guests' shares, real paid vacancy, exact resident household/rent retention,
  physical doors, household accounting and rental bills.

## For the manual

A reform changes the money unit only. Households keep the same priority for
homes and the same share of a rationed home. A rounding residue is no additional
household, door, group or guest. No manual files are changed in this batch.
