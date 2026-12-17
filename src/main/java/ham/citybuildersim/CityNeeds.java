package ham.citybuildersim;

import ham.citybuildersim.sectors.Haulage;

import java.util.ArrayList;
import java.util.List;

/**
 * NEEDS YOU, measured: everything with a lever, each against its own line, in
 * the order a city is built - the list the left panel's Summary prints, the
 * header's "Needs you" chip counts, and the Build tab's overview and its
 * suggestions read (0.7.24).
 *
 * WHY. The list was measured inside the interface (SummaryScreen.watchAll(),
 * since 2026-09-14), and 0.7.24's Build overview needed the same verdicts -
 * which need in a category is worst, and how bad - for its rings and for
 * the orders it suggests (BuildAdvice). A second copy of the thresholds in
 * the Build tab would have been a second scoring, and the two would have
 * disagreed the first time either was tuned; a scoring the interface alone
 * can run is one no harness can hold. So the measuring moved here, verbatim
 * - every line, every threshold, every reading and the order they are read
 * in - and the panel maps each need to the screen that answers it (its Go).
 * The interface's words for a figure (people, money, a wait) are passed in
 * as Words, so the readings on the panel are the ones it printed before;
 * PLAIN is the same shapes without the toolkit, for a harness.
 *
 * One row is new: FALLS DUE, the bottom strip's red maturity, which left the
 * frame in 0.7.24 (see fallsDue()). Since 0.7.45 another: PRICES, whether the
 * city still believes the central bank (prices()).
 *
 * Since 0.7.41 the rows that are a supply against a demand - power, water,
 * the road, care and the basic ladder - read what they serve (a school above
 * the ladder still reads its seats and, since 0.7.51, who would come and be
 * hired), and the one verdict every screen colours such a gauge by is here
 * too (SERVED, below). What is listed, and in what order, is still read on
 * the lines as they stood.
 *
 * Since UX4 (2026-11-30) every need has that verdict, a flag's and a stock's too
 * (Need.met()), and the needs sidebar's eleven circles are read here (rings(), at
 * the foot), so the sidebar, Build's rings and the Services rings show one share,
 * one colour and one word.
 *
 * Reads the city; changes nothing. Every figure is a getter the screens
 * already read.
 */
public final class CityNeeds {

    private CityNeeds() { }

    /** What a need is about - the measure the Build tab's advice and rings read. */
    public enum Kind {
        /** ROADS is the STREETS need since FR7 (2026-10-18): the access road; HIGHWAYS, below, is the through need. */
        POWER, WATER, ROADS, CARE, DEAD, PLOTS, BASIC_SCHOOLS, HIGHER_SCHOOL, CRIME, CELLS,
        HOMES, GROUND, BUILDERS, TREASURY, BANK, BORROWING, FALLS_DUE, PENSIONS, WAGES, BUDGET,
        /** Whether the city still believes the central bank (0.7.45): the anchor's row. */
        PRICES,
        /** The through trips with no highway to take them (FR7, 2026-10-18): the Elevated Highway's need, beside ROADS' streets. */
        HIGHWAYS,
        /** The people going short of food (HG1): the households' hunger, both halves. */
        FOOD,
        /** The people out of work (UX4): the sidebar's Jobs circle, never a NEEDS YOU row (jobs()). */
        JOBS,
        /** The city's own haulage (UX4): the sidebar's Freight circle, never a NEEDS YOU row (freight()). */
        FREIGHT;

        /** Whether it is a kind of the list's (measure()): all but the sidebar's own two. */
        public boolean listed() { return this != JOBS && this != FREIGHT; }
    }

    /** Where a need's fix is: the screen its row opens. */
    public enum Go {
        UTILITIES, ROADS, HEALTHCARE, EDUCATION, SAFETY, HOMES,
        LAND, BUILDERS, FINANCES, BANK, PENSIONS, WAGES, TAXES,
        /** Policy › Money › The policy rate (0.7.45). */
        MONEY,
        /** Build › Shops (HG1): FOOD when the shelves left the people short. */
        SHOPS,
        /** Policy › Promises › Food (HG1): FOOD when the people could not pay for a basket. */
        FOOD_PROMISE,
        /** The People page (UX4): the drawer's OUT OF WORK door, and the sidebar's Jobs circle. */
        JOBS,
        /** Infrastructure › Freight (UX4): the sidebar's Freight circle. */
        FREIGHT
    }

    /**
     * One thing being watched.
     *
     * @param level   0 fine, 1 near the line, 2 past it
     * @param near    how close to the yellow line, 0 to 1, and only meaningful
     *                at level 0 - it is what picks the "next to watch" line on
     *                a city with nothing wrong
     * @param value   the figure the level was read from
     * @param yellow  the line past which it is listed; red the line past
     *                which it is red; higherWorse which way "past" is. A flag
     *                carries 1 and 1, and its level is the flag's own; its
     *                value is the figure behind it where there is one (the
     *                unburied, the cash, the bank's strain), else 0.
     * @param care    the care type a CARE need is about, else NONE
     * @param school  the school a school need is about (the basic ladder's
     *                bottleneck for BASIC_SCHOOLS), else NONE
     * @param onSite  units on site of the buildings that answer it, for
     *                anybody's order; onSiteMonths the soonest of their waits
     * @param a       the reading's second figure where it has one: a higher
     *                school's seats, a network's supply, the road's capacity,
     *                a care's staffed places (the last two since 0.7.41); b
     *                its third, who would come and be hired, the demand,
     *                the load the road's curve reads, the people - so a
     *                served row is a over b. Since UX4 so are the homes (the
     *                households with the home they want, of all), the cells
     *                (the caught who were held, of the caught) and the dead
     *                (those a month dealt with, of them and the waiting); for JOBS
     *                the people out of work and the posts open, for FREIGHT
     *                the trucks and the trucks needed
     * @param wires   whether a POWER row reads the wires, not the plants:
     *                the wires' served share is the lower (powerPeak()), so the
     *                advice it feeds measures the grid's units (BuildAdvice.measureOf());
     *                false for every other row
     * @param struck  the level its figure was struck at, before a building on site eased the listing (onTheWay()): what its
     *                verdict is coloured by (met(), UX17), where level is what the list lists and orders it by
     * @param delivered the share of the load asked at the grid that the month's dispatch delivered (POWER's: powerDelivered());
     *                1 for every other row
     */
    public record Need(String label, String reading, int level, double near,
                       Kind kind, Go go, CareType care, EducationType school,
                       double value, double yellow, double red, boolean higherWorse,
                       long onSite, double onSiteMonths, double a, double b, boolean wires, int struck, double delivered) {

        /** A need as it is first struck: nothing on site has eased it, and no month's dispatch is read. */
        public Need(String label, String reading, int level, double near,
                    Kind kind, Go go, CareType care, EducationType school,
                    double value, double yellow, double red, boolean higherWorse,
                    long onSite, double onSiteMonths, double a, double b, boolean wires) {
            this(label, reading, level, near, kind, go, care, school, value, yellow, red, higherWorse,
                    onSite, onSiteMonths, a, b, wires, level, 1);
        }

        /** A need that reads no wires: every row but a POWER row the wires bind. */
        public Need(String label, String reading, int level, double near,
                    Kind kind, Go go, CareType care, EducationType school,
                    double value, double yellow, double red, boolean higherWorse,
                    long onSite, double onSiteMonths, double a, double b) {
            this(label, reading, level, near, kind, go, care, school, value, yellow, red, higherWorse,
                    onSite, onSiteMonths, a, b, false);
        }

        /** A need the city answers with a building of its own (BuildAdvice): roads, care, schools, police, cells, power and water. */
        public boolean cityBuilds() {
            switch (kind) {
                case POWER: case WATER: case ROADS: case HIGHWAYS: case CARE: case DEAD: case PLOTS:
                case BASIC_SCHOOLS: case HIGHER_SCHOOL: case CRIME: case CELLS:
                    return true;
                default:
                    return false;
            }
        }

        /**
         * What the row's figure serves, read the one way (0.7.41), for the
         * rows that are a supply against a demand - power, water, the road,
         * care and the schools - or null for the rest. The basic ladder's is
         * its bottleneck's own coverage, Education's; the others' are a over b.
         */
        public Served served() {
            switch (kind) {
                case BASIC_SCHOOLS:
                    return verdict(kind, care, value);
                case POWER:
                    return powerDelivered(verdict(kind, care, servedShare(a, b)), delivered);
                case WATER: case ROADS: case CARE: case HIGHER_SCHOOL:
                    return verdict(kind, care, servedShare(a, b));
                case HIGHWAYS:
                    return highwayVerdict(servedShare(a, b), value);
                case FREIGHT:
                    return CityNeeds.served(value, 0, FREIGHT_RED);
                default:
                    return null;
            }
        }

        /**
         * THE ONE VERDICT, for every kind with a share (UX4): how much of the
         * need is met, the state and the word - a served row's own (served());
         * for the rest the level its figure was struck at over the share its
         * line asks:
         *
         *   HOMES    the households with the home they want, of all;
         *   CELLS    the caught who were held, of the caught;
         *   DEAD     the dead a month dealt with, of them and the waiting;
         *   FOOD     the fed, over the share fed at the line;
         *   JOBS     the employed, over the share in work at the line;
         *   CRIME    the line, over the rate;
         *   PLOTS, GROUND   what is left, over the line.
         *
         * Null for a row that is not a need of the city's people or ground
         * (the money, the promises, the builders).
         *
         * EVERY PLACE READS IT (UX17, 2026-12-01): the sidebar's circle, Build's
         * ring, the page's figures and dots, and the alert's mark (Alerts), whose
         * red was the list's level - a red mark beside an amber "tight" circle for
         * a road at 104 to 111% served. Three things with it, each a colour one
         * place drew that the others did not:
         *
         * - a building on site changes no colour. It eases the LIST, red to amber
         *   (onTheWay(), 0.7.20); a served row's ring kept its colour since 0.7.41,
         *   a flag's and a stock's was eased with the list, and the Services page's
         *   crime was not. A verdict is of the figure (struck);
         * - crime above Canada's and a caught person not held are amber before the
         *   list names them (crimeLevel(), notHeldLevel(), the Services page's own
         *   since UX9), so a circle is not green "in hand" under an amber page;
         * - power's share is the smaller of the peak hour's and what the month's
         *   dispatch delivered (powerDelivered(), the page's own since UX9).
         */
        public Served met() {
            Served s = served();
            if (s != null) return s;
            double share;
            int at = struck;
            switch (kind) {
                case HOMES: case DEAD:  share = servedShare(a, b); break;
                case CELLS:             share = servedShare(a, b); at = Math.max(at, notHeldLevel(value)); break;
                case FOOD: case JOBS:   share = (1 - value) / (1 - yellow); break;
                case CRIME:             share = servedShare(yellow, value); at = Math.max(at, crimeLevel(value)); break;
                case PLOTS: case GROUND: share = yellow > 0 ? Math.max(0, value) / yellow : 1; break;
                default: return null;
            }
            // Nothing struck is met, whatever rounding left the pair; from 100% the worst a ring says is "tight", as a served row's.
            if (at == 0) share = Math.max(1, share);
            return new Served(share, at == 2 && share >= 1 ? 1 : at, at == 0 ? ENOUGH : share >= 1 ? TIGHT : SHORT);
        }

        /**
         * The row's colour on a screen (0.7.41): its verdict's (met(); a served
         * row's alone until UX4), so a gauge and its row read one colour
         * everywhere; the level of a row with no share.
         * What is listed and its order stay on level(); the alert row's red is this too since UX17.
         */
        public int verdictLevel() {
            Served s = met();
            return s == null || s.level() < 0 ? level : s.level();
        }

        Need withOnSite(String moreReading, long units, double months, int newLevel) {
            return new Need(label, reading + moreReading, newLevel, near, kind, go, care, school,
                    value, yellow, red, higherWorse, units, months, a, b, wires, struck, delivered);
        }

        /** The same row with its pair (UX4): what met() reads of a flag, and of a row built with none. */
        Need withPair(double have, double asked) {
            return new Need(label, reading, level, near, kind, go, care, school,
                    value, yellow, red, higherWorse, onSite, onSiteMonths, have, asked, wires, struck, delivered);
        }

        /** The same row read by the wires: powerPeak()'s answer, set on the POWER row after network() has built it. */
        Need byTheWires() {
            return new Need(label, reading, level, near, kind, go, care, school,
                    value, yellow, red, higherWorse, onSite, onSiteMonths, a, b, true, struck, delivered);
        }

        /**
         * The POWER row with the share of the month's load its dispatch delivered (UX17), said first in its reading where it is the
         * smaller of that and the peak hour's. Nothing left unserved is the row as it stood.
         */
        Need withDelivered(double share) {
            if (!(share < 1)) return this;
            String said = !(a > 0) || share > servedShare(a, b) ? reading : servedPct(share) + OF_THE_MONTH + " · " + reading;
            return new Need(label, said, level, near, kind, go, care, school,
                    value, yellow, red, higherWorse, onSite, onSiteMonths, a, b, wires, struck, share);
        }
    }

