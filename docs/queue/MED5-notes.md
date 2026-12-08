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
       123.3). Elders lost 95.3 of their 213.8.
     - At full coverage the elders' base and unserved in 1981 were then main's
       to the bit, 1.097154 against 2000's 1.090936.
     - REV-MED5's delta: the coded rate is Canada's, so its dialysed part is
       Canada's treated incidence, USRDS's at 200 over 399 (DK-47). The
       elders now lose 47.8 of their 213.8; adults and seniors still lose all
       (2.0 and 36.7 against 17.6 and 61.8). The elders' 1981 figure is
       1.098820, still above 2000's.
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
  - Its sources are DK-40 to DK-44, with a WHY; the rest's dialysed add
    DK-45 to DK-47.
- **`CausesOfDeath`:**
  - The 10-argument `rates(..., rows, kidneyUnserved)` places the unserved
    as kidney failure's row of the fourth risk. `book()` then gives kidney
    failure's excess the unserved. The cap, MAX_MONTHLY_MORTALITY, binds
    nowhere near it.
  - `dialysedShare(band)` is the band's treated incidence today, at
    Canada's (CANADA_OVER_US_INCIDENCE), over its coded kidney rate, at
    most 1. It is nought where the band names no rate,
    the babies, children and teens.
  - `undialysed(cause, band, month, rows)` is that share times one less M4's
    ramp, for kidney failure only.
  - `namedHistory()` subtracts it, and `todayLevel()` now calls
    `namedHistory()` rather than repeating its product. Every other cause is
    the same to the bit.
  - `restUndialysed(band, month, rows)` (REV-MED5 P1, ★ 11) is the rest's
    dialysed whom M4 does not yet serve, over the band's base. Two dials
    feed it: DIALYSED_REST_SHARE (DK-46) and CANADA_OVER_US_INCIDENCE
    (DK-47). `todayLevel()` subtracts it, and `restShares()` takes it from
    the rest, so the book takes it from other causes and from no named
    cause.
  - `ratePer100k1900()` counts the coded rate less its dialysed, plus the
    pool's whole incidence: 12.87 a 100,000 at 1901's people. The pool's part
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
  - DK-40 to DK-47 are rows in `docs/studies/health/diabetes-kidney.md`.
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
   - **Pending for Jerus (MED5-A): M4's own shape.** The line runs ahead of
     the real S-curve, which turned up with Medicare's 1973 coverage. The
     pool is 105 to 122 a million in 1971 on the traces, against the US's
     about 50 in 1972 (REV-MED5). So the 1960s and early 1970s serve more of
     the new patients than history did, and book a few fewer kidney dead a
     100,000. Giving M4 a shape of its own, a slow start and a 1973 knee,
     departs from L6's one ramp for every row, which a find ahead shifts:
     that is a call on the design, so it is his. The ship file's Pending row.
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
   - The dialysed's part of a band's coded rate is its treated incidence at
     Canada's, since the coded rate is Canada's: in today's steady pool each
     treated patient dies once. The US's incidence first stood here, and the
     elders lost 47 a 100,000 of never-dialysed (REV-MED5's delta, P1).
   - Recommendation: keep it. Without it a default city's 1950s kidney
     failure is twice the record. Taking out the whole coded rate instead
     takes the elders' never-dialysed, against Canada's 85+ (section 1).
   - The ramp, not the city's coverage, sets it. Today's base is struck
     before coverage reaches the month, and adding coverage there would
     reach every caller of `baseFactor()`.
   - Two residues were left at the review (REV-MED5).
     - The dialysed's dying that today's base keeps under causes held at
       today's level stayed in it before M4. That double count is MED5's
       own, mended here: ★ 11. I first queued it as DLB1, taking it from
       every named cause's share. That was wrong: the named causes stand at
       their record before 1960, which held no dialysed.
     - A city short of general care after M4 books its unserved on top of
       today's share times the ramp, because the base reads the ramp, not
       the served share. At the played city's 1980s coverage of .9 that is
       a tenth of the incidence; a city with no hospital after 1998 counts
       the whole incidence twice. Queued as DLS1 (section 9).
9. ★ **The babies and children name no kidney rate today,** so their
   dialysed share is nought and their level stays the swing's (health.md
   3.1). The guard I first wrote for the swung bands could not be made red
   by mutation (their share is already nought), so it went. CausesOfDeathCheck's
   "children's todayLevel() is exactly 1" would catch a future coded rate.
   Their unserved, 11 and 8 a million a year, are booked on top of the swing.
