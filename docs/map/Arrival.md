# Arrival.java - 112 lines · 7 methods · 4 constants · interface

`ham/citybuildersim/ui/Arrival.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> A bench's wait for a page to arrive after a press: until nothing is left to happen on it, or the bench's old fixed wait, whichever
> comes first.
> 
> WHY (SSP1, 2026-12-10). The benches slept a fixed time after every press and every page they opened (FrameBench.ARRIVE_MS, 600 ms;
> SteadyBench.ARRIVE_MS, 1,500 ms): on the quiet gate box about 2,200 s of the gate's 9,784 s of harness time was a bench asleep,
> while most pages are done in two pulses. A page has arrived when ARRIVED_LOOKS looks in a row, LOOK_MS apart, find all of:
> no animation playing (the toolkit's pulse receivers, which every Timeline and Transition is while it plays: a dial's arc, a count,
> a fade, a toast's life), none of the interface's own worker threads running (the map's, its quotes' and drafts', the founding
> screen's, the globe's, the rankings'), the map lacking nothing of its view (or its frame count unmoved), and the window's nodes, their
> bounds and their words as they were. Anything still to come keeps the wait to the old length, so a page reads no sooner than it settled, and never later than it
> read before.

**Uses:** [UserInterface](UserInterface.md) (2), [FollowBench](FollowBench.md) (1), [MapView](MapView.md) (1)

**Used by (2):** [FrameBench](FrameBench.md), [SteadyBench](SteadyBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `Arrival.LOOK_MS` | `40` | How far apart the looks are (ms): two or three of the toolkit's pulses. |
| 32 | `Arrival.ARRIVED_LOOKS` | `2` | The looks in a row that find the page still before it has arrived. |
| 35 | `Arrival.WORKERS` | `{ "city-map", "land-quote", "land-drafts", "founding-", "globe-", "rankings-" }` | The interface's worker threads, by the start of their names: one running is work the page has still to show. |
| 91 | `Arrival.SETTLED` | `- 2` | frames()'s word for a map whose view lacks nothing. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 72 | `private static Field RECEIVERS` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 89 | **type** `public final class Arrival` | A bench's wait for a page to arrive after a press: until nothing is left to happen on it, or the bench's old fixed wait, whichever comes first. |
| 26 | 1 | `private Arrival()` |  |
| 41 | 15 | `public static long await(UserInterface ui, Stage stage, int mostMs) throws Exception` | Waits, at most mostMs, for the page on the stage to arrive (above). |
| 58 | 13 | `static long playing()` | The animations playing: the primary timer's pulse receivers (javafx.graphics' AbstractPrimaryTimer.receiversLength); -1 unread, so never quiet. |
| 75 | 8 | `static boolean working()` | Whether one of the interface's workers is running a task (RUNNABLE; an idle one waits on its queue). |
| 85 | 4 | `static long frames(UserInterface ui)` | The map's frames drawn while its view lacks something (MapView.viewSettled(), as MapWaitBench and ReplayMoveProbe wait on it); SETTLED once it lacks nothing, its boats and trains moving on; -1 with no map. |
| 94 | 7 | `static long print(Stage stage)` | The window's nodes as they stand: each node, its place and size, whether it shows, and its words, folded into one number. |
| 102 | 10 | `private static void fold(Node n, long[] h)` |  |

