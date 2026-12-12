# Arrival.java - 127 lines · 8 methods · 3 constants · interface

`ham/citybuildersim/ui/Arrival.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> A bench's wait for a page to arrive after a press: until its work is back and nothing moves on it, or, once its work is back, the
> bench's old fixed wait, whichever comes first; work not back by LIMIT_MS fails the bench, saying what is still out.
> 
> WHY (SSP1, 2026-12-10). The benches slept a fixed time after every press and every page they opened (FrameBench.ARRIVE_MS, 600 ms;
> SteadyBench.ARRIVE_MS, 1,500 ms): on the quiet gate box about 2,200 s of the gate's 9,784 s of harness time was a bench asleep,
> while most pages are done in two pulses. A page's work is back when no job handed to the interface's workers is still to be done
> (MapView.Worker.open(): the map's, its quotes' and drafts', the founding screen's, the rankings'), no planet's picture is being made
> (GlobePicture.making()), and the map, if it is in sight, lacks nothing of its view (MapView.viewSettled()). The page has arrived
> when, its work back, ARRIVED_LOOKS looks in a row, LOOK_MS apart, find no animation playing (the toolkit's pulse receivers: every
> Timeline and Transition while it plays) and the window's nodes, their bounds and their words as they were. An animation that plays
> on (a caret's blink) keeps the wait to the old length, as the fixed wait read it.
> WHY the work is read, not the threads (REV-SSP1, 2026-12-10): the wait took a worker for idle unless its thread was RUNNABLE, so a
> job waiting inside one (EarthData's read waits) counted as no work; and a map whose frame count stood still passed while its view
> still lacked pictures. A page was read before its work came back, which the fixed wait could not see either; now it is waited
> for, and a page whose work never comes back fails its bench, never hangs it.
> WHY the work is read with the page, on the FX thread (REV-SSP1's re-check, 2026-12-10): read after it, a job that ended between
> the two reads was gone from the count while its reply, and any further job the reply hands in, still waited on the FX thread, and
> the old page was taken for arrived. A job now counts until its end has reached the FX thread (MapView.Worker.afterExecute()), and a
> planet's picture until a look after it was made (GlobePicture.made(), counted in one locked step with its making's end, so no look
> finds neither), so a look with no work out has every reply on its page.

**Uses:** [UserInterface](UserInterface.md) (3), [MapView](MapView.md) (2), [GlobePicture](GlobePicture.md) (2), [FollowBench](FollowBench.md) (1)

**Used by (2):** [FrameBench](FrameBench.md), [SteadyBench](SteadyBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `Arrival.LOOK_MS` | `40` | How far apart the looks are (ms): two or three of the toolkit's pulses. |
| 41 | `Arrival.ARRIVED_LOOKS` | `2` | The looks in a row that find the page still before it has arrived. |
| 44 | `Arrival.LIMIT_MS` | `30_000` | The longest a page's work may take to come back after a press (ms) before the bench fails: over thirty times the longest any bench's work was out on the loaded laptop (904 ms, the map's view in BorrowScreenCheck; SSP1). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 106 | `private static Field RECEIVERS` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 33 | 95 | **type** `public final class Arrival` | A bench's wait for a page to arrive after a press: until its work is back and nothing moves on it, or, once its work is back, the bench's old fixed wait, whichever comes first; work not back by LIMIT_MS fails the benc... |
| 35 | 1 | `private Arrival()` |  |
| 50 | 3 | `public static long await(UserInterface ui, Stage stage, int mostMs) throws Exception` | Waits for the page on the stage to arrive (above), at most mostMs once its work is back; returns the ms it waited. |
| 55 | 18 | `static long await(UserInterface ui, Stage stage, int mostMs, int limitMs) throws Exception` | ...with its own limit, for Arrival's check (FrameBench.workHeld()). |
| 78 | 6 | `static String out(long jobs, boolean picture, boolean mapLacking)` | What of the page's work is not back, or null: the workers' jobs, a planet's picture (being made, or made since the last look: its end comes after the replies it told were queued, so the next look, queued after this on... |
| 86 | 4 | `static boolean mapLacking(UserInterface ui)` | Whether the map is in sight and its view lacks something (MapView.viewSettled(), as MapWaitBench and ReplayMoveProbe wait on it). |
| 92 | 13 | `static long playing()` | The animations playing: the primary timer's pulse receivers (javafx.graphics' AbstractPrimaryTimer.receiversLength); -1 unread, so never quiet. |
| 109 | 7 | `static long print(Stage stage)` | The window's nodes as they stand: each node, its place and size, whether it shows, and its words, folded into one number. |
| 117 | 10 | `private static void fold(Node n, long[] h)` |  |

