package ham.citybuildersim;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The bank's large-exposure limit (LE1): its borrowers, its connected groups and the gate before every door.
 * WHY: the bank's books name an industry, not a firm, and twice an industry read as one borrower broke the
 * city (Bank, NO LARGE-EXPOSURE LIMIT). LargeExposures splits what each industry owes among its firms by the
 * Census's concentration and holds the limit against the largest of them and their groups. What this has to prove:
 *
 *   1. The premise: each industry's sizes are a split of one, its four largest fall in order, its other firms
 *      are none larger than a fifth; every industry of the city is in the table; every link ties ranks 1-4 of
 *      industries in it, no firm in two; two industries that read one Census table are the same four firms,
 *      linked rank by rank (REV-LE1); a fresh ledger holds the size shares.
 *   2. Off by default, as main was: the dial reads Off, and with the limit at 0 nothing is cut or moved; a bank
 *      with no branches lends nothing, and the limit does not apply to it (REV-LE1).
 *   3. Repeated tickets to one borrower add up: the largest firm of an industry never owes more than the limit,
 *      reaches it to the cent, and past it a ticket is cut but not refused (the other firms take their parts).
 *   4. Linked firms are one counterparty: the two largest firms of a linked pair never owe together more than
 *      the limit, and two firms nothing links are not added.
 *   5. Every instrument counts, the sovereign does not: Game.bankExposureOf() is the uninsured loans and the
 *      bonds at cost; an insured mortgage and the city's paper are not in it.
 *   6. The gate refuses before anybody spends: the project, the shortfall loan and the interim loan are cut or
 *      refused, with the reason kept, and pass with the dial back at 0. One firm at its limit leaves the industry
 *      its other firms' room: a project or interim loan within it is lent, none of it to that firm; past it the
 *      project is refused for the limit and counted once, however often asked (REV-LE1).
 *   7. Saved: the dial and every borrower's share come back; a save without the key reads the size shares.
 *   8. The money identity: a city played with the limit binding keeps its money, and the limit refuses.
 *   9. The bond desk (REV-LE1): one issuer's bonds bid in one month take together no more than its industry's
 *      room, and a resting bid filled after other lending took the room buys only what is left.
 * and, for the notes (no assertion), the largest borrower and group a city played 120 months with the dial off reached.
 */
public final class LargeExposureCheck {
    static int fails, checks;
    static final PrintStream out = System.out;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Dollar figures agree to the cent when they differ by no more than this. */
    static final double TOL = .005;
    /** Shares and fractions agree when they differ by no more than this. */
    static final double EPS = 1e-12;
    /** The bank's Tier 1 capital in a bare ledger, in dollars. */
    static final double T1 = 1_000_000;
    /** A ticket, as a share of Tier 1 capital, in the bare ledgers' loops. */
    static final double TICKET_SHARE = .05;
    /** A smaller ticket, for the copper chain's fine steps. */
    static final double SMALL_TICKET_SHARE = .01;
    /** The share of the limit the mining firm owes before the refiner is lent. */
    static final double MINING_FIRST = .8;
    /** What counts as a firm far under the limit: no more than this share of it. */
    static final double FAR_UNDER = .5;
    /** The most tickets any loop lends before it calls the ledger stuck. */
    static final int MAX_TICKETS = 2_000;
    /** The tickets lent after the largest firm is at its limit. */
    static final int PAST_THE_LIMIT = 8;
    /** The months a town is played before its books are read. */
    static final int TOWN_MONTHS = 12;
    /** The limit is set at this share of what the chosen industry's largest firm owes, so that firm stands over it. */
    static final double JUST_UNDER = .99;
    /** The shortfall loan asked in the gate's fixture, as a share of what the sector may borrow. */
    static final double ASKED_SHARE = .25;
    /** The project's size tried in the gate's fixture, as shares of what the bank would lend of one, the first that passes. */
    static final double[] PROJECT_SHARES = {.25, .125, .0625, .03125, .015625};
    /** A project within the room, in the gate's fixture: this share of the room the industry's other firms leave. */
    static final double HALF_ROOM = .5;
    /** What the gate's fixture multiplies the dial by, step by step, until the industry has less room than the project. */
    static final double LOWER_DIAL = .5;
    /** The most steps the gate's fixture lowers the dial before it calls the industry's room stuck. */
    static final int MAX_LOWERINGS = 60;
    /** How many more times the gate's fixture asks the project door, as an order's halves, canBorrow() and its plan ask it. */
    static final int ASKED_AGAIN = 3;
    /** The bond desk's bank: its capital and its loan book, a bank over its target that buys bonds. */
    static final double DESK_CAPITAL = 1_000_000, DESK_BOOK = 100_000;
    /** The bond desk's limit, as a share of Tier 1 capital: small, so one bond is many times the industry's room. */
    static final double DESK_DIAL = .002;
    /** The face of each of the issuer's two bonds. */
    static final double DESK_FACE = 1_000_000;
    /** The share of the industry's room other lending takes between the bank's bid and its fill. */
    static final double ROOM_TAKEN = .75;
    /** The months a city is played with the limit binding. */
    static final int BINDING_MONTHS = 12;
    /** The months a city is played with the dial off, for the figure for the notes. */
    static final int MAIN_MONTHS = 120;
    /** The face of the loan the fixture writes in a played town to see it enter the book. */
    static final double WRITTEN_FACE = 250_000;
    /** The face of the insured mortgage the fixture writes. */
    static final double MORTGAGE_SHORTFALL = 100_000;

    static LargeExposures.Borrower first(String sector) { return new LargeExposures.Borrower(sector, 1); }

    /** A ledger with no game: Tier 1 capital T1, the limit the given share of it, and the exposures from a map the fixture keeps. */
    static LargeExposures bare(Map<String, Double> book, double limit) {
        LargeExposures le = new LargeExposures(() -> T1, () -> limit);
        le.setExposure(s -> book.getOrDefault(s, 0.0));
        return le;
    }

