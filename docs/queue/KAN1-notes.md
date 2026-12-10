# KAN1 — A kept page holds the words in view: the eye's law

Builder KAN1, Codex (GPT-6.1-Sol), `batch/KAN1`, starting main `98a7b0ab5` (0.9.310).
Requirement: QUEUE's UI row and GSS1 notes ★2, ★7, What a player sees, REV-GSS1 1–3.

## Reality and the calls

★1 Read [CSS Scroll Anchoring 1](https://drafts.csswg.org/css-scroll-anchoring-1/),
sections 2.1–3, and [overflow-anchor](https://developer.mozilla.org/en-US/docs/Web/CSS/Reference/Properties/overflow-anchor).
The browser selects visible content near the viewport's start, preferring deeper candidates;
it adjusts scrolling by the anchor's change in content position. It selects no anchor at
scroll position zero. Excluded subtrees cannot supply one. Anchors invalidate on independent
scrolling, removal, or suppression. The browser batches adjustments within an event-loop
window; changes to positioning, dimensions, margins, padding and transforms on the anchor's
ancestor path suppress that window's adjustment.

Adopt the visible-content position law, the zero-position exception, exclusion of hidden
content and nested scrollers, and suppression when the player takes the scroll. Kept's
existing pulse settling supplies the layout window. Do not copy CSS's property triggers:
JavaFX redraws routinely reset sizes and padding, and those setters do not establish player
intent. Words identify the anchor because Kept reuses stock nodes for different rows.
Ordinary pages use the same law at middle and foot; explicit logs/consoles follow their end.
Repeated text in the matching band is ambiguous and must be skipped, never picked by nearest
zero growth. No check tolerance changes.
Leave CSS's editable-focus/find-in-page priority and scroll-snap constraints to browsers;
these JavaFX pages use visible words and the existing player-input ownership guards.

## Starting checks

`./batch-check.sh --fast`: exit 0 on starting main; compile OK, maps regenerated,
Stale 0 firm findings, tree 0 changed. Memory 56% before initial compile.
Diagnostic helper `KAN1-trace`: separate worktree; all diagnostic work complete.

Restated real-page fixtures against unchanged main Kept (native laptop, one JVM,
`-Dkeptcheck.gss1Only=true ./batch-check.sh --here KeptCheck`): three assertions red.
Revenue's hand-set bottom follows its row below the anchor, 37 → 88 px where the
words require 37; GSS1 case 1 holds 315 px where words require 366; case 4 follows
the foot to 61 where words require 10. All fixture premises pass. Captured logs:
`target/KAN1-main-suite.txt`, `target/KAN1-main-red.txt`. Main is `98a7b0ab5`;
the restatement commit is `0f9f40685`. Months 5898/7117/7384 in GSS1's historical
findings remain historical: the caused Revenue row is 51 px, not an attempt to
replay a moved city's precise month. Lending's 9 px head fixture remains green
on main and branch: both anchor and pixel laws preserve its content offset.

The anchor implementation then passes all the caused GSS1 and MA2 fixtures and
16 direct insertion/removal assertions at top/middle/foot, including repeated
`$0` words and an explicitly end-following log. `target/KAN1-anchor-green-KeptCheck.log`.
The wrapper's one firm Stale item was CLAUDE's interface count; corrected below.

★2 Every ordinary nonzero place takes word marks; there is no separate clamped-foot
state. The anchor moves by total content growth minus growth below the marked words.
Repeated marks are rejected before and after layout. No surviving mark means the
old pixel, clamped to available travel. Hidden and nested scroll content cannot
supply an anchor. Existing player-press, independent-scroll and late-layout guards
remain. A log has explicit `Kept.followEnd` intent; its middle still anchors normally.
KeptCheck edits are confined to its scroll oracle, MA2/GSS1 proofs, the new picture
mode and callers of that oracle, separate from SSP1's fixture-cost work.

The next focus run adds a seventeenth assertion: a word that becomes repeated only
after layout is skipped. It passes. Counts are built once per capture, not by a
quadratic repeated-text scan. `--fast` after the frame restatement: exit 0, compile
104 s, Stale 0 firm. CLAUDE's interface count becomes 117 for the new bench.

Helper KAN1-trace traced the first FrameCheck red: 240 → 172 px, the 68 px Outbreak
row disappearing above the window during a real month. The remaining six real-month
growth/window comparisons now capture their own surviving words before EACH month;
the viewport-height, growth/shrink, identity, half-pixel and player-ownership premises
remain. Do not pin that city's incidental 172 px. The independent frame foot oracle
rejects repeated text rather than choosing the nearest zero-growth match.

★3 Logs explicitly follow their bottom. Reviewed the helper's five-line proposal:
construction's build/demolition scrollers have separate log scopes; the console has
its own resident scroller, with no main-page property leak. History's existing
`ui.scrolled(..., true)` declares bottom intent for its chronological frame, including
the hard-times and decisions columns: retain that explicit intent for the whole frame
at its foot (its charts share that scroller), while its middle uses anchors. No new
scroll containers or screen design. All three patch hunks accepted after this review.

★4 Toast clearance is an owned, temporary padding delta, not end-following page
content. `Places.clearance` adds only that delta when the page is already at its foot,
including into an existing owned hold; a taken/player-owned hold stays taken. The
ordinary month still anchors; no sticky menuScroller flag is set. ToastRoom uses
this separate entry point. Its last-control-clearance checks keep their tolerance
and their intent. This preserves the safe corner without GSS1's month-foot law.

The native picture setup's first run failed before producing files; captured PID
12116 alone was stopped because the FX thread survived the main exception. The
picture mode now always exits FX on failure. The helper traced its fixture setup.
Native baseline FrameCheck (PID 16508) with main's exact Kept classes first on the
classpath completes with four failed assertions, detailed below.

Baseline FrameCheck details (`target/KAN1-frame-main.log`, no full main suite):
the window-restoration and subsequent late-window word checks both fail at 240 px;
their viewport-height premises pass. At the foot, 379.2 → 551.2 px of 551.2,
under-growth +240 and above-growth −68: the words require 311.2. Late foot growth:
311.2 → 551.2 px of 619.2, under +240 and above +68: the words require 379.2.
Thus both ordinary-month and foot restatements are red against main's Kept.

The picture failure is the verified no-overflow guard, not a write failure:
the initial probe city's Spending page fits a 1456×900 scene. Populate accounts
with one real month first; if the page still fits, use existing `footTravel` to
cause 120 px of travel, on both revisions. Geometry is printed with each pair.
Keep the positive-travel guard. Native before uses main's Places implementation
first on the classpath; after new log/clearance callers exist, two compatibility
entry points are necessary in the scratch legacy class: followEnd does nothing,
clearance delegates to main's across. Neither changes main's Places behavior.
The original red runs above used main's exact classes, before those adapters.

Native pictures completed, one JVM per revision on the laptop, sequentially:
main PID 18324 and KAN1 PID 34360; memory below 80% before each start. Sixteen
PNGs are in `Documents/Civic Ledger/trailer-pictures/KAN1/{before-main,after-kan1}`.
Both use model main `98a7b0ab5`, one scratch city and real monthly turns: Spending
middle months 20–21 and foot 21–22; Lending middle 22–23 and foot 23–24. Spending
has a 1456×587 scene, 563 px content and 443 px viewport; Lending 1456×900,
2288 px content and 655 px viewport. These natural turns hold their words on
both revisions. The caused row fixtures above expose main's defect. Inspected
native Spending and Lending pictures, including the Lending foot after its turn.
Logs: `target/KAN1-before-main.log`, `target/KAN1-after-kan1.log`.

The eighteenth direct assertion combines a pending ordinary month with toast
padding at the foot: only the owned padding delta follows, while the new monthly
row below the anchor does not. All 18 direct assertions and MA2/GSS1 proofs pass
in `target/KAN1-focus-clearance.txt` (exit 0; compile 132 s, Stale 0 firm).
The repeated-text mutation restores nearest-zero matching in a scratch Kept:
the seventeenth assertion alone is red, "newly repeated first mark is skipped
after layout". Java PID 34120, `target/KAN1-ambiguity-run.log`; production files
were untouched. This proves the post-layout ambiguity assertion detects the old
choice, rather than merely passing the replacement implementation.

Final `./batch-check.sh --fast`: exit 0, compile 16 s, maps unchanged, Stale
0 firm (runner PID 35836, 56.2% committed before start). The final source pick
is 40 of 319, review needed for UI-wide `ui/UserInterface.java`. The full serial
laptop pick started at 01:15 with runner PID 5156 and 54.7% committed.
The orchestrator placed hard box timing after the 02:30 nightly and will mail
the go; no reservation or box JVM has been started. It explicitly asked for
the provisional mends/review once the laptop pick is green, ahead of timing.

★5 The read-only end-follow trace found a required edge beyond the initial bench:
fresh construction logs, History and console all start at zero, and a fitting
pane was omitted by `Places.take`. Its first overflow therefore stayed at top.
The new direct assertion is red both on candidate `36e9249b5` and main's Places
(`target/KAN1-fit-candidate.log`, `target/KAN1-fit-main.log`). Opted-in fitting
logs now take an end hold; fitting ordinary pages are still omitted. Added
controls for an overflowing log deliberately at top/middle and a fitting ordinary
page's first overflow. No tolerance or player-input guard changed.

Stopped the first pick at 01:41 to validate this production correction; completed
NewGame, Rankings, Land, Zoning, Borrow, Funding, Finances and Bank were green;
CentralBank was interrupted. Logs are kept in `target/KAN1-pick-before-fit`.
Windows launcher termination initially missed JVM descendants: verified own
AllChecks 17144→29684→16596 (and its child 16420) and terminated that PID tree
at 01:45. Also ended old failed-picture JVM 7488 (child of captured 12116), which
had survived its launcher. No other builder's JVM was ended. Native proofs and
future launches use explicit JDK executables, with descendant verification on
any forced stop. Candidate fit proof runner 18316; compile 35916, Java 34836
(real JVM 35384); main proof 36796. Memory remained below 80% before each start.

After ★5, `--fast` exits 0: compile 220 s, maps regenerated, Stale 0 firm.
Runner 33412, compiler JVM 33728, 58.1% committed before start. The independent
short native anchor probe calls the same bench as KeptCheck: all 24 assertions
pass, including first overflow, log top/middle and the fitting ordinary page.
Runner 24100, javac 12116, Java 37616; memory 58.0/57.9% before those starts;
`target/KAN1-final-anchor-run.log`. (PID 12116 here was newly allocated after
the older picture launcher ended.) The full picked run will restart after timing.

## For the manual

A kept page holds the words being read when a month adds or removes rows above the window.
The top stays the top. A log or console parked at its end follows new entries.
