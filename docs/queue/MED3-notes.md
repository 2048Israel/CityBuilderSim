# MED3 notes: health, the medical rows' steps

Brief: `QUEUE.md`'s MED3 row and `docs/studies/health.md` §10.2 (§4, ★4 (a),
★5 (a)). Built by MED3 (Claude) on `batch/MED3`, 2026-12-07, from main at
3f84a1bb5.

## 1. The brief against the source

- **Red on main.** `CausesOfDeath.STEPS` held R2f's six steps on 1900's
  causes and none on today's; `research.json` had none of M11, M13-M18, M21,
  M22 or L6, so the new `MedicineCheck` section 8 was red on every one of them.
- **"History holds each step"** (R2f's rule: a city that finds a row N months
  ahead takes its step N months early; `ahead()` is the product of
  (1 - (1 - f) q) / (1 - (1 - f) p)). The premise held for some causes and
  failed in four places. Where history is flat across a step's ramp, a city
  that finds the row ahead goes below the path and then comes back up.
  1. The elders' heart H is flat (MED2's ELDER k = 0).
  2. The babies' pneumonia H was 1 (a swung band).
  3. The teens' diabetes knots fell 33% over 1922-25, against the .54 step.
  4. The adults' diabetes knots rose across the ramp.

  I built each to its cause; section 3 gives the calls.
- **M14 joins general care's stays "if its share of stays is sourced".** It
  is not sourced. The drug-coated stent's figure is repeat
  revascularisation, and a repeat is a second admission, not a longer stay.
  So M14 is a dated entry (★5 (a)).
- **The ensemble does not score health.** `score.py` and `Ensemble.java` read
  no deaths and no life expectancy. Section 6's before and after come from
  section 15 of `CausesOfDeathCheck` and from a scratch trace of the same
  city.

## 2. What was built

- **`CausesOfDeath`.**
  - **The steps.** Each factor is a `static final` dial with its sourced
    sentence, computed from its parts: PM2 by band, M7, M10, L6, M13, M17
    and M11.
  - **Who each step reaches.** `Step` gained the bands it acts in and
    `named`: a named step acts on the cause's named share of today's base,
    not on 1900's excess.
  - **Two readings of a step.** `ahead(cause, band, month, rows)` takes the
    excess's steps and `aheadNamed` the named ones. The 3-argument `ahead`
    is gone.
  - **The rates.** `rates()` now takes `ahead` band by band. It is
    bit-identical when nothing is found ahead.
  - **Today's level.** `todayLevel(band, month, rows)` is the band's today's
    level, with history and the steps found ahead. `baseFactor` returns it
    for unswung bands.
  - **The 4-argument `keptFactor`.** A swung band's today's level is added to
    what the swing keeps, so the swing's excess stays the swing's. This is
    `kept + (t - 1)` when kept >= 1, else `kept x t`.
  - **The shares.** `namedShares` and `restShares` divide by that level.
    Where t == 1 they take the old formulas exactly.
- **Knots and history.**
  - The diabetes knots at 1922 and 1925 (DK-9).
  - The babies' pneumonia history, `PNEUMONIA_BABY_H`: 1/0.61 to 2002,
    ramped to 1 in 2006 (PCV7, G-M9).
- **`Game`.** One line: the cohorts' kept factor takes the month and the rows
  (the 4-argument `keptFactor`).
- **`research.json`.**
  - Ten rows in date order. Their work comes from research-1996-2024 §3.2.
    `touches` names each step's dial; the dated entries read "nothing: a dated
    entry (health.md 4)".
  - L6 is a LAW row, `kindNote` "a law", with no fee.
  - M14 needs M7.
  - The readme now counts 113 entries (it said 101: E25 and L9 had not been
    added).
- **`MedicalRows.CODES`** is the medicine rows in file order, then L6.

## 3. The calls (★)

- **Named or excess.** Today's causes are named shares of the base, so their
  steps act on the named share (`named`). 1900's causes keep R2f's steps on
  the excess. Recommended, and taken.
