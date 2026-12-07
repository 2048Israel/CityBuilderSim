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

## 4. The harnesses

- **DialysisCheck** (new, in `AllChecks` after MedicineCheck) has 141
  assertions in ten sections. Its header lists what each proves.
  1. USRDS's figures by band.
  2. The adults' history, and check reality:
     - the 1901 city's 12.72 a 100,000 lies within the US's 7.6-18.7 before
       dialysis;
     - by age, the elders' 334.7 lies within a third of the US's 85+ mean
       for 1950-59, 262.0 (HIST290F, DK-43).
  3. M4's ramp against research.json and the measured shares.
  4. No M4.
  5. A fully served city's steady pool. At the US's people it is 2,245 a
     million, between USRDS's 1,666 on dialysis and 2,413.5 in all kidney
     failure.
  6. Low coverage.
  7. `follow()`.
  8. `rates()` and `book()`.
  9. The save.
  10. The dialysed's share and `undialysed()`.
- **CausesOfDeathCheck 15** (the played city to 1981):
  - Every month, kidney failure's booked excess is the pool's unserved.
  - The pool is empty to M4's month.
  - By the 1980s the pool serves and holds people.
  - It prints the decade table against the record (section 5).
- **SaveFileCheck:**
  - The pool round-trips through a save: each band's getter and the state
    to the bit.
  - A save written without the `kidneyPool` key loads an empty pool in the
    same month.
  - REV-HC1 P5's continuation is green since `follow()`.
- **MedicineCheck:** M4 is typed POOL, the row whose ramp serves the pool,
  and POOL is exactly KidneyPool.ROW.
- **ReadPathCheck** reads the pool's getters and KidneyPool's statics.
- **Mutations.** 23 turn a harness red, each compiled into its own scratch
  folder over `target/classes`.
  - Of KidneyPool: typo, no ageing (twice), no leaving (twice), the pool
    always or never taken, no history, no ahead, all unserved, no dead, no
    coverage, the wrong month, `restore` dropping the last band, the
    discharged ignored, the net leavers ignored.
  - Of CausesOfDeath:
    - the row not placed;
    - the 1900 rate without the pool;
    - `undialysed()` nought, which reddens section 10 and the elders by
      age (430.0 against 262.0);
    - no cap at the coded rate;
    - the 1900 rate without `undialysed()`;
    - `todayLevel()` without it;
    - the city's rows ignored.
  - One guard could not be made red and went (★ 9).

## 5. Checks

- **The named harnesses are green on b2af9d2df:** DialysisCheck,
  MedicineCheck, CausesOfDeathCheck, SaveFileCheck, ReadPathCheck,
  DeathRecordCheck and SicknessCheck (`target/med5-named4.txt`, exit 0).
  DialysisCheck alone is green again with section 2's check by age.
- **`--fast` is green on 32cf3375b,** after merging 0.9.297 (PX2).
- **The pick is ALL, 314 harnesses** (AllChecks itself changed), and the
  review is needed (saves: DataSave.java).
- **Check reality, kidney failure in the played city by decade**
  (CausesOfDeathCheck 15, per 100,000 a year, the unserved in brackets):

  | decade | pool a million | served (general care) | kidney failure dead | the record |
  |---|---|---|---|---|
  | 1950s | 0 | .00 (.86) | 27.12 (17.52) | US 18.7 (1950), 11.1 (1955) |
  | 1960s | 38 | .11 (.88) | 26.30 (15.80) | US 7.6 (1960), 6.2 (1965) |
  | 1970s | 185 | .35 (.91) | 24.07 (11.89) | US 4.4 (1970) |
  | 1980-81 | 311 | .51 (.94) | 24.00 (9.71) | US 7.4 (1980); dialysis 210 a million (US 1980), 229 (Canada 1981), 354 (US 1985) |

  - **The pool** sits within the record: 311 a million in 1980-81, against
    the US's 210 in 1980 and 354 in 1985, and Canada's 229 in 1981.
  - **The 1950s dead** are 27.12 against the US's crude 18.7. A crude rate
    weighs the city's ages, and the played city is older than the US of
    1950, where 0.4% were 85 or over. By age the model sits inside the
    record (DialysisCheck 2):

    | band | the model before dialysis | the US's 1950s |
    |---|---|---|
    | elders (85+) | 334.7 | 442.2 in 1950, 151.9 in 1959, mean 262.0 |
    | seniors (70-85) | 144.0 | 65-74 mean 47.4, 75-84 mean 115.0 (189.3 in 1950) |
    | adults (18-70) | 11.8 | 45-54 18.8 and 55-64 34.9 in 1950 |

    - With the double count the elders were 430.0 and the seniors 180.8.
  - **The 1960s to 1980s** stand above the US's coded rates. The US's fall
    after 1950 is in part coding: the ICD revisions of 1958 and 1968, and
    the dialysed's deaths coded to heart disease. Main stood there too,
    with 21.3 in 1981 on the trace.
