# KT2 — the Sectors list's kept month: notes

Built by Claude (KT2, headless, started by the orchestrator) on batch/KT2, cut
from origin/main 0.9.227 and merged with 0.9.228 (MKR1) and 0.9.229 (UX2). The
brief is `docs/queue/KT2.md`.

## 1. What was found

Reproduced on the gate box, quiet (no gate, night or ensemble, no other JVM,
load under a fifth before each run; one JVM at a time, Monocle, `-Dcbs.timing=hard`,
the Earth and world of `~/cbs/main/data`), 2026-11-30 05:05 to 05:57 UTC.
`KeptTimingCheck`'s own sections to 52, unchanged, each in a JVM of its own; the
median of 9 kept months (draw, CSS and layout), in ms:

| tree | the kept month | built new |
|---|---|---|
| 0.9.215, 83ce96a56 | 5.7, 5.3 | 14.6, 15.1 |
| RES3, 0.9.216, 4d9c5aebe | 46.0 | 58.0 |
| main 0.9.228, ddbe3a946 | 69.8, 65.9, 67.8 | 78.2, 80.0, 79.2 |
| main 0.9.229 (UX2), ca3527fc8 | 71.6, 67.7, 67.0 | 79.8, 80.3, 79.6 |
| **KT2 on 0.9.228** | **3.3, 3.0** | 12.1, 12.4 |
| **KT2 on 0.9.229** | **3.7, 3.4** | 12.2, 12.2 |

- **The bisect.** 83ce96a56 and 4d9c5aebe are adjacent first-parent merges of main,
  so nothing lies between: the line moved at RES3. `SectorScreen`, `Kept` and
  `KeptTimingCheck` have no change of substance between them. The nightly's own
  pairs read the same (0.9.215 5.1 to 5.3 ms, RES3 45.3 to 48.6).
- **UX2 does not move it.** `Kept.Places` is inside the spread on either side (main
  65.9 to 69.8 before, 67.0 to 71.6 after; KT2 3.0 and 3.3 before, 3.4 and 3.7 after).
