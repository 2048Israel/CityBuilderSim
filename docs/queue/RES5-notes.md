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
- ★ **The band is derived, not saved**: a row's band is `band(age)` at rest (the month rebands after the age moves), so it is
  `transient` and `restore()` sets it again from the saved months. A save made before RES5 (no ask, no band) therefore bands its
  rows by their months and strikes their asks at the first listing from the quote: no conversion code, and no field that could
  disagree with the months it is derived from. The cohort and exit rows' asks (`ask`), the exits and the tick are the new saved
  fields; no format bump (an old save reads as "nothing marked down yet", which is what it is under the new rule).
- ★ **No round trip by construction either**: `RealEstate.plan()` builds no recipe it has an exit of (`HomeMarket.exiting()`),
  "it is selling its homes of this kind"; other recipes as before (spec 6.2: "Other-category investment remains possible").
- ★ **An exit's let homes are not the class's supply** (found by the played run, section 5): offered to their own tenants alone
  (★8), they are kept out of the class's `offered`, and a tenant's ask of its own exit home out of its `wanted`, so neither leans
  the quote (`pressure()`); an exit's vacant homes are anyone's and count as before. Counted, the played city's 98,000 let homes
  for sale (to about 1,000 tenants a month) held the pressure at -1: every exit class's quote fell EPS / QUOTE_LAG, 4% a month,
  to about a third in 33 months, and every estate and leaver in those classes asked that. HO1's own occupied listing is left as
  HO1 tuned it: SELL_PACE of a class at most, and it stops at the reserve, so it cannot hold the pressure down for years.
- The funnel counts an exit's structures as shed (`Game.retire` returns the decision's quantity), so the distress rule does not
  also run that month, as with a scrap; Real Estate's line reads "Put N homes of KIND up for sale - REASON".

## 3. The reproduction on main (RES5Check's first five checks, 7126b84d3, against main's classes)

On `HomeMarketCheck.homeCity(4)` (every form, Real Estate holding 8,328 homes, 8,248 vacant, 0 listed):

- six loss months, demand 0 against capacity 30,812: the ordinary rule `build=false`, "its homes are held, not demolished for
  money"; 24 loss months and 1,000,000k overdrawn: the distress rule the same. Nothing listed. (2 checks red.)
- an estate's homes of 156/H55 listed 40 months: the quote 14.21, the lot asks 11.37, **0.8000** of it (the floor; a 1% markdown
  would be .99^40 = .669); the quote up 10%: the lot asks **12.50**, up with it. (2 checks red.)

All five red on main; green on the branch (sections 1-3).

## 4. The checks

**RES5Check** (new, `AllChecks.HARNESSES` beside HomeMarketCheck; 84 checks, about 9 s): one section per caused-acceptance item, each
fixture causing its condition (`HomeMarketCheck.homeCity` with every form at 40 structures, nobody buying, unless named).

