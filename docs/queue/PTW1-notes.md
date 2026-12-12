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

The first direct order came in month 1,094 on both paths. The clean post-fix report counts units by template over the whole run. The standing totals include the city's other builder as well. The 39.5% difference in the final population is one city's result.

## Why the LongPlaytest city got smaller

Dry-bulk capacity fell 2.55%, from 1,177.5 to 1,147.5 million tonnes a year. The catalogue construction points in those standing dry-bulk works fell 50.1%, from 48.63M to 24.27M. Twenty smaller berths carry as much as a Bulk Terminal and take 600,000 base construction points between them. The full terminal takes 2.1M. Changing which size gets built changes the work ordered and the materials it uses. The smaller berths actually carry more operating posts for the same capacity. The figures for the finished stock describe the construction mix and do not measure a month's construction spending.

Both cities carried dry bulk by sea in 1,358 billed months and general cargo in 1,621. Neither carried liquid or container cargo by sea. Peak uncovered dry bulk after on-site works rose from 7.54M to 8.76M tonnes, and the combined sea share fell 2.41 percentage points. Overflow can use rail or road at a higher cost. These readings allow a shortage at particular times. They show no newly unserved cargo kind, and the standing dry-bulk capacity difference was small relative to the population gap.

At month 1,516 the revised city still led in people (616,991 versus 601,206) and jobs (307,340 versus 290,294). At 1,757 it had 503,565 jobs against 642,041. It finished with 1.50M jobs against 2.52M. The model uses jobs and housing to set migration's population target (`Migration.monthlyNet`). A changed construction programme and the later citywide jobs gap are a plausible route to the smaller population. The paths had already diverged before either repeat in the pre-fix order trace. The annual capacity and cumulative sea totals do not establish that a particular order or port shortage caused the final difference.

## The 80 on the gate box

The box played commit `a12e02f09` on main `dceca0dc5`. All 80 cities finished. The reference is the WRS1 ensemble for 0.9.320 (`fb9875e8c`). All ten money-audit and findings criteria passed, with zero failed audit months and zero cities with findings across the five policies. The score stayed at 23/25 and no verdict changed. REV-PTW1 returned SHIP with no P1.

| Policy | Final population median, 0.9.320 | Final population median, PTW1 |
| --- | ---: | ---: |
| AUTO2 | 6,420,677 | 6,397,245 |
| ZERO_SLACK | 3,764,492 | 3,554,898 |
| ZERO_HOT | 4,784 | 4,784 |
| SHOCK | 59,608 | 59,608 |
| HIGH | 27,553 | 27,553 |

AUTO2's population median moved by −0.36%. At month 1,200 it was 284.2k → 284.1k. At month 1,800 it was 2.30M → 2.45M and at month 2,040 it was 3.54M → 3.41M. By month 2,400 the 16-city range was 4.88M–10.28M before and 4.63M–10.14M after. All 16 seeds reached 40,000 people, with a median of month 758 on each tree. ZERO_SLACK's median fell 5.57%. The three shorter policy runs kept their previous medians.

| AUTO2 median at month 2,400 | 0.9.320 | PTW1 |
| --- | ---: | ---: |
| Treasury debt, nominal local dollars | $145.13B | $128.84B |
| Debt as share of trailing annual GDP | 15.07% | 15.03% |
| Trailing annual GDP, nominal local dollars | $1.007T | $717.92B |
| Trailing annual GDP at founding prices | $7.781B | $7.251B |
| Annual GDP at founding prices per resident | $1,097 | $1,122 |
| Unemployment | 12.23% | 12.10% |

These are medians of each seed's measurement. GDP covers the last twelve months, with each month's real GDP calculated at its own CPI. The CSVs hold money in thousands of local dollars. The comparison above converts them to dollars. The previous run's raw AUTO2 CSVs came from the gate box's WRS1b snapshot.

The 39.5% population shortfall in the one LongPlaytest city did not recur across the default-policy cities. The change buys a similar amount of dry-bulk capacity with much less construction in that city's eventual port mix. The jobs and migration response can amplify a change of that size along one city's path. The 80 do not record tonnes or berth occupancy by cargo kind, so they establish the spread of population outcomes, while the earlier order trace identifies how the build decisions changed.

The scored run is in `target/ensemble/PTW1/`. The checked-in baseline is `docs/ensemble/PTW1.md` on the batch branch. The checkpoint calculations and their seed inputs are in `target/ptw1/ensemble-auto2-checkpoints.tsv` and `ensemble-auto2-checkpoint-seeds.tsv` there.

## Full dry run and the two new failures

The box ran the full merge of branch `b1a00085b` and main `dceca0dc5` in `/home/jerus/cbs/runs/cbs-gate-PTW1-cb13mw6t`. The laptop copy is under `C:/Users/Jerus/AppData/Local/Temp/cbs-kept-PTW1/` in the folder of the same name. Two unnamed assertions accounted for six lines once the gate counted the harness exits and failure tallies.

