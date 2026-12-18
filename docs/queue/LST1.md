# LST1 - the housing market's sale listings pile up

Jerus's own row (2026-12-17 21:35, desk chat). He was told what WRS2 was and
asked "So should it even be in parked?". On desk-chat's answer, to close the
failed approach and keep the problem as its own row, he said: "Close and add
row before launch". It is before the launch and takes no place among the 12.
WRS2 is closed. Its findings stay in `docs/queue/WRS2-notes.md` on branch
`batch/WRS2` (2c2eb4185).

## The problem

The home market's sale rows pile up and slow long cities. Each month's intake
becomes its own row at the market's point, and older rows walk down 1% a
month in step. Rows under the market never sell and never merge, so a rising
quote leaves each month's row apart for good. Since WRS1 (0.9.320), a seller's
rows over the market are cut to it.

- KeptCheck's city on the laptop swings between about 30,000 and 146,000 rows
  from month 1,700, on both trees.
- On main it passes 316,000 rows by month 4,731 (48,808 of them over the
  market).
- On WRS2's tree, the month at about 7,000 people went from 172 ms CPU at
  1,646 rows to 373 ms at 137,233.

The record is the parked line (`docs/queue/parked-2026-12-11.md`, WRS2) and
`docs/queue/WRS1-notes.md` section 3 (5), "Past 1,229".

## Why WRS2 failed (read WRS2-notes first)

WRS2 merged a seller's rows under the market into one ask. That changed who
can buy: one merged ask changes which buyers can finance it. The city sold
23.8% more homes, with more trades, defaults and sellers. Its rows rose 11%
in the gate window and 77% at month 3,200, and the month rose 18% at matched
load (HomeMarket's buyer search and closing, and DistrictPlan's streets in a
different city). No sales-neutral merge was found.

## What

1. **A short study first.** Trace the rows' shape row by row on main: who
   holds them, their ages and their prices against the market. Then find a
   design that does not change who can buy or sell. The storage can change,
   the market cannot. For example, an index or a grouping that holds rows apart
   for the trade but costs the month nothing for rows that cannot trade. The
   study's note goes in `docs/queue/LST1-notes.md` before any build, and it
   is mailed to the orchestrator.
2. **Then the fix.** Done is the same bar as RLY1 (0.9.353):
   - the month's cost grows no faster than the city (`docs/contract.md` 1, "A
     slower game is not allowed");
   - sales and prices are unchanged on the gate cities, or the change is
     explained and an 80 judges it;
   - the yardsticks are recorded before and after, on the box, and the gate's
     cost line shows the month falling or flat;
   - exact if it can be: LongPlaytest's default trace byte-identical (say so).
     If not, stop and tell the orchestrator what changes before an 80.
3. No limit or dial is raised to make it pass (SPD1's rule). A timing check
   asserts behaviour, never a measured time against a `*_MS` dial.

## The direction for speed work (not a check)

Jerus, 2026-12-17 21:35: a timing check may come later, on his word: a city
that owns the whole planet with 10 billion people still running its months.
Nothing is built for it and no gate holds for it (his 21:37). When choosing a
design, prefer one with no cost per row, per person or per month of age that
grows faster than the city.

## The batch

Model-side (HomeMarket and its readers); one lane. The pick while building,
then the whole suite at the gate (the month runs it). A save change only if a
saved field must change (format 70, pair captured on the branch, memory
format-bump-fixtures). Not this batch's: other speed work, the market's
rules, the manual, Steam. Queue no rows.
