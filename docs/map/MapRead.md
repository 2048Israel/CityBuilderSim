# MapRead.java - 90 lines · 5 methods · 0 constants · interface

`ham/citybuildersim/ui/MapRead.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> One current map input's complete answer, handed from a worker to the screen (MWT2).
> 
> WHY THIS EXISTS. A late hover must never replace a newer one, and a cold or failed read must never be retried every frame.
> Only the screen touches the key and answer; the worker sees a volatile ticket, skips superseded jobs, and publishes through
> the screen's queue. Forgetting interrupts nobody and waits for nothing. A different key, or forgetting, permits a retry.

**Used by (2):** [MapView](MapView.md), [MapWaitBench](MapWaitBench.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 16 | `private final Executor away` |  |
| 17 | `private final Consumer<Runnable> back` |  |
| 18 | `private final Runnable ready` |  |
| 19 | `private Object key` |  |
| 20 | `private volatile Object ticket` |  |
| 23 | `private volatile Request<T> request` |  |
| 24 | `private T answer` |  |
| 25 | `private boolean pending` |  |
| 26 | `private java.util.Map<Object, T> pinned` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 76 | **type** `final class MapRead<T>` | One current map input's complete answer, handed from a worker to the screen (MWT2). |
| 22 | 1 | **type** `private record Request<T>(Object ticket, Object key, Supplier<T> read)` | Queued jobs keep a ticket alone; only the latest preparation and an active reader can retain copied land. |
| 28 | 5 | `MapRead(Executor away, Consumer<Runnable> back, Runnable ready)` |  |
| 35 | 35 | `T get(Object wanted, Supplier<Supplier<T>> prepare)` | Prepare a copied input here, read it there, publish only for the ticket still current here. |
| 71 | 8 | `void forget()` |  |
| 80 | 1 | `boolean pending()` |  |
| 83 | 7 | `void pin(boolean on)` | A replay's load keeps every complete answer it visits until the move ends, just as the picture caches do. |

