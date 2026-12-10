# GSS1 - a kept page's scroll holds when a month turns (notes)

Builder: GSS1 (Claude, headless, started by the orchestrator 2026-12-09). Branch `batch/GSS1`.
The requirement: QUEUE.md's GSS1 row, UX22's finding (`docs/queue/UX22-notes.md`, item 8), and the three
known-reds rows that name GSS1, bundled:

- KeptCheck, Government in the panel, Spending, scrolled to the middle: month 5898 on UX22's path, 194.0 -> 197.0 px;
- the same page with every fold and line open: month 7117 of PW8's today city, 42.0 -> 93.0 px;
- Lending wide, the families' two books, scrolled to the foot: month 7384 of PW8's box city, 1542.0 -> 1553.0 px.

## The cause: not something unheld above a middle place, but the foot

The brief's reading was that something above a middle place grows and the scroll is not held against it. A
probe (a scratch class, `target/gss1-probe/`, not committed) held four forms of these pages across 2,000 months
of KeptCheck's own Danzik, a trial a month, on main's tree, and recorded every figure Kept and KeptCheck read:

- **No middle place moved.** Government's Spending page at vvalue .5, folds shut or open, held its pixel in every
  trial: Kept.Places' pixel hold does what its header says there.
- **Every move was a place at the foot.** Kept.Places put a place at the top back at the top and a place at the
  foot back at the foot ("a list that follows its end still follows it"): vvalue 1 after the draw, whatever grew.
  So whatever grew anywhere above the window moved KeptCheck's pixel:
  - Lending in the panel (through the Bank's real show path), month 630: "Homes sold in default this month",
    24 px, came at y 1855, above the place (2049): 2049 -> 2073 px.
  - Lending wide, month 607: the head over the scroller grew 4 px (a note wrapped), the window shrank 664 -> 660 px,
    the content did not change: 1476 -> 1480 px. PW8's 1542 -> 1553 is this, 11 px.
  - Government, Spending, every fold open, month 2027: 28 -> 63 px. The place was put at the middle (.5), an
    earlier month shrank the page so far that the place was clamped to its foot, and from then on Kept took it for
    a foot place: when a 51 px card ("Interest to the central bank") came back and a 16 px sentence went, the page
    followed its foot. PW8's 42 -> 93 px is 51 px: the same card.
  - Government, Spending, folds shut (UX22's 194 -> 197): not met in the probe's 2,000 trials. It is the same
    class by every figure the record keeps (a place at .5 of a page whose folds come and go, 3 px), and the mend
    below covers both of its ways (a clamped middle place, and the head over the scroller); its line is the proof.
- **KeptCheck's Lending section measured a bare scroller.** Its months redraw with `bench.drawKept(Page)`, which
  draws the page alone, with no Kept.Places hold: on that path no screen code holds anything. The Bank's real
  show path (`KeptBench.showBank`, `UserInterface.keepMenu`) does hold, as Government's months already did since
  MA2 (`ux20GovernmentDraw`).

So two of the three are proven to one shared cause in Kept (the foot rule, and a clamped middle place becoming a
foot place), plus the harness's Lending path: Lending wide's head (month 607, PW8's 7384) and Spending's card on a
clamped place (month 2027, PW8's 7117). The third, 5898, was never reproduced: it is this cause by class only, and
its line is green on today's box city only because the page there fits its window (REV-GSS1). Mended once, in
`Kept.Places`, as the brief's "one shared cause" branch asks.

## What changed

`ui/Kept.java`, class `Places` (UI-wide: every kept page's scroller, and ToastRoom's foot padding through
`Places.across`):

- **The foot is a pixel too.** A place at the foot keeps its pixel, as a middle place always did. It follows only
  what grew *under the words at the window's top*: at the draw it marks the first eight words in view (a label's
  text, a lone Text's), each with its distance from the content's foot (`mark`); after the layout it finds the same
  words and moves the place by what grew between them and the foot (`grownUnder`), and where that reaches the new
  foot it stands at the foot. So a row that comes in view, or the toast's room under the page (ToastCheck,
  FrameCheck 13), still keeps a page at its foot; a row above the window, or a head over the scroller that grows,
  leaves the pixel where it was.
- **A clamped middle place stays a middle place.** When the hold puts a middle place at the foot because the page
  is now too short for it, the scroller is marked `CLAMPED`; the next kept draw takes it as a middle place (its
  pixel), not a foot place, until the scroller is moved by any other hand (a vvalue listener drops the mark).
  Only a kept draw (`Places.of`) reads the mark; a toast's `across` hold is not a month and keeps the foot law.
- **The foot is put back after the content is laid out.** The size event fires before the content's children have
  their new positions, so the marked words would be measured at their old places: a listener on the content's
  `needsLayout` puts the foot place again once it falls false (the layout done), and `close()` takes it off.

`KeptCheck.java`:

- `homesMonths` takes the redraw to use; `homesOnLending` (Lending wide, the families' two books) now redraws
  through the Bank's real show path (`bankDraw`, MA2's `ux20GovernmentDraw` way, both through `realDraw`), so its
  line measures what a player's scroller does, not a bare one.
- A new section, `footPlaceProof`, GSS1's caused coverage, every case red on main's Kept and green here, held to
  KeptCheck's own law (1.5 px), never loosened:
  1. the Revenue page in the panel at its foot, the Business tax row (51 px) made to come above the window;
  2. the same, the head over the scroller made `GSS1_HEAD_PX` (9 px) taller after the month's draw;
  3. a middle place the row's going clamps to the foot, the row coming back in view;
  4. the other side: a page put at its foot by hand, the same row coming in view, stays at its foot
     (MA2's bottom intent and FrameCheck 13's law);
  5. Lending wide at its foot through the Bank's real show path, its head 9 px taller.
- `-Dkeptcheck.gss1Only=true` runs governmentPlaceProof and footPlaceProof alone (about two minutes), for a
  builder probing Kept.Places; the normal run takes both in their place.

## The calls taken

- ★1 **Built to the cause, not to the brief's reading.** The brief expected a middle place left unheld against
  something growing above it; the probe found every move at the foot, and the harness's Lending path unheld. The
  brief says to build to the cause and say so: this is it. Recommendation taken: mend once in Kept.Places.
- ★2 **The pixel at the foot, not anchoring.** The brief's sentence "hold the scroll by anchoring to the node in
  view" and KeptCheck's law disagree at the foot: the law is the pixel (`offset = vvalue x travel`, 1.5 px), and
  the brief forbids loosening it. An anchor (the browser's way, CSS scroll anchoring) keeps the words in view still
  and moves the pixel by what grew above them, so it would keep two of the three lines red. So the foot keeps the
  pixel, as the middle always has, and follows only what grows under the words in view. **What the eye sees
  changes, and not only for the better** (see "What a player sees"): at the foot a row that comes above the window
  now slides the rows in view down by its height, as it always did at the middle; before, at the foot, they stood
  still. **And the cost lasts** (REV-GSS1): once a row has grown above the window, the place is no longer at the
  foot (vmax), so from the next month it is a middle place: it no longer follows a row that comes in view, nor the
  toasts' room, and a page the player parked at its foot leaves it at the first monthly alert that comes above the
  window (People's "Outbreak", 68 px, ★7), which main's never did. The eye's law would be anchoring at the top, the
  middle and the foot alike; it needs KeptCheck's scroll law (`scrollLost`), MA2's bottom intent, FrameCheck 13 and
  cases 1 and 4 here restated together: that is **KAN1**, queued by the orchestrator (99eb65603, the UI table), not
  this batch's. The orchestrator's call (2026-12-09): keep KeptCheck's pixel law at the foot as built, consistent
  with the middle. Against reality: this foot law (follow what grows under the words at the window's top, hold
  against what grows above them) is neither a browser's scroll anchoring, which is the reverse (it follows what grows
  above the anchor and holds against what grows under it), nor a log's stick-to-bottom, which was main's. It is a
  stopgap that greens the reds under the law as it stands, until KAN1.
- ★3 **Words, not nodes, as the marks.** The first mend marked the node at the window's top and measured it after
  the draw; case 1 stayed red (315 -> 366 px), because Kept hands last month's nodes back by position within a
  scope, so the node at the window's top can be showing another row after the draw. Text with its distance from
  the foot is what the player reads, and survives that. Eight words, matched in order, the nearest of equal text.
  A known weakness (REV-GSS1): of the words that match a mark, `grownUnder` (`Kept.java:1306`) and FrameBench's
  `under` (`FrameBench.java:255`) take the one nearest no growth, so a mark repeated within a row's height under it
  (a "$0", a dash) can under-follow a row that grows in view. Its hardening is KAN1's.
- ★4 **The clamped mark is for kept draws only.** A toast's `across` hold is not a month: a page clamped to its
  foot and then given the toast's room should follow its foot (ToastCheck asks vvalue == 1 exactly).
- ★5 **Lending's months through the real show path.** On `drawKept(Page)` no hold is armed, so the line on main
  measured the JavaFX skin's own pixel keeping, not Kept's. MA2 moved Government's months to the real path for
  the same reason (its ★16); Lending follows.
- ★6 **Versioned.** A player sees the difference: a page at its foot keeps its place in pixels as a middle place
  does (what grows above the window, or a head that grows, no longer carries the page with it to the new foot), and
  a middle place no longer turns into a foot place after a month that shrank the page. `0.9.310`.
- ★7 **FrameCheck 13's foot lines restated to the foot's law.** The laptop's 21 found FrameCheck red on this tree:
  "...and when the month grows it a frame after its draw (311.2 px of 311.2, then 551.2 px of 619.2)". A scratch dump
  of the page (`target/gss1-frame/`) showed why: that month the city's own People page gained an alert row,
  "Outbreak" (56 px and its spacing, 68 px), at y 170, far above the window (the place at 311); the fixture's
  240 px went under the page's foot. The place followed the 240 and held against the 68, which is this batch's law
  and KeptCheck's (case 1), where FrameCheck asked the foot of both. The fixture's own condition is the growth at the
  foot; the alert row is the city's, incidental. So both of its foot lines (the month's and the late month's) now go
  through one helper, `footFollows`: the place follows exactly what grew under the words at the window's top
  (FrameBench's new `wordsAtTop` and `under`, measured apart from Kept's marks), to `STILL_PX`; the growth under
  them is at least `FOOT_GROW_PX`; and where nothing grew above the window, the page stands at its foot, as before.
  No tolerance moved; the law changed only where something grew above the window. This is the eye's loss of ★2 made
  concrete: a stopgap law, neither anchoring nor main's stick-to-bottom, which KAN1 restates with the eye's law.

## The checks

- Red on main, green here: main's Kept with this KeptCheck (`-Dkeptcheck.gss1Only=true`), every fixture premise
  OK, the four GSS1 lines FAIL: 315.0 -> 366.0 px (case 1), 366.0 -> 375.0 px (case 2), 10.0 -> 61.0 px (case 3),
  1256.0 -> 1265.0 px (case 5); the by-hand foot control (case 4) OK on both. On this branch all OK (315 -> 315,
  366 -> 366, 10 -> 10, the hand-put foot 61 of 61, Lending 1256 -> 1256), with MA2's governmentPlaceProof's six
  "place follows its original intent" lines OK beside them (its bottom row appearing: 37 -> 88, expected 88).
  "KeptCheck: caused GSS1 fixtures ALL OK".
- `./batch-check.sh --fast` on the merged tree (main 15f0a02f3): exit 0, compile OK, stale 0 firm findings; the
  maps regenerated and committed.
- `sh tools/pick.sh origin/main HEAD`: 24 of 317 (not ALL), "read by no harness: Kept.java", review "not needed -
  no money, saves or threading in the diff"; Kept.Places is UI-wide, so a stranger's review all the same (the
  orchestrator's GO).
- The box was reserved by KBM1 when the orchestrator's GO came (a reservation is exclusive): the pick's 21 that pull
  no long rider ran on the laptop one JVM at a time (`--here`, `-Dcbs.parallel=1`); KeptCheck, BankCheck (with
  CentralBankCheck and YoungBankCheck, by substring) and MapCheck (with BridgeMapCheck) on the box after.
- Case 5's premise reads "the window at least `GSS1_HEAD_PX` shorter", not "within 1 px of it": the picture run
  (below) took a snapshot of the scene before the Bank's redraw, and that snapshot's own layout made Lending wide's
  head 4 px taller (the window 13 px shorter, not 9); the line under it held the pixel all the same (1256 -> 1256 px;
  main's Kept 1256 -> 1269). A wrapped note in that head settling a pass late is the probe's month 607 (4 px) too.
- The laptop's 21 (`--here`, one JVM at a time, 2026-12-09): 19 green; FrameCheck red, mended by ★7; SankeyCheck red
  on "...kept and fresh pixels are identical after each transition", not this batch's: PW8's notes record the same
  line red on the laptop on main and green on the box, and its pane is drawn through `Kept.draw` alone, no scroller,
  no `Kept.Places` (KeptBench.sankeyTagOwnership).
- The box (`batch/GSS1-box`, a spare worktree at 7b1fed1ab, reserved GSS1-box, released when it ended): KeptCheck,
  BankCheck, CentralBankCheck, YoungBankCheck, MapCheck, BridgeMapCheck, UiSteadyCheck: "suite OK - 7 harnesses",
  1204 s. KeptCheck's GSS1 lines: Government in the panel, Spending, "4 of 4, the page fits the window" (on the box
  today the page is shorter than its window, so the line holds without a scroll: the caused section is the proof),
  every fold and line open "4 of 4, scrolled to the middle", Lending wide, the families' two books, "4 of 4, at the
  foot"; the GSS1 section's five cases all OK (315 -> 315, 366 -> 366, 10 -> 10, Lending 1256 -> 1256, its window 9 px
  shorter).

## What a player sees

- A page scrolled part way down and left there while the months run: unchanged, held to its pixel as before.
- A page scrolled part way down that a month shrinks under the place (a fold or row gone, so the place is past the
  new foot): it stands at the foot, as before; the month after, when the page grows back in view, the place stays
  where it was, and the row comes in under it. Before, the place had become a foot place and the page followed the
  foot: the rows in view jumped up by what came back.
- A page at its foot when something in view grows, or a toast takes its room: it stays at its foot, as before, but
  only until the first month that grows something above the window (the last point).
- A page at its foot when the head over it grows a line (a note that wraps): the page keeps its pixel and the last
  line of the page goes under the window's foot; before, the page followed the foot and the head ate its top.
- A page at its foot when a row comes ABOVE the window (Lending's "Homes sold in default this month"): the rows in
  view slide down by the row's height, as they always did at the middle; before, they stood still at the foot.
  And the page is no longer at its foot, so from the next month it keeps its place as a middle place: a row coming
  in view or a toast's room no longer carries it to the foot. A page parked at its foot leaves it at the first
  monthly alert that comes above the window (People's "Outbreak", 68 px), which main's never did. This is where the
  eye loses, and it lasts (★2); KAN1 is its mend.

## The pictures

`Documents\Civic Ledger\trailer-pictures\GSS1\`: `before-main\` is main 15f0a02f3 (a spare worktree,
`cl-GSS1-main`) with this batch's KeptCheck laid over it, `after-gss1\` this branch; the same fixture,
`-Dkeptcheck.gss1Only=true`, a scene snapshot (the panel's scene, 1456 px wide) before and after each month:

- `1-revenue-foot-row-above-1-before` / `-2-after`: the Revenue page in the panel at its foot, the Business tax row
  (51 px) comes above the window. Main: 315 -> 366 px, the rows in view still. GSS1: 315 -> 315 px, they slide
  down 51 px and the foot's links go under the window (the eye's loss, ★2).
- `3-revenue-middle-1-put` / `-2-shrank-to-foot` / `-3-grew-back`: a middle place (56 px) the row's going clamps
  to the foot (10 px); the row comes back in view. Main: 10 -> 61 px (the page follows the foot). GSS1: 10 -> 10 px.
- `5-lending-wide-foot-1-before` / `-2-after`: Lending wide at its foot, its head taller (13 px, see above).
  Main: 1256 -> 1269 px. GSS1: 1256 -> 1256 px.

No trailer shot in these: a scroll that holds is a figure, not a picture; the pairs are the record.

## For the manual

Not this batch's. If a page's behaviour across months is written up: a page keeps its place, in pixels, when the
month turns, at its top, its middle and its foot; at its foot it follows what grows in view, and a toast's room.
- After ★7 (509ff0cc2): FrameCheck on the laptop all OK (the month's foot: 379.2 -> 619.2 of 619.2, 240 px under,
  0 above; the late month's: 311.2 -> 551.2 of 619.2, 240 px under, 68 above). `--fast` exit 0, stale 0 firm. The pick
  grew to 34 of 318 with FrameBench in the diff; its ten new names (AlertsCheck, ConstructionPageCheck,
  DrawnEdgeCheck, FinancesPanelCheck, FundingPageCheck, MapHooksCheck, NeedsBarCheck, PanelPagesCheck,
  PolicyPagesCheck, RankingsCheck), FrameBench's readers, which its two new methods do not change: laptop, one at a
  time, "suite OK - 10 harnesses". FrameCheck and SankeyCheck not yet on the box (LP1's dry run held it).

## The review

REV-GSS1 (Claude, a stranger's review, 2026-12-09; its text is the orchestrator's `night/rev-GSS1-1.txt`): SHIP, no
P1. Four mends, all in the notes and the ship file, no code: the eye's cost stated in full, that a foot place a row
above the window has moved is a middle place from the next month (★2, "What a player sees"); the foot law called what
it is, neither anchoring nor stick-to-bottom, a stopgap until KAN1 (★2, ★7); the repeated-mark weakness of
`grownUnder` and FrameBench's `under` named, KAN1's to harden (★3); and the ship file's "one cause" narrowed to two
of three proven, 5898 by class. KAN1 (queued, 99eb65603) is the eye's law: KeptCheck's `scrollLost`, MA2's bottom
intent, FrameCheck 13 and this batch's cases 1 and 4 restated together.

Merged origin/main at 99eb65603 (LP1's 0.9.309 and the records, KAN1 queued): the three generated indexes
conflicted and were regenerated; `--fast` exit 0, stale 0 firm; KeptCheck's GSS1 fixtures (`-Dkeptcheck.gss1Only=true`,
governmentPlaceProof and footPlaceProof) on the merged tree on the laptop: "caused GSS1 fixtures ALL OK".
Merged origin/main again at d4fca9dc7 (KBM1, untagged; the queue merged and filtered): KeptCheck.java merged
cleanly, the generated indexes regenerated; `--fast` exit 0, stale 0 firm; the GSS1 fixtures ALL OK on the merged
tree. A first `--timing` (21:05) ran on the laptop, not the box (batch-check.sh gives `--timing` BUILDER=0 and so
BOX=0): exit 4, load noise beside other builders, no verdict.

The hard KeptTiming (the orchestrator's go, 2026-12-09): on the box, quiet, reserved GSS1, in a scratch clone at
2e70050b1 (this branch merged with d4fca9dc7), `./batch-check.sh --timing --here` with check-box's Monocle options:
exit 3, "known red only - 3 harnesses", SaveSlotCheck (the due month's median 37.0 ms against CLOCK_MS 25), MapCheck
(SIDECAR_MS 500, twice) and PlanCheck ((g), the crescents), each `[known]`. KeptTimingCheck "ALL OK", 71 OK, 0 FAIL;
the kept months nearest their budgets: Household money 5.0 of 8.0 ms (0.62), its cell 4.2 of 8.0 (0.53), Real
Estate Operations 7.2 of 15.0 (0.48), the trade vault in its panel 3.7 of 10.0 (0.37), Retail Operations 5.4 of 15.0
(0.36). The reservation released when it ended; the scratch clone and its logs deleted.
