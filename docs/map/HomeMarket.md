# HomeMarket.java - 2,200 lines · 156 methods · 27 constants · model

`ham/citybuildersim/HomeMarket.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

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

**Uses:** [HomeLoan](HomeLoan.md) (48), [Game](Game.md) (43), [HousingInventory](HousingInventory.md) (25), [Parking](Parking.md) (18), [HousingChoice](HousingChoice.md) (16), [HousingForms](HousingForms.md) (11), [EconomyManager](EconomyManager.md) (10), [RealEstate](RealEstate.md) (10), [HousingRecipe](HousingRecipe.md) (10), [HouseholdBalance](HouseholdBalance.md) (9), [Bank](Bank.md) (8), [Household](Household.md) (7), [BuildingsTemplate](BuildingsTemplate.md) (6), [TreasuryJournal](TreasuryJournal.md) (5), [HousingMarket](HousingMarket.md) (4), [BusinessDebtManager](BusinessDebtManager.md) (4), [BuildingManager](BuildingManager.md) (2), [HomeContracts](HomeContracts.md) (2), [WorkingHousehold](WorkingHousehold.md) (2), [AdultStage](AdultStage.md) (2), [HouseholdAccounts](HouseholdAccounts.md) (1), [RetiredHousehold](RetiredHousehold.md) (1), [CellSpread](CellSpread.md) (1)

**Used by (7):** [DataSave](DataSave.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdBalance](HouseholdBalance.md), [MoneyAudit](MoneyAudit.md), [ParkingCheck](ParkingCheck.md), [RealEstate](RealEstate.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 37 | the dials |
| 89 | the names |
| 329 | the state |
| 344 | the reads |
| 394 | the class facts |
| 470 | the unit charges |
| 616 | the common accounts |
| 709 | the lender's value, the quote and the listing pace |
| 827 | the cohorts |
| 932 | the closing |
| 1221 | a home destroyed (REV-HO1 8) |
| 1283 | the month |
| 1285 | the household buyers |
| 2122 | the save |

## Enum constants

| line | constant | says |
|---:|---|---|
| 92 | `HomeMarket.Kind.ESTATE` |  |
| 92 | `HomeMarket.Kind.OUTBOUND` |  |
| 92 | `HomeMarket.Kind.DEFAULT` |  |
| 92 | `HomeMarket.Kind.SPARE` |  |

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
| 54 | `HomeMarket.COHORT_CUT` | `.01` | What a cohort's asking price falls by each month of the age its ask is struck at (askAge), of the quote (estimated). |
| 56 | `HomeMarket.COHORT_FLOOR` | `.8` | The least a cohort asks, of the quote, however long it has waited (estimated). |
| 58 | `HomeMarket.COHORT_AGE_STEP` | `3` | The months in a step of the age a cohort's ask is struck at, so a class lists a few lots (ages 0, 3, 6, up to 21 and over) and not a price for every month a cohort has waited (estimated). |
| 60 | `HomeMarket.COHORT_AGE_CAP` | `21` | The age, in months, at which a cohort's ask stops falling: the last step, where COHORT_FLOOR binds (estimated). |
| 62 | `HomeMarket.SPARE_MONTHS` | `3` | The months of its operating outgoings Real Estate keeps before it spends its cash on a cohort's homes (estimated). |
| 64 | `HomeMarket.DEFAULT_RATE` | `1.0 / 9` | The share of the homes in arrears that default in a month: a ninth, three months to the lender's sale (estimated). |
| 66 | `HomeMarket.CURE` | `.08` | The share of each amount an owner owes on a home (the loan's arrears, fees, tax and upkeep) that the next month's bill adds to be paid down: 8% a month (estimated). |
| 68 | `HomeMarket.ARREARS_MONTHS` | `3` | The months the homes behind take to reach the share of the homes whose bill went unpaid: arrears are three consecutive months unpaid (the lender's definition, estimated). |
| 70 | `HomeMarket.MAX_CONSIDERED` | `12` | The most offers a group of buyers weighs in a month: a household looks at about a dozen homes (estimated). |
| 72 | `HomeMarket.MAX_LOTS` | `4` | The most lots of one class at different prices (a class's estates and leavers, waiting longer and cheaper) that list holds (estimated). |
| 74 | `HomeMarket.MAX_SHADOWS` | `3` | The most classes Real Estate does not list that a list holds besides the homes for sale, so demand for them is read (estimated). |
| 76 | `HomeMarket.WANT_YOUNG` | `.36` | The share of a young working cell's households (18 to 34) that want to own their home, the brief's figure (estimated). |
| 78 | `HomeMarket.WANT_ESTABLISHED` | `.68` | The share of an established working cell's households (35 to 69) that want to own their home (estimated). |
| 80 | `HomeMarket.WANT_RETIRED` | `.80` | The share of a retired cell's households that want to own their home (estimated). |
| 82 | `HomeMarket.BUY_PACE` | `1.0 / 3` | The share of the gap between the homes a cell wants to own and the ones it owns that its households try to buy in a year: a third (estimated). |
| 85 | `HomeMarket.DUST` | `1e-9` | The slack, relative to the figure, that a sum of products may differ from the stock before a closing calls it more than there is. |
| 87 | `HomeMarket.ROUNDING` | `1e-12` | A sale of all of a row's homes but this share of them is a sale of them all: what is left is the arithmetic's. |
| 95 | `HomeMarket.CLOSING_TAX_PAID` | `"closing tax", PREMIUMS = "premiums", LOANS_ADVANCED = "loans advanced", DOWN...` | The month's flows by name: money lines unless the name starts with "homes" (a count). |
| 105 | `HomeMarket.SELLERS` | `{ "Real Estate", "estate", "outbound", "default", "spare" }` |  |
| 326 | `HomeMarket.Closed.NONE` | `new Closed(0, 0, 0, 0, 0, 0, 0, 0)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 109 | `public int recipe` |  |
| 110 | `public String dwelling` |  |
| 112 | `public double quote, lastTrade, tradeQuantity, tradeValue` | The ordinary price per home, last trade's price and the month's trade (a count and a value), and the months since a trade. |
| 113 | `public int stale` |  |
| 115 | `public double listedVacant, listedOccupied` | What Real Estate listed this month, vacant and with a tenant. |
| 117 | `public double tax, fee, ownerCost, heat` | The charges per home struck at the month's end for the next settlement. |
| 119 | `public double service` | The share of the owner's cost that is the manager's own people's work, its taxable sale; the rest is bills it pays on the owner's account (REV-HO1 6). |
| 120 | `transient double monthHomes, monthValue, wanted, offered` |  |
| 135 | `public Kind kind` |  |
| 136 | `public String cell` |  |
| 137 | `public int recipe` |  |
| 138 | `public String dwelling` |  |
| 139 | `public boolean insured` |  |
| 140 | `public double homes, basis, balance, rateWeight, owedLoan, owedFee, owedTax, owedCost` |  |
| 141 | `public int age` |  |
| 143 | `private transient Key key` |  |
| 145 | `private transient Posting settled` | The posting it was last settled in. |
| 173 | `public int recipe` |  |
| 174 | `public double share, cash, callDue, callService, due, received, paid, facility, drawn` |  |
| 189 | `public List<ClassRow> classes` |  |
| 190 | `public List<Cohort> cohorts` |  |
| 191 | `public List<Account> accounts` |  |
| 192 | `public Map<String, Double> flows` |  |
| 193 | `public boolean struck` |  |
| 198 | `Key key` |  |
| 199 | `BuildingsTemplate t` |  |
| 200 | `HousingInventory.Stock stock` |  |
| 201 | `EconomyManager.CarryParts p` |  |
| 203 | `double phi, w, capital, ask, full, optional` | phi: the optional parking facility's share of a standing project's capital; w the home's fixed weight of one structure; capital what its rent is struck on (no separately let parking); full one project's whole capital,... |
| 205 | `double share` | The title's share of the whole project: the home's own capital and its weight's of a common facility, the shares of a project's titles adding to 1 (REV-HO1 5). |
| 207 | `double facility, facilityNormal` | A project's facility, a month: what it makes over its carry as last struck, and what it makes at the normal ask, fully let (both per structure). |
| 209 | `double service` | The manager's own people's work on one project, as billed to owners (EconomyManager.managementBill()). |
| 210 | `boolean common` |  |
| 228 | `Cohort cohort` |  |
| 229 | `final List<Cohort> cohorts` |  |
| 230 | `final Kind kind` |  |
| 231 | `final Key key` |  |
| 232 | `final boolean occupied` |  |
| 233 | `double left` |  |
| 234 | `final double price` |  |
| 261 | `double homes` |  |
| 262 | `final double[] owned` |  |
| 281 | `final Game game` |  |
| 282 | `final Map<Key, Info> infos` |  |
| 283 | `final Map<Key, Held> held` |  |
| 284 | `private final double[] rates` |  |
| 285 | `private Bank.HomeRoom room` |  |
| 286 | `private double move` |  |
| 331 | `private final Map<Key, ClassRow> classes` |  |
| 332 | `private final Map<CohortKey, Cohort> cohorts` |  |
| 333 | `private final Map<Integer, Account> accounts` |  |
| 334 | `private Map<String, Double> flows` |  |
| 335 | `private boolean struck` |  |
| 337 | `private boolean householdBuying` | Whether the households buy: off, the market still strikes its charges and runs its cohorts but no household closes (a fixture about something else, as ParkingCheck's; not saved). |
| 339 | `static boolean startsBuying` | Whether a market made now starts with the households buying: a harness whose village must see no owner in its first months sets it false while the village is built and restores it (the game never does; not saved). |
| 1049 | `boolean physical` | Whether what is being settled is a home destroyed (destroyed()): its loan's shortfall is no default insurer's to pay. |
| 1050 | `double tax, interest, principal, costs, service, lossInsured, lossUninsured, lossOther, gain, outbound, fro...` |  |
| 1051 | `final Map<Integer, Double> fees` |  |
| 1052 | `final Map<String, Double> heirs` |  |
| 1054 | `final Map<TitleKey, Double> rest` | What the sales of whole rows left of their titles, less than a rounding of each, by whose they are: Real Estate's, as what a remnant leaves is (settleRemnants()). |
| 1055 | `int calls, cohorts` |  |
| 1390 | `final Key key` |  |
| 1391 | `final double price` |  |
| 1392 | `final boolean occupied` |  |
| 1393 | `boolean ownable` |  |
| 1394 | `double supply` |  |
| 1395 | `final List<Integer> listings` |  |
| 1396 | `Door door` |  |
| 1397 | `HomeLoan.Terms terms` |  |
| 1405 | `final Key key` |  |
| 1406 | `final HousingChoice.Offer offer` |  |
| 1407 | `final Charge charge` |  |
| 1408 | `final HousingRecipe.Dwelling dwelling` |  |
| 1409 | `final int at` |  |
| 1414 | `int mostRequests, mostSets, mostOffers, mostSuitable` | The largest figures a search has met, for the harnesses to print (not saved, not part of the model): the requests of one search, and of one cell the sets of homes its households can afford, the offers kept and the off... |
| 1417 | `int lastSettlements, lastCohortsSettled, lastTitleMoves, lastPositions, lastClosed` | What the last aggregate closing did, for the harnesses to count (not saved, not part of the model): the cohort settlements it made, the cohorts they were of, the title moves, the positions added and the asks it closed. |
| 1425 | `private final Search s` |  |
| 1426 | `private final Offering[] offs` |  |
| 1427 | `private final int classes` |  |
| 1428 | `private final Parking parking` |  |
| 1429 | `private final HomeLoan.Reach reach` |  |
| 1430 | `private final double[] score` |  |
| 1431 | `private final HomeLoan.Needs[] needs` |  |
| 1432 | `private final boolean[] weighed, suits` |  |
| 1433 | `private final double[] scoreOf` |  |
| 1434 | `private final HomeLoan.Carry[] carryOf` |  |
| 1435 | `private final java.util.Comparator<Integer> better` |  |
| 1863 | `final double households` |  |
| 1864 | `double cash, owners` |  |
| 1866 | `final Bought[] groups` | What it buys, by class and by whether the loans are insured. |
| 1872 | `final int at` |  |
| 1873 | `final String cell` |  |
| 1874 | `final Key key` |  |
| 1875 | `final boolean insured` |  |
| 1876 | `double homes, gross, loan, cash` |  |
| 1882 | `double cash, outgoings, principal, mortgage, collateral` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 35 | 2166 | **type** `public final class HomeMarket` | The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a defaulter) list each month, at what price, to whom it closes, and who is paid what when it does. |

