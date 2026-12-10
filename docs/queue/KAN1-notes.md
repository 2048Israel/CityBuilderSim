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

## Starting checks

`./batch-check.sh --fast`: exit 0 on starting main; compile OK, maps regenerated,
Stale 0 firm findings, tree 0 changed. Memory 56% before initial compile.
Diagnostic helper `KAN1-trace`: read-only separate worktree, report pending.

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
The wrapper finds one firm Stale item; helper tracing it before the next check.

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
picture mode now always exits FX on failure. Helper tracing its fixture setup.
Native baseline FrameCheck (PID 16508) with main's exact Kept classes first on the
classpath completes with four failed assertions; detailed figures pending helper.

## For the manual

A kept page holds the words being read when a month adds or removes rows above the window.
The top stays the top. A log or console parked at its end follows new entries.