    /**
     * How the interface writes a figure, passed in so the readings are its
     * own: a headcount, an amount of money in the model's thousands, a short
     * number for a narrow cell, and a build time.
     */
    public interface Words {
        String people(double count);
        String money(double thousands);
        String shortNumber(double value);
        String monthsWait(double months);
    }

    /** The same four shapes without the toolkit (Formats), for a harness and a log. */
    public static final Words PLAIN = new Words() {
        @Override public String people(double count)       { return Formats.INSTANCE.count(count); }
        @Override public String money(double thousands)    { return Formats.INSTANCE.sum(thousands); }
        @Override public String shortNumber(double value) {
            if (value >= 1_000_000) return String.format("%.1fM", value / 1_000_000);
            if (value >= 10_000)    return String.format("%.0fk", value / 1_000);
            if (value >= 1_000)     return String.format("%.1fk", value / 1_000);
            return String.format("%.0f", value);
        }
        @Override public String monthsWait(double months) {
            if (Double.isNaN(months)) return "stalled";
            return months < 1 ? "under a month" : "~" + Formats.INSTANCE.count(months) + " mo";
        }
    };

    /* =====================================================================
       THE LINES. Per condition, not one rule, because the same percentage
       means different things: a city at 90% of its burial capacity is fine
       and a city at 90% of its water is not. As they stood in watchAll().
       ===================================================================== */

    /** A network is listed from three-quarters of its capacity, red once it is over. */
    public static final double NETWORK_YELLOW = .75, NETWORK_RED = 1;

    /** Power is listed once its firm supply leaves less than the reserve test's margin over the year's peak hour (PW3: 1 / (1 + PowerDispatch.RESERVE)), red once the peak hour is not covered (NETWORK_RED). */
    public static final double POWER_YELLOW = 1 / (1 + PowerDispatch.RESERVE);

    /** A network's yellow line: power's the reserve test's (PW3), water's the quarter in hand. */
    public static double networkYellow(Kind kind) { return kind == Kind.POWER ? POWER_YELLOW : NETWORK_YELLOW; }

    /**
     * THE HIGHWAYS ARE LISTED (FR7, 2026-10-18) once the through trips with no
     * highway to take them would fill this share of one more highway at free
     * flow: a highway is not built to stand idle, the railway's rule
     * (Freight.MIN_LINE_UTILISATION), so none is called for until it would
     * carry six tenths of its capacity from the day it opens. No population
     * gate is written: the need is the gate.
     */
    public static final double HIGHWAY_MIN_FILL = .60;

    /** ...and red once those trips would fill a whole highway: a highway's worth of through traffic is on the streets. */
    public static final double HIGHWAY_RED_FILL = 1.0;

    /** General care is watched hardest: it moves the sick rate. */
    public static final double GENERAL_YELLOW = .80, GENERAL_RED = .50;

    /** Childcare and senior care kill at the ends of life; a young city legitimately has neither for a while. */
    public static final double OTHER_CARE_YELLOW = .70, OTHER_CARE_RED = .40;

    /** Burial plots are watched once fewer than this many months are left. */
    public static final double PLOTS_WATCHED = 120;
    /** ...listed under two years of plots, red under six months. */
    public static final double PLOTS_YELLOW = 24, PLOTS_RED = 6;

    /** The basic ladder's bottleneck, its coverage (read as served since 0.7.41; "taught" until then). */
    public static final double SCHOOLS_YELLOW = .90, SCHOOLS_RED = .60;

    /** A school above the ladder: who would come and be hired (wanted(), 0.7.51; who would come until then) over its seats. */
    public static final double SEATS_YELLOW = 1.05, SEATS_RED = 2;

    /** A class's worth: fewer students than this the city would get and hire (would-be students until 0.7.51) and a school is not a row (measured: 3 would-be law students in a city of 1,650). */
    public static final double SEATS_FLOOR = 25;

    /** Crime against Canada's rate. */
    public static final double CRIME_YELLOW = 1.2, CRIME_RED = 1.5;

    /** The caught, not held. */
    public static final double CELLS_YELLOW = 1, CELLS_RED = 25;

    /**
     * The share of the people going short of food (HG1, HouseholdBalance.getHungerRate()): listed from a developed
     * country's very-low-food-security share (USDA ERS, 4.1% of US households in 2019), red from the famine line's
     * household share (IPC Phase 5: a fifth of households with an extreme lack of food).
     */
    public static final double HUNGER_YELLOW = .04, HUNGER_RED = .20;

    /**
     * The share of the labour force out of work (UX4; the People page's lines until then): under JOBLESS_SHORT nobody is
     * spare and the next building goes unstaffed, over JOBLESS_HIGH is high (Toronto runs 8.0% and Madrid 9.0%, the high end
     * of the big rich-country cities), and over JOBLESS_FAR - the share at which nobody moves here for work - far too many.
     */
    public static final double JOBLESS_SHORT = .03, JOBLESS_HIGH = .07, JOBLESS_FAR = Migration.ARRIVALS_STOP_OUT_OF_WORK;

    /** What is said where the share out of work is under JOBLESS_SHORT, so a new job has no one to fill it (TOUR1: it said "nobody spare"): the Jobs circle's reading, the OUT OF WORK tile's line and the People page's note read it. */
    public static final String NO_WORKERS_FREE = "no workers free";

    /** The verdict on a share out of work (UX4): 0 normal, 1 high or no workers free, 2 far too many - strictly past each line, as the People page always struck it. */
    public static int joblessLevel(double jobless) {
        return jobless > JOBLESS_FAR ? 2 : jobless > JOBLESS_HIGH || jobless < JOBLESS_SHORT ? 1 : 0;
    }

    /** The share of the city's own tonnes the trucks carry at or under which the sidebar's Freight circle is red (UX4): half of them left standing. */
    public static final double FREIGHT_RED = .50;

    /**
     * The sick rate, the share of the workforce off sick (0.7.28): the left
     * panel's OFF SICK lines (SummaryScreen's literals until then), here so
     * the Services screen colours the same figure by the same lines. Not a
     * NEEDS YOU row - OFF SICK is a symptom, with no lever of its own.
     */
    public static final double SICK_YELLOW = .06, SICK_RED = .12;

    /**
     * FALLS DUE (0.7.24): paper due within this many months is red, as the
     * bottom strip drew its maturity chip until it left the frame
     * (its maturity chip, FinancesScreen's until 0.7.32 and its urgency() since: gap <= 3
     * red, <= FALLS_DUE_SOON_MONTHS amber). The strip's
     * red rule only, as the brief asked.
     */
    public static final int FALLS_DUE_MONTHS = 3;

    /**
     * ...and paper due within this many months is amber: the strip's other
     * rule (gap <= 12), named in 0.7.32 so the Finances tab's NEXT DUE, its
     * book and its strip colour a maturity by one line. Not a NEEDS YOU row:
     * a year off is something to see coming, not something to do.
     */
    public static final int FALLS_DUE_SOON_MONTHS = 12;

    /**
     * DEBT SERVICE, A SHARE OF THE TAKE (0.7.32): what the city pays its
     * lenders against what it collects is comfortable under SERVICE_FELT,
     * felt from there, and constrained past SERVICE_CONSTRAINED - the bands
     * the Finances tab drew as literals (its SERVICE cell, its gauge and its
     * sentence) until 0.7.32, named so the three read one line. Not a NEEDS
     * YOU row: the market prices the city on its debt, and BORROWING is that.
     */
    public static final double SERVICE_FELT = .12, SERVICE_CONSTRAINED = .25;

    /**
     * A WALL ON THE LADDER (0.7.32): a calendar year whose payments - coupons
     * and principal - pass this share of a year of revenue is one a city
     * meets by refinancing before it arrives. The Finances tab's ladder page
     * raised its red alert at it (a literal until then); its hub's heaviest
     * year is tagged red past it. Not a NEEDS YOU row: FALLS DUE is the
     * maturity a player has to act on.
     */
    public static final double YEAR_WALL = .5;

    /** A debt-service share's band (0.7.32): 0 comfortable, 1 felt, 2 constrained; a share that is not a number is comfortable. */
    public static int serviceLevel(double share) {
        if (!(share > SERVICE_FELT)) return 0;
        return share > SERVICE_CONSTRAINED ? 2 : 1;
    }

    /* =====================================================================
       SERVED (0.7.41): ONE RULE FOR EVERY SERVICE GAUGE. Jerus, playing
       0.7.39: "some of the build stuff shows check no issues yet if you
       click general care is at 90%, additionally roads are at 180% bad,
       while general care 90% is bad, so its confusing to the player". Power,
       water and the road read as a load ("% used", "% full": over 100% was
       bad) and care as a cover ("% covered": under 100% was bad), and Build
       ticked care at 90% because 90% is past NEEDS YOU's line. His rule,
       asked which: every gauge shows how much of the need is met - SUPPLY
       OVER DEMAND, unclamped, "served" - and 100% means enough.

       ONE VERDICT, for every screen, on the lines above read the other way
       up: green, "enough", at 100% or more AND past the line NEEDS YOU lists
       the measure at (a network wants a quarter in hand, 1/NETWORK_YELLOW;
       the road 1/STRAINED; care's and the schools' lines are under 100%, so
       100% binds); red at or under its red line, struck as NEEDS YOU strikes
       it (a network at 1/NETWORK_RED, overloaded; the road at 1/FREE_FLOW,
       where its flow starts to fall - NEEDS YOU's red for it, the model's
       own; care at GENERAL_RED or OTHER_CARE_RED; the basic ladder at
       SCHOOLS_RED; a school above it at 1/SEATS_RED, seats for half of who
       would come and be hired); amber between - "short" under 100%, "tight"
       at 100% or more. What NEEDS YOU lists is untouched: its levels still
       decide what is listed, in what order, and the chip.

       NEVER RED FROM 100% (UX4, 2026-11-30; UX1's audit: "a red ring reads
       104%"). The road's red line is 1/FREE_FLOW, 111%, and a network's is
       100% itself, so a share that met the whole of its need drew a red ring.
       Red wants a share under 100% now: at 100% or more the worst a gauge
       says is "tight", in amber. The lines are as they were (servedLines()),
       and so is the list.
       ===================================================================== */

