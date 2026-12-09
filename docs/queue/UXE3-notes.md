# UXE3 — The console's laid-out debt cells

Base: `5cd5e72ee`, 0.9.305. First reviewed production source: `a13d9a4b0c64479d67d7be5a0c0d4cf415c78057`. Interface only; no model, save, type-scale or timing-budget change.

## Finding and cause

The brief records fourteen repeated 2 px wing overruns in UXE2's debt-bearing city. The separate UXE3 fixture reproduces the same geometry on the unchanged current-main console, with **two failing assertions**: young city, map, quick build right, at 1536×864 and 1536×960. The first left wing is `[402,784,352×72]`; the last clickable Column is `[688,798,68×34]`, ending at 756 beyond the wing's 754. The existing 0.5 px bounds guard is unchanged. [Main reproduction](../studies/uxe3/checks/red-main-drawn.txt), [suite](../studies/uxe3/checks/red-main-suite.txt).

The measured city is **month 41, May 1903**, population **695.2346926244321**, with two extra **1,000-face**, 120-month, 5% term lines begun at month 29. Its debt readings are DEBT/GDP 215.2% (of annual GDP), OWED $2.0M (at face), RATED AAA (city credit), NEXT DUE $1.0M (May 1912), and YOUR RATE 3.00% (rated AAA).

The diagnosis helper inspected JavaFX 21 VBox, Region and HBox sizing and reported in 13 lines. The raw content widths are `[60.5340004,45,42.1704979,45,49.0500031]`. With raw padding `[8,18,18,18,18]`, their total **321.7545014** fits the old **322** allowance (wing 352 minus heading ease 30). But VBox snaps the child's preferred width up and rounds each inset separately. Its minimum is USE_PREF_SIZE, so HBox cannot shrink the resulting `[69,63,61,63,68]` cells, totaling **324**. The last YOUR RATE cell therefore starts at 432+69+63+61+63 = 688 and ends at 756.

Native Windows at 125% exposes the same cause with **4 px** excess: the later left inset, 9 padding plus 1 border, rounds from 10 to 10.4, and 45 px content ceils to 45.6. The measured minima are `[68.8,64,60.8,64,68]`, totaling **325.6**, against **321.6** after the heading's snapped 30.4. The last cell is `[690,798,68×34]`. The millions city is **month 43, July 1903**, population **3,394,489.2491357774**, total face **1,746,686.5487325673**; it already selects four figures and has no before fault. The retained [before measurements](../studies/uxe3/checks/before-pictures.txt) include both cities, readings, padding and cell minima.


The final read-only [sizing audit](../studies/uxe3/trace/sizing-audit/audit.md) confirms JavaFX 21 Control passes separately snapped insets to LabeledSkinBase, which adds them once to raw text width. At 125%, the chip's 6+6 becomes 6.4+6.4 as budgeted. Native AAA pref is **34.39999847412109**; the **city credit** note is **42.17049789428711** and dominates. Its outer minimum is therefore **42.4+10.4+8 = 60.8**, matching both retained native sets, with no extra 0.8 px budget. The source receipts and extracted native evidence are committed with the audit; the full cached source/driver set remains under `target/uxe3/trace-pair/sizing-audit`. No JVM, source change or trace rerun was needed for this audit. The helper's turn ended successfully and all owned jobs finished before handoff.

## Changes and calls

★ Budget the content width and the left/right insets as JavaFX lays them out, using the shell's device scale shared by the figure row. Snap the rating chip's own 6+6 insets before comparing its width; snap the final content minimum up; subtract the heading's snapped inset from the room. This accounts for the measured cause instead of adding a spare-pixel allowance. The existing first-figure exception, selected order, overflow break and type scale stay intact. No shared Pieces or Kept method changes.

★ Keep a separate caused debt fixture after the original wing fixtures. It adds two live 1,000-face term lines, verifies their faces, and exercises both quick-build positions at all four wing windows in both city scales. It retires only its own lines after the assertions. No existing fixture premise, bounds guard, conservation or save check is weakened.

★ Keep the main and branch trace runs on the same host, JDK and data, comparing raw closed CSVs without normalization. If main falls back locally, the branch stays local through the named runner and its existing admission guard. This avoids treating platform line endings as a model change.

