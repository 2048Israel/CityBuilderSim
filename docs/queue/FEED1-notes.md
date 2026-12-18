# FEED1 — the horse feed a tractor farm still loses (Step 0 finding)

## Finding: already fixed on main by R1g (`47ae0d63f`, 0.9.206)

Step 0 on `origin/main` (`15c8d0293`, `0.9.359`) finds that the `FEED1` / `R6e-CAPTIVE` crop-loss bug **no longer happens on main**. Per the brief ("If it no longer happens on main, say so with the evidence and stop: that is the finding"), no model, save, or harness code was changed.

### Timeline

1. **R6e (`0.9.186`, 2026-11-22)** hit retained `Output.captive = 5.444138974213473` after tractor forms replaced horses on a Mixed Farm, causing `Sector.produceStock` to cut gross `13.041919296276786` to `7.597780322063313` fresh (`docs/queue/R6e-notes.md:135-143`). R6e guarded `LicenceFees.creditedOutputRate` and queued `R6e-CAPTIVE`.
2. **R1g (`47ae0d63f`, merged in `0.9.206`, 2026-11-24 — two days later)** hit the exact same bug independently (`ReloadCheck` drift of `4.128t` at Danzik m363 from `4.398t` stale horse feed; `docs/queue/R1g-notes.md:690-712`). R1g fixed it at the cause by adding `} else o.captive = 0;` in both `Sector.produceFlow` (`Sector.java:3827`) and `Sector.produceStock` (`Sector.java:4415`), and added regression section 9 (`lastHorse`) in `Village1900Check.java:889-913`.
3. `R6e-CAPTIVE` was never removed from `QUEUE.md` when R1g shipped; it was parked in `docs/queue/parked-2026-12-11.md` and promoted back as `FEED1` on 2026-12-18 (`15c8d0293`).

---

## Code audit on main (`15c8d0293`, 0.9.359)

- **Month order prevents stale `Output.captive` on the switch month:** In `Game.nextMonth`, `SimulationEngine.simulateMonth` runs `workTheFittings` (`L68`), `advanceConstruction` (`L79`), `fitWhatFinished` (`L84`), and `equipmentForms.apply()` (`L101`, which calls `Agriculture.setHorseShare(0)` at `EquipmentForms.java:156`, flipping `Agriculture.captive(Good.CROPS)` to `false`) **before** `Game.finalUpdateEconomy` (`Game.java:16566`) -> `Markets.clearMonth` (`Markets.java:229-235`) -> `Sector.produceStock(Good.CROPS, ...)`.
- **`produceStock` always clears `o.captive`:** `Sector.produceStock` (`Sector.java:4406-4445`) has no early return before `L4412` other than `if (!g.stockable()) return;`. `Good.CROPS` is unconditionally in `Agriculture.goodsMade()` (`Agriculture.java:90`) and is stockable+traded (`Good.java:168`), so `L4415` (`else o.captive = 0;`) runs unconditionally before `L4426` subtracts `o.captive` — even when `order <= 0` or `buildings == 0`. `Sector.produceFlow` (`Sector.java:3807-3828`) does the same for flow goods.
- **No other horse-feed deduction in `Agriculture.java`:** Full audit of `sectors/Agriculture.java` confirmed `getSelfSufficiency`, `horseFeed`, `formInput`, `getCostPerUnit`, and `captive` all gate on `horseShare > 0`. SCH1 (`0.9.356`) changed mechanised refit/opening-order economics and pricing (`FleetPlan`, `OpeningOrderCheck`, `OrderSettlementCases`), not `Output.captive` clearing.
- **No mid-month UI transition:** `EquipmentForms.apply()` is called only from `policyHearsTheMonth` (`Game.java:1515`), `unfitTheFounding` (`Game.java:1594`), `SimulationEngine.simulateMonth` (`L101`), and `readTheSave` (`Game.java:25684`). Demolishing a horse farm only flags `closing = true` (`Game.java:12010, 12030`) and retires at next month's `closeDemolished` (`Game.java:16308`) before `SimEngine:101` and `produceStock`.
- **Save/load in live play:** `UserInterface.java:4217` calls `Game.loadGameSave` (`Game.java:1070-1114`), which runs `buildWorld()` (fresh empty `outputs` map) and then `readTheSave` -> `equipmentForms.apply()` (`Game.java:25684`). `Output` rows are not serialized (`SectorState.java`, `Sector.toState:4877-4939`).

---

## Step 0 empirical reproduction on main (`15c8d0293`, 0.9.359)

Measured with a read-only scratch probe (`target/feed1-step0.txt`, temp save folders via `TempDirs.create` removed after run; `git status` clean) on `15c8d0293`:

### Case A — R6e's exact fixtures (`ModernEngineeringCheck`)

