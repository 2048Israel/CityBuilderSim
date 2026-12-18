package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Automatic building (0.7.73): the city's own works ordered for the player
 * once a month - power, water, the roads and their lines, care, schools and
 * safety - each kept ahead of its demand with the player's spare margin past
 * it, by the build advice's own ranking and count, paid out of the cash and,
 * when the cash runs out, on the funding page's bond no further than the
 * player's debt limit - since 0.7.81 the city's debt over a year of its GDP,
 * since 0.7.101 all it owes over the output it has recorded - over which it
 * builds nothing, or with "Build from cash anyway" on, only
 * what the cash pays for.
 *
 * WHY. Jerus: "an automatic build and acquire debt button for basically
 * automatic building, with a required slack button that you add, aka
 * maintain say 15% surplus service of everything ... right in the build
 * menu, and on/off, so that one can focus on other things." His decisions
 * (2026-10-08): it builds services and infrastructure only - power, water,
 * roads, transit, schools, health, childcare and safety; not land, not
 * mines, wells or industry - and since 0.7.77 it buys the ground its own
 * orders need (THE GROUND ITS ORDERS NEED, below). A slider for the debt
 * limit - until 0.7.81 debt payments at most 15% of the city's revenue, and
 * since then the city's debt over a year of GDP (THE DEBT LIMIT, A SHARE OF
 * GDP, below) - and it borrows on the funding page's bonds only when the
 * cash runs out. A slider for the spare
 * margin, 15% by default, held for every service. On and off in the Build
 * menu, off by default. Until now only the test player (LongPlaytest) built
 * a city by itself, by rules of its own; this is the player's, in the game,
 * and it builds what the Build overview advises.
 *
 * FIXED, 0.7.101 (batch P2; Jerus's decisions A4 to A6 of 2026-10-10, "Fix
 * it"): the auto-built playtest's seeds 0 to 7 stalled or collapsed in five
 * cities of eight (runs/fixP2-notes.md). It now chooses by the long run - the
 * advice's figure is each building's order over its life for what it will
 * serve (BuildAdvice, A BUILDING OVER ITS LIFE); builds the first of a kind
 * where there is none, from the cash alone (kept(), pays()); walks down the
 * advice's ranking past a building the money, the ground or the budget
 * cannot pay for or run one of (step()); buys only an order's own ground
 * (lacks()); and its debt limit counts everything the city owes over the
 * output it has recorded (THE DEBT LIMIT), 240% of it by default, the dial
 * to 600%. THE BUDGET STAYED (star P2-3): Jerus asked for the debt limit
 * alone, and without the budget a village's first school, paid from its
 * founding cash, ran it into a deficit no debt limit sees before the order
 * - the limit binds once the debt is there and the deficit goes on - so
 * three of the eight auto-built seeds stalled for a thousand months or more
 * even with the limit counting everything; with it all eight passed 1.7M
 * people (runs/fixP2-notes.md).
 *
 * SMARTER, 0.7.104 (batch P2b; Jerus's decision of 2026-10-10 on the budget
 * P2 kept: "don't keep it as is, and don't remove it. Make it smarter"): an
 * ESSENTIAL SERVICE - power, water, care of every kind, death care - is
 * held by the debt limit, the money and the ground alone, and a deficit to
 * run it is the city's to carry (essential()); every other building the
 * treasury runs - a school, a police station, a prison, a transit line - is
 * ordered only as far as it PAYS BACK over its life: its running against
 * what the residents it covers pay, past what each already costs the city
 * (THE PAYBACK, payback()). The budget is gone (runs/fixP2b-notes.md).
 *
 * THE MONTH (pass()), the first thing Game.nextMonth() does - between the
 * presses, where the player's own Build lands, on the city the last press
 * left and at its prices:
 *   - THE MEASURES (remit()): every one the city's five Build categories
 *     open on (BuildAdvice.measuresOf()) and the burial plots, NEEDS YOU's
 *     listed ones first in its order, the rest in the rings' order. Transit
 *     is not one of its own - it has no line, and the streets' candidates
 *     are the gravel and paved roads and the three lines alike (BuildAdvice,
 *     A ROAD OVER ITS LIFE), so a bus is built where it keeps the road ahead
 *     for less over its life; the Elevated Highway is the HIGHWAYS measure's
 *     alone since FR7. A school above the ladder only where NEEDS YOU lists
 *     it (kept()); a first school down the ladder, police station or prison
 *     wherever the figure is short, however far past the need one goes, paid
 *     from the cash alone, once it pays back (0.7.104; once the budget ran
 *     it from 0.7.101; it waited for half its worth until then). And, last
 *     (FR3, 2026-10-19; docs/queue/FR3.md 5.4), the berths of each kind of
 *     cargo (BuildAdvice.portMeasures()): the one measure that is not a
 *     service of the city's five categories. A berth is ordered as many at a
 *     time as the tonnes pay back (SL1, 2026-10-28; it was one), of the
 *     terminal of its kind that pays back on the port dues
 *     (Ports.berthPaysBack(): the uncovered tonnes reach the dues'
 *     break-even share of its month, so there is a need). Ports.payingTerminal()
 *     chooses the largest known terminal that pays back. A template's first
 *     terminal can qualify on whole trade, and repeats must pay back on
 *     uncovered tonnes. Ports.orderCount() gives the card's count, each
 *     terminal counted after the ones before it, with a minimum of one.
 *     The order is held by the debt limit, the money, the ground and the coast
 *     alone - its crews are Freight's, so no payback of its own weighs it
 *     (orderable()).
 *   - THE ORDER: the advice's own card for the measure at the player's
 *     margin (BuildAdvice.suggestFor(..., slack)) - nothing while what
 *     stands and what is on site keep it ahead of the demand it will have
 *     once an order now opens, with the margin past it; otherwise the
 *     building the Build tab ranks first and the count that keeps it ahead.
 *   - CUT, IN TURN: to THE BUILDERS - no more than opens inside
 *     ORDER_MONTHS, the businesses' own rule for an order the queue can
 *     deliver until BA1 took it off them (their price rations them now; the
 *     city's orders have no profit test, so keep the cut), and one when none would and nothing for
 *     the measure is on site, so a slow plant is not put off for ever; to
 *     THE BUDGET, for a building the treasury runs (staff, upkeep, a line's
 *     crews) - what the year's revenue left, until 0.7.104 (THE PAYBACK
 *     since: for a school, a station, a prison or a line, what pays back
 *     over its life; an essential service none); and to THE
 *     GROUND AND THE MONEY together (0.7.77) - the ground the order
 *     lacks past what is free bought as Build's land shortcut buys it
 *     (groundFor()), and the ground and the order paid for out of the cash
 *     over a month's tax (reserve()), then for the rest the funding page's
 *     bond (Game.handleLongBondForCash(), BUILD_BOND_YEARS), only as large as
 *     keeps the city's debt within the limit (canPay()) - and with the debt
 *     already over it, nothing at all, or with "Build from cash anyway" on,
 *     only what the cash pays for. Where not one pays back or is paid for,
 *     the next building in the advice's ranking (the budget's since 0.7.73,
 *     the ground's and the money's since 0.7.101, the payback's since
 *     0.7.104), and held only when none is.
 *   - PLACED through Build's own path (Game.buildStack(); Game.paveRoads()
 *     when the advice's road is a paving), its ground first through the
 *     land office's (Game.buyLandParcel()), in its log with why, and the
 *     game's log. What held a service back - the builders, no ground to be
 *     had, the payback, the limit, the works already on site that are to
 *     cover it, or nothing the city could build (WHY NOTHING IS ORDERED) - is
 *     the inbox's notice (Inbox, "autobuild"), a line a service - the payback's
 *     with its figure (paybackWords()); the ground it
 *     bought, and why, another ("autobuild-land").
 *
 * THE DEBT LIMIT, A SHARE OF GDP (0.7.81, batch N6; ratio()): the city's
 * debt over a year of its output, read before every order - since 0.7.101
 * everything it owes (its bonds and bills, its overdraft, its central
 * bank's advances) over the output of the last twelve months as recorded;
 * from 0.7.81 its bonds and bills, the left panel's Debt/GDP, over a year
 * scaled up from fewer. From 0.7.73 to 0.7.80 the limit was debt payments
 * as a share of the revenue the city can count on (the Finances tab's debt
 * service gauge, its leading mark).
 *
 * WHAT A RESIDENT PAYS THE CITY (paid(), 0.7.104): its recurring revenue a
 * resident, the lesser of the month's and the year's - land sales, the
 * builders' tax and the reserve's crude sold left out - as the budget's
 * revenue was read, the city's whole, from 0.7.73 to 0.7.103.
 *
 * ITS OWN CAP, AND AN ASK KEPT OPEN (CD2, slice 6; D28 and D30): its bonds are
 * auctions (Auction) at a cap of its own, fair plus a point unless the player
 * moved it (getCap()); and where the first card the money refused was refused
 * because its bond sold short, with no other building in the ranking paid for,
 * the ask stays open - the bond sold for what it would sell, the order not
 * placed, the money kept for it - and is offered again every month before the
 * pass ranks anything new, until what it raised and the cash cover the order
 * or it is withdrawn. See THE CAP AND THE OPEN ASKS.
 *
 * THE ADVICE'S CARD SAYS WHAT THE PAYBACK HELD BACK (PT1-M3, Jerus
 * 2026-10-12: "yes do rec"): WHAT WOULD HELP MOST offered a Middle School and
 * a Police Station that the pass held back, and only the inbox said why. Each
 * building the pass passes over in a measure's ranking as not paying back is
 * kept with the payback it weighed for one (paybackHolds), and a card of that
 * measure and building carries the inbox's own words (heldBackWords()).
 * Neither rule moves: the advice offers what it offers, the pass decides as
 * it did.
 *
 * THE PLAYER'S SETTING AT WORK, NOT A DECISION: like the rollover's issues
 * (Game.issueForRollover()), what it orders and borrows is not in the
 * decision log; turning it on or off and moving a slider are.
 *
 * Saved under one key (State); an older save has none and loads with it
 * off. AutoBuildCheck holds it.
 */
public final class AutoBuilder {

    /* =====================================================================
       THE SETTINGS
       ===================================================================== */

    /** The spare margin a new city is given (Jerus, 2026-10-08: "maintain say 15% surplus service of everything"). */
    public static final double DEFAULT_SLACK = .15;

    /**
     * The debt limit a new city is given, all the city owes over a year of its output (THE DEBT LIMIT): 240% (0.7.101, Jerus's decision A6 of
     * 2026-10-10, "have the default at 240%"). From 0.7.81 to 0.7.100 60%, the Maastricht Treaty's reference value
     * (OLD_DEFAULT_DEBT_LIMIT), which stopped automatic building in most played cities - his own owed 250% of a year's
     * GDP; from 0.7.73 to 0.7.80 debt payments at most 15% of revenue.
     */
    public static final double DEFAULT_DEBT_LIMIT = 2.40;

    /**
     * The default from 0.7.81 to 0.7.100 (star N6-2): an older save that carries exactly it loads at DEFAULT_DEBT_LIMIT
     * (star P2-5) - every save since 0.7.81 writes its limit whether or not the dial was touched, and automatic building
     * was off by default, so this figure is the old default far more often than a choice.
     */
    public static final double OLD_DEFAULT_DEBT_LIMIT = .60;

    /** The spare margin's slider runs from none - just enough - to this: half again what the city uses of every service (star N4-3). */
    public static final double SLACK_MOST = .50;

    /**
     * The debt limit's slider runs from none - with any debt it builds nothing - to six years of GDP (0.7.101, star
     * P2-4): Jerus, "one should have the option for beyond 300%" - twice the old top, so a city past what any large
     * government has owed (about two and a half years: Britain's after Waterloo and after 1945, Japan's today) can still
     * be built for. Three years from 0.7.81 to 0.7.100 (star N6-2); until 0.7.81, the Finances tab's "constrained" line
     * of debt payments (CityNeeds.SERVICE_CONSTRAINED).
     */
    public static final double DEBT_LIMIT_MOST = 6.0;

    /** The spare margin's step: a whole per cent (the debt limit's until 0.7.81). */
    public static final double STEP = .01;

    /** The debt limit's step (0.7.101, star P2-4): ten per cent of a year's GDP - sixty steps to DEBT_LIMIT_MOST, as N6-4's five per cents were to three years; DEFAULT_DEBT_LIMIT and OLD_DEFAULT_DEBT_LIMIT are both on them. */
    public static final double DEBT_STEP = .10;

    /** The most of its orders the log keeps, newest kept (BuildLog's cap). */
    public static final int LOG_MOST = 40;

    /**
     * No more than opens inside this many months: the businesses' own rule for an order until BA1 (BusinessInvestment.MAX_ORDER_MONTHS,
     * which went with the cap on orders), kept for the city's automatic orders, which have no profit test to ration them (THE BUILDERS, CUT, IN TURN).
     */
    public static final double ORDER_MONTHS = 12;

    private boolean on = false;
    private double slack = DEFAULT_SLACK;
    private double debtLimit = DEFAULT_DEBT_LIMIT;
    /** "Build from cash anyway" (0.7.81): over the debt limit, build what the cash alone pays for, never borrowing. Off in a new city and an older save. */
    private boolean cashAnyway = false;

    public boolean isOn() { return on; }
    public double getSlack() { return slack; }
    /** The debt limit: all the city owes over a year of its output (0.7.101, THE DEBT LIMIT; its bonds and bills over a year of GDP from 0.7.81, debt payments over revenue until then). */
    public double getDebtLimit() { return debtLimit; }
    public boolean isCashAnyway() { return cashAnyway; }

    /** A slider's value on its own steps and inside its ends. */
    static double onSteps(double v, double most) {
        return onSteps(v, most, STEP);
    }

    /** ...on steps of the caller's. */
    static double onSteps(double v, double most, double step) {
        if (!Double.isFinite(v)) return 0;
        double stepped = Math.round(v / step) * step;
        return Math.max(0, Math.min(most, Math.round(stepped * 100) / 100.0));
    }

    /** On or off; the change is a decision (DecisionLog.CONSTRUCTION). Turning it off clears what it was held back by. */
    public void setOn(boolean on, DecisionLog decisions) {
        if (this.on == on) return;
        this.on = on;
        if (!on) {
            // Off, it orders nothing: its open asks are withdrawn, and what they raised stays (D30).
            for (OpenAsk a : new ArrayList<>(asks)) withdrawAsk(a, "automatic building was turned off", decisions, false);
            held.clear();
            paybackHolds.clear();
            fundingHolds.clear();
            crewHolds.clear();
            bought.clear();
            asked.clear();
        }
        if (decisions != null) decisions.record(DecisionLog.CONSTRUCTION, on
                ? "Automatic building on: " + DecisionLog.pct(slack) + " spare, debt to "
                        + DecisionLog.pct(debtLimit) + " of GDP" + (cashAnyway ? ", from cash over it" : "")
                : "Automatic building off");
    }

    /** The spare margin, on its slider's steps. */
    public void setSlack(double slack, DecisionLog decisions) {
        double v = onSteps(slack, SLACK_MOST);
        if (v == this.slack) return;
        this.slack = v;
        if (decisions != null) decisions.record(DecisionLog.CONSTRUCTION,
                "Automatic building's spare margin to " + DecisionLog.pct(v));
    }

    /** The debt limit, on its slider's steps. */
    public void setDebtLimit(double limit, DecisionLog decisions) {
        double v = onSteps(limit, DEBT_LIMIT_MOST, DEBT_STEP);
        if (v == this.debtLimit) return;
        this.debtLimit = v;
        if (decisions != null) decisions.record(DecisionLog.CONSTRUCTION,
                "Automatic building's debt limit to " + DecisionLog.pct(v) + " of GDP");
    }

    /** "Build from cash anyway", on or off; the change is a decision. */
    public void setCashAnyway(boolean anyway, DecisionLog decisions) {
        if (this.cashAnyway == anyway) return;
        this.cashAnyway = anyway;
        if (decisions != null) decisions.record(DecisionLog.CONSTRUCTION, anyway
                ? "Automatic building over its debt limit: builds from cash" : "Automatic building over its debt limit: builds nothing");
    }

    /* =====================================================================
       WHAT IT DID: THE LOG, THE TOTALS, AND WHAT HELD IT BACK
       ===================================================================== */

    /** One order it placed, and why. Money in thousands, as every figure in the model. */
    public static final class Entry implements Cloneable {
        public int month;
        public String measure;
        public String building;
        public long count;
        /** What the advice's card asked for; more than count when the builders, the ground, the payback (the budget until 0.7.104) or the limit cut it. */
        public long wanted;
        public double cost;
        /** What the funding page's bond brought for it; 0 out of the cash. */
        public double borrowed;
        public boolean paving;
        public MoneyText why;
        /** The ground it bought for the order (0.7.77): its dry square feet, its price in local money at the day's rate, and the offers' names ("West 21, North 1", LandParcel.where()); 0 and null for none. */
        public double landSqFt;
        public double landCost;
        public String landWhere;

        public Entry() { }

        /** A copy that shares nothing with this entry: toState()'s, for the autosave (UP1). A clone, so a field added later is in it. */
        Entry copy() {
            try {
                Entry copy = (Entry) super.clone();
                copy.why = why == null ? null : why.copy();
                return copy;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }

        Entry(int month, String measure, String building, long count, long wanted, double cost, double borrowed,
              boolean paving, String why) {
            this(month, measure, building, count, wanted, cost, borrowed, paving, why == null ? null : MoneyText.text(why));
        }

        private Entry(int month, String measure, String building, long count, long wanted, double cost, double borrowed,
                      boolean paving, MoneyText why) {
            this.month = month;
            this.measure = measure;
            this.building = building;
            this.count = count;
            this.wanted = wanted;
            this.cost = cost;
            this.borrowed = borrowed;
            this.paving = paving;
            this.why = why;
        }

        public int month() { return month; }
        public String measure() { return measure == null ? "" : measure; }
        public String building() { return building == null ? "" : building; }
        public long count() { return count; }
        public long wanted() { return wanted; }
        public double cost() { return cost; }
        public double borrowed() { return borrowed; }
        public boolean paving() { return paving; }
        public String why() { return why == null ? "" : why.render(); }
        public double landSqFt() { return landSqFt; }
        public double landCost() { return landCost; }
        public String landWhere() { return landWhere == null ? "" : landWhere; }
    }

    private final List<Entry> log = new ArrayList<>();

    /** What held a service back at the last pass: one line a measure, for the inbox and the card. */
    private final List<MoneyText> held = new ArrayList<>();

    /** The month of the last pass, 0 for none. */
    private int lastPass;

    private int orders;
    private long buildings;
    private double spent, borrowed;
    private int bonds;
    /** The ground it has bought for its orders (0.7.77): dry square feet, its price in local money, and how many offers. */
    private double landSqFt, landSpent;
    private int landOffers;
    /** Offers bought past the listing an order's ground was planned from (PW3, ASSEMBLE_MOST): PowerPlanCheck's count, not saved. */
    private int assembledOffers;

    /** The ground the last pass bought, a line a purchase, for the inbox (not saved: the pass that writes it runs before the month's notices are taken, loaded or not). */
    private final List<MoneyText> bought = new ArrayList<>();

    /** Its orders, oldest first. */
    public List<Entry> log() { return Collections.unmodifiableList(log); }

    /** ...newest first, at most n. */
    public List<Entry> latest(int n) {
        List<Entry> out = new ArrayList<>();
        for (int i = log.size() - 1; i >= 0 && out.size() < n; i--) out.add(log.get(i));
        return out;
    }

    /** What held it back at the last pass, a line a measure; empty when nothing did. */
    public List<String> held() { return held.stream().map(MoneyText::render).toList(); }

    List<MoneyText> heldWords() { return Collections.unmodifiableList(held); }

    /**
     * A building the last pass held back as not paying back (PT1-M3): its
     * measure by label (as an ask names it), the building by template id, and
     * the payback weighed for one, whose figures the inbox's line gives
     * (paybackWords()). Every one the walk passed over, not only the first
     * the inbox names: the advice's card may offer any of them. Saved, as the
     * held lines are: a city loaded mid-month shows what its pass decided.
     */
    public static final class PaybackHold {
        public String measure;
        public int templateId;
        public double runs, covered, paid, costs, prevented;

        public PaybackHold() { }

        PaybackHold(String measure, int templateId, Payback p) {
            this.measure = measure;
            this.templateId = templateId;
            runs = p.runs();
            covered = p.covered();
            paid = p.paid();
            costs = p.costs();
            prevented = p.prevented();
        }

        /** The payback it weighed. */
        public Payback payback() { return new Payback(runs, covered, paid, costs, prevented); }
    }

    /** The last pass's payback holds (PT1-M3), in the order it weighed them. */
    private final List<PaybackHold> paybackHolds = new ArrayList<>();

    /** Last-pass funding reasons shown on cards, saved and cleared with automation's switch. */
    private final Map<String, String> fundingHolds = new LinkedHashMap<>();

    /** Reserve plans limited by an unserved essential work's saved construction promise. */
    private final Map<String, String> crewHolds = new LinkedHashMap<>();

    /** What the advice card's line opens with (PT1-M3); the inbox's words for the payback follow. */
    public static final String HELD_BACK = "Automatic building holds it back; ";

    /**
     * The payback the last pass weighed for one of a card's building where
     * it held it back as not paying back (PT1-M3): null where it did not -
     * off, a paving, or not so for the card's measure and building.
     */
    public Payback heldForPayback(BuildAdvice.Suggestion s) {
        if (s == null || s.paving() || s.template() == null) return null;
        String m = s.measure().label();
        int id = s.template().getId();
        for (PaybackHold h : paybackHolds) if (id == h.templateId && m.equals(h.measure)) return h.payback();
        return null;
    }

    /** ...as the advice's card says it: HELD_BACK and the inbox's words (paybackWords()); null where it did not hold it back. */
    public String heldBackWords(BuildAdvice.Suggestion s) {
        if (!on || s == null) return null;
        String funding = fundingHolds.get(s.measure().label());
        if (funding != null) return s.measure().label() + ": automatic building keeps funding for " + funding + ".";

        String crews = crewHolds.get(s.measure().label());
        if (crews != null) return "Automatic building keeps construction capacity for " + crews + ".";

        Payback p = heldForPayback(s);
        if (p == null) return null;
        MoneyText.Writer w = new MoneyText.Writer();
        return w.keep(HELD_BACK + paybackWords(w, p)).render();
    }

    public int getLastPass() { return lastPass; }
    public int getOrders() { return orders; }
    public long getBuildings() { return buildings; }
    public double getSpent() { return spent; }
    public double getBorrowed() { return borrowed; }
    public int getBonds() { return bonds; }
    public double getLandSqFt() { return landSqFt; }
    public double getLandSpent() { return landSpent; }
    public int getLandOffers() { return landOffers; }
    /** Offers bought past the listing an order's ground was planned from since the city was opened (PW3): not saved. */
    public int getAssembledOffers() { return assembledOffers; }

    /** The ground the last pass bought for its orders, a line a purchase saying what and why; empty when it bought none. */
    public List<String> bought() { return bought.stream().map(MoneyText::render).toList(); }

    List<MoneyText> boughtWords() { return Collections.unmodifiableList(bought); }

    /* =====================================================================
       THE MEASURES
       ===================================================================== */

    /**
     * A remit building: one of the city's five Build categories - utilities, infrastructure, healthcare, education, safety.
     * Not a sea terminal nor the Strategic Reserve (FR4): Infrastructure's page holds them now, as the city's alone to build, but
     * they are in no ring and no remit - the terminals are orderable() on their payback (portMeasures()), the reserve is ordered by
     * nobody - so Infrastructure's gaining them changes no building's answer here.
     */
    public static boolean inRemit(BuildingsTemplate t) {
        if (t == null) return false;
        if (Ports.isPort(t) || StrategicReserve.isReserve(t)) return false;
        BuildAdvice.Category c = BuildAdvice.categoryOf(t.getCategory());
        return c != null && c.cityBuilds();
    }

    /** NEEDS YOU's row for exactly this measure (the dead, not the plots, for death care), or null for none. */
    static CityNeeds.Need rowFor(List<CityNeeds.Need> all, BuildAdvice.Measure m) {
        for (CityNeeds.Need n : all) {
            if (m.equals(BuildAdvice.measureOf(n))) return n;
        }
        return null;
    }

    /**
     * Whether a measure is one the pass keeps this month: transit never (the
     * road's candidates carry it), and a school only when its demand warrants
     * a work (HW1: thirty percent of the smallest, including professional
     * schools); every other measure always, its own figure deciding
     * whether it is short (step()'s ahead()). A FIRST BUILDING WHERE THERE IS
     * NONE (0.7.101): from 0.7.73 to 0.7.100 a first school down the ladder,
     * police station or prison waited until the need filled half the
     * smallest that serves it (FIRST_SHARE, star N4-4), so a town with
     * children and no seats - 0% served - was not given a school because one
     * would take it to 20,000%. Jerus (decision A4, 2026-10-10): build it
     * (star P2-1) - for a stage with any child or teen to teach.
     */
    static boolean kept(Game game, BuildAdvice.Measure m, List<CityNeeds.Need> all) {
        if (m.kind() == BuildAdvice.Kind.TRANSIT) return false;
        if (m.kind() != BuildAdvice.Kind.SCHOOL) return true;
        if (!BuildAdvice.warranted(game, m)) return false;
        // ...a stage down the ladder with somebody to teach: with nobody its figure reads 0% (BuildAdvice.school()).
        return BuildAdvice.supplyDemand(game, m, new LinkedHashMap<>())[1] > 0;
    }