The shared BottomConsole pack changes, so a stranger's review is owed. The pick's money/save/threading review line is only a floor; the UI-wide packing rule is the reason for review. No check is restated, no model/save code changes, and no manual edit or new queue row belongs to this batch.

## Checks

| Run | Result |
| --- | --- |
| Initial main `--fast` | Compile 73 s; Stale 0 firm / 257 soft. |
| Caused DrawnEdgeCheck on unchanged main | Exactly the two debt-wing failures above; all other assertions passed. Suite 349 s, wrapper 441 s, on the box. |
| Mended `--fast` | Compile 82 s; Stale 0 firm / 257 soft. |
| Mended DrawnEdgeCheck | All OK, exit 0, suite 377 s; the two former failures are green. |
| UiSteadyCheck, including ConsoleBench | All OK, exit 0, 548 s. |
| KeptCheck | Only two inherited KPB1 failures, exit 3; suite 660.4 s, wrapper 678 s, on the box. |
| Final `--pick` | Exit 0, 3 runs passed / 0 failed, 397 s; DrawnEdgeCheck 380.9 s, TimingCheck 13.2 s. Matching KeptTimingCheck explicitly SKIPPED soft timing under existing policy. No hard timing claim or raised budget. |

After the fix, the UI-check wrappers report Stale **0 firm / 257 soft**. The pick is **DrawnEdgeCheck TimingCheck**, not ALL, so no dry run is owed. [Fast](../studies/uxe3/checks/mended-fast.txt), [Drawn](../studies/uxe3/checks/green-drawn-check.txt), [steady](../studies/uxe3/checks/ui-steady-check.txt), [kept](../studies/uxe3/checks/kept-check.txt), [pick](../studies/uxe3/checks/picked-check.txt); corresponding suite summaries are in the same directory.

The helper matched both KeptCheck assertions uniquely to main's existing KPB1 rows: the bank's room for eight panel-entry sales, and PAPER's six refused sales. MA3's played bank is below its floor and its recapitalisation is insufficient. This batch changes no bank, finance fixture or kept page. The [exact two inherited rows](../studies/uxe3/checks/kept-known-reds.txt) are carried into the ship file unchanged.

Versioned runners used the box when free, releasing UXE3's reservation between calls. PW8m preempted the first green Drawn run and PW8t preempted the final pick; the runner completed them locally, one harness at a time, admitted at 46% and 52.08% committed memory. UiSteady used the same fallback at 43%. Its quiet 210-page walk was diagnosed by the helper from source: at least 441 s of fixed layout waits and buffered assertions, not a hang. No extra run or timing-budget change was used to address that silence. Parent jobs completed before the trace pair; TRACE GO was sent at 19:58:11.

## Default playtest trace

Both full named LongPlaytest runs passed, **exit 0 / 0**. Default seed 0, target 2400 months, finished at **month 2405 in both runs** (playtest reports 1639 s on main and 1836 s on the branch). A is `5cd5e72ee6053c2f577425dfb34d27708dadc9dc`; B is `a13d9a4b0c64479d67d7be5a0c0d4cf415c78057`. Commits through the first review after B contain records only. The P1 delta below changes UI allocation and harness coverage; simulation code and model resources remain identical to this trace-tested source.

**All eight raw CSVs are byte-identical**: bank, bonds, borrow, build, house, labour, month and pop. Every first-difference offset is -1, and both lengths and SHA-256 match. [Comparison table](../studies/uxe3/trace/comparison.md), [machine-readable proof](../studies/uxe3/trace/comparison.json), [comparison program](../studies/uxe3/trace/compare.py). No 80-city ensemble is owed.

A used `./batch-check.sh LongPlaytest`; the versioned runner rejected the custom trace option for box transfer and fell back locally. B used `./batch-check.sh --here LongPlaytest`, retaining the runner's explicit admission guard. Both ran on **JERUSALEM, Windows, JDK 21.0.4**, with the same Java executable SHA-256 and the same named Earth/world data paths. Their [launch commands](../studies/uxe3/trace/main/source-before.txt) and [branch command](../studies/uxe3/trace/branch/source-before.txt), PID/memory receipts, wrapper logs and clean-source receipts are retained. The [data manifest](../studies/uxe3/trace/data-files.json) records the two canonical data hashes and last-write times, both preceding the pair.