- **The heart steps (M7, M10, L6) act on adults and seniors only.**
  - Wijeysundera's Ontario decomposition [HD-24] covers ages 25-84.
  - The elders' heart H is flat (k = 0), so history cannot hold the step
    there.
  - The other way would give elders the steps and lift their H to hold them,
    which refits MED2's k. That was not this batch's to do.
- **The cancer steps (M13, M17) act on the unswung bands.** Teens, adults,
  seniors and elders. In the swung bands the swing owns the level.
- **The teens' insulin step is .58, not .54.**
  - DK-9's 1922 and 1925 knots fall .58 exactly. .58 is 2.9/5.0 (DK-9, §2c).
  - At .54 history could not hold the step.
  - The adults' step is .931 (1 - .15 x .46). The knots fall at most .931,
    and the adults' fall over the ramp is .916.
- **M11 acts on the babies.** It holds through a new babies' pneumonia
  history and the additive kept level (section 2).
- **L6 is a law row**, last in `CODES` (★4 (a)).
- **Dated entries (★5 (a)): M14, M15, M16, M18, M21 and M22.** They carry no
  sourced step on a cause the game names.
  The reasons are the study's (health.md §4's table):
  - M14: see section 1.
  - M15: children's diarrhoea deaths were one to seven a year before it.
  - M16: the girls vaccinated in 2007 reach cervical cancer's ages after
    2035.
  - M18: about 17 drug-resistant cases a year in Canada.
  - M21: SELECT's 0.80 is a trial result; Canada's heart rate was flat
    2019-23 (HD-28).
  - M22: -82.6% in trials, little uptake by 2024.
- **The factors, from their parts.**

  | step | factor | parts |
  |---|---|---|
  | M7 | .97844 | .08 of Ontario's coronary fall (.35) x the ischaemic share (.77) |
  | M10 | .93801 | .23 x .35 x .77 |
  | L6 | .9439 | (1 - .83) x the attack share, 2004 (.33) |
  | M13 | .99838 | 203/62,672 x .5 |
  | M17 | .99510 | .0153 x (1 - .68) |
  | M11 | .61 | babies' pneumonia admissions -39% (G-M9) |
  | PM2, teens | .58 | 2.9/5.0 (DK-9) |
  | PM2, adults | .931 | 1 - .15 x .46 (DK-9) |

- **Source corrections.**
  - M11's -39% is G-M9 (Grijalva). health.md §4 has it as G-M8.
  - M15's -75% stays is G-M13.

## 4. The harnesses

