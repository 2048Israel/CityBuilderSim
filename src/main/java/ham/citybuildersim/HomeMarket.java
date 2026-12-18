package ham.citybuildersim;

import ham.citybuildersim.HousingInventory.Key;
import ham.citybuildersim.HousingInventory.Owner;
import ham.citybuildersim.Household.HomeKey;
import ham.citybuildersim.Household.HomePosition;
import ham.citybuildersim.HouseholdBalance.HomeFlow;
import ham.citybuildersim.sectors.RealEstate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiConsumer;

/**
 * The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a
 * defaulter) list each month, at what price, to whom it closes, and who is paid what when it does. Every figure is an
 * aggregate by class (a recipe and its dwelling), seller cohort or common account: no home, loan, building or person has a row
 * here, so a thousand times the homes is a thousand times the money and the same rows.
 *
 * WHY: Real Estate stops being the only owner. A home that changes hands moves a title (HousingInventory), a position
 * (HouseholdBalance), a loan (the bank), a tax (the treasury) and a debt (Real Estate's mortgages) at once, and written
 * as five places that each do part of it, one of them is skipped the month a sale is refused halfway. So every sale, by
 * Real Estate or by a cohort, to a household or back to Real Estate, goes through ONE closing (close()) that checks
 * everything first and then moves each thing once, and the month's totals of what crossed are kept for the audit.
 * The household buyers' SEARCH is here too (householdBuyers, slice 4b2): each renting cell's households that want to own, who they
 * are (tenants of a class, or with no home), what each can borrow and pay (HomeLoan's regions of the cell) and which of the listed
 * homes they would take, shared among the cells in rounds (HomeLoan.allocate); the closing is the same one.
 */
public final class HomeMarket {

    /* ===================== the dials ===================== */

    /** The share of a recipe's repairs that is the building's, paid through the common fee: the roof, the lifts and the halls (game policy, 70/30 with the units' own). */
    public static final double COMMON_REPAIR = .3;
    /** How much of the lender's rate move the landlords' cap rate passes into a home's value (estimated). */
    public static final double PASS = .4;
    /** The least cap rate the lender's value is struck at: no home is worth more than 50 years of its net rent (estimated). */
    public static final double MIN_CAP = .02;
    /** How far the quote leans toward demand when the funded matches sought and the homes offered are fully apart (estimated). */
    public static final double EPS = .5;
    /** The months the quote takes to close its gap to what it leans toward: it is sticky (estimated, resale clearing is slow). */
    public static final double QUOTE_LAG = 12;
    /** The share of its stock of a class Real Estate lists in a month, at the full gap (estimated). */
    public static final double SELL_PACE = .004;
    /** The quote's gap over the lender's value at which Real Estate lists at the full pace (estimated). */
    public static final double SELL_GAP = .1;
    /** The share of a class's homes to let that stands empty in an ordinary year: the U.S. rental vacancy rate, 1956-2025, is 7.3% on average (Census HVS, table 1). */
    public static final double NATURAL_VACANCY = .07;
    /** The months the class's empty share is averaged over (its running mean): a home's lease, and a new building's letting up. */
    public static final int VACANCY_LAG = 12;
    /** The share an exit's ask falls each month it stays listed and unsold, a cohort's or Real Estate's: RES1's starting value (spec-real-estate 7.3, ★6; 0.5% and 2% are its sensitivity, docs/queue/RES5-notes.md). */
    public static final double MARKDOWN = .01;
    /** The least an exit asks: today's cent priced at the founding's level (times PriceLevel.FACTOR, EP1), so an unsold home is held at it and never given away, and a city at any price level asks on the same points of the grid (scaled with the money at a redenomination: the market's tick). */
    public static final double ASK_TICK = PriceLevel.atFounding(.01);
    /** The most markdown steps under their own struck ask that homes taken in go to join a row their seller already asks of the class (RES5, entering()): a home asks under its own schedule by less than three months' markdown, 1 - .99^3 = 2.9701% at 1% (the struck ask's rounding and two steps), once, at intake, and a seller adds a row at most every three months at a steady quote. */
    public static final int JOIN_STEPS = 2;
    /** The rounding a price is read on the ask grid with (gridFloor()): an ask marked down a step lands on the grid point under it, not the one below that. */
    static final double GRID_EPS = 1e-12;
    /** The months of its operating outgoings Real Estate keeps before it spends its cash on a cohort's homes (estimated). */
    public static final double SPARE_MONTHS = 3;
    /** The share of the homes in arrears that default in a month: a ninth, three months to the lender's sale (estimated). */
    public static final double DEFAULT_RATE = 1.0 / 9;
    /** The share of each amount an owner owes on a home (the loan's arrears, fees, tax and upkeep) that the next month's bill adds to be paid down: 8% a month (estimated). */
    public static final double CURE = .08;
    /** The months the homes behind take to reach the share of the homes whose bill went unpaid: arrears are three consecutive months unpaid (the lender's definition, estimated). */
    public static final double ARREARS_MONTHS = 3;
    /** The most offers a group of buyers weighs in a month: a household looks at about a dozen homes (estimated). */
    public static final int MAX_CONSIDERED = 12;
    /** The most lots of one class at different prices (a class's estates and leavers, waiting longer and cheaper) that list holds (estimated). */
    public static final int MAX_LOTS = 4;
    /** The most classes Real Estate does not list that a list holds besides the homes for sale, so demand for them is read (estimated). */
    public static final int MAX_SHADOWS = 3;
    /** The share of a young working cell's households (18 to 34) that want to own their home, the brief's figure (estimated). */
    public static final double WANT_YOUNG = .36;
    /** The share of an established working cell's households (35 to 69) that want to own their home (estimated). */
    public static final double WANT_ESTABLISHED = .68;
    /** The share of a retired cell's households that want to own their home (estimated). */
    public static final double WANT_RETIRED = .80;
    /** The share of the gap between the homes a cell wants to own and the ones it owns that its households try to buy in a year: a third (estimated). */
    public static final double BUY_PACE = 1.0 / 3;

    /** The slack, relative to the figure, that a sum of products may differ from the stock before a closing calls it more than there is. */
    private static final double DUST = 1e-9;
    /** A sale of all of a row's homes but this share of them is a sale of them all: what is left is the arithmetic's. */
    private static final double ROUNDING = 1e-12;

    /* ===================== the names ===================== */

    /** Who is selling: the four cohorts that must sell (a home is Real Estate's to list by its own pace, or by its exit: Exit, so it is no cohort), and since HO2 the owners who trade the home their stage left them for the one it would choose (trades()). */
    public enum Kind { ESTATE, OUTBOUND, DEFAULT, SPARE, TRADE }

    /** Why Real Estate is selling homes it would otherwise hold (RES5): its spare-capacity rule (a glut it loses money on) or its distress rule. */
    public enum Intent { ORDINARY, DISTRESSED }

    /**
     * The exits' flows (RES5): Real Estate's homes put up for sale and their asks at intake; its exits' homes sold, what they fetched and
     * their months on the market (a sum of homes x months: its mean is over the homes sold); exit homes a fire or a buy-out took; and
     * what the month's markdown took off the asks of the stock that stayed listed, Real Estate's and the cohorts'. No money moves at
     * any of them but a sale: an ask is no payment.
     */
    public static final String EXIT_HOMES_IN = "homes put up by Real Estate's exits", EXIT_VALUE_IN = "exits' asks put up",
            EXIT_HOMES_SOLD = "homes sold from Real Estate's exits", EXIT_VALUE_SOLD = "exits' sales",
            EXIT_MONTHS_SOLD = "homes x months listed, exits sold", EXIT_HOMES_GONE = "homes gone from Real Estate's exits",
            COHORT_HOMES_IN = "homes put up by the sellers who must", COHORT_VALUE_IN = "cohorts' asks put up",
            COHORT_MONTHS_SOLD = "homes x months listed, cohorts sold",
            MARKDOWN_EXITS = "exits' asks marked down", MARKDOWN_COHORTS = "cohorts' asks marked down";

    /** The month's flows by name: money lines unless the name starts with "homes" (a count). */
    public static final String CLOSING_TAX_PAID = "closing tax", PREMIUMS = "premiums", LOANS_ADVANCED = "loans advanced",
            DOWN_PAYMENTS = "down payments", PROCEEDS_REAL_ESTATE = "Real Estate's proceeds", DEBT_PREPAID = "debt prepaid",
            GAIN_REAL_ESTATE = "Real Estate's gain", GAIN_COHORTS = "cohorts' gain", CLAIM_TAX = "claim: tax",
            CLAIM_PRINCIPAL = "claim: principal", CLAIM_INTEREST = "claim: interest", CLAIM_FEES = "claim: fees",
            CLAIM_COSTS = "claim: costs", LOSS_INSURED = "loss insured", LOSS_UNINSURED = "loss uninsured",
            LOSS_OTHER = "loss other", NET_HEIRS = "net to heirs", NET_OUTBOUND = "net out of the city",
            NET_DEFAULTED = "net to the defaulted", NET_SPARE = "net for a spare home", HOMES_DESTROYED = "homes destroyed", LAND_OF_DESTROYED = "land of homes destroyed",
            PAID_FROM_SAVINGS = "owners' savings, for homes destroyed", OWED_ON_LOST = "owed still on homes destroyed",
            SPARE_FROM_SAVINGS = "sellers' savings, for a spare home sold short", OWED_ON_SPARE = "owed still on spare homes sold short",
            ESTATES_PAID_ON_LOST = "estates' payments, on homes destroyed", BOUGHT_VALUE = "Real Estate's purchases", BOUGHT_HOMES = "homes bought";
    /**
     * HO2's flows (trades()): the homes the month's stage movers brought into the cells that buy; the homes their traders sought, of which
     * those they bought that month and those whose owners found no door and kept them (REV-HO2 2); the old homes put up as the traders bought,
     * to trade up and to trade down; and what those homes' sales left their sellers once the loans were paid. Counts but NET_TRADE, which is money.
     */
    public static final String STAGE_HOMES = "homes that moved stage", TRADED_UP = "homes put up to trade up", TRADED_DOWN = "homes put up to trade down",
            TRADERS_SEEKING = "homes the traders seek", NET_TRADE = "net for a home traded", TRADERS_BOUGHT = "homes the traders bought",
            TRADERS_KEPT = "traders who kept their homes";
    private static final String[] SELLERS = {"Real Estate", "estate", "outbound", "default", "spare", "trade"};

    /** One class's saved figures and the charges struck for it: public fields so Gson saves them as they stand. */
    public static final class ClassRow {
        public int recipe;
        public String dwelling;
        /** The ordinary price per home, last trade's price and the month's trade (a count and a value), and the months since a trade. */
        public double quote, lastTrade, tradeQuantity, tradeValue;
        public int stale;
        /** What Real Estate listed this month, vacant and with a tenant. */
        public double listedVacant, listedOccupied;
        /** The charges per home struck at the month's end for the next settlement. */
        public double tax, fee, ownerCost, heat;
        /** The share of the owner's cost that is the manager's own people's work, its taxable sale; the rest is bills it pays on the owner's account (REV-HO1 6). */
        public double service;
        /** The share of Real Estate's homes of the class that stood empty, its running mean over VACANCY_LAG months (what reserve() reads). */
        public double empty;
        transient double monthHomes, monthValue, wanted, offered;
        public ClassRow() { }
        Key key() { return new Key(recipe, dwelling); }
        ClassRow copy() {
            ClassRow c = new ClassRow();
            c.recipe = recipe; c.dwelling = dwelling; c.quote = quote; c.lastTrade = lastTrade; c.tradeQuantity = tradeQuantity;
            c.tradeValue = tradeValue; c.stale = stale; c.listedVacant = listedVacant; c.listedOccupied = listedOccupied;
            c.tax = tax; c.fee = fee; c.ownerCost = ownerCost; c.heat = heat; c.service = service; c.empty = empty;
            c.wanted = wanted; c.monthHomes = monthHomes; c.monthValue = monthValue;
            return c;
        }
    }

    /**
     * Homes that must be sold, summed by kind, source cell, class, whether the loan is insured and ask: the position's fields as
     * totals, the months waited, and what each home asks (RES5: its own, struck at intake and marked down while it stays unsold; 0 is
     * not struck yet, which its first listing strikes at the class's quote).
     */
    public static final class Cohort {
        public Kind kind;
        public String cell;
        public int recipe;
        public String dwelling;
        public boolean insured;
        public double homes, basis, balance, rateWeight, owedLoan, owedFee, owedTax, owedCost;
        /**
         * LP1: the late principal in balance (what the positions did not pay of the contracts' schedule, which the bank advanced to the packages' holders), the
         * rate weight it bears, and the interest owed the bank first (what the arrears were owed when they came in, and what they have borne since, and, for an estate, leavers or spare homes taken in before the month's accrual, that month's interest on the contracts' part, which the bank advanced to the holders). A row of an
         * old save has none: its arrears count as the contract's, as before.
         */
        public double lateLoan, lateRate, lateInterest;
        public int age;
        /** RES5: the ask per home (saved), which the row is keyed by: homes of a seller and class at another ask are another row. */
        public double ask;
        public Cohort() { }
        private transient Key key;
        /** The next row in the same bucket of the price index. Never follows a copy into a save. */
        private transient Cohort next;
        /** Unlinked from the ask index, waiting for the next ordered pass to reclaim its place. */
        private transient boolean removed;
        /** Identity only. A part sale must not keep the posting, its maps or the sold rows' array alive. */
        transient Object settled;
        /** Its lot this month. Only rows offered and still unsold take a markdown. */
        private transient Listing offered;
        Key key() { return key == null ? key = new Key(recipe, dwelling) : key; }
        Owner owner() { return kind == Kind.ESTATE ? Owner.ESTATE : Owner.OUTBOUND; }
        Cohort copy() {
            Cohort c = new Cohort();
            c.kind = kind; c.cell = cell; c.recipe = recipe; c.dwelling = dwelling; c.insured = insured; c.age = age;
            c.homes = homes; c.basis = basis; c.balance = balance; c.rateWeight = rateWeight;
            c.owedLoan = owedLoan; c.owedFee = owedFee; c.owedTax = owedTax; c.owedCost = owedCost;
            c.lateLoan = lateLoan; c.lateRate = lateRate; c.lateInterest = lateInterest;      // LP1
            c.ask = ask;
            return c;
        }
        /** Every total times f: the share of the row that a sale takes is f, what stays is 1 - f. */
        void scale(double f) {
            homes *= f; basis *= f; balance *= f; rateWeight *= f;
            owedLoan *= f; owedFee *= f; owedTax *= f; owedCost *= f;
            lateLoan *= f; lateRate *= f; lateInterest *= f;                                  // LP1
        }
        void money(double s) {
            basis *= s; balance *= s; rateWeight *= s; owedLoan *= s; owedFee *= s; owedTax *= s; owedCost *= s; ask *= s;
            lateLoan *= s; lateRate *= s; lateInterest *= s;                                  // LP1
        }
        /**
         * Takes another row of its seller and class at its ask in (rekey(): rows meet only at one ask): every total summed, the ask the rows'
         * value-weighted (meanAsk: theirs, to the bit), the months homes-weighted (monthsOf). Returns what the meeting took off the rows' asked value, for the
         * caller's books (merged()): nothing but a rounding.
         */
        double absorb(Cohort o) {
            double before = homes * Math.max(0, ask) + o.homes * Math.max(0, o.ask);
            ask = meanAsk(homes, ask, o.homes, o.ask);
            age = monthsOf(homes, age, o.homes, o.age);
            homes += o.homes; basis += o.basis; balance += o.balance; rateWeight += o.rateWeight;
            owedLoan += o.owedLoan; owedFee += o.owedFee; owedTax += o.owedTax; owedCost += o.owedCost;
            lateLoan += o.lateLoan; lateRate += o.lateRate; lateInterest += o.lateInterest;   // LP1
            return before - homes * Math.max(0, ask);
        }
        CohortKey cohortKey() { return new CohortKey(kind, cell, recipe, dwelling, insured, ask); }
    }

    /** A row's identity: its seller, class, insurance and ask, so two rows meet only when they ask the same (rekey()). */
    private record CohortKey(Kind kind, String cell, int recipe, String dwelling, boolean insured, double ask) {
        boolean matches(Cohort c) {
            return Double.compare(ask, c.ask) == 0 && kind == c.kind && insured == c.insured
                    && recipe == c.recipe && dwelling.equals(c.dwelling) && java.util.Objects.equals(cell, c.cell);
        }
    }

    /**
     * Sale rows in intake order, with a separate index for the price they currently ask. WHY (LST1): a markdown
     * used to copy the entire book and allocate a new map entry and key per row each month. Only the index changes.
     * Its chains are scratch, never the order of a sum, a sale or a save. All three use the dense list.
     */
    private static final class CohortBook {
        private final ArrayList<Cohort> rows = new ArrayList<>();
        private Cohort[] heads = new Cohort[16];
        private boolean removed;
        /** A legacy or newly taken row may still need its first ask. Removal can leave a harmless extra scan until rekey. */
        private boolean unstruck;
        private LoanTotals loans;

        /** Real Estate may close many lots one at a time. Compact once, before the next read in book order. */
        List<Cohort> values() {
            if (removed) {
                rows.removeIf(c -> c.removed);
                removed = false;
            }
            return rows;
        }

        /** The bank and packages read these six times a month. Keep each sum in the book's order. */
        private record LoanTotals(double insured, double uninsured, double contractsInsured, double contractsUninsured) { }

        LoanTotals loans() {
            if (loans == null) {
                double insured = 0, uninsured = 0, contractsInsured = 0, contractsUninsured = 0;
                for (Cohort c : values()) {
                    double contract = Math.max(0, c.balance - c.lateLoan);
                    if (c.insured) { insured += c.balance; contractsInsured += contract; }
                    else { uninsured += c.balance; contractsUninsured += contract; }
                }
                loans = new LoanTotals(insured, uninsured, contractsInsured, contractsUninsured);
            }
            return loans;
        }

        private int bucket(CohortKey key) {
            int h = key.hashCode();
            return (h ^ (h >>> 16)) & (heads.length - 1);
        }

        Cohort find(CohortKey key) {
            for (Cohort c = heads[bucket(key)]; c != null; c = c.next) if (key.matches(c)) return c;
            return null;
        }

        /** Link once, unless the seller already has a row at precisely this ask. */
        Cohort index(Cohort c) {
            if (!(c.ask > 0)) unstruck = true;
            CohortKey key = c.cohortKey();
            int b = bucket(key);
            for (Cohort there = heads[b]; there != null; there = there.next) if (key.matches(there)) return there;
            c.next = heads[b];
            heads[b] = c;
            return null;
        }

        void clearIndex() {
            unstruck = false;
            loans = null;                                         // rows may meet, or have been restored or rescaled
            int length = 16;
            while (length < rows.size() && length < (1 << 30)) length *= 2;
            if (heads.length != length) heads = new Cohort[length];
            else java.util.Arrays.fill(heads, null);
        }

        void rebuild() {
            values();
            clearIndex();
            for (Cohort c : rows) index(c);
        }

        void restore(Map<CohortKey, Cohort> held) {
            rows.clear();
            removed = false;
            rows.addAll(held.values());
            rebuild();
        }

        Cohort receiving(CohortKey key) {
            loans = null;                                         // intake can change an existing balance
            Cohort c = find(key);
            if (c != null) return c;
            c = new Cohort();
            c.kind = key.kind(); c.cell = key.cell(); c.recipe = key.recipe(); c.dwelling = key.dwelling();
            c.insured = key.insured(); c.ask = key.ask();
            rows.add(c);
            if (rows.size() > heads.length) rebuild();
            else index(c);
            return c;
        }

        void remove(Cohort c) {
            int b = bucket(c.cohortKey());
            Cohort prev = null;
            for (Cohort row = heads[b]; row != null; row = row.next) {
                if (row == c) {
                    if (prev == null) heads[b] = c.next;
                    else prev.next = c.next;
                    c.next = null;
                    removed = c.removed = true;
                    return;
                }
                prev = row;
            }
            // A destroyed home may have been settled directly at intake, never in the book.
        }
    }

    /**
     * RES5: Real Estate's homes of a class it has decided to sell (an exit: its spare-capacity or distress rule), by intent and ask:
     * how many of its titles, what each asks and its months listed. Only titles: the homes stand, keep their tenants and their bills are
     * Real Estate's until a buyer pays for one (spec-real-estate 6.2). No home, building or loan has a row: a class's exit is at most
     * a row an intent and ask.
     */
    public static final class Exit {
        public int recipe;
        public String dwelling;
        public Intent intent;
        /** The homes, and what each asks (saved), which the row is keyed by, as a cohort's. */
        public double homes, ask;
        public int age;
        public Exit() { }
        private transient Key key;
        private transient boolean offered;
        Key key() { return key == null ? key = new Key(recipe, dwelling) : key; }
        ExitKey exitKey() { return new ExitKey(recipe, dwelling, intent, ask); }
        Exit copy() {
            Exit e = new Exit();
            e.recipe = recipe; e.dwelling = dwelling; e.intent = intent; e.homes = homes; e.ask = ask; e.age = age;
            return e;
        }
        /** ...the same for an exit's rows. */
        double absorb(Exit o) {
            double before = homes * Math.max(0, ask) + o.homes * Math.max(0, o.ask);
            ask = meanAsk(homes, ask, o.homes, o.ask); age = monthsOf(homes, age, o.homes, o.age); homes += o.homes;
            return before - homes * Math.max(0, ask);
        }
    }

    private record ExitKey(int recipe, String dwelling, Intent intent, double ask) { }

    /**
     * Two rows' ask as one: the value-weighted mean, so the homes' listed value is what it was, and two equal asks that ask, to the bit;
     * an ask not struck (0) takes the other's. Rows meet only at one ask (rekey()), so no meeting moves an ask.
     */
    static double meanAsk(double h1, double a1, double h2, double a2) {
        if (a1 == a2 || !(a2 > 0)) return a1;
        if (!(a1 > 0)) return a2;
        double h = h1 + h2;
        return h > 0 ? (h1 * a1 + h2 * a2) / h : Math.max(a1, a2);
    }

    /**
     * Two rows' months listed as one: their homes-weighted mean, to the nearest month, so the months the homes have been on the market
     * sum to what they did (a rounding). WHY (the delta look on 80cfab01a): homes taken in join a row of their seller up to JOIN_STEPS under
     * their own ask (entering()), and the older row's months, the most of the two, counted them as months listed they never were.
     */
    static int monthsOf(double h1, int m1, double h2, int m2) {
        double h = h1 + h2;
        return h > 0 ? (int) Math.round((h1 * m1 + h2 * m2) / h) : Math.max(m1, m2);
    }

    /**
     * One common recipe's account: the share of the recipe's weight the non-Real-Estate titles hold, the cash it holds, what it
     * still owes Real Estate (callDue, the manager's own service in it callService), and the month's due, fees received, paid to
     * Real Estate (facility of it on the parking facility's call: Parking.payCall()) and drawn from the parking pool.
     */
    public static final class Account {
        public int recipe;
        public double share, cash, callDue, callService, due, received, paid, facility, drawn;
        public Account() { }
        Account copy() {
            Account a = new Account();
            a.recipe = recipe; a.share = share; a.cash = cash; a.callDue = callDue; a.callService = callService; a.due = due; a.received = received;
            a.paid = paid; a.facility = facility; a.drawn = drawn;
            return a;
        }
    }

    /** What a home of a class costs its owner a month: the tax, the common fee, the private costs and the heat counted in GDS. */
    public record Charge(double tax, double fee, double ownerCost, double heat) { }

    /** The saved state: every figure the model keeps, nothing per home, building, mortgage or person. */
    public static final class Snapshot {
        public List<ClassRow> classes = new ArrayList<>();
        public List<Cohort> cohorts = new ArrayList<>();
        public List<Account> accounts = new ArrayList<>();
        public Map<String, Double> flows = new TreeMap<>();
        public boolean struck;
        /** RES5: Real Estate's exits, and the least an ask falls to in the money of the save (0, an older save's: ASK_TICK, the founding's cent). */
        public List<Exit> exits = new ArrayList<>();
        public double tick;
    }

    /** A class's facts for the month, struck from the economy and the inventory: nothing here is saved. */
    static final class Info {
        Key key;
        BuildingsTemplate t;
        HousingInventory.Stock stock;
        EconomyManager.CarryParts p;
        /** phi: the optional parking facility's share of a standing project's capital; w the home's fixed weight of one structure; capital what its rent is struck on (no separately let parking); full one project's whole capital, and optional the facility's in it. */
        double phi, w, capital, ask, full, optional;
        /** The title's share of the whole project: the home's own capital and its weight's of a common facility, the shares of a project's titles adding to 1 (REV-HO1 5). */
        double share;
        /** A project's facility, a month: what it makes over its carry as last struck, and what it makes at the normal ask, fully let (both per structure). */
        double facility, facilityNormal;
        /** The manager's own people's work on one project, as billed to owners (EconomyManager.managementBill()). */
        double service;
        boolean common;
        double opCarry() { return (1 - phi) * w * p.total(); }
        /** What a title carries of the project's capital in Real Estate's books (EconomyManager.homesHeldElsewhere()), and what leaves them with it: the facility's part of a common title too. */
        double book() { return share * full; }
        /** What a title is worth at cost: the home as its rent is struck on it, and its weight of the facility whose receipts are its owners'. */
        double title() { return capital + (common ? w * optional : 0); }
        /** What a title's owner nets of the facility a month: its weight of one structure's. */
        double facilityNet() { return common ? w * facility : 0; }
        double facilityNormalNet() { return common ? w * facilityNormal : 0; }
        double capacityPerHome() { return stock.dwelling().capacity() * (double) t.getCapacity() / stock.recipe().capacity(); }
    }

