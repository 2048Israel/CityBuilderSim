# UX18 — placing on the map goes

Jerus, 12-02, of UX7's map button and the footprint that followed the
pointer: "get rid of it and remove the option to place it on the map".
Brief: `docs/queue/UX18.md`. Builder: UX18 (Claude Opus 5.5, headless),
cut from main 56ac9503d (UX14, 0.9.260); main merged at 0.9.261 (UX24) and
0.9.262 (HO4).

## What changed

- **The card has one way to order.** `BuildScreen`'s `PLACE`, `BEST_PLOT`,
  `placePress()`, `repick()` and the `placing` field go. The order row is the
  count and the Build button; Build says just the order, "Build n · $X" (or the
  verdict's own credit or held words, `orderPress()`), with no "on the best
  plot" under it, since nothing is left to tell it from. Its tip: "Where the map
  itself would put it...". `Order` lost its `place` member.
- **`ui/PlaceGhost` and `ui/PlaceBench` are deleted** (705 lines).
- **MapView:** `Ghost`, `ghost(Ghost)`, `ghosting()`, `takeKeys()`,
  `overMap()`, `under()`/`readUnder()`/`standsOn()`, the `Under` record,
  `BEING_DRAWN`, `pressClicks`, the ghost's draw line, its branches in
  `click()`, `hover()` and the exit handler all go. A release on the ground is
  `click()` again, as before UX7.
- **MapCards:** `escape()` loses its ghost part; `place()` no longer hands the
  mode to the ghost.
- **`placing.stop()`** goes from `UserInterface` (the month's redraw),
  `KeptBench`, and `BuildScreen`'s `leaveCity()`, `leaves()`, `showOverview()`
  and the card's ×. `BuildPanel.pick()` no longer re-picks the ghost.
- **One path.** The card's Build, the console's quick-build tiles
  (`BottomConsole`, the 3-argument `placeRun`) and the order bar all order
  through `BuildScreen.placeRun()`; the map orders nothing.
- **Buying land from the map stays whole:** MapView's BUYING FROM THE MAP,
  MapCards' offers card and its hint are untouched.
- `ui.PagePictures` gains `-Dpictures.pick=NAME`: that kind's category page
  with its tile picked and its card at the foot (the pictures below).
- `docs/tree.md`'s line, `CLAUDE.md`'s count of interface files (99), the
  maps regenerated.

## ★ Findings and calls

- **ReplayMode's "Follow ghost" (~1152) is not the placing ghost.** It is the
  replay's cursor (`GhostLayer`, TR2), which shows where the recorded player's
  pointer went; the line there only says Follow does its own placing of that
  cursor. Nothing of UX7's reached it, so it stays: the brief named it on the
  word, and the cause there is another one. ★ Recommended: leave it, as done.
- **Build keeps the verdict's words.** The brief's "Build n · $X" is the
  ready case; short of cash it reads "Build 1 on credit · $X" and, held, says
  why, as `orderPress()` always has. Only the sub-line "on the best plot" went.
- **Section 14 has a new subject** rather than none: with the ghost gone,
  what is left to prove at the map is that the card has one order, that the
  bare ground orders nothing, and that a click on an offer still opens its
  card (the brief's own assertion). It keeps the number 14.

## What stays that has the words in it

`grep -rn -i -E "ghost|placing|PlaceGhost|PlaceBench" src/main/java`, after:

- **The replay's ghost cursor (TR2):** `ui/GhostLayer`, `FollowBench`,
  `FollowRules`, `Reenactor`, `InputRecorder`, `Palette.GHOST`,
  `UserInterface`'s TR2 comments, ReplayMode ~1152 "Follow's own placing".
- **Charts' "ghost" segments** (a dimmed series): `Pieces`, `BankScreen`,
  `FundScreen`, `FinancesScreen` `ghost()`.
- **LandScreen's `ghostSwatch`**, the parcel legend's swatch.
- **"placing" as placing an order:** `BuildScreen` (`placeRun()`'s comments
  and the order bar's).
- **docs:** older notes and the changelog keep UX7's history as written.

## Retired assertions, and why their subject is gone

**MapHooksCheck section 14, "placing on the map" (UX7), 75 labels.** Every one
was about a kind being placed with the pointer: the ghost, its footprint, its
tag, what it reads under the pointer, the click that ordered, and what stops
it. With no place mode, there is nothing to be placed, drawn, read or stopped.
By group (labels as printed, numbers from the old run's order):

- *The button and starting it* (1, 3, 4, 5, 22, 29, 30, 33): "the card has
  "Place on the map"", "IT IS BEING PLACED...", "every Elementary School is lit
  and no other kind", its fixtures. The button is gone.
- *What it says under the pointer* (2, 6–13, 26): "ON BARE GROUND OF THE
  CITY'S IT FITS", "...and the pointer over the map is the crosshair", "on a
  building it says what stands there", "...by its name", "past the city's
  ground it says so", "on water of the city's it says so", "where buildings
  are not drawn one by one it asks for closer in", "a road's tag says that the
  map picks where it stands", and fixtures. The tag and its fit test are gone.
- *The click that ordered* (14–19, 27, 39–42): "A CLICK WHERE IT FITS ORDERS
  ONE", "...the city's, told apart on its tile", "a click on a building orders
  none", "an order the city cannot place says so everywhere, in the Build
  button's words", "short of the cash it fits on credit", "A DOUBLE CLICK ORDERS
  ONE", "...and a click orders one, the player left on the ground", "AN ORDER
  FROM THE BARE GROUND LEAVES THE TICKET OUT", "...and the page Build was left
  on", "...and the set lit by hand, there again when it stops". The map orders
  nothing now; the new section 14 asserts that.
- *What stops it or carries it* (20, 21, 23–25, 28, 31, 32, 34–38, 61–64):
  "another kind's tile goes on with that kind", "another category's page stops
  it", "ESC STOPS IT", "...and Esc again is the frame's", "started from the bare
  ground it goes on over it", "another page stops it", "the map has the keys,
  not the field", "ESC FROM THE FIELD STOPS IT AS ITS TAG SAYS", "another city
  opened stops it", "while it is placed its own kind is lit, over a set lit by
  hand", "THE REPLAY'S NEXT MONTH GOES ON WITH IT", "the replay left stops it",
  and their fixtures. There is no mode to stop or carry.
- *Its drawing* (43–51): "with the pointer off the map no ghost is on it", "ITS
  FOOTPRINT IS DRAWN AT THE POINTER", "...with its tag", "...on a building in
  the colour of what does not", "THE POINTER LEAVING THE MAP TAKES IT AWAY",
  "...and so does Esc", "its tag is by its pointer and under nothing", "its tag
  stands inside the map". No footprint is drawn.
- *Its reading of the plots* (52–60): "WITH NOTHING MOVED THE PLOTS ARE READ
  ONCE", "the pointer on other plots reads those", "A BUILDING TAKEN DOWN UNDER
  THE POINTER IS NO LONGER THERE", "ITS TILE DRAWN OTHERWISE IS READ AGAIN", and
  fixtures. `MapView.under()` is gone with the tag it fed.
- *On Earth (65–75; "14. ...on Earth", the old `placedOnEarth`, run from
  section 13's `onTheGlobe`):* "ON STEEP GROUND OF THE CITY'S IT SAYS SO, and
  does not fit", "where it fits the ground is what the model builds on", "OVER
  GROUND THAT IS NOT IN HAND IT DOES NOT FIT, says that the map is being drawn,
  and reads none of it", "...and fits when it is", "a road fits wherever the
  pointer is on the plane", "ON THE GLOBE NO GHOST IS DRAWN AND NOTHING FITS",
  "...and a click orders none", "...and it is still being placed", "...and goes
  on on the plane", and fixtures: the ghost's fit on Earth's ground. Its dials `PLACE_NEAR`, `PLACE_FAR`,
  `WATER_OUT`, `STEEP_OUT`, `TAG_SHARE` went with it.

**ConsoleBench (UiSteadyCheck):** "the quick tile keeps the map and leaves no
placement ghost" now reads "the quick tile keeps the map" (the frame check is
the same); "the card's Build 1 also leaves no placement ghost" is gone. No
ghost can be left.

**MapWaitCheck's pointer probe** (only with `-Dmwt2.probe=true`): "build ghost
reads no Earth on FX" and `MapWaitBench.ghostProbe()`. The ghost's reading of
the ground is gone; the probe's other parts stay.

**NewGameCheck.SHOWN** (read by MapHooksCheck 10): the entry
"MapView.pressClicks", the field that told the ghost's double click from a
single one; the field is gone, and the register names the fields that are.

No other assertion was loosened.

## The new section 14

`--- 14. nothing is placed on the map: the card's one Build, the bare ground
orders nothing, and a click on an offer opens its card ---`

- THE CARD HAS ONE WAY TO ORDER: its Build says the order in the page's own
  words (`orderPress()`), with no sub-line, and it is the page's only press
  with those words; ...and no button on the page places on the map.
- A CLICK ON THE BARE GROUND BESIDE THE PAGE ORDERS NOTHING and opens no card,
  the page still up (on-site count and cash unchanged).
- A CLICK ON AN OFFER OPENS ITS CARD, for that offer alone; ...with its Buy, or,
  short of cash, the ways to pay it (fixture: a dry-ground offer, the land
  tools on, the plot on the canvas).

New `MapBench` reads for it: `pickOnBuild`, `pagePresses`, `orderWords`,
`landTools`/`leaveLandTools`, `screenOf`, `buyShown`/`buyFor`/`buyPresses`;
`MapView` gains two package reads, `buyCard()` and `buyCardOffers()`. Dial:
`BUY_SCALE`.

## The pictures

`ui.PagePictures playtest 120 0 OUT build- -Dpictures.pick="Elementary
School"`, Monocle headless, main's classes then the branch's, month 123; the
card cropped from the Education page:

- before: `docs/queue/UX18/card-before.png` — "Place on the map / one click,
  where it fits", the count, "Build 1 on credit · $919,880 / on the best plot"
- after: `docs/queue/UX18/card-after.png` — the count and "Build 1 on credit ·
  $919,880", nothing else

## No model change: the trace

The default playtest (`LongPlaytest`, 2,400 months) was run twice with
`-Dplaytest.trace`: main's classes (56ac9503d) and the branch's (8d19921f8),
one after the other on the laptop (`target/ux18/trace.sh`). Every one of the
eight files is byte-identical (`cmp`):

| file | lines | bytes | sha256 (first 16), both |
|---|---:|---:|---|
| t-bank.csv | 2,405 | 901,370 | b0e96ef7ee01c15b |
| t-bonds.csv | 2,405 | 5,354,207 | 06015de382a880a9 |
| t-borrow.csv | 34 | 2,841 | 931fb832f68e0e8d |
| t-build.csv | 2,405 | 696,215 | 41a5472b08abe81f |
| t-house.csv | 2,405 | 974,623 | f84c3e74abd187dc |
| t-labour.csv | 2,405 | 797,648 | d22454ca18f0d638 |
| t-month.csv | 2,405 | 946,023 | f7dd148a3d013dd6 |
| t-pop.csv | 2,405 | 459,297 | 074a7243fa50fdfd |

Both runs end the same way: exit 1 on the one finding main already has,
"industry stands farther out than the homes 1 time(s), months 2400-2400"
(`docs/notes/gate.txt`, CL7's row in `known-reds.txt`). No model change.


## Checks

All on the laptop (the box was in its night, then in HO4's and MTI1's dry
runs), one harness at a time, `JDK_JAVA_OPTIONS` with earth-2 and world-1.

**The pick and BridgeMapCheck, on 8d19921f8 (main 56ac9503d and the
batch):** `./batch-check.sh` with the 21 of `tools/pick.sh` and
BridgeMapCheck. 21 green; one new red, MapHooksCheck 10's "...and every one
so named is there to be [MapView.pressClicks]": NewGameCheck's register of the
shown window's fields still named the field the ghost's double click needed.
The field is gone, so its name went (32a50a24b); nothing else in the register
named a removed field. KeptCheck 6,871 OK, 0 FAIL; UiSteadyCheck 821 OK, 0
FAIL (no new red); MapCheck 995 OK; BridgeMapCheck 63 OK; MapWaitCheck 326 OK;
MapHooksCheck's new section 14 all OK. Timing soft on the laptop, as for a
builder: MapCheck 12's SIDECAR_MS and month-change lines SOFT (load); no
budget is raised: the batch adds no timing dial, and the waits that went
with PlaceBench (PAINT_MS, FRAME_MS, LOOK_MS) were how long it waited for the
map, never a budget. KeptTimingCheck skipped (soft: its sections are the
clock's verdicts, judged by `--timing` on main nightly).

**After merging main 0.9.261 (UX24, d480b1257; 32a50a24b's fix in):** the
new pick is the old 21 plus 7 that read NewGameCheck (CreditCheck,
EarthFoundingCheck, HistoricalLicenceCheck, LicenceFeesCheck,
PublicLicenceCheck, ReadPathCheck, SaveFileCheck). Rerun: those 7,
MapHooksCheck, NewGameCheck and KeptCheck (KeptBench was changed by both UX24
and this batch): `suite OK - 11 harnesses`, exit 0. MapHooksCheck 213 OK, 0
FAIL; KeptCheck 6,871 OK, 0 FAIL; NewGameCheck 318 OK; SaveFileCheck 2,093 OK.

**After merging main 0.9.262 (HO4, 49d6b1684):** no source file in common
(HO4 is Bank, the household's credit, Policy); `--fast` exit 0, Stale 0 firm
findings, the maps regenerated, CLAUDE.md's count of interface files 101.

**Mutation, on the 0.9.262 merge (7e4c2ab74), reverted after:** Build's
press given back its old sub-line ("on the best plot", in `orderControls`),
and `showBuyCard()` taken out of MapView's click on an offer. MapHooksCheck
then has 3 FAILs, the three the mutations aim at and no others: "THE CARD HAS
ONE WAY TO ORDER ... FAIL [Build 1 · $1.23M / on the best plot]", "A CLICK ON
AN OFFER OPENS ITS CARD, for that offer alone (North 1) FAIL false [1]",
"...with its Buy, or, short of cash, the ways to pay it FAIL []". The bare
ground's assertion is a guard: on main, too, a click there without the ghost
ordered nothing. The card's assertion is red on main by construction (the
before picture: two buttons, and "on the best plot").

## Review

`sh tools/pick.sh`: "review needed - threading: ui/UserInterface.java
(UI-wide)"; MapView's input handlers lose the ghost's branches in the
release, click, hover and exit handlers. 
**REV-UX18 (Claude, a stranger), SHIP on 8a5948f05.** It confirmed nothing
reads ghost state; a release is a click again, the pre-UX7 line, and a drag
is never one; no cursor is left set and every handler is on FX; the two lines
gone from UserInterface were `placing.stop()`, and Esc's chain stays asserted;
land is whole, the new 14 asserting it with real events, red by mutation;
`placeRun()` is the one path, and nothing is weakened.

Its one note, not P1, mended: 14's "BESIDE THE PAGE" clicked a point found
from x = 40, under Build's page in panel mode. `MapBench.bareGround(fromX)`
now scans from 20 px past `pageRight()`, the canvas x of the page's right
edge, and the assertion also holds that the point is past it (its detail
says both). MapHooksCheck all OK on it, 0 FAIL; `--fast` exit 0.

## Ensemble

None owed: the default trace did not move (above).

## For the manual

The Build card has one order button: "Build n · $X" (or "on credit", or why it
is held), built where the city's own plan puts it. "Place on the map" and its
footprint at the pointer are gone; a click on the map's ground orders nothing.
Buying land from the map is as it was: the land tools, a click on an offer, its
card.

## The dry run

On the orchestrator's "UX18 dry go", after merging main 0.9.263 (MTI1, with
the TPF1/CCB1 records commit d9a529ccd): 0328cea8a, `--fast` exit 0, Stale 0
firm. The first dry run (cbs-gate-UX18-1qy2uNsh) was cancelled by the
laptop's network dropping (ssh reset, exit 130 "signal"), with no verdict. The
second, `/home/jerus/cbs/runs/cbs-gate-UX18-jruaKYiJ`: the suite in 2,689 s,
exit 3, known reds only (DenominationCheck GroundSkipCheck HoldersCheck
HousingDoorCheck KeptCheck LongPlaytest MonetaryCheck OrderDoorCheck PlanCheck
RailDrawCheck RoadCheck), unnamed.txt empty; "dry run: the tree is as it
was", gate exit 0. No NEW red.
