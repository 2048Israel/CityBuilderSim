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
