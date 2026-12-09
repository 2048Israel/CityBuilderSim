# HousingMarket.java - 1,247 lines · 94 methods · 1 constants · model

`ham/citybuildersim/HousingMarket.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> One monthly residential quote and clearing, with saved class prices and actual leases.
> WHY (RES3): pooled rents attributed a cheap flat's demand to a vacant premium
> home. Quotes are asks; only occupied assignments create rental receipts.

**Uses:** [HousingChoice](HousingChoice.md) (203), [FamilyModel](FamilyModel.md) (50), [HousingInventory](HousingInventory.md) (43), [Game](Game.md) (17), [HouseholdBalance](HouseholdBalance.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (9), [PayTier](PayTier.md) (7), [Household](Household.md) (7), [RealEstate](RealEstate.md) (7), [WorkingHousehold](WorkingHousehold.md) (6), [HousingForms](HousingForms.md) (6), [HousingRecipe](HousingRecipe.md) (5), [JobType](JobType.md) (4), [FamilyStructure](FamilyStructure.md) (4), [AgeBand](AgeBand.md) (3), [MoneyAudit](MoneyAudit.md) (3), [Parking](Parking.md) (1), [Sectors](Sectors.md) (1), [StudentHousehold](StudentHousehold.md) (1), [UnemployedHousehold](UnemployedHousehold.md) (1), [WageBand](WageBand.md) (1), [AdultStage](AdultStage.md) (1), [HomePower](HomePower.md) (1), [Retail](Retail.md) (1), [BuildingManager](BuildingManager.md) (1)

**Used by (21):** [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildTiles](BuildTiles.md), [CreditCrunchCheck](CreditCrunchCheck.md), [DataSave](DataSave.md), [Game](Game.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdBalance](HouseholdBalance.md), [HousingCheck](HousingCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [KeptCheck](KeptCheck.md), [MonetaryCheck](MonetaryCheck.md), [ParkingCheck](ParkingCheck.md), [PopulationCheck](PopulationCheck.md), [RealEstate](RealEstate.md), [SectorView](SectorView.md), [Village1900Check](Village1900Check.md)

## Sections

| line | section |
|---:|---|
| 436 | · host places within the census line (RES3c, 2026-11-25) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 14 | `HousingMarket.SAVINGS_MONTHS` | `12` | Liquid savings can fund one year of recurring housing; no unfunded credit is assumed. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `public int recipe, capacity` |  |
| 20 | `public String dwelling` |  |
| 21 | `public double ask, capital, carry, demand, homes, occupied, target` |  |
| 22 | `public double lastTrade, tradeQuantity, tradeValue` |  |
| 26 | `public double power, bill` | A door's power at the homes' tariff, its share of its building's (EconomyManager.housingCarryParts().power()), and the part of it its tenant pays the utility (the share the grid lights): what the unbuilt quote clears ... |
| 27 | `public int stale` |  |
| 28 | `public boolean available` |  |
| 36 | `public int month` |  |
| 37 | `public List<ClassState> classes` |  |
| 38 | `public List<HousingChoice.Lease> leases` |  |
| 39 | `public List<HousingChoice.Demand> demand` |  |
| 40 | `public List<HousingChoice.Offer> pipeline` |  |
| 41 | `public List<Sharing> sharing` |  |
| 42 | `public double kept, suitable, crowded, unaffordable, noSuitable, unplaced` |  |
| 43 | `public double hosted` |  |
| 44 | `public double rentPriceIndex` |  |
| 46 | `public Map<String, Double> overcrowded` | The households housed past the census line, by cell (overcrowding()); an older save has none. |
| 48 | `public Map<String, Double> withinTheLine` | ...those it placed within the line, by cell (boarding, lodging or on a share, not overcrowded); an older save has none. |
| 51 | `public Map<String, Double> boarding` | The payers boarding with a housed family, by cell, and the month's board, what each boarder cell was billed in its rent line and each host cell credited as income (strikeBoard()); an older save has none. |
| 54 | `public List<Board> owed` | The board the clearing's boarders owe, by the home they board in, billed at the next month's household settlement with the rents (strikeBoard(), REV-RES3b on 19fcb37f0 and on 0925f4661); an older save has none. |
| 57 | `public double boardUnsettled, boardUnhosted` | The month's board credited to hosts whose boarder's cell had no household left to bill, and owed on a home no host household was left in (strikeBoard()); an older save has none. |
| 59 | `private final Map<HousingInventory.Key, ClassState> classes` |  |
| 60 | `private List<HousingChoice.Lease> leases` |  |
| 61 | `private int month` |  |
| 62 | `private HousingChoice.Result result` |  |
| 63 | `private List<HousingChoice.Demand> demand` |  |
| 64 | `private List<HousingChoice.Offer> offers` |  |
| 65 | `private List<HousingChoice.Offer> pipeline` |  |
| 66 | `private List<Sharing> sharing` |  |
| 67 | `private double hosted` |  |
| 69 | `private double rentPriceIndex` | Chained comparable paid rent, opened at the first actual rent per capacity; saved through DataSave. |
| 71 | `private boolean arrivalProjection, arrivalsNeedFamily` | Derived pre-migration workspace, discarded by clearing and rebuilt after load. |
| 72 | `private double formingFamilies, formingAdults` |  |
| 74 | `private Map<String, Double> overcrowded` | The households housed past the census line this clearing, by cell (overcrowding()), saved with the state. |
| 76 | `private Map<String, Double> withinTheLine` | ...those it placed within the line, the payers boarding, and the board paid and received, by cell, saved with it. |
| 77 | `private double boardUnsettled, boardUnhosted` |  |
| 80 | `private List<Board> owed` | The board each boarding cell owes this clearing, by the home it boards in (overcrowding()), settled at the next month's household settlement on the census the leases were struck on, with the rents (strikeBoard()); saved. |
| 84 | `private double pastTheStock` | The most door-equivalents this clearing's trim held to the standing stock past its packing resolution (holdToStock()). |
| 955 | `static long forecasts` | How many forecasts have been built (KT3): a harness's count, so that a reading of many homes can be shown to build one. |
| 1036 | `private final Game city` |  |
| 1037 | `private final List<HousingChoice.Demand> remaining` |  |
| 1038 | `private final Map<HousingInventory.Key, Double> asks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 12 | 1236 | **type** `public final class HousingMarket` | One monthly residential quote and clearing, with saved class prices and actual leases. |
| 16 | 2 | **type** `public record Sharing(String source, String target, double groups, double sourceCount, double targetCount, ...` | A monthly transfer between existing cells, not a permanent preference or financial axis. |
| 18 | 16 | **type** `public static final class ClassState` |  |
| 29 | 1 | `HousingInventory.Key key()` _(in HousingMarket.ClassState)_ |  |
| 30 | 3 | `ClassState copy()` _(in HousingMarket.ClassState)_ |  |
| 35 | 24 | **type** `public static final class State` | A bounded save snapshot; a load restores it without quoting, clearing or repricing. |
| 82 | 1 | **type** `public record Board(String cell, HousingInventory.Key home, double due)` | A boarding cell's board on a home: what overcrowding() set it owing, half the door's ask a household up to its budget. |
| 86 | 1 | `public double hosted()` | Emergency guests whose host already funds the door; no extra rent or credit is invented. |
| 88 | 1 | `public double overcrowded()` | Households living past the census line, overcrowded as the censuses counted them, never without a door (overcrowding()). |
| 90 | 1 | `public double overcrowdedPeople()` | Their people, at their cells' sizes. |
| 93 | 1 | `public double withinTheLine()` | Households overcrowding() placed within the census line, boarding, lodging or on a share at no more than two persons a room: not overcrowded, yet wanting a home of their own (Game.getHouseholdsWantingAHome()); saved w... |
| 96 | 1 | `public double boarders()` | The households whose budget funds a share that found no door standing and board with a housed family (overcrowding()), overcrowded or within the line as their door's persons a room fall, paying their hosts board (stri... |
| 100 | 1 | `public double boardPaid()` | This month's board, the last clearing's boarders', billed into their cells' rent lines at the household settlement and credited in full to their hosts' cells as income (strikeBoard()); what a boarder could not fund is... |
| 104 | 1 | `public double boardUnsettled()` | ...the board credited to hosts whose boarder's cell had no household left to bill, a departure the rents' own line carries (HouseholdBalance.getUnsettledRent()); and owed on a home no host household was left in, bille... |
| 105 | 1 | `public double boardUnhosted()` |  |
| 108 | 1 | `public HouseholdBalance.BoardStrike boardStruck()` | The month's board as its settlement struck it, from the saved state: what the load path re-plans on (HouseholdBalance.planOnly()), so a reloaded plan is the settled month's. |
| 110 | 1 | `public double boardOwed()` | The board this clearing's boarders owe, settled at the next month's household settlement; saved. |
| 111 | 1 | `public Map<String, Double> boardOwedByCell()` |  |
| 112 | 1 | `public double boardReceived()` |  |
| 114 | 1 | `public Map<String, Double> overcrowdedByCell()` | By cell: past the line, within it, boarding, and the board paid and received. |
| 115 | 1 | `public Map<String, Double> withinTheLineByCell()` |  |
| 116 | 1 | `public Map<String, Double> boardingByCell()` |  |
| 117 | 1 | `public Map<String, Double> boardPaidByCell()` |  |
| 118 | 1 | `public Map<String, Double> boardReceivedByCell()` |  |
| 121 | 1 | `public double pastTheStock()` | The most door-equivalents this clearing held to the standing stock past the packing resolution: a pass that placed doors no house has, trimmed rather than thrown partway through the month (holdToStock()); LongPlaytest... |
| 122 | 1 | `private static double sum(Map<String, Double> m)` |  |
| 123 | 1 | `public double sharingGroups()` |  |
| 124 | 1 | `public List<HousingChoice.Demand> demands()` |  |
| 126 | 1 | `public List<HousingChoice.Offer> offers()` | The last clearing's doors as offered (not saved: a load has none until its next clearing). |
| 127 | 1 | `public boolean active()` |  |
| 128 | 1 | `public int clearedMonth()` |  |
| 129 | 1 | `public List<HousingChoice.Lease> leases()` |  |
| 130 | 1 | `public List<ClassState> classes()` |  |
| 131 | 1 | `public HousingChoice.Result result()` |  |
| 132 | 1 | `public double rentFor(String cell, double count)` |  |
| 133 | 1 | `public double receipts()` |  |
| 146 | 1 | `public double askedBurden(Game game, double disposable)` | THE ASKED BURDEN (RES3c, 2026-11-25): what a mover weighs, every household's cheapest suitable class's ask, the rent its next vacant door asks, over the city's take-home pay; NaN off the typed market. |
| 148 | 1 | `public double aloneBurden(Game game, double disposable)` | The same with every household asked a whole door's rent: what a household alone weighs, before a half share is open to it. |
| 149 | 8 | `private double asked(Game game, double disposable, boolean shares)` |  |
| 157 | 1 | `public double rentPriceIndex()` |  |
| 158 | 1 | `public double occupied()` |  |
| 160 | 28 | `public void prepareMigration(Game game)` | Reserve this press's domestic formation before admitting people who start work next press. |
| 189 | 40 | `public FamilyModel.Room roomLeft(Game game, FamilyModel.Room legacy)` | Read-only migration bound: actual remaining door/guest capacity, with the raw incoming household mix. |
| 229 | 1 | `public double price(HousingInventory.Key key)` |  |
| 231 | 2 | `public void setAsk(HousingInventory.Key key, double ask)` | A posted class ask can change without inventing a lease or a trade. |
| 233 | 5 | `public double meanPerCapacity(BuildingsTemplate t)` |  |
| 239 | 6 | `public double paidPerCapacity(boolean family)` | Descriptive pooled compatibility getter; it is never an independently traded quote. |
| 246 | 68 | `private void quote(Game game)` | Strikes each class's capital at the home's market value and its carry; no second construction timer. |
| 314 | 3 | `public HousingChoice.Result clear(Game game, List<HousingChoice.Demand> cells)` |  |
| 318 | 29 | `public HousingChoice.Result clear(Game game, List<HousingChoice.Demand> cells, HouseholdBalance.HousingRoute route)` | The month's clearing, the households that changed cell taking their doors along the route (carry()). |
| 348 | 1 | `void strikePriceDemand(List<HousingChoice.Offer> pricedOffers)` | Current physical occupancy and funded whole-door pressure, from the clearing's actual budget profiles. |
| 350 | 34 | `private void strikePriceDemand(List<HousingChoice.Offer> pricedOffers, List<HousingChoice.Lease> housed)` | housed: the census line's placements. |
| 384 | 1 | **type** `private record LeaseKey(String cell, HousingInventory.Key home)` |  |
| 393 | 12 | `static List<HousingChoice.Lease> carry(List<HousingChoice.Lease> leases, HouseholdBalance.HousingRoute route)` | TENURE FOLLOWS THE PEOPLE (RES3c, 2026-11-25). |
| 406 | 1 | `public static double shares(HousingChoice.Lease l)` | A lease's households that hold a share of its doors, two to a door; the rest are its lodgers. |
| 408 | 13 | `private List<HousingChoice.Offer> supply(Game game)` | Every known class's standing doors at its ask, as the clearing offers them. |
| 430 | 5 | `static Set<String> sitting(Game game)` | TENURE (RES3c, 2026-11-25). |

