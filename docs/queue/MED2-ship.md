<!-- readiness: provisional -->
## changelog
### {next} — MED2, health: today's causes — 2026-12-02, ready, see docs/queue/MED2-notes.md
Heart disease, stroke, cancer, diabetes and kidney failure are named shares of each age band's deaths of age, at Canada's
2024 rates. Pneumonia, TB and children's diarrhoea are named at today's level past 1980. Each cause carries its history,
so the adults' deaths of age run at 2.3 times today's in 1951 and the seniors' at 2.1, and every band's at today's from 2024.
Babies' and children's causes are names only. The elders' heart disease and stroke are fitted to Statistics Canada's 1921,
1951 and 1981 life tables; each fit is the floor, today's level, held to 2024. The elders stand +32%, +8% and +39% over the
three tables. The 1921 error is the care swing and 1900's pneumonia, +38% before MED2. MED2 moves the 1951 elders from +2.6%
and the 1981 elders from -3.1%, by 42 points: about ten through their base factor of 1.10, the rest through the city's elder
care (its factor 1.29 to 1.53 in 1981), not pneumonia, which is at today's level by 1980; queued (LTC1). In every month the
named causes and the rest sum to the base by band (CausesOfDeathCheck, and the playtest's audit). The Services table lists
the five with their 1900 rates; its notes follow the model: the TB sick while TB's 1900 excess kills, and from 1980 the
diseases of 1900 down to today's level. An old save keeps its seven causes.
## queued
| LTC1 | Health: the default city's deaths against Statistics Canada's 1921, 1951 and 1981 life tables. The elders stand +38% over the 1921 table before MED2: the care swing (`Healthcare.ELDER_SWING` at the 1921 city's thin senior care) and R0b's elders' pneumonia. MED2 moved the 1981 elders by +42 points, from -3.1% to +38.7%: about ten through their base factor (T 1.097), the rest through the city's elder care (its care factor 1.29 to 1.53 in 1981 over MED2's probes, 1.01 in the probe whose elders died faster before 1981); and the 1951 elders from +2.6% to +8.2%. Babies, children and teens stand over every table: the childcare swing and `Sickness`, babies +377% in 1981 before MED2, +576% after. Fit the care to the tables, then refit MED2's `ELDER_EXCESS` (all three knots at the floor, 0, held to 2024; Canada's own 2000 ratio, 0.741, lifted the elders' T from 1.097 in 1981 to 1.281 in 2000 with no history on their rest, whose dementia rose as their heart disease fell) and narrow `CausesOfDeathCheck.TOLERANCE` | docs/queue/MED2-notes.md §2 |
