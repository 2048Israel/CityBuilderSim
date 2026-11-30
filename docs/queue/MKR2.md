# MKR2 — the draw hands over what it says it took

Queued by MKR1 (2026-11-29); found by the slice that rebuilt MarketClearCheck.

`Markets.draw()` splits a draw among the makers holding the good by
`share = local * s.getStock(g) / held`, one trade each, while the `Draw` it
returns, and the caller, take `local = min(units, held)`. The pieces need not
sum to `local`: a lone maker gives `local * s / s`, a step either way, and
nothing books the step (a buyer told it took a step more than the maker gave,
or a maker giving a step past what the buyer counts). It is the family MKR1
mended in the clearing.

The build: hand a draw over with MKR1's exact allocation (`Markets.allocate()`,
`less()`: exact amounts, every give at most the largest double of what the buyer
needs and the maker has), not the grid of the bid's last digit an earlier MKR1
used, which the review rejected. Return as `local` what the trades gave and as
imported exactly what is left of the units. `quote()` predicts the draw
(`local = min(units, held)`; the builder's estimate, `Game`'s
`materialsFromPlant`, the build card): it must predict the same figures, or say
why it need not. A harness on MarketClearCheck's pattern: a draw whose old piece
is a step off, one maker and several, the trades summed with BigDecimal against
the `Draw` and against each shed's stock and rest, and the quote against the
draw. Every draw's last digits move: the suite and an ensemble judge it.
