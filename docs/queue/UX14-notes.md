# UX14 — the bottom console's wings

## Findings and calls

Merged origin/main at 62a04e49b (0.9.249) before building. UX2, UX5, UX7 and UX15 are present. The 11-29 study is the mockup step; Jerus's picks in the current brief override its older cash and years-of-revenue figures.

Jerus changed quick build at 08:45 on December 2, through orchestrator mail `20261202-084739-494-orchestrator-042a`: **one click to build**, through the same `placeRun()` path as the card's Build 1. This overrides the earlier ghost requirement. Quick tiles order one immediately; packing chooses its map site. Global removal of the card's placement door and ghost belongs to subsequent UX18. The quick-tile tooltip now says build one.

★ Quick orders use `placeRun(Map.of(template, 1L), RunFrom(Overview, no categories, false), ui::redraw)`. Its funding/refusal and receipt paths remain shared with Build 1, while the successful order redraws the map. The new fixture selects an affordable, placeable real console tile and presses its actual handler and the selected card's actual Build 1 in two legitimate played towns. It compares positive cash expenditure to the cent, one queued city order, the entire construction queues, the map and absence of a ghost. No cash or queue is injected.

The source differs from the older account in two useful ways: UX15 already added `Game.getDebtToGdp()` and `NationalAccounts.getAnnualisedGdp()`, and BuildScreen already holds five player receipts. No duplicate ratio getter or saved purchase history is needed.

★ Each wing is chosen independently in GamePrefs. Debt and gauges also offer an ordered selection of figures. Missing or invalid settings fall back to A (quick build left, debt right); settings never enter DataSave.

★ The space once used by Cash is the debt/GDP headline. Owed stays beside it, followed by rating, next due and the city's borrowing rate. Treasury and the clock stay in the strip.

★ Need lenses use UX5's existing answering-building sets. The model has no district coverage figures; the console must not invent them.

## Checks

The shell is a separate Frame overlay, with an added lens door and a quick-build door when no wing holds building. Shared Frame integration is additive; BuildPanel has a new `consoleTile` beside its page tile, without the page's selection and scroll registrations. Finances adds surface callbacks to its existing rollover and buyback forms; the original page wrappers keep their destinations. The debt card reads BookDesk's line getters. A retired or replay-replaced line returns to the book rather than leaving an obsolete buyback ticket.

★ Cards stand above the crown and its knob, beside the panel and clear of zoom. The headers share a baseline; narrower wings shed the last figures and tiles. Inflation's semicircle is centred on the player's actual target. Each clock draw rereads the quick-build advice, including policy changes in the same month.

Baseline, before any console integration: the new UiSteadyCheck section on main's young-town fixture is red: `the map has its own bottom console FAIL`. The fixture is month 19, debt/GDP 0, owed 0, monthly GDP 54.066081643366836. Full evidence is `target/UX14-baseline-suite.txt` and `target/UX14-baseline.log`. The box held gate DM5, so batch-check selected the laptop at 79% committed. The focused `cbs.consoleOnly` path runs the same console assertions as the full walk. No existing assertion was removed.

The first baseline compile found a private-field access in the new picture helper; it was corrected to use Frame's ground scene. The rerun reproduced console absence. Baseline's sole Stale firm finding is the interface-file count after adding ConsoleBench; the final count will be updated with the implementation.

Preference checks added to FrameCheck cover A, independent wings, restart, invalid settings, replay isolation and scratch-slot-10 city saves with every wing choice. All model JSON fields are compared, excluding only savedAt and mapStamp write metadata.

The first FrameCheck run passed all of those preference and save assertions. Its three zoom reds were an earlier compiled snapshot that inserted the new controls ahead of the bench's original zoom hands. New controls now append after those hands; no assertion changed.

