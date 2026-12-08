# UXE3 — The console's laid-out debt cells

Base: `5cd5e72ee`, 0.9.305. Interface only; no model, save, type-scale or timing-budget change.

## Finding and decisions

The brief's evidence is fourteen identical 2 px wing overruns with two extra 1,000-face term lines. The unchanged DrawnEdgeCheck guard uses 0.5 px, and is retained.

★ Keep a separate caused debt fixture after the existing wing fixtures: add two live 1,000-face, 120-month, 5% term lines, assert their faces, check both quick-build positions at all four wing windows in both city scales, and retire only those lines after the assertions. Existing fixtures and bounds rules stay intact. The picture fixture runs the same fresh/millions and two chart/toast progressions, then adds those lines; it does not use any real save folder or slot.

The initial fast check passed: compile 73 s, maps regenerated, Stale 0 firm / 257 soft. Captured launcher PID 5096; committed memory 42.25%. A scratch picture driver's first attempt stalled because it nested a settling FrameBench read inside another read; only its captured process tree (launcher 32452, JVM 20064) was ended. The corrected driver reads wing boxes before entering its cell-measurement read.

The read-only `UXE3-diag` helper reported the cause in 13 lines after inspecting JavaFX 21 VBox, Region and HBox sizing. Raw block widths `[60.5340004,45,42.1704979,45,49.0500031]` plus padding `[8,18,18,18,18]` total **321.7545014**, below the raw **322** room. VBox snaps each child preferred width up to a device pixel and rounds each inset separately. With minimum set to USE_PREF_SIZE, its cells at 1x are `[69,63,61,63,68]`, totaling **324**; HBox cannot shrink them. The last **YOUR RATE / 3.00% / rated AAA** Column therefore starts at x=688 and ends at 756. At 125%, the later left inset is 9 padding + 1 border = 10, rounded to 10.4; a 45 px content width ceils to 45.6. This accounts for the measured 4 px native excess. The earlier retained logs do not state their city month or figure words; the new caused fixture supplies both.

★ Budget snapped content plus separately snapped left/right insets, using the shell's device scale (the figure row has the same scale). Snap the rating chip's own 6+6 insets before comparing its width, and subtract the heading's snapped inset from room. Preserve the first-figure exception, selected order, overflow break, type sizes and all bounds tolerances. No shared Pieces or Kept method changes. The shared BottomConsole pack changes, so a stranger's review is owed.

The new DrawnEdgeCheck was red on the unchanged main console on the gate box: **two failed assertions**, exactly `[688,798,68x34]` past `[402,784,352x72]` and the 1536x960 equivalent. All other assertions passed; the suite took 349 s, transfer/build wrapper 441 s. The first wrapper also found the copied native log had CRLF; that evidence file was converted to LF immediately. Reservation UXE3 was released after this run. [Red suite](../studies/uxe3/checks/red-main-suite.txt), [full harness](../studies/uxe3/checks/red-main-drawn.txt).

## Checks and evidence

Main reproduction: young town **month 41 (May 1903), 695.2346926244321 people, 2,000 face**. Native Windows at 125% gives left wing `[402,784,352×72]`, last YOUR RATE cell `[690,798,68×34]`: **4 px past x=754**, and the same at 1536×960. Its five cell preferred minima are **68.8, 64, 60.8, 64, 68** (sum 325.6), after a snapped 30.4 px heading ease. The millions city is **month 43, 3,394,489.2491357774 people, 1,746,686.5487325673 total face**, and already chooses four figures, no wing faults. All four original pictures are retained beside [the full measurement log](../studies/uxe3/checks/before-pictures.txt).

Native Windows before/after pictures use the retained drivers under `docs/studies/uxe3/drivers`, main's same model and ui.PagePictures.shoot, at 1536×864 and 1536×960 in the young and millions cities.

## For the manual

No new control or gameplay rule. The console continues to show as many selected figures as fit in order, preserving the first figure and existing overflow behavior.
## Pictures

The native after run uses the same main model `5cd5e72ee` and frozen production source `a13d9a4b0`. Its four FAULTS reads are empty, and both CITY records match before byte for byte. At the young-town width the existing ordered break now admits four figures rather than five and HBox gives them the remaining room; the millions city already admitted four. [Before](../studies/uxe3/pictures/before-young-1536x864.png) / [after](../studies/uxe3/pictures/after-young-1536x864.png) show the same type scale. All eight originals have the named 1536x864/960 dimensions. [Manifest](../studies/uxe3/picture-manifest.csv) records source and trailer SHA-256; all four after copies under `C:/Users/Jerus/Documents/Civic Ledger/trailer-pictures/UXE3` match. The after measurements are [retained](../studies/uxe3/checks/after-pictures.txt).

The after driver's first launch overlapped Maven deleting/rebuilding the changed console classes and failed before starting JavaFX. It was rerun only after local compile finished (launcher 29080, JVM 13560, 46.85% committed); that full run completed. No source change resulted.

A stale queued follow-up resumed the finished diagnosis helper while the separate trace helper was preparing in that worktree. The duplicate was stopped through its own MemWatch supervisor at 19:21:29; its launcher 22864 had already ended during preparation, and neither helper completed a trace. The trace helper stopped its own launcher 33228 during classpath preparation when the UI check fell back to the laptop. One trace helper now owns that clean worktree and waits for the local UI checks to finish, so no two of this batch's heavy local harnesses run together.
The first mended DrawnEdgeCheck completed **all OK**, exit **0**, 377 s in its suite, zero firm Stale findings. The box started it, then PW8m's ensemble preempted it; the versioned runner completed it locally at 46% committed, one harness at a time. The reservation was released immediately on preemption and again harmlessly by the wrapper on exit. Its former two debt-bearing assertions are green. The following UiSteadyCheck also uses the runner's local fallback (43% committed). Its long quiet page walk was checked by the helper from source: 210 pages with at least 441 s of fixed layout waits, assertions buffered until the entire walk ends; no hang or budget change was inferred from silence.
UiSteadyCheck completed **all OK**, exit **0**, **548 s**, including ConsoleBench; Stale remains 0 firm / 257 soft. The runner released its reservation, then KeptCheck started on the box when it became free. The automatic pick is `DrawnEdgeCheck TimingCheck`; it is not ALL. A final `--pick` is scheduled after KeptCheck, with a reservation released between each call. No dry run is owed for this pick; the shared pack still requires stranger review.