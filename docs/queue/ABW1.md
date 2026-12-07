# ABW1 - AutoBuildCheck knows the wires: a WIRES hold judged by its own reason

Queued 2026-12-07 by RES5, from its ALL dry run on d801fa34f
(`/home/jerus/cbs/runs/cbs-gate-RES5-TzfBbUMG`).

## What is wrong

PW9-G (2026-11-28) gave the AutoBuilder a seventh reason to cut or hold an
order, `AutoBuilder.Cut.WIRES` (THE WIRES WITH THE POWER). A power order is
cut to the count the wires will carry at every month it stands to its date,
the wires short of its load ordered first (`wiresCarry()`, AutoBuilder.java
:2120 in the pass, :3370 in the ask). The count is read again from its own
commissioning once the builders, the payback, the ground and the money have
cut it (`wiresFinal()`, :2220 and :3393). Either one sets `Cut.WIRES`, and an
order cut to none is a hold. `wiresDelayed()` is not this reason: it guards the
wires an earlier plant was promised (`WIRES_DUE`) and feeds `Cut.BUILDERS`
(:1930, :2004, :2137), which the truth test's BUILDERS case already reads.
AutoBuildCheck's truth test was not taught WIRES. `heldBuildingIsTrue()`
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
   it, on the city as the pass left it: the wires would carry fewer of the
   plant than were wanted. That is `wiresCarry()` for the count asked, or
   `wiresFinal()` for the count the later cuts left, under the count the step
   wanted, and for a hold (none ordered) none at all. Both are private to the
   AutoBuilder today, so give the check one package-private door that reads
   the same figure, not a copy of it. Never `wiresDelayed()`: it would reject
   true WIRES holds, as its reason is BUILDERS'.
2. A fixture that holds a plant on its wires, true, and one where the wires
   carry it and the reason would be false: red on main for the true one, as
   the default counts it untrue.
3. Never loosen "every reason it gave was true". If a WIRES hold turns out to
   be false, that is the model's fault, and it is mended there.