- **`MedicineCheck`**, 488 OK (530 after the review's mends).
  - Section 1, restated: the medicine rows in file order, then the law rows
    that have a step, equal `CODES`. Every `STEPS` code is in the catalogue
    and in `CODES`.
  - Section 3 sweeps every cause and band to 2100 for `ahead`, `aheadNamed`,
    `todayLevel` and `keptFactor`.
  - Section 4 covers the excess's steps only.
  - Section 7 reads adults, and adds one all-bands assertion.
  - **Section 8, new, 233 assertions:**
    - 8a: history holds each step.
    - 8b: the factor is reached at the ramp's end, and a city that finds the
      row 10 years early takes it 10 years early.
    - 8c: the step acts in its bands and part only.
    - 8d: what the band dies of moves by the step.
    - 8e: the dated entries move nothing.
  - Mutations, each red:
    - (i) M7 given every band: "M7's step on HEART in BABY: history holds it".
    - (ii) the babies' pneumonia line dropped: "M11's step on PNEUMONIA in
      BABY: history holds it".
    - (iii) `INSULIN_TEEN = .54`: "PM2's step on DIABETES in TEEN: history
      holds it".
    - (iv) the band filter dropped: "the factor is reached at its ramp's end"
      and 8c.
    - (v) the named filter dropped: "PM2 ... it touches no excess of 1900:
      ahead() is exactly 1".
- **`CausesOfDeathCheck`**, 350 OK.
  - Section 12: the babies' pneumonia H, the children's H, and the teens'
    1925/1922 ratio, which equals `INSULIN_TEEN`.
  - Section 13: a conservation sweep with the 4-argument `keptFactor` (6
    readings x 2,412 months x f in {.4, 1, 4}), the babies' pneumonia share,
    and a law check on `keptFactor`'s formula.
  - Section 14, restated: the children's `todayLevel` is exactly 1. The
    babies' is exactly 1 from 2006 and above 1 before. The 4-argument
    `keptFactor` equals the 2-argument from 2006.
  - Mutations, each red:
    - (i) `keptFactor` as `kept x t` in both branches: the law check. The
      sweep alone did not catch it, so the law check was added.
    - (ii) `restShares`' swung branch changed: section 13.
- **`ResearchCheck`**, restated:
  - the counts: 113 entries, MEDICINE 26, LAW 20, needs 31 on 27 entries;
  - the dates, the study's tail, the late history and the work.

### The review's mends (REV-MED3, SHIP on 984fbb872)

- **The ramps start at their rows' months.** L6's ramp started in
  January 2004, nine months before its October 2004 row; M13's four months
  before May 2001, M17's two before March 2011. A city that found L6 ahead
  took 37.5% of the step at its find, and section 8b's fixture read the find
  before it was made. `SMOKING_BAN_FROM`, `IMATINIB_FROM` and
  `CHECKPOINT_FROM` are now the rows' months (October 2004 to October 2006,
  May 2001 to May 2006, March 2011 to March 2016); the other named steps
  already started at or after their rows (PM2 January 1922 on its row, M7 and
  M10 the January after, M11 2002). Section 8 now reads its ramps by month,
  not by January, and causes it: a city that found the row ten years ahead
  has `aheadNamed()` 1 in its find month, moves at most one month of the
  ramp the month after, and every named step starts no earlier than its row.
  Mutation: `SMOKING_BAN_FROM = 2004` puts five assertions red (the start,
  and the find and the month after in adults and seniors). MedicineCheck 530
  OK, CausesOfDeathCheck 350 OK.
- **The label.** CausesOfDeathCheck's "1 for babies and children" now says
  it holds for today's five; the babies' pneumonia, a cause of 1900, has its
  own history below it.
- **Found, not this batch's: R2f's PM5.** `PENICILLIN_FROM` is 1940 and the
  row is June 1943 (month unknown), so a 1900 city that finds penicillin
  ahead takes about 85% of its childbirth step at its find. It is main's
  (R2f), on the excess, and moving it moves every 1900 city that finds
  penicillin early; MedicineCheck section 8's new start check covers the
  named steps only. Queued as PEN1 (the ship file): a small batch sets it to the row's month
  and extends the start check to every step.

## 5. Checks

- `./batch-check.sh --fast`: compile OK, maps regenerated, 0 firm Stale
  findings.
- The named run on the box, 12 harnesses, exit 0 (838 s): MedicineCheck,
  CausesOfDeathCheck, ResearchCheck, ResearchViewCheck,
  ResearchPreviewCheck, ModernRowsCheck, SaveFileCheck, ReadPathCheck,
  PanelPagesCheck, DiscoveryCheck, HealthCheck and LongPlaytest.