- **The ALL dry run** comes on the orchestrator's go (section 7).

## 6. Deaths and life expectancy, before and after

- **How the trace was run.** `LongPlaytest.probeCity`, the played city of
  section 15, ran to January 2025 on main e9b5a6d2f (before) and this
  branch's final model (after). It used scratch saves only. The script is
  `Med5Trace`, scratch, which reads the pool by reflection.
- **The paths part early, so this is one seed's story.** From 1902 the two
  cities diverge. By 1971 the after city has 2,869 people against 7,079. So
  the other causes, the dead a thousand and e0 differ mostly by the two
  cities' paths, not by MED5, and the 80-run ensemble (section 7) judges
  the effect.
- **The kidney columns are MED5's own.** Before M4 the unserved are 16.6 to
  23.6 a 100,000. The pool fills from 1961 and reaches 1,300 to 1,660 a
  million from 2001.

Each cell is before / after:

| year | people | dead a 1,000 | e0 | kidney failure a 100,000 | pool a million | unserved a 100,000 | served | general care |
|---|---|---|---|---|---|---|---|---|
| 1901 | 124 / 124 | 29.93 / 30.03 | 61.27 / 61.14 | 34.37 / 44.47 | 0.0 | 23.61 | 0.000 | 0.816 / 0.816 |
| 1921 | 1915 / 1880 | 24.18 / 23.74 | 50.20 / 51.02 | 16.43 / 25.77 | 0.0 | 16.84 | 0.000 | 0.646 / 0.648 |
| 1941 | 1807 / 2494 | 22.31 / 20.47 | 52.37 / 56.04 | 15.42 / 25.42 | 0.0 | 16.65 | 0.000 | 0.635 / 0.680 |
| 1951 | 1849 / 3121 | 19.57 / 18.81 | 58.54 / 60.82 | 17.27 / 27.61 | 0.0 | 17.41 | 0.000 | 0.684 / 0.784 |
| 1961 | 3239 / 2851 | 15.68 / 18.51 | 64.83 / 59.09 | 16.09 / 26.24 | 3.4 | 17.13 | 0.030 | 0.886 / 0.903 |
| 1971 | 7079 / 2869 | 17.13 / 18.47 | 63.76 / 60.39 | 19.58 / 25.99 | 122.0 | 13.49 | 0.254 | 0.853 / 0.867 |
| 1981 | 8847 / 2939 | 16.03 / 15.29 | 66.97 / 66.63 | 21.34 / 24.13 | 320.0 | 9.70 | 0.520 | 0.926 / 0.943 |
| 1991 | 10731 / 2999 | 15.70 / 13.57 | 68.91 / 71.16 | 23.16 / 24.18 | 752.1 | 6.88 | 0.762 | 0.922 / 0.940 |
| 2001 | 16150 / 3040 | 15.05 / 13.28 | 69.64 / 72.20 | 23.18 / 21.31 | 1363.2 | 2.04 | 0.941 | 0.977 / 0.941 |
| 2011 | 18160 / 3066 | 13.93 / 11.00 | 70.69 / 76.18 | 17.56 / 13.64 | 1656.6 | 0.27 | 0.992 | 0.998 / 0.992 |
| 2024 | 26178 / 4233 | 14.76 / 11.11 | 71.15 / 77.07 | 17.59 / 13.97 | 1301.2 | 0.78 | 0.977 | 0.989 / 0.977 |

