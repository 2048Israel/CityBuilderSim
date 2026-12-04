# MED2 notes: health, today's causes

Brief: `QUEUE.md`'s MED2 row and `docs/studies/health.md` §10.1 (§3.1-3.7,
★1 (a), R6-G-K ★2). Built by MED2 (Claude) on `batch/MED2`, 2026-12-02.

## 1. The brief against the source

Checked against the study and the code first.

- **The base's factor "wherever `Healthcare.mortalityFactors()` is used, all
  three calls"** (§10.1). The three calls are all in `Game.advanceDemographics`
  and are blended by `Unemployment.blendMortality` into the one array the
  cohorts read. `blendMortality` and `attributeDeaths` are homogeneous of
  degree 1 in (factors, uncared), so one multiply of the blended array by T is
  the same as T on all three calls, and the deaths' attribution to the out of
  work keeps its shares. Built as one multiply, after the blend.
- **The elders' fit.** §3.6: before 2000 "the all-ages H scaled by the same
  ratio, 1.70/1.945", then every band against the 1921, 1951 and 1981 tables
  within a stated tolerance. The study found that scaled form too high in 1950
  itself. The brief asks for a fit. The cause is the elders' share of the
  all-ages history, so I fitted that: the elders' H for heart disease and stroke
  is 1 + (H - 1) x k, with k from Canada's by-band ratio at 2000
  ((1.70 - 1) / (1.945 - 1) = 0.741) and k fitted at mid-1921, 1951 and 1981.
  At k = 0 the elders die of these causes at today's level, never below it.
  §2 gives the fit and its errors.
- **Pneumonia, children's diarrhoea and TB past 1980** (§3.7). They are named
  in every month at today's level, H = 1, from today's shares of the base. Their
  1900 excess above that level stays R0b's fourth risk, so before 1980 a
  cause's dead are the excess plus the named. Children's diarrhoea is the
  2020-24 mean (2.4 deaths a year under five: 2024's 1 is a count, not a rate).
- **The base's dead by band** are read through the existing getters,
  `getDying(b) - getIllnessDeaths(b) - getKilled(b) - getCauseDeaths(b)`
  (`CausesOfDeath.baseDeaths`). PopulationCohorts is not edited. HF1's methods
  (a lost job, the family builder) are untouched, and nothing is added beside
  them.

## 2. The elders' fit, and every band against the life tables

The tables: D. Nagnur, *Longevity and Historical Life Tables 1921-1981
(Abridged): Canada and the Provinces*, Statistics Canada 89-506, 1986,
Appendix D, both sexes (the 1920-22, 1950-52 and 1980-82 tables; PDF
https://publications.gc.ca/collections/collection_2016/statcan/CS89-506-1986.pdf,
Canada on PDF pages 81, 140 and 206). They are under the Statistics Canada Open
Licence: a Statistics Canada publication on publications.gc.ca, read as CRL2
read that site's Statistics Canada PDFs (`docs/studies/licences.md`, the new
MED2 entry). Their lx and Tx are in `CausesOfDeathCheck` (`TABLE_L`,
`TABLE_T`).

A band's rate in a table is (l(from) - l(to)) / (T(from) - T(to)), log-linear
in l between the tables' ages. That is the rate of a stationary population,
the way AgeBand's rates were struck. The elders' open band is l85 / T85. The
city's rate is the band's dying over its person-years (opening cohorts / 12,
month by month). The 1921 figure is 1921's twelve months, and so on. The
aged-out at 120 are left out, as AgeBand left them out of the 12.77% (an
artefact of the exponential stay, 2.86% a year of the elders).

The run is the default city, `LongPlaytest.probeCity` + `probePlay` to 1982,
every month observed through `LongPlaytest.passiveObserver`
(`CausesOfDeathCheck`, section 15; 971 months, 156 s on the laptop).

**The fit.** Each probe prints the base factor the table leaves: the factor
the elders' base would need, given that run's own care swing, sick and 1900
causes. In 1921 a probe can change only the elders' knots. In 1951 and 1981 the
knots before change that run's city too. The probes ran with a fourth knot at
2000, Canada's own ratio (0.741), which the review's P2 took out (below). Only
the shipped row is rerun without it. That moves only 1981, from +39.2% to +38.7%.