    /** One ticket as a door lends it: ask the gate, tell the ledger before the book moves, then the book moves. Returns what was lent. */
    static double lend(LargeExposures le, Map<String, Double> book, String sector, double ticket) {
        double granted = le.grant(sector, ticket);
        le.book(sector, granted);
        book.merge(sector, granted, Double::sum);
        return granted;
    }

    /** The borrowers' debts add up to what the book says the industry owes. */
    static boolean adds(LargeExposures le, Map<String, Double> book, String sector) {
        double sum = 0;
        for (int r = 0; r <= LargeExposures.REST; r++) sum += le.owed(new LargeExposures.Borrower(sector, r));
        return Math.abs(sum - book.getOrDefault(sector, 0.0)) <= TOL;
    }

    /* ------------------------------------ 1 ------------------------------------ */

    static void premise() {
        out.println("--- 1. the premise: each industry's sizes, its links, a fresh ledger ---");
        boolean sums = true, nonNegative = true, falling = true, restBound = true, fresh = true;
        LargeExposures ledger = new LargeExposures(() -> T1, () -> 0);
        for (String s : LargeExposures.INDUSTRIES.keySet()) {
            double[] d = LargeExposures.demandShares(s);
            double sum = 0;
            for (double x : d) { sum += x; if (x < 0) nonNegative = false; }
            if (Math.abs(sum - 1) > EPS) { sums = false; out.println("  shares of " + s + " sum to " + sum); }
            for (int k = 1; k < LargeExposures.REST; k++) if (d[k] > d[k - 1]) { falling = false; out.println("  " + s + " rank " + (k + 1) + " is larger than rank " + k); }
            double fifth = LargeExposures.restLargest(s);
            if (fifth > d[LargeExposures.REST] || fifth > d[LargeExposures.REST - 1]) {
                restBound = false;
                out.println("  " + s + "'s other firms' largest " + fifth + " is past the rest " + d[LargeExposures.REST] + " or the fourth " + d[LargeExposures.REST - 1]);
            }
            double[] h = ledger.held(s);
            for (int i = 0; i < h.length; i++) if (Math.abs(h[i] - d[i]) > EPS) fresh = false;
        }
        check("every industry's demand shares sum to one", sums);
        check("no industry's share of demand is negative", nonNegative);
        check("every industry's four largest firms fall in order", falling);
        check("every industry's other firms' largest is at most the rest and at most the fourth", restBound);
        boolean all = true;
        for (String key : Sectors.KEYS)
            if (!LargeExposures.INDUSTRIES.containsKey(key)) { all = false; out.println("  a private industry not in INDUSTRIES: " + key); }
        check("every industry of the city is in the table", all);
        boolean tableInCity = true;
        List<String> keys = Arrays.asList(Sectors.KEYS);
        for (String s : LargeExposures.INDUSTRIES.keySet())
            if (!keys.contains(s)) { tableInCity = false; out.println("  in INDUSTRIES and no sector: " + s); }
        check("...and the table has no industry the city has not", tableInCity);
        boolean links = !LargeExposures.LINKS.isEmpty();
        for (LargeExposures.Link l : LargeExposures.LINKS) {
            boolean ok = LargeExposures.INDUSTRIES.containsKey(l.sectorA()) && LargeExposures.INDUSTRIES.containsKey(l.sectorB())
                    && l.rankA() >= 1 && l.rankA() <= LargeExposures.REST && l.rankB() >= 1 && l.rankB() <= LargeExposures.REST
                    && !l.sectorA().equals(l.sectorB());
            if (!ok) out.println("  a link that is not two firms of two industries in the table: " + l.group());
            links &= ok;
        }
        check("every link ties ranks 1 to 4 of two industries in the table", links);
        Map<LargeExposures.Borrower, String> member = new HashMap<>();
        boolean once = true;
        for (LargeExposures.Link l : LargeExposures.LINKS)
            for (LargeExposures.Borrower b : List.of(new LargeExposures.Borrower(l.sectorA(), l.rankA()), new LargeExposures.Borrower(l.sectorB(), l.rankB())))
                if (member.put(b, l.group()) != null) { once = false; out.println("  in two groups: " + b.name()); }
        check("...and no firm is in two groups", once);
        // REV-LE1: two industries citing one Census table are one table's four largest firms, not eight counterparties.
        boolean oneTable = true;
        int pairs = 0;
        List<LargeExposures.Industry> table = new ArrayList<>(LargeExposures.INDUSTRIES.values());
        for (int i = 0; i < table.size(); i++)
            for (int j = i + 1; j < table.size(); j++) {
                LargeExposures.Industry a = table.get(i), b = table.get(j);
                if (!a.source().equals(b.source()) || !(a.cr4() > 0)) continue;
                pairs++;
                for (int k = 1; k <= LargeExposures.REST; k++) {
                    LargeExposures.Link l = LargeExposures.groupOf(new LargeExposures.Borrower(a.sector(), k));
                    boolean linked = l != null && l == LargeExposures.groupOf(new LargeExposures.Borrower(b.sector(), k));
                    if (!linked) { oneTable = false; out.println("  " + a.sector() + " and " + b.sector() + " read " + a.source() + ": their #" + k + " are not one group"); }
                }
            }
        out.printf("  %d pair(s) of industries read one Census table%n", pairs);
        check("two industries that read one Census table have their four largest linked rank by rank: the same firms", oneTable);
        check("a fresh ledger holds every industry at its size shares", fresh);
        check("a fresh ledger saves nothing", ledger.toSave().isEmpty());
    }

    /* ------------------------------------ 2 ------------------------------------ */

