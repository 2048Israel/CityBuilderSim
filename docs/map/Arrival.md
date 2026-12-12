# Arrival.java - 196 lines · 13 methods · 4 constants · interface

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
> Timeline and Transition while it plays, less a toast's timer far from its fade: moving(), SCT1) and the window's nodes, their bounds and their words as they were. An animation that plays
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

**Uses:** [UserInterface](UserInterface.md) (4), [MapView](MapView.md) (2), [GlobePicture](GlobePicture.md) (2), [FollowBench](FollowBench.md) (1)

**Used by (2):** [FrameBench](FrameBench.md), [SteadyBench](SteadyBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `Arrival.LOOK_MS` | `40` | How far apart the looks are (ms): two or three of the toolkit's pulses. |
| 45 | `Arrival.ARRIVED_LOOKS` | `2` | The looks in a row that find the page still before it has arrived. |
| 48 | `Arrival.LIMIT_MS` | `30_000` | The longest a page's work may take to come back after a press (ms) before the bench fails: over thirty times the longest any bench's work was out on the loaded laptop (904 ms, the map's view in BorrowScreenCheck; SSP1). |
| 158 | `Arrival.OWNERS` | `new java.util.HashMap<>()` | Each receiver class's enclosing-instance field; read on the FX thread alone, as RECEIVERS is (moving() runs inside FollowBench.fx). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 156 | `private static Field RECEIVER_LIST` |  |
| 175 | `private static Field RECEIVERS` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 37 | 160 | **type** `public final class Arrival` | A bench's wait for a page to arrive after a press: until its work is back and nothing moves on it, or, once its work is back, the bench's old fixed wait, whichever comes first; work not back by LIMIT_MS fails the benc... |
| 39 | 1 | `private Arrival()` |  |
| 54 | 3 | `public static long await(UserInterface ui, Stage stage, int mostMs) throws Exception` | Waits for the page on the stage to arrive (above), at most mostMs once its work is back; returns the ms it waited. |
| 59 | 18 | `static long await(UserInterface ui, Stage stage, int mostMs, int limitMs) throws Exception` | ...with its own limit, for Arrival's check (FrameBench.workHeld()). |
| 82 | 6 | `static String out(long jobs, boolean picture, boolean mapLacking)` | What of the page's work is not back, or null: the workers' jobs, a planet's picture (being made, or made since the last look: its end comes after the replies it told were queued, so the next look, queued after this on... |
| 90 | 4 | `static boolean mapLacking(UserInterface ui)` | Whether the map is in sight and its view lacks something (MapView.viewSettled(), as MapWaitBench and ReplayMoveProbe wait on it). |
| 104 | 4 | `static long moving(int mostMs)` | The animations playing that can still move the page before the wait would have ended: playing() less the toasts still in their hold with more than mostMs of it left (toastsHolding()); -1 unread, so never quiet. |
| 115 | 17 | `static int toastsHolding(int marginMs)` | The toasts' timers among the animations playing that are still in their hold with more than marginMs of it left (holding()), the toast on the stack or not: one pushed off it by a newer toast, or cleared from it, keeps... |
| 134 | 6 | `static boolean holding(SequentialTransition life, int marginMs)` | Whether `life` is a toast's timer (UserInterface.toastLives(): a pause, then the fade of a toast that carries it) playing in its pause with more than marginMs of it left. |
| 142 | 4 | `private static Object owner(Object receiver) throws IllegalAccessException` | The object a pulse receiver works for (its enclosing instance), or null. |
| 147 | 8 | `private static Field enclosing(Class<?> c)` |  |
| 161 | 13 | `static long playing()` | The animations playing: the primary timer's pulse receivers (javafx.graphics' AbstractPrimaryTimer.receiversLength); -1 unread, so never quiet. |
| 178 | 7 | `static long print(Stage stage)` | The window's nodes as they stand: each node, its place and size, whether it shows, and its words, folded into one number. |
| 186 | 10 | `private static void fold(Node n, long[] h)` |  |

