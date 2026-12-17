package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Every open condition the game warns of, one entry a kind, and what the player has put away.
 *
 * <p>WHY (UX3, the alert row; Jerus's plan of the interface, docs/queue/UX1-notes.md). The same warnings were
 * told in five places, each measured where it was drawn: the header's "Needs you" chip and its drawer, the red
 * toasts, the inbox's standing notices, the bank's card on sixteen pages and Trade's four on every one of
 * its. A condition could stand in three of them at once and be missing from a fourth, and none of them could
 * be put away: the player who had decided to live with a short school read it every month. Here each is one
 * {@link Kind}, with one state, one figure and the page that mends it, and the interface measures none.
 *
 * <p>WHAT IS MEASURED AND WHAT IS KEPT. {@link #measure(Game)} reads the city as it stands, a pure reading of
 * the rows {@link CityNeeds} lists, the inbox's open conditions, the bank, the foreign accounts and the year book
 * ({@link Reading}). What is kept is a {@link Standing} for each kind: when it opened, when the player put it
 * away and at what step, and its figure's last {@link #TREND_MONTHS} months. {@link #takeMonth(Game)} moves the
 * standings on once a month, beside the inbox's; {@link #view(Game)} is the row as it would read now, so an
 * order placed between two months shows at once and an old save's row is whole before its next month runs.
 *
 * <p>THE RETURN RULE. A dismissed alert comes back when its figure crosses the next threshold past the one it
 * stood at (its {@link Reading#step()}), when a warning turns bad, or {@link #RETURN_MONTHS} months later if it still
 * holds; it leaves by itself the month its condition clears. Every one of those is a line of its story in the
 * inbox ({@link Inbox.AlertStory}).
 *
 * <p>THE COLOUR IS THE ONE VERDICT (UX17, 2026-12-01). A mark is red while its need's verdict is
 * ({@link CityNeeds.Need#verdictLevel()}), what the sidebar's circle, Build's ring and the need's page are coloured
 * by, and amber otherwise; it was red by NEEDS YOU's list, so a road at 104 to 111% served was a red mark beside an
 * amber "tight" circle. Three things are read apart:
 * <ul><li>WHETHER IT IS OPEN is still the list's line (and the inbox's, for general care), so no alert is lost; with
 * it, whenever the verdict is red.
 * <li>ITS STEPS are the figure's: the list's two lines and the shares under them, the whole of it among them. A served
 * need turns red where its step at 100% is crossed, under 100% and never at it.
 * <li>ITS RETURN reads those steps and that red, and no margin of its own: the mark has to be the circle's colour at
 * every redraw, and a figure that sits on its line is held by {@link #SAME_MONTHS} and the step it was put away at. A
 * building that opens is no worsening: the verdict is not eased while one is on site, so nothing turns red when it is done.
 * </ul>
 */
public final class Alerts {

    /** How many months of an alert's figure are kept, and drawn on its page. */
    public static final int TREND_MONTHS = 24;

    /** How long a dismissal holds while the condition does: a year on, the alert is back. */
    public static final int RETURN_MONTHS = 12;

    /** How long after an alert cleared the same condition back is the same alert: its opening and its dismissal stand, so a figure that sits on its line does not open a new one each month. */
    public static final int SAME_MONTHS = 3;

    /** How many marks the row shows; the rest fold into one "+N". */
    public static final int SHOWN = 8;

    /** Out of work past this share of the workforce is high, and a mark, red where the Jobs circle is (CityNeeds.joblessLevel()): CityNeeds' line (UX4), the People page's and the sidebar's. */
    public static final double OUT_OF_WORK = CityNeeds.JOBLESS_HIGH;

    /** A city that lost this share of its people in twelve months is shrinking: past it an amber mark (the strip's month net flickers; a year of it does not). */
    public static final double POPULATION_FALL = .005;

    /** Real output down by more than this in twelve months is falling: under it the strip reads "flat". */
    public static final double OUTPUT_FALL = .0005;

    /** Prices falling faster than this a year are collapsing, whatever the target: the strip's red (UserInterface.STRIP_DEFLATION_ALARM). */
    public static final double DEFLATION = .10;

    /** What a running outbreak worsens by: the shares of the workforce off sick. */
    private static final double[] SICK_STEPS = {CityNeeds.SICK_YELLOW, CityNeeds.SICK_RED, .20, .30, .50};

    /** What a served share worsens by past its red line: the shares of the need still met. */
    private static final double[] SERVED_STEPS = {1, .75, .50, .25, .10};

    /** A bank's strain past this has no share to say: there is no room at all under what it has lent (Bank.strain()). */
    private static final double NO_ROOM = 1e6;
    private static final String NO_BANK = "There is no bank", FAILED_BANK = "The bank has failed";
    private static final String LENDING_LIMIT = "The bank has lent all it can";
    private static final String CAPITAL_STOP = "The money is leaving";

    /** What a share that is worse as it rises worsens by past its red line. */
    private static final double[] SHARE_STEPS = {.40, .60, .80};

    /* =====================================================================
       THE KINDS, AND THE PAGES THAT MEND THEM
       ===================================================================== */

    /** How a kind's figure is written. */
    public enum Unit {
        /** No figure: the condition holds or it does not. */
        NONE,
        /** A share, "62%". */
        SHARE,
        /** A share to a tenth, "2.4%". */
        FINE_SHARE,
        /** A multiple, "1.6x". */
        TIMES,
        /** A headcount or a count of things. */
        COUNT,
        /** Months. */
        MONTHS,
        /** Years of revenue. */
        YEARS,
        /** The model's thousands. */
        MONEY,
        /** Ground, in square feet. */
        AREA
    }

    /** A page that mends an alert: what a button opens, and the words on it. The interface holds the door for each. */
    public enum Page {
        UTILITIES("Build > Utilities"), ROADS("Build > Infrastructure"), HEALTHCARE("Build > Healthcare"), HEALTH("Services > Health"), EDUCATION("Build > Education"),
        SAFETY("Build > Safety"), HOMES("Build > Homes"), SHOPS("Build > Shops"), FOOD_PROMISE("Policy > Transfers > Food"),
        LAND("Land office"), LANDMASS("Land office"), BUILDERS("Construction > Investors"), CONSTRUCTION("Construction"),
        AUTO_BUILD("Build > Overview"), FINANCES("Finances"), RATE("Finances > Your rate"),
        LADDER("Finances"), BANK("Bank"), BANK_CAPITAL("Bank > Capital & owners"), LENDING("Bank > Lending"),
        PENSIONS("Policy > Transfers > Pensions"), WAGES("Policy > Wages"), TAXES("Policy > Taxes"), MONEY("Bank > The dials"),
        GOVERNMENT("Government > Overview"), WORK("People"), PEOPLE("People"), REPORTS("History"),
        RESERVES("Buy or sell foreign money"), LEAVING("The money that can leave"), DOLLAR_DEBT("The dollar debt"), SAVES("Save and load"),
        /** The pages a group of alerts is answered by as a whole (UX23, the Alerts page's group heads): never a kind's own page. */
        SERVICES("Services"), INFRASTRUCTURE("Infrastructure"), SECTORS("Sectors");

        private final String label;

        Page(String label) { this.label = label; }

        /** Resolve the destination only when displaying the link. Both the currency
         * and the most recent unresolved island can change after an alert opens. */
        public String label(Game game) {
            return switch (this) {
                case RESERVES, LEAVING, DOLLAR_DEBT -> "Trade > " + vaultTab();
                case LANDMASS -> islandLabel(game);
                default -> label;
            };
        }

        /** The detailed alert can offer two different jumps on the same Trade tab. */
        public String destination(Game game) {
            return switch (this) {
                case RESERVES, LEAVING, DOLLAR_DEBT -> label(game) + "\n" + label;
                default -> label(game);
            };
        }

        public static String vaultTab() { return "The vault and the " + Currency.writing().symbol(); }

        public static int newestIsland(Game game) {
            for (Notice n : game.getInbox().newestFirst()) {
                int island = n.isResolved() ? -1 : LandmassView.noticeId(n.getKey());
                if (island >= 0) return island;
            }
            return -1;
        }

        private static String islandLabel(Game game) {
            int island = newestIsland(game);
            if (island < 0) return LAND.label;
            BuildAdvice.Link link = BuildAdvice.islandLink(game, island);
            var door = LandmassView.noticeDoor(game.getLandManager().getLandmasses(), island, link);
            if (door == LandmassView.Door.LAND_OFFICE) return LAND.label;
            var catalogue = game.getBuildingManager().getTemplates();
            BuildingsTemplate card = door == LandmassView.Door.PORT ? LandmassView.portFor(catalogue)
                    : link != null && link.bridge() != null ? link.bridge() : LandmassView.bridgeFor(catalogue);
            return card == null ? ROADS.label : "Build > " + card.getName();
        }
    }

    /**
     * The page an alert is answered by, as the Alerts page groups its rows (UX23): the needs' order, people, services, the
     * ground, the money, the business, and the game's own last. Each names the page its head links to.
     */
    public enum Group {
        PEOPLE("People", Page.PEOPLE), SERVICES("Services", Page.SERVICES), GROUND("Infrastructure", Page.INFRASTRUCTURE),
        MONEY("Bank · Trade · Finances", Page.FINANCES), BUSINESS("Sectors", Page.SECTORS), GAME("The game", Page.SAVES);

        private final String label;
        private final Page home;

        Group(String label, Page home) {
            this.label = label;
            this.home = home;
        }

        /** The head's name. */
        public String label() { return label; }

        /** The page the head's link opens. */
        public Page home() { return home; }
    }

    /** The group an alert's kind is answered in: the page of the people, of the services, of the ground and the works on it, of the money, of the firms, or the game's. */
    public static Group groupOf(Kind kind) {
        return switch (kind) {
            case HOMES, FOOD, OUT_OF_WORK, POPULATION, WAGES -> Group.PEOPLE;
            case GENERAL_CARE, CHILDCARE, SENIOR_CARE, DEAD, PLOTS, DISEASE, SCHOOLS, COLLEGES, CRIME, CELLS -> Group.SERVICES;
            case POWER, WATER, STREETS, HIGHWAYS, LAND, ISLANDS, BUILDERS, OVERTIME, AUTO_BUILD -> Group.GROUND;
            case TREASURY, BANK, BANK_MINIMUM, BORROWING, FALLS_DUE, PENSIONS, BUDGET, PRICES, DEFLATION, WEALTH, IMPORT_COVER, MONEY_LEAVING,
                    DOLLAR_DEBT -> Group.MONEY;
            case BUSTS, OUTPUT -> Group.BUSINESS;
            case AUTOSAVE -> Group.GAME;
        };
    }

    /**
     * What an alert is about, one a page that mends it: the order a city is built in, which is the row's order inside a
     * month. Saved by name, so a name never changes.
     */
    public enum Kind {
        POWER("Power", "The plants and the wires cannot carry the year's peak hour with the margin the grid wants. Short of it the city goes dark for part of the month, and what is dark makes nothing."),
        WATER("Water", "The city draws close to all the water it can make. Past that everybody is rationed."),
        STREETS("Streets", "The streets carry more than they flow freely at. Everything that is driven slows with them."),
        HIGHWAYS("Highways", "Through traffic with no highway to take it is on the city's streets, and takes their room."),
        GENERAL_CARE("General care", "Part of the city cannot see a doctor. The sick rate rises with it: work is not done, and the long sick die."),
        CHILDCARE("Childcare", "Part of the city's children have no place. More infants die, and fewer are born."),
        SENIOR_CARE("Senior care", "Part of the city's old have no place. More of them die, and the homes draw fewer of them."),
        DEAD("The dead", "People wait for a burial. Every one of them adds to the sick rate, and they do not clear by themselves."),
        PLOTS("Burial plots", "The cemeteries fill, and a plot taken does not come back. A cemetery or a crematorium is the way out."),
        DISEASE("Disease", "Illness is running through the city: work is not done and people die of it."),
        SCHOOLS("Schools", "Part of the city's children have no school, and grow up without the diploma most posts ask for."),
        COLLEGES("Higher schools", "Students would come and be hired, and there are no seats for them."),
        CRIME("Crime", "Crime runs above Canada's. Police take most of it off; work, homes and money remove the reasons."),
        CELLS("Cells", "People the police caught have no cell to go to, so they are still on the street."),
        HOMES("Homes", "People want a home and there is none for them: they have nowhere to live, or live overcrowded."),
        FOOD("Food", "People go short of food. Either the shops cannot serve them or they cannot pay for a basket."),
        LAND("Land", "The ground the city owns is built on or held. With none free nobody can break ground: no homes, no shops, no works."),
        ISLANDS("Unlinked ground", "The city owns ground no port or bridge links. Nothing may be built on it until one does."),
        BUILDERS("Builders", "The builders are short of crews for what is ordered, or of orders for their crews. Short, every order costs more and waits longer."),
        OVERTIME("Overtime", "A rushed site goes into a month of overtime that does less than a normal month's work, for more pay."),
        AUTO_BUILD("Automatic building", "A service is under its margin and automatic building could not order for it. What held it back is said below."),
        TREASURY("Treasury", "The city holds less cash than a month of its tax."),
        BANK("The bank", "The commercial bank cannot lend as it should: there is none, it has failed, or it has lent all it can fund."),
        BANK_MINIMUM("The bank's capital", "The bank's capital fell under the minimum the city requires. Under it, it lends only what keeps its borrowers going; back over it, it pays nothing out until it has stayed there a year."),
        BORROWING("Borrowing", "The market's rate for the city is at its ceiling: what the city owes is more than lenders will price."),
        FALLS_DUE("Falls due", "City paper matures within three months."),
        PENSIONS("Pensions", "The pensions cost more than is put aside for them, and the budget does not cover the gap."),
        WAGES("Wages", "Wage bands sit on the minimum wage with people spare in them."),
        BUDGET("The budget", "The city spends more than it takes. The gap comes out of the treasury, then out of debt."),
        PRICES("Trust in the bank", "Prices miss the target and the central bank does not lean against it, so people trust it less and expect more of the same."),
        DEFLATION("Falling prices", "Prices fall fast, so what is owed weighs more each month."),
        BUSTS("Busts", "Firms went bust this month and the bank wrote their loans off. A sector keeps losing firms while it owes more than its plant can carry."),
        WEALTH("Government wealth", "What the government holds, against a year of its revenue, is out of the bands where it is neither short of money nor sitting on it."),
        OUT_OF_WORK("Out of work", "More people are out of work than a healthy city has between jobs."),
        POPULATION("Population", "The city has lost people over the year: more left or died than came or were born."),
        OUTPUT("Output", "The city made less over the year than the year before, with prices taken out."),
        IMPORT_COVER("Import cover", "The vault holds too few months of what the city buys abroad, and the world prices its currency for a crisis."),
        MONEY_LEAVING("Money leaving", "Foreign money parked in the city's bank is leaving, or could: what the vault holds against it is thin."),
        DOLLAR_DEBT("Dollar debt", "The city owes the world more in dollars than it holds."),
        AUTOSAVE("Autosaves", "The game could not keep the city's autosave. Until it can, only a save of your own is kept.");

        private final String label, means;

        Kind(String label, String means) {
            this.label = label;
            this.means = means;
        }

        /** The kind's short name, for a list and the page's path. */
        public String label() { return label; }

        /** What it is to the city, in a sentence or two. */
        public String means() { return means; }

        /** The kind saved under this name, or null: a save from a later version. */
        static Kind named(String name) {
            for (Kind k : values()) if (k.name().equals(name)) return k;
            return null;
        }
    }

    /** The inbox's conditions that are an alert's, and the kinds each is told by. A key that is none of these is a letter. */
    private static final Map<String, List<Kind>> CONDITIONS = Map.ofEntries(
            Map.entry("shedding", List.of(Kind.BUILDERS)),
            Map.entry("landlock", List.of(Kind.LAND)),
            Map.entry("bank", List.of(Kind.BANK)),
            Map.entry("defaults", List.of(Kind.BUSTS)),
            Map.entry("healthcare", List.of(Kind.GENERAL_CARE, Kind.CHILDCARE, Kind.SENIOR_CARE, Kind.DEAD)),
            Map.entry("crime", List.of(Kind.CRIME, Kind.CELLS)),
            Map.entry("influenza", List.of(Kind.DISEASE)),
            Map.entry("overtime", List.of(Kind.OVERTIME)),
            Map.entry("autobuild", List.of(Kind.AUTO_BUILD)),
            Map.entry("autosave", List.of(Kind.AUTOSAVE)),
            Map.entry("autosave-attempt", List.of(Kind.AUTOSAVE)),
            Map.entry("autosave-paused", List.of(Kind.AUTOSAVE)),
            Map.entry("saved-history", List.of(Kind.AUTOSAVE)));

    /** The kinds an inbox notice is told by, empty for a letter: what happened once and is read once (the bank's letters, a rollover's sale, the gold's, a technology found, a demolition done). */
    public static List<Kind> kindsOf(String noticeKey) {
        if (noticeKey == null) return List.of();
        if (LandmassView.noticeId(noticeKey) >= 0) return List.of(Kind.ISLANDS);
        GovernmentView.Band band = wealthBand(noticeKey);
        if (band != null) return isWarned(band) ? List.of(Kind.WEALTH) : List.of();
        return CONDITIONS.getOrDefault(noticeKey, List.of());
    }

    /** Whether a notice is a letter: it stays in the inbox and is never a mark. */
    public static boolean isLetter(Notice notice) {
        return kindsOf(notice.getKey()).isEmpty();
    }

    /** The wealth band a standing notice's key names, or null for another key. */
    private static GovernmentView.Band wealthBand(String key) {
        if (key == null || !key.startsWith(Inbox.WEALTH_BAND_PREFIX)) return null;
        String name = key.substring(Inbox.WEALTH_BAND_PREFIX.length());
        for (GovernmentView.Band b : GovernmentView.Band.values()) if (b.name().equals(name)) return b;
        return null;
    }

    /** The wealth bands a mark warns of: short of money at one end, sitting on it at the other. */
    private static boolean isWarned(GovernmentView.Band band) {
        return band == GovernmentView.Band.BROKE || band == GovernmentView.Band.THIN || band == GovernmentView.Band.HOARDING;
    }

    /* =====================================================================
       A READING: one kind, as the city stands
       ===================================================================== */

    /**
     * One kind as the city stands.
     *
     * @param holds   whether it is open
     * @param bad     red when it holds; else amber
     * @param value   its figure; not a number where the city has none
     * @param steps   what the figure worsens by, the mildest first
     * @param higherWorse which way that is
     * @param atLeast the fewest steps crossed while it holds, whatever the figure: 1, or more where the condition is past any figure (a failed bank)
     * @param title   what is wrong, in a few words; line the same with its figures
     * @param count   how many of the kind hold (three islands, two schools), at least 1
     * @param pages   the pages that mend it, the first the one that answers it best
     * @param need    the row of NEEDS YOU it reads, or null
     * @param said    what else is known of it, a line each (the standing notice's words)
     * @param headline the figure the line is about where that is not the value in its unit ("" for the value): what figure() prints (UX23, CHECK 4); never what a month reads
     */
    public record Reading(Kind kind, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, int atLeast,
                          Unit unit, String title, String line, int count, List<Page> pages, CityNeeds.Need need, List<String> said, String headline) {

        /** A row's reading and the hot money's reason start in the small letters their own places want: here the line stands alone, a sentence. */
        public Reading {
            line = line.isEmpty() ? line : Character.toUpperCase(line.charAt(0)) + line.substring(1);
            headline = headline == null ? "" : headline;
        }

        /** A reading whose figure is its value in its unit: the one most kinds are. */
        public Reading(Kind kind, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, int atLeast,
                       Unit unit, String title, String line, int count, List<Page> pages, CityNeeds.Need need, List<String> said) {
            this(kind, holds, bad, value, steps, higherWorse, atLeast, unit, title, line, count, pages, need, said, "");
        }

        /** The same reading whose figure prints this: the number its line is about (CHECK 4). */
        Reading headed(String headline) {
            return new Reading(kind, holds, bad, value, steps, higherWorse, atLeast, unit, title, line, count, pages, need, said, headline);
        }

        /** How many of its steps the figure has crossed, at least 1 while it holds and 0 while it does not. */
        public int step() {
            return holds ? Math.max(atLeast, crossed()) : 0;
        }

        /** How many of its steps the figure has crossed, whatever holds. */
        public int crossed() {
            int n = 0;
            if (Double.isNaN(value)) return 0;
            for (double s : steps) if (higherWorse ? value >= s : value <= s) n++;
            return n;
        }

        /** An empty book can give zero strain even when no bank can lend.
         * Keep the measured value and dismissal steps, but lead with the actual warning. */
        public boolean bankUnavailable() {
            return kind == Kind.BANK && (NO_BANK.equals(title) || FAILED_BANK.equals(title));
        }

        /** The figure in words, or "" where there is none. */
        public String figure() {
            if (bankUnavailable()) return "";
            return headline.isEmpty() ? valueWords() : headline;
        }

        /** The reading, in the same units as its trend and thresholds. */
        public String valueWords() {
            return !hasFigure() || Double.isNaN(value) ? "" : words(unit, value);
        }

        /** Whether the figure is one with steps to draw its months against. */
        public boolean hasFigure() {
            return unit != Unit.NONE;
        }

        /** The threshold the figure last crossed, in words; "" where there is none. */
        public String crossedWords() {
            int n = crossed();
            return !hasFigure() || n == 0 ? "" : words(unit, steps[n - 1]);
        }

        /** The next threshold its figure would cross, in words; "" where there is none past this one. */
        public String nextWords() {
            return pastWords(crossed());
        }

        /** The figure that brings it back once it has been put away at a step, in words; "" where none is past it. */
        public String pastWords(int step) {
            return !hasFigure() || step >= steps.length ? "" : words(unit, steps[step]);
        }

        /** The first of Build's suggestions that is for the need it reads: the whole measure, its kind of care or its school with it; null for none. */
        public BuildAdvice.Suggestion answeredBy(List<BuildAdvice.Suggestion> advice) {
            BuildAdvice.Measure m = need == null || !need.cityBuilds() ? null : BuildAdvice.measureOf(need);
            if (m != null) for (BuildAdvice.Suggestion s : advice) if (m.equals(s.measure())) return s;
            return null;
        }
    }

    /**
     * How far the city believes the bank, a whole per cent, floored so a trust under CityNeeds.TRUST_RED never reads as half: "29%" for 29.6%.
     * The one way trust is written (the strip, Policy, the central bank's page and this alert's figure: ui.Money.trust is this), where the
     * alert's figure was words(SHARE), which rounds, and read 30% beside the strip's 29% (UX23, CHECK 5).
     */
    public static String trustWords(double credibility) { return String.format("%.0f%%", Math.floor(credibility * 100 + 1e-9)); }

    /** A figure in a kind's unit. */
    public static String words(Unit unit, double v) {
        if (!Double.isFinite(v)) return "—";
        Formats f = Formats.INSTANCE;
        return switch (unit) {
            case NONE -> "";
            case SHARE -> f.percentage(v, "%.0f%%");
            case FINE_SHARE -> f.percentage(v, "%.1f%%");
            case TIMES -> Formats.times(v);
            case COUNT -> f.count(v);
            case MONTHS -> String.format(v == Math.rint(v) ? "%,.0f mo" : "%,.1f mo", v);
            case YEARS -> String.format("%.1f years", v);
            case MONEY -> f.sum(v);
            case AREA -> LandManager.areaWords(v);
        };
    }

    /** Every kind as the city stands, in the kinds' order: those open and those not, since the figure of one that is not is what its trend draws. */
    public static List<Reading> measure(Game game) {
        return new Measure(game).all();
    }

    /** The reading of the city: a fresh one a measure, gone with it. */
    private static final class Measure {

        private final Game game;
        private final Inbox inbox;
        private final Map<CityNeeds.Kind, List<CityNeeds.Need>> needs = new EnumMap<>(CityNeeds.Kind.class);
        private final EnumMap<Kind, Reading> out = new EnumMap<>(Kind.class);

        Measure(Game game) {
            this.game = game;
            this.inbox = game.getInbox();
            for (CityNeeds.Need n : CityNeeds.measure(game, CityNeeds.PLAIN)) needs.computeIfAbsent(n.kind(), k -> new ArrayList<>()).add(n);
        }

        List<Reading> all() {
            services();
            people();
            ground();
            money();
            abroad();
            files();
            List<Reading> all = new ArrayList<>();
            for (Kind k : Kind.values()) all.add(out.getOrDefault(k, none(k)));
            return all;
        }

        /* ----- the pieces ----- */

        /** A kind's figure printed as the number its line is about (CHECK 4): what is printed only, never the value, the steps or what a month reads. */
        private void headed(Kind k, String figure) {
            Reading r = out.get(k);
            if (r != null && !figure.isEmpty()) out.put(k, r.headed(figure));
        }

        private static Reading none(Kind k) {
            return new Reading(k, false, false, Double.NaN, new double[0], true, 1, Unit.NONE, "", "", 1, List.of(), null, List.of());
        }

        private CityNeeds.Need need(CityNeeds.Kind kind) {
            List<CityNeeds.Need> all = needs.get(kind);
            return all == null ? null : all.get(0);
        }

        private CityNeeds.Need care(CareType type) {
            for (CityNeeds.Need n : needs.getOrDefault(CityNeeds.Kind.CARE, List.of())) if (n.care() == type) return n;
            return null;
        }

        private void put(Kind k, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, Unit unit,
                         String title, String line, int count, CityNeeds.Need need, List<String> said, Page... pages) {
            out.put(k, new Reading(k, holds, bad, value, steps, higherWorse, 1, unit, title, line, count, List.of(pages), need, said));
        }

        /** Red by the one verdict (UX17): what the need's circle, its ring, its row and its page are coloured by; the list's own level for a row with no share. */
        private static boolean red(CityNeeds.Need n) {
            return n.verdictLevel() >= 2;
        }

        /** Open while NEEDS YOU lists the row, and while its verdict is red: no red circle is without its mark. */
        private static boolean open(CityNeeds.Need n) {
            return n.level() > 0 || red(n);
        }

        /** A row of NEEDS YOU whose own figure is the alert's: open while the row is listed (open()), red while its verdict is (red()). */
        private void row(Kind k, CityNeeds.Need n, double value, double[] steps, boolean higherWorse, Unit unit, String title, Page... pages) {
            if (n == null) return;
            put(k, open(n), red(n), value, steps, higherWorse, unit, title, n.reading(), 1, n, List.of(), pages);
        }

        /** A served row: its figure the share of the need still met. */
        private void served(Kind k, CityNeeds.Need n, String subject, Page page) {
            if (n == null) return;
            CityNeeds.Served s = n.served();
            double share = s == null ? Double.NaN : s.share();
            String word = s == null || s.word() == null || s.level() == 0 ? CityNeeds.SHORT : s.word();
            row(k, n, finite(share), below(CityNeeds.servedLines(n.kind(), n.care())), false, Unit.SHARE, subject + " " + word, page);
        }

        private List<String> body(String key) {
            Notice n = inbox.live(key);
            return n == null ? List.of() : List.copyOf(n.getBody());
        }

        private boolean stands(String key) {
            return inbox.live(key) != null;
        }

        private String title(String key, String otherwise) {
            Notice n = inbox.live(key);
            return n == null || n.getTitle().isEmpty() ? otherwise : n.getTitle();
        }

        /* ----- the services ----- */

        private void services() {
            served(Kind.POWER, need(CityNeeds.Kind.POWER), "Power is", Page.UTILITIES);
            served(Kind.WATER, need(CityNeeds.Kind.WATER), "Water is", Page.UTILITIES);
            served(Kind.STREETS, need(CityNeeds.Kind.ROADS), "The streets are", Page.ROADS);
            CityNeeds.Need highways = need(CityNeeds.Kind.HIGHWAYS);
            if (highways != null) {
                row(Kind.HIGHWAYS, highways, finite(highways.value()), above(CityNeeds.HIGHWAY_MIN_FILL, CityNeeds.HIGHWAY_RED_FILL), true,
                        Unit.TIMES, "Through traffic wants a highway", Page.ROADS);
                // Its line is the share of through trips on highways, not the fill its steps are in (CHECK 4).
                double through = game.getInfrastructureManager().getThroughServed();
                if (Double.isFinite(through)) headed(Kind.HIGHWAYS, CityNeeds.servedPct(Math.min(1, through)));
            }

            // The doctor's alert opens at the inbox's own line, before NEEDS YOU lists the row: its notice was a warning too.
            CityNeeds.Need general = care(CareType.GENERAL);
            if (general != null) {
                double share = general.served() == null ? general.value() : general.served().share();
                boolean open = open(general) || general.value() < Inbox.GENERAL_SAID && game.getCohorts().total() > 0;
                put(Kind.GENERAL_CARE, open, red(general), finite(share),
                        joined(Inbox.GENERAL_SAID, below(new double[] {CityNeeds.GENERAL_YELLOW, CityNeeds.GENERAL_RED})), false, Unit.SHARE,
                        "General care is short", general.reading(), 1, general, open ? body("healthcare") : List.of(), Page.HEALTHCARE);
            }
            served(Kind.CHILDCARE, care(CareType.CHILDCARE), "Childcare is", Page.HEALTHCARE);
            served(Kind.SENIOR_CARE, care(CareType.SENIOR), "Senior care is", Page.HEALTHCARE);
            CityNeeds.Need dead = need(CityNeeds.Kind.DEAD);
            if (dead != null) row(Kind.DEAD, dead, finite(dead.value()), counts(1, 10), true, Unit.COUNT, "The dead wait for a burial", Page.HEALTHCARE);
            CityNeeds.Need plots = need(CityNeeds.Kind.PLOTS);
            if (plots != null) {
                row(Kind.PLOTS, plots, finite(plots.value()), new double[] {CityNeeds.PLOTS_YELLOW, CityNeeds.PLOTS_RED, 3, 1, 0}, false, Unit.MONTHS,
                        "The burial plots run out", Page.HEALTHCARE);
            }

            Health health = game.getHealth();
            boolean outbreak = health.isOutbreak(), flu = stands("influenza");
            int running = Math.max(1, game.getMonth() - health.getOutbreakStarted() + 1);
            String fluShare = words(Unit.FINE_SHARE, health.getInfluenzaRate());
            String illness = flu ? fluShare + " of the workforce off sick with influenza."
                    + " The wave follows the historical calendar."
                    : words(Unit.FINE_SHARE, health.getSickRate()) + " of the workforce off sick";
            if (outbreak) illness += flu ? " An ordinary outbreak is also running." : " · month " + running + " of the outbreak";
            Page[] doors = !flu ? new Page[] {Page.HEALTHCARE}
                    : outbreak ? new Page[] {Page.HEALTH, Page.HEALTHCARE} : new Page[] {Page.HEALTH};
            put(Kind.DISEASE, outbreak || flu, true, finite(health.getSickRate()), SICK_STEPS, true, Unit.FINE_SHARE,
                    flu ? title("influenza", "Influenza is in the city") : "An outbreak is running",
                    illness, outbreak && flu ? 2 : 1, null, body("influenza"), doors);
            if (flu) out.put(Kind.DISEASE, out.get(Kind.DISEASE).headed(fluShare));

            CityNeeds.Need schools = need(CityNeeds.Kind.BASIC_SCHOOLS);
            if (schools != null) served(Kind.SCHOOLS, schools, "Schools: " + schools.school().getLabel().toLowerCase(), Page.EDUCATION);
            higherSchools();

            CityNeeds.Need crime = need(CityNeeds.Kind.CRIME);
            if (crime != null) {
                put(Kind.CRIME, open(crime), red(crime), finite(crime.value()), above(CityNeeds.CRIME_YELLOW, CityNeeds.CRIME_RED),
                        true, Unit.TIMES, "Crime is running above Canada's", crime.reading(), 1, crime, body("crime"), Page.SAFETY);
            }
            CityNeeds.Need cells = need(CityNeeds.Kind.CELLS);
            if (cells != null) {
                row(Kind.CELLS, cells, finite(cells.value()), counts(CityNeeds.CELLS_YELLOW, CityNeeds.CELLS_RED), true, Unit.COUNT,
                        "Too few cells for the caught", Page.SAFETY);
            }
        }

        /** The schools above the ladder, one mark: a count of those listed, and the one with the fewest seats for who would come. */
        private void higherSchools() {
            CityNeeds.Need worst = null;
            double least = Double.NaN;
            int listed = 0;
            boolean bad = false;
            for (CityNeeds.Need n : needs.getOrDefault(CityNeeds.Kind.HIGHER_SCHOOL, List.of())) {
                double share = n.b() > 0 ? Math.max(0, n.a()) / n.b() : Double.NaN;
                if (worst == null || share < least) {
                    least = share;
                    worst = n;
                }
                if (!open(n)) continue;
                listed++;
                bad |= red(n);
            }
            if (worst == null) return;
            String school = worst.school().getLabel();
            put(Kind.COLLEGES, listed > 0, bad, least, below(CityNeeds.servedLines(CityNeeds.Kind.HIGHER_SCHOOL, CareType.NONE)), false, Unit.SHARE,
                    listed > 1 ? listed + " higher schools are short of seats" : school + ": too few seats",
                    school + " · " + needLine(worst) + (listed > 1 ? " · Other warnings · " + (listed - 1) : ""), Math.max(1, listed), worst, List.of(),
                    Page.EDUCATION);
        }

        /* ----- the people ----- */

        private void people() {
            CityNeeds.Need homes = need(CityNeeds.Kind.HOMES);
            if (homes != null) row(Kind.HOMES, homes, finite(homes.value()), counts(homes.yellow(), homes.red()), true, Unit.COUNT, "People want a home", Page.HOMES);

            CityNeeds.Need food = need(CityNeeds.Kind.FOOD);
            if (food != null) {
                row(Kind.FOOD, food, finite(food.value()), joined(food.yellow(), joined(food.red(), SHARE_STEPS)), true, Unit.SHARE, "People go hungry",
                        food.go() == CityNeeds.Go.FOOD_PROMISE ? new Page[] {Page.FOOD_PROMISE, Page.SHOPS} : new Page[] {Page.SHOPS, Page.FOOD_PROMISE});
            }

            PopulationManager people = game.getPopulationManager();
            double idle = people.getUnemploymentRate();
            put(Kind.OUT_OF_WORK, idle > OUT_OF_WORK, CityNeeds.joblessLevel(idle) >= 2, finite(idle), new double[] {OUT_OF_WORK, Migration.ARRIVALS_STOP_OUT_OF_WORK, .20, .30, .50},
                    true, Unit.FINE_SHARE, "Many are out of work", words(Unit.FINE_SHARE, idle) + " of the workforce, "
                            + Formats.INSTANCE.count(people.getUnemployed()) + " people", 1, null, List.of(), Page.WORK);

            HistorySave h = game.getHistorySave();
            double grew = yearOf(h, "population");
            put(Kind.POPULATION, grew < -POPULATION_FALL, false, finite(grew), new double[] {-POPULATION_FALL, -.02, -.05, -.10, -.20}, false, Unit.FINE_SHARE,
                    "The city is shrinking", Double.isNaN(grew) ? "" : words(Unit.FINE_SHARE, -grew) + " fewer people than a year ago", 1, null, List.of(), Page.PEOPLE);

            double[] growth = YearBook.realGrowthTail(h, 1);
            double made = growth.length == 0 ? Double.NaN : finite(growth[0]);
            boolean lived = game.getEconomyManager().getNationalAccounts().getMonthsRecorded() >= YearBook.MONTHS_A_YEAR;
            put(Kind.OUTPUT, lived && made < -OUTPUT_FALL, false, made, new double[] {-OUTPUT_FALL, -.02, -.05, -.10, -.20}, false, Unit.FINE_SHARE,
                    "Output is falling", Double.isNaN(made) ? "" : words(Unit.FINE_SHARE, -made) + " less than a year earlier, adjusted for inflation", 1, null,
                    List.of(), Page.REPORTS);
        }

        /** A recorded stock against itself a year before, as a change; not a number in a city's first year. */
        private static double yearOf(HistorySave h, String series) {
            int last = h.months() - 1;
            int back = h.back(last, YearBook.MONTHS_A_YEAR);
            if (back < 0) return Double.NaN;
            double[] tail = h.alignedTail(series, last - back + 1);
            double then = tail[0], now = tail[tail.length - 1];
            return then > 0 ? now / then - 1 : Double.NaN;
        }

        /* ----- the ground and the builders ----- */

        private void ground() {
            CityNeeds.Need ground = need(CityNeeds.Kind.GROUND);
            if (ground != null) {
                boolean waits = stands("landlock");
                double line = CityNeeds.GROUND_YELLOW;
                put(Kind.LAND, open(ground) || waits, red(ground), finite(Math.max(0, ground.value())), new double[] {line, line / 2, line / 4, 0},
                        false, Unit.AREA,
                        ground.level() >= 2 ? "No ground to build on" : waits ? title("landlock", "Your businesses have nowhere to build") : "Little ground to build on",
                        ground.reading(), ground.level() > 0 && waits ? 2 : 1, ground, body("landlock"), Page.LAND);
            }

            List<String> islands = new ArrayList<>();
            List<String> said = new ArrayList<>();
            for (Notice n : inbox.all()) {
                if (n.isResolved() || LandmassView.noticeId(n.getKey()) < 0) continue;
                islands.add(n.getTitle());
                if (!said.isEmpty()) said.add("");
                said.addAll(n.getBody());
            }
            put(Kind.ISLANDS, !islands.isEmpty(), false, islands.size(), counts(1, 2), true, Unit.COUNT,
                    islands.size() == 1 ? islands.get(0) : "Ground no port links",
                    islands.size() == 1 ? "Most construction requires a port or bridge connection." : "Landmasses without a port or bridge connection · " + islands.size(),
                    Math.max(1, islands.size()), null, said, Page.LANDMASS);

            CityNeeds.Need builders = need(CityNeeds.Kind.BUILDERS);
            if (builders != null) {
                boolean laidOff = game.isConstructionShedding();
                put(Kind.BUILDERS, builders.level() > 0, builders.level() >= 2, builders.level(), new double[] {1, 2}, true, Unit.NONE,
                        laidOff && builders.level() < 2 ? "Your builders are being laid off" : "The builders are short", builders.reading(), 1, builders, body("shedding"),
                        Page.BUILDERS, Page.CONSTRUCTION);
            }

            put(Kind.OVERTIME, stands("overtime"), false, Double.NaN, new double[] {1}, true, Unit.NONE, title("overtime", "Overtime now costs more than it gains"),
                    "Further overtime costs more and completes less work.", 1, null, body("overtime"), Page.CONSTRUCTION);
            List<String> held = game.getAutoBuilder().held();
            boolean back = stands("autobuild");
            put(Kind.AUTO_BUILD, back, false, back ? held.size() : 0, counts(1, 2), true, Unit.COUNT, title("autobuild", "Automatic building is held back"),
                    held.size() == 1 ? deferral(held.get(0)) : "Automatic building deferrals · " + held.size(), Math.max(1, held.size()), null, body("autobuild"), Page.AUTO_BUILD);
        }

        /* ----- the money ----- */

        private void money() {
            CityNeeds.Need treasury = need(CityNeeds.Kind.TREASURY);
            if (treasury != null) {
                double month = Math.max(game.getDenomination().money(1), CityNeeds.taxRaised(game));
                row(Kind.TREASURY, treasury, finite(treasury.value()), new double[] {month, 0, -month, -3 * month, -6 * month, -12 * month}, false, Unit.MONEY,
                        treasury.level() >= 2 ? "The treasury is overdrawn" : "The treasury is low", Page.FINANCES, Page.TAXES);
            }

            Bank bank = game.getBank();
            CityNeeds.Need need = need(CityNeeds.Kind.BANK);
            if (need != null) {
                // There is none: the row's own condition, not its level, which a first bank on site eases to amber (it read "lent all it can" then).
                boolean failed = bank.isInsolvent(), noBank = !failed && need.level() > 0 && bank.getBranches() <= 0;
                double[] lent = {1, 1.10, 1.25, 1.50, 2};
                // No room at all has no share to say.
                boolean noRoom = bank.strain() >= NO_ROOM;
                double strain = noRoom ? Double.NaN : finite(bank.strain());
                // Failed, or not there at all, is past any figure, and no room is past every share: a dismissed "has lent all it can" comes back as either.
                int atLeast = failed || noBank ? lent.length + 1 : noRoom ? lent.length : 1;
                out.put(Kind.BANK, new Reading(Kind.BANK, open(need), red(need), strain, lent, true, atLeast, Unit.SHARE,
                        failed ? FAILED_BANK : noBank ? NO_BANK : LENDING_LIMIT,
                        failed || noBank ? need.reading() : noRoom ? "The bank has no lending capacity left." : words(Unit.SHARE, strain) + " of lending capacity used",
                        1, List.of(Page.BANK), need, body("bank")));
            }
            boolean under = bank.payoutStance() == Bank.Payout.UNDER_MINIMUM;
            double least = bank.bindingMinimum(), capital = bank.getBranches() > 0 ? finite(bank.bindingRatio()) : Double.NaN;
            // Held with its capital plan (BKH1): red only while it is under its minimum now.
            boolean now = bank.isUnderMinimum();
            put(Kind.BANK_MINIMUM, under, now, capital, new double[] {least, least * .75, least * .5, least * .25, 0}, false, Unit.FINE_SHARE,
                    now || !under ? "The bank is under the minimum" : "The bank is on its capital plan", !under ? "" : words(Unit.FINE_SHARE, capital) + " · Required minimum · " + words(Unit.FINE_SHARE, least)
                            + (bank.leverageBinds() ? " · Leverage ratio" : ""), 1, null,
                    !under ? List.of() : List.of(now ? Formats.INSTANCE.sum(bank.recapitalisationNeeded()) + " would take it back to its own target of "
                            + words(Unit.FINE_SHARE, bank.bindingTarget()) + "." : "It has closed " + bank.adequateCapitalMonths() + " of "
                            + Bank.RESTORATION_MONTHS + " months in a row back over it, and pays nothing out until it has."), Page.BANK_CAPITAL);

            CityNeeds.Need borrowing = need(CityNeeds.Kind.BORROWING);
            if (borrowing != null) row(Kind.BORROWING, borrowing, borrowing.level(), new double[] {1, 2}, true, Unit.NONE, "The city is priced out of the market", Page.RATE);
            CityNeeds.Need due = need(CityNeeds.Kind.FALLS_DUE);
            // Back once, the month before it falls due: a step a month would bring a dismissed one back every month.
            if (due != null) row(Kind.FALLS_DUE, due, finite(due.value()), new double[] {CityNeeds.FALLS_DUE_MONTHS, 1}, false, Unit.MONTHS, "City paper falls due", Page.LADDER);

            CityNeeds.Need pensions = need(CityNeeds.Kind.PENSIONS);
            if (pensions != null) {
                row(Kind.PENSIONS, pensions, finite(pensions.value()), joined(pensions.yellow(), joined(pensions.red(), SHARE_STEPS)), true, Unit.SHARE,
                        "The pensions are short", Page.PENSIONS);
                // Its line is what is short a month, in money, not the share of spending its steps are in (CHECK 4).
                if (pensions.a() > 0) headed(Kind.PENSIONS, words(Unit.MONEY, pensions.a()));
            }
            CityNeeds.Need wages = need(CityNeeds.Kind.WAGES);
            if (wages != null) row(Kind.WAGES, wages, finite(wages.value()), new double[] {wages.yellow(), 3, wages.red()}, true, Unit.COUNT, "Wages sit on the minimum", Page.WAGES);
            CityNeeds.Need budget = need(CityNeeds.Kind.BUDGET);
            if (budget != null) {
                row(Kind.BUDGET, budget, finite(budget.value()), joined(budget.yellow(), joined(budget.red(), new double[] {.50, 1, 2})), true, Unit.SHARE,
                        "The budget is short", Page.TAXES, Page.FINANCES);
                // The same: what the gap is a month in money, which is what its line says (CHECK 4).
                if (budget.a() < 0) headed(Kind.BUDGET, words(Unit.MONEY, -budget.a()));
            }
            CityNeeds.Need prices = need(CityNeeds.Kind.PRICES);
            if (prices != null) {
                row(Kind.PRICES, prices, finite(prices.value()), new double[] {1, CityNeeds.TRUST_RED, .25, .10}, false, Unit.SHARE, "Trust in the central bank is falling",
                        Page.MONEY);
                // The strip's trust and this figure are one string (CHECK 5): trust is floored everywhere it is written (trustWords), where words() rounded it.
                if (Double.isFinite(prices.value())) headed(Kind.PRICES, trustWords(prices.value()));
            }
            PriceIndex index = game.getPriceIndex();
            double rate = index.hasRate() ? finite(index.inflation()) : Double.NaN;
            put(Kind.DEFLATION, rate < -DEFLATION, false, rate, new double[] {-DEFLATION, -.15, -.20, -.30}, false, Unit.FINE_SHARE, "Prices are falling fast",
                    Double.isNaN(rate) ? "" : words(Unit.FINE_SHARE, rate) + " a year", 1, null, List.of(), Page.MONEY);

            BusinessDebtManager credit = game.getEconomyManager().getBusinessDebtManager();
            int bust = 0;
            String first = "";
            for (String s : credit.sectors()) {
                if (!credit.defaultsAreNews(s)) continue;
                if (bust++ == 0) first = s;
            }
            put(Kind.BUSTS, bust > 0, true, bust, counts(1, 2), true, Unit.COUNT, "Businesses are going bust",
                    bust == 1 ? "Sector affected this month · " + first : "Sectors affected this month · " + bust, Math.max(1, bust), null,
                    body("defaults"), Page.LENDING);

            GovernmentView.Band band = null;
            Notice wealth = null;
            for (Notice n : inbox.all()) {
                GovernmentView.Band b = n.isResolved() ? null : wealthBand(n.getKey());
                if (b == null) continue;
                band = b;
                wealth = n;
            }
            boolean hoards = band == GovernmentView.Band.HOARDING;
            double years = finite(GovernmentView.of(game).wealthYears());
            put(Kind.WEALTH, band != null && isWarned(band), false, years, hoards
                            ? counts(GovernmentView.HOARDING_MIN, 10) : new double[] {GovernmentView.SOUND_MIN, GovernmentView.THIN_MIN, 0, -.5, -1, -2},
                    hoards, Unit.YEARS, wealth == null ? "Government wealth" : wealth.getTitle(), Double.isNaN(years) ? "Annual revenue comparison unavailable" : capitalised(GovernmentView.yearsWords(years)),
                    1, null, wealth == null ? List.of() : List.copyOf(wealth.getBody()), Page.GOVERNMENT);
        }

        /* ----- abroad: the four Trade's cards told ----- */

        private void abroad() {
            ForeignAccounts fx = game.getForeignAccounts();
            CapitalFlows hot = game.getCapitalFlows();
            Formats f = Formats.INSTANCE;

            boolean buys = fx.monthlyImports() > 0;
            double cover = buys ? finite(fx.importCover()) : Double.NaN;
            put(Kind.IMPORT_COVER, buys && cover < ForeignAccounts.THIN_COVER, true, cover, new double[] {ForeignAccounts.THIN_COVER, 2, 1, .5, .25}, false, Unit.MONTHS,
                    String.format("Under %.0f months of import cover", ForeignAccounts.THIN_COVER),
                    f.sum(fx.getReserves()) + " in reserves · Monthly imports · " + f.sum(fx.monthlyImports()), 1, null, List.of(), Page.RESERVES, Page.LEAVING);

            boolean stopped = hot.isStopped();
            double backing = hot.getStock() > 0 ? finite(fx.getReserves() / hot.getStock()) : Double.NaN;
            boolean thin = backing < CapitalFlows.PANIC_BACKING;
            int left = stopped ? hot.stopMonthsLeft() : 0;
            String backingAmounts = "Short-term capital · " + f.sum(hot.getStock()) + " · Reserves · " + f.sum(fx.getReserves());
            String gone = !stopped ? "" : hot.getStopReason() + " · Months remaining in current stop · " + left;
            put(Kind.MONEY_LEAVING, stopped || thin, true, backing, new double[] {CapitalFlows.PANIC_BACKING, .15, .10, .05}, false, Unit.SHARE,
                    stopped ? CAPITAL_STOP : "The hot money is barely backed", stopped ? gone : backingAmounts, stopped && thin ? 2 : 1, null,
                    stopped && thin ? List.of(backingAmounts + ".") : List.of(), Page.LEAVING, Page.RESERVES);
            // Stopped by the currency's fall, its line is that fall, not the share the reserves back (CHECK 4): the fall the reason itself names.
            double fell = stopped ? hot.stopFall() : Double.NaN;
            if (!Double.isNaN(fell)) headed(Kind.MONEY_LEAVING, words(Unit.SHARE, fell));

            boolean owes = fx.netForeignPosition() < 0 && fx.getForeignDebt() > 0;
            double holds = fx.getForeignDebt() > 0 ? finite(fx.getReserves() / fx.getForeignDebt()) : Double.NaN;
            put(Kind.DOLLAR_DEBT, owes, false, holds, new double[] {1, .75, .50, .25, .10}, false, Unit.SHARE, "The city owes the world more than it holds",
                    f.sum(fx.getForeignDebt()) + " in US dollar debt · Reserves · " + f.sum(fx.getReserves()), 1, null, List.of(), Page.DOLLAR_DEBT);
            // Its line leads with what is owed; the share the reserves hold of it is what its steps are in (CHECK 4).
            if (owes) headed(Kind.DOLLAR_DEBT, f.sum(fx.getForeignDebt()));
        }

        /* ----- the files ----- */

        private void files() {
            boolean failed = stands("autosave"), refused = stands("autosave-attempt"), paused = stands("autosave-paused");
            boolean history = stands("saved-history");
            String key = failed ? "autosave" : history ? "saved-history" : refused ? "autosave-attempt" : "autosave-paused";
            List<String> detail = new ArrayList<>();
            for (String condition : List.of("autosave", "saved-history", "autosave-attempt", "autosave-paused")) if (stands(condition)) {
                if (!detail.isEmpty()) detail.add("");
                detail.addAll(body(condition));
            }
            int count = (failed ? 1 : 0) + (refused ? 1 : 0) + (paused ? 1 : 0) + (history ? 1 : 0);
            put(Kind.AUTOSAVE, failed || refused || paused || history, true, Double.NaN, new double[] {1}, true, Unit.NONE, title(key, "Autosaves are off"),
                    failed ? "The game could not write the complete autosave and history." : history ? "The loaded city has mismatched or unavailable history"
                            : refused ? "The last autosave attempt changed no files" : "The game has stopped autosaving",
                    Math.max(1, count), null, detail, Page.SAVES);
        }

        /* ----- the steps ----- */

        private static double finite(double v) {
            return Double.isFinite(v) ? v : Double.NaN;
        }

        /** A served row's two lines, then the shares under its second. The whole of it is crossed only under it, where the verdict turns red (CityNeeds.served(): never from 100%). */
        private static double[] below(double[] lines) {
            List<Double> s = new ArrayList<>();
            for (double l : lines) s.add(l);
            for (double l : SERVED_STEPS) if (l < lines[lines.length - 1]) s.add(l);
            s.replaceAll(l -> l == 1 ? (Double) Math.nextDown(1d) : l);
            return array(s);
        }

        /** Two lines that are worse as they rise, then 1-2-5 of each size past the second, to five thousand. */
        private static double[] above(double yellow, double red) {
            return rising(yellow, red, 1e3);
        }

        /** The same for a headcount, to fifty million. */
        private static double[] counts(double yellow, double red) {
            return rising(yellow, red, 1e7);
        }

        private static double[] rising(double yellow, double red, double most) {
            List<Double> s = new ArrayList<>(List.of(yellow, red));
            for (double ten = 1; ten <= most; ten *= 10) for (double of : new double[] {1, 2, 5}) if (of * ten > red) s.add(of * ten);
            return array(s);
        }

        private static double[] joined(double first, double[] rest) {
            double[] all = new double[rest.length + 1];
            all[0] = first;
            System.arraycopy(rest, 0, all, 1, rest.length);
            return all;
        }

        private static double[] array(List<Double> s) {
            return s.stream().mapToDouble(Double::doubleValue).toArray();
        }
    }

    /* =====================================================================
       THE STANDINGS: what is kept of each kind, and saved
       ===================================================================== */

    /** One kind's standing: when it opened, what the player did with it, and its figure's months. Saved with the city. */
    public static final class Standing implements Cloneable {

        private String kind;
        /** The month it opened, 0 for never; the month it cleared, 0 while it holds. */
        private int opened, cleared;
        /** The month the row last took it: its opening, or its return. */
        private int shown;
        /** The month the player put it away, 0 while it is on the row; and the step it stood at, and whether it was red. */
        private int dismissed, dismissedStep;
        private boolean dismissedBad;
        /** Its step at the last reading. */
        private int step;
        /** Its figure, a month each, the newest last; null for a month with none. */
        private List<Double> values = new ArrayList<>();

        /** Gson needs it. */
        Standing() { }

        Standing(Kind kind) { this.kind = kind.name(); }

        /** A copy that shares nothing with this one: the autosave is written on another thread (SaveCopy). */
        Standing copy() {
            try {
                Standing c = (Standing) super.clone();
                c.values = values == null ? new ArrayList<>() : new ArrayList<>(values);
                return c;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }

        public Kind kind() { return Kind.named(kind); }
        public int opened() { return opened; }
        public int shown() { return shown; }
        public int cleared() { return cleared; }
        public int step() { return step; }

        /** Whether its condition held when it was last read. */
        public boolean isOpen() { return opened > 0 && cleared <= 0; }

        /** Whether the player has put it away and it has not come back. */
        public boolean isDismissed() { return dismissed > 0; }

        public int dismissedMonth() { return dismissed; }
        public int dismissedStep() { return dismissedStep; }
        public boolean dismissedBad() { return dismissedBad; }

        /** Put away at what a reading reads. */
        private void putAway(Reading r, int month) {
            dismissed = Math.max(1, month);
            dismissedStep = r.step();
            dismissedBad = r.bad();
        }

        /** Back on the row, or never off it. */
        private void putBack() {
            dismissed = dismissedStep = 0;
            dismissedBad = false;
        }

        /** The month it is back by, if it still holds. */
        public int returnMonth() { return dismissed + RETURN_MONTHS; }

        /** Its figure's months, the newest last; not a number for a month with none. */
        public double[] trend() {
            double[] t = new double[values == null ? 0 : values.size()];
            for (int i = 0; i < t.length; i++) t[i] = values.get(i) == null ? Double.NaN : values.get(i);
            return t;
        }
    }

    /** What a reading did to a standing. */
    private enum Move { NONE, OPENED, SAME, BACK_WORSE, BACK_YEAR, CLEARED }

    private final EnumMap<Kind, Standing> standings = new EnumMap<>(Kind.class);

    /** The month the figures were last taken. */
    private int taken;

    /** A standing moved on by a reading, and what moved it: the one place the rules are. */
    private static Move move(Standing s, Reading r, int month) {
        boolean held = s.isOpen();
        if (!r.holds()) {
            if (!held) return Move.NONE;
            s.cleared = Math.max(1, month);
            s.step = 0;
            return Move.CLEARED;
        }
        s.step = r.step();
        Move moved = Move.NONE;
        if (!held) {
            boolean same = s.opened > 0 && month - s.cleared <= SAME_MONTHS;
            s.cleared = 0;
            moved = Move.SAME;
            if (!same) {
                s.opened = s.shown = Math.max(1, month);
                s.putBack();
                return Move.OPENED;
            }
        }
        if (s.dismissed <= 0) return moved;
        boolean worse = s.step > s.dismissedStep || r.bad() && !s.dismissedBad;
        if (!worse && month - s.dismissed < RETURN_MONTHS) return moved;
        s.putBack();
        s.shown = Math.max(1, month);
        return worse ? Move.BACK_WORSE : Move.BACK_YEAR;
    }

    /**
     * The month: every kind read, its standing moved on, its figure's month taken and its story told to the inbox. Called
     * from Game.recordMonth(), after the inbox's own month, whether anybody is looking or not.
     */
    public void takeMonth(Game game) {
        take(measure(game), game.getMonth(), game.getInbox());
    }

    /**
     * One kind read again on the month already taken (REV-FWR1 9): a load that cancelled the city's warrants mends the wealth the
     * WEALTH card reads, and its month's figure is replaced with the mended one. Only on the month the row last took; a save from
     * before the row, or of another month, waits for the next month's take.
     */
    void retake(Game game, Kind kind) {
        if (taken != game.getMonth()) return;
        List<Reading> one = new ArrayList<>();
        for (Reading r : measure(game)) if (r.kind() == kind) one.add(r);
        take(one, game.getMonth(), game.getInbox());
    }

    /** "Owes 7.6 years of its revenue": GovernmentView.yearsWords() at the head of a line. */
    private static String capitalised(String words) {
        return words.isEmpty() ? words : Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    /** The same on readings already taken: what a harness gives it. */
    void take(List<Reading> readings, int month, Inbox inbox) {
        boolean again = taken == month;
        for (Reading r : readings) {
            Standing s = standings.get(r.kind());
            if (s == null) {
                // A kind that has never held, and has no figure, has nothing to keep.
                if (!r.holds() && (!r.hasFigure() || Double.isNaN(r.value()))) continue;
                s = new Standing(r.kind());
                standings.put(r.kind(), s);
            }
            tell(inbox, r, s, move(s, r, month), month);
            // A month its figure is not read is a gap in its line, or every month after it would stand one to the left; so is one the game has not told it of.
            if (r.hasFigure() || !s.values.isEmpty()) {
                for (int i = taken + 1; taken > 0 && i < month && !s.values.isEmpty() && i <= taken + TREND_MONTHS; i++) note(s, Double.NaN, false);
                note(s, r.hasFigure() ? r.value() : Double.NaN, again);
            }
        }
        taken = month;
        inbox.cullStories(month);
    }

    private static void tell(Inbox inbox, Reading r, Standing s, Move m, int month) {
        String kind = r.kind().name();
        switch (m) {
            case OPENED -> inbox.tellAlert(kind, r.title(), month, Inbox.AlertStory.OPENED);
            case SAME -> inbox.reopenAlert(kind, r.title(), month);
            case CLEARED -> inbox.tellAlert(kind, null, month, Inbox.AlertStory.SETTLED);
            case BACK_WORSE, BACK_YEAR -> {
                inbox.reopenAlert(kind, r.title(), s.opened());
                inbox.tellAlert(kind, r.title(), month, m == Move.BACK_WORSE ? Inbox.AlertStory.BACK_WORSE : Inbox.AlertStory.BACK_YEAR);
            }
            case NONE -> inbox.titleAlert(kind, r.holds() ? r.title() : null);
        }
    }

    private static void note(Standing s, double value, boolean again) {
        Double kept = Double.isFinite(value) ? (Double) value : null;
        if (again && !s.values.isEmpty()) {
            s.values.set(s.values.size() - 1, kept);
            return;
        }
        s.values.add(kept);
        while (s.values.size() > TREND_MONTHS) s.values.remove(0);
    }

    /* =====================================================================
       THE VIEW: the row as it reads now
       ===================================================================== */

    /** A deferral may come from a saved decision. Keep all the recorded figures and specific blockers.
     * Only translate fixed parts of AutoBuilder's reasons here, never rewrite the decision or its inbox entry. */
    public static String deferral(String reason) {
        String grid = "the plants standing and on site already serve all the load the wires"
                + " will carry by its opening, and the wires to carry more could not be ordered with it.";
        String gridLimit = "Existing and planned generation would use all grid capacity at opening."
                + " The city could not order a grid expansion with this project.";
        return reason.replace("The order waits for the money and the ask is offered again every month.",
                        "The order needs more funding. The city reviews it each month and may offer more bonds.")
                .replace(" sold short at its cap", " raised less than required at the yield limit")
                .replace("); ", ") · ")
                .replace(" the month's bills have drawn the rest, and the central bank advances no more:"
                                + " nothing more is borrowed for it, and the order waits for the treasury to pay it, and the ask is"
                                + " withdrawn once it has been open ",
                        " bills used the balance. The central bank will make no more advances. The city must pay without further borrowing."
                                + " The funding request expires after ")
                .replace("Build from cash anyway", "Use available cash")
                .replace("the builders have no site output", "no construction capacity is available")
                .replace("no bond can be had", "no bond is available")
                .replace("the highest yield the builder takes", "the yield limit")
                .replace("a first one where there is none is built from the cash, never on a bond, and the cash over a month's tax is ",
                        "the first unit requires cash. Cash above one month of tax revenue is ")
                .replace("the cash over a month's tax", "cash above one month of tax revenue")
                .replace("the ground for ", "the land for ")
                .replace("the wires can carry", "the grid can carry")
                .replace("the ask for ", "the funding request for ")
                .replace(" wanted; ", " requested. ")
                .replace(" raised; " + grid, " in proceeds. " + gridLimit)
                .replace(grid, gridLimit)
                .replace(" raised, and no ground can be had for it today.", " in proceeds. No suitable land is available today.")
                .replace("it would not pay back: the ", "For one building, estimated benefits fall short of operating costs. "
                        + "Residents served per month · ")
                .replace(" residents it would cover over its ", " (weighted average over ")
                .replace(" years pay the city ", " years). Monthly revenue per resident · ")
                .replace(" a month each and cost it ", ". Monthly cost per resident · ")
                .replace(" each, which leaves nothing for the ", ". There is no net benefit to cover the ")
                .replace(" each, which leaves including ", ". Avoided output losses per month · ")
                .replace(" of prevented output loss, ", ". Net monthly benefit · ")
                .replace(" a month it runs at.", " in monthly operating costs.")
                .replace(" it runs at.", " in monthly operating costs.")
                .replace(" cannot be linked; ", " cannot be connected · ");
    }

    /** Preserve the amounts and qualifications from the need when it appears on Build or the map. */
    public static String needLine(CityNeeds.Need need) {
        String line = siteTime(need.reading());
        return switch (need.kind()) {
            case CELLS -> line.replace(" caught, not held", " arrested but not held").replace("enough for the caught", "Sufficient cells");
            case GROUND -> line.replace("none - nobody can break ground", "No land available for construction");
            case POWER -> capacityLine(line).replace("nothing supplying it", "No electricity supply").replace(" by the wires", " · Grid constraint");
            case ROADS, BASIC_SCHOOLS -> capacityLine(line);
            case CARE -> capacityLine(line).replace(" priced out", " unable to afford care");
            case HIGHER_SCHOOL -> line.replace("would come and be hired", "expected enrolments (limited by graduate jobs)");
            case CRIME -> line.replace("x Canada's", "× Canada’s crime rate");
            case FOOD -> line.replace("go hungry, the shops cannot serve them", "hungry · Main constraint · Food supply")
                    .replace("go hungry, they cannot pay for a basket", "hungry · Main constraint · Affordability");
            case WATER -> capacityLine(line).replace("nothing supplying it", "No water supply")
                    .replace("fresh water limit:", "Fresh water limit ·").replace("of the plants' nameplate idle · buy lake or river, or desalinate",
                            "of capacity unused. Buy lake or river land or build a desalination plant.");
            default -> line;
        };
    }

    private static String siteTime(String line) {
        return line.replace(" on the way, ", " under construction · Earliest estimate · ");
    }

    private static String capacityLine(String line) {
        return line.replace("× " + CityNeeds.SERVED, "× demand").replace(" " + CityNeeds.SERVED, " of demand");
    }

    /** The band names in the inbox refer to net wealth, including investments and debt. */
    public static String wealthWords(String title) {
        if (title.endsWith(": " + GovernmentView.Band.BROKE.label())) return "low net wealth";
        if (title.endsWith(": " + GovernmentView.Band.THIN.label())) return "limited net wealth";
        if (title.endsWith(": " + GovernmentView.Band.HOARDING.label())) return "high net wealth";
        return "net wealth";
    }

    /** One alert as the row shows it: the reading and its standing. */
    public record Alert(Reading reading, Standing standing) {

        public Kind kind() { return reading.kind(); }
        public boolean isBad() { return reading.bad(); }
        /** Titles used by the map, advice and tutorial. The inbox keeps the original Reading title. */
        public String title() {
            return switch (kind()) {
                case POWER -> capacity("Power");
                case WATER -> capacity("Water");
                case STREETS -> capacity("Street");
                case HIGHWAYS -> "Highway capacity warning";
                case CHILDCARE -> capacity("Childcare");
                case SENIOR_CARE -> capacity("Senior care");
                case GENERAL_CARE -> "General care shortage";
                case DEAD -> "Burial backlog";
                case PLOTS -> "Burial plots are running low.";
                case SCHOOLS -> capacity(reading.need() == null ? "School" : reading.need().school().getLabel());
                case COLLEGES -> "Limited capacity in higher education";
                case CRIME -> "Crime exceeds Canada’s rate.";
                case CELLS -> "Insufficient prison capacity";
                case HOMES -> "Housing shortage";
                case FOOD -> "Hunger";
                case OUT_OF_WORK -> "Unemployment";
                case POPULATION -> "Population decline";
                case OUTPUT -> "Real output decline";
                case LAND -> reading.need() == null ? reading.title() : reading.need().level() >= 2 ? "No land available for construction"
                        : reading.need().level() == 0 ? "Businesses lack suitable land" : "Limited land for construction";
                case ISLANDS -> count() == 1 ? reading.title().replace(": owned, but no port links it", " · No port connection") : "Unconnected landmasses";
                case OVERTIME -> "Excessive overtime";
                case AUTO_BUILD -> "Automatic building deferrals";
                case BUILDERS -> reading.line().equals("Being laid off") ? "Construction layoffs" : "Construction capacity warning";
                case BANK -> reading.title().equals(LENDING_LIMIT) ? "No remaining lending capacity" : reading.title();
                case BANK_MINIMUM -> isBad() ? "Bank capital below minimum" : "Bank capital recovery plan";
                case BORROWING -> "The borrowing rate is at its maximum.";
                case FALLS_DUE -> "City debt due soon";
                case PENSIONS -> "Pension shortfall";
                case WAGES -> "Wage bands at the minimum wage";
                case BUDGET -> "Budget deficit";
                case PRICES -> "Central bank credibility is falling.";
                case BUSTS -> "Business defaults or restructuring";
                case WEALTH -> "Government · " + wealthWords(reading.title());
                case MONEY_LEAVING -> reading.title().equals(CAPITAL_STOP)
                        ? "Sudden stop in capital inflows" : "Low reserve coverage of short-term capital";
                case DOLLAR_DEBT -> "US dollar debt exceeds reserves.";
                default -> reading.title();
            };
        }

        private String capacity(String service) {
            return service + (reading.value() < 1 ? " shortage" : " capacity warning");
        }
        public String line() {
            String line = siteTime(reading.line());
            return switch (kind()) {
                case WAGES -> "Wage bands at minimum wage with surplus workers · " + reading.figure();
                case BORROWING -> "The quoted interest rate has reached its upper limit.";
                case FALLS_DUE -> reading.need() == null ? line
                        : "Principal due within " + CityNeeds.FALLS_DUE_MONTHS + " months · " + words(Unit.MONEY, reading.need().a())
                        + " · Next maturity · " + reading.figure()
                        + (line.endsWith("by hand") ? " · Manual rollover" : " · Automatic rollover");
                case PRICES -> line.replace("Trust falling:", "Smoothed inflation ·").replace("the dial", "policy rate")
                        .replace("under half, what people expect follows prices more than the bank",
                                "Credibility is below 50%. Prices influence expectations more than the central bank does.");
                case BUILDERS -> line.replace("All on repairs: foreign crews at", "All local crews are on repairs. Foreign crews ·")
                        .replace("Overflow abroad:", "Foreign crews ·").replace(" a point", " per construction point").replace("Short:", "Local construction surcharge ·")
                        .replace("Being laid off", "Construction workers are losing jobs.");
                case TREASURY -> line.replace("under a month's tax", "below the monthly revenue threshold");
                case HOMES -> line.replace(" with nowhere to live", " households without housing")
                        .replace(" overcrowded", " households needing housing");
                case BANK -> line.replace("There is none", "The city has no operating bank.");
                case PENSIONS, BUDGET -> line.replace(" short a month", " monthly shortfall");
                case LAND, CELLS, POWER, WATER, STREETS, FOOD, CRIME, SCHOOLS, GENERAL_CARE, CHILDCARE, SENIOR_CARE ->
                        reading.need() == null ? line : needLine(reading.need());
                default -> line;
            };
        }
        public int count() { return reading.count(); }
        public int opened() { return standing.opened(); }
    }

    /** The alerts of one group, in the row's order. */
    public record Cluster(Group group, List<Alert> alerts) {

        /** How many are red. */
        public int reds() { return (int) alerts.stream().filter(Alert::isBad).count(); }

        /** How many are amber. */
        public int ambers() { return alerts.size() - reds(); }
    }

    /** The row: what is on it, and what the player has put away, each bad first, then the newest. */
    public record View(List<Alert> row, List<Alert> dismissed) {

        /** The marks shown: the first eight. */
        public List<Alert> marks() { return row.subList(0, Math.min(SHOWN, row.size())); }

        /** How many the "+N" mark stands for. */
        public int folded() { return Math.max(0, row.size() - SHOWN); }

        /** How many on the row are red: the city fails someone (the Alerts page's TO ACT ON). */
        public int reds() { return (int) row.stream().filter(Alert::isBad).count(); }

        /** How many on the row are amber: a line is near (TO WATCH). */
        public int ambers() { return row.size() - reds(); }

        /** How many open conditions are red, on the row or put away: the history's STILL OPEN. */
        public int openReds() { return reds() + (int) dismissed.stream().filter(Alert::isBad).count(); }

        /** How many conditions are open, on the row or put away. */
        public int open() { return row.size() + dismissed.size(); }

        /** How many open conditions are amber, on the row or put away. */
        public int openAmbers() { return open() - openReds(); }

        /** The alert on the row that opened longest ago, the first of them where two opened together; null for an empty row. */
        public Alert oldest() {
            Alert best = null;
            for (Alert a : row) if (best == null || a.opened() < best.opened()) best = a;
            return best;
        }

        /** The row by the page that answers it: the groups in the needs' order, those with an alert only, each alert in the row's order (red before amber, the newest first). */
        public List<Cluster> groups() {
            List<Cluster> out = new ArrayList<>();
            for (Group g : Group.values()) {
                List<Alert> in = new ArrayList<>();
                for (Alert a : row) if (groupOf(a.kind()) == g) in.add(a);
                if (!in.isEmpty()) out.add(new Cluster(g, Collections.unmodifiableList(in)));
            }
            return out;
        }

        /** The row by age: the oldest first, and of those that opened together the row's own order. */
        public List<Alert> byAge() {
            List<Alert> out = new ArrayList<>(row);
            out.sort(Comparator.comparingInt(Alert::opened));
            return out;
        }

        /** The row worst first: red before amber, then by how many of its steps the figure has crossed, and of the same the row's own order. */
        public List<Alert> worstFirst() {
            List<Alert> out = new ArrayList<>(row);
            out.sort((a, b) -> a.isBad() != b.isBad() ? (a.isBad() ? -1 : 1) : Integer.compare(b.reading().step(), a.reading().step()));
            return out;
        }

        /** The alert of a kind, on the row or put away, or null when its condition does not hold. */
        public Alert of(Kind kind) {
            for (Alert a : row) if (a.kind() == kind) return a;
            for (Alert a : dismissed) if (a.kind() == kind) return a;
            return null;
        }
    }

    /** The row as it reads now: the standings against a fresh reading, neither changed. */
    public View view(Game game) {
        return view(measure(game), game.getMonth());
    }

    View view(List<Reading> readings, int month) {
        List<Alert> row = new ArrayList<>(), away = new ArrayList<>();
        for (Reading r : readings) {
            if (!r.holds()) continue;
            Standing s = standings.containsKey(r.kind()) ? standings.get(r.kind()).copy() : new Standing(r.kind());
            move(s, r, month);
            (s.isDismissed() ? away : row).add(new Alert(r, s));
        }
        row.sort(Alerts::order);
        away.sort(Alerts::order);
        return new View(Collections.unmodifiableList(row), Collections.unmodifiableList(away));
    }

    /** Bad before a warning; of the same, the one the row took last; of the same month, the order the kinds are in. */
    private static int order(Alert a, Alert b) {
        if (a.isBad() != b.isBad()) return a.isBad() ? -1 : 1;
        int newer = Integer.compare(b.standing().shown(), a.standing().shown());
        return newer != 0 ? newer : a.kind().compareTo(b.kind());
    }

    /* =====================================================================
       WHAT THE PLAYER DOES
       ===================================================================== */

    /** Put away until it worsens a step, or for a year: the standing notices it is told by count as read, and its story says so. */
    public void dismiss(Game game, Kind kind) {
        for (Reading r : measure(game)) if (r.kind() == kind) dismiss(r, game.getMonth(), game.getInbox());
    }

    void dismiss(Reading r, int month, Inbox inbox) {
        if (!r.holds()) return;
        Standing s = standings.computeIfAbsent(r.kind(), Standing::new);
        tell(inbox, r, s, move(s, r, month), month);
        if (s.isDismissed()) return;
        s.putAway(r, month);
        inbox.tellAlert(r.kind().name(), r.title(), month, Inbox.AlertStory.DISMISSED);
        seen(inbox, r.kind(), month);
    }

    /** The dismissal taken back: the alert is on the row where it was. */
    public void undo(Game game, Kind kind) {
        Standing s = standings.get(kind);
        if (s == null || !s.isDismissed()) return;
        s.putBack();
        game.getInbox().untellAlert(kind.name(), Inbox.AlertStory.DISMISSED);
    }

    /** The player has opened the alert: the standing notices it is told by are read, so the clock does not stop for them again. */
    public void seen(Game game, Kind kind) {
        seen(game.getInbox(), kind, game.getMonth());
    }

    private static void seen(Inbox inbox, Kind kind, int month) {
        for (Notice n : inbox.all()) if (kindsOf(n.getKey()).contains(kind)) inbox.markRead(n, month);
    }

    /* =====================================================================
       SAVE AND LOAD
       ===================================================================== */

    /** The standings, in the kinds' order: what a save keeps (DataSave.setAlerts copies them). */
    public List<Standing> all() {
        return new ArrayList<>(standings.values());
    }

    /** The month the figures were last taken: 0 before the first. */
    public int takenMonth() { return taken; }

    /** The kinds whose figure is the city's money, not a share, a count or months: what a currency reform divides. */
    private static final Set<Kind> IN_MONEY = EnumSet.of(Kind.TREASURY);

    /** Whether the kind's figure is money: its readings are in Unit.MONEY, and only theirs (AlertsCheck). */
    static boolean inMoney(Kind kind) { return IN_MONEY.contains(kind); }

    /** A currency reform: the months kept of a figure in money, in the new money (Game.reformCurrency()); a step counts thresholds and a dismissal is none, so neither moves. */
    public void redenominate(double scale) {
        for (Standing s : standings.values()) if (inMoney(s.kind())) s.values.replaceAll(v -> v == null ? null : v * scale);
    }

    /** Takes over a loaded city's standings: none in a save from before the alert row (UX3), which is nothing dismissed and no month of any figure. */
    public void restoreFrom(List<Standing> loaded, int takenMonth) {
        standings.clear();
        taken = loaded == null ? 0 : takenMonth;
        if (loaded == null) return;
        for (Standing s : loaded) {
            if (s == null || s.kind() == null) continue;
            if (s.values == null) s.values = new ArrayList<>();
            standings.put(s.kind(), s);
        }
    }
}
