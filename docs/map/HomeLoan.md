# HomeLoan.java - 421 lines · 20 methods · 17 constants · model

`ham/citybuildersim/HomeLoan.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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

**Uses:** [CellSpread](CellSpread.md) (4)

**Used by (4):** [Bank](Bank.md), [HomeContracts](HomeContracts.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md)

## Sections

| line | section |
|---:|---|
| 71 | the annuity and the premium |
| 115 | the inputs |
| 196 | the regions of a cell |
| 337 | sharing the homes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `HomeLoan.MIN_DOWN` | `.05` | The smallest down payment, as a share of the price: one minimum for every buyer, game policy. |
| 37 | `HomeLoan.INSURED_BELOW` | `.20` | A down payment under this share must be insured (Bank Act s.418 and CMHC: 20% down is the conventional loan). |
| 39 | `HomeLoan.DOWN_TIERS` | `{.05,.10,.15,.20 }` | The down payments a buyer can reach, as shares of the price: the steps of the premium schedule below the insured line. |
| 42 | `HomeLoan.PREMIUM_LTV` | `{.65,.75,.80,.85,.90,.95 }` | The loan-to-value ceilings of CMHC's premium bands, a published price cited as a fact. |
| 44 | `HomeLoan.PREMIUM_RATE` | `{.006,.017,.024,.028,.031,.040 }` | CMHC's premium as a share of the base loan for each band of PREMIUM_LTV, a published price cited as a fact. |
| 46 | `HomeLoan.AMORTIZATION_SURCHARGE` | `.002` | CMHC's added premium share for an amortization past SURCHARGE_PAST_MONTHS. |
| 48 | `HomeLoan.SURCHARGE_PAST_MONTHS` | `300` | An amortization longer than this many months (25 years) carries the surcharge. |
| 51 | `HomeLoan.AMORTIZATION_MONTHS` | `360` | The amortization of every HO1 loan, 30 years: the term first-time buyers may take since 2024-12-15, and every HO1 buyer is a first buyer. |
| 53 | `HomeLoan.TERM_MONTHS` | `60` | The term of a loan, five years fixed, so a sixtieth of the book renews each month. |
| 56 | `HomeLoan.GDS` | `.39` | The share of gross income that the stressed payment, tax, heat and half the fee may take (gross debt service), game policy. |
| 58 | `HomeLoan.TDS` | `.44` | The share of gross income that all of those and the buyer's other debt payments may take (total debt service), game policy. |
| 60 | `HomeLoan.STRESS_ADD` | `.02` | The points added to the contract rate for the stress test, with no nominal floor: game policy. |
| 62 | `HomeLoan.FEE_IN_GDS` | `.5` | The share of a condominium fee that GDS and TDS count (CMHC counts 50% of condo fees); the cash test counts all of it. |
| 64 | `HomeLoan.CLOSING_TAX` | `.015` | The land transfer tax paid at closing as a share of the price, to the treasury (about 1.5% in Ontario and British Columbia). |
| 66 | `HomeLoan.INCOME_SIGMA` | `.35` | The spread of pay inside one cell, the sigma of the lognormal multiple u of the cell's mean household (estimated). |
| 69 | `HomeLoan.TOLERANCE` | `1e-12` | The slack, in shares of the price, that lets a share such as 1 - .8 count as the .2 it means. |
| 179 | `HomeLoan.TAIL` | `.001` | The share of a cell's households under which an offer is not worth weighing: those above the 99.9th percentile of savings or of income (game policy, a rounding of who can ever afford it). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 204 | `public final double mass` |  |
| 205 | `public final int[] tier` |  |
| 305 | `final double[] at` |  |
| 306 | `private final double mean, sigma` |  |
| 307 | `private final double[] above, below` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 391 | **type** `public final class HomeLoan` | The underwriting of a household mortgage, as pure arithmetic: what a cell's households need in savings and in income to buy one home at one price, and how a market's homes are shared among the households who can affor... |
| 32 | 1 | `private HomeLoan()` |  |

### the annuity and the premium (lines 71-114)

| line | len | member | says |
|---:|---:|---|---|
| 79 | 7 | `public static double payment(double balance, double annualRate, double months)` | The level monthly payment that repays a balance over the months at the annual rate. |
| 88 | 3 | `public static boolean insured(double down)` | Whether a down payment (a share of the price) is under the line below which the loan must be insured. |
| 99 | 15 | `public static double premiumRate(double down, int amortizationMonths)` | The insurance premium as a share of the base loan: 0 when the down payment needs no insurance, else the premium of the first band whose loan-to-value ceiling holds the loan, and the surcharge for an amortization past ... |

### the inputs (lines 115-195)

| line | len | member | says |
|---:|---:|---|---|
| 123 | 1 | **type** `public record Carry(double tax, double fee, double ownerCost, double heat, double parking)` | One home's monthly costs: property tax, the common fee (0 for a house), the private owner cost, the heat counted in GDS (a house's; 0 for an apartment, whose heat is inside its fee and must not be counted twice) and t... |
| 134 | 2 | **type** `public record Buyer(double gross, double takeHome, double essentials, double otherDebt, double savingsMean,...` | A cell's MEAN household, per month: gross income, take-home, essential spending with the non-housing fixed bills, the other debt payments (card minimum, student loan) that TDS counts, then the savings mean and the two... |
| 138 | 1 | **type** `public record Offer(double price, Carry carry)` | A home for sale: its price and its monthly carry. |
| 148 | 3 | **type** `public record Tier(double down, double savings, double loan, double premium, boolean insured, double contra...` | One offer bought with one down share. |
| 153 | 17 | `public static Tier tier(Buyer b, Offer o, double rate, double down)` | The terms on which a cell's mean household buys an offer with one down share at the contract rate. |
| 172 | 5 | `public static Tier[] tiers(Buyer b, Offer o, double rate)` | One tier per DOWN_TIERS step, in that order. |
| 186 | 9 | `public static boolean reachable(Buyer b, Offer o, double rate)` | Whether any household of the cell can buy the offer at any down tier: at some tier both the savings it needs and the income it needs (as a multiple of the cell's mean) are under the 99.9th percentile (TAIL, CellSpread... |

### the regions of a cell (lines 196-336)

| line | len | member | says |
|---:|---:|---|---|
| 203 | 30 | **type** `public static final class Region` | A share of the cell's households that can afford the same set of offers at the same down tiers: mass is the share (0..1), tier holds per offer the DOWN_TIERS index it buys at or -1 when it cannot. |
| 207 | 4 | `public Region(double mass, int[] tier)` _(in HomeLoan.Region)_ |  |
| 213 | 7 | `public long mask()` _(in HomeLoan.Region)_ | Bit i set where offer i is affordable (offers past the 64th have no bit). |
| 221 | 3 | `public boolean equals(Object o)` _(in HomeLoan.Region)_ |  |
| 225 | 3 | `public int hashCode()` _(in HomeLoan.Region)_ |  |
| 229 | 3 | `public String toString()` _(in HomeLoan.Region)_ |  |
| 248 | 54 | `public static List<Region> regions(Buyer b, List<Offer> offers, double rate)` | The TEMPORARY DISJOINT partition of the cell's households by what they can afford. |
| 304 | 32 | **type** `private static final class Cuts` | The distinct cuts of one lognormal margin in order, and the share between two of them; each cut's share is worked out once, when first asked for. |
| 309 | 13 | `Cuts(double[] values, int count, double mean, double sigma)` _(in HomeLoan.Cuts)_ |  |
| 324 | 1 | `int of(double value)` _(in HomeLoan.Cuts)_ | Where a value that is one of the cuts stands. |
| 326 | 1 | `private double above(int i)` _(in HomeLoan.Cuts)_ |  |
| 327 | 1 | `private double below(int i)` _(in HomeLoan.Cuts)_ |  |
| 330 | 5 | `double slice(int lo, int hi)` _(in HomeLoan.Cuts)_ | The lognormal share from one cut to the next given (past the last: to no end), from whichever tail keeps its digits (CellSpread's closed forms). |

### sharing the homes (lines 337-421)

| line | len | member | says |
|---:|---:|---|---|
| 340 | 1 | **type** `public record Request(double quantity, int[] choices)` | A group of buyers: how many, and the listing indices they would take, in order of preference. |
| 356 | 51 | `public static double[][] allocate(List<Request> requests, double[] supply)` | Shares the supply of each listing among the requests, in rounds. |
| 412 | 9 | `public static double[][] allocateDense(List<Request> requests, double[] supply)` | allocate() as one row per request and one column per listing (a listing a request names twice is summed): the whole matrix of a few requests over a few listings. |

