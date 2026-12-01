# HO1 — owning a home

Started 2026-11-29 on batch/HO1 from origin/main 023c5f865 (0.9.225, RES4).
Brief: docs/queue/HO1-real-estate.md; design: docs/studies/spec-real-estate.md sections 6, 8, 10, 14;
credit policy: docs/studies/spec-credit-housing.md 2.3 and 7 (superseded where RES1 section 10 says).
Ensemble baseline: docs/ensemble/0.9.228.md (MKR1; UX2's 0.9.229 is ui/ only). Merged: 0.9.226 at f358ea976, 0.9.227 and
0.9.228 at the merge of 2026-11-30.

## Design (decided at the start; ★ = a design call of mine)

### Where things live

- **HomeLoan** (new, pure): the credit policy's constants and formulas (down payment tiers, CMHC premiums by LTV,
  GDS 39 / TDS 44 at contract + 2 points, 50% of the common fee in GDS and 100% in the cash test, annuity,
  30-year first-buyer amortization, a sixtieth renewing a month) and the **region kernel**: per cell, the
  savings thresholds (each class's down-payment tiers) and income thresholds (per tier, the strictest of GDS,
  TDS and the full-cash test) cut the cell's lognormal savings x lognormal income into disjoint temporary
  regions; masses are closed-form marginal CDF differences (independence, recorded as the approximation);
  regions with identical eligible masks merge. Nothing about a region is saved.
- **Owner positions travel with the households** ★. Each `Household` cell carries, per household, a sparse map of positions keyed
  (recipe, dwelling, insured, lost): homes, basis, what is behind, owed (loan interest, fee, tax, costs), the overdue principal and its
  rate, and `lent[]`: the dollars first lent on each contract. Its balance, interest and payment are the sums of its contracts'
  (HomeContracts), restated, never averaged. Movers carry their part of every field (HouseholdBalance.carryHomes, beside
  followThePeople's stocks); death sends them to an ESTATE seller cohort, leavers to OUTBOUND; folding never clears them. WHY: the
  brief's "carry aggregate ownership/loans with existing household flows"; a parallel ledger would need the private Move records.
- **HomeContracts** (new, saved; REV-HO1's second look, 1): the loans of one month, kind, posted rate and amortization are one contract,
  and nothing else is merged: what a dollar first lent on it owes, pays, its rate, its term and the payments left. At most 360 of a kind
  (one a month of an amortization), whatever the counts are; freed when its last payment is made or nobody carries it.
- **HomeMarket** (new, saved): per-class sale state (ordinary quote, V_L, last trade, trade quantity/value,
  staleness, listings), seller cohorts keyed (kind ESTATE/OUTBOUND/DEFAULT, source cell, class, insured)
  with homes, basis, loan sums, owed carrying costs, age; the unit owner charges struck for the next
  settlement (tax, common fee, owner costs per home of each class); the month's flows.
- **The common account is RES4's per-recipe account, extended** ★: its share s is the non-RE titles' weight
  share of the recipe cohort (set, up or down, at each closing), its due is s x (facility carry + the homes'
  common budget), its receipts the common share of bay rents plus owners' fees; it pays Real Estate the
  cost it recovers, an unpaid fee is a receivable and the unrecovered cost the call due. WHY: section 6.1's
  one call, "total owner fees = max(0, shared budget + management - parking receipts)"; two accounts would
  bill the same roof twice or let the parking surplus sit apart from the call it must reduce.
- **Real Estate stays the operator** ★ of the whole residential stock: it still places every repair order,
  pays the staff and the utilities (physical work, materials and utility demand unchanged); owners reimburse
  it at cost (markup 0), private costs by their owner-cost bill and common costs through the account.
  Property tax is the exception: one assessed asset, one payer: each title pays its own (1 - phi) home share
  directly to the treasury and Real Estate's assessed value excludes the households' share.
- **Bank**: a household mortgage book apart from the card book and the bond book (BPM1's): insured at
  RISK_INSURED_MORTGAGE (0), uninsured at a new 0.35; rate = funds transfer price at 60 months + running
  cost + capital charge (+ expected loss uninsured only); lending, payments, write-offs, insurance claims;
  in HeldBooks.

### The month

1. **Household settlement** (updateHouseholdAccounts, before Motoring): owners pay, as fixed bills, the bills
   of their opening positions: the mortgage annuity, and per home the struck tax, common fee and owner costs
   (+ a cure share of arrears). Renters pay rent on their leases as before. The owners' share of a cell's
   unfunded hole (min(owner bills, unfunded x owners)) is unpaid: it becomes arrears on the positions
   (mortgage, fee, tax, cost receivables), not cash received, and leaves the "Unfunded" fault line.
   The receipts post to the bank, the treasury, the common accounts and Real Estate in syncHouseholdAccounts.
2. **The home market** (one step, after motoring.month, before luxury, startOfMonthUpdate):
   a. this month's estate/outbound positions become seller cohorts (titles HOUSEHOLD -> ESTATE/OUTBOUND,
      vacated); arrears default at DEFAULT_RATE into DEFAULT cohorts (the household rents and is shut out);
   b. seller cohorts accrue their carrying costs as owed;
   c. quote: V_L per class = 12 x NOI / cap, NOI = rent x occupancy - operating carry (no debt), cap =
      neutral cap + PASS x (insured rate - its neutral); RE lists vacant and occupied (tenant) quantities
      at a pace when the quote is above V_L; seller cohorts list at the quote;
   d. buyers per renting cell: BUY_PACE x (wanted share by stage x households - owners), split by tenancy;
      regions x masks; a tenant group may buy its own class's occupied listing, anyone a vacant suitable one;
      rounds of pro-rata rationing; bank room and seller funding cap the closings;
   e. closing: titles and occupancy move once (inventory transfer/occupy), leases released, down payment +
      closing tax from cell savings, the bank advances the loan (premium financed, to the treasury), seller
      proceeds repay the released debt first, gain/loss realized; seller cohorts' claims paid in priority
      (tax, loan, fees, costs), shortfall insured -> treasury claim / uninsured -> bank write-off, net to the
      beneficiary (estate heirs, abroad, the defaulting cell);
   f. Real Estate buys seller cohorts' listings below V_L with spare cash;
   g. trades update last trade/quantity/value/stale; the quote moves toward demand/listings, sticky;
   h. strike next month's unit charges from the closing positions.
3. **The renters' clearing** (simulateMonth, unchanged place): demand counts renting households only (owners
   excluded) and budgets exclude owner bills; owners count as housed; owners' cars lease bays like renters'.
   No trade in the engine; the load rebuilds only.

### Constants (game policy and ★ calibration)

Policy (brief): 5% minimum down; insured under 20% down, CMHC premium by LTV (2.80/3.10/4.00% above 80%);
GDS 39%, TDS 44% at contract + 2 points, no floor; 50% of the common fee in GDS, 100% in the cash test.
★ estimates: 30-year amortization (every HO1 buyer is a first buyer); 5-year term, a sixtieth renewing a
month; closing tax 1.5% to the treasury; income sigma 0.35 inside a cell; wanted share young .36,
established .68, retired .80; BUY_PACE a third of the gap a year; SELL_PACE 0.4% of RE's class stock a month
at a 10% gap; PASS 0.4; quote lag 12 months; cure 8% a month; default 1/9 of homes behind a month; 70/30
private/common apartment repairs.

## Calibration against reality (checked 2026-11-29; values cited as facts, pages not shipped)

- **CMHC premiums** by LTV: 0.60 / 1.70 / 2.40 / 2.80 / 3.10 / 4.00% to 65 / 75 / 80 / 85 / 90 / 95%; financed
  ("may be added to the insured loan amount"); +0.20% past 25 years' amortization. Insurance is required
  above 80% LTV at federally regulated lenders (Bank Act s.418). cmhc-schl.gc.ca premium information;
  laws-lois.justice.gc.ca/eng/acts/b-1.01/section-418.html. HO1 takes all of it (`HomeLoan.PREMIUMS`,
  `AMORTIZATION_SURCHARGE`).
- **Down payment**: 5% of the first $500k, 10% above, 20% at $1.5M (Finance, 2024-12-15). Game policy keeps
  one 5% minimum (C2: the game has its own price level), as the brief says.
- **Stress test**: the greater of contract + 2 points or 5.25% (OSFI, minimum qualifying rate). Game policy:
  + 2 points, no nominal floor (C2).
- **GDS/TDS**: 39% / 44%; GDS = principal, interest, taxes, heat, and 50% of condo fees (in GDS and TDS),
  computed at the qualifying rate on the loan including the financed premium (CMHC, calculating GDS/TDS).
  HO1: the stressed payment is on the face including the premium; heat counts for a house; an apartment's
  heat is inside its fee and is not added again.
- **Amortization**: 25 years insured, 30 for first-time buyers and new builds since 2024-12-15 (FCAC);
  uninsured: the lender's, 30 common. Every HO1 buyer is a first buyer (no owner buys again before HO2): 360.
- **Term**: five-year fixed is the largest product, about 40% (BoC SAN 2025-21), renewed at the then rate.
  HO1: a sixtieth of each position renews at the day's rate each month (the credit study's rule).
- **Land transfer tax**: Ontario about 1.5% at $700k, BC about 1.8% at $1M (ontario.ca, gov.bc.ca).
  HO1: `CLOSING_TAX` 1.5% of the price to the treasury.
- **Principal residence**: gains exempt (CRA). The game taxes no home gain; HO1 adds no tax and no exemption.
- **Risk weights**: OSFI CAR 2027 ch. 4 Table 10, uninsured residential by LTV 20-50%; 35% at 70-80%, the
  band a 20%-down buyer starts in; CMHC-insured take the Crown's 0%. HO1: `RISK_UNINSURED_MORTGAGE` .35,
  insured at the existing `RISK_INSURED_MORTGAGE` 0.
- **Condominium common expenses**: each unit's declared proportionate share; reserves through the fee;
  unpaid fees a lien/receivable of the corporation, recovered from a sale; each unit assessed and taxed to
  its owner (Condo Authority of Ontario; MPAC). HO1: fixed weights, receivables, tax per title.
- **Resale clearing**: list prices adjust slowly, sellers facing a loss ask more and sell less often, time
  on market lengthens after declines, withdrawals are part of delistings (Genesove-Mayer QJE 2001; Anenberg
  FEDS 2012-48; Anenberg-Laufer FEDS 2014-16). HO1: asks are posted, only funded matches trade, an unsold
  month is a no-trade month with a stale last price, the quote is sticky.
- **Arrears**: 90+ days 0.29-0.31% (CBA, 2026); Ontario power of sale, BC judicial sale; CMHC pays the
  lender's insured loss; mortgages are recourse. HO1: arrears -> default -> the lender's sale, the
  insured shortfall claimed from the treasury, the uninsured written off by the bank (no recourse modelled,
  recorded as a limitation).

## Built so far (kept current; what the wiring slice owes is listed)

- 8de59a7e2 HomeLoan + HomeMarketCheck 1-7. 4c8c106a5 owner positions as household stocks (8-12).
  d855a6da2 the bank's home book (13). f358ea976 merge of 0.9.226 (ASH2). Slice 4a: Real Estate's side (14).
