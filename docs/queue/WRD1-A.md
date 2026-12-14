# WRD1-A - fewer words on the screens a new player sees first

Jerus, 2026-12-14, desk chat. He was asked whether the cut should come before
the launch for the screens a new player sees first, with the rest after. His
answer: "Yes before". A launch row. The rest of WRD1 (every other screen)
stays parked until after the launch (`docs/queue/parked-2026-12-11.md`, WRD1,
with the desk chat's count and his translation plan).

## What

Cut the text on these screens hard. Display only: no rule, figure or save
changes.

## Which screens

This is the desk chat's list. The builder may correct it by playing the quick
start, and says so in the ship file.
1. The launch note. (The start screen, the founding page and the opening
   policies left this list on 2026-12-14: GLB1 replaces all three, at the
   same low word count. See `docs/queue/GLB1.md`.)
2. The map's own panels: the advice box, the alerts and the goal card.
3. Build: the list and one building's card.
4. Finances, Bank and Policy as they look when first opened, with no fold
   opened.

## How

- Step 0: count the words each of these screens shows at 1280 x 720 in a
  quick-start city, and put the table in the notes. The ship file gives the
  same table after the cut.
- Use a label and a figure instead of a sentence. Say a thing once. Give an
  explanation only where a player needs it to decide.
- Never drop a figure, a warning or a cost the player needs. Don't just move
  long text into hovers.
- No sentence glued together from halves on these screens: whole short
  sentences, or a label and a value. This helps translation later.
- TOUR2's card words are Jerus's own choice: leave them.
- Use simple words, for someone who has never studied economics.

## Pictures

Take before and after pictures of each screen on one main
(`before-after-pictures-same-main`). Keep them outside the repository: a
picture on main refuses the kept dry runs. Send them to desk-chat when the
first screen is done, so Jerus can see the style early. Nothing waits on his
answer.

## When

After TOUR2 and TXS1 ship, since they rewrite the same screens, and clear of
CUR1's UI files. Start by about 10 January at the latest: the launch build
freezes about 19 January.

## Checks

The harnesses that read these screens' words (FirstHourCheck,
LaunchNoteCheck, NewGameCheck, OpeningPoliciesCheck, PanelPagesCheck,
FinancesPanelCheck, PolicyPagesCheck, KeptCheck and others) are restated only
where a check pinned the old words. Never loosen one that checks a figure or
a warning. Gate on the pick. UI-wide review.
