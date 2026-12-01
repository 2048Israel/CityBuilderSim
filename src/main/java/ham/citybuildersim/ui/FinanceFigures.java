package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.List;
import static ham.citybuildersim.ui.FinancesScreen.pc1;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The figures at the head of each of Finances' pages (batch UX11): four or five a page, each a getter of the model's,
 * worked out without drawing them, so the panel's row and the wide sheet's strip are one list and a check can ask that
 * each is its getter and the row of the page it stands over.
 *
 * <p>WHY. The same five tiles headed all fourteen pages, and the book's own six stood in a second strip under them:
 * twelve figures before anything of the page. Debt service's headline was the dearer of two measures, so it was one
 * thing in one city and another in the next (27.4% of the year's take, 0.7% of a month's). The city's borrowing rate
 * was "THE RATE" under a console that says RATE for the policy rate: 2.37% and 2.36% under one name.
 *
 * <p>THE NAMES. YOUR RATE is what the city borrows at; the POLICY RATE is the central bank's, and "the dial" is that
 * rate and nothing else on these pages.
 */
final class FinanceFigures {

    private FinanceFigures() { }

    /**
     * One figure: what it is asked by, its label, the model's figure behind it, its words, its note, its colour, what
     * hovering says, the page a click opens (area null: none), and its note in full where a fifth of the panel has no
     * room for it (null: the note is the whole of it). The wide strip writes the whole note; the panel has it in the tip.
     */
    record Fig(String id, String label, double raw, String value, String note, String tone, String tip, String area, String page, String whole) {
        Fig(String id, String label, double raw, String value, String note, String tone, String tip, String area, String page) {
            this(id, label, raw, value, note, tone, tip, area, page, null);
        }

        static Fig of(String id, String label, double raw, String value, String note) {
            return new Fig(id, label, raw, value, note, Palette.TEXT_HEAD, null, null, null);
        }

        Fig in(String tone) { return new Fig(id, label, raw, value, note, tone, tip, area, page, whole); }

        Fig to(String tip, String area, String page) { return new Fig(id, label, raw, value, note, tone, tip, area, page, whole); }

        Fig tip(String tip) { return new Fig(id, label, raw, value, note, tone, tip, area, page, whole); }

        Fig inFull(String whole) { return new Fig(id, label, raw, value, note, tone, tip, area, page, whole); }

        /** The note where there is room for it: the wide strip's. */
        String wideNote() { return whole != null ? whole : note == null ? "" : note; }

        /** What hovering says in the panel: the tip, or the whole note of one shortened there; null for neither. */
        String panelTip() { return tip != null ? tip : whole == null ? null : FinancesScreen.upFirst(whole) + "."; }
    }

    private static Fig money(String id, String label, double raw, String note) { return Fig.of(id, label, raw, Money.money(raw), note); }

    private static Fig share(String id, String label, double raw, String note) { return Fig.of(id, label, raw, pc1(raw), note); }

    private static Fig rate(String id, String label, double raw, String note) { return Fig.of(id, label, raw, pct2(raw), note); }

    /** The label of the rate the city borrows at, on every page that says it. */
    static final String YOUR_RATE = "YOUR RATE";

    /** The label of the central bank's rate, on every page that says it. */
    static final String POLICY_RATE = "POLICY RATE";

    /* ----- the position ----- */

    /** THE POSITION's: the cash, what is owed as the books carry it, the net of the two, and what the city borrows at. */
    static List<Fig> position(Game g) {
        DebtManager ledger = g.getDebtManager();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double annual = annualGdp(na), face = ledger.getAllPrincipal();
        double net = g.getNetPositionAtCarrying();
        return List.of(
                money("treasury", "TREASURY", g.getCash(), "in cash").in(g.getCash() < 0 ? Palette.BAD : Palette.TEXT_HEAD),
                money("carried", "OWED, AS CARRIED", ledger.getCarryingValue(), Money.money(face) + " at face")
                        .to("The book: every line of the city's paper", "The book", null),
                Fig.of("net", "NET", net, Money.signed(net, false), "cash less what is owed"),
                annual > 0 ? share("ofGdp", "OF GDP", face / annual, "the paper at face")
                        : Fig.of("ofGdp", "OF GDP", Double.NaN, "—", "no output to compare"),
                yourRate(g));
    }

