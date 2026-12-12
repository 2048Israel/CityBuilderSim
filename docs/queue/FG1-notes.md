# FG1 notes - a first goal: the next city region to pass

Jerus, 2026-12-11, from the desk chat ("Yes, send it"): a new player at 30
minutes cannot tell whether they are doing well; give them a first goal, "next
to pass: <real city region> at N people", one step up the Rankings at a time.
Brief: `docs/queue/FG1.md`. Built by Claude (Opus), headless, on 63fc0ce2f
(0.9.319, TOUR1 merged).

## The brief against the source

- **WorldMeasures** holds the 62 city regions (`regions()`), each a `Place`
  whose `figure("people")` is the file's latest figure in its window (value,
  year, mark, source): 60 are 2025 figures or 2024/2022 ones; Tokyo's and
  Osaka's are 2020 (OECD). The brief says "2025 figures": the file's year is
  2025 and each figure is its place's latest; the card's hover names the
  figure's own year. Every one of the 62 has a people figure.
- **The ladder** runs Hobart 60,001, Tartu 82,123, Dunedin 82,204, Reykjavik
  217,616, Halifax 218,091 ... Jakarta 41,913,900. A founded city has 0
  people (the header's POPULATION reads 0 at month 1; the TOUR1 picture of a
  played city shows 609 at month 121), so the first goal is far: Hobart at
  60,001. That is what the brief asks; the card's bar and "you N" show the
  way there, and the hover says how many to go.
- **The Rankings board** ranks the city on people by the history's last
  `population`, the month's `PopulationManager.getPopulation()`; the header's
  tile reads the same getter. The goal reads that getter, so the card, the
  tile and the board agree. Its "passed" is strictly more people than the
  region: the same figure is a tie on the board (a shared rank).
- **TOUR1** owns the advice box's words (`FirstHour`), the tour (`ui/Tour`),
  the strip's and the console's labels. It left a seam for this row:
  `FirstHour.goalLine(Game)`, "FG1's seam: the city's next goal in a line, for
  the tour's last stop", returning null. That seam is filled; no other TOUR1
  text or screen is touched.

## What was built

- **`FirstGoal`** (new, root package, pure): `ladder(wm)` - every city region
  with a people figure, smallest first, a tie by name (the board's tie order),
  each rung holding the file's own `Figure` object; `of(wm, people)` - the
  smallest region the city has not passed, how many passed of how many, the
  top; `of(Game)` on the header's people and `WorldMeasures.load()`; the
  words: the card's head, name, figure and "you N", the line "Next to pass:
  Hobart at 60,001 people.", the tour's sentence and the hover (region,
  nation, the figure's year and mark, the city's people, to go, passed N of
  62, the click). Past the top: "All 62 passed", "largest Jakarta", the bar
  full. Nothing saved: read again at every draw.
- **`ui/GoalCard`** (new): a card under the NEEDS sidebar, its width (112),
  `GAP` (8 px) under its foot, its translateY bound to the sidebar's height so
  it follows a bar that grows; drawn kept (`Kept.draw`), at the bar's own
  margin (so beside the construction panel and under the land office's head
  as the bar is). NEXT TO PASS / the region / its people in the bar's figure
  face / a bar of the city's people over the region's / "you N". A click
  opens the Rankings on people, Real world 2025, the region's drawer open.
  Away under the wide sheet, on the menu and in cinematic mode, as the bar's
  words are. A fixture hook (`goalAs`) draws any goal in place of the city's,
  for the harness.
- **`FirstHour.goalLine`** returns `FirstGoal.tourLine(FirstGoal.of(g))`:
  the tour's last stop (play) ends "Your first goal, under Needs: pass Hobart
  at 60,001 people, the next city region up the Rankings." Null past the top,
  so the stop is TOUR1's words alone.
