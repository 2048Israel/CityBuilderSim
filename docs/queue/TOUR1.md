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