    /** What the city borrows at: one figure, wherever it stands. */
    static Fig yourRate(Game g) {
        return rate("yourRate", YOUR_RATE, g.getInterestRate(), "rated " + g.getCreditRating())
                .in(g.getDebtManager().atCeiling() ? Palette.BAD : Palette.TEXT_HEAD)
                .to("What the city borrows at, taken apart", "The position", "Your rate");
    }

    /** What the central bank's dial stands at: one figure, wherever it stands. */
    static Fig policyRate(Game g) {
        return rate("policyRate", POLICY_RATE, g.getDebtManager().getPolicyRate(), "the central bank's dial");
    }

    /* ----- the hub ----- */

    /** THE HUB's five, each with the note that fits a fifth of the panel; the wide strip's are these with the whole note (FinancesScreen.kpis()). */
    static List<Fig> hub(Game g, Debt soonest, String treasuryTone, String owedTone) {
        DebtManager ledger = g.getDebtManager();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double principal = ledger.getAllPrincipal(), annual = annualGdp(na), revenue = na.getTotalRevenue(), coupon = ledger.getMonthlyCoupon();
        int band = revenue > 0 ? CityNeeds.serviceLevel(coupon / revenue) : 0;
        int left = soonest == null ? 0 : soonest.getMaturityMonth() - g.getMonth();
        return List.of(
                money("treasury", "TREASURY", g.getCash(), g.hasTreasuryMonth() ? "banked " + Money.signed(g.getTreasuryChange(), false) : "no month closed yet").in(treasuryTone),
                money("owed", "OWED", principal, principal < Money.NOTHING ? "no paper owed" : annual > 0 ? "the paper at face, " + FinancesScreen.pc(principal / annual) + " of GDP" : "the paper at face, no output yet").in(owedTone)
                        .to("The book: every piece of paper, and what each would cost to retire", "The book", null),
                yourRate(g),
                money("coupon", "COUPON", coupon, revenue > 0 ? String.format("%.1f%% of a month's take", coupon / revenue * 100) : "nothing came in")
                        .in(band >= 2 ? Palette.BAD : band == 1 ? Palette.WARN : Palette.TEXT_HEAD)
                        .to("Debt service: what the paper costs against what the city takes in", "The position", "Debt service"),
                soonest == null ? Fig.of("due", "NEXT DUE", 0, "nothing", "no city debt").in(Palette.TEXT_SPENT)
                        : money("due", "NEXT DUE", soonest.getOustandingPrincipal(), CityCalendar.until(g.getMonth(), soonest.getMaturityMonth())).in(FinancesScreen.urgency(left)));
    }

    /* ----- debt service ----- */

    /**
     * DEBT SERVICE's, the first the same measure in every city: what falls due in the next twelve months, coupons and
     * principal, as a share of twelve months of the take. A month's coupon alone is a figure of its own beside it.
     */
    static List<Fig> service(Game g) {
        DebtManager ledger = g.getDebtManager();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double revenue = na.getTotalRevenue(), coupon = ledger.getMonthlyCoupon(), next12 = ledger.dueWithin(12);
        boolean took = revenue > 0;
        double year = took ? next12 / (revenue * 12) : Double.NaN, month = took ? coupon / revenue : Double.NaN;
        return List.of(
                took ? share("year", "THE NEXT 12 MONTHS", year, "of the take: " + FinancesScreen.SERVICE_WORDS[CityNeeds.serviceLevel(year)])
                                .in(BuildScreen.verdict(CityNeeds.serviceLevel(year)))
                        : Fig.of("year", "THE NEXT 12 MONTHS", Double.NaN, "—", "nothing came in"),
                money("due", "DUE IN THEM", next12, "coupons and principal"),
                took ? share("month", "A MONTH'S COUPON", month, "of the take, in cash") : Fig.of("month", "A MONTH'S COUPON", Double.NaN, "—", "nothing came in"),
                money("coupon", "COUPON", coupon, "a month, in cash"),
                money("interest", "INTEREST", na.getInterestExpense(), "charged last month"));
    }

