# HomeMarket.java - 3,204 lines · 215 methods · 37 constants · model

`ham/citybuildersim/HomeMarket.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a
> defaulter) list each month, at what price, to whom it closes, and who is paid what when it does. Every figure is an
> aggregate by class (a recipe and its dwelling), seller cohort or common account: no home, loan, building or person has a row
> here, so a thousand times the homes is a thousand times the money and the same rows.
> 
> WHY: Real Estate stops being the only owner. A home that changes hands moves a title (HousingInventory), a position
> (HouseholdBalance), a loan (the bank), a tax (the treasury) and a debt (Real Estate's mortgages) at once, and written
> as five places that each do part of it, one of them is skipped the month a sale is refused halfway. So every sale, by
> Real Estate or by a cohort, to a household or back to Real Estate, goes through ONE closing (close()) that checks
> everything first and then moves each thing once, and the month's totals of what crossed are kept for the audit.
> The household buyers' SEARCH is here too (householdBuyers, slice 4b2): each renting cell's households that want to own, who they
> are (tenants of a class, or with no home), what each can borrow and pay (HomeLoan's regions of the cell) and which of the listed
> homes they would take, shared among the cells in rounds (HomeLoan.allocate); the closing is the same one.

**Uses:** [Game](Game.md) (53), [HomeLoan](HomeLoan.md) (53), [HousingInventory](HousingInventory.md) (32), [HousingChoice](HousingChoice.md) (27), [Parking](Parking.md) (19), [HouseholdBalance](HouseholdBalance.md) (13), [HousingRecipe](HousingRecipe.md) (12), [Household](Household.md) (12), [HousingForms](HousingForms.md) (11), [EconomyManager](EconomyManager.md) (10), [RealEstate](RealEstate.md) (10), [BuildingsTemplate](BuildingsTemplate.md) (9), [Bank](Bank.md) (8), [CreditRules](CreditRules.md) (7), [HousingMarket](HousingMarket.md) (6), [TreasuryJournal](TreasuryJournal.md) (5), [BusinessDebtManager](BusinessDebtManager.md) (4), [LoanPackage](LoanPackage.md) (3), [BuildingManager](BuildingManager.md) (3), [WorkingHousehold](WorkingHousehold.md) (3), [HouseholdAccounts](HouseholdAccounts.md) (3), [HomeContracts](HomeContracts.md) (2), [AdultStage](AdultStage.md) (2), [RetiredHousehold](RetiredHousehold.md) (2), [PriceLevel](PriceLevel.md) (1), [CellSpread](CellSpread.md) (1)

**Used by (17):** [DataSave](DataSave.md), [Game](Game.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRowsCheck](HomeRowsCheck.md), [HouseholdBalance](HouseholdBalance.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [LoanPackage](LoanPackage.md), [MoneyAudit](MoneyAudit.md), [MoneyPagesCheck](MoneyPagesCheck.md), [PackageCheck](PackageCheck.md), [ParkingCheck](ParkingCheck.md), [PeopleScreen](PeopleScreen.md), [RES5Check](RES5Check.md), [RealEstate](RealEstate.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 38 | the dials |
| 94 | the names |
| 486 | the state |
| 537 | the reads |
| 660 | the class facts |
| 736 | the unit charges |
| 899 | the common accounts |
| 992 | the lender's value, the quote and the listing pace |
| 1134 | the cohorts |
| 1264 | the exits and the markdown (RES5) |
| 1431 | · the ask grid (RES5, the delta look on 80cfab01a) |
| 1514 | the closing |
| 1848 | a home destroyed (REV-HO1 8) |
| 1930 | the month |
| 1932 | the household buyers |
| 2396 | owners through life (HO2) |
| 3078 | the save |

## Enum constants

| line | constant | says |
|---:|---|---|
| 97 | `HomeMarket.Kind.ESTATE` |  |
| 97 | `HomeMarket.Kind.OUTBOUND` |  |
| 97 | `HomeMarket.Kind.DEFAULT` |  |
| 97 | `HomeMarket.Kind.SPARE` |  |
| 97 | `HomeMarket.Kind.TRADE` |  |
| 100 | `HomeMarket.Intent.ORDINARY` |  |
| 100 | `HomeMarket.Intent.DISTRESSED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 41 | `HomeMarket.COMMON_REPAIR` | `.3` | The share of a recipe's repairs that is the building's, paid through the common fee: the roof, the lifts and the halls (game policy, 70/30 with the units' own). |
| 43 | `HomeMarket.PASS` | `.4` | How much of the lender's rate move the landlords' cap rate passes into a home's value (estimated). |
| 45 | `HomeMarket.MIN_CAP` | `.02` | The least cap rate the lender's value is struck at: no home is worth more than 50 years of its net rent (estimated). |
| 47 | `HomeMarket.EPS` | `.5` | How far the quote leans toward demand when the funded matches sought and the homes offered are fully apart (estimated). |
| 49 | `HomeMarket.QUOTE_LAG` | `12` | The months the quote takes to close its gap to what it leans toward: it is sticky (estimated, resale clearing is slow). |
| 51 | `HomeMarket.SELL_PACE` | `.004` | The share of its stock of a class Real Estate lists in a month, at the full gap (estimated). |
| 53 | `HomeMarket.SELL_GAP` | `.1` | The quote's gap over the lender's value at which Real Estate lists at the full pace (estimated). |
| 55 | `HomeMarket.NATURAL_VACANCY` | `.07` | The share of a class's homes to let that stands empty in an ordinary year: the U.S. |
| 57 | `HomeMarket.VACANCY_LAG` | `12` | The months the class's empty share is averaged over (its running mean): a home's lease, and a new building's letting up. |
| 59 | `HomeMarket.MARKDOWN` | `.01` | The share an exit's ask falls each month it stays listed and unsold, a cohort's or Real Estate's: RES1's starting value (spec-real-estate 7.3, ★6; 0.5% and 2% are its sensitivity, docs/queue/RES5-notes.md). |
| 61 | `HomeMarket.ASK_TICK` | `PriceLevel.atFounding(.01)` | The least an exit asks: today's cent priced at the founding's level (times PriceLevel.FACTOR, EP1), so an unsold home is held at it and never given away, and a city at any price level asks on the same points of the gr... |
| 63 | `HomeMarket.JOIN_STEPS` | `2` | The most markdown steps under their own struck ask that homes taken in go to join a row their seller already asks of the class (RES5, entering()): a home asks under its own schedule by less than three months' markdown... |
| 65 | `HomeMarket.GRID_EPS` | `1e-12` | The rounding a price is read on the ask grid with (gridFloor()): an ask marked down a step lands on the grid point under it, not the one below that. |
| 67 | `HomeMarket.SPARE_MONTHS` | `3` | The months of its operating outgoings Real Estate keeps before it spends its cash on a cohort's homes (estimated). |
| 69 | `HomeMarket.DEFAULT_RATE` | `1.0 / 9` | The share of the homes in arrears that default in a month: a ninth, three months to the lender's sale (estimated). |
| 71 | `HomeMarket.CURE` | `.08` | The share of each amount an owner owes on a home (the loan's arrears, fees, tax and upkeep) that the next month's bill adds to be paid down: 8% a month (estimated). |
| 73 | `HomeMarket.ARREARS_MONTHS` | `3` | The months the homes behind take to reach the share of the homes whose bill went unpaid: arrears are three consecutive months unpaid (the lender's definition, estimated). |
| 75 | `HomeMarket.MAX_CONSIDERED` | `12` | The most offers a group of buyers weighs in a month: a household looks at about a dozen homes (estimated). |
| 77 | `HomeMarket.MAX_LOTS` | `4` | The most lots of one class at different prices (a class's estates and leavers, waiting longer and cheaper) that list holds (estimated). |
| 79 | `HomeMarket.MAX_SHADOWS` | `3` | The most classes Real Estate does not list that a list holds besides the homes for sale, so demand for them is read (estimated). |
| 81 | `HomeMarket.WANT_YOUNG` | `.36` | The share of a young working cell's households (18 to 34) that want to own their home, the brief's figure (estimated). |
| 83 | `HomeMarket.WANT_ESTABLISHED` | `.68` | The share of an established working cell's households (35 to 69) that want to own their home (estimated). |
| 85 | `HomeMarket.WANT_RETIRED` | `.80` | The share of a retired cell's households that want to own their home (estimated). |
| 87 | `HomeMarket.BUY_PACE` | `1.0 / 3` | The share of the gap between the homes a cell wants to own and the ones it owns that its households try to buy in a year: a third (estimated). |
| 90 | `HomeMarket.DUST` | `1e-9` | The slack, relative to the figure, that a sum of products may differ from the stock before a closing calls it more than there is. |
| 92 | `HomeMarket.ROUNDING` | `1e-12` | A sale of all of a row's homes but this share of them is a sale of them all: what is left is the arithmetic's. |
| 108 | `HomeMarket.EXIT_HOMES_IN` | `"homes put up by Real Estate's exits", EXIT_VALUE_IN = "exits' asks put up", ...` | The exits' flows (RES5): Real Estate's homes put up for sale and their asks at intake; its exits' homes sold, what they fetched and their months on the market (a sum of homes x months: its mean is over the homes sold)... |
| 116 | `HomeMarket.CLOSING_TAX_PAID` | `"closing tax", PREMIUMS = "premiums", LOANS_ADVANCED = "loans advanced", DOWN...` | The month's flows by name: money lines unless the name starts with "homes" (a count). |
| 131 | `HomeMarket.STAGE_HOMES` | `"homes that moved stage", TRADED_UP = "homes put up to trade up", TRADED_DOWN...` | HO2's flows (trades()): the homes the month's stage movers brought into the cells that buy; the homes their traders sought, of which those they bought that month and those whose owners found no door and kept them (REV... |
| 134 | `HomeMarket.SELLERS` | `{ "Real Estate", "estate", "outbound", "default", "spare", "trade" }` |  |
| 483 | `HomeMarket.Closed.NONE` | `new Closed(0, 0, 0, 0, 0, 0, 0, 0)` |  |
| 1321 | `HomeMarket.DISCOUNT_WAIT` | `(int) QUOTE_LAG` | A quote cycle gives fresh asks time to sell before their row can reprice into a cheaper one. |
| 1323 | `HomeMarket.DISCOUNT_BAND_STEPS` | `(int) QUOTE_LAG` | A band of asks spans one quote cycle's worth of ordinary markdown steps. |
| 1325 | `HomeMarket.JOINED_MARKDOWN_LIMIT` | `9` | Nine extra steps give up 8.65%, within two typical UK listing cuts compounded (5.3% and 4.4%, Merlo and Ortalo-Magné, Table 4). |
| 1453 | `HomeMarket.ASKS_HELD` | `1<<16` | The most grid points askAt() holds (SSP1): past them it works the point out each time, as it did. |
| 1683 | `HomeMarket.OLDEST_FIRST` | `(a, b) -> Integer.compare(b.age, a.age)` | WRS1: a lot's rows in the order its sale takes them (sellLot()), the longest listed first; rows listed as long keep the lot's order, and share. |
| 2409 | `HomeMarket.TRADE_LEAST` | `1e-6` | The fewest homes a trade of the month closes (REV-HO2): a trade whose asks come to less closes none of them and its traders keep their homes. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 138 | `public int recipe` |  |
| 139 | `public String dwelling` |  |
| 141 | `public double quote, lastTrade, tradeQuantity, tradeValue` | The ordinary price per home, last trade's price and the month's trade (a count and a value), and the months since a trade. |
| 142 | `public int stale` |  |
| 144 | `public double listedVacant, listedOccupied` | What Real Estate listed this month, vacant and with a tenant. |
| 146 | `public double tax, fee, ownerCost, heat` | The charges per home struck at the month's end for the next settlement. |
| 148 | `public double service` | The share of the owner's cost that is the manager's own people's work, its taxable sale; the rest is bills it pays on the owner's account (REV-HO1 6). |
| 150 | `public double empty` | The share of Real Estate's homes of the class that stood empty, its running mean over VACANCY_LAG months (what reserve() reads). |
| 151 | `transient double monthHomes, monthValue, wanted, offered` |  |
| 170 | `public Kind kind` |  |
| 171 | `public String cell` |  |
| 172 | `public int recipe` |  |
| 173 | `public String dwelling` |  |
| 174 | `public boolean insured` |  |
| 175 | `public double homes, basis, balance, rateWeight, owedLoan, owedFee, owedTax, owedCost` |  |
| 181 | `public double lateLoan, lateRate, lateInterest` | LP1: the late principal in balance (what the positions did not pay of the contracts' schedule, which the bank advanced to the packages' holders), the rate weight it bears, and the interest owed the bank first (what th... |
| 182 | `public int age` |  |
| 184 | `public int youngestListing` | Months offered since the most recent intake, capped at the waiting period. |
| 186 | `public int joinedMarkdownSteps` | The most extra markdown steps any homes now in this row have given up in meetings. |
| 188 | `public double ask` | RES5: the ask per home (saved), which the row is keyed by: homes of a seller and class at another ask are another row. |
| 190 | `private transient Key key` |  |
| 192 | `private transient Posting settled` | The posting it was last settled in. |
| 194 | `private transient boolean offered` | Whether this month's listing offered it (markdown() cuts only what was offered and stayed unsold). |
| 196 | `private transient boolean offeredNewest` | Whether this month's listing included the row's newest homes. |
| 252 | `public int recipe` |  |
| 253 | `public String dwelling` |  |
| 254 | `public Intent intent` |  |
| 256 | `public double homes, ask` | The homes, and what each asks (saved), which the row is keyed by, as a cohort's. |
| 257 | `public int age` |  |
| 259 | `private transient Key key` |  |
| 260 | `private transient boolean offered` |  |
| 305 | `public int recipe` |  |
| 306 | `public double share, cash, callDue, callService, due, received, paid, facility, drawn` |  |
| 321 | `public List<ClassRow> classes` |  |
| 322 | `public List<Cohort> cohorts` |  |
| 323 | `public List<Account> accounts` |  |
| 324 | `public Map<String, Double> flows` |  |
| 325 | `public boolean struck` |  |
| 327 | `public List<Exit> exits` | RES5: Real Estate's exits, and the least an ask falls to in the money of the save (0, an older save's: ASK_TICK, the founding's cent). |
| 328 | `public double tick` |  |
| 333 | `Key key` |  |
| 334 | `BuildingsTemplate t` |  |
| 335 | `HousingInventory.Stock stock` |  |
| 336 | `EconomyManager.CarryParts p` |  |
| 338 | `double phi, w, capital, ask, full, optional` | phi: the optional parking facility's share of a standing project's capital; w the home's fixed weight of one structure; capital what its rent is struck on (no separately let parking); full one project's whole capital,... |
| 340 | `double share` | The title's share of the whole project: the home's own capital and its weight's of a common facility, the shares of a project's titles adding to 1 (REV-HO1 5). |
| 342 | `double facility, facilityNormal` | A project's facility, a month: what it makes over its carry as last struck, and what it makes at the normal ask, fully let (both per structure). |
| 344 | `double service` | The manager's own people's work on one project, as billed to owners (EconomyManager.managementBill()). |
| 345 | `boolean common` |  |
| 363 | `Cohort cohort` |  |
| 365 | `Exit exit` | RES5: the exit a lot of Real Estate's is from (null: its ordinary listing, or a cohort's lot). |
| 366 | `final List<Cohort> cohorts` |  |
| 367 | `final Kind kind` |  |
| 368 | `final Key key` |  |
| 369 | `final boolean occupied` |  |
| 370 | `double left` |  |
| 371 | `final double price` |  |
| 398 | `double homes` |  |
| 399 | `final double[] owned` |  |
| 418 | `final Game game` |  |
| 419 | `final Map<Key, Info> infos` |  |
| 420 | `final Map<Key, Held> held` |  |
| 421 | `private final double[] rates` |  |
| 422 | `private Bank.HomeRoom room` |  |
| 423 | `private double move` |  |
| 425 | `final CreditRules rules` | The city's lending rules as the month found them (HO4, CreditRules): one copy, so a search, its closings and their contracts are struck by the same rules. |
| 427 | `final double widen` | What an uninsured loan's GDS and TDS are multiplied by this month: 1 + LAX_VOLUME for every unit of the share of such loans the bank has sold on (LP1); 1 where it sells none. |
| 434 | `final Map<String, Double> cashLeft` | What each buying cell may still put down in the one-by-one closings (closePurchases()): the savings it held as they began, less what it has put down since, as closeBatch's CellLeft decides. |
| 488 | `private final Map<Key, ClassRow> classes` |  |
| 489 | `private final Map<CohortKey, Cohort> cohorts` |  |
| 490 | `private final Map<Integer, Account> accounts` |  |
| 491 | `private Map<String, Double> flows` |  |
| 498 | `private final double[] pkgIntake` | LP1: the month's tallies by kind of loan (uninsured 0, insured 1), for the pass-through to the bank's packages (LoanPackage.Book): the balance taken into the pool of loans for sale and the part of it that was a defaul... |
| 499 | `private boolean struck` |  |
| 501 | `private boolean householdBuying` | Whether the households buy: off, the market still strikes its charges and runs its cohorts but no household closes (a fixture about something else, as ParkingCheck's; not saved). |
| 503 | `static boolean startsBuying` | Whether a market made now starts with the households buying: a harness whose village must see no owner in its first months sets it false while the village is built and restores it (the game never does; not saved). |
| 509 | `private final Map<ExitKey, Exit> exits` | RES5: Real Estate's exits, keyed by class, intent and ask (saved). |
| 517 | `private double tick` | RES5: the least an ask falls to, in the city's money: ASK_TICK, the founding's cent, scaled with every redenomination (saved). |
| 519 | `private double markdown` | RES5: the markdown this market applies: MARKDOWN, or a harness's sensitivity case (setMarkdown; not saved). |
| 532 | `private boolean quotesHeld` | WRS1: whether the classes' quotes are held where a harness set them, through the month (strikeTrades() leaves them; the game never holds them; not saved). |
| 1471 | `private Asks asks` |  |
| 1634 | `boolean physical` | Whether what is being settled is a home destroyed (destroyed()): its loan's shortfall is no default insurer's to pay. |
| 1635 | `double tax, interest, principal, costs, service, lossInsured, lossUninsured, lossOther, gain, outbound, fro...` |  |
| 1637 | `final double[] lossUninsuredBy` | LP1: lossUninsured by the kind of loan it was a loss on (uninsured 0, insured 1: a destroyed home's loan, whose insurer does not pay), the contracts' part of it alone (the arrears are paid first). |
| 1638 | `final Map<Integer, Double> fees` |  |
| 1639 | `final Map<String, Double> heirs` |  |
| 1641 | `final Map<TitleKey, Double> rest` | What the sales of whole rows left of their titles, less than a rounding of each, by whose they are: Real Estate's, as what a remnant leaves is (settleRemnants()). |
| 1642 | `int calls, cohorts` |  |
| 2064 | `final Key key` |  |
| 2065 | `final double price` |  |
| 2066 | `final boolean occupied` |  |
| 2067 | `boolean ownable` |  |
| 2069 | `boolean exitLet` | RES5: an exit's let homes, for sale to their tenants alone and not the class's market (list()): what its tenants are left wanting is no demand of the class's (search()). |
| 2070 | `double supply` |  |
| 2071 | `final List<Integer> listings` |  |
| 2072 | `Door door` |  |
| 2073 | `HomeLoan.Terms terms` |  |
| 2081 | `final Key key` |  |
| 2082 | `final HousingChoice.Offer offer` |  |
| 2083 | `final Charge charge` |  |
| 2084 | `final HousingRecipe.Dwelling dwelling` |  |
| 2085 | `final int at` |  |
| 2090 | `int mostRequests, mostSets, mostOffers, mostSuitable` | The largest figures a search has met, for the harnesses to print (not saved, not part of the model): the requests of one search, and of one cell the sets of homes its households can afford, the offers kept and the off... |
| 2093 | `int lastSettlements, lastCohortsSettled, lastTitleMoves, lastPositions, lastClosed` | What the last aggregate closing did, for the harnesses to count (not saved, not part of the model): the cohort settlements it made, the cohorts they were of, the title moves, the positions added and the asks it closed. |
| 2101 | `private final Search s` |  |
| 2102 | `private final Offering[] offs` |  |
| 2103 | `private final int classes` |  |
| 2104 | `private final Parking parking` |  |
| 2105 | `private final HomeLoan.Reach reach` |  |
| 2106 | `private final double[] score` |  |
| 2107 | `private final HomeLoan.Needs[] needs` |  |
| 2108 | `private final boolean[] weighed, suits` |  |
| 2109 | `private final double[] scoreOf` |  |
| 2110 | `private final HomeLoan.Carry[] carryOf` |  |
| 2111 | `private final java.util.Comparator<Integer> better` |  |
| 2401 | `private final List<StageTrade> pending` | The month's trades, struck by trades(): a trader's home is put up only once it has bought (closeBatch()), and cleared at the month's closings. |
| 2403 | `private final List<Search> traderSearches` | ...and their searches, one a trade, its place its index: a door of the size their stage would choose, their home's equity theirs to put down. |
| 2553 | `private transient CreditRules monthRules` | The city's lending rules as this month found them (HO4, CreditRules): struck once at the month's start (month()) and read by its intake, its MonthContext and every short sale in it, so a month reads one set whatever t... |
| 2795 | `final double households` |  |
| 2796 | `double cash, owners` |  |
| 2798 | `final Bought[] groups` | What it buys, by class and by whether the loans are insured. |
| 2804 | `final int at` |  |
| 2805 | `final String cell` |  |
| 2806 | `final Key key` |  |
| 2807 | `final boolean insured` |  |
| 2808 | `double homes, gross, loan, cash` |  |
| 2814 | `double cash, outgoings, principal, mortgage, collateral` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 3169 | **type** `public final class HomeMarket` | The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a defaulter) list each month, at what price, to whom it closes, and who is paid what when it does. |

### the dials (lines 38-93)

### the names (lines 94-485)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 1 | **type** `public enum Kind` | Who is selling: the four cohorts that must sell (a home is Real Estate's to list by its own pace, or by its exit: Exit, so it is no cohort), and since HO2 the owners who trade the home their stage left them for the on... |
| 100 | 1 | **type** `public enum Intent` | Why Real Estate is selling homes it would otherwise hold (RES5): its spare-capacity rule (a glut it loses money on) or its distress rule. |
| 137 | 26 | **type** `public static final class ClassRow` | One class's saved figures and the charges struck for it: public fields so Gson saves them as they stand. |
| 152 | 1 | `public ClassRow()` _(in HomeMarket.ClassRow)_ |  |
| 153 | 1 | `Key key()` _(in HomeMarket.ClassRow)_ |  |
| 154 | 8 | `ClassRow copy()` _(in HomeMarket.ClassRow)_ |  |
| 169 | 69 | **type** `public static final class Cohort` | Homes that must be sold, summed by kind, source cell, class, whether the loan is insured and ask: the position's fields as totals, the months waited, and what each home asks (RES5: its own, struck at intake and marked... |
| 189 | 1 | `public Cohort()` _(in HomeMarket.Cohort)_ |  |
| 197 | 1 | `Key key()` _(in HomeMarket.Cohort)_ |  |
| 198 | 1 | `Owner owner()` _(in HomeMarket.Cohort)_ |  |
| 199 | 11 | `Cohort copy()` _(in HomeMarket.Cohort)_ |  |
| 211 | 5 | `void scale(double f)` _(in HomeMarket.Cohort)_ | Every total times f: the share of the row that a sale takes is f, what stays is 1 - f. |
| 216 | 4 | `void money(double s)` _(in HomeMarket.Cohort)_ |  |
| 225 | 11 | `double absorb(Cohort o)` _(in HomeMarket.Cohort)_ | Takes another row of its seller and class at its ask in (rekey(): rows meet only at one ask): every total summed, the ask the rows' value-weighted (meanAsk: theirs, to the bit), the months homes-weighted (monthsOf). |
| 236 | 1 | `CohortKey cohortKey()` _(in HomeMarket.Cohort)_ |  |
| 240 | 1 | **type** `private record CohortKey(Kind kind, String cell, int recipe, String dwelling, boolean insured, double ask)` | A row's identity: its seller, class, insurance and ask, so two rows meet only when they ask the same (rekey()). |
| 243 | 1 | **type** `private record DiscountBand(Kind kind, String cell, Key key, boolean insured, int band)` | WRS2: a seller's seasoned asks in one discount band, with the same class and insurance. |
| 251 | 24 | **type** `public static final class Exit` | RES5: Real Estate's homes of a class it has decided to sell (an exit: its spare-capacity or distress rule), by intent and ask: how many of its titles, what each asks and its months listed. |
| 258 | 1 | `public Exit()` _(in HomeMarket.Exit)_ |  |
| 261 | 1 | `Key key()` _(in HomeMarket.Exit)_ |  |
| 262 | 1 | `ExitKey exitKey()` _(in HomeMarket.Exit)_ |  |
| 263 | 5 | `Exit copy()` _(in HomeMarket.Exit)_ |  |
| 269 | 5 | `double absorb(Exit o)` _(in HomeMarket.Exit)_ | ...the same for an exit's rows. |
| 276 | 1 | **type** `private record ExitKey(int recipe, String dwelling, Intent intent, double ask)` |  |
| 282 | 6 | `static double meanAsk(double h1, double a1, double h2, double a2)` | Two rows' ask as one: the value-weighted mean, so the homes' listed value is what it was, and two equal asks that ask, to the bit; an ask not struck (0) takes the other's. |
| 294 | 4 | `static int monthsOf(double h1, int m1, double h2, int m2)` | Two rows' months listed as one: their homes-weighted mean, to the nearest month, so the months the homes have been on the market sum to what they did (a rounding). |
| 304 | 11 | **type** `public static final class Account` | One common recipe's account: the share of the recipe's weight the non-Real-Estate titles hold, the cash it holds, what it still owes Real Estate (callDue, the manager's own service in it callService), and the month's ... |
| 307 | 1 | `public Account()` _(in HomeMarket.Account)_ |  |
| 308 | 6 | `Account copy()` _(in HomeMarket.Account)_ |  |
| 317 | 1 | **type** `public record Charge(double tax, double fee, double ownerCost, double heat)` | What a home of a class costs its owner a month: the tax, the common fee, the private costs and the heat counted in GDS. |
| 320 | 10 | **type** `public static final class Snapshot` | The saved state: every figure the model keeps, nothing per home, building, mortgage or person. |
| 332 | 24 | **type** `static final class Info` | A class's facts for the month, struck from the economy and the inventory: nothing here is saved. |
| 346 | 1 | `double opCarry()` _(in HomeMarket.Info)_ |  |
| 348 | 1 | `double book()` _(in HomeMarket.Info)_ | What a title carries of the project's capital in Real Estate's books (EconomyManager.homesHeldElsewhere()), and what leaves them with it: the facility's part of a common title too. |
| 350 | 1 | `double title()` _(in HomeMarket.Info)_ | What a title is worth at cost: the home as its rent is struck on it, and its weight of the facility whose receipts are its owners'. |
| 352 | 1 | `double facilityNet()` _(in HomeMarket.Info)_ | What a title's owner nets of the facility a month: its weight of one structure's. |
| 353 | 1 | `double facilityNormalNet()` _(in HomeMarket.Info)_ |  |
| 354 | 1 | `double capacityPerHome()` _(in HomeMarket.Info)_ |  |
| 362 | 31 | **type** `static final class Listing` | Homes for sale this month, ONE LOT: the homes of a class a seller kind lists at one price (Real Estate's vacant, Real Estate's with a tenant, or the estates', the leavers' or the defaulters' cohorts of one ask), with ... |
| 372 | 3 | `Listing(Cohort cohort, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 375 | 4 | `private Listing(Kind kind, List<Cohort> cohorts, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 380 | 1 | `static Listing lot(Kind kind, Key key, double price)` _(in HomeMarket.Listing)_ | A lot of a seller kind's cohorts (filled by list()). |
| 382 | 5 | `static Listing exitLot(Exit e, boolean occupied, double homes)` _(in HomeMarket.Listing)_ | RES5: so many of an exit's homes, vacant or with their tenants, at its ask: Real Estate's own listing to the closing. |
| 388 | 1 | `void add(Cohort c)` _(in HomeMarket.Listing)_ | Puts a cohort in the lot: its homes are for sale in it. |
| 389 | 1 | `Owner from()` _(in HomeMarket.Listing)_ |  |
| 391 | 1 | `double homes()` _(in HomeMarket.Listing)_ | What the lot's cohorts hold in all: what they can sell (0 for Real Estate's). |
| 394 | 1 | **type** `private record LotKey(Key key, Kind kind, double ask)` |  |
| 397 | 13 | **type** `static final class Held` | One class's titles as the closings read them: the inventory's owned and occupied by owner, Real Estate's owned being what the others leave of the homes. |
| 400 | 6 | `double owned(Owner o)` _(in HomeMarket.Held)_ |  |
| 406 | 1 | `double occupied(Owner o)` _(in HomeMarket.Held)_ |  |
| 407 | 1 | `double vacant(Owner o)` _(in HomeMarket.Held)_ |  |
| 408 | 1 | `Held copy()` _(in HomeMarket.Held)_ |  |
| 417 | 55 | **type** `static final class MonthContext` | The month's facts, struck ONCE in month() and passed down: the class infos, the inventory's titles by class and owner (Held) and what the bank's rates and rooms were. |
| 435 | 1 | `MonthContext(Game game, Map<Key, Info> infos)` _(in HomeMarket.MonthContext)_ |  |
| 437 | 6 | `MonthContext(Game game, Map<Key, Info> infos, CreditRules rules)` _(in HomeMarket.MonthContext)_ | ...under the rules given: the month's own copy (HomeMarket.month()). |
| 444 | 10 | `void resync()` _(in HomeMarket.MonthContext)_ | Reads every class's titles from the inventory again, in one pass over its holdings. |
| 455 | 5 | `double rate(boolean insured)` _(in HomeMarket.MonthContext)_ | The rate a closing is struck at, insured or not. |
| 461 | 4 | `double rateMove()` _(in HomeMarket.MonthContext)_ | The move in the insured rate from its neutral value. |
| 466 | 4 | `Bank.HomeRoom room()` _(in HomeMarket.MonthContext)_ | What the bank can lend on the month's home mortgages, the two kinds together: read once; who closes keeps the running sums it is asked with. |
| 470 | 1 | `Held held(Key key)` _(in HomeMarket.MonthContext)_ |  |
| 474 | 6 | **type** `record Purchase(int listing, String cell, int tier, double quantity, int trade)` | What the household buyers ask for: so many homes of a listing (an index into the month's listings) for a cell at a down payment tier; since REV-HO2 the trade its buyers are, if they are a stage's traders (trades(): -1... |
| 475 | 1 | `Purchase(int listing, String cell, int tier, double quantity)` _(in HomeMarket.Purchase)_ |  |
| 478 | 1 | `boolean traders()` _(in HomeMarket.Purchase)_ | Whether its buyers are a stage's traders (trade: their place in the month's pending trades). |
| 482 | 3 | **type** `public record Closed(double homes, double value, double loan, double premium, double tax, double down, doub...` | What one closing moved; homes 0 is a refusal that changed nothing. |

### the state (lines 486-536)

| line | len | member | says |
|---:|---:|---|---|
| 506 | 1 | `void setHouseholdBuying(boolean on)` | Sets whether the households buy homes (default true). |
| 522 | 4 | `void setMarkdown(double m)` | Sets the monthly markdown (a harness's 0.5% or 2% case; the game never does). |
| 535 | 1 | `void holdQuotes(boolean on)` | Holds the classes' quotes through each month, or lets them lean again (a harness's case). |

### the reads (lines 537-659)

| line | len | member | says |
|---:|---:|---|---|
| 540 | 1 | `public List<Exit> exits()` | RES5: Real Estate's exits as they stand, copies. |
| 542 | 1 | `public double exitHomes(Key key)` | ...the homes of a class it has put up for sale, every intent and ask. |
| 544 | 1 | `public boolean exiting(int recipe)` | ...whether it is selling any of a recipe's homes: it builds none of that recipe while it is (RealEstate.plan(), no round trip). |
| 546 | 1 | `public double exitHomes()` | ...all of them, and what they ask in all. |
| 547 | 1 | `public double exitValue()` |  |
| 549 | 1 | `public double cohortValue()` | What the cohorts' homes ask in all (an unstruck row at nothing). |
| 551 | 1 | `public double tick()` | The least an ask falls to, in today's money. |
| 552 | 1 | `public double markdown()` |  |
| 560 | 15 | `public double[] ownBook(Game game)` | RES5: Real Estate's own book for its spare-capacity rule: the capacity (people a home holds) of its titles outside its exits, and of its let titles outside them, the exits' homes counted vacant first as list() lists t... |
| 580 | 12 | `public long standingHeld(Game game, BuildingsTemplate t)` | RES5: how many structures' worth of a recipe's homes Real Estate holds outside its exits: the capacity of its free titles over a structure's (a recipe that has sold one class of its homes still has the others to sell). |
| 593 | 1 | `public ClassRow classRow(Key key)` |  |
| 594 | 1 | `public double quote(Key key)` |  |
| 596 | 5 | `public double cohortLoans(boolean insured)` | What is still owed on the homes the seller cohorts hold, insured or not: the bank's, until each is sold (Game.refreshBank() reads it beside the households' own). |
| 606 | 5 | `double contractLoans(boolean insured)` | LP1: what is still owed on the contracts' loans among the seller cohorts, insured or not: cohortLoans() less the late principal each carries, which the bank advanced to the packages' holders on the schedule and which ... |
| 613 | 1 | `public double intake(boolean insured)` | LP1: the month's balance of a kind of loan (insured or not) taken into the pool of loans for sale: estates, leavers, defaults, spare homes and trades. |
| 615 | 1 | `public double defaults(boolean insured)` | ...the part of it that was defaults. |
| 617 | 1 | `public double interestCollected(boolean insured)` | ...the interest the month's sales collected on the kind's loans, less what went to the bank first for its advances on the arrears (pay()). |
| 619 | 1 | `public double writtenOff(boolean insured)` | ...and the kind's loans written off: the uninsured shortfall of the contracts' part (the arrears are paid first) and the loans with no title left (an insured shortfall is the treasury's claim). |
| 621 | 1 | `public List<Cohort> cohorts()` |  |
| 622 | 1 | `public Account account(int recipe)` |  |
| 623 | 1 | `public List<Account> accounts()` |  |
| 625 | 1 | `public double accountCash()` | What the common accounts hold: money on deposit that is nobody's till, for the audit's pools. |
| 626 | 1 | `public Charge charge(Key key)` |  |
| 628 | 1 | `public double flow(String name)` | The month's flow by name (the constants above, "homes <seller>" and "value <seller>"): 0 for a line nothing crossed. |
| 629 | 1 | `public Map<String, Double> flows()` |  |
| 631 | 1 | `public double closedHomes(int seller)` | Homes closed this month by a seller (0 Real Estate, 1 estate, 2 outbound, 3 default), and their value. |
| 632 | 1 | `public double closedValue(int seller)` |  |
| 634 | 1 | `public double homesSoldCash()` | What households paid Real Estate for the homes it sold them this month: its till's cash in, the books' "Homes sold". |
| 636 | 1 | `public double homesBoughtCash()` | What Real Estate paid the sellers who must (estates, leavers, defaulters) for the homes it bought from them this month: its till's cash out, the books' "Homes bought". |
| 638 | 1 | `public double paidToTreasury()` | What crossed to the treasury this month: the closing tax, the premiums and a forced sale's tax. |
| 640 | 1 | `public double insuranceClaimed()` | What the treasury paid the bank for insured losses. |
| 642 | 1 | `public double leftTheCity()` | What left the city with an outbound or abroad-defaulted seller. |
| 648 | 5 | `public void creditInterest(double interest)` | What the bank paid the common accounts on their deposits this month (HO1, as Parking.creditInterest() does the parking pools'): shared pro rata to their cash, into their cash. |
| 654 | 3 | `private void add(String name, double amount)` |  |
| 658 | 1 | `private static int sellerOf(Cohort c)` |  |

### the class facts (lines 660-735)

| line | len | member | says |
|---:|---:|---|---|
| 663 | 3 | `public double rate(Game game, boolean insured)` | The rate a closing is struck at: the bank's rate for a home mortgage at the policy rate, insured or not. |
| 668 | 5 | `private double rateMove(Game game)` | The move in the insured rate from its neutral value: what the cap rate passes (PASS) into a home's lender value. |
| 674 | 33 | `Map<Key, Info> infos(Game game)` |  |
| 709 | 1 | `private static boolean common(HousingRecipe r)` | Whether a recipe's homes are held in common: more than one to a structure. |
| 712 | 5 | `private static Parking.Capital project(EconomyManager em, BuildingsTemplate t)` | One project of a form at today's market value, its homes' capital and its optional facility's (Parking.capital()); a template with no form is all homes. |
| 722 | 5 | `private static double titleShare(HousingForms.Form f, HousingRecipe r, HousingRecipe.Dwelling d, Parking.Capital c)` | A title's share of one project's whole capital (REV-HO1 5): the home's own capital and, where the project is held in common, its weight of the facility. |
| 728 | 7 | `private ClassRow row(Info i)` |  |

### the unit charges (lines 736-898)

| line | len | member | says |
|---:|---:|---|---|
| 739 | 4 | `private static double baseFee(Info i)` | The base of a home's common fee, a month: its weight's share of the building's budget, the roof's share of the repairs, the manager's staff as billed, and the water. |
| 745 | 1 | `private static double baseService(Info i)` | ...the manager's own work in it. |
| 748 | 3 | `private static double facilityDue(Parking.Pool p)` | What one structure's parking facility costs its owners a month over what its bays take in, as last struck: their due of it at the next settlement, per unit of weight. |
| 753 | 9 | `private double ownersWeight(HousingInventory inv, int recipe)` | The owners' weight on a recipe, in structures: the homes the others hold times each home's share of one structure, whoever the other is. |
| 767 | 10 | `public double commonShare(Game game, int recipe)` | The share of a COMMON recipe (more than one home to a structure) the non-Real-Estate titles hold, by fixed weights, Real Estate's unsold homes in the denominator: 0 for a freehold recipe, a recipe with no structure, o... |
| 785 | 21 | `public double heldElsewhere(Game game, BuildingsTemplate t)` | The share of a residential template's finished projects (their whole capital, structure and land) that Real Estate no longer owns: the non-Real-Estate titles' shares (titleShare()) over the structures, read live off t... |
| 808 | 6 | `private double[] dueOf(Map<Key, Info> infos, HousingInventory inv, int recipe)` | What the owners of a recipe owe the common account this month for the homes' common budget, s x the budget; and the manager's own service in it. |
| 820 | 7 | `public double[] commonDue(Game game, int recipe)` | REU1, read-only: a COMMON recipe's month's budget struck now, at the month's prices, by who carries it: {the owners' due (dueOf(), what settleCommon() bills them), what Real Estate's own unsold homes carry of the same... |
| 832 | 5 | `private double carried(Game game, int recipe)` | What the account still owes, and what the pool's does for the facility (Parking's callDue), less the cash of both: what the owners' next fees carry beside the month's own budget (REV-HO1 4: a deficit nobody is billed ... |
| 848 | 1 | `public Map<Key, Charge> unitCharges(Game game)` | The charges per home of each class for the next settlement. |
| 850 | 22 | `Map<Key, Charge> unitCharges(Game game, Map<Key, Info> infos)` |  |
| 874 | 4 | `private static double serviceShare(Info i)` | The manager's own work in a class's private cost, of it: a freehold home's staff, if its building has any; a common home's is all in the fee. |
| 880 | 6 | `public double serviceOf(Map<Integer, Double> costs)` | What of the private costs paid, by recipe, is the manager's own work, its taxable sale. |
| 888 | 1 | `void strikeCharges(Game game)` | Strikes the charges into the class rows: step h of the month. |
| 890 | 8 | `void strikeCharges(Game game, Map<Key, Info> infos)` |  |

### the common accounts (lines 899-991)

| line | len | member | says |
|---:|---:|---|---|
| 901 | 5 | `private Account account(int recipe, boolean create)` |  |
| 911 | 1 | `void refreshShare(Game game, int recipe)` | Sets a common recipe's account share and the parking facility's common share to what the titles now hold, up or down. |
| 918 | 3 | `void physicalChanged(Game game, int recipe)` | A recipe's structures have changed: completed, taken down or lost (HousingInventory.onPhysicalChange(), once they stand or are gone). |
| 923 | 1 | `void refreshShare(MonthContext m, int recipe)` | ...the same, from the month's titles (MonthContext), which the caller has read again after the last title moved. |
| 926 | 11 | `double commonShare(MonthContext m, int recipe)` | commonShare(game, recipe) from the month's titles: the same sum, over the context's classes. |
| 938 | 6 | `private void setShare(Game game, int recipe, double s)` |  |
| 953 | 38 | `public double settleCommon(Game game, Map<Integer, Double> fees)` | The common accounts' settlement, once a month at the household settlement: each account takes the fees its owners paid (fees, by recipe), owes Real Estate its due (s x the homes' common budget), what it still owed and... |

### the lender's value, the quote and the listing pace (lines 992-1133)

| line | len | member | says |
|---:|---:|---|---|
| 995 | 3 | `static double normalAsk(Info i)` | The rent a class asks when it is in balance: the landlords' yield on its capital, or what it must ask to carry itself and clear the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). |
| 1007 | 4 | `private double capRate(double rateMove, Info i)` | The cap rate a class's lender value is struck at: the yield its NORMAL net income makes on the title's capital (never under MIN_CAP), plus PASS of the lender's rate move from neutral, and never under MIN_CAP in all. |
| 1012 | 4 | `private double vL(Info i, double occupancy, double rateMove)` |  |
| 1018 | 5 | `private double vL(MonthContext m, Info i)` | V_L of a class from the month's titles and rates. |
| 1025 | 7 | `public double vL(Game game, Key key)` | What a landlord who must borrow at the lender's rate would pay for one home of the class: 12 x NOI / cap rate, 0 where the home earns nothing. |
| 1034 | 4 | `public double capRate(Game game, Key key)` | The cap rate (MIN_CAP at the least) V_L is struck at. |
| 1043 | 3 | `static double pressure(double wanted, double offered, double homes)` | How far the month's funded demand and its asks are apart, -1 to 1: their gap over the larger of them, but never over less than a month's turnover of the class (SELL_PACE of its homes), so a few estates waiting in a cl... |
| 1052 | 4 | `static double leans(double quote, double vL, double x)` | What the quote leans toward: the pressure's EPS over itself, and the lender's value where the quote is under it and no pressure says otherwise. |
| 1058 | 5 | `static double pace(double quote, double reserve)` | The share of its stock of a class Real Estate lists in a month: nothing at or under its reserve, the whole SELL_PACE at SELL_GAP over it. |
| 1076 | 5 | `private double reserve(MonthContext m, Info i)` | RESERVE (HO1-G, 2026-12-01): what Real Estate asks a home of a class to fetch before it sells one. |
| 1083 | 4 | `public double reserve(Game game, Key key)` | What Real Estate asks a home of the class to fetch before it sells one, this month (what list() lists against). |
| 1089 | 6 | `double spareCash(Game game, Map<Key, Info> infos)` | Real Estate's cash above SPARE_MONTHS of what its own homes cost to operate. |
| 1097 | 5 | `double spareCash(MonthContext m)` | ...the same, from the month's titles. |
| 1103 | 4 | `private static double spare(Game game, double outgoings)` |  |
| 1113 | 6 | `private double collateral(Game game, Map<Key, Info> infos)` | What Real Estate's housing debt is secured on (REV-HO1 5): the titles it holds at their share of their projects' whole capital, the facility's in it, and the projects it is building at all of theirs: Real Estate's bal... |
| 1121 | 5 | `private double collateral(MonthContext m)` | ...the same, from the month's titles. |
| 1128 | 5 | `private static double released(Game game, Info i, double homes, double collateral)` | What the sale of homes releases of Real Estate's mortgages, with this much capital behind its debt: the titles' share of it, no more than its mortgages owe. |

### the cohorts (lines 1134-1263)

| line | len | member | says |
|---:|---:|---|---|
| 1140 | 5 | `void intakeFlows(Game game, HouseholdBalance balance)` | Takes in the homes the month's estates and leavers left, and the spare ones of households that became one (HouseholdBalance's captures): step a. |
| 1151 | 6 | `void intakeDefaults(Game game, HouseholdBalance balance)` | ...and the month's defaults, after accrual: payOwnerBills billed the owner this month's interest, tax, fees and costs on the same opening position and what it could not pay is in its arrears already, so a new default'... |
| 1164 | 74 | `void takeIn(Game game, List<HomeFlow> in, Kind kind)` | Makes the flows' homes a cohort of the kind (coalesced by kind, source cell, class and insurance: a row is never made for a count) and moves their titles from the households to the estate or the outbound owner, vacated. |
| 1240 | 9 | `private static Cohort owing(HomeFlow f, Kind kind, double homes)` | A flow's claims as a row of their own, of so many homes: what one settlement pays in their order (never a row of the market's). |
| 1251 | 12 | `void accrue()` | Each cohort owes a month more: the interest on its balance, and the charges on its homes, all of it owed to be paid from the sale. |

### the exits and the markdown (RES5) (lines 1264-1430)

| line | len | member | says |
|---:|---:|---|---|
| 1273 | 24 | `public double exit(Game game, BuildingsTemplate t, long structures, Intent intent)` | RES5: Real Estate puts up `structures` structures' worth of a recipe's homes for sale, standing: its spare-capacity rule's or its distress rule's decision (Game.retire(), where a demolition was refused since HO1). |
| 1303 | 9 | `double owesPoint(Cohort c)` | REV-WRS1 P1: the least point of the grid the market may cut a row of owners who live on to (a spare home's, a trader's): the one that pays what each of its homes will owe when next it can sell, the month's interest an... |
| 1314 | 5 | `private void soldFromExit(Exit e, double q, double gross)` | An exit's homes sold: off its row, with what they fetched and their months on the market. |
| 1344 | 39 | `void markAsksDown()` | RES5, the month's last step: every row the month offered that is still unsold asks `markdown` less next month, never under the tick (an ask at it stays there: the home is held, never given away), and what that took of... |
| 1384 | 3 | `private DiscountBand discountBand(Cohort c, int point)` |  |
| 1393 | 14 | `private void meetDiscounted(List<Cohort> seasoned, Map<DiscountBand, Integer> cheapest)` | WRS2: after the month's sales and ordinary markdown, offers unsold for a quote cycle can meet at the lowest ask of their own band. |
| 1416 | 14 | `void rekey()` | Every row keyed again by its ask, as its ask has moved (the markdown, a first listing's strike, a redenomination): rows of a seller and class that now ask the same, to the bit, are one row (absorb()), and no others me... |

### the ask grid (RES5, the delta look on 80cfab01a) (lines 1431-1513)

| line | len | member | says |
|---:|---:|---|---|
| 1434 | 1 | `private double rise()` | The grid's ratio, one step: what a month's markdown takes off, undone. |
| 1444 | 7 | `double askAt(int n)` | RES5: the grid's n-th ask, the tick times rise() n times: every ask the game strikes is one of these (gridFloor()), the markdown moves an ask one point down, and a redenomination scales the tick, so the asks with it, ... |
| 1459 | 12 | **type** `private record Asks(double tick, double markdown, double[] at)` | askAt()'s points for one tick and markdown (SSP1), each the same expression's value, worked out once. |
| 1460 | 10 | `static Asks of(double tick, double markdown, Asks was, int n)` _(in HomeMarket.Asks)_ |  |
| 1474 | 1 | `int stepOf(double ask)` | ...an ask's point on the grid: the nearest step (an ask on the grid is its own). |
| 1477 | 7 | `double gridFloor(double x)` | ...the dearest point of the grid at or under a price (to GRID_EPS, so an ask cut a step lands on its point), never under the tick. |
| 1492 | 5 | `private double entering(double at, java.util.function.DoublePredicate has)` | What homes coming in at a point of the grid `at` ask: the dearest point at or under it, at most JOIN_STEPS steps down, at which a row of their seller and class already asks (`has`), so they join that row; else `at`, a... |
| 1503 | 4 | `private double struck(Key key)` | What homes coming in ask: the class's quote, never under the tick, or 0 (not struck) while the class has no quote, for its first listing to strike. |
| 1509 | 4 | `private void merged(double cut, String markdown, String valueIn)` | What rows meeting changed of their asked value, booked (a rounding: they meet at one ask): a cut as the month's markdown, a gain as what came in. |

### the closing (lines 1514-1847)

| line | len | member | says |
|---:|---:|---|---|
| 1526 | 6 | `Closed close(Game game, Listing l, double q, String buyerCell, int tier)` | ONE closing, for every sale: homes of a listing, sold to a household cell at a down payment tier (buyerCell, tier) or, for a cohort's listing, bought by Real Estate (buyerCell null). |
| 1534 | 90 | `Closed close(MonthContext m, Listing l, double q, String buyerCell, int tier)` | ...the same with the month's class facts given (struck once); it reads the inventory itself, so the context's titles are read again by the caller. |
| 1626 | 4 | `private static HomeContracts.Contract contract(Game game, boolean insured, double rate, int amortization)` | The contract of the loans a month's closings make at the posted rate (HomeContracts): the month's, one to a kind. |
| 1632 | 12 | **type** `private static final class Posting` | What cohorts' sales pay out and book, summed over a closing's sales (or a month's), and posted once: post(). |
| 1656 | 25 | `private void sellLot(Game game, Listing l, double q, double gross, Posting p, CreditRules rules)` | A lot's sale of q homes for gross (WRS1): its rows sold whole, oldest first (the most months listed), as a listing service sells whole listings and an exchange fills the orders at one price in the order they came. |
| 1686 | 1 | **type** `private record Paid(double tax, double interest, double principal, double fees, double costs, double left)` | What some money paid of a row's claims, in their order: the property tax, the loan's interest, its principal, the common fees, the costs; and what is left of it. |
| 1689 | 16 | `private Paid pay(Cohort c, double f, double money, Posting p)` | Pays `money` on the share f of a row's claims in their order, booked for post(). |
| 1707 | 19 | `private void settle(Game game, Cohort c, double q, double gross, Posting p, CreditRules rules)` | A cohort's sale of q homes for gross: the claims on those homes' share of the row paid in priority from the proceeds, the shortfall on the loan, the net to its beneficiary (posted by post()). |
| 1733 | 25 | `private boolean soldShort(Game game, Cohort c, double f, double q, double gross, Posting p, CreditRules rules)` | A spare home (or, HO2, a traded one) that sells for less than is owed on it: its owners live on in the city and nobody has defaulted, so they pay what is short from their savings, theirs and no other household's of th... |
| 1760 | 13 | `private static void net(HouseholdBalance balance, Cohort c, double net, Posting p)` | What is left to a row's beneficiary once its claims are paid: the heirs', the defaulted cell's, the cell's whose spare home it was, or out of the city's. |
| 1775 | 36 | `private void post(Game game, Posting p)` | Pays what the sales settled owe and are owed, once each: the treasury its tax, the bank its loans, the accounts their fees, Real Estate its costs, the insured and uninsured losses, and the nets. |
| 1817 | 30 | `private void settleRemnants(MonthContext m)` | What the closings left too little of to sell (DUST or less in a row: no listing holds it, so no later sale could reach it): Real Estate takes the title at what the row asks and the row is settled whole, its claims and... |

### a home destroyed (REV-HO1 8) (lines 1848-1929)

| line | len | member | says |
|---:|---:|---|---|
| 1868 | 52 | `double destroyed(Game game, BuildingsTemplate t, long structures, long exposed, double land)` | HOMES DESTROYED, WHOEVER OWNED THEM: the owners' side of `structures` of a template about to be lost out of the `exposed` ones standing that no demolition is ordered for (Game.homesDestroyed() is the whole of it). |
| 1922 | 7 | `private void handToPackages(Game game, double[] intakeWas, double[] interestWas, double[] writtenWas)` | LP1: gives the Book what the packages' tallies gained since the snapshot (a home destroyed, between months) and puts the tallies back, so none is counted twice. |

### the month (lines 1930-1931)

### the household buyers (lines 1932-2395)

| line | len | member | says |
|---:|---:|---|---|
| 1935 | 1 | **type** `record Group(Key tenancy, double seekers)` | A tenancy group of a searching cell: the class its households rent in (null: they have no home of their own) and how many of them look to buy this month. |
| 1945 | 9 | **type** `record Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> grou...` | A renting cell's search as the books read it: its demand row (the renters' own), its mean household, its cars per household and its groups; since HO2 the bedrooms of the doors it weighs (a trader's: more than its own ... |
| 1947 | 3 | `Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> groups)` _(in HomeMarket.Search)_ |  |
| 1952 | 1 | `boolean traders()` _(in HomeMarket.Search)_ | Whether the seekers are a stage's traders (trades()). |
| 1956 | 1 | **type** `private record Shopping(HousingChoice.Demand demand, HomeLoan.Buyer buyer, List<HousingChoice.Lease> leases)` | A cell's mean household as the buyers' search reads it (searches(), trades()): its demand row at its housing budget, its Buyer, and its leases. |
| 1959 | 6 | `static HousingChoice.Demand demandOf(Household c, double count, double budget)` | The demand row of a cell's households as Game.clearTypedHousing builds it for the renters' clearing: the same size, children, stage and tier. |
| 1981 | 33 | `List<Search> searches(Game game)` | The cells that look to buy this month, read from the books. |
| 2016 | 11 | `private static Shopping shopping(Household c, HouseholdAccounts accounts, HousingMarket market, Map<String, List<HousingChoice....` | ...one cell's: what its mean household earns, takes home, must spend before housing, owes on other debt and has saved, and its demand row at what is left. |
| 2032 | 9 | `private static Map<String, List<HousingChoice.Lease>> leasesByCell(List<HousingChoice.Lease> leases)` | The leases by the cell they are of, in the book's order: a lease of cell "a#b" (an owner row of "a") is of "a#b" and of "a", as the test `cell equals the lease's or the lease's starts with the cell and '#'` reads it, ... |
| 2043 | 6 | `private static HousingChoice.Offer doorOf(Info i, double count)` | A class's door as a buyer weighs it: the dwelling's own figures, at the class's rental ask (the renters' own offer for it), `count` of them. |
| 2051 | 6 | `private Charge chargeOf(Key key, Map<Key, Charge> live)` | What a home of a class costs its owner a month: the struck charges, or the live ones before any were struck. |
| 2063 | 13 | **type** `private static final class Offering` | What the kernel sees of the month's listings: listings of one class at one price and one occupancy are ONE offering (their carry is the class's one), its supply their sum, so a month of many cohorts' listings is as fe... |
| 2074 | 1 | `Offering(Key key, double price, boolean occupied)` _(in HomeMarket.Offering)_ |  |
| 2077 | 1 | **type** `private record OfferingKey(Key key, double price, boolean occupied)` |  |
| 2080 | 8 | **type** `private static final class Door` | A class as the month's buyers weigh it, whatever its price: its door, what it costs its owner and its dwelling (struck once for every cell). |
| 2086 | 1 | `Door(Info i, Charge charge, int at)` _(in HomeMarket.Door)_ |  |
| 2100 | 154 | **type** `private final class Shopper` | A cell at the month's offerings: the homes it weighs and what its households can afford of them, as requests of the kernel's. |
| 2113 | 16 | `Shopper(Search s, Offering[] offs, int classes, Parking parking)` _(in HomeMarket.Shopper)_ |  |
| 2130 | 7 | `private boolean suits(Door d)` _(in HomeMarket.Shopper)_ |  |
| 2139 | 12 | `private boolean affords(int oi)` _(in HomeMarket.Shopper)_ | Whether any household of the cell can afford the offering at any tier; what it needs and its score are kept if so. |
| 2157 | 39 | `private List<Integer> weighed(java.util.Collection<Integer> owns)` _(in HomeMarket.Shopper)_ | The homes the cell weighs, best first: of the suitable offerings it could ever afford, the best scored MAX_CONSIDERED of those for sale and always the cheapest, the best few shadows, and each tenancy's own home if few... |
| 2198 | 55 | `void ask(int cell, Map<Key, List<Integer>> ownable, List<HomeLoan.Request> requests, List<Want> wants)` _(in HomeMarket.Shopper)_ | The cell's requests: per set of homes some of its households can afford, how many of its seekers those are, with the down payment tiers they would buy each of them at. |
| 2256 | 1 | **type** `private record Want(int cell, double[][] down)` | Whose a request is, and of what each of its choices sells to it the share bought at each down payment tier. |
| 2275 | 3 | `List<Purchase> search(Game game, List<Listing> listings, List<Search> searches)` | The households' asks for the month's listings, from the searches given: listings of one class, price and occupancy are one offer (Offering). |
| 2280 | 90 | `List<Purchase> search(MonthContext m, List<Listing> listings, List<Search> searches)` | ...the same with the month's class facts given (struck once). |
| 2384 | 3 | `List<Purchase> householdBuyers(Game game, List<Listing> listings)` | Step d's households: what the renting cells ask to buy of the month's listings (an index into them, the cell, the down payment tier, how many homes), as search() of searches() works it out. |
| 2389 | 6 | `List<Purchase> householdBuyers(MonthContext m, List<Listing> listings)` | ...the same with the month's class facts given (struck once), the month's traders with them (HO2: trades()). |

### owners through life (HO2) (lines 2396-3077)

| line | len | member | says |
|---:|---:|---|---|
| 2399 | 1 | **type** `private record StageTrade(String cell, HomeKey key, boolean up, double homes)` | One trade of the month: so many of a cell's households that would leave a class of home for a door of the size their stage chose, and which way. |
| 2415 | 12 | `Info chosen(Map<Key, Info> infos, HousingChoice.Demand d)` | The door a demand row would choose of the classes the market prices (a quote struck): the best scored of those that suit it, by HousingChoice.score(), the renters' and the buyers' own choice; the first of equals in th... |
| 2429 | 4 | `Info chosen(Game game, Map<Key, Info> infos, Household c)` | ...and a cell's, at its housing budget as its search reads it (the harnesses' premise: which door its stage would trade for). |
| 2454 | 50 | `void trades(MonthContext m)` | HO2, OWNERS THROUGH LIFE: the homes the month's stage movers brought into a cell that buys (the young turning 35, the established retiring, the seniors turning elders: HouseholdBalance.takeStageMoves()) are weighed by... |
| 2511 | 13 | `private Map<Integer, Double> tradersLeaving(HouseholdBalance balance, List<Purchase> asks, double[] done, List<Integer> ks, dou...` | The homes of one group's traders who bought a door (REV-HO2 2, its delta): per trade, what its asks in the group closed (ks, done), no more than the trade has left unsold or its cell still holds of the class it leaves. |
| 2532 | 12 | `private List<Sold> tradersSell(HouseholdBalance balance, Map<Integer, Double> leaving, double[] unsold)` | A booked group's traders' old homes out of their cells' positions for the market (REV-HO2 2): each trade's leaving homes (tradersLeaving()) taken out of the class it leaves; the closing puts them in a TRADE cohort onc... |
| 2546 | 1 | **type** `private record Sold(int trade, HomeFlow flow)` | One trade's old homes out of its cell for a group's purchases: which trade, and the flow its position gave. |
| 2556 | 1 | `private CreditRules monthRules(Game game)` | The rules a sale outside a MonthContext reads (the intake's, a destruction's): the month's copy, or the bank's own before the first month. |
| 2563 | 20 | `public void month(Game game)` | One month of the market, steps a to h of the notes' "The month" 2 in order. |
| 2585 | 1 | `List<Listing> list(Game game, Map<Key, Info> infos)` | Step c: lists Real Estate's homes above its reserve at the pace and every cohort's at its asking price. |
| 2588 | 3 | `private static void setListed(HousingInventory inv, Key key, Owner owner, double vacant, double occupied)` | Sets what an owner lists of a class in the inventory, when it is not what the inventory already lists. |
| 2597 | 79 | `List<Listing> list(MonthContext m)` | ...from the month's facts. |
| 2678 | 5 | `private Map<Key, List<Exit>> exitsByClass()` | RES5: Real Estate's exits grouped by class, in their order. |
| 2688 | 9 | `private double fitExits(List<Exit> ex, double owned)` | RES5: a class's exits cut to the titles Real Estate still holds of it (a fire or a buy-out takes titles, never an exit's record of them): each row in the same share, the cut recorded as gone. |
| 2703 | 11 | `void closePurchases(Game game, List<Listing> listings, Map<Key, Info> infos, List<Purchase> asks)` | Steps d and e, closing one ask at a time through close(), the primitive: what the households ask, rationed pro rata first to what each listing has, then to what the bank can lend (the insured and the uninsured togethe... |
| 2716 | 4 | `void closeMonth(MonthContext m, List<Listing> listings, List<Purchase> asks)` | Steps d and e as the month runs them: the same rationing, the closings applied in aggregate (closeBatch). |
| 2726 | 52 | `double[] ration(MonthContext m, List<Listing> listings, List<Purchase> asks)` | What each ask may close: the asks pro rata to what its listing has left, then the loans to the bank's room, one pool for both kinds, then Real Estate's sales to what it can fund of the debt they release (the spare cas... |
| 2779 | 4 | `private static double loanOf(Listing l, int tier, double q, int amortization)` |  |
| 2785 | 1 | **type** `private record Terms(double gross, double down, boolean insured, double loan, double premium, double tax, d...` | What a household closing moves: the price, the down payment's share, the financed loan and its premium, the closing tax and the cash the buyers put down. |
| 2787 | 5 | `private static Terms terms(double price, int tier, double q, int amortization)` |  |
| 2794 | 7 | **type** `private static final class CellLeft` | What a buying cell can still pay and how many of its households can still own a home, while a month's closings are decided. |
| 2799 | 1 | `CellLeft(Household c, int classes)` _(in HomeMarket.CellLeft)_ |  |
| 2803 | 8 | **type** `private static final class Bought` | The homes of a class a cell buys in a month on loans of one kind: one position of its books. |
| 2809 | 1 | `Bought(int at, String cell, Key key, boolean insured)` _(in HomeMarket.Bought)_ |  |
| 2813 | 25 | **type** `private static final class ReBooks` | Real Estate's books while a month's sales to households are decided: what close() would read of them before each closing, kept as each sale would leave them. |
| 2815 | 9 | `ReBooks(MonthContext m, double collateral)` _(in HomeMarket.ReBooks)_ |  |
| 2824 | 1 | `double spare()` _(in HomeMarket.ReBooks)_ |  |
| 2826 | 3 | `double released(Info i, double homes)` _(in HomeMarket.ReBooks)_ | What a sale of homes of a class releases of the mortgages (as released() reads it). |
| 2830 | 7 | `void sold(Info i, double q, double gross, double released)` _(in HomeMarket.ReBooks)_ | The books after a sale of q homes of a class for gross that released `released`: the price in, the mortgages prepaid out, the titles' capital and the carry gone. |
| 2839 | 1 | **type** `private record TitleKey(Key key, Owner from, boolean occupied)` |  |
| 2852 | 185 | `double[] closeBatch(MonthContext m, List<Listing> listings, List<Purchase> asks, double[] q)` | The month's household closings in AGGREGATE, which agree with closing the asks one by one through close() to the cent. |
| 3039 | 1 | `void realEstateBuys(Game game, List<Listing> listings, Map<Key, Info> infos)` | Step f: Real Estate buys, cheapest first, the cohorts' lots priced under V_L, with the cash it can spare, and none of its own. |
| 3041 | 16 | `void realEstateBuys(MonthContext m, List<Listing> listings)` |  |
| 3059 | 1 | `void strikeTrades(Game game, Map<Key, Info> infos)` | Step g: each class's trade (the price, count and value of the month's closings, or a stale month with its last price kept), then its quote leans toward demand, a lag at a time. |
| 3061 | 16 | `void strikeTrades(MonthContext m)` |  |

### the save (lines 3078-3204)

| line | len | member | says |
|---:|---:|---|---|
| 3080 | 11 | `public Snapshot snapshot()` |  |
| 3093 | 3 | `private static void finite(double v, String what)` | ...a figure of the save: a number, and not less than nothing past what a subtraction of two equal sums leaves (DUST), which is no reason to lose a city. |
| 3098 | 1 | `public void restore(Snapshot s)` | Validates the whole snapshot before replacing anything: a figure not finite or negative, a repeated key, a share past 1 or a row of nothing is refused. |
| 3107 | 66 | `public void restore(Snapshot s, double unit)` | ...a save's, in a city whose money is `unit` founding dollars to one of its own (Denomination.getUnit(), restored first): a save from before RES5 holds no tick, and its tick is the founding's cent in that money, ASK_T... |
| 3175 | 3 | `public void reset()` | A new city has sold no home. |
| 3180 | 24 | `public void redenominate(double scale)` | The quotes, charges, cohorts' money, accounts and the month's flows are money; the counts are not. |

