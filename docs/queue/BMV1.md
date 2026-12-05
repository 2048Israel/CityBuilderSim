# BMV1 - a building on the map moved (today's founding)

From BKH1 (`docs/queue/BKH1-notes.md`, its second trace). `LongPlaytest` is red on main
with today's founding; the gate runs the default founding (1900), which passes.

## The run

Main `db8e5f5d5` (0.9.239), on the laptop, 2,405 months, exit 1:

    java -Xmx2g -Dcbs.earth=data/earth-2.bin -Dcbs.world=data/world-1.bin \
         -Dplaytest.founded=today -cp "target/classes;<jars>" ham.citybuildersim.LongPlaytest

    FAIL a building on the map moved                        3 time(s), months 1204-1206
          worst, month 1204: district (-13,-10), m1203 to m1204: 1 of its 21709 boxes moved:
          1 x Pulp Mill (drawn 46->46, counted 46->46)

BKH1's branch on the same main (its path is another from m1475) has it 12 times,
m1204-2400, so it is not one month's accident.

## What to find

The flag is `LongPlaytest`'s THE MOVES (its javadoc; the `flag(...)` in the layout window):
a box gone from its street while its type's count in the district did not fall, with the
district's carry unchanged and no run or highway laid across it. So one Pulp Mill of 46
was placed elsewhere in a month nothing in its district explains by the rules the check
knows. Either the packing moved a standing works, which is a fault in the map's plan, or
the check misses a lawful cause (as it did for the runs, MF1, and the carry's log, PT1-M4).

## The check

`LongPlaytest -Dplaytest.founded=today` with no such line, and a fixture of the district's
month red before it. Nothing in the model reads the map: no money may move.

## A shorter reproduction (PFR1, 2026-12-03)

The default 1900 founding on `batch/PFR1` at `d723ee0f0`, on the gate box (PFR1's dry run,
`cbs-gate-PFR1-hTXI4qkJ`, ran `3a1791af0`; `d723ee0f0` changes harnesses only, so the same path).
Main's 1900 run is green; PFR1's economy moves the path, and PFR1 touches no map, plan or watch code:

    FAIL a building on the map moved                        1 time(s), months 602-602
          worst, month 602: district (-1,0), m601 to m602: 1 of its 900 boxes moved:
          1 x Water Treatment Plant (drawn 1->1, counted 0->0)

The box is carried in: the district's own plan counts no Water Treatment Plant, and its carry log
is the same in both months, so THE MOVES finds no lawful cause. That is 602 months against 1,204, a
district of 900 boxes against 21,709, and the default founding: the shorter case for the fixture.
The laptop gives the same two lines on the same code (PFR1's trace probe, 2026-12-04, about 36 minutes), so
either machine reproduces it.

The nightly of 2026-12-04 (0.9.273 `e6f327d91`, 4,000 months on the box, 551 s) is red on the same
line at another month: `FAIL a building on the map moved 1 time(s), months 1002-1002`. KFS1 changes
no model code, so this is the same path as 0.9.272's. Its timing dir is
`/home/jerus/.cbs-timing/gatebox/2026-12-04-e6f327d91-j5KUvMgz`; the worst-month line names the building.

## The largest case, and a lead (NRD1, 2026-12-05)

The nightly of 2026-12-05 (0.9.279 `1612482c0`, 4,000 months on the box, 629 s) is red on the same line:

    FAIL a building on the map moved                        1 time(s), months 2002-2002
          worst, month 2002: district (-4,3), m2001 to m2002: 952 of its 15055 boxes moved: 66 x Convenience Store
          (drawn 192->192, counted 168->168), 15 x Large Childcare Centre (drawn 23->23, counted 19->19), 46 x Walk-in
          Clinic (drawn 57->57, counted 52->52), 9 x Home Care Service (drawn 10->10, counted 10->10)
    ...the spill's moves in 1 of the 48 month pair(s): m2001 to m2002 213

952 boxes of one district at once, the most visible case yet. NRD1 surveyed every night on the box
(`~/.cbs-timing/gatebox/*/nightly.log`): the move is on 6 of the 15 nights from 11-20, among them 0.9.273's (m1002) and
0.9.279's (m2002); the table is in `docs/queue/NRD1-notes.md`, item 2.

**A lead: a window's first month pair.** A layout window starting at s plans s+1 to s+13 and compares the 12 pairs. The
pair (s+1, s+2) is in 6 of the 8 cases known: m2001-m2002 and m1001-m1002 (the windows after m2000 and m1000), the
12-01 night's m3988-m3989 (after m3987), the 11-29 night's m3001-m3002 among its six, PFR1's m601-m602 (a 2,400-month
run: after m600), and the brief's m1203-m1204 (2,405 months: after m1202). By chance it would be about one in twelve.
So look first at what differs between a window's first snapshot and its second: outside its windows the watch plans no
district (`layoutMonth` snapshots only in a window), so a window's first plan is the first in hundreds of months and its
second is a month after a plan. NRD1 did not trace it; a lead, not a finding.

**Reproduce on the box.** The playtest's city depends on the machine: the laptop's run of `1612482c0` parts from the
box's at m1102 by a last digit (`Physical relief 97182.4` against `97182.3`), so this case reproduces only on the box.
There, `-Dplaytest.months=2013` puts a window right after m2000, as the 4,000-month run has, in about half its time:
from a checkout on a branch of its own, `bash tools/check-box.sh LongPlaytest` with `-Dplaytest.months=2013` in
JDK_JAVA_OPTIONS (it runs on the box or answers 9, never on the laptop), after `tools/check-box.sh --reserve <label>`.
Not yet run: NRD1 left the box to the day's gates, so whether the 2,013-month run shows the same m2002 move is BMV1's
first thing to see.
