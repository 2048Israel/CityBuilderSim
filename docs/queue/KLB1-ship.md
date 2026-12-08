<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-KLB1-yRtSLhAk -->
<!-- readiness: provisional -->
## changelog
### {next} — KLB1, UI: a kept node keeps the layout of its last use — 2026-12-07, ready, see docs/queue/KLB1-notes.md
UI: two states of JavaFX 21's own that no draw sets, mended in Kept's factories (RES5's dry run, KeptCheck 31 and SectorPictureCheck 8).
A label emptied after it had words keeps its skin's wrap size, so its empty line went unclipped (a hidden segment label 0 x 15 kept,
0 x 0 new): `Kept.newLabel()`, whose text goes with its words, now makes every kept label that can empty (SegmentBar, the construction
gauge, CohortBars, MirrorRows, ReplayMode, MapView, FoundingScreen, ShareLadder). A Text's height depended on JavaFX's JVM-wide string cache, which
hands a label's centred line metrics to a plain Text of the same words and font ("132k t" 15 px against 13): `Kept.text()` gives a
picture's words the centred bounds, one height always, the words where they were (SectorScreen's runs and halos). Turning the cache off
was rejected: it cost kept pages 1.4 to 2 times their month. KeptTextCheck, new, causes both: 8 of 25 FAIL on main, all OK here.
Interface only; no pixel moves. TXH1 queued (a measuring Text's height under the same cache).
## queued
| TXH1 | UI: a measuring Text's height under JavaFX's string cache (KLB1's cause B): TimeChart.MEASURE's word boxes and SheetTable's group header read a height that depends on which labels with their words were laid out before; a caused fixture red on main, then each mended at its cause | [TXH1](TXH1.md) |
| KGF1 | KeptCheck's UX20 "Government in the panel, Overview" on main's city since HO2 (0.9.300, the box): at month 7092 the wealth band falls to THIN or BROKE, so Government's card gains its fold "nothing to give back now: what three ways of it would cost" (GovernmentScreen, Kept.scope("nothing to return")), and the page's fold toggles go from 2 to 3 in one of the 4 months (3 of 4). The page is right to gain it; the check asks that the toggle set never change. Restate it by the check-reality rule (the toggles on the page both months are the same nodes, as the parts are), or hold the city in one band across the 4 months. The laptop meets the same class with 3 toggles (and "Government wide, every fold open"). Test only, no save change | [KLB1 notes 5](docs/queue/KLB1-notes.md) |
## known-reds
KeptCheck | Government in the panel, Overview: ...its 2 fold toggles are the same nodes after every month | KGF1 | 2026-12-08 | Red on main df3cb0b41 itself on the box, the same in four runs: HO5's control, KLB1's dry run (yRtSLhAk), and KLB1's two traces on main and on its tip with the toggles' words printed, each 7,878 OK and this 1 FAIL. At month 7092 the city's wealth band falls to THIN or BROKE, and Government's card gains its "nothing to give back now" fold: 2 toggles become 3 in one of the 4 months. HO2's path (owners trading homes) moves KeptCheck's city there; KMW1's gate, before HO2, had 3 toggles, the same all 4 months. KLB1 draws nothing on Government's pages
