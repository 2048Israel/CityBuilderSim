<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-MKR1-l3RH1TSs -->
<!-- readiness: provisional -->
## changelog
### {next} — MKR1, Markets' clearing takes the whole bid when covered — 2026-11-29, ready, see docs/queue/MKR1-notes.md
Main's latent rounding, found at R1g's second dry run. A market gave each buyer bid x fill / bid of the local fill,
and each seller its piece take x offer / offered; with the offers covering the bids these round a step either way in
about one bid in twelve, and a step low was bought from the world. On R1g's path RefineryCheck's 600-house town met it
at m18: 9.09e-13 barrels (2^-40) of crude imported against "imported == 0"; BA1 had dodged it by holding 1900's deaths
off. Now a covered buyer takes its whole bid and imports nothing (Markets.share()), and the pieces the sellers give add
up to the take (handOver(): each its pro rata piece, the one with most on offer the rest). MarketClearCheck proves it and
goes red on the old lines; RefineryCheck runs 1900's deaths again. Every clearing's last digits move: the 80-run ensemble
on 0.9.227 passes (M1 0; F1 two ZERO_HOT runs, seed 3 from m204 and seed 15 at m82, both WM1's line, for the baseline's six).
## queued
| MKR2 | The draw hands over what it says it took: `Markets.draw()` splits by `local * stock / held` a maker and returns `local = min(units, held)`, so a lone maker gives `local * s / s`, a step either way, and nothing books the step; on MKR1's `handOver()`, with `quote()` predicting the same figures (MKR1's slice found it) | [MKR2](docs/queue/MKR2.md) |