10. ★ **DialysisCheck 2's record bound is the US's 1955 to 1950 record,
    11.1 to 18.7 a 100,000.** I had widened it to 1960's 7.6 with no need,
    since the city gives 12.87; REV-MED5 put it back. The by-decade
    comparison of the played city is CausesOfDeathCheck 15's.
    - **The checks by age are held to 1950-52.** The US's record fell
      through the 1950s mostly as doctors changed how they recorded the
      cause (DK-11's 1971 study). The model's line before dialysis is flat,
      so it is held to the decade's first three years (EARLY_YEARS).
      - The seniors are asserted too (REV-MED5). The US's rate at 70-85 lies
        between its 65-74 and 75-84 rates in each year. The seniors' 144.0
        lies between them in each of 1950, 1951 and 1952.
      - The elders' check is a restatement the mend causes, not a widened
        tolerance. With Canada's incidence in `dialysedShare()` the elders
        keep their never-dialysed, 382.3 a 100,000 before dialysis. The old
        check, within a third of the decade's mean (262.0), went red. The new
        one holds them within the US's 85 and over of 1950-52, 309.0 to
        442.2, a span of about a sixth either side, narrower than the third.
11. ★ **The rest's dialysed come out of the rest alone** (REV-MED5 P1,
    `restUndialysed()`).
    - Heart disease, stroke, cancer and diabetes stand at Canada's record
      before 1960, by their fitted H, and the record held no dialysed. Only
      the causes held at today's level in every year still hold them: the
      unnamed rest, and pneumonia and TB, whose 1900 excess R0b puts above
      today's level.
    - **The share** of today's dialysed dying not coded to kidney failure
      that is coded to those causes is 37.4%. Of the US's 2015-19 deaths
      with end-stage, diabetic or hypertensive kidney disease on the
      certificate, 242,567 of the 648,540 not coded to kidney failure are
      coded to the rest: I12, septicaemia, pneumonia and others (CDC WONDER
      multiple cause, DK-46).
      - DK-46's own N18.5-only row gives 60,585 of 119,729, .506. At .506
        the adults would lose 7.9 a 100,000 and the seniors 12.7.
      - .374 is taken because it agrees with a treated cohort's .388
        (below). The N18.5 set drops the diabetic and hypertensive end-stage
        disease that multiple-cause coding merges into E1x.2 and I12.0. The
        broad set takes in some non-dialysed kidney disease coded to diabetes,
        so the two straddle the treated.
      - A treated cohort's certificates gave 97 of 250, 38.8% (Maryland
        1980-86, Perneger, Klag and Whelton 1993, DK-45).
      - A Kaiser cohort's ICD chapters give at least 18.7%.
    - **At Canada's incidence.** Today's base is Canada's and the pool's
      incidence the US's (health.md 6), so the base holds Canada's
      dialysed: 200 a million against the US's 399 in 2023 (USRDS 2025,
      chapter 11, DK-47). One ratio serves every band; by age it runs from
      .43 to .56.
    - **What comes out:** the share times Canada's treated dying less the
      coded part `undialysed()` already takes, times one less the ramp.
      Before M4, a 100,000 a year: teens 0.30, adults 5.85, seniors 9.38,
      elders nought (their coded rate holds all of Canada's). The 1901 city
      loses 3.64. The bound I mailed, 33.2 and 86.6, was at the US's
      incidence and the whole share.
    - **Pneumonia's part,** 1.3% of the wide set, comes out of other
      causes, not pneumonia. The book's split moves by a fraction of a
      death a 100,000.
    - **The swung bands lose none.** Their level is the record's whole.
      Their unserved (★ 9) stay on top of it.
    - Recommendation: keep it.

## 4. The harnesses

- **DialysisCheck** (new, in `AllChecks` after MedicineCheck) has 160
  assertions in eleven sections. Its header lists what each proves.
  1. USRDS's figures by band.
  2. The adults' history, and check reality:
     - the 1901 city's 12.87 a 100,000 lies within the US's 11.1-18.7 before
       dialysis (1955 to 1950);
     - by age, the elders' 382.3 lies within the US's 85+ of 1950-52, 309.0
       to 442.2 (HIST290F, DK-43);
     - the seniors' 144.0 lies between the US's 65-74 and 75-84 rates in
       each of 1950-52.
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
  11. The rest's dialysed, `restUndialysed()`:
      - its two dials against their sources, and the share within a
        standard error of the treated cohort's 97 of 250;
      - its form in every band and month 1900-2100;
      - the swung bands at nought, though the babies are treated;
      - the adults and seniors lose some, Canada's below the US's, the
        elders none;
      - the whole in M4's month and nothing from the ramp's end;
      - in 1950 the rest falls by it, each named cause keeps its share at
        its history, and the two still make the whole;
      - a 1940 find loses only what its ramp does not yet serve.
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
  - **Eight more for the rest's dialysed (REV-MED5), 31 in all,** each red
    in DialysisCheck:
    - `todayLevel()` without `restUndialysed()`: sections 10 and 11;
    - `restShares()` without it: section 11's rest and whole;
    - no Canada ratio;
    - no swung guard: the babies lose some;
    - no ramp: the form and the ramp's end;
    - the coded part not taken away;
    - the share at the cohort's 97/250;
    - KIDNEY_H's 2000 knot doubled: the elders and the seniors by age.
  - **Two more after the delta (REV-MED5), 33 in all:**
    - `dialysedShare()` at the US's incidence again: section 8's 1900 rate
      and section 10's elders' share;
    - KIDNEY_H's 2000 knot at 9.0/9.9: the 11.1 bound and the elders by age.
    - One equivalent mutant stays green and proves nothing:
      `restUndialysed()` capping the coded part at the US's incidence. The
      elders' part is nought either way, and adults and seniors are coded
      below both incidences.

## 5. Checks

- **The named harnesses are green on b2af9d2df:** DialysisCheck,
  MedicineCheck, CausesOfDeathCheck, SaveFileCheck, ReadPathCheck,
  DeathRecordCheck and SicknessCheck (`target/med5-named4.txt`, exit 0).
  DialysisCheck alone is green again with section 2's check by age.
- **After REV-MED5's mends and again after its delta, the five named harnesses are green**
  (DialysisCheck 160, MedicineCheck, CausesOfDeathCheck, SaveFileCheck,
  ReadPathCheck: `batch-check.sh` on the laptop, suite OK), and so is
  `--fast`.
- **`--fast` is green on 32cf3375b,** after merging 0.9.297 (PX2).
- **The pick is ALL, 314 harnesses** (AllChecks itself changed), and the
  review is needed (saves: DataSave.java).
- **Check reality, kidney failure in the played city by decade**
  (CausesOfDeathCheck 15, per 100,000 a year, the unserved in brackets):

  | decade | pool a million | served (general care) | kidney failure dead | the record |
  |---|---|---|---|---|
  | 1950s | 0 | .00 (.79) | 29.18 (17.84) | US 18.7 (1950), 11.1 (1955) |
  | 1960s | 34 | .11 (.87) | 29.25 (15.95) | US 7.6 (1960), 6.2 (1965) |
  | 1970s | 182 | .36 (.93) | 26.12 (11.86) | US 4.4 (1970) |
  | 1980-81 | 301 | .53 (.97) | 26.19 (9.58) | US 7.4 (1980); dialysis 210 a million (US 1980), 229 (Canada 1981), 354 (US 1985) |

  - The table is the final model's, after REV-MED5's delta. The played
    city's path moves with each change: the review's read 27.12 in the
    1950s and 311 a million in 1980-81, the first mends' 27.73 and 269. The
    elders' never-dialysed, kept since the delta, add to the 1950s.
  - **The pool** sits within the record: 301 a million in 1980-81, against
    the US's 210 in 1980 and 354 in 1985, and Canada's 229 in 1981.
  - **The 1950s dead** are 29.18 against the US's crude 18.7. A crude rate
    weighs the city's ages, and the played city is older than the US of
    1950, where 0.4% were 85 or over. By age the model sits inside the
    record (DialysisCheck 2):

    | band | the model before dialysis | the US's 1950s |
    |---|---|---|
    | elders (85+) | 382.3 | 442.2 in 1950, 383.4 in 1951, 309.0 in 1952; 151.9 in 1959, mean 262.0 |
    | seniors (70-85) | 144.0 | between 65-74 and 75-84 in 1950-52 (77.0-189.3 in 1950); means 47.4 and 115.0 |
    | adults (18-70) | 11.8 | 45-54 18.8 and 55-64 34.9 in 1950 |

    - With the double count the elders were 430.0 and the seniors 180.8.
      At the US's incidence in `dialysedShare()` the elders were 334.7.
  - **The 1960s to 1980s** stand above the US's coded rates. The US's fall
    after 1950 is in part coding: the ICD revisions of 1958 and 1968, and
    the dialysed's deaths coded to heart disease. Main stood there too,
    with 21.3 in 1981 on the trace.
- **The ALL dry run is green** on the box, on c336dad1b after the 80:
  `/home/jerus/cbs/runs/cbs-gate-MED5-9mVb37e2`, gate exit 0. The suite ran
  4,039 s and exited 3, its reds all main's known ones (ChainPictureCheck,
  DenominationCheck, GroundSkipCheck, HousingDoorCheck, MonetaryCheck,
  OrderDoorCheck, PlanCheck, PowerPlanCheck, RailDrawCheck, RoadCheck);
  `unnamed.txt` is empty and the run is kept (`checks.complete`).
  - The laptop's link to the box dropped at 00:13 UTC with KeptCheck still
    running, so the laptop's log ends without the exit and the logs did not
    come home. The box's sshd had not noticed the drop, so the run went on
    and finished at 00:23. Its verdict is read from the box's `ship.log`.