- ★ The home mortgages sit INSIDE the bank's householdBook (as the landlords' insured mortgages sit inside
  sectorBook), parts apart (setHomeMortgageBook); no Bank.Book constant (ui/BankScreen.bookName switches
  exhaustively; UX2 owns ui/), so the FAMILIES weight row's term factor reads the mix (< 1) until a UI batch
  gives the homes a row. homeLendingRoom: funding room; uninsured also capital room / .35 and
  settledProjectHeadroom (the desk's own growth room); insured leverageHeadroom while leverage binds.
- Finding: the .35 weight never reaches the price: capitalPerDollar floors at the leverage target (0.375 x
  capitalTarget), so insured and uninsured capital charges are equal; the uninsured premium is HOME_LOSS_RATE.
- Bank merge points with BPM1: HeldBooks (two components appended, old constructor kept); monthLinesToSave
  66 -> 70 entries (windowOwedCost's restore v[i] -> v[i++]).
- Real Estate (4a): EconomyManager.CarryParts/housingCarryParts (housingCarry bit-identical);
  setHomesHeldElsewhere(share) takes the share off Real Estate's roll (getAssessedValue, propertyTaxUnder) and
  its sheet (pushBalanceSheetInputs, valuedAt, valuedByClass); left alone: housingCarry, the build hurdle, the
  physical-stock readers. BDM.prepayMortgages + EconomyManager.prepayMortgagesFromCash; RealEstate.homesSold
  (capacity, debt before, after) rebases ownedCapacity and strandedDebtShare after a transfer and prepayment.
- Wiring owes: setHomesHeldElsewhere at construction and after every load/world rebuild (not saved); the
  no-financial-demolition switch made unconditional (brief 10) and HousingMarketCheck's "normal retirement
  eligibility permits this vacant form" (:991) restated to the brief's law; RealEstate's rent-floor carry
  (:443) still counts maintenance and payroll on every home: scale to Real Estate's own share; MoneyAudit
  reads the bank's homeLent/homeRepaid/homeInterest/homeWrittenOff (not in lentToHouseholds/repaidBy...;
  takeHomeMortgage's interest IS in interestFromHouseholds); load path calls restoreHomePositions (null for
  an old save).

## The HomeMarket, as built to (the slices' spec; ★ = my call)

Classes are HousingInventory keys k = (recipe r, dwelling d). Per template of r, P = housingCarryParts(t) (one
structure, monthly); phi = Parking.capital(form, structure, land).phi (the let parking's share; 0 with none);
w_d = d.costWeight / recipe.costWeight (one home's share of one structure). A recipe is COMMON (strata) iff it
has more than one home per structure ★; else freehold.
- Unit charges per home (struck at step h for the next settlement): tax_k = (1-phi) w_d P.tax (to the treasury:
  propertyTaxOnHomesHeldElsewhere's per-home part); common recipe: fee_k = (1-phi) w_d (COMMON_REPAIR P.repairs +
  P.payroll + P.power + P.water) + the recipe's call share (below), ownerCost_k = (1-phi) w_d (1 - COMMON_REPAIR)
  P.repairs, heat 0 (inside the fee); freehold: fee 0, ownerCost_k = (1-phi) w_d (P.repairs + P.payroll +
  P.power + P.water), heat (1-phi) w_d P.power (counted in GDS, already in ownerCost for cash). COMMON_REPAIR .3.
  Parking a household leases is billed by Parking as for renters (owners are demand rows with zero rent).
- The homes held elsewhere (EconomyManager.setHomesHeldElsewhere): share_t = (1-phi) x sum_d owned_nonRE(k) x
  d.costWeight / (structures x recipe.costWeight), from the inventory, live (not saved). The parking facility
  stays on Real Estate's roll and books; its common share is RES4's (transferToCommon), billed by settleCommon ★.
- The common account per common recipe: s_r = the non-RE titles' weight share (sum owned_nonRE x costWeight /
  structures x recipe.costWeight), fixed weights, RE's unsold included in the denominator; due_r = s_r x the
  recipe's homes' common budget (all standing structures: sum of fee parts without the call). Paid from the
  account's cash after drawing the RES4 pool's commonCash first (the parking surplus reduces the call); short
  -> callDue_r (owed to RE). Fees billed = due_r + callDue_r - cash available, >= 0, per home by w_d. Unpaid
  fees are receivables on the positions (owedFee) and in the account. RE paid at cost (markup 0, reserve 0)
  through bookUpkeepSold (management revenue = the cost it recovers, not profit). RE stays manager; HO1 has no
  successor manager, so none is ever replaced (recorded).
- V_L per class (monthly): NOI = ask_k x occ_k - opCarry_k, ask_k the rental ask (HousingMarket class state),
  occ_k RE's occupied/owned for the class (1 with none owned), opCarry_k = (1-phi) w_d P.total() (no debt);
  cap_k = max(MIN_CAP, max(MIN_CAP, 12 (normalAsk_k - opCarry_k) / capital_k) + PASS (insured rate(policy) -
  insured rate(neutral))), normalAsk_k = max(capital_k LANDLORD_YIELD / 12, opCarry_k (1 + BUILD_MARGIN))
  (HousingMarket's anchor and its unbuilt quote's floor), capital_k = the title's capital per home (home capital
  + its included parking share); V_L = 12 NOI / cap_k. At the NORMAL ask, full occupancy and the neutral rate,
  V_L = capital_k whatever the carry (restated in 4b2; the outer MIN_CAP guard is mine ★, so a cheap policy
  rate never takes the cap under the floor). Where even the normal net rent yields under MIN_CAP (a carry of
  about .038 to .061 of the capital a year at BUILD_MARGIN .33) the floor binds and V_L < capital_k. PASS .4,
  MIN_CAP .02 ★.
- The quote q_k (ordinary price per home, saved): starts at capital_k; each month q += (leans(q, V_L, x) - q) /
  QUOTE_LAG. x = pressure() = clamp((wanted - offered) / max(wanted, offered, SELL_PACE x the class's homes), -1,
  1): the floor is a normal month's turnover, so a few waiting estates in a class of a thousand do not sink its
  price. leans() = base (1 + EPS x), base = q at or over V_L, and q + (V_L - q)(1 - |x|) under it (restated in
  4e). WHY: the first law took RE's potential pace as supply when nothing was offered, so a class with no
  buyers fell 4% a month to 0 (the probe: quote 0, stale 108 to 288), and nothing at 0 is ever listed or
  wanted again: in a twin run from one saved state the market sold nothing in 60 months. The shadow offers
  (search()) are the other half: a class RE holds and does not list is weighed at max(q, reserve) with nothing to
  sell, so funded demand for it is read (wanted) and the quote rises until RE lists. EPS .5, QUOTE_LAG 12 ★.
- Listings: RE lists, when q_k > its reserve, vacant and occupied each up to SELL_PACE x its class stock x min(1,
  (q_k / reserve - 1) / SELL_GAP), at q_k; an occupied listing sells only to its sitting tenants. The reserve
  (restated 2026-12-01, HO1-G's mend; it was V_L) is V_L at the year's mean of the class's empty homes, or what
  another home costs (Info.title()) if that is more: the whole difference up to NATURAL_VACANCY empty, none at
  twice it. ClassRow.empty, saved, is the mean (VACANCY_LAG 12). Seller cohorts
  list everything at q_k x max(COHORT_FLOOR, 1 - COHORT_CUT x age). SELL_PACE .004, SELL_GAP .1, COHORT_CUT
  .01, COHORT_FLOOR .8 ★. No RE bid on its own listings. RE buys cohort listings priced below V_L with spare
  cash (its cash above three months of its operating outgoings ★), titles to REAL_ESTATE, vacant.
- Seller cohorts (saved): kind ESTATE / OUTBOUND / DEFAULT, source cell (null outbound), key, insured, homes,
  basis, balance, rateWeight, payment, owedLoan, owedFee, owedTax, owedCost, age. Titles: ESTATE ->
  Owner.ESTATE; OUTBOUND and DEFAULT -> Owner.OUTBOUND (vacated). Each month: interest balance x rbar / 12 into
  owedLoan, unit charges x homes into owedTax/owedFee/owedCost, age + 1. A sale's proceeds pay in priority:
  tax (treasury), loan (bank: principal = balance share, interest = owedLoan share), fees (common account),
  costs (RE); shortfall on the loan: insured -> the treasury pays the bank's claim (MORTGAGE_INSURANCE_CLAIMS),
  uninsured -> bank.writeOffHomeMortgages; other shortfalls written off by their creditor; the net: ESTATE ->
  HouseholdBalance.receiveEstateCash(cell), OUTBOUND -> leaves the city (a declared line), DEFAULT ->
  receiveCash(cell).
- Buyers: per renting cell (working and retired; not students, orphans, prisoners, the unemployed): wanted
  share young .36, established .68, retired .80 ★; gap = max(0, wanted x households - owner households);
  seekers = BUY_PACE / 12 x gap (BUY_PACE 1/3 ★), split by the cell's leases by class (tenancy groups) plus the
  unhoused; per group a HomeLoan.Buyer (gross, take-home, essentials, other debt per household; savings mean =
  the cell's savings per household, sigma CellSpread.SAVINGS_SIGMA; income sigma HomeLoan.INCOME_SIGMA); offers
  = suitable listed classes (HousingChoice.suitable) at their asks, a tenant group also its own occupied
  listing; HomeLoan.regions -> requests (choices in HousingChoice.score order) -> HomeLoan.allocate over the
  listed quantities; then the bank's homeLendingRoom (insured / uninsured) and RE's funding (released debt <=
  proceeds + spare cash) scale closings down pro rata. A region buys at its tier's down payment (insured below
  20%).
- Closing (once per match): inventory transfer to HOUSEHOLD, occupied; the buyers' leases released (the
  renters' clearing rebuilds leases next); cash = down + CLOSING_TAX x price from savings (addHomes); loan =
  base + premium: bank.lendHomeMortgage(loan), the premium to the treasury, base + down to the seller; the
  position: homes q, basis q x price, balance loan, rateWeight rate x loan, the loan on the month's contract (HomeContracts.open()). RE as
  seller: receives the price, prepays the sold homes' share of its housing mortgages first
  (prepayMortgagesFromCash), homesSold(...), gain = price - the sold share's book value (a recorded figure, not
  revenue: retirement proceeds set the precedent). Trades: lastTrade, tradeQuantity, tradeValue, stale = 0;
  no trade: stale + 1, last price kept.
- Owner bills (the household settlement, opening positions): per position, rbar = rateWeight / balance, payment the
  position's own (REV-HO1 1; HomeLoan.months(balance, rbar, payment) at a renewal only), interest = balance rbar / 12,
  principal = payment - interest; + homes x (tax_k + fee_k + ownerCost_k); + CURE x each owed amount. Paid:
  the bank takeHomeMortgage(principal, interest), the treasury the tax, the accounts the fees, RE the costs.
  Unpaid = min(owner bills, the cell's unfunded x owners share): pro rata into owedLoan/owedFee/owedTax/
  owedCost, not booked to the recipients, out of the Unfunded line; behind += homes x unpaid / bill (<= homes),
  and falls in proportion as the owed is cured. After payment: balance -= principal; a 1/TERM of the balance
  renews at the day's rate. DEFAULT_RATE 1/9 of behind a month -> takeDefaults. CURE .08 ★.
- HomeMarket (4b1, ded150301), held by RealEstate beside housingMarket and parking; Game.receiveHomeMarketCash
  (the treasury's receipt, journalled), Parking.setCommonShare (up or down) and drawCommon;
  RealEstate.setHeldElsewhereCapacity (from repriceHousingCosts) scales the rent floor's maintenance and payroll
  to Real Estate's own share. ★ calls: leases are not released at a closing (the renters' clearing rebuilds
  them); on a cohort sale interest is paid before principal and only the principal shortfall is claimed
  (insured) or written off (uninsured), unpaid interest a loss of the bank's other; the account's due covers
  the homes' common budget only (RES4's callDue stays RES4's); capital_k = ClassState.capital; spare cash = cash
  less three months of Real Estate's own-home carry; released debt = the sold places' share of principal,
  capped at the mortgages, a sale refused if it exceeds proceeds plus spare; a freehold recipe has no account.
- Found: at live wages and utility prices every class's cap clamped at MIN_CAP (carry over the gross yield):
  the cap is restated in 4b2 to the class's normal NOI, so V_L = capital at the normal ask whatever the carry
  (HomeMarketCheck 16 asserts it on the lean fixture and on live wages and utilities: 31 of 32 classes; the one
  in the MIN_CAP band keeps 12 NOI / MIN_CAP).
- 4b2 (the buyers): householdBuyers = search(game, listings, searches(game)). searches() reads each working and
  retired cell (WANT_YOUNG .36, WANT_ESTABLISHED .68, WANT_RETIRED .80, BUY_PACE 1/3 ★; seekers = BUY_PACE / 12
  x max(0, want x households - owners x households) x (1 - shutOut)), split by the cell's current leases by class
  and the unhoused, normalised to max(households, leased) so a stale lease book cannot over-count. The mean
  household ★: take-home = disposable(); gross = it x the row's (wages + pensions) / row disposable (1 when the
  row has no books); essentials = subsistence() + the fixed bills the settlement took before the rent (take-home
  - afterFixed - the cell's rent), which already holds the fees, account fee, card interest and minimum and the
  student loan; other debt = minimumDue() + the student loan's interest and instalment. The Demand is the
  renters' own (demandOf), its budget take-home less essentials. search(): the kernel is struck at the UNINSURED
  rate (it takes one rate; qualifying at the dearer one qualifies at the insured one) ★; offers are the suitable
  listings at their price, the class's struck charges and Parking.quote(cars, 1 household a door), the class's
  rental ask the offer's rent in the score ★; choices in score order, ties the cheaper then the tenant's own;
  (since AP11 one request a set of homes a cell can afford, its tenancies' own beside the twelve: below) one allocate over every cell's requests; rows merged by (listing, cell, tier). Funded demand that every
  choice ran out of is added to the first choice's class (ClassRow.wanted) so the quote can rise ★.
- 4c must exclude (the renters' clearing, Game.clearTypedHousing): a closing releases no lease, so the owners of
  a cell (owners() x households(), HousingResources.owners()) must come off its demand count and budgets and its
  incumbent leases must shrink with the count: a tenant who bought another class's vacant home leaves its old
  rental anonymously (pro rata over the cell's classes, not the one it left); until then the groups are shares
  of the cell's leases and not counts, so a stale book cannot over-count.
- Wiring owes (4c, besides the above): month(game) after motoring; settleCommon(game, feesByRecipe) at the
  household settlement; DataSave/HistorySave/SaveFileCheck for HomeMarket.Snapshot (flows a Map<String,Double>);
  MoneyAudit lines from paidToTreasury(), insuranceClaimed(), leftTheCity(), the flow(...) names,
  accountCash(), the prepaid debt; a cohort's cost claims to Real Estate through bookUpkeepSold as the owners'
  costs are (4b1 put them straight to cash); the positions and the titles must agree (takeIn clamps).
- 4c1 (wiring): owner bills as fixed bills in the settlement (HouseholdBalance: OwnerLine, payOwnerBills), the
  charge and rate providers set in Game.syncHouseholdAccounts before advanceMonth, the postings after
  Parking.settleCommon, homeMarket.month after motoring.month, setHomesHeldElsewhere once in buildWorld, deposit
  interest to the accounts (creditInterest), getSectorDeposits. Audit lines: + bank HomeMortgagePrincipal,
  + treasury HomePropertyTax, + RE HomeFees, + RE HomeCosts, + households HomeDownPayments, + treasury
  HomeClosingTax, - households HomeSaleProceeds / HomeProceedsLeft, - bank HomeSaleInterest; RE's pool +
  accountCash(). takeIn clamps to the holding's vacant homes (it had aborted the month on a title gap of 1e-5).
- Mend (after 4c1): allocate made sparse and the consideration set capped (it ran out of memory on the
  catalogue city: requests x listings dense); behind ramps toward homes x unpaid share over ARREARS_MONTHS 3
  (the additive form defaulted most of a one-month miss); ParkingCheck's fixtures take an owner-free market.
- Mend (4c1-mend) done: allocate sparse (bit-identical to dense, asserted in section 7), MAX_CONSIDERED 12
  (top by score, the cheapest affordable always in), TAIL .001 drops offers no household could ever afford,
  listings of one class and price are one offer; behind ramps (ARREARS_MONTHS 3). Measured live: 10,383
  requests, at most 175 regions and 10 offers per group. HomeMarket.startsBuying (static, test fixtures only:
  ParkingCheck's, HousingCheck's landlords fixture) keeps a fixture owner-free; live default true.
- 4c2 (clearing, housed, parking, save) done: the renters' clearing needs no lease-shrinking code
  (HousingChoice.retainAndClear already scales a cell's leases to its demand count); HousingMarket.roomLeft
  counts the households' occupied titles (the migration gate, else owners' doors would not count as room);
  FamilyModel untouched (the renters-only demand count already leaves owners housed: where OX2 meets HO1 is
  acceptTypedHousing/roomLeft's readers only); an owner cohort is a Parking row "cell#own" with no rent;
  DataSave homeMarket + homePositions (owner month figures recomputed, not saved; captures cannot span a save:
  both in startOfMonthUpdate, asserted); no format bump: an old save without the keys loads as a city nobody
  owns a home in (tested by stripping the keys).
- To measure before the review: the monthly overhead with live buyers (HousingDoorCheck and a full SaveFileCheck
  hit the 1740 s timeout on the laptop under load; their baselines are not known yet).

## The first played figures, and what they showed (probe outside the repository, 2026-11-30)

- **Cost (4d, 4e).** A live month at 144 months cost 5,738 ms against 132 with the buyers off: closings were
  made one tiny purchase at a time against about 350 seller cohorts, each rebuilding the month's class facts.
  Now listings are LOTS (class x seller kind x stepped asking age: 0, 3, ... 21 months; COHORT_AGE_STEP,
  COHORT_AGE_CAP ★), the month's facts are struck once (MonthContext) and the closings are posted in
  aggregate (closeBatch; close() stays the primitive, and HomeMarketCheck 29 proves the two agree to the
  cent). 4e batched the estates' cash and moved the home stocks a block at a time. Kingston, months 204-240,
  same load, ms a month: buyers on 244, owners but no buying 188, buyers off 196 (on/off 1.24). What is left
  over 5% of a month is Household.bondFace, which the city without owners pays as well; HO1's own search is 4.9%.
- **The quote trap (4e).** See the quote's entry: a class without buyers decayed to 0 and never came back.
  A twin (one saved city, 60 months on and off) traded nothing at all before and trades after.
- **Played cities with the market on start faster and end elsewhere.** Same spot, same player, buying on
  against off, month 240: households Kingston 2,548/2,669, Halifax 1,931/5,934, Detroit 2,120/4,073, Lagos
  5,086/3,674, Lima 1,942/3,453, Osaka 1,977/4,695; by month 120: Perth 1,858/1,926, Toronto 1,836/1,417, Lagos
  1,725/1,918. WHY, traced on Detroit: (1) a sale frees Real Estate's own cash, and a builder's mortgage
  asks it for 15% down, so each dollar it keeps of a sale builds about 6.7 of homes: 8 to 17% more households
  by months 24 to 60. (2) The boom is inflation (Detroit 6.9% at month 60 against -2.9%), the advised rate
  rises (7.5% against 1.3%) and LongPlaytest's player moves it only at its looks, 6 to 120 months apart, so a
  rate set at the boom's top holds for years and the landlords' borrowing stops. (3) Real Estate ends with less
  debt and, over its target equity share, raises no new shares (Equity.raiseFor: 0 a month against 56 to 573),
  so the 15% down is what rations it. The same city played passively from one saved state is identical on and
  off until a home sells, and no leak: every audit line balances. T1/T2 of the ensemble is where it is judged.
- **Real Estate's statement** had no line for a home sale: its cash flow's "NOT ACCOUNTED FOR" was the
  proceeds less what it bought (0.5 to 24 a month). SectorMonth.homesSold/homesBought, "Homes sold" and "Homes
  bought" (4e, HomeMarketCheck 31). The gain on a sale is a HomeMarket flow, not in net income and not taxed, as
  the game taxes no business's gain on a building (salvage and retirement are not in income either): HO1 adds
  no exemption and no tax. It lands in the equity statement's "And the rest".
- **Cardinalities, save and load** (Detroit, month 360: 3,834 households, 217 owning, 0.71% of them behind; the
  brief's H/T/A/M/L). H 141 cells, 132 with homes. T 8 title rows over 2 classes in stock. A asking cohorts: 0 at
  the month read, about 700 a year into a no-trade period at a 17% contract rate (bounded by kind x cell x class x
  insured, whatever the counts are). M 528 position rows, 4 kinds. L accounts: 1. Most requests 4,766, regions 94
  a group, offerings 7 considered (12 real plus 3 unlisted at most). Memory 141 MB of heap; a save 557 ms, a load
  1,720 ms; the HomeMarket's JSON 250 KB and the positions' 200 KB (124 KB gzipped together, of a slot's 9.4 MB).
- **The same with the vintages** (REV-HO1 1; the mends on 0.9.236, Detroit, month 360): H 141 cells, 135 with homes; T 14 title rows over 4 classes; M
  4,098 position rows of 38 kinds (class x insured x the five-year term it closed in: 8 terms and PAID, so at most 18 a class, whatever the counts
  are), 528 of 4 kinds before; asking cohorts 0 at the month read, 1,426 settled by the last month's closings; L accounts 1; 5,874 requests at most, 61
  regions a group, 7 offerings. A month 318 ms (12 months; another town than the first reading's), heap 144 MB, a save 647 ms and a load 1,903 ms; the
  positions' JSON 1.85 MB, 496 KB gzipped with the HomeMarket's, of a slot's 9.5 MB.
- **The vintages against the contracts** (the second look's item 1: what the count of pools costs; target/Ho1Ms, LongPlaytest's 1900 probe city with the
  homes built as play builds them, thread CPU over the 60 months before each stop, laptop under six builders' load; before = 72976b1d1, after = the
  contracts on 0.9.237; the two towns part early, so read the rows with their households, in thousands):

  | month | | households | position rows / kinds | contracts | ms a month | homes' part | positions' JSON | a save |
  |---|---|---|---|---|---|---|---|---|
  | 362 | before | 899 | 12,440 / 156 | - | 400 | 47% | 4.8 MB | 726 ms |
  | 362 | after | 879 | 1,680 / 16 | 352 + 352 | 202 | 41% | 6.1 MB | 553 ms |
  | 1,203 | before | 2,040 | 26,026 / 274 | - | 1,228 | 60% | 10.3 MB | 1,371 ms |
  | 1,205 | after | 5,850 | 4,590 / 34 | 360 + 360 | 776 | 49% | 19.2 MB | 2,041 ms |
  | 2,405 | before | 19,089 | 51,150 / 392 | - | 2,667 | 64% | 19.9 MB | 2,558 ms |
  | 2,405 | after | 76,918 | 8,704 / 64 | 347 + 347 | 2,043 | 51% | 35.7 MB | 2,236 ms |

  The contracts cost the month less than the vintages did at every stop (a position is one array where it was up to eighteen rows), so no pool is merged.
  LongPlaytest on the box, 2,405 months: 1,359 s before (565 ms a month), 751 s after (312), each beside other checks (load 11 to 15). Half of a late
  month is still the homes' (51% at m2405): the search for a home is the largest part of it, the same before and after.
  The save: a row's loans are saved as one Base64 string of their doubles' bits (HouseholdBalance.Packed); one a line, as Gson pretty-prints an array,
  they were 24 MB of a 35 MB save at m913. Packed it is 8 bytes a loan and cannot be made smaller without giving up a bit: the doubles do not compress.
  8,704 rows of up to 360 is what was measured at m2405 (136 cells x 64 kinds), not the most: that is cells x 128 (HousingRecipe.MAX_CLASSES, 32, x
  insured x lost), 18,048 rows of 141 cells, whatever the counts are.
- **Three lookups made cheaper, bit for bit** (a profile of m1300's months: the homes' part was 3,636 of 5,329 samples, 1,431 of them plan() and 349 of
  5,080 the list of every class made again for one of them): HousingInventory.stock(Key) reads the one class; HomeLoan.regions() sorts its cuts in arrays and
  reads each cut's share once (Cuts); search() adds what a cell buys in a table in place of a map of records. A probe city's positions, households and
  cash at m63, 125, 204, 302 and 422 are the same to the bit as 194c779d5's, and 308,022 regions of 4,000 random cells; m422's month 199 ms to 170.
- **Integrated month.** Detroit m348-384, ms a month: on 544, owners not buying 214; HomeMarket.month is 28 of 937
  samples (3%). The 421 samples between are the map's (Gateways.run and EarthTerrain under CityMap.layRuns, the
  reconcile of a city that built more), not HO1's. Kingston m204-240: HomeMarket 4.9%.
- **Price and rate response** (one saved city at month 180, its policy rate then held where it was, a point higher and
  a point lower; each typed quote after 12 and 24 months against the held run; three cities). A point up moved the
  quotes by +1.5 to -10.1%: Toronto -2.5 to -10.1% at 12 months and -5.0 to -8.1% at 24, Perth -2.2 to -4.4%, Lagos
  +1.5 to -5.0%; a point down +0.2 to +14.5%. The lender's value V_L moved -4 to -11% and +5 to +12% in most
  classes; not where V_L is near nothing (Perth H240, 2.17 a unit, its rents barely over its costs) nor where the
  24 months' cities had parted (Toronto H240 +8.5%, Lagos H55 +4.4%), the same load but two histories. RES1's old
  -6.6% a point is inside the quotes' range. No-trade periods: Toronto's classes had been 4 months without a trade
  at 12 months (T100 under a point up, 25 months) and Lagos's a point up 8 and then 3: the quote moved with the
  rate and V_L, the last trade's price, volume and value stood, and only the staleness grew.

## The bounds on the search (★)

MAX_LOTS 4 (the cheapest lots a class considers), MAX_CONSIDERED 12 real homes for sale (the cheapest of Real
Estate's always kept) plus MAX_SHADOWS 3 unlisted classes: the region kernel's work is in the offers it sees, and an
unlisted class may not crowd a real home out. Persisted: none of it.

## Where HO1 meets other batches

- **OX2** (FamilyModel, arrivals' placement): HO1's owner carry is in the household flows' own move, beside the
  movers (carryHomes, one estate or outbound cohort a death or a departure); arrivals hold no home and are placed
  as today.
- **ASH4** and **ASH4-A** (HouseholdBalance.cushion): an owner's bill is a fixed bill with the fees of settle()
  (HO1's ownerDue inside feesDue), so Household.bills() and what the cushion reads (disposable, everyday) include
  it and leave the rent out: three months of an owner's cushion are struck on what it pays now.
- **BPM1, MKR1, UX2, KT2, HBS1, UX3, KTO1** are merged (0.9.227 to 0.9.229, 0.9.231 to 0.9.234); Bank.monthLines is intact with HO1's home lines.

## Saves

No bump: SAVE_FORMAT and OLDEST stay 67. Every field is new; an older save loads with no owners, no home market and
zero homesSold/homesBought, which is what it was, and its market starts selling next month.

## Review points

`HomeMarket.startsBuying` (a test hook, true in play); the owners' property tax reaches the city through
receiveHomeMarketCash, a line the books' audit carries and the budget since 2026-12-01 (below); an owner's arrears are not an eviction (HouseholdBalance,
the bills' comparison leaves ownerDue out).

## For the manual

Families buy homes. A household renting a home it can afford may buy it, or another of the city's, with a thirty-year
loan at a five-year rate (the insured premium financed with it where the down payment is under a fifth). The
landlords sell above what a lender values the home at, and buy back below it. A family that owns pays no rent: it
pays its share of the building's common costs, its property tax, its heat and its loan. A family that dies or leaves
sells, and the cash after the loan goes to its heirs or out of the city with it. Where no one will buy, the price
waits at the lender's value, then moves with what buyers ask and sellers hold.

## Held figures (AP5 to AP8)

HO1 writes none of what is held and reads none through a holder: the posts held for a pass (stacks, templates,
the sector groupings) and the labour figures, warranted(), abroad-of-order terms and the order books' known order do not read a
title, a loan, an owner's bill or a home's quote. Its market posts savings, tills, the bank's books and titles only.
What HO1 holds itself (AP11): HomeContracts' arrays of what a dollar stands at on each contract, struck by open(), advance(), free() and restore() (section 42 asks them
against a bare count after each); and a position's balance, rateWeight and payment, moved with its loans and struck every month: section 42 compares them with the loans'
after a purchase, a default, a move, a lent loan on a position with a unit and a strike. Each raise is red by mutation.

## The affected harnesses found two faults (2026-11-30, mended)

- **The bank's equity lost every loan in a seller cohort** (SectorStatementCheck 5, "its equity's parts are its equity": -2.86 at m245, 245 of 479
  months): the bank's book read the households' positions only, and a home an estate, a leaver or a default put up for sale carried its
  loan out of the books until it sold (a probe: up to 47 of equity unexplained at m240 of Toronto). The loan is owed until the home
  sells: Game.refreshBank() adds HomeMarket.cohortLoans(). HomeMarketCheck 32: 38 of 48 months had such loans, and without them every one
  of those months was out by the loans on them.
- **Sales tax on what the owners reimburse** (InvestCheck's "their sales tax, on an exempt rent, is nothing": 0.001). The owners' costs and the
  common account reach Real Estate as upkeep sold, which settleSalesTax() taxed as its other revenue: the reimbursement at cost would have been
  a loss on every dollar, on bills whose tax is already in the cost. A condominium's fees are exempt supplies (Excise Tax Act, Schedule V,
  Part I, section 13). Sector.reimbursedUpkeepIsExempt(), Real Estate's alone; the bays let stay taxable as RES4 left them.
- **SectorStatementCheck's "its buildings and land what it holds"** reads the physical stock by sector, and Real Estate's sheet is the homes it
  owns: restated to the stock less EconomyManager.homesHeldElsewhereValue() (HO1's one figure for what left the sheet).
- InvestCheck's fixture red ("the builders' wages have moved since founding...") and CarCheck's ("one household's money buys a car...") are main's (gate.txt).

## REV-HO1's eight (2026-11-30; read at f8441ad1e, all eight reproduced and mended)

Each mutation is the mend undone (or its part) in the source, the section run, the source put back.

1. **What each loan pays** (480fa7089). A position's payment was struck again every month from its average rate and average term, so a loan that joined
   changed what the others owed. Mended first by a payment of its own and a five-year vintage in the key, which still pooled the rates and the lives
   inside a vintage; the second look's item 1 replaced it (HomeContracts).
2. **The bank's room is one pool** (09ef2370e; section oneRoom). Insured and uninsured buyers were each rationed against the whole opening room,
   and closeBatch's cached room was never consumed. Bank.homeRoom() reads the limits once for a month's closings: funding is one pool both kinds draw
   on, the leverage requirement counts both alike, capital and the growth cap weigh the uninsured alone; the kinds are rationed together and what
   closes is consumed. Reds: no joint ration 3 (lent 136.329 against room 147.903); closeBatch reads the opening room at each ask 2 (246.505 lent of
   147.903); the bank does not count what it lent 3; the kinds apart (as reviewed) 7.
3. **A month is charged once** (955524c86; section aMonthOnce). payOwnerBills bills a home's month on its opening position and leaves what was not
   paid in its arrears; the default then became a cohort that accrued the same month again. Leavers and estates are taken in before the cohorts'
   accrual (their household left before its settlement) and defaults after it (intakeDefaults). Reds: defaults taken in before the accrual 1; leavers
   after it 2.
4. **The owners pay for the facility they own** (93f96d34c; section theFacilitysOwners, 20 checks). The common budget is now the homes' and the
   facility's carry; the pool's callDue is carried into the fee with the account's (carried()), and the settlement pays both, so a deficit with no
   bay let is billed and underwritten (the fee of the ratios and the cash test is the same one). Reds: the fee leaves the facility out 8 of 20
   (0.015514455 against 0.016267595); the pool's call is not billed 2; the settlement does not pay the pool's call 7.
5. **A title's capital is the whole project's** (93f96d34c; section aTitlesCapital, 20 checks). titleShare() = the home's own capital share and,
   held in common, its weight of the facility; the shares of a project add to 1; a sale releases that share of the loans and of the book, the quote
   opens on it, and after the last condominium's sale the facility stands on no balance sheet of Real Estate's. Rental capital still leaves separately
   let parking out (RES4's rent quote). Reds: the title leaves the facility out 9 of 20 (0.960968562 against 1); debt released by homes' capital
   alone 3; the quote opens without the facility 1.
6. **What a manager does is its sale** (93f96d34c; section theManagersService, 16 checks). Exempt: the owners' fee to their corporation (Excise
   Tax Act, Schedule V, Part I, s. 13, residential units: https://www.bakertilly.ca/insights/application-of-gst-hst-to-condominium-fees). An
   agent's disbursement is not its sale: CRA P-182R "Agency", "the reimbursement to the agent is not consideration for a supply and is not subject
   to GST/HST" (https://www.canada.ca/en/revenue-agency/services/forms-publications/publications/p-182r/agency.html), and its Example 1 is this
   case: a property manager is the owner's agent for insurance and utilities, its own overhead and expenses "are not incurred as agent of the
   landlord but on its own behalf", and its commission is a taxable supply. So: the builders', the utilities' and the treasury's bills Real Estate
   pays on for the owners pass to the dollar, each taxed where its supplier sold it; its own people's work (the staff in a home's upkeep, common or
   private) is a taxable sale, billed with the tax passed on (EconomyManager.managementBill()) and kept in the save (the pool's service,
   upkeepAsAgent). A tradesman's work for a freehold owner is the same staff's. Reds: all as agent (as reviewed) 7 of 16; all its own sale 6; the
   service billed without its tax 7; a call forgets whose work 2; private cost all its own sale 1; tax on everything 1.
7. **Every priced leg at its exact cost** (20a62d442; BondPremiumCheck 3). My restatement was wrong twice: in its range and in its cause. Traced at
   every purchase of the window: the households' 209 legs all sold at the month's own ratio (the ratio is struck before the settlement sells). The
   early lot was a BUSINESS's: one took 0.00473049 of the line at month 64's settle and sold it before month 65's ratio was struck
   (OutwardInvestment.sellPaper), at 1.011683781, month 64's. Both desks are now watched and a leg is kept as {the line's face, its seller's ratio
   standing at the sale}; the whole carries at what was held plus the sum of the legs' costs (1e-9, main's tolerance; 7.1e-15 seen), the legs are
   the whole of the lot, each was paid its face at its ratio (1e-12), and the fixture makes the early sale happen (the spread's sale between two
   ratios, 11.4k) and asserts it: two months have legs at two ratios and the month's ratio alone is 0.00326 astray. `gains, 0, 0` is main's again
   (exactly 0). Reds: the spread's leg booked midway to the day's ratio 1 (the reviewed range passed it); a business's leg 2e-5 a face off 1; no
   early sale 1 (the fixture); main's one-ratio line 1.
8. **A fire spares no house for its title** (dd4e0e127, 3e219fb3b; section homesBurn; HousingDoorCheck's fire is main's three in four of every class
   again). Game.homesDestroyed() -> HomeMarket.destroyed(): every holder's titles of the form fall in the share that burns; the city buys the plots at
   what it pays for ground handed back (retire()'s price), as far as its cash goes, each owner its title's share; the money pays a sale's order of
   claims; what is still owed the owner pays out of its savings. What neither reaches was the bank's loss and the owner was shut out of credit: the
   second look's item 3 replaced that. ★ What I took and why: the city has no fire insurer and an owner's costs carry no premium, so no one could pay
   a claim and the owner bears the structure (a lender here requires insurance: "lenders are required to ensure standard all-risk insurance is in
   place", CMHC, after Fort McMurray; the game has no such line yet, and HO1 invents neither the premium nor the insurer). Default insurance does not
   pay for the damage: CMHC's "does not provide coverage for force majeure events such as the wildfires"
   (https://beta.theglobeandmail.com/report-on-business/cmhc-doesnt-expect-to-backstop-major-losses-from-fort-mcmurray-blaze/article30048212/); a
   mortgagee's own claim on a policy is for its shortfall (Gowling WLG on Equitable Trust v. Portage La Prairie). Conserved: the audit and the
   people's books to the cent through a live village's fire. The harnesses' "ten houses go" (LongPlaytest, HousingDoorCheck, BondPremiumCheck,
   OrderDoorCheck, CreditCrunchCheck, MapCheck, PriceLevelCheck) take the same path, main's condition and main's number, where my first version took
   the landlords' own alone. Reds still of today's source: titles stay: the month throws (retire refused); the lots' money all Real Estate's 10;
   savings out of reach 11 (below); the fire takes what a demolition is ordered for 1; the fire spares owned homes (as reviewed) 21.

Also **PriceLevelCheck**'s kinds: a history series' kind (nominal or real) was read off its own values, halved or not, so a fund a city never opened,
all zeros, was "real" at one level and nominal at the other (--twin-played: the cities part at month 15 by rounding, as on main, and one of the eight
then never opens the fund). Read now on copies whose every entry is one, by HistorySave.redenominate() itself: stricter, and no value's.

**What the battery on the mends found besides** (5b52b755f, d47834b76):

9. **A row's remnant** (settleRemnants(); HomeMarketCheck 18, 8 more checks, and 33's titles). A row left with less than DUST homes was dropped with its
   titles and its loan, which the bank still booked: its equity's parts parted from its equity by 1e-5 k$ by month 360 (SectorStatementCheck's two reds).
   Once a month's closings are done, what a row has too little of to sell is Real Estate's at what the row asks, and the row is settled whole. (Settled
   inside the sale, as I first had it, a lot's later buyers met a smaller lot: section 29's two ways of closing parted by 1e-8 k$, 3 reds.) Money comes
   whole into a row, and a loan whose home has no title is written off as the bank's loss (nobody is left to owe it). The drift is -9.7e-11 now. Reds:
   the remnant dropped with its loan (as before) 5 of 57; its title stays the seller's 1; its price unpaid 3; the price not Real Estate's cash 1; a loan
   whose home has no title is nobody's 1 of 54; a title short by a rounding takes its share of the loan 1.
10. **HBS1's whole state** (0.9.232's SaveFileCheck, 4 reds): a used game that founds another city kept the home's charges, rate and month of the last;
    HouseholdBalance.reset() clears them. A founding month has no lender's terms.
11. **CreditCrunchCheck** (a played city, seed 13). Its cut to the doubling valve ends on single doors, each step the last door's own room, where it had
    stepped by the most any dwelling had taken and the check then measured by the least. Its other fixture: the second look's item 4.
12. **IssueCapCheck** (ASH4-A's, 0.9.236; 11 reds on the merge). Its sections 2 and 6 found the short sale in Ashbourne: four times the households' spare
    was more than every bid. Where families buy homes the landlords owe the bank less, and the bank's room for the city's paper (24,952k) is over that
    issue (20,083k): it clears at fair. The sale is now caused: an issue of four times the spare, the bank's room and the firms' idle cash, read before it
    is sold (pastEveryBid()); section 6's new lines are asked at it too (392 sales over par where the share in face costs more, where 9 were). No
    assertion changed. Reds: the cap read in face 8, the cap off 9.

## REV-HO1's second look (2026-11-30; read at 72976b1d1, the four reproduced and mended)

Findings 2, 3, 5, 6 and 7 of the first look stood mended. Each mutation below is the mend undone (or its part), the section run, the source put back.

1. **The cohort is the contract** (HomeContracts; HomeMarketCheck 39 rewritten, 41 checks; SaveFileCheck). The loans of one month, kind (insured or not),
   posted rate and amortization are one contract; nothing else is merged. A contract holds what a dollar first lent on it owes and pays, its rate in this
   term, the payments left of the term and of its life; a position holds the dollars first lent on each (`lent[]` by contract id), and its balance,
   interest and payment are their sums, restated whenever a contract moves. Every contract pays at once in advance(): principal off, one payment less;
   at month 60 of its term it meets the day's rate and its payment is struck once over the months it has left; its last payment is what it owes and that
   month's interest; the front of the list nobody carries is freed (free()). What an owner did not pay stands beside the contract (latePrincipal at the
   rate it was due at, owedLoan for the interest), so the contract's own schedule is never bent by it. Gone: the vintages, HomeLoan.months(), the
   sixtieth renewed a month, 758's 1% and 781's 18 months. Asserted: one loan alone to its 360th payment and no 361st; sixty loans of as many months and
   rates held together against each alone, the bill, the debt and the rate to 1e-12 every month and each contract to the bit; each repaid by the payment
   of its last month, not one before or after; a payment its own for all 60 months of a term, whatever the day's rate, and renewed at the 61st over the
   300 left; the bound (a century of monthly loans: 360 of a kind); save and restore, the refusals, a reform's unit. Reds (of 41): months merged 5 and a
   crash; posted rates merged 1; renewal a month early 5; renewal over the whole life 4; repaid a month early 8; the payment struck from averages: the
   section throws; contracts not freed 2; overdue principal forgiven 3; overdue interest's rate lost 2; ids not checked on a load 2 (0 until its line also
   swapped two); loans left behind by movers 9 of 37 (8 and 10). Equivalent: a level last payment in place of "what is owed" (the two agree to 1e-12).
2. **The shares follow the structures** (HousingInventory.onPhysicalChange(), HomeMarket.physicalChanged(); HomeMarketCheck 41, 35 checks). The common
   share was struck before a fire's structures were removed, and a completion or a demolition struck none. Now the inventory calls the market at the end
   of every physical change it records (a structure stands, is finished, retired, closed or lost: they all meet there), and a remnant's title moves it
   too. There is no conversion path (increaseQuantity() has no callers). Asserted on the account's share and the facility's, at once, at the next bill,
   the bays' receipts paid at it, and to the bit in the city that loads and its next bill, buying off: built standing, through the gates, demolished,
   burnt by half, a remnant. Reds (of 35): the hook off 10 (0.0228 against 0.0182 after one build); a remnant refreshes nothing 2.
3. **A borrower still owes after a fire** (HomeMarketCheck 40 restated, 96 checks; 8 to 10's LOST kind; SaveFileCheck burns a third of the owned houses).
   The lot and the owner's own savings pay a sale's order of claims; what they do not reach stays the owner's debt on no home: the same contracts, rates,
   months and payments, and what was behind (HomeKey.lost, HouseholdBalance.oweOnLost()). It is billed with the cell's other fixed bills, moves with its
   people, and leaves the city's books three ways only: paid; defaulted on through takeDefaults() at the game's own DEFAULT_RATE of those behind, the bank's
   loss that month and the shut-out the default's (no claim on the default insurer: there is no home to sell, CMHC's cover excludes the damage, and the
   insured's is against the borrower's default on the property); or its debtor left or died, an estate paying what its savings reach (ESTATES_PAID_ON_LOST)
   before the heirs. The fire itself shuts nobody out and writes nothing off but what a seller's row owes (its borrower is already gone). Reality: CMHC's
   FAQ, a borrower is "responsible for the payment of the shortfall"
   (https://www.cmhc-schl.gc.ca/consumers/home-buying/mortgage-loan-insurance-for-consumers/faqs-mortgage-loan-insurance); after a wildfire the borrower
   goes on owing (Fort McMurray: https://ratehub.ca/blog/the-impact-of-the-fort-mcmurray-fires-for-homeowners), a lender's relief is up to six months' deferral
   or capitalization, not forgiveness (Sagen, May 2025, https://www.sagen.ca/wp-content/uploads/2025/05/SGN-Natural-Disaster-Lender-Update_May-2025.ENG_.BDL_-1.pdf;
   the reviewer's: https://www.ibc.ca/stay-protected/severe-weather-centre/wildfire-season). Reds (of 96 unless
   said): the residual forgiven 1 of 16 and the rest never reached; shut out by the fire 1; the residual at its whole balance 7; savings not reached 11; a
   lost debt never defaults 6; an insured claim on it 2; the estate's cash not paid 1; the hole on owners only 3 and a crash; what is behind cured slowly
   for ever 2; the estate leaves nothing for it 4 of 37; the heirs paid as well 2 of 37.
4. **CreditCrunchCheck's order is caused** (fundTheTenants(); the known-reds row is out). The lender's own test passes it and the bank lacks the capital: the
   fixture watches for that order from the crunch's first month and, until it has been met, gives every household a month's take-home before each month
   (TENANT_MONTHS, 24, at most: HousingMarket funds a year's housing out of savings, so the bids, the planner's rent and the lender's rise with it). Main's
   line stays to the letter and a stricter one follows: what the lender passed of the order, the bank had no capital for. In f8714faa4's town (the one that
   was red: room for 466.7 households, no rent that paid a block) two months' take-home cause it at m153 (14 asked, the bank short, 7 built outright); in
   today's the first month asks and nothing is given. Reds: nothing given, in that town, 2 (the two lines alone); the bank never short of capital 11, both
   lines among them (after all 24 months); a lender that passes nothing 3: the stricter line and not main's.

**The third look** (at 5a1a5b8bd: SHIP, no P1; two P2 mended). What is owed on a home that is gone, an insured loan's too, weighs RISK_HOUSEHOLD in the
bank's book and not a mortgage's 35%: no property secures it (Game.refreshBank(), HouseholdBalance.lostHomeBalance(); section 40, 98 checks; at 35% 1
red, 110.4 against 225.8). A save whose contract owes with no payment left, or has payments left and owes nothing, is refused (HomeContracts.restore();
section 39, 44 checks; let in 2 red). The home search's cost is AP11, in this batch since (below).

Found while measuring item 1 (the figures are under "The first played figures"): **the save** held each loan on its own line, 24 MB of a 35 MB save at m913;
packed (Packed; HomeMarketCheck 39's two lines; mutated to a float a loan and no length read: 11 red). **BondPremiumCheck** met one red on 0.9.237's town:
the desk's purchase from the households "booked nothing" to exactly 0, where Bank.takePaperOntoTheBook() says nothing "beyond the rounding of the lines' sum"
(a face less its discount less its price, over several lines here): held to 1e-12 of what they raised; the premium booked as a loss, as before BPM1, is red
at -0.0917 of it and 27 other lines.

## The homes' part of a month made cheap (AP11; the orchestrator's mail of 2026-11-30, built 2026-12-01)

The bar: the homes' part at most 15% of a month at m362, m1205 and m2405 of the probe city (it was 41, 49 and 51%), and an AUTO2 run within 1.3 times main's.

**What it costs** (Ho1Full, thread CPU of a month, laptop; the whole probe city):

| month | before (ms, homes) | now (ms, homes) | rows, kinds | requests, sets |
|---|---|---|---|---|
| 362 (1,041 households) | 202, 41% | 73, 14.1% | 1,648, 16 | 1,465, 64 (was 10,000 and more) |
| 1,205 (3,163) | 776, 49% | 151, 14.7% | 3,904, 32 | 3,911, 143 |
| 2,405 (54,656) | 2,043, 51% | 262, 11.2% | 6,812, 56 | 4,366, 143 (was 349,000) |

By the clock (System.nanoTime round the outermost homes' method) 11.0-11.8, 10.5-12.1 and 9.0-10.9%. 2,400 months of it: 342 s. The search is no longer
the largest part of the homes' part: accrual, the moves, the closings and the sums are about a quarter each.

**Who searches.** 0.8-0.95% of households in a month (BUY_PACE 1/3 a year of the gap to the wanted share). In fact about 4% of homes change hands a year and
a buyer looks about ten weeks, at a median seven homes (National Association of Realtors, Profile of Home Buyers and Sellers; cited as facts): so about 1% of
households look in a month, and the law needs no stagger. None was built: a cell looks every month, MAX_CONSIDERED 12, MAX_SHADOWS 3, MAX_LOTS 4 and BUY_PACE as they were.

**Bit for bit** (167fd7ac4 against 175a1dcd4: digest 553f9cbaaa7a5d60 at m439 from the m363 state, both): the cell weighs the month's offers once for all its
groups (Door, Terms); a price's terms struck once; a region told by the offer it adds (Walk); a default one pass over its loans; what a dollar stands at on a
contract in arrays struck by whatever changes a contract (HomeContracts); an inventory write clears the class it wrote. Then, after the rest, digest
56dfd3e200af2a1c (m1240-1269 from the m1200 state) with and without: Parking's Grid, its carry and the owner's row worked out once a cell, and
HouseholdBalance.ownerCohorts() a running merge (Parking 5.7% of a month to 2.2%; main's 2.3%); and digest 16bb996e6d2213d8 (m1250-1285) with and without:
BondMarket.sellForCell folds each cell it touched once when it returns, as postHouseholds does (a fold a fill was 10% of a late HO1 month: the down payments
took the savings, so the owners' cells sell bonds in more months).

**What moves the trace** (REV-HO1-C's delta; the rest of the diff is the list above):
1. One request a SET of homes a cell can afford (HomeLoan.Reached), not one a tenancy and region: the tenancies' own homes are weighed beside the twelve
   (they could crowd a home anyone may take out of the twelve before) and shared as theirs alone (HomeLoan.share, Shared.own); those who found none are told
   to their first choice that is theirs to take. A cell's requests merged are its tenancies' apart (HomeMarketCheck 42, by listing and tier).
2. A position's balance, rate weight and payment are struck from its loans once a month (homeMonth, restateHomes) and moved in the loans' own shares between
   (moves, defaults, purchases). unit, balance, rateWeight and payment are saved, so a loaded city plays to the bit; a saved sum that is not its loans' is
   struck again from them (only a negative or non-finite one is refused).
3. HomeMarket settles a purchase to a relative 1e-12 (ROUNDING; it was to the last bit of an order of sums): a row sold but for a rounding is sold whole, and
   what its title has over the buyer's goes to Real Estate, as a remnant's does (Posting.rest; REV-HO1-C's P2-4).
4. takeIn and settleRemnants move a class's titles once, the rows of a kind together; closePurchases closes by place (listing, cell, tier) with the bank's
   room asked once a group of purchases.
5. The census quote sums two figures a cell for its owners' move and not a table of kinds (a quote reads no kind and bills no loan).
6. A default of less than HOME_DUST (1e-9 of a home) in a cell waits: 1,765 of 6,026 default flows a month at m1207 were under it, each a foreclosure and a sale.
7. Reached's sums run by set and not by region.

**AUTO2 beside main** (Ensemble AUTO2, seed k, both JVMs at once on the same loaded laptop; the box held an ensemble and a dry run): seed 0 1,105 s against 845 s (1.31: HO1's city is far bigger mid-run),
seed 1 1,617 against 1,355 (1.19; it was 1.48 at the search's own gain alone, 1,704 against 1,148), seed 2 1,097 against 1,029 (1.07): the three together 3,819 against
3,229, 1.18. Most of what is left is not the
homes': the homes' part of an AUTO2 city is 7.8% of it (6-12% by window). On one saved city (m1200, main's code beside HO1's, CPU ms a month over three
windows) 447/253/263 against 533/309/338: 1.19-1.28. The bond ledger is larger in HO1's city (bonds 104/127/143 against 111/140/167, held rows 12.3-19.3
thousand against 12.5-21.6: its households hold less cash and the city issues more), and the rows a month reads them by (Household.bondFace's TreeMap, the
housing census) are main's own cost, 14% and 11% of a late month.

**What proves it** (HomeMarketCheck 42, 1,427 checks in all): every cut of savings by every cut of income against the slow sum (240 cells), the sets' masses and their
down payments, a set far up the tail keeps its digits, the requests merged are the tenancies' apart by listing and tier, what nobody sold is told to the same
classes (both ways round: a home that is its tenants' alone and one they would all take first), a loaded city plays to the bit, the sums against the loans
(loans, a default, a move, two lives in one list), the contracts' four arrays (REV-HO1-C's P2-1 added `repays`) after everything that changes a contract, the sharing is the sharing (own homes),
the month by place is the month listing by listing, and a default under HOME_DUST waits and is taken when it adds up. ParkingCheck 7: the leases carried are
the rule's lease by lease (4,261 rows, 2,176 of owners); BondCheck: the waterfall's twins.
Mutations, 88 red of 93 (src mutated at its anchors, HomeMarketCheck, or ParkingCheck, HomeMarketCheck or BondCheck for the parts beside the homes; run on the
final tree 2026-12-01). Not red, and why: quote-captures (the quote's ledger is detached and dropped), cohorts-counted-twice (no cohort settles twice), work-not-copied
(the month's holdings are restruck by what closes), refused-closes and refused-all (a guard no ask reaches: the asks are capped at the same savings and owners).

**Parking and bonds' own mutations red:** Parking 10 (cell-stuck, cells or homes unsorted, held not merged, the carry's cell, names, sent, suffix and rest, the
owner's row, an empty lease kept), BondMarket 4 (a sale's seller not folded, no fold, a deferral left on, none), ownerCohorts 2.

## The merge of bundle C, and the two faults it showed (2026-12-01)

Merged batch/EDU2 (e44fda851: 0.9.243, EDU2, BKH1). The overlap's harnesses found two faults of HO1's and five fixtures.

**1. The owners' money was outside the budget** (TreasuryCheck, 222). What the owners paid (property tax, closing tax, premiums) and what the city's insurance
paid on their loans moved the treasury's cash and were on no line of NationalAccounts: the budget, the repayment limit, the fund's and the surplus-share
grant's reading and the tax lines read a city that did not take them. Now each is journalled where the cash moves (Game.receiveHomeMarketCash(),
payHomeClaims(); TreasuryJournal's home labels) and the budget's lines are struck from those entries at the bottom of the month, beside HT1's, before the
strike (Game.strikeHomeLines(), NationalAccounts.setHomeLines()): one figure, press to press, so a demolition between two presses is in the month the bridge
measures. The labels are the budget's, so the cash bridge does not count them again (TreasuryJournal.budgetLine()). They join the lines they are: the property
tax (the closing tax too: the OECD's Revenue Statistics class taxes on transfers, 4400, under taxes on property, 4000), the mortgage insurance premiums and
claims; each has a getter of its own. Nothing is counted twice: the landlords' property tax is what their own titles owe (EconomyManager.
propertyTaxOnHomesHeldElsewhere is out of it), the owners' is the bills' and the forced sales'. EARNED stays the tax take: the two taxes are steps of the
bridge from it (Game.getEarnedToBudget()), as the investment taxes are. Saved as four more slots of the government's block; an older save reads zero.
What moves: getTotalRevenue() and the readers of it (the central bank's repayment limit, revenue to GDP, the automatic builder's debt limit, the needs' taxes
raised), getPropertyTax() (the history's series, the Policy screen's figure), the cash surplus. HomeMarketCheck 26: the lines against what was paid, every month of 24,
off by 0.0; the bridge foots to 2e-10 and EARNED to 5e-13.

**2. A cell could hold more homes than households** (ScaleCheck: its save was refused, 1.017 homes a household in a cell of two or three). Homes move with
the people, and when households that own become one (two singles a couple, five a shared home) the homes do not: the cell ends with more than it can live in, and the
load's own rule (a home a household) refused the save. Now what a cell has over a home a household, once its people have moved, is sold for it (moveHomes()'s end;
HouseholdBalance.takeHomesSpare(); HomeMarket.Kind.SPARE): of every kind its share, its loans and arrears with it, the net to that cell's savings (NET_SPARE, in
the audit's HomeSaleProceeds), or what the price leaves short of them its sellers' to pay and owe (4 below). Two owners who set up house together sell one home; one kept to let is HO2's. What is owed on a home lost stays (no home goes with it).
HomeMarketCheck 43 and 18 (12 for the quote): the share of each kind, every field conserved with the three captures, a save read back, 1,000 times the households, a currency reform, a cell
under one sells none.

**What it comes to in a played city** (LongPlaytest's city, 2,400 months, at ba076aa31, closings a month): Real Estate's 0.447, 1.424 and 1.757 to months 360, 1,200
and 2,400, estates 0.018, 0.174 and 0.897, leavers 0.032, 0.731 and 3.332, defaults 0.082, 0.834 and 2.694, spare homes 0.000 in each: none was captured in any
structure. So the capture is the rule that keeps the save's, not a flow a city lives by: it was met in a cell of two or three households. Flatshares
(SHARED_ADULTS) held 0.026%, 0.039% and 0.0002% of the owned homes: 5 below.

**3. The fixtures.** BondPremiumCheck (the world's paper of the line sent home before the watch; a loaded bank's discount against the book's), MaterialsCheck 20
(the three towns' bank with room), ParkingCheck 18 (the owner's cell chosen after the facility is common), HomeMarketCheck 41 (the claims' fees in the account's cash), BondPremiumCheck 3
(where the world holds none of a line, only that is asked of it), FundCheck's two-holder fixture (holdTwoAndARescueBook()) (its desk holds 98.6% of Real Estate here; the households are handed what they lack). And
**DeathRecordCheck's layoff beside its twin**: not HO1's law. The evicted who leave the city leave their children behind (Unemployment.takeEvicted() into
PopulationCohorts.leave(), adults only, main's since 2026-09-11), so an eviction makes orphans whatever the family match does. HO1's towns stand in a slump at
month 60 (313 out of work, nobody hired for a year; this city pays no EI): both evicted 174 at month 72 (10.7 orphans at once), the closed town 60 more at 76. Section LD3 is the
layoff's, so both towns' out of work have a year's pay saved and the fixture asserts that nobody was evicted; the law is as it was (0.79 of the one allowed, with
a wave of 266 over the twin where it was 137). Those who leave when broke should take their children with them: **DRC1** (ship file, queued).
Why main's slump at the same month evicted nobody and HO1's 174 (the same town played on bundle C's classes and on HO1's, months 41-100): the dates of the
lay-offs, not the law, and not what those out of work have. HO1's town let 236 go at months 58-59 and hired nobody until 73; their claims ended at 70-71 (102, then
170 uninsured, about $13 a household saved), and 174 were evicted at 72. Main's town's 169 went at months 71-73, after nine months' hiring, so at 72 its 290 out
of work had their claims: one was uninsured. Its own claims ended at 83-84 (129, then 183 uninsured, about $13-18 a household, the same), and 208 were hired at
85, before the rent was missed. A slump that outlasts the claims evicts in either: main's town at month 42 had 102 without a home (HO1's 60).

**4. A spare home sold short of its debts** (REV-HO1-C's third look, a P1: it was at first the default's, so a household that set up house together had its
loan written off, the insurer's and the bank's loss, with money in the bank). Its owners are here and own nothing else, so the shortfall is theirs
(HomeMarket.soldShort()): their own savings pay first, no more than the cell's savings a household for the homes sold (SPARE_FROM_SAVINGS); the price and that pay the
lender in the order of every sale (tax, interest, principal, fees, costs); what is left is owed still, as on a home that is gone (HomeKey.lost, oweOnLost()): the
principal on the month's contract at the month's rate, the arrears arrears, and as many behind as sold if there are any (OWED_ON_SPARE). Nothing is claimed on the
treasury, written off or forgiven. Reality: the borrower answers for it. In most of Canada the lender or its insurer may pursue the difference
(https://money.ca/mortgages/homebuying/underwater-mortgage-canada-recourse-provinces); a seller who sells for less than the loan needs the lender's consent or pays
the difference (https://loanscanada.ca/mortgage/short-sales-and-your-credit/), and what is left is an unsecured debt
(https://www.hoyes.com/blog/walking-away-from-a-mortgage-in-canada/). The estate's, leaver's and default's sale is as it was.
A cell that has emptied since is paid or owes by its people (whereTheyAre(): the cell, else its row's cells by their grown-ups, as the census places them, else the
city's; a cell the city has not, as a save could name, goes by the city's, and no month stops; nobody: the old path). HomeMarketCheck 18 (five cases; the emptied
cell, its row's, the city's, an unknown key), 26 (a live sale short, the audit's line HomeSoldShort, the lines of the preview), 43.
*Simplifications, queued (HO1-S).* The shortfall is lent at the mortgage's rate (the insured one's if the loan was insured) over a full
amortization; a real lender charges an unsecured rate over a shorter term, and an insurer, not the bank, would bear its later default
(here the bank's loss; it is 0.000% of closings). What is owed on lost homes is split between the cells of single adults and the flats that carry them by the homes'
share (ownersAlone()), so while single adults own under one home each, a flat-dweller's debt on a lost home sits on those alone; the sum is conserved, per adult
would be fairer.

**5. A flatshare carries nobody's home** (REV-HO1-C's third look, a P1's other half). The cells {SINGLE_ADULT, SHARED_ADULTS} of one tier and stage are one
cell of single adults while there are flats (a flat is five of them): the flats' positions are blended into the alone cell before the census's change, by adult,
and after it those alone carry the homes up to one each (HOME_DUST's rule) and the flats the rest, as a share of a home is no title a five-person flat has
(HouseholdBalance.flatshares(), ownersAlone()). It was 0.026% of the owned homes, 0.039% and 0.0002% at the played city's months 360, 1,200 and 2,400, so it moves
little; it ends that a family tree's split put a home on five people who rent. In fact two or more unrelated people who share a home are 664 thousand
households, 4% of Canada's (Statistics Canada, 2021 census, https://www150.statcan.gc.ca/n1/daily-quotidien/220713/dq220713a-eng.htm); the share of them that rent
was not found, only that students in owned homes are mostly subtenants (https://www150.statcan.gc.ca/n1/pub/36-28-0001/2024012/article/00003-eng.htm).
HomeMarketCheck 43 (flatTown).

**6. The screens that disagreed** (the orchestrator's). Policy's property tax by payer has the owners of homes (PolicyPreview.TaxTake.owners), and the closing tax a
line, not a bill; Government's payers have the owners and the buyers, and the insurance box says whose premiums and claims are whose; the bank's
claims paid are the landlords' alone (its owners' are the home book's).

**7. What each mutant showed** (src mutated at its anchor, HomeMarketCheck; the first 16 at 1,356 checks, the next 42 at 1,418 of 29493a1fb).
- **the owners' money and the budget (HomeMarketCheck 26, the first sixteen at 1,356 checks; the last two with the preview)**: a line missing, doubled, of the wrong sign, off the budget, not saved, not redenominated, struck after the bridge, or left out of the preview; red forcedTaxDropped 2, propertyDropped 2, closingDropped 2, premiumsDropped 2, claimsSign 2, bridgeTwice 1, claimsUnjournalled 2, propertyNotInLine 2, premiumsNotInLine 2, claimsNotInLine 2, earnedNoProperty 1, earnedNoClosing 1, expensesNoClaims 1, revenueNoPremiums 1, revenueNoProperty 1, saveDrops 2, restoreKeeps 1, noReform 1, noReset 1, struckLate 2, previewNoOwners 1, previewLiveRate 1.
- **what is spare (18, 43)**: not captured, the keeper not cut to a home, a lost home taken, the quote keeping it, the wrong share, no reform, kept after it is taken, sent to the leavers, not taken in, unpaid, on the wrong line, out of the audit; red spareNotCaptured 7, blendSkipped 3, lostTaken 2, quoteKeeps 1, spareShare 6, spareNoReform 1, spareNotCleared 12, spareOutbound 0, spareNotTaken 0, spareUnpaid 4, spareWrongLine 3, auditNoSpare 4.
- **sold short (18, 26)**: the default's path, all the cell's savings, none, the rest forgiven, not lent, its arrears dropped, nobody behind, no lost home, the audit's line, their own money in the price; red spareAsDefault 18, shortAllSavings 4, shortNoSavings 7, shortForgiven 6, shortNotLent 7, shortArrearsDropped (green then, below), shortNotBehind 1, shortNoLost 3, shortAudit 2, shortOwnAsNet 3.
- **the people of an emptied cell (18)**: out of the city, the city's before its row's, the row's alone, by households and not by grown-ups; red emptiedOut 5, emptiedCity 4, emptiedRowOnly 1, emptiedByHouseholds 4.
- **flatshares (43)**: the flats carry, keep none, the alone carry all, half of them, the flats' own homes lost, twice, across tiers, the change of the wrong cells, the gain of the wrong cells; red flatsCarry 6, flatsKeepNone 5, flatsAllSingles 2, flatsHalf 4, flatsOwnHomesLost 8, flatsTwice 6, flatsAnyTier 10, flatsDelta 0, flatsGain 9.
- **green, 1 of 58: quoteCaptures** (equivalent: a quote's projected HouseholdBalance is dropped with its captures; `!quote` only avoids the work). **shortArrearsDropped was green at 1,418**: the price pays tax and interest before
  the principal, so a fixture whose arrears are under the price leaves none; HomeMarketCheck 18's fifth case (a tax in arrears past the price) makes it red (2 of 1,427). Those "0" are red by exception (a fixture's own throw).
- **whereTheyAre's unknown cell** (the delta's, at 1,427): unknownThrows (homeCell() as it was) and unknownNull (the row's pass with no cell) red by exception, unknownNobody red 1.

## The 80 (29493a1fb against EDU2's baseline, 2026-12-01)

docs/ensemble/HO1.md. **PASS, hard 10/10: M1 0, F1 0, 80 of 80 runs, pairing 64/64**, 21 of 26 criteria; every other one is information (EI1). 33.3 minutes on
the box; the time of a run, AUTO2's median, 412.2 s against 402.6 (1.02x), all 80 264.2 minutes against 254.5. What the owners' ledgers read is in the audit
(M1), a month at a time, in every run: no line of it was out.

| | HO1 | EDU2 | |
|---|---|---|---|
| AUTO2 T1 (40,000 people) | 16/16, m620 [505-1,135] | 16/16, m564 [489-611] | PASS, PASS |
| AUTO2 T2 | 6.56 M [0.63-10.1] | 7.92 M [5.19-9.93] | PASS (83%) |
| ZERO_SLACK T2 | 4.68 M | 5.60 M | PASS |
| ZERO_HOT T2 | 12,730 | 12,663 | PASS |
| SHOCK K2 | PASS | FAIL | |
| SHOCK T2 | 146,080 [8,582-427,667] | 263,777 | FAIL (info) |
| HIGH T2 | 69,975 | 137,766 | FAIL (info) |
| AUTO2 A1, inflation | 2.85% (11/16) | 2.96% | FAIL both |
| AUTO2 A2, longest spell over 10% | 18 [11-34] | 23 [14-33] | FAIL both |
| bank failures, all seeds: AUTO2, ZERO_SLACK, ZERO_HOT, SHOCK, HIGH | 63, 51, 18, 25, 24 | 35, 24, 12, 25, 24 | |

**The median city was behind EDU2's from 360 to 1,200**: AUTO2's medians are equal to month 240, then HO1's people are 81% of EDU2's at 360, 74% at 480 and 600, 57% at 720, 51% at 840, 44% at
1,200, 73% at 1,800, 83% at 2,400; output a head the same. It is not HO1's: "HO1-G settled" below.

**The timing bar** (the laptop, other builders running; the homes' part of a live month's wall). The probe's own path, 740 to 144,423 households: 10.2% at month 123, 11.7% at
361, 11.8% at 604, 12.8% at 905, 14.6% at 1,205, 11.3% at 1,505, 8.5% at 1,805, 9.9% at 2,105, 10.0% at 2,405; moves are about 26% of it and the search about 37%. A
tiny town (1,400 to 2,200 households) reads 12.2-17.8%: an absolute 10-20 ms on a short month. The 80's 1.02x is the same work inside whole runs.

## The 80 of the mend (eaf48f388 against 0.9.245's baseline, 2026-12-01)

docs/ensemble/HO1.md. **PASS, hard 10/10: M1 0, F1 0, 80 of 80 runs, pairing 64/64**, 21 of 25 criteria (H2 vacuous: no burst to stop); every other one is information (EI1). A run's
time, AUTO2's median, 399.4 s (EDU2 402.6, HO1's first 412.2), all 80 266.5 minutes (254.5, 264.2). The three draws beside each other:

| | HO1, the mend (eaf48f388) | HO1, the first (29493a1fb) | EDU2 (0.9.245) |
|---|---|---|---|
| AUTO2 T1 (40,000 people) | 16/16, m640 [512-751] | 16/16, m620 [505-1,135] | 16/16, m564 [489-611] |
| AUTO2 T2 | 6.26 M [3.56-8.52], PASS (79%) | 6.56 M [.63-10.1], PASS (83%) | 7.92 M [5.19-9.93] |
| ZERO_SLACK T2 | 4.23 M, PASS | 4.68 M, PASS | 5.60 M |
| ZERO_HOT T2 | 12,722, PASS | 12,730, PASS | 12,663 |
| SHOCK T2 | 126,544, FAIL (info) | 146,080, FAIL (info) | 263,777 |
| HIGH T2 | 55,514, FAIL (info) | 69,975, FAIL (info) | 137,766 |
| AUTO2 A1, inflation | 2.68% (13/16), PASS | 2.85% (11/16), FAIL | 2.96%, FAIL |
| AUTO2 A2, longest spell over 10% | 18 [12-35], FAIL | 18 [11-34], FAIL | 23 [14-33], FAIL |
| SHOCK K2 | PASS | PASS | FAIL |
| bank failures: AUTO2, ZERO_SLACK, ZERO_HOT, SHOCK, HIGH | 36, 28, 14, 25, 25 | 63, 51, 18, 25, 24 | 35, 24, 12, 25, 24 |
| AUTO2's median people over EDU2's, 360/480/600/720/960/1,200/1,800/2,400 | .87/.76/.68/.48/.40/.44/.74/.79 | .81/.74/.74/.58/.40/.44/.73/.83 | |
| ...and the cities' geometric mean, 240/360/480/600/720/960/1,200/2,400 | .96/.89/.73/.67/.52/.46/.49/.81 | .96/.85/.77/.64/.52/.45/.43/.73 | |

The mend moves none of it but the banks: they fail as often as EDU2's again (36 and 28 against 63 and 51; not shown to be the mend's, two draws). The lag against EDU2's 0-15 is the first draw's (.52
at 720 both times, t -4.0): HO1's 0-15 reads 70,162 at 720 and its 16-31 and 32-47 51,010 and 70,537, EDU2's 16-31 and 32-47 54,937 and 69,275, EDU2's 0-15 135,682. So HO1's three blocks and two of EDU2's are one
population and EDU2's 0-15 the odd one, which is what "HO1-G settled", 4, says, and "unexplained" stays its word. Past 720 nobody has a control.

## HO1-G settled (2026-12-01): not HO1's, and one defect found on the way

The orchestrator asked why the 80's median AUTO2 city had 44% of EDU2's people at month 1,200. All runs are AUTO2, the laptop's, to month 720 unless said (so 1,200 has no control of
its own); the laptop repeats the box's EDU2 bit for bit (seeds 13 and 14, 719 months). A sample's figure is the geometric mean of its cities' people.

1. **The three questions, HO1's 80 against EDU2's.** *Homes*: quote over cost at 480/720/960/1,200 is 1.04/1.44/.62/1.02, .99/.67/.50/.77 and .70/.58/.74/.91 in seeds 13, 14 and 1;
   Real Estate is bound by the lender's coverage test in both trees (.5-.8 of 1.1), its own money a head half of EDU2's; nobody is without a home (.2-.4% at most). *The treasury*: idle works
   months 48 against 20 by 240 and 85 against 34 by 420 (medians), the difference correlated -.4 to -.57 with the people's; but a debt limit of 600% makes it worse (.36/.32/.17 of
   EDU2 at 480/600/720, 3 seeds). *Jobs and wages*: unemployment about 0, 1% of posts vacant, real wages equal in both: not it.
2. **The switches** (to EDU2 at 480/600/720): HO1 .77/.64/.52 (16 seeds); no sale ever: EDU2 bit for bit; main's retirement law: HO1 bit for bit; sales stopped at 240
   .81/.68/.53 (16); sales only from 240 .70/.58/.47 (7); Real Estate's raise allowed from 420 .80/.70/.58 (8), the same switch in EDU2's tree 1.25 of EDU2; rents held from 240
   .81/.78/.60 (5), the same in EDU2's own tree .62/.57/.60 (5); no sale under cost .99/.82/.70 (5); the floor at cost, hard, .70/.54/.41 (16).
3. **What was wrong with the first reading.** The small samples were the seeds with the widest gap. HO1's sales begin at the first months, so by 240 a seed's city in the two trees is two
   cities (the log of people correlates .30/.17/.16/.21/.12 by seed at 240/480/600/720/960), and whatever is changed puts a seed picked for its gap back at its sample's mean: "no sale
   under cost" gave 1.8 of HO1 at 720 on five such seeds, and the floor .79 of HO1 on all sixteen. I reported the first as the cause at 12:39 and withdrew it at 13:00.
4. **Same block against same block, both trees** (geometric mean of people, the sd of the log, the median at 720; the mended tree is the branch from 78a225cf9, whose game is eaf48f388's):

| sample, 16 cities | 240 | 360 | 480 | 600 | 720 | median 720 |
|---|---|---|---|---|---|---|
| EDU2, seeds 0-15 (the baseline) | 5,883 (.21) | 9,243 (.30) | 22,053 (.38) | 50,999 (.24) | 135,682 (.42) | 139,042 |
| EDU2, 0-15, a dollar more in its treasury at month 12 | 5,969 (.23) | 8,827 (.28) | 20,079 (.37) | 44,959 (.36) | 110,601 (.55) | 112,741 |
| EDU2, 16-31 | 5,600 (.28) | 8,141 (.43) | 14,582 (.46) | 27,249 (.54) | 54,937 (.53) | 66,866 |
| EDU2, 32-47 | 5,550 (.18) | 6,681 (.23) | 13,324 (.45) | 26,829 (.60) | 69,275 (.79) | 76,881 |
| HO1 at 29493a1fb, 0-15 | 5,627 (.19) | 7,874 (.24) | 17,041 (.40) | 32,741 (.52) | 70,176 (.71) | 80,342 |
| HO1 mended, 16-31 | 5,182 (.25) | 7,633 (.47) | 15,555 (.57) | 25,241 (.76) | 51,010 (.92) | 46,440 |
| HO1 mended, 32-47 | 5,446 (.27) | 8,107 (.22) | 16,781 (.38) | 31,503 (.54) | 70,537 (.75) | 72,080 |

   **HO1 mended over EDU2, 32 against 32 on seeds 16-47: .95/1.07/1.16/1.04/.97 at 240/360/480/600/720** (Welch's t on the logs -.8, .7, 1.3, .3, -.1); by block .93/.94/1.07/.93/.93 and
   .98/1.21/1.26/1.17/1.02. On 0-15 HO1 is .77/.64/.52 (t -1.9, -3.1, -3.2) and HO1's sixteen there are like every other sample of either tree: it is EDU2's 0-15 that stands apart
   (EDU2 16-31 over it .66/.53/.40, t -2.8, -4.3, -5.3; 32-47 .60/.53/.51, t -3.4, -4.0, -3.0; no slow city at all, sd .24 at 600). **Why EDU2's block is fast is
   UNEXPLAINED**, and is EDU2's and not HO1's. It is not the founding's houses (`tools/ensemble/Ensemble.java`: second houses 20 + (seed / 12) % 3, so 20 x12, 21 x4 in 0-15; 21 x8, 22 x8 in 16-31; 22 x4, 20 x12 in
   32-47; EDU2 at 720 by them 88k, 75k, 71k, n 24, 12, 12), nor its months (3 + (seed / 4) % 3: 100k, 70k, 91k). A dollar at month 12 does not make a fresh draw of it before about
   600 (by seed r .98/.94/.82/.36/.42 at 240/360/480/600/720), so the block is a set of early paths that the same tree keeps: to say whether the tree or the luck of sixteen early paths
   made them would take EDU2's founding changed by a house on 0-15, sixteen runs. The mains before it read slow beside EDU2 and level with HO1 (docs/ensemble, thirteen: T1 584 on average,
   sd 24, EDU2 564, HO1 620, 0.9.243 624; HIGH's people 81,000, EDU2 138,000, HO1 70,000, 0.9.243 55,000; SHOCK's 185,000, EDU2 264,000, HO1 146,000, 0.9.243 156,000).
   **HO1-G is retired: nothing of HO1's slows the middle months that 32 against 32 can see** (about a third either way).
5. **The defect found on the way, mended on its own ground: Real Estate sold under cost while it built at cost.** It listed whenever the quote passed V_L, the month's ask at the month's
   occupancy; in a slump both fall and V_L under cost with them, for V_L's normal has no vacancy in it: at 7% empty, with the ask at its target, V_L is 45 to 61% of cost (REV-HO1-C). It sold at
   47-92% of cost (56-75% mostly; a loss of .13-.41% of GDP a year in seeds 13 and 14 to month 420, .04-.09% in seed 2 and about nothing after; .6-1.2% of the homes a year), while it put
   new ones up at the whole cost. Reality: 37-41% of builders in the 2025 slump cut prices, by 5-6% on average (NAHB/Wells Fargo HMI), off a gross margin of 18-21% (NAHB, Cost of Doing Business:
   20.7% in 2023, 18.2% in 2020, 14.4% at the worst, 2008); a seller facing a loss asks more and sells much less often, an investor about half as strongly as an owner-occupier (Genesove
   and Mayer, QJE 2001).
   *The reserve* (HomeMarket.reserve()): V_L at the year's mean of the class's empty homes (ClassRow.empty, saved, VACANCY_LAG 12), or the cost of putting another up (Info.title()) if that is more.
   *Where cost is the floor*: in whole while no more than NATURAL_VACANCY of the class to let stands empty over the year (7%: the U.S. rental vacancy rate is 7.3% on average 1956-2025, 5.0 to
   10.6 by year; Census HVS table 1), none of it at twice that (estimated), the part between. *A city that shrinks for good* builds none of what stands empty (homes valued under construction cost were nearly 60%
   of the owner-occupied single homes of the Midwest's central cities in 1990, with little new building: Glaeser and Gyourko, JPE 2005; none built or renovated under it: Gyourko and Saiz), so there
   Real Estate sells at what a home is worth let over the year and does not sit on homes it could sell above that. The year's mean and not the month's, for a new building letting up, or one bad
   month, is no surplus. Simplifications: by class (one the city has outgrown sells under cost while another is built); V_L's normal has no vacancy in it, so the reserve falls fast
   past 7% (a seventh of the gap a point; HO1-S). The month's V_L stays in the quote's lean and in what Real Estate pays for a cohort's homes: the first is the market's reading, the second a bid that only falls.
   *The fixtures*: HomeMarketCheck 16 (at the cost, at nine tenths of it, over it by a part of SELL_GAP; the mean at 7%, between, at 14% and over; a month half empty; a home worth more let than it
   costs), 20 (saved, refused under nothing and past the whole, not redenominated), 30 (the unlisted class heard at its cost and not under it; the mean stands where Real Estate holds none); 24 puts its quote over cost, and 33 leaves Real Estate
   nothing to buy a family's home back with. *The mutants*, each red: listing at V_L; no clause; the month's empties; the mean not copied; not refused; the shadow at V_L; the month's V_L in the reserve; no
   lag; no guard where none is held (a NaN mean, which a load refuses).
   *In a played city* (the mended tree, seeds 14 and 4, by Real Estate's homes; the windows 61-120, 121-240, 241-360, 361-480, 481-600): the year's mean of empty homes .078/.141/.046/.002/.000 and
   .073/.213/.154/.046/.017 (a class's 10th to 90th part .05-.11 and .04-.10 at 61-120, .09-.19 and .08-.27 at 121-240); the floor whole for .31/.10/.72/.53/.61 and .60/.16/.48/.53/.70 of the homes, faded for
   .69/.84/.18/.00/.00 and .40/.84/.51/.21/.02 (the young town is overbuilt and over 7% for years, so it fades where it was meant to; V_L over cost for the rest, .85 and .43 at 601-720); it
   holds back a listing the old law would have made (the quote between the month's V_L and the reserve) for .40/.19/.49/.38/.35 and .39/.23/.33/.39/.44. It sold 1.0/1.2/.6/.1/.3% and .7/.3/.5/.9/.3% of its homes a
   year, at a loss of 8 and 44% of the proceeds at 61-120 and 121-240 in seed 14, of 16, 28 and (241-360, a town a fifth empty) 128% in seed 4, and at a gain of 2 to 27% after.

## A control for every batch's ensemble (the rule the orchestrator carries into docs/ensemble and the contract; REV-HO1-C's words)

- Within 1.5x a difference of two AUTO2 medians at months 480 to 1,200 says nothing: at a log sd of .5, two medians of 16 part by 1.5x in 1 pair of 20, and main's own last thirteen HIGH medians part by 1.5x in 3 of 10 and by 2.1x in 1 of 20
  (model changes in them).
- Past 2x: a control on the SAME seed block, both trees, 32 seeds (two blocks of 16), with the blocks' founding houses beside it (the founding is a function of the seed).
- Between two blocks of sixteen of one tree the one contrast measured is EDU2's 16-31 over its 0-15: .66/.53/.40 at 480/600/720, 1.5 to 2.5x; UNEXPLAINED (above).
- Seeds do not pair between trees that part in the founding years (r .1 to .3 by seed to month 960), so "15 of 16 seeds behind" is one low sample and not sixteen witnesses: two samples, Welch's t on
  the logs, and read the sd. They do pair under a nudge (a dollar at month 12: r .98/.94/.82/.36/.42), so a nudge is not a fresh draw before about 600.
- Never try a switch on seeds chosen for their gap: whatever it is, it brings them back. All sixteen, or seeds chosen by lot, and the same switch in the base's tree.
- Sixteen against sixteen can see a factor of about 1.5 at 720 (log sd .5 to .7); thirty-two against thirty-two about 1.4. The history of mains (T1, SHOCK's and HIGH's people) costs nothing and goes first.

## The first dry run's 13 reds (5a6479111, gate run cbs-gate-HO1-MoBsJ3ZF, 2026-12-01)

62 lines in 13 harnesses (my first mail said 14). Each traced on the laptop, which repeats the box's figures but KeptCheck's. Where a fixture found its
condition in a played town, HO1's path no longer gives it and the fixture now causes it; nothing is loosened but to a rounding named below.

| Harness | The cause | What it reads now |
|---|---|---|
| AutoBuildCheck, EssentialWorksCheck (2 towns) | `ChildcareCheck.town()` stands depots until the builders have any point past the repairs; here that was 2 points a month, and the repairs had them the month after, so no order could be placed | `withBuilders()`: paid depots on their own ground until 100 points are spare, for the three sections that order later (put in `town()` itself it moved five other lines) |
| BuildCardCheck | the queue stands past the foreign crews' threshold (17,261.3 points at home), so the run adds `queueAtHome() + ahead - away` and the orders the sites' own sum: one sum in two orders, 1 ulp apart on the third order (the first two to the bit) | the run placed twice (REV-HO1-C's fifth look, 4): past the threshold to the bit for its first order, whose work is abroad already, and within 3 ulp, a step a sum, after it; under it (the builders' month put at the queue), every order to the bit |
| CreditCrunchCheck | the bank stands overdrawn at its central bank, and `cashReserves()` is floored at 0, so the owners' money read short | `getCash()`, with its sign |
| ForeignDebtCheck | the bank opens under its capital minimum, its room (`biddersNow()`) is nothing and the note cannot be placed | the fixture's owners put in what carries the ladder's three pieces |
| ForeignChoiceCheck, TownGridCheck | three months ended between two buildings of the site (all 1,630 points owed); the school's own points passed the crews' threshold (282 of them abroad at 15.10 months of 20.91) | months on until the condition holds, bounded |
| PopulationCheck | 60 houses were dear no longer: an asked burden of .2911 on HO1's path, where the fixture asks for .30 | 40 houses: .4453, 52.2 households for 38 doors |
| SaveFileCheck | no common class had a vacant home to make an estate's | a block stands after the month |
| Village1900Check | the apprentices were read between two villages founded two ways (712 people and 544); 4.1 of 64 diplomas are theirs | one village's next month from one save, the switch on and off: that month's apprentices exactly |
| DeathRecordCheck | 1.515 orphans over the twin in months 20 to 24, the closing's wave over in month 11; below | one orphan while the wave lasts (.424); each child back and each arrived placed, every month of two years, both towns, to 1e-9; after the wave no more than two (1.515), the residue queued as ORB1 |
| DenominationCheck | HCT1; below | twelve known-reds rows under HCT1, one a section and label |
| KeptCheck | `completePaidExcess()` threw; below | mended |

**DeathRecordCheck, what the 1.5 is.** Two bare family models on the closed town's own pyramid, one given its out of work and one its twin's share, repeat the closed
town's orphans and the twin's to the third digit in every month (1.598 and .085 in the last), so the pyramids and the arrivals have no part in it. The slump ended
in both towns in month 19; the closed town then took its people back (222 out of work to 128) while the twin laid off (236 to 300). Every child who came back is placed
with the adults who came back, and the orphans are the builder's residue of a month with 43 to 57 new households against 10 to 25. OX2's notes found the same steady
1.84 at start 72 with nobody out of work, and left it: "the builder's and Jerus's"; REV-OX2 had section 7 print its means for that reason. Reality: a parent's
new job orphans nobody, and here none is orphaned by it (every child back is home to 1e-9). The months after the wave compare two towns' hiring, not a layoff, and section 4 holds
the year after a wave to one orphan where nothing but the wave parts the twins. The wave is over in the first month, after its widest, with no more out of work than the twin.

**DenominationCheck, why HCT1.** The twins of the world city, read figure by figure (1,544 of them, the money normalised), agree to 1e-12 through the second month after the
reform but for 26 figures, 20 of leases and 6 of the classes they sit in; people, money, prices, homes and the home market's rows (quotes, loans, accounts, charges) among the equal. Every call of `HousingChoice.allocate()` in that month compared: the calls before have the same order and needs
to 9e-14, and `emergencyDoubling()` is offered one door more in the reformed city: 1.42e-14 of a home (2^-46) with a rent of .0218. It turns `freeOffers` off, so the guests are grouped by budget, 68 groups against 40, and 63 of the
places in the order move. That is the second mechanism of HCT1's row to the letter (`n > 0` where its neighbours ask `packingRounding`). The first mechanism is in the same month's forecasts (77 groups against 76 on a budget's last digit), which change nothing.
HO1 wrote none of the emergency passes' code. The card's four gaps printed one label in four sections, and a known-reds row is matched by its words alone: the rows excused the same gap right after the reform, where 1e-12 is the redenomination's
law (REV-HO1-C's fifth look, P1). The four now say `when`, and the rows name "a year turned on" (three) and "with prices moved" (four); right after the reform every gap is 0.0, and a red there is nobody's. The twelve rows carry the sizes
the dry run read (4.25e-09 to 2.3e-05), so a growth shows.
The counterfactual (REV-HO1-C's fifth look, 3; a scratch tree of 65af2f252 with that one line asking `n > FamilyModel.packingRounding(2 * o.count())`, DenominationCheck alone on the box): all twelve lines green, the worst
7.2e-16 on the card and 4e-14 in the second year, and main's eight "a decade on" lines fall from 1.4e-07 to 9.5e-06 to six of 1.4e-09 to 5.6e-09. One cause, and HCT1's; the line is not mended here (the row is HCT1's, and it moves the trace).

**KeptCheck's throw, "Paid excess erases emergency provenance" (RES3's `HousingMarket.completePaidExcess()`, HO1 wrote none of it).** The last pass of the month's clearing moves the second
of two households that pay half a door each to a door of its own where one stands free and it can pay it. The clearing keeps two totals of those it
placed past the doors: `crowded` (everybody past the doors) and, in it, `hosted` (guests, who pay nothing: the emergency's provenance, what a save's sponsored shares must add to).
An erased provenance meant that the pass had taken more households out of the crowd than pay a half, so a guest would have left the books as a guest. It cannot: a
lease gives up at most its own paid halves and its sponsored share is carried over to the bit (`HousingChoice.completePaidExcess()`), and HousingChoiceCheck
has that lease by lease. What threw is the totals' test, `crowded < 0` to the bit: `crowded` is summed over leases as they were placed and `moved` by cell, the
same shares in two orders, so where every paid half finds a door the one can stand a rounding over the other. It is no rarity: of 57 plain books in HousingChoiceCheck's new section 12 have
`moved` over `crowded`, by 5.4e-16 at most, and each of them would have stopped a game's month. Its sibling `completeNormalFootprints()` allowed a rounding of `moved` there and one of `hosted`
after it; neither is the totals' own size (.02 hosted in a crowd of 500 leaves 1e-13, over the 2e-14 allowed). Both passes now ask `stillCrowded()`: a rounding
of the crowded total is nobody (`packingRounding`, 64 steps or 1e-12 of it), what is crowded still is never under the hosted, and past a rounding it stops as before (three faults caused).
Wherever the old passes did not throw it returns what they did, to the bit (the difference floored at 0), so no month of the 80 moves: no run of it stopped.
The first dry run's throw was read on the box alone, without its figures (the laptop runs KeptCheck on 5a6479111 to the end, green), so that it was a rounding is inferred from the mechanism and the 12 books, not read. What says it is mended is the box's
KeptCheck to the end, the pass's own message armed: in the second dry run, on eaddbcbf7, section 41 (where it threw) and every section after it pass and it prints "ALL OK": no FAIL (section 26's two lines of the Services page green too) and no "erases" line.

**The Services page after 1980 (KeptCheck 26, two lines, with 0.9.246 merged).** Not HO1's: UX9 gives the causes' table no row once the last cause of the era has gone, and the words
under it then took over the node the table's first head label had, as wide as its column (-fx-max-width), in the kept page and not in a new one. HO1's city has no
cause left at months 941 to 965; main's, green at its gate, has not met it. One line in ServicesScreen gives the words a scope, as TB's have.

## Where I am (2026-12-01)

0.9.246 merged (5472704cf). Bundle C's faults and REV-HO1-C's five looks mended (the fifth: NOT YET on one P1 of labels, else SHIP, mended at 65af2f252; its P2s and P3s mended, written here or in DRC1, HO1-S and ORB1). HomeMarketCheck 1-43
(1,454 checks). The 80 of eaf48f388 (baseline 0.9.245, EDU2's) is PASS, hard 10/10 (docs/ensemble/HO1.md); what came after it is b4e216db2 (a reading makes no row), stillCrowded (to the bit wherever it did not throw), harness
words and one line of ServicesScreen: no trace moves. The second dry run, eaddbcbf7 on 47a920150 (cbs-gate-HO1-lJg2byqO): exit 0, 16 harnesses known red only, no unnamed line; HO1's own twelve rows read the sizes of the first run to the digit.
Left: the orchestrator's gate, 0.9.247.

- **A demolition over a family's home** (HousingDoorCheck's fire crashed: "Housing titles prevent removal"; play reached the same throw). The city's
  buy-out (Game.buyOutAndDemolish) pays the sector for a building it owns; with families' titles in the class, an order for more than Real Estate holds whole
  would have thrown as the month closed it (closeDemolished). Game.demolishable() is now capped at BuildingManager.removable(): the structures Real Estate's
  own titles still make whole, less those closing; past it the order is refused, "families own homes in them" (Game.HOMES_FAMILIES_OWN). No expropriation of
  a family's home: it would need the owner's compensation, its loan paid first and a new home, HO2/HO4's ground (reported, not built). HomeMarketCheck 33.
  Harness fixtures that pulled down Houses by hand took the landlords' own here; REV-HO1 8 superseded it: they take Game.homesDestroyed(), whoever owns them.
- **BondPremiumCheck** on HO1's town: restated twice; see REV-HO1 7 below (the first restatement was wrong about its cause).