The first console run found a real scroll defect: preserving the fraction moved the pixel position as content height changed (month 20's run 163.2 px). The card now uses `Kept.Places.across`, the existing scroll hold, and the next focused run passed scroll, fresh equality, every figure and the controls. That first run also exposed uninitialised harness quiet streams when reusing BorrowCheck's fixture; ConsoleBench now initializes and restores them as BorrowScreenCheck does, without changing the town or its bidders.

The next money fixture correctly refused a quarter of newly issued, unsettled paper. `Game.quoteBuybackAtRest` and BuybackCheck require it to go whole before settlement. The fixture now asserts that refusal, plays the actual settlement month, asserts that settlement clears the pending face and due, then requires an affordable, positive partial repurchase. Cent audit assertions cover both settlement and the month after buyback; no bidder balances or conservation law changed.

That focused run passed on 0.9.250: both surfaces issued 18.0 face in model units, rejected a 4.5 unsettled partial repurchase, settled with audit residual 0.0, then bought 4.5 for 4.466198746519125. Both following audits read −2.9103830456733704e−11, below `MoneyAudit.CENT`; the resulting books matched. The debt card kept 78.432 px of a 182.4 px scroll run. Additional actual-control checks cover figure-picker persistence, cap chips and typing, price-limit Enter, and the populated card's fresh draw and piece-specific door.

★ A generic “Rate” on every piece would mislabel a bill's zero coupon, a floater's margin and a linker's real coupon. The card now uses Finances' `FinanceSheets.coupon` wording under “Coupon” (discount, policy plus margin, or real), and labels the stored effective issue yield separately. A separately issued zero-coupon bill is the display fixture; it must show discount and its positive issue yield. No pricing logic is copied.

The new Fill it assertion exposed a bench routing error: the cap control is a Button with an action, while the finder climbed to the card's consuming mouse handler. The finder now fires the real Button action; the cap-mode assertion is unchanged.

★ Wing changes redraw the frame immediately, so B's quick-build door appears beside zoom without waiting for a month. Lens and quick-build doors on a wide page bring the plain map and their card forward. Short palettes take their content's height up to 474 px and stand beside zoom; finance cards remain above the right wing. The quick palette's tile count uses its own width even when the shell is folded. Actual handlers cover B's palette and the wide-page route.

## Mutation proofs

The first four source mutations were run separately through named batch-check calls, then restored byte for byte. Each compiled and exited 4 for the intended NEW assertions; none failed compilation or infrastructure. Those kept artifacts are `target/UX14-mutations/`.

| Mutation | Finding |
|---|---|
| Crown 110 → 120 | Section 6: six crown/shoulder failures, at 1920, 1536 and 1024, both on the ground and beside Build. |
| Getter and displayed debt/GDP +0.05 | Section 7: raw and rendered getter assertions fail at months 19 and 20 (four failures). |
| Borrow opens the page instead of the ticket | Section 8: the ticket-destination assertion fails; dependent missing-ticket/booking failures follow, as expected. |
| Left preference defaults to debt | FrameCheck's UX14 section: default A and settings-without-console-keys fail (two failures). |

Three further mutations on 0.9.254 strengthen the findings and apply Jerus's December 2 change. Each compiled, exited 4 for its intended assertions, and restored exact source bytes. Both restored focused runs passed (48 seconds); no exceptions, skips or renderer diagnostics were present.

| Mutation | Finding |
|---|---|
| Debt/GDP raw reading and text always zero | Four failures: raw/rendered public-getter equality after actual settlement and partial buyback. The real ratios were 0.002094308014708072 and 0.001570731011031054. |
| Put back the old quick-tile `placing.start(t)` call | Four failures: immediate one order, map/no ghost, cash spent to the cent, and one identical full construction queue. The working control was Gravel Road: each surface paid 203.16361326336482 model units and moved the city's count 0 → 1. |
| Put back the old `FrameBench.shut()` close-only body | One failure: the closed console's old drawing Scene remains attached. |

Artifacts are `target/UX14-ratio-{always-zero,positive-after}*` and `target/UX14-order-shutdown-{old-quick,old-shutdown,restored}*`. The actual custom Build 1 button uses registered mouse handlers, not its onMouseClicked property. The first comparison found that harness routing mistake; the finder now recognizes ActionButton and sends its real pressed/released/clicked events. No cash, queue or order assertion changed to pass it.

Four renderer/lifecycle controls on the merged HT1-H tree also compiled and each exited 4 with exactly its intended assertion red. All other assertions stayed green. The driver restored exact source bytes before full validation; these controls never change a backend, cache flag or budget.

| Mutation | Finding |
|---|---|
| Leave the disposed window's receipt pulse running | One closed-console ownership failure; no renderer fault. |
| Disable the recorder's disposed-scene guard | One closed-console ownership failure; no renderer fault. |
| Keep MoneyPagesCheck's closed static fixture | One closed-money-page ownership failure; no renderer fault. |
| Print an actual NPE on a QuantumRenderer-named control thread | The observer counts one fault and the renderer assertion fails; no other assertion fails. |

Artifacts are `target/UX14-renderer-proof-{running-receipt,old-recorder,held-money-fixture,reported-renderer-fault}*`; the driver completed exit 0. The last mutation tests the observer, not a graphics backend failure. Real D3D diagnostics remain preserved separately in the broad run described below.

The final instrument wording, populated card, typed controls, compact palettes and wide-page shortcut passed the focused run after the last mends. No timing budget, conservation check or save check was raised or weakened.

## Main's issuer-search fixture

The full KeptCheck found `fixture: the issuer's search grew over the SHOW_MORE_MONTHS months (1152 to 1152)`. The helper traced `searchShowMoreBounded`: Retail's longest search has 1,152 matching outstanding bonds and closed fund lots, unchanged at months 2,535–2,537. Nothing forces a matching issue or closed lot during those three months. Its displayed 120 rows, retained nodes and fresh-page comparison passed; the missing condition is net search growth, not retention.

At the completed 0.9.251 run, KeptCheck, KeptBench, FundScreen, FundView, FundLedger, TreasuryFund and BondMarket were identical to main 76d154f91. UX14's finance edits are in rollover and close-it-now forms, outside that search, and KeptBench constructs no Frame/console. This is the played-fixture class assigned to queued HT1-H (already owner of Kept's fund fixture reds), not shipped FS4/FS5. No model, fixture or assertion was changed. No executable main rerun was made: the source comparison establishes the unchanged path; a narrow reproduction would need a temporary probe because KeptCheck has no section selector.

