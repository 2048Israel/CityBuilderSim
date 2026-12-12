# SAVE1 — save conversion

The loader currently refuses below the prelaunch floor and deserializes before any conversion. The ordinary `.bak` is replaced on every save: it is not an enduring conversion original. SAVE1 prepares raw save/history JSON before rebuilding a city and preserves every original component separately.

★ Before launch the existing format/floor rule stays. `LAUNCH_SAVE_FORMAT = 0` means the launch has not happened; the launch release pins it to the last default demo format recorded by the publisher. The floor and this pin cannot change afterward. WD1 format 69 is prelaunch, so format 68 is not owed if 69 is the last demo; merge WD1 before final review.

The simulation is untouched. No ensemble is owed unless native fixture loads expose a changed model figure. The default release keeps one immutable young/grown pair per released format; another build of the same format reuses that pair.

## Checks and review

Baseline `./batch-check.sh --fast`: green (compile 173s, maps generated, zero firm Stale findings). The origin batch/SAVE1 ref was an orchestrator-created placeholder at main, not a previously shipped batch; batch-id initially reports its ancestor guard until the first branch commit is pushed.

Core implementation and native fixture checks are in progress. Final measurements, the source reproduction and review outcome follow here.

## For the manual

After launch a city carries forward through newer public builds. A conversion logs its source, destination and steps. Its original save, history and map are retained separately from the rolling save backup. Prelaunch demos still follow the launch note: only the last free demo format is promised to carry into the paid game.

## Source finding and caused check

The original compiled 0.9.317 / format-68 loader accepted the real scratch probe city (month 19) with `cash` renamed to `legacyCash`, silently restoring 0 instead of 2171.2706939736354, with no load failure. This is the future schema-change failure SAVE1 prevents, not a claim that a released format-68 city already uses that key. Evidence: `target/load-trace/baseline-original.out`, captured before compiling candidate code. The new scoped test registers 68→69 against that native save and restores the exact cash through both loader entry points. Published constants are unchanged; the test registry is restored in `finally`.

The prepared bundle parses and converts raw save/history before typed deserialization and before replacing the active city's managers. An incomplete chain, failing step, malformed transformed history or unwritable original backup leaves the city and source files alone. Missing/damaged history on an unchanged current-format save retains the previous behavior. Originals use source format plus SHA-256 in separate immutable filenames, including the map, so the rolling `.bak` can continue normally. Three queued overwrites plus a direct history write prove they survive.

★ Preservation is eager after conversion and validation, before rebuilding, rather than hooking each separate writer: every subsequent writer is safe, including autosave and history-first calls. The converter changes no month logic or saved economic figure on the current path.

## Native fixtures and budget

Native scratch slot-10 cities, with actual public borrowing and business lending, were captured from this build without editing their JSON. The pair is about 1.3 MB compressed, with native history/maps and a manifest of original byte hashes and figures:

| Format | Month | Population | Cash | Public debt | Business debt |
|---|---:|---:|---:|---:|---:|
| 68 young | 19 | 285 | 2180.809785738327 | 10 | 42.23052900468971 |
| 68 grown | 120 | 709 | 3464.1162458021695 | 10 | 428.00700919939766 |

The compatibility section verifies original hashes, exact loaded population/cash/debts/date/history count, then three audited months for each newest-format city. Older supported formats load only; historical prelaunch formats below the current floor are checked for intact refusal. Every default tagged release captures a missing current-format pair after checks, before publication, including a dry run; existing pairs cannot be changed or deleted. Untagged process releases skip capture. The release records its demo format until launch; the launch pin must match the previous default demo.

Measured on this laptop using the same ten native refusal artifacts and all original refusal/read-path assertions: repeated 19-month source/twin setup cost 144.36s + 102.36s before, versus 24.85s + 49.83s with one shared played source/twin per harness. The saving is 172.04s, replacing more than the new compatibility section's approximately 42s. Evidence: `target/load-trace/refusal-{before,after}-{normal,reads}.out`. Each artifact still performs native hash/schema checks, fresh and active refusal, source/history byte guards, manager identity and repeated reads. No conservation or save check was removed.

