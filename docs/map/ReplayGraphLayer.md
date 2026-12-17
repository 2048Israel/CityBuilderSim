# ReplayGraphLayer.java - 225 lines · 10 methods · 6 constants · interface

`ham/citybuildersim/ui/ReplayGraphLayer.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The faint GDP and population lines behind the city in a replay (TR1, 2026-10-31): one mouse-transparent canvas laid over the
> window's content and under the time bar, drawn from the recording's first month to the month on screen and scaled to the whole
> recording, so a line rises as time plays - the 0:54-1:35 shot. It stays in cinematic mode: it is part of the shot. The
> arithmetic (which points, how high, the figure at the head) is {@link ReplayGraphs}; this draws it.
> 
> <p>The look: wide soft lines across the lower two thirds of the window at about a third of full opacity, a faint fill under each,
> a dot and a small label at each head with its figure (the game's own formatters, Money). The colours are the output and people
> areas' (Palette.BUSINESS and Palette.PEOPLE). Redrawn only when the month on screen, the window's size or the room the bar
> takes changes, never on a frame that has nothing new.
> 
> WHY (TR1): Jerus's trailer wants "GDP and population graphs rising faintly behind" the city while it expands; the screens' own
> charts are for reading, and these are for looking at.

**Uses:** [ReplayGraphs](ReplayGraphs.md) (7), [Palette](Palette.md) (3), [ReplayMode](ReplayMode.md) (2), [UserInterface](UserInterface.md) (2), [ReplayCity](ReplayCity.md) (2), [HistorySave](HistorySave.md) (2), [Money](Money.md) (2)

**Used by (1):** [ReplayMode](ReplayMode.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `ReplayGraphLayer.LINE_ALPHA` | `0.35` | How opaque a line is: 0.35 - the brief's "about 30-40%": faint enough to sit behind the city. |
| 38 | `ReplayGraphLayer.FILL_ALPHA` | `0.12` | The fill under a line is this opaque at the line and fades to nothing at the baseline: 0.12. |
| 41 | `ReplayGraphLayer.LINE_SHARE` | `0.0075` | A line's width as a share of the window's height, at least 3 px: 0.0075, 8 px in a 1080 window. |
| 44 | `ReplayGraphLayer.TOP_SHARE` | `0.34` | The lines stand between these shares of the window's height from its top: the lower two thirds, 0.34 to the baseline. |
| 47 | `ReplayGraphLayer.LEFT_SHARE` | `0.04, RIGHT_SHARE = 0.12` | The room kept at the left and the right of the window, as shares of its width: the head's label needs the right's. |
| 50 | `ReplayGraphLayer.POINTS_MOST` | `1500` | At most this many points are drawn a line; a recording of thousands of months is stepped over. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 52 | `private final ReplayMode mode` |  |
| 53 | `private final UserInterface ui` |  |
| 54 | `private Canvas canvas` |  |
| 55 | `private boolean on` |  |
| 56 | `private ReplayGraphs.Line people, output` |  |
| 57 | `private ReplayCity city` |  |
| 58 | `private HistorySave source` |  |
| 59 | `private Object sourceGame` |  |
| 60 | `private int sourceMonth` |  |
| 61 | `private boolean sourceWhole` |  |
| 62 | `private double bottomInset` |  |
| 63 | `private int drawnMonth` |  |
| 64 | `private double drawnW` |  |
| 84 | `private int firstMonth, lastMonth` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 32 | 194 | **type** `final class ReplayGraphLayer` | The faint GDP and population lines behind the city in a replay (TR1, 2026-10-31): one mouse-transparent canvas laid over the window's content and under the time bar, drawn from the recording's first month to the month... |
| 66 | 4 | `ReplayGraphLayer(ReplayMode mode, UserInterface ui)` |  |
| 71 | 1 | `boolean isOn()` |  |
| 74 | 9 | `void load(ReplayCity city)` | The recording's bounds stay fixed; its full graph source must belong to the loaded city. |
| 87 | 14 | `private void refreshLines()` | A seek can change the city context; the ordinary owned master keeps its already-built line arrays. |
| 103 | 17 | `boolean toggle()` | G: the lines on or off. |
| 122 | 8 | `void leave()` | The replay is left: the canvas comes off the window, the switch goes back to off for the next one. |
| 132 | 1 | `Node layer()` | The canvas, or null before the graphs were first switched on (ReplayMode tells the Reenactor never to pick it). |
| 135 | 11 | `void keepUnder(Node bar)` | The canvas kept just under the node it is given (the ghost layer, which lies just under the time bar) in the window's stack, above the content and the expanded map. |
| 148 | 13 | `void frame(int month, double barRoom)` | A frame: the lines drawn again if the month on screen, the window or the bar's room moved. |
| 162 | 63 | `private void draw(int month, double w, double h)` |  |

