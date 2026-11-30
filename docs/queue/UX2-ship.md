<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX2-Ykco5ox9 -->
<!-- readiness: provisional -->
## changelog
### {next} — UX2, the frame: the map as the ground — 2026-11-29, ready, see docs/queue/UX2-notes.md
The first of the UI lane's builds, from UX1's four picks (all A). The city opens on its map, and every page lies over it:
the rail's minimap is gone, and the map's key folds behind a door under the zoom, bottom right. The 84 px header is one
52 px strip: the clock and speed, then the treasury, population, GDP, inflation, out of work and the rate, each a label
in its area's colour over its figure and short line (which yields to its tooltip in a 1,536 window), then Needs you,
the building chip (the construction strip's tab until now), the rating, the inbox and Menu, moved from the rail's foot.
ui/Frame holds the 560 px panel beside the rail and the wide sheet over the dimmed map to a 44 px gutter, each under a
path line (Back, the crumbs, Wide, close): Back and Esc step up a level, a crumb's page keeps its scroll, and the same
rail button again closes it. No page has its narrow form yet (UX9-UX13), so every page opens wide, unchanged. The keys
1-9 and 0 press the first ten rail buttons, Esc folds the sheet, then the panel, and Space pauses. A month keeps every
scroller on a page at its pixel, on every page, and a toast coming or going keeps the page's (UX1's F3, Kept.Places).
FrameCheck proves the frame in the real window;
the model is untouched (the trace's eight md5s are main's).
## known-reds
UiSteadyCheck | -build-industry | UX2 | 2026-11-29 | F3 mended by UX2: a kept draw holds every scroller on the page in pixels (Kept.Places, FrameCheck 13), and section 4 is green on all 123 pages, under Monocle as on the box (UX2-notes 9 and 10)
KeptCheck | Profit page: a policyRow was found on the page of this city, to put the pointer on | HT1-H | 2026-11-30 | Red on plain main ddbe3a946 (0.9.228) on this PC as on the box's UX2 dry run 3, the same line at the same month (Taxes' Profit page at 3681): section 80 wants a policyRow (a row with a click) on that month's page and main's played city has none to put the pointer on. A fixture that finds its condition in main's played city instead of causing it; KeptCheck is nightly, so MKR1's gate, whose model move it follows, did not run it. UX2 touches no model and not PolicyScreen; docs/queue/UX2-notes.md 14
