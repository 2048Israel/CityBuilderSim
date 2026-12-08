# HomeMarket.java - 2,962 lines · 204 methods · 32 constants · model

`ham/citybuildersim/HomeMarket.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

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

**Uses:** [HomeLoan](HomeLoan.md) (53), [Game](Game.md) (52), [HousingInventory](HousingInventory.md) (32), [HousingChoice](HousingChoice.md) (27), [Parking](Parking.md) (19), [HouseholdBalance](HouseholdBalance.md) (13), [HousingRecipe](HousingRecipe.md) (12), [Household](Household.md) (12), [HousingForms](HousingForms.md) (11), [EconomyManager](EconomyManager.md) (10), [RealEstate](RealEstate.md) (10), [BuildingsTemplate](BuildingsTemplate.md) (9), [Bank](Bank.md) (8), [CreditRules](CreditRules.md) (7), [HousingMarket](HousingMarket.md) (6), [TreasuryJournal](TreasuryJournal.md) (5), [BusinessDebtManager](BusinessDebtManager.md) (4), [BuildingManager](BuildingManager.md) (3), [WorkingHousehold](WorkingHousehold.md) (3), [HouseholdAccounts](HouseholdAccounts.md) (3), [HomeContracts](HomeContracts.md) (2), [AdultStage](AdultStage.md) (2), [RetiredHousehold](RetiredHousehold.md) (2), [PriceLevel](PriceLevel.md) (1), [CellSpread](CellSpread.md) (1)

**Used by (14):** [DataSave](DataSave.md), [Game](Game.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HouseholdBalance](HouseholdBalance.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [MoneyAudit](MoneyAudit.md), [MoneyPagesCheck](MoneyPagesCheck.md), [ParkingCheck](ParkingCheck.md), [PeopleScreen](PeopleScreen.md), [RES5Check](RES5Check.md), [RealEstate](RealEstate.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 37 | the dials |
| 93 | the names |
| 459 | the state |
| 493 | the reads |
| 597 | the class facts |
| 673 | the unit charges |
| 836 | the common accounts |
| 929 | the lender's value, the quote and the listing pace |
| 1071 | the cohorts |
| 1184 | the exits and the markdown (RES5) |
| 1282 | · the ask grid (RES5, the delta look on 80cfab01a) |
| 1338 | the closing |
| 1633 | a home destroyed (REV-HO1 8) |
| 1695 | the month |
| 1697 | the household buyers |
| 2161 | owners through life (HO2) |
| 2840 | the save |

## Enum constants

| line | constant | says |
|---:|---|---|
| 96 | `HomeMarket.Kind.ESTATE` |  |
| 96 | `HomeMarket.Kind.OUTBOUND` |  |
| 96 | `HomeMarket.Kind.DEFAULT` |  |
| 96 | `HomeMarket.Kind.SPARE` |  |
| 96 | `HomeMarket.Kind.TRADE` |  |
| 99 | `HomeMarket.Intent.ORDINARY` |  |
| 99 | `HomeMarket.Intent.DISTRESSED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `HomeMarket.COMMON_REPAIR` | `.3` | The share of a recipe's repairs that is the building's, paid through the common fee: the roof, the lifts and the halls (game policy, 70/30 with the units' own). |
| 42 | `HomeMarket.PASS` | `.4` | How much of the lender's rate move the landlords' cap rate passes into a home's value (estimated). |
| 44 | `HomeMarket.MIN_CAP` | `.02` | The least cap rate the lender's value is struck at: no home is worth more than 50 years of its net rent (estimated). |
| 46 | `HomeMarket.EPS` | `.5` | How far the quote leans toward demand when the funded matches sought and the homes offered are fully apart (estimated). |
| 48 | `HomeMarket.QUOTE_LAG` | `12` | The months the quote takes to close its gap to what it leans toward: it is sticky (estimated, resale clearing is slow). |
| 50 | `HomeMarket.SELL_PACE` | `.004` | The share of its stock of a class Real Estate lists in a month, at the full gap (estimated). |
| 52 | `HomeMarket.SELL_GAP` | `.1` | The quote's gap over the lender's value at which Real Estate lists at the full pace (estimated). |
| 54 | `HomeMarket.NATURAL_VACANCY` | `.07` | The share of a class's homes to let that stands empty in an ordinary year: the U.S. |
| 56 | `HomeMarket.VACANCY_LAG` | `12` | The months the class's empty share is averaged over (its running mean): a home's lease, and a new building's letting up. |
| 58 | `HomeMarket.MARKDOWN` | `.01` | The share an exit's ask falls each month it stays listed and unsold, a cohort's or Real Estate's: RES1's starting value (spec-real-estate 7.3, ★6; 0.5% and 2% are its sensitivity, docs/queue/RES5-notes.md). |
| 60 | `HomeMarket.ASK_TICK` | `PriceLevel.atFounding(.01)` | The least an exit asks: today's cent priced at the founding's level (times PriceLevel.FACTOR, EP1), so an unsold home is held at it and never given away, and a city at any price level asks on the same points of the gr... |
| 62 | `HomeMarket.JOIN_STEPS` | `2` | The most markdown steps under their own struck ask that homes taken in go to join a row their seller already asks of the class (RES5, entering()): a home asks under its own schedule by less than three months' markdown... |
| 64 | `HomeMarket.GRID_EPS` | `1e-12` | The rounding a price is read on the ask grid with (gridFloor()): an ask marked down a step lands on the grid point under it, not the one below that. |
| 66 | `HomeMarket.SPARE_MONTHS` | `3` | The months of its operating outgoings Real Estate keeps before it spends its cash on a cohort's homes (estimated). |
| 68 | `HomeMarket.DEFAULT_RATE` | `1.0 / 9` | The share of the homes in arrears that default in a month: a ninth, three months to the lender's sale (estimated). |
| 70 | `HomeMarket.CURE` | `.08` | The share of each amount an owner owes on a home (the loan's arrears, fees, tax and upkeep) that the next month's bill adds to be paid down: 8% a month (estimated). |
| 72 | `HomeMarket.ARREARS_MONTHS` | `3` | The months the homes behind take to reach the share of the homes whose bill went unpaid: arrears are three consecutive months unpaid (the lender's definition, estimated). |
| 74 | `HomeMarket.MAX_CONSIDERED` | `12` | The most offers a group of buyers weighs in a month: a household looks at about a dozen homes (estimated). |
| 76 | `HomeMarket.MAX_LOTS` | `4` | The most lots of one class at different prices (a class's estates and leavers, waiting longer and cheaper) that list holds (estimated). |
| 78 | `HomeMarket.MAX_SHADOWS` | `3` | The most classes Real Estate does not list that a list holds besides the homes for sale, so demand for them is read (estimated). |
| 80 | `HomeMarket.WANT_YOUNG` | `.36` | The share of a young working cell's households (18 to 34) that want to own their home, the brief's figure (estimated). |
| 82 | `HomeMarket.WANT_ESTABLISHED` | `.68` | The share of an established working cell's households (35 to 69) that want to own their home (estimated). |
| 84 | `HomeMarket.WANT_RETIRED` | `.80` | The share of a retired cell's households that want to own their home (estimated). |
| 86 | `HomeMarket.BUY_PACE` | `1.0 / 3` | The share of the gap between the homes a cell wants to own and the ones it owns that its households try to buy in a year: a third (estimated). |
| 89 | `HomeMarket.DUST` | `1e-9` | The slack, relative to the figure, that a sum of products may differ from the stock before a closing calls it more than there is. |
| 91 | `HomeMarket.ROUNDING` | `1e-12` | A sale of all of a row's homes but this share of them is a sale of them all: what is left is the arithmetic's. |
| 107 | `HomeMarket.EXIT_HOMES_IN` | `"homes put up by Real Estate's exits", EXIT_VALUE_IN = "exits' asks put up", ...` | The exits' flows (RES5): Real Estate's homes put up for sale and their asks at intake; its exits' homes sold, what they fetched and their months on the market (a sum of homes x months: its mean is over the homes sold)... |
| 115 | `HomeMarket.CLOSING_TAX_PAID` | `"closing tax", PREMIUMS = "premiums", LOANS_ADVANCED = "loans advanced", DOWN...` | The month's flows by name: money lines unless the name starts with "homes" (a count). |
| 130 | `HomeMarket.STAGE_HOMES` | `"homes that moved stage", TRADED_UP = "homes put up to trade up", TRADED_DOWN...` | HO2's flows (trades()): the homes the month's stage movers brought into the cells that buy; the homes their traders sought, of which those they bought that month and those whose owners found no door and kept them (REV... |
| 133 | `HomeMarket.SELLERS` | `{ "Real Estate", "estate", "outbound", "default", "spare", "trade" }` |  |
| 456 | `HomeMarket.Closed.NONE` | `new Closed(0, 0, 0, 0, 0, 0, 0, 0)` |  |
| 2174 | `HomeMarket.TRADE_LEAST` | `1e-6` | The fewest homes a trade of the month closes (REV-HO2): a trade whose asks come to less closes none of them and its traders keep their homes. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 137 | `public int recipe` |  |
| 138 | `public String dwelling` |  |
| 140 | `public double quote, lastTrade, tradeQuantity, tradeValue` | The ordinary price per home, last trade's price and the month's trade (a count and a value), and the months since a trade. |
| 141 | `public int stale` |  |
| 143 | `public double listedVacant, listedOccupied` | What Real Estate listed this month, vacant and with a tenant. |
| 145 | `public double tax, fee, ownerCost, heat` | The charges per home struck at the month's end for the next settlement. |
| 147 | `public double service` | The share of the owner's cost that is the manager's own people's work, its taxable sale; the rest is bills it pays on the owner's account (REV-HO1 6). |
| 149 | `public double empty` | The share of Real Estate's homes of the class that stood empty, its running mean over VACANCY_LAG months (what reserve() reads). |
| 150 | `transient double monthHomes, monthValue, wanted, offered` |  |
| 169 | `public Kind kind` |  |
| 170 | `public String cell` |  |
| 171 | `public int recipe` |  |
| 172 | `public String dwelling` |  |
| 173 | `public boolean insured` |  |
| 174 | `public double homes, basis, balance, rateWeight, owedLoan, owedFee, owedTax, owedCost` |  |
| 175 | `public int age` |  |
| 177 | `public double ask` | RES5: the ask per home (saved), which the row is keyed by: homes of a seller and class at another ask are another row. |
| 179 | `private transient Key key` |  |
| 181 | `private transient Posting settled` | The posting it was last settled in. |
| 183 | `private transient boolean offered` | Whether this month's listing offered it (markdown() cuts only what was offered and stayed unsold). |
| 228 | `public int recipe` |  |
| 229 | `public String dwelling` |  |
| 230 | `public Intent intent` |  |
| 232 | `public double homes, ask` | The homes, and what each asks (saved), which the row is keyed by, as a cohort's. |
| 233 | `public int age` |  |
| 235 | `private transient Key key` |  |
| 236 | `private transient boolean offered` |  |
| 281 | `public int recipe` |  |
| 282 | `public double share, cash, callDue, callService, due, received, paid, facility, drawn` |  |
| 297 | `public List<ClassRow> classes` |  |
| 298 | `public List<Cohort> cohorts` |  |
| 299 | `public List<Account> accounts` |  |
| 300 | `public Map<String, Double> flows` |  |
| 301 | `public boolean struck` |  |
| 303 | `public List<Exit> exits` | RES5: Real Estate's exits, and the least an ask falls to in the money of the save (0, an older save's: ASK_TICK, the founding's cent). |
| 304 | `public double tick` |  |
| 309 | `Key key` |  |
| 310 | `BuildingsTemplate t` |  |
| 311 | `HousingInventory.Stock stock` |  |
| 312 | `EconomyManager.CarryParts p` |  |
| 314 | `double phi, w, capital, ask, full, optional` | phi: the optional parking facility's share of a standing project's capital; w the home's fixed weight of one structure; capital what its rent is struck on (no separately let parking); full one project's whole capital,... |
| 316 | `double share` | The title's share of the whole project: the home's own capital and its weight's of a common facility, the shares of a project's titles adding to 1 (REV-HO1 5). |
| 318 | `double facility, facilityNormal` | A project's facility, a month: what it makes over its carry as last struck, and what it makes at the normal ask, fully let (both per structure). |
| 320 | `double service` | The manager's own people's work on one project, as billed to owners (EconomyManager.managementBill()). |
| 321 | `boolean common` |  |
| 339 | `Cohort cohort` |  |
| 341 | `Exit exit` | RES5: the exit a lot of Real Estate's is from (null: its ordinary listing, or a cohort's lot). |
| 342 | `final List<Cohort> cohorts` |  |
| 343 | `final Kind kind` |  |
| 344 | `final Key key` |  |
| 345 | `final boolean occupied` |  |
| 346 | `double left` |  |
| 347 | `final double price` |  |
| 374 | `double homes` |  |
| 375 | `final double[] owned` |  |
| 394 | `final Game game` |  |
| 395 | `final Map<Key, Info> infos` |  |
| 396 | `final Map<Key, Held> held` |  |
| 397 | `private final double[] rates` |  |
| 398 | `private Bank.HomeRoom room` |  |
| 399 | `private double move` |  |
| 401 | `final CreditRules rules` | The city's lending rules as the month found them (HO4, CreditRules): one copy, so a search, its closings and their contracts are struck by the same rules. |
| 408 | `final Map<String, Double> cashLeft` | What each buying cell may still put down in the one-by-one closings (closePurchases()): the savings it held as they began, less what it has put down since, as closeBatch's CellLeft decides. |
| 461 | `private final Map<Key, ClassRow> classes` |  |
| 462 | `private final Map<CohortKey, Cohort> cohorts` |  |
| 463 | `private final Map<Integer, Account> accounts` |  |
| 464 | `private Map<String, Double> flows` |  |
| 465 | `private boolean struck` |  |
| 467 | `private boolean householdBuying` | Whether the households buy: off, the market still strikes its charges and runs its cohorts but no household closes (a fixture about something else, as ParkingCheck's; not saved). |
| 469 | `static boolean startsBuying` | Whether a market made now starts with the households buying: a harness whose village must see no owner in its first months sets it false while the village is built and restores it (the game never does; not saved). |
| 475 | `private final Map<ExitKey, Exit> exits` | RES5: Real Estate's exits, keyed by class, intent and ask (saved). |
| 483 | `private double tick` | RES5: the least an ask falls to, in the city's money: ASK_TICK, the founding's cent, scaled with every redenomination (saved). |
| 485 | `private double markdown` | RES5: the markdown this market applies: MARKDOWN, or a harness's sensitivity case (setMarkdown; not saved). |
| 1458 | `boolean physical` | Whether what is being settled is a home destroyed (destroyed()): its loan's shortfall is no default insurer's to pay. |
| 1459 | `double tax, interest, principal, costs, service, lossInsured, lossUninsured, lossOther, gain, outbound, fro...` |  |
| 1460 | `final Map<Integer, Double> fees` |  |
| 1461 | `final Map<String, Double> heirs` |  |
| 1463 | `final Map<TitleKey, Double> rest` | What the sales of whole rows left of their titles, less than a rounding of each, by whose they are: Real Estate's, as what a remnant leaves is (settleRemnants()). |
| 1464 | `int calls, cohorts` |  |
| 1829 | `final Key key` |  |
| 1830 | `final double price` |  |
| 1831 | `final boolean occupied` |  |
| 1832 | `boolean ownable` |  |
| 1834 | `boolean exitLet` | RES5: an exit's let homes, for sale to their tenants alone and not the class's market (list()): what its tenants are left wanting is no demand of the class's (search()). |
| 1835 | `double supply` |  |
| 1836 | `final List<Integer> listings` |  |
| 1837 | `Door door` |  |
| 1838 | `HomeLoan.Terms terms` |  |
| 1846 | `final Key key` |  |
| 1847 | `final HousingChoice.Offer offer` |  |
| 1848 | `final Charge charge` |  |
| 1849 | `final HousingRecipe.Dwelling dwelling` |  |
| 1850 | `final int at` |  |
| 1855 | `int mostRequests, mostSets, mostOffers, mostSuitable` | The largest figures a search has met, for the harnesses to print (not saved, not part of the model): the requests of one search, and of one cell the sets of homes its households can afford, the offers kept and the off... |
| 1858 | `int lastSettlements, lastCohortsSettled, lastTitleMoves, lastPositions, lastClosed` | What the last aggregate closing did, for the harnesses to count (not saved, not part of the model): the cohort settlements it made, the cohorts they were of, the title moves, the positions added and the asks it closed. |
| 1866 | `private final Search s` |  |
| 1867 | `private final Offering[] offs` |  |
| 1868 | `private final int classes` |  |
| 1869 | `private final Parking parking` |  |
| 1870 | `private final HomeLoan.Reach reach` |  |
| 1871 | `private final double[] score` |  |
| 1872 | `private final HomeLoan.Needs[] needs` |  |
| 1873 | `private final boolean[] weighed, suits` |  |
| 1874 | `private final double[] scoreOf` |  |
| 1875 | `private final HomeLoan.Carry[] carryOf` |  |
| 1876 | `private final java.util.Comparator<Integer> better` |  |
| 2166 | `private final List<StageTrade> pending` | The month's trades, struck by trades(): a trader's home is put up only once it has bought (closeBatch()), and cleared at the month's closings. |
| 2168 | `private final List<Search> traderSearches` | ...and their searches, one a trade, its place its index: a door of the size their stage would choose, their home's equity theirs to put down. |
| 2318 | `private transient CreditRules monthRules` | The city's lending rules as this month found them (HO4, CreditRules): struck once at the month's start (month()) and read by its intake, its MonthContext and every short sale in it, so a month reads one set whatever t... |
| 2557 | `final double households` |  |
| 2558 | `double cash, owners` |  |
| 2560 | `final Bought[] groups` | What it buys, by class and by whether the loans are insured. |
| 2566 | `final int at` |  |
| 2567 | `final String cell` |  |
| 2568 | `final Key key` |  |
| 2569 | `final boolean insured` |  |
| 2570 | `double homes, gross, loan, cash` |  |
| 2576 | `double cash, outgoings, principal, mortgage, collateral` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 35 | 2928 | **type** `public final class HomeMarket` | The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a defaulter) list each month, at what price, to whom it closes, and who is paid what when it does. |

### the dials (lines 37-92)

### the names (lines 93-458)

| line | len | member | says |
|---:|---:|---|---|
| 96 | 1 | **type** `public enum Kind` | Who is selling: the four cohorts that must sell (a home is Real Estate's to list by its own pace, or by its exit: Exit, so it is no cohort), and since HO2 the owners who trade the home their stage left them for the on... |
| 99 | 1 | **type** `public enum Intent` | Why Real Estate is selling homes it would otherwise hold (RES5): its spare-capacity rule (a glut it loses money on) or its distress rule. |
| 136 | 26 | **type** `public static final class ClassRow` | One class's saved figures and the charges struck for it: public fields so Gson saves them as they stand. |
| 151 | 1 | `public ClassRow()` _(in HomeMarket.ClassRow)_ |  |
| 152 | 1 | `Key key()` _(in HomeMarket.ClassRow)_ |  |
| 153 | 8 | `ClassRow copy()` _(in HomeMarket.ClassRow)_ |  |
| 168 | 49 | **type** `public static final class Cohort` | Homes that must be sold, summed by kind, source cell, class, whether the loan is insured and ask: the position's fields as totals, the months waited, and what each home asks (RES5: its own, struck at intake and marked... |
| 178 | 1 | `public Cohort()` _(in HomeMarket.Cohort)_ |  |
| 184 | 1 | `Key key()` _(in HomeMarket.Cohort)_ |  |
| 185 | 1 | `Owner owner()` _(in HomeMarket.Cohort)_ |  |
| 186 | 8 | `Cohort copy()` _(in HomeMarket.Cohort)_ |  |
| 195 | 4 | `void scale(double f)` _(in HomeMarket.Cohort)_ | Every total times f: the share of the row that a sale takes is f, what stays is 1 - f. |
| 199 | 3 | `void money(double s)` _(in HomeMarket.Cohort)_ |  |
| 207 | 8 | `double absorb(Cohort o)` _(in HomeMarket.Cohort)_ | Takes another row of its seller and class at its ask in (rekey(): rows meet only at one ask): every total summed, the ask the rows' value-weighted (meanAsk: theirs, to the bit), the months homes-weighted (monthsOf). |
| 215 | 1 | `CohortKey cohortKey()` _(in HomeMarket.Cohort)_ |  |
| 219 | 1 | **type** `private record CohortKey(Kind kind, String cell, int recipe, String dwelling, boolean insured, double ask)` | A row's identity: its seller, class, insurance and ask, so two rows meet only when they ask the same (rekey()). |
| 227 | 24 | **type** `public static final class Exit` | RES5: Real Estate's homes of a class it has decided to sell (an exit: its spare-capacity or distress rule), by intent and ask: how many of its titles, what each asks and its months listed. |
| 234 | 1 | `public Exit()` _(in HomeMarket.Exit)_ |  |
| 237 | 1 | `Key key()` _(in HomeMarket.Exit)_ |  |
| 238 | 1 | `ExitKey exitKey()` _(in HomeMarket.Exit)_ |  |
| 239 | 5 | `Exit copy()` _(in HomeMarket.Exit)_ |  |
| 245 | 5 | `double absorb(Exit o)` _(in HomeMarket.Exit)_ | ...the same for an exit's rows. |
| 252 | 1 | **type** `private record ExitKey(int recipe, String dwelling, Intent intent, double ask)` |  |
| 258 | 6 | `static double meanAsk(double h1, double a1, double h2, double a2)` | Two rows' ask as one: the value-weighted mean, so the homes' listed value is what it was, and two equal asks that ask, to the bit; an ask not struck (0) takes the other's. |
| 270 | 4 | `static int monthsOf(double h1, int m1, double h2, int m2)` | Two rows' months listed as one: their homes-weighted mean, to the nearest month, so the months the homes have been on the market sum to what they did (a rounding). |
| 280 | 11 | **type** `public static final class Account` | One common recipe's account: the share of the recipe's weight the non-Real-Estate titles hold, the cash it holds, what it still owes Real Estate (callDue, the manager's own service in it callService), and the month's ... |
| 283 | 1 | `public Account()` _(in HomeMarket.Account)_ |  |
| 284 | 6 | `Account copy()` _(in HomeMarket.Account)_ |  |
| 293 | 1 | **type** `public record Charge(double tax, double fee, double ownerCost, double heat)` | What a home of a class costs its owner a month: the tax, the common fee, the private costs and the heat counted in GDS. |
| 296 | 10 | **type** `public static final class Snapshot` | The saved state: every figure the model keeps, nothing per home, building, mortgage or person. |
| 308 | 24 | **type** `static final class Info` | A class's facts for the month, struck from the economy and the inventory: nothing here is saved. |
| 322 | 1 | `double opCarry()` _(in HomeMarket.Info)_ |  |
| 324 | 1 | `double book()` _(in HomeMarket.Info)_ | What a title carries of the project's capital in Real Estate's books (EconomyManager.homesHeldElsewhere()), and what leaves them with it: the facility's part of a common title too. |
| 326 | 1 | `double title()` _(in HomeMarket.Info)_ | What a title is worth at cost: the home as its rent is struck on it, and its weight of the facility whose receipts are its owners'. |
| 328 | 1 | `double facilityNet()` _(in HomeMarket.Info)_ | What a title's owner nets of the facility a month: its weight of one structure's. |
| 329 | 1 | `double facilityNormalNet()` _(in HomeMarket.Info)_ |  |
| 330 | 1 | `double capacityPerHome()` _(in HomeMarket.Info)_ |  |
| 338 | 31 | **type** `static final class Listing` | Homes for sale this month, ONE LOT: the homes of a class a seller kind lists at one price (Real Estate's vacant, Real Estate's with a tenant, or the estates', the leavers' or the defaulters' cohorts of one asking age)... |
| 348 | 3 | `Listing(Cohort cohort, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 351 | 4 | `private Listing(Kind kind, List<Cohort> cohorts, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 356 | 1 | `static Listing lot(Kind kind, Key key, double price)` _(in HomeMarket.Listing)_ | A lot of a seller kind's cohorts (filled by list()). |
| 358 | 5 | `static Listing exitLot(Exit e, boolean occupied, double homes)` _(in HomeMarket.Listing)_ | RES5: so many of an exit's homes, vacant or with their tenants, at its ask: Real Estate's own listing to the closing. |
| 364 | 1 | `void add(Cohort c)` _(in HomeMarket.Listing)_ | Puts a cohort in the lot: its homes are for sale in it. |
| 365 | 1 | `Owner from()` _(in HomeMarket.Listing)_ |  |
| 367 | 1 | `double homes()` _(in HomeMarket.Listing)_ | What the lot's cohorts hold in all: what they can sell (0 for Real Estate's). |
| 370 | 1 | **type** `private record LotKey(Key key, Kind kind, double ask)` |  |
| 373 | 13 | **type** `static final class Held` | One class's titles as the closings read them: the inventory's owned and occupied by owner, Real Estate's owned being what the others leave of the homes. |
| 376 | 6 | `double owned(Owner o)` _(in HomeMarket.Held)_ |  |
| 382 | 1 | `double occupied(Owner o)` _(in HomeMarket.Held)_ |  |
| 383 | 1 | `double vacant(Owner o)` _(in HomeMarket.Held)_ |  |
| 384 | 1 | `Held copy()` _(in HomeMarket.Held)_ |  |
| 393 | 52 | **type** `static final class MonthContext` | The month's facts, struck ONCE in month() and passed down: the class infos, the inventory's titles by class and owner (Held) and what the bank's rates and rooms were. |
| 409 | 1 | `MonthContext(Game game, Map<Key, Info> infos)` _(in HomeMarket.MonthContext)_ |  |
| 411 | 5 | `MonthContext(Game game, Map<Key, Info> infos, CreditRules rules)` _(in HomeMarket.MonthContext)_ | ...under the rules given: the month's own copy (HomeMarket.month()). |
| 417 | 10 | `void resync()` _(in HomeMarket.MonthContext)_ | Reads every class's titles from the inventory again, in one pass over its holdings. |
| 428 | 5 | `double rate(boolean insured)` _(in HomeMarket.MonthContext)_ | The rate a closing is struck at, insured or not. |
| 434 | 4 | `double rateMove()` _(in HomeMarket.MonthContext)_ | The move in the insured rate from its neutral value. |
| 439 | 4 | `Bank.HomeRoom room()` _(in HomeMarket.MonthContext)_ | What the bank can lend on the month's home mortgages, the two kinds together: read once; who closes keeps the running sums it is asked with. |
| 443 | 1 | `Held held(Key key)` _(in HomeMarket.MonthContext)_ |  |
| 447 | 6 | **type** `record Purchase(int listing, String cell, int tier, double quantity, int trade)` | What the household buyers ask for: so many homes of a listing (an index into the month's listings) for a cell at a down payment tier; since REV-HO2 the trade its buyers are, if they are a stage's traders (trades(): -1... |
| 448 | 1 | `Purchase(int listing, String cell, int tier, double quantity)` _(in HomeMarket.Purchase)_ |  |
| 451 | 1 | `boolean traders()` _(in HomeMarket.Purchase)_ | Whether its buyers are a stage's traders (trade: their place in the month's pending trades). |
| 455 | 3 | **type** `public record Closed(double homes, double value, double loan, double premium, double tax, double down, doub...` | What one closing moved; homes 0 is a refusal that changed nothing. |

### the state (lines 459-492)

| line | len | member | says |
|---:|---:|---|---|
| 472 | 1 | `void setHouseholdBuying(boolean on)` | Sets whether the households buy homes (default true). |
| 488 | 4 | `void setMarkdown(double m)` | Sets the monthly markdown (a harness's 0.5% or 2% case; the game never does). |

### the reads (lines 493-596)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 1 | `public List<Exit> exits()` | RES5: Real Estate's exits as they stand, copies. |
| 498 | 1 | `public double exitHomes(Key key)` | ...the homes of a class it has put up for sale, every intent and ask. |
| 500 | 1 | `public boolean exiting(int recipe)` | ...whether it is selling any of a recipe's homes: it builds none of that recipe while it is (RealEstate.plan(), no round trip). |
| 502 | 1 | `public double exitHomes()` | ...all of them, and what they ask in all. |
| 503 | 1 | `public double exitValue()` |  |
| 505 | 1 | `public double cohortValue()` | What the cohorts' homes ask in all (an unstruck row at nothing). |
| 507 | 1 | `public double tick()` | The least an ask falls to, in today's money. |
| 508 | 1 | `public double markdown()` |  |
| 516 | 15 | `public double[] ownBook(Game game)` | RES5: Real Estate's own book for its spare-capacity rule: the capacity (people a home holds) of its titles outside its exits, and of its let titles outside them, the exits' homes counted vacant first as list() lists t... |
| 536 | 12 | `public long standingHeld(Game game, BuildingsTemplate t)` | RES5: how many structures' worth of a recipe's homes Real Estate holds outside its exits: the capacity of its free titles over a structure's (a recipe that has sold one class of its homes still has the others to sell). |
| 549 | 1 | `public ClassRow classRow(Key key)` |  |
| 550 | 1 | `public double quote(Key key)` |  |
| 552 | 5 | `public double cohortLoans(boolean insured)` | What is still owed on the homes the seller cohorts hold, insured or not: the bank's, until each is sold (Game.refreshBank() reads it beside the households' own). |
| 558 | 1 | `public List<Cohort> cohorts()` |  |
| 559 | 1 | `public Account account(int recipe)` |  |
| 560 | 1 | `public List<Account> accounts()` |  |
| 562 | 1 | `public double accountCash()` | What the common accounts hold: money on deposit that is nobody's till, for the audit's pools. |
| 563 | 1 | `public Charge charge(Key key)` |  |
| 565 | 1 | `public double flow(String name)` | The month's flow by name (the constants above, "homes <seller>" and "value <seller>"): 0 for a line nothing crossed. |
| 566 | 1 | `public Map<String, Double> flows()` |  |
| 568 | 1 | `public double closedHomes(int seller)` | Homes closed this month by a seller (0 Real Estate, 1 estate, 2 outbound, 3 default), and their value. |
| 569 | 1 | `public double closedValue(int seller)` |  |
| 571 | 1 | `public double homesSoldCash()` | What households paid Real Estate for the homes it sold them this month: its till's cash in, the books' "Homes sold". |
| 573 | 1 | `public double homesBoughtCash()` | What Real Estate paid the sellers who must (estates, leavers, defaulters) for the homes it bought from them this month: its till's cash out, the books' "Homes bought". |
| 575 | 1 | `public double paidToTreasury()` | What crossed to the treasury this month: the closing tax, the premiums and a forced sale's tax. |
| 577 | 1 | `public double insuranceClaimed()` | What the treasury paid the bank for insured losses. |
| 579 | 1 | `public double leftTheCity()` | What left the city with an outbound or abroad-defaulted seller. |
| 585 | 5 | `public void creditInterest(double interest)` | What the bank paid the common accounts on their deposits this month (HO1, as Parking.creditInterest() does the parking pools'): shared pro rata to their cash, into their cash. |
| 591 | 3 | `private void add(String name, double amount)` |  |
| 595 | 1 | `private static int sellerOf(Cohort c)` |  |

### the class facts (lines 597-672)

| line | len | member | says |
|---:|---:|---|---|
| 600 | 3 | `public double rate(Game game, boolean insured)` | The rate a closing is struck at: the bank's rate for a home mortgage at the policy rate, insured or not. |
| 605 | 5 | `private double rateMove(Game game)` | The move in the insured rate from its neutral value: what the cap rate passes (PASS) into a home's lender value. |
| 611 | 33 | `Map<Key, Info> infos(Game game)` |  |
| 646 | 1 | `private static boolean common(HousingRecipe r)` | Whether a recipe's homes are held in common: more than one to a structure. |
| 649 | 5 | `private static Parking.Capital project(EconomyManager em, BuildingsTemplate t)` | One project of a form at today's market value, its homes' capital and its optional facility's (Parking.capital()); a template with no form is all homes. |
| 659 | 5 | `private static double titleShare(HousingForms.Form f, HousingRecipe r, HousingRecipe.Dwelling d, Parking.Capital c)` | A title's share of one project's whole capital (REV-HO1 5): the home's own capital and, where the project is held in common, its weight of the facility. |
| 665 | 7 | `private ClassRow row(Info i)` |  |

### the unit charges (lines 673-835)

| line | len | member | says |
|---:|---:|---|---|
| 676 | 4 | `private static double baseFee(Info i)` | The base of a home's common fee, a month: its weight's share of the building's budget, the roof's share of the repairs, the manager's staff as billed, and the water. |
| 682 | 1 | `private static double baseService(Info i)` | ...the manager's own work in it. |
| 685 | 3 | `private static double facilityDue(Parking.Pool p)` | What one structure's parking facility costs its owners a month over what its bays take in, as last struck: their due of it at the next settlement, per unit of weight. |
| 690 | 9 | `private double ownersWeight(HousingInventory inv, int recipe)` | The owners' weight on a recipe, in structures: the homes the others hold times each home's share of one structure, whoever the other is. |
| 704 | 10 | `public double commonShare(Game game, int recipe)` | The share of a COMMON recipe (more than one home to a structure) the non-Real-Estate titles hold, by fixed weights, Real Estate's unsold homes in the denominator: 0 for a freehold recipe, a recipe with no structure, o... |
| 722 | 21 | `public double heldElsewhere(Game game, BuildingsTemplate t)` | The share of a residential template's finished projects (their whole capital, structure and land) that Real Estate no longer owns: the non-Real-Estate titles' shares (titleShare()) over the structures, read live off t... |
| 745 | 6 | `private double[] dueOf(Map<Key, Info> infos, HousingInventory inv, int recipe)` | What the owners of a recipe owe the common account this month for the homes' common budget, s x the budget; and the manager's own service in it. |
| 757 | 7 | `public double[] commonDue(Game game, int recipe)` | REU1, read-only: a COMMON recipe's month's budget struck now, at the month's prices, by who carries it: {the owners' due (dueOf(), what settleCommon() bills them), what Real Estate's own unsold homes carry of the same... |
| 769 | 5 | `private double carried(Game game, int recipe)` | What the account still owes, and what the pool's does for the facility (Parking's callDue), less the cash of both: what the owners' next fees carry beside the month's own budget (REV-HO1 4: a deficit nobody is billed ... |
| 785 | 1 | `public Map<Key, Charge> unitCharges(Game game)` | The charges per home of each class for the next settlement. |
| 787 | 22 | `Map<Key, Charge> unitCharges(Game game, Map<Key, Info> infos)` |  |
| 811 | 4 | `private static double serviceShare(Info i)` | The manager's own work in a class's private cost, of it: a freehold home's staff, if its building has any; a common home's is all in the fee. |
| 817 | 6 | `public double serviceOf(Map<Integer, Double> costs)` | What of the private costs paid, by recipe, is the manager's own work, its taxable sale. |
| 825 | 1 | `void strikeCharges(Game game)` | Strikes the charges into the class rows: step h of the month. |
| 827 | 8 | `void strikeCharges(Game game, Map<Key, Info> infos)` |  |

### the common accounts (lines 836-928)

| line | len | member | says |
|---:|---:|---|---|
| 838 | 5 | `private Account account(int recipe, boolean create)` |  |
| 848 | 1 | `void refreshShare(Game game, int recipe)` | Sets a common recipe's account share and the parking facility's common share to what the titles now hold, up or down. |
| 855 | 3 | `void physicalChanged(Game game, int recipe)` | A recipe's structures have changed: completed, taken down or lost (HousingInventory.onPhysicalChange(), once they stand or are gone). |
| 860 | 1 | `void refreshShare(MonthContext m, int recipe)` | ...the same, from the month's titles (MonthContext), which the caller has read again after the last title moved. |
| 863 | 11 | `double commonShare(MonthContext m, int recipe)` | commonShare(game, recipe) from the month's titles: the same sum, over the context's classes. |
| 875 | 6 | `private void setShare(Game game, int recipe, double s)` |  |
| 890 | 38 | `public double settleCommon(Game game, Map<Integer, Double> fees)` | The common accounts' settlement, once a month at the household settlement: each account takes the fees its owners paid (fees, by recipe), owes Real Estate its due (s x the homes' common budget), what it still owed and... |

### the lender's value, the quote and the listing pace (lines 929-1070)

| line | len | member | says |
|---:|---:|---|---|
| 932 | 3 | `static double normalAsk(Info i)` | The rent a class asks when it is in balance: the landlords' yield on its capital, or what it must ask to carry itself and clear the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). |
| 944 | 4 | `private double capRate(double rateMove, Info i)` | The cap rate a class's lender value is struck at: the yield its NORMAL net income makes on the title's capital (never under MIN_CAP), plus PASS of the lender's rate move from neutral, and never under MIN_CAP in all. |
| 949 | 4 | `private double vL(Info i, double occupancy, double rateMove)` |  |
| 955 | 5 | `private double vL(MonthContext m, Info i)` | V_L of a class from the month's titles and rates. |
| 962 | 7 | `public double vL(Game game, Key key)` | What a landlord who must borrow at the lender's rate would pay for one home of the class: 12 x NOI / cap rate, 0 where the home earns nothing. |
| 971 | 4 | `public double capRate(Game game, Key key)` | The cap rate (MIN_CAP at the least) V_L is struck at. |
| 980 | 3 | `static double pressure(double wanted, double offered, double homes)` | How far the month's funded demand and its asks are apart, -1 to 1: their gap over the larger of them, but never over less than a month's turnover of the class (SELL_PACE of its homes), so a few estates waiting in a cl... |
| 989 | 4 | `static double leans(double quote, double vL, double x)` | What the quote leans toward: the pressure's EPS over itself, and the lender's value where the quote is under it and no pressure says otherwise. |
| 995 | 5 | `static double pace(double quote, double reserve)` | The share of its stock of a class Real Estate lists in a month: nothing at or under its reserve, the whole SELL_PACE at SELL_GAP over it. |
| 1013 | 5 | `private double reserve(MonthContext m, Info i)` | RESERVE (HO1-G, 2026-12-01): what Real Estate asks a home of a class to fetch before it sells one. |
| 1020 | 4 | `public double reserve(Game game, Key key)` | What Real Estate asks a home of the class to fetch before it sells one, this month (what list() lists against). |
| 1026 | 6 | `double spareCash(Game game, Map<Key, Info> infos)` | Real Estate's cash above SPARE_MONTHS of what its own homes cost to operate. |
| 1034 | 5 | `double spareCash(MonthContext m)` | ...the same, from the month's titles. |
| 1040 | 4 | `private static double spare(Game game, double outgoings)` |  |
| 1050 | 6 | `private double collateral(Game game, Map<Key, Info> infos)` | What Real Estate's housing debt is secured on (REV-HO1 5): the titles it holds at their share of their projects' whole capital, the facility's in it, and the projects it is building at all of theirs: Real Estate's bal... |
| 1058 | 5 | `private double collateral(MonthContext m)` | ...the same, from the month's titles. |
| 1065 | 5 | `private static double released(Game game, Info i, double homes, double collateral)` | What the sale of homes releases of Real Estate's mortgages, with this much capital behind its debt: the titles' share of it, no more than its mortgages owe. |

### the cohorts (lines 1071-1183)

| line | len | member | says |
|---:|---:|---|---|
| 1077 | 5 | `void intakeFlows(Game game, HouseholdBalance balance)` | Takes in the homes the month's estates and leavers left, and the spare ones of households that became one (HouseholdBalance's captures): step a. |
| 1088 | 1 | `void intakeDefaults(Game game, HouseholdBalance balance)` | ...and the month's defaults, after accrual: payOwnerBills billed the owner this month's interest, tax, fees and costs on the same opening position and what it could not pay is in its arrears already, so a new default'... |
| 1096 | 64 | `void takeIn(Game game, List<HomeFlow> in, Kind kind)` | Makes the flows' homes a cohort of the kind (coalesced by kind, source cell, class and insurance: a row is never made for a count) and moves their titles from the households to the estate or the outbound owner, vacated. |
| 1162 | 8 | `private static Cohort owing(HomeFlow f, Kind kind, double homes)` | A flow's claims as a row of their own, of so many homes: what one settlement pays in their order (never a row of the market's). |
| 1172 | 11 | `void accrue()` | Each cohort owes a month more: the interest on its balance, and the charges on its homes, all of it owed to be paid from the sale. |

### the exits and the markdown (RES5) (lines 1184-1281)

| line | len | member | says |
|---:|---:|---|---|
| 1193 | 24 | `public double exit(Game game, BuildingsTemplate t, long structures, Intent intent)` | RES5: Real Estate puts up `structures` structures' worth of a recipe's homes for sale, standing: its spare-capacity rule's or its distress rule's decision (Game.retire(), where a demolition was refused since HO1). |
| 1219 | 5 | `private void soldFromExit(Exit e, double q, double gross)` | An exit's homes sold: off its row, with what they fetched and their months on the market. |
| 1231 | 27 | `void markAsksDown()` | RES5, the month's last step: every row the month offered that is still unsold asks `markdown` less next month, never under the tick (an ask at it stays there: the home is held, never given away), and what that took of... |
| 1267 | 14 | `void rekey()` | Every row keyed again by its ask, as its ask has moved (the markdown, a first listing's strike, a redenomination): rows of a seller and class that now ask the same, to the bit, are one row (absorb()), and no others me... |

### the ask grid (RES5, the delta look on 80cfab01a) (lines 1282-1337)

| line | len | member | says |
|---:|---:|---|---|
| 1285 | 1 | `private double rise()` | The grid's ratio, one step: what a month's markdown takes off, undone. |
| 1295 | 1 | `double askAt(int n)` | RES5: the grid's n-th ask, the tick times rise() n times: every ask the game strikes is one of these (gridFloor()), the markdown moves an ask one point down, and a redenomination scales the tick, so the asks with it, ... |
| 1298 | 1 | `int stepOf(double ask)` | ...an ask's point on the grid: the nearest step (an ask on the grid is its own). |
| 1301 | 7 | `double gridFloor(double x)` | ...the dearest point of the grid at or under a price (to GRID_EPS, so an ask cut a step lands on its point), never under the tick. |
| 1316 | 5 | `private double entering(double at, java.util.function.DoublePredicate has)` | What homes coming in at a point of the grid `at` ask: the dearest point at or under it, at most JOIN_STEPS steps down, at which a row of their seller and class already asks (`has`), so they join that row; else `at`, a... |
| 1327 | 4 | `private double struck(Key key)` | What homes coming in ask: the class's quote, never under the tick, or 0 (not struck) while the class has no quote, for its first listing to strike. |
| 1333 | 4 | `private void merged(double cut, String markdown, String valueIn)` | What rows meeting changed of their asked value, booked (a rounding: they meet at one ask): a cut as the month's markdown, a gain as what came in. |

### the closing (lines 1338-1632)

| line | len | member | says |
|---:|---:|---|---|
| 1350 | 6 | `Closed close(Game game, Listing l, double q, String buyerCell, int tier)` | ONE closing, for every sale: homes of a listing, sold to a household cell at a down payment tier (buyerCell, tier) or, for a cohort's listing, bought by Real Estate (buyerCell null). |
| 1358 | 90 | `Closed close(MonthContext m, Listing l, double q, String buyerCell, int tier)` | ...the same with the month's class facts given (struck once); it reads the inventory itself, so the context's titles are read again by the caller. |
| 1450 | 4 | `private static HomeContracts.Contract contract(Game game, boolean insured, double rate, int amortization)` | The contract of the loans a month's closings make at the posted rate (HomeContracts): the month's, one to a kind. |
| 1456 | 10 | **type** `private static final class Posting` | What cohorts' sales pay out and book, summed over a closing's sales (or a month's), and posted once: post(). |
| 1468 | 9 | `private void sellLot(Game game, Listing l, double q, double gross, Posting p, CreditRules rules)` | A lot's sale of q homes for gross: each of its cohorts sells its share (its homes over the lot's) and is settled with it. |
| 1479 | 1 | **type** `private record Paid(double tax, double interest, double principal, double fees, double costs, double left)` | What some money paid of a row's claims, in their order: the property tax, the loan's interest, its principal, the common fees, the costs; and what is left of it. |
| 1482 | 13 | `private Paid pay(Cohort c, double f, double money, Posting p)` | Pays `money` on the share f of a row's claims in their order, booked for post(). |
| 1497 | 15 | `private void settle(Game game, Cohort c, double q, double gross, Posting p, CreditRules rules)` | A cohort's sale of q homes for gross: the claims on those homes' share of the row paid in priority from the proceeds, the shortfall on the loan, the net to its beneficiary (posted by post()). |
| 1519 | 25 | `private boolean soldShort(Game game, Cohort c, double f, double q, double gross, Posting p, CreditRules rules)` | A spare home (or, HO2, a traded one) that sells for less than is owed on it: its owners live on in the city and nobody has defaulted, so they pay what is short from their savings, theirs and no other household's of th... |
| 1546 | 13 | `private static void net(HouseholdBalance balance, Cohort c, double net, Posting p)` | What is left to a row's beneficiary once its claims are paid: the heirs', the defaulted cell's, the cell's whose spare home it was, or out of the city's. |
| 1561 | 35 | `private void post(Game game, Posting p)` | Pays what the sales settled owe and are owed, once each: the treasury its tax, the bank its loans, the accounts their fees, Real Estate its costs, the insured and uninsured losses, and the nets. |
| 1602 | 30 | `private void settleRemnants(MonthContext m)` | What the closings left too little of to sell (DUST or less in a row: no listing holds it, so no later sale could reach it): Real Estate takes the title at what the row asks and the row is settled whole, its claims and... |

### a home destroyed (REV-HO1 8) (lines 1633-1694)

| line | len | member | says |
|---:|---:|---|---|
| 1648 | 46 | `double destroyed(Game game, BuildingsTemplate t, long structures, long exposed, double land)` | HOMES DESTROYED, WHOEVER OWNED THEM: the owners' side of `structures` of a template about to be lost out of the `exposed` ones standing that no demolition is ordered for (Game.homesDestroyed() is the whole of it). |

### the month (lines 1695-1696)

### the household buyers (lines 1697-2160)

| line | len | member | says |
|---:|---:|---|---|
| 1700 | 1 | **type** `record Group(Key tenancy, double seekers)` | A tenancy group of a searching cell: the class its households rent in (null: they have no home of their own) and how many of them look to buy this month. |
| 1710 | 9 | **type** `record Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> grou...` | A renting cell's search as the books read it: its demand row (the renters' own), its mean household, its cars per household and its groups; since HO2 the bedrooms of the doors it weighs (a trader's: more than its own ... |
| 1712 | 3 | `Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> groups)` _(in HomeMarket.Search)_ |  |
| 1717 | 1 | `boolean traders()` _(in HomeMarket.Search)_ | Whether the seekers are a stage's traders (trades()). |
| 1721 | 1 | **type** `private record Shopping(HousingChoice.Demand demand, HomeLoan.Buyer buyer, List<HousingChoice.Lease> leases)` | A cell's mean household as the buyers' search reads it (searches(), trades()): its demand row at its housing budget, its Buyer, and its leases. |
| 1724 | 6 | `static HousingChoice.Demand demandOf(Household c, double count, double budget)` | The demand row of a cell's households as Game.clearTypedHousing builds it for the renters' clearing: the same size, children, stage and tier. |
| 1746 | 33 | `List<Search> searches(Game game)` | The cells that look to buy this month, read from the books. |
| 1781 | 11 | `private static Shopping shopping(Household c, HouseholdAccounts accounts, HousingMarket market, Map<String, List<HousingChoice....` | ...one cell's: what its mean household earns, takes home, must spend before housing, owes on other debt and has saved, and its demand row at what is left. |
| 1797 | 9 | `private static Map<String, List<HousingChoice.Lease>> leasesByCell(List<HousingChoice.Lease> leases)` | The leases by the cell they are of, in the book's order: a lease of cell "a#b" (an owner row of "a") is of "a#b" and of "a", as the test `cell equals the lease's or the lease's starts with the cell and '#'` reads it, ... |
| 1808 | 6 | `private static HousingChoice.Offer doorOf(Info i, double count)` | A class's door as a buyer weighs it: the dwelling's own figures, at the class's rental ask (the renters' own offer for it), `count` of them. |
| 1816 | 6 | `private Charge chargeOf(Key key, Map<Key, Charge> live)` | What a home of a class costs its owner a month: the struck charges, or the live ones before any were struck. |
| 1828 | 13 | **type** `private static final class Offering` | What the kernel sees of the month's listings: listings of one class at one price and one occupancy are ONE offering (their carry is the class's one), its supply their sum, so a month of many cohorts' listings is as fe... |
| 1839 | 1 | `Offering(Key key, double price, boolean occupied)` _(in HomeMarket.Offering)_ |  |
| 1842 | 1 | **type** `private record OfferingKey(Key key, double price, boolean occupied)` |  |
| 1845 | 8 | **type** `private static final class Door` | A class as the month's buyers weigh it, whatever its price: its door, what it costs its owner and its dwelling (struck once for every cell). |
| 1851 | 1 | `Door(Info i, Charge charge, int at)` _(in HomeMarket.Door)_ |  |
| 1865 | 154 | **type** `private final class Shopper` | A cell at the month's offerings: the homes it weighs and what its households can afford of them, as requests of the kernel's. |
| 1878 | 16 | `Shopper(Search s, Offering[] offs, int classes, Parking parking)` _(in HomeMarket.Shopper)_ |  |
| 1895 | 7 | `private boolean suits(Door d)` _(in HomeMarket.Shopper)_ |  |
| 1904 | 12 | `private boolean affords(int oi)` _(in HomeMarket.Shopper)_ | Whether any household of the cell can afford the offering at any tier; what it needs and its score are kept if so. |
| 1922 | 39 | `private List<Integer> weighed(java.util.Collection<Integer> owns)` _(in HomeMarket.Shopper)_ | The homes the cell weighs, best first: of the suitable offerings it could ever afford, the best scored MAX_CONSIDERED of those for sale and always the cheapest, the best few shadows, and each tenancy's own home if few... |
| 1963 | 55 | `void ask(int cell, Map<Key, List<Integer>> ownable, List<HomeLoan.Request> requests, List<Want> wants)` _(in HomeMarket.Shopper)_ | The cell's requests: per set of homes some of its households can afford, how many of its seekers those are, with the down payment tiers they would buy each of them at. |
| 2021 | 1 | **type** `private record Want(int cell, double[][] down)` | Whose a request is, and of what each of its choices sells to it the share bought at each down payment tier. |
| 2040 | 3 | `List<Purchase> search(Game game, List<Listing> listings, List<Search> searches)` | The households' asks for the month's listings, from the searches given: listings of one class, price and occupancy are one offer (Offering). |
| 2045 | 90 | `List<Purchase> search(MonthContext m, List<Listing> listings, List<Search> searches)` | ...the same with the month's class facts given (struck once). |
| 2149 | 3 | `List<Purchase> householdBuyers(Game game, List<Listing> listings)` | Step d's households: what the renting cells ask to buy of the month's listings (an index into them, the cell, the down payment tier, how many homes), as search() of searches() works it out. |
| 2154 | 6 | `List<Purchase> householdBuyers(MonthContext m, List<Listing> listings)` | ...the same with the month's class facts given (struck once), the month's traders with them (HO2: trades()). |

### owners through life (HO2) (lines 2161-2839)

| line | len | member | says |
|---:|---:|---|---|
| 2164 | 1 | **type** `private record StageTrade(String cell, HomeKey key, boolean up, double homes)` | One trade of the month: so many of a cell's households that would leave a class of home for a door of the size their stage chose, and which way. |
| 2180 | 12 | `Info chosen(Map<Key, Info> infos, HousingChoice.Demand d)` | The door a demand row would choose of the classes the market prices (a quote struck): the best scored of those that suit it, by HousingChoice.score(), the renters' and the buyers' own choice; the first of equals in th... |
| 2194 | 4 | `Info chosen(Game game, Map<Key, Info> infos, Household c)` | ...and a cell's, at its housing budget as its search reads it (the harnesses' premise: which door its stage would trade for). |
| 2219 | 50 | `void trades(MonthContext m)` | HO2, OWNERS THROUGH LIFE: the homes the month's stage movers brought into a cell that buys (the young turning 35, the established retiring, the seniors turning elders: HouseholdBalance.takeStageMoves()) are weighed by... |
| 2276 | 13 | `private Map<Integer, Double> tradersLeaving(HouseholdBalance balance, List<Purchase> asks, double[] done, List<Integer> ks, dou...` | The homes of one group's traders who bought a door (REV-HO2 2, its delta): per trade, what its asks in the group closed (ks, done), no more than the trade has left unsold or its cell still holds of the class it leaves. |
| 2297 | 12 | `private List<Sold> tradersSell(HouseholdBalance balance, Map<Integer, Double> leaving, double[] unsold)` | A booked group's traders' old homes out of their cells' positions for the market (REV-HO2 2): each trade's leaving homes (tradersLeaving()) taken out of the class it leaves; the closing puts them in a TRADE cohort onc... |
| 2311 | 1 | **type** `private record Sold(int trade, HomeFlow flow)` | One trade's old homes out of its cell for a group's purchases: which trade, and the flow its position gave. |
| 2321 | 1 | `private CreditRules monthRules(Game game)` | The rules a sale outside a MonthContext reads (the intake's, a destruction's): the month's copy, or the bank's own before the first month. |
| 2328 | 18 | `public void month(Game game)` | One month of the market, steps a to h of the notes' "The month" 2 in order. |
| 2348 | 1 | `List<Listing> list(Game game, Map<Key, Info> infos)` | Step c: lists Real Estate's homes above its reserve at the pace and every cohort's at its asking price. |
| 2351 | 3 | `private static void setListed(HousingInventory inv, Key key, Owner owner, double vacant, double occupied)` | Sets what an owner lists of a class in the inventory, when it is not what the inventory already lists. |
| 2360 | 78 | `List<Listing> list(MonthContext m)` | ...from the month's facts. |
| 2440 | 5 | `private Map<Key, List<Exit>> exitsByClass()` | RES5: Real Estate's exits grouped by class, in their order. |
| 2450 | 9 | `private double fitExits(List<Exit> ex, double owned)` | RES5: a class's exits cut to the titles Real Estate still holds of it (a fire or a buy-out takes titles, never an exit's record of them): each row in the same share, the cut recorded as gone. |
| 2465 | 11 | `void closePurchases(Game game, List<Listing> listings, Map<Key, Info> infos, List<Purchase> asks)` | Steps d and e, closing one ask at a time through close(), the primitive: what the households ask, rationed pro rata first to what each listing has, then to what the bank can lend (the insured and the uninsured togethe... |
| 2478 | 4 | `void closeMonth(MonthContext m, List<Listing> listings, List<Purchase> asks)` | Steps d and e as the month runs them: the same rationing, the closings applied in aggregate (closeBatch). |
| 2488 | 52 | `double[] ration(MonthContext m, List<Listing> listings, List<Purchase> asks)` | What each ask may close: the asks pro rata to what its listing has left, then the loans to the bank's room, one pool for both kinds, then Real Estate's sales to what it can fund of the debt they release (the spare cas... |
| 2541 | 4 | `private static double loanOf(Listing l, int tier, double q, int amortization)` |  |
| 2547 | 1 | **type** `private record Terms(double gross, double down, boolean insured, double loan, double premium, double tax, d...` | What a household closing moves: the price, the down payment's share, the financed loan and its premium, the closing tax and the cash the buyers put down. |
| 2549 | 5 | `private static Terms terms(double price, int tier, double q, int amortization)` |  |
| 2556 | 7 | **type** `private static final class CellLeft` | What a buying cell can still pay and how many of its households can still own a home, while a month's closings are decided. |
| 2561 | 1 | `CellLeft(Household c, int classes)` _(in HomeMarket.CellLeft)_ |  |
| 2565 | 8 | **type** `private static final class Bought` | The homes of a class a cell buys in a month on loans of one kind: one position of its books. |
| 2571 | 1 | `Bought(int at, String cell, Key key, boolean insured)` _(in HomeMarket.Bought)_ |  |
| 2575 | 25 | **type** `private static final class ReBooks` | Real Estate's books while a month's sales to households are decided: what close() would read of them before each closing, kept as each sale would leave them. |
| 2577 | 9 | `ReBooks(MonthContext m, double collateral)` _(in HomeMarket.ReBooks)_ |  |
| 2586 | 1 | `double spare()` _(in HomeMarket.ReBooks)_ |  |
| 2588 | 3 | `double released(Info i, double homes)` _(in HomeMarket.ReBooks)_ | What a sale of homes of a class releases of the mortgages (as released() reads it). |
| 2592 | 7 | `void sold(Info i, double q, double gross, double released)` _(in HomeMarket.ReBooks)_ | The books after a sale of q homes of a class for gross that released `released`: the price in, the mortgages prepaid out, the titles' capital and the carry gone. |
| 2601 | 1 | **type** `private record TitleKey(Key key, Owner from, boolean occupied)` |  |
| 2614 | 185 | `double[] closeBatch(MonthContext m, List<Listing> listings, List<Purchase> asks, double[] q)` | The month's household closings in AGGREGATE, which agree with closing the asks one by one through close() to the cent. |
| 2801 | 1 | `void realEstateBuys(Game game, List<Listing> listings, Map<Key, Info> infos)` | Step f: Real Estate buys, cheapest first, the cohorts' lots priced under V_L, with the cash it can spare, and none of its own. |
| 2803 | 16 | `void realEstateBuys(MonthContext m, List<Listing> listings)` |  |
| 2821 | 1 | `void strikeTrades(Game game, Map<Key, Info> infos)` | Step g: each class's trade (the price, count and value of the month's closings, or a stale month with its last price kept), then its quote leans toward demand, a lag at a time. |
| 2823 | 16 | `void strikeTrades(MonthContext m)` |  |

### the save (lines 2840-2962)

| line | len | member | says |
|---:|---:|---|---|
| 2842 | 11 | `public Snapshot snapshot()` |  |
| 2855 | 3 | `private static void finite(double v, String what)` | ...a figure of the save: a number, and not less than nothing past what a subtraction of two equal sums leaves (DUST), which is no reason to lose a city. |
| 2860 | 1 | `public void restore(Snapshot s)` | Validates the whole snapshot before replacing anything: a figure not finite or negative, a repeated key, a share past 1 or a row of nothing is refused. |
| 2869 | 62 | `public void restore(Snapshot s, double unit)` | ...a save's, in a city whose money is `unit` founding dollars to one of its own (Denomination.getUnit(), restored first): a save from before RES5 holds no tick, and its tick is the founding's cent in that money, ASK_T... |
| 2933 | 3 | `public void reset()` | A new city has sold no home. |
| 2938 | 24 | `public void redenominate(double scale)` | The quotes, charges, cohorts' money, accounts and the month's flows are money; the counts are not. |

