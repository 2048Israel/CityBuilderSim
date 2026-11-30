# HomeLoan.java - 424 lines · 19 methods · 19 constants · model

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

**Uses:** [CellSpread](CellSpread.md) (7)

**Used by (4):** [Bank](Bank.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdBalance](HouseholdBalance.md)

## Sections

| line | section |
|---:|---|
| 72 | the annuity and the premium |
| 141 | the inputs |
| 222 | the regions of a cell |
| 340 | sharing the homes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `HomeLoan.MIN_DOWN` | `.05` | The smallest down payment, as a share of the price: one minimum for every buyer, game policy. |
| 38 | `HomeLoan.INSURED_BELOW` | `.20` | A down payment under this share must be insured (Bank Act s.418 and CMHC: 20% down is the conventional loan). |
| 40 | `HomeLoan.DOWN_TIERS` | `{.05,.10,.15,.20 }` | The down payments a buyer can reach, as shares of the price: the steps of the premium schedule below the insured line. |
| 43 | `HomeLoan.PREMIUM_LTV` | `{.65,.75,.80,.85,.90,.95 }` | The loan-to-value ceilings of CMHC's premium bands, a published price cited as a fact. |
| 45 | `HomeLoan.PREMIUM_RATE` | `{.006,.017,.024,.028,.031,.040 }` | CMHC's premium as a share of the base loan for each band of PREMIUM_LTV, a published price cited as a fact. |
| 47 | `HomeLoan.AMORTIZATION_SURCHARGE` | `.002` | CMHC's added premium share for an amortization past SURCHARGE_PAST_MONTHS. |
| 49 | `HomeLoan.SURCHARGE_PAST_MONTHS` | `300` | An amortization longer than this many months (25 years) carries the surcharge. |
| 52 | `HomeLoan.AMORTIZATION_MONTHS` | `360` | The amortization of every HO1 loan, 30 years: the term first-time buyers may take since 2024-12-15, and every HO1 buyer is a first buyer. |
| 54 | `HomeLoan.TERM_MONTHS` | `60` | The term of a loan, five years fixed, so a sixtieth of the book renews each month. |
| 57 | `HomeLoan.GDS` | `.39` | The share of gross income that the stressed payment, tax, heat and half the fee may take (gross debt service), game policy. |
| 59 | `HomeLoan.TDS` | `.44` | The share of gross income that all of those and the buyer's other debt payments may take (total debt service), game policy. |
| 61 | `HomeLoan.STRESS_ADD` | `.02` | The points added to the contract rate for the stress test, with no nominal floor: game policy. |
| 63 | `HomeLoan.FEE_IN_GDS` | `.5` | The share of a condominium fee that GDS and TDS count (CMHC counts 50% of condo fees); the cash test counts all of it. |
| 65 | `HomeLoan.CLOSING_TAX` | `.015` | The land transfer tax paid at closing as a share of the price, to the treasury (about 1.5% in Ontario and British Columbia). |
| 67 | `HomeLoan.INCOME_SIGMA` | `.35` | The spread of pay inside one cell, the sigma of the lognormal multiple u of the cell's mean household (estimated). |
| 70 | `HomeLoan.TOLERANCE` | `1e-12` | The slack, in shares of the price, that lets a share such as 1 - .8 count as the .2 it means. |
| 108 | `HomeLoan.PAID` | `Integer.MIN_VALUE` | The vintage of a home with nothing left to pay on it: every loan's, once it is repaid. |
| 111 | `HomeLoan.VINTAGES` | `8` | The most vintages a kind of loan is kept in: an amortization's six and two terms of arrears; what is left of an older one is the oldest's. |
| 205 | `HomeLoan.TAIL` | `.001` | The share of a cell's households under which an offer is not worth weighing: those above the 99.9th percentile of savings or of income (game policy, a rounding of who can ever afford it). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 230 | `public final double mass` |  |
| 231 | `public final int[] tier` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 393 | **type** `public final class HomeLoan` | The underwriting of a household mortgage, as pure arithmetic: what a cell's households need in savings and in income to buy one home at one price, and how a market's homes are shared among the households who can affor... |
| 33 | 1 | `private HomeLoan()` |  |

### the annuity and the premium (lines 72-140)

