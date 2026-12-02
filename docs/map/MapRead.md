# MapRead.java - 82 lines · 5 methods · 0 constants · interface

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
| 21 | `private T answer` |  |
| 22 | `private boolean pending` |  |
| 23 | `private java.util.Map<Object, T> pinned` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 68 | **type** `final class MapRead<T>` | One current map input's complete answer, handed from a worker to the screen (MWT2). |
| 25 | 5 | `MapRead(Executor away, Consumer<Runnable> back, Runnable ready)` |  |
| 32 | 31 | `T get(Object wanted, Supplier<Supplier<T>> prepare)` | Prepare a copied input here, read it there, publish only for the ticket still current here. |
| 64 | 7 | `void forget()` |  |
| 72 | 1 | `boolean pending()` |  |
| 75 | 7 | `void pin(boolean on)` | A replay's load keeps every complete answer it visits until the move ends, just as the picture caches do. |