### the dials (lines 37-88)

### the names (lines 89-328)

| line | len | member | says |
|---:|---:|---|---|
| 92 | 1 | **type** `public enum Kind` | Who is selling: the four cohorts that must sell (a home is Real Estate's to list by its own pace, so it is no cohort). |
| 108 | 24 | **type** `public static final class ClassRow` | One class's saved figures and the charges struck for it: public fields so Gson saves them as they stand. |
| 121 | 1 | `public ClassRow()` _(in HomeMarket.ClassRow)_ |  |
| 122 | 1 | `Key key()` _(in HomeMarket.ClassRow)_ |  |
| 123 | 8 | `ClassRow copy()` _(in HomeMarket.ClassRow)_ |  |
| 134 | 30 | **type** `public static final class Cohort` | Homes that must be sold, summed by kind, source cell, class and whether the loan is insured: the position's fields as totals, and the months waited. |
| 142 | 1 | `public Cohort()` _(in HomeMarket.Cohort)_ |  |
| 146 | 1 | `Key key()` _(in HomeMarket.Cohort)_ |  |
| 147 | 1 | `Owner owner()` _(in HomeMarket.Cohort)_ |  |
| 148 | 7 | `Cohort copy()` _(in HomeMarket.Cohort)_ |  |
| 156 | 4 | `void scale(double f)` _(in HomeMarket.Cohort)_ | Every total times f: the share of the row that a sale takes is f, what stays is 1 - f. |
| 160 | 3 | `void money(double s)` _(in HomeMarket.Cohort)_ |  |
| 165 | 1 | **type** `private record CohortKey(Kind kind, String cell, int recipe, String dwelling, boolean insured)` |  |
| 172 | 11 | **type** `public static final class Account` | One common recipe's account: the share of the recipe's weight the non-Real-Estate titles hold, the cash it holds, what it still owes Real Estate (callDue, the manager's own service in it callService), and the month's ... |
| 175 | 1 | `public Account()` _(in HomeMarket.Account)_ |  |
| 176 | 6 | `Account copy()` _(in HomeMarket.Account)_ |  |
| 185 | 1 | **type** `public record Charge(double tax, double fee, double ownerCost, double heat)` | What a home of a class costs its owner a month: the tax, the common fee, the private costs and the heat counted in GDS. |
| 188 | 7 | **type** `public static final class Snapshot` | The saved state: every figure the model keeps, nothing per home, building, mortgage or person. |
| 197 | 24 | **type** `static final class Info` | A class's facts for the month, struck from the economy and the inventory: nothing here is saved. |
| 211 | 1 | `double opCarry()` _(in HomeMarket.Info)_ |  |
| 213 | 1 | `double book()` _(in HomeMarket.Info)_ | What a title carries of the project's capital in Real Estate's books (EconomyManager.homesHeldElsewhere()), and what leaves them with it: the facility's part of a common title too. |
| 215 | 1 | `double title()` _(in HomeMarket.Info)_ | What a title is worth at cost: the home as its rent is struck on it, and its weight of the facility whose receipts are its owners'. |
| 217 | 1 | `double facilityNet()` _(in HomeMarket.Info)_ | What a title's owner nets of the facility a month: its weight of one structure's. |
| 218 | 1 | `double facilityNormalNet()` _(in HomeMarket.Info)_ |  |
| 219 | 1 | `double capacityPerHome()` _(in HomeMarket.Info)_ |  |
| 227 | 23 | **type** `static final class Listing` | Homes for sale this month, ONE LOT: the homes of a class a seller kind lists at one price (Real Estate's vacant, Real Estate's with a tenant, or the estates', the leavers' or the defaulters' cohorts of one asking age)... |
| 235 | 3 | `Listing(Cohort cohort, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 238 | 4 | `private Listing(Kind kind, List<Cohort> cohorts, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 243 | 1 | `static Listing lot(Kind kind, Key key, double price)` _(in HomeMarket.Listing)_ | A lot of a seller kind's cohorts (filled by list()). |
| 245 | 1 | `void add(Cohort c)` _(in HomeMarket.Listing)_ | Puts a cohort in the lot: its homes are for sale in it. |
| 246 | 1 | `Owner from()` _(in HomeMarket.Listing)_ |  |
| 248 | 1 | `double homes()` _(in HomeMarket.Listing)_ | What the lot's cohorts hold in all: what they can sell (0 for Real Estate's). |
| 252 | 1 | `static int askAge(int age)` | What a cohort's ask is struck at of the quote: its age rounded down to a step of COHORT_AGE_STEP months, none over COHORT_AGE_CAP. |
| 255 | 1 | `static double askShare(int age)` | What a cohort of an age asks, of the quote. |
| 257 | 1 | **type** `private record LotKey(Key key, Kind kind, int step)` |  |
| 260 | 13 | **type** `static final class Held` | One class's titles as the closings read them: the inventory's owned and occupied by owner, Real Estate's owned being what the others leave of the homes. |
| 263 | 6 | `double owned(Owner o)` _(in HomeMarket.Held)_ |  |
| 269 | 1 | `double occupied(Owner o)` _(in HomeMarket.Held)_ |  |
| 270 | 1 | `double vacant(Owner o)` _(in HomeMarket.Held)_ |  |
| 271 | 1 | `Held copy()` _(in HomeMarket.Held)_ |  |
| 280 | 40 | **type** `static final class MonthContext` | The month's facts, struck ONCE in month() and passed down: the class infos, the inventory's titles by class and owner (Held) and what the bank's rates and rooms were. |
| 287 | 4 | `MonthContext(Game game, Map<Key, Info> infos)` _(in HomeMarket.MonthContext)_ |  |
| 292 | 10 | `void resync()` _(in HomeMarket.MonthContext)_ | Reads every class's titles from the inventory again, in one pass over its holdings. |
| 303 | 5 | `double rate(boolean insured)` _(in HomeMarket.MonthContext)_ | The rate a closing is struck at, insured or not. |
| 309 | 4 | `double rateMove()` _(in HomeMarket.MonthContext)_ | The move in the insured rate from its neutral value. |
| 314 | 4 | `Bank.HomeRoom room()` _(in HomeMarket.MonthContext)_ | What the bank can lend on the month's home mortgages, the two kinds together: read once; who closes keeps the running sums it is asked with. |
| 318 | 1 | `Held held(Key key)` _(in HomeMarket.MonthContext)_ |  |
| 322 | 1 | **type** `record Purchase(int listing, String cell, int tier, double quantity)` | What the household buyers ask for: so many homes of a listing (an index into the month's listings) for a cell at a down payment tier. |
| 325 | 3 | **type** `public record Closed(double homes, double value, double loan, double premium, double tax, double down, doub...` | What one closing moved; homes 0 is a refusal that changed nothing. |

### the state (lines 329-343)

| line | len | member | says |
|---:|---:|---|---|
| 342 | 1 | `void setHouseholdBuying(boolean on)` | Sets whether the households buy homes (default true). |

### the reads (lines 344-393)

| line | len | member | says |
|---:|---:|---|---|
| 346 | 1 | `public ClassRow classRow(Key key)` |  |
| 347 | 1 | `public double quote(Key key)` |  |
| 349 | 5 | `public double cohortLoans(boolean insured)` | What is still owed on the homes the seller cohorts hold, insured or not: the bank's, until each is sold (Game.refreshBank() reads it beside the households' own). |
| 355 | 1 | `public List<Cohort> cohorts()` |  |
| 356 | 1 | `public Account account(int recipe)` |  |
| 357 | 1 | `public List<Account> accounts()` |  |
| 359 | 1 | `public double accountCash()` | What the common accounts hold: money on deposit that is nobody's till, for the audit's pools. |
| 360 | 1 | `public Charge charge(Key key)` |  |
| 362 | 1 | `public double flow(String name)` | The month's flow by name (the constants above, "homes <seller>" and "value <seller>"): 0 for a line nothing crossed. |
| 363 | 1 | `public Map<String, Double> flows()` |  |
| 365 | 1 | `public double closedHomes(int seller)` | Homes closed this month by a seller (0 Real Estate, 1 estate, 2 outbound, 3 default), and their value. |
| 366 | 1 | `public double closedValue(int seller)` |  |
| 368 | 1 | `public double homesSoldCash()` | What households paid Real Estate for the homes it sold them this month: its till's cash in, the books' "Homes sold". |
| 370 | 1 | `public double homesBoughtCash()` | What Real Estate paid the sellers who must (estates, leavers, defaulters) for the homes it bought from them this month: its till's cash out, the books' "Homes bought". |
| 372 | 1 | `public double paidToTreasury()` | What crossed to the treasury this month: the closing tax, the premiums and a forced sale's tax. |
| 374 | 1 | `public double insuranceClaimed()` | What the treasury paid the bank for insured losses. |
| 376 | 1 | `public double leftTheCity()` | What left the city with an outbound or abroad-defaulted seller. |
| 382 | 5 | `public void creditInterest(double interest)` | What the bank paid the common accounts on their deposits this month (HO1, as Parking.creditInterest() does the parking pools'): shared pro rata to their cash, into their cash. |
| 388 | 3 | `private void add(String name, double amount)` |  |
| 392 | 1 | `private static int sellerOf(Cohort c)` |  |

### the class facts (lines 394-469)

| line | len | member | says |
|---:|---:|---|---|
| 397 | 3 | `public double rate(Game game, boolean insured)` | The rate a closing is struck at: the bank's rate for a home mortgage at the policy rate, insured or not. |
| 402 | 5 | `private double rateMove(Game game)` | The move in the insured rate from its neutral value: what the cap rate passes (PASS) into a home's lender value. |
| 408 | 33 | `Map<Key, Info> infos(Game game)` |  |
| 443 | 1 | `private static boolean common(HousingRecipe r)` | Whether a recipe's homes are held in common: more than one to a structure. |
| 446 | 5 | `private static Parking.Capital project(EconomyManager em, BuildingsTemplate t)` | One project of a form at today's market value, its homes' capital and its optional facility's (Parking.capital()); a template with no form is all homes. |
| 456 | 5 | `private static double titleShare(HousingForms.Form f, HousingRecipe r, HousingRecipe.Dwelling d, Parking.Capital c)` | A title's share of one project's whole capital (REV-HO1 5): the home's own capital and, where the project is held in common, its weight of the facility. |
| 462 | 7 | `private ClassRow row(Info i)` |  |

### the unit charges (lines 470-615)

| line | len | member | says |
|---:|---:|---|---|
| 473 | 3 | `private static double baseFee(Info i)` | The base of a home's common fee, a month: its weight's share of the building's budget, the roof's share of the repairs, the manager's staff as billed, and the power and water. |
| 478 | 1 | `private static double baseService(Info i)` | ...the manager's own work in it. |
| 481 | 3 | `private static double facilityDue(Parking.Pool p)` | What one structure's parking facility costs its owners a month over what its bays take in, as last struck: their due of it at the next settlement, per unit of weight. |
| 486 | 9 | `private double ownersWeight(HousingInventory inv, int recipe)` | The owners' weight on a recipe, in structures: the homes the others hold times each home's share of one structure, whoever the other is. |
| 500 | 10 | `public double commonShare(Game game, int recipe)` | The share of a COMMON recipe (more than one home to a structure) the non-Real-Estate titles hold, by fixed weights, Real Estate's unsold homes in the denominator: 0 for a freehold recipe, a recipe with no structure, o... |
| 518 | 21 | `public double heldElsewhere(Game game, BuildingsTemplate t)` | The share of a residential template's finished projects (their whole capital, structure and land) that Real Estate no longer owns: the non-Real-Estate titles' shares (titleShare()) over the structures, read live off t... |
| 541 | 6 | `private double[] dueOf(Map<Key, Info> infos, HousingInventory inv, int recipe)` | What the owners of a recipe owe the common account this month for the homes' common budget, s x the budget; and the manager's own service in it. |
| 552 | 5 | `private double carried(Game game, int recipe)` | What the account still owes, and what the pool's does for the facility (Parking's callDue), less the cash of both: what the owners' next fees carry beside the month's own budget (REV-HO1 4: a deficit nobody is billed ... |
| 567 | 1 | `public Map<Key, Charge> unitCharges(Game game)` | The charges per home of each class for the next settlement. |
| 569 | 20 | `Map<Key, Charge> unitCharges(Game game, Map<Key, Info> infos)` |  |
| 591 | 4 | `private static double serviceShare(Info i)` | The manager's own work in a class's private cost, of it: a freehold home's staff, if its building has any; a common home's is all in the fee. |
| 597 | 6 | `public double serviceOf(Map<Integer, Double> costs)` | What of the private costs paid, by recipe, is the manager's own work, its taxable sale. |
| 605 | 1 | `void strikeCharges(Game game)` | Strikes the charges into the class rows: step h of the month. |
| 607 | 8 | `void strikeCharges(Game game, Map<Key, Info> infos)` |  |

### the common accounts (lines 616-708)

| line | len | member | says |
|---:|---:|---|---|
| 618 | 5 | `private Account account(int recipe, boolean create)` |  |
| 628 | 1 | `void refreshShare(Game game, int recipe)` | Sets a common recipe's account share and the parking facility's common share to what the titles now hold, up or down. |
| 635 | 3 | `void physicalChanged(Game game, int recipe)` | A recipe's structures have changed: completed, taken down or lost (HousingInventory.onPhysicalChange(), once they stand or are gone). |
| 640 | 1 | `void refreshShare(MonthContext m, int recipe)` | ...the same, from the month's titles (MonthContext), which the caller has read again after the last title moved. |
| 643 | 11 | `double commonShare(MonthContext m, int recipe)` | commonShare(game, recipe) from the month's titles: the same sum, over the context's classes. |
| 655 | 6 | `private void setShare(Game game, int recipe, double s)` |  |
| 670 | 38 | `public double settleCommon(Game game, Map<Integer, Double> fees)` | The common accounts' settlement, once a month at the household settlement: each account takes the fees its owners paid (fees, by recipe), owes Real Estate its due (s x the homes' common budget), what it still owed and... |

### the lender's value, the quote and the listing pace (lines 709-826)

| line | len | member | says |
|---:|---:|---|---|
| 712 | 3 | `static double normalAsk(Info i)` | The rent a class asks when it is in balance: the landlords' yield on its capital, or what it must ask to carry itself and clear the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). |
| 724 | 4 | `private double capRate(double rateMove, Info i)` | The cap rate a class's lender value is struck at: the yield its NORMAL net income makes on the title's capital (never under MIN_CAP), plus PASS of the lender's rate move from neutral, and never under MIN_CAP in all. |
| 729 | 4 | `private double vL(Info i, double occupancy, double rateMove)` |  |
| 735 | 5 | `private double vL(MonthContext m, Info i)` | V_L of a class from the month's titles and rates. |
| 742 | 7 | `public double vL(Game game, Key key)` | What a landlord who must borrow at the lender's rate would pay for one home of the class: 12 x NOI / cap rate, 0 where the home earns nothing. |
| 751 | 4 | `public double capRate(Game game, Key key)` | The cap rate (MIN_CAP at the least) V_L is struck at. |
| 760 | 3 | `static double pressure(double wanted, double offered, double homes)` | How far the month's funded demand and its asks are apart, -1 to 1: their gap over the larger of them, but never over less than a month's turnover of the class (SELL_PACE of its homes), so a few estates waiting in a cl... |
| 769 | 4 | `static double leans(double quote, double vL, double x)` | What the quote leans toward: the pressure's EPS over itself, and the lender's value where the quote is under it and no pressure says otherwise. |
| 775 | 5 | `static double pace(double quote, double vL)` | The share of its stock of a class Real Estate lists in a month: nothing at or under V_L, the whole SELL_PACE at SELL_GAP over it. |
| 782 | 6 | `double spareCash(Game game, Map<Key, Info> infos)` | Real Estate's cash above SPARE_MONTHS of what its own homes cost to operate. |
| 790 | 5 | `double spareCash(MonthContext m)` | ...the same, from the month's titles. |
| 796 | 4 | `private static double spare(Game game, double outgoings)` |  |
| 806 | 6 | `private double collateral(Game game, Map<Key, Info> infos)` | What Real Estate's housing debt is secured on (REV-HO1 5): the titles it holds at their share of their projects' whole capital, the facility's in it, and the projects it is building at all of theirs: Real Estate's bal... |
| 814 | 5 | `private double collateral(MonthContext m)` | ...the same, from the month's titles. |
| 821 | 5 | `private static double released(Game game, Info i, double homes, double collateral)` | What the sale of homes releases of Real Estate's mortgages, with this much capital behind its debt: the titles' share of it, no more than its mortgages owe. |

### the cohorts (lines 827-931)

| line | len | member | says |
|---:|---:|---|---|
| 833 | 5 | `void intakeFlows(Game game, HouseholdBalance balance)` | Takes in the homes the month's estates and leavers left, and the spare ones of households that became one (HouseholdBalance's captures): step a. |
| 844 | 1 | `void intakeDefaults(Game game, HouseholdBalance balance)` | ...and the month's defaults, after accrual: payOwnerBills billed the owner this month's interest, tax, fees and costs on the same opening position and what it could not pay is in its arrears already, so a new default'... |
| 852 | 55 | `void takeIn(Game game, List<HomeFlow> in, Kind kind)` | Makes the flows' homes a cohort of the kind (coalesced by kind, source cell, class and insurance: a row is never made for a count) and moves their titles from the households to the estate or the outbound owner, vacated. |
| 909 | 8 | `private static Cohort owing(HomeFlow f, Kind kind, double homes)` | A flow's claims as a row of their own, of so many homes: what one settlement pays in their order (never a row of the market's). |
| 919 | 12 | `void accrue()` | Each cohort owes a month more: the interest on its balance, and the charges on its homes, all of it owed to be paid from the sale; and is a month older. |

### the closing (lines 932-1220)

| line | len | member | says |
|---:|---:|---|---|
| 944 | 6 | `Closed close(Game game, Listing l, double q, String buyerCell, int tier)` | ONE closing, for every sale: homes of a listing, sold to a household cell at a down payment tier (buyerCell, tier) or, for a cohort's listing, bought by Real Estate (buyerCell null). |
| 952 | 87 | `Closed close(MonthContext m, Listing l, double q, String buyerCell, int tier)` | ...the same with the month's class facts given (struck once); it reads the inventory itself, so the context's titles are read again by the caller. |
| 1041 | 4 | `private static HomeContracts.Contract contract(Game game, boolean insured, double rate)` | The contract of the loans a month's closings make at the posted rate (HomeContracts): the month's, one to a kind. |
| 1047 | 10 | **type** `private static final class Posting` | What cohorts' sales pay out and book, summed over a closing's sales (or a month's), and posted once: post(). |
| 1059 | 8 | `private void sellLot(Game game, Listing l, double q, double gross, Posting p)` | A lot's sale of q homes for gross: each of its cohorts sells its share (its homes over the lot's) and is settled with it. |
| 1069 | 1 | **type** `private record Paid(double tax, double interest, double principal, double fees, double costs, double left)` | What some money paid of a row's claims, in their order: the property tax, the loan's interest, its principal, the common fees, the costs; and what is left of it. |
| 1072 | 13 | `private Paid pay(Cohort c, double f, double money, Posting p)` | Pays `money` on the share f of a row's claims in their order, booked for post(). |
| 1087 | 15 | `private void settle(Game game, Cohort c, double q, double gross, Posting p)` | A cohort's sale of q homes for gross: the claims on those homes' share of the row paid in priority from the proceeds, the shortfall on the loan, the net to its beneficiary (posted by post()). |
| 1109 | 25 | `private boolean soldShort(Game game, Cohort c, double f, double q, double gross, Posting p)` | A spare home that sells for less than is owed on it: its owners live on in the city and nobody has defaulted, so they pay what is short from their savings, theirs and no other household's of the cell, and the rest is ... |
| 1136 | 12 | `private static void net(HouseholdBalance balance, Cohort c, double net, Posting p)` | What is left to a row's beneficiary once its claims are paid: the heirs', the defaulted cell's, the cell's whose spare home it was, or out of the city's. |
| 1150 | 34 | `private void post(Game game, Posting p)` | Pays what the sales settled owe and are owed, once each: the treasury its tax, the bank its loans, the accounts their fees, Real Estate its costs, the insured and uninsured losses, and the nets. |
| 1190 | 30 | `private void settleRemnants(MonthContext m)` | What the closings left too little of to sell (DUST or less in a row: no listing holds it, so no later sale could reach it): Real Estate takes the title at what the row asks and the row is settled whole, its claims and... |

### a home destroyed (REV-HO1 8) (lines 1221-1282)

| line | len | member | says |
|---:|---:|---|---|
| 1236 | 46 | `double destroyed(Game game, BuildingsTemplate t, long structures, long exposed, double land)` | HOMES DESTROYED, WHOEVER OWNED THEM: the owners' side of `structures` of a template about to be lost out of the `exposed` ones standing that no demolition is ordered for (Game.homesDestroyed() is the whole of it). |

### the month (lines 1283-1284)

### the household buyers (lines 1285-2121)

| line | len | member | says |
|---:|---:|---|---|
| 1288 | 1 | **type** `record Group(Key tenancy, double seekers)` | A tenancy group of a searching cell: the class its households rent in (null: they have no home of their own) and how many of them look to buy this month. |
| 1291 | 1 | **type** `record Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> groups)` | A renting cell's search as the books read it: its demand row (the renters' own), its mean household, its cars per household and its groups. |
| 1294 | 6 | `static HousingChoice.Demand demandOf(Household c, double count, double budget)` | The demand row of a cell's households as Game.clearTypedHousing builds it for the renters' clearing: the same size, children, stage and tier. |
| 1316 | 37 | `List<Search> searches(Game game)` | The cells that look to buy this month, read from the books. |
| 1358 | 9 | `private static Map<String, List<HousingChoice.Lease>> leasesByCell(List<HousingChoice.Lease> leases)` | The leases by the cell they are of, in the book's order: a lease of cell "a#b" (an owner row of "a") is of "a#b" and of "a", as the test `cell equals the lease's or the lease's starts with the cell and '#'` reads it, ... |
| 1369 | 6 | `private static HousingChoice.Offer doorOf(Info i, double count)` | A class's door as a buyer weighs it: the dwelling's own figures, at the class's rental ask (the renters' own offer for it), `count` of them. |
| 1377 | 6 | `private Charge chargeOf(Key key, Map<Key, Charge> live)` | What a home of a class costs its owner a month: the struck charges, or the live ones before any were struck. |
| 1389 | 11 | **type** `private static final class Offering` | What the kernel sees of the month's listings: listings of one class at one price and one occupancy are ONE offering (their carry is the class's one), its supply their sum, so a month of many cohorts' listings is as fe... |
| 1398 | 1 | `Offering(Key key, double price, boolean occupied)` _(in HomeMarket.Offering)_ |  |
| 1401 | 1 | **type** `private record OfferingKey(Key key, double price, boolean occupied)` |  |
| 1404 | 8 | **type** `private static final class Door` | A class as the month's buyers weigh it, whatever its price: its door, what it costs its owner and its dwelling (struck once for every cell). |
| 1410 | 1 | `Door(Info i, Charge charge, int at)` _(in HomeMarket.Door)_ |  |
| 1424 | 138 | **type** `private final class Shopper` | A cell at the month's offerings: the homes it weighs and what its households can afford of them, as requests of the kernel's. |
| 1437 | 16 | `Shopper(Search s, Offering[] offs, int classes, Parking parking)` _(in HomeMarket.Shopper)_ |  |
| 1454 | 7 | `private boolean suits(Door d)` _(in HomeMarket.Shopper)_ |  |
| 1463 | 12 | `private boolean affords(int oi)` _(in HomeMarket.Shopper)_ | Whether any household of the cell can afford the offering at any tier; what it needs and its score are kept if so. |
| 1481 | 39 | `private List<Integer> weighed(java.util.Collection<Integer> owns)` _(in HomeMarket.Shopper)_ | The homes the cell weighs, best first: of the suitable offerings it could ever afford, the best scored MAX_CONSIDERED of those for sale and always the cheapest, the best few shadows, and each tenancy's own home if few... |
| 1522 | 39 | `void ask(int cell, Map<Key, Integer> ownable, List<HomeLoan.Request> requests, List<Want> wants)` _(in HomeMarket.Shopper)_ | The cell's requests: per set of homes some of its households can afford, how many of its seekers those are, with the down payment tiers they would buy each of them at. |
| 1564 | 1 | **type** `private record Want(int cell, double[][] down)` | Whose a request is, and of what each of its choices sells to it the share bought at each down payment tier. |
| 1583 | 3 | `List<Purchase> search(Game game, List<Listing> listings, List<Search> searches)` | The households' asks for the month's listings, from the searches given: listings of one class, price and occupancy are one offer (Offering). |
| 1588 | 87 | `List<Purchase> search(MonthContext m, List<Listing> listings, List<Search> searches)` | ...the same with the month's class facts given (struck once). |
| 1689 | 3 | `List<Purchase> householdBuyers(Game game, List<Listing> listings)` | Step d's households: what the renting cells ask to buy of the month's listings (an index into them, the cell, the down payment tier, how many homes), as search() of searches() works it out. |
| 1694 | 3 | `List<Purchase> householdBuyers(MonthContext m, List<Listing> listings)` | ...the same with the month's class facts given (struck once). |
| 1703 | 13 | `public void month(Game game)` | One month of the market, steps a to h of the notes' "The month" 2 in order. |
| 1718 | 1 | `List<Listing> list(Game game, Map<Key, Info> infos)` | Step c: lists Real Estate's homes above V_L at the pace and every cohort's at its asking price. |
| 1721 | 3 | `private static void setListed(HousingInventory inv, Key key, Owner owner, double vacant, double occupied)` | Sets what an owner lists of a class in the inventory, when it is not what the inventory already lists. |
| 1730 | 41 | `List<Listing> list(MonthContext m)` | ...from the month's facts. |
| 1777 | 6 | `void closePurchases(Game game, List<Listing> listings, Map<Key, Info> infos, List<Purchase> asks)` | Steps d and e, closing one ask at a time through close(), the primitive: what the households ask, rationed pro rata first to what each listing has, then to what the bank can lend (the insured and the uninsured togethe... |
| 1785 | 4 | `void closeMonth(MonthContext m, List<Listing> listings, List<Purchase> asks)` | Steps d and e as the month runs them: the same rationing, the closings applied in aggregate (closeBatch). |
| 1795 | 51 | `double[] ration(MonthContext m, List<Listing> listings, List<Purchase> asks)` | What each ask may close: the asks pro rata to what its listing has left, then the loans to the bank's room, one pool for both kinds, then Real Estate's sales to what it can fund of the debt they release (the spare cas... |
| 1847 | 4 | `private static double loanOf(Listing l, int tier, double q)` |  |
| 1853 | 1 | **type** `private record Terms(double gross, double down, boolean insured, double loan, double premium, double tax, d...` | What a household closing moves: the price, the down payment's share, the financed loan and its premium, the closing tax and the cash the buyers put down. |
| 1855 | 5 | `private static Terms terms(double price, int tier, double q)` |  |
| 1862 | 7 | **type** `private static final class CellLeft` | What a buying cell can still pay and how many of its households can still own a home, while a month's closings are decided. |
| 1867 | 1 | `CellLeft(Household c, int classes)` _(in HomeMarket.CellLeft)_ |  |
| 1871 | 8 | **type** `private static final class Bought` | The homes of a class a cell buys in a month on loans of one kind: one position of its books. |
| 1877 | 1 | `Bought(int at, String cell, Key key, boolean insured)` _(in HomeMarket.Bought)_ |  |
| 1881 | 25 | **type** `private static final class ReBooks` | Real Estate's books while a month's sales to households are decided: what close() would read of them before each closing, kept as each sale would leave them. |
| 1883 | 9 | `ReBooks(MonthContext m, double collateral)` _(in HomeMarket.ReBooks)_ |  |
| 1892 | 1 | `double spare()` _(in HomeMarket.ReBooks)_ |  |
| 1894 | 3 | `double released(Info i, double homes)` _(in HomeMarket.ReBooks)_ | What a sale of homes of a class releases of the mortgages (as released() reads it). |
| 1898 | 7 | `void sold(Info i, double q, double gross, double released)` _(in HomeMarket.ReBooks)_ | The books after a sale of q homes of a class for gross that released `released`: the price in, the mortgages prepaid out, the titles' capital and the carry gone. |
| 1907 | 1 | **type** `private record TitleKey(Key key, Owner from, boolean occupied)` |  |
| 1920 | 163 | `double[] closeBatch(MonthContext m, List<Listing> listings, List<Purchase> asks, double[] q)` | The month's household closings in AGGREGATE, which agree with closing the asks one by one through close() to the cent. |
| 2085 | 1 | `void realEstateBuys(Game game, List<Listing> listings, Map<Key, Info> infos)` | Step f: Real Estate buys, cheapest first, the cohorts' lots priced under V_L, with the cash it can spare, and none of its own. |
| 2087 | 15 | `void realEstateBuys(MonthContext m, List<Listing> listings)` |  |
| 2104 | 1 | `void strikeTrades(Game game, Map<Key, Info> infos)` | Step g: each class's trade (the price, count and value of the month's closings, or a stale month with its last price kept), then its quote leans toward demand, a lag at a time. |
| 2106 | 15 | `void strikeTrades(MonthContext m)` |  |

### the save (lines 2122-2200)

| line | len | member | says |
|---:|---:|---|---|
| 2124 | 9 | `public Snapshot snapshot()` |  |
| 2135 | 3 | `private static void finite(double v, String what)` | ...a figure of the save: a number, and not less than nothing past what a subtraction of two equal sums leaves (DUST), which is no reason to lose a city. |
| 2140 | 44 | `public void restore(Snapshot s)` | Validates the whole snapshot before replacing anything: a figure not finite or negative, a repeated key, a share past 1 or a row of nothing is refused. |
| 2186 | 3 | `public void reset()` | A new city has sold no home. |
| 2191 | 9 | `public void redenominate(double scale)` | The quotes, charges, cohorts' money, accounts and the month's flows are money; the counts are not. |

