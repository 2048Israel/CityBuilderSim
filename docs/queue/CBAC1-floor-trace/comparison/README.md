# What changed between 180e6e1dc and the pre-override gate

These diagnostics were captured before the persistent-inflation variant. **CURRENT here means 53afbb719**, not the later
5a1b23ebb gate. The old manager and old fixture were compiled verbatim from **180e6e1dc**, with matching Git blobs. Separate
classloaders select the real old/current managers; neither has added methods or a shim. No Game or save starts. Drivers and
all monthly CSVs are retained under the two observation folders. See their comparison/critical-row/summary files for details.

`floor-compare` distinguishes the **original** fixture (no labour reads or unemployment stock) from the later **common**
fixture (the fixed .05 response / 1:24 unemployment return, same core/shock). The original old fixture recovers (83 floor
months versus 97 for its counterfactual), but the common fixture with that very same old manager does not (547 floor months).
On common inputs the old/current gate first differs at m72; restoring the old gate therefore does not restore recovery.

`floor-isolation` asks whether the original old recovery requires updates forbidden by the current gate. It does **not**:
the actual CURRENT manager on original inputs recovers with 131 floor months, versus 146 for its floor-learning counterfactual.
Selectively holding the old manager's proposed moves when the actual current gate forbids them reproduces that path exactly
in every one of 1,200 months, for both banks. It dynamically holds 188 OWN / 179 counterfactual events, not a fixed-month mask.
All original-control rows also match the compiled original fixture to the bit. In-band learning changes phase and duration,
but is not necessary for recovery. The ORIGINAL-input CURRENT cases are labelled diagnostics, not edits to the real fixture.

First common-input divergence m72: annual/core 4.504918%, labour gap -0.222147 points; old's .5-point band learns UP while
current's .2-point band holds. First dial difference m83, core m84. Original versus common OLD first differs m78, where the
original's unread/zero gap learns UP while the common stock produces -0.508155 points and the old manager relaxes toward its
prior. The original-input CURRENT versus old difference starts m120 at a tiny 0.007734-point miss with both evidence legs
neutral; that hold still permits recovery. The original-input CURRENT zero-dial minimum is -2.387957%, above -2.4%; the common
stock's -2.474076% is below. This comparison establishes the stock's causal effect without claiming all recovery paths require
forbidden learning. Main 102e9d5de has no NeutralRateCheck, so there is no invented main experiment.

To reproduce, build the CURRENT classes at **53afbb719**, compile `DebtManager.java` and `NeutralRateCheck.java` verbatim at
**180e6e1dc** into a separate old classes directory against that classpath, then compile/run the retained drivers. Their main
arguments select the output folder and old/current class locations. Do not substitute the later persistent gate for CURRENT.
Use isolated scratch outputs and obey current admission/memory rules before each JVM. Rates in CSVs are fractions; all months
are 0 through 1199. `logs/java-out.txt` final_core is the post-loop m1200 state; tail statistics use readings 1080 through 1199.