Helper review: the core slice followed the selected preflight/eager-original design. The builder corrected the publisher's capture argument to the numeric format directory and required every component; added publisher guards against editing historical fixtures and moving the pinned floor.

## Validation at the review candidate

`--fast`, SaveFileCheck (402.2s, including the compatibility section before its final registration), ReadPathCheck (92.5s), SaveSlotCheck and ReloadCheck all passed. SaveSlotCheck retained its existing soft timing observation. The final standalone SaveCompatibilityCheck passed after registering it in AllChecks and removing the duplicate invocation from SaveFileCheck. After merging FRZ1 / 0.9.318 and main's SCT1/contract records, `--fast` and the standalone compatibility check passed again with zero firm Stale findings. The native fixtures retain the original 0.9.317 producer stamp; they were not regenerated to match a newer build.

The source branch changes no month behavior and no native load figure, so there is no ensemble. WD1 has not shipped at this point; its prelaunch 68→69 bump need not carry 68 unless 68 is the final free-demo format. Before the launch pin is set, the publisher verifies it against the last released demo-format record. Main is merged again when WD1 ships.

The first publisher selftest was invalidated by its disposable bare clone copying the shared repository's live multi-pack index: 125 cascading fetch/dirty-tree failures started before the native fixture helper. A helper traced the missing pack index and switched fixture cloning to `--no-local`, ensuring an independent negotiated object snapshot. The selftest also covers incomplete capture failure/rollback, repeated-format retention, launch-floor pinning and immutable historical files.

