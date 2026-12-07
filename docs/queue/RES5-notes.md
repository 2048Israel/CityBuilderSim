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
- ★ **Ask bands, not one row** (the law as REV-RES5's third finding left it): a row is keyed by its band. Band 0 is homes never
  yet listed; after it a row's months listed in steps of COHORT_AGE_STEP (3), 1 to 3, 4 to 6, up to 19 to 21 and over
  (COHORT_AGE_CAP): 8 in all. A cohort's months are its months listed, counted as the month marks it down, as an exit's are (they
  were its months held; `COHORT_MONTHS_SOLD`, "months listed", now says what it counts). So fresh homes join only a row never
  marked down, and one listing month takes a row out of band 0 for good. Under the first law (band 0 = 0 to 2 months held) a fresh
  inflow a month or two after a markdown averaged into the marked-down row: 99 and 120 in equal homes became 109.5, the continuing
  homes' ask raised.
- ★ **Rows that meet take the lower ask** (`lowerAsk`; they met at their value-weighted ask): rows meet when two band-0 intakes
  come in one month at one quote (equal asks: nothing moves), when a row ages into a band another holds, and at the cap band. The
  dearer row's homes are cut to the cheaper's, and the cut is booked as markdown (`MARKDOWN_COHORTS`, `MARKDOWN_EXITS`), so the
  value identities hold to the cent and no meeting raises an ask. The cut is bounded: the two rows were struck within a band's
  months of each other, so it is the quote's move over at most 3 months plus at most 2 markdowns; the merged row keeps the older
  months.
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
- **A class's let homes in several bands are several offers to its tenants** (REV-RES5 1): `search()` kept one ownable offer per
  class, the last, so a fresh, dearer band hid an older, cheaper one from every sitting tenant. Each class now keeps all its let
  offers, and a tenant group is spread over them by their supply (`Shopper.ask`): a tenant who can pay only the older band's ask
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

**RES5Check** (new, `AllChecks.HARNESSES` beside HomeMarketCheck; 101 checks, about 11 s): one section per caused-acceptance item, each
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
| 14 | (REV-RES5 1) a class all let, an exit put up and listed COHORT_AGE_STEP months, its ask set to .6 of the quote, then another put up at the quote: two let offers to the class's tenants. Tenants with the least down payment for the older band's ask and not the fresh one's, the class's exit lots alone on the market, buy all of the older band's lot and nothing of the fresh one's (on 786f08f2c they bought nothing: the fresh band was their only offer) |
| 15 | (REV-RES5 2) twin cities, a class all let and an exit put up at .4 of the least quote of any class, 1,000 tenants who can pay it in one twin, through the month's own steps (`list`, `search`, `closeMonth`, `strikeTrades`): the lot sells out, the class's `wanted` is 0 in both twins, and the quotes are equal to the bit (on 786f08f2c the tenants left over were the class's demand and its quote leant over its twin's) |
| 16 | (REV-RES5 3) leavers' homes taken in each month in one class and exits put up each month in another, three months, the quotes 20% dearer before the second and the third: each one's oldest row asks no more than its last ask less the markdown, and the cohorts' and the exits' value identities hold (on 786f08f2c the fresh, dearer homes averaged into the marked-down row and raised its ask) |
| 17 | (REV-RES5 4) a class quoted at .4 of the tick: an exit put up there asks the tick; a leaver's homes taken in by the month ask the tick and sell at it or not at all; the exit's homes, bought by a household with the least down payment (an insured loan; Real Estate's spare cash funds the short sale, section 9), close at the tick (on 786f08f2c the asks and the close were at .4 of the tick) |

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
- After REV-RES5 (its third finding, the band law): `HomeMarketCheck` 29's band steps are the new law's (band 0 never listed, then
  1 to 3 months, 4 to 6, ...), and its meeting check is `lowerAsk`'s (rows meet at the lower ask); `HomeMarketCheck` 18's accrual
  ("a month older") now holds the months the same, as a row's months are counted when the month marks it down, not at accrual;
  `RES5Check` 4, 5 and 10 find their rows by `band(months listed)`, not by the band the first law gave them.
- `HousingMarketCheck` (the doubled-door retirement, and the closed-debt vacant form): `limitSpareRetirement` was 0 for a home (HO1
  held every one); now a rule sells homes standing, so the limit is what Real Estate holds outside its sale, and `mayRetire` is
  still false (no demolition), `sellsStanding` true.

**Each guard red by mutation** (`target/res5-mut/mutate.py`, kept on this laptop: each line broken alone, the tree compiled,
RES5Check run, the source restored; RES5Check 101 checks, about 11 s):

| mutation | red in |
|---|---|
| M1 `Game.retire` without the standing branch (the HO1 funnel) | 1, 2 |
| M2 no markdown on an exit row | 3, 4, 12 |
| M3 an exit's ask struck from the quote every month | 3, 4, 5, 8, 10, 12, 14, 15, 16 |
| M4 fresh homes merged into the oldest row | 4, 14 |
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
| M17 a cohort's inflow value not recorded | 3, 16 (the value identity) |
| M18 an exit's inflow value not recorded | 4 (the value identity) |
| M19 `standingHeld` over the recipe's mix, not the classes held | 11 (`Unknown housing class` on a form never built) |
| M20 an exit's let homes counted in the class's supply | 7 |
| M21 a tenant's ask of its own exit home counted in the class's demand | 7 |
| M22 a class's let homes one offer to its tenants, the last band's (REV-RES5 1) | 14 |
| M23 a tenant's unmet ask of its exit home told to the class (REV-RES5 2) | 15 |
| M24 the first band law: three months a band from intake (REV-RES5 3) | 16 (the fresh homes join the row listed a month or two) |
| M25 rows that meet take the dearer ask (REV-RES5 3) | 16 |
| M26 homes taken in at a quote under the tick, a cohort's and an exit's (`struck`, REV-RES5 4) | 17 |
| M28 a cohort's months listed not counted (REV-RES5 3) | 16 |

M3, M4, M11, M17, M18, M22 to M25 and M28 were run on the mends (a2e5b3fa0's tree; M3, M11, M17 and M18's lines changed with them,
M11's to the new band function), M26 on 1554ab747's; the rest on 786f08f2c's, their lines unchanged since. The floor's other side,
a class with no quote left unstruck for its first listing, is HomeMarketCheck 18's: red on a2e5b3fa0, whose floor took a missing
quote as one and listed an estate at the tick.

## 5. Played: slot 6, 60 months at 0.5, 1 and 2% (a scratch copy, this laptop)

Jerus's slot 6 (month 2483, 19.1 million people; Real Estate holds 4,968,066 homes, every one let), copied to scratch and loaded
by a driver kept with this laptop's scratch (`Res5Played`): at load 2% of each form Real Estate holds is put up as an ORDINARY
exit through `HomeMarket.exit` (the call `Game.retire` makes), 99,256 homes in 7 rows, all of them let; then 60 months of the
whole game, MARKDOWN set per run. The rules themselves put nothing up in any run: the played city's Real Estate builds and
holds through all 60 months ("months the rules put homes up: 0"). The control is the same copy with nothing put up. The runs
are 1554ab747's, after REV-RES5's mends (the classes copied to scratch; a2e5b3fa0's, before the floor's fix for a class with no
quote, gave the same figures to the home and the cent, every class of the played city being quoted); 786f08f2c's, before the
mends, are the last bullet.

| run | exit sold in 60 months | months listed (sold) | unsold at the end | carry of the unsold, 60 months | exits' markdown | quotes at the end / at load | cohorts sold; months listed; rows at most | month, mean |
|---|---|---|---|---|---|---|---|---|
| control, nothing put up | - | - | - | - | - | 0.911 | 115,373; 0.47; 2,152 | 1,070 ms |
| 0.5% | 33,037 (33.3%) | 21.9 | 66,219 | 79.1 M | 122.7 M | 0.694 | 114,432; 2.61; 5,574 | 1,106 ms |
| **1%** | 50,633 (51.0%) | 27.1 | 48,623 | 73.2 M | 200.7 M | 0.644 | 113,101; 1.98; 5,267 | 1,077 ms |
| 2% | 96,472 (97.2%) | 25.6 | 2,784 | 48.3 M | 237.8 M | 0.736 | 119,468; 2.43; 5,239 | 1,121 ms |

(money in the city's units; carry = the unsold exit homes' tax, common fee, owner's cost and heat, summed over the months; the
quotes weighted by Real Estate's homes, every class and the exit's classes within 0.0004 of each other.)

- **Who buys**: every exit home was let, so at first only its tenant may buy it (★8); the sales are the tenants who can fund their
  homes (about 1,000 a month) and, as tenants leave, the vacant ones to anyone. The months listed hardly move with the rate
  (22-27): the tenants' turnover sets them. The rate sets how much is left: 2% sells 97% in five years, 1% 51%, 0.5% 33%.
- **The quote**: the control's quotes drift to 0.91 in five years; with an exit they end at 0.64-0.74. The exit's homes are let
  at first and count for nothing (section 2); as tenants leave they stand empty for sale, the class's supply over its funded
  demand, and the quote leans down (HO1's pressure, 4% a month at most). That is the overhang read as HO1 reads any empty home
  for sale, not a fake trade: no title, cash or lender's value moves with it (nothing outside `HomeMarket` reads the quote; the
  lender values a home at V_L), and it moves only the asks new sellers strike. The 2% run ends with the quote highest because the
  overhang is gone soonest.
- **The cohorts**: estates, leavers and defaults now compete with the exit and wait longer (0.47 -> 2.0-2.6 months listed: a home
  sold in the month it came in was listed no full month); the ask bands hold more rows while they wait (at most 5,200-5,600,
  against 2,152 in the control; a row is a seller kind, a household cell, a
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
- **Before the review's mends** (786f08f2c's tree, the same copy and driver; a cohort's months then its months held, so its
  months column read 1.66 in the control and 2.2-3.2 with an exit): sold 36.4% at 0.5%, 57.7% at 1% and 96.9% at 2%; the quotes
  at the end 0.922 (control), 0.677, 0.623 and 0.744; cohort rows at most 1,969 to 4,983; the control's month 1,088 ms. After them
  the 1% run's exit sells 6,600 fewer and the cohorts 4,200 more (most likely as rows that meet now take the lower ask, so the
  estates and leavers stand cheaper beside the exit's vacant homes; not traced); one path each, the same picture: the rate sets what
  is left, the tenants the months.
  The A/B above was measured on 786f08f2c's tree; on this laptop the control's month is 1,070 ms after the mends against 1,088 ms
  before, in the same driver (load noise either way).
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
- REV-RES5 (Codex, on 786f08f2c) found four P1s; each is mended with a check caused through the path the player reaches, red on
  786f08f2c's `HomeMarket` (9 checks) and green after (RES5Check 14 to 17; design, section 2). ★ A class's tenants are spread over
  its bands' let homes by their supply: a tenant lives in one home, in one band, and the class's tenants are in each band as its
  homes are, which is what the aggregate can know of them. ★ Rows that meet take the lower ask, the cut booked as markdown and
  bounded by a band's months (section 2): no meeting lifts an ask, which is what the finding asks.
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
  listed at it, their own row, and do not hide the older ones' cuts; once they have been listed about as long as older homes of
  the same seller and kind, the two ask the lower of their prices. A tenant is offered its own home at the ask of the row it is
  in.
- **Only a buyer who can pay moves anything.** An empty home goes to any household that can fund it; a let home only to its own
  tenant, who keeps living there (a tenant who cannot afford it stays a tenant). A home at a cent can still go unsold, held and
  maintained. A sale that fetches less than the debt the home secured is paid up from Real Estate's own cash, or it does not
  happen; a landlord's price cut is never an insurance claim or a loss to the bank.
  Homes offered only to the tenants living in them do not lower the going price of their kind; empty homes for sale do.
