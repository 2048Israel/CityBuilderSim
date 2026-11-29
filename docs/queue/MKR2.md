# MKR2 — the draw hands over what it says it took

Queued by MKR1 (2026-11-29); found by the slice that rebuilt MarketClearCheck.

`Markets.draw()` splits a draw among the makers holding the good by
`share = local * s.getStock(g) / held`, one trade each, while the `Draw` it
returns, and the caller, take `local = min(units, held)`. The pieces need not
sum to `local`: a lone maker gives `local * s / s`, a step either way, and
nothing books the step (a buyer told it took a step more than the maker gave,
or a maker giving a step past what the buyer counts). It is the family MKR1
mended in the clearing (`Markets.handOver()`: every piece on the grid of the
last digit of what is asked, the maker with most the rest, none past its
stock).

The build: hand a draw over as the clearing does, and return as `local` what
the trades gave. `quote()` predicts the draw (`local = min(units, held)`;
the builder's estimate, `Game`'s `materialsFromPlant`, the build card): it
must predict the same figures, or say why it need not. A harness on
MarketClearCheck's pattern: a draw whose old piece is a step off, one maker
and several, the trades summed with BigDecimal against the `Draw`, and the
quote against the draw. Every draw's last digits move: the suite and an
ensemble judge it.
