# HomeMarket.java - 1,738 lines · 130 methods · 26 constants · model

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

**Uses:** [Game](Game.md) (36), [HomeLoan](HomeLoan.md) (36), [HousingInventory](HousingInventory.md) (21), [HousingChoice](HousingChoice.md) (17), [RealEstate](RealEstate.md) (10), [EconomyManager](EconomyManager.md) (9), [HouseholdBalance](HouseholdBalance.md) (7), [HousingForms](HousingForms.md) (6), [Parking](Parking.md) (6), [Household](Household.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (4), [Bank](Bank.md) (4), [HousingMarket](HousingMarket.md) (4), [BusinessDebtManager](BusinessDebtManager.md) (4), [HousingRecipe](HousingRecipe.md) (3), [BuildingManager](BuildingManager.md) (2), [WorkingHousehold](WorkingHousehold.md) (2), [AdultStage](AdultStage.md) (2), [TreasuryLine](TreasuryLine.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1), [RetiredHousehold](RetiredHousehold.md) (1), [CellSpread](CellSpread.md) (1)

**Used by (7):** [DataSave](DataSave.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdBalance](HouseholdBalance.md), [MoneyAudit](MoneyAudit.md), [ParkingCheck](ParkingCheck.md), [RealEstate](RealEstate.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 39 | the dials |
| 89 | the names |
| 306 | the state |
| 321 | the reads |
| 371 | the class facts |
| 424 | the unit charges |
| 537 | the common accounts |
| 611 | the lender's value, the quote and the listing pace |
| 721 | the cohorts |
| 780 | the closing |
| 960 | the month |
| 962 | the household buyers |
| 1661 | the save |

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
| 102 | `HomeMarket.SELLERS` | `{ "Real Estate", "estate", "outbound", "default" }` |  |
| 303 | `HomeMarket.Closed.NONE` | `new Closed(0, 0, 0, 0, 0, 0, 0, 0)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 106 | `public int recipe` |  |
| 107 | `public String dwelling` |  |
| 109 | `public double quote, lastTrade, tradeQuantity, tradeValue` | The ordinary price per home, last trade's price and the month's trade (a count and a value), and the months since a trade. |
| 110 | `public int stale` |  |
| 112 | `public double listedVacant, listedOccupied` | What Real Estate listed this month, vacant and with a tenant. |
| 114 | `public double tax, fee, ownerCost, heat` | The charges per home struck at the month's end for the next settlement. |
| 115 | `transient double monthHomes, monthValue, wanted, offered` |  |
| 129 | `public Kind kind` |  |
| 130 | `public String cell` |  |
| 131 | `public int recipe` |  |
| 132 | `public String dwelling` |  |
| 133 | `public boolean insured` |  |
| 134 | `public double homes, basis, balance, rateWeight, monthsWeight, owedLoan, owedFee, owedTax, owedCost` |  |
| 135 | `public int age` |  |
| 163 | `public int recipe` |  |
| 164 | `public double share, cash, callDue, due, received, paid, drawn` |  |
| 179 | `public List<ClassRow> classes` |  |
| 180 | `public List<Cohort> cohorts` |  |
| 181 | `public List<Account> accounts` |  |
| 182 | `public Map<String, Double> flows` |  |
| 183 | `public boolean struck` |  |
| 188 | `Key key` |  |
| 189 | `BuildingsTemplate t` |  |
| 190 | `HousingInventory.Stock stock` |  |
| 191 | `EconomyManager.CarryParts p` |  |
| 192 | `double phi, w, capital, ask, full` |  |
| 193 | `boolean common` |  |
| 205 | `Cohort cohort` |  |
| 206 | `final List<Cohort> cohorts` |  |
| 207 | `final Kind kind` |  |
| 208 | `final Key key` |  |
| 209 | `final boolean occupied` |  |
| 210 | `double left` |  |
| 211 | `final double price` |  |
| 238 | `double homes` |  |
| 239 | `final double[] owned` |  |
| 258 | `final Game game` |  |
| 259 | `final Map<Key, Info> infos` |  |
| 260 | `final Map<Key, Held> held` |  |
| 261 | `private final double[] rates` |  |
| 262 | `private double move` |  |
| 308 | `private final Map<Key, ClassRow> classes` |  |
| 309 | `private final Map<CohortKey, Cohort> cohorts` |  |
| 310 | `private final Map<Integer, Account> accounts` |  |
| 311 | `private Map<String, Double> flows` |  |
| 312 | `private boolean struck` |  |
| 314 | `private boolean householdBuying` | Whether the households buy: off, the market still strikes its charges and runs its cohorts but no household closes (a fixture about something else, as ParkingCheck's; not saved). |
| 316 | `static boolean startsBuying` | Whether a market made now starts with the households buying: a harness whose village must see no owner in its first months sets it false while the village is built and restores it (the game never does; not saved). |
| 887 | `double tax, interest, principal, costs, lossInsured, lossUninsured, lossOther, gain, outbound` |  |
| 888 | `final Map<Integer, Double> fees` |  |
| 889 | `final Map<String, Double> heirs` |  |
| 890 | `final Set<Cohort> settled` |  |
| 891 | `int calls` |  |
| 1063 | `final List<Double> mass` |  |
| 1064 | `final List<int[]> choices` |  |
| 1073 | `final Key key` |  |
| 1074 | `final double price` |  |
| 1075 | `final boolean occupied` |  |
| 1076 | `boolean ownable` |  |
| 1077 | `double supply` |  |
| 1078 | `final List<Integer> listings` |  |
| 1079 | `HousingChoice.Offer door` |  |
| 1088 | `int mostRequests, mostRegions, mostOffers, mostSuitable` | The largest figures a search has met, for the harnesses to print (not saved, not part of the model): the requests of one search, and of one group the regions, the offers kept and the offers that were suitable. |
| 1091 | `int lastSettlements, lastCohortsSettled, lastTitleMoves, lastPositions, lastClosed` | What the last aggregate closing did, for the harnesses to count (not saved, not part of the model): the cohort settlements it made, the cohorts they were of, the title moves, the positions added and the asks it closed. |
| 1430 | `final double households` |  |
| 1431 | `double cash, owners` |  |
| 1437 | `double cash, outgoings, principal, mortgage, capacity` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 1702 | **type** `public final class HomeMarket` | The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a defaulter) list each month, at what price, to whom it closes, and who is paid what when it does. |

### the dials (lines 39-88)

### the names (lines 89-305)

| line | len | member | says |
|---:|---:|---|---|
| 92 | 1 | **type** `public enum Kind` | Who is selling: the three cohorts that must sell (a home is Real Estate's to list by its own pace, so it is no cohort). |
| 105 | 21 | **type** `public static final class ClassRow` | One class's saved figures and the charges struck for it: public fields so Gson saves them as they stand. |
| 116 | 1 | `public ClassRow()` _(in HomeMarket.ClassRow)_ |  |
| 117 | 1 | `Key key()` _(in HomeMarket.ClassRow)_ |  |
| 118 | 7 | `ClassRow copy()` _(in HomeMarket.ClassRow)_ |  |
| 128 | 27 | **type** `public static final class Cohort` | Homes that must be sold, summed by kind, source cell, class and whether the loan is insured: the position's fields as totals, and the months waited. |
| 136 | 1 | `public Cohort()` _(in HomeMarket.Cohort)_ |  |
| 137 | 1 | `Key key()` _(in HomeMarket.Cohort)_ |  |
| 138 | 1 | `Owner owner()` _(in HomeMarket.Cohort)_ |  |
| 139 | 7 | `Cohort copy()` _(in HomeMarket.Cohort)_ |  |
| 147 | 4 | `void scale(double f)` _(in HomeMarket.Cohort)_ | Every total times f: the share of the row that a sale takes is f, what stays is 1 - f. |
| 151 | 3 | `void money(double s)` _(in HomeMarket.Cohort)_ |  |
| 156 | 1 | **type** `private record CohortKey(Kind kind, String cell, int recipe, String dwelling, boolean insured)` |  |
| 162 | 11 | **type** `public static final class Account` | One common recipe's account: the share of the recipe's weight the non-Real-Estate titles hold, the cash it holds, what it still owes Real Estate (callDue), and the month's due, fees received, paid to Real Estate and d... |
| 165 | 1 | `public Account()` _(in HomeMarket.Account)_ |  |
| 166 | 6 | `Account copy()` _(in HomeMarket.Account)_ |  |
| 175 | 1 | **type** `public record Charge(double tax, double fee, double ownerCost, double heat)` | What a home of a class costs its owner a month: the tax, the common fee, the private costs and the heat counted in GDS. |
| 178 | 7 | **type** `public static final class Snapshot` | The saved state: every figure the model keeps, nothing per home, building, mortgage or person. |
| 187 | 11 | **type** `static final class Info` | A class's facts for the month, struck from the economy and the inventory: nothing here is saved. |
| 194 | 1 | `double opCarry()` _(in HomeMarket.Info)_ |  |
| 195 | 1 | `double book()` _(in HomeMarket.Info)_ |  |
| 196 | 1 | `double capacityPerHome()` _(in HomeMarket.Info)_ |  |
| 204 | 23 | **type** `static final class Listing` | Homes for sale this month, ONE LOT: the homes of a class a seller kind lists at one price (Real Estate's vacant, Real Estate's with a tenant, or the estates', the leavers' or the defaulters' cohorts of one asking age)... |
| 212 | 3 | `Listing(Cohort cohort, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 215 | 4 | `private Listing(Kind kind, List<Cohort> cohorts, Key key, boolean occupied, double left, double price)` _(in HomeMarket.Listing)_ |  |
| 220 | 1 | `static Listing lot(Kind kind, Key key, double price)` _(in HomeMarket.Listing)_ | A lot of a seller kind's cohorts (filled by list()). |
| 222 | 1 | `void add(Cohort c)` _(in HomeMarket.Listing)_ | Puts a cohort in the lot: its homes are for sale in it. |
| 223 | 1 | `Owner from()` _(in HomeMarket.Listing)_ |  |
| 225 | 1 | `double homes()` _(in HomeMarket.Listing)_ | What the lot's cohorts hold in all: what they can sell (0 for Real Estate's). |
| 229 | 1 | `static int askAge(int age)` | What a cohort's ask is struck at of the quote: its age rounded down to a step of COHORT_AGE_STEP months, none over COHORT_AGE_CAP. |
| 232 | 1 | `static double askShare(int age)` | What a cohort of an age asks, of the quote. |
| 234 | 1 | **type** `private record LotKey(Key key, Kind kind, int step)` |  |
| 237 | 13 | **type** `static final class Held` | One class's titles as the closings read them: the inventory's owned and occupied by owner, Real Estate's owned being what the others leave of the homes. |
| 240 | 6 | `double owned(Owner o)` _(in HomeMarket.Held)_ |  |
| 246 | 1 | `double occupied(Owner o)` _(in HomeMarket.Held)_ |  |
| 247 | 1 | `double vacant(Owner o)` _(in HomeMarket.Held)_ |  |
| 248 | 1 | `Held copy()` _(in HomeMarket.Held)_ |  |
| 257 | 40 | **type** `static final class MonthContext` | The month's facts, struck ONCE in month() and passed down: the class infos, the inventory's titles by class and owner (Held) and what the bank's rates and rooms were. |
| 263 | 4 | `MonthContext(Game game, Map<Key, Info> infos)` _(in HomeMarket.MonthContext)_ |  |
| 268 | 10 | `void resync()` _(in HomeMarket.MonthContext)_ | Reads every class's titles from the inventory again, in one pass over its holdings. |
| 279 | 5 | `double rate(boolean insured)` _(in HomeMarket.MonthContext)_ | The rate a closing is struck at, insured or not. |
| 285 | 4 | `double rateMove()` _(in HomeMarket.MonthContext)_ | The move in the insured rate from its neutral value. |
| 290 | 5 | `double room(boolean insured)` _(in HomeMarket.MonthContext)_ | What the bank can lend on home mortgages, insured or not. |
| 295 | 1 | `Held held(Key key)` _(in HomeMarket.MonthContext)_ |  |
| 299 | 1 | **type** `record Purchase(int listing, String cell, int tier, double quantity)` | What the household buyers ask for: so many homes of a listing (an index into the month's listings) for a cell at a down payment tier. |
| 302 | 3 | **type** `public record Closed(double homes, double value, double loan, double premium, double tax, double down, doub...` | What one closing moved; homes 0 is a refusal that changed nothing. |

### the state (lines 306-320)

| line | len | member | says |
|---:|---:|---|---|
| 319 | 1 | `void setHouseholdBuying(boolean on)` | Sets whether the households buy homes (default true). |

### the reads (lines 321-370)

| line | len | member | says |
|---:|---:|---|---|
| 323 | 1 | `public ClassRow classRow(Key key)` |  |
| 324 | 1 | `public double quote(Key key)` |  |
| 326 | 5 | `public double cohortLoans(boolean insured)` | What is still owed on the homes the seller cohorts hold, insured or not: the bank's, until each is sold (Game.refreshBank() reads it beside the households' own). |
| 332 | 1 | `public List<Cohort> cohorts()` |  |
| 333 | 1 | `public Account account(int recipe)` |  |
| 334 | 1 | `public List<Account> accounts()` |  |
| 336 | 1 | `public double accountCash()` | What the common accounts hold: money on deposit that is nobody's till, for the audit's pools. |
| 337 | 1 | `public Charge charge(Key key)` |  |
| 339 | 1 | `public double flow(String name)` | The month's flow by name (the constants above, "homes <seller>" and "value <seller>"): 0 for a line nothing crossed. |
| 340 | 1 | `public Map<String, Double> flows()` |  |
| 342 | 1 | `public double closedHomes(int seller)` | Homes closed this month by a seller (0 Real Estate, 1 estate, 2 outbound, 3 default), and their value. |
| 343 | 1 | `public double closedValue(int seller)` |  |
| 345 | 1 | `public double homesSoldCash()` | What households paid Real Estate for the homes it sold them this month: its till's cash in, the books' "Homes sold". |
| 347 | 1 | `public double homesBoughtCash()` | What Real Estate paid the sellers who must (estates, leavers, defaulters) for the homes it bought from them this month: its till's cash out, the books' "Homes bought". |
| 349 | 1 | `public double paidToTreasury()` | What crossed to the treasury this month: the closing tax, the premiums and a forced sale's tax. |
| 351 | 1 | `public double insuranceClaimed()` | What the treasury paid the bank for insured losses. |
| 353 | 1 | `public double leftTheCity()` | What left the city with an outbound or abroad-defaulted seller. |
| 359 | 5 | `public void creditInterest(double interest)` | What the bank paid the common accounts on their deposits this month (HO1, as Parking.creditInterest() does the parking pools'): shared pro rata to their cash, into their cash. |
| 365 | 3 | `private void add(String name, double amount)` |  |
| 369 | 1 | `private static int sellerOf(Cohort c)` |  |

### the class facts (lines 371-423)

| line | len | member | says |
|---:|---:|---|---|
| 374 | 3 | `public double rate(Game game, boolean insured)` | The rate a closing is struck at: the bank's rate for a home mortgage at the policy rate, insured or not. |
| 379 | 5 | `private double rateMove(Game game)` | The move in the insured rate from its neutral value: what the cap rate passes (PASS) into a home's lender value. |
| 385 | 30 | `Map<Key, Info> infos(Game game)` |  |
| 416 | 7 | `private ClassRow row(Info i)` |  |

### the unit charges (lines 424-536)

| line | len | member | says |
|---:|---:|---|---|
| 427 | 3 | `private static double baseFee(Info i)` | The base of a home's common fee, a month: its weight's share of the building's budget, the roof's share of the repairs and the staff, power and water. |
| 432 | 9 | `private double ownersWeight(HousingInventory inv, int recipe)` | The owners' weight on a recipe, in structures: the homes the others hold times each home's share of one structure, whoever the other is. |
| 446 | 10 | `public double commonShare(Game game, int recipe)` | The share of a COMMON recipe (more than one home to a structure) the non-Real-Estate titles hold, by fixed weights, Real Estate's unsold homes in the denominator: 0 for a freehold recipe, a recipe with no structure, o... |
| 463 | 15 | `public double heldElsewhere(Game game, BuildingsTemplate t)` | The share of a residential template's finished homes (their whole capital, structure and land) that Real Estate no longer owns: (1 - phi) x the non-Real-Estate titles' weight over the structures' whole weight, read li... |
| 480 | 6 | `private double dueOf(Map<Key, Info> infos, HousingInventory inv, int recipe)` | What the owners of a recipe owe the common account this month for the homes' common budget: s x the budget. |
| 488 | 6 | `private double billed(Game game, int recipe, double due)` | What the account asks its owners for this month: its due and what it still owes, less its cash and the parking surplus, never less than nothing. |
| 501 | 1 | `public Map<Key, Charge> unitCharges(Game game)` | The charges per home of each class for the next settlement. |
| 503 | 22 | `Map<Key, Charge> unitCharges(Game game, Map<Key, Info> infos)` |  |
| 527 | 1 | `void strikeCharges(Game game)` | Strikes the charges into the class rows: step h of the month. |
| 529 | 7 | `void strikeCharges(Game game, Map<Key, Info> infos)` |  |

### the common accounts (lines 537-610)

| line | len | member | says |
|---:|---:|---|---|
| 539 | 5 | `private Account account(int recipe, boolean create)` |  |
| 549 | 1 | `void refreshShare(Game game, int recipe)` | Sets a common recipe's account share and the parking facility's common share to what the titles now hold, up or down. |
| 552 | 1 | `void refreshShare(MonthContext m, int recipe)` | ...the same, from the month's titles (MonthContext), which the caller has read again after the last title moved. |
| 555 | 11 | `double commonShare(MonthContext m, int recipe)` | commonShare(game, recipe) from the month's titles: the same sum, over the context's classes. |
| 567 | 6 | `private void setShare(Game game, int recipe, double s)` |  |
| 581 | 29 | `public double settleCommon(Game game, Map<Integer, Double> fees)` | The common accounts' settlement, once a month at the household settlement: each account takes the fees its owners paid (fees, by recipe), owes Real Estate its due (s x the homes' common budget) and what it still owed,... |

### the lender's value, the quote and the listing pace (lines 611-720)

| line | len | member | says |
|---:|---:|---|---|
| 614 | 3 | `static double normalAsk(Info i)` | The rent a class asks when it is in balance: the landlords' yield on its capital, or what it must ask to carry itself and clear the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). |
| 624 | 4 | `private double capRate(double rateMove, Info i)` | The cap rate a class's lender value is struck at: the yield its NORMAL net rent makes on its capital (never under MIN_CAP), plus PASS of the lender's rate move from neutral, and never under MIN_CAP in all. |
| 629 | 4 | `private double vL(Info i, double occupancy, double rateMove)` |  |
| 635 | 5 | `private double vL(MonthContext m, Info i)` | V_L of a class from the month's titles and rates. |
| 642 | 7 | `public double vL(Game game, Key key)` | What a landlord who must borrow at the lender's rate would pay for one home of the class: 12 x NOI / cap rate, 0 where the home earns nothing. |
| 651 | 4 | `public double capRate(Game game, Key key)` | The cap rate (MIN_CAP at the least) V_L is struck at. |
| 660 | 3 | `static double pressure(double wanted, double offered, double homes)` | How far the month's funded demand and its asks are apart, -1 to 1: their gap over the larger of them, but never over less than a month's turnover of the class (SELL_PACE of its homes), so a few estates waiting in a cl... |
| 669 | 4 | `static double leans(double quote, double vL, double x)` | What the quote leans toward: the pressure's EPS over itself, and the lender's value where the quote is under it and no pressure says otherwise. |
| 675 | 5 | `static double pace(double quote, double vL)` | The share of its stock of a class Real Estate lists in a month: nothing at or under V_L, the whole SELL_PACE at SELL_GAP over it. |
| 682 | 6 | `double spareCash(Game game, Map<Key, Info> infos)` | Real Estate's cash above SPARE_MONTHS of what its own homes cost to operate. |
| 690 | 5 | `double spareCash(MonthContext m)` | ...the same, from the month's titles. |
| 696 | 4 | `private static double spare(Game game, double outgoings)` |  |
| 702 | 7 | `private double released(Game game, Info i, double homes)` | What the sale of homes releases of Real Estate's mortgages: the sold places' share of its debt by places, no more than its mortgages owe. |
| 714 | 6 | `double maxRealEstateSale(Game game, Map<Key, Info> infos, Key key, double price, double spare)` | The most homes of a class Real Estate can sell at a price: the sale must repay the mortgages it releases, from its proceeds and its spare cash, so a home that releases more debt than it fetches costs the gap out of th... |

### the cohorts (lines 721-779)

| line | len | member | says |
|---:|---:|---|---|
| 724 | 5 | `void intake(Game game, HouseholdBalance balance)` | Takes in the homes the month's estates, leavers and defaults left (HouseholdBalance's captures): step a. |
| 735 | 30 | `void takeIn(Game game, List<HomeFlow> in, Kind kind)` | Makes the flows' homes a cohort of the kind (coalesced by kind, source cell, class and insurance: a row is never made for a count) and moves their titles from the households to the estate or the outbound owner, vacated. |
| 767 | 12 | `void accrue()` | Each cohort owes a month more: the interest on its balance, and the charges on its homes, all of it owed to be paid from the sale; and is a month older. |

### the closing (lines 780-959)

| line | len | member | says |
|---:|---:|---|---|
| 792 | 3 | `Closed close(Game game, Listing l, double q, String buyerCell, int tier)` | ONE closing, for every sale: homes of a listing, sold to a household cell at a down payment tier (buyerCell, tier) or, for a cohort's listing, bought by Real Estate (buyerCell null). |
| 797 | 87 | `Closed close(MonthContext m, Listing l, double q, String buyerCell, int tier)` | ...the same with the month's class facts given (struck once); it reads the inventory itself, so the context's titles are read again by the caller. |
| 886 | 7 | **type** `private static final class Posting` | What cohorts' sales pay out and book, summed over a closing's sales (or a month's), and posted once: post(). |
| 895 | 8 | `private void sellLot(HouseholdBalance balance, Listing l, double q, double gross, Posting p)` | A lot's sale of q homes for gross: each of its cohorts sells its share (its homes over the lot's) and is settled with it. |
| 905 | 25 | `private void settle(HouseholdBalance balance, Cohort c, double q, double gross, Posting p)` | A cohort's sale of q homes for gross: the claims on those homes' share of the row paid in priority from the proceeds, the shortfall on the loan, the net to its beneficiary (posted by post()). |
| 932 | 27 | `private void post(Game game, Posting p)` | Pays what the sales settled owe and are owed, once each: the treasury its tax, the bank its loans, the accounts their fees, Real Estate its costs, the insured and uninsured losses, and the nets. |

### the month (lines 960-961)

### the household buyers (lines 962-1660)

| line | len | member | says |
|---:|---:|---|---|
| 965 | 1 | **type** `record Group(Key tenancy, double seekers)` | A tenancy group of a searching cell: the class its households rent in (null: they have no home of their own) and how many of them look to buy this month. |
| 968 | 1 | **type** `record Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> groups)` | A renting cell's search as the books read it: its demand row (the renters' own), its mean household, its cars per household and its groups. |
| 971 | 6 | `static HousingChoice.Demand demandOf(Household c, double count, double budget)` | The demand row of a cell's households as Game.clearTypedHousing builds it for the renters' clearing: the same size, children, stage and tier. |
| 993 | 37 | `List<Search> searches(Game game)` | The cells that look to buy this month, read from the books. |
| 1035 | 9 | `private static Map<String, List<HousingChoice.Lease>> leasesByCell(List<HousingChoice.Lease> leases)` | The leases by the cell they are of, in the book's order: a lease of cell "a#b" (an owner row of "a") is of "a#b" and of "a", as the test `cell equals the lease's or the lease's starts with the cell and '#'` reads it, ... |
| 1046 | 6 | `private static HousingChoice.Offer doorOf(Info i, double count)` | A class's door as a buyer weighs it: the dwelling's own figures, at the class's rental ask (the renters' own offer for it), `count` of them. |
| 1054 | 6 | `private Charge chargeOf(Key key, Map<Key, Charge> live)` | What a home of a class costs its owner a month: the struck charges, or the live ones before any were struck. |
| 1062 | 4 | **type** `private static final class Plan` | What a group can buy: per region of its cell, its share of the group and the offers it would take, best first, with the down payment tier each is bought at. |
| 1072 | 10 | **type** `private static final class Offering` | What the kernel sees of the month's listings: listings of one class at one price and one occupancy are ONE offering (their carry is the class's one), its supply their sum, so a month of many cohorts' listings is as fe... |
| 1080 | 1 | `Offering(Key key, double price, boolean occupied)` _(in HomeMarket.Offering)_ |  |
| 1083 | 1 | **type** `private record OfferingKey(Key key, double price, boolean occupied)` |  |
| 1085 | 1 | **type** `private record Bought(int listing, String cell, int tier)` |  |
| 1094 | 58 | `private Plan plan(Search s, int own, Offering[] offs, Map<Key, Info> infos, Map<Key, Charge> live, Parking parking, double rate)` | The offers a group of a cell weighs: the suitable offerings it could ever afford, the best scored MAX_CONSIDERED of them and always the cheapest, each at its price and carry, and the regions of the cell's households t... |
| 1167 | 3 | `List<Purchase> search(Game game, List<Listing> listings, List<Search> searches)` | The households' asks for the month's listings, from the searches given: listings of one class, price and occupancy are one offer (Offering); per group of a cell (the groups that look at the same homes are one: a tenan... |
| 1172 | 83 | `List<Purchase> search(MonthContext m, List<Listing> listings, List<Search> searches)` | ...the same with the month's class facts given (struck once). |
| 1269 | 3 | `List<Purchase> householdBuyers(Game game, List<Listing> listings)` | Step d's households: what the renting cells ask to buy of the month's listings (an index into them, the cell, the down payment tier, how many homes), as search() of searches() works it out. |
| 1274 | 3 | `List<Purchase> householdBuyers(MonthContext m, List<Listing> listings)` | ...the same with the month's class facts given (struck once). |
| 1283 | 12 | `public void month(Game game)` | One month of the market, steps a to h of the notes' "The month" 2 in order. |
| 1297 | 1 | `List<Listing> list(Game game, Map<Key, Info> infos)` | Step c: lists Real Estate's homes above V_L at the pace and every cohort's at its asking price. |
| 1300 | 3 | `private static void setListed(HousingInventory inv, Key key, Owner owner, double vacant, double occupied)` | Sets what an owner lists of a class in the inventory, when it is not what the inventory already lists. |
| 1309 | 41 | `List<Listing> list(MonthContext m)` | ...from the month's facts. |
| 1356 | 5 | `void closePurchases(Game game, List<Listing> listings, Map<Key, Info> infos, List<Purchase> asks)` | Steps d and e, closing one ask at a time through close(), the primitive: what the households ask, rationed pro rata first to what each listing has, then to what the bank can lend (insured and uninsured apart), then to... |
| 1363 | 3 | `void closeMonth(MonthContext m, List<Listing> listings, List<Purchase> asks)` | Steps d and e as the month runs them: the same rationing, the closings applied in aggregate (closeBatch). |
| 1372 | 41 | `double[] ration(MonthContext m, List<Listing> listings, List<Purchase> asks)` | What each ask may close: the asks pro rata to what its listing has left, then each insurance class's loans to the bank's room, then Real Estate's sales to what it can fund of the debt they release (the spare cash, a s... |
| 1414 | 4 | `private static double loanOf(Listing l, int tier, double q)` |  |
| 1420 | 1 | **type** `private record Terms(double gross, double down, boolean insured, double loan, double premium, double tax, d...` | What a household closing moves: the price, the down payment's share, the financed loan and its premium, the closing tax and the cash the buyers put down. |
| 1422 | 5 | `private static Terms terms(double price, int tier, double q)` |  |
| 1429 | 5 | **type** `private static final class CellLeft` | What a buying cell can still pay and how many of its households can still own a home, while a month's closings are decided. |
| 1432 | 1 | `CellLeft(Household c)` _(in HomeMarket.CellLeft)_ |  |
| 1436 | 24 | **type** `private static final class ReBooks` | Real Estate's books while a month's sales to households are decided: what close() would read of them before each closing, kept as each sale would leave them. |
| 1438 | 8 | `ReBooks(MonthContext m)` _(in HomeMarket.ReBooks)_ |  |
| 1446 | 1 | `double spare()` _(in HomeMarket.ReBooks)_ |  |
| 1448 | 3 | `double released(Info i, double homes)` _(in HomeMarket.ReBooks)_ | What a sale of homes of a class releases of the mortgages (as released() reads it). |
| 1452 | 7 | `void sold(Info i, double q, double gross, double released)` _(in HomeMarket.ReBooks)_ | The books after a sale of q homes of a class for gross that released `released`: the price in, the mortgages prepaid out, the places and the carry gone. |
| 1461 | 1 | **type** `private record GroupKey(String cell, Key key, boolean insured)` |  |
| 1463 | 1 | **type** `private record TitleKey(Key key, Owner from, boolean occupied)` |  |
| 1476 | 147 | `double[] closeBatch(MonthContext m, List<Listing> listings, List<Purchase> asks, double[] q)` | The month's household closings in AGGREGATE, which agree with closing the asks one by one through close() to the cent. |
| 1625 | 1 | `void realEstateBuys(Game game, List<Listing> listings, Map<Key, Info> infos)` | Step f: Real Estate buys, cheapest first, the cohorts' lots priced under V_L, with the cash it can spare, and none of its own. |
| 1627 | 14 | `void realEstateBuys(MonthContext m, List<Listing> listings)` |  |
| 1643 | 1 | `void strikeTrades(Game game, Map<Key, Info> infos)` | Step g: each class's trade (the price, count and value of the month's closings, or a stale month with its last price kept), then its quote leans toward demand, a lag at a time. |
| 1645 | 15 | `void strikeTrades(MonthContext m)` |  |

### the save (lines 1661-1738)

| line | len | member | says |
|---:|---:|---|---|
| 1663 | 9 | `public Snapshot snapshot()` |  |
| 1674 | 3 | `private static void finite(double v, String what)` | ...a figure of the save: a number, and not less than nothing past what a subtraction of two equal sums leaves (DUST), which is no reason to lose a city. |
| 1679 | 43 | `public void restore(Snapshot s)` | Validates the whole snapshot before replacing anything: a figure not finite or negative, a repeated key, a share past 1 or a row of nothing is refused. |
| 1724 | 3 | `public void reset()` | A new city has sold no home. |
| 1729 | 9 | `public void redenominate(double scale)` | The quotes, charges, cohorts' money, accounts and the month's flows are money; the counts are not. |

