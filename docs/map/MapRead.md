# MapRead.java - 104 lines · 8 methods · 0 constants · interface

`ham/citybuildersim/ui/MapRead.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> One current map input's complete answer, handed from a worker to the screen (MWT2).
> 
> WHY THIS EXISTS. A late hover must never replace a newer one, and a cold or failed read must never be retried every frame.
> Only the screen touches the key and answer; the worker takes the latest request and publishes through the screen's queue.
> At most one job waits behind an active reader. Forgetting interrupts nobody and waits for nothing. A different key,
> forgetting, or a caller explicitly retrying a failure permits another read.

**Used by (2):** [MapView](MapView.md), [MapWaitBench](MapWaitBench.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `private final Executor away` |  |
| 20 | `private final Consumer<Runnable> back` |  |
| 21 | `private final Runnable ready` |  |
| 22 | `private Object key` |  |
| 23 | `private volatile Object ticket` |  |
| 26 | `private final AtomicReference<Request<T>> request` |  |
| 27 | `private final AtomicBoolean queued` |  |
| 28 | `private T answer` |  |
| 29 | `private boolean pending` |  |
| 30 | `private java.util.Map<Object, T> pinned` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 87 | **type** `final class MapRead<T>` | One current map input's complete answer, handed from a worker to the screen (MWT2). |
| 25 | 1 | **type** `private record Request<T>(Object ticket, Object key, Supplier<T> read)` | Only the latest preparation and an active reader can retain copied land. |
| 32 | 5 | `MapRead(Executor away, Consumer<Runnable> back, Runnable ready)` |  |
| 39 | 16 | `T get(Object wanted, Supplier<Supplier<T>> prepare)` | Prepare a copied input here, read it there, publish only for the ticket still current here. |
| 56 | 21 | `private void read()` |  |
| 78 | 8 | `void forget()` |  |
| 87 | 1 | `boolean pending()` |  |
| 89 | 1 | `boolean failed()` |  |
| 92 | 3 | `void retryFailed()` | Let the next get try again without discarding a pending read, an answer or any pinned answers. |
| 97 | 7 | `void pin(boolean on)` | A replay's load keeps every complete answer it visits until the move ends, just as the picture caches do. |

