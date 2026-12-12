# ToastRoom.java - 142 lines · 7 methods · 0 constants · interface

`ham/citybuildersim/ui/ToastRoom.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The corner a toast stands in, given up by the page (TS1): while a toast shows, the page's foot takes a
> bottom padding as tall as the toasts and the corner they are set in, its pixel offset kept, and gives it
> back when the last toast goes.
> 
> WHY THIS EXISTS. The toasts float over the page in the stage's bottom right (UserInterface, TOASTS), and a
> control can pass under one: on the Build overview (1,067 px, scrolling) "Turn automatic building off" sits
> mid-page and went under the 33 px toast for about 50 px of scrolling (PT1, item 10,
> PT1/build-overview-toast-covers-button.png). A padding that is always there only adds scroll after the
> page, so it is there only while a toast is. A page that grows by a padding while the player is part way
> down it does not jump: the ScrollPane keeps the pixel offset itself when its content changes height, but only
> to its pixel grid's steps, and up to 0.8 px off (F3). So the padding is changed under the hold Kept's draws use
> (Kept.Places.clearance(), KAN1), which holds the visible words as layout gives the page its new height:
> at its top it stays at its top; at its foot only this temporary padding delta follows, clearing the last control.
> Ordinary monthly content uses its word anchor, and a place the player takes hold of is the
> player's. A first version moved the scroll itself, to the fraction the new height wanted, before the layout had
> given the page that height, and put the page 15 px out. It also tells the window the fraction the page will be
> at once laid out (placeAt): the window keeps the player's place as a fraction (UserInterface.pageScrollAt) and a
> rebuild restores it from there, so a toast arriving with the rebuild would otherwise put the page back at the
> fraction of the shorter page. A rebuild in flight puts the place back from that number itself, so nothing is
> held then. Screens only: nothing in the model reads this.
> 
> <p>What it watches is the stack itself: its toasts coming and going, its being hidden (a game menu) and
> its being taken out of the window (cinematic mode). Any of the three asks for a fit, and the fit is made
> once, after what asked has finished - a toast arrives inside clearMenu(), while the page is emptied, and
> measured then the page would be nothing. The fit asks the page what it WANTS to be, as the wheel does
> (UserInterface.pageSpan: prefHeight needs no layout), before and after the padding changes, so it is right
> on the first frame and does not wait for a layout pass.

**Uses:** [Kept](Kept.md) (3)

**Used by (2):** [ToastCheck](ToastCheck.md), [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `private final ScrollPane scroller` |  |
| 46 | `private final Region page` |  |
| 47 | `private final Pane stack` |  |
| 48 | `private final DoubleConsumer placeAt` |  |
| 49 | `private final BooleanSupplier rebuilding` |  |
| 50 | `private final Insets base` |  |
| 53 | `private BooleanSupplier beside` | Whether the page is drawn beside the toasts, not under them (UX9: the panel's, whose corner is the map's): it gives nothing then. |
| 56 | `private double room` | What the page's foot gives now, in pixels. |
| 59 | `private boolean asked` | True from a toast coming or going until the fit it asked for has run. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 43 | 100 | **type** `public final class ToastRoom` | The corner a toast stands in, given up by the page (TS1): while a toast shows, the page's foot takes a bottom padding as tall as the toasts and the corner they are set in, its pixel offset kept, and gives it back when... |
| 69 | 13 | `public ToastRoom(ScrollPane scroller, Region page, Pane stack, DoubleConsumer placeAt, BooleanSupplier rebuilding)` | (or without it): the window keeps that number as the player's place; it moves nothing |
| 84 | 3 | `public double room()` | What the page's foot gives now: the toasts' height and the corner's, or nothing while no toast is on show. |
| 89 | 4 | `void beside(BooleanSupplier beside)` | Where the page may stand beside the toasts (UX9): asked at every fit; moved() is called as the answer changes. |
| 95 | 3 | `void moved()` | The page went from the panel to the wide sheet or back: fitted once what is in flight has finished. |
| 100 | 8 | `double wanted()` | What it should give: the stack's height (asked, not measured), the margin under it and its lift (UXE1: UserInterface.toastsOver()), or nothing - nothing too while the page stands beside them. |
| 110 | 5 | `private void ask()` | A toast came or went, or the stack was shown, hidden or moved: fit once, when what is in flight has finished. |
| 120 | 22 | `public void fit()` | Give the page the room the toasts want, and say where the page will be (the pixel it is at, as a fraction of the new length). |

