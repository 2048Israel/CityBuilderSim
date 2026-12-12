# MVF1: the map's visible faults

Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the
late-January 2027 launch (23:07: "... with more and more endless work heading
no where, with the game just getting slower and the suite exploding in size";
23:11: "Yes, cut it"): row 11, "one row of the map's visible faults: MRL1,
MPL1, RIM1". Three rows of `QUEUE.md`'s Queued table, one batch now. Each
part's row follows as `QUEUE.md` had it, its brief link with it (links
relative to the repository root); the part's brief holds the detail. What a
part finds is mended in it if a player would notice it, otherwise dropped
(`docs/contract.md`, section 1).

## The parts

| batch | what | brief |
|---|---|---|
| MRL1 | The map's railway: ML1 (rail laid after a load), RH1 (Bergen's unit-train station through the hub) and PW2-T (the main line drawn over below a turnout; RailDrawCheck's known red) (a combined row, QM1 2026-12-09) | [MRL1](docs/queue/MRL1.md) |
| MPL1 | The plan's boxes and streets: PW2-B (a house on a shore curve's band; PlanCheck's known red), BMV1 (a building on the map moved; LongPlaytest's known red) and MSNC1 (the streets join where owned ground permits; MapCheck's known red) (a combined row, QM1 2026-12-09) | [MPL1](docs/queue/MPL1.md) |
| RIM1 | The map's packed rim: the homes no district's plan holds, packed at the city's edge and drawn there. It grew from FB5's 163 boxes to 103,991 at 0.9.290's seed-0 m4000 (box, 31% of the drawn city) and 88,725 on 0.9.292's (laptop, about 26%). At 0.9.290's m4005 the founding district's plan alone leaves out 77,803 homes against the 453 it places, (76,344 against 379 on 0.9.292), and none of the packing stands beyond the ground the city owns (packedCounts()[3] 0 on both). Behind it is the map/model homes-density mismatch (DM3, FB5): about 3 plots a house on the map with its streets, against the model's 0.83. The band's packing deals in rankedTypes order, the largest footprint first from the farthest tile, so the packed industry takes the city's outermost tiles: on 0.9.293's seed 1 at m2400, 155 packed industry boxes stand at 18.92 km against 4,385 packed homes at 11.13. That is about a tenth of seed 1's 1,524 drawn industry boxes, too few for the ring's law (NRG1: over a third of industry beyond the homes' 90th percentile, or under a quarter nearer than their median) to see, so the packing order is measured directly. To prove: on seed 0's m4000 the packed share falls under a bound (a dial, set from the model's own land per home, so the rim is near nil when the map matches it; REV-CL7); the packing order itself at seed 1's m2400 and seed 0's m4000: packAtEdge deals in arrival order rather than footprint rank, or less than a third of the packed industry stands beyond the packed homes' 90th percentile (a mean of the two would come back as the near tie NRG1 retired; REV-NRG1); CL3's ring, NRG1's two arms, still green on every drawn box at both; and no standing box moved (CL7's (b) moved some). Also CL7's review nit: a band's packing not current when the ring is read drops its boxes silently, so flag it. Map placement only | [CL7 notes §6](docs/queue/CL7-notes.md#6-calls-taken) |
