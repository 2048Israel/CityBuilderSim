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
(:1930, :2004, :2137), a crew hold, and the BUILDERS case does not read it
either (below). AutoBuildCheck's truth test was not taught WIRES. `heldBuildingIsTrue()`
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

**The adjacent gap, the same row (REV-RES5's look at 58184a26b).** A power
order may also wait as a crew hold for the wires an earlier plant was
promised: `crewLimit()` binds power's own orders to those promises whether
power is short now or not (`wires = wiresBind(measure)`, AutoBuilder.java
:1982-1989), and `pendingDelay()` returns `WIRES_DUE` when `wiresDelayed()`
says the count would put them past their opening (:2004). The step is then
`Cut.BUILDERS`, its service `WIRES_DUE` (`crewHolds`, :2136; "...waits to
preserve the opening of the wires Power's plants were ordered with").
AutoBuildCheck's BUILDERS case (AutoBuildCheck.java:806-831) never reads that
promise. It rejects any hold of an essential service short now outright
(`essential && lacksNow`: return false, :811-812), where the AutoBuilder holds
power for its wires deliberately while short. And it checks only the
measures' quoted first completions (`pendingUntil`, :819), never the wires'
(`wiresDue`). So a true wire-promise crew hold is counted untrue as surely
as a WIRES hold is, short now or not, and main's city has simply never made
one.

## What it does

1. Give WIRES its own truth in `heldBuildingIsTrue()`, read as the pass reads
   it, on the city as the pass left it: the wires would carry fewer of the
   plant than were wanted. That is `wiresCarry()` for the count asked, or
   `wiresFinal()` for the count the later cuts left, under the count the step
   wanted, and for a hold (none ordered) none at all. Both are private to the
   AutoBuilder today, so give the check one package-private door that reads
   the same figure, not a copy of it. Never `wiresDelayed()`: it would reject
   true WIRES holds, as its reason is the crew hold's (item 2).
2. Give the BUILDERS case the wire promise: a crew hold whose service is
   `WIRES_DUE` is true when `wiresDelayed()` says the count asked would put
   the promised wires past their opening, read as `pendingDelay()` reads it,
   short now or not; the `lacksNow` refusal and the `pendingUntil` walk stay
   for the measures' own completions. One door again, not a copy.
3. Fixtures: a plant held on its wires (WIRES), and a power order held for an
   earlier plant's wires while power is short now (BUILDERS, `WIRES_DUE`),
   each true, and each beside one whose reason would be false (the wires
   carry it; the promise is not delayed). Both true ones red on main, as the
   default and the `lacksNow` refusal count them untrue.
4. Never loosen "every reason it gave was true". If a WIRES hold turns out to
   be false, that is the model's fault, and it is mended there.
