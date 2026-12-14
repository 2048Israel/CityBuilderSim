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
    /** All native systems, line-search trials, failed bases and final certificates share this per-query budget. */
    static final int SALE_PLAN_ATTEMPTS = SOLVE_MAX_PASSES;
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
            return bandAt(t, p, rho, legs, false);
        }

        private double[] bandAt(Traded t, double[] p, double rho, Legs legs, boolean ceilingOnly) {
            double[] fc = legs.fc(), fp = legs.fp();
            double floor = Double.NEGATIVE_INFINITY, ceiling = Double.POSITIVE_INFINITY;
            int ceilingMaker = -1;
            for (int k : t.makers) {
                double landed = p[k] + rho * fc[k];
                if (landed < ceiling) {
                    ceiling = landed;
                    ceilingMaker = k;
                }
            }
            if (ceilingOnly) return new double[] { floor, ceiling };
            buyers:
            for (int j : t.users) {
                double freight = rho * fc[j];
                // Any maker's offer bounds this buyer's final netback from above. First try the city's cheapest maker.
                if (ceilingMaker >= 0 && p[ceilingMaker] + rho * fp[ceilingMaker * n + j] - freight <= floor) continue;
                double cheapest = Double.POSITIVE_INFINITY;
                for (int k : t.makers) {
                    double c = p[k] + rho * fp[k * n + j];
                    if (c < cheapest) {
                        if (c - freight <= floor) continue buyers;
                        cheapest = c;
                    }
                }
                if (cheapest == Double.POSITIVE_INFINITY) continue;
                double net = cheapest - freight;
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
            double[] fl = bandAt(t, p, t.phi, legs, t.fit != Fit.CALIBRATED && t.good.importable());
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
        private final boolean preparing;
        /** The plain step from the last pass whose error was a number, and whether there is one: what the guard puts back (see solve). */
        double[] good;
        boolean have;
        /** The worst clearing error and the level error at the last pass, for the log. */
        double worst, levelError;

        Work(int n) { this(n, false); }

        private Work(int n, boolean preparing) {
            this.preparing = preparing;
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
                if (work.preparing) return -1;
                System.out.println("WorldMarket: " + t.key + " stopped at " + SOLVE_MAX_PASSES + " sweeps, clearing error " + worst + ", level error " + levelError);
                break;
            }
            // A negative log residual can grow without bound while its relative error rounds to one.
            // Use its log magnitude when physical delivery approaches a buyer's remaining demand.
            double size = physicalCarve ? Math.max(Math.max(Math.abs(fMax), Math.abs(fMin)), levelError) : Math.max(worst, levelError);
            if (!Double.isFinite(size) || positiveCarve && havePreviousEvaluated && size >= lastWorst
                    || physicalCarve && work.have && size > ACCEL_BACK * lastWorst) {
                if (work.preparing && !Double.isFinite(size)) return -1;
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
        /** A fresh current-price complementarity solve, including every trial in one budget.
         * Native allocations can be degenerate: nation identity selects the basis and boundary pivots;
         * dependent interior functions are handled by a trust-region reflective solve with dense SVD. No response supplies another query's seed.
         */
        SaleReply nativeSale(Fill f,double x) {
            NativeSale single=new NativeSale(f,x,true);
            SaleReply candidate=single.runSingle();
            if(candidate!=null)return candidate;
            NativeSale general=new NativeSale(f,x,false);
            general.attempts=single.attempts;
            return general.runReflective();
        }

        private final class NativeSale {
            final Fill f;
            final boolean inferStrictBounds;
            final double x,priceScale;
            final int nk=t.makers.length;
            final NativeRepair repair=new NativeRepair(t,growth,supplyGrowth,lambda,zero);
            final int[] buyers;
            final double[] y,u=new double[nk];
            final double limit=-log(RESOLVE_FLOOR);
            SystemData latest;
            final int[] face;
            boolean nativePolish;
            boolean conservativeProfile;
            int sameQueryRestarts;
            final boolean[] interior;
            Physical certificatePhysical;
            double w;
            int attempts,reseeds;
            final java.util.HashSet<String> pivotSignatures=new java.util.HashSet<>();

            NativeSale(Fill f,double x,boolean inferStrictBounds) {
                this.inferStrictBounds=inferStrictBounds;this.f=f;this.x=x;buyers=f.sBuyer.clone();Arrays.sort(buyers);y=new double[buyers.length];face=new int[buyers.length];interior=new boolean[buyers.length];Arrays.fill(face,-1);
                priceScale=Math.max(1,Arrays.stream(f.sell.net).max().orElse(1));
                need(x>0&&x<=SALE_REACH*world,"request outside native prefix");
                for(int c=0;c<nk;c++)u[c]=log(zero[t.makers[c]]);
                Integer[] order=new Integer[buyers.length];for(int b=0;b<order.length;b++)order[b]=b;
                Quotes initial=quotes(f,zero,1,false);
                Arrays.sort(order,(a,b)->{int compare=Double.compare(initial.buyer[buyers[b]]-phi*fc[buyers[b]],initial.buyer[buyers[a]]-phi*fc[buyers[a]]);return compare!=0?compare:Integer.compare(buyers[a],buyers[b]);});
                double left=x;
                for(int b:order){int j=buyers[b];double cap=availableCapacity(demand[j]),q=Math.min(left,cap);y[b]=q==cap?1:-StrictMath.log1p(-q/demand[j])/limit;left-=q;if(q>0)w=(initial.buyer[j]-phi*fc[j])/priceScale;}
                need(left<=Math.ulp(x)*8,"initial native capacity exhausted");
            }
            void need(boolean ok,String why){if(!ok)throw new IllegalStateException("native sale "+t.good+": "+why+"; count="+attempts+" physical="+(latest==null?Double.NaN:latest.nativeResidual)+" mass="+(latest==null?Double.NaN:latest.residual[latest.residual.length-1]));}
            void count(){need(attempts<SALE_PLAN_ATTEMPTS,SALE_PLAN_ATTEMPTS+" evaluations exhausted, including rejected trials, failed directions and final certificate");attempts++;}
            double[] prices(double[] logs){double[] ph=zero.clone();for(int c=0;c<nk;c++)ph[t.makers[c]]=exp(logs[c]);return ph;}
            private record SystemData(double[] residual,double[][] jacobian,double[] q,double[] ph,double merit,double nativeResidual,double complementarity,int[] faces,double[] demand,double[] buyer,double[] fbRows) { }
            SystemData system(double[] logs,double[] coordinates,double level) {
                return system(logs,coordinates,level,face);
            }
            SystemData system(double[] logs,double[] coordinates,double level,int[] proposedFaces) {
                count();int nb=buyers.length,size=nk+nb+1;
                int[] liveFaces=proposedFaces.clone();
                double[] ph=prices(logs),q=new double[t.n],power=new double[t.n],B=new double[t.n],R=new double[t.n],H=new double[t.n],currentDemand=new double[t.n];
                double[][] money=new double[t.n][nk],dLogD=new double[t.n][nk];
                int[] at=new int[t.n];Arrays.fill(at,-1);for(int b=0;b<nb;b++)at[buyers[b]]=b;
                double E=t.eps+1,K=E-DEMAND_ELASTICITY;
                for(int i:t.makers)power[i]=StrictMath.pow(ph[i],-t.eps);
                for(int j:t.users){
                    double ces=t.ownPi[j]*power[j];for(int b=t.bStart[j];b<t.bStart[j+1];b++)ces+=t.bPi[b]*power[t.bMaker[b]];
                    B[j]=growth[j]*StrictMath.pow(ces,-K/t.eps);R[j]=t.received(j,power,ph,0);
                    double coordinate=at[j]<0?0:coordinates[at[j]],D=B[j]*R[j],remainingLog=limit*coordinate;
                    currentDemand[j]=D;
                    q[j]=coordinate==0?0:coordinate==1?availableCapacity(D):-StrictMath.expm1(-remainingLog)*D;
                    H[j]=B[j]*(coordinate==1?RESOLVE_FLOOR:exp(-remainingLog));
                    for(int c=0;c<nk;c++){int i=t.makers[c];money[j][c]=repair.pair[j][c]/t.use[j]*power[i]/ces;
                        double physicalShare=repair.pair[j][c]*power[i]*1000/(t.v[i]*ph[i])/R[j];
                        dLogD[j][c]=K*money[j][c]-E*physicalShare;}
                }
                double[] residual=new double[size];double[][] matrix=new double[size][size];double nativeResidual=0;
                for(int a=0;a<nk;a++){
                    int i=t.makers[a];double foreign=0;for(int b=t.sStart[i];b<t.sStart[i+1];b++)foreign+=t.sX[b]*H[t.sBuyer[b]];
                    double total=foreign+t.ownX[i]*H[i];
                    residual[a]=log(total)-log(t.make[i]*(supplyGrowth==null?growth[i]:supplyGrowth[i]))-log(lambda)-(E+SUPPLY_ELASTICITY)*logs[a];
                    nativeResidual=Math.max(nativeResidual,Math.abs(StrictMath.expm1(residual[a])));
                    for(int c=0;c<nk;c++){double d=0;for(int j:repair.pairUsers[a])d+=repair.pair[j][a]*K*money[j][c]*H[j];matrix[a][c]=d/total-(a==c?E+SUPPLY_ELASTICITY:0);}
                    for(int b=0;b<nb;b++){int j=buyers[b];matrix[a][nk+b]=-limit*repair.pair[j][a]*H[j]/total;}
                }
                Quotes r=quotes(f,ph,1,false);double complementarity=0;double[] fbRows=new double[nb];
                for(int b=0;b<nb;b++){
                    int j=buyers[b];double coordinate=coordinates[b],v=level-(r.buyer[j]-phi*fc[j])/priceScale;
                    double ia=1-coordinate,ib=-v,inner=fb(ia,ib),innerNorm=StrictMath.hypot(ia,ib);
                    double outerNorm=StrictMath.hypot(coordinate,inner),symmetric=1/Math.sqrt(2d)-1;
                    double da=innerNorm==0?symmetric:ia/innerNorm-1,db=innerNorm==0?symmetric:ib/innerNorm-1;
                    double oa=outerNorm==0?symmetric:coordinate/outerNorm-1,ob=outerNorm==0?symmetric:inner/outerNorm-1;
                    double dv=-ob*db;
                    residual[nk+b]=fb(coordinate,inner);
                    fbRows[b]=residual[nk+b];
                    complementarity=Math.max(complementarity,Math.abs(residual[nk+b]));
                    matrix[nk+b][nk+b]=oa-ob*da;
                    int supplier=r.supplier[j];
                    if(supplier>=0){int c=repair.makerAt[supplier];matrix[nk+b][c]=r.maker[supplier]>0?-dv*t.v[supplier]*ph[supplier]/priceScale:0;}else matrix[nk+b][nk+b]=Double.NaN;
                    matrix[nk+b][size-1]=dv;
                    // A frozen numerical interior face has the same zero set as its original FB row.
                    // Subtract native bills before any normalization; retain FB diagnostics above.
                    if(nativePolish&&interior[b]&&coordinate>0&&coordinate<1&&q[j]>0&&hasRoom(q[j],availableCapacity(currentDemand[j]),t.unitsPerTonne)&&liveFaces[b]<0){
                        residual[nk+b]=(r.buyer[j]-phi*fc[j])-priceScale*level;
                        Arrays.fill(matrix[nk+b],0);
                        if(supplier>=0){int c=repair.makerAt[supplier];matrix[nk+b][c]=r.maker[supplier]>0?t.v[supplier]*ph[supplier]:0;}else matrix[nk+b][nk+b]=Double.NaN;
                        matrix[nk+b][size-1]=-priceScale;
                    }
                }
                residual[size-1]=StaticFill.accurateSum(q)/x-1;
                for(int j:buyers)for(int c=0;c<nk;c++)matrix[size-1][c]+=q[j]*dLogD[j][c]/x;
                for(int b=0;b<nb;b++){int j=buyers[b];matrix[size-1][nk+b]=limit*R[j]*H[j]/x;}
                double merit=0;boolean finite=Double.isFinite(level);
                for(double v:residual){finite&=Double.isFinite(v);merit+=.5*v*v;}
                for(double[] row:matrix)for(double v:row)finite&=Double.isFinite(v);
                for(int j:t.users)finite&=Double.isFinite(q[j])&&Double.isFinite(H[j])&&H[j]>0&&Double.isFinite(B[j])&&Double.isFinite(R[j]);
                for(int i:t.makers)finite&=Double.isFinite(ph[i])&&ph[i]>0;
                if(!finite)merit=Double.POSITIVE_INFINITY;
                // Every current/trial state validates its own eliminated coordinates against the coupled level.
                for(int b=0;b<nb;b++)if(liveFaces[b]>=0){
                    int j=buyers[b];
                    if(!boundCompatible(r.buyer[j],phi*fc[j],level,liveFaces[b])){
                        liveFaces[b]=-1;
                    }
                }
                // A literal endpoint with a strict own MCP inequality is already an exact active face.
                // Both bill orientations keep arithmetic ties available to the full FB system.
                for(int b=0;b<nb;b++)if(inferStrictBounds&&liveFaces[b]<0&&(coordinates[b]==0||coordinates[b]==1)){
                    int j=buyers[b];double freight=phi*fc[j],levelGross=priceScale*level+freight;
                    boolean above=sameNativeBid(r.buyer[j],freight,levelGross,freight);
                    boolean below=sameNativeBid(levelGross,freight,r.buyer[j],freight);
                    if(coordinates[b]==0?below&&!above:above&&!below){
                        liveFaces[b]=(int)coordinates[b];
                    }
                }
                return new SystemData(residual,matrix,q,ph,merit,nativeResidual,complementarity,liveFaces,currentDemand,r.buyer,fbRows);
            }
            // Exact box NCP; at (0,0), the symmetric generalized derivative is used above.
            double fb(double a,double b){
                double sum=a+b;
                if(sum>0){
                    double scale=Math.max(Math.abs(a),Math.abs(b)),aa=a/scale,bb=b/scale;
                    double denominator=StrictMath.hypot(aa,bb)+aa+bb;
                    return Math.abs(a)>=Math.abs(b)?(-2*(aa/denominator))*b:(-2*(bb/denominator))*a;
                }
                return StrictMath.hypot(a,b)-sum;
            }
            boolean boundCompatible(double gross,double freight,double level,int bound){
                double levelGross=priceScale*level+freight;
                return bound==0?sameNativeBid(levelGross,freight,gross,freight):sameNativeBid(gross,freight,levelGross,freight);
            }
            void activate(SystemData s){System.arraycopy(s.faces,0,face,0,face.length);latest=s;}
            String exactState(int[] supplier){
                StringBuilder bits=new StringBuilder(Arrays.toString(face)).append('|').append(Arrays.toString(supplier));
                for(double value:u)bits.append('|').append(Long.toHexString(Double.doubleToRawLongBits(value)));
                for(double value:y)bits.append('|').append(Long.toHexString(Double.doubleToRawLongBits(value)));
                return bits.append('|').append(Long.toHexString(Double.doubleToRawLongBits(w))).toString();
            }
            // A conserving quantity seed changes the active numerical basis; only a full native certificate may return it.
            SystemData escapeBasis(SystemData s,SaleReply r){
                if(!finiteReflectiveEligibility(s)||nativeKkt(r))return null;
                int high=-1,low=-1;double greatest=0;
                for(int a=0;a<buyers.length;a++){
                    int j=buyers[a];double q=r.tonnes[j],cap=availableCapacity(r.demand[j]);
                    if(!(y[a]>0&&y[a]<1&&q>0&&q<=cap&&hasRoom(q,cap,t.unitsPerTonne)&&r.supplier[j]>=0))continue;
                    for(int b=0;b<buyers.length;b++){
                        int k=buyers[b];double qk=r.tonnes[k],capk=availableCapacity(r.demand[k]);
                        if(a==b||r.supplier[k]!=r.supplier[j]||!(y[b]>0&&y[b]<1&&qk>0&&qk<=capk&&hasRoom(qk,capk,t.unitsPerTonne)))continue;
                        double gap=(r.buyer[j]-phi*fc[j])-(r.buyer[k]-phi*fc[k]);
                        double bound=bidRoundoff(r.buyer[j],phi*fc[j],r.buyer[k],phi*fc[k]);
                        if(!(Double.isFinite(gap)&&Double.isFinite(bound)&&gap>bound))continue;
                        if(high<0||gap>greatest||(gap==greatest&&(j<buyers[high]||(j==buyers[high]&&k<buyers[low])))){
                            high=a;low=b;greatest=gap;
                        }
                    }
                }
                if(high<0)return null;
                int j=buyers[high],k=buyers[low];int[] supplier=new int[buyers.length];
                for(int b=0;b<buyers.length;b++)supplier[b]=r.supplier[buyers[b]];
                String signature=exactState(supplier);
                if(!pivotSignatures.add(signature)){
                    count();

                    need(false,"repeated exact full native state bits");
                }
                double cap=availableCapacity(r.demand[j]),room=cap-r.tonnes[j],delta=Math.min(room,r.tonnes[k]);
                need(delta>0&&Double.isFinite(delta),"nonpositive basis escape transfer");
                boolean capReached=room<=r.tonnes[k],zeroReached=r.tonnes[k]<=room;
                double qHigh=capReached?cap:r.tonnes[j]+delta,qLow=zeroReached?0:r.tonnes[k]-delta;
                double[] nextY=y.clone();
                nextY[high]=capReached?1:-StrictMath.log1p(-qHigh/r.demand[j])/limit;
                nextY[low]=zeroReached?0:-StrictMath.log1p(-qLow/r.demand[k])/limit;
                int[] proposedFaces=face.clone();if(capReached)proposedFaces[high]=1;if(zeroReached)proposedFaces[low]=0;
                SystemData trial=system(u,nextY,w,proposedFaces);boolean accepted=Double.isFinite(trial.merit);

                if(!accepted){need(false,"nonfinite basis escape system");}
                System.arraycopy(nextY,0,y,0,y.length);activate(trial);return trial;
            }
            boolean allBoundWrongMassEligible(SystemData accepted){
                if(!finiteReflectiveEligibility(accepted))return false;
                for(int j:buyers)if(accepted.q[j]>0&&hasRoom(accepted.q[j],availableCapacity(accepted.demand[j]),t.unitsPerTonne))return false;
                return Math.abs(StaticFill.accurateSum(accepted.q)/x-1)>SALE_MASS_TOL;
            }
            // A complete fill at current quotes seeds the numerical system only; physics must be recertified.
            void reseedCurrentQuote(boolean[] fixed,int phase){
                SystemData accepted=latest;
                double[] net=new double[buyers.length],caps=new double[buyers.length],slopes=new double[buyers.length];
                for(int b=0;b<buyers.length;b++){
                    int j=buyers[b];net[b]=accepted.buyer[j]-phi*fc[j];caps[b]=availableCapacity(accepted.demand[j]);slopes[b]=Double.POSITIVE_INFINITY;
                }
                StaticFill fill=new StaticFill(net,slopes,caps,buyers.length);
                need(x<=fill.capacity(),"current-quote reseed capacity below full target");
                need(attempts<=SALE_PLAN_ATTEMPTS-4,"current-quote reseed cannot fit one system, applied event, next initial evaluation and final certificate; count="+attempts);
                int[] currentSuppliers=quotes(f,accepted.ph,1,false).supplier;
                int[] suppliers=new int[buyers.length];for(int b=0;b<buyers.length;b++)suppliers[b]=currentSuppliers[buyers[b]];
                String signature="CURRENT_QUOTE_RESEED|"+exactState(suppliers);
                if(!pivotSignatures.add(signature)){
                    count();

                    need(false,"repeated exact full current-quote reseed state bits");
                }
                double[] quantities=fill.at(x),nextY=new double[y.length];double nextW=fill.level(x)/priceScale;
                for(int b=0;b<buyers.length;b++){
                    double q=quantities[b];int j=buyers[b];
                    nextY[b]=q==0?0:q==caps[b]?1:-StrictMath.log1p(-q/accepted.demand[j])/limit;
                }
                nativePolish=false;Arrays.fill(interior,false);Arrays.fill(face,-1);Arrays.fill(fixed,false);certificatePhysical=null;
                SystemData trial=system(u,nextY,nextW,face);

                if(!Double.isFinite(trial.merit)){need(false,"nonfinite current-quote reseed system");}
                System.arraycopy(nextY,0,y,0,y.length);w=nextW;activate(trial);count();reseeds++;

            }
            private record SinglePoint(double coordinate,double[] logs,SystemData state) { }
            int singleSelected;
            double singlePhysicalMerit(SystemData s){double value=0;for(int a=0;a<nk;a++)value+=.5*s.residual[a]*s.residual[a];return value;}
            double singleRootMerit(SystemData s){double value=singlePhysicalMerit(s),mass=s.residual[s.residual.length-1];return value+.5*mass*mass;}
            SystemData singleSystem(double[] logs,double coordinate,String kind){
                double[] coordinates=new double[buyers.length];coordinates[singleSelected]=coordinate;
                SystemData s=system(logs,coordinates,w);latest=s;
                return s;
            }
            double[] singleDirection(SystemData s,boolean bordered,boolean derivative){
                count();int size=nk+(bordered?1:0),last=s.residual.length-1;
                double[] values=new double[size];double[][] matrix=new double[size][size];
                for(int a=0;a<nk;a++){
                    values[a]=derivative?s.jacobian[a][nk+singleSelected]:s.residual[a];
                    System.arraycopy(s.jacobian[a],0,matrix[a],0,nk);
                    if(bordered)matrix[a][nk]=s.jacobian[a][nk+singleSelected];
                }
                if(bordered){values[nk]=s.residual[last];System.arraycopy(s.jacobian[last],0,matrix[nk],0,nk);matrix[nk][nk]=s.jacobian[last][nk+singleSelected];}
                double[] delta=NativeRepair.direction(new NativeRepair.Equations(values,matrix,0));
                need(delta!=null,"single fraction singular/nonfinite direction");return delta;
            }
            SinglePoint singlePhysical(double coordinate,double[] initial){
                double[] logs=initial.clone();SystemData s=singleSystem(logs,coordinate,"physical-initial");
                while(s.nativeResidual>SALE_MASS_TOL){
                    need(Double.isFinite(singlePhysicalMerit(s)),"single fraction nonfinite physical state");
                    double[] delta=singleDirection(s,false,false);double scale=1;
                    for(double v:delta)if(Math.abs(v)>MAX_STEP)scale=Math.min(scale,MAX_STEP/Math.abs(v));
                    boolean accepted=false;
                    for(double fraction=1;fraction>=SALE_MIN_STAGE;fraction*=.5){
                        double[] next=logs.clone();for(int c=0;c<nk;c++)next[c]+=fraction*scale*delta[c];
                        SystemData trial=singleSystem(next,coordinate,"physical-trial");
                        if(Double.isFinite(singlePhysicalMerit(trial))&&singlePhysicalMerit(trial)<singlePhysicalMerit(s)){
                            logs=next;s=trial;accepted=true;break;
                        }

                    }
                    need(accepted,"single fraction physical line search failed");
                }
                return new SinglePoint(coordinate,logs,s);
            }
            SaleReply runSingle(){
                Arrays.fill(y,0);Arrays.fill(face,-1);
                Quotes initial=quotes(f,zero,1,false);Integer[] rank=new Integer[buyers.length];for(int b=0;b<rank.length;b++)rank[b]=b;
                Arrays.sort(rank,(a,b)->{int compare=Double.compare(initial.buyer[buyers[b]]-phi*fc[buyers[b]],initial.buyer[buyers[a]]-phi*fc[buyers[a]]);return compare!=0?compare:Integer.compare(buyers[a],buyers[b]);});
                singleSelected=rank[0];
                int selected=buyers[singleSelected];w=(initial.buyer[selected]-phi*fc[selected])/priceScale;
                SinglePoint low=singlePhysical(0,u),high=singlePhysical(1,low.logs);
                if(high.state.q[selected]<x)return null;
                SinglePoint current=high;int last=high.state.residual.length-1;
                while(Math.abs(current.state.residual[last])>Math.sqrt(SALE_MASS_TOL)){
                    double mass=current.state.residual[last],proposal;
                    double[] derivative=singleDirection(current.state,false,true);double slope=current.state.jacobian[last][nk+singleSelected];
                    for(int c=0;c<nk;c++)slope+=current.state.jacobian[last][c]*derivative[c];
                    proposal=current.coordinate-mass/slope;
                    if(!(Double.isFinite(proposal)&&proposal>low.coordinate&&proposal<high.coordinate))proposal=low.coordinate+(high.coordinate-low.coordinate)/2;
                    current=singlePhysical(proposal,current.logs);
                    if(current.state.residual[last]<0)low=current;else high=current;
                }
                double coordinate=current.coordinate;double[] logs=current.logs;SystemData s=current.state;
                while(!(s.nativeResidual<=SALE_MASS_TOL&&Math.abs(s.residual[last])<=SALE_MASS_TOL)){
                    double[] delta=singleDirection(s,true,false);double step=1;
                    for(int c=0;c<nk;c++)if(Math.abs(delta[c])>MAX_STEP)step=Math.min(step,MAX_STEP/Math.abs(delta[c]));
                    if(delta[nk]>0)step=Math.min(step,(1-coordinate)/delta[nk]);
                    if(delta[nk]<0)step=Math.min(step,-coordinate/delta[nk]);
                    boolean accepted=false;
                    for(double fraction=1;fraction>=SALE_MIN_STAGE;fraction*=.5){
                        double nextY=coordinate+fraction*step*delta[nk];need(nextY>=0&&nextY<=1,"single bordered coordinate outside bounds");
                        double[] next=logs.clone();for(int c=0;c<nk;c++)next[c]+=fraction*step*delta[c];
                        SystemData trial=singleSystem(next,nextY,"bordered-trial");
                        if(Double.isFinite(singleRootMerit(trial))&&singleRootMerit(trial)<singleRootMerit(s)){
                            logs=next;coordinate=nextY;s=trial;accepted=true;break;
                        }

                    }
                    need(accepted,"single fraction bordered line search failed");
                }
                System.arraycopy(logs,0,u,0,nk);Arrays.fill(y,0);y[singleSelected]=coordinate;latest=s;
                SaleReply r=finish(f,s.q,s.ph,attempts,s.nativeResidual,1);
                boolean certified=certificate(r);
                if(!certified)return null;
                return new SaleReply(r.tonnes,r.raw,r.buyer,r.supplier,r.maker,r.phat,r.next,attempts,r.residual,r.tail,r.demand,r.plan);
            }
            // Each response starts cold. Only the original physical/native bill certificate can return a price.
            SaleReply runReflective(){
                try{return iterateReflective();}
                catch(RuntimeException failure){
                    throw new IllegalStateException("native sale "+t.good+" failed; count="+attempts+" physical="+(latest==null?Double.NaN:latest.nativeResidual)+" mass="+(latest==null?Double.NaN:latest.residual[latest.residual.length-1])+": "+failure.getMessage(),failure);
                }
            }
            double[] trfVector(){
                double[] z=new double[nk+y.length+1];System.arraycopy(u,0,z,0,nk);System.arraycopy(y,0,z,nk,y.length);z[z.length-1]=w;return z;
            }
            void installTrf(double[] z,SystemData state){
                System.arraycopy(z,0,u,0,nk);System.arraycopy(z,nk,y,0,y.length);w=z[z.length-1];latest=state;
            }
            // Reduced variables retain every original residual row; no equation is removed with a fixed column.
            BoundedLeastSquares.Result solveReflective(double[] base,boolean[] fixed,int reserve,String phase){
                int size=base.length,columns=0;for(boolean value:fixed)if(!value)columns++;
                int[] free=new int[columns];double[] seed=new double[columns],lo=new double[columns],hi=new double[columns];
                for(int c=0,next=0;c<size;c++)if(!fixed[c]){free[next]=c;seed[next]=base[c];lo[next]=c>=nk&&c<nk+y.length?0:Double.NEGATIVE_INFINITY;hi[next]=c>=nk&&c<nk+y.length?1:Double.POSITIVE_INFINITY;next++;}
                BoundedLeastSquares.Problem callback=new BoundedLeastSquares.Problem(){
                    @Override public BoundedLeastSquares.Evaluation evaluate(double[] reduced){
                    double[] z=base.clone();for(int c=0;c<free.length;c++)z[free[c]]=reduced[c];
                    SystemData state=system(Arrays.copyOf(z,nk),Arrays.copyOfRange(z,nk,nk+y.length),z[z.length-1]);
                    double[][] jac=new double[state.residual.length][free.length];
                    for(int r=0;r<jac.length;r++)for(int c=0;c<free.length;c++)jac[r][c]=state.jacobian[r][free[c]];
                    return new BoundedLeastSquares.Evaluation(state.residual,jac,state);
                    }
                    @Override public boolean ready(double[] reduced,BoundedLeastSquares.Evaluation accepted){
                        double[] z=base.clone();for(int c=0;c<free.length;c++)z[free[c]]=reduced[c];
                        ReflectiveClassification classification=conservativeProfile
                            ?(nativePolish?conservativeInteriorClassification(z,(SystemData)accepted.context())
                                :conservativeEndpointClassification(z,(SystemData)accepted.context(),fixed))
                            :classifyReflective(z,(SystemData)accepted.context(),fixed);
                        return classification.changes>0||classification.maskChanges>0;
                    }
                    @Override public double tolerance(){return nativePolish?Math.ulp(1d):BoundedLeastSquares.Problem.super.tolerance();}
                };
                int remaining=SALE_PLAN_ATTEMPTS-attempts-reserve;
                need(remaining>=1,"no reflective evaluation budget after final certificate reserve");
                BoundedLeastSquares.Result result=BoundedLeastSquares.solve(callback,seed,lo,hi,remaining);
                double[] accepted=base.clone();for(int c=0;c<free.length;c++)accepted[free[c]]=result.x()[c];
                installTrf(accepted,(SystemData)result.evaluation().context());

                return result;
            }
            private record ReflectiveClassification(int[] action,int changes,boolean[] interiors,int maskChanges) { }
            ReflectiveClassification reflectiveClassification(double[] z,SystemData accepted,int[] action,int changes){
                boolean[] proposed=new boolean[y.length];int maskChanges=0;
                if(nativePolish)for(int b=0;b<y.length;b++){
                    int j=buyers[b];double coordinate=z[nk+b],q=accepted.q[j],cap=availableCapacity(accepted.demand[j]);
                    proposed[b]=action[b]==-1&&accepted.faces[b]<0&&coordinate>0&&coordinate<1&&q>0&&hasRoom(q,cap,t.unitsPerTonne)
                        &&Math.abs(accepted.fbRows[b])<=RESOLVE_TOL&&Math.abs((accepted.buyer[j]-phi*fc[j])/priceScale-z[z.length-1])<=RESOLVE_TOL;
                }
                for(int b=0;b<y.length;b++)if(proposed[b]!=interior[b])maskChanges++;
                return new ReflectiveClassification(action,changes,proposed,maskChanges);
            }
            boolean finiteReflectiveEligibility(SystemData accepted){
                if(!(Double.isFinite(accepted.merit)&&Double.isFinite(accepted.nativeResidual)&&Double.isFinite(accepted.residual[accepted.residual.length-1])))return false;
                for(int j:t.users){double q=accepted.q[j],cap=availableCapacity(accepted.demand[j]);if(!(q>=0&&q<=cap&&monthly(q,t.unitsPerTonne)<=monthly(cap,t.unitsPerTonne)))return false;}
                return true;
            }
            // Pure accepted-state arithmetic in every phase. Numerical readiness never certifies a quote.
            ReflectiveClassification classifyReflective(double[] z,SystemData accepted,boolean[] fixed){
                int[] action=new int[y.length];Arrays.fill(action,-1);int changes=0;
                // A wrong fixed face must release even while physical or mass trial eligibility is false.
                for(int b=0;b<y.length;b++)if(fixed[nk+b]&&!boundCompatible(accepted.buyer[buyers[b]],phi*fc[buyers[b]],z[z.length-1],(int)z[nk+b])){
                    action[b]=-2;changes++;
                }
                if(changes>0)return reflectiveClassification(z,accepted,action,changes);
                // Finite systems may propose numerical faces before global physical convergence.
                if(!finiteReflectiveEligibility(accepted))return reflectiveClassification(z,accepted,action,0);
                // Literal current endpoints stay free: only a bit-changing projection fixes a new column.
                for(int b=0;b<y.length;b++)if(!fixed[nk+b]){
                    double endpoint=reflectiveEndpoint(z,accepted,b);
                    if(Double.doubleToRawLongBits(z[nk+b])!=Double.doubleToRawLongBits(endpoint)){action[b]=(int)endpoint;changes++;}
                }
                return reflectiveClassification(z,accepted,action,changes);
            }
            double reflectiveEndpoint(double[] z,SystemData accepted,int b){
                int j=buyers[b];double level=z[z.length-1],endpoint=Math.max(0,Math.min(1,z[nk+b]+(accepted.buyer[j]-phi*fc[j])/priceScale-level));
                return (endpoint==0||endpoint==1)&&boundCompatible(accepted.buyer[j],phi*fc[j],level,(int)endpoint)?endpoint:z[nk+b];
            }
            SaleReply reflectiveReply(SaleReply r){return new SaleReply(r.tonnes,r.raw,r.buyer,r.supplier,r.maker,r.phat,r.next,attempts,r.residual,r.tail,r.demand,r.plan);}
            void applyReflectiveClassification(double[] z,ReflectiveClassification classification,boolean[] fixed,String phase,int reserve){
                // One shared operation pays for the applied classification/restart. Keep the next initial evaluation and final certificate.
                need(attempts<=SALE_PLAN_ATTEMPTS-reserve-2,"reflective classification restart cannot fit the initial evaluation and final certificate; count="+attempts);
                count();

                for(int b=0;b<y.length;b++){
                    int action=classification.action[b];
                    if(action==-1)continue;

                    if(action==-2){fixed[nk+b]=false;face[b]=-1;}
                    else{z[nk+b]=action;fixed[nk+b]=true;face[b]=action;}
                }
                System.arraycopy(classification.interiors,0,interior,0,interior.length);
                // Install coordinates only; the next charged system() builds their matching accepted context.
                System.arraycopy(z,0,u,0,nk);System.arraycopy(z,nk,y,0,y.length);w=z[z.length-1];
            }
            SaleReply iterateReflective(){
                // Same query only: the general constructor seed; only the single attempt count transferred.
                final double[] originalSeed=trfVector().clone();
                boolean[] fixed=new boolean[nk+y.length+1];int phase=0;
                while(true){
                    double numericalTolerance=(nativePolish?1:10)*Math.ulp(1d);
                    BoundedLeastSquares.Result stopped=solveReflective(trfVector(),fixed,1,phase==0?"cold":(nativePolish?"native-interior-":"active-face-")+phase);
                    SaleReply r=finish(f,latest.q,latest.ph,attempts,latest.nativeResidual,1);
                    if(certificate(r))return reflectiveReply(r);
                    double[] z=trfVector();ReflectiveClassification classification=classifyReflective(z,latest,fixed);
                    if(classification.changes==0&&classification.maskChanges==0&&!nativePolish&&certificatePhysical!=null
                        &&r.residual<=RESOLVE_TOL&&certificatePhysical.maker<=RESOLVE_TOL&&certificatePhysical.country<=RESOLVE_TOL
                        &&Math.abs(StaticFill.accurateSum(r.tonnes)/x-1)<=SALE_MASS_TOL&&exactReflectiveCaps(latest)){
                        nativePolish=true;
                        classification=classifyReflective(z,latest,fixed);
                    }
                    if(classification.changes==0&&classification.maskChanges==0){
                        if(allBoundWrongMassEligible(latest)){
                            if(reseeds>0){
                                need(sameQueryRestarts==0&&attempts<=SALE_PLAN_ATTEMPTS-4,
                                    "repeated all-bound wrong-mass state cannot fit one same-query reset, initial evaluation and two certificate reserves; count="+attempts);
                                return restartConservative(originalSeed,fixed,stopped,numericalTolerance,"repeated-all-bound-wrong-mass");
                            }
                            reseedCurrentQuote(fixed,phase);phase++;continue;
                        }
                        if(finiteReflectiveEligibility(latest)&&!nativeKkt(r)){
                            need(attempts<=SALE_PLAN_ATTEMPTS-4,"basis escape cannot fit one trial, applied event, next initial evaluation and final certificate; count="+attempts);
                            boolean savedNativePolish=nativePolish;boolean[] savedInteriors=interior.clone();
                            SystemData savedLatest=latest;Physical savedPhysical=certificatePhysical;
                            nativePolish=false;Arrays.fill(interior,false);
                            SystemData escaped=escapeBasis(latest,r);
                            if(escaped!=null){
                                count();

                                Arrays.fill(fixed,false);
                                for(int b=0;b<y.length;b++){
                                    int acceptedFace=escaped.faces[b];
                                    if((acceptedFace==0||acceptedFace==1)&&y[b]==acceptedFace)fixed[nk+b]=true;
                                }
                                phase++;
                                continue;
                            }
                            nativePolish=savedNativePolish;System.arraycopy(savedInteriors,0,interior,0,interior.length);
                            latest=savedLatest;certificatePhysical=savedPhysical;
                        }
                        if((stopped.status()==3||stopped.status()==4)&&stopped.optimality()>numericalTolerance){
                            need(sameQueryRestarts==0&&attempts<=SALE_PLAN_ATTEMPTS-4,
                                "nonstationary tiny-step stop cannot fit one same-query reset, initial evaluation and two certificate reserves; count="+attempts);
                            return restartConservative(originalSeed,fixed,stopped,numericalTolerance,"nonstationary-tiny-step-no-classification");
                        }
                        throw reflectiveFailure();
                    }
                    applyReflectiveClassification(z,classification,fixed,Integer.toString(phase),1);phase++;
                }
            }
            // The conservative profile never reuses another response or starts another query budget.
            SaleReply restartConservative(double[] originalSeed,boolean[] fixed,BoundedLeastSquares.Result stopped,double tolerance,String reason){
                count();sameQueryRestarts++;
                Arrays.fill(fixed,false);Arrays.fill(face,-1);Arrays.fill(interior,false);
                nativePolish=false;conservativeProfile=true;
                latest=null;certificatePhysical=null;pivotSignatures.clear();
                double[] reset=originalSeed.clone();
                System.arraycopy(reset,0,u,0,nk);System.arraycopy(reset,nk,y,0,y.length);w=reset[reset.length-1];

                SaleReply r;int endpointPhase=0;
                while(true){
                    solveReflective(trfVector(),fixed,2,endpointPhase==0?"conservative-cold":"conservative-active-face-"+endpointPhase);
                    r=finish(f,latest.q,latest.ph,attempts,latest.nativeResidual,1);
                    if(certificate(r))return reflectiveReply(r);
                    double[] z=trfVector();ReflectiveClassification classification=conservativeEndpointClassification(z,latest,fixed);
                    if(classification.changes==0&&classification.maskChanges==0)break;
                    applyReflectiveClassification(z,classification,fixed,"conservative-endpoint-"+endpointPhase++,2);
                }
                // One original-compatible endpoint projection; every residual row remains in the solve.
                if(conservativePhysicalReady(r)&&!nativeKkt(r)){
                    double[] z=trfVector();int changed=0;
                    for(int b=0;b<y.length;b++){
                        if(Math.abs(latest.fbRows[b])>RESOLVE_TOL)continue;
                        int j=buyers[b];double endpoint=Math.max(0,Math.min(1,z[nk+b]+(r.buyer[j]-phi*fc[j])/priceScale-w));
                        if((endpoint==0||endpoint==1)&&boundCompatible(r.buyer[j],phi*fc[j],w,(int)endpoint)&&Double.doubleToRawLongBits(z[nk+b])!=Double.doubleToRawLongBits(endpoint)){z[nk+b]=endpoint;fixed[nk+b]=true;changed++;}
                    }
                    if(changed>0){
                        need(attempts<=SALE_PLAN_ATTEMPTS-3,"conservative endpoint projection cannot fit its charge, initial evaluation and final certificate; count="+attempts);
                        count();

                        solveReflective(z,fixed,1,"conservative-endpoint-polish");
                        r=finish(f,latest.q,latest.ph,attempts,latest.nativeResidual,1);
                        if(certificate(r))return reflectiveReply(r);
                    }
                }
                // The inherited strict native-currency polish is eligible only after all original physical checks.
                if(conservativePhysicalReady(r)&&!nativeKkt(r)){
                    nativePolish=true;int phase=0;
                    while(true){
                        ReflectiveClassification classification=conservativeInteriorClassification(trfVector(),latest);
                        if(classification.maskChanges==0)break;
                        need(attempts<=SALE_PLAN_ATTEMPTS-3,"conservative native mask change cannot fit its charge, initial evaluation and final certificate; count="+attempts);
                        count();System.arraycopy(classification.interiors,0,interior,0,interior.length);

                        solveReflective(trfVector(),fixed,1,"conservative-native-interior-"+phase++);
                        r=finish(f,latest.q,latest.ph,attempts,latest.nativeResidual,1);
                        if(certificate(r))return reflectiveReply(r);
                        if(!conservativePhysicalReady(r)||nativeKkt(r))break;
                    }
                }
                throw new IllegalStateException("same-query conservative profile failed original certificate; no further restart; "+reflectiveFailure().getMessage());
            }
            // Numerical endpoint events are scheduled only near mass balance; releases remain unconditional.
            ReflectiveClassification conservativeEndpointClassification(double[] z,SystemData accepted,boolean[] fixed){
                ReflectiveClassification classification=classifyReflective(z,accepted,fixed);
                if(finiteReflectiveEligibility(accepted)
                    &&Math.abs(StaticFill.accurateSum(accepted.q)/x-1)<=RESOLVE_TOL)return classification;
                int[] action=classification.action.clone();int releases=0;
                for(int b=0;b<action.length;b++)if(action[b]==-2)releases++;else action[b]=-1;
                return new ReflectiveClassification(action,releases,interior.clone(),0);
            }
            ReflectiveClassification conservativeInteriorClassification(double[] z,SystemData accepted){
                int[] action=new int[y.length];Arrays.fill(action,-1);
                return reflectiveClassification(z,accepted,action,0);
            }
            boolean conservativePhysicalReady(SaleReply r){
                return certificatePhysical!=null&&latest.nativeResidual<=RESOLVE_TOL&&r.residual<=RESOLVE_TOL
                    &&certificatePhysical.maker<=RESOLVE_TOL&&certificatePhysical.country<=RESOLVE_TOL
                    &&Math.abs(StaticFill.accurateSum(r.tonnes)/x-1)<=SALE_MASS_TOL&&exactReflectiveCaps(latest);
            }
            boolean exactReflectiveCaps(SystemData accepted){
                for(int j:t.users){double q=accepted.q[j],cap=availableCapacity(accepted.demand[j]);if(!(q>=0&&q<=cap&&monthly(q,t.unitsPerTonne)<=monthly(cap,t.unitsPerTonne)))return false;}
                return true;
            }
            IllegalStateException reflectiveFailure(){
                return new IllegalStateException("native reflective candidate "+t.good+" failed original certificate; count="+attempts+" physical="+latest.nativeResidual+" mass="+latest.residual[latest.residual.length-1]+" FB="+latest.complementarity);
            }
            boolean nativeKkt(SaleReply r){
                if(r.next<0)return false;
                for(int j:buyers){boolean above=sameNativeBid(r.buyer[j],phi*fc[j],r.buyer[r.next],phi*fc[r.next]);
                    boolean below=sameNativeBid(r.buyer[r.next],phi*fc[r.next],r.buyer[j],phi*fc[j]);
                    double q=r.tonnes[j],cap=availableCapacity(r.demand[j]);if(!(q>=0&&q<=cap&&monthly(q,t.unitsPerTonne)<=monthly(cap,t.unitsPerTonne)))return false;boolean room=hasRoom(q,cap,t.unitsPerTonne);
                    if(!(q==0?below:!room?above:above&&below))return false;}
                return true;
            }
            boolean certificate(SaleReply r){
                count();Physical p=physical(r.tonnes,r.phat,r.demand);certificatePhysical=p;
                if(!(r.residual<=RESOLVE_TOL&&p.maker<=RESOLVE_TOL&&p.country<=RESOLVE_TOL)){return false;}
                if(!(Math.abs(StaticFill.accurateSum(r.tonnes)/x-1)<=SALE_MASS_TOL)){return false;}
                for(int j:t.users){double q=r.tonnes[j],cap=availableCapacity(r.demand[j]);
                    if(!(q>=0&&q<=cap&&monthly(q,t.unitsPerTonne)<=monthly(cap,t.unitsPerTonne))){return false;}}
                boolean certified=nativeKkt(r);

                return certified;
            }
        }

        double share(int i,int j) {
            double pair=i==j?t.ownX[j]:0;
            if(i!=j)for(int k=t.bStart[j];k<t.bStart[j+1];k++)if(t.bMaker[k]==i){pair=t.bX[k];break;}
            double receipts=t.received(j,power,zero,0);
            return receipts>0?pair*power[i]*1000/(p0[i]*receipts):0;
        }
        private record Quotes(double[] maker,double[] buyer,int[] supplier) { }
        /** Current native quotes without manufacturing a physical delivery. */
        Quotes quotes(Fill f,double[] ph,double responseScale,boolean empty) {
            double[] maker=pJan.clone(),buyer=new double[t.n];int[] supplier=new int[t.n];
            Arrays.fill(buyer,Double.POSITIVE_INFINITY);Arrays.fill(supplier,-1);
            for(int i:t.makers)maker[i]=empty?pJan[i]:Math.max(0,pJan[i]+responseScale*(t.v[i]*ph[i]-p0[i]));
            for(int j:f.sBuyer)for(int i:t.makers){double landed=maker[i]+phi*fp[i*t.n+j];if(landed<buyer[j]){buyer[j]=landed;supplier[j]=i;}}
            return new Quotes(maker,buyer,supplier);
        }
        SaleReply finish(Fill f,double[] q,double[] ph,int passes,double residual,double responseScale) {
            boolean empty=true;for(double v:q)if(v!=0){empty=false;break;}
            Quotes quotes=quotes(f,ph,responseScale,empty);
            double[] actual=empty?demand:actualDemand(ph);
            double raw=Double.NEGATIVE_INFINITY;int next=-1;
            for(int j:f.sBuyer)if(hasRoom(q[j],availableCapacity(actual[j]),t.unitsPerTonne)&&quotes.buyer[j]-phi*fc[j]>raw){raw=quotes.buyer[j]-phi*fc[j];next=j;}
            double[] caps=new double[f.ns];for(int k=0;k<f.ns;k++)caps[k]=availableCapacity(actual[f.sBuyer[k]]);
            return new SaleReply(q,raw,quotes.buyer,quotes.supplier,quotes.maker,ph,next,passes,residual,false,actual,new StaticFill(f.sell.net,f.sell.slope,caps,f.ns));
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
            return kernel.nativeSale(this,x);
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

    /** Actual-tonne-weighted native netback and January gross price; independent quotes use the booked NEXT domain. */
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
    private YearSolve pending;
    private Work preparationWork;
    private int lastPreparationMonth;
    private boolean preparationAborted;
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

    /** The national chain's working prices, scales and input costs, in dependency order. */
    private final class YearSolve {
        final SolveKey key;
        final double[] growth, prices, scales;
        final int[] sweeps;
        final double[][] seen = new double[goodCount][];
        int next;
        long preparationNanos, cityPreparationNanos;
        private WorldMarket city;
        private Curve[] cityCurves;
        private int cityMonth;

        YearSolve(SolveKey key, double[] growth, double[] prices, double[] scales, int[] sweeps) {
            this.key = key;
            this.growth = growth;
            this.prices = prices;
            this.scales = scales;
            this.sweeps = sweeps;
        }

        /** Finishes each good before its children read it. False if preparation encounters a diagnostic. */
        boolean advance(int goods, Work scratch) {
            WorldChain chain = base.chain;
            int stop = Math.min(chain.order.length, next + goods);
            for (; next < stop; next++) {
                int gi = chain.order[next];
                Traded t = base.traded[gi];
                double target = level(nations, priceIdx[base.ownLevelGood(gi)], key.year(), baseYearRead());
                double[] slice = new double[n];
                System.arraycopy(prices, gi * n, slice, 0, n);
                if (!chain.made(gi)) {
                    // Last year's anchor move: the saved prices are last year's anchored ones, their mean over last year's level.
                    double xStart = 0;
                    if (key.warmYear() >= 0) {
                        double mean = 0;
                        for (int i : t.makers) mean += t.w[i] * slice[i];
                        double move = log(mean / level(nations, priceIdx[gi], key.warmYear(), baseYearRead()));
                        xStart = Double.isFinite(move) ? move : 0;
                        base.moveOntoLevel(gi, slice, scales, gi, target);
                    }
                    sweeps[gi] = solve(t, growth, null, true, target, SOLVE_TOL, slice, scales, gi, scratch);
                    if (sweeps[gi] < 0) return false;
                    base.anchor(gi, slice, scales, gi, target, xStart);
                } else {
                    boolean ownPart = chain.own[gi] > 0;
                    if (key.warmYear() >= 0 && ownPart) base.moveOntoLevel(gi, slice, scales, gi, target);
                    sweeps[gi] = ownPart ? solve(t, growth, null, true, target, SOLVE_TOL, slice, scales, gi, scratch) : 0;
                    if (sweeps[gi] < 0) return false;
                    base.price(gi, slice, prices, seen, nations, key.year(), false);
                }
                System.arraycopy(slice, 0, prices, gi * n, n);
            }
            return true;
        }

        private boolean cityMatches() {
            return city != null && city.legs == legs && city.holds == holds;
        }

        private WorldMarket readyCity() {
            return cityMonth == 12 && cityMatches() ? city : null;
        }

        /** October derives the city view, then November and December make its offers and curves. */
        boolean advanceCity(int month) {
            if (month == 10) {
                city = new WorldMarket(base, nations);
                city.legs = legs;
                city.holds = holds;
                city.year = key.year();
                city.phat = prices;
                city.lambda = scales;
                city.gHat = growth;
                city.deriveSolution();
                city.hold();
                cityCurves = new Curve[goodCount];
            } else if (month > 10 && month == cityMonth + 1 && cityMatches()) {
                int half = Math.ceilDiv(goodCount, 2);
                if (month == 11) {
                    city.buildFillsAndCurves(cityCurves, 0, half);
                } else {
                    city.buildFillsAndCurves(cityCurves, half, goodCount);
                    city.publishCurves(cityCurves);
                }
            } else {
                return false;
            }
            cityMonth = month;
            return true;
        }
    }

    private SolveKey solveKey(int target) {
        long start = year < 0 ? 0 : fingerprint(phat, lambda);
        return new SolveKey(base, nations.path(), nations.seed(), target, year, start);
    }

    /**
     * Prepares next January on the month's own thread. Eight months work through the national chain, then three can build the city view.
     * The year's figures are append-only in Nations. Wait until the path already has them, so preparing cannot extend the city's path.
     */
    void advanceNextYear(int month) {
        int calendarMonth = CityCalendar.monthOfYear(month);
        if (month == lastPreparationMonth || year != Nations.yearOf(month) || calendarMonth == 1 || preparationAborted) return;
        lastPreparationMonth = month;
        long t0 = System.nanoTime();
        int target = year + 1;
        if (!nations.hasYear(Math.max(target, baseYearRead()))) return;
        // solveYear and restore discard pending before they can change the warm arrays.
        SolveKey key = pending == null ? solveKey(target) : pending.key;
        synchronized (SOLVES) {
            if (SOLVES.containsKey(key)) return; // containsKey leaves the eviction order alone.
        }
        if (pending == null) {
            pending = new YearSolve(key, growth(nations, target, baseYearRead(), n), phat.clone(), lambda.clone(), passes.clone());
            if (preparationWork == null) preparationWork = new Work(n, true);
        }
        if (pending.next == base.chain.order.length) {
            if (pending.advanceCity(calendarMonth)) pending.cityPreparationNanos += System.nanoTime() - t0;
        } else if (pending.advance(Math.ceilDiv(goodCount, 8), preparationWork)) {
            pending.preparationNanos += System.nanoTime() - t0;
        } else {
            pending = null;
            preparationAborted = true;
        }
    }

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
        YearSolve prepared = pending;
        pending = null;
        preparationAborted = false;
        long t0 = System.nanoTime();
        long preparationNanos = 0;
        WorldMarket city = null;
        double[] g = growth(nations, year, baseYearRead(), n);
        SolveKey key = solveKey(year);
        Solved hit;
        synchronized (SOLVES) {
            hit = SOLVES.get(key);
        }
        if (hit != null) {
            phat = hit.prices().clone();
            lambda = hit.scales().clone();
            passes = hit.passes().clone();
        } else {
            YearSolve solve;
            if (prepared != null && prepared.key.equals(key) && Arrays.equals(prepared.growth, g)) {
                solve = prepared;
                preparationNanos = prepared.preparationNanos;
                city = prepared.readyCity();
                if (city != null) preparationNanos += prepared.cityPreparationNanos;
            } else {
                solve = new YearSolve(key, g, phat, lambda, passes);
            }
            solve.advance(goodCount, work);
            phat = solve.prices;
            lambda = solve.scales;
            passes = solve.sweeps;
            synchronized (SOLVES) {
                SOLVES.put(key, new Solved(phat.clone(), lambda.clone(), passes.clone()));
            }
        }
        gHat = g;
        this.year = year;
        if (city == null) {
            deriveSolution();
            fillsFresh = false;
            refill();
        } else {
            adoptCityView(city);
        }
        solveNanos = System.nanoTime() - t0 + preparationNanos;
    }

    /** The year solved, -1 before the first. */
    public int solvedYear() { return year; }

    /** The time the last solveYear took, milliseconds, including any preparation it used. */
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

    private void adoptCityView(WorldMarket city) {
        price = city.price;
        demand = city.demand;
        supply = city.supply;
        elastic = city.elastic;
        aSolved = city.aSolved;
        phiSolved = city.phiSolved;
        met = city.met;
        heldView = city.heldView;
        heldMove = city.heldMove;
        fills = city.fills;
        publishCurves(city.curves);
    }

    private void refill() {
        if (year < 0 || fillsFresh) return;
        hold();
        Curve[] made = new Curve[goodCount];
        buildFillsAndCurves(made, 0, goodCount);
        publishCurves(made);
    }

    /** Each fill and its immutable curve read only this good's entries after hold(). */
    private void buildFillsAndCurves(Curve[] made, int from, int to) {
        for (int gi = from; gi < to; gi++) {
            Traded t = base.traded[gi];
            double phi = Double.isNaN(t.phi) ? PHI_FALLBACK : t.phi;
            Fill f = fill(gi, met[gi], demand[gi], supply[gi], phi);
            // The nations' buyers meet the nations' prices: a held good's view is the city's alone.
            f.nationsBuyer = met[gi] == price[gi] ? f.buyerPrice : cheapestBuyerPrices(t, price[gi], phi, null);
            fills[gi] = f;
        }
        for (int gi = from; gi < to; gi++) {
            Traded t = base.traded[gi];
            if (!Double.isNaN(t.sigma)) made[gi] = new Curve(t.good, t.sigma, t.unitsPerTonne, worldUse(gi), n, fills[gi], met[gi].clone());
        }
    }

    private void publishCurves(Curve[] made) {
        // Published whole, so the screen reads either the last rebuild or this one, never half of one (WN6).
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

    /** Each buyer's cheapest landed price, recording its first supplier at that price when binder is supplied. */
    private double[] cheapestBuyerPrices(Traded t, double[] p, double phi, int[] binder) {
        double[] fp = legs.fp(), b = new double[n];
        Arrays.fill(b, Double.POSITIVE_INFINITY);
        for (int k : t.makers) {
            double pk = p[k];
            int row = k * n;
            for (int j : t.users) {
                double c = pk + phi * fp[row + j];
                if (c < b[j]) {
                    b[j] = c;
                    if (binder != null) binder[j] = k;
                }
            }
        }
        return b;
    }

    /** One good's sorted sides at the site, for mill prices p, demand d and supply s (tonnes a year). */
    private Fill fill(int gi, double[] p, double[] d, double[] s, double phi) {
        Traded t = base.traded[gi];
        Fill f = new Fill();
        double[] fc = legs.fc();
        int[] binder = new int[n];
        double[] b = cheapestBuyerPrices(t, p, phi, binder);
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
        pending = null;
        preparationAborted = false;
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

    /** A snapshot of the progress and a check of whether these prices became the live prices. */
    record Preparation(int goods, int cityMonth, java.util.function.BooleanSupplier published,
                       java.util.function.BooleanSupplier cityPublished) { }

    Preparation preparation() {
        double[] prices = pending == null ? null : pending.prices;
        Curve[] made = pending == null ? null : pending.cityCurves;
        return new Preparation(pending == null ? 0 : pending.next, pending == null ? 0 : pending.cityMonth,
                () -> phat == prices, () -> made != null && curves == made);
    }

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

    /** The check's fresh January-seeded, fixed-booking reference; supply scale stays held.
     * Only the independent reference's price state may receive a certified downward feasibility correction.
     * realised weights independently rebuilt current netbacks; price weights January gross quotes.
     */
    Resolved resolve(int gi, double x) {
        refill();
        Traded t=base.traded[gi]; Fill f=fills[gi];
        if(f.kernel==null)return resolveLegacy(gi,x);
        double phi=Double.isNaN(t.phi)?PHI_FALLBACK:t.phi;
        SaleReply booked=f.response(x);
        double step=f.ns>0?Math.max(0,booked.raw):Double.NaN;
        // Freeze the actual booking and its discrete NEXT domain before the independent price solve.
        double[] q=booked.tonnes.clone(),carve=new double[n];
        double[] bookedDemand=booked.demand;
        boolean[] bookedRoom=new boolean[n];
        for(int j:f.sBuyer)bookedRoom[j]=q[j]*t.unitsPerTonne/12<((1-RESOLVE_FLOOR)*bookedDemand[j])*t.unitsPerTonne/12;
        int served=0;
        for(int j:t.users){carve[j]=q[j]/t.d0[j];if(q[j]>0)served++;}
        double[] start=new double[n];System.arraycopy(phat,gi*n,start,0,n);
        double[] lam1={lambda[gi]},growth=null;
        if(base.chain.made(gi)){
            lam1[0]=1;growth=new double[n];
            for(int i:t.makers){double ph=phat[gi*n+i];growth[i]=supply[gi][i]*t.v[i]*ph/1000/(t.make[i]*exp((1+SUPPLY_ELASTICITY)*log(ph)));}
        }
        Work w=new Work(n);
        int sweeps=solve(t,gHat,growth,carve,false,1,RESOLVE_TOL,start,lam1,0,w);
        if(sweeps>=SOLVE_MAX_PASSES||!(w.worst<=RESOLVE_TOL*1.0001))
            throw new IllegalStateException("native reference failed: "+t.good);
        int evaluations=sweeps+1;
        double[] currentDemand;
        while(true){
            if(++evaluations>SALE_PLAN_ATTEMPTS)throw new IllegalStateException("physical reference unavailable: reference budget");
            if(f.kernel!=null)currentDemand=f.kernel.actualDemand(start);
            else{
                double[] power=new double[n];currentDemand=new double[n];
                for(int i:t.makers)power[i]=StrictMath.pow(start[i],-t.eps);
                for(int j:t.users){double ces=t.ownPi[j]*power[j];for(int z=t.bStart[j];z<t.bStart[j+1];z++)ces+=t.bPi[z]*power[t.bMaker[z]];
                    currentDemand[j]=t.received(j,power,start,0)*gHat[j]*StrictMath.pow(ces,-(t.eps+1-DEMAND_ELASTICITY)/t.eps);}
            }
            double downward=0;boolean feasible=true;
            for(int j:t.users){
                double d=currentDemand[j],cap=availableCapacity(d);
                if(!(d>0)||!Double.isFinite(d)||!(q[j]>=0)||!Double.isFinite(q[j]))
                    throw new IllegalStateException("physical reference unavailable: "+t.good+" invalid current demand or delivery");
                if(q[j]>cap||monthly(q[j],t.unitsPerTonne)>monthly(cap,t.unitsPerTonne)){
                    feasible=false;
                    // D(exp(u-delta))=D(exp(u))*exp(DEMAND_ELASTICITY*delta).
                    downward=Math.max(downward,Math.nextUp(StrictMath.log1p((q[j]-cap)/cap)/DEMAND_ELASTICITY));
                }
            }
            if(feasible)break;
            if(f.kernel==null||!t.sellerValues||!(downward>=0)||!Double.isFinite(downward))
                throw new IllegalStateException("physical reference unavailable: "+t.good+" no original feasibility evaluation");
            double[] logs=new double[t.makers.length];
            for(int k=0;k<t.makers.length;k++){
                int i=t.makers[k];double before=log(start[i]);logs[k]=Math.nextDown(before-downward);
                start[i]=exp(logs[k]);
            }
            if(++evaluations>SALE_PLAN_ATTEMPTS)throw new IllegalStateException("physical reference unavailable: reference budget");
            NativeRepair original=new NativeRepair(t,gHat,growth,lam1[0],start);
            NativeRepair.Equations eq=original.equations(carve,logs,false);
            w.worst=0;for(double residual:eq.f())w.worst=Math.max(w.worst,Math.abs(StrictMath.expm1(residual)));
            if(!(w.worst<=RESOLVE_TOL*1.0001))
                throw new IllegalStateException("physical reference unavailable: "+t.good+" corrected native physical error "+w.worst);
        }
        double country=0;int rawOver=0,gameOver=0;
        for(int j:t.users){double d=currentDemand[j],cap=availableCapacity(d);
            country=Math.max(country,Math.max(0,q[j]/d-(1-RESOLVE_FLOOR)));
            if(q[j]>cap||monthly(q[j],t.unitsPerTonne)>monthly(cap,t.unitsPerTonne))
                throw new IllegalStateException("physical reference unavailable: "+t.good+" exact available capacity");
            if(q[j]>d)rawOver++;if(monthly(q[j],t.unitsPerTonne)>monthly(d,t.unitsPerTonne))gameOver++;
        }
        if(!(country<=RESOLVE_TOL)||rawOver>0||gameOver>0)
            throw new IllegalStateException("physical reference unavailable: "+t.good+" country="+country+" rawOver="+rawOver+" gameOver="+gameOver);
        if(f.kernel!=null){
            if(++evaluations>SALE_PLAN_ATTEMPTS)throw new IllegalStateException("physical reference unavailable: reference budget");
            SaleKernel.Physical physical=f.kernel.physical(q,start,currentDemand);
            if(!(physical.maker<=RESOLVE_TOL&&physical.country<=RESOLVE_TOL)||physical.rawOver>0||physical.gameOver>0)
                throw new IllegalStateException("physical reference unavailable: "+t.good+" independent original physical certificate");
            if(x>0&&x<=SALE_REACH*f.kernel.world&&!(Math.abs(StaticFill.accurateSum(q)/x-1)<=SALE_MASS_TOL))
                throw new IllegalStateException("physical reference unavailable: "+t.good+" full booked mass");
        }
        double[] fc=legs.fc(),fp=legs.fp(),b=new double[n],january=new double[n];
        int[] supplier=new int[n];Arrays.fill(b,Double.POSITIVE_INFINITY);Arrays.fill(january,Double.POSITIVE_INFINITY);
        for(int i:t.makers){
            if(!(start[i]>0)||!Double.isFinite(start[i]))throw new IllegalStateException("physical reference unavailable: invalid maker price");
            double p=f.kernel==null?t.v[i]*start[i]:Math.max(0,f.kernel.pJan[i]+(t.v[i]*start[i]-f.kernel.p0[i]));
            double jan=f.kernel==null?met[gi][i]:f.kernel.pJan[i];
            for(int j:t.users){double quote=p+phi*fp[i*n+j];if(quote<b[j]){b[j]=quote;supplier[j]=i+1;}
                january[j]=Math.min(january[j],jan+phi*fp[i*n+j]);}
        }
        double num=0,den=0,priceNum=0;
        for(int j:t.users)if(q[j]>0){
            if(!Double.isFinite(b[j])||!Double.isFinite(january[j]))throw new IllegalStateException("physical reference unavailable: invalid buyer quote");
            num+=q[j]*(b[j]-phi*fc[j]);den+=q[j];priceNum+=q[j]*january[j];
        }
        double marginal=Double.NEGATIVE_INFINITY;int next=-1;
        for(int k=0;k<f.ns;k++){int j=f.sBuyer[k];
            if(bookedRoom[j]&&b[j]-phi*fc[j]>marginal){marginal=b[j]-phi*fc[j];next=j;}}
        return new Resolved(step,den>0?num/den:Double.NaN,den>0?priceNum/den:servedPrice(gi,0),served,sweeps,marginal,next,next<0?0:supplier[next],start,q,currentDemand);
    }

    /** The original fixed-delivery diagnostic for worlds without native sale kernels. */
    private Resolved resolveLegacy(int gi, double x) {
        refill();
        Traded t = base.traded[gi];
        Fill f = fills[gi];
        double phi = Double.isNaN(t.phi) ? PHI_FALLBACK : t.phi;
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
        Work w = new Work(n);
        int sweeps = solve(t, gHat, growth, carve, false, 1, RESOLVE_TOL, start, lam1, 0, w);
        if(sweeps>=SOLVE_MAX_PASSES||!(w.worst<=RESOLVE_TOL*1.0001))
            throw new IllegalStateException("native reference failed: "+t.good);
        double[] p = new double[n];
        for (int i = 0; i < n; i++) p[i] = t.v[i]*start[i];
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
        {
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
            double cap=f.sell.cap[k];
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
