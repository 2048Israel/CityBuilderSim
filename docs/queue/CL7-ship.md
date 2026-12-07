<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-CL7-V3gFAEV6 -->
<!-- readiness: provisional -->
## changelog
### {next} — CL7, the industry ring counts every box the map draws — 2026-12-07, ready, see docs/queue/CL7-notes.md
LongPlaytest's ring watch (CL3) now counts every box the map draws: each
district plan's, and the band's packing at the city's edge, which lives in the
band's Pack and was never read. On 0.9.290 at seed 0's m4000 that packing is
103,991 boxes, 30% of the drawn city, nearly all homes near 80 km. Counted, the
nightly's ring is green: industry 54.84 km against the homes' 57.63 (the plans
alone, 53.39 against 46.62), and on 0.9.292's city 43.53 against 67.94. Seed
1's child turns red on 0.9.293's city. The packing deals the largest footprint
first from the farthest tile, so 155 packed industry boxes stand at 18.92 km;
it stays a known red under RIM1, queued for the packed rim. The brief's tries
were measured and reverted: (a) moved the ring the wrong way; (b) stayed red
and moved standing buildings. The flag is unchanged; no model figure moves.
## queued
| RIM1 | The map's packed rim: the homes no district's plan holds, packed at the city's edge and drawn there. It grew from FB5's 163 boxes to 103,991 at 0.9.290's seed-0 m4000 (box, 31% of the drawn city) and 88,725 on 0.9.292's (laptop, about 26%). At 0.9.290's m4005 the founding district's plan alone leaves out 77,803 homes against the 453 it places, (76,344 against 379 on 0.9.292), and none of the packing stands beyond the ground the city owns (packedCounts()[3] 0 on both). Behind it is the map/model homes-density mismatch (DM3, FB5): about 3 plots a house on the map with its streets, against the model's 0.83. The band's packing deals in rankedTypes order, the largest footprint first from the farthest tile, so the packed industry takes the city's outermost tiles: on 0.9.293's seed 1 at m2400, 155 packed industry boxes stand at 18.92 km against 4,385 packed homes at 11.13, and the drawn ring is red (industry 10.84 km against the homes' 10.45; CopperRefiningCheck's child, its known red). To prove: on seed 0's m4000 the packed share falls under a bound (a dial, set from the model's own land per home, so the rim is near nil when the map matches it; REV-CL7) with CL3's ring still green on every drawn box, seed 1's child green at m2400 on every drawn box, and no standing box moved (CL7's (b) moved some). Also CL7's review nit: a band's packing not current when the ring is read drops its boxes silently, so flag it. Map placement only | [CL7 notes §6](docs/queue/CL7-notes.md#6-calls-taken) |
## known-reds
CopperRefiningCheck | the child ran the playtest's seed 1 to its end | RIM1 | 2026-12-07 | On 0.9.293's city seed 1 ends with LongPlaytest's one finding, industry farther out than the homes at m2400, on every box the map draws (CL7's count): industry 10.84 km (1,524 boxes) against the homes' band 10.45 (48,997); the plans' boxes alone are green, 9.92 against 10.38. CityMap.packAtEdge() deals in BuildingVisual.rankedTypes() order, the largest footprint first from the farthest tile, so the packed industry takes the city's outermost tiles: 155 packed industry boxes at 18.92 km against 4,385 packed homes at 11.13 (CL7's dry run cbs-gate-CL7-V3gFAEV6 and its box rerun; CL7-notes §5). Green on 0.9.290 and 0.9.292.
CopperRefiningCheck | exit 1 | RIM1 | 2026-12-07 | The tally of the child's red above (CL7-notes §5); the harness's other reds, Rod Mills and the Rotterdam rule, are gate.txt's.
CopperRefiningCheck | 3 FAILED | RIM1 | 2026-12-07 | The tally of the child's red above with gate.txt's Rod Mills and Rotterdam lines (CL7-notes §5).
