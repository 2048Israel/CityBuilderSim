# UX23-C - the time chart once for every chart: notes

UX23's first slice (docs/queue/UX23.md, section 7), built on batch/UX23-C from origin/main 621594042 (0.9.259),
merged with main at 0.9.260 (UX14), 0.9.261 (UX24), 0.9.262 (HO4; its credit pane draws no TimeChart) and 0.9.264
(MTI1, UX18; UX18's one line in KeptBench, `s.placing.stop()` gone, is beside none of this batch's; no page here has a Build), and 0.9.265 (OBK1, the model alone, byte-identical).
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

- **History's page stays as it is** for UX23's later slice: its folded picker on the left stays (it and the
  chart's picker hold the same picks); its two small charts (the pins) have no key and no source, so no
  open button; only the big chart is keyed ("history").
- **Small charts keep their look.** The corner open button opens a main twin full size
  (`Source.openFull`/`closeFull`, laid under the header); what is set there is drawn on the small chart.
- **A screen's own lines are laid by the rule too** (the review's P1; at first they stayed on their side,
  which left the central bank's M0 flat on $0 under M2): each side's largest mover keeps that side; a line
  that shares with it, does not move in the window, or is dashed (a threshold, a target, a reference) stays
  on that side with it, so a threshold is read against its line; one that would be drawn flat takes a pane
  of its own, read in the screen's axis words for its side. Lines that step and are solid are laid by the
  rule like any other: the Fund's "your average cost" and "put in, less taken out", if they move under a
  third as far as the worth, get a pane of their own; the chip's "left" puts one back. History's and the
  picker's lines are `ruled`, laid by the rule as before. With the index on, every line is laid by the rule
  (`screensOwn` is off), so a flat threshold, 100 throughout, gets a pane of its own rather than sitting
  beside its line (REV-UX23-C's note, not blocking); Jerus can say if he wants it beside its line.
- **The largest mover of a unit keeps the axis** (lay() orders unit by unit, largest mover first): the one
  that would be drawn flat is the one that goes to its own pane, and the pane's title says which and why,
  either way round ("under a third as far" or "over three times as far").
- **Panes divide the plot** 2:1:1... (`FIRST_PANE_WEIGHT` 2, `PANE_GAP` 30 on a main chart, room for the lower pane's title, `SMALL_PANE_GAP` 14 on a small one, room for the tick words at two panes' edges),
  frozen while a drag moves the window so lines never jump pane mid-drag; laid again on the release. The
  stack (History's GDP layers) is not drawn when indexed: its parts are not lines of the index.
- **The cross shows only on lines the player added**; a screen's own lines are hidden with the chip, as
  before. The left/right/own toggles show once the chart has two lines; pressing the lit one hands the line
  back to the rule.
- **Setups are kept per chart for the session** (`ChartModel.setup(key)`); a new city puts every window back
  on its range (`ChartModel.windowsBackOnRange`, from History's leaveCity). Charts are pooled per key
  (`TimeChart.kept`, a Kept scope "chart " + key), so a screen's chart is the same node from month to month.
- **The picker is laid inside the head** (child 0 of a main chart), so ChartFitBench still reads child 0 as
  everything above the plot.
- **The overview strip:** a press outside the window that drags is a span; a press that does not drag still
  centres the window, now on the release.
- **A month landing leaves the player typing.** City History's redraw handed the focus to its page unless
  its own filter box had it; with the chart's From, To and search boxes on the page that ended a player's
  typing every month and committed half a month. The redraw now leaves the focus in a chart box
  (`TimeChart.typing()`, in `showHistoryMenu`). Found by KeptCheck 34 on the merged tree, whose History
  filter box had become the From box; KeptCheck 14b now holds it.
- **`squashed` is read no more**: `setData` keeps the parameter so no screen's call changes for it; the own-pane
  rule decides. ChartFitBench's fixture no longer squashes.

## Every screen's call into TimeChart that changed

Each screen made `new TimeChart(...)` itself; each now asks `TimeChart.kept(key, ui.historyScreen, window,
hidden, main)`, the same chart from month to month, with History as its source (its picker, its open
button). No other line of a screen changed.

| screen | line | key |
|---|---|---|
| AlertsScreen | 279 | `"alerts:" + kind` |
| BankScreen | 5548 | `keyOf("bank", lines)` (its window `historyWindow`) |
| CentralBankScreen | 967 | `"centralbank:" + key`, titled |
| FinancesScreen | 2254 | `"finances:owed"` |
| FinancesScreen | 6155 | `"finances:" + title`, titled |
| FundScreen | 1293 | `"fund:worth"` (main, `worthWindow`, `worthHidden`) |
| FundScreen | 1827 | `"fund:price:" + c` (main, `priceWindow`, `priceHidden`) |
| GovernmentScreen | 2915 | `"government:output"` |
| PolicyScreen | 3355 | `"policy:priceRate"` |
| PolicyScreen | 4795 | `keyOf("policy", lines)` |
| ResearchScreen | 1189 | `"research:" + title`, titled |
| TradeScreen | 1310 | `"trade:rate"` main, `"trade:rate:small"` small |
| TradeScreen | 2245 | `"trade:tenYears"` |
| VaultTable | 285 | `"vault:" + title` (main, its window and hidden), titled |
| HistoryScreen | bigChart | `"history"`, the source itself; `picks(...)` hands it History's picks |

HistoryScreen also: `implements TimeChart.Source` (a new banner, "EVERY CHART'S PICKER (UX23-C)": the
catalogue of TRACES, the topics from its presets, a series as a line, the full-size view); the three-units
refusal of the log scale gone (the panes take a third unit); AXES_INFO and LEAD_INFO say the panes.

## Shared files, added beside

- `ui/KeptBench.java`: the fresh-build swap keeps and restores the picker's topics and groups beside the
  legend and ranges (`keptTopics`, `keptGroups`); the big chart's picker opened, typed into and read
  (`historyPicker`, `historyPickerShown`, `historyPickerTyped`, `historyPickerNodes`, `historyPickerRows`,
  `historyChartMade`), and the big chart's From box typed into, read and left (`historyFromFocus`,
  `historyFromState`, `historyFromBlur`, `historyFromShown`, `historyWindowOnRange`, `historyRangeOn`; after the
  review `historyFromFocus` focuses first and then types, as a player does, and `historyFromBlur` leaves with
  the text the box holds; the shared `historyRange(int)` is used as it is). One shared method
  changed: `filter()`, City History's filter box for KeptCheck 34, was the page's first text field, which
  is now the big chart's From box; it is the first outside a TimeChart (`inChart`), the box it always meant.
- `ui/FinancesBench.java`: `type` and `enterBox`, "the page's box" for FinancesPanelCheck (the Fund's Portfolio
  search), took the page's first text field, which is now the worth chart's From box; each takes the first
  outside a TimeChart (`inChart`, beside them). The pick did not name FinancesPanelCheck; the dry run's
  selection did, red on two lines ("...and the table is shorter for it"; "Enter in the holdings' box opens
  the first holding found").
- `KeptCheck.java`: section 14b added after 14 (the open picker kept across three months; a month landing
  while the player types in the From box; after the review, a From box focused and left untouched across a
  month on the ten-year window, which commits nothing); 14's and 15-19's lines are as they were.
- `ui/ChartFitBench.java`: no squash; the second line on the right.
- `ui/ChartBench.java` (new): the fixtures ChartCheck 10-15 and HistoryCheck 8 press, on the FX thread; it
  types into From and To through `TimeChart.typed`, as a player's keys would.

## For the manual

Not this batch's to publish (the manual is edited at a milestone or at Jerus's request); what its chart page
would say:

- **Every chart is one chart.** City History's big chart, and the big charts on Trade, the Fund and the vault,
  have the same controls; a small chart on any screen has an open button at its top right, which opens it
  full size with all of them, and what you set there stays on the small chart.
- **The window.** Type its first and last month into From and To ("Mar 1925", "3/1925" or a year), or drag
  a span on the strip under the chart. The range buttons, dragging the window, the wheel and the
  double-click back to the range work as before. A window that ends on the newest month follows it.
- **Any series on any chart.** "+ a series" opens the picker: a search over every series City History
  records, its topics (History's presets) that fill the chart at once, and the groups. A line you add has
  its own colour and a cross to take it off; the legend still hides and shows a line.
- **Nothing drawn flat.** Lines of one unit share an axis unless one moves under a third as far as the
  other in the window; that one is drawn in a pane of its own under the first, and the pane's title says
  why. It goes back only once it moves two fifths as far, so it does not jump as months land. A third unit
  gets a pane too. A screen's own lines follow the same rule; a threshold, a target or a level that does not
  move stays beside the line it is read against. A line's left, right and own buttons put it where you
  want; pressing the lit one hands it back.
- **The index.** "Index" rebases every line to 100 at the window's first month, so lines of any unit
  compare their shapes; each chip then says "index, 100 at the window's start", and a line that starts at
  zero or below keeps its own unit and its chip says so. A small chart with the index on (set on its full
  size view) says "Index · 100 at" its first month on its plot.
- **The cursor** reads every line in its own unit, and its index beside it when the index is on.
- **Kept for the session**: each chart remembers its window, lines, places and index until you quit or open
  another city; nothing of it is saved with the city.

## Each new section red by mutation

Each mutation is one line of a copy of one file, compiled alone in front of `target/classes` (never in
the tree), run through a scratch driver of the section alone (`target/ux23c-mut/`, not kept); the same
drivers on the unmutated classes are green (ChartCheck 10-14: 0 FAIL; HistoryCheck 8: 0 FAIL).

| section | mutation | reds |
|---|---|---|
| ChartCheck 10, the own-pane rule | `ChartModel.shares`: `0.25 * big` for `OWN_PANE_SHARE * big` | 4: just under the third a pane of its own, from either side; the pane's title |
| ChartCheck 11, an exact window | `ChartModel.setExact`: `lo = from` for the clamped month | 2: given end first; months outside the data held to its ends |
| ChartCheck 12, the index | `ChartModel.indexed`: `+ 1` on every value | 5: 100 at the first month, in proportion, a later window, on the chart |
| ChartCheck 13, each line in its own unit | `TimeChart.readings`: every line read by the first line's `reads` | 2: money, per cent and people read alike, with and without the index |
| ChartCheck 14, kept for the session | `ChartModel.setup`: a new Setup at every ask | 11: window, lines, picks and places lost on the chart made again |
| ChartCheck 14, nothing in the save | `DataSave.stamp` appends the session's chart keys to the version | 2: the save differs field for field; it names a chart's key |
| HistoryCheck 8, every chart's picker | `HistoryScreen`'s catalogue drops the last TRACES series | 4: 298 of 299; the search; nothing typed finds all; unreached `weightHomeCoal` |
| KeptCheck 14b, the open picker kept | `TimeChart.chipsAgain` draws into a new pool each time | 2 of 14b (the same nodes 0 of 3; no node made 0 of 3), and 14's chips, 18's chip |
| KeptCheck 14b, typing kept across a month | `showHistoryMenu` hands the focus to the page whatever the chart's boxes hold | 1: what is typed in From replaced by the window's month ("Nov 1942") and the focus gone |

The review's mends, the same way (the drivers of ChartCheck 10, 12, 14 and 15 on the unmutated classes: 0 FAIL):

| section | mutation | reds |
|---|---|---|
| ChartCheck 15, a screen's lines by the rule | `layFrame`: every screen line forced onto its side (`if (true)`), as before the review | 3: M2/M0 one pane; M0's pane in the screen's words; landing months never split |
| ChartCheck 15, a threshold beside its line | `layFrame`: the dashed and the unmoving no longer kept on their side | 1: the value's flat steps and floor in panes of their own |
| ChartCheck 10 and 15, hysteresis | `ChartModel.shares`: `OWN_PANE_SHARE` where a line is apart | 2: between the third and `OWN_PANE_REJOIN` it rejoins, in the model and as months land |
| ChartCheck 15, the chart remembers what is apart | `layFrame`: `apart[j] = false` | 1: as months land, it rejoins at the first month past the third |
| ChartCheck 15, panes inside a small plot | `paneFrame`: the gaps not closed, `room` at least `count * MIN_PANE_H`, as before the review | 1: eight panes on a 110-pixel chart run past its plot |
| ChartCheck 14, the index said on a small chart | `paint`: `drawIndexWords` not called | 1: the small chart writes nothing ("null") |
| ChartCheck 12, the chips' index words | `chipUnit`: the unit words whatever the index | 2: an indexed chip says "percent"; a zero-start one says nothing of why |
| ChartCheck 12, one tooltip | `paintWindowRow`: `HistoryScreen.tip` on every frame | 2: a new tooltip each frame, and once pressed |
| KeptCheck 14b, an untouched box commits nothing | `commitWindow`: `typed = true` | 1: left untouched, the box commits "Nov 1942" and the window leaves its range (the driver of 14 and 14b unmutated: 0 FAIL) |

## What the checks showed

- **The pick** (`sh tools/pick.sh origin/main HEAD`, 28 harnesses; `batch-check.sh` runs every harness whose name
  holds a picked one, 31): on the laptop, the box held by gates and dry runs all morning, on the merge with 0.9.262
  (7280b3d6c): 30 passed in 12,096 s, and LongPlaytest red on main's known line alone ("industry stands farther
  out than the homes", m2400, 48.36 km against 43.36: `docs/notes/gate.txt` 56, `known-reds.txt` 78).
- **After the merge with 0.9.264** (MTI1, UX18): `--fast` green (Stale 0 firm); KeptCheck, UiSteadyCheck,
  FrameCheck, ChartCheck and HistoryCheck again, the harnesses that read both UX18's files and this batch's: "suite OK - 5 harnesses". On the merge with
  0.9.265 (OBK1, no file near this batch's) `--fast` green.
- **Before that**: ChartCheck, HistoryCheck and ChartFitCheck on the box; the UI group (KeptCheck, UiSteadyCheck,
  ChartCheck, ChartFitCheck, HistoryCheck, KeptTimingCheck, FrameCheck, ToastCheck) green on the merge with UX14.
  KeptTimingCheck raises no budget.
- **On the review's mends**, merged with 0.9.266 and HT1-H2 (9602eeb41): ChartCheck, ChartFitCheck and HistoryCheck
  on the laptop before the merge, then KeptCheck, UiSteadyCheck, KeptTimingCheck, FrameCheck, ToastCheck, ChartCheck,
  ChartFitCheck and HistoryCheck on the gate box: "suite OK - 8 harnesses"; `--fast` green (Stale 0 firm).
  KeptTimingCheck raises no budget. REV-UX23-C: SHIP on 36d53ec1c.
- **Every new section red by mutation**: the tables above.
- **Pictures**: `docs/studies/ux23c/`, History, Trade's currency and the central bank's history, both cities,
  before and after.
- **The review line**: "needed - money: ui/BankScreen.java, ui/CentralBankScreen.java, ui/FundScreen.java;
  threading: +java.util.concurrent.ConcurrentHashMap in ChartModel.java, +Platform.runLater in
  ui/ChartBench.java". The money screens' change is their call into TimeChart alone (the table above); the
  threading is `ChartModel.SESSION`, the session's Setups by key, written from the FX thread and read by
  ChartCheck's driver, and ChartBench's fixtures run on the FX thread through `Platform.runLater`.

## The review's mends (REV-UX23-C on 294c8d0c0: NOT SHIP, two P1, three P2, two P3)

1. P1, a screen's own lines are laid by the rule too (`TimeChart.layFrame`): each side's largest mover keeps the side the
   screen gave it; a line that shares with it, does not move in the window, or is dashed (a threshold, a reference, an
   expectation) stays on that side with it; one that would be drawn flat is laid by the rule (AUTO, its unit the
   screen's side), so it takes a pane of its own, read in the screen's axis words. ChartCheck 15 holds it (an M2/M0 shape
   two panes in the screen's words; a value and its flat dashed steps one pane).
2. P1, a small chart with the index on writes "Index · 100 at <month>" on its plot (`indexSays()`); ChartCheck 14.
3. P2, an indexed line's chip says "index, 100 at the window's start"; one the index cannot rebase, "its own unit:
   starts at zero or below". The cursor's card says "index 104.3", not a bare figure.
4. P2, the index switch's tooltip is set once and its text changed in place (`Kept.tipOf`), not made each frame.
5. P2, From and To commit only what the player typed (`fromEdited`, `toEdited`, set by typing in a focused box); a box
   focused and left untouched across a month commits nothing. KeptBench types as a player does (focus, then text) and
   blurs with what the box holds; KeptCheck 14b adds the untouched box across a month on a sliding window.
6. P3, hysteresis: a line in a pane of its own rejoins only at `OWN_PANE_REJOIN` of the mover; panes on a small chart
   are capped so each keeps its least height inside the plot.
