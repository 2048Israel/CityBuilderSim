# The first persistent-inflation variant (two-point threshold)

This trace observes the compiled **5a1b23ebb** manager and the unchanged common floor fixture. Its source was unchanged at
957a5caa9. It uses the actual private `nextNeutralInflationRun` projection, not an independently substituted formula. All
1,200 rows in each bank match the compiled fixture's core/dial/estimate/stop to the bit, and every projected count matches
the next stored count. The baseline CSVs are saved **53afbb719** observations, not a reloaded CURRENT manager after compilation.

The exception reaches the first m72 veto and allows UP through m83. At m84 the annual error is still 1.996997 percentage
points, but it falls below the two-point threshold and resets the mature count to zero. Labour still opposes; the gate holds.
All 56 remaining opposing-labour vetoes are before m600. At the shock both signals already allow DOWN; the large-negative
count reaches twelve only at m621, after the raw stop starts m614. Both banks still have 546 floor months and fail recovery.
No production or fixture change was made by the delegate, and no threshold search was run.

The succeeding **7e72c9eb2** variant uses a strict one-point threshold for the same year, to keep that material deviation
covered while the reviewer's exact one-point error remains at the edge. Its full 85-assertion check is retained separately
as [one-point-NeutralRateCheck.txt](../one-point-NeutralRateCheck.txt): all new gate/save assertions pass, but the same two
original floor assertions fail, with 545 versus 545 floor months. This file is evidence of failure, not a green validation.

Driver/classpath/output arguments and input hashes are described in the source and the original retained diagnostic logs.
Use the named source commits, isolated classes/scratch outputs and the current admission/memory rules to reproduce. Rates
are fractions and months are 0..1199; details and critical observations are in the adjacent text/JSONL and CSV files.
