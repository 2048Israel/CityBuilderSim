# UX6 - the icon set, an icon and a colour per building: notes

Batch UX6, built by a headless Opus session from the orchestrator's brief (`docs/queue/UX6.md`), on
`batch/UX6` cut from main at ca3527fc8 (0.9.229, UX2). Every call this batch took without Jerus is
marked ★. The sheet of every icon is `docs/studies/ux6/icons.png`, at 20 and 40 px.

## 1. What it builds

1. **An icon for each of the 174 kinds** (173 when the brief was written).
   `ui/Icons.java` gains 122 outlines on its own grid (24x24, a 2 px stroke, stroked never filled): 58 are
   Lucide's, named as such in their comments, 64 are drawn here. The ones it had are all kept: 29 of them
   are worn by a building as they are or at a size, and five more are a group's base glyph. No outline is
   another game's.
2. **A colour for each**: seven hues, five steps each, in `ui/Palette.java` ("THE BUILDINGS' COLOURS").
   UX7's five Industry families have a hue each (straw, steel, copper, green, petrol); the city's five
   categories are the people area's teal, the market's other eight the business violet, as
   `UserInterface.areaOf` colours their screens. A kind takes a step by its place in its group, darkest
   first; a kind alone takes the middle step, which is the family's own colour.
3. **`ui/BuildingLook`**, the one place to ask: `of(template)` (an icon and a colour), `icon`, `colour`,
   `groupIcon`, `family`. A building with no line in its table gets its group's base glyph and its
   family's colour; a group with no line (a school's level is its own group to BuildCard) its category's.
4. **`BuildingDataCheck`'s section** "the icon and the colour", eighteen assertions (section 3 below).

Nothing reads `BuildingLook` yet: no page changes. Build's tiles (UX7), the map's card (UX5) and
Construction take it.

## 2. The calls ★

1. ★ **An object per kind, not a base glyph with a dot.** The brief asks a base glyph per group and a small
   mark per kind. A dot or a bar on one glyph is hard to tell from the next at 20 px (Refining has 16 kinds,
   Homes 14), so nearly every kind has its own outline, and the mark is kept for what it says best: the same
   thing in another size. A short bar under the smaller, a long bar under the larger; the outline over it is
   the plain one at eight tenths (`Icons.placed`), so the two read as one thing in two sizes. No two kinds
   share an icon anywhere in the table, not only within a group.
2. ★ **The base glyph of a group** is its best known member's (Iron & Steel's ingot, Refining's column,
   Coal's mine cart), and is what an unlisted building wears.
3. ★ **The families live in `BuildingLook.Family`**, with their groups, not in `BuildCard`: the model is
   untouched, so no figure can move. UX7 folds by the same list (a line in `docs/queue/UX7.md` says so).
   The check holds every Industry group in exactly one family.
