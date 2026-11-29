# KT2 — the kept Sectors list month, 47 ms against 18

Queued by the orchestrator from the nightly of 2026-11-29 04:52, 0.9.223 at
7b41beaba, on the gate box with `loaded=0`. Its run is kept at
`/home/jerus/.cbs-timing/gatebox/2026-11-29-7b41beaba-hfMWT8Ja`.

    KeptTimingCheck | the kept month on the Sectors list is within
    KEPT_SECTORS_MS (18.0 ms) | previous 6.16, tonight 47.1, budget 18 ms |
    RES3 0.9.216 4d9c5aebe

The night before it was 2026-11-27's on 0.9.215, so the eight versions from
0.9.216 to 0.9.223 lie between the two readings. The nightly names RES3
(0.9.216, home choice, typed rents and the 14-form catalogue) as the first.

The same night's other lines already have their rows:

- the playtest's "a building on the map moved", 6 times in months 3002-3998,
  is DM5's;
- SaveSlotCheck's median due month, 28.5 ms against CLOCK_MS 25 ms, is
  HA1-CLOCK's and FS3's.

## What it has to prove

1. Reproduce the line on the box, quiet, on main's tip and on 0.9.215, and
   bisect it to the batch whose merge moves it. Do not take the nightly's
   naming as proof.
2. Profile the kept Sectors month on the moved side: its draw, the pulse's
   CSS and layout. Name the part that grew, and the model figure or node count
   behind it.
3. Mend it at its cause, so the screen draws a figure through its getter and
   nothing is recomputed per frame. Otherwise, if the work is real and
   needed, restate the budget by the dial's own rule: twice the kept month's
   median, measured on the quiet box, with the evidence. Never widen the
   budget to fit one night.