The complete unnormalized CSVs and original run logs remain in `target/uxe3/trace-pair/main` and `target/uxe3/trace-pair/branch` in this worktree. Copies were verified against the helper's closed originals under `C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/.claude/worktrees/uxe3-diag/target/trace-pair/{main,branch}`; the comparison JSON records those original paths. Both named wrappers passed Stale with 0 firm findings and clean tracked source. Both process-completion receipts are empty: no owned job remained.

## Pictures

The retained [drivers](../studies/uxe3/drivers/) use a fresh scratch city, the check's same young/millions progression and two chart/toast progressions, then the two live term lines. They call `ui.PagePictures.shoot` against the real application window. Both sets use main's same model `5cd5e72ee`; the after set uses frozen production source `a13d9a4b0`. No real save slot or saves folder is touched.

| City and window | Before | After |
| --- | --- | --- |
| Young, 1536×864 | [Before](../studies/uxe3/pictures/before-young-1536x864.png) | [After](../studies/uxe3/pictures/after-young-1536x864.png) |
| Young, 1536×960 | [Before](../studies/uxe3/pictures/before-young-1536x960.png) | [After](../studies/uxe3/pictures/after-young-1536x960.png) |
| Millions, 1536×864 | [Before](../studies/uxe3/pictures/before-millions-1536x864.png) | [After](../studies/uxe3/pictures/after-millions-1536x864.png) |
| Millions, 1536×960 | [Before](../studies/uxe3/pictures/before-millions-1536x960.png) | [After](../studies/uxe3/pictures/after-millions-1536x960.png) |

All four after FAULTS reads are empty, and the two CITY records match before byte for byte. The young wing now admits four figures by its existing ordered break and gives them the remaining room; the millions wing already admitted four. All four after images were visually inspected. The [after measurements](../studies/uxe3/checks/after-pictures.txt) and [manifest](../studies/uxe3/picture-manifest.csv) retain dimensions and SHA-256. All four after images were copied to `C:/Users/Jerus/Documents/Civic Ledger/trailer-pictures/UXE3`, with matching source/trailer hashes.

## Run recovery and process ownership

Every local JVM start used a fresh committed-memory read below 85%, with its process IDs captured. Initial fast launcher 5096 was admitted at 42.25%; mended fast launcher 31600 at 41%; red-check launcher 9264 at 41.9%; green Drawn wrapper 27384 / MSYS 93552 at 46%. Only captured processes belonging to this batch were ended.

The first scratch picture driver nested a settling FrameBench read inside another read and stalled. Only its owned launcher 32452 / JVM 20064 tree was stopped; the corrected driver reads wing boxes before the cell-measurement read. The copied native red log initially had CRLF and was converted to LF immediately. Committed text-log copies use LF and have trailing blanks removed; the raw trace CSVs are untouched. The first after-picture launch overlapped Maven rebuilding the changed console classes and failed before JavaFX; after compile finished, launcher 29080 / JVM 13560 completed the full rerun at 46.85%. Neither recovery changed production source or a check's premise.

A stale follow-up resumed the finished diagnosis session while the separate trace helper was preparing in that worktree. Its own MemWatch supervisor stopped it at 19:21:29; launcher 22864 had already ended during preparation. The trace helper stopped its own preparation launcher 33228 and captured descendants when the UI check fell back locally. Those interrupted preparations completed no trace and are excluded from comparison. One trace helper subsequently owned that worktree, and no parent heavy JVM ran during the clean pair. The helper's final receipt records completed children and no remaining owned job.

## Review delta: fit thresholds

REV-UXE3 found P1 at `212541b9f`: cell minima were snapped but `available` was still raw. Its independent eight-file trace comparison passed, and it confirmed the guards, first-figure exception and fixture cleanup. The orchestrator requested the room from the HBox allocation and exact-fit/one-pixel-less coverage at 100% and 125%.

★ Add `EdgeBench.debtFitThresholds` beside the existing bench methods, changing none of their rules. It uses the same live debt-bearing young city, sets and restores the real Window render scales, measures all five actual cell minima and actual wing width, and probes an exact-fit allocation and one device pixel less. Width selection depends on the allocation, never on the resulting figure count. Existing edge guards and tolerances stay unchanged.