## Before the December 2 restart

The code, implementation pictures and mutation evidence are committed and pushed. The focused console run passed, and all four mutations compiled, produced their intended reds and were restored. The late compact-tile marks/count scopes are also committed; no model phase, save format or timing budget changed.

The full KeptCheck ran on the laptop from 04:09:47 to 04:43:25, progressing into the panel checks after month 4,668. It was still not near its end. Builders' `batch-check.sh` actually gives it 7,200 seconds on the laptop, so the older 1,740-second default would not stop it before the reboot. It was stopped deliberately; **this run is incomplete, not green and not a harness-timeout verdict**. Its raw partial log is `target/UX14-KeptCheck-partial.log`, and the incomplete suite is `target/UX14-KeptCheck-partial-suite.txt`. Do not judge the partial suite as a completed check.

The captured PowerShell launcher tree (36700) did not include the surviving Git Bash/JVM chain. The owned 04:09:45 AllChecks launcher was identified as 50660 (real JVM 572, KeptCheck 48340), stopped by those exact PIDs, and their exit was verified. No process belonging to another batch was ended. The remaining short map/Stale cleanup finished. Process records are in `target/UX14-owned-pids.txt`.

The final `--fast` call then started at 71.6% committed and completed at 04:46 with exit 0: compile OK (76 seconds), maps regenerated, zero firm Stale findings. Generated documents are committed with this checkpoint. No helper or job remains running.

## After the restart

The laptop booted at 05:01. Main e7c11341a (0.9.251, UX17 with EIF1 and EDL1) was merged after boot in 1e792e546. Conflicts were limited to generated documents; main's conflicted versions were selected before regeneration from the merged source. No source conflict occurred. Main's later records-only KBQ1 commit 76d154f91 was merged in ffd433a92. Committed memory was 31.5% on return. KeptCheck and KeptTimingCheck were submitted together with `cbs.parallel=1` (one harness at a time), the laptop admission reading 36.6%.

The completed Kept run took 2,252 seconds, with KeptCheck taking 2,250.3 seconds. It reported 5,608 OK lines and only the unchanged issuer-search fixture red above: exit 3, known red only. Its timing companion was explicitly skipped under builder soft timing, so that is not a measured timing pass. Logs are `target/UX14-KeptCheck-final.log`, `target/UX14-KeptTimingCheck-final.log` and `target/UX14-kept-final-suite.txt`. The final post-merge `--fast` passed (exit 0, compile 4 seconds, regenerated maps, zero firm Stale findings), recorded in `target/UX14-fast-final.txt`.

