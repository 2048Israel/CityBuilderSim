<!-- readiness: provisional -->
## changelog
### SCT1-C — the month's cost judged at matched load — 2026-12-12, ready, see docs/queue/SCT1-C-notes.md
The cost check stopped batches for the box's load, not their code: the second yardstick still climbs with the
load, and CAP1 (one boolean a month) read +6.0% at a yardstick of 7.34 ms against main's 6.45, stopped twice;
TOUR1 (text) took three gates. Jerus, 12-12: "Do recommended for monthcheck", judge at matched load.
`tools/cost.sh` now scales main's yardsticks by (the run's yardstick ms / main's) ^ 0.32, each ms a row's
month ms / yardsticks, and judges the 5% margin on that, both ways: a lighter load than main's is judged more
strictly. The exponent is least squares on logs over fourteen readings of one unchanged month on the box, 5.6
to 7.1 ms (YS1's eleven alone gave 0.19, short of today's heavier gates by 2 to 4%). The line prints the raw
comparison and the matched one; the ledger, its rows and the margin are unchanged. At matched load none of
today's four stops would have stopped (CAP1 +1.7% and +1.1%, TOUR1 +3.4% and +0.5%). Seven new cost-selftest
cases (a load-only rise passes, a real 6% rise stops at the same, a heavier and a lighter load), 51 of 51;
ship-selftest 264 of 264 on the box; contract 1's sentence says it. Tools only, untagged.