    /**
     * Homes for sale this month, ONE LOT: the homes of a class a seller kind lists at one price (Real Estate's vacant, Real Estate's with a
     * tenant, or the estates', the leavers' or the defaulters' cohorts of one ask), with how many are left. A lot's sale takes its
     * rows whole, oldest first (WRS1, sellLot()). `cohort` is the lot's first cohort (null: Real Estate's), for a lot of one.
     */
    static final class Listing {
        Cohort cohort;
        /** RES5: the exit a lot of Real Estate's is from (null: its ordinary listing, or a cohort's lot). */
        Exit exit;
        final List<Cohort> cohorts;
        final Kind kind;
        final Key key;
        final boolean occupied;
        double left;
        final double price;
        /** The grid steps for this lot at markdown, after the quote moves. Each trader still checks its own debt. */
        double lower, market;
        Listing(Cohort cohort, Key key, boolean occupied, double left, double price) {
            this(cohort == null ? null : cohort.kind, cohort == null ? List.<Cohort>of() : List.of(cohort), key, occupied, left, price);
        }
        private Listing(Kind kind, List<Cohort> cohorts, Key key, boolean occupied, double left, double price) {
            this.kind = kind; this.cohorts = cohorts; this.cohort = cohorts.isEmpty() ? null : cohorts.get(0);
            this.key = key; this.occupied = occupied; this.left = left; this.price = price;
        }
        /** A lot of a seller kind's cohorts (filled by list()). */
        static Listing lot(Kind kind, Key key, double price) { return new Listing(kind, new ArrayList<>(), key, false, 0, price); }
        /** RES5: so many of an exit's homes, vacant or with their tenants, at its ask: Real Estate's own listing to the closing. */
        static Listing exitLot(Exit e, boolean occupied, double homes) {
            Listing l = new Listing(null, e.key(), occupied, homes, e.ask);
            l.exit = e;
            return l;
        }
        /** Puts a cohort in the lot: its homes are for sale in it. */
        void add(Cohort c) { cohorts.add(c); if (cohort == null) cohort = c; left += c.homes; }
        Owner from() { return kind == null ? Owner.REAL_ESTATE : kind == Kind.ESTATE ? Owner.ESTATE : Owner.OUTBOUND; }
        /** What the lot's cohorts hold in all: what they can sell (0 for Real Estate's). */
        double homes() { double s = 0; for (Cohort c : cohorts) if (c.homes > 0) s += c.homes; return s; }
    }

    private record LotKey(Key key, Kind kind, double ask) { }

    /** The two title owners behind the household lots of a class. Sum each, and supply, in row order. */
    private static final class ForSale {
        final ClassRow row;
        double estate, outbound;
        ForSale(ClassRow row) { this.row = row; }
    }

    /** One class's titles as the closings read them: the inventory's owned and occupied by owner, Real Estate's owned being what the others leave of the homes. */
    static final class Held {
        double homes;
        final double[] owned = new double[Owner.values().length], occupied = new double[Owner.values().length];
        double owned(Owner o) {
            if (o != Owner.REAL_ESTATE) return owned[o.ordinal()];
            double rest = homes;
            for (Owner x : Owner.values()) if (x != Owner.REAL_ESTATE) rest -= owned[x.ordinal()];
            return Math.max(0, rest);
        }
        double occupied(Owner o) { return occupied[o.ordinal()]; }
        double vacant(Owner o) { return Math.max(0, owned(o) - occupied(o)); }
        Held copy() { Held h = new Held(); h.homes = homes; System.arraycopy(owned, 0, h.owned, 0, owned.length); System.arraycopy(occupied, 0, h.occupied, 0, occupied.length); return h; }
    }

    /**
     * The month's facts, struck ONCE in month() and passed down: the class infos, the inventory's titles by class and owner (Held) and
     * what the bank's rates and rooms were. Nothing that runs once per purchase or per cohort rebuilds infos(game) or reads the
     * inventory's stock(): it asks this. The titles are read again (resync) after something moves them; the rates and rooms are the
     * month's first reading.
     */
    static final class MonthContext {
        final Game game;
        final Map<Key, Info> infos;
        final Map<Key, Held> held = new HashMap<>();
        private final double[] rates = {Double.NaN, Double.NaN};
        private Bank.HomeRoom room;
        private double move = Double.NaN;
        /** The city's lending rules as the month found them (HO4, CreditRules): one copy, so a search, its closings and their contracts are struck by the same rules. */
        final CreditRules rules;
        /** What an uninsured loan's GDS and TDS are multiplied by this month: 1 + LAX_VOLUME for every unit of the share of such loans the bank has sold on (LP1); 1 where it sells none. */
        final double widen;
        /**
         * What each buying cell may still put down in the one-by-one closings (closePurchases()): the savings it held as they began, less what it has put
         * down since, as closeBatch's CellLeft decides. WHY (RES5): close() read the cell's savings as each closing left them, so a cell that sold a
         * spare home in one of the month's lots had its own proceeds (post()) fund its later asks, which the month's aggregate never counts; the two
         * ways parted once RES5's rows asked enough to leave their sellers a net. Empty for a single closing: the cell's savings as they stand.
         */
        final Map<String, Double> cashLeft = new HashMap<>();
        MonthContext(Game game, Map<Key, Info> infos) { this(game, infos, game.getBank().credit().copy()); }
        /** ...under the rules given: the month's own copy (HomeMarket.month()). */
        MonthContext(Game game, Map<Key, Info> infos, CreditRules rules) {
            this.game = game; this.infos = infos;
            this.rules = rules;
            this.widen = 1 + LoanPackage.LAX_VOLUME * game.getBank().packages().lambda(LoanPackage.Kind.UNINSURED);
            resync();
        }
        /** Reads every class's titles from the inventory again, in one pass over its holdings. */
        void resync() {
            held.clear();
            for (Info i : infos.values()) { Held h = new Held(); h.homes = i.stock.homes(); held.put(i.key, h); }
            for (HousingInventory.Holding x : game.getBuildingManager().getHousingInventory().forSave()) {
                Held h = held.get(new Key(x.recipe, x.dwelling));
                if (h == null || x.owner == null) continue;
                if (x.owner != Owner.REAL_ESTATE) h.owned[x.owner.ordinal()] = x.owned;
                h.occupied[x.owner.ordinal()] = x.occupied;
            }
        }
        /** The rate a closing is struck at, insured or not. */
        double rate(boolean insured) {
            int s = insured ? 1 : 0;
            if (Double.isNaN(rates[s])) rates[s] = game.getBank().homeMortgageRate(game.getDebtManager().getPolicyRate(), insured);
            return rates[s];
        }
        /** The move in the insured rate from its neutral value. */
        double rateMove() {
            if (Double.isNaN(move)) move = rate(true) - game.getBank().homeMortgageRate(game.getDebtManager().neutralRate(), true);
            return move;
        }
        /** What the bank can lend on the month's home mortgages, the two kinds together: read once; who closes keeps the running sums it is asked with. */
        Bank.HomeRoom room() {
            if (room == null) room = game.getBank().homeRoom();
            return room;
        }
        Held held(Key key) { return held.get(key); }
    }

    /** What the household buyers ask for: so many homes of a listing (an index into the month's listings) for a cell at a down payment tier; since REV-HO2 the trade its buyers are, if they are a stage's traders (trades(): -1 for the cell's own). */
    record Purchase(int listing, String cell, int tier, double quantity, int trade) {
        Purchase(int listing, String cell, int tier, double quantity) { this(listing, cell, tier, quantity, -1); }

        /** Whether its buyers are a stage's traders (trade: their place in the month's pending trades). */
        boolean traders() { return trade >= 0; }
    }

    /** What one closing moved; homes 0 is a refusal that changed nothing. */
    public record Closed(double homes, double value, double loan, double premium, double tax, double down, double released, double prepaid) {
        static final Closed NONE = new Closed(0, 0, 0, 0, 0, 0, 0, 0);
    }

    /* ===================== the state ===================== */

    private final Map<Key, ClassRow> classes = new LinkedHashMap<>();
    private final CohortBook cohorts = new CohortBook();
    private final Map<Integer, Account> accounts = new TreeMap<>();
    private Map<String, Double> flows = new TreeMap<>();
    /**
     * LP1: the month's tallies by kind of loan (uninsured 0, insured 1), for the pass-through to the bank's packages (LoanPackage.Book): the
     * balance taken into the pool of loans for sale and the part of it that was a default, the interest its sales collected, and the loans
     * written off (the uninsured shortfall and the loans no title was left to sell; an insured shortfall is the treasury's claim, not written off).
     * Cleared with the month's flows; not saved, the Book reads them in the month they are made (a home destroyed between months hands its own to the Book, destroyed()).
     */
    private final double[] pkgIntake = new double[2], pkgDefaults = new double[2], pkgInterest = new double[2], pkgWrittenOff = new double[2];
    private boolean struck;
    /** Whether the households buy: off, the market still strikes its charges and runs its cohorts but no household closes (a fixture about something else, as ParkingCheck's; not saved). */
    private boolean householdBuying = startsBuying;
    /** Whether a market made now starts with the households buying: a harness whose village must see no owner in its first months sets it false while the village is built and restores it (the game never does; not saved). */
    static boolean startsBuying = true;

    /** Fixed purchases for a harness that compares settlement of the same sales in different cities. */
    private BiConsumer<MonthContext, List<Listing>> purchasesForHarness;

    void setPurchasesForHarness(BiConsumer<MonthContext, List<Listing>> purchases) { purchasesForHarness = purchases; }

    /** Sets whether the households buy homes (default true). */
    void setHouseholdBuying(boolean on) { householdBuying = on; }

    /** RES5: Real Estate's exits, keyed by class, intent and ask (saved). */
    private final Map<ExitKey, Exit> exits = new LinkedHashMap<>();
    /**
     * RES5: the least an ask falls to, in the city's money: ASK_TICK, the founding's cent, scaled with every redenomination (saved). WHY (the
     * ALL dry run on d801fa34f, PriceLevelCheck's twins): it was today's cent in a city founded at 1900's prices, so the grid it anchors
     * (askAt()) lay 363.58 steps of the markdown from today's: its points .58 of a step off those of the city at today's prices, and
     * the twins struck their asks on points apart. At the founding's cent a city at k times the prices strikes the same points, every
     * ask k times its twin's.
     */
    private double tick = ASK_TICK;
    /** RES5: the markdown this market applies: MARKDOWN, or a harness's sensitivity case (setMarkdown; not saved). */
    private double markdown = MARKDOWN;

    /** Sets the monthly markdown (a harness's 0.5% or 2% case; the game never does). */
    void setMarkdown(double m) {
        if (!(m >= 0 && m < 1)) throw new IllegalArgumentException("A markdown is a share under 1");
        markdown = m;
    }

    /**
     * WRS1: whether the classes' quotes are held where a harness set them, through the month (strikeTrades() leaves them; the game never
     * holds them; not saved). A fixture that sets a quote means the market the month's markdown cuts a row of the sellers who must to
     * (markAsksDown()); unheld, the quote leans toward the lender's value within the month, and a quote set over it is not the market.
     */
    private boolean quotesHeld;

    /** Holds the classes' quotes through each month, or lets them lean again (a harness's case). */
    void holdQuotes(boolean on) { quotesHeld = on; }

    /* ===================== the reads ===================== */

    /** RES5: Real Estate's exits as they stand, copies. */
    public List<Exit> exits() { List<Exit> out = new ArrayList<>(); for (Exit e : exits.values()) out.add(e.copy()); return out; }
    /** ...the homes of a class it has put up for sale, every intent and ask. */
    public double exitHomes(Key key) { double s = 0; for (Exit e : exits.values()) if (e.key().equals(key)) s += e.homes; return s; }
    /** ...whether it is selling any of a recipe's homes: it builds none of that recipe while it is (RealEstate.plan(), no round trip). */
    public boolean exiting(int recipe) { for (Exit e : exits.values()) if (e.recipe == recipe && e.homes > DUST) return true; return false; }
    /** ...all of them, and what they ask in all. */
    public double exitHomes() { double s = 0; for (Exit e : exits.values()) s += e.homes; return s; }
    public double exitValue() { double s = 0; for (Exit e : exits.values()) s += e.homes * e.ask; return s; }
    /** What the cohorts' homes ask in all (an unstruck row at nothing). */
    public double cohortValue() { double s = 0; for (Cohort c : cohorts.values()) s += c.homes * c.ask; return s; }
    /** The least an ask falls to, in today's money. */
    public double tick() { return tick; }
    public double markdown() { return markdown; }

    /**
     * RES5: Real Estate's own book for its spare-capacity rule: the capacity (people a home holds) of its titles outside its exits, and of
     * its let titles outside them, the exits' homes counted vacant first as list() lists them. {let, all}: the rule's demand and capacity.
     * WHY: the city's people against the city's homes cannot see a sale shrink a glut, since a sale moves a title and never a home: read
     * that way, the rule would list every home Real Estate holds.
     */
    public double[] ownBook(Game game) {
        BuildingManager bm = game.getBuildingManager();
        HousingInventory inv = bm.getHousingInventory();
        double let = 0, all = 0;
        for (HousingInventory.Stock s : inv.stock()) {
            BuildingsTemplate t = bm.getTemplate(s.key().recipe());
            if (t == null || !(s.recipe().capacity() > 0)) continue;
            double each = s.dwelling().capacity() * (double) t.getCapacity() / s.recipe().capacity();
            double owned = inv.owned(s.key(), Owner.REAL_ESTATE), occupied = Math.min(owned, inv.occupied(s.key(), Owner.REAL_ESTATE));
            double out = Math.min(owned, exitHomes(s.key())), outLet = Math.max(0, out - (owned - occupied));
            all += (owned - out) * each;
            let += (occupied - outLet) * each;
        }
        return new double[] {let, all};
    }

    /**
     * RES5: how many structures' worth of a recipe's homes Real Estate holds outside its exits: the capacity of its free titles over a
     * structure's (a recipe that has sold one class of its homes still has the others to sell). What its rules may put up for sale.
     */
    public long standingHeld(Game game, BuildingsTemplate t) {
        HousingRecipe r = t == null ? null : t.getHousingRecipe();
        if (r == null || !(t.getCapacity() > 0) || !(r.capacity() > 0)) return 0;
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double free = 0;
        // ...of the classes the inventory holds: a recipe never built has none, and the inventory refuses a class it does not know
        for (HousingInventory.Stock s : inv.stock()) {
            if (s.key().recipe() != t.getId()) continue;
            free += Math.max(0, inv.owned(s.key(), Owner.REAL_ESTATE) - exitHomes(s.key())) * s.dwelling().capacity();
        }
        return (long) Math.floor(free / r.capacity() * (1 + DUST));
    }

    public ClassRow classRow(Key key) { ClassRow r = classes.get(key); return r == null ? null : r.copy(); }
    public double quote(Key key) { ClassRow r = classes.get(key); return r == null ? 0 : r.quote; }
    /** What is still owed on the homes the seller cohorts hold, insured or not: the bank's, until each is sold (Game.refreshBank() reads it beside the households' own). The late principal is in it (LP1: contractLoans() is the contracts' part). */
    public double cohortLoans(boolean insured) {
        return insured ? cohorts.loans().insured() : cohorts.loans().uninsured();
    }

    /**
     * LP1: what is still owed on the contracts' loans among the seller cohorts, insured or not: cohortLoans() less the late principal each carries, which the bank
     * advanced to the packages' holders on the schedule and which is the bank's alone. The packages' pool reads it (LoanPackage.Book.pool()).
     */
    double contractLoans(boolean insured) {
        return insured ? cohorts.loans().contractsInsured() : cohorts.loans().contractsUninsured();
    }

    /** LP1: the month's balance of a kind of loan (insured or not) taken into the pool of loans for sale: estates, leavers, defaults, spare homes and trades. A position's late principal is not in it (the bank advanced it: contractLoans()). */
    public double intake(boolean insured) { return pkgIntake[insured ? 1 : 0]; }
    /** ...the part of it that was defaults. */
    public double defaults(boolean insured) { return pkgDefaults[insured ? 1 : 0]; }
    /** ...the interest the month's sales collected on the kind's loans, less what went to the bank first for its advances on the arrears (pay()). */
    public double interestCollected(boolean insured) { return pkgInterest[insured ? 1 : 0]; }
    /** ...and the kind's loans written off: the uninsured shortfall of the contracts' part (the arrears are paid first) and the loans with no title left (an insured shortfall is the treasury's claim). */
    public double writtenOff(boolean insured) { return pkgWrittenOff[insured ? 1 : 0]; }

    public List<Cohort> cohorts() { List<Cohort> out = new ArrayList<>(); for (Cohort c : cohorts.values()) out.add(c.copy()); return out; }
    public Account account(int recipe) { Account a = accounts.get(recipe); return a == null ? null : a.copy(); }
    public List<Account> accounts() { List<Account> out = new ArrayList<>(); for (Account a : accounts.values()) out.add(a.copy()); return out; }
    /** What the common accounts hold: money on deposit that is nobody's till, for the audit's pools. */
    public double accountCash() { double s = 0; for (Account a : accounts.values()) s += a.cash; return s; }
    public Charge charge(Key key) { ClassRow r = classes.get(key); return r == null ? new Charge(0, 0, 0, 0) : new Charge(r.tax, r.fee, r.ownerCost, r.heat); }
    /** The month's flow by name (the constants above, "homes <seller>" and "value <seller>"): 0 for a line nothing crossed. */
    public double flow(String name) { return flows.getOrDefault(name, 0.0); }
    public Map<String, Double> flows() { return new TreeMap<>(flows); }
    /** Homes closed this month by a seller (0 Real Estate, 1 estate, 2 outbound, 3 default), and their value. */
    public double closedHomes(int seller) { return flow("homes " + SELLERS[seller]); }
    public double closedValue(int seller) { return flow("value " + SELLERS[seller]); }
    /** What households paid Real Estate for the homes it sold them this month: its till's cash in, the books' "Homes sold". */
    public double homesSoldCash() { return flow(PROCEEDS_REAL_ESTATE); }
    /** What Real Estate paid the sellers who must (estates, leavers, defaulters) for the homes it bought from them this month: its till's cash out, the books' "Homes bought". */
    public double homesBoughtCash() { return flow(BOUGHT_VALUE); }
    /** What crossed to the treasury this month: the closing tax, the premiums and a forced sale's tax. */
    public double paidToTreasury() { return flow(CLOSING_TAX_PAID) + flow(PREMIUMS) + flow(CLAIM_TAX); }
    /** What the treasury paid the bank for insured losses. */
    public double insuranceClaimed() { return flow(LOSS_INSURED); }
    /** What left the city with an outbound or abroad-defaulted seller. */
    public double leftTheCity() { return flow(NET_OUTBOUND); }

    /**
     * What the bank paid the common accounts on their deposits this month (HO1, as Parking.creditInterest() does the parking pools'): shared
     * pro rata to their cash, into their cash. Nothing for no interest or no cash; the caller's base includes the accounts' cash.
     */
    public void creditInterest(double interest) {
        double total = accountCash();
        if (!(interest > 0) || !(total > 0) || !Double.isFinite(interest)) return;
        for (Account a : accounts.values()) a.cash += interest * a.cash / total;
    }

    private void add(String name, double amount) {
        if (amount != 0) flows.merge(name, amount, Double::sum);
    }

    private static int sellerOf(Cohort c) { return c == null ? 0 : 1 + c.kind.ordinal(); }

    /* ===================== the class facts ===================== */

    /** The rate a closing is struck at: the bank's rate for a home mortgage at the policy rate, insured or not. */
    public double rate(Game game, boolean insured) {
        return game.getBank().homeMortgageRate(game.getDebtManager().getPolicyRate(), insured);
    }

    /** The move in the insured rate from its neutral value: what the cap rate passes (PASS) into a home's lender value. */
    private double rateMove(Game game) {
        Bank bank = game.getBank();
        return bank.homeMortgageRate(game.getDebtManager().getPolicyRate(), true)
                - bank.homeMortgageRate(game.getDebtManager().neutralRate(), true);
    }

    Map<Key, Info> infos(Game game) {
        BuildingManager bm = game.getBuildingManager();
        EconomyManager em = game.getEconomyManager();
        Map<Key, HousingMarket.ClassState> states = new HashMap<>();
        for (HousingMarket.ClassState c : game.getSectors().realEstate().housingMarket().classes()) states.put(c.key(), c);
        Map<Integer, EconomyManager.CarryParts> parts = new HashMap<>();
        Map<Integer, Parking.Capital> projects = new HashMap<>();
        Parking parking = game.getSectors().realEstate().parking();
        Map<Key, Info> out = new LinkedHashMap<>();
        for (HousingInventory.Stock s : bm.getHousingInventory().stock()) {
            int id = s.key().recipe();
            BuildingsTemplate t = bm.getTemplate(id);
            if (t == null || s.recipe().costWeight() <= 0) continue;
            EconomyManager.CarryParts p = parts.computeIfAbsent(id, k -> em.housingCarryParts(t));
            HousingForms.Form f = HousingForms.of(id);
            Parking.Capital c = projects.computeIfAbsent(id, k -> project(em, t));
            Info i = new Info();
            i.key = s.key(); i.t = t; i.stock = s; i.p = p; i.full = c.structure() + c.land(); i.optional = c.optional();
            i.phi = s.structures() > 0 ? c.phi() : 0;       // an unbuilt form has no pool and its homes carry the whole project (HousingMarket.quote())
            i.w = s.dwelling().costWeight() / s.recipe().costWeight();
            i.common = common(s.recipe());
            i.share = titleShare(f, s.recipe(), s.dwelling(), c);
            i.service = em.managementBill(p.payroll());
            Parking.Pool pool = parking.pool(id);
            i.facilityNormal = i.optional * RealEstate.LANDLORD_YIELD / 12 - i.phi * p.total();
            i.facility = pool != null && pool.structures() > 0 ? (pool.receipts() - pool.carry()) / pool.structures() : i.facilityNormal;
            HousingMarket.ClassState st = states.get(s.key());
            i.capital = st != null ? st.capital : f != null ? f.homeCapital(s.dwelling().id(), c.structure(), c.land()) : i.w * i.full;
            i.ask = st != null ? st.ask : i.capital * RealEstate.LANDLORD_YIELD / 12;
            out.put(s.key(), i);
        }
        return out;
    }

    /** Whether a recipe's homes are held in common: more than one to a structure. */
    private static boolean common(HousingRecipe r) { return r.mix().stream().mapToInt(HousingRecipe.Dwelling::count).sum() > 1; }

    /** One project of a form at today's market value, its homes' capital and its optional facility's (Parking.capital()); a template with no form is all homes. */
    private static Parking.Capital project(EconomyManager em, BuildingsTemplate t) {
        double structure = Math.max(0, em.housingStructureValue(t)), land = Math.max(0, em.housingLandValue(t));
        HousingForms.Form f = HousingForms.of(t.getId());
        return f == null ? new Parking.Capital(structure, land, structure + land, 0, 0, 0, 0, 0, 0) : Parking.capital(f, structure, land);
    }

    /**
     * A title's share of one project's whole capital (REV-HO1 5): the home's own capital and, where the project is held in common, its
     * weight of the facility. The shares of a structure's homes add to 1, so a project sold out leaves Real Estate nothing of it.
     */
    private static double titleShare(HousingForms.Form f, HousingRecipe r, HousingRecipe.Dwelling d, Parking.Capital c) {
        double w = d.costWeight() / r.costWeight(), full = c.structure() + c.land();
        if (f == null || !(full > 0)) return w;
        return (f.homeCapital(d.id(), c.structure(), c.land()) + (common(r) ? w * c.optional() : 0)) / full;
    }

    private ClassRow row(Info i) {
        return classes.computeIfAbsent(i.key, k -> {
            ClassRow r = new ClassRow();
            r.recipe = k.recipe(); r.dwelling = k.dwelling(); r.quote = i.title();
            return r;
        });
    }

    /* ===================== the unit charges ===================== */

    /** The base of a home's common fee, a month: its weight's share of the building's budget, the roof's share of the repairs, the manager's staff as billed, and the water. */
    private static double baseFee(Info i) {
        // PW8: no power in it: the owner pays its home's power to the utility; heat is what the lender counts.
        return (1 - i.phi) * i.w * (COMMON_REPAIR * i.p.repairs() + i.service + i.p.water());
    }

    /** ...the manager's own work in it. */
    private static double baseService(Info i) { return (1 - i.phi) * i.w * i.service; }

    /** What one structure's parking facility costs its owners a month over what its bays take in, as last struck: their due of it at the next settlement, per unit of weight. */
    private static double facilityDue(Parking.Pool p) {
        return p == null || !(p.structures() > 0) ? 0 : (p.commonCarry() - p.receipts()) / p.structures();
    }

    /** The owners' weight on a recipe, in structures: the homes the others hold times each home's share of one structure, whoever the other is. */
    private double ownersWeight(HousingInventory inv, int recipe) {
        double weight = 0;
        for (HousingInventory.Stock s : inv.stock()) {
            if (s.key().recipe() != recipe || s.recipe().costWeight() <= 0) continue;
            double w = s.dwelling().costWeight() / s.recipe().costWeight();
            for (Owner o : Owner.values()) if (o != Owner.REAL_ESTATE) weight += inv.owned(s.key(), o) * w;
        }
        return weight;
    }