The full post-merge UiSteadyCheck completed at 06:28:34, all OK: 197 pages, zero moved, rebuilt, grew or lost their place. Console sections 6–8 passed beside that full walk, including all three widths, crown/fold geometry, public-getter figures, retained nodes, fresh draws, settings, actual form handlers and both monetary surfaces. The populated debt card kept 78.43200000000002 px of scroll. Settlement audit residuals were 0.0; the month after buyback was −2.9103830456733704E−11, within the unchanged cent tolerance. Discount bills and their issue yields passed separately.

The full post-merge FrameCheck completed at 06:33:14, all OK. The new preference section passed A, independent choices, restart persistence, replay isolation, invalid-field fallback and unchanged saved model fields under all four wing choices. The existing zoom and map-key assertions passed as well. NeedsBarCheck also passed.

The 0.9.251 `--pick` finished at 07:02 with exit 0: 24 harnesses passed in 4,252 seconds, maps regenerated, zero firm Stale findings. The picker named 22; AllChecks' substring matching also runs BridgeMapCheck for MapCheck and KeptTimingCheck for TimingCheck (the latter soft-timing skip is not a hard timing pass). Eleven MapCheck clock assertions were explicitly soft. Evidence is `target/UX14-pick-251.txt` and `target/UX14-pick-251-suite.txt`; the final Frame, UiSteady, MapHooks and PanelPages logs have matching `target/UX14-NAME-251.log` copies. Main moved to 0.9.252 during this run; the tree was held unchanged until it completed.

## Main 0.9.252

Merged main 53211b7ee (UX12, 0.9.252 plus records) in 05f851ab0 after the 0.9.251 pick completed. Source merged without conflict: UX12's Bank/Trade panel routes and inflation-colour helper remain alongside the console. Conflicts were generated documents and CLAUDE's interface count; the combined tree has 99 interface files. Main's conflicted generated versions were selected, then all maps regenerated. `--fast` passed on the merged tree (77-second compile, zero firm Stale findings; `target/UX14-fast-252.txt`), admitted at 38.4% committed memory.

The new pick names 23 harnesses, adding MoneyPagesCheck. The review remains `needed - threading: ui/UserInterface.java (UI-wide)`. The box-first hard-timing attempt (`tools/check-box.sh KeptTimingCheck --timing`) returned 9 because the box's cached duration was zero seconds, below its five-second trip threshold. That cache reflects the normal builder skip. The explicit `batch-check.sh --timing KeptTimingCheck` fallback started on the laptop at 38.3% committed memory; no budget was changed.

That hard run finished with exit 4: 24 clock-budget failures in 971 seconds, no crash. Its original output is preserved in `target/UX14-hard-timing.log`, `target/UX14-hard-timing-suite.txt` and `target/UX14-hard-timing-local.txt`. Misses span People, chrome, History, Land, Build, Construction, Sectors, Bank, Borrow, Government, Trade, Policy, Household and Rankings. KeptBench constructs no Frame or BottomConsole; representative People/History/Land/Sectors timed draw code and the bench are identical to main. A machine sample read 63.8% CPU and 45.2% committed memory; that does not by itself prove a load cause. Builder timing is normally soft and speed is judged nightly, but this explicit hard result is retained as a finding. No current queued KeptTimingCheck clock/load owner was found; no shipped sweep or unrelated fixture row was substituted. The box comparison below waited behind SFP1's gate.

The completed source trace also excludes UX14 from the other relevant misses: chrome draws lightweight header/rail/panel scenes without Frame or UserInterface.start; Build draws the existing page tile, never consoleTile; the failed Borrow measurement takes drawPage's early BorrowScreen branch, before the revised rollover/close methods. The rollover wrapper can run in the preliminary finance scan, not that failed Borrow measurement.

★ The box's cache is shared across worktrees and hard laptop runs do not update it. The isolated checkout used the standard `check-box.sh KeptCheck KeptTimingCheck --timing` selection: KeptCheck supplies its genuine positive admission estimate, while AllChecks' timing-only filter runs exactly KeptTimingCheck. No cache value was edited manually, and no assertion, budget or gate priority changed. The script updated its cache from the completed box result. Separate checkout/target directories prevent the concurrent local pick's logs from being overwritten. The helper waited behind SFP1, admitted the remote call at 44.05% laptop committed memory, and launched no local JVM.

