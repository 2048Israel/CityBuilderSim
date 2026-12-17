# RLY1 - the railway sidings' slowdown

Jerus's own row (2026-12-17 14:44, desk chat, on the 0.9.351 ship note: "Yes
fix railway slowdown"). Before the launch; it takes no place among the 12.

## What was found

MKT1's gate (0.9.351, `docs/queue/MKT1-notes.md`, its cost section) measured
the month at 13.97 yardsticks against main's 12.22: +14.0% at matched load, on
a LongPlaytest city 35% bigger (3,583,081 people against 2,651,661). The rise
was in `Game.reconcileMap`, code MKT1 did not change. Its share of the model
thread went from 5.76% to 20.39%. JFR: `CityRuns.layRail` from 115 to 1,513
samples, 19 to 1,329 of them in `laySidings`. Calls to `laySidings` rose from
213 to 334, and the sidings asked for from 4,543 to 8,518. The time grew far
faster than the work asked for.

desk-chat read `CityRuns.laySidings` (about line 3755): each candidate works
is measured against every point of the line (the distance loop near line
3780, up to 5 x `SIDING_TRIES` candidates a month) before `sidingTo`'s own
search. So the cost grows with the line's length times the candidates, and
sidings lengthen the line. That is a reading, not a measurement.

## What

- Measure first, and let the profile decide what is slow (JFR on months
  2000-2400 of LongPlaytest's city on main; the MKT1 notes have the driver).
- Make the month's map cost grow no faster than the city: the cost-per-content
  rule (`docs/contract.md` 1, "A slower game is not allowed").
- Exact if it can be: the sidings laid on the gate cities stay the same, and
  LongPlaytest's default trace stays byte-identical. If an exact mend is not
  possible, say what changes and why, and stop and tell the orchestrator
  before an 80.
- Record the yardsticks before and after. The gate's cost line shows the
  month falling.
- No limit or dial is raised to make it pass (SPD1's rule).

## The batch

Model-side speed; one lane, Claude or Codex. The pick, then the whole suite at
the gate (the month runs it). No save change. Not this batch's: other speed
work, the map's look, the manual.
