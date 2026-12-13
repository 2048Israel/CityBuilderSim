package ham.citybuildersim;

import ham.citybuildersim.HomeMarket.Closed;
import ham.citybuildersim.HomeMarket.Cohort;
import ham.citybuildersim.HomeMarket.Kind;
import ham.citybuildersim.HomeMarket.Listing;
import ham.citybuildersim.Household.HomeKey;
import ham.citybuildersim.Household.HomePosition;
import ham.citybuildersim.HouseholdBalance.HomeFlow;
import ham.citybuildersim.HousingInventory.Key;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * A lot's sale takes its rows whole, oldest first (WRS1, HomeMarket.sellLot()): the rows of one seller kind and class at one ask are sold in the
 * order they have been listed longest; the rows the sale reaches past are sold whole and leave the book; the rows it ends in, listed as many
 * months as each other, share what is left pro rata to their homes; each row sold is paid its homes at its own ask, and a row the sale does
 * not reach is not touched. And a seller who must sell is cut to the market (WRS1, HomeMarket.markAsksDown()): at the month's markdown a row of an
 * estate, an outbound, a default, a spare home or a trade never asks over the class's quote read down to the grid, and never rises; but a spare
 * home's owners and a trader live on and nobody has defaulted, so their row is cut no lower than what its homes owe (REV-WRS1, owesPoint()).
 *
 * WHY: a city's rows grew with its age, not its homes: SSP1's KeptCheck city held 143,312 rows for 864 homes at month 1,224. A sale that took a
 * share of every row (pro rata to homes) never emptied one, so a seller kept a row for every spell of its homes unsold; and in a falling market
 * each row stayed on its own schedule over the market, unsold, while each month's fresh homes entered under it as a row of their own (KeptCheck's
 * city on the laptop: main 50,750 rows at month 1,229 at a median 2.0 times the quote; a twin with whole rows alone 143,837 at month 1,129 at 11.8
 * times), so whole rows alone did not bound them. A seller who must sell does not hold out over the market.
 *
 * What this has to prove (the brief of WRS1):
 *  1. a lot of five rows from five cells, listed four, three, two, one and no months, sold less than its rows and more than its oldest: the oldest
 *     rows the sale reaches past are gone, the row it ends in sold the rest, every row it did not reach keeps its homes, balance, owed claims, months
 *     listed and ask to the bit; and the same again for a second sale. This FAILS on main's pro rata, where every row shrank and none emptied;
 *  2. two rows listed as many months, the sale ending in them: each sells the same share of its homes and both stay; and the same book with its
 *     rows in the reverse order sells each row the same homes: no seller goes first by the rows' order;
 *  3. every price kept: each row sold is paid its homes times its own ask, read per row in the defaulted cells' savings; the lot's ask is each row's
 *     to the bit, and no row's ask in the whole book moved through the sale;
 *  4. the homes sold are main's, given the same buyers: a city whose lot is five rows and a city whose lot is those rows' homes and claims as one row
 *     close the same homes, value, loan, premium, tax and down payment, to Real Estate and to a household, and make the class the same trade;
 *     and what the rows sold adds to what was bought;
 *  5. money is conserved: what the buyer paid is what the sellers booked (the claims paid and the nets), for an estate's, a default's and an
 *     outbound's lot, rows with loans and claims, with none, and one whose loan is over its price, sold to Real Estate and to a household;
 *  6. an old save's many rows empty as they sell: sixty-four rows of one lot in eight ages, saved and loaded, then ten months of sales and
 *     months: the rows never rise in number, each month's emptied rows are the oldest, and once the sales have taken as many homes as the oldest
 *     rows held those rows are gone;
 *  7. the market cut: rows of each of the five kinds a seller who must sells by (an estate's, an outbound's, a default's, a spare home's and a
 *     trade's), put up at a held quote, then the quote 30% down and held, one month: every row that stood over the new market point asks exactly
 *     the class's quote read down to the grid, to the bit; a row under it stepped one point down, uncut; no row's ask rose; an exit over the market
 *     keeps its own schedule, uncut; the asked value's fall is the month's markdown flow; no money moved; and the cut lands on the market's
 *     point, never on another row's ask. This FAILS on main, where the rows stay over the market;
 *  8. a falling market keeps a seller's rows few: one seller taking in homes every month for 24 months while the held quote falls 4% a month
 *     (faster than the markdown) holds at most JOIN_STEPS + 1 rows at the end, each at or under the market, and every home. On main it held a
 *     row a month, 24;
 *  9. down only: after the cut, the held quote raised 20% a month for six months lifts no row's ask in any month, the rows step down their
 *     schedule from the cut point, and the months listed are kept through the cut;
 * 10. a seller who lives on (REV-WRS1): a spare home's and a trader's rows under their loans, over the market the month falls to, are cut no
 *     lower than the least point of the grid that pays what each home will owe at its next sale, and never over their schedule; a deeper one keeps
 *     its schedule; an estate's and a default's rows under water alike are cut to the market; and each of the first two, sold whole at its ask after
 *     the month's accrual, is not sold short: nothing from its owners' savings, nothing owed still. This FAILS without HomeMarket.owesPoint().
 * 11. two of one seller's asks survive a rising market, then meet within a discount band after a quote cycle; the price, age, homes and claims
 *     of the meeting hold through a save and the next sale, while another cell, insurance or an owner's debt keeps its own row.
 * 12. a row with a discount already taken stays within the same allowance through a second possible meeting, including after reload;
 * 13. fresh homes keep a quote cycle of their own schedule, even after joining an older row whose average age already exceeds that cycle;
 * 14. a trade arriving after listing finishes a quote cycle of actual listings before the row it joined can meet a lower ask.
 *
 * The fixtures are built through the model: rows taken in (HomeMarket.takeIn()) month by month, a month between (HomeMarket.month(), listing them
 * and marking them down), with the class's quote held (as RES5Check.putUp() holds it) at the grid point the older rows have been marked down to, so
 * a fresh row enters at the older rows' ask: one lot, of rows of different cells and months listed. Nothing is set but that quote and, in
 * section 2's twin, the order of the book as a save holds it. Real Estate is the buyer of most sales (its cash set high), a household of some.
 * WRS1: every fixture holds the classes' quotes through its months (HomeMarket.holdQuotes(), again on section 6's reloaded twin: the switch is not
 * saved): the quote a fixture sets is the market its rows are built against, and unheld a quote set over the lender's value (ASK_OVER times it)
 * leans back about 8% within the month, so the market at the markdown would be far under the rows, and the cut would take them there.
 */
public class HomeRowsCheck {

    static int fails = 0;
    static int checks = 0;

    /** What the rows ask, in times the class's quote: over the lender's value, so Real Estate's month buys none of them while the rows are built. */
    static final double ASK_OVER = 50;
    /** The homes the households are given to hand to the sellers: a freehold class holds this many vacant (RES5Check.freehold()), and no fixture's rows come to more. */
    static final double TITLES = 20;
    /** Real Estate's cash for a sale: more than any lot here costs. */
    static final double RE_CASH = 1e8;
    /** What a figure may differ from its twin's before a check calls it moved: a rounding of the arithmetic. */
    static final double TOL = 1e-12;
    /** The households of each cell, and what each saves when a household buys (a seller's cell is given none: its receipts are then read whole). */
    static final double HOUSEHOLDS = 1000, RICH_SAVINGS = 1e6;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        System.out.printf("%-130s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double got, double want, double rel) {
        check(String.format("%s (%.12g, want %.12g)", label, got, want), Math.abs(got - want) <= rel * Math.max(1, Math.abs(want)));
    }

    static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    public static void main(String[] args) {
        section("1. a lot's sale takes its oldest rows whole and ends in the next; the rows it does not reach are not touched, to the bit");
        wholeRows();
        section("2. rows listed as many months share what the sale leaves them, alike, whichever the book lists first");
        ties();
        section("3. every price kept: each row sold is paid its homes at its own ask, and no ask in the book moves");
        prices();
        section("4. the homes sold are main's: four rows and the same homes as one row close the same, to Real Estate and to a household");
        twins();
        section("5. money is conserved: what the buyer paid is what the sellers booked, claims and nets, for every seller kind");
        money();
        section("6. an old save's sixty-four rows empty as they sell: the oldest first, never more rows, and the homes sold are the rows gone");
        oldBook();
        section("7. the market cut: a row of a seller who must never asks over the market, to the bit; under it keeps its schedule, an exit is not cut");
        marketCut();
        section("8. a falling market keeps a seller's rows few: its homes all there, at or under the market, at most JOIN_STEPS + 1 rows");
        fallingMarket();
        section("9. down only: a quote raised 20% a month lifts no row's ask, the rows step down from the cut point, and their months listed run on");
        downOnly();
        section("10. a seller who lives on: a spare home's or a trader's row under its loan is never cut below what it owes, and its sale is never short");
        livesOn();
        section("11. seasoned rows of one seller under the market meet, with their money, floor and saved book intact");
        seasonedRows();
        section("12. a second meeting cannot spend the discount already taken at the first");
        cumulativeDiscount();
        section("13. intake keeps its own quote cycle even when it joins an older row at the same price");
        freshInAnOldRow();
        section("14. a trade joining a row after listing begins its quote cycle at the next listing");
        tradeAfterListing();
        System.out.println();
        System.out.println(checks + " checks, " + fails + " failed");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ================ fixtures ================ */

    /**
     * One row to take in: its seller kind, the month it comes in (0 the first), the cell it comes from (an outbound's none), its homes, whether its
     * loan is insured, and its claims as multiples of the lot's ask per home: the loan a home, and what is owed in all on the row's homes.
     */
    record Row(Kind kind, int month, int cell, double homes, boolean insured, double loan, double owedLoan, double owedFee, double owedTax, double owedCost) {
        static Row plain(Kind kind, int month, int cell, double homes) { return new Row(kind, month, cell, homes, false, 0, 0, 0, 0, 0); }
        /** A row with a loan and a month of each claim, each the more for k, so no two rows' claims are alike. */
        static Row owing(Kind kind, int month, int cell, double homes, boolean insured, double k) {
            return new Row(kind, month, cell, homes, insured, .4 + .03 * k, .01 * k, .002 * k, .004 * k, .006 * k);
        }
    }

    /** A home city, a freehold class, its cells (each of a thousand households) and the grid point the first rows ask. */
    static final class Book {
        final Game g;
        final HomeMarket hm;
        final Key key;
        final double rate;
        final List<Household> cells = new ArrayList<>();
        final int n0;

        /** A city loaded from a save, its class: no cells, and no titles handed out again. */
        Book(Game g, Key key) {
            this.g = g;
            this.hm = HomeMarketCheck.marketOf(g);
            this.hm.holdQuotes(true);                                  // WRS1: a reloaded twin holds its quotes again (the switch is not saved)
            this.key = key;
            this.rate = hm.rate(g, true);
            this.n0 = 0;
        }

        Book(Game g, Key key, boolean rich) {
            this.g = g;
            this.hm = HomeMarketCheck.marketOf(g);
            this.hm.holdQuotes(true);                                  // WRS1: the quote a fixture sets is the market, held through every month (see the header)
            this.key = key;
            this.rate = hm.rate(g, true);
            double price = HomeMarketCheck.classCapital(g, key);
            for (int i = 0; ; i++) {
                Household c = HomeMarketCheck.workingCell(g, i, HOUSEHOLDS, rich ? RICH_SAVINGS * price : 0);
                if (c == null) break;
                cells.add(c);
            }
            HomeMarketCheck.giveTitles(g, key, TITLES);
            this.n0 = hm.stepOf(hm.gridFloor(ASK_OVER * hm.quote(key)));
        }

        /** A row's cell as the market keys it: a working cell's, or past the cells there are a name no household answers to (section 6's); an outbound's none. */
        String cellName(Row r) { return r.kind() == Kind.OUTBOUND ? null : r.cell() < cells.size() ? cells.get(r.cell()).key() : "wrs1-cell-" + r.cell(); }
    }

    static Book book(String label, boolean rich, int cells) {
        Game g = RES5Check.city(label);
        HousingInventory.Stock s = RES5Check.freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return null; }
        Book b = new Book(g, s.key(), rich);
        if (b.cells.size() < cells) { check("fixture: " + cells + " cells of households (the city has " + b.cells.size() + ")", false); return null; }
        System.out.printf("   %s: %d cells, class %d/%s, rows ask the grid's point %d%n", label, b.cells.size(), s.key().recipe(), s.key().dwelling(), b.n0);
        return b;
    }