One-in/one-out over the persistence-policy/machinery files (`docs/contract.md`, GameVersion's floor policy, ship.sh, tools/save-fixtures.sh and tools/ship-selftest.sh), notes and ship file excluded: currently +136/-150 lines. The removed floor-policy chronology duplicated SAVE_FORMAT history and still prohibited conversion; publisher/selftest removals are redundant spacing and narration, with assertions retained.

Pick: ALL (322 harnesses). Review required: saves (GameFiles, format/floor policy and load path); the pick also reports the scoped test registry's volatile reference as threading. A stranger's saves review is required before readiness. Full publisher selftest completion is recorded below.

The isolated publisher selftest finished in 67m34s, 205/261 assertions. Its first 90 assertions passed, including every SAVE1 capture, rollback, retention and launch-policy assertion. Its first failure (`fail-91.txt`, 01:50:01) explicitly reports `No space left on device`; truncated judge inputs and failed checkouts invalidate subsequent results. The orchestrator confirmed this laptop's C: reached zero bytes free. No independent script failure was found. Evidence is retained at `target/SAVE1-selftest-evidence/`, with `target/SAVE1-ship-selftest-final.{txt,err,exit}`. Maximum committed memory in that run was 65.21%; all its jobs have exited. This is not a green full publisher selftest, and no exemption or `--red-ok` was used.

YS1 then shipped and was merged at 5f5cbd6a1. Its new scratch-on-disk and red-run evidence cleanup remain in the combined selftest; the only textual conflict was its opening setup, resolved in favor of YS1. Its untouched-model cost policy is retained. Updated one-in/one-out count for the same policy/machinery files: +136/-149 (notes/ship excluded). Final shell syntax checks passed.

Automatic approval review rejected recursive deletion of the completed selftest scratch areas before execution (tool reason: `blocked by policy`). No evasive retry was made. The orchestrator is told the exact remaining paths for cleanup: `%LOCALAPPDATA%/Temp/cbs-ship-selftest-Sk8hTzev`, `%LOCALAPPDATA%/Temp/cbs-ship-selftest-70namX68`, and `target/SAVE1-policy-smoke-{EveEgHzb,VjTVZ8Vz}`. The two full failed runs' small diagnostic logs are retained in this worktree's target folder.

Final merged validation: guarded `--fast` and standalone SaveCompatibilityCheck both passed after YS1 (logs `target/SAVE1-fast-YS1.txt`, `target/SAVE1-compat-YS1.txt`), with zero firm Stale findings. The review candidate keeps its provisional marker; readiness and the ALL/branch-publisher dry run wait for the orchestrator's review/go. No ensemble or dry run has been started.

## P1 review mends

REV-SAVE1 found two load-path defects at 18b105f8d. Both were reproduced against that compiled candidate before changing the implementation (`target/load-trace/restore-probe.out`). A converter left `buildings` null and changed the native young city's month 19 to 26 and cash 2180.809785738327 to 14525.809785738327. The failed load had already replaced its building/history managers and those figures, and logged conversion success. The same probe showed the legacyCash menu reporting 0; changing the old cash field to an object made the header null and disabled Load. These are real failures of preparation, beyond the original raw-key reproduction.

★ A load now validates the complete restore and all derived rebuilds in a separate scratch Game before touching the active city. Both public loaders follow that path and rebuild from the prepared save. Staged managers cannot be transplanted because their callbacks belong to their Game, so the active restore uses independently deserialized copies of the converted trees; converters still run exactly once per load. The staged map is copied from the captured source bytes to scratch slot 10. The process currency is restored in `finally`. Originals and the conversion-success message follow successful full validation. This supersedes the earlier candidate's insufficient typed-parse validation.

The menu now reads raw format metadata, runs the conversion chain, then deserializes the converted header. Its eligibility retains the source format and its figures come from the converted fields. Unsupported formats get only safe scalar metadata for their existing refusal message. Menu reads preserve every source byte and create no originals or conversion log.

SaveCompatibilityCheck causes both P1s: each public loader rejects the null-buildings result with one clear failure and no success announcement, preserving world, building/economy/population/debt/history identities, month, exact cash, currency and all three source files. The legacyCash and object-to-number headers must both enable Load with exact figures. A focused native helper found no additional concrete route/alias/global-state defect; the builder strengthened its suggested single-failure assertion and reviewed the complete diff.

Mend validation: guarded `--fast`, SaveCompatibilityCheck, SaveFileCheck, ReadPathCheck, SaveSlotCheck and ReloadCheck all passed, with zero firm Stale findings. The final compatibility harness took 22.5s; the other harnesses took 313.4s, 73.0s, 204.0s and 658.0s respectively on this laptop. Logs and per-harness summaries are `target/SAVE1-mend-*`. The compatibility harness remains below the 172.04s saved by the unchanged refusal assertions' shared native setup. The complete-restore check adds work only when loading; the simulation/month sequence and exact native loaded figures remain unchanged. No ensemble is owed.

The orchestrator removed the completed selftest scratch folders and requires the full publisher selftest on the box at the authorized branch-gate dry run. No further publisher selftest was started on this laptop.

## PKR1 merge for the second review

Merged origin/main's PKR1 (ec77a54ad), retaining its pick/scope rules, simulation classification and dependency/name-only handling. The automatic merge kept SAVE1's publisher capture, launch-floor policy, historical-fixture freeze and selftest cases. `tools/pick.sh` matches the PKR1 parent and `tools/save-fixtures.sh` matches SAVE1's parent. The resulting pick remains ALL, 322 harnesses; review: saves and the scoped volatile test registry. The native loaded figures and month trace remain unchanged.

A focused helper found an inherited execution gap in both parents: full-suite gates skipped changed-script selftests, so this ALL branch would not run the full publisher selftest at its branch-gate dry run. ★ Fresh gates now run the changed scripts' companion tests after their selected checks, whether the pick is ALL or smaller, before sealing reusable evidence; PKR1's selection itself is unchanged. A caused publisher case temporarily enables dispatch and checks both one companion invocation on a full gate and a failing companion stopping it. That new case and the complete publisher selftest await the authorized box dry run; neither was claimed green locally.

Merged validation: `--fast` passed, shell syntax checks passed, and pick-selftest passed 33/33. The save-source code is the already-green P1 mend commit; PKR1 changed only publisher/process files. Final one-in/one-out for the named policy/machinery files, notes and ship file excluded: +145/-150. The branch retains its provisional marker for REV-SAVE1's reread. No dry run has started.

## Optional map P2

REV-SAVE1 accepted both P1 mends at 4f3ba533e and the PKR1/publisher merge, then found a regression in the staged restore's map capture: an I/O failure reading an unchanged-format map prevented its otherwise valid city from loading. The existing readTheMap path treats that sidecar as optional and defers redraw; preparation had accidentally made it mandatory.

The native young format-68 fixture now holds its real map under an exclusive Windows file lock, or removes its POSIX read permissions until `finally`. It asserts that the path remains a regular file and actual byte reads fail, loads the current city with its exact figures and deferred map, then attempts a format conversion under the same failure. That conversion must refuse before replacing active managers/world/figures/currency or preserving originals. Unlocking verifies all native save/history/map bytes are unchanged. The fixture never skips a permission bypass: it reports failure if OS reads were not denied. This laptop's Windows lock was exercised, and the gate box's read-only `id -u` returned 1000, so its POSIX fixture runs as an ordinary user.

The helper captured a clean red before the fix: exactly the current-format load assertion failed, while actual OS denial, strict conversion refusal and byte/original guards passed (`target/load-trace/p2-optional-map-red-suite.txt`, `p2-optional-map-red-harness.log`). Preparation now catches map-read IOException only when the format is unchanged. A converted save still requires every existing original map to be readable before the city changes; readable maps continue through staged validation as before. The builder reviewed the fixture and implementation diff.

Guarded `--fast`, SaveCompatibilityCheck (24.8s) and ReadPathCheck (93.0s) passed after the fix, zero firm Stale findings. Logs and per-harness summaries are `target/SAVE1-p2-*`. The compatibility check still costs less than the 172.04s replaced by the preserved refusal assertions' shared setup. No month behavior or native loaded figure changed; no ensemble is owed. The provisional marker remains and the authorized box branch-gate dry run keeps its orchestrator-assigned turn.

## Branch-gate publisher failure and mend

The orchestrator ran the branch-gate dry on the box at `/home/jerus/cbs/runs/cbs-gate-SAVE1-bzfgg4wN`, 12:40–13:29 on December 12. Its branch was e7b573a7e223b7351d81c75d17ec8935cfca317d and main was dceca0dc56d163e26e79b50fa919d53d77a2e827 (0.9.323). It stopped before the suite: publisher selftest 244/281, 37 failures, zero unnamed suite lines. This failed run cannot supply reusable green gate evidence; its files were only read, never executed or modified.

A fresh native helper traced every failure to SAVE1's selftest setup, not the outer gate or guardian:

- 93–94: the full-gate companion case left the race worktree on batch/SFT. Its `pull --ff-only` diverged, so the supposed racing main push never happened; RC shipped on the first attempt, leaving its rerun nothing to ship.
- The other 35: SAVE1 put its fake Java in the existing `bin` directory and exported that directory permanently. The later cancellation fixture put a Git shim there. It stayed on PATH and cancelled later fixture pushes, sometimes trying to write `/cancelled` outside a run. Publication failures were 135, 136, 138, 140 and 148; reuse failures 150, 151, 152, 157–161 and 165; registry failures 168–171; launcher/publication failures 178, 179, 181–184, 189, 191–192, 195, 198–201, 210, 267 and 279. The MERGED text in some saved fail files was stale out.txt, not their cause. Case 279 failed publication while its adjacent yield assertion passed.

★ The fake Java now has its own `java-bin` directory, so the deliberately scoped Git cancellation shim remains scoped. The companion cases restore the race worktree to scratch before the original race cases. The existing race, rollback, publication, registry and ensemble-yield assertions remain intact; no exemption or new queue row was added. Main's SCT1-C 264/264 run did not have either contaminating SAVE1 addition. The helper's trace and complete failed stdout are in `target/publisher-readonly/`.

Merged origin/main 0.9.323 at 994177484 before the mend. All source merges were automatic; generated-document conflicts were resolved by regenerating the indexes. Guarded `--fast` passed with zero firm Stale findings. After merging, the native SaveCompatibilityCheck also passed (56.9s), retaining exact loaded figures and audited continuations. No ensemble is owed: the simulation/default trace is unchanged by SAVE1.

The full publisher selftest then ran on the box in a new scratch clone of 1533781027399812835e82042b8805886f181a44, `/home/jerus/cbs/scratch/SAVE1-publisher-nSUf9zlO`, never on the laptop or inside the retained gate run. It passed **281/281**, exit 0, in 5m28s (17:51:37–17:57:05 UTC). Both companion-dispatch cases, both original race cases, every formerly failing case and both ensemble-yield assertions passed. Full evidence: that scratch directory's selftest.log/source.commit/selftest.exit; copied stdout `target/SAVE1-publisher-box-selftest.log`, metadata `target/SAVE1-publisher-box-run.txt` and `target/SAVE1-publisher-box-times.txt`. All started jobs exited.

This mend changes only publisher-test setup after merging main. Shell syntax and whitespace checks passed; the provisional marker stays for a fresh authorized branch-gate dry run. Updated policy/machinery one-in/one-out, notes/ship excluded: +146/-150.

## Initialized restore and single load diagnostics

The next branch-gate dry run, `/home/jerus/cbs/runs/cbs-gate-SAVE1-azsgO42b`, tested branch 87bbde4fde377c4dc4c2b3087c44fe2c2f51427e against main dceca0dc56d163e26e79b50fa919d53d77a2e827 (0.9.323). Its publisher selftest passed 281/281; the suite took 2380s and stopped with 30 unnamed lines. Its local immutable copy is `C:/Users/Jerus/AppData/Local/Temp/cbs-kept-SAVE1/cbs-gate-SAVE1-azsgO42b`. No command was run inside either retained run.

A native helper traced the load failures to SAVE1's staged-restore routing. The public direct loader always took the cold/menu rebuild path, replacing the initialized city's BuildingManager and DebtManager. LabourCheck and MonthPostsCheck retained their original manager, cleared its stacks, then correctly found that it had not read the save; RateRuleCheck correctly required the same DebtManager to read it. The invalid recording-ID checks in ReplayCheck correctly required one warning, but staged validation and the active restore both printed it. These reds were caused by SAVE1, not changed simulation behavior; the existing assertions reproduced them in the gate before this mend.

★ The public direct loader again distinguishes cold from initialized games. A cold load still builds the catalogue/world; an initialized load waits for outstanding saves, completes the same isolated restore validation, then restores into the managers its screens and callers already hold. This supersedes the earlier P1 note's statement that both routes rebuild. The conversion chain still runs once, and originals and success logging still follow full validation. Game-owned restore diagnostics now suppress their staged copy, including invalid recording IDs, unknown building/debt types, construction records, water rights and map fallback. Sanitization and all restoration work run during validation as before; a staged failure still produces the single preparation failure. No check, fixture, assertion, catch behavior or month behavior changed.

The builder reviewed the helper's Game-only diff. Guarded `--fast` passed (zero firm Stale findings), followed by the requested `batch-check.sh LabourCheck MonthPostsCheck RateRuleCheck ReplayCheck` plus SaveCompatibilityCheck: all five exited 0. The box held PTW1's ensemble, so the normal dispatcher ran them one at a time on the laptop under its admission rule; the JVM wrapper also checked committed memory before local starts. Reported harness seconds were 150.2, 26.4, 44.3, 1486.8 and 47.4 respectively. Logs are `target/SAVE1-restore-{fast,checks}.txt` and `target/checks/`. A read-only helper confirmed the repaired manager identities/stack totals, both invalid-ID loads with exactly one warning, malformed-restore atomicity and the optional-map cases. The compatibility check retained exact native figures and its audited continuations; its 47.4s remains below the 172.04s replaced by shared refusal setup. No ensemble is owed: the simulation/default trace and native loaded figures are unchanged.

The green ReplayCheck still emits its existing JavaFX configuration/CSS warnings. Its assertions and exit status are green; the judge's red files are empty. They were included among the failed gate's extracted ReplayCheck lines, not independent save failures. No warning exemption was added.

The orchestrator explicitly identified the remaining KeptCheck Services assertion as main's, also present in SCT1's dry run, and instructed SAVE1 not to mend it. Its own failure reports every displayed value and dot agreeing with the model (16/16 each), but zero figures moving over the fixture's months. That fixture-moment premise belongs to the active SCT1 suite cut (its brief requires shorter cities to retain every observed moment). The exact Services line is named under SCT1 in the ship file; the existing KeptCheck known lines stay with their existing owners. No new row or `--red-ok` was used.

Origin/main remains dceca0dc5 after fetching. The policy/machinery one-in/one-out is unchanged at +146/-150, notes/ship excluded. The provisional marker remains for the orchestrator's next authorized branch-gate dry run.
