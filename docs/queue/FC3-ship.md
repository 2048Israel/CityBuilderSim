<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-FC3-fF7Qk3E1 -->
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
mid-handover reads as it was saved. The 80 runs: no finding and no negative month; AUTO2's A3 (info) FAILs on one seed, 12 months.
## known-reds
TownGridCheck | the month then advances the site by exactly the points the plan gave it | HT1-H | 2026-11-30 | Section 4's town (section 2 plays it) moves with the handovers; on FC3's path the landlords order 16 Duplexes in the month between the plan read and the advance (41 on site to 57), so the Substation gets 1,143.05 of the 1,163.14 planned; the plan is right and the fixture assumes no such order (FC3-notes 5)
BondCheck | ...and the plan says what the book would have cleared the whole at | HT1-H | 2026-11-30 | Section 2's own city, played 24 months, moves with the handovers: at its month 25 the book's bids at their ceiling do not add to the $5,000k (they did, at 5.54%, on main's two sources), so the plan's clearing and the book's are both NaN, which close() calls unequal; the plan agrees with the book (FC3-notes 8)
FoodProcessingCheck | fixture: a Meat Works on a farm's floor is an ordinary business | FS11 | 2026-11-30 | The played town reaches its first food plant at m166 and 10,708 people (m64 and 3,401 on main's two sources), where power is sold at $79 a unit (free at m64); the fixture sets the goods, the wages, the roads and the fills and not the tariff: 8 units of power are $634 a month against the $657 the plant's month fell, and the gap over a ship's meat is main's $403.78 (FC3-notes 8)
PriceLevelCheck | FAIL h.capitalTaxWrittenOff is N at the factor and R at today's prices | HT1-H | 2026-11-30 | Section 8's twins part at m15 (same-level rounding, allowed) and are compared to m14, all zeros in both; the factor's child writes off $90 of claims at m109 and today's none, and Child.prefix keeps a kind read over the whole 120 months (RES3-notes 960, the same premise); no threshold or invariant changed (FC3-notes 8)
