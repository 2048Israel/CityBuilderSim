# RW1 — The world's delay

18 December 2026 · [Brief](RW1.md) · [Study, evidence and proposed rows](../studies/RW1.md)

The change is the study and its index entry. No model, data, check, save,
manual or queue change. The two builder proposals are for Jerus's decision
in the study alone.

## Reproducing the finding

Main at `6ed91a2b4` (0.9.359) supplied both arms. Through `3fe256645`,
including FEED1, the intervening changes were documentation only. I used
`tools.Where` on the individual date, discovery, equipment, medical, view,
restore and city methods. [EDU2](EDU2-notes.md), [R1g](R1g-notes.md)
and [SCH1](SCH1-notes.md) explain the founding faculty, the unfitted start
and the crew changes. The [study](../studies/RW1.md#what-the-dates-mean)
gives the published evidence and corrects the scope of the 44-year mean.

* **Red on main.** Repeat `DiscoveryCheck.sectionSeven`'s
  `new Research()`, empty `EnumMap<Field, Double>`, seed 20261010L and
  monthly step through 2,400. Collect each arrival month by code. Compare
  with the entry's world month, then with that month plus 240. Against
  history there were zero mismatches, against the proposal 113. No
  duplicate or local finds. PE14 closed at 125, open at 126 and 209,
  known from abroad at 210. It was already known at 449 and 450.
* **Scratch rule.** Open at W − 120 if needs allow it. Keep the world's
  date, shift the city date and the pile clearing and arrival event by 240
  months. For PE14 the opening changed from 126 to 90. It stayed open at
  210 and 449, arrived at 450, and all 113 dates matched. A pile just
  0.000001 short of PE14's seed-0 hidden size with 22 engineers at 450
  was cleared by the gift. There was no local win. PE17 opened on PE14,
  including the restored local finish at 300. The unchanged view still
  called that finish foreign at 210. It needs both a date and a source fix.
* **Staffing.** Run `Research.month` to month 1,855 (last W 1,614), seeds
  0–15, fixed staff in engineering and medicine only. Cross the field lags
  and a ten-year window with delays 0 and 240. Check finds plus arrivals
  equal the catalogue count in every run. The study reports all four
  combinations. With 22 in each field and both changes there were 64 early
  results, one on W and 220 later. These are researcher tests, separate
  from the cities and their actual employment.
* **Use and payment.** Load the packaged Grain Farm, pass one missing
  tractor to `EquipmentFit.judge` with gain 100, cost 1, rate and hurdle
  zero. Only knowledge prevented the fit before 450 in the delayed arm.
  Test `LicenceFees.onGain` with the 22-person runs, first as written and
  then exempting only a completion before W. The 166 eligible later
  completions went from zero to 25 per 100 of gain, 29 early ones stayed
  exempt. No charge on zero gain or on expiry. No guessed cash totals.
* **Working state.** With 22 per science field and seed 0, serialise the
  `DataSave.setResearch` record through Gson. Restore grants, posts,
  piles and finds into a fresh Research at 209, 210, 300, 449 and 450.
  The pile counts were 13, 13, 11, 13, 13 and local counts 9, 9, 11,
  15, 15. Compare with the uninterrupted instance each following month,
  replacing the copy at the next cut. Piles, finds and both event lists
  matched through 1,855. This exercised no game save slot or converter.

## Played comparisons

★ Use the strict no-work control to isolate the dates. In an ignored
scratch clone only, pass no city or lab researchers at `Game.workTheResearch`
in both arms. Retain the lab counts, school places, payroll and the
fitted start's idle step. Assert no local work or finds in the monthly
observer. Keep `ResearchCatalog` unchanged. For the delayed arm use the
city date in both cached equipment and recipe lookups, preserve the
literal-year path and allow signed medical shifts in `MedicalRows` and
`CausesOfDeath`. Nothing changes research work on the shipping branch.

The scratch calls were individual `./batch-check.sh LongPlaytest` runs on
the check box with the repository's two data paths, Standard Danzik, the
usual player, `-Dplaytest.founded=1900` or `today`, `-Dplaytest.seed=N`
and `-Dplaytest.months=M`. Keep the exact month from `monthObserved` since
the final advice can carry on past it. Record population, unemployment,
`realGdp2015Usd()`, farm horse share, arrivals, finds and PE14 knowledge.
Sum the last 12 GDP readings in thousands and divide by 1,000,000 for
billions. The [paired results](../studies/RW1.md#what-a-city-forgoes)
include every seed. All measured months were present once.

| Start | Seeds | Months | Current | Delayed |
|---|---|---:|---|---|
| 1900 | 0 | 2,400 | pass | pass |
| Today | 0 | 2,400 | pass | pass |
| 1900 | 1, 2 | 600 | both pass | layout findings below |
| Today | 1, 2 | 1,020 | both pass | both pass |
| Today, move E16 alone | 0 | 1,020 | use long control | pass |

The short ensemble uses the exact prefixes of the two seed-0 pairs
alongside seeds 1 and 2. Short runs include both tractor dates in 1900
and the wind date in the fitted start. For the extra fitted run, delay
only E16 at the knowledge lookup. The four economic and equipment series
matched the all-code delay for all 1,020 months. This separates the wind
effect from E19, also dated near the first divergence. No money audit
failed in any of the 13 runs. The scratch logs and measurement code live
under local `target/` only.

### What the layout checks caught

In the delayed 1900 seed 1 at month 600, only 12 of 105 industry boxes
(11.4%) were inside the homes' median distance, 1.03 km. The check
requires at least 25%. The control had 31.8%. In delayed seed 2, 2 of 41
(4.9%) were inside 1.37 km against 55.6% in the control. Also 27 of 41
(65.9%) were beyond the homes' 90th percentile at 3.08 km, over the
one-third limit. The control had 10.9%. The test reads the final layout,
so the seed-0 month-600 prefix has no separate verdict. These failures
belong to the scratch alternative. They do not establish which change
in building orders produced the pattern. No threshold, fixture or
known-red entry was changed. Reproduce and resolve them before activation.

## Decisions

* ★ Use a common ten-year opportunity and a predictable twenty-year
  fallback. The evidence supports a range. The shorter field windows
  remain a useful control because opening more work divides the staff.
* ★ Keep parents first, cash and inputs real, imported equipment subject
  to local knowledge, and jobs tied to the actual fit. Reserve the fee
  exemption for pre-world invention so adaptation can still pay a licence.
* ★ Keep the fitted start's historical exceptions. Those cities cannot
  research their way out. EDU2 already supplies researchers in 1900.
* ★ Derive arrival and source, preserve monthly flows and protect existing
  rights. Use the pre-launch format and floor bump for a breaking change,
  or a tested conversion once pinned. No bump in this batch.
* ★ Keep the forecast, chart and notices on the same city dates. The
  current screens assume any local find necessarily beat the world.

Read-only helpers located the playtest controls, reviewed earlier records,
traced consumers and compared the long and short logs. Their findings
led to the strict zero-work input, signed medical shifts, the wind control
and the layout counts above. They supplied no edits.

## Branch checks

`./batch-check.sh --fast` and `./batch-check.sh --pick` both exited 0.
Compilation passed, the maps did not change, Stale reported zero firm
findings and the pick was NONE of 330. `git diff --check` passed. This
Markdown-only branch leaves the default trace unchanged. No release
ensemble, dry run, gate log, suite cost change or review is due.

## For the manual

Nothing changes for players in RW1. If approved, distinguish the world's
date, the date research may start and the date knowledge arrives for free.
Use the tractor to show why a farm can still have horses after the city
knows the machine. Explain invention versus adoption, the licence period
and the difference between paying for a post and filling it.
