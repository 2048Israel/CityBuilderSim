<!-- readiness: provisional -->
## changelog
### {next} — WRS2, a seller's rows under the market meet — 2026-12-12, ready, see docs/queue/WRS2-notes.md
Unsold home listings from the same seller can meet after a quote cycle at the lowest existing ask in their discount band. The meeting books the markdown and keeps the homes, claims and months listed. Each home's extra discounts are capped across all meetings. Fresh listings keep a full quote cycle of their own schedule, and owners keep asks needed to cover their debts.
## pending
## queued
## known-reds
## cost
The reviewed rule's paired KeptCheck replay averaged 195 → 174 ms CPU per month from 1,735 through 2,734. Month 2,734 held 32,901 → 12,239 rows, with 10% fewer people, and the preceding 500 months averaged 199 → 151 ms CPU per month. At month 1,734 the changed city held more rows and the interval cost more. The later checkpoints in WRS2-notes.md have prototype measurements only.

The second whole-suite dry measured 16.47 yardsticks against main's matched 13.92 and stopped at cost. The subsequent search index cuts affordability checks by 7.0% against the reviewed WRS2 city. Its ordered purchases and all eight LongPlaytest trace MD5s match that city. The second meeting pass took 0.0015–0.0022 ms per month in the paired probes.

Before AP9, the uninstrumented pair measured a rise of 1.84 yardsticks at matched load, from 13.42 on f60888074 to 15.26 on 612fac60a. The city closed 23.8% more homes, equivalent to 0.51 yardsticks at main's matched search and closing cost per sale.

After AP9 in both scratch trees, the same-seed box pair measured `rise: 1.82 yardsticks` at matched load, from 12.72 on 59997b648 to 14.54 on c1c7e97a0. Both LongPlaytest runs passed. Using the measured sale-volume estimate of `content: 0.51 yardsticks`, the rise exceeds content plus the 5% margin by 0.67 yardsticks. The batch remains blocked at cost. See WRS2-notes.md for the phase costs and run records.

The gate city has 11.1% more cohort rows and 16.2% fewer people on average in the window. Default and trade cohorts account for nearly all the excess rows. The extra meeting removes 1.69 rows per timed month on this path. The observed rise in home sales measures desk activity in a smaller city. The extended replay carries more rows at months 2,700 and 3,200. The KeptCheck replay's later gain belongs to its own city.
