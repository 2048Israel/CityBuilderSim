# MWT1 — the map never waits for the Earth's picture

Jerus, 2026-11-30: "the fact that the map is the main view really slows down the game doesnt it?" He was offered two
fixes (the map, the builders' priority on the laptop) and answered "Just the map" (18:51). Measured and briefed by the
desk session; queued by the orchestrator, first of everything.

THE DEFECT. The screen thread waits on EarthData.blob()'s one lock (synchronized over the file read and the inflate, EarthData.java:536) while the Earth picture's threads hold it.
- Since UX2 (0.9.229) a city opens with the map on the ground: Frame.place() -> MapView.ground() -> openBig() -> globeUp() (MapView.java:2587) -> GlobePicture.prepare(). Until UX2 that ran only on Expand. KEPT is static, so it is once a game run per Earth data, at the first Earth city opened (FoundingScreen:1478 also makes it).
- prepare() makes two pictures (FIRST_ARCMIN, then ARCMIN) on a pool as wide as the cores: 19 threads in the recording. They read through EarthTerrain.farTerrain -> reliefOf -> FarShares.build -> EarthData.raw -> blob. Nearly all their samples are in FileChannel pread (2,046 of 2,411 native samples) and Inflater (325), inside the lock.
- They run at MIN_PRIORITY (prepare sets it; the pool's threads inherit it), so with the machine busy the lock's holder is the one thread that gets no CPU: a priority inversion, the screen waiting on it.
- The screen thread's two ways in, from JavaMonitorEnter: MapView.draw -> overlays -> depositIcons -> LandMap.fieldsIn -> CityLand.fieldsIn -> fields -> kept -> World.fieldsInCell -> build -> EarthTerrain.build -> cellsPass -> EarthData.raw (83.7 s); and Game.nextMonth -> reconcileMap -> ... EarthTerrain.tileTerrain -> draw -> bilinear -> Reader.slot -> EarthData.raw (26.9 s).
MEASURED on a copy of Ersia (slot 3, month 1234, ~700k people), main 0.9.237, real D3D window 1920x1200, the laptop heavily loaded (processor queue 55 to 99, 1.4 GB free): the screen thread waited 110.3 s of 616 in that lock, all of it held by "globe-picture": 2.2, 12.2 and 67.3 s in the first minute after opening, 26.8 s in a later month. On a quiet laptop it will be far less; I could not measure that. His own session (play2.jfr, 12 min) began 4 minutes after he loaded and shows no wait on it; nothing contradicts the cause.

WHAT DONE LOOKS LIKE (yours and the builder's to design; no model change, traces byte-identical):
1. A cached tile is never waited for, and a read of one tile never holds another's: the read and the inflate outside the lock, one reader a key (or the equivalent). Same bytes, same cacheBytes bound, inflations counted as now.
2. The screen thread does not wait on the disk for the map's drawing: depositIcons' cells come back from WORKER as the far nodes' ground does, drawn when there. The month's reconcileMap may read, but never behind the picture's queue.
3. The Earth's picture is made when the view is about to need it (near the globe's handoff, or on the founding screen), not as the city opens; and not on every core at once while the clock can run. Zooming out to the globe still shows what it does today (the DRAWING_EARTH note meanwhile).
4. No lock that the screen thread or the month can want is held at MIN_PRIORITY.
A harness that causes it: a slow EarthData source with one thread in a read, and a cached raw() and another key's raw() on a second thread both return without waiting; opening a city on Earth starts no "globe-picture" thread until the zoom asks; red on main by mutation. Then the probe again for a before and after, on a quiet machine, in the notes.

ALSO SEEN, not this batch's, say if you want them queued: the copy ran about twice the months a second with a page in front as on the ground (0.50 against 0.22 to 0.29 at 10x and 50x, 2 cycles). The machine and the still-running picture make that untrustworthy, so please repeat it after the mend (MapCost -Dmc.views=ground,page): if it stands there is a second cause, and PaintCollector.waitForRenderingToComplete (21.7 s of 616) is the first place to look. And the auto-builder was 43% of Ersia's month (WorksValue.relief/financing -> quoteLongBondForCash -> runAuction, 22%).

EVIDENCE: C:/Users/Jerus/AppData/Local/Claude-Data/claude_pzs8sxrjxfjjc/side-session-notes/local_ed7d24b0-099e-4a35-8329-8e638d214cbc/night/map-freeze-1130 (MapCost.java the probe, go.sh how it is run, run1.txt its table, probe.jfr, play2.jfr, blk2.py prints the waits: FX is "WindowsNativeRunloopThread" in probe.jfr, "JavaFX Application Thread" in play2.jfr). Ersia is copied from his saves, never opened in place.

## The orchestrator's lines

- The two things ALSO SEEN: after the mend the probe runs again on a quiet machine (the notes: before and after, page in
  front against the ground, 2 cycles). If the page-against-ground gap stands, the second cause is queued with its
  evidence, not built here. The auto-builder's share is AP10's row.
- UX5 (the map's hooks) and UX4 (the needs sidebar) touch `ui/MapView` beside this: keep to the reading path
  (`EarthData`, `EarthTerrain`, `ui/GlobePicture`, `LandMap`'s fields, `MapView.globeUp()` and `depositIcons`) and merge
  them as they ship.
- A stranger's review (threading). No ensemble: no model figure moves.