    /* ----- home and abroad ----- */

    /** HOME & ABROAD's: the paper owed at home and abroad, the share abroad, and the reserves behind it. */
    static List<Fig> holders(Game g) {
        DebtManager ledger = g.getDebtManager();
        double home = ledger.getDomesticPrincipal(), away = ledger.getForeignPrincipal(), all = home + away;
        return List.of(
                money("home", "OWED AT HOME", home, "in " + Money.ours()),
                money("abroad", "OWED ABROAD", away, away > 0 ? usd(ledger.getForeignPrincipalUsd()) : "nothing"),
                Fig.of("awayShare", "ABROAD", all > 0 ? away / all : Double.NaN, all > 0 ? pc1(away / all) : "—", "of all that is owed"),
                money("reserves", "RESERVES", g.getForeignAccounts().getReserves(), coverMonths(ledger.getImportCover()) + " of imports"));
    }

    /* ----- your rate ----- */

    /** YOUR RATE's: what the city borrows at and the dial it is built on, named apart; the ten-year; its real rate; the inflation priced. */
    static List<Fig> rate(Game g) {
        DebtManager ledger = g.getDebtManager();
        return List.of(
                rate("yourRate", YOUR_RATE, g.getInterestRate(), "rated " + g.getCreditRating()).in(ledger.atCeiling() ? Palette.BAD : Palette.TEXT_HEAD),
                policyRate(g),
                rate("ten", "10-YEAR", ledger.curveRate(120), "the zero rate"),
                rate("real", "REAL 10-YEAR", ledger.fairRealCoupon(120, 0), "a new linked bond"),
                rate("priced", "INFLATION PRICED", ledger.breakevenInflation(120, 0), "a year, over ten"));
    }

    /* ----- the book ----- */

    /** THE BOOK's five (mockup 3): the desk's own, so each is the total of its column. What closing it would book is the totals row's. */
    static List<Fig> book(Game g, BookDesk desk) {
        int n = desk.lines().size();
        double annual = annualGdp(g.getEconomyManager().getNationalAccounts());
        return List.of(
                money("face", "OWED, AT FACE", desk.face(), n + (n == 1 ? " line" : " lines") + (annual > 0 ? ", " + FinancesScreen.pc(desk.face() / annual) + " of GDP" : "")),
                money("carried", "CARRIED", desk.carried(), "what the books say"),
                money("worth", "WORTH TODAY", desk.worth(), "on today's curve"),
                money("coupon", "COUPON", desk.coupon(), "a month, in cash"),
                money("point", "A POINT ON THE CURVE", desk.valueOfAPoint(), "moves the worth"));
    }

    /* ----- a line ----- */

    /**
     * A LINE's, on its page and on Close it now: what is owed on it, what the books carry it at, what it is worth today, its
     * coupon a month ("discount" for a line with none, a bill's) and its yield today: the real one for a linker and the one
     * on the payments the market expects for a floater, as the book's table says them (FinanceSheets.book). The desk's own
     * figures for the line, struck once (Game.bookLine()).
     */
    static List<Fig> line(Game g, BookDesk.Line l) {
        Debt debt = l.debt();
        boolean linker = debt instanceof InflationLinkedBond, floater = debt instanceof FloatingRateNote;
        double yield = linker ? l.realYield() : l.yield();
        return List.of(
                money("face", "FACE", l.face(), "falls due " + CityCalendar.until(g.getMonth(), debt.getMaturityMonth())),
                money("carried", "CARRIED", l.carried(), String.format("%.2f per 100", l.carriedPer100())),
                money("worth", "WORTH TODAY", l.worth(), "on today's curve"),
                l.coupon() < Money.NOTHING ? Fig.of("coupon", "COUPON", l.coupon(), "discount", "wears off as interest")
                        : money("coupon", "COUPON", l.coupon(), "a month, at " + FinanceSheets.coupon(l)),
                rate("yield", "YIELD", yield, linker ? "real, today" : floater ? "expected, today" : "today"));
    }