    /**
     * The share of a COMMON recipe (more than one home to a structure) the non-Real-Estate titles hold, by fixed weights, Real
     * Estate's unsold homes in the denominator: 0 for a freehold recipe, a recipe with no structure, or no owner.
     */
    public double commonShare(Game game, int recipe) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double structures = 0;
        boolean common = false;
        for (HousingInventory.Stock s : inv.stock()) if (s.key().recipe() == recipe) {
            structures = s.structures();
            common = s.recipe().mix().stream().mapToInt(HousingRecipe.Dwelling::count).sum() > 1;
        }
        return common && structures > 0 ? Math.min(1, ownersWeight(inv, recipe) / structures) : 0;
    }

    /**
     * The share of a residential template's finished projects (their whole capital, structure and land) that Real Estate no longer owns:
     * the non-Real-Estate titles' shares (titleShare()) over the structures, read live off the inventory (the spec's "homes held
     * elsewhere"; EconomyManager.setHomesHeldElsewhere). A common title carries its weight of the parking facility, whose receipts and
     * costs are its owners' by that weight (Parking.setCommonShare()), so a project sold out leaves nothing of it on Real Estate's roll.
     * 0 for a template that is no home, has no structure, or has no other owner.
     */
    public double heldElsewhere(Game game, BuildingsTemplate t) {
        if (t == null || t.getHousingRecipe() == null) return 0;
        BuildingManager bm = game.getBuildingManager();
        HousingInventory inv = bm.getHousingInventory();
        double structures = 0;
        for (HousingInventory.Stock s : inv.stock()) if (s.key().recipe() == t.getId()) { structures = s.structures(); break; }
        if (!(structures > 0)) return 0;
        HousingRecipe r = t.getHousingRecipe();
        HousingForms.Form f = HousingForms.of(t.getId());
        Parking.Capital c = null;
        double held = 0;
        for (HousingRecipe.Dwelling d : r.mix()) {
            Key key = new Key(t.getId(), d.id());
            double others = 0;
            for (Owner o : Owner.values()) if (o != Owner.REAL_ESTATE) others += inv.owned(key, o);
            if (!(others > 0)) continue;
            if (c == null) c = project(game.getEconomyManager(), t);
            held += others * titleShare(f, r, d, c);
        }
        return Math.max(0, Math.min(1, held / structures));
    }

    /** What the owners of a recipe owe the common account this month for the homes' common budget, s x the budget; and the manager's own service in it. */
    private double[] dueOf(Map<Key, Info> infos, HousingInventory inv, int recipe) {
        double due = 0, service = 0;
        for (Info i : infos.values()) if (i.key.recipe() == recipe && i.common)
            for (Owner o : Owner.values()) if (o != Owner.REAL_ESTATE) { due += inv.owned(i.key, o) * baseFee(i); service += inv.owned(i.key, o) * baseService(i); }
        return new double[] {due, service};
    }

    /**
     * REU1, read-only: a COMMON recipe's month's budget struck now, at the month's prices, by who carries it: {the owners' due (dueOf(),
     * what settleCommon() bills them), what Real Estate's own unsold homes carry of the same budget (the same base fee over its titles)}.
     * {0, 0} for a freehold recipe or one nobody holds. Changes nothing (the Real Estate page, HousingView, reads it).
     */
    public double[] commonDue(Game game, int recipe) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        Map<Key, Info> infos = infos(game);
        double owners = dueOf(infos, inv, recipe)[0], own = 0;
        for (Info i : infos.values()) if (i.key.recipe() == recipe && i.common) own += inv.owned(i.key, Owner.REAL_ESTATE) * baseFee(i);
        return new double[] {owners, own};
    }

    /**
     * What the account still owes, and what the pool's does for the facility (Parking's callDue), less the cash of both: what the owners'
     * next fees carry beside the month's own budget (REV-HO1 4: a deficit nobody is billed for is nobody's).
     */
    private double carried(Game game, int recipe) {
        Account a = accounts.get(recipe);
        Parking.Pool pool = game.getSectors().realEstate().parking().pool(recipe);
        return (a == null ? 0 : a.callDue - a.cash) + (pool == null ? 0 : pool.callDue() - pool.commonCash());
    }

    /**
     * The charges per home of each class for the next settlement. tax: the title's share of the template's property tax (a common title's
     * with its interest in the common facility, as it is assessed), which the treasury is paid by the title itself. A freehold home pays
     * no fee, all its other costs privately and its power as heat; a common home's fee is its weight of ONE figure per structure, the
     * common budget and the facility's carry over its receipts as last struck, with the account's and the pool's standing call or cash
     * shared by the owners' weights (carried()), and never less than nothing: what the owners are asked in all is the shared budget and
     * the management less the parking's receipts. Its private costs are the units' own share of the repairs, and its heat its power as a
     * house's (PW8: the owner pays its home's power to the utility, so the fee no longer holds it and the lender counts it beside the
     * fee). A recipe nobody has bought in quotes the same figure, so the first buyer underwrites the facility's deficit too.
     */
    public Map<Key, Charge> unitCharges(Game game) { return unitCharges(game, infos(game)); }

    Map<Key, Charge> unitCharges(Game game, Map<Key, Info> infos) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        Parking parking = game.getSectors().realEstate().parking();
        Map<Integer, Double> call = new HashMap<>();              // per unit of weight, beside a home's own budget
        for (Info i : infos.values()) if (i.common) call.computeIfAbsent(i.key.recipe(), r -> {
            double w = ownersWeight(inv, r);
            return facilityDue(parking.pool(r)) + (w > 0 ? carried(game, r) / w : 0);
        });
        Map<Key, Charge> out = new LinkedHashMap<>();
        for (Info i : infos.values()) {
            double tax = i.share * i.p.tax();
            if (!i.common) {
                // PW8: its power is the owner's own bill to the utility (HomePower), not a cost paid to Real Estate; its heat stays what the lender counts.
                double cost = (1 - i.phi) * i.w * (i.p.repairs() + i.service + i.p.water());
                out.put(i.key, new Charge(tax, 0, cost, (1 - i.phi) * i.w * i.p.power()));
                continue;
            }
            out.put(i.key, new Charge(tax, Math.max(0, baseFee(i) + i.w * call.get(i.key.recipe())), (1 - i.phi) * i.w * (1 - COMMON_REPAIR) * i.p.repairs(),
                    (1 - i.phi) * i.w * i.p.power()));
        }
        return out;
    }

    /** The manager's own work in a class's private cost, of it: a freehold home's staff, if its building has any; a common home's is all in the fee. */
    private static double serviceShare(Info i) {
        double all = i.p.repairs() + i.service + i.p.water();   // PW8: the cost paid has no power in it
        return i.common || !(all > 0) ? 0 : i.service / all;
    }

    /** What of the private costs paid, by recipe, is the manager's own work, its taxable sale. */
    public double serviceOf(Map<Integer, Double> costs) {
        double s = 0;
        Set<Integer> seen = new java.util.HashSet<>();
        for (ClassRow r : classes.values()) if (seen.add(r.recipe)) s += r.service * costs.getOrDefault(r.recipe, 0.0);
        return s;
    }

    /** Strikes the charges into the class rows: step h of the month. */
    void strikeCharges(Game game) { strikeCharges(game, infos(game)); }

    void strikeCharges(Game game, Map<Key, Info> infos) {
        for (Map.Entry<Key, Charge> e : unitCharges(game, infos).entrySet()) {
            ClassRow r = row(infos.get(e.getKey()));
            r.tax = e.getValue().tax(); r.fee = e.getValue().fee(); r.ownerCost = e.getValue().ownerCost(); r.heat = e.getValue().heat();
            r.service = serviceShare(infos.get(e.getKey()));
        }
        struck = true;
    }

    /* ===================== the common accounts ===================== */

    private Account account(int recipe, boolean create) {
        Account a = accounts.get(recipe);
        if (a == null && create) { a = new Account(); a.recipe = recipe; accounts.put(recipe, a); }
        return a;
    }

    /**
     * Sets a common recipe's account share and the parking facility's common share to what the titles now hold, up or down. Called
     * at every closing of the recipe: with no owner and no account there is nothing to set (no account is made for none).
     */
    void refreshShare(Game game, int recipe) { setShare(game, recipe, commonShare(game, recipe)); }

    /**
     * A recipe's structures have changed: completed, taken down or lost (HousingInventory.onPhysicalChange(), once they stand or are gone). Its titles
     * are another share of what stands, so the account's and the facility's shares are set again; a recipe nobody but Real Estate holds and with no
     * account has none to set.
     */
    void physicalChanged(Game game, int recipe) {
        if (accounts.containsKey(recipe) || ownersWeight(game.getBuildingManager().getHousingInventory(), recipe) > 0) refreshShare(game, recipe);
    }

    /** ...the same, from the month's titles (MonthContext), which the caller has read again after the last title moved. */
    void refreshShare(MonthContext m, int recipe) { setShare(m.game, recipe, commonShare(m, recipe)); }

    /** commonShare(game, recipe) from the month's titles: the same sum, over the context's classes. */
    double commonShare(MonthContext m, int recipe) {
        double structures = 0, weight = 0;
        boolean common = false;
        for (Info i : m.infos.values()) if (i.key.recipe() == recipe) {
            structures = i.stock.structures();
            common = i.common;
            Held h = m.held.get(i.key);
            for (Owner o : Owner.values()) if (o != Owner.REAL_ESTATE) weight += h.owned(o) * i.w;
        }
        return common && structures > 0 ? Math.min(1, weight / structures) : 0;
    }

    private void setShare(Game game, int recipe, double s) {
        Account a = account(recipe, s > 0);
        if (a != null) a.share = s;
        Parking par = game.getSectors().realEstate().parking();
        if (par.pool(recipe) != null && (s > 0 || a != null)) par.setCommonShare(recipe, s);
    }

    /**
     * The common accounts' settlement, once a month at the household settlement: each account takes the fees its owners paid
     * (fees, by recipe), owes Real Estate its due (s x the homes' common budget), what it still owed and what the pool still owes for
     * the facility (Parking's callDue), pays it all at cost (markup 0) from the parking pool's common cash FIRST (the pool's cash stays
     * its own, only what pays is drawn) and then its own cash, and what it cannot pay stays owed, the homes' and the facility's in
     * their shares, and is billed to the owners with the next fees. Returns what Real Estate was paid. The caller has taken the fees
     * off the owners.
     */
    public double settleCommon(Game game, Map<Integer, Double> fees) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        RealEstate re = game.getSectors().realEstate();
        Map<Key, Info> infos = infos(game);
        TreeSet<Integer> recipes = new TreeSet<>(accounts.keySet());
        for (Info i : infos.values()) if (i.common && ownersWeight(inv, i.key.recipe()) > 0) recipes.add(i.key.recipe());
        if (fees != null) recipes.addAll(fees.keySet());
        double paidTotal = 0;
        for (int r : recipes) {
            boolean common = infos.values().stream().anyMatch(i -> i.key.recipe() == r && i.common);
            if (!common && !accounts.containsKey(r)) continue;
            Account a = account(r, true);
            a.received = fees == null ? 0 : fees.getOrDefault(r, 0.0);
            double[] due = common ? dueOf(infos, inv, r) : new double[2];
            a.due = due[0];
            a.share = common ? commonShare(game, r) : 0;
            a.cash += a.received;
            Parking.Pool pool = re.parking().pool(r);
            double owe = a.due + a.callDue, service = due[1] + a.callService, facility = pool == null ? 0 : pool.callDue(), all = owe + facility;
            a.drawn = pool == null ? 0 : re.parking().drawCommon(r, all);
            double fromCash = Math.min(a.cash, all - a.drawn), left = all - a.drawn - fromCash;
            a.cash -= fromCash;
            a.paid = a.drawn + fromCash;
            // the homes' due and the facility's are one creditor's: each is paid in its share, and the manager's own work in each with it
            double x = !(left > 0) ? 1 : Math.max(0, Math.min(1, a.paid / all));
            a.facility = x == 1 ? facility : facility * x;
            double own = service * x + (a.facility > 0 ? re.parking().payCall(r, a.facility) : 0);
            a.callDue = x == 1 ? 0 : owe * (1 - x);
            a.callService = x == 1 ? 0 : service * (1 - x);
            if (!(a.share > 0)) {                                   // every title is Real Estate's again: what is still owed it owes itself, and nothing is owed
                a.callDue = a.callService = 0;
                if (pool != null) re.parking().payCall(r, pool.callDue());
            }
            re.parkingRecovered(a.paid, own);
            paidTotal += a.paid;
        }
        return paidTotal;
    }

    /* ===================== the lender's value, the quote and the listing pace ===================== */

    /** The rent a class asks when it is in balance: the landlords' yield on its capital, or what it must ask to carry itself and clear the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). */
    static double normalAsk(Info i) {
        return Math.max(i.capital * RealEstate.LANDLORD_YIELD / 12, i.opCarry() * (1 + RealEstate.BUILD_MARGIN));
    }

    /**
     * The cap rate a class's lender value is struck at: the yield its NORMAL net income makes on the title's capital (never under
     * MIN_CAP), plus PASS of the lender's rate move from neutral, and never under MIN_CAP in all. The income is the home's normal net
     * rent and, where the project is held in common, its weight of what the facility makes let in full at its anchor, as the title's
     * capital holds its weight of the facility's. So V_L is the title's capital at the normal ask, full occupancy, a facility let at
     * its anchor and the neutral rate, however heavy its carry: a carry heavier than the yield does not make every home worth 50 years
     * of a rent that is not paid.
     */
    private double capRate(double rateMove, Info i) {
        double base = i.title() > 0 ? 12 * (normalAsk(i) - i.opCarry() + i.facilityNormalNet()) / i.title() : 0;
        return Math.max(MIN_CAP, Math.max(MIN_CAP, base) + PASS * rateMove);
    }

    private double vL(Info i, double occupancy, double rateMove) {
        double noi = i.ask * occupancy - i.opCarry() + i.facilityNet();         // after the facility's actual receipts and carry, its weight's share
        return noi > 0 ? 12 * noi / capRate(rateMove, i) : 0;
    }

    /** V_L of a class from the month's titles and rates. */
    private double vL(MonthContext m, Info i) {
        Held h = m.held.get(i.key);
        double owned = h.owned(Owner.REAL_ESTATE);
        return vL(i, owned > 0 ? h.occupied(Owner.REAL_ESTATE) / owned : 1, m.rateMove());
    }

    /** What a landlord who must borrow at the lender's rate would pay for one home of the class: 12 x NOI / cap rate, 0 where the home earns nothing. */
    public double vL(Game game, Key key) {
        Info i = infos(game).get(key);
        if (i == null) return 0;
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double owned = inv.owned(i.key, Owner.REAL_ESTATE);
        return vL(i, owned > 0 ? inv.occupied(i.key, Owner.REAL_ESTATE) / owned : 1, rateMove(game));
    }

    /** The cap rate (MIN_CAP at the least) V_L is struck at. */
    public double capRate(Game game, Key key) {
        Info i = infos(game).get(key);
        return i == null ? 0 : capRate(rateMove(game), i);
    }

    /**
     * How far the month's funded demand and its asks are apart, -1 to 1: their gap over the larger of them, but never over less than a month's
     * turnover of the class (SELL_PACE of its homes), so a few estates waiting in a class of a thousand homes do not sink its price.
     */
    static double pressure(double wanted, double offered, double homes) {
        return Math.max(-1, Math.min(1, (wanted - offered) / Math.max(Math.max(wanted, offered), Math.max(SELL_PACE * homes, 1e-9))));
    }

    /**
     * What the quote leans toward: the pressure's EPS over itself, and the lender's value where the quote is under it and no pressure says
     * otherwise. A landlord who can buy a home for less than the rent makes it worth holds it and does not ask less, so a class nobody
     * trades does not drift to nothing: it waits at the lender's value for the first household that would pay more.
     */
    static double leans(double quote, double vL, double x) {
        double base = quote < vL ? quote + (vL - quote) * (1 - Math.abs(x)) : quote;
        return base * (1 + EPS * x);
    }

    /** The share of its stock of a class Real Estate lists in a month: nothing at or under its reserve, the whole SELL_PACE at SELL_GAP over it. */
    static double pace(double quote, double reserve) {
        if (!(quote > reserve)) return 0;
        if (!(reserve > 0)) return 1;
        return Math.min(1, (quote / reserve - 1) / SELL_GAP);
    }

    /**
     * RESERVE (HO1-G, 2026-12-01): what Real Estate asks a home of a class to fetch before it sells one. What the home is worth let
     * (V_L), at the year's mean of the class's empty homes; or, while it would put another up, what that costs today (title()) if it
     * is more: the whole difference while the class is no emptier than NATURAL_VACANCY over the year, none of it at twice that
     * (estimated), the part between.
     * WHY: this was the month's V_L alone, the month's ask at the month's occupancy, which sinks under cost with the rents in a slump:
     * the company sold its homes at 47-92% of their cost (a loss of .1 to .4% of GDP a year in two towns' early slumps: measured,
     * docs/queue/HO1-notes.md, "HO1-G settled", 5) while it put new ones up at the whole of it. A builder in a slump cuts about 5-6% off
     * a price with a fifth of margin in it (NAHB, 2025), and a seller facing a loss asks more and waits (Genesove and Mayer 2001):
     * nobody sells under the cost of what they mean to build again. Where homes stand empty for good nobody would put another up, and
     * there a home does fetch less than one costs to build (Glaeser and Gyourko 2005), so there the company sells at what it is worth let.
     */
    private double reserve(MonthContext m, Info i) {
        ClassRow r = classes.get(i.key);                    // (a reading makes no row)
        double empty = r == null ? 0 : r.empty, v = vL(i, 1 - empty, m.rateMove()), cost = i.title();
        return cost > v ? v + (cost - v) * Math.max(0, Math.min(1, 2 - empty / NATURAL_VACANCY)) : v;
    }

    /** What Real Estate asks a home of the class to fetch before it sells one, this month (what list() lists against). */
    public double reserve(Game game, Key key) {
        Info i = infos(game).get(key);
        return i == null ? 0 : reserve(new MonthContext(game, infos(game)), i);
    }

    /** Real Estate's cash above SPARE_MONTHS of what its own homes cost to operate. */
    double spareCash(Game game, Map<Key, Info> infos) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double outgoings = 0;
        for (Info i : infos.values()) outgoings += inv.owned(i.key, Owner.REAL_ESTATE) * i.opCarry();
        return spare(game, outgoings);
    }

    /** ...the same, from the month's titles. */
    double spareCash(MonthContext m) {
        double outgoings = 0;
        for (Info i : m.infos.values()) outgoings += m.held.get(i.key).owned(Owner.REAL_ESTATE) * i.opCarry();
        return spare(m.game, outgoings);
    }

    private static double spare(Game game, double outgoings) {
        RealEstate re = game.getSectors().realEstate();
        return Math.max(0, game.getEconomyManager().getSectorCash(re.key()) - SPARE_MONTHS * outgoings);
    }

    /**
     * What Real Estate's housing debt is secured on (REV-HO1 5): the titles it holds at their share of their projects' whole capital, the
     * facility's in it, and the projects it is building at all of theirs: Real Estate's balance sheet's homes, and the base HousingMarket
     * shares its debt over.
     */
    private double collateral(Game game, Map<Key, Info> infos) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double sum = 0;
        for (Info i : infos.values()) sum += (inv.owned(i.key, Owner.REAL_ESTATE) + i.stock.pipeline()) * i.book();
        return sum;
    }

    /** ...the same, from the month's titles. */
    private double collateral(MonthContext m) {
        double sum = 0;
        for (Info i : m.infos.values()) sum += (m.held.get(i.key).owned(Owner.REAL_ESTATE) + i.stock.pipeline()) * i.book();
        return sum;
    }

    /** What the sale of homes releases of Real Estate's mortgages, with this much capital behind its debt: the titles' share of it, no more than its mortgages owe. */
    private static double released(Game game, Info i, double homes, double collateral) {
        BusinessDebtManager lender = game.getEconomyManager().getBusinessDebtManager();
        String re = game.getSectors().realEstate().key();
        return collateral > 0 ? Math.min(lender.getMortgagePrincipal(re), lender.getPrincipal(re) * Math.min(1, homes * i.book() / collateral)) : 0;
    }

    /* ===================== the cohorts ===================== */

    /**
     * Takes in the homes the month's estates and leavers left, and the spare ones of households that became one (HouseholdBalance's captures): step a. Their owners were gone before the
     * settlement billed anybody (HouseholdBalance.followThePeople runs ahead of payOwnerBills), so the month is the cohort's to accrue.
     */
    void intakeFlows(Game game, HouseholdBalance balance) {
        takeIn(game, balance.takeHomesToEstate(), Kind.ESTATE);
        takeIn(game, balance.takeHomesOutbound(), Kind.OUTBOUND);
        takeIn(game, balance.takeHomesSpare(), Kind.SPARE);
    }

    /**
     * ...and the month's defaults, after accrual: payOwnerBills billed the owner this month's interest, tax, fees and costs on the
     * same opening position and what it could not pay is in its arrears already, so a new default's claims are exactly the arrears it
     * brought, and its cohort's first accrual is the next month's (REV-HO1 3: before, the sale's claims charged the default month twice).
     */
    void intakeDefaults(Game game, HouseholdBalance balance) {
        // ...an uninsured loan defaults more where the bank passes its risk on: by LAX_PD for every unit of the laxity ITS contract was made at, each contract's
        // taken when it was lent (LP1; Keys et al. 2010), not the book's balance-weighted figure, at which a prudent vintage would default as a lax book does
        // and every new prudent loan would lower the rate the old lax ones default at
        takeIn(game, balance.takeDefaults(DEFAULT_RATE, DEFAULT_RATE, game.getBank().packages().laxTilt(balance.homeContracts())), Kind.DEFAULT);
    }

    /**
     * Makes the flows' homes a cohort of the kind (coalesced by kind, source cell, class and insurance: a row is never made for a
     * count) and moves their titles from the households to the estate or the outbound owner, vacated. A title the inventory does not
     * hold is not made up: the cohort takes the homes it can and the position's other fields in their share. What is owed on a home that was lost
     * (HomeKey.lost) has no home to sell: what its estate had left for it is paid and the rest is a loss now, the lender's of the loan.
     */
    void takeIn(Game game, List<HomeFlow> in, Kind kind) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        TreeSet<Integer> recipes = new TreeSet<>();                // a recipe's share is set once, from what the titles hold when the flows are in
        double titleless = 0;                                      // loans whose homes have no title left to take: none but a rounding's
        Posting onLost = new Posting();
        onLost.physical = true;
        // the titles, once a class: every flow's homes in it, and the share of them it holds
        Map<Key, double[]> titles = new LinkedHashMap<>();
        double[][] of = new double[in.size()][];
        for (int i = 0; i < of.length; i++) {
            HomeFlow f = in.get(i);
            if (f.total() == null || f.key().lost() || !(f.total().homes > 0)) continue;
            of[i] = titles.computeIfAbsent(new Key(f.key().recipe(), f.key().dwelling()), k -> new double[2]);
            of[i][0] += f.total().homes;
        }
        Owner to = kind == Kind.ESTATE ? Owner.ESTATE : Owner.OUTBOUND;
        for (Map.Entry<Key, double[]> e : titles.entrySet()) {
            Key key = e.getKey();
            double wanted = e.getValue()[0], homes = Math.min(wanted, inv.owned(key, Owner.HOUSEHOLD));
            if (!(homes > 0)) continue;
            inv.occupy(key, Owner.HOUSEHOLD, Math.max(0, inv.occupied(key, Owner.HOUSEHOLD) - homes));
            // ...and what the holding can give up vacant: a title is never moved past its own rounding (the transfer refuses it, and a month that threw here was lost whole)
            homes = Math.min(homes, inv.vacant(key, Owner.HOUSEHOLD));
            if (!(homes > 0)) continue;
            inv.transfer(key, Owner.HOUSEHOLD, to, homes, 0);
            recipes.add(key.recipe());
            e.getValue()[1] = homes < wanted ? homes / wanted : 1;
        }
        for (int i = 0; i < of.length; i++) {
            HomeFlow f = in.get(i);
            HomePosition p = f.total();
            if (p == null) continue;
            int insuredAt = f.key().insured() ? 1 : 0;
            double contractPart = Math.max(0, p.balance - p.latePrincipal);        // LP1: the arrears were advanced to the holders on the schedule: they are the bank's, not the packages'
            pkgIntake[insuredAt] += contractPart;                                  // LP1: the loans that left their contracts, for the packages' claims
            if (kind == Kind.DEFAULT) pkgDefaults[insuredAt] += p.balance;
            if (f.key().lost()) {
                Cohort c = owing(f, kind, p.lost);
                settle(game, c, c.homes, f.cash(), onLost, monthRules(game));
                onLost.gain -= f.cash();
                add(ESTATES_PAID_ON_LOST, f.cash());
                continue;
            }
            double homes = of[i] == null ? 0 : p.homes * of[i][1];
            if (!(homes > 0)) { titleless += p.balance; pkgWrittenOff[insuredAt] += contractPart; continue; }
            String cell = kind == Kind.OUTBOUND ? null : f.cell();
            // RES5: fresh homes ask the class's quote read down to the ask grid, never under the tick (REV-RES5 4), and join a row of their
            // seller at that point or at most JOIN_STEPS under it (entering()), never one over it: no fresh homes lift a marked-down row's ask
            // (REV-RES5 3), and each home's ask stays within JOIN_STEPS + 1 steps of its own schedule (the delta looks on 1553f908f and 80cfab01a), or the market's point once that falls under it (WRS1, markAsksDown()).
            double struckAt = struck(new Key(f.key().recipe(), f.key().dwelling()));
            double fresh = !(struckAt > 0) ? 0 : entering(struckAt, a -> cohorts.find(
                new CohortKey(kind, cell, f.key().recipe(), f.key().dwelling(), f.key().insured(), a)) != null);
            Cohort c = cohorts.receiving(new CohortKey(kind, cell, f.key().recipe(), f.key().dwelling(), f.key().insured(), fresh));
            // ...and what they cost and owe whole: a title short by a rounding takes no loan off the bank's book; the row's months listed its
            // homes' mean, the fresh ones none (monthsOf), not the oldest's.
            c.age = monthsOf(c.homes, c.age, homes, 0);
            c.homes += homes; c.basis += p.basis; c.balance += p.balance; c.rateWeight += p.rateWeight;
            add(COHORT_HOMES_IN, homes); add(COHORT_VALUE_IN, homes * c.ask);    // what came in at its ask, apart from the markdown (0 not struck: the listing books it)
            c.owedLoan += p.owedLoan; c.owedFee += p.owedFee; c.owedTax += p.owedTax; c.owedCost += p.owedCost;
            c.lateLoan += p.latePrincipal; c.lateRate += p.lateRate; c.lateInterest += p.owedLoan;      // LP1: the arrears it brought: the bank's, paid back first (pay())
            // LP1: a cohort taken in before the month's accrual (an estate, a leaver, a spare home: intakeFlows()) accrues the month on the contracts' part as well, and the packages' pass-through
            // has paid the holders that month's interest on the schedule, the bank advancing it as it does for arrears: so that month's interest is the bank's first, and the holders are paid it once
            if (kind == Kind.ESTATE || kind == Kind.OUTBOUND || kind == Kind.SPARE) c.lateInterest += Math.max(0, p.rateWeight - p.lateRate) / 12;
        }
        if (onLost.calls > 0) post(game, onLost);
        if (titleless > 0) { game.getBank().writeOffHomeMortgages(titleless); add(LOSS_UNINSURED, titleless); }
        for (int recipe : recipes) refreshShare(game, recipe);
    }

    /** A flow's claims as a row of their own, of so many homes: what one settlement pays in their order (never a row of the market's). */
    private static Cohort owing(HomeFlow f, Kind kind, double homes) {
        HomePosition p = f.total();
        Cohort c = new Cohort();
        c.kind = kind; c.cell = f.cell(); c.recipe = f.key().recipe(); c.dwelling = f.key().dwelling(); c.insured = f.key().insured();
        c.homes = homes; c.basis = p.basis; c.balance = p.balance; c.rateWeight = p.rateWeight;
        c.owedLoan = p.owedLoan; c.owedFee = p.owedFee; c.owedTax = p.owedTax; c.owedCost = p.owedCost;
        c.lateLoan = p.latePrincipal; c.lateRate = p.lateRate; c.lateInterest = p.owedLoan;      // LP1
        return c;
    }

    /** Each cohort owes a month more: the interest on its balance, and the charges on its homes, all of it owed to be paid from the sale. Step b. (Its months listed are counted by markAsksDown().) */
    void accrue() {
        for (Cohort c : cohorts.values()) {
            ClassRow r = classes.get(c.key());
            c.owedLoan += c.rateWeight / 12;
            c.lateInterest += c.lateRate / 12;                                   // LP1: ...of which the arrears' own is the bank's, first
            if (r != null) {
                c.owedTax += r.tax * c.homes;
                c.owedFee += r.fee * c.homes;
                c.owedCost += r.ownerCost * c.homes;
            }
        }
    }

    /* ===================== the exits and the markdown (RES5) ===================== */

    /**
     * RES5: Real Estate puts up `structures` structures' worth of a recipe's homes for sale, standing: its spare-capacity rule's or its
     * distress rule's decision (Game.retire(), where a demolition was refused since HO1). Each class takes its share of the structures,
     * no more than its titles not already listed to exit, into the intent's row at the class's quote (the
     * comparable: spec-real-estate 6.2, "not a mandatory rental-value floor"). Nothing physical moves and no money: the homes stand, keep
     * their tenants and their bills, and are Real Estate's until a buyer pays for one. Returns the homes put up.
     */
    public double exit(Game game, BuildingsTemplate t, long structures, Intent intent) {
        HousingRecipe r = t == null ? null : t.getHousingRecipe();
        if (r == null || structures <= 0 || intent == null) return 0;
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double put = 0;
        for (HousingInventory.Stock s : inv.stock()) {                    // the classes it holds (standingHeld())
            if (s.key().recipe() != t.getId()) continue;
            Key key = s.key();
            double take = Math.min(structures * (double) s.dwelling().count(), Math.max(0, inv.owned(key, Owner.REAL_ESTATE) - exitHomes(key)));
            if (!(take > DUST)) continue;
            double struckAt = struck(key);
            double at = !(struckAt > 0) ? 0 : entering(struckAt, a -> exits.containsKey(new ExitKey(t.getId(), key.dwelling(), intent, a)));
            Exit e = exits.computeIfAbsent(new ExitKey(t.getId(), key.dwelling(), intent, at), k -> {   // a row at that ask: as a cohort's
                Exit n = new Exit();
                n.recipe = k.recipe(); n.dwelling = k.dwelling(); n.intent = k.intent(); n.ask = k.ask();
                return n;
            });
            e.age = monthsOf(e.homes, e.age, take, 0);                  // the row's months listed its homes' mean, the fresh ones none
            e.homes += take;
            add(EXIT_HOMES_IN, take); add(EXIT_VALUE_IN, take * e.ask);
            put += take;
        }
        return put;
    }

    /**
     * REV-WRS1 P1: the least point of the grid the market may cut a row of owners who live on to (a spare home's, a trader's): the one
     * that pays what each of its homes will owe when next it can sell, the month's interest and charges accrued first (accrue()), so a
     * cut never sells it short (soldShort()). 0 for the other rows, whose sellers sell at the market whatever is owed.
     */
    double owesPoint(Cohort c) {
        if (!(c.kind == Kind.SPARE || c.kind == Kind.TRADE) || !(c.homes > 0)) return 0;
        ClassRow r = classes.get(c.key());
        double owed = c.balance + c.owedLoan + c.owedTax + c.owedFee + c.owedCost + c.rateWeight / 12
                + (r == null ? 0 : (r.tax + r.fee + r.ownerCost) * c.homes);
        if (!(owed > 0)) return 0;
        double each = owed / c.homes, at = gridFloor(each);
        return at >= each ? at : askAt(stepOf(at) + 1);
    }

    /** An exit's homes sold: off its row, with what they fetched and their months on the market. */
    private void soldFromExit(Exit e, double q, double gross) {
        double sold = Math.min(q, e.homes);
        e.homes = Math.max(0, e.homes - q);
        add(EXIT_HOMES_SOLD, sold); add(EXIT_VALUE_SOLD, gross); add(EXIT_MONTHS_SOLD, sold * e.age);
    }

    /**
     * RES5, the month's last step: every row the month offered that is still unsold asks `markdown` less next month, never under the tick
     * (an ask at it stays there: the home is held, never given away), and what that took off the asks is the month's markdown flow, kept
     * apart from what came in and what sold. A row counts the month listed. Then the rows are keyed by their asks again.
     * WRS1: a row of the sellers who must never asks over the market: when the class's quote has fallen under its ask, the row is cut to the
     * quote's point of the grid, where the seller's fresh homes enter (struck()) and so its row there, booked as markdown with the step.
     * Down only: a rising quote lifts no ask, and an ask under the market keeps its own schedule; Real Estate's exits keep theirs. A row's
     * ask moves nowhere else: inflation and other sellers' homes neither lift it nor cut it. WHY (WRS1, KeptCheck's city on the laptop): in
     * a falling market each row stayed on its own schedule over the market, unsold, while each month's fresh homes entered under it as a
     * row of their own: main held 50,750 rows at month 1,229 at a median 2.0 times the quote, a twin 143,837 at month 1,129 at 11.8
     * times, months and years listed, and the month cost what the city's age had piled up, not its size. A seller who must sell does not
     * hold out over the market: a foreclosed home is listed at its broker's price opinion and cut while it does not sell, an estate at
     * its appraisal (Campbell, Giglio and Pathak 2011, AER 101(5): forced sales after a foreclosure or a death go at a discount).
     * REV-WRS1 P1: a spare home's owners and a trader live on in the city and nobody has defaulted, so the market cuts their row no lower
     * than the point that pays what its homes owe (owesPoint()): an owner under water holds an ask over a falling market (Genesove and
     * Mayer 1997, AER 87(3), the equity constraint), and the cut never makes them sell short (soldShort()).
     */
    void markAsksDown() {
        double cut = 1 - markdown;
        double value = flow(MARKDOWN_COHORTS);
        for (Cohort c : cohorts.values()) {
            Listing lot = c.offered;
            if (lot != null && c.homes > 0) {
                c.age++;                                                     // a month listed, as an exit's
                if (c.ask > tick) {
                    double was = c.ask;
                    if (lot.lower == 0) {
                        lot.lower = gridFloor(lot.price * cut);
                        lot.market = struck(c.key());
                    }
                    c.ask = was == lot.price ? lot.lower : gridFloor(was * cut);
                    double market = lot.market;
                    if (market > 0 && c.ask > market) c.ask = Math.min(c.ask, Math.max(market, owesPoint(c)));     // WRS1: ...never over the market's point, an owner's never under its debts' (P1)
                    value += c.homes * (was - c.ask);
                }
            }
            c.offered = null;
        }
        if (value != flow(MARKDOWN_COHORTS)) flows.put(MARKDOWN_COHORTS, value);
        for (Exit e : exits.values()) {
            if (e.offered && e.homes > 0) {
                e.age++;
                if (e.ask > tick) {
                    double was = e.ask;
                    e.ask = gridFloor(e.ask * cut);
                    add(MARKDOWN_EXITS, e.homes * (was - e.ask));
                }
            }
            e.offered = false;
        }
        exits.values().removeIf(e -> !(e.homes > DUST));
        rekey();
    }

    /**
     * Every row keyed again by its ask, as its ask has moved (the markdown, a first listing's strike, a redenomination): rows of a seller and
     * class that now ask the same, to the bit, are one row (absorb()), and no others meet, so no meeting moves an ask. In intake order,
     * so a reload keys as the city that saved did. Every ask the game strikes is a point of one grid (askAt()) and the markdown moves it a
     * point down, so a seller's rows meet on a point. WHY (REV-RES5 3 and its delta looks): rows keyed by their months listed met at other
     * asks, at their value-weighted ask lifting the cheaper row, at the lower one cutting the dearer faster than its markdown; then a cap
     * on a seller's asks met the nearest two at the lower, and cut the same homes again and again, as far as the asks lay apart.
     */
    void rekey() {
        cohorts.clearIndex();
        cohorts.values().removeIf(c -> {
            Cohort there = cohorts.index(c);
            if (there == null) return false;
            merged(there.absorb(c), MARKDOWN_COHORTS, COHORT_VALUE_IN);
            c.next = null;
            return true;
        });
        List<Exit> rowsOfExits = new ArrayList<>(exits.values());
        exits.clear();
        for (Exit e : rowsOfExits) {
            Exit there = exits.putIfAbsent(e.exitKey(), e);
            if (there != null) merged(there.absorb(e), MARKDOWN_EXITS, EXIT_VALUE_IN);
        }
    }

    /* ----- the ask grid (RES5, the delta look on 80cfab01a) ----- */

    /** The grid's ratio, one step: what a month's markdown takes off, undone. */
    private double rise() { return 1 / (1 - markdown); }

    /**
     * RES5: the grid's n-th ask, the tick times rise() n times: every ask the game strikes is one of these (gridFloor()), the markdown
     * moves an ask one point down, and a redenomination scales the tick, so the asks with it, and no point moves. WHY (the delta look on
     * 80cfab01a): rows meet only at one ask, and asks struck from each month's quote and cut 1% a month met only at the tick, so a
     * seller's rows were as many as its months of homes unsold; a cap that met the two nearest at the lower cut the same homes again and
     * again. On a grid, homes taken in join their seller's row a step or two under them (entering()), and each home's ask is fixed
     * against its own schedule at intake, once.
     */
    double askAt(int n) {
        if (n <= 0) return tick;
        if (n >= ASKS_HELD) return tick * StrictMath.pow(rise(), n);
        Asks a = asks;
        if (a == null || a.tick() != tick || a.markdown() != markdown || n >= a.at().length) asks = a = Asks.of(tick, markdown, a, n);
        return a.at()[n];
    }

    /** The most grid points askAt() holds (SSP1): past them it works the point out each time, as it did. */
    static final int ASKS_HELD = 1 << 16;

    /**
     * askAt()'s points for one tick and markdown (SSP1), each the same expression's value, worked out once. WHY: gridFloor() walks the
     * grid a point at a time for every row the markdown cuts, and a StrictMath.pow a point was 2% of a month at 1,224.
     */
    private record Asks(double tick, double markdown, double[] at) {
        static Asks of(double tick, double markdown, Asks was, int n) {
            boolean same = was != null && was.tick() == tick && was.markdown() == markdown;
            int from = same ? was.at().length : 0;
            double[] at = new double[Math.min(ASKS_HELD, Math.max(n + 1, Math.max(64, 2 * from)))];
            if (same) System.arraycopy(was.at(), 0, at, 0, from);
            double rise = 1 / (1 - markdown);
            for (int i = Math.max(1, from); i < at.length; i++) at[i] = tick * StrictMath.pow(rise, i);
            at[0] = tick;
            return new Asks(tick, markdown, at);
        }
    }
    private Asks asks;

    /** ...an ask's point on the grid: the nearest step (an ask on the grid is its own). */
    int stepOf(double ask) { return ask > tick ? (int) Math.round(Math.log(ask / tick) / Math.log(rise())) : 0; }

    /** ...the dearest point of the grid at or under a price (to GRID_EPS, so an ask cut a step lands on its point), never under the tick. */
    double gridFloor(double x) {
        if (!(x > tick)) return tick;
        int n = (int) Math.floor(Math.log(x / tick) / Math.log(rise()));
        while (askAt(n + 1) <= x * (1 + GRID_EPS)) n++;
        while (n > 0 && askAt(n) > x * (1 + GRID_EPS)) n--;
        return askAt(n);
    }

    /**
     * What homes coming in at a point of the grid `at` ask: the dearest point at or under it, at most JOIN_STEPS steps down, at which a row
     * of their seller and class already asks (`has`), so they join that row; else `at`, a row of their own. A home's ask is then its own
     * schedule (the quote it came in at, less the markdown for each month listed) less under a step of rounding and at most JOIN_STEPS
     * steps, fixed at intake: rows meet only on a point, so no meeting cuts it again (a market fallen under it does: markAsksDown(), WRS1). WHY (the delta look on 80cfab01a): without it a
     * seller's rows were as many as its months of homes unsold, 55,353 in SaveFileCheck's city of 154 months, past its heap.
     */
    private double entering(double at, java.util.function.DoublePredicate has) {
        int n = stepOf(at);
        for (int j = 0; j <= JOIN_STEPS && n - j >= 0; j++) if (has.test(askAt(n - j))) return askAt(n - j);
        return at;
    }

    /**
     * What homes coming in ask: the class's quote, never under the tick, or 0 (not struck) while the class has no quote, for its first
     * listing to strike. WHY (REV-RES5 4): intake took a positive quote under the tick as it stood, and nothing raised it after: the
     * listing strikes only an ask not struck, and the markdown touches only asks over the tick, so the row listed and closed under it.
     */
    private double struck(Key key) {
        double q = quote(key);
        return q > 0 ? gridFloor(q) : 0;
    }

    /** What rows meeting changed of their asked value, booked (a rounding: they meet at one ask): a cut as the month's markdown, a gain as what came in. */
    private void merged(double cut, String markdown, String valueIn) {
        if (cut > 0) add(markdown, cut);
        else if (cut < 0) add(valueIn, -cut);
    }

    /* ===================== the closing ===================== */

    /**
     * ONE closing, for every sale: homes of a listing, sold to a household cell at a down payment tier (buyerCell, tier) or, for a
     * cohort's listing, bought by Real Estate (buyerCell null). Everything is checked first and a refusal (0 homes) has changed
     * nothing. Then, once each: the title (and occupancy: a tenant keeps the home it buys); for a household the position and the
     * cash from savings (down payment and closing tax), the loan with its premium financed (the bank lends it, the treasury is
     * paid the premium and the tax) and the seller paid the price; Real Estate as the seller prepays the sold homes' share of its
     * mortgages from the proceeds, tells its books (homesSold) and records the gain; a cohort as the seller pays its claims from
     * the proceeds in priority (tax, loan, fees, costs), a shortfall on the loan going to the treasury if insured and to the bank's
     * loss if not, and the net to the heirs, out of the city, or the defaulted cell. A lot's rows are sold whole, oldest first (sellLot()).
     */
    Closed close(Game game, Listing l, double q, String buyerCell, int tier) {
        MonthContext m = new MonthContext(game, infos(game));
        Closed closed = close(m, l, q, buyerCell, tier);
        settleRemnants(m);
        return closed;
    }

    /** ...the same with the month's class facts given (struck once); it reads the inventory itself, so the context's titles are read again by the caller. */
    Closed close(MonthContext m, Listing l, double q, String buyerCell, int tier) {
        Game game = m.game;
        if (l == null || !(q > 0) || !Double.isFinite(q) || !(l.price > 0)) return Closed.NONE;
        boolean reBuys = buyerCell == null;
        if (reBuys && l.cohort == null) return Closed.NONE;                       // no bid on its own listing
        if (!reBuys && (tier < 0 || tier >= HomeLoan.DOWN_TIERS.length)) return Closed.NONE;
        EconomyManager em = game.getEconomyManager();
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        RealEstate re = game.getSectors().realEstate();
        Map<Key, Info> infos = m.infos;
        Info info = infos.get(l.key);
        if (info == null) return Closed.NONE;
        Owner from = l.from();
        double available = l.occupied ? inv.occupied(l.key, Owner.REAL_ESTATE) : inv.vacant(l.key, from);
        if (l.cohort != null) available = Math.min(available, l.homes());
        if (l.occupied && l.cohort != null) return Closed.NONE;
        if (q > available * (1 + DUST) + DUST || q > l.left * (1 + DUST) + DUST) return Closed.NONE;
        q = Math.min(q, available);
        double gross = l.price * q;
        double down = reBuys ? 0 : HomeLoan.DOWN_TIERS[tier];
        boolean insured = !reBuys && HomeLoan.insured(down);
        double base = gross * (1 - down), premium = reBuys ? 0 : HomeLoan.premiumRate(down, m.rules.amortizationMonths()) * base;
        double loan = base + premium, tax = reBuys ? 0 : HomeLoan.CLOSING_TAX * gross;
        double cash = reBuys ? 0 : down * gross + tax;
        double collateral = l.cohort == null ? collateral(game, infos) : 0, released = l.cohort == null ? released(game, info, q, collateral) : 0;
        Bank bank = game.getBank();
        HouseholdBalance balance = game.getHouseholdBalance();
        if (reBuys) {
            if (em.getSectorCash(re.key()) < gross) return Closed.NONE;
        } else {
            Household cell = balance.cellByKey(buyerCell);
            if (cell == null || !(cell.households() > 0)) return Closed.NONE;
            Double left = m.cashLeft.get(buyerCell);
            if (cash > (left != null ? left : cell.savings() * cell.households()) * (1 + DUST)) return Closed.NONE;
            if (bank.homeRoom().refuses(insured, loan, 0, 0)) return Closed.NONE;
        }
        if (l.cohort == null && released > gross + spareCash(game, infos) + DUST * Math.max(game.getDenomination().money(1), gross)) return Closed.NONE;
        double rate = reBuys ? 0 : rate(game, insured);
        if (!reBuys) {
            HomePosition pos = new HomePosition();
            pos.homes = q; pos.basis = gross;
            pos.lend(contract(game, insured, rate, m.rules.amortizationMonths()), loan);
            try {
                balance.addHomes(buyerCell, new HomeKey(l.key.recipe(), l.key.dwelling(), insured), pos, cash);
            } catch (IllegalArgumentException refused) {
                return Closed.NONE;
            }
            m.cashLeft.computeIfPresent(buyerCell, (c, was) -> Math.max(0, was - cash));
        }
        double soldCapacity = inv.ownedCapacity(Owner.REAL_ESTATE, true);
        // the title, once
        if (reBuys) inv.transfer(l.key, from, Owner.REAL_ESTATE, q, 0);
        else if (l.occupied) inv.transfer(l.key, Owner.REAL_ESTATE, Owner.HOUSEHOLD, q, q);
        else {
            inv.transfer(l.key, from, Owner.HOUSEHOLD, q, 0);
            inv.occupy(l.key, Owner.HOUSEHOLD, inv.occupied(l.key, Owner.HOUSEHOLD) + q);
        }
        soldCapacity -= inv.ownedCapacity(Owner.REAL_ESTATE, true);
        // the money, once
        if (!reBuys) {
            bank.lendHomeMortgage(loan, insured);
            game.receiveHomeMarketCash(TreasuryJournal.HOME_CLOSING_TAX, tax);
            game.receiveHomeMarketCash(TreasuryJournal.HOME_PREMIUMS, premium);
            add(CLOSING_TAX_PAID, tax); add(PREMIUMS, premium); add(LOANS_ADVANCED, loan); add(DOWN_PAYMENTS, down * gross);
        } else {
            em.setSectorCash(re.key(), em.getSectorCash(re.key()) - gross);
            add(BOUGHT_VALUE, gross); add(BOUGHT_HOMES, q);
        }
        double prepaid = 0;
        if (l.cohort == null) {
            BusinessDebtManager lender = em.getBusinessDebtManager();
            double debtBefore = lender.getPrincipal(re.key());
            em.setSectorCash(re.key(), em.getSectorCash(re.key()) + gross);
            prepaid = em.prepayMortgagesFromCash(re.key(), released);
            re.homesSold(soldCapacity, collateral > 0 ? q * info.book() / collateral : 1, debtBefore, lender.getPrincipal(re.key()));
            add(PROCEEDS_REAL_ESTATE, gross); add(DEBT_PREPAID, prepaid); add(GAIN_REAL_ESTATE, gross - q * info.book());
            if (l.exit != null) soldFromExit(l.exit, q, gross);
        } else {
            Posting posting = new Posting();
            sellLot(game, l, q, gross, posting, m.rules);
            post(game, posting);
        }
        int seller = sellerOf(l.cohort);
        add("homes " + SELLERS[seller], q); add("value " + SELLERS[seller], gross);
        ClassRow r = row(info);
        r.monthHomes += q; r.monthValue += gross;
        l.left = Math.max(0, l.left - q);
        if (info.common) refreshShare(game, l.key.recipe());
        return new Closed(q, gross, reBuys ? 0 : loan, premium, tax, down * gross, released, prepaid);
    }

    /** The contract of the loans a month's closings make at the posted rate (HomeContracts): the month's, one to a kind. */
    private static HomeContracts.Contract contract(Game game, boolean insured, double rate, int amortization) {
        HomeContracts contracts = game.getHouseholdBalance().homeContracts();
        return contracts.get(insured, contracts.open(game.getMonth(), insured, rate, amortization));
    }

    /** What cohorts' sales pay out and book, summed over a closing's sales (or a month's), and posted once: post(). */
    private static final class Posting {
        final Object token = new Object();
        /** Whether what is being settled is a home destroyed (destroyed()): its loan's shortfall is no default insurer's to pay. */
        boolean physical;
        double tax, interest, principal, costs, service, lossInsured, lossUninsured, lossOther, gain, outbound, fromSavings, owedStill;
        /** LP1: lossUninsured by the kind of loan it was a loss on (uninsured 0, insured 1: a destroyed home's loan, whose insurer does not pay), the contracts' part of it alone (the arrears are paid first). */
        final double[] lossUninsuredBy = new double[2];
        final Map<Integer, Double> fees = new TreeMap<>();
        final Map<String, Double> heirs = new LinkedHashMap<>(), defaulted = new LinkedHashMap<>(), spare = new LinkedHashMap<>(), trade = new LinkedHashMap<>();
        /** What the sales of whole rows left of their titles, less than a rounding of each, by whose they are: Real Estate's, as what a remnant leaves is (settleRemnants()). */
        final Map<TitleKey, Double> rest = new LinkedHashMap<>();
        final List<Cohort> sold = new ArrayList<>();
        int calls, cohorts;
    }

    /**
     * A lot's sale of q homes for gross (WRS1): its rows sold whole, oldest first (the most months listed), as a listing service sells whole
     * listings and an exchange fills the orders at one price in the order they came. The rows the sale reaches past are sold whole and
     * leave the book (post()); the rows it ends in, listed as many months as each other, share what is left of it pro rata to their homes,
     * so no seller among them goes first by the rows' order (a time priority to the month, the clock's grain). Each row sold is paid its
     * homes' share of the gross and the last the rest of it, so what the buyers paid is what the sellers book; every row of a lot asks the
     * same, to the bit (list()), so each home fetches its own row's ask whichever rows sell, and a row the sale does not reach is not
     * touched. WHY (SSP1 Step 3): a sale that took a share of every row (pro rata) never emptied one, so a seller kept a row for every spell
     * of its homes unsold, and a city's rows grew with its age, not its homes: KeptCheck's city held 143,312 rows for 864 homes at month
     * 1,224, and its month cost four times its first.
     */
    private void sellLot(Game game, Listing l, double q, double gross, Posting p, CreditRules rules) {
        List<Cohort> rows = new ArrayList<>(l.cohorts.size());
        for (Cohort c : l.cohorts) if (c.homes > 0) rows.add(c);
        rows.sort(OLDEST_FIRST);
        int n = rows.size(), last = -1;
        double[] sold = new double[n];
        double left = q;
        for (int i = 0; i < n && left > q * ROUNDING; ) {
            int j = i;
            double tied = 0;
            while (j < n && rows.get(j).age == rows.get(i).age) tied += rows.get(j++).homes;
            boolean whole = left >= tied;                                      // the sale reaches past the month's rows: each sold whole
            for (int k = i; k < j; k++) { sold[k] = whole ? rows.get(k).homes : rows.get(k).homes * (left / tied); last = k; }
            left = whole ? left - tied : 0;
            i = j;
        }
        double paid = 0;
        for (int k = 0; k <= last; k++) {
            Cohort c = rows.get(k);
            double money = k < last ? gross * (sold[k] / q) : gross - paid;      // ...the last row sold the rest: the buyers' money, all of it booked
            paid += money;
            add(COHORT_MONTHS_SOLD, sold[k] * c.age);                         // RES5: its months on the market, for the mean over what sold
            settle(game, c, sold[k], money, p, rules);
        }
    }

    /** WRS1: a lot's rows in the order its sale takes them (sellLot()), the longest listed first; rows listed as long keep the lot's order, and share. */
    private static final Comparator<Cohort> OLDEST_FIRST = (a, b) -> Integer.compare(b.age, a.age);

    /** What some money paid of a row's claims, in their order: the property tax, the loan's interest, its principal, the common fees, the costs; and what is left of it. */
    private record Paid(double tax, double interest, double principal, double fees, double costs, double left) { }

    /** Pays `money` on the share f of a row's claims in their order, booked for post(). */
    private Paid pay(Cohort c, double f, double money, Posting p) {
        double left = money;
        double tax = Math.min(left, c.owedTax * f); left -= tax;
        double interest = Math.min(left, c.owedLoan * f); left -= interest;
        double principal = Math.min(left, c.balance * f); left -= principal;
        double fees = Math.min(left, c.owedFee * f); left -= fees;
        double costs = Math.min(left, c.owedCost * f); left -= costs;
        p.tax += tax; p.interest += interest; p.principal += principal; p.costs += costs;
        // LP1: the bank's advances on the arrears come back first, interest and principal both (the principal paid reimburses lateLoan x f before the contract's part:
        // nothing to book for it, the packages read the fall in the contract's part, contractLoans()); only the interest past the arrears' own is the contract's, shared by the packages' claims.
        pkgInterest[c.insured ? 1 : 0] += interest - Math.min(interest, c.lateInterest * f);
        ClassRow row = classes.get(c.key());
        if (row != null) p.service += row.service * costs;
        if (fees > 0) p.fees.merge(c.recipe, fees, Double::sum);
        return new Paid(tax, interest, principal, fees, costs, left);
    }

    /** A cohort's sale of q homes for gross: the claims on those homes' share of the row paid in priority from the proceeds, the shortfall on the loan, the net to its beneficiary (posted by post()). */
    private void settle(Game game, Cohort c, double q, double gross, Posting p, CreditRules rules) {
        double f = c.homes > 0 && q < c.homes * (1 - ROUNDING) ? q / c.homes : 1;      // all of the row but a rounding is all of it: no remnant is left to settle
        if (f == 1 && q < c.homes) p.rest.merge(new TitleKey(c.key(), c.owner(), false), c.homes - q, Double::sum);      // ...and its whole title goes
        if (!(c.kind == Kind.SPARE || c.kind == Kind.TRADE) || !soldShort(game, c, f, q, gross, p, rules)) {      // a trader lives on in the city as a spare home's owners do
            Paid paid = pay(c, f, gross, p);
            double short1 = c.balance * f - paid.principal();
            if (short1 > 0) {
                if (c.insured && !p.physical) p.lossInsured += short1;
                // LP1: the arrears are paid first, so the contract's part is short first: the packages bear only that part of it
                else { p.lossUninsured += short1; p.lossUninsuredBy[c.insured ? 1 : 0] += Math.min(short1, Math.max(0, c.balance - c.lateLoan) * f); }
            }
            p.lossOther += (c.owedLoan * f - paid.interest()) + (c.owedTax * f - paid.tax()) + (c.owedFee * f - paid.fees()) + (c.owedCost * f - paid.costs());
            p.gain += gross - c.basis * f;
            net(game.getHouseholdBalance(), c, paid.left(), p);
        }
        c.scale(1 - f);
        cohorts.loans = null;                                        // partial settlements change the balance too
        if (!(c.homes > 0)) p.sold.add(c);
        if (c.settled != p.token) { c.settled = p.token; p.cohorts++; }
        p.calls++;
    }

    /**
     * A spare home (or, HO2, a traded one) that sells for less than is owed on it: its owners live on in the city and nobody has defaulted, so they pay what is short from their
     * savings, theirs and no other household's of the cell, and the rest is owed still, on a home that is gone (HomeKey.lost), as after a fire
     * (destroyed()): what is left of the loan is lent again at the day's rate, on the month's contract, which is what a lender makes of a shortfall its
     * borrower carries. No insurer is called and nothing is written off. False when nothing is short, or there is nobody to owe it.
     */
    private boolean soldShort(Game game, Cohort c, double f, double q, double gross, Posting p, CreditRules rules) {
        HouseholdBalance balance = game.getHouseholdBalance();
        double owed = (c.balance + c.owedLoan + c.owedTax + c.owedFee + c.owedCost) * f, missing = owed - gross;
        if (!(missing > owed * 1e-12)) return false;
        Map<String, Double> owners = balance.whereTheyAre(c.cell);
        if (owners.isEmpty()) return false;
        double own = 0;
        for (Map.Entry<String, Double> o : owners.entrySet())
            own += balance.payFromSavings(o.getKey(), missing * o.getValue(), q * o.getValue() * Math.max(0, balance.cellByKey(o.getKey()).savings()));
        Paid paid = pay(c, f, gross + own, p);
        p.fromSavings += own;
        p.gain += gross - c.basis * f;                                           // their own money is no price of the home's
        if (missing - own > owed * 1e-12) {
            HomePosition left = new HomePosition();
            left.lost = q;
            left.owedLoan = Math.max(0, c.owedLoan * f - paid.interest()); left.owedTax = Math.max(0, c.owedTax * f - paid.tax());
            left.owedFee = Math.max(0, c.owedFee * f - paid.fees()); left.owedCost = Math.max(0, c.owedCost * f - paid.costs());
            left.behind = left.owed() > 0 ? q : 0;
            double principal = c.balance * f - paid.principal();
            if (principal > 0) left.lend(contract(game, c.insured, rate(game, c.insured), rules.amortizationMonths()), principal);
            p.owedStill += left.owed();
            for (Map.Entry<String, Double> o : owners.entrySet()) balance.oweOnLost(o.getKey(), new HomeKey(c.recipe, c.dwelling, c.insured, true), left.scaled(o.getValue()));
        }
        return true;
    }

    /** What is left to a row's beneficiary once its claims are paid: the heirs', the defaulted cell's, the cell's whose spare home it was, or out of the city's. */
    private static void net(HouseholdBalance balance, Cohort c, double net, Posting p) {
        if (!(net > 0)) return;
        Household cell = c.cell == null ? null : balance.cellByKey(c.cell);
        if (c.kind == Kind.ESTATE && cell != null) p.heirs.merge(c.cell, net, Double::sum);
        else if (c.kind == Kind.DEFAULT && cell != null && cell.households() > 0) p.defaulted.merge(c.cell, net, Double::sum);
        else if ((c.kind == Kind.SPARE || c.kind == Kind.TRADE) && c.cell != null) {     // ...or where its people are, when it has emptied since
            Map<String, Double> owners = balance.whereTheyAre(c.cell);
            Map<String, Double> to = c.kind == Kind.TRADE ? p.trade : p.spare;
            for (Map.Entry<String, Double> o : owners.entrySet()) to.merge(o.getKey(), net * o.getValue(), Double::sum);
            if (owners.isEmpty()) p.outbound += net;
        }
        else p.outbound += net;
    }

    /** Pays what the sales settled owe and are owed, once each: the treasury its tax, the bank its loans, the accounts their fees, Real Estate its costs, the insured and uninsured losses, and the nets. */
    private void post(Game game, Posting p) {
        Bank bank = game.getBank();
        RealEstate re = game.getSectors().realEstate();
        HouseholdBalance balance = game.getHouseholdBalance();
        game.receiveHomeMarketCash(TreasuryJournal.FORCED_SALE_TAX, p.tax);
        bank.takeHomeMortgage(p.principal, p.interest);
        double fees = 0;
        for (Map.Entry<Integer, Double> e : p.fees.entrySet()) { account(e.getKey(), true).cash += e.getValue(); fees += e.getValue(); }
        re.homeCostsRecovered(p.costs, p.service);         // booked as upkeep sold, as the owners' own costs are (the audit counts it in transit)
        add(CLAIM_TAX, p.tax); add(CLAIM_INTEREST, p.interest); add(CLAIM_PRINCIPAL, p.principal);
        add(CLAIM_FEES, fees); add(CLAIM_COSTS, p.costs);
        if (p.lossInsured > 0) {
            bank.receiveInsuranceClaim(game.payHomeClaims(p.lossInsured));
            add(LOSS_INSURED, p.lossInsured);
        }
        if (p.lossUninsured > 0) {
            bank.writeOffHomeMortgages(p.lossUninsured);
            add(LOSS_UNINSURED, p.lossUninsured);
            pkgWrittenOff[0] += p.lossUninsuredBy[0]; pkgWrittenOff[1] += p.lossUninsuredBy[1];
        }
        add(LOSS_OTHER, p.lossOther);
        add(GAIN_COHORTS, p.gain);
        balance.receiveEstateCash(p.heirs);
        for (Map.Entry<String, Double> e : p.heirs.entrySet()) add(NET_HEIRS, e.getValue());
        for (Map.Entry<String, Double> e : p.defaulted.entrySet()) { balance.receiveCash(e.getKey(), e.getValue()); add(NET_DEFAULTED, e.getValue()); }
        for (Map.Entry<String, Double> e : p.spare.entrySet()) { balance.receiveCash(e.getKey(), e.getValue()); add(NET_SPARE, e.getValue()); }
        for (Map.Entry<String, Double> e : p.trade.entrySet()) { balance.receiveCash(e.getKey(), e.getValue()); add(NET_TRADE, e.getValue()); }
        add(NET_OUTBOUND, p.outbound);
        add(SPARE_FROM_SAVINGS, p.fromSavings); add(OWED_ON_SPARE, p.owedStill);
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        for (Map.Entry<TitleKey, Double> e : p.rest.entrySet()) {
            double title = Math.min(e.getValue(), inv.vacant(e.getKey().key(), e.getKey().from()));
            if (title > 0) inv.transfer(e.getKey().key(), e.getKey().from(), Owner.REAL_ESTATE, title, 0);
        }
        for (Cohort c : p.sold) cohorts.remove(c);
        p.sold.clear();
    }

    /**
     * What the closings left too little of to sell (DUST or less in a row: no listing holds it, so no later sale could reach it): Real Estate takes the
     * title at what the row asks and the row is settled whole, its claims and its net. WHY: a row dropped with its loan still on it left the bank's book
     * short of what it lent, by a loan nobody repaid or wrote off. Run once the closings are done, not within them, so every closing of a lot reaches its rows before any is settled as a remnant.
     */
    private void settleRemnants(MonthContext m) {
        Posting p = new Posting();
        HousingInventory inv = m.game.getBuildingManager().getHousingInventory();
        EconomyManager em = m.game.getEconomyManager();
        double cash = 0, homes = 0;
        TreeSet<Integer> recipes = new TreeSet<>();
        Map<TitleKey, double[]> titles = new LinkedHashMap<>();
        for (Cohort c : cohorts.values()) if (c.homes <= DUST) {
            Key key = c.key();
            ClassRow r = classes.get(key);
            double gross = c.homes * (c.ask > 0 ? c.ask : r == null ? 0 : Math.max(0, r.quote));      // RES5: at its own ask
            if (c.homes > 0) titles.computeIfAbsent(new TitleKey(key, c.owner(), false), x -> new double[1])[0] += c.homes;
            cash += gross;
            settle(m.game, c, c.homes, gross, p, m.rules);
        }
        if (p.calls == 0) return;
        for (Map.Entry<TitleKey, double[]> e : titles.entrySet()) {
            double title = Math.min(e.getValue()[0], inv.vacant(e.getKey().key(), e.getKey().from()));
            if (!(title > 0)) continue;
            inv.transfer(e.getKey().key(), e.getKey().from(), Owner.REAL_ESTATE, title, 0);
            recipes.add(e.getKey().key().recipe());
            homes += title;
        }
        String re = m.game.getSectors().realEstate().key();
        em.setSectorCash(re, em.getSectorCash(re) - cash);
        add(BOUGHT_VALUE, cash); add(BOUGHT_HOMES, homes);
        post(m.game, p);
        if (homes > 0) m.resync();
        for (int recipe : recipes) refreshShare(m.game, recipe);          // ...and the owners' share of what is common is the titles they have left
    }

    /* ===================== a home destroyed (REV-HO1 8) ===================== */

    /**
     * HOMES DESTROYED, WHOEVER OWNED THEM: the owners' side of `structures` of a template about to be lost out of the `exposed` ones standing that no
     * demolition is ordered for (Game.homesDestroyed() is the whole of it). An owned home burns as a rented one does, so every holder's titles of the
     * template fall in the share that is lost: the owners' by cell and kind, the sellers' by row. There is no fire insurer in the city and nobody pays one
     * a premium (an owner's costs have no such line), so the structure is its owner's loss. What the title leaves is the lot: `land` is what the city paid
     * for all the plots, and a title has its share of it.
     *
     * The mortgage does not burn with its security: what is owed on the home is paid in a sale's order out of the lot's money, then out of what that owner
     * has saved, and WHAT NEITHER REACHES THE OWNER STILL OWES (REV-HO1's second look, 3), a personal debt on the loans it was lent on, at their rate, over
     * their months, and what was behind (HouseholdBalance.oweOnLost()). An insurer does not pay for the damage to a house, and nobody forgives the loan on
     * it: the lender loses what a borrower does not pay, when it defaults (intakeDefaults()), leaves or dies with too little (intakeFlows()). A seller's row
     * has no borrower left to owe, so what its lot does not pay is lost now. Returns the owners' part of `land`.
     *
     * LP1: the packages' view of it. A home is destroyed between months, after the month's packages step and before the tallies they read are cleared, so what it
     * settles for the pool is handed to the Book (LoanPackage.Book.destroyed()) for its next pool() and the tallies are put back as they were: the interest and the
     * losses of the pool's own rows it burnt, and, for the households' positions, the contracts' loans their owners paid off (the part of the contract that left the
     * city's positions, which the holders' claims rose by at the next passThrough, and which no cohort's fall would show).
     */
    double destroyed(Game game, BuildingsTemplate t, long structures, long exposed, double land) {
        if (t == null || t.getHousingRecipe() == null || structures <= 0 || exposed <= 0) return 0;
        double[] tallied = pkgIntake.clone(), interestWas = pkgInterest.clone(), writtenWas = pkgWrittenOff.clone();
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        HouseholdBalance balance = game.getHouseholdBalance();
        double x = Math.min(1, (double) structures / exposed), plots = Math.max(0, land);
        Map<String, Double> plotOf = new TreeMap<>();                        // a title's part of the plots, by dwelling
        HousingForms.Form form = HousingForms.of(t.getId());
        Parking.Capital capital = project(game.getEconomyManager(), t);
        double lost = 0, owners = 0, fromSavings = 0, owedStill = 0;
        for (HousingRecipe.Dwelling d : t.getHousingRecipe().mix()) plotOf.put(d.id(), plots / structures * titleShare(form, t.getHousingRecipe(), d, capital));
        Posting p = new Posting();
        p.physical = true;
        for (Cohort c : new ArrayList<>(cohorts.values())) if (c.recipe == t.getId() && c.homes > 0) {
            double q = c.homes * x, plot = q * plotOf.getOrDefault(c.dwelling, 0.0);
            lost += q; owners += plot;
            settle(game, c, q, plot, p, monthRules(game));
        }
        List<HomeFlow> flowsOut = balance.loseHomes(t.getId(), x);
        Map<String, Double> saved = new TreeMap<>();
        for (HomeFlow f : flowsOut) saved.computeIfAbsent(f.cell(), k -> { Household h = balance.cellByKey(k); return h == null ? 0.0 : Math.max(0, h.savings()); });
        for (HomeFlow f : flowsOut) {
            HomePosition o = f.total();
            Cohort c = owing(f, Kind.DEFAULT, o.homes);
            double plot = o.homes * plotOf.getOrDefault(c.dwelling, 0.0), owed = o.owed();
            double own = balance.payFromSavings(f.cell(), owed - plot, o.homes * saved.get(f.cell()));
            lost += o.homes; owners += plot; fromSavings += own;
            Paid paid = pay(c, 1, plot + own, p);
            p.gain += plot - c.basis;                                        // their own money is no price of the home's
            net(balance, c, paid.left(), p);
            p.calls++;
            boolean paidAll = !(owed - plot - own > owed * 1e-12);           // to the last cent the arithmetic holds
            // LP1: what the owners paid of the principal reimburses the bank's advance (latePrincipal) first, as a sale's does (pay()), and the contract's loans they paid off are what is past it,
            // taken in as a pool's sale takes them: the loans left are the contract's less that and the late principal less what was paid of it, never both cut in one share
            double contractPart = Math.max(0, o.balance - o.latePrincipal);
            pkgIntake[c.insured ? 1 : 0] += paidAll ? contractPart : Math.min(contractPart, Math.max(0, paid.principal() - o.latePrincipal));
            if (paidAll) continue;
            HomePosition left = o.afterPrincipal(paid.principal());
            left.homes = left.basis = 0;
            left.lost = o.homes; left.behind = Math.min(o.homes, o.behind);
            left.owedLoan = Math.max(0, o.owedLoan - paid.interest()); left.owedTax = Math.max(0, o.owedTax - paid.tax());
            left.owedFee = Math.max(0, o.owedFee - paid.fees()); left.owedCost = Math.max(0, o.owedCost - paid.costs());
            owedStill += left.owed();
            balance.oweOnLost(f.cell(), f.key().destroyed(), left);
        }
        if (!(lost > 0)) { handToPackages(game, tallied, interestWas, writtenWas); return 0; }
        inv.destroy(game.getBuildingManager().getStack(t), structures, exposed);
        post(game, p);
        handToPackages(game, tallied, interestWas, writtenWas);
        add(HOMES_DESTROYED, lost); add(LAND_OF_DESTROYED, owners); add(PAID_FROM_SAVINGS, fromSavings); add(OWED_ON_LOST, owedStill);
        return owners;                                                       // the shares of what is common are the titles' once the structures are gone (physicalChanged())
    }

    /** LP1: gives the Book what the packages' tallies gained since the snapshot (a home destroyed, between months) and puts the tallies back, so none is counted twice. */
    private void handToPackages(Game game, double[] intakeWas, double[] interestWas, double[] writtenWas) {
        LoanPackage.Book book = game.getBank().packages();
        for (int k = 0; k < 2; k++) {
            book.destroyed(k == 1, pkgIntake[k] - intakeWas[k], pkgInterest[k] - interestWas[k], pkgWrittenOff[k] - writtenWas[k]);
            pkgIntake[k] = intakeWas[k]; pkgInterest[k] = interestWas[k]; pkgWrittenOff[k] = writtenWas[k];
        }
    }

    /* ===================== the month ===================== */

    /* ===================== the household buyers ===================== */

    /** A tenancy group of a searching cell: the class its households rent in (null: they have no home of their own) and how many of them look to buy this month. */
    record Group(Key tenancy, double seekers) { }

    /**
     * A renting cell's search as the books read it: its demand row (the renters' own), its mean household, its cars per household and its groups;
     * since HO2 the bedrooms of the doors it weighs (a trader's: more than its own for a bigger door, fewer for a smaller one), and, for traders,
     * the share of their buyer that passed the test at the door their stage chose (trades(): 0 for a cell's own search) and the trade they
     * are (its place in the month's pending trades: -1 for a cell's own). Every trader passed at that door, so they are spread over what they
     * can afford, not thinned by it, up to that share: where only dearer doors are listed this month (the chosen class unlisted), the share of
     * them that can afford those is all that buys, and the rest find no door and keep their homes (REV-HO2 1).
     */
    record Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> groups, int fewest, int most, double pass,
            int trade) {
        Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> groups) {
            this(cell, demand, buyer, cars, groups, 0, Integer.MAX_VALUE, 0, -1);
        }

        /** Whether the seekers are a stage's traders (trades()). */
        boolean traders() { return pass > 0; }
    }

    /** A cell's mean household as the buyers' search reads it (searches(), trades()): its demand row at its housing budget, its Buyer, and its leases. */
    private record Shopping(HousingChoice.Demand demand, HomeLoan.Buyer buyer, List<HousingChoice.Lease> leases) { }

    /** The demand row of a cell's households as Game.clearTypedHousing builds it for the renters' clearing: the same size, children, stage and tier. */
    static HousingChoice.Demand demandOf(Household c, double count, double budget) {
        int size = c.shape() == null ? Math.max(1, (int) Math.ceil(c.headcount())) : c.shape().size();
        int children = c.shape() == null ? (int) Math.ceil(c.getDependants()) : c.isRetired() ? 0 : c.shape().dependants();
        return new HousingChoice.Demand(c.key(), count, size, children, c.isRetired(), c.tier() == null ? 0 : c.tier().ordinal(),
                c instanceof WorkingHousehold w && w.stage() == AdultStage.YOUNG, budget);
    }

    /**
     * The cells that look to buy this month, read from the books. Renting cells only: the working and the retired (not the students,
     * orphans, prisoners, owners of firms or the unemployed). A cell wants WANT_x of its households to own; the gap is what it wants less
     * the households that own (owners() of the cell); BUY_PACE / 12 of the gap seek a home this month, less the share shut out of credit
     * (a defaulter is one, and cannot borrow). They are split by where the cell's households live: by class of its current rental
     * leases (HousingMarket's), and the households with no lease apart (the unhoused), in the leases' shares of the cell (the leases may
     * be a month stale, and homes bought since still show in them: the groups are shares, not counts, of the renting households).
     *
     * ★ THE MEAN HOUSEHOLD (all per household of the cell, from this month's settlement): take-home is Household.disposable(); gross is that
     * grossed up by the row's own ratio of wages and pensions to its disposable (splitIncome shares both by the same weights; 1 when the
     * row has no books); ESSENTIALS are the food basket (subsistence) and every fixed bill the settlement took before the rent was paid
     * (fees, the account fee, the card's interest and minimum, the student loan: take-home less afterFixed less the rent, the renters' own
     * "actual fixed" of strikeHousingBudgets), so the cash test's own sum is what must be paid before housing; OTHER DEBT, which TDS
     * counts, is the card's minimum payment, the student loan's interest and instalment and what is paid on a home lost.
     */
    List<Search> searches(Game game) {
        HouseholdBalance balance = game.getHouseholdBalance();
        HousingMarket market = game.getSectors().realEstate().housingMarket();
        HouseholdAccounts accounts = game.getHouseholds();
        List<Search> out = new ArrayList<>();
        Map<String, List<HousingChoice.Lease>> leasesOf = null;     // the leases by cell, once for every cell that needs them
        for (Household c : balance.cells()) {
            double want = c instanceof RetiredHousehold ? WANT_RETIRED
                    : c instanceof WorkingHousehold w ? (w.stage() == AdultStage.YOUNG ? WANT_YOUNG : WANT_ESTABLISHED) : -1;
            if (want < 0 || c.isEmpty()) continue;
            double h = c.households();
            // HO2: the month's traders own their homes until they have bought (trades(), REV-HO2 2), so they open no gap of the cell's
            double gap = Math.max(0, want * h - c.owners() * h);
            double seekers = BUY_PACE / 12 * gap * (1 - Math.min(1, Math.max(0, c.shutOut())));
            double takeHome = c.disposable();
            if (!(seekers > 0) || !(takeHome > 0) || !(c.savings() > 0)) continue;
            if (leasesOf == null) leasesOf = leasesByCell(market.leases());
            Shopping sh = shopping(c, accounts, market, leasesOf);
            List<HousingChoice.Lease> mine = sh.leases();
            Map<Key, Double> leased = new LinkedHashMap<>();
            double housed = 0;
            for (HousingChoice.Lease l : mine) {
                leased.merge(l.home(), l.households(), Double::sum);
                housed += l.households();
            }
            double total = Math.max(h, housed);
            List<Group> groups = new ArrayList<>();
            for (Map.Entry<Key, Double> e : leased.entrySet()) groups.add(new Group(e.getKey(), seekers * e.getValue() / total));
            if (total - housed > 0) groups.add(new Group(null, seekers * (total - housed) / total));
            out.add(new Search(c.key(), sh.demand(), sh.buyer(), c.cars(), groups));
        }
        return out;
    }

    /** ...one cell's: what its mean household earns, takes home, must spend before housing, owes on other debt and has saved, and its demand row at what is left. */
    private static Shopping shopping(Household c, HouseholdAccounts accounts, HousingMarket market, Map<String, List<HousingChoice.Lease>> leasesOf) {
        double h = c.households(), takeHome = c.disposable();
        double net = accounts.getRowDisposable(c.row()), pay = accounts.getRowWages(c.row()) + accounts.getRowPensions(c.row());
        double gross = net > 0 && pay > net ? takeHome * pay / net : takeHome;
        List<HousingChoice.Lease> mine = leasesOf.getOrDefault(c.key(), List.of());
        double rent = market.active() ? (h > 0 ? mine.stream().mapToDouble(HousingChoice.Lease::bill).sum() / h : 0) : accounts.rentPerHousehold() * c.rentShare();
        double essentials = c.subsistence() + Math.max(0, takeHome - c.afterFixed() - rent);
        double otherDebt = c.minimumDue() + c.studentInterest() + c.studentRepaid() + c.lostHomePayment();
        HomeLoan.Buyer buyer = new HomeLoan.Buyer(gross, takeHome, essentials, otherDebt, c.savings(), CellSpread.SAVINGS_SIGMA, HomeLoan.INCOME_SIGMA);
        return new Shopping(demandOf(c, h, Math.max(0, takeHome - essentials)), buyer, mine);
    }

    /**
     * The leases by the cell they are of, in the book's order: a lease of cell "a#b" (an owner row of "a") is of "a#b" and of "a", as the
     * test `cell equals the lease's or the lease's starts with the cell and '#'` reads it, so a cell finds its leases without a pass over all of them.
     */
    private static Map<String, List<HousingChoice.Lease>> leasesByCell(List<HousingChoice.Lease> leases) {
        Map<String, List<HousingChoice.Lease>> out = new HashMap<>();
        for (HousingChoice.Lease l : leases) {
            String cell = l.cell();
            out.computeIfAbsent(cell, k -> new ArrayList<>()).add(l);
            for (int i = cell.indexOf('#'); i >= 0; i = cell.indexOf('#', i + 1)) out.computeIfAbsent(cell.substring(0, i), k -> new ArrayList<>()).add(l);
        }
        return out;
    }

    /** A class's door as a buyer weighs it: the dwelling's own figures, at the class's rental ask (the renters' own offer for it), `count` of them. */
    private static HousingChoice.Offer doorOf(Info i, double count) {
        HousingRecipe.Dwelling d = i.stock.dwelling();
        HousingForms.Form f = HousingForms.of(i.key.recipe());
        return new HousingChoice.Offer(i.key, count, d.capacity(), d.bedrooms(), d.area(), d.quality(),
                f == null ? 0 : f.garden(), f != null && f.stepFree(), i.ask, 0);
    }

    /** What a home of a class costs its owner a month: the struck charges, or the live ones before any were struck. */
    private Charge chargeOf(Key key, Map<Key, Charge> live) {
        ClassRow r = struck ? classes.get(key) : null;
        if (r != null) return new Charge(r.tax, r.fee, r.ownerCost, r.heat);
        Charge c = live.get(key);
        return c != null ? c : charge(key);
    }

    /**
     * What the kernel sees of the month's listings: listings of one class at one price and one occupancy are ONE offering (their carry is
     * the class's one), its supply their sum, so a month of many cohorts' listings is as few offers as it has prices. The allocation of an
     * offering is spread back over its listings pro rata (search()).
     */
    private static final class Offering {
        final Key key;
        final double price;
        final boolean occupied;
        boolean ownable;
        /** RES5: an exit's let homes, for sale to their tenants alone and not the class's market (list()): what its tenants are left wanting is no demand of the class's (search()). */
        boolean exitLet;
        double supply;
        final List<Integer> listings = new ArrayList<>();
        Door door;
        HomeLoan.Terms terms;
        Offering(Key key, double price, boolean occupied) { this.key = key; this.price = price; this.occupied = occupied; }
    }

    private record OfferingKey(Key key, double price, boolean occupied) { }

    /** A class as the month's buyers weigh it, whatever its price: its door, what it costs its owner and its dwelling (struck once for every cell). */
    private static final class Door {
        final Key key;
        final HousingChoice.Offer offer;
        final Charge charge;
        final HousingRecipe.Dwelling dwelling;
        final int at;
        /** Vacant offers, shadows included, cheapest first and in original order at a tie. */
        final List<Integer> vacant = new ArrayList<>();
        Door(Info i, Charge charge, int at) { key = i.key; offer = doorOf(i, 0); this.charge = charge; dwelling = i.stock.dwelling(); this.at = at; }
    }

    /* The largest figures a search has met, for the harnesses to print (not saved, not part of the model): the requests of one search, and of one cell the sets of homes its households can afford, the offers kept and the offers that were suitable. */
    int mostRequests, mostSets, mostOffers, mostSuitable;
    /** The most vacant prices one shopper put through the finance test (HomeMarketCheck). */
    int mostPricesTested;

    /* What the last aggregate closing did, for the harnesses to count (not saved, not part of the model): the cohort settlements it made, the cohorts they were of, the title moves, the positions added and the asks it closed. */
    int lastSettlements, lastCohortsSettled, lastTitleMoves, lastPositions, lastClosed;

    /**
     * A cell at the month's offerings: the homes it weighs and what its households can afford of them, as requests of the kernel's. Every
     * group of the cell weighs the same homes but for its own tenancy's listing, which is a choice for that group alone (HomeLoan.Request's
     * own), so the cell asks once whatever the tenancies it lives in (AP11).
     */
    private final class Shopper {
        private final Search s;
        private final Offering[] offs;
        private final Door[] doors;
        private final Parking parking;
        private final MonthContext market;
        private final HomeLoan.Reach reach;
        private final HomeLoan.Needs[] needs;
        private final boolean[] weighed, suits;
        private final double[] scoreOf;
        private final HomeLoan.Carry[] carryOf;
        private final java.util.Comparator<Integer> better;

        Shopper(Search s, Offering[] offs, Door[] doors, HomeLoan.Needs[] needs, MonthContext market) {
            this.s = s; this.offs = offs; this.doors = doors; this.needs = needs; this.market = market;
            parking = market.game.getSectors().realEstate().parking();
            reach = new HomeLoan.Reach(s.buyer());
            int classes = doors.length;
            weighed = new boolean[classes]; suits = new boolean[classes];
            scoreOf = new double[classes];
            carryOf = new HomeLoan.Carry[classes];
            // best score first; the same score (one class at two prices, or listed and tenanted): the cheaper, then the tenant's own home
            better = (a, b) -> {
                int c = Double.compare(scoreOf[offs[b].door.at], scoreOf[offs[a].door.at]);
                if (c == 0) c = Double.compare(offs[a].price, offs[b].price);
                if (c == 0) c = Boolean.compare(offs[b].occupied, offs[a].occupied);
                return c != 0 ? c : Integer.compare(a, b);
            };
        }

        private boolean suits(Door d) {
            if (!weighed[d.at]) {
                weighed[d.at] = true;
                suits[d.at] = HousingChoice.suitable(s.demand(), d.offer, false) && d.offer.bedrooms() >= s.fewest() && d.offer.bedrooms() <= s.most();
            }
            return suits[d.at];
        }

        /** Whether any household of the cell can afford the offering at any tier; what it needs and its score are kept if so. */
        private boolean affords(int oi) {
            Door d = offs[oi].door;
            if (carryOf[d.at] == null) {
                carryOf[d.at] = new HomeLoan.Carry(d.charge.tax(), d.charge.fee(), d.charge.ownerCost(), d.charge.heat(), parking.quote(d.key, d.dwelling, s.cars(), 1));
                scoreOf[d.at] = HousingChoice.score(s.demand(), d.offer);
            }
            // Price the mortgage once, only if a shopper reaches this offer.
            Offering o = offs[oi];
            if (o.terms == null) o.terms = new HomeLoan.Terms(o.price, market.rate(false), market.rules, market.widen);
            needs[oi] = new HomeLoan.Needs(s.buyer(), carryOf[d.at], o.terms);
            return reach.any(needs[oi]);
        }

        /**
         * The homes the cell weighs, best first: of the suitable offerings it could ever afford, the best scored MAX_CONSIDERED of those for
         * sale and always the cheapest, the best few shadows, and each tenancy's own home if fewer than MAX_CONSIDERED homes for anyone are
         * better (or none is as cheap): one more for the group that rents it, and for nobody else.
         */
        private List<Integer> weighed(java.util.Collection<Integer> owns) {
            List<Integer> eligible = new ArrayList<>();
            int suitable = 0, tested = 0;
            // One score per door. Its first MAX_LOTS passes in price order are precisely the ones that survive
            // the global ordering by better. A tenant's own offers are still weighed separately below.
            for (Door d : doors) {
                if (d.vacant.isEmpty() || !suits(d)) continue;
                suitable += d.vacant.size();
                int lots = 0;
                for (int oi : d.vacant) {
                    tested++;
                    if (affords(oi)) {
                        eligible.add(oi);
                        if (++lots == MAX_LOTS) break;
                    } else if (reach.beyond(needs[oi])) break;
                }
            }
            mostPricesTested = Math.max(mostPricesTested, tested);
            eligible.sort(better);
            List<Integer> real = new ArrayList<>(), shadows = new ArrayList<>();
            for (int oi : eligible) {
                // a class nobody lists (a shadow) is a home with nothing to sell: the best few, and none of them takes the place of a home that is for sale
                if (!offs[oi].listings.isEmpty()) real.add(oi);
                else if (shadows.size() < MAX_SHADOWS) shadows.add(oi);
            }
            // the top MAX_CONSIDERED, the cheapest of all always among them: a household that refuses refuses because of its means, not because of the cap
            int cheapest = -1;
            for (int x = 0; x < real.size(); x++) if (cheapest < 0 || offs[real.get(x)].price < offs[real.get(cheapest)].price) cheapest = x;
            List<Integer> kept = new ArrayList<>(real.subList(0, Math.min(MAX_CONSIDERED, real.size())));
            if (cheapest >= MAX_CONSIDERED) kept.set(MAX_CONSIDERED - 1, real.get(cheapest));
            List<Integer> mine = new ArrayList<>();
            boolean own = false;
            for (int oi : owns) {
                if (!suits(offs[oi].door)) continue;
                own = true;
                if (!affords(oi)) continue;
                boolean among = real.size() < MAX_CONSIDERED || better.compare(oi, real.get(MAX_CONSIDERED - 1)) < 0;
                if (among || cheapest < 0 || offs[oi].price < offs[real.get(cheapest)].price) mine.add(oi);
            }
            mostSuitable = Math.max(mostSuitable, suitable + (own ? 1 : 0));
            mostOffers = Math.max(mostOffers, kept.size() + shadows.size() + (mine.isEmpty() ? 0 : 1));
            kept.addAll(shadows);
            kept.addAll(mine);
            kept.sort(better);
            return kept;
        }

        /** The cell's requests: per set of homes some of its households can afford, how many of its seekers those are, with the down payment tiers they would buy each of them at. */
        void ask(int cell, Map<Key, List<Integer>> ownable, List<HomeLoan.Request> requests, List<Want> wants) {
            Map<Integer, Double> tenants = new LinkedHashMap<>();             // the seekers who rent a home that is for sale to them, by its offering
            double all = 0;
            for (Group g : s.groups()) if (g.seekers() > 0) {
                all += g.seekers();
                List<Integer> own = g.tenancy() == null ? null : ownable.get(g.tenancy());
                if (own == null) continue;
                // REV-RES5 1: a class's let homes for sale may be several offers, an exit's asks: its tenants are spread over them as the
                // homes are, each the tenant of one home (one offer is all of them). WHY: the search kept the last offer a class, and a fresh,
                // dearer ask hid an older, cheaper one from every tenant, those who could pay only it buying nothing
                double supply = 0;
                for (int oi : own) supply += offs[oi].supply;
                for (int oi : own) tenants.merge(oi, own.size() == 1 ? g.seekers() : g.seekers() * offs[oi].supply / supply, Double::sum);
            }
            if (!(all > 0)) return;
            List<Integer> homes = weighed(tenants.keySet());
            int n = homes.size(), columns = 0, steps = HomeLoan.DOWN_TIERS.length;
            // the same class at the same price, vacant and with its tenants, needs the same of a buyer: one column of the partition
            int[] column = new int[n];
            HomeLoan.Needs[] of = new HomeLoan.Needs[n];
            for (int j = 0; j < n; j++) {
                Offering o = offs[homes.get(j)], before = j == 0 ? null : offs[homes.get(j - 1)];
                if (before == null || before.door != o.door || before.price != o.price) of[columns++] = needs[homes.get(j)];
                column[j] = columns - 1;
            }
            // those who can afford the same homes ask for them alike, whatever each puts down: one request
            HomeLoan.Reached p = new HomeLoan.Reached(s.buyer(), java.util.Arrays.copyOf(of, columns));
            mostSets = Math.max(mostSets, p.size());
            // HO2: a trader sold because it could buy, so the traders are spread over the sets they can afford in those sets' shares, all of them
            // while those sets are as many as passed the test (s.pass()); fewer, and the rest find no door (REV-HO2 1: divided by the sets alone,
            // every trader was pushed into the rich tail's sets at its down tiers, and the closing, which checks only the cash, let it borrow)
            double able = 0;
            if (s.traders()) for (int set = 0; set < p.size(); set++) {
                boolean any = false;
                for (int j = 0; j < columns && !any; j++) any = p.holds(set, j);
                if (any) able += p.mass(set);
            }
            double scale = !s.traders() ? all : able > 0 ? all / Math.max(able, s.pass()) : 0;
            for (int set = 0; set < p.size(); set++) {
                int k = 0;
                for (int j = 0; j < n; j++) if (p.holds(set, column[j])) k++;
                int[] choices = new int[k];
                double[] own = new double[k];
                double[][] down = new double[k][steps];
                k = 0;
                for (int j = 0; j < n; j++) if (p.holds(set, column[j])) {
                    choices[k] = homes.get(j);
                    if (offs[choices[k]].occupied) own[k] = tenants.get(choices[k]) / all;
                    for (int d = 0; d < steps; d++) down[k][d] = p.down(set, column[j], d) / p.mass(set);
                    k++;
                }
                requests.add(new HomeLoan.Request(scale * p.mass(set), choices, own));
                wants.add(new Want(cell, down));
            }
        }
    }

    /** Whose a request is, and of what each of its choices sells to it the share bought at each down payment tier. */
    private record Want(int cell, double[][] down) { }

    /**
     * The households' asks for the month's listings, from the searches given: listings of one class, price and occupancy are one offer
     * (Offering). A cell weighs the offers Shopper.weighed() keeps (at most MAX_CONSIDERED that anyone may take, none that no household of it
     * can afford, always its cheapest, and the home its own tenancy lists), which HomeLoan.Reached cuts its households by (the savings and
     * income thresholds of every offer at its price and carry, struck at the uninsured contract rate: the kernel takes one rate, and a
     * household that qualifies at the dearer one qualifies at the insured rate its smaller down payment gets): those who can afford the same
     * offers are one request of the cell's seekers x their share, for their offers in HousingChoice.score order, and the requests of every
     * cell are shared over what each offer has left (HomeLoan.share). They buy an offer at the down payment tier their savings reach, and
     * what an offer gives is spread back over its listings by what each has left. Rows are merged by listing, cell and tier, so the rows
     * are the same for any number of households. What was wanted and every offer they would take ran out of is added to their first
     * choice's class (ClassRow.wanted), so the quote can rise on funded demand that found no home; what it got is added by closePurchases,
     * as asked. A class Real Estate holds and does not list is weighed as well, at the least it would take (the quote, or its reserve if that
     * is more) with nothing to sell, so the demand for it is read and it comes to market.
     *
     * ONCE A CELL (AP11): every tenancy of a cell weighed the same homes by itself, every region asked apart, and a late city's month had
     * 349,000 requests for 130 cells' homes; it has five thousand.
     */
    List<Purchase> search(Game game, List<Listing> listings, List<Search> searches) {
        return searches.isEmpty() ? List.of() : search(new MonthContext(game, infos(game)), listings, searches);
    }

    /** ...the same with the month's class facts given (struck once). */
    List<Purchase> search(MonthContext m, List<Listing> listings, List<Search> searches) {
        Game game = m.game;
        int n = listings.size();
        if (searches.isEmpty()) return List.of();
        Map<Key, Info> infos = m.infos;
        Map<Key, Charge> live = struck ? Map.of() : unitCharges(game, infos);
        List<Offering> offered = new ArrayList<>();
        Map<OfferingKey, Offering> byKey = new HashMap<>();
        for (int li = 0; li < n; li++) {
            Listing l = listings.get(li);
            Info i = infos.get(l.key);
            if (i == null || !(l.left > DUST) || !(l.price > 0)) continue;
            Offering o = byKey.computeIfAbsent(new OfferingKey(l.key, l.price, l.occupied), k -> {
                Offering made = new Offering(l.key, l.price, l.occupied);
                offered.add(made);
                return made;
            });
            o.listings.add(li);
            o.supply += l.left;
            o.ownable |= l.cohort == null && l.occupied;
            o.exitLet |= l.exit != null && l.occupied;
        }
        // the classes Real Estate does not ask for now, at what it would take: demand there is read, though nothing is sold
        Set<Key> asked = new HashSet<>();
        for (Listing l : listings) if (l.cohort == null && l.left > DUST) asked.add(l.key);
        for (Info i : infos.values()) {
            if (asked.contains(i.key) || !(m.held.get(i.key).owned(Owner.REAL_ESTATE) > DUST)) continue;
            double price = Math.max(row(i).quote, reserve(m, i));
            if (price > 0) offered.add(new Offering(i.key, price, false));
        }
        Offering[] offs = offered.toArray(new Offering[0]);
        double[] supply = new double[offs.length];
        Map<Key, Door> doors = new LinkedHashMap<>();
        Map<Key, List<Integer>> ownable = new HashMap<>();                    // a class's listings with its tenants in them: an exit's are one an ask (REV-RES5 1)
        for (int oi = 0; oi < offs.length; oi++) {
            Offering o = offs[oi];
            o.door = doors.computeIfAbsent(o.key, k -> new Door(infos.get(k), chargeOf(k, live), doors.size()));
            supply[oi] = o.supply;
            if (!o.occupied) o.door.vacant.add(oi);
            if (o.ownable) ownable.computeIfAbsent(o.key, k -> new ArrayList<>()).add(oi);
        }
        Door[] byDoor = doors.values().toArray(Door[]::new);
        Comparator<Integer> byPrice = Comparator.comparingDouble(oi -> offs[oi].price);
        for (Door d : byDoor) d.vacant.sort(byPrice);
        // A shopper writes every price it reads. Its requests keep the tier shares, never this scratch array.
        HomeLoan.Needs[] needs = new HomeLoan.Needs[offs.length];
        List<HomeLoan.Request> requests = new ArrayList<>();
        List<Want> wants = new ArrayList<>();
        Map<String, Integer> cellIds = new HashMap<>();                       // a cell's place among the searches', and its name
        List<String> names = new ArrayList<>();
        List<Integer> trades = new ArrayList<>();                             // ...a trade's traders a place of their own (REV-HO2 2: what each bought is told apart)
        for (Search s : searches) {
            int cell = cellIds.computeIfAbsent(s.trade() >= 0 ? s.cell() + "\n" + s.trade() : s.cell(), k -> { names.add(s.cell()); trades.add(s.trade()); return names.size() - 1; });
            new Shopper(s, offs, byDoor, needs, m).ask(cell, ownable, requests, wants);
        }
        mostRequests = Math.max(mostRequests, requests.size());
        HomeLoan.Shared shared = HomeLoan.share(requests, supply);
        // what each cell buys of each listing at each tier, a listing's table opened at its first sale and read out in the order the sales came
        int steps = HomeLoan.DOWN_TIERS.length;
        double[][] bought = new double[n][];
        List<int[]> sales = new ArrayList<>();
        for (int r = 0; r < requests.size(); r++) {
            int[] choices = requests.get(r).choices();
            Want w = wants.get(r);
            for (int j = 0; j < choices.length; j++) {
                double q = shared.got[r][j];
                if (!(q > 1e-12 * supply[choices[j]])) continue;
                Offering o = offs[choices[j]];
                for (int t = 0; t < steps; t++) {
                    double of = q * w.down()[j][t];
                    if (!(of > 0)) continue;
                    int at = w.cell() * steps + t;
                    for (int li : o.listings) {
                        if (bought[li] == null) bought[li] = new double[names.size() * steps];
                        if (bought[li][at] == 0) sales.add(new int[] { li, at });
                        bought[li][at] += o.listings.size() == 1 ? of : of * listings.get(li).left / o.supply;
                    }
                }
            }
        }
        // funded households that every home they would take ran out of: demand the quote leans on (strikeTrades), told to the class of their first choice (theirs alone, if that is better than any that is anyone's,
        // and not an exit's let home: those are not the class's market, list(); REV-RES5 2: told there, the quote rose on homes kept out of its supply)
        for (int a = 0; a < shared.askers; a++) {
            HomeLoan.Request q = requests.get(shared.of[a]);
            if (!(shared.need[a] > 1e-12 * q.quantity())) continue;
            int first = 0;
            while (first < q.choices().length && q.own()[first] > 0 && (first != shared.own[a] || offs[q.choices()[first]].exitLet)) first++;
            if (first < q.choices().length) row(infos.get(offs[q.choices()[first]].key)).wanted += shared.need[a];
        }
        List<Purchase> out = new ArrayList<>();
        for (int[] x : sales) out.add(new Purchase(x[0], names.get(x[1] / steps), x[1] % steps, bought[x[0]][x[1]], trades.get(x[1] / steps)));
        return out;
    }

    /**
     * Step d's households: what the renting cells ask to buy of the month's listings (an index into them, the cell, the down payment
     * tier, how many homes), as search() of searches() works it out. A tenant group may buy its own class's occupied listing (the title
     * moves to it with its occupancy, no vacancy consumed) and any group a vacant listing of a suitable class; a group with no eligible
     * listing, or whose households cannot qualify, asks nothing and keeps renting.
     *
     * WHAT 4c MUST EXCLUDE: the households a closing makes owners stay in their cell's census and in the housing market's leases until the
     * next clearing, and nothing here releases a lease (a tenant who buys a vacant home of another class leaves its rental, anonymously:
     * the cell's lease in the class it left is not found and cut). So the renters' clearing (Game.clearTypedHousing) must take each
     * cell's OWNER households, owners() x households(), out of its demand count (HousingResources already carries it as owners()), out
     * of the budgets' sums, and its incumbent leases must shrink with the count (HousingChoice's retained demand shrinks with its cell,
     * pro rata over the cell's classes): then the demand of a household that bought is gone, and the doors it left are let again.
     */
    List<Purchase> householdBuyers(Game game, List<Listing> listings) {
        return householdBuying ? search(game, listings, searches(game)) : List.of();
    }

    /** ...the same with the month's class facts given (struck once), the month's traders with them (HO2: trades()). */
    List<Purchase> householdBuyers(MonthContext m, List<Listing> listings) {
        if (!householdBuying) return List.of();
        List<Search> all = searches(m.game);
        all.addAll(traderSearches);
        return search(m, listings, all);
    }

    /* ===================== owners through life (HO2) ===================== */

    /** One trade of the month: so many of a cell's households that would leave a class of home for a door of the size their stage chose, and which way. */
    private record StageTrade(String cell, HomeKey key, boolean up, double homes) { }
    /** The month's trades, struck by trades(): a trader's home is put up only once it has bought (closeBatch()), and cleared at the month's closings. */
    private final List<StageTrade> pending = new ArrayList<>();
    /** ...and their searches, one a trade, its place its index: a door of the size their stage would choose, their home's equity theirs to put down. */
    private final List<Search> traderSearches = new ArrayList<>();
    /**
     * The fewest homes a trade of the month closes (REV-HO2): a trade whose asks come to less closes none of them and its traders keep their homes.
     * Less is a sliver of a home no owner moves for, a cohort put up below what the page shows (HousingView.DUST), and on a small city a
     * month's slivers are most of its cohorts.
     */
    static final double TRADE_LEAST = 1e-6;

    /**
     * The door a demand row would choose of the classes the market prices (a quote struck): the best scored of those that suit it, by
     * HousingChoice.score(), the renters' and the buyers' own choice; the first of equals in the inventory's order. Null when none suits.
     */
    Info chosen(Map<Key, Info> infos, HousingChoice.Demand d) {
        Info best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (Info i : infos.values()) {
            ClassRow r = classes.get(i.key);
            HousingChoice.Offer o = doorOf(i, 0);
            if (r == null || !(r.quote > 0) || !HousingChoice.suitable(d, o, false)) continue;
            double score = HousingChoice.score(d, o);
            if (score > bestScore) { bestScore = score; best = i; }
        }
        return best;
    }

    /** ...and a cell's, at its housing budget as its search reads it (the harnesses' premise: which door its stage would trade for). */
    Info chosen(Game game, Map<Key, Info> infos, Household c) {
        return chosen(infos, shopping(c, game.getHouseholds(), game.getSectors().realEstate().housingMarket(),
                leasesByCell(game.getSectors().realEstate().housingMarket().leases())).demand());
    }

    /**
     * HO2, OWNERS THROUGH LIFE: the homes the month's stage movers brought into a cell that buys (the young turning 35, the established retiring,
     * the seniors turning elders: HouseholdBalance.takeStageMoves()) are weighed by the stage they came into. The door it would choose is the best
     * scored of the market's priced classes that suit its demand row (HousingChoice.score(), the renters' and the buyers' own choice); where it has
     * more bedrooms than their own home, or their home does not suit them at all, they want a bigger door; where it has fewer, a smaller one;
     * otherwise they stay. Those who want another door test first: the share of them that can buy the door their stage would choose at its
     * quote, their home's equity at its own quote put down with their savings, seeks a door of the size they want this month, in a search of
     * their own (traderSearches). Those who buy one put their old homes up as they close (closeBatch()): a cohort of their own (Kind.TRADE),
     * listed from the next month at its ask and closed when a buyer funds it, the loans paid first and the rest the cell's savings, as a spare
     * home's (net()). Those it finds no door for keep their homes.
     *
     * WHY: until HO2 a household carried its home through every stage as it was, so a family's house went with the couple into retirement and a
     * young couple's flat with them to 35, and no owner ever traded with a home's equity (R1g-H-O: every buyer was a first buyer). ★ An owner who
     * cannot buy the door it wants keeps its home rather than sell to rent (a household outgrowing its home that cannot afford the next stays
     * crowded), and one whose home would sell for less than it owes does not trade (negative equity locks an owner in): the study's rule sold
     * both. ★ A door is a bedroom: the same count is no trade, whatever else differs. ★ A trader buys before it sells (REV-HO2 2, against the
     * study's "sells and rents if not"): an owner moving lists once it has its next door, on a bridge or a sale condition, and one that finds
     * none stays; selling first, near a fifth of the traders on the 1900 city (seed 0, 28 of 152 to m2400) rented while their homes stood
     * listed, empty and let to no one.
     */
    void trades(MonthContext m) {
        Game game = m.game;
        HouseholdBalance balance = game.getHouseholdBalance();
        Map<String, java.util.TreeMap<HomeKey, Double>> moved = balance.takeStageMoves();
        pending.clear(); traderSearches.clear();
        if (moved.isEmpty() || !householdBuying) return;
        HouseholdAccounts accounts = game.getHouseholds();
        HousingMarket market = game.getSectors().realEstate().housingMarket();
        Parking parking = game.getSectors().realEstate().parking();
        Map<Key, Charge> live = struck ? Map.of() : unitCharges(game, m.infos);
        double rate = m.rate(false);
        Map<String, List<HousingChoice.Lease>> leasesOf = null;
        for (Map.Entry<String, java.util.TreeMap<HomeKey, Double>> e : moved.entrySet()) {
            Household c = balance.cellByKey(e.getKey());
            if (!(c instanceof WorkingHousehold || c instanceof RetiredHousehold) || c.isEmpty() || !(c.disposable() > 0)) continue;
            if (leasesOf == null) leasesOf = leasesByCell(market.leases());
            Shopping sh = shopping(c, accounts, market, leasesOf);
            double shut = Math.min(1, Math.max(0, c.shutOut()));
            Info best = chosen(m.infos, sh.demand());
            if (best == null) continue;
            int wants = best.stock.dwelling().bedrooms();
            for (Map.Entry<HomeKey, Double> k : e.getValue().entrySet()) {
                add(STAGE_HOMES, k.getValue());
                Key key = new Key(k.getKey().recipe(), k.getKey().dwelling());
                Info own = m.infos.get(key);
                ClassRow ownRow = classes.get(key);
                HomePosition p = c.homes.get(k.getKey());
                if (own == null || ownRow == null || !(ownRow.quote > 0) || p == null || !(p.homes > 0)) continue;
                int has = own.stock.dwelling().bedrooms();
                boolean suits = HousingChoice.suitable(sh.demand(), doorOf(own, 0), false), up = !suits || wants > has;
                if (suits && wants == has) continue;                                       // the stage would live where it lives
                double equity = ownRow.quote - p.owed() / p.homes;
                if (!(equity > 0)) continue;                                               // ★ under water: no owner sells for less than it owes to move
                // the test, first: who of them can buy the door their stage would choose at its quote, the equity put down with the savings
                HomeLoan.Buyer b = sh.buyer(), with = new HomeLoan.Buyer(b.gross(), b.takeHome(), b.essentials(), b.otherDebt(), b.savingsMean() + equity,
                        b.savingsSigma(), b.incomeSigma());
                Charge ch = chargeOf(best.key, live);
                HomeLoan.Offer offer = new HomeLoan.Offer(classes.get(best.key).quote, new HomeLoan.Carry(ch.tax(), ch.fee(), ch.ownerCost(), ch.heat(),
                        parking.quote(best.key, best.stock.dwelling(), c.cars(), 1)));
                double pass = 0;
                for (HomeLoan.Region r : HomeLoan.regions(with, List.of(offer), rate, m.rules, m.widen)) if ((r.mask() & 1L) != 0) pass += r.mass;
                double traders = Math.min(k.getValue(), p.homes * c.households()) * pass * (1 - shut);
                if (!(traders > 0)) continue;
                add(TRADERS_SEEKING, traders);
                traderSearches.add(new Search(c.key(), sh.demand(), with, c.cars(), List.of(new Group(null, traders)),
                        up ? (suits ? has + 1 : 0) : 0, up ? Integer.MAX_VALUE : has - 1, pass, pending.size()));
                pending.add(new StageTrade(c.key(), k.getKey(), up, traders));
            }
        }
    }

    /**
     * The homes of one group's traders who bought a door (REV-HO2 2, its delta): per trade, what its asks in the group closed (ks, done), no
     * more than the trade has left unsold or its cell still holds of the class it leaves. closeBatch() books the group with these counted as
     * gone (HouseholdBalance.addHomes()'s `leaving`), then sells them (tradersSell()) only if the books took it: a group the books refuse
     * sells nothing, and its traders keep the homes they have, as a trader that finds no door does.
     */
    private Map<Integer, Double> tradersLeaving(HouseholdBalance balance, List<Purchase> asks, double[] done, List<Integer> ks, double[] unsold) {
        Map<Integer, Double> out = new TreeMap<>();
        if (ks == null) return out;
        for (int k : ks) { int t = asks.get(k).trade(); if (t >= 0 && t < unsold.length) out.merge(t, done[k], Double::sum); }
        for (Map.Entry<Integer, Double> e : out.entrySet()) {
            StageTrade tr = pending.get(e.getKey());
            Household c = balance.cellByKey(tr.cell());
            HomePosition p = c == null ? null : c.homes.get(tr.key());
            double held = p == null || tr.key().lost() ? 0 : Math.max(0, p.homes * c.households());
            e.setValue(Math.max(0, Math.min(e.getValue(), Math.min(unsold[e.getKey()], held))));
        }
        return out;
    }

    /**
     * A booked group's traders' old homes out of their cells' positions for the market (REV-HO2 2): each trade's leaving homes (tradersLeaving())
     * taken out of the class it leaves; the closing puts them in a TRADE cohort once its titles have moved. A trade's door is never of the class
     * it leaves (trades(): more bedrooms, fewer, or a class its own door does not suit), so its own group's homes are never in the sale; the cell's
     * own buyers' doors of that class booked earlier in the closing are, and the homes leave at the cell's average after them (selling before
     * every booking, 4ecd3c157 sold the same homes at the average before them: the sums a little apart, docs/queue/HO2-notes.md call 11).
     */
    private List<Sold> tradersSell(HouseholdBalance balance, Map<Integer, Double> leaving, double[] unsold) {
        List<Sold> out = new ArrayList<>();
        for (Map.Entry<Integer, Double> e : leaving.entrySet()) {
            int t = e.getKey();
            StageTrade tr = pending.get(t);
            HomeFlow f = e.getValue() > 0 ? balance.tradeHomes(tr.cell(), tr.key(), e.getValue()) : null;
            if (f == null || !(f.total().homes > 0)) continue;
            unsold[t] -= f.total().homes;
            out.add(new Sold(t, f));
        }
        return out;
    }

    /** One trade's old homes out of its cell for a group's purchases: which trade, and the flow its position gave. */
    private record Sold(int trade, HomeFlow flow) { }

    /**
     * The city's lending rules as this month found them (HO4, CreditRules): struck once at the month's start (month()) and read by its
     * intake, its MonthContext and every short sale in it, so a month reads one set whatever the player moves while it runs; null before
     * the first month. Not saved: a loaded city's next month strikes it again from the bank's restored rules.
     */
    private transient CreditRules monthRules;

    /** The rules a sale outside a MonthContext reads (the intake's, a destruction's): the month's copy, or the bank's own before the first month. */
    private CreditRules monthRules(Game game) { return monthRules != null ? monthRules : game.getBank().credit(); }

    /**
     * One month of the market, steps a to h of the notes' "The month" 2 in order. The class facts and the inventory's titles are struck
     * ONCE, after the month's intake and accrual (MonthContext), and passed down; the households' closings are applied in aggregate
     * (closeMonth), the other steps read the context and read it again after a title moves.
     */
    public void month(Game game) {
        flows = new TreeMap<>();
        java.util.Arrays.fill(pkgIntake, 0); java.util.Arrays.fill(pkgDefaults, 0);
        java.util.Arrays.fill(pkgInterest, 0); java.util.Arrays.fill(pkgWrittenOff, 0);
        monthRules = game.getBank().credit().copy();                              // HO4: the rules this month reads, once
        intakeFlows(game, game.getHouseholdBalance());                             // a: who left before the month was billed
        if (!struck) strikeCharges(game);
        accrue();                                                                  // b: the opening cohorts' month
        intakeDefaults(game, game.getHouseholdBalance());                          // a, the rest: who was billed the month already
        MonthContext m = new MonthContext(game, infos(game), monthRules);
        trades(m);                                                                 // HO2: a stage's movers seek the doors it would live in
        List<Listing> listings = list(m);                                          // c
        if (purchasesForHarness == null) closeMonth(m, listings, householdBuyers(m, listings));  // d, e
        else {
            purchasesForHarness.accept(m, listings);
            m.resync();
        }
        if (flow(TRADERS_SEEKING) > 0) add(TRADERS_KEPT, Math.max(0, flow(TRADERS_SEEKING) - flow(TRADERS_BOUGHT)));   // REV-HO2 2: no door, their homes kept
        pending.clear(); traderSearches.clear();                                   // ...and seek this month alone
        if (purchasesForHarness == null) realEstateBuys(m, listings);                // f
        else settleRemnants(m);
        strikeTrades(m);                                                           // g
        strikeCharges(game, m.infos);                                              // h
        markAsksDown();                                                             // RES5: what stayed unsold asks less next month
    }

    /** Step c: lists Real Estate's homes above its reserve at the pace and every cohort's at its asking price. */
    List<Listing> list(Game game, Map<Key, Info> infos) { return list(new MonthContext(game, infos)); }

    /** Sets what an owner lists of a class in the inventory, when it is not what the inventory already lists. */
    private static void setListed(HousingInventory inv, Key key, Owner owner, double vacant, double occupied) {
        if (inv.listed(key, owner, false) != vacant || inv.listed(key, owner, true) != occupied) inv.list(key, owner, vacant, occupied);
    }

    /**
     * ...from the month's facts. Real Estate's own homes are two listings a class (vacant, with a tenant) at the quote; the cohorts' are
     * LOTS: one per class, seller kind (estate, leaver, default) and ask (RES5), each lot the sum of its cohorts' homes, so a class lists
     * a lot for each ask its sellers' rows hold however many household cells they came from.
     */
    List<Listing> list(MonthContext m) {
        HousingInventory inv = m.game.getBuildingManager().getHousingInventory();
        Map<Key, Info> infos = m.infos;
        // RES5: a row put up with no quote is struck now at the class's read down to the grid (never under the tick), joining a row of its
        // seller as fresh homes do (entering()), the value it came in at booked, and keyed by it before any lot is made of it (rekey()):
        // homes put up later in the month at that ask join it, not a second row at one ask
        boolean struckNow = false;
        for (Exit e : exits.values()) {
            Info i = infos.get(e.key());
            if (i == null || !(e.homes > 0) || e.ask > 0) continue;
            e.ask = entering(gridFloor(row(i).quote), a -> exits.containsKey(new ExitKey(e.recipe, e.dwelling, e.intent, a)));
            add(EXIT_VALUE_IN, e.homes * e.ask); struckNow = true;
        }
        if (cohorts.unstruck) for (Cohort c : cohorts.values()) {
            if (c.ask > 0) continue;
            Info i = infos.get(c.key());
            if (i == null || !(c.homes > 0)) continue;
            c.ask = entering(gridFloor(row(i).quote), a -> cohorts.find(new CohortKey(c.kind, c.cell, c.recipe, c.dwelling, c.insured, a)) != null);
            add(COHORT_VALUE_IN, c.homes * c.ask); struckNow = true;                              // ...or a save from before RES5
        }
        if (struckNow) rekey();
        List<Listing> out = new ArrayList<>();
        Map<Key, List<Exit>> exiting = exitsByClass();
        Map<Key, ForSale> held = new HashMap<>();
        for (Info i : infos.values()) {
            ClassRow r = row(i);
            held.put(i.key, new ForSale(r));
            r.listedVacant = r.listedOccupied = 0; r.wanted = 0; r.offered = 0;
            r.monthHomes = 0; r.monthValue = 0;
            Held h = m.held.get(i.key);
            double owned = h.owned(Owner.REAL_ESTATE);
            // RES5: its exit's homes, no more than the titles it still holds (a fire or a buy-out may have taken some), vacant first
            List<Exit> ex = exiting.getOrDefault(i.key, List.of());
            double out1 = fitExits(ex, owned);
            double ev = Math.min(out1, h.vacant(Owner.REAL_ESTATE)), eo = Math.min(out1 - ev, h.occupied(Owner.REAL_ESTATE));
            // ...and beside an exit no ordinary listing: one seller, one intention for the class (★, notes 2)
            double f = out1 > 0 || !(i.stock.structures() > 0) ? 0 : pace(r.quote, reserve(m, i));
            double lv = Math.min(h.vacant(Owner.REAL_ESTATE), SELL_PACE * owned * f);
            double lo = Math.min(h.occupied(Owner.REAL_ESTATE), SELL_PACE * owned * f);
            setListed(inv, i.key, Owner.REAL_ESTATE, lv + ev, lo + eo);
            r.listedVacant = lv + ev; r.listedOccupied = lo + eo;
            if (lv > 0) out.add(new Listing(null, i.key, false, lv, r.quote));
            if (lo > 0) out.add(new Listing(null, i.key, true, lo, r.quote));
            for (Exit e : ex) {
                if (!(e.homes > 0)) continue;
                e.offered = true;
                double v = e.homes * ev / out1, o = e.homes * eo / out1;
                if (v > 0) out.add(Listing.exitLot(e, false, v));
                if (o > 0) out.add(Listing.exitLot(e, true, o));
            }
            // ...an exit's let homes are offered to their own tenants alone (★8): not the class's supply, so neither they nor their tenants'
            // asks lean its quote (ration()). WHY (the played city, notes 5): counted, 98,000 let homes for sale to 1,000 tenants a month
            // held the pressure at -1 and the quote fell EPS / QUOTE_LAG (4%) a month, to a third in 33 months, every estate in the class asking that
            r.offered += lv + lo + ev;
        }
        // RES5: a lot is a seller kind's rows of a class at one ask (each row's own, struck at its intake or at its first listing, marked
        // down since): rows of household cells taken in the same month at the class's quote, and marked down as one
        Map<LotKey, Listing> lots = new HashMap<>();
        for (Cohort c : cohorts.values()) {
            ForSale h = held.get(c.key());
            if (h == null) continue;
            if (c.owner() == Owner.ESTATE) h.estate += c.homes;
            else h.outbound += c.homes;
            if (!(c.homes > 0)) continue;
            LotKey key = new LotKey(c.key(), c.kind, c.ask);
            Listing lot = lots.get(key);
            if (lot == null) {
                lot = Listing.lot(c.kind, c.key(), c.ask);
                lots.put(key, lot);
                out.add(lot);
            }
            c.offered = lot;
            lot.add(c);
            h.row.offered += c.homes;
        }
        for (Owner o : new Owner[] {Owner.ESTATE, Owner.OUTBOUND}) {
            for (Info i : infos.values()) {
                ForSale h = held.get(i.key);
                double v = Math.min(o == Owner.ESTATE ? h.estate : h.outbound, m.held.get(i.key).vacant(o));
                setListed(inv, i.key, o, v, 0);
            }
        }
        return out;
    }

    /** RES5: Real Estate's exits grouped by class, in their order. */
    private Map<Key, List<Exit>> exitsByClass() {
        Map<Key, List<Exit>> out = new HashMap<>();
        for (Exit e : exits.values()) out.computeIfAbsent(e.key(), k -> new ArrayList<>()).add(e);
        return out;
    }

    /**
     * RES5: a class's exits cut to the titles Real Estate still holds of it (a fire or a buy-out takes titles, never an exit's record of
     * them): each row in the same share, the cut recorded as gone. Returns their homes as they now stand.
     */
    private double fitExits(List<Exit> ex, double owned) {
        double out = 0;
        for (Exit e : ex) out += e.homes;
        if (!(out > owned * (1 + DUST) + DUST)) return Math.min(out, owned);
        double keep = out > 0 ? Math.max(0, owned) / out : 0;
        for (Exit e : ex) e.homes *= keep;
        add(EXIT_HOMES_GONE, out - owned);
        return Math.max(0, owned);
    }

    /**
     * Steps d and e, closing one ask at a time through close(), the primitive: what the households ask, rationed pro rata first to what
     * each listing has, then to what the bank can lend (the insured and the uninsured together: Bank.HomeRoom), then to what Real Estate can fund of the debt a sale
     * releases; then each closes. The month itself closes the same rationed asks in aggregate (closeMonth), and agrees with this to the cent.
     */
    void closePurchases(Game game, List<Listing> listings, Map<Key, Info> infos, List<Purchase> asks) {
        MonthContext m = new MonthContext(game, infos);
        double[] q = ration(m, listings, asks);
        HouseholdBalance balance = game.getHouseholdBalance();
        for (Purchase p : asks) if (p.cell() != null && !m.cashLeft.containsKey(p.cell())) {      // the savings as the closings begin (MonthContext.cashLeft)
            Household cell = balance.cellByKey(p.cell());
            if (cell != null) m.cashLeft.put(p.cell(), cell.savings() * cell.households());
        }
        for (int k = 0; k < asks.size(); k++) if (q[k] > 0) close(m, listings.get(asks.get(k).listing()), q[k], asks.get(k).cell(), asks.get(k).tier());
        settleRemnants(m);
    }

    /** Steps d and e as the month runs them: the same rationing, the closings applied in aggregate (closeBatch). */
    void closeMonth(MonthContext m, List<Listing> listings, List<Purchase> asks) {
        closeBatch(m, listings, asks, ration(m, listings, asks));
        settleRemnants(m);
    }

    /**
     * What each ask may close: the asks pro rata to what its listing has left, then the loans to the bank's room, one pool for both kinds, then Real
     * Estate's sales to what it can fund of the debt they release (the spare cash, a sale that releases more than it fetches costing the gap).
     * Records what was wanted in the class rows.
     */
    double[] ration(MonthContext m, List<Listing> listings, List<Purchase> asks) {
        int n = asks.size(), nl = listings.size();
        double[] q = new double[n];
        double[] want = new double[nl];
        for (int k = 0; k < n; k++) {
            Purchase p = asks.get(k);
            if (p.listing() < 0 || p.listing() >= nl || !(p.quantity() > 0) || p.tier() < 0 || p.tier() >= HomeLoan.DOWN_TIERS.length) continue;
            q[k] = p.quantity();
            want[p.listing()] += q[k];
            Listing l = listings.get(p.listing());
            Info i = m.infos.get(l.key);
            if (i != null && !(l.exit != null && l.occupied)) row(i).wanted += q[k];   // a tenant's ask of its own exit home: not the class's demand (list())
        }
        for (int k = 0; k < n; k++) {
            if (!(q[k] > 0)) continue;
            Listing l = listings.get(asks.get(k).listing());
            if (want[asks.get(k).listing()] > l.left) q[k] *= l.left / want[asks.get(k).listing()];
        }
        double needInsured = 0, needUninsured = 0;
        for (int k = 0; k < n; k++) if (q[k] > 0) {
            double need = loanOf(listings.get(asks.get(k).listing()), asks.get(k).tier(), q[k], m.rules.amortizationMonths());
            if (HomeLoan.insured(HomeLoan.DOWN_TIERS[asks.get(k).tier()])) needInsured += need; else needUninsured += need;
        }
        if (needInsured + needUninsured > 0) {
            Bank.HomeRoom room = m.room();
            // each kind to its own limits, the two together pro rata to what they share, and the uninsured to what its limits leave beside the insured's
            double lendInsured = Math.min(needInsured, room.left(true, 0, 0)), lendUninsured = Math.min(needUninsured, room.left(false, 0, 0));
            double both = lendInsured + lendUninsured, shared = room.shared();
            if (both > shared) { lendInsured *= shared / both; lendUninsured *= shared / both; }
            lendUninsured = Math.min(lendUninsured, room.left(false, lendInsured, 0));
            for (int k = 0; k < n; k++) if (q[k] > 0) {
                boolean insured = HomeLoan.insured(HomeLoan.DOWN_TIERS[asks.get(k).tier()]);
                double lend = insured ? lendInsured : lendUninsured, need = insured ? needInsured : needUninsured;
                if (lend < need) q[k] *= lend / need;
            }
        }
        double spare = spareCash(m), collateral = collateral(m);
        double[] total = new double[nl];
        for (int k = 0; k < n; k++) if (asks.get(k).listing() >= 0 && asks.get(k).listing() < nl) total[asks.get(k).listing()] += q[k];
        for (int li = 0; li < nl; li++) {
            Listing l = listings.get(li);
            if (l.cohort != null || !(total[li] > 0)) continue;
            Info info = m.infos.get(l.key);
            if (info == null) continue;
            double gap = released(m.game, info, 1, collateral) - l.price;
            if (gap <= 0) continue;
            double allowed = Math.min(total[li], spare / gap);
            for (int k = 0; k < n; k++) if (asks.get(k).listing() == li) q[k] *= allowed / total[li];
            spare = Math.max(0, spare - gap * allowed);
        }
        return q;
    }

    private static double loanOf(Listing l, int tier, double q, int amortization) {
        double down = HomeLoan.DOWN_TIERS[tier], base = l.price * q * (1 - down);
        return base * (1 + HomeLoan.premiumRate(down, amortization));
    }

    /** What a household closing moves: the price, the down payment's share, the financed loan and its premium, the closing tax and the cash the buyers put down. */
    private record Terms(double gross, double down, boolean insured, double loan, double premium, double tax, double cash) { }

    private static Terms terms(double price, int tier, double q, int amortization) {
        double gross = price * q, down = HomeLoan.DOWN_TIERS[tier];
        double base = gross * (1 - down), premium = HomeLoan.premiumRate(down, amortization) * base, tax = HomeLoan.CLOSING_TAX * gross;
        return new Terms(gross, down, HomeLoan.insured(down), base + premium, premium, tax, down * gross + tax);
    }

    /** What a buying cell can still pay and how many of its households can still own a home, while a month's closings are decided. */
    private static final class CellLeft {
        final double households;
        double cash, owners;
        /** What it buys, by class and by whether the loans are insured. */
        final Bought[] groups;
        CellLeft(Household c, int classes) { households = c.households(); cash = c.savings() * c.households(); owners = c.owners(); groups = new Bought[classes * 2]; }
    }

    /** The homes of a class a cell buys in a month on loans of one kind: one position of its books. */
    private static final class Bought {
        final int at;
        final String cell;
        final Key key;
        final boolean insured;
        double homes, gross, loan, cash;
        Bought(int at, String cell, Key key, boolean insured) { this.at = at; this.cell = cell; this.key = key; this.insured = insured; }
    }

    /** Real Estate's books while a month's sales to households are decided: what close() would read of them before each closing, kept as each sale would leave them. */
    private static final class ReBooks {
        double cash, outgoings, principal, mortgage, collateral;
        ReBooks(MonthContext m, double collateral) {
            this.collateral = collateral;
            RealEstate re = m.game.getSectors().realEstate();
            EconomyManager em = m.game.getEconomyManager();
            BusinessDebtManager lender = em.getBusinessDebtManager();
            cash = em.getSectorCash(re.key());
            for (Info i : m.infos.values()) outgoings += m.held.get(i.key).owned(Owner.REAL_ESTATE) * i.opCarry();
            principal = lender.getPrincipal(re.key()); mortgage = lender.getMortgagePrincipal(re.key());
        }
        double spare() { return Math.max(0, cash - SPARE_MONTHS * outgoings); }
        /** What a sale of homes of a class releases of the mortgages (as released() reads it). */
        double released(Info i, double homes) {
            return collateral > 0 ? Math.min(mortgage, principal * Math.min(1, homes * i.book() / collateral)) : 0;
        }
        /** The books after a sale of q homes of a class for gross that released `released`: the price in, the mortgages prepaid out, the titles' capital and the carry gone. */
        void sold(Info i, double q, double gross, double released) {
            cash += gross;
            double paid = Math.min(released, mortgage);
            if (paid > 0) { cash -= paid; principal -= paid; mortgage -= paid; }
            collateral = Math.max(0, collateral - Math.min(q * i.book(), collateral));
            outgoings -= q * i.opCarry();
        }
    }

    private record TitleKey(Key key, Owner from, boolean occupied) { }

    /**
     * The month's household closings in AGGREGATE, which agree with closing the asks one by one through close() to the cent. First each
     * ask is decided in order against what the asks before it left (the same refusals as close(): the lot's and the title's homes, the
     * cell's savings and its households left to own a home, the bank's room, Real Estate's funding of the debt a sale releases), on running
     * figures and no rebuilding. Then what was accepted is applied once: one position per (cell, class, insured) (HouseholdBalance.addHomes), one
     * title move per (class, seller owner, occupied or not), the bank lends once, the treasury is paid the tax and the premium once, Real
     * Estate is paid, prepays its mortgages and tells its books once, and each cohort that sold is settled once with what it sold. A group the
     * households' books refuse after all closes nothing. Returns what each ask closed.
     *
     * @param q the asks' quantities after ration(), which this does not change
     */
    double[] closeBatch(MonthContext m, List<Listing> listings, List<Purchase> asks, double[] q) {
        Game game = m.game;
        int n = asks.size(), nl = listings.size();
        EconomyManager em = game.getEconomyManager();
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        RealEstate re = game.getSectors().realEstate();
        HouseholdBalance balance = game.getHouseholdBalance();
        Bank bank = game.getBank();
        int rei = Owner.REAL_ESTATE.ordinal(), hhi = Owner.HOUSEHOLD.ordinal();
        double[] done = new double[n], releasedOf = new double[n];
        double[] tradeAsked = new double[pending.size()];                  // HO2: what each trade asks for, held to TRADE_LEAST
        for (int k = 0; k < n; k++) { int t = asks.get(k).trade(); if (t >= 0 && t < tradeAsked.length && q[k] > 0) tradeAsked[t] += q[k]; }
        // ---- 0. the lots' classes and titles, by their places
        Map<Key, Integer> classAt = new HashMap<>();
        Map<TitleKey, Integer> titleAt = new HashMap<>();
        int[] classOf = new int[nl], titleOf = new int[nl];
        List<TitleKey> titleKeys = new ArrayList<>();
        List<Key> classKeys = new ArrayList<>();
        for (int li = 0; li < nl; li++) {
            Listing l = listings.get(li);
            classOf[li] = classAt.computeIfAbsent(l.key, k -> { classKeys.add(k); return classAt.size(); });
            titleOf[li] = titleAt.computeIfAbsent(new TitleKey(l.key, l.from(), l.occupied), k -> { titleKeys.add(k); return titleAt.size(); });
        }
        Info[] infos = new Info[classKeys.size()];
        for (int c = 0; c < infos.length; c++) infos[c] = m.infos.get(classKeys.get(c));
        // ---- 1. decide, ask by ask, as close() does, on running figures
        Held[] work = new Held[infos.length];
        Map<String, CellLeft> cells = new HashMap<>();
        String cellNow = null;
        CellLeft leftNow = null;
        double[] left = new double[nl], homes = new double[nl];
        for (int li = 0; li < nl; li++) { left[li] = listings.get(li).left; homes[li] = listings.get(li).homes(); }
        ReBooks books = null;
        double collateral = collateral(m);
        double lentInsured = 0, lentUninsured = 0;                        // the bank's room, consumed as asks are accepted: one pool for both kinds (Bank.HomeRoom)
        Terms[] terms = new Terms[n];
        // ---- 2. the positions: one per (cell, class, insured), as its first ask is accepted
        List<Bought> groups = new ArrayList<>();
        int[] groupOf = new int[n];
        for (int k = 0; k < n; k++) {
            double qk = q[k];
            if (!(qk > 0) || !Double.isFinite(qk)) continue;
            Purchase p = asks.get(k);
            if (p.traders() && !(p.trade() < tradeAsked.length && tradeAsked[p.trade()] >= TRADE_LEAST)) continue;   // a sliver of a trade, or none pending
            int li = p.listing(), at = classOf[li];
            Listing l = listings.get(li);
            if (!(l.price > 0) || p.cell() == null || (l.occupied && l.cohort != null)) continue;
            Info info = infos[at];
            if (info == null) continue;
            if (work[at] == null) work[at] = m.held.get(l.key).copy();
            Held h = work[at];
            Owner from = l.from();
            double available = l.occupied ? h.occupied(Owner.REAL_ESTATE) : h.vacant(from);
            if (l.cohort != null) available = Math.min(available, homes[li]);
            if (qk > available * (1 + DUST) + DUST || qk > left[li] * (1 + DUST) + DUST) continue;
            qk = Math.min(qk, available);
            Terms t = terms(l.price, p.tier(), qk, m.rules.amortizationMonths());
            CellLeft cl = p.cell().equals(cellNow) ? leftNow : cells.get(p.cell());
            if (cl == null) {
                Household cell = balance.cellByKey(p.cell());
                if (cell == null || !(cell.households() > 0)) continue;
                cl = new CellLeft(cell, infos.length);
                cells.put(p.cell(), cl);
            }
            cellNow = p.cell(); leftNow = cl;
            if (t.cash() > cl.cash * (1 + DUST)) continue;
            if (m.room().refuses(t.insured(), t.loan(), lentInsured, lentUninsured)) continue;
            double rel = 0;
            if (l.cohort == null) {
                if (books == null) books = new ReBooks(m, collateral);
                rel = books.released(info, qk);
                if (rel > t.gross() + books.spare() + DUST * Math.max(game.getDenomination().money(1), t.gross())) continue;
            }
            // the households' books: no household left to own the homes (a stage's traders own one each already and sell it as they buy: REV-HO2 2)
            if (!p.traders() && cl.owners + qk / cl.households > 1 + DUST) continue;
            done[k] = qk; releasedOf[k] = rel; terms[k] = t;
            if (t.insured()) lentInsured += t.loan(); else lentUninsured += t.loan();
            left[li] = Math.max(0, left[li] - qk);
            if (l.cohort != null) homes[li] = Math.max(0, homes[li] - qk);
            cl.cash = Math.max(0, cl.cash - t.cash());
            if (!p.traders()) cl.owners += qk / cl.households;
            if (l.occupied) {
                h.owned[hhi] += qk; h.occupied[hhi] += qk; h.occupied[rei] = Math.max(0, h.occupied[rei] - qk);
            } else {
                if (from != Owner.REAL_ESTATE) h.owned[from.ordinal()] -= qk;
                h.owned[hhi] += qk; h.occupied[hhi] += qk;
            }
            if (l.cohort == null) books.sold(info, qk, t.gross(), rel);
            int kind = at * 2 + (t.insured() ? 1 : 0);
            Bought g = cl.groups[kind];
            if (g == null) { g = cl.groups[kind] = new Bought(groups.size(), p.cell(), l.key, t.insured()); groups.add(g); }
            groupOf[k] = g.at;
            g.homes += qk; g.gross += t.gross(); g.loan += t.loan(); g.cash += t.cash();
        }
        // ...each group booked with its traders' old homes counted as leaving, so the books never see a household with two (REV-HO2 2), and
        // those sold only once the books took it: a group they refuse closes nothing and its traders keep their homes (REV-HO2's delta)
        Map<Integer, List<Integer>> tradersOf = new HashMap<>();
        for (int k = 0; k < n; k++) if (done[k] > 0 && asks.get(k).traders()) tradersOf.computeIfAbsent(groupOf[k], x -> new ArrayList<>()).add(k);
        double[] unsold = new double[pending.size()];
        for (int t = 0; t < unsold.length; t++) unsold[t] = pending.get(t).homes();
        List<Sold> sales = new ArrayList<>();
        for (Bought g : groups) {
            Map<Integer, Double> leaving = tradersLeaving(balance, asks, done, tradersOf.get(g.at), unsold);
            double gone = 0;
            for (double v : leaving.values()) gone += v;
            HomePosition pos = new HomePosition();
            pos.homes = g.homes; pos.basis = g.gross;
            if (g.loan > 0) pos.lend(contract(game, g.insured, m.rate(g.insured), m.rules.amortizationMonths()), g.loan);
            try {
                balance.addHomes(g.cell, new HomeKey(g.key.recipe(), g.key.dwelling(), g.insured), pos, g.cash, gone);
            } catch (IllegalArgumentException refused) {
                for (int k = 0; k < n; k++) if (done[k] > 0 && groupOf[k] == g.at) done[k] = 0;
                continue;
            }
            sales.addAll(tradersSell(balance, leaving, unsold));
        }
        List<HomeFlow> traded = new ArrayList<>();
        for (Sold s : sales) { traded.add(s.flow()); add(pending.get(s.trade()).up() ? TRADED_UP : TRADED_DOWN, s.flow().total().homes); }
        // ---- 3. what closed, summed
        double[] titleHomes = new double[titleKeys.size()], classHomes = new double[infos.length], classValue = new double[infos.length];
        List<Integer> titles = new ArrayList<>();                         // the titles that move, in the order their first sale came
        double[] sellerHomes = new double[SELLERS.length], sellerValue = new double[SELLERS.length], lotQ = new double[nl], lotGross = new double[nl];
        double loan = 0, insuredLoan = 0, tax = 0, premium = 0, down = 0, reGross = 0, reReleased = 0, reGain = 0, reCapacity = 0, reBook = 0;
        double tradersBought = 0;                                          // REV-HO2 2: of the homes closed, the traders'
        for (int k = 0; k < n; k++) if (done[k] > 0) {
            if (asks.get(k).traders()) tradersBought += done[k];
            int li = asks.get(k).listing();
            Listing l = listings.get(li);
            Info info = infos[classOf[li]];
            Terms t = terms[k];
            loan += t.loan(); if (t.insured()) insuredLoan += t.loan(); tax += t.tax(); premium += t.premium(); down += t.down() * t.gross();
            if (titleHomes[titleOf[li]] == 0) titles.add(titleOf[li]);
            titleHomes[titleOf[li]] += done[k];
            lotQ[li] += done[k]; lotGross[li] += t.gross();
            int seller = sellerOf(l.cohort);
            sellerHomes[seller] += done[k]; sellerValue[seller] += t.gross();
            classHomes[classOf[li]] += done[k]; classValue[classOf[li]] += t.gross();
            if (l.cohort == null) {
                reGross += t.gross(); reReleased += releasedOf[k]; reGain += t.gross() - done[k] * info.book(); reCapacity += done[k] * info.capacityPerHome(); reBook += done[k] * info.book();
            }
        }
        TreeSet<Integer> shares = new TreeSet<>();
        for (int c = 0; c < infos.length; c++) if (classHomes[c] > 0 && infos[c].common) shares.add(classKeys.get(c).recipe());
        // ---- 4. applied once each: the titles, the loans and what the treasury is paid, Real Estate as the seller, each cohort as the seller
        for (int ti : titles) {
            TitleKey tk = titleKeys.get(ti);
            double amount = titleHomes[ti];
            if (tk.occupied()) {
                amount = Math.min(amount, inv.occupied(tk.key(), Owner.REAL_ESTATE));
                inv.transfer(tk.key(), Owner.REAL_ESTATE, Owner.HOUSEHOLD, amount, amount);
            } else {
                amount = Math.min(amount, inv.vacant(tk.key(), tk.from()));
                inv.transfer(tk.key(), tk.from(), Owner.HOUSEHOLD, amount, 0);
                inv.occupy(tk.key(), Owner.HOUSEHOLD, inv.occupied(tk.key(), Owner.HOUSEHOLD) + amount);
            }
        }
        bank.lendHomeMortgage(insuredLoan, true);
        bank.lendHomeMortgage(loan - insuredLoan, false);
        game.receiveHomeMarketCash(TreasuryJournal.HOME_CLOSING_TAX, tax);
        game.receiveHomeMarketCash(TreasuryJournal.HOME_PREMIUMS, premium);
        add(CLOSING_TAX_PAID, tax); add(PREMIUMS, premium); add(LOANS_ADVANCED, loan); add(DOWN_PAYMENTS, down);
        if (tradersBought > 0) add(TRADERS_BOUGHT, tradersBought);
        if (reGross > 0) {
            BusinessDebtManager lender = em.getBusinessDebtManager();
            double debtBefore = lender.getPrincipal(re.key());
            em.setSectorCash(re.key(), em.getSectorCash(re.key()) + reGross);
            double prepaid = em.prepayMortgagesFromCash(re.key(), reReleased);
            re.homesSold(reCapacity, collateral > 0 ? reBook / collateral : 1, debtBefore, lender.getPrincipal(re.key()));
            add(PROCEEDS_REAL_ESTATE, reGross); add(DEBT_PREPAID, prepaid); add(GAIN_REAL_ESTATE, reGain);
        }
        Posting posting = new Posting();
        for (int li = 0; li < nl; li++) if (lotQ[li] > 0 && listings.get(li).cohort != null) sellLot(game, listings.get(li), lotQ[li], lotGross[li], posting, m.rules);
        post(game, posting);
        lastSettlements = posting.calls; lastCohortsSettled = posting.cohorts; lastTitleMoves = titles.size(); lastPositions = groups.size();
        lastClosed = 0;
        for (int k = 0; k < n; k++) if (done[k] > 0) lastClosed++;
        for (int s = 0; s < SELLERS.length; s++) { add("homes " + SELLERS[s], sellerHomes[s]); add("value " + SELLERS[s], sellerValue[s]); }
        for (int c = 0; c < infos.length; c++) if (classHomes[c] > 0) { ClassRow r = row(infos[c]); r.monthHomes += classHomes[c]; r.monthValue += classValue[c]; }
        for (int li = 0; li < nl; li++) if (lotQ[li] > 0) listings.get(li).left = Math.max(0, listings.get(li).left - lotQ[li]);
        for (int li = 0; li < nl; li++) if (lotQ[li] > 0 && listings.get(li).exit != null) soldFromExit(listings.get(li).exit, lotQ[li], lotGross[li]);
        if (!traded.isEmpty()) takeIn(game, traded, Kind.TRADE);                    // ...and on the market, listed from the next month
        m.resync();
        for (int recipe : shares) refreshShare(m, recipe);
        return done;
    }

    /** Step f: Real Estate buys, cheapest first, the cohorts' lots priced under V_L, with the cash it can spare, and none of its own. */
    void realEstateBuys(Game game, List<Listing> listings, Map<Key, Info> infos) { realEstateBuys(new MonthContext(game, infos), listings); }

    void realEstateBuys(MonthContext m, List<Listing> listings) {
        double spare = spareCash(m);
        List<Listing> sorted = new ArrayList<>();
        Set<Key> exiting = exitsByClass().keySet();                // RES5: none in a class it is selling out of (no self-bid, no round trip)
        for (Listing l : listings) if (l.cohort != null && l.left > DUST && !exiting.contains(l.key)) sorted.add(l);
        sorted.sort((a, b) -> Double.compare(a.price, b.price));
        for (Listing l : sorted) {
            if (!(l.price < vL(m, m.infos.get(l.key)))) continue;
            double q = Math.min(l.left, spare / l.price);
            if (!(q > DUST)) continue;
            Closed c = close(m, l, q, null, 0);
            spare -= c.value();
            if (c.homes() > 0) m.resync();                 // the titles moved: the next lot's V_L reads Real Estate's occupancy as it now is
        }
        settleRemnants(m);
    }

    /** Step g: each class's trade (the price, count and value of the month's closings, or a stale month with its last price kept), then its quote leans toward demand, a lag at a time. */
    void strikeTrades(Game game, Map<Key, Info> infos) { strikeTrades(new MonthContext(game, infos)); }

    void strikeTrades(MonthContext m) {
        HousingInventory inv = m.game.getBuildingManager().getHousingInventory();
        for (ClassRow r : classes.values()) {
            if (r.monthHomes > 0) {
                r.lastTrade = r.monthValue / r.monthHomes; r.tradeQuantity = r.monthHomes; r.tradeValue = r.monthValue; r.stale = 0;
            } else {
                r.tradeQuantity = 0; r.tradeValue = 0; r.stale++;
            }
            Held h = m.held.get(r.key());
            Info i = m.infos.get(r.key());
            if (h != null && h.owned(Owner.REAL_ESTATE) > 0) r.empty += (h.vacant(Owner.REAL_ESTATE) / h.owned(Owner.REAL_ESTATE) - r.empty) / VACANCY_LAG;
            double x = pressure(r.wanted, r.offered, h != null ? h.homes : 0);
            if (!quotesHeld) r.quote += (leans(r.quote, i == null ? 0 : vL(m, i), x) - r.quote) / QUOTE_LAG;
            r.monthHomes = 0; r.monthValue = 0;
        }
    }

    /* ===================== the save ===================== */

    public Snapshot snapshot() {
        Snapshot s = new Snapshot();
        for (ClassRow r : classes.values()) s.classes.add(r.copy());
        for (Cohort c : cohorts.values()) s.cohorts.add(c.copy());
        for (Account a : accounts.values()) s.accounts.add(a.copy());
        s.flows = new TreeMap<>(flows);
        s.struck = struck;
        for (Exit e : exits.values()) s.exits.add(e.copy());
        s.tick = tick;
        return s;
    }

    /** ...a figure of the save: a number, and not less than nothing past what a subtraction of two equal sums leaves (DUST), which is no reason to lose a city. */
    private static void finite(double v, String what) {
        if (!Double.isFinite(v) || v < -DUST) throw new IllegalArgumentException("Invalid home market figure: " + what + " " + v);
    }

    /** Validates the whole snapshot before replacing anything: a figure not finite or negative, a repeated key, a share past 1 or a row of nothing is refused. Null is an empty market. */
    public void restore(Snapshot s) { restore(s, 1); }

    /**
     * ...a save's, in a city whose money is `unit` founding dollars to one of its own (Denomination.getUnit(), restored first): a save from
     * before RES5 holds no tick, and its tick is the founding's cent in that money, ASK_TICK times 1 / unit, as a reform since would have
     * scaled it (redenominate()) and as the load seeds every founding constant at the restored unit (Game.seedMoneyConstants()). WHY
     * (REV-RES5's look at b7577c7bf): the founding's cent as it stood put a city reformed 1,000:1 before RES5 on a floor and a grid a
     * thousand times its own money's.
     */
    public void restore(Snapshot s, double unit) {
        monthRules = null;                                                       // HO4: a loaded or new city reads its own bank's rules until its first month
        Map<Key, ClassRow> rows = new LinkedHashMap<>();
        Map<CohortKey, Cohort> held = new LinkedHashMap<>();
        Map<Integer, Account> accts = new TreeMap<>();
        Map<ExitKey, Exit> out = new LinkedHashMap<>();
        Map<String, Double> fl = new TreeMap<>();
        boolean struck0 = false;
        double tick0 = unit > 0 ? ASK_TICK * (1.0 / unit) : ASK_TICK;
        if (s != null) {
            for (ClassRow r : s.classes == null ? List.<ClassRow>of() : s.classes) {
                if (r == null || r.dwelling == null || rows.containsKey(r.key())) throw new IllegalArgumentException("Invalid home market class");
                finite(r.quote, "quote"); finite(r.lastTrade, "last trade"); finite(r.tradeQuantity, "trade quantity");
                finite(r.tradeValue, "trade value"); finite(r.listedVacant, "listed vacant"); finite(r.listedOccupied, "listed occupied");
                finite(r.tax, "tax"); finite(r.fee, "fee"); finite(r.ownerCost, "owner cost"); finite(r.heat, "heat");
                finite(r.service, "service"); if (r.service > 1 + DUST) throw new IllegalArgumentException("A service is past its cost");
                finite(r.empty, "empty share"); if (r.empty > 1 + DUST) throw new IllegalArgumentException("A class is more than empty");
                if (r.stale < 0) throw new IllegalArgumentException("Invalid home market stale months");
                rows.put(r.key(), r.copy());
            }
            for (Cohort c : s.cohorts == null ? List.<Cohort>of() : s.cohorts) {
                if (c == null || c.kind == null || c.dwelling == null || c.age < 0) throw new IllegalArgumentException("Invalid home market cohort");
                finite(c.homes, "homes"); finite(c.basis, "basis"); finite(c.balance, "balance"); finite(c.rateWeight, "rate weight");
                finite(c.owedLoan, "owed loan"); finite(c.owedFee, "owed fee");
                finite(c.owedTax, "owed tax"); finite(c.owedCost, "owed cost");
                finite(c.lateLoan, "late loan"); finite(c.lateRate, "late rate"); finite(c.lateInterest, "late interest");      // LP1
                if (!(c.homes > 0) || (c.kind == Kind.OUTBOUND) != (c.cell == null)) throw new IllegalArgumentException("Invalid home market cohort");
                finite(c.ask, "ask");
                Cohort k = c.copy();                                             // RES5: keyed by its ask, as the month keys it
                if (held.put(k.cohortKey(), k) != null)
                    throw new IllegalArgumentException("A cohort is repeated");
            }
            for (Account a : s.accounts == null ? List.<Account>of() : s.accounts) {
                if (a == null || accts.containsKey(a.recipe)) throw new IllegalArgumentException("Invalid home market account");
                finite(a.share, "share"); finite(a.cash, "cash"); finite(a.callDue, "call due"); finite(a.callService, "call service"); finite(a.due, "due");
                finite(a.received, "received"); finite(a.paid, "paid"); finite(a.facility, "facility"); finite(a.drawn, "drawn");
                if (a.share > 1 + DUST) throw new IllegalArgumentException("A common share is past the whole");
                accts.put(a.recipe, a.copy());
            }
            if (s.flows != null) for (Map.Entry<String, Double> e : s.flows.entrySet()) {
                if (e.getKey() == null || e.getValue() == null || !Double.isFinite(e.getValue())) throw new IllegalArgumentException("Invalid home market flow");
                fl.put(e.getKey(), e.getValue());
            }
            for (Exit e : s.exits == null ? List.<Exit>of() : s.exits) {
                if (e == null || e.intent == null || e.dwelling == null || e.age < 0)
                    throw new IllegalArgumentException("Invalid home market exit");
                finite(e.homes, "exit homes"); finite(e.ask, "exit ask");
                if (!(e.homes > 0)) throw new IllegalArgumentException("An exit of no homes");
                Exit k = e.copy();
                if (out.put(k.exitKey(), k) != null) throw new IllegalArgumentException("An exit is repeated");
            }
            finite(s.tick, "tick");
            if (s.tick > 0) tick0 = s.tick;                                    // 0: a save from before RES5: the founding's cent in the city's money
            struck0 = s.struck;
        }
        classes.clear(); classes.putAll(rows);
        cohorts.restore(held);
        accounts.clear(); accounts.putAll(accts);
        flows = fl;
        struck = struck0;
        exits.clear(); exits.putAll(out);
        tick = tick0;
    }

    /** A new city has sold no home. */
    public void reset() {
        restore(null);
    }

    /** The quotes, charges, cohorts' money, accounts and the month's flows are money; the counts are not. */
    public void redenominate(double scale) {
        for (ClassRow r : classes.values()) {
            r.quote *= scale; r.lastTrade *= scale; r.tradeValue *= scale;
            r.tax *= scale; r.fee *= scale; r.ownerCost *= scale; r.heat *= scale;
        }
        // RES5: the asks and the least of them are money: the tick scaled, and every ask on the grid its own point of it again, so the
        // rows keep their points and meet none; an ask off it (a fixture's) scaled as it stands. WHY (the delta look on 80cfab01a): the
        // rows were keyed again with the cap after the asks were scaled and before the flows were, and a thirteenth row put up since the
        // month's last keying was cut at the reform, in the new money, and its cut scaled again with the flows
        int[] cohortSteps = new int[cohorts.values().size()], exitSteps = new int[exits.size()];
        boolean[] cohortOn = new boolean[cohortSteps.length], exitOn = new boolean[exitSteps.length];
        int i = 0;
        for (Cohort c : cohorts.values()) { cohortSteps[i] = stepOf(c.ask); cohortOn[i] = c.ask > 0 && c.ask == askAt(cohortSteps[i]); i++; }
        i = 0;
        for (Exit e : exits.values()) { exitSteps[i] = stepOf(e.ask); exitOn[i] = e.ask > 0 && e.ask == askAt(exitSteps[i]); i++; }
        tick *= scale;
        i = 0;
        for (Cohort c : cohorts.values()) { c.money(scale); if (cohortOn[i]) c.ask = askAt(cohortSteps[i]); i++; }
        i = 0;
        for (Exit e : exits.values()) { e.ask = exitOn[i] ? askAt(exitSteps[i]) : e.ask * scale; i++; }
        for (Account a : accounts.values()) { a.cash *= scale; a.callDue *= scale; a.callService *= scale; a.due *= scale; a.received *= scale; a.paid *= scale; a.facility *= scale; a.drawn *= scale; }
        flows.replaceAll((key, value) -> key.startsWith("homes") || key.equals(TRADERS_KEPT) ? value : value * scale);
        rekey();                                                          // ...the rows keyed by their asks as they now stand: no two meet
    }
}