| section | what it causes and proves |
|---|---|
| 1 | six loss months in a glut: the ordinary rule plans, `Game.retire` (through `retireForCheck`) puts the homes up as ORDINARY exits; structures, Real Estate's land, the old steel, its till and every `MoneyAudit` pool unchanged; its own book's room falls; the month lists the exit and no ordinary lot |
| 2 | 24 loss months, overdrawn: the distress rule the same, DISTRESSED, the intent kept across a restore |
| 3 | an exit unsold eight months: its ask x (1 - MARKDOWN) each month exactly, the quote's 10% rise ignored, the markdown flow = homes x cut, no sale, every title held; at the tick it stays, held; an estate's homes taken in (the month's `takeIn`) the same, and the cohorts' value identity |
| 4 | a row aged into band 1, the quote up 20%, more homes put up: a new band-0 row at the quote, the old row's markdown all the same, the class mean up by composition, the markdown its own flow, value = before + in - sold - markdown |
| 5 | nobody with savings: at a cent a home nothing sells, two months of the market leave the row whole and held; the control (savings, the bank's room) buys one |
| 6 | the quotes lifted so Real Estate lists at its pace: with an exit the class lists the exit's homes once and no ordinary lot; other classes as before |
| 7 | half the class let, the exit past its vacant homes: vacant first, the rest with their tenants; a tenant without the down payment refuses and stays let; one with it buys its home (let -> owner-occupied); a vacant one sold is lived in by its buyer; both off the row. Twin cities six months: a class all let and all for sale keeps its twin's quote to the bit, a class all empty and all for sale leans under its twin's; a tenant's ask of its own exit home is not the class's demand, an ask of an empty one is (section 5's fault) |
| 8 | lean costs and its homes let (a positive V_L): with no exit Real Estate buys an estate's lot at a fifth of the quote (the control); with an exit of the class it buys none; a household buys an exit home at a fifth of the quote |
| 9 | Real Estate owing 1e9: with no spare cash the short sale is refused, nothing moved; with it the sale closes, the released debt prepaid in full, the gap from its till, no insurance claim and no loss flow |
| 10 | a partial sale leaves the rest at the ask; the last takes the rest; the row ends at the markdown; the sales' value and months listed |
| 11 | the live village (`ownerVillage`, buying on) four months into marketing an exit, saved to slot 10 on scratch and loaded: the rows the same, and the next month the same to the bit; and the village's nine forms never built: none held, none put up, `limitSpareRetirement` 0, no fault (the played city's fault, section 5) |
| 12 | `redenominate(1e-3)`: the asks and the tick scale; an ask falls to the new tick |
| 13 | 36 months of exits of every form, both intents: at most 384 rows against the bound 512 (32 classes x 2 x 8 bands); a thousand structures' worth makes as many rows as one |

**Restated to the new law** (each is HO1's rule this batch replaces, not a loosening):

- `HomeMarketCheck` 18: the estate's lot asked `quote x max(COHORT_FLOOR, 1 - COHORT_CUT x askAge(age))`; now it asks its own ask, the
  quote it came in at, nothing offered yet to mark down. The ask is read from the row once it is listed (a row's ask is struck at its
  first listing, 0 before). The old cohort's fixture set only the age (40 months); it now sets the ask forty markdowns would have left
  it too, since the ask, not the age, is what a row has to show for its months unsold.
- `HomeMarketCheck` 29: the asking age's steps (askAge) become the ask band's (`band()`), the same 8; the "quote less COHORT_CUT,
  never under COHORT_FLOOR" check becomes meanAsk's (rows meet at their value-weighted ask); a lot's price is its rows' asks
  value-weighted, all of one band. `costCity` ages its rows by hand, so rows it ages into one band are merged as `reband()` merges
  them (the section's "no cohort is repeated" holds that).
- `HomeMarketCheck` 29, "a cell short of savings": not a restatement, a fault in the reference. One by one (`closePurchases`, the
  check's only caller), `close()` read the buyer's savings as each closing left them, so a cell that also sold a spare home in the
  month's lots had its own proceeds (paid by `post()` as each closing posted) fund its later asks; the game's aggregate
  (`closeBatch`, `CellLeft`) decides on the savings the month began with, less what it puts down. On main the section agrees with the
  same cell starved and a seller too (probed on main's classes), its rows asking the quote less their age's cut; on RES5 the rows ask
  the quote they came in at, the cell's spare row netted it 5.4e-5 at ask 21, and the two ways parted (`ledger.bank[0]` 5.2510 against 5.2431). The reference now keeps `MonthContext.cashLeft`, CellLeft's rule; the
  game's month is unchanged. A fixture check holds that the starved cell has a spare home in the lots; without `cashLeft` the
  section is red as above.
- `HousingMarketCheck` (the doubled-door retirement, and the closed-debt vacant form): `limitSpareRetirement` was 0 for a home (HO1
  held every one); now a rule sells homes standing, so the limit is what Real Estate holds outside its sale, and `mayRetire` is
  still false (no demolition), `sellsStanding` true.

**Each guard red by mutation** (`target/res5-mut/mutate.py`, kept on this laptop: each line broken alone, the tree compiled,
RES5Check run, the source restored):

| mutation | red in |
|---|---|
| M1 `Game.retire` without the standing branch (the HO1 funnel) | 1, 2 |
| M2 no markdown on an exit row | 3, 4, 12 |
| M3 an exit's ask struck from the quote every month | 3, 4, 5, 8, 10, 12 |
| M4 fresh homes merged into the oldest row | 4 |
| M5 Real Estate's ordinary pace beside an exit | 6 (the inventory refuses the listing past its vacant homes) |
| M6 the let homes listed first | 7 |
| M7 Real Estate bidding in a class it is selling | 8 |
| M8 a sale not taken off the exit row | 7, 10 |
| M9 the exits not saved | 2, and 3 throws (its fixture sets an ask through a snapshot) |
| M10 the tick not redenominated | 12 |
| M11 the bands not capped | 13 |
| M12 the ordinary rule on the city's totals | 1 |
| M13 no floor at the tick | 3, 12 |
| M14 the band not set again on restore | 11 |
| M15 no markdown on a cohort row | 3 |
| M16 a cohort's ask struck from the quote every month | 3, 8 |
| M17 a cohort's inflow value not recorded | 3 (the value identity) |
| M18 an exit's inflow value not recorded | 4 (the value identity) |
| M19 `standingHeld` over the recipe's mix, not the classes held | 11 (`Unknown housing class` on a form never built) |
| M20 an exit's let homes counted in the class's supply | 7 |
| M21 a tenant's ask of its own exit home counted in the class's demand | 7 |

## 5. Played: slot 6, 60 months at 0.5, 1 and 2% (a scratch copy, this laptop)

Jerus's slot 6 (month 2483, 19.1 million people; Real Estate holds 4,968,066 homes, every one let), copied to scratch and loaded
by a driver kept with this laptop's scratch (`Res5Played`): at load 2% of each form Real Estate holds is put up as an ORDINARY
exit through `HomeMarket.exit` (the call `Game.retire` makes), 99,256 homes in 7 rows, all of them let; then 60 months of the
whole game, MARKDOWN set per run. The rules themselves put nothing up in any run: the played city's Real Estate builds and
holds through all 60 months ("months the rules put homes up: 0"). The control is the same copy with nothing put up.

| run | exit sold in 60 months | months listed (sold) | unsold at the end | carry of the unsold, 60 months | exits' markdown | quotes at the end / at load | cohorts sold; months listed; rows at most | month, mean |
|---|---|---|---|---|---|---|---|---|
| control, nothing put up | - | - | - | - | - | 0.922 | 115,340; 1.66; 1,969 | 1,088 ms |
| 0.5% | 36,174 (36.4%) | 24.4 | 63,082 | 78.7 M | 122.1 M | 0.677 | 111,036; 2.24; 4,983 | 1,107 ms |
| **1%** | 57,255 (57.7%) | 27.9 | 42,001 | 70.5 M | 194.2 M | 0.623 | 108,905; 2.24; 4,516 | 1,290 ms |
| 2% | 96,160 (96.9%) | 24.6 | 3,096 | 47.2 M | 232.8 M | 0.744 | 119,782; 3.20; 4,048 | 1,262 ms |

(money in the city's units; carry = the unsold exit homes' tax, common fee, owner's cost and heat, summed over the months; the
quotes weighted by Real Estate's homes, every class and the exit's classes within 0.0004 of each other.)

- **Who buys**: every exit home was let, so at first only its tenant may buy it (★8); the sales are the tenants who can fund their
  homes (about 1,000 a month) and, as tenants leave, the vacant ones to anyone. The months listed hardly move with the rate
  (24-28): the tenants' turnover sets them. The rate sets how much is left: 2% sells 97% in five years, 1% 58%, 0.5% 36%.
- **The quote**: the control's quotes drift to 0.92 in five years; with an exit they end at 0.62-0.74. The exit's homes are let
  at first and count for nothing (section 2); as tenants leave they stand empty for sale, the class's supply over its funded
  demand, and the quote leans down (HO1's pressure, 4% a month at most). That is the overhang read as HO1 reads any empty home
  for sale, not a fake trade: no title, cash or lender's value moves with it (nothing outside `HomeMarket` reads the quote; the
  lender values a home at V_L), and it moves only the asks new sellers strike. The 2% run ends with the quote highest because the
  overhang is gone soonest.
- **The cohorts**: estates, leavers and defaults now compete with the exit and wait longer (1.66 -> 2.2-3.2 months); the ask bands
  hold more rows while they wait (at most 4,000-5,000, against 1,969 in the control; a row is a seller kind, a household cell, a
  class, insured or not, and a band, and the lots stay one per class, kind and band).
- **Main against the branch, nothing put up** (a second driver, `Res5Time`, on the same copy, 60 months each, back to back on
  this laptop beside other builders): a month 666 ms on main, 684 ms on the branch (2.7%, inside this laptop's noise; the first
  month after the load 21.6 s on both, AP14's). Cohort rows at most 533 on main and 1,969 on the branch, homes waiting at most
  447 and 3,722: from month 2499 to 2522 the city's quotes fell faster than 1% a month; main's cohorts asked the falling quote
  (times .8 to 1) and sold within a month or two, the branch's kept their own asks, 1% a month lower, and waited until the
  markdown met the buyers. Sold over the 60 months: 113,972 and 115,340; the quotes at the end 0.934 and 0.922. That is the
  sticky ask spec 6.2 asks for (struck from the comparable at intake, then lowered on each unsold month, never lifted by the
  quote), and the estates and leavers keep their bills until they close (HO1), so the wait is theirs to carry, not a fault.
- **Before the fix** (the same 1% run with the let homes counted as supply, kept as `prefix/` on scratch): 61.4% sold, but the
  exit classes' quotes fell 4% a month from the first month, to about a third by month 33, the exit asking 2.3 times it; every
  estate and leaver in those classes struck its ask there. That is the fault section 2's call mends (RES5Check 7, M20 and M21).
- **The markdown stays 1%**, the spec's selected start (section 6.2): the played evidence leans to 2% (more sold, less carry, the
  quote higher at the end), but it is one city, one shock no rule made and one path per rate, and the spec keeps 2% as the
  sensitivity case. A faster distressed markdown is the natural next calibration (calls, section 7).

## 6. Saves

The new saved fields: each cohort's and each exit's `ask`, the exits (`HomeMarket.Snapshot.exits`), and the tick. `SaveFileCheck`'s
homes case now carries a distressed exit and checks the exits, the tick and every row's ask and band across the save (section 4).
No format bump: a save from before RES5 has no ask, no exit and no tick; its cohorts band by their saved months, strike their asks
from the class quote at their first listing (`list()`), and the tick reads 0 and is set to ASK_TICK. So an old city's waiting
estates and leavers start again at the going price, not at main's `quote x max(.8, 1 - .01 x months)`: up to a quarter dearer (one
listed 20 months or more asked .8 of it), then 1% less a month. That is the new rule read from the old record, not a wrong reading, so no conversion code.

## 7. Calls and what is left

- The Real Estate page (the exits, their asks and markdowns, the time on market) is REU1's, already queued after RES5; the flows it
  needs are on `HomeMarket` (EXIT_* and COHORT_* homes and values, MARKDOWN_EXITS and MARKDOWN_COHORTS, the rows' bands).
- SD1 (the scrapping wording) has shipped; RES5 keeps homes out of the scrap path altogether (`Game.retire` sends them to the sale).
- HO1's own occupied listing (`lo`) still counts in the class's supply, and its tenants' asks in its demand: bounded by SELL_PACE and
  stopped at the reserve, it cannot hold the quote down; left as HO1 tuned it (design, section 2).
- One markdown for both intents, as the spec has it (6.2). The played evidence (section 5) leans faster; a distressed seller
  (overdrawn, a lender covering it) cutting faster than an ordinary one is the natural next calibration, with the ensemble's
  word on it: not this batch's, and no figure here argues for it beyond the one played city.


## For the manual (not this batch's to publish: the page's next edition)

- **A landlord that cannot make its homes pay sells them standing.** Six months of losses with homes to spare, or two years of
  losses and overdrawn, and Real Estate puts some of its homes up for sale; its line says "Put N homes of KIND up for sale". No
  home is demolished: they keep their tenants, their ground and their bills until a buyer pays for one, and it builds no more of
  a kind it is selling, nor buys anyone else's homes of it.
- **Every seller who must sell asks its own price, and lowers it.** Real Estate's sales, an estate, a family leaving the city,
  a default: each asks the class's going price when its homes come up, then 1% less each month they stay unsold, down to a cent
  and never below it. A rising price level does not lift an ask that is coming down; newer homes put up at a higher price are
  their own row and do not hide the older ones' cuts.
- **Only a buyer who can pay moves anything.** An empty home goes to any household that can fund it; a let home only to its own
  tenant, who keeps living there (a tenant who cannot afford it stays a tenant). A home at a cent can still go unsold, held and
  maintained. A sale that fetches less than the debt the home secured is paid up from Real Estate's own cash, or it does not
  happen; a landlord's price cut is never an insurance claim or a loss to the bank.
  Homes offered only to the tenants living in them do not lower the going price of their kind; empty homes for sale do.