The other named causes, a 100,000 a year, before / after:

| year | heart | stroke | cancer | diabetes | pneumonia | TB |
|---|---|---|---|---|---|---|
| 1901 | 446.97 / 446.86 | 251.62 / 251.46 | 278.08 / 278.01 | 27.46 / 27.45 | 466.63 / 466.85 | 294.93 / 294.78 |
| 1921 | 352.02 / 348.75 | 169.06 / 167.34 | 234.62 / 232.50 | 39.29 / 38.71 | 233.07 / 231.81 | 207.62 / 209.00 |
| 1941 | 452.36 / 447.01 | 124.76 / 124.03 | 259.71 / 257.92 | 49.45 / 47.85 | 147.37 / 144.55 | 112.22 / 108.04 |
| 1951 | 490.92 / 476.52 | 132.81 / 129.41 | 285.70 / 281.31 | 48.19 / 46.13 | 93.98 / 98.93 | 25.88 / 26.68 |
| 1961 | 431.42 / 427.57 | 118.50 / 116.68 | 272.79 / 271.45 | 41.32 / 41.44 | 65.54 / 67.63 | 10.92 / 12.23 |
| 1971 | 425.70 / 399.02 | 113.75 / 106.02 | 324.50 / 304.44 | 44.08 / 41.70 | 48.44 / 45.43 | 5.97 / 6.53 |
| 1981 | 380.11 / 325.28 | 88.84 / 75.39 | 360.30 / 309.55 | 44.70 / 38.64 | 25.73 / 21.65 | 0.30 / 0.26 |
| 1991 | 319.43 / 264.96 | 75.23 / 61.88 | 386.42 / 323.10 | 44.69 / 37.38 | 27.89 / 22.79 | 0.32 / 0.27 |
| 2001 | 275.09 / 230.84 | 71.01 / 59.17 | 362.51 / 306.40 | 46.32 / 39.11 | 28.23 / 23.66 | 0.32 / 0.27 |
| 2011 | 223.32 / 172.18 | 55.69 / 42.62 | 321.31 / 251.21 | 32.86 / 25.61 | 28.27 / 21.71 | 0.32 / 0.26 |
| 2024 | 235.69 / 178.73 | 56.56 / 42.61 | 296.20 / 228.05 | 25.36 / 19.46 | 33.00 / 24.96 | 0.36 / 0.28 |

- **The trace with the double count**, before the mend (d925827e7), showed
  why it had to go: kidney failure 34.6 a 100,000 in 1951 and 36.5 in 1961.
  The tables above are the final model.

## 7. The ensemble

On the orchestrator's go after the review: one 80 on the box against the
newest baseline on main.

## 8. For the manual

Not this batch's to publish. What a player meets:

- **Kidney failure before dialysis.** A city loses the people whose kidneys
  fail. Nobody can be kept alive until dialysis (M4, March 1960 in
  history) is known, and they die of kidney failure within the year.
- **Dialysis, found and served.** It serves a growing share for the
  decades it takes to spread. A city that finds it early serves sooner.
- **General care's coverage** sets how many of those dialysis could serve
  are served. A city short of care turns away new patients, who die of
  kidney failure. Those already on dialysis stay on it, unless there is
  no general care at all.
- **The patients on dialysis** live on and die at its own rate, about one
  in eight adults a year and more of the old.
- **Services' 1900 figure** for kidney failure reads 12.7 a 100,000, where
  it read 4.6.
- No screen shows the pool yet.

## 9. What is left

- **DLB1 (queued)**, the residue of ★ 8:
  - Before M4, the dialysed's dying coded under other causes, mostly heart
    disease, stays in today's base while their unserved are booked as kidney
    failure. That is 33 a 100,000 adults and 87 seniors a year.
  - Taking it out means cutting each named cause's share and the unnamed
    rest by the dialysed's dying, by band, with the checks of MED2 and MED3
    that recompute those shares.
  - It touches LTC1's fit to the life tables. LTC1 should land first, or
    the two together.
- **No HistorySave series for the pool** (★ 6). A screen that shows the pool
  adds the series with itself.
