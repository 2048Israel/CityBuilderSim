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