| line | len | member | says |
|---:|---:|---|---|
| 80 | 7 | `public static double payment(double balance, double annualRate, double months)` | The level monthly payment that repays a balance over the months at the annual rate. |
| 92 | 11 | `public static double months(double balance, double annualRate, double payment)` | The months a level payment takes to repay a balance at the annual rate: payment()'s inverse, no less than one and no more than AMORTIZATION_MONTHS (a payment that would take longer, or never, is struck again over it w... |
| 105 | 1 | `public static int vintage(int month)` | The five-year term a loan closed in a month belongs to (HO1, REV-HO1 1): loans of one vintage have within a term of each other left to run. |
| 114 | 3 | `public static boolean insured(double down)` | Whether a down payment (a share of the price) is under the line below which the loan must be insured. |
| 125 | 15 | `public static double premiumRate(double down, int amortizationMonths)` | The insurance premium as a share of the base loan: 0 when the down payment needs no insurance, else the premium of the first band whose loan-to-value ceiling holds the loan, and the surcharge for an amortization past ... |

### the inputs (lines 141-221)

| line | len | member | says |
|---:|---:|---|---|
| 149 | 1 | **type** `public record Carry(double tax, double fee, double ownerCost, double heat, double parking)` | One home's monthly costs: property tax, the common fee (0 for a house), the private owner cost, the heat counted in GDS (a house's; 0 for an apartment, whose heat is inside its fee and must not be counted twice) and t... |
| 160 | 2 | **type** `public record Buyer(double gross, double takeHome, double essentials, double otherDebt, double savingsMean,...` | A cell's MEAN household, per month: gross income, take-home, essential spending with the non-housing fixed bills, the other debt payments (card minimum, student loan) that TDS counts, then the savings mean and the two... |
| 164 | 1 | **type** `public record Offer(double price, Carry carry)` | A home for sale: its price and its monthly carry. |
| 174 | 3 | **type** `public record Tier(double down, double savings, double loan, double premium, boolean insured, double contra...` | One offer bought with one down share. |
| 179 | 17 | `public static Tier tier(Buyer b, Offer o, double rate, double down)` | The terms on which a cell's mean household buys an offer with one down share at the contract rate. |
| 198 | 5 | `public static Tier[] tiers(Buyer b, Offer o, double rate)` | One tier per DOWN_TIERS step, in that order. |
| 212 | 9 | `public static boolean reachable(Buyer b, Offer o, double rate)` | Whether any household of the cell can buy the offer at any down tier: at some tier both the savings it needs and the income it needs (as a multiple of the cell's mean) are under the 99.9th percentile (TAIL, CellSpread... |

### the regions of a cell (lines 222-339)

| line | len | member | says |
|---:|---:|---|---|
| 229 | 30 | **type** `public static final class Region` | A share of the cell's households that can afford the same set of offers at the same down tiers: mass is the share (0..1), tier holds per offer the DOWN_TIERS index it buys at or -1 when it cannot. |
| 233 | 4 | `public Region(double mass, int[] tier)` _(in HomeLoan.Region)_ |  |
| 239 | 7 | `public long mask()` _(in HomeLoan.Region)_ | Bit i set where offer i is affordable (offers past the 64th have no bit). |
| 247 | 3 | `public boolean equals(Object o)` _(in HomeLoan.Region)_ |  |
| 251 | 3 | `public int hashCode()` _(in HomeLoan.Region)_ |  |
| 255 | 3 | `public String toString()` _(in HomeLoan.Region)_ |  |
| 274 | 51 | `public static List<Region> regions(Buyer b, List<Offer> offers, double rate)` | The TEMPORARY DISJOINT partition of the cell's households by what they can afford. |
| 326 | 6 | `private static double[] toArray(TreeSet<Double> set)` |  |
| 334 | 5 | `private static double slice(double lo, double hi, double mean, double sigma)` | The lognormal share in [lo, hi), from whichever tail keeps its digits (CellSpread's closed forms). |

### sharing the homes (lines 340-424)

| line | len | member | says |
|---:|---:|---|---|
| 343 | 1 | **type** `public record Request(double quantity, int[] choices)` | A group of buyers: how many, and the listing indices they would take, in order of preference. |
| 359 | 51 | `public static double[][] allocate(List<Request> requests, double[] supply)` | Shares the supply of each listing among the requests, in rounds. |
| 415 | 9 | `public static double[][] allocateDense(List<Request> requests, double[] supply)` | allocate() as one row per request and one column per listing (a listing a request names twice is summed): the whole matrix of a few requests over a few listings. |

