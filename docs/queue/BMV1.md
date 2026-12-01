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
