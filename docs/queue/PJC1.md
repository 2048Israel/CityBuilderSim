# PJC1 — Partners' retained chart matches the new picture

Found by SFP1's unchanged-main AU1 reproduction on `0f89da9c0`
(0.9.237), 2026-11-30. Records-only main `5514bd914` has the same
PartnersPage, KeptBench and committed KeptCheck sources.

After this finding, main 0.9.238 (`883902655`, including UX8) changed the
chart/probe formatting APIs. The evidence below remains tied to the named
base; verify the current controlled case before treating it as a current
failure or choosing a fix. SFP1's final integrated UI run will record that
result. Do not assume that a former three-pixel count or mechanism persists.

`KeptCheck` section 103's controlled BF1-K probe fails:

> Partners' chart told other places for the buyers to join is the same picture as one built new, to the pixel (pixels that differ: 0 3 0 0 0) FAIL

The one-size premise passes, with zero mismatches. This probe calls no game,
month, save or load method. It is independent of the played-city path, and
has no current known-red or queued owner. Do not pass it as a shipped FS4/FB2
fix or as load noise: neither a node attribution nor a load cause is proved.

Trace the three pixels in the second telling, then mend the retained chart
or its supported layout/snapshot path. Keep every exact pixel and dimension
comparison, the controlled input sequence and retained-node requirements.
Do not add a tolerance, hide the case with a different city, force wholesale
rebuilding, or change the model. Preserve the former BF1-K triangle fix.

Start with the maps and one method at a time:

- `ui/PartnersPage.java`, `CurveChart.set` (base line 977), `layoutKey`
  (1018), `build` (1029), `px` (1096), `layoutChildren` (1110), and triangle
  `points.setAll` (1160). All three joins remain in range, so `shapeOf`
  stays constant. `layoutKey` includes raw share/name and requests layout.
- `ui/KeptBench.java`, `partnersChartProbe` (6093), `probeFixed` (5879),
  `passes` (4276) and `pixelsOf` (312). Both formatters are `Locale.ROOT`
  `%.1f`/`%.4f`; themed hosts are 900×300. Before every snapshot each
  unmanaged chart is `resizeRelocate(0,0,877.3,250)`.
- `KeptCheck.fb2Repairs` (9947), probe call (10027), strict assertion (10036).
  Line numbers above are on the named base; use `tools.Where`, not old ranges.

The fixed curves are `xs={.0001,.001,.01,.1}`, `net={5,4,2.5,1}`,
`world={3,3,3,3}`, `dot=null`. Buyer names stay `buyer 1/2/3`; only the
three `Join.share` values change:

| state | shares | differing pixels |
|---:|---|---:|
| 0 | .00123, .00337, .0113 | 0 |
| 1 | .00131, .00347, .0119 | 3 |
| 2 | .00127, .00341, .0117 | 0 |
| 3 | .00123, .00337, .0113 | 0 |
| 4 | .00139, .00359, .0121 | 0 |

One chart is reused; a fresh chart and Scene are built for every state with
identical current inputs. The probe returns total differing pixels, pixels
past `SHADE_LEVELS`, and a bounding box. The strict law uses total == 0;
`SHADE_LEVELS=64` is only diagnostic. Capture those existing diagnostics,
primitive coordinates and label bounds to distinguish line, triangle and
label before choosing a fix. The first run logged only totals, so the
channel magnitudes and offending node are not known yet.

`docs/queue/FB2-notes.md` lines 58–65 describe the former fractional layoutX/Y
triangle-cache fault and its direct-points remedy. That remedy is present on
this base; its former proof had zero differences in all five tellings.

Expected source scope: `ui/PartnersPage.java` and the existing controlled
probe/assertion in `ui/KeptBench.java`/`KeptCheck.java` as needed for a caused
regression. UX8 owns money formatting in these pages; keep to the chart.
Run `./batch-check.sh --fast` and named `KeptCheck` through the usual runner.
The default model trace must remain unchanged; no model/save/version change
is required. Notes carry a For the manual section; the manual is not this job.

Evidence: SFP1 helper's `target/SFP1-chart-phase1/checks/KeptCheck.log:5834`
and `target/SFP1-chart-partners-note.md`, retained by SFP1 under
`target/SFP1-evidence/auction-main/`. Native full KeptCheck took 3,243 seconds,
with this failure, AU1, and two unrelated approved HT1-H failures.

End only process trees you started, by their own process ids (capture the PID when you start it), never by image name, a name filter or pkill -f. Other sessions and a tray program called MemWatch run on this PC and must survive. Every helper brief you write carries this rule word for word.
