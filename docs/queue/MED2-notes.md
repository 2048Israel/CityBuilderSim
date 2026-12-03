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
  - Bank failures (info) run higher in every policy: 55 against 36 in
    AUTO2, 46 against 31 in ZERO_SLACK, 26 against 19 in ZERO_HOT, and 37
    against 28 in both SHOCK and HIGH.
  - The 80 has no deaths-by-band measure, so the life tables' error (section
    2) is still LTC1's.

## 8. What is left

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