    /* ----- money ----- */

    /** MONEY's: what the public holds, what the central bank has made, its equity, and what it has advanced the treasury. */
    static List<Fig> moneyPage(Game g) {
        CentralBank cb = g.getCentralBank();
        List<Fig> out = new ArrayList<>(List.of(
                money("m2", "M2", g.getM2(), "what the public holds"),
                money("m0", "M0", cb.m0(), "what the central bank made"),
                money("assets", "IT HOLDS", cb.totalAssets(), "the central bank's book"),
                money("equity", "ITS EQUITY", cb.equity(), "holds less owes").in(cb.equity() < 0 ? Palette.BAD : Palette.TEXT_HEAD)));
        if (cb.getAdvancesToTreasury() > 0) {
            out.add(money("advanced", "ADVANCED", cb.getAdvancesToTreasury(), "to the treasury").in(Palette.WARN));
        }
        return out;
    }

    /* ----- the bond market ----- */

    /** The businesses' bonds: the face outstanding, its share of all they owe, the coupons by face, and how many businesses have one. */
    static List<Fig> bonds(Game g) {
        BondMarket market = g.getBondMarket();
        double face = market.totalFace(), business = g.getEconomyManager().getBusinessDebtManager().getEverythingOwed();
        int n = market.getBonds().size(), issuers = market.byIssuer().size();
        return List.of(
                money("bonds.face", "OUTSTANDING", face, n + (n == 1 ? " bond" : " bonds")),
                new Fig("bonds.share", "OF BUSINESS DEBT", business > 0 ? face / business : Double.NaN, business > 0 ? pc1(face / business) : "—",
                        "of " + Money.money(business) + ", loans and bonds", Palette.TEXT_HEAD, null, null, null),
                new Fig("bonds.coupon", "AVERAGE COUPON", face > 0 ? market.averageCoupon() : Double.NaN, face > 0 ? pct2(market.averageCoupon()) : "—", "weighted by face", Palette.TEXT_HEAD, null, null, null),
                new Fig("bonds.issuers", "ISSUERS", issuers, String.valueOf(issuers), issuers == 1 ? "business with a bond out" : "businesses with a bond out", Palette.TEXT_HEAD, null, null, null));
    }

    /** One bond's book: what is owed on it, its coupon, what it is worth at the curve and its issuer's risk with the yield there, and its last trade. */
    static List<Fig> bond(Game g, CorporateBond b) {
        BondMarket market = g.getBondMarket();
        int month = g.getMonth();
        double last = market.lastPrice(b), worth = market.modelPrice(b, month), yield = market.modelYield(b, month);
        return List.of(
                money("bond.face", "OWED", b.face(), "due " + CityCalendar.formatShort(b.maturityMonth())),
                rate("bond.coupon", "COUPON", b.coupon(), "a year, paid monthly"),
                new Fig("bond.worth", "WORTH", worth, FinancesScreen.per100(worth), "per 100", Palette.TEXT_HEAD, "At the curve and its issuer's risk: what the rule bids.", null, null),
                rate("bond.yield", "ITS YIELD", yield, "at that worth"),
                new Fig("bond.last", "LAST TRADED", last, Double.isNaN(last) ? "not yet" : FinancesScreen.per100(last),
                        Double.isNaN(last) ? "no trade yet" : "per 100, " + CityCalendar.formatShort(market.bookOf(b).lastTradeMonth()), Palette.TEXT_HEAD, null, null, null));
    }

