# ASH2-N — the rule's neutral real rate is the city's own

**Requeued after the CBAC1 split (2026-12-05).** ASH2-N resumes from origin/wip/ASH2-N (5f41fee52588cee739a46ec9f5839d0facc47f8a), preserving the learning code and every trial. The labour-only veto cut seed-0 ceiling months from 890 to 195 (median nominal neutral 5.54%), but did not require agreement; the later two-signal gate's seed-0 median nominal neutral was 5.9397%, ceiling 871/2161, A1 2.6354%. A shared one-year price shock left +/-0.1 points of permanent neutral error. Quiet shrinkage 1/120 reduced that to +/-0.036634 points after 120 months but failed original convergence (core 2.2669%). The fixed-margin response and scaled-response designs prevented that shock error, but settled core at 2.6527% and 2.2225%; the scaled floor comparison was 32/32 months, failing its strict law. Matched endogenous-labour stock inputs trapped the old/current gates at zero for 547/546 months; changing a neutral cannot escape an already binding zero-rate trap. REV-CBAC1d found that two annual price measures and tight labour do not identify r*: temporary supply/output disturbances must be distinguished from persistent neutral shifts. All convergence, floor, conservation and save laws remain; no failed trial is ship-ready.

The checkpoint is the combined development tree. Once CBAC1 ships, take its paper half from main and restore only the ASH2-N file/hunks from the checkpoint; merging the old checkpoint alone cannot restore changes removed by its descendant split commit. The complete trials and notes are under docs/queue/CBAC1-* on that checkpoint. Keep the original laws and cause each fixture; the next builder resolves identification, not the accounting already shipped.

Queued from ASH2's search for the cause of AUTO2's A1, 2026-11-29 (the orchestrator's
call (c)). ASH2 found and mended its own +0.48 points: Expectations judged a smoothed
dial against the Standard rule's whole advice. Main's bias is left, and it is not ASH2's.
The figures, the helper and its scripts are in
[ASH2's notes](ASH2-notes.md#the-cause-of-a1-and-k2-found-and-mended-the-orchestrators-c-2026-11-29).

**The finding.** These are main 0.9.224's AUTO2 replays, 16 seeds over m241-2400, as
medians of per-seed means. In rule months with the headline above zero, main's inflation
runs 4.28% at a 2.10% real rate. In the 21.6% of months at or under zero (-2.07%, the
dial at 0.16%, 53 spells a seed), the floor pulls the mean down to 2.98%, so A1 passes
at 2.91%. Fitted where the headline stops moving, the economy's neutral real rate is
2.1% on the dial less the headline and 2.7% on the dial less expected inflation. The
rule's neutral is 1% real (`DebtManager.NEUTRAL_RATE`, .03 nominal at a 2% target). With
phi 1.5, a neutral 1.1 to 1.7 points low holds inflation 2.2 to 3.4 points over target,
and 4.28% is that. With ASH2's mend, AUTO2's A1 is 2.73%, still 0.73 over target.

**The reality.** Taylor's 1993 rule took a 2% real rate. Central banks hold no fixed
neutral rate: they revise their estimate as the evidence moves. Examples are the FOMC's
longer-run projection of the funds rate in each Summary of Economic Projections and the
New York Fed's Holston-Laubach-Williams estimates. A rule on a neutral below the
economy's runs inflation over target for good, and a bank that saw it would raise its
estimate.

**What it has to prove.**

1. The rule's neutral real rate is the city's own. Either it is struck from the city's
   evidence and slow to move (a filtered estimate), or it is a dial at a value the
   replays justify. It must be bounded.
2. In a bare economy whose true neutral is above the rule's, the core settles on the
   target, not over it. A fixture with the old fixed neutral settles over it, so the
   proof can fail.
3. AUTO2's A1 over m240-2400 is in the band, with inflation outside the floor spells
   within a point of the target. The floor spells themselves are counted and not
   lengthened.
4. The save carries any estimate. An old save starts it at today's constant.
