# UX14 in the game

The implementation after merging main 0.9.254, drawn by `ui/PagePictures.png` through ConsoleBench's named UiSteadyCheck run.
The main view is the playtest's young town at month 19. The before view is the same window and city with only
UX14's console and two added zoom controls temporarily put away; it is a visual comparison, not a claim that
this picture was rendered by an earlier executable. The actual absence finding was separately red before
console integration (UX14-notes.md). Other views are the same test walk; the populated debt and bill cards
use BorrowCheck's trading-town fixtures, with real issues.

| Before | Console |
|---|---|
| ![](before.png) | ![](console.png) |

The laptop view below is the later implementation on main 0.9.255 plus records, at 1536 × 864.
Its named check requires all five default debt figures at full text width, inside the wing and without overlap.

![](console-laptop.png)

| Beside Build | Folded |
|---|---|
| ![](with-panel.png) | ![](folded.png) |

| C's gauges | B's lenses |
|---|---|
| ![](gauges.png) | ![](lenses.png) |

B's quick-build palette stands beside zoom, including while the shell is folded:

![](quick-popup.png)

Jerus's December 2 decision applies: a quick tile orders one through the card's Build 1 path, with the map choosing its packed site.

| Lens list | Rollover |
|---|---|
| ![](lens-list.png) | ![](rollover.png) |

| The city's paper | A bill: discount and issue yield |
|---|---|
| ![](debt-card.png) | ![](bill-card.png) |

The clock and Treasury stay at the top. Each wing's ⋯ opens its choices; debt and gauges also have a figure
picker. Borrow opens UX15's ticket, and closing a card leaves the map in place. No player save was used.
