# LQ3 — The fortune's other spending, a study

Builder: Codex (GPT-6.1-Sol), `batch/LQ3`. Initial measured main:
`415946a50`, 0.9.303, 2026-12-08. Work in progress; no model change.

Read the contract, CLAUDE, LQ1's measurement/brief and LQ2's corrections.
The source comparison was delegated to `LQ3-source`, read-only, no JVMs.
It reports the wealth/meal/luxury formulas and national accounts unchanged
since 0.9.266, with material surrounding housing, family, industry and
health changes. The old 39–46% consumption and 1.9 times food-services
figures therefore require a new measurement, not reuse as current facts.

Initial `./batch-check.sh --fast` passes 0: compile 79 seconds,
maps unchanged, Stale 0 firm / 257 soft. Log:
`target/LQ3-fast-initial.txt`. All JVM starts are on the laptop, serial,
with the data paths set, memory read immediately before launch and owned
PIDs recorded in `target/LQ3-processes.txt`. Observations add no transfer,
change no assertion and keep the original player's audited months. The
private harness copy confines its scratch round trips to slot 10.

★ Measure the positive-cell spending base separately from wider net
worth. `totalNetWorth()` is savings less revolving debt, despite its name;
LQ2's old probe was also a partial spending base, not aggregate net worth.
The new observation hook records the wealth term in `Household.plan`
before that month's settlement and records the household weights then.

★ Prototype replacement as explicit counterparty books outside the game,
with switches for local services, meals, travel and no replacement. Do
not describe a fixed-path accounting experiment as a played equilibrium
or its preserved first-round household debit as a long-run wealth bound.
The eventual implementation must prove both on its own played cities.

## For the manual

This batch changes no game behavior or screen. The study will describe
what later drain/share batches would change; the manual is not LQ3's.

## Measurement refinement

The first observation-only seed-0 pilot was stopped at m1274, by its
owned PID 10880 only, to add transaction-time paid attribution, the
native meal-quote counterfactual and booked public-service components.
Its retained file is `target/LQ3-seed0.csv`; it is not described as a
completed check. The complete seed-0 measurement is PID 27596, after
guarded javac PID 18740; starts were 33.52% and 33.47% committed.
At m1230 all 1229 overlapping months and every original output column
are byte-identical to the earlier observation-only pilot. The quote
restores savings and mealWant exactly in finally; it changes no game
state or native law. Each final row also retains both native money
audit residuals and relative errors for the report to check against
the model's CENT and the unchanged 1e-7 relative law.

★ The literature's MPC is a response to a change in wealth, not a fixed
share of the consumption level caused by wealth. The .4 split is a
scenario, not an empirical allocation estimate. The study separately
shows the existing additional .5 meal term; it never cuts the combined
1.5 term by forgetting that channel.

★ A gross public-service reclassification is reported only as a
sensitivity. BEA excludes direct government-owned-facility provision;
moving every public health/school/transit bill to C would not make a
valid BEA PCE measure. The private prototype names both C and G changes
at unchanged GDP, and never adds household fees to gross cost twice.