1. **`mixedFleetLicenceCapture` setup (1900 town -> tractor forms -> `produceStock(CROPS)`):**
   - **E21** (month 1158 / 1996-06) & **PE17** (month 222 / 1918-06): after `equipmentForms.apply()`, `horseShare = 0.0`, `captive(CROPS) = false`, pre-`produceStock` `o.captive = 6.601222`; after `produceStock(CROPS)`, **`o.captive = 0.000000`**, `gross = 15.813814` (`madeAtRate = 130.406667 * flowRunShare = 0.121265`), **`fresh = 15.813814`** (`produced = 15.813814`, `exportBound = 0.0`, `gross - fresh = 0.000000000`).
   - **PE18** (month 222 / 1918-06): `o.captive` `6.601222 -> 0.000000`, `gross = fresh = 10.400424` (`gross - fresh = 0.000000000`).
2. **`licenceCapture` setup (month 1158 / 1996-06, single isolated farm):**
   - **Mixed Farm**: `o.captive = 0.000000`, `gross = fresh = 23.336335` (`gross - fresh = 0.000000000`).
   - **Grain Farm**: `o.captive = 0.000000`, `gross = fresh = 169.103879` (`gross - fresh = 0.000000000`).

### Case B — Live city natural `nextMonth()` switch under SCH1 (`0.9.356`)

1900 city with 1 Mixed Farm + 1 Grain Farm starting unfitted (`horseShare = 1.0`) and refitting to tractors naturally through `nextMonth()`:

| Month | Date | Unfitted tractors | `horseShare` | `captive(CROPS)` | `o.captive` | Gross crops | Fresh (`produced + exportBound`) | `cropsStock` | `mktSupplyFlow` |
|---|---|---:|---:|---|---:|---:|---:|---:|---:|
| m209 | 1917-05 | 2 | 1.000000 | `true` | 2.386674 | 10.848519 | 8.461845 | 8.461845 | 8.433639 |
| m211 | 1917-07 | 2 | 1.000000 | `true` | 8.900749 | 40.457949 | 31.557200 | 31.557200 | 31.452009 |
| m212 (`m-1`) | 1917-08 | 1 | 0.200000 | `true` | 1.711014 | 38.886686 | 37.175672 | 37.175672 | 34.965086 |
| **m213 (`m`)** | **1917-09** | **0** | **0.000000** | **`false`** | **0.000000** | **48.182306** | **48.182306** | **48.182306** | **45.385553** |
| m214 (`m+1`) | 1917-10 | 0 | 0.000000 | `false` | 0.000000 | 56.667099 | 56.667099 | 56.667099 | 53.550848 |

At switch month `m213` (1917-09), `o.captive` drops straight to `0.000000` and `fresh == gross == 48.182306` (`0.0` feed lost).

### Case C — Save/load via `loadGameSave`

- **Saved at `m212` (`horseShare = 0.2`, `o.captive = 1.711014`), loaded via `loadGameSave`, advanced through `m213` and `m214`:**
  - `m213`: `horseShare = 0.0`, `captive(CROPS) = false`, `o.captive = 0.000000`, `gross = fresh = cropsStock = 48.182306`.
  - `m214`: `o.captive = 0.000000`, `gross = fresh = cropsStock = 56.667099345` — bit-identical to live Case B.
- **Saved at `m213` (post-switch), loaded via `loadGameSave`, advanced to `m214`:**
  - `m214`: `o.captive = 0.000000`, `gross = fresh = cropsStock = 56.667099345` — bit-identical to live Case B.

### Case D — Residual non-crop-loss observations (none affects players)

Three minor seams were noticed during the audit; none causes crop loss or a player-visible defect, so none was changed or queued (`docs/contract.md` 1, "No batch adds rows"):

1. **`ModernEngineeringCheck.java:110, 358, 438-442`:** Stale pre-R1g comments still describe retained `5.44` horse feed, and `L441-442` checks `crops + o.captive == gross` (passes with `o.captive == 0`).
2. **Initialized direct `Game.loadGame(slot)` (`Sector.restore:4941-5011`):** Calling `loadGame(slot)` directly on an already-initialized `Game` skips `buildWorld()` and `Sector.restore()` does not call `outputs.clear()`. In Case D (loading the `m213` post-switch save directly over a live `m212` `Game`), `o.captive` remained `1.711014` (`o.produced = 37.175672`) immediately after `loadGame`, then cleared to `0.0` at `m214` (`gross = fresh = 56.667099345`, matching live). Only harnesses call initialized `loadGame(int)`; live UI (`UserInterface.java:4217`) calls `loadGameSave` (which runs `buildWorld()`), and `PagePictures.java:509` uses a cold `new Game(files)` (which redirects to `loadGameSave`).
3. **`IndustryView.java:494, 497, 508`:** Reads `o.captive` without guarding on `sector.captive(g)` (unlike `IndustryView:478-479` and `SectorView:627, 718`). `Agriculture` is not in `IndustryView.INDUSTRIES` (it uses `SectorView`, which guards it), and `ProcessingSector` clears `o.captive` at month end in `produceFlow`/`produceStock`.

---

## Checks run

