# UX23 - Policy, History, Rankings, the city, Alerts, Construction, the map card and the opening redone: notes

The rest of UX23 (docs/queue/UX23.md, all of it but section 7's chart, which shipped as UX23-C at 0.9.268), built
on batch/UX23 from origin/main 30f6d8a1c (0.9.274). Interface only, apart from the brief's PromisesFlow (a pure model
of what a screen draws) and read-only getters; no save change.

## Where it stands (kept current; a resumed session reads this first)

### Final ALL dry run, 2026-12-06

REV-UX23 said SHIP on 34e3215f3, and the orchestrator gave DRY RUN GO at
09:52. Freshly fetched main remained ed9b03600 and was already an ancestor;
no merge was needed. The official gate ran the complete ALL pick on the box:
`/home/jerus/cbs/runs/cbs-gate-UX23-OUW5RZ6I`, copied home to
`%TEMP%/cbs-gate-UX23-OUW5RZ6I`. The tested commits are
34e3215f3c212575a1489db0d7ca7c8502c19f57 and
ed9b03600c8ccb35886cbf734273a75c2907cc60. The suite measured 3,409 s
(3,431 s including the publisher's check wrapper), with exit 3 (known reds
only); the gate exited 0. The builder personally
read the complete retained `unnamed.txt`: zero bytes, no unnamed lines.

The suite ran 304 harnesses: 293 passed and 11 had only known reds. Every
one of the 24 failed assertions matches exactly one current harness/known-row
fragment; no new failure or exclusion. All 1,129 sealed manifest entries
match their SHA-256 hashes, with `checks.complete` present. The passing run
is eligible for the gate's reuse on these tested commits; its files are
left untouched. The audit is `target/ux23-dry2-audit.txt`.
The manifest's own SHA-256 is
097beef3d7e9368fb4fbd4e2281f9d32d2b2a49750f0f574d22319a64c6fc49e.

The 24 known assertions are PowerPlan 1, HousingDoor 1, OrderDoor 1,
Road 2, Monetary 4, Denomination 9, Health 1, RailDraw 1, Plan 1,
Kept 2 and GroundSkip 1. No known-row fragment was missing or ambiguous.

MapHooks and MapWait both passed on this fresh Linux run, including the
140-field inventory, visible-right/hidden-left boundaries and the formerly
red typed-panel/generated-listed fixtures. PrizeCheck ended `all 283 ok`;
its section 20 lab-stake condition was explicitly OBSERVED/not reached and
skipped, not counted as a tested lab-stake premise. The earlier stopped
gvO9AXtE remains immutable and failed; only OUW5RZ6I is the passing gate run.

UiSteady ended `all OK`. Both unchanged compact-alert redraws in the ALL
run measured zero allocations, one committed draw, zero child changes and
zero property writes, with ignored writes zero.

All 28 display harnesses started on Monocle, with no toolkit/display skips.
Coverage limits are explicit: 16 soft timing skip lines across 10 harnesses,
three uncounted soft assertions (SaveSlot 1, Map 2), four OBSERVED paths
(PriceLevel 2, Scale 1, Prize 1), and three dependent not-reached skips
(PriceLevel 2, Prize 1). No budget was raised. UiSteady reported zero Prism
renderer faults; elsewhere there were 35 BufferOverflowException stack
headers (BorrowScreen 19, FundingPage 12, MapWait 4), with each harness's
assertions passing. These are the already traced main Monocle class owned
by PPF1 below, not a claim of clean render logs.

The gate-run comment is the ship file's first line. After this run only
these notes and the ship file change; the provisional marker is removed
last in its own commit. The eight-file trace proof and both full native
picture archives remain intact. No model or save change, no new exclusion,
and no ensemble is owed by this interface batch.

### Mend after first ALL dry run (before delta SHIP), 2026-12-06

REV-UX23 said SHIP on 880b59a39, closing the four P1s. The first ALL dry run
then stopped on three new assertions; its immutable receipt and full unnamed
read are recorded below. The orchestrator authorized a focused mend round
and another delta review before a fresh ALL run.

Code bde7293bf changes only MapWaitCheck, its bench, and NewGameCheck's window
inventory. Two count-keyed font metrics are honestly named as window data.
MapWait now uses the real free viewport's x origin, causes an existing
positive-ID typed/listed offer to be visible through native panning, and
retains the 40px margin and native click/read/purchase laws. All three final
named checks are green: 1,134 assertions, zero new/known reds. Fast is green,
Stale 0 firm. No production UI,
model, save or numerical trace path changed in this round. No new exclusion.

The viewport restatement is supported by a native causal control, not a
claimed replay of the Linux failure: only restoring GDP's removed ` / yr`
changes header/canvas width by 45px and flips the same offer's old positive
room assertion, with a bit-identical camera. The corrected guard passes
actual visible-right/covered-left boundaries; an actual map displacement
after setup makes four unchanged positive assertions red, then restores green.

MA2 owns the box for its dry run. Required mend checks run one at a time on
the authorized PC lane, below 80% committed, on Monocle/software. After fast
and all three named checks, push and mail UX23 mends at the final commit for
delta review. A fresh ALL run follows only on SHIP and the orchestrator's go;
merge MA2's main first if it has shipped, with no 80 owed by this UI batch.
The provisional marker stays. No passing gate-run reuse is claimed.

The original eight-file numerical trace proof and both full native-picture
archives remain intact: 214 original PNGs, nine representative pairs in Git
(4.440 MiB), every original filename/SHA256 retained. No new PNG was added.

### First ALL dry run: stopped, 2026-12-06

REV-UX23 said SHIP on880b59a39 and the orchestrator authorized the dry run.
The retained run is `/home/jerus/cbs/runs/cbs-gate-UX23-gvO9AXtE`, with its
home copy in `%TEMP%/cbs-gate-UX23-gvO9AXtE`; branch880b59a39, main ed9b03600.
Gate exits1, suite4:304 harnesses,291 passed,13 failed;11 failed harnesses
are exact-known, while MapWait's two visible-offer fixtures and MapHooks'
two unclassified cache fields are NEW. All1,129 sealed hashes match. This
failed run is immutable and is not offered as passing reuse evidence.
I read all26 unnamed lines (8,092 bytes), including the expected read-failure
premises and MapWait's renderer/CSS context, as well as all three assertions.
No new exclusion was added. The four review-mend regressions still pass.

The Monocle faults appear in BorrowScreenCheck (18 stacks), FundingPageCheck
(14), and MapWaitCheck (4); the orchestrator traced the same faults in main's
kept HF1, UX25 and CBAC1 runs. CBAC1 EFIN9hdW includes these three logs under
`%TEMP%/cbs-kept-CBAC1/cbs-gate-CBAC1-EFIN9hdW/checks`; runtime faults alone
move no verdict. PPF1's queued row names them. MapWait's two assertions pass
on that control, so the renderer fault is not used to excuse them.

