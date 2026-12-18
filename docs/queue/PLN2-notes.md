# PLN2 build notes

The land at scale: buying and owning land costs what the land changed, not what
the city owns. Brief `docs/queue/PLN2.md`; PLN1's study `docs/studies/PLN1.md`.

## Step 0: PLN1's step probe on main (the baseline)

Laptop, JDK 21, `-Xmx6g`, main `ec6a128c6` (0.9.359 plus queue edits), 2026-12-18
22:44-23:20 UTC, about a dozen builders beside it. PLN1's driver (`PLN.java`)
copied to `target/pln2/` (never committed): its line-number agent dropped
(main's `Game` lines moved), so a month is its wall and model-thread CPU only;
JFR sampling kept. Seed 4127 at 49.61 N, 6.13 E, `probeTodayCity` and
`probePlay` to month 125, then nested centred squares, one JVM throughout
(PLN1 restarted the JVM at the country step). Each step has its own 30-minute cap.

| step | owned km2 after | draft s | buy s | the 3 months, ms | heap GB | save s | load s | first map ms | step s |
|---|---:|---:|---:|---|---:|---:|---:|---:|---:|
| city | 0.7776 | - | - | 763 / 582 / 336 | 0.151 | 9.8 | 4.1 | 3.2 | 26.6 |
| x10 | 8.2944 | 0.04 | 0.05 | 283 / 230 / 219 | 0.180 | 11.1 | 3.7 | 2.5 | 19.3 |
| x100 | 74.6496 | 0.06 | 0.03 | 183 / 3,387 / 166 | 0.195 | 10.0 | 3.5 | 2.7 | 20.9 |
| x1e3 | 829.44 | 0.30 | 0.25 | 544 / 156 / 124 | 0.216 | 10.4 | 3.1 | 103 | 19.0 |
| x1e4 | 7,136.87 | 1.4 | 2.0 | 3,566 / 136 / 129 | 0.253 | 11.7 | 3.7 | 251 | 26.6 |
| country | 15,099.49 | 0.5 | 4.5 | 6,215 / 136 / 144 | 0.286 | 10.7 | 4.0 | 365 | 30.3 |
| c1e1 | 159,488.41 | 63.5 | 25.8 | 63,183 / 3,385 / 151 | 0.348 | 10.6 | 18.4 | 1,364 | 190.7 |
| c1e2 (x100 of the country) | 1,509,949 target | 944.7 | capped | - | - | - | - | - | cap at 1,800 s in the buy |

It reproduces PLN1 to within the laptop's noise: the first month after each
purchase grows with the land (3.6 s at 7,137 km2, 6.2 s at 15,099, 63 s at
159,488) against a steady 0.12-0.15 s; the 1.51 million km2 draft took 15.7
minutes and the purchase was still drawing ground (`EarthTerrain.draw` under
the buy) when the cap stopped it. The 3.4 s second months at x100 and c1e1 are
the autosave's close (PLN1 saw the same).
