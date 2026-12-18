package ham.citybuildersim;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import java.util.List;

/**
 *
 * @author Jerus
 */
public class DataSave implements Cloneable {

    /*
     * The save path used to live here as a literal, and in three other places
     * besides. It is GameFiles' job now - see the note at the top of that class
     * for why one copy of the fact beats four.
     */

    /*
     * The slot header. These field names are duplicated in SaveHeader, on
     * purpose - the same JSON deserialises into either class, so the label on
     * the save menu can never describe a different city from the file it came
     * from. See SaveHeader.
     */
    /** See setNotices: null on every save written before the inbox existed. */
    private java.util.List<Notice> notices;

    /** The alerts' standings - what the player has dismissed, the step and the month, and each figure's months - and the month they were last taken (UX3): null and 0 in a save from before the alert row, which is nothing dismissed. */
    private java.util.List<Alerts.Standing> alerts;
    private int alertsTaken;

    /** The alerts' stories the inbox keeps (UX3): null in a save from before the alert row. */
    private java.util.List<Inbox.AlertStory> alertStories;

    private String slotName;
    private String gameVersion;
    private int saveFormat;
    private long savedAt;
    /** The city/history write this snapshot belongs to (SAVE1); absent in legacy files. */
    private String savePairToken;
    /** Stable identity of the founded city, independent of a save job or destination slot. */
    private String cityId;
    /** The active branch; absent legacy values use the founded identity. */
    private String timelineId;
    private java.util.Map<String, Integer> timelineAncestors;
    private SavedTimeline.Origin historyOrigin;
    /** Shared only by snapshots of one live game; a real load always installs a new session. */
    private transient SavedTimeline.Session writeSession;

    /*
     * THE FOUNDING RECORD (0.7.10): the city's name, its money's five names
     * and the treasury and vault it was founded with - see Founding. The name
     * is read by SaveHeader too, for the slot list, so it is spelled the same
     * there. The amounts are boxed, so a save without them is told apart from
     * one founded with a figure; a save from before 0.7.10 has none of the
     * eight and reads as Founding.legacy() (getFounding()). The world's mean
     * is in worldEconomy, not here: one copy.
     */
    private String cityName;
    private String currencyName;
    private String currencyPlural;
    private String currencyCode;
    private String currencySymbol;
    private String currencyQualified;
    /** Whether the money's sign follows the figure (FM1); a save without the key reads false, the sign before. */
    private Boolean currencySignAfter;
    private Double foundingCash;
    private Double foundingReserveUsd;

    /*
     * ...AND THE WORLD IT STANDS ON (0.7.56): the seed of the city's World.
     * Boxed, so a save without it is told apart from a world seeded 0; a
     * save from before 0.7.56 reads one made from what it does carry
     * (Founding.derivedWorldSeed(), in getFounding()), and the next save
     * keeps it.
     */
    private Long worldSeed;

    /*
     * ...AND WHETHER IT IS THE REAL EARTH (0.7.121, batch E4; spec-earth 6),
     * kept together: worldKind "EARTH" on a city founded on the Earth, absent
     * on a generated world's - every save before 0.7.121 is one; the spot,
     * earthLat and earthLon (degrees, the projection's centre the site is
     * snapped from); and the data it was drawn from by identity, earthData
     * ("earth-2:<hash>"), which a load needs here and the same (Game's load,
     * EarthSite.loadProblem()). The seed above decides the detail below the
     * data and the fields on both. SAVE_FORMAT 38: a format-37 build handed
     * an Earth city would found it on its seed's generated world.
     */
    private String worldKind;
    private Double earthLat;
    private Double earthLon;
    private String earthData;

    /*
     * ...AND THE PATH OF THE WORLD BEYOND IT (WN1; spec-nations 7.3): which
     * path the nations take, the enum's name() ("HISTORICAL" or "RANDOM"), and
     * the seed that draws it - not the ground's worldSeed above. Boxed, so a
     * save without them reads Nations.DEFAULT_PATH and Nations.DEFAULT_SEED
     * (getFounding()); nothing in the economy reads them yet, so no format bump.
     */
    private String worldPath;
    private Long pathSeed;

    /*
     * ...AND WHETHER IT WAS FOUNDED THE 1900 WAY (R1b; Founding.isUnfitted()): written only for a city that was, so a city founded the default
     * way writes no key and a save without one reads false (getFounding()). Boxed for that reason. No format bump: Gson leaves a missing key
     * alone, and an older save was founded the default way.
     */
    private Boolean foundedUnfitted;

    //save variables
    private double cash;
    private long[] buildings;

    /** RES2 bounded title/occupancy/listing cohorts; physical stock stays in buildings[]. */
    private java.util.List<HousingInventory.Holding> housingInventory;
    private HousingMarket.State housingMarket;
    public void setHousingMarket(HousingMarket.State state) { housingMarket=state; }
    public HousingMarket.State getHousingMarket() { return housingMarket; }
    /** RES4: the parking pools, their leases and the common accounts; a save without the key has no leases and no bills (null resets). */
    private Parking.State parking;
    public void setParking(Parking.State state) { parking = state; }
    public Parking.State getParking() { return parking; }
    /**
     * HO1: the home market (the classes' quotes and charges, the seller cohorts, the common accounts and the month's flows) and the homes the
     * households own, per household of each cell (HouseholdBalance.homePositionsForSave()). A save without the keys is a city nobody owns a
     * home in and Real Estate holds every home: null resets the market, and the positions load as none.
     */
    private HomeMarket.Snapshot homeMarket;
    public void setHomeMarket(HomeMarket.Snapshot state) { homeMarket = state; }
    public HomeMarket.Snapshot getHomeMarket() { return homeMarket; }
    private java.util.List<HouseholdBalance.HomeRow> homePositions;
    public void setHomePositions(java.util.List<HouseholdBalance.HomeRow> rows) { homePositions = rows; }
    public java.util.List<HouseholdBalance.HomeRow> getHomePositions() { return homePositions; }
    private java.util.List<HomeContracts.Contract> homeContracts;
    public void setHomeContracts(java.util.List<HomeContracts.Contract> contracts) { homeContracts = contracts; }
    public java.util.List<HomeContracts.Contract> getHomeContracts() { return homeContracts; }
    /** LP1: the bank's book of sold packages, whole. A save from before has none, and loads with an empty book (no bump). */
    private LoanPackage.Book loanPackages;
    public void setLoanPackages(LoanPackage.Book book) { loanPackages = book; }
    public LoanPackage.Book getLoanPackages() { return loanPackages; }
    private Motoring.UsedTrade usedCarTrade;
    public void setUsedCarTrade(Motoring.UsedTrade state) { usedCarTrade = state; }
    public Motoring.UsedTrade getUsedCarTrade() { return usedCarTrade; }

    private Motoring.NewTrade newCarTrade;
    public void setNewCarTrade(Motoring.NewTrade state) { newCarTrade = state; }
    public Motoring.NewTrade getNewCarTrade() { return newCarTrade; }

    private Motoring.PetrolPrices petrolPrices;
    public void setPetrolPrices(Motoring.PetrolPrices state) { petrolPrices = state; }
    public Motoring.PetrolPrices getPetrolPrices() { return petrolPrices; }
    public void setHousingInventory(java.util.List<HousingInventory.Holding> holdings) { housingInventory = holdings; }
    public java.util.List<HousingInventory.Holding> getHousingInventory() { return housingInventory; }
    private int month = 1;
    private JsonArray debts;

    /**
     * Private-sector loans. Kept in its own array rather than mixed into debts,
     * because the two hierarchies are separate and the load switch would
     * otherwise have to disambiguate government bonds from business loans by
     * type string alone.
     */
    private JsonArray businessDebts;

    /*
     * LEGACY construction state: one entry per stack, in build order. Read on
     * load so old saves are not worse off than they were, never written any
     * more. See constructionProgressById below for why.
     */
    private double[] progress;
    private int[] underConstruction;

    /*
     * Construction, keyed by template id - the same key buildings[] uses.
     *
     * The positional arrays above could not survive a load: stacks come back in
     * id order and only for templates with a completed quantity, so a building
     * that was purely under construction left no stack, everything after it
     * shifted, and the whole array was refused. A player who saved with four
     * depots part-built reloaded to find the work gone.
     */
    private double[] constructionProgressById;
    private long[] underConstructionById;
    /** Material the sites still have to draw, by id. Absent on a save from before the crews drew as they built. */
    private double[] materialsOwedById;
    /** The builders' contract still on each template's sites, by id. Absent on a save from before the book was kept per stack. */
    private double[] contractValueById;
    /** ...and who placed each part of it, with its material still to draw and the allowance priced in for it (0.7.19). Absent on an older save - see Game, OLD CONTRACTS. */
    private java.util.List<BuildingManager.ContractRecord> contractRecords;
    /**
     * How many founding endowments the city holds (FW9; BuildingManager.getFoundingEndowments()): 1 for every city a player founds, K for a
     * harness's copy of one K times over. Boxed, so a save without it reads as 1 (getFoundingEndowments()).
     */
    private Long foundingEndowments;
    /**
     * The schools and the faculty the city was founded with (EDU2; FoundingSchools), by name, written only for a city that has them. A save
     * without it, from before EDU2, reads NONE and plays as it did; no format bump, Gson leaving a missing key alone.
     */
    private String foundingSchools;
    /**
     * The player's hand on the queue (0.7.22; ConstructionControl): the
     * city's order of its own sites, the rushes and their months on
     * overtime, the cancels waiting for the month's end, the stopped
     * shells, the demolitions on site, the buy-outs made, and each stack's
     * run. Absent on a format-27 save, which loads with none of it - which
     * is what that city had. Why the format moved for it: GameVersion,
     * format 28.
     */
    private ConstructionControl.State constructionControl;

    /**
     * What the player decided, and when (0.7.23; DecisionLog): every change
     * of a policy and every spend at scale, a month, a kind and a line each.
     * Absent on a format-28 save, which loads with an empty log - nothing
     * kept them before. Why the format moved for it: GameVersion, format 29.
     */
    private java.util.List<DecisionLog.Entry> decisionLog;

    /**
     * Automatic building (0.7.73; AutoBuilder): the switch, the spare margin
     * and the debt limit, its log of orders and what held it back at its last
     * pass. Absent on an older save, which loads with it off at its defaults
     * - what that city had. No format bump: nothing loads wrongly without it.
     */
    private AutoBuilder.State autoBuild;

    /**
     * The city's strategic reserve (0.7.85, batch O8; StrategicReserve): the
     * crude its tanks hold and what it cost, the release standing and the
     * fill ordered, and the month's trades the next strike settles (runs/
     * spec-oil.md 2.8's {tonnes, cost, release}, and what a reload needs to
     * pay what the live city pays). Absent on an older save, which loads
     * with an empty reserve - what that city had. No format bump.
     */
    private StrategicReserve.State reserve;

    /**
     * The utility's struck book (PW1; UtilitiesHandler, THE MERIT ORDER): the prices this month's power is billed at, the ratio it served
     * and the fuel bought at the next strike, and the month's fuel paid. PW5 also keeps the closing dispatch's grid costs here;
     * the load rebuild restores them with that dispatch, never from the ending stock (format 62 after RES2).
     */
    private UtilitiesHandler.PowerState powerBooks;

    /**
     * The city's ports (0.7.86, batch O9; Ports): each kind of cargo's share
     * of its tonnes at sea in force, whether it goes before the railway, the
     * class crude goes in, the road's two shares, and the month's tonnes by
     * kind and direction, at sea and in all (docs/studies/spec-oil.md 2.9's
     * portMonth). The boats are worked out from it and never saved. Absent on
     * an older save, which loads with nothing at sea - what that city had.
     * No format bump.
     */
    private Ports.State portMonth;

    /**
     * The city's zones, its forest law and the forest cleared for building
     * (0.7.107, batch Z1; Zoning, LandManager's ZONES AND THE FOREST LAW):
     * each zone's sector, size and its kind, price share and the ground used
     * in it; the law's two shares; C's ground and wood. Absent on an older
     * save - and on any save with nothing set and nothing cleared - which
     * loads with no zones, the law at 0 and 0 and nothing cleared: the ground
     * free for anyone, as it always was. No format bump.
     */
    private Zoning.State zoning;

    /**
     * Where the city's sea terminals stand (ET5, 2026-10-25; Landmasses): per terminal template the landmass ids of its
     * standing, on-site and stopped units, oldest first, and of the units a demolition on site is taking down. Absent on an
     * older save and on every city with no port off its home landmass: every port at home. The books by landmass are
     * recounted from the land and the Earth's data at every load and are not saved. Format 47 (an Earth save of an older
     * format that owns ground off its home landmass is refused: EarthSite.LANDMASS_FORMAT); a generated world needs none.
     */
    private Landmasses.State landmasses;

    /**
     * The city's long bridges (ET6, 2026-10-26; Bridges): each one built or building - its template, kind, the two landings and
     * the landmass at each end, its length, the deepest and mean depth of the water under it, the corner plots of the chain it
     * runs along, and whether it stands, is on site or is a stopped shell. Absent on an older save and on every city with none.
     * No format bump: an older save has no bridge, and a missing key reads none.
     */
    private Bridges.State bridges;

    /**
     * The world market (WN3, 2026-10-28; WorldMarket, Game's THE WORLD MARKET), when the city has one - a world file was there: the year its January
     * last solved (worldYear), and the solved state, every modelled good's mill prices over the base year's (worldPrices, good-major, goods x
     * nations) and supply scale (worldScales), which a load puts back (WorldMarket.restore()) and does not solve again. Absent on a city with no
     * world file, which plays on the goods' literals. The city's trade by partner (partnerTrade: the month last tallied by nation, and the year to
     * date by nation and by good) rides beside them, because the lanes a loaded city draws are last month's trade and a flow cannot be reconstructed.
     * Format 48: an older save has no solved world and traded with none, and its band would be struck from a world it never traded with.
     */
    private Integer worldYear;
    private double[] worldPrices;
    private double[] worldScales;
    private PartnerTrade.State partnerTrade;

    /**
     * The world's moneys (WN4, 2026-10-30; WorldMoneys, Game's THE WORLD'S MONEYS IN THE MONTH), when the city has a world market: the month they
     * stand in, the dollar cycle, the risk-off and each money's rate, swing, terms of trade and peg (WorldMoneys.toSaveArray()), which a load puts
     * back (WorldMoneys.restore()) so the dollar and the pegs continue the path they were on. Absent on a city with no world file and on a save from
     * before it, which starts them from January of Nations.FIRST_YEAR and catches them up with no terms of trade. No format bump: a missing key reads none.
     */
    private double[] worldMoneys;

    /**
     * The eight central banks' policy rates (XR4, 2026-10-31; PolicyRates, Game's THE WORLD'S MONEYS IN THE MONTH), when the city has a world market: the
     * month they stand in and each bank's rate, shadow, target and inflation read (PolicyRates.toSaveArray()), which a load puts back
     * (PolicyRates.restore()) so the US's rate, and the city's price of money with it, continues the path it was on. Absent on a city with no world
     * file and on a save from before it, which rebuilds them by stepping from January of Nations.FIRST_YEAR. No format bump: a missing key reads none.
     */
    private double[] policyRates;

    /*
     * The property tax the city CHARGED this month, rather than a figure
     * derived from its state.
     *
     * getTaxIncome() reads this back instead of recomputing it, deliberately:
     * the sectors have already borne this exact number in their income
     * statements, and recomputing risks the city collecting a different figure
     * from the one the businesses paid. That makes it state, and state has to
     * be saved - without it a freshly loaded city showed a next-month income
     * missing its whole property-tax line, which then silently corrected itself
     * the first time a month was simulated.
     *
     * Debt interest is NOT saved alongside it, even though it looks like the
     * same kind of figure. finalEconUpdate() zeroes the interest field at the
     * end of every month, so by the time any save can be taken it is already 0
     * and restoring it would only ever write a zero back. (That zeroing is its
     * own bug - the displayed income never subtracts city debt interest - but
     * it is identical before and after a load, so it is not this one.)
     */
    private double propertyTaxCharged;

    /**
     * Interest the city's own bonds accrued this month, not yet charged.
     *
     * The exact twin of propertyTaxCharged above, and it was the half of that
     * fix that never got wired up: EconomyManager.setInterest() was written for
     * this, with a comment saying so, and nothing ever called it.
     *
     * DebtManager.processAllDebts() accrues this AFTER the month's income has
     * been banked, so it is always charged one month later. A save taken in
     * between came back with it at zero - the city skipped a month's interest,
     * and its next-month figure jumped by the whole bill. On $219,700 of bonds
     * that was a $110 swing from a $103 deficit to a $7 surplus.
     */
    private double cityInterestAccrued;

    /*
     * ...AND THE MONTH'S COUPONS ABROAD (CD9, CD7-E, 2026-11-08): the foreign
     * paper's interest, every money's, in D$, that EARNED's expenses carry
     * beside the accrued interest (EconomyManager.getForeignInterest()). A
     * flow struck at the month's books (Game.strikeGovernmentBooks()) and paid
     * at once, so there is nothing to rederive it from on load: a city saved
     * after the strike read EARNED without it until the next strike. A save
     * from before it reads 0.
     */
    private double cityForeignInterest;

    /*
     * EVERY SECTOR, WHOLE, BY NAME - and every market's price (2026-09-11,
     * the sector template). Its cash, its stocks, the month in progress, the
     * month last struck, the three bills of the month, and whatever state is
     * its own. This replaced five differently-shaped report arrays, two
     * arrays indexed by BuildingType.ordinal(), and a dozen loose fields
     * (commercialCash, industryFoodInventory, retailFillBasis...) carried
     * one by one. See SectorState and Markets.State.
     */
    private java.util.List<SectorState> sectors;
    private java.util.List<Markets.State> markets;

    public void setSectors(java.util.List<SectorState> s)   { this.sectors = s; }
    public java.util.List<SectorState> getSectors()         { return sectors; }
    public void setMarkets(java.util.List<Markets.State> m) { this.markets = m; }
    public java.util.List<Markets.State> getMarkets()       { return markets; }

    /**
     * The city's old steel (0.7.123, batch I4; OldMetal): what it has thrown
     * out since its Scrap Yards last bought, by seller and by source, and the
     * yards' last month. No format bump: a save from before carries none, and
     * reads none - a city that has thrown nothing out yet, which is right.
     */
    private OldMetal.State oldMetal;

    public void setOldMetal(OldMetal.State s) { this.oldMetal = s; }
    /** The old steel as saved (0.7.123), or null on a save from before. */
    public OldMetal.State getOldMetal()       { return oldMetal; }

    /**
     * The workforce the month was worked by - see
     * PopulationManager.restoreWorkforce(). -1 means a save from before this
     * was carried, where the load recomputes as it always did.
     */
    private long workforce = -1;

