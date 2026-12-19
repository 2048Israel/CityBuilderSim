# LeastWindow.java - 171 lines · 11 methods · 1 constants · interface

`ham/citybuildersim/ui/LeastWindow.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The least the game's window is let be: the scene, what the player sees, at least WIDE x HIGH logical px, or what the visual
> bounds of the screen the window is on leave where they are smaller, kept as the window moves between screens and scales.
> 
> WHY: REV-TOUR2 delta 11. The least was read once, from the primary screen, and set as the stage's size. JavaFX turns a stage's
> least into physical px when it is set (WindowStage.setMinimumSize) and never again, so a window moved from a 200% screen to a
> 100% one kept a 1920 x 1080 physical least on a 1366 x 768 screen. And a stage's size counts its frame and title bar, which the
> player does not see. Delta 12: that frame, read as the stage less its scene, was read while the window grew to its least, when
> the stage's size has changed and the scene's not yet, so each read asked for a frame more, up to the screen's edge; and a
> least of the screen's visual bounds could be a physical px past its work area, which JavaFX gives in whole logical px.

**Used by (7):** [ConsoleBench](ConsoleBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [KeptCheck](KeptCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 27 | `LeastWindow.WIDE` | `1280, HIGH = 720` | The least the scene is let be, in logical px: a 1080p screen at 150% scaling, the smallest real screen (WIN1, Jerus 2026-12-16: "Yes, 1280×720"; 960 x 540 from REV-TOUR2 delta 10). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 95 | `private final Stage stage` |  |
| 96 | `private final Function<Stage, Room> rooms` |  |
| 97 | `private final InvalidationListener look` |  |
| 98 | `private Room applied` |  |
| 99 | `private boolean applying, again` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 148 | **type** `public final class LeastWindow` | The least the game's window is let be: the scene, what the player sees, at least WIDE x HIGH logical px, or what the visual bounds of the screen the window is on leave where they are smaller, kept as the window moves ... |
| 30 | 6 | **type** `public record Room(Rectangle2D visual, double screenX, double screenY, double scaleX, double scaleY, double...` | What the window's screen and frame give it: the screen's visual bounds (logical px) and its own scale, the window's output scale, and the frame round the scene (logical px). |
| 32 | 3 | `public Room(Rectangle2D visual, double scaleX, double scaleY, double frameW, double frameH)` _(in LeastWindow.Room)_ | A room whose screen is at the window's own scale. |
| 42 | 4 | `public static double[] least(Room r)` | The stage's least in a room: the scene WIDE x HIGH with the frame round it, or what the screen's visual bounds hold (cap) where that is smaller; {wide, high} in logical px, then {wide, high} in physical px as JavaFX s... |
| 54 | 4 | `public static double cap(double visual, double screen, double scale)` | The most of a screen's visual length a least may take: whole logical px at the window's scale whose physical px stay inside the work area. |
| 60 | 13 | `public static int holding(List<Rectangle2D> screens, double x, double y, double w, double h)` | Which of these screens' bounds holds the most of a window at x, y, w wide and h high: its index, or -1 where none holds any of it. |
| 75 | 7 | `public static Room roomOf(Stage s)` | The room of the screen the stage is on (the one holding the most of it, else the primary), at that screen's scale and the stage's own, with its frame. |
| 88 | 6 | `public static double[] frameOf(Stage s)` | The frame round a shown stage's scene {wide, high}, from where the scene lies in the window: its left edge twice across (the side borders), its top and that edge down (the title bar and the borders). |
| 102 | 3 | `public static LeastWindow keep(Stage stage)` | The least kept on this stage from now on, from the screen it is on. |
| 107 | 22 | `LeastWindow(Stage stage, Function<Stage, Room> rooms)` | The least kept on this stage from the room this gives (a bench's own rooms; the game's is roomOf). |
| 130 | 5 | `private void hook(Scene scene)` |  |
| 140 | 16 | `void apply()` | The least set again where the window's room has changed. |
| 161 | 10 | `private void write()` | The least for the room as it stands. |

