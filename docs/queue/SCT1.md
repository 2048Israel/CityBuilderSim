# SCT1: the suite cut to its budget

Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the
late-January 2027 launch (23:07: "... with more and more endless work heading
no where, with the game just getting slower and the suite exploding in size";
23:11: "Yes, cut it"): row 12, "one row that cuts the suite (point 4)". His
point 4, as the desk chat relayed it: "THE SUITE HAS A BUDGET: 60 summed
minutes on the box for every harness together (cost.tsv's summed_s at 3,600;
9,239 today). A new harness or a longer fixture replaces at least its own
seconds, checked at the gate. Row 12 gets it there: read from the runs since
11-10 what each harness caught that no other did; delete those that caught
nothing of their own, merge those that play the same city, shorten the longest
(KeptCheck 1,123 s, PanelPagesCheck 815, CentralBankCheck 725, UiSteadyCheck
520, MoneyPagesCheck 439 are 31% of it). Known-red lines for a harness that
goes, go with it; a known red nobody will mend before launch is deleted or
asserts what is true. If 60 minutes cannot be reached without losing a check
that caught a real fault, stop at what is safe and give me the number."

The figures put to him (QUEUE.md's history, cost.tsv, MemWatch's
harness-times): a full suite on the box summed 35 minutes in the week of 11-16
and 171 in the week of 12-11; 203 harnesses became 280; test and tool sources
grew from 6.3 MB to 29.7 MB since 10-11, the game's own from 12.4 to 26.0;
known-red lines from 73 on 11-20 to 104 on 12-11. The budget's rule is
`docs/contract.md`, section 1.

## Changed the same night (Jerus, 23:31-23:37, by the desk chat)

On hard limits at the gate: "that would cause build times to go through the
roof". On moving the slow harnesses to the night: "that would cause the game
to slow down to a crawl" and "basically, every night red always" (the nightly
mailed RED on 15 of the 21 nights since 11-21). So:

- SCT1 takes the next free lane, ahead of SAVE1. It makes fewer and shorter
  harnesses. It moves none to the nightly and adds no new refusal at the gate.
- The 28 slowest take about two thirds of the time; the other 291 sum to 59
  minutes. The work is those 28: KeptCheck, PanelPagesCheck,
  CentralBankCheck, UiSteadyCheck, MoneyPagesCheck, FinancesPanelCheck,
  CopperRefiningCheck, DrawnEdgeCheck, PolicyPagesCheck, LongPlaytest,
  MapHooksCheck, BooksPanelCheck, BorrowScreenCheck, PriceLevelCheck,
  ChainPictureCheck, ConstructionPageCheck, SectorPictureCheck, SlopeCheck,
  FrameCheck, ShortSellingCheck, OpeningPoliciesCheck, MonetaryCheck,
  AlertsCheck, OrderSearchCheck, ReloadCheck, MapCheck, NeedsBarCheck,
  LandmassCheck. Ten or so draw the same pages over one long-played city each.
- LongPlaytest stays on every batch that touches the simulation, with
  tools/cost.sh's 5% as it is: that is the guard on the game's speed.
- In place of "checked at the gate" for a new harness's seconds: the builder
  says in the ship file what it replaced. No batch is sent back for it.

## Corrected 12-12, before anything was deleted (the desk chat, on Jerus's question)

Jerus asked (12-12, about 00:00) whether the cut would work "without having
reprocussions". The desk chat checked PKR1's table of 455 gate runs since
11-20 (103 with NEW reds) and found two lines above wrong:

- In 31 of the 103, only harnesses among the 28 were NEW red, and at least
  five were real screen faults nothing else caught: HF1 and UX9 (KeptCheck),
  UX2 twice (UiSteadyCheck), RES5 mended as KLB1 (KeptCheck, SectorPictureCheck),
  UX22's cut-short label (KeptCheck, MapHooksCheck, MoneyPagesCheck). Six never
  went NEW red at a gate, five of them added 11-30 to 12-04, and the table
  holds gate runs only, not what a builder caught before: "caught nothing" is
  no ground to delete.
- "Ten or so draw the same pages over one long-played city each" is wrong:
  MoneyPages, PolicyPages and ConstructionPage play 14 to 60 months,
  FinancesPanel 87; the long ones are KeptCheck, ChainPictureCheck and
  SectorPictureCheck (2,400) and CopperRefiningCheck (1,000).

So, in place of "delete those that caught nothing of their own":

1. Measure first where each of the 28 spends its seconds: founding, playing,
   drawing, waiting.
2. Take the time from how a check runs, not from what it checks: one city
   founded and played once and shared (44 files call probeCity or
   probeTodayCity), pages drawn once, waits that are not needed.
3. An assertion is deleted or merged away only when the fault it guards, put
   into the game on purpose, turns another harness red that stays. KeptCheck
   and UiSteadyCheck lose no assertion.
4. A shorter city keeps every moment a check needs; some of KeptCheck's
   faults show only late in a city.
5. One harness or family per commit, so one can be taken back alone.
6. 60 minutes is the aim, not a reason to lose a check. Stop where it is safe
   and mail the minutes reached, what went and the proof for each.

The rest stands: nothing moves to the night, no new refusal at the gate,
LongPlaytest as it is.
