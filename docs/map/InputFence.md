# InputFence.java - 220 lines · 13 methods · 0 constants · interface

`ham/citybuildersim/ui/InputFence.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The window's input fence: when what a key or a click means in the window changes, no key or click that began before the change
> acts on what came.
> 
> WHY: TOUR2's review found the same fault four rounds over. A key held down, or a double-click, began on one screen and acted on
> the next: Enter held to found a city skipped the tutorial's first card; a double-click on the start screen's tutorial button
> landed its second click on the founding page's Insane preset; a held Enter at the last card submitted a pending Build order; the
> opening policies' Enter answered the tour's offer. Round three mended them with one fence, told of each change by the screens
> that made it and keeping its own account of what was down; round four found the fence told too little (a popup closed, a sheet
> folded, a search turned Enter into Found, each without telling it) and its account wrong (a layer gone in its own press is sent
> its release apart from the window, so a button stayed "down" for good). So the fence now asks rather than is told, and reads
> rather than remembers:
> - What a key or a click means is one reading, UserInterface.inputMeaning(): the screen, the dialog, the tutorial's card, the map's
>   cards, the chart's full screen, the frame's sheet and popups, the founding search's picks, in the order the window's key filter
>   routes a key. The fence takes it at every key and pointer event (a move aside) and rises when it reads differently from the
>   last; no screen calls it, so none can forget to.
> - A mouse button is down only while the last mouse event said so (its isPrimaryButtonDown() and the rest; a move without one
>   clears them all), and the node a press landed on hears its own release too: JavaFX fixes a press's target after the press is
>   dispatched (Scene.MouseHandler), so a node the press took out of the scene is sent its release apart from the window.
> - A key is down from its press until its own release, or until the window loses the focus.
> 
> On the stage, not the scene: the window's filters run before the scene's, and what one consumes no later dispatcher hears, where
> a filter on the scene that consumes leaves the scene's other filters running (every handler on one node is called).
> 
> The rule (REV-TOUR2 deltas 3 and 4): while up, a press that began before the change acts on nothing - a key's repeats, a key
> pressed while another key or a mouse button is down, a press while another button is down, the second click of a double-click
> (a click count above one), and the release-made click and the drags of a gesture begun before it. It falls at a fresh press
> with no key and no button down, and that press acts. Releases always pass, so what tracks a key or a button held (the map's pan
> keys, the clock's held press) hears them; a button a press armed before the change is disarmed instead. Modifiers do not count.

**Used by (1):** [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 51 | `private boolean up` | Up: what a key or a click means changed since the last fresh press. |
| 54 | `private Supplier<Object> meaningOf` | The window's reading of what a key or a click means (UserInterface.inputMeaning()). |
| 57 | `private Object meaning` | That reading at the last event the fence saw. |
| 60 | `private final EnumSet<KeyCode> keysDown` | The keys down (modifiers aside), each from its press to its own release. |
| 63 | `private final EnumSet<MouseButton> buttonsDown` | The mouse buttons down, as the last mouse event said. |
| 66 | `private boolean pressOpen` | A press seen whose click may still come (the scene makes it at once after the release, or not at all). |
| 69 | `private boolean staleGesture` | The pointer's gesture under way (its release, click and drags) began before the change, or was held at its press. |
| 72 | `private int gesture, heard` | The count of presses, each press's gesture by its number; and the last whose release the window heard. |
| 75 | `private EventTarget pressedOn, keyedOn` | What the press of a button still down landed on, and what had the focus at the press of a key still down: a button either armed is disarmed when the meaning changes. |
| 78 | `private int heldBack` | How many presses the fence has held back since it was made: what a harness reads to see it worked. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 48 | 173 | **type** `final class InputFence` | The window's input fence: when what a key or a click means in the window changes, no key or click that began before the change acts on what came. |
| 81 | 12 | `void install(Window window, Supplier<Object> meaning)` | On this window, before anything in it hears a key or the pointer, reading what they mean from the window itself. |
| 95 | 7 | `private void look()` | The reading taken; where it differs from the last, the fence rises, judged on what was down before the event in hand. |
| 104 | 7 | `private void raise()` | What a key or a click means changed: what is down now, and a gesture whose click is still to come, began before it. |
| 113 | 5 | `private static void disarm(EventTarget target)` | The button this target is part of let go, where a press armed it: its release fires nothing. |
| 120 | 4 | `boolean isUp()` | Whether the fence is up, the window's reading taken first. |
| 126 | 1 | `int heldBack()` | How many presses it has held back. |
| 129 | 5 | `void downAsIfFresh()` | The fence down as a fresh press puts it down, the reading taken as it stands: the mutation a harness plays a pair under to show it red without the fence. |
| 135 | 18 | `private void key(KeyEvent e)` |  |
| 154 | 21 | `private void mouse(MouseEvent e)` |  |
| 176 | 14 | `private void pressed(MouseEvent e)` |  |
| 192 | 13 | `private void hearRelease(EventTarget target, int ofGesture)` | The node this press landed on hears its release: where the press took it out of the scene, the window never does. |
| 207 | 8 | `private void readButtons(MouseEvent e)` | The buttons down, as this event says. |
| 216 | 4 | `private void hold(Event e)` |  |

