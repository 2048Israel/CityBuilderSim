<!-- readiness: provisional -->
## changelog
### {next} — CL7, the industry ring counts every box the map draws — 2026-12-07, ready, see docs/queue/CL7-notes.md
LongPlaytest's ring watch (CL3) now counts every box the map draws, each
district plan's and the band's packing at the city's edge, which lives in the
band's Pack and was never read. At seed 0's m4000 that packing is 103,991
boxes, 30% of the drawn city, nearly all homes near 80 km. Counted, the
nightly's ring is green: industry 54.84 km against the homes' band 57.63 (the
plans alone, 53.39 against 46.62). Seed 1, CopperRefiningCheck's child, was
green on main and stays so (8.66 against 11.20). The brief's tries were
measured and reverted: (a) homes on an estate's leftover moved the ring the
wrong way; (b) re-placing the left-out on ground bought stayed red and moved
standing buildings. The flag is unchanged; the report adds the packed boxes by
band. Both of CL7's known-reds rows come off. No model figure moves.
