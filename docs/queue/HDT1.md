# HDT1: health: the deaths against the tables

A combined batch, folded at the queue's merge (QM1, 2026-12-09; Jerus, 12-09: "yes small into one batch. see what that
does"). One batch for one session; each member's row stands below as QUEUE.md had it, and its own brief stays the detail.
It ships as HDT1: `ship.sh` deletes the HDT1 row, and every known-reds row of a member names HDT1 now, so it retires
with this batch. A follow-up in this area that passes the filter (`docs/contract.md`, section 1) is added to this brief
as a member, not queued as a row of its own. The links in the rows below are QUEUE.md's, from the repository's root.

- **What it is:** moves the model: an ensemble on the final tree, and serial box time.
- **Order of work:** DLS1, then PEN1, then LTC1's fit on both (the care, then ELDER_EXCESS, then the tolerance); one ensemble.
- **Known reds now HDT1's:** 6 rows: LTC1's CausesOfDeathCheck x6.
- **Members:** LTC1, PEN1, DLS1.

## The members

### LTC1

Its brief: docs/queue/MED2-notes.md §2

> Health: the default city's deaths against Statistics Canada's 1921, 1951 and 1981 life tables. The elders stand +38% over the 1921 table before MED2: the care swing (`Healthcare.ELDER_SWING` at the 1921 city's thin senior care) and R0b's elders' pneumonia. The 1981 elders' error moves with the city's elder care from main to main: with today's history off it was -3.1% on 0.9.258 and +63.9% on 0.9.267, and with MED2 +38.7% and +36.4% (MED2's own part T 1.097; its elders' care factor 1.29 to 1.53 in 1981 over its probes on 0.9.258). Babies, children and teens stand over every table: the childcare swing and `Sickness`. Babies were +377% and +854% in 1981 before MED2 on the two mains, and +576% and +363% after; in 1921 on 0.9.267 the adults' illness and 1900's causes alone are 107% of the table. Fit the care to the tables, then refit MED2's `ELDER_EXCESS` (all three knots at the floor, 0, held to 2024; Canada's own 2000 ratio, 0.741, lifted the elders' T from 1.097 in 1981 to 1.281 in 2000 with no history on their rest, whose dementia rose as their heart disease fell) and narrow `CausesOfDeathCheck.TOLERANCE` (its 1921 adults' cell a known red on 0.9.267, below)

### PEN1

Its brief: [MED3 notes §4, "Found, not this batch's: R2f's PM5"](MED3-notes.md)

> R2f's penicillin ramp starts at its row: `PENICILLIN_FROM` is 1940 against PM5's June 1943 row, so a 1900 city that finds penicillin ahead takes about 85% of its childbirth step at its find; set it to the row's month and extend MedicineCheck's start check (MED3's section 8) to every step, R2f's six included

### DLS1

Its brief: docs/queue/MED5-notes.md §9 (DLS1)

> After M4 a city short of general care counts its unserved kidney patients twice: `CausesOfDeath.undialysed()` and `restUndialysed()` read M4's ramp, not `KidneyPool.servedShare()`, so today's base keeps the dialysed's dying while one less the coverage of the incidence is booked unserved on top (a tenth at the played city's 1980s coverage of .9; the whole incidence in a city with no hospital after 1998). Hand the month's served share to where the base is struck, every caller of `baseFactor()` with it
