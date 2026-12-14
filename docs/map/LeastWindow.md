# LeastWindow.java - 119 lines · 7 methods · 1 constants · interface

`ham/citybuildersim/ui/LeastWindow.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The least the game's window is let be: the scene, what the player sees, at least WIDE x HIGH logical px, or what the visual
> bounds of the screen the window is on leave where they are smaller, kept as the window moves between screens and scales.
> 
> WHY: REV-TOUR2 delta 11. The least was read once, from the primary screen, and set as the stage's size. JavaFX turns a stage's
> least into physical px when it is set (WindowStage.setMinimumSize) and never again, so a window moved from a 200% screen to a
> 100% one kept a 1920 x 1080 physical least on a 1366 x 768 screen. And a stage's size counts its frame and title bar, which the
> player does not see.

**Used by (4):** [ConsoleBench](ConsoleBench.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 25 | `LeastWindow.WIDE` | `960, HIGH = 540` | The least the scene is let be, in logical px: a 1080p screen at 200% scaling (REV-TOUR2 delta 10, as revised). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `private final Stage stage` |  |
| 66 | `private final Function<Stage, Room> rooms` |  |
| 67 | `private final InvalidationListener look` |  |
| 68 | `private Room applied` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 98 | **type** `public final class LeastWindow` | The least the game's window is let be: the scene, what the player sees, at least WIDE x HIGH logical px, or what the visual bounds of the screen the window is on leave where they are smaller, kept as the window moves ... |
| 28 | 1 | **type** `public record Room(Rectangle2D visual, double scaleX, double scaleY, double frameW, double frameH)` | What the window's screen and frame give it: the screen's visual bounds (logical px), the window's output scale, and the frame round the scene (logical px). |
| 34 | 4 | `public static double[] least(Room r)` | The stage's least in a room: the scene WIDE x HIGH with the frame round it, or the screen's visual bounds where they are smaller; {wide, high} in logical px, then {wide, high} in physical px, as JavaFX sends them to t... |
| 40 | 13 | `public static int holding(List<Rectangle2D> screens, double x, double y, double w, double h)` | Which of these screens' bounds holds the most of a window at x, y, w wide and h high: its index, or -1 where none holds any of it. |
| 55 | 9 | `public static Room roomOf(Stage s)` | The room of the screen the stage is on (the one holding the most of it, else the primary), at the stage's own output scale, with the frame its scene leaves. |
| 71 | 3 | `public static LeastWindow keep(Stage stage)` | The least kept on this stage from now on, from the screen it is on. |
| 76 | 22 | `LeastWindow(Stage stage, Function<Stage, Room> rooms)` | The least kept on this stage from the room this gives (a bench's own rooms; the game's is roomOf). |
| 99 | 5 | `private void hook(Scene scene)` |  |
| 109 | 10 | `void apply()` | The least set again where the window's room has changed. |