    /** Holds the class's quote, as a save would: the rows that come in next ask it (read down to the grid). */
    static void quote(Book b, double q) {
        HomeMarket.Snapshot sn = b.hm.snapshot();
        for (HomeMarket.ClassRow r : sn.classes) if (r.key().equals(b.key)) r.quote = q;
        b.hm.restore(sn);
    }

    /** Takes a row in, as a leaver's, an estate's or a default's homes come in: its claims in multiples of `ask`, the lot's ask per home. */
    static void takeIn(Book b, Row r, double ask) {
        takeIn(b, r, ask, 0);
    }

    static void takeIn(Book b, Row r, double ask, double lateShare) {
        HomeKey hk = new HomeKey(b.key.recipe(), b.key.dwelling(), r.insured());
        HomePosition p = HomeMarketCheck.totalPosition(r.homes(), ask, r.loan() * ask, b.rate, r.owedLoan() * ask * r.homes(), r.owedFee() * ask * r.homes(),
                r.owedTax() * ask * r.homes(), r.owedCost() * ask * r.homes());
        p.latePrincipal = lateShare * p.balance;
        p.lateRate = lateShare * p.rateWeight;
        b.hm.takeIn(b.g, List.of(new HomeFlow(b.cellName(r), hk, p)), r.kind());
    }

    /**
     * The rows built month by month: at month m the quote is held at the grid point the rows already in have been marked down to, and the rows of
     * month m come in at it; a month's market then lists and marks down every row. After `months` months every row asks the grid's point `months`
     * steps under the first, to the bit, and has been listed the months since it came in.
     */
    static void build(Book b, Row[] rows, int months) {
        double ask = b.hm.askAt(b.n0 - months);
        for (int m = 0; m <= months; m++) {
            quote(b, b.hm.askAt(b.n0 - m));
            for (Row r : rows) if (r.month() == m) takeIn(b, r, ask);
            if (m < months) b.hm.month(b.g);
        }
    }

    static boolean bits(double a, double b) { return Double.doubleToRawLongBits(a) == Double.doubleToRawLongBits(b); }

    static Cohort row(List<Cohort> rows, Kind kind, String cell, boolean insured) {
        for (Cohort c : rows) if (c.kind == kind && Objects.equals(c.cell, cell) && c.insured == insured) return c;
        return null;
    }

    static Cohort at(Book b, List<Cohort> rows, Row r) { return row(rows, r.kind(), b.cellName(r), r.insured()); }

    /** Two copies of a row alike in every figure, to the bit. */
    static boolean same(Cohort a, Cohort b) {
        return a != null && b != null && a.age == b.age && a.insured == b.insured && bits(a.homes, b.homes) && bits(a.basis, b.basis) && bits(a.balance, b.balance)
                && bits(a.rateWeight, b.rateWeight) && bits(a.owedLoan, b.owedLoan) && bits(a.owedFee, b.owedFee) && bits(a.owedTax, b.owedTax)
                && bits(a.owedCost, b.owedCost) && bits(a.lateLoan, b.lateLoan) && bits(a.lateRate, b.lateRate) && bits(a.lateInterest, b.lateInterest) && bits(a.ask, b.ask);
    }

    static Listing lot(Book b, Kind kind) { return HomeMarketCheck.listingOf(b.hm.list(b.g, b.hm.infos(b.g)), kind, b.key); }

    /** The book as built: every row in, its homes, its months listed (the months since it came in), one ask to the bit, and each kind's rows one lot. */
    static boolean fixture(String what, Book b, Row[] rows, int months) {
        List<Cohort> now = b.hm.cohorts();
        double ask = b.hm.askAt(b.n0 - months);
        boolean ok = now.size() == rows.length, ages = true, asks = true, homes = true, lots = true;
        Set<Kind> kinds = new LinkedHashSet<>();
        StringBuilder listed = new StringBuilder();
        for (Row r : rows) {
            kinds.add(r.kind());
            Cohort c = at(b, now, r);
            if (c == null) { ok = false; continue; }
            ages &= c.age == months - r.month();
            asks &= bits(c.ask, ask);
            homes &= Math.abs(c.homes - r.homes()) <= TOL * r.homes();
            listed.append(c.age).append(' ');
        }
        for (Kind k : kinds) {
            int n = 0;
            for (Row r : rows) if (r.kind() == k) n++;
            Listing l = lot(b, k);
            lots &= l != null && l.cohorts.size() == n && bits(l.price, ask);
        }
        System.out.printf("   %s: %d rows, months listed %s, every ask %.9g%n", what, now.size(), listed.toString().trim(), ask);
        check(what + ": every row is in at its homes, listed the months since it came in, all at one ask to the bit, a seller kind's rows one lot",
                ok && ages && asks && homes && lots && b.hm.flow(HomeMarket.BOUGHT_HOMES) == 0);
        return ok && ages && asks && homes && lots;
    }

    /** What the sellers book of a sale: the claims they were paid and the nets they were left, less what their owners paid in from their savings. */
    static double booked(HomeMarket hm) {
        return hm.flow(HomeMarket.CLAIM_TAX) + hm.flow(HomeMarket.CLAIM_INTEREST) + hm.flow(HomeMarket.CLAIM_PRINCIPAL) + hm.flow(HomeMarket.CLAIM_FEES)
                + hm.flow(HomeMarket.CLAIM_COSTS) + hm.flow(HomeMarket.NET_HEIRS) + hm.flow(HomeMarket.NET_DEFAULTED) + hm.flow(HomeMarket.NET_SPARE)
                + hm.flow(HomeMarket.NET_TRADE) + hm.flow(HomeMarket.NET_OUTBOUND) - hm.flow(HomeMarket.SPARE_FROM_SAVINGS);
    }

    /** A sale as it was made: what closed, the lot's ask, the book before and after, Real Estate's cash fall and what the sellers booked. */
    record Sale(Closed closed, double ask, List<Cohort> before, List<Cohort> after, double reFall, double booked) { }

    /** A lot of a kind sold q homes, to Real Estate (buyer null: its cash set high) or to a household cell (the first tier, the bank given room). Null if there is no lot. */
    static Sale sell(Book b, Kind kind, double q, String buyer) {
        EconomyManager em = b.g.getEconomyManager();
        String re = b.g.getSectors().realEstate().key();
        em.setSectorCash(re, RE_CASH);
        Listing l = lot(b, kind);
        if (l == null) { check("fixture: a lot of " + kind, false); return null; }
        if (buyer != null) HomeMarketCheck.bankRoom(b.g, 10 * l.price * q);
        List<Cohort> before = b.hm.cohorts();
        double cash0 = em.getSectorCash(re), booked0 = booked(b.hm);
        Closed c = b.hm.close(b.g, l, q, buyer, 0);
        return new Sale(c, l.price, before, b.hm.cohorts(), cash0 - em.getSectorCash(re), booked(b.hm) - booked0);
    }

    static double total(List<Cohort> rows) { double t = 0; for (Cohort c : rows) t += c.homes; return t; }

    /** The homes the rows lost in a sale, summed. */
    static double lost(Sale s) { return total(s.before()) - total(s.after()); }

    /* ================ 1 ================ */

