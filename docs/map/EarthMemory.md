# EarthMemory.java - 95 lines · 8 methods · 0 constants · model

`ham/citybuildersim/EarthMemory.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> A memory of the Earth's that the threads reading it share: the last so many things made, by key, the least recently asked for let go past
> them - and the ceiling that each of the Earth's locks is held at.
> 
> WHY (MWT1, 2026-11-30). The month, the screen, the map's worker, the planet's picture and the land quotes' threads all ask these memories,
> and some of them run at the least priority. A thread of least priority that holds a lock another waits for holds it up for as long as the
> machine leaves it unrun: with the planet's picture made by threads of least priority the screen waited 110 s of 616 behind them
> (EarthData's THREADS; docs/queue/MWT1-notes.md). So none of the Earth's locks is held under NORM_PRIORITY, whoever holds it, and none is
> held over a read of the file. A memory is looked up with no lock at all - a land quote's rows look up tens of thousands of tiles, and stay at
> the least priority while they do (WN5d) - and what is not kept is made outside it (twice at worst, the same both times: all of it is the
> data's and the key's).

**Uses:** [Kept](Kept.md) (6)

**Used by (8):** [CityLand](CityLand.md), [EarthData](EarthData.md), [EarthTerrain](EarthTerrain.md), [Geology](Geology.md), [GlobePicture](GlobePicture.md), [MapWaitCheck](MapWaitCheck.md), [TileGround](TileGround.md), [World](World.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 25 | `final V value` |  |
| 26 | `volatile long asked` |  |
| 36 | `private final int most` |  |
| 37 | `private final ConcurrentHashMap<K, Kept<V>> kept` |  |
| 38 | `private final AtomicLong askings` |  |
| 39 | `private final AtomicBoolean lettingGo` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 75 | **type** `final class EarthMemory<K, V>` | A memory of the Earth's that the threads reading it share: the last so many things made, by key, the least recently asked for let go past them - and the ceiling that each of the Earth's locks is held at. |
| 24 | 9 | **type** `private static final class Kept<V>` | A thing kept, and when it was last asked for, by the memory's count of askings. |
| 28 | 4 | `Kept(V value, long asked)` _(in EarthMemory.Kept)_ |  |
| 34 | 1 | **type** `private record Aged<K>(K key, long asked)` |  |
| 42 | 4 | `EarthMemory(int first, int most)` | A memory of the last `most` things asked for, its table sized for `first` of them. |
| 48 | 6 | `V get(K key)` | What is kept under a key, null for nothing: no lock. |
| 56 | 15 | `void put(K key, V value)` | Keeps a thing under a key; past the most, the least recently asked for are let go, a sixteenth of the most at a time. |
| 72 | 7 | `private void letGo()` |  |
| 81 | 1 | `void forgetForTest()` | Nothing kept, as at the game's start: a check's. |
| 84 | 6 | `static int ceiling()` | Lifts this thread to NORM_PRIORITY if it is under it and returns what it was, for backTo(): while it holds one of the Earth's locks, or another waits for what it reads. |
| 92 | 3 | `static void backTo(int was)` | This thread back at the priority ceiling() found it at. |

