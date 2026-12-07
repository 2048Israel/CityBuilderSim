# MED5 notes: health, dialysis

Kidney failure's pool (health.md 10.4, with 6 and ★2 (a)): a saved pool of
people in kidney failure by age band, entered at USRDS's incidence by age,
served at general care's coverage once dialysis (M4) is known, its unserved
booked as kidney failure's dead. Built by Claude (Opus, xhigh) on
`batch/MED5`, cut from main at 0.9.296 (e9b5a6d2f).

## 1. The brief against the source

The brief, and what the source and the fixture showed:

- **Incidence by age.** The study's appendix gives no rate by age. USRDS's
  2025 Annual Data Report does: new patients per million by five-year group in
  2023 (table A.2), the groups' people (M.1), the patients on dialysis by group
  (D.6) and their deaths per 1,000 patient-years (H.4) [DK-40]. Each band's
  rate is its groups' weighted by the groups' people (the deaths by their
  patients). At the US's 2023 people the bands give A.2's all-ages 378.3 a
  million within .05 (DialysisCheck 1).
- **The adults' history.** Check reality: today's US rate held back to 1900
  had a default city's adults entering kidney failure at three times what
  Britain measured before dialysis was offered widely. Its four surveys of
  1971-75 found 38 to 52 new patients a year per million under 60-65
  [DK-44].
  - The adults' rate rose with diabetes.
  - The 1980, 1990 and 2000 adult series are from the 2013 ADR [DK-42], and
    2016's is from the 2018 ADR [DK-41]. They give the adults' incidence
    over 2023's as .302 in 1980, .714 in 1990, 1.015 in 2000 and 1.050 in
    2016.
  - It is held at 1980's before 1980. Britain's surveys of the years before
    agree (est.).
- **Seniors and elders at today's in every year (★ 3).** Their 1980 rate
  was the US programme's rationing, not their incidence. Their deaths of
  nephritis in 1950-60 bracket today's rate (NCHS HIST290, DK-43).
- **M4's ramp.** The study has no served share by year. The 2018 ADR's
  adjusted incidence for 1980, 1990 and 2016 [DK-41] gives the share served in
  1980 and 1990: each year's treated over 2016's (taken as all served), over
  the incidence's own rise.
  - The ramp is the straight line from March 1960 (research.json M4: Clyde
    Shields in Seattle, DK-27) through those two shares, least squares through
    nought. It is full after 38.6 years, late 1998.
  - The measured shares lie within .1 of the line: 1980's .442 against .527,
    1990's .842 against .786.
  - MED3's L6 shape holds: a find ahead takes the ramp from nought earlier by
    its months.
- **The cause differed from the brief, twice. I built to the cause.**
  1. *A double count before dialysis* (★ 8). Kidney failure was already a
     named share of today's base, held at its 2000 history (1.566 times
     today's) back to 1900. That share is the dialysed's dying: health.md 6
     says "those deaths are already in today's base". With the pool's
     unserved booked on top of it, the played city died of kidney failure at
     35.0 a 100,000 in the 1950s. The US's record is 18.7 in 1950 and 7.6 in
     1960 (NCHS, DK-43).
     - The first mend scaled the named share by M4's ramp. That gave the 1950s
       18.66, but it made CausesOfDeathCheck's MED2 line red: "the elders'
       base factor is no higher in 2000 than in 1981, as Canada's 85+ died
       less".
     - The source gave the cause. Canada's elders are coded at 213.8 a
       100,000 today, and USRDS's treated incidence for 85+ is 95.3. Most of
       the oldest kidney dead are never dialysed, and they died of it before
       M4 too.
     - The mend that stands takes out only the dialysed's part
       (`CausesOfDeath.undialysed()`, `dialysedShare()`): each band's treated
       incidence, at most its coded rate, times one less the ramp. Adults and
       seniors lose all of their coded rate (2.0 and 36.7 against 35.2 and
       123.3). Elders lose 95.3 of their 213.8.
     - At full coverage the elders' base and unserved in 1981 are then main's
       to the bit, 1.097154 against 2000's 1.090936.
  2. *The pool must move with the cohorts once their month is whole*
     (★ 5). SaveFileCheck REV-HC1 P5 found it: a reloaded city's bank capital
     differed in the 13th digit. The pool had read the cohorts' flows of
     ageing and leaving. Those are the month's alone and are not saved, so a
     reload's first month aged the pool by the last month's flows a second
     time.
     - The mend: `KidneyPool.follow()` runs at the end of
       `advanceDemographics`, after the cohorts' migration. The discharged
       families are counted too. The saved pool is then the one the next
       month plays.

## 2. What was built

- **`KidneyPool`** (new), the pool by band and its month:
  - `month(month, people, coverage, rows)` runs each month:
    - The pool's served die at ON_DIALYSIS_DEATHS' monthly chance. Those
      deaths are in today's base, so they are not booked again (health.md 6).
    - The new patients enter at `incidence()`: today's for every band but the
      adults, whose rate follows ADULT_INCIDENCE_H.
    - The share `servedShare()` (coverage × `ramp()`) joins the pool. The
      rest is unserved.
    - With nobody served (before M4, or no general care), the pool itself is
      lost.
    - It returns each band's unserved monthly chance.
  - `follow(cohorts, discharged)` ages the pool with the cohorts and takes
    out the leavers' share, at the month's end.
  - The save: `getState`, `restore` and `reset`.
  - Its sources are DK-40 to DK-44, with a WHY.