The new check on the reviewed production is **red at both scales**, exactly two failed assertions: exact fit must retain five including YOUR RATE. All fixture grid/room checks and both smaller-allocation checks passed. Local compile 207 s, box run wrapper 368 s, Stale 0 firm / 257 soft, batch exit 4. Launcher PID 25208 / MSYS 109473, admitted at 55.94%; reservation released and wrapper completed. [Wrapper](../studies/uxe3/checks/review-red-fit.txt), [suite](../studies/uxe3/checks/review-red-fit-suite.txt); full raw log retained under `target/uxe3/red-fit/DrawnEdgeCheck.log`.

★ Derive the two wings' allocations from the same JavaFX 21 HBox rule used by their min=0, pref=max=available columns. Snap their preferred widths, compare their total plus the snapped gap with the actual HBox width, remove whole pixels left first, then apply Region's max bound and final size snap. The shortfall is below 2.5 pixels for these two columns, so at most one pixel is removed from each. Direct sequential comparisons preserve HBox's remainder behavior without division near a pixel boundary. Merely snapping available would be wrong at available353.5, where the left gets353 and the right354. The helper compared 247,050 pure arithmetic boundary cases with the cached source loop, including a fractional-gap scale1.01, and found them equal; no JVM, check change or model mutation was involved.


The mended DrawnEdgeCheck is **green**, exit 0, including both exact-fit retention assertions, both one-device-pixel-less assertions and every original wing guard. Local compile91s; the box connection reset before its verdict, so the versioned runner stopped that remote run and completed locally at46% committed. Stale0 firm/257 soft; reservation released. Launcher5036 / MSYS110956. [Wrapper](../studies/uxe3/checks/review-green-fit.txt), [suite](../studies/uxe3/checks/review-green-fit-suite.txt). The production mend is `86db8582b` (the last commit only clarifies its positive-width comment). The subsequent checks were serialized, with a separate native-picture gap before the next local compile.


The post-mend `--fast` passed: compile84s, Stale0 firm/257 soft. [Wrapper](../studies/uxe3/checks/review-fast.txt). Refreshed all four after pictures from production `86db8582b` through the same native PagePictures driver, then visually inspected all four. Every PNG is byte-identical to the first after set and its refreshed trailer copy; [review manifest](../studies/uxe3/picture-review-manifest.csv), [new measurements](../studies/uxe3/checks/review-after-pictures.txt). The original requested 1536-wide appearance is preserved while exact-fit widths now keep the fifth figure.

The picture launch first rejected the GCLocker diagnostic option because its unlock flag was missing; no VM or picture started. After adding the standard unlock-before-retry flags, the complete run passed: supervisor23712, javac27356 admitted45.70%, JVM21012 admitted45.71%. Checks waited in a gap between fast and steady, and their next local compile began only after the picture JVM exited. No source or fixture change resulted from this launcher correction.


UiSteadyCheck including ConsoleBench passed on allocation mend `86db8582b`, exit0, box return535s, Stale0 firm/257 soft. [Wrapper](../studies/uxe3/checks/review-steady.txt), [suite](../studies/uxe3/checks/review-steady-suite.txt). KeptCheck subsequently returned only the two inherited KPB1 reds, exit3, box return684s, Stale0 firm/257 soft. The smaller-width probe now uses normal console resize/layout without explicitly drawing again; this tightens the one-pixel-less assertion. The next picked call was held while the helper verified that path with a small isolated native fixture and frozen parent classes.


The tightened normal-resize probe exposed a second part of the same boundary: at125%, room325.6 retained5, but room324.8 still retained5. A0.8px console-box change moved the shell by0.48px, so lay's existing >0.5 redraw guard left column pref/max stale. The correctly caused young-city component remained wrong after350ms of actual pulses. The native Window setter scan sampled25 requests and skipped that exact width; this is a demonstrated console-container layout defect, with no claim of a directly observed native-window overflow. [Helper diagnosis](../studies/uxe3/checks/review-resize-diagnosis.txt); full driver/log proof copied to `target/uxe3/normal-resize`. The helper's guarded javac/JVM pairs35768/37044 and36904/32376 completed at47.35/47.26% and45.39/45.28%; no owned jobs remained before final compilation.

★ Keep the existing raw-width redraw trigger and also repack whenever either predicted snapped wing allocation or the render scale changes. This responds to the one-device-pixel boundary while retaining the guard's existing behavior elsewhere. The stored values are UI layout state; no model, save, type size, edge tolerance or timing budget changes. The delivered narrow probe calls normal resize/layout without a manual redraw.