    static void offByDefault() {
        out.println("--- 2. off by default ---");
        Bank bank = new Bank();
        check("a new bank's dial reads the default", bank.rules().get(BankRules.Dial.LARGE_EXPOSURE) == BankRules.LARGE_EXPOSURE_DEFAULT);
        check("...and the default is zero, and reads Off", BankRules.LARGE_EXPOSURE_DEFAULT == 0
                && "Off".equals(BankRules.reading(BankRules.Dial.LARGE_EXPOSURE, bank.rules().get(BankRules.Dial.LARGE_EXPOSURE))));
        check("a bank no game has wired has no exposures to read", !bank.largeExposures().wired());
        bank.rules().set(BankRules.Dial.LARGE_EXPOSURE, LargeExposures.BASEL_LIMIT);
        check("...and with the dial on it lends without the limit", !bank.largeExposures().applies(Sectors.AUTOMOTIVE)
                && bank.largeExposures().grant(Sectors.AUTOMOTIVE, 123_456.78) == 123_456.78);

        double stub = 5 * T1, ticket = T1 * TICKET_SHARE;
        LargeExposures off = new LargeExposures(() -> T1, () -> BankRules.LARGE_EXPOSURE_DEFAULT);
        off.setExposure(s -> stub);
        boolean whole = true, room = true, shares = true;
        for (String s : LargeExposures.INDUSTRIES.keySet()) {
            whole &= off.grant(s, ticket) == ticket;
            room &= off.room(s) == Double.POSITIVE_INFINITY;
            off.book(s, ticket);
            shares &= Arrays.equals(off.held(s), LargeExposures.demandShares(s));
        }
        check("with the limit at 0 a stub exposure is granted whole, in every industry", whole);
        check("...its room is infinite", room);
        check("...and booking what was lent leaves every industry at its size shares", shares);
        check("...and saves nothing", off.toSave().isEmpty());

        // REV-LE1: a bank with no branches lends nothing, and the limit applies to it no more than the capital rule does.
        Bank founded = BankCheck.lentOut(T1, T1 * TICKET_SHARE);
        founded.largeExposures().setExposure(s -> stub);
        founded.rules().set(BankRules.Dial.LARGE_EXPOSURE, LargeExposures.BASEL_LIMIT);
        LargeExposures open = founded.largeExposures();
        double big = LargeExposures.BASEL_LIMIT * T1 * LargeExposures.REST;
        check("fixture: a bank with a branch, wired, the dial on: the limit applies and cuts a large ticket",
                founded.getBranches() > 0 && open.applies(Sectors.AUTOMOTIVE) && open.grant(Sectors.AUTOMOTIVE, big) < big);
        founded.refresh(0, 0, 0, 0, 0, 0);
        check("its branches gone, the limit does not apply", founded.getBranches() == 0 && !open.applies(Sectors.AUTOMOTIVE));
        check("...it grants what is asked, and its room is infinite", open.grant(Sectors.AUTOMOTIVE, big) == big
                && open.room(Sectors.AUTOMOTIVE) == Double.POSITIVE_INFINITY);
    }

    /* ------------------------------------ 3 ------------------------------------ */

    static void repeatedTickets() {
        out.println("--- 3. repeated tickets to one borrower add up ---");
        Map<String, Double> book = new HashMap<>();
        LargeExposures le = bare(book, LargeExposures.BASEL_LIMIT);
        String s = Sectors.AUTOMOTIVE;
        LargeExposures.Borrower top = first(s);
        double cap = LargeExposures.BASEL_LIMIT * T1, ticket = T1 * TICKET_SHARE;
        boolean never = true, adds = true;
        double peak = 0;
        int n = 0;
        while (cap - le.owed(top) > TOL && n < MAX_TICKETS) {
            lend(le, book, s, ticket);
            n++;
            peak = Math.max(peak, le.owed(top));
            never &= le.owed(top) <= cap + TOL;
            adds &= adds(le, book, s);
        }
        out.printf("  %s's largest firm reached %.2f of a limit of %.2f after %d tickets of %.2f; the book owes %.2f%n",
                s, le.owed(top), cap, n, ticket, book.get(s));
        check("the largest firm never owes more than the limit of Tier 1 capital", never && peak <= LargeExposures.BASEL_LIMIT * T1 + TOL);
        check("...it reaches the limit to the cent", Math.abs(le.owed(top) - cap) <= TOL);
        check("...and its debts and the other firms' add up to the book after every ticket", adds);
        boolean cut = true, some = true, held = true;
        for (int i = 0; i < PAST_THE_LIMIT; i++) {
            double granted = lend(le, book, s, ticket);
            cut &= granted < ticket - TOL;
            some &= granted > 0;
            held &= le.owed(top) <= cap + TOL && adds(le, book, s);
        }
        check("once it is there a ticket is granted less than asked", cut);
        check("...but more than nothing: the other firms take their parts", some);
        check("...and the largest firm owes no more, the debts still adding up to the book", held);
        check("a ticket asked of an industry with the limit at 0 is granted whole beside it", bare(book, 0).grant(s, ticket) == ticket);
    }

    /* ------------------------------------ 4 ------------------------------------ */

