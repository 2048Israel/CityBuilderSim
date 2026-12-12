# PromisesFlowCheck.java - 512 lines · 19 methods · 12 constants · harnesses

`ham/citybuildersim/PromisesFlowCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The six promises' money as a flow (UX23, docs/queue/UX23.md 5, 15 and The guard): PromisesFlow's bands held to the
> getters the Promises pages print, on the playtest's young town month by month and on its city of millions, with the
> premiums and the subsidies caused rather than left to chance.
> 
> WHY (UX23, 2026-12-04). The Promises page gets a second view, its money as one flow from where it comes from (the treasury,
> care's fees, tuition, the premiums) to whom it reaches (seniors, the out of work, the hungry, the sick, the students, the
> sectors), and no page has ever added the six together. A flow whose bands were worked out in the screen is a flow nobody
> holds to the books (the river's bands were floored and summed by nobody, UX24), so PromisesFlow is pure and reads the
> getters, and this holds it to them.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. EVERY BAND IS THE GETTER IT READS, called here and not copied from the flow: the pension from getContributions() and
>      getPensionShortfall(), EI from getEiPremiums() and PolicyPreview.promises(), the vouchers getFoodAssistance(), care from
>      getHealthPremiums(), getTreatmentFees(), getFuneralFees() and PolicyPreview.careTreasuryShare(), the schools from
>      Education.getFees(), getNetCost() and getStudentGrants(), the subsidies getTotalSubsidyPaid(); a source that raised more
>      than its promise cost pays the cost, and pastCost() is the rest; each promise is the getter its page prints.
> 
>   2. THE FLOW FOOTS, within a cent: each promise is the sum of its bands, each source the sum of its bands, the Sankey's ins
>      and outs are the same, and foot() and refused() are empty, laid out at the panel's size.
> 
>   3. THE HEAD IS THE SUM: total() is the six together, treasuryShare() and raised() make it, and the Sankey's bands make it.
> 
>   4. A ZERO IS NAMED, NOT DRAWN: a source or promise at $0 is in zeros() and has no node in the Sankey, and one above $0 has a
>      node and is not in zeros(); caused, the premiums at 0.00% (the default) and set above 0 (below the costs, and at their
>      maximum, past them), the subsidies with none protected and with a sector paid.
> 
>   5. HOW OFTEN each band was above $0, printed for each city: a band no month ever drew is a band this proved nothing on.
> 
> Run beside SankeyCheck, which holds the drawer: this holds the figures it is handed.

**Uses:** [PromisesFlow](PromisesFlow.md) (64), [Game](Game.md) (7), [TaxPolicy](TaxPolicy.md) (7), [Sankey](Sankey.md) (6), [PolicyPreview](PolicyPreview.md) (4), [BuildingManager](BuildingManager.md) (3), [LongPlaytest](LongPlaytest.md) (2), [GameFiles](GameFiles.md) (2), [Sectors](Sectors.md) (2), [SocialSecurity](SocialSecurity.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [MoneyPagesCheck](MoneyPagesCheck.md) (1), [PopulationManager](PopulationManager.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [PolicyPreviewCheck](PolicyPreviewCheck.md) (1), [EconomyManager](EconomyManager.md) (1), [Healthcare](Healthcare.md) (1), [Education](Education.md) (1)

## Sections

| line | section |
|---:|---|
| 284 | THE LAWS, on one month's flow |
| 441 | THE SECTIONS, what the laws found on each run of months |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `PromisesFlowCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 50 | `PromisesFlowCheck.CENT` | `Sankey.Unit.MONEY.tolerance` | Money is in thousands, so this is a cent. |
| 53 | `PromisesFlowCheck.MONTHS` | `24` | The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months on the dials it came with, half of them with a sector protected. |
| 56 | `PromisesFlowCheck.ON_MONTHS` | `6` | ...then the promises are set (promisesOn) and the town is played this many months more, with no premium. |
| 59 | `PromisesFlowCheck.REPLACEMENT` | `SocialSecurity.DEFAULT_PENSION_REPLACEMENT, BENEFIT =.5, FOOD =.5, GRANT =.15` | The pension's share of the wage, the share of the wage lost that EI replaces, the share of a basket the vouchers pay and the grant's share of the unskilled wage, as a player might set them. |
| 62 | `PromisesFlowCheck.SCHOOLS` | `3` | The elementary schools put on the map when the promises are set. |
| 65 | `PromisesFlowCheck.PREMIUM_MONTHS` | `6, MAX_MONTHS = 3` | The town is then played this many months with every premium at half a percent and a sector protected, and this many with every premium at its maximum. |
| 68 | `PromisesFlowCheck.BIG_MONTHS` | `3, BIG_PREMIUM_MONTHS = 3` | The city of millions (MoneyPagesCheck's) is played this many months on the promises set and no premium, and this many with the premiums and a subsidy on. |
| 71 | `PromisesFlowCheck.LOSS` | `5` | The loss a protected sector is stated to have made in a fixture month, in thousands: the subsidy it is paid. |
| 74 | `PromisesFlowCheck.DOORS` | `List.of(PromisesFlow.PENSIONS_DOOR, PromisesFlow.OUT_OF_WORK_DOOR, PromisesFl...` | Every door a line under the flow may open: the six Promises pages and the Finances screen. |
| 116 | `PromisesFlowCheck.TALLIES` | `new ArrayList<>()` |  |
| 446 | `PromisesFlowCheck.YOUNG` | `0, ON = 1, MILD = 2, MAX = 3, BIG = 4, BIG_MILD = 5` | The tallies, by the order the run makes them in. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `static int fails` |  |
| 46 | `static PrintStream out` |  |
| 101 | `final String name` |  |
| 102 | `int months, premiumsZero, premiumsLive, sectorsZero, sectorsLive, sectorsNone, sectorsIdle, sectorsPlayer, ...` |  |
| 103 | `final Map<String, Integer> active` |  |
| 104 | `final List<String> bands` |  |
| 119 | `static List<String> takenOff` | What unprotect() took off after the month just played: the playtest's own protection, read by the subsidies' law (WRS1). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 43 | 470 | **type** `public class PromisesFlowCheck` | The six promises' money as a flow (UX23, docs/queue/UX23.md 5, 15 and The guard): PromisesFlow's bands held to the getters the Promises pages print, on the playtest's young town month by month and on its city of milli... |
| 77 | 3 | `static void check(String label, boolean ok)` |  |
| 81 | 5 | `static void check(String label, boolean ok, Object detail)` |  |
| 87 | 11 | `public static void main(String[] args) throws Exception` |  |
| 100 | 15 | **type** `static final class Tally` | What the laws found on one run of months, law by law. |
| 107 | 3 | `Tally(String name)` _(in PromisesFlowCheck.Tally)_ |  |
| 111 | 3 | `void note(List<String> list, String what)` _(in PromisesFlowCheck.Tally)_ |  |
| 122 | 4 | `static void unprotect(Game g)` | Takes every standing subsidy off: what a player does on the Subsidies page. |
| 127 | 10 | `static void play(Game g)` |  |
| 138 | 70 | `static void run() throws Exception` |  |
| 214 | 16 | `static boolean layOff(Game g)` | PolicyPreviewCheck.layOff's (FS17): retires half of the largest employer, and of the next largest after it, until the posts retired are more than twice the city's vacancies, and plays a month with probePlay (layOff's ... |
| 236 | 17 | `static boolean promisesOn(Game g)` | The promises the playtest's town leaves off, set the way a player would: the pension at its default share of the wage, EI and the vouchers at half, a grant, three elementary schools on the map, and a layoff (layOff) s... |
| 259 | 24 | `static void withPremiums(Game g, double rate, Tally t, int months)` | Plays months with every premium at this rate (NaN: at its maximum) and the retail sector protected and stated to have lost LOSS (Game.subsidiseForTest: the real payment, its loss stated), the treasury given the room f... |

### THE LAWS, on one month's flow (lines 284-440)

| line | len | member | says |
|---:|---:|---|---|
| 289 | 13 | `static void band(Tally t, PromisesFlow pf, String at, String from, String to, String reads, double expected)` | One band's figure against the getter it reads, and counted in the months it was above $0. |
| 303 | 128 | `static void law(Game g, Tally t)` |  |
| 433 | 7 | `static int zeroLaw(Tally t, String at, Sankey s, List<String> named, String key, double amount)` | A source or promise at $0 is in the zeros and has no node; one above has a node, a band, and is not in the zeros. |

### THE SECTIONS, what the laws found on each run of months (lines 441-512)

| line | len | member | says |
|---:|---:|---|---|
| 448 | 11 | `static void section1()` |  |
| 460 | 7 | `static void section2()` |  |
| 468 | 6 | `static void section3()` |  |
| 475 | 21 | `static void section4()` |  |
| 497 | 15 | `static void section5()` |  |