    /** Buildings that serve a measure, standing and on site. */
    static long serving(Game game, BuildAdvice.Measure m) {
        BuildingManager bm = game.getBuildingManager();
        long[] site = bm.getUnderConstructionById();
        long n = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (!m.serves(t)) continue;
            n += bm.getQuantity(t.getId());
            if (t.getId() < site.length) n += site[t.getId()];
        }
        return n;
    }

    /**
     * Whether an order for a measure is a FIRST OF A KIND WHERE THERE IS NONE
     * (0.7.101): a school down the ladder, a police station or a prison -
     * the buildings that waited for half their worth until then - with none
     * standing or on site. Paid from the cash alone (pays(), star P2-1).
     */
    public static boolean firstOfAKind(Game game, BuildAdvice.Measure m) {
        boolean waited = m.kind() == BuildAdvice.Kind.POLICE || m.kind() == BuildAdvice.Kind.CELLS
                || (m.kind() == BuildAdvice.Kind.SCHOOL && m.school().isBasic());
        return waited && serving(game, m) == 0;
    }

    /**
     * A building the pass may order (FR3): a remit building (inRemit()) or a
     * sea terminal, a berth of a port measure. A berth is the city's but its
     * crews are Freight's (docs/queue/FR3.md 3), so it is not a staffed
     * building the treasury runs (staffedBuilding()): no payback holds it, as
     * none holds a road - the debt limit, the money, the ground and the coast
     * do, and its own payback is the advice's (BuildAdvice, A BERTH THAT PAYS
     * BACK).
     */
    public static boolean orderable(BuildingsTemplate t) {
        return inRemit(t) || Ports.isPort(t);
    }

    /** Current essential shortages by preventable output loss and missing share, then reserve expansion and other works. NEEDS YOU and ring order break ties. */
    public static List<BuildAdvice.Measure> remit(Game game, List<CityNeeds.Need> all) {
        List<BuildAdvice.Measure> rings = new ArrayList<>();
        for (BuildAdvice.Category c : BuildAdvice.categories()) {
            if (!c.cityBuilds()) continue;
            for (BuildAdvice.Measure m : BuildAdvice.measuresOf(c.name())) {
                rings.add(m);
                if (m.kind() == BuildAdvice.Kind.DEATH) rings.add(BuildAdvice.Measure.of(BuildAdvice.Kind.PLOTS));
            }
        }
        List<BuildAdvice.Measure> out = new ArrayList<>();
        for (CityNeeds.Need n : CityNeeds.biting(all)) {
            BuildAdvice.Measure m = n.cityBuilds() ? BuildAdvice.measureOf(n) : null;
            if (m != null && rings.contains(m) && !out.contains(m) && kept(game, m, all)) out.add(m);
        }
        for (BuildAdvice.Measure m : rings) if (!out.contains(m) && kept(game, m, all)) out.add(m);
        for (BuildAdvice.Measure m : BuildAdvice.portMeasures()) if (!out.contains(m) && kept(game, m, all)) out.add(m);
        Map<BuildAdvice.Measure, Priority> priorities = new LinkedHashMap<>();
        for (BuildAdvice.Measure m : out) priorities.put(m, priority(game, m));
        out.sort(java.util.Comparator.comparingInt((BuildAdvice.Measure m) -> priorities.get(m).order())
                .thenComparingDouble(m -> -priorities.get(m).loss())
                .thenComparingDouble(m -> -priorities.get(m).missing()));
        return out;
    }

    private record Priority(int order, double loss, double missing) { }

    /** Operating shortages precede reserve expansion, with the model's preventable loss first inside that group. */
    private static Priority priority(Game game, BuildAdvice.Measure m) {
        if (!essential(m)) return new Priority(2, 0, 0);
        double[] sd = BuildAdvice.supplyDemand(game, m, Map.of());
        double missing = BuildAdvice.warranted(game, m) && sd[1] > 0
                ? Math.max(0, 1 - sd[0] / sd[1]) : 0;
        return missing > 0 ? new Priority(0, WorksValue.shortageLoss(game, m), missing) : new Priority(1, 0, 0);
    }

    /** The smallest available useful step, including the actual ground offers it would buy. */
    private static double firstCost(Game game, BuildAdvice.Measure m) {
        double least = Double.POSITIVE_INFINITY;
        double[] before = BuildAdvice.supplyDemand(game, m, Map.of());
        double share = before[1] > 0 ? before[0] / before[1] : 1;
        for (BuildingsTemplate t : game.getBuildingManager().getKnownTemplates()) {
            if (!m.serves(t) || !(BuildAdvice.built(game, m, t) > 0)) continue;
            if (t.isHydro() && game.hydroSlotsFree(t) < 1) continue;
            if (!game.hasCoolingFor(t)) continue;
            double[] after = BuildAdvice.supplyDemand(game, m, Map.of(t, 1L));
            if (!(after[1] > 0) || after[0] / after[1] <= share + 1e-12) continue;
            Ground ground = groundFor(game, t, 1);
            Game.BuildQuote quote = game.quoteBuild(t, 1);
            if (ground != null && Double.isFinite(quote.months))
                least = Math.min(least, quote.total + ground.cash());
        }
        if (m.kind() == BuildAdvice.Kind.ROADS && game.paveable() > 0) {
            Game.BuildQuote quote = game.quotePave(1);
            if (Double.isFinite(quote.months)) least = Math.min(least, quote.total);
        }
        return least;
    }

    /** The spare margin's demand: today's, padded by the slack, no projection. */
    public BuildAdvice.Ahead target() { return new BuildAdvice.Ahead(0, 1, slack); }

    /** Whether what stands supplies the whole warranted demand with the spare margin past it (HW1). */
    public boolean atTarget(Game game, BuildAdvice.Measure m) {
        return BuildAdvice.maintained(game, m, new LinkedHashMap<>(), target());
    }

    /* =====================================================================
       THE DEBT LIMIT, A SHARE OF GDP (0.7.81, batch N6)

       Jerus: "instead of % of revenue, just make it a debt to gdp ratio that
       you choose, if below then it auto builds, if above then no, with an
       optional button of if cash available build regardless". So the limit
       is the city's debt over a year of its output (ratio()), read before
       every order, the ground's with it (canPay()):
         - AT OR UNDER IT it builds, out of the cash over the reserve and
           past it on the funding page's bond, and borrows no further than
           keeps the debt at or under it once the bond is on the books
           (ratioAfter());
         - OVER IT it builds nothing and borrows nothing - unless "Build from
           cash anyway" is on (cashAnyway), when it builds what the cash over
           the reserve pays for, never borrowing.
       THE CITY'S DEBT (debt(); 0.7.101, star P2-9) is everything it owes:
       its bonds and bills (DebtManager.getAllPrincipal()), what the treasury
       is overdrawn, and what it owes its central bank in advances - the debt
       the market prices it on (DebtManager.getPricedDebt()), read live. A
       bond adds its face and clears the overdraft its cash covers
       (debtAfter()). From 0.7.81 to 0.7.100 (star N6-3) it was the bonds and
       bills alone, the left panel's Debt/GDP, so the wages of the staffed
       services it built, paid on an overdraft the central bank advanced,
       never reached the limit until the next order's bond turned them into
       paper: the auto-built playtest's seed 6 ran overdrawn from month 84
       with its advances outside the ratio (runs/fixP2-notes.md). (Counting
       them, Jerus's live city read 274% of GDP against its Debt/GDP of 250%,
       and ten years on 470% against 134%: the advances, $25B by then, the
       difference - runs/fixN6-notes.md.) A YEAR OF GDP (annualGdp(); 0.7.101)
       is the output of the last twelve months as recorded - a city younger
       than a year is read at what it has produced, not scaled up to a year:
       scaled up, as every screen's "of annual GDP" is, the playtest's village
       of 18 at month 3 read its founding month's building as $51.4M a year,
       and 240% of that let it borrow $38M for a school.
       The default and the slider's ends: DEFAULT_DEBT_LIMIT, DEBT_LIMIT_MOST.
       ===================================================================== */

    /**
     * A year of the city's output (0.7.101): the last twelve months' as
     * recorded (NationalAccounts.getAnnualGdp()) - a city younger than a year
     * at what it has produced; 0 with none recorded. Until 0.7.101 scaled up
     * to a year from fewer, as the screens read it (Pieces.annualGdp()).
     */
    public static double annualGdp(Game game) {
        NationalAccounts na = game.getEconomyManager().getNationalAccounts();
        return na.getMonthsRecorded() <= 0 ? 0 : na.getAnnualGdp();
    }

    /** What the treasury is overdrawn, 0 when it is not. */
    static double overdraft(double cash) {
        return Math.max(0, -cash);
    }

    /** The city's debt (0.7.101, star P2-9): everything it owes - its bonds and bills, what it is overdrawn, and its central bank's advances (DebtManager.getPricedDebt()'s three, read live); its bonds and bills alone until then (star N6-3). */
    public static double debt(Game game) {
        return game.getDebtManager().getAllPrincipal() + overdraft(game.getCash())
                + game.getCentralBank().getAdvancesToTreasury();
    }

    /** ...once a bond is on the books: its face added, and the overdraft its cash clears taken off. */
    public static double debtAfter(Game game, DebtQuote q) {
        return game.getDebtManager().getAllPrincipal() + q.faceValue() + overdraft(game.getCash() + q.cashReceived())
                + game.getCentralBank().getAdvancesToTreasury();
    }

    /** The city's debt over a year of its GDP: 0 owing nothing, +∞ owing with no GDP recorded. */
    public static double ratio(Game game) {
        return over(debt(game), annualGdp(game));
    }

    /** ...once a bond is on the books. */
    public static double ratioAfter(Game game, DebtQuote q) {
        return over(debtAfter(game, q), annualGdp(game));
    }

    private static double over(double debt, double gdp) {
        if (!(debt > 0)) return 0;
        return gdp > 0 ? debt / gdp : Double.POSITIVE_INFINITY;
    }

    /** Whether the city's debt is at or under the limit: it builds, and may borrow up to it; over it, it builds only from cash with cashAnyway on. */
    public boolean within(Game game) {
        return ratio(game) <= debtLimit;
    }

    /**
     * Months of monthPaid() the payback's figure averages: a year, as a
     * lender reads a city's accounts - a year of its own recurring revenue,
     * the sale of its property left out, as a city's debt limit is set
     * (Ontario's annual repayment limit, O. Reg. 403/02; the budget's revenue
     * from 0.7.73 to 0.7.103, star N4-2).
     */
    public static final int PAID_MONTHS = 12;

    /** monthPaid() at each of the last PAID_MONTHS passes, oldest first: saved (0.7.104; the budget's revenue under "recent" until then, which nothing reads now). */
    private final List<Double> paidMonths = new ArrayList<>();

    /** The mean of the months paid() weighs the month against; 0 before a pass has recorded one (AutoBuildCheck 12). */
    double paidYear() {
        double sum = 0;
        for (double r : paidMonths) sum += r;
        return paidMonths.isEmpty() ? 0 : sum / paidMonths.size();
    }

    /** What a pass records first: this month's monthPaid(), the oldest dropped past PAID_MONTHS. */
    void remember(Game game) {
        paidMonths.add(monthPaid(game));
        while (paidMonths.size() > PAID_MONTHS) paidMonths.remove(0);
    }

    /**
     * The funding page's bond for `gap` of cash at the builder's own cap
     * (D28): its quote, or null for none to be had. A bond sold at auction can
     * come up short (CD2): the bids do not reach the issue at the highest
     * yield the builder takes, and it sells what was bid. That raises less
     * than the order needs, and an order the money does not cover is not
     * placed - the old bug of a debt issued and nothing built - so a short
     * quote is none to be had here. What keeps trying with a short one is the
     * open ask (D30, OpenAsk).
     */
    static DebtQuote bondFor(Game game, double gap) {
        return bondFor(game, gap, game.getAutoBuilder().getCap());
    }

    /** ...at a cap of the caller's. */
    static DebtQuote bondFor(Game game, double gap, Auction.Cap cap) {
        DebtQuote q = bondQuote(game, gap, cap);
        if (q == null || q.isEmpty()) return null;
        return q.cashReceived() + fundingTolerance(game, gap) < gap ? null : q;
    }

    /** The rounding slack on an order or funding gap, with a floor of one founding unit of model money. */
    private static double fundingTolerance(Game game, double amount) {
        return 1e-6 * Math.max(game.getDenomination().money(1), amount);
    }

    /** The bond for `gap` as the auction would sell it, short or not: null where there is no gap or the paper cannot be issued. */
    static DebtQuote bondQuote(Game game, double gap, Auction.Cap cap) {
        if (!(gap > 0)) return null;
        return game.quoteLongBondForCash(gap, Game.BUILD_BOND_YEARS, game.fundingLot("Term"), cap);
    }

    /**
     * The cash it keeps (star N4-5): a month's tax, the line under which NEEDS
     * YOU lists the treasury (CityNeeds.taxRaised()). The cash "runs out"
     * there, not at nothing: spent to nothing, the month's own bills overdraw
     * the treasury and the central bank advances the rest - new money. On
     * 0.7.73's first playtest with automatic building, spending to nothing and
     * nothing held for the budget, the treasury was overdrawn from month 200,
     * the central bank's advances $622M and the price index 14.6 at month 600
     * (the default run's 4.7) (runs/fixN4-notes.md).
     */
    public static double reserve(Game game) {
        return Math.max(0, CityNeeds.taxRaised(game));
    }

    /**
     * What an order may take of the cash: what is over the reserve; an
     * overdraft counted in full, as Build's funding page counts it
     * (Game.buildFundingGap()); and since D30 beside what open asks have
     * raised, as far as the cash still holds it (spendableFor()) - that money
     * is each ask's order's and nothing else's.
     */
    public static double spendable(Game game) {
        return game.getAutoBuilder().spendableFor(game, null);
    }

    /** The cash over the reserve, or the overdraft in full: what spendable() was before D30's earmarks. */
    private static double overReserve(Game game) {
        double cash = game.getCash();
        return cash < 0 ? cash : Math.max(0, cash - reserve(game));
    }

    /**
     * What the treasury holds for ONE ask's order (D30, OA1): its own bond
     * proceeds, as far as the cash still holds them, and beside them the cash
     * over the reserve that no ask's proceeds take. `own` is the ask whose
     * order it is; null is an order of the builder's own, which leaves every
     * ask's proceeds alone and spends only what is over the reserve beside
     * them. An overdraft counts in full, as before.
     *
     * THE PROCEEDS COME FIRST, OUTSIDE THE RESERVE (OA1, 2026-11-25). Bond
     * proceeds raised for a works are the works's, restricted to it, and a
     * city's operating reserve is reckoned on its unrestricted money beside
     * them (GASB Statement 54: proceeds restricted by the bond's terms are
     * restricted fund balance; GFOA's fund-balance practice puts the reserve,
     * two months of operating revenue, in the unrestricted balance). WHY: the
     * reserve was taken out of the cash first and the proceeds counted only
     * over it, so a city whose cash had dipped under its reserve before the
     * sale held its proceeds for nothing: in PW3's ensemble (ZERO_HOT seeds 6,
     * 9 and 15) a Water Treatment Plant's ask had raised its whole cost by its
     * fifth month, the cash 53.4M against the order's 49.8M, and it waited on
     * a reserve of 6.9M for 133 months, water served at 26%.
     *
     * Each ask's proceeds are its raised money at most its order's cost (what
     * a repricing left over is the city's), and the cash holds them oldest ask
     * first: where the month's bills have drawn the cash under them, the
     * latest asks' are the ones gone.
     */
    double spendableForMeasure(Game game, BuildAdvice.Measure m) {
        return spendableFor(game, askFor(m));
    }

    double spendableFor(Game game, OpenAsk own) {
        if (asks.isEmpty() || game.getCash() < 0) return overReserve(game);
        double left = game.getCash(), mine = 0;
        for (OpenAsk a : asks) {
            double proceeds = Math.min(Math.max(0, Math.min(a.raised, a.cost)), left);
            left -= proceeds;
            if (a == own) mine = proceeds;
        }
        return mine + Math.max(0, left - reserve(game));
    }

    /** What a bond must bring for an order of `total`: the part the spendable cash does not cover. */
    public static double gapFor(Game game, double total) {
        return total - spendable(game);
    }

    /**
     * Whether `total` is paid for an order (0.7.101): as canPay() says, and a
     * FIRST OF A KIND WHERE THERE IS NONE (firstOfAKind()) out of the cash over
     * the reserve alone, never on a bond (star P2-1): Jerus, "at first it doesnt
     * build schools even tho it has the money".
     */
    boolean pays(Game game, double total, boolean fromCash) {
        return canPay(game, total) && !(fromCash && gapFor(game, total) > 0);
    }

    /** Whether `total` is paid for: at or under the limit, by the cash and past it a bond that keeps the debt within it; over it, by the cash alone with cashAnyway on, and otherwise not at all (0.7.81). */
    boolean canPay(Game game, double total) {
        return canPay(game, total, null);
    }

    private boolean canPay(Game game, double total, OpenAsk own) {
        // An ask's order its proceeds cover is paid from them (OA1), whatever the month's bills drew: nothing more is borrowed for it.
        if (own != null && funded(game, own) >= total - fundingTolerance(game, total)) return payable(game, total);
        double gap = total - spendableFor(game, own);
        if (!within(game)) return cashAnyway && !(gap > 0);
        if (!(gap > 0)) return true;
        if (!(debtLimit > 0)) return false;
        double allowed = own == null ? gap : stillToRaise(game, own, total);
        if (!(allowed > 0)) return false;
        DebtQuote q = bondFor(game, allowed, cap);
        return q != null && q.cashReceived() + fundingTolerance(game, total) >= gap
                && ratioAfter(game, q) <= debtLimit;
    }

    /* =====================================================================
       THE PASS

       HW1, 2026-11-13: Jerus: "just build highways when it is needed".
       Roads, schools and police join the essential services: their own
       payback never refuses them. A useful demand is thirty percent of the
       smallest work; after that, every essential targets full service plus
       the player's slack. The twelve-month order cap no longer makes one
       unfinished road keep another essential work waiting. Orders still
       need actual cash or permitted debt and buy their own ground first.
       WorksValue ranks the full real cost less the output loss prevented.
       ===================================================================== */

    /** What the pass did for one measure. */
    public enum Outcome {
        /** What stands and what is on site keep it ahead of its projection with the margin. */
        AHEAD,
        /** An order placed. */
        ORDERED,
        /** Works for it are on site and the builders could open no more inside a year. */
        WAITING,
        /** The builders have no site output, or no ground is to be had for one (since 0.7.77 it buys the rest), or none would pay back (since 0.7.104; the budget could not run one until then), or the limit - over it, the cash - would not pay for one, of any building in the advice's ranking (the ground and the money walked since 0.7.101). */
        HELD,
        /** The advice offers nothing and nothing on site covers it: no building the city could order or staff moves it, or no order is due yet (nothingWords() says which, SW1). */
        NOTHING
    }

    /** Why a count was cut or an order held: PAYBACK (0.7.104) what pays back over its life, for a building the treasury runs that is not an essential service - BUDGET, what the year's revenue left to run it, until then; DEBT the limit - over it, or a bond that would cross it; CASH (0.7.81) over it with "Build from cash anyway" on, to what the cash pays for, and (0.7.101) a first of a kind, which the cash alone pays for; WIRES (PW9-G) a plant past what the wires will carry at its date. */
    public enum Cut { NONE, BUILDERS, GROUND, PAYBACK, DEBT, CASH, WIRES }

    /**
     * One measure at the last pass: what it did, and why - and since 0.7.77
     * the ground its order lacked when it was weighed (landShort, square feet
     * past what was free), the offers it bought for it and their price in
     * local money; and since 0.7.104 the payback it weighed (payback): an
     * order's, for its count, or a hold's, for one of the card it held on -
     * null where the payback does not hold the building, or the hold was for
     * the money, the ground or the builders.
     */
    public record Step(BuildAdvice.Measure measure, Outcome outcome, String building, long wanted, long ordered,
                       Cut cut, double cost, double borrowed, double landShort, List<LandParcel> land, double landCost,
                       Payback payback) {
        Step(BuildAdvice.Measure measure, Outcome outcome, String building, long wanted, long ordered, Cut cut, double cost,
             double borrowed) {
            this(measure, outcome, building, wanted, ordered, cut, cost, borrowed, 0, List.of(), 0, null);
        }

        /** The dry ground it bought, in square feet. */
        public double landSqFt() {
            double s = 0;
            for (LandParcel p : land) s += p.getSizeSqFt();
            return s;
        }
    }

    private final List<Step> steps = new ArrayList<>();
    /** The last pass's actual power orders, with the comparison's components before any ground or cash changed (HW1). */
    private final List<String> powerValues = new ArrayList<>();
    public List<String> powerValues() { return Collections.unmodifiableList(powerValues); }

    /**
     * What the pass did to link an island (AL1): the month, the island's id, how it is linked (BuildAdvice.LinkKind),
     * ORDERED or HELD, the orders' buildings as the log words them, their price (thousands) and the line - the order's why,
     * or the hold's words.
     */
    public record LinkStep(int month, int landmass, BuildAdvice.LinkKind kind, Outcome outcome, String building, double cost,
                           String line) { }

    /** The island links the last pass ordered or held, one at most a pass (not saved: a harness reads it the month it is made). */
    private final List<LinkStep> linkSteps = new ArrayList<>();

    /** Whether the last pass met an order short of ground it would have bought (the measure it reads before it buys ground): the island links' cue (AL1). */
    private boolean groundShort;

    /*
     * THE PAYBACK (0.7.104, batch P2b), which replaced the budget for every
     * building the treasury runs but the essential services. Jerus
     * (2026-10-10), of the budget P2 kept: "don't keep it as is, and don't
     * remove it. Make it smarter. 1. Essential services (death care, health,
     * water, power) skip the revenue budget. Only the debt limit applies to
     * them, and running a deficit to have them is fine. 2. For everything
     * else, replace "can this year's revenue run it" with payback: its
     * running cost against the extra tax revenue from the residents and
     * workers it lets the city add, over the building's life, consistent
     * with P2's long-run ranking."
     *
     * So an ESSENTIAL SERVICE (essential(): power, water, care of every kind,
     * death care) is held by the debt limit, the money and the ground alone,
     * and a deficit to run it is the city's to carry. Every other building
     * the treasury runs (paysBackFirst(): a school, a police station, a
     * prison, a transit line - the buildings the budget held but the
     * essential ones; a road has no staff and neither held it) is ordered
     * only as far as it PAYS BACK (payback()), a month on average over its
     * life (BuildAdvice.LIFE_MONTHS, the funding page's bond term) at
     * today's prices:
     *   - ITS RUNNING (runs): running() for each - its posts at today's
     *     wages and its upkeep, its repairs, its power and water, a line
     *     less its fares - the advice's own figure (A BUILDING OVER ITS
     *     LIFE), a month at today's prices, as its life is reckoned there.
     *   - THE RESIDENTS IT COVERS (coveredOverLife(), star P2b-2): in each
     *     year of its life, read as the advice reads what an order will
     *     serve - from its opening, the demand today's grown by the city's
     *     own trend (lifeTrend(), star P2-2), its margin past it - the share
     *     of the measure's need it takes off the shortfall, of the people the
     *     city has that year: a school's places of the children or teens
     *     (above the ladder, of the students the city would get and hire), a
     *     station's officers of those its people need (Crime.FULL_OFFICERS_PER_100K),
     *     a prison's cells of the caught's sentences, a line's trips of the
     *     trips on the road; each year discounted as lifeFactor() discounts
     *     the running. A building past the need covers only what the city
     *     grows into; a first one where there is none covers everybody its
     *     need comes from.
     *   - WHAT EACH OF THEM PAYS THE CITY (paid()): a month of its recurring
     *     revenue a resident - its taxes on wages, sales, property, business
     *     and industry, its contributions, premiums, fees and fares, and the
     *     rest it takes in every month - less what comes in once (land sold,
     *     the builders' tax, the reserve's crude sold), the lesser of the
     *     month's and the year's.
     *   - LESS WHAT EACH ALREADY COSTS IT (costs(), star P2b-3): a building
     *     helps the city grow only with all the others - the residents a
     *     school lets it keep need its clinics, cemeteries, roads, police,
     *     pensions and debt as well - so what each pays is first what each
     *     already costs: the city's running spend a resident (its spending but
     *     buildings and land), the staffed services on site counted (this
     *     pass's orders too), the measure's own buildings not (the need this
     *     order meets is theirs). What is left is what pays for this one.
     * It pays back where covered x (paid - costs) >= runs; the count is cut
     * to what pays back, and past a building none of which pays back the pass
     * takes the next in the advice's ranking, as it took the next past one
     * the budget could not run, and says so in the inbox, with the figure,
     * only when none is left. THE BUDGET'S LINES (star P2b-4): of the four
     * the budget's totals took in at 0.7.102 it reads the repairs - a running
     * cost, in what each resident costs and in running() since 0.7.70 - and
     * leaves out the arrears paid down, a past month's bill, and the
     * reserve's crude bought and sold, an asset as land is.
     *
     * THE BUDGET IT REPLACED (star N4-6, 0.7.73 to 0.7.103): a staffed
     * building - care, death care, a school, the police, the cells, and a
     * transit line, whose crews the treasury has paid since 0.7.49 - was
     * ordered only within what the year's revenue left after the month's
     * spending and a month of running what is on site. On 0.7.73's playtest
     * without it, a town of 1,768 was given a Bus Network whose crews cost
     * half its revenue, and 22 childcare centres and two of each basic school
     * took it from a surplus to a deficit, its central bank advancing the rest
     * (runs/fixN4-notes.md). P2 took it out and put it back (0.7.101, star
     * P2-3): without it a village's first school, paid from its founding
     * cash, ran wages no debt limit sees before the order, and three of the
     * eight auto-built seeds stood still for a thousand months or more
     * (runs/fixP2-notes.md).
     */