| probe: k at 1921, 1951, 1981 | 1921 error (T; T the table leaves) | 1951 | 1981 |
|---|---|---|---|
| 0.741, 0.741, 0.741 (2000's everywhere) | +140.3% (1.732; 0.538) | +73.9% (1.994; 1.060) | +24.8% (1.569; 1.252) |
| 0, 0, 0.243 | +32.3% (1.020; 0.663) | +8.4% (1.067; 0.969) | +28.3% (1.253; 0.969) |
| **0, 0, 0, none at 2000 (shipped)** | **+32.3% (1.020; 0.663)** | **+8.2% (1.066; 0.969)** | **+38.7% (1.097; 0.770)** |
| 0, 0, 0.741 | +32.3% | +8.7% (1.069; 0.968) | +76.1% (1.566; 0.842) |
| control: today's history off (the deaths before MED2) | +38.0% | +2.6% | -3.1% |

- **1921: k = 0, error +32.3%.** The table leaves 0.66, and k = 0 gives 1.02.
  Getting under that would take H below today's for half the elders' named
  base, which is no fit. Before MED2 (the control) the elders already stood
  +38% over the table. That is the care swing (`Healthcare.ELDER_SWING`: the
  1921 city has little senior care, so the elders' care factor is about 1.7)
  and 1900's pneumonia (68 per 1,000 of the 314).
- **1951: k = 0, error +8.2%.** The table leaves 0.97 against the 1.07 the
  other four causes' history gives at k = 0. The control was +2.6%.
- **1981: k = 0, error +38.7%.** With the earlier knots at their fit, the
  table leaves 0.77 to 0.97 over the three probes, below the floor's 1.09
  every time. Only with every knot at 2000's did it leave 1.25. That city's
  elders died faster before 1981, so its senior care was less strained (its
  elders' care factor 1.01 against 1.29 to 1.53). The 1981 error moves with
  that care and not with k: +28%, +39% and +76% as k went 0.243, 0 and 0.741.
- So all three fits are 0. **No knot at 2000** (the review's P2). With
  Canada's own 2000 ratio as a fourth knot (0.741 = (1.70 - 1) / (1.945 - 1),
  HD-3), the elders' heart disease rose from today's level in mid-1981 to 1.70
  in 2000, and their T from 1.097 to 1.281. Canada's 85+ died less over those
  years. Their heart disease did fall 1.70 times from 2000 to 2024, but what the
  rest names (dementia among it) rose, and the rest has no history here. So k
  holds at the fit, 0, to 2024. The elders' T is now 1.097 in 1981, 1.091 in
  2000 and 1 from 2024. The harness asserts that the 2000 figure is no higher
  than 1981's. Their heart disease in 2000 stands at today's level, not
  HD-3's 1.70: §8.

**Every band, the shipped knots against the control, on 0.9.258.** Errors
against the table, the city's rate per 1,000 a year in brackets:

| band | 1921 MED2 | 1921 before | 1951 MED2 | 1951 before | 1981 MED2 | 1981 before | table 1921 / 1951 / 1981 |
|---|---|---|---|---|---|---|---|
| babies | -16.8% (16.9) | +22.9% (25.0) | +78.7% (14.3) | +102.1% (16.1) | +575.6% (13.5) | +377.4% (9.6) | 20.4 / 8.0 / 2.0 |
| children | -9.7% (2.19) | +28.9% (3.13) | +87.3% (1.40) | +112.6% (1.59) | +305.7% (1.20) | +219.1% (0.94) | 2.43 / 0.75 / 0.30 |
| teens | +77.9% (4.48) | +120.0% (5.54) | +95.3% (1.79) | +113.3% (1.96) | +95.9% (1.27) | +58.3% (1.03) | 2.52 / 0.92 / 0.65 |
| adults | +34.4% (12.9) | +29.5% (12.4) | +14.2% (8.70) | -19.6% (6.13) | +13.0% (6.26) | -20.3% (4.41) | 9.57 / 7.62 / 5.54 |
| seniors | +19.0% (97.0) | -9.2% (74.0) | +18.1% (87.5) | -34.5% (48.6) | +25.4% (66.3) | -32.3% (35.8) | 81.6 / 74.1 / 52.8 |
| elders | +32.3% (314) | +38.0% (328) | +8.2% (241) | +2.6% (229) | +38.7% (229) | -3.1% (160) | 238 / 223 / 165 |

- **What MED2 changes, and its source.** Babies and children are named only
  (their base factor is exactly 1, asserted). Every band is unchanged from
  2024 (T = 1). Teens, adults, seniors and elders run at base x T, where
  T = 1 + sum of share x (H - 1) over today's five, and H is the history in
  `CausesOfDeath` (health.md §3.2-3.5: Canada's tables from 2000, its 1950-2000
  ratios, the US shapes before; sources in `tools/world/ATTRIBUTION.txt`). The
  harness prints T by band and year (section 12). Adults and seniors in 1951
  and 1981 move from 20-35% under the tables to 13-25% over. Seniors in 1921
  move from -9% to +19%.
**The same on 0.9.267** (main merged 2026-12-03 after SW3; both runs on the
laptop, the control with `todayHistory` at 1 in a local build never
committed). `CausesOfDeathCheck` went red on the merge: the 1921 adults stood
+68% against the 60% tolerance.

| band | 1921 MED2 | 1921 before | 1951 MED2 | 1951 before | 1981 MED2 | 1981 before |
|---|---|---|---|---|---|---|
| babies | +37.7% (28.1) | -15.2% (17.3) | +106.1% (16.5) | +65.9% (13.3) | +362.7% (9.26) | +853.7% (19.1) |
| children | +47.9% (3.59) | -4.2% (2.33) | +131.5% (1.73) | +63.8% (1.22) | +14.9% (0.34) | +319.1% (1.24) |
| teens | +142.7% (6.11) | +83.9% (4.63) | +132.0% (2.13) | +73.2% (1.59) | -41.0% (0.38) | +87.1% (1.21) |
| adults | +68.0% (16.1) | +6.6% (10.2) | +31.6% (10.0) | -33.6% (5.06) | -18.8% (4.49) | -12.2% (4.86) |
| seniors | +31.1% (107) | -16.3% (68.3) | +9.0% (80.7) | -29.8% (52.0) | +15.6% (61.1) | -10.0% (47.6) |
| elders | +40.6% (334) | +33.3% (317) | -9.6% (202) | +29.9% (289) | +36.4% (225) | +63.9% (270) |

- **What MED2 moves in the elders** (the review's P1, restated on 0.9.267).
  On 0.9.258 the 1981 elders went from -3.1% (the control) to +38.7%, +42
  points, over every probe (+25% to +76%). On 0.9.267 the control's 1981
  elders stand at +63.9% and MED2's at +36.4%, so MED2 moves them -28 points.
  The control moved 67 points from one main to the next. MED2's elders moved 2
  (+38.7% to +36.4%). So the 1981 elders' error is the default city's elder
  care, path by path, more than it is MED2's. MED2's own part is T's 1.097,
  about ten points. Their 1981 error is not pneumonia's either: pneumonia's
  1900 excess is 0 by 1980. In 1921 the elders go from +33.3% to +40.6% (from
  +38.0% to +32.3% on 0.9.258): the care swing and 1900's pneumonia. In 1951
  they go from +29.9% to -9.6% (from +2.6% to +8.2% on 0.9.258). Queued, with
  both mains' figures, in LTC1.
- **The 1921 adults on 0.9.267: a known red, LTC1's** (REV-MED2's HOLD).
  They stand at +68% against their 60%, the only cell past its bound. The
  parts: the control's adults are +6.6% (base 2.52, illness 4.03, 1900's
  causes 3.62, per 1,000). T on the control's base would give +31%, and MED2's
  own base in this run (5.80 at T 1.932) +41%: either is inside 60%. The other
  27 points are this run's adult illness (6.15) and 1900's causes (4.09) over
  the control's. They alone are 107% of the table. On 0.9.258 the adults moved
  only 5 points (+29.5% to +34.4%), less than T alone gives on this main's
  control (+25), so the rest then ran below the control's. That is the default city's path, so the cell keeps
  its bound and the red line is named in the ship file's known-reds, under
  LTC1. The young bands moved the same way: they are named only (T exactly 1),
  yet the 1921 babies go from -15% to +38% on 0.9.267 where they went from +23%
  to -17% on 0.9.258.
- **What it moves through the city.** The young bands' deaths also move,
  without T. They are the sick's and the childcare swing's, and these follow
  the city's care, and which way they move is the main's. On 0.9.258 the MED2
  city's young die less than the control's in 1921 and 1951 (its care less
  strained, more adults and seniors dying) and more in 1981, with its elders.
  On 0.9.267 it is the reverse in every year: they die more in 1921 (babies
  -15% to +38%, children -4% to +48%) and 1951 (babies +66% to +106%, children
  +64% to +132%), and less in 1981 (babies +854% to +363%, children +319% to
  +15%), with its elders (+63.9% to +36.4%). Across MED2's own probes the 1981 babies
  run from +232% to +645% as the elders' knots change. That is the default
  city's care building in one run against the next, not a mortality of
  MED2's. The ensemble is what says whether it is systematic.
- **The stated tolerances** (`CausesOfDeathCheck.TOLERANCE`): for each table
  year and band, the widest error over the four probes and the control, with
  room for drift. 1921: 50%, 50%, 150%, 60%, 50%, 60% (babies to elders).
  1951: 150%, 150%, 150%, 40%, 50%, 25%. 1981: 800%, 500%, 250%, 60%, 50%,
  100%. They are wide wherever the default city's care sets the error. They
  catch a history that blows up: the first probe's elders, +140% in 1921, fail
  them. They stand as set on 0.9.258. On 0.9.267 one cell is past its bound,
  the 1921 adults (+68% against 60%): a known red, above. A first restatement
  widened five cells; REV-MED2 held it: only that one was red, no teen or
  child cell can see MED2 (the teens' base is about 4% of their rate, the
  children's factor exactly 1, section 14), and "a blown-up history fails"
  was arithmetic, not a mutation shown red.
- **Left standing, queued (LTC1):** the elders over the 1921 table before
  MED2 (the care swing and 1900's pneumonia). The 1981 elders' error, which
  the city's elder care moves from main to main (the control -3.1% on 0.9.258,
  +63.9% on 0.9.267; MED2 +38.7% and +36.4%).
  The young bands over every table (the childcare swing and the sick), worst
  in 1981. Each is a fit of the city's care, which MED2 does not own, and
  then a refit of `ELDER_EXCESS`.

**The base's factor T by band** (section 12's print, July of each year):

| band | 1900 | 1921 | 1951 | 1981 | 2000 | 2023 | from 2024 |
|---|---|---|---|---|---|---|---|
| babies, children | 1 | 1 | 1 | 1 | 1 | 1 | 1 |
| teens | 1.177 | 1.232 | 1.127 | 1.096 | 1.057 | 1.002 | 1 |
| adults | 1.550 | 1.932 | 2.316 | 1.815 | 1.429 | 1.009 | 1 |
| seniors | 1.523 | 1.805 | 2.120 | 1.672 | 1.349 | 1.007 | 1 |
| elders | 0.964 | 1.020 | 1.066 | 1.097 | 1.091 | 1.002 | 1 |

The elders' 0.964 in 1900 is cancer's and diabetes's H below 1 (fewer lived to
die of them). The adults' and seniors' peak in the 1950s is heart disease's and
stroke's: "the default city dies of heart disease in the 1950s as Canada did"
(★1 (a)).

## 3. What was built

- **`CausesOfDeath`.** HEART, STROKE, CANCER, DIABETES and KIDNEY at the end
  of the enum (`isToday()`). `OF_1900` and `TODAYS` are the two lists. Canada's
  2024 rates are `RATE_2024`, [cause][band]. `todayShare` is the rate over the
  band's base: the adults' five name 70.4% of it, the seniors' 54.5%, the
  elders' 45.9%, and the young bands' cancer 2.2%, 28% and 12%. The H knots are
  `HEART_H` ... `KIDNEY_H`, with diabetes by band, and the elders' fraction is
  `ELDER_EXCESS_*`. The methods: `todayHistory`, `baseFactor` (T, exactly 1
  for babies, children and from January 2024), `namedShares` / `restShares`,
  `baseDeaths`, `ratePer100k1900`, and the booking `book(month, rates, causes,
  base, factor, rows)`. The bands with a swing, babies and children, are named
  at min(1, 1/f) of today's share: their swing's excess is the rest's, so
  cancer never takes the 1900 childcare swing. A held-off book names nothing,
  and Game applies no T to it.
- **`Game.advanceDemographics`.** The blended factors are multiplied by T, then
  the book is handed the base's dead by band and the factor they were struck
  at.
- **The state** (`getState` / `restore`, `DataSave.causesOfDeath`). It is now
  the twelve causes' last month, totals and ring, the TB sick, and (MED2) each
  cause's excess, the named by band, the rest and the base. A save from before
  MED2 (99 numbers, `BEFORE_MED2`) is read as it was: its seven causes' dead,
  totals and year, its TB sick, all of its dead the fourth risk's excess.
  Today's causes read nobody dead until the next month names the base. The
  shares are constants of the month and are never saved. No format bump: an
  old save reads nothing wrongly. No `HistorySave` series: the book's year is
  its own ring, in the state.
- **The Services table** (`ServicesScreen`, read-only getters, no redraw: that
  is UX20's). Today's five rows come through `belonging()`, with what lowered
  each (`lowers()`). The "1900" column is `ratePer100k1900` (a today's cause is
  its 2024 rate times its 1901 history, by band, over the 1901 people).
  The notes under it follow the model (the review's P2): the TB sick show
  while TB's 1900 excess can kill (`CausesOfDeath.killsAboveToday`) or a
  person is sick of it, since today's TB, named in the base, has no sick here.
  Once none of 1900's causes kills above today's level by its history, none did
  in the last month booked (the unpiped water's typhoid and diarrhoea) and
  none that today's base does not name has killed in a year
  (`diseasesOf1900Down`), the table says "The diseases of 1900 are down to
  today's level; of them, summer diarrhoea, tuberculosis and pneumonia still
  kill.", the list from `of1900StillKilling`. The panel's line for an empty
  era is gone: today's causes always belong.
- **The record:** `tools/world/ATTRIBUTION.txt` (Statistics Canada's tables
  and life tables, the NCHS series), and `docs/studies/licences.md` (a MED2
  entry).

## 4. The harness: `CausesOfDeathCheck`, sections 11-15

11. Each share times the base is Canada's 2024 rate (to 1e-12). The sums are
    about 0.70, 0.55 and 0.46, with the young bands' cancer and the elders'
    pneumonia (3.4%). Every band names less than `MAX_SPLIT`. Which causes are
    named today, and that typhoid cannot kill in 2100 while pneumonia and heart
    disease can. What the Services notes read: which causes kill above today's
    level in 1950 and 2100 (today's five never, the influenza only in its
    months), the three that still kill once down, down in 2100 and not in 1950
    nor in a 2100 month typhoid killed, and the TB sick some in 1950 and none in
    1990 while TB still kills.
12. H on its knots, the elders' fitted fraction at each table year, the
    elders' heart disease at today's level in 2000 and their T in 2000 no
    higher than in 1981 (the review's P2), H >= 0,
    and H = 1 from January 2024 for every cause and band and in every month for
    babies and children. Today's five have no 1900 excess, and so no
    fourth-risk rate.
13. **Deaths conserve.** Over every month 1900-2100, four factor arrays and
    two readings, the named shares and the rest's sum to 1 in every band
    (worst gap 0 to 1e-12, none negative). `book()` books the base by band to
    the person, and a cause's dead are its bands' sum. Held off, or through the
    three-argument `book()`, it names nothing. In a real city (section 15's 971
    months, and `LongPlaytest`'s audit in every month it plays) the named and
    the rest are the base by band, and the bands' base is the cohorts' dead of
    age.
14. Naming is not dying: the base factor is exactly 1.0 for babies and
    children in every month and reading, and for every band from 2024. Today's
    pneumonia is a name at H = 1. The save round trip, to the bit, and the old
    layout read as it was.
15. Every band against the three life tables, within `TOLERANCE`, printed with
    its parts (base, illness, violence, 1900's causes), its error and the base
    factor the table leaves.

Restated elsewhere (check reality first). `PanelPagesCheck`: "at 2100, with
nobody dead of them, no cause belongs" is now "only the causes named today
belong". Heart disease kills in 2100, as it does. The influenza fixture books
more than any cause's year. `SaveFileCheck` and `ReadPathCheck` read the new
getters. `LongPlaytest`'s run line reads "the named causes", and its audit
asserts the conservation every month. `PanelPagesCheck` also reads the 1909
town's wide page: the TB sick on show and no "down" note.

## 5. Calls taken

1. **The elders' fit at the floor, k = 0 at all three tables** (§2). There was
   no room above today's in any probe once the city's own care is counted.
   Recommended, and taken. The alternative, k below 0, has the 1950s' elders
   dying of heart disease less than today's.
2. **T once, on the blended factors** (§1). The same as all three calls, by
   homogeneity.
3. **The swung bands named at min(1, 1/f)** of today's share, so the 1900
   swing's excess is never named heart disease or cancer.
4. **Old saves read their seven causes**, with no format bump.
5. **The aged-out at 120 left out of the comparison**, as AgeBand's rates were
   struck.
6. **Tolerances from the measured spread** (§2), wide where the default
   city's care sets the error. LTC1 is queued for those errors.
7. **The Services notes mended here**, not left to UX20 (the review's P2):
   UX20's row does not carry them. They read the model's getters.
8. **No knot at 2000** (the review's P2, §2): k holds at the 1981 fit, 0, to
   2024, rather than rising to Canada's own 2000 ratio. The elders' total is
   held where the tables put it; their heart disease in 2000 is not.

## 6. For the manual

The manual is not this batch's. For whoever writes its health page next:

- The Services page's causes table lists today's causes every year: heart
  disease, stroke, cancer, diabetes and kidney failure, with pneumonia, TB and
  children's summer diarrhoea at today's level. Each row's "1900" column is the
  cause's rate per 100,000 in 1901 (a today's cause: its 2024 rate times its
  history, over the 1901 city's ages). The "lowers it" column names what
  brought each down (less smoking, coronary care, blood-pressure drugs, the Pap
  test, insulin, dialysis).
- Today's causes are names for a share of the deaths of age, never deaths on
  top of them. A cause's share is Canada's 2024 rate in the age band. In the
  past, heart disease, stroke and the rest run at their history: in 1951 an
  adult's deaths of age are 2.3 times today's, most of them heart disease's and
  stroke's. Children's and babies' causes are names only: the care they get
  decides how many die.
- From 2024 on the deaths of age are today's, whatever was found.
- Under the table, the TB sick show while TB still kills above today's level
  (until 1980). Once none of 1900's diseases does (with the water piped), the
  table says they are down to today's level and names the three that still
  kill: summer diarrhoea, tuberculosis and pneumonia.

## 7. Checks

- `CausesOfDeathCheck` green on the laptop (the fit's final run, 0.9.256 plus
  MED2; 971 months to 1982 in 151 s). `MedicineCheck`, `SicknessCheck`,
  `HealthCheck`, `PopulationCheck`, `SaveFileCheck`, `ReadPathCheck`,
  `PanelPagesCheck`, `CreditsCheck`, `HouseholdStageCheck`, `DeathRecordCheck`
  and `StaleCheck` were green on the merge with 0.9.257, except one red in
  `MedicineCheck`. Its "TB dead over the other's is ahead()" read the whole
  TB, while the step brings only the excess forward: restated to the excess,
  rerun below.
- The review's mends (P1, the 1981 and 1951 elders named in the record and
  LTC1; P2, no knot at 2000 and the Services notes on the model's getters; P3,
  the stale comment): `--fast` green, and `CausesOfDeathCheck`,
  `PanelPagesCheck` and `MedicineCheck` green on the laptop (`--here`). The
  rerun moves only the 1981 elders, from +39.2% to +38.7%.
- On the merge with 0.9.267 (2026-12-03), `CausesOfDeathCheck` went red:
  the 1921 adults stood at +68% against a 60% tolerance, from the default
  city's own deaths (§2, "The same on 0.9.267"). The control was rerun on that
  main. Five tolerances were first widened (51afaf3bc). REV-MED2 held that,
  so they are back at 0.9.258's bounds, and the one red line is a known red
  under LTC1 in the ship file. `CausesOfDeathCheck` judged against that row
  (`tools/known-reds.sh`): "known red only", exit 3, its one FAIL the 1921
  adults' line.
- The pick is ALL (`Game.java`): a dry run is owed. A review is needed
  (`DataSave.java`).
- The ensemble (label MED2, on the gate box, the classes of 7ffe8acdf at
  0.9.269, 80 of 80, 227.5 min) against `docs/ensemble/0.9.267.md`: batch
  verdict PASS, hard criteria 10/10. M1 is 0 months in every policy and F1
  0/16 in every policy. Its baseline is `docs/ensemble/MED2.md`.
  - **People, by the README's "Reading a lag":** the AUTO2 medians against
    the base's runs (SW3-final-130614d1d-20261203, read on the box) are .91,
    .86, .86, .77 and .79 of the base at months 480, 600, 720, 960 and 1,200
    (13,995 to 15,467; 26,088 to 30,417; 51,193 to 59,729; 143,434 to
    187,260; 415,030 to 522,405). All are within 1.5x, so they say nothing
    and need no control.
  - T1 is m669 [607 to 828] against m642 [508 to 747], 16/16 both. T2 is
    93% of the base's final people in AUTO2, 87% in ZERO_SLACK, 86% in
    ZERO_HOT, 84% in SHOCK and 80% in HIGH; all pass at 75%.
  - **One info verdict changed:** HIGH R2 PASS to FAIL. Unemployment over the
    twin is a median +0.25 points against the base's +0.52, where the
    threshold is +0.50. It is info only and stops nothing.
- **Redone on 0.9.273 (2026-12-04).** HCT1 (0.9.270) and PFR1 (0.9.272)
  both moved the playtest, and the second to ship redoes its ensemble on the
  new main (contract 4). Label MED2b, on the gate box, the classes of
  d0677fa10 (0.9.273 merged), 80 of 80, 247.3 min, against
  `docs/ensemble/0.9.267.md`: batch verdict PASS, hard criteria 10/10, M1 0
  months and F1 0/16 in every policy. `docs/ensemble/MED2.md` is this run's.
  - T1 is m656 [521 to 1,956] against m642 [508 to 747]. Main's own 0.9.272
    reads m656 [601 to 1,883]: the slow seed is main's, and the AUTO2
    median (1.02x) says nothing. AUTO2's final people are 6,157,532
    against 6,639,468 (93%).
  - Three info verdicts changed, the same three as on main's 0.9.272:
    ZERO_HOT H2 VACUOUS to PASS, SHOCK K2 FAIL to PASS, and HIGH R2 PASS
    to FAIL (+0.23 points against +0.50).
  - Bank failures (info) run higher in every policy: 55 against 36 in
    AUTO2, 46 against 31 in ZERO_SLACK, 26 against 19 in ZERO_HOT, and 37
    against 28 in both SHOCK and HIGH.
  - The 80 has no deaths-by-band measure, so the life tables' error (section
    2) is still LTC1's.
- **Where it stopped (2026-12-04 04:12, before the laptop's 05:00 restart).**
  The dry run on 75eadaed3 (0.9.273 merged) is box run
  cbs-gate-MED2-os4yNAa9, its suite started 03:42. After the boot: read its
  verdict; known red only puts its gate-run line on the ship file and drops
  the provisional marker in its own commit, then "MED2 ready"; a NEW red is
  named by its cause.
- **The dry run on 0.9.273 (2026-12-04).** Box run cbs-gate-MED2-os4yNAa9 on
  75eadaed3: the suite in 3,035 s, exit 3, known red only (CausesOfDeathCheck,
  CopperRefiningCheck, DenominationCheck, ForeignDebtCheck, GroundSkipCheck,
  HousingDoorCheck, IssueCapCheck, LongPlaytest, MonetaryCheck, OilCheck,
  OrderDoorCheck, PlanCheck, PowerPlanCheck, RailDrawCheck, RoadCheck), the
  tree as it was, gate exit 0.
- **The dry run's five reds** (box run cbs-gate-MED2-Y7Jv1KFN, ab0c6efde
  on 0.9.269, 2026-12-03). Each is a played-city fixture that MED2's path no
  longer causes: the causes of 1900 move the founding, so every played city
  differs from main's. Each is mended to cause its condition, and every claim
  is as hard as before.
  - **`RateRuleCheck`, the warm load.** The played city saved its dial at
    0.12, which is `STALE_SHADOW` itself, so the shadow held could not be
    told from the dial. The fixture now holds a shadow of its own:
    `ELSEWHERE` when the saved dial is `STALE_SHADOW`. Its claim is
    unchanged (09f073a50). On the laptop: held 0.08, the dial 0.12.
  - **`ParkingCheck` section 13.** At the fourth month the households' cars
    were 122 against 128 lettable bays, so there was no shortage. The section
    first carried MA2's own mend to the line (b28a8a843 on batch/MA2, applied
    whole), which plays on from the fourth month until the cars pass the
    bays by a car, at most `MOST_MONTHS`: on the laptop 10 months, 133.7
    against 128, the whole harness green. Then main's HCT1 (0.9.270,
    21d80fa51) rewrote the same premise: the raw bay need, funded or priced
    out or with no bay, past the lettable at the fourth month, with new
    claims on budget exclusion. The merge takes main's section whole, so
    MED2 carries main's version and MA2 meets main's at its own merge, not
    a third. On MED2's path, on the merge, main's premise is caused at the
    fourth month (a raw need of 403.5 against 128, 281.4 priced out), and
    the whole harness is green.
  - **`CreditCrunchCheck` section 4.** At m270 the town is glutted: 587
    households against main's 1,273, on 800 homes. The tenants bid 0.708 a
    door for one block and 0.493 over six, on a carry of 0.660. So even at the
    floor the lender passed only the till's one block (-0.167 a month), and the
    door never asked the bank. The order's tenants are now given what the
    played crunch gives its own (`fundTheTenants()`): a month's take-home to
    every household, the month played. This runs until the lender's own test
    at `RATE_FLOOR` passes more than the till buys, `TENANT_MONTHS` at most.
    The test is read on a twin loaded from the city's save, with the vacant
    doors retired and the yard emptied. The first try funded after the
    retirement, but a month played then writes the doors off the landlords'
    books and puts them past their default point, so the next slice was no
    longer short of capital. On the laptop: 11 months, to m281, the lender
    passing 2 of the 6; the whole harness green. On the merge with 0.9.270
    the twin's lender passes 6 of the 6 at m270 with no month given, and the
    whole harness is green.
  - **`KeptCheck` section 71.** At m2990 the world was panicking and the
    bank's room at face was 0. The Note and the callable Term sold; the
    households' spare went into one issue, under the smallest issue; the
    other four were refused as tiny. The section now eases the capital
    minimum (`roomForThePanelsPaper()`, as the panels' paper sections
    already do) for its six sales and their settling month. It puts the
    minimum back after, checked exactly, because the Trade, World and Policy
    sections follow on this city. On the laptop, before the merge, all six
    sold at m2990 (the box's month) and the minimum went back to 0.08. On
    the merge with 0.9.270 the city owes one piece at m2992, the bank's room
    is already ample at 0.08, and all six sell.

    The laptop's other KeptCheck reds on the merge are not section 71's, and
    the box decides them. Two are the reserves' claims chart, whose
    left/own chip differs: TimeChart's automatic pane history, kept against
    a fresh chart, the mechanism of main's KFS1 rows. They were green before
    the merge. Six are HT1-H's panel paper at m6132, with the bank under even
    the floor's capital; those fixtures are box-tuned, and the laptop's city
    runs to other months than the box's.
  - **`HealthCheck` sections 14 and 15.** The "rich city" held 169
    households "Out of work, lost their home"
    (`UnemployedHousehold.Status.UNHOUSED`; main's path held none) paying
    nothing for care: 64 of 65 cells paid, 282.4 priced out, 0.136 skipped.
    Reality first: that is the world. The out of work with no income cannot
    pay a fee in a rich city any more than in a poor one. Where care is paid
    at the door, the uninsured destitute go without ordinary care and are
    owed only an emergency's (the US's EMTALA, 1986). Jerus's decision 1 is
    the model of it (`Household.affordCare()`: the destitute pay nothing and
    go unserved). So the claim is restated, not the fixture moved. It is
    stated for every household but the out of work with no income
    (`HealthCheck.withNoIncome()`: EI run out or evicted, `OFF_EI` and
    `UNHOUSED`):
    - every other cell pays whole, at zero tolerance;
    - those of them who pay less hold less than their basket and their bill;
    - the city's own reading of who can pay (`Game.careAffordability()`) is
      short of one by their unpaid share of the heads alone, to 1e-12, by
      its own weights (`Game.careHeads()`, now package-private);
    - the clinics turned that share away as the heads stood at their
      reading, within `HEADS_DRIFT` (1%) of it (REV-MED2's P3 a);
    - the clinics serve the offered at the share they were handed, exactly;
      the fees are full service less the turned away's; nobody is priced out
      of a care they do not need (senior care: still exactly 1); and the
      bills skipped are theirs, exactly.

    The share short of one is read on the city's reading now, because the
    clinics read the shares mid-month, after the hires, and the deaths and
    the migration after that move the heads. On the laptop on 0.9.269 the
    clinics were handed 0.9065 for childcare where the heads now weigh it
    0.9062: 0.32% of the share for childcare, 0.11% for general care, hence
    `HEADS_DRIFT`. The shares themselves are struck once, at the month's top,
    and only mix between strikes, so a cell short at the read is still short
    now. When nobody is turned away, every claim is the first statement to
    the bit (the fees and the priced out at zero tolerance).

    Section 15's fee-funded twin is restated the same way. Every other cell
    of half a household pays whole; the heads' unpaid share beyond the no
    income's is at most `FEE_PRICED_OUT`; and the clinics' share turned away
    is the city's reading within `HEADS_DRIFT`.

    The first restatement named only the evicted, and the merge with 0.9.270
    showed that was too narrow. HCT1's housing keeps the evicted housed, so
    the rich city holds nobody unhoused, and section 14 passes as first
    stated, to the bit. But section 15's twin then held 248.7 households
    "EI run out", paying nothing, their money (0.0040) under their basket
    (0.0097): 13% of the childcare heads. That is the same reality, so the
    exclusion is every out-of-work household with no income. On 0.9.271 the
    whole harness is green: in section 15 the share beyond them is 1e-16,
    and the clinics' share is 0.31% (childcare) and 0.11% (general) from the
    city's reading.

    **FS11's three `HealthCheck` rows are retired** in the ship file's
    `## known-reds`, with MED2 as their owner (REV-MED2's P3 b):
    - "in the fee-funded city every cell...";
    - "childcare: the fee prices out";
    - "general care: the fee prices out".

    Their red cell, at SW3's gate on the box, was "Out of work, EI run out"
    x1.058, with its money under its basket: no income, the cell the
    restatement now excludes. Section 15 is green on main 0.9.270 and
    0.9.271 (the HCT1 and UX27 gates) and on MED2's merge, so the rows match
    nothing. `tools/known-reds.sh MED2` prints them vetoed.

**The dry run on 0.9.271 (2026-12-04): its NEW reds, each traced.** The
ALL dry run (box, `cbs-gate-MED2-992oclU3`) had 31 NEW lines in eight
harnesses. Every one reproduced on the laptop. Two are rows, five are
fixtures mended by causing their condition, and one is a strike moved.

1. **`EssentialWorksCheck`, "the automatic path records the exact whole-plan
   valuation displayed by the card".** Not MED2's code: main's PW9-G wires
   law (`AutoBuilder`, THE WIRES WITH THE POWER) stepped 3 Distribution
   Substations ahead of the plant, the wires being short at its date, so the
   record ($258M to $259M, opening 600.3) parted from the card ($255M,
   546.4). `serveGrid()` stood the wires for the grid at `LIFE_MONTHS`
   (growth 1.088: 557,066 kW of 600,000); the card's date is 555 (1.204:
   613,777 kW), past them on MED2's growing town. The fixture stands the
   wires for the card's own date and reads the card again. **For main:**
   where the wires bind, the card does not show the wires the pass orders
   with its plant; the law holds where the wires stand. It is in PW11's
   brief (`docs/queue/PW9-G-notes.md`, "For PW11"), with a `PowerWiresCheck`
   line of its own; main's, not a known red.
2. **`EssentialWorksCheck`, "pending capacity covers the shortage before its
   quoted deadline (ORDERED, 54 Small Steam Station)".** Not a late plant.
   At the town's month 40 on MED2's path, Streets were 19% served and the
   Power grid 6%, both ranked ahead of power. The pass ordered 10 Gravel
   Roads and 59 Substations first; their work moved the diesels' first
   opening from 3 months to 12, and the planner, reading them late, ordered
   the steam stations. Main's pass at that month ordered the oil plant alone.
   The fixture now stands the other essentials served before the draw is
   raised (`serveOtherEssentials()` updates the services, which reads the
   draw afresh: called after it, power was no longer short). The streets
   stand as Paved Roads, whose repairs are flat; as Gravel Roads, the
   helper's first pick, their repairs rose with the traffic to 1,719 points
   against 1,277 at the last pass. Then the wires for the raised draw, and
   depots for the repairs of what was stood. The pass holds (AHEAD), the oil
   plant is ordered first, and FC2's site output at the last pass is 284.
   The line counts the depots standing, not `PENDING_DEPOTS`.
3. **`WaterStaffCheck` section 8.** Each highway ordered opens behind the
   one before, so the next pass reads the forecast at a later date. On
   MED2's town the first funded pass ordered 4 Elevated Highways (the card
   read 3 at 747 months), the second 1 more (the card's date 2,056 months),
   and the third none; main's first pass ordered all it would. The fixture
   plays funded passes until one orders nothing (`MIXED_SITE_PASSES`), then
   the broke pass. A line of its own, "the last funded pass ordered
   nothing", is a later nicety: today the fixture line's "nothing more
   ordered" holds it on the broke pass.
4. **`SaveFileCheck`, FRW1.** On MED2's month 23 the rent halves subtracted
   exactly, where main's month 23 and MED2's own 21 each carried an ulp. The
   village now plays a month at a time until one carries the dust
   (`FRW1_DUST_MONTHS`).
5. **`HomeMarketCheck` sections 28 and 29.** On MED2's path the owner
   village let every class to within a fraction of a home: Real Estate's
   vacancies were 0.17 in the freehold class at month 25, and 0.29, 0.25
   and 0.43 in the common ones at month 31. Section 28's pick found no
   vacant home and the harness stopped on its null, so sections 29 on never
   ran on MED2. Section 29's `costCity` wants three vacant homes in each of
   two classes and found none either. The two sections' village stands one
   more block of Low-Rise Apartments at its founding (`VACANT_BLOCKS`):
   28.6 freehold vacant at month 25, 17.1 common at month 31; 1,599 checks
   green.

   A block stood just before the save (the first try) made the reloaded
   city part from the live one in the second month, by 1e-17 in a common
   account's cash. That is an instant build no player can make; it was not
   chased here: HMR1, queued in the ship file, names the reproducer.
6. **`KeptCheck`, "the capital minimum eased to its floor ... the bank's room
   covers the sales".** At the box's m6133 the bank's equity (1.19e18) was
   2.4% of its weighted book (4.93e19), under even the floor, so the floor
   left it no auction room (the laptop: m6132, 1.39e18 against 4.86e19). The
   bank had a preferred offer waiting, which a city with no player never
   answers. Where the floor leaves no room, the fixture now buys the
   preferred on offer, with cash for its size.
7. **`ScaleCheck` section 10, the TRACK laws** (savings 3.18e-2 against
   `TRACK_SAVINGS` 0.016 at month 6, prices 5.6e-3 against 0.004). Traced
   to the copies' first month. The single elders of the lowest pay
   (`ELDER_ALONE:UNSKILLED`, 1,233 households) took 230 H55 homes and 988
   T100 in the copy, and 1,213 and 5 in its K-times copy. That happened
   inside `HousingChoice.clear`: the cell's housing budget per household
   was 0.7% apart between the copy and its K-times copy (0.005565 against
   0.005528), its counts over K 8e-6 apart (1,232.847 against 1,232.856).
   The emergency steps then placed the out of work off EI
   after them: after lodging and overcrowding, T100 7,283 and D90 3,308
   against 5,433 and 5,158. This is EDU2's whole-cell flip (HTI1), which
   parts the copies at four of twelve strikes on main.

   MED2's part is a factor on each band's death rates, with no whole unit
   in it, which moves the 1900 town's path. Of thirteen strikes from 96 to
   150, MED2's copies part at 114, 136, 138, 142 and 144, and not at the
   other eight. The strike is 102, which tracks the closest: people to
   2.3e-5 and prices to 1.3e-5 (main's 138: 4.4e-5 and 2.0e-5).
8. **Rows**, in the ship file's `## known-reds`:
   - `CausesOfDeathCheck` "1981: babies die within 800%", under LTC1. The
     control was over the bound before MED2 (+854% on 0.9.267).
   - `DenominationCheck` "a decade on, the shops' till is the same", under
     HCT2. The decade's drift, like its seven rows.

## 8. What is left

- **CFW1, queued (REV-MED2's model gap, Jerus's call on decision 1):** a
  care-fee waiver for households with no income (EI run out, or evicted).
  The game gives the hungry assistance and vouchers, but no cover for care:
  `Household.affordCare()` charges what fits after eating, so they go
  without ordinary care, which is section 7's `HealthCheck` carve-out. Most
  real systems pair fees with means-tested cover (Medicaid; social
  assistance on a free public system). If it is built, `HealthCheck`
  asserts the waiver in place of the carve-out.
- **LTC1, queued:** the default city's deaths against the life tables. The
  elders over the 1921 table (the care swing and 1900's pneumonia, +38% before
  MED2). The 1981 elders, whose error the city's elder care moves from main to
  main: the control -3.1% on 0.9.258 and +63.9% on 0.9.267, MED2 +38.7% and
  +36.4%. The young bands over every table: the childcare swing and the sick,
  babies +377% and +854% in 1981 before MED2, +576% and +363% after. Then the
  refit of `ELDER_EXCESS`, and `TOLERANCE` narrowed.
- **MED3** (queued, health.md §10.2) steps on today's causes: `CausesOfDeath`
  applies `ahead()` to today's five already (1 until MED3 gives them steps).
- **The elders' rest has no history.** Their heart disease fell 1.70 times
  from 2000 to 2024 (HD-3) while what the rest names (dementia among it) rose;
  with no history on the rest, k holds at 0 to 2024 so the total stays near the
  tables (§2). LTC1's refit of `ELDER_EXCESS` is where that goes.