At08:07 the orchestrator authorized a causal viewport probe and honest
window-metric classification, then MapWaitCheck/MapHooksCheck/AlertsCheck,
a mends handoff, delta review and a fresh ALL dry run. The count-keyed widths
are named as window metrics with their reason; the reset law stays intact.
A city's identity reaches neither width nor its key: the same count draws
the same glyphs in any city. The MapWait probe must distinguish a moved
coordinate premise from offers truly missing before any restatement.

### MapWait restatement and window inventory after the stopped gate

The initial hypothesis of a moved sheet was rejected: Frame.sheet is
TOP_LEFT on both main ed9b03600 and 880b59a39, with unchanged panel width.
MapWaitCheck and its bench were also unchanged. The old screenOf removes
left-panel width from the right bound but leaves x relative to the whole
canvas. A real typed-side point at raw 1081 in free interval [560,1161] is
wrongly rejected, while the same real offer behind the panel at 480 is
wrongly accepted. These are native camera/scene measurements, not arrays
invented for the guard.

The actual exposing UX23 change is UserInterface.headlines removing GDP's
` / yr`. Main's focused native control has headerMin 1404/canvas 1328, versus
880's 1359/1283. In ONE 880 window, restoring ONLY the actual GDP label suffix
then restoring UX23's amount-only label moves the same real offer from x605
to 582.5 and flips the SAME positive room assertion OK to FAIL. The camera
centre/scale arrays are bit-identical. This isolates the 45px viewport change.
Default PC fixtures pass even with the old guard, so these controls are not
misrepresented as reproducing the Linux default-camera misses.

The restatement subtracts the same left inset from x and width. The 40px
margin is unchanged. Correct bounds also expose that typed-side first cells
can genuinely be behind the panel; section 11's law is read-free real clicks
and purchase, not a promise that the initial camera exposes a typed side.
Its setup now uses native MapView.lookAt to place an EXISTING positive-ID
typed/listed offer in the actual free viewport before the ORIGINAL positive
assertion and click. Seeds, model offers, deposits, counts and prices are not
altered. Native purchase/answer checks remain; only setup causes the condition.

The old helper fails both real boundary laws; the correction passes both.
AFTER the normal setup, a temporary actual-MapView mutation moves the view
ten widths east, producing real raw x values around -10700. Four unchanged
positive panel/wide/affordable/generated assertions then fail. Restoring
normal view makes them green. Temporary GDP/control/mutation selectors are
removed from the final two-file patch. There is no opposing assertion,
fabricated projection or production UI edit.

Raw causal proof/source: `target/ux23-mapwait-office-header-cause.raw.log`
and `target/ux23-mapwait-office-cause-proof-source.patch`; actual-off-map
proof/source: `target/ux23-mapwait-office-offmap-mutant.raw.log` and
`target/ux23-mapwait-office-mutant-proof-source.patch`. Full proof report is
`target/ux23-mapwait-report.txt`. The restored helper full run passes 329
assertions in 123.1s. The final root full run likewise passes 329 in 122.5s;
native boundary/read/click/purchase assertions pass. The model's separately
allowed purchase recount remains 51 Earth reads; screen event reads remain 0.

NewGameCheck.SHOWN explicitly names AlertRow.measuredAmbers/watchMinimum:
window font widths keyed by count, the same glyph width for the same count
in any city. No city identity, book or model object is cached. The reset law
and reverse inventory assertion are unchanged. The stopped gate proves the
unclassified fields red; the mended full MapHooks check passes 290 assertions,
including all 140 reset-or-declared-window laws and reverse inventory.

### Final checks for the stopped-gate mend

Source bde7293bf: three serial official named calls on the PC's mandatory
Monocle/software lane, each launched below 80% committed, all exit 0:
MapWaitCheck 329 assertions/122.5s, MapHooksCheck 290/379.3s, AlertsCheck 515/165.9s.
All 1,134 assertions pass; new-reds and used-reds files are empty. No exclusion
is used. The repeated fast check passes with Stale 0 firm and current maps.
Receipts: `target/ux23-postdry-{MapWaitCheck,MapHooksCheck,AlertsCheck}-checks`;
independent read-only audit: `target/ux23-postdry-summary.txt`.

MapWait's right/left laws use the actual view: raw 1081 admitted, raw 480 hidden
behind the panel excluded. Existing typed 7/generated 1 are placed at raw 860.5
in free interval [560,1161]; the original positive fixtures and native clicks
pass. FX screen event reads remain 0; the model's allowed purchase recount 51
is distinguished, not called zero. Every 140-field reset-or-declared-window
law and reverse inventory passes on MapHooks. Alerts reaches 16 compact marks
at 1536x864 beside the panel: right 1408 before needs 1414, no overlaps/cuts,
whole-name fallback intact. Both unchanged redraws remain 0/1/0/0, ignored 0.
No BufferOverflow, timeout, startup failure or display skip occurs. MapWait
retains 13 existing CSS warnings; these are not turned into exclusions. No
OBSERVED/SKIPPED verdict appears in these three receipts.

This remains a provisional mends handoff: same reviewer delta look, then a
fresh ALL dry run. The failed gvO9AXtE cannot stand in for checks on changed
source. Only tests/benches and window inventory changed after 880b59a39; no
model/save or numerical trace path. Prior numerical trace and picture
provenance remain, with no ensemble or 80 owed by these mends. All own jobs
have finished; no gate or other session was stopped.

### REV-UX23: four P1 mends

1. AlertRow chooses its whole/compact form from actual font metrics before
   committing one kept draw. The bounded cache stores only the latest width
   per alert kind; mark padding/borders and group gaps share drawing constants.
   A native 1536x864 city-of-millions panel regression measures all committed
   allocation passes, temporary child changes and property writes. Both
   unchanged redraws on the reviewed row were red: 80 nodes, 2 draws, 34 child
   changes, 112 writes each. Both now report 0/1/0/0. Pool lifetime totals cannot
   hide the first pass; no property sources are ignored.
2. The former notices laws now run on Letters. A/B insertions are actually
   caused and retain 132/132 and 136/136 nodes against the original .9 law.
   Raised/read/unfolded/removed A/B compare kept versus empty-pool native
   signatures and pixels, with cross-notice read/fold/removal premises. The
   original nodes restore without a healing redraw. Recreated scopes turn
   reuse red 8/132; an actual notice-row opacity defect turns all 16 state
   comparisons red; restored runs are green. Pixel/signature tolerances stay.
3. The month really grows Letters 31->32, run 1148->1199px. It must keep the
   clamped physical scroll pixel, 400->400, at the original 2px tolerance; no
   count-change exemption. Actual fractional-position and to-top mutations
   produce 418px and 0px and make the new guard red.
