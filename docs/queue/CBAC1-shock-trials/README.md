# Shared price-shock trials, 2026-12-05

Neither candidate is adopted. Production DebtManager remains33b0d90db's
gate; its exact disagreement HOLD and all original economic experiments
remain intact. The new section8 in NeutralRateCheck is red on that gate:
a shared twelve-month shock leaves0.1 percentage points of neutral error,
even after120 quiet months. Both signs are exercised.

The two patches are diagnostic alternatives against that exact DebtManager,
not changes to apply together (apply with git apply --unidiff-zero). Their control-source hashes match the retained
model. No threshold search or fixture/tolerance change was made.

| trial | shock residual after120 quiet months | unchanged original convergence | unchanged original floor |
|---|---|---|---|
| control33b0d90db | +/-0.100000 points, FAIL | PASS |131 vs146 months, PASS |
| all-quiet prior relaxation1/120 | +/-0.036634 points, PASS |core2.266891%, FAIL |0 vs13 actual-floor months, premise FAIL |
| one-step real-rate lean for12 months |0, PASS |core2.652669%, estimate4.145253%, FAIL |0 vs0 months, premise/duration FAIL |

The original core tolerance is0.1 points around2%; the original true nominal
neutral is4.4%, with the same0.1-point tolerance. Neither changes.
Both candidates preserve the reviewer's exact6.25%/6%/3% disagreement HOLD.
The separate stock finding changes under each candidate and is reported;
none of its red assertions was rewritten.
The first quiet-trial report used the initial stricter shock fixture; the
generalized current shock allows a gate to avoid making an error at all.
The response control validates that current fixture's two terminal-bound reds.

For the response trial, learning stops at m264 when the observed real-rate
margin falls to0.2482415 points, below the0.25-point qualification. The estimate
then freezes for936 months. Under the unrounded Standard steady rule,
real-rate margin=(phi-1)*(inflation-target); that qualification excludes
inflation misses at or below half a point. The actual grid further interrupts
the required twelve-month runs. This explains this candidate's failure;
it is not a proof that every possible identification design is impossible.

The committed diagnostic drivers invoke the actual compiled fixture methods
in separate class loaders. ResponseTrace also traces each monthly decision
and verifies all19,200 core/dial/estimate/stop rows against the fixture to the
bit. Reports, response analysis and exact model hashes are beside this file.
Complete classes, command argument files, guarded runners and CSVs remain in
the helper worktree at:

    ../cl-CBAC1-fixture/target/quiet-decay-candidate/
    ../cl-CBAC1-fixture/target/policy-response-candidate/

For reproduction, use separate control-classes and candidate-classes in a
scratch directory. Compile the retained DebtManager and current
NeutralRateCheck into the control; apply exactly one patch to a scratch copy
and compile only that DebtManager into the candidate. Compile the corresponding
driver, and give it the scratch directory and the parent worktree as its two
arguments. It loads candidate classes first, then control classes, then the
parent's compiled classes/dependencies. No city or save is opened.
Guard each JVM as the batch instructions require; the retained runners record
PIDs and both memory measures. All trial JVMs ended.