**KeptCheck, Services.** In months 7,162–7,166 the panel's four rounded service figures held steady. Every one of the 16 comparisons matched the model's words and verdict dot. The same assertion failed in SCT1's and SAVE1's dry runs. PTW1 uses the same exact assertion text and SCT1 owner as SAVE1. The two Lending scroll lines already matched KAN1.

**CopperRefiningCheck, seed 1.** The child finished and printed its copper works. Its parent retained the finding about an outer industrial ring at month 2,400. The child's temporary log had been cleaned up. A scratch replay on the box reproduced the same works counts and ring, with prints of the monthly copper flows and the drawn boxes. This was the only finding. It passed 2,404 monthly money audits (largest relative discrepancy 4.90 × 10⁻¹⁴) and all HA1 fixtures. The diagnostic run on the laptop followed a different city. The figures here are from the matching box run in `target/ptw1/rod-seed1-box.log`.

Of 21,900 industrial boxes, 8,509 (38.9%) lay beyond 117.44 km, the homes' 90th-percentile distance. The outer-ring threshold is one third. Construction Depots accounted for 7,946 of the outlying boxes and Rod Mills for four. Terminals are drawn as transport. This is a real map finding exposed by the changed city. SCT1's control child exited cleanly. MVF1's RIM1 brief explicitly covers the all-box ring at month 2,400 on seed 1. The first ship-file entry included that child's elapsed time and scratch-log path. [MVF1 brief](MVF1.md)

**Why 13 Rod Mills stood.** The copper sector's works planner builds these mills. The last mill went on site in month 2,401 and opened in 2,402, in the final months the child plays after the ring reading. At close the 13 made 97,630 tonnes of rod per month on 104,000 tonnes of capacity. They sold 11,303 tonnes at home and exported 86,327. They used 98,152 tonnes of their own cathode with zero feed imports that month. The net rod quotation was 1.46% above the recorded flow cost per tonne. The 23 electrolytic and nine scrap refineries, together with the six wire works, give 271,124 tonnes/month under SCT1's native-feed and local-demand check. The mills require 104,208 at full output.

The city was selling the rod and earning a positive conversion spread. Integrated refiners also process their own cathode into continuous-cast rod for cable and wire customers. Main had already built and shed Rod Mills as this margin moved. This replay verified the PTW1 city's actual output, sales and costs. Its original order-time quote was not recorded. The 13-mill count and Rotterdam's zero cut-order months in 999 played already matched FS8's two existing rows. The fixtures that force a losing order to be cut still passed. [Aurubis annual report, copper products](https://www.aurubis.com/en/dam/jcr%3Af1e25f09-14b6-4319-9b89-680dc8bbdea9/Aurubis_Annual%20Report_FY%202025_26.1e008856ce910fe2adbba75db9a3ab80.pdf#page=89) · [FB11 seed-1 trace](FB11-notes.md)

The saved suite rejudged locally with exit 3, known reds only, and zero unnamed lines. Changing only the child-log path in a scratch copy made the judge return exit 4 with the child failure unnamed. Only the two assertion rows were added. The judge accounted for the exit and tally lines itself. The saved cost inputs gave 14.42 yardsticks per month against main's load-matched 15.06 (−4.2%).

## Second dry run

The box ran the full suite again on branch `9cce97e6e` and main `dceca0dc5`. The reuse argument had only the first run's directory name, so the gate started a fresh run. It took 2,542 seconds. The box kept it at `/home/jerus/cbs/runs/cbs-gate-PTW1-oojwVYt7`, with a local copy at `C:/Users/Jerus/AppData/Local/Temp/cbs-gate-PTW1-oojwVYt7`.

The child again printed its final 13 Rod Mills and the month-2,400 ring. Both runs put 38.9% of 21,900 industrial boxes beyond the same 117.44 km boundary. Its elapsed time changed from 6.5 to 6.6 minutes and the temporary file had a new name. ★ At the orchestrator's direction the MVF1 entry now matches the CopperRefiningCheck assertion through “printed its copper works line”. The ship file points to the second run by its full box path.

With the same combined known-reds file that the gate builds, `batch-check.sh --judge` on a scratch copy of the second suite returned exit 3. It recognized all 16 red harnesses and left zero unnamed lines. The stable assertion identifies a child exit or a missing works line. The evidence for attributing these two exits to MVF1 comes from the retained output and the seed-1 replay.

## For the manual

Once a terminal of a given name stands, the build advice and auto-builder order another only when the sea cargo left without a berth can pay for it at the current dues. Smaller Bulk Berths can still meet a smaller shortfall. The city can order its first Bulk Terminal when total dry-bulk trade pays for it and there is enough unserved cargo to justify a berth.
