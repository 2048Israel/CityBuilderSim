# PromisesFlow.java - 339 lines · 18 methods · 5 constants · model

`ham/citybuildersim/PromisesFlow.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The six promises' last month as a flow (UX23, docs/queue/UX23.md 5 and 15; study UX19 mockup 19): where the money for each came
> from (the treasury, care's fees, tuition, the premiums) and whom it reached (seniors, the out of work, the hungry, the sick,
> the students, the sectors), every band a figure the Promises pages already print.
> 
> <p>WHY. Six pages each carried one promise's cost and nothing added them: no page said what the promises cost together, how
> much of it the treasury paid and how much was raised for them, and a premium at 0.00% was a dial on another page with no
> word of what it was not raising (the young town, month 115: $40.4k paid out, $39.7k of it the treasury's). Drawn as one
> flow it is the head the six sum to, and this class is that picture's figures, pure, held by PromisesFlowCheck rather than
> worked out in the screen: every band is the getter its page prints (see {@link #of}), every promise the sum of its bands,
> every source the sum of its bands, and a node at $0 is named in {@link #zeros()} and has no node in the Sankey (UX24's
> drawer draws nothing for $0).
> 
> <p>WHICH MONTH. The books the last month closed on: the getters read here are the ones the clock sets when it settles the
> month, so before the first month has run every figure is $0 and the flow is empty.
> 
> <p>NO FIGURE IS MADE HERE but where a figure has to be kept within what it pays for, and that is said at the line. A source
> that raised more than the promise cost (a premium past the pensions, fees past the schools) pays the promise's cost and the
> rest is {@link #pastCost()}: the treasury's revenue, not a promise's money, which is outside the flow as the tuition the
> city waives is ({@link #tuitionWaived()}).
> 
> <p>Pure: it reads the city and changes nothing.

**Uses:** [Sankey](Sankey.md) (18), [PolicyPreview](PolicyPreview.md) (5), [Formats](Formats.md) (4), [EducationType](EducationType.md) (3), [TaxPolicy](TaxPolicy.md) (2), [Game](Game.md) (1), [EconomyManager](EconomyManager.md) (1), [Healthcare](Healthcare.md) (1), [Education](Education.md) (1), [FamilyModel](FamilyModel.md) (1)

**Used by (3):** [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyScreen](PolicyScreen.md), [PromisesFlowCheck](PromisesFlowCheck.md)

## Sections

| line | section |
|---:|---|
| 285 | · what it says |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `PromisesFlow.TREASURY` | `"treasury", FEES = "fees", TUITION = "tuition", PREMIUMS = "premiums"` | The sources' keys, as the Sankey names them. |
| 35 | `PromisesFlow.SENIORS` | `"seniors", OUT_OF_WORK = "outOfWork", HUNGRY = "hungry", SICK = "sick", STUDE...` | The promises' keys, as the Sankey names them. |
| 39 | `PromisesFlow.PENSIONS_DOOR` | `"Pensions", OUT_OF_WORK_DOOR = "Out of work", FOOD_DOOR = "Food", HEALTH_DOOR...` | The Policy page that sets each promise (Policy's Promises pages, PolicyScreen.POLICY_PROMISE_PAGES), the door a tap on its node opens. |
| 43 | `PromisesFlow.TREASURY_DOOR` | `"Finances"` | The door of the treasury: the Finances screen that holds general revenue. |
| 46 | `PromisesFlow.HEADS` | `List.of("WHERE IT COMES FROM", "WHOM IT REACHES")` | The heads over the Sankey's two columns. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `private final List<Source> sources` |  |
| 97 | `private final List<Promise> promises` |  |
| 98 | `private final List<Band> bands` |  |
| 99 | `private final List<Zero> zeros` |  |
| 100 | `private final double pastCost, waived` |  |
| 101 | `private final Sankey sankey` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 29 | 311 | **type** `public final class PromisesFlow` | The six promises' last month as a flow (UX23, docs/queue/UX23.md 5 and 15; study UX19 mockup 19): where the money for each came from (the treasury, care's fees, tuition, the premiums) and whom it reached (seniors, the... |
| 59 | 1 | **type** `public record Source(String key, String label, double amount, String words, String door, String tone, Sanke...` | A place the money came from. |
| 72 | 1 | **type** `public record Promise(String key, String label, double amount, String whom, String door, String tone, Sanke...` | A promise, by whom. |
| 83 | 1 | **type** `public record Band(String from, String to, double amount, String reads)` | A band: one source's money to one promise. |
| 94 | 1 | **type** `public record Zero(String key, String label, String words, String door, int column)` | A source or a promise at $0: named, never drawn. |
| 103 | 10 | `private PromisesFlow(List<Source> sources, List<Promise> promises, List<Band> bands, List<Zero> zeros, double pastCost, double ...` |  |
| 133 | 93 | `public static PromisesFlow of(Game g)` | Last month's books of the six promises. |
| 228 | 35 | `private static List<Zero> zeros(List<Source> from, List<Promise> six, TaxPolicy policy, int protectedSectors, String rates, dou...` | The sources and promises at $0, each named with why and the page that sets it. |
| 265 | 7 | `private static Sankey build(List<Source> sources, List<Promise> promises, List<Band> bands, double moneyUnit)` | The Sankey: a node for each source and promise above $0, a band for each band above $0, in the largest-first order. |
| 274 | 5 | `private static double from(List<Band> bands, String source)` | What the bands out of this source come to. |
| 281 | 3 | `private static double nz(double v)` | A figure the books may leave as nothing or as not a number: nothing then, never a negative. |

### what it says (lines 285-339)

| line | len | member | says |
|---:|---:|---|---|
| 288 | 1 | `public List<Source> sources()` | The places the money came from, treasury first: all four, those at $0 too (they are in {@link #zeros()}, and have no node). |
| 291 | 1 | `public List<Promise> promises()` | The six promises, largest first: all six, those at $0 too. |
| 294 | 1 | `public List<Band> bands()` | Every band, in thousands, last month's: a band at $0 is here and is not drawn. |
| 297 | 1 | `public List<Zero> zeros()` | The sources and promises at $0: named under the flow, each a door to what sets it, and no node of theirs in {@link #sankey()}. |
| 300 | 5 | `public double total()` | The head: what the six promises cost together, last month, in thousands. |
| 307 | 4 | `public double treasuryShare()` | What the treasury paid of it, in thousands: general revenue's bands. |
| 313 | 5 | `public double raised()` | What was raised for the promises, in thousands: the fees, the tuition and the premiums, whatever the treasury did not pay. |
| 320 | 1 | `public double pastCost()` | What the fees, tuition and premiums raised past what their promise cost, in thousands: the treasury's revenue, outside the flow. |
| 323 | 1 | `public double tuitionWaived()` | The tuition the city waived, in thousands: forgone, not paid out, and so outside the flow (the Schools page's note, Education.getSubsidy()). |
| 326 | 4 | `public Source source(String key)` | The source of this key, or null. |
| 332 | 4 | `public Promise promise(String key)` | The promise of this key, or null. |
| 338 | 1 | `public Sankey sankey()` | The flow as UX24's Sankey, in money: a node for each source and promise above $0 and a band for each band above $0. |

