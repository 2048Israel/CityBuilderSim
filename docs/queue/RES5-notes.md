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
  and every row listed and unsold at the month's end asks MARKDOWN (1%) less next month, never under the tick (today's cent at the
  founding's level, scaled by a redenomination with the asks). The quote no longer moves an exit's ask: inflation cannot lift it.
- ★ **Rows keyed by their ask, every ask a point of one grid** (REV-RES5's third finding, its delta look on 1553f908f, and its
  second on 80cfab01a): a row is a seller (its kind, household cell and insurance; an exit's intent), a class and an ask, and rows
  meet only where their asks agree to the bit (`rekey()`, after each markdown), at their value-weighted ask (`meanAsk`), which then
  moves neither. Every ask is a point of a geometric grid tied to the tick, `askAt(n)` = tick x (1 / (1 - MARKDOWN))^n: a fresh ask
  is the dearest point at or under the quote (`gridFloor`), and the markdown moves an ask one point down, the point under it
  exactly (`gridFloor(ask x (1 - MARKDOWN))`), so rows at one point stay at one point. ★ Homes coming in join their seller's row of
  the class at the dearest point at most JOIN_STEPS (2) under their own (`entering()`), never one over it, else a row of their own;
  the row's months listed are then its homes' mean (`monthsOf`), the fresh ones bringing none. A lot is a seller kind's rows of a
  class at one ask, so a class's lots are its sellers' points, kind by kind, and household cells at one point are one lot.
- ★ **The two bounds** (the second delta look's law: real sellers cut in steps of a few percent, so a bounded extra cut is
  acceptable if it is a stated number, proved and asserted; no ask may ever rise):
  - *The extra cut, per home:* a home's ask is its own schedule (the quote it came in at, less MARKDOWN for each month listed) less
    under JOIN_STEPS + 1 markdowns, never over it, fixed at intake for its life. Proof: the grid point at or under the quote is
    over the quote x (1 - MARKDOWN) (the next point up is over the quote); the join moves it at most JOIN_STEPS points down; each
    month after moves the ask one point, the factor (1 - MARKDOWN) exactly, as the schedule moves; rows meet only at one ask, which
    moves neither; and a reform scales the grid with the tick (below). At 1% and JOIN_STEPS 2: less than 1 - .99^3 = 2.9701% exactly, once, at
    intake. No ask ever rises; at the tick an ask is held there, above its schedule. RES5Check 19 tracks every intake of a seller
    putting homes up beside its own rows every month for ten years (a leaver's and an exit's; the quote steady two years, then 5%
    up a month for one, 4% down a month for one, then a walk of up to 6% a month either way): every month each intake's ask stood
    0.970857 to 0.999911 of its schedule (the bound .99^3 = 0.970299, never reached), and no seller's row rose.
  - *The row count, per seller and class:* rows at distinct points, so at most the grid's points from the tick to the seller's
    dearest ask; a month's homes add at most one row, and at a steady quote one every JOIN_STEPS + 1 months (a row is j points under
    the fresh point j months on, so the next two months' homes join it: RES5Check 19, 8 rows a side in 24 steady months, the bound
    8). Rows leave when sold out, and all of a seller's meet at the tick. A quote falling faster than the markdown strikes each
    month's homes under every row before, so they meet none: no rule with a bounded cut can meet them (two asks meeting lift one or
    cut the other by their gap), and a seller then holds a row for each month of the fall until its homes sell or reach the tick
    (RES5Check 13's city, every form put up every month as its quotes fell: 18 rows of a class and intent in 18 months, 1,134 rows
    of 32 classes at most).
  - *Measured:* SaveFileCheck's "everything" city (month 154, 121 household cells) at most 22,586 rows holding 6.02 homes, 40 for
    one seller, the harness finishing in its 2 GB heap (with asks to the bit and no grid: 55,353 rows, 87 a seller, out of heap);
    slot 6 at most 7,406-9,896 cohort rows with an exit put up and 1,608 in the control (section 5; 10,252-10,619 and 2,864 under
    the cap, 533 on main). Rows are many and each small (the everything city's held 0.0003 homes on average): a household cell's
    share of a month's estates, leavers or defaults, sold off pro rata with the lot it is in.
  - ★ *JOIN_STEPS 2:* 0 joins nothing (a row a month, as asks to the bit, 55,353 above); 1 halves the rows at a steady quote; 2
    makes them a third for an extra cut under 2.9701%, once, about one of the few-percent steps a real seller takes; more buys fewer
    rows only at a steady quote, at a dearer cut for every home.
- **Why not the cap** (the second delta look's first P1): ROWS_APART met a seller's two nearest asks at the lower once it held
  twelve; a met row could be the dearer again when another ask arrived below it, so the same homes were cut again and again, and
  thirteen asks far apart cut the dearer by their gap, far past 1%; RES5Check 19's old check stopped at the first meeting. The cap
  and its dials are gone; RES5Check 19 is now the ten-year track above.
- **A currency reform changes no market** (its second P1): `redenominate()` scales the tick, sets each ask on the grid to its own
  point of the new grid (an ask off it, a fixture's, scaled), keys the rows (on the grid, distinct points before are distinct
  after, so none meet), with no cap and no markdown, and scales every account and flow once. Under the cap the reform keyed the
  rows with it after scaling the asks and before the flows, so a thirteenth row put up since the month's keying was cut at the
  reform, in the new money, and the cut scaled again with the flows. RES5Check 20 causes it (twelve rows keyed by the month, a
  thirteenth put up since, then `redenominate(1e-3)`), red on 80cfab01a's classes (a scratch copy of the section without its grid
  check: 13 rows became 12, the listed value 673.783 became 0.671057 for 0.673783, the markdown flow 5.89009 became 0.00589282
  for 0.00589009; 4 of its 6 checks red), green after.
- ★ **Money is neutral to the grid: the tick is today's cent at the founding's level** (the ALL dry run on d801fa34f, PriceLevelCheck's
  four twins). `ASK_TICK` was .01, today's cent, in a city founded at 1900's prices (`PriceLevel.FACTOR` .02588): the grid it anchors
  lay 363.58 steps of the markdown under today's, its points .58 of a step off those of the same city at today's prices, so the
  twins struck their asks on points apart and parted from month 6 to 9 (worst 4.78e-05 of Real Estate's cash, every twin). Now
  `ASK_TICK = PriceLevel.atFounding(.01)`, as `Game.CENTS_PER_UNIT` and every founding constant carry the factor (EP1). A city at k
  times the prices then has k times the tick, `gridFloor(k q) = k gridFloor(q)` up to one product's rounding, the same point n for
  every ask, and the same rows. The tick stays a stored figure: founded at the level, scaled by each reform, saved; a reload reads
  it back and strikes the same next ask (RES5Check 11). An old save holds no tick, and its 0 reads as the founding's cent in the
  city's own money, `ASK_TICK x 1 / unit` (`HomeMarket.restore(s, unit)`, `Denomination.getUnit()` restored first, at both of
  `Game.readTheSave`'s restores), exactly what a reform since RES5 would have made of it (`redenominate()`'s `tick *= 1 / factor`)
  and the unit the load seeds every founding constant at (`seedMoneyConstants()`). That is a default read from what the save
  holds, not conversion code, so no format bump (REV-RES5's look at b7577c7bf: the founding's cent as it stood put a city reformed
  1,000:1 before RES5 on a floor and a grid a thousand times its money's). RES5Check 22 causes it: section 11's village, an exit
  marketed two months, a 1,000:1 reform and a month in the new money, saved; the city that kept its tick and the same save with
  the market's tick taken out load to one tick (2.58835e-07, the founding's cent over 1,000), one market and the same next month,
  to the bit; red on b7577c7bf's `HomeMarket` and `Game` (its 3 checks: the old save's tick 2.58835e-04). Derived from the level
  instead of stored, the tick would need the reforms' product saved to reproduce it: a field more, for the same figure. RES5Check 21 causes the law: the same city in JVMs of its own at the founding's
  level, today's and 25 times today's, homes put up for 36 months at a quote steady, rising, falling and wandering. The same point
  for each of its 469 rows over the 36 months, the asks within 2.22e-16 (PriceLevelCheck's 1e-9 untouched), red on a661d82a9's `HomeMarket`
  (its 8 checks but the fixture's: the rows differ in number, 445 against 471 and 451).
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
- **The tick at intake** (REV-RES5 4): a cohort's ask is struck at intake, and an exit's at `exit()`, at the quote's grid point,
  never under the tick (the grid's first point), as the first listing strikes one (`struck`); a class with no quote yet leaves them unstruck for the first listing, as before. A positive quote under the tick struck an ask under it that nothing raised: the listing repairs only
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

**RES5Check** (new, `AllChecks.HARNESSES` beside HomeMarketCheck; 124 checks, about 12 s): one section per caused-acceptance item, each
fixture causing its condition (`HomeMarketCheck.homeCity` with every form at 40 structures, nobody buying, unless named).

| section | what it causes and proves |
|---|---|
| 1 | six loss months in a glut: the ordinary rule plans, `Game.retire` (through `retireForCheck`) puts the homes up as ORDINARY exits; structures, Real Estate's land, the old steel, its till and every `MoneyAudit` pool unchanged; its own book's room falls; the month lists the exit and no ordinary lot |
| 2 | 24 loss months, overdrawn: the distress rule the same, DISTRESSED, the intent kept across a restore |
| 3 | an exit unsold eight months: struck at the quote's grid point, its ask x (1 - MARKDOWN) each month exactly (a point down the grid), the quote's 10% rise ignored, the markdown flow = homes x cut, no sale, every title held; at the tick it stays, held; an estate's homes taken in (the month's `takeIn`) the same, and the cohorts' value identity |
| 4 | a row listed three months, the quote up 20%, more homes put up: a row of their own at the quote's grid point, the old row's markdown all the same, the class mean up by composition, the markdown its own flow, value = before + in - sold - markdown |
| 5 | nobody with savings: at a cent a home nothing sells, two months of the market leave the row whole and held; the control (savings, the bank's room) buys one |
| 6 | the quotes lifted so Real Estate lists at its pace: with an exit the class lists the exit's homes once and no ordinary lot; other classes as before |
| 7 | half the class let, the exit past its vacant homes: vacant first, the rest with their tenants; a tenant without the down payment refuses and stays let; one with it buys its home (let -> owner-occupied); a vacant one sold is lived in by its buyer; both off the row. Twin cities six months: a class all let and all for sale keeps its twin's quote to the bit, a class all empty and all for sale leans under its twin's; a tenant's ask of its own exit home is not the class's demand, an ask of an empty one is (section 5's fault) |
| 8 | lean costs and its homes let (a positive V_L): with no exit Real Estate buys an estate's lot at a fifth of the quote (the control); with an exit of the class it buys none; a household buys an exit home at a fifth of the quote |
| 9 | Real Estate owing 1e9: with no spare cash the short sale is refused, nothing moved; with it the sale closes, the released debt prepaid in full, the gap from its till, no insurance claim and no loss flow |
| 10 | a partial sale leaves the rest at the ask; the last takes the rest; the row ends at the markdown; the sales' value and months listed |
| 11 | the live village (`ownerVillage`, buying on) four months into marketing an exit, saved to slot 10 on scratch and loaded: the rows the same, and the next month the same to the bit; and the village's nine forms never built: none held, none put up, `limitSpareRetirement` 0, no fault (the played city's fault, section 5) |
| 12 | `redenominate(1e-3)`: the asks and the tick scale; an ask falls to the new tick |
| 13 | 36 months of exits of every form, the intents in turn (18 months each), the quotes falling: no two rows of a class and intent at one ask, every ask a grid point, a class and intent at most a row a month it put homes up in and at most the grid's points from the tick to its dearest ask (18 of 18, 1,134 rows at most, 32 classes); then every row set an ask of its own within a markdown of the tick: a month on, one a class and intent, at the tick; a thousand structures' worth makes as many rows as one |
| 14 | (REV-RES5 1) a class all let, an exit put up and listed three months, its ask set to .6 of the quote, then another put up at the quote: two let offers to the class's tenants. Tenants with the least down payment for the older row's ask and not the fresh one's, the class's exit lots alone on the market, buy all of the older row's lot and nothing of the fresh one's (on 786f08f2c they bought nothing: the fresh row was their only offer) |
| 15 | (REV-RES5 2) twin cities, a class all let and an exit put up at .4 of the least quote of any class, 1,000 tenants who can pay it in one twin, through the month's own steps (`list`, `search`, `closeMonth`, `strikeTrades`): the lot sells out, the class's `wanted` is 0 in both twins, and the quotes are equal to the bit (on 786f08f2c the tenants left over were the class's demand and its quote leant over its twin's) |
| 16 | (REV-RES5 3) leavers' homes taken in each month in one class and exits put up each month in another, three months, the quotes 20% dearer before the second and the third: each one's oldest row asks its last ask less the markdown, exactly (was "no more than", which the delta look found too weak), and the cohorts' and the exits' value identities hold (on 786f08f2c the fresh, dearer homes averaged into the marked-down row and raised its ask); fresh homes a month and two after the first markdown are a lot of their own at their quote |
| 17 | (REV-RES5 4) a class quoted at .4 of the tick: an exit put up there asks the tick; a leaver's homes taken in by the month ask the tick and sell at it or not at all; the exit's homes, bought by a household with the least down payment (an insured loan; Real Estate's spare cash funds the short sale, section 9), close at the tick (on 786f08f2c the asks and the close were at .4 of the tick) |
| 18 | (the delta look) one class, a leaver's homes (the month's intake) and an exit's: taken in at the quote, then a month later at 1.2 times it: a month on they ask their own grid points less a point a month listed (97.88 after two months and 118.48 after one, per 100 of the first quote: under 98.01 and 118.80 by less than a step), each row on its own schedule; and beside a leaver's and an exit's row already at the tick, listed 100 months, homes put up at the quote ask its grid point less a point a month for every one of 30 months. Red on 1553f908f (4 checks: the younger asked 98.01; the entering rows met the tick after 18 months), the fixtures green there |
| 19 | (the second delta look) one class, ten years: a leaver's tenth of a home every month and an exit's structure every month while titles last (27 months), the quote 50 times the class's (nobody buys), steady 24 months, then 5% up a month for 12, 4% down for 12, then a seeded walk of up to 6% a month: every month each intake's homes are where the rule puts them (a model of points and homes, matched to the bit), each intake's ask within (0.970299, 1] of its own schedule, a cut under 1 - .99^3 = 2.9701% (measured 0.970857 to 0.999911), no seller's dearest point rose, at most 8 rows a side in the 24 steady months (the bound), and never more than the grid's points. Then a tenth of a home listed a month and three tenths joining it: one row, its months the homes' mean (1), not the oldest's (2) |
| 20 | (the second delta look) a seller's twelve exit rows of a class 10% apart, keyed by the month, a thirteenth put up since, then `redenominate(1e-3)`: the 13 rows and their homes and months the same, every ask scaled once and on the new grid, the tick scaled, every flow scaled once and no markdown booked, and what the rows ask foots before and after. Red on 80cfab01a (a scratch copy without the grid check: 4 of 6) |
| 21 | (the ALL dry run) the same city at the founding's level, at today's prices and at 25 times them, each in a JVM of its own (`cbs.priceLevel`), a leaver's tenth of a home a month and an exit every third for 36 months from a set quote (`LEVEL_QUOTE`, the fixture city's own quotes rest on literals): every row the same point, months and homes, every ask and the tick its level times the founding's within PriceLevelCheck's tolerances (worst 2.22e-16); red on a661d82a9's `HomeMarket` (8 of 9) |
| 22 | (REV-RES5's look at b7577c7bf) section 11's village, an exit two months, `reformCurrencyForTest(1000)`, a month, saved (slot 10 of its scratch files); the same save with `homeMarket.tick` removed (slot 11, as a save from before RES5): one tick, the founding's cent over 1,000, to the bit, one market, the same next month; red on b7577c7bf (3 of its 7) |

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
- After its second look (the ask grid, section 2): each check that read a fresh ask as the quote reads it as the quote's grid
  point (`gridFloor`, under it by less than a step): `HomeMarketCheck` 18's estate lot, `RES5Check` 3's and 4's fixtures and
  fresh row, 16's fresh lots. `RES5Check` 13's bound is the grid's (at most a row a month put up and the grid's points), not
  ROWS_APART; 18's figures are grid points (97.88 and 118.48 for 98.01 and 118.80, under them by less than a step); 19 is the
  ten-year track, the cap's check gone with the cap.
- `HousingMarketCheck` (the doubled-door retirement, and the closed-debt vacant form): `limitSpareRetirement` was 0 for a home (HO1
  held every one); now a rule sells homes standing, so the limit is what Real Estate holds outside its sale, and `mayRetire` is
  still false (no demolition), `sellsStanding` true.

**Each guard red by mutation** (`target/res5-mut/mutate.py`, kept on this laptop: each line broken alone, the tree compiled,
RES5Check run, the source restored; RES5Check 124 checks; the run's record `target/res5-mut/run-grid.txt`, the cap's run
`run-delta.txt` beside it):

| mutation | red in |
|---|---|
| M1 `Game.retire` without the standing branch (the HO1 funnel) | 1, 2 |
| M2 no markdown on an exit row | 3, 4, 16, 18, 19 |
| M3 an exit's ask struck from the quote every month | 3, 4, 5, 8, 10, 12, 13, 14, 15, 16, 18, 19, 20 |
| M4 fresh homes taken in at the least ask of the class's rows | 4, 13, 14, 16, 18, 19, 20 |
| M5 Real Estate's ordinary pace beside an exit | 6 (the inventory refuses the listing past its vacant homes) |
| M6 the let homes listed first | 7 |
| M7 Real Estate bidding in a class it is selling | 8 |
| M8 a sale not taken off the exit row | 7, 10 |
| M9 the exits not saved | 2, and 3 throws (its fixture sets an ask through a snapshot) |
| M10 the tick not redenominated | 12, 20 |
| M12 the ordinary rule on the city's totals | 1 |
| M13 no floor at the tick (`gridFloor` under it) | 3, 12, 13, 17 |
| M15 no markdown on a cohort row | 3, 16, 18, 19 |
| M16 a cohort's ask struck from the quote every month | 3, 16, 18, 19 |
| M17 a cohort's inflow value not recorded | 3, 16 (the value identity) |
| M18 an exit's inflow value not recorded | 4, 20 (the value identity) |
| M19 `standingHeld` over the recipe's mix, not the classes held | 11 (`Unknown housing class` on a form never built) |
| M20 an exit's let homes counted in the class's supply | 7 |
| M21 a tenant's ask of its own exit home counted in the class's demand | 7, 15 |
| M22 a class's let homes one offer to its tenants, the last ask's (REV-RES5 1) | 14 |
| M23 a tenant's unmet ask of its exit home told to the class (REV-RES5 2) | 15 |
| M26 homes taken in at a quote under the tick, a cohort's and an exit's (`struck`, REV-RES5 4) | 3, 4, 16, 17, 19, 20 |
| M28 a cohort's months listed not counted (REV-RES5 3) | 18, 19 |
| M29 rows keyed by their months listed, three a band to 21, meeting at the value-weighted ask (REV-RES5 3's mend) | 13, 16, 18, 19 (19 throws) |
| M30 the same bands meeting at the lower ask (1553f908f's, the delta look) | 13, 18, 19 (19 throws) |
| M31 the rows not keyed again after the markdown | 13 |
| M36 no grid at intake: homes ask the quote as it stands (the second look) | 3, 4, 16, 19, 20 |
| M37 homes joining a row over their own ask too | 19 |
| M38 homes joining a row a point past JOIN_STEPS | 19 |
| M39 the markdown off the grid (ask x (1 - MARKDOWN), not the point under) | 13, 19, 20 |
| M40 the reform scaling the asks as they stand, off the new grid | 20 |
| M41 the reform scaling the flows twice | 20 |
| M42 homes joining a row taking its months | 19 |
| M43 rows meeting keeping the older months (`monthsOf` the most) | 19 |
| M44 the tick today's cent (`ASK_TICK = .01`, a661d82a9's `HomeMarket`) | 21 (8 of its 9) |
| M45 an old save's missing tick the founding's cent in the founding's money (b7577c7bf's `HomeMarket` and `Game`) | 22 (3 of its 7) |

All were run on this mend's tree but M19, run on 786f08f2c's, its line unchanged since. M32 to M35 (the cap's) are retired with the
cap; M2, M4, M13, M15 and M26 now break the grid's lines (the markdown's point, the join's key, `gridFloor`'s floor, the
struck point). M11, M14, M24 and M25 were retired with the bands. The floor's other side, a class with no quote left unstruck
for its first listing, is HomeMarketCheck 18's: red on a2e5b3fa0, whose floor took a missing quote as one and listed an estate at
the tick. The strike's re-keying in the listing is HomeMarketCheck 18's too: without it a row struck in the listing and homes taken
in later that month at the same point are two rows at one ask, and the restore refuses the save ("A cohort is repeated").

## 5. Played: slot 6, 60 months at 0.5, 1 and 2% (a scratch copy, this laptop)

Jerus's slot 6 (month 2483, 19.1 million people; Real Estate holds 4,968,066 homes, every one let), copied to scratch and loaded
by a driver kept with this laptop's scratch (`Res5Played`): at load 2% of each form Real Estate holds is put up as an ORDINARY
exit through `HomeMarket.exit` (the call `Game.retire` makes), 99,256 homes in 7 rows, all of them let; then 60 months of the
whole game, MARKDOWN set per run. The rules themselves put nothing up in any run: the played city's Real Estate builds and
holds through all 60 months ("months the rules put homes up: 0"). The control is the same copy with nothing put up. The table's
runs are b7577c7bf's classes (the ask grid, its tick the founding's cent, section 2; copied to scratch), rerun 12-07 05:52 to 06:01
one at a time while the box held MED3's 80, so the month column is this laptop's load. The grid on today's cent (72b609114, beside
the mutation run) gave 96.2%, 66.6% and 98.3% sold, 32.5, 32.4 and 23.7 months listed, a carry of 58.7, 70.7 and 44.3 M: the tick
moved every figure by under half a point. The earlier trees' runs are the last bullets.

