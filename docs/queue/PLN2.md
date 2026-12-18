# PLN2 - the land at scale: buying and owning land costs what the land changed, not what the city owns

Jerus's own row (2026-12-18, about 18:15, desk chat), from PLN1's finding
(`docs/studies/PLN1.md`, 0.9.359), asked whether to queue the land-scale
fixes before or after launch: "Queue, end of queue before launch". It takes
no place from the cut queue. About 18:20 he added: "I feel like this
actually speeds up the gate and gameplay regardless".

## What PLN1 found

- The x100 purchase (1.51 million km2, from 159,488) never finished. The
  land office spent 14.5 minutes pricing it and 15.5 more refilling the
  offers it displaced. `Landmasses.readOwned` held 89% of the samples.
- `Landmasses.keepFor` keeps 17 bytes a tile, which comes to 8.78 GiB for
  three planet-spanning arrays at the full grid.
- The first month after a purchase is slow, and it grows with the land: 634
  ms at 0.78 km2, 3,424 ms at 7,137 km2, 6,779 ms at 15,099 km2 and 62 s at
  159,488 km2 (61 s of it on the map, `CityMap.syncLand` / `measureNew`),
  against a steady 80 to 100 ms. Every land purchase in normal play pays a
  slow month, plus the draft and the recount.

## What

PLN1's "What would have to change":

1. Keep exact terrain and seller totals by region, so a draft, a recount and
   the next offer reuse them. Resolve mixed borders and shores at the fine
   scale. Split resource fields among sellers in one pass.
2. Update landmass totals on the changed tiles and their neighbours only: no
   sorted object per tile, and no set of planet-spanning arrays. Measure the
   peak heap during a recount and a reload.
3. `CityMap.syncLand` takes newly visible detail on demand instead of all
   at once in the month after a purchase.
4. Set the rules for reaching ground outside the projected square, and for
   paying for foreign sales (France, Belgium and Germany sold in PLN1).
   Whether a country or a continent can be bought as one order, and how, is
   a design question: bring Jerus the options as one short question, and do
   not decide it.

## Done means

- PLN1's step probe re-run on the branch: the x100 step (1.51 million km2)
  finishes, and the step after it is attempted. The curve (ms a month, GB
  against land) goes beside PLN1's, and the next first break is named.
- Normal play, before and after. In a normal played city (KeptCheck's or
  LongPlaytest's), measure the month after each land purchase against the
  steady month, and how often those cities buy land.
- The gate, before and after: LongPlaytest's month_ms and the suite's
  summed_s, as `cost.tsv` records them. Report the gain wherever it shows. If
  the gate does not move, say so: that is a finding too.
- Exact money, and saves that keep loading: an old save reads the same land
  (the old-saves rule in `docs/contract.md`; SaveFileCheck). The city moves
  only if the land it owns moves; if the trace moves, an 80 is owed.

## Never

- Never a gate, a suite harness, a dial or a hold for planet size (his
  2026-12-17 rule). The probe stays a driver under `target/`. The
  10-billion-people half still waits for his word.
- Prices do not change. A player runs out of cash at the first x10 step. If
  the builder thinks land is mispriced at scale, that is a note to him, not
  a change.
- Not this batch's: the manual, Steam. Queue no rows.