- **Since RES3 it grew again**, 46 to 68: RES4 put parking in the same forecast (a
  home's weighing 1.37 ms at RES3, 2.06 to 2.27 at 0.9.228), and the city is larger
  (30,686 people for RES3's 17,020).

**The profile** (JFR, 10 ms samples, 300 kept redraws): of main's 1,077 samples 1,012
are in `BuildCard.sectorInvestors()`, 960 in `RealEstate.estimatedMonthlyProfit()`
and `HousingMarket.candidateIncome()`, 893 in `forecast()`; 0.9.215 has 12 of 103
in `estimatedMonthlyProfit()`, 42 in `sectorInvestors()`. CSS 0.07 ms and layout
1.6 ms are unmoved, the page's nodes 723 kept and 0 made, 729 before: no node, the
draw alone (69.1 of 70.7 ms). Measured alone at 0.9.228:

- `sectorInvestors()` of every sector, 119 market buildings: 32.6 ms;
- Real Estate's, 14 homes, each a forecast of its own: 30.0 ms;
- the other 24 sectors together: 2.6 ms;
- 0.9.215, Real Estate's 3 homes: 0.001 ms each.

It is asked for twice a draw: by each card (533 samples) and by `noWordYet()`, the
list's first-month line (491), which walks the market order to the first sector
with a word. RES3 made `RealEstate.estimatedMonthlyProfit()` the whole housing
forecast with one candidate added (`HousingMarket.candidateIncome(game, t, 1)`),
and the catalogue 14 forms for 3.

## 2. What changed

- `BuildCard.sectorInvestors()` weighs nothing. The word, its kind, and what is on
  the sites come from `getLastInvestment()`, `Game.sitesPlan()` and the stacks'
  contracts, with the sites' facts `investors()` reads now in one shared `site()`.
  Its `buildings` component is gone. Each was the same value before, so no card
  changes.
- `BuildCard.sectorBuildings(game, sector)`, new, weighs each of the sector's market
  buildings, for the Investors page, which shows each weighing. `SectorScreen`'s
  `buildingsList()` takes that list.
- `SectorScreen.noWordYet()` reads the word, not the record.
- ★ **Nothing is held.** The figure the cards show needs no weighing, so the cause is
  the question, not its answer: AP1/AP5's held-figure rule does not arise, and the
  trace and the saves have nothing to move.
- ★ **KEPT_SECTORS_MS stays 18.** The mend is 3.0 to 3.7 ms on the box, below the
  budget's margin; its javadoc's figures (8.3 to 9.2 ms) are the PC's when it was
  set, and no new dial was asked for.

## 3. Checks

- **The picture.** Scratch driver (`Kt2Pics`): the list, the list opened, and each of
  25 sectors' Operations, Investors and Investors-as-a-statement, at four months
  (605 to 626) of one played city, drawn kept, the animations finished, held still:
  the node signature and the pixels of 308 drawings, main (ca3527fc8) against the
  merge: **all 308 equal, signature and pixels**. UiSteadyCheck's 18 Sectors lines on
  the PC: identical on 0.9.228 with and without the mend; 18 of 18 OK on the merge of
  0.9.229, its one red main's (government-revenue, UX10, an exact line of gate.txt). `PagePictures`' md5s, which the brief asks for, are
  no verdict either way: main against main differ (the money figures counting up are
  caught mid-count, 99 to 37,000 pixels by the page, and its Monocle framebuffer
  overflows), on the box and the PC; the Investors pages, the only ones whose
  code changed by more than a word, read equal whole in all the pairs.
- **The trace** (LongPlaytest, 2,400 months, one machine at a time): **the eight md5s
  equal**, on the box, main (ca3527fc8) against the merge (5dd19ba28):
  t-bank 9f6ad9dd, t-bonds 0fb9572b, t-borrow 54156a66, t-build d3876777,
  t-house 971d530c, t-labour 854e3438, t-month 1ae29e56, t-pop 41ebc7e9. On the
  laptop main (ddbe3a946) against the merge: equal over the 2,317 to 2,383 lines each
  file had when main's run was ended before the laptop's restart. The laptop's traces
  part from the box's at month 1,580, main's as the merge's do, so that is the two
  machines' (JDK 21.0.4 and 21.0.13); the box's are the ones the ensemble's baseline
  has. LongPlaytest's one red there is main's, on the list (CL7, m2400). The code that
  moved is asked for by no month: `grep` finds `sectorInvestors()`, `sectorBuildings()`
  and `investors()` in `ui/` and the harnesses only. After 5dd19ba28 only harnesses,
  docs and records changed.
- **KeptCheck** on the merge (laptop): green but two reds that are not this batch's: "a policyRow was found on the
  page of this city" (main's, HT1-H, on the list), and "soft-only renderer images have
  zero GC retention age", a JVM flag AllChecks gives it and my direct run did not.
  Section 47: folded 0, opened 0, Operations 0, Investors 14 of 14. Its first
  version played a month per reading, and section 49's note then read red (main's HT1-H
  row); it plays none now, so the sections after it see main's months.

- `BuildCardCheck` section 8 (laptop, green): the word's site figures equal what the
  buildings' lines add up to, to the bit; `sectorInvestors()` weighs none, and
  `sectorBuildings()` each once. Six mutations, each red (scratch): weighing in the
  word; the wait the last site's instead of the longest; the sites that are not
  theirs counted; the on-site figure the last site's; the city's order among them
  dropped; a public building in the list. The second was green at first: the
  fixture's longest wait was its last site's, so section 8 now orders the landlords'
  flats (31.4 months) ahead of the duplexes (11.3).
- `KeptCheck` section 47 (new): the list's month weighs no building, folded or
  opened, nor does the landlords' Operations page; their Investors page weighs each
  of theirs once.
- `ReadPathCheck` (reads `sectorBuildings()`), `batch-check.sh --fast`: green.
- The pick is 52 of 274 harnesses, not ALL, so no dry run is owed; the review line
  reads "not needed - no money, saves or threading in the diff".

## 4. Left, and found in passing

- **KT3** (queued): the pages that do show weighings still pay a forecast a home,
  30 ms for Real Estate's Investors page. Not built: it is a getter of its own, in
  the model.
- `KeptTimingCheck` at the suite's 2 GB runs out of memory on the fund's Activity page
  (section 68: 3,974 nodes) and hangs, on plain main 0.9.228 too: KTO1 and OX2 have it,
  and the nightly of 2026-11-30 met it. So the tables above come from a scratch `main`
  that runs its own sections to 52 and stops; nothing in section 52 reads what comes after.

## 5. For the manual

Nothing a player reads changes. Not this batch's: `docs/manual.*` is untouched.

## Where things are

`~/cbs/kt2-work` on the gate box is removed; the probe and the scripts are in this
worktree's `target/kt2/`, and its readings, profiles and run logs in `target/kt2/box/`,
untracked: they end with the worktree.
