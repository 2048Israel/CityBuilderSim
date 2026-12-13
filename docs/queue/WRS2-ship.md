<!-- readiness: provisional -->
## changelog
### {next} — WRS2, a seller's rows under the market meet — 2026-12-12, ready, see docs/queue/WRS2-notes.md
Unsold home listings from the same seller can meet after a quote cycle at the lowest existing ask in their discount band. The meeting books the markdown and keeps the homes, claims and months listed. Each home's extra discounts are capped across all meetings. Fresh listings keep a full quote cycle of their own schedule, and owners keep asks needed to cover their debts.
## pending
## queued
## known-reds
## cost
The reviewed rule's paired KeptCheck replay averaged 195 → 174 ms CPU per month from 1,735 through 2,734. Month 2,734 held 32,901 → 12,239 rows, with 10% fewer people, and the preceding 500 months averaged 199 → 151 ms CPU per month. At month 1,734 the changed city held more rows and the interval cost more. The later checkpoints in WRS2-notes.md have prototype measurements only.

The second whole-suite dry measured 16.47 yardsticks against main's matched 13.92 and stopped at cost. On two isolated pairs over the same LongPlaytest months, the rise was 1.73–2.15 matched yardsticks. HomeMarket accounted for about 1.17 yardsticks, primarily the buyer search. The second meeting pass took 0.0015–0.0022 ms per month. The city closed 23.8% more homes over the window, equivalent to 0.51 yardsticks at main's matched search and closing cost per home sold. See WRS2-notes.md for the phase costs and run records. The standard cost remains unresolved.