    /* ------------------------------ land and ore ----------------------------
     *
     * THE LAND ON THE WORLD (0.7.57, SAVE_FORMAT 31; the project's
     * spec-land.md 2.9), ON THE BLOCK GRID SINCE 0.7.67 (SAVE_FORMAT 32;
     * spec-grid.md 2.6 and 3). The city's land is written out whole: the
     * world's sea level and totals as stored at founding, so a load needs no
     * pass over the world; the centre (CityLand.centreState(): its five areas
     * - total, dry, fresh, sea, forest - its sites and amounts of the seven
     * resources, the legacy iron field's plot and sites, and the site's plot,
     * 24 wide) and its blocks (landCentreRects: x0, y0, x1, y1 a block);
     * every purchase in the order it was made (landHoldings,
     * LandParcel.purchaseRow(), 31 wide: its rectangle, month, price, what was
     * paid, its contents, its id and month listed); the fields a converted
     * city holds only part of (landPartFields: kind, cell, index, the sites
     * owned); a converted city's purchase records as its save had them
     * (landConverted, history); the twenty-four offers standing, every field
     * (LandParcel.offerRow(), 29 wide), and the next offer's id; and what has
     * ET1 (spec-earth2-terrain 3.3): each of them has its dry ground by relief and
     * its shallow sea in a key of its own, parallel to it - landCentreRelief
     * (CityLand.RELIEF_AREAS figures), landHoldingsRelief and landOffersRelief (a
     * row of them for each row of landHoldings and landOffers) - so no row is
     * widened (a wider row is passed over by every save before) and a save with
     * none reads all flat, which is what every generated city is.
     *
     * been taken out of the ground, a resource at a time. The grid itself is
     * never written: the load replays the rectangles. Written in full rather
     * than drawn again from the world, for the reason the parcels always
     * were: drawing again would tie every save to the exact counting and
     * pricing rules forever, and every player's offers would move with them.
     *
     * Older landListing, ironDeposits, ironReserveTonnes, landLanes and
     * landPurchases keys are boxed or null so current saves omit them.
     * HA1 removes their load converters: those formats are below the floor.
     * ---------------------------------------------------------------------- */
    private Double worldSeaTheta;
    private double[] worldTotals;
    private double[] landCentre;
    private double[][] landCentreRects;
    private double[][] landHoldings;
    private double[][] landPartFields;
    private double[][] landConverted;
    private double[] landLanes;
    private double[][] landPurchases;
    private double[][] landOffers;
    private double[] landCentreRelief;
    private double[][] landHoldingsRelief;
    private double[][] landOffersRelief;
    /**
     * WN5 (2026-11-01; spec-nations 6.2-6.4): who sells each offer standing - a row for each of landOffers, in its order, of (nation, km2, US$ thousands)
     * for each nation whose ground it holds (LandParcel.sellersRow()), an empty row for an offer with none named - and what the city has bought from whom,
     * landBoughtKm2 and landBoughtUsd, a figure for each nation of the world file by its number and index 0 for a purchase with no seller named
     * (cumulative since founding: a flow, so saved). Keys of their own, written only when there is something to say: a save without them reads every
     * offer as the host's whole, at the price it was listed at, and nothing bought from anyone. No SAVE_FORMAT change.
     */
    private double[][] landOffersSellers;
    private double[] landBoughtKm2;
    private double[] landBoughtUsd;
    private Integer nextOfferId;
    private double[] depletion;
    /**
     * What the platform wells have lifted from the city's offshore pool of
     * crude, in tonnes (0.7.93, SAVE_FORMAT 35; LandManager's THE TWO OIL
     * POOLS): since then the depletion's oil is the ground pool's alone.
     * Boxed: a save from before carries the one pool's E in the depletion,
     * and the load charges it to the ground (LandManager.restoreOilPools()).
     */
    private Double oilDepletionAtSea;
    /**
     * What has been taken out of each typed resource by type (0.7.110,
     * batch I1; LandManager's THE GROUND BY TYPE): a row per resource in
     * Resource's order, its types in Resource.typesOf()'s order, null for a
     * resource whose E by type is the walk's reading of its E - every
     * resource until a works digs by type, so a save carries it only then.
     * No format bump: a save without it is one whose every tonne came out in
     * acquisition order, which is what the walk reads (★I1-1).
     */
    private double[][] depletionByType;
    /**
     * How many of the city's holdings - the centre, then its purchases in the
     * order made - hold the old world's fields (0.7.99, SAVE_FORMAT 36;
     * CityLand.oldWorldHoldings()): 0 for a city founded on 0.7.99. Boxed: a
     * save from before carries none, and every holding it had is the old
     * world's (Game's load).
     */
    private Integer landOldWorldHoldings;
    private double[] landListing;
    /** The office's struck prices and the unit it lists at - see LandMarket.getPriceState(). */
    private double[] landMarketPrices;
    private Integer ironDeposits;
    private Double ironReserveTonnes;
    /**
     * The city's water rights, units a month of fresh water it may treat past
     * what its lakes and river yield (0.7.59; Game, THE FRESH WATER LIMIT AND
     * THE COAST). Boxed: a save from before them carries none, and the load
     * gives it what its fresh plants already pump.
     */
    private Double freshRights;
    /**
     * The city's water as its last month settled it (SW2; WaterSettled.toState()): what was short, the share served, the fresh
     * water left, and what one more works of each kind would treat. Null on a save from before SW2, whose load strikes it.
     */
    private double[] waterSettled;
    /**
     * The stamp of the city map's sidecar written with this save (0.7.60,
     * batch J3; CityMap.writeSidecar()): a load reads slot-NN-map.bin only
     * when its stamp is this one. Boxed: null when the city had no map.
     */
    private Long mapStamp;

    /* ------------------------- the shedding warning -------------------------
     *
     * When construction last sold capacity, and how much it has sold since the
     * player last acknowledged it.
     *
     * A warning is state, not decoration. Without these two fields a reload
     * silently cleared the banner: the city was still dismantling its
     * construction industry, the player had never answered the question, and the
     * game had quietly stopped asking. That is worse than never having warned at
     * all - the one save-and-reload a player does mid-crisis is exactly when
     * they need it most.
     *
     * -1 is "not shedding", which is what a save from before this existed
     * decodes to, and it is the right answer for one: an old save has no record
     * of a warning, so it has no warning to restore.
     * ---------------------------------------------------------------------- */
    private int constructionShedMonth = -1;
    private double constructionShedPoints;

    /*
     * The month's GDP, and the inventory level it was measured against.
     * Investment in inventories is a change, so a loaded city that believes
     * last month's stock was zero books its entire warehouse as new production.
     */
    private double[] nationalAccounts;

    /*
     * The rolling year of GDP, exactly (0.7.81, batch N6): NationalAccounts'
     * history, the last HISTORY_MONTHS of the month's GDP. Automatic
     * building's debt limit reads a year of it in the month
     * (AutoBuilder.annualGdp()), and the graph history's series, which seeds
     * it on a load (NationalAccounts.seedHistory()), keeps thousands to two
     * places - ten dollars a month - so a loaded city read its year a few
     * dollars off the live one's. Null in an older save: the graph's seeds it.
     */
    private List<Double> gdpRolling;

    /*
     * Two records of things that HAPPENED, rather than things the city has.
     *
     * Neither was saved, so every load emptied the demolition log and reset the
     * write-off history to zero - a city came back looking like it had never
     * lost a building or defaulted on anything. Both are history, and history
     * is the one kind of state that cannot be recomputed from the present.
     */
    private java.util.List<DemolitionLog.Entry> demolitions;

    /*
     * The other half of that history: what the city GAINED. Reads back null on
     * every save written before this build, which BuildLog.restore() takes as an
     * empty log - the ordinary downward-compatible case, not an error.
     */
    private java.util.List<BuildLog.Entry> builds;
    private java.util.Map<String, Double> writeOffTotals;

    /*
     * The rest of the borrower's record: how many times each sector has been
     * written down, and how many months of borrowing ban it has left. Null on
     * a save from before 2026-09-10, which restores as a clean record - what
     * those cities were already reading, wrongly, on every load.
     */
    private java.util.Map<String, Integer> restructureCounts;
    private java.util.Map<String, Integer> blockedMonths;

    /*
     * The last quarter of month-end readings the bank rates each sector on
     * (0.7.8, round 3: BusinessDebtManager, THE BANK READS A BORROWER FROM ITS
     * LAST QUARTER), by sector name: {owed, owned, ...}, oldest first. Null on
     * an older save - each sector reads its month until it has readings.
     */
    private java.util.Map<String, double[]> creditStatements;

    /*
     * THE LANDLORDS' MORTGAGES (0.7.11): the principal their payments took in
     * the month saved, by sector - a flow the Bank tab and the landlords'
     * screen read the month after - and the city's insurance book: the
     * premiums it has taken over its life, and what it has paid the bank on
     * insured mortgages written down, by sector. The mortgages themselves are
     * in businessDebts, typed "MORTGAGE" (and a sector's interim financing
     * after a default, since 0.7.12 round 5, typed "INTERIM-LOAN"). Null and
     * zero on an older save, which insured nothing.
     */
    private java.util.Map<String, Double> mortgageRepaid;
    private java.util.Map<String, Double> insuranceClaims;
    private double insurancePremiums;

    /** The city's own yard, in units. */
    private long constructionMaterials;
    private long population;
    
    /*
     * THE SECTOR STATEMENTS, this month and last.
     *
     * Additive, and deliberately NOT a format bump. Gson matches by field name:
     * an older save has no such key and lands here as null, which restoreFrom
     * treats as "no books yet" and the screens report honestly; an older BUILD
     * reading a newer save ignores a field it does not know. Same reasoning as
     * the notices - see GameVersion's note on why SAVE_FORMAT stayed at 19.
     */
    private java.util.List<SectorBooks.SectorMonth> sectorBooks;
    private java.util.List<SectorBooks.SectorMonth> sectorBooksBefore;

    public void setSectorBooks(java.util.List<SectorBooks.SectorMonth> books) {
        this.sectorBooks = books;
    }

    public void setSectorBooksBefore(java.util.List<SectorBooks.SectorMonth> books) {
        this.sectorBooksBefore = books;
    }

    public java.util.List<SectorBooks.SectorMonth> getSectorBooks() {
        return sectorBooks;
    }

    public java.util.List<SectorBooks.SectorMonth> getSectorBooksBefore() {
        return sectorBooksBefore;
    }

    /**
     * ...AND THE DEBT THEIR SHEETS SPLIT (FW2, 2026-10-24): R1's interest by
     * instrument and R2's debt by kind and when it falls due, this month's and
     * last month's, by sector (SectorBooks.Debt) - and what had moved each
     * sector's debt so far as the save was taken
     * (BusinessDebtManager.debtMovedByKind()), the running totals R7's
     * schedule differences a month apart. Until FW2 none was saved, and a
     * loaded city's sheet read its debt as one line and its schedule as not
     * counted for two months. Additive: an older save has none and reads as
     * before. Each sector's record as SectorBooks.DEBT_ROWS rows of numbers
     * (SectorBooks.debtToSave()), not as the record.
     */
    private java.util.Map<String, double[][]> sectorDebt, sectorDebtBefore;
    private java.util.Map<String, double[][]> creditMoved;

    public void setSectorDebt(java.util.Map<String, double[][]> now, java.util.Map<String, double[][]> before) {
        this.sectorDebt = now;
        this.sectorDebtBefore = before;
    }
    public java.util.Map<String, double[][]> getSectorDebt()       { return sectorDebt; }
    public java.util.Map<String, double[][]> getSectorDebtBefore() { return sectorDebtBefore; }
    public void setCreditMoved(java.util.Map<String, double[][]> moved)  { this.creditMoved = moved; }
    public java.util.Map<String, double[][]> getCreditMoved()            { return creditMoved; }

    /**
     * The stock each sector's books revalue next month (FW6, 2026-10-25): every business's stock by good as the month
     * closed, {units, price} under the good's name (SectorBooks.stockToSave()). Null on an older save, whose first
     * month after the load counts no revaluation.
     */
    private java.util.Map<String, java.util.Map<String, double[]>> sectorStock;

    public void setSectorStock(java.util.Map<String, java.util.Map<String, double[]>> stock) { this.sectorStock = stock; }
    public java.util.Map<String, java.util.Map<String, double[]>> getSectorStock()           { return sectorStock; }

    /**
     * Each listed company's share as this month closed and as last month did (FW6, 2026-10-25), by sector, in
     * SectorBooks.SHARES_SLOTS slots (SectorBooks.sharesToSave()). Null on an older save, whose share report reads
     * "not counted" until a month has run.
     */
    private java.util.Map<String, double[]> sectorShares, sectorSharesBefore;

    public void setSectorShares(java.util.Map<String, double[]> now, java.util.Map<String, double[]> before) {
        this.sectorShares = now;
        this.sectorSharesBefore = before;
    }
    public java.util.Map<String, double[]> getSectorShares()       { return sectorShares; }
    public java.util.Map<String, double[]> getSectorSharesBefore() { return sectorSharesBefore; }

    //settings
    private boolean reports = true;
    private boolean graphs = true;
    /** Whether the moneys reform themselves (CUR1, Settings); null, a save from before it, is on. */
    private Boolean moneysReform;

    public void setMoneysReform(boolean on) { this.moneysReform = on; }
    public Boolean getMoneysReform()        { return moneysReform; }

    /*
     * THE RECORDING'S SWITCH AND ID (TR1, 2026-10-31).
     *
     * Additive, and deliberately NOT a format bump: a save without the keys
     * (every save written before TR1) lands here as null and false, which
     * Game's load reads as "never recorded, recording off" - Gson leaves a
     * missing field alone. The id names the city's folder under
     * recordings/ (Recording); the switch is "Record this city" in the Menu.
     * A String and a boolean, so snapshot() needs nothing.
     */
    private String recordingId;
    private boolean recording;


    /**
     * What the residents have not spent, since the city was founded.
     *
     * Saved because it is history rather than a monthly figure: losing it on
     * load would silently reset a record of whether the city's wages have kept
     * up with its prices, which is the one thing the household account exists
     * to show over time.
     */
    private double householdSavings;

    /*
     * Land.
     *
     * What the city OWNS is saved; what is built on is not, because the
     * buildings already say that and two records of the same fact can disagree.
     * A save written before land existed reads landOwned as 0, which the load
     * path treats as "no land data" and falls back to the starting allocation.
     */
    private double landOwned;
    /** AW2: the live land ledger, including an explicit zero; absent saves retain footprint reconstruction. */
    private Double landAllocatedSqFt;
    /** AW2: the catalogue footprint at save time, so a later plot-size change adjusts the ledger by its delta. */
    private Double landFootprintSqFt;
    private int landBlocksPurchased;
    private double landPricePerSqFt;
    /*
     * ET2 (spec-earth2-terrain 3.2, 4.2, 4.4): the part of what is built on that
     * works stand on (LandManager.getWorksSqFt()), and the foothill prepared so
     * far (getPreparedSqFt(), which never falls, so it is history and not
     * derivable). Boxed: a key a save does not have reads null, and the load
     * puts back the standing works' ground, and the foothill the buildings
     * on it stand on - the figures of a save from before the slope counted.
     */
    private Double landWorksSqFt;
    private Double landPreparedSqFt;
    /*
     * ET4 (spec-earth2-terrain 4.3): the part of what is built on that highways and
     * railway lines stand on (LandManager.getRunsSqFt()). Boxed: a save from before
     * it reads null and the load puts back the standing runs' ground, which is
     * what its runs were.
     */
    private Double landRunsSqFt;

    /*
     * Tax rates. Zero means "written before these were saved" rather than "a
     * city that charges nothing" - a genuine zero rate is indistinguishable
     * from a missing field in JSON, and defaulting an old save to no taxes at
     * all would be a far stranger surprise than defaulting it to the standard
     * ones. A player who really wants zero can set it again in two clicks.
     */
    private double incomeTaxRate;
    private double propertyTaxRate;
            

 

    /* ------------------------------- the header ------------------------------- */

    public void setSlotName(String name)      { this.slotName = name; }

    /** The founding record, whole. */
    public void setFounding(Founding f) {
        cityName = f.getCityName();
        Currency c = f.getCurrency();
        currencyName = c.name();
        currencyPlural = c.plural();
        currencyCode = c.code();
        currencySymbol = c.symbol();
        currencyQualified = c.qualifiedSymbol();
        currencySignAfter = c.signAfter();
        foundingCash = f.getCash();
        foundingReserveUsd = f.getReserveUsd();
        worldSeed = f.getWorldSeed();
        // ...and on the real Earth (0.7.121) its kind, spot and data; nothing at all on a generated world.
        boolean earth = f.isOnEarth();
        worldKind = earth ? World.Kind.EARTH.name() : null;
        earthLat = earth ? f.getEarthLat() : null;
        earthLon = earth ? f.getEarthLon() : null;
        earthData = earth ? f.getEarthData() : null;
        // ...and the path of the world beyond the city (WN1).
        worldPath = f.getPath().name();
        pathSeed = f.getPathSeed();
        // ...and the 1900 way (R1b): a key only where it is so.
        foundedUnfitted = f.isUnfitted() ? Boolean.TRUE : null;
    }

    /**
     * The founding record this save carries, handed the world's mean the load
     * has just restored. A field that is missing reads as the legacy
     * founding's (Founding.legacy()) - all eight are on a save written since
     * 0.7.10 and none before it, so a mixture is a hand-edited file, and each
     * missing piece still reads as what every older city had. A save from
     * before 0.7.56 has no world seed and reads one derived from its name,
     * its founding treasury, its ground and its month
     * (Founding.derivedWorldSeed()).
     */
    public Founding getFounding(double meanInflation) {
        Founding old = Founding.legacy(meanInflation);
        Currency was = old.getCurrency();
        Currency money = new Currency(
                currencyName != null ? currencyName : was.name(),
                currencyPlural != null ? currencyPlural : was.plural(),
                currencyCode != null ? currencyCode : was.code(),
                currencySymbol != null ? currencySymbol : was.symbol(),
                currencyQualified != null ? currencyQualified : was.qualifiedSymbol(),
                currencySignAfter != null && currencySignAfter);
        String name = cityName != null ? cityName : old.getCityName();
        double cash = foundingCash != null ? foundingCash : old.getCash();
        Founding f = new Founding(name, money, cash,
                foundingReserveUsd != null ? foundingReserveUsd : old.getReserveUsd(),
                meanInflation,
                worldSeed != null ? worldSeed : Founding.derivedWorldSeed(name, cash, landOwned, month));
        // On the real Earth (0.7.121): its spot and data, on the seed above. A save that does not say where, or names
        // data that is not here, the load refuses before it reads this (earthProblem()).
        if (World.Kind.EARTH.name().equals(worldKind) && earthLat != null && earthLon != null && earthLat >= -90 && earthLat <= 90
                && Double.isFinite(earthLon) && earthData != null && !earthData.isBlank()) {
            f = f.withWorldKey(World.Key.earth(f.getWorldSeed(), earthLat, earthLon, earthData));
        }
        // The path of the world beyond the city (WN1): a missing or unknown one reads as the default, as a missing seed does.
        Nations.Path path = Nations.DEFAULT_PATH;
        if (worldPath != null) {
            try {
                path = Nations.Path.valueOf(worldPath);
            } catch (IllegalArgumentException e) {
                path = Nations.DEFAULT_PATH;
            }
        }
        f = f.withPath(path, pathSeed != null ? pathSeed : Nations.DEFAULT_SEED);
        // The 1900 way (R1b): a save without the key was founded the default way.
        f = f.withUnfitted(Boolean.TRUE.equals(foundedUnfitted)).withRate(Denomination.foundingRate(denomination));
        return f;
    }

    /** The world seed as saved, or null on a save from before 0.7.56 - which getFounding() derives one for. */
    public Long getWorldSeed() { return worldSeed; }

    /** The world's kind as saved (0.7.121): "EARTH" on a city founded on the real Earth, null on a generated world's and on every save before 0.7.121. */
    public String getWorldKind() { return worldKind; }

    /** Whether the save is a city on the real Earth (0.7.121): worldKind EARTH. A kind this build does not know is neither, and the load refuses it (earthProblem()). */
    public boolean isOnEarth() { return World.Kind.EARTH.name().equals(worldKind); }

    /** The Earth's spot as saved, latitude in degrees (0.7.121); null on a generated world. */
    public Double getEarthLat() { return earthLat; }

    /** ...its longitude. */
    public Double getEarthLon() { return earthLon; }

    /** The Earth's data the city was drawn from, by identity ("earth-2:<hash>", 0.7.121); null on a generated world. */
    public String getEarthData() { return earthData; }

    /** The path of the world beyond the city as saved (WN1): "HISTORICAL" or "RANDOM", null on a save from before it. */
    public String getWorldPath() { return worldPath; }

    /** The path's seed as saved (WN1); null on a save from before it. */
    public Long getPathSeed() { return pathSeed; }

    /**
     * Why this save's world cannot be read here, or null (0.7.121): a kind
     * this build does not know, or an Earth city whose spot is missing or
     * whose data is not this build's or not here, or (0.7.127) that was saved
     * before ice was a kind of ground (EarthSite.loadProblem(), ICE_FORMAT),
     * or (0.8.12) before its fields were drawn on the geology
     * (DEPOSITS_FORMAT).
     * Null on a generated world. Game's load refuses it with these words.
     */
    public String earthProblem() {
        if (worldKind == null) return null;
        if (!World.Kind.EARTH.name().equals(worldKind)) return "This city stands on a world this build does not know (" + worldKind + ").";
        return EarthSite.loadProblem(earthData, earthLat, earthLon, saveFormat);
    }

