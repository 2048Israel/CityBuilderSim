# HomeMarket.java - 1,944 lines · 144 methods · 26 constants · model

`ham/citybuildersim/HomeMarket.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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

**Uses:** [HomeLoan](HomeLoan.md) (42), [Game](Game.md) (38), [HousingInventory](HousingInventory.md) (24), [Parking](Parking.md) (17), [HousingChoice](HousingChoice.md) (17), [HousingForms](HousingForms.md) (11), [EconomyManager](EconomyManager.md) (10), [RealEstate](RealEstate.md) (10), [HousingRecipe](HousingRecipe.md) (9), [HouseholdBalance](HouseholdBalance.md) (9), [Bank](Bank.md) (8), [Household](Household.md) (7), [BuildingsTemplate](BuildingsTemplate.md) (6), [HousingMarket](HousingMarket.md) (4), [BusinessDebtManager](BusinessDebtManager.md) (4), [BuildingManager](BuildingManager.md) (2), [WorkingHousehold](WorkingHousehold.md) (2), [AdultStage](AdultStage.md) (2), [TreasuryLine](TreasuryLine.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1), [RetiredHousehold](RetiredHousehold.md) (1), [CellSpread](CellSpread.md) (1)

**Used by (7):** [DataSave](DataSave.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdBalance](HouseholdBalance.md), [MoneyAudit](MoneyAudit.md), [ParkingCheck](ParkingCheck.md), [RealEstate](RealEstate.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 39 | the dials |
| 89 | the names |
| 323 | the state |
| 338 | the reads |
| 388 | the class facts |
| 464 | the unit charges |
| 610 | the common accounts |
| 694 | the lender's value, the quote and the listing pace |
| 812 | the cohorts |
| 881 | the closing |
| 1093 | a home destroyed (REV-HO1 8) |
| 1145 | the month |
| 1147 | the household buyers |
| 1866 | the save |

## Enum constants

| line | constant | says |
|---:|---|---|
| 92 | `HomeMarket.Kind.ESTATE` |  |
| 92 | `HomeMarket.Kind.OUTBOUND` |  |
| 92 | `HomeMarket.Kind.DEFAULT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `HomeMarket.COMMON_REPAIR` | `.3` | The share of a recipe's repairs that is the building's, paid through the common fee: the roof, the lifts and the halls (game policy, 70/30 with the units' own). |
| 44 | `HomeMarket.PASS` | `.4` | How much of the lender's rate move the landlords' cap rate passes into a home's value (estimated). |
| 46 | `HomeMarket.MIN_CAP` | `.02` | The least cap rate the lender's value is struck at: no home is worth more than 50 years of its net rent (estimated). |
| 48 | `HomeMarket.EPS` | `.5` | How far the quote leans toward demand when the funded matches sought and the homes offered are fully apart (estimated). |
| 50 | `HomeMarket.QUOTE_LAG` | `12` | The months the quote takes to close its gap to what it leans toward: it is sticky (estimated, resale clearing is slow). |
| 52 | `HomeMarket.SELL_PACE` | `.004` | The share of its stock of a class Real Estate lists in a month, at the full gap (estimated). |
| 54 | `HomeMarket.SELL_GAP` | `.1` | The quote's gap over the lender's value at which Real Estate lists at the full pace (estimated). |
| 56 | `HomeMarket.COHORT_CUT` | `.01` | What a cohort's asking price falls by each month of the age its ask is struck at (askAge), of the quote (estimated). |
| 58 | `HomeMarket.COHORT_FLOOR` | `.8` | The least a cohort asks, of the quote, however long it has waited (estimated). |
| 60 | `HomeMarket.COHORT_AGE_STEP` | `3` | The months in a step of the age a cohort's ask is struck at, so a class lists a few lots (ages 0, 3, 6, up to 21 and over) and not a price for every month a cohort has waited (estimated). |
| 62 | `HomeMarket.COHORT_AGE_CAP` | `21` | The age, in months, at which a cohort's ask stops falling: the last step, where COHORT_FLOOR binds (estimated). |
| 64 | `HomeMarket.SPARE_MONTHS` | `3` | The months of its operating outgoings Real Estate keeps before it spends its cash on a cohort's homes (estimated). |
| 66 | `HomeMarket.DEFAULT_RATE` | `1.0 / 9` | The share of the homes in arrears that default in a month: a ninth, three months to the lender's sale (estimated). |
| 68 | `HomeMarket.CURE` | `.08` | The share of each amount an owner owes on a home (the loan's arrears, fees, tax and upkeep) that the next month's bill adds to be paid down: 8% a month (estimated). |
| 70 | `HomeMarket.ARREARS_MONTHS` | `3` | The months the homes behind take to reach the share of the homes whose bill went unpaid: arrears are three consecutive months unpaid (the lender's definition, estimated). |
| 72 | `HomeMarket.MAX_CONSIDERED` | `12` | The most offers a group of buyers weighs in a month: a household looks at about a dozen homes (estimated). |
| 74 | `HomeMarket.MAX_LOTS` | `4` | The most lots of one class at different prices (a class's estates and leavers, waiting longer and cheaper) that list holds (estimated). |
| 76 | `HomeMarket.MAX_SHADOWS` | `3` | The most classes Real Estate does not list that a list holds besides the homes for sale, so demand for them is read (estimated). |
| 78 | `HomeMarket.WANT_YOUNG` | `.36` | The share of a young working cell's households (18 to 34) that want to own their home, the brief's figure (estimated). |
| 80 | `HomeMarket.WANT_ESTABLISHED` | `.68` | The share of an established working cell's households (35 to 69) that want to own their home (estimated). |
| 82 | `HomeMarket.WANT_RETIRED` | `.80` | The share of a retired cell's households that want to own their home (estimated). |
| 84 | `HomeMarket.BUY_PACE` | `1.0 / 3` | The share of the gap between the homes a cell wants to own and the ones it owns that its households try to buy in a year: a third (estimated). |
| 87 | `HomeMarket.DUST` | `1e-9` | The slack, relative to the figure, that a sum of products may differ from the stock before a closing calls it more than there is. |
| 95 | `HomeMarket.CLOSING_TAX_PAID` | `"closing tax", PREMIUMS = "premiums", LOANS_ADVANCED = "loans advanced", DOWN...` | The month's flows by name: money lines unless the name starts with "homes" (a count). |
| 103 | `HomeMarket.SELLERS` | `{ "Real Estate", "estate", "outbound", "default" }` |  |
| 320 | `HomeMarket.Closed.NONE` | `new Closed(0, 0, 0, 0, 0, 0, 0, 0)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 107 | `public int recipe` |  |
| 108 | `public String dwelling` |  |
| 110 | `public double quote, lastTrade, tradeQuantity, tradeValue` | The ordinary price per home, last trade's price and the month's trade (a count and a value), and the months since a trade. |
| 111 | `public int stale` |  |
| 113 | `public double listedVacant, listedOccupied` | What Real Estate listed this month, vacant and with a tenant. |
| 115 | `public double tax, fee, ownerCost, heat` | The charges per home struck at the month's end for the next settlement. |
| 117 | `public double service` | The share of the owner's cost that is the manager's own people's work, its taxable sale; the rest is bills it pays on the owner's account (REV-HO1 6). |
| 118 | `transient double monthHomes, monthValue, wanted, offered` |  |
| 132 | `public Kind kind` |  |
| 133 | `public String cell` |  |
| 134 | `public int recipe` |  |
| 135 | `public String dwelling` |  |
| 136 | `public boolean insured` |  |
| 137 | `public double homes, basis, balance, rateWeight, owedLoan, owedFee, owedTax, owedCost` |  |
| 138 | `public int age` |  |
| 167 | `public int recipe` |  |
| 168 | `public double share, cash, callDue, callService, due, received, paid, facility, drawn` |  |
| 183 | `public List<ClassRow> classes` |  |
| 184 | `public List<Cohort> cohorts` |  |
| 185 | `public List<Account> accounts` |  |
| 186 | `public Map<String, Double> flows` |  |
| 187 | `public boolean struck` |  |
| 192 | `Key key` |  |
| 193 | `BuildingsTemplate t` |  |
| 194 | `HousingInventory.Stock stock` |  |
| 195 | `EconomyManager.CarryParts p` |  |
| 197 | `double phi, w, capital, ask, full, optional` | phi: the optional parking facility's share of a standing project's capital; w the home's fixed weight of one structure; capital what its rent is struck on (no separately let parking); full one project's whole capital,... |
| 199 | `double share` | The title's share of the whole project: the home's own capital and its weight's of a common facility, the shares of a project's titles adding to 1 (REV-HO1 5). |
| 201 | `double facility, facilityNormal` | A project's facility, a month: what it makes over its carry as last struck, and what it makes at the normal ask, fully let (both per structure). |
| 203 | `double service` | The manager's own people's work on one project, as billed to owners (EconomyManager.managementBill()). |
| 204 | `boolean common` |  |
| 222 | `Cohort cohort` |  |
| 223 | `final List<Cohort> cohorts` |  |
| 224 | `final Kind kind` |  |
| 225 | `final Key key` |  |
| 226 | `final boolean occupied` |  |
| 227 | `double left` |  |
| 228 | `final double price` |  |
| 255 | `double homes` |  |
| 256 | `final double[] owned` |  |
| 275 | `final Game game` |  |
| 276 | `final Map<Key, Info> infos` |  |
| 277 | `final Map<Key, Held> held` |  |
| 278 | `private final double[] rates` |  |
| 279 | `private Bank.HomeRoom room` |  |
| 280 | `private double move` |  |
| 325 | `private final Map<Key, ClassRow> classes` |  |
| 326 | `private final Map<CohortKey, Cohort> cohorts` |  |
| 327 | `private final Map<Integer, Account> accounts` |  |
| 328 | `private Map<String, Double> flows` |  |
| 329 | `private boolean struck` |  |
| 331 | `private boolean householdBuying` | Whether the households buy: off, the market still strikes its charges and runs its cohorts but no household closes (a fixture about something else, as ParkingCheck's; not saved). |
| 333 | `static boolean startsBuying` | Whether a market made now starts with the households buying: a harness whose village must see no owner in its first months sets it false while the village is built and restores it (the game never does; not saved). |
| 992 | `boolean physical` | Whether what is being settled is a home destroyed (destroyed()): its loan's shortfall is no default insurer's to pay. |
| 993 | `double tax, interest, principal, costs, service, lossInsured, lossUninsured, lossOther, gain, outbound` |  |
| 994 | `final Map<Integer, Double> fees` |  |
| 995 | `final Map<String, Double> heirs` |  |
| 996 | `final Set<Cohort> settled` |  |
| 997 | `int calls` |  |
| 1248 | `final List<Double> mass` |  |
| 1249 | `final List<int[]> choices` |  |
| 1258 | `final Key key` |  |
| 1259 | `final double price` |  |
| 1260 | `final boolean occupied` |  |
| 1261 | `boolean ownable` |  |
| 1262 | `double supply` |  |
| 1263 | `final List<Integer> listings` |  |
| 1264 | `HousingChoice.Offer door` |  |
| 1273 | `int mostRequests, mostRegions, mostOffers, mostSuitable` | The largest figures a search has met, for the harnesses to print (not saved, not part of the model): the requests of one search, and of one group the regions, the offers kept and the offers that were suitable. |
| 1276 | `int lastSettlements, lastCohortsSettled, lastTitleMoves, lastPositions, lastClosed` | What the last aggregate closing did, for the harnesses to count (not saved, not part of the model): the cohort settlements it made, the cohorts they were of, the title moves, the positions added and the asks it closed. |
| 1628 | `final double households` |  |
| 1629 | `double cash, owners` |  |
| 1635 | `double cash, outgoings, principal, mortgage, collateral` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 1908 | **type** `public final class HomeMarket` | The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a defaulter) list each month, at what price, to whom it closes, and who is paid what when it does. |

### the dials (lines 39-88)

### the names (lines 89-322)

| line | len | member | says |
|---:|---:|---|---|
| 92 | 1 | **type** `public enum Kind` | Who is selling: the three cohorts that must sell (a home is Real Estate's to list by its own pace, so it is no cohort). |
| 106 | 23 | **type** `public static final class ClassRow` | One class's saved figures and the charges struck for it: public fields so Gson saves them as they stand. |
| 119 | 1 | `public ClassRow()` _(in HomeMarket.ClassRow)_ |  |
| 120 | 1 | `Key key()` _(in HomeMarket.ClassRow)_ |  |
| 121 | 7 | `ClassRow copy()` _(in HomeMarket.ClassRow)_ |  |
| 131 | 27 | **type** `public static final class Cohort` | Homes that must be sold, summed by kind, source cell, class and whether the loan is insured: the position's fields as totals, and the months waited. |
| 139 | 1 | `public Cohort()` _(in HomeMarket.Cohort)_ |  |
| 140 | 1 | `Key key()` _(in HomeMarket.Cohort)_ |  |
| 141 | 1 | `Owner owner()` _(in HomeMarket.Cohort)_ |  |
| 142 | 7 | `Cohort copy()` _(in HomeMarket.Cohort)_ |  |
| 150 | 4 | `void scale(double f)` _(in HomeMarket.Cohort)_ | Every total times f: the share of the row that a sale takes is f, what stays is 1 - f. |
| 154 | 3 | `void money(double s)` _(in HomeMarket.Cohort)_ |  |
| 159 | 1 | **type** `private record CohortKey(Kind kind, String cell, int recipe, String dwelling, boolean insured)` |  |
| 166 | 11 | **type** `public static final class Account` | One common recipe's account: the share of the recipe's weight the non-Real-Estate titles hold, the cash it holds, what it still owes Real Estate (callDue, the manager's own service in it callService), and the month's ... |
| 169 | 1 | `public Account()` _(in HomeMarket.Account)_ |  |
| 170 | 6 | `Account copy()` _(in HomeMarket.Account)_ |  |
| 179 | 1 | **type** `public record Charge(double tax, double fee, double ownerCost, double heat)` | What a home of a class costs its owner a month: the tax, the common fee, the private costs and the heat counted in GDS. |
| 182 | 7 | **type** `public static final class Snapshot` | The saved state: every figure the model keeps, nothing per home, building, mortgage or person. |
| 191 | 24 | **type** `static final class Info` | A class's facts for the month, struck from the economy and the inventory: nothing here is saved. |
| 205 | 1 | `double opCarry()` _(in HomeMarket.Info)_ |  |
| 207 | 1 | `double book()` _(in HomeMarket.Info)_ | What a title carries of the project's capital in Real Estate's books (EconomyManager.homesHeldElsewhere()), and what leaves them with it: the facility's part of a common title too. |
| 209 | 1 | `double title()` _(in HomeMarket.Info)_ | What a title is worth at cost: the home as its rent is struck on it, and its weight of the facility whose receipts are its owners'. |
| 211 | 1 | `double facilityNet()` _(in HomeMarket.Info)_ | What a title's owner nets of the facility a month: its weight of one structure's. |
| 212 | 1 | `double facilityNormalNet()` _(in HomeMarket.Info)_ |  |
| 213 | 1 | `double capacityPerHome()` _(in HomeMarket.Info)_ |  |
| 221 | 23 | **type** `static final class Listing` | Homes for sale this month, ONE LOT: the homes of a class a seller kind lists at one price (Real Estate's vacant, Real Estate's with a tenant, or the estates', the leavers' or the defaulters' cohorts of one asking age)... |
| 229 | 3 | `Listing(Cohort cohort, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 232 | 4 | `private Listing(Kind kind, List<Cohort> cohorts, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 237 | 1 | `static Listing lot(Kind kind, Key key, double price)` _(in HomeMarket.Listing)_ | A lot of a seller kind's cohorts (filled by list()). |
| 239 | 1 | `void add(Cohort c)` _(in HomeMarket.Listing)_ | Puts a cohort in the lot: its homes are for sale in it. |
| 240 | 1 | `Owner from()` _(in HomeMarket.Listing)_ |  |
| 242 | 1 | `double homes()` _(in HomeMarket.Listing)_ | What the lot's cohorts hold in all: what they can sell (0 for Real Estate's). |
| 246 | 1 | `static int askAge(int age)` | What a cohort's ask is struck at of the quote: its age rounded down to a step of COHORT_AGE_STEP months, none over COHORT_AGE_CAP. |
| 249 | 1 | `static double askShare(int age)` | What a cohort of an age asks, of the quote. |
| 251 | 1 | **type** `private record LotKey(Key key, Kind kind, int step)` |  |
| 254 | 13 | **type** `static final class Held` | One class's titles as the closings read them: the inventory's owned and occupied by owner, Real Estate's owned being what the others leave of the homes. |
| 257 | 6 | `double owned(Owner o)` _(in HomeMarket.Held)_ |  |
| 263 | 1 | `double occupied(Owner o)` _(in HomeMarket.Held)_ |  |
| 264 | 1 | `double vacant(Owner o)` _(in HomeMarket.Held)_ |  |
| 265 | 1 | `Held copy()` _(in HomeMarket.Held)_ |  |
| 274 | 40 | **type** `static final class MonthContext` | The month's facts, struck ONCE in month() and passed down: the class infos, the inventory's titles by class and owner (Held) and what the bank's rates and rooms were. |
| 281 | 4 | `MonthContext(Game game, Map<Key, Info> infos)` _(in HomeMarket.MonthContext)_ |  |
| 286 | 10 | `void resync()` _(in HomeMarket.MonthContext)_ | Reads every class's titles from the inventory again, in one pass over its holdings. |
| 297 | 5 | `double rate(boolean insured)` _(in HomeMarket.MonthContext)_ | The rate a closing is struck at, insured or not. |
| 303 | 4 | `double rateMove()` _(in HomeMarket.MonthContext)_ | The move in the insured rate from its neutral value. |
| 308 | 4 | `Bank.HomeRoom room()` _(in HomeMarket.MonthContext)_ | What the bank can lend on the month's home mortgages, the two kinds together: read once; who closes keeps the running sums it is asked with. |
| 312 | 1 | `Held held(Key key)` _(in HomeMarket.MonthContext)_ |  |
| 316 | 1 | **type** `record Purchase(int listing, String cell, int tier, double quantity)` | What the household buyers ask for: so many homes of a listing (an index into the month's listings) for a cell at a down payment tier. |
| 319 | 3 | **type** `public record Closed(double homes, double value, double loan, double premium, double tax, double down, doub...` | What one closing moved; homes 0 is a refusal that changed nothing. |

### the state (lines 323-337)

| line | len | member | says |
|---:|---:|---|---|
| 336 | 1 | `void setHouseholdBuying(boolean on)` | Sets whether the households buy homes (default true). |

### the reads (lines 338-387)

| line | len | member | says |
|---:|---:|---|---|
| 340 | 1 | `public ClassRow classRow(Key key)` |  |
| 341 | 1 | `public double quote(Key key)` |  |
| 343 | 5 | `public double cohortLoans(boolean insured)` | What is still owed on the homes the seller cohorts hold, insured or not: the bank's, until each is sold (Game.refreshBank() reads it beside the households' own). |
| 349 | 1 | `public List<Cohort> cohorts()` |  |
| 350 | 1 | `public Account account(int recipe)` |  |
| 351 | 1 | `public List<Account> accounts()` |  |
| 353 | 1 | `public double accountCash()` | What the common accounts hold: money on deposit that is nobody's till, for the audit's pools. |
| 354 | 1 | `public Charge charge(Key key)` |  |
| 356 | 1 | `public double flow(String name)` | The month's flow by name (the constants above, "homes <seller>" and "value <seller>"): 0 for a line nothing crossed. |
| 357 | 1 | `public Map<String, Double> flows()` |  |
| 359 | 1 | `public double closedHomes(int seller)` | Homes closed this month by a seller (0 Real Estate, 1 estate, 2 outbound, 3 default), and their value. |
| 360 | 1 | `public double closedValue(int seller)` |  |
| 362 | 1 | `public double homesSoldCash()` | What households paid Real Estate for the homes it sold them this month: its till's cash in, the books' "Homes sold". |
| 364 | 1 | `public double homesBoughtCash()` | What Real Estate paid the sellers who must (estates, leavers, defaulters) for the homes it bought from them this month: its till's cash out, the books' "Homes bought". |
| 366 | 1 | `public double paidToTreasury()` | What crossed to the treasury this month: the closing tax, the premiums and a forced sale's tax. |
| 368 | 1 | `public double insuranceClaimed()` | What the treasury paid the bank for insured losses. |
| 370 | 1 | `public double leftTheCity()` | What left the city with an outbound or abroad-defaulted seller. |
| 376 | 5 | `public void creditInterest(double interest)` | What the bank paid the common accounts on their deposits this month (HO1, as Parking.creditInterest() does the parking pools'): shared pro rata to their cash, into their cash. |
| 382 | 3 | `private void add(String name, double amount)` |  |
| 386 | 1 | `private static int sellerOf(Cohort c)` |  |

### the class facts (lines 388-463)

| line | len | member | says |
|---:|---:|---|---|
| 391 | 3 | `public double rate(Game game, boolean insured)` | The rate a closing is struck at: the bank's rate for a home mortgage at the policy rate, insured or not. |
| 396 | 5 | `private double rateMove(Game game)` | The move in the insured rate from its neutral value: what the cap rate passes (PASS) into a home's lender value. |
| 402 | 33 | `Map<Key, Info> infos(Game game)` |  |
| 437 | 1 | `private static boolean common(HousingRecipe r)` | Whether a recipe's homes are held in common: more than one to a structure. |
| 440 | 5 | `private static Parking.Capital project(EconomyManager em, BuildingsTemplate t)` | One project of a form at today's market value, its homes' capital and its optional facility's (Parking.capital()); a template with no form is all homes. |
| 450 | 5 | `private static double titleShare(HousingForms.Form f, HousingRecipe r, HousingRecipe.Dwelling d, Parking.Capital c)` | A title's share of one project's whole capital (REV-HO1 5): the home's own capital and, where the project is held in common, its weight of the facility. |
| 456 | 7 | `private ClassRow row(Info i)` |  |

### the unit charges (lines 464-609)

| line | len | member | says |
|---:|---:|---|---|
| 467 | 3 | `private static double baseFee(Info i)` | The base of a home's common fee, a month: its weight's share of the building's budget, the roof's share of the repairs, the manager's staff as billed, and the power and water. |
| 472 | 1 | `private static double baseService(Info i)` | ...the manager's own work in it. |
| 475 | 3 | `private static double facilityDue(Parking.Pool p)` | What one structure's parking facility costs its owners a month over what its bays take in, as last struck: their due of it at the next settlement, per unit of weight. |
| 480 | 9 | `private double ownersWeight(HousingInventory inv, int recipe)` | The owners' weight on a recipe, in structures: the homes the others hold times each home's share of one structure, whoever the other is. |
| 494 | 10 | `public double commonShare(Game game, int recipe)` | The share of a COMMON recipe (more than one home to a structure) the non-Real-Estate titles hold, by fixed weights, Real Estate's unsold homes in the denominator: 0 for a freehold recipe, a recipe with no structure, o... |
| 512 | 21 | `public double heldElsewhere(Game game, BuildingsTemplate t)` | The share of a residential template's finished projects (their whole capital, structure and land) that Real Estate no longer owns: the non-Real-Estate titles' shares (titleShare()) over the structures, read live off t... |
| 535 | 6 | `private double[] dueOf(Map<Key, Info> infos, HousingInventory inv, int recipe)` | What the owners of a recipe owe the common account this month for the homes' common budget, s x the budget; and the manager's own service in it. |
| 546 | 5 | `private double carried(Game game, int recipe)` | What the account still owes, and what the pool's does for the facility (Parking's callDue), less the cash of both: what the owners' next fees carry beside the month's own budget (REV-HO1 4: a deficit nobody is billed ... |
| 561 | 1 | `public Map<Key, Charge> unitCharges(Game game)` | The charges per home of each class for the next settlement. |
| 563 | 20 | `Map<Key, Charge> unitCharges(Game game, Map<Key, Info> infos)` |  |
| 585 | 4 | `private static double serviceShare(Info i)` | The manager's own work in a class's private cost, of it: a freehold home's staff, if its building has any; a common home's is all in the fee. |
| 591 | 6 | `public double serviceOf(Map<Integer, Double> costs)` | What of the private costs paid, by recipe, is the manager's own work, its taxable sale. |
| 599 | 1 | `void strikeCharges(Game game)` | Strikes the charges into the class rows: step h of the month. |
| 601 | 8 | `void strikeCharges(Game game, Map<Key, Info> infos)` |  |

### the common accounts (lines 610-693)

| line | len | member | says |
|---:|---:|---|---|
| 612 | 5 | `private Account account(int recipe, boolean create)` |  |
| 622 | 1 | `void refreshShare(Game game, int recipe)` | Sets a common recipe's account share and the parking facility's common share to what the titles now hold, up or down. |
| 625 | 1 | `void refreshShare(MonthContext m, int recipe)` | ...the same, from the month's titles (MonthContext), which the caller has read again after the last title moved. |
| 628 | 11 | `double commonShare(MonthContext m, int recipe)` | commonShare(game, recipe) from the month's titles: the same sum, over the context's classes. |
| 640 | 6 | `private void setShare(Game game, int recipe, double s)` |  |
| 655 | 38 | `public double settleCommon(Game game, Map<Integer, Double> fees)` | The common accounts' settlement, once a month at the household settlement: each account takes the fees its owners paid (fees, by recipe), owes Real Estate its due (s x the homes' common budget), what it still owed and... |

### the lender's value, the quote and the listing pace (lines 694-811)

| line | len | member | says |
|---:|---:|---|---|
| 697 | 3 | `static double normalAsk(Info i)` | The rent a class asks when it is in balance: the landlords' yield on its capital, or what it must ask to carry itself and clear the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). |
| 709 | 4 | `private double capRate(double rateMove, Info i)` | The cap rate a class's lender value is struck at: the yield its NORMAL net income makes on the title's capital (never under MIN_CAP), plus PASS of the lender's rate move from neutral, and never under MIN_CAP in all. |
| 714 | 4 | `private double vL(Info i, double occupancy, double rateMove)` |  |
| 720 | 5 | `private double vL(MonthContext m, Info i)` | V_L of a class from the month's titles and rates. |
| 727 | 7 | `public double vL(Game game, Key key)` | What a landlord who must borrow at the lender's rate would pay for one home of the class: 12 x NOI / cap rate, 0 where the home earns nothing. |
| 736 | 4 | `public double capRate(Game game, Key key)` | The cap rate (MIN_CAP at the least) V_L is struck at. |
| 745 | 3 | `static double pressure(double wanted, double offered, double homes)` | How far the month's funded demand and its asks are apart, -1 to 1: their gap over the larger of them, but never over less than a month's turnover of the class (SELL_PACE of its homes), so a few estates waiting in a cl... |
| 754 | 4 | `static double leans(double quote, double vL, double x)` | What the quote leans toward: the pressure's EPS over itself, and the lender's value where the quote is under it and no pressure says otherwise. |
| 760 | 5 | `static double pace(double quote, double vL)` | The share of its stock of a class Real Estate lists in a month: nothing at or under V_L, the whole SELL_PACE at SELL_GAP over it. |
| 767 | 6 | `double spareCash(Game game, Map<Key, Info> infos)` | Real Estate's cash above SPARE_MONTHS of what its own homes cost to operate. |
| 775 | 5 | `double spareCash(MonthContext m)` | ...the same, from the month's titles. |
| 781 | 4 | `private static double spare(Game game, double outgoings)` |  |
| 791 | 6 | `private double collateral(Game game, Map<Key, Info> infos)` | What Real Estate's housing debt is secured on (REV-HO1 5): the titles it holds at their share of their projects' whole capital, the facility's in it, and the projects it is building at all of theirs: Real Estate's bal... |
| 799 | 5 | `private double collateral(MonthContext m)` | ...the same, from the month's titles. |
| 806 | 5 | `private static double released(Game game, Info i, double homes, double collateral)` | What the sale of homes releases of Real Estate's mortgages, with this much capital behind its debt: the titles' share of it, no more than its mortgages owe. |

### the cohorts (lines 812-880)

| line | len | member | says |
|---:|---:|---|---|
| 818 | 4 | `void intakeFlows(Game game, HouseholdBalance balance)` | Takes in the homes the month's estates and leavers left (HouseholdBalance's captures): step a. |
| 828 | 1 | `void intakeDefaults(Game game, HouseholdBalance balance)` | ...and the month's defaults, after accrual: payOwnerBills billed the owner this month's interest, tax, fees and costs on the same opening position and what it could not pay is in its arrears already, so a new default'... |
| 835 | 31 | `void takeIn(Game game, List<HomeFlow> in, Kind kind)` | Makes the flows' homes a cohort of the kind (coalesced by kind, source cell, class and insurance: a row is never made for a count) and moves their titles from the households to the estate or the outbound owner, vacated. |
| 868 | 12 | `void accrue()` | Each cohort owes a month more: the interest on its balance, and the charges on its homes, all of it owed to be paid from the sale; and is a month older. |

### the closing (lines 881-1092)

| line | len | member | says |
|---:|---:|---|---|
| 893 | 6 | `Closed close(Game game, Listing l, double q, String buyerCell, int tier)` | ONE closing, for every sale: homes of a listing, sold to a household cell at a down payment tier (buyerCell, tier) or, for a cohort's listing, bought by Real Estate (buyerCell null). |
| 901 | 87 | `Closed close(MonthContext m, Listing l, double q, String buyerCell, int tier)` | ...the same with the month's class facts given (struck once); it reads the inventory itself, so the context's titles are read again by the caller. |
| 990 | 9 | **type** `private static final class Posting` | What cohorts' sales pay out and book, summed over a closing's sales (or a month's), and posted once: post(). |
| 1001 | 8 | `private void sellLot(HouseholdBalance balance, Listing l, double q, double gross, Posting p)` | A lot's sale of q homes for gross: each of its cohorts sells its share (its homes over the lot's) and is settled with it. |
| 1011 | 27 | `private void settle(HouseholdBalance balance, Cohort c, double q, double gross, Posting p)` | A cohort's sale of q homes for gross: the claims on those homes' share of the row paid in priority from the proceeds, the shortfall on the loan, the net to its beneficiary (posted by post()). |
| 1040 | 27 | `private void post(Game game, Posting p)` | Pays what the sales settled owe and are owed, once each: the treasury its tax, the bank its loans, the accounts their fees, Real Estate its costs, the insured and uninsured losses, and the nets. |
| 1073 | 19 | `private void settleRemnants(MonthContext m)` | What the closings left too little of to sell (DUST or less in a row: no listing holds it, so no later sale could reach it): Real Estate takes the title at what the row asks and the row is settled whole, its claims and... |

### a home destroyed (REV-HO1 8) (lines 1093-1144)

| line | len | member | says |
|---:|---:|---|---|
| 1104 | 40 | `double destroyed(Game game, BuildingsTemplate t, long structures, long exposed, double land)` | HOMES DESTROYED, WHOEVER OWNED THEM: the owners' side of `structures` of a template about to be lost out of the `exposed` ones standing that no demolition is ordered for (Game.homesDestroyed() is the whole of it). |

### the month (lines 1145-1146)

### the household buyers (lines 1147-1865)

| line | len | member | says |
|---:|---:|---|---|
| 1150 | 1 | **type** `record Group(Key tenancy, double seekers)` | A tenancy group of a searching cell: the class its households rent in (null: they have no home of their own) and how many of them look to buy this month. |
| 1153 | 1 | **type** `record Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> groups)` | A renting cell's search as the books read it: its demand row (the renters' own), its mean household, its cars per household and its groups. |
| 1156 | 6 | `static HousingChoice.Demand demandOf(Household c, double count, double budget)` | The demand row of a cell's households as Game.clearTypedHousing builds it for the renters' clearing: the same size, children, stage and tier. |
| 1178 | 37 | `List<Search> searches(Game game)` | The cells that look to buy this month, read from the books. |
| 1220 | 9 | `private static Map<String, List<HousingChoice.Lease>> leasesByCell(List<HousingChoice.Lease> leases)` | The leases by the cell they are of, in the book's order: a lease of cell "a#b" (an owner row of "a") is of "a#b" and of "a", as the test `cell equals the lease's or the lease's starts with the cell and '#'` reads it, ... |
| 1231 | 6 | `private static HousingChoice.Offer doorOf(Info i, double count)` | A class's door as a buyer weighs it: the dwelling's own figures, at the class's rental ask (the renters' own offer for it), `count` of them. |
| 1239 | 6 | `private Charge chargeOf(Key key, Map<Key, Charge> live)` | What a home of a class costs its owner a month: the struck charges, or the live ones before any were struck. |
| 1247 | 4 | **type** `private static final class Plan` | What a group can buy: per region of its cell, its share of the group and the offers it would take, best first, with the down payment tier each is bought at. |
| 1257 | 10 | **type** `private static final class Offering` | What the kernel sees of the month's listings: listings of one class at one price and one occupancy are ONE offering (their carry is the class's one), its supply their sum, so a month of many cohorts' listings is as fe... |
| 1265 | 1 | `Offering(Key key, double price, boolean occupied)` _(in HomeMarket.Offering)_ |  |
| 1268 | 1 | **type** `private record OfferingKey(Key key, double price, boolean occupied)` |  |
| 1270 | 1 | **type** `private record Bought(int listing, String cell, int tier)` |  |
| 1279 | 58 | `private Plan plan(Search s, int own, Offering[] offs, Map<Key, Info> infos, Map<Key, Charge> live, Parking parking, double rate)` | The offers a group of a cell weighs: the suitable offerings it could ever afford, the best scored MAX_CONSIDERED of them and always the cheapest, each at its price and carry, and the regions of the cell's households t... |
| 1352 | 3 | `List<Purchase> search(Game game, List<Listing> listings, List<Search> searches)` | The households' asks for the month's listings, from the searches given: listings of one class, price and occupancy are one offer (Offering); per group of a cell (the groups that look at the same homes are one: a tenan... |
| 1357 | 83 | `List<Purchase> search(MonthContext m, List<Listing> listings, List<Search> searches)` | ...the same with the month's class facts given (struck once). |
| 1454 | 3 | `List<Purchase> householdBuyers(Game game, List<Listing> listings)` | Step d's households: what the renting cells ask to buy of the month's listings (an index into them, the cell, the down payment tier, how many homes), as search() of searches() works it out. |
| 1459 | 3 | `List<Purchase> householdBuyers(MonthContext m, List<Listing> listings)` | ...the same with the month's class facts given (struck once). |
| 1468 | 13 | `public void month(Game game)` | One month of the market, steps a to h of the notes' "The month" 2 in order. |
| 1483 | 1 | `List<Listing> list(Game game, Map<Key, Info> infos)` | Step c: lists Real Estate's homes above V_L at the pace and every cohort's at its asking price. |
| 1486 | 3 | `private static void setListed(HousingInventory inv, Key key, Owner owner, double vacant, double occupied)` | Sets what an owner lists of a class in the inventory, when it is not what the inventory already lists. |
| 1495 | 41 | `List<Listing> list(MonthContext m)` | ...from the month's facts. |
| 1542 | 6 | `void closePurchases(Game game, List<Listing> listings, Map<Key, Info> infos, List<Purchase> asks)` | Steps d and e, closing one ask at a time through close(), the primitive: what the households ask, rationed pro rata first to what each listing has, then to what the bank can lend (the insured and the uninsured togethe... |
| 1550 | 4 | `void closeMonth(MonthContext m, List<Listing> listings, List<Purchase> asks)` | Steps d and e as the month runs them: the same rationing, the closings applied in aggregate (closeBatch). |
| 1560 | 51 | `double[] ration(MonthContext m, List<Listing> listings, List<Purchase> asks)` | What each ask may close: the asks pro rata to what its listing has left, then the loans to the bank's room, one pool for both kinds, then Real Estate's sales to what it can fund of the debt they release (the spare cas... |
| 1612 | 4 | `private static double loanOf(Listing l, int tier, double q)` |  |
| 1618 | 1 | **type** `private record Terms(double gross, double down, boolean insured, double loan, double premium, double tax, d...` | What a household closing moves: the price, the down payment's share, the financed loan and its premium, the closing tax and the cash the buyers put down. |
| 1620 | 5 | `private static Terms terms(double price, int tier, double q)` |  |
| 1627 | 5 | **type** `private static final class CellLeft` | What a buying cell can still pay and how many of its households can still own a home, while a month's closings are decided. |
| 1630 | 1 | `CellLeft(Household c)` _(in HomeMarket.CellLeft)_ |  |
| 1634 | 25 | **type** `private static final class ReBooks` | Real Estate's books while a month's sales to households are decided: what close() would read of them before each closing, kept as each sale would leave them. |
| 1636 | 9 | `ReBooks(MonthContext m, double collateral)` _(in HomeMarket.ReBooks)_ |  |
| 1645 | 1 | `double spare()` _(in HomeMarket.ReBooks)_ |  |
| 1647 | 3 | `double released(Info i, double homes)` _(in HomeMarket.ReBooks)_ | What a sale of homes of a class releases of the mortgages (as released() reads it). |
| 1651 | 7 | `void sold(Info i, double q, double gross, double released)` _(in HomeMarket.ReBooks)_ | The books after a sale of q homes of a class for gross that released `released`: the price in, the mortgages prepaid out, the titles' capital and the carry gone. |
| 1660 | 1 | **type** `private record GroupKey(String cell, Key key, boolean insured)` |  |
| 1662 | 1 | **type** `private record TitleKey(Key key, Owner from, boolean occupied)` |  |
| 1675 | 152 | `double[] closeBatch(MonthContext m, List<Listing> listings, List<Purchase> asks, double[] q)` | The month's household closings in AGGREGATE, which agree with closing the asks one by one through close() to the cent. |
| 1829 | 1 | `void realEstateBuys(Game game, List<Listing> listings, Map<Key, Info> infos)` | Step f: Real Estate buys, cheapest first, the cohorts' lots priced under V_L, with the cash it can spare, and none of its own. |
| 1831 | 15 | `void realEstateBuys(MonthContext m, List<Listing> listings)` |  |
| 1848 | 1 | `void strikeTrades(Game game, Map<Key, Info> infos)` | Step g: each class's trade (the price, count and value of the month's closings, or a stale month with its last price kept), then its quote leans toward demand, a lag at a time. |
| 1850 | 15 | `void strikeTrades(MonthContext m)` |  |

### the save (lines 1866-1944)

| line | len | member | says |
|---:|---:|---|---|
| 1868 | 9 | `public Snapshot snapshot()` |  |
| 1879 | 3 | `private static void finite(double v, String what)` | ...a figure of the save: a number, and not less than nothing past what a subtraction of two equal sums leaves (DUST), which is no reason to lose a city. |
| 1884 | 44 | `public void restore(Snapshot s)` | Validates the whole snapshot before replacing anything: a figure not finite or negative, a repeated key, a share past 1 or a row of nothing is refused. |
| 1930 | 3 | `public void reset()` | A new city has sold no home. |
| 1935 | 9 | `public void redenominate(double scale)` | The quotes, charges, cohorts' money, accounts and the month's flows are money; the counts are not. |

