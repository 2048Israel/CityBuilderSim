# SavedPlaces.java - 65 lines · 4 methods · 0 constants · interface

`ham/citybuildersim/ui/SavedPlaces.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The Earth's saved cities, one pin per city, the latest save first.
> 
> WHY (GLB1-A): the slot list's header knows whether this game can read a save.
> A pin also needs the place. Read just those extra fields by their saved names,
> off the screen thread, never loading a game or guessing a missing coordinate.

**Uses:** [SaveHeader](SaveHeader.md) (4), [GameFiles](GameFiles.md) (2), [World](World.md) (1)

**Used by (3):** [MenuGlobe](MenuGlobe.md), [NightPictures](NightPictures.md), [UserInterface](UserInterface.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 43 | **type** `final class SavedPlaces` | The Earth's saved cities, one pin per city, the latest save first. |
| 24 | 1 | **type** `record Slot(int number, SaveHeader header)` |  |
| 26 | 8 | **type** `private record Fields(String worldKind, String earthData, Double earthLat, Double earthLon, String cityId, ...` |  |
| 28 | 5 | `boolean earth()` _(in SavedPlaces.Fields)_ |  |
| 35 | 1 | **type** `record Save(Slot slot, Long stamp)` |  |
| 36 | 4 | **type** `record City(double latitude, double longitude, List<Save> saves)` |  |
| 37 | 1 | `Save latest()` _(in SavedPlaces.City)_ |  |
| 38 | 1 | `SaveHeader header()` _(in SavedPlaces.City)_ |  |
| 41 | 1 | **type** `private record Key(String id, String name, Long seed, Double cash, double lat, double lon, int unknown)` |  |
| 43 | 22 | `static List<City> read(GameFiles files, List<Slot> slots)` |  |