An initial scratch diagnostic omitted the standard unfolded debt-left setup and returned full0/min0. It was rejected as an uncaused fixture; the helper reran with full5/min324 and325.6. The delivered DrawnEdgeCheck always supplies the correct debt-left setup and asserts all five minima, so no assertion or premise was weakened.


## Validation before the second review

Final production source is `2722c226e`. The final `--fast` passed (compile86s, Stale0 firm/257 soft). The final pick is **BorrowScreenCheck DrawnEdgeCheck TimingCheck**, with matching KeptTimingCheck explicitly **SKIPPED soft timing** (no measured performance pass): **4 passed / 0 failed**, suite355s, exit0. The final UiSteadyCheck including ConsoleBench passed, exit0,518.0s (wrapper535s). The final KeptCheck returned only the same two inherited KPB1 rows, wrapper exit3 (raw harness exit2),665.6s (wrapper682s). Source remained frozen for these runs. Their wrappers and suites are retained under `docs/studies/uxe3/checks/final-*`. Reservations were released between runs; final supervisors completed.

The resize-only threshold is now covered at both scales: room324.0 at1x and325.6 at1.25x retains all5 including YOUR RATE; one device pixel less (323.0 and324.8) retains4 and removes only YOUR RATE. This adds coverage to the original unchanged drawn-edge guards. No timing budget or guard tolerance was raised. The simulation classes and model resources remain byte-identical to the earlier trace-tested source; the full eight-file trace proof, independently rehashed by REV-UXE3, remains retained. No80 ensemble or ALL dry run is owed.

The final picture audit found a capture-label issue: `after-millions` did not select PagePictures' map-settling path. The intermediate2722 millions PNGs differed only in a132x156 map patch; the source and localized change supported asynchronous district-picture replacement, with exact callback stamps unrecorded. The driver now uses `before-map-*` and `after-map-*`, selecting the4s/worker-idle/unchanged-frame path. Both sets were regenerated: before uses the exact5cd5e72ee BottomConsole class as a scratch classpath overlay, after uses2722c226e; all remaining production/model classes are the same main. **All8 regenerated PNGs exactly match the original retained manifest SHA-256**, and all4 trailer copies match. This controlled settled capture resolves the intermediate map difference without changing the product's map or model. [Settled manifest](../studies/uxe3/picture-settled-manifest.csv), [before measurements](../studies/uxe3/checks/settled-before-pictures.txt), [final after measurements](../studies/uxe3/checks/final-after-pictures.txt).

The settled pair completed normally: supervisor24340; main-overlay javac33056 at46.12%; before-driver javac34164 at46.12% and JVM37216 at46.12%; after-driver javac18260 at49.15% and JVM30168 at51.26%. No source, model or save slot was changed for the before overlay. All owned JVMs and supervisors ended before the review handoff; raw launch/capture receipts remain under `target/uxe3/settled-*`.


The closed [final summary](../studies/uxe3/checks/final-summary.txt) records the exact fit5/narrow4 values at both scales, all4 after FAULTS[], byte-equal CITY records, and exactly2 admitted KPB1 rows. Picked executed timings were DrawnEdgeCheck350.5s, BorrowScreenCheck215.8s and TimingCheck3.1s on the box; its resource guard held two starts for CPU admission. KeptTimingCheck's0.0s slot was explicitly skipped under the existing soft policy. No new red or raised budget was accepted. All helpers' turns and owned jobs completed before handoff.

## First-review handoff

The provisional ship file validates with `sh tools/known-reds.sh UXE3 docs/queue/UXE3-ship.md`; the fresh delta pick is BorrowScreenCheck, DrawnEdgeCheck and TimingCheck (not ALL). Main was fetched again at handoff and remains `5cd5e72ee`. The provisional marker stays for the required shared-pack review.

## Second review delta: integer device-pixel budgets

REV-UXE3 found a remaining exact-fit rejection at 150% on `0cb6577e6`: the five snapped complete minima total 485 device pixels, but iterative logical-width addition yields 323.33333333333337 against room 323.3333333333333. The allocation, FX-thread repack, first-figure rule, cleanup and original guards passed its delta review.

