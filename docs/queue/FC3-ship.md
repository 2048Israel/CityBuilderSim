<!-- readiness: provisional -->
## changelog
### {next} — FC3, the foreign crews take their share of a contract — 2026-11-30, ready, see docs/queue/FC3-notes.md
A payer's site handed to the foreign crews moved its whole home contract to them, whatever points went: a site whose other
points were on FC2's pooled book had the home crews draw its material with nothing left to earn (ASH4c's ZERO_HOT seed 3, GDP
-85 at m275), and R1g's premium could take the allowance for material still to be drawn. `BuildingsStacks.handAbroad()` now moves
the points handed over the payer's own points of the site (value, units, allowance and points alike), the record owes the units
the contract moved, and `earnAhead()` leaves the allowance (`getHomeSpare()`). ForeignChoiceCheck 11 to 18: on main's methods the
claimed site draws 15,339 units against nothing from month 15 and GDP is -1,124 at its least; the totals to the cent through a
second handover, a cancel, a demolition, either crew last, a failing payer, a load and two payers. No format bump; a save made
mid-handover reads as it was saved.
## known-reds
TownGridCheck | the month then advances the site by exactly the points the plan gave it | HT1-H | 2026-11-30 | Section 4's town (section 2 plays it) moves with the handovers; on FC3's path the landlords order 16 Duplexes in the month between the plan read and the advance (41 on site to 57), so the Substation gets 1,143.05 of the 1,163.14 planned; the plan is right and the fixture assumes no such order (FC3-notes 5)