    /**
     * Five rows of one lot (an estate's, five cells, listed four, three, two, one and no months, each with its own loan and claims), then two sales
     * to Real Estate, each reaching past some rows and ending in the next. The book is built through the model (build()). On main's pro rata every
     * row of the lot sold a share, so the oldest row would stay with its homes cut, and the checks that it is gone and that the rows after the
     * one the sale ends in are untouched, to the bit, would fail.
     */
    static void wholeRows() {
        Book b = book("wrs1-whole-rows", false, 5);
        if (b == null) return;
        Row[] rows = {Row.owing(Kind.ESTATE, 0, 0, 3.0, true, 1), Row.owing(Kind.ESTATE, 1, 1, 2.0, false, 2), Row.owing(Kind.ESTATE, 2, 2, 2.5, true, 3),
            Row.owing(Kind.ESTATE, 3, 3, 4.0, false, 4), Row.owing(Kind.ESTATE, 4, 4, 1.5, true, 5)};
        build(b, rows, 4);
        if (!fixture("an estate's lot of five rows", b, rows, 4)) return;
        // the first sale: the oldest row whole and half the next
        double q1 = rows[0].homes() + .5 * rows[1].homes();
        Sale s1 = sell(b, Kind.ESTATE, q1, null);
        if (s1 == null) return;
        check("the sale closes its homes, none more or less", s1.closed().homes() == q1);
        check("the oldest row, the sale reaches past, is gone from the book", at(b, s1.after(), rows[0]) == null && s1.after().size() == rows.length - 1);
        Cohort second = at(b, s1.after(), rows[1]), second0 = at(b, s1.before(), rows[1]);
        if (second == null) { check("the row it ends in is still there", false); return; }
        check("the row it ends in is still there, listed the months it was", second != null && second.age == second0.age && bits(second.ask, second0.ask));
        close("...and sold the rest: homes left", second.homes, second0.homes - (q1 - rows[0].homes()), TOL);
        close("...its loan balance the share left", second.balance, second0.balance * (second0.homes - (q1 - rows[0].homes())) / second0.homes, 1e-9);
        boolean untouched = true;
        for (int i = 2; i < rows.length; i++) untouched &= same(at(b, s1.before(), rows[i]), at(b, s1.after(), rows[i]));
        check("every row the sale did not reach keeps its homes, balance, owed claims, months listed and ask, to the bit", untouched);
        close("the homes the book lost are the homes sold", lost(s1), q1, TOL);
        // the second: what is left of the second row, the third whole and a quarter of the fourth
        double q2 = second.homes + rows[2].homes() + .25 * rows[3].homes();
        Sale s2 = sell(b, Kind.ESTATE, q2, null);
        if (s2 == null) return;
        check("a second sale closes its homes", s2.closed().homes() == q2);
        check("...the two rows it reaches past are gone, the book is two rows", at(b, s2.after(), rows[1]) == null && at(b, s2.after(), rows[2]) == null && s2.after().size() == 2);
        Cohort fourth = at(b, s2.after(), rows[3]), fourth0 = at(b, s2.before(), rows[3]);
        close("...the row it ends in sold a quarter of its homes", fourth == null ? 0 : fourth.homes, .75 * fourth0.homes, 1e-9);
        check("...and the youngest row is untouched, to the bit", same(at(b, s2.before(), rows[4]), at(b, s2.after(), rows[4])));
        System.out.printf("   rows before %d, after the first sale %d, after the second %d; homes %.4f, %.4f, %.4f%n", rows.length, s1.after().size(), s2.after().size(),
                total(s1.before()), total(s1.after()), total(s2.after()));
    }

    /* ================ 2 ================ */

    /** The book of section 2: an estate's row listed three months, two rows listed one month (the tie, of other homes), and a row not listed. */
    static final Row[] TIED = {Row.owing(Kind.ESTATE, 0, 0, 3.0, true, 1), Row.owing(Kind.ESTATE, 2, 1, 2.0, false, 2), Row.owing(Kind.ESTATE, 2, 2, 5.0, true, 3),
        Row.owing(Kind.ESTATE, 3, 3, 1.5, false, 4)};

    /**
     * Rows listed as many months, the sale ending in them: built through the model, in two cities alike. The second's book is restored from its
     * snapshot with the rows in the reverse order, as a save may hold them; the lot's rows are then listed the other way about (the fixture checks it).
     */
    static void ties() {
        Book a = book("wrs1-ties-forward", false, 4), r = book("wrs1-ties-reverse", false, 4);
        if (a == null || r == null) return;
        build(a, TIED, 3);
        build(r, TIED, 3);
        HomeMarket.Snapshot sn = r.hm.snapshot();
        Collections.reverse(sn.cohorts);
        r.hm.restore(sn);
        if (!fixture("the book", a, TIED, 3) || !fixture("the same book, its rows reversed", r, TIED, 3)) return;
        List<String> forward = new ArrayList<>(), backward = new ArrayList<>();
        for (Cohort c : lot(a, Kind.ESTATE).cohorts) forward.add(c.cell);
        for (Cohort c : lot(r, Kind.ESTATE).cohorts) backward.add(c.cell);
        Collections.reverse(backward);
        check("fixture: the reversed book lists the lot's rows the other way about", forward.equals(backward) && forward.size() == TIED.length);
        double tied = TIED[1].homes() + TIED[2].homes(), share = .4;
        double q = TIED[0].homes() + share * tied;
        Sale sa = sell(a, Kind.ESTATE, q, null), sr = sell(r, Kind.ESTATE, q, null);
        if (sa == null || sr == null) return;
        check("the sale closes its homes", sa.closed().homes() == q && sr.closed().homes() == q);
        check("the oldest row is gone and the youngest is untouched, to the bit", at(a, sa.after(), TIED[0]) == null && same(at(a, sa.before(), TIED[3]), at(a, sa.after(), TIED[3])));
        double[] sold = new double[2];
        for (int i = 0; i < 2; i++) {
            Cohort was = at(a, sa.before(), TIED[i + 1]), now = at(a, sa.after(), TIED[i + 1]);
            check("tied row " + (i + 1) + " stays in the book", was != null && now != null && now.homes > 0);
            sold[i] = now == null ? 0 : 1 - now.homes / was.homes;
        }
        System.out.printf("   the tied rows sold %.15f and %.15f of their homes (%.1f and %.1f homes)%n", sold[0], sold[1], TIED[1].homes(), TIED[2].homes());
        close("the two tied rows each sold the same share of their homes", sold[0], sold[1], TOL);
        close("...which is the share the sale left to them", sold[0], share, TOL);
        for (int i = 0; i < 3; i++) {
            Cohort fa = at(a, sa.before(), TIED[i]), na = at(a, sa.after(), TIED[i]), fr = at(r, sr.before(), TIED[i]), nr = at(r, sr.after(), TIED[i]);
            double homesA = fa.homes - (na == null ? 0 : na.homes), homesR = fr.homes - (nr == null ? 0 : nr.homes);
            close("row " + i + " sold the same homes with the book's rows reversed", homesR, homesA, TOL);
        }
        close("...and Real Estate paid the same", sr.reFall(), sa.reFall(), TOL);
    }

    /* ================ 3 ================ */

    /**
     * Five defaulted rows of five cells (their households keep no savings, so what a cell is paid is what its savings come to), no loan on them,
     * listed four, three, one, one and no months; an estate's row at another ask beside them. A sale reaches past two rows and ends in the tied two.
     * Each row's receipt is read in its cell's savings: a row's proceeds pay its owed tax and costs first (a month's accrual puts them on every
     * row, the more the older), so what each home FETCHED is its receipt and the share of the claims paid; and the book's asks before and after.
     */
    static void prices() {
        Book b = book("wrs1-prices", false, 5);
        if (b == null) return;
        Row[] rows = {Row.plain(Kind.DEFAULT, 0, 0, 2.0), Row.plain(Kind.DEFAULT, 1, 1, 3.0), Row.plain(Kind.DEFAULT, 3, 2, 1.5), Row.plain(Kind.DEFAULT, 3, 3, 2.5),
            Row.plain(Kind.DEFAULT, 4, 4, 1.0)};
        build(b, rows, 4);
        if (!fixture("a defaulted lot of five rows", b, rows, 4)) return;
        Row other = Row.plain(Kind.ESTATE, 0, 5, 1.0);
        quote(b, b.hm.askAt(b.n0 - 6));
        takeIn(b, other, b.hm.askAt(b.n0 - 6));
        Cohort estate = at(b, b.hm.cohorts(), other);
        check("fixture: an estate's row beside them asks another price", estate != null && !bits(estate.ask, b.hm.askAt(b.n0 - 4)));
        double q = rows[0].homes() + rows[1].homes() + .5 * (rows[2].homes() + rows[3].homes());
        double[] before = new double[rows.length];
        for (int i = 0; i < rows.length; i++) before[i] = b.cells.get(i).savings() * b.cells.get(i).households();
        Sale s = sell(b, Kind.DEFAULT, q, null);
        if (s == null) return;
        check("the sale closes its homes", s.closed().homes() == q);
        double fetched = 0;
        boolean each = true, reached = true, covered = true;
        for (int i = 0; i < rows.length; i++) {
            Cohort was = at(b, s.before(), rows[i]), now = at(b, s.after(), rows[i]);
            double sold = was.homes - (now == null ? 0 : now.homes);
            double receipt = b.cells.get(i).savings() * b.cells.get(i).households() - before[i];
            double claims = sold / was.homes * (was.owedTax + was.owedLoan + was.balance + was.owedFee + was.owedCost);
            fetched += receipt + claims;
            System.out.printf("   row %d (listed %d months): sold %.6f of %.1f homes, paid its claims %.6f and its cell %.6f: %.12g a home, the ask %.12g%n",
                    i, was.age, sold, was.homes, claims, receipt, sold > 0 ? (receipt + claims) / sold : 0, s.ask());
            if (sold > 0) { each &= Math.abs((receipt + claims) / sold - s.ask()) <= TOL * s.ask(); covered &= sold * s.ask() > claims; }
            else reached &= receipt == 0;
        }
        check("fixture: every row sold fetches more than its claims, so its cell is paid a net", covered);
        check("each row sold is paid its homes times the ask: its receipt and its claims paid, over its homes sold, are the lot's ask", each);
        check("...and a row the sale did not reach is paid nothing", reached);
        close("...the rows together fetched the lot's price for the homes sold", fetched, q * s.ask(), TOL);
        boolean askBits = true, kept = true;
        for (Cohort c : s.before()) if (c.kind == Kind.DEFAULT) askBits &= bits(c.ask, s.ask());
        for (Cohort c : s.after()) kept &= bits(c.ask, row(s.before(), c.kind, c.cell, c.insured).ask);
        check("the lot's ask is each of its rows' ask, to the bit", askBits);
        check("no row's ask in the whole book, the estate's beside them too, moved through the sale, to the bit", kept);
        check("...and the two oldest rows, sold whole, are the rows gone from it", s.after().size() == s.before().size() - 2 && at(b, s.after(), rows[0]) == null
                && at(b, s.after(), rows[1]) == null);
        check("...the estate's row is untouched whole, to the bit", same(at(b, s.before(), other), at(b, s.after(), other)));
    }

