<!-- readiness: provisional -->
## changelog
### {next} — UX6, the icon set: an icon and a colour per building — 2026-11-30, ready, see docs/queue/UX6-notes.md
From UX1 (Jerus: "an icon and colour per building"). Every one of the 174 kinds has an outline of its own on Icons' grid
(122 new, 58 of them Lucide's and 64 drawn here; no two kinds share one), and the same thing in another size wears the
same outline over a bar, short under the smaller and long under the larger. Every kind has a colour: a hue per family,
five steps of it over a group's kinds. Industry's five families (food, metals, making, materials, energy) are straw,
steel, copper, green and petrol, the city's own the people teal, the market's the business violet, each 4:1 or better on
the panel and on a raised block and none near a verdict's. `ui/BuildingLook` is the one place to ask, for Build's tiles
(UX7), the map's card (UX5) and Construction: no page draws them yet. A building added later without a line gets its
group's base glyph and its family's colour. BuildingDataCheck holds all of it: an icon and a colour each, no two of a
group alike, every path read by JavaFX's own reader on the 24 by 24 grid, any two of a group apart at 20 px, the colours
measured. Every class but these is main's byte for byte, so no page and no figure moves. Waits on nothing.
## queued
| CRL1 | The Credits page names Lucide: Icons draws Lucide's outlines (ISC; parts are Feather's, MIT), both licences ask that their copyright line and notice be in every copy, and Credits lists the fonts, Gson, OpenJFX, the runtime and the data but not Lucide: its LICENSE as a resource, a Section in Credits, a line in CreditsCheck, and Icons' "no attribution required" mended | docs/queue/UX6-notes.md 8 |