**Box comparison green:** source e964e8833 on main 53211b7ee, same month-605/7,429-person fixture, exactly one harness, exit 0. All 34 hard budgets passed; 71 OK assertions, zero failures, skips or soft results. Harness time was 160.5 seconds (176-second trip including 10-second compilation). The different host result establishes the distinction without attributing a specific load cause or changing a deadline. Original remote logs remain in the clean detached `cl-UX14-timing/target/checks/`; copies are `target/UX14-hard-timing-remote.log` and `target/UX14-hard-timing-remote-suite.txt` in this worktree. No comparison job remains running.

The completed 0.9.252 `--pick` passed at 08:44: 25 harnesses after expansion, exit 0, zero firm Stale findings. Eleven MapCheck clock assertions remained explicitly soft. The full UiSteady walk now covers 218 pages: zero moved, rebuilt, grew or lost their place, including all console sections. Its scroll and monetary audit residuals matched the earlier full walk. Evidence is `target/UX14-pick-252.txt`, `target/UX14-pick-252-suite.txt` and the 25 preserved logs under `target/UX14-pick-252-checks/`.

That suite took 4,753 seconds; MoneyPagesCheck took 371.0 seconds and PanelPagesCheck 1,081.7. MoneyPages' assertions passed but its renderer emitted 39 D3D texture/NPE diagnostics. Passing comparisons alone do not settle whether pictures failed; KP7's historical notes describe that limitation. An isolated exact-main 53211b7ee laptop control (default D3D, one named MoneyPagesCheck, 60.92% committed at launch) passed 1,192 assertions in 352.1 seconds with zero NPEs. An unchanged UX14 e964e8833 control on the same laptop (48.27% committed) reproduced 39 NPEs in 369.6 seconds, despite all 1,192 assertions passing. The two controls are preserved under `cl-UX14-timing/target/UX14-main252-money-control-*` and `UX14-branch-e964-money-control-*`. No backend or budget was changed.

★ The source trace found `FrameBench.shut()` only closed its Stage while FollowBench keeps JavaFX alive. The old Scene retained its nodes, MapView's pump tests Canvas.scene, and the drawing clock had no disposed-scene guard. Shutdown now replaces the old Scene root with an empty Group, detaches the Scene and closes the Stage; the clock stops when its Stage no longer owns that Scene. This is generic window cleanup, not a page exception, and never calls the autosaving `ui.stop()`. A new assertion requires the old ground's Scene to become null. The combined D3D run must validate this cleanup; the control comparison alone is not claimed as a proved cause.

## Later main merges

Main 1ab71eed3 (SFP1, 0.9.253) merged in ee2160400, with no source conflict. Its AuctionChart changes are below the console finance callbacks; Game, NationalAccounts and FinanceFigures contracts are unchanged. Its issuer-search fixture is byte-for-byte unchanged. The post-merge `--fast` passed (69-second compile, zero firm Stale findings). Main 75302b9c3 (AP12, 0.9.254) then merged in d5d51f4a5. Generated conflicts were selected from main for regeneration. The shutdown assertion's first compile found a private stagePane access; it now reads the public frame ground node. No model method was changed by UX14.

The completed focused 0.9.254 run verifies the new Build 1 action and all money/getter/scroll controls with no renderer diagnostic. It also captured the refreshed eleven implementation pictures through PagePictures; panel, quick palette and populated debt card were visually reviewed. The final post-proof `--fast` passed (73-second compile, zero firm Stale findings). The fresh 23-name pick expanded to the usual 25 and completed in 4,180 seconds, all harness exits 0 and zero firm Stale findings. Ten MapCheck clock assertions were explicitly soft. FrameCheck passed in 163.4 seconds; MoneyPagesCheck passed its 1,192 assertions in 355.5 seconds with zero renderer NPEs. Full UiSteadyCheck passed its functional assertions in 537.1 seconds: 218 pages, zero moved, rebuilt, grew or lost their place. However, its renderer emitted 1,270 NPEs (30 explicit D3D headers and 1,240 bare headers). That pixel verdict is unresolved; the successful comparison assertions do not establish valid rendered images. The preserved suite and affected logs are `target/UX14-final-broad-suite.txt`, `target/UX14-final-UiSteadyCheck-renderer.log` and `target/UX14-final-MoneyPagesCheck-renderer.log`.