    /* ================ 4 ================ */

    /** What a class traded in the month so far: the homes and the value its closings made. */
    static double[] trade(Book b) {
        for (HomeMarket.ClassRow r : b.hm.snapshot().classes) if (r.key().equals(b.key)) return new double[] {r.monthHomes, r.monthValue};
        return new double[] {-1, -1};
    }

    /**
     * Two cities built the same way, the same purchases: one holds an estate's lot of four rows (four cells, four months listed, claims on each), the
     * other the same homes and claims as ONE row asking the same, where the old pro rata and the oldest-first sale are the same sale. Real Estate
     * buys more than half the lot, then a household buys a fifth of it more (its loan and its closing charges asked of it).
     */
    static void twins() {
        Book a = book("wrs1-twins-rows", true, 5), c = book("wrs1-twins-one", true, 5);
        if (a == null || c == null) return;
        Row[] rows = {Row.owing(Kind.ESTATE, 0, 0, 3.0, true, 1), Row.owing(Kind.ESTATE, 1, 1, 2.0, false, 2), Row.owing(Kind.ESTATE, 2, 2, 2.5, true, 3),
            Row.owing(Kind.ESTATE, 3, 3, 4.0, false, 4)};
        build(a, rows, 3);
        if (!fixture("the lot of four rows", a, rows, 3)) return;
        double ask = a.hm.askAt(a.n0 - 3);
        HomePosition one = new HomePosition();
        for (Cohort r : a.hm.cohorts()) {
            one.homes += r.homes; one.basis += r.basis; one.balance += r.balance; one.rateWeight += r.rateWeight;
            one.owedLoan += r.owedLoan; one.owedFee += r.owedFee; one.owedTax += r.owedTax; one.owedCost += r.owedCost;
        }
        quote(c, ask);
        c.hm.takeIn(c.g, List.of(new HomeFlow(c.cells.get(0).key(), new HomeKey(c.key.recipe(), c.key.dwelling(), true), one)), Kind.ESTATE);
        List<Cohort> pooled = c.hm.cohorts();
        check("fixture: the twin's lot is one row of the rows' homes, asking the same to the bit", pooled.size() == 1 && bits(pooled.get(0).ask, ask)
                && Math.abs(pooled.get(0).homes - total(a.hm.cohorts())) <= TOL * one.homes);
        double all = one.homes;
        String hhA = a.cells.get(rows.length).key(), hhC = c.cells.get(rows.length).key();
        double[] q = {.55 * all, .2 * all};
        Sale a1 = sell(a, Kind.ESTATE, q[0], null), c1 = sell(c, Kind.ESTATE, q[0], null);
        Sale a2 = sell(a, Kind.ESTATE, q[1], hhA), c2 = sell(c, Kind.ESTATE, q[1], hhC);
        if (a1 == null || c1 == null || a2 == null || c2 == null) return;
        close("Real Estate's purchase: the homes closed alike", a1.closed().homes(), c1.closed().homes(), TOL);
        close("...the value closed alike", a1.closed().value(), c1.closed().value(), TOL);
        close("...Real Estate's cash fell alike", a1.reFall(), c1.reFall(), TOL);
        close("the household's purchase: the homes closed alike", a2.closed().homes(), c2.closed().homes(), TOL);
        close("...the value closed alike", a2.closed().value(), c2.closed().value(), TOL);
        close("...the loan alike", a2.closed().loan(), c2.closed().loan(), TOL);
        close("...the premium alike", a2.closed().premium(), c2.closed().premium(), TOL);
        close("...the closing tax alike", a2.closed().tax(), c2.closed().tax(), TOL);
        close("...the down payment alike", a2.closed().down(), c2.closed().down(), TOL);
        close("the month's homes closed to the estates, alike", a.hm.closedHomes(1), c.hm.closedHomes(1), TOL);
        close("...and the value closed", a.hm.closedValue(1), c.hm.closedValue(1), TOL);
        double[] ta = trade(a), tc = trade(c);
        close("the class's trade: its homes alike", ta[0], tc[0], TOL);
        close("...its value alike", ta[1], tc[1], TOL);
        close("what the rows sold adds to the homes bought, Real Estate's purchase", lost(a1), q[0], TOL);
        close("...and the household's", lost(a2), q[1], TOL);
        close("...the twin's one row, the same", lost(c1) + lost(c2), q[0] + q[1], TOL);
        System.out.printf("   %d rows to %d rows after the sales; homes closed %.6f and %.6f of %.3f; value %.6f%n", rows.length, a2.after().size(), a.hm.closedHomes(1),
                c.hm.closedHomes(1), all, a.hm.closedValue(1));
    }

    /* ================ 5 ================ */

    /**
     * Three lots, an estate's of four rows, a defaulted of three and a leaver's of two, listed a few months each: loans and claims on some rows, none
     * on others, a loan on one over what its homes ask (an insured one, the treasury's loss), and a month's fees. Each lot is sold more than half to
     * Real Estate, the estate's rest to a household; what the buyer paid is the closing's value (and Real Estate's cash fall), and the sellers book
     * the claims they were paid and the nets they were left, less their savings paid in (HomeMarket.booked()).
     */
    static void money() {
        Book b = book("wrs1-money", true, 8);
        if (b == null) return;
        Row[] rows = {Row.owing(Kind.ESTATE, 0, 0, 1.2, true, 1), Row.plain(Kind.ESTATE, 1, 1, 1.8), new Row(Kind.ESTATE, 2, 2, .9, true, 1.5, .05, .02, .03, .02),
            Row.owing(Kind.ESTATE, 3, 3, 1.5, false, 2),
            Row.owing(Kind.DEFAULT, 0, 4, 1.0, false, 3), Row.plain(Kind.DEFAULT, 2, 5, 1.4), new Row(Kind.DEFAULT, 3, 6, .8, false, .95, .03, .01, .02, .01),
            Row.owing(Kind.OUTBOUND, 1, 0, .7, true, 2), Row.owing(Kind.OUTBOUND, 3, 0, .6, false, 4)};
        build(b, rows, 3);
        if (!fixture("an estate's, a default's and a leaver's lots", b, rows, 3)) return;
        for (Kind kind : new Kind[] {Kind.ESTATE, Kind.DEFAULT, Kind.OUTBOUND}) {
            double homes = 0;
            for (Cohort c : b.hm.cohorts()) if (c.kind == kind) homes += c.homes;
            Sale s = sell(b, kind, .6 * homes, null);
            if (s == null) return;
            check(kind + ": the sale closes its homes", s.closed().homes() == .6 * homes);
            close(kind + ": the sellers booked what Real Estate paid", s.booked(), s.closed().value(), 1e-9);
            close("...Real Estate's cash fell by it", s.reFall(), s.closed().value(), 1e-9);
            System.out.printf("   %s: %.4f homes sold for %.6f, booked %.6f; rows %d to %d%n", kind, s.closed().homes(), s.closed().value(), s.booked(), s.before().size(),
                    s.after().size());
        }
        double estate = 0;
        for (Cohort c : b.hm.cohorts()) if (c.kind == Kind.ESTATE) estate += c.homes;
        Sale h = sell(b, Kind.ESTATE, estate, b.cells.get(7).key());
        if (h == null) return;
        check("the estate's rest sold to a household closes its homes", Math.abs(h.closed().homes() - estate) <= TOL * estate);
        close("...the sellers booked what the household paid", h.booked(), h.closed().value(), 1e-9);
        check("...and the estate has no row left", h.after().stream().noneMatch(c -> c.kind == Kind.ESTATE));
    }

    /* ================ 6 ================ */

    /** Section 6: the months of sales, the sales a book of homes would take to sell out (each a share of it), the ages of its rows and the rows of an age. */
    static final int SALE_MONTHS = 10, SALES_OF_THE_BOOK = 12, BOOK_AGES = 8, ROWS_AN_AGE = 8;
    /** The slack a sum of homes may differ from the rows' before a month is said to have sold one more: the model's own dust. */
    static final double DUST = 1e-9;

