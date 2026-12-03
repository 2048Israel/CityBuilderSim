# UX23-C - the time chart once for every chart: notes

UX23's first slice (docs/queue/UX23.md, section 7), built on batch/UX23-C from origin/main 621594042 (0.9.259).
Interface only: no model file a month runs moves; no save format change; no ensemble.

## The design (decided 12-02, before the code)

- **ChartModel** (model, pure; ChartCheck holds it):
  - `OWN_PANE_SHARE = 1/3`, the own-pane rule's dial. `lay(units, moves, places)`: lines of one unit share an
    axis unless one moves under a third as far as the unit's largest mover in the window; the first group on
    pane 0's left axis, the first group of another unit on its right, every other group its own pane.
    `Place` AUTO, LEFT, RIGHT, OWN: the player's choice from a line's chip; a screen's own lines are laid
    where the screen put them (LEFT or RIGHT by their side) until the player moves them, since a screen
    drew a threshold or a target to be read against its line (Alerts' steps would otherwise split off).
  - `setExact(from, to)`: the window to whole months, inside the data, at least MIN_SPAN.
  - `indexed(values, months, lo, hi)`: 100 at the first recorded month in the window; null for a line
    whose base is zero or below (it keeps its own unit, said on its chip).
  - `Setup`: what the player made of one chart (its window, the lines added, where each goes, the index,
    the legend's hidden lines, the picker open and its filter), by the chart's key, for the session, never
    saved.
- **ui.TimeChart**: panes under one time axis (squashed is gone); the toolbar's From/To fields; the strip's
  span drag; the legend's chips with left/right/own and the cross; "+ a series" and the picker (a filter box
  over every TRACES series, History's presets as chips that fill it); the index switch; the cursor reads
  every line in its own unit (and its index). A small chart keeps its look, with an "open" corner button:
  the same chart full size (a main twin, under the header, ui.showChartFullScreen) with every control, its
  Setup shared, so what the player sets there is drawn on the small chart when they come back.
- **TimeChart.Source**, which HistoryScreen implements: the catalogue (TRACES), the presets, a series as a
  line aligned to a chart's months, and the full-size view.

## Calls taken