★ The next probe observes renderer exceptions without replacing their output, changing the graphics backend, changing a cache flag or raising a budget. It also records weak references when a FrameBench closes, then checks release after the caller returns and FX work drains, using the existing KeptCheck collection law. The focused console run compiled and produced a real red: all six FrameBench objects released, but all six UI/Scene/drawing-root sets remained alive. Its renderer fault count was zero. This is a lifecycle finding to trace, not permission to accept the full walk's graphics errors. Evidence is `target/UX14-ownership-console{.txt,.log,-suite.txt}`.

The helper found two registered animation roots. InputRecorder's independent poll retained every UI even with recording off; closing its writer intentionally leaves polling ready for recording to start again. Its new guard stops polling only after an installed Scene loses observed Window ownership, resetting that state on install. This released five of the six retired graphs. The remaining Build 1 fixture explicitly reported `receipt pulse RUNNING`: its indefinite receipt animation kept that UI alive. The disposed-window clock branch now stops that animation too. The restored focused check passed in 46.3 seconds, with all six bench/UI/Scene/root weak references cleared, zero Prism faults and zero NPEs. Cash/queue parity and both cent audits still passed. Evidence is `target/UX14-{recorder-ownership,receipt-witness,disposed-timers}*`; the intermediate ownership reds are retained. This fixes concrete timer roots; no idle-cache purge was added. Full default-renderer runs remain to establish the graphics result.

Main's untagged HT1-H repair 29b348201 merged after that whole step. Only generated indexes conflicted; main's versions were selected for the next regeneration. Its KeptCheck now causes the issuer's search growth, so the old shipped-owner exception was removed from the provisional ship file. The completed old red above remains evidence of the earlier run; the repaired harness needs a fresh completed verdict.

The restored full UiSteadyCheck on source 10c6729a1 (main 29b348201) passed in 539.1 seconds on the laptop's default renderer: 218 pages, zero moved/rebuilt/grew/lost place, zero Prism faults, zero NPEs and zero assertion failures. All six retired fixture graphs released. At month 21 the debt card held exactly 78.432 px of scroll, and its populated card, gauges and bill equalled fresh draws. The two Build 1 paths each paid 203.16361326336482, moved the order count 0 → 1 and left equal complete construction queues. The actual issue and partial buyback again gave the positive getter ratios 0.002094308014708072 → 0.001570731011031054; cash/face parity and both cent audits passed (0.0, then −2.9103830456733704E−11). This resolves the earlier 1,270-NPE full-walk finding on the measured default-backend run; both the red output and the clean replacement remain preserved. Evidence is `target/UX14-disposal-final-UiSteadyCheck{.txt,.log,-suite.txt}`. The run started at 44.10% committed memory; MoneyPagesCheck followed at 43.90%.

The following MoneyPages run completed red in 346.2 seconds and stopped the validation driver before Replay, Kept and fast. The renderer observer still counted zero faults. Its new lifecycle law found the fourth, freshly created `showGround` graph alive (the first three released; no receipt pulse). Separately, my cleanup missed a later `b.pages()` coverage read in `kept()`, so clearing `b` caused an application NPE before those comparisons. The expected page count must be captured before disposal and passed onward, preserving the coverage assertion. Neither this failed run nor its skipped successors is claimed green. The untouched fresh-close witness stays: avoiding that final window would hide the lifecycle edge. Evidence is `target/UX14-disposal-final-MoneyPagesCheck{.txt,.log,-suite.txt}`.

The focused trade-then-fresh-close case reproduced that single ownership red after the page-count correction, with no Prism fault. Actual clock, recorder and map timer registrations were all false, the map was not pumping, and no receipt animation remained. The remaining graph therefore needs a different root trace. The existing KeptBench one-pixel disposed-Scene drain was tried with the same fixture and failed to release it; that ineffective change is removed rather than claimed as a fix. Its output remains `target/UX14-money-scene-drain.log`. A failure-only, explicitly enabled heap dump from the named harness is the next diagnostic; it preserves the already captured red verdict and adds no collection, backend flag or budget change.

