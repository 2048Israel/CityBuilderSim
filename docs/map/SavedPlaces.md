# SavedPlaces.java - 39 lines · 3 methods · 0 constants · interface

`ham/citybuildersim/ui/SavedPlaces.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The Earth's saved cities, one pin per city, the latest save first.
> 
> WHY (GLB1-A): the slot list's header knows whether this game can read a save.
> A pin uses that very header. Never reopen the slot for its location or guess a missing coordinate.

**Uses:** [SaveHeader](SaveHeader.md) (4)

**Used by (3):** [MenuGlobe](MenuGlobe.md), [NightPictures](NightPictures.md), [UserInterface](UserInterface.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 24 | **type** `final class SavedPlaces` | The Earth's saved cities, one pin per city, the latest save first. |
| 17 | 1 | **type** `record Slot(int number, SaveHeader header)` |  |
| 18 | 4 | **type** `record City(double latitude, double longitude, List<Slot> saves)` |  |
| 19 | 1 | `Slot latest()` _(in SavedPlaces.City)_ |  |
| 20 | 1 | `SaveHeader header()` _(in SavedPlaces.City)_ |  |
| 23 | 1 | **type** `private record Key(String id, String name, Long seed, Double cash, double lat, double lon, int unknown)` |  |
| 25 | 14 | `static List<City> read(List<Slot> slots)` |  |

