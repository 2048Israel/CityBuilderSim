<!-- readiness: provisional -->
## changelog
### {next} — MED5, Health: dialysis — 2026-12-07, ready, see docs/queue/MED5-notes.md
Kidney failure has a saved pool (KidneyPool). People enter it by age at USRDS's 2023 incidence, the adults at their own
since 1980, held before. Dialysis (M4) serves it at general care's coverage along a ramp from March 1960 through the US's
served shares of 1980 and 1990, whole by 1999. The served die at USRDS's dialysis death rates inside today's base. The new
patients it does not serve, all of them before M4, are booked as kidney failure's dead. So that they are not counted twice,
today's base loses the dialysed's dying until the ramp serves them: from the coded kidney dead, each band's treated
incidence, and from the other causes, the 37% of the rest that US certificates code there, at Canada's incidence. By age a
city before dialysis then dies of it within the US's 1950s record (85 and over: 334.7 a 100,000 against 262.0). A city that
finds dialysis early, or keeps its general care, loses fewer. The pool ages and leaves with the cohorts at the month's end,
so a reload plays on unbroken. An old save starts it empty and it fills, with no format bump. DialysisCheck is new.
## queued
| DLS1 | After M4 a city short of general care counts its unserved kidney patients twice: `CausesOfDeath.undialysed()` and `restUndialysed()` read M4's ramp, not `KidneyPool.servedShare()`, so today's base keeps the dialysed's dying while one less the coverage of the incidence is booked unserved on top (a tenth at the played city's 1980s coverage of .9; the whole incidence in a city with no hospital after 1998). Hand the month's served share to where the base is struck, every caller of `baseFactor()` with it | docs/queue/MED5-notes.md §9 (DLS1) |
