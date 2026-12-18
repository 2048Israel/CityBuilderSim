# GoalCard.java - 212 lines · 9 methods · 3 constants · interface

`ham/citybuildersim/ui/GoalCard.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The city's first goal on the map (FG1, Jerus 2026-12-11): a card under the needs sidebar, its width, naming the next
> city region of the Rankings to pass in people - "NEXT TO PASS · Hobart · 60,001 people" - with a bar of how far the
> city is to it and the city's own people beside the bar; once the city passes it, the next one up. A click opens the
> Rankings on people with that region open.
> 
> <p>WHY. A new player at thirty minutes cannot tell whether the city is doing well. The words of the first hour are
> TOUR1's (FirstHour: the advice box, the tour, the header's labels), so the goal stands beside them, in a card of its own
> and in no text of theirs: under NEEDS, at the window's right edge, where it is in sight on the map and beside a page in
> the panel. Under the wide sheet, on the menu and in cinematic mode it is away, as the bar's words are. Nothing is worked
> out here: the goal, its words and its hover are FirstGoal's.

**Uses:** [Kept](Kept.md) (17), [FirstGoal](FirstGoal.md) (14), [Palette](Palette.md) (8), [NeedsBar](NeedsBar.md) (7), [UserInterface](UserInterface.md) (2), [FirstHour](FirstHour.md) (1), [MapView](MapView.md) (1), [WorldMeasures](WorldMeasures.md) (1)

**Used by (2):** [Frame](Frame.md), [NeedsBench](NeedsBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `GoalCard.GAP` | `8` | The gap between the needs sidebar's foot and the card. |
| 32 | `GoalCard.BAR` | `3` | The bar's height: how far the city is to the region. |
| 35 | `GoalCard.SIDE_LEFT` | `12, SIDE_RIGHT = 10` | The card's padding either side: the room its words have is NeedsBar.WIDTH less both. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 37 | `private final UserInterface ui` |  |
| 40 | `final VBox box` | The card: its head, the region's name, its people, the bar and the city's own people; at the stage's top right, under the needs sidebar. |
| 42 | `private final Kept.Pool pool` |  |
| 45 | `private FirstGoal.Goal goal` | The goal as it was last read, for the click and the checks; null before the first draw. |
| 48 | `private FirstGoal.Goal goalAs` | A fixture's goal drawn in place of the city's (NeedsBarCheck 10: every region's words in the card), null for the city's own. |
| 51 | `Label head, name, figure, yours` | The labels as they were last drawn, for the checks: the head, the name, the figure and the city's own. |
| 54 | `Region fill` | The bar's fill as it was last drawn, for the checks. |
| 88 | `private javafx.scene.Node key` | The map's key, watched (MapView.legendNode()): it stands at the ground's foot left of the zoom, and at 1536x864 its top reaches up into the card's place. |
| 91 | `private boolean wanted, covered` | Whether the frame wants the card (place()'s `shown`), and whether the key now covers its place. |
| 93 | `private final javafx.beans.InvalidationListener keyMoved` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 26 | 187 | **type** `final class GoalCard` | The city's first goal on the map (FG1, Jerus 2026-12-11): a card under the needs sidebar, its width, naming the next city region of the Rankings to pass in people - "NEXT TO PASS · Hobart · 60,001 people" - with a bar... |
| 56 | 26 | `GoalCard(UserInterface ui, NeedsBar needs, Region zoom)` |  |
| 103 | 12 | `void place(MapView map, NeedsBar needs, boolean shown)` | The card for the frame as it is laid now, with every redraw, straight after the needs sidebar's place(): shown where the bar is shown with its words, read and drawn then, at the bar's own margin. |
| 116 | 12 | `private void watch(javafx.scene.Node k)` |  |
| 134 | 8 | `private void cover()` | The card shown where the frame wants it and the key does not cover its place. |
| 144 | 1 | `boolean covered()` | Whether the map's key covers the card's place now, so it stands aside (for the checks). |
| 146 | 44 | `private void draw()` |  |
| 192 | 5 | `void open()` | The click: the Rankings on people, with the region to pass open (past the top, the largest). |
| 199 | 1 | `FirstGoal.Goal goal()` | The goal as it was last drawn, for the checks. |
| 205 | 7 | `void goalAs(FirstGoal.Goal g)` | A fixture's goal in place of the city's (NeedsBench.goalAs()), drawn in the card at once where it stands, the rest of the window untouched (NeedsBarCheck 10 walks all 63 goals); null for the city's own again from the ... |