### host places within the census line (RES3c, 2026-11-25) (lines 436-1247)

| line | len | member | says |
|---:|---:|---|---|
| 438 | 1 | **type** `private record HostKey(HousingInventory.Key home, int size)` | The places beside lone host households of one size on one class of home. |
| 444 | 6 | `private static Map<HostKey, Double> hostPlaces(List<HousingChoice.Lease> all, Map<String, Integer> sizes)` | A lone household on its door leaves the one place beside it, two to a door; a guest takes it only if the pair stays within the door's census line (HousingChoice.PERSONS_PER_ROOM), so the places are kept by the host's ... |
| 451 | 7 | `private static void giveUp(List<HousingChoice.Lease> all, Map<String, Integer> sizes, Map<HostKey, Double> places, Map<HostKey,...` | Hosts give up the places their guests took: half a door a place, from the leases that gave it pro rata. |
| 459 | 3 | `private static HousingChoice.Offer hostRoom(HousingInventory.Key key, HousingChoice.Offer o, int host, double n)` | A host place as an offer: the home as built, free, open to one the census line still fits beside its host. |
| 462 | 1 | `private Map<String, Integer> sizes()` |  |
| 463 | 1 | `private Map<HousingInventory.Key, HousingChoice.Offer> homes()` |  |
| 466 | 35 | `private void retainHosted()` | Prior guests keep priority only in the real room funded by this clearing's paying hosts, beside a host the line fits. |
| 517 | 29 | `private void lodging()` | LODGING (RES3c, 2026-11-25). |
| 548 | 4 | `private boolean paysAShare(HousingChoice.Demand d)` | Whether a cell's budget funds half a share it fits of a home that stands: who does is not lodged by lodging(); it takes a door or share past the line at its ask, and boards only where none stands (overcrowding()). |
| 582 | 69 | `private void overcrowding(int now)` | OVERCROWDED (RES3c, 2026-11-25). |
| 652 | 1 | **type** `record Held(List<HousingChoice.Lease> leases, double trimmed, double past)` | The leases held to the homes standing, the households the trim took off a door, and its most past the resolution. |
| 660 | 12 | `static Held holdToStock(java.util.Collection<HousingChoice.Lease> leases, List<HousingChoice.Offer> offers)` | Each home's doors summed in the order given and held to the homes standing: who the trim takes off a door lodges on it, its contract sponsored, no bill (the households and their funding kept, so the lease is valid by ... |
| 673 | 1 | `private static String owner(String cell)` | The household cell a lease's cell belongs to (a sharing or pool key carries its cell's before the '#', as rentFor() reads). |
| 691 | 20 | `HouseholdBalance.BoardStrike strikeBoard(HouseholdBalance balance)` | The board (REV-RES3b P1-1): each boarding cell pays the cells housed on the doors of the home it boards in, by their doors, what overcrowding() set it owing, half the door's ask a household up to its budget, as boarde... |
| 712 | 4 | `private static HousingChoice.Offer pastTheLine(HousingChoice.Offer o, double n, int share)` | A class's doors offered past the census line, at its ask over share (0: a lodger's, no bill), every other test kept. |
| 717 | 6 | `private static List<HousingChoice.Demand> remaining(List<HousingChoice.Demand> left, List<HousingChoice.Lease> taken)` | What a pass left of its households. |
| 725 | 1 | **type** `private record EmergencyRoom(HousingChoice.Offer home, HostKey host)` | A doubling node: a home's places beside one host size, or (host null) its vacant doors' paid halves. |
| 727 | 3 | `private static HousingInventory.Key emergencyKey(HousingChoice.Offer home, int host)` | Stable flow-node identity: an unrelated room must not renumber a real home's monthly tie key. |
| 731 | 43 | `private void emergencyDoubling(Game game, double source)` | Guests and hosts retain separate household counts while sharing one actual door and rent bill. |
| 775 | 39 | `private boolean completeNormalFootprints()` | Same-class normal space follows all movers; only actual paid-half contracts can expand. |
| 822 | 6 | `static double stillCrowded(double crowded, double moved, double hosted, String pass)` | The households crowded still, once `moved` of them have a whole door: the crowded less the moved, never less than the hosted (guests pay no half and stay with their hosts). |
| 829 | 1 | **type** `private record Pool(Household source, HousingChoice.Demand original, HousingChoice.Demand target)` |  |
| 831 | 8 | `private boolean completePaidExcess(int currentMonth)` | New normal contracts follow every mover and same-class completion, without releasing old claims. |
| 839 | 3 | `private static HousingChoice.Demand with(HousingChoice.Demand d, double count, double budget)` |  |
| 843 | 12 | `private static List<HousingChoice.Lease> acceptSharing(Game game, List<HousingChoice.Lease> placed, Map<String, Pool> pools, Ma...` | Accept only actually placed groups, before their leases can fund host room or consume a host's share. |
| 856 | 83 | `private void emergencySharing(Game game, double source)` | Normal placements and their valid incumbents are settled before this emergency phase. |
| 940 | 12 | `private List<HousingChoice.Lease> bounded(List<HousingChoice.Lease> input)` | Keeps exact physical upper bounds while tolerating only the existing packing-rounding scale. |
| 953 | 1 | `public double candidateIncome(Game game, BuildingsTemplate t, long quantity)` | Forecast only: one disjoint source per current household and per incoming worker cohort. |
| 957 | 78 | `public Forecast forecast(Game game)` | One planner read reserves standing homes and funded sites once for every alternative. |
| 1035 | 46 | **type** `public final class Forecast` |  |
| 1039 | 2 | `private Forecast(Game city, List<HousingChoice.Demand> remaining)` _(in HousingMarket.Forecast)_ |  |
| 1041 | 3 | `public double income(BuildingsTemplate t, long quantity)` _(in HousingMarket.Forecast)_ |  |
| 1045 | 4 | **type** `public record Take(double rent, double bill)` _(in HousingMarket.Forecast)_ | What {@code quantity} blocks of a form would let: the rent their leases bill and the power bill their tenants pay the utility (PW8). |
| 1047 | 1 | `public double gross()` _(in HousingMarket.Forecast.Take)_ | The tenants' whole cost of the doors let, rent and power: what a new block clears its hurdle with (EconomyManager.housingBuildHurdle()). |
| 1054 | 8 | `public Take take(BuildingsTemplate t, long quantity)` _(in HousingMarket.Forecast)_ | The rent and the tenants' power bill on the doors {@code quantity} blocks would let, off one match: each lease's homes at their door's draw (HomePower.drawPerHome(), the building's shared by the dwellings' cost weight... |
| 1063 | 10 | `public int quantityNeeded(BuildingsTemplate t)` _(in HousingMarket.Forecast)_ | Enough actual recipe units for the remaining compatible, affordable demand; no fictitious head-capacity demand. |
| 1073 | 7 | `private HousingChoice.Result match(BuildingsTemplate t, long quantity)` _(in HousingMarket.Forecast)_ |  |
| 1081 | 21 | `public void sold()` |  |
| 1115 | 1 | `private static double unbuiltQuote(ClassState c, double anchor)` | THE QUOTE OF A CLASS NOT YET BUILT (RES3c, 2026-11-26): the gross comparator, or what a landlord would build the class for, its actual operating carry and the margin every build is held to (EconomyManager.housingBuild... |
| 1117 | 19 | `public void reprice(double expectedMonthly)` | Existing lease-length log adjustment and expected-inflation drift, class by class. |
| 1136 | 4 | `public State forSave()` |  |
| 1140 | 1 | `private static void nonnegative(double n)` |  |
| 1141 | 75 | `private static void validate(State s)` |  |
| 1216 | 1 | `private static Map<String, Double> scaled(Map<String, Double> m, double scale)` |  |
| 1217 | 1 | `private static Map<String, Double> kept(Map<String, Double> m)` |  |
| 1218 | 4 | `public void restore(State s)` |  |
| 1223 | 11 | `public void restore(State s, BuildingManager buildings)` | The native load additionally checks the complete physical catalogue, including unavailable quotes. |
| 1234 | 1 | `public void reset()` |  |
| 1235 | 12 | `public void redenominate(double scale)` |  |

