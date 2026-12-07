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
    Otherwise the study's rule: PHAC's rate × 481/4,963.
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
2. **★ The study's .097 rule for the years with no deaths found.**
   - Kept as the study set it. The cost is 1937: 3.43 per 100,000, above
     1953's 3.25.
   - Against the rule:
     - Ontario's 1937 was 119 dead of 2,546 cases, 4.7% [PO-2];
     - the sheet finds PHAC's counts before 1949 are all cases, not only the
       paralytic.
   - For the rule: PO-8's ordinary years run 0.5-2.0.
   - A sourced deaths series for 1927-49 would settle it; it is queued as POL1.
   - *Recommend:* keep it until POL1.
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
  - 1937 (no deaths found), 1959 (deaths) and 1965 follow the source's
    arithmetic.
  - 1927-1965 are its years, and none die 1966-2100.
  - 1937 and 1953 stand above the years either side.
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

## 6. Deaths and life expectancy, before and after

**The trace** is a scratch run on the laptop of section 15's city
(`LongPlaytest.probeCity`, played to December 2024) on main 6964a734f and on
this branch.

- Deaths are per 100,000, and the total dead per 1,000 a year.
- e0 is `CityMeasures.lifeTable` on the year's deaths by band.
- Each cell reads before → after; polio is after only.

| year | heart | stroke | cancer | diabetes | pneumonia | TB | polio | dead/1000 | e0 |
|---|---|---|---|---|---|---|---|---|---|
| 1921 | 346.5→349.2 | 166.1→167.3 | 230.6→232.5 | 38.5→38.8 | 231.1→230.5 | 205.3→204.9 | 0.19 | 23.36→22.99 | 50.6→51.5 |
| 1931 | 396.0→405.5 | 138.6→141.5 | 243.3→248.7 | 42.6→44.6 | 210.6→227.0 | 167.3→208.4 | 0.65 | 21.88→26.95 | 53.4→45.5 |
| 1937 | 443.6→433.9 | 131.6→128.7 | 259.9→253.3 | 49.7→48.8 | 212.3→205.2 | 159.1→170.4 | 2.09 | 26.98→26.79 | 44.9→45.0 |
| 1951 | 500.7→465.4 | 136.2→125.8 | 295.9→270.8 | 48.2→45.8 | 103.9→93.6 | 26.9→24.0 | 0.86 | 20.33→17.17 | 58.0→61.7 |
| 1953 | 532.4→452.6 | 144.3→122.5 | 317.2→267.7 | 51.9→44.4 | 95.5→89.1 | 17.4→16.9 | 2.46 | 23.19→15.92 | 53.1→63.9 |
| 1961 | 452.6→448.8 | 124.4→123.2 | 287.9→288.0 | 43.3→43.0 | 67.9→70.6 | 11.1→11.6 | 0.08 | 15.84→16.12 | 64.6→64.5 |
| 1981 | 386.9→390.1 | 90.7→90.7 | 368.0→371.5 | 45.5→46.2 | 26.9→26.2 | 0.30→0.31 | 0.00 | 16.41→16.22 | 65.7→65.5 |
| 2001 | 290.4→272.7 | 75.1→70.4 | 382.3→359.2 | 49.1→46.2 | 29.8→28.1 | 0.33→0.32 | 0.00 | 16.20→14.24 | 66.4→70.0 |
| 2024 | 231.9→234.9 | 55.6→56.4 | 294.3→294.9 | 25.1→25.3 | 32.4→32.9 | 0.36→0.36 | 0.00 | 13.80→13.99 | 71.0→70.8 |

**Polio itself.**

- 1953 is 2.46 per 100,000 in the played city, 76% of the source's 3.25. The
  city's childcare cuts the babies' and children's part of the swing excess,
  so a played city stands below the default city's 3.19.
- 1937 is 2.09 and 1951 is 0.86.
- By 1961 it is 0.08, and 0 from 1981.
- 1921's 0.19 is `POLIO_1900`'s ordinary level, less childcare's cut.

**The other columns are two cities, not polio.**

- **Polio is in the city from month 1.** It has `POLIO_1900`, and its share of
  the children's split moves their other causes about 0.3%.
- **When the paths part.** The people first differ in 1911, and by over 1% in
  1922.
- **They break in 1929-30.** Main's city jumps from about 1,850 to 2,440
  people, while the branch's stays near 1,870.
- **After that the branch's city is smaller.** It is 12-38% smaller (−29% in
  1953) and level about 1965-70. It is about −20% from 1980 to 2015, and
  ends 2024 23% larger (31,757 against 25,834).
- **So the other causes' moves after 1930 come from the path.** That includes
  1931's TB and pneumonia and 1953's dead per 1,000. With about 2,000 people,
  they are one draw of a chaotic path, as MED3's §6 found.
- **The judges.** The causes' own effect is what section 16 asserts. The
  ensemble (section 7) judges whether the paths move systematically.

## 7. The ensemble

ENSEMBLE_RESULT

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

- **POL1 (queued):** polio's deaths for 1927-49, 1954-56 and 1961-62 from a
  sourced series, in place of the study's .097 rule. 1937 now reads 3.43 per
  100,000; Ontario's own 1937 runs at 4.7% of cases [PO-2]. The 1961 Year Book
  snippet (5 dead) is a lead, not a figure.
- **`research.json`'s M3 `effect` text** says "494 deaths" for 1953 (the later
  histories, PO-16 and PO-18). The cause uses the Year Book's 481 [PO-3], the
  study's choice. The row's text is the research design's, and is left as it
  stands.
- **`ServicesScreen`** (UX20's) gains one switch line; nothing else on screen
  changed.