1. **Named farm/captive harnesses on main (`15c8d0293`, gatebox, 53s, exit `3` — known red only, 0 new reds):**
   `./batch-check.sh Village1900Check ModernEngineeringCheck OpeningOrderCheck` (`target/feed1-checks.txt`)
   - `ModernEngineeringCheck`: PASS (`207/207`, 10.2s)
   - `OpeningOrderCheck`: PASS (`79/79`, 4.3s)
   - `Village1900Check`: `87 OK / 1 known-red FAIL` (sec 2 rent `0.413 vs 0.421`, 22.7s; sec 9 `the last horse` `3/3 OK`)
   - `Stale`: `0` firm findings (`295` soft); `tree`: `0` changed.
2. **`./batch-check.sh --fast` on `batch/FEED1` (`target/feed1-fast.txt`):** exit `0` (`compile OK 10s`, `maps regenerated`, `stale 0 firm findings, 295 soft`, `tree 2 changed`: `docs/queue/FEED1-notes.md` and `docs/queue/FEED1-ship.md`, `0` generated docs changed).
3. **Trace / 80-run ensemble / yardsticks:** **Unchanged** — docs-only finding, zero model files touched; no ensemble or dry run owed.

---

## Calls taken

- ★ **Stopped at Step 0 (docs-only finding, untagged provisional ship file):** Because R1g (`47ae0d63f`, 0.9.206) already fixed `Output.captive` clearing in `produceFlow` and `produceStock` with `Village1900Check.lastHorse`, and Cases A–C confirmed zero crop loss in R6e's fixture, live SCH1 `nextMonth()` switches, and `loadGameSave`, we stopped at Step 0 as the brief directed rather than making unrequested edits to `ModernEngineeringCheck`, `Sector.restore`, or `IndustryView`, or spending suite budget on a duplicate harness.

---

## For the manual

Nothing for the manual: this batch makes no gameplay or model changes (`R1g`, `0.9.206`, already fixed tractor farms retaining horse feed).

---

## Gemini 4 Neon session log (for Jerus's decision)

Session started `2026-12-18 16:35:18 -04:00` (model: Gemini 4 Neon, XHigh).

| Elapsed (h) | Time (-04:00) | Step |
|---:|---|---|
| 0.00 h | 16:35 | Started; read `docs/contract.md`, `CLAUDE.md`, `gemini-notes.md`, `QUEUE.md` row, `R6e-notes.md` `captive` hits |
| 0.10 h | 16:41 | Subagent 1 returned: located all `Output.captive` / `captive(Good)` sites and discovered R1g (`47ae0d63f`, 0.9.206) already added `else o.captive = 0;` |
| 0.18 h | 16:46 | Subagent 2 returned: verified R1g commit, exact month order (`SimEngine:101 -> Markets:232 -> produceStock`), no early returns before `L4412`, and residual seams |
| 0.25 h | 16:50 | Subagent 3 returned: verified `R1g-notes.md:690-712`, all `equipmentForms.apply` and `loadGame` callers, demolition path, `SectorView` vs `IndustryView`, memory/gatebox status |
| 0.50 h | 17:05 | Subagent 4 returned: audited `Agriculture.java`, ran `Village1900Check` / `ModernEngineeringCheck` / `OpeningOrderCheck` on gatebox (0 new reds), and ran Step 0 empirical probe (Cases A1, A2, B, C, D) on `15c8d0293` |
| 0.57 h | 17:09 | Wrote `docs/queue/FEED1-notes.md` and provisional `docs/queue/FEED1-ship.md`, ran `--fast` / `pick.sh` / `known-reds.sh`, pushed and mailed orchestrator |

- **Subagents run:** `4` (all native `invoke_subagent`, `TypeName: self`, `Model: inherit`, run sequentially one at a time, each returning <= 15 lines):
  1. `Captive Mechanism Investigator` — mapped `Output.captive` reads/writes, `captive(Good)` callers, `EquipmentForms.apply`, save/load, `LicenceFees`, and farm harnesses.
  2. `R1g and Seam Verifier` — inspected `47ae0d63f`, `SimulationEngine` month order, `produceStock`/`produceFlow` early returns, `ModernEngineeringCheck`, and `Village1900Check.lastHorse`.
  3. `Mid-Month and R1g Seam Checker` — inspected `docs/queue/R1g-notes.md:690-712`, `Game:1515/1594`, `Markets.clearMonth`, `Game.loadGame` callers, demolition, `SectorView` vs `IndustryView`, and box/memory status.
  4. `Step 0 Reproduction Runner` — audited `Agriculture.java`, ran named farm checks via `./batch-check.sh` on gatebox, and ran the scratch Step 0 empirical probe (Cases A–D).
- **Deepest context (main builder):** `transcript.jsonl` reached ~71.5 KB (~18k–25k tokens) through Step 0 completion and ~103.8 KB (~26k tokens) after `--fast` and writing notes/ship file (zero compactions; all heavy code searches, git inspection, and probe runs delegated to sequential subagents reporting in <= 15 lines).
