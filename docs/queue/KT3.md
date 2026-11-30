# KT3 — one housing forecast a draw, not one a home

Queued by KT2 (2026-11-30); found in passing, not built there.

KT2 took the Sectors list's cost away by weighing nothing for a card's word. The
pages that do show a home's weighing still pay it: since RES3 (0.9.216)
`RealEstate.estimatedMonthlyProfit()` is `HousingMarket.candidateIncome()`, and
each call builds the whole `forecast(game)` and clears it again for one
candidate. On the gate box, main 0.9.228, a city of 30,686 (KT2's probe): 2.06 to
2.27 ms a home, 14 homes, 30 ms. RES4's parking in the forecast took it there
from RES3's 1.37 ms. Who pays it:

- the landlords' Investors page (`BuildCard.sectorBuildings()`): 30 ms a draw;
- the Build tab's Homes cards (`BuildScreen.java:1689`, `investors()` a card) and
  the stepper's estimate (2610);
- the investors' statement ("every building at every gate");
- the month itself, where the landlords weigh their catalogue.

What it has to prove: a reading on each of those pages with the bench on the
quiet box; then one forecast for all the candidates that ask about the same
figures. Hold it in the model as AP1/AP5's notes have it (the key every figure
the forecast reads; the harness warms it, changes every path that must drop it,
compares with the bare reading and goes red under mutation), or pass one
`Forecast` through the loop. `candidateIncome()` is the month's own too, so the
trace must not move: show the eight md5s. KeptCheck section 47 counts the
weighings (`BuildCard.weighings`).