    static void linkedFirms() {
        out.println("--- 4. linked firms are one counterparty ---");
        Map<String, Double> book = new HashMap<>();
        LargeExposures le = bare(book, LargeExposures.BASEL_LIMIT);
        double cap = LargeExposures.BASEL_LIMIT * T1, ticket = T1 * SMALL_TICKET_SHARE;
        String mining = Sectors.COPPER_MINING, refining = Sectors.COPPER_REFINING;
        LargeExposures.Borrower m1 = first(mining), r1 = first(refining);
        int n = 0;
        while (le.owed(m1) < MINING_FIRST * cap && n++ < MAX_TICKETS) lend(le, book, mining, ticket);
        out.printf("  Copper Mining's largest firm owes %.2f, %.1f%% of the limit %.2f%n", le.owed(m1), 100 * le.owed(m1) / cap, cap);
        check("fixture: Copper Mining's largest firm owes about the share of the limit the fixture sets", le.owed(m1) >= MINING_FIRST * cap && le.owed(m1) < cap);
        check("the two largest firms of the pair are one group, and the group owes both", LargeExposures.groupOf(m1) != null
                && LargeExposures.groupOf(m1) == LargeExposures.groupOf(r1)
                && Math.abs(le.groupOwed(m1) - le.owed(m1) - le.owed(r1)) <= TOL
                && le.groupOwed(m1) == le.groupOwed(r1));
        boolean groupOk = true, firstCut = false, farUnder = false, anyCut = false;
        double atCut = -1;
        for (int i = 0; i < MAX_TICKETS / 10; i++) {
            double ask = ticket, granted = le.grant(refining, ask);
            if (granted < ask - 1e-9) {
                anyCut = true;
                if (!firstCut) {
                    firstCut = true;
                    atCut = le.owed(r1);
                    farUnder = atCut <= cap - le.owed(m1) + TOL && atCut < FAR_UNDER * cap;
                }
            }
            lend(le, book, refining, ticket);
            groupOk &= le.groupOwed(r1) <= cap + TOL && le.groupOwed(m1) <= cap + TOL;
            groupOk &= adds(le, book, refining) && adds(le, book, mining);
        }
        out.printf("  Copper Refining's largest firm owed %.2f when its ticket was first cut; the group now owes %.2f of %.2f%n", atCut, le.groupOwed(r1), cap);
        check("the group of both largest firms never passes the limit, in either industry's ledger", groupOk);
        check("Copper Refining's ticket is resized...", anyCut);
        check("...while its largest firm alone is far under the limit", firstCut && farUnder);
        check("...and the group is at the limit to the cent when it stops taking", Math.abs(le.groupOwed(r1) - cap) <= TOL);

        String coal = Sectors.COAL_MINING, cars = Sectors.AUTOMOTIVE;
        lend(le, book, coal, ticket);
        lend(le, book, cars, ticket);
        LargeExposures.Borrower c1 = first(coal), a1 = first(cars);
        check("fixture: two firms nothing links owe the bank something", le.owed(c1) > 0 && le.owed(a1) > 0);
        check("Coal Mining's and Automotive's largest firms are in no group", LargeExposures.groupOf(c1) == null && LargeExposures.groupOf(a1) == null);
        check("...so each group is the firm alone, and the two are not added", le.groupOwed(c1) == le.owed(c1) && le.groupOwed(a1) == le.owed(a1));
        check("a linked industry's other firms are in no group", LargeExposures.groupOf(new LargeExposures.Borrower(mining, 2)) == null
                && LargeExposures.groupOf(new LargeExposures.Borrower(mining, 0)) == null);

        Map<String, Double> every = new HashMap<>();
        LargeExposures all = bare(every, LargeExposures.BASEL_LIMIT);
        for (String s : LargeExposures.INDUSTRIES.keySet()) every.put(s, T1);
        boolean links = true;
        for (LargeExposures.Link l : LargeExposures.LINKS) {
            LargeExposures.Borrower a = new LargeExposures.Borrower(l.sectorA(), l.rankA()), b = new LargeExposures.Borrower(l.sectorB(), l.rankB());
            boolean ok = Math.abs(all.groupOwed(a) - all.owed(a) - all.owed(b)) <= TOL && all.groupOwed(a) == all.groupOwed(b);
            if (!ok) out.println("  " + l.group() + ": the group owes " + all.groupOwed(a) + ", its firms " + all.owed(a) + " and " + all.owed(b));
            links &= ok;
        }
        check("every link's two firms are added into one group by the ledger", links);
    }

    /* ------------------------------ the played towns ------------------------------ */

    static BusinessDebtManager credit(Game g) { return g.getEconomyManager().getBusinessDebtManager(); }

    /** The industries the bank is owed anything by, the one whose largest firm owes the least first. */
    static List<String> bySmallestFirm(Game g) {
        LargeExposures lg = g.getBank().largeExposures();
        List<String> found = new ArrayList<>();
        for (String s : LargeExposures.INDUSTRIES.keySet()) if (lg.owed(first(s)) > 0) found.add(s);
        found.sort(Comparator.comparingDouble(s -> lg.owed(first(s))));
        return found;
    }

    /** The dial's setting under what that industry's largest firm owes, as a share of Tier 1 capital: that firm stands over the limit. */
    static double justUnder(Game g, String sector) {
        LargeExposures lg = g.getBank().largeExposures();
        return lg.owed(first(sector)) / lg.tierOne() * JUST_UNDER;
    }

    /** The largest project of this industry the bank would lend whole at dial 0 and the order's own tests pass, or 0. */
    static double fundable(Game g, String sector) {
        BusinessDebtManager credit = credit(g);
        double room = credit.projectLoanRoom(sector, g.getBank().largeExposures().tierOne());
        for (double share : PROJECT_SHARES) {
            double x = room * share;
            if (x > 0 && credit.canFundProject(sector, x) && credit.projectLoanRoom(sector, x) >= x - TOL) return x;
        }
        return 0;
    }

    static double totalRefused(Game g) {
        double t = 0;
        for (String s : LargeExposures.INDUSTRIES.keySet()) t += credit(g).getLargeExposureRefused(s);
        return t;
    }

    /* ------------------------------------ 5 ------------------------------------ */