    /**
     * An old save's book (a long city's on main held rows for every spell of its homes unsold): sixty-four rows of an estate's lot, eight a month
     * for eight months, so eight months listed, eight rows of each, at one ask. The city is saved and loaded as RES5Check's section 11 does, and the
     * loaded city sells a twelfth of the book's homes to Real Estate and goes a month, ten times. Nothing is set but the cells' names (no household
     * answers to them: an estate's net then leaves the city) and the quote that holds the asks together.
     */
    static void oldBook() {
        Book b = book("wrs1-old-book", false, 0);
        if (b == null) return;
        int n = BOOK_AGES * ROWS_AN_AGE;
        Row[] rows = new Row[n];
        for (int i = 0; i < n; i++) rows[i] = Row.owing(Kind.ESTATE, i / ROWS_AN_AGE, i, .15 + .003 * i, i % 2 == 0, 1 + i % 5);
        build(b, rows, BOOK_AGES - 1);
        if (!fixture("an old book of " + n + " rows", b, rows, BOOK_AGES - 1)) return;
        Game back = HomeMarketCheck.reloaded(b.g, "wrs1 old book");
        HomeMarket bm = HomeMarketCheck.marketOf(back);
        bm.setHouseholdBuying(false);
        check("the loaded city holds the book as saved, every row", HomeMarketCheck.identical(b.hm.snapshot(), bm.snapshot()) && bm.cohorts().size() == n);
        Book l = new Book(back, b.key);
        List<Cohort> start = bm.cohorts();
        double homes0 = total(start);
        // the groups of rows by the months they were listed, the oldest first, and what the oldest k groups held
        Map<Integer, List<String>> groups = new java.util.TreeMap<>(Collections.reverseOrder());
        Map<Integer, Double> held = new java.util.TreeMap<>(Collections.reverseOrder());
        for (Cohort c : start) {
            groups.computeIfAbsent(c.age, k -> new ArrayList<>()).add(c.cell);
            held.merge(c.age, c.homes, Double::sum);
        }
        double perSale = homes0 / SALES_OF_THE_BOOK, sold = 0;
        int rowsNow = n, rises = 0, notOldest = 0, notGone = 0, groupsGone = 0;
        System.out.printf("   %d rows, %.4f homes, in %d ages; a sale of %.4f homes a month%n", n, homes0, groups.size(), perSale);
        for (int month = 1; month <= SALE_MONTHS; month++) {
            Sale s = sell(l, Kind.ESTATE, perSale, null);
            if (s == null) return;
            Map<String, Cohort> now = new LinkedHashMap<>();
            for (Cohort c : s.after()) now.put(c.cell, c);
            int emptied = 0, youngestOut = -1, oldestIn = -1;
            for (Cohort c : s.before()) {
                if (now.containsKey(c.cell)) oldestIn = Math.max(oldestIn, c.age);
                else { emptied++; youngestOut = youngestOut < 0 ? c.age : Math.min(youngestOut, c.age); }
            }
            if (emptied > 0 && youngestOut < oldestIn) notOldest++;
            if (s.after().size() > s.before().size()) rises++;
            sold += s.closed().homes();
            bm.month(back);
            if (bm.cohorts().size() > s.after().size()) rises++;
            // the ages the homes sold so far cover, the oldest first: every row of them is gone
            double cover = 0;
            groupsGone = 0;
            boolean gone = true;
            for (Map.Entry<Integer, Double> e : held.entrySet()) {
                cover += e.getValue();
                if (cover > sold + DUST) break;
                groupsGone++;
                for (String cell : groups.get(e.getKey())) gone &= row(bm.cohorts(), Kind.ESTATE, cell, true) == null && row(bm.cohorts(), Kind.ESTATE, cell, false) == null;
            }
            if (!gone) notGone++;
            rowsNow = bm.cohorts().size();
            System.out.printf("   month %2d: %2d rows before the sale, %2d after it, %2d emptied (the youngest listed %d months, 0: none), %2d after the month; %.4f of %.4f homes sold, %d oldest ages gone%n",
                    month, s.before().size(), s.after().size(), emptied, Math.max(0, youngestOut), rowsNow, sold, homes0, groupsGone);
        }
        check("the rows never rose in number, through any sale or month", rises == 0);
        check("each month's emptied rows were listed at least as long as every row that stayed: the oldest went first", notOldest == 0);
        check("once the sales had taken as many homes as the oldest ages held, every row of those ages was gone, every month (" + groupsGone + " ages by the last)",
                notGone == 0 && groupsGone > 0);
        check("the book is smaller for it: " + rowsNow + " rows of " + n + ", no more than the ages left hold", rowsNow <= n - groupsGone * ROWS_AN_AGE && rowsNow < n);
        close("the homes the rows lost are the homes sold", homes0 - total(bm.cohorts()), sold, 1e-9);
    }

    /* ================ 7 to 9: the market cut (WRS1, HomeMarket.markAsksDown()) ================ */

    /**
     * The market a staged book is put up at, as fractions of the first quote held (the grid's point n0): a second estate's row between, the rows
     * that will stand under the market at half, and the market the month then falls to (30% down).
     */
    static final double AT_MID = .85, AT_LO = .5, FALLS_TO = .7;
    /** The sellers who must, as the book takes them in: an estate's, a default's, a spare home's, a trade's (the cells 0 to 3) and an outbound's (no cell). */
    static final Kind[] MUST = {Kind.ESTATE, Kind.DEFAULT, Kind.SPARE, Kind.TRADE, Kind.OUTBOUND};
    /** A staged book's rows in homes: each kind's row that stands over the market, each kind's under it, and the second estate's between. */
    static final double OVER_HOMES = 1.5, UNDER_HOMES = 1, MID_HOMES = 1.2;
    /** The second estate's row, a cell of its own (its seller's row between the first estate's and the market). */
    static final Row MID = Row.plain(Kind.ESTATE, 0, 4, MID_HOMES);

    /** Each kind's row that will stand over the market. */
    static Row over(int i) { return Row.plain(MUST[i], 0, i, OVER_HOMES); }

    /** ...and its row that will stand under it (an insured loan's: a row of its own beside the over row, of the same seller). */
    static Row under(int i) { return new Row(MUST[i], 0, i, UNDER_HOMES, true, 0, 0, 0, 0, 0); }

    static HomeMarket.Exit exitOf(Book b) {
        for (HomeMarket.Exit e : b.hm.exits()) if (e.key().equals(b.key)) return e;
        return null;
    }

    /** Whether two rows are one seller's, of one insurance: the rows no sale or markdown moves homes between. */
    static boolean sameSeller(Cohort a, Cohort c) { return a.kind == c.kind && Objects.equals(a.cell, c.cell) && a.insured == c.insured; }

    /**
     * No home's ask rose through a month: in each seller's rows the homes asking at least a price are no more after than before, at every price an
     * after row asks (the rows are the same homes: nothing came in and nothing sold).
     */
    static boolean noRise(List<Cohort> before, List<Cohort> after) {
        for (Cohort a : after) {
            double was = 0, now = 0;
            for (Cohort c : before) if (sameSeller(a, c) && c.ask >= a.ask) was += c.homes;
            for (Cohort c : after) if (sameSeller(a, c) && c.ask >= a.ask) now += c.homes;
            if (now > was + 1e-9) return false;
        }
        return true;
    }

    /**
     * The book the market-cut sections cut: every kind of seller who must has a row under the market (put up at half the first quote held) and a
     * row over it (put up at that quote, the month's markdown has stepped both a point on), the second estate has a row between (put up at .85), and Real
     * Estate's exit stands over it, beside them. Each quote is held (the Book holds them) and a month between lists the rows and marks them down:
     * under are three points down, mid two, over and the exit one, listed as many months. Rows of two sellers never meet, and nothing sells.
     */
    static Book staged(String label) {
        Book b = book(label, false, 5);
        if (b == null) return null;
        double top = b.hm.askAt(b.n0);
        quote(b, AT_LO * top);
        for (int i = 0; i < MUST.length; i++) takeIn(b, under(i), AT_LO * top);
        b.hm.month(b.g);
        quote(b, AT_MID * top);
        takeIn(b, MID, AT_MID * top);
        b.hm.month(b.g);
        quote(b, top);
        for (int i = 0; i < MUST.length; i++) takeIn(b, over(i), top);
        double put = b.hm.exit(b.g, RES5Check.templateOf(b.g, b.key), 1, HomeMarket.Intent.ORDINARY);
        b.hm.month(b.g);
        List<Cohort> rows = b.hm.cohorts();
        boolean kinds = rows.size() == 2 * MUST.length + 1 && exitOf(b) != null && put > 0;
        for (int i = 0; i < MUST.length; i++) kinds &= at(b, rows, over(i)) != null && at(b, rows, under(i)) != null;
        kinds &= at(b, rows, MID) != null;
        check("fixture: a row of each of the five kinds over the market and one under it, a second estate's between, and Real Estate's exit ("
                + String.format("%.2f", put) + " homes)", kinds);
        return kinds ? b : null;
    }

    /**
     * A staged book, the held quote then 30% down, one month: no intake, no sale, and every standing the section reads is the model's (the market's
     * point is the class's quote read down to the grid after the month, hm.gridFloor(hm.quote(key))). On main the rows over the market keep their own
     * schedule, one point down, and stay over it: the checks that they ask exactly the market's point, and that the cut is booked, FAIL.
     */
    static void marketCut() {
        Book b = staged("wrs1-market-cut");
        if (b == null) return;
        HomeMarket hm = b.hm;
        EconomyManager em = b.g.getEconomyManager();
        String re = b.g.getSectors().realEstate().key();
        double top = hm.askAt(b.n0);
        quote(b, FALLS_TO * top);                                          // 30% down, held through the month
        List<Cohort> before = hm.cohorts();
        HomeMarket.Exit x0 = exitOf(b);
        double marketBefore = hm.gridFloor(hm.quote(b.key));
        Cohort mid0 = at(b, before, MID);
        boolean stand = marketBefore > hm.tick() && mid0.ask > marketBefore && x0.ask > marketBefore;
        for (int i = 0; i < MUST.length; i++) {
            Cohort o = at(b, before, over(i)), u = at(b, before, under(i));
            stand &= o.ask > mid0.ask && o.ask > marketBefore && u.ask < marketBefore && o.age == 1 && u.age == 3;
        }
        double schedule = 0;                                                // what the rows' own step down would take off the cohorts: a point each
        for (Cohort c : before) schedule += c.homes * (c.ask - hm.askAt(hm.stepOf(c.ask) - 1));
        double cash0 = em.getSectorCash(re), savings0 = HomeMarketCheck.citySavings(b.g), mortgages0 = b.g.getBank().getHomeMortgageBook(), value0 = hm.cohortValue();
        hm.month(b.g);
        double market = hm.gridFloor(hm.quote(b.key));
        List<Cohort> after = hm.cohorts();
        System.out.printf("   the market 30%% down: point %d (%.9g); over it before the month: the estate's row %.9g, the second estate's %.9g, the exit's %.9g; under: the estate's %.9g%n",
                hm.stepOf(market), market, at(b, before, over(0)).ask, mid0.ask, x0.ask, at(b, before, under(0)).ask);
        check("fixture: the quote is held through the month, 30% down, and the rows stand where the book put them: each kind's over the market and "
                + "the second estate's between, each kind's under it, the exit's over it", stand && bits(market, marketBefore) && bits(hm.quote(b.key), FALLS_TO * top));
        double sold = 0;
        for (int s = 0; s < 6; s++) sold += hm.closedHomes(s);
        check("fixture: the month took in no homes and sold none, no row came or went", hm.flow(HomeMarket.COHORT_VALUE_IN) == 0 && hm.flow(HomeMarket.COHORT_HOMES_IN) == 0
                && sold == 0 && after.size() == before.size());
        for (int i = 0; i < MUST.length; i++) {
            Cohort o0 = at(b, before, over(i)), o1 = at(b, after, over(i)), u0 = at(b, before, under(i)), u1 = at(b, after, under(i));
            check(String.format("%s: the row over the market asks exactly its point, to the bit (%.9g, was %.9g), its homes kept", MUST[i], o1 == null ? 0 : o1.ask, o0.ask),
                    o1 != null && bits(o1.ask, market) && bits(o1.homes, o0.homes));
            check(String.format("...and the row under it stepped one point down, to the bit, not cut (%.9g, was %.9g)", u1 == null ? 0 : u1.ask, u0.ask),
                    u1 != null && bits(u1.ask, hm.askAt(hm.stepOf(u0.ask) - 1)) && u1.ask < market && bits(u1.homes, u0.homes));
        }
        Cohort mid1 = at(b, after, MID);
        check("the second estate's row, over the market too, asks its point: " + String.format("%.9g", mid1 == null ? 0 : mid1.ask), mid1 != null && bits(mid1.ask, market));
        Cohort e1 = at(b, after, over(0)), eUnder = at(b, after, under(0));
        check("the cut lands on the market's point, never another row's ask: not the second estate's row before the month (" + String.format("%.9g", mid0.ask)
                + "), its schedule (" + String.format("%.9g", hm.askAt(hm.stepOf(mid0.ask) - 1)) + "), nor the estate's row under the market", e1 != null && mid1 != null
                && bits(e1.ask, market) && !bits(e1.ask, mid0.ask) && !bits(e1.ask, hm.askAt(hm.stepOf(mid0.ask) - 1)) && eUnder != null && !bits(e1.ask, eUnder.ask));
        check("no row's ask rose: in every seller's rows the homes asking any price are no more than before", noRise(before, after));
        HomeMarket.Exit x1 = exitOf(b);
        check(String.format("an exit over the market keeps its own schedule, one point down and not cut (%.9g, was %.9g; the market %.9g)", x1 == null ? 0 : x1.ask, x0.ask, market),
                x1 != null && bits(x1.ask, hm.askAt(hm.stepOf(x0.ask) - 1)) && x1.ask > market && x1.age == x0.age + 1 && bits(x1.homes, x0.homes));
        double fall = value0 - hm.cohortValue(), booked = hm.flow(HomeMarket.MARKDOWN_COHORTS);
        close("the asked value's fall is the month's markdown flow, the cut booked as markdown", fall, booked, 1e-9);
        check(String.format("...and the cut is in it: more than the rows' own step down would take off (%.6g, the schedule's %.6g)", booked, schedule), booked > schedule * (1 + 1e-9));
        check("no money moved: Real Estate's cash, the households' savings and the bank's home mortgages are what they were", em.getSectorCash(re) == cash0
                && HomeMarketCheck.citySavings(b.g) == savings0 && b.g.getBank().getHomeMortgageBook() == mortgages0);
    }

