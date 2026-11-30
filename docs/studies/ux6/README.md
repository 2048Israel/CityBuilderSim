# UX6 - the icon set: every building's icon and colour

Batch UX6, 2026-11-30 (the notes: `docs/queue/UX6-notes.md`). All 174 kinds of `buildings.json` at 20 and
40 px, each in its own colour, on the panel's ground inside a raised block; the five steps of each family
beside its name.

![](icons.png)

`icons.html` is the page (drawn by Edge at 1536x2256); `IconSheet.java` prints it from `ui.BuildingLook`,
so a building added later is on it the next time it runs:

    java -cp "target/classes;$(cat target/classpath.txt)" docs/studies/ux6/IconSheet.java docs/studies/ux6/icons.html

The same 174 drawn by the game's own `Pieces.icon` (JavaFX's SVGPath), in the table's order:

![](in-the-game.png)

A bar under an outline is a size: short under the smaller of a thing made in sizes, long under the larger.
No page draws these yet: Build's tiles (UX7), the map's card (UX5) and Construction take them from
`BuildingLook`.