    /** The city's name as saved, or null on a save from before 0.7.10. */
    public String getCityName() { return cityName; }

    /**
     * The last month the treasury closed: opening, closing, raised, repaid,
     * surplus, and whether it happened at all. See Game.takeTreasuryMonth().
     *
     * An array rather than six fields because it is one fact - a month - and
     * six loose doubles in this class is six chances to save five of them.
     */
    private double[] treasuryMonth;

    public void setTreasuryMonth(double[] state) { this.treasuryMonth = state; }
    public double[] getTreasuryMonth()           { return treasuryMonth; }

    /**
     * The treasury's journal: the non-budget movements by name, last month
     * (what the bridge shows) and the month in progress, as two pairs of
     * parallel arrays - a label and its amount in thousands, signed as the
     * treasury sees it. Two pairs for the same reason sectorBooks has a
     * "before": the bridge is shown for the month that has ended, and a city
     * saved between two presses has already moved cash the next strike will
     * count. See TreasuryJournal.
     *
     * Absent from a save written before 2026-09-18, which loads with both
     * months empty - the right journal for a city whose movements nobody
     * wrote down - so SAVE_FORMAT does not move.
     */
    private String[] treasuryJournalLabels;
    private double[] treasuryJournalAmounts;
    private String[] treasuryJournalPendingLabels;
    private double[] treasuryJournalPendingAmounts;

    /**
     * What the treasury has raised by issuing paper since the last strike -
     * Game.treasuryRaisedSoFar - carried for the reason cityCapitalSpending
     * is: a city saved between two presses has already raised what the next
     * strike counts. Zero on an older save, which is what its bridge read.
     */
    private double treasuryRaisedPending;

    /**
     * The gain on paper the treasury has retired since the last strike -
     * Game.retiredGainSoFar (CD3), the carrying value less the price paid -
     * carried for the same reason: a city saved between two presses, after a
     * buyback, has already retired what the next strike counts. Zero on a
     * save with none.
     */
    private double retiredGainPending;

    /**
     * The month's interest expense on each kind of paper, in DebtManager.BOOK_KINDS' order -
     * DebtManager.interestByKind (CD6), the rows of the budget's interest line the Government tab's
     * grid reads after the month. A flow the list of paper cannot give back (a bill that fell due,
     * a dollar piece struck at the month's rate), so it is carried. Null on a save without it,
     * which reads as zeros.
     */
    private double[] interestBookedByKind;

    /** Total interest expense the ledger booked. Older saves carry the breakdown by kind. */
    private Double interestBooked;

    public void setInterestBooked(double booked) { interestBooked = booked; }
    public Double getInterestBooked()            { return interestBooked; }

    /** Student-loan principal flows at settlement, and baskets bought with food vouchers at the last sale. */
    private double studentLoansLent, studentLoansRepaid, studentLoansWrittenOff, fedByAssistance;

    public void setStudentLoanFlows(double lent, double repaid, double writtenOff) {
        studentLoansLent = lent;
        studentLoansRepaid = repaid;
        studentLoansWrittenOff = writtenOff;
    }
    public double getStudentLoansLent()       { return studentLoansLent; }
    public double getStudentLoansRepaid()     { return studentLoansRepaid; }
    public double getStudentLoansWrittenOff() { return studentLoansWrittenOff; }

    public void setFedByAssistance(double baskets) { fedByAssistance = baskets; }
    public double getFedByAssistance()             { return fedByAssistance; }

    /**
     * The curve as the months behind it stood (CD6): one row a month, the newest DebtManager.CURVE_KEPT -
     * [month, the dial, the city's zero rates at DebtManager.CURVE_TENORS, the world's at the same tenors] -
     * DebtManager.curveBookToSave(). The "a year ago" and "two years ago" lines of Your rate, which the
     * curve of today cannot give back. Null on a save without it, which starts a book afresh at the next
     * month's close.
     */
    private double[][] curveBook;

    /**
     * The city's own paper its bank has taken and not yet paid for, with the
     * discount on it - Game.getCityPaperUnsettled() - carried since 2026-09-21
     * because the bank now PAYS for the paper at the settle after the issue,
     * and a city saved in between has been paid for paper its bank has not
     * yet paid for. An older save has neither and reads both as zero: its
     * bank pays nothing for paper issued before that save, which is exactly
     * what every bank did before 0.6.11, so SAVE_FORMAT does not move.
     */
    private double cityPaperUnsettled;
    private double cityDiscountUnsettled;

    public void setCityPaperUnsettled(double cash, double discount) {
        this.cityPaperUnsettled = cash;
        this.cityDiscountUnsettled = discount;
    }
    public double getCityPaperUnsettled()    { return cityPaperUnsettled; }
    public double getCityDiscountUnsettled() { return cityDiscountUnsettled; }

    public void setTreasuryJournal(String[] labels, double[] amounts,
                                   String[] pendingLabels, double[] pendingAmounts) {
        this.treasuryJournalLabels = labels;
        this.treasuryJournalAmounts = amounts;
        this.treasuryJournalPendingLabels = pendingLabels;
        this.treasuryJournalPendingAmounts = pendingAmounts;
    }
    public String[] getTreasuryJournalLabels()         { return treasuryJournalLabels; }
    public double[] getTreasuryJournalAmounts()        { return treasuryJournalAmounts; }
    public String[] getTreasuryJournalPendingLabels()  { return treasuryJournalPendingLabels; }
    public double[] getTreasuryJournalPendingAmounts() { return treasuryJournalPendingAmounts; }
    public void setTreasuryRaisedPending(double v)     { this.treasuryRaisedPending = v; }
    public double getTreasuryRaisedPending()           { return treasuryRaisedPending; }
    public void setRetiredGainPending(double v)        { this.retiredGainPending = v; }
    public double getRetiredGainPending()              { return retiredGainPending; }
    public void setInterestBookedByKind(double[] v)    { this.interestBookedByKind = v; }
    public double[] getInterestBookedByKind()          { return interestBookedByKind; }
    public void setCurveBook(double[][] v)             { this.curveBook = v; }
    public double[][] getCurveBook()                   { return curveBook; }

    /**
     * The government's own month: twenty-three revenue and spending lines, saved
     * and restored as one. See NationalAccounts.governmentToSave() for why
     * every one of them has to be carried rather than rebuilt.
     *
     * Absent from older saves, which keeps whatever the rebuild produced for
     * them - the same partial block they always came back with - so SAVE_FORMAT
     * does not move. See GameVersion, "NOT 20".
     */
    private double[] governmentMonth;

    public void setGovernmentMonth(double[] state) { this.governmentMonth = state; }
    public double[] getGovernmentMonth()           { return governmentMonth; }
    public String getSlotName()               { return slotName; }

    /** Stamped at save time so a save always says which build wrote it. */
    public void stamp(String gameVersion, int saveFormat, long savedAt) {
        this.gameVersion = gameVersion;
        this.saveFormat = saveFormat;
        this.savedAt = savedAt;
    }

    public String getGameVersion() { return gameVersion; }
    public int getSaveFormat()     { return saveFormat; }
    public long getSavedAt()       { return savedAt; }
    public String getSavePairToken() { return savePairToken; }
    void setSavePairToken(String token) { savePairToken = token; }
    public String getCityId() { return cityId; }
    void setCityId(String id) { cityId = id; }
    String getTimelineId() { return timelineId; }
    java.util.Map<String, Integer> getTimelineAncestors() { return timelineAncestors == null ? java.util.Map.of() : timelineAncestors; }
    void setTimeline(String id, java.util.Map<String, Integer> ancestors) {
        timelineId = id;
        timelineAncestors = ancestors == null || ancestors.isEmpty() ? null
                : java.util.Collections.unmodifiableMap(new java.util.TreeMap<>(ancestors));
    }
    SavedTimeline.Origin getHistoryOrigin() { return historyOrigin; }
    void setHistoryOrigin(SavedTimeline.Origin origin) { historyOrigin = origin; }
    SavedTimeline.Session writeSession() {
        if (writeSession == null) writeSession = new SavedTimeline.Session(this, null, false);
        return writeSession;
    }
    void beginLoadedSession(String cityHash) { writeSession = new SavedTimeline.Session(this, cityHash, true); }
    void beginLoadedSession(String cityHash, java.nio.file.Path authority) {
        beginLoadedSession(cityHash, authority, false);
    }
    void beginLoadedSession(String cityHash, java.nio.file.Path authority, boolean historyRepairFork) {
        writeSession = new SavedTimeline.Session(this, cityHash, true, historyRepairFork);
        writeSession.authority(authority, null);
    }
    void loadedRecordingAuthority(java.nio.file.Path folder) {
        java.nio.file.Path physical = SavePaths.canonical(folder);
        writeSession().authority(physical.getParent().getParent(), physical);
    }
    void projectWriteSession(HistorySave history) { if (writeSession != null) writeSession.project(this, history); }

    /** Full interpreted old-schema sources travel with a deferred first write, including a Save As destination. */
    private transient java.util.List<SavedHistory.Reference> interpretedHistorySources = java.util.List.of();

    java.util.List<SavedHistory.Reference> interpretedHistorySources() {
        return interpretedHistorySources == null ? java.util.List.of() : interpretedHistorySources;
    }

    void setInterpretedHistorySources(java.util.List<SavedHistory.Reference> sources) {
        interpretedHistorySources = java.util.List.copyOf(sources);
    }

    /**
     * Raw immutable founding fields, before getFounding's mutable legacy defaults are applied.
     * Two legacy cities with identical tuples cannot be distinguished: those saves recorded no separate identity.
     */
    String legacyCityId() {
        if (cityId != null) return cityId;
        return legacyCityId(new Object[]{cityName, currencyName, currencyPlural, currencyCode,
                currencySymbol, currencyQualified, currencySignAfter, foundingCash, foundingReserveUsd,
                worldSeed, worldKind, earthLat, earthLon, earthData, worldPath, pathSeed, foundedUnfitted});
    }

