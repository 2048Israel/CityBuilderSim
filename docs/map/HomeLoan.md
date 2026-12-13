# HomeLoan.java - 733 lines · 61 methods · 22 constants · model

`ham/citybuildersim/HomeLoan.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The underwriting of a household mortgage, as pure arithmetic: what a cell's
> households need in savings and in income to buy one home at one price, and
> how a market's homes are shared among the households who can afford more
> than one of them (HO1, brief docs/queue/HO1-real-estate.md items 2-3).
> It touches no Game, no save and no other class but CellSpread.
> 
> WHY: the old design priced one home per capacity and let each offer's own
> cap count its buyers on its own, so two offers could each find "one
> qualified buyer" in the same wealthy tail and sell two homes to one
> household. The kernel instead cuts a cell into REGIONS (shares of the cell
> with the same set of affordable offers) and ALLOCATES every home out of the
> regions that can afford it, so a household is spent once.
> 
> THE RECORDED APPROXIMATION. A cell is one mean household: savings are
> lognormal around the cell's mean and income is u x the cell's mean with u
> lognormal of mean 1, and the two are treated as INDEPENDENT, so the mass of
> a region [s_lo,s_hi) x [u_lo,u_hi) is a difference of two closed-form
> marginal CDFs multiplied. Real savings and income are positively
> correlated; the independence is the simplification, and regions() is the
> TEMPORARY DISJOINT partition that later slices may replace.

**Uses:** [CreditRules](CreditRules.md) (9), [CellSpread](CellSpread.md) (5)

**Used by (10):** [Bank](Bank.md), [CreditRules](CreditRules.md), [GovernmentScreen](GovernmentScreen.md), [HomeContracts](HomeContracts.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [PackageCheck](PackageCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [RES5Check](RES5Check.md)

## Sections

| line | section |
|---:|---|
| 72 | the annuity and the premium |
| 116 | the inputs |
| 344 | the regions of a cell |
| 614 | sharing the homes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `HomeLoan.MIN_DOWN` | `.05` | The smallest down payment, as a share of the price: one minimum for every buyer, game policy. |
| 35 | `HomeLoan.INSURED_BELOW` | `.20` | A down payment under this share must be insured (Bank Act s.418 and CMHC: 20% down is the conventional loan). |
| 37 | `HomeLoan.DOWN_TIERS` | `{.05,.10,.15,.20 }` | The down payments a buyer can reach, as shares of the price: the steps of the premium schedule below the insured line. |
| 40 | `HomeLoan.PREMIUM_LTV` | `{.65,.75,.80,.85,.90,.95 }` | The loan-to-value ceilings of CMHC's premium bands, a published price cited as a fact. |
| 42 | `HomeLoan.PREMIUM_RATE` | `{.006,.017,.024,.028,.031,.040 }` | CMHC's premium as a share of the base loan for each band of PREMIUM_LTV, a published price cited as a fact. |
| 44 | `HomeLoan.AMORTIZATION_SURCHARGE` | `.002` | CMHC's added premium share for an amortization past SURCHARGE_PAST_MONTHS. |
| 46 | `HomeLoan.SURCHARGE_PAST_MONTHS` | `300` | An amortization longer than this many months (25 years) carries the surcharge. |
| 49 | `HomeLoan.AMORTIZATION_MONTHS` | `360` | The amortization of every HO1 loan, 30 years: the term first-time buyers may take since 2024-12-15, and every HO1 buyer is a first buyer. |
| 51 | `HomeLoan.TERM_MONTHS` | `60` | The term of a loan, five years fixed, so a sixtieth of the book renews each month. |
| 54 | `HomeLoan.GDS` | `.39` | The share of gross income that the stressed payment, tax, heat and half the fee may take (gross debt service), game policy. |
| 56 | `HomeLoan.TDS` | `.44` | The share of gross income that all of those and the buyer's other debt payments may take (total debt service), game policy. |
| 58 | `HomeLoan.STRESS_ADD` | `.02` | The points added to the contract rate for the stress test, with no nominal floor: game policy. |
| 60 | `HomeLoan.FEE_IN_GDS` | `.5` | The share of a condominium fee that GDS and TDS count (CMHC counts 50% of condo fees); the cash test counts all of it. |
| 62 | `HomeLoan.CLOSING_TAX` | `.015` | The land transfer tax paid at closing as a share of the price, to the treasury (about 1.5% in Ontario and British Columbia). |
| 64 | `HomeLoan.INCOME_SIGMA` | `.35` | The spread of pay inside one cell, the sigma of the lognormal multiple u of the cell's mean household (estimated). |
| 67 | `HomeLoan.TOLERANCE` | `1e-12` | The slack, in shares of the price, that lets a share such as 1 - .8 count as the .2 it means. |
| 70 | `HomeLoan.DEFAULT_RULES` | `new CreditRules()` | The rules a caller that names none is underwritten by: every CreditRules dial at its default, the constants above (HO4). |
| 209 | `HomeLoan.Terms.PREMIUM` | `premiums(AMORTIZATION_MONTHS)` |  |
| 292 | `HomeLoan.TAIL` | `.001` | The share of a cell's households under which an offer is not worth weighing: those above the 99.9th percentile of savings or of income (game policy, a rounding of who can ever afford it). |
| 295 | `HomeLoan.Z_TAIL` | `3.090232306167813` | The standard normal's 99.9th percentile: a lognormal's is exp(Z_TAIL sigma - sigma^2 / 2) times its mean. |
| 543 | `HomeLoan.Partition.A_LONG` | `Long.SIZE / 3` |  |
| 575 | `HomeLoan.Reached.STEPS` | `DOWN_TIERS.length` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 210 | `final double[] savings` |  |
| 212 | `final double gds, tds` | The GDS and TDS shares the Needs of these terms are judged by, on an insured loan... |
| 214 | `final double[] gdsAt` | ...and at each step (an uninsured loan's are widened when the bank sells such loans on: LP1). |
| 259 | `final double[] savings, income` |  |
| 260 | `private final Buyer b` |  |
| 261 | `private double[] shares` | savings above, savings below, income above, income below: each tier's |
| 313 | `private final Buyer b` |  |
| 314 | `private final double savings, income` |  |
| 352 | `public final double mass` |  |
| 353 | `public final int[] tier` |  |
| 421 | `private final int wide` |  |
| 422 | `private long[] keys` |  |
| 423 | `private int count` |  |
| 424 | `private int[] slots` | open addressing: a number's place and one |
| 545 | `private final Places places` |  |
| 546 | `private final long[] now` |  |
| 547 | `private double[] mass` |  |
| 577 | `private final int offers` |  |
| 578 | `private final Places sets` |  |
| 579 | `private final long[] now` |  |
| 580 | `private final int[] at` | where the region's offers are in a set's tiers |
| 581 | `private int held` | where the region's offers are in a set's tiers |
| 582 | `private double[] mass, tiers` |  |
| 628 | `final double[][] got` | Per request, aligned with its choices. |
| 630 | `int askers` | The askers: every request first, then those who asked on their own for a choice that is theirs alone (its place among the request's choices; -1 for a request), and what each has not got. |
| 631 | `int[] of, own` |  |
| 632 | `double[] need` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 29 | 705 | **type** `public final class HomeLoan` | The underwriting of a household mortgage, as pure arithmetic: what a cell's households need in savings and in income to buy one home at one price, and how a market's homes are shared among the households who can affor... |
| 30 | 1 | `private HomeLoan()` |  |

### the annuity and the premium (lines 72-115)

| line | len | member | says |
|---:|---:|---|---|
| 80 | 7 | `public static double payment(double balance, double annualRate, double months)` | The level monthly payment that repays a balance over the months at the annual rate. |
| 89 | 3 | `public static boolean insured(double down)` | Whether a down payment (a share of the price) is under the line below which the loan must be insured. |
| 100 | 15 | `public static double premiumRate(double down, int amortizationMonths)` | The insurance premium as a share of the base loan: 0 when the down payment needs no insurance, else the premium of the first band whose loan-to-value ceiling holds the loan, and the surcharge for an amortization past ... |

### the inputs (lines 116-343)

| line | len | member | says |
|---:|---:|---|---|
| 125 | 1 | **type** `public record Carry(double tax, double fee, double ownerCost, double heat, double parking)` | One home's monthly costs: property tax, the common fee (0 for a house), the private owner cost, the heat counted in GDS (a home's power: since PW8 an apartment's too, whose fee no longer holds its power; a fee that he... |
| 136 | 2 | **type** `public record Buyer(double gross, double takeHome, double essentials, double otherDebt, double savingsMean,...` | A cell's MEAN household, per month: gross income, take-home, essential spending with the non-housing fixed bills, the other debt payments (card minimum, student loan) that TDS counts, then the savings mean and the two... |
| 140 | 1 | **type** `public record Offer(double price, Carry carry)` | A home for sale: its price and its monthly carry. |
| 150 | 3 | **type** `public record Tier(double down, double savings, double loan, double premium, boolean insured, double contra...` | One offer bought with one down share. |
| 155 | 3 | `public static Tier tier(Buyer b, Offer o, double rate, double down)` | The terms on which a cell's mean household buys an offer with one down share at the contract rate, under the default rules. |
| 160 | 14 | `public static Tier tier(Buyer b, Offer o, double rate, double down, CreditRules r)` | ...under the city's rules (HO4): its amortization, stress test, GDS and TDS. |
| 176 | 3 | `private static double gds(Buyer b, Carry c, double stress, double share)` | The multiple of the cell's mean gross income at which the stressed payment and the counted carry are just the GDS share. |
| 181 | 3 | `private static double tds(Buyer b, Carry c, double stress, double share)` | ...and, with the buyer's other debt payments, just the TDS share. |
| 186 | 3 | `private static double cash(Buyer b, Carry c, double contract)` | The multiple of the cell's mean take-home at which everything that must be paid in a month is just paid. |
| 191 | 3 | `public static Tier[] tiers(Buyer b, Offer o, double rate)` | One tier per DOWN_TIERS step, in that order, under the default rules. |
| 196 | 6 | `public static Tier[] tiers(Buyer b, Offer o, double rate, CreditRules r)` | ...under the city's rules: a step under its minimum down payment is bought as its first allowed step (CreditRules.firstTier()), as Terms strikes it. |
| 208 | 45 | **type** `static final class Terms` | What one price asks at one rate at each down payment step, the part of a tier no buyer changes: struck once a month for every cell that looks at it (AP11). |
| 216 | 3 | `Terms(double price, double rate)` _(in HomeLoan.Terms)_ |  |
| 220 | 3 | `Terms(double price, double rate, CreditRules r)` _(in HomeLoan.Terms)_ |  |
| 228 | 17 | `Terms(double price, double rate, CreditRules r, double widen)` _(in HomeLoan.Terms)_ | ...with the GDS and TDS shares of a loan with no insurer (a down payment past the insured line) multiplied by `widen`: 1 + LAX_VOLUME for every unit of the share of such loans the bank has sold on, for it takes less c... |
| 247 | 5 | `static double[] premiums(int months)` _(in HomeLoan.Terms)_ | The premium share of each DOWN_TIERS step over an amortization. |
| 258 | 32 | **type** `static final class Needs` | What one cell needs to buy one offer at each down payment step: the savings, and the multiple of its mean income; with the shares of the cell either side of each, worked out once, when first asked for. |
| 263 | 6 | `Needs(Buyer b, Carry c, Terms t)` _(in HomeLoan.Needs)_ | savings above, savings below, income above, income below: each tier's |
| 270 | 3 | `private static double incomeAt(Buyer b, Carry c, Terms t, int j)` _(in HomeLoan.Needs)_ |  |
| 274 | 15 | `private double share(int which, int j)` _(in HomeLoan.Needs)_ |  |
| 302 | 3 | `public static boolean reachable(Buyer b, Offer o, double rate)` | Whether any household of the cell can buy the offer at any down tier: at some tier both the savings it needs and the income it needs (as a multiple of the cell's mean) are under the 99.9th percentile (TAIL, CellSpread... |
| 307 | 3 | `public static boolean reachable(Buyer b, Offer o, double rate, CreditRules r)` | ...under the city's rules. |
| 312 | 31 | **type** `static final class Reach` | A cell's reach: its 99.9th percentiles of savings and of income, struck once, so an offer is judged from them alone (a closed form is read only within a billionth of them). |
| 316 | 5 | `Reach(Buyer b)` _(in HomeLoan.Reach)_ |  |
| 323 | 4 | `boolean canSave(Terms t)` _(in HomeLoan.Reach)_ | A price can pass the savings test only if its smallest down payment reaches the cutoff. |
| 329 | 8 | `boolean canBuy(Carry carry, Terms terms)` _(in HomeLoan.Reach)_ | Read only tiers within the savings cutoff before opening the full set of income cuts for a buyer. |
| 338 | 4 | `private static boolean under(double x, double cut, double mean, double sigma)` _(in HomeLoan.Reach)_ |  |

### the regions of a cell (lines 344-613)

| line | len | member | says |
|---:|---:|---|---|
| 351 | 30 | **type** `public static final class Region` | A share of the cell's households that can afford the same set of offers at the same down tiers: mass is the share (0..1), tier holds per offer the DOWN_TIERS index it buys at or -1 when it cannot. |
| 355 | 4 | `public Region(double mass, int[] tier)` _(in HomeLoan.Region)_ |  |
| 361 | 7 | `public long mask()` _(in HomeLoan.Region)_ | Bit i set where offer i is affordable (offers past the 64th have no bit). |
| 369 | 3 | `public boolean equals(Object o)` _(in HomeLoan.Region)_ |  |
| 373 | 3 | `public int hashCode()` _(in HomeLoan.Region)_ |  |
| 377 | 3 | `public String toString()` _(in HomeLoan.Region)_ |  |
| 396 | 3 | `public static List<Region> regions(Buyer b, List<Offer> offers, double rate)` | The TEMPORARY DISJOINT partition of the cell's households by what they can afford. |
| 401 | 3 | `public static List<Region> regions(Buyer b, List<Offer> offers, double rate, CreditRules r)` | ...under the city's rules (HO4). |
| 406 | 12 | `public static List<Region> regions(Buyer b, List<Offer> offers, double rate, CreditRules r, double widen)` | ...with an uninsured loan's GDS and TDS widened by `widen` (Terms). |
| 420 | 36 | **type** `static final class Places` | Numbers of a few longs each, told apart: each number's place among those met, in the order they were met. |
| 426 | 1 | `Places(int wide)` _(in HomeLoan.Places)_ | open addressing: a number's place and one |
| 428 | 1 | `int size()` _(in HomeLoan.Places)_ |  |
| 429 | 1 | `long part(int place, int i)` _(in HomeLoan.Places)_ |  |
| 432 | 17 | `int of(long[] key)` _(in HomeLoan.Places)_ | The place of a number, its first when it is met (then it is the last of size()). |
| 450 | 5 | `private int slot(long[] from, int at, int mask)` _(in HomeLoan.Places)_ |  |
| 462 | 78 | **type** `private static abstract class Walk` | The regions of a cell, a band of savings at a time, and in a band the offers in the order of the income they need, so a region is the one before it with an offer more: it is told by the offer it adds (AP11: it was an ... |
| 464 | 1 | `abstract void band()` _(in HomeLoan.Walk)_ | A new band of savings: its regions start from no offer at all. |
| 466 | 1 | `abstract void reach(int offer, int tier)` _(in HomeLoan.Walk)_ | The region has an offer more, bought at a DOWN_TIERS index. |
| 468 | 1 | `abstract void region(double m)` _(in HomeLoan.Walk)_ | The region as it now stands is a share m of the cell's households. |
| 470 | 69 | `final void over(Buyer b, Needs[] needs)` _(in HomeLoan.Walk)_ |  |
| 542 | 27 | **type** `private static final class Partition extends Walk` | The regions told apart by every offer's tier: three bits an offer (the tier and one; 0 when it cannot), so a region met again in another band is one number. |
| 549 | 5 | `Partition(Buyer b, Needs[] needs)` _(in HomeLoan.Partition)_ |  |
| 556 | 1 | `int size()` _(in HomeLoan.Partition)_ | The regions, in the order they were met. |
| 557 | 1 | `double mass(int region)` _(in HomeLoan.Partition)_ |  |
| 559 | 1 | `int tier(int region, int offer)` _(in HomeLoan.Partition)_ | The DOWN_TIERS index a region buys the offer at, or -1. |
| 561 | 1 | `void band()` _(in HomeLoan.Partition)_ |  |
| 562 | 1 | `void reach(int offer, int tier)` _(in HomeLoan.Partition)_ |  |
| 563 | 5 | `void region(double m)` _(in HomeLoan.Partition)_ |  |
| 574 | 39 | **type** `static final class Reached extends Walk` | The regions told apart by the offers alone, whatever is put down on each: the sets of offers some of the cell can afford, the share of its households that can afford just those, and of those the part that puts down ea... |
| 584 | 9 | `Reached(Buyer b, Needs[] needs)` _(in HomeLoan.Reached)_ |  |
| 595 | 1 | `int size()` _(in HomeLoan.Reached)_ | The sets, in the order they were met. |
| 596 | 1 | `double mass(int set)` _(in HomeLoan.Reached)_ |  |
| 597 | 1 | `boolean holds(int set, int offer)` _(in HomeLoan.Reached)_ |  |
| 599 | 1 | `double down(int set, int offer, int tier)` _(in HomeLoan.Reached)_ | The share of the cell's households that can afford just this set and put down a tier of the offer. |
| 601 | 1 | `void band()` _(in HomeLoan.Reached)_ |  |
| 602 | 4 | `void reach(int offer, int tier)` _(in HomeLoan.Reached)_ |  |
| 606 | 6 | `void region(double m)` _(in HomeLoan.Reached)_ |  |

### sharing the homes (lines 614-733)

| line | len | member | says |
|---:|---:|---|---|
| 621 | 3 | **type** `public record Request(double quantity, int[] choices, double[] own)` | A group of buyers: how many, and the listing indices they would take, in order of preference. |
| 622 | 1 | `public Request(double quantity, int[] choices)` _(in HomeLoan.Request)_ |  |
| 626 | 9 | **type** `static final class Shared` | What share() gave: what each request took of each of its choices, and who was left wanting. |
| 633 | 1 | `Shared(double[][] got)` _(in HomeLoan.Shared)_ |  |
| 655 | 61 | `static Shared share(List<Request> requests, double[] supply)` | Shares the supply of each listing among the requests, in rounds. |
| 718 | 1 | `public static double[][] allocate(List<Request> requests, double[] supply)` | share()'s rows: per request, what it took of each of its choices. |
| 724 | 9 | `public static double[][] allocateDense(List<Request> requests, double[] supply)` | allocate() as one row per request and one column per listing (a listing a request names twice is summed): the whole matrix of a few requests over a few listings. |

