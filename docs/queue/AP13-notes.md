# AP13 - a played city's islands: each island's bridge survey kept, and its seeds found once

Builder: Claude (Opus 5.5), headless, 2026-12-06, on `batch/AP13` from main 8fd94a001 (0.9.287). The brief is
`docs/queue/AP13.md`; the side session's evidence is `SLOT6.md` and `SLOT6-evidence/` in the shared notes folder.

## 1. Main, measured again first (the slot 6 copy, md5 712490ca... for `slot-06.json`)

Headless on this laptop beside other builders (processor queue 1-8, committed 61-70%), so every wall-clock figure here is
about twice the side session's quiet one; the shares and the counts are not. `SlotSurveys` (the side session's driver) with
JFR, 6 months then the 42 unlinked islands asked one by one:

- **The month:** load 62.0 s; the first month 120.7 s (42 surveys asked by the screens' islands notice); then 31.4, 30.9, 31.4,
  29.7 and 30.1 s, mean 30.7 s (the side session's quiet 14.5 s). Each month after the first: one `shown` read, exactly 12
  screen surveys, 0 rule surveys, the land's stamp and the landmasses' version unmoved - as the brief says.
- **The 42 islands asked alone:** 101.2 s (the side session's quiet 42.3 s), 12 with a crossing; 6,502 tiles read and 962,911
  plots expanded by the searches.
- **JFR, the main thread's samples inside `Game.toggleNextMonth` (14,568):** 92.5% under `BridgeSurvey.survey`, 87.7% of them
  through `Inbox.takeIslands` and 4.9% through `Game.bridgeWorksFor` (the advice's quote); `AutoBuilder.pass` 5.4%. Top frames
  `EarthTerrain.idsNearDrawn` 35.5%, `String.equals` 14.5% and `HashMap.getNode` 10.9% (`EarthData.layer` by name), `LinkedHashMap.get`
  9.9%. So the cost is where the brief says, and a little more of the month than the side session's 86%: the survey's seeding,
  `World.idsNear` drawn afresh for each of the 119,808 owned tiles past `EarthTerrain.IDS_KEPT`'s 100,000, twelve times a month.

## 2. What was built

Model files only (`Game`, `BridgeGround`, `BridgeSurvey`; `BuildAdvice`'s two counters' comments), and the harnesses.

1. **A survey kept per island** (`Game.bridgeSurvey`, `Game.bridgeGround`). `bridgeKept` is a map from the far landmass to its
   survey (not `final`: Game's guard refuses a field every city would share; `forgetTheCity` gives each city a fresh one), all
   entries under the one key the one kept survey had: the landmasses' version, the land's stamp, the `CityLand` and the harness's
   ground. `bridgeGround()` checks the key before it hands out a ground; when it has moved every entry is dropped and the seeds
   with them. `setBridgeGroundForTest` still drops them all. The quote (`linkOf`'s `quoteBuildOn`, `bridgeWorksFor`) is
   untouched and read each month as before. The key is read after `bridgeLandmass(t)`, as it was.
2. **A survey's seeds found once per ground** (`BridgeGround.Seeds`, `seedTiles`, `pass`; `BridgeSurvey.Ground.seedTiles`,
   `seedTilesOf`). The survey's seeding loop now walks `g.seedTiles(far)`: the interface's default is the old loop's filter
   (`ownedTiles()` that `mayHold()` the landmass, in order, `seedTilesOf`), so a harness's ground is surveyed as before.
   `BridgeGround` answers from a `Seeds` the game keeps under the surveys' key: on the first ask one pass reads every owned
   tile's `World.idsNear()` once and files the tile under each landmass the window names but home; home's (and 0's, and any
   landmass's when home is 0) seeds are every owned tile, as `mayHold` says. `idsNear` is each id once, ascending
   (`EarthTerrain.idsNearDrawn` sorts a de-duplicated list), so membership is `mayHold`'s `binarySearch`, and the lists are in
   `ownedTiles()`'s order: the same tiles in the same order, so the seeds, the box, the tiles read (`Result.tiles`) and the
   search are the same to the bit.
3. **Counters:** `BridgeSurvey.surveysRun` (every search run) and `BridgeGround.seedPasses` (every pass), package-private.
   `BuildAdvice.screenSurveys`/`linkSurveys` count the advice's asks as before; their comments now say an ask is not a search.
   Labels restated, assertions not: `IslandLinkCheck` ("three asks in a month are three of its asks of the survey", and the
   NO_CROSSING memory's two labels), `FB13Check` (six labels: "asks the survey" where they said "surveys"). `IslandLinkCheck`
   gains one assertion, the real effect beside the restated one: the three asks run no search.

**What the survey reads, against the key** (every `BridgeSurvey.Ground` method, traced through `BridgeGround`):
`home()` is `Landmasses.home`, set only by `recount()` from the site, and a `CityLand`'s key and site are final, so it never
moves under one `CityLand`; `linkedIds()` is `linkedSet` plus home, and `linkedSet` is written only beside a version raise
(`Landmasses.refresh()`, reached from `linkChanged`, `portsChanged` and `reconcile`), or by `reset()`, which nothing calls;
`ownedTiles()` and `tile()`'s ownership read `land.grid()`, whose only writers are the founding, `extend` (a purchase) and
`take`/`redraw` (the centre restated), each of which moves `CityLand.stamp()`, and a load, which makes a new `CityLand`;
`mayHold()`, `tile()`'s cover, relief and landmass and `depthM()` read the `World` of the land's key, frozen (built only from its
key; no reclamation or dredging exists) and pinned by the `CityLand`, whose key is final; the harness's ground is the key's
fourth part. A `Landmasses` is replaced only with its `LandManager`, by `buildWorld()` after `forgetTheCity()`, and always with a
new `CityLand`. So the key stamps everything a survey reads. Two paths the brief names cannot be caused: **a link lost** (a
port that links cannot be demolished, `LandmassCheck` 1848-1865; a bridge never, `Game.BRIDGE_FOR_GOOD`), so only a load
loses one, and that is the load's path.

## 3. Not one figure moves: how it was proved

- **The slot 6 copy, stepped by both trees.** `SlotStep` (a scratch driver beside the side session's) loads the copy through
  `GameFiles(dir, legacy)`, steps it six months (2484-2489) and saves it as slot 10 in its own scratch folder, once with main's
  classes (8fd94a001) and once with the branch's. Each month's cash (`Double.toString`) and population are the same on both.
  The saves compared leaf by leaf: `slot-10.json` 494,056 leaves, one differs, `savedAt`; `slot-10-history.json` 2,076,886
  leaves, none differ; `slot-10-map.bin` the same md5 (9b5ca299...). The copy itself was unchanged after every run (md5
  712490ca... for `slot-06.json`, and its history and map).
- **The 4,000-month playtest's trace** (`LongPlaytest`, `-Dplaytest.months=4000 -Dplaytest.trace`), main's classes and the
  branch's, side by side on scratch: both "All checks passed", and all eight trace files the same to the byte
  (4,005 lines each but `pt-borrow.csv`'s 31): `pt-bank` 94967f31..., `pt-bonds` 00087032..., `pt-borrow` 3b5ddefc...,
  `pt-build` 6c2f5509..., `pt-house` fcec60d8..., `pt-labour` 4325f71b..., `pt-month` 3997dfb3..., `pt-pop` ade3df81...,
  main's md5 and the branch's alike.
- **The 42 islands' surveys:** asked cold on both trees, the same 12 with a crossing, the same tiles read (6,502) and plots
  expanded (962,911) in all (`SlotSurveys`); and `BridgeCheck` 8 shows each kept survey is a fresh survey's, field by field.
- **No change to what the islands notice or the advice says, or when:** the notice and the quote ask the game exactly as
  before (`Inbox.takeIslands`, `BuildAdvice.linkOf`, `bridgeWorksFor` untouched); the answer they get is the same record a
  fresh survey gives under the same key, so their words and their months cannot move. `IslandLinkCheck`, `FB13Check` and
  `IslandNetCheck` assert the asks are the same as before (their counters untouched).
- **Nothing new is saved:** the kept surveys and seeds are in no save (`SaveFileCheck`); nothing a screen reads is older than
  its month - the key is read on every ask, and every path that moves what a survey reads moves the key (section 2).

## 4. The harness (BridgeCheck section 8) and its mutations

`BridgeCheck` section 8, beside section 2's "the survey is kept", on the real Earth (Rotterdam, the check's fixture city):
the city owns squares on two islands of the delta, 648 (Goeree-Overflakkee, `LandmassCheck.thirdLandmass`'s square) and
10297, both unlinked and both among the bridge card's choices, each with its own crossing (15 and 21 plots). Its items, as
the brief numbers them:

1. Each island asked again in turn with nothing changed: the same object, no survey run (`BridgeSurvey.surveysRun`); a
   bridge's quote toward the first (`quoteBuild` through `bridgeWorksFor`), asked after the second's survey, runs none and
   prices the first island's crossing (450 m).
2. Each kept survey equals a fresh `BridgeSurvey.survey()` of the same ground, field by field: every record component by
   `Objects.deepEquals`, the doubles by their bits, the search's own time apart (`surveyDiff`).
3. Every path that moves the ground, each followed by "each island asked again surveys again, one survey each, each answer a
   fresh survey's" and "kept again: the same objects, no survey": a tile bought (the stamp moves, the version not); a link
   built (an instant bridge: the version moves, the stamp not); the same harness ground handed again; another harness ground;
   the real ground handed back (null); a tile bought on the real ground; a city loaded over this one (a new `CityLand`, the
   same ground); the centre restated (`setOwnedSqFt`, the land redrawn).
4. The seeds: on the real ground, for every landmass (home, each island, every id an owned tile's window names, 0 and an id
   no world has) the kept seed tiles equal `ownedTiles()` filtered by `mayHold`, in order, found in one pass; the surveys
   after seed from them (no second pass); after a purchase they are found again, once for both islands, the first island's
   grown 8 -> 12.
5. The mutations (`target/ap13/mutate.py`: the patched class compiled alone ahead of `target/classes`, `BridgeCheck` run):

| mutation | what it drops | `BridgeCheck` |
|---|---|---|
| M1 | the land's stamp from the key | red, 4: a tile bought (harness and real ground), the seeds found again, the centre restated |
| M2 | the landmasses' version from the key | red, 1: a link built |
| M3 | the clear when the key moves | red, 3: a tile bought (both grounds), a link built |
| M4 | the setter's clear | red, 1: the same harness ground handed again |
| M5 | the harness ground from the key | green: the setter clears (M4), so the key's fourth part is the second guard |
| M4+M5 | both | red, 8 and an exception: sections 1-3 are handed the last ground's surveys |
| M6 | fresh seeds when the key moves (the old ones kept) | red, 3: a tile bought on the real ground, its seeds, the centre restated |
| M7 | the `CityLand` from the key | green: a load passes `forgetTheCity`, which hands the city a fresh map and seeds |
| Mo | the kept fields outlive the city (`@OutlivesTheCity`) | green: the key's `CityLand` catches the load |
| M7+Mo | both | red, 1: a city loaded over this one |
| M8 | the seeds' filter (every landmass handed every owned tile) | red, 6: the filter's premise, the seeds twice, and three "fresh survey's" on the real ground (more seeds, so more tiles read) |
| M9 | the one slot back (each new survey evicts the rest: main's keep) | red, 9: item 1 and every "kept again" |

So every raise is red under its own mutation, the two pairs (M4/M5, M7/Mo) by the pair: each guard suffices alone. The labels
restated in `IslandLinkCheck` and `FB13Check` change no assertion; `IslandLinkCheck` gains one (the three asks run no search).

## 5. The measurement

On the slot 6 copy (md5 712490ca...), loaded through `GameFiles(dir, legacy)`, A B A B: main's classes (8fd94a001), the
branch's, main's, the branch's, each a fresh JVM (`SlotAB`: the load, the first month, five more months under JFR, then the
42 unlinked islands surveyed cold, `setBridgeGroundForTest(null)` first so nothing is kept). **Beside other builders** on this
laptop (committed 60-62%, a dozen sessions; the processor queue 1, 2, 0 and 19 at the four starts: the last beside this
batch's own suite, which went to the box), so every wall-clock figure is about twice a quiet one; the ratios and the
samples are not.

| | main 1 | branch 1 | main 2 | branch 2 |
|---|---|---|---|---|
| the load | 66.5 s | 62.3 s | 62.1 s | 69.6 s |
| the first month | 105.4 s | 23.0 s | 98.6 s | 22.6 s |
| the months after the first (mean of 5) | 26.7 s | 1.35 s | 27.0 s | 1.44 s |
| months a second | 0.04 | 0.74 | 0.04 | 0.70 |
| the 42 islands surveyed cold (12 ok) | 79.1 s | 4.4 s | 87.0 s | 3.9 s |
| JFR, main thread's samples in the months after the first | 5,864 | 139 | 5,874 | 144 |
| ...under `BridgeSurvey.survey` | 96.9% | 0.0% | 97.0% | 0.0% |

Each month's cash and population were the same on all four runs. The months after the first are about **19 times faster**;
on the branch nothing is left of the surveys there (the notice's asks are 0.7-1.4% of the month, the kept answers), and the
largest share is `AutoBuilder.pass` (24-26%), then the economy's own spread. The cold 42 run one seed pass and 42 searches
instead of 42 seedings, so **20 times faster**. The first month is 4.5 times faster, and what is left of it is not the
surveys: in a recording of the branch's six months (1,342 month samples, the first month about 1,200 of them) 858 samples are
`Game.reconcileMap` -> `CityMap.reconcile` -> `CityMap.layRuns` -> `CityRuns.layTo` -> `layHighways` ->
`CityMap$MapPieces`, the map laying its runs again once after a load (6 of 144 samples in the months after); the 42 first
surveys and their seed pass are 17% and 9%. That is section 8's row, not this batch's.

**The Build screens** (`SlotScreens BuildOverview,BuildRoads`, 3 paused redraws then 3 months each followed by a redraw;
main then the branch, one after the other, committed 61%):

| page | paused redraw, main / branch | **after a month**, main / branch | first show, main / branch |
|---|---|---|---|
| Build Overview | 165.9 / 152.6 ms | **1,958.7 / 157.7 ms** | 2,983 / 1,392 ms |
| Build Infrastructure (`BuildRoads`) | 29.8 / 22.6 ms | **1,910.1 / 28.1 ms** | 439 / 369 ms |

(the side session's quiet main: 1,070-1,230 and 1,141 ms after a month; the prototype 170 and 31). The redraw after a month
is now the paused redraw's: the quote finds its island's survey kept. No speed budget was raised; none was needed.

## 6. The calls taken

- ★ **The seeds kept beside the surveys in `Game`, not from `Landmasses`' recount.** The `Seeds` holder lives under exactly the
  surveys' key, so the two cannot disagree, and it is filled lazily by the first survey that seeds: a city that never surveys
  never pays, and a month whose land moves pays one pass (about one `mayHold` pass, ~1 s at 119,808 tiles) however many islands
  it surveys. The recount's own memory (`Landmasses.nearKept`) is capped at `NEAR_KEPT` = 100,000 tiles too, runs on its own
  triggers (`linkChanged`, offers) and is keyed by the world, not the land; tying the survey's seeds to it would join two
  memories with two keys and add the per-landmass lists to every city's books whether it ever surveys or not.
- ★ **A fresh `BridgeGround` per survey, only the seed lists kept** (not the ground object itself): the ground's scratch arrays
  stay per call as before, and `World.of` is asked as before. The prototype's per-island record (one key per entry) became one
  key for the map, cleared whole when it moves (the brief: "clear them all").
- **Home's seeds are every owned tile**, as `mayHold` answers; the pass files no list for home, since home is fixed for a
  `CityLand` (above) and its list would be the owned tiles again (about 1 MB at slot 6).
- **The surveys' counter in `BridgeSurvey`, the passes' in `BridgeGround`, both static** like `BuildAdvice`'s: the harness reads
  deltas on its one thread; a static in `Game` would meet the guard, and an instance field gains nothing here.
- **`bridgeGround()` package-private**, so `BridgeCheck` reads the game's kept seeds through the same door the survey does
  (it checks the key first, so a harness cannot be handed seeds from before a purchase).
- **One thread, so a plain `HashMap`** (traced after the review was owed, on the merged tree): the game's month runs on the
  JavaFX thread, from the clock's `AnimationTimer` in `UserInterface` (its handler calls `toggleNextMonth`, then the paced
  redraw), and every caller of `bridgeSurvey`, `bridgeWorksFor` and `bridgeGround` (the order, `hasBridgeFor`, `bridgeSpan`,
  `quoteBuild`, `BuildAdvice.linkOf` from the month and from the screens' `shown()`, `BuildCard`, `BuildScreen`, `MapView`'s
  island chips) runs there; `MapView`'s worker reads copies of the land, the land-quote thread prices land only, the save
  writer gets a snapshot, and neither `BridgeSurvey` nor `BridgeGround` starts a thread. Only harnesses call the game from
  another thread. So the kept map and the lazily filled seeds are reached by one thread, as main's one kept survey was.
- **No budget moved; `IDS_KEPT` not raised** (the brief: any cap is the next bigger city's cliff).
- **Restated labels, not assertions** (brief 3): each counted ask is still an ask; the new `IslandLinkCheck` line adds the real
  effect (no search) rather than changing the old count.

## 7. Checks

- **`./batch-check.sh --pick`** on the box (the pick ALL: `BuildAdvice` has 51 readers; review line "not needed - no money,
  saves or threading"): compile OK, the maps current, Stale 0 firm; the suite 297 harnesses in 3,052 s, **287 passed, 10
  red, all main's known** (exit 3): PowerPlanCheck, HousingDoorCheck, OrderDoorCheck, RoadCheck, MonetaryCheck,
  DenominationCheck, HealthCheck, RailDrawCheck, PlanCheck, GroundSkipCheck. Among the passed, the brief's: `BridgeCheck`,
  `IslandLinkCheck`, `FB13Check`, `IslandNetCheck`, `LandmassCheck`, `ReadPathCheck`, `SaveFileCheck`, `LongPlaytest`
  (and `InboxCheck`, `BuildCardCheck`, `BuildAdviceCheck`). A first start fell to the laptop when MA2's gate took the box;
  it was ended by its own process ids and started again on the box once MA2 had shipped.
- **The nightly harnesses an ALL pick leaves out**, by name on the box: `KeptCheck` (the brief's; the Build pages
  among its screens) and `BridgeMapCheck` (the bridges on the map), 544 s: exit 3, `BridgeMapCheck` passed, `KeptCheck`'s
  only reds main's two known KSV1 lines (Services: Health's General care, Utilities' Power), every Build page part green.
- **The dry run** (the pick ALL), after REV-AP13's SHIP on 2988ba287 and the orchestrator's go: `sh tools/gate.sh AP13
  --dry-run` on the box, the branch **3ccc836cf** on main **cdee95d26** (0.9.288, MA2), **exit 0**; the suite 3,027 s, known
  reds only, all main's (`docs/notes/gate.txt`): AutoBuildCheck, DenominationCheck, MonetaryCheck, OrderDoorCheck, PlanCheck,
  PowerPlanCheck, PriceLevelCheck, RailDrawCheck, RoadCheck; `unnamed.txt` empty. Kept on the box at
  `/home/jerus/cbs/runs/cbs-gate-AP13-ChPxwUjH` (copied to the laptop's `%TEMP%/cbs-gate-AP13-ChPxwUjH`).
- **The 4,000-month playtest**, both trees on scratch: both passed, the traces the same (section 3).
- **The mutations** (section 4): twelve runs of `BridgeCheck`, each red or green as the table says.
- **Where the tools are** (not in the tree): the drivers `SlotStep` and `SlotAB` (written here) beside the side session's
  `SlotSurveys`, `SlotScreens` and `OwnedTiles`, in this laptop's `%TEMP%/cbs-AP13/scratchpad/drv/src`; `mutate.py` and
  `mutate.sh` in the worktree's `target/ap13/`.

## 8. Next, not in this batch

- **AP14 (queued in the ship file): the first month after loading a played city.** With the surveys kept, slot 6's first
  month is 23 s on this laptop (about 11 s quiet), and about 70% of it is `Game.reconcileMap` laying the map's runs again:
  `CityMap.reconcile` -> `layRuns` -> `CityRuns.layTo` -> `layHighways` -> `CityMap$MapPieces` (`count`, `ensure`, `scan`;
  `LinkedMask.of`), once after a load (6 of 144 samples in a later month's recording). Recommended: find why a loaded map
  lays every run again rather than the runs that moved, under AP13's bounds (not one figure, nor the map's bytes, moves).
- **Not taken:** `EarthTerrain.IDS_KEPT` (100,000) is below slot 6's 119,808 owned tiles, so `World.idsNear` thrashes for
  anything else that walks every owned tile's window; after this batch no month's recording shows it (the seed pass reads
  each window once per ground; no frame of the month is above 3.5%). Raising the cap only moves the cliff to the next bigger city (the brief), so it stays.

## For the manual

Nothing a player reads changes: the islands notice, the bridge card and the Build screen's quotes say what they said, when
they said it. A played city with many islands no longer pauses for seconds at each month (the manual is not this batch's).
