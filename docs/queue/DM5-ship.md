<!-- readiness: provisional -->
## changelog
### {next} — DM5, a building a mine moves is moved once — 2026-12-01, ready, see docs/queue/DM5-notes.md
The nightly's red ("a building on the map moved", four nights since 11-21; on main's 4,000 months 7 times, 76 boxes) is a mine's
ring taking the ground of boxes the plan had placed on the resource's field, the last resort, and placing them on it again in the way
of the next ring: in the 12-01 city 1,395 moves by 1,179 buildings, 198 of them more than once, one four times. `DistrictPlan.moveOff()`
builds what a mine or a well moves again off the fields, or sends it on to the next district, so none is moved twice within its
district (0 in the same city); a run's moved boxes and the arrivals still build on a field last. The layout watch counts the boxes a
mine's ground takes apart from a move, as it does a run's, flags one built on a field again (red on main's plan in the 12-01 and
11-29 cities: the 13 Home Care Services), and no longer lets a box sent on hide one that moved. 4,000 months on the branch: 0 moved.
Map only, the eight trace CSVs byte-identical over the 4,000 months.
