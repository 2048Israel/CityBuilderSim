# EarthMemory.java - 67 lines · 6 methods · 0 constants · model

`ham/citybuildersim/EarthMemory.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> A memory of the Earth's that the threads reading it share: the last so many things made, by key, the least recently asked for let go past
> them - and the ceiling that its lock, and each of the Earth's locks, is held at.
> 
> WHY (MWT1, 2026-11-30). The month, the screen, the map's worker, the planet's picture and the land quotes' threads all ask these memories,
> and some of them run at the least priority. A thread of least priority that holds a lock another waits for holds it up for as long as the
> machine leaves it unrun: with the planet's picture made by threads of least priority the screen waited 110 s of 616 behind them
> (EarthData's THREADS; docs/queue/MWT1-notes.md). So none of the Earth's locks is held under NORM_PRIORITY, whoever holds it, and none is
> held over a read of the file: a look-up, or keeping what was made, is all this one is held for, and what is not kept is made outside it
> (twice at worst, the same both times: all of it is the data's and the key's).

**Used by (6):** [CityLand](CityLand.md), [EarthData](EarthData.md), [EarthTerrain](EarthTerrain.md), [Geology](Geology.md), [MapWaitCheck](MapWaitCheck.md), [World](World.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `private final LinkedHashMap<K, V> kept` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 51 | **type** `final class EarthMemory<K, V>` | A memory of the Earth's that the threads reading it share: the last so many things made, by key, the least recently asked for let go past them - and the ceiling that its lock, and each of the Earth's locks, is held at. |
| 22 | 7 | `EarthMemory(int first, int most)` | A memory of the last `most` things asked for, its table sized for `first` of them. |
| 31 | 8 | `V get(K key)` | What is kept under a key, null for nothing. |
| 41 | 8 | `void put(K key, V value)` | Keeps a thing under a key, the least recently asked for let go past the most. |
| 51 | 3 | `void forgetForTest()` | Nothing kept, as at the game's start: a check's. |
| 56 | 6 | `static int ceiling()` | Lifts this thread to NORM_PRIORITY if it is under it and returns what it was, for backTo(): while it reads the Earth's file, or holds one of the Earth's locks. |
| 64 | 3 | `static void backTo(int was)` | This thread back at the priority ceiling() found it at. |