    /** A building the treasury runs: care, death care, a school, the police, the cells - and a transit line, whose crews the treasury pays (0.7.49). The budget held each until 0.7.104; since then the payback holds those that are not essential services. */
    public static boolean staffedBuilding(BuildingsTemplate t) {
        return t != null && (t.getCare() != CareType.NONE || t.getTeaches() != EducationType.NONE
                || t.getSafety() != SafetyType.NONE || t.getTransitCapacity() > 0);
    }

    /**
     * An essential work (HW1): utilities, streets, highways, care of every
     * kind, death care and plots, all schools, police and cells. Ordered for
     * warranted demand within the money, ground and debt settings; never
     * held by its own payback. This extends P2b's care-and-utilities floor.
     */
    public static boolean essential(BuildAdvice.Measure m) {
        switch (m.kind()) {
            case POWER: case WATER: case ROADS: case HIGHWAYS: case CARE: case DEATH: case PLOTS: case GRID:
            case SCHOOL: case POLICE: case CELLS: return true;
            default: return false;
        }
    }

    /** Whether a staffed non-essential work must pay back; the essential floor takes precedence (HW1). */
    public static boolean paysBackFirst(BuildAdvice.Measure m, BuildingsTemplate t) {
        return staffedBuilding(t) && !essential(m);
    }

    /**
     * What a resident pays the city a month (0.7.104, star P2b-3): the
     * city's recurring revenue - its taxes on wages, sales, property,
     * business and industry, its contributions and premiums, its fees and
     * fares, what its utilities sell, its central bank's profit and its
     * fund's transfer (NationalAccounts.getTotalRevenue()) - less what comes
     * in once: the land it sold, the builders' sales and profit tax, which
     * follow the building, much of it the city's own (left out of the
     * budget's revenue since 0.7.73, star N4-2), and the reserve's crude
     * sold, an asset sold as land is (star P2b-4); over the city's people, 0
     * with nobody.
     */
    public static double monthPaid(Game game) {
        double people = game.getPopulationManager().getPopulation();
        if (!(people > 0)) return 0;
        NationalAccounts n = game.getEconomyManager().getNationalAccounts();
        Sector.Statement builders = game.getSectors().construction().statement();
        double paid = n.getTotalRevenue() - Math.max(0, n.getLandSales()) - Math.max(0, builders.salesTax)
                - Math.max(0, builders.profitTax) - Math.max(0, n.getReserveCrudeSold());
        return Math.max(0, paid) / people;
    }

    /**
     * What a resident pays the city a month, as the payback reads it
     * (0.7.104): the lesser of this month's (monthPaid()) and its average
     * over the last PAID_MONTHS passes, so a month that swells - a batch of
     * mortgages insured, a central bank's remittance - is read at the year's,
     * and a month that falls as it falls (the budget's rule for its revenue,
     * star N4-2). Before a pass has recorded one, the month's.
     */
    public double paid(Game game) {
        double now = monthPaid(game);
        if (paidMonths.isEmpty()) return now;
        double sum = 0;
        for (double r : paidMonths) sum += r;
        return Math.min(now, sum / paidMonths.size());
    }

