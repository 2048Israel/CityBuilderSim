# MED4 notes: health, polio

QUEUE.md's MED4 row and `docs/studies/health.md` §10.3, on §5 (polio) and
★6 (a), deaths only. Built 2026-12-07 on main 0.9.291 (6964a734f).

## 1. The brief against the source

- **What the brief asked.**
  - Polio as a cause, on Canada's own years 1927-1964.
  - Its July to November season and its move up in age.
  - M3, the Salk vaccine, as its step.
  - A city that finds M3 in 1940 has no 1953.
- **Red on main.** Main has no `Cause.POLIO`. Section 16 of `CausesOfDeathCheck`
  cannot be built there: polio's deaths are inside the base, unnamed, at
  today's level.
- **The source** is `docs/studies/health/polio-and-after-1980.md`:
  - PHAC's cases and rates, 1927-1965 [PO-1];
  - the Year Book's deaths for 1950-53, 1957-60 and 1963-64 [PO-3];
  - 481 deaths of 4,963 paralytic cases in 1953 [PO-3];
  - the deaths by age: 70% under fifteen in 1926; 30% in 1953, with 60.9%
    over twenty [PO-3].
- **What the study lacked, found and cited** (both are US public domain, now in
  the sheet's sources):
  - **The season.** PO-32: Serfling and Sherman, *Public Health Reports*
    68(5), 1953, Table 9, the cases by month 1942-51. July to November is
    93.8% in East North Central and New England, 93.3% in Middle Atlantic
    (the divisions on Canada's border), and 87.9% for the whole US.
  - **The under-fifteens by age.** PO-33: MMWR 1(50), December 1952, Texas's
    1952 deaths: under 5 26%, 5-9 18%, 10-14 9%, 15 and over 47%.
  - **Not found:** any split of the dead past twenty. The best lead not reached
    is NOVS Vital Statistics-Special Reports 43(9), 1956.
- **1953 in the default city** (Canada's 1901 pyramid, no childcare, nothing
  found ahead, the check's fixture): 3.1916 dead per 100,000, against the
  source's 481 × 36.33 / 5,384 = 3.2457, or 98.3%. The 1.7% gap is the
  children's cap (`MAX_SPLIT` .9; their causes' raw split is about 1.05).

## 2. What was built

- **`CausesOfDeath.Cause.POLIO`, last in the enum.**
  - It is a cause of 1900's kind: an excess above today's level, the
    cohorts' fourth competing risk, in `OF_1900`.
  - `isToday()` now stops at KIDNEY.
- **Its level.** `polioPer100k(year)`:
  - **Before 1927:** `POLIO_1900` = 0.5, the low end of the ordinary years'
    0.5-2.0 [PO-8] (est.).
  - **1927 to 1965:** a figure a year, Canada's own. Where the Year Book has
    deaths, they are its deaths over the people of PHAC's cases at their rate.
    Otherwise PHAC's rate times the Year Book's 1953 pair of what PHAC counts
    [PO-3] (REV-MED4):
    - to 1948 (`POLIO_ALL_CASES_TO`), when PHAC counts every case, 481 of 8,736
      in all (`POLIO_DEATHS_PER_NOTIFIED`, .055);
    - from 1949, when it counts the paralytic only, 481 of 4,963
      (`POLIO_DEATHS_PER_PARALYTIC`, .097): 1949, 1954-56 and 1961-62.
  - **After 1965:** 0. None died of acute polio 2000-2024 [PO-19], so its
    `RATE_2024` row is zeros.
  - `polioHistory()` is that figure over `POLIO_1900`; `history()` reads it for
    polio in place of knots.
- **Its season.** `POLIO_SEASON_SHARE` = .938 falls July to November [PO-32].
  The other seven months share the rest, as the diarrhoea and pneumonia seasons
  are built; it averages 1 over the year.
- **Its ages.** `polioShares(year)` runs linearly by year from 1926's pattern
  to 1953's, and holds each outside them.
  - **Under fifteen:** split by Texas 1952 [PO-33].
  - **Fifteen to nineteen:** what is left.
  - **Twenty to seventy:** the over-twenties.
  - **1926's over-twenties** take 1953's split of the over-fifteens (est.).
  - **Nobody past 70** (est.).
  - Each five-year group is spread evenly over its years into the bands.
  - **The bands.** In 1926: babies .391, children .262, teens .071,
    adults .277. In 1953: .167, .112, .075, .645.
  - `DEATH_SHARE`'s polio row is 1926's. In `rates()`, `polioShift(band, month)`
    moves it to the year's pattern.
- **The swing.** The babies' and children's polio splits childcare's swing
  excess, like the other causes of 1900; the teens' and adults' is added.
  Polio's raw split share is about .0033 of the children's ≈1.05, so the
  children's other causes move about 0.3% at the cap.
- **M3, the step.** `STEPS` gains `M3` on polio:
  - `SALK_POLIO` = 1 − .997 [M-M1a], deaths only (★6 (a));
  - `SALK_FROM` = April 1955, the row's month, so a find ahead takes it from
    nought (as MED3's L6 does);
  - `SALK_YEARS` = 10.
  - `research.json`'s M3 now touches "polio deaths (CausesOfDeath.SALK_POLIO)".
  - `MedicineCheck`'s table moves M3 from NOTHING to STEP.
- **The screen.** `ServicesScreen.lowers()` (UX20's screen) is an exhaustive
  switch on the causes. It gains one line, "the polio vaccine from 1955", and
  could not compile without it.

## 3. The calls (★)

1. **★ A figure a year, not knots.**
   - Each calendar year has one level, and the season shapes its months.
   - Knots at mid-years would have pulled 1953's July to November toward
     1954's.
   - *Recommend:* keep it.
2. **★ The years with no deaths found: two ratios, each of what PHAC counts
   (REV-MED4's mend).**
   - **What was built first.** The study's .097 rule (481 dead per 4,963
     paralytic cases) in every such year.
     - This put 1937 at 3.43 per 100,000: above 1953's 3.25, Canada's worst
       year.
     - It was also above Ontario's own epicentre (119 dead [PO-2] of about
       3.7 million, about 3.2).
   - **What was wrong with it.** .097 is a ratio per paralytic case, and it was
     applied to PHAC counts the sheet finds are all cases to 1948.
   - **The mend (the reviewer's, sourced).** To 1948, the Year Book's all-case
     pair, 481 of 8,736 = .055 [PO-3]: 1937 reads 1.950, under 1953.
     - The rest of Canada's 1,359 cases outside Ontario put the national 1937
       at about 1.7-2.3, the reviewer's bound.
     - From 1949, when PHAC counts the paralytic only, .097 stays.
     - Each is a dial with its sentence and source (`POLIO_ALL_CASES_TO`,
       `POLIO_DEATHS_PER_NOTIFIED`, `POLIO_DEATHS_PER_PARALYTIC`).
   - **POL1, restated.** A sourced deaths series for 1927-49 in place of the
     two ratios.
3. **★ The season from the US border divisions, 93.8%.**
   - Canada's own months were not found.
   - The rest of the year is above nought (`POLIO_REST`), which keeps
     `MedicineCheck` section 4's March 1955 fixture with a rate.
4. **★ The ages.**
   - Texas 1952 splits the under-fifteens.
   - 1926's fifteen-and-over take 1953's split (est.).
   - Nobody past 70 (est., `POLIO_OLDEST`).
   - Each is a dial with its sentence.
5. **★ Old saves are read as they were**, MED2's precedent, with no format bump.
   - A twelve-cause save (MED2 to MED3, 265 numbers, `BEFORE_MED4`) loads with
     its twelve causes' book to the bit and nobody dead of polio.
   - The next month books polio.
   - Nothing loads wrongly, so the old-saves rule needs no bump.
   - `SaveFileCheck`'s round trip walks `Cause.values()`, so it holds polio.
   - There is no `HistorySave` series by cause.
6. **Restated checks** (the stranger's review is owed on these and the save):
   - **`CausesOfDeathCheck` section 1.** "Never above 1900's value" now sets
     polio aside, as it did childbirth. Polio's 1900 value is the ordinary
     years', and its epidemics exceed it: check reality.
     - A new assertion keeps polio at or below 1900's value outside 1927-1965.
     - It also asserts polio is above that value in August 1937 and 1953.
   - **`MedicineCheck` section 4.** "A step takes under ten years" fails at M3's
     ten-year ramp.
     - The fixture's find is now the ramp plus a year ahead, at least 120
       months.
     - The label says "it found the row more than the ramp ahead".
     - No tolerance moved.

## 4. The harnesses

**`CausesOfDeathCheck` section 16**, "polio (MED4)":

- **a. 1953 against the source.**
  - `polioPer100k(1953)` is 481 × 36.33 / 5,384.
  - The default city's year is the source times each band's 1953 share, with
    the children's cap (1e-9).
  - It lies between the source and the source less the children's share.
- **The years.**
  - 1926 is `POLIO_1900`.
  - These follow the source's arithmetic:
    - 1937 and 1948, all cases, no deaths found: × 481/8,736;
    - 1949 and 1955, paralytic, none found: × 481/4,963;
    - 1959, the Year Book's deaths;
    - 1965.
  - 1927-1965 are its years, and none die 1966-2100.
  - 1937 and 1953 stand above the years either side.
  - 1937, at 1.950, is under 1953's 3.246 (REV-MED4).
  - Every month of 1953 has the same history.
- **b. The season.**
  - 1953's July-November share of the dead is the typed Table 9 share
    (1e-9).
  - Every month of the season is above every other month.
  - August over February is `POLIO_SUMMER/POLIO_REST`.
- **c. The ages.**
  - Both patterns sum to 1.
  - 1926's is `DEATH_SHARE`'s row, held to 1900.
  - The 70% and 30% under fifteen and the 60.9% over twenty bound the bands.
  - No senior or elder dies of it.
  - 1940 is 14/27 of the way between the patterns.
  - The teens' and adults' August 1953 rate is 1900's × history × season ×
    1953's share over 1926's.
- **d. M3.**
  - The city finds M3 in January 1940, 183 months ahead, more than the ramp
    (fixtures asserted).
  - Its 1953 polio is `SALK_POLIO` of the default city's in every band:
    0.00957 against 3.19 per 100,000.
  - M3 moves no other cause.
  - A January 1953 find still has most of 1953.
  - A city founded today's way has the default city's 1953.
  - `SALK_FROM` is the row's month.

**Section 14** gains the twelve-cause save (MED2 to MED3) round trip described
in ★5. Its fixture is a book holding polio dead, cut to the old layout.

**Section 15's played city** (`LongPlaytest.probeCity`) now prints polio in
1952-54. It asserts 1953 is above 1952 and 1954, and its July-November share
is within .02 of the season's.

**Mutations**, each through a scratch driver running sections 16 and 14 with
the mutant and the check compiled together:

| mutation | red |
|---|---|
| control (a comment) | 0 |
| `POLIO_SEASON_SHARE` .879 (the US's) | 1: the July-November share against the source |
| no season (`season()` 1 for polio) | 5: the share, every season month above, August/February, the teens' and adults' August |
| M3 dropped from `STEPS` | 4: no 1953, under .01, every band, the January 1953 find |
| `polioShift` dropped from `rates()` | 3: the default city's 1953, the teens' and adults' August |
| 1953's deaths 494 for 481 | 3: the source, the default city's 1953, the cap's bound |
| `SALK_FROM` 1955.0 | 1: the ramp starts at the row's month |
| the twelve-cause restore dropped | 2: the save is taken, its book to the bit |
| `POLIO_OLDEST` 90 | 2: the adults' bound, no senior or elder |
| 1966 on at `POLIO_1900` | 1: none die 1966-2100 |
| `POLIO_ALL_CASES_TO` 1926 (.097 throughout, as first built) | 3: 1937, 1948, 1937 under 1953 |
| `POLIO_ALL_CASES_TO` 1949 | 1: 1949, the first paralytic year |
| the all-case ratio after 1948 too | 3: 1949, 1955, 1965 |

### The review's mends (REV-MED4, SHIP with no P1)

The review found the saves right on every path and no format bump owed. It
found the restated checks follow Canada's record, section 16 caused, and all
117 array entries matching the sheet. It asked for two mends:

1. **The ratio for the years with no deaths found** (★2): the all-case pair to
   1948 and the paralytic pair after, each a dial. Section 16 is re-pinned to
   the new arithmetic, with 1937 under 1953. The three mutations above show the
   guard red.
2. **`MedicineCheck` section 4.** The half "the city's ramp is done" is true by
   construction, so it is now its own line, labelled `fixture:`.

Then main merged (0.9.292, RES5: HomeMarket; the conflicts were only the
generated docs, taken from main and regenerated).

## 5. Checks

- **On the laptop, run directly** (committed 31-34%):
  - `MedicineCheck`: 540 OK, exit 0.
  - `CausesOfDeathCheck`: 396 OK, exit 0, before section 15's polio lines.
- **`./batch-check.sh --fast`:** compile OK, maps regenerated (committed),
  Stale 0 firm, exit 0.
- **The pick** (`sh tools/pick.sh origin/main HEAD`) is ALL:
  `BuildingsTemplate.java` (198 readers). Its review line: needed, saves
  (`DataSave.java`).
- **The named run** (`./batch-check.sh` with CausesOfDeathCheck MedicineCheck
  SaveFileCheck ReadPathCheck PanelPagesCheck SicknessCheck ScaleCheck
  CrimeCheck CreditsCheck BuildAdviceCheck ResearchCheck ResearchViewCheck
  ResearchPreviewCheck DiscoveryCheck ModernRowsCheck HealthCheck
  LongPlaytest): 16 green on the laptop (the box was dry-running RES5), CausesOfDeathCheck red on one line: the played city's 1953 season at 76.4% against 93.8%.
  - **The cause was in the harness.** `Game.nextMonth()` counts the month
    before the engine runs. Section 15's observer labels each month with
    `ran[0]`, read before the month: the month before the one played. My
    polio accumulator took that label, and 76% is the season read a month
    late (about .76 by hand).
  - **The fix.** The accumulator reads `city.getMonth()` after the month.
  - **The rerun** (`./batch-check.sh CausesOfDeathCheck`) is exit 0. Polio in
    the played city is 1952 1.609, 1953 2.475 and 1954 0.739 per 100,000,
    with 93.8% of 1953 July to November.
  - **Section 15's own years** (1921, 1951 and 1981 against the life tables)
    carry the same one-month label: February to January. That is main's
    reading, left as it stands, since moving it would move its figures.
- **After the review's mends and the merge of 0.9.292**
  (`./batch-check.sh CausesOfDeathCheck MedicineCheck SaveFileCheck`, on the
  gate box): exit 0, all three green. Section 16 prints 1937 at 1.950 against
  1953's 3.246.

### 5a. The ALL dry run, Sk65M83w: KeptCheck's bond fixtures, known by name (KBM1)

`sh tools/gate.sh MED4 --dry-run` on 26e9c2edb, run
`/home/jerus/cbs/runs/cbs-gate-MED4-Sk65M83w`. The suite took 3,390 s.

**The verdict.**

- One harness red, KeptCheck: 16 failed and exit 16. The 16th is section 31's
  "a plot bought", main's known KLB1, judged `[known]`.
- The 15 NEW lines are all on the bond market and the fund's pages.
- Every other harness is green.

**The cause, traced against main's run** (RES5's dry run
`cbs-gate-RES5-w7oF3j8d`, the tree main became at 0.9.292, whose KeptCheck
has only the KLB1 line).

- **The city.** KeptCheck plays `LongPlaytest.probeTodayCity`, founded today's
  way. Polio itself is 0 there (its history is 0 after 1965, and M3's
  `ahead` is 1 in a TODAY city).
- **How MED4 moves it.** It moves through the children's split: polio takes its
  share of the capped swing excess, so the children's other causes are about
  0.3% lower. The path parts from there.
- **On MED4's path the city has no business bonds:**

| reading | MED4 | main |
|---|---|---|
| businesses' bonds outstanding (section 60) | 0 | 140 |
| "every bond a row" lines | 75, then 75 | 286, then 2,208 |
| the fund's lots / securities in its reach | 13 / 17 | 26 / 159 |
| a lasting bond the fund holds (section 62) | none (`null`) | B:3436, 30 months |
| FP1's securities listed (section 63) | 31 | 173 |
| KF63's let-go month | 0 settled | 150 settled |
| bonds in the panel (UX11) | 0 at m5606 | 198 at m5625 |

**Every red is downstream of that premise.**

- **The five "the redraw and the next equal a page built new" lines** are
  refused choices: Show more is absent (31 rows is under 40), or the fund's
  reach has no lasting bond.
- **The two row-position lines** fail on an empty Bonds list. The next line,
  "the replaced rows' fields equal a page built new", is OK.
- **`searchPagesLong` tries to cause its own premise,** but it copies an
  existing bond's issuer and coupon, so on an empty market it sells nothing.
- **No line is a page drawn differently while its fixture holds.**
- **It has happened before.** The same 14 lines (all but the panel's) were red
  on RES5's first dry run, `cbs-gate-RES5-TzfBbUMG`, on the same empty market
  (0 bonds, 17 securities). They went green when RES5's mend moved the path
  back.

**By rule 3** they pass by name: fifteen `## known-reds` rows under KBM1,
queued in the ship file.

- **KBM1** makes KeptCheck cause its own bond market. It issues long native
  business bonds through `BondMarket.issue`, with an issuer from a sector and
  a coupon at the market rate.
- That gives at least two lasting bonds, more than two Search pages, and one
  held outside the fund.
- Its fixtures must stay red on the empty-market path without it, and no
  assertion is weakened.
- The ship file's first line is the run's gate-run comment.

**For the record, check reality.** A city of this size with no business bonds
at months 2,151 to 5,606 is worth a look. Its bank's wholesale spread reads
0.0000 against main's 0.0300. That is a path property main's model reached
too (RES5's first dry run), not MED4's code, and not this batch's.

## 6. Deaths and life expectancy, before and after

**The trace** is a scratch run on the laptop of section 15's city
(`LongPlaytest.probeCity`, played to December 2024): main 174179489 (0.9.292)
before, this branch at 6b0c749df (the review's mends, merged with it) after.

- Each month is labelled by the month that ran.
- Deaths are per 100,000, and the total dead per 1,000 a year.
- e0 is `CityMeasures.lifeTable` on the year's deaths by band.
- Each cell reads before → after; polio is after only.

| year | people | heart | stroke | cancer | diabetes | pneumonia | TB | polio | dead/1000 | e0 |
|---|---|---|---|---|---|---|---|---|---|---|
| 1921 | 1912→1915 | 350.6→352.0 | 168.4→169.1 | 233.6→234.6 | 39.1→39.3 | 234.3→233.1 | 214.9→207.6 | 0.19 | 24.64→23.82 | 48.7→50.2 |
| 1931 | 1896→2059 | 398.2→398.3 | 139.6→139.7 | 245.0→245.3 | 42.9→42.7 | 217.8→220.9 | 169.9→173.6 | 0.35 | 22.38→22.37 | 52.9→52.9 |
| 1937 | 1753→1818 | 437.6→443.2 | 130.2→131.7 | 256.5→259.7 | 48.9→49.7 | 209.9→216.4 | 154.1→166.3 | 1.22 | 25.53→27.64 | 47.1→44.1 |
| 1951 | 1786→1849 | 496.2→490.9 | 134.3→132.8 | 290.1→285.7 | 48.6→48.2 | 94.8→94.0 | 25.5→25.9 | 0.87 | 18.97→19.15 | 59.4→58.5 |
| 1953 | 1798→1863 | 464.2→499.9 | 125.7→135.7 | 274.9→297.8 | 45.4→48.6 | 91.2→92.0 | 17.4→17.4 | 2.50 | 17.07→18.42 | 61.8→61.0 |
| 1961 | 2888→3239 | 456.2→431.4 | 125.5→118.5 | 290.8→272.8 | 43.5→41.3 | 67.7→65.5 | 11.0→10.9 | 0.08 | 18.29→15.21 | 60.3→64.8 |
| 1981 | 7610→8847 | 350.6→380.1 | 81.0→88.8 | 332.5→360.3 | 41.6→44.7 | 22.5→25.7 | 0.3→0.3 | 0.00 | 13.75→15.44 | 68.3→67.0 |
| 2001 | 11361→16150 | 279.8→275.1 | 72.2→71.0 | 367.8→362.5 | 47.1→46.3 | 28.9→28.2 | 0.3→0.3 | 0.00 | 14.44→14.39 | 70.7→69.6 |
| 2024 | 20814→26178 | 234.0→235.7 | 56.1→56.6 | 294.6→296.2 | 25.2→25.4 | 32.8→33.0 | 0.4→0.4 | 0.00 | 13.83→13.98 | 71.5→71.2 |

**Polio itself.**

- **1953 is 2.50 per 100,000** in the played city, 77% of the source's 3.25.
  The city's childcare cuts the babies' and children's part of the swing
  excess, so a played city stands below the default city's 3.19.
  - 1952 is 1.62 and 1954 is 0.75.
  - Section 15's run on the box agrees: 1.618, 2.501 and 0.750, with 93.8% of
    1953 July to November.
- **1937 is 1.22** against the default city's 1.95. 1937's dead are still
  mostly children (its pattern is 11/27 of the way from 1926's to 1953's), so
  childcare cuts more of it than of 1953.
- **By 1961 it is 0.08**, and 0 from 1965.
- **1921's 0.19** is `POLIO_1900`'s ordinary level, less childcare's cut.

**The other columns are two cities, not polio.**

- **Polio is in the city from month 1.** It has `POLIO_1900`, and its share of
  the children's split moves their other causes about 0.3%.
- **When the paths part.** The people differ by 0.1-0.3% from 1913, and by over
  1% first in 1929 (+1.1%), then +8.6% in 1931.
- **How far apart they go.**
  - The gap is near +4% to 1957.
  - It is +14% in 1960-62 and nearly closes in 1966-69.
  - It is +17% in 1980-83, +43% in 2000 and +26% in 2024.
- **Life expectancy breaks the same way.** It is 6 years lower in 1955-56, 3-4
  years lower in 1972-85, and 4.5 years higher in 1961.
- **None of this is polio's own dead.** Polio kills about 0.05 of a person in
  1953, in a city of about 1,860 with about 35 deaths a year. These are one draw
  of a chaotic path, as MED3's §6 found.
- **The judges.** The causes' own effect is what section 16 asserts. The
  ensemble (section 7) judges whether the paths move systematically.

## 7. The ensemble

One 80 on the gate box, label MED4, classes of 5b5ce7c13 (main 174179489,
0.9.292, plus MED4 after REV-MED4's mends). It is scored against main's newest
baseline, `docs/ensemble/0.9.292.md`, and committed as
`docs/ensemble/MED4.md`. It took 220.9 minutes of runs, 8 at once.

**Verdict: PASS.**

- 80 of 80 runs, none short.
- Criteria 24 of 25 (H2 vacuous, H1 retired, neither counted).
- The hard criteria 10 of 10: M1 and F1 pass in every policy, so no money audit
  failed and there was no LongPlaytest finding.
- Changed verdicts: none. A2 fails on both sides, as it does in 0.9.292.

| policy | id | MED4 | 0.9.292 |
|---|---|---|---|
| AUTO2 | A1 inflation m240-end | 2.78% [1.93 to 2.97], 16/16 in band | 2.78% [2.32 to 3.12], PASS |
| AUTO2 | A2 longest spell over 10% | 20 [11 to 40], FAIL | 22 [13 to 44], FAIL |
| AUTO2 | A3 deflation; final/peak | 0 [0 to 11]; 99.99% [94.69 to 100] | 0 [0 to 9]; 100% [96.75 to 100] |
| ZERO_SLACK | S1 | 2.92% [0.16 to 7.33], 16/16 | 3.34% [0.22 to 6.08], PASS |
| SHOCK | K1 | 20.26% | 21.35% |
| SHOCK | K2 | 1.67%; -0.07% | 1.77%; -0.13% |
| HIGH | R1 | -3.37% | -3.70% |
| HIGH | R2 | +0.97 pt | +0.97 pt |
| HIGH | R3 | -3.12%, 0 above +1 pt | -3.62%, 0 above +1 pt |
| ALL | T1 40,000 people | 16/16, m746 [640 to 2,024] | 16/16, m734 [617 to 2,149] |
| AUTO2 | T2 final people | 5,023,574 (0.93x) | 5,380,086 |
| ZERO_SLACK | T2 | 2,936,628 (0.95x) | 3,093,878 |
| ZERO_HOT | T2 | 5,932 (1.04x) | 5,726 |
| SHOCK | T2 | 56,954 (0.91x) | 62,362 |
| HIGH | T2 | 26,980 (0.91x) | 29,688 |
| ALL | pairing, identical to the AUTO2 twin before the switch | 64/64 | 64/64 |

- **Bank failures:** AUTO2 had 36 in 13 of 16 runs, against 71 in 14 in
  0.9.292.
- **Reading the lag** (`tools/ensemble/README.md`, "Reading a lag"): every
  policy's median people stand within 1.5x of the baseline's (0.91x to
  1.04x), which says nothing, so no control is owed. AUTO2's range is wider
  at both ends (0.28 to 8.2 million, against 0.15 to 7.1).

**Polio, deaths by cause and life expectancy.** The 80 does not show them, as
MED3's §7 found.

- Its columns (`Ensemble.columns`) carry people, prices, money and the works.
- `-Densemble.extra` takes only argument-free getters, and a cause's deaths are
  read by `getYearDeaths(Cause)`, so they cannot go there.
- Section 6's trace and section 15's played city are this batch's figures for
  them.

## 8. For the manual

Not this batch's to publish. For the next edition:

- **Polio is a cause of death**, in the health tables by cause with "the polio
  vaccine from 1955" as what lowers it.
- **A 1900 city has its ordinary deaths** before 1927, then Canada's own
  epidemic years 1927-1965: 1937, 1953 (481 dead), 1959. They come July to
  November, and from 1926 to 1953 they move from small children to adults.
- **The polio vaccine (M3, April 1955)** cuts polio deaths to 0.3% over ten
  years from the row's month. A city that finds it decades ahead has no 1953.

## 9. What is left

- **POL1 (queued, restated by REV-MED4):** a sourced deaths series for the years with none found:
  1927-48, on the all-case ratio (481 of 8,736), and 1949, 1954-56 and 1961-62, on the paralytic (481 of 4,963), in place of both.
  - 1937 reads 1.95 per 100,000 on the all-case ratio.
  - Ontario's own 1937 ran at 4.7% of cases [PO-2].
  - Leads: the NOVS Special Reports 43(9), 1956. The 1961 Year Book snippet (5
    dead) is a lead, not a figure.
- **`research.json`'s M3 `effect` text** says "494 deaths" for 1953 (the later
  histories, PO-16 and PO-18). The cause uses the Year Book's 481 [PO-3], the
  study's choice. The row's text is the research design's, and is left as it
  stands.
- **`ServicesScreen`** (UX20's) gains one switch line; nothing else on screen
  changed.
