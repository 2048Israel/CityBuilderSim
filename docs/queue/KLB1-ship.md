<!-- readiness: provisional -->
## changelog
### {next} — KLB1, UI: a kept node keeps the layout of its last use — 2026-12-07, ready, see docs/queue/KLB1-notes.md
UI: two states of JavaFX 21's own that no draw sets, mended in Kept's factories (RES5's dry run, KeptCheck 31 and SectorPictureCheck 8).
A label emptied after it had words keeps its skin's wrap size, so its empty line went unclipped (a hidden segment label 0 x 15 kept,
0 x 0 new): `Kept.newLabel()`, whose text goes with its words, now makes every kept label that can empty (SegmentBar, the construction
gauge, CohortBars, MirrorRows, ReplayMode, MapView, FoundingScreen). A Text's height depended on JavaFX's JVM-wide string cache, which
hands a label's centred line metrics to a plain Text of the same words and font ("132k t" 15 px against 13): `Kept.text()` gives a
picture's words the centred bounds, one height always, the words where they were (SectorScreen's runs and halos). Turning the cache off
was rejected: it cost kept pages 1.4 to 2 times their month. KeptTextCheck, new, causes both: 8 of 25 FAIL on main, all OK here.
Interface only; no pixel moves. TXH1 queued (a measuring Text's height under the same cache).
## queued
| TXH1 | UI: a measuring Text's height under JavaFX's string cache (KLB1's cause B): TimeChart.MEASURE's word boxes and SheetTable's group header read a height that depends on which labels with their words were laid out before; a caused fixture red on main, then each mended at its cause | [TXH1](TXH1.md) |
