# RES4 — aggregate parking capacity and bills

Started 2026-11-29 on batch/RES4 from origin/main 2bff65900 (0.9.224, ASH3).
Brief: docs/queue/RES4.md; design: docs/studies/spec-real-estate.md sections 5, 8 (★3), 10, 12 (Parking,
Capital breakdown), 14. HO1's contract: docs/queue/HO1-real-estate.md.

## Design (decided at the start; ★ = a design call of mine)

- ★ One shared pool per housing recipe (template id), the equivalent service cohort RES2 named; no bay, car,
  lease object per space or building id. Supply S = standing structures x recipe.sharedParking; included
  rights I = standing structures x sum(count x includedParking), reserved whether used or not and whoever
  holds the title; leased L from the saved allocation; V = S - I - L >= 0. Private bays (homes x
  privateParking) sit outside the identity. A site adds nothing until it completes; capacity comes only with a
  structure built through buildFor's gates (ASH3's passesItsGates); RES4 adds no other parking writer.
- ★ Demand per housing lease (cell, class): cars per household p of the lease's cell (Household.cars, one-car
  ceiling unchanged), households per door m = lease households / doors ('#sharing' units are five households).
  Cars on a door X ~ Binomial(m, p) (fractional m mixes floor and ceil); private bays serve first, then the
  included right, the rest E[max(0, X - e)] needs a pool bay: "optional" where the home has no bay (e = 0),
  "extra" where it has one (a shared door's second car). Exact expectation, no sampling.
- ★ A need is funded when the cell's housing budget per household (the clearing's own Demand.budget) less the
  lease's rent per household covers the pool's ask; otherwise unserved (priced out). Incumbents (carried
  along the household route as the housing leases are) keep their bays first; new funded need shares the
  remaining vacancy pro rata. Unserved demand is reported (no supply, full pool, priced out, no home); no car is
  deleted and no new no-bay rule is added to the car purchase.
- ★ The ask: anchor = optional parking capital per lettable bay x LANDLORD_YIELD / 12 (section 12's $109 /
  $338 / $372 / $440 are exactly this at the catalogue's prices), moved by the housing rule's own constants
  (SCARCITY_ELASTICITY on funded demand / lettable, the carry floor at GLUT_PRESSURE, Retail.stickyPrice at
  LEASE_MONTHS). Optional capital = whole project - every home's rental capital (RES3's shares), so homes plus
  facility reconcile to the project exactly; the facility's carry is its capital share phi of the project
  carry, and the home classes' quoted carry is (1 - phi) of it.
- Bills: struck at the allocation (after the housing clearing, Game.clearTypedHousing), saved, paid by the
  households at the next settlement with their fixed bills (exact per cell, as rent is), booked by Real Estate
  at its sale (bookParkingLet, its own named revenue line). Paid parking is in the households' fixed bills, so
  their next housing budget sees it; Motoring's full cost of a car adds the expected parking a buyer's door
  would need.
- ★ Common ownership: transferToCommon(recipe, fraction) moves a share s of a pool's facility to its common
  account (HO1 calls it at condominium formation). Real Estate then books only (1 - s) of the receipts; the
  households' s share is paid into the common account at settlement, which pays Real Estate its share of the
  facility's carry as upkeep sold (cost recovery, markup 0, ★9); a shortfall is the call due (HO1 bills it);
  a surplus stays common cash and reduces the call. The common account is counted with Real Estate's audit
  pool as the trust account it manages (no new pool: the pool layout is asserted by several sector checks).
