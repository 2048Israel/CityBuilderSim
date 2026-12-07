<!-- readiness: provisional -->
## changelog
### {next} — CL7, the industry ring counts every box the map draws — 2026-12-07, ready, see docs/queue/CL7-notes.md
LongPlaytest's ring watch (CL3) now counts every box the map draws: each
district plan's, and the band's packing at the city's edge, which lives in the
band's Pack and was never read. On 0.9.290 at seed 0's m4000 that packing is
103,991 boxes, 30% of the drawn city, nearly all homes near 80 km. Counted, the
nightly's ring is green: industry 54.84 km against the homes' 57.63 (the plans
alone, 53.39 against 46.62). On 0.9.292's city it is 43.53 against 67.94, green
either way; seed 1 was already green. The brief's tries were measured and
reverted: (a), homes on an estate's leftover, moved the ring the wrong way;
(b), re-placing the left-out on ground bought, stayed red and moved standing
buildings. The flag is unchanged; the report adds the packed boxes by band.
Both of CL7's known-reds rows come off. No model figure moves.
## queued
| RIM1 | The map's packed rim: the homes no district's plan holds, packed at the city's edge and drawn there. It grew from FB5's 163 boxes to 103,991 at 0.9.290's seed-0 m4000 (box, 31% of the drawn city) and 88,725 on 0.9.292's (laptop, about 26%). At 0.9.290's m4005 the founding district's plan alone leaves out 77,803 homes against the 453 it places, (76,344 against 379 on 0.9.292), and none of the packing stands beyond the ground the city owns (packedCounts()[3] 0 on both). Behind it is the map/model homes-density mismatch (DM3, FB5): about 3 plots a house on the map with its streets, against the model's 0.83. To prove: on seed 0's m4000 the packed share falls under a bound (a dial, set from the model's own land per home, so the rim is near nil when the map matches it; REV-CL7) with CL3's ring still green on every drawn box and no standing box moved (CL7's (b) moved some). Also CL7's review nit: a band's packing not current when the ring is read drops its boxes silently, so flag it. Map placement only | [CL7 notes §6](docs/queue/CL7-notes.md#6-calls-taken) |
