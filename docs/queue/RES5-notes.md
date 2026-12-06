# RES5 - standing-home disposal, funded sale settlement and declining unsold asks: notes

Builder: Claude (Opus), headless, branch `batch/RES5` cut from origin/main bbbefc617 (0.9.289).
Requirement: `docs/queue/RES5.md`, with `docs/studies/spec-real-estate.md` sections 6.2, 6.3, 7.3, 8 (★6, ★8, ★9), 10 and 14.

## 1. What main does (the brief's account checked against the source)

The brief says an ordinary or distressed exit "today becomes salvage". On main (0.9.289) it does not: HO1 made the
no-financial-demolition rule unconditional, so the exit is REFUSED and nothing happens at all:

- `RealEstate.mayRetire` is false for every housing recipe, `limitSpareRetirement` returns 0 for it, and `Game.retire` stops at
  `EconomyManager.mayRetireForMoney`; `BusinessInvestment.planRetirement` (6 loss months, capacity over 1.25 x demand) and
  `planDistressRetirement` (24 loss and operating-loss months, overdrawn or a lender covering a bleeder) both return
  "its homes are held, not demolished for money". The homes are held with their bills and NOTHING is listed for sale.
- Real Estate's only listing is HO1's ordinary investment one (`HomeMarket.list`: SELL_PACE of a class when the quote is over the
  reserve), which never fires in the glut or the distress the exit rules see.
- The sellers who must sell (HO1's cohorts: estate, outbound, default, spare) ask `quote x max(COHORT_FLOOR .8, 1 - .01 x askAge)`:
  a floor at 80% of the quote, and an ask tied to the quote, so it rises with every inflation of the quote.

So the cause differs from the brief: there is no salvage to stop; there is an exit that does not happen (held forever, no sale) and
a cohort ask that stops falling at 80% and rises with the quote. RES5 builds to that cause (the reproduction's figures: section 3).

## 2. The design (★ = a call of mine)

- ★ **One declining-ask rule for every exit listing**: Real Estate's new exits and HO1's four cohorts (estate, outbound, default,
  spare) alike. Spec 6.2: "Ordinary and distressed exits go through it"; an estate or a leaver is an ordinary exit, a default a
  distressed one, and Jerus's "if no one then lower and lower prices, but not demolish" has no 80% floor in it. Each row carries its
  own ask in money, struck at intake from the class quote (the comparable: section 6.2's "not a mandatory rental-value floor"),
  and every row listed and unsold at the month's end asks MARKDOWN (1%) less next month, never under the tick (a cent, scaled by a
  redenomination with the asks). The quote no longer moves an exit's ask: inflation cannot lift it.
- ★ **Ask bands, not one row**: a row is keyed by its band, its months listed in steps of COHORT_AGE_STEP (3) up to
  COHORT_AGE_CAP (21): fresh homes join only a band-0 row, so a dearer inflow never averages into older, marked-down stock; rows
  meet only at the cap band, where they coalesce at their value-weighted ask (the listed value is conserved; the composition is
  the record, kept apart from the markdown flow). Rows per class and seller: at most 8.
- **Real Estate's exits** (`HomeMarket.Exit`, saved): its titles of a class under exit intent (ORDINARY or DISTRESSED), by band,
  with the ask. The planners (`BusinessInvestment.planRetirement`, `planDistressRetirement`) now plan for a housing template
  through `Sector.sellsStanding` (Real Estate: a housing recipe), held = the structures' worth of its titles not already listed;
  `Game.retire` sends such a decision to `HomeMarket.exit()` instead of the funnel that refused it. No structure, land, material or
  debt moves at listing. ★ The exit's homes are split vacant first, then with their tenants, each month from the class's own
  occupancy (no occupancy link is saved that could disagree with the inventory); a sitting tenant alone may buy a let one.
- ★ **The ordinary rule's measure is Real Estate's own book**: capacity of its titles outside the exit against the capacity of
  its let ones outside it (RealEstate.retirementDemandAndCapacity). The city's people against the city's homes cannot see a
  sale shrink a glut (a sale moves a title, never a home), so it would list every home Real Estate holds; its own book shrinks
  as owner-occupiers leave its rentals, which is when a landlord's spare homes are for sale.
- **Closing**: an exit lot is Real Estate's listing at its own ask through HO1's one closing (close(), closeBatch()): the price
  pays the released mortgage share first; a sale that releases more than it fetches is funded from Real Estate's spare cash or
  refused (unsold, no claim, no write-off: a business loan has no insurer). ★ In a class with an exit, Real Estate's ordinary
  pace listing is off and it buys no cohort's homes there (no self-bid, no same-clearing round trip); elsewhere HO1's V_L test.