    /**
     * What each resident already costs the city a month (0.7.104, star
     * P2b-3 - A BUILDING THAT HELPS THE CITY GROW ONLY WITH OTHERS): its
     * running spend - all it spends but buildings and land, and but the
     * arrears it paid down, a past month's bill, and the reserve's crude it
     * bought, an asset (star P2b-4) - and a month of running the staffed
     * services on site but the measure's own (they will run once they open),
     * this pass's orders among them, less what the measure's own buildings
     * standing cost to run (running(): the need this order meets is theirs to
     * share, not a cost the residents it covers bring), over the city's
     * people; 0 with nobody.
     */
    public double costs(Game game, BuildAdvice.Measure m) {
        double people = game.getPopulationManager().getPopulation();
        if (!(people > 0)) return 0;
        NationalAccounts na = game.getEconomyManager().getNationalAccounts();
        double spend = na.getTotalExpenses() - na.getCapitalSpending() - na.getLandPurchases() - na.getArrearsPaid()
                - na.getReserveCrudeBought();
        BuildingManager bm = game.getBuildingManager();
        long[] site = bm.getUnderConstructionById();
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (!inRemit(t)) continue;
            int id = t.getId();
            if (ownMeasure(m, t) && game.foundedUnfitted())
                // R2c-P, REV-R2c-P-1: the spend holds the licence the city's utilities paid, not the one-more fee running() adds.
                spend -= bm.getQuantity(id) * (standingRunning(game, t) - BuildAdvice.licenceOf(game, NewUnit.standing(t))) + LicenceFees.publicBillOf(game, bm.getStack(t));
            else if (ownMeasure(m, t)) spend -= bm.getQuantity(id) * standingRunning(game, t);
            else if (id < site.length && site[id] > 0 && staffedBuilding(t)) spend += site[id] * running(game, t);
        }
        return spend / people;
    }

    /** running() of each building this month, read once (costs() reads every one of the measure's own and every one on site, each weighing): not saved. */
    private final Map<BuildingsTemplate, Double> runningNow = new HashMap<>();
    /** ...of each standing one, at the figures it stands with (QN1; running() reads one new building, NewUnit): not saved. */
    private final Map<BuildingsTemplate, Double> standingNow = new HashMap<>();
    private Game runningGame;
    private int runningMonth = -1;

    /**
     * A month of running one (BuildAdvice.running(), held at nothing), read
     * once a month: its wages, prices and fares are the month's, and what a
     * pass orders goes on site, not into the network a line's fares are read
     * on - so it stands while the month does.
     */
    double running(Game game, BuildingsTemplate t) {
        sameMonth(game);
        return runningNow.computeIfAbsent(t, x -> Math.max(0, BuildAdvice.running(game, x, new LinkedHashMap<>())));
    }

    /** The month the running caches hold: emptied when the game or the month moves. */
    private void sameMonth(Game game) {
        if (game != runningGame || game.getMonth() != runningMonth) {
            runningNow.clear();
            standingNow.clear();
            runningGame = game;
            runningMonth = game.getMonth();
        }
    }

    /** running() of one already standing (QN1): the figures it stands with, not a new one's (NewUnit.standing()); held with running()'s month. */
    double standingRunning(Game game, BuildingsTemplate t) {
        sameMonth(game);
        return standingNow.computeIfAbsent(t, x -> Math.max(0, BuildAdvice.running(game, NewUnit.standing(x), new LinkedHashMap<>())));
    }

    /** Whether t is one of the measure's own buildings (0.7.104): a road's or a line's, any of the Infrastructure category's roads and lines; otherwise those that serve it. */
    static boolean ownMeasure(BuildAdvice.Measure m, BuildingsTemplate t) {
        return BuildAdvice.roadKind(m) ? t.getCategory() == BuildingType.INFRASTRUCTURE : m.serves(t);
    }

    /**
     * A measure's need and its shortfall, in its own unit, with these
     * buildings standing as well, at `at`'s demand (0.7.104): {need, short}.
     * The need is what the measure's people ask of it (supplyDemand()'s
     * demand: the children or teens, the students the city would get and
     * hire, the officers its people need, the caught's sentences in cells)
     * and the shortfall that less what stands; the roads' need the trips on
     * them and its shortfall the trips over STRAINED of their capacity
     * (BuildAdvice.shortfall()'s line, the unit a road's or a line's unit()
     * is in).
     */
    static double[] need(Game game, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> added, BuildAdvice.Ahead at) {
        if (m.kind() == BuildAdvice.Kind.ROADS) {
            // The streets' (FR7): their load, and what is past STRAINED of their capacity - the whole road's with no highway standing.
            InfrastructureManager r = BuildAdvice.roads(game, added, at.scale());
            return new double[] { r.getStreetLoad(), r.getStreetLoad() - InfrastructureManager.STRAINED * r.getStreetCapacity() };
        }
        if (m.kind() == BuildAdvice.Kind.HIGHWAYS) {
            // The through need's (FR7): the through trips, and those with no highway to take them.
            InfrastructureManager r = BuildAdvice.roads(game, added, at.scale());
            return new double[] { r.getThroughLoad(), r.getThroughOverflow() };
        }
        double[] sd = BuildAdvice.supplyDemand(game, m, added, at);
        return new double[] { sd[1], sd[1] - sd[0] };
    }

    /**
     * The residents an order covers, a month on average over its life
     * (0.7.104, star P2b-2): each of its LIFE_YEARS years read at its middle
     * month as the advice reads what an order serves (servedOverLife()) -
     * from its opening, `p`'s months less the horizon (BusinessInvestment.leadFor()), the demand today's times
     * the city's own trend (lifeTrend(), star P2-2) with p's margin past it -
     * as the share of the measure's need it takes off the shortfall (need():
     * the shortfall with what stands and is on site less the shortfall with
     * the order too, both held at nothing, over the need), times the city's
     * people that year (today's times the same trend); each year weighted by
     * its twelve months discounted as lifeFactor() discounts the running.
     */
    public static double coveredOverLife(Game game, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site,
                                         Map<BuildingsTemplate, Long> order, BuildAdvice.Ahead p) {
        double people = game.getPopulationManager().getPopulation();
        if (!(people > 0)) return 0;
        Map<BuildingsTemplate, Long> with = BuildAdvice.plus(site, order);
        double opens = BusinessInvestment.leadFor(p.months());
        double i = BuildAdvice.lifeRate(game) / 12;
        double covered = 0, weights = 0;
        for (int y = 0; y < BuildAdvice.LIFE_YEARS; y++) {
            double w = 0;
            for (int j = 12 * y + 1; j <= 12 * y + 12; j++) w += i > 0 ? Math.pow(1 + i, -j) : 1;
            double months = opens + 12 * y + 6;
            double trend = BuildAdvice.lifeTrend(game, months);
            BuildAdvice.Ahead at = new BuildAdvice.Ahead(months, trend, p.slack());
            double[] before = need(game, m, site, at), after = need(game, m, with, at);
            double taken = Math.max(0, before[1]) - Math.max(0, after[1]);
            if (before[0] > 0 && taken > 0) covered += w * Math.min(1, taken / before[0]) * people * trend;
            weights += w;
        }
        return weights > 0 ? covered / weights : 0;
    }

    /**
     * An order's payback (0.7.104), a month on average over its life at
     * today's prices: what it costs to run (runs: running() for each), the
     * residents it covers (coveredOverLife()), what each pays the city
     * (paid()) and what each already costs it (costs()). It pays back where
     * what they pay past what they cost, plus prevented output loss, covers its running.
     */
    public record Payback(double runs, double covered, double paid, double costs, double prevented) {
        public Payback(double runs, double covered, double paid, double costs) { this(runs, covered, paid, costs, 0); }
        /** What the residents it covers pay the city a month past what they already cost it. */
        public double net() { return covered * (paid - costs) + prevented; }
        /** Whether it pays back: net() at least runs. */
        public boolean paysBack() { return runs <= 0 || net() >= runs; }
        /** net() over runs, nothing under nothing: 1 or more pays back. */
        public double share() { return runs > 0 ? Math.max(0, net()) / runs : Double.POSITIVE_INFINITY; }
    }

    /** n of a suggestion's building, weighed for its payback at the demand its count is sized to (its ahead()). */
    public Payback payback(Game game, BuildAdvice.Measure m, BuildAdvice.Suggestion s, long n) {
        BuildingsTemplate t = s.template();
        double runs = n * running(game, t);
        double covered = coveredOverLife(game, m, BuildAdvice.onSite(game, m),
                BuildAdvice.plus(new LinkedHashMap<>(), t, n), s.ahead());
        WorksValue.Value value = WorksValue.of(game, m, BuildAdvice.onSite(game, m), t, n,
                game.getLandManager().getAvailableSqFt());
        return new Payback(runs, covered, paid(game), costs(game, m), value.avoided() / BuildAdvice.lifeFactor(game));
    }

    /** The last pass, a step a measure (not saved: a harness reads it the month it is made). */
    public List<Step> steps() { return Collections.unmodifiableList(steps); }

    /** The island links the last pass ordered or held (AL1), a LinkStep each; empty where nothing is short of ground or nothing is unlinked. */
    public List<LinkStep> linkSteps() { return Collections.unmodifiableList(linkSteps); }

    /** Whether the last pass met an order short of ground (AL1): what sets the island links going. */
    public boolean groundShort() { return groundShort; }

    /** Fixed first-completion dates for pending service, saved across reloads (HW1). */
    private final Map<String, Double> pendingUntil = new LinkedHashMap<>();

    /** Pending capacity stops covering an operating shortage after its original quote expires. */
    public Map<BuildingsTemplate, Long> pendingCapacity(Game game, BuildAdvice.Measure m) {
        Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(game, m);
        Double due = pendingUntil.get(m.label());
        boolean shortAhead = !BuildAdvice.maintained(game, m, Map.of(), BuildAdvice.opening(game, 0, slack));
        // HW1: past its deadline a site that has not covered the shortage counts nothing. Not power's (PW3): its planner reads each
        // plant on site at its revised opening (WorksValue.openBy(), the builders' queue), so a late plant counts from when it will
        // open and a candidate opening sooner is still ordered; dropped whole, every late plant was ordered again, each order
        // crowding the builders and slipping the next deadline (seed 1: 19 coal plants in the 1960s, the firm supply 6 times the peak).
        // Nor the grid's (ASH1): its site is many small units opening in turn; dropped whole, every unit still on site was ordered again
        // (TownGridCheck 2: 27 units, 145 MW against a 45.6 MW peak).
        if (shortAhead && due != null && game.getMonth() > due && m.kind() != BuildAdvice.Kind.POWER && m.kind() != BuildAdvice.Kind.GRID) return Map.of();
        // A slow site cannot cover service that faster work can deliver sooner. Power's planner reads each plant on site from its
        // own opening at each candidate's (PW3, WorksValue.openBy()), so a slow power site is kept: dropped whole, a second coal plant
        // would be ordered against the shortfall the first already meets at its opening.
        if (essential(m) && m.kind() != BuildAdvice.Kind.POWER && BuildAdvice.units(site) > 0) {
            double first = BuildAdvice.firstCompletion(game, m, site);
            for (BuildingsTemplate t : game.getBuildingManager().getKnownTemplates()) {
                if (!m.serves(t) || !(BuildAdvice.built(game, m, t) > 0)) continue;
                if (t.isHydro() && game.hydroSlotsFree(t) < 1) continue;
                if (!game.hasCoolingFor(t)) continue;
                double lead = game.quoteBuild(t, 1).months;
                if (Double.isFinite(lead) && Math.ceil(lead) < first
                        && !BuildAdvice.maintained(game, m, Map.of(), BuildAdvice.opening(game, lead, slack))) {
                    // The grid's (ASH1): a 100 MW Substation on site still yields to Distribution Substations that open sooner (Ashbourne
                    // waited 40 months on one, finding 2), while more units of the faster kind would only crowd the same crews: the site's
                    // units of the faster template count, those of the others nothing.
                    if (m.kind() != BuildAdvice.Kind.GRID) return Map.of();
                    Map<BuildingsTemplate, Long> faster = new LinkedHashMap<>();
                    Long own = site.get(t);
                    if (own != null && own > 0) faster.put(t, own);
                    return faster;
                }
            }
        }
        return site;
    }

    /**
     * The months until a measure's pending first completion is due (HW1's saved promise), from this month; NaN with none.
     * Power's planner (PW3) reads it: a candidate opening before the promise counts the site only from each plant's opening
     * (WorksValue.openBy(), PW1-P's second gap); one opening after it counts the site whole while the promise stands, as
     * pendingCapacity() does, since each order shares the builders and puts back what is on site: read from its opening, the
     * site that order slows would order again the next month, and the next. NaN too once the promise has expired (past its
     * deadline, as pendingCapacity() reads it): every candidate then reads the site by each plant's revised opening.
     */
    public double promisedMonths(Game game, BuildAdvice.Measure m) {
        Double due = pendingUntil.get(m.label());
        return due == null || game.getMonth() > due ? Double.NaN : due - game.getMonth();
    }

    private void rememberPending(Game game, BuildAdvice.Measure m, boolean newOrder) {
        if (!essential(m)) return;
        Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(game, m);
        if (BuildAdvice.units(site) == 0) {
            pendingUntil.remove(m.label());
            return;
        }
        Double due = pendingUntil.get(m.label());
        if (due != null && !newOrder) return;
        double lead = BuildAdvice.firstCompletion(game, m, site);
        double quoted = game.getMonth() + (Double.isFinite(lead) ? Math.max(1, lead) : 0);
        // A faster new work brings the first completion forward. Another order
        // cannot postpone an existing promise while that promise is still live.
        pendingUntil.put(m.label(), due != null && game.getMonth() <= due ? Math.min(due, quoted) : quoted);
    }

    /**
     * The month's pass (see the header): nothing while it is off. Called by
     * Game.nextMonth() first; a harness may call it on a city between presses.
     */
    public void pass(Game game) {
        if (!on) return;
        held.clear();
        paybackHolds.clear();
        fundingHolds.clear();
        crewHolds.clear();
        bought.clear();
        asked.clear();
        steps.clear();
        powerValues.clear();
        linkSteps.clear();
        groundShort = false;
        overSaid = false;
        lastPass = game.getMonth();
        remember(game);
        // The player's setting at work, not a decision (the rollover's rule).
        game.getDecisions().hold();
        int ordersBefore = getOrders();
        FundingHold protection = null;
        try {
          // The site's completion schedule and draws held for a planning round (AP1): refresh after its orders move the queue.
          try (WorksValue.Scope works = WorksValue.hold(game)) {
            List<CityNeeds.Need> all = CityNeeds.measure(game, CityNeeds.PLAIN);
            List<BuildAdvice.Measure> kept = remit(game, all);
            for (BuildAdvice.Measure m : kept) rememberPending(game, m, false);
            // The wires' promises past their month, kept already by the wires standing, or with no wires left on site, keep nothing
            // (REV-PW9-G 3; its second look: a promise kept went on keeping the next unit on site, which no plant had relied on).
            wiresDue.headMap((double) game.getMonth(), false).clear();
            double carrying = carryWith(game, Map.of());
            wiresDue.values().removeIf(kw -> kw <= carrying + CARRY_EPS);
            if (BuildAdvice.units(BuildAdvice.onSite(game, GRID)) == 0) wiresDue.clear();
            // Invalid asks are withdrawn first. Lower-priority asks can release cash for an unfunded current shortage.
            for (OpenAsk a : new ArrayList<>(asks)) {
                BuildAdvice.Measure measure = kept.stream().filter(m -> askFor(m) == a).findFirst().orElse(null);
                if (measure == null || cardFor(game, all, measure, a) == null)
                    reoffer(game, all, kept, a);
            }
            releaseLowerAsks(game, all, kept);
            for (BuildAdvice.Measure m : kept) {
                protection = orderKeptMeasure(game, all, kept, m, protection);
            }
          }
          finishPass(game, protection, getOrders() != ordersBefore);
        } finally {
            game.getDecisions().release();
        }
    }

    /** The pass's existing proceeds-release rule, also needed when a later queue warrants an earlier shortage. */
    private void releaseLowerAsks(Game game, List<CityNeeds.Need> all, List<BuildAdvice.Measure> kept) {
        BuildAdvice.Measure unfunded = null;
        boolean heldProceeds = asks.stream().anyMatch(a -> held(game, a) > 0);
        if (heldProceeds) for (BuildAdvice.Measure m : kept) {
            if (priority(game, m).order() != 0) continue;
            OpenAsk own = askFor(m);
            BuildAdvice.Suggestion needed = own == null
                    ? BuildAdvice.suggestFor(game, rowFor(all, m), m, game.getCash(),
                            game.getLandManager().getAvailableSqFt())
                    : cardFor(game, all, m, own);
            if (needed == null) continue;
            double first = firstCost(game, m);
            double cost = Math.max(first, needed.price());
            if (own != null) {
                long n = Math.max(1, Math.min(own.count, needed.count()));
                Ground ground = needed.paving() ? Ground.NONE : groundFor(game, needed.template(), n);
                if (ground == null) continue;
                cost = total(game, needed, n) + ground.cash();
            }
            if (Double.isFinite(first) && !canPay(game, cost, own)) {
                unfunded = m;
                break;
            }
        }
        if (unfunded != null) for (int i = kept.indexOf(unfunded) + 1; i < kept.size(); i++) {
            OpenAsk a = askFor(kept.get(i));
            if (a != null && held(game, a) > 0)
                withdrawAsk(a, "Cash is needed for " + unfunded.label() + ", which currently lacks service.",
                        game.getDecisions());
        }
    }

    /** Cash reserved for an unfunded current shortage during this pass; no new saved state. */
    private record FundingHold(BuildAdvice.Measure work, Cut cut) { }

    /** The pass's existing order/ask and funding protection, shared by its first round and a changed first-work warrant. */
    private FundingHold orderKeptMeasure(Game game, List<CityNeeds.Need> all, List<BuildAdvice.Measure> kept,
            BuildAdvice.Measure m, FundingHold protection) {
        Priority need = priority(game, m);
        if (protection != null) {
            BuildAdvice.Suggestion expansion = BuildAdvice.suggestFor(game, rowFor(all, m), m, game.getCash(),
                    game.getLandManager().getAvailableSqFt());
            if (expansion != null || askFor(m) != null) {
                steps.add(new Step(m, Outcome.HELD, null, 0, 0, protection.cut(), 0, 0));
                fundingHolds.put(m.label(), protection.work().label());
                held.add(MoneyText.text(m.label() + ": cash and borrowing room are kept for " + protection.work().label()
                        + ", which currently lacks service."));
                return protection;
            }
        }
        OpenAsk a = askFor(m);
        if (a != null) reoffer(game, all, kept, a);
        if (askFor(m) == null) step(game, all, kept, m);
        Step result = steps.isEmpty() ? null : steps.get(steps.size() - 1);
        if (protection == null && need.order() == 0 && result != null && result.measure().equals(m)
                && (result.outcome() == Outcome.HELD || result.ordered() < result.wanted())
                && (result.cut() == Cut.CASH || result.cut() == Cut.DEBT))
            return new FundingHold(m, result.cut());
        return protection;
    }

    /** Only an unhandled AHEAD decision may be reweighed; an order or an explained hold keeps its place. */
    private boolean unhandledAhead(BuildAdvice.Measure m) {
        boolean found = false;
        for (Step s : steps) if (s.measure().equals(m)) {
            if (s.outcome() != Outcome.AHEAD) return false;
            found = true;
        }
        return found;
    }

    /**
     * A later order can lengthen an earlier work's quoted opening and warrant it (SW3, Police m463).
     * Reweigh each unresolved AHEAD at most once, using the current queue and the same funding/order rules.
     */
    private void finishPass(Game game, FundingHold protection, boolean changed) {
        java.util.Set<BuildAdvice.Measure> reconsidered = new java.util.HashSet<>();
        boolean linkTried = false;
        while (true) {
            // The owned ground's unlinked landmass (AL1): at most the same one link attempt as the original pass.
            if (groundShort && !linkTried) {
                try (WorksValue.Scope reads = WorksValue.hold(game)) { link(game); }
                linkTried = true;
                changed |= !linkSteps.isEmpty();
            }
            if (!changed) return;
            // The original round's scope is closed: decisions below read the sites it actually committed.
            try (WorksValue.Scope reads = WorksValue.hold(game)) {
                List<CityNeeds.Need> all = CityNeeds.measure(game, CityNeeds.PLAIN);
                List<BuildAdvice.Measure> kept = remit(game, all);
                BuildAdvice.Measure next = null;
                for (BuildAdvice.Measure m : kept) {
                    if (reconsidered.contains(m) || !unhandledAhead(m)
                            || BuildAdvice.units(BuildAdvice.onSite(game, m)) > 0 || atTarget(game, m)) continue;
                    next = m;
                    break;
                }
                if (next == null) return;
                releaseLowerAsks(game, all, kept);
                BuildAdvice.Measure m = next;
                reconsidered.add(m);
                steps.removeIf(s -> s.measure().equals(m) && s.outcome() == Outcome.AHEAD);
                protection = orderKeptMeasure(game, all, kept, m, protection);
            }
        }
    }

    /* ----- THE WIRES WITH THE POWER (PW9-G, 2026-11-28) -----
       A utility builds no more generation than its wires can carry. A plant ordered for the load at its date (its
       suggestion's ahead(): the plants standing and on site that open by then short of it) whose wires are short of that
       load there first orders the wires, through the grid's own step and every gate it has - the builders, a protected
       completion, the ground and the money - sized at the plant's date and demand; then no more of the plant is ordered
       than the wires will carry: the plants' served share held to the wires', each measure's own figure
       (BuildAdvice.supplyDemand(): the plants against the year's peak hour, the wires against the peak block of their
       season), the last whole unit past it allowed. It is held so at every month the plant stands from its commissioning
       (its quote) to its date, each month's own load (BuildAdvice.powerAheadAt()): read at the date alone, wires that
       opened between the two were counted, and the plant stood behind wires short of the months before (REV-PW9-G 2). The
       months run from the count's own commissioning however long before its date, and the count read is the one placed,
       after the builders, the payback, the ground and the money have cut it (wiresFinal()): read from a year before the
       date at most, and for the count before those cuts, a smaller order opened before the months read (REV-PW9-G's
       second look). The wires are counted as the plants are, by the units their site opens by each month, with the plant's
       own points on the same crews (WorksValue.openByAfter()), and a site being cancelled not at all (REV-PW9-G 7): counted
       whole, a unit the builders would open months after the plant carried it, and read before the plant, each plant
       slowed the wires it was matched to (PowerWiresCheck 3, a town of two depots: 30 small steam opened six months
       before their wires). An order the plants on site already serve a month's load for (the spread's cheaper power)
       needs no wires that month: the wires carry the same load whichever plant runs. A funded ask's order is cut so too
       when it is placed (reoffer(), REV-PW9-G 1). Once ordered, the carry a plant relied on in each month it stands keeps
       its month (wiresDue: a month and the kW the wires must carry by then): no later order of power's own may leave the
       wires short of it by then (crewLimit(), REV-PW9-G 3), as an interconnection's in-service milestone is coupled to the
       generator's commercial operation (FERC Order 2003-A; the large generator interconnection agreement's 5.9.1), and a
       carry the standing wires already give is discharged. The town's other works never wait for a generator: an order of
       theirs that leaves the wires short of it is placed, and the month moves with the wires (redateWires()), the
       generation matched to them waiting for them.
       WHY: REV-PW9 P1-b. The modern-equipment city stood 31 small steam stations, 21 MW offered, behind the founding
       10 MW while their Substation waited on the College's protected completion: native dispatch m127 generated
       7.2 GWh against 9.9 GWh asked, the steam nothing. On 0.9.218 (ASH1's 5 MW units) the same city ordered a 21 MW
       diesel and 9 steam at pre134-135 behind 15 MW, its wires held 13 passes for the High school, and its July ran
       short by the wires. ----- */

    /** The grid's measure: the wires the plants' power runs on (PW9-G). */
    private static final BuildAdvice.Measure GRID = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);

    /** The service a crew hold names for the wires' promise (wiresDue; crewHolds, the inbox's and the card's words). */
    static final String WIRES_DUE = "the wires Power's plants were ordered with";

    /** While the wires a plant takes with it are stepped (PW9-G): the plant's date and demand, which the grid's suggestion is sized at; null otherwise. Set and cleared inside one step, never saved. */
    private BuildAdvice.Ahead wiresAt;
    /** Whether this power step has stepped its wires already: once a step, whichever plant in the ranking asked (never saved). */
    private boolean wiresStepped;
    /** A harness's door (PowerWiresCheck's before and after): true, no plant waits for its wires and none are ordered with it, as on 0.9.218. Never saved, never set outside a harness. */
    static boolean wiresOffForTest;
    /**
     * The carry the wires pending plants relied on must reach, kW, by month (absolute): each month a placed plant stands
     * with the law binding it and the standing wires short (Wires.relied()), kept from its order until the month passes
     * or the standing wires carry it (REV-PW9-G 3 and its second look), moved with the wires where another order leaves
     * them short of it (redateWires()); a month whose carry an earlier month asks as much of is dropped (staircase()). Saved.
     * WHY (REV-PW9-G's second look): 9b39ee4a0 kept a month alone, against the grid's soonest first unit on site - a plant
     * that relied on two units by then had its second put past it by later power, the first on time; and once the first
     * opened, the same month kept the next unit, which no plant had relied on.
     */
    private final java.util.TreeMap<Double, Double> wiresDue = new java.util.TreeMap<>();

    /** A measure's supply over its demand at p, with these buildings standing as well: infinite where nothing is asked. */
    static double servedAt(Game game, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, BuildAdvice.Ahead p) {
        double[] sd = BuildAdvice.supplyDemand(game, m, site, p);
        return sd[1] > 0 ? sd[0] / sd[1] : Double.POSITIVE_INFINITY;
    }

    /** A measure's pending capacity less the sites the player is cancelling (REV-PW9-G 7): a cancelled site is left a shell and carries nothing. */
    private Map<BuildingsTemplate, Long> building(Game game, BuildAdvice.Measure m) {
        Map<BuildingsTemplate, Long> site = pendingCapacity(game, m);
        ConstructionControl control = game.getBuildingManager().getControl();
        Map<BuildingsTemplate, Long> kept = null;
        for (BuildingsTemplate t : site.keySet()) {
            if (!control.isCancelling(ConstructionControl.keyOf(t))) continue;
            if (kept == null) kept = new LinkedHashMap<>(site);
            kept.remove(t);
        }
        return kept == null ? site : kept;
    }

    /** How many of n of a power suggestion the wires will carry at every month it stands to its date, the wires short of its load ordered first (THE WIRES WITH THE POWER). */
    private long wiresCarry(Game game, List<CityNeeds.Need> all, List<BuildAdvice.Measure> kept, BuildAdvice.Suggestion s, long n) {
        BuildAdvice.Ahead p = s.ahead();
        if (p == null || n < 1 || wiresAt != null || wiresOffForTest) return n;
        Wires w = new Wires(game, s);
        if (!w.bound(n)) return n;
        if (!wiresStepped && w.shortOfWires(n)) {
            wiresStepped = true;
            // The wires at the plant's date and demand: its months, its growth and its slack (the grid reads no power factor).
            wiresAt = new BuildAdvice.Ahead(p.months(), p.k(), p.slack());
            try {
                step(game, all, kept, GRID);
            } finally {
                wiresAt = null;
            }
            w = new Wires(game, s);                       // ...with the wires just ordered on site
        }
        return w.allowedAtMost(n);
    }

    /**
     * One power suggestion's wires, read at each month it would stand (THE WIRES WITH THE POWER): the plants' and the wires'
     * sites read once, each month's figures once. A count's months run from its commissioning, the quote of that many
     * (wait(): the date the plan counts the order from), to the suggestion's date; at each the plants read the plan's load
     * there (BuildAdvice.powerAheadAt(): the month's own peak block, the slack at the date alone) and the wires the same
     * load with no power factor.
     */
    record WireWork(long allowed, long exactCandidates, long dates, long rangeChecks, long excluded) { }

    WireWork wireWork(Game game, BuildAdvice.Suggestion suggestion, long count) {
        Wires w = new Wires(game, suggestion);
        long allowed = w.allowedAtMost(count);
        return new WireWork(allowed, w.exactCandidates, w.dateChecks, w.rangeChecks, w.excluded);
    }

    private final class Wires {
        private final Game game;
        private final BuildAdvice.Suggestion s;
        private final BuildAdvice.Ahead p;
        private final Map<BuildingsTemplate, Long> plants, otherPlants, grid;
        private final Map<ReadAt, Map<BuildingsTemplate, Long>> plantsAt = memo();
        private final Map<Long, Iterable<Double>> dates = memo();
        private final Map<Long, Batch> batches = memo();
        // The unchanged queue is read at the same dates for different counts. Keep a longer window than a batch's quotes.
        private final Map<Double, BuildAdvice.Ahead> powerAt = memo(CARRY_HORIZON);
        private final Map<Double, Map<BuildingsTemplate, Long>> baselineAt = memo(CARRY_HORIZON);
        private final Map<Double, Boolean> exemptAt = memo(CARRY_HORIZON);
        private WorksValue.PowerDates baselineSchedule;
        private long exactCandidates, dateChecks, rangeChecks, excluded;

        private record ReadAt(long count, double month) { }

        /** Bounded memoization only: an evicted date, count or prefix is read again, never omitted. */
        private <K, V> Map<K, V> memo() { return memo(128); }

        private <K, V> Map<K, V> memo(int limit) {
            return new LinkedHashMap<K, V>(128, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<K, V> entry) { return size() > limit; }
            };
        }

        Wires(Game game, BuildAdvice.Suggestion s) {
            this.game = game;
            this.s = s;
            this.p = s.ahead();
            plants = building(game, s.measure());
            otherPlants = new LinkedHashMap<>(plants);
            otherPlants.remove(s.template());
            grid = building(game, GRID);
        }

        /** The new units in this actual batch, with the whole batch sharing the queue. */
        private final class Batch {
            final long count, existing;
            final double ownPoints, points, output;
            final Map<Long, Double> quotes = memo();

            Batch(long count) {
                this.count = count;
                BuildingsStacks stack = game.getBuildingManager().getStack(s.template());
                existing = stack == null ? 0 : Math.max(0, stack.getUnderConstruction());
                Game.BuildQuote q = game.quoteBuildOn(s.template(), count, Landmasses.RULE);
                ownPoints = count * (q.fitout() == null ? (double) s.template().getConstructionPoints() : q.fitout().points());
                points = ownPoints + q.prepPoints + q.worksPoints + q.bridgePoints + q.deepWaterPoints;
                output = game.getBuildingOutputAtEveryPost();
            }

            double unit(long unit) {
                return prefix(existing + unit);
            }

            double prefix(long unit) {
                return quotes.computeIfAbsent(unit, u -> Math.max(game.getBuildingManager().cityOrderUnitMonths(
                        s.template(), count, u, output, points, ownPoints), game.getBuildingManager().abroadUnitFloor(s.template(), u)));
            }

            long openBy(double month) {
                return Math.max(0, combinedOpenBy(month) - existing);
            }

            long oldOpenBy(double month) {
                return Math.min(existing, combinedOpenBy(month));
            }

            long combinedOpenBy(double month) {
                long lo = 0, hi = existing + count;
                while (lo < hi) {
                    long span = hi - lo, mid = lo + span / 2 + span % 2;
                    double lead = prefix(mid);
                    if (Double.isFinite(lead) && lead <= month) lo = mid; else hi = mid - 1;
                }
                return lo;
            }
        }

        Batch batch(long count) { return batches.computeIfAbsent(count, Batch::new); }

        /**
         * The months whose capacity the actual batch can change: an accelerated old prefix as well as new units.
         * WHY (REV-PW9-G's second look): read from a year before the date at most, as the plan's frontier runs, an order cut
         * to fewer (by the wires, the builders or the money) opened before the months read, and stood behind wires short of
         * them unread.
         */
        Iterable<Double> dates(long m) {
            return dates.computeIfAbsent(m, c -> {
                Batch b = batch(Math.max(1, c));
                double lead = b.unit(1);
                BuildingManager bm = game.getBuildingManager();
                for (BuildingsTemplate t : plants.keySet()) {
                    double old = t == s.template() ? b.prefix(1) : Math.max(
                            bm.siteUnitMonthsAfter(t, 1, b.output, s.template(), c, b.points), bm.abroadUnitFloor(t, 1));
                    if (Double.isFinite(old)) lead = Math.min(lead, old);
                }
                long first = (long) Math.ceil(Double.isFinite(lead) ? lead : p.months());
                // Generated power dates fit the int calendar. Stream every month, without allocating the whole window.
                return () -> new java.util.Iterator<Double>() {
                    long month = first;
                    boolean tail = true;
                    public boolean hasNext() { return month < p.months() || tail; }
                    public Double next() {
                        if (month < p.months()) return (double) month++;
                        if (!tail) throw new java.util.NoSuchElementException();
                        tail = false;
                        return p.months();
                    }
                };
            });
        }

        BuildAdvice.Ahead power(double d) {
            return d == p.months() ? p : powerAt.computeIfAbsent(d, month -> BuildAdvice.powerAheadAt(game, month, Integer.MIN_VALUE, 0));
        }

        BuildAdvice.Ahead load(double d) {
            BuildAdvice.Ahead a = power(d);
            return new BuildAdvice.Ahead(a.months(), a.k(), a.slack());
        }

        Map<BuildingsTemplate, Long> at(long n, double d) {
            return plantsAt.computeIfAbsent(new ReadAt(n, d), when -> {
                Map<BuildingsTemplate, Long> projected = new LinkedHashMap<>(
                        WorksValue.openByAfter(game, otherPlants, d, s.template(), n, batch(n).points));
                long old = Math.min(plants.getOrDefault(s.template(), 0L), batch(n).oldOpenBy(d));
                if (old > 0) projected.put(s.template(), old);
                return projected;
            });
        }

        Map<BuildingsTemplate, Long> baseline(double d) {
            if (baselineSchedule == null) baselineSchedule = new WorksValue.PowerDates(game, plants);
            return baselineAt.computeIfAbsent(d, baselineSchedule::openBy);
        }

        Map<BuildingsTemplate, Long> capacity(long n, double d) {
            return BuildAdvice.plus(at(n, d), s.template(), batch(n).openBy(d));
        }

        /** The independent preceding schedule supplies the exemption; an accelerated old unit cannot exempt itself. */
        boolean exempt(double d) {
            return exemptAt.computeIfAbsent(d, month -> !(servedAt(game, s.measure(), baseline(month), power(month)) < 1));
        }

        boolean caused(long n, double d) {
            return BuildAdvice.supplyDemand(game, s.measure(), capacity(n, d), power(d))[0]
                    > BuildAdvice.supplyDemand(game, s.measure(), baseline(d), power(d))[0] + CARRY_EPS;
        }

        /** The grid's units on site open by month d with m of the plant on the crews (none: the queue as it stands). */
        Map<BuildingsTemplate, Long> openWith(long m, double d) {
            double work = m < 1 ? 0 : batch(m).points;
            return WorksValue.openByAfter(game, grid, d, s.template(), m, work);
        }

        /** The wires' served share at month d with m of the plant on the crews (none: the queue as it stands). */
        double wires(long m, double d) { return carried(openWith(m, d), d); }

        /** The wires' carry and the load asked of them at month d, kW, with these units open: at the date, the grid's plan (supplyDemand()); before it, the month's own season, as the plants read the month's own peak block (BuildAdvice.gridInMonth()). */
        double[] pair(Map<BuildingsTemplate, Long> open, double d) {
            return d == p.months() ? BuildAdvice.supplyDemand(game, GRID, open, load(d)) : BuildAdvice.gridInMonth(game, open, load(d));
        }

        /** The wires' served share at month d with these units open (pair()). */
        double carried(Map<BuildingsTemplate, Long> open, double d) {
            double[] sd = pair(open, d);
            return sd[1] > 0 ? sd[0] / sd[1] : Double.POSITIVE_INFINITY;
        }

        /** Whether the law binds n at any month: the plants on site short of one. */
        boolean bound(long n) {
            for (double d : dates(n)) if (!exempt(d) && caused(n, d)) return true;
            return false;
        }

        /** Whether the wires on site fall short at a month the law binds n: the cue to order them with it. */
        boolean shortOfWires(long n) {
            for (double d : dates(n)) if (!exempt(d) && caused(n, d) && wires(n, d) < 1) return true;
            return false;
        }

        /**
         * Whether the actual commissioned units of m fit each month's carry. The last whole unit reaching the wires' share
         * is allowed; all old and new capacity and the wires read the same full batch on the crews.
         */
        double firstFailure(long m, double previous) {
            exactCandidates++;
            // A previous witness is useful again only if this complete batch still includes its date.
            boolean reread = previous == p.months() || Double.isFinite(previous) && batch(m).unit(1) <= previous;
            if (reread && failsAt(m, previous)) return previous;
            for (double d : dates(m)) {
                if ((!reread || d != previous) && failsAt(m, d)) return d;
            }
            return Double.NaN;
        }

        private boolean failsAt(long m, double d) {
            dateChecks++;
            if (exempt(d) || !caused(m, d)) return false;
            double carried = wires(m, d);
            if (!(carried < 1)) return false;
            Map<BuildingsTemplate, Long> before = capacity(m, d);
            long units = before.getOrDefault(s.template(), 0L);
            if (units > baseline(d).getOrDefault(s.template(), 0L)) {
                before = new LinkedHashMap<>(before);
                if (units == 1) before.remove(s.template()); else before.put(s.template(), units - 1);
            }
            return !(servedAt(game, s.measure(), before, power(d)) < carried);
        }

        /** A suffix proved to fail at the terminal date, which dates() reads for every quantity. */
        private long withoutCertainFailures(long count) {
            BuildingsTemplate t = s.template();
            double date = p.months(), months = Math.floor(date) - 1;
            if (count < 2 || !(months > 0) || !Double.isFinite(date) || !plants.isEmpty() || !grid.isEmpty()
                    || s.measure().kind() != BuildAdvice.Kind.POWER || t.getCategory() != BuildingType.ELECTRICITY
                    || t.isWind() || t.isSolar() || t.hasRecipeChoice() || !t.getEquipment().isEmpty()
                    || !game.getLandManager().isFlatOnly() || Game.groundUse(t) != LandManager.Use.BUILDING) return count;
            BuildingManager bm = game.getBuildingManager();
            double others = bm.ordinaryNewSiteOtherWeight(t);
            Batch batch = batch(count);
            if (!(others >= 0) || !Double.isFinite(others) || !(batch.output > 0) || !Double.isFinite(batch.output)
                    || batch.existing != 0 || batch.ownPoints != batch.points || !(batch.points > 0)
                    || batch.points >= 0x1.0p52 || exempt(date)) return count;
            double reach = carried(Map.of(), date);
            if (!(reach >= 0 && reach < 1)) return count;
            double[] base = BuildAdvice.supplyDemand(game, s.measure(), Map.of(), p);
            NewUnit unit = NewUnit.of(game, t, 1);
            double fill = BuildAdvice.staffing(StackCrew.staged(game, unit, 0, 1), game.getPopulationManager().getJobFillRate());
            double firm = unit.getProduction1() * BuildAdvice.firmFill(t, fill);
            double draw = unit.drawIn(game, date) * PowerDispatch.PLAN_PEAK_HOUR * p.powerFactor();
            if (!(base[0] >= 0) || !(base[1] > 0) || !(firm > 0) || !(draw >= 0)) return count;
            // There are no other pending plants or wires. This plant adds fixed firm kW and draw per unit,
            // and leaves the standing wind/solar credit alone. If its slope exceeds the wire share, after
            // k units even removing one cannot fit. Use strict margins for the comparisons in failsAt().
            double paddedReach = reach + 1e-9, lowFirm = firm * (1 - 1e-12);
            double slope = lowFirm - paddedReach * draw * (1 + 1e-12);
            if (!(slope > 0)) return count;
            double deficit = paddedReach * base[1] * (1 + 1e-12) - base[0] * (1 - 1e-12);
            double first = 2 + Math.ceil(Math.max(Math.max(0, deficit / slope), (CARRY_EPS + base[0] * 1e-12) / lowFirm));
            if (!(first <= count)) return count;
            long prefix = (long) first;
            double points = t.getConstructionPoints() * (double) prefix;
            // With no special queue rule, capping other sites can only increase the proportional share.
            // Until this prefix finishes, at least n-prefix+1 equal units still set the site's monthly cap.
            // Both lower bounds on pace rise with n, so this certificate alone supports bisection.
            java.util.function.LongPredicate mayStillFit = n -> {
                rangeChecks++;
                double mine = BuildingManager.weightOf(t, n);
                double pace = batch.output * (mine / (others + mine));
                double crewMonths = points / pace;
                double capMonths = (double) prefix * t.buildMonths() / (n - prefix + 1);
                return !(crewMonths < months * (1 - 1e-9) && capMonths < months * (1 - 1e-9));
            };
            if (mayStillFit.test(count)) return count;
            return Math.max(prefix - 1, Game.largestMonotoneSlice(prefix, count - 1, mayStillFit));
        }

        long allowedAtMost(long count) {
            // This countdown quotes one unchanged city. The grid order, if any, was placed before this Wires was made.
            try (var fitted = NewUnit.hold(game)) {
                if (count <= 0) return 0;
                double failed = firstFailure(count, Double.NaN);
                if (Double.isNaN(failed)) return count;
                long upper = withoutCertainFailures(count - 1);
                excluded += count - 1 - upper;
                for (long n = upper; n > 0; n--) {
                    failed = firstFailure(n, failed);
                    if (Double.isNaN(failed)) return n;
                }
                return 0;
            }
        }

        /**
         * What n of the plant relies on the wires on site for: at each month it stands that the law binds it and the
         * standing wires fall short, the carry, kW, the wires must have then - what the units open by then with n on the
         * crews carry, no more than the load asked of them, nor than the plants' share of it (the plants on site and n).
         */
        java.util.NavigableMap<Double, Double> relied(long n) {
            java.util.TreeMap<Double, Double> r = new java.util.TreeMap<>();
            if (BuildAdvice.units(grid) == 0 || n < 1) return r;
            for (double d : dates(n)) {
                if (exempt(d) || !caused(n, d)) continue;
                double[] standing = pair(Map.of(), d);
                if (!(standing[0] < standing[1])) continue;
                double[] read = pair(openWith(n, d), d);
                double plantsShare = servedAt(game, s.measure(), capacity(n, d), power(d));
                double kw = Math.min(read[0], read[1] * Math.min(1, plantsShare));
                if (kw > standing[0] + CARRY_EPS) r.put(d, kw);
            }
            return r;
        }
    }

    /** A carry's tolerance, kW: the wires' carry is whole units of hundreds of kW, so a thousandth of one is never a unit. */
    private static final double CARRY_EPS = 1e-3;

    /** The months the wires' promises are read to at most (monthsToCarry()): a carry the site does not reach in a century it never reaches. */
    private static final int CARRY_HORIZON = 1200;

    /** What n of a suggestion about to be placed relies on the wires on site for (Wires.relied()): months from now, each with its carry, kW; empty where it is not power's or the law does not bind it. */
    private java.util.NavigableMap<Double, Double> wiresReliedFor(Game game, BuildAdvice.Suggestion s, long n) {
        if (s.measure().kind() != BuildAdvice.Kind.POWER || s.ahead() == null || n < 1 || wiresAt != null || wiresOffForTest)
            return java.util.Collections.emptyNavigableMap();
        return new Wires(game, s).relied(n);
    }

    /**
     * Keeps the carry a placed plant relied on (REV-PW9-G 3 and its second look): each month, from now, where the queue with
     * the plant now on the crews reads the wires carrying it by then. A promise the queue already reads broken is none: that
     * plant was allowed by the wires' share, its predecessors short of it, not by their opening.
     * WHY (PowerWiresCheck 3(b)): a town whose two depots read the first unit thousands of months out recorded dues 260 to
     * 5,324 months on, and the guard then held every plant order that slowed the unit, leaving the plants short of the
     * carry the standing wires already had (13,628 of 15,000 kW).
     */
    private void promiseWires(Game game, java.util.NavigableMap<Double, Double> relied) {
        for (Map.Entry<Double, Double> e : relied.entrySet())
            if (carryBy(game, e.getKey(), null, 0, 0) >= e.getValue() - CARRY_EPS)
                wiresDue.merge(game.getMonth() + e.getKey(), e.getValue(), Math::max);
        staircase();
    }

    /** The promises as a staircase: a month whose carry an earlier month already asks as much of is kept by it (the wires' carry only grows as their units open), and dropped. */
    private void staircase() {
        double most = Double.NEGATIVE_INFINITY;
        for (java.util.Iterator<Double> it = wiresDue.values().iterator(); it.hasNext(); ) {
            double kw = it.next();
            if (kw <= most + CARRY_EPS) it.remove(); else most = kw;
        }
    }

    /** The grid's carry, kW, with these of its units open as well as those standing (Substations.carryKw(), as the grid's plan counts it). */
    private static double carryWith(Game game, Map<BuildingsTemplate, Long> open) {
        BuildingManager bm = game.getBuildingManager();
        long sub = bm.getQuantity(Substations.ID), dist = bm.getQuantity(Substations.DISTRIBUTION_ID);
        for (Map.Entry<BuildingsTemplate, Long> e : open.entrySet()) {
            if (e.getKey().getId() == Substations.ID) sub += e.getValue();
            if (e.getKey().getId() == Substations.DISTRIBUTION_ID) dist += e.getValue();
        }
        return Substations.carryKw(game.getServicesManager().getUtilitiesHandler().getFoundingGridKw(), sub, dist);
    }

    /**
     * The grid's carry, kW, `months` from now: the units standing and those on site open by then, as the frontier reads them
     * (WorksValue.openByAfter(): the crews' quote, never before the foreign crews' part, a rushed site as it opens), with
     * `count` of `additional` and its `points` on the crews as well.
     */
    private double carryBy(Game game, double months, BuildingsTemplate additional, long count, double points) {
        return carryWith(game, WorksValue.openByAfter(game, building(game, GRID), months, additional, count, points));
    }

    /** The whole months from now by which the grid carries `kw` (carryBy()); infinite where the wires on site never reach it. */
    private double monthsToCarry(Game game, double kw, BuildingsTemplate additional, long count, double points) {
        if (carryBy(game, 0, additional, count, points) >= kw - CARRY_EPS) return 0;
        if (carryWith(game, building(game, GRID)) < kw - CARRY_EPS) return Double.POSITIVE_INFINITY;
        int lo = 0, hi = 1;                               // short of it by lo, not by hi
        while (carryBy(game, hi, additional, count, points) < kw - CARRY_EPS) {
            lo = hi;
            hi *= 2;
            if (lo >= CARRY_HORIZON) return Double.POSITIVE_INFINITY;
        }
        while (hi - lo > 1) {
            int mid = lo + (hi - lo) / 2;
            if (carryBy(game, mid, additional, count, points) >= kw - CARRY_EPS) hi = mid; else lo = mid;
        }
        return hi;
    }

    /** The wires' promises kept (REV-PW9-G 3): the months, absolute, by which the wires pending plants relied on must carry what they relied on (wiresPromised()). */
    public java.util.SortedSet<Double> wiresDue() { return java.util.Collections.unmodifiableSortedSet(wiresDue.navigableKeySet()); }

    /** The wires' promises kept: each month, absolute, with the carry, kW, the wires must reach by then. */
    public java.util.SortedMap<Double, Double> wiresPromised() { return java.util.Collections.unmodifiableSortedMap(wiresDue); }

    /**
     * Whether the wires' promise binds an order of this measure: one is kept, and the order is power's own, short now or not.
     * WHY (the orchestrator's call on REV-PW9-G 3, 2026-11-28): 5bc768cc8 bound every order but the grid's and a measure short
     * now, and the modern city lost 596 of its 16,523 people to it: Streets held 12 passes, Childcare 8, General care 5 and
     * the schools 6 in months 80-91 for a Distribution Substation's date. A generator waits for its interconnection; the
     * town's other works do not wait for the generator (redateWires()).
     */
    private boolean wiresBind(BuildAdvice.Measure measure) {
        return !wiresDue.isEmpty() && !wiresOffForTest && measure.kind() == BuildAdvice.Kind.POWER;
    }

    /**
     * The wires' promises as the queue reads them before an order joins the site (redateWires()): each month's carry by
     * then and, where that is short of the promise already, the whole months to it; null with none kept.
     */
    private double[][] wiresReading(Game game) {
        if (wiresDue.isEmpty() || wiresOffForTest) return null;
        double[][] r = new double[wiresDue.size()][];
        int i = 0;
        for (Map.Entry<Double, Double> e : wiresDue.entrySet()) {
            double carry = carryBy(game, e.getKey() - game.getMonth(), null, 0, 0);
            r[i++] = new double[] {e.getKey(), carry, carry >= e.getValue() - CARRY_EPS ? Double.NaN : monthsToCarry(game, e.getValue(), null, 0, 0)};
        }
        return r;
    }

    /**
     * The wires' promise moved with the wires: where an order just placed leaves the wires short of a promise's carry by
     * its month - read kept before it (`before`, wiresReading()), or read short already and now reaching it later still -
     * the promise moves to the whole month the queue now reads the wires carrying it by; one they never reach is gone. The
     * generation matched to the wires waits for them, as a generator's commercial operation is re-dated with its
     * interconnection's in-service date (FERC Order 2003-A's coupled milestones), and power's later orders are held against
     * the new month (wiresDelayed()). Only power's orders are held for the promise (wiresBind()), so this is the town's
     * other works overtaking the wires on the same crews - a street, a care centre, a school - never held for it.
     * WHY: kept at its old month, a due broken by a school passed before the wires opened, and power's orders in the
     * months between were placed on the crews the late wires were waiting for (PowerWiresCheck 9).
     */
    private void redateWires(Game game, double[][] before) {
        if (before == null) return;
        java.util.TreeMap<Double, Double> moved = new java.util.TreeMap<>();
        for (double[] b : before) {
            Double kw = wiresDue.get(b[0]);
            if (kw == null || carryBy(game, b[0] - game.getMonth(), null, 0, 0) >= kw - CARRY_EPS) continue;
            double to = monthsToCarry(game, kw, null, 0, 0);
            if (!(b[1] >= kw - CARRY_EPS) && !(Double.isFinite(b[2]) && to > b[2])) continue;
            wiresDue.remove(b[0]);
            if (Double.isFinite(to)) moved.merge(game.getMonth() + to, kw, Math::max);
        }
        for (Map.Entry<Double, Double> e : moved.entrySet()) wiresDue.merge(e.getKey(), e.getValue(), Math::max);
        staircase();
    }

    /**
     * Whether `count` of a suggestion would leave the wires short of a carry a plant relied on by its month (wiresDue), as
     * the crew guard keeps a lacked measure's quoted first completion (pendingDelay()): the wires the queue reads carrying it
     * by then would not with the order on the crews - or, read short of it already, would reach it later still.
     * WHY (REV-PW9-G's second look, PowerWiresCheck 9): c9168e6fe compared the units open by each due with and without the
     * order, which protected nothing once the queue's own reading had the unit past it: both counts were none, and a plant
     * order that slowed it further was placed. 9b39ee4a0 read the grid's soonest first unit alone: a plant relying on two
     * units by its month had the second put past it by later power, the first on time.
     */
    private boolean wiresDelayed(Game game, BuildAdvice.Suggestion suggestion, long count) {
        if (wiresDue.isEmpty() || !(game.getBuildingOutputAtEveryPost() > 0)) return false;
        BuildingsTemplate t = suggestion.template();
        double points = orderPoints(game, suggestion, count);
        for (Map.Entry<Double, Double> e : wiresDue.entrySet()) {
            double months = e.getKey() - game.getMonth(), kw = e.getValue();
            if (carryBy(game, months, null, 0, 0) >= kw - CARRY_EPS) {
                if (carryBy(game, months, t, count, points) < kw - CARRY_EPS) return true;
            } else {
                double was = monthsToCarry(game, kw, null, 0, 0);
                if (Double.isFinite(was) && monthsToCarry(game, kw, t, count, points) > was) return true;
            }
        }
        return false;
    }

    /**
     * The count of a power order the wires allow from its own commissioning, read again once every later cut has had its say
     * (the builders, the payback, the ground and the money): `n` where it is allowed, else the largest count under it the
     * frontier allows, after excluding any suffix proved to fail at the plan date. The remaining counts are read down
     * one by one (fewer open sooner, so the counts allowed need not run in one piece); none, 0.
     * WHY (REV-PW9-G's second look): the frontier read the count before those cuts, and the fewer they left open sooner,
     * into months the wires were short of that were never read.
     */
    private long wiresFinal(Game game, BuildAdvice.Suggestion s, long n) {
        if (s.measure().kind() != BuildAdvice.Kind.POWER || s.ahead() == null || n < 1 || wiresAt != null || wiresOffForTest) return n;
        Wires w = new Wires(game, s);
        return w.allowedAtMost(n);
    }

    /** The construction points an order of `count` of a suggestion puts on the crews: its buildings at the points their equipment takes and its works (R1e). */
    private static double orderPoints(Game game, BuildAdvice.Suggestion s, long count) {
        Game.BuildQuote quote = s.paving() ? game.quotePave(count) : game.quoteBuild(s.template(), count);
        return count * (quote.fitout() == null ? (double) s.template().getConstructionPoints() : quote.fitout().points())
                + quote.prepPoints + quote.worksPoints + quote.bridgePoints + quote.deepWaterPoints;
    }

    private record CrewLimit(long count, String service) { }

    private static String crewWords(BuildAdvice.Measure measure, String service) {
        return measure.label() + " waits to preserve " + preserved(service) + ".";
    }

    /** What a crew hold keeps: a measure's quoted first completion, or the opening of the wires a plant was ordered with (WIRES_DUE). */
    private static String preserved(String service) {
        return WIRES_DUE.equals(service) ? "the opening of " + service : service + "'s quoted first completion";
    }

    private CrewLimit crewLimit(Game game, List<BuildAdvice.Measure> kept, BuildAdvice.Measure measure,
                                BuildAdvice.Suggestion suggestion, long wanted) {
        // PW3, 2026-11-24: "short now" is BuildAdvice.lacksNow(), not !maintained(NOW): power's plan is the year's peak hour (1.631 of the mean)
        // and the month's dispatch serves the peak block of its highest month (1.507), so a city whose firm supply lay between the two read power as short, and every
        // other essential order "waited to preserve Power's quoted first completion" (roads, schools and care held 12 months, power fully served).
        boolean lacked = essential(measure) && BuildAdvice.lacksNow(game, measure);
        boolean promises = !pendingUntil.isEmpty() && !lacked;
        // ...and the wires a plant was ordered with (REV-PW9-G 3), which bind power's own orders alone, short now or not: a plant that
        // put its predecessor's wires past its opening would leave both behind them. The town's other works are never held for them (redateWires()).
        boolean wires = wiresBind(measure);
        if (!promises && !wires) return new CrewLimit(wanted, null);
        String blocked = pendingDelay(game, kept, measure, suggestion, wanted, promises, wires);
        if (blocked == null) return new CrewLimit(wanted, null);
        long lo = 0, hi = wanted;
        while (hi - lo > 1) {
            long mid = lo + (hi - lo) / 2;
            if (pendingDelay(game, kept, measure, suggestion, mid, promises, wires) == null) lo = mid;
            else hi = mid;
        }
        return new CrewLimit(lo, blocked);
    }

    private String pendingDelay(Game game, List<BuildAdvice.Measure> kept, BuildAdvice.Measure measure,
                                 BuildAdvice.Suggestion suggestion, long count, boolean promises, boolean wires) {
        BuildingManager manager = game.getBuildingManager();
        double output = game.getBuildingOutputAtEveryPost();
        if (!(output > 0)) return null;
        if (wires && wiresDelayed(game, suggestion, count)) return WIRES_DUE;
        if (!promises) return null;
        BuildingsTemplate additional = suggestion.template();
        double points = Double.NaN;
        for (BuildAdvice.Measure current : kept) {
            Double due = pendingUntil.get(current.label());
            // PW3, 2026-11-24: a measure the month does not lack holds nothing (lacksNow(): power's peak block in the year's highest month, not the plan's peak hour; see crewLimit()).
            if (due == null || current.equals(measure) || !essential(current) || current.serves(additional)
                    || !BuildAdvice.lacksNow(game, current)) continue;
            // ...the order's buildings at the points their equipment takes (R1e; the quote's fitout, the template's own in a default city).
            if (Double.isNaN(points)) points = orderPoints(game, suggestion, count);
            double before = Double.POSITIVE_INFINITY, after = Double.POSITIVE_INFINITY;
            for (Map.Entry<BuildingsTemplate, Long> site : BuildAdvice.onSite(game, current).entrySet()) {
                if (site.getValue() <= 0 || current.kind() == BuildAdvice.Kind.HIGHWAYS
                        && !current.serves(site.getKey())) continue;
                double old = manager.siteUnitMonths(site.getKey(), 1, output);
                double proposed = manager.siteUnitMonthsAfter(site.getKey(), 1, output, additional, count, points);
                if (Double.isFinite(old)) before = Math.min(before, old);
                if (Double.isFinite(proposed)) after = Math.min(after, proposed);
            }
            if (Double.isFinite(before) && after > before + 1e-9
                    && game.getMonth() + Math.ceil(after - 1e-9) > due)
                return current.label();
        }
        return null;
    }

    /** A card the money or the ground could not pay for one of (0.7.101), or none of which would pay back (0.7.104): the suggestion, why, how many it asked for, the inbox's line for it, and the payback weighed for one (null for the money or the ground). */
    private record Refused(BuildAdvice.Suggestion s, Cut cut, long wanted, MoneyText line, Payback payback) {
        Refused(BuildAdvice.Suggestion s, Cut cut, long wanted, String line, Payback payback) {
            this(s, cut, wanted, MoneyText.text(line), payback);
        }
    }

    /**
     * One measure's order, cut and placed. THE RANKING, WALKED PAST WHAT THE
     * MONEY CANNOT PAY FOR (0.7.101, star P2-6): where the ground and the money
     * would not pay for one of the advice's card - a Coal Power Plant past the
     * debt limit, a building no bare ground can be had for - the pass takes the
     * next building in the advice's ranking (its skip), as it takes the next
     * past one that would not pay back (since 0.7.104; one the budget could not
     * run from 0.7.73), and holds only when none
     * is left, in the first card's words. Until 0.7.101 it held the
     * measure on the first card, month after month, while a building the money
     * would pay for served it: on the auto-built playtest's seed 1 the advice's
     * coal plant was never paid for and power fell from 100% to 36% served
     * (runs/fixP2-notes.md). Over the limit with Build from cash anyway off
     * nothing is paid for, and it holds at once.
     */
    private void step(Game game, List<CityNeeds.Need> all, List<BuildAdvice.Measure> kept, BuildAdvice.Measure m) {
        if (m.kind() == BuildAdvice.Kind.POWER) wiresStepped = false;
        Map<BuildingsTemplate, Long> site = pendingCapacity(game, m);
        if (!essential(m) && BuildAdvice.maintained(game, m, site, BuildAdvice.opening(game, 0, slack))) {
            steps.add(new Step(m, Outcome.AHEAD, null, 0, 0, Cut.NONE, 0, 0));
            return;
        }
        boolean worksOnSite = BuildAdvice.units(site) > 0;
        // A first of a kind where there is none is paid from the cash alone (0.7.101, star P2-1).
        boolean fromCash = firstOfAKind(game, m) && !essential(m);
        Set<BuildingsTemplate> skip = new HashSet<>();
        boolean noPaving = false;
        Refused first = null;
        // The first card the money refused because its bond came up short at the cap (D30): where no other building in the ranking is paid for, its ask is kept open.
        Askable askable = null;
        while (true) {
            // The wires a plant takes with it (PW9-G, wiresCarry()) are sized at the plant's date when that is later than their own opening.
            BuildAdvice.Suggestion s = BuildAdvice.suggestFor(game, rowFor(all, m), m, game.getCash(),
                    game.getLandManager().getAvailableSqFt(), slack, skip, noPaving, true,
                    m.kind() == BuildAdvice.Kind.GRID ? wiresAt : null);
            if (s == null || s.count() < 1 || !orderable(s.template())) {
                if (first != null) {
                    // Nothing in the ranking is paid for: a card whose bond came up short keeps its ask open (D30); any other hold is a hold.
                    // The wires a plant takes with it open no ask of their own: the grid's own step does, at its own date.
                    if (askable != null && wiresAt == null && openAsk(game, m, askable)) return;
                    hold(m, first.s(), first.cut(), first.wanted(), first.line(), first.payback());
                    return;
                }
                Outcome outcome = BuildAdvice.maintained(game, m, site, BuildAdvice.opening(game, 0, slack))
                        ? Outcome.AHEAD : Outcome.NOTHING;
                steps.add(new Step(m, outcome, null, 0, 0, Cut.NONE, 0, 0));
                // ...said in the inbox while the measure is short of its margin: the works on site that are to cover it, or why nothing
                // does (SW1; WHY NOTHING IS ORDERED). Once: the wires a plant takes with it are the grid's own step's to say (wiresCarry()).
                if (wiresAt == null && !atTarget(game, m)) {
                    held.add(MoneyText.text(outcome == Outcome.AHEAD && !awaited(m, site).isEmpty()
                            ? onSiteWords(game, m, site) : nothingWords(game, m)));
                }
                return;
            }
            BuildingsTemplate t = s.template();
            String name = s.paving() ? ConstructionControl.PAVE_FROM + ", paved" : t.getName();
            long wanted = s.count();

            // THE BUILDERS: no more than opens inside ORDER_MONTHS.
            if (Double.isNaN(wait(game, s, 1))) {
                hold(m, s, Cut.BUILDERS, wanted, m.label() + ": " + wanted + " " + name + " wanted; the builders have no"
                        + " site output to build them.", null);
                return;
            }
            long n = wanted;
            Cut cut = Cut.NONE;
            if (!essential(m) && wait(game, s, n) > ORDER_MONTHS) {
                long lo = 0, hi = n;                      // lo opens inside, hi does not
                while (hi - lo > 1) {
                    long mid = lo + (hi - lo) / 2;
                    if (wait(game, s, mid) > ORDER_MONTHS) hi = mid; else lo = mid;
                }
                n = lo;
                cut = Cut.BUILDERS;
                if (n == 0) {
                    if (worksOnSite) {
                        steps.add(new Step(m, Outcome.WAITING, name, wanted, 0, Cut.BUILDERS, 0, 0));
                        return;
                    }
                    n = 1;
                }
            }

            // THE WIRES WITH THE POWER (PW9-G): a plant ordered for the load at its date first orders the wires that carry
            // that load there, through the grid's own gates, and no more of it is ordered than the wires will carry.
            if (m.kind() == BuildAdvice.Kind.POWER) {
                long carried = wiresCarry(game, all, kept, s, n);
                if (carried < n) {
                    n = carried;
                    cut = Cut.WIRES;
                    if (n == 0) {
                        if (first == null) first = new Refused(s, Cut.WIRES, wanted, m.label() + ": " + wanted + " " + name
                                + " wanted; the plants standing and on site already serve all the load the wires will carry"
                                + " by its opening, and the wires to carry more could not be ordered with it.", null);
                        skip.add(t);
                        continue;
                    }
                }
            }

            CrewLimit crews = crewLimit(game, kept, m, s, n);
            if (crews.count() < n) {
                crewHolds.put(m.label(), crews.service());
                cut = Cut.BUILDERS;
                n = crews.count();
                if (n == 0) {
                    if (first == null) first = new Refused(s, cut, wanted, crewWords(m, crews.service()), null);
                    if (s.paving()) noPaving = true; else skip.add(t);
                    continue;
                }
            }

            // THE PAYBACK, for a building the treasury runs that is not an essential service (0.7.104): no more of
            // it than pays back over its life - and past one that does not, the next in the ranking (the budget's
            // walk since 0.7.73). An essential service skips it: the debt limit, the money and the ground alone.
            Payback weighed = null;
            if (!s.paving() && paysBackFirst(m, t)) {
                Payback pb = payback(game, m, s, n);
                weighed = pb;
                if (!pb.paysBack()) {
                    long lo = 0, hi = n;                  // lo pays back (or is 0), hi does not
                    while (hi - lo > 1) {
                        long mid = lo + (hi - lo) / 2;
                        if (payback(game, m, s, mid).paysBack()) lo = mid; else hi = mid;
                    }
                    if (lo < 1) {
                        Payback one = payback(game, m, s, 1);
                        // ...kept for the advice's card, every one passed over (PT1-M3).
                        paybackHolds.add(new PaybackHold(m.label(), t.getId(), one));
                        if (first == null) {
                            MoneyText.Writer w = new MoneyText.Writer();
                            first = new Refused(s, Cut.PAYBACK, wanted, w.keep(m.label() + ": " + wanted + " " + name
                                    + " wanted; " + paybackWords(w, one)), one);
                        }
                        skip.add(t);
                        continue;
                    }
                    n = lo;
                    cut = Cut.PAYBACK;
                    weighed = payback(game, m, s, n);
                }
            }

            // THE GROUND AND THE MONEY (0.7.77): the ground the order lacks, bought as Build's land shortcut buys it, and
            // the two paid for out of the cash over the reserve, then the bond within the limit - fewer where all of
            // it is not; none, the next in the ranking (0.7.101).
            Ground ground = s.paving() ? Ground.NONE : groundFor(game, t, n);
            // The ground running short is the cue to link an island (AL1; link()).
            if (!s.paving() && lacks(game, t, n) > 0) groundShort = true;
            // Over the limit with "Build from cash anyway" on, what holds it is the cash (0.7.81).
            Cut money = (!within(game) && cashAnyway) || (fromCash && within(game)) ? Cut.CASH : Cut.DEBT;
            if (ground == null || !pays(game, ground.cash() + total(game, s, n), fromCash)) {
                Cut why = ground == null ? Cut.GROUND : money;
                long lo = 0, hi = n;                      // lo is paid for, its ground and all; hi is not
                while (hi - lo > 1) {
                    long mid = lo + (hi - lo) / 2;
                    Ground g = s.paving() ? Ground.NONE : groundFor(game, t, mid);
                    if (g != null && pays(game, g.cash() + total(game, s, mid), fromCash)) lo = mid; else hi = mid;
                }
                if (lo < 1) {
                    Ground one = s.paving() ? Ground.NONE : groundFor(game, t, 1);
                    Cut refused = one == null ? Cut.GROUND : money;
                    if (first == null) {
                        MoneyText.Writer w = new MoneyText.Writer();
                        String reason = one == null ? groundWords(game, t) : fromCash && within(game) ? firstWords(w, game, s, one)
                                : debtWords(w, game, s, one);
                        first = new Refused(s, refused, wanted, w.keep(m.label() + ": " + wanted + " " + name
                                + " wanted; " + reason), null);
                    }
                    // A bond that comes up short at the builder's cap for even one (D30): the first such card is the ask.
                    if (askable == null && one != null && refused == Cut.DEBT && !fromCash && within(game) && debtLimit > 0) {
                        askable = askableFor(game, s, name, one);
                    }
                    // Over the limit, the toggle off, nothing is paid for: no other building in the ranking either.
                    if (refused == Cut.DEBT && !within(game)) {
                        hold(m, first.s(), first.cut(), first.wanted(), first.line(), first.payback());
                        return;
                    }
                    if (s.paving()) noPaving = true; else skip.add(t);
                    continue;
                }
                n = lo;
                cut = why;
                ground = s.paving() ? Ground.NONE : groundFor(game, t, n);
                // ...fewer than the payback weighed: what it weighs for these (fewer pay back as well, never worse).
                if (weighed != null) weighed = payback(game, m, s, n);
            }

            // ...and the wires read again for the count these cuts left, from its own commissioning (REV-PW9-G's second look): fewer open sooner.
            long wired = wiresFinal(game, s, n);
            if (wired < n) {
                n = wired;
                cut = Cut.WIRES;
                if (n == 0) {
                    if (first == null) first = new Refused(s, Cut.WIRES, wanted, m.label() + ": " + wanted + " " + name
                            + " wanted; the plants standing and on site already serve all the load the wires will carry"
                            + " by its opening, and the wires to carry more could not be ordered with it.", null);
                    skip.add(t);
                    continue;
                }
                ground = s.paving() ? Ground.NONE : groundFor(game, t, n);
                if (weighed != null) weighed = payback(game, m, s, n);
            }

            // ...the carry the plant relies on kept by its months once it is placed (REV-PW9-G 3), read before it joins the site.
            java.util.NavigableMap<Double, Double> wiresNeeded = wiresReliedFor(game, s, n);
            if (place(game, m, s, name, wanted, n, cut, ground, first, weighed, null)) promiseWires(game, wiresNeeded);
            return;
        }
    }

    /**
     * Why no ground can be had for one (0.7.77; 0.7.101): no bare ground on offer to buy for it - or a city whose
     * buildings already stand on more ground than it owns, where an order on ground of its own could not be placed by
     * Build's own rule (LandManager.canAllocate()), and the pass buys only an order's own ground (star P2-7).
     */
    private static String groundWords(Game game, BuildingsTemplate t) {
        double over = overFull(game);
        if (over > 0) return "the city's buildings stand on " + LandManager.areaWords(over) + " more ground than it owns, so"
                + " no order fits on ground of its own, and it buys only an order's own. Buy that at the land office.";
        double free = freeGround(game, t);
        return "the city has no ground for one (" + LandManager.areaWords(t.getLandSqFt()) + " each, "
                + LandManager.areaWords(Math.max(0, free)) + " free) and no bare ground on offer to buy for it. Buy land at"
                + " the land office.";
    }

    /**
     * A harness's door to place() (PW3, REV-PW3 #2; PowerPlanCheck 7c): n of a suggestion the pass would take, its ground planned as the pass
     * plans it, placed as the pass places it. False where there is no ground to be had for it or place() held it.
     */
    boolean placeForTest(Game game, BuildAdvice.Measure m, BuildAdvice.Suggestion s, long n) {
        Ground ground = s.paving() ? Ground.NONE : groundFor(game, s.template(), n);
        if (ground == null) return false;
        String name = s.paving() ? ConstructionControl.PAVE_FROM + ", paved" : s.template().getName();
        return place(game, m, s, name, n, n, Cut.NONE, ground, null, null, null);
    }

    /**
     * Places n of a suggestion, its ground bought first (0.7.77), borrowing
     * what the spendable cash does not cover, and writes it down; false where
     * it could not (the order is then held, and an ask stays open).
     *
     * @param from the open ask whose order this is (D30): its raised money
     *             pays it, in the cash or drawn by the bills (OA1), so there is nothing to borrow - the
     *             same path, a bond of nothing - and the log says it waited.
     */
    private boolean place(Game game, BuildAdvice.Measure m, BuildAdvice.Suggestion s, String name, long wanted, long n,
                          Cut cut, Ground ground, Refused first, Payback weighed, OpenAsk from) {
        if (m.kind() == BuildAdvice.Kind.POWER) powerValues.add(n + " " + name + ": "
                + WorksValue.of(game, m, BuildAdvice.onSite(game, m), s.template(), n,
                game.getLandManager().getAvailableSqFt()).words());
        String before = reading(game, m, new LinkedHashMap<>());
        double cost = total(game, s, n);
        double landShort = s.paving() ? 0 : Math.max(0, lacks(game, s.template(), n));
        // BEFORE ANY MONEY MOVES (PW3, REV-PW3 #2): an order that cannot be placed buys no ground and sells no bond.
        // The builders' refusals that are neither ground nor money (Game.buildStack() asks the same blocker()): the order is held with their reason.
        if (!s.paving()) {
            Game.BuildResult blocked = game.blocker(s.template(), n, Landmasses.RULE);
            if (blocked != null) {
                hold(m, s, Cut.NONE, wanted, m.label() + ": " + n + " " + name + " could not be placed (" + blocked
                        + "); no ground was bought and no bond sold for it.", weighed);
                return false;
            }
        }
        // ...the ground secured: the offers the order buys, the listing's and then those past it, held on a rehearsal (assembled()), the city's
        // office untouched; where they cannot cover the order it is held with the market as it was.
        List<LandParcel> buy = ground.offers();
        if (ground.more() > 0 && !s.paving()) {
            buy = assembled(game, lacks(game, s.template(), n), ground.offers());
            if (buy == null) {
                hold(m, s, Cut.NONE, wanted, m.label() + ": the ground for " + n + " " + name
                        + " could not be had, so none was bought and no bond sold for it.", weighed);
                return false;
            }
        }
        // ...and its exact cost: the cash the land office's toggle makes of paying for exactly these offers, each at the price it is listed at.
        double landCash = game.landCashFor(buy);
        // An ask's order is paid from its bond's proceeds (OA1), whatever the month's bills drew of them: what it borrows is the cost past them.
        double gap = cost + landCash - (from == null ? spendableFor(game, null) : funded(game, from));
        // ...and where the bills drew them, the treasury pays past its cash as far as the central bank advances; past that, nothing moves.
        if (from != null && cost + landCash > game.getCash() && !payable(game, cost + landCash)) {
            hold(m, s, Cut.DEBT, wanted, m.label() + ": the treasury cannot pay for " + n + " " + name + " today - the month's"
                    + " bills have spent its ask's proceeds and the central bank advances no more; no ground was bought for it.", weighed);
            return false;
        }
        // Overdrawn, the bond clears the overdraft too, as Build's funding page counts it (Game.buildFundingGap()).
        double overdraft = Math.max(0, -game.getCash());
        double raised = 0;
        // An ask's order is covered by what it raised: a rounding hair is not a gap to borrow for.
        if (gap > 0 && !(from != null && gap <= fundingTolerance(game, cost))) {
            // The bond as the pass will book it: one that would come up short
            // (CD2) is not sold, since the order it was for could not be paid.
            DebtQuote bond = bondFor(game, gap, cap);
            if (bond == null) {
                hold(m, s, Cut.NONE, wanted, m.label() + ": the bond for " + n + " " + name
                        + " would not raise the cash at the highest yield the builder takes.", weighed);
                return false;
            }
            double cashBefore = game.getCash();
            game.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, game.fundingLot("Term"), cap);
            raised = game.getCash() - cashBefore;
            bonds++;
            borrowed += raised;
            noteSale(game, bond, raised, 0);
        }
        // The ground first, each offer as the land office's Buy buys it - paid the way its toggle says: the offers held, in the order they were
        // held, each standing at the price the rehearsal listed it at (each purchase lists the place's next, as it did on the copy).
        double rate = game.getForeignAccounts().getRate(), landCost = 0, landSq = 0;
        List<LandParcel> got = new ArrayList<>();
        List<String> places = new ArrayList<>();
        boolean assembled = true;
        // An ask's order whose proceeds the month's bills drew takes the cash under by what they drew (OA1, Game.allowProceeds()), for
        // this order's ground and building only.
        double under = from == null ? 0 : Math.max(0, Math.min(cost + landCash, Math.max(0, from.raised) + raised) - game.getCash());
        // ...the wires' promises as the queue reads them before the order joins the site, so that each moves with the wires (redateWires()).
        double[][] gridBefore = wiresReading(game);
        boolean placed;
        game.allowProceeds(under);
        try {
            for (LandParcel held : buy) {
                LandParcel o = game.getLandManager().getMarket().find(held.getId());
                if (o == null || o.getPriceUsd() != held.getPriceUsd() || !game.buyLandParcel(o.getId())) {
                    assembled = false;
                    break;
                }
                got.add(o);
                places.add(o.where());
                landCost += o.localPrice(rate);
                landSq += o.getSizeSqFt();
            }
            landOffers += got.size();
            landSqFt += landSq;
            landSpent += landCost;
            assembledOffers += Math.max(0, got.size() - ground.offers().size());
            if (!assembled) {
                // ...a residual failure the held ground should have left none of: an offer gone or priced otherwise than on the rehearsal. What was bought stays the city's.
                if (!got.isEmpty()) bought.add(boughtWords(m, name, n, got, landCost, landShort, ground, false));
                hold(m, s, Cut.NONE, wanted, m.label() + ": the ground for " + n + " " + name + " could not be bought as it was held ("
                        + got.size() + " of " + buy.size() + " offers).", weighed);
                return false;
            }
            // ...a sea terminal by the rule alone (ET5 D10): home if the city owns shore on it, else a landmass it has linked - never an island no port
            // links here: the island links are link()'s (AL1); the card's pick (Game.choosePortLandmass()) is the player's.
            placed = s.paving() ? game.paveRoads(n)
                    : game.buildStack(s.template(), n, false, Landmasses.RULE) == Game.BuildResult.SUCCESS;
        } finally {
            game.allowProceeds(0);
        }
        if (!placed) {
            if (!got.isEmpty()) bought.add(boughtWords(m, name, n, got, landCost, landShort, ground, false));
            hold(m, s, Cut.NONE, wanted, m.label() + ": " + n + " " + name + " could not be placed.", weighed);
            return false;
        }
        rememberPending(game, m, true);
        redateWires(game, gridBefore);
        String after = reading(game, m, BuildAdvice.onSite(game, m));
        MoneyText.Writer w = new MoneyText.Writer();
        String land = got.isEmpty() ? "" : "; " + LandManager.areaWords(landSq) + " of ground bought for it first ("
                + String.join(", ", places) + ", " + w.sum(landCost) + ")";
        MoneyText why = w.keep(m.label() + " " + before + ", " + after + " once what is on site opens"
                + (cut == Cut.BUILDERS && crewHolds.containsKey(m.label())
                        ? "; " + n + " ordered to preserve " + preserved(crewHolds.get(m.label()))
                        : cutWords(cut, wanted, n)) + land + (raised > 0 && overdraft > 0 ? "; the bond also cleared the treasury's "
                + w.amount(overdraft) + " overdraft, as Build's funding page does" : "")
                + (under > 0 ? "; paid from its ask's proceeds, which the month's bills had drawn on: the treasury is overdrawn by " + w.amount(under)
                        + ", the deficit a fenced fund would have left" : "")
                + (first == null ? "" : "; the advice ranks " + first.wanted() + " " + refusedName(first.s()) + " first, "
                + (first.cut() == Cut.GROUND ? "for which no ground could be had"
                : first.cut() == Cut.PAYBACK ? "which would not pay back"
                : first.cut() == Cut.BUILDERS ? "which would postpone an unserved essential's quoted first completion"
                : "which the money would not pay for")
                + ", so the next in its ranking")
                + (from == null ? "" : String.format("; it waited %d month%s for the money, %s of it raised on the %d-year bond at"
                        + " the builder's cap (%s)", from.monthsOpen(game.getMonth()), from.monthsOpen(game.getMonth()) == 1 ? "" : "s",
                        w.amount(from.raised), Game.BUILD_BOND_YEARS, CapSetting.words(cap))));
        // An ask's order was paid for by the bond sales it raised (D30): the log shows what they brought.
        Entry e = new Entry(game.getMonth(), m.label(), name, n, wanted, cost, from == null ? raised : raised + from.raised,
                s.paving(), why);
        if (!got.isEmpty()) {
            e.landSqFt = landSq;
            e.landCost = landCost;
            e.landWhere = String.join(", ", places);
            bought.add(boughtWords(m, name, n, got, landCost, landShort, ground, true));
        }
        log.add(e);
        while (log.size() > LOG_MOST) log.remove(0);
        orders++;
        buildings += n;
        spent += cost;
        double bondMoney = from == null ? raised : raised + from.raised;
        steps.add(new Step(m, Outcome.ORDERED, name, wanted, n, cut, cost, bondMoney, landShort, List.copyOf(got), landCost,
                weighed));
        Currency own = game.getCurrency();
        String bond = bondMoney > 0 ? w.keep(String.format(" (%s of it on a %d-year bond)",
                w.amount(bondMoney), Game.BUILD_BOND_YEARS)).render(own) : "";
        GameLog.note(String.format("Automatic building: %d %s for %s, %s%s. %s", n, name,
                m.label().toLowerCase(), Formats.INSTANCE.paid(cost, n, own), bond, why.render(own)));
        return true;
    }

    /* =====================================================================
       THE ISLAND LINKS (AL1, 2026-11-09)

       Jerus, 2026-10-31: "autobuild will build bridges and ports if sees that
       land is low and there is something unlinked (basically, if link is
       allowed with bridge, then it builds a highway bridge or road bridge ...
       if not it build a link via port)". LAND IS LOW is the measure the pass
       already reads before it buys ground: an order that lacked ground (lacks()
       past nothing) sets groundShort in step(), and at the end of the pass,
       with every other order placed, link() asks BuildAdvice.linkFor() what
       the city should order for the island it most needs and places it: one
       unit, as step() orders one where none is on site, the ground its landings
       or its terminal at home stand on bought as the others' is, the money
       within the debt limit on the same quote and the same bond. A refusal
       (the builders, the ground, the money, the licences, the land) leaves
       the order unplaced and says so in the inbox, as the others do. It
       overturns ET5's "never links an island" and ET6-C's "never orders a
       bridge".
       ===================================================================== */

    /** The island link the pass would order, placed (AL1); a hold or an order is a LinkStep and, held, a line in the inbox. */
    void link(Game game) {
        BuildAdvice.Link l = BuildAdvice.linkFor(game);
        if (l == null) return;
        if (l.kind() == BuildAdvice.LinkKind.NONE) {
            holdLink(game, l, "", "Island links: " + l.name() + " cannot be linked; " + l.why());
            return;
        }
        Landmasses lms = game.getLandManager().getLandmasses();
        String building = linkWords(l);
        String wanted = "Island links: " + building + " wanted to link " + l.name();
        // THE BUILDERS: one unit of each, as step() orders one where none is on site; no site output, none.
        if (Double.isNaN(l.months())) {
            holdLink(game, l, building, wanted + "; the builders have no site output to build them.");
            return;
        }
        // THE GROUND: a bridge's landings and a terminal at home stand on linked ground, bought as the others' is; the island's terminal stands on the island's room.
        BuildAdvice.LinkOrder onLinked = null;
        for (BuildAdvice.LinkOrder o : l.orders()) {
            if (l.kind() == BuildAdvice.LinkKind.BRIDGE || o.asked() == Landmasses.RULE) { onLinked = o; break; }
        }
        Ground ground = onLinked == null ? Ground.NONE : groundFor(game, onLinked.template(), 1);
        // A link's ground is the listing's alone: its terminal or landings are bought from what is offered (PW3 assembles an order's).
        if (ground == null || ground.more() > 0) {
            holdLink(game, l, building, wanted + "; " + groundWords(game, onLinked.template()));
            return;
        }
        // THE MONEY: the cash over the reserve, then the bond within the limit, as place() asks it.
        if (!pays(game, ground.cash() + l.price(), false)) {
            MoneyText.Writer w = new MoneyText.Writer();
            holdLink(game, l, building, w.keep(wanted + "; " + debtWords(w, game, l::price, "the link", ground)));
            return;
        }
        double gap = l.price() + ground.cash() - spendableFor(game, null);
        double raised = 0;
        if (gap > 0) {
            DebtQuote bond = bondFor(game, gap, cap);
            if (bond == null) {
                holdLink(game, l, building, wanted + "; the bond for it would not raise the cash at the highest yield the builder takes.");
                return;
            }
            double cashBefore = game.getCash();
            game.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, game.fundingLot("Term"), cap);
            raised = game.getCash() - cashBefore;
            bonds++;
            borrowed += raised;
            noteSale(game, bond, raised, 0);
        }
        // The ground first, each offer as the land office's Buy buys it.
        double rate = game.getForeignAccounts().getRate(), landCost = 0, landSq = 0;
        List<LandParcel> got = new ArrayList<>();
        List<String> places = new ArrayList<>();
        for (LandParcel o : ground.offers()) {
            if (!game.buyLandParcel(o.getId())) break;
            got.add(o);
            places.add(o.where());
            landCost += o.localPrice(rate);
            landSq += o.getSizeSqFt();
        }
        landOffers += got.size();
        landSqFt += landSq;
        landSpent += landCost;
        MoneyText.Writer w = new MoneyText.Writer();
        String boughtLine = got.isEmpty() ? null : "Island links: bought " + String.join(", ", places) + " - "
                + LandManager.areaWords(landSq) + " of bare ground for " + w.amount(landCost) + " - for " + building + ", to link "
                + l.name() + ".";
        if (got.size() < ground.offers().size()) {
            if (boughtLine != null) bought.add(w.keep(boughtLine + " Its order could not be placed."));
            holdLink(game, l, building, wanted + "; the ground for it could not be bought.");
            return;
        }
        // Then the orders: a bridge toward the island, a terminal on the landmass asked; the card's pick is put back as it was.
        String how = linkReason(game, lms, l);
        MoneyText why = w.keep(l.name() + " (" + LandManager.areaWords(l.sqFt()) + " of buildable ground) is not linked and the city's free ground is"
                + " running short; " + how + (got.isEmpty() ? "" : "; " + LandManager.areaWords(landSq) + " of ground bought for it first ("
                + String.join(", ", places) + ", " + w.sum(landCost) + ")"));
        List<String> placed = new ArrayList<>();
        double cost = 0;
        String refusal = null;
        for (BuildAdvice.LinkOrder o : l.orders()) {
            BuildingsTemplate t = o.template();
            Game.BuildResult r;
            if (l.kind() == BuildAdvice.LinkKind.BRIDGE) {
                int before = game.getBridges().chosen(t.getId());
                game.chooseBridgeLandmass(t, l.landmass());
                r = game.buildStack(t, 1, false);
                if (before == Bridges.NONE_CHOSEN) game.getBridges().clearChoice(t.getId());
                else game.chooseBridgeLandmass(t, before);
            } else {
                r = game.buildStack(t, 1, false, o.asked());
            }
            if (r != Game.BuildResult.SUCCESS) {
                refusal = wanted + "; the " + orderName(l, o) + " could not be placed (" + r + ")"
                        + (placed.isEmpty() ? "." : "; the " + String.join(" and the ", placed) + " already placed stays placed.");
                break;
            }
            placed.add(orderName(l, o));
            cost += o.price();
            Entry e = new Entry(game.getMonth(), LINKS_LABEL, t.getName(), 1, 1, o.price(), placed.size() == 1 ? raised : 0, false, why);
            if (placed.size() == 1 && !got.isEmpty()) {
                e.landSqFt = landSq;
                e.landCost = landCost;
                e.landWhere = String.join(", ", places);
            }
            log.add(e);
            while (log.size() > LOG_MOST) log.remove(0);
            orders++;
            buildings++;
            spent += o.price();
        }
        if (boughtLine != null) bought.add(w.keep(boughtLine + (placed.isEmpty() ? " Its order could not be placed." : "")));
        if (refusal != null) {
            holdLink(game, l, building, refusal);
            return;
        }
        String crossing = l.kind() == BuildAdvice.LinkKind.BRIDGE ? " (" + BridgeView.lengthWords(l.survey().lengthM()) + ")" : "";
        String line = w.keep(String.format("Automatic building: %s to link %s%s, %s%s. %s",
                building, l.name(), crossing, w.price(cost),
                raised > 0 ? String.format(" (%s of it on a %d-year bond)", w.amount(raised), Game.BUILD_BOND_YEARS) : "",
                w.embed(why))).render(game.getCurrency());
        linkSteps.add(new LinkStep(game.getMonth(), l.landmass(), l.kind(), Outcome.ORDERED, building, cost, line));
        GameLog.note(line);
    }

    /** The measure label an island link is entered under in the log. */
    private static final String LINKS_LABEL = "Island links";

    /** A hold of an island link: one line in the inbox, and a LinkStep. */
    private void holdLink(Game game, BuildAdvice.Link l, String building, String line) {
        holdLink(game, l, building, MoneyText.text(line));
    }

    private void holdLink(Game game, BuildAdvice.Link l, String building, MoneyText line) {
        held.add(line);
        linkSteps.add(new LinkStep(game.getMonth(), l.landmass(), l.kind(), Outcome.HELD, building, 0,
                line.render(game.getCurrency())));
    }

    /** One order of a link by name: "Road Bridge", or "Bulk Berth on Island 2" for a terminal on the island and "Bulk Berth on linked ground" for the one the rule places. */
    private static String orderName(BuildAdvice.Link l, BuildAdvice.LinkOrder o) {
        String n = o.template().getName();
        if (l.kind() == BuildAdvice.LinkKind.BRIDGE) return n;
        return o.asked() == Landmasses.RULE ? n + " on linked ground" : n + " on " + l.name();
    }

    /** A link's orders as the log words them: "1 Road Bridge", "1 Bulk Berth on Island 2 and 1 Bulk Berth on linked ground". */
    private static String linkWords(BuildAdvice.Link l) {
        List<String> parts = new ArrayList<>();
        for (BuildAdvice.LinkOrder o : l.orders()) parts.add("1 " + orderName(l, o));
        return String.join(" and ", parts);
    }

    /** Why this link and not another, for the log: the crossing a bridge is surveyed over, or the terminals that stand in for one. */
    private static String linkReason(Game game, Landmasses lms, BuildAdvice.Link l) {
        if (l.kind() == BuildAdvice.LinkKind.BRIDGE) return "a bridge is allowed there (" + BridgeView.crossingWords(l.survey(), lms) + ")";
        return lms.portsAt(l.landmass()) > 0
                ? "a terminal already stands there and none on linked ground, so the city's own joins it"
                : "no bridge could be built there, so sea terminals link it: one on its shore and, where no linked landmass has one, one beside it";
    }

    /** A refused card's building as its words name it: its own name, or the gravel roads a paving paves. */
    private static String refusedName(BuildAdvice.Suggestion s) {
        return s.paving() ? ConstructionControl.PAVE_FROM + ", paved" : s.template().getName();
    }

    /**
     * The inbox's line for ground bought (0.7.77): which offers, how much and
     * at what price, the order it was for and what that order lacked - and
     * which of the shortcut's rules picked it: one bare offer covering the
     * shortfall, or (none covering it) the best value of bare ground, offer
     * by offer.
     */
    private static MoneyText boughtWords(BuildAdvice.Measure m, String name, long n, List<LandParcel> got, double landCost,
                                         double landShort, Ground ground, boolean placed) {
        List<String> places = new ArrayList<>();
        double sq = 0;
        for (LandParcel o : got) { places.add(o.where()); sq += o.getSizeSqFt(); }
        MoneyText.Writer w = new MoneyText.Writer();
        return w.keep(m.label() + ": bought " + String.join(", ", places) + " - " + LandManager.areaWords(sq) + " of bare ground for "
                + w.amount(landCost) + " - for " + n + " " + name + ", which lacked " + LandManager.areaWords(landShort)
                + (ground.covers() ? " of ground: the cheapest bare offer that covers it, as Build's land shortcut buys."
                        : " of ground: no bare offer covered it, so the best value of bare ground, offer by offer, as Build's"
                        + " land shortcut buys.")
                + (placed ? "" : " Its order could not be placed."));
    }

    /* =====================================================================
       THE GROUND ITS ORDERS NEED (0.7.77, batch N5)

       Jerus, asked "should auto-build buy the land its orders need, instead
       of asking you in the inbox?": "no you do need to buy land" - read (the
       orchestrator's star, runs/fixN5-notes.md) as: automatic building must
       buy the ground its own orders need. Until 0.7.77 it bought none, and
       on his own city, with no ground free, every pass for ten years held
       seven services for it and built nothing (runs/fixN4-notes.md).

       An order short of ground for its count - its own ground past what is
       free, and no more (0.7.101, lacks()) - once the builders have cut it,
       buys what Build's land shortcut would buy for the
       shortfall (Game.bestOffer(LandNeed.shortfall())): the cheapest offer of
       bare ground whose dry ground covers it, the nearer on a tie; with none
       big enough, the offer with the most dry ground a dollar, not mostly
       sea, and again for what is left - every one BARE GROUND
       (LandMarket.bareGround()), so it never buys a field for its ore, where
       the shortcut's best value may hold some. Planned from the listing
       before any is bought: a listed offer's price is fixed and stays
       listed (LandMarket), so the plan is what it buys. The ground and the
       order are paid for together, out of the cash over the reserve and
       then the funding page's bond within the limit (canPay()); fewer
       buildings where all of it is not paid for, and none bought - the next
       building in the ranking, or held for the limit, or for want of bare
       ground on offer - where one is not; and none in a city whose buildings
       already stand on more ground than it owns (overFull()), where an
       order on ground of its own could not be placed (0.7.101). It
       is bought as the land office's Buy buys it (Game.buyLandParcel()),
       paid the way the office's toggle says: converting, the offers' price
       in local money; from the vault, what the vault lacks converted out of
       the cash - what the cash is weighed for. Nothing outside its remit
       reaches it: it is a step of a remit order.
       ===================================================================== */

    /**
     * The ground an order lacks, as the offers it would buy for it in turn, the cash that takes, and whether one offer covers it all;
     * `more` the dry ground past those offers it buys offer by offer as each purchase lists the place's next (PW3, ASSEMBLE_MOST). `cash`
     * is what paying for all of them moves, the offers past the listing at their own prices as a rehearsal lists them (assembled(), REV-PW3 #1) -
     * what place() pays; only for a projection past offers not yet bought (AdviceValueOracle's, `alreadyTaken` not empty) is the ground past the
     * listing estimated at the land office's price a square foot (LandManager.getOfficePricePerSqFt()), as WorksValue prices ground no offer standing holds.
     */
    public record Ground(List<LandParcel> offers, double cash, boolean covers, double more) {
        /** No ground to buy: the order fits what is free. */
        static final Ground NONE = new Ground(List.of(), 0, true);

        /** Ground planned from the listing alone, nothing past it. */
        public Ground(List<LandParcel> offers, double cash, boolean covers) { this(offers, cash, covers, 0); }

        /** Their dry ground, in square feet. */
        public double sqFt() {
            double s = 0;
            for (LandParcel p : offers) s += p.getSizeSqFt();
            return s;
        }
    }

    /** The ground n of a building lack past what is free, as groundFor() plans it: NONE when it fits, null when no bare ground on offer covers it - or (0.7.101) when the city's buildings already stand on more ground than it owns (overFull()), where an order on ground of its own could not be placed. */
    public static Ground groundFor(Game game, BuildingsTemplate t, long n) {
        double lack = lacks(game, t, n);
        if (!(lack > 0)) return Ground.NONE;
        if (overFull(game) > 0) return null;
        return groundFor(game, lack, Set.of());
    }

    /**
     * The most offers one order assembles its ground from (PW3, Jerus 2026-11-23: "you just buy more land"): four listings' worth
     * (LandMarket.OFFERS), past the 18 a 325 MW coal plant's 200 acres took on a founded city's ground (LandCheck.coalBuysItsGround()).
     */
    public static final int ASSEMBLE_MOST = 4 * LandMarket.OFFERS;

    /**
     * The offers an order buys for `lack` square feet of ground, in the order it buys them (PW3, REV-PW3 #1, #2): the planned listing's offers first,
     * then - while what is held does not cover the lack - the offer shortcutOffer() picks of the shelf as each purchase has listed it, up to
     * ASSEMBLE_MOST offers in all. Bought on a rehearsal (LandManager.rehearse()), so nothing of the city's moves and each offer is at the price it is
     * listed at, which place() then pays. What is held counts as covering by the dry ground it adds on linked land (linkedSqFt()), as groundFor() counts
     * what it plans. Null when ASSEMBLE_MOST offers or the bare ground on the shelf cannot cover the lack, or no rehearsal can be made.
     */
    static List<LandParcel> assembled(Game game, double lack, List<LandParcel> listed) {
        LandManager.Rehearsal rehearsal = game.getLandManager().rehearse(game.getPopulationManager().getPopulation());
        if (rehearsal == null) return null;
        List<LandParcel> held = new ArrayList<>();
        double sqFt = 0;
        for (LandParcel o : listed) {
            LandParcel p = rehearsal.hold(o.getId());
            if (p == null) return null;
            held.add(p);
            sqFt += linkedSqFt(p);
        }
        while (lack - sqFt > 0) {
            if (held.size() >= ASSEMBLE_MOST) return null;
            LandParcel o = shortcutOffer(rehearsal.market(), lack - sqFt, Set.of());
            LandParcel p = o == null ? null : rehearsal.hold(o.getId());
            if (p == null) return null;
            held.add(p);
            sqFt += linkedSqFt(p);
        }
        return held;
    }

    /**
     * The same whole-parcel selection for a projected shortage, omitting already bought offers. When the listing standing runs out
     * short of it (PW3, REV-PW2: a young city's offers hold a few acres each, a coal plant asks 200), the rest is bought offer by offer
     * as each purchase lists the place's next (LandManager.buyParcel()), so long as the offers it would take, at the planned ones' average
     * size, are no more than ASSEMBLE_MOST - and then bought on a rehearsal (assembled()) that says whether bare ground within ASSEMBLE_MOST offers
     * covers it and what the whole offers cost; null past that, where they cannot, or with no bare offer at all.
     */
    static Ground groundFor(Game game, double lack, Set<Integer> alreadyTaken) {
        if (!(lack > 0)) return Ground.NONE;
        List<LandParcel> picks = new ArrayList<>();
        Set<Integer> taken = new HashSet<>(alreadyTaken);
        double got = 0;
        while (lack - got > 0) {
            LandParcel o = shortcutOffer(game, lack - got, taken);
            if (o == null) break;
            picks.add(o);
            taken.add(o.getId());
            got += linkedSqFt(o);
        }
        if (picks.isEmpty() || !(got > 0)) return null;
        List<Integer> ids = picks.stream().map(LandParcel::getId).toList();
        double cash = game.isLandPaidFromVault() ? game.landTopUpLocal(ids) : game.landPriceLocal(ids);
        double more = Math.max(0, lack - got);
        if (more > 0) {
            double offers = Math.ceil(more / (got / picks.size()));
            if (picks.size() + offers > ASSEMBLE_MOST) return null;
            if (alreadyTaken.isEmpty()) {
                // ...the whole offers past the listing at their own prices, exactly what place() pays (PW3, REV-PW3 #1): bought on a rehearsal, the city's
                // office and land untouched, the choices place() will make; none when no offers cover the lack.
                List<LandParcel> held = assembled(game, lack, picks);
                if (held == null) return null;
                cash = game.landCashFor(held);
            } else {
                // ...a projection past offers not yet bought (AdviceValueOracle's stack): no purchase is rehearsed for ground only estimated, and its cash is not read.
                cash += more * game.getLandManager().getOfficePricePerSqFt();
            }
        }
        return new Ground(List.copyOf(picks), cash, picks.size() == 1 && linkedSqFt(picks.get(0)) >= lack, more);
    }

    /** An offer's dry ground that is room for the order, square feet: its whole dry ground (getSizeSqFt()) less what of it is on a landmass the city has not linked (ET5; LandParcel.getUnlinkedDryKm2()); the whole of it for an offer with none. */
    private static double linkedSqFt(LandParcel o) {
        return o.getUnlinkedDryKm2() > 0 ? Math.max(0, o.getSizeSqFt() - o.getUnlinkedDryKm2() * LandManager.SQ_FT_PER_KM2) : o.getSizeSqFt();
    }

    /**
     * The ground n of a building lack, in square feet: what they need past
     * what is free (0.7.101) - only the order's own ground. From 0.7.77 to
     * 0.7.100 it counted from what the city owns less what its buildings use,
     * which a city whose buildings use more than it owns has below nothing
     * (Jerus's at month 416), so its first order bought the city's whole
     * deficit: 5.66M sq ft, $432.8M of land, for a $45.8M road
     * (runs/fixN5-notes.md). Jerus (decision A5, 2026-10-10): buy only the
     * order's own ground. Such a city's order on ground of its own could not
     * be placed (Game.buildStack()'s NO_LAND, LandManager.canAllocate() reading
     * free ground from what is owned less what is used), so there it buys
     * none and says why (groundFor(), groundWords(); star P2-7).
     */
    public static double lacks(Game game, BuildingsTemplate t, long n) {
        // ...a works's on any dry ground (Game.groundUse(), ET2, ET4: a run on every class); every building the city builds on flat and foothill, as ever.
        return game.landNeededFor(t, n) - freeGround(game, t);
    }

    /** The ground the city may build one of these on without buying (RG1): free for anyone, and for a Wind or Solar Farm what the farmland reserve holds too while one stands (LandManager.reserveKeyOf()). */
    static double freeGround(Game game, BuildingsTemplate t) {
        LandManager land = game.getLandManager();
        String reserve = land.reserveKeyOf(t);
        return reserve == null ? land.freeForAnyone(Game.groundUse(t)) : land.freeFor(reserve, Game.groundUse(t));
    }

    /** How much more ground the city's buildings stand on than it owns, in square feet (0.7.101): 0 for a city within its ground. Since ET5 the ground it may stand on: the linked landmasses' (LandManager.getLinkedOwnedSqFt()), not the island ground across the water. */
    public static double overFull(Game game) {
        LandManager land = game.getLandManager();
        return Math.max(0, land.getLinkedAllocatedSqFt() - land.getLinkedOwnedSqFt());
    }

    /**
     * The offer Build's land shortcut would buy for `lackSqFt` of dry ground,
     * the offers in `taken` passed over, bare ground only: the cheapest whose
     * dry ground covers it, the nearer on a tie (Game.bestOffer()'s shortfall
     * rule); none covering, the most dry ground a dollar not mostly sea, the
     * nearer on a tie (its best value, here whether the cash affords it or
     * not: the order may borrow); null with no bare offer left.
     */
    public static LandParcel shortcutOffer(Game game, double lackSqFt, Set<Integer> taken) {
        return shortcutOffer(game.getLandManager().getMarket(), lackSqFt, taken);
    }

    /** ...on any office: the city's own, or a rehearsal's copy of it (assembled()). */
    static LandParcel shortcutOffer(LandMarket market, double lackSqFt, Set<Integer> taken) {
        // ...by buildable ground, preparation counted (ET3, spec-earth2-terrain 5.2): the flat and foothill must cover
        // the lack, offers rank by price with their foothill prepared, and the best value is the buildable ground a
        // dollar while any offer in the running has some. All flat, every one of these is the dry figure itself.
        LandParcel cheapest = null, best = null;
        List<LandParcel> running = new ArrayList<>();
        for (LandParcel p : market.getListing()) {
            if (taken.contains(p.getId()) || !LandMarket.bareGround(p) || !(p.getSizeSqFt() > 0)) continue;
            if (LandMarket.buildableSqFt(p) >= lackSqFt && (cheapest == null
                    || LandMarket.beats(market.priceWithPrepUsd(cheapest), market.priceWithPrepUsd(p))
                    || (LandMarket.tied(market.priceWithPrepUsd(p), market.priceWithPrepUsd(cheapest)) && market.nearer(p, cheapest)))) cheapest = p;
            if (!p.isMostlySea()) running.add(p);
        }
        boolean byBuildable = LandMarket.anyBuildable(running);
        for (LandParcel p : running) {
            if (best == null || LandMarket.beats(market.rankPerUsd(p, byBuildable), market.rankPerUsd(best, byBuildable))
                    || (LandMarket.tied(market.rankPerUsd(p, byBuildable), market.rankPerUsd(best, byBuildable)) && market.nearer(p, best))) best = p;
        }
        return cheapest != null ? cheapest : best;
    }

    /** An order's wait for n: a paving's on the Paved Road site, a building's in the queue (a sea terminal's quoted on the landmass the rule gives it, as buildStack() is asked, ET5). */
    static double wait(Game game, BuildAdvice.Suggestion s, long n) {
        Game.BuildQuote q = s.paving() ? game.quotePave(n) : game.quoteBuildOn(s.template(), n, Landmasses.RULE);
        return q == null ? Double.NaN : q.months;
    }

    /** What n of the order costs: Game.quoteBuildOn() by the rule (ET5; Game.quoteBuild() for everything but a sea terminal), or Game.quotePave() for a paving. */
    static double total(Game game, BuildAdvice.Suggestion s, long n) {
        Game.BuildQuote q = s.paving() ? game.quotePave(n) : game.quoteBuildOn(s.template(), n, Landmasses.RULE);
        return q == null ? Double.POSITIVE_INFINITY : q.total;
    }

    private void hold(BuildAdvice.Measure m, BuildAdvice.Suggestion s, Cut cut, long wanted, String line, Payback pb) {
        hold(m, s, cut, wanted, MoneyText.text(line), pb);
    }

    private void hold(BuildAdvice.Measure m, BuildAdvice.Suggestion s, Cut cut, long wanted, MoneyText line, Payback pb) {
        held.add(line);
        steps.add(new Step(m, Outcome.HELD, s.paving() ? ConstructionControl.PAVE_FROM + ", paved" : s.template().getName(),
                wanted, 0, cut, 0, 0, 0, List.of(), 0, pb));
    }

    /** Whether this pass has said why over the limit it builds nothing: the first such line says it whole, the rest in short (0.7.81). */
    private boolean overSaid;

    /** A share of GDP as the card writes it: "262%", "7%", "0%", and a place under a tenth: "0.4%", "7.2%". */
    public static String gdpShare(double share) {
        double pct = share * 100;
        boolean whole = Math.abs(pct - Math.rint(pct)) < 1e-9;
        return share < .1 && !whole ? String.format("%.1f%%", pct) : String.format("%.0f%%", pct);
    }

    /** Why the money pays for none: one more and (0.7.77) the ground it lacks - over the limit, or a bond that would cross it (0.7.81). */
    private String debtWords(MoneyText.Writer w, Game game, BuildAdvice.Suggestion s, Ground ground) {
        return debtWords(w, game, () -> total(game, s, 1), "one", ground);
    }

    /** ...for an order that is not a suggestion's (AL1: an island's link): its price, asked only where the words need it, and what it is called ("one", "the link"). */
    private String debtWords(MoneyText.Writer w, Game game, java.util.function.DoubleSupplier price, String what, Ground ground) {
        String one = ground.offers().isEmpty() ? what : what + " and the " + LandManager.areaWords(ground.sqFt())
                + " of ground it lacks (" + w.amount(ground.cash()) + ")";
        double now = ratio(game);
        if (!(now <= debtLimit)) {
            String owes = Double.isFinite(now) ? "the city owes " + gdpShare(now) + " of a year's GDP, over your limit of "
                    + gdpShare(debtLimit) : "the city owes " + w.amount(debt(game)) + " and has no GDP recorded to set it against";
            if (cashAnyway) return owes + ", so it builds from the cash alone, and the cash over a month's tax is short of "
                    + one + ".";
            if (overSaid) return "over your debt limit, so it builds nothing.";
            overSaid = true;
            return owes + ", so it builds nothing and borrows nothing. Pay the debt down, raise the limit, or turn on Build"
                    + " from cash anyway.";
        }
        if (!(debtLimit > 0)) return "the cash over a month's tax is short of " + one + " and your debt limit is 0%, so it"
                + " borrows nothing.";
        double gap = gapFor(game, price.getAsDouble() + ground.cash());
        DebtQuote q = bondFor(game, gap, cap);
        if (q == null) return "the cash over a month's tax is short of " + one + " and no bond can be had.";
        double after = ratioAfter(game, q);
        if (!Double.isFinite(after)) return "the cash over a month's tax is short of " + one + " and the city has no GDP"
                + " recorded to borrow against.";
        return String.format("borrowing %s for %s would take the city's debt to %s of a year's GDP, past your"
                + " limit of %s.", w.amount(gap), one, gdpShare(after), gdpShare(debtLimit));
    }

    /** Why the cash pays for no first of a kind (0.7.101): built from the cash alone, and the cash over a month's tax short of one and its ground. */
    private String firstWords(MoneyText.Writer w, Game game, BuildAdvice.Suggestion s, Ground ground) {
        String one = ground.offers().isEmpty() ? "one" : "one and its ground";
        return "a first one where there is none is built from the cash, never on a bond, and the cash over a month's tax is "
                + w.amount(Math.max(0, spendable(game))) + ", short of " + one + " (" + w.amount(total(game, s, 1) + ground.cash())
                + ").";
    }

    /**
     * Why one would not pay back (0.7.104), with its figure: what each of
     * the residents it would cover pays the city a month and what each
     * already costs it, on average over its life, and what that leaves
     * against its running - nothing, or a share of it. One line of the
     * auto-build card's tooltip: at most 1,308 of the 1,349 px a tooltip
     * line has at the 1,389 window with the widest figures the money words
     * make (runs/fixP2b-notes.md).
     */
    static String paybackWords(MoneyText.Writer w, Payback p) {
        String leaves = String.format("it would not pay back: the %,.0f residents it would cover over its %d years pay the city ",
                p.covered(), BuildAdvice.LIFE_YEARS) + w.amount(p.paid()) + " a month each and cost it " + w.amount(p.costs())
                + " each, which leaves ";
        if (!(p.paid() > p.costs()) && !(p.prevented() > 0)) return leaves + "nothing for the " + w.amount(p.runs()) + " a month it runs at.";
        leaves += "including " + w.amount(p.prevented()) + " of prevented output loss, ";
        return leaves + w.amount(p.net()) + " a month, " + String.format("%.0f%%", 100 * p.share()) + " of the "
                + w.amount(p.runs()) + " it runs at.";
    }

    /* =====================================================================
       WHY NOTHING IS ORDERED (SW1, 2026-11-30)

       A measure short of its margin for which the pass orders nothing has a line in the inbox, and the line says why.

       WHY. Until SW1 every such line read "no building the city could staff would move it now", whatever the reason. OA1 found the
       line on the water of the ensemble's ZERO_HOT seed 6 for 24 months, at 39% to 44% served with $1M in the treasury, and took it
       at its word: the staffing test refusing every water card. It refused none. In every month of it a Water Treatment Plant stood
       on site, ordered the month its demand was warranted, its posts 88% to 99% filled at the city's rates, and the builders took
       two years over it: the outcome was AHEAD, and AHEAD was given NOTHING's words. On 0.9.229 two ensemble runs and 1,100 months of
       a third wrote 1,725 of these lines, for fourteen measures, and not one was for want of staff. A city that has a works on site is
       told which and when; one whose posts nobody is there to fill is told that; and the labour the test reads is the plant's own
       posts' at the city's fill, as the advice sizes it (BuildAdvice, STAFFED CAPACITY), so a town short of some of its trades is
       still sold the works for the staff it can get.
       ===================================================================== */

    /** The works of a measure's site its line names: those its first opening is read from (BuildAdvice.waitsFor(); the highways' site map holds the streets too). */
    static Map<BuildingsTemplate, Long> awaited(BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site) {
        Map<BuildingsTemplate, Long> works = new LinkedHashMap<>();
        for (Map.Entry<BuildingsTemplate, Long> e : site.entrySet())
            if (e.getValue() > 0 && BuildAdvice.waitsFor(m, e.getKey())) works.put(e.getKey(), e.getValue());
        return works;
    }

    /**
     * What is said of a measure short of its margin that the works on site are to cover (SW1): the works, and when the first of
     * them opens (BuildAdvice.firstCompletion(), the builders' own quote, as HW1's promise is made).
     */
    static String onSiteWords(Game game, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site) {
        StringBuilder works = new StringBuilder();
        long units = 0;
        for (Map.Entry<BuildingsTemplate, Long> e : awaited(m, site).entrySet()) {
            works.append(works.length() > 0 ? ", " : "").append(String.format("%,d ", e.getValue())).append(e.getKey().getName());
            units += e.getValue();
        }
        String them = units == 1 ? "it" : "them";
        double first = BuildAdvice.firstCompletion(game, m, site);
        long months = Double.isFinite(first) ? Math.max(1, Math.round(first)) : 0;
        String opens = months < 1 ? ", with no site output to open " + them + "."
                : (units == 1 ? ", opening in about " : ", the first opening in about ") + String.format("%,d", months)
                        + (months == 1 ? " month." : " months.");
        return m.label() + ": " + reading(game, m, new LinkedHashMap<>()) + "; nothing more is ordered while " + works + " on site "
                + (units == 1 ? "is" : "are") + " to cover it" + opens;
    }

    /**
     * Why nothing is ordered for a measure short of its margin that nothing on site covers (SW1): water past the fresh water the
     * city owns, with no sea or none it can treat; posts nobody is there to fill; no building that moves it; or no order due yet.
     */
    static String nothingWords(Game game, BuildAdvice.Measure m) {
        String said = m.label() + ": " + reading(game, m, new LinkedHashMap<>()) + "; ";
        List<BuildingsTemplate> known = game.getBuildingManager().getKnownTemplates();
        boolean moves = false;
        BuildingsTemplate unstaffed = null, sea = null;
        double[] fill = game.getPopulationManager().getJobFillRate();
        boolean freshSpent = m.kind() == BuildAdvice.Kind.WATER && freshSpent(game);
        for (BuildingsTemplate t : known) {
            if (!m.serves(t)) continue;
            NewUnit u = NewUnit.of(game, t, 1);
            if (m.kind() == BuildAdvice.Kind.WATER && t.isSeaWater()) sea = t;
            if (freshSpent && t.isFreshWater()) continue;
            if (BuildAdvice.unit(game, m, u) > 0) moves = true;
            else if (unstaffed == null && BuildAdvice.built(game, m, u) > 0 && !(BuildAdvice.staffing(game, u, 1, fill) > 0)) unstaffed = t;
        }
        if (moves) return said + "no order for it is due yet.";
        if (freshSpent && !(game.getLandManager().getSeaKm2() > 0)) {
            return said + "the fresh water the city owns is all treated and it owns no sea. Buy land with a lake, a river or coast.";
        }
        if (freshSpent && (sea == null || !game.hasCoastFor(sea, 1))) {
            return said + "the fresh water the city owns is all treated and no works that treats the sea can stand on its shore now."
                    + " Buy land with a lake or a river.";
        }
        if (unstaffed != null) {
            return said + "no building the city could staff would move it now: nobody is there to fill a post of a "
                    + unstaffed.getName() + ".";
        }
        return said + "no building the city could order would move it now.";
    }

    /** Whether the fresh water the city owns is all treated (SW1): what is left under the limit is no more than the least a known fresh works draws itself, so one more would add nothing. */
    private static boolean freshSpent(Game game) {
        double left = game.getServicesManager().getUtilitiesHandler().getFreshHeadroom(), own = Double.POSITIVE_INFINITY;
        for (BuildingsTemplate t : game.getBuildingManager().getKnownTemplates())
            if (t.isFreshWater()) own = Math.min(own, NewUnit.of(game, t, 1).getWaterConsumption());
        return !(left > (Double.isFinite(own) ? own : 0));
    }

    static String cutWords(Cut cut, long wanted, long n) {
        if (n >= wanted) return "";
        switch (cut) {
            case BUILDERS: return " (" + wanted + " wanted; " + n + " open inside a year)";
            case GROUND:   return " (" + wanted + " wanted; the ground to be had for " + n + ")";
            case PAYBACK:  return " (" + wanted + " wanted; " + n + " pay back)";
            case DEBT:    return " (" + wanted + " wanted; " + n + " within the debt limit)";
            case CASH:     return " (" + wanted + " wanted; " + n + " the cash pays for, over the debt limit)";
            case WIRES:    return " (" + wanted + " wanted; " + n + " the wires will carry by then)";
            default:       return "";
        }
    }

    /** A measure's figure as the Build tab reads it: served for a served gauge, its own reading for the rest. */
    public static String reading(Game game, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> added) {
        if (BuildAdvice.isServed(m)) return CityNeeds.servedPct(BuildAdvice.served(game, m, added)) + " served";
        double f = BuildAdvice.figure(game, m, added);
        switch (m.kind()) {
            case DEATH:  return String.format("%,.0f dead waiting", f);
            case PLOTS:  return String.format("%,.0f months of plots", f);
            case POLICE: return String.format("crime %.2f× Canada's", f);
            case CELLS:  return String.format("%,.0f caught with no cell", f);
            case PORT:   return String.format("%,.0f t a month with no berth", f);
            default:     return String.format("%.2f", f);
        }
    }

    /* =====================================================================
       THE CAP AND THE OPEN ASKS (CD2, slice 6; D28 and D30)

       Jerus, 2026-10-12, asked what happens to the sales nobody presses; his
       answers are D28 to D30 (spec-city-debt.md, 4.5).

       THE CAP (D28, "each its own"): the highest yield the builder's bonds
       take over fair - a point by default, another tail or a yield, or Fill
       it. It is its own setting, saved with the builder (State.cap), and not
       the rollover's. Every bond the builder sells, for an order or for an
       ask, is an auction at it.

       AN OPEN ASK (D30, "stays open the ask until money raised, and what
       already raised plus cash can be used"). The pass walks the advice's
       ranking for a measure past what the money cannot pay for. Where it
       reaches the end with no building paid for, and the first card the money
       refused was refused because its bond came up SHORT - the bids did not
       reach the gap at the builder's cap, with the debt limit not the reason -
       the ask is opened for that card, one building and its ground (the
       smallest order, because it is what a count cut to the money came down
       to): the bond is sold for what it will sell, the money raised is kept
       in the treasury, and the order is NOT placed - nothing is ever ordered
       on money not raised. From then on, each month BEFORE the pass ranks
       anything new (pass()), every open ask is offered again at the builder's
       cap for what is still to raise (reoffer()); when what it has raised
       plus the spendable cash covers the order, the order is placed on the
       same path as any other (place(), nothing more borrowed).

       WHAT IS RAISED IS THE ORDER'S: spendable() takes open asks' raised
       money off what other orders may spend, so the builder spends it on
       nothing else; the treasury's other bills may still draw on the cash, as
       on any cash, and an ask's earmark is only what is left of it
       (spendableFor(), held()). A measure with an open ask is not stepped: one
       ask a measure, and its order waits for its money rather than ordering
       again.

       THE PROCEEDS PAY THE WORKS (OA1, 2026-11-25), as a fenced fund pays
       them. An ask is covered (covered()) once its bond's proceeds, or what
       the treasury holds for it where that is more - its proceeds still in
       the cash, which the reserve is not taken out of, and the cash over the
       reserve beside them (spendableFor(), held()) - reach the order's cost.
       Where the month's bills have drawn the cash under the proceeds, the
       order is paid from them all the same, and the treasury goes under by
       what the bills drew, as far as the central bank advances
       (Game.allowProceeds(), payable()): the deficit a fenced fund would have
       left on the overdraft. What is still to raise (stillToRaise()) is the
       cost less the proceeds, so the paper is never sold twice; where the
       central bank advances no more, the ask waits, selling nothing, and is
       withdrawn once open PROCEEDS_WAIT_MONTHS. Until OA1 the reserve came
       out of the proceeds and the order waited for the cash to hold its cost,
       and an ask whose sales had passed its cost could neither place, sell
       nor be withdrawn: PW3's ensemble held a Water Treatment Plant on its
       raised bond for 135 months (docs/queue/OA1-notes.md). A real city's
       bond proceeds are restricted to the works they were raised for (GASB
       54), and a tax-exempt issue's issuer must expect to bind 5% of them
       within six months and spend 85% within three years to keep its
       temporary period (26 CFR 1.148-2(e)(2)).

       WITHDRAWN when the advice no longer ranks the order (the measure is
       ahead without it, or its building has dropped out of the ranking, or it
       no longer pays back), when the next sale would take the city's debt past
       the limit, or on the player's word (withdraw()): the log and the inbox
       say that what was raised stays in the treasury, because the paper is
       sold and cannot be unsold. Saved (State.asks), so a reloaded city goes
       on with it.
       ===================================================================== */

    /** The highest yield the builder's bonds take (D28): fair plus a point by default. */
    private Auction.Cap cap = Auction.Cap.DEFAULT;

    /** The builder's own cap. */
    public Auction.Cap getCap() { return cap; }

    /** The cap, as the panel's chips set it; the change is a decision. */
    public void setCap(Auction.Cap cap, DecisionLog decisions) {
        Auction.Cap v = cap == null ? Auction.Cap.DEFAULT : cap;
        if (CapSetting.same(this.cap, v)) return;
        this.cap = v;
        if (decisions != null) decisions.record(DecisionLog.CONSTRUCTION,
                "Automatic building's cap to " + CapSetting.words(v));
    }

    /**
     * One order whose bond sold short and which waits for its money (D30): the
     * measure by its label, the building by its name and template id (-1 and
     * paving for the gravel roads' paving), how many, what the order costs
     * with its ground as last priced, what its bond sales have raised for it
     * and the treasury holds, what is still to raise, and the month it opened.
     * Plain public fields, because it is saved as it stands (State.asks).
     */
    public static final class OpenAsk {
        public String measure;
        public String building;
        public int templateId = -1;
        public boolean paving;
        public long count;
        public double cost;
        public double raised;
        public double toRaise;
        public int month;

        public OpenAsk() { }

        public String measure()  { return measure == null ? "" : measure; }
        public String building() { return building == null ? "" : building; }
        public boolean paving()  { return paving; }
        public long count()       { return count; }
        /** What the order costs, its ground with it, as last priced. */
        public double cost()     { return cost; }
        /** What its bond sales have raised for it. */
        public double raised()   { return raised; }
        /** What is still to raise. */
        public double toRaise()  { return toRaise; }
        /** The month it opened in. */
        public int monthOpened() { return month; }
        /** How many months it has been open at `now`. */
        public int monthsOpen(int now) { return Math.max(0, now - month); }
    }

    /** The open asks, oldest first; at most one a measure. */
    private final List<OpenAsk> asks = new ArrayList<>();

    /** What the asks did at the last pass, a line each time one opened, was placed or was withdrawn: for the inbox (not saved, as bought is). */
    private final List<MoneyText> asked = new ArrayList<>();

    /** The open asks, for the panel: the order, what is raised, what is to raise, the months open. */
    public List<OpenAsk> asks() { return Collections.unmodifiableList(asks); }

    /** What the last pass did with the asks, a line an event; empty when nothing happened. */
    public List<String> asked() { return asked.stream().map(MoneyText::render).toList(); }

    List<MoneyText> askedWords() { return Collections.unmodifiableList(asked); }

    /** The ask open for a measure, or null. */
    OpenAsk askFor(BuildAdvice.Measure m) {
        for (OpenAsk a : asks) if (a.measure().equals(m.label())) return a;
        return null;
    }

    /** Whether an ask is open for the measure of this label. */
    private boolean askOpenFor(String label) {
        for (OpenAsk a : asks) if (a.measure().equals(label)) return true;
        return false;
    }

    /**
     * What the treasury holds for one ask's order right now: its own proceeds
     * as far as the cash still holds them, the reserve not taken out of them,
     * and the cash over the reserve beside every ask's proceeds
     * (spendableFor(), OA1); never under nothing (an overdraft is the
     * treasury's, not a debt of the order's). The month's bills may draw the
     * proceeds, and then this is only what is left; the order is paid from
     * its proceeds all the same (funded(), covered()).
     */
    double held(Game game, OpenAsk own) {
        return Math.max(0, spendableFor(game, own));
    }

    /** Everything open asks have raised: the money the builder holds for their orders. */
    public double askedRaised() {
        double sum = 0;
        for (OpenAsk a : asks) sum += Math.max(0, a.raised);
        return sum;
    }

    /**
     * The player withdraws an ask (the panel's button): what was raised stays
     * in the treasury, and the log says so. False for an index that is not an
     * open ask.
     */
    public boolean withdraw(int index, DecisionLog decisions) {
        if (index < 0 || index >= asks.size()) return false;
        withdrawAsk(asks.get(index), "you withdrew it", decisions);
        return true;
    }

    /** ...with no decision recorded. */
    public boolean withdraw(int index) {
        return withdraw(index, null);
    }

    /** Takes an ask off the books and says why; what it raised is the treasury's. */
    private void withdrawAsk(OpenAsk a, String why, DecisionLog decisions) { withdrawAsk(a, why, decisions, decisions != null); }

    /** ...and records a decision where the withdrawal was one. */
    private void withdrawAsk(OpenAsk a, String why, DecisionLog decisions, boolean decided) {
        asks.remove(a);
        MoneyText.Writer w = new MoneyText.Writer();
        MoneyText line = w.keep(String.format("Automatic building withdrew its ask for %s (%s): %s. %s", a.building(), a.measure(), why,
                a.raised > 0 ? w.amount(a.raised) + " it raised stays in the treasury: the paper is sold and cannot be unsold."
                        : "Nothing had been raised, so nothing was borrowed for it."));
        asked.add(line);
        GameLog.note(line.render(decisions == null ? Currency.writing() : decisions.ours()));
        if (decided) decisions.record(DecisionLog.CONSTRUCTION,
                "Withdrew automatic building's ask for " + a.building() + " (" + a.measure() + ")");
    }

    /** A card the money refused because its bond came up short at the builder's cap: the card, its words, what one costs with its ground, the gap past the spendable cash, and the short quote. */
    private record Askable(BuildAdvice.Suggestion s, String name, double cost, double gap, DebtQuote quote) { }

    /** The ask for one of a card, if its bond for the gap comes up short at the cap and the sale itself would stay within the limit; null where something else refused it. */
    private Askable askableFor(Game game, BuildAdvice.Suggestion s, String name, Ground one) {
        double cost = total(game, s, 1) + one.cash();
        double gap = cost - spendableFor(game, null);
        if (!(gap > 0)) return null;
        DebtQuote q = bondQuote(game, gap, cap);
        if (q == null || !q.isShort()) return null;
        if (ratioAfter(game, q) > debtLimit) return null;
        return new Askable(s, name, cost, gap, q);
    }

    /** What an offer of the bond raised, and the quote it was. */
    private record Sold(DebtQuote quote, double raised) { }

    /** Offers `need` of cash on the bond at the builder's cap and books what sells, for an ask: the money raised is the ask's. */
    private Sold sell(Game game, OpenAsk ask, double need) {
        DebtQuote q = bondQuote(game, need, cap);
        double got = 0;
        if (q != null && !q.isEmpty()) {
            double before = game.getCash();
            game.handleLongBondForCash(need, Game.BUILD_BOND_YEARS, game.fundingLot("Term"), cap);
            got = game.getCash() - before;
            bonds++;
            borrowed += got;
        }
        ask.raised += got;
        return new Sold(q, got);
    }

    /** A bond the builder sold, entered for the time skip's report (TimeSkipReport.AutoSale). */
    private void noteSale(Game game, DebtQuote q, double raisedCash, double heldOpen) {
        if (q == null || q.auction() == null || q.auction().isEmpty()) return;
        Auction.Result r = q.auction();
        // A tiny sale is no sale (Game.isTinySale()): its quote is empty, and what the bids would have bought was not sold.
        game.noteAutoSale(new TimeSkipReport.AutoSale("Automatic building", game.getMonth(),
                Game.BUILD_BOND_YEARS + "-year bond", r.ask().face(), q.isEmpty() ? 0 : r.sold(), raisedCash, r.stop(), r.tail(), r.cover(),
                r.shortSale(), r.ceiling(), 0, 0, heldOpen));
    }

    /** Where an ask stands, for the inbox and the card: its bond, what is raised and what is to raise. */
    private String askWords(Game game, MoneyText.Writer w, OpenAsk a, DebtQuote q, double held) {
        String cap_ = q != null && q.auction() != null
                ? String.format(" at its cap of %.2f%% (%s)", q.auction().ceiling() * 100, CapSetting.words(cap))
                : " at its cap (" + CapSetting.words(cap) + ")";
        if (a.raised >= a.cost - fundingTolerance(game, a.cost)) {
            // Raised in full, and the treasury cannot pay it today (OA1): nothing more is sold, and its end is set.
            return String.format("%s: the %d-year bond for %d %s raised %s of the %s the order costs, but the treasury holds only"
                            + " %s for it now - the month's bills have drawn the rest, and the central bank advances no more:"
                            + " nothing more is borrowed for it, and the order waits for the treasury to pay it, and the ask is"
                            + " withdrawn once it has been open %d months.",
                    a.measure(), Game.BUILD_BOND_YEARS, a.count, a.building(), w.amount(a.raised), w.amount(a.cost),
                    w.amount(Math.max(0, held)), PROCEEDS_WAIT_MONTHS);
        }
        return String.format("%s: the %d-year bond for %d %s sold short%s; %s raised of the %s the order costs, %s still to"
                        + " raise. The order waits for the money and the ask is offered again every month.",
                a.measure(), Game.BUILD_BOND_YEARS, a.count, a.building(), cap_, w.amount(a.raised), w.amount(a.cost), w.amount(a.toRaise));
    }

    /**
     * Opens the ask for a card (D30): sells the bond for what it will sell,
     * keeps the money for the order, and holds the measure on it. False where
     * the measure already has one.
     */
    private boolean openAsk(Game game, BuildAdvice.Measure m, Askable a) {
        if (askFor(m) != null) return false;
        OpenAsk ask = new OpenAsk();
        ask.measure = m.label();
        ask.building = a.name();
        ask.paving = a.s().paving();
        ask.templateId = a.s().paving() ? -1 : a.s().template().getId();
        ask.count = 1;
        ask.cost = a.cost();
        ask.month = game.getMonth();
        asks.add(ask);
        Sold sold = sell(game, ask, a.gap());
        ask.toRaise = stillToRaise(game, ask);
        noteSale(game, sold.quote(), sold.raised(), ask.toRaise);
        MoneyText.Writer w = new MoneyText.Writer();
        String words = askWords(game, w, ask, sold.quote(), held(game, ask));
        MoneyText line = w.keep(words);
        GameLog.note("Automatic building: " + line.render(game.getCurrency()));
        asked.add(w.keep("Automatic building opened an ask. " + words));
        hold(m, a.s(), Cut.DEBT, a.s().count(), line, null);
        return true;
    }

    /** The advice's card for an ask's building, walking the ranking as the pass walks it; null where the advice no longer ranks it. */
    private BuildAdvice.Suggestion cardFor(Game game, List<CityNeeds.Need> all, BuildAdvice.Measure m, OpenAsk a) {
        Set<BuildingsTemplate> skip = new HashSet<>();
        boolean noPaving = false;
        for (int guard = 0; guard < 64; guard++) {
            BuildAdvice.Suggestion c = BuildAdvice.suggestFor(game, rowFor(all, m), m, game.getCash(),
                    game.getLandManager().getAvailableSqFt(), slack, skip, noPaving);
            if (c == null || c.count() < 1 || !orderable(c.template())) return null;
            if (c.paving() ? a.paving : !a.paving && c.template().getId() == a.templateId) return c;
            if (c.paving()) noPaving = true; else skip.add(c.template());
        }
        return null;
    }

    /**
     * An open ask, in the month's need-ranked pass (D30): still
     * the advice's order? then its cost as priced now, what is raised and the
     * spendable cash against it; covered, the order is placed (nothing more
     * borrowed); not, the bond is offered again at the cap for what is still
     * to raise, and the order is placed that month if that covers it. An ask
     * the advice no longer ranks, or one whose next sale would cross the debt
     * limit, or one raised in full that the treasury cannot pay once open PROCEEDS_WAIT_MONTHS, is withdrawn, and what it raised stays.
     */
    private void reoffer(Game game, List<CityNeeds.Need> all, List<BuildAdvice.Measure> kept, OpenAsk a) {
        BuildAdvice.Measure m = null;
        for (BuildAdvice.Measure k : kept) if (k.label().equals(a.measure())) { m = k; break; }
        if (m == null) {
            withdrawAsk(a, "its measure is no longer one the builder keeps", null);
            return;
        }
        BuildAdvice.Suggestion c = cardFor(game, all, m, a);
        if (c == null) {
            String why = BuildAdvice.maintained(game, m, pendingCapacity(game, m), BuildAdvice.opening(game, 0, slack))
                    ? "what stands and what is on site keep " + m.label() + " ahead of its margin without it"
                    : "the advice no longer ranks it for " + m.label();
            withdrawAsk(a, why, null);
            return;
        }
        long n = Math.max(1, Math.min(a.count, c.count()));
        BuildingsTemplate t = c.paving() ? null : c.template();
        if (!c.paving() && paysBackFirst(m, t) && !payback(game, m, c, n).paysBack()) {
            withdrawAsk(a, "it would no longer pay back", null);
            return;
        }
        long askedCount = n;
        Cut cut = Cut.NONE;
        MoneyText.Writer w = new MoneyText.Writer();
        // THE WIRES WITH THE POWER (REV-PW9-G 1): a plant whose bond has raised its cost is placed no further past its wires than one
        // the step orders, the wires short of it ordered first; until they carry it, its ask stays open and keeps what it raised.
        if (m.kind() == BuildAdvice.Kind.POWER) {
            wiresStepped = false;
            long carried = wiresCarry(game, all, kept, c, n);
            if (carried < n) {
                n = carried;
                cut = Cut.WIRES;
                if (n == 0) {
                    hold(m, c, Cut.WIRES, askedCount, w.keep(m.label() + ": the ask for " + askedCount + " " + a.building() + " has "
                            + w.amount(a.raised) + " raised; the plants standing and on site already serve all the load the wires"
                            + " will carry by its opening, and the wires to carry more could not be ordered with it."), null);
                    return;
                }
            }
        }
        CrewLimit crews = crewLimit(game, kept, m, c, n);
        if (crews.count() < n) {
            crewHolds.put(m.label(), crews.service());
            n = crews.count();
            cut = Cut.BUILDERS;
            if (n == 0) {
                hold(m, c, Cut.BUILDERS, askedCount, crewWords(m, crews.service()), null);
                return;
            }
        }
        // ...and the wires read again for the count the builders left, from its own commissioning (REV-PW9-G's second look).
        long wired = wiresFinal(game, c, n);
        if (wired < n) {
            n = wired;
            cut = Cut.WIRES;
            if (n == 0) {
                hold(m, c, Cut.WIRES, askedCount, w.keep(m.label() + ": the ask for " + askedCount + " " + a.building() + " has "
                        + w.amount(a.raised) + " raised; the plants standing and on site already serve all the load the wires"
                        + " will carry by its opening, and the wires to carry more could not be ordered with it."), null);
                return;
            }
        }
        Ground ground = c.paving() ? Ground.NONE : groundFor(game, t, n);
        if (ground == null) {
            // No bare ground to be had for it today: it waits, as it would wait for the money.
            hold(m, c, Cut.GROUND, n, w.keep(m.label() + ": the ask for " + n + " " + a.building() + " has "
                    + w.amount(a.raised) + " raised, and no ground can be had for it today."), null);
            return;
        }
        a.count = n;
        a.cost = total(game, c, n) + ground.cash();
        DebtQuote q = null;
        // Covered already: what it raised and the spendable cash are there to pay for the order.
        if (!covered(game, a)) {
            double need = stillToRaise(game, a);
            if (need > 0) {
                // Offered again at the cap for what is still to raise - unless the sale would cross the limit.
                q = bondQuote(game, need, cap);
                if (!within(game) || !(debtLimit > 0) || (q != null && ratioAfter(game, q) > debtLimit)) {
                    withdrawAsk(a, "the debt limit closed on it: another sale would take the city's debt to "
                            + (q == null ? gdpShare(ratio(game)) : gdpShare(ratioAfter(game, q))) + " of a year's GDP, past your limit of "
                            + gdpShare(debtLimit), null);
                    return;
                }
                Sold sold = sell(game, a, need);
                q = sold.quote();
                noteSale(game, q, sold.raised(), stillToRaise(game, a));
            }
        }
        if (covered(game, a)) {
            java.util.NavigableMap<Double, Double> wiresNeeded = wiresReliedFor(game, c, n);
            if (place(game, m, c, a.building(), askedCount, n, cut, ground, null, null, a)) {
                promiseWires(game, wiresNeeded);
                asks.remove(a);
                asked.add(w.keep(String.format("Automatic building placed its order for %d %s (%s) after %d month%s: the %s its ask"
                        + " raised and the spendable cash covered it.", n, a.building(), m.label(),
                        a.monthsOpen(game.getMonth()), a.monthsOpen(game.getMonth()) == 1 ? "" : "s", w.amount(a.raised))));
            }
            return;
        }
        // Raised in full, and the treasury cannot pay it today: the month's bills spent the proceeds and the central bank advances
        // no more. It sells nothing more and waits, and its end is set: open PROCEEDS_WAIT_MONTHS, it is withdrawn (OA1, REV-OA1).
        if (funded(game, a) >= a.cost - fundingTolerance(game, a.cost) && a.monthsOpen(game.getMonth()) >= PROCEEDS_WAIT_MONTHS) {
            withdrawAsk(a, "its bond raised the order's cost, but the month's bills have spent the proceeds and the central bank"
                    + " advances no more, so the treasury cannot pay the order", null);
            return;
        }
        a.toRaise = stillToRaise(game, a);
        MoneyText line = w.keep(askWords(game, w, a, q, held(game, a)));
        GameLog.note("Automatic building: " + line.render(game.getCurrency()));
        hold(m, c, Cut.DEBT, c.count(), line, null);
    }

    /**
     * The most months an ask whose bond has raised its order's cost waits,
     * open, for a treasury that cannot pay it - the month's bills spent the
     * proceeds and the central bank advances no more - before it is
     * withdrawn: six, the term in which a tax-exempt issuer must reasonably
     * expect to bind 5% of a works's proceeds (26 CFR 1.148-2(e)(2)).
     */
    static final int PROCEEDS_WAIT_MONTHS = 6;

    /**
     * Whether an ask's order is paid for (OA1): its bond's proceeds, or what
     * the treasury holds for it beside them where that is more (funded()), at
     * least the order's cost as priced now, and the treasury able to pay it
     * today (payable()). This is the rule that places an order - never on
     * money that was not raised.
     */
    private boolean covered(Game game, OpenAsk a) {
        return funded(game, a) >= a.cost - fundingTolerance(game, a.cost) && payable(game, a.cost);
    }

    /**
     * What an ask's order is paid from (OA1): its bond's proceeds, which are
     * the works's whether or not the month's bills have drawn the cash under
     * them, or what the treasury holds for it (held(): the proceeds still in
     * the cash and the cash over the reserve beside them), whichever is more.
     */
    private double funded(Game game, OpenAsk a) {
        return Math.max(Math.max(0, a.raised), held(game, a));
    }

    /**
     * Whether the treasury can pay `total` today: its cash and, past it, what
     * the central bank still advances (Game.discretionaryRoom()). Where the
     * month's bills have drawn an ask's proceeds, its order takes the cash
     * under by what they drew, an overdraft (Game.allowProceeds()).
     */
    private static boolean payable(Game game, double total) {
        return total <= game.discretionaryRoom() + fundingTolerance(game, total);
    }

    /**
     * What an ask has still to raise: its order's cost less its proceeds, or
     * less what the treasury holds for it where that is more (funded()). The
     * paper is never sold twice, and an overdraft is the treasury's, not the
     * order's: what an ask sells in all is its order's cost, and a repricing.
     *
     * WHY (OA1, 2026-11-25): an ask whose sales had passed its cost waited for
     * the treasury to hold the cost over the reserve, and a treasury the bills
     * kept under it never did: the ask could neither place, sell nor be
     * withdrawn. In PW3's seeds it held a Water Treatment Plant from m267 to
     * the run's end at m402, its earmark keeping every other order of the
     * builder's waiting "for Water" (works orders flat at 70). Its order is
     * placed from the proceeds now (covered()). OA1's first mend sold again
     * what the bills drew instead, bounded only by the debt limit: a deficit
     * wider than the market sells at the cap then sold paper every month for
     * an order it never covered (REV-OA1).
     */
    private double stillToRaise(Game game, OpenAsk a) {
        return stillToRaise(game, a, a.cost);
    }

    private double stillToRaise(Game game, OpenAsk a, double cost) {
        return Math.max(0, cost - Math.max(Math.max(0, a.raised), spendableFor(game, a)));
    }

    /* =====================================================================
       THE SAVE
       ===================================================================== */

    /** What is saved, under one key (DataSave.autoBuild). */
    public static final class State {
        public boolean on;
        public double slack;
        /** The debt limit over a year of GDP (0.7.81): a save from before has none - its "debtLimit" was a share of revenue, which nothing reads now - and loads DEFAULT_DEBT_LIMIT; one at OLD_DEFAULT_DEBT_LIMIT, the default until 0.7.101, loads it too. */
        public Double debtToGdp;
        /** "Build from cash anyway" (0.7.81): off in a save from before. */
        public boolean cashAnyway;
        public List<Entry> log;
        public List<MoneyText> held;
        public int lastPass;
        public int orders;
        public long buildings;
        public double spent;
        public double borrowed;
        public int bonds;
        /** monthPaid() at the last PAID_MONTHS passes (0.7.104): a save from before has none - its "recent", the budget's revenue, is not read - and reads the month's until a pass records one. */
        public List<Double> paid;
        /** The ground bought for its orders (0.7.77): a save from before has none. */
        public double landSqFt;
        public double landSpent;
        public int landOffers;
        /** The cap its bonds take (CD2, D28), the mode by name and the tail or yield: a save without one reads the default, fair plus a point. */
        public CapSetting.Saved cap;
        /** The asks open when it was saved (CD2, D30): each its order, what it raised, what is to raise and the month it opened. */
        public List<OpenAsk> asks;
        /** What the last pass held back as not paying back (PT1-M3), for the advice's card: a save from before has none, and its cards say nothing until the next pass. */
        public List<PaybackHold> paybackHolds;
        /** Original first-completion dates for pending capacity, by service label (HW1). */
        public Map<String, Double> pendingUntil;
        /** The carry the wires pending plants relied on must reach by each month (PW9-G, REV-PW9-G 3 and its second look): {month, kW} pairs; a save from before has none, and no wires are kept for a plant it ordered. */
        public List<double[]> wiresPromised;
        /** Last-pass essential funding reasons for the advice cards. */
        public Map<String, String> fundingHolds;
        /** Reserve plans limited by an essential construction promise. */
        public Map<String, String> crewHolds;
    }

    public State toState() {
        State s = new State();
        s.on = on;
        s.pendingUntil = new LinkedHashMap<>(pendingUntil);
        s.wiresPromised = new ArrayList<>();
        for (Map.Entry<Double, Double> e : wiresDue.entrySet()) s.wiresPromised.add(new double[] {e.getKey(), e.getValue()});
        s.fundingHolds = new LinkedHashMap<>(fundingHolds);
        s.crewHolds = new LinkedHashMap<>(crewHolds);
        s.slack = slack;
        s.debtToGdp = debtLimit;
        s.cashAnyway = cashAnyway;
        s.log = SaveCopy.list(log, Entry::copy);   // UP1: copies - the entries are the log's own
        s.held = SaveCopy.list(held, MoneyText::copy);
        s.lastPass = lastPass;
        s.orders = orders;
        s.buildings = buildings;
        s.spent = spent;
        s.borrowed = borrowed;
        s.bonds = bonds;
        s.paid = new ArrayList<>(paidMonths);
        s.landSqFt = landSqFt;
        s.landSpent = landSpent;
        s.landOffers = landOffers;
        s.cap = CapSetting.save(cap);
        s.asks = new ArrayList<>();
        for (OpenAsk a : asks) s.asks.add(copyOf(a));
        s.paybackHolds = new ArrayList<>();
        for (PaybackHold h : paybackHolds) s.paybackHolds.add(new PaybackHold(h.measure, h.templateId, h.payback()));
        return s;
    }

    private static OpenAsk copyOf(OpenAsk a) {
        OpenAsk c = new OpenAsk();
        c.measure = a.measure;
        c.building = a.building;
        c.templateId = a.templateId;
        c.paving = a.paving;
        c.count = a.count;
        c.cost = a.cost;
        c.raised = a.raised;
        c.toRaise = a.toRaise;
        c.month = a.month;
        return c;
    }

    /** The orders, payback history and running costs in the new unit (Game, THE CURRENCY REFORM). */
    public void redenominate(double scale) {
        spent *= scale;
        borrowed *= scale;
        landSpent *= scale;
        for (Entry e : log) {
            e.cost *= scale;
            e.borrowed *= scale;
            e.landCost *= scale;
            if (e.why != null) e.why = e.why.scaled(scale);
        }
        held.replaceAll(line -> line.scaled(scale));
        bought.replaceAll(line -> line.scaled(scale));
        asked.replaceAll(line -> line.scaled(scale));
        // The payback compares this month's revenue per resident with the past year's average in the same unit (CUR1).
        paidMonths.replaceAll(paid -> paid * scale);
        runningNow.replaceAll((template, cost) -> cost * scale);
        standingNow.replaceAll((template, cost) -> cost * scale);
        for (OpenAsk a : asks) {
            a.cost *= scale;
            a.raised *= scale;
            a.toRaise *= scale;
        }
        for (PaybackHold h : paybackHolds) {
            h.runs *= scale;
            h.paid *= scale;
            h.costs *= scale;
            h.prevented *= scale;
        }
    }

    /** Puts a saved state back; null - a save from before 0.7.73 - is off, at the defaults, with nothing done; one from 0.7.73 to 0.7.80 keeps its switch and margin and reads the default limit, "Build from cash anyway" off; one from 0.7.81 to 0.7.100 at the old default, 60%, reads the new one (0.7.101), and any other limit stands on the new steps. */
    public void restore(State s) {
        pendingUntil.clear();
        wiresDue.clear();
        log.clear();
        held.clear();
        paybackHolds.clear();
        fundingHolds.clear();
        crewHolds.clear();
        bought.clear();
        asked.clear();
        asks.clear();
        steps.clear();
        linkSteps.clear();
        paidMonths.clear();
        if (s == null) {
            on = false;
            slack = DEFAULT_SLACK;
            debtLimit = DEFAULT_DEBT_LIMIT;
            cashAnyway = false;
            cap = Auction.Cap.DEFAULT;
            lastPass = orders = bonds = landOffers = 0;
            buildings = 0;
            spent = borrowed = landSqFt = landSpent = 0;
            return;
        }
        if (s.pendingUntil != null) for (Map.Entry<String, Double> e : s.pendingUntil.entrySet()) {
            if (e.getKey() != null && e.getValue() != null && Double.isFinite(e.getValue()) && e.getValue() >= 0)
                pendingUntil.put(e.getKey(), e.getValue());
        }
        if (s.wiresPromised != null) for (double[] due : s.wiresPromised)
            if (due != null && due.length == 2 && Double.isFinite(due[0]) && due[0] >= 0 && Double.isFinite(due[1]) && due[1] > 0)
                wiresDue.merge(due[0], due[1], Math::max);
        staircase();
        on = s.on;
        if (on && s.fundingHolds != null) for (Map.Entry<String, String> e : s.fundingHolds.entrySet())
            if (e.getKey() != null && e.getValue() != null) fundingHolds.put(e.getKey(), e.getValue());
        if (on && s.crewHolds != null) for (Map.Entry<String, String> e : s.crewHolds.entrySet())
            if (e.getKey() != null && e.getValue() != null) crewHolds.put(e.getKey(), e.getValue());
        slack = onSteps(s.slack, SLACK_MOST);
        // ...the old default, 60% (0.7.81 to 0.7.100), as the new one (star P2-5); any other limit stands, on the new steps.
        debtLimit = s.debtToGdp == null || Math.abs(s.debtToGdp - OLD_DEFAULT_DEBT_LIMIT) < 1e-9 ? DEFAULT_DEBT_LIMIT
                : onSteps(s.debtToGdp, DEBT_LIMIT_MOST, DEBT_STEP);
        cashAnyway = s.cashAnyway;
        cap = CapSetting.restore(s.cap);
        // The asks open when it was saved, one a measure; one with no order or with money that is not a number is dropped.
        if (s.asks != null) {
            for (OpenAsk a : s.asks) {
                if (a == null || a.measure == null || a.building == null || a.count < 1 || askOpenFor(a.measure)) continue;
                if (!Double.isFinite(a.cost) || !Double.isFinite(a.raised) || !Double.isFinite(a.toRaise)) continue;
                asks.add(copyOf(a));
            }
        }
        if (s.log != null) for (Entry e : s.log) if (e != null) log.add(e.copy());
        if (s.held != null) for (MoneyText h : s.held) if (h != null) held.add(h.copy());
        // ...and what the payback held back (PT1-M3); one with no measure or a figure that is not a number is dropped.
        if (s.paybackHolds != null) {
            for (PaybackHold h : s.paybackHolds) {
                if (h == null || h.measure == null || !Double.isFinite(h.runs) || !Double.isFinite(h.covered)
                        || !Double.isFinite(h.paid) || !Double.isFinite(h.costs)) continue;
                paybackHolds.add(new PaybackHold(h.measure, h.templateId, h.payback()));
            }
        }
        lastPass = s.lastPass;
        orders = s.orders;
        buildings = s.buildings;
        spent = s.spent;
        borrowed = s.borrowed;
        bonds = s.bonds;
        landSqFt = s.landSqFt;
        landSpent = s.landSpent;
        landOffers = s.landOffers;
        if (s.paid != null) for (Double r : s.paid) if (r != null) paidMonths.add(r);
        while (paidMonths.size() > PAID_MONTHS) paidMonths.remove(0);
    }
}
