# LN2 - notes: the launch note's late-January dates

Builder: Claude (Opus 5.5), headless, worktree cl-LN2, branch batch/LN2 from
origin/main 559325c54 (0.9.314 + records).

## What was built

- `LaunchNote.paragraphs()`: paragraph 1 and the old-saves paragraph are the
  brief's text, word for word:
  1. "This demo is the whole game, free until the paid release in late January
     2027. After that, the free demo stops at 1950, and your saves carry over to
     the full game if you buy it."
  2. "Until then, a new version may not load your old saves, and you may run
     into bugs."
  then "There is no tutorial yet." and the feedback line, both untouched.
- Its javadoc lists the paragraphs in the new order; the WHY paragraph gains
  Jerus's LN2 words.
- `LaunchNoteCheck`: the header's point 2 and section 2 say six points; the
  points 1-4 assert the new sentences whole; two new model assertions (no
  paragraph says March; "Until then," is the paragraph straight after the one
  naming late January 2027) and a window one (no word of the drawn note says
  March), at 1536 x 864 and 1920 x 1080. The fit assertion is unchanged.
- `grep -rn "March 2027\|December and March\|until March" src/`: nothing left.

## Calls taken

- ★ The order. On main the old-saves line was the note's third paragraph, after
  "There is no tutorial yet."; the brief calls its new text "paragraph 2", and
  "Until then" only reads as "until the late-January release" straight after
  paragraph 1 (after the tutorial line it reads "until there is a tutorial").
  So the new line is second and the tutorial line moves one down, its words
  unchanged. This is also Jerus's own first order (LN1's brief: free until the
  release, then saves may stop working, then the rest). The check asserts the
  order. TOUR1 edits the tutorial line: its merge meets an edit on each side of
  that line either way (as it would have without the move), a two-line
  resolution.
- The check's sentence assertions take each new sentence whole (with its full
  stop), so a word changed in either paragraph is red.

## Checks

- Red on main, from the source: main's paragraph 1 says "free until March
  2027" and its third "Between December and March", so the new assertions (no
  paragraph says March; the sentences word for word) are red there by their
  text; no JVM spent proving it.
- `./batch-check.sh LaunchNoteCheck StaleCheck` (laptop, the box held by WRS1's
  ensemble): exit 0; compile, suite 2 harnesses OK, LaunchNoteCheck 0 FAIL (the
  six points, the order and "no March" at 1536 x 864 and 1920 x 1080, and the
  note still fits at both), Stale 0 firm, tree only the generated docs
  (committed).
- The pick (`sh tools/pick.sh origin/main HEAD`): LaunchNoteCheck TimingCheck;
  review not needed (no money, saves or threading). `./batch-check.sh
  TimingCheck` (laptop; the name also takes KeptTimingCheck): exit 0, suite 2
  harnesses OK. Not ALL, so no dry run; no 80 (text only).

## For the manual

The manual's launch-note text, if it quotes it, says "free until the paid
release in late January 2027", the demo stops at 1950 after that, and "until
then" old saves may not load. Not this batch's: the edition is Jerus's call.

## The go

The orchestrator, 14:44 12-11: SHIP, no review (the two strings are his word
for word, and the order makes "Until then" read right). No dry run (the pick
is not ALL). The marker dropped last, at the head of origin/batch/LN2.