★ Extend the existing threshold bench to 150%, and compare its independently measured actual complete cell minima and actual room in integer device pixels. At 100%, retain box 1466. At 150%, box 1600 and the existing construction panel's 645.2 preferred width exercise the literal available 353.4 through the free-width constraint; share-limited multiplication skips that literal by one ULP. The bench restores the panel's visibility/width as well as the Window scale and console box. No figure-count-dependent fixture selection or tolerance is used.

The new check is **red on unchanged production `0cb6577e6`**: exactly one failed assertion, 150% exact fit keeps all five including YOUR RATE. The literal 353.4 premise, 485-pixel minima/room and 484-pixel narrow room all pass; 100% and 125% stay green. [Red wrapper](../studies/uxe3/checks/review-150-red.txt), [suite](../studies/uxe3/checks/review-150-red-suite.txt). Raw log remains at `target/uxe3/red-150-exact/DrawnEdgeCheck.log`. Wrapper 35384 / MSYS 129822, admitted 47.66%, local compile 85s, box compile 12s, box return 369s; exit 4, Stale 0 firm/257 soft, reservation released. The first calibration run used a share-limited box and reported 353.40000000000003; it also exposed the same 485-pixel rejection, but its raw-literal premise failed and that calibration was replaced before the production mend. No assertion was relaxed.

★ Convert the complete cell minimum (snapped block plus separately snapped outer insets) and room once at the shell's render scale, using JavaFX 21 ScaledMath.ceil's integer numerator: `ceil(scaled - ulp(scaled))`. Accumulate and compare those whole device-pixel integers. The ULP subtraction is JavaFX's own ceiling rule, not a new fit epsilon or guard tolerance; plain ceil would charge 102 pixels for the last cell's 101.00000000000001 scaled width instead of JavaFX's 101. The first-figure exception and selected-order break remain unchanged. Production mend: `a3626f13e`.

The delegated [sizing audit](../studies/uxe3/checks/review-150-sizing-audit.txt) follows the cached JavaFX 21 ScaledMath and Region child-minimum code. Its 150% cell costs are 103+95+91+95+101=485; 100% costs 324 and 125% costs 407. It compared 90,000 finite-grid arithmetic cases with public snap-plus-round and found no difference. No JVM was started for that audit. The independent [red-log audit](../studies/uxe3/checks/review-150-red-audit.txt) confirms exactly one failed assertion and all three numeric premises; the helper ended with no owned jobs.

## Validation of the integer-budget mend

Current production source is `a3626f13e`. The [scope receipt](../studies/uxe3/checks/review-150-source-scope.txt) compares it with the trace-tested branch source: only BottomConsole and its DrawnEdgeCheck/EdgeBench coverage changed under src/main/data. Simulation, model resources and save code remain identical, so the retained eight raw CSV pairs still establish the required unchanged playtest trace; no 80-city ensemble is owed.

The final [fast wrapper](../studies/uxe3/checks/review-150-fast.txt) passed, compile 86s and Stale 0 firm / 257 soft. Launcher PID 21432 / MSYS 132061 was admitted at 45.52% committed memory. The [picked wrapper](../studies/uxe3/checks/review-150-pick.txt) and [suite](../studies/uxe3/checks/review-150-pick-suite.txt) passed, exit 0: BorrowScreenCheck 215.5s, DrawnEdgeCheck 350.3s and TimingCheck 3.3s. The suite reports 4 passed slots / 0 failed in 350s; KeptTimingCheck's 0.0s slot is not a measured timing pass. Pick launcher PID 31208 / MSYS 132365 was admitted at 47.50%; local compile 4s, box compile 11s, box return 368s. Resource admission held two starts for CPU. Reservations released and both wrappers ended.

| Render scale | Complete minima / exact room, device pixels | Exact-fit figures | Narrow room, device pixels | Narrow figures |
| --- | --- | --- | --- | --- |
| 100% | 324 / 324 | 5, including YOUR RATE | 323 | 4, without YOUR RATE |
| 125% | 407 / 407 | 5, including YOUR RATE | 406 | 4, without YOUR RATE |
| 150% | 485 / 485 | 5, including YOUR RATE | 484 | 4, without YOUR RATE |

The [closed-log audit](../studies/uxe3/checks/review-150-green-audit.txt) confirms every threshold assertion and every original DrawnEdgeCheck guard is green. At 150%, available is literal 353.4 and the raw logical minimum still prints 323.33333333333337 against room 323.3333333333333; integer budgeting retains the fifth figure as JavaFX does. No epsilon, edge tolerance, first-figure policy, type scale or KeptTiming budget changed. UiSteadyCheck and KeptCheck were rerun on this same frozen source because the pack is shared.