- `tools/pick.sh origin/main HEAD`: ALL, 311 harnesses (Game.java has 267
  readers). Review: "not needed - no money, saves or threading in the diff".
  The stranger's review is owed anyway: the diff restates checks
  (MedicineCheck sections 1 and 4, CausesOfDeathCheck section 14,
  ResearchCheck's counts).
- **Saves.**
  - No new field and no format bump.
  - `Research` saves its finds by code, so an old save loads with the new
    rows unfound.
  - A today-founded city (`MedicalRows.TODAY`) takes no step ahead.

### 5a. The ALL dry run, rgO3VBeK: three reds, known by name

`/home/jerus/cbs/runs/cbs-gate-MED3-rgO3VBeK`, on the gate box, ran 719b80246
on main 3f84a1bb5. The suite took 3,352 s and exited 4, the gate exited 1.

- **What was red:** ten unnamed lines in three harnesses, all of them NEW.
  None is in `docs/notes/gate.txt` or the known reds. All three harnesses
  were green on main in UX26's gate run (`cbs-gate-UX26-vC1GdnaN`).
- **The ssh connection dropped.** It was reset at about 10:15, so the
  laptop's `gate.sh` reported "gave no exit". The box's run went on by
  itself and finished at 10:38.
- **The orchestrator's call (06:41) was rule 3:** a red caused outside the
  batch passes by name. MED3 touches none of these classes. Its 1900 city
  parts from main's at month 2, by the 1.6e-5 that REV-MED3 accepted (the
  babies' pneumonia history, section 6). Each red is a latent fault in the
  tree that the new path exposes.

1. **KeptCheck 33**, "the land office with a short buy said (the vault's
   dollars) opened: the redraw and the next equal a page built new". The
   city is the month-1044 land office (section 29).
   - **The difference:** the kept "THE LAND IS NOT BOUGHT" label carries
     `-fx-min-width=-Infinity` (USE_PREF_SIZE), and a fresh page lacks it.
     The look is at line 152, from character 85, twice.
   - **The cause:** MED3's city draws 316 nodes there, against main's 300.
     The redraw reuses a node that had a min width set, and never resets it.
   - **Filed:** queued as KMW1 (UI), a kept node resets the min width it does
     not own. It comes with a caused fixture, red on main.
2. **ChainPictureCheck 5**, "the played m2406 city's retired Automotive has
   no works, stock or trade edges". This is a premise on the played path,
   not a law. The check's own javadoc says the long fixture lost its last
   Vehicle Works at m1869 through the lender-bleed rule, which held on main's
   path. On MED3's path Automotive is not retired that way at m2406.
   - **Filed:** queued as CPR1. The check causes the retirement in its own
     fixture, as UX26's five pairs do. The law (a retired sector has no
     works, stock or trade edges) stays asserted on the played city for
     whichever sector is retired there.
