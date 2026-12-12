# PTW1 — When to order another sea terminal

## What the test player bought

The WRS1 investigation counted six repeat Bulk Terminal orders in its pre-WRS1 city, at months 1,517, 1,641, 1,792, 2,100, 2,144 and 2,145. With 2–16 Bulk Terminals already standing, uncovered dry bulk ranged from 4.1% to 56.5% of a terminal's monthly capacity. The default dues require 60%. The cargo grew into these terminals within a year. [WRS1 order trace](WRS1-notes.md#4-checks)

Before changing the selector, the trace slice ran the 2,400-month LongPlaytest on PTW1's unmodified starting model, `0c8d51dbd`. A scratch copy recorded the completed count immediately before each order in `portsWhenNeeded` and printed it if the build succeeded. Ten direct orders bought 15 units. Three were orders for a Bulk Terminal. At the default dues its break-even was 2,500,000 tonnes per month, and the smaller Bulk Berth's was 125,000.

| Month | Bulk Terminals standing | Uncovered tonnes per month | Bulk Terminals those tonnes paid for | Ordered |
| ---: | ---: | ---: | ---: | ---: |
| 1,754 | 8 | 167,056.66 | 0 | 1 |
| 1,798 | 8 | 5,867,249.47 | 1 | 1 |
| 2,000 | 18 | 1,438,724.65 | 0 | 1 |

The WRS1 numbers above come from its published notes. Its earlier scratch logs were unavailable. The fresh trace and its temporary print are in `target/ptw1/before/orders.tsv` and `instrumented.diff` in that directory.

## The decision

★ Apply SL1's whole-trade test to the first terminal **of that template**. A city with only Bulk Berths can still graduate to its first Bulk Terminal as dry-bulk trade grows. Once a Bulk Terminal stands, another must earn its own dues on the tonnes left over after completed and on-site capacity. If those tonnes pay for smaller berths, the city can order those.

There is a real distinction between demand for the whole port and demand for an extension. Jawaharlal Nehru Port's master plan assessed its proposed liquid-berth extension against existing berth occupancy above 80%, vessel waits of five to six days and the extra throughput each option could handle. Civic Ledger measures the available cargo directly each month and uses its existing dues to price the added capacity. [Jawaharlal Nehru Port master plan, §7.3.1](https://sagarmala.gov.in/sites/default/files/4.Final_Master_Plan_JNPT.pdf)

The selector reads the city's known port templates in catalogue order. It first finds the largest one that can live on uncovered cargo. Only a larger template with no finished units can qualify on whole trade. This keeps the dues dial, skipped templates and ties on the same terms as SL1. The card, auto-builder and test player all use the same choice and order count. The decision reads existing building stacks and cargo figures. It adds no save fields or conversion.

## Checks and slice review

- The trace slice instrumented only successful direct orders in a scratch checkout. Its baseline LongPlaytest passed.
- PortCheck now reuses the coastal town after its save round trip. It installs completed dry-bulk stacks and reads both the advice card and the test player's choice. Review kept the first upgrade, the no-order case, the step just below break-even, the exact threshold and two paying repeats. It removed the two historical sizes from the permanent fixture and its stopwatch. The measured tonnages above remain in the trace.
- Before the fix the initial regression had six failing assertions. Both the advice card and test player picked one Bulk Terminal at the two underpaying trace volumes and one representable trade step below break-even. The smaller orders paid for were 1, 7 and 12 Bulk Berths respectively. The first upsizing and exact/above-threshold controls passed. The initial fixture took 0.324 seconds and added no simulated months. Red output is in `target/ptw1/red-portcheck/lines.txt`.
- The production slice changed both planner entry points to pass their building manager and tightened the independent AutoBuildCheck payback rule to require zero completed units for the SL1 exception. Review checked catalogue order, research availability, excluded terminals and the standing-versus-on-site distinction. It also corrected the selection rule described beside BuildingManager's port templates.
- After the fix, `./batch-check.sh PortCheck AutoBuildCheck` exited 0. Both the card and the test player ordered nothing below the smaller berth's threshold, 12 Bulk Berths just below the full terminal's threshold, one Bulk Terminal at it, and two when the cargo paid for two. The auto-builder's played city exercised no sea-terminal order. PortCheck caused the decisions directly. Full output is in `target/ptw1/green/`.
- The clean model at `3c4a76608` (including FRZ2 and FG1 through main `dceca0dc5`) passed LongPlaytest, ResearchCheck, BuildAdviceCheck and BuildCardCheck. The normal builder check ran on the laptop while the box held SAVE1. Both ResearchCheck's calendar cases passed. The final `--fast` passed with 0 firm Stale findings. Logs are in `target/ptw1/final-check/` and `target/ptw1/fast-final.log`.

## The changed city

| LongPlaytest measure | Before at `0c8d51dbd` | After at `3c4a76608` |
| --- | ---: | ---: |
| Bulk Berths ordered directly by the test player (units) | 1 | 49 |
| Bulk Terminals ordered directly by the test player (units) | 3 | 3 |
| General Cargo Terminals ordered directly by the test player (units) | 11 | 10 |
| Bulk Berths standing at the end | 11 | 319 |
| Bulk Terminals standing at the end | 23 | 7 |
| Sea share of boundary tonnes over the run | 96.99% | 94.58% |
| Population at month 2,405 | 6,289,853 | 3,805,288 |

The first direct order came in month 1,094 on both paths. The clean post-fix report counts units by template over the whole run. The standing totals include the city's other builder as well. The 39.5% difference in the final population is one city's result. The moved trace calls for the 80-run ensemble on the box after review.

## For the manual

Once a terminal of a given name stands, the build advice and auto-builder order another only when the sea cargo left without a berth can pay for it at the current dues. Smaller Bulk Berths can still meet a smaller shortfall. The city can order its first Bulk Terminal when total dry-bulk trade pays for it and there is enough unserved cargo to justify a berth.