    static void everyInstrument(Game g) {
        out.println("--- 5. every instrument counts, the sovereign does not ---");
        Bank bank = g.getBank();
        LargeExposures lg = bank.largeExposures();
        BusinessDebtManager credit = credit(g);
        check("the city's bank is wired to the exposures by the founding", lg.wired());
        check("...with the dial off, as a new city is", bank.rules().get(BankRules.Dial.LARGE_EXPOSURE) == BankRules.LARGE_EXPOSURE_DEFAULT);
        boolean sameAll = true, ledger = true;
        double loans = 0, bonds = 0;
        int owing = 0;
        for (String s : LargeExposures.INDUSTRIES.keySet()) {
            double loan = Math.max(0, credit.getUninsuredPrincipal(s)), bond = g.getBondMarket().bankCost(s);
            loans += loan;
            bonds += bond;
            if (loan + bond > 0) owing++;
            if (Math.abs(g.bankExposureOf(s) - (loan + bond)) > TOL) { sameAll = false; out.println("  " + s + ": " + g.bankExposureOf(s) + " against " + (loan + bond)); }
            if (Math.abs(lg.exposure(s) - g.bankExposureOf(s)) > TOL) ledger = false;
        }
        out.printf("  after %d months the bank is owed %.2f in uninsured loans and holds %.2f of bonds at cost, from %d industries; Tier 1 %.2f%n",
                g.getMonth(), loans, bonds, owing, lg.tierOne());
        check("the exposure of every industry is its uninsured loans and the bonds of it the bank holds at cost", sameAll);
        check("...and the ledger reads that figure", ledger);

        String s = Sectors.AUTOMOTIVE;
        double before = g.bankExposureOf(s);
        credit.issueLoan(s, WRITTEN_FACE, g.getMonth());
        check("a loan written by the debt manager raises the industry's exposure by its face", Math.abs(g.bankExposureOf(s) - before - WRITTEN_FACE) <= TOL);

        String home = Sectors.REAL_ESTATE;
        double exposure = g.bankExposureOf(home), book = credit.getLoanPrincipal(home), insured = credit.getInsuredPrincipal(home);
        Mortgage m = credit.issueMortgage(home, MORTGAGE_SHORTFALL, g.getMonth());
        check("fixture: an insured mortgage is written, and is in the industry's loan book", m.isInsured()
                && credit.getInsuredPrincipal(home) > insured + TOL && credit.getLoanPrincipal(home) > book + TOL);
        check("an insured mortgage does not move the exposure: it is the treasury's", Math.abs(g.bankExposureOf(home) - exposure) <= TOL);

        BankRules.Dial dial = BankRules.Dial.LARGE_EXPOSURE;
        bank.rules().set(dial, LargeExposures.BASEL_LIMIT);
        check("with the limit on, the city is granted whatever it asks", lg.applies(Sectors.AUTOMOTIVE)
                && lg.grant(Sectors.CITY, 1e9) == 1e9 && lg.room(Sectors.CITY) == Double.POSITIVE_INFINITY);
        check("...and the households, and the utilities", lg.grant(Sectors.HOUSEHOLDS, 1e9) == 1e9 && lg.grant(Sectors.UTILITY, 1e9) == 1e9);
        check("...and none of the three is in the table", !LargeExposures.INDUSTRIES.containsKey(Sectors.CITY)
                && !LargeExposures.INDUSTRIES.containsKey(Sectors.HOUSEHOLDS) && !LargeExposures.INDUSTRIES.containsKey(Sectors.UTILITY));
        bank.rules().set(dial, BankRules.LARGE_EXPOSURE_DEFAULT);
    }

    /* ------------------------------------ 6 ------------------------------------ */

    /** What section 6 chose and found, for section 7. */
    record Gate(String sector, double dial, double project, double asked, boolean ok) { }

