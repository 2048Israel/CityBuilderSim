# TOUR1 - the first-city tour

Jerus, 2026-12-10, from the desk chat. A new row at normal priority, after
the launch note (LN1): "queue it next but not urgent". His words:

> "just a screen tutorial like when starting city player can click tuorial or
> not, and basically it just and shows the player where to build a quick note
> about auto construction and how investors build, and then shows how to issue
> debt, and then shows policies and thats it not deep into policies just
> briefly and then just one by ine in the rail with clicking but not
> explaining inside just click on the rail and says, this is where this and
> this, then this is where this and this for example"

## What it is

A short guided tour that points at the real screen. It is not a scripted
game.

- **The offer:** when a city is founded, the player is offered Tutorial or
  Skip. A loaded save is never offered it.
- **The stops**, in his order. Each is one or two sentences beside a
  highlighted control, with Next and Skip tour:
  1. Where to build: the build screen or map, and how to place something.
  2. A quick note on auto construction, and that investors build on their own.
  3. How to issue debt: where the city borrows, and the button that issues it.
  4. Policies: where they are, briefly. It does not explain each one.
  5. The rail, one entry at a time. The tour highlights or opens each rail
     entry and says in one line "this is where X and Y". It does not explain
     the screen's contents.

## The desk chat's additions (Jerus may veto them)

- The clock is paused while the tour runs. Afterwards it returns to the state
  it was in before.
- Skip is always one click. The tour can be reopened from the menu.
- The tour is driven by a list of stops, each a control's stable id and its
  text, so adding or dropping a rail entry is one line.
- When this ships, the launch note's "There is no tutorial yet" line changes
  to say the tutorial is offered when a city is founded. LN1 owns that text;
  this batch edits it.

## How it is built and checked

- **The harness** walks the whole tour on a founded city. It is red if any
  stop's control is missing or not shown, so a screen change cannot break the
  tour silently. It proves:
  - Skip, and finishing the tour, each leave the city untouched: the same
    month, money and buildings as without the tour;
  - the clock is back as it was;
  - a loaded save is never offered the tour.
- **The tour never blocks a harness, a bench or PagePictures**, the same rule
  as the launch note.
- **The screen:** every stop's box and highlight fits at 1536x864 and
  1920x1080, and never covers the control it points at. Pictures go on the
  laptop, one per stop at 1536x864.
- **No saved field.** The tour's state is not part of a city, so the format is
  unchanged.
- **The model is untouched:** no 80. A review at mends, because the change is
  UI-wide. Versioned.
- It starts after LN1 has shipped, since it edits LN1's note text.

## Widened into the first hour (Jerus, 2026-12-11, from the desk chat: "Yes, send it")

**Why.** A release-plan session went through Jerus's 0.9.312 screenshots of a
new player's first five minutes:

- founding takes a name and a globe pick before the button works;
- the opening policies are a wall of text before the city appears;
- month 1 sits paused on an empty plan, the advice box saying "nothing to
  suggest". It says the same at month 325 with four warnings up;
- at 30 minutes the player cannot tell whether they are doing well.

Players are on the demo now, and the videos and the store push come next.
Jerus agreed to widen TOUR1 rather than ship the tour alone. Everything above
stands: the five stops, the clock paused, Skip in one click, re-openable,
stable ids with a harness that goes red, and LN1's "no tutorial yet" line
updated. Added:

0. **First, before any advice text is written:** answer "is a typical first
   half hour a decline?" from the 80-run ensemble's CSVs. His screenshot city
   had 1,272 people in 1927, GDP -50.3%, 11.6% unemployed and 4 warnings.
   Report the medians for the default start at about 30 minutes of play
   (population, GDP change, unemployment, warnings) to the desk chat as info
   mail, copied to the orchestrator.
   - If it is typical, the first half hour reads as decline. That is a balance
     question no tutorial fixes: say so plainly, and do not paper over it in
     the advice's wording.
   - Either way, the advice text is honest about it.
1. **Quick start.** "Found a city" opens with a random spot already chosen and
   its name filled in, so "Found the city" works in one click. Every choice
   stays available.
2. **Opening policies on a first city.** One button, "Use the defaults (change
   later in Policy > Promises)", one click past the form. Nothing is hidden,
   and later cities work as today. The builder decides what counts as a first
   city (for example, no saved cities).
3. **The advice box always names a next step.** Where it would say "nothing to
   suggest", it shows a fixed short sequence matching the tour's stops: press
   play, what to build first, the first bond, the policies. Under a warning it
   shows the action the game already knows for that warning.
   - Never invented advice: wrong advice is worse than an empty box.
   - The tour and the box draw on one source of wording.
4. **Plainer labels for the first hour.** Start from "rate in ~37 mo",
   "nobody spare", "Rollover: same structure" and "hoarding", and find the
   rest.

Not this batch's: the store page's 0.8.60 screenshots (Jerus's Steamworks
click) and the manual.

**How it is checked, added to the above:**
- each of 1-4 has a harness section;
- the quick start founds a city in one click on a fresh profile (scratch,
  never slots 1-9);
- the defaults button leaves the policies exactly as the form's defaults
  would;
- the advice box never shows "nothing to suggest" on a founded city;
- every advice line under a warning is the game's own action for it (by
  name);
- the relabelled strings are found through their ids, with no harness
  matching the old words left red.

Pictures of the first five minutes, before and after, go on the laptop at
1536x864. A review is owed, because the change is UI-wide and the founding
path changes. Versioned, no 80 unless the model moves. It starts after LN1
ships.