    /**
     * One seller of the sellers who must, an estate, taking in a tenth of a home every month for 24 months while the held quote falls 4% a month,
     * faster than the markdown (1%): each month's homes enter at the quote's point and the older rows, over it, are cut to it, so the rows meet and
     * the seller holds a few; nobody buys. On main each row kept its own schedule over the market while the fresh homes entered under it, a row a
     * month: 24 at the end, and the checks of at most JOIN_STEPS + 1 rows and of every row at or under the market FAIL.
     */
    static void fallingMarket() {
        Book b = book("wrs1-falling-market", false, 1);
        if (b == null) return;
        HomeMarket hm = b.hm;
        double top = hm.askAt(b.n0), each = .1, fall = .04, sold = 0, bought = 0;
        int months = 24;
        for (int m = 0; m < months; m++) {
            double q = top * Math.pow(1 - fall, m);
            quote(b, q);
            takeIn(b, Row.plain(Kind.ESTATE, m, 0, each), q);
            hm.month(b.g);
            for (int s = 0; s < 6; s++) sold += hm.closedHomes(s);
            bought += hm.flow(HomeMarket.BOUGHT_HOMES);
        }
        List<Cohort> rows = hm.cohorts();
        double market = hm.gridFloor(hm.quote(b.key)), homes = total(rows);
        boolean atOrUnder = true, estates = true;
        for (Cohort c : rows) { atOrUnder &= c.ask <= market; estates &= c.kind == Kind.ESTATE; }
        System.out.printf("   %d rows after %d months of %.1f homes a month into a market falling %.0f%% a month (main's expectation: %d, a row a month); the market %.9g, the dearest row %.9g; homes in %.4f, in the rows %.4f%n",
                rows.size(), months, each, 100 * fall, months, market, rows.isEmpty() ? 0 : Collections.max(rows, (x, y) -> Double.compare(x.ask, y.ask)).ask, each * months, homes);
        check("fixture: the quote falls faster than the markdown (" + 100 * fall + "% against " + 100 * HomeMarket.MARKDOWN + "% a month), to over the tick, and nobody bought or sold",
                fall > HomeMarket.MARKDOWN && market > hm.tick() && bought == 0 && sold == 0 && estates);
        check("the seller's rows at the end are at most JOIN_STEPS + 1 (" + (HomeMarket.JOIN_STEPS + 1) + "): " + rows.size() + " (main's: " + months + ")", !rows.isEmpty()
                && rows.size() <= HomeMarket.JOIN_STEPS + 1);
        check("...every row at or under the market's point", atOrUnder);
        close("...and its homes all there: the homes it took in are the homes in its rows", homes, each * months, 1e-9);
    }

    /**
     * A staged book cut by a quote 30% down, held; then the quote raised 20% a month for six months, held, the market going far over every row
     * (a lift of the rows to the market would show). Every month no ask rises (each row's ask is the month before's, a point down: the schedule from
     * the cut point), no row comes or goes, and a row's months listed run on through the cut and after, as a listing's days on market do.
     */
    static void downOnly() {
        Book b = staged("wrs1-down-only");
        if (b == null) return;
        HomeMarket hm = b.hm;
        double top = hm.askAt(b.n0);
        List<Cohort> staged = hm.cohorts();
        quote(b, FALLS_TO * top);
        hm.month(b.g);                                                      // the cut
        double market = hm.gridFloor(hm.quote(b.key));
        int at = hm.stepOf(market);
        List<Cohort> cut = hm.cohorts();
        boolean atMarket = true, ages = true;
        for (int i = 0; i < MUST.length; i++) {
            Cohort o0 = at(b, staged, over(i)), o1 = at(b, cut, over(i));
            atMarket &= o0 != null && o1 != null && bits(o1.ask, market);
            ages &= o0 != null && o1 != null && o1.age == o0.age + 1;
        }
        check("fixture: the rows over the market were cut to its point, as section 7 shows (" + String.format("%.9g", market) + ", point " + at + ")", atMarket && cut.size() == staged.size());
        check("a cut row's months listed run on: each is one more than before the cut (" + at(b, cut, over(0)).age + ", was " + at(b, staged, over(0)).age + ")", ages);
        List<Cohort> prev = cut;
        HomeMarket.Exit xPrev = exitOf(b);
        boolean never = true, steps = true, runOn = true, exits = true, same = true;
        double q = hm.quote(b.key), dearest = 0;
        for (int k = 1; k <= 6; k++) {
            q *= 1.2;
            quote(b, q);
            hm.month(b.g);
            List<Cohort> now = hm.cohorts();
            same &= now.size() == prev.size() && hm.flow(HomeMarket.COHORT_VALUE_IN) == 0;
            never &= noRise(prev, now);
            for (Cohort c : prev) {
                Cohort n = row(now, c.kind, c.cell, c.insured);
                steps &= n != null && bits(n.ask, hm.askAt(hm.stepOf(c.ask) - 1));
                runOn &= n != null && n.age == c.age + 1;
            }
            HomeMarket.Exit x = exitOf(b);
            exits &= x != null && bits(x.ask, hm.askAt(hm.stepOf(xPrev.ask) - 1)) && x.age == xPrev.age + 1;
            for (Cohort c : prev) dearest = Math.max(dearest, c.ask);
            prev = now;
            xPrev = x;
        }
        double marketEnd = hm.gridFloor(hm.quote(b.key));
        boolean fromCut = true;
        for (int i = 0; i < MUST.length; i++) {
            Cohort c = at(b, prev, over(i));
            fromCut &= c != null && bits(c.ask, hm.askAt(at - 6)) && c.age == at(b, staged, over(i)).age + 7;
        }
        System.out.printf("   the market from %.9g (point %d) to %.9g in six months of 20%%; the cut rows asked %.9g at the end (point %d), the dearest row of any month %.9g%n",
                market, at, marketEnd, at(b, prev, over(0)).ask, at - 6, dearest);
        check("fixture: the market rose far over every row's ask: " + String.format("%.9g against the dearest %.9g", marketEnd, dearest), marketEnd > 2 * dearest && same);
        check("no row's ask rose in any month of the six: in every seller's rows the homes asking any price are no more than the month before's", never);
        check("...each row's ask is the month before's, one point down, to the bit: the schedule from the cut point", steps);
        check("...the cut rows ask the point " + at + " less six, and their months listed counted on through the cut and the six months", fromCut);
        check("...every row's months listed ran on a month a month", runOn);
        check("...an exit's too, its own schedule, never lifted", exits);
    }

    /* ================ 10: a seller who lives on (REV-WRS1 P1, HomeMarket.owesPoint()) ================ */

    /** Section 10: the loans of the rows under water, in times the first quote held: over the market the month falls to and under the rows' schedule; and deeper, over their schedule too. */
    static final double UNDER_WATER = .9, DEEP = 1.2;

    /** A row of section 10, put up at the first quote held: its loan in times that quote, and a month of each claim. */
    static Row wet(Kind kind, int cell, boolean insured, double loan) { return new Row(kind, 0, cell, OVER_HOMES, insured, loan, .002, .001, .001, .001); }

    /** The lot that holds a row, and the row alone in it: null otherwise. */
    static Listing lotWith(Book b, Row r) {
        for (Listing l : b.hm.list(b.g, b.hm.infos(b.g))) {
            if (l.cohort == null || !l.key.equals(b.key)) continue;
            for (Cohort c : l.cohorts) if (c.kind == r.kind() && Objects.equals(c.cell, b.cellName(r)) && c.insured == r.insured()) return l.cohorts.size() == 1 ? l : null;
        }
        return null;
    }

    /** What a row's homes owe in all, as a sale counts it (HomeMarket.soldShort()): the loan and every claim. */
    static double owed(Cohort c) { return c.balance + c.owedLoan + c.owedTax + c.owedFee + c.owedCost; }

