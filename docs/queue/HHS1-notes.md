# HHS1 notes - a household's books in a side screen

Builder: Claude (claude-opus-5-5), worktree cl-HHS1, branch batch/HHS1 cut from origin/main 6d2b17810.

## The account checked on main (red before the screen)

PanelPagesCheck 12b (new, `householdDock`) on the unchanged screen, commit 7ef620eea, fixture town of section 12 at
1536 x 958 and 1536 x 864: 27 FAIL, every one a new law, none an old one.
- No dock: a click on 1:SINGLE_ADULT put its books in the panel's column; PageDock.page() null.
- The list moved: scrolled to 812 px of a 2,437 px run, the click left it at 194 px of 3,740 (the card pushed in
  above the matrix, reveal() scrolled to it).
- The basket's words: on main `PeopleScreen.basketBlock` printed `Household.want()` as "A full basket would be": $61
  for the common household (1:SINGLE_ADULT), whose basket, `subsistence()`, is $8. `planned()` $61; the statement's
  shopping $7 (statementFor().shopping(), a head's share of the city's shopping, HouseholdAccounts "shopping per
  head"). The brief's account holds: want is subsistence plus a share of income and wealth (Household.plan(),
  `want = subsistence + spendFactor*fromIncome + spendFactor*fromWealth`), planned = min(want, spendable).
- What is between "planned" and the flow's shopping: no model figure. The plan has not reached the grocer since 0.7.43
  (what a household ate is the baskets it got at the sale); the shopping line is the city's shop spending split by
  head. The screen says so in words (PLAN_AND_SHOPS); nothing computed.
- The overlap of the flow's labels ("Take-home" under "Fuel, fares and fees") was not in the fixture's cells at the
  panel's width; section 2's words-over-words law (PanelBench.faults) now sweeps the docked books too.