## 6. Deaths and life expectancy, before and after

- **How the trace was run.** `LongPlaytest.probeCity`, the played city of
  section 15, ran to January 2025 on main e9b5a6d2f (before) and this
  branch's final model, with REV-MED5's mends (after). It used scratch
  saves only. The script is `Med5Trace`, scratch, which reads the pool by
  reflection. It ran before REV-MED5's delta, which keeps the elders'
  never-dialysed in their base before 1999: up to 47.5 a 100,000 elders a
  year more. The 80 (section 7) reads the final model.
- **The paths part early, so this is one seed's story.** From 1902 the two
  cities diverge. By 1971 the after city has 13,056 people against 7,079.
  The model before the rest's mend took another path again, with 2,869.
  So the other causes, the dead a thousand and e0 differ mostly by the two
  cities' paths, not by MED5, and the 80-run ensemble (section 7) judges
  the effect.
- **The kidney columns are MED5's own.** Before M4 the unserved are 16.8 to
  23.6 a 100,000. The pool fills from 1961, 105 a million in 1971, and
  reaches 1,260 to 1,530 a million from 2001.

Each cell is before / after:

| year | people | dead a 1,000 | e0 | kidney failure a 100,000 | pool a million | unserved a 100,000 | served | general care |
|---|---|---|---|---|---|---|---|---|
| 1901 | 124 / 124 | 29.93 / 29.98 | 61.27 / 61.21 | 34.37 / 44.47 | 0.0 | 23.61 | 0.000 | 0.816 / 0.816 |
| 1921 | 1915 / 1883 | 24.18 / 24.26 | 50.20 / 50.03 | 16.43 / 25.68 | 0.0 | 16.82 | 0.000 | 0.646 / 0.612 |
| 1941 | 1807 / 2652 | 22.31 / 18.37 | 52.37 / 58.38 | 15.42 / 24.60 | 0.0 | 16.75 | 0.000 | 0.635 / 0.755 |
| 1951 | 1849 / 3085 | 19.57 / 14.78 | 58.54 / 64.47 | 17.27 / 24.75 | 0.0 | 17.73 | 0.000 | 0.684 / 0.892 |
| 1961 | 3239 / 7342 | 15.68 / 18.16 | 64.83 / 63.05 | 16.09 / 29.19 | 3.3 | 17.30 | 0.031 | 0.886 / 0.920 |
| 1971 | 7079 / 13056 | 17.13 / 17.77 | 63.76 / 61.99 | 19.58 / 27.77 | 105.3 | 13.86 | 0.246 | 0.853 / 0.841 |
| 1981 | 8847 / 16289 | 16.03 / 15.87 | 66.97 / 65.44 | 21.34 / 26.29 | 278.5 | 9.93 | 0.514 | 0.926 / 0.933 |
| 1991 | 10731 / 20005 | 15.70 / 15.82 | 68.91 / 66.89 | 23.16 / 28.12 | 680.2 | 7.60 | 0.751 | 0.922 / 0.926 |
| 2001 | 16150 / 30711 | 15.05 / 15.79 | 69.64 / 67.63 | 23.18 / 25.22 | 1263.4 | 1.47 | 0.961 | 0.977 / 0.961 |
| 2011 | 18160 / 38208 | 13.93 / 15.99 | 70.69 / 67.56 | 17.56 / 21.30 | 1534.1 | 1.72 | 0.956 | 0.998 / 0.956 |
| 2024 | 26178 / 71553 | 14.76 / 15.54 | 71.15 / 68.73 | 17.59 / 18.78 | 1443.9 | 0.82 | 0.979 | 0.989 / 0.979 |