    /**
     * A book of five rows put up at a held quote and listed a month, each with a loan: a spare home's and a trader's under water (their loans 0.9
     * times that quote, over the market the month then falls to and under their schedule), a spare home's deeper (1.2 times, over the schedule too),
     * and an estate's and a default's under water alike. Then the quote 30% down and held, one month: the cut. Then the next month's accrual (the
     * month's step b, HomeMarket.accrue(), before its sales) and each under-water row of the two who live on sold whole, to Real Estate, at its lot's
     * ask. A spare home's owners and a trader live on and nobody has defaulted, so the market cuts their row no lower than the least point of the
     * grid that pays what each home will owe; the sale then never sells them short (no savings paid in, nothing owed still on a home that is gone).
     * Without the floor (HomeMarket.owesPoint()) their rows ask the market's point, and the checks of their asks and of the sales FAIL.
     */
    static void livesOn() {
        Book b = book("wrs1-lives-on", true, 5);
        if (b == null) return;
        HomeMarket hm = b.hm;
        EconomyManager em = b.g.getEconomyManager();
        String re = b.g.getSectors().realEstate().key();
        double top = hm.askAt(b.n0);
        Row spare = wet(Kind.SPARE, 0, false, UNDER_WATER), trade = wet(Kind.TRADE, 1, false, UNDER_WATER), deep = wet(Kind.SPARE, 2, true, DEEP),
                estate = wet(Kind.ESTATE, 3, false, UNDER_WATER), defaulted = wet(Kind.DEFAULT, 4, false, UNDER_WATER);
        Row[] rows = {spare, trade, deep, estate, defaulted};
        quote(b, top);
        for (Row r : rows) takeIn(b, r, top);
        hm.month(b.g);                                                      // listed, a point down
        quote(b, FALLS_TO * top);                                           // 30% down, held through the month
        List<Cohort> before = hm.cohorts();
        double sold = 0;
        hm.month(b.g);                                                      // the cut
        for (int s = 0; s < 6; s++) sold += hm.closedHomes(s);
        double market = hm.gridFloor(hm.quote(b.key));
        List<Cohort> after = hm.cohorts();
        hm.accrue();                                                        // the next month's step b: what each home will owe at its sale
        List<Cohort> owing = hm.cohorts();                                  // ...the rows as they stand then (cohorts() copies them)
        boolean stand = after.size() == rows.length && sold == 0 && hm.flow(HomeMarket.BOUGHT_HOMES) == 0 && market > hm.tick();
        for (Row r : rows) {
            Cohort c0 = at(b, before, r), c1 = at(b, after, r);
            if (c0 == null || c1 == null) { stand = false; continue; }
            Cohort o = at(b, owing, r);
            double each = o == null ? 0 : owed(o) / o.homes, schedule = hm.askAt(hm.stepOf(c0.ask) - 1);
            stand &= c0.ask > market && each > market && (r == deep ? each > schedule : each < schedule);
            System.out.printf("   %s (cell %d): asked %.9g before the month, its schedule %.9g, owes %.9g a home at its next sale; asks %.9g; the market %.9g%n",
                    r.kind(), r.cell(), c0.ask, schedule, each, c1.ask, market);
        }
        check("fixture: the quote held 30% down, every row over the market before the month and each home owing more than the market's point; the "
                + "under-water rows owe under their schedule, the deeper over it; nothing sold", stand);
        if (!stand) return;
        for (Row r : new Row[] {spare, trade}) {
            Cohort c0 = at(b, before, r), c1 = at(b, after, r);
            double each = owed(at(b, owing, r)) / c1.homes;
            check(String.format("%s under water: the cut stops at the least point of the grid that pays what each home will owe (%.9g, owing %.9g; the point under it %.9g)",
                    r.kind(), c1.ask, each, hm.askAt(hm.stepOf(c1.ask) - 1)), c1.ask >= each && hm.askAt(hm.stepOf(c1.ask) - 1) < each && bits(c1.ask, hm.gridFloor(c1.ask)));
            check(String.format("...over the market's point and no higher than its schedule (%.9g, the schedule %.9g), its homes kept", c1.ask, hm.askAt(hm.stepOf(c0.ask) - 1)),
                    c1.ask > market && c1.ask <= hm.askAt(hm.stepOf(c0.ask) - 1) && bits(c1.homes, c0.homes));
        }
        Cohort d0 = at(b, before, deep), d1 = at(b, after, deep);
        check(String.format("a spare home deeper under water, over its schedule too, keeps its schedule, a point down and never lifted (%.9g, was %.9g)", d1.ask, d0.ask),
                bits(d1.ask, hm.askAt(hm.stepOf(d0.ask) - 1)));
        for (Row r : new Row[] {estate, defaulted}) {
            Cohort c1 = at(b, after, r);
            check(String.format("%s under water alike: a seller who must is cut to the market's point whatever is owed (%.9g)", r.kind(), c1.ask), bits(c1.ask, market));
        }
        for (Row r : new Row[] {spare, trade}) {
            Listing l = lotWith(b, r);
            Cohort c = at(b, hm.cohorts(), r);
            if (l == null || c == null) { check("fixture: " + r.kind() + "'s row alone in its lot", false); continue; }
            em.setSectorCash(re, RE_CASH);
            double homes = c.homes, due = owed(c), savings0 = HomeMarketCheck.citySavings(b.g), fromSavings0 = hm.flow(HomeMarket.SPARE_FROM_SAVINGS),
                    still0 = hm.flow(HomeMarket.OWED_ON_SPARE), net0 = hm.flow(r.kind() == Kind.TRADE ? HomeMarket.NET_TRADE : HomeMarket.NET_SPARE);
            Closed s = hm.close(b.g, l, homes, null, 0);
            double fromSavings = hm.flow(HomeMarket.SPARE_FROM_SAVINGS) - fromSavings0, still = hm.flow(HomeMarket.OWED_ON_SPARE) - still0,
                    net = hm.flow(r.kind() == Kind.TRADE ? HomeMarket.NET_TRADE : HomeMarket.NET_SPARE) - net0;
            System.out.printf("   %s sold %.4f homes for %.9g, owing %.9g: from savings %.9g, owed still %.9g, the owners' net %.9g%n", r.kind(), s.homes(), s.value(), due,
                    fromSavings, still, net);
            check(r.kind() + "'s row sold whole at its ask, after the month's accrual: " + String.format("%.9g for %.9g owed", s.value(), due),
                    Math.abs(s.homes() - homes) <= TOL * homes && s.value() >= due && at(b, hm.cohorts(), r) == null);
            check("...and not sold short: its owners paid nothing in from their savings and owe nothing on a home that is gone", fromSavings == 0 && still == 0);
            close("...the owners kept what the sale paid over what was owed", net, s.value() - due, 1e-9);
            check("...and the households' savings did not fall", HomeMarketCheck.citySavings(b.g) >= savings0);
        }
    }

    /** A rising quote strands two asks past the intake band, then both sell-side rows finish one quote cycle unsold. */
    static void seasonedRows() {
        Book b = book("wrs2-seasoned", false, 2);
        if (b == null) return;
        HomeMarket hm = b.hm;
        int cycle = HomeMarket.DISCOUNT_WAIT;
        int width = HomeMarket.DISCOUNT_BAND_STEPS;
        int band = b.n0 / width * width;
        double oldAsk = hm.askAt(band + 1), newAsk = hm.askAt(band + cycle - 2);
        double firstQuote = hm.askAt(band + cycle + 2), secondQuote = hm.askAt(band + 2 * cycle - 2);
        double highQuote = hm.askAt(band + 3 * cycle);
        Row older = Row.owing(Kind.ESTATE, 0, 0, .75, false, 1);
        Row newer = Row.owing(Kind.ESTATE, 1, 0, .25, false, 2);
        Row insured = Row.owing(Kind.ESTATE, 1, 0, .25, true, 2);
        Row neighbour = Row.owing(Kind.ESTATE, 1, 1, .25, false, 2);
        Row oldTrade = Row.plain(Kind.TRADE, 0, 0, .75);
        Row wetTrade = wet(Kind.TRADE, 0, false, .82);
        quote(b, firstQuote);
        takeIn(b, older, firstQuote, .1);
        takeIn(b, oldTrade, firstQuote);
        hm.month(b.g);
        quote(b, secondQuote);
        takeIn(b, newer, secondQuote, .2);
        for (Row r : List.of(insured, neighbour, wetTrade)) takeIn(b, r, secondQuote);
        quote(b, highQuote);
        for (int month = 1; month < cycle; month++) hm.month(b.g);

        List<Cohort> before = hm.cohorts();
        check("fixture: six rows on their own price schedules, the newer asks outside the intake band", before.size() == 6
                && hm.stepOf(newAsk) - hm.stepOf(oldAsk) > HomeMarket.JOIN_STEPS
                && before.stream().allMatch(c -> c.ask < hm.gridFloor(highQuote)));
        if (before.size() != 6) return;
        List<Cohort> estates = before.stream().filter(c -> c.kind == Kind.ESTATE && !c.insured && b.cellName(older).equals(c.cell)).toList();
        HomeMarket.ClassRow charges = hm.snapshot().classes.stream().filter(r -> r.key().equals(b.key)).findFirst().orElseThrow();
        EconomyManager em = b.g.getEconomyManager();
        String re = b.g.getSectors().realEstate().key();
        double cash = em.getSectorCash(re), savings = HomeMarketCheck.citySavings(b.g);
        double mortgages = b.g.getBank().getHomeMortgageBook(), asked = hm.cohortValue();
        hm.month(b.g);
        List<Cohort> after = hm.cohorts();
        Cohort joined = at(b, after, older);
        check("one uninsured estate row for the seller, with all its homes at the older ask to the bit", after.size() == 5
                && joined != null && bits(joined.homes, older.homes() + newer.homes()) && bits(joined.ask, oldAsk)
                && joined.age == HomeMarket.monthsOf(older.homes(), cycle + 1, newer.homes(), cycle));
        if (joined != null && estates.size() == 2) claimsAfterMeeting(estates.get(0), estates.get(1), charges, joined);
        check("the other cell and insurance keep their own prices to the bit", bits(at(b, after, insured).ask, newAsk)
                && bits(at(b, after, neighbour).ask, newAsk));
        List<Cohort> trades = after.stream().filter(c -> c.kind == Kind.TRADE).toList();
        check("the trader's two asks are exact when a meeting would cut the newer row under its debts", trades.size() == 2
                && trades.stream().anyMatch(c -> bits(c.ask, oldAsk))
                && trades.stream().anyMatch(c -> bits(c.ask, newAsk) && hm.owesPoint(c) > oldAsk && hm.owesPoint(c) <= newAsk));
        close("the fall in asked value is booked as markdown", hm.flow(HomeMarket.MARKDOWN_COHORTS), asked - hm.cohortValue(), 1e-9);
        close("all homes survive the markdown", total(after), total(before), TOL);
        check("the meeting paid nothing and left cash, savings and mortgages alone", hm.flow(HomeMarket.BOUGHT_HOMES) == 0
                && bits(cash, em.getSectorCash(re)) && bits(savings, HomeMarketCheck.citySavings(b.g))
                && bits(mortgages, b.g.getBank().getHomeMortgageBook()));
        Game back = HomeMarketCheck.reloaded(b.g, "wrs2 seasoned rows");
        Book loaded = new Book(back, b.key);
        check("a saved book has the same rows, asks and all claims after loading", HomeMarketCheck.identical(hm.snapshot(), loaded.hm.snapshot()));
        Sale sale = sell(loaded, Kind.ESTATE, older.homes() + newer.homes(), null);
        if (sale == null) return;
        check("the reloaded lot closes its full quantity at the kept ask to the bit",
                bits(sale.closed().homes(), older.homes() + newer.homes()) && bits(sale.closed().value(), oldAsk));
        close("the buyer's payment is exactly the sellers' claims and net to rounding", sale.reFall(), sale.booked(), 1e-9);
    }

