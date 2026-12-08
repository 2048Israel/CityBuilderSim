<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-KMW1-HpnKZxDp -->
## changelog
### {next} — KMW1, a kept node resets the sizes it does not own — 2026-12-07, ready, see docs/queue/KMW1-notes.md
A kept page hands its nodes back by class and by order, so where a row before a node came or went the node was another call's, and it
kept the min width (or any size) that call had set: MED3's land office kept "THE LAND IS NOT BOUGHT" at -fx-min-width USE_PREF_SIZE,
which a page built new lacks (KeptCheck 33). Kept now owns a stock node's six sizes by its draw (JavaFX's nodes and its own boxes):
what its last draw's code set and this draw's did not goes back to a new node's, told by JavaFX's style origin, with no invalidation
where the draw sets the same size again. A size the node was born with, one a listener set, a bound one and a styled one stay, and a
node of the game's own class keeps its sizes (HousingPane sets its height only when its picture changes). Pieces.prefSize, SheetTable.fit
and Settings.square set an unchanged size through its property rather than skip it, so their draw claims it and no layout is asked.
KeptSizesCheck (new) causes the case for each size, red on main (7 of 44), and counts the layouts an unchanged redraw asks. KLB1, the
same law on another property, needs its own mend at the call and stays queued.
KeptTimingCheck hard on the box: 34 of 34 within their dials, the nearest Real Estate's Operations 10.7 of 15 ms.
