# MapRead.java - 66 lines · 4 methods · 0 constants · interface

`ham/citybuildersim/ui/MapRead.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> One current map input's complete answer, handed from a worker to the screen (MWT2).
> 
> WHY THIS EXISTS. A late hover must never replace a newer one, and a cold or failed read must never be retried every frame.
> Only the screen touches the key and answer; the worker sees a volatile ticket, skips superseded jobs, and publishes through
> the screen's queue. Forgetting interrupts nobody and waits for nothing. A different key, or forgetting, permits a retry.

**Used by (1):** [MapView](MapView.md)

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

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 52 | **type** `final class MapRead<T>` | One current map input's complete answer, handed from a worker to the screen (MWT2). |
| 24 | 5 | `MapRead(Executor away, Consumer<Runnable> back, Runnable ready)` |  |
| 31 | 26 | `T get(Object wanted, Supplier<Supplier<T>> prepare)` | Prepare a copied input here, read it there, publish only for the ticket still current here. |
| 58 | 6 | `void forget()` |  |
| 65 | 1 | `boolean pending()` |  |

