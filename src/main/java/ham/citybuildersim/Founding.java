package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * How a city was founded: its name, its money's name, and the treasury and the vault the founders left it.
 *
 * WHY THIS EXISTS (0.7.10). Every city used to be founded the same way - the
 * Danzik dollar, D$2.5B in the treasury and US$1B in the vault - so none of it
 * was a fact about a city: it was five static finals in Currency and two
 * constants in Game, and a screen that wanted "the founders' dollars" read the
 * constant. Jerus asked for a screen at the start of the game "where you choose
 * the name of the city and the currency ... and perhaps the settings to choose
 * the starting cash and usd cash and offworld inflation rate ... (with option
 * to just start at default)". Once the choice exists the constant is only the
 * DEFAULT, and a screen reading it would describe a city it is not looking at.
 *
 * SO THE CHOICE IS A RECORD ON THE CITY. Set once, by the one founding path
 * (Game's constructor, newGame(), and newGame() after a load - all through
 * buildWorld()), saved with the city (DataSave: cityName, the five currency
 * fields, foundingCash, foundingReserveUsd), and never changed afterwards. The
 * world's inflation is chosen here too but not kept here: WorldEconomy already
 * saves the mean a city grew up in, and a second copy would be a second place
 * to disagree - so the record a loaded city carries reads it back from there.
 *
 * AN OLD SAVE HAS NONE OF IT and loads as legacy(): the city Danzik, the
 * Danzik dollar (Currency.DANZIK), D$2.5B and US$1B - how every city has been
 * founded since 0.6.10 (2026-09-21), when the endowment was split between the
 * treasury and the vault. Saves from before 0.6.10 were founded otherwise (the
 * whole endowment in cash, no vault); nothing reads that far back - the
 * founders' note shows only for Game.FOUNDERS_NOTE_MONTHS, and a city that
 * old is past them.
 *
 * WHAT IS NOT HERE: anything that is a figure about the city's life. The
 * record says what the city started with; the treasury and the vault say what
 * it has.
 *
 * AND THE WORLD IT STANDS ON (0.7.56, batch J1a): the seed of the World the
 * city is founded on - its coast, its lakes and river, the fields of ore and
 * oil under it - saved as worldSeed. Founding.defaults() and every preset take
 * DEFAULT_WORLD_SEED, so the harnesses and the playtest found on one world;
 * the founding screen rolls a new one when it opens (rollWorldSeed()). A save
 * from before 0.7.56 has none, and reads one made from what it does carry
 * (derivedWorldSeed()), the same every time it is loaded until a save keeps
 * it. The city's land stands on it since 0.7.57 (CityLand; the project's
 * spec-land.md).
 *
 * ...OR THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 2 and
 * 6): a founding's world is its key (World.Key, since 0.7.115) - generated
 * from its seed, or the real Earth round a spot, its latitude and longitude,
 * drawn from the data the key names (EarthData.EARTH_2 for the game's), the
 * seed deciding the detail below the data and the fields. The founding
 * screen offers Earth when the data is here (EarthSite.gameData()); saved as
 * DataSave's worldKind, earthLat, earthLon and earthData (SAVE_FORMAT 38). A
 * spot the founding card refuses - no ground a building may stand on within
 * 5 km (the sea, an island too small, or slopes too steep: ET2), or ice - is a
 * problem() like a bad name.
 *
 * AND THE PATH OF THE WORLD BEYOND THE CITY (WN1; spec-nations 7): Historical
 * or Random, and the seed that draws it, picked here once and saved as
 * worldPath and pathSeed (DataSave). The path's seed is not the ground's
 * worldSeed: the ground is the city's land, the path the nations' years.
 * Every constructor and factory founds on Nations.DEFAULT_PATH and
 * Nations.DEFAULT_SEED, so the harnesses and the playtest meet one world, and
 * a save without them reads the same. Nothing in the economy reads them yet
 * (the market is WN3).
 *
 * @author Jerus
 */
public final class Founding {

    /* =====================================================================
       THE PRESETS (0.7.10)

       Jerus's four: Lean, Standard (the default), Wealthy, and Custom, each
       shown with what it buys until 0.7.20, and since then with its treasury
       and its vault alone. Standard is the two constants on Game, which
       stay the named defaults the harnesses and the playtest read; Wealthy is
       the start every city had from 0.6.10 to 0.7.9.

       ...AND A FIFTH, INSANE (0.7.14), first, the hardest. Jerus: "on game
       start, add a new difficulty called Insane, which is just you start with
       0 cash, 0 vault, and a 20y bond 3% for the initial land cost the city
       starts with ... if easier the starting debt is abroad in usd". Nothing
       in the treasury, nothing in the vault, and the city owes the world for
       its ground: the plots it is founded on at the land market's opening
       dollar price a square foot (LandMarket.openingUsdPerSqFt()), on the
       model's own twenty-year dollar bond (a term loan until CD2) with its coupon fixed at
       Jerus's 3% (landBondUsd(), Game.foundTheLandBond()). A founding of D$0
       and US$0 reads back as Insane (Preset.of()).

       ON THE PLOTS IT OWNS (0.7.106, batch P5; Jerus's B, 2026-10-10). The
       bond was sized on LandManager.STARTING_SQ_FT, US$2.1M, the figure the
       centre is drawn to hold - though since 0.7.67 the city owns the dry
       plots drawn, 1.7% more, and since 0.7.106 the water its first
       water plant needs as well, since LM1 one patch of blocks (the lake
       and its banks, or what a river's best patch holds; CityLand.found(),
       A24). It is now the centre's plots as the land office charges ground
       (LandMarket.
       groundKm2(): dry ground whole, fresh water at FRESH_PRICE_SHARE, sea
       at SEA_PRICE_SHARE) at that opening price - what the same plots would
       have cost on the office's shelf before any premium. The fields under
       them are not in it, as they never were.
       ===================================================================== */

    /** Insane's coupon on the land it owes for, a year: 3%, Jerus's number. */
    public static final double INSANE_LAND_COUPON = .03;

    /** Insane's land bond's term, in years: twenty, Jerus's "20y" - one of the six bond maturities (LongTermBond.MATURITIES). */
    public static final int INSANE_LAND_YEARS = 20;

    /** What an Insane city owes for its founding ground, in thousands of US dollars: the plots its centre holds, as the land office charges ground (LandMarket.groundKm2()), at the land market's opening dollar price a square foot (0.7.106; STARTING_SQ_FT's square feet until then). */
    public static double landBondUsd(CityLand land) {
        double[] km2 = new double[CityLand.AREAS];
        for (int a = 0; a < CityLand.AREAS; a++) km2[a] = land.centreKm2(a);
        return LandMarket.openingUsdPerSqFt() * LandMarket.groundKm2(km2) * LandManager.SQ_FT_PER_KM2;
    }

    /** ...for a city founded on the world of this seed (LandManager.foundingLand()): what the founding screen quotes, and what Game.foundTheLandBond() books. */
    public static double landBondUsd(long worldSeed) {
        return landBondUsd(LandManager.foundingLand(worldSeed));
    }

    /** ...on the world a key names (0.7.115): Game.foundTheLandBond()'s, its founding's key. */
    public static double landBondUsd(World.Key worldKey) {
        return landBondUsd(LandManager.foundingLand(worldKey));
    }

    /** Lean's treasury, in thousands: D$25M - two-thirds of the founding village at a new city's invoices (three-quarters until the builders' sales tax went into them, 0.7.19), so the city borrows from its first months, for the rest of it and for every big work. Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double LEAN_CASH = 25_000 * PriceLevel.FACTOR;

    /** Lean's vault, in thousands of US dollars: US$10M - a few months to two years of a young city's imports. Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double LEAN_RESERVE_USD = 10_000 * PriceLevel.FACTOR;

    /** Wealthy's treasury, in thousands: D$2.5B - the start every city had from 0.6.10 to 0.7.9, which the playtest never drew below D$2.46B in thirty years. Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double WEALTHY_CASH = 2_500_000 * PriceLevel.FACTOR;

    /** Wealthy's vault, in thousands of US dollars: US$1B - the old start's, which the playtest's defence took sixty-odd years to spend half of (month 739, the median of eight seeds). Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double WEALTHY_RESERVE_USD = 1_000_000 * PriceLevel.FACTOR;

    /** The five choices of money, hardest first; CUSTOM carries no figures of its own. */
    public enum Preset {
        /** Nothing in the treasury or the vault, and the founding ground owed abroad (0.7.14): the one preset under MIN_CASH, on purpose. */
        INSANE("Insane", 0, 0),
        LEAN("Lean", LEAN_CASH, LEAN_RESERVE_USD),
        STANDARD("Standard", Game.FOUNDING_CASH, Game.FOUNDING_RESERVE_USD),
        WEALTHY("Wealthy", WEALTHY_CASH, WEALTHY_RESERVE_USD),
        CUSTOM("Custom", Double.NaN, Double.NaN);

        private final String label;
        private final double cash, reserveUsd;

        Preset(String label, double cash, double reserveUsd) {
            this.label = label;
            this.cash = cash;
            this.reserveUsd = reserveUsd;
        }

        public String label()       { return label; }
        /** The treasury, in thousands; NaN for CUSTOM. */
        public double cash()        { return cash; }
        /** The vault, in thousands of US dollars; NaN for CUSTOM. */
        public double reserveUsd()  { return reserveUsd; }

        /** The preset these two figures are, or CUSTOM. */
        public static Preset of(double cash, double reserveUsd) {
            for (Preset p : values()) {
                if (p != CUSTOM && p.cash == cash && p.reserveUsd == reserveUsd) return p;
            }
            return CUSTOM;
        }
    }

    /* =====================================================================
       THE BOUNDS ON A CUSTOM FOUNDING

       Testing room, not policy - the way WorldEconomy's MIN_MEAN_INFLATION and
       MAX_MEAN_INFLATION are: wide enough to found a city poorer than Lean and
       richer than Wealthy, narrow enough that every figure inside them founds
       a city that runs (NewGameCheck founds one at each end and plays it).

       NO EMPTY TREASURY ON A CUSTOM FOUNDING - AND ONE PRESET WITH ONE, ON
       PURPOSE. The floor is a hamlet's worth: ten houses and a shop at a new
       city's invoices, the least a custom founding takes. Insane (0.7.14) is
       the one preset under it: D$0, and since 0.7.15 it runs from day one on
       the central bank's advances. Jerus: "Play works from day one. The
       central bank covers what the treasury must pay, which starts with just
       the land bond's coupon; optional spending is refused." What it must
       pay - its promises, on day 0 the land bond's coupon and the pensions
       of the residents it is founded with - is paid, taking the treasury
       under nothing, and the next settle advances the shortfall
       (Game.settleTreasury()). Anything discretionary is refused: the
       central bank's ceiling is months of revenue, nothing for a city that
       has had none, so the treasury may spend only cash it has
       (Game.discretionaryRoom()). BORROWING IS HOW IT BUILDS. Every building
       is paid for out of cash or borrowed against, and a city with no cash
       borrows for it: the build screen's funding page, the Finances tab's
       borrowing, the land office's funding page. A day-0 city is quoted its
       first bond at the full spread on both of the measures the price reads
       - it has no revenue and no output to measure its debt against
       (DebtManager.spreadFor()) - which is what Insane costs. (0.7.14 held
       the play clock until the city borrowed, Jerus's "Borrow first" then;
       0.7.15 took the stop out, and the time skip's with it.)

       AN EMPTY VAULT IS ALLOWED. Every city before 0.6.10 was founded with
       one and played its whole life that way: the central bank has nothing
       to steady the currency with until the treasury buys dollars, and land -
       priced in US dollars - is bought by converting cash, as it is by
       default anyway.
       ===================================================================== */

    /** The least a city may be founded with in its treasury, in thousands: D$6M, ten houses and a shop at a new city's invoices - D$5.37M since the builders' sales tax went into them (0.7.19; it was D$5M, over D$4.56M). Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double MIN_CASH = 6_000 * PriceLevel.FACTOR;

    /** The most, in thousands: D$10B, four times the Wealthy start. Testing room, not policy. Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double MAX_CASH = 10_000_000 * PriceLevel.FACTOR;

    /** The least in the vault, in thousands of US dollars: none, as every city had before 0.6.10. */
    public static final double MIN_RESERVE_USD = 0;

    /** The most, in thousands of US dollars: US$4B, four times the Wealthy start. Testing room, not policy. Today's figure, priced at the founding's level (times PriceLevel.FACTOR, EP1). */
    public static final double MAX_RESERVE_USD = 4_000_000 * PriceLevel.FACTOR;

    /* ------------------------------------------------------------ the name */

    /** The city a founding is named when nobody names it - Jerus's first city, and every save's before 0.7.10. */
    public static final String DEFAULT_CITY_NAME = "Danzik";

    /** The longest city name: room for the window's title and the slot list's line, not a policy. */
    public static final int MAX_CITY_NAME_LENGTH = 24;

    /* ------------------------------------------------------------ the world */

    /** The world a founding stands on when nobody rolls another: 4127, the map mockup's default seed (city-map.html), so every harness and the playtest found on the same ground. */
    public static final long DEFAULT_WORLD_SEED = 4127;

    /** The largest seed the founding screen's dice rolls: 999,999,999, nine digits a player can read back and type. Any whole number is a world; this is only the dice's range. */
    public static final long ROLLED_SEED_MAX = 999_999_999;

    /** A seed for the founding screen's dice, 1 to ROLLED_SEED_MAX. Not deterministic, on purpose: nothing in the model calls it. */
    public static long rollWorldSeed() {
        return java.util.concurrent.ThreadLocalRandom.current().nextLong(1, ROLLED_SEED_MAX + 1);
    }

    /** A typed seed as a whole number - digits, a leading minus, commas ignored - or null when it is not one. */
    public static Long parseWorldSeed(String typed) {
        String t = typed == null ? "" : typed.replace(",", "").trim();
        if (!t.matches("-?[0-9]{1,19}")) return null;
        try {
            return Long.parseLong(t);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * The seed a save from before 0.7.56 is read with (spec-land 2.9): SplitMix64
     * of its city's name's hash, the bits of the treasury it was founded with,
     * the bits of the ground it owns and the month, XORed - what the save
     * carries, so the same save gives the same world on every load, and two
     * cities almost never share one.
     */
    public static long derivedWorldSeed(String cityName, double foundingCash, double landOwnedSqFt, int month) {
        long z = (cityName == null ? 0 : cityName.hashCode()) ^ Double.doubleToLongBits(foundingCash)
                ^ Double.doubleToLongBits(landOwnedSqFt) ^ month;
        return World.mix(z);
    }

    /* ------------------------------------------------------------ the record */

    private final String cityName;
    private final Currency currency;
    private final double cash;
    private final double reserveUsd;
    private final double meanInflation;
    private final long worldSeed;
    /** The world it stands on (0.7.115, batch E2): Key.generated(worldSeed), or the real Earth round a spot (onEarth(), since 0.7.121 the founding screen's, and kept by a save). */
    private final World.Key worldKey;
    /** The path of the world beyond the city (WN1; spec-nations 7): Historical or Random, picked once at founding. */
    private final Nations.Path path;
    /** The seed that draws the path (WN1; spec-nations 7.3) - not worldSeed, which is the ground's. */
    private final long pathSeed;
    /**
     * The city founded the 1900 way, its buildings' equipment unfitted (R1b; Game.unfitTheFounding()): false in every constructor and preset, on only by withUnfitted().
     *
     * WHY (R1b, 2026-11-05; research-1900.md 3: "A 1900 building starts without them and fits them when they pay"). R1 made a piece of equipment
     * a count of the buildings still without it (BuildingsStacks.getUnfitted()), empty in every played city; a city founded this way starts
     * with the counts full and its new buildings come with a piece only where it pays (Game.fitWhatFinished()). R1d offers it
     * with R0d's 1901 ladder where a city is played: the founding screen opens on its "1900" chip beside "All fitted" since R1g made
     * the 1900 city grow, and the playtest founds it by default since R1g (LongPlaytest.played()). The engine's own door stays
     * all fitted, so every harness city keeps the premise it was written on and asks for 1900 by name (R1d calls 1 and 2). Saved with the founding (DataSave.foundedUnfitted).
     */
    private final boolean unfitted;

    /**
     * The founding screen's "start on gold" box beside the money (FB14; GD3-F, spec-gold-money 4.3): the city founds on Gold
     * (ForeignAccounts.Regime.GOLD, Game.foundOnGold()) with goldUsd() of the founders' vault in gold. False in every constructor and
     * preset, on only by withGold(). Not saved: it acts once, at the founding, and what it did is in the save itself (the vault's gold and
     * the regime, ForeignAccounts' own slots), so a loaded city's founding reads false and nothing after the founding asks.
     */
    private final boolean onGold;
    /** Local units per US dollar, applied once after the founding purchases. Cash and the presets stay in base dollars. */
    private final double rate;

    /** The range of custom quotes, leaving room either side of the historical rates and for later reforms. */
    public static final double MIN_RATE = .0001;
    public static final double MAX_RATE = 1_000_000;

    /**
     * A founding exactly as given. The load path's door, and the one the
     * factories below end in; nothing here judges it - problem() does, and
     * Game.newGame() will not found a city it has a problem with.
     *
     * @param meanInflation the world's average inflation the city is founded
     *        into. Chosen here; kept by WorldEconomy, not in the save's
     *        founding fields - a loaded record is handed back the world's.
     * @param worldSeed the seed of the World it stands on (0.7.56)
     */
    public Founding(String cityName, Currency currency, double cash, double reserveUsd, double meanInflation,
                    long worldSeed) {
        this(cityName, currency, cash, reserveUsd, meanInflation, World.Key.generated(worldSeed),
                Nations.DEFAULT_PATH, Nations.DEFAULT_SEED, false, false, ForeignAccounts.OPENING_RATE);
    }

    /** A founding as given on the world a key names (0.7.115): its seed the key's. */
    private Founding(String cityName, Currency currency, double cash, double reserveUsd, double meanInflation,
                     World.Key worldKey, Nations.Path path, long pathSeed, boolean unfitted, boolean onGold, double rate) {
        this.cityName = cityName;
        this.currency = currency;
        this.cash = cash;
        this.reserveUsd = reserveUsd;
        this.meanInflation = meanInflation;
        this.worldSeed = worldKey.seed();
        this.worldKey = worldKey;
        this.path = path;
        this.pathSeed = pathSeed;
        this.unfitted = unfitted;
        this.onGold = onGold;
        this.rate = rate;
    }

    /** ...on the default world, DEFAULT_WORLD_SEED. */
    public Founding(String cityName, Currency currency, double cash, double reserveUsd, double meanInflation) {
        this(cityName, currency, cash, reserveUsd, meanInflation, DEFAULT_WORLD_SEED);
    }

    /** The defaults: Danzik, its money named after it, the Standard preset, the default world - what "Found with defaults" founded until 0.7.21. */
    public static Founding defaults() {
        return named(DEFAULT_CITY_NAME, Preset.STANDARD, WorldEconomy.DEFAULT_MEAN_INFLATION);
    }

    /** A city with its money named after it, on one of the four presets with figures. */
    public static Founding named(String cityName, Preset preset, double meanInflation) {
        if (preset == Preset.CUSTOM) throw new IllegalArgumentException("CUSTOM has no figures; use custom()");
        return new Founding(clean(cityName), Currency.fromCityName(clean(cityName)),
                preset.cash(), preset.reserveUsd(), meanInflation);
    }

    /** A city with its money named after it, on figures of the player's own. */
    public static Founding custom(String cityName, double cash, double reserveUsd, double meanInflation) {
        return new Founding(clean(cityName), Currency.fromCityName(clean(cityName)), cash, reserveUsd, meanInflation);
    }

    /** The same founding with money the player named by hand - Currency.typed(), which is null when the typed pair does not pass, and problem() then says so. */
    public Founding withCurrency(Currency typed) {
        return new Founding(cityName, typed, cash, reserveUsd, meanInflation, worldKey, path, pathSeed, unfitted, onGold, rate);
    }

    /** The same founding on another world: the founding screen's World field and its dice (0.7.56). */
    public Founding withWorldSeed(long seed) {
        return new Founding(cityName, currency, cash, reserveUsd, meanInflation, World.Key.generated(seed), path, pathSeed, unfitted, onGold, rate);
    }

    /** The same founding on the world a key names (0.7.115): an Earth world (onEarth()) or a harness's; a generated key is withWorldSeed(). */
    public Founding withWorldKey(World.Key key) {
        return new Founding(cityName, currency, cash, reserveUsd, meanInflation, key, path, pathSeed, unfitted, onGold, rate);
    }

    /** The same founding on the real Earth round a spot (0.7.121, batch E4): its seed this founding's, its data the game's, EarthData.EARTH_2 - the founding screen's Earth. */
    public Founding onEarth(double lat, double lon) {
        return withWorldKey(World.Key.earth(worldSeed, lat, lon, EarthData.EARTH_2));
    }

    /** The same founding with the world's mean inflation it is handed (Game.getFounding()), on the same world. */
    public Founding withMeanInflation(double meanInflation) {
        return new Founding(cityName, currency, cash, reserveUsd, meanInflation, worldKey, path, pathSeed, unfitted, onGold, rate);
    }

    /** The same founding on another path of the world beyond the city, drawn from this seed (WN1; spec-nations 7): the founding screen's Historical or Random and its dice. */
    public Founding withPath(Nations.Path path, long seed) {
        return new Founding(cityName, currency, cash, reserveUsd, meanInflation, worldKey,
                Objects.requireNonNull(path, "path"), seed, unfitted, onGold, rate);
    }

    /** The same founding founded the 1900 way, its buildings' equipment unfitted, or not (R1b; isUnfitted()): every other choice kept. */
    public Founding withUnfitted(boolean on) {
        return new Founding(cityName, currency, cash, reserveUsd, meanInflation, worldKey, path, pathSeed, on, onGold, rate);
    }

    /** The same founding with the founding screen's "start on gold" box ticked, or not (FB14; isOnGold()): every other choice kept. */
    public Founding withGold(boolean on) {
        return new Founding(cityName, currency, cash, reserveUsd, meanInflation, worldKey, path, pathSeed, unfitted, on, rate);
    }

    public Founding withRate(double rate) {
        return new Founding(cityName, currency, cash, reserveUsd, meanInflation, worldKey, path, pathSeed, unfitted, onGold, rate);
    }

    public double getRate() { return rate; }

    public static String rateProblem(double rate) {
        return rate >= MIN_RATE && rate <= MAX_RATE ? null
                : String.format(java.util.Locale.ROOT, "Enter a rate from %.4f to %,.0f.", MIN_RATE, MAX_RATE);
    }

    /** What a save from before 0.7.10 was founded with. See the class header. */
    public static Founding legacy(double meanInflation) {
        return new Founding(DEFAULT_CITY_NAME, Currency.DANZIK, WEALTHY_CASH, WEALTHY_RESERVE_USD, meanInflation);
    }

    private static String clean(String name) { return name == null ? "" : name.trim(); }

    public String getCityName()        { return cityName; }
    public Currency getCurrency()      { return currency; }
    /** The treasury it was founded with, in thousands. */
    public double getCash()            { return cash; }
    /** The vault it was founded with, in thousands of US dollars - bought on day one at the opening rate. */
    public double getReserveUsd()      { return reserveUsd; }
    /** The world's average inflation it was founded into. */
    public double getMeanInflation()   { return meanInflation; }
    /** Which of the five this is. */
    public Preset getPreset()          { return Preset.of(cash, reserveUsd); }
    /** The seed of the world it stands on (0.7.56): World.of(getWorldSeed()) is its ground. */
    public long getWorldSeed()         { return worldSeed; }
    /** The world it stands on (0.7.115): World.of(getWorldKey()) is its ground - the generated world of getWorldSeed() but on Earth. */
    public World.Key getWorldKey()     { return worldKey; }
    /** The path of the world beyond the city (WN1; spec-nations 7): Historical or Random. */
    public Nations.Path getPath()      { return path; }
    /** The seed that draws the path (WN1; spec-nations 7.3) - not getWorldSeed(), the ground's. */
    public long getPathSeed()          { return pathSeed; }
    /**
     * THE FOUNDERS' GOLD (FB14; GD3-F, ★): how much of the vault the "start on gold" box puts into gold, in thousands of US dollars, at this
     * rate (D$ per US$) - none without the box. Enough for the law's cover (ForeignAccounts.COVER_RATIO, the Federal Reserve Act's 40%) of
     * the treasury it is founded with, at the rate, and never more than the vault: all of it in every preset at the OPENING_RATE (Lean's and
     * Wealthy's vaults are exactly 40% of their treasuries, Standard's 25%), the rest kept in dollars by a custom founding with a deeper vault.
     *
     * WHY NOT 40% OF M0 (the call as GD3 worded it, "enough for the 40% cover"): the cover the law reads is the gold over M0, and a new
     * city's M0 is what its central bank has made - nothing at the founding and about D$2k at month 1 against a D$648k vault. 40% of that is
     * 0.13% of the vault, the cover on the floor, Defend the gold's whole spread on the rate, interest on reserves making M0 sixty times over
     * in a year, and the city off gold by its cover in month 26 (38 founded the 1900 way). FB14's notes have the probe's table.
     */
    public double goldUsd(double rate) { return onGold ? goldUsd(cash, reserveUsd, rate) : 0; }

    /** ...for these figures, box or not: what the founding screen quotes beside the box. */
    public static double goldUsd(double cash, double reserveUsd, double rate) {
        if (!(rate > 0) || !(reserveUsd > 0) || !(cash > 0)) return 0;
        double cover = ForeignAccounts.COVER_RATIO * cash / rate;
        return cover >= reserveUsd * (1 - 1e-9) ? reserveUsd : cover;   // ...a preset's exact 40% is all of it, not all but a rounding
    }

    /** What of the vault stays in US dollars at this rate (FB14; REV-FB14): the vault less goldUsd(rate) - all of it without the box. */
    public double dollarsUsd(double rate) { return reserveUsd - goldUsd(rate); }

    /** ...for these figures, the box ticked: the vault less goldUsd(cash, reserveUsd, rate), nothing in every preset. */
    public static double dollarsUsd(double cash, double reserveUsd, double rate) {
        return Math.max(0, reserveUsd - goldUsd(cash, reserveUsd, rate));
    }

    /**
     * ...and what that gold is worth against the treasury, at this rate (FB14; REV-FB14): COVER_RATIO when the vault is deep enough (Lean's,
     * Wealthy's, a deeper custom vault's), less when the whole vault falls short of it (Standard's 25%, any shallower vault's), 0 with none.
     */
    public static double goldShareOfTreasury(double cash, double reserveUsd, double rate) {
        double gold = goldUsd(cash, reserveUsd, rate);
        return gold > 0 ? gold * rate / cash : 0;
    }

    /** ...whether the gold is the law's whole share of the treasury, not all a shallower vault has (a rounding short of it counts). */
    public static boolean goldCoversTheLaw(double cash, double reserveUsd, double rate) {
        return goldShareOfTreasury(cash, reserveUsd, rate) >= ForeignAccounts.COVER_RATIO * (1 - 1e-9);
    }

    /** Whether the city founds on Gold, the founding screen's "start on gold" box (FB14; withGold()): false unless it says so. */
    public boolean isOnGold() { return onGold; }

    /** Whether the city is founded the 1900 way, its buildings' equipment unfitted (R1b; Game.unfitTheFounding()): false unless withUnfitted() said so (the founding screen's "1900" chip and the playtest's flag since R1d). */
    public boolean isUnfitted()        { return unfitted; }
    /** Which world it stands on (0.7.121): GENERATED, or EARTH. */
    public World.Kind getWorldKind()   { return worldKey.kind(); }
    /** Whether it stands on the real Earth (0.7.121). */
    public boolean isOnEarth()         { return worldKey.earth(); }
    /** On Earth, the spot's latitude in degrees - the projection's centre, which the site is snapped from; NaN on a generated world (0.7.121). */
    public double getEarthLat()        { return worldKey.earth() ? worldKey.lat() : Double.NaN; }
    /** ...and its longitude. */
    public double getEarthLon()        { return worldKey.earth() ? worldKey.lon() : Double.NaN; }
    /** On Earth, the data it is drawn from, by identity ("earth-2:<hash>"); null on a generated world (0.7.121). */
    public String getEarthData()       { return worldKey.earth() ? worldKey.data() : null; }

    /* ------------------------------------------------------------ is it a city */

    /** Why a city name will not do, in the player's words, or null when it will. */
    public static String cityNameProblem(String name) {
        String n = clean(name);
        if (n.isEmpty()) return "Name the city.";
        if (n.length() > MAX_CITY_NAME_LENGTH) return "A city's name can be at most " + MAX_CITY_NAME_LENGTH + " characters.";
        if (n.codePoints().noneMatch(Character::isLetter)) return "A city's name needs at least one letter.";
        if (n.codePoints().anyMatch(Character::isISOControl)) return "A city's name cannot hold control characters.";
        return null;
    }

    /** Why a treasury will not do, or null. */
    public static String cashProblem(double cash) {
        if (!Double.isFinite(cash) || cash < MIN_CASH || cash > MAX_CASH) {
            return String.format("The treasury has to be between %s and %s.", Formats.INSTANCE.sum(MIN_CASH), Formats.INSTANCE.sum(MAX_CASH));
        }
        return null;
    }

    /** Why a vault will not do, or null. */
    public static String reserveProblem(double reserveUsd) {
        if (!Double.isFinite(reserveUsd) || reserveUsd < MIN_RESERVE_USD || reserveUsd > MAX_RESERVE_USD) {
            return String.format("The vault has to be between %s and %s.", Formats.INSTANCE.usd(MIN_RESERVE_USD), Formats.INSTANCE.usd(MAX_RESERVE_USD));
        }
        return null;
    }

    /**
     * Why this founding cannot found a city, or null when it can: the first
     * of the city's name, its money (a typed pair that did not pass leaves no
     * currency - the screen says which half), the two amounts and the world -
     * and on Earth (0.7.121) its spot: the data not here, or the founding
     * card's refusal (EarthSite: no buildable ground within 5 km, or ice), the
     * snap's answer kept with the world once it is asked.
     */
    public String problem() {
        String p = cityNameProblem(cityName);
        if (p != null) return p;
        if (rateProblem(rate) != null) return rateProblem(rate);
        if (currency == null) return "The currency's name or code will not do.";
        if (Currency.FOREIGN_CODE.equals(currency.code())) return Currency.codeProblem(currency.code());
        // Insane is the one founding under the custom bounds, on purpose (0.7.14).
        if (getPreset() != Preset.INSANE) {
            p = cashProblem(cash);
            if (p != null) return p;
            p = reserveProblem(reserveUsd);
            if (p != null) return p;
        }
        if (!(meanInflation >= WorldEconomy.MIN_MEAN_INFLATION && meanInflation <= WorldEconomy.MAX_MEAN_INFLATION)) {
            return "The world's inflation is outside what a city can be founded into.";
        }
        if (worldKey.earth()) return EarthSite.foundingProblem(worldKey);
        return null;
    }

    /* =====================================================================
       WHAT IT BUYS (0.7.10)

       Jerus: "each option shows what it buys". A model figure, worked out
       here over the catalogue's own costs, never on the screen. Since 0.7.20
       the screen does not show it (Jerus: "even the screen shouldnt say what
       the money could buy, the start screen should be real simple"), and it
       stays for NewGameCheck, FundCheck, ReadPathCheck and the playtest.

       AT THE INVOICE, NOT THE STICKER. What the treasury is charged for an
       order is its cash cost and the material it takes beyond what the yard
       holds, bought abroad at the world's price, with the builders' sales tax
       on both since 0.7.19 (Game.quoteBuild()); at the founding there is no
       plant in the city, no wage has moved, the rate is the opening rate and
       the world's price level is one, so that is a closed form - and the
       sticker alone would promise a water plant for D$65.8M that is invoiced
       at D$129.0M (D$109.6M before the tax went in). NewGameCheck founds a
       city, places the village and holds this to what it was actually
       charged.

       THE VILLAGE is the playtest's own, placed by hand before its advisor
       takes over: sixty houses, five shops, two farms and a depot. THE FIRST
       WORKS are the four things a town needs before it grows that the
       treasury buys and nobody else will: power (an oil-fired plant, the
       smallest a 1900 city can order since PW2 offers each kind of plant
       from its year - the wind farm, the advisor's first choice before it,
       is 1980's, the diesel station 1910's, a hydro station needs a river
       and a coal plant is the price of a whole city), water, a school and
       the police. The clinic is not among them: at D$1.8M it is
       paid out of change and says nothing about an endowment.
       ===================================================================== */

    /** The founding village: the playtest's hand-built settlement, name and count. */
    public static final String[][] VILLAGE = {
            { "House", "60" }, { "Convenience Store", "5" }, { "Mixed Farm", "2" }, { "Construction Depot", "1" } };

    /** The first big works, in the order a young city tends to need them. */
    public static final String[] FIRST_WORKS = {
            "Oil-Fired Plant", "Water Treatment Plant", "Elementary School", "Police Station" };

    /** One of the first works: what it is invoiced at on a new city, and whether the treasury pays it in cash after the village or needs a bond for the rest. */
    public record Work(String name, double cost, boolean fitsInCash, double bondNeeded) { }

    /**
     * What a founding buys: the village, what is left, each first work taken
     * on its own after the village, and the vault in words.
     */
    public record Buys(double village, double leftAfterVillage, List<Work> works,
                       double reserveUsd, String vaultSays) {

        /** The works the treasury pays for in cash after the village, each on its own. */
        public List<Work> inCash() {
            List<Work> out = new ArrayList<>();
            for (Work w : works) if (w.fitsInCash()) out.add(w);
            return out;
        }

        /** The ones it needs a bond for. */
        public List<Work> onABond() {
            List<Work> out = new ArrayList<>();
            for (Work w : works) if (!w.fitsInCash()) out.add(w);
            return out;
        }
    }

    /** What one unit of building material costs a new city abroad: the world's price at the opening rate, the world's level at one. */
    public static double foundingMaterialPrice() {
        return Good.MATERIALS.worldImportPrice() * ForeignAccounts.OPENING_RATE;
    }

    /**
     * The builders' sales tax on a new city: what a fresh policy charges them in the city's first month (0.7.19; Game, THE BUILDERS' PRICE),
     * opened as a city's is at its founding (TaxPolicy.openAtFounding(), OP1: the sales tax at the founding rate; from R0 to OP1 it was
     * nothing until 1920).
     */
    public static double foundingBuildersRate() {
        TaxPolicy founding = new TaxPolicy();
        founding.openAtFounding();
        return founding.effectiveSalesRate("Construction");
    }

    /**
     * An order's invoice on a new city with `yard` units of material in the
     * yard: its cash cost - no wage has been paid yet, so its labour is at
     * the founding ladder - and whatever material the yard does not hold at
     * foundingMaterialPrice(), with the builders' sales tax passed on (0.7.19).
     * Game.quoteBuild() on a city that has just been founded, as a closed form.
     */
    public static double orderCost(BuildingsTemplate t, int quantity, double yard) {
        return orderCost(t, quantity, yard, 1);
    }

    /** ...with its work at the builders' multiple (FC1; BuildingManager.orderPriceMultiplier()): the cash cost times it, the material not. */
    public static double orderCost(BuildingsTemplate t, int quantity, double yard, double multiple) {
        double needed = t.constructionMaterials * (double) quantity;
        return (t.getCashCost() * quantity * multiple + Math.max(0, needed - yard) * foundingMaterialPrice())
                / (1 - foundingBuildersRate());
    }

    /** What these two figures buy, over this catalogue. See the banner above. Every order at the builders' price with no premium. */
    public static Buys whatItBuys(List<BuildingsTemplate> catalogue, double cash, double reserveUsd) {
        return whatItBuys(catalogue, cash, reserveUsd, (ahead, each, n) -> 1);
    }

    /**
     * The builders' price multiple of an order (FC1; BA1): with `pointsAhead` ordered before it on the queue, for `n`
     * buildings of `pointsEach` points, each on the queue the ones before it leave (BuildingManager.orderPriceMultiplier(double,
     * double, long)).
     */
    @FunctionalInterface
    public interface OrderMultiple {
        double of(double pointsAhead, double pointsEach, long n);
    }

    /**
     * ...on a founded city's builders (FC1): `multiple` is their price's multiple with that many points ordered ahead of
     * an order on its queue (BuildingManager.orderPriceMultiplier(double, double, long)), so the village is priced order
     * by order as it is placed, each order's buildings on the queue the ones before them leave (BA1), and each first
     * work on the queue the village leaves - what the build card quotes it at then.
     */
    public static Buys whatItBuys(List<BuildingsTemplate> catalogue, double cash, double reserveUsd,
                                  OrderMultiple multiple) {
        double yard = BuildingManager.BASE_MATERIALS;
        double village = 0, ahead = 0;
        for (String[] order : VILLAGE) {
            BuildingsTemplate t = find(catalogue, order[0]);
            if (t == null) continue;
            int n = Integer.parseInt(order[1]);
            village += orderCost(t, n, yard, multiple.of(ahead, t.getConstructionPoints(), n));
            yard = Math.max(0, yard - t.constructionMaterials * (double) n);
            ahead += t.getConstructionPoints() * (double) n;
        }
        double left = cash - village;
        List<Work> works = new ArrayList<>();
        for (String name : FIRST_WORKS) {
            BuildingsTemplate t = find(catalogue, name);
            if (t == null) continue;
            double cost = orderCost(t, 1, yard, multiple.of(ahead, t.getConstructionPoints(), 1));
            works.add(new Work(name, cost, cost <= left, Math.max(0, cost - Math.max(0, left))));
        }
        return new Buys(village, left, works, reserveUsd, vaultSays(reserveUsd));
    }

    /** The vault, in words: what it is for. */
    public static String vaultSays(double reserveUsd) {
        if (reserveUsd <= 0) {
            return "No vault. The central bank has no dollars to steady the currency with until the "
                    + "treasury buys some, and land, which is priced in US dollars, is bought by converting cash.";
        }
        return String.format("%s in the vault, the central bank's. It sells these dollars to steady "
                + "the currency when a trade deficit pushes it down, and land, which is priced in US dollars, "
                + "can be paid out of it. The IMF's old rule of thumb is three months of imports.",
                Formats.INSTANCE.usd(reserveUsd));
    }

    private static BuildingsTemplate find(List<BuildingsTemplate> catalogue, String name) {
        for (BuildingsTemplate t : catalogue) if (name.equals(t.getName())) return t;
        return null;
    }
}