| run | exit sold in 60 months | months listed (sold) | unsold at the end | carry of the unsold, 60 months | exits' markdown | quotes at the end / at load | cohorts sold; months listed; rows at most | month, mean |
|---|---|---|---|---|---|---|---|---|
| control, nothing put up | - | - | - | - | - | 0.930 | 113,649; 0.08; 1,839 | 1,059 ms |
| 0.5% | 66,613 (67.1%) | 32.6 | 32,643 | 70.7 M | 109.6 M | 0.730 | 115,253; 1.83; 10,152 | 1,423 ms |
| **1%** | 95,423 (96.1%) | 32.7 | 3,833 | 59.0 M | 165.9 M | 0.724 | 116,577; 1.85; 7,561 | 1,308 ms |
| 2% | 97,161 (97.9%) | 23.7 | 2,095 | 44.5 M | 223.0 M | 0.775 | 119,187; 1.50; 8,443 | 1,141 ms |

(money in the city's units; carry = the unsold exit homes' tax, common fee, owner's cost and heat, summed over the months; the
quotes weighted by Real Estate's homes, every class and the exit's classes within 0.0003 of each other.)

- **Who buys**: every exit home was let, so at first only its tenant may buy it (★8); the sales are the tenants who can fund their
  homes (about 1,000 a month) and, as tenants leave, the vacant ones to anyone. The months listed move little with the rate
  (24-33): the tenants' turnover sets them. The rate sets how much is left: 2% sells 98% in five years, 1% 96%, 0.5% 67%.