The other named causes, a 100,000 a year, before / after:

| year | heart | stroke | cancer | diabetes | pneumonia | TB |
|---|---|---|---|---|---|---|
| 1901 | 446.97 / 446.86 | 251.62 / 251.46 | 278.08 / 278.01 | 27.46 / 27.45 | 466.63 / 466.86 | 294.93 / 294.79 |
| 1921 | 352.02 / 345.37 | 169.06 / 165.80 | 234.62 / 230.15 | 39.29 / 38.19 | 233.07 / 233.92 | 207.62 / 219.22 |
| 1941 | 452.36 / 419.53 | 124.76 / 116.18 | 259.71 / 240.56 | 49.45 / 45.42 | 147.37 / 141.91 | 112.22 / 96.78 |
| 1951 | 490.92 / 400.47 | 132.81 / 107.56 | 285.70 / 229.84 | 48.19 / 40.18 | 93.98 / 91.64 | 25.88 / 21.82 |
| 1961 | 431.42 / 487.99 | 118.50 / 134.22 | 272.79 / 315.73 | 41.32 / 46.45 | 65.54 / 74.79 | 10.92 / 11.35 |
| 1971 | 425.70 / 435.06 | 113.75 / 116.39 | 324.50 / 331.20 | 44.08 / 44.96 | 48.44 / 48.81 | 5.97 / 6.11 |
| 1981 | 380.11 / 372.24 | 88.84 / 86.86 | 360.30 / 351.63 | 44.70 / 43.65 | 25.73 / 24.38 | 0.30 / 0.29 |
| 1991 | 319.43 / 315.10 | 75.23 / 74.09 | 386.42 / 382.18 | 44.69 / 43.99 | 27.89 / 26.77 | 0.32 / 0.31 |
| 2001 | 275.09 / 284.50 | 71.01 / 73.46 | 362.51 / 376.62 | 46.32 / 47.90 | 28.23 / 28.87 | 0.32 / 0.33 |
| 2011 | 223.32 / 246.87 | 55.69 / 61.75 | 321.31 / 350.80 | 32.86 / 36.05 | 28.27 / 31.46 | 0.32 / 0.35 |
| 2024 | 235.69 / 240.62 | 56.56 / 57.77 | 296.20 / 302.77 | 25.36 / 25.90 | 33.00 / 33.67 | 0.36 / 0.37 |

