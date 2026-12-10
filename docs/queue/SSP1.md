# SSP1: the suite back under 20 minutes on the box

Jerus, 2026-12-09 at about 22:30, after his desk chat showed him why batch build times exploded: "yes due what you recommended". The recommendation was this batch, at the TOP of the queue, ahead of everything but the work already in flight.

## What was measured (the desk chat, on the gate box's ~/cbs/runs)

- A whole-suite run, then and now:
  - cbs-gate-WG3-cM0qFfei (11-22): 225 harnesses in 636 s.
  - cbs-gate-LP1-4wOzGQId (12-09): 312 harnesses in 4,045 s.
  - 39% more harnesses, 6.4x the wall time.
- AllChecks' guard held starts because the CPU was above 80%: 20 times in WG3's run, 118 in LP1's. The box is CPU-bound.
- Median box run by week: 11 min (W47), 17 (W48), 34 (W49), 55 (W50). In W50, 45 runs took about 41 h of the 46 h since Monday, so the box is busy about 90% of the time. There are about 2.3 box runs per merged batch.
- A batch's median time from first commit to ship: 2-3 h (W46-47), 6 h (W48), 16 h (W49), 7 h (W50). The gate step is about 0 h; the wait is dry runs queuing for the box.
- The slowest lines visible in LP1's suite.txt (only failing lines carry seconds): CopperRefiningCheck 331 s, PriceLevelCheck 209, ChainPictureCheck 193, MonetaryCheck 122, CausesOfDeathCheck 74.

## The batch

1. Time every harness in a whole-suite run on a quiet box: wall time and CPU time for all 312, kept as a table in the notes.
2. Find what grew.
   - New heavy harnesses.
   - Each model month getting dearer (health, households, homes, banks), which slows every played-city fixture. Profile a month in the KeptCheck-size city as AP13 did; that cost is the players' too.
3. Cut the run without weakening any assertion. For example:
   - build a shared played city once per run instead of once per harness;
   - run fewer months where the premise allows (the "caused in its own fixture" route);
   - remove fixtures that duplicate each other;
   - fix model hot spots.
4. The target: a whole-suite box run back under 20 minutes.
5. Report the before and after to Jerus by phone mail, with a month's cost before and after.

Not this batch's: whether dry runs could run the picked harnesses only, keeping the whole suite for the final gate. That would change Jerus's 11-11 rule, and he has not decided it.
