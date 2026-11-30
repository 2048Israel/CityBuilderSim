# SFP1 — The sector flow counts the power sold (with FRW1 and AU1)

Builder: Codex (GPT-6.1-Sol). Branch `batch/SFP1`, cut from main
`149f4ad1a`. Requirements: the SFP1, FRW1 and AU1 rows in `QUEUE.md`,
FC2b notes sections 3 and 8, and RES3 notes.

## SFP1: the power sold

Main `149f4ad1a` reproduces the two recorded SectorFlowCheck failures at
month 61 (native builder verdict 3, known reds). The additional catalogue
fixture causes finished generating works explicitly, including the Pulp Mill,
instead of relying on a played city's investment timing. Final figures and
the green regression verdict follows below. On unchanged main with this
fixture, month 6 finishes every generating works and establishes a positive
tariff. Iron & Steel's 14,400 kW books powerSold 288.558874327 D$ thousand,
and Wood Products' 13,500 kW books 270.523944681; each flow is short by exactly
that power revenue, including after reload. At month 9 the same standing
works have a zero tariff, zero power revenue and zero gap. The fixture's
positive-tariff, native surplus and finished-works premises pass on main.

The fixture-only builder run exits 4 with fourteen failing assertions: the two
existing lines and twelve new paid/reload row-and-total failures. Every fixture
premise and unpaid assertion passes. Red logs are kept in the power helper's
`target/SFP1-power-red2-checks/`.

★ Add the statement's saved `powerSold` as a null-good output with home
revenue and uncounted units, in the same way as the existing work rows. The
screen's work branch calls its shared `outputWords` helper, which names the
grid-power row itself. No model ledger or production figure changes.

Review kept the catalogue-derived coverage and both tariff sides. It moved the
caption assertion to the JavaFX harness: loading SectorScreen by reflection in
the model-only SectorFlowCheck would introduce a JavaFX runtime dependency.
Two development compiles stopped before running the model check: the new
fixture first passed a double to an integer consumption setter, corrected by
rounding its excess-demand requirement upward; the temporary caption assertion
then referenced a package-private screen type, removed as above. Neither is
reported as a model-test result.

Final power helper run: `./batch-check.sh SectorFlowCheck`, exit 0, one
passed and zero failed; maps regenerated and Stale had zero firm findings.
It ran locally while the box was reserved, after waiting at 85–87% committed
memory. The adopted tree is exactly that tested tree. Its baseline, red2,
green2 and memory logs plus the helper report are copied under
`target/SFP1-evidence/power/`. The two SFP1 lines are removed from
`docs/notes/known-reds.txt` in this mend.

## FRW1: the rent weights on load

The source differs from the queue's historical account: RES3 already carries
an exact family weight for typed rents. Live `updateWorkforce` always calls
`clearTypedHousing`, activating the housing market and billing typed weights.
`FamilyModel.house` is now called only by the rebuild, never the live month.
Native founding's inactive market has zero weights. Save format and its floor
are both 67, introduced by RES3, so the old positive untyped path is not reached
by a supported native city. The historical FC2b red is not reproducible honestly
on present main by manufacturing an inactive market with positive weights.

★ Regression only, using real typed takes/billing with carry dust and an
ordinary save/load continuation; no Game or save-schema change. An initial
recommendation to reuse the extras family key and retain missing-key
subtraction was superseded by that reachability evidence. Changing the
unsupported fallback would add work outside the present cause. Existing old
format refusals and native founding behavior remain. Results follow.

The empirical native fixture starts from ParkingCheck's mixed rental city at
month 19, adds family apartments and studios, and migrates 450 residents.
After exactly two presses, at month 21, it has total
837.5040493078409 (`408a2c084b00e5fc`), studio 41.55161678216829
(`4044c69b60f3ab35`) and family 795.9524325256727 (`4088df9e94f1ab4a`).
Total minus studio is 795.9524325256726 (`4088df9e94f1ab49`), one ulp below
the actual family half. Both readers and the file retain the exact weights
on unchanged main. The shipped fixture uses two presses and asserts this
condition rather than searching for a month that happens to carry dust.

The empirical continuation failed because the new fixture omitted restoring
ParkingCheck's harness-only investment hold after load. That control is
explicitly unsaved, and ParkingCheck's own reload reapplies it. Applying the
same fixture inputs to both loaded twins preserves the exact-bit and native
audit assertions; it changes no production or save behavior.
The exploratory `SaveFileCheck` run finished with fifteen new continuation
failures from that omitted control, and all preexisting assertions and new
opening/file/founding assertions passed. The next fixed-count test initially
reapplied the hold to both readers' cities and continued both with the live city.

