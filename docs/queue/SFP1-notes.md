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

Investigation and checks in progress.

## AU1: the auction chart's drawn figures

Investigation and checks in progress.

## Decisions and validation

- Each mend has its own commit. No publisher records, game version, real save
  slots or manual files are edited.
- The source account is checked against main before each mend, using a fixture
  that causes the condition. Existing conservation and save checks remain.
- Worktree data paths name main's `earth-2.bin` and `world-1.bin` explicitly.
- Diagnostic helpers work in separate scratch worktrees, one at a time, and
  report in at most fifteen lines (contract section 4).
- Initial unchanged-source `./batch-check.sh --fast`: exit 0; compile passed,
  maps regenerated without a diff, Stale reported zero firm findings. Log:
  `target/SFP1-fast.txt` (owned runner PID 39476, finished).

## For the manual

The sector's output flow includes power sold to the grid in its revenue.
The save and chart corrections do not change the player's rules.
