# UX14 — the bottom console's wings

## Findings and calls

Merged origin/main at 62a04e49b (0.9.249) before building. UX2, UX5, UX7 and UX15 are present. The 11-29 study is the mockup step; Jerus's picks in the current brief override its older cash and years-of-revenue figures.

The source differs from the older account in two useful ways: UX15 already added `Game.getDebtToGdp()` and `NationalAccounts.getAnnualisedGdp()`, and BuildScreen already holds five player receipts. No duplicate ratio getter or saved purchase history is needed.

★ Each wing is chosen independently in GamePrefs. Debt and gauges also offer an ordered selection of figures. Missing or invalid settings fall back to A (quick build left, debt right); settings never enter DataSave.

★ The space once used by Cash is the debt/GDP headline. Owed stays beside it, followed by rating, next due and the city's borrowing rate. Treasury and the clock stay in the strip.

★ Need lenses use UX5's existing answering-building sets. The model has no district coverage figures; the console must not invent them.

## Checks

The shell is a separate Frame overlay, with an added lens door and a quick-build door when no wing holds building. Shared Frame integration is additive; BuildPanel has a new `consoleTile` beside its page tile, without the page's selection and scroll registrations. Finances adds surface callbacks to its existing rollover and buyback forms; the original page wrappers keep their destinations. The debt card reads BookDesk's line getters. A retired or replay-replaced line returns to the book rather than leaving an obsolete buyback ticket.

★ Cards stand above the crown and its knob, beside the panel and clear of zoom. The headers share a baseline; narrower wings shed the last figures and tiles. Inflation's semicircle is centred on the player's actual target. Each clock draw rereads the quick-build advice, including policy changes in the same month.

Baseline, before any console integration: the new UiSteadyCheck section on main's young-town fixture is red: `the map has its own bottom console FAIL`. The fixture is month 19, debt/GDP 0, owed 0, monthly GDP 54.066081643366836. Full evidence is `target/UX14-baseline-suite.txt` and `target/checks/UiSteadyCheck.log`. The box held gate DM5, so batch-check selected the laptop at 79% committed. The focused `cbs.consoleOnly` path runs the same console assertions as the full walk. No existing assertion was removed.

The first baseline compile found a private-field access in the new picture helper; it was corrected to use Frame's ground scene. The rerun reproduced console absence. Baseline's sole Stale firm finding is the interface-file count after adding ConsoleBench; the final count will be updated with the implementation.

Preference checks added to FrameCheck cover A, independent wings, restart, invalid settings, replay isolation and scratch-slot-10 city saves with every wing choice. All model JSON fields are compared, excluding only savedAt and mapStamp write metadata. Results pending implementation checks.

The first FrameCheck run passed all of those preference and save assertions. Its three zoom reds were an earlier compiled snapshot that inserted the new controls ahead of the bench's original zoom hands. New controls now append after those hands; no assertion changed.

