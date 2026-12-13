# MVF1 — The map's visible faults

The work was checked against `f60888074` (SPD1-L), with SCW1, SCT1 and PTW1 already merged. The map still reads the city in one direction. No simulation rule, save format, land purchase or highway link search changed. Existing map records still load through their existing formats.

## Railway

- **ML1.** IslandRailCheck 7b changed the rail freight weights with twelve paid cars already in place. The live view held six cars at the island and five in reserve. Reload put eight cars at the island. ★ The allocation cache now uses the integer car deal and the identities of the pieces receiving it. Both paths put eight cars at the island, one at home and three in reserve, with the same map signature. This fixture exercises the arithmetic behind the Danzik report. ReloadCheck passed on the final box run.
- **RH1.** MainLineCheck and MapCheck fitted a 41.4-car Bergen hopper through the 15 × 7 shore ground. The existing short station could be replaced in January, and the new opening needed that replacement even though the longer station already fit. ★ A new depot takes the through-hub layout immediately when the straight gate allows it. An existing short station takes it on the January inspection, with its platform footprint kept and the rear route reconstructed from the sidecar. The opening now holds the same station from month 10 through month 49. The January replacement, reload, and existing bent-gate checks passed.
- **PW2-T.** RailDrawCheck 29 found three of four turnouts visible in the iron city. On tile `(11239,11611)`, an Iron Mine box covered the approach and left its resource mark over the turnout. ★ The painter keeps the mine in the site count and the raster leaves the fixed track centers legible across that plot. All four turnouts and their routes passed.

## Plan

- **PW2-B.** PlanCheck 14g found one house astride the incidental street on the shore curve in district `(7,-25)`. The block merge had reclaimed part of the curve band. ★ The band stays reserved when that block merges. The same curve and 3,477 boxes remain, with zero overlap.
- **BMV1.** The archived PFR1 city moved its same 9 × 9 Water Treatment building in district `(-1,0)` from `(215,9)` at month 601 to `(214,1)` at 602 with the same 874 carried entries. A second replay of month 601 already moved the box and grew the wall from 39 to 60 events. ★ A keep dated at its source purchase cannot be released by that same purchase during replay. Earlier keeps still release when the existing rules allow it. The dated-wall PlanCheck failed before the fix and passed after. Five replays of the archived inputs held the same 1,076 boxes and 72 wall events.
- **MSNC1.** The archived UX23-C city at 4,735 people, 65 buys and 909 district counts reported `1198 [3,1135,1]`. The last count came from a watch that could join the ends by turning on water and crossing steep ground. The streets were already drawn correctly. ★ MapCheck now follows only legal straight connections with their dry ends and grade limits. The same city reports `1198 [3,1135,0]`. The assertion fails on the old off-grid 14-cell detour and passes with the fixed watch. It also checks the legal six-cell street bridge and the 14-cell arterial on its alignment. This change produces the same raster.

## Packed rim

★ The rim keeps in-band arrivals in ledger order, removes departed entries by index even when they share a footprint, and invalidates its layout as the live entries change. Once the reserve is reached, eligible fractional homes can also fill spare owned ground in districts that have room. Further infill uses existing street frontage on intact urban industrial estates after the ordinary options are exhausted. Farms, mines, outer estates and whole-plot homes retain their existing placement rules. The standing Construction Depot stays put in the new PlanCheck frontage assertion, which failed before and passed after. The broader estate change was dropped after the farm-carry check exposed its effect. The full-district purchase fixture now uses intake derived from the owned-plot ceiling so it still reaches capacity before testing the same purchased ground and the same carry law.

The targeted seed-0 1900 trace at 4,000 months first packed 306,980 of 1,724,503 homes, above its 17.42% footprint bound. On the same trace the frontage fix brought that down to 273,966 (15.88%). The final gate-box validations covered the following runs.

| LongPlaytest | Packed homes | Industry inner / outer | Standing-box comparisons and moves |
| --- | --- | --- | --- |
| 1900, seed 0, month 4,000 | 187,888 of 1,176,172 (15.97%) | 68.4% / 5.1% | 21,638,083, zero moves |
| 1900, seed 1, month 2,400 | 175,154 of 685,461 (25.55%) | 44.4% / 30.7% | 8,502,700, zero moves |
| Today, seed 0, month 2,400 | 325,528 of 2,337,412 (13.93%) | 75.8% / 1.9% | 45,936,239, zero moves |

The month-4,000 limit applies to the first row. The seed-1 industry ring met its existing outer-arm bound. Its CopperRefiningCheck child exited green. Each run kept the exact housing bands and conserved every box.

## Checks and pictures

- `batch-check.sh --fast` passed, with zero firm Stale findings and 262 soft findings. The named gate-box checks passed for MapCheck, PlanCheck, MainLineCheck, IslandRailCheck, RailDrawCheck, BridgeMapCheck, ReloadCheck, IndustryRingCheck, SankeyCheck and DrawnEdgeCheck. The runner also reported the existing PowerPlanCheck known red.
- The gate-box pick ran 153 harnesses including its runner-added checks. It recorded 140 passed and 13 existing known-only results, with no new red. The earlier laptop SankeyCheck and DrawnEdgeCheck results also occurred on unchanged SCT1 and PW8 and passed on the final box. No existing check was weakened. The new assertions use the existing harnesses and add no played months to the pick.
- The paired map pictures use the same fixtures, views and native raster on `f60888074` and the fixed code. There are 28 PNGs in `C:/Users/Jerus/Documents/Civic Ledger/trailer-pictures/MVF1`, seven before-and-after pairs at each of 1536 × 864 and 1920 × 1080. The pairs cover the turnout, reload allocation, station, shore, wall, packed rim and frontage. The street watch change has identical pixels.

## For the manual

The rim packs homes whose district plan has no box for them. A home can instead take spare owned ground on an eligible street frontage. A mine and its rail can share a plot and remain visible. A shore depot can be drawn through its hub from opening, and the January inspection can extend an existing station when the straight approach fits.