    static void claimsAfterMeeting(Cohort a, Cohort b, HomeMarket.ClassRow charges, Cohort joined) {
        check("fixture: both opening rows carry principal, interest, fees, taxes, costs and bank arrears",
                positiveClaims(a) && positiveClaims(b));
        double homes = a.homes + b.homes;
        close("the joined row keeps both purchase bases", joined.basis, a.basis + b.basis, TOL);
        close("the joined row keeps both loan balances", joined.balance, a.balance + b.balance, TOL);
        close("the joined row keeps the rate weight of both loans", joined.rateWeight, a.rateWeight + b.rateWeight, TOL);
        close("the joined row keeps both loan-interest claims plus this month's accrual",
                joined.owedLoan, a.owedLoan + b.owedLoan + (a.rateWeight + b.rateWeight) / 12, TOL);
        close("the joined row keeps both common-fee claims plus this month's accrual", joined.owedFee, a.owedFee + b.owedFee + homes * charges.fee, TOL);
        close("the joined row keeps both property-tax claims plus this month's accrual", joined.owedTax, a.owedTax + b.owedTax + homes * charges.tax, TOL);
        close("the joined row keeps both owner-cost claims plus this month's accrual", joined.owedCost, a.owedCost + b.owedCost + homes * charges.ownerCost, TOL);
        close("the joined row keeps both bank arrears balances", joined.lateLoan, a.lateLoan + b.lateLoan, TOL);
        close("the joined row keeps both bank arrears rates", joined.lateRate, a.lateRate + b.lateRate, TOL);
        close("the joined row keeps both bank interest claims plus this month's accrual",
                joined.lateInterest, a.lateInterest + b.lateInterest + (a.lateRate + b.lateRate) / 12, TOL);
    }

    static boolean positiveClaims(Cohort c) {
        return c.balance > 0 && c.owedLoan > 0 && c.owedFee > 0 && c.owedTax > 0 && c.owedCost > 0
                && c.lateLoan > 0 && c.lateRate > 0 && c.lateInterest > 0;
    }

    static void putHalfHome(Book b, Kind kind, int point) {
        double ask = b.hm.askAt(point);
        quote(b, ask);
        takeIn(b, Row.plain(kind, 0, 0, .5), ask);
    }

    static void listAt(Book b, int quotePoint, int months) {
        quote(b, b.hm.askAt(quotePoint));
        for (int i = 0; i < months; i++) b.hm.month(b.g);
    }

    static boolean offers(Book b, int point, double homes) {
        return b.hm.cohorts().stream().anyMatch(c -> bits(c.ask, b.hm.askAt(point)) && bits(c.homes, homes));
    }

    /** At a band boundary, the same half home would use up its allowance twice in two months without a cumulative limit. */
    static void cumulativeDiscount() {
        Book b = book("wrs2-repeat-markdown", false, 1);
        if (b == null) return;
        int cycle = HomeMarket.DISCOUNT_WAIT, width = HomeMarket.DISCOUNT_BAND_STEPS, limit = HomeMarket.JOINED_MARKDOWN_LIMIT;
        int band = b.n0 / width * width, held = band + 4 * width;
        int middle = band + 1, highest = middle + limit, lowest = middle - limit;
        putHalfHome(b, Kind.ESTATE, lowest + cycle + 1);
        listAt(b, held, 1);
        putHalfHome(b, Kind.ESTATE, middle + cycle);
        listAt(b, held, 1);
        putHalfHome(b, Kind.ESTATE, highest + cycle - 1);
        listAt(b, held, cycle - 1);
        check("fixture: three unsold opening asks in two neighbouring bands",
                offers(b, lowest, .5) && offers(b, middle, .5) && offers(b, highest, .5));
        b.hm.month(b.g);
        check("the upper two rows meet at their scheduled lower ask the first month", offers(b, middle - 1, 1) && offers(b, lowest - 1, .5));
        Game reload = HomeMarketCheck.reloaded(b.g, "wrs2 repeat markdown");
        Book back = new Book(reload, b.key);
        check("the book with its first discount round-trips", HomeMarketCheck.identical(b.hm.snapshot(), back.hm.snapshot()));
        back.hm.month(back.g);
        check("after a reload the higher homes stay exactly at their cumulative allowance below their WRS1 schedule",
                offers(back, highest - 2 - limit, 1) && offers(back, lowest - 2, .5));
    }

    static void freshInAnOldRow() {
        Book b = book("wrs2-fresh-in-old-row", false, 1);
        if (b == null) return;
        int cycle = HomeMarket.DISCOUNT_WAIT, width = HomeMarket.DISCOUNT_BAND_STEPS;
        int band = b.n0 / width * width, held = band + 4 * width;
        int lower = band + 1, higher = lower + HomeMarket.JOINED_MARKDOWN_LIMIT;
        putHalfHome(b, Kind.ESTATE, higher + 2 * cycle);
        listAt(b, held, cycle + 1);
        putHalfHome(b, Kind.ESTATE, lower + cycle - 1);
        listAt(b, held, cycle - 1);
        check("fixture: the opening book holds two separate half homes", offers(b, higher, .5) && offers(b, lower, .5));
        putHalfHome(b, Kind.ESTATE, higher);
        check("fixture: fresh intake joined the higher ask to the bit and the row already averages a quote cycle in age",
                offers(b, higher, 1) && b.hm.cohorts().stream().anyMatch(c -> bits(c.homes, 1) && c.age == cycle));
        Game reload = HomeMarketCheck.reloaded(b.g, "wrs2 fresh joined to old row");
        Book back = new Book(reload, b.key);
        back.hm.month(back.g);
        check("fresh homes in a reloaded old row still stay at the WRS1 step during their first month",
                offers(back, higher - 1, 1) && offers(back, lower - 1, .5));
        Game firstMonth = HomeMarketCheck.reloaded(back.g, "wrs2 fresh offered one month");
        back = new Book(firstMonth, b.key);
        listAt(back, held, cycle - 2);
        check("fresh homes keep their own schedule for all months before a quote cycle elapses",
                offers(back, higher - cycle + 1, 1) && offers(back, lower - cycle + 1, .5));
        back.hm.month(back.g);
        check("the same two prices can meet as soon as the newest homes finish the quote cycle", offers(back, lower - cycle, 1.5));
    }

    static void tradeAfterListing() {
        Book b = book("wrs2-trade-after-listing", false, 1);
        if (b == null) return;
        int cycle = HomeMarket.DISCOUNT_WAIT, width = HomeMarket.DISCOUNT_BAND_STEPS;
        int band = b.n0 / width * width, held = band + 4 * width;
        int lower = band + 1, higher = lower + HomeMarket.JOINED_MARKDOWN_LIMIT;
        putHalfHome(b, Kind.TRADE, higher + 2 * cycle);
        listAt(b, held, cycle + 1);
        putHalfHome(b, Kind.TRADE, lower + cycle - 1);
        listAt(b, held, cycle - 1);
        double entry = b.hm.askAt(higher);
        quote(b, entry);
        List<Listing> listings = b.hm.list(b.g, b.hm.infos(b.g));
        check("fixture: the trader's two prices were listed, with a half home at each",
                listings.stream().anyMatch(l -> l.kind == Kind.TRADE && l.key.equals(b.key) && bits(l.price, entry) && bits(l.left, .5))
                && listings.stream().anyMatch(l -> l.kind == Kind.TRADE && l.key.equals(b.key) && bits(l.price, b.hm.askAt(lower)) && bits(l.left, .5)));
        // The closing enters traders' old homes through takeIn, after the book has listed its existing rows.
        takeIn(b, Row.plain(Kind.TRADE, 0, 0, .5), entry);
        check("fixture: the late trade joined the higher row at the listed price", offers(b, higher, 1) && offers(b, lower, .5));
        b.hm.markAsksDown();
        check("both asks take their ordinary markdown in the month the trade arrives", offers(b, higher - 1, 1) && offers(b, lower - 1, .5));
        Book back = new Book(HomeMarketCheck.reloaded(b.g, "wrs2 late trade after closing"), b.key);
        check("the closing month round-trips with both trade rows intact", HomeMarketCheck.identical(b.hm.snapshot(), back.hm.snapshot()));
        listAt(back, held, cycle - 1);
        check("after eleven actual listings the late trade still holds its own scheduled ask",
                offers(back, higher - cycle, 1) && offers(back, lower - cycle, .5));
        Book last = new Book(HomeMarketCheck.reloaded(back.g, "wrs2 late trade after eleven listings"), b.key);
        last.hm.month(last.g);
        check("on its twelfth actual listing the late trade meets the lower ask with all its homes", offers(last, lower - cycle - 1, 1.5));
    }
}
