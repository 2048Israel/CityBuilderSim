# LN1 - the launch note (Jerus, 2026-12-10)

Jerus, 2026-12-10, from the desk chat, in his words: "now i need a note that
pops up when you luanch the demo, or well the game, later ill remove it,
basically saying that the demo is a full game for free up until march,
additionally that during December to march saves may stop working in newer
demo versions and bugs could be apparent, and that feedback would be greatly
appreciated, and that there is no demo". His correction: "Aorry no tutorial
and that saves will transfer you f they buy the game later". So "there is no
demo" meant that there is no tutorial.

## What it is

A note shown every time the game starts, before or over the main menu, closed
with one OK button. It says five things:

1. This demo is the whole game, free until March 2027.
2. Saves carry over to the full game if they buy it later.
3. There is no tutorial yet.
4. Between December and March a new version may not load old saves, and bugs
   may show.
5. Feedback is greatly appreciated.

The suggested text, which the builder may tighten in the game's own voice
(Civic Ledger's, `GameVersion.NAME`):

> Thanks for playing Civic Ledger. This demo is the whole game, free until
> March 2027, and your saves carry over if you buy it later. There is no
> tutorial yet. Between December and March, a new version may not load your
> old saves, and you may run into bugs. Your feedback is greatly appreciated.

No feedback link and no channel named, until Jerus names where feedback goes
(Steam discussions, itch.io comments or an email). The desk chat has asked
him. Leave room for one line.

## How it must be built

- **One switch.** A `static final boolean` with one sentence above it
  (`docs/dials.md` prints it). Off means no note. Jerus will ask for its
  removal himself, and turning it off must be that one line.
- **Point 2 must stay true.** The demo and the full game run the same exe and
  the same save folder (`%APPDATA%\CityBuilderSim`). The batch must not change
  that folder or the save path.
- **It must not stop a harness or bench.** Every display harness, bench,
  PagePictures and the trailer's captures start the window. A modal that
  waits at launch must never hold one of them: the benches start without it
  (by the path they launch through, or a property they set), or it doesn't
  block. Prove it: the whole suite's display harnesses run as before (the pick
  is ALL).
- **A harness section** (a new `LaunchNoteCheck`, or a section in the
  harness that owns the window's start), with fixtures that cause the
  condition: with the switch on, the note shows at launch, carries the five
  points (assert each by its words), and closes on OK to the menu; with the
  switch off, it never shows.
- The text is the model's or a constant's, not assembled in a screen
  (`ui/` draws it). It fits at 1536x864 and 1920x1080 (the `fits` rule that
  FinancesPanelCheck and others use).

## What must hold

- Versioned: every player sees it.
- A stranger's review at "mends at": the window's start is UI-wide.
- No 80: the model doesn't move (LongPlaytest's eight traces identical).
- Pictures before and after (the launch, the note, the menu after OK) on the
  laptop, natively, into Documents/Civic Ledger/trailer-pictures/LN1.
- After it ships, the new version goes to the Steam demo (app 5801390) and
  itch.io as usual. Setting a Steam build live stays Jerus's (his texted
  code). Uploading is not this batch's job.