3. **HomeMarketCheck 29**, three lines, each "every figure of the two ways
   agrees to the cent (the market, the positions, the titles, the cash, the
   bank, Real Estate's debt): ledger.titles has 23 rows against 24". The
   three are: the asks as they stand; a cell short of savings; Real
   Estate's vacant homes let.
   - **The twins match main's to 1e-8.** Each has 172 cohorts in 5 classes,
     36 lots and 1,606 asks. Sold: 5.059351871 against main's 5.059351737,
     and 4.450918334 against 4.450918319.
   - **The cause:** the aggregate closing and the one-by-one closing book
     the titles ledger one row apart, at a threshold. That is HomeMarket's
     own equivalence, and MED3 changes no HomeMarket line.
   - **Filed:** owned by RES5, which is on the queue and rewrites this code.
     The orchestrator tells RES5 that its dry run, on the main MED3 ships
     onto, turns the rows green or traces and keeps them.

The five assertion lines have their `## known-reds` rows in the ship file;
the "exit 1" and "N FAILED" lines follow them. `sh tools/known-reds.sh MED3
docs/queue/MED3-ship.md` exits 0. The gate reuses rgO3VBeK.

## 6. Deaths and life expectancy, before and after

**The city.** Section 15 of `CausesOfDeathCheck` plays the default 1900 city
(`LongPlaytest.probeCity`). Both columns below are from the gate box:

- before is UX26's gate run on main;
- after is MED3's named run.

**The targets** are Statistics Canada's life tables [LT-N]. The percentages
are each band's deaths against the table's; all are inside section 15's
tolerances on both trees.

| year | band | before | after |
|---|---|---|---|
| 1921 | babies | -6.5% | +6.1% |
| 1921 | children | +9.3% | +19.7% |
| 1921 | teens | +95.6% | +103.4% |
| 1921 | adults | +37.6% | +41.0% |
| 1921 | seniors | +30.0% | +32.0% |
| 1921 | elders | +51.6% | +53.0% |
| 1951 | babies | +49.6% | +103.2% |
| 1951 | children | +85.3% | +125.4% |
| 1951 | teens | +99.5% | +128.9% |
| 1951 | adults | +14.4% | +19.0% |
| 1951 | seniors | +18.7% | +34.5% |
| 1951 | elders | +9.1% | +36.1% |
| 1981 | babies | +381.0% | +627.7% |
| 1981 | children | +36.0% | +131.5% |
| 1981 | teens | -31.2% | +5.5% |
| 1981 | adults | -17.6% | -7.5% |
| 1981 | seniors | +8.4% | +28.9% |
| 1981 | elders | +17.7% | +62.5% |

**The trace.** A scratch trace of the same city on the laptop, deaths per
100,000, before to after. Life expectancy is `CityMeasures.lifeTable` on the
year's deaths by band. Its target is the life tables' e0 [LT-N]: 59.73 in
1921, 68.51 in 1951 and 75.39 in 1981.

| year | heart | stroke | cancer | diabetes | pneumonia | TB | life expectancy |
|---|---|---|---|---|---|---|---|
| 1921 | 344 to 341 | 165 to 164 | 229 to 227 | 37.4 to 37.9 | 227 to 228 | 200 to 202 | 54.5 to 53.6 (59.7) |
| 1951 | 442 to 504 | 120 to 137 | 255 to 298 | 43.6 to 48.5 | 92 to 105 | 25.5 to 27.0 | 60.7 to 57.2 (68.5) |
| 1981 | 328 to 387 | 76 to 91 | 311 to 368 | 38.7 to 45.5 | 21 to 27 | 0.3 to 0.3 | 69.7 to 65.6 (75.4) |
| 2001 | 291 to 291 | 75 to 75 | 386 to 383 | 49.4 to 49.1 | 30 to 30 | 0.3 to 0.3 | 68.2 to 66.3 |
| 2011 | 239 to 244 | 59 to 61 | 344 to 348 | 35.2 to 35.7 | 30 to 31 | 0.3 to 0.3 | 70.0 to 68.3 |
| 2024 | 236 to 232 | 57 to 56 | 296 to 294 | 25.4 to 25.1 | 33 to 32 | 0.4 to 0.4 | 70.5 to 71.1 |

**Why the two columns differ: the city's path, not the steps.** A second
trace wrote every month of both cities to December 1985.

- **No step acts in this city.** It finds no medical row, and its
  `medicalRows()` is TODAY (it is not founded unfitted), so every step's
  `ahead` is exactly 1 in both trees.
- **What does act** is the history MED3 added to hold the steps:
  - the diabetes knots at 1922 and 1925;
  - the babies' pneumonia at 1/0.61 before 2002, which adds about 0.44% to
    the babies' today's level.
- **How the paths part.**
  - Month 1 is bit-identical.
  - Month 2's deaths differ by 1.6e-5 of themselves (the babies), and the
    people by 2e-5 at month 120.
  - The people first part by over 1% at month 264, in 1922, through the
    1918-20 influenza years.
  - By December 1985 the branch's city has 8,585 people against 6,956.
- **So these columns are one draw of a chaotic path,** about a quarter
  larger on the branch, and every band's deaths move together with it.
  - Where the paths are close, the causes are within a few per 100,000 and
    life expectancy is within a year: 1921 and 2024.
- **The steps' own effect** is what `MedicineCheck` section 8 asserts. The
  ensemble's 80 (section 7) judges whether the paths move systematically.

## 7. The ensemble

One 80 on the gate box, label MED3, classes of dcf3b2829 (main 3f84a1bb5,
0.9.290, plus MED3), scored against main's newest baseline,
`docs/ensemble/0.9.288.md`; committed as `docs/ensemble/MED3.md`.

**Verdict: PASS.** 80 of 80 runs, none short; criteria 24 of 25 (H2 vacuous,
H1 retired, neither counted); the hard criteria 10 of 10 (M1 and F1 in every
policy: no money audit failed, no LongPlaytest finding); changed verdicts
none. A2 fails on both sides, as it did in 0.9.288 and in 0.9.286 before it.

| policy | id | MED3 | 0.9.288 |
|---|---|---|---|
| AUTO2 | A1 inflation m240-end | 2.68% [2.04 to 3.40], 14/16 in band | 2.55% [2.28 to 3.61], 15/16 |
| AUTO2 | A2 longest spell over 10% | 22 [12 to 28], FAIL | 21 [13 to 32], FAIL |
| AUTO2 | A3 deflation; final/peak | 0 [0 to 10]; 100% [94.84 to 100] | 0 [0 to 5]; 100% [98.79 to 100] |
| ZERO_SLACK | S1 | 3.21% [0.82 to 4.52], 16/16 | 2.86% [1.80 to 8.01], 16/16 |
| SHOCK | K1 | 21.02% | 20.74% |
| SHOCK | K2 | 1.77%; -0.23% | 1.91%; -0.35% |
| HIGH | R1 | -3.90% | -4.12% |
| HIGH | R2 | +1.46 pt | +1.77 pt |
| HIGH | R3 | -3.43%, 0 above +1 pt | -3.57%, 0 above +1 pt |
| ALL | T1 40,000 people | 16/16, m758 [627 to 1,256] | 16/16, m738 [626 to 1,430] |
| AUTO2 | T2 final people | 4,815,034 (0.96x) | 5,030,442 |
| ZERO_SLACK | T2 | 3,004,578 (0.96x) | 3,125,596 |
| ZERO_HOT | T2 | 6,342 (0.96x) | 6,601 |
| SHOCK | T2 | 54,477 (0.78x) | 70,195 |
| HIGH | T2 | 21,935 (0.90x) | 24,418 |

**Reading the lag** (tools/ensemble/README.md, "Reading a lag"): every
policy's median people stand within 1.5x of the baseline's (0.78 to 0.96),
which says nothing; no control is owed. AUTO2's range is narrower than the
baseline's at both ends (3.4 to 9.0 million against 1.0 to 8.2).

**Deaths by cause and life expectancy.** The 80 does not show them: its
columns (`Ensemble.columns`) carry people, prices, money and the works, and
`-Densemble.extra` takes only argument-free getters, so neither a cause's
deaths nor CityMeasures' life expectancy can be read there. Section 6's
section 15 and trace are this batch's figures for them.

## 8. For the manual

Not this batch's to publish. For the next edition:

- **The Research tab's medicine list.** It gains PCV7 (2000), imatinib
  (2001), the drug-coated stent (2003), the rotavirus and HPV vaccines (2006),
  checkpoint immunotherapy (2011), the all-oral cure for drug-resistant TB
  (2019), GLP-1 drugs (2021) and the RSV vaccine at 60 and over (2023). The
  law list gains the workplace smoking ban (2004).
- **What a find does.**
  - A city founded the 1900 way that finds insulin, angioplasty, statins,
    the smoking ban, imatinib, checkpoint immunotherapy or PCV7 ahead of the
    world takes that row's fall in its cause that many months early.
  - Each acts in the ages the evidence covers: heart steps in adults and
    seniors, the cancer drugs from the teens up, PCV7 in babies.
  - The rest are dated entries, found and shown but moving no cause.

## 9. What is left

- **ServicesScreen.lowers()** is UX20's screen. Its words name only R2f's
  rows; naming the new ones is a screen batch's.
- **The elders' heart steps** wait on an elders' heart history that is not
  flat (LTC1, or a refit of MED2's k).
- **The adults' diabetes H across 1922-25** is an estimate from DK-9's
  by-age rates, averaged over two age groups. A sourced adults' series would
  replace it.
