<!-- readiness: provisional -->
## changelog
### {next} — WRS2, a seller's rows under the market meet — 2026-12-12, ready, see docs/queue/WRS2-notes.md
Unsold home listings from the same seller can meet after a quote cycle at the lowest existing ask in their discount band. The meeting books the markdown and keeps the homes, claims and months listed. Owners keep asks needed to cover their debts. In the paired KeptCheck city the book fell from 200,201 to 106,390 rows by month 7,382, and mean simulation-thread time across the long sweep fell 13%.
## pending
## queued
## known-reds
## cost
The paired KeptCheck city on the laptop averaged 946 → 824 ms CPU per month from 1,735 through 7,382. Rows at month 4,731 fell 144,049 → 59,514, and the interval's CPU time fell 820 → 490 ms. Month 7,382 held 47% fewer rows with 8% more people, and the last CPU window was 5.2% higher. See the measured path and load in WRS2-notes.md. The standard box yardstick is measured at the simulation gate.