The next fixed-fixture run proved ordinary `loadGameSave` continuation at
months 22 and 23 bitwise, with both native money audits closing. Ten remaining
new failures came only from advancing the low-level `loadGame` reader after
initializing a founding city. `loadGameSave` rebuilds the runtime with
`buildWorld` and initialization before calling that reader; a direct reader
call does not clear/rebuild that state. ★ Keep its opening-bit coverage and
the supported wrapper's full continuation. The additional raw-reader
continuation was outside that method's contract. No preexisting assertion or
requested ordinary continuation/audit assertion is removed, and Game stays
unchanged.

`ReloadCheck` passed, builder exit 0, in 495 seconds on the laptop; Stale had
zero firm findings. Its log has a trailing autosave-history rename warning
after "All checks passed", naming only `reloadcheck-earth` scratch. Source/log
inference: the harness calls `System.exit` without a final `awaitSaves`, while
TempDirs' shutdown hook removes its PID directory and SaveWriter is finishing
the history file. `saveForQuit` waits for production quit. Record this as
scratch shutdown noise, with the passing verdict and warning both retained;
it needs no FRW1 production change or extra replay.

Final `./batch-check.sh SaveFileCheck`: exit 0, all assertions passed on the
laptop, Stale zero firm findings. `ReloadCheck` also exited 0 as above. The
ninety-line harness regression is the only source diff for FRW1;
Game and the save schema are unchanged. Reports, all exploratory/final logs
and final suite verdicts are copied under `target/SFP1-evidence/rent/`.
The stale FRW1 SaveFileCheck approval is removed from known-reds.

| month | total | studio | family | result |
|---:|---:|---:|---:|---|
| 21 | 837.50404930784090 | 41.551616782168290 | 795.95243252567270 | one-ulp subtraction dust; file and both opening readers exact |
| 22 | 836.26062147004050 | 41.218126054334995 | 795.04249541570550 | supported live/load twins exact; audits close |
| 23 | 837.10313106608200 | 40.890573501508480 | 796.21255756457360 | supported live/load twins exact; audits close |

## AU1: the auction chart's drawn figures

The comparison must include rendered geometry and exact formatted text, and
the draw must consume the same prepared values. Whole-pixel rounding would
miss changes in antialiasing. OpenJFX 21's own
[Polygon](https://raw.githubusercontent.com/openjdk/jfx/jfx21/modules/javafx.graphics/src/main/java/javafx/scene/shape/Polygon.java),
[Polyline](https://raw.githubusercontent.com/openjdk/jfx/jfx21/modules/javafx.graphics/src/main/java/javafx/scene/shape/Polyline.java)
and [Line](https://raw.githubusercontent.com/openjdk/jfx/jfx21/modules/javafx.graphics/src/main/java/javafx/scene/shape/Line.java)
convert their geometry to floats for their drawing peers. That is evidence
for a shared float-coordinate representation, rather than an arbitrary
tolerance on raw auction amounts; label layout still needs its actual drawn
values. The helper's proposed implementation and red/green results follow.

## Decisions and validation

- Merged main `0f89da9c0` (FC3, 0.9.237) after it shipped. Only the two
  generated aggregate indexes conflicted; retained main's copies and will
  regenerate them from the combined sources. No production source conflict.
  The final integration checks run on this merged model, separately from the
  component proofs against `149f4ad1a`.
- `./batch-check.sh --fast` on the combined FC3/SFP1/FRW1 tree: exit 0,
  compile passed, maps regenerated and Stale had zero firm findings. Kept in
  `target/SFP1-evidence/merged/fast.txt` (owned runner PID 28572, finished).
- Each mend has its own commit. No publisher records, game version, real save
  slots or manual files are edited.
- The source account is checked against main before each mend, using a fixture
  that causes the condition. Existing conservation and save checks remain.
- Worktree data paths name main's `earth-2.bin` and `world-1.bin` explicitly.
- Diagnostic helpers work in separate scratch worktrees, one at a time, and
  report in at most fifteen lines (contract section 4).
- Initial unchanged-source `./batch-check.sh --fast`: exit 0; compile passed,
  maps regenerated without a diff, Stale reported zero firm findings. Log:
  `target/SFP1-evidence/initial/fast.txt` (owned runner PID 39476, finished).

## For the manual

The sector's output flow includes power sold to the grid in its revenue.
The rent regression and chart correction do not change the player's rules.
