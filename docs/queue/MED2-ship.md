<!-- readiness: provisional -->
## changelog
### {next} — MED2, health: today's causes — 2026-12-02, ready, see docs/queue/MED2-notes.md
Heart disease, stroke, cancer, diabetes and kidney failure are named shares of each age band's deaths of age, at Canada's
2024 rates. Pneumonia, TB and children's diarrhoea are named at today's level past 1980. Each cause carries its history,
so the adults' deaths of age run at 2.3 times today's in 1951 and the seniors' at 2.1, and every band's at today's from 2024.
Babies' and children's causes are names only. The elders' heart disease and stroke are fitted to Statistics Canada's 1921,
1951 and 1981 life tables; each fit is the floor, today's level, held to 2024. On 0.9.267 the elders stand +41%, -10% and
+36% over the three tables. Against a control with today's history off on the same main, MED2 moves the 1981 elders by
+42 points on 0.9.258 (from -3.1%) and by -28 on 0.9.267 (from +63.9%). Between those mains the control moved 67 points and
MED2 2, so that error is the default city's elder care, not pneumonia (at today's level by 1980) and not MED2's own base
factor of 1.10; queued (LTC1). In every month the named causes and the rest sum to the base by band (CausesOfDeathCheck,
and the playtest's audit). The Services table lists the five with their 1900 rates; its notes follow the model: the TB
sick while TB's 1900 excess kills, and from 1980 the diseases of 1900 down to today's level. An old save keeps its seven
causes.
## queued
| LTC1 | Health: the default city's deaths against Statistics Canada's 1921, 1951 and 1981 life tables. The elders stand +38% over the 1921 table before MED2: the care swing (`Healthcare.ELDER_SWING` at the 1921 city's thin senior care) and R0b's elders' pneumonia. The 1981 elders' error moves with the city's elder care from main to main: with today's history off it was -3.1% on 0.9.258 and +63.9% on 0.9.267, and with MED2 +38.7% and +36.4% (MED2's own part T 1.097; its elders' care factor 1.29 to 1.53 in 1981 over its probes on 0.9.258). Babies, children and teens stand over every table: the childcare swing and `Sickness`. Babies were +377% and +854% in 1981 before MED2 on the two mains, and +576% and +363% after; in 1921 on 0.9.267 the adults' illness and 1900's causes alone are 107% of the table. Fit the care to the tables, then refit MED2's `ELDER_EXCESS` (all three knots at the floor, 0, held to 2024; Canada's own 2000 ratio, 0.741, lifted the elders' T from 1.097 in 1981 to 1.281 in 2000 with no history on their rest, whose dementia rose as their heart disease fell) and narrow `CausesOfDeathCheck.TOLERANCE` (its 1921 adults' cell a known red on 0.9.267, below) | docs/queue/MED2-notes.md §2 |
## known-reds
CausesOfDeathCheck | 1921: adults die within 60% | LTC1 | 2026-12-03 | The default city's path on 0.9.267, not MED2's base: the control (today's history off) has the 1921 adults at +6.6% and MED2 at +68.0%. T on the control's base would give +31% and MED2's own base in this run (5.80 per 1,000 at T 1.932) +41%, both inside 60%; the other 27 points are this run's adult illness (6.15) and 1900's causes (4.09) over the control's (4.03, 3.62), alone 107% of the table. On 0.9.258 the adults moved only 5 points (+29.5% to +34.4%), the rest then below the control's. MED2-notes section 2.
