# InputFence.java - 148 lines · 10 methods · 0 constants · interface

`ham/citybuildersim/ui/InputFence.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The window's input fence: when what the window shows changes, no key or click that began before the change acts on what came.
> 
> WHY: TOUR2's review found the same fault five times over in three rounds. A key held down, or a double-click, began on one
> screen and acted on the next: Enter held to found a city skipped the tutorial's first card; a double-click on the start
> screen's tutorial button landed its second click on the founding page's Insane preset; a held Enter at the last card
> submitted a pending Build order; a held Right raised the clock's speed; the opening policies' Enter answered the tour's
> offer. Each round mended its finds with a guard in the one control (the tour's held keys, the popup's held Enter, the
> switch's click count), and each round found more. This is the guard once, at the source: the window, which every key and
> pointer press crosses before any control sees it (an event filter on the stage runs before the scene's, so what it consumes
> no control hears). No control keeps a guard of its own.
> 
> The rule (Jerus's orchestrator, REV-TOUR2 delta 3): the fence rises whenever a screen, a card, the offer, a popup or the
> founding page appears or changes (raise(): UserInterface.clearMenu() on a new screen, the tour's cards, offer and end, the
> quit dialog). While it is up, a press that began before the change acts on nothing: a key's repeats, a key pressed while
> another is still down, a click whose press came before, and the second click of a double-click (a click count above one),
> with what follows each. It falls at a fresh press once every key is up and no mouse button is down, and that press acts.
> Releases always pass, so what tracks a key or a button held (the map's pan keys, the clock's held press) hears them; a button
> armed by a press before the change (a click's, or Enter's or Space's on the focused button) is disarmed instead. Modifier keys do not count: none acts alone. A window that loses the
> focus forgets what was down, as it never hears those releases.

**Used by (2):** [FirstHourBench](FirstHourBench.md), [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `private boolean up` | Up: the window changed since the last fresh press. |
| 39 | `private final EnumSet<KeyCode> keysDown` | The keys down now (modifiers aside), as the window heard their presses and releases. |
| 42 | `private boolean buttonDown` | A mouse button down now. |
| 45 | `private boolean clickPending` | A release heard whose click the scene has still to make (it makes it at once, in the same pass: until then it is pending). |
| 48 | `private boolean staleGesture` | The pointer's gesture under way (its press, release, click and drags) began before the change, or was fenced at its press. |
| 51 | `private EventTarget pressedOn` | What the press of a mouse button still down landed on: a button it armed is disarmed when the window changes under it. |
| 54 | `private EventTarget keyedOn` | What had the focus at the press of a key still down: a button Enter or Space armed there is disarmed when the window changes under it. |
| 57 | `private int heldBack` | How many presses the fence has held back since it was made: what a harness reads to see it worked. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 33 | 116 | **type** `final class InputFence` | The window's input fence: when what the window shows changes, no key or click that began before the change acts on what came. |
| 60 | 16 | `void install(Window window)` | On this window, before anything in it hears a key or the pointer. |
| 81 | 7 | `void raise()` | The window changed: a screen, a card, the offer, a popup or the founding page appeared or changed. |
| 90 | 5 | `private static void disarm(EventTarget target)` | The button this target is part of let go, where a press armed it: its release fires nothing. |
| 97 | 1 | `boolean isUp()` | Whether the fence is up: the window changed since the last fresh press. |
| 100 | 1 | `int heldBack()` | How many presses it has held back. |
| 102 | 9 | `private void keyPressed(KeyEvent e)` |  |
| 112 | 11 | `private void mousePressed(MouseEvent e)` |  |
| 124 | 6 | `private void mouseReleased(MouseEvent e)` |  |
| 131 | 12 | `private void mouseClicked(MouseEvent e)` |  |
| 144 | 4 | `private void hold(javafx.event.Event e)` |  |

