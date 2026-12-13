<!-- readiness: provisional -->
## changelog
### {next} — WRS2, a seller's rows under the market meet — 2026-12-12, ready, see docs/queue/WRS2-notes.md
Unsold home listings from the same seller can meet after a quote cycle at the lowest existing ask in their discount band. The meeting books the markdown and keeps the homes, claims and months listed. Each home's extra discounts are capped across all meetings. Fresh listings keep a full quote cycle of their own schedule, and owners keep asks needed to cover their debts.
## pending
## queued
## known-reds
## cost
The prototype's paired KeptCheck city on the laptop averaged 946 → 824 ms CPU per month from 1,735 through 7,382. Rows at month 4,731 fell 144,049 → 59,514, and the interval's CPU time fell 820 → 490 ms. Month 7,382 held 47% fewer rows with 8% more people, and the last CPU window was 5.2% higher. See the measured path and load in WRS2-notes.md. These figures predate the review's cumulative discount limit and fresh-intake safeguard. The final measurement and standard simulation yardstick are still owed.
