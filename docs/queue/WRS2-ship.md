<!-- readiness: provisional -->
## changelog
### {next} — WRS2, a seller's rows under the market meet — 2026-12-12, ready, see docs/queue/WRS2-notes.md
Unsold home listings from the same seller can meet after a quote cycle at the lowest existing ask in their discount band. The meeting books the markdown and keeps the homes, claims and months listed. Each home's extra discounts are capped across all meetings. Fresh listings keep a full quote cycle of their own schedule, and owners keep asks needed to cover their debts.
## pending
## queued
## known-reds
## cost
The reviewed rule's paired KeptCheck replay averaged 195 → 174 ms CPU per month from 1,735 through 2,734. Month 2,734 held 32,901 → 12,239 rows, with 10% fewer people, and the preceding 500 months averaged 199 → 151 ms CPU per month. At month 1,734 the changed city held more rows and the interval cost more. The later checkpoints in WRS2-notes.md have prototype measurements only. The first whole-suite dry ran alongside two others and measured 17.67 yardsticks, 10.0% over the load-adjusted SCT1 baseline. It stopped before its cost judgment. The retry will measure the standard yardstick again.