    /** The same raw founding projection is available to streaming recording metadata, without rebuilding a city. */
    static String legacyCityId(Object[] founding) {
        try {
            var bytes = new java.io.ByteArrayOutputStream();
            try (var tuple = new java.io.DataOutputStream(bytes)) {
                tuple.writeUTF("Civic Ledger legacy founding identity v1");
                for (Object value : founding) {
                    if (value == null) tuple.writeByte(0);
                    else if (value instanceof String text) {
                        tuple.writeByte(1);
                        byte[] utf8 = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                        tuple.writeInt(utf8.length); tuple.write(utf8);
                    } else if (value instanceof Boolean flag) { tuple.writeByte(2); tuple.writeBoolean(flag); }
                    else if (value instanceof Long integer) { tuple.writeByte(3); tuple.writeLong(integer); }
                    else if (value instanceof Double number) { tuple.writeByte(4); tuple.writeLong(Double.doubleToRawLongBits(number)); }
                    else throw new IllegalStateException("Unknown legacy founding field");
                }
            }
            return "legacy-v1-" + java.util.HexFormat.of().formatHex(
                    java.security.MessageDigest.getInstance("SHA-256").digest(bytes.toByteArray()));
        } catch (java.io.IOException | java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /** Only failures about this original disk pair can veto honest legacy adoption. */
    boolean hasRecordedSaveFailure(java.nio.file.Path target, int slot) {
        if (notices == null) return false;
        Notice.SaveContext context = Notice.SaveContext.of(target, cityId == null ? legacyCityId() : cityId);
        for (Notice notice : notices) if (notice != null && !notice.isResolved()
                && java.util.Set.of("autosave", "autosave-attempt", "saved-history").contains(notice.getKey())
                && notice.concernsSave(context, slot)) return true;
        return false;
    }

    public void setHouseholdSavings(double value)  { this.householdSavings = value; }
    public double getHouseholdSavings()            { return householdSavings; }

    public void setLandOwned(double sqFt)          { this.landOwned = sqFt; }
    public void setLandAllocatedSqFt(double sqFt)  { this.landAllocatedSqFt = sqFt; }
    public void setLandFootprintSqFt(double sqFt)  { this.landFootprintSqFt = sqFt; }
    public void setLandBlocksPurchased(int blocks) { this.landBlocksPurchased = blocks; }
    public void setLandPricePerSqFt(double price)  { this.landPricePerSqFt = price; }
    /** The works' ground and the foothill prepared (ET2): LandManager.getWorksSqFt() and getPreparedSqFt(). */
    public void setLandWorks(double worksSqFt, double preparedSqFt) {
        this.landWorksSqFt = worksSqFt;
        this.landPreparedSqFt = preparedSqFt;
    }
    /** The runs' ground (ET4): LandManager.getRunsSqFt(). */
    public void setLandRuns(double runsSqFt) { this.landRunsSqFt = runsSqFt; }

    public double getLandOwned()          { return landOwned; }
    public Double getLandAllocatedSqFt()  { return landAllocatedSqFt; }
    public Double getLandFootprintSqFt()  { return landFootprintSqFt; }
    public int    getLandBlocksPurchased(){ return landBlocksPurchased; }
    public double getLandPricePerSqFt()   { return landPricePerSqFt; }
    /** The works' ground as saved (ET2), or null on a save without it: read from the standing buildings. */
    public Double getLandWorksSqFt()      { return landWorksSqFt; }
    /** The foothill prepared as saved (ET2), or null on a save without it. */
    public Double getLandPreparedSqFt()   { return landPreparedSqFt; }
    /** The runs' ground as saved (ET4), or null on a save without it: read from the standing highways and railway lines. */
    public Double getLandRunsSqFt()       { return landRunsSqFt; }

    public void setIncomeTaxRate(double rate)   { this.incomeTaxRate = rate; }
    public void setPropertyTaxRate(double rate) { this.propertyTaxRate = rate; }

    public double getIncomeTaxRate()   { return incomeTaxRate; }
    public double getPropertyTaxRate() { return propertyTaxRate; }

    public void setUnderConstruction(int[] underConstruction) {
        this.underConstruction = underConstruction;
    }

    //setters
    public void setCash(double money) {
        cash = money;
    }
    
    public void setMonth(int month){
        this.month = month;
    }

    public void setBuildingNum(int i) {
        buildings = new long[i];
    }

    public void setBuildingQuantity(int index, long quantity) {
        if (index < 0 || index >= buildings.length) {
            throw new IllegalArgumentException("Invalid building index: " + index);
        }
        buildings[index] = quantity;
    }
    
    /**
     * The one Gson the two loan lists below go through (GT1, 2026-11-02): a new Gson per fill had to build its reflective
     * adapters for Debt and BusinessDebt again each time, about half a millisecond of the month that autosaves, on the
     * clock. Gson is thread-safe and its adapters are the same, so the JSON is.
     */
    private static final Gson LOANS_GSON = new Gson();

    public void setDebt(List<Debt> debts) {
        this.debts = LOANS_GSON.toJsonTree(debts).getAsJsonArray();
    }
    
    public void setProgress(double[] progress){
        this.progress = progress;
    }
    
    public void setConstructionMaterials(long constructionMaterials){
        this.constructionMaterials = constructionMaterials;
    }
    
    public void setPopulation(long population){
        this.population = population;
    }
    public void setReports(boolean reports){
        this.reports = reports;
    }

    /**
     * The city's inbox.
     *
     * A typed list rather than a JsonArray, because unlike the debts these are
     * one shape and Gson can round-trip them without help. A save written
     * before the inbox existed has no key for this, so Gson leaves the field
     * null - which restoreFrom reads as "nothing had been said to this city
     * yet", and next month whatever is still wrong says it again.
     */
    public void setNotices(java.util.List<Notice> notices){
        // UP1: copies, not the live inbox - markRead() changes a Notice after it is saved.
        this.notices = SaveCopy.list(notices, Notice::copy);
    }

    /** The alert row's standings and the month they were taken (UX3): copies, as the notices are, since a dismissal changes a live one. */
    public void setAlerts(java.util.List<Alerts.Standing> alerts, int taken){
        this.alerts = SaveCopy.list(alerts, Alerts.Standing::copy);
        this.alertsTaken = taken;
    }

    /** The alerts' stories (UX3): copies, for the same reason. */
    public void setAlertStories(java.util.List<Inbox.AlertStory> stories){
        this.alertStories = SaveCopy.list(stories, Inbox.AlertStory::copy);
    }
    public void setGraphs(boolean graphs){
        this.graphs = graphs;
    }
    /** The recording's id (null: never recorded) and whether "Record this city" is on (TR1; see the field). */
    public void setRecording(String id, boolean on){
        this.recordingId = id;
        this.recording = on;
    }

    

    /**
     * Writes the save, and refuses to take the game down with it if it cannot.
     *
     * Returns the outcome instead of swallowing it. The previous version caught
     * IOException, printed "Error saving." to a console no player will ever see,
     * and returned normally - so Game.saveGame() went on to announce "Game
     * successfuly saved." on top of a save that had not happened. Telling
     * someone their city is safe when it is not is worse than not saving at all,
     * because it is the point at which they stop worrying about it.
     *
     * Gson will not serialise NaN or Infinity - it throws
     * IllegalArgumentException rather than writing them - and that throw used
     * to escape all the way out of Game.save(). Which meant one overflowed
     * number anywhere in the city killed the process, from the AUTOSAVE, in the
     * middle of a skip, where the player is not even looking. The city was
     * still perfectly playable; it just could not be written down.
     *
     * Found by the long playtest: an insolvent city rolls its emergency T-Bills
     * at 25% every four months, which is exponential, so given enough centuries
     * the numbers leave what a double can hold. That underlying spiral is a
     * design question and is written up separately. THIS is not: whatever state
     * the city gets into, failing to save is a message, not a crash.
     *
     * Streamed since UP1 (2026-10-22): Gson writes through the file's own
     * buffered stream instead of building the whole text as a String first,
     * and this may run on the save writer's thread (SaveWriter) on a snapshot()
     * of the save. The text is the same, byte for byte. A number JSON cannot
     * hold still comes back as the failure above; the .tmp is gone and the old
     * save untouched.
     */
    public GameFiles.Result saveGame(GameFiles files, int slot) {
        return saveGame(files, slot, null);
    }

    GameFiles.Result saveGame(GameFiles files, int slot, java.util.function.Consumer<String> stage) {
        return saveGame(files, slot, stage, null);
    }

    GameFiles.Result saveGame(GameFiles files, int slot, java.util.function.Consumer<String> stage,
                             SavedGenerations.Publication publication) {
        return files.withWriteLock(files.saveFile(slot), () -> saveGameLocked(files, slot, stage, publication));
    }

    private GameFiles.Result saveGameLocked(GameFiles files, int slot, java.util.function.Consumer<String> stage,
                                            SavedGenerations.Publication publication) {

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        RuntimeException[] unwritable = new RuntimeException[1];

        GameFiles.Result written = files.writeCity(slot, this, stage, out -> {
            try {
                gson.toJson(this, out);
            } catch (com.google.gson.JsonIOException e) {
                // Gson wraps the Writer's IOException: that is the disk's failure,
                // not the city's numbers.
                if (e.getCause() instanceof java.io.IOException io) throw io;
                unwritable[0] = e;
                throw e;
            } catch (RuntimeException e) {
                unwritable[0] = e;
                throw e;
            }
        }, publication);

        if (unwritable[0] != null) {
            return GameFiles.Result.refused(files.saveFile(slot),
                    "the city's numbers cannot be written down"
                    + describeUnwritable()
                    + " (" + unwritable[0].getClass().getSimpleName() + ")");
        }

        return written;
    }

    /**
     * A copy of this save for the writer thread (UP1, 2026-10-22): the object
     * itself, shallow, plus a copy of every array or list DataSave mutates in
     * place. That is only buildings[] (setBuildingQuantity writes it element by
     * element); every other field is replaced whole by its setter on the next
     * save, so the clone can share what the original held when it was taken.
     *
     * That is safe because of what the setters guarantee: a setter keeps no
     * reference to anything the model still holds. One that takes an array,
     * list, map or state object keeps a copy of it (a clone for an array,
     * SaveCopy for a list or map, copy() on a state class whose lists or
     * records the model changes in place), or is handed a fresh object by its
     * producer (a toSaveArray(), a toState() that builds one). A new setter
     * follows the same rule. SaveSlotCheck's section 7c holds it: it walks two
     * snapshots of a grown city, taken back to back, the way Gson would, and
     * finds no mutable object in both (7c.1), and fills the states a city does
     * not reach by itself and finds the same of their setters (7c.1b).
     */
    public DataSave snapshot() {
        try {
            DataSave copy = (DataSave) super.clone();
            if (buildings != null) copy.buildings = buildings.clone();
            if (licenceFees != null) copy.licenceFees = java.util.Collections.unmodifiableMap(new java.util.TreeMap<>(licenceFees));
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Names the field that broke, if it can find it.
     *
     * "Could not save" is a dead end for whoever reads the log; "cash is
     * Infinity" is a bug report. Reflection rather than an enumerated list on
     * purpose - this runs once, on a path that has already failed, and a list
     * would go stale the next time a field is added.
     */
    String describeUnwritable() {

        StringBuilder found = new StringBuilder();

        for (java.lang.reflect.Field field : DataSave.class.getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object value = field.get(this);

                if (value instanceof Double d && !Double.isFinite(d)) {
                    append(found, field.getName(), d);
                } else if (value instanceof double[] array) {
                    for (int i = 0; i < array.length; i++) {
                        if (!Double.isFinite(array[i])) {
                            append(found, field.getName() + "[" + i + "]", array[i]);
                        }
                    }
                }
            } catch (Exception | LinkageError ignored) {
                // A field that will not answer is not worth failing over twice.
            }
        }

        return (found.length() == 0) ? "" : ": " + found;
    }

    private void append(StringBuilder sb, String name, double value) {
        if (sb.length() > 0) sb.append(", ");
        if (sb.length() < 200) sb.append(name).append(" is ").append(value);
    }


  
    /* ------------------------- construction, by id ------------------------- */

    /**
     * THE ORDER THE CITY'S BUILDINGS STAND IN (0.7.43): their template ids in
     * BuildingManager's list, which is the order each was first bought. The
     * stacks are restored by id, so a reloaded city stood its sites in id
     * order and shared the month's crews out in a different order from the
     * city it was saved from - the same work to the last bit only by luck
     * (ConstructionControlCheck's twin parted at 1e-16 once the luck ran out).
     * A save without it restores in id order, as it always did.
     */
    private int[] stackOrder;

    public void setStackOrder(int[] templateIds) { this.stackOrder = templateIds; }
    public int[] getStackOrder() { return stackOrder; }

    public void setConstructionById(long[] underConstruction, double[] progress, double[] materialsOwed, double[] contractValue) {
        this.underConstructionById = underConstruction;
        this.constructionProgressById = progress;
        this.materialsOwedById = materialsOwed;
        this.contractValueById = contractValue;
    }

    /**
     * Each site's work on the foreign crews' book in points, by template id (REV-FC2, the second review;
     * BuildingsStacks.abroadClaim, BuildingManager.abroadOwedOf()), only the sites with some, and written always, an
     * empty map when none: so a save without the key is a save from before it, whose sites with points owed claim his
     * book in proportion to them - a cancel takes its share of his book, as FC1b took its points left. No format bump.
     */
    private java.util.Map<Integer, Double> abroadOwedById;

    public void setAbroadOwedById(java.util.Map<Integer, Double> byId) {
        this.abroadOwedById = byId == null ? new java.util.TreeMap<>() : byId;
    }

    /** The points by template id, empty for a save with none abroad, null for a save from before the key. */
    public java.util.Map<Integer, Double> getAbroadOwedById() { return abroadOwedById; }

    /**
     * ...and the same sites' claims in their own unit (R1g; BuildingManager.getAbroadClaimById()): the shares the premium his
     * payers paid is earned by, to the bit, where the points are the claims rescaled to his book. Written always, an empty
     * map when none; a save without the key reads the points as the claims, the same shares. No format bump.
     */
    private java.util.Map<Integer, Double> abroadClaimById;

    public void setAbroadClaimById(java.util.Map<Integer, Double> byId) {
        this.abroadClaimById = byId == null ? new java.util.TreeMap<>() : byId;
    }

    /** The claims by template id, empty for a save with none abroad, null for a save from before the key. */
    public java.util.Map<Integer, Double> getAbroadClaimById() { return abroadClaimById; }

    /**
     * The buildings still WITHOUT a piece of equipment, by template id and then by the piece's id (R1; BuildingsStacks' unfitted counts), written
     * only for the stacks that have any: null, or empty, is every building fitted. A save from before R1 has no key, which Gson leaves alone, and
     * so reads as every building fitted, as it ran: no format bump.
     */
    private java.util.Map<Integer, java.util.Map<String, Long>> unfittedById;

    public void setUnfittedById(java.util.Map<Integer, java.util.Map<String, Long>> byId) {
        this.unfittedById = byId == null || byId.isEmpty() ? null : byId;
    }

    /** The unfitted counts the save carries by template id, or an empty map for a save with none (every building fitted). */
    public java.util.Map<Integer, java.util.Map<String, Long>> getUnfittedById() {
        return unfittedById == null ? java.util.Map.of() : unfittedById;
    }

    /**
     * The equipment each site's orders froze, by template id (R1e; BuildingsStacks' lots: so many buildings, the pieces they come
     * without), written only for the sites that have a lot, so only a city founded the 1900 way ever writes the key. A save without it,
     * every save from before R1e and every city founded the default way, reads every building on site as the whole template, its pieces
     * decided at the finish, as it was ordered and paid for: Gson leaves a missing key alone, no format bump.
     */
    private java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> lotsById;

    public void setLotsById(java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> byId) {
        this.lotsById = byId == null || byId.isEmpty() ? null : byId;
    }

    /** The lots the save carries by template id, or an empty map for a save with none (every building on site loose). */
    public java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> getLotsById() {
        return lotsById == null ? java.util.Map.of() : lotsById;
    }

    /**
     * The recipes the two parts of a stack run (R1c; Recipes), by template id: [the fitted part's recipe id, the unfitted part's], written only for a
     * template where a part runs a recipe other than the default, so only a city founded the 1900 way ever writes the key. A save without one, which
     * is every save from before R1c and every city founded the default way, reads as every building on its default: Gson leaves a missing key alone,
     * so no format bump.
     */
    private java.util.Map<Integer, java.util.List<String>> recipeChoices;

    /** The last captured royalty per installed building, by template id; a saved flow for standing readers (R2c). */
    private java.util.Map<Integer, Double> licenceFees;

    public void setLicenceFees(java.util.Map<Integer, Double> byId) {
        licenceFees = byId == null || byId.isEmpty() ? null : java.util.Collections.unmodifiableMap(new java.util.TreeMap<>(byId));
    }

    public java.util.Map<Integer, Double> getLicenceFees() {
        return licenceFees == null ? java.util.Map.of() : licenceFees;
    }

    /**
     * The bill on the city's own patented works (R2c-P; LicenceFees.capturePublic()): what production accrued, to be paid at the next strike, and
     * what the last strike paid. A save from before reads 0 for both, the bill it never accrued, so no format bump.
     */
    private Double publicIpPending, publicIpPaid;

    public double getPublicIpPending() { return publicIpPending == null ? 0 : publicIpPending; }
    /** Stores the amount owed, null (no key in the file) for 0, a figure not finite or below 0 (R2c-P). */
    public void setPublicIpPending(double amount) { publicIpPending = Double.isFinite(amount) && amount > 0 ? amount : null; }
    public double getPublicIpPaid() { return publicIpPaid == null ? 0 : publicIpPaid; }
    /** Stores the amount last paid, null (no key in the file) for 0, a figure not finite or below 0 (R2c-P). */
    public void setPublicIpPaid(double amount) { publicIpPaid = Double.isFinite(amount) && amount > 0 ? amount : null; }

    public void setRecipeChoices(java.util.Map<Integer, java.util.List<String>> byId) {
        this.recipeChoices = byId == null || byId.isEmpty() ? null : byId;
    }

    /** The recipe choices the save carries by template id, or an empty map for a save with none (every building on its default). */
    public java.util.Map<Integer, java.util.List<String>> getRecipeChoices() {
        return recipeChoices == null ? java.util.Map.of() : recipeChoices;
    }

    /**
     * The 1900 home's walk (R1g; Recipes, THE HOME'S COST MOVES WITH WAGES): the last Recipes.PAY_MONTHS months' pay index, oldest first, and the
     * game month of the newest, written only for a city founded the 1900 way with the walk on. A save without them, every save from before R1g
     * and every city founded the default way, starts the walk afresh at the loaded month, its window that month's pay index alone, filled over
     * the next eleven: Gson leaves a missing key alone, so no format bump (a 1900 city saved before R1g had no dated homes to read wrongly).
     */
    private double[] homePayIndices;
    private Integer homePayMonth;

    /** Stores the walk's months and the month of the newest; null (no key in the file) with none. */
    public void setHomePay(double[] months, int month) {
        homePayIndices = months == null || months.length == 0 ? null : months.clone();
        homePayMonth = homePayIndices == null ? null : month;
    }

    /** The walk's saved months, oldest first, or null for a save with none. */
    public double[] getHomePayIndices() { return homePayIndices == null ? null : homePayIndices.clone(); }

    /** The game month of the newest of getHomePayIndices(), 0 for a save with none. */
    public int getHomePayMonth() { return homePayMonth == null ? 0 : homePayMonth; }
    /**
     * The fittings on site (R1b; Fittings), in the order placed, each with the template, the piece, who ordered it and the points still owed: written
     * only while there is a job, so a city with none writes no key and a save without one reads as none on site. No format bump: Gson leaves a
     * missing key alone, and a city saved before R1b had none.
     */
    private java.util.List<Fittings.Job> fittings;

    /** The jobs to write: a list of the caller's own copies (Fittings.view()), or none. */
    public void setFittings(java.util.List<Fittings.Job> jobs) {
        this.fittings = jobs == null || jobs.isEmpty() ? null : new java.util.ArrayList<>(jobs);
    }

    /** The fittings the save carries, or null for a save with none. */
    public java.util.List<Fittings.Job> getFittings() { return fittings; }

    /**
     * The city's research (R3; Research): the grants by field name, the posts the month struck by field name, the work piled by code and the
     * discoveries found here by code with the month each was found, in the order found. Written only while the city has any (Research.isEmpty()
     * is false), so a city with none writes no key and a save without one reads as an empty research. No format bump: Gson leaves a missing key
     * alone, and no city before R3 had any. Keyed by name and by code and never by an ordinal. The month's bill is carried with it (the pay of the
     * posts and the laboratories' other costs, as advanceDemographics() struck them): a flow cannot be reconstructed from the state a month ended
     * in, and the load path would otherwise read the fill the month ended on (the transit bill's note, Game.rebuildSimulationState()).
     */
    public static final class ResearchRecord {
        public java.util.Map<String, Double> grants = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Integer> posts = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Double> piles = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Integer> found = new java.util.LinkedHashMap<>();
        public double payroll, costs;
        // R4: the prize dials, the pots, the labs' part of the piles, the city's own researchers on each problem last month, the months in a row a
        // field has had a lab too many, and the prize the treasury paid the labs that month (a flow, kept as the bill is). A save from before R4 has none.
        public java.util.Map<String, Double> prizes = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Double> pots = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Double> labPiles = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Double> cityShares = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Integer> labIdleMonths = new java.util.LinkedHashMap<>();
        public double prizePaid;
        // R3b: the month's researchers, idle researchers, open problems, lab researchers and idle lab researchers by field name (only the fields above
        // nothing), which Research.month() struck and a load would otherwise read as 0 until the next. A save from before R3b has none, and reads empty.
        public java.util.Map<String, Double> researchers = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Double> idle = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Integer> open = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Double> labResearchers = new java.util.LinkedHashMap<>();
        public java.util.Map<String, Double> labsIdle = new java.util.LinkedHashMap<>();
    }

    private ResearchRecord research;

    /**
     * The research to write with the month's bill (EconomyManager.getResearchPayroll(), getResearchCosts()), or none: a city that has no grant, post,
     * pile or find and no researcher this month writes no key. R3b: one with nothing of its own but its faculty's researchers (a city founded the default
     * way with a University and no grant) writes them, or a load would show none until the next month.
     */
    public void setResearch(Research r, double payroll, double costs) {
        setResearch(r, payroll, costs, 0);
    }

    /** ...and with the prize the treasury paid the labs that month (R4), after the prize dials, the pots, the labs' piles, the city's shares and the idle counts, which Research gives. */
    public void setResearch(Research r, double payroll, double costs, double prizePaid) {
        if (r == null || (r.isEmpty() && !r.hasMonthCounts())) {
            this.research = null;
            return;
        }
        ResearchRecord record = new ResearchRecord();
        record.grants.putAll(r.grantsForSave());
        record.posts.putAll(r.postsForSave());
        record.piles.putAll(r.piles());
        record.found.putAll(r.foundHere());
        record.payroll = payroll;
        record.costs = costs;
        record.prizes.putAll(r.prizesForSave());
        record.pots.putAll(r.potsForSave());
        record.labPiles.putAll(r.labPilesForSave());
        record.cityShares.putAll(r.citySharesForSave());
        record.labIdleMonths.putAll(r.labIdleMonthsForSave());
        record.prizePaid = prizePaid;
        record.researchers.putAll(r.researchersForSave());
        record.idle.putAll(r.idleForSave());
        record.open.putAll(r.openForSave());
        record.labResearchers.putAll(r.labResearchersForSave());
        record.labsIdle.putAll(r.labsIdleForSave());
        this.research = record;
    }

    /** The research the save carries, or null for a save with none. */
    public ResearchRecord getResearch() { return research; }

    /** False on a save that kept one order book for the whole city. */
    public boolean hasContractsById() { return contractValueById != null; }

    public void setContractRecords(java.util.List<BuildingManager.ContractRecord> records) { this.contractRecords = records; }
    /** Null on a save from before 0.7.19. */
    public java.util.List<BuildingManager.ContractRecord> getContractRecords() { return contractRecords; }

    public void setFoundingEndowments(long endowments) { this.foundingEndowments = endowments; }
    /** The founding endowments as saved, or 1 on a save without the figure (FW9). */
    public long getFoundingEndowments() { return foundingEndowments != null ? foundingEndowments : 1L; }

    public void setFoundingSchools(FoundingSchools schools) {
        this.foundingSchools = schools == null || schools == FoundingSchools.NONE ? null : schools.name();
    }
    /** The founding schools as saved, or NONE on a save without them (EDU2). */
    public FoundingSchools getFoundingSchools() { return FoundingSchools.read(foundingSchools); }

    // UP1: a copy - toState() is the control's own live state.
    public void setConstructionControl(ConstructionControl.State state) { this.constructionControl = state == null ? null : state.copy(); }
    /** Null on a save from before 0.7.22 (format 27 and older). */
    public ConstructionControl.State getConstructionControl() { return constructionControl; }

    public void setDecisionLog(java.util.List<DecisionLog.Entry> log) { this.decisionLog = log; }
    /** Null on a save from before 0.7.23 (format 28 and older). */
    public java.util.List<DecisionLog.Entry> getDecisionLog() { return decisionLog; }

    public void setAutoBuild(AutoBuilder.State state) { this.autoBuild = state; }
    /** Null on a save from before 0.7.73. */
    public AutoBuilder.State getAutoBuild() { return autoBuild; }

    public void setReserve(StrategicReserve.State state) { this.reserve = state; }
    /** Null on a save from before 0.7.85. */
    public StrategicReserve.State getReserve() { return reserve; }

    public void setPowerBooks(UtilitiesHandler.PowerState state) { this.powerBooks = state; }
    /** Null on a save from before PW1: the founding book. */
    public UtilitiesHandler.PowerState getPowerBooks() { return powerBooks; }

    public void setZoning(Zoning.State state) { this.zoning = state; }
    /** Null on a save from before 0.7.107, or with nothing zoned, no law and no forest cleared. */
    public Zoning.State getZoning() { return zoning; }

    public void setLandmasses(Landmasses.State state) { this.landmasses = state; }

    public Landmasses.State getLandmasses() { return landmasses; }

    public void setBridges(Bridges.State state) { this.bridges = state; }

    /** Null on a save from before ET6, and for a city with no bridge. */
    public Bridges.State getBridges() { return bridges; }

    /** The world market's solved year and state (WN3), copied: all three or none. Pass a null year for a city with no market. */
    public void setWorldMarket(Integer year, double[] prices, double[] scales) {
        boolean has = year != null && prices != null && scales != null;
        this.worldYear = has ? year : null;
        this.worldPrices = has ? prices.clone() : null;
        this.worldScales = has ? scales.clone() : null;
    }

    /** The year the saved world last solved, or null on a save with no world market (older, or no world file). */
    public Integer getWorldYear() { return worldYear; }

    /** The saved mill prices, good-major; null with no market. */
    public double[] getWorldPrices() { return worldPrices; }

    /** The saved supply scales; null with no market. */
    public double[] getWorldScales() { return worldScales; }

    /** The world's moneys' state (WN4), copied; null for none. */
    public void setWorldMoneys(double[] state) { this.worldMoneys = state == null ? null : state.clone(); }

    /** The saved world moneys (WorldMoneys.toSaveArray()); null on a save with none (older, or no world file). */
    public double[] getWorldMoneys() { return worldMoneys; }

    /** The eight central banks' policy rates' state (XR4), copied; null for none. */
    public void setPolicyRates(double[] state) { this.policyRates = state == null ? null : state.clone(); }

    /** The saved policy rates (PolicyRates.toSaveArray()); null on a save with none (older, or no world file). */
    public double[] getPolicyRates() { return policyRates; }

    /** The city's trade by partner (WN3), the producer's fresh state. */
    public void setPartnerTrade(PartnerTrade.State state) { this.partnerTrade = state; }

    /** Null on a save with no world market. */
    public PartnerTrade.State getPartnerTrade() { return partnerTrade; }

    public void setPortMonth(Ports.State state) { this.portMonth = state; }
    /** Null on a save from before 0.7.86. */
    public Ports.State getPortMonth() { return portMonth; }

    /** False for a save written before the format changed. */
    public boolean hasConstructionById() {
        return underConstructionById != null && constructionProgressById != null;
    }

    public int getConstructionByIdLength() {
        return (underConstructionById == null) ? 0 : underConstructionById.length;
    }

    public long getUnderConstructionById(int templateId) {
        return (underConstructionById == null
                || templateId < 0
                || templateId >= underConstructionById.length)
                ? 0 : underConstructionById[templateId];
    }

    public double getConstructionProgressById(int templateId) {
        return (constructionProgressById == null
                || templateId < 0
                || templateId >= constructionProgressById.length)
                ? 0 : constructionProgressById[templateId];
    }

    public double getContractValueById(int templateId) {
        return (contractValueById == null
                || templateId < 0
                || templateId >= contractValueById.length)
                ? 0 : contractValueById[templateId];
    }

    /** Zero on a save that has no record: its orders drew their material the day they were placed. */
    public double getMaterialsOwedById(int templateId) {
        return (materialsOwedById == null
                || templateId < 0
                || templateId >= materialsOwedById.length)
                ? 0 : materialsOwedById[templateId];
    }

    /* ------------------------ charged, not derived ------------------------ */

    public void setPropertyTaxCharged(double value) { this.propertyTaxCharged = value; }
    public double getPropertyTaxCharged()           { return propertyTaxCharged; }

    public void setCityInterestAccrued(double value) { this.cityInterestAccrued = value; }
    public double getCityInterestAccrued()           { return cityInterestAccrued; }

    public void setCityForeignInterest(double value) { this.cityForeignInterest = value; }
    public double getCityForeignInterest()           { return cityForeignInterest; }

    public void setWorkforce(long workforce) { this.workforce = workforce; }

    /** -1 when the save predates this field. */
    public long getWorkforce()              { return workforce; }

    /** The city's land on the world, whole (0.7.57; on the block grid since 0.7.67, format 32): see land and ore above. */
    public void setCityLand(double[] centre, double[][] centreRects, double[][] holdings, double[][] partFields,
                            double[][] converted, double[][] offers, int nextOfferId,
                            double[] depletion, double[] worldTotals, double worldSeaTheta) {
        this.landCentre = centre;
        this.landCentreRects = centreRects;
        this.landHoldings = holdings;
        this.landPartFields = partFields;
        this.landConverted = converted;
        this.landLanes = null;
        this.landPurchases = null;
        this.landOffers = offers;
        this.nextOfferId = nextOfferId;
        this.depletion = depletion;
        this.worldTotals = worldTotals;
        this.worldSeaTheta = worldSeaTheta;
    }

    /**
     * The city's ground by relief and shallow sea (ET1): the centre's, a row for each purchase and a row for each offer
     * standing, each CityLand.RELIEF_AREAS figures in km2 (CityLand.centreReliefState(), holdingsReliefState(),
     * LandMarket.getOffersReliefState()). Written beside the land, never inside its rows.
     */
    public void setCityLandRelief(double[] centre, double[][] holdings, double[][] offers) {
        this.landCentreRelief = centre;
        this.landHoldingsRelief = holdings;
        this.landOffersRelief = offers;
    }

    /** Who sells each offer standing (WN5; LandMarket.getOffersSellersState()), a row for each of landOffers; null for none. Written beside the land, never inside its rows. */
    public void setLandOffersSellers(double[][] offers) {
        this.landOffersSellers = offers;
    }

    /** What the city has bought from each nation, in km2 and in thousands of US dollars (WN5; Game.getLandBoughtKm2()): a figure for each nation of the world file and index 0 for the purchases with no seller named; null for none. */
    public void setLandBought(double[] km2, double[] usd) {
        this.landBoughtKm2 = km2;
        this.landBoughtUsd = usd;
    }

    /** The centre's record: 24 wide in format 32, 25 (with a half-side) in format 31. */
    public double[] getLandCentre()         { return landCentre; }
    /** The centre's blocks (format 32). */
    public double[][] getLandCentreRects()  { return landCentreRects; }
    /** The purchases since, 31 wide (format 32). */
    public double[][] getLandHoldings()     { return landHoldings; }
    /** The fields held in part (format 32), or null. */
    public double[][] getLandPartFields()   { return landPartFields; }
    /** A converted city's purchase history (format 32), or null. */
    public double[][] getLandConverted()    { return landConverted; }
    /** A format-31 save's lanes: read only to convert. */
    public double[] getLandLanes()          { return landLanes; }
    /** A format-31 save's purchases, 28 wide: read only to convert. */
    public double[][] getLandPurchases()    { return landPurchases; }
    public double[][] getLandOffers()       { return landOffers; }
    /** The centre's dry ground by relief and shallow sea as saved (ET1), or null on a save from before: all flat. */
    public double[] getLandCentreRelief()   { return landCentreRelief; }
    /** The purchases' relief, a row each in landHoldings' order, or null: all flat. */
    public double[][] getLandHoldingsRelief() { return landHoldingsRelief; }
    /** The offers' relief, a row each in landOffers' order, or null: all flat. */
    public double[][] getLandOffersRelief() { return landOffersRelief; }
    /** The offers' sellers, a row each in landOffers' order, or null: every offer the host's whole (WN5). */
    public double[][] getLandOffersSellers() { return landOffersSellers; }
    /** The km2 bought from each nation (index 0: no seller named), or null for nothing bought (WN5). */
    public double[] getLandBoughtKm2() { return landBoughtKm2; }
    /** ...and the thousands of US dollars paid. */
    public double[] getLandBoughtUsd() { return landBoughtUsd; }
    /** The next offer's id, 1 on a save that has none. */
    public int getNextOfferId()             { return nextOfferId != null ? nextOfferId : 1; }
    public double[] getDepletion()          { return depletion; }

    public void setOilDepletionAtSea(double tonnes) { this.oilDepletionAtSea = tonnes; }
    public void setDepletionByType(double[][] byType) { this.depletionByType = byType; }
    /** E by type as saved (0.7.110), a row per resource or null for the walk's reading; null on a save that carries none. */
    public double[][] getDepletionByType()  { return depletionByType; }
    /** The offshore pool's E as saved (0.7.93), or null on a save from before the two pools. */
    public Double getOilDepletionAtSea()    { return oilDepletionAtSea; }

    public void setLandOldWorldHoldings(int holdings) { this.landOldWorldHoldings = holdings; }
    /** How many holdings hold the old world's fields, as saved (0.7.99), or null on a save from before. */
    public Integer getLandOldWorldHoldings() { return landOldWorldHoldings; }
    public double[] getWorldTotals()        { return worldTotals; }
    /** The world's sea level as stored, or null on a save from before 0.7.57. */
    public Double getWorldSeaTheta()        { return worldSeaTheta; }

    public void setFreshRights(double units) { this.freshRights = units; }
    /** The water rights as saved, or null on a save from before 0.7.59. */
    public Double getFreshRights()          { return freshRights; }

    public void setWaterSettled(double[] state) { this.waterSettled = state; }
    /** The city's water as its last month settled it, or null on a save from before SW2. */
    public double[] getWaterSettled()       { return waterSettled; }

    public void setMapStamp(Long stamp)     { this.mapStamp = stamp; }
    /** The city map's sidecar stamp, or null when the city had no map (or the save is from before 0.7.60). */
    public Long getMapStamp()               { return mapStamp; }

    /** An older save's nine parcels, read by nothing since 0.7.57 but kept to say what the save carried. */
    public double[] getLandListing()        { return landListing; }
    public void setLandMarketPrices(double[] state) { this.landMarketPrices = state; }
    public double[] getLandMarketPrices()   { return landMarketPrices; }
    /** An older save's pool of iron sites, 0 when it carries none: kept only as an obsolete save key. */
    public int getIronDeposits()            { return ironDeposits != null ? ironDeposits : 0; }
    /** ...and its tonnes. */
    public double getIronReserveTonnes()    { return ironReserveTonnes != null ? ironReserveTonnes : 0; }


    /* -------------------------- policy --------------------------
     *
     * The city's two rates and every band and sector offset, plus which sectors
     * the city has undertaken to protect, plus the month's VAT ledger.
     *
     * The ledger is here because it is a FLOW - what each sector sold and what
     * tax it had already paid on its inputs during the month. Nothing about the
     * state the month ended in can reconstruct it, which is the same reason the
     * income statements are carried rather than recomputed.
     */
    private double[] taxPolicyState;

    /**
     * What the households have saved and what they owe, per pay tier.
     *
     * A STOCK. Everything else on the household screen is this month's flow and
     * is rebuilt from the month; savings and debt are the accumulation of every
     * month before it and cannot be. A save without them reloads a city whose
     * families are all suddenly solvent. The array's tail does carry some of
     * the month: the plan and the hunger, and since 0.7.27 (format 30) the
     * share the shops handed over and the hungry at full shelves, which GOING
     * SHORT reads after a load.
     */
    private double[] householdBalance;

    /**
     * The same stock, per CELL of the family matrix - one shape at one tier -
     * since 2026-09-10, when the households became objects (Household,
     * HouseholdBalance). Named cell by cell, so a shape added to the enum
     * cannot read one cell's money into another's; a key this build has no
     * cell for is skipped. The row array above is still written, as the sum
     * of the cells, for a build from before them - which is why neither array
     * moved SAVE_FORMAT. A save without this seeds every cell of a row with
     * the row's position.
     */
    private String[] householdCellKeys;
    private double[] householdCells;

    /** The people the hunger was measured on (REV-MKR2): null on a save from before it, which HouseholdBalance.restoreCells() reads as it read itself. */
    private Double hungerMeasured;

    /**
     * The owner line (BO1): the companies that have an owner family, each with
     * its months at the exchange's floor, keyed by Equity.COMPANIES name. Saved
     * because a family's existence and its run of months at the floor cannot be
     * re-derived from the month's state: the cell holds the shares, not who
     * they were founded by or how long the company has been worth nothing.
     * Null on a save from before BO1, which loads an empty line: the founders'
     * shares stay where they were, incomplete, not wrong (no SAVE_FORMAT bump).
     */
    private java.util.Map<String, Integer> ownerFamilies;

    /**
     * The owner families' adults as the month's census counted them (BO1):
     * FamilyModel's, out of the labour force. Saved because the line can gain
     * a family after the census (a listing at the month's dividends) and lose
     * one (a year at the floor), so the line at the save is not the census's
     * count. Null on a save from before BO1: none.
     */
    private Double ownerAdults;

    /**
     * The bank's cash.
     *
     * A STOCK, and one of MoneyAudit's pools since 2026-09-07, so a save that
     * left it out reloaded a city whose total money supply had changed by
     * however much its bank happened to be holding. It is a single number
     * rather than the whole position because everything else the bank knows -
     * its branches, its deposits, its loan book - is re-read off the city at
     * the top of every month and would be overwritten a tick later anyway.
     */
    private double bankCash;

    /** CBK3: foreign wholesale stock and the financing flows the saved month settled. */
    private double[] bankFunding;
    /** CBK3 banking dials; a missing key reads every rule at its default. */
    private double[] bankRules;
    public void setBankRules(double[] state) { bankRules = state; }
    public double[] getBankRules() { return bankRules; }
    /** The bank's borrowers' shares of each industry's book (LE1, LargeExposures): moved only by the limit, so a save without them reads the size shares. */
    private java.util.Map<String, double[]> largeExposures;
    public void setLargeExposures(java.util.Map<String, double[]> state) { largeExposures = state; }
    public java.util.Map<String, double[]> getLargeExposures() { return largeExposures; }
    /** The lending rules for households (HO4, CreditRules.toSave()), by the dials' order; absent in a save from before them. */
    private double[] creditRules;
    public void setCreditRules(double[] state) { creditRules = state; }
    public double[] getCreditRules() { return creditRules; }
    public void setBankFunding(double[] state) { bankFunding = state; }
    public double[] getBankFunding() { return bankFunding; }

    /**
     * The desk's inventory as the bank carries it (Bank.getSecurities(), FL1): the mark of its last re-mark, the exchange's step. WHY: the load
     * put it back from the quote now (Exchange.markToMarket()), which is the same figure only while nothing has traded since the step; a share
     * traded between steps (SaveFileCheck's fixture) moved the quote of a company the desk held, and the reloaded bank read 28.21 more equity
     * than the one saved. Null on an older save, whose load re-marks from the quote as it always did.
     */
    private Double bankSecurities;


    /**
     * The housing match the month's rent was struck on.
     *
     * Derived, and carried anyway, because it is derived from a stock that has
     * since changed: homes finish construction after the match runs, so
     * recomputing it on load bills a different month's housing.
     */
    private double rentWeight;

    /** The protected sectors, by name, and the month's VAT ledger by name. Since the sector template. */
    private java.util.List<String> subsidisedSectors;
    private SalesTaxLedger.State salesTax;
    /** Every sector's three tax offsets, by name. See TaxPolicy.getSectorOffsets(). */
    private java.util.List<TaxPolicy.SectorOffsets> sectorOffsets;

    public void setSubsidisedSectors(java.util.List<String> keys) { this.subsidisedSectors = keys; }
    public java.util.List<String> getSubsidisedSectors()          { return subsidisedSectors; }
    public void setSalesTax(SalesTaxLedger.State state)           { this.salesTax = state; }
    public SalesTaxLedger.State getSalesTax()                     { return salesTax; }
    public void setSectorOffsets(java.util.List<TaxPolicy.SectorOffsets> o) { this.sectorOffsets = o; }
    public java.util.List<TaxPolicy.SectorOffsets> getSectorOffsets()       { return sectorOffsets; }

    public void setTaxPolicyState(double[] state)  { this.taxPolicyState = state; }
    public double[] getTaxPolicyState()            { return taxPolicyState; }

    public void setHouseholdBalance(double[] state) { this.householdBalance = state; }
    public double[] getHouseholdBalance()           { return householdBalance; }

    public void setHouseholdCells(String[] keys, double[] state) {
        this.householdCellKeys = keys;
        this.householdCells = state;
    }
    public String[] getHouseholdCellKeys() { return householdCellKeys; }
    public double[] getHouseholdCells()    { return householdCells; }

    public void setHungerMeasured(Double people) { this.hungerMeasured = people; }
    public Double getHungerMeasured()            { return hungerMeasured; }

    public void setOwnerFamilies(java.util.Map<String, Integer> line) { this.ownerFamilies = line; }
    public java.util.Map<String, Integer> getOwnerFamilies()          { return ownerFamilies; }
    public void setOwnerAdults(double adults) { this.ownerAdults = adults; }
    public double getOwnerAdults()            { return ownerAdults == null ? 0 : ownerAdults; }

    public void setBankCash(double cash) { this.bankCash = cash; }
    public double getBankCash()          { return bankCash; }

    public void setBankSecurities(Double value) { this.bankSecurities = value; }
    public Double getBankSecurities()           { return bankSecurities; }

    /**
     * The bank's deposit book as the month last set it (FW2, 2026-10-24;
     * F-S1-1): what the families and the businesses had banked when
     * Game.refreshBank() last ran in the month, which the load's own
     * refreshBank() would re-read off the city as it stands after it
     * (Bank.restoreDeposits()). Null in an older save, which keeps the
     * re-read.
     */
    private Double bankHouseholdDeposits, bankSectorDeposits;

    public void setBankDeposits(double household, double sector) {
        this.bankHouseholdDeposits = household;
        this.bankSectorDeposits = sector;
    }
    public Double getBankHouseholdDeposits() { return bankHouseholdDeposits; }
    public Double getBankSectorDeposits()    { return bankSectorDeposits; }

    /**
     * Branches the shareholders have already paid capital for.
     *
     * A COUNTER, and it has to be carried or every reload re-capitalises every
     * branch in the city - which is $32,000 of fresh equity per branch per load,
     * declared to the audit as money arriving from outside, for nothing. Free
     * money for anybody who noticed that saving and loading made their bank
     * stronger.
     */
    private double bankBranchesCapitalised;

    public void setBankBranchesCapitalised(double n) { this.bankBranchesCapitalised = n; }
    public double getBankBranchesCapitalised()       { return bankBranchesCapitalised; }

    /**
     * The bank's profit for the month this save was taken in.
     *
     * A FLOW, and carried for the reason every flow in this file is carried:
     * next month charges tax on it, and nothing about the balance sheet the
     * month ended with can reproduce it.
     */
    private double bankProfitLastMonth;

    public void setBankProfitLastMonth(double v) { this.bankProfitLastMonth = v; }
    public double getBankProfitLastMonth()       { return bankProfitLastMonth; }

    /** What savers were paid. A flow - see Bank.setDepositRate(). */
    private double bankDepositRate;
    public void setBankDepositRate(double v) { this.bankDepositRate = v; }
    public double getBankDepositRate()       { return bankDepositRate; }

    /**
     * The city's foreign position: reserves, the trailing import bill the cover
     * is measured against, how many months have been counted into it, and the
     * exchange rate.
     *
     * All STOCKS, and more than the four named: the cumulative balance is the
     * accumulation of every month that has ever crossed the city's edge and
     * cannot be recovered from the month the save was taken in; the trailing
     * import figure is an average of months that have gone; the vault's
     * dollars, its revaluation and the debt's ride the end of the array. The
     * slots are listed at ForeignAccounts.toSaveArray(). XR7: this includes
     * holdFelt (147), the support already bought under a peg or band; restoring
     * only the held rate would charge its whole gap again the next month.
     */
    // R0f: includes the Canadian gold episode and its exhausted flag (ForeignAccounts slots 156-157).
    private double[] foreignAccounts;

    public void setForeignAccounts(double[] state) { this.foreignAccounts = state; }
    public double[] getForeignAccounts()           { return foreignAccounts; }

    /** Game's ring of the last twelve exchange rates and how full it is (XR1): the year's depreciation the hot money reads. */
    private double[] rateHistory;

    public void setRateHistory(double[] ring) { this.rateHistory = ring; }
    public double[] getRateHistory()          { return rateHistory; }

    /**
     * The central bank's balance sheet (0.7.0), under its own key: the two
     * advances, the paper it holds, reserves and currency, the loss it
     * carries, the remittance it owes, the lifetime totals and the trailing
     * revenue its ceiling is struck on. The slots are listed at
     * CentralBank.toSaveArray(). Null on a save from before it existed, which
     * founds an empty central bank - nothing lent, nothing made - and runs.
     */
    private double[] centralBank;

    public void setCentralBank(double[] state) { this.centralBank = state; }
    public double[] getCentralBank()           { return centralBank; }

    /**
     * What the treasury owes and has not paid (0.7.0): its arrears, as two
     * parallel arrays - the ledger's key ("LINE" or "LINE:sector", see
     * TreasuryLine) and the amount in thousands. Null on an older save, which
     * owes nothing, because the rule that makes arrears did not exist yet.
     */
    private String[] treasuryArrearsKeys;
    private double[] treasuryArrearsAmounts;

    public void setTreasuryArrears(String[] keys, double[] amounts) {
        this.treasuryArrearsKeys = keys;
        this.treasuryArrearsAmounts = amounts;
    }
    public String[] getTreasuryArrearsKeys()    { return treasuryArrearsKeys; }
    public double[] getTreasuryArrearsAmounts() { return treasuryArrearsAmounts; }

    /**
     * The city's standing with foreign lenders: the default scar and how long
     * ago it was earned.
     *
     * Carried because a scar that heals on reload is not a scar - a player who
     * defaulted abroad could otherwise save, load, and find the window open
     * again the same afternoon.
     */
    private double[] foreignStanding;

    public void setForeignStanding(double[] state) { this.foreignStanding = state; }
    public double[] getForeignStanding()           { return foreignStanding; }

    /**
     * The floor under the vault (UX22): {months, share, bought this month, bought since the city began}
     * (VaultFloor.toSaveArray()). A save from before it has no key: the order off.
     */
    private double[] vaultFloor;

    public void setVaultFloor(double[] state) { this.vaultFloor = state; }
    public double[] getVaultFloor()           { return vaultFloor; }

    /**
     * Hot money: how much is here, and how long the city has left to sweat.
     *
     * The stock is the obvious half. The panic clock is the half that would be
     * missed: a city loaded mid-stop with the clock reset would find the money
     * flooding straight back in on a currency it had just run from.
     */
    private double[] capitalFlows;

    public void setCapitalFlows(double[] state) { this.capitalFlows = state; }
    public double[] getCapitalFlows()           { return capitalFlows; }

    /** The words the sudden stop gave when it began (FW6, 2026-10-25): a String the capital flows' array cannot hold, for the Trade screen's card. Null on an older save, which reads it blank. */
    private String capitalFlowsStopReason;

    public void setCapitalFlowsStopReason(String reason) { this.capitalFlowsStopReason = reason; }
    public String getCapitalFlowsStopReason()            { return capitalFlowsStopReason; }

    /**
     * The city's own savings abroad, per sector. See OutwardInvestment.
     * Absent from a save written before 2026-09-10: Gson leaves the field
     * null, restore() refuses it, and the city starts with nothing abroad -
     * which is what every such city had.
     */
    private double[] outwardInvestment;

    public void setOutwardInvestment(double[] state) { this.outwardInvestment = state; }
    public double[] getOutwardInvestment()           { return outwardInvestment; }

    /**
     * The share register, company by company, named. See Equity. Absent from
     * a save written before 2026-09-10 (evening): nobody owned anything, and
     * the companies list on the first month back exactly as a founding city
     * would.
     */
    private String[] equityKeys;
    private double[] equity;

    public void setEquity(String[] keys, double[] state) { this.equityKeys = keys; this.equity = state; }
    public String[] getEquityKeys() { return equityKeys; }
    public double[] getEquity()     { return equity; }

    /** The exchange's quotes, company by company, named. See Exchange. Absent before 2026-09-10 (night); since 0.7.12 round 2 only read, from a save written before the book. */
    private double[] exchange;
    public void setExchange(double[] state) { this.exchange = state; }
    public double[] getExchange()           { return exchange; }

    /** The exchange on its order books (0.7.12 round 2): every company's book with its resting orders, fair value, the split factors and the record. See Exchange.State. Absent from an older save, which reads the dealer's array above. */
    private Exchange.State exchangeState;
    // UP1: a copy - toState() lists the exchange's own books.
    public void setExchangeState(Exchange.State state) { this.exchangeState = state == null ? null : state.copy(); }
    public Exchange.State getExchangeState()           { return exchangeState; }

    /**
     * How often the bank has failed, what its creditors ate (before 0.7.14,
     * when nothing absorbs a hole any more), whether it is frozen right now,
     * and - on the end since 0.7.9 - what the city has put into it in
     * rescues over its life, which a shorter record counts from the load;
     * and after that, since 0.7.14, the holes it failed with, which a
     * shorter record reads as nothing.
     *
     * Not derivable from the sheet - see Bank.solvencyToSave(). Null on a save
     * written before 2026-09-10, which restores as a bank with no record, which
     * is the state those saves already loaded in.
     *
     * NOT a SAVE_FORMAT change: Gson leaves an absent field alone.
     */
    private double[] bankSolvency;

    public void setBankSolvency(double[] state) { this.bankSolvency = state; }
    public double[] getBankSolvency()           { return bankSolvency; }

    /**
     * Doors that were lived in when the month's housing pass ran.
     *
     * A MID-MONTH FACT, and therefore not derivable from the stock the month
     * ended with. CommercialHandler.setOccupiedHomes() clamps what the family
     * model needs against the homes that existed AT THAT MOMENT, deliberately -
     * a landlord cannot let a flat that has not been built yet. Buildings then
     * finish later in the same month, so the load path, re-deriving it against
     * the final stock, clamps against a bigger number and gets a bigger answer.
     *
     * Measured by HousingCheck on a tight city: 1.614 doors let on the reloaded
     * city against the 1.000 the saved one had. Null on a save from before
     * 2026-09-10, which keeps the re-derived figure those saves already loaded.
     */
    private double[] housingOccupancy;

    public void setHousingOccupancy(double[] state) { this.housingOccupancy = state; }
    public double[] getHousingOccupancy()           { return housingOccupancy; }

    /**
     * The bank's last CLOSED month: payroll, upkeep, interest earned, book.
     *
     * Read by the investment advisor when it asks whether another branch would
     * pay for itself, which it asks in the gap between a month opening and
     * anything moving through it - so the live fields are all zero there;
     * since 0.7.19 its last two slots are the month's operating cost and
     * what a branch past the charter carried of it, which the branch rule
     * reads (Bank.laterBranchCost()). See Bank.closeMonth(). Null on an
     * older save, which leaves the advisor with nothing to judge on for one
     * month, exactly as before this existed.
     */
    private double[] bankLastMonth;

    public void setBankLastMonth(double[] state) { this.bankLastMonth = state; }
    public double[] getBankLastMonth()           { return bankLastMonth; }

    /**
     * The record the bank's loan prices are struck from (0.7.7): a year of
     * payroll and upkeep beside the book they served - flows, which no
     * month's end state can give back. See Bank.pricingHistoryToSave(). Null on an
     * older save: the rings start empty and refill a month at a time, and the
     * struck prices themselves come back in bankLastMonth.
     */
    private double[] bankPricingHistory;

    public void setBankPricingHistory(double[] state) { this.bankPricingHistory = state; }
    public double[] getBankPricingHistory()           { return bankPricingHistory; }

    /**
     * What the bank earned after its month's close (0.7.7) - the desk's
     * re-mark, its dividends, the paper it bought from the households -
     * which the next month's taxed profit carries. See Bank.lateProfit(). An
     * older save reads zero: that month's late profit is not taxed, which is
     * what every month was before.
     */
    private double bankLateProfit;

    public void setBankLateProfit(double value) { this.bankLateProfit = value; }
    public double getBankLateProfit()           { return bankLateProfit; }

    /**
     * What the bank has set aside against its books (0.7.8), book by book -
     * each sector's name and Bank.HOUSEHOLD_BOOK to {the allowance, what it
     * held when the month opened, what the month wrote off, whether it is in
     * trouble, and for a sector the share of its book in stage 2}. See
     * Bank.allowanceToSave(). A stock the provision moves
     * every month and no end-of-month state can rebuild the way it was
     * struck. Null on an older save: the load path sets one up from the
     * borrowers as they stand, with no provision (Bank.openAllowance()).
     */
    private java.util.Map<String, double[]> bankAllowance;

    public void setBankAllowance(java.util.Map<String, double[]> state) { this.bankAllowance = state; }
    public java.util.Map<String, double[]> getBankAllowance()           { return bankAllowance; }

    /**
     * The record the bank's capital target is struck from (0.7.8): its worst
     * year of provisions and the rings of the last year's provisions and
     * weighted book, and the owners' year of dividends and buybacks. See
     * Bank.capitalRecordToSave(). Null on an older save: a bank with no
     * record, which holds the standard buffer until it has a year of one.
     */
    private double[] bankCapitalRecord;

    public void setBankCapitalRecord(double[] state) { this.bankCapitalRecord = state; }
    public double[] getBankCapitalRecord()           { return bankCapitalRecord; }

    /**
     * The bank's month, line by line (0.7.8): every flow its income
     * statement, its equity's movement and its funding page read. See
     * Bank.monthLinesToSave(). A reloaded city's Income page read zero until
     * a month was played. Null on an older save, which still does, once.
     */
    private double[] bankMonthLines;
    /** Immutable held book snapshot; its sector arrays are defensively copied by the record. */
    private Bank.HeldBooks bankHeldBooks;

    public void setBankMonthLines(double[] state) { this.bankMonthLines = state; }
    public double[] getBankMonthLines()           { return bankMonthLines; }
    public void setBankHeldBooks(Bank.HeldBooks state) { bankHeldBooks = state; }
    public Bank.HeldBooks getBankHeldBooks() { return bankHeldBooks; }

    /**
     * The bank's year of statements (0.7.9): the months before the one saved,
     * each filed whole at the top of the month after - what the Bank tab's
     * last-month column and its last twelve months are read from. A flow
     * no end of month can give back; see Bank.statementYearToSave(). Absent
     * from an older save, whose year starts with the month it was saved in.
     */
    private double[] bankStatementYear;

    public void setBankStatementYear(double[] state) { this.bankStatementYear = state; }
    public double[] getBankStatementYear()           { return bankStatementYear; }

    /**
     * The bank's balance sheet at the top of each of the last twelve months
     * (0.7.13): every line of it and its loans by sector, what the Balance
     * sheet page's year-ago column is read from. A stock twelve months gone
     * that no end of month can give back; see Bank.sheetYearToSave(). Absent
     * from an older save, whose year-ago column reads "—" until it has
     * lived a year in this build.
     */
    private double[] bankSheetYear;

    public void setBankSheetYear(double[] state) { this.bankSheetYear = state; }
    public double[] getBankSheetYear()           { return bankSheetYear; }

    /**
     * The bank's equity in two parts (0.7.13, round 2): its paid-in capital
     * and its retained earnings at the top of the saved month, by name - the
     * month's own causes are its statement lines (bankMonthLines). Counters
     * no end of month can give back (Bank, ITS EQUITY, IN TWO PARTS). Null on
     * an older save, whose bank shows its equity whole.
     */
    private Double bankPaidInOpening;
    private Double bankRetainedOpening;

    public void setBankPaidInOpening(Double value)   { this.bankPaidInOpening = value; }
    public Double getBankPaidInOpening()             { return bankPaidInOpening; }
    public void setBankRetainedOpening(Double value) { this.bankRetainedOpening = value; }
    public Double getBankRetainedOpening()           { return bankRetainedOpening; }

    /**
     * The city's preferred in its bank (0.7.14), block by block - its par, the
     * month it was issued, the dividend cap a share and its warrants - and
     * the arrears with their record (Bank.preferredRecordToSave()). Null on
     * an older save, whose city held none.
     */
    private java.util.List<Bank.Preferred> bankPreferred;
    private double[] bankPreferredRecord;

    public void setBankPreferred(java.util.List<Bank.Preferred> blocks, double[] record) {
        // UP1: copies - the blocks are the bank's own, and their arrears and par change in place.
        this.bankPreferred = SaveCopy.list(blocks, Bank.Preferred::copy);
        this.bankPreferredRecord = record == null ? null : record.clone();
    }
    public java.util.List<Bank.Preferred> getBankPreferred() { return bankPreferred; }
    public double[] getBankPreferredRecord()                 { return bankPreferredRecord; }

    /**
     * The city's fund (0.7.14), by name (TreasuryFund.State): its cash, its
     * dial, the rescue setting, the bank's pending offer and its clocks, the
     * rescues and the player's orders. Its shares ride the register and its
     * bonds the bonds. Null on an older save, which loads a fund that has not
     * begun - empty, the dial at 0, the rescue on the button.
     */
    private TreasuryFund.State fund;

    // UP1: a copy - toState() lists the fund's own resolutions and orders.
    public void setFund(TreasuryFund.State state) { this.fund = state == null ? null : state.copy(); }
    public TreasuryFund.State getFund()           { return fund; }

    /** The city's debt market as it last struck its rate (0.7.14): DebtManager.marketToSave(). Null on an older save, whose load re-strikes it. */
    private double[] debtMarket;

    public void setDebtMarket(double[] market) { this.debtMarket = market; }
    public double[] getDebtMarket()            { return debtMarket; }

    /** The city's auctions counted (CD2, D33): AuctionTally.toSave(), fourteen slots. Null on a save from before the tally, which loads an empty one. */
    private double[] auctionTally;

    public void setAuctionTally(double[] tally) { this.auctionTally = tally; }
    public double[] getAuctionTally()           { return auctionTally; }

    /**
     * The price basket, its weights, and a year of readings.
     *
     * The index itself could be restruck from today's prices. The YEAR OF
     * HISTORY could not, and without it a reloaded city reports zero inflation
     * for twelve months however fast prices are moving.
     */
    private double[] priceIndex;

    public void setPriceIndex(double[] state) { this.priceIndex = state; }
    public double[] getPriceIndex()           { return priceIndex; }

    /**
     * The anchor (0.7.42): credibility, smoothed inflation, expected
     * inflation, the expected price level and whether it was seeded, then the
     * month's lean, the level its money constants are struck at and (0.7.45)
     * the month's move in credibility - Expectations.toSaveArray(). The level is a
     * compounding stock and cannot be rebuilt from anything else the city
     * holds. Null on an older save, which the load seeds (Expectations.seed())
     * - correct, not wrong, so SAVE_FORMAT did not move.
     */
    private double[] expectations;

    public void setExpectations(double[] state) { this.expectations = state; }
    public double[] getExpectations()           { return expectations; }

    /**
     * The world's price level and what it is rising at.
     *
     * The level is a compounding stock and cannot be rebuilt from anything the
     * city holds; the rate is a walk whose position is the whole of its state.
     * A reloaded city without these starts the world's prices over at founding,
     * which would make three centuries of imported inflation vanish.
     */
    private double[] worldEconomy;

    public void setWorldEconomy(double[] state) { this.worldEconomy = state; }
    public double[] getWorldEconomy()           { return worldEconomy; }

    /*
     * THE RATE THE MONTH WAS TRADED AT, as EconomyManager holds it: the foreign
     * rate times the world's price level, struck at the top of the month and
     * fanned out to the food market and the building manager. Until 2026-09-10
     * the load path restored the rate into DebtManager - "load-path parity,
     * for the third time" - and never into EconomyManager, so a loaded city
     * held the founding 1.0 until the next tick: every import price at its
     * founding value, the balance sheet repricing every building on it, and
     * the next month's GDP 6.8% low. Zero on an older save; Game falls back to
     * recomputing the product, which is within a third of a percent.
     */
    private double tradedExchangeRate;

    public void setTradedExchangeRate(double rate) { this.tradedExchangeRate = rate; }
    public double getTradedExchangeRate()          { return tradedExchangeRate; }

    /**
     * The D$ per US$ the city's goods were struck at (AN1, EconomyManager's
     * THE D$ THE GOODS ARE STRUCK AT): the state the next month's strike
     * moves from, which neither the D$ nor the traded rate above can give
     * back. Zero on a save without it: the next strike is at the D$.
     */
    private double struckRate;

    public void setStruckRate(double rate) { this.struckRate = rate; }
    public double getStruckRate()          { return struckRate; }

    /**
     * The currency's unit and how many reforms it has been through.
     *
     * CARRIED, NOT DERIVED, and it has to be: buildings.json is read fresh in
     * founding dollars every time a game starts, so a reloaded city that did
     * not know it had lopped two zeros would find a House costing a hundred
     * times its real price. Absent (null) means a save from before currency
     * reform existed, which is a city in founding money - exactly what a fresh
     * Denomination already says.
     */
    private double[] denomination;

    public void setDenomination(double[] state) { this.denomination = state; }
    public double[] getDenomination()           { return denomination; }

    /**
     * The zeros each foreign money has dropped since the founding (CUR1,
     * MoneyReform): carried, because a rate cannot say what unit it is shown
     * in. Absent (null), a save from before it, is a world in founding units.
     */
    private java.util.Map<String, Integer> moneyZeros;

    public void setMoneyZeros(java.util.Map<String, Integer> zeros) { this.moneyZeros = zeros; }
    public java.util.Map<String, Integer> getMoneyZeros()           { return moneyZeros; }

    /**
     * The policy rate. A decision, not a derivation - so it has to be carried.
     *
     * BOXED SINCE 0.7.0, so that absent and zero are different answers. It was
     * a double, and the load path could tell a save without the key from one
     * whose player had set the dial to 0% only by restoring a POSITIVE rate -
     * so a 0% dial reloaded as the 3% default. Null now means a save from
     * before the rate was carried, which keeps the default; anything else,
     * zero included, is restored as saved.
     */
    private Double policyRate;

    public void setPolicyRate(double rate) { this.policyRate = rate; }
    /** The rate as saved, or null on a save that did not carry one. */
    public Double getPolicyRate()          { return policyRate; }

    /**
     * Whether the rule held the dial when this was saved (0.7.0) - see
     * DebtManager's autopilot. Null on an older save, which reads as off: the
     * player's hand was on the dial.
     */
    private Boolean policyAutopilot;

    public void setPolicyAutopilot(boolean on) { this.policyAutopilot = on; }
    public boolean getPolicyAutopilot()        { return policyAutopilot != null && policyAutopilot; }

    /**
     * The rule's shadow (ASH2; DebtManager.getRuleShadow()): where the rule
     * has the rate, which the dial follows in whole steps. Null on an older
     * save, which starts it at the dial.
     */
    private Double policyRuleShadow;

    public void setPolicyRuleShadow(double shadow) { this.policyRuleShadow = Double.isFinite(shadow) ? shadow : null; }
    public Double getPolicyRuleShadow()            { return policyRuleShadow; }

    /**
     * What the autopilot aims at (XR2; DebtManager.Aim), by name. Null on an
     * older save, which reads Inflation: the rule it was played under.
     */
    private String policyAim;

    public void setPolicyAim(String name) { this.policyAim = name; }
    public DebtManager.Aim getPolicyAim() {
        if (policyAim != null) {
            try { return DebtManager.Aim.valueOf(policyAim); } catch (IllegalArgumentException ignored) { }
        }
        return DebtManager.Aim.INFLATION;
    }

    /**
     * The spread the dial stands at over the US's rate under a peg (XR2), a
     * fraction a year. Null on an older save, which reads none.
     */
    private Double pegSpread;

    public void setPegSpread(double spread) { this.pegSpread = spread; }
    public double getPegSpread()            { return pegSpread == null ? 0 : pegSpread; }

    /**
     * The treasury's rollover (0.7.13), by name: its setting, the ledger of
     * what it netted from the year's surplus - {month, netted} pairs, so two
     * months cannot net the same surplus twice across a reload - and its
     * record (Rollover.recordToSave()). Null on an older save, which rolls
     * nothing: it was played paying every maturity out of cash.
     */
    private String rolloverMode;
    private double[] rolloverLedger;
    private double[] rolloverRecord;

    public void setRolloverMode(String mode)        { this.rolloverMode = mode; }
    /** The setting as saved; MANUAL for an older save or a name this build does not know. */
    public Rollover.Mode getRolloverMode() {
        if (rolloverMode == null) return Rollover.Mode.MANUAL;
        for (Rollover.Mode m : Rollover.Mode.values()) if (m.name().equals(rolloverMode)) return m;
        return Rollover.Mode.MANUAL;
    }
    public void setRolloverLedger(double[] ledger)  { this.rolloverLedger = ledger; }
    public double[] getRolloverLedger()              { return rolloverLedger; }
    public void setRolloverRecord(double[] record)  { this.rolloverRecord = record; }
    public double[] getRolloverRecord()              { return rolloverRecord; }

    /**
     * ...and the cap its auctions take (CD2, D28), the mode by name and the
     * tail or yield beside it, two plain fields because a cap's Fill it
     * carries no number and Gson writes no NaN (CapSetting). Null and 0 on a
     * save without them, which read as the default: fair plus a point.
     */
    private String rolloverCapMode;
    private double rolloverCapValue;

    public void setRolloverCap(Auction.Cap cap) {
        CapSetting.Saved saved = CapSetting.save(cap);
        this.rolloverCapMode = saved.mode;
        this.rolloverCapValue = saved.value;
    }
    public Auction.Cap getRolloverCap() {
        return CapSetting.restore(rolloverCapMode == null ? null : new CapSetting.Saved(rolloverCapMode, rolloverCapValue));
    }

    /**
     * How the land office pays (0.7.6) - Game.isLandPaidFromVault(): true out
     * of the vault's dollars, false converting cash. The player's choice, under
     * its own key. Null on an older save, which reads as converting - the
     * default, and the only way land was ever paid for before the toggle.
     */
    private Boolean landPaidFromVault;

    public void setLandPaidFromVault(boolean fromVault) { this.landPaidFromVault = fromVault; }
    public boolean getLandPaidFromVault()               { return landPaidFromVault != null && landPaidFromVault; }

    /**
     * The land bought since the last press, which the month to come books
     * (LPM1, 2026-11-30): what the city paid for it
     * (LandManager.getLandPurchasesThisMonth()), then the part bought abroad as
     * ForeignAccounts.landMonthForSave() has it. One key, so the budget's land
     * line and its dollars come back together. Null on an older save, which
     * reads as none bought - what every load read until it.
     */
    private double[] landMonth;

    public void setLandMonth(double paid, double[] abroad) {
        landMonth = new double[1 + abroad.length];
        landMonth[0] = paid;
        System.arraycopy(abroad, 0, landMonth, 1, abroad.length);
    }
    public double getLandPaidSinceThePress()    { return landMonth == null || landMonth.length == 0 ? 0 : Math.max(0, landMonth[0]); }
    public double[] getLandAbroadSinceThePress() { return landMonth == null || landMonth.length < 2 ? null : java.util.Arrays.copyOfRange(landMonth, 1, landMonth.length); }

    /**
     * The inflation target the rule aims at (0.7.4) - DebtManager
     * .getInflationTarget(). Under its own key, beside the autopilot, because
     * it is the player's decision and not a position. Boxed so a save
     * without the key is told apart from a target of 0: an older save reads
     * null, which is DebtManager.DEFAULT_INFLATION_TARGET - the 2% constant
     * every city had before the dial.
     */
    private Double inflationTarget;

    public void setInflationTarget(double target) { this.inflationTarget = target; }
    /** The target as saved, or null on a save from before the dial. */
    public Double getInflationTarget()            { return inflationTarget; }

    /**
     * How strictly the rule holds the target (0.7.52) - DebtManager
     * .getStrictness(), by name, beside the target for the same reason. Null
     * on an older save, which reads STANDARD: the rule it was played under,
     * so no format bump.
     */
    private String policyStrictness;

    public void setPolicyStrictness(String name) { this.policyStrictness = name; }
    /** The strictness as saved; STANDARD for an older save or a name this build does not know. */
    public DebtManager.Strictness getPolicyStrictness() { return DebtManager.Strictness.named(policyStrictness); }

    /**
     * The central bank's holdings dial (0.7.1): the share of the city's term
     * paper it aims to hold - CentralBank.getTargetShare(). Under its own key
     * rather than in the balance sheet's array, because it is the player's
     * decision and not the bank's position. An old save reads 0: a central
     * bank that holds nothing, which is what every one did before 0.7.1.
     */
    private double qeTargetShare;

    public void setQeTargetShare(double share) { this.qeTargetShare = share; }
    public double getQeTargetShare()           { return qeTargetShare; }

    /**
     * The holdings' rules beside the dial (CBK2): the pace, how the book shrinks,
     * the auction share and the law on direct purchases, in HoldingsRules.Dial's
     * order. A save from before CBK2 has no key and reads every rule at its
     * default, which moves the city as it moved.
     */
    private double[] holdingsRules;
    public void setHoldingsRules(double[] state) { holdingsRules = state; }
    public double[] getHoldingsRules() { return holdingsRules; }

    /**
     * The advances ceiling dial (0.7.2): the most the treasury may owe its
     * central bank, in months of its revenue - CentralBank
     * .getAdvancesCeilingMonths(). Under its own key, beside the holdings
     * dial, because it is the player's decision and not the bank's position.
     * Boxed so a save without the key is told apart from a ceiling of 0: an
     * older save reads null, which is CentralBank.DEFAULT_ADVANCES_MONTHS -
     * the constant six months every city had before the dial.
     */
    private Double advancesCeilingMonths;

    public void setAdvancesCeilingMonths(double months) { this.advancesCeilingMonths = months; }
    /** The ceiling as saved, or null on a save from before the dial. */
    public Double getAdvancesCeilingMonths()            { return advancesCeilingMonths; }

    /**
     * The month's ratio for the households' city paper (0.7.1): their book at
     * the curve over its face, which their plan reads - so it is carried, and
     * the load path re-strikes the plan on the figure the live path used.
     * Zero on an old save, which the balance reads as 1: those households hold
     * none, so the figure is never used.
     */
    private double householdPaperRatio;

    public void setHouseholdPaperRatio(double ratio) { this.householdPaperRatio = ratio; }
    public double getHouseholdPaperRatio()           { return householdPaperRatio; }

    /*
     * THE BUSINESSES' BONDS (0.7.12): every bond and who holds it, every
     * order book's resting orders, the market's month and its record over
     * the city's life (BondMarket.State); what defaults have taken off the
     * bonds, by sector, over the city's life; and what a dollar of the
     * households' bonds is worth, which their plan reads. Null and zero on an
     * older save, whose businesses owed only the bank.
     *
     * AND EACH CELL'S OWN BONDS (round 2), by the cell's name and the bond's
     * id, per household - the by-name rule the other cell arrays keep
     * (HouseholdBalance.bondsByCellToSave()). Null on a round-1 save, whose
     * cells held a claim on one pool (their total rides in the cell arrays):
     * the load hands them the pool by those claims.
     */
    private BondMarket.State bondMarket;
    private java.util.Map<String, Double> bondWrittenOff;
    private double householdBondRatio;
    private java.util.Map<String, java.util.Map<String, Double>> householdBondsByCell;

    // UP1: a copy - toState() lists the market's own bonds and books.
    public void setBondMarket(BondMarket.State state) { this.bondMarket = state == null ? null : state.copy(); }
    public BondMarket.State getBondMarket()           { return bondMarket; }
    public void setBondWrittenOff(java.util.Map<String, Double> totals) { this.bondWrittenOff = totals; }
    public java.util.Map<String, Double> getBondWrittenOff()           { return bondWrittenOff; }
    public void setHouseholdBondRatio(double ratio) { this.householdBondRatio = ratio; }
    public double getHouseholdBondRatio()           { return householdBondRatio; }
    public void setHouseholdBondsByCell(java.util.Map<String, java.util.Map<String, Double>> byCell) { this.householdBondsByCell = byCell; }
    public java.util.Map<String, java.util.Map<String, Double>> getHouseholdBondsByCell()           { return householdBondsByCell; }

    /**
     * What a buyback between two presses paid the households and a dollar
     * bond's holders and the next month has not yet declared (0.7.1) -
     * Game.getBuybackUnsettled() less the central bank's share, which rides in
     * its own array. An old save owes nothing.
     */
    private double buybackToHouseholdsUnsettled;
    private double buybackAbroadUnsettled;

    public void setBuybackUnsettled(double households, double abroad) {
        this.buybackToHouseholdsUnsettled = households;
        this.buybackAbroadUnsettled = abroad;
    }
    public double getBuybackToHouseholdsUnsettled() { return buybackToHouseholdsUnsettled; }
    public double getBuybackAbroadUnsettled()       { return buybackAbroadUnsettled; }

    /**
     * The commute the city REMEMBERS, which decides how many of its car owners
     * get on a tram - see InfrastructureManager.noteCongestion().
     *
     * SAVED BECAUSE IT CANNOT BE REBUILT. Almost nothing about the road is
     * carried: capacity and load are pure functions of what is standing and
     * are swept from the stock on every load. This one is not - it is a lagged
     * average of months that are gone, and a reloaded city that started it at
     * a clear road would put its drivers back in their cars for three months
     * and read a different ratio than the city it was saved from.
     *
     * One, not zero, in a save from before it existed: an unmotorised city has
     * nobody reading it, and one is the value that changes nothing.
     */
    private double rememberedCommute = 1;

    /**
     * Cars per household, as the road read it. See Game.carriedCarOwnership
     * for why the cells' own count cannot serve on the load path.
     */
    private double carsPerHousehold;

    public void setCarsPerHousehold(double v) { this.carsPerHousehold = v; }
    public double getCarsPerHousehold()       { return carsPerHousehold; }

    /**
     * The month's transit bill as advanceDemographics() 6d struck it
     * (0.7.49): the buses' and trams' wages and upkeep. CARRIED, NOT
     * RE-DERIVED, because the load path would strike it at the fill the
     * month ENDED on, and the month paid it at the fill 6d read - a reload
     * reported a different bill for the month it was saved in. -1 in a save
     * from before 0.7.49, where the load derives it as it always did. See
     * Game.carriedTransitBill.
     */
    private double transitBill = -1;

    public void setTransitBill(double v) { this.transitBill = v; }
    public double getTransitBill()       { return transitBill; }

    /** The fares collected at step 6d. An absent field is derived on load. */
    private double transitFares = -1;

    public void setTransitFares(double fares) { transitFares = fares; }
    public double getTransitFares()           { return transitFares; }

    /**
     * What the next sync hands the households on as the payers paid it (HL2, item 4; Game.handOnPublicPay): the public
     * payrolls, the pensions and the wage tax the last strike read. Absent (null) in a save from before HL2, read NaN, where
     * the sync strikes them live as it always did.
     */
    private Double handOnPublicPay, handOnPensions, handOnWageTax;

    /** The struck pay-tier amounts for a positive wage levy. */
    private double[] handOnWageTaxPerTier;

    public void setHandOn(double publicPay, double pensions, double wageTax, double[] wageTaxPerTier) {
        this.handOnPublicPay = Double.isFinite(publicPay) ? publicPay : null;
        this.handOnPensions = Double.isFinite(pensions) ? pensions : null;
        this.handOnWageTax = Double.isFinite(wageTax) ? wageTax : null;
        this.handOnWageTaxPerTier = wageTaxPerTier == null ? null : wageTaxPerTier.clone();
    }
    public double getHandOnPublicPay() { return handOnPublicPay == null ? Double.NaN : handOnPublicPay; }
    public double getHandOnPensions()  { return handOnPensions == null ? Double.NaN : handOnPensions; }
    public double getHandOnWageTax()   { return handOnWageTax == null ? Double.NaN : handOnWageTax; }
    public double[] getHandOnWageTaxPerTier() {
        return handOnWageTaxPerTier == null ? null : handOnWageTaxPerTier.clone();
    }

    /**
     * ...and the commute as 6d struck it (0.7.49): the share of the working
     * cells' workers with no car of their own, and a journey's fuel in the
     * month's money. Carried for the reasons Game.carriedCaptiveShare gives:
     * the cells are not back when the road is first struck, and the fuel was
     * struck at 6d's exchange rate. -1 in a save from before 0.7.49: derived
     * as the month would.
     */
    private double captiveShare = -1, fuelPerJourney = -1;

    public void setCaptiveShare(double v)   { this.captiveShare = v; }
    public double getCaptiveShare()         { return captiveShare; }
    public void setFuelPerJourney(double v) { this.fuelPerJourney = v; }
    public double getFuelPerJourney()       { return fuelPerJourney; }

    /**
     * The fare dial the network was last told (REV-CUR1 12), in today's unit: an edit since
     * the press is the player's policy, which reaches the riders at the month's 6d, so a
     * reloaded city's riders read the dial the live city's read. Null, a save from before
     * it, is told the policy's dial, as before.
     */
    @com.google.gson.annotations.SerializedName(value = "appliedFare", alternate = "transitFareDial")
    private Double appliedFare;

    public void setAppliedFare(Double v) { this.appliedFare = v; }
    public Double getAppliedFare()       { return appliedFare; }

    /**
     * ...and the drivers' fuel as 6d drew it (0.7.62, batch K): the bill, the
     * part of it imported and the litres - a draw off the refiners' shelf is
     * a month passing and cannot be run again by a load. Null in a save from
     * before it, which struck the bill as drivers x journeys x a journey's
     * fuel, every litre imported (Game's load path).
     */
    private double[] householdFuel;

    public void setHouseholdFuel(double[] v) { this.householdFuel = v == null ? null : v.clone(); }
    public double[] getHouseholdFuel()       { return householdFuel == null ? null : householdFuel.clone(); }

    /**
     * ...and the homes' lamp oil and coal as 6d struck them for the households' next bill (R0e): {homes, litres, tonnes, bill, cost, imported}
     * (HomeFuel.heldSale()) - a sale off the refiners' and mines' shelves is a month passing and cannot be run again by a load. Written only for
     * a month that struck one, so a default city's save is unchanged (Gson leaves a null out) and a save without it holds no sale.
     */
    private double[] homeFuelSale;

    public void setHomeFuelSale(double[] v) { this.homeFuelSale = v == null ? null : v.clone(); }
    public double[] getHomeFuelSale()       { return homeFuelSale == null ? null : homeFuelSale.clone(); }

    /**
     * ...and the students who finished a course and wait for the next census
     * to carry their loans to the working families, beside the ones who
     * carried theirs at this month's (0.7.63; HouseholdBalance.graduatesToSave()).
     * The month sets the first at its demographics and the next month's
     * census reads it, so every save holds one. Null in a save from before
     * it, which loads with nobody waiting, as every load until then did.
     */
    private double[] householdGraduates;

    public void setHouseholdGraduates(double[] v) { this.householdGraduates = v == null ? null : v.clone(); }
    public double[] getHouseholdGraduates()       { return householdGraduates == null ? null : householdGraduates.clone(); }

    /**
     * ...and the month's flows waiting for the next census (HS1,
     * HouseholdBalance.flowsToSave()): the shares of each band who retired,
     * aged on, died and left, which carry their own money at the census
     * before the pool. Struck at the demographics and read at the next
     * month's census, so every save holds one; shares, so a scaled save
     * scales none of it.
     */
    private double[] householdFlows;
    /** HT1's struck investment-tax transfers and actual assessment counts. */
    private double[] householdInvestmentTaxes;
    private double[] securedHouseholdTaxes, securedForeignTaxes;
    private EstateCustody.State estateCustody;
    private double unbackedCustodyPaper;
    public void setEstateCustody(EstateCustody.State state) { estateCustody = state == null ? null : state.copy(); }
    public EstateCustody.State getEstateCustody() { return estateCustody == null ? null : estateCustody.copy(); }
    public void setUnbackedCustodyPaper(double face) { unbackedCustodyPaper = face; }
    public double getUnbackedCustodyPaper() { return unbackedCustodyPaper; }
    public void setSecuredHouseholdTaxes(double[] state) { securedHouseholdTaxes = state == null ? null : state.clone(); }
    public double[] getSecuredHouseholdTaxes() { return securedHouseholdTaxes == null ? null : securedHouseholdTaxes.clone(); }
    public void setSecuredForeignTaxes(double[] state) { securedForeignTaxes = state == null ? null : state.clone(); }
    public double[] getSecuredForeignTaxes() { return securedForeignTaxes == null ? null : securedForeignTaxes.clone(); }
    public void setHouseholdInvestmentTaxes(double[] state) { householdInvestmentTaxes = state == null ? null : state.clone(); }
    public double[] getHouseholdInvestmentTaxes() { return householdInvestmentTaxes == null ? null : householdInvestmentTaxes.clone(); }


    public void setHouseholdFlows(double[] v) { this.householdFlows = v == null ? null : v.clone(); }
    public double[] getHouseholdFlows()       { return householdFlows == null ? null : householdFlows.clone(); }

    /**
     * RES4 (REV-RES4): the parking the month's settled cells were billed (HouseholdBalance.getLastParkingBilled()), a figure of
     * the month that no census rebuilds, so a loaded city read none until its next press. Not a SAVE_FORMAT change: Gson leaves
     * an absent field alone, so a save from before it loads with none, as it did.
     */
    private double householdParkingBilled;
    public void setHouseholdParkingBilled(double v) { this.householdParkingBilled = v; }
    public double getHouseholdParkingBilled()       { return householdParkingBilled; }

    /**
     * PW8: the households' homes' power bills, struck at the month's end and the ones the last settlement billed (HomePower). Not a
     * SAVE_FORMAT change: a save from before it loads with none, so its first month bills no power and nobody is charged twice.
     */
    private HomePower.State homePower;
    public void setHomePower(HomePower.State state) { homePower = state == null ? null : state.copy(); }
    public HomePower.State getHomePower()           { return homePower == null ? null : homePower.copy(); }

    /** PW8: the power the month's settled cells were billed for their homes (HouseholdBalance.getLastPowerBilled()), a figure of the month no census rebuilds. */
    private double householdPowerBilled;
    public void setHouseholdPowerBilled(double v) { this.householdPowerBilled = v; }
    public double getHouseholdPowerBilled()       { return householdPowerBilled; }

    /** HL2 (REV-HL2): the part of that bill the cells could not fund (HouseholdBalance.getUnpaid(POWER)), which the utility did not book. A save without it reads none. */
    private double householdPowerUnpaid;
    public void setHouseholdPowerUnpaid(double v) { this.householdPowerUnpaid = v; }
    public double getHouseholdPowerUnpaid()       { return householdPowerUnpaid; }

    /** PW8: ...and the same by the row (HouseholdBalance.getLastPowerByRow()), for the row's own statement. */
    private double[] householdPowerByRow;
    public void setHouseholdPowerByRow(double[] v) { this.householdPowerByRow = v == null ? null : v.clone(); }
    public double[] getHouseholdPowerByRow()       { return householdPowerByRow == null ? null : householdPowerByRow.clone(); }

    public void setRememberedCommute(double v) { this.rememberedCommute = v; }
    public double getRememberedCommute() {
        return rememberedCommute > 0 ? rememberedCommute : 1;
    }

    /**
     * How far wages have chased the cost of living.
     *
     * A STOCK - it is an accumulation of every month's drift towards a target,
     * and the target alone cannot reproduce it. A save that forgot it reloaded a
     * city whose workers had never noticed the last devaluation.
     */
    private double costOfLiving = 1;

    public void setCostOfLiving(double v) { this.costOfLiving = v; }
    public double getCostOfLiving()       { return costOfLiving <= 0 ? 1 : costOfLiving; }

    /**
     * The tax the city actually took off the bank this month.
     *
     * The same rule as propertyTaxCharged above: the month's tax figures are
     * CARRIED, not recomputed, because the city has to report the figure the
     * business really paid. Left out, a reloaded city previewed next month's
     * income $19 light - the bank's tax line was simply missing from a total
     * everything downstream reads.
     */
    private double bankTaxCharged;

    public void setBankTaxCharged(double v) { this.bankTaxCharged = v; }
    public double getBankTaxCharged()       { return bankTaxCharged; }


    /** What the landlords billed this month - see FamilyModel.setRentWeight(). */
    public void setRentWeight(double weight) { this.rentWeight = weight; }
    public double getRentWeight()            { return rentWeight; }

    /**
     * The studio half of that weight, added 2026-09-09 with the segment split.
     *
     * Absent from every older save, where it deserialises to zero - and zero is
     * the right answer for those saves rather than a missing one: they had a
     * single rent price, that price is what rentPrice still means, and the
     * family half is where it belongs. So the load path takes the family weight
     * as `rentWeight - rentWeightStudio` on every save, old or new, and needs
     * no version test at all.
     *
     * Saved rather than re-derived because re-deriving it drifts. The split was
     * briefly reconstructed by re-running the housing match on load and
     * apportioning the saved total by it - which lands within a household of
     * where it was, and SaveFileCheck measured that as 1.3 cents on $690,709
     * one month later. Two prices make a rounding error into a wrong bill.
     */
    private double rentWeightStudio;

    public void setRentWeightStudio(double weight) { this.rentWeightStudio = weight; }
    public double getRentWeightStudio()            { return rentWeightStudio; }

    public void setConstructionShedding(int month, double points) {
        this.constructionShedMonth = month;
        this.constructionShedPoints = points;
    }
    public int getConstructionShedMonth()     { return constructionShedMonth; }
    public double getConstructionShedPoints() { return constructionShedPoints; }

    public void setDemolitions(java.util.List<DemolitionLog.Entry> entries) {
        this.demolitions = entries;
    }
    public java.util.List<DemolitionLog.Entry> getDemolitions() { return demolitions; }

    /*
     * The demographics. `cohorts` is the population itself since the switch, so
     * this is no longer a nicety - a city that lost its pyramid would lose its
     * residents. `families` is derived and saved anyway, so a reloaded city
     * looks identical on the first frame rather than after the next tick.
     *
     * `migration` is the twelve months of per-tier wage history behind the
     * decline test. It has to be carried for the reason every other flow in this
     * codebase has to be: a streak cannot be reconstructed from the month it
     * ended in. Without it a reloaded city forgets that its steel industry has
     * been dying since spring and cannot shed a single resident for a year.
     * Since 0.7.27 (format 30) the month rides after it too - the draw and its
     * halves, the pulls, who came and who left and why, both skill mixes and
     * the licences - because the People page reads them after a load; see
     * Migration's THE LAST MONTH RIDES AFTER THE HISTORY.
     */
    private double[] cohorts;

    /*
     * THE AGE BANDS THIS WHOLE SAVE WAS WRITTEN WITH (2026-09-15).
     *
     * ONE LIST, NOT ONE PER ARRAY, because it is a property of the FILE rather
     * than of any array in it: everything band-indexed here was written from
     * the same AgeBand.values() in the same moment. Three arrays read against
     * it so far - the pyramid, the families and the ring of the long sick -
     * and a fourth gets it free.
     *
     * Each of those used to take its width from however many bands the READING
     * build had, which is fine until a band is added and then silently
     * disastrous: the pyramid would have been read at the wrong offsets, the
     * families refused whole and quietly reset, the sick ring discarded. These
     * names make the file describe its own shape, the way equityKeys and
     * householdCellKeys already do.
     *
     * Absent on a save written before this, which is what tells every reader to
     * fall back to PopulationCohorts.LEGACY_BANDS. No format bump: an older
     * build ignores a field it does not know and reads positionally, which is
     * still right for as long as the band list has not changed. The bump
     * belongs to the batch that changes it.
     */
    private String[] bandNames;

    private double[] families;
    private double[] migration;

    /**
     * The people out of work: the EI claims by the month they began, who is
     * past EI, who has been evicted, and the month the flows were struck
     * against (2026-09-11). STOCKS - a claim eleven months old is one month
     * from ending, and a city that forgot it would hand everybody a fresh
     * year. Null in a save from before, which Unemployment takes as its first
     * month.
     */
    private double[] unemployment;

    /**
     * Who has been sick how long: five rings of thirteen monthly shares, the
     * last month's deaths from sickness by band, the recovery and whether the
     * ring has been seeded (2026-09-11). A STOCK - somebody two months sick is
     * a month from being able to die of it. Null in a save from before, which
     * Sickness seeds at its steady state on the first month back.
     */
    private double[] sickness;

    /** Acute influenza shares by saved age band, beside the mortality ring (R0h); null means none. */
    private double[] sicknessAcute;

    /**
     * Crime and the prisons (2026-09-11): six monthly cohorts of prisoners,
     * the month as it was struck - the rate next month's migration reads, the
     * killings next month's pyramid reads - and the running totals. The
     * prisoners are a STOCK: somebody five months in is a month from release.
     * Null in a save from before, which Crime takes as a city with nobody
     * inside and no crime yet.
     */
    private double[] crime;

    /**
     * The month's sickness: the outbreak still decaying, and the rate the
     * sectors were throttled by.
     *
     * A decaying outbreak is a streak by another name, and the same rule
     * applies - it cannot be rebuilt from the month it ended in. Worse, the
     * outbreak roll is a pure function of the month number, so a city that
     * forgot its severity on load would re-roll nothing and simply walk out of
     * the epidemic. Null in a save from before healthcare, which Health.restore
     * takes as "start well".
     */
    private double[] health;

    /**
     * The causes of death of 1900 (R0b; CausesOfDeath.getState()): last
     * month's dead of each of the seven, the dead of each since the city
     * began, the last twelve months' dead of each, one slot to a month, and
     * the people sick of TB. FLOWS AND RUNNING TOTALS a screen reads next
     * month - what a city died of last month and over the year cannot be
     * reconstructed from the people who are alive now. Null in a save from
     * before, which CausesOfDeath takes as a city with nobody dead of them.
     * Since MED2 the twelve causes, then last month's excess, the base's named
     * dead by band, the rest and the base; a save with the seven alone is read
     * as it was (CausesOfDeath.restore()). Since MED4 thirteen, polio last; a
     * save with the twelve is read as it was, polio nobody dead.
     */
    private double[] causesOfDeath;

    /**
     * Kidney failure's pool (MED5; KidneyPool.getState()): the people living
     * with it whom dialysis serves, by band, and last month's flows (who
     * entered it, the unserved, the served who died) and the share served.
     * STATE AND FLOWS: the pool is the patients alive now, which the people do
     * not show; the flows and the share served are last month's, which the
     * readers show and no month reads. Null in a save from before, which KidneyPool takes as an empty
     * pool that fills with the next months' served.
     */
    private double[] kidneyPool;

    /**
     * The health service: plots used, the unburied backlog, and the month's
     * bill.
     *
     * The first two are STOCKS and are the reason this exists. A reloaded city
     * that forgot its plots would resurrect a century of graves and hand the
     * player a cemetery that never fills; one that forgot its backlog would
     * walk out of an epidemic of its own making. Null in a save from before
     * healthcare had books, which Healthcare.restore() refuses whole - leaving
     * a city with empty graveyards, which is exactly what those saves were.
     */
    private double[] healthcare;

    /** SZ1: the month's offered care and shares who could pay it; null when the save did not carry access. */
    private double[] healthcareAccess;

    /**
     * The minimum wage, then the eleven wages the city is actually paying.
     *
     * A DAMPED PRICE CANNOT BE RECOMPUTED. LabourMarket walks each wage a
     * fraction of the way toward its target every month, so today's wage is the
     * result of every month of scarcity the city has been through. Rebuild it
     * from today's posts and workers and you get the TARGET - the number the
     * live city was still walking toward - and a reloaded city jumps to it
     * while the live one has not arrived. Measured as a $52 discrepancy in next
     * month's income before this was carried.
     *
     * Same rule that put the health array here: a flow cannot be reconstructed
     * from the state a month ended in, and neither can a lagged one.
     */
    private double[] labour;

    /** The held full-staffing population wage bill by job type, in local money. */
    private double[] populationWageTotals;
    /** Staffed wage totals on which the live payroll dials levy tax and premiums. */
    private EconomyManager.TaxPayroll taxPayroll;

    /**
     * The posts per wage band the staffing gate refused this month that the labour market prices as if they were
     * offered (LD1; WantedPosts).
     *
     * A FLOW, SAVED FOR WHAT SHOWS IT. The asks are made while the month's businesses plan, and the posts they settle
     * into are added to the posts the wage is priced on in the same month's reprice (Game.repriceLabour(), later in
     * the same nextMonth()); the next month's settle replaces them before the next reprice reads them, so the saved
     * posts never reach a wage. They are read between a load and that settle, by the People screen's caption
     * (PeopleScreen.wantedNote()). Nothing in the state a month ended in reproduces them - the refusals are gone with
     * the plans - so a reloaded city that forgot them would show none until its first month played (LD2: LD1 said they
     * were priced next month, which they are not).
     */
    private double[] wantedPosts;

    /**
     * How many skilled workers the city has, by band. Index 0 unused.
     *
     * A STOCK, and the purest kind. Until schools exist a skill arrives in
     * somebody's head and leaves the same way, so this number is the entire
     * history of who has moved to this city - nothing in the state a month
     * ended in can reproduce it. A save that forgot it would reload a city
     * whose hospitals had no doctors and whose mills had no engineers, all of
     * whom were there a moment ago.
     */
    private double[] skilledWorkforce;

    /**
     * Who is licensed to practise what, and the schools' running total.
     *
     * BOTH ARE STOCKS. A medical licence is a fact about a person that took
     * seven years to acquire and does not expire, so nothing in the state a
     * month ended in reproduces it - a save that forgot it would reload a city
     * whose hospitals had no doctors and whose medical school had apparently
     * never graduated anybody, all of whom were there a moment ago.
     *
     * The education array is the tuition subsidy plus everyone the city has
     * ever put through school by band. The subsidy is a policy the player set;
     * the totals are the only honest answer to "is this working", because forty
     * graduates a month is impressive or pitiful depending entirely on how long
     * it has been going.
     */
    private double[] licences;
    private double[] education;

    // UP1: a copy, not the live head counts - PopulationManager hands out its own arrays.
    public void setLicences(double[] a)  { this.licences = a == null ? null : a.clone(); }
    public double[] getLicences()        { return licences; }
    public void setEducation(double[] a) { this.education = a; }
    public double[] getEducation()       { return education; }

    public void setLabour(double[] a)           { this.labour = a; }
    public double[] getLabour()                 { return labour; }
    public void setPopulationWageTotals(double[] a) { populationWageTotals = a == null ? null : a.clone(); }
    public double[] getPopulationWageTotals() { return populationWageTotals == null ? null : populationWageTotals.clone(); }

    void setTaxPayroll(EconomyManager.TaxPayroll payroll) { taxPayroll = payroll; }
    EconomyManager.TaxPayroll getTaxPayroll() { return taxPayroll; }
    public void setWantedPosts(double[] a)      { this.wantedPosts = a; }
    public double[] getWantedPosts()            { return wantedPosts; }
    // UP1: a copy, not the live head counts.
    public void setSkilledWorkforce(double[] a) { this.skilledWorkforce = a == null ? null : a.clone(); }
    public double[] getSkilledWorkforce()       { return skilledWorkforce; }

    public void setCohorts(double[] a)  { this.cohorts = a; }
    public double[] getCohorts()        { return cohorts; }

    /** @param names PopulationCohorts.saveBands(), written once for the whole file. */
    public void setBandNames(String[] names) { this.bandNames = names; }
    /** Null on a save from before the names travelled: read it as LEGACY_BANDS. */
    public String[] getBandNames()           { return bandNames; }

    /**
     * The household shapes this save was written with.
     *
     * The same argument as bandNames one axis over: FamilyModel's matrix is
     * shapes by tiers, flattened, with the outside block and the formed-household
     * memory behind it. Adding a shape moves every offset after the matrix, so
     * without this an existing save is refused whole and the city comes back
     * with no households at all.
     */
    private String[] shapeNames;

    /** @param names FamilyModel.saveShapes(). Null on a save from before they travelled. */
    public void setShapeNames(String[] names) { this.shapeNames = names; }
    public String[] getShapeNames()           { return shapeNames; }
    public void setFamilies(double[] a) { this.families = a; }
    public double[] getFamilies()       { return families; }
    public void setMigration(double[] a){ this.migration = a; }
    public double[] getMigration()      { return migration; }
    public void setUnemployment(double[] a) { this.unemployment = a; }
    public double[] getUnemployment()       { return unemployment; }
    public void setSickness(double[] a)     { this.sickness = a; }
    public double[] getSickness()           { return sickness; }
    public void setSicknessAcute(double[] a) { this.sicknessAcute = a; }
    public double[] getSicknessAcute()       { return sicknessAcute; }
    public void setCrime(double[] a)        { this.crime = a; }
    public double[] getCrime()              { return crime; }
    public void setHealth(double[] a)   { this.health = a; }
    public double[] getHealth()         { return health; }
    public void setCausesOfDeath(double[] a) { this.causesOfDeath = a; }
    public double[] getCausesOfDeath()       { return causesOfDeath; }
    public void setKidneyPool(double[] a)    { this.kidneyPool = a; }
    public double[] getKidneyPool()          { return kidneyPool; }
    public void setHealthcare(double[] a){ this.healthcare = a; }
    public double[] getHealthcare()      { return healthcare; }
    public void setHealthcareAccess(double[] a) { this.healthcareAccess = a == null ? null : a.clone(); }
    public double[] getHealthcareAccess()       { return healthcareAccess; }

    /*
     * The private sector's memory, and the player's own turn.
     *
     * `sectorLossMonths` is how long each sector has been losing money -
     * retirement needs six in a row, so forgetting it across a load reset the
     * clock and made scrapping capacity save-scummable. `populationTrend` is the
     * twelve-month window the retail and industry planners forecast from.
     * `sectorOperatingLossMonths` is the same for the months its plant ran at an operating loss (AQ1, the streak a price taker's bleed reads); a save without it restarts the streak at 0.
     *
     * The last three accumulate DURING the player's turn and are read by next
     * month's national accounts. Save mid-turn without them and a building the
     * player just paid for vanishes from GDP - which also moves the city's
     * borrowing rate, since the debt market prices off GDP.
     */
    private java.util.Map<String, Integer> sectorLossMonths;
    private java.util.Map<String, Integer> sectorOperatingLossMonths;
    private java.util.List<Long> populationTrend;
    private double cityCapitalSpending;
    private double monthlyMaterialImports;
    /**
     * The same imports in money, at the price each was charged at - the
     * builders' materials expense and the accounts' import line. Absent from
     * a save written before 2026-09-10; Game rebuilds it from the count at the
     * old unit for that one month. See Game.monthlyMaterialImportBill.
     */
    private double monthlyMaterialImportBill;
    private long materialsConsumed;

    public void setSectorLossMonths(java.util.Map<String, Integer> m){ this.sectorLossMonths = m; }
    public java.util.Map<String, Integer> getSectorLossMonths(){ return sectorLossMonths; }
    public void setSectorOperatingLossMonths(java.util.Map<String, Integer> m){ this.sectorOperatingLossMonths = m; }
    public java.util.Map<String, Integer> getSectorOperatingLossMonths(){ return sectorOperatingLossMonths; }
    public void setPopulationTrend(java.util.List<Long> l){ this.populationTrend = l; }
    public java.util.List<Long> getPopulationTrend(){ return populationTrend; }

    /*
     * The work each recent month ordered of the builders, their own depots left out, and what everyone else's sites
     * owed when the last advance ended (OG1; BusinessInvestment, THE WORK THE CITY SENDS THE BUILDERS): what the
     * builders' next depot order is sized to. A save from before OG1 has neither, and the record starts again: one
     * depot an order until it has MIN_MONTHS_OF_SITE_WORK.
     */
    private java.util.List<Double> buildersWork;
    private Double buildersOwedAfterAdvance;

    public void setBuildersWork(java.util.List<Double> l){ this.buildersWork = l; }
    public java.util.List<Double> getBuildersWork(){ return buildersWork; }
    public void setBuildersOwedAfterAdvance(Double v){ this.buildersOwedAfterAdvance = v; }
    public Double getBuildersOwedAfterAdvance(){ return buildersOwedAfterAdvance; }

    /*
     * What a used car went for in the month (PW2; Motoring.getUsedCarPrice()): the households' cars are marked at it
     * in their assets (HouseholdBalance.assets(), Game's car mark), and a loaded city read none until its next month,
     * so it marked them at the showroom's floor and its debt statistics parted from the live city's (SaveFileCheck's
     * HC2 line, found when PW2's city sold used cars in the month it was saved). A save from before PW2 has none and
     * reads as a month with no used car sold: the floor, as before.
     */
    private Double usedCarPrice;

    public void setUsedCarPrice(Double v){ this.usedCarPrice = v; }
    public Double getUsedCarPrice(){ return usedCarPrice; }
    public void setCityCapitalSpending(double v){ this.cityCapitalSpending = v; }
    public double getCityCapitalSpending(){ return cityCapitalSpending; }

    /**
     * What the treasury paid the builders to keep the city's own buildings up.
     *
     * A FLOW, struck inside the tick, so it cannot be rebuilt from the stock a
     * month ended with - the standing buildings say what the bill WOULD be, not
     * what was settled, and those differ for a month after anything is built or
     * pulled down. Without it a reloaded city's Government screen reads $0
     * repairs beside a treasury that had just paid millions, which is the
     * fourteen-readings-at-zero bug the load path was audited for once already.
     *
     * NOT a SAVE_FORMAT change: Gson leaves an absent field alone, so a save
     * written before 2026-09-09 loads with zero here - and zero is exactly what
     * those cities paid, because nothing but housing was billed then.
     */
    private double cityMaintenancePaid;

    public void setCityMaintenancePaid(double v){ this.cityMaintenancePaid = v; }
    public double getCityMaintenancePaid(){ return cityMaintenancePaid; }

    /**
     * THE INVESTORS' LAST WORD ON EACH SECTOR (0.7.102, Jerus's A22): what
     * the month's investment pass decided for it and why - "Built 2 ...",
     * "Holding: ...", a refusal - as Game.getLastInvestment() reads it, the
     * Sectors screen's investors' line and its Investors page. Words the
     * pass wrote inside the tick, so a load cannot rebuild them; until now a
     * reloaded city read "nothing recorded" until its next month.
     *
     * NOT a SAVE_FORMAT change: an older save has no key here and Gson leaves
     * the field null, which loads as no word for any sector - exactly what
     * the city read after a load before this was kept.
     */
    private java.util.Map<String, MoneyText> lastInvestment;

    public void setLastInvestment(java.util.Map<String, MoneyText> lines) {
        if (lines == null) {
            lastInvestment = null;
            return;
        }
        lastInvestment = new java.util.LinkedHashMap<>();
        lines.forEach((slot, line) -> {
            if (slot != null && line != null) lastInvestment.put(slot, line.copy());
        });
    }
    public java.util.Map<String, MoneyText> getLastInvestment(){ return lastInvestment; }
    public void setMonthlyMaterialImports(double v){ this.monthlyMaterialImports = v; }
    public double getMonthlyMaterialImports(){ return monthlyMaterialImports; }
    public void setMonthlyMaterialImportBill(double v){ this.monthlyMaterialImportBill = v; }
    public double getMonthlyMaterialImportBill(){ return monthlyMaterialImportBill; }
    public void setMaterialsConsumed(long v){ this.materialsConsumed = v; }
    public long getMaterialsConsumed(){ return materialsConsumed; }

    /**
     * What each protected sector was paid last month.
     *
     * A flow the load path cannot re-derive - see Game.paySubsidyIfOwed(). Null
     * on an older save, which restores as the zeros those cities showed anyway.
     */
    private java.util.Map<String, Double> subsidyPaid;
    public void setSubsidyPaid(java.util.Map<String, Double> v){ this.subsidyPaid = v; }
    public java.util.Map<String, Double> getSubsidyPaid(){ return subsidyPaid; }

    /**
     * The residents' month: twelve scalars and eleven per-tier arrays.
     *
     * Carried rather than rebuilt - see HouseholdAccounts.getStatementState().
     * Null on an older save, which keeps whatever the rebuild produced, which
     * is what those cities always showed.
     */
    private double[] householdStatement;
    public void setHouseholdStatement(double[] v){ this.householdStatement = v; }
    public double[] getHouseholdStatement(){ return householdStatement; }

    /** Older saves have the household totals but no transaction journal. */
    private HouseholdJournal householdJournal;
    public void setHouseholdJournal(HouseholdJournal value) { householdJournal = value; }
    public HouseholdJournal getHouseholdJournal() { return householdJournal; }

    public void setBuilds(java.util.List<BuildLog.Entry> entries) {
        // UP1: copies - an Entry's quantity grows when the same building completes again in its month.
        this.builds = SaveCopy.list(entries, BuildLog.Entry::copy);
    }
    public java.util.List<BuildLog.Entry> getBuilds() { return builds; }

    public void setWriteOffTotals(java.util.Map<String, Double> totals) {
        this.writeOffTotals = totals;
    }
    public java.util.Map<String, Double> getWriteOffTotals() { return writeOffTotals; }

    public void setRestructureCounts(java.util.Map<String, Integer> counts) {
        this.restructureCounts = counts;
    }
    public java.util.Map<String, Integer> getRestructureCounts() { return restructureCounts; }

    public void setBlockedMonths(java.util.Map<String, Integer> months) {
        this.blockedMonths = months;
    }
    public java.util.Map<String, Integer> getBlockedMonths() { return blockedMonths; }

    public void setCreditStatements(java.util.Map<String, double[]> statements) {
        this.creditStatements = statements;
    }
    public java.util.Map<String, double[]> getCreditStatements() { return creditStatements; }

    public void setMortgageRepaid(java.util.Map<String, Double> repaid) { this.mortgageRepaid = repaid; }
    public java.util.Map<String, Double> getMortgageRepaid() { return mortgageRepaid; }

    public void setInsuranceClaims(java.util.Map<String, Double> claims) { this.insuranceClaims = claims; }
    public java.util.Map<String, Double> getInsuranceClaims() { return insuranceClaims; }

    public void setInsurancePremiums(double premiums) { this.insurancePremiums = premiums; }
    public double getInsurancePremiums() { return insurancePremiums; }

    public void setNationalAccounts(double[] state) { this.nationalAccounts = state; }
    public double[] getNationalAccounts()           { return nationalAccounts; }

    public void setGdpRolling(List<Double> months) { this.gdpRolling = months; }
    public List<Double> getGdpRolling()            { return gdpRolling; }

    //getters
    /*
     * Null-safe, because new saves no longer write the legacy arrays at all.
     * Before this these threw NullPointerException on a save that omitted them,
     * and the NPE would have escaped the IOException catch in loadGame() exactly
     * the way the old IllegalArgumentException did - abandoning the rest of the
     * load without saying so.
     */
    public int getUnderConstructionLength(){
        return (underConstruction == null) ? 0 : underConstruction.length;
    }
       public int getUnderConstruction(int index) {
        return underConstruction[index];
    }
    public double getCash() {
        return cash;
    }
    
    public int getMonth(){
        return month;
    }
    
    public long getBuildingQuantity(int index){
        return buildings[index];
    }
    
    public int getBuildingsLength(){
        return buildings.length;
    }
    
    public JsonArray getDebt(){
        return debts;
    }

    /** All instrument fields, including BF1 retirementClaim, go out and back through the loan JSON. */
    public void setBusinessDebt(List<BusinessDebt> loans) {
        this.businessDebts = LOANS_GSON.toJsonTree(loans).getAsJsonArray();
    }

    public JsonArray getBusinessDebt(){
        return businessDebts;
    }

    public int getProgressLength(){
        return (progress == null) ? 0 : progress.length;
    }
    
    public double getProgress(int index){
        return progress[index];
    }
    
    public long getConstructionMaterials(){
        return constructionMaterials;
    }
    
    public long getPopulation(){
        return population;
    }
    public boolean getReports(){
        return reports;
    }
    public java.util.List<Notice> getNotices(){
        return notices;
    }
    /** The alert row's standings, or null in a save from before it (UX3). */
    public java.util.List<Alerts.Standing> getAlerts(){
        return alerts;
    }
    /** The month the standings were last taken, 0 before the first (UX3). */
    public int getAlertsTaken(){
        return alertsTaken;
    }
    /** The alerts' stories, or null in a save from before the alert row (UX3). */
    public java.util.List<Inbox.AlertStory> getAlertStories(){
        return alertStories;
    }
    public boolean getGraphs(){
        return graphs;
    }
    /** The recording's id, or null in a city never recorded and in a save from before TR1. */
    public String getRecordingId(){
        return recordingId;
    }
    /** Whether the city was recording when it was saved; false in a save from before TR1. */
    public boolean isRecording(){
        return recording;
    }
}
