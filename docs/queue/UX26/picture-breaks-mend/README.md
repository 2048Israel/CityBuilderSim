# Picture's shared breaks: reviewer P1 proof

These are the two full named box BooksPanelCheck runs on HEAD
3929d4475b162a9307193ef9d5168d8e689157ff plus the pinned final guard, over
main bbbefc61722bee403aa4b0f016088209a03038b7. No ALL run is included.

| Subject | Mutation | Result |
|---|---|---|
| `/home/jerus/cbs/runs/check-UX26.1DE0VF` | Delete only Picture's breaks attachment | 427 OK, four explicit Picture failures, exit 4 |
| `/home/jerus/cbs/runs/check-UX26.bjLfND` | Original production bytes restored | 431 OK, zero failures, exit 0 |

Both runs execute all 11 sections and the same 431 assertions. The original
positive model-break premise and all four By stage control paths stay green.
[Assertion controls](assertion-controls.txt) and the [one-line mutation](mutation.diff)
identify the exact laws. Production code is restored byte for byte, the guard
is unchanged during both runs, the UX26 reservation is released and all owned
PID/start identities have ended; see the [report](report.txt).

Every `.gz` preserves the raw source bytes, including original line endings.
The [manifest](raw-artifact-manifest.json) names each source, archive, raw byte
length and SHA256, verified by decompressing each of the 79 archives. Plain
report, summary, control, mutation and fast log files are LF reading copies.
`proof/` holds the receipts and source pins; `negative/` and `restored/` hold
only this invocation's harness/suite/compile/timing/red files. Other cached
harness logs and the prior-run snapshot folders are deliberately excluded:
they are not additional runs of this source. The raw production backup stays
untracked; its exact bytes are pinned by the original/restored SHA256 and git.

`launcher/` preserves the guarded two-phase command and its native receipts.
`local/` preserves fast20/21, driver scripts, fresh exit receipts and cumulative
memory/JVM logs (the current admissions start at 22:53 local on 6 December).
Fast20 compiled an interim presence lookup; only fast21 and the two box runs
verify the final guard. No tolerance, economic premise or production file was
changed to obtain these results.
