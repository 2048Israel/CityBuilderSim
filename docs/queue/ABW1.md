# ABW1 - AutoBuildCheck knows the wires: a WIRES hold judged by its own reason

Queued 2026-12-07 by RES5, from its ALL dry run on d801fa34f
(`/home/jerus/cbs/runs/cbs-gate-RES5-TzfBbUMG`).

## What is wrong

PW9-G (2026-11-28) gave the AutoBuilder a seventh reason to hold an order,
`AutoBuilder.Cut.WIRES`: a plant is held while the wires it was ordered with
are not open by its date (`WIRES_DUE`, `wiresDelayed()`, THE WIRES WITH THE
POWER). AutoBuildCheck's truth test was not taught it. `heldBuildingIsTrue()`
switches on the cut and has no case for WIRES, so the switch's `default:
return false` (AutoBuildCheck.java:854) counts every WIRES hold untrue. A city
that holds a plant for its wires therefore fails "...and every reason it gave
was true", whether or not the reason was true.

The evidence, all in AutoBuildCheck's own city:
- main (3f84a1bb5) holds no plant on WIRES and is green.
- RES5 on d801fa34f held a Diesel Station on WIRES at m264 to m270 (7 holds,
  `{WIRES=7}`) and went red on the gate box, and on the laptop with that
  tree's `HomeMarket`.
- RES5 mended (the ask grid's tick at the founding's level) holds none and is
  green.

So it is latent on main. Any change that moves the city's path into a wires
hold goes red, and no batch's code made it.

## What it does

1. Give WIRES its own truth in `heldBuildingIsTrue()`, read as the pass reads
   it: the held plant's wires would not be open by its date
   (`AutoBuilder.wiresDelayed`, on the city as the pass left it).
2. A fixture that holds a plant on its wires, true, and one where the wires
   are open and the reason would be false: red on main for the true one, as
   the default counts it untrue.
3. Never loosen "every reason it gave was true". If a WIRES hold turns out to
   be false, that is the model's fault, and it is mended there.
