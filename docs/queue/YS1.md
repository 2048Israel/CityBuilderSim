# YS1 - the cost check stops an unchanged batch at random

LN1 (0.9.314) changed no model, but the gate measured its month at 29.04
yardsticks, +14.3% against 0.9.313's 25.41, and stopped. Measured again on the
same tree an hour later, it read 26.42 (+4.0%) and passed. The month's ms fell
both times (162.7 and 161.7 against 180.5); the yardstick itself read 5.60 ms
against 7.10. The box's yardstick spread, about 10% run to run, is twice the
5% margin, so `tools/cost.sh` stops batches at random.

Two gaps, both in `tools/cost.sh`:

- **The spread.** Measure the yardstick's run-to-run spread on the box on one
  tree (at least five LongPlaytest runs, or the yardstick alone if it can be
  timed apart), then either steady the yardstick (more repeats, a median, the
  same core) or set the margin from the measured spread, with the figures in
  the notes. The margin stays a dial with its sentence.
- **No way to say "rise 0".** `## cost` counts only when both `rise:` and
  `content:` are above 0, so a batch that leaves the month untouched cannot
  explain a noisy reading. Allow an explicit untouched-model statement that
  the tool verifies (for example, no file under the model's packages changed
  against main) rather than a number.

Checks: `ship-selftest.sh` gains the cases (a noisy reading on an unchanged
model passes; a real rise on a changed model still stops). Untagged unless a
class changes. No 80.
