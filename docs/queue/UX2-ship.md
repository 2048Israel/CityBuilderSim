<!-- readiness: provisional -->
## changelog
### {next} — UX2, the frame: the map as the ground — 2026-11-29, ready, see docs/queue/UX2-notes.md
The first of the UI lane's builds, from UX1's four picks (all A). The city opens on its map, and every page lies over it:
the rail's minimap is gone, and the map's key folds behind a door under the zoom, bottom right. The 84 px header is one
52 px strip: the clock and speed, then the treasury, population, GDP, inflation, out of work and the rate, each a label
in its area's colour over its figure and short line (a line yields to the tooltip when a 1,536 window has no room for
it), then Needs you, the building chip (the construction strip's right-edge tab until now), the rating, the inbox and
Menu, moved from the rail's foot. ui/Frame holds the 560 px panel beside the rail and the wide sheet over the dimmed map
to a 44 px gutter, each under a path line (Back, the crumbs, Wide, close): Back and Esc step up a level, a crumb's page
keeps its scroll, and the same rail button again closes it. No page has its narrow form yet (UX9-UX13), so every page
opens wide, unchanged. The keys 1-9 and 0 press the first ten rail buttons, Esc folds the sheet, then the panel, and Space
pauses. FrameCheck proves the frame in the real window; the model is untouched (the trace's eight md5s are main's).
## known-reds
UiSteadyCheck | 4. 015-build-freight: a month keeps | UX7 | 2026-11-29 | F3 on Build > Freight: a month moves the page's place 0.6 px, its place held as a fraction of a page that grew; main shows it on this page too (7b41beaba on the PC, 2026-11-29: 79.7 px to 80.3), and which pages show it varies by run (UX2-notes 3)
UiSteadyCheck | 4. 024-people-household: a month keeps | UX7 | 2026-11-29 | F3 on People > Household money: the same, 0.6 px (main 7b41beaba on the PC, 2026-11-29: 519.5 px to 518.9) (UX2-notes 3)