    /* ----- the city's fund ----- */

    /** The fund's: what it is worth, what it has made since it began, its cash, what came in last month and what it paid the treasury. */
    static List<Fig> fund(Game g) {
        FundView.Portfolio p = FundView.portfolio(g);
        FundScreen.Hero h = FundScreen.hero(g, null);
        int lots = FundView.positions(g).size();
        return List.of(
                money("fund.worth", "WORTH", p.value(), lots == 0 ? "all of it cash" : lots + (lots == 1 ? " holding" : " holdings") + " and its cash"),
                new Fig("fund.made", "MADE SINCE IT BEGAN", p.gain(), Money.signed(p.gain(), false),
                        p.putIn() > 0 ? "on " + Money.money(p.putIn()) + " put in" : "nothing put in yet", FinanceSheets.gainTone(p.gain()),
                        "Its worth, plus all it has paid out, less all that was put in: what every year of it has made, the dividends, coupons and lending fees with the prices.", null, null),
                money("fund.cash", "ITS CASH", p.cash(), p.reserved() > 0 ? Money.money(p.reserved()) + " held for your orders" : "it earns nothing"),
                // A fifth of the panel holds two lines of a note: the whole ones are the wide strip's, and in the panel the tips'.
                new Fig("fund.income", "INCOME LAST MONTH", p.incomeLastMonth(), Money.money(p.incomeLastMonth()),
                        FundScreen.INCOME_KINDS.equals(h.incomeNote()) ? "dividends, coupons" : h.incomeNote(), Palette.TEXT_HEAD, FinancesScreen.upFirst(FundScreen.INCOME_KINDS) + ".", null, null)
                        .inFull(h.incomeNote()),
                new Fig("fund.paid", "PAID THE TREASURY", p.transferLastMonth(), Money.money(p.transferLastMonth()), h.transferTone() == null ? "last month" : "not all of it",
                        h.transferTone() == null ? Palette.TEXT_HEAD : h.transferTone(), null, null, null).inFull(h.transferNote()));
    }

    /** A security's page: its price, what the fund holds of it at its mark, and what it has made on it. */
    static List<Fig> security(Game g, String key) {
        FundScreen.Security s = FundScreen.security(g, key);
        double worth = 0, cost = 0, unrealized = 0, all = 0;
        boolean held = false;
        for (FundView.Position p : FundView.positions(g)) {
            if (!FundView.sameLot(key, p.key())) continue;
            held = true;
            worth += p.value();
            cost += Double.isNaN(p.acb()) ? 0 : p.acb();
            unrealized += Double.isNaN(p.unrealized()) ? 0 : p.unrealized();
            all += p.totalReturn();
        }
        List<Fig> out = new ArrayList<>();
        // What the price is stands whole under the name on both forms; the cell says it on hovering.
        out.add(new Fig("sec.price", "PRICE", s.raw(), s.price(), null, Palette.TEXT_HEAD, s.priceNote() == null ? null : FinancesScreen.upFirst(s.priceNote()) + ".", null, null));
        out.add(money("sec.worth", "YOU HOLD", worth, held ? "at cost " + Money.money(cost) : "none of it"));
        out.add(new Fig("sec.unrealized", "UNREALIZED", unrealized, Money.signed(unrealized, false), held && cost > 0 ? FinanceSheets.ofCarried(unrealized / cost) : "", FinanceSheets.gainTone(unrealized), null, null, null));
        out.add(new Fig("sec.all", "MADE IN ALL", all, Money.signed(all, false), "with what it paid", FinanceSheets.gainTone(all), null, null, null));
        return out;
    }

    /** The figure of a list asked by its id; null for none. */
    static Fig find(List<Fig> figs, String id) {
        for (Fig f : figs) if (f.id().equals(id)) return f;
        return null;
    }
}