    static Gate theGate(Game g) {
        out.println("--- 6. the gate refuses before anybody spends ---");
        Bank bank = g.getBank();
        LargeExposures lg = bank.largeExposures();
        BusinessDebtManager credit = credit(g);
        BankRules.Dial dial = BankRules.Dial.LARGE_EXPOSURE;
        int month = g.getMonth();
        bank.rules().set(dial, BankRules.LARGE_EXPOSURE_DEFAULT);

        List<String> owing = bySmallestFirm(g);
        if (owing.isEmpty()) {
            out.println("  nobody owes the bank anything in the town: an Automotive loan is written for it to be owed something");
            credit.issueLoan(Sectors.AUTOMOTIVE, lg.tierOne(), month);
            owing = bySmallestFirm(g);
        }
        String sector = null;
        double x = 0, room = 0;
        for (String s : owing) {
            double project = fundable(g, s), borrow = credit.borrowingRoom(s);
            out.printf("  %s: its largest firm owes %.2f; a project of %.2f is fundable, and it may borrow %.2f%n", s, lg.owed(first(s)), project, borrow);
            if (sector == null && project > 0 && borrow > 0) { sector = s; x = project; room = borrow; }
        }
        check("fixture: an industry the bank is owed something by, that may borrow and be lent a project at dial 0", sector != null);
        if (sector == null) return new Gate(null, 0, 0, 0, false);
        double asked = ASKED_SHARE * room, till = -asked * (1 - Bank.LOAN_FEE);
        double v = justUnder(g, sector);
        out.printf("  gate on %s: project %.2f, shortfall asked %.2f, dial %.6f of Tier 1 %.2f; its largest firm owes %.2f%n",
                sector, x, asked, v, lg.tierOne(), lg.owed(first(sector)));
        check("fixture: at dial 0 nothing has been refused in the industry", credit.getLargeExposureRefused(sector) == 0);

        bank.rules().set(dial, v);
        double limit = lg.limitAmount(), top = lg.owed(first(sector));
        check("fixture: the dial is set so that the industry's largest firm stands over the limit", v > 0 && top > limit);

        // REV-LE1: one firm at its limit leaves the industry the room of its others, as book() splits a loan.
        double[] h = lg.headroom(sector), d = LargeExposures.demandShares(sector);
        double others = 0, leastOverDemand = Double.POSITIVE_INFINITY;
        for (int i = 0; i < h.length; i++) {
            if (!(d[i] > 0)) continue;
            if (i > 0) others += h[i];
            leastOverDemand = Math.min(leastOverDemand, h[i] / d[i]);
        }
        double industryRoom = lg.room(sector), within = Math.min(x, HALF_ROOM * industryRoom);
        out.printf("  the industry's room under the limit %.2f: its largest firm none, its others %.2f; a project of %.2f within it%n",
                industryRoom, others, within);
        check("one firm over the limit leaves the industry its other firms' room", h[0] == 0 && industryRoom > 0
                && Math.abs(industryRoom - others) <= TOL);
        check("...where the least headroom over demand, the test this replaced, left nothing: one firm's limit was the industry's",
                leastOverDemand == 0);
        check("a project the other firms have room for is funded", within > 0 && credit.canFundProject(sector, within));
        check("...and the limit refused it nothing", credit.getLargeExposureRefused(sector) == 0 && !credit.wasProjectRefusedForLimit(sector));
        check("...an interim loan of its size is not refused for the limit", !BusinessDebtManager.INTERIM_LARGE_EXPOSURE.equals(
                credit.interimRefusal(sector, 0, within, 0, 0)));

        double low = v;
        int lowered = 0;
        for (; lowered < MAX_LOWERINGS && lg.room(sector) >= x; lowered++) bank.rules().set(dial, low *= LOWER_DIAL);
        double tight = lg.room(sector);
        out.printf("  the dial at %.8f, lowered %d time(s): the industry's room %.2f against the project %.2f%n", low, lowered, tight, x);
        check("fixture: a lower dial leaves the industry less room than the project", tight < x);
        check("a project above the industry's room is not funded", !credit.canFundProject(sector, x));
        check("...the lender says the limit", credit.wasProjectRefusedForLimit(sector));
        double refusedByProject = credit.getLargeExposureRefused(sector);
        check("...and counts as refused what is past the room", Math.abs(refusedByProject - (x - tight)) <= TOL);
        for (int i = 0; i < ASKED_AGAIN; i++) credit.canFundProject(sector, x);
        check("...once, however often the order is asked again (its halves, canBorrow(), its plan)",
                credit.getLargeExposureRefused(sector) == refusedByProject);
        check("the bank lends less of the project than it is asked", credit.projectLoanRoom(sector, x) < x);
        check("...and the gate grants less than the project's size", lg.grant(sector, x) < x);
        check("the interim lender refuses a loan past the room, and says the limit", BusinessDebtManager.INTERIM_LARGE_EXPOSURE.equals(
                credit.interimRefusal(sector, 0, x, 0, 0)));

        bank.rules().set(dial, v);
        double granted = lg.grant(sector, asked), refusedBefore = credit.getLargeExposureRefused(sector);
        double exposureBefore = g.bankExposureOf(sector);
        double lent = credit.coverShortfall(sector, till, 0, month);
        check("a shortfall loan with the till negative lends no more than the gate grants", lent <= granted + TOL);
        check("...less than it was asked, and more than nothing", lent < asked - TOL && lent > 0);
        check("...and the reason is kept: the limit", credit.getShortReason(sector) == BusinessDebtManager.ShortReason.LARGE_EXPOSURE);
        check("...the refusal counted is what the sector was not lent", Math.abs(credit.getLargeExposureRefused(sector) - refusedBefore - (asked - lent)) <= TOL);
        check("...and the bank's exposure grew by what it lent and no more", Math.abs(g.bankExposureOf(sector) - exposureBefore - lent) <= TOL);
        check("...none of it the largest firm's", lg.owed(first(sector)) <= top + TOL);

        // Lend while the other firms are still within the limit. The off-dial loan below can put them over it;
        // switching the dial back on does not extinguish that debt, and a later loan cannot undo it.
        // Reserve the whole off-dial request: it can consume at most that much room, leaving section 7 a loan to save.
        double unreserved = lg.room(sector) - asked;
        check("fixture: the industry has room beyond the later off-dial loan", unreserved > 0);
        double lentTo = Math.min(within, HALF_ROOM * unreserved), firstBefore = lg.owed(first(sector)), exposureNow = g.bankExposureOf(sector);
        boolean othersStartUnder = true;
        for (int k = 2; k <= LargeExposures.REST; k++) othersStartUnder &= lg.groupOwed(new LargeExposures.Borrower(sector, k)) <= lg.limitAmount() + EPS;
        check("fixture: the other three largest groups start within the limit", othersStartUnder);
        check("fixture: the industry has room for a project after the shortfall loans", lentTo > 0 && credit.canFundProject(sector, lentTo));
        credit.issueLoan(sector, lentTo, month);
        boolean othersUnder = true;
        for (int k = 2; k <= LargeExposures.REST; k++) othersUnder &= lg.groupOwed(new LargeExposures.Borrower(sector, k)) <= lg.limitAmount() + TOL;
        out.printf("  lent the industry %.2f within its room: its largest firm owed %.2f, now %.2f%n", lentTo, firstBefore, lg.owed(first(sector)));
        check("the loan within the room enters the book", Math.abs(g.bankExposureOf(sector) - exposureNow - lentTo) <= TOL);
        check("...none of it the firm at its limit's", Math.abs(lg.owed(first(sector)) - firstBefore) <= TOL);
        check("...and none of its other three largest past the limit", othersUnder);

        bank.rules().set(dial, BankRules.LARGE_EXPOSURE_DEFAULT);
        check("the dial back at 0: the project is funded", credit.canFundProject(sector, x));
        check("...the bank lends the whole of it", credit.projectLoanRoom(sector, x) >= x - TOL);
        check("...the gate grants what is asked", lg.grant(sector, x) == x && lg.room(sector) == Double.POSITIVE_INFINITY);
        check("...the interim lender does not say the limit", !BusinessDebtManager.INTERIM_LARGE_EXPOSURE.equals(credit.interimRefusal(sector, 0, x, 0, 0)));
        double refusedOff = credit.getLargeExposureRefused(sector);
        double lentOff = credit.coverShortfall(sector, till, 0, month);
        out.printf("  at dial 0 the shortfall loan lent %.2f of the %.2f asked; its reason is %s%n", lentOff, asked, credit.getShortReason(sector));
        check("...a shortfall loan lends what it is asked", Math.abs(lentOff - asked) <= TOL);
        check("...refuses nothing, and does not say the limit", credit.getLargeExposureRefused(sector) == refusedOff
                && credit.getShortReason(sector) != BusinessDebtManager.ShortReason.LARGE_EXPOSURE);

        bank.rules().set(dial, v);
        check("fixture: the reserved room leaves section 7 a loan through the gate", lg.room(sector) > 0);
        bank.rules().set(dial, BankRules.LARGE_EXPOSURE_DEFAULT);
        return new Gate(sector, v, x, asked, true);
    }

    /* ------------------------------------ 7 ------------------------------------ */

    static double farthest(LargeExposures a, LargeExposures b) {
        double worst = 0;
        for (String s : LargeExposures.INDUSTRIES.keySet()) {
            double[] x = a.held(s), y = b.held(s);
            for (int i = 0; i < x.length; i++) worst = Math.max(worst, Math.abs(x[i] - y[i]));
        }
        return worst;
    }

