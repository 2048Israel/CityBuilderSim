<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX23-C-jVqXpQOm -->
<!-- readiness: provisional -->
## changelog
### {next} — UX23-C, the time chart once for every chart — 2026-12-03, ready, see docs/queue/UX23-C-notes.md
Every chart is now one chart (`ChartModel`, `ui.TimeChart`). Its window is typed into From and To or
dragged as a span on the strip; the range buttons, pan, the wheel and the double-click stay. "+ a series"
puts any series City History records on any chart, through a picker with a search and History's presets.
Nothing is drawn flat, by one dial (`OWN_PANE_SHARE`, a third, rejoining at `OWN_PANE_REJOIN`): a line
moving under a third as far as its unit's largest mover gets a pane of its own, titled with why, a screen's
own lines too (the central bank's M0 under M2), while a threshold stays beside its line; each chip places
its line by hand. The index rebases every line to 100 at the window's start, said on each chip and on a
small chart; the cursor reads each line in its own unit. A small chart opens full size from its corner.
What a player sets is kept for the session by the chart's key, never in the save. Fourteen screens' calls
ask `TimeChart.kept`. ChartCheck 10-15, HistoryCheck 8 and KeptCheck 14b, each red by mutation. Interface only.