The first console run found a real scroll defect: preserving the fraction moved the pixel position as content height changed (month 20's run 163.2 px). The card now uses `Kept.Places.across`, the existing scroll hold, and the next focused run passed scroll, fresh equality, every figure and the controls. That first run also exposed uninitialised harness quiet streams when reusing BorrowCheck's fixture; ConsoleBench now initializes and restores them as BorrowScreenCheck does, without changing the town or its bidders.

The next money fixture correctly refused a quarter of newly issued, unsettled paper. `Game.quoteBuybackAtRest` and BuybackCheck require it to go whole before settlement. The fixture now asserts that refusal, plays the actual settlement month, asserts that settlement clears the pending face and due, then requires an affordable, positive partial repurchase. Cent audit assertions cover both settlement and the month after buyback; no bidder balances or conservation law changed.

That focused run passed on 0.9.250: both surfaces issued 18.0 face in model units, rejected a 4.5 unsettled partial repurchase, settled with audit residual 0.0, then bought 4.5 for 4.466198746519125. Both following audits read −2.9103830456733704e−11, below `MoneyAudit.CENT`; the resulting books matched. The debt card kept 78.432 px of a 182.4 px scroll run. Additional actual-control checks cover figure-picker persistence, cap chips and typing, price-limit Enter, and the populated card's fresh draw and piece-specific door.

★ A generic “Rate” on every piece would mislabel a bill's zero coupon, a floater's margin and a linker's real coupon. The card now uses Finances' `FinanceSheets.coupon` wording under “Coupon” (discount, policy plus margin, or real), and labels the stored effective issue yield separately. A separately issued zero-coupon bill is the display fixture; it must show discount and its positive issue yield. No pricing logic is copied.

The new Fill it assertion exposed a bench routing error: the cap control is a Button with an action, while the finder climbed to the card's consuming mouse handler. The finder now fires the real Button action; the cap-mode assertion is unchanged.

★ Wing changes redraw the frame immediately, so B's quick-build door appears beside zoom without waiting for a month. Lens and quick-build doors on a wide page bring the plain map and their card forward. Short palettes take their content's height up to 474 px and stand beside zoom; finance cards remain above the right wing. The quick palette's tile count uses its own width even when the shell is folded. Actual handlers cover B's palette and the wide-page route.

## Mutation proofs

The four source mutations were run separately through named batch-check calls, then restored byte for byte. Each compiled and exited 4 for the intended NEW assertions; none failed compilation or infrastructure. The kept artifacts are `target/UX14-mutations/`.

| Mutation | Finding |
|---|---|
| Crown 110 → 120 | Section 6: six crown/shoulder failures, at 1920, 1536 and 1024, both on the ground and beside Build. |
| Getter and displayed debt/GDP +0.05 | Section 7: raw and rendered getter assertions fail at months 19 and 20 (four failures). |
| Borrow opens the page instead of the ticket | Section 8: the ticket-destination assertion fails; dependent missing-ticket/booking failures follow, as expected. |
| Left preference defaults to debt | FrameCheck's UX14 section: default A and settings-without-console-keys fail (two failures). |

The final instrument wording, populated card, typed controls, compact palettes and wide-page shortcut passed the focused run after the last mends. Full Kept, timing and picked checks follow on the restored tree. No timing budget, conservation check or save check was raised or weakened.

At 02:47 Halifax on December 2, checks waited for capacity: committed memory had remained above 80% (83.7% on the last reading), the stricter limit in this batch's “What must hold”; no hand-started JVM or check call was launched above it. The gate box reported gate DM5, the nightly, and SFP1's reservation. The last focused run's money refusal was fixed in source but awaited rerun. No ship file existed at that checkpoint.

Resumed at 03:12 on the orchestrator's main-update mail. Merged origin/main 222cb4ea1 (0.9.250, DM5) cleanly in 7b1a62ffa; only generated documents were dirty, and their prior diff was kept in `target/UX14-pre-DM5-maps.patch` before restoring them for the merge. Committed memory fell to 75.7%; the next focused run started at 77.9%. The map placement correction is on the branch before the remaining checks.

Resume with `cbs.consoleOnly=true` and `cbs.consolePicture=target/UX14-console.png` on named UiSteadyCheck, then the four source mutations in `target/UX14-mutations.ps1` (each restores its bytes in finally), KeptCheck, KeptTimingCheck, `--fast`, and `--pick` only after checking that the pick is still not ALL. Current pick is 22 harnesses and asks for review of UI-wide UserInterface. Generated documents are dirty from the earlier run and must be regenerated on the final restored tree. Keep the chosen pictures under the study only after the final green run. No helper or check is running at this checkpoint.

## Helpers and review

One foreground helper compared the brief against main (15-line report), implemented preferences and their checks, traced finance callbacks, then added explicit surface callbacks to the existing finance forms. The builder retained the design, review, tests and commits. The finance overloads preserve the existing page wrappers and do not copy quote or booking logic.

## For the manual

Describe the crowned console, its fold handle and independent wing settings; quick placement and recent orders; debt/GDP, Borrow's ticket, buyback and rollover directly over the map; lenses beside zoom. The manual itself is outside this batch.

Each wing's ⋯ chooses its contents; debt and gauges also offer figure selection. Preferences follow the application rather than a city save. The debt card distinguishes coupon wording from issue yield, including discount bills, floating margins and real coupons. The implementation pictures are in `docs/studies/ux14/pictures/`.
