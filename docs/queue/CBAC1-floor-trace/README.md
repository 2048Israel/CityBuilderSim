# CBAC1: the floor experiment, before any further mend

Captured 2026-12-05 against the compiled model at **53afbb719**, merged with main 0.9.284. This is diagnostic evidence;
no model, fixture, assertion, horizon or parameter was changed. The source calls the compiled `NeutralRateCheck.economy`
as its reference, reproduces the same month sequence with observations, and compares core, dial, estimate and stop flag
**to the bit in every row**. Both 1,200-row runs have zero mismatches. The reference tail means and floor counts also match.

- [OWN.csv](OWN.csv): the unchanged estimate-freezes-at-stops bank.
- [LEARNS_AT_THE_FLOOR.csv](LEARNS_AT_THE_FLOOR.csv): the existing counterfactual, bypassing only that freeze with the same evidence gate.
- [FloorTrace.java](FloorTrace.java): isolated package-local diagnostic source; no Game or save starts.
- [summary.txt](summary.txt): the successful driver's output, including the original machine's retained CSV paths.

Month numbers are the fixture's **0 through 1199**. `core`, `annual_inflation` and labour readings are the inputs before the
month's rule. The one-price fixture uses core as its annual headline, exactly as its two-argument `ruleMonth` does. Labour
is read against the old trend, then the trend updates. `raw_gate_verdict` observes the actual `neutralEvidence` decision;
`actual_verdict` separately names holds at the raw rule's stop. Rates are fractions: `.02` is 2%, not 0.02%. The `next_*`
columns follow the unchanged shock and accelerationist equations. `reference_*` and `fixture_bits_match` audit reproduction.

The shock first changes next month's core after m600. Both legs permit downward learning m601-675; the last OWN update
is m613. Raw advice crosses below zero at m614 while the actual dial is still 2.5%. The existing `revisedNeutral` stop guard
then freezes the estimate through m1199. After the true neutral returns at m618 the dial is still 2%; core continues falling.
At m648 core passes below -2.4%, and the first actual zero dial is m654. At zero dial the fixture's exact equation is
`core_next = core + .04 * (.024 + core)`; below `-.024` it moves farther negative. The counterfactual reaches its estimate's
lower bound at m708 but has the **identical core/dial/stop path**, including all 546 floor months. The later labour veto
m676-706 occurs after the raw stop has become permanent. There is no evidence disagreement at the decisive onset to override.

To reproduce, build **53afbb719** in an isolated worktree, compile this driver with the repository's `target/classes` and
`target/classpath.txt`, then run `ham.citybuildersim.FloorTrace <scratch-output-directory>` with the same classpath and driver
classes first. Follow the current machine-admission and memory rules before each JVM. The original diagnostic used javac
PID 28208 and java PID 25956, with both memory readings below 57%; neither remains running. Only scratch artifacts were written.