- **Shared pieces, added beside what was there:** `Frame` holds the card
  (`goal`, made beside `needs`, placed straight after `needs.place()` in
  `place()`); `UserInterface` adds `frame.goal.box` to the stage's layers
  after `frame.needs.box` (one line); `RankingsScreen.openOn(measure,
  placeId)` beside `openOn(placeId)`, setting the measure where the file knows
  it; `MapView.legendNode()`, the key's node for the card to watch;
  `NeedsBench` the card's handles. `CLAUDE.md`'s count of interface files,
  124 to 125 (Stale's firm finding on the new class).

## The calls

- ★ **Where it stands: under NEEDS, at the window's right edge.** The brief
  left the place to the builder ("beside the advice box or the city's
  header"). The header is full at 1536 (the clock, the treasury, five tiles,
  the building chip, the rating, the inbox, the menu) and its labels are
  TOUR1's; the console's advice group is fitted to its room by TOUR1's and
  UX27's code, and left of the console there is room only on the ground (in
  the panel the console is centred right of it, edge to edge at 1536). The
  NEEDS column is in sight on the ground and beside a panel page, has 250 px
  free under it at 864, and every other overlay (the alert row, the map's
  cards and key, the borrow ticket) already keeps clear of that column. The
  goal is its own card, never inside TOUR1's text.
- ★ **City regions only**, as the brief has it: a city against cities. The
  board's people measure also ranks the 196 nations; the smallest nations
  (Tuvalu, Nauru, Palau, ~10-20k) would be nearer first goals, but the brief
  names the 62 regions and Jerus said yes to that.
- ★ **The tour's last stop** carries the goal through TOUR1's own seam: the
  sentence is appended where TOUR1 built the join, its words FirstGoal's.
- ★ **The map's key over the card's place: the card stands aside.** At
  1536x864 the opened key (MapView's legend, bottom right left of the zoom,
  526x350 from y 506) reaches up into the column under NEEDS where the card
  stands; at 1920x1080 it does not. The first pick run caught it (NeedsBarCheck
  10, red). The card watches the key (its visibility and bounds) and, while
  the key's box crosses its own, is hidden but still managed, so it keeps its
  place and is back the moment the key folds or the window grows. The key is
  the player's open choice and the bigger thing; moving the card elsewhere
  would leave the NEEDS column, and shrinking the key is MapView's, not this
  batch's.
- **Passed is strictly more people**: the same figure ties on the board.
- **The click opens the region's drawer** on Real world 2025 with the measure
  set to people, through the screen's existing door (`openOn`, the map's
  nation card's): the drawer is where the region's figure, year and source
  are; around-you rows would not reach Hobart from a small city (nations lie
  between).
- **No saved field:** the goal is a reading of the city's people and the
  file, every draw.

## The checks

