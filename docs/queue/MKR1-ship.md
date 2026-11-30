<!-- readiness: provisional -->
## changelog
### {next} — MKR1, Markets' clearing takes the whole bid when covered — 2026-11-29, ready, see docs/queue/MKR1-notes.md
Main's latent rounding, found at R1g's second dry run. A market gave each buyer bid x fill / bid of the local fill,
and each seller its piece take x offer / offered; with the offers covering the bids these round a step either way in
about one bid in twelve, and a step low was bought from the world. On R1g's path RefineryCheck's 600-house town met it
at m18: 9.09e-13 barrels (2^-40) of crude imported against "imported == 0"; BA1 had dodged it by holding 1900's deaths
off. Now a clearing closes to the bit: what each seller has left and each buyer needs are exact pairs of doubles, a
covered buyer gets its whole bid, offers the bids pass are sold whole, and the world sells exactly the rest; a shed
keeps what its double cannot hold (Sector.stockRest, saved), so what left it is what it sold. MarketClearCheck proves
it, summing the trades exactly, and goes red on the old lines; RefineryCheck runs 1900's deaths again. Every clearing's
last digits move.
## queued
| MKR2 | The draw hands over what it says it took: `Markets.draw()` splits by `local * stock / held` a maker and returns `local = min(units, held)`, so a lone maker gives `local * s / s`, a step either way, and nothing books the step; on MKR1's exact allocation (`allocate()`, `less()`; not a grid), with `quote()` predicting the same figures (MKR1's slice found it) | [MKR2](docs/queue/MKR2.md) |