- **`CausesOfDeath`:**
  - The 10-argument `rates(..., rows, kidneyUnserved)` places the unserved
    as kidney failure's row of the fourth risk. `book()` then gives kidney
    failure's excess the unserved. The cap, MAX_MONTHLY_MORTALITY, binds
    nowhere near it.
  - `dialysedShare(band)` is the band's treated incidence today over its
    coded kidney rate, at most 1. It is nought where the band names no rate,
    the babies, children and teens.
  - `undialysed(cause, band, month, rows)` is that share times one less M4's
    ramp, for kidney failure only.
  - `namedHistory()` subtracts it, and `todayLevel()` now calls
    `namedHistory()` rather than repeating its product. Every other cause is
    the same to the bit.
  - `ratePer100k1900()` counts the coded rate less its dialysed, plus the
    pool's whole incidence: 12.72 a 100,000 at 1901's people. The pool's part
    is 10.70. Main's figure was 4.62, the coded rate alone at 1900's history.
- **`Game`:**
  - A `kidneyPool` field.
  - `advanceDemographics` hands it the month's people by band, general
    care's coverage and the medical rows before the cohorts' rates. It calls
    `follow()` after `cohorts.migrate()`.
  - `getKidneyPool()`.
  - DataSave writes and reads `kidneyPool` (the state's array). The load path
    restores it, or resets it when the key is missing.
- **Sources:**
  - DK-40 to DK-44 are rows in `docs/studies/health/diabetes-kidney.md`.
  - USRDS's attribution block is in `tools/world/ATTRIBUTION.txt`.
  - The pool's section is in `docs/studies/licences.md`.
  - USRDS data are US government work and public domain; the attribution
    carries its data statement.

## 3. The calls (★)

1. ★ **Who serves:** general care's coverage times M4's ramp. Dialysis is a
   hospital's general care, and the study names no other service.
   (Recommendation: keep it. Renal units are a general hospital's.)
2. ★ **A fall in coverage keeps the pool.** Those served stay served. Only
   the new patients are unserved at one less the coverage. A month with no
   general care, or one before M4, loses the pool: nobody dialyses it. This
   reads health.md 6's "unserved die in the month" for the new patients
   only, as a falling coverage turns patients away at the door, not off the
   machines.
3. ★ **The incidence's history is the adults' alone.** Seniors and elders
   stay at today's in every month (section 1). Children's and teens' are
   USRDS's today too. Their rates are so small that history moves nothing
   anyone would read.
4. ★ **The ramp is one straight line through nought,** fitted to 1980 and
   1990. It is not two segments: a line through two points and the origin
   misses each by under .1, and a find ahead must shift a single shape (L6).
5. ★ **`follow()` at the month's end** (section 1, cause 2), the discharged
   families counted as leavers. A reload then plays on as the unbroken city
   (SaveFileCheck REV-HC1 P5 green).
6. ★ **No HistorySave series.** No screen draws the pool, and the causes of
   death keep no series by cause, so a series would be a figure nobody
   reads. The pool's state is saved. A screen that wants its history adds
   the series with itself.
7. ★ **An old save loads with an empty pool that fills,** not one set from
   its people by the rates. The old-saves rule (docs/contract.md 1) asks
   only that an old save reads rightly. An empty pool is a city whose new
   patients are all this month's.
   - It fills by the incidence within the decade: 77% of the steady pool in
     10 years in DialysisCheck 9's fixture.
   - A pool set by the rates would need each band's steady state at a
     coverage and ramp the save does not hold.
   - No format bump.
8. ★ **Today's named kidney dead lose their dialysed until M4 serves them**
   (`undialysed()`, section 1, cause 1). Health.md 6 says the served's
   deaths are already in today's base. Before anybody is dialysed there are
   none, and the unserved are those patients' dead instead.
   - The dialysed's part of a band's coded rate is its treated incidence: in
     today's steady pool each treated patient dies once.
   - Recommendation: keep it. Without it a default city's 1950s kidney
     failure is twice the record. Taking out the whole coded rate instead
     takes the elders' never-dialysed, against Canada's 85+ (section 1).
   - The ramp, not the city's coverage, sets it. Today's base is struck
     before coverage reaches the month, and adding coverage there would
     reach every caller of `baseFactor()`.
   - Two residues are left.
     - A city short of general care after M4 books its unserved on top of
       today's share times the ramp. At the played city's 1980s coverage of
       .9 that is a tenth of the incidence.
     - The dialysed's dying coded under other causes (most adults' and
       seniors', mostly heart disease) stays in the base before M4. Its size
       is each band's incidence less its coded rate: 33 a 100,000 adults and
       87 seniors.
     - Both are health.md 6's design, which books the unserved on top of
       today's base. Taking the second out would cut every named cause's
       share and the unnamed rest. That belongs to a study, not this batch:
       queued as MED5-A (section 9).
9. ★ **The babies and children name no kidney rate today,** so their
   dialysed share is nought and their level stays the swing's (health.md
   3.1). The guard I first wrote for the swung bands could not be made red
   by mutation (their share is already nought), so it went. CausesOfDeathCheck's
   "children's todayLevel() is exactly 1" would catch a future coded rate.
   Their unserved, 11 and 8 a million a year, are booked on top of the swing.
10. ★ **DialysisCheck 2's record bound is restated with the model.** It
    first held the 1901 city between the US's 1955 and 1950 records (11.1
    to 18.7). That bound was set while the double count stood, at 15.32. It
    now holds the city within the US's record before dialysis, 1950 to 1960
    (7.6 to 18.7), and the city gives 12.72. The by-decade comparison of the
    played city is CausesOfDeathCheck 15's.
