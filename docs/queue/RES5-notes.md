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
- ★ **Rows keyed by their ask** (REV-RES5's third finding, then its delta look on 1553f908f): a row is a seller (its kind,
  household cell and insurance; an exit's intent), a class and an ask, so rows meet only where their asks agree to the bit
  (`rekey()`, after each markdown), at their value-weighted ask (`meanAsk`), which then moves neither. Two laws hold: no meeting
  lifts an ask (the third finding: under the first law, homes at 120 met a row at 99 and lifted it to 109.5), and no ask falls
  faster than its own schedule, the quote it came in at less MARKDOWN for each month listed (the delta look: under ask bands, rows
  listed about as long met at the lower ask, so homes taken in at 120 a month after homes at 100 asked 98.01, not 118.80, after
  one month listed, and past the cap every entering row met an ancient one at the tick). Rows at two asks can meet at no ask
  without breaking one law or the other, so none do. A cohort's months are its months listed, counted as the month marks it down,
  as an exit's are (`COHORT_MONTHS_SOLD`, "months listed", says what it counts); they key nothing.
- ★ **A seller keeps ROWS_APART (12) asks of a class; past it the two nearest meet at the lower** (`capRows()`). Of the
  orchestrator's three ways to keep the count bounded (a fixed count by intake cohort; at the cap, a meeting only of asks that
  agree within a tick; a few ask bands for the capped tail) I took the second first, at every age and to the bit, and measured
  it, then the first: homes come in each month at that month's quote and keep their own schedule, so a seller's rows were as many as its months of
  homes unsold, and they meet at the tick only a cent away, 1,700 months from an ask of 300,000. SaveFileCheck's "everything"
  city (month 154, 121 household cells, 4 classes) held 55,353 rows with 6.4 homes in them, 87 for one seller, and its harness ran
  out of its 2 GB heap (twice on the box, at the same load); slot 6 reached 11,644 to 13,447 rows (section 5). With both laws to the letter no count is bounded, since any two asks
  that meet break one of them, so the cap bends the second, bounded and stated: no ask ever rises; an ask falls past its own
  schedule only when its seller already holds 12 asks of the class, and then to the nearest ask below it, the cut booked as
  markdown. So a row is a month's homes at their own ask, and a seller keeps a fixed count of them, the first way. The nearest pair is the least ratio, and of ratios within a rounding of it the cheapest pair, so in a steady market
  (every neighbour a month's markdown apart) a seller's two oldest rows meet: each home is cut once, by about a month's markdown,
  as it becomes its seller's 12th-oldest ask, and never to the tick unless the next ask below it is there. Twelve is a year of
  months' homes each at its own ask; the bands' eight covered 21 months by merging every three. The delta look's two cases hold
  whatever the cap (a seller with two rows meets none), and section 19 causes the cap. A lot is a seller kind's rows of a class at
  one ask, so a class's lots are its sellers' asks, kind by kind.
- **Real Estate's exits** (`HomeMarket.Exit`, saved): its titles of a class under exit intent (ORDINARY or DISTRESSED), by ask. The planners (`BusinessInvestment.planRetirement`, `planDistressRetirement`) now plan for a housing template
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
- ★ **The key is the row's own ask, saved as before**: `restore()` keys each row by it, as the month does. A save made before RES5
  (no ask) holds one row per seller and class, as main kept them, at ask 0; `list()` strikes every row not yet struck from the
  quote before it makes the lots, and the month's markdown keys it by its ask: no conversion code, and no field that could
  disagree with what it is derived from. The cohort and exit rows' asks (`ask`), the exits and the tick are the new saved fields;
  no format bump (an old save reads as "nothing marked down yet", which is what it is under the new rule).
- ★ **No round trip by construction either**: `RealEstate.plan()` builds no recipe it has an exit of (`HomeMarket.exiting()`),
  "it is selling its homes of this kind"; other recipes as before (spec 6.2: "Other-category investment remains possible").
- ★ **An exit's let homes are not the class's supply** (found by the played run, section 5): offered to their own tenants alone
  (★8), they are kept out of the class's `offered`, and a tenant's ask of its own exit home out of its `wanted`, so neither leans
  the quote (`pressure()`); an exit's vacant homes are anyone's and count as before. Counted, the played city's 98,000 let homes
  for sale (to about 1,000 tenants a month) held the pressure at -1: every exit class's quote fell EPS / QUOTE_LAG, 4% a month,
  to about a third in 33 months, and every estate and leaver in those classes asked that. HO1's own occupied listing is left as
  HO1 tuned it: SELL_PACE of a class at most, and it stops at the reserve, so it cannot hold the pressure down for years.
- **A class's let homes at several asks are several offers to its tenants** (REV-RES5 1): `search()` kept one ownable offer per
  class, the last, so a fresh, dearer ask hid an older, cheaper one from every sitting tenant. Each class now keeps all its let
  offers, and a tenant group is spread over them by their supply (`Shopper.ask`): a tenant who can pay only the older row's ask
  buys there.
- **A tenant's unmet ask of its exit home is not the class's demand** (REV-RES5 2): ration() left a met ask of an exit's let home
  out of `wanted`, but search's unmet-need loop still told the class the first unmet choice, so when the lot ran out the tenants
  left over leaned the quote that the lot's supply had never been counted in. The loop now skips an exit's let homes too.
- **The tick at intake** (REV-RES5 4): a cohort's ask is struck at intake, and an exit's at `exit()`, at max(tick, quote), as the
  first listing strikes one (`struck`); a class with no quote yet leaves them unstruck for the first listing, as before. A positive quote under the tick struck an ask under it that nothing raised: the listing repairs only
  an ask not struck, and the markdown touches only asks over the tick.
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

**RES5Check** (new, `AllChecks.HARNESSES` beside HomeMarketCheck; 117 checks, about 12 s): one section per caused-acceptance item, each
fixture causing its condition (`HomeMarketCheck.homeCity` with every form at 40 structures, nobody buying, unless named).

| section | what it causes and proves |
|---|---|
| 1 | six loss months in a glut: the ordinary rule plans, `Game.retire` (through `retireForCheck`) puts the homes up as ORDINARY exits; structures, Real Estate's land, the old steel, its till and every `MoneyAudit` pool unchanged; its own book's room falls; the month lists the exit and no ordinary lot |
| 2 | 24 loss months, overdrawn: the distress rule the same, DISTRESSED, the intent kept across a restore |
| 3 | an exit unsold eight months: its ask x (1 - MARKDOWN) each month exactly, the quote's 10% rise ignored, the markdown flow = homes x cut, no sale, every title held; at the tick it stays, held; an estate's homes taken in (the month's `takeIn`) the same, and the cohorts' value identity |
| 4 | a row listed three months, the quote up 20%, more homes put up: a row of their own at the quote, the old row's markdown all the same, the class mean up by composition, the markdown its own flow, value = before + in - sold - markdown |
| 5 | nobody with savings: at a cent a home nothing sells, two months of the market leave the row whole and held; the control (savings, the bank's room) buys one |
| 6 | the quotes lifted so Real Estate lists at its pace: with an exit the class lists the exit's homes once and no ordinary lot; other classes as before |
| 7 | half the class let, the exit past its vacant homes: vacant first, the rest with their tenants; a tenant without the down payment refuses and stays let; one with it buys its home (let -> owner-occupied); a vacant one sold is lived in by its buyer; both off the row. Twin cities six months: a class all let and all for sale keeps its twin's quote to the bit, a class all empty and all for sale leans under its twin's; a tenant's ask of its own exit home is not the class's demand, an ask of an empty one is (section 5's fault) |
| 8 | lean costs and its homes let (a positive V_L): with no exit Real Estate buys an estate's lot at a fifth of the quote (the control); with an exit of the class it buys none; a household buys an exit home at a fifth of the quote |
| 9 | Real Estate owing 1e9: with no spare cash the short sale is refused, nothing moved; with it the sale closes, the released debt prepaid in full, the gap from its till, no insurance claim and no loss flow |
| 10 | a partial sale leaves the rest at the ask; the last takes the rest; the row ends at the markdown; the sales' value and months listed |
| 11 | the live village (`ownerVillage`, buying on) four months into marketing an exit, saved to slot 10 on scratch and loaded: the rows the same, and the next month the same to the bit; and the village's nine forms never built: none held, none put up, `limitSpareRetirement` 0, no fault (the played city's fault, section 5) |
| 12 | `redenominate(1e-3)`: the asks and the tick scale; an ask falls to the new tick |
| 13 | 36 months of exits of every form, the intents in turn (18 months each): no two rows of a class and intent at one ask, and at most ROWS_APART of them, the cap reached (768 rows at most, 32 classes x 2 x 12); then every row set an ask of its own within a markdown of the tick: a month on, 1,152 rows are 64, one a class and intent, at the tick; a thousand structures' worth makes as many rows as one |
| 14 | (REV-RES5 1) a class all let, an exit put up and listed three months, its ask set to .6 of the quote, then another put up at the quote: two let offers to the class's tenants. Tenants with the least down payment for the older row's ask and not the fresh one's, the class's exit lots alone on the market, buy all of the older row's lot and nothing of the fresh one's (on 786f08f2c they bought nothing: the fresh row was their only offer) |
| 15 | (REV-RES5 2) twin cities, a class all let and an exit put up at .4 of the least quote of any class, 1,000 tenants who can pay it in one twin, through the month's own steps (`list`, `search`, `closeMonth`, `strikeTrades`): the lot sells out, the class's `wanted` is 0 in both twins, and the quotes are equal to the bit (on 786f08f2c the tenants left over were the class's demand and its quote leant over its twin's) |
| 16 | (REV-RES5 3) leavers' homes taken in each month in one class and exits put up each month in another, three months, the quotes 20% dearer before the second and the third: each one's oldest row asks its last ask less the markdown, exactly (was "no more than", which the delta look found too weak), and the cohorts' and the exits' value identities hold (on 786f08f2c the fresh, dearer homes averaged into the marked-down row and raised its ask); fresh homes a month and two after the first markdown are a lot of their own at their quote |
| 17 | (REV-RES5 4) a class quoted at .4 of the tick: an exit put up there asks the tick; a leaver's homes taken in by the month ask the tick and sell at it or not at all; the exit's homes, bought by a household with the least down payment (an insured loan; Real Estate's spare cash funds the short sale, section 9), close at the tick (on 786f08f2c the asks and the close were at .4 of the tick) |
| 18 | (the delta look) one class, a leaver's homes (the month's intake) and an exit's: taken in at the quote, then a month later at 1.2 times it: a month on they ask 98.01 and 118.80 per 100 of the first quote, each row on its own schedule; and beside a leaver's and an exit's row already at the tick, listed 100 months, homes put up at the quote ask it less MARKDOWN a month for every one of 30 months, past the old cap's 21. Red on 1553f908f (4 checks: the younger asked 98.01; the entering rows met the tick after 18 months), the fixtures green there |
| 19 | (the cap) one class, a leaver's homes and an exit's put up every month at one quote for 13 months: 12 rows each on its schedule, then 12 after the 13th, the two oldest one row at the older's ask, every row at its oldest homes' schedule and none above it, the cut booked as markdown (value identity); then homes put up 0.1% over the youngest row's ask meet that row, the nearest pair, and the oldest keeps its schedule |

**Restated to the new law** (each is HO1's rule this batch replaces, not a loosening):

- `HomeMarketCheck` 18: the estate's lot asked `quote x max(COHORT_FLOOR, 1 - COHORT_CUT x askAge(age))`; now it asks its own ask, the
  quote it came in at, nothing offered yet to mark down. The ask is read from the row once it is listed (a row's ask is struck at its
  first listing, 0 before). The old cohort's fixture set only the age (40 months); it now sets the ask forty markdowns would have left
  it too, since the ask, not the age, is what a row has to show for its months unsold.
- `HomeMarketCheck` 29: the asking age's steps (askAge) and the "quote less COHORT_CUT, never under COHORT_FLOOR" check go with
  the asking age (rows meet at their value-weighted ask, `meanAsk`); a lot's price is its rows' ask (restated again after the delta
  look, below).
- `HomeMarketCheck` 29, "a cell short of savings": not a restatement, a fault in the reference. One by one (`closePurchases`, the
  check's only caller), `close()` read the buyer's savings as each closing left them, so a cell that also sold a spare home in the
  month's lots had its own proceeds (paid by `post()` as each closing posted) fund its later asks; the game's aggregate
  (`closeBatch`, `CellLeft`) decides on the savings the month began with, less what it puts down. On main the section agrees with the
  same cell starved and a seller too (probed on main's classes), its rows asking the quote less their age's cut; on RES5 the rows ask
  the quote they came in at, the cell's spare row netted it 5.4e-5 at ask 21, and the two ways parted (`ledger.bank[0]` 5.2510 against 5.2431). The reference now keeps `MonthContext.cashLeft`, CellLeft's rule; the
  game's month is unchanged. A fixture check holds that the starved cell has a spare home in the lots; without `cashLeft` the
  section is red as above.
- After REV-RES5's delta look (rows keyed by their ask, section 2): `HomeMarketCheck` 29's band steps go with the bands, and its
  meeting check is meanAsk's again, the value-preserving law 1553f908f had replaced with `lowerAsk`'s (two rows meet at their
  value-weighted ask; two at one ask keep it to the bit); a lot asks its rows' one ask; HO1's bound (kinds x steps of the asking
  age) becomes one lot for each seller kind and ask a class's rows hold (`askLots`), read after the listing, before and after the
  month; `costCity`'s hand-aged rows are no longer merged (ages key nothing). `HomeMarketCheck` 18's accrual ("a month older") holds
  the months the same, as a row's months are counted when the month marks it down. `RES5Check` 4, 5 and 10 find their rows by
  their months listed; 13 is restated (above); 16's oldest-row check is equality, not `<=`, and its fixture counts the class's
  homes, not the oldest row's (fresh homes are a row of their own). `SaveFileCheck`'s exits line compared the rows' bands; it
  compares their count.
- `HousingMarketCheck` (the doubled-door retirement, and the closed-debt vacant form): `limitSpareRetirement` was 0 for a home (HO1
  held every one); now a rule sells homes standing, so the limit is what Real Estate holds outside its sale, and `mayRetire` is
  still false (no demolition), `sellsStanding` true.

**Each guard red by mutation** (`target/res5-mut/mutate.py`, kept on this laptop: each line broken alone, the tree compiled,
RES5Check run, the source restored; RES5Check 117 checks, about 12 s; the run's record `target/res5-mut/run-delta.txt`):

| mutation | red in |
|---|---|
| M1 `Game.retire` without the standing branch (the HO1 funnel) | 1, 2 |
| M2 no markdown on an exit row | 3, 4, 12, 13, 16, 18, 19 |
| M3 an exit's ask struck from the quote every month | 3, 4, 5, 8, 10, 12, 13, 14, 15, 16, 18, 19 |
| M4 fresh homes taken in at the least ask of the class's rows | 4, 13, 14, 16, 18, 19 |
| M5 Real Estate's ordinary pace beside an exit | 6 (the inventory refuses the listing past its vacant homes) |
| M6 the let homes listed first | 7 |
| M7 Real Estate bidding in a class it is selling | 8 |
| M8 a sale not taken off the exit row | 7, 10 |
| M9 the exits not saved | 2, and 3 throws (its fixture sets an ask through a snapshot) |
| M10 the tick not redenominated | 12 |
| M12 the ordinary rule on the city's totals | 1 |
| M13 no floor at the tick | 3, 12, 13 |
| M15 no markdown on a cohort row | 3, 16, 18, 19 |
| M16 a cohort's ask struck from the quote every month | 3, 8, 16, 18, 19 |
| M17 a cohort's inflow value not recorded | 3, 16, 19 (the value identity) |
| M18 an exit's inflow value not recorded | 4 (the value identity) |
| M19 `standingHeld` over the recipe's mix, not the classes held | 11 (`Unknown housing class` on a form never built) |
| M20 an exit's let homes counted in the class's supply | 7 |
| M21 a tenant's ask of its own exit home counted in the class's demand | 7, 15 |
| M22 a class's let homes one offer to its tenants, the last ask's (REV-RES5 1) | 14 |
| M23 a tenant's unmet ask of its exit home told to the class (REV-RES5 2) | 15 |
| M26 homes taken in at a quote under the tick, a cohort's and an exit's (`struck`, REV-RES5 4) | 17 |
| M28 a cohort's months listed not counted (REV-RES5 3) | 18, 19 |
| M29 rows keyed by their months listed, three a band to 21, meeting at the value-weighted ask (REV-RES5 3's mend) | 13, 16, 18, 19 |
| M30 the same bands meeting at the lower ask (1553f908f's, the delta look) | 13, 18, 19 |
| M31 the rows not keyed again after the markdown | 13, 19 |
| M32 no cap on a seller's rows | 13, 19 |
| M33 the cap's two asks meeting at the dearer | 19 |
| M34 the cap meeting the oldest pair, not the nearest | 19 |
| M35 the cap's cut not booked as markdown | 19 (the value identity) |

All were run on the delta look's tree (d1f94e245) but M19, run on 786f08f2c's, its line unchanged since. M11 (the bands not
capped), M14 (the band not set again on restore), M24 (the first band law) and M25 (rows meeting at the dearer ask) are retired
with the bands they broke; M29 and M30 put the bands back whole, and M33 is M25's law at the cap. The floor's other side, a class
with no quote left unstruck for its first listing, is HomeMarketCheck 18's: red on a2e5b3fa0, whose floor took a missing quote as
one and listed an estate at the tick. The strike's re-keying in the listing is HomeMarketCheck 18's too: without it a row struck
in the listing and homes taken in later that month at the same quote are two rows at one ask, and the restore refuses the save ("A
cohort is repeated").

## 5. Played: slot 6, 60 months at 0.5, 1 and 2% (a scratch copy, this laptop)

Jerus's slot 6 (month 2483, 19.1 million people; Real Estate holds 4,968,066 homes, every one let), copied to scratch and loaded
by a driver kept with this laptop's scratch (`Res5Played`): at load 2% of each form Real Estate holds is put up as an ORDINARY
exit through `HomeMarket.exit` (the call `Game.retire` makes), 99,256 homes in 7 rows, all of them let; then 60 months of the
whole game, MARKDOWN set per run. The rules themselves put nothing up in any run: the played city's Real Estate builds and
holds through all 60 months ("months the rules put homes up: 0"). The control is the same copy with nothing put up. The runs
are d1f94e245's, after the delta look's mend (rows keyed by their ask, ROWS_APART 12; the classes copied to scratch); the
earlier trees' runs are the last bullets.

| run | exit sold in 60 months | months listed (sold) | unsold at the end | carry of the unsold, 60 months | exits' markdown | quotes at the end / at load | cohorts sold; months listed; rows at most | month, mean |
|---|---|---|---|---|---|---|---|---|
| control, nothing put up | - | - | - | - | - | 0.928 | 113,967; 0.11; 2,864 | 1,075 ms |
| 0.5% | 67,299 (67.8%) | 33.0 | 31,957 | 70.8 M | 110.1 M | 0.717 | 115,308; 2.11; 10,619 | 1,180 ms |
| **1%** | 94,675 (95.4%) | 32.9 | 4,581 | 59.6 M | 168.2 M | 0.715 | 116,406; 2.20; 10,252 | 1,154 ms |
| 2% | 97,076 (97.8%) | 24.0 | 2,180 | 45.1 M | 226.6 M | 0.768 | 119,073; 1.78; 10,560 | 1,158 ms |

(money in the city's units; carry = the unsold exit homes' tax, common fee, owner's cost and heat, summed over the months; the
quotes weighted by Real Estate's homes, every class and the exit's classes within 0.0004 of each other.)

- **Who buys**: every exit home was let, so at first only its tenant may buy it (★8); the sales are the tenants who can fund their
  homes (about 1,000 a month) and, as tenants leave, the vacant ones to anyone. The months listed move little with the rate
  (24-33): the tenants' turnover sets them. The rate sets how much is left: 2% sells 98% in five years, 1% 95%, 0.5% 68%.
- **The quote**: the control's quotes drift to 0.93 in five years; with an exit they end at 0.72-0.77. The exit's homes are let
  at first and count for nothing (section 2); as tenants leave they stand empty for sale, the class's supply over its funded
  demand, and the quote leans down (HO1's pressure, 4% a month at most). That is the overhang read as HO1 reads any empty home
  for sale, not a fake trade: no title, cash or lender's value moves with it (nothing outside `HomeMarket` reads the quote; the
  lender values a home at V_L), and it moves only the asks new sellers strike. The 2% run ends with the quote highest because the
  overhang is gone soonest.
- **The rows** (the delta look's "measure it on the slot 6 copy"): a cohort row is a seller kind, a household cell, a class,
  insured or not, and an ask, and a lot one per class, kind and ask. The cohorts' rows at most: 10,252-10,619 with an exit and
  2,864 in the control under ROWS_APART; 11,644-13,447 and 6,735 with no cap (asks to the bit at every age, the same figures to
  within 0.2% sold); 5,239-5,574 and 2,152 under 1553f908f's bands; 533 on main (the A/B below). They are many, and each small:
  the control's most, month 2534, held 376 homes in 2,864 rows, a household cell's share of a month's estates or leavers each;
  the cap takes 9-21% off the counts with an exit and 57% off the control's, and holds the "everything" city's (55,353
  uncapped, section 2) to twelve a seller and class, SaveFileCheck passing in its heap. The exits stay 7 rows: one put-up, one ask
  a form.
- **The cohorts**: estates, leavers and defaults now compete with the exit and wait longer (0.11 -> 1.8-2.2 months listed: a home
  sold in the month it came in was listed no full month).
- **Main against the branch, nothing put up** (a second driver, `Res5Time`, on the same copy, 60 months each, back to back on
  this laptop beside other builders, on d1f94e245's classes): a month 701 ms on main, 704 ms on the branch (0.4%, inside this
  laptop's noise; the first month after the load 22.7 and 22.6 s, AP14's). Cohort rows at most 533 on main and 2,864 on the
  branch, homes waiting at most 447 and 448; sold over the 60 months 113,972 and 113,967; the quotes at the end 0.934 and 0.928.
  With nothing put up the branch's estates and leavers sell as main's do; their rows are more because each month's homes keep
  their own ask.
- **Under the bands** (1554ab747's tree, 1553f908f's code, whose meetings at the lower ask the delta look found): 33.3% sold at
  0.5%, 51.0% at 1% and 97.2% at 2%, 22-27 months listed; the quotes at the end 0.911 (control), 0.694, 0.644 and 0.736. The 1%
  runs stay close to about month 2509 (73,337 and 70,234 exit homes unsold); from there the bands kept 6,500-7,300 cohort homes
  listed to the end, where with rows keyed by their ask they fell from 10,204 at month 2519 to 281 at 2539; the offered supply over the funded demand
  leaned the bands' quotes down further (0.644 at the end against 0.715), so the exit's schedule, the same in both runs, stood
  1.12-1.23 times the quote from month 2519 and sold 300-700 homes a month, against 1,700-2,500 with the asks keyed. Why the band
  meetings, which cut asks, left more cohort homes listed is not traced: they cut cohort asks past their own schedule (cohort
  markdown 19.8 M against 12.5 M), and the exits' rows are the same 7 in both.
- **Before the fix** (the same 1% run with the let homes counted as supply, kept as `prefix/` on scratch): 61.4% sold, but the
  exit classes' quotes fell 4% a month from the first month, to about a third by month 33, the exit asking 2.3 times it; every
  estate and leaver in those classes struck its ask there. That is the fault section 2's call mends (RES5Check 7, M20 and M21).
- **Before the review's mends** (786f08f2c's tree, the same copy and driver; a cohort's months then its months held, so its
  months column read 1.66 in the control and 2.2-3.2 with an exit): sold 36.4% at 0.5%, 57.7% at 1% and 96.9% at 2%; the quotes
  at the end 0.922 (control), 0.677, 0.623 and 0.744; cohort rows at most 1,969 to 4,983. Its A/B, 666 ms on main and 684 on the
  branch, had the branch's cohorts waiting (homes at most 3,722 against 447): their meetings then lifted asks (REV-RES5's third
  finding), so they stood dearer than the falling quote.
- **The markdown stays 1%**, the spec's selected start (section 6.2): the played evidence still leans to 2% (98% sold against 95,
  the carry 45 M against 60 M, the quote higher at the end), but by less than under the bands, and it is one city, one shock no
  rule made and one path per rate; the spec keeps 2% as the sensitivity case. A faster distressed markdown is the natural next
  calibration (calls, section 7).

## 6. Saves

The new saved fields: each cohort's and each exit's `ask`, the exits (`HomeMarket.Snapshot.exits`), and the tick. `SaveFileCheck`'s
homes case now carries a distressed exit and checks the exits, the tick and every row's ask and months across the save (section 4).
No format bump: a save from before RES5 has no ask, no exit and no tick; its cohorts, one row per seller and class as main kept
them, strike their asks from the class quote at their first listing (`list()`), and the tick reads 0 and is set to ASK_TICK. So an old city's waiting
estates and leavers start again at the going price, not at main's `quote x max(.8, 1 - .01 x months)`: up to a quarter dearer (one
listed 20 months or more asked .8 of it), then 1% less a month. That is the new rule read from the old record, not a wrong reading, so no conversion code.

## 7. Calls and what is left

- The Real Estate page (the exits, their asks and markdowns, the time on market) is REU1's, already queued after RES5; the flows it
  needs are on `HomeMarket` (EXIT_* and COHORT_* homes and values, MARKDOWN_EXITS and MARKDOWN_COHORTS, the rows' asks and months).
- SD1 (the scrapping wording) has shipped; RES5 keeps homes out of the scrap path altogether (`Game.retire` sends them to the sale).
- HO1's own occupied listing (`lo`) still counts in the class's supply, and its tenants' asks in its demand: bounded by SELL_PACE and
  stopped at the reserve, it cannot hold the quote down; left as HO1 tuned it (design, section 2).
- REV-RES5 (Codex, on 786f08f2c) found four P1s; each is mended with a check caused through the path the player reaches, red on
  786f08f2c's `HomeMarket` (9 checks) and green after (RES5Check 14 to 17; design, section 2). ★ A class's tenants are spread over
  its let homes at their asks by their supply: a tenant lives in one home, at one ask, and the class's tenants are at each ask as
  its homes are, which is what the aggregate can know of them.
- REV-RES5's delta look (on 1553f908f) found one P1: rows that met at the lower ask cut younger homes faster than their own
  markdown, and at the cap to the tick. Mended (section 2): rows keyed by their ask, meeting only at one ask; a seller keeps 12
  asks of a class, past which the two nearest meet at the lower (no ask rises; a meeting cuts the dearer row at most to the next
  ask below, in a steady market a month's markdown, once a home). RES5Check 18 causes both of the reviewer's cases (4 checks red on
  1553f908f, green after), 19 the cap; HomeMarketCheck 29's meeting is meanAsk's again. ★ The cap, and twelve: the laws to the
  letter bound no count (section 2), and the uncapped tree ran SaveFileCheck's city out of heap.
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
  listed at it, their own row, and do not hide the older ones' cuts. Homes keep their own price and their own cuts, except that a
  seller already asking twelve prices for one kind of home lets its two nearest meet at the lower. A tenant is offered its own
  home at the ask of the row it is in.
- **Only a buyer who can pay moves anything.** An empty home goes to any household that can fund it; a let home only to its own
  tenant, who keeps living there (a tenant who cannot afford it stays a tenant). A home at a cent can still go unsold, held and
  maintained. A sale that fetches less than the debt the home secured is paid up from Real Estate's own cash, or it does not
  happen; a landlord's price cut is never an insurance claim or a loss to the bank.
  Homes offered only to the tenants living in them do not lower the going price of their kind; empty homes for sale do.