The fresh [UiSteadyCheck wrapper](../studies/uxe3/checks/review-150-steady.txt) and [suite](../studies/uxe3/checks/review-150-steady-suite.txt) passed: 518.2s, exit 0, box return 535s. The closed [stability audit](../studies/uxe3/checks/review-150-stability-audit.txt) found 181 embedded ConsoleBench OK verdicts and zero failures. All 210 pages retain movement/rebuild/growth/place invariants, all nine scroll fixtures pass and Prism faults are 0. The scratch console city leaves the page-walk city's month 19, cash and debt intact. Launcher PID 32360 / MSYS 133347 was admitted at 49.98%, local compile 3s and box compile 12s.

The fresh [KeptCheck wrapper](../studies/uxe3/checks/review-150-kept.txt) and [suite](../studies/uxe3/checks/review-150-kept-suite.txt) returned only the same two inherited KPB1 failures: raw harness exit 2 in 688.2s, wrapper exit 3, box return 705s. Launcher PID 37760 / MSYS 134616 was admitted at 50.49%, local compile 3s and box compile 11s. There is no new red. Its used-reds file and the retained two-row known-reds file are byte-identical, 890 bytes, SHA256 `E8193D45B88F23EF81BE3AABA13DCC4163778FBD84B097A0B7FEC7985DD597E7`; the ship carries those rows unchanged. Both wrappers report Stale 0 firm / 257 soft and released their reservations.

The current [timing log](../studies/uxe3/checks/review-150-kept-timing.txt) says exactly: `SKIPPED soft timing: KeptTimingCheck: every section is a clock's verdict`. This is not a measured performance pass. No timing budget was raised. The helper consumed its mail and ended successfully; all owned supervisors and JVMs ended before handoff.

## Second-review handoff

The production delta is integer packing arithmetic and threshold coverage only. No model or save source changed, no conservation/save check was weakened and no check's law was restated. A stranger's delta review remains owed because the shared BottomConsole pack changed. The provisional marker remains. Main was fetched again after the final harness and remains `5cd5e72ee`; the pick remains **BorrowScreenCheck DrawnEdgeCheck TimingCheck**, not ALL, so there is no dry run. The existing same-main settled picture set, trailer copies and independently rehashed eight-file trace comparison remain retained above.

## SHIP and ready go

REV-UXE3 answered **SHIP** on `35b51bd8a` for the integer device-pixel pack and 150% threshold case. The orchestrator relayed that verdict and gave the ready go on 2026-12-09 at 01:18:48 AST (mail `20261209-011848-623-orchestrator-341a`): record the verdict/go, remove the provisional marker, push and report ready. The gate runs on the box at once; no dry run.

The follow-up at 01:18:57 (mail `20261209-011857-702-orchestrator-91eb`) adds **KeptTimingCheck** to the gate scope, because allocation/grid changes repack every page's console and the earlier soft runs skipped the timing measurement. The requested gate pick is **BorrowScreenCheck DrawnEdgeCheck TimingCheck KeptTimingCheck**, with hard KeptTiming measurement on the quiet box. No source, fixture, budget or prior check result changes with this readiness handoff.

The read-only workflow audit found no ship-file pick override: the checked-in selector still returns the original three names, and `ship.sh` rejects explicit harness names for a real gate. Normal `batch-check.sh` suites force soft timing; `--timing` enables hard measurement but filters out the three other requested harnesses. The four-name hard scope is therefore handed explicitly to the gate operator in the ready mail. The supported separate hard command is `./batch-check.sh --timing --here KeptTimingCheck`, to be arranged on the quiet box as a required gate stage before publication. No publisher or check machinery is changed by this batch.

The PC restart at 01:32 and the later network disconnect interrupted only this readiness record. Recovery confirmed HEAD still 35b51bd8a, the ship still provisional and only this notes edit pending. No harness or gate was in flight; no test was restarted. The helper's final receipt confirms no owned jobs remain.

## For the manual

No new control or gameplay rule. The console continues to show as many selected figures as fit in order, preserving the first figure and existing overflow behavior. Debt-bearing cities now obey the same visible wing boundary at these window sizes.