    static double offTheSizes(LargeExposures a) {
        double worst = 0;
        for (String s : LargeExposures.INDUSTRIES.keySet()) {
            double[] x = a.held(s), d = LargeExposures.demandShares(s);
            for (int i = 0; i < x.length; i++) worst = Math.max(worst, Math.abs(x[i] - d[i]));
        }
        return worst;
    }

    static void saved(Game g, Gate gate) throws Exception {
        out.println("--- 7. saved ---");
        if (!gate.ok()) { check("fixture: section 6 found an industry to lend through the gate", false); return; }
        Bank bank = g.getBank();
        LargeExposures lg = bank.largeExposures();
        BankRules.Dial dial = BankRules.Dial.LARGE_EXPOSURE;
        bank.rules().set(dial, gate.dial());
        double lent = credit(g).coverShortfall(gate.sector(), -gate.asked() * (1 - Bank.LOAN_FEE), 0, g.getMonth());
        double moved = offTheSizes(lg);
        out.printf("  lent %.2f through the gate; the ledger is %.6f off its size shares%n", lent, moved);
        check("fixture: lending through the gate has moved the ledger off the size shares", lent > 0 && moved > 1e-6);

        boolean[] wrote = {false};
        BankRulesCheck.silently(() -> wrote[0] = g.saveGame(GameFiles.AUTOSAVE_SLOT, "LE1 scratch").ok);
        g.awaitSaves();
        check("fixture: the city is written to its scratch folder", wrote[0]);
        GameFiles files = g.getGameFiles();
        JsonObject written = JsonParser.parseString(Files.readString(files.saveFile(GameFiles.AUTOSAVE_SLOT))).getAsJsonObject();
        check("the save carries the ledger's key", written.has("largeExposures") && !written.get("largeExposures").isJsonNull());

        Game loaded = new Game(files);
        BankRulesCheck.silently(() -> loaded.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        LargeExposures back = loaded.getBank().largeExposures();
        check("the dial comes back", Math.abs(loaded.getBank().rules().get(dial) - gate.dial()) <= EPS);
        check("...and every industry's borrowers' shares come back", farthest(lg, back) <= EPS);
        check("...the ledger moved off the size shares is the one that came back", offTheSizes(back) > 1e-6);
        loaded.awaitSaves();

        written.remove("largeExposures");
        Files.writeString(files.saveFile(GameFiles.AUTOSAVE_SLOT), written.toString());
        Game legacy = new Game(files);
        BankRulesCheck.silently(() -> legacy.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        LargeExposures old = legacy.getBank().largeExposures();
        check("a save without the key loads with every industry at its size shares", offTheSizes(old) <= EPS);
        check("...the dial still comes back from its own key", Math.abs(legacy.getBank().rules().get(dial) - gate.dial()) <= EPS);
        legacy.awaitSaves();
        bank.rules().set(dial, BankRules.LARGE_EXPOSURE_DEFAULT);
    }

    /* ------------------------------------ 8 ------------------------------------ */

    /** The money audits a playtest holds a month to: the pools' and the households', each to a cent or a part in ten million. */
    static boolean moneyHolds(Game g) {
        MoneyAudit.Result pools = g.getLastMoneyAudit();
        MoneyAudit.Households homes = g.getLastHouseholdsAudit();
        return pools != null && BankRulesCheck.moneyExact(g) && homes != null
                && (Math.abs(homes.residual) <= MoneyAudit.CENT || homes.relative() <= 1e-7);
    }

    static void moneyIdentity() {
        out.println("--- 8. the money identity, the limit binding ---");
        Game g = BankRulesCheck.windowTown("le1-binding", TOWN_MONTHS);
        Bank bank = g.getBank();
        LargeExposures lg = bank.largeExposures();
        List<String> owing = bySmallestFirm(g);
        check("fixture: after the town's first months the bank is owed something by an industry", !owing.isEmpty());
        if (owing.isEmpty()) return;
        String binding = owing.get(0);
        double v = justUnder(g, binding);
        bank.rules().set(BankRules.Dial.LARGE_EXPOSURE, v);
        out.printf("  limit %.6f of Tier 1, set under %s's largest firm, which owes %.2f of the %.2f the limit allows%n",
                bank.rules().get(BankRules.Dial.LARGE_EXPOSURE), binding, lg.owed(first(binding)), lg.limitAmount());
        check("fixture: that firm stands over the limit", lg.owed(first(binding)) > lg.limitAmount());
        int audited = 0, refusedMonths = 0, held = 0;
        double refused = 0;
        for (int i = 0; i < BINDING_MONTHS; i++) {
            BankRulesCheck.month(g);
            if (moneyHolds(g)) held++;
            audited++;
            double r = totalRefused(g);
            if (r > 0) refusedMonths++;
            refused += r;
        }
        out.printf("  months the limit refused something: %d of %d; refused in all %.2f%n", refusedMonths, audited, refused);
        check("every month of the town played with the limit binding keeps its money", held == audited && audited == BINDING_MONTHS);
        check("the limit refused something in the months played", refusedMonths > 0);
    }

    /* ------------------------------------ 9 ------------------------------------ */

    /** What the bank bid this month for one bond, in money: its resting bids at their prices and what it bought. */
    static double bankBid(BondMarket bm, CorporateBond b, double costBefore) {
        double cash = b.bankCost() - costBefore;
        for (OrderBook.Order o : bm.bookOf(b).bids()) if (BondMarket.BANK.equals(o.who())) cash += o.quantity() * o.price();
        return cash;
    }

    static void bondDesk() {
        out.println("--- 9. the bond desk bids an issuer's bonds together, and asks the room again at the fill ---");
        Bank bank = BankCheck.lentOut(DESK_CAPITAL, DESK_BOOK);
        BondMarket bm = new BondMarket();
        bm.attach(BondCheck.readings(false), null, bank, null, null);
        String issuer = Sectors.AUTOMOTIVE;
        CorporateBond a = new CorporateBond(1, issuer, DESK_FACE, .06, 0, CorporateBond.TERM_MONTHS),
                b = new CorporateBond(2, issuer, DESK_FACE, .06, 0, CorporateBond.TERM_MONTHS);
        BondMarket.State s = new BondMarket.State();
        s.bonds = new ArrayList<>(List.of(a, b));
        s.nextId = 3;
        bm.restore(s);
        CorporateBond first = bm.getBonds().get(0), second = bm.getBonds().get(1);
        Map<String, Double> loans = new HashMap<>();
        LargeExposures lg = bank.largeExposures();
        lg.setExposure(x -> loans.getOrDefault(x, 0.0) + bm.bankCost(x));
        bank.rules().set(BankRules.Dial.LARGE_EXPOSURE, DESK_DIAL);
        double room = lg.room(issuer);
        out.printf("  the bank: equity %.2f against a target of %.2f, %.0f branch(es); %s's room under the limit %.2f, each bond %.2f face%n",
                bank.equity(), bank.targetEquity(), bank.getBranches(), issuer, room, DESK_FACE);
        check("fixture: a bank over its target, with a branch, the limit on and the issuer's room far under one bond",
                bank.equity() >= bank.targetEquity() && bank.getBranches() > 0 && lg.applies(issuer) && room > 0 && room < DESK_FACE / 4);

        double costA = first.bankCost(), costB = second.bankCost();
        bm.takeMonth(1);
        double bidA = bankBid(bm, first, costA), bidB = bankBid(bm, second, costB);
        out.printf("  the bank bid %.2f for the first bond and %.2f for the second, %.2f together against the room %.2f%n",
                bidA, bidB, bidA + bidB, room);
        check("fixture: the bank bids for the issuer's bonds", bidA + bidB > 0);
        check("its bids for one issuer's two bonds together are no more than the industry's room", bidA + bidB <= room + TOL);
        check("...the first bond's bid the room the grant leaves, the second's nothing more", Math.abs(bidA - room) <= TOL && bidB <= TOL);

        // Other lending takes most of the room before a seller meets the resting bid: the fill asks the room again.
        double taken = ROOM_TAKEN * room;
        lg.book(issuer, taken);
        loans.merge(issuer, taken, Double::sum);
        double left = lg.room(issuer), cap = lg.limitAmount();
        check("fixture: the loan took its share of the room, the bid still resting for more than is left",
                Math.abs(left - (room - taken)) <= TOL && bidA > left + TOL);
        first.world = DESK_FACE;
        double before = first.bankCost();
        bm.tradeForCheck(first, BondMarket.WORLD, OrderBook.Side.SELL, BondMarket.PRICE_TICK, DESK_FACE);
        double bought = first.bankCost() - before;
        boolean under = true;
        for (int k = 1; k <= LargeExposures.REST; k++) under &= lg.groupOwed(new LargeExposures.Borrower(issuer, k)) <= cap + TOL;
        out.printf("  the world sold into the resting bid: the bank bought %.2f of the %.2f left (it bid %.2f)%n", bought, left, bidA);
        check("a resting bid filled after other lending took the room buys no more than the room left", bought <= left + TOL);
        check("...and buys that, not nothing", bought >= left - TOL);
        check("...no firm of the issuer's industry past the limit", under);
    }

    /* --------------------------------- the figure --------------------------------- */

    static void mainFigure() {
        out.println("--- the figure for the notes: " + MAIN_MONTHS + " months, the dial off ---");
        Game g = BankRulesCheck.windowTown("le1-main", 0);
        LargeExposures lg = g.getBank().largeExposures();
        double ownBest = 0, groupBest = 0, restBest = 0;
        String ownName = "-", groupName = "-", restName = "-";
        int ownMonth = 0, groupMonth = 0, restMonth = 0;
        for (int i = 0; i < MAIN_MONTHS; i++) {
            BankRulesCheck.month(g);
            double t1 = lg.tierOne();
            if (!(t1 > 0)) continue;
            for (String s : LargeExposures.INDUSTRIES.keySet()) {
                for (int r = 1; r <= LargeExposures.REST; r++) {
                    LargeExposures.Borrower b = new LargeExposures.Borrower(s, r);
                    double own = lg.owed(b) / t1, group = lg.groupOwed(b) / t1;
                    LargeExposures.Link l = LargeExposures.groupOf(b);
                    if (own > ownBest) { ownBest = own; ownName = b.name(); ownMonth = g.getMonth(); }
                    if (group > groupBest) { groupBest = group; groupName = l == null ? b.name() : l.group(); groupMonth = g.getMonth(); }
                }
                double rest = LargeExposures.demandShares(s)[LargeExposures.REST];
                double largest = rest > 0 ? lg.owed(new LargeExposures.Borrower(s, 0)) * LargeExposures.restLargest(s) / rest / t1 : 0;
                if (largest > restBest) { restBest = largest; restName = s + "'s largest other firm"; restMonth = g.getMonth(); }
            }
        }
        out.printf("FIGURE largest borrower: %.4f of Tier 1 (%s, month %d); largest group: %.4f (%s, month %d); largest of the other firms: %.4f (%s, month %d); Basel's limit %.2f%n",
                ownBest, ownName, ownMonth, groupBest, groupName, groupMonth, restBest, restName, restMonth, LargeExposures.BASEL_LIMIT);
    }

    public static void main(String[] args) throws Exception {
        premise();
        offByDefault();
        repeatedTickets();
        linkedFirms();
        // The first town is written into (a loan, a mortgage), which spends the month's project room: the gate gets a town of its own.
        Game written = BankRulesCheck.windowTown("le1-instruments", TOWN_MONTHS);
        everyInstrument(written);
        written.awaitSaves();
        Game town = BankRulesCheck.windowTown("le1-gate", TOWN_MONTHS);
        Gate gate = theGate(town);
        saved(town, gate);
        town.awaitSaves();
        moneyIdentity();
        bondDesk();
        mainFigure();
        out.printf("LargeExposureCheck: %d assertions, %d failures%n", checks, fails);
        System.exit(fails);
    }
}
