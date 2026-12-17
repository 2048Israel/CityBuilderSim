# NightPictures.java - 137 lines · 9 methods · 1 constants · interface

`ham/citybuildersim/ui/NightPictures.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> One city's disposable picture work. Only an actual save job takes a picture, using the
> job's own map and unique city/history pair token. Only its successful writer releases it.
> WHY (REV-GLB1-A): the clock also resets its count when no file is written. A timestamp
> read back later can be a different save of the same month.

**Uses:** [GameFiles](GameFiles.md) (6), [NightMap](NightMap.md) (5), [CityMap](CityMap.md) (1), [SavedPlaces](SavedPlaces.md) (1)

**Used by (1):** [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `NightPictures.MAGIC` | `0x434c4e32` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `private final GameFiles files` |  |
| 31 | `private final ExecutorService worker` |  |
| 33 | `private final Photo[] slots` |  |
| 34 | `private boolean closed` |  |
| 39 | `final int slot` |  |
| 40 | `final String token` |  |
| 41 | `final NightMap map` |  |
| 42 | `Future<?> task` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 28 | 110 | **type** `final class NightPictures implements AutoCloseable` | One city's disposable picture work. |
| 36 | 1 | `NightPictures(GameFiles files)` |  |
| 38 | 35 | **type** `private final class Photo implements Runnable` |  |
| 44 | 5 | `Photo(int slot, String token, NightMap map)` _(in NightPictures.Photo)_ |  |
| 50 | 22 | `public void run()` _(in NightPictures.Photo)_ |  |
| 75 | 10 | `synchronized Runnable capture(int slot, String token, CityMap map)` | The city thread. |
| 86 | 3 | `private synchronized void publish(Photo photo)` |  |
| 91 | 6 | `public synchronized void close()` | Drop an outgoing city's pending work, including any callbacks still held by the save writer. |
| 99 | 4 | `synchronized void finish()` | The one final save owns a new, single-use worker. |
| 104 | 9 | `void finishAtExit()` |  |
| 114 | 23 | `static void open(GameFiles files, SavedPlaces.City city, Consumer<Image> ready)` |  |