4. RankingsCheck is registered in AllChecks.DISPLAY. The unmodified
   TimingCheck metadata assertion was red on the reviewed registry and is
   green after registration, covering all 28 toolkit starters.

[The proof summary](UX23/review-mends.txt) and [the causal Letters proofs](UX23/review-letters-proof.txt)
name the native mutations and receipts. Final required named run on the
box has no new red; UiSteady's 206 pages have no move/rebuild/grow/place-loss.
The repeated fast check passes, and generated maps are current. All old
main-red budgets/exclusions remain unchanged; no new known-red row is added.

### Paused, 2026-12-05 13:50 (Claude's budget stop): where the next builder starts

- Code: every slice of the brief is done (1 to 19; the list below). No slice is left and nothing is half-written:
  the branch's tip compiles, `--fast` green, 0 firm Stale findings. Main 0.9.283 (UXM1) is merged (29cfad20c).
- Checks on this tree, after the mends (90a1f6d91, its NewGameCheck commit, 85896373c): MapCheck and NewGameCheck
  green on the merged tree. Green before the merge, on the mends' tree: MapHooksCheck (its one red, NewGameCheck's
  list, mended after), OpeningPoliciesCheck, PanelPagesCheck, MoneyPagesCheck, PromisesFlowCheck, DrawnEdgeCheck.
  Slice 19 ran KeptCheck 102's drag and all of 114 green in a driver, and ConstructionPageCheck green.