- **The quote**: the control's quotes drift to 0.93 in five years; with an exit they end at 0.72-0.78. The exit's homes are let
  at first and count for nothing (section 2); as tenants leave they stand empty for sale, the class's supply over its funded
  demand, and the quote leans down (HO1's pressure, 4% a month at most). That is the overhang read as HO1 reads any empty home
  for sale, not a fake trade: no title, cash or lender's value moves with it (nothing outside `HomeMarket` reads the quote; the
  lender values a home at V_L), and it moves only the asks new sellers strike. The 2% run ends with the quote highest because the
  overhang is gone soonest.
- **The rows** (both delta looks' "measure it on the slot 6 copy"): a cohort row is a seller kind, a household cell, a class,
  insured or not, and an ask, and a lot one per class, kind and ask. The cohorts' rows at most: 7,561-10,152 with an exit and
  1,839 in the control on the grid (7,406-9,896 and 1,608 on today's cent); 10,252-10,619 and 2,864 under the cap (d1f94e245); 11,644-13,447 and 6,735 with asks to the
  bit and no cap; 5,239-5,574 and 2,152 under 1553f908f's bands; 533 on main (the A/B below). They are many, and each small (the
  control's most held 365 homes in 1,608 rows on the grid on today's cent): a household cell's share of a month's estates or leavers each. The
  grid has fewer than the cap had: cells' rows meet at its points, and a seller's homes join its row for three months. The exits
  stay 7 rows: one put-up, one ask a form.
- **The cohorts**: estates, leavers and defaults now compete with the exit and wait longer (0.08 -> 1.5-1.9 months listed: a home
  sold in the month it came in was listed no full month).
- **Main against the branch, nothing put up** (a second driver, `Res5Time`, on the same copy, 60 months each, back to back,
  beside the mutation run): a month 822 ms on main, 803 ms on the branch (inside this laptop's noise; the first month after the
  load 25.5 and 26.8 s, AP14's). Cohort rows at most 533 on main and 1,608 on the branch, homes waiting at most 447 and 365; sold
  over the 60 months 113,972 and 113,691; the quotes at the end 0.934 and 0.929. Under the cap the same A/B, with less beside it,
  was 701 and 704 ms.
- **The jump from 51% to 95% sold, traced** (the second look's P2). Scratch counters put into the buyers' search (`weighed()` and
  `HomeLoan.share`, `trace/patch.py` on this laptop's scratch) of three trees' `HomeMarket`, the same 1% run on each: the bands'
  (1553f908f, 51.0% sold), the cap's (d1f94e245, 95.4%) and the grid's (this tree, 96.2%). Months 2510-2542, after the runs part:

  | tree | seekers whose list kept the exit's vacant lot | ...whose list dropped it at MAX_LOTS | cheaper vacant lots of its class ahead of it | funded requests unfilled | the exit's vacant homes bought | let homes bought |
  |---|---|---|---|---|---|---|
  | bands | 25.5% | 16.2% | 3.93 | 138,315 of 234,458 (59%) | 2,602 | 22,203 |
  | cap | 55.5% | 0.3% | 1.70 | 69,872 of 209,494 (33%) | 18,881 | 46,873 |
  | grid | 53.7% | 0.2% | 1.52 | 66,898 of 206,740 (32%) | 17,451 | 48,359 |

  (cheaper lots ahead: the mean, by the exit lot's supply; let homes: an exit's to its tenants, and HO1's own listing elsewhere.)
  A buyer weighs at most MAX_LOTS (4) lots of a class, the best first (`HomeMarket.java:1870`), and a tenant its own let
  home only if it is among the MAX_CONSIDERED (12) best for anyone or cheaper than the cheapest (`:1886`). The bands met rows
  at the lower ask, cutting cohort asks past their own schedule (cohort markdown 19.8 M against 12.5 M under the cap), so about
  four cheaper cohort lots of the class, each a few cells' crumbs, filled its four places ahead of the exit's vacant lot; the
  buyers chose them, they sold out, and the funded buyers were left unfilled, the exit's homes never on their lists. The let homes
  bought halved too: a tenant weighs its own home only among the best twelve or under the cheapest lot, and the cheap lots stood
  ahead of it as well (that count is not traced apart). The exits' rows and asks are the same 7 in every tree. It is
  not the exact-price grouping: the bands grouped a kind's rows by band, at the band's mean ask (one lot a band), and the cap and
  the grid group them by their one ask (`:2194`), more lots, yet fewer of them stand ahead of the exit, because none is cut past
  its schedule. Nor intended clearing: the same buyers and the same exit asks; the bands' extra cuts hid the exit from them. So the
  jump corrects the bands' defect, the one the delta look found, through MAX_LOTS; the cheap lots also leaned the bands' quotes
  down (the cohort homes offered count in the class's supply, `:2195`, against its funded demand, `:2579`, through `pressure()`, `:944`:
  0.644 at the end against 0.715 under the cap), so the exit's schedule stood 1.12-1.23 times the quote from month 2519.
- **Under the cap** (d1f94e245's tree, which the second look found unbounded): 67.8% sold at 0.5%, 95.4% at 1% and 97.8% at 2%,
  24-33 months listed; the quotes at the end 0.928 (control), 0.717, 0.715 and 0.768; a month 1,075-1,180 ms with less beside it.
  The grid sells within a point of it at each rate, its cohorts' markdown a little less (11.6 M against 12.5 M at 1%).
- **Under the bands** (1554ab747's tree, 1553f908f's code): 33.3% sold at 0.5%, 51.0% at 1% and 97.2% at 2%, 22-27 months listed;
  the quotes at the end 0.911 (control), 0.694, 0.644 and 0.736 (traced above).
- **Before the fix** (the same 1% run with the let homes counted as supply, kept as `prefix/` on scratch): 61.4% sold, but the
  exit classes' quotes fell 4% a month from the first month, to about a third by month 33, the exit asking 2.3 times it; every
  estate and leaver in those classes struck its ask there. That is the fault section 2's call mends (RES5Check 7, M20 and M21).
- **Before the review's mends** (786f08f2c's tree, the same copy and driver; a cohort's months then its months held, so its
  months column read 1.66 in the control and 2.2-3.2 with an exit): sold 36.4% at 0.5%, 57.7% at 1% and 96.9% at 2%; the quotes
  at the end 0.922 (control), 0.677, 0.623 and 0.744; cohort rows at most 1,969 to 4,983. Its A/B, 666 ms on main and 684 on the
  branch, had the branch's cohorts waiting (homes at most 3,722 against 447): their meetings then lifted asks (REV-RES5's third
  finding), so they stood dearer than the falling quote.
- **The markdown stays 1%**, the spec's selected start (section 6.2): the played evidence still leans to 2% (98% sold against 96,
  the carry 44 M against 59 M, the quote higher at the end), but by little, and it is one city, one shock no rule made and one
  path per rate; the spec keeps 2% as the sensitivity case. A faster distressed markdown is the natural next calibration (calls,
  section 7).

## 5a. The 80 (the ensemble)

The tick mend moves every 1900-founded city's asks, so the first 80 (below) no longer covered the code that would ship. After
REV-RES5's SHIP on 58184a26b, the brief's correction (252635c6f) and main merged at 069f1abb5 (MED3, 0.9.291), the ensemble
**RES5b** ran on gatebox from 069f1abb5 on the orchestrator's go (06:46), 80 of 80, no missing or short runs; scored here
against `docs/ensemble/0.9.291.md`, main's newest baseline, never a rerun of main. Its baseline is kept as
`docs/ensemble/RES5.md` (the heading and introduction's version the `0.9.292` token, trailing spaces removed; figures, JSON and
provenance as generated); the full output is `target/ensemble/RES5b/` on this laptop.

**The verdict: PASS.** Hard criteria 10 of 10 (M1: no month's money audit failed or unread, F1: no LongPlaytest finding, in every
policy); 24 of 25 counted criteria; no verdict changed. A2 fails as in the baseline; H1 is retired and H2 vacuous, as there.

| reading | RES5b | 0.9.291 |
|---|---|---|
| A1 inflation m240-end, a year | 2.78% [2.32% to 3.12%], 14/16 in band, PASS | 2.68% [2.04% to 3.40%], PASS |
| A2 longest spell of yoy > 10% from m240 | 22 [13 to 44] months, FAIL | 22 [12 to 28], FAIL |
| A3 deflation spell; final/peak people | 0 [0 to 9]; 100.00% [96.75% to 100%], PASS | 0 [0 to 10]; 100.00% [94.84% to 100%], PASS |
| S1 ZERO_SLACK m1800-2040 over its twin | 3.34% [0.22% to 6.08%], 16/16 within, PASS | 3.21% [0.82% to 4.52%], PASS |
| K1; K2 SHOCK | 21.35%; 1.77%, -0.13%, PASS | 21.02%; 1.77%, -0.23%, PASS |
| R1; R2; R3 HIGH | -3.70%; +0.97 pts; -3.62%, PASS | -3.90%; +1.46 pts; -3.43%, PASS |
| T1 AUTO2 seeds reaching 40,000 people | 16/16, m734 [617 to 2,149] | 16/16, m758 [627 to 1,256] |
| T2 final people, AUTO2 | 5,380,086 [154,891 to 7,068,395] (1.12) | 4,815,034 [3,439,486 to 9,043,274] |
| T2 ZERO_SLACK | 3,093,878 [20,501 to 4,370,480] (1.03) | 3,004,578 [1,111,552 to 4,511,855] |
| T2 ZERO_HOT | 5,726 [3,436 to 12,011] (0.90) | 6,342 [3,500 to 8,714] |
| T2 SHOCK | 62,362 [6,623 to 182,189] (1.14) | 54,477 [17,266 to 108,037] |
| T2 HIGH | 29,688 [5,861 to 76,613] (1.35) | 21,935 [9,343 to 49,015] |
| M1; F1, every policy | 0 (0 unread); 0/16 | 0 (0); 0/16 |

(medians [min to max] of 16 seeds; in brackets after T2, the median over the baseline's.)

- **Reading a lag** (`tools/ensemble/README.md`): every policy's median people within 1.5x of the baseline's (0.90 to 1.35), T1's
  month 0.97x. Two medians of 16 part by 1.5x by chance, so the differences say nothing; no control was run and no mechanism
  hunted.
- **One slow seed, read and not hunted:** AUTO2 seed 1 holds at about 6,500 people from month 480 to 1,200 (5,617, 6,630, 6,407),
  reaches 40,000 at month 2,149 and ends at 154,891; its ZERO_SLACK twin (10,861 at the switch) ends at 20,501. These are T1's and
  both T2 minima. It was the slowest seed of the first 80 too (18,417 at m1200, 40,000 at m1522, 1,110,756 at the end), before
  the tick. Seeds do not pair between trees, and the README forbids hunting seeds chosen for their gap; no criterion reads one
  seed's tail. A 32-seed control on the same block, both trees, is the next step if wanted (the orchestrator's call).
- **What the 80 cannot show**: its retirements log records demolitions only, and its CSVs carry no housing column, so whether its
  cities put homes up for sale is not read from them. The played results the brief asks for (time on market, clearance, carry
  and the 0.5/1/2% sensitivity) are section 5's, on slot 6, rerun under the tick.

**The first 80, RES5, superseded:** from 72b609114 (0.9.290's classes, before the tick), on gatebox after REV-RES5's SHIP of
that commit, 80 of 80, against `docs/ensemble/0.9.288.md`: PASS, hard 10 of 10, 24 of 25 counted, no verdict changed; median
people 0.76 to 0.96 of the baseline's, T1's month 1.06x. Its output is `target/ensemble/RES5/`; its baseline file was replaced
by RES5b's.

## 6. Saves

The new saved fields: each cohort's and each exit's `ask`, the exits (`HomeMarket.Snapshot.exits`), and the tick. `SaveFileCheck`'s
homes case now carries a distressed exit and checks the exits, the tick and every row's ask and months across the save (section 4).
No format bump: a save from before RES5 has no ask, no exit and no tick; its cohorts, one row per seller and class as main kept
them, strike their asks from the class quote at their first listing (`list()`), and the tick reads 0 and is set to the founding's cent in the city's money (ASK_TICK x 1 / unit, section 2; RES5Check 22). So an old city's waiting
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
  markdown, and at the cap to the tick. Mended: rows keyed by their ask, meeting only at one ask (section 2). RES5Check 18 causes
  both of the reviewer's cases (4 checks red on 1553f908f, green after); HomeMarketCheck 29's meeting is meanAsk's again.
- Its second look (on 80cfab01a) found two P1s and a P2, each mended: the twelve-ask cap bounded the rows but not a home's cut,
  so the ask grid and the join replace it, with both bounds stated, proved and asserted (section 2, RES5Check 19 and 13); a reform
  keyed the rows with the cap between scaling the asks and the flows, so it now scales the tick, every ask and every flow once and
  meets no row (RES5Check 20, red on 80cfab01a); and the jump from 51% to 95% sold is traced to MAX_LOTS (section 5). Homes joining
  a row now bring their own months (`monthsOf`; the join's own find, RES5Check 19). ★ JOIN_STEPS 2 (section 2).
- One markdown for both intents, as the spec has it (6.2). The played evidence (section 5) leans faster; a distressed seller
  (overdrawn, a lender covering it) cutting faster than an ordinary one is the natural next calibration, with the ensemble's
  word on it: not this batch's, and no figure here argues for it beyond the one played city.


## 8. The ALL dry run on d801fa34f, and its mends (12-07)

The 80 is scored and recorded (5a), and "RES5 80 done" was mailed at 03:15. The ALL dry run ran from d801fa34f as
`/home/jerus/cbs/runs/cbs-gate-RES5-TzfBbUMG` (03:18 to 04:15, suite 3,418 s, gate exit 1). It had two NEW reds and no known ones,
both mailed at 04:16 and mended after the 05:00 restart on the orchestrator's go.

- **PriceLevelCheck's four twins** parted, worst 4.78e-05 of Real Estate's cash at m9. The model was wrong: the tick was today's
  cent in a city founded at 1900's prices. It is now the founding's cent (section 2, ★), and RES5Check 21 causes the law, red on
  a661d82a9's `HomeMarket`. The check is unchanged and green here (10 min). Every twin, `--twin`, `--twin-built`, `--twin-played`,
  `--twin-town` and `--twin-1900`, says "none part", and every live nominal series is within 1e-9, worst 2.5e-12 in mkt.FATS.export
  (Real Estate's no longer the worst). No rounding at a grid point is left to excuse, and no tolerance was widened.
- **AutoBuildCheck**: "...and every reason it gave was true" was red with seven WIRES holds of a Diesel Station at m264 to m270.
  The laptop reproduces it on d801fa34f's `HomeMarket` (`{WIRES=7}`, 1 FAILED), and the mended tree is green (2 min 46 s): its
  city holds no plant on its wires. The cause underneath is latent on main. PW9-G (11-28) gave the AutoBuilder `Cut.WIRES`, and
  AutoBuildCheck's truth test (`heldBuildingIsTrue()`) has no case for it, so its `default: return false` (AutoBuildCheck.java:854)
  counts every wires hold untrue, true or not. Main's city holds none, and d801fa34f's path happened to. As the mended tree is
  green there is no red to carry. It is not small to mend here, since it needs PW9-G's wires read as the pass reads them and a
  fixture holding a plant on its wires, so it is filed as **ABW1** (the ship file's queued row, `docs/queue/ABW1.md`), the
  assertion untouched.
- **Run here on the mended tree**, one JVM at a time, as the box held MED3's 80: RES5Check (133 checks, 0 failed, 15 s),
  PriceLevelCheck, AutoBuildCheck, and every harness that reads `HomeMarket` (HomeMarketCheck, HousingMarketCheck, HousingCheck,
  ParkingCheck, OilCheck and SaveFileCheck, all exit 0), then `batch-check.sh --fast` exit 0. The pick is ALL against main, so the
  ALL dry run is the coverage; PriceLevelCheck reads `PriceLevel`, not `HomeMarket`, which is why my named set missed it.
- **REV-RES5's look at b7577c7bf** found a P1 and a P2, both mended. P1: an old save's missing tick read as the founding's cent
  whatever the city's money, so a city reformed 1,000:1 before RES5 loaded on a floor and a grid a thousand times its own. It now
  reads the founding's cent in the restored unit (section 2), and RES5Check 22 causes it, red on b7577c7bf. P2: ABW1's brief named
  `wiresDelayed()` as WIRES's truth, but that guard feeds `Cut.BUILDERS`. WIRES comes from `wiresCarry()` and `wiresFinal()`, and
  the brief now says so.
- **The played results** (section 5) are rerun on b7577c7bf's classes, and the table is theirs. The tick moved every figure by
  under half a point.
- **REV-RES5 said SHIP on 58184a26b**, the code final. Its last P2 was ABW1's brief alone (252635c6f): the BUILDERS case never
  reads the wire promise a crew hold keeps, and that gap is now part of ABW1's row.
- **main merged** (6964a734f, MED3, 0.9.291) at 069f1abb5. It conflicted only in the generated documents, taken from main and
  regenerated; `Game.java` merged cleanly. RES5Check (140 checks, 0 failed), HomeMarketCheck and SaveFileCheck all exit 0 on the
  merge here.
- **MED3's known reds on RES5**: HomeMarketCheck 29's three lines ("...every figure of the two ways agrees to the cent", on MED3's
  path `ledger.titles` 23 rows against 24, main's `HomeMarket`; MED3-notes 5a; known-reds.txt rows naming RES5). Under RES5's
  code they are green on the merge (all three OK, exit 0), section 29 untouched. The gate takes the rows out by itself:
  `tools/known-reds.sh RES5` vetoes every row whose mending batch is RES5 (the `! ` lines ship.sh removes from known-reds.txt
  before it judges), so the dry run judges them bare, and no ship-file row is needed.
- **The fresh 80** (the tick moves every 1900-founded city's asks, so d801fa34f's 80 does not cover the code): label RES5b on
  the gate box from 069f1abb5, against `docs/ensemble/0.9.291.md` (MED3's, main's newest); section 5a gives its scores: PASS, hard 10 of 10, no verdict changed, median people 0.90 to 1.35 of the baseline's. Then
  the ALL dry run.

- **The ALL dry run on 8b40e68ae** (cbs-gate-RES5-w7oF3j8d, the box, 07:2x to 08:23; the orchestrator's go 07:23): exit 1,
  "NEW red line(s) on the merge", two harnesses, both the kept drawing against a page built new. HomeMarketCheck 29's three
  lines are OK (MED3's rows, vetoed by `tools/known-reds.sh RES5`); RES5Check, PriceLevelCheck and AutoBuildCheck are green.
  - **KeptCheck 31**, "a plot bought (its receipt, the plots that came onto the shelf): the redraw and the next equal a page
    built new": the land office at month 1044 (sections 29 to 31, KMW1's page), page line 123 from character 259: a hidden
    empty Plex Mono SmBld label at 147.6, 4.0 is 0 x 15 kept and 0 x 0 fresh, four more lines parting after it. The text
    and every property before the size agree; only the reused node's size differs.
  - **SectorPictureCheck 8**, "the big city: Manufacturing (goods), The month: the picture: the page equals a page built new
    at every month (2 differ)": month 2416, picture line 194 from character 166: the text "132k t" (a run or halo of
    `SectorScreen.text`, reused through `Kept.of` in `run`/`halo`, which set its text, font and fill) is 36 x 15 at y 255.9
    kept and 36 x 13 at y 256.7 fresh, "repeated held still 2 times: a kept fault" in the harness's own words. The font and
    text agree; only the reused node's bounds differ.
  - **The reading: both latent in the kept drawing, not RES5's code.** Each line compares two drawings of one model state, so
    no model change can part them; RES5's diff touches no file in `ui/` (`git diff --stat origin/main...HEAD -- ui` is empty).
    RES5 moves the two played cities (the asks from the founding, the tick), and their pages reach a state where a reused node
    keeps the layout of its last use, as MED3's path did for KMW1 (a reused node's min width, the same land office). On
    d801fa34f's dry run (RES5 before the tick, cbs-gate-RES5-TzfBbUMG) KeptCheck 31's "a plot bought" line was OK (KeptCheck's 14
    failures there were main's known reds) and SectorPictureCheck passed every check, and main's known reds after MED3's gate hold
    neither line: the path, not the drawing, moved.
    Filed by contract rule 3 as **KLB1** (ship file, `## queued`: a caused fixture for each, red on main; the laws as they
    are) with four known-reds rows: the two assertions, and SectorPictureCheck's per-section tallies, the failing section's
    and those with no failure (`section %-40s %3d OK %3d FAIL`, which `KnownReds.count()` does not read as counts, so they
    stay NEW while any assertion of the harness is red; every assertion line is still judged on its own).
  - **Rejudged here** with the run's `checks/suite.txt` and the list the gate builds (main's gate.txt, the vetoed rows, the
    branch's parts): `batch-check.sh --judge` exit 3, "known red only - 10 harnesses", no NEW line.
  - **The judge's gap, queued as JTC1** (the orchestrator's 08:29): `KnownReds.count()` reads only "exit N" and "N FAILED"
    as counts, so a harness's per-section tallies each need a known-reds row while any of its assertions is red. JTC1 has the
    judge pass a tally line when every FAIL it counts is a known line, with a caused fixture red on main.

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
