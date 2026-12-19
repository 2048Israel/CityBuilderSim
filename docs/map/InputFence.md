# InputFence.java - 274 lines · 16 methods · 0 constants · interface

`ham/citybuildersim/ui/InputFence.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The window's input fence: a key held down acts once, and the second click of a double-click acts only on what the first press
> found, as it was then.
> 
> WHY: TOUR2's review found the same fault five rounds over: a key held down, or a double-click, began on one screen and acted on
> the next. Rounds three and four fenced it by what a key or a click means: the screens told the fence of each change, then the
> fence read a list of them (the screen, the dialog, the tour, the frame's popups...). Each round found a change the list missed -
> "+ 13 more", Build's two levels, the buy box's quote, Random spot's measuring, a popover, a letter's fold - and would go on
> finding them. So the fence now keeps two rules that name no screen:
> - Keys: Enter, Esc and Space (Space not while typing) act on their first press only. A press of a key already down, its own
>   release not heard between, is its repeat, and is held back - whatever the first press opened or closed. The other keys keep
>   their repeats (the arrows' rungs, typing), unless what a key means changed since the first press.
> - Clicks: a press begins a gesture; a press while another button is down, or a second click by the scene's count, belongs to it.
>   Such a press acts only on a node the gesture's first press landed in, still shown in its scene, drawn as it was then (its own
>   style and words along the chain), with what a key or a click means unchanged; else it, its release, its click and its drags
>   are held back. A node shown after the first press - a list opened, a fold that went, the map under it, a popup - never takes
>   that gesture's press, nor its click: a click the scene sends off the nodes the press landed in is held back too.
> What a key or a click means (UserInterface.inputMeaning()) remains for one thing: a second click on the same node drawn the same,
> or a held arrow, after the window changed round it - the tour's Next is one button from card to card, and Right steps the cards
> and then the clock's speed. Nothing else reads it.
> 
> Before any popup: the fence is the window's event dispatcher, wrapped round the one JavaFX made, so it hears a key before the
> window hands it to a popup (Window's dispatcher sends a key to the popups first, and a popup takes its Esc), and a press before
> the window's filters. Every window the stage owns (a popover, a menu) is wrapped as it opens. It keeps no filter on any node.

**Uses:** [Kept](Kept.md) (1)

**Used by (1):** [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 59 | `private Supplier<Object> meaningOf` | The window's reading of what a key or a click means (UserInterface.inputMeaning()). |
| 63 | `final Object meaning` |  |
| 64 | `boolean dead` |  |
| 69 | `private final EnumMap<KeyCode, Hold> keysDown` | The keys down (modifiers aside), each from its first press to its own release. |
| 72 | `private boolean typedHeld` | The last key press was held back: its typed character goes too. |
| 75 | `private Window gestureWindow` | The gesture: the window its first press was in, the nodes it landed in (the target up to the scene and window), how they were drawn, and the reading. |
| 76 | `private List<Object> gestureChain` |  |
| 77 | `private List<String> gestureLook` |  |
| 78 | `private Object gestureMeaning` |  |
| 81 | `private final EnumSet<MouseButton> pressesHeld` | The buttons whose press was held back, until their release; those whose click is to be held back; and those let go whose click is still to come (in the turn of their release, as the scene sends it). |
| 85 | `private int releases` | Releases heard: a click still due lapses when the turn of the last release is over, as one that came by another road (a handler called by hand) never comes. |
| 88 | `private int heldBack` | How many presses the fence has held back since it was made: what a harness reads to see it worked. |
| 91 | `private final Set<Window> guarded` | The windows wrapped. |
| 103 | `private final WeakReference<InputFence> fence` |  |
| 104 | `private final WeakReference<Window> stage` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 56 | 219 | **type** `final class InputFence` | The window's input fence: a key held down acts once, and the second click of a double-click acts only on what the first press found, as it was then. |
| 62 | 5 | **type** `private static final class Hold` | A key down: the reading at its first press, and whether its repeats are held back from here on. |
| 65 | 1 | `Hold(Object meaning)` _(in InputFence.Hold)_ |  |
| 94 | 6 | `void install(Window stage, Supplier<Object> meaning)` | On this stage and every window it comes to own, before anything in them hears a key or the pointer. |
| 102 | 11 | **type** `private static final class Owned implements ListChangeListener<Window>` | The stage's popups wrapped as they open; held weakly, so a window gone does not keep its fence. |
| 105 | 1 | `Owned(InputFence fence, Window stage)` _(in InputFence.Owned)_ |  |
| 106 | 6 | `public void onChanged(Change<? extends Window> c)` _(in InputFence.Owned)_ |  |
| 114 | 5 | `private static boolean ownedBy(Window w, Window stage)` |  |
| 120 | 10 | `private void guard(Window w)` |  |
| 132 | 1 | `int heldBack()` | How many presses it has held back. |
| 135 | 8 | `void forget()` | Everything down and the gesture forgotten, as if the fence had seen none of it: the mutation a harness plays a pair under to show it red without the fence. |
| 144 | 5 | `private boolean holds(Event e, Window w)` |  |
| 150 | 26 | `private boolean key(KeyEvent e)` |  |
| 177 | 28 | `private boolean mouse(MouseEvent e, Window w)` |  |
| 206 | 25 | `private boolean pressed(MouseEvent e, Window w)` |  |
| 232 | 10 | `private static boolean down(MouseEvent e, MouseButton b)` |  |
| 244 | 11 | `private static List<Object> chain(Object target, Window w)` | The target, the nodes it hangs from, its scene and window. |
| 257 | 6 | `private static boolean shown(List<Object> chain)` | Every node of the chain still in the scene it was in, and shown. |
| 265 | 9 | `private static List<String> look(List<Object> chain)` | How the chain's nodes are drawn: each one's own style and words. |

