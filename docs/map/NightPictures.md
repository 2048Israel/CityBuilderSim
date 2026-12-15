# NightPictures.java - 178 lines · 11 methods · 2 constants · interface

`ham/citybuildersim/ui/NightPictures.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> A picture beside the save. The slot owns one file, the save itself owns no picture bytes.
> 
> WHY (GLB1-A): the slot can change while the lights are being painted, or a save can be copied
> without its picture. Publish the identity and PNG together, and never show a mismatched pair.
> Only the screen thread sees the city. All raster, encoding, matching and file work runs apart
> from both the month and the save writer.

**Uses:** [GameFiles](GameFiles.md) (6), [NightMap](NightMap.md) (5), [SavedPlaces](SavedPlaces.md) (5), [Game](Game.md) (5), [SaveHeader](SaveHeader.md) (2), [World](World.md) (1)

**Used by (2):** [FirstHourBench](FirstHourBench.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `NightPictures.MAGIC` | `0x434c4e31` |  |
| 36 | `NightPictures.PHOTOS` | `Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("Night pi...` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 34 | 145 | **type** `final class NightPictures` | A picture beside the save. |
| 39 | 67 | **type** `private record Photo(GameFiles files, int slot, World.Key key, String name, int month, long from, long unti...` |  |
| 43 | 11 | `private SavedPlaces.City landed()` _(in NightPictures.Photo)_ | The save writer stamps the JSON between the request and its return. |
| 57 | 19 | `void afterAutosave()` _(in NightPictures.Photo)_ | Clock saves are still in flight. |
| 77 | 28 | `void write()` _(in NightPictures.Photo)_ |  |
| 107 | 4 | `private static Path path(GameFiles files, int slot)` |  |
| 112 | 5 | `private static String identity(SavedPlaces.City city)` |  |
| 118 | 11 | `private static Photo capture(Game g, int slot, long from, long until, boolean stamped)` |  |
| 131 | 4 | `static Runnable manual(Game g, int slot)` | The slot can finish after the player has loaded a different city. |
| 137 | 4 | `static void autosave(Game g, long from, long until)` | The month has given the screen back. |
| 142 | 4 | `static void saved(Game g, long from)` |  |
| 148 | 10 | `static void quitting(Game g)` | The dialog calls Game.toggleQuit, which saves, waits and exits. |
| 159 | 19 | `static void open(GameFiles files, SavedPlaces.City city, Consumer<Image> ready)` |  |

