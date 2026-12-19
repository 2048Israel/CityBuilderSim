package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * The land office's window: twenty-four offers standing, six on each side of the city - in each place a rectangle of whole blocks against the city's edge, or none while that side has no room - and what the ground costs.
 *
 * WHY A LISTING RATHER THAN A PRICE
 *
 * Buying land used to be a button with a number on it. There was no decision in
 * it - the price only went up, so the answer was always "buy now or buy later",
 * and the only thing the player could get wrong was timing.
 *
 * Many offers at once is a decision. They are different sizes at different
 * prices, some wet and some with ore under them, which is worth far more than
 * the ground but costs more up front. Buying the cheap one, buying the big one
 * and buying the one with the ore are three different plays.
 *
 * ON THE WORLD SINCE 0.7.57 (batch J1b; the project's spec-land.md 2.2). The
 * nine parcels the office drew from a generator seeded with their ids are
 * gone. The city stands on the world (CityLand). From 0.7.57 to 0.7.66 each of
 * forty lanes of wedges had one offer standing, the next band of its lane,
 * sized by a multiple drawn from the offer's id.
 *
 * ON THE BLOCK GRID SINCE 0.7.67 (batch M3; the project's spec-grid.md 2.2).
 * Jerus, 2026-10-07: six offers a side, never rerolled. Each side has six
 * places, left to right facing out, and each place one offer standing: a
 * rectangle of whole blocks of the city's level against its edge, listed by
 * GridOffers (the seed, the rectangle, the clip, the trim, 2:1), or none
 * while the side has no room for it, listed again after every purchase and
 * every month until it has (an empty place, null). Its ground is every plot of
 * the rectangle the city does not own yet, counted plot by plot when it is
 * listed (CityLand.groundOf(): exact at every size), and its fields whole
 * (CityLand.fieldsOn()). An offer is never rerolled; buying it lists its
 * place's next - the innermost free ground of its lane - and the other
 * twenty-three do not move, because standing rectangles never meet. Priced by
 * price(): the ground at the world's dollar price, water cheaper, and each
 * resource the city can use at a share of its world price (spec-land star 6).
 *
 * TWO PRICES, MOVED BY DIFFERENT THINGS
 *
 * What the CITY pays for a new parcel is a function of how CROWDED the city is
 * (since 0.7.55): its people per square kilometre of the land it owns. A city
 * packed onto its ground is quoted dear for the next tract, one spread over
 * plenty is quoted cheap - and two cities equally crowded are quoted the same,
 * whatever their size. Until 0.7.55 it was the city's SIZE, every block owned
 * and every thousand residents, which at ten billion people priced land at
 * about 19,500 times today's (the crowding premium, below). It does not care
 * whether the city is full.
 *
 * What BUSINESSES pay the city per square foot is the opposite: pure supply
 * against demand inside the city limits. A city with empty blocks sells cheap; a
 * city with nothing spare sells dear. The player no longer sets this by hand -
 * it is a market now, and the way to make land cheap is to go and buy some.
 *
 * WHAT IS LISTED STAYS LISTED
 *
 * An offer's price is fixed the moment it appears and never moves, so a player
 * can save up for the expensive one without it drifting away. Offers are saved
 * whole (SAVE AND RESTORE, below), so reloading a save cannot reroll them into
 * something better either.
 *
 * WHAT THE CITY PAYS IS US DOLLARS (0.7.6)
 *
 * Jerus: "when you buy land, make it so that it costs USD not domestic
 * currency". The world sells the city its ground, as it always implicitly
 * did, and is paid in its own money: the base and the premiums are dollar
 * figures now, a parcel's DOLLAR price is what is frozen at listing, and
 * what the treasury pays is that times the rate on the day it buys
 * (LandParcel.localPrice(), Game.buyLandParcel()). At the founding rate of
 * 1.00 every number is what it was. What BUSINESSES pay the city stays local
 * money and is struck exactly as before (basePricePerSqFt), and a currency
 * reform no longer touches the listing (redenominate()).
 *
 * ...AND IT FOLLOWS THE DOLLAR'S OWN INFLATION (0.7.55)
 *
 * Jerus: "tie it to inflation as well, usd inflation not domestic
 * inflation". The dollar price is the base times the world's price level
 * (WorldEconomy.getPriceLevel(), what US prices have done since the
 * founding) times the crowding premium; what the treasury pays is that times
 * the rate, as since 0.7.6, so the city's own inflation reaches it only
 * through the rate.
 */
public class LandMarket {

    /**
     * Offers standing on each side of the city: six, one a place
     * (GridOffers.PLACES; Jerus, 2026-10-07, "six offers a side"). From
     * 0.7.57 to 0.7.66 ten, one a lane; the nine-card shelf before them:
     * Jerus, "make it so its only 9 cards".
     */
    public static final int OFFERS_A_SIDE = GridOffers.PLACES;

    /** Offers standing in all: OFFERS_A_SIDE on each of the four sides, twenty-four. */
    public static final int OFFERS = CityLand.SIDES * OFFERS_A_SIDE;

    /* ------------------------- what the city pays ------------------------- */

    /**
     * Ground price per square foot before any premium, in thousands of US dollars.
     *
     * $0.70/sq ft, which is exactly what a block cost before parcels existed
     * ($70,000 for 100,000 sq ft). The opening of the game should feel the same.
     *
     * IN THE WORLD'S MONEY SINCE 0.7.6: the seller is outside the city and is
     * paid in dollars, so no reform reaches this - like every foreign price
     * (Denomination) - and at the founding rate of 1.00 it is the $0.70 it was.
     *
     * Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). LandManager's opening price a square foot carries the same factor, so the 43% margin between them holds.
     */
    private static final double BASE_PRICE_PER_SQ_FT = .0007 * PriceLevel.FACTOR;

    /** The ground's price a square foot at the founding, in thousands of US dollars: BASE_PRICE_PER_SQ_FT, before any premium - what an Insane city owes a square foot of its starting land (Founding.landBondUsd(), 0.7.14; since 0.7.106 on the plots it owns, as the office charges them). */
    public static double openingUsdPerSqFt() { return BASE_PRICE_PER_SQ_FT; }

    /**
     * The same base in LOCAL money, reformed with every other price and
     * struck at the expected price level since 0.7.42 (seedConstants()) -
     * what the inside price is struck from, and nothing else.
     *
     * WHAT BUSINESSES PAY STAYS LOCAL MONEY (0.7.6), struck exactly as it
     * was: this base, the premiums, the scarcity. The rate does not reach it -
     * a developer inside the city does not care what the city paid the world
     * for the ground (what businesses pay, below) - so a fallen currency makes
     * the city's purchases dear without making its sales dearer, and the
     * margin (LandManager.getMarginPerSqFt()) carries the difference.
     *
     * STILL THE DOMESTIC ANCHOR SINCE 0.7.55, with the crowding premium in
     * place of the size premiums. The other way was one price: the dollar
     * price at the rate, times the scarcity. It was not taken. Ground inside
     * the city is a domestic thing bought with domestic money, so its price
     * follows the price level the city expects, as every other price struck
     * from a constant does; one price would put every swing of the rate into
     * every business's ground. And it would not have been continuous: Jerus's
     * currency stands about 1.9 times above parity (his expected price level
     * 16.81 against the world's 1.137, at a rate of 7.89), so one price would
     * have cut what his businesses pay for ground by 47% on the day (1.94 a
     * square foot to 1.03, in thousands).
     * The two prices are one at parity - this base at the expected price
     * level, the dollar's at the world's times the rate - so the margin is
     * the currency's distance from parity and the scarcity, nothing else.
     */
    private double basePricePerSqFt = BASE_PRICE_PER_SQ_FT;

    /* -------------------- THE CROWDING PREMIUM (0.7.55) --------------------

       Jerus: "Yes for land price do that" - the scale study's proposal to
       make the premium depend on density rather than size (the project's
       spec-scale.md, section 8, step 2).

       WHAT IT REPLACED. The premium was 1 + .008 per block owned + .05 per
       thousand residents: linear in the city's absolute size. A copy of
       Jerus's city ten times over (5.1M people) saw rents x3.9 and lost 18%
       of its people in 30 months, and at ten billion a square foot cost about
       19,500 times what it costs him today, while the same copies priced at
       his size tracked his city. A city's size is not what makes its ground
       dear; how hard it presses on it is.

       NOW: premium = 1 + (CROWDING_CEILING - 1) x s, where
       s = 1 / (1 + (CROWDING_MIDPOINT / d)^CROWDING_STEEPNESS) and d is the
       city's people per square kilometre of the land it owns. d is the
       people per square kilometre BUILT ON times the share built on, so both
       read through it; the share built on reads a second time inside the city
       only, in the scarcity multiplier below, which is a ratio and so
       already scale-free. A copy of a city K times over - K times the people
       on K times the land - is quoted exactly what the city is.

       THE CURVE IS FITTED TO THE THREE CITIES WE HOLD, so the premium barely
       moves on the day: at its density each pays about the premium its size
       used to give it (2026-10-06, the last saves of each, re-struck by
       this build; size premium -> crowding premium):

           city600     5,978 people   1,972 /km2      3.67  ->    3.74
           city2400  112,858 people   3,391 /km2     35.07  ->   35.99
           Jerus     509,455 people   5,684 /km2    103.39  ->  104.00

       What the world asks in dollars moves by more, because it now carries
       the world's price level as well (1.174, 1.166 and 1.137 in those saves):
       +19.5%, +19.6% and +14.4%. What businesses pay moves with the premium
       alone: +1.9%, +2.6% and +0.7%.

       Cheap until a town is crowded (1.65x at 1,500 /km2), steep through the
       densities the played cities reach, and SATURATING: past about 8,000 a
       square kilometre there is little left to add, and no city pays more
       than CROWDING_CEILING, however packed - where the size premium had no
       ceiling at all.

       THE OLD REASONING, KEPT BECAUSE ITS NUMBERS ARE THE SCALE THE CURVE IS
       STILL HELD TO: the size premiums used to multiply, and multiplying two
       terms that both grow with the same city is a compound curve wearing a
       linear one's clothes. Measured over 600 months of an ordinary game:

           month  96    pop  16k   blocks   47    ->     4.1x base
           slot 7       pop  49k   blocks  186    ->    17.6x base
           month 576    pop 214k   blocks  581    ->   823.0x base  ($576/sq ft)

       823x is $576 a square foot, which is not a land market, it is a wall. By
       month 576 the ground under a House was 99% of what the House cost to build, so every residential
       template had collapsed into the same purchase - a plot of land with a
       roof thrown in - and no amount of fixing the housing MIX could matter
       while the things being chosen between had stopped differing.

       For scale, real ground per square foot: US pasture $0.044, farm average
       $0.10, cropland $0.134, Halifax residential $15-50, Manhattan about
       $2,700, central Tokyo $29k-$40k at the peak. This game's base is $0.70 -
       BASE_PRICE_PER_SQ_FT reads .0007 because money here is in thousands - so
       the honest ceiling for a city of 200,000 is tens of dollars, not
       hundreds.

       ADDING leaves a city that still gets dearer as it grows, at a rate a
       player can feel rather than one that ends the game. MEASURED after the
       change, on two 600-month runs:

           founding                     $0.46/sq ft   (base x the scarcity floor)
           month 241, 69,255 people    $25.69/sq ft
           month 601, 111,757 people   $30.95/sq ft
           month 576, 160,351 people   $45.90/sq ft   (66x base)

       Which is a real mid-size North American city - Halifax residential land
       runs $15-50 - and 87x under Manhattan. The number this replaced, $576,
       was San Francisco core prices in a town the size of Waterloo.

       Jerus: "outside land is cheaper, like the blocks get bigger, thats fine,
       but the cost per sq ft barely rises, still rises but not too much."

       Note what this does NOT change: the INSIDE price is still the outside
       price times scarcity, so buying land still makes land cheaper by exactly
       as much as it did. Flattening the outside curve flattens both together.
       ------------------------------------------------------------------- */

    /**
     * People per square kilometre of the city's land at which the crowding
     * premium is half way to its ceiling (0.7.55): about 60x the base.
     *
     * Fitted, with the two below, to the three cities above. city2400 and
     * the playtest's city in its last two thousand months sit at 3,000 to
     * 3,800; Jerus's at 5,684.
     */
    public static final double CROWDING_MIDPOINT = 4_000;

    /**
     * How sharply the premium climbs through the midpoint: the curve's power
     * (0.7.55). At 5.3 a city ten per cent more crowded than the midpoint is
     * quoted 24% more - so buying ground, which spreads the same people over
     * more of it, makes the next tract cheaper.
     */
    public static final double CROWDING_STEEPNESS = 5.3;

    /**
     * The most crowding can multiply the ground's price by, however crowded
     * the city (0.7.55). With the base at $0.70 that is $84 a square foot at
     * the founding's US prices - Halifax runs $15-50, Manhattan about $2,700;
     * see below.
     */
    public static final double CROWDING_CEILING = 120;

    /**
     * What a square kilometre of fresh water sells for, against dry ground:
     * 45% (the map mockup's figure, spec-land star 6). Water cannot be built
     * on, but a lake or a river is what a water plant draws from (batch J2).
     */
    public static final double FRESH_PRICE_SHARE = 0.45;

    /** ...and of sea: 8% (the mockup's), the reach a desalination plant needs and nothing else does. */
    public static final double SEA_PRICE_SHARE = 0.08;

    /*
     * THE ORE UNDER AN OFFER is priced at its resource's share of its good's
     * world export price, at the world's price level (Resource.inGroundShare()):
     * iron at 1/350 of the floor of US$140 a tonne, which is the $0.40 a
     * tonne in the ground the office charged since parcels carried ore - "a
     * three-million-tonne deposit costs $1.2M, and a mine feeding local mills
     * clears about $62k a month, so the ground is roughly a year and a half of
     * the mine's profit". A resource with no good yet is free. Until 0.7.57 the
     * office drew an offer's sites (one to four, each needing room for a
     * mine's 400,000 sq ft) and tonnes (1.5 to 6 Mt a site) itself; they are
     * the world's fields now (Resource, World).
     */

    /* ------------------------- what businesses pay -------------------------

       TWO PRICES, TWO DIFFERENT MARKETS, and they were only nominally different
       before.

       OUTSIDE the city, the price of ground the city can annex rises as the
       city crowds onto its land (THE CROWDING PREMIUM above, since 0.7.55;
       before it, more blocks owned and more people made the next tract
       dearer). That is what marketPricePerSqFt carries.

       INSIDE the city, none of that matters. A developer does not care what the
       city paid for the ground; they care whether there is anywhere left to
       build. So the inside price is set by SCARCITY and nothing else: plenty of
       free land makes it cheap, a built-out city makes it dear.

       THE OLD VERSION MEASURED SCARCITY WITH UTILISATION, WHICH DOES NOT MOVE.
       Measured over 2,400 months of an ordinary game, utilisation sat between
       86% and 100% the entire time - the city only ever annexes when it has run
       out - so `SCARCITY_MARKUP * utilisation` was very nearly a constant. The
       markup ranged 85% to 105% across the whole run while both prices rose 17x
       together. The inside price was the outside price doubled, and the word
       "scarcity" was decoration.

       PRESSURE IS BUILT AGAINST FREE, which does move, and sharply:

           pressure = allocated / available

       At half built that is 1; at 90% it is 9; at 99% it is 99. The same city
       before and after annexing two blocks reads very differently, which is the
       entire point - buying land is supposed to make land cheaper.

       Saturating rather than linear, because pressure is unbounded and a linear
       response to 99 would price a nearly-full city off the map.
       ------------------------------------------------------------------- */

    /** Multiplier on acquisition cost when land is abundant. */
    private static final double SCARCITY_FLOOR = .65;

    /** Multiplier when there is effectively nothing left. */
    private static final double SCARCITY_CEILING = 1.90;

    /**
     * Pressure at which the curve is half way up.
     *
     * Sets where the city stops making money on land: the multiplier passes 1.0
     * at a pressure of about 1.6, which is roughly 61% built. Above that - which
     * is where ordinary play sits - the city profits on every sale. Below it,
     * a city that has annexed far more than it can use is selling ground for
     * less than it paid, which is the whole point of letting the margin go
     * negative. Over-buying should cost something.
     */
    private static final double SCARCITY_MIDPOINT = 4.0;

    /* ---------------------------- the offers ---------------------------- */

    /** The twenty-four standing, one a place, side by side and place by place; null where a place waits empty. */
    private final LandParcel[] offers = new LandParcel[OFFERS];
    private int nextId = 1;

    /** The city's land the offers stand round; none on a bare office, which lists nothing. */
    private CityLand land;

    /** The offers' rectangles on the land's grid, as GridOffers lists and clips them; null on a bare office. */
    private GridOffers places;

    /** The place an offer was last taken from, listed first when the shelf is filled again (GridOffers.relist()'s order); -1 for none. */
    private int takenFrom = -1;

    /** The month the office lists in, for each offer's record. */
    private int month;

    /**
     * Ground price per square foot right now, before any parcel's ore premium,
     * in LOCAL money at the founding rate - the anchor the inside price is
     * struck from (basePricePerSqFt), and since 0.7.6 nothing else.
     */
    private double marketPricePerSqFt = BASE_PRICE_PER_SQ_FT;

    /**
     * ...and what the world asks for the same ground, in thousands of US
     * dollars (0.7.6): every parcel listed from now on is priced off this, and
     * it is the figure the history keeps as landPrice.
     */
    private double groundUsdPerSqFt = BASE_PRICE_PER_SQ_FT;

    /**
     * THE PRICE'S PARTS, AS STRUCK (0.7.55): the city's crowding - people
     * per square kilometre of its land - the premium it came to, and the
     * world's price level, so groundUsdPerSqFt is exactly
     * BASE_PRICE_PER_SQ_FT x usPriceLevel x crowdingPremium and the land
     * office can say so. Saved with the prices (getPriceState()): the load
     * path does not re-strike them.
     */
    private double crowding;
    private double crowdingPremium = 1;
    private double usPriceLevel = 1;

    /** What businesses are charged. Derived, not set. */
    private double salePricePerSqFt = BASE_PRICE_PER_SQ_FT * SCARCITY_FLOOR;

    /* ===================================================================
       PRICING
       =================================================================== */

    /**
     * Re-prices the market and lists the next offer of any place without one.
     *
     * Called once a month and after every purchase. Existing offers are never
     * touched: a new market price only affects offers listed from now on.
     *
     * At the founding's US prices: a land office with no world behind it,
     * what the harnesses sample.
     *
     * @param ownedSqFt     everything the city has annexed
     * @param allocatedSqFt what is standing on or being built on
     * @param population    residents - over the land, how crowded the city is
     */
    public void update(double ownedSqFt, double allocatedSqFt, long population) {
        update(ownedSqFt, allocatedSqFt, population, 1);
    }

    /**
     * ...and at the world's price level (0.7.55): US prices against the
     * founding's, WorldEconomy.getPriceLevel() - the dollar's own inflation,
     * which the world's price follows and the city's does not.
     */
    public void update(double ownedSqFt, double allocatedSqFt, long population, double usPrices) {
        update(ownedSqFt, allocatedSqFt, population, usPrices, month);
    }

    /** ...in a month, which each offer listed now records (0.7.57). */
    public void update(double ownedSqFt, double allocatedSqFt, long population, double usPrices, int month) {

        this.month = month;

        // CROWDED, not big (0.7.55). See THE CROWDING PREMIUM above.
        crowding = peoplePerKm2(population, ownedSqFt);
        crowdingPremium = crowdingPremium(crowding);
        usPriceLevel = usPrices > 0 && Double.isFinite(usPrices) ? usPrices : 1;
        // The same premium on both bases: the world's price in dollars, which
        // the listing is priced from, at the world's price level; and the
        // local anchor the inside price is struck from, at the price level
        // the city expects (seedConstants()). Equal at the founding rate and
        // unit, and one at parity (basePricePerSqFt).
        groundUsdPerSqFt   = BASE_PRICE_PER_SQ_FT * usPriceLevel * crowdingPremium;
        marketPricePerSqFt = basePricePerSqFt * crowdingPremium;

        salePricePerSqFt = marketPricePerSqFt * scarcityMultiplier(ownedSqFt, allocatedSqFt);

        // The places that have no offer, at the city's level now (a place
        // with no room waits). Offers standing keep the ground and the price
        // they were listed at.
        listMissing();

        // The player's drafts (BL1) are measured again at the price struck now - none while no one is picking.
        remeasureDrafts();
    }

    /**
     * How dear inside land is, as a multiple of what the ground cost outside.
     *
     * ANCHORED TO ACQUISITION COST, and that is deliberate rather than lazy. The
     * alternative - a fixed base scaled only by scarcity - was measured and
     * rejected: it leaves the inside price roughly flat for the whole game while
     * the outside price rises 17x, so a mature city buys at $13 and sells at
     * $1.50 on every square foot forever. That is not a bet, it is a leak.
     *
     * Anchoring keeps the two prices in the same band so the MARGIN can go
     * either way, which is what makes annexation a judgement call. Scarcity
     * decides which way:
     *
     *     ~60% built and falling  ->  below cost, the city eats the difference
     *     ~90% built              ->  about 1.5x cost
     *     nearly full             ->  approaching 1.9x
     *
     * So "the more land available, the cheaper for investors" holds exactly, and
     * a city that over-annexes pays for the privilege.
     */
    public double scarcityMultiplier(double ownedSqFt, double allocatedSqFt) {

        double available = ownedSqFt - allocatedSqFt;

        // Nothing left at all. Not a divide-by-zero - it is the most expensive
        // the land can possibly be, which is what the ceiling is for.
        if (available <= 0) {
            return SCARCITY_CEILING;
        }
        if (allocatedSqFt <= 0) {
            return SCARCITY_FLOOR;
        }

        double pressure = allocatedSqFt / available;

        return SCARCITY_FLOOR + (SCARCITY_CEILING - SCARCITY_FLOOR)
                * (pressure / (pressure + SCARCITY_MIDPOINT));
    }

    /**
     * The inside price's anchor: the ground price per square foot in local
     * money at the founding rate, in thousands. Not what the city pays since
     * 0.7.6 - that is getGroundUsdPerSqFt() at today's rate.
     */
    public double getMarketPricePerSqFt() { return marketPricePerSqFt; }

    /** The local anchor itself, before the premiums: BASE_PRICE_PER_SQ_FT in today's unit at the expected price level (0.7.42, Game.restrikeMoneyConstants()) - what ExpectationsCheck reads. */
    public double getBasePricePerSqFt() { return basePricePerSqFt; }

    /** Ground price per square foot the world asks today, in thousands of US dollars (0.7.6). */
    public double getGroundUsdPerSqFt()   { return groundUsdPerSqFt; }

    /** What a business pays the city per square foot, in thousands. */
    public double getSalePricePerSqFt()   { return salePricePerSqFt; }

    /* ------------------------------ FARMLAND (RG1) ------------------------------
       The sellers' farmland price: what the farmland reserve sells and assesses
       its ground at (Zoning's THE FARMLAND RESERVE). The reference nation's
       published farmland a hectare - Canada's, Statistics Canada's farm land and
       buildings at July 1 2024, US$9,563.86 a hectare in LandFactors' table
       (land-2024.json) - carried to 2025's dollars by the US CPI and struck on
       the local anchor as BASE_PRICE_PER_SQ_FT is, so it is farmlandOfBase() of
       the anchor (0.130: $0.091 a square foot against the base's $0.70, the
       "farm average $0.10" of THE CROWDING PREMIUM); times the land factor of the
       nation the city stands in this month (LandSellers.host(),
       LandFactors.factorAt()), the seller of its own ground and of every plot
       no other nation owns. No crowding premium and no scarcity: the ground at
       what a farm's ground sells for there, at the price level the city
       expects. A generated world has no sellers and is Canada's, at factor 1.
       ------------------------------------------------------------------------- */

    /** farmlandOfBase(), once read. */
    private static double farmlandOfBase = Double.NaN;

    /** The reference nation's farmland a square foot over BASE_PRICE_PER_SQ_FT: its price a hectare (LandFactors.referenceUsdPerHectare(), US$ of 2024) in 2025's dollars, a thousandth (money here is in thousands) over a hectare's square feet, at the founding's level as the base is. Read from the table, not set. */
    public static double farmlandOfBase() {
        double f = farmlandOfBase;
        if (Double.isNaN(f)) {
            f = LandFactors.referenceUsdPerHectare() * PriceLevel.usCpi(PriceLevel.LAST_YEAR) / PriceLevel.usCpi(LandFactors.BASE_YEAR)
                    / 1000 / (LandManager.SQ_FT_PER_KM2 / 100) * PriceLevel.FACTOR / BASE_PRICE_PER_SQ_FT;
            farmlandOfBase = f;
        }
        return f;
    }

    /** The land factor of the nation the city stands in, this month (LandFactors.factorAt()): 1 with no sellers, as every offer then is. */
    public double hostLandFactor() {
        LandFactors f = sellers == null ? null : sellers.factors();
        return f == null ? 1.0 : f.factorAt(sellers.host(), month);
    }

    /** The sellers' farmland price a square foot, local money in thousands (RG1): the anchor times farmlandOfBase() times the host's land factor - no crowding premium, no scarcity. */
    public double getFarmlandPricePerSqFt() {
        return basePricePerSqFt * farmlandOfBase() * hostLandFactor();
    }

    /**
     * A city's crowding (0.7.55): its people per square kilometre of the land
     * it owns - the measure the premium reads. 0 with nobody; with people and
     * no land at all, infinitely crowded, which the premium reads as its
     * ceiling.
     */
    public static double peoplePerKm2(long population, double ownedSqFt) {
        if (population <= 0) return 0;
        double km2 = LandManager.km2(ownedSqFt);
        return km2 > 0 ? population / km2 : Double.POSITIVE_INFINITY;
    }

    /**
     * What crowding multiplies the ground's price by (0.7.55): 1 for an empty
     * city, CROWDING_CEILING at the limit, half way at CROWDING_MIDPOINT. See
     * THE CROWDING PREMIUM. Written as 1 / (1 + (midpoint / d)^power) so an
     * infinitely crowded city reads 1, not infinity over infinity.
     */
    public static double crowdingPremium(double peoplePerKm2) {
        if (!(peoplePerKm2 > 0)) return 1;
        double share = 1 / (1 + Math.pow(CROWDING_MIDPOINT / peoplePerKm2, CROWDING_STEEPNESS));
        return 1 + (CROWDING_CEILING - 1) * share;
    }

    /** The crowding the ground was last priced at: people per square kilometre of the city's land (0.7.55); 0 until a city's first month on 0.7.55. */
    public double getCrowding()           { return crowding; }

    /** ...the premium it came to: what crowding multiplies the ground's price by (0.7.55). */
    public double getCrowdingPremium()    { return crowdingPremium; }

    /** ...and the world's price level the dollar price was struck at: US prices against the founding's (0.7.55). */
    public double getUsPriceLevel()       { return usPriceLevel; }

    /* ===================================================================
       LISTING AN OFFER (0.7.57; on the block grid since 0.7.67)

       Each place's offer is the rectangle GridOffers lists for it against
       the offers standing (spec-grid star 4), its ground counted plot by
       plot on the world when it is listed (CityLand.groundOf()) and priced
       then (price()) - frozen into the offer, which is why what is listed
       stays listed. Ids are handed out in the order places are listed - the
       place just bought first, then every empty one North 1 to West 6 - so
       the same city listing the same places in the same order sees the same
       offers. In US dollars since 0.7.6: the rate the city will pay it at is
       the day's, not the listing's.
       =================================================================== */

    /** Puts the office on a city's land with nothing on its shelf: what LandManager does when a city is founded, converted, loaded or restated. */
    void attach(CityLand land) {
        if (latestDraft != null) latestDraft.cancel();
        latestDraft = null;
        this.land = land;
        // ...and the sellers of another world's ground are not this land's (WN5): dropped, and the office prices as it always did.
        if (sellers != null && land != null && !sellers.standsOn(land.key())) sellers = null;
        this.places = land == null ? null : new GridOffers(land.grid(), land.siteX(), land.siteY());
        this.takenFrom = -1;
        java.util.Arrays.fill(offers, null);
        drafts.clear();
        draftGround.clear();
    }

    /** The city's land the offers stand round, or null on a bare office. */
    public CityLand getLand() { return land; }

    /** Lists every place without an offer - the one an offer was just taken from first, then North 1 to West 6 - at the prices last struck; a place with no room waits empty. */
    void listMissing() {
        if (land == null) return;
        if (places == null || places.grid() != land.grid()) restand();
        if (takenFrom >= 0 && offers[takenFrom] == null) listIn(takenFrom);
        takenFrom = -1;
        for (int i = 0; i < OFFERS; i++) if (offers[i] == null) listIn(i);
    }

    /** Lists place i (side i / OFFERS_A_SIDE, place i % OFFERS_A_SIDE) and stands it, or leaves it waiting. */
    private void listIn(int i) {
        int side = i / OFFERS_A_SIDE, place = i % OFFERS_A_SIDE;
        GridOffers.Rect r = places.list(side, place);
        if (r != null && !onThePlanet(r.x0(), r.y0(), r.x1(), r.y1())) r = null;   // PLN2: no offer of ground off the planet
        places.stand(side, place, r);
        offers[i] = r == null ? null : measure(r);
    }

    /** The offers standing, stood again on a grid of the land's: what a restore or a hand-made listing goes through. */
    private void restand() {
        places = new GridOffers(land.grid(), land.siteX(), land.siteY());
        for (int i = 0; i < OFFERS; i++) {
            LandParcel p = offers[i];
            if (p != null) places.stand(i / OFFERS_A_SIDE, i % OFFERS_A_SIDE, p.rect());
        }
    }

    /**
     * An offer of a rectangle: its ground the plots of it the city does not
     * own, counted on the world (CityLand.groundOf()), the fields on that
     * ground (CityLand.fieldsOn()) and its forest's timber, priced at the
     * ground's dollar price struck last (price()), under a new id. Not put
     * on the shelf - listMissing() does that.
     */
    LandParcel measure(GridOffers.Rect r) {
        return measure(r, nextId++, month);
    }

    /** ...under a given id, as listed in a given month. */
    private LandParcel measure(GridOffers.Rect r, int id, int listedIn) {
        return priceGround(readGround(r), id, listedIn);
    }

    /** Geometry and seller parts of unowned ground; once made, only read, including after a worker hands it back. */
    private record DraftGround(GridOffers.Rect rect, CityLand.Ground ground, int[] sites, double[] amounts,
                               List<LandSellers.Part> parts, long plots, Linkage linkage) { }

    /** A measured landmass split at a linked-set version: numbers only, no reference to the live landmass books. */
    private record Linkage(int version, double dry, double buildable, int largest) { }

    /** Measured geometry is keyed by its plots; a level change changes the parcel's label, never these plots (WN5c review). */
    private record DraftRect(long x0, long y0, long x1, long y1) { }

    private static DraftRect draftRect(GridOffers.Rect r) { return new DraftRect(r.x0(), r.y0(), r.x1(), r.y1()); }

    private DraftGround readGround(GridOffers.Rect r) {
        // (PLN2) The ground counted once and the fields walked once: the offer's figures, and the sellers' one part where one nation sells it all.
        long[] wide = land.unownedCounts(r.x0(), r.y0(), r.x1(), r.y1());
        CityLand.Ground ground = land.groundOf(wide);
        double[] km2 = ground.km2();
        int[] sites = new int[CityLand.KINDS];
        double[] amounts = new double[CityLand.KINDS];
        land.fieldsOn(r.x0(), r.y0(), r.x1(), r.y1(), sites, amounts);
        int[] fieldSites = sites.clone();
        double[] fieldAmounts = amounts.clone();
        amounts[Resource.FOREST.ordinal()] = Math.rint(km2[CityLand.FOREST] * World.FOREST_M3_PER_KM2);
        List<LandSellers.Part> parts = sellers == null ? List.of()
                : sellers.split(land, r.x0(), r.y0(), r.x1(), r.y1(), km2[CityLand.SEA], wide, fieldSites, fieldAmounts);
        return new DraftGround(r, ground, sites, amounts, parts, land.grid().unowned(r.x0(), r.y0(), r.x1(), r.y1()), null);
    }

    /** Prices retained geometry at THIS office's month and price, without walking the seller plots again (WN5c). */
    private LandParcel priceGround(DraftGround measured, int id, int listedIn) {
        return priceGround(measured, id, listedIn, true);
    }

    private LandParcel priceGround(DraftGround measured, int id, int listedIn, boolean linkage) {
        GridOffers.Rect r = measured.rect();
        CityLand.Ground ground = measured.ground();
        double[] km2 = ground.km2();
        int[] sites = measured.sites();
        double[] amounts = measured.amounts();
        // The one door an offer is priced through (measure() for a listing, a restating, a draft and a quote): with no sellers, price() as ever.
        List<LandParcel.Sale> sold = List.of();
        double usd;
        if (sellers == null) {
            usd = price(km2, ground.relief(), amounts, groundUsdPerSqFt, usPriceLevel);
        } else {
            sold = new ArrayList<>();
            usd = priceBySellers(measured.parts(), sold);
        }
        LandParcel offer = new LandParcel(id, r.side(), r.place(), r.level(), r.x0(), r.y0(), r.x1(), r.y1(), km2, ground.relief(), sites, amounts, usd, listedIn);
        offer.setSellers(sold);
        // ...and what of it is on ground the city has not linked (ET5): derived, never in the offer's record.
        if (linkage && landmasses != null) {
            Linkage link = measured.linkage();
            if (link != null && link.version() == landmasses.version()) offer.setUnlinked(link.dry(), link.buildable(), link.largest());
            else landmasses.offerSplit(World.of(land.key()), land, offer);
        }
        return offer;
    }

    /*
     * THE NATIONS THAT SELL THE GROUND (WN5, 2026-11-01; docs/studies/spec-nations.md 6.2-6.4; LandSellers, LandFactors). On a real-Earth world each part of
     * an offer is priced at today's dollar formula times its seller's land factor, and the offer's price is the parts' sum rounded once; the offer keeps
     * the whole rectangle's ground, relief, sites and amounts as ever - the parts only price and name (LandParcel.getSellers()). Null on a generated
     * world, with no world file and on the literals: every offer is then the host's whole at factor 1, and measure() is what it always was.
     */

    /** The sellers of the city's ground, null for none. Game hands them in (setSellers()); the office drops them when its land is put on another world (attach()). */
    private LandSellers sellers;

    /** The nations that sell the ground the offers stand on, or null where none does (a generated world, no world file, the literals). */
    public LandSellers getSellers() { return sellers; }

    /** Hands the office the sellers of its land (Game, before the founding's listing and in the load path); null for none. Offers listed from now on are priced by them. */
    void setSellers(LandSellers sellers) {
        if (this.sellers != sellers) draftGround.clear();
        this.sellers = sellers;
    }

    /** Sets the month the office prices in: the load path's, where the office has not been through update() yet and a quote's land factors move with the month. Only with sellers - without them the month is read by nothing a quote prices. */
    void syncMonth(int month) {
        if (sellers != null) this.month = month;
    }

    /**
     * An offer's price with sellers: each part of its ground (LandSellers.split()) priced raw at the dollar formula of its own km2, relief and
     * fields (forest's timber from the part's own forest, as measure() does for the whole), times its seller's land factor this month; the parts added
     * in the order split() gives them, and rounded once. `sold` is filled with a Sale for each part - its area and its share of the price, the last
     * part with ground taking what the others leave so the shares add up to the price exactly (all to the first where the parts are worth nothing).
     * One part at factor 1 is the raw price times 1.0, so the price is price()'s to the bit.
     */
    private double priceBySellers(List<LandSellers.Part> parts, List<LandParcel.Sale> sold) {
        LandFactors factors = sellers.factors();
        int n = parts.size();
        double[] weight = new double[n];
        double sum = 0;
        for (int i = 0; i < n; i++) {
            LandSellers.Part part = parts.get(i);
            double[] own = part.km2();
            double[] amounts = part.amounts().clone();
            amounts[Resource.FOREST.ordinal()] = Math.rint(own[CityLand.FOREST] * World.FOREST_M3_PER_KM2);
            double raw = rawPrice(own, part.relief(), amounts, groundUsdPerSqFt, usPriceLevel);
            weight[i] = raw * (factors == null ? 1.0 : factors.factorAt(part.seller(), month));
            sum += weight[i];
        }
        double usd = rounded(sum);
        int last = 0;
        for (int i = 0; i < n; i++) if (weight[i] > 0) last = i;
        boolean shared = sum > 0 && Double.isFinite(sum);
        double others = 0;
        double[] share = new double[n];
        for (int i = 0; i < n; i++) {
            if (!shared) share[i] = i == 0 ? usd : 0;
            else if (i != last) {
                share[i] = usd * weight[i] / sum;
                others += share[i];
            }
        }
        if (shared) share[last] = Math.max(0, usd - others);
        for (int i = 0; i < n; i++) sold.add(new LandParcel.Sale(parts.get(i).seller(), parts.get(i).km2()[CityLand.TOTAL], share[i]));
        return usd;
    }

    /** The city's ground by landmass (ET5), which splits each offer's ground by linked and unlinked; null on an office with none, a bare one's harness-made. LandManager hands it in. */
    private Landmasses landmasses;

    /** Hands the office the city's landmasses (LandManager's constructor): every offer listed or restored from now on is split against them. */
    void setLandmasses(Landmasses landmasses) {
        if (this.landmasses != landmasses) draftGround.clear();
        this.landmasses = landmasses;
    }

    /**
     * Splits every offer standing again against the linked landmasses as they are now (ET5): what a land change or a
     * change to the linked set asks, since an offer's ground is frozen at its listing but which of it is unlinked is not.
     * Their ground, price and ids stay as they were listed.
     */
    void restateOffers() {
        if (landmasses == null || land == null) return;
        World world = World.of(land.key());
        for (LandParcel p : offers) if (p != null) landmasses.offerSplit(world, land, p);
        if (holdingDrafts) return;
        for (int i = drafts.size() - 1; i >= 0; i--) {
            LandParcel d = drafts.get(i);
            DraftGround measured = draftGround.get(draftRect(d.rect()));
            if (asynchronousDrafts) {
                if (measured == null || !linkedAsMeasured(measured)
                        || measured.plots() != land.grid().unowned(d.getX0(), d.getY0(), d.getX1(), d.getY1())) {
                    drafts.remove(i);
                    draftGround.remove(draftRect(d.rect()));
                }
            } else landmasses.offerSplit(world, land, d);
        }
    }

    /**
     * THE WORLD'S FIELDS CHANGED UNDER THE OFFERS (0.7.99, batch W1): every
     * offer standing measured again on the world as it is now - the same
     * place, rectangle, id and month listed; its ground counted, its fields
     * the world's (CityLand.fieldsOn()) and its price struck again at the
     * prices last struck (price()). What a save from before 0.7.99 has done
     * to its offers once, at its first load (Game): they were listed on the
     * old world's fields, which are gone from every plot the city does not
     * own. Returns how many held a deposit before and how many do now, of
     * iron and oil: {iron before, iron now, oil before, oil now}.
     */
    public int[] remeasureStanding() {
        int[] seen = new int[4];
        if (land == null) return seen;
        for (int i = 0; i < OFFERS; i++) {
            LandParcel p = offers[i];
            if (p == null) continue;
            if (p.getSites(Resource.IRON) > 0) seen[0]++;
            if (p.getSites(Resource.OIL) > 0) seen[2]++;
            LandParcel again = measure(p.rect(), p.getId(), p.getListedMonth());
            offers[i] = again;
            if (again.getSites(Resource.IRON) > 0) seen[1]++;
            if (again.getSites(Resource.OIL) > 0) seen[3]++;
        }
        return seen;
    }

    /** The city's block level now: LandGrid.levelFor() of every plot it owns - what a new offer's blocks are, or one finer (spec-grid star 2); 0 on a bare office. */
    public int getLevel() { return land == null ? 0 : land.level(); }

    /**
     * An offer's price, in thousands of US dollars (spec-land star 6): the
     * ground's dollar price a square foot on its dry ground, FRESH_PRICE_SHARE
     * of it on its fresh water and SEA_PRICE_SHARE on its sea; and each
     * resource the city can use at its share of its good's world export
     * price, at the world's price level (Resource.inGroundShare()) - a
     * resource with no good is free. Rounded to US$5k, as the parcels were:
     * nobody wants to compare US$103,847 against US$98,211.
     */
    public static double price(double[] km2, double[] amounts, double groundUsdPerSqFt, double usPriceLevel) {
        return rounded(rawPrice(km2, amounts, groundUsdPerSqFt, usPriceLevel));
    }

    /** price() before its rounding (WN5: the parts of an offer are priced raw, added at their sellers' factors and rounded once). */
    private static double rawPrice(double[] km2, double[] amounts, double groundUsdPerSqFt, double usPriceLevel) {
        double ground = groundKm2(km2);
        return rawPlusResources(groundUsdPerSqFt * ground * LandManager.SQ_FT_PER_KM2, amounts, usPriceLevel);
    }

    /**
     * The step an offer's price is rounded to, in thousands of US dollars: US$5k, as the parcels were (nobody wants to compare US$103,847 against
     * US$98,211). Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1): at 1900's prices a fixed US$5k would round
     * every small offer to a few steps, or to none.
     */
    public static final double PRICE_STEP_USD = 5 * PriceLevel.FACTOR;

    /** The resources' share of an offer's price added to the ground's, in thousands of US dollars (price()'s second half), before its rounding to PRICE_STEP_USD (rounded()). Adds in Resource's order to the figure it is handed, as price() always did. */
    private static double rawPlusResources(double groundUsd, double[] amounts, double usPriceLevel) {
        double usd = groundUsd;
        for (Resource r : Resource.values()) {
            if (r.good() == null || !(r.inGroundShare() > 0)) continue;
            usd += amounts[r.ordinal()] * r.good().worldExportPrice() * r.inGroundShare() * usPriceLevel;
        }
        return usd;
    }

    /** A price rounded to PRICE_STEP_USD. */
    private static double rounded(double usd) {
        return Math.round(usd / PRICE_STEP_USD) * PRICE_STEP_USD;
    }

    /* ----- a price for each class of ground (ET3; spec-earth2-terrain 5.1, 5.2) ----- */

    /**
     * THE RESIDUAL PRICE of a square foot of dry ground of one relief (ET3, spec-earth2-terrain 5.1), in the money
     * the three prices are given in: `going` is flat ground's price (the market times crowding, times scarcity inside
     * the city), `base` the price of unwanted ground (BASE_PRICE_PER_SQ_FT at the price level) and `prep` what
     * preparing a square foot of foothill costs. FLAT is the going price; FOOTHILL the going price less its
     * preparation, never below the base price; STEEP and VERY_STEEP the base price - only works use them, and none
     * would pay more for ground it could as well put elsewhere. No class is ever dearer than flat: where the going
     * price is under the base price, every class is the going price.
     */
    public static double reliefPrice(int relief, double going, double base, double prep) {
        switch (relief) {
            case World.FOOTHILL:
                return Math.min(going, Math.max(base, going - prep));
            case World.STEEP:
            case World.VERY_STEEP:
                return Math.min(going, base);
            default:
                return going;
        }
    }

    /** What preparing a square foot of foothill costs at the world's price level, in thousands of US dollars: SitePreparation's dollars a m2, over a thousand, a square foot's worth of m2 (LandManager.SQ_M_PER_SQ_FT), at the price level. */
    public static double prepUsdPerSqFt(double usPriceLevel) {
        return SitePreparation.USD_PER_M2 / 1000 * LandManager.SQ_M_PER_SQ_FT * usPriceLevel;
    }

    /** Whether a ground's relief row has no foothill, steep or very steep ground in it: a null row, a row of another width, and every generated world's. Such an offer is priced and ranked exactly as it was before ET3. */
    private static boolean allFlat(double[] relief) {
        return relief == null || relief.length != CityLand.RELIEF_AREAS
                || !(relief[CityLand.RELIEF_FOOTHILL] > 0 || relief[CityLand.RELIEF_STEEP] > 0 || relief[CityLand.RELIEF_VERY_STEEP] > 0);
    }

    /** ...for an offer: its own relief (LandParcel.getReliefKm2()). */
    static boolean allFlat(LandParcel p) {
        return !(p.getReliefKm2(CityLand.RELIEF_FOOTHILL) > 0 || p.getReliefKm2(CityLand.RELIEF_STEEP) > 0
                || p.getReliefKm2(CityLand.RELIEF_VERY_STEEP) > 0);
    }

    /**
     * An offer's price with its dry ground by relief (ET3, spec-earth2-terrain 5.2), in thousands of US dollars:
     * flat ground at the dollar price a square foot, foothill at its residual price (reliefPrice(): that price less
     * the preparation, never under the base price), steep and very steep at the base price; fresh water and sea at
     * their shares of the flat price, each resource at its share of its good's price, as price() prices them, rounded
     * to US$5k. `relief` is the ground's CityLand.RELIEF_AREAS figures (LandParcel.reliefRow(), CityLand.Ground.relief());
     * with none of foothill, steep or very steep in it, or no row, this is the four-argument price() to the bit.
     */
    public static double price(double[] km2, double[] relief, double[] amounts, double groundUsdPerSqFt, double usPriceLevel) {
        return rounded(rawPrice(km2, relief, amounts, groundUsdPerSqFt, usPriceLevel));
    }

    /** price() with relief before its rounding (WN5). */
    private static double rawPrice(double[] km2, double[] relief, double[] amounts, double groundUsdPerSqFt, double usPriceLevel) {
        if (allFlat(relief)) return rawPrice(km2, amounts, groundUsdPerSqFt, usPriceLevel);
        double base = BASE_PRICE_PER_SQ_FT * usPriceLevel;
        double prep = prepUsdPerSqFt(usPriceLevel);
        double dry = relief[CityLand.RELIEF_FLAT] * reliefPrice(World.FLAT, groundUsdPerSqFt, base, prep)
                + relief[CityLand.RELIEF_FOOTHILL] * reliefPrice(World.FOOTHILL, groundUsdPerSqFt, base, prep)
                + (relief[CityLand.RELIEF_STEEP] + relief[CityLand.RELIEF_VERY_STEEP]) * reliefPrice(World.STEEP, groundUsdPerSqFt, base, prep);
        double water = groundUsdPerSqFt * (FRESH_PRICE_SHARE * km2[CityLand.FRESH] + SEA_PRICE_SHARE * km2[CityLand.SEA]);
        return rawPlusResources((dry + water) * LandManager.SQ_FT_PER_KM2, amounts, usPriceLevel);
    }

    /** The ground flat at the going dollar price, in thousands of US dollars a square foot: what the office asks for flat ground now (getGroundUsdPerSqFt()). */
    public double getFlatUsdPerSqFt() { return groundUsdPerSqFt; }

    /** ...for foothill: the going price less its preparation, never under the base price (reliefPrice()). */
    public double getFoothillUsdPerSqFt() {
        return reliefPrice(World.FOOTHILL, groundUsdPerSqFt, BASE_PRICE_PER_SQ_FT * usPriceLevel, prepUsdPerSqFt(usPriceLevel));
    }

    /** ...for steep and very steep ground: the base price (reliefPrice()), never over the flat price. */
    public double getSteepUsdPerSqFt() {
        return reliefPrice(World.STEEP, groundUsdPerSqFt, BASE_PRICE_PER_SQ_FT * usPriceLevel, prepUsdPerSqFt(usPriceLevel));
    }

    /**
     * An offer's ground that a building can stand on, in square kilometres (ET3): its flat and its foothill, which
     * buildings may use (LandManager, BUILDABLE BY SLOPE); the steep and very steep ground is for works. An offer
     * all flat is its whole dry ground. Since ET5 less what of it is on a landmass the city has not linked
     * (LandParcel.getUnlinkedBuildableKm2()): ground across the water is no room for a building until a port stands there.
     */
    public static double buildableKm2(LandParcel p) {
        if (p.getUnlinkedBuildableKm2() > 0) return Math.max(0, wholeBuildableKm2(p) - p.getUnlinkedBuildableKm2());
        return allFlat(p) ? p.getDryKm2() : p.getReliefKm2(CityLand.RELIEF_FLAT) + p.getReliefKm2(CityLand.RELIEF_FOOTHILL);
    }

    /** An offer's buildable ground whether or not it is linked (buildableKm2() before ET5), square kilometres. */
    private static double wholeBuildableKm2(LandParcel p) {
        return allFlat(p) ? p.getDryKm2() : p.getReliefKm2(CityLand.RELIEF_FLAT) + p.getReliefKm2(CityLand.RELIEF_FOOTHILL);
    }

    /** ...in square feet. */
    public static double buildableSqFt(LandParcel p) {
        if (p.getUnlinkedBuildableKm2() > 0) return buildableKm2(p) * LandManager.SQ_FT_PER_KM2;
        return allFlat(p) ? p.getSizeSqFt()
                : (p.getReliefKm2(CityLand.RELIEF_FLAT) + p.getReliefKm2(CityLand.RELIEF_FOOTHILL)) * LandManager.SQ_FT_PER_KM2;
    }

    /** An offer's price with the preparation of its foothill added, in thousands of US dollars (ET3, spec 5.2): what a buyer who builds on all of it pays to have it ready. An offer without foothill is its price. */
    public double priceWithPrepUsd(LandParcel p) {
        double foothill = p.getReliefKm2(CityLand.RELIEF_FOOTHILL);
        return foothill > 0 ? p.getPriceUsd() + foothill * LandManager.SQ_FT_PER_KM2 * prepUsdPerSqFt(usPriceLevel) : p.getPriceUsd();
    }

    /**
     * The buildable square kilometres a thousand US dollars, counting preparation (ET3, spec-earth2-terrain 5.2):
     * what the pickers rank offers by in place of the dry square kilometres a dollar. An offer's flat and foothill
     * over its price with its foothill prepared (priceWithPrepUsd()), with getDryKm2PerUsd()'s conventions for a price
     * of nothing: infinitely good with ground, worth nothing without. An offer all flat answers getDryKm2PerUsd()
     * itself, to the bit.
     */
    public double buildableKm2PerUsd(LandParcel p) {
        if (allFlat(p) && !(p.getUnlinkedBuildableKm2() > 0)) return p.getDryKm2PerUsd();
        double buildable = buildableKm2(p);
        double cost = priceWithPrepUsd(p);
        return cost > 0 ? buildable / cost : (buildable > 0 ? Double.POSITIVE_INFINITY : 0);
    }

    /** Whether any of these offers has ground a building can stand on (buildableKm2()): when none has, the pickers rank by dry ground as they always did, so a city in the mountains still has a best. */
    public static boolean anyBuildable(Iterable<LandParcel> offers) {
        for (LandParcel p : offers) if (p != null && buildableKm2(p) > 0) return true;
        return false;
    }

    /** What the pickers rank an offer by: buildableKm2PerUsd() where `byBuildable`, else its dry square kilometres a dollar (getDryKm2PerUsd()) - anyBuildable() says which. */
    public double rankPerUsd(LandParcel p, boolean byBuildable) {
        return byBuildable ? buildableKm2PerUsd(p) : linkedDryKm2PerUsd(p);
    }

    /**
     * Whether any of an offer's dry ground is on ground that is room (ET5): all but an offer wholly across the water from every
     * landmass the city has linked, which ranks at nothing and is the best of a shelf only when the whole shelf is such offers
     * (bestValue() still answers one: a city on a spit has a best). What the test player's room-buying moves ask before they buy.
     * True for every offer of a city with nothing unlinked on the shelf.
     */
    public static boolean hasLinkedDry(LandParcel p) {
        // ...to a square foot: the unlinked and the whole dry ground are counted apart and differ in the last bits.
        return !(p.getUnlinkedDryKm2() > 0) || p.getDryKm2() - p.getUnlinkedDryKm2() > 1 / LandManager.SQ_FT_PER_KM2;
    }

    /** An offer's dry square kilometres a thousand dollars, less what of its dry ground is on a landmass the city has not linked (ET5); LandParcel.getDryKm2PerUsd() where none is. */
    private static double linkedDryKm2PerUsd(LandParcel p) {
        if (!(p.getUnlinkedDryKm2() > 0)) return p.getDryKm2PerUsd();
        double dry = Math.max(0, p.getDryKm2() - p.getUnlinkedDryKm2());
        return p.getPriceUsd() > 0 ? dry / p.getPriceUsd() : (dry > 0 ? Double.POSITIVE_INFINITY : 0);
    }

    /** A piece of ground's square kilometres as the office charges them (0.7.106, out of price()): its dry ground, FRESH_PRICE_SHARE of its fresh water and SEA_PRICE_SHARE of its sea - what the ground's price a square foot is paid on; Insane's land bond prices a founding's centre by it (Founding.landBondUsd()). */
    public static double groundKm2(double[] km2) {
        return km2[CityLand.DRY] + FRESH_PRICE_SHARE * km2[CityLand.FRESH] + SEA_PRICE_SHARE * km2[CityLand.SEA];
    }

    /* ===================================================================
       THE LISTING
       =================================================================== */

    /** The offers standing, side by side and place by place. */
    public List<LandParcel> getListing() {
        List<LandParcel> out = new ArrayList<>(OFFERS);
        for (LandParcel p : offers) if (p != null) out.add(p);
        return out;
    }

    /** One side's offers, place by place: 0 north, 1 east, 2 south, 3 west; a place waiting empty is left out. */
    public List<LandParcel> offersOn(int side) {
        List<LandParcel> out = new ArrayList<>(OFFERS_A_SIDE);
        for (int place = 0; place < OFFERS_A_SIDE; place++) {
            LandParcel p = offers[side * OFFERS_A_SIDE + place];
            if (p != null) out.add(p);
        }
        return out;
    }

    /** The offer standing in one place, or null while it waits empty: no room on that side yet. */
    public LandParcel offerIn(int side, int place) {
        return offers[side * OFFERS_A_SIDE + place];
    }

    /**
     * How many places wait empty though their side has room for them now: a
     * listing GridOffers would stand against the offers standing (list()
     * stands nothing). After every update() it is none - an empty place lists
     * once there is room (spec-grid 2.2) - which the playtest and LandCheck
     * hold.
     */
    public int emptyWithRoom() {
        if (land == null || places == null) return 0;
        int n = 0;
        for (int i = 0; i < OFFERS; i++) {
            if (offers[i] == null && places.list(i / OFFERS_A_SIDE, i % OFFERS_A_SIDE) != null) n++;
        }
        return n;
    }

    /** How many of a side's places wait empty. */
    public int emptyOn(int side) {
        int n = 0;
        for (int place = 0; place < OFFERS_A_SIDE; place++) if (offers[side * OFFERS_A_SIDE + place] == null) n++;
        return n;
    }

    /** The offer standing under an id, or the draft (BL1: a negative id); null when neither. */
    public LandParcel find(int id) {
        for (LandParcel p : offers) if (p != null && p.getId() == id) return p;
        for (LandParcel d : drafts) if (d.getId() == id) return d;
        return null;
    }

    /**
     * How close two ranks (rates of ground a dollar, or prices that carry a sum) must be to be one rank: a part in a trillion. WHY (EP1): the offers'
     * rates tie exactly at today's prices - three parcels of one price for one area - and the tie goes to the nearer; priced at the founding's
     * level the same rates are an ulp apart, and the farther parcel won the tie. A comparison of money by == is a comparison of a float's last bit.
     */
    public static final double RANK_TIE = 1e-12;

    /** ...a rate that beats another by more than a tie (rates are never under nothing). */
    public static boolean beats(double rate, double than) { return rate > than * (1 + RANK_TIE); }

    /** ...two rates that are one rank. */
    public static boolean tied(double a, double b) { return !beats(a, b) && !beats(b, a); }

    /**
     * Whether a is nearer the city than b (0.7.67): the nearer its nearest
     * plot to the founding site, L-infinity, then the lower id - a tie's
     * breaker for the best-offer rules. (Until 0.7.67, the smaller inner
     * radius of a lane's band.)
     */
    public boolean nearer(LandParcel a, LandParcel b) {
        long da = reach(a), db = reach(b);
        return da < db || (da == db && a.getId() < b.getId());
    }

    /** How far an offer's nearest plot lies from the founding site, L-infinity, in plots: 0 when it holds the site's plot; 0 on a bare office. */
    long reach(LandParcel p) {
        if (land == null) return 0;
        long sx = land.siteX(), sy = land.siteY();
        long dx = sx < p.getX0() ? p.getX0() - sx : sx >= p.getX1() ? sx - (p.getX1() - 1) : 0;
        long dy = sy < p.getY0() ? p.getY0() - sy : sy >= p.getY1() ? sy - (p.getY1() - 1) : 0;
        return Math.max(dx, dy);
    }

    /**
     * Whether an offer is bare ground (0.7.58): it holds none of a resource the
     * office prices - ore under it is in its price, and a buyer short of ground
     * has not asked for it (Game.bestOffer(), A SHORTFALL IS MET WITH GROUND).
     * Forest is left out since it is priced (0.7.138, batch I9; spec-materials
     * 2.4): it is the terrain over a third of the land, not a deposit, and
     * counting it would turn nearly every offer into one for the shortfall's
     * rule and the auto-builder.
     */
    public static boolean bareGround(LandParcel p) {
        for (Resource r : Resource.values()) {
            if (r == Resource.FOREST) continue;
            if (r.good() != null && r.inGroundShare() > 0 && p.getAmount(r) > 0) return false;
        }
        return true;
    }

    /** The cheapest offer standing, for a caller that just wants some land; the nearer on a tie. */
    public LandParcel cheapest() {
        LandParcel best = null;
        for (LandParcel p : offers) {
            if (p == null) continue;
            if (best == null || p.getPriceUsd() < best.getPriceUsd()
                    || (p.getPriceUsd() == best.getPriceUsd() && nearer(p, best))) best = p;
        }
        return best;
    }

    /** The cheapest offer with any sea in it, the nearer on a tie - what a desalination plant needs (0.7.59, batch J2); null when none has any. */
    public LandParcel cheapestWithSea() {
        LandParcel best = null;
        for (LandParcel p : offers) {
            if (p == null || !(p.getKm2(CityLand.SEA) > 0)) continue;
            if (best == null || p.getPriceUsd() < best.getPriceUsd()
                    || (p.getPriceUsd() == best.getPriceUsd() && nearer(p, best))) best = p;
        }
        return best;
    }

    /**
     * The most fresh water a dollar (0.7.59, batch J2): the offer with the
     * most square kilometres of lake or river a US dollar, the nearer on a
     * tie; null when no offer holds any. What a city past its fresh water
     * limit buys to lift it (UtilitiesHandler, THE FRESH WATER LIMIT).
     */
    public LandParcel bestFresh() {
        LandParcel best = null;
        double bestRate = 0;
        for (LandParcel p : offers) {
            if (p == null || !(p.getKm2(CityLand.FRESH) > 0)) continue;
            double rate = p.getPriceUsd() > 0 ? p.getKm2(CityLand.FRESH) / p.getPriceUsd() : Double.POSITIVE_INFINITY;
            if (best == null || beats(rate, bestRate) || (tied(rate, bestRate) && nearer(p, best))) {
                best = p;
                bestRate = rate;
            }
        }
        return best;
    }

    /**
     * THE BEST VALUE (spec-land star 14): the most dry square kilometres a
     * dollar, the nearer on a tie, never an offer that is mostly sea. Ore is
     * in the price, so ground with ore under it is the best value only when
     * it is cheap enough to carry the ore. When every offer is mostly sea,
     * the most dry ground a dollar among them all, so a city on a spit still
     * has a best. Null only with nothing listed. (Until 0.7.57: the cheapest
     * a square foot of the parcels with no ore.)
     *
     * BY BUILDABLE GROUND SINCE ET3 (spec-earth2-terrain 5.2): the dry
     * square kilometres are counted as the buildable ones a dollar - flat and
     * foothill over the price with the foothill's preparation (buildableKm2PerUsd())
     * - so a cheap offer that is mostly mountain loses to a dearer one on
     * the valley floor. All flat, the same number; with no buildable ground
     * in any offer, the dry rule as before.
     */
    public LandParcel bestValue() {
        LandParcel best = bestDry(true);
        return best != null ? best : bestDry(false);
    }

    private LandParcel bestDry(boolean notMostlySea) {
        // ...by the buildable ground a dollar, preparation counted (ET3, spec 5.2), while any offer in the running has
        // some; otherwise by dry ground, as before. All flat, the two are one number.
        List<LandParcel> running = new ArrayList<>(OFFERS);
        for (LandParcel p : offers) if (p != null && !(notMostlySea && p.isMostlySea())) running.add(p);
        boolean byBuildable = anyBuildable(running);
        LandParcel best = null;
        double bestRate = 0;
        for (LandParcel p : running) {
            double rate = rankPerUsd(p, byBuildable);
            if (best == null || beats(rate, bestRate) || (tied(rate, bestRate) && nearer(p, best))) {
                best = p;
                bestRate = rate;
            }
        }
        return best;
    }

    /**
     * The richest offer in a resource (spec-land star 14): the most of its
     * sites a dollar, then the most of it, then the nearer; null when no
     * offer holds any. (Until 0.7.57 the office's richest deposit was the
     * parcel with the most iron tonnes.)
     * Never an offer with dry ground on a landmass the city has not linked (ET5), as cheapestWith(): the test player buys
     * its oil with this, and no works stands on a field across the water.
     */
    public LandParcel richest(Resource r) {
        LandParcel best = null;
        double bestRate = 0;
        for (LandParcel p : offers) {
            if (p == null || p.getSites(r) <= 0 || !(p.getAmount(r) > 0)) continue;
            if (p.getUnlinkedDryKm2() > 0) continue;
            double rate = p.getPriceUsd() > 0 ? p.getSites(r) / p.getPriceUsd() : Double.POSITIVE_INFINITY;
            if (best == null || rate > bestRate
                    || (rate == bestRate && (p.getAmount(r) > best.getAmount(r)
                        || (p.getAmount(r) == best.getAmount(r) && nearer(p, best))))) {
                best = p;
                bestRate = rate;
            }
        }
        return best;
    }

    /**
     * The cheapest offer holding any of a resource, the nearer on a tie;
     * null when none does (0.7.64, batch L). An offer holds every field
     * centred on its ground whole (CityLand), so this is the least a whole
     * field of it costs today, ground and all - what the playtest's player
     * buys its iron with (LongPlaytest.ironWhenNeeded()).
     */
    public LandParcel cheapestWith(Resource r) {
        LandParcel best = null;
        for (LandParcel p : offers) {
            if (p == null || p.getSites(r) <= 0 || !(p.getAmount(r) > 0)) continue;
            // ...never one with dry ground on a landmass the city has not linked (ET5): no works stands on a field across the water.
            if (p.getUnlinkedDryKm2() > 0) continue;
            if (best == null || p.getPriceUsd() < best.getPriceUsd()
                    || (p.getPriceUsd() == best.getPriceUsd() && nearer(p, best))) best = p;
        }
        return best;
    }

    /**
     * THE GOING RATE ON THIS LISTING (0.7.26): the median of the offers'
     * dollar prices a square foot of dry ground - what the land office
     * judges each offer against ("44% under the going rate"). Moved here
     * verbatim from the screen (LandScreen, until 0.7.26), which worked it
     * out itself against the rule that every figure a screen shows is the
     * model's, through a public getter. In thousands of US dollars; 0 with
     * nothing listed; with an even count, the upper of the two middle prices.
     *
     * COMPARED AGAINST THE LISTING, not against the office's quoted rate.
     * The obvious baseline was LandManager.getAcquisitionCostPerSqFt() -
     * what the market says ground costs outside the city. It does not work:
     * on a played save that figure read $0.70 a square foot while every plot
     * actually on the shelf was priced between $7 and $28, so every card
     * came out "3260% over the office", which is not a verdict, it is
     * noise. An offer's price is frozen at the moment it is listed and the
     * market rate has moved since; either way, comparing today's offers to a
     * number they were not priced from tells the player nothing.
     *
     * The going rate ON THIS LISTING does work, because the offers were all
     * priced the same way and the question a player actually has is "which
     * of these". The median rather than the mean, so one enormous
     * ore-bearing offer cannot drag the line it is being judged against.
     */
    public double goingUsdPerSqFt() {
        List<LandParcel> listed = getListing();
        double[] rates = new double[listed.size()];
        int at = 0;
        for (LandParcel p : listed) rates[at++] = p.getUsdPerSqFt();
        java.util.Arrays.sort(rates);
        return rates.length == 0 ? 0 : rates[rates.length / 2];
    }

    /**
     * Takes an offer off the shelf. The caller has bought it.
     *
     * Does NOT list the place's next - update() does that, first of all the
     * empty places, so the replacement is priced and drawn against the city
     * as it stands after the purchase rather than before it.
     */
    public LandParcel take(int id) {
        if (id < 0) return takeDraft(id);
        for (int i = 0; i < OFFERS; i++) {
            if (offers[i] != null && offers[i].getId() == id) {
                LandParcel p = offers[i];
                offers[i] = null;
                if (places != null) places.stand(i / OFFERS_A_SIDE, i % OFFERS_A_SIDE, null);
                takenFrom = i;
                return p;
            }
        }
        return null;
    }

    /* ===================================================================
       THE PLAYER'S GROUND, DRAFTED INTO THE OFFICE (BL1, 2026-10-26)

       Jerus: "revamp how buy land works ... perhaps more freedom on the
       exact selection?" The office lists twenty-four rectangles of its own
       choosing, and a player who wants a coast's run or the ground between
       two offers had nothing to buy. A DRAFT is the office measuring the
       ground the player picked - a rectangle of whole blocks of the city's
       level - as it would an offer of it, at the price struck last (the
       rule is linear in the ground and its fields, so a rectangle priced
       whole or by halves costs the same to the price's own rounding, US$5k
       an offer), under a negative id from a counter of its own, so no
       listing's number moves. Bought through the same door as an offer
       (Game.buyLandParcel(): LandManager.buyParcel() finds, takes and
       extends), it is a holding like any.

       What a draft is NOT: in the listing, the office's rows, the going
       rate, the reach, the AutoBuilder's pick or any path that walks the
       twenty-four; saved (DataSave carries the offers and no draft: a load,
       a new city or a restatement drops them, attach()); or made by the
       month - only the map's picks make one (LandMap.Picks), so a city
       nobody is picking in sees none of this.

       An offer keeps the price it was listed at, and its ground never
       shrinks (offers never meet). A draft bought on part of an offer's
       free ground would leave that offer selling less at the old price, so
       take() puts every such offer off the shelf, unbought, and the update
       after the purchase lists its place again against the city as it
       stands.
       =================================================================== */

    /** The drafts standing now, in the order the player's ground was cut; each a LandParcel under a negative id. */
    private final List<LandParcel> drafts = new ArrayList<>();

    /** Draft geometry belongs to this office's owner thread; workers fill only their own copied office (WN5c). */
    private final Map<DraftRect, DraftGround> draftGround = new HashMap<>();
    private boolean asynchronousDrafts;
    private boolean holdingDrafts;
    private DraftRequest latestDraft;

    /** Holds standing drafts steady across one multi-parcel purchase so remaining drafts are not repriced or dropped mid-batch (REV-LND1-B #1). */
    void holdDrafts(boolean hold) { holdingDrafts = hold; }

    /** Ends a multi-parcel purchase hold and updates any remaining unbought drafts against the city as it stands. */
    void finishHeldDrafts() {
        holdingDrafts = false;
        if (!drafts.isEmpty() && land != null) {
            restateOffers();
            remeasureDrafts();
        }
    }

    /** The id the next draft takes: -1, then -2, and so on - a counter of its own, never nextId, so no offer's number moves for a draft. */
    private int nextDraftId = -1;

    /**
     * The player's ground drafted into the office: each {x0, y0, x1, y1} a rectangle of plots on the city's blocks
     * (whole blocks of getLevel(), half-open), measured as an offer of it is (measure(): the ground the city does not
     * own, its relief, its fields, its forest, priced at the price struck last), and the drafts standing now replaced
     * by these. A draft whose rectangle stands as it did keeps its id (the card is keyed by ids); a new one takes the
     * next of -1, -2, ... A rectangle the city wholly owns, outside the world, reaching off the planet (onThePlanet(),
     * PLN2) or empty is left out, and so is a second
     * of the same. Returns the drafts, in the order given.
     */
    public List<LandParcel> draft(List<long[]> rects) {
        if (latestDraft != null) latestDraft.cancel();
        latestDraft = null;
        List<LandParcel> now = new ArrayList<>();
        if (land != null && rects != null) {
            for (long[] r : rects) {
                if (r == null || r.length < 4) continue;
                long x0 = Math.max(0, Math.min(r[0], r[2])), y0 = Math.max(0, Math.min(r[1], r[3]));
                long x1 = Math.min(World.SIDE, Math.max(r[0], r[2])), y1 = Math.min(World.SIDE, Math.max(r[1], r[3]));
                if (x0 >= x1 || y0 >= y1 || !onThePlanet(x0, y0, x1, y1) || land.grid().unowned(x0, y0, x1, y1) == 0) continue;
                boolean twice = false;
                for (LandParcel d : now) twice |= sameRect(d, x0, y0, x1, y1);
                if (twice) continue;
                int id = 0;
                for (LandParcel d : drafts) if (sameRect(d, x0, y0, x1, y1)) id = d.getId();
                if (id == 0) id = nextDraftId--;
                now.add(measureDraft(x0, y0, x1, y1, id));
            }
        }
        drafts.clear();
        drafts.addAll(now);
        draftGround.keySet().removeIf(r -> now.stream().noneMatch(d -> sameRect(d, r.x0(), r.y0(), r.x1(), r.y1())));
        return getDrafts();
    }

    /** The drafts standing, in the order drafted (none of them the office lists: getListing() never holds one). */
    public List<LandParcel> getDrafts() { return new ArrayList<>(drafts); }

    /**
     * What a rectangle of plots would be drafted as, nothing kept and no id (0): the hover's figure for the block
     * under the pointer. Null on a bare office, a rectangle outside the world or one reaching off the planet (PLN2).
     */
    public LandParcel quote(long x0, long y0, long x1, long y1) {
        if (land == null) return null;
        long ax0 = Math.max(0, Math.min(x0, x1)), ay0 = Math.max(0, Math.min(y0, y1));
        long ax1 = Math.min(World.SIDE, Math.max(x0, x1)), ay1 = Math.min(World.SIDE, Math.max(y0, y1));
        if (ax0 >= ax1 || ay0 >= ay1 || !onThePlanet(ax0, ay0, ax1, ay1)) return null;
        return measureDraft(ax0, ay0, ax1, ay1, 0);
    }

    /*
     * (PLN2) WHERE A CITY'S GROUND CAN REACH. A city's world is the square of plots its projection draws round its site,
     * World.SIDE a side (22,610 km): a rectangle is clipped to the square, and the planet beyond it - 9% of it, 45.6
     * million km2 round the antipode - is no ground this city can buy. The square's four corners lie past the antipode's circle, off the
     * planet, where the terrain is drawn as sea that is no ground and no nation's: a rectangle reaching any of it is left
     * out (a draft), not quoted, and not listed (an office's place then waits empty). WHY: PLN1 bought nested squares past a
     * country and found no rule for the edges: a rectangle at the corners was priced as sea that is not there, the host's.
     */
    private boolean onThePlanet(long x0, long y0, long x1, long y1) {
        return !land.key().earth() || EarthProj.wholeOnPlanet(x0, y0, x1, y1);
    }

    private static boolean sameRect(LandParcel p, long x0, long y0, long x1, long y1) {
        return p.getX0() == x0 && p.getY0() == y0 && p.getX1() == x1 && p.getY1() == y1;
    }

    /** A rectangle measured as an offer of it, under `id`: its side and place as GridOffers sees a point at its centre from the site (sidePlace()), so a holding bought from it records a side and place like any. */
    private LandParcel measureDraft(long x0, long y0, long x1, long y1, int id) {
        double dx = (x0 + x1) / 2.0 - (land.siteX() + 0.5), dy = (y0 + y1) / 2.0 - (land.siteY() + 0.5);
        int at = GridOffers.sidePlace(dx, dy);
        GridOffers.Rect r = new GridOffers.Rect(at / OFFERS_A_SIDE, at % OFFERS_A_SIDE, land.level(), x0, y0, x1, y1);
        // A quote has no shelf; only drafts retain their measured unowned ground. Ownership only grows, so equal
        // unowned counts prove no plot of this rectangle changed. Fields on unowned ground cannot be extracted.
        if (id == 0) return measure(r, id, month);
        DraftRect key = draftRect(r);
        DraftGround measured = draftGround.get(key);
        long plots = land.grid().unowned(x0, y0, x1, y1);
        if (measured == null || measured.plots() != plots) {
            measured = readGround(r);
            draftGround.put(key, measured);
        } else if (!measured.rect().equals(r)) {
            measured = new DraftGround(r, measured.ground(), measured.sites(), measured.amounts(), measured.parts(), measured.plots(), measured.linkage());
            draftGround.put(key, measured);
        }
        LandParcel priced = priceGround(measured, id, month);
        if (!linkedAsMeasured(measured)) {
            Linkage link = new Linkage(landmasses == null ? -1 : landmasses.version(), priced.getUnlinkedDryKm2(),
                    priced.getUnlinkedBuildableKm2(), priced.getUnlinkedLargest());
            draftGround.put(key, new DraftGround(r, measured.ground(), measured.sites(), measured.amounts(), measured.parts(), measured.plots(), link));
        }
        return priced;
    }

    private boolean linkedAsMeasured(DraftGround measured) {
        return measured.linkage() != null && measured.linkage().version() == (landmasses == null ? -1 : landmasses.version());
    }

    /** Every draft priced again NOW, its geometry retained while its unowned plots are unchanged; bought ground is dropped. */
    private void remeasureDrafts() {
        if (holdingDrafts || drafts.isEmpty() || land == null) return;
        for (int i = drafts.size() - 1; i >= 0; i--) {
            LandParcel d = drafts.get(i);
            long plots = land.grid().unowned(d.getX0(), d.getY0(), d.getX1(), d.getY1());
            DraftGround measured = draftGround.get(draftRect(d.rect()));
            if (plots == 0 || (asynchronousDrafts && (measured == null || measured.plots() != plots || !linkedAsMeasured(measured)))) {
                // A purchase changed this draft: Picks notices its missing id and asks a worker for the new ground.
                drafts.remove(i);
                draftGround.remove(draftRect(d.rect()));
            }
            else drafts.set(i, measureDraft(d.getX0(), d.getY0(), d.getX1(), d.getY1(), d.getId()));
        }
    }

    /**
     * Starts a picked-ground measurement on the owner (FX) thread. It reserves ids and removes the previous drafts
     * while the card says the price is coming; run() touches only a quoter's copied office. No month waits on a worker.
     */
    public DraftRequest requestDrafts(List<long[]> rects) {
        if (latestDraft != null) latestDraft.cancel();
        Quoter copy = quoter();
        if (copy == null) throw new IllegalStateException("The picked ground could not be copied");
        copy.frozen.drafts.addAll(drafts);
        copy.frozen.landmasses = landmasses == null ? null : landmasses.forOffers();
        copy.frozen.nextDraftId = nextDraftId;
        nextDraftId -= rects.size(); // reserve enough ids even when invalid/duplicate rectangles leave gaps
        asynchronousDrafts = true;
        List<long[]> own = rects.stream().map(long[]::clone).toList();
        DraftRequest request = new DraftRequest(copy, land, sellers, landmasses, own);
        latestDraft = request;
        drafts.clear();
        draftGround.clear();
        return request;
    }

    /** A one-use worker job. Publication through the screen's dispatcher happens before acceptDrafts reads its result. */
    public static final class DraftRequest implements Runnable {
        private final Quoter copy;
        private final CityLand land;
        private final LandGrid grid;
        private final long owned;
        private final LandSellers sellers;
        private final Landmasses landmasses;
        private final int linkedVersion;
        private final List<long[]> rects;
        private volatile boolean cancelled;
        private boolean finished;

        private DraftRequest(Quoter copy, CityLand land, LandSellers sellers, Landmasses landmasses, List<long[]> rects) {
            this.copy = copy;
            this.land = land;
            this.grid = land.grid();
            this.owned = grid.ownedPlots();
            this.sellers = sellers;
            this.landmasses = landmasses;
            this.linkedVersion = landmasses == null ? -1 : landmasses.version();
            this.rects = rects;
        }

        /** Obsolete jobs still queued cost no seller walk; a running job can finish only on its private copy. */
        public void cancel() { cancelled = true; }

        @Override public void run() {
            if (cancelled) return;
            copy.frozen.draft(rects);
            finished = true;
        }
    }

    /** Owner (FX) thread only: rejects changed ground, then prices the returned geometry in the CURRENT month. */
    public boolean acceptDrafts(DraftRequest request) {
        if (latestDraft != request || request.cancelled || !request.finished || land != request.land || sellers != request.sellers
                || land.grid() != request.grid || land.grid().ownedPlots() != request.owned || landmasses != request.landmasses
                || (landmasses != null && landmasses.version() != request.linkedVersion)) return false;
        latestDraft = null;
        draftGround.clear();
        draftGround.putAll(request.copy.frozen.draftGround);
        drafts.clear();
        for (LandParcel d : request.copy.frozen.drafts) {
            drafts.add(measureDraft(d.getX0(), d.getY0(), d.getX1(), d.getY1(), d.getId()));
        }
        return true;
    }

    /**
     * A draft bought: it leaves its shelf, and every standing offer whose free ground its rectangle meets leaves the
     * office's, unbought - its place emptied as take() empties one - because an offer keeps its listed price and must
     * not go on selling less ground at it. Called before the city's ground is extended, so "free" is the ground as the
     * purchase finds it; the update after it lists the emptied places again.
     */
    private LandParcel takeDraft(int id) {
        LandParcel taken = null;
        for (int i = 0; i < drafts.size() && taken == null; i++) if (drafts.get(i).getId() == id) taken = drafts.remove(i);
        if (taken == null || land == null) return taken;
        for (int i = 0; i < OFFERS; i++) {
            LandParcel o = offers[i];
            if (o == null) continue;
            long x0 = Math.max(o.getX0(), taken.getX0()), y0 = Math.max(o.getY0(), taken.getY0());
            long x1 = Math.min(o.getX1(), taken.getX1()), y1 = Math.min(o.getY1(), taken.getY1());
            if (x0 >= x1 || y0 >= y1 || land.grid().unowned(x0, y0, x1, y1) == 0) continue;
            offers[i] = null;
            if (places != null) places.stand(i / OFFERS_A_SIDE, i % OFFERS_A_SIDE, null);
            // ...and the first of them listed first when the shelf is filled again, as the place just bought is (listMissing()):
            // a draft of exactly an offer's rectangle leaves the shelf as buying that offer does.
            if (takenFrom < 0 || i < takenFrom) takenFrom = i;
        }
        return taken;
    }

    /* ===================================================================
       A QUOTE AWAY FROM THE SCREEN'S THREAD (WN5b, 2026-11-02)

       The hover over a block the player may pick quotes it (quote()), and with sellers a quote splits the block's ground by nation
       (LandSellers.split()): across the Detroit River one cold quote takes 17 ms at 128 plots a side, 152 ms at 512 and 419 ms at 1,024; off
       Gibraltar's coast 76 ms at 256, 449 ms at 1,024 and 5.3 s at 4,096. The month runs ON the screen's thread, so a worker cannot read the live
       land; the screen's thread copies it instead (CityLand.copy(), a millisecond), as the map's draft does (Game.MapDraft), and any thread
       quotes on the copy.
       =================================================================== */

    /** The most making a quoter may take on the screen's thread, in milliseconds: a frame at 60 Hz. */
    static final double QUOTER_MS = 16;

    /**
     * A copy of this office for quoting on another thread, or null on a bare office (no land) and where the land cannot be copied. The screen's
     * thread only: it reads the live office. The copy holds the land field for field and the fields quote() reads - the sellers (shared, and
     * safe to read from any thread), the month, the ground's dollar price and the world's price level - and not the landmasses (ET5's split of
     * ground the city has not linked, which a quote's reader never asks for: the hover reads the block's area, kinds and price).
     */
    public Quoter quoter() {
        if (land == null) return null;
        CityLand copy = land.copy();
        if (copy == null) return null;
        LandMarket frozen = new LandMarket();
        frozen.land = copy;
        frozen.sellers = sellers;
        frozen.month = month;
        frozen.groundUsdPerSqFt = groundUsdPerSqFt;
        frozen.usPriceLevel = usPriceLevel;
        return new Quoter(frozen, land);
    }

    /**
     * A copy of this office on a copy of its land, to buy offers on one after another with nothing of the city's moved (PW3, REV-PW3 #1, #2): the
     * offers standing (as DataSave carries them, getOffersState() and its two companions), the next id, the prices struck, the month, the sellers and the
     * landmasses as they are. LandManager.rehearse() buys on it as buyParcel() buys, and what it lists is what the same purchases list on the city's own
     * office: listing draws on no random stream (GridOffers.list() reads the grid and the standing rectangles, measure() the world's ground and the
     * prices struck), so the same purchases in the same order list the same offers under the same ids at the same prices. Null on a bare office and where
     * the land cannot be copied.
     */
    LandMarket rehearsal() {
        if (land == null) return null;
        CityLand copy = land.copy();
        if (copy == null) return null;
        LandMarket r = new LandMarket();
        r.land = copy;
        r.sellers = sellers;
        r.landmasses = landmasses == null ? null : landmasses.forRehearsal(land, copy, offers);
        r.month = month;
        r.basePricePerSqFt = basePricePerSqFt;
        r.restorePriceState(getPriceState());
        r.restoreOffers(getOffersState(), getOffersReliefState(), getOffersSellersState(), nextId);
        return r;
    }

    /**
     * The office as it stood when quoter() was called, for quoting blocks on any thread: its answer is the office's quote() of that moment, to the
     * bit (the same code, on a copy of the land). It never changes after it is made - a purchase made since is not seen by it, so a screen that
     * keeps one asks for another when the city's ground moves.
     */
    public static final class Quoter {
        private final LandMarket frozen;
        private final CityLand original;
        private final LandGrid grid;
        private final long owned;
        private final int level;

        private Quoter(LandMarket frozen, CityLand original) {
            this.frozen = frozen;
            this.original = original;
            grid = original.grid();
            owned = grid.ownedPlots();
            level = original.level();
        }

        /** Immutable measured ground for an FX-thread price, using only this quoter's private office. */
        public synchronized MeasuredQuote measure(long[] rect) {
            long x0 = Math.max(0, Math.min(rect[0], rect[2])), y0 = Math.max(0, Math.min(rect[1], rect[3]));
            long x1 = Math.min(World.SIDE, Math.max(rect[0], rect[2])), y1 = Math.min(World.SIDE, Math.max(rect[1], rect[3]));
            if (x0 >= x1 || y0 >= y1) return null;
            // (PLN2 review) The quote's own rule (onThePlanet()): ground reaching off the planet is no ground, so the hover prices none.
            if (!frozen.onThePlanet(x0, y0, x1, y1)) return null;
            double dx = (x0 + x1) / 2.0 - (frozen.land.siteX() + 0.5), dy = (y0 + y1) / 2.0 - (frozen.land.siteY() + 0.5);
            int at = GridOffers.sidePlace(dx, dy);
            GridOffers.Rect r = new GridOffers.Rect(at / OFFERS_A_SIDE, at % OFFERS_A_SIDE, level, x0, y0, x1, y1);
            return new MeasuredQuote(this, frozen.readGround(r));
        }

        /** LandMarket.quote() of the office as it stood: any thread, one call at a time (the copy's land is not made for two readers at once). */
        public synchronized LandParcel quote(long x0, long y0, long x1, long y1) {
            return frozen.quote(x0, y0, x1, y1);
        }

        /** The month the office priced in when it was copied. */
        public int month() { return frozen.month; }
    }

    /** A worker's immutable geometry and its source, published through the screen's owner dispatcher. */
    public static final class MeasuredQuote {
        private final Quoter source;
        private final DraftGround ground;

        private MeasuredQuote(Quoter source, DraftGround ground) {
            this.source = source;
            this.ground = ground;
        }
    }

    /** FX thread only. A month may pass during measurement, so price unchanged ground in this office's current month. */
    public LandParcel priceQuote(MeasuredQuote quote) {
        if (quote == null) return null;
        Quoter source = quote.source;
        if (land != source.original || land.grid() != source.grid || land.grid().ownedPlots() != source.owned
                || land.level() != source.level || sellers != source.frozen.sellers) return null;
        return priceGround(quote.ground, 0, month, false);
    }

    /* ===================================================================
       SAVE AND RESTORE

       The offers are written out in full, every field (DataSave's
       landOffers), rather than listed again from the world: listing again
       would tie every save to the exact sampling and pricing rules forever -
       change one and every player's offers silently move, the one they were
       saving up for included. An older save's listing (landListing, the nine
       parcels; landOffers of a format-31 save, forty bands of lanes) is not
       read at all: the conversion lists twenty-four offers in its place,
       once (LandConversion).
       =================================================================== */

    /** The offers standing, one record each (LandParcel.offerRow()), side by side and place by place. */
    public double[][] getOffersState() {
        List<LandParcel> listed = getListing();
        double[][] rows = new double[listed.size()][];
        for (int i = 0; i < rows.length; i++) rows[i] = listed.get(i).offerRow();
        return rows;
    }

    /** The offers' ground by relief (ET1), a record each in getOffersState()'s order (LandParcel.reliefRow()): DataSave's landOffersRelief. */
    public double[][] getOffersReliefState() {
        List<LandParcel> listed = getListing();
        double[][] rows = new double[listed.size()][];
        for (int i = 0; i < rows.length; i++) rows[i] = listed.get(i).reliefRow();
        return rows;
    }

    /**
     * The offers' sellers (WN5), a record each in getOffersState()'s order (LandParcel.sellersRow()): DataSave's landOffersSellers. An empty row is an
     * offer with none named; null when no offer has any (a generated world's, a city with no world file), so such a save carries no key.
     */
    public double[][] getOffersSellersState() {
        List<LandParcel> listed = getListing();
        double[][] rows = new double[listed.size()][];
        boolean any = false;
        for (int i = 0; i < rows.length; i++) {
            rows[i] = listed.get(i).sellersRow();
            any |= rows[i].length > 0;
        }
        return any ? rows : null;
    }

    /** The id the next offer listed will take: DataSave's nextOfferId. Ids only grow. */
    public int getNextOfferId() { return nextId; }

    /**
     * Saved offers back on the shelf, each in its own place, and the next id;
     * a record of the wrong width, or a second one for a place, is dropped,
     * and update() lists that place's next.
     */
    public void restoreOffers(double[][] rows, int nextOfferId) {
        restoreOffers(rows, null, nextOfferId);
    }

    /** ...with their ground by relief (ET1; getOffersReliefState(), a row for each of `rows` by its place): a key a save has not, or a row of the wrong width, reads the offer all flat. */
    public void restoreOffers(double[][] rows, double[][] relief, int nextOfferId) {
        restoreOffers(rows, relief, null, nextOfferId);
    }

    /** ...and their sellers (WN5; getOffersSellersState(), a row for each of `rows` by its place): none for a key a save has not, a row missing or not a record of sellers - an older save's offers were listed with no factor, and are the host's whole. */
    public void restoreOffers(double[][] rows, double[][] relief, double[][] sellerRows, int nextOfferId) {
        List<LandParcel> list = new ArrayList<>();
        if (rows != null) for (int i = 0; i < rows.length; i++) {
            LandParcel p = LandParcel.fromOfferRow(rows[i], relief != null && i < relief.length ? relief[i] : null,
                    sellerRows != null && i < sellerRows.length ? sellerRows[i] : null);
            if (p != null) list.add(p);
        }
        putOffers(list);
        nextId = Math.max(nextId, nextOfferId);
    }

    /** These offers on the shelf in place of whatever stood there, each in its own place (a second for a place is dropped), their rectangles stood on the land's grid; the next id past the largest. What a harness's hand-made listing goes through. */
    public void putOffers(List<LandParcel> list) {
        java.util.Arrays.fill(offers, null);
        int top = 0;
        for (LandParcel p : list) {
            if (p == null || p.getSide() < 0 || p.getSide() >= CityLand.SIDES || p.getPlace() < 0
                    || p.getPlace() >= OFFERS_A_SIDE) continue;
            int at = p.getSide() * OFFERS_A_SIDE + p.getPlace();
            if (offers[at] == null) offers[at] = p;
            top = Math.max(top, p.getId());
        }
        nextId = top + 1;
        takenFrom = -1;
        if (land != null) {
            restand();
            restateOffers();
        }
    }

    /** True when the price state came back without a dollar ground price (an older save). */
    private boolean groundFromLocal;

    /**
     * AN OLDER SAVE'S QUOTE WAS LOCAL MONEY, and this reads it as US dollars
     * at the rate of the day the save is loaded (0.7.6), when the price state
     * came back without a dollar ground price - so the local quote the player
     * saw is exactly what it is on the day of loading. Called by the load path
     * once the foreign accounts are back, and by nothing else; a no-op on a
     * dollar quote. Until 0.7.57 an older listing's prices were read the same
     * way; an older listing is not read at all now.
     *
     * @return 1 when the quote was read as dollars, 0 when it was dollars already
     */
    public int settleLocalPrices(double rate) {
        if (!(rate > 0) || !Double.isFinite(rate)) rate = ForeignAccounts.OPENING_RATE;
        int converted = groundFromLocal ? 1 : 0;
        if (groundFromLocal) groundUsdPerSqFt = marketPricePerSqFt / rate;
        groundFromLocal = false;
        return converted;
    }

    /** The side of the city's blocks now, in plots: 2^getLevel() (four plots, 120 m, for a new city); 0 on a bare office. */
    public long getBlockPlots() { return land == null ? 0 : 1L << getLevel(); }

    /*
     * THE OFFICE'S PRICES ARE STATE, and the listing above did not carry them.
     * update() re-strikes them each month from the stock and the land the
     * city holds, and the load path deliberately does not run update() - so
     * until 2026-09-10 a reloaded city read the FOUNDING seeds for a month:
     * the ground price 0.11274 -> 0.00070 (the BASE_PRICE_PER_SQ_FT literal,
     * 160x too cheap) on the Land Office and in the build screen's "buying N
     * blocks costs roughly X", and minBlocks 15 -> 1. Worse, the margin the
     * screen reports is the city's own price LESS this one, and the city's
     * price IS restored - so the margin flipped sign on load, from selling
     * below cost to a comfortable profit. Carried now, beside the listing
     * rather than inside it, so the listing's own format need not move.
     *
     * The dollar ground price rides the end since 0.7.6 (slot 3); an older
     * save has three slots, and its local quote is read as dollars at the
     * loading rate by settleLocalPrices(), as its listing was until 0.7.57.
     *
     * The price's parts ride after it since 0.7.55 (slots 4 to 6: the
     * crowding, its premium and the world's price level). A save from before
     * has four slots: its price was the base times its size premium, so the
     * premium is read back as that and the world's level as 1, and its
     * crowding as 0, unknown, until the first month re-strikes all three.
     *
     * Slot 2 is the city's block level since 0.7.67 (getLevel(); the unit
     * offers were listed at, in blocks, from 0.7.57, and the smallest
     * parcel's blocks before): written for the record and not read back,
     * since the level is the city's land's own figure.
     */
    public double[] getPriceState() {
        return new double[] { marketPricePerSqFt, salePricePerSqFt, getLevel(), groundUsdPerSqFt,
                crowding, crowdingPremium, usPriceLevel };
    }

    public void restorePriceState(double[] state) {
        if (state == null || state.length < 3) return;
        if (state[0] > 0) marketPricePerSqFt = state[0];
        if (state[1] > 0) salePricePerSqFt = state[1];
        if (state.length > 3 && state[3] > 0) {
            groundUsdPerSqFt = state[3];
            groundFromLocal = false;
        } else {
            groundFromLocal = state[0] > 0;
        }
        if (state.length > 6 && state[5] > 0 && state[6] > 0) {
            crowding = Math.max(0, state[4]);
            crowdingPremium = state[5];
            usPriceLevel = state[6];
        } else {
            crowding = 0;
            crowdingPremium = Math.max(1, groundUsdPerSqFt / BASE_PRICE_PER_SQ_FT);
            usPriceLevel = 1;
        }
    }

    public void reset() {
        java.util.Arrays.fill(offers, null);
        drafts.clear();
        if (places != null) places = new GridOffers(land.grid(), land.siteX(), land.siteY());
        takenFrom = -1;
        groundFromLocal = false;
        nextId = 1;
        marketPricePerSqFt = basePricePerSqFt;
        groundUsdPerSqFt = BASE_PRICE_PER_SQ_FT;
        salePricePerSqFt = basePricePerSqFt * SCARCITY_FLOOR;
        crowding = 0;
        crowdingPremium = 1;
        usPriceLevel = 1;
    }

    /**
     * The office's LOCAL prices in the new unit - the inside price and the
     * anchor it is struck from - and nothing else.
     *
     * THE LISTING IS LEFT ALONE SINCE 0.7.6. It used to be cleared here:
     * LandParcel is immutable and its price was local money, so a reform could
     * not reprice it and threw the board away instead, the tract the player
     * was saving for with it. Offers are priced in US dollars now, which no
     * act of this city's parliament can change (Denomination: foreign prices
     * are the exception), so the board survives the reform as listed, and
     * what it costs in local money moves because the RATE was divided. The
     * dollar ground price and the ore's dollar price stay put for the same
     * reason.
     */
    public void redenominate(double scale) {
        basePricePerSqFt   *= scale;
        marketPricePerSqFt *= scale;
        salePricePerSqFt   *= scale;
    }


    /**
     * Re-seeds the money CONSTANTS at a given unit - since 0.7.42 the unit
     * over the expected price level they are struck at, every month
     * (Game.restrikeMoneyConstants()). See Denomination. The
     * local anchor only: the dollar base and the ore's price are the world's.
     */
    public void seedConstants(double unit) {
        basePricePerSqFt  = BASE_PRICE_PER_SQ_FT / unit;
    }

}