- **The trace with the double count**, before the mend (d925827e7), showed
  why it had to go: kidney failure 34.6 a 100,000 in 1951 and 36.5 in 1961.
  The tables above are the final model. The trace before the rest's mend
  (ya3) read kidney failure at 25.4 to 27.6 a 100,000 in 1921-61 and
  .254 served in 1971: the same story on another path.

## 7. The ensemble

On the orchestrator's go after REV-MED5's delta 2: one 80 on the gate box,
on 664445501, against main's newest baseline, `docs/ensemble/0.9.293.md`
(MED4's, on 5b5ce7c13). 80 of 80 runs in 27.4 minutes. Its `baseline.md` is
`docs/ensemble/MED5.md`.

- **The verdict: PASS.** Hard criteria 10 of 10; 24 of 25 counted; no
  verdict changed. M1 is 0 and F1 0 of 16 in every policy. H2 is VACUOUS
  and H1 RETIRED, as on the baseline. A2 (info) fails as on the baseline.
- **The scores beside the baseline's:**

  | policy | id | MED5 | 0.9.293 |
  |---|---|---|---|
  | AUTO2 | A1 | 2.73% [2.17% to 3.38%], 14/16 in band | 2.78% [1.93% to 2.97%], 16/16 |
  | AUTO2 | A2 | 22 [12 to 54], FAIL | 20 [11 to 40], FAIL |
  | AUTO2 | A3 | 0 [0 to 5]; 100.00% | 0 [0 to 11]; 99.99% |
  | ZERO_SLACK | S1 | 3.48% [0.47% to 8.16%], 16/16 within | 2.92% [0.16% to 7.33%], 16/16 |
  | SHOCK | K1 | 20.56% [18.03% to 22.16%] | 20.26% [16.93% to 23.18%] |
  | SHOCK | K2 | 1.57%; -0.21% | 1.67%; -0.07% |
  | HIGH | R1 | -3.52% | -3.37% |
  | HIGH | R2 | 0.79% | 0.97% |
  | HIGH | R3 | -3.11%, 1 above +1 pt | -3.12%, 0 above |
  | ALL | T1 | 16/16, m748 [586 to 2,288] | 16/16, m746 [640 to 2,024] |
  | AUTO2 | T2 | 4,593,850 [143,151 to 6,832,594] | 5,023,574 [284,761 to 8,225,705] |
  | ZERO_SLACK | T2 | 2,883,170 | 2,936,628 |
  | ZERO_HOT | T2 | 5,834 | 5,932 |
  | SHOCK | T2 | 63,222 | 56,954 |
  | HIGH | T2 | 25,744 | 26,980 |
  | ALL | pairing | 64/64 | 64/64 |

- **The people, against the baseline by seed.** The baseline's runs are
  still on the box (`~/cbs/tools/5b5ce7c13.../target/ensemble/MED4`); the
  population is read from both trees' CSVs at the same months. AUTO2:

  | month | MED5 median | 0.9.293 median | ratio | seeds above | Welch's t, logs | sd of logs |
  |---|---|---|---|---|---|---|
  | 240 | 5,072 | 5,260 | .96 | 9/16 | -.37 | .34/.37 |
  | 480 | 7,142 | 6,628 | 1.08 | 7/16 | -.28 | .38/.43 |
  | 600 | 18,418 | 15,714 | 1.17 | 10/16 | +.08 | .56/.59 |
  | 720 | 34,304 | 35,302 | .97 | 9/16 | +.02 | .61/.84 |
  | 960 | 92,808 | 92,803 | 1.00 | 8/16 | -.21 | .87/1.02 |
  | 1200 | 208,342 | 202,166 | 1.03 | 8/16 | -.12 | 1.06/1.20 |
  | 1800 | 1,705,810 | 1,663,342 | 1.03 | 7/16 | -.04 | 1.33/1.28 |
  | 2400 | 4,593,850 | 5,023,574 | .91 | 9/16 | +.11 | .91/.86 |

  - Every median from month 480 to 1,200 is within 1.5x (.97 to 1.17), and
    no |t| reaches .4. By the README's "Reading a lag" this says nothing, so
    no control was run.
  - Seed by seed the ratios run from .08 (seed 10 at 1,200) to 4.54 (seed 0),
    both ways: the trees part in the founding, as the kidney dead move from
    1900. Seeds do not pair (the README's r of .1 to .3), so these are
    two samples, not sixteen pairs.
  - The other policies' finals: ZERO_SLACK .98 of the baseline's median
    (t -.20), ZERO_HOT .98 (-.38), SHOCK 1.11 (+.31), HIGH .95 (+.18).
    ZERO_HOT stands at 1.27 at month 240 (t +1.68, within 1.5x); its final
    is .98.
- **Why so little:** the mend adds about 8 kidney dead a 100,000 a year
  before M4 (the 1901 city's 4.62 to 12.87), well under 1% of the city's
  deaths. After M4, as dialysis ramps up, the extra deaths fall away.
- The CSVs carry no deaths by cause or life expectancy. Those, and the pool,
  are section 6's trace and section 5's tables.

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
- **Services' 1900 figure** for kidney failure reads 12.9 a 100,000, where
  it read 4.6.
- No screen shows the pool yet.

## 9. What is left

- **DLB1 is gone:** mended in this batch (★ 11), from the rest alone.
- **DLS1 (queued): the served share where the base is struck.** The brief:
  - After M4, `undialysed()` and `restUndialysed()` read M4's ramp, not
    `KidneyPool.servedShare()` (coverage times the ramp). So today's base
    keeps the dialysed's dying at the ramp's share while one less the
    coverage of the incidence is booked unserved on top.
  - At the played city's 1980s coverage of .9 that is a tenth of the
    incidence counted twice. A city with no hospital after 1998 counts the
    whole incidence twice.
  - The base is struck before coverage reaches the month (★ 8). The mend
    hands the month's served share to where the base is struck, and so to
    every caller of `baseFactor()`, `todayLevel()`, `namedShares()` and
    `restShares()`: the cohorts in `Game.advanceDemographics`, and
    CausesOfDeathCheck's, MedicineCheck's and DialysisCheck's readings.
  - What must hold: a city at coverage c after the ramp's end books
    (1 - c) of the incidence unserved and its base loses the dialysed's
    dying at (1 - c). A city at full coverage is today's to the bit. A city
    with none dies of kidney failure as a city before M4. DialysisCheck 6
    and 10-11 restated, each red by mutation.
- **Pending for Jerus, MED5-A: M4's own shape** (★ 4, the ship file's
  Pending row). 1971's pool, 105 to 122 a million on the traces, is 2 to 3
  times the US's record, about 50 in 1972: the ramp's line through nought
  runs ahead of the real S-curve, and the 1960s and early 1970s book a few
  fewer kidney dead a 100,000. Contract 1 puts what a batch leaves undone
  under Pending (REV-MED5's delta).
- **Not mended, not queued (REV-MED5's two, my call):**
  - **The adults' pool ages at the band's mean** (`follow()`, KidneyPool
    :360), though its patients are mostly 50-69. So too few move up to the
    seniors: the adults' pool runs larger and the seniors' smaller than the
    patients' ages would give. The total barely moves. Mending it needs the
    pool's age mix within the band, a dial of its own.
  - **In a month of arrivals, the leavers are taken over the grown band**
    (:371). That is second order: the leavers' share times the arrivals'
    share, a few millionths of the pool a month.
  - The two ageing biases move no deaths in a month that serves anybody.
    The pool's size enters deaths only in a month that serves nobody
    (KidneyPool :326, :332).
- **No HistorySave series for the pool** (★ 6). A screen that shows the pool
  adds the series with itself.
