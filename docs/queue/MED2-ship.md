<!-- readiness: provisional -->
## changelog
### {next} — MED2, health: today's causes — 2026-12-02, ready, see docs/queue/MED2-notes.md
Heart disease, stroke, cancer, diabetes and kidney failure are named shares of each age band's deaths of age, at Canada's
2024 rates. Pneumonia, TB and children's diarrhoea are named at today's level past 1980. Each cause carries its history,
so the adults' deaths of age run at 2.3 times today's in 1951 and the seniors' at 2.1, and every band's at today's from 2024.
Babies' and children's causes are names only. The elders' heart disease and stroke are fitted to Statistics Canada's 1921,
1951 and 1981 life tables. Each fit is at today's level, the floor, leaving errors of +32%, +8% and +39%: the care swing
and 1900's pneumonia, queued (LTC1). In every month the named causes and the rest sum to the base by band
(CausesOfDeathCheck, and the playtest's audit). The Services table lists the five with their 1900 rates, and an old save
keeps its seven causes.
## queued
| LTC1 | Health: the default city's deaths against Statistics Canada's 1921, 1951 and 1981 life tables where MED2 is not the cause. The elders stand +38% over the 1921 table before MED2: the care swing (`Healthcare.ELDER_SWING` at the 1921 city's thin senior care) and R0b's elders' pneumonia. Babies, children and teens stand over every table: the childcare swing and `Sickness`, babies +377% in 1981 before MED2. Fit those mechanisms to the tables, then refit MED2's `ELDER_EXCESS` knots and narrow `CausesOfDeathCheck.TOLERANCE` | docs/queue/MED2-notes.md §2 |