- **FirstGoalCheck** (new, pure, about 1 s): 1 the ladder is the file's (62 of
  62, each rung the very `Figure` object `Place.figure("people")` returns,
  smallest first, ties by name); 2 a fixture city between two regions (60,002:
  one past Hobart, short of Tartu) names Tartu at 82,123, the line, the card's
  words, passed 1 of 62, to go, the bar, the hover; a founded city of 0 names
  Hobart, and the tour's line says it; 3 at a region's figure it still names
  it, one past it the next, and walked up the whole ladder every region is
  named in turn and the count only rises; 4 past the top (41,913,901 and
  Long.MAX_VALUE): no next, all 62 passed, nothing to go, the bar full, words
  naming Jakarta with no null or NaN, no tour line; a file with no region's
  people gives an empty ladder and words that say so; 5 a doctored copy of the
  file (Taipei's people at 1,000) moves the goal to it, and one with Hobart's
  people taken out drops it from the ladder (absent, not 0).
- **NeedsBarCheck 10** (in the window NeedsBarCheck already makes, so no new
  window): the card at 1920x1080 and 1536x864 of the bar's width, GAP under
  it, clear of the zoom and the console shell, in the window; with the map's
  key out, clear of it or stood aside (at 1536x864 aside: the fixture is
  checked to have caused it), and back when the key folds; it
  names FirstGoal's goal on the header's people in FirstGoal's words, its
  hover and its bar; none of its words cut; at 1536x864 every one of the 62
  regions' goals and past the top drawn whole in it and clear of the zoom; a
  redraw keeps its node; a click opens the Rankings on people, Real world
  2025, the region open; away under the wide sheet, on the menu and in
  cinematic mode; beside the construction panel under the bar; the tour's
  last stop ends with the same goal.

## The runs

- **The pick** (`tools/pick.sh origin/main HEAD`, 14 harnesses, on the laptop:
  the box held CAP1's dry run): 13 green at once; NeedsBarCheck red on three
  of section 10's own assertions. Two were the check's: it measured the
  console's whole overlay (`console.box`), not its shell, and asked the key
  to be clear of the card. The third was real: at 1536x864 the opened map
  key covers the card's place (the ★ above). Fixed in c2f9c89dc.
- **The aside, first try, red**: the card's listeners on the key's bounds
  are invalidation listeners, and `cover()` read the layout bounds through
  `localToScene`, never `boundsInParent` itself, so each property was
  invalidated once and never told the card again. Read through
  `boundsInParent` now; NeedsBarCheck and FirstGoalCheck green, the aside
  caused at 1536x864 (the fixture assertion).
- **Seconds** (laptop, run alone, back to back): NeedsBarCheck 56 s on main,
  62 s on the branch, section 10 7 s. It was 23 s while the walk of the 63
  goals took a page's settle for each (`act`: arrival plus three 40 ms
  pulses); `NeedsBench.goalsAs` draws each in the card alone and reads it in
  one visit to the FX thread, running the scene's CSS and layout as a pulse
  does. FirstGoalCheck 0.9 s. Section 5's hover walk (32 points at each
  size, about 16 s) has the same shape but waits on the map's frame draw
  (`requestDraw`, then `hover()`), so it stays.
- Stale: 0 firm findings (CLAUDE.md's interface count, 124 to 125).
- **The pick again on the final code** (afa3a04fa plus the notes, laptop, the
  box gating CAP1): 16 harnesses OK, exit 0. Then main merged (WRS1,
  0.9.320; 44cd4d61f, only generated docs conflicted, regenerated):
  NeedsBarCheck, FirstGoalCheck and FirstHourCheck OK on the merge.

## The review

REV-FG1 (Claude, a stranger's, 10:03, on 2cd3dbd6c): SHIP, nothing P1; the
reading, cost, Kept and the FX thread, the click and hover, FirstHour, the
harnesses and the key-aside call judged right. Its two small findings, mended:

1. `FirstGoal.ladder` built and sorted the 62 rungs at every `Frame.place`,
   so at every redraw; the brief asked for no sorted list per redraw. It is
   held now in one slot keyed on the `WorldMeasures` instance, rebuilt only
   for another (`load()` keeps one instance, nothing changes it), the same
   `Figure` objects, unmodifiable as it is shared. FirstGoalCheck 1 asserts
   the same list asked again; 5 that a doctored copy builds its own and the
   real file's comes back with its very Figures.
2. FirstGoalCheck 1's "every one of its N city regions has its people"
   checked today's file, not the law (section 5 proves a missing figure is
   left off): labelled a data guard.

## The pictures (for the trailer)

On the laptop in `Documents\Civic Ledger\trailer-pictures\FG1\`, 78 PNGs:
before and after on one main (cdad24609, 0.9.320, WRS1 merged; the before on a spare
worktree of it, the after on 44cd4d61f, FG1 with it merged), `PagePictures playtest 120 0` (the
city at month 125, 1,557 people) with `city`, `map-panel` and `console`, at
1920x1080 and 1536x864, named `<before|after>-<page>-<size>.png`. After: the
card under NEEDS reads NEXT TO PASS · Hobart · 60,001 people, a sliver of
bar, "you 1,557", on the ground (`after-city-*`), beside a panel page
(`after-map-panel-*`) and over the console's pages (`after-console-*`).

## For the manual

Not this batch's to publish. The words, for the next edition: "Under Needs, a
card names your next goal: the next real city region up the Rankings to pass
in people - Hobart at 60,001 to begin with - with a bar of how far you are and
your own people beside it. Pass it and the next one shows. Click the card for
the Rankings with that region open."
