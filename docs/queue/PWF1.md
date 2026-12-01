# PWF1 - the order floors count the power a run saves

From PL1 (`docs/queue/PL1-notes.md`, call 10). Since PL1 a works' bill follows what it makes, so the running part of
its power is a cost a month not run saves, as its inputs are. Two rules still leave power out of the line they run to:

- `Sector.flowCostPerUnit()` (FL1, THE ORDER): a flow good is ordered for export while its net price covers its
  inputs' cost; the power a tonne takes is not in it.
- `Refining`'s run rule (THE RUN): the refinery runs a barrel more while its products cover the crude and the units'
  inputs; its power is not in it.

## What to build

- The variable part of a run's power, a unit of the good: the draw past its standing share
  (`(1 - PowerDraw.standing(t)) * t.drawAt(1)` less what it makes itself) at the price the works pays a kWh, over its
  nameplate. Add it to `flowCostPerUnit()` and to the refinery's cost of a barrel; the stockable rule (`forecastOrder`)
  if it reads the same floor.
- Read the price as the month's last settled one; a held cost raises when the price or the activity moves.

## The check

A smelter whose net export price covers its ore and not its power orders none for export; at a price over both it
orders the whole spare. The refinery the same at its margin. Conservation lines as they are.

## What it moves

Exports at a thin margin where power is dear: the trace moves, an ensemble.
