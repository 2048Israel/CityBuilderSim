package ham.citybuildersim;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.TreeSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The world market: each traded good's price in each of the 196 nations on a
 * smooth spatial equilibrium (a CES gravity model), solved once a year, and
 * the band the city sees in it - the import ceiling it pays and the export
 * floor it nets - which move with the tonnes the city itself trades (batch
 * WN3; docs/studies/spec-nations.md 4).
 *
 * WHY THIS EXISTS. The city's world was a price list: Good.worldImportPrice()
 * and worldExportPrice(), two literals a good, the same in every city, every
 * year, whatever the city sold (spec-nations 1.1 and 11, item 4). A city that
 * floods a market found the market where it had left it. Now the nations make
 * and use each good in the amounts BACI says (WorldData), grow on the world's
 * path (Nations), and trade as the file's kernel says they do; the city is one
 * more trader that sells to every eligible physical buyer and buys from the
 * cheapest landed sellers first, and its tonnes move the prices it gets. The
 * game's literals stay the prices (D12): each good has a price scale and a
 * freight scale (sigma, phi) set so that a Halifax city in 2025 on the
 * Historical path, trading nothing, sees exactly today's floor and ceiling; a
 * city elsewhere, or a year later, sees what the world makes of it.
 *
 * UNITS. The model's prices are US$ a tonne (the base year's dollars times the
 * good's real price path) and its quantities tonnes a year; the city's month
 * is converted at the edge (tonnes a year = 12 x units a month over the good's
 * units a tonne) and the band leaves in the game's money, thousands of world
 * dollars a game unit, sigma times the model's.
 *
 * THE JANUARY SOLVE is the nations' alone (the city is not in it): exact hat
 * algebra on the base year's flows, per good, with each maker's own mill price
 * p-hat and one world supply scale lambda that holds the mean mill price to the
 * good's real price path (section 2). The city moves its own prices by the
 * month's step (section 4) at its volume, so the solve is a pure function of
 * (file, path, seed, year) and harness cities on one world share it. CU2 chains
 * it (WorldChain; docs/studies/spec-world-prices.md 3): the goods are solved
 * inputs first, a root is solved and then anchored so the reference city's band
 * stands on the path, and a made good's price in a nation is its inputs' cost
 * landed there plus its own part, solved on the manufactures index, less the
 * copper charge where it carries one; its makers supply what they sell at that
 * price, so the market clears by construction.
 *
 * THE BASE is everything that is the file's: the pairs in two layouts, the
 * freight table, the nodes, the calibration. It is immutable, built once a
 * process (Base.load caches by the file's path, size and time) and shared by
 * every market on that file. A WorldMarket is one city's: its site, its berth,
 * its solved year. It is not thread-safe; the Base is, and so is every Curve curve() hands out (WN6: an immutable snapshot, published through a
 * volatile whenever the fills are rebuilt, for a screen's thread).
 *
 * The game and immutable screen snapshots share the same January-bid forecast:
 * physical buyer capacities respond to native prices through one percent of world
 * use. The continuous tail freezes those endpoint capacities and keeps the original
 * uniform world response. WorldMarketCheck holds full quantities, each country's
 * receipts and the native physical balance on both world files.
 */
public final class WorldMarket {

    /* =====================================================================
       THE DIALS - each with its source: (est.) is the game's estimate
       ===================================================================== */

    /** How close every maker's sales must come to its supply, and the price index to its path, for a January to stop: 0.01% (spec-nations 4.3). */
    public static final double SOLVE_TOL = 1e-4;

    /** The most sweeps a good's January takes before it stops and says so in the log. */
    public static final int SOLVE_MAX_PASSES = 2_000;

    /** Supply's elasticity to a maker's own mill price (est.: the nations prototype's ES). */
    public static final double SUPPLY_ELASTICITY = .4;

    /** Demand's elasticity to a buyer's price index (est.: the nations prototype's ED). */
    public static final double DEMAND_ELASTICITY = .5;

    /** A nation's haul to itself, km by land, no handling: the city's leg to its host (est.: the prototype's). */
    public static final double HOME_KM = 300;

    /** How many other nations' nodes, nearest by great circle, a city can enter the world through, besides its host. */
    public static final int ENTRY_NODES = 6;

    /** The farthest, by great circle, a node is reached by land from the city, km; a city with a berth reaches a coastal node by sea at any distance (est.). */
    public static final double MAX_LAND_KM = 2_500;

    /** The reference city's place, Halifax: where the game's literals are the world's prices (D12). */
    public static final double REFERENCE_LAT = 44.65, REFERENCE_LON = -63.57;

    /** The year the literals are set in (the Historical path's last year of data, seed-free). */
    public static final int REFERENCE_YEAR = 2025;

    /** The solved years kept in the process-wide cache, so harness cities on one world share a January. */
    public static final int SOLVES_KEPT = 64;

    /** The Base on the full file, read and calibrated, takes at most this many milliseconds. */
    public static final double BASE_MS = 2_000;

    /** The founding solve (the calendar's first year, every good, from p-hat = 1) takes at most this many milliseconds. */
    public static final double SOLVE_COLD_MS = 600;

    /** A January (every good, from last year's answer) takes at most this many milliseconds. */
    public static final double SOLVE_WARM_MS = 60;

    /** A month's bands for every good take at most this many microseconds. */
    public static final double BAND_MONTH_US = 200;

    /** The steps Anderson's acceleration remembers: the solve is a fixed-point iteration that closes about a tenth of its distance a pass, and the last few steps tell it where it is going. */
    static final int ACCEL_MEMORY = 5;

    /** The solve forgets what the acceleration remembers when a pass's worst error is this many times the pass before's (the model has stopped being linear there). */
    static final double ACCEL_BACK = 10;

    /** The least share of a buyer's composite a binding supplier is taken to have, so that a supplier that sells the buyer next to nothing does not make its sink's slope infinite (est.). */
    static final double SHARE_FLOOR = 1e-3;

    /** The most a maker's log price moves in one pass, whatever its imbalance (a factor of e: the first passes of a cold solve start far away). */
    static final double MAX_STEP = 1;

    /** The tolerance of the re-solve the check judges the month's step against (the nations' solve with the city's tonnes delivered). */
    static final double RESOLVE_TOL = 1e-7;

    /** The least share of a buyer's demand a delivered city can leave to the nations in the re-solve (a floor, so spending stays above zero). */
    static final double RESOLVE_FLOOR = 1e-6;

    /** A snapshot retains this many exact-volume responses, shared by the live band and its Curve. */
    static final int SALE_RESPONSES_KEPT = 64;
    /** Native valuation covers WN3's documented one-percent accuracy reach; larger sales use the continuous original tail. */
    static final double SALE_REACH = .01;
    /** The numerical zero is tighter than the original native response tolerance, preserving January anchors. */
    static final double SALE_ZERO_TOL = 1e-13;
    /** Internal initial-forecast target; every final answer certifies the original RESOLVE_TOL law. */
    static final double SALE_FORECAST_TOL = 1e-9;
    /** All scalar trials, failures and full-request certificates share this per-query budget. */
    static final int SALE_PLAN_ATTEMPTS = 64;
    /** Complete requested quantity is conserved to this relative arithmetic tolerance. */
    static final double SALE_MASS_TOL = 1e-12;
    /** An early scalar root is refined by the full-request physical certificate. */
    static final double SALE_ROOT_TOL = 2e-13;
    /** Only a failed direct native solve may try this many fixed-plan continuation stages. */
    static final int SALE_CONTINUATION_ATTEMPTS = 48;
    /** A continuation stage cannot be smaller than this fraction of its fixed target. */
    static final double SALE_MIN_STAGE = 0x1.0p-20;

    /** The range the freight scale is looked for in, a multiple of the file's reference freight (the scan then bisects between two neighbours). */
    static final double RHO_MIN = 1e-5, RHO_MAX = 1e5;

    /** The scan's steps across RHO_MIN to RHO_MAX, and the bisection's cap. */
    static final int RHO_SCAN = 80, RHO_BISECT = 200;

    /** The freight scale a world with no good that calibrates stands on (est.: the file's reference freight as it is). */
    static final double PHI_FALLBACK = 1;

    /** The two charges the literals were set on (treatment and refining), over that year's copper price: 2024's benchmark over 2024's price (CU1 section 5; call star 6 (a)). */
    static final double CHARGE_LITERAL = .054;

    /** The refining charge's part of the two charges (2024's benchmark: 8.0 of 22.2 cents a pound); anode carries this part, concentrate both. */
    static final double REFINING_PART = .36;

    /** The least a charge leaves of the copper in a good (a charge is taken off the copper's cost before the floor). */
    static final double CHARGE_LEAVES = .05;

    /** The least a made good's price ratio may be: a price is floored above zero. */
    static final double PRICE_FLOOR = 1e-6;

    /** The anchor's root-find stops within this of its target, in logs, or after ANCHOR_READS reads of the reference band, whichever comes first. */
    static final double ANCHOR_TOL = 1e-10;

    /** The most reads of the reference band one root's anchor takes. */
    static final int ANCHOR_READS = 40;

    /** The most steps the anchor takes while its bracket is open, each at most ANCHOR_STEP in the log of the move. */
    static final int ANCHOR_OPEN_STEPS = 12;

    /** The most the anchor moves the prices in one step of its search, in logs (a factor of e cubed). */
    static final double ANCHOR_STEP = 3;

    /** What the anchor's search reads where the band's side is not above 0 (a price below its freight): this far below the target, in logs, so the prices are moved up. */
    static final double ANCHOR_LOW = -50;

    /** The manufactured goods held to their chain at the city's site each January (MA2; MA1's star 4, docs/studies/manufacturing-margin.md 7.3): what Manufacturing and Automotive make. */
    static final java.util.Set<Good> HELD = java.util.Collections.unmodifiableSet(java.util.EnumSet.of(Good.FABRICATED_STEEL, Good.MACHINERY, Good.CARS, Good.VANS,
            Good.ROLLING_STOCK, Good.TRUCKS));

    /** How a good came by its price scale and freight scale. */
    public enum Fit {
        /** Both sides are the city's and both literals are met exactly. */
        CALIBRATED,
        /** The city has one side of it; the freight scale is its class's median and the price scale meets that side. */
        ONE_SIDED,
        /** Two sides but no freight scale reproduces their ratio; the class median stands and the price scale meets the ceiling. */
        CLASS_MEDIAN,
        /** The city has neither side (or the world lacks the good): nothing to read. */
        NONE
    }

    /* =====================================================================
       THE MATH - StrictMath, so a solve is the same on every machine
       ===================================================================== */

    private static double exp(double x) { return StrictMath.exp(x); }
    private static double log(double x) { return StrictMath.log(x); }

    /** Canonical annual physical tonnes to monthly game units, shared by public caps and native eligibility. */
    private static double monthly(double tonnes,double unitsPerTonne){return tonnes*unitsPerTonne/12;}
    private static double availableCapacity(double demand){return (1-RESOLVE_FLOOR)*demand;}
    static boolean hasRoom(double tonnes,double cap,double unitsPerTonne){return monthly(tonnes,unitsPerTonne)<monthly(cap,unitsPerTonne);}

    /** The six observed bill ULPs, summed upward so the bound itself cannot round down. */
    static double bidRoundoff(double gross,double freight,double winningGross,double winningFreight) {
        double net=gross-freight,winning=winningGross-winningFreight,bound=0;
        if(!(gross>=0&&freight>=0&&winningGross>=0&&winningFreight>=0))return Double.NaN;
        for(double term:new double[]{gross,freight,net,winningGross,winningFreight,winning}) {
            if(!Double.isFinite(term))return Double.NaN;
            bound=Math.nextUp(bound+Math.ulp(term));
        }
        return bound;
    }
    /** Certify arithmetic equality of the bills, never a relative or economic tolerance.
     * finish forms gross = nonnegative maker + phi*pairFreight, then net = gross - phi*cityFreight.
     * The pair multiply and gross add each err by at most half a gross ULP: its nonnegative
     * product is no larger than gross. One gross ULP therefore covers both; a freight ULP
     * and a net ULP cover the city's multiply and subtraction. Sum those three for each bill.
     */
    static boolean sameNativeBid(double gross,double freight,double winningGross,double winningFreight) {
        double bound=bidRoundoff(gross,freight,winningGross,winningFreight);
        return Double.isFinite(bound)&&(winningGross-winningFreight)-(gross-freight)<=bound;
    }

    /* =====================================================================
       A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration
       ===================================================================== */

    /**
     * One traded good as the file gives it, copied into arrays: the kept pairs by seller (sStart, sBuyer, sX, sPi) and by buyer (bStart,
     * bMaker, bPi), the own pair apart (ownX, ownPi), make and use thousand US$ of the base year summed from the pairs, the base tonnes,
     * and (sigma, phi) once the Base has calibrated it. Nations are 0-based here; the pairs hold no own pair and no flow of 0.
     */
    static final class Traded {
        final Good good;
        final String key, goodClass;
        final int number, n;
        final double eps, unitsPerTonne;
        /** Each maker's base-year US$ a tonne; old files and incomplete export weights use the good's global value. */
        final double[] v;
        final double[] make, use, ownX, ownPi;
        final int[] sStart, sBuyer, bStart, bMaker;
        final double[] sX, sPi, bX, bPi;
        final boolean sellerValues;
        final int[] makers, users;
        final double[] w, s0, d0;
        double sigma = Double.NaN, phi = Double.NaN;
        Fit fit = Fit.NONE;
        /** The reference city's floor and ceiling in the game's money, 2025, as the calibration left them. */
        double refFloor = Double.NaN, refCeiling = Double.NaN;

        private Traded(WorldData data, int number, Good good, int n) {
            WorldData.TradedGood tg = data.good(number);
            this.good = good;
            this.key = tg.key();
            this.goodClass = tg.goodClass();
            this.number = number;
            this.n = n;
            this.eps = tg.elasticity();
            this.v = new double[n];
            Arrays.fill(v, tg.unitValue());
            this.unitsPerTonne = tg.unitsPerTonne();
            WorldData.Flows f = data.trade(number);
            int k = f.pairs();
            make = new double[n];
            use = new double[n];
            ownX = new double[n];
            ownPi = new double[n];
            int[] sCount = new int[n + 1], bCount = new int[n + 1];
            boolean[] keep = new boolean[k];
            sellerValues = data.dials().stream().anyMatch(d -> d.name().equals("SELLER_UNIT_VALUES")
                    && data.dial(d.name()) == 1);
            if (sellerValues) System.arraycopy(tg.sellerUnitValues(), 0, v, 0, n);
            for (int p = 0; p < k; p++) {
                int s = f.seller[p] - 1, b = f.buyer[p] - 1;
                double x = f.flow[p];
                if (s < 0 || s >= n || b < 0 || b >= n || !(x > 0) || !Double.isFinite(x)) continue;
                keep[p] = true;
                make[s] += x;
                use[b] += x;
                if (s == b) {
                    ownX[s] += x;
                } else {
                    sCount[s + 1]++;
                    bCount[b + 1]++;
                }
            }
            for (int i = 0; i < n; i++) {
                sCount[i + 1] += sCount[i];
                bCount[i + 1] += bCount[i];
            }
            int m = sCount[n];
            sStart = sCount;
            bStart = bCount;
            sBuyer = new int[m];
            sX = new double[m];
            sPi = new double[m];
            bMaker = new int[m];
            bX = new double[m];
            bPi = new double[m];
            int[] sFill = Arrays.copyOf(sCount, n), bFill = Arrays.copyOf(bCount, n);
            for (int p = 0; p < k; p++) {
                if (!keep[p]) continue;
                int s = f.seller[p] - 1, b = f.buyer[p] - 1;
                if (s == b) continue;
                double pi = f.flow[p] / use[b];
                sBuyer[sFill[s]] = b;
                sX[sFill[s]] = f.flow[p];
                sPi[sFill[s]++] = pi;
                bMaker[bFill[b]] = s;
                bX[bFill[b]] = f.flow[p];
                bPi[bFill[b]++] = pi;
            }
            int nm = 0, nu = 0;
            double total = 0;
            for (int i = 0; i < n; i++) {
                if (use[i] > 0) ownPi[i] = ownX[i] / use[i];
                if (make[i] > 0) { nm++; total += make[i]; }
                if (use[i] > 0) nu++;
            }
            makers = new int[nm];
            users = new int[nu];
            w = new double[n];
            s0 = new double[n];
            d0 = new double[n];
            nm = 0;
            nu = 0;
            for (int i = 0; i < n; i++) {
                if (make[i] > 0) {
                    makers[nm++] = i;
                    w[i] = make[i] / total;
                    s0[i] = make[i] * 1000 / v[i];
                }
                if (use[i] > 0) {
                    users[nu++] = i;
                    // Keep the old file's arithmetic to the bit; new files' buyers receive each seller's own tonnes.
                    if (!sellerValues) d0[i] = use[i] * 1000 / v[i];
                }
            }
            if (sellerValues) for (int p = 0; p < k; p++) if (keep[p]) {
                d0[f.buyer[p] - 1] += f.flow[p] * 1000 / v[f.seller[p] - 1];
            }
        }

        /** Tonnes buyer j receives for one unit of its exact-hat spending factor, at each seller's current mill price. */
        double received(int j, double[] a, double[] phat, int from) {
            double tonnes = ownX[j] * a[j] * 1000 / (v[j] * phat[from + j]);
            for (int q = bStart[j]; q < bStart[j + 1]; q++) {
                int i = bMaker[q];
                tonnes += bX[q] * a[i] * 1000 / (v[i] * phat[from + i]);
            }
            return tonnes;
        }

        /** The good as the file has it, or null when it is not one the market models (a key that is no Good, a unit value or units a tonne that is no number above 0, no maker or no user). */
        static Traded of(WorldData data, int number, int n) {
            WorldData.TradedGood tg = data.good(number);
            Good good;
            try {
                good = Good.valueOf(tg.key());
            } catch (IllegalArgumentException e) {
                return null;
            }
            if (!(tg.unitValue() > 0) || !Double.isFinite(tg.unitValue()) || !(tg.unitsPerTonne() > 0) || !Double.isFinite(tg.unitsPerTonne())
                    || !(tg.elasticity() > 0) || !Double.isFinite(tg.elasticity())) return null;
            Traded t = new Traded(data, number, good, n);
            return t.makers.length == 0 || t.users.length == 0 ? null : t;
        }
    }

    /* =====================================================================
       THE LEGS - the city's freight to the nations, from where it stands
       ===================================================================== */

    /**
     * What a site's freight comes to: its host nation (1-based), whether it has a berth, fc[j] the US$ a tonne from the city to nation j (the
     * cheapest way in), and fp[k * n + j] the nations' freight in the city's view, min(f[k][j], fc[k] + fc[j]), which is what keeps the floor under the ceiling.
     */
    record Legs(int host, boolean berth, double[] fc, double[] fp) { }

    /* =====================================================================
       THE BASE - the file's, immutable, once a process
       ===================================================================== */

    /**
     * What the file is to the market, copied into arrays: the nations and their nodes, the freight in US$ a tonne, every traded good's pairs and
     * its calibration. Built from an open WorldData; it outlives the file being closed except for one thing, the host of a site, which reads the
     * owner raster (the Base built by load keeps its file open for that, 64 tiles and a handle; one built by of(data) reads the data it was given,
     * which has to stay open while sites are set, and a closed one falls back to the nearest node).
     */
    public static final class Base {
        private static final Map<String, Base> LOADED = new HashMap<>();
        private static final Map<WorldData, Base> OF = new IdentityHashMap<>();

        final int n;
        final String[] iso, name;
        final double[] lat, lon, baseOutput;
        final boolean[] landlocked;
        final int baseYear;
        /** The years the reader made before the file's first (WorldData.standInYears()): 100 for the full file. */
        final int standInYears;
        final double radius, seaUsd, landUsd, handlingUsd, landDetour, seaDetour;
        /** US$ a tonne between nations, row-major (from * n + to), 0 on the diagonal. */
        final double[] freight;
        /** For an owner number above n (an area), the nation that sells its land, 1-based, or 0. */
        final int[] areaSeller;
        final Traded[] traded;
        final int[] indexOf;
        /** The chain: which goods are made of which, their shares, and the order the January solves them in (CU2). */
        final WorldChain chain;
        /** The manufactures index's good (machinery) among the modelled, -1 if it is not modelled: a made good's own part follows its price path. */
        final int muv;
        /** Seller-valued files price a recipe in one currency; the legacy file keeps its original index arithmetic. */
        final boolean costChain;
        /** Reference conversion (or a series good's quality factor), calibrated with its actual freight, never a seller's export unit value. */
        final double[] conversion;
        /** A one-sided reference quote's delivery/netback basis, in calibrated money: fixed freight is not conversion and does not follow MUV. */
        final double[] quoteBasis;
        /**
         * What the calibration leaves for the January's anchor and charge: each good's Historical price level in REFERENCE_YEAR over the base year (the
         * level the literals stand on), the same for copper and for the manufactures index (1 if not modelled), and the freight scale the plain pass gave
         * each good and the fit it gave it (for the check). Set by calibrate.
         */
        double[] refLevel, plainPhi, plainSigma;
        Fit[] plainFit;
        double refCopper = 1, refMuv = 1;
        final int refHost;
        final Legs reference;
        final long buildMillis;
        private final WorldData owners;
        private final Map<Good, Double> exportLiterals;
        /** How many goods calibrated, and how many were one-sided, fell back to the class median, or have no side. */
        final int[] fits = new int[Fit.values().length];
        /** Each nation's commodity share of exports (commodityShare), worked on first use. */
        private double[] commodity;

        /** Reads the file and keeps it open (the host lookups need it); one Base per file path, size and time, for the process. */
        public static synchronized Base load(Path file) throws IOException {
            Path abs = file.toAbsolutePath().normalize();
            String key = abs + "|" + Files.size(abs) + "|" + Files.getLastModifiedTime(abs).toMillis();
            Base cached = LOADED.get(key);
            if (cached != null) return cached;
            long t0 = System.nanoTime();
            WorldData data = WorldData.open(abs);
            Base b = new Base(data, t0);
            LOADED.put(key, b);
            return b;
        }

        /** A Base from an open file, one per file object for the process. The data stays the caller's to close once no site will be set (a closed one gives hosts by the nearest node). */
        public static Base of(WorldData data) {
            synchronized (OF) {
                Base cached = OF.get(data);
                if (cached == null) {
                    cached = new Base(data, System.nanoTime());
                    OF.put(data, cached);
                }
                return cached;
            }
        }

        private Base(WorldData data, long t0) {
            this(data, t0, Map.of());
        }

        /** A private calibration with one quoted literal changed; it never changes Good or enters either Base cache. */
        static Base withExportLiteral(WorldData data, Good good, double literal) {
            return new Base(data, System.nanoTime(), Map.of(good, literal));
        }

        private Base(WorldData data, long t0, Map<Good, Double> exportLiterals) {
            this.exportLiterals = Map.copyOf(exportLiterals);
            this.owners = data;
            n = data.nationCount();
            iso = new String[n];
            name = new String[n];
            lat = new double[n];
            lon = new double[n];
            landlocked = new boolean[n];
            baseOutput = new double[n];
            baseYear = data.tradeBaseYear();
            standInYears = data.standInYears();
            radius = dial(data, "EARTH_RADIUS_KM", 6371);
            seaUsd = dial(data, "SEA_USD_TKM", .003);
            landUsd = dial(data, "LAND_USD_TKM", .05);
            handlingUsd = dial(data, "HANDLING_USD_T", 10);
            landDetour = dial(data, "LAND_DETOUR", 1.3);
            seaDetour = dial(data, "SEA_DETOUR", 1.25);
            for (int i = 0; i < n; i++) {
                WorldData.Nation nation = data.nation(i + 1);
                iso[i] = nation.iso3();
                name[i] = nation.name();
                lat[i] = nation.nodeLat();
                lon[i] = nation.nodeLon();
                landlocked[i] = nation.landlocked();
                double out = data.pathValue("gdp_2015usd", i + 1, baseYear);
                baseOutput[i] = out > 0 && Double.isFinite(out) ? out : 0;
            }
            areaSeller = new int[data.nations().size() + 1];
            for (int number = n + 1; number <= data.nations().size(); number++) {
                String seller = data.nation(number).seller();
                int s = seller == null ? 0 : data.numberOf(seller);
                areaSeller[number] = s >= 1 && s <= n ? s : 0;
            }
            WorldData.Freight f = data.freight();
            freight = new double[n * n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    int at = i * n + j;
                    double sea = f.sea[at], land = f.land[at];
                    freight[at] = i == j ? 0 : seaUsd * sea + landUsd * land + handlingUsd;
                    if (!Double.isFinite(freight[at])) freight[at] = Double.POSITIVE_INFINITY;
                }
            }
            List<Traded> list = new ArrayList<>();
            indexOf = new int[Good.values().length];
            Arrays.fill(indexOf, -1);
            for (int number = 1; number <= data.goodCount(); number++) {
                Traded t = Traded.of(data, number, n);
                if (t == null) continue;
                indexOf[t.good.ordinal()] = list.size();
                list.add(t);
            }
            traded = list.toArray(new Traded[0]);
            chain = new WorldChain(traded, indexOf);
            muv = indexOf[Good.MACHINERY.ordinal()];
            costChain = Arrays.stream(traded).anyMatch(t -> t.sellerValues);
            conversion = new double[traded.length];
            quoteBasis = new double[traded.length];
            Arrays.fill(conversion, 1);
            refHost = hostOf(REFERENCE_LAT, REFERENCE_LON);
            reference = legs(REFERENCE_LAT, REFERENCE_LON, false, refHost);
            calibrate(data);
            buildMillis = (System.nanoTime() - t0) / 1_000_000;
            System.out.println("WorldMarket: " + data.fileName() + " read and calibrated: " + n + " nations, " + traded.length + " goods ("
                    + fits[Fit.CALIBRATED.ordinal()] + " calibrated, " + fits[Fit.ONE_SIDED.ordinal()] + " one-sided, " + fits[Fit.CLASS_MEDIAN.ordinal()]
                    + " on their class's median)");
        }

        private static double dial(WorldData data, String name, double fallback) {
            try {
                return data.dial(name);
            } catch (IllegalArgumentException e) {
                return fallback;
            }
        }

        /* ----- what a caller reads ----- */

        /** How many nations there are (the file's N). */
        public int nationCount() { return n; }

        /** The goods the market models, in the file's order. */
        public List<Good> goods() {
            List<Good> list = new ArrayList<>();
            for (Traded t : traded) list.add(t.good);
            return list;
        }

        /** Whether the file has this good, traded, scaled, and the city has a side of it to trade. */
        public boolean trades(Good g) {
            int gi = indexOf[g.ordinal()];
            return gi >= 0 && (g.importable() || g.exportable()) && !Double.isNaN(traded[gi].sigma);
        }

        /** How a good's scales were set. */
        public Fit fit(Good g) {
            int gi = indexOf[g.ordinal()];
            return gi < 0 ? Fit.NONE : traded[gi].fit;
        }

        /** A good's price scale: thousands of world dollars a game unit for a dollar a tonne; NaN for a good the market does not model. */
        public double sigma(Good g) {
            int gi = indexOf[g.ordinal()];
            return gi < 0 ? Double.NaN : traded[gi].sigma;
        }

        /** A good's freight scale: the multiple of the file's reference freight the city's view of it uses. */
        public double phi(Good g) {
            int gi = indexOf[g.ordinal()];
            return gi < 0 ? Double.NaN : traded[gi].phi;
        }

        /** The reference city's floor, 2025, Historical, in the game's money: the literal export price for a good that calibrated. */
        public double referenceFloor(Good g) {
            int gi = indexOf[g.ordinal()];
            return gi < 0 ? Double.NaN : traded[gi].refFloor;
        }

        /** The reference city's ceiling likewise. */
        public double referenceCeiling(Good g) {
            int gi = indexOf[g.ordinal()];
            return gi < 0 ? Double.NaN : traded[gi].refCeiling;
        }

        /**
         * The share of a nation's base-year exports, by value, that are goods of the class "bulk" (the file's goods layer: bulk, processed, made): what a
         * commodity currency's terms of trade pass into its money (WN4; spec-exchange-rates 3.7). A nation's exports of a good are what it makes less what
         * it sells to itself (make - ownX, the pairs' sX summed by seller); one with no exports in the modelled goods has 0. Worked once and kept.
         */
        public synchronized double commodityShare(int nation) {
            if (nation < 1 || nation > n) throw new IllegalArgumentException("world market: no nation numbered " + nation);
            if (commodity == null) {
                double[] bulk = new double[n], all = new double[n];
                for (Traded t : traded) {
                    for (int i = 0; i < n; i++) {
                        double x = Math.max(0, t.make[i] - t.ownX[i]);
                        all[i] += x;
                        if ("bulk".equals(t.goodClass)) bulk[i] += x;
                    }
                }
                commodity = new double[n];
                for (int i = 0; i < n; i++) commodity[i] = all[i] > 0 ? bulk[i] / all[i] : 0;
            }
            return commodity[nation - 1];
        }

        /** The time the Base took to build, milliseconds. */
        public long buildMillis() { return buildMillis; }

        /** The nation the reference city (Halifax) stands in, 1-based. */
        public int referenceHost() { return refHost; }

        /* ----- places ----- */

        /** The great circle distance in km between two points. */
        double gc(double lat1, double lon1, double lat2, double lon2) {
            double p1 = StrictMath.toRadians(lat1), p2 = StrictMath.toRadians(lat2);
            double dp = p2 - p1, dl = StrictMath.toRadians(lon2 - lon1);
            double s = StrictMath.sin(dp / 2), t = StrictMath.sin(dl / 2);
            double a = s * s + StrictMath.cos(p1) * StrictMath.cos(p2) * t * t;
            return 2 * radius * StrictMath.asin(Math.min(1, StrictMath.sqrt(a)));
        }

        /** The nation whose node is nearest a point, 1-based. */
        int nearest(double la, double lo) {
            int best = 0;
            double bestKm = Double.POSITIVE_INFINITY;
            for (int i = 0; i < n; i++) {
                double km = gc(la, lo, lat[i], lon[i]);
                if (km < bestKm) {
                    bestKm = km;
                    best = i;
                }
            }
            return best + 1;
        }

        /** The host of a site: the owner of the point when that is a nation, the nation that sells an area's land when it is one, else the nation with the nearest node (1-based). */
        public int hostOf(double la, double lo) {
            int owner = 0;
            try {
                owner = owners.ownerAt(la, lo);
            } catch (RuntimeException e) {
                owner = 0;
            }
            if (owner >= 1 && owner <= n) return owner;
            if (owner > n && owner < areaSeller.length && areaSeller[owner] > 0) return areaSeller[owner];
            return nearest(la, lo);
        }

        /**
         * A generated world's stand-in (D23): a coastal nation drawn by the seed, weighted by its output in the base year, which is where the world's trade is
         * (a uniform draw lands on a remote island one time in five). 1-based; a pure function of the seed.
         */
        public int standIn(long groundSeed) {
            double total = 0;
            for (int i = 0; i < n; i++) if (!landlocked[i]) total += baseOutput[i];
            if (!(total > 0)) {
                for (int i = 0; i < n; i++) if (!landlocked[i]) return i + 1;
                return 1;
            }
            double x = new Random(Nations.scramble(groundSeed, 0, 0, STAND_IN)).nextDouble() * total, run = 0;
            int last = 0;
            for (int i = 0; i < n; i++) {
                if (landlocked[i] || !(baseOutput[i] > 0)) continue;
                run += baseOutput[i];
                last = i;
                if (x < run) return i + 1;
            }
            return last + 1;
        }

        /** The legs of a site at (la, lo) in a host nation, with or without a berth (see Legs). */
        Legs legs(double la, double lo, boolean berth, int host) {
            double[] e = new double[n];
            Arrays.fill(e, Double.POSITIVE_INFINITY);
            e[host - 1] = HOME_KM * landUsd;
            double[] km = new double[n];
            Integer[] order = new Integer[n];
            for (int i = 0; i < n; i++) {
                km[i] = i == host - 1 ? Double.POSITIVE_INFINITY : gc(la, lo, lat[i], lon[i]);
                order[i] = i;
            }
            Arrays.sort(order, (x, y) -> km[x] != km[y] ? Double.compare(km[x], km[y]) : Integer.compare(x, y));
            for (int r = 0; r < Math.min(ENTRY_NODES, n - 1); r++) {
                int m = order[r];
                double byLand = km[m] <= MAX_LAND_KM ? km[m] * landDetour * landUsd : Double.POSITIVE_INFINITY;
                double bySea = berth && !landlocked[m] ? km[m] * seaDetour * seaUsd : Double.POSITIVE_INFINITY;
                double c = Math.min(byLand, bySea);
                if (c < Double.POSITIVE_INFINITY) e[m] = Math.min(e[m], c + handlingUsd);
            }
            double[] fc = new double[n];
            Arrays.fill(fc, Double.POSITIVE_INFINITY);
            for (int m = 0; m < n; m++) {
                if (e[m] == Double.POSITIVE_INFINITY) continue;
                for (int j = 0; j < n; j++) {
                    double c = e[m] + freight[m * n + j];
                    if (c < fc[j]) fc[j] = c;
                }
            }
            double[] fp = new double[n * n];
            for (int k = 0; k < n; k++) {
                for (int j = 0; j < n; j++) {
                    double through = fc[k] + fc[j];
                    double direct = freight[k * n + j];
                    fp[k * n + j] = Math.min(direct, through);
                }
            }
            return new Legs(host, berth, fc, fp);
        }

        /* ----- the calibration ----- */

        /**
         * Sets every good's (sigma, phi): the reference city (Halifax, no berth) in REFERENCE_YEAR on the Historical path, trading nothing, sees
         * floor = the literal export price and ceiling = the literal import price. The ceiling over the floor rises with phi from 1, so phi is
         * found by a scan and a bisection on its log and sigma follows; one-sided goods and goods that will not calibrate take their class's median.
         *
         * TWO PASSES (CU2; spec-world-prices 3.8). The plain pass solves each good alone on its own price path and fixes the freight scale of the
         * goods that do not calibrate (a made good reads its input's freight scale, and a class median is only known at the end). The chained pass then
         * goes in the chain's order: a root's prices are the plain pass's (the anchor is the identity in the reference year), a made good's own part
         * is solved on the manufactures index's level from nothing, as the January from nothing solves it (scaling the plain pass's prices by the two
         * levels' ratio is the same equilibrium, spec section 2, but meets the January's only to SOLVE_TOL), the rest of its price is its inputs' cost,
         * with the charge at the literal; the fit is the same, on those prices, and a good that does not calibrate keeps the plain pass's freight scale.
         */
        private void calibrate(WorldData data) {
            Nations hist = new Nations(data, Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
            double[] gHat = growth(hist, REFERENCE_YEAR, baseYear, n);
            int[] priceIdx = priceIndices(hist, traded);
            refLevel = new double[traded.length];
            for (int gi = 0; gi < traded.length; gi++) refLevel[gi] = level(hist, priceIdx[gi], REFERENCE_YEAR, baseYear);
            int copper = indexOf[Good.COPPER.ordinal()];
            refCopper = copper < 0 ? 1 : refLevel[copper];
            refMuv = muv < 0 ? 1 : refLevel[muv];
            Work work = new Work(n);
            double[][] kept = new double[traded.length][];
            double[][] plain = new double[traded.length][];
            double[] phat = new double[n];
            double[] p = new double[n];
            double[] lam = new double[1];
            for (int gi = 0; gi < traded.length; gi++) {
                Traded t = traded[gi];
                Arrays.fill(phat, 1);
                lam[0] = 1;
                solve(t, gHat, null, true, refLevel[gi], SOLVE_TOL, phat, lam, 0, work);
                plain[gi] = phat.clone();
                for (int i = 0; i < n; i++) p[i] = t.v[i] * phat[i];
                fit(t, p);
                kept[gi] = p.clone();
            }
            scale(kept);
            plainPhi = new double[traded.length];
            plainSigma = new double[traded.length];
            plainFit = new Fit[traded.length];
            for (int gi = 0; gi < traded.length; gi++) {
                plainPhi[gi] = traded[gi].phi;
                plainSigma[gi] = traded[gi].sigma;
                plainFit[gi] = traded[gi].fit;
            }
            if (costChain) {
                calibrateCosts(hist, gHat, plain, work);
                return;
            }
            for (Traded t : traded) {
                t.phi = t.sigma = t.refFloor = t.refCeiling = Double.NaN;
                t.fit = Fit.NONE;
            }
            Arrays.fill(fits, 0);
            double[] flat = new double[traded.length * n];
            Arrays.fill(flat, 1);
            double[][] cache = new double[traded.length][];
            for (int gi : chain.order) {
                Traded t = traded[gi];
                double[] slice = plain[gi];
                if (chain.made(gi)) {
                    if (chain.own[gi] > 0 && ownLevelGood(gi) != gi) {
                        // its own part solved as the January solves it from nothing (every price 1, lambda 1, at the manufactures index's level), so
                        // the reference year's January reads the band this pass fits to the bit, not to SOLVE_TOL
                        slice = new double[n];
                        Arrays.fill(slice, 1);
                        lam[0] = 1;
                        solve(t, gHat, null, true, refLevel[ownLevelGood(gi)], SOLVE_TOL, slice, lam, 0, work);
                    }
                    price(gi, slice, flat, cache, hist, REFERENCE_YEAR, true);
                }
                System.arraycopy(slice, 0, flat, gi * n, n);
                for (int i = 0; i < n; i++) p[i] = t.v[i] * slice[i];
                fit(t, p);
                if (t.fit != Fit.CALIBRATED && t.fit != Fit.NONE && plainPhi[gi] > 0) t.phi = plainPhi[gi];
                kept[gi] = p.clone();
            }
            scale(kept);
            for (Traded t : traded) fits[t.fit.ordinal()]++;
        }

        private static double middle(Good g) {
            return g.importable() && g.exportable() ? .5 * (g.worldImportPrice() + g.worldExportPrice())
                    : g.importable() ? g.worldImportPrice() : g.worldExportPrice();
        }

        /** Calibrate the conversion and freight, with the recipe's physical input bill already in the upstream goods' calibrated money. */
        private void calibrateCosts(Nations hist, double[] growth, double[][] plain, Work work) {
            double[] flat = new double[traded.length * n];
            Arrays.fill(flat, 1);
            double[][] cache = new double[traded.length][];
            for (int gi : chain.order) {
                Traded t = traded[gi];
                double[] slice = plain[gi].clone();
                if (chain.made(gi)) {
                    if (chain.own[gi] > 0) {
                        Arrays.fill(slice, 1);
                        solve(t, growth, null, true, refLevel[ownLevelGood(gi)], SOLVE_TOL, slice, new double[]{1}, 0, work);
                    }
                    double oldSigma = t.sigma;
                    // A dollar a tonne has the same value in every recipe. unitsPerTonne converts to the good's game unit.
                    t.sigma = PriceLevel.FACTOR / (1000 * t.unitsPerTonne);
                    double[] feed = new double[n], own = new double[n], p = new double[n];
                    for (int k = 0; k < chain.parent[gi].length; k++) {
                        int pg = chain.parent[gi][k];
                        if (cache[pg] == null) cache[pg] = seen(pg, flat);
                        for (int i : t.makers) feed[i] += chain.share[gi][k] * cache[pg][i];
                    }
                    double chi = charge(t.good, hist, REFERENCE_YEAR, true) / refCopper;
                    for (int i : t.makers) {
                        double in = chi > 0 ? Math.max(CHARGE_LEAVES * feed[i], feed[i] - chi) : feed[i];
                        feed[i] = middle(t.good) * in / t.sigma;
                        own[i] = chain.own[gi] > 0 ? middle(t.good) * chain.own[gi] * slice[i] / refMuv / t.sigma : feed[i];
                        if (chain.own[gi] == 0) feed[i] = 0;
                    }
                    double rho = t.phi * oldSigma / t.sigma, c = 1;
                    double[] target = {exportLiterals.getOrDefault(t.good, t.good.worldExportPrice()) / t.sigma,
                            t.good.worldImportPrice() / t.sigma};
                    if (t.good.importable() && t.good.exportable()) {
                        for (int pass = 0; pass < 100; pass++) {
                            for (int i : t.makers) p[i] = feed[i] + c * own[i];
                            int[] ends = setting(t, p, rho, reference);
                            int f = ends[0], buyer = ends[1], e = ends[2];
                            double a = own[f], b = reference.fp[f * n + buyer] - reference.fc[buyer];
                            double d = own[e], z = reference.fc[e], det = a * z - b * d;
                            double cc = ((target[0] - feed[f]) * z - b * (target[1] - feed[e])) / det;
                            double rr = (a * (target[1] - feed[e]) - (target[0] - feed[f]) * d) / det;
                            if (!(cc > 0) || !(rr > 0) || !Double.isFinite(cc + rr)) throw new IllegalStateException("recipe calibration: " + t.good + " has no positive conversion/freight");
                            double miss = Math.max(Math.abs(cc / c - 1), Math.abs(rr / rho - 1));
                            c = cc; rho = rr;
                            if (miss < 1e-11) break;
                            if (pass == 99) throw new IllegalStateException("recipe calibration did not settle: " + t.good);
                        }
                        t.fit = Fit.CALIBRATED;
                    } else {
                        // One quote cannot identify both conversion and freight. Keep the literal conversion and the existing freight;
                        // pin the remaining delivery/netback basis once, rather than turning freight into a conversion that grows with MUV.
                        double basis = 0;
                        for (int pass = 0; pass < 100; pass++) {
                            for (int i : t.makers) p[i] = feed[i] + own[i] + basis;
                            int[] ends = setting(t, p, rho, reference);
                            int maker = t.good.importable() ? ends[2] : ends[0];
                            double leg = t.good.importable() ? reference.fc[maker] : reference.fp[maker * n + ends[1]] - reference.fc[ends[1]];
                            double next = (t.good.importable() ? target[1] : target[0]) - feed[maker] - own[maker] - rho * leg;
                            if (!Double.isFinite(next) || !(feed[maker] + own[maker] + next > 0)) throw new IllegalStateException("recipe calibration: " + t.good + " has no positive quoted factory price");
                            double miss = Math.abs(next - basis) / Math.max(1, Math.abs(next)); basis = next;
                            if (miss < 1e-11) break;
                            if (pass == 99) throw new IllegalStateException("recipe calibration did not settle: " + t.good);
                        }
                        quoteBasis[gi] = basis * t.sigma;
                        t.fit = t.good.importable() || t.good.exportable() ? Fit.ONE_SIDED : Fit.NONE;
                    }
                    conversion[gi] = c;
                    t.phi = rho;
                    price(gi, slice, flat, cache, hist, REFERENCE_YEAR, true);
                    for (int i : t.makers) p[i] = t.v[i] * slice[i];
                    double[] band = referenceBand(t, p, rho);
                    t.refFloor = t.sigma * Math.max(0, band[0]);
                    t.refCeiling = t.sigma * Math.max(Math.max(0, band[0]), band[1]);
                }
                System.arraycopy(slice, 0, flat, gi * n, n);
            }
            Arrays.fill(fits, 0);
            for (Traded t : traded) fits[t.fit.ordinal()]++;
        }

        /** The makers setting a zero-volume floor and ceiling, and the floor's buyer. */
        private int[] setting(Traded t, double[] p, double rho, Legs legs) {
            double floor = Double.NEGATIVE_INFINITY, ceiling = Double.POSITIVE_INFINITY;
            int fm = -1, buyer = -1, cm = -1;
            for (int i : t.makers) if (p[i] + rho * legs.fc[i] < ceiling) { ceiling = p[i] + rho * legs.fc[i]; cm = i; }
            for (int j : t.users) {
                double low = Double.POSITIVE_INFINITY; int maker = -1;
                for (int i : t.makers) if (p[i] + rho * legs.fp[i * n + j] < low) { low = p[i] + rho * legs.fp[i * n + j]; maker = i; }
                double net = low - rho * legs.fc[j];
                if (net > floor) { floor = net; fm = maker; buyer = j; }
            }
            return new int[]{fm, buyer, cm};
        }

        /** One good's fit on its reference prices p (US$ a tonne): both sides calibrate its freight scale, one side leaves it to the class's median, none leaves it nothing. */
        private void fit(Traded t, double[] p) {
            Good g = t.good;
            boolean imp = g.importable(), exp = g.exportable();
            if (imp && exp) {
                double target = g.worldImportPrice() / g.worldExportPrice();
                double rho = target > 1 ? findRho(t, p, target) : Double.NaN;
                if (rho > 0) {
                    t.phi = rho;
                    t.fit = Fit.CALIBRATED;
                } else {
                    t.fit = Fit.CLASS_MEDIAN;
                }
            } else {
                t.fit = imp || exp ? Fit.ONE_SIDED : Fit.NONE;
            }
        }

        /**
         * Every good's freight scale where it has none (its class's median of the goods that calibrated, the overall median where its class has none),
         * then its price scale and the reference floor and ceiling, from the reference prices kept (US$ a tonne, good by good).
         */
        private void scale(double[][] kept) {
            Map<String, Double> medians = new HashMap<>();
            Map<String, List<Double>> byClass = new HashMap<>();
            List<Double> all = new ArrayList<>();
            for (Traded t : traded) {
                if (t.fit == Fit.CALIBRATED) {
                    byClass.computeIfAbsent(t.goodClass, c -> new ArrayList<>()).add(t.phi);
                    all.add(t.phi);
                }
            }
            double overall = all.isEmpty() ? PHI_FALLBACK : median(all);
            for (Map.Entry<String, List<Double>> e : byClass.entrySet()) medians.put(e.getKey(), median(e.getValue()));
            for (int gi = 0; gi < traded.length; gi++) {
                Traded t = traded[gi];
                if (t.fit == Fit.NONE) continue;
                if (t.fit != Fit.CALIBRATED && !(t.phi > 0)) t.phi = medians.getOrDefault(t.goodClass, overall);
                double[] fl = referenceBand(t, kept[gi], t.phi);
                Good g = t.good;
                if (t.fit == Fit.CALIBRATED) {
                    t.sigma = g.worldExportPrice() / fl[0];
                } else if (g.importable()) {
                    t.sigma = g.worldImportPrice() / fl[1];
                } else {
                    t.sigma = fl[0] > 0 ? g.worldExportPrice() / fl[0] : Double.NaN;
                }
                if (!(t.sigma > 0) || !Double.isFinite(t.sigma)) {
                    t.sigma = Double.NaN;
                    t.fit = Fit.NONE;
                    continue;
                }
                t.refFloor = t.sigma * Math.max(0, fl[0]);
                t.refCeiling = t.sigma * Math.max(Math.max(0, fl[0]), fl[1]);
            }
        }

        /** The reference city's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p (makers' mill prices): the best netback and the cheapest landed cost, with nothing traded. */
        double[] referenceBand(Traded t, double[] p, double rho) { return bandAt(t, p, rho, reference); }

        /** A site's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p, with nothing traded: referenceBand's read on that site's legs (the fill's own at no volume). */
        double[] bandAt(Traded t, double[] p, double rho, Legs legs) {
            double[] fc = legs.fc(), fp = legs.fp();
            double floor = Double.NEGATIVE_INFINITY, ceiling = Double.POSITIVE_INFINITY;
            double[] cheapest = new double[n];
            Arrays.fill(cheapest, Double.POSITIVE_INFINITY);
            for (int k : t.makers) {
                double pk = p[k];
                int row = k * n;
                for (int j : t.users) {
                    double c = pk + rho * fp[row + j];
                    if (c < cheapest[j]) cheapest[j] = c;
                }
                double landed = pk + rho * fc[k];
                if (landed < ceiling) ceiling = landed;
            }
            for (int j : t.users) {
                if (cheapest[j] == Double.POSITIVE_INFINITY) continue;
                double net = cheapest[j] - rho * fc[j];
                if (net > floor) floor = net;
            }
            return new double[] { floor, ceiling };
        }

        /** The freight scale at which the reference city's ceiling over its floor is target, or NaN when none in RHO_MIN..RHO_MAX does. */
        private double findRho(Traded t, double[] p, double target) {
            double lnMin = log(RHO_MIN), lnMax = log(RHO_MAX);
            double prev = lnMin;
            for (int s = 1; s <= RHO_SCAN; s++) {
                double cur = lnMin + (lnMax - lnMin) * s / RHO_SCAN;
                if (ratio(t, p, exp(cur)) >= target) {
                    double lo = prev, hi = cur;
                    for (int it = 0; it < RHO_BISECT; it++) {
                        double mid = .5 * (lo + hi);
                        if (mid == lo || mid == hi) break;
                        if (ratio(t, p, exp(mid)) >= target) hi = mid; else lo = mid;
                    }
                    return exp(hi);
                }
                prev = cur;
            }
            return Double.NaN;
        }

        private double ratio(Traded t, double[] p, double rho) {
            double[] b = referenceBand(t, p, rho);
            return b[0] > 0 ? b[1] / b[0] : Double.POSITIVE_INFINITY;
        }

        /* ----- the chain's January (CU2; docs/studies/spec-world-prices.md 3) ----- */

        /** The good whose price path a good's own part follows: its own, or for a made good with an own part the manufactures index's (machinery's); the good itself where machinery is not modelled. */
        int ownLevelGood(int gi) {
            return chain.made(gi) && chain.own[gi] > 0 && muv >= 0 ? muv : gi;
        }

        /**
         * What good pg costs each nation from its finished prices in flat (goods x nations, as phat): on seller-valued files its cheapest landed
         * quote in calibrated money over the literal mid-band price. Legacy files retain the index over that nation's base-year landed cost.
         * 1 where no maker reaches the nation. The freight scale is the good's, PHI_FALLBACK where it has none.
         */
        double[] seen(int pg, double[] flat) {
            Traded t = traded[pg];
            int at = pg * n;
            double phi = t.phi > 0 ? t.phi : PHI_FALLBACK;
            double[] out = new double[n];
            for (int i = 0; i < n; i++) {
                double now = Double.POSITIVE_INFINITY, then = Double.POSITIVE_INFINITY;
                for (int m : t.makers) {
                    double f = phi * freight[m * n + i];
                    now = Math.min(now, t.v[m] * flat[at + m] + f);
                    then = Math.min(then, t.v[m] + f);
                }
                out[i] = now < Double.POSITIVE_INFINITY && then > 0 ? costChain ? now * t.sigma / middle(t.good) : now / then : 1;
            }
            return out;
        }

        /** The price number of a good in a path's price layer (1-based), 0 where it has none. */
        private static int priceNumber(Nations nations, Good g) {
            for (int k = 1; k <= nations.goodCount(); k++) if (nations.goodKey(k).equals(g.name())) return k;
            return 0;
        }

        /**
         * The charge off a unit of copper in good g, in the copper's base-year price; 0 for a good that carries none. Concentrate carries both the
         * treatment and the refining charge, anode the refining charge (REFINING_PART of the two). The charge is money, not a share of the copper: a
         * smelter's fee, priced as every conversion is (on the manufactures index) times the swing of Nations.copperChargeSwing, or where the path has a
         * record of the year (Nations.copperChargeRecorded; the table is empty today) that year's share of the copper price. The calibration reads the
         * charge the literals were set on (CHARGE_LITERAL, 2024's benchmark), not the reference year's own.
         */
        double charge(Good g, Nations nations, int year, boolean calibrating) {
            double part = g == Good.COPPER_CONC ? 1 : g == Good.ANODE ? REFINING_PART : 0;
            if (part == 0) return 0;
            if (calibrating) return part * CHARGE_LITERAL * refCopper;
            int from = nations.path() == Nations.Path.HISTORICAL ? baseYear : baseYear - standInYears;
            if (nations.copperChargeRecorded(year)) return part * nations.copperChargeRecord(year) * levelOf(nations, Good.COPPER, year, from);
            return part * nations.copperChargeSwing(year) * levelOf(nations, Good.MACHINERY, year, from) / refMuv * refCopper;
        }

        /** A modelled good's price level in a year over the base year read, 1 where the good is not modelled. */
        private double levelOf(Nations nations, Good g, int year, int from) {
            return indexOf[g.ordinal()] < 0 ? 1 : level(nations, priceNumber(nations, g), year, from);
        }

        /**
         * Makes a made good's price in slice (its makers' mill prices over the base year's; its own solved part on entry, its price on leaving): in each
         * maker's nation the sum of each input's share times what the input costs there (seen, kept in cache for the year: a parent is finished before a
         * child asks, the chain's order sees to it), less the charge where the good carries one (never below CHARGE_LEAVES of its inputs' cost), plus its
         * own share of its own part. On seller-valued files these are literal recipe quantities in shared calibrated money; only then is the price
         * divided by this maker's base value to form its saved hat. A one-sided fixed quotation basis is added without MUV growth.
         * A price is floored above zero. flat is every good's finished prices (goods x nations).
         */
        void price(int gi, double[] slice, double[] flat, double[][] cache, Nations nations, int year, boolean calibrating) {
            Traded t = traded[gi];
            double[] cost = new double[n];
            for (int k = 0; k < chain.parent[gi].length; k++) {
                int pg = chain.parent[gi][k];
                if (cache[pg] == null) cache[pg] = seen(pg, flat);
                for (int i : t.makers) cost[i] += chain.share[gi][k] * cache[pg][i];
            }
            double chi = charge(t.good, nations, year, calibrating), own = chain.own[gi];
            if (costChain) chi /= refCopper;
            for (int i : t.makers) {
                double in = chi > 0 ? Math.max(CHARGE_LEAVES * cost[i], cost[i] - chi) : cost[i];
                double v = costChain ? (middle(t.good) * (own > 0 ? in + own * conversion[gi] * slice[i] / refMuv : in * conversion[gi]) + quoteBasis[gi]) / (t.sigma * t.v[i])
                        : in + (own > 0 ? own * slice[i] : 0);
                slice[i] = v > PRICE_FLOOR && Double.isFinite(v) ? v : PRICE_FLOOR;
            }
        }

        /**
         * A solve's start, moved as one onto the year's level: last year's answer left a root off its mean (the anchor) and a made good on its chained
         * price, so every maker's price is scaled by target over the makers' w-weighted mean, and a root's lambda by the same move's power (a uniform move
         * with the supply scale beside it is the same equilibrium; a made good's lambda is its own part's and stays). Only a root, or a made good with an
         * own part, moves. Nothing is kept beside the saved prices and scales, so a city read back starts where it would have.
         */
        void moveOntoLevel(int gi, double[] slice, double[] lam, int lamAt, double target) {
            boolean made = chain.made(gi);
            if (made && !(chain.own[gi] > 0)) return;
            Traded t = traded[gi];
            double mean = 0;
            for (int i : t.makers) mean += t.w[i] * slice[i];
            double k = target / mean;
            if (!(k > 0) || !Double.isFinite(k)) return;
            for (int i : t.makers) slice[i] *= k;
            if (!made) lam[lamAt] *= exp(-(SUPPLY_ELASTICITY + DEMAND_ELASTICITY) * log(k));
        }

        /**
         * How far the reference city's band stands off target with the makers' prices (slice) moved as one by exp(x): the log of the band over the band
         * the calibration left (the literals where a side calibrated, 1 in the reference year) less the log of target, a two-sided good read by the
         * geometric middle of its sides and a one-sided one by its calibrated side. NaN where a side read is not a number, negative infinity where it
         * is not above 0. The band is read on legs: the reference city's for a root, the city's own for a held good (MA2).
         */
        private double off(Traded t, double[] slice, double x, double[] p, double target, Legs legs) {
            double k = exp(x);
            for (int i = 0; i < n; i++) p[i] = t.v[i] * slice[i] * k;
            double[] fl = bandAt(t, p, t.phi, legs);
            if (t.fit == Fit.CALIBRATED) {
                double f = t.sigma * fl[0] / t.refFloor, ce = t.sigma * fl[1] / t.refCeiling;
                if (Double.isNaN(f) || Double.isNaN(ce)) return Double.NaN;
                if (!(f > 0 && Double.isFinite(f) && ce > 0 && Double.isFinite(ce))) return Double.NEGATIVE_INFINITY;
                return log(Math.sqrt(f * ce) / target);
            }
            double s = t.good.importable() ? t.sigma * fl[1] / t.refCeiling : t.sigma * fl[0] / t.refFloor;
            if (Double.isNaN(s)) return Double.NaN;
            return s > 0 && Double.isFinite(s) ? log(s / target) : Double.NEGATIVE_INFINITY;
        }

        /**
         * A root's anchor (CU1's star 5, spec-world-prices 3.5): after its solve, its makers' prices are moved as one, its supply scale with them (a
         * uniform move with lambda times exp(-(ES + ED) x) is the same equilibrium), until the reference city's band with nothing traded, over the band
         * the calibration left it, equals the path's level over the level the literals stand on (levelNow over refLevel). The band does not move one
         * for one with the prices (the freight does not move), so the move x, in logs, is found by a bracketed root-find, from xStart (last year's move:
         * the band moves with the prices, so a first step of one for one lands near, and the bracket then opens by doubling steps if it has not closed).
         * At most ANCHOR_READS reads of the band in all. Returns the move applied, 0 where there is none: a good with no scales, a year the band cannot be
         * read in (a side not above 0, or not a number, at the solve's own prices: a price below its freight, which is left as the solve had it), or a
         * bracket that does not close.
         */
        double anchor(int gi, double[] slice, double[] lam, int lamAt, double levelNow, double xStart) {
            if (refLevel == null) return 0;
            return anchorTo(gi, slice, lam, lamAt, levelNow / refLevel[gi], xStart, reference);
        }

        /** The anchor's root-find on a site's legs to a target (the band with nothing traded over the calibration's): anchor's on the reference's, the hold's on the city's own (MA2). */
        double anchorTo(int gi, double[] slice, double[] lam, int lamAt, double target, double xStart, Legs legs) {
            Traded t = traded[gi];
            if (refLevel == null || !(t.sigma > 0) || !(t.phi > 0)) return 0;
            if (!(target > 0) || !Double.isFinite(target)) return 0;
            double[] p = new double[n];
            double f0 = off(t, slice, 0, p, target, legs);
            int reads = 1;
            if (!Double.isFinite(f0)) return 0;
            double bx = 0, bf = f0, x = 0, f = f0;
            if (Double.isFinite(xStart) && xStart != 0) {
                x = xStart;
                f = off(t, slice, x, p, target, legs);
                reads++;
                if (Double.isNaN(f)) return 0;
                f = Math.max(f, ANCHOR_LOW);
                if (Math.abs(f) < Math.abs(bf)) {
                    bx = x;
                    bf = f;
                }
            }
            double lo = Double.NaN, hi = Double.NaN, flo = 0, fhi = 0;
            if (f > 0) {
                hi = x;
                fhi = f;
            } else {
                lo = x;
                flo = f;
            }
            double step = Math.max(-ANCHOR_STEP, Math.min(ANCHOR_STEP, -f));
            for (int open = 0; open < ANCHOR_OPEN_STEPS && Math.abs(bf) >= ANCHOR_TOL && (Double.isNaN(lo) || Double.isNaN(hi)) && reads < ANCHOR_READS; open++) {
                x += step;
                f = off(t, slice, x, p, target, legs);
                reads++;
                if (Double.isNaN(f)) return 0;
                f = Math.max(f, ANCHOR_LOW);
                if (Math.abs(f) < Math.abs(bf)) {
                    bx = x;
                    bf = f;
                }
                if (f > 0) {
                    hi = x;
                    fhi = f;
                } else {
                    lo = x;
                    flo = f;
                }
                step = Math.max(-ANCHOR_STEP, Math.min(ANCHOR_STEP, 2 * step));
            }
            if (Math.abs(bf) >= ANCHOR_TOL) {
                if (Double.isNaN(lo) || Double.isNaN(hi)) return 0;
                // the secant kept inside the bracket (Illinois: an end that stays twice running has its value halved), a bisection where the low end is
                // the floor reading
                int kept = 0;
                while (reads < ANCHOR_READS) {
                    boolean secant = flo > ANCHOR_LOW + 10;
                    double xn = secant ? hi - fhi * (hi - lo) / (fhi - flo) : .5 * (lo + hi);
                    if (!(xn > lo && xn < hi)) xn = .5 * (lo + hi);
                    if (xn == lo || xn == hi) break;
                    double fn = off(t, slice, xn, p, target, legs);
                    reads++;
                    if (Double.isNaN(fn)) break;
                    fn = Math.max(fn, ANCHOR_LOW);
                    if (Math.abs(fn) < Math.abs(bf)) {
                        bx = xn;
                        bf = fn;
                    }
                    if (fn > 0) {
                        hi = xn;
                        fhi = fn;
                        if (kept == -1 && secant) flo *= .5;
                        kept = -1;
                    } else {
                        lo = xn;
                        flo = fn;
                        if (kept == 1) fhi *= .5;
                        kept = 1;
                    }
                    if (Math.abs(fn) < ANCHOR_TOL) break;
                }
            }
            if (bx == 0) return 0;
            double k = exp(bx);
            for (int i : t.makers) slice[i] *= k;
            lam[lamAt] *= exp(-(SUPPLY_ELASTICITY + DEMAND_ELASTICITY) * bx);
            return bx;
        }

        /* ----- the hold (MA2; docs/studies/manufacturing-margin.md 7.3) ----- */

        /**
         * A good's band at a site with nothing traded over the band the calibration left it (the literals, at the reference), as the anchor reads it:
         * a two-sided good's geometric middle, a one-sided good's side, from the good's finished prices in flat (goods x nations). NaN where the good
         * has no scales or the band cannot be read there (a side not a number, or not above 0).
         */
        double siteRead(int gi, double[] flat, Legs legs) {
            Traded t = traded[gi];
            if (!(t.sigma > 0) || !(t.phi > 0)) return Double.NaN;
            double f = off(t, Arrays.copyOfRange(flat, gi * n, (gi + 1) * n), 0, new double[n], 1, legs);
            return Double.isFinite(f) ? exp(f) : Double.NaN;
        }

        /**
         * What the chain makes of a made good's band at a site: each input's siteRead there by its share, plus its own part times the level its own
         * part follows (ownLevel, the year's) over the level the literals stand on. NaN where an input's band cannot be read there.
         */
        double chainRead(int gi, double[] flat, double ownLevel, Legs legs) {
            double r = 0;
            for (int k = 0; k < chain.parent[gi].length; k++) {
                double b = siteRead(chain.parent[gi][k], flat, legs);
                if (Double.isNaN(b)) return Double.NaN;
                r += chain.share[gi][k] * b;
            }
            return r + chain.own[gi] * ownLevel / refLevel[ownLevelGood(gi)];
        }

        /**
         * MA2's hold of a held good in the city's view (WorldMarket.hold): its makers' prices in slice moved as one by the anchor's root-find on the
         * city's own legs until its band there is chainRead's, its inputs read from flat (the city's view, a held input as held). No supply scale moves
         * (the root-find moves a throwaway one). Returns the move, 0 where there is none (anchorTo's cases), NaN where the chain cannot be read at the
         * site; either way slice is left as it came.
         */
        double hold(int gi, double[] slice, double[] flat, double ownLevel, Legs legs) {
            if (refLevel == null) return Double.NaN;
            double r = chainRead(gi, flat, ownLevel, legs);
            if (!(r > 0) || !Double.isFinite(r)) return Double.NaN;
            return anchorTo(gi, slice, new double[1], 0, r, 0, legs);
        }

        private static double median(List<Double> values) {
            List<Double> sorted = new ArrayList<>(values);
            sorted.sort(null);
            int m = sorted.size();
            return m % 2 == 1 ? sorted.get(m / 2) : .5 * (sorted.get(m / 2 - 1) + sorted.get(m / 2));
        }
    }

    /** Draws a stand-in's nation (Nations.scramble's "what"). */
    private static final long STAND_IN = 0x57A4D1;

    /* =====================================================================
       THE YEAR'S INPUTS - growth and the price path, from the nations
       ===================================================================== */

    /** Each nation's output in a year over its output in the base year; 1 where either is no number above 0. */
    static double[] growth(Nations nations, int year, int baseYear, int n) {
        double[] g = new double[n];
        for (int i = 0; i < n; i++) {
            double o = nations.year(i + 1, year).output(), b = nations.year(i + 1, baseYear).output();
            g[i] = o > 0 && b > 0 && Double.isFinite(o) && Double.isFinite(b) ? o / b : 1;
        }
        return g;
    }

    /** For each modelled good, its number in the nations' price layer (1-based), 0 where it has none. */
    static int[] priceIndices(Nations nations, Traded[] traded) {
        int[] idx = new int[traded.length];
        for (int gi = 0; gi < traded.length; gi++) {
            for (int g = 1; g <= nations.goodCount(); g++) {
                if (nations.goodKey(g).equals(traded[gi].key)) {
                    idx[gi] = g;
                    break;
                }
            }
        }
        return idx;
    }

    /** The mean mill price's target in a year over the base year's: the good's real price path, 1 where it has none. */
    static double level(Nations nations, int priceIdx, int year, int baseYear) {
        if (priceIdx <= 0) return 1;
        double now = nations.goodPrice(priceIdx, year), then = nations.goodPrice(priceIdx, baseYear);
        double t = now / then;
        return t > 0 && Double.isFinite(t) ? t : 1;
    }

    /* =====================================================================
       THE SOLVE - one good's January, the nations alone
       ===================================================================== */

    /** One solve's scratch, sized for n nations: reused across goods, never kept. */
    static final class Work {
        final double[] u, a, phi, h, x, g, lnMake, clearing;
        final boolean[] spendingFloor;
        final Accel accel;
        /** The plain step from the last pass whose error was a number, and whether there is one: what the guard puts back (see solve). */
        double[] good;
        boolean have;
        /** The worst clearing error and the level error at the last pass, for the log. */
        double worst, levelError;

        Work(int n) {
            u = new double[n];
            a = new double[n];
            phi = new double[n];
            h = new double[n];
            lnMake = new double[n];
            clearing = new double[n];
            spendingFloor = new boolean[n];
            x = new double[n + 1];
            g = new double[n + 1];
            accel = new Accel(n + 1);
        }
    }

    /**
     * One good's solve, in place: phat[0..n) is each nation's mill price over the base year's and lam[lamAt] the world's supply scale, both the start
     * and the answer. The unknowns are the makers' p-hat and lambda. With a = p-hat^-eps, a buyer's index change is Phi_j = sum_i pi_ij a_i, its
     * spending over the index (h_j) is gHat_j Phi_j^-kappa with kappa = (eps + 1 - ED) / eps, a maker's sales are a_i sum_j x_ij h_j and its supply
     * make_i gHat_i lambda p-hat_i^(1 + ES); the answer has every maker's sales within tol of its supply and, with pin, the mean mill price within tol
     * of level, lambda carrying the level (a dearer world supplies less).
     *
     * THE ITERATION. A pass takes the prices as they stand, works out every buyer's index and every maker's imbalance, and moves each maker's log price
     * by the Newton step that clears its own sales with the others' sales held - the step knows the maker's own pair, whose share of its own market's
     * index its price moves - and lambda by (index / level)^(ES + ED). That map closes only about a tenth of the distance a pass (the makers sell the
     * same tonnes to the same buyers, so a price moves what the others would have), and WN0 found plain Sinkhorn needs hundreds to thousands of sweeps
     * on this file; Anderson's acceleration (Accel) over the vector of log prices and lambda brings it to ten or so. The answer is whatever state the
     * last pass started from, so what is judged is the state returned.
     *
     * With pin false (the check's re-solve) lambda stays and the level is free; carve (nullable) is the share of each buyer's base demand the city has
     * taken, which leaves the nations' spending P-hat (gHat P-hat^-ED - carve). Returns the passes; the last errors are left in work.
     */
    static int solve(Traded t, double[] gHat, double[] carve, boolean pin, double level, double tol,
                     double[] phat, double[] lam, int lamAt, Work work) {
        return solve(t, gHat, null, carve, pin, level, tol, phat, lam, lamAt, work);
    }

    /**
     * The same solve with each maker's supply growth given apart from its nation's output (supplyGrowth, nullable: null is gHat, the nation's output
     * over the base year's; demand reads gHat either way). A made good's makers supply what they sell at the chained price (CU2), a scale a maker.
     *
     * THE GUARD. Anderson's acceleration can throw an iterate out of the numbers, and every pass after it is not a number either: before the guard the
     * solve ran to its sweeps and the next January started from the same prices (on drawn worlds 9 and 10 crude's solve left the numbers in 2165 and
     * 2191 and never came back; spec-world-prices 3.7). A pass whose size is not finite puts back the plain step from the last pass whose size was
     * (or the base year's prices and scale, log 0, if none), resets the acceleration and counts as a sweep; guards() counts them for the process.
     * With physical city deliveries and fixed supply scale, a buyer near its spending floor can couple the makers too tightly for own-price steps.
     * That rollback first tries one residual-decreasing coupled step from the previous evaluated state, inside the same sweep budget.
     */
    static int solve(Traded t, double[] gHat, double[] supplyGrowth, double[] carve, boolean pin, double level, double tol,
                     double[] phat, double[] lam, int lamAt, Work work) {
        final double eps = t.eps, kap = (eps + 1 - DEMAND_ELASTICITY) / eps, rho = 1 + 1 / eps, coef = eps + 1 + SUPPLY_ELASTICITY;
        final double levelPower = SUPPLY_ELASTICITY + DEMAND_ELASTICITY;
        final int[] makers = t.makers, users = t.users;
        final int mk = makers.length, dim = mk + (pin ? 1 : 0);
        final double[] u = work.u, a = work.a, phi = work.phi, h = work.h, x = work.x, g = work.g, lnMake = work.lnMake;
        final boolean physicalCarve = carve != null && t.sellerValues;
        boolean positiveCarve = false;
        if (physicalCarve && !pin) for (double c : carve) if (c > 0) { positiveCarve = true; break; }
        final double[] previousEvaluated = positiveCarve ? new double[mk] : null;
        boolean havePreviousEvaluated = false;
        NativeRepair repair = null;
        boolean persistentRepair = false;
        final double[] before = physicalCarve ? new double[t.n] : null, removed = physicalCarve ? new double[t.n] : null,
                received = physicalCarve ? new double[t.n] : null;
        final double fHigh = Math.log1p(tol), fLow = Math.log1p(-tol);
        Arrays.fill(a, 0);
        Arrays.fill(h, 0);
        Arrays.fill(phi, 0);
        for (int k = 0; k < mk; k++) {
            x[k] = log(phat[makers[k]]);
            lnMake[k] = log(t.make[makers[k]] * (supplyGrowth == null ? gHat[makers[k]] : supplyGrowth[makers[k]]));
        }
        final double fixedLnLambda = log(lam[lamAt]);
        if (pin) x[mk] = fixedLnLambda;
        work.accel.reset();
        work.have = false;
        int pass = 0;
        double lastWorst = Double.POSITIVE_INFINITY;
        while (true) {
            // the state the vector x says: prices, the index each buyer faces and its spending over it
            double lnLambda = pin ? x[mk] : fixedLnLambda, idx = 0;
            for (int k = 0; k < mk; k++) {
                int i = makers[k];
                u[i] = x[k];
                a[i] = exp(-eps * u[i]);
                phat[i] = exp(u[i]);
                idx += t.w[i] * phat[i];
            }
            for (int j : users) {
                double s = t.ownPi[j] * a[j];
                for (int q = t.bStart[j]; q < t.bStart[j + 1]; q++) s += t.bPi[q] * a[t.bMaker[q]];
                phi[j] = s;
                double lp = log(s);
                double e1 = gHat[j] * exp(-kap * lp);
                double c = carve == null ? 0 : carve[j];
                // WD1's tonnes are received physical goods, not a buyer's CES composite: remove the delivered
                // tonnes from bilateral receipts at this iterate's seller prices, keeping the monetary kernel intact.
                double receipts = physicalCarve ? t.received(j, a, phat, 0) : 0;
                double removal = c > 0 ? t.sellerValues ? c * t.d0[j] / receipts : c * exp(-rho * lp) : 0;
                h[j] = c > 0 ? Math.max(e1 - removal, RESOLVE_FLOOR * e1) : e1;
                work.spendingFloor[j] = c > 0 && e1 - removal <= RESOLVE_FLOOR * e1;
                if (physicalCarve) { before[j] = e1; removed[j] = removal; received[j] = receipts; }
            }
            // every maker's sales over its supply (in logs), the others' sales held, and the step that clears it
            double fMax = Double.NEGATIVE_INFINITY, fMin = Double.POSITIVE_INFINITY;
            for (int k = 0; k < mk; k++) {
                int i = makers[k];
                double rr = 0;
                for (int q = t.sStart[i]; q < t.sStart[i + 1]; q++) rr += t.sX[q] * h[t.sBuyer[q]];
                double own = t.ownX[i] * h[i], tot = rr + own;
                double f0 = log(tot) - lnMake[k] - lnLambda - coef * u[i];
                work.clearing[i] = f0;
                fMax = Math.max(fMax, f0);
                fMin = Math.min(fMin, f0);
                // Newton on the maker's own log price: sales over supply falls with it by coef, less the part of its own sales that its own price lifts
                // through the index of its own market (the own pair's share of Phi, kappa eps times the share of its sales at home)
                double df = -coef;
                if (physicalCarve) df = physicalDiagonal(t, i, phat, a, phi, h, before, removed, received);
                else if (t.ownPi[i] > 0) df += kap * eps * (own / tot) * (t.ownPi[i] * a[i] / phi[i]);
                if (!(df < -1e-3)) df = -coef;
                double un = u[i] - Math.max(-MAX_STEP, Math.min(MAX_STEP, f0 / df));
                g[k] = un;
            }
            double worst = Math.max(Math.expm1(fMax), -Math.expm1(fMin));
            double levelError = pin ? Math.abs(idx / level - 1) : 0;
            if (pin) g[mk] = x[mk] + levelPower * log(idx / level);
            work.worst = worst;
            work.levelError = levelError;
            if (fMax <= fHigh && fMin >= fLow && levelError <= tol) break;
            if (pass >= SOLVE_MAX_PASSES) {
                System.out.println("WorldMarket: " + t.key + " stopped at " + SOLVE_MAX_PASSES + " sweeps, clearing error " + worst + ", level error " + levelError);
                break;
            }
            // A negative log residual can grow without bound while its relative error rounds to one.
            // Use its log magnitude when physical delivery approaches a buyer's remaining demand.
            double size = physicalCarve ? Math.max(Math.max(Math.abs(fMax), Math.abs(fMin)), levelError) : Math.max(worst, levelError);
            if (!Double.isFinite(size) || positiveCarve && havePreviousEvaluated && size >= lastWorst
                    || physicalCarve && work.have && size > ACCEL_BACK * lastWorst) {
                if (positiveCarve && havePreviousEvaluated) {
                    if (repair == null) repair = new NativeRepair(t, gHat, supplyGrowth, lam[lamAt], phat);
                    double[] next = repair.step(carve, previousEvaluated);
                    if (next != null) {
                        System.arraycopy(next, 0, x, 0, mk);
                        work.have = false;
                        work.accel.reset();
                        lastWorst = Double.POSITIVE_INFINITY;
                        havePreviousEvaluated = false;
                        persistentRepair = true;
                        GUARDS.incrementAndGet();
                        pass++;
                        continue; // The original loop alone certifies convergence and fills every Work field.
                    }
                }
                if (work.have) System.arraycopy(work.good, 0, x, 0, dim);
                else Arrays.fill(x, 0, dim, 0);
                work.have = false;
                work.accel.reset();
                lastWorst = Double.POSITIVE_INFINITY;
                GUARDS.incrementAndGet();
                pass++;
                continue;
            }
            if (persistentRepair) {
                System.arraycopy(x, 0, previousEvaluated, 0, mk);
                double[] next = repair.step(carve, previousEvaluated);
                if (next != null) {
                    System.arraycopy(next, 0, x, 0, mk);
                    work.have = false;
                    work.accel.reset();
                    lastWorst = Double.POSITIVE_INFINITY;
                    havePreviousEvaluated = false;
                    pass++;
                    continue; // The original loop still certifies every native field and convergence.
                }
            }
            if (work.good == null || work.good.length < dim) work.good = new double[dim];
            System.arraycopy(g, 0, work.good, 0, dim);
            work.have = true;
            if (size > ACCEL_BACK * lastWorst) work.accel.reset();
            lastWorst = size;
            if (positiveCarve) { System.arraycopy(x, 0, previousEvaluated, 0, mk); havePreviousEvaluated = true; }
            work.accel.mix(x, g, dim);
            pass++;
        }
        if (pin) lam[lamAt] = exp(x[mk]);
        return pass;
    }

    /** One coupled correction of the existing fixed-scale physical equations; never a completed price by itself. */
    private static final class NativeRepair {
        final Traded t;
        final int n, k;
        final double[] growth, supplyGrowth, template;
        final double lambda;
        final int[] makerAt;
        final double[][] pair;
        final int[][] pairUsers;

        NativeRepair(Traded t, double[] growth, double[] supplyGrowth, double lambda, double[] initial) {
            this.t = t; this.growth = growth; this.supplyGrowth = supplyGrowth; this.lambda = lambda;
            template = initial.clone(); n = t.n; k = t.makers.length;
            makerAt = new int[n]; Arrays.fill(makerAt, -1);
            for (int c = 0; c < k; c++) makerAt[t.makers[c]] = c;
            pair = new double[n][k];
            for (int j : t.users) {
                if (t.ownX[j] > 0) pair[j][makerAt[j]] = t.ownX[j];
                for (int z = t.bStart[j]; z < t.bStart[j + 1]; z++) pair[j][makerAt[t.bMaker[z]]] += t.bX[z];
            }
            // Preserve the dense Jacobian's buyer summation order while skipping zero coefficients.
            pairUsers = new int[k][];
            for (int r = 0; r < k; r++) {
                int count = 0; for (int j : t.users) if (pair[j][r] != 0) count++;
                pairUsers[r] = new int[count]; int at = 0;
                for (int j : t.users) if (pair[j][r] != 0) pairUsers[r][at++] = j;
            }
        }

        private record Equations(double[] f, double[][] jacobian, double merit) { }

        Equations equations(double[] carve, double[] u, boolean jacobian) {
            double eps = t.eps, e = eps + 1, demandPower = e - DEMAND_ELASTICITY, coefficient = e + SUPPLY_ELASTICITY;
            double[] ph = template.clone(), a = new double[n], h = new double[n];
            double[][] dh = jacobian ? new double[n][k] : null;
            for (int c = 0; c < k; c++) { int i = t.makers[c]; ph[i] = exp(u[c]); a[i] = exp(-eps * u[c]); }
            for (int j : t.users) {
                double ces = t.ownPi[j] * a[j];
                for (int z = t.bStart[j]; z < t.bStart[j + 1]; z++) ces += t.bPi[z] * a[t.bMaker[z]];
                double before = growth[j] * exp(-(demandPower / eps) * log(ces));
                double receipts = t.received(j, a, ph, 0), removed = carve[j] > 0 ? carve[j] * t.d0[j] / receipts : 0;
                double limit = RESOLVE_FLOOR * before;
                boolean floor = carve[j] > 0 && before - removed <= limit;
                h[j] = carve[j] > 0 ? Math.max(before - removed, limit) : before;
                if (jacobian) {
                    double[] monetary = new double[k];
                    if (t.ownPi[j] > 0) monetary[makerAt[j]] = t.ownPi[j] * a[j] / ces;
                    for (int z = t.bStart[j]; z < t.bStart[j + 1]; z++) monetary[makerAt[t.bMaker[z]]] += t.bPi[z] * a[t.bMaker[z]] / ces;
                    for (int c = 0; c < k; c++) {
                        int i = t.makers[c]; double physical = pair[j][c] * a[i] * 1000 / (t.v[i] * ph[i]) / receipts;
                        dh[j][c] = floor ? demandPower * monetary[c] * h[j] : demandPower * monetary[c] * before - e * physical * removed;
                    }
                }
            }
            double[] f = new double[k]; double[][] matrix = jacobian ? new double[k][k] : null; double merit = 0;
            for (int r = 0; r < k; r++) {
                int i = t.makers[r]; double foreign = 0;
                for (int z = t.sStart[i]; z < t.sStart[i + 1]; z++) foreign += t.sX[z] * h[t.sBuyer[z]];
                double total = foreign + t.ownX[i] * h[i];
                f[r] = log(total) - log(t.make[i] * (supplyGrowth == null ? growth[i] : supplyGrowth[i])) - log(lambda) - coefficient * u[r];
                merit = Math.max(merit, Math.abs(f[r]));
                if (jacobian) for (int c = 0; c < k; c++) {
                    double d = 0; for (int j : pairUsers[r]) d += pair[j][r] * dh[j][c];
                    matrix[r][c] = d / total - (r == c ? coefficient : 0);
                }
            }
            return new Equations(f, matrix, merit);
        }

        /** Singular or nonfinite directions leave the existing rollback/failure law in charge. */
        static double[] direction(Equations equations) {
            int k = equations.f.length; double[][] a = new double[k][k + 1];
            for (int r = 0; r < k; r++) { System.arraycopy(equations.jacobian[r], 0, a[r], 0, k); a[r][k] = -equations.f[r]; }
            for (int c = 0; c < k; c++) {
                int pivot = c; for (int r = c + 1; r < k; r++) if (Math.abs(a[r][c]) > Math.abs(a[pivot][c])) pivot = r;
                double[] swap = a[c]; a[c] = a[pivot]; a[pivot] = swap;
                if (!Double.isFinite(a[c][c]) || a[c][c] == 0) return null;
                for (int r = c + 1; r < k; r++) { double ratio = a[r][c] / a[c][c]; for (int z = c; z <= k; z++) a[r][z] -= ratio * a[c][z]; }
            }
            double[] delta = new double[k];
            for (int r = k - 1; r >= 0; r--) {
                double v = a[r][k]; for (int c = r + 1; c < k; c++) v -= a[r][c] * delta[c];
                delta[r] = v / a[r][r]; if (!Double.isFinite(delta[r])) return null;
            }
            return delta;
        }

        double[] step(double[] carve, double[] evaluated) {
            Equations before = equations(carve, evaluated, true);
            if (!Double.isFinite(before.merit)) return null;
            double[] delta = direction(before); if (delta == null) return null;
            double maximum = 0; for (double v : delta) maximum = Math.max(maximum, Math.abs(v));
            double scale = maximum > MAX_STEP ? MAX_STEP / maximum : 1;
            for (double fraction = 1; fraction >= SALE_MIN_STAGE; fraction *= .5) {
                double[] next = evaluated.clone(); for (int c = 0; c < next.length; c++) next[c] += fraction * scale * delta[c];
                Equations after = equations(carve, next, false);
                if (Double.isFinite(after.merit) && after.merit < before.merit) return next;
            }
            return null;
        }
    }

    /** Derivative of a maker's log clearing residual with respect to its log price, including every physically carved buyer. */
    static double physicalDiagonal(Traded t, int i, double[] phat, double[] a, double[] phi, double[] h,
                                   double[] before, double[] removed, double[] received) {
        double total = 0, change = 0, price = t.v[i] * phat[i];
        for (int q = t.sStart[i] - 1; q < t.sStart[i + 1]; q++) {
            boolean home = q < t.sStart[i]; int j = home ? i : t.sBuyer[q];
            double pair = home ? t.ownX[i] : t.sX[q];
            if (!(pair > 0)) continue;
            double monetaryShare = pair / t.use[j] * a[i] / phi[j];
            double physicalShare = pair * a[i] * 1000 / (price * received[j]);
            double dh = h[j] <= RESOLVE_FLOOR * before[j]
                    ? (t.eps + 1 - DEMAND_ELASTICITY) * monetaryShare * h[j]
                    : (t.eps + 1 - DEMAND_ELASTICITY) * monetaryShare * before[j] - (t.eps + 1) * physicalShare * removed[j];
            total += pair * h[j]; change += pair * dh;
        }
        return -(t.eps + 1 + SUPPLY_ELASTICITY) + change / total;
    }

    /** How many passes the solve's guard has put back, this process (see solve): 0 on a solve that never left the numbers. */
    static final java.util.concurrent.atomic.AtomicLong GUARDS = new java.util.concurrent.atomic.AtomicLong();

    /** How many times the solve's guard has put an iterate back in this process. */
    static long guards() { return GUARDS.get(); }

    /**
     * Anderson acceleration of a fixed-point iteration x -> g(x): it keeps the last few steps and moves x to the point their linear model says has no
     * residual (the least-squares combination of the last differences), which turns a map that closes a tenth of its distance a pass into one that
     * closes most of it in a handful.
     */
    static final class Accel {
        final int m = ACCEL_MEMORY;
        final double[][] dF, dG;
        final double[] fPrev, gPrev, f, gamma, atb;
        final double[][] ata;
        int cols, next;
        boolean have;

        Accel(int maxDim) {
            dF = new double[m][maxDim];
            dG = new double[m][maxDim];
            fPrev = new double[maxDim];
            gPrev = new double[maxDim];
            f = new double[maxDim];
            gamma = new double[m];
            atb = new double[m];
            ata = new double[m][m];
        }

        void reset() {
            cols = 0;
            next = 0;
            have = false;
        }

        /** Replaces x with the next iterate, given g = G(x). */
        void mix(double[] x, double[] g, int dim) {
            for (int k = 0; k < dim; k++) f[k] = g[k] - x[k];
            if (m > 0 && have) {
                double[] cf = dF[next], cg = dG[next];
                for (int k = 0; k < dim; k++) {
                    cf[k] = f[k] - fPrev[k];
                    cg[k] = g[k] - gPrev[k];
                }
                next = (next + 1) % m;
                cols = Math.min(cols + 1, m);
            }
            System.arraycopy(f, 0, fPrev, 0, dim);
            System.arraycopy(g, 0, gPrev, 0, dim);
            have = true;
            if (cols == 0) {
                System.arraycopy(g, 0, x, 0, dim);
                return;
            }
            for (int p = 0; p < cols; p++) {
                for (int q = p; q < cols; q++) {
                    double s = 0;
                    for (int k = 0; k < dim; k++) s += dF[p][k] * dF[q][k];
                    ata[p][q] = ata[q][p] = s;
                }
                double s = 0;
                for (int k = 0; k < dim; k++) s += dF[p][k] * f[k];
                atb[p] = s;
            }
            double reg = 0;
            for (int p = 0; p < cols; p++) reg = Math.max(reg, ata[p][p]);
            reg *= 1e-10;
            for (int p = 0; p < cols; p++) ata[p][p] += reg;
            if (!cholesky(cols)) {
                reset();
                System.arraycopy(g, 0, x, 0, dim);
                return;
            }
            for (int k = 0; k < dim; k++) {
                double s = g[k];
                for (int p = 0; p < cols; p++) s -= gamma[p] * dG[p][k];
                x[k] = s;
            }
        }

        /** Solves ata gamma = atb for the first n unknowns by Cholesky; false if the matrix is not positive definite. */
        private boolean cholesky(int n) {
            for (int p = 0; p < n; p++) {
                for (int q = 0; q <= p; q++) {
                    double s = ata[p][q];
                    for (int k = 0; k < q; k++) s -= ata[p][k] * ata[q][k];
                    if (p == q) {
                        if (!(s > 0)) return false;
                        ata[p][p] = Math.sqrt(s);
                    } else {
                        ata[p][q] = s / ata[q][q];
                    }
                }
            }
            for (int p = 0; p < n; p++) {
                double s = atb[p];
                for (int k = 0; k < p; k++) s -= ata[p][k] * gamma[k];
                gamma[p] = s / ata[p][p];
            }
            for (int p = n - 1; p >= 0; p--) {
                double s = gamma[p];
                for (int k = p + 1; k < n; k++) s -= ata[k][p] * gamma[k];
                gamma[p] = s / ata[p][p];
            }
            return true;
        }
    }

    /* =====================================================================
       THE MARKET - one city's site, solved year and band
       ===================================================================== */

    /** A solved year kept for the next city on the same world: the answer and how many sweeps each good took. */
    private record Solved(double[] prices, double[] scales, int[] passes) { }

    /** What a solve is a function of: the file, the path and seed, the year, and the state it started from (its year and a fingerprint of its bits; -1 and 0 for cold). */
    private record SolveKey(Base base, Nations.Path path, long seed, int year, int warmYear, long start) { }

    private static final Map<SolveKey, Solved> SOLVES = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<SolveKey, Solved> eldest) { return size() > SOLVES_KEPT; }
    };

    /**
     * A water-filling with caps: sinks sorted by netback, best first, each with a slope (tonnes a year per US$ a tonne its netback may fall) and a cap
     * (the most tonnes a year it takes). At a level lam sink k takes min(cap, slope (net - lam)+), and the level for x tonnes is the lam at which the
     * sinks together take x. The total is piecewise linear in lam, bending where a sink joins (lam = its netback) and where it fills (lam = its netback
     * less cap over slope), so those events are sorted once and the level for any x is a binary search and a division. Past every cap the level is
     * -infinity. The purchase side uses it with the landed costs negated.
     */
    static final class Levels {
        final int len;
        final double[] net, slope, cap;
        private final int[] joinEvent;
        private final double[] evLam, evT, evSm, evSmn, evSc;

        Levels(double[] net, double[] slope, double[] cap, int len) {
            this.len = len;
            this.net = net;
            this.slope = slope;
            this.cap = cap;
            joinEvent = new int[len];
            int events = 2 * len;
            evLam = new double[events];
            evT = new double[events];
            evSm = new double[events];
            evSmn = new double[events];
            evSc = new double[events];
            double[] key = new double[events];
            int[] order = new int[events];
            for (int k = 0; k < len; k++) {
                key[k] = net[k];
                key[len + k] = net[k] - cap[k] / slope[k];
            }
            for (int e = 0; e < events; e++) order[e] = e;
            sortBy(order, events, key, true);
            double sm = 0, smn = 0, sc = 0, total = 0;
            for (int e = 0; e < events; e++) {
                int id = order[e], k = id < len ? id : id - len;
                total = Math.max(total, smn - sm * key[id] + sc);
                if (id < len) {
                    sm += slope[k];
                    smn += slope[k] * net[k];
                    joinEvent[k] = e;
                } else {
                    sm -= slope[k];
                    smn -= slope[k] * net[k];
                    sc += cap[k];
                }
                evLam[e] = key[id];
                evT[e] = total;
                evSm[e] = sm;
                evSmn[e] = smn;
                evSc[e] = sc;
            }
        }

        /** The most the sinks take together, tonnes a year. */
        double capacity() { return len == 0 ? 0 : evT[evT.length - 1]; }

        /** The level at which the sinks take x tonnes a year: the best netback for 0, -infinity past the caps. */
        double level(double x) {
            if (len == 0) return Double.NaN;
            if (!(x > 0)) return evLam[0];
            int lo = 0, hi = evT.length - 1;
            if (x > evT[hi]) return Double.NEGATIVE_INFINITY;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (evT[mid] >= x) hi = mid; else lo = mid + 1;
            }
            double sm = evSm[lo - 1];
            double lam = sm > 0 ? (evSmn[lo - 1] + evSc[lo - 1] - x) / sm : evLam[lo];
            return Math.min(evLam[lo - 1], Math.max(evLam[lo], lam));
        }

        /** What sink k takes at a level, tonnes a year. */
        double take(int k, double lam) {
            double v = slope[k] * (net[k] - lam);
            return v <= 0 ? 0 : Math.min(cap[k], v);
        }

        /** The tonnes a year at which sink k joins the fill. */
        double joinAt(int k) { return evT[joinEvent[k]]; }
    }


    /** Analytic capped January sinks; true flats share their event's jump in proportion to capacity. */
    static final class StaticFill {
        final int len;
        final double[] net, slope, cap, fall, events;
        final double total;
        StaticFill(double[] net, double[] slope, double[] cap, int len) {
            this.len=len; this.net=net.clone(); this.slope=slope.clone(); this.cap=cap.clone();
            fall=new double[len]; double sum=0;
            TreeSet<Double> levels=new TreeSet<>(Comparator.reverseOrder());
            for(int k=0;k<len;k++) {
                fall[k]=1/slope[k]; sum+=cap[k];
                if(!(fall[k]>=0&&Double.isFinite(fall[k])&&cap[k]>0&&Double.isFinite(net[k]))) throw new IllegalArgumentException("invalid sale sink");
                levels.add(net[k]); if(fall[k]>0) levels.add(net[k]-fall[k]*cap[k]);
            }
            total=sum; events=levels.stream().mapToDouble(Double::doubleValue).toArray();
        }
        double capacity() { return total; }
        /** Two-word affine arithmetic keeps a tiny order offset beside an absolute price. */
        private record Twice(double hi,double lo) {
            static Twice of(double x){return new Twice(x,0);}
            static Twice difference(double a,double b){return of(a).add(of(-b));}
            Twice add(Twice b){
                double sum=hi+b.hi,bb=sum-hi;
                double error=(hi-(sum-bb))+(b.hi-bb)+lo+b.lo;
                double result=sum+error;return new Twice(result,error-(result-sum));
            }
            Twice negate(){return new Twice(-hi,-lo);}
            Twice subtract(Twice b){return add(b.negate());}
            Twice multiply(double b){
                double product=hi*b,error=Math.fma(hi,b,-product)+lo*b;
                double result=product+error;return new Twice(result,error-(result-product));
            }
            Twice divide(Twice b){
                double first=hi/b.hi;
                Twice residue=subtract(b.multiply(first));
                return of(first).add(of((residue.hi+residue.lo)/b.hi));
            }
            double value(){return hi+lo;}
        }
        record Precise(double level,double[] orders,double[] quantities){}
        /** Same complete water fill, with one interior net as the affine origin. */
        Precise precise(double x){
            double[] coarse=at(x);int pivot=-1;
            for(int k=0;k<len;k++)if(coarse[k]>0&&coarse[k]<cap[k]&&(pivot<0||slope[k]>slope[pivot]))pivot=k;
            double[] orders=new double[len],q=new double[len];double level;
            if(pivot<0){
                // Preserve the existing right-limit event convention where no interior fixes a unique level.
                level=level(x);
                for(int k=0;k<len;k++)orders[k]=slope[k]*Math.max(0,net[k]-level);
                q=coarse;
            }else{
                Twice numerator=Twice.of(x),denominator=Twice.of(0);double anchor=net[pivot];
                for(int k=0;k<len;k++){
                    if(coarse[k]==cap[k])numerator=numerator.subtract(Twice.of(cap[k]));
                    else if(coarse[k]>0){
                        numerator=numerator.subtract(Twice.difference(net[k],anchor).multiply(slope[k]));
                        denominator=denominator.add(Twice.of(slope[k]));
                    }
                }
                Twice offset=numerator.divide(denominator);
                level=Twice.of(anchor).subtract(offset).value();
                for(int k=0;k<len;k++){
                    orders[k]=Math.max(0,Twice.difference(net[k],anchor).add(offset).multiply(slope[k]).value());
                    q[k]=Math.min(cap[k],orders[k]);
                }
            }
            return new Precise(level,orders,q);
        }
        double[] atPrice(double level) {
            double[] q=new double[len];
            for(int k=0;k<len;k++) q[k]=fall[k]==0 ? (net[k]>level?cap[k]:0)
                    : level>=net[k]?0:level<=net[k]-fall[k]*cap[k]?cap[k]:(net[k]-level)/fall[k];
            return q;
        }
        static double sum(double[] q) { double v=0; for(double x:q)v+=x; return v; }
        /** Compensated measurement keeps full-request mass independent of addition order. */
        static double accurateSum(double[] q) {
            double sum=0, correction=0;
            for(double value:q) {
                double next=sum+value;
                correction+=Math.abs(sum)>=Math.abs(value)?(sum-next)+value:(value-next)+sum;
                sum=next;
            }
            return sum+correction;
        }
        /** Rounding residue goes to an interior sink, never through a scale of the whole plan. */
        void repair(double[] q,double requested) {
            double left=requested-sum(q); if(left==0)return;
            int best=-1; double room=0;
            for(int k=0;k<len;k++) if(q[k]>0&&q[k]<cap[k]) {
                double r=left>0?cap[k]-q[k]:q[k];
                if(r>=Math.abs(left)&&r>room){best=k;room=r;}
            }
            if(best<0)throw new IllegalStateException("sale fill has no interior room for residue "+left);
            double other=0;for(int k=0;k<len;k++)if(k!=best)other+=q[k];
            double repaired=requested-other;
            if(repaired>0&&repaired<cap[best])q[best]=repaired;else q[best]+=left;
        }
        double[] at(double requested) {
            requested=Math.min(total,Math.max(0,requested));
            if(requested==0)return new double[len]; if(requested==total)return cap.clone();
            double previousAfter=0; double[] previous=new double[len];
            for(double level:events) {
                double[] q=atPrice(level); double base=sum(q),jump=0;
                for(int k=0;k<len;k++)if(fall[k]==0&&net[k]==level)jump+=cap[k];
                if(requested<=base) {
                    if(requested!=base) {
                        double fraction=(requested-previousAfter)/(base-previousAfter), remaining=(base-requested)/(base-previousAfter);
                        for(int k=0;k<len;k++) {
                            double high=q[k];
                            q[k]=fraction<=.5?previous[k]+fraction*(high-previous[k]):high-remaining*(high-previous[k]);
                            if(q[k]==cap[k]&&previous[k]<cap[k]&&requested<base)q[k]=Math.nextDown(cap[k]);
                        }
                    }
                    repair(q,requested); return q;
                }
                if(requested<=base+jump) {
                    double fraction=(requested-base)/jump;
                    for(int k=0;k<len;k++)if(fall[k]==0&&net[k]==level) {
                        q[k]=requested==base+jump?cap[k]:fraction*cap[k];
                        if(q[k]==cap[k]&&requested<base+jump)q[k]=Math.nextDown(cap[k]);
                    }
                    repair(q,requested); return q;
                }
                for(int k=0;k<len;k++)if(fall[k]==0&&net[k]==level)q[k]=cap[k];
                previous=q; previousAfter=base+jump;
            }
            throw new IllegalStateException("unplaced sale "+requested);
        }
        /** Read the event bracket analytically, without inverting rounded allocations. */
        double level(double x) {
            if(len==0)return Double.NaN; if(x>total)return Double.NEGATIVE_INFINITY;
            if(x==total)return events[events.length-1]; if(!(x>0))return events[0];
            double previousAfter=0,previousLevel=events[0];
            for(double level:events) {
                double base=sum(atPrice(level)),jump=0;
                for(int k=0;k<len;k++)if(fall[k]==0&&net[k]==level)jump+=cap[k];
                if(x<base) {
                    double fraction=(x-previousAfter)/(base-previousAfter);
                    return Math.min(previousLevel,Math.max(level,previousLevel-fraction*(previousLevel-level)));
                }
                if(x<base+jump)return level;
                previousAfter=base+jump; previousLevel=level;
            }
            throw new IllegalStateException("unplaced sale level "+x);
        }
        double take(int k,double level) { return atPrice(level)[k]; }
        double joinAt(int k) { return sum(atPrice(net[k])); }
    }

    /** Read-only January native state. Every query starts from the same numerical zero. */
    private static final class SaleKernel {
        final Traded t;
        final double phi,lambda,world;
        final double[] growth,supplyGrowth,start,zero,p0,pJan,demand,power,fc,fp;
        SaleKernel(Traded t,double phi,double lambda,double[] growth,double[] supplyGrowth,double[] start,double[] pJan,Legs legs) {
            this.t=t;this.phi=phi;this.lambda=lambda;this.growth=growth.clone();
            this.supplyGrowth=supplyGrowth==null?null:supplyGrowth.clone();this.start=start.clone();this.pJan=pJan.clone();
            // Legs publishes this immutable pair table once; every good shares the same snapshot.
            fc=legs.fc().clone();fp=legs.fp(); zero=start.clone(); Work w=new Work(t.n);
            int passes=solve(t,this.growth,this.supplyGrowth,null,false,1,SALE_ZERO_TOL,zero,new double[]{lambda},0,w);
            if(passes>=SOLVE_MAX_PASSES||!(w.worst<=SALE_ZERO_TOL*1.0001))throw new IllegalStateException("sale numerical zero failed: "+t.good);
            p0=new double[t.n];power=new double[t.n];demand=new double[t.n];
            for(int i:t.makers){p0[i]=t.v[i]*zero[i];power[i]=StrictMath.pow(zero[i],-t.eps);}
            for(int j:t.users) {
                double composite=t.ownPi[j]*power[j];
                for(int k=t.bStart[j];k<t.bStart[j+1];k++)composite+=t.bPi[k]*power[t.bMaker[k]];
                double before=this.growth[j]*StrictMath.pow(composite,-(t.eps+1-DEMAND_ELASTICITY)/t.eps);
                demand[j]=t.received(j,power,zero,0)*before;
            }
            world=StaticFill.sum(demand);
        }
        double[] actualDemand(double[] ph){
            double[] p=new double[t.n],d=new double[t.n];for(int i:t.makers)p[i]=StrictMath.pow(ph[i],-t.eps);
            for(int j:t.users){
                double ces=t.ownPi[j]*p[j];for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*p[t.bMaker[z]];
                double before=growth[j]*StrictMath.pow(ces,-(t.eps+1-DEMAND_ELASTICITY)/t.eps);
                d[j]=t.received(j,p,ph,0)*before;
            }return d;
        }
        Physical physical(double[] q,double[] ph,double[] d){
            double[] p=new double[t.n],sales=new double[t.n],foreign=new double[t.n];for(int i:t.makers)p[i]=StrictMath.pow(ph[i],-t.eps);
            double maker=0,country=0,over=0;int rawOver=0,gameOver=0,floors=0;
            for(int j:t.users){
                double ces=t.ownPi[j]*p[j],receipts=0;
                if(t.ownX[j]>0)receipts=t.ownX[j]*p[j]*1000/(t.v[j]*ph[j]);
                for(int z=t.bStart[j];z<t.bStart[j+1];z++){int i=t.bMaker[z];ces+=t.bPi[z]*p[i];receipts+=t.bX[z]*p[i]*1000/(t.v[i]*ph[i]);}
                double before=growth[j]*StrictMath.pow(ces,-(t.eps+1-DEMAND_ELASTICITY)/t.eps);
                double remaining=before-q[j]/receipts,h=Math.max(remaining,RESOLVE_FLOOR*before);
                if(q[j]>0&&remaining<=RESOLVE_FLOOR*before)floors++;
                if(t.ownX[j]>0){double flow=t.ownX[j]*p[j]*1000/(t.v[j]*ph[j])*h;sales[j]+=flow;foreign[j]+=flow;}
                for(int z=t.bStart[j];z<t.bStart[j+1];z++){int i=t.bMaker[z];double flow=t.bX[z]*p[i]*1000/(t.v[i]*ph[i])*h;sales[i]+=flow;foreign[j]+=flow;}
                country=Math.max(country,Math.abs((foreign[j]+q[j])/d[j]-1));
                if(q[j]>d[j]){rawOver++;over=Math.max(over,q[j]-d[j]);}
                if(q[j]*t.unitsPerTonne/12>d[j]*t.unitsPerTonne/12)gameOver++;
            }
            for(int i:t.makers){double supply=t.make[i]*(supplyGrowth==null?growth[i]:supplyGrowth[i])*lambda*1000/t.v[i]*StrictMath.pow(ph[i],SUPPLY_ELASTICITY);maker=Math.max(maker,Math.abs(sales[i]/supply-1));}
            return new Physical(maker,country,rawOver,gameOver,over,floors,foreign);
        }
        private record Physical(double maker,double country,int rawOver,int gameOver,double over,int floors,double[] foreign) { }
        private record PlanState(double[] q,double[] ph,double[] actual,int passes,double residual,Physical physical) { }

        /** One canonical full-quantity solve. Only this query owns its continuation states. */
        private final class Plan {
            final Fill f;
            final int[] buyers;
            final double[] net,mu,gap;
            final double top;
            double[][] pair;
            int attempts;
            final ArrayList<Eval> queryStates=new ArrayList<>();
            Plan(Fill f) {
                this.f=f;buyers=f.sBuyer;net=f.sell.net;mu=f.sell.slope;
                double high=Double.NEGATIVE_INFINITY;
                for(int k=0;k<buyers.length;k++) {
                    need(mu[k]>0&&Double.isFinite(mu[k]),"invalid physical buyer slope");
                    high=Math.max(high,net[k]);
                }
                top=high;gap=new double[buyers.length];
                for(int k=0;k<gap.length;k++)gap[k]=top-net[k];
            }
            void need(boolean valid,String reason) {
                if(!valid)throw new IllegalStateException("sale plan "+t.good+": "+reason);
            }
            void ensurePairs() {
                if(pair!=null)return;
                pair=new double[t.n][t.makers.length];int[] at=new int[t.n];Arrays.fill(at,-1);
                for(int a=0;a<t.makers.length;a++)at[t.makers[a]]=a;
                for(int j:t.users) {
                    if(at[j]>=0)pair[j][at[j]]=t.ownX[j];
                    for(int z=t.bStart[j];z<t.bStart[j+1];z++)pair[j][at[t.bMaker[z]]]+=t.bX[z];
                }
            }
            double[] available(double[] actual) {
                double[] c=new double[buyers.length];
                for(int k=0;k<c.length;k++)c[k]=availableCapacity(actual[buyers[k]]);
                return c;
            }
            double[] plan(double x,double[] caps) {
                StaticFill water=new StaticFill(net,mu,caps,buyers.length);
                need(x<=water.capacity(),"full request exceeds physical capacity");
                double[] compact=water.at(x),q=new double[t.n];
                for(int k=0;k<compact.length;k++)q[buyers[k]]=compact[k];
                need(Math.abs(StaticFill.sum(q)-x)<=Math.max(8*Math.ulp(x),1e-13),"full request mass");
                return q;
            }
            /** Recompute the current-cap full request without the coarse fill's mass-repair roundoff. */
            double[] precisePlan(double x,double[] caps) {
                StaticFill water=new StaticFill(net,mu,caps,buyers.length);
                need(x<=water.capacity(),"full request exceeds physical capacity");
                double[] compact=water.precise(x).quantities(),q=new double[t.n];
                for(int k=0;k<compact.length;k++)q[buyers[k]]=compact[k];
                need(Math.abs(StaticFill.accurateSum(q)-x)<=Math.max(8*Math.ulp(x),1e-13),"full request mass");
                return q;
            }
            double[] potential(double h){
                need(h>=0&&Double.isFinite(h),"invalid scalar delta level");
                double[] p=new double[t.n];
                for(int k=0;k<gap.length;k++)p[buyers[k]]=mu[k]*Math.max(0,h-gap[k]);
                return p;
            }
            record Native(double[] ph,int passes,double residual,boolean converged){}
            Native trial(double[] orders,double[] seed,double tolerance){
                double[] check=orders.clone(),seedCheck=seed.clone(),ph=seed.clone(),carve=new double[t.n];
                for(int j:t.users)carve[j]=orders[j]/t.d0[j];
                Work w=new Work(t.n);
                int passes=solve(t,growth,supplyGrowth,carve,false,1,tolerance,ph,new double[]{lambda},0,w);

                boolean ok=passes<SOLVE_MAX_PASSES&&w.worst<=tolerance;
                for(int i:t.makers)ok&=ph[i]>0&&Double.isFinite(ph[i]);
                need(Arrays.equals(check,orders)&&Arrays.equals(seedCheck,seed),"native orders/seed mutated");
                return new Native(ph,passes,w.worst,ok);
            }
            Native nativeOrders(double[] p,double[] seed){
                return nativeAtTolerance(p,seed,SALE_FORECAST_TOL,"potentialForecast");
            }
            Native nativeAtTolerance(double[] p,double[] seed,double tolerance,String purpose){
                Native n=trial(p,seed,tolerance);if(n.converged)return n;
                double rho=0,step=.5;double[] accepted=zero.clone();Native last=null;
                for(int k=0;k<SALE_CONTINUATION_ATTEMPTS&&rho<1;k++){
                    double delta=Math.min(step,1-rho);if(delta<SALE_MIN_STAGE)break;
                    double to=rho+delta;double[] stage=p.clone();if(to!=1)for(int j:t.users)stage[j]*=to;
                    n=trial(stage,accepted,tolerance);
                    if(n.converged){rho=to;accepted=n.ph;last=n;step=delta*2;}else step=delta/2;
                }
                need(rho==1,"fixed-quantity native continuation failed; NO CANDIDATE PRICE");return last;
            }
            record Eval(double h,double quantity,double[] orders,PlanState state,double hError,int capCount){}
            boolean sameNativeEquations(Eval accepted,double[] orders){
                // At one fixed physical state, only changed orders already clipped by the native
                // spending floor can leave ALL native equations bit-identical. This is local to
                // one canonical scalar query and never carries a price between queries.
                double[] ph=accepted.state.ph(),power=new double[t.n];
                for(int i:t.makers)power[i]=StrictMath.exp(-t.eps*StrictMath.log(ph[i]));
                double kap=(t.eps+1-DEMAND_ELASTICITY)/t.eps;
                boolean changed=false;
                for(int j:t.users){
                    double ces=t.ownPi[j]*power[j];
                    for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*power[t.bMaker[z]];
                    double before=growth[j]*StrictMath.exp(-kap*StrictMath.log(ces));
                    double receipts=t.received(j,power,ph,0),floor=RESOLVE_FLOOR*before;
                    double oldC=accepted.orders[j]/t.d0[j],newC=orders[j]/t.d0[j];
                    double oldH=oldC>0?Math.max(before-oldC*t.d0[j]/receipts,floor):before;
                    double newH=newC>0?Math.max(before-newC*t.d0[j]/receipts,floor):before;
                    if(Double.doubleToLongBits(oldH)!=Double.doubleToLongBits(newH))return false;
                    if(Double.doubleToLongBits(accepted.orders[j])!=Double.doubleToLongBits(orders[j])){
                        changed=true;
                        if(oldC<=0||newC<=0||oldH!=floor||newH!=floor)return false;
                    }
                }
                return changed;
            }
            Eval evaluate(double h,double[] seed){
                need(++attempts<=SALE_PLAN_ATTEMPTS,"64 scalar evaluations exhausted incl bracketing; NO CANDIDATE PRICE");
                double[] orders=potential(h);Native n=null;
                for(int k=queryStates.size()-1;k>=0;k--){
                    Eval accepted=queryStates.get(k);
                    if(sameNativeEquations(accepted,orders)){
                        n=new Native(accepted.state.ph(),accepted.state.passes(),accepted.state.residual(),true);

                        break;
                    }
                }
                if(n==null)n=trial(orders,seed,SALE_FORECAST_TOL);
                if(!n.converged)return null;
                Eval e=delivered(h,orders,n);queryStates.add(e);return e;
            }
            Eval advance(Eval lower,double target){
                need(target>lower.h,"ascending scalar continuation must advance h");
                double h=target;
                for(;;){
                    Eval candidate=evaluate(h,lower.state.ph());
                    if(candidate!=null)return candidate;
                    double next=lower.h+(h-lower.h)*.5;
                    need(next>lower.h&&next<h,"scalar h continuation exhausted representable interval; NO CANDIDATE PRICE");
                    h=next;
                }
            }
            Eval delivered(double h,double[] orders,Native n){
                double[] d=actualDemand(n.ph),q=new double[t.n];int caps=0;
                // Relative spending-multiplier replay error at the 1ppm floor; distinct from quantity mass and physical guards.
                double maxH=0,eps=t.eps,kap=(eps+1-DEMAND_ELASTICITY)/eps;
                double[] power=new double[t.n];for(int i:t.makers)power[i]=StrictMath.pow(n.ph[i],-eps);
                for(int j:t.users){
                    double cap=availableCapacity(d[j]);q[j]=Math.min(orders[j],cap);if(orders[j]>=cap)caps++;
                    double ces=t.ownPi[j]*power[j];for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*power[t.bMaker[z]];
                    double B=growth[j]*StrictMath.exp(-kap*StrictMath.log(ces)),R=t.received(j,power,n.ph,0);
                    double oldH=Math.max(B-orders[j]/R,RESOLVE_FLOOR*B),actualH=Math.max(B-q[j]/R,RESOLVE_FLOOR*B);
                    maxH=Math.max(maxH,Math.abs(actualH-oldH)/Math.max(Double.MIN_NORMAL,oldH));
                    need(q[j]>=0&&q[j]<=cap&&q[j]<=d[j],"clipped delivery capacity violation");
                }
                Physical p=physical(q,n.ph,d);
                need(p.maker()<=RESOLVE_TOL&&p.country()<=RESOLVE_TOL,"clipped actual physical/mass failure; NO CANDIDATE PRICE");
                PlanState s=new PlanState(q,n.ph,d,n.passes,n.residual,p);
                Eval e=new Eval(h,StaticFill.sum(q),orders,s,maxH,caps);
                return e;
            }
            record Derivative(double Qprime,double minPivot,double[] du,boolean plateau){}
            Derivative derivative(Eval e){
                ensurePairs();
                int n=t.n,nk=t.makers.length;double eps=t.eps,E=eps+1,K=E-DEMAND_ELASTICITY;
                double[][] money=new double[n][nk],physical=new double[n][nk],dh=new double[n][nk];
                double[] H=new double[n],R=new double[n],B=new double[n],dp=new double[n];boolean[] floor=new boolean[n];
                for(int k=0;k<buyers.length;k++)if(e.h>=gap[k])dp[buyers[k]]=mu[k];
                // Each maker has the same price at every buyer in this evaluation.
                double[] makerPower=new double[nk];for(int a=0;a<nk;a++)makerPower[a]=StrictMath.pow(e.state.ph()[t.makers[a]],-eps);
                for(int j:t.users){
                    double ces=0;for(int a=0;a<nk;a++){int i=t.makers[a];double p=makerPower[a];money[j][a]=pair[j][a]/t.use[j]*p;physical[j][a]=pair[j][a]*p*1000/(t.v[i]*e.state.ph()[i]);ces+=money[j][a];R[j]+=physical[j][a];}
                    B[j]=growth[j]*StrictMath.pow(ces,-K/eps);double removed=e.orders[j]/R[j];
                    floor[j]=e.orders[j]>=availableCapacity(e.state.actual()[j]);
                    H[j]=floor[j]?RESOLVE_FLOOR*B[j]:B[j]-removed;
                    for(int a=0;a<nk;a++){money[j][a]/=ces;physical[j][a]/=R[j];dh[j][a]=floor[j]?K*money[j][a]*H[j]:K*money[j][a]*B[j]-E*physical[j][a]*removed;}
                }
                double[][] A=new double[nk][nk+1];
                for(int r=0;r<nk;r++){
                    double total=0,gq=0;for(int j:t.users){total+=pair[j][r]*H[j];if(!floor[j])gq-=pair[j][r]*dp[j]/R[j];}
                    // Keep each cell's original user-order sum while traversing contiguous rows.
                    double[] row=A[r];
                    for(int j:t.users){
                        double weight=pair[j][r];double[] dj=dh[j];
                        for(int a=0;a<nk;a++)row[a]+=weight*dj[a];
                    }
                    for(int a=0;a<nk;a++)row[a]=row[a]/total-(r==a?E+SUPPLY_ELASTICITY:0);
                    A[r][nk]=-gq/total;
                }
                double minPivot=Double.POSITIVE_INFINITY;
                for(int k=0;k<nk;k++){
                    int pivot=k;for(int r=k+1;r<nk;r++)if(Math.abs(A[r][k])>Math.abs(A[pivot][k]))pivot=r;
                    double[] temp=A[k];A[k]=A[pivot];A[pivot]=temp;double p=A[k][k];minPivot=Math.min(minPivot,Math.abs(p));
                    need(Math.abs(p)>1e-13,"singular native derivative; no local uniqueness");
                    for(int r=k+1;r<nk;r++){double a=A[r][k]/p;for(int c=k;c<=nk;c++)A[r][c]-=a*A[k][c];}
                }
                double[] du=new double[nk];for(int r=nk-1;r>=0;r--){double v=A[r][nk];for(int a=r+1;a<nk;a++)v-=A[r][a]*du[a];du[r]=v/A[r][r];}
                double Qp=0;for(int j:t.users){
                    if(!floor[j]){Qp+=dp[j];continue;}
                    double lnD=0;for(int a=0;a<nk;a++)lnD+=(K*money[j][a]-E*physical[j][a])*du[a];
                    Qp+=availableCapacity(e.state.actual()[j])*lnD;
                }
                boolean plateau=Qp==0;int positive=0,positiveFloor=0;
                if(plateau){
                    for(int j:t.users)if(e.orders[j]>0){positive++;if(floor[j]&&e.state.q()[j]==availableCapacity(e.state.actual()[j]))positiveFloor++;}
                    boolean zeroPriceDerivative=true;for(double v:du)zeroPriceDerivative&=v==0;
                    plateau=positive>0&&positive==positiveFloor&&zeroPriceDerivative&&e.state.residual()<=SALE_FORECAST_TOL&&e.state.physical().maker()<=RESOLVE_TOL&&e.state.physical().country()<=RESOLVE_TOL;
                }
                need(Double.isFinite(Qp)&&(Qp>0||plateau),"negative/unexplained-zero Qprime along canonical branch; STOP");
                return new Derivative(Qp,minPivot,du,plateau);
            }
            void countCertification(){
                need(++attempts<=SALE_PLAN_ATTEMPTS,"64 scalar evaluations exhausted including full-request certification; NO CANDIDATE PRICE");
            }
            double spendingReplay(double[] actualOrders,double[] potentialOrders,double[] ph){
                double[] power=new double[t.n];for(int i:t.makers)power[i]=StrictMath.pow(ph[i],-t.eps);
                double kap=(t.eps+1-DEMAND_ELASTICITY)/t.eps,error=0;
                for(int j:t.users){
                    double ces=t.ownPi[j]*power[j];for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*power[t.bMaker[z]];
                    double before=growth[j]*StrictMath.pow(ces,-kap),D=t.received(j,power,ph,0)*before;
                    double ah=before*Math.max(1-actualOrders[j]/D,RESOLVE_FLOOR);
                    double pp=before*Math.max(1-potentialOrders[j]/D,RESOLVE_FLOOR);
                    error=Math.max(error,Math.abs(ah-pp)/Math.max(Double.MIN_NORMAL,ah));
                }
                return error;
            }
            double seedNativeResidual(double[] q,double[] ph,boolean roundTrip){
                double[] a=new double[t.n],prices=ph.clone(),h=new double[t.n],u=new double[t.n];
                for(int i:t.makers){u[i]=StrictMath.log(ph[i]);if(roundTrip)prices[i]=StrictMath.exp(u[i]);a[i]=StrictMath.pow(prices[i],-t.eps);}
                double kap=(t.eps+1-DEMAND_ELASTICITY)/t.eps;
                for(int j:t.users){double ces=t.ownPi[j]*a[j];for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*a[t.bMaker[z]];double before=growth[j]*StrictMath.pow(ces,-kap),D=t.received(j,a,prices,0)*before;h[j]=q[j]==availableCapacity(D)?RESOLVE_FLOOR*before:before*Math.max(1-q[j]/D,RESOLVE_FLOOR);}
                double max=Double.NEGATIVE_INFINITY,min=Double.POSITIVE_INFINITY;
                for(int i:t.makers){double rr=0;for(int z=t.sStart[i];z<t.sStart[i+1];z++)rr+=t.sX[z]*h[t.sBuyer[z]];double tot=rr+t.ownX[i]*h[i];double f=StrictMath.log(tot)-StrictMath.log(t.make[i]*(supplyGrowth==null?growth[i]:supplyGrowth[i]))-StrictMath.log(lambda)-(t.eps+1+SUPPLY_ELASTICITY)*u[i];max=Math.max(max,f);min=Math.min(min,f);}
                return Math.max(Math.expm1(max),-Math.expm1(min));
            }
            private record FullData(double[] f,double[][] jacobian,double[] q,double[] potential) { }
            FullData fullSystem(double x,double[] u){
                int nk=t.makers.length;ensurePairs();
                double[] ph=zero.clone();for(int c=0;c<nk;c++)ph[t.makers[c]]=exp(u[c]);
                double[] actual=actualDemand(ph),caps=available(actual),q=new double[t.n],potential=new double[t.n];
                StaticFill water=new StaticFill(net,mu,caps,buyers.length);
                if(x>water.capacity())return null;
                StaticFill.Precise exact=water.precise(x);int[] mask=new int[t.n];double sumMu=0;
                for(int k=0;k<buyers.length;k++){
                    int j=buyers[k];q[j]=exact.quantities()[k];potential[j]=exact.orders()[k];
                    mask[j]=q[j]==0?0:q[j]==caps[k]?2:1;
                    if(mask[j]==1)sumMu+=mu[k];
                }
                if(sumMu==0)return null; // No interior defines a full-request Newton coordinate.
                double E=t.eps+1,K=E-DEMAND_ELASTICITY;
                double[] power=new double[t.n],B=new double[t.n],R=new double[t.n],H=new double[t.n];
                double[][] money=new double[t.n][nk],physicalShares=new double[t.n][nk],dLogD=new double[t.n][nk],dq=new double[t.n][nk],dh=new double[t.n][nk];
                for(int c=0;c<nk;c++)power[t.makers[c]]=StrictMath.pow(ph[t.makers[c]],-t.eps);
                for(int j:t.users){
                    double ces=t.ownPi[j]*power[j];for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*power[t.bMaker[z]];
                    B[j]=growth[j]*StrictMath.pow(ces,-K/t.eps);R[j]=t.received(j,power,ph,0);
                    // F and J share the exact active cap and the same B, R, D arithmetic.
                    H[j]=mask[j]==2?RESOLVE_FLOOR*B[j]:B[j]*(1-q[j]/actual[j]);
                    for(int c=0;c<nk;c++){
                        int i=t.makers[c];money[j][c]=pair[j][c]/t.use[j]*power[i]/ces;
                        physicalShares[j][c]=pair[j][c]*power[i]*1000/(t.v[i]*ph[i])/R[j];
                        dLogD[j][c]=K*money[j][c]-E*physicalShares[j][c];
                    }
                }
                double[] dLevel=new double[nk];
                for(int k=0;k<buyers.length;k++)if(mask[buyers[k]]==2){int j=buyers[k];for(int c=0;c<nk;c++){dq[j][c]=q[j]*dLogD[j][c];dLevel[c]+=dq[j][c];}}
                if(sumMu>0)for(int c=0;c<nk;c++)dLevel[c]/=sumMu;
                for(int k=0;k<buyers.length;k++)if(mask[buyers[k]]==1)for(int c=0;c<nk;c++)dq[buyers[k]][c]=-mu[k]*dLevel[c];
                for(int j:t.users){
                    double removed=B[j]*q[j]/actual[j];
                    for(int c=0;c<nk;c++)dh[j][c]=mask[j]==2?RESOLVE_FLOOR*K*money[j][c]*B[j]:K*money[j][c]*B[j]-E*physicalShares[j][c]*removed-dq[j][c]/R[j];
                }
                double[] residual=new double[nk];double[][] matrix=new double[nk][nk];
                for(int r=0;r<nk;r++){
                    int i=t.makers[r];double foreign=0;for(int z=t.sStart[i];z<t.sStart[i+1];z++)foreign+=t.sX[z]*H[t.sBuyer[z]];
                    double total=foreign+t.ownX[i]*H[i];
                    residual[r]=log(total)-log(t.make[i]*(supplyGrowth==null?growth[i]:supplyGrowth[i]))-log(lambda)-(E+SUPPLY_ELASTICITY)*u[r];
                    for(int c=0;c<nk;c++){double v=0;for(int j:t.users)v+=pair[j][r]*dh[j][c];matrix[r][c]=v/total-(r==c?E+SUPPLY_ELASTICITY:0);}
                }
                return new FullData(residual,matrix,q,potential);
            }
            private record Certificate(double[] ph,double[] q,double[] potential,double h,
                               double residual,double replay,
                               double merit,boolean geometry,boolean complete) { }
            Certificate certificate(double[] ph,double x,boolean precise){
                countCertification();
                for(int i:t.makers)if(!(ph[i]>0)||!Double.isFinite(ph[i]))return null;
                double[] actual=actualDemand(ph),caps=available(actual);
                for(int j:t.users)if(!(actual[j]>=0)||!Double.isFinite(actual[j]))return null;
                StaticFill planned=new StaticFill(net,mu,caps,buyers.length);
                if(x>planned.capacity())return null;
                double[] q,p;double h;
                if(!precise){q=plan(x,caps);h=top-planned.level(x);p=potential(h);}
                else{
                    StaticFill.Precise exact=planned.precise(x);q=new double[t.n];p=new double[t.n];
                    for(int k=0;k<buyers.length;k++){q[buyers[k]]=exact.quantities()[k];p[buyers[k]]=exact.orders()[k];}
                    h=top-exact.level();
                }
                double residual=seedNativeResidual(q,ph,false),replay=spendingReplay(q,p,ph),potentialResidual=seedNativeResidual(p,ph,false);
                Physical physical=physical(q,ph,actual);
                double merit=Math.max(Math.max(residual,physical.maker()),Math.max(physical.country(),Math.max(replay,potentialResidual)));
                boolean complete=residual<=RESOLVE_TOL&&physical.maker()<=RESOLVE_TOL&&physical.country()<=RESOLVE_TOL&&replay<=RESOLVE_TOL&&potentialResidual<=RESOLVE_TOL;
                double mass=Math.abs(StaticFill.sum(q)/x-1),replan=0,kkt=0,level=top-h;double[] replanned=precisePlan(x,caps);
                boolean geometry=Double.isFinite(h)&&Double.isFinite(mass)&&mass<=SALE_MASS_TOL;
                for(int k=0;k<buyers.length;k++){
                    int j=buyers[k];double v=q[j],d=actual[j];
                    replan=Math.max(replan,Math.abs(v-replanned[j])/Math.max(1,d));
                    double error=v==0?Math.max(0,net[k]-level):v==caps[k]?Math.max(0,level-(net[k]-v/mu[k])):Math.abs(net[k]-v/mu[k]-level);
                    kkt=Math.max(kkt,error);
                    geometry&=Double.isFinite(v)&&Double.isFinite(p[j])&&v>=0&&v<=caps[k]&&v*t.unitsPerTonne/12<=caps[k]*t.unitsPerTonne/12&&v*t.unitsPerTonne/12<=d*t.unitsPerTonne/12;
                }
                geometry&=Double.isFinite(replan)&&Double.isFinite(kkt)&&replan<=1e-11&&kkt<=1e-8;
                return new Certificate(ph,q,p,h,residual,replay,merit,geometry,complete);
            }
            Eval certified(Certificate c,double x){
                Native n=new Native(c.ph(),0,c.residual(),true);Eval result=delivered(c.h(),c.q(),n);
                need(Arrays.equals(result.state.q(),c.q()),"full-request certification clipped its corrected q");
                result=new Eval(c.h(),result.quantity,c.q(),result.state,c.replay(),result.capCount);audit(result,x);return result;
            }
            double[] fullPrices(double[] u){
                double[] ph=zero.clone();for(int c=0;c<u.length;c++)ph[t.makers[c]]=exp(u[c]);return ph;
            }
            Eval certify(Eval accepted,double x){
                double[] ph=accepted.state.ph();
                Certificate original=certificate(ph,x,false);
                if(original!=null&&original.complete()&&original.geometry())return certified(original,x);
                Certificate current=certificate(ph,x,true);
                if(current==null||!current.geometry()||!Double.isFinite(current.merit()))return null;
                if(current.complete())return certified(current,x);
                double[] u=new double[t.makers.length];for(int c=0;c<u.length;c++)u[c]=log(ph[t.makers[c]]);
                // The Newton coordinate owns both the fresh affine plan and its native F.
                current=certificate(fullPrices(u),x,true);
                if(current==null||!current.geometry()||!Double.isFinite(current.merit()))return null;
                if(current.complete())return certified(current,x);
                return refine(current,u,x);
            }
            /** Fresh January/zero continuation: no production response, fixed delivery or query memory enters its seed. */
            Eval reference(double x){
                return responsive(x);
            }
            Eval refine(Certificate current,double[] u,double x){
                for(;;){
                    FullData system=fullSystem(x,u);if(system==null||system.jacobian()==null)return null;
                    need(Arrays.equals(system.q(),current.q())&&Arrays.equals(system.potential(),current.potential()),"Newton coordinate DD plan mismatch");
                    NativeRepair.Equations equations=new NativeRepair.Equations(system.f(),system.jacobian(),0);
                    double[] delta=NativeRepair.direction(equations);if(delta==null)return null;
                    double maximum=0;for(double v:delta){if(!Double.isFinite(v))return null;maximum=Math.max(maximum,Math.abs(v));}
                    double scale=maximum>MAX_STEP?MAX_STEP/maximum:1;boolean advanced=false;
                    for(double fraction=1;fraction>=SALE_MIN_STAGE;fraction*=.5){
                        double[] next=u.clone();for(int c=0;c<u.length;c++)next[c]+=fraction*scale*delta[c];
                        Certificate trial=certificate(fullPrices(next),x,true);
                        if(trial!=null&&trial.geometry()&&Double.isFinite(trial.merit())&&trial.merit()<current.merit()){
                            if(trial.complete())return certified(trial,x);
                            current=trial;u=next;advanced=true;break;
                        }
                    }
                    if(!advanced)return null;
                }
            }
            Eval root(Eval e,double x){
                Derivative d=derivative(e);
                if(d.plateau){
                    double right=Double.POSITIVE_INFINITY,lastCap=0;
                    for(int k=0;k<buyers.length;k++){
                        if(e.orders[buyers[k]]==0&&gap[k]>e.h)right=Math.min(right,gap[k]);
                        lastCap=Math.max(lastCap,gap[k]+e.state.q()[buyers[k]]/mu[k]);
                    }
                    if(!Double.isFinite(right))right=lastCap;
                    e=new Eval(right,e.quantity,potential(right),e.state,e.hError,e.capCount);
                }
                return certify(e,x);
            }
            void audit(Eval e,double x){
                double mass=Math.abs(e.quantity/x-1);need(mass<=SALE_MASS_TOL,"original SALE_MASS_TOL mass failed");
                double[] caps=available(e.state.actual()),replanned=precisePlan(x,caps);double replan=0,kkt=0;
                double level=top-e.h;
                for(int k=0;k<buyers.length;k++){
                    int j=buyers[k];double q=e.state.q()[j],d=e.state.actual()[j];replan=Math.max(replan,Math.abs(q-replanned[j])/Math.max(1,d));
                    double residual=q==0?Math.max(0,net[k]-level):q==caps[k]?Math.max(0,level-(net[k]-q/mu[k])):Math.abs(net[k]-q/mu[k]-level);
                    kkt=Math.max(kkt,residual);
                    need(q*t.unitsPerTonne/12<=caps[k]*t.unitsPerTonne/12&&q*t.unitsPerTonne/12<=d*t.unitsPerTonne/12,"actual game-unit cap violation");
                }
                need(replan<=1e-11&&kkt<=1e-8,"actual-cap January plan/KKT mismatch");
                need(e.hError<=RESOLVE_TOL,"actual-q replay differs from native spending");
            }
            Eval responsive(double x){
                attempts=0;queryStates.clear();need(x>0&&x<=SALE_REACH*world,"native scalar scope must be positive prefix");
                // One old-plan native call may certify an unchanged actual-cap January water plan.
                double[] old=plan(x,f.sell.cap);Native initial=nativeOrders(old,zero);Eval fast=delivered(Double.NaN,old,initial);
                double[] caps=available(fast.state.actual());double[] same=plan(x,caps);boolean fits=Arrays.equals(fast.state.q(),old);
                for(int j:t.users)fits&=Math.abs(old[j]-same[j])<=SALE_MASS_TOL*Math.max(1,fast.state.actual()[j]);
                double fastH=Double.NaN;
                for(int k=0;k<buyers.length;k++)if(old[buyers[k]]>0){
                    fits&=old[buyers[k]]<f.sell.cap[k];
                    if(Double.isNaN(fastH))fastH=gap[k]+old[buyers[k]]/mu[k];
                }
                if(fits){
                    Eval accepted=new Eval(fastH,StaticFill.sum(old),old,fast.state,fast.hError,fast.capCount);
                    Eval certified=certify(accepted,x);if(certified!=null){return certified;}
                }
                double h=top-f.sell.level(x);need(h>0&&Double.isFinite(h),"invalid January scalar start");
                Eval lower=new Eval(0,0,new double[t.n],new PlanState(new double[t.n],zero,demand,0,0,physical(new double[t.n],zero,demand)),0,0);
                queryStates.add(lower);
                Eval upper=advance(lower,h);
                while(upper.quantity<x){
                    need(upper.quantity>=lower.quantity*(1-SALE_MASS_TOL),"Q fell during canonical ascending bracket");
                    lower=upper;h*=2;upper=advance(lower,h);
                }
                for(;;){
                    double error=upper.quantity-x;
                    if(Math.abs(error)/x<=SALE_ROOT_TOL){Eval certified=root(upper,x);if(certified!=null)return certified;}
                    if(Math.abs(error)/x<=RESOLVE_TOL){Eval certified=certify(upper,x);if(certified!=null)return certified;}
                    Derivative d=derivative(upper);double span=upper.h-lower.h,midpoint=lower.h+span*.5;
                    double next=d.plateau?midpoint:upper.h-error/d.Qprime;
                    if(!(next>lower.h&&next<upper.h))next=lower.h+span*(x-lower.quantity)/(upper.quantity-lower.quantity);
                    if(!(next>=lower.h+.1*span&&next<=lower.h+.9*span))next=midpoint;
                    Eval mid=advance(lower,next);
                    need(mid.quantity>=lower.quantity-SALE_MASS_TOL*x&&mid.quantity<=upper.quantity+SALE_MASS_TOL*x,"Q monotonic diagnostic failed within scalar bracket; STOP");
                    if(Math.abs(mid.quantity-x)/x<=SALE_ROOT_TOL){Eval certified=root(mid,x);if(certified!=null)return certified;}
                    if(Math.abs(mid.quantity-x)/x<=RESOLVE_TOL){Eval certified=certify(mid,x);if(certified!=null)return certified;}
                    if(mid.quantity<x)lower=mid;else upper=mid;
                }
            }
        }
        double share(int i,int j) {
            double pair=i==j?t.ownX[j]:0;
            if(i!=j)for(int k=t.bStart[j];k<t.bStart[j+1];k++)if(t.bMaker[k]==i){pair=t.bX[k];break;}
            double receipts=t.received(j,power,zero,0);
            return receipts>0?pair*power[i]*1000/(p0[i]*receipts):0;
        }
        SaleReply finish(Fill f,double[] q,double[] ph,int passes,double residual,double responseScale) {
            double[] maker=pJan.clone(),buyer=new double[t.n];int[] supplier=new int[t.n];
            Arrays.fill(buyer,Double.POSITIVE_INFINITY);Arrays.fill(supplier,-1);
            boolean empty=true;for(double v:q)if(v!=0){empty=false;break;}
            for(int i:t.makers)maker[i]=empty?pJan[i]:Math.max(0,pJan[i]+responseScale*(t.v[i]*ph[i]-p0[i]));
            double[] actual=empty?demand:actualDemand(ph);
            double raw=Double.NEGATIVE_INFINITY;int next=-1;
            for(int j:f.sBuyer) {
                for(int i:t.makers){double landed=maker[i]+phi*fp[i*t.n+j];if(landed<buyer[j]){buyer[j]=landed;supplier[j]=i;}}
                // Exactly the public monthly game-unit cap comparison, including an unserved buyer.
                if(hasRoom(q[j],availableCapacity(actual[j]),t.unitsPerTonne)&&buyer[j]-phi*fc[j]>raw){raw=buyer[j]-phi*fc[j];next=j;}
            }
            double[] caps=new double[f.ns];for(int k=0;k<f.ns;k++)caps[k]=availableCapacity(actual[f.sBuyer[k]]);
            return new SaleReply(q,raw,buyer,supplier,maker,ph,next,passes,residual,false,actual,new StaticFill(f.sell.net,f.sell.slope,caps,f.ns));
        }
        SaleReply trial(Fill f,double[] q,double[] seed,double scale) {
            double[] ph=seed.clone(),carve=new double[t.n];for(int j:t.users)carve[j]=q[j]/t.d0[j];
            Work w=new Work(t.n);int passes=solve(t,growth,supplyGrowth,carve,false,1,RESOLVE_TOL,ph,new double[]{lambda},0,w);
            return finish(f,q,ph,passes,w.worst,scale);
        }
        /** A full single-buyer native equilibrium can replace January's multi-buyer surrogate. */
        SaleReply singleBuyer(Fill f,double x) {
            int top=-1;for(int k=0;k<f.ns;k++)if(top<0||f.sell.net[k]>f.sell.net[top])top=k;
            if(top<0||x>f.sell.cap[top]||monthly(x,t.unitsPerTonne)>monthly(f.sell.cap[top],t.unitsPerTonne))return null;
            int buyer=f.sBuyer[top];double[] q=new double[t.n];q[buyer]=x;
            // The existing fast path already solves and certifies this identical fixed plan.
            if(Arrays.equals(q,f.referenceTonnes(x)))return null;
            SaleReply r=trial(f,q,zero,1);
            if(!converged(r)||Math.abs(StaticFill.accurateSum(r.tonnes)/x-1)>SALE_MASS_TOL)return null;
            for(int j:t.users) {
                double d=r.demand[j],cap=availableCapacity(d),v=r.tonnes[j];
                if(!(d>0&&Double.isFinite(d)&&v>=0&&v<=cap&&monthly(v,t.unitsPerTonne)<=monthly(cap,t.unitsPerTonne)))return null;
            }
            Physical p=physical(q,r.phat,r.demand);
            if(!(p.maker<=RESOLVE_TOL&&p.country<=RESOLVE_TOL))return null;
            return r.next>=0&&sameNativeBid(r.buyer[buyer],phi*fc[buyer],r.buyer[r.next],phi*fc[r.next])?r:null;
        }
        boolean converged(SaleReply r) {
            if(r.passes>=SOLVE_MAX_PASSES||!(r.residual<=RESOLVE_TOL))return false;
            for(int i:t.makers)if(!(r.phat[i]>0&&Double.isFinite(r.phat[i])&&Double.isFinite(r.maker[i])))return false;
            return physicalResidual(r)<=RESOLVE_TOL;
        }
        /** Reconstruct physical sales from the raw bilateral values, independently of Work's native residual. */
        double physicalResidual(SaleReply r) {
            double[] power=new double[t.n],sales=new double[t.n];
            for(int i:t.makers)power[i]=StrictMath.pow(r.phat[i],-t.eps);
            for(int j:t.users) {
                double ces=t.ownPi[j]*power[j],receipts=0;
                if(t.ownX[j]>0)receipts=t.ownX[j]*power[j]*1000/(t.v[j]*r.phat[j]);
                for(int k=t.bStart[j];k<t.bStart[j+1];k++) {
                    int i=t.bMaker[k];ces+=t.bPi[k]*power[i];receipts+=t.bX[k]*power[i]*1000/(t.v[i]*r.phat[i]);
                }
                double before=growth[j]*StrictMath.pow(ces,-(t.eps+1-DEMAND_ELASTICITY)/t.eps);
                double h=Math.max(before-r.tonnes[j]/receipts,RESOLVE_FLOOR*before);
                if(t.ownX[j]>0)sales[j]+=t.ownX[j]*power[j]*1000/(t.v[j]*r.phat[j])*h;
                for(int k=t.bStart[j];k<t.bStart[j+1];k++) {
                    int i=t.bMaker[k];sales[i]+=t.bX[k]*power[i]*1000/(t.v[i]*r.phat[i])*h;
                }
            }
            double worst=0;
            for(int i:t.makers) {
                double supplied=t.make[i]*(supplyGrowth==null?growth[i]:supplyGrowth[i])*lambda*1000/t.v[i]*StrictMath.pow(r.phat[i],SUPPLY_ELASTICITY);
                worst=Math.max(worst,Math.abs(sales[i]/supplied-1));
            }
            return worst;
        }
        SaleReply value(Fill f,double[] target,double scale) {
            SaleReply direct=trial(f,target,zero,scale); if(converged(direct))return direct;
            double rho=0,delta=.5;double[] seed=zero;SaleReply last=null;
            for(int attempt=0;rho<1&&attempt<SALE_CONTINUATION_ATTEMPTS;attempt++) {
                double step=Math.min(delta,1-rho);if(step<SALE_MIN_STAGE)break;
                double to=rho+step;double[] q=target.clone();if(to!=1)for(int j=0;j<q.length;j++)q[j]*=to;
                SaleReply trial=trial(f,q,seed,scale);
                if(converged(trial)){rho=to;seed=trial.phat;last=trial;delta=step*2;}else delta=step/2;
            }
            if(rho!=1)throw new IllegalStateException("sale native continuation failed: "+t.good+" rho="+rho);
            return last;
        }
    }
    private record SaleReply(double[] tonnes,double raw,double[] buyer,int[] supplier,double[] maker,double[] phat,
                             int next,int passes,double residual,boolean tail,double[] demand,StaticFill plan) { }

    /**
     * The city's freight sides of one good at its site. The physical sale side retains every eligible buyer (sNation its binding January supplier, sBuyer the buyer,
     * whose January netback and tight physical use define the reference); the actual sale plan uses current physical demand.
     * The purchase side is the makers by landed cost (bNation).
     */
    private static final class Fill {
        /** What the cheapest landed seller asks each buyer, as the city's fills read it; nationsBuyer the nations' own (the same but for a held good, MA2). */
        double[] buyerPrice, nationsBuyer;
        double slope;
        int ns, nb;
        int[] sNation, sBuyer, bNation;
        StaticFill sell;
        Levels buy;
        SaleKernel kernel;
        /** The cache check pauses one actual miss before its pure forecast. */
        volatile java.util.function.DoubleConsumer responseMissForCheck;
        private final Map<Double,SaleReply> responses=new LinkedHashMap<>(16,.75f,true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Double,SaleReply> e){return size()>SALE_RESPONSES_KEPT;}
        };
        double[] referenceTonnes(double x) {
            double[] allocation=sell.at(x),q=new double[buyerPrice.length];
            for(int k=0;k<ns;k++)q[sBuyer[k]]=allocation[k];return q;
        }
        double[] saleTonnes(double x) { return kernel==null?referenceTonnes(x):response(x).tonnes; }
        SaleReply response(double x) {
            if(kernel==null)return null;
            synchronized(this){SaleReply hit=responses.get(x);if(hit!=null)return hit;}
            java.util.function.DoubleConsumer gate=responseMissForCheck;if(gate!=null)gate.accept(x);
            SaleReply r=forecast(x,0);
            synchronized(this){
                SaleReply hit=responses.get(x);if(hit!=null)return hit;
                responses.put(x,r);return r;
            }
        }
        /** Mutation factories call the same forecast core, never a public runtime option. */
        SaleReply forecast(double x,int mutation) {
            double reach=SALE_REACH*kernel.world;
            if(x>reach) {
                SaleReply anchor=mutation==0?response(reach):forecast(reach,mutation);
                StaticFill frozen=anchor.plan;double[] compact=frozen.at(x),q=new double[buyerPrice.length];
                for(int k=0;k<ns;k++)q[sBuyer[k]]=compact[k];
                double raw=x>=frozen.capacity()?Double.NEGATIVE_INFINITY:anchor.raw+(frozen.level(x)-frozen.level(reach))-(x-reach)/slope;
                return new SaleReply(q,raw,null,null,null,null,-1,0,0,true,anchor.demand,frozen);
            }
            if(mutation!=0) {
                SaleReply nativeReply=response(x);
                if(mutation==2)return new SaleReply(nativeReply.tonnes,sell.level(x)-x/slope,null,null,null,null,-1,0,0,false,nativeReply.demand,nativeReply.plan);
                return kernel.finish(this,nativeReply.tonnes,nativeReply.phat,nativeReply.passes,nativeReply.residual,mutation==1?0:12);
            }
            if(x==0)return kernel.finish(this,new double[buyerPrice.length],kernel.zero,0,0,1);
            SaleReply single=kernel.singleBuyer(this,x);if(single!=null)return single;
            SaleKernel.Plan.Eval value=kernel.new Plan(this).responsive(x);
            return kernel.finish(this,value.state.q(),value.state.ph(),value.state.passes(),value.state.residual(),1);
        }
        double saleRaw(double x){SaleReply r=response(x);return r==null?sell.level(x)-(slope>0?x/slope:0):r.raw;}
        synchronized int responseCount(){return responses.size();}

        /**
         * A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over
         * the world's slope). {floor, ceiling}, with the floor never above the ceiling; NaN on a side with no buyers or no sellers. Past every sink's cap
         * the floor is 0 (the clamp), and past every seller's output the ceiling is the scarcity bound (SCARCITY_MULTIPLE times the cheapest landed cost).
         * The one formula: WorldMarket.band() and Curve.floorAt/ceilingAt both read it (WN6).
         */
        double[] model(double x, double m) {
            double shift = slope > 0 ? (x - m) / slope : 0;
            double floor = ns > 0 ? Math.max(0, saleRaw(x) + (slope > 0 ? m / slope : 0)) : Double.NaN;
            double landed = nb > 0 ? -buy.level(m) : Double.NaN;
            if (nb > 0 && !Double.isFinite(landed)) landed = SCARCITY_MULTIPLE * -buy.level(0);   // past every seller's capacity: a bound, not infinity
            double ceiling = nb > 0 ? Math.max(Double.isNaN(floor) ? 0 : floor, landed - shift) : Double.NaN;
            return new double[] { floor, ceiling };
        }

        /** Who took a month's exports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.buyersAt() read (WN6). */
        double[] buyers(Good g, double unitsPerTonne, int n, double exportUnits) {
            double[] to=new double[n];double x=12*Math.max(0,exportUnits)/unitsPerTonne;
            if(x>0&&ns>0&&g.exportable()) {
                double[] q=saleTonnes(x);for(int j=0;j<n;j++)to[j]=monthly(q[j],unitsPerTonne);
                // Preserve the original conserving overflow convention only after every real buyer is full.
                if(x>(kernel==null?sell.capacity():response(x).plan.capacity()))scale(to,StaticFill.sum(to),exportUnits);
            }
            return to;
        }

        /** Who sold a month's imports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.sellersAt() read (WN6). */
        double[] sellers(Good g, double unitsPerTonne, int n, double importUnits) {
            double[] from = new double[n];
            double m = 12 * Math.max(0, importUnits) / unitsPerTonne;
            if (m > 0 && nb > 0 && g.importable()) {
                double lam = buy.level(m), sum = 0;
                for (int k = 0; k < nb && buy.net[k] > lam; k++) {
                    double q = buy.take(k, lam);
                    from[bNation[k]] = q;
                    sum += q;
                }
                scale(from, sum, importUnits);
            }
            return from;
        }
    }

    /** Actual-tonne-weighted native netback and January gross price; the independent plan supplies its own cap-feasible marginal. */
    record Resolved(double step,double realised,double price,int served,int passes,double marginal,int nextBuyer,int firstBuyerSupplier,double[] phat,double[] tonnes,double[] demand) {
        Resolved { phat=phat.clone();tonnes=tonnes.clone();demand=demand.clone(); }
        @Override public double[] phat(){return phat.clone();}
        @Override public double[] tonnes(){return tonnes.clone();}
        @Override public double[] demand(){return demand.clone();}
    }
    record SaleEvidence(Traded traded,double[] growth,double[] supplyGrowth,double lambda,double[] tonnes,double[] phat,
                        double[] maker,double[] januaryMaker,double[] numericalZero,double[] buyer,int[] supplier,double[] demand,int next,double residual,boolean tail) { }
    SaleEvidence saleEvidence(int gi,double x) {
        refill();Fill f=fills[gi];SaleReply r=f.response(x);if(r==null)return null;SaleKernel k=f.kernel;
        return new SaleEvidence(k.t,k.growth.clone(),k.supplyGrowth==null?null:k.supplyGrowth.clone(),k.lambda,r.tonnes.clone(),
                r.phat==null?null:r.phat.clone(),r.maker==null?null:r.maker.clone(),k.pJan.clone(),k.p0.clone(),
                r.buyer==null?null:r.buyer.clone(),r.supplier==null?null:r.supplier.clone(),r.demand.clone(),r.next,r.residual,r.tail);
    }
    java.util.function.DoubleUnaryOperator forecastForCheck(int gi,int mutation) {
        refill();Fill frozen=fills[gi];return x->Math.max(0,frozen.forecast(x,mutation).raw);
    }
    Legs legsForCheck(){return new Legs(legs.host(),legs.berth(),legs.fc().clone(),legs.fp().clone());}
    double saleDemand(int gi,int nation){refill();return fills[gi].kernel==null?demand[gi][nation-1]:fills[gi].kernel.demand[nation-1];}
    static Curve saleCurveForCheck(double[] net,double[] slope,double[] cap,double unitsPerTonne) {
        Fill f=new Fill();f.ns=net.length;f.nb=0;f.buyerPrice=net.clone();f.sBuyer=new int[f.ns];f.sNation=new int[f.ns];f.bNation=new int[0];
        for(int i=0;i<f.ns;i++){f.sBuyer[i]=i;f.sNation[i]=i;}
        f.sell=new StaticFill(net,slope,cap,net.length);f.buy=new Levels(new double[0],new double[0],new double[0],0);
        return new Curve(Good.CRUDE,1,unitsPerTonne,StaticFill.sum(cap),net.length,f,new double[net.length]);
    }
    /** Actual delivery plan level, with the same endpoint capacities on the bounded tail. */
    double saleLevelForCheck(int gi,double x){refill();Fill f=fills[gi];return f.kernel==null?f.sell.level(x):f.response(x).plan.level(x);}
    /** Current physical demand in the native prefix, or its frozen endpoint on the tail. */
    double saleDemand(int gi,int nation,double x){refill();Fill f=fills[gi];return f.kernel==null?demand[gi][nation-1]:f.response(x).demand[nation-1];}
    /** Actual delivery capacity, distinct from the January reference shown by Curve. */
    double saleCapacityForCheck(int gi,double x){refill();Fill f=fills[gi];return f.kernel==null||f.ns==0?f.sell.capacity():f.response(x).plan.capacity();}
    double rawSaleForCheck(int gi,double x){refill();return fills[gi].saleRaw(x);}
    int responseCount(int gi){refill();return fills[gi].responseCount();}
    void responseMissForCheck(int gi,java.util.function.DoubleConsumer gate){refill();fills[gi].responseMissForCheck=gate;}

    /** Who took this month's exports and who sold this month's imports, by nation (index nation - 1), in game units. */
    public record Allocation(double[] exportUnitsTo, double[] importUnitsFrom) { }

    /**
     * One good's curve at the city's site, frozen when the fills were last rebuilt (WN6; docs/studies/spec-nations.md 8, the Trade screen's Partners
     * board): everything the screen draws of "where the next tonne goes" - the export curve, what the next tonne nets against how much the city sells,
     * the month's line and the world's, the points where each buyer joins, the buyers at what the city sells now, the band's floor and ceiling named by
     * their nations - read from one snapshot, by a thread that is not the model's.
     * <p>
     * WHY. The screens had the band (two numbers) and the allocation (an array), and anything more - the sinks, where each joins, who sets the level -
     * was in the private fills, readable only by a harness on the model's thread. Recomputing it in a screen is the failure CLAUDE.md names, and
     * reading the live fills from another thread reads half a rebuild. So the market publishes an immutable Curve for each good through a volatile
     * every time it rebuilds the fills (solveYear, restore, a new site or berth), and every figure here is the SAME formula band() and allocate()
     * read - floorAt/ceilingAt are band()'s two ends and buyersAt/sellersAt are allocate()'s two arrays, to the bit, because they are the same code.
     * <p>
     * UNITS. Prices (netbacks, landed costs, floors, ceilings, freights, levels) are in the band's unit: thousands of world dollars a game unit, sigma
     * times the model's US$ a tonne, what band() returns. Volumes in every method and record are game units a month, as band() and allocate() take
     * them; a share is of the world's use of the good a year (worldUseTonnesYear). Nations are 1-based, as Nations and the map number them; the
     * arrays of buyersAt/sellersAt are by index nation - 1, as allocate()'s are. A sink's freight is the buyer's price less its netback, and a
     * seller's its landed cost less its mill price; both are kept. The curve does not know the city's own trade: a screen holds that and asks at a volume.
     */
    public static final class Curve {
        /** Where the points() grid starts, as a share of the world's use of the good a year (WN6). */
        public static final double POINTS_FROM_SHARE = 1e-5;
        /** Where the points() grid stops at the latest, as a share of the world's use a year: sooner if the sale side's caps end first (WN6). */
        public static final double POINTS_TO_SHARE = .30;
        /** How many points() draws (WN6: the chart's resolution). */
        public static final int POINTS = 48;

        /** One sink of the sale side: a binding supplier whose best buyer takes the city's tonnes. */
        public record Sink(int supplier, int buyer, double netback, double freight, double buyerPrice, double slopeUnits, double capUnits,
                           double joinsAtUnits, double joinsAtShare) { }

        /** One seller of the purchase side: a maker landed at the city. */
        public record Seller(int nation, double mill, double landed, double freight, double slopeUnits, double capUnits,
                             double joinsAtUnits, double joinsAtShare) { }

        /**
         * The level of one side at a volume, and the nation that sets it. On the sale side this is January's reference plan (levelAt): nation names
         * a next uncapped reference buyer and supplier its binding supplier; taking counts reference buyers. Actual deliveries are buyersAt(). On the purchase side level is the landed cost
         * every taking seller is brought up to (costLevelAt), nation the seller that joined last, supplier the same. With nothing taking (a
         * volume of 0) the level is the first sink's netback and nation names the first sink: the nation the next tonne goes to. taking is how many are
         * taking; nation and supplier are 0 on an exhausted sale side, or 0 with level NaN on a side that has none. A level is -infinity (sale) or +infinity (purchase) past every cap.
         */
        public record Level(double level, int nation, int supplier, int taking) { }

        /** One point of the chart: a share of the world's use, the same in game units a month, the month's line (netAt) and the world's line with no imports (floorAt(units, 0)). */
        public record Point(double share, double units, double net, double world) { }

        private final Good good;
        private final double sigma, unitsPerTonne, worldUse;
        private final int n;
        private final Fill fill;
        private final List<Sink> sinks;
        private final List<Seller> sellers;

        private Curve(Good good, double sigma, double unitsPerTonne, double worldUse, int n, Fill fill, double[] mill) {
            this.good = good;
            this.sigma = sigma;
            this.unitsPerTonne = unitsPerTonne;
            this.worldUse = worldUse;
            this.n = n;
            this.fill = fill;
            double perMonth = unitsPerTonne / 12;
            Sink[] s = new Sink[fill.ns];
            for (int k = 0; k < fill.ns; k++) {
                int j = fill.sBuyer[k];
                double net = fill.sell.net[k], joins = fill.sell.joinAt(k);
                s[k] = new Sink(fill.sNation[k] + 1, j + 1, sigma * net, sigma * (fill.buyerPrice[j] - net), sigma * fill.buyerPrice[j],
                        fill.sell.slope[k] * perMonth / sigma, monthly(fill.sell.cap[k],unitsPerTonne), joins * perMonth, worldUse > 0 ? joins / worldUse : Double.NaN);
            }
            Arrays.sort(s,Comparator.comparingDouble(Sink::netback).reversed().thenComparingDouble(Sink::joinsAtUnits).thenComparingInt(Sink::buyer));
            sinks = List.of(s);
            Seller[] b = new Seller[fill.nb];
            for (int k = 0; k < fill.nb; k++) {
                int i = fill.bNation[k];
                double landed = -fill.buy.net[k], joins = fill.buy.joinAt(k);
                b[k] = new Seller(i + 1, sigma * mill[i], sigma * landed, sigma * (landed - mill[i]), fill.buy.slope[k] * perMonth / sigma,
                        fill.buy.cap[k] * perMonth, joins * perMonth, worldUse > 0 ? joins / worldUse : Double.NaN);
            }
            sellers = List.of(b);
        }

        public Good good() { return good; }

        /** The price scale: the band's unit is sigma times US$ a tonne. */
        public double sigma() { return sigma; }

        /** Game units in a tonne. */
        public double unitsPerTonne() { return unitsPerTonne; }

        /** The world's use of the good in the year solved: every nation's demand summed (the nations' own, without the city's), tonnes a year. */
        public double worldUseTonnesYear() { return worldUse; }

        /** The world's use of the good in game units a month. */
        public double worldUseUnitsMonth() { return monthly(worldUse,unitsPerTonne); }

        /** The world's answer within the year, in the model's own unit: tonnes a year (sold less bought) it takes to move the world price one US$ a tonne. */
        public double worldSlope() { return fill.slope; }

        /** The world's answer in the screen's units: game units a month (sold less bought) that move the band one unit. */
        public double worldSlopeUnits() { return fill.slope * unitsPerTonne / 12 / sigma; }

        /** A volume in game units a month as a share of the world's use a year (the share points() and the records use). */
        public double shareOfWorldUse(double unitsMonth) { return worldUse > 0 ? 12 * unitsMonth / unitsPerTonne / worldUse : Double.NaN; }

        /** January's reference capacity, game units a month; actual delivery capacities respond to prices. */
        public double saleCapacityUnits() { return monthly(fill.sell.capacity(),unitsPerTonne); }

        /** What the purchase side's sellers sell together, game units a month (past it the ceiling is the scarcity bound). */
        public double purchaseCapacityUnits() { return fill.buy.capacity() * unitsPerTonne / 12; }

        /** January's reference sinks, best netback first (the reference order they join). */
        public List<Sink> sinks() { return sinks; }

        /** The purchase side's sellers, cheapest landed first (the order they join). */
        public List<Seller> sellers() { return sellers; }

        private double tonnes(double units) { return 12 * Math.max(0, units) / unitsPerTonne; }

        /** The band, {floor, ceiling}: WorldMarket.band()'s own body (it calls this), so the two agree to the bit. */
        double[] band(double exportUnitsMonth, double importUnitsMonth) {
            double[] b = fill.model(tonnes(exportUnitsMonth), tonnes(importUnitsMonth));
            return new double[] { good.exportable() ? sigma * b[0] : Double.NaN, good.importable() ? sigma * b[1] : Double.NaN };
        }

        /** January's reference line at this export volume; -infinity past its reference caps, NaN with no buyers. */
        public double netAt(double exportUnitsMonth) {
            return good.exportable() && fill.ns > 0 ? sigma * fill.sell.level(tonnes(exportUnitsMonth)) : Double.NaN;
        }

        /** The band's floor at last month's exports and imports: exactly band()[0]. */
        public double floorAt(double exportUnitsMonth, double importUnitsMonth) { return band(exportUnitsMonth, importUnitsMonth)[0]; }

        /** The band's ceiling at last month's exports and imports: exactly band()[1]. */
        public double ceilingAt(double exportUnitsMonth, double importUnitsMonth) { return band(exportUnitsMonth, importUnitsMonth)[1]; }

        /** The market adjustment from January's plan level to the raw bounded floor, including the original import offset; undefined past exhaustion. */
        public double worldAnswerAt(double exportUnitsMonth,double importUnitsMonth) {
            double x=tonnes(exportUnitsMonth),m=tonnes(importUnitsMonth);
            return sigma*(fill.sell.level(x)-fill.saleRaw(x)-(fill.slope>0?m/fill.slope:0));
        }

        /** Who takes this month's exports, game units by nation (index nation - 1): exactly allocate()'s exportUnitsTo. */
        public double[] buyersAt(double exportUnitsMonth) { return fill.buyers(good, unitsPerTonne, n, exportUnitsMonth); }

        /** January's reference shipment plan, game units by nation, capped at its reference capacity; actual deliveries are buyersAt(). */
        public double[] referenceBuyersAt(double exportUnitsMonth) {
            double[] q = new double[n];
            if (good.exportable() && exportUnitsMonth > 0 && fill.ns > 0) {
                q = fill.referenceTonnes(tonnes(exportUnitsMonth));
                for (int j = 0; j < n; j++) q[j] = monthly(q[j], unitsPerTonne);
            }
            return q;
        }

        /** Who sells this month's imports, game units by nation (index nation - 1): exactly allocate()'s importUnitsFrom. */
        public double[] sellersAt(double importUnitsMonth) { return fill.sellers(good, unitsPerTonne, n, importUnitsMonth); }

        /** How many actual buyers take exports at this volume, as buyersAt reads them. */
        public int buyersTaking(double exportUnitsMonth) {
            if(!good.exportable()||!(exportUnitsMonth>0))return 0;
            int taking=0;for(double q:fill.saleTonnes(tonnes(exportUnitsMonth)))if(q>0)taking++;return taking;
        }

        /** January's reference level, next uncapped reference buyer/supplier and reference buyer count; floorAt includes the native response. */
        public Level levelAt(double exportUnitsMonth) {
            if(!good.exportable()||fill.ns==0)return new Level(Double.NaN,0,0,0);
            double x=tonnes(exportUnitsMonth);
            double[] q=fill.referenceTonnes(x);int next=-1,taking=0;double best=Double.NEGATIVE_INFINITY;
            for(double amount:q)if(amount>0)taking++;
            for(int k=0;k<fill.ns;k++)if(q[fill.sBuyer[k]]<fill.sell.cap[k]) {
                double offer=fill.sell.net[k]-fill.sell.fall[k]*q[fill.sBuyer[k]];
                if(offer>best){best=offer;next=k;}
            }
            return new Level(netAt(exportUnitsMonth),next<0?0:fill.sBuyer[next]+1,next<0?0:fill.sNation[next]+1,taking);
        }

        /** The landed cost every taking seller asks at this volume of imports, and the seller that joined last (what sets the ceiling); at 0, the cheapest landed seller. */
        public Level costLevelAt(double importUnitsMonth) {
            if (!good.importable() || fill.nb == 0) return new Level(Double.NaN, 0, 0, 0);
            double m = tonnes(importUnitsMonth), lam = fill.buy.level(m);
            int taking = 0;
            if (m > 0) while (taking < fill.nb && fill.buy.net[taking] > lam) taking++;
            int k = Math.max(0, taking - 1);
            return new Level(sigma * -lam, fill.bNation[k] + 1, fill.bNation[k] + 1, taking);
        }

        /** Buyers not yet taking in January's reference plan, in reference join order; actual deliveries are buyersAt(). */
        public List<Sink> nextBuyers(double exportUnitsMonth,int k) {
            double[] q=referenceBuyersAt(exportUnitsMonth);List<Sink> next=new ArrayList<>();
            for(Sink sink:sinks)if(q[sink.buyer-1]==0&&next.size()<Math.max(0,k))next.add(sink);
            return List.copyOf(next);
        }

        /** The chart's grid, POINTS of them. */
        public List<Point> points() { return points(POINTS); }

        /**
         * The chart's grid: count points log-spaced in the share of the world's use from POINTS_FROM_SHARE to POINTS_TO_SHARE or the sale side's
         * capacity, whichever is less, each {share, game units a month, the month's line (netAt), the world's line with no imports (floorAt(units, 0))}.
         * A point past the level's end (netAt not finite) is left out; empty with no buyers or no world use.
         */
        public List<Point> points(int count) {
            if (!good.exportable() || fill.ns == 0 || !(worldUse > 0) || count < 1) return List.of();
            double hi = Math.min(POINTS_TO_SHARE, fill.sell.capacity() / worldUse);
            if (!(hi > 0)) return List.of();
            double lo = Math.min(POINTS_FROM_SHARE, hi);
            Point[] out = new Point[count];
            int made = 0;
            for (int i = 0; i < count; i++) {
                double share = count == 1 ? hi : StrictMath.exp(StrictMath.log(lo) + (StrictMath.log(hi) - StrictMath.log(lo)) * i / (count - 1));
                double units = share * worldUse * unitsPerTonne / 12, net = netAt(units);
                if (!Double.isFinite(net)) continue;
                out[made++] = new Point(share, units, net, floorAt(units, 0));
            }
            return List.of(Arrays.copyOf(out, made));
        }
    }

    private final Base base;
    private final Nations nations;
    private final int n, goodCount;
    private final int[] priceIdx;
    private final Work work;
    private double[] phat, lambda, gHat;
    private int[] passes;
    private int year = -1;
    private long solveNanos;
    private double[][] price, demand, supply, elastic, aSolved, phiSolved;
    private Fill[] fills;
    private boolean fillsFresh;
    /** Each good's curve (null for a good with no price scale), rebuilt with the fills and published through this field for the screen's thread (WN6). */
    private volatile Curve[] curves;

    private double siteLat = REFERENCE_LAT, siteLon = REFERENCE_LON;
    private boolean berth;
    private Legs legs;
    /** Whether the city's view holds the HELD goods to their chain (MA2): always, but for the check's reading as before it (holdChain). */
    private boolean holds = true;
    /** The mill prices the city meets each good's makers at (US$ a tonne, as price): price itself but for a held good (hold). */
    private double[][] met;
    /** The city's view of every good's prices over the base year's (goods x nations, as phat), the held goods moved; null where nothing is held. */
    private double[] heldView;
    /** Each good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read at the site. */
    private double[] heldMove;

    /** A market on a Base for a world's nations, standing at the reference city (Halifax, no berth) until it is told where. */
    public WorldMarket(Base base, Nations nations) {
        if (nations.count() != base.n) throw new IllegalArgumentException("world market: the file has " + base.n + " nations and the path " + nations.count());
        this.base = base;
        this.nations = nations;
        this.n = base.n;
        this.goodCount = base.traded.length;
        this.priceIdx = priceIndices(nations, base.traded);
        this.work = new Work(n);
        this.phat = new double[goodCount * n];
        this.lambda = new double[goodCount];
        this.passes = new int[goodCount];
        Arrays.fill(phat, 1);
        Arrays.fill(lambda, 1);
        this.price = new double[goodCount][n];
        this.demand = new double[goodCount][n];
        this.supply = new double[goodCount][n];
        this.elastic = new double[goodCount][n];
        this.aSolved = new double[goodCount][n];
        this.phiSolved = new double[goodCount][n];
        this.fills = new Fill[goodCount];
        this.met = new double[goodCount][];
        this.heldMove = new double[goodCount];
        this.legs = base.reference;
    }

    /* ----- where the city stands ----- */

    /** Puts the city at a point (an Earth city), with or without a berth: its host is the owner of the point. */
    public void setSite(double lat, double lon, boolean berth) {
        siteLat = lat;
        siteLon = lon;
        this.berth = berth;
        legs = base.legs(lat, lon, berth, base.hostOf(lat, lon));
        fillsFresh = false;
        refill();
    }

    /** Puts the city where a generated world's ground seed says (D23): a coastal nation drawn by its output, at its node, that nation its host. */
    public void setStandIn(long groundSeed, boolean berth) {
        int host = base.standIn(groundSeed);
        siteLat = base.lat[host - 1];
        siteLon = base.lon[host - 1];
        this.berth = berth;
        legs = base.legs(siteLat, siteLon, berth, host);
        fillsFresh = false;
        refill();
    }

    /** Gives the city a berth, or takes it away; the legs are worked out again only if that changes it. */
    public void setBerth(boolean berth) {
        if (berth == this.berth) return;
        this.berth = berth;
        legs = base.legs(siteLat, siteLon, berth, legs.host());
        fillsFresh = false;
        refill();
    }

    /** The nation a generated world's ground seed stands the city in (D23; see Base.standIn): the one setStandIn uses, 1-based. */
    public int standIn(long groundSeed) { return base.standIn(groundSeed); }

    /** The nation the city stands in, 1-based. */
    public int host() { return legs.host(); }

    /** Whether the city has a berth. */
    public boolean berth() { return berth; }

    /**
     * The year growth() and level() read as the base (EP1): the trade table's year (Base.baseYear, 2019) on Historical, whose stand-in century holds the
     * file's first year's world, so its founding ratio is what it was; on a path that is not Historical, that year less the stand-in's years (Base.standInYears,
     * from the data: 1919). WHY: Random's path begins from the file's first year's world in the calendar's first year, 1900, not 2000, so the base year
     * has to sit as far into the path as it did before EP1 (19 years on) or a founding city meets a world 119 years of drawn growth away from the
     * table its flows are scaled from.
     */
    int baseYearRead() {
        return nations.path() == Nations.Path.HISTORICAL ? base.baseYear : base.baseYear - base.standInYears;
    }

    /* ----- the January solve ----- */

    /**
     * Solves every good for a year, from the last year solved (or from p-hat = 1 and lambda = 1 for the first), and reads the band structures at the
     * site. A year already solved is left alone. The answer is a pure function of (file, path, seed, year, the state it started from): a process-wide
     * cache of SOLVES_KEPT answers returns what a fresh solve from the same start would.
     *
     * CU2: the goods go in the chain's order (WorldChain), each finished before a good made of it reads it. A root's start is moved onto the year's level,
     * it is solved as always and then anchored (Base.anchor), so the reference city's band stands on its path whatever the makers' spread. A made good with
     * an own part is solved on the manufactures index's level, and every made good is then priced off its inputs (Base.price: what they cost each nation
     * landed, less the copper charge where the good carries one, plus its own part); its makers supply what they sell at that price (deriveSolution).
     */
    public void solveYear(int year) {
        if (year == this.year) return;
        long t0 = System.nanoTime();
        double[] g = growth(nations, year, baseYearRead(), n);
        int warm = this.year;
        long start = warm < 0 ? 0 : fingerprint(phat, lambda);
        SolveKey key = new SolveKey(base, nations.path(), nations.seed(), year, warm, start);
        Solved hit;
        synchronized (SOLVES) {
            hit = SOLVES.get(key);
        }
        if (hit != null) {
            phat = hit.prices().clone();
            lambda = hit.scales().clone();
            passes = hit.passes().clone();
        } else {
            // the chain's order: a root is solved and anchored, a made good is its inputs' cost plus its own part, and each is finished (copied into phat)
            // before a good made of it reads it
            WorldChain chain = base.chain;
            double[][] seenCache = new double[goodCount][];
            for (int gi : chain.order) {
                Traded t = base.traded[gi];
                double target = level(nations, priceIdx[base.ownLevelGood(gi)], year, baseYearRead());
                double[] slice = new double[n];
                System.arraycopy(phat, gi * n, slice, 0, n);
                if (!chain.made(gi)) {
                    // last year's anchor move: the saved prices are last year's anchored ones, their mean over last year's level
                    double xStart = 0;
                    if (warm >= 0) {
                        double mean = 0;
                        for (int i : t.makers) mean += t.w[i] * slice[i];
                        double move = log(mean / level(nations, priceIdx[gi], warm, baseYearRead()));
                        xStart = Double.isFinite(move) ? move : 0;
                        base.moveOntoLevel(gi, slice, lambda, gi, target);
                    }
                    passes[gi] = solve(t, g, null, true, target, SOLVE_TOL, slice, lambda, gi, work);
                    base.anchor(gi, slice, lambda, gi, target, xStart);
                } else {
                    boolean ownPart = chain.own[gi] > 0;
                    if (warm >= 0 && ownPart) base.moveOntoLevel(gi, slice, lambda, gi, target);
                    passes[gi] = ownPart ? solve(t, g, null, true, target, SOLVE_TOL, slice, lambda, gi, work) : 0;
                    base.price(gi, slice, phat, seenCache, nations, year, false);
                }
                System.arraycopy(slice, 0, phat, gi * n, n);
            }
            synchronized (SOLVES) {
                SOLVES.put(key, new Solved(phat.clone(), lambda.clone(), passes.clone()));
            }
        }
        gHat = g;
        this.year = year;
        deriveSolution();
        fillsFresh = false;
        refill();
        solveNanos = System.nanoTime() - t0;
    }

    /** The year solved, -1 before the first. */
    public int solvedYear() { return year; }

    /** The time the last solveYear took, milliseconds (the cache's answer included). */
    public double lastSolveMillis() { return solveNanos / 1e6; }

    /** The sweeps a good's last solve took (0 for a good the market does not model or from the cache's answer's own count). */
    public int passes(Good g) {
        int gi = base.indexOf[g.ordinal()];
        return gi < 0 ? 0 : passes[gi];
    }

    private static long fingerprint(double[] a, double[] b) {
        long h = World.mix(a.length + 31L * b.length);
        for (double d : a) h = World.mix(h + Double.doubleToLongBits(d));
        for (double d : b) h = World.mix(h + Double.doubleToLongBits(d));
        return h;
    }

    /* ----- what a solved year implies: prices, demand, supply, and then at the site the sorted sides ----- */

    private void deriveSolution() {
        for (int gi = 0; gi < goodCount; gi++) {
            Traded t = base.traded[gi];
            double[] a = work.a, phi = work.phi;
            Arrays.fill(a, 0);
            Arrays.fill(phi, 0);
            Arrays.fill(price[gi], Double.NaN);
            Arrays.fill(demand[gi], 0);
            Arrays.fill(supply[gi], 0);
            for (int i : t.makers) a[i] = exp(-t.eps * log(phat[gi * n + i]));
            for (int j : t.users) {
                double s = t.ownPi[j] * a[j];
                for (int q = t.bStart[j]; q < t.bStart[j + 1]; q++) s += t.bPi[q] * a[t.bMaker[q]];
                phi[j] = s;
                if (!t.sellerValues) demand[gi][j] = t.d0[j] * gHat[j] * exp(DEMAND_ELASTICITY / t.eps * log(s));
            }
            // each supplier's demand-side elasticity, the sum over its markets of the weight of the market in its sales times the elasticity of a CES
            // seller's quantity there, eps + 1 - (eps + 1 - ED) s, s its share of the market's index: the local derivative of its sales
            double kap = (t.eps + 1 - DEMAND_ELASTICITY) / t.eps;
            double[] spending = new double[n];
            for (int j : t.users) {
                spending[j] = gHat[j] * exp(-kap * log(phi[j]));
                if (t.sellerValues) demand[gi][j] = spending[j] * t.received(j, a, phat, gi * n);
            }
            for (int k : t.makers) {
                double num = 0, den = 0;
                if (t.ownX[k] > 0 && phi[k] > 0) {
                    double val = t.ownX[k] * a[k] * spending[k], share = t.ownPi[k] * a[k] / phi[k];
                    num += val * (t.eps + 1 - (t.eps + 1 - DEMAND_ELASTICITY) * share);
                    den += val;
                }
                for (int q = t.sStart[k]; q < t.sStart[k + 1]; q++) {
                    int j = t.sBuyer[q];
                    double val = t.sX[q] * a[k] * spending[j], share = t.sPi[q] * a[k] / phi[j];
                    num += val * (t.eps + 1 - (t.eps + 1 - DEMAND_ELASTICITY) * share);
                    den += val;
                }
                elastic[gi][k] = den > 0 ? num / den : t.eps + 1;
            }
            System.arraycopy(a, 0, aSolved[gi], 0, n);
            System.arraycopy(phi, 0, phiSolved[gi], 0, n);
            // a root's makers supply as the solve has it; a made good's supply what they sell at the chained price (capacity follows the price to cost),
            // in the tonnes a year the sales buy: so its market clears by construction and a reload derives the same with no new saved field
            boolean made = base.chain.made(gi);
            for (int i : t.makers) {
                double ph = phat[gi * n + i];
                price[gi][i] = t.v[i] * ph;
                if (made) {
                    double sales = t.ownX[i] * spending[i];
                    for (int q = t.sStart[i]; q < t.sStart[i + 1]; q++) sales += t.sX[q] * spending[t.sBuyer[q]];
                    supply[gi][i] = a[i] * sales * 1000 / (t.v[i] * ph);
                } else {
                    supply[gi][i] = t.s0[i] * gHat[i] * lambda[gi] * exp(SUPPLY_ELASTICITY * log(ph));
                }
            }
        }
    }

    private void refill() {
        if (year < 0 || fillsFresh) return;
        hold();
        for (int gi = 0; gi < goodCount; gi++) {
            Fill f = fill(gi, met[gi], demand[gi], supply[gi]);
            // the nations' buyers meet the nations' prices: a held good's view is the city's alone
            f.nationsBuyer = met[gi] == price[gi] ? f.buyerPrice : fill(gi, price[gi], demand[gi], supply[gi]).buyerPrice;
            fills[gi] = f;
        }
        // THE CURVES, from the fills just made: each is immutable (a fill and its levels are never written after fill() returns), and the array is
        // published whole, so the screen's thread reads either the last rebuild or this one, never half of one (WN6).
        Curve[] made = new Curve[goodCount];
        for (int gi = 0; gi < goodCount; gi++) {
            Traded t = base.traded[gi];
            if (Double.isNaN(t.sigma)) continue;
            made[gi] = new Curve(t.good, t.sigma, t.unitsPerTonne, worldUse(gi), n, fills[gi], met[gi].clone());
        }
        curves = made;
        // Fresh only now (WN5b): marked before the curves were built, a Curve that threw would have left band() reading the last rebuild's curve as this one's.
        fillsFresh = true;
    }

    /** The supplier's share of what a buyer receives: physical tonnes for seller-valued files, the legacy composite share otherwise. */
    private double pairShare(int gi, Traded t, int k, int j) {
        double pi = 0;
        if (k == j) {
            pi = t.ownPi[j];
        } else {
            for (int q = t.bStart[j]; q < t.bStart[j + 1]; q++) {
                if (t.bMaker[q] == k) {
                    pi = t.bPi[q];
                    break;
                }
            }
        }
        double phi = phiSolved[gi][j];
        if (t.sellerValues) {
            double received = t.received(j, aSolved[gi], phat, gi * n), p = price[gi][k];
            return received > 0 && p > 0 ? pi * t.use[j] * aSolved[gi][k] * 1000 / (p * received) : 0;
        }
        return phi > 0 ? pi * aSolved[gi][k] / phi : 0;
    }

    /** One good's sorted sides at the site, for mill prices p, demand d and supply s (tonnes a year). */
    private Fill fill(int gi, double[] p, double[] d, double[] s) {
        Traded t = base.traded[gi];
        Fill f = new Fill();
        double phi = Double.isNaN(t.phi) ? PHI_FALLBACK : t.phi;
        double[] fc = legs.fc(), fp = legs.fp();
        double[] b = new double[n];
        Arrays.fill(b, Double.POSITIVE_INFINITY);
        int[] binder = new int[n];
        for (int k : t.makers) {
            double pk = p[k];
            int row = k * n;
            for (int j : t.users) {
                double c = pk + phi * fp[row + j];
                if (c < b[j]) {
                    b[j] = c;
                    binder[j] = k;
                }
            }
        }
        f.buyerPrice = b;
        if(t.sellerValues) {
            double[] start=Arrays.copyOfRange(phat,gi*n,(gi+1)*n), supplied=null;double scale=lambda[gi];
            if(base.chain.made(gi)) {
                supplied=new double[n];scale=1;
                for(int i:t.makers)supplied[i]=s[i]/(t.s0[i]*exp(SUPPLY_ELASTICITY*log(start[i])));
            }
            f.kernel=new SaleKernel(t,phi,scale,gHat,supplied,start,p,legs);d=f.kernel.demand;
        }
        int[] order = new int[n];
        double[] bestNet = new double[n];
        int[] bestBuyer = new int[n];
        Arrays.fill(bestBuyer, -1);
        double slope = 0;
        for (int j : t.users) {
            if (!(d[j] > 0) || !(b[j] < Double.POSITIVE_INFINITY)) continue;
            double nj = b[j] - phi * fc[j];
            if (!Double.isFinite(nj)) continue;
            slope += DEMAND_ELASTICITY * d[j] / b[j];
            int k = binder[j];
            if (bestBuyer[k] < 0 || nj > bestNet[k]) {
                bestBuyer[k] = j;
                bestNet[k] = nj;
            }
        }
        // Every eligible physical buyer remains a sink, including users not yet served by the January plan.
        int ns=0;
        if(f.kernel!=null) {
            for(int j:t.users)if(d[j]>0&&Double.isFinite(d[j])&&Double.isFinite(b[j])&&Double.isFinite(b[j]-phi*fc[j]))order[ns++]=j;
        } else {
            for(int k:t.makers)if(bestBuyer[k]>=0&&p[k]>0&&s[k]>0)order[ns++]=bestBuyer[k];
        }
        f.ns=ns;f.sBuyer=Arrays.copyOf(order,ns);f.sNation=new int[ns];
        double[] net=new double[ns],mu=new double[ns],cap=new double[ns];
        for(int m=0;m<ns;m++) {
            int j=f.sBuyer[m],k=binder[j];f.sNation[m]=k;net[m]=b[j]-phi*fc[j];
            double share=f.kernel==null?pairShare(gi,t,k,j):f.kernel.share(k,j);
            mu[m]=(elastic[gi][k]+SUPPLY_ELASTICITY)*s[k]/p[k]/Math.max(SHARE_FLOOR,share);cap[m]=d[j];
        }
        f.sell=new StaticFill(net,mu,cap,ns);
        // THE PURCHASE SIDE: the makers by landed cost, each at the same slope and no more than it makes; the levels run on the cost negated
        int nb = 0;
        double[] landed = new double[n];
        for (int i : t.makers) {
            if (!(p[i] > 0) || !(s[i] > 0)) continue;
            double li = p[i] + phi * fc[i];
            if (!Double.isFinite(li)) continue;
            landed[i] = li;
            order[nb++] = i;
            slope += SUPPLY_ELASTICITY * s[i] / p[i];
        }
        sortBy(order, nb, landed, false);
        f.nb = nb;
        f.bNation = Arrays.copyOf(order, nb);
        double[] negLanded = new double[nb], muBuy = new double[nb], capBuy = new double[nb];
        for (int m = 0; m < nb; m++) {
            int i = f.bNation[m];
            negLanded[m] = -landed[i];
            muBuy[m] = (elastic[gi][i] + SUPPLY_ELASTICITY) * s[i] / p[i];
            capBuy[m] = s[i];
        }
        f.buy = new Levels(negLanded, muBuy, capBuy, nb);
        f.slope = slope;
        return f;
    }

    /* ----- the hold: the city's view of the manufactures (MA2) ----- */

    /**
     * Sets the prices the city meets each good's makers at (met): the nations' own (price), but for a HELD good, whose makers' prices the city meets
     * moved as one (Base.hold, the anchor's root-find on the city's own legs, its berth as it stands) until its band at the city's site with nothing
     * traded is its chain's there: its inputs' bands at the site by their shares (a held input's as held), plus its own part on the manufactures index's
     * level. The goods go in the chain's order, so a vehicle reads fabricated steel and machinery as held. Worked at every refill (a January, a restore,
     * a new site or berth), so it holds with and without a berth from the month the berth stands; nothing is saved beside the prices.
     *
     * WHY (MA2, docs/queue/MA2-notes.md): CU2 anchored only the roots, at the reference city, and a made good's band floated off its chain where the city
     * stood: fabricated steel, its band its export side alone, at up to 1.86 of its chain at the playtest's stand-in and 2.19 once the city had a berth
     * (the study's prototype held it at the reference, and it "tipped" when each city's first sea terminal stood). The hold is the city's view and not
     * the nations' January: held there, the world's prices of the six followed the city's berth (a sea terminal in the city made vans dearer in
     * Australia), so the January stays the nations' alone, bit for bit as before, and only the city's band, its fills and its curves read the held prices.
     */
    private void hold() {
        heldView = null;
        Arrays.fill(heldMove, 0);
        for (int gi = 0; gi < goodCount; gi++) met[gi] = price[gi];
        if (!holds) return;
        double[] view = phat.clone();
        for (int gi : base.chain.order) {
            Traded t = base.traded[gi];
            if (!HELD.contains(t.good) || !(t.sigma > 0)) continue;
            double[] slice = Arrays.copyOfRange(view, gi * n, (gi + 1) * n);
            heldMove[gi] = base.hold(gi, slice, view, ownLevelTarget(gi), legs);
            System.arraycopy(slice, 0, view, gi * n, n);
            double[] p = price[gi].clone();   // a nation that does not make the good keeps main's 0
            for (int i : t.makers) p[i] = t.v[i] * slice[i];
            met[gi] = p;
        }
        heldView = view;
    }

    /* ----- the city's month: the fills and the band ----- */

    /**
     * A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over
     * the world's slope). {floor, ceiling}, with the floor never above the ceiling; NaN on a side with no buyers or no sellers. Past every sink's cap the
     * floor is 0 (the clamp), and past every seller's output the ceiling is +infinity (the world cannot sell the city that much).
     */
    double[] model(int gi, double x, double m) {
        if (year < 0) return new double[] { Double.NaN, Double.NaN };
        refill();
        return fills[gi].model(x, m);
    }

    /**
     * Where the ceiling stops when the city buys more than every seller makes, as a multiple of the cheapest landed cost: past every cap the fill
     * has no level (infinity), and a market's strike needs a finite ceiling. A bound for a city the world cannot supply, never reached by one it can.
     */
    static final double SCARCITY_MULTIPLE = 4;

    /**
     * The band for a good in the game's money, thousands of world dollars a game unit: {floor, ceiling}, from last month's exports and imports in
     * game units. NaN on a side the Good does not have, and both for a good the market does not model or before a year is solved.
     */
    public double[] band(Good g, double exportUnitsLastMonth, double importUnitsLastMonth) {
        int gi = base.indexOf[g.ordinal()];
        if (gi < 0 || year < 0 || Double.isNaN(base.traded[gi].sigma)) return new double[] { Double.NaN, Double.NaN };
        refill();
        return curves[gi].band(exportUnitsLastMonth, importUnitsLastMonth);
    }

    /**
     * Who took this month's exports and who sold this month's imports, from the same fills at those volumes: the tonnes a binding supplier's sink takes
     * are its slope times what its best buyer's netback leaves over the fill's, no more than that buyer uses, and they go to that buyer (its other
     * buyers fall in step and never catch up); a seller of the imports likewise by its own slope and landed cost, no more than it makes; each scaled so
     * they add to the volume exactly (past every cap, the caps scaled up). Zeros where a volume is 0 or the good has no buyers or no sellers.
     */
    public Allocation allocate(Good g, double exportUnits, double importUnits) {
        int gi = base.indexOf[g.ordinal()];
        if (gi < 0 || year < 0) return new Allocation(new double[n], new double[n]);
        refill();
        Fill f = fills[gi];
        double upt = base.traded[gi].unitsPerTonne;
        return new Allocation(f.buyers(g, upt, n, exportUnits), f.sellers(g, upt, n, importUnits));
    }

    private static void scale(double[] a, double sum, double total) {
        if (!(sum > 0)) return;
        for (int i = 0; i < a.length; i++) a[i] = a[i] * total / sum;
    }

    /* ----- reads for the wiring and the screens ----- */

    /** Whether the market models this good and the city has a side of it. */
    public boolean trades(Good g) { return base.trades(g); }

    /**
     * A good's curve at the site (WN6): null for a good the market does not model or one with no price scale, and before a year is solved. Immutable and
     * safe to read from the screen's thread; it is the snapshot of the last rebuild of the fills (a solved year, a restore, a new site or berth), each
     * of which publishes the new curves before it returns, so a city just loaded has its curves before its first month.
     */
    public Curve curve(Good g) {
        Curve[] c = curves;
        int gi = base.indexOf[g.ordinal()];
        return c == null || gi < 0 ? null : c[gi];
    }

    /** How many nations there are. */
    public int nationCount() { return n; }

    /** A nation's ISO code, 1-based. */
    public String iso3(int nation) { return base.iso[nation - 1]; }

    /** A nation's name. */
    public String name(int nation) { return base.name[nation - 1]; }

    /** The latitude of a nation's node. */
    public double nodeLat(int nation) { return base.lat[nation - 1]; }

    /** The longitude of a nation's node. */
    public double nodeLon(int nation) { return base.lon[nation - 1]; }

    /** A nation's mill price for a good in the game's money (sigma times the model's), NaN for a nation that makes none or a good not modelled. */
    public double millPrice(Good g, int nation) {
        int gi = base.indexOf[g.ordinal()];
        if (gi < 0 || year < 0) return Double.NaN;
        return base.traded[gi].sigma * price[gi][nation - 1];
    }

    /** What the cheapest landed seller asks a nation's buyers for a good, in the game's money; NaN where none reaches. */
    public double buyerPrice(Good g, int nation) {
        int gi = base.indexOf[g.ordinal()];
        if (gi < 0 || year < 0) return Double.NaN;
        refill();
        double b = fills[gi].nationsBuyer[nation - 1];
        return b == Double.POSITIVE_INFINITY ? Double.NaN : base.traded[gi].sigma * b;
    }

    /* ----- the save ----- */

    /** Every modelled good's mill prices over the base year's, dense, good-major (goods x nations): what the save keeps of the solve. Empty before a year is solved. */
    public double[] savedPrices() { return year < 0 ? new double[0] : phat.clone(); }

    /** Every modelled good's supply scale, in the same order. */
    public double[] savedScales() { return year < 0 ? new double[0] : lambda.clone(); }

    /**
     * Each nation's terms of trade in the year solved, in logs against the base year (index nation - 1; WN4, spec-exchange-rates 3.7): the log of its
     * export price index over its import price index. A nation's exports weight each good's mill price over the base year's (phat, which is exactly
     * those ratios) by its base-year exports of the good (make - ownX of the Traded arrays: what it makes less what it sells to itself); its imports
     * weight each good's world price ratio, the export-value-weighted mean of the makers' ratios, by its base-year imports of it (use - ownX). The
     * pairs' own flows (sX by seller, bMaker by buyer) would add up to the same; the whole-nation arrays are what the calibration keeps, and need no
     * walk of the pairs. A nation with no exports or no imports in the modelled goods has 0; so has every nation before a year is solved (every price
     * is still the base year's).
     */
    public double[] lnTermsOfTrade() {
        double[] expValue = new double[n], expSum = new double[n], impValue = new double[n], impSum = new double[n];
        for (int gi = 0; gi < goodCount; gi++) {
            Traded t = base.traded[gi];
            double worldSum = 0, worldWeight = 0, makeSum = 0, makeWeight = 0;
            for (int i = 0; i < n; i++) {
                double p = phat[gi * n + i];
                double x = Math.max(0, t.make[i] - t.ownX[i]);
                if (x > 0 && p > 0) {
                    worldSum += x * p;
                    worldWeight += x;
                    expValue[i] += x * p;
                    expSum[i] += x;
                }
                if (t.make[i] > 0 && p > 0) {
                    makeSum += t.make[i] * p;
                    makeWeight += t.make[i];
                }
            }
            double world = worldWeight > 0 ? worldSum / worldWeight : makeWeight > 0 ? makeSum / makeWeight : 1;
            for (int i = 0; i < n; i++) {
                double m = Math.max(0, t.use[i] - t.ownX[i]);
                if (m > 0) {
                    impValue[i] += m * world;
                    impSum[i] += m;
                }
            }
        }
        double[] ln = new double[n];
        for (int i = 0; i < n; i++) {
            if (!(expSum[i] > 0) || !(impSum[i] > 0)) continue;
            ln[i] = log((expValue[i] / expSum[i]) / (impValue[i] / impSum[i]));
        }
        return ln;
    }

    /**
     * Restores a solved year from what the save kept, deriving everything without solving: the bands and allocations are bit for bit what the solve
     * gave. False, and nothing changed, if the lengths are not this file's goods and nations or a figure is not a number above 0.
     */
    public boolean restore(int year, double[] prices, double[] scales) {
        if (year < Nations.FIRST_YEAR || prices == null || scales == null || prices.length != goodCount * n || scales.length != goodCount) return false;
        for (double p : prices) if (!(p > 0) || !Double.isFinite(p)) return false;
        for (double s : scales) if (!(s > 0) || !Double.isFinite(s)) return false;
        phat = prices.clone();
        lambda = scales.clone();
        gHat = growth(nations, year, baseYearRead(), n);
        this.year = year;
        Arrays.fill(passes, 0);
        deriveSolution();
        fillsFresh = false;
        refill();
        return true;
    }

    /* =====================================================================
       FOR THE CHECK - what a harness reads that the game does not
       ===================================================================== */

    Base base() { return base; }

    /** A good's index among the modelled, -1 if none. */
    int indexOf(Good g) { return base.indexOf[g.ordinal()]; }

    /** A good's mill prices over the base year's, as solved. */
    double[] phat(int gi) { return Arrays.copyOfRange(phat, gi * n, (gi + 1) * n); }

    double lambda(int gi) { return lambda[gi]; }

    double[] gHat() { return gHat.clone(); }

    /** The mean mill price's target for a good this year. */
    double levelTarget(int gi) { return level(nations, priceIdx[gi], year, baseYearRead()); }

    /** A good's makers' supply this year, tonnes a year, a copy: what they sell at the solved price, a root's as the solve has it. */
    double[] supply(int gi) { return supply[gi].clone(); }

    /** The charge this year's copper carries into a good (Base.charge): 0 for a good that carries none. */
    double charge(Good g) { return base.charge(g, nations, year, false); }

    /** The level of the price path a good's own part follows this year (the manufactures index's for a made good with an own part): the target of its solve. */
    double ownLevelTarget(int gi) { return level(nations, priceIdx[base.ownLevelGood(gi)], year, baseYearRead()); }

    /** The level a root's reference band is anchored to this year: its path's level over the level the literals stand on. */
    double anchorTarget(int gi) { return levelTarget(gi) / base.refLevel[gi]; }

    /** The manufactures index's good (machinery) among the modelled, -1 if it is not modelled. */
    int muv() { return base.muv; }

    /** A nation's use of a good this year (1-based), tonnes a year. */
    double demand(int gi, int nation) { return demand[gi][nation - 1]; }

    /** The world's use of a good this year, tonnes a year. */
    double worldUse(int gi) {
        if(fills[gi]!=null&&fills[gi].kernel!=null)return fills[gi].kernel.world;
        double sum=0;for(double d:demand[gi])sum+=d;return sum;
    }

    /** A good's city-side figures: {first netback, cheapest landed cost, the world's slope}, US$ a tonne and tonnes a year per US$ a tonne. */
    double[] extremes(int gi) {
        refill();
        Fill f = fills[gi];
        return new double[] { f.ns > 0 ? f.sell.level(0) : Double.NaN, f.nb > 0 ? -f.buy.net[0] : Double.NaN, f.slope };
    }

    /** Served buyers: {nation (1-based), actual tonnes a year, January netback, January reference level, January binding supplier}; best reference netback first. */
    double[][] sellers(int gi,double x) {
        refill();Fill f=fills[gi];double[] q=f.saleTonnes(x);List<double[]> rows=new ArrayList<>();
        for(int k=0;k<f.ns;k++)if(q[f.sBuyer[k]]>0||x==0&&f.sell.net[k]==f.sell.level(0))
            rows.add(new double[]{f.sBuyer[k]+1,q[f.sBuyer[k]],f.sell.net[k],f.sell.level(x),f.sNation[k]+1});
        rows.sort(Comparator.comparingDouble((double[] r)->r[2]).reversed());return rows.toArray(double[][]::new);
    }

    /** January's reference sinks, best netback first: {buyer nation (1-based), slope, netback, binding supplier nation, reference capacity tonnes a year}. */
    double[][] sellSide(int gi) {
        refill();
        Fill f = fills[gi];
        double[][] rows = new double[f.ns][];
        for (int k = 0; k < f.ns; k++) rows[k] = new double[] { f.sBuyer[k] + 1, f.sell.slope[k], f.sell.net[k], f.sNation[k] + 1, f.sell.cap[k] };
        return rows;
    }

    /** A good's makers at the site by landed cost, cheapest first: {nation (1-based), slope, landed cost US$ a tonne, cap tonnes a year}. */
    double[][] buySide(int gi) {
        refill();
        Fill f = fills[gi];
        double[][] rows = new double[f.nb][];
        for (int k = 0; k < f.nb; k++) rows[k] = new double[] { f.bNation[k] + 1, f.buy.slope[k], -f.buy.net[k], f.buy.cap[k] };
        return rows;
    }

    /** January's reference sale capacity and the sellers' purchase capacity: {tonnes a year, tonnes a year}. */
    double[] capacities(int gi) {
        refill();
        Fill f = fills[gi];
        return new double[] { f.sell.capacity(), f.buy.capacity() };
    }

    /** Forgets the solved years every market shares, so the next solve is a fresh one (a harness proves a solve repeats itself, not that the cache does). */
    static void forgetSolves() {
        synchronized (SOLVES) {
            SOLVES.clear();
        }
    }

    /** For the check: whether the city's view holds the HELD goods (MA2), so a harness can read the market as before it beside the hold; true unless told. */
    void holdChain(boolean on) {
        holds = on;
        fillsFresh = false;
        refill();
    }

    /** A good's band at the city's site with nothing traded over its literals', as the hold reads it, in the city's view (a held good as held). */
    double siteRead(int gi) { return base.siteRead(gi, view(), legs); }

    /** What the chain makes of a made good's band at the city's site this year, its inputs read in the city's view (Base.chainRead, its own part on the year's level). */
    double chainRead(int gi) { return base.chainRead(gi, view(), ownLevelTarget(gi), legs); }

    /** A good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read. */
    double heldMove(int gi) {
        refill();
        return heldMove[gi];
    }

    private double[] view() {
        refill();
        return heldView != null ? heldView : phat;
    }

    /** The landed price at the buyers the fill at x tonnes a year serves, before the sale, weighted by the tonnes; the best buyer's where it sells nothing. US$ a tonne. */
    double servedPrice(int gi,double x) {
        refill();Fill f=fills[gi];double[] q=f.saleTonnes(x);double value=0,total=0;
        for(int j=0;j<n;j++)if(q[j]>0){value+=q[j]*f.buyerPrice[j];total+=q[j];}
        if(total>0)return value/total;
        for(int k=0;k<f.ns;k++)if(f.sell.net[k]==f.sell.level(0))return f.buyerPrice[f.sBuyer[k]];
        return Double.NaN;
    }

    /** January's reference sales volume at which a buyer nation (1-based) joins, or NaN if it never does. */
    double joinsAt(int gi, int nation) {
        refill();
        Fill f = fills[gi];
        for (int k = 0; k < f.ns; k++) if (f.sBuyer[k] == nation - 1) return f.sell.joinAt(k);
        return Double.NaN;
    }

    /**
     * The check's native re-solve with supply scale held and price level free. In the native prefix a fresh January-seeded plan reselects the
     * single-buyer policy or jointly solves native prices, current physical caps and the full request, with its own KKT and physical certificate.
     * Its quantities and demand determine its marginal/NEXT. realised remains the new native netback weighted by the actual delivered tonnes,
     * and price remains those same actual tonnes' January gross price. Outside the prefix the original fixed-delivery diagnostic is retained.
     * step is the actual model's floor for x, clamped at zero.
     */
    Resolved resolve(int gi, double x) {
        refill();
        Traded t = base.traded[gi];
        Fill f = fills[gi];
        double phi = Double.isNaN(t.phi) ? PHI_FALLBACK : t.phi;
        double lam = f.sell.level(x);
        double step = f.model(x,0)[0];
        double[] carve=new double[n],q=f.saleTonnes(x);
        double served=0,priceNum=0,priceDen=0;
        for(int j:t.users){carve[j]=q[j]/t.d0[j];if(q[j]>0){served++;priceNum+=q[j]*f.buyerPrice[j];priceDen+=q[j];}}
        double[] start = new double[n];
        System.arraycopy(phat, gi * n, start, 0, n);
        // a made good's makers each supply what they sell at its chained price (a scale a maker, lambda 1), so the start clears exactly
        double[] lam1 = { lambda[gi] }, growth = null;
        if (base.chain.made(gi)) {
            lam1[0] = 1;
            growth = new double[n];
            for (int i : t.makers) {
                double ph = phat[gi * n + i];
                growth[i] = supply[gi][i] * t.v[i] * ph / 1000 / (t.make[i] * exp((1 + SUPPLY_ELASTICITY) * log(ph)));
            }
        }
        double[] referenceQ=q;
        int sweeps;
        boolean coupled=f.kernel!=null&&x>0&&x<=SALE_REACH*f.kernel.world;
        if(coupled){
            // Re-select the original single-buyer policy from January and solve it cold.
            // Otherwise a new Plan couples its own exact caps, full mass and native prices.
            SaleReply single=f.kernel.singleBuyer(f,x);
            if(single!=null){start=single.phat;referenceQ=single.tonnes;sweeps=single.passes;}
            else{
                SaleKernel.Plan plan=f.kernel.new Plan(f);
                SaleKernel.Plan.Eval independent=plan.reference(x);
                if(independent==null)throw new IllegalStateException("physical reference unavailable: "+t.good+" full-request native solve");
                start=independent.state.ph();referenceQ=independent.state.q();sweeps=plan.attempts;
            }
        }else{
            Work w = new Work(n);
            sweeps = solve(t, gHat, growth, carve, false, 1, RESOLVE_TOL, start, lam1, 0, w);
            if(sweeps>=SOLVE_MAX_PASSES||!(w.worst<=RESOLVE_TOL*1.0001))
                throw new IllegalStateException("native reference failed: "+t.good);
        }
        double[] p = new double[n];
        for (int i = 0; i < n; i++) p[i] = f.kernel==null?t.v[i]*start[i]:Math.max(0,f.kernel.pJan[i]+(t.v[i]*start[i]-f.kernel.p0[i]));
        double[] fc = legs.fc(), fp = legs.fp();
        double[] b = new double[n];
        Arrays.fill(b, Double.POSITIVE_INFINITY);
        int[] supplier = new int[n];
        for (int k : t.makers) {
            for (int j : t.users) {
                double c = p[k] + phi * fp[k * n + j];
                if (c < b[j]) { b[j] = c; supplier[j] = k + 1; }
            }
        }
        double[] currentDemand;
        if(f.kernel!=null)currentDemand=f.kernel.actualDemand(start);
        else {
            double[] power=new double[n];currentDemand=new double[n];
            for(int i:t.makers)power[i]=StrictMath.pow(start[i],-t.eps);
            for(int j:t.users){
                double ces=t.ownPi[j]*power[j];for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*power[t.bMaker[z]];
                currentDemand[j]=t.received(j,power,start,0)*gHat[j]*StrictMath.pow(ces,-(t.eps+1-DEMAND_ELASTICITY)/t.eps);
            }
        }
        // D=B*R and foreign=R*max(B-q/R, RESOLVE_FLOOR*B): only the floor can leave a country defect.
        double country=0;int rawOver=0,gameOver=0;
        for(int j:t.users){
            double d=currentDemand[j];
            if(!(d>0)||!Double.isFinite(d)||!(referenceQ[j]>=0)||!Double.isFinite(referenceQ[j]))
                throw new IllegalStateException("physical reference unavailable: "+t.good+" invalid current demand or delivery");
            country=Math.max(country,Math.max(0,referenceQ[j]/d-(1-RESOLVE_FLOOR)));
            if(coupled&&(referenceQ[j]>availableCapacity(d)||monthly(referenceQ[j],t.unitsPerTonne)>monthly(availableCapacity(d),t.unitsPerTonne)))
                throw new IllegalStateException("physical reference unavailable: "+t.good+" exact available capacity");
            if(referenceQ[j]>d)rawOver++;
            if(referenceQ[j]*t.unitsPerTonne/12>d*t.unitsPerTonne/12)gameOver++;
        }
        if(!(country<=RESOLVE_TOL)||rawOver>0||gameOver>0)
            throw new IllegalStateException("physical reference unavailable: "+t.good+" country="+country+" rawOver="+rawOver+" gameOver="+gameOver);
        double num=0,den=0;
        for(int j:t.users)if(q[j]>0){num+=q[j]*(b[j]-phi*fc[j]);den+=q[j];}
        double marginal=Double.NEGATIVE_INFINITY;int next=-1;
        for(int k=0;k<f.ns;k++) {
            int j=f.sBuyer[k];
            double cap=f.kernel==null?f.sell.cap[k]:availableCapacity(currentDemand[j]);
            if(hasRoom(referenceQ[j],cap,t.unitsPerTonne)&&b[j]-phi*fc[j]>marginal){marginal=b[j]-phi*fc[j];next=j;}
        }
        return new Resolved(step,den>0?num/den:Double.NaN,priceDen>0?priceNum/priceDen:servedPrice(gi,0),(int)served,sweeps,marginal,next,next<0?0:supplier[next],start,referenceQ,currentDemand);
    }

    /* =====================================================================
       SORTING - indices by a key, stable, no boxing
       ===================================================================== */

    /** Sorts idx[0..len) by key[idx], descending or ascending; equal keys keep the order they were given in. */
    static void sortBy(int[] idx, int len, double[] key, boolean descending) {
        mergeSort(idx, new int[len], 0, len, key, descending);
    }

    private static void mergeSort(int[] a, int[] tmp, int lo, int hi, double[] key, boolean desc) {
        if (hi - lo < 2) return;
        if (hi - lo <= 12) {
            for (int i = lo + 1; i < hi; i++) {
                int x = a[i], j = i - 1;
                while (j >= lo && before(key, x, a[j], desc)) {
                    a[j + 1] = a[j];
                    j--;
                }
                a[j + 1] = x;
            }
            return;
        }
        int mid = (lo + hi) >>> 1;
        mergeSort(a, tmp, lo, mid, key, desc);
        mergeSort(a, tmp, mid, hi, key, desc);
        int i = lo, j = mid, k = lo;
        while (i < mid && j < hi) tmp[k++] = before(key, a[j], a[i], desc) ? a[j++] : a[i++];
        while (i < mid) tmp[k++] = a[i++];
        while (j < hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo);
    }

    private static boolean before(double[] key, int x, int y, boolean desc) {
        return desc ? key[x] > key[y] : key[x] < key[y];
    }
}