    /** The gauges' words (0.7.41), the same on every screen: what the figure is, and its verdict's three words. */
    public static final String SERVED = "served", SHORT = "short", TIGHT = "tight", ENOUGH = "enough";

    /** What the POWER row's share is read at (PW1; PW3 the year's peak hour): the firm supply against the peak hour's draw, not the month's average, so "48% served at the peak hour". */
    public static final String AT_THE_PEAK_HOUR = " at the peak hour";

    /** What the POWER row adds after AT_THE_PEAK_HOUR when the wires, not the plants, are what serves the least of the peak. */
    public static final String BY_THE_WIRES = " by the wires";

    /** What the POWER row's other share is (UX9, the page's; the row's since UX17): the load asked at the grid that the month's dispatch delivered. */
    public static final String OF_THE_MONTH = " of the month's load delivered";

    /**
     * The pair the POWER row reads: supply and demand in kW at the peak hour, and whether they are the wires'.
     *
     * @param wires true when the grid units' carry is what serves the lesser share of the peak
     */
    public record PowerPeak(double supply, double demand, boolean wires) { }

    /**
     * ASH1 finding 1: the POWER row's pair is the lesser of the plants and the wires. It read the plants alone: a town with
     * plants at 204% of the peak and wires at 79% (10,000 kW carried against 12,713 kW) read "204% served at the peak hour"
     * in green while 4.6% of the month went unserved. The two peaks are not computed alike, so they are compared by served
     * share, never by kW. A city drawing nothing keeps the average's pair (production, no demand): its row is the green "—".
     */
    public static PowerPeak powerPeak(Game game) {
        double[] plants = BuildAdvice.supplyDemand(game, BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), java.util.Map.of());
        if (!(plants[1] > 0)) return new PowerPeak(game.getServicesManager().getUtilitiesHandler().getProduction(), 0, false);
        double[] grid = BuildAdvice.supplyDemand(game, BuildAdvice.Measure.of(BuildAdvice.Kind.GRID), java.util.Map.of());
        return servedShare(grid[0], grid[1]) < servedShare(plants[0], plants[1])
                ? new PowerPeak(grid[0], grid[1], true) : new PowerPeak(plants[0], plants[1], false);
    }

    /**
     * One gauge, read the one way (0.7.41): its share served - supply over
     * demand, unclamped, +∞ when nothing is asked of it - its verdict's level
     * (0 green, 1 amber, 2 red; -1 none, for a gauge no line judges) and its
     * word (null with no verdict).
     */
    public record Served(double share, int level, String word) {
        /** Green: 100% or more and off NEEDS YOU's list. */
        public boolean enough() { return level == 0; }

        /**
         * The words under its ring, the same on every screen (UX4): "served,
         * enough", "served, tight", or "short" - never "served" under a ring
         * that is short ("served, short" until then), nor where what is served
         * is under the whole of it (the through trips no highway is wanted for
         * yet: "enough"). With no verdict, "served" from 100% and nothing under it.
         */
        public String words() {
            if (word == null) return share >= 1 ? SERVED : "";
            return share >= 1 ? SERVED + ", " + word : word;
        }

        /** ...and the figure in it (UX4): its share, or a dash where a share under 100% is enough (no highway is wanted yet), so no full green ring reads 0%. */
        public String figure() { return level == 0 && share < 1 ? "—" : servedPct(share); }

        /** ...and those words before a line's own, " · " between them; nothing where it has none. */
        public String opens() {
            String said = words();
            return said.isEmpty() ? "" : said + " · ";
        }

        /**
         * How much of its ring is drawn (UX4), 0 to 1: all of it while the
         * need is met, its share while it is short - at most SHORT_ARC, so a
         * ring at 99.8% shows its gap and is not read as a full one.
         */
        public double arc() {
            if (Double.isNaN(share)) return 0;
            if (level == 0 || share >= 1) return 1;
            return Math.max(0, Math.min(SHORT_ARC, share));
        }
    }

    /** The most of its ring a short need draws (UX4): what is left open is a gap the eye takes for one on the sidebar's small circles. */
    public static final double SHORT_ARC = .95;

    /** Supply over demand, unclamped (0.7.41): nothing asked of it is all of it met, +∞; nothing supplying a demand is nothing, 0. */
    public static double servedShare(double supply, double demand) {
        if (!(demand > 0)) return Double.POSITIVE_INFINITY;
        return Math.max(0, supply) / demand;
    }

    /**
     * From this served share up (5 = five times what is asked) a share prints
     * as a multiple, "30×", not a per cent: in a town of 40 a power plant
     * read 13333% served (PT1).
     */
    static final double SERVED_AS_MULTIPLE = 5;

    /**
     * A served share as a whole per cent, "62%", or from SERVED_AS_MULTIPLE
     * up as a multiple, "30×", or a dash for one that is not a finite number
     * (nothing asked of it). A share just under 100% prints as 99%, never
     * 100%: the word beside it says "short".
     */
    public static String servedPct(double share) {
        if (!Double.isFinite(share)) return "—";
        if (share >= SERVED_AS_MULTIPLE) return String.format("%.0f×", share);
        if (share < 1 && share >= .995) return "99%";
        return String.format("%.0f%%", share * 100);
    }

    /**
     * The verdict on a served share against two lines in served terms (0.7.41):
     * green past `offList` (strictly, as NEEDS YOU lists a row at its line)
     * and at 100% or more; red at or under `red` and under 100% (UX4); amber
     * between, "short" under 100% and "tight" from it. Not a number has no
     * verdict.
     */
    public static Served served(double share, double offList, double red) {
        if (Double.isNaN(share)) return new Served(share, -1, null);
        int level = share < 1 && share <= red ? 2 : share >= 1 && share > offList ? 0 : 1;
        return new Served(share, level, level == 0 ? ENOUGH : share < 1 ? SHORT : TIGHT);
    }

    /** ...and a share no line judges (transit; a school above the ladder NEEDS YOU does not list, listsSchool()): no colour, no word. */
    public static Served unjudged(double share) {
        return new Served(share, -1, null);
    }

    /**
     * A served kind's two lines in served terms (0.7.41), {off the list past
     * this, red at or under this} - NEEDS YOU's own lines turned over where
     * its figure was a load (a network, the road) or a crowd (who would come
     * and be hired over the seats); null for a kind that is not a supply
     * against a demand.
     */
    public static double[] servedLines(Kind kind, CareType care) {
        switch (kind) {
            case POWER: case WATER:
                return new double[] {1 / networkYellow(kind), 1 / NETWORK_RED};
            case ROADS:
                return new double[] {1 / InfrastructureManager.STRAINED, 1 / InfrastructureManager.FREE_FLOW};
            case CARE:
                return care == CareType.GENERAL ? new double[] {GENERAL_YELLOW, GENERAL_RED}
                                                : new double[] {OTHER_CARE_YELLOW, OTHER_CARE_RED};
            case BASIC_SCHOOLS:
                return new double[] {SCHOOLS_YELLOW, SCHOOLS_RED};
            case HIGHER_SCHOOL:
                return new double[] {1 / SEATS_YELLOW, 1 / SEATS_RED};
            default:
                return null;
        }
    }

    /**
     * The through need's verdict (FR7, 2026-10-18), read from the row's own
     * level: a highway is not built to stand idle, so the through trips the
     * streets carry are enough while they would fill under HIGHWAY_MIN_FILL of
     * one more highway - green, off NEEDS YOU's list, whatever share of them
     * is on a highway - amber from there, red from HIGHWAY_RED_FILL. No line in
     * served terms could say so, a small city's share being 0 and fine, so the
     * gauge takes the row's fill (the through overflow over what one highway
     * carries at free flow) beside the share it shows.
     */
    public static Served highwayVerdict(double share, double fill) {
        if (Double.isNaN(share) || Double.isNaN(fill)) return new Served(share, -1, null);
        int level = fill >= HIGHWAY_RED_FILL ? 2 : fill >= HIGHWAY_MIN_FILL ? 1 : 0;
        if (level == 2 && share >= 1) level = 1;   // never red from 100% (UX4)
        return new Served(share, level, level == 0 ? ENOUGH : share >= 1 ? TIGHT : SHORT);
    }

    /** The one verdict on a served share of one of NEEDS YOU's served kinds (0.7.41); null for a kind that is not a supply against a demand (and for the highways, whose verdict is highwayVerdict()'s). */
    public static Served verdict(Kind kind, CareType care, double share) {
        double[] lines = servedLines(kind, care);
        return lines == null ? null : served(share, lines[0], lines[1]);
    }

    /**
     * THE FRESH WATER LIMIT'S LINE (0.7.59, batch J2): what the Services
     * page says under the water when the city's lakes and river hold its
     * plants back - "fresh water limit: 62% of the plants' nameplate idle ·
     * buy lake or river, or desalinate" - off UtilitiesHandler's own share
     * (getFreshIdleShare()); null when the limit does not bind. The way out
     * names both doors, because which is open depends on the land: lake or
     * river from the land office, or a desalination plant on owned sea.
     */
    public static String freshLimitLine(UtilitiesHandler utilities) {
        if (utilities == null || !utilities.isFreshCapped()) return null;
        return "fresh water limit: " + String.format("%.0f%%", utilities.getFreshIdleShare() * 100)
                + " of the plants' nameplate idle · buy lake or river, or desalinate";
    }

    /* =====================================================================
       THE LIST
       ===================================================================== */

    /**
     * Everything with a lever, measured against its own line, in the order
     * it is read - the fine ones too, because "next to watch" on a healthy
     * city is the nearest of them. NEEDS YOU is biting(measure(...)).
     */
    public static List<Need> measure(Game game, Words w) {

        List<Need> out = new ArrayList<>();

        EconomyManager economy = game.getEconomyManager();
        UtilitiesHandler utilities = game.getServicesManager().getUtilitiesHandler();
        InfrastructureManager roads = game.getInfrastructureManager();
        Healthcare care = game.getHealthcare();
        Education schools = game.getEducation();
        Crime crime = game.getCrime();
        Bank bank = game.getBank();
        PopulationCohorts cohorts = game.getCohorts();
        double[] staffing = game.getPopulationManager().getJobFillRate();
        long population = game.getPopulationManager().getPopulation();

        SitePace pace = new SitePace(game);

        /* ---------------------------- the networks ---------------------------- */
        int at = out.size();
        // PW1, 2026-11-11 (PW3: the year's peak hour): power is read on the firm supply against the peak's draw, the pair the advice plans by
        // (BuildAdvice.supplyDemand()), not on the average (consumption over production, which counts a wind farm at its
        // average and read a city of wind farms clear while its calm half-blocks were half served). Of the plants and the
        // wires, the lesser (powerPeak()); the units on the way are those of the one it reads.
        PowerPeak peak = powerPeak(game);
        network(out, "POWER", Kind.POWER, peak.demand(), peak.supply(), utilities.getEnergyRatio(),
                AT_THE_PEAK_HOUR + (peak.wires() ? BY_THE_WIRES : ""));
        if (peak.wires() && out.size() > at) out.set(at, out.get(at).byTheWires());
        if (out.size() > at) out.set(at, out.get(at).withDelivered(utilities.getEnergyRatio()));
        onTheWay(game, w, out, pace, at, peak.wires()
                ? BuildAdvice.Measure.of(BuildAdvice.Kind.GRID)::serves : BuildAdvice.Measure.of(BuildAdvice.Kind.POWER)::serves);
        at = out.size();
        network(out, "WATER", Kind.WATER, utilities.getWaterConsumption(),
                utilities.getWaterProduction(), utilities.getWaterRatio());
        onTheWay(game, w, out, pace, at, t -> t.getCategory() == BuildingType.WATER);

        // Its own constants: STRAINED is .85 and free flow ends at .90. Read as
        // the pair every screen writes the road in (0.7.29): how much of its
        // traffic it serves, and the flow that leaves - "62% served · 56% flow"
        // since 0.7.41 (it was how full, "162% full"); listed on the load still.
        //
        // TWO ROWS SINCE FR7 (2026-10-18): the STREETS, the streets' load over their capacity (the whole road's
        // with no highway standing, to the bit), and the HIGHWAYS, the through trips with no highway to take
        // them, each its own measure and its own door (InfrastructureManager, STREETS AND HIGHWAYS, TWO NEEDS).
        double traffic = roads.getUtilisation();
        double served = servedShare(roads.getStreetCapacity(), roads.getStreetLoad());
        over(out, "STREETS", servedPct(served) + " " + SERVED + " · " + String.format("%.0f%% flow", roads.getThroughputRatio() * 100),
                traffic, InfrastructureManager.STRAINED, InfrastructureManager.FREE_FLOW,
                Kind.ROADS, Go.ROADS, CareType.NONE, EducationType.NONE, roads.getStreetCapacity(), roads.getStreetLoad());
        onTheWay(game, w, out, pace, t -> t.getCategory() == BuildingType.INFRASTRUCTURE && !t.isHighway());

        // Read as the through trips on highways ("40% of through traffic on highways"); listed on the overflow,
        // in highways: from HIGHWAY_MIN_FILL of one at free flow, red from HIGHWAY_RED_FILL. No Elevated
        // Highway in the catalogue, no row (nothing could answer it).
        double oneHighway = BuildAdvice.highwayFlow(game);
        if (oneHighway > 0) {
            double fill = roads.getThroughOverflow() / oneHighway;
            double through = roads.getThroughServed();
            over(out, "HIGHWAYS", Double.isFinite(through) ? servedPct(Math.min(1, through)) + " of through traffic on highways" : "no through traffic",
                    fill, HIGHWAY_MIN_FILL, HIGHWAY_RED_FILL,
                    Kind.HIGHWAYS, Go.ROADS, CareType.NONE, EducationType.NONE,
                    roads.getHighwayCapacity() * InfrastructureManager.FREE_FLOW, roads.getThroughLoad());
            onTheWay(game, w, out, pace, t -> t.getCategory() == BuildingType.INFRASTRUCTURE && t.isHighway());
        }

        /* ------------------------------- the care ------------------------------- */
        // Listed on the cover as it always was; read as served (0.7.41), the
        // same places over the same people unclamped - "covered" until then.
        double general = careCover(game, CareType.GENERAL, cohorts, staffing);
        under(out, "GENERAL CARE", careReading(game, w, CareType.GENERAL, cohorts, staffing),
                general, GENERAL_YELLOW, GENERAL_RED,
                Kind.CARE, Go.HEALTHCARE, CareType.GENERAL, EducationType.NONE,
                careTreats(game, CareType.GENERAL, cohorts, staffing), CareType.GENERAL.populationServed(cohorts));
        onTheWay(game, w, out, pace, t -> t.getCare() == CareType.GENERAL);

        double childcare = careCover(game, CareType.CHILDCARE, cohorts, staffing);
        under(out, "CHILDCARE", careReading(game, w, CareType.CHILDCARE, cohorts, staffing),
                childcare, OTHER_CARE_YELLOW, OTHER_CARE_RED,
                Kind.CARE, Go.HEALTHCARE, CareType.CHILDCARE, EducationType.NONE,
                careTreats(game, CareType.CHILDCARE, cohorts, staffing), CareType.CHILDCARE.populationServed(cohorts));
        onTheWay(game, w, out, pace, t -> t.getCare() == CareType.CHILDCARE);

        double senior = careCover(game, CareType.SENIOR, cohorts, staffing);
        under(out, "SENIOR CARE", careReading(game, w, CareType.SENIOR, cohorts, staffing),
                senior, OTHER_CARE_YELLOW, OTHER_CARE_RED,
                Kind.CARE, Go.HEALTHCARE, CareType.SENIOR, EducationType.NONE,
                careTreats(game, CareType.SENIOR, cohorts, staffing), CareType.SENIOR.populationServed(cohorts));
        onTheWay(game, w, out, pace, t -> t.getCare() == CareType.SENIOR);

        // The dead are a STOCK: a backlog does not clear itself and the plots do
        // not come back, so this one is red the moment anybody is waiting.
        double unburied = care.getUnburied();
        flag(out, "THE DEAD", unburied > 0 ? w.people(unburied) + " unburied" : "all dealt with",
                unburied > 0, unburied > 0, Kind.DEAD, Go.HEALTHCARE, unburied);
        out.set(out.size() - 1, out.get(out.size() - 1).withPair(care.getBurials() + care.getCremations(),
                care.getBurials() + care.getCremations() + unburied));   // Healthcare.getDeathCareRatio()'s two
        onTheWay(game, w, out, pace, t -> t.getCare() == CareType.BURIAL || t.getCare() == CareType.CREMATION);

        /*
         * MEASURED: with nobody dying this returns Double.MAX_VALUE - not
         * infinity, so isFinite() lets it through - and a founding city holds
         * 2,500 plots, which reads as "6500 months left" for three centuries.
         * A decade of headroom is not news; the row appears when it stops being
         * true.
         */
        double plots = game.getBuildingManager().getCareCapacity(CareType.BURIAL);
        double monthsLeft = care.monthsOfPlotsLeft(plots);
        if (monthsLeft < PLOTS_WATCHED) {
            under(out, "BURIAL PLOTS", String.format("%.0f months left", monthsLeft),
                    monthsLeft, PLOTS_YELLOW, PLOTS_RED,
                    Kind.PLOTS, Go.HEALTHCARE, CareType.BURIAL, EducationType.NONE, 0, 0);
            onTheWay(game, w, out, pace, t -> t.getCare() == CareType.BURIAL);
        }

        /* ------------------------------ the schools ------------------------------ */
        /*
         * basicCoverage() IS the bottleneck's coverage - it returns
         * coverage[basicBottleneck()], the minimum of the three rungs - and the
         * row says which one (Jerus: "just the schools one, it doesnt tell me
         * which").
         */
        double basic = schools.basicCoverage();
        if (population > 0) {
            EducationType bottleneck = schools.basicBottleneck();
            String thin = bottleneck.getLabel().toLowerCase();
            under(out, "SCHOOLS", thin + " " + servedPct(basic) + " " + SERVED,
                    basic, SCHOOLS_YELLOW, SCHOOLS_RED,
                    Kind.BASIC_SCHOOLS, Go.EDUCATION, CareType.NONE, bottleneck, 0, 0);
            onTheWay(game, w, out, pace, t -> t.getTeaches() == bottleneck);
        }

        /* ------------------------ and the schools above them ------------------------ */
        seatsWanted(game, w, out, pace);

        /* ------------------------------- the police ------------------------------- */
        double vsCanada = crime.getRateVsCanada();
        over(out, "CRIME", String.format("%.1fx Canada's", vsCanada),
                vsCanada, CRIME_YELLOW, CRIME_RED,
                Kind.CRIME, Go.SAFETY, CareType.NONE, EducationType.NONE, 0, 0);
        onTheWay(game, w, out, pace, t -> t.getSafety() == SafetyType.POLICE);

        double unheld = crime.getNotHeld();
        over(out, "CELLS", notHeldLevel(unheld) > 0 ? w.people(unheld) + " caught, not held" : "enough for the caught",
                unheld, CELLS_YELLOW, CELLS_RED,
                Kind.CELLS, Go.SAFETY, CareType.NONE, EducationType.NONE, crime.getAdmitted(), crime.getAdmitted() + unheld);
        onTheWay(game, w, out, pace, t -> t.getSafety() == SafetyType.PRISON);

        /* ------------------------------- the housing ------------------------------- */
        out.add(homes(game, w, pace));

        /* --------------------------------- the food --------------------------------- */
        out.add(food(game));

        /* -------------------------------- the ground -------------------------------- */
        out.add(ground(game, w));

        /*
         * THE BUILDERS SHORT (FC1, 2026-11-02): the row reads the trap Jerus found in his own city - the repairs take
         * every crew and the sites get none - before it reads anything else, and severe, since nothing the player
         * orders advances; a premium at half its ceiling is listed, not severe; else the row as it was.
         */
        // ...and since FC2 the foreign crews always on offer: the queue past the threshold going abroad is listed, and severe
        // only where the sites get no points at all, every post offered - the trap itself, with everything abroad.
        BuildingManager builders = game.getBuildingManager();
        BuildingManager.ForeignTerms terms = builders.foreignTerms();
        boolean abroad = terms != null && terms.monthsQueued() > terms.thresholdMonths();
        boolean none = terms != null && !(terms.sites() > 0);
        double premium = builders.scarcityPremium();
        boolean scarce = !abroad && premium >= BuildersShort.CEILING / 2;
        flag(out, "BUILDERS",
                none ? String.format("all on repairs: foreign crews at +%d%%", Math.round(terms.share() * 100))
                        : abroad ? String.format("overflow abroad: +%d%% a point", Math.round(terms.share() * 100))
                        : scarce ? String.format("short: +%d%% on every order", Math.round(premium * 100))
                        : game.isConstructionShedding() ? "being laid off" : "in work",
                abroad || scarce || game.isConstructionShedding(), none, Kind.BUILDERS, Go.BUILDERS, 0);

        /* -------------------------------- the money -------------------------------- */
        double cash = game.getCash();
        double spending = Math.max(game.getDenomination().money(1), taxRaised(game));
        /*
         * A ROW THAT IS LISTED SAYS WHY (0.7.24, after the PC check): it read
         * "in hand" in amber, which looks like "fine". The line is a month's
         * tax (taxRaised(), the Policy tab's TAX A MONTH - what this method
         * scales the budget's rows by and calls spending), so the amber words
         * name it and both figures.
         */
        flag(out, "TREASURY", cash < 0 ? "overdrawn"
                        : cash < spending ? w.money(cash) + ", under a month's tax (" + w.money(spending) + ")"
                        : "in hand",
                cash < spending, cash < 0, Kind.TREASURY, Go.FINANCES, cash);

        // Until 0.7.7 the warning was the strain premium on every rate; with the
        // premium gone, a bank past its capacity is the thing worth a glance.
        // PT1: a founded city has its bank standing before its first month opens it (getBranches() is
        // 0 until the month runs). That is not "none": it reads as opening, and the row is not counted.
        boolean unopened = bank.getBranches() <= 0 && game.getBankBranchesStanding() > 0;
        boolean noBank = bank.getBranches() <= 0 && !unopened;
        flag(out, "THE BANK", bank.isInsolvent() ? "failed"
                        : unopened ? "opens with the first month"
                        : noBank ? "there is none"
                        : bank.strain() > 1
                                ? String.format("%.0f%% lent", bank.strain() * 100)
                                : "lending",
                bank.isInsolvent() || noBank || bank.strain() > 1,
                bank.isInsolvent() || noBank, Kind.BANK, Go.BANK, bank.strain());
        // The model counts its branches by this name (Game: bank.openBranches(...countByName(...))).
        onTheWay(game, w, out, pace, t -> "Commercial Bank".equals(t.getName()));

        flag(out, "BORROWING", game.getDebtManager().atCeiling()
                        ? "priced out of the market" : "the market is open",
                game.getDebtManager().atCeiling(), true, Kind.BORROWING, Go.FINANCES, 0);

        fallsDue(game, w, out);

        out.add(prices(game));

        /* -------------------------------- the promises -------------------------------- */
        /*
         * MEASURED: the gap grows with the pensioner count in every city; an
         * unfunded promise the city is paying without noticing is not this
         * list's business, one it cannot pay is - so it is gated on the budget.
         */
        double gap = economy.getPensionShortfall();
        double balanceNow = economy.getNationalAccounts().getBalance();
        over(out, "PENSIONS", gap > 0 ? w.money(gap) + " short a month" : "funded",
                balanceNow < 0 ? gap / spending : 0, .05, .20,
                Kind.PENSIONS, Go.PENSIONS, CareType.NONE, EducationType.NONE, gap, 0);

        // MEASURED: the unskilled band sits on the floor in month one of every
        // city and again whenever the city stalls. One band pinned is the
        // minimum wage doing its job; three of four is the ladder collapsing.
        int pinned = population > 0 ? pinnedBands(game) : 0;
        over(out, "WAGES", pinned > 0
                        ? pinned + (pinned == 1 ? " band" : " bands") + " pinned to the floor"
                        : "no band is pinned",
                pinned, 2, 4, Kind.WAGES, Go.WAGES, CareType.NONE, EducationType.NONE, 0, 0);

        double balance = balanceNow;
        over(out, "THE BUDGET", balance < 0 ? w.money(-balance) + " short a month" : "in surplus",
                balance < 0 ? -balance / spending : 0, .05, .20,
                Kind.BUDGET, Go.TAXES, CareType.NONE, EducationType.NONE, balance, 0);

        return out;
    }

    /**
     * The HOMES row on its own (UX4), as measure() lists it: what the People page colours the homes by, so it
     * and NEEDS YOU agree. Its pair is the households with the home they want over every household.
     */
    public static Need homes(Game game, Words w) { return homes(game, w, new SitePace(game)); }

    private static Need homes(Game game, Words w, SitePace pace) {
        // Who lives past the census line, overcrowded, wants a home as much as who has none (RES3c, 2026-11-25, call A).
        double unplaced = game.getFamilies().getStillUnplaced(), wanting = game.getHouseholdsWantingAHome();
        double households = Math.max(wanting, game.getFamilies().countedHouseholds());
        List<Need> one = new ArrayList<>(1);
        over(one, "HOMES", unplaced >= .5 ? w.people(unplaced) + " with nowhere to live"
                        : wanting >= .5 ? w.people(wanting) + " overcrowded" : "everybody housed",
                wanting, .5, 25, Kind.HOMES, Go.HOMES, CareType.NONE, EducationType.NONE, households - wanting, households);
        onTheWay(game, w, one, pace, t -> t.getCategory() == BuildingType.RESIDENTIAL);
        return one.get(0);
    }

    /**
     * The people out of work (UX4): the sidebar's Jobs circle, and the one verdict on the figure for every screen that shows
     * it (joblessLevel()). Not in measure()'s list: OUT OF WORK is a symptom, with no lever of its own (the drawer's own note),
     * so NEEDS YOU neither lists nor counts it.
     */
    public static Need jobs(Game game) {
        PopulationManager people = game.getPopulationManager();
        double jobless = people.getUnemploymentRate();
        double open = 0;
        for (long v : people.getJobVacancy()) open += v;
        String reading = String.format("%.1f%% out of work", jobless * 100) + (jobless < JOBLESS_SHORT ? ", " + NO_WORKERS_FREE : "");
        return new Need("JOBS", reading, joblessLevel(jobless), Math.max(0, Math.min(1, jobless / JOBLESS_HIGH)),
                Kind.JOBS, Go.JOBS, CareType.NONE, EducationType.NONE, jobless, JOBLESS_HIGH, JOBLESS_FAR, true,
                0, Double.NaN, people.getUnemployed(), open);
    }

    /**
     * The city's own haulage (UX4): the share of the tonnes it moves between its businesses that the trucks, and the teams
     * before them, can carry (Haulage.getShare()) - the sidebar's Freight circle. Not in measure()'s list: the depots are the
     * investors' to build, so NEEDS YOU neither lists nor counts it. Null in a city that moves nothing.
     */
    public static Need freight(Game game) {
        Haulage haulage = game.getSectors().freight().haulage();
        if (!(haulage.getNeed() > 0)) return null;
        double share = haulage.getShare();
        // All of it carried is a literal 1, and off the line.
        int level = share >= 1 ? 0 : share <= FREIGHT_RED ? 2 : 1;
        return new Need("FREIGHT", servedPct(share) + " of the city's tonnes carried", level, Math.max(0, Math.min(1, 1 / Math.max(share, 1e-9))),
                Kind.FREIGHT, Go.FREIGHT, CareType.NONE, EducationType.NONE, share, 1, FREIGHT_RED, false,
                0, Double.NaN, haulage.trucks(), haulage.trucksNeeded());
    }

    /** Free ground under which NEEDS YOU lists the GROUND row: a block, 100,000 sq ft. */
    public static final double GROUND_YELLOW = LandManager.BLOCK_SQ_FT;

    /** Trust in the central bank under which a fall is red in the PRICES row: half - under it, what people expect is more recent prices than the bank's target. */
    public static final double TRUST_RED = .5;

    /**
     * PRICES (0.7.45; the UI spec's D2): whether the city still believes the
     * central bank. Amber in a month credibility fell - which by Expectations'
     * own rule is a miss past TOLERANCE that the rate did not lean all the way
     * against - and red when it fell under TRUST_RED. It reads the move, not
     * the level: a row that watched the level would stay red through the whole
     * recovery the player bought by leaning against it. Its reading names the
     * miss and, while the rate does not lean all the way, how far the dial
     * sits from the advice the lean is measured against - the Standard
     * rule's at any strictness (0.7.52; DebtManager.holdingRate()), on the
     * smoothing rule's path while the rule holds the dial (ASH2-H;
     * DebtManager.holdingPath()), named so off Standard; at rest, how far
     * the city trusts the bank.
     * The lever is the policy rate (Go.MONEY). The header's INFLATION tile
     * and the Policy tab's flag read the same row, so the three agree.
     */
    public static Need prices(Game game) {
        Expectations e = game.getExpectations();
        DebtManager rates = game.getDebtManager();
        double trust = e.getCredibility();
        double step = e.getCredibilityStep();
        boolean falling = step < 0;
        int level = falling ? (trust < TRUST_RED ? 2 : 1) : 0;
        String reading;
        if (!falling) {
            reading = String.format("trusted %.0f%%", Math.floor(trust * 100 + 1e-9));
        } else {
            double miss = e.missFrom(rates.getInflationTarget());
            reading = String.format("trust falling: %.1f pts %s the target", Math.abs(miss) * 100, miss >= 0 ? "over" : "under");
            if (e.getLean() < 1) {
                PriceIndex index = game.getPriceIndex();
                double rule = rates.holdingPath(index.hasRate() ? index.ruleInflation() : rates.getInflationTarget());
                double gap = rule - rates.getPolicyRate();
                reading += String.format(", the dial %.1f pts %s the %s", Math.abs(gap) * 100, gap >= 0 ? "under" : "over",
                        rates.getStrictness() == DebtManager.Strictness.STANDARD ? "rule" : "Standard rule");
            }
            if (level == 2) reading += " · under half, what people expect follows prices more than the bank";
        }
        return new Need("PRICES", reading, level, 0, Kind.PRICES, Go.MONEY, CareType.NONE, EducationType.NONE,
                trust, 1, TRUST_RED, false, 0, Double.NaN, step, 0);
    }

    /**
     * FOOD (HG1, 2026-11-28): the share of the people going short of food (HouseholdBalance.getHungerRate())
     * against HUNGER_YELLOW and HUNGER_RED. Its door is the larger half: the shops (Build › Shops) when the shelves
     * left the people short, the food promise (Policy › Promises › Food) when they could not pay for a basket.
     * WHY: Jerus's 1900 city went 97.5% hungry for want of a shop, and the header said "Nothing needs you": no row
     * read the hunger, and Build's Shops card took the HOMES need (BuildScreen.goOf()).
     */
    public static Need food(Game game) { return food(game.getHouseholdBalance()); }

    /** The people here the last sale measured nothing of (REV-MKR2), in words, or no words where it is nobody. */
    public static String unmeasured(HouseholdBalance households) {
        double people = households.getUnmeasuredPeople();
        return people < .5 ? "" : String.format("%,.0f not measured yet", people);
    }

    /** FOOD's reading while no sale has measured anybody (REV-MKR2); and where it measured some, and all of those ate. */
    static final String NOBODY_MEASURED = "nobody measured yet", MEASURED_FED = "everybody measured fed";

    /** FOOD off the households alone. A share is of the people the last sale measured, and says how many it did not (REV-MKR2). */
    static Need food(HouseholdBalance households) {
        double hungry = households == null ? 0 : households.getHungerRate();
        double priced = households == null ? 0 : households.getHungerPricedOut();
        double shelves = households == null ? 0 : households.getHungerShortOfStock();
        boolean shops = shelves >= priced;
        // Nobody measured (a city's first month): not listed, and not called fed (REV-MKR2). Nor is who came since the sale.
        String rest = households == null ? "" : unmeasured(households);
        String reading = households == null || !households.isHungerMeasured() ? NOBODY_MEASURED
                : (hungry < .005 ? (rest.isEmpty() ? "everybody fed" : MEASURED_FED)
                : String.format("%.0f%% go hungry, ", hungry * 100)
                  + (shops ? "the shops cannot serve them" : "they cannot pay for a basket")) + (rest.isEmpty() ? "" : " · " + rest);
        List<Need> one = new ArrayList<>(1);
        over(one, "FOOD", reading, hungry, HUNGER_YELLOW, HUNGER_RED,
                Kind.FOOD, shops ? Go.SHOPS : Go.FOOD_PROMISE, CareType.NONE, EducationType.NONE, 0, 0);
        return one.get(0);
    }

    /**
     * The GROUND row on its own (0.7.26), as measure() lists it: what the
     * land office's GROUND FREE, Build's LAND FREE and the left panel's land
     * colour themselves by, so the three and NEEDS YOU agree - none of them
     * reads the ground used, which sits at 95-100% for centuries with
     * nothing wrong.
     *
     * GROUND THE CITY OWNS AND HAS NOT BUILT ON - since 0.7.107 less what the
     * forest law keeps and the zones hold, the ground free for anyone
     * (LandManager.getAvailableSqFt()) - not
     * isPrivateInvestmentLandLocked(), which probed true at month 12 with
     * 1,974,000 sq ft free and never cleared. Listed at a block free or less,
     * red at none. The ground free in square kilometres since 0.7.64, in
     * square metres under a hundredth of one since 0.7.68, as every area the
     * player reads (LandManager.areaWords()).
     */
    public static Need ground(Game game, Words w) {
        LandManager land = game.getLandManager();
        double free = land.getAvailableSqFt();
        String reading = free > 0 ? LandManager.areaWords(free) + " free" : "none - nobody can break ground";
        // ...and, listed, what the zones hold that the homes may not build on (0.7.109, Z2): held is not free.
        if (free <= GROUND_YELLOW) {
            String held = zonesHoldWords(game);
            if (held != null) reading += " · " + held;
        }
        List<Need> one = new ArrayList<>();
        under(one, "GROUND TO BUILD ON", reading,
                free, GROUND_YELLOW, 0, Kind.GROUND, Go.LAND, CareType.NONE, EducationType.NONE, 0, 0);
        return one.get(0);
    }

    /**
     * What the zones hold that the homes may not build on, as the GROUND row
     * names it once it is listed (0.7.109, batch Z2; the zoning study's
     * NEEDS YOU line): every zone's held ground but the landlords' own
     * (Real Estate's zone is the homes'), "Agriculture's zone holds 12.4 km²"
     * ("Restaurants' zone" for a name ending in s) for one, "3 zones hold
     * 20.1 km²" for more - null when none holds any.
     */
    public static String zonesHoldWords(Game game) {
        LandManager land = game.getLandManager();
        double held = 0;
        int zones = 0;
        String one = null;
        for (Zoning.Zone z : game.getZoning().zones()) {
            if (Sectors.REAL_ESTATE.equals(z.sector())) continue;
            double h = land.heldBy(z.sector());
            if (!(h > 0)) continue;
            held += h;
            zones++;
            Sector s = game.getSectors().byKey(z.sector());
            one = s == null ? z.sector() : s.label();
        }
        if (zones == 0) return null;
        return (zones == 1 ? one + (one.endsWith("s") ? "' zone holds " : "'s zone holds ") : zones + " zones hold ")
                + LandManager.areaWords(held);
    }

    /**
     * NEEDS YOU: what is near a line or past one, red above yellow - and
     * inside a tier the order they were measured in, which is the order a
     * city is built. A list that re-sorts itself every month is a list nobody
     * can learn the shape of.
     */
    public static List<Need> biting(List<Need> all) {
        List<Need> biting = new ArrayList<>();
        for (Need n : all) if (n.level() > 0) biting.add(n);
        biting.sort((x, y) -> Integer.compare(y.level(), x.level()));
        return biting;
    }

    /** NEEDS YOU for this city, in the panel's order. */
    public static List<Need> needsYou(Game game) {
        return biting(measure(game, PLAIN));
    }

    /**
     * The need that speaks for a group of them (UX4): the worst verdict, of
     * equals the least met, of those the first in order - what a sidebar
     * circle, a Build tile and a Services system show when several needs
     * share them, so the three name the same one. Null with none.
     */
    public static Need least(List<Need> all, java.util.function.Predicate<Need> of) {
        Need found = null;
        double share = 0;
        for (Need n : all) {
            if (!of.test(n)) continue;
            Served met = n.met();
            double s = met == null || Double.isNaN(met.share()) ? Double.POSITIVE_INFINITY : met.share();
            if (found == null || n.verdictLevel() > found.verdictLevel()
                    || n.verdictLevel() == found.verdictLevel() && s < share) {
                found = n;
                share = s;
            }
        }
        return found;
    }

    /* =====================================================================
       THE NEEDS SIDEBAR'S CIRCLES (UX4, 2026-11-30). UX1's brief: "the needs
       as a sidebar of small circles and words". Eleven circles in three areas,
       each read from the rows above and from jobs() and freight(); where a
       circle has several rows it shows least()'s. What it draws is met()'s: the
       ring its arc(), the colour its level(). The figure under its word and the
       line its hover shows are written here, in the interface's own words for a
       figure, so a harness can hold the figure against the ring.

       WHY HERE. The needs were read three ways that disagreed (UX1's audits 1
       and 2): the drawer's rows, Build's rings and the Services rings, each with
       its own arc, its own colour or its own word.
       ===================================================================== */

    /** The areas the circles are grouped by, in the sidebar's order. */
    public enum Area { PEOPLE, SERVICES, GROUND }

    /** The sidebar's circles, in its order: the word, the area, and the kinds each reads. */
    public enum Circle {
        HOMES("Homes", Area.PEOPLE, Kind.HOMES), JOBS("Jobs", Area.PEOPLE, Kind.JOBS), FOOD("Food", Area.PEOPLE, Kind.FOOD),
        POWER("Power", Area.SERVICES, Kind.POWER), WATER("Water", Area.SERVICES, Kind.WATER),
        HEALTH("Health", Area.SERVICES, Kind.CARE, Kind.DEAD, Kind.PLOTS),
        SCHOOLS("Schools", Area.SERVICES, Kind.BASIC_SCHOOLS, Kind.HIGHER_SCHOOL),
        SAFETY("Safety", Area.SERVICES, Kind.CRIME, Kind.CELLS),
        STREETS("Streets", Area.GROUND, Kind.ROADS, Kind.HIGHWAYS), FREIGHT("Freight", Area.GROUND, Kind.FREIGHT),
        LAND("Land", Area.GROUND, Kind.GROUND);

        private final String word;
        private final Area area;
        private final java.util.Set<Kind> kinds;

        Circle(String word, Area area, Kind... kinds) {
            this.word = word;
            this.area = area;
            this.kinds = java.util.EnumSet.copyOf(List.of(kinds));
        }

        /** The need's word beside the circle. */
        public String word() { return word; }

        public Area area() { return area; }

        /** Whether a row is one of this circle's. */
        public boolean reads(Need n) { return kinds.contains(n.kind()); }
    }

    /**
     * One circle as the sidebar draws it.
     *
     * @param need   the row that speaks for it; null while nothing asks anything of it
     * @param met    the one verdict: the ring is its arc(), the colour its level()
     * @param figure the few words under the circle's own
     * @param line   what its hover says
     */
    public record Ring(Circle circle, Need need, Served met, String figure, String line) { }

    /** The sidebar's circles for this city, in its order, from NEEDS YOU's rows already measured. */
    public static List<Ring> rings(Game game, List<Need> all, Words w) {
        List<Need> rows = new ArrayList<>(all);
        if (game.getPopulationManager().getLabourForce() > 0) rows.add(jobs(game));
        Need freight = freight(game);
        if (freight != null) rows.add(freight);
        List<Ring> out = new ArrayList<>(Circle.values().length);
        for (Circle c : Circle.values()) out.add(ring(c, least(rows, c::reads), w));
        return out;
    }

    /** ...one of them, for the row that speaks for it (null: nothing asked of it yet, which is met). */
    public static Ring ring(Circle c, Need n, Words w) {
        if (n == null) return new Ring(c, null, new Served(Double.POSITIVE_INFINITY, 0, ENOUGH), "—", c.word() + ": nothing asked of it yet");
        return new Ring(c, n, n.met(), figure(n, w), c.word() + ": " + line(n, w));
    }

    /** The most characters a circle's figure has: what the sidebar holds beside a circle uncut. */
    public static final int FIGURE = 12;

    /**
     * The figure under a circle's word: a served row's share, with its verdict's
     * word while it is not enough ("48% · short", "104% · tight", "222%" - the dot between, so that 90% met is not
     * read as lacking 90%); a stock's
     * or a count's own figure - in FIGURE characters, what stands beside a circle
     * uncut.
     */
    public static String figure(Need n, Words w) {
        Served met = n.met();
        switch (n.kind()) {
            case HOMES:  return met.level() == 0 ? "all housed" : w.shortNumber(n.value()) + " short";
            case JOBS:   return String.format("%.1f%% idle", n.value() * 100);
            // A city nobody has shopped in yet is not "all fed", nor is one with newcomers since the sale (REV-MKR2).
            case FOOD:   return n.reading().equals(NOBODY_MEASURED) ? "—" : n.value() >= .005 ? String.format("%.0f%% hungry", n.value() * 100)
                    : n.reading().startsWith(MEASURED_FED) ? "measured fed" : "all fed";
            case DEAD:   return met.level() == 0 ? "in hand" : w.shortNumber(n.value()) + " bodies";
            case PLOTS:  return n.value() < 99.5 ? String.format("%.0f mo plots", n.value()) : String.format("%.0f y plots", n.value() / 12);
            case CRIME:  return met.level() == 0 ? "in hand" : String.format(n.value() < 9.95 ? "%.1f× Canada" : "%.0f× Canada", n.value());
            case CELLS:  return met.level() == 0 ? "in hand" : w.shortNumber(n.value()) + " unheld";
            case GROUND: return n.value() > 0 ? LandManager.areaWords(n.value()) : "none free";
            case FREIGHT: if (met.enough()) return "all carried"; break;
            default: break;
        }
        if (met == null) return "";
        // Nothing at all of a thing that is asked for: "none", not a per cent.
        if (met.level() > 0 && met.share() <= 0) return "none";
        return met.figure() + (met.level() == 0 ? "" : " · " + met.word());
    }

    /** ...and what its hover says after the circle's word: the row's reading, and the pair behind it. */
    static String line(Need n, Words w) {
        Served met = n.met();
        String of;
        switch (n.kind()) {
            case HOMES: case JOBS: case FOOD: case POWER: case WATER: case ROADS: case FREIGHT: case GROUND: case BASIC_SCHOOLS:
                of = ""; break;
            default: of = n.label().toLowerCase() + " "; break;
        }
        String pair;
        switch (n.kind()) {
            case HOMES:    pair = w.people(n.b()) + " households"; break;
            case JOBS:     pair = w.people(n.a()) + " with nothing to do · " + w.people(n.b()) + " posts open"; break;
            case ROADS:    pair = w.shortNumber(n.b()) + " trips on " + w.shortNumber(n.a()) + " of road"; break;
            case HIGHWAYS: pair = w.shortNumber(n.b()) + " through trips on " + w.shortNumber(n.a()) + " of highway"; break;
            case WATER:    pair = w.shortNumber(n.a()) + " units for " + w.shortNumber(n.b()); break;
            case CARE:     pair = n.a() < n.b() ? w.people(n.a()) + " of " + w.people(n.b()) : w.people(n.a()) + " places for " + w.people(n.b()); break;
            case FREIGHT:  pair = n.b() > 0 ? w.people(n.a()) + " trucks for " + w.people(n.b()) : null; break;
            case DEAD:     pair = met.level() > 0 ? w.people(n.a()) + " of " + w.people(n.b()) + " dealt with" : null; break;
            default:       pair = null;
        }
        return of + n.reading() + (pair == null ? "" : " · " + pair);
    }

    /* =====================================================================
       THE PIECES
       ===================================================================== */

    /*
     * THE BEDS LESS THE PRICED OUT (0.7.106, batch P5; Jerus's A20,
     * 2026-10-10, "all rec" - 0.7.27's D16). A care row's places are the
     * staffed beds less the people the fee turned away at the door last
     * month (Healthcare.getPricedOut()): a bed a household cannot pay for
     * serves nobody, as the month itself reads it (Game: the coverage times
     * the share who can pay). Until then NEEDS YOU and Build's rings read the
     * beds alone, and Services' rings - Healthcare.getCoverage(), net of the
     * priced out since 0.7.28 - disagreed with them once the fees bit. Where
     * the beds are short of the people this is the month's own rule (the
     * beds' cover times the share who could pay); past them the spare beds
     * still count, so a city with room and a dear fee is not told to build
     * (its lever is the fee). Nobody priced out, the beds, as before.
     *
     * ...AND WHAT IS SERVED IS WHO IS TREATED (UX4, its review): the share
     * every ring and circle shows is held to the people who can pay
     * (treats()), since a spare bed treats nobody who cannot - 200 beds for
     * 100 people of whom 50 cannot pay serve 50%, as the month applies it
     * (Game: the coverage times the share who can pay), not 150%. The list
     * reads careCover(), as above.
     */

    /** How much of the people who need a kind of care the staffed beds less the priced out could take, 0 to 1 (0.7.106; the beds alone until then, Game.careCoverage()'s). */
    public static double careCover(Game game, CareType care, PopulationCohorts cohorts, double[] staffing) {
        return Health.coverageOf(careHave(game, care, staffing), care.populationServed(cohorts));
    }

    /** ...what those places serve over the same people, unclamped while nobody is priced out (treats()): what the care rows read as served (0.7.41), and Build's care rings. */
    public static double careServed(Game game, CareType care, PopulationCohorts cohorts, double[] staffing) {
        return servedShare(careTreats(game, care, cohorts, staffing), care.populationServed(cohorts));
    }

    /**
     * What places of a kind of care serve (UX4): all of them while the fee turns away nobody, to the person - those past
     * the people are room to spare - else no more than the people who can pay it.
     */
    public static double treats(double places, double people, double pricedOut) {
        return pricedOut >= .5 ? Math.max(0, Math.min(places, people - pricedOut)) : places;
    }

    /** ...the city's staffed places as they stand (careHave()): what a care row carries as its supply. */
    static double careTreats(Game game, CareType care, PopulationCohorts cohorts, double[] staffing) {
        return treats(careHave(game, care, staffing), care.populationServed(cohorts), game.getHealthcare().getPricedOut(care));
    }

    /** A care row's words: what it serves, and how many the fee turns away (UX4). */
    private static String careReading(Game game, Words w, CareType care, PopulationCohorts cohorts, double[] staffing) {
        double pricedOut = game.getHealthcare().getPricedOut(care);
        return servedPct(careServed(game, care, cohorts, staffing)) + " " + SERVED
                + (pricedOut >= .5 ? ", " + w.people(pricedOut) + " priced out" : "");
    }

    /** The places of a kind of care (0.7.41): its staffed beds less the people the fee turned away last month (0.7.106), never under nothing. */
    static double careHave(Game game, CareType care, double[] staffing) {
        return Math.max(0, game.getBuildingManager().getStaffedCareCapacity(care, staffing)
                - game.getHealthcare().getPricedOut(care));
    }

    /** What the city raised in tax last month: profit, sales, wages and property (the Policy tab's TAX A MONTH). */
    public static double taxRaised(Game game) {
        NationalAccounts na = game.getEconomyManager().getNationalAccounts();
        return na.getTaxBusiness() + na.getTaxIndustrial() + na.getTaxSales()
                + na.getTaxWage() + na.getPropertyTax();
    }

    /**
     * Each tax's share of what the city raised last month (taxRaised, THE TAKE), profit · sales · wage · property, from the budget's
     * revenue lines (BudgetLines.revenueAmounts): a net refund on Sales is a share under nought; NaN each while the take is nought or under
     * (the Policy tab's YOUR TAXES rows, TXS1-B).
     */
    public static double[] taxShares(Game game) {
        List<Double> lines = BudgetLines.revenueAmounts(game.getEconomyManager().getNationalAccounts());
        double take = taxRaised(game);
        double[] shares = new double[4];
        for (int i = 0; i < shares.length; i++) shares[i] = take > 0 ? lines.get(i) / take : Double.NaN;
        return shares;
    }

    /** Wage bands pinned to the minimum wage with people spare in them. */
    public static int pinnedBands(Game game) {
        LabourMarket labour = game.getLabourMarket();
        PopulationManager people = game.getPopulationManager();
        int pinned = 0;
        for (WageBand band : WageBand.values()) {
            if (labour.isPinned(band) && people.surplusInBand(band) > 0) pinned++;
        }
        return pinned;
    }

    /**
     * A figure's level against two lines, as a row is struck - over() when
     * higher is worse, under() when lower is (0.7.28): for a screen that
     * colours a figure no row lists (the Services screen's OFF SICK) by the
     * same rule, so the two cannot drift.
     */
    public static int level(double value, double yellow, double red, boolean higherWorse) {
        return higherWorse ? (value >= red ? 2 : value >= yellow ? 1 : 0)
                           : (value <= red ? 2 : value <= yellow ? 1 : 0);
    }

    /** Canada's rate, which Crime.getRateVsCanada() counts in: a city above it is not doing well, whether or not NEEDS YOU lists it yet (CRIME_YELLOW). */
    public static final double CRIME_BENCHMARK = 1;

    /**
     * The crime's standing (UX9, the Services page's; the row's verdict since UX17, met()): 0 at or under Canada's rate, 1 above it,
     * 2 from CRIME_RED - the page coloured a city at 1.15 times Canada's green, since NEEDS YOU lists crime from CRIME_YELLOW.
     */
    public static int crimeLevel(double vsCanada) {
        return vsCanada >= CRIME_RED ? 2 : vsCanada > CRIME_BENCHMARK ? 1 : 0;
    }

    /**
     * The standing of the caught who were not held, written in whole people (UX9, the page's; the row's verdict since UX17, met()): 0 for nobody, 1 from one person
     * (a half rounds to one, which NEEDS YOU waits a whole person for, CELLS_YELLOW), 2 from CELLS_RED.
     */
    public static int notHeldLevel(double notHeld) {
        return notHeld >= CELLS_RED ? 2 : Math.round(notHeld) >= 1 ? 1 : 0;
    }

    /**
     * The POWER row read with what the month's dispatch delivered (UX9, the page's; the row's verdict since UX17, served()): the peak hour's served share, or the share of the load
     * asked at the grid that was delivered (UtilitiesHandler.getEnergyRatio()), whichever is the smaller, in the verdict on a power
     * share. While nothing was left unserved (a ratio of 1) it is the peak's, as it stood: a green "362%" over load left in
     * the dark is the page contradicting itself.
     */
    public static Served powerDelivered(Served peak, double delivered) {
        if (!(delivered < 1)) return peak;
        return verdict(Kind.POWER, CareType.NONE, Math.min(peak.share(), delivered));
    }

    /** Higher is worse. */
    static void over(List<Need> out, String label, String reading, double value, double yellow, double red,
                     Kind kind, Go go, CareType care, EducationType school, double a, double b) {
        int level = value >= red ? 2 : value >= yellow ? 1 : 0;
        out.add(new Need(label, reading, level,
                yellow <= 0 ? 1 : Math.max(0, Math.min(1, value / yellow)),
                kind, go, care, school, value, yellow, red, true, 0, Double.NaN, a, b));
    }

    /** Lower is worse. */
    static void under(List<Need> out, String label, String reading, double value, double yellow, double red,
                      Kind kind, Go go, CareType care, EducationType school, double a, double b) {
        int level = value <= red ? 2 : value <= yellow ? 1 : 0;
        out.add(new Need(label, reading, level,
                value <= 0 ? 1 : Math.max(0, Math.min(1, yellow / value)),
                kind, go, care, school, value, yellow, red, false, 0, Double.NaN, a, b));
    }

    /** A thing that is simply true or not. */
    static void flag(List<Need> out, String label, String reading, boolean bad, boolean severe,
                     Kind kind, Go go, double value) {
        out.add(new Need(label, reading, bad ? (severe ? 2 : 1) : 0, bad ? 1 : 0,
                kind, go, CareType.NONE, EducationType.NONE, value, 1, 1, true, 0, Double.NaN, 0, 0));
    }

    /**
     * ...AND WHAT IS ALREADY ON THE WAY (0.7.20). The need at `at`, if there
     * is one, says what of the buildings that answer it is on site, for
     * anybody's order - "1 on the way, ~8 mo", the soonest of them by the
     * pace this month's plan gives the site (Game.onSitePaceMonths(), ASH1 finding 8) - and a red one falls to
     * amber: the city has done something about it, and it is waiting on the
     * builders.
     */
    static void onTheWay(Game game, Words w, List<Need> out, SitePace pace, int at,
                         java.util.function.Predicate<BuildingsTemplate> serves) {
        if (at < 0 || at >= out.size()) return;
        long units = 0;
        double soonest = Double.NaN;
        for (BuildingsStacks site : game.getBuildingManager().getStacksUnderConstruction()) {
            if (!serves.test(site.getBuilding())) continue;
            units += site.getUnderConstruction();
            double months = game.onSitePaceMonths(site.getBuilding(), pace.plan());
            if (!Double.isNaN(months) && !(months >= soonest)) soonest = months;
        }
        if (units <= 0) return;
        Need n = out.get(at);
        out.set(at, n.withOnSite(" · " + Formats.INSTANCE.count(units) + " on the way, " + w.monthsWait(soonest),
                units, soonest, Math.min(n.level(), 1)));
    }

    /** The same, for the need just measured. */
    static void onTheWay(Game game, Words w, List<Need> out, SitePace pace,
                         java.util.function.Predicate<BuildingsTemplate> serves) {
        onTheWay(game, w, out, pace, out.size() - 1, serves);
    }

    /** This month's plan of the sites (Game.sitesPlan()), struck the first time a row on the way asks and read by every row after it; made in measure() and gone with it. */
    static final class SitePace {
        private final Game game;
        private BuildingManager.Plan plan;

        SitePace(Game game) { this.game = game; }

        BuildingManager.Plan plan() {
            if (plan == null) plan = game.sitesPlan();
            return plan;
        }
    }

    /**
     * One network: how much of its capacity is spoken for, and whether it is
     * still meeting demand. NOT THE RATIO: it sits at 1.00 until the city is
     * already throttled. Listed on the LOAD, from the .75 the dashboard's
     * RESOURCES line used, red once over; read since 0.7.41 as served, the
     * same fraction the other way up and unclamped (it read the load).
     *
     * @param ratio min(supply/demand, 1) - under one the city is being
     *              throttled; unread since 0.7.41, when the reading became
     *              served, which says the same under 100% and more over it.
     */
    static void network(List<Need> out, String label, Kind kind,
                        double demand, double supply, double ratio) {
        network(out, label, kind, demand, supply, ratio, "");
    }

    /** ...with the words that say what the share is read at after "served" (POWER: AT_THE_PEAK_HOUR); water's are none. Each at its own yellow line (networkYellow()). */
    static void network(List<Need> out, String label, Kind kind,
                        double demand, double supply, double ratio, String at) {
        if (supply <= 0) {
            // Nothing built: a city drawing nothing is not short of anything;
            // one drawing something with no plant is very short indeed.
            if (demand > 0) {
                out.add(new Need(label, "nothing supplying it", 2, 1, kind, Go.UTILITIES,
                        CareType.NONE, EducationType.NONE, Double.POSITIVE_INFINITY,
                        networkYellow(kind), NETWORK_RED, true, 0, Double.NaN, supply, demand));
            }
            return;
        }
        // Read as served (0.7.41): it was the load, "75% of capacity", or
        // "only 92% supplied" once short; listed on the load still.
        double load = demand / supply;
        over(out, label, servedPct(servedShare(supply, demand)) + " " + SERVED + at,
                load, networkYellow(kind), NETWORK_RED, kind, Go.UTILITIES, CareType.NONE, EducationType.NONE,
                supply, demand);
    }

    /**
     * SEATS AGAINST WHO WOULD COME, for the schools above the basic ladder:
     * what the schools hold, and the student body this city would sustain -
     * so a bigger second number means another building fills. One row per
     * school, and none below a class's worth (SEATS_FLOOR) or, with no school
     * of its kind yet, half the smallest school (below).
     *
     * ...AND BE HIRED (0.7.51). Jerus: "universities and education other
     * than elem middl and high schools tend to be overstated and way too
     * early sometimes". The second number was who would come if seats were
     * free (wouldCome()), the whole band under the school times who is
     * willing; nothing asked whether the city had work for the graduates.
     * A founded city of 118 people with five university posts was told to
     * build a $417M university for 33; his own city has 11,583 university
     * seats with nobody in them, and 1,043 lawyers for 75 law posts. It is
     * the student body the city would both get and hire now (wanted()):
     * the smaller of who would come and the posts the degree fills. A first
     * school is listed only once those would fill half the smallest that
     * teaches it (listsSchool()) - the businesses' first-plant rule.
     */
    static void seatsWanted(Game game, Words w, List<Need> out, SitePace pace) {
        PopulationManager pm = game.getPopulationManager();
        double[] seatsBy = game.getBuildingManager().getStaffedEducationPlaces(pm.getJobFillRate());

        for (EducationType type : EducationType.values()) {
            if (type == EducationType.NONE || type.isBasic()) continue;
            double want = wanted(game, type, 0, 1);
            double seats = seatsBy[type.ordinal()];
            if (!listsSchool(game, type, want, seats)) continue;
            over(out, type.getLabel().toUpperCase(),
                    String.format("%s seats, %s would come and be hired", w.people(seats), w.people(want)),
                    want / Math.max(seats, 1), SEATS_YELLOW, SEATS_RED,
                    Kind.HIGHER_SCHOOL, Go.EDUCATION, CareType.NONE, type, seats, want);
            onTheWay(game, w, out, pace, t -> t.getTeaches() == type);
        }
    }

    /* ----- the student body the city would get and hire (0.7.51) ----- */

    /** A first school above the ladder is listed once the students it would get and hire fill this share of the smallest that teaches it - the firms' first-plant share (Materials.FIRST_PLANT_UTILISATION, Agriculture.FIRST_FARM_UTILISATION). */
    public static final double FIRST_SCHOOL_SHARE = BuildAdvice.FIRST_WORK_SHARE;

    /**
     * Whether a school above the ladder is a row: a class's worth wanted (SEATS_FLOOR), and with no school of its kind yet, FIRST_SCHOOL_SHARE
     * of the smallest school's. The founding schools' places (EDU2) are no school of its kind: a town with fifty of them does not need a
     * university of two thousand for its fifty-first student.
     */
    public static boolean listsSchool(Game game, EducationType type, double want, double seats) {
        if (!(want >= SEATS_FLOOR)) return false;
        return seats > game.getBuildingManager().foundingPlaces(type) || want >= FIRST_SCHOOL_SHARE * smallestSchool(game, type);
    }

    /** The seats of the smallest building that teaches this; 0 when none does. */
    public static double smallestSchool(Game game, EducationType type) {
        double least = Double.MAX_VALUE;
        for (BuildingsTemplate t : game.getBuildingManager().getKnownTemplates()) {
            if (t.getTeaches() == type && t.getCapacity() > 0) least = Math.min(least, t.getCapacity());
        }
        return least == Double.MAX_VALUE ? 0 : least;
    }

    /**
     * The student body the city would get and hire, `months` from now with
     * its posts grown by k: the smaller of who would come by then
     * (wouldComeAt()) and the posts their degree would fill (hires()).
     * wanted(type, 0, 1) is now: NEEDS YOU's row and the Build tab's ring.
     */
    public static double wanted(Game game, EducationType type, double months, double k) {
        return Math.min(wouldComeAt(game, type, months), hires(game, type, k));
    }

    /** Who would come `months` from now: wouldCome()'s arithmetic with the feeder's graduates by then added to the band (feederOver()); at 0 it is wouldCome(). */
    public static double wouldComeAt(Game game, EducationType type, double months) {
        if (type == EducationType.NONE || type.isBasic()) return 0;
        Education schools = game.getEducation();
        double eligible = schools.eligibleFor(type, game.getPopulationManager()) + feederOver(game, type, months);
        return eligible * schools.willingShare(type, game.getLabourMarket()) * Education.ENROLMENT_RATE * type.months();
    }

    /**
     * The feeder's graduates over the next `months`: for a college or a
     * university the high schools' diplomas a month at the ladder's saved
     * coverage (Education.schoolLeavers(), advanceMonth()'s flow) times the
     * months; for a professional school the first whole `months` of the
     * university's cohorts in flight. None at 0.
     */
    public static double feederOver(Game game, EducationType type, double months) {
        if (!(months > 0)) return 0;
        Education e = game.getEducation();
        if (type.isProfessional()) {
            double[] q = e.cohortsInFlight(EducationType.UNIVERSITY);
            double sum = 0;
            for (int i = 0; i < Math.min(q.length, (int) Math.floor(months)); i++) sum += q[i];
            return sum;
        }
        return e.schoolLeavers(game.getCohorts(), game.getLabourMarket()) * months;
    }

    /**
     * The posts this school's graduates would take, as a student body: the
     * posts of the band it qualifies for (a professional school: its
     * licence's posts), standing and on site, grown by k, less the people
     * already qualified for them - or, if more, the licences the sector that
     * wants them waits on to open a practice (ASH3) - and the posts their holders leave as they
     * age out over one course (AgeBand.ADULT's outflow), which a school has
     * to replace however many there are.
     */
    public static double hires(Game game, EducationType type, double k) {
        if (type == EducationType.NONE || type.isBasic()) return 0;
        BuildingManager bm = game.getBuildingManager();
        PopulationManager pm = game.getPopulationManager();
        // ...the research posts among them (R3): a graduate takes a post a grant bought as one a building offers (Game.getJobs()).
        long[] posts = game.getJobs();
        double[] coming = new double[JobType.values().length];
        for (BuildingsStacks site : bm.getStacksUnderConstruction()) {
            // ...each with the posts it will open with (QN1, NewUnit): a plant on site whose new recipe differs from the fleet's.
            NewUnit unit = bm.newUnit(site.getBuilding());
            for (JobType j : JobType.values()) coming[j.ordinal()] += site.getUnderConstruction() * (double) unit.getJobs(j);
        }
        double standing = 0, onSite = 0, qualified;
        if (type.isProfessional()) {
            JobType j = type.licenses();
            standing = posts[j.ordinal()];
            onSite = coming[j.ordinal()];
            qualified = pm.getLicensed(j);
        } else {
            for (JobType j : JobType.values()) {
                if (WageBand.of(j) != type.produces()) continue;
                standing += posts[j.ordinal()];
                onSite += coming[j.ordinal()];
            }
            qualified = pm.workforceByBand()[type.produces().ordinal()];
        }
        double vacant = Math.max(0, k * (standing + onSite) - qualified);
        // ...and a practice the city cannot open for want of this licence (ASH3, finding 15): its posts are neither standing nor on site, so
        // they are in no vacancy above, and a sector held for want of engineers asked for no school. The larger of the two, not their
        // sum: the wait counts the licences the practices ON SITE will ask for too (BusinessServices.licencesShort()), and those are the
        // posts onSite already holds vacant above - a vacancy already counted is not counted twice.
        if (type.isProfessional()) {
            vacant = Math.max(vacant, game.getSectors().businessServices().licencesShort(game, type.licenses()));
        }
        double leaving = Math.min(qualified, standing) * type.months() * AgeBand.ADULT.monthlyOutflowRate();
        return vacant + leaving;
    }

    /** The student body a school above the ladder would hold if seats were free: eligible x willing x the enrolment rate, times the course. The Services page's; NEEDS YOU reads wanted() since 0.7.51, no more than would be hired. */
    public static double wouldCome(Game game, EducationType type) {
        if (type == EducationType.NONE || type.isBasic()) return 0;
        Education schools = game.getEducation();
        double wanted = schools.eligibleFor(type, game.getPopulationManager())
                * schools.willingShare(type, game.getLabourMarket()) * Education.ENROLMENT_RATE;
        return wanted * type.months();
    }

    /**
     * FALLS DUE (0.7.24). The bottom strip coloured its maturities red at
     * three months or less (the strip's maturity chip, until the strip
     * left the frame for the Finances hub); that rule is this row, at the
     * same threshold, pointing to Finances. The soonest of the city's paper,
     * and what of it falls due inside the window. Nothing listed while none
     * does.
     */
    static void fallsDue(Game game, Words w, List<Need> out) {
        DebtManager ledger = game.getDebtManager();
        int month = game.getMonth();
        int soonest = Integer.MAX_VALUE;
        double dueSoon = 0;
        for (Debt debt : ledger.getDebt()) {
            int gap = debt.getMaturityMonth() - month;
            soonest = Math.min(soonest, gap);
            if (gap <= FALLS_DUE_MONTHS) dueSoon += debt.getOustandingPrincipal();
        }
        if (soonest == Integer.MAX_VALUE) return;
        boolean due = soonest <= FALLS_DUE_MONTHS;
        String when = soonest <= 0 ? "this month" : soonest == 1 ? "in 1 mo" : "in " + soonest + " mo";
        out.add(new Need("FALLS DUE", due ? w.money(dueSoon) + " " + when
                        + (game.getRollover().getMode() == Rollover.Mode.MANUAL ? ", by hand" : ", the rollover's")
                        : "nothing inside " + FALLS_DUE_MONTHS + " months",
                due ? 2 : 0, due ? 1 : 0, Kind.FALLS_DUE, Go.FINANCES, CareType.NONE, EducationType.NONE,
                soonest, FALLS_DUE_MONTHS, FALLS_DUE_MONTHS, false, 0, Double.NaN, dueSoon, 0));
    }
}
