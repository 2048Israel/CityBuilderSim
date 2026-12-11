# LN2 - the launch note's dates: late January, the demo stops at 1950

Jerus, 2026-12-11, from the desk chat: Early Access launches in late January
2027, and then the free demo is capped ("yes i think late january and then cap
the demo"; the cap year 1950, his suggestion). "LN1 still hasnt been uploaded to
steam so we can still switch that." LN1 shipped as 0.9.314 with "free until
March 2027": no Steam or itch build may carry the March wording, so this ships
before any upload.

## The change

- Paragraph 1 becomes, word for word: "This demo is the whole game, free until
  the paid release in late January 2027. After that, the free demo stops at
  1950, and your saves carry over to the full game if you buy it."
- Paragraph 2 becomes, word for word: "Until then, a new version may not load
  your old saves, and you may run into bugs."
- The other paragraphs stay as they are. `LaunchNote`'s javadoc that lists the
  paragraphs moves with them; `LaunchNoteCheck`'s strings move with the text.
- No other file in the tree may still say "March 2027" about the release
  (grep `src/`; the store page, branding and the manual are not this batch's).

## Checks

- `LaunchNoteCheck` asserts both new paragraphs, and that no paragraph says
  "March". Its picture at 1536x864 still fits (three lines longer at most).
- Versioned. No review: text only. No 80. A fast pick
  (`LaunchNoteCheck`, `StaleCheck`) is enough for the dry run.
- The demo cap itself is CAP1, not this batch's.