4. ★ **The shade is by place in the group, spread over the five steps** (mockup 9's rule). Two groups of one
   family share steps, and in a group of more than five kinds neighbours share one. The icon tells them
   apart; the brief asks only that no two of a group share both.
5. ★ **The families' hues are mockup 9's, less saturated**, so GOOD, WARN and BAD stay the loudest colours on
   a row. Measured: every step at least 4.02:1 on RAISED (the darkest violet, the chart lines' nearest too),
   better on PANEL; the seven middle steps at least 6.3 apart (OKLab, hundredths; steel and petrol the
   nearest); every step at least 5.2 from each verdict (straw's and the amber the nearest).
6. ★ **The guard is a section of BuildingDataCheck**, not a new harness: the catalogue is what a new building
   is added to, and a new harness would edit AllChecks. The paths are read by JavaFX's own reader of
   SVGPath's content (`com.sun.javafx.geom.Path2D.appendSVGPath`), which throws where SVGPath only logs;
   no toolkit and no window, so it runs anywhere, in under a second.
7. ★ **A pixel guard beside it**: any two kinds of one group differ at 20 px by 12 pixels of ink or more, as
   the game strokes them (the nearest pair today, the Small and Large Childcare Centre, 23.6: the same
   outline over a short bar and a long one). It is the brief's "tell apart at 20 px" as a number.
8. ★ **The nine schools are one line of the table** though each is a group to BuildCard, so that their shades
   climb with the schooling.

## 3. The checks

- `./batch-check.sh --fast`: compile OK, maps regenerated, Stale 0 firm.
- `BuildingDataCheck`: green, with its new section. **Sixteen mutations red it**, each on the line it should:
  an unreadable path; a path off the grid; two kinds with one icon; a kind left out whose base glyph another
  wears; a kind under another group; a group with no base glyph; a family without one of Industry's groups;
  `placed()` moving a relative point; `placed()` reading an arc's flag with the number after it; the sized
  kinds not sized; a faint step; a step at the amber; two families of one hue; a family's steps the wrong way
  round; the fallback in another colour; the fallback with no icon. (Compiled into a scratch folder in front
  of the classes; the tree was never edited for it.)
- `BuildingStackCheck`, `PortCheck` (with SkipReportCheck and LandlordPortCheck, which its name also
  matches), the pick's: green.
- `UiSteadyCheck`, `KeptCheck`, `TimingCheck`: section 4.
- `sh tools/pick.sh origin/main HEAD`: BuildingDataCheck, BuildingStackCheck, KeptCheck, PortCheck,
  TimingCheck, 5 of 274; "review not needed - no money, saves or threading in the diff". Not ALL, so no dry
  run is owed. No model class is touched.

## 4. The long harnesses

- **UiSteadyCheck** (295 s): its one red is main's (`-government-revenue`, UX10's row): "known red only".
- **KeptCheck**: through `AllChecks -f` it was ended at the suite's 1,740 s limit, in section 77, with 3,193
  lines OK and no red line but the timeout (the PC held its other builders' runs). Run again directly, with
  the suite's own flags and no limit: 2,305 s, 4,503 lines OK and one red, main's known one ("Policy's Taxes ›
  Profit page: a policyRow was found on the page of this city", HT1-H's row of 2026-11-30).
- **TimingCheck** (and KeptTimingCheck, which its name also matches): green. A slip of this session's: the
  commit reading was printed beside its start instead of deciding it, and it started at 85.6%, over the 85%
  line; nothing came of it. The other readings were 76 to 78%; the sixteen mutations and the two sheet
  programs (about a second each) were started after one reading, not one each.

## 5. No picture and no figure moves: every other class is main's, byte for byte

Main's compiled tree (ca3527fc8, 2,741 files) against the branch's (2,746), `diff -rq`: the five new files
are `BuildingLook` and its four nested classes; four others differ, and everything else, `buildings.json`
and the other resources included, is the same bytes.

| class | what differs (`javap -p -c -constants`, main's against the branch's) |
|---|---|
| `Icons` | no line of main's is gone; 122 constants and `placed()` are added |
| `Icons$1` | no instruction: line numbers alone |
| `Palette` | seven arrays and their filling added (PEOPLE_STEPS and the rest); every other constant and method is main's |
| `Palette$Fonts` | no instruction: line numbers alone |
| `BuildingDataCheck` | the harness |

A page is drawn by the classes it was drawn by, from the same constants, and nothing loads `BuildingLook`;
the trace's eight files are written by classes that are the same bytes on both sides and that load none of
the four. So ★ the pages were not drawn twice and `LongPlaytest` was not run twice (about an hour of one JVM
on a PC at 77% of its commit) to compare a program with itself. If the gate wants the md5s all the same,
they are main's own.

## 6. The pictures

- `docs/studies/ux6/icons.png`: the sheet, 1536x2256, every kind at 20 and 40 px in its colour on the
  panel's ground in a raised block, under its group and its family, the family's five steps beside its name.
  Drawn by Edge headless from `icons.html`, which `docs/studies/ux6/IconSheet.java` prints from
  `BuildingLook`: run it again after adding a building.
- `docs/studies/ux6/in-the-game.png`: the same 174 drawn by the game's own `Pieces.icon` (SVGPath, the
  software pipeline), in the table's order. The two agree icon for icon.

Looked at, both, at their full size and the 20 px ones doubled: every kind of a group tells apart at 20 px,
and the bars read. Five outlines were drawn again after the first look (the arc furnace read as a plug, the
converter as a power button, the wind turbine as a flower, and two of Refining's were too busy at 20 px).

## 7. For the manual

Nothing until a page draws them. When UX7 does: every building has its own icon, in its family's colour; a
bar under an icon is a size, short for the smaller and long for the larger; the colours say which family
(food, metals, making, materials, energy, the city's, the market's) and never how the building is doing.

## 8. Left for later

- **UX7 and UX5** ask `BuildingLook.of(template)` and draw `Pieces.icon(look.icon(), look.colour(), px)`;
  UX7's families are `BuildingLook.Family` (label, groups, colour).
- **Lucide's notice is not on the Credits page** (found here, not caused here: Icons carried Lucide's
  outlines before this batch). The ISC licence asks that its copyright line and notice be in every copy, and
  Icons' header says no attribution is needed; part of Lucide is Feather's, MIT, with the same clause.
  `Credits` lists the fonts, Gson, OpenJFX and the rest and not Lucide. Queued as CRL1 in the ship file.
- FC3's, HBS1's and any later batch's new buildings draw at once by the fallback; a second unlisted one in a
  group reds BuildingDataCheck, whose message says which line of the table is owed.
