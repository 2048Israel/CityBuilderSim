# MA2 - a manufactured good's world band held to its chain (notes)

Brief: `QUEUE.md` row MA2, `docs/studies/manufacturing-margin.md` 7.3 (MA1 star 4).

## Where it stands (WIP, 2026-12-02 16:20, laptop taken offline until 21:30)

Done: the brief's question answered by a probe; no source changed yet.

**Why the prototype's hold lets fabricated steel go: not the world's solve, the city's berth.**
`hold.py` holds each good at `Base.referenceBand`, Halifax with no berth (the
reference legs). The played city stands elsewhere: `LongPlaytest`'s default
founding (ground seed 4127) is the USA stand-in. Probe on main and on
`hold.py`'s patch (`target/ma2probe/MA2Probe.java`, outputs `main.txt`,
`hold.txt`; every January 1900-2100, default path and Historical): the hold
is exact at Halifax every year (read = chain to 4 places), but at the USA
stand-in fabricated steel reads 1.20-1.41 of its literal against its chain's
1.02-1.14 with no berth, and 1.59-1.76 against ~1.05 with a berth (default
path; fab over steel of the literals' 1.42-1.74 with a berth, the study's
1.64-1.75 "tipped" band). A berth gives the city sea legs: a one-sided
export good's floor (fabricated steel's only side, its import literal NaN)
rises, while a two-sided good's middle (floor up, ceiling down) barely moves.
The tip months differ per run on one world (m1344-m2148) because each city
built its first sea terminal at a different month; the January solve is a
pure function of (path, seed, year, start) and the city's tonnes never enter it.

**The design taken (★, building to the cause):** hold at the market's own
legs (its site and berth), not the reference: `Base.referenceBand`/`off`/
`anchor` take a `Legs` (the roots keep `reference`, bit for bit); in
`solveYear`'s made branch after `Base.price`, for the six goods, r = sum of
shares x each input's read at the site + own x ownLevel/refLevel[muv], then
`anchor(gi, slice, throwaway lambda, 0, r*refLevel[gi], 0, legs)`; xStart 0
(nothing kept beside the save, so a reload repeats it). `SolveKey` gains the
site (lat, lon, berth, host). Only the six use fabricated steel or machinery
(WorldChain.RECIPE), so every other good stays bit-identical.

## Next steps

1. Build the change in `WorldMarket` (HELD set, legs-taking band/off/anchor, hold in the made branch, SolveKey site, a for-the-check switch to solve unheld).
2. `WorldMarketCheck` section: every January to 2100, default, Historical and a drawn seed, at Halifax and the playtest's stand-in with and without a berth, each held good's read = chain within ANCHOR_CHECK_TOL; every other good's phat/lambda/band bit-identical to an unheld solve. Red on main; mutations: hold at reference legs (the prototype), hold removed.
3. Reality: Leontief price dual (CU2's rule 3.1); BLS PPI fabricated structural metal (PCU332312332312) against steel mill products (WPU1017), to be fetched.
4. Checks, mends mail, review, ensemble against docs/ensemble/0.9.247.md.