The heap trace found the actual strong path: JNI global → QuantumToolkit animation runnable → PrimaryTimer pulse receiver → SequentialTransition `onFinished` → the UI-capturing toast callback. It is the eight-second `toastLives` animation, not a Java-frame temporary or any of the three AnimationTimers. The explicitly enabled `dumpHeap(false)` ran after the failed verdict; it added no collection and kept that assertion red. The standard-Python reverse graph excluded Reference.referent edges. Evidence is `target/UX14-money-owner-path.txt`, the 167.7 MiB `target/UX14-money-owner.hprof` and `target/ux14_hprof_roots.py`. ★ Track every toast lifetime per window, remove finished ones, and stop/clear them on Scene disposal and city replacement. A visible-node-only teardown would miss toasts already removed by the cap or filter. Live-window toast timing and behavior stay the same. Temporary heap and private-timer inspection code is removed after diagnosis; the ordinary weak-reference and renderer assertions stay.

The toast fix tracks running and hover-held lifetimes by identity, untracks finished/clicked ones, and stops the full set on Scene disposal and city replacement. A retired toast's mouse-exit callback cannot restart it after ownership clears. The final fixture explicitly posts a standalone Notice through the real `ui.toast` path immediately before closing the fresh window; it changes no cash, navigation or clock and does not wait eight seconds. Thus the active-toast premise is caused rather than found in a played city. Focused Money section 8 passed in 62.8 seconds: two real toast lifetimes at disposal, all three retired graphs released, zero Prism faults/NPEs. Focused Console then passed in 61.0 seconds: all six graphs released and the cash/queue/scroll/fresh/instrument checks held. Evidence is `target/UX14-toast-caused-money*` and `target/UX14-toast-console*`. Private JavaFX inspection, heap hooks, failed-UI pointers and the ineffective drain are absent from the final source.

★ Review found that the original debt/GDP getter checks used only the debt-free month-19/20 fixture. An always-zero reading could survive. The stronger check uses the real issue after settlement and after its partial buyback, requires a positive public ratio, and compares the raw reading and visible percentage with the getter/Finances formatter. No ratio formula or model balance is copied or adjusted.

At 02:47 Halifax on December 2, checks waited for capacity: committed memory had remained above 80% (83.7% on the last reading), the stricter limit in this batch's “What must hold”; no hand-started JVM or check call was launched above it. The gate box reported gate DM5, the nightly, and SFP1's reservation. The last focused run's money refusal was fixed in source but awaited rerun. No ship file existed at that checkpoint.

Resumed at 03:12 on the orchestrator's main-update mail. Merged origin/main 222cb4ea1 (0.9.250, DM5) cleanly in 7b1a62ffa; only generated documents were dirty, and their prior diff was kept in `target/UX14-pre-DM5-maps.patch` before restoring them for the merge. Committed memory fell to 75.7%; the next focused run started at 77.9%. The map placement correction is on the branch before the remaining checks.

The resumed focused run and mutations are the completed results above. The 0.9.251 pick named 22 harnesses; 0.9.252 adds MoneyPagesCheck for 23. Both ask for review of UI-wide UserInterface. No ensemble is owed: only UI and GamePrefs changed, not a class in the month's model. With a non-ALL pick there is no dry run; the gate runs the pick freshly on the main it merges onto.

## Helpers and review

One foreground helper compared the brief against main (15-line report), implemented preferences and their checks, traced finance callbacks, then added explicit surface callbacks to the existing finance forms. The builder retained the design, review, tests and commits. The finance overloads preserve the existing page wrappers and do not copy quote or booking logic.

## For the manual

Describe the crowned console, its fold handle and independent wing settings; one-click Build 1 orders and recent orders, with sites chosen by packing; debt/GDP, Borrow's ticket, buyback and rollover directly over the map; lenses beside zoom. The manual itself is outside this batch.

Each wing's ⋯ chooses its contents; debt and gauges also offer figure selection. Preferences follow the application rather than a city save. The debt card distinguishes coupon wording from issue yield, including discount bills, floating margins and real coupons. The implementation pictures are in `docs/studies/ux14/pictures/`.
