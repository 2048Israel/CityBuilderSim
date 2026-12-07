<!-- readiness: provisional -->
<!-- validation: REV-RES5 SHIP at 72b609114 (second delta look), wording bf68e1699; named checks and fast exit 0; 28 mutants red as expected; 80/80 hard 10/10 PASS against 0.9.288; ALL dry RED (cbs-gate-RES5-TzfBbUMG: PriceLevelCheck twins, AutoBuildCheck), mend after the boot -->
<!-- ensemble: RES5 on gatebox, snapshot 72b609114, baseline docs/ensemble/RES5.md -->
## changelog
### {next} — RES5, Real Estate's homes sold standing, and every unsold ask lowered 1% a month — 2026-12-07, ready, see docs/queue/RES5-notes.md
On main a landlord that could not make its homes pay held them for ever: HO1's no-demolition rule refused the exit and nothing was
listed, and an estate's or a leaver's ask stopped falling at 80% of the class quote and rose with it. Now the ordinary and the
distressed rules put Real Estate's homes up for sale standing (`HomeMarket.Exit`, saved), vacant first and the let ones to their
own tenants alone; no structure, land, material or debt moves until a buyer funds a close, a short sale is paid from its spare
cash or refused, and it builds and buys no homes of a kind it is selling. Every seller's row asks its own price, a point of one
grid tied to the tick: struck at the point at or under the quote, joining the seller's row up to two points under it, then a
point (1%) lower each unsold month down to the tick. So each home asks its own schedule less under 2.9701% (1 - .99^3), once, and no ask ever
rises; a currency reform scales the grid and changes no row. Slot 6 with 2% of its homes put up: 96% sold in five years at 1%
(67% at 0.5, 98% at 2), 32 months on the market. The run found let homes for sale sinking the quote 4% a month, mended.
A month 822 -> 803 ms beside other runs. REV-RES5's four findings and both delta looks mended (tenants see every ask, their unmet asks lean no
quote, no meeting lifts an ask or cuts one past its stated bound, no ask under the tick, the reform keeps the market). RES5Check,
20 sections, each guard red by mutation.