- NOT YET RUN on the merged tree, and the next step: `./batch-check.sh KeptCheck MapHooksCheck ConstructionPageCheck
  PrizeCheck UiSteadyCheck FrameCheck PolicyPagesCheck OpeningPoliciesCheck` (the run was stopped at KeptCheck's
  section 49), then `--timing` (no budget raised). KeptCheck's expected laptop reds: 71's two paper fixtures and 83's
  Household money pixels are main's (UXM1's and NRD1's control). Its 63 (the fund's rule fixture, new
  [S:Agriculture]), 70 (Government Overview, SHADE_LEVELS) and three UX20 page lines (Government wide Revenue's
  scroll 49.0 to 50.6 px; Services Health General care, one Row made new; Utilities Power's scroll 6.0 to 4.2 px)
  are not judged: run main as the control (`--here KeptCheck` in a spare worktree at the same time) or on the box.
  PrizeCheck must be green (NRD1 retired its known-reds row).
- The trace: proved byte-identical on main 58fc408b7 against 43a88cebb (The trace, below). Re-proving on the merged
  tree was under way and stopped: main 86e6984b5's trace files are in %TEMP%/ux23-trace/main2-*.csv (its run said
  "All checks passed" and exited 1 on "FAIL industry stands farther out than the homes, months 2400-2400", which
  is main's own); the branch's run (branch2) was stopped: rerun it and compare the eight files by md5. Not to be
  trusted: %TEMP%/ux23-trace/branch2-* (cut short).
- Pictures: none whole on the merged tree (main2-young was stopped at 2 pictures; main2-big, branch2-young and
  branch2-big never began): take all four sets,
  on main after the last merge (the before on the spare worktree cl-UX23-main, at 86e6984b5 and compiled) and on the
  branch. Then the pairs into docs/queue/UX23/ and a Pictures section here. The older sets (main-*, branch-*, on
  58fc408b7) predate UXM1's map: not for the record.
- Then: the ship file's paragraph (docs/queue/UX23-ship.md, provisional; its ANC1 row stays), known-reds rows only for
  reds traced to main with a queued fix id, the maps regenerated and committed, push, mail "UX23 mends at <commit>"
  with the review line (money: ui/BankRulesPane.java; threading: ui/UserInterface.java) and the pick (ALL), then the
  end sequence of the brief (the dry run asked for: the pick is ALL).
- Decisions taken are under The calls; none is open with Jerus. The spare worktree cl-UX23-main is to be removed at
  the end.

- Slice 1 (d5ca3802e): PromisesFlow + PromisesFlowCheck (44 OK on five fixtures), SalesTaxLedger.totalRefunded /
  totalPaidIn, DecisionLog.latest(n), Icons.ofTax, research.json's E-fertiliser line without "Q11".
- Slice 2 (83ccca95e): the hub (needs(), tiles(), the latest three decisions; HistoryScreen.openAtMonth), five areas, homeOf. Slice 3
  (9b3c9eff8): PolicyPagesCheck + ui.PolicyBench (doors, fit, hub). Slice 4 (a52584c0f, in progress): Frame.policyPanel(),
  Taxes one page, Who pays a sub-page; left: a Who pays row press lands on the hub, the hub overflows the panel by 73 px,
  section 4 not yet green, PolicyCheck not run, KeptBench still names the old tax pages.
- Slice 4b (990dabe2c): Taxes finished, the hub in the panel. Slice 5 (8a2ea35cf): Wages and Credit; the ladder an old door
  (wide) until UX20. Slice 6 (d79fa7ba5): Promises (by whom, The money as PromisesFlow's Sankey); PolicyPagesCheck 863
  assertions, the only reds Money › The policy rate's words over words (main's drawing, a page that leaves with UX22).
- Slice 7 + 7b (a80c0b435 cut off by the 11:54 restart, d559ba625): Research one page; PolicyPagesCheck section 8 (1,107
  assertions, the same 4 known reds). Slice 8 (b570aaf01): the opening one page, one preview of everything staged
  (CHECK 1 reproduced red on a 3-month city: the contribution card said the treasury pays $0, the pension card $176,
  together $104, cover 41%; headlines 0.00% and 0% against dials staged at 6.25% and 100%; the step read right on
  main's code, 0.28% not reproduced); OpeningPoliciesCheck 358 OK. Merged main at 0.9.275 (EDU3; Education.java and
  AllChecks.HARNESSES both sides kept). NewGameCheck no longer pokes the gone PolicyScreen.flagSeen.
- Slice 9 (46e5db508): History one page, the topics grouped down the side as presets (HistoryCheck section 9, 1,792 OK).
  Slice 10 (542d47c5b): Rankings a panel; Rankings.neighbours and Rankings.gap moved into the model (RankingsCheck
  section 23; RankingsCheck and FrameCheck green). Slice 11 (84c271d84): Construction one page, Pull down a sub-page,
  BuildingsStacks.payers(); new ConstructionPageCheck 152 OK, FrameCheck and ConstructionControlCheck green.
- Slice 12 (87daff5f1): Alerts, grouped, the order a choice, Letters and History tabs, the mail chip opening Letters;
  CHECK 4; AlertsCheck 411 OK (now a display harness), InboxCheck 90, FrameCheck 170, NeedsBarCheck green (its Food
  red was FrameBench.opensAs reading Frame.NARROW alone: it reads Frame.narrowPage() now). The dropped-down inbox
  list stays in the code (KeptBench's third panel and FollowBench use it; no click opens it) until the KeptCheck slice.
- Slice 13 (1556cff8f): the city: the marks, the ambers' chip, a mark's card in place, the strip's words and feet, the
  Building chip's queue; CHECK 5. AlertsCheck 511 OK, FrameCheck 174, NeedsBarCheck 189, ConstructionPageCheck 153.
  The merge's run (the laptop; UX22's dry run had the box) found two NEW reds: NewGameCheck 19 (three new view
  fields neither reset nor named) and DrawnEdgeCheck (the ambers' chip cut "childcare, people, ..."). Both mended: the
  fields named in NewGameCheck.WINDOWS, the chip's names whole (AlertRow.Names). With them went PolicyScreen's frame
  banner (now the hub, the areas and the old doors) and the orphaned page builders (BankRulesPane.build,
  HoldingsRulesPane.build: Credit's tracks and CentralDials draw those rules).
  The session restarted at about 18:30 with the slice's two hung AlertsCheck JVMs from 17:05 and 17:27 still up:
  ended by their own pids. Merged main at 0.9.277 (UXE1; 92a6d5e39: AllChecks' lists and CLAUDE.md's ui count, 108).
- Slice 14 (b8c9c8c9b): KeptCheck runs to its end on the redrawn pages: History one chart (14), its reshapings through the
  chart's picker (17), the line card's count-up (19), the picker's search the typed box (34, 35), the panels two (11,
  12), new section 108 (Alerts is kept); the pins, groupOpen, historyFilter, the inbox's dropped list and
  OpeningPolicies.PAGES gone with every caller. 2692dcd84: three of its reds were the pages': Pull down's staged page and
  the picker shared one Kept scope (42), Credit's rule lane wrote an equal new Insets every draw (92).
- Slice 15 (0c62a1b6c): Policy's and Research's KeptCheck sections on today's pages (77, 78, 95, 99-101); Research's
  in-reach chip and its muted words two scopes (a kept label carried its wrap, 95); FollowBench's Esc on a mark's card;
  Credit draws LE1's large-exposure limit, which no list of Credit's had (PolicyPagesCheck: 16 sliders of 17); Pieces'
  CardHead and chartCardHead and AlertsScreen.storyRow gone. KeptCheck 6,863 OK, 8 FAIL on the laptop: six HT1-H
  paper fixtures (the panel's Term and Linked, at month 6230 there; OK at 6492 in slice 14's run, Finances' paper,
  nothing of UX23's), 108's scroll and 101's payroll row, both restated since; ReplayCheck 273 OK, MoneyWordsCheck 59,
  AlertsCheck green; PolicyPagesCheck's only reds Money > The policy rate's (main's page, leaving with UX22).
- Merged main at 0.9.278 (UX20; dbf7670ca): the ladder is Education's After school now, so Wages is the floor alone.
- Merged main at 0.9.279 (UX22; b9fdfb3df). ee5107042: Money's policy rate and currency reform open UX22's The dials
  (Bank > Central bank, CentralDials.RATE and REFORM): open(MONEY, the rate's or reform's name or none), the hub's two
  needs, MOVED_RATE, the vitals' rate cell, the aim card's autopilot door; Finances, Government, Sectors and Summary
  open The dials directly. Slice 16 (001ff576f): ratePage and reformPage gone with every member only they used; the
  harnesses restated to The dials (KeptCheck's dials through holdDialOn, KeptTimingCheck's Policy page the currency
  page under the same budget, PolicyPagesCheck's names landing at their rows). PolicyPagesCheck's four known reds were
  Money > The policy rate's words over words: they went with the page. KeptCheck 102's drag on The dials: the staged set
  dropped before its draw (The dials share Policy's), and slice 19 found the rest (below).
- Merged main at 0.9.280 (UX21; d3931c34e). 6d5ed01f9: Zoning leaves Policy for the Land office: open(ZONING, page)
  opens ui.landScreen.openZoning(page) (the ground, the forest law on it, a zone's page), and so do the hub's zoning
  need (its words name the Land office) and MOVED_ZONING; Policy's draw has no Zoning branch; OLD_DOORS is Money's
  alone. Slice 16b (2e901792a): the harnesses restated to the office (PolicyBench.landAt, onTheLand; KeptCheck's zone
  dials on the office's Zoning tab through landZoningDial); PolicyPagesCheck 1086 OK, ZoningViewCheck, PanelPagesCheck
  green.
- Slice 17 (8df7f0b29): the map card and the lit card (mockups 15, 16), the dim (MapLit.DIM_ALPHA, in MapLit, not
  MapView: UXM1's), CHECK 3's row on Pull down; MapHooksCheck section 18, 22 since UXM1 merged (36 OK; 247 OK in all), ConstructionPageCheck
  156 OK, FrameCheck and NewGameCheck green. Its one red, MapHooksCheck 10, was slice 13's: AlertRow.compact unnamed
  in NewGameCheck.SHOWN (named now, with the window's fields set at each redraw).
- Slice 18 (1c2ec548d): Who pays, a promise's page and Pull down dock beside the panel (PageDock); PolicyPagesCheck 9,
  ConstructionPageCheck 8, KeptCheck 114. Merged main 0.9.280 with GCL1 (43a88cebb); the trace proved there (below).
- The named run (laptop; the box gating UXM1): UiSteadyCheck, FrameCheck, ZoningViewCheck, MapCheck, RankingsCheck,
  AlertsCheck, HistoryCheck, InboxCheck, ChartCheck, ReplayCheck, MoneyWordsCheck, StepsCheck, NeedsBarCheck,
  PolicyPagesCheck, FinancesPanelCheck, PanelPagesCheck, MoneyPagesCheck, DrawnEdgeCheck, PromisesFlowCheck green.
  Its reds of this batch, each mended (90a1f6d91, the NewGameCheck commit after it, 85896373c):
  - KeptCheck 78, the zone's two dials on the Land office: the Page's home forgets the office, which leaves the Zoning
    tab (LandScreen.forget), so the show drew Buy ground with no dial. KeptBench.landZoningHeld's home reopens the page.
  - OpeningPoliciesCheck "no card WHAT WORKERS PAY IN": a promise's page docks beside the panel since slice 18 and
    OpeningBench looked in the sheet alone; it looks in the dock too.
  - NewGameCheck 19: PolicyScreen.docking and ConstructionScreen.docking, true only inside a dock card's draw, named
    with the fields said and spent within one draw (first put in SHOWN, the map's list, which MapHooksCheck 10 refused).
  - The lit card cut two words in the young town ("the rest of the map d…", "Constructi…"): its line wraps under the
    title and the page's door keeps its width; MapHooksCheck 22 asserts every word on the three cards whole.
  - Slice 19: KeptCheck 102's drag shows the Bank tab through its real show (a release redraws the screen registered
    last, Build in the full run, so the next kept draw forgot the pool and the thumb read was the retired node's; a
    player's release is on the Bank tab). KeptCheck 114: the young town has nothing of the city's own to pull down,
    so the fixture stands ConstructionPageCheck's yards (a buy-out); and a real Kept fault, Pull down's find box
    refilled the picker outside a draw (its heading and "none standing" lines made outside the pool, 8 of 32 new after
    a month): the box's listener draws the page. The page under the staging card, 182 of 218 across the month, is
    content: the month finished the depot's site row and began a Boutique's.
  KeptCheck's other reds on the laptop: 71's two paper fixtures and 83's Household money pixels are main's on the
  laptop (UXM1's and NRD1's control); 63's fund fixture, 70's Government Overview pixels and three UX20 pages'
  scroll and node lines were judged on the rerun (The checks, below).
- Merged main 0.9.283 (UXM1, with NRD1 and DK1; 29cfad20c): MapHooksCheck's two section 18s, UXM1's 18 to 21 kept and
  this batch's renumbered 22; CLAUDE.md's interface 111 files.

## The calls (★ a design choice)

- HF1's new played path starts PolicyPagesCheck with a real Business Services
  borrowing ban and no EI claimant. Its controlled ban fixture now proves the
  actual inherited record before and after its scoped zero/one/two-ban cases.
  The subsidy reader finds the exact protection fragment after the real ban
  prefix (1 cannot match 11). The EI fixture causes native insured job loss,
  uses the actual UI Apply for a temporary positive promise, then restores the
  rate through the same UI; it restores the ring, proposal and books exactly
  and retains/asserts both truthful native decision records. PolicyBench's
  action lookup includes the dock and sends its existing native mouse events.
  Focused 450 assertions: green, seven intended failures under actual cleanup,
  wrong rendered-count and current/books-source mutations, restored green.
  KeptCheck 108's Alerts town gets the same pre-start window preferences as
  the other new fixtures. The two Services identity/scroll laws are unchanged;
  they are rechecked after the earlier renderer fault is removed.
- KeptCheck 63's remaining red was the fixture's incomplete law, not a trade
  caused by a screen: Agriculture's physical market shares and total shares
  both multiplied by 100,000, exposing a previously owned holding above
  `FundLedger.DUST`. Its ledger recorded only splits, no purchase, with no
  hand or automatic order outstanding. Stock splits preserve ownership
  interests ([SEC, Stock Splits](https://www.sec.gov/answers/stocksplit.htm)).
  The guard now reads all physical holdings, including dust, and accounts
  for native split factors; other security kinds keep the original membership
  law. Independent per-month ledger coverage and lifetime purchase counters
  catch buys despite a full ledger, same-month aggregation or currency-unit
  changes. No DUST, budget, kept-node, scroll, save or conservation check moves.
  A native consolidation and split cause the hide/reappear condition; actual
  unbooked-stake, unowned-purchase and same-month repeat-purchase mutations
  turn the guards red, and restoring them returns green.
- ★ Who pays' dock keeps each payer's name and rate together on its first
  line, the common-scale bar and amount on the next. The first true panel
  pictures exposed names squeezed below the old 88 px preference into word
  fragments (Construction, Industry, Agriculture). The dock and wide rows
  have separate Kept scopes. PolicyBench reads the name, amount and rate by
  semantic tags, retaining every figure assertion, and the new geometry
  guard measures each name's longest word in its actual font at both window
  widths, all four taxes and refunds. Its old-layout red and mended green
  await machine admission; no renderer or fit assertion is removed.
- ★ The picture walk starts Construction, Policy and Rankings in their panel
  forms and takes Policy's and Rankings' Wide forms separately. The first
  complete walk showed Construction's explicit Wide shot carrying into all
  later pages, so it missed the new panels and their docks. PagePictures now
  names those two forms explicitly; the branch's `branch3-*` sets are
  superseded by `branch4-*`. Main's `main3-*` before sets remain at 86e6984b5.
  The final walk also names Promises' The money explicitly, in the panel and
  Wide, and resets By whom for the other promise shots so the flow does not
  silently replace the list. The final branch sets are `branch5-*`.
- What a payslip loses is `TaxPolicy.payslipShare(null)` (the wage tax and the three premiums, 0.7.36): already one
  getter, so none added; the mail chip's count is `Inbox.unreadLetters()` (UX3): already there.
- ★ PromisesFlow's Students promise is the schools' staff and buildings plus the students' grants (PolicyPreview.Promises
  counts the grants a students' cost): a second treasury band, so the head is what the six promises cost.
- ★ A source that raised more than its promise cost (tuition against a school cost of $0, a premium past the pensions)
  pays the promise's cost; the rest is `pastCost()`, the treasury's revenue, named and not drawn.
- research.json's E10 "requires" text keeps "(a new good, Q16)": no screen prints `requires` (ResearchCheck alone reads it).
- ★ Policy goes into the panel through `Frame.policyPanel()`, a predicate beside Finances' `borrowing()` in
  `narrowPage()`, not through `Frame.NARROW`: the old doors' pages (Money until UX22 lands, Zoning until UX21) stay
  wide and unchanged, as today, since they have no narrow form and are leaving.
- ★ Who pays is a sub-page of Taxes (Policy › Taxes › Who pays) built as one Node; it docks beside the panel once
  UX22's PageDock is on main.
- ★ The research row of "what needs a decision" is red when something is in reach and nobody works at it, amber
  (the quiet line) when nothing is: a young town would otherwise open on a red row it cannot answer.
- ★ The hub's needs rows keep no "NEW the month first seen" marker (mockup 1 draws none): `PolicyScreen.flagSeen` went
  with the flag cards, and NewGameCheck's reset fixture no longer pokes it (the field is gone, so nothing is left to reset).
- ★ Credit draws the bank rules (BankRules' nine dials, each on a track with the bank's ratio ticked and its own target
  grey) and HO4's seven borrowers' rules; the holdings rules stay the central bank's (CentralDials draws them), and LP1's
  retention row is LP1's to add when it ships (LP1-R).
- ★ The opening's Esc starts the city as it stands (Skip's place); the sector chips show twelve and "+ N more".
- PolicyPreview gains `promisesCostUnder(g, p)` and `promisesRaisedUnder(g, p)`, read-only: the opening's head is a sum
  under a whole staged policy, so it is the model's, not the screen's.
- Rankings' gap to the place above and the places either side were screen helpers: they are `Rankings.gap(above, me)`
  and `Rankings.neighbours(table)` now, and RankingsCheck holds them to the arithmetic they replace.
- CHECK 2 (whose is the Construction Materials Plant?): a sector's site handed wholly to the foreign crews has every
  contract in `getAbroadContracts()` and none at home, so the tag's fallback named it the City's while
  `isCitysOwn()` (false with no home contract) drew it purple and "their order". Probed: a Retail site handed wholly
  abroad printed contracts [], abroad [Retail], the old tag [City]. `BuildingsStacks.payers()` (home then abroad,
  each once, read-only) is what the tag, the group and the colour read; `isCitySite()` keeps what the player may
  reorder. ★ The city's own site with the foreign crews alone ends the city's group, tagged City, no arrows.
- ★ Construction's Pull down is a sub-page (Build › Construction › Pull down) with its button on the path line
  beside Wide until UX22's PageDock; a pick replaces the list with today's staging card, Discard brings the list
  back; the list is whole (no "all ›" cut). The old tab names land: Timeline on the list, Demolish on Pull down.
- ★ The queue gauge runs to max(knee + BuildersShort.HALF_MONTHS, 1.2 × the farthest of the knee, the foreign
  crews' threshold and the queue); "their order" is the group's head, not repeated on each row.
- CHECK 4 (a figure heading an alert that its sentence is not about): five kinds printed the figure their steps are in
  beside a line about another. `Alerts.Reading` gains a `headline` (what `figure()` prints; "" for the value in its
  unit), set from getters, never read by a month: HIGHWAYS the share of through traffic on highways
  (`getThroughServed()`), PENSIONS and BUDGET the money short a month, DOLLAR_DEBT the debt owed, MONEY_LEAVING
  stopped by a fall the fall its reason names (`CapitalFlows.stopFall()`, read back from the saved reason's own words,
  whose two halves are now one constant pair: no save change, and the reason's text is the same). AlertsCheck 14
  holds value, holds, bad and the steps unchanged.
- CHECK 5's mail chip already counted `Inbox.unreadLetters()`: its 2 was two settled letters not yet opened.
- ★ Alerts' groups are `Alerts.Group` (people, services, the ground, the money, the business, then the game's), one per
  kind by `Alerts.groupOf`, the mockup's heads, not the 31 pages; three `Alerts.Page` values join the enum's end for
  the heads' links (SERVICES, INFRASTRUCTURE, SECTORS; no page is saved by its ordinal). The History sentence sits
  under the time line, above the bar's card, as the mockup draws it.
- CHECK 5 (a), the strip's trust 29% beside the alert's 30%: one getter (`getCredibility()`) written two ways, the
  strip's `Money.trust` flooring it and the alert's share words rounding it. Both floor now (`Alerts.trustWords`, which
  `Money.trust` calls), so a trust of 49.6% never reads "50%" beside a line that says it is under half.
- CHECK 5 (b), a place label under the alert marks: `MapView`'s trade-arrow names and the nations' labels sat about
  56 px down, inside the row's band; they stand below `MapView.ROW_BAND_PX` now.
- ★ Every red alert is a mark with its figure, with no "+N". Where the row is short of room the ambers' chip drops its
  names first, then the reds go compact (the figure alone on the alert's colour, the title in the tooltip and the card):
  16 reds beside the panel at 1536 x 864 fit that way. The ambers' short names ("the highway", "idle", "owed") are
  `AlertRow.shortName`'s, the mockup's words.
- ★ A mark's card opens on a click and closes on a second click, Esc (through `Frame.escape`) or a click on the map;
  the hover card went (a tooltip with the title); a right click still puts a mark away, as before.
- ★ The Building chip says the queue ("· 14 mo") and Construction's QUEUE and its gauge's marker read the same
  `BuildingManager.monthsQueued()` (what the price of a point and the foreign crews' threshold are priced by;
  "stalled" where `foreignTradeOn()` is false). The page's old figure, everything owed on site over the output at every
  post, counted the foreign crews' book, so it read apart from the price's. The chip's months keep a least width
  ("· 99 mo") so the strip's right end does not move with a digit.
- ★ The strip's foot under a figure an open alert is about is 2 px always taken (clear where none is), so the strip's
  height never moves; the treasury's state word is the first alert about it, red before amber.
- NewGameCheck 19: `PolicyScreen.whoTax` (the tax Who pays shows) is named with the pages a tab was left on;
  `PolicyScreen.promisesView` (by whom or the money) and `AlertsScreen.order` (by page, by age, worst first) with what
  a view shows: each is the player's choice of view, kept for the session as its neighbours are, none a city's.
- ★ The ambers' chip gives way a whole name at a time, the rest "and N more" ("childcare, people and 2 more"), never
  a cut word (UXE1's DrawnEdgeCheck) and never "+N" (AlertsCheck: nothing on the row says one); short of room for
  even one name, the names go and the count stays. `AlertRow.Names` measures each try with the label's own font.
- `BankRulesPane.build` and `HoldingsRulesPane.build` (Policy › Credit's and Money's old pages of rules as cards)
  were left with no caller by slices 5 and 12: removed; each class keeps the one member still read (the Ladder knob,
  the financing line).
- KeptCheck restated, not loosened, where its page went: History holds one chart (the two small pins went with mockup
  8), its typed box is the chart picker's search, and its count-up is the open line card's figure (the pins' was);
  the panels are two (the dropped inbox list no click opens since slice 12); section 108 (new) holds Alerts' Open tab
  and Letters across a month, the Open tab's scroll at its place or at the page's end where the month shortened it.
  The floor's payroll row's (i) is a popover, in no signature: 101 holds the row's figure, the payroll with the
  research posts in it, against the care and schools' alone.
- Two KeptCheck reds were the pages' own Kept faults, the same shape: two states of a page drawing in one scope, so a
  node one kept carried its style into the other (Pull down's staged card took the picker list's card style; Research's
  in-reach chip lent its no-wrap to the muted words). Each state has its own scope now.
- ★ Credit draws LE1's large-exposure limit among the rules ON THE BANK: it caps what one borrower group may owe
  against the bank's own capital (Basel's large exposures), a rule on the bank's book, not on a borrower's terms. Every
  BankRules.Dial is in one of Credit's three lists, and PolicyPagesCheck counts a slider for each.
- FollowBench's "Esc with the inbox's list down" is "Esc with a mark's card open" (kept, reaches the game's handler,
  the card put away, the screen unchanged); `AlertRow.openFirstCardForCheck` is a bench's press, and the replay city
  is given the power alert where it has no red.
- PagePictures keeps "opening-the-page" (the opening unstaged) by name, so the pictures after it do not renumber.
- Left: `GamePrefs.DEFAULT_PINNED_*` and `getPinnedRight`, the pins' preference keys, read by nothing now; kept: the
  preferences file's keys are GamePrefs', not an interface batch's to retire.
- ★ After UX20 the ladder's old door (Policy > Wages > The ladder) lands on the floor, whose line "What every course
  pays against its cost, the ladder, is Education's, After school" is the door to Services > Education > After school.
- ★ The currency's anchor cards stay on Policy > Money > The currency, the one old door left: UX22's The dials draw
  the rate, its rule, the target, how strict, the holdings, the advances, the currency's five ways and the reform, but
  nothing there sets the peg, band or par, who buys at the strong edge, what the dial aims at or the deal, and neither
  UX22's brief nor UX23's moves them. A queued row (the ship file's) moves them to The dials; until then The dials'
  currency card opens this page, and Frame.policyPanel keeps it wide, as today.
- UX21's ZoningScreen host seam: the office's own ZoningScreen stages on Policy's one proposal; Policy's instance
  (PolicyScreen.zoning) is read now only for its names of zones (BuildScreen, Frame, ZoningViewCheck): left as UX21
  laid it, its seam to retire, not this batch's.
- Forestry's line for a city with no forest zone names the Land office's Zoning (a sentence the model hands the
  screen; the trace's CSVs carry figures, not words: the trace proof covers it).
- ★ The map card's investors' lead is how the sector runs as the sector list reads it (SectorsView.rows' plant): the
  shops' share handed over, the landlords' homes let, else the plant's rate and the throttle under
  SectorsView.GATE_SAID in SectorFlow.THROTTLES' word. The brief's runningCell and handedCell went with UX21's sector
  page, and its banner line too; the builders' queue (ConstructionScreen.queueMonths, Construction's own) is the one
  line under the books' figures.
- CHECK 3: Pull down's row says "17 of 18 can go: the last one builds" (or the port's linking words) from read-only
  Game.standingToDemolish and demolishHeldBack, the reason demolishable() already keeps. ConstructionPageCheck's young
  town stood five depots, so nothing was held back there: its fixture scraps all but four yards' worth to cause it.

## The checks

Pre-review source 59ebb60af includes CBAC1 main ed9b03600; the picture-prune follow-ups
changed records only, before the review mends above. Fast is green with Stale 0 firm. Seven short native
checks pass, common judge 0, 1,911 seconds, zero technical faults: Prize
283/283, Policy 1,278/1,278, MapHooks, ConstructionPage, UiSteady, Frame and
OpeningPolicies. JDK 21.0.4 uses GCL1's retry-allocation flag 100. Each laptop
JVM starts alone with a fresh committed-memory reading below 80%.

Kept runs on the box: wrapper/common judge 3, raw assertion exit 2, exactly
the two KSV1 Services failures quoted in [the final receipt](UX23/current-checks.txt).
Its renderer/startup faults are zero. The combined named-eight common judge
returns 3 with no new red. The fund split guard is green and stays strict.

Fresh box hard timing returns 3: exact 18 harnesses, 201 TSV rows, 15/18 green,
no new red. SaveSlot is 33.5904 ms against 25; Map's two printed clocks are
536.214 and 577.224 ms against 500; existing PlanCheck PW2-B is known. All
laws and budgets remain unchanged. Receipts are
`target/ux23-post-cbac-{fast,native7,kept-box,named,timing}-checks`.
The nightly interrupted the first fresh box attempt; final placement was
serial native non-timing checks, box Kept/trace and box hard timing, as the
orchestrator directed. Admitted work was allowed to finish after the 03:07
clarification; all final receipts are complete, and no owned job remains.

Pre-CBAC1 source 831d1d18e, main d76c762e4: the eight-name box run took 863 seconds.
PolicyPagesCheck is 1,278/1,278; PrizeCheck 283/283. MapHooksCheck,
ConstructionPageCheck, UiSteadyCheck, FrameCheck and OpeningPoliciesCheck
are green. KeptCheck's only two failures are the matched main benchmark
defects queued as KSV1; its renderer is clean, and the fund split guard is green.
[Native-state controls](UX23/services-controls.txt) and
[all 112 normalized diagnostic rows](UX23/services-112-normalized.txt) are kept.
Reload does not reproduce every original severity decimal, a documented limit;
both compared replays use the same five-file scratch input and reproduce the
same failures and geometry. No Services assertion or pixel allowance changed.

Hard timing ran the exact 18 harnesses in 542 seconds: 15 green, existing
PlanCheck PW2-B, SaveSlot's FS3 clock and Map's two MSC1 workloads.
KeptTimingCheck is green (175 seconds). Quiet hard main/branch controls
reproduce every new timing miss with one distinct process cwd throughout;
these are not attributed to load. [The timings and controls](UX23/timing-controls.txt)
retain their unchanged 25 ms and 500 ms budgets. The two Map rows deliberately
have the same match text because the harness prints the same label for both
native workloads; each is recorded separately and MSC1 requires distinct labels.

The common judge, using the provisional ship file's exact known-red rows,
returns **3 (known-only)** for both the eight-name run and hard timing.
Original logs are unchanged; copies and judgement outputs are
`target/ux23-final-{named,timing}` and `target/ux23-judge-{named,timing}`.
KSV1 and MSC1 are new queued follow-ups; FS5 and FS6 have shipped and are not reused.
The publisher inserts the ship file's Queued rows before `### UI`.

## Pictures

All four final native Windows PagePictures walks are complete: main
ed9b03600 before and tested UX23 source 59ebb60af after (equivalent to
85eae69dd after the image-only history rewrite). At 1920 ? 1080,
young `playtest 115 0` draws month 117; big `playtest 2400 1` draws month 2406.
Main has 45 pages per city plus one/two whole-scroll companions; UX23 has 60
plus zero/one. Policy/Rankings include panel and Wide; Who pays and Pull down
their docks; Promises? money its panel and Wide forms.

All 214 original PNGs are copied, hash-verified and kept in BOTH archives:

- `C:\Users\Jerus\Documents\Civic Ledger\trailer-pictures\UX23`
- `C:\Users\Jerus\AppData\Local\Temp\cbs-kept-UX23\pictures`

The full comparison index remains in each archive. [The repository index](UX23/README.md)
keeps nine representative before/after pairs, 18 original PNGs totalling 4.440 MiB.
[The receipt](UX23/final-picture-receipt.txt) names EVERY original file and
its SHA256; [the MD5 list](UX23/md5.tsv) also covers the complete archive.
All four native walks exit 0, with zero exception/failure/renderer-error tokens.
All 214 CRCs/IEND chunks pass; 210 ordinary shots are 1920 ? 1080. The retained
currency door is always wide, so its standard/Wide archive shots intentionally
match. Full-resolution inspection covered the city, hub, Taxes/Who pays,
Credit, Promises and its flow, Research, History, Rankings, Construction/Pull
down, map cards/lit panel and the opening. Payer names remain whole.

? At 04:39 the orchestrator required the 47 MiB full set outside Git so every
fresh gate clone stays small. Only unpushed history after aa12ba2da was
rewritten. Before updating these archive records, comparison against old
c806e0bd9 showed exactly 196 deleted PNG paths and no other tree difference.
The entire source tree remains `eaa357705ede75be8952178d70a8e4c322e0edd1`;
origin/main and aa12ba2da retain their ids and remain ancestors. No other UX23
picture blob is reachable from the branch; 18 current originals remain.
[The proof](UX23/picture-history-prune.txt) records the old/new heads and source
mapping. The completed checks apply to identical code; no new JVM is owed.
The pre-prune bundle is outside the repository in the kept-run folder.

Native picture9 sets are the trailer record; picture8 receipts are history.
Box picture7 sets were rejected despite exit 0, as recorded below.

### Finding: box PagePictures renderer faults (PPF1)

The rejected picture7 logs contain 817 Monocle `BufferOverflowException`
occurrences: main young/big 195/168, branch young/big 236/218; 90 are
thread-headlined `Framebuffer.composePixels`, 727 `UploadingPainter`. All
four walks return 0 and write all 214 PNGs, and each logs another painter
failure after its final picture-count line. The requested page families are
Policy, History, Rankings, city, Alerts, Construction, map, opening and home
at drawn months 117/2406. There are no per-page markers or file names in the
logs; individual failures cannot be assigned to particular screens honestly.
[Counts, line bounds, source paths and SHA256s](UX23/picture-box-finding.tsv)
are kept. The orchestrator asked that this be named; PPF1 is queued in the
ship file for per-page accounting, render completion and diagnosis. No
exceptions are suppressed and these images are excluded from the trailer.

## For the manual

Not this batch's to edit (the manual changes at a milestone or at Jerus's word); what its pages now say:
- **Policy** opens beside the map, in the panel: on top what needs a decision (each crisis Policy can answer, red or
  amber, with the door that answers it), the five areas as tiles, and the latest three decisions. Laid wide by Wide.
- **Taxes** is one page: the take, the budget and what a payslip loses on top; a refund as the alarm; the three income
  rates one dial (unlink it to set each); property apart; fuel duty, port dues and capital gains as rows that open
  their pages. **Who pays** docks beside the panel: one list by a switch for profit, sales, wage and property, the
  payers sorted, the refunds apart in red; paid, refunded and net reconcile.
- **Wages** is the floor: who it reaches first, the floor a knob on the line of the wages that judge it, what it pays
  for, the nations below. The ladder of courses is Education's, After school.
- **Credit** (new): where the bank stands and the rule that binds it; each bank rule on a track with the law's knob,
  the bank today ticked and its own target grey; the borrowers' rules beside them.
- **Promises** is one list by whom (the hungry, seniors, the out of work, sectors, the sick, students), worst first:
  how they are doing, the dial that keeps the promise, its cost; a row docks its page beside the panel, how they are
  doing first. Its switch, By whom · The money, shows the promises' money as a flow from where it comes from.
- **Research** is one page. **The policy rate, the currency's ways and the reform** are the central bank's (Bank ›
  The dials); the peg, band or par and the deal are still Policy › Money › The currency. **Zoning and the forest law**
  are the Land office's.
- **History** is one chart with its picker, the topics grouped down the side. **Rankings** is a panel: the rank card,
  the place above with what it takes to pass it, the place below, the six measures as tiles.
- **The city**: each alert mark carries its figure, reds in the needs' order; the ambers one chip. **Alerts**: the
  counts and the oldest on top, the rows grouped, the order a choice; Letters and History tabs; the mail chip opens
  Letters.
- **Construction**: the builders on top, the queue its own gauge with the two points where a point's price rises and
  the foreign crews come; Sites and Timeline one list, the city's own first in the order they are served. **Pull
  down** docks beside the panel: the kinds by count ("17 of 18 can go: the last one builds" where the model keeps one),
  a pick staged until Demolish.
- **The map card**: what the building does in one figure, its staff, its cost, the need it serves; its page, Light it
  and, for the city's own, Pull down. An investors' building: how its sector runs and what cuts it most, what the sector
  kept, its account and what it owes; its sector's page, Its statement, Light all. **Lit**, the rest of the map dims and
  the lit card lists each kind with its share; a kind's box lights it alone.
- **The opening** is one page under what the city starts paying, one preview of everything staged.

## The trace

Final CBAC1-model proof: main ed9b03600 against merged branch source
59ebb60af, both registered LongPlaytest runs on the box, both exit 0
(348/354 seconds). All eight MD5s match: seven files have 2,405 lines,
borrow has 31. [The final hashes and provenance](UX23/trace-comparison.txt)
are kept; raw receipts are `target/ux23-{main,branch}9-checks` and
`%TEMP%/ux23-trace/{main,branch}9-*.csv`. No ensemble is owed.

The identical temporary flag-only probe in each isolated worktree adds the
child JVM's trace-output path in AllChecks.command. No simulation source or
check law changes. Both runs use the same box platform for a literal byte
comparison; no newline normalization is applied. The returned CSV artifacts
are unmodified. No probe code is in this branch.

The preceding HF1-model pair, main 102e9d5de and branch f5dfcec8d, also exits
0 and matches all eight files (346/342 seconds, seven 2,405-line files and
31 borrow lines). [That proof](UX23/trace-0.9.284.txt) is retained separately,
as is the [0.9.283 proof](UX23/trace-0.9.283.txt). Later interface merges do
not make this UI batch owe an 80.

Re-proved on the merged 0.9.283 model by UX23cx: fresh `branch3-*` against
main 86e6984b5's retained `main2-*` (not the interrupted `branch2-*`). All
eight files are byte-identical by MD5: bank, bonds, build, house, labour,
month and pop have 2,405 lines each; borrow has 28. The branch ran through
`batch-check.sh --here LongPlaytest`, 2,019.5 seconds, exit 3: only main's
CL7 finding, industry farther out than homes at month 2400. The body ends
"All checks passed." The code is aa12ba2da's model, unchanged by f92483dc1's
two window-fixture preferences. [Those earlier hashes](UX23/trace-0.9.283.txt) are
kept with the pictures; the local wrapper log is `target/ux23-trace3-check.log`
and its suite is `target/ux23-trace3-suite.txt`. No ensemble is owed.

The playtest's trace, unchanged: LongPlaytest (2,400 months, -Dplaytest.trace, on the laptop) on main 58fc408b7
(0.9.280 with GCL1, from a spare worktree, cl-UX23-main) and on this branch at 43a88cebb (that main merged, slice 18
the last of the model-touching code; run from a copy of its classes): all eight files byte-identical by md5 - bank,
bonds, build, house, labour, month, pop (2,405 lines each) and borrow (32); both runs exit 0, all checks passed. The
model code this batch touches only reads (PromisesFlow, PolicyPreview's two sums, Rankings.gap and neighbours,
BuildingsStacks.payers, Alerts.Reading's headline, BuildingManager.monthsQueued, SalesTaxLedger's two totals,
DecisionLog.latest, MapBuildings.served and Lit's share and only, Game.standingToDemolish and demolishHeldBack) and
Forestry's one sentence: no 80 is owed. NRD1 (0.9.281, merged after) kept its own trace byte-identical.
