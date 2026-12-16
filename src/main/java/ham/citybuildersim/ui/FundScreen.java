package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.ui.Pieces.Column;
import ham.citybuildersim.ui.Pieces.Look;
import ham.citybuildersim.ui.Pieces.Pnl;
import ham.citybuildersim.ui.Pieces.Press;
import ham.citybuildersim.ui.Pieces.Segment;
import ham.citybuildersim.ui.Pieces.Tick;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.Statement.statementLine;
import static ham.citybuildersim.ui.FinancesScreen.caption;
import static ham.citybuildersim.ui.FinancesScreen.card;
import static ham.citybuildersim.ui.FinancesScreen.cardLine;
import static ham.citybuildersim.ui.FinancesScreen.figure;
import static ham.citybuildersim.ui.FinancesScreen.keyRow;
import static ham.citybuildersim.ui.FinancesScreen.line;
import static ham.citybuildersim.ui.FinancesScreen.muted;
import static ham.citybuildersim.ui.FinancesScreen.pair;
import static ham.citybuildersim.ui.FinancesScreen.per100;
import static ham.citybuildersim.ui.FinancesScreen.seg;
import static ham.citybuildersim.ui.FinancesScreen.words;

/**
 * The city's fund on the Finances tab, as a brokerage (0.7.39), one page since UX22: a verdict, its worth over the years, what it holds as a treemap with a Search box, its cash last month as a waterfall and its rules docked beside the panel - and a page a security with the order ticket beside the fund's position in it.
 *
 * WHY. Jerus, the morning after 0.7.38: "when you click buy manually i want
 * it to be like wealthsimple trade type kinda like a brokerage, where you can
 * search the shares and bonds and see and all, and also the city fund should
 * show pnl and acb and all that". The fund was two pages in FinancesScreen:
 * Holdings, which said what it held at its marks and nothing of what it had
 * cost, and By hand, a company chip, a bond chip, an amount and a Buy at fair
 * value - which, in both of the research cities, filled nothing, because
 * nobody was asking at or under fair (the project's spec-fund-0739.md, 1.4).
 *
 * WHAT IT IS. One page under Finances' frame - PAGES; its four old names, Portfolio, Search, Activity and Rules & cash, land on it, scrolled to their part (asked()) - and a page a
 * security, reached from any row ("Finances › The city's fund › Automotive"),
 * with a way back to the page it was opened from ("‹ Portfolio"). Every
 * figure is FundView's, the model's pure door
 * to the fund (and so FundLedger's cost basis): nothing here adds a column
 * up. The words each page composes are worked out without a node, by the
 * static methods under WORDS, so a probe reads every one of them on a played
 * city. The cards that were the Holdings page - the dial, the transfer to
 * the treasury, the rescue book, WHAT IT HOLDS and the rule's aim - moved
 * here whole (Rules & cash, Portfolio; the withdrawal's dial joined Rules &
 * cash in 0.7.48); By hand's amount, chips and buttons are the
 * ticket, Search and a security's page (the spec's 4.8, nothing lost).
 *
 * COLOURS. P&L is a verdict - did this purchase make or lose the city money -
 * so it is green and red (Pieces.pnl(), the spec's D7), always with a sign
 * and an arrow; nothing else here is: a price, its move, a yield and every
 * chart line are in ink or their area's colour.
 */
final class FundScreen {

    /** The window this screen draws into, and the tab it is drawn on. */
    private final UserInterface ui;
    private final FinancesScreen fin;

    FundScreen(UserInterface ui, FinancesScreen fin) {
        this.ui = ui;
        this.fin = fin;
    }

    /* =====================================================================
       THE PAGES
       ===================================================================== */

    /** The area's name on Finances. */
    static final String AREA = "The city's fund";

    /** The fund's one page (UX22; four until then, 0.7.39: Portfolio, Search, Activity, Rules & cash). */
    static final String[] PAGES = {"Portfolio"};
    /** ...and its icon. */
    static final String[] ICONS = {Icons.SAFE};

    /** An older door's page by its new name: Holdings is Portfolio, By hand is Search (Government's doors still say Holdings), and the four pages are the one page's (asked() says which part). */
    static String pageFor(String page) {
        if (page == null) return null;
        return switch (page) {
            case "Holdings", "By hand", "Search", "Activity", "Rules & cash" -> PAGES[0];
            default -> page;
        };
    }

    /** The months of Activity shown outside the older calendar years' folds. */
    static final int ACTIVITY_MONTHS = 12;

    /** The first Search results shown, and the additional rows each Show more reveals. */
    static final int SEARCH_ROWS = 40;

    /** The rows of a security's own record under its book. */
    static final int SECURITY_ROWS = 12;

    /** The closed lots the Portfolio's CLOSED card lists before its fold. */
    static final int CLOSED_ROWS = 8;

    /** The most closed lots the CLOSED card lists with its fold open, the newest; the older are counted, not drawn (CD9: a fund 2,400 months old had closed 5,562, and the fold drew every one, over a gigabyte of nodes, which took KeptCheck past its heap). */
    static final int CLOSED_FOLD_ROWS = 200;

    /** The least money step in founding thousands for transfers and fund orders; larger steps follow the amount. */
    static final double MONEY_STEP = 1_000;

    /** The security page's two columns at the 1,389 window: the picture and its facts, then the position and the ticket. */
    static final double LEFT = 812, RIGHT = 412;

    /* ----- what is kept across the clock's redraws: the page, the box, the ticket ----- */

    /** The security open, by its lot key ("S:Automotive", "B:142"), or null; and the page it was opened from. */
    String security;
    String cameFrom = "Portfolio";

    /** The search box's words and its chip; Activity's chip and how many months it shows. */
    String query = "";
    String filter = "All";
    String group = "All";
    int activityMonths = ACTIVITY_MONTHS;
    int searchRows = SEARCH_ROWS;
    private String resultsQuery = "", resultsFilter = "All";

    /** Folds and opened rows, by key. */
    final Set<String> open = new HashSet<>();

    /** The charts' windows and the lines their legends switched off. */
    final ChartModel worthWindow = new ChartModel(), priceWindow = new ChartModel();
    /** ...the fund's: what was put in less what was taken out is off its chart until asked for, so the axis is the worth's own (UX11). */
    final Set<String> worthHidden = new HashSet<>(List.of("fundNet")), priceHidden = new HashSet<>();

    /** The search box, and whether the player was typing in it when the month redrew the page. */
    TextField box;

    /**
     * THE TICKET, kept on the screen: which security it is for, buy or sell,
     * by amount or by quantity, the figure, the price (FAIR, BID, ASK, LAST,
     * or OWN - fair value moved by `steps` per cent), and whether it is at
     * its review. A new security starts it afresh. The price is kept as its
     * kind, not its number, so a month re-strikes it with the book.
     */
    String ticketKey;
    boolean buy = true;
    boolean byAmount = true;
    MoneyDraft amount = MoneyDraft.NONE;
    String priceKind = FAIR;
    int steps = 0;
    boolean review = false;

    /** The ticket's prices. */
    static final String FAIR = "fair", BID = "bid", ASK = "ask", LAST = "last", OWN = "own";

    /**
     * A MONTH LANDING (the spec's 5): whether the tab was showing before this
     * draw (FinancesScreen sets it), the page and the month last drawn, and
     * the worth the hero said then. Only when the same page is redrawn where
     * it stands in a later month does the worth count on from what it said
     * (SectorScreen.countUp(), City History's since 0.7.37) and a holding's
     * payment pop.
     */
    boolean here;
    private String drawnPage;
    private int drawnMonth = -1;
    private double shownWorth = Double.NaN;

    /** The units shownWorth was shown in (Kept.units()): a reform since, and it is a figure of the old money, counted up from never (REV-CUR1 delta 7, 12). */
    private int shownWorthUnits = -1;
    private boolean landed;

    /** The words HOLDINGS' own box was asked for (UX11). */
    String holdingAsked = "";

    /** A fold's press: open, or shut again. */
    private void fold(String key) {
        if (!open.remove(key)) open.add(key);
        redraw();
    }

    /** Another city opened (FinancesScreen.leaveCity()): no security open and no ticket - a lot's key names another lot there - no month drawn, and the charts back on their range. */
    void leaveCity() {
        security = null;
        cameFrom = "Portfolio";
        ticketKey = null;
        buy = true;
        byAmount = true;
        amount = MoneyDraft.NONE;
        priceKind = FAIR;
        steps = 0;
        review = false;
        loansKind = LoanPackage.Kind.INSURED;
        loansAmount = MoneyDraft.NONE;
        here = false;
        drawnPage = null;
        drawnMonth = -1;
        shownWorth = Double.NaN;
        shownWorthUnits = -1;
        landed = false;
        holdingAsked = "";
        searched = false;
        part = null;
        worthWindow.reset();
        priceWindow.reset();
    }

    /** Draws one of the fund's pages - or the security open - into `page`. */
    void draw(VBox page, String name) {
        String drawing = security != null ? "security:" + security : name == null ? "" : name;
        int month = ui.game.getMonth();
        // Kept (KP5): only at a clock speed a figure can follow (UserInterface.countsUp(), KP1's rule): at 50x a month lands every 100 ms.
        landed = here && drawing.equals(drawnPage) && drawnMonth >= 0 && month != drawnMonth && ui.countsUp();
        drawnPage = drawing;
        drawnMonth = month;
        if (security != null) { securityPage(page); return; }
        fundPage(page);
        landOnPart();
    }

    /** Opens a security's page from the page drawn now. */
    void openSecurity(String key) {
        if (key == null) return;
        if (security == null) cameFrom = fin.financePage == null ? "Portfolio" : fin.financePage;
        security = key;
        if (!key.equals(ticketKey)) resetTicket(key);
        fin.financeArea = AREA;
        ui.innerScrollAt.remove("showFinanceMenu:body");
        fin.showFinanceMenu();
    }

    /** Back to the page the security was opened from. */
    void back() {
        String to = cameFrom;
        fin.open(AREA, to, null);
    }

    /** A page of the fund, from a door. */
    void go(String page) { fin.open(AREA, page, null); }

    private void redraw() { fin.showFinanceMenu(); }

    /* =====================================================================
       WORDS - every figure and sentence the pages compose, worked out
       without a node (pure: the probe reads them)
       ===================================================================== */

    /** The city's sign. */
    static String sym(Game g) { return g.getCurrency().symbol(); }

    /** Local money: "$2.4M", "−$725k". */
    static String d(Game g, double thousands) { return money(thousands); }

    /** ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". */
    static String signed(Game g, double thousands) {
        return Double.isFinite(thousands) ? Money.signed(thousands, false) : "—";
    }

    /** A price a unit: a share's money ("$101,771", "$0.942"), or a bond's per 100 ("102.80 per 100"). */
    static String price(Game g, boolean bond, double p) {
        if (!Double.isFinite(p) || !(p > 0)) return "—";
        return bond ? per100(p) + " per 100" : unitPrice(p);
    }

    /** Shares: two places from one ("553.73"), four under it ("0.0076"), and none at all as "0". */
    static String shares(double n) {
        if (!Double.isFinite(n)) return "—";
        double a = Math.abs(n);
        if (a == 0) return "0";
        if (a >= 1) return String.format("%,.2f", n);
        if (a < 0.00005) return "under 0.0001";
        return String.format("%.4f", n);
    }

    /** Units of a holding: shares, or face in money. */
    static String units(Game g, boolean bond, double n) {
        return bond ? d(g, n) + " of face" : shares(n) + (Math.abs(n - 1) < 1e-9 ? " share" : " shares");
    }

    /** A share as a percentage, to one place, with a true minus. */
    static String pct1(double share) {
        return Formats.INSTANCE.percentage(share, "%.1f%%").replace('-', '−');
    }

    /** A unit share as "a tenth" or "a 24th": the dial the sentence names (the fund's sale of the excess, its idle cash's transfer), not a copy of it. */
    static String nth(double share) {
        long n = Math.round(1 / share);
        if (n == 10) return "a tenth";
        long tens = n % 100, ones = n % 10;
        String suffix = tens >= 11 && tens <= 13 ? "th" : ones == 1 ? "st" : ones == 2 ? "nd" : ones == 3 ? "rd" : "th";
        boolean an = String.valueOf(n).startsWith("8") || n == 11 || n == 18;
        return (an ? "an " : "a ") + n + suffix;
    }

    /** ...signed: "+14.4%". */
    static String signedPct(double share) {
        if (!Double.isFinite(share)) return "—";
        return Formats.INSTANCE.change(share == 0 ? 0 : share, 0, "%+,.1f%%").replace('-', '−');
    }

    /** A move in ink with its arrow: "▲ +4.3%", or "unchanged" when it rounds to none - never a verdict's colour. */
    static String move(double share) { return move(share, 0); }

    /** An observed move over its actual span; the common formatter chooses its readable unit. */
    static String move(double share, int months) {
        if (!Double.isFinite(share)) return null;
        if (Math.abs(share) < 0.0005) return "unchanged";
        String arrow = share > 0 ? "▲ " : share < 0 ? "▼ " : "";
        return arrow + Formats.INSTANCE.change(share, months, "%+,.1f%%").replace('-', '−');
    }

    /** The time a bond has left: "3y 5m left", "5 months left", "a month left", "falls due this month". */
    static String left(int now, int maturity) {
        int r = maturity - now;
        if (r <= 0) return "falls due this month";
        if (r == 1) return "a month left";
        return CityCalendar.until(now, maturity).replaceFirst("^in ", "") + " left";
    }

    /** A month as the pages date things: "Apr 2197". */
    static String month(int m) { return CityCalendar.formatShort(m); }

    /** A security's name by its key: the company's, "the rescue book", or the bond's. */
    static String securityName(Game g, String key) {
        if (key == null) return "";
        if (key.equals(FundLedger.PREFERRED_KEY)) return "The bank's preferred";
        if (key.equals(FundLedger.WARRANTS_KEY)) return "Warrants on the bank";
        if (key.equals(FundLedger.PACKAGES_KEY)) return "Loans from the bank";
        int c = FundView.companyOf(key);
        if (c >= 0) return Equity.COMPANIES[c];
        int id = FundView.bondIdOf(key);
        CorporateBond b = g.getBondMarket().bond(id);
        if (b != null) return FundView.bondName(b);
        FundLedger.Lot lot = g.getFund().getLedger().lot(key);
        return lot != null ? lot.name() : "Bond #" + id;
    }

    /* ------------------------------ the hero ------------------------------ */

    /**
     * The Portfolio's hero, in words: the fund's worth; its return over the
     * chart's window ("▲ +D$X (+Y%) over 10Y", or since when it was
     * recorded) in P&L's colour; since it began, exactly; and its three
     * small figures - cash, last month's income, the transfer.
     */
    record Hero(String value, String ret, String retTone, String since, String sinceInfo,
                String cash, String cashNote, String income, String incomeNote, String transfer, String transferNote,
                String transferTone, String recorded) { }

    static Hero hero(Game g, ChartModel window) {
        FundView.Portfolio p = FundView.portfolio(g);
        HistorySave h = g.getHistorySave();
        String ret, tone = Palette.TEXT_MUTED, recorded = null;
        if (h.months() > 0 && window != null && window.span() > 0) {
            int lo = window.firstMonthShown(), hi = window.lastMonthShown();
            FundView.RangeReturn r = FundView.rangeReturn(h, lo, hi);
            String over = wholeRange(window) && r.recordedFrom() <= lo ? "over " + rangeName(window.range())
                    : "from " + month(r.fromMonth()) + " to " + month(r.toMonth());
            if (r.recorded()) {
                Pnl pnl = pnl(sym(g), r.gain(), r.pct());
                ret = pnl.text() + " " + over;
                tone = pnl.tone();
                if (r.recordedFrom() > lo) recorded = "recorded from " + month(r.recordedFrom()) + " on";
            } else {
                ret = r.recordedFrom() >= 0 ? "recorded from " + month(r.recordedFrom()) + " on: a month more to compare"
                        : "not recorded yet: its worth is kept from this build on, a month at a time";
            }
        } else {
            ret = "not recorded yet: its worth is kept from this build on, a month at a time";
        }
        String since;
        if (p.putIn() > 0) {
            since = "Since it began: " + pnl(sym(g), p.gain(), Double.NaN).text().replaceFirst("^[▲▼] ", "")
                    + " on " + d(g, p.putIn()) + " put in" + (Double.isFinite(p.multiple())
                    ? " · " + Formats.factor(p.multiple()) : "");
        } else {
            since = "Since it began: nothing put in yet";
        }
        TreasuryFund f = g.getFund();
        String sinceInfo = String.format("What the city has put in: %s of pay-ins (its yearly share %s, by hand %s), %s for the "
                        + "bank's rescues and %s of the bank's preferred - %s in all. What it has taken out: %s of the "
                        + "monthly transfer and %s drawn out by hand - %s. It is worth %s now, so it has made %s: worth plus "
                        + "taken out less put in. Exact on any save, from the fund's own record of every flow in and out.",
                d(g, f.getPaidInFromSurplus() + f.getPaidInFromCash() + f.getHandPaidIn()),
                d(g, f.getPaidInFromSurplus() + f.getPaidInFromCash()), d(g, f.getHandPaidIn()), d(g, f.getRescuesPaid()),
                d(g, f.getPreferredBought()), d(g, p.putIn()), d(g, f.getTransfersPaid()), d(g, f.getHandDrawnOut()),
                d(g, p.takenOut()), d(g, p.value()), signed(g, p.gain()));
        String cashNote = p.reserved() > 0 ? d(g, p.reserved()) + " held for your orders; it earns nothing"
                : "waits for the book; it earns nothing";
        String incomeNote = incomeNote(p.transferLastMonth(), p.incomeLastMonth());
        String transferNote = p.transferShort() > 0 ? d(g, p.transferShort()) + (g.getFund().getToRaise() > 0
                        ? " of it sold for, to pay next month" : " of it not paid, for want of cash")
                : withdrawalShare(g.getFund().getWithdrawal());
        return new Hero(d(g, p.value()), ret, tone, since, sinceInfo, d(g, p.cash()), cashNote, d(g, p.incomeLastMonth()),
                incomeNote, d(g, p.transferLastMonth()), transferNote,
                // Amber only for what is not paid (0.7.102, Jerus's B): over the default the short is what the step
                // sells for and the next month pays - a policy, not a warning - as Finances' fund summary has it.
                p.transferShort() > 0 && !(g.getFund().getToRaise() > 0) ? Palette.WARN : null, recorded);
    }

    /** Whether a window shows the whole of a named range ("over 10Y"): picked by its chip, not moved since, not "All", and the history at least that long - else the window says its months. */
    static boolean wholeRange(ChartModel window) {
        return window.onRange() && window.range() != ChartModel.ALL && window.monthsShown() >= window.range();
    }

    /** A range's name: "1Y", "10Y", "All". */
    static String rangeName(int range) {
        for (int i = 0; i < ChartModel.RANGES.length; i++) if (ChartModel.RANGES[i] == range) return ChartModel.RANGE_NAMES[i];
        return ChartModel.RANGE_NAMES[ChartModel.RANGE_NAMES.length - 1];
    }

    /* ------------------------------ the holdings ------------------------------ */

    /**
     * One row of HOLDINGS: its group, the lot's key, its name and the line
     * under it, the units, the price and its staleness, the worth, the
     * average cost and whether it was counted at market value, the
     * unrealized P&L, and the holding's share of the fund; and what it paid
     * in the month just landed, when it paid anything (the spec's 5).
     */
    record Holding(String group, String key, String name, String sub, int company, int bondId, String issuer,
                   String units, String price, String priceNote, String value, String average, String averageTag,
                   Pnl unrealized, double share, double worth, String paidNow) { }

    /** The holdings' groups, in the page's order. */
    static final String SHARES = "COMPANY SHARES", RESCUE = "THE RESCUE BOOK", BONDS = "BONDS", LOANS = "LOANS FROM THE BANK";

    /**
     * What the fund's income is made of, in words (LF1c): a share lot's income holds the lending fees the world pays for the shares the
     * market book lent a short (FundLedger.lendingFee()) beside its dividends, and a bond's its coupons. It said dividends and coupons
     * only, and the fees were in the figure with no name.
     */
    static final String INCOME_KINDS = "dividends, coupons and lending fees";

    /** The note under INCOME LAST MONTH: how much of the transfer the income covered when there was both, else what the income is made of. */
    static String incomeNote(double transferLastMonth, double incomeLastMonth) {
        return transferLastMonth > 0 && incomeLastMonth > 0
                ? "covered " + pct1(incomeLastMonth / transferLastMonth).replace(".0%", "%") + " of the transfer"
                : INCOME_KINDS;
    }

    /** The label of a lot's income on its page, by its kind: coupons for a bond; dividends and the lending fees for the market book's shares, which the fee is credited to; dividends for the rescue book's, the preferred's and the rest. */
    static String incomeLabel(String kind) {
        if (FundView.BOND.equals(kind)) return "Coupons";
        if (FundView.PACKAGES.equals(kind)) return "Interest, net of servicing";
        return FundView.SHARE.equals(kind) ? "Dividends and lending fees" : "Dividends";
    }

    /** The record's line for a security written off with what it was: a bond's face is gone, a company's shares go with the company (LF1c: it said "its face gone" of both). */
    static String writtenOffWords(String name, boolean bond) {
        return "Written off: " + name + (bond ? ", its face gone" : ", its shares gone with the company");
    }

    /** The record's one line a month for the fees the world paid on the shares the market book lent a short, in this many companies (LF1c: it was the row's kind, LENDING_FEE). */
    static String lendingFeeWords(double companies) {
        int n = (int) Math.round(companies);
        return "Lending fees from the world on the shares lent to a short in " + n + (companies == 1 ? " company" : " companies");
    }

    static List<Holding> holdings(Game g) {
        List<Holding> out = new ArrayList<>();
        double total = Math.max(0, g.fundValue());
        int now = g.getMonth();
        Formats.Unit unit = worthUnit(g);
        for (FundView.Position p : FundView.positions(g)) {
            boolean bond = p.isBond();
            String group = switch (p.kind()) {
                case FundView.SHARE -> SHARES;
                case FundView.BOND -> BONDS;
                case FundView.PACKAGES -> LOANS;
                default -> RESCUE;
            };
            FundLedger.Lot lot = g.getFund().getLedger().lot(p.key());
            String sub = switch (p.kind()) {
                case FundView.RESCUE -> "the rescue book · " + pct1(p.stake()) + " of the bank · "
                        + d(g, p.income() + p.incomeBefore()) + " of dividends on " + d(g, p.acb()) + " of cost";
                case FundView.SHARE -> pct1(p.stake()) + " of it";
                case FundView.BOND -> p.maturity() - now <= 12
                        ? String.format("%.2f%% · repays %s %s (%s)", p.coupon() * 100, d(g, p.units()),
                                p.maturity() - now <= 0 ? "this month" : CityCalendar.until(now, p.maturity()), month(p.maturity()))
                        : String.format("%.2f%% · %s · %s", p.coupon() * 100, month(p.maturity()),
                                CityCalendar.until(now, p.maturity()));
                case FundView.PREFERRED -> String.format("%.0f%% a year, at par", Bank.PREFERRED_RATE * 100);
                case FundView.PACKAGES -> "shares of the bank's mortgages and card balances, at what the borrowers owe";
                default -> "bought back or exercised; they cost nothing";
            };
            String priceNote = p.stale(now) ? (p.company() >= 0 && g.getExchange().markedAtFair(p.company())
                    ? "marked at fair value: the quote is its last trade, " : "the quote is its last trade, ") + month(p.priceMonth())
                    : p.isShare() && p.priceMonth() < 0 ? "never traded: the quote is fair value" : null;
            String avg = FundView.WARRANTS.equals(p.kind()) ? "nothing"
                    : FundView.PREFERRED.equals(p.kind()) ? "at par"
                    : FundView.PACKAGES.equals(p.kind()) ? "—" : price(g, bond, p.average());
            String tag = p.seeded() ? "cost from " + month(p.since()) : null;
            String bargain = bargain(lot, g.getFund().getLedger().moneyDust());
            if (bargain != null) tag = tag == null ? bargain : tag + " · " + bargain;
            String paidNow = lot != null && lot.lastIncomeMonth() == now && !Money.isZero(tidyMoney(money(lot.lastIncome())))
                    ? "paid +" + d(g, lot.lastIncome()) + " this month" : null;
            String unitsWords = FundView.PREFERRED.equals(p.kind()) ? d(g, p.units()) + " at par"
                    : FundView.PACKAGES.equals(p.kind()) ? d(g, p.units()) + " owed"
                    : FundView.WARRANTS.equals(p.kind()) ? shares(p.units()) + " shares' worth" : units(g, bond, p.units());
            String priceWords = FundView.PREFERRED.equals(p.kind()) ? "par" : FundView.PACKAGES.equals(p.kind()) ? "at balance" : price(g, bond, p.price());
            out.add(new Holding(group, p.key(), p.name(), sub, p.company(), p.bondId(), p.issuer(), unitsWords, priceWords,
                    priceNote, Formats.cell(p.value(), unit), avg, tag, pnl(sym(g), p.unrealized(), p.unrealizedPct()),
                    total > 0 ? p.value() / total : 0, p.value(), paidNow));
        }
        return out;
    }

    /** The one unit HOLDINGS' WORTH column takes (UX8): what the largest of its rows needs, an issuer's bonds being one row. */
    static Formats.Unit worthUnit(Game g) {
        Map<String, Double> rows = new LinkedHashMap<>();
        for (FundView.Position p : FundView.positions(g)) {
            rows.merge(FundView.BOND.equals(p.kind()) ? "issuer:" + p.issuer() : p.key(), p.value(), Double::sum);
        }
        return Formats.Unit.ofRows(rows.values().stream().mapToDouble(v -> v).toArray());
    }

    /** ...and SINCE IT BEGAN, BY KIND's four money columns': what the largest of them needs. */
    static Formats.Unit kindsUnit(Game g) {
        FundView.Portfolio p = FundView.portfolio(g);
        double most = Math.max(Math.abs(p.putIn()), Math.max(Math.abs(p.takenOut()), Math.abs(p.value())));
        for (FundView.Kind k : p.kinds()) {
            for (double v : new double[] {k.putIn(), k.gotBack(), k.worth(), k.income()}) most = Math.max(most, Math.abs(v));
        }
        return Formats.Unit.ofRows(most);
    }

    /** "bought 26% below value": a lot whose buys paid FundLedger.BARGAIN or more under what they bought was worth at the step's value (the spec's 5); null otherwise. */
    static String bargain(FundLedger.Lot lot, double moneyDust) {
        double underValue = lot == null ? Double.NaN : lot.underValue(moneyDust);
        if (!(underValue >= FundLedger.BARGAIN)) return null;
        return "bought " + Math.round(underValue * 100) + "% below value";
    }

    /** The lines of SINCE IT BEGAN, BY KIND, and its total. */
    record KindLine(String name, String putIn, String gotBack, String worth, String income, Pnl gain, String note) { }

    static List<KindLine> kinds(Game g) {
        List<KindLine> out = new ArrayList<>();
        FundView.Portfolio p = FundView.portfolio(g);
        TreasuryFund f = g.getFund();
        Formats.Unit unit = kindsUnit(g);
        for (FundView.Kind k : p.kinds()) {
            String note = null;
            if ("Company bonds".equals(k.name()) && f.getBondFaceLost() > 0) note = d(g, f.getBondFaceLost()) + " of face lost to defaults";
            if ("Preferred & warrants".equals(k.name()) && k.note() != null) note = "some cancelled by a rescue: the hole took it";
            if ("Loans from the bank".equals(k.name()) && f.getPackageLosses() > 0) note = d(g, f.getPackageLosses()) + " lost to the borrowers' defaults, borne by the fund";
            out.add(new KindLine(k.name(), Formats.cell(k.putIn(), unit), Formats.cell(k.gotBack(), unit), Formats.cell(k.worth(), unit), Formats.cell(k.income(), unit),
                    pnl(sym(g), k.gain(), k.putIn() > 0 ? k.gain() / k.putIn() : Double.NaN), note));
        }
        out.add(new KindLine("The fund", Formats.cell(p.putIn(), unit), Formats.cell(p.takenOut(), unit), Formats.cell(p.value(), unit), "",
                pnl(sym(g), p.gain(), p.putIn() > 0 ? p.gain() / p.putIn() : Double.NaN),
                "put in: pay-ins, rescues, preferred; got back: the transfers and draw-outs; worth: with its cash"));
        return out;
    }

    /** One closed lot: its name, the month it closed and why it closed, what it realized, what it paid. */
    record Closed(String key, String name, String when, Pnl realized, String income) { }

    static List<Closed> closed(Game g) {
        List<Closed> out = new ArrayList<>();
        for (FundLedger.Lot l : FundView.closedLots(g)) {
            String how = l.isBond() ? (l.proceeds() > 0 && l.maturity() >= 0 && l.closedMonth() >= l.maturity() ? "repaid "
                    : l.proceeds() > 0 ? "sold " : "written off ") : l.isRescue() ? "sold " : l.proceeds() > 0 ? "sold " : "taken in a rescue ";
            out.add(new Closed(l.key(), l.isRescue() ? l.name() + ", the rescue book" : l.name(), how + month(l.closedMonth()),
                    pnl(sym(g), l.realized(), l.acbOut() > 0 ? l.realized() / l.acbOut() : Double.NaN), d(g, l.income())));
        }
        return out;
    }

    /* ------------------------------ search ------------------------------ */

    /** One row of Search: its section, key, name and the line under it, its kind tag, price, move or yield, what the fund holds of it, and its sparkline. */
    record Found(String section, String key, String name, String sub, String tag, String price, String move,
                 String held, double[] spark, int company, String issuer) { }

    static List<Found> found(Game g, String query, String filter) {
        return found(g, FundView.search(g, query, filter));
    }

    /** Only the hits on show need their prices, dates and moves put into words. */
    static List<Found> found(Game g, List<FundView.Hit> hits) {
        List<Found> out = new ArrayList<>();
        int now = g.getMonth();
        for (FundView.Hit h : hits) {
            boolean bond = FundView.BOND.equals(h.kind());
            String sub, tag, mv;
            switch (h.kind()) {
                case FundView.BOND -> {
                    sub = h.issuer() + " · " + String.format("%.2f%%", h.coupon() * 100) + " · falls due "
                            + month(h.maturity());
                    tag = "BOND";
                    mv = "yields " + pct2(h.yield()) + " · " + left(now, h.maturity());
                }
                case FundView.CLOSED -> {
                    FundLedger.Lot l = g.getFund().getLedger().lot(h.key());
                    sub = "closed " + month(h.priceMonth()) + (l == null ? "" : ": realized "
                            + pnl(sym(g), l.realized(), Double.NaN).text() + ", income " + d(g, l.income()));
                    tag = "CLOSED";
                    mv = "no longer on any book";
                }
                case FundView.PREFERRED -> { sub = "held, not traded"; tag = "PREFERRED"; mv = pct2(h.yield()) + " a year"; }
                case FundView.WARRANTS -> { sub = "held, not traded"; tag = "WARRANTS"; mv = ""; }
                case FundView.PACKAGES -> { sub = "held, not traded"; tag = "LOANS"; mv = ""; }
                default -> {
                    sub = h.priceMonth() >= 0 ? "the quote · last traded " + month(h.priceMonth()) : "the quote · never traded";
                    tag = h.company() == Equity.BANK ? "BANK" : "SHARES";
                    String m = move(h.move());
                    mv = m != null ? m + " over 1Y"
                            : FundView.recordShort(g.getHistorySave(), h.name(), FundView.MOVE_MONTHS)
                            ? "1Y: its record is shorter than a year" : "1Y: not recorded precisely enough";
                }
            }
            String priceWords = FundView.PREFERRED.equals(h.kind()) ? "par" : FundView.CLOSED.equals(h.kind()) ? ""
                    : FundView.PACKAGES.equals(h.kind()) ? "at balance" : price(g, bond, h.price());
            out.add(new Found(h.section(), h.key(), h.name(), sub, tag, priceWords, mv,
                    h.held() > 0 ? "held " + d(g, h.held()) : "", h.spark(), h.company(), h.issuer()));
        }
        return out;
    }

    /* ------------------------------ a security ------------------------------ */

    /** A security's head and its eight facts, in words. */
    record Security(String name, String tag, String price, double raw, String priceNote, List<String[]> facts) { }

    static Security security(Game g, String key) {
        int now = g.getMonth();
        int c = FundView.companyOf(key);
        List<String[]> facts = new ArrayList<>();
        if (c >= 0) {
            Exchange ex = g.getExchange();
            Equity reg = g.getEquity();
            OrderBook book = ex.bookOf(c);
            double p = ex.price(c);
            // The price is the quote (EM2): the middle of the book, or the last trade held inside a side that stands; only a quote that is
            // the last trade itself grows stale, and is marked at fair value a year on.
            boolean lastIsQuote = ex.quoteIsLastTrade(c);
            String note = "the quote: " + ex.quoteWords(c) + (ex.hasTraded(c) ? "; last traded " + month(book.lastTradeMonth()) : "")
                    + (ex.markedAtFair(c) ? " - the city's holding is marked at fair value, a year on; the others' at it"
                        : lastIsQuote && now - book.lastTradeMonth() > FundView.STALE_MONTHS ? " - every holding is marked at it" : "");
            double div = reg.dividendPerShareAnnual(c);
            facts.add(new String[] {"PRICE", price(g, false, p), "the quote: " + ex.quoteWords(c)});
            facts.add(new String[] {"FAIR VALUE", price(g, false, ex.fair(c)), reg.valuedOnRecord(c)
                    ? String.format("spare cash (%s a share), after its cost cushion and %s lab stake, plus yearly net income at %.0f%%",
                            price(g, false, ex.fairSpare(c)), d(g, g.getCompanyReserved(c)), Equity.requiredReturn(DebtManager.WORLD_BASE_RATE) * 100)
                    : "on its prospects in its first year: book, or its dividend capitalised"});
            facts.add(new String[] {"MARKET VALUE", d(g, ex.marketCap(reg, c)), "every share in owners' hands, at the price"});
            facts.add(new String[] {"DIVIDEND", div > 0 ? price(g, false, div) + " a share a year" : "none this year",
                    div > 0 ? pct2(ex.yieldAt(reg, c, p)) + " at the price" : "it paid nothing over the last twelve months"});
            facts.add(new String[] {"THE FUND'S SHARE", pct1(reg.cityShare(c)), reg.getCityRescueShares(c) > 0
                    ? pct1(reg.getShares(c) > 0 ? reg.getCityRescueShares(c) / reg.getShares(c) : 0) + " of it the rescue book"
                    : "both books"});
            double mkt = reg.getShares(c) > 0 ? reg.getCityMarketShares(c) / reg.getShares(c) : 0;
            facts.add(new String[] {"AGAINST THE CAP", pct1(mkt) + " of " + pct1(TreasuryFund.OWNERSHIP_LIMIT).replace(".0", ""),
                    "past it the rule sells " + nth(TreasuryFund.LIMIT_SALE_SHARE) + " of the excess a month at fair value"});
            facts.add(new String[] {"IN ISSUE", shares(reg.getShares(c)), "shares"});
            double bid = ex.bestBid(c), ask = ex.bestAsk(c);
            facts.add(new String[] {"BID / ASK / LAST", (Double.isNaN(bid) ? "none" : price(g, false, bid)) + " / "
                    + (Double.isNaN(ask) ? "none" : price(g, false, ask)) + " / "
                    + (ex.hasTraded(c) ? price(g, false, ex.lastTrade(c)) : "none"), c == Equity.BANK
                    ? "the desk's asks are new shares; the fund never buys them"
                    : "on today's book, the step posts it afresh; last traded " + (ex.hasTraded(c) ? month(book.lastTradeMonth()) : "never")});
            String tag = c == Equity.BANK ? "BANK" : "SHARES";
            return new Security(Equity.COMPANIES[c], tag, price(g, false, p), p, note, facts);
        }
        int id = FundView.bondIdOf(key);
        CorporateBond b = g.getBondMarket().bond(id);
        if (b != null) {
            BondMarket bm = g.getBondMarket();
            double v = bm.modelPrice(b, now), last = bm.lastPrice(b);
            String note = Double.isNaN(last) ? "its value: it has never traded" : "its value; last traded at " + per100(last)
                    + " in " + month(bm.bookOf(b).lastTradeMonth());
            facts.add(new String[] {"PRICE", per100(v) + " per 100", "the curve and its issuer's risk"});
            facts.add(new String[] {"YIELD", pct2(bm.modelYield(b, now)), "at its value"});
            facts.add(new String[] {"COUPON", pct2(b.coupon()), "a year, paid monthly"});
            facts.add(new String[] {"FALLS DUE", month(b.maturityMonth()), CityCalendar.until(now, b.maturityMonth())});
            facts.add(new String[] {"ISSUER", b.issuer(), "issued " + month(b.issueMonth())});
            facts.add(new String[] {"EXPECTED LOSS", pct2(bm.expectedLoss(b.issuer())) + " a year",
                    "its issuer's default rate times what a bond loses"});
            facts.add(new String[] {"THE FUND HOLDS", d(g, b.city()), pct1(b.face() > 0 ? b.city() / b.face() : 0)
                    + " of it; the bar, everyone who holds it"});
            facts.add(new String[] {"OUTSTANDING", d(g, b.face()), b.writtenOff() > 0 ? d(g, b.writtenOff()) + " written off"
                    : "none written off"});
            return new Security(FundView.bondName(b), "BOND", per100(v) + " per 100", v, note, facts);
        }
        if (key.equals(FundLedger.PREFERRED_KEY) || key.equals(FundLedger.WARRANTS_KEY) || key.equals(FundLedger.PACKAGES_KEY)) {
            FundView.Position p = FundView.position(g, key);
            String v = p == null ? d(g, 0) : d(g, p.value());
            boolean pref = key.equals(FundLedger.PREFERRED_KEY), loans = key.equals(FundLedger.PACKAGES_KEY);
            return new Security(securityName(g, key), loans ? "LOANS" : pref ? "PREFERRED" : "WARRANTS", v, p == null ? 0 : p.value(), loans
                    ? "held, not traded: what the borrowers owe, paid down and written off as they pay and default" : pref
                    ? "held, not traded: the bank redeems it at par" : "held, not traded: the bank buys them back, or they are exercised", facts);
        }
        return new Security(securityName(g, key), "GONE", "—", Double.NaN, "no longer on any book", facts);
    }

    /** The lines of YOUR POSITION: a label, a figure, its colour (null: the head's ink), and a muted line under it (null: none). */
    record PositionLine(String label, String value, String tone, String note) { }

    static List<PositionLine> position(Game g, String key) {
        List<PositionLine> out = new ArrayList<>();
        int c = FundView.companyOf(key);
        List<FundView.Position> lots = new ArrayList<>();
        if (c >= 0) {
            FundView.Position m = FundView.sharePosition(g, c, false), r = FundView.sharePosition(g, c, true);
            if (m != null) lots.add(m);
            if (r != null) lots.add(r);
        } else {
            FundView.Position p = FundView.position(g, key);
            if (p != null) lots.add(p);
        }
        if (lots.isEmpty()) {
            FundLedger.Lot l = g.getFund().getLedger().lot(key);
            out.add(new PositionLine("The fund holds", "none", Palette.TEXT_MUTED, null));
            if (l != null && (l.realized() != 0 || l.income() > 0)) {
                Pnl r = pnl(sym(g), l.realized(), l.acbOut() > 0 ? l.realized() / l.acbOut() : Double.NaN);
                out.add(new PositionLine("Realized, while it held it", r.text(), r.tone(), null));
                out.add(new PositionLine("...and its income", d(g, l.income()), null, null));
            }
            return out;
        }
        boolean two = lots.size() > 1;
        double sumValue = 0, sumAcb = 0, sumReal = 0, sumIncome = 0;
        for (FundView.Position p : lots) {
            boolean bond = p.isBond();
            String head = two ? (FundView.RESCUE.equals(p.kind()) ? "THE RESCUE BOOK" : "THE MARKET BOOK") : null;
            if (head != null) out.add(new PositionLine(head, "", null, null));
            boolean loans = FundView.PACKAGES.equals(p.kind());
            out.add(new PositionLine(bond ? "Face" : FundView.PREFERRED.equals(p.kind()) ? "At par" : loans ? "At balance" : "Shares",
                    bond || loans ? d(g, p.units()) : FundView.PREFERRED.equals(p.kind()) ? d(g, p.units()) : shares(p.units()), null, null));
            if (!FundView.WARRANTS.equals(p.kind()) && !FundView.PREFERRED.equals(p.kind()) && !loans) {
                out.add(new PositionLine("Average cost", price(g, bond, p.average()), null,
                        p.seeded() ? "counted at its market value in " + month(p.since()) + ", when cost tracking began" : null));
                FundLedger.Lot lot = g.getFund().getLedger().lot(p.key());
                double underValue = lot == null ? Double.NaN : lot.underValue(g.getFund().getLedger().moneyDust());
                if (underValue >= FundLedger.BARGAIN) {
                    out.add(new PositionLine("Bought below value", pct1(underValue) + " under", null,
                            "what its buys paid against what they bought was worth at the step's "
                                    + (bond ? "value" : "fair value") + ", " + d(g, lot.boughtValue())));
                }
            }
            out.add(new PositionLine("Adjusted cost base", loans ? "—" : d(g, p.acb()), null, FundView.WARRANTS.equals(p.kind())
                    ? "they came with the preferred, for nothing" : loans ? "no cost is kept of them: they are carried at what the borrowers owe" : null));
            out.add(new PositionLine("Market value", d(g, p.value()), null, !p.stale(g.getMonth()) ? null
                    : p.company() >= 0 && g.getExchange().markedAtFair(p.company())
                    ? "at fair value: last traded " + month(p.priceMonth()) : "at its last trade, " + month(p.priceMonth())));
            if (!loans) {
                Pnl un = pnl(sym(g), p.unrealized(), p.unrealizedPct());
                out.add(new PositionLine("Unrealized", un.text(), un.tone(), null));
            }
            Pnl re = pnl(sym(g), p.realized(), Double.NaN);
            out.add(new PositionLine("Realized", re.text(), re.tone(), loans ? "what the borrowers' defaults took off the balance" : null));
            String since = p.since() >= 0 ? "since " + month(p.since()) : null;
            out.add(new PositionLine(incomeLabel(p.kind()), d(g, p.income()), null,
                    p.incomeBefore() > 0 ? "before " + month(p.since()) + ": " + d(g, p.incomeBefore()) : since));
            if (FundView.RESCUE.equals(p.kind())) {
                double yoc = FundView.yieldOnCost(g, p);
                if (Double.isFinite(yoc)) out.add(new PositionLine("Yield on what it cost", pct1(yoc) + " a year", null,
                        "the dividend a share over the average cost a share"));
            }
            Pnl tot = pnl(sym(g), p.totalReturn(), p.acb() > 0 ? p.totalReturn() / p.acb() : Double.NaN);
            out.add(new PositionLine("Total return", tot.text(), tot.tone(), "unrealized, realized and income together"));
            sumValue += p.value();
            sumAcb += Double.isNaN(p.acb()) ? 0 : p.acb();
            sumReal += p.realized();
            sumIncome += p.income();
        }
        if (two) {
            out.add(new PositionLine("BOTH BOOKS", "", null, null));
            out.add(new PositionLine("Market value", d(g, sumValue), null, null));
            out.add(new PositionLine("Adjusted cost base", d(g, sumAcb), null, null));
            Pnl un = pnl(sym(g), sumValue - sumAcb, sumAcb > 0 ? (sumValue - sumAcb) / sumAcb : Double.NaN);
            out.add(new PositionLine("Unrealized", un.text(), un.tone(), null));
            Pnl all = pnl(sym(g), sumValue - sumAcb + sumReal + sumIncome, Double.NaN);
            out.add(new PositionLine("Total return", all.text(), all.tone(), null));
        }
        return out;
    }

    /* ------------------------------ the ticket ------------------------------ */

    /** What the ticket says: its quote's lines, the press, and the sentence under the button (null: none). */
    record Ticket(FundView.Quote quote, List<PositionLine> lines, Press press, String held, double limit) { }

    /** The price a unit the ticket would post at for its kind, and 0 for fair value (what the rule asks at; a bond's value is its bid too). */
    static double limitFor(Game g, String key, boolean buy, String kind, int steps) {
        int c = FundView.companyOf(key);
        CorporateBond b = c < 0 ? g.getBondMarket().bond(FundView.bondIdOf(key)) : null;
        double fair = c >= 0 ? g.getExchange().fair(c) : b != null ? g.getBondMarket().modelPrice(b, g.getMonth()) : Double.NaN;
        OrderBook book = c >= 0 ? g.getExchange().bookOf(c) : b != null ? g.getBondMarket().bookOf(b) : null;
        if (book == null) return 0;
        return switch (kind) {
            case BID -> book.bestBid() > 0 ? book.bestBid() : 0;
            case ASK -> book.bestAsk() > 0 ? book.bestAsk() : 0;
            case LAST -> book.lastPrice() > 0 ? book.lastPrice() : 0;
            case OWN -> fair > 0 ? fair * (1 + steps / 100.0) : 0;
            default -> 0;
        };
    }

    /**
     * THE TICKET'S WORDS (the spec's 4.4): FundView.quote() on today's book,
     * said line by line - what is offered at the price and what would rest,
     * what stands ahead of it, the price over fair value, no fee, the free
     * cash after, the position after, a sale's cost out and what it realizes,
     * the mark it would leave, and the cap - and the action button's press:
     * CHOOSE with nothing chosen, GO to review and GO to place, HELD with no
     * cash to buy, nothing to sell, or no room under the cap for a buy.
     */
    static Ticket ticket(Game g, String key, boolean buy, boolean byAmount, double figure, String kind, int steps, boolean review) {
        boolean bond = key != null && key.startsWith("B:");
        String name = securityName(g, key);
        double limit = limitFor(g, key, buy, kind, steps);
        FundView.Quote q = FundView.quote(g, new FundView.Order(key, buy, byAmount, Math.max(0, figure), limit));
        List<PositionLine> lines = new ArrayList<>();
        if (q == null) return new Ticket(null, lines, new Press(Look.HELD, "Not on any book", "it cannot be traded"), null, 0);
        FundLedger ledger = g.getFund().getLedger();
        double dust = ledger.quantityDust(bond);
        double moneyDust = ledger.moneyDust();
        String u = bond ? "of face" : "shares";
        String unitsWord = bond ? d(g, q.units()) + " of face" : shares(q.units()) + " shares";
        lines.add(new PositionLine("At", price(g, bond, q.price()), null, limit > 0 ? null : bond
                ? "its value: the price the rule posts at" : "fair value: what the rule asks; it bids "
                        + pct1(TreasuryFund.RULE_PREMIUM).replace(".0", "") + " over, at the desk's ask"));
        if (q.units() > 0) {
            lines.add(new PositionLine(buy ? "You would buy" : "You would sell", unitsWord + " · " + d(g, q.money()), null,
                    q.capped() ? "capped at the room under the " + pct1(TreasuryFund.OWNERSHIP_LIMIT).replace(".0", "")
                            + " cap: past it the rule asks the excess back " + nth(TreasuryFund.LIMIT_SALE_SHARE)
                            + " a month at fair value, from the next step, ahead of the companies' buybacks" : null));
            lines.add(new PositionLine(buy ? "Offered at or under it today" : "Bid at or over it today",
                    q.offeredUnits() > dust ? (bond ? d(g, q.offeredUnits()) + " of face" : shares(q.offeredUnits()))
                            + " for " + d(g, q.offeredMoney()) + ", " + price(g, bond, q.offeredAverage()) + " on average" : "nothing",
                    null, "on today's book: the step withdraws every order and posts again before yours"));
            if (q.rests() > dust) {
                String ahead = q.aheadUnits() > dust ? "behind " + (bond ? d(g, q.aheadUnits()) + " of face" : shares(q.aheadUnits()) + " shares")
                        + " at or " + (buy ? "over" : "under") + " its price"
                        + (q.aheadRule() > dust ? ", " + (bond ? d(g, q.aheadRule()) : shares(q.aheadRule())) + " of them the rule's own" : "")
                        + (Double.isFinite(q.aheadBuyback()) ? ", the company's own buyback at " + price(g, false, q.aheadBuyback()) + " first" : "")
                        : "nobody ahead of it at that price";
                lines.add(new PositionLine("Would wait for the month", (bond ? d(g, q.rests()) + " of face" : shares(q.rests()) + " shares"), null, ahead));
            }
        }
        if (Double.isFinite(q.overFair()) && Math.abs(q.overFair()) > 1e-9) {
            lines.add(new PositionLine(q.overFair() > 0 ? "Over fair value" : "Under fair value", signedPct(q.overFair()), null,
                    buy ? (q.overFair() > 0 ? "the seller is paid more than the register reckons; the fund carries it at the last trade"
                            : "a seller has to come down to it")
                            : (q.overFair() > 0 ? "a buyer has to come up to it" : "the buyer pays less than the register reckons")));
        }
        lines.add(new PositionLine("Fee", "none", null, "the books charge nobody to trade"));
        double free = g.fundCashFree();
        boolean short_ = buy && q.money() > free + moneyDust;
        if (buy) {
            lines.add(new PositionLine("The fund's free cash", d(g, q.cash()) + " → " + d(g, q.cashAfter()),
                    q.cashAfter() < -moneyDust ? Palette.WARN : null, "held for this order from now until the step after next; "
                    + "the rule bids with the rest"));
            if (short_ && free > 0) {
                lines.add(new PositionLine("More than its free cash", "only " + d(g, free) + " of it is placed", Palette.WARN,
                        "an order holds its money from the moment it is placed; pay in for the rest"));
            }
        }
        if (q.units() > 0) {
            lines.add(new PositionLine("The position after", (bond ? d(g, q.unitsAfter()) + " " + u : shares(q.unitsAfter()) + " " + u),
                    null, "if all of it fills: cost " + d(g, q.acbAfter()) + ", " + price(g, bond, q.averageAfter()) + " on average"));
            if (!buy) {
                Pnl r = pnl(sym(g), q.realized(), q.acbOut() > 0 && q.offeredUnits() > 0 && q.units() > 0
                        ? q.realized() / (q.acbOut() * q.offeredUnits() / q.units()) : Double.NaN);
                lines.add(new PositionLine("Cost out", d(g, q.acbOut()), null, "its share of the adjusted cost base"));
                lines.add(new PositionLine("Realized on what is bid today", r.text(), r.tone(), null));
            }
            if (Double.isFinite(q.markAfter())) {
                lines.add(new PositionLine("The last trade would be", price(g, bond, q.markAfter()),
                        null, bond ? "the bond's last trade; the fund marks its bonds at their value"
                        : "the price every holding is marked at" + (!Double.isFinite(q.markMove()) ? ""
                        : Math.abs(q.markMove()) < 0.0005 ? ": what the fund keeps would be marked where it is now"
                        : ": what the fund keeps would be marked " + signedPct(q.markMove()))));
            }
            if (!bond) {
                lines.add(new PositionLine("The market book against the cap", pct1(q.capBefore()) + " → " + pct1(q.capAfter()), null,
                        (q.capOrders() >= 0.0005 ? (buy ? "counting the " + pct1(q.capOrders()) + " the fund's other buys on it could add"
                                : "the fund's buys on it could add " + pct1(q.capOrders())) + "; " : "")
                                + (buy && q.ruleGivesWay() > FundLedger.DUST ? "the rule's bid makes way for "
                                + shares(q.ruleGivesWay()) + " shares of yours; " : "")
                                + "room for " + shares(q.room()) + " shares, " + d(g, q.cappedAt()) + " at this price"));
            }
        }
        // ...and a buy the cap leaves no room for: the step would post none of it (Exchange.fundRoom()).
        boolean noRoom = buy && !bond && q.capped() && !(q.units() > FundLedger.DUST);
        String cap = pct1(TreasuryFund.OWNERSHIP_LIMIT).replace(".0", "");
        if (noRoom) {
            lines.add(new PositionLine("The market book against the cap", pct1(q.capBefore()) + " held"
                    + (q.capOrders() >= 0.0005 ? ", " + pct1(q.capOrders()) + " more in your orders" : ""), null,
                    "no room for this order under the " + cap + " cap: the step would post none of it"));
        }
        Press press;
        String held = null;
        double holding = q.unitsHeld();
        String money = d(g, short_ ? free : q.money());
        if (buy && !(free > 0)) {
            press = new Press(Look.HELD, "The fund's free cash is " + d(g, 0), "pay in from the treasury first");
            held = "pay in";
        } else if (!buy && !(holding > dust)) {
            press = new Press(Look.HELD, "The fund holds none to sell", null);
        } else if (noRoom) {
            press = new Press(Look.HELD, "No room under the " + cap + " cap", q.capOrders() >= 0.0005
                    ? "what the fund holds of it and your orders on it come to it" : "the fund holds that much of it already");
        } else if (!(figure > 0) || !(q.units() > dust)) {
            press = new Press(Look.CHOOSE, buy ? "Choose an amount" : "Choose how many", null);
        } else if (!review) {
            press = new Press(Look.GO, "Review: " + (buy ? "buy " : "sell ") + (buy && (byAmount || short_) ? money + " of "
                    : unitsWord + " of ") + name, null);
        } else {
            press = new Press(Look.GO, "Place it: " + (buy ? "buy " : "sell ") + (buy && (byAmount || short_) ? money
                    : unitsWord), "on the book at the next step, good for a month");
        }
        return new Ticket(q, lines, press, held, limit);
    }

    /* ------------------------------ the record ------------------------------ */

    /**
     * One line of Activity: its month, what happened, who, the units, the money, what it realized, the lot to open, and lines it holds (a month's
     * rule trades together; a month's write-downs of the bonds of one sector, `down`).
     */
    record Act(int month, String what, String by, String units, String money, Pnl realized, double made, String key, boolean fromLog,
               List<Act> inside, String down) {

        Act(int month, String what, String by, String units, String money, Pnl realized, double made, String key, boolean fromLog, List<Act> inside) {
            this(month, what, by, units, money, realized, made, key, fromLog, inside, null);
        }

        /** What the line is kept and opened under: its month and its words, or the sector a line of write-downs holds (its words are figures). */
        String fold() {
            return "fund:act:" + month + ":" + (down == null ? what : "down:" + down);
        }
    }

    /**
     * The record's lines, newest first, grouped: a month's rule trades on one side of one market are one line with the lots inside, and so are a
     * month's write-downs of one sector's bonds. WHY (FAR1, 2026-11-30): a default writes down every bond of its sector, so each lot of a sector in
     * trouble has a row every month it has one; they were drawn a row a lot, 321 of 394 rows and 3,974 nodes of a played city's last 12 months.
     */
    static List<Act> acts(Game g, String group, String key, int months) {
        List<FundView.Line> lines = FundView.activity(g, group, key);
        if (months > 0) lines = lines.stream().filter(l -> g.getMonth() - l.month() < months).toList();
        return acts(g, lines, key);
    }

    /** The visible part of the record, with the same grouping on every page. */
    static List<Act> acts(Game g, List<FundView.Line> lines, String key) {
        List<Act> out = new ArrayList<>();
        boolean[] inAnother = new boolean[lines.size()];
        int i = 0;
        while (i < lines.size()) {
            if (inAnother[i]) {
                i++;
                continue;
            }
            FundView.Line l = lines.get(i);
            FundLedger.Activity a = l.row();
            String sector = key == null ? FundView.writtenDownSector(g, l) : null;
            if (sector != null) {
                // The month's write-downs of this sector, wherever the month's other rows stand between them: one line, at the newest of them.
                List<FundView.Line> down = new ArrayList<>();
                for (int j = i; j < lines.size() && lines.get(j).month() == l.month(); j++) {
                    if (!sector.equals(FundView.writtenDownSector(g, lines.get(j)))) continue;
                    inAnother[j] = true;
                    down.add(lines.get(j));
                }
                out.add(down.size() == 1 ? act(g, l) : writtenDown(g, sector, down));
                i++;
                continue;
            }
            if (a != null && !a.hand() && (FundLedger.BUY.equals(a.kind()) || FundLedger.SELL.equals(a.kind())) && key == null) {
                // The rule's same-month, same-side trades in one market: one line.
                boolean bondRow = a.key() != null && a.key().startsWith("B:");
                List<Act> inside = new ArrayList<>();
                int j = i;
                while (j < lines.size()) {
                    FundView.Line m = lines.get(j);
                    FundLedger.Activity b = m.row();
                    if (b == null || b.hand() || b.month() != a.month() || !b.kind().equals(a.kind())
                            || (b.key() != null && b.key().startsWith("B:")) != bondRow) break;
                    inside.add(act(g, m));
                    j++;
                }
                if (inside.size() == 1) out.add(inside.get(0));
                else {
                    String verb = FundLedger.BUY.equals(a.kind()) ? "bought" : "sold";
                    FundView.ActivityTotals totals = FundView.activityTotals(lines.subList(i, j));
                    out.add(new Act(a.month(), "The rule " + verb + " " + totals.lines() + (bondRow ? " bonds" : " companies' shares"),
                            "the rule", "", d(g, totals.money()), FundLedger.SELL.equals(a.kind()) ? pnl(sym(g), totals.realized(), Double.NaN) : null,
                            totals.realized(), null, false, inside));
                }
                i = j;
                continue;
            }
            out.add(act(g, l));
            i++;
        }
        return out;
    }

    /** A month's write-downs of one sector's bonds as one line, every figure its lots' sum, the lots inside. */
    static Act writtenDown(Game g, String sector, List<FundView.Line> down) {
        FundView.ActivityTotals totals = FundView.activityTotals(down);
        int off = 0;
        List<Act> inside = new ArrayList<>();
        for (FundView.Line l : down) {
            if ("gone".equals(l.row().note())) off++;
            inside.add(act(g, l));
        }
        String what = off == totals.lines() ? "Written off: " + off + " " + sector + " bonds, their face gone"
                : "Written down: " + totals.lines() + " " + sector + " bonds, " + d(g, totals.units()) + " of their face"
                + (off > 0 ? ", " + off + " of them written off" : "");
        return new Act(down.get(0).month(), what, "the model", "", totals.money() > 0 ? d(g, totals.money()) : "",
                totals.realized() != 0 ? pnl(sym(g), totals.realized(), Double.NaN) : null, totals.realized(), null, false, inside, sector);
    }

    /** One line, in words. */
    static Act act(Game g, FundView.Line l) {
        if (l.row() == null) {
            if (l.resolution() != null) {
                return new Act(l.month(), "Rescued the bank for its shares: " + d(g, l.resolution().paid())
                        + " (from the record of rescues)", "the model", "", d(g, l.resolution().paid()), null, 0,
                        FundLedger.rescueKey(Equity.COMPANIES[Equity.BANK]), true, List.of());
            }
            return new Act(l.month(), l.entry().label() + " (from the decision log)", "you", "", "", null, 0, null, true, List.of());
        }
        FundLedger.Activity a = l.row();
        boolean bond = a.key() != null && a.key().startsWith("B:");
        FundLedger ledger = g.getFund().getLedger();
        double dust = ledger.quantityDust(bond);
        String name = a.key() == null ? "" : securityName(g, a.key());
        String units = a.units() > 0 && (FundLedger.BUY.equals(a.kind()) || FundLedger.SELL.equals(a.kind())
                || FundLedger.MATURED.equals(a.kind()))
                ? (bond ? d(g, a.units()) + " face" : shares(a.units())) : "";
        Pnl real = a.realized() != 0 ? pnl(sym(g), a.realized(), Double.NaN) : null;
        String what, by = a.hand() ? "your order" : "the model";
        switch (a.kind()) {
            case FundLedger.BUY, FundLedger.SELL -> {
                boolean b = FundLedger.BUY.equals(a.kind());
                if (a.hand() && a.asked() > 0) {
                    String done = (bond ? d(g, a.units()) : shares(a.units())) + " of " + (bond ? d(g, a.asked()) + " face" : shares(a.asked()) + " shares");
                    String at = a.units() > dust ? " at " + price(g, bond, a.average(dust)) : "";
                    what = "Your order: " + (b ? "bought " : "sold ") + done + " of " + name + at
                            + (a.open() ? " so far, on the book until the next step"
                            : a.lapsed() > dust ? " - " + (bond ? d(g, a.lapsed()) + " face" : shares(a.lapsed()))
                            + " lapsed" + (b ? ", " + d(g, a.lapsed() * a.limit()) + " back to the fund" : "") : "");
                } else {
                    what = (a.hand() ? "Your order " : "The rule ") + (b ? "bought " : "sold ") + name
                            + (a.units() > dust ? " at " + price(g, bond, a.average(dust)) : "");
                    by = a.hand() ? "your order" : "the rule";
                }
                if (!a.hand()) by = "the rule";
                double underValue = a.underValue(ledger.moneyDust());
                if (b && underValue >= FundLedger.BARGAIN) what += ", " + Math.round(underValue * 100) + "% under its value";
                if (a.hand() && !bond && a.units() > FundLedger.DUST) what += markAfter(g, a);
            }
            case FundLedger.LAPSED -> what = "Your order to " + (a.buy() ? "buy " : "sell ") + name + " was not posted: "
                    + (a.note() == null ? "nothing to post" : a.note());
            case FundLedger.DIVIDEND -> what = "Dividends from " + (int) Math.round(a.units()) + (a.units() == 1 ? " company" : " companies");
            case FundLedger.COUPON -> what = "Coupons on " + (int) Math.round(a.units()) + (a.units() == 1 ? " bond" : " bonds");
            case FundLedger.LENDING_FEE -> what = lendingFeeWords(a.units());
            case FundLedger.MATURED -> what = name + " repaid at par";
            case FundLedger.WRITTEN_DOWN -> what = "gone".equals(a.note()) ? writtenOffWords(name, bond)
                    : "Written down: " + name + ", " + d(g, a.units()) + " of its face";
            case FundLedger.RESCUE -> what = "Rescued the bank for its shares: " + d(g, a.money())
                    + (a.realized() < 0 ? "; its market-book shares went with the rest, for nothing" : "");
            case FundLedger.PREFERRED -> what = switch (a.note() == null ? "" : a.note()) {
                case "bought" -> "Bought the bank's preferred";
                case "redeemed" -> "The bank redeemed its preferred at par";
                case "cancelled" -> "The bank's preferred cancelled: the hole took it";
                default -> "Dividends on the bank's preferred";
            };
            case FundLedger.WARRANTS -> what = switch (a.note() == null ? "" : a.note()) {
                case "bought back" -> "The bank bought its warrants back";
                case "exercised" -> "The warrants exercised: " + shares(a.units()) + " new shares into the rescue book";
                default -> "The warrants cancelled with the preferred";
            };
            case FundLedger.PAY_IN -> { what = a.hand() ? "Paid in from the treasury" : "Paid in by the yearly share, at the year end"; by = a.hand() ? "you" : "the rule"; }
            case FundLedger.DRAW_OUT -> { what = "Drawn out to the treasury"; by = "you"; }
            case FundLedger.TRANSFER -> what = "The withdrawal to the treasury";
            case FundLedger.SPLIT -> what = name + " split " + (a.note() == null ? "" : a.note());
            case FundLedger.TRACKING -> what = a.units() > 0 ? "Cost tracking began with " + (int) Math.round(a.units())
                    + (Math.round(a.units()) == 1 ? " holding" : " holdings")
                    + ": those bought on the market counted at their market value this month" : "Cost tracking began";
            default -> what = a.kind();
        }
        String money = a.money() > 0 ? d(g, a.money()) : "";
        return new Act(a.month(), what, by, units, money, real, a.realized(), a.key(), false, List.of());
    }

    /** A hand trade in shares, after it: the month's last trade is every holding's mark - "your own trade moves the mark" (the spec's 5) - while that month's is still the last. */
    static String markAfter(Game g, FundLedger.Activity a) {
        int c = FundView.companyOf(a.key());
        if (c < 0) return "";
        OrderBook book = g.getExchange().bookOf(c);
        if (book == null || book.lastTradeMonth() != a.month() || !(book.lastPrice() > 0)) return "";
        return " - the month's last trade, " + price(g, false, book.lastPrice()) + ", is its mark";
    }

    /* =====================================================================
       PORTFOLIO - what is it worth, has it made money, and on what?
       ===================================================================== */

    /** WHAT IT HOLDS' (i). */
    static String holdsInfo() {
        return String.format("Shares at the exchange's price, bonds at the market's valuation, the preferred at par and "
                        + "its warrants at their Black-Scholes value. The rule keeps %s of its market book and cash in "
                        + "shares and the rest in bonds, and trades back when shares pass %s or fall %.0f points under "
                        + "the aim. It buys only on the market - never a new issue, never the city's own paper - and what "
                        + "does not fit waits as cash, which earns nothing, as the treasury's own does not; cash past the "
                        + "room its caps leave - %s of each company, and the bonds in issue - goes to the budget, %s a month.",
                pct1(TreasuryFund.EQUITY_WEIGHT), pct1(TreasuryFund.REBALANCE_OVER), TreasuryFund.REBALANCE_UNDER * 100,
                pct1(TreasuryFund.OWNERSHIP_LIMIT).replace(".0", ""), nth(TreasuryFund.IDLE_TRANSFER_SHARE));
    }

    /** THE CITY'S FUND's (i). */
    static final String HERO_INFO = "Everything the fund holds at the marks every other holder uses, and its cash. The "
            + "return beside it is over the chart's window: what it gained less what was paid in and taken out in that "
            + "time, against what it was worth at the start (Modified Dietz, each flow weighted by the time it was in). "
            + "Green is a gain and red a loss; the prices themselves never are.";

    /** WHAT IT IS WORTH: the fund's worth and its return over the chart's window, what made it, and the worth over the years with the bank's rescue marked (the old Portfolio's hero, drawn in the one page's column). */
    Node worthCard(Game g) {
        HistorySave h = g.getHistorySave();
        // The window as the chart will place it, so the hero's return reads this month's window and not last month's.
        List<Integer> axis = h.getMonth();
        if (axis.size() >= 2) worthWindow.setData(axis.get(0), axis.get(axis.size() - 1));
        Hero w = hero(g, h.months() >= 2 ? worthWindow : null);

        boolean narrow = fin.narrow();
        FundView.RangeWalk walk = h.months() >= 2 && worthWindow.span() > 0
                ? FundView.rangeWalk(h, FundView.rangeReturn(h, worthWindow.firstMonthShown(), worthWindow.lastMonthShown())) : null;

        // Nothing in it and nothing ever put in, in the window or before it: a line of zeros is no picture.
        boolean bare = g.fundValue() == 0 && g.getFund().getPutIn() == 0 && g.getFund().getTakenOut() == 0
                && (walk == null || walk.start() == 0 && walk.putIn() == 0 && walk.takenOut() == 0 && walk.end() == 0);

        /* ----- the hero: its worth, its return, what made it; the chart ----- */
        // Kept (KP5): each part of the page is a scope of its own, and what a part has only sometimes is a scope within it.
        return Kept.scope("hero", () -> {
            Label ret = words(w.ret(), Palette.SIZE_BODY + 1, w.retTone());
            List<Node> said = new ArrayList<>();
            said.add(caption("WHAT IT IS WORTH", HERO_INFO, g.getFund().getResolutions().isEmpty() ? null : Kept.scope("rescued", () -> muted("the bank's rescue flagged"))));
            if (!narrow) {
                said.add(Kept.scope("value", () -> {
                    Label value = figure(w.value(), 28, Palette.TEXT_HEAD);
                    // The count-up only on the first draw of a month and at a speed a figure can follow (draw()); a count still running from the
                    // last month's is stopped at any other draw, or it would write that month's figure over this one's.
                    if (landed && Double.isFinite(shownWorth) && shownWorthUnits == Kept.units()) SectorScreen.countUp(value, shownWorth, g.fundValue(), v -> d(g, v));
                    else SectorScreen.stopCounting(value);
                    return value;
                }));
            }
            shownWorth = g.fundValue();
            shownWorthUnits = Kept.units();
            if (!bare) said.add(ret);
            if (w.recorded() != null) said.add(Kept.scope("recorded", () -> muted(w.recorded())));
            Node walked = walk == null || bare ? null : Kept.scope("walk", () -> walkLines(g, walk));
            Node since = Kept.scope("since", () -> infoLine(w.since(), w.sinceInfo(), true, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow ? PanelPieces.CARD_WIDE : 700));
            Node picture = bare ? Kept.scope("bare", () -> line("Nothing has been paid in: its worth is drawn from the month something is. Pay in is on Rules & cash."))
                    : h.months() >= 2 ? Kept.scope("chart", () -> {
                TimeChart chart = worthChart(g);
                chart.onSettled(this::redraw);
                return chart;
            }) : Kept.scope("nochart", () -> line("The fund's worth is recorded a month at a time from this "
                    + "build on; a month on, the chart starts."));
            // The return, the chart, and what made it, one under the other: in the panel and in the wide page's column beside the rules alike.
            VBox left = Kept.column(6);
            left.getChildren().addAll(said);
            left.getChildren().add(picture);
            if (walked != null) left.getChildren().add(walked);
            left.getChildren().add(since);
            return card(left);
        });
    }

    /* =====================================================================
       THE CITY'S FUND, ONE PAGE (UX22, mockup 6) - what is it doing, what is it
       worth over the years, what does it hold, what did its cash do last month?
       (Portfolio, Search, Activity and Rules & cash until UX22: Search is the
       holdings' box, Activity the month's waterfall, Rules & cash the docked
       card. The fund has no danger line, so its verdict is never green or red.)
       ===================================================================== */

    /** The parts of the page an old page's name scrolls to: the holdings and their box (Search, Holdings), the month's waterfall (Activity) and the rules (Rules & cash). */
    static final String PART_HOLDINGS = "holdings", PART_MONTH = "month", PART_RULES = "rules";

    /** The part an old page's name asked for, to scroll to once the page is drawn (asked(), landOnPart()); null for none. */
    private String part;

    /** The nodes the parts are, as the last draw made them. */
    private final Map<String, Node> parts = new LinkedHashMap<>();

    /** Whether the results of Search's box are listed: a chip was pressed, or the old Search page was named. Words typed list them too (searching()). */
    boolean searched;

    /**
     * An old page's name, as a door asks for it (FinancesScreen.drawPage() hands it here before the page is the one page): Search and By hand
     * are the holdings' box and list the market, Holdings the holdings, Activity the month, Rules & cash the rules. Portfolio is the top.
     */
    void asked(String page) {
        part = null;
        if (page == null) return;
        switch (page) {
            case "Search", "By hand" -> { part = PART_HOLDINGS; searched = true; }
            case "Holdings" -> part = PART_HOLDINGS;
            case "Activity" -> part = PART_MONTH;
            case "Rules & cash" -> part = PART_RULES;
            default -> { }
        }
    }

    /** The page scrolled to the part a door named, once: a month's redraw never moves it again. */
    private void landOnPart() {
        String want = part;
        part = null;
        Node n = want == null ? null : parts.get(want);
        if (n == null) return;
        javafx.application.Platform.runLater(() -> {
            if (fin.body == null) return;
            fin.body.applyCss();
            fin.body.layout();
            fin.scrollTo(n);
        });
    }

    /** Names a part of the page for landOnPart(). */
    private <T extends Node> T partOf(String key, T node) {
        parts.put(key, node);
        return node;
    }

    /** The key in a verdict card's properties that says it is the fund's verdict, for the bench to find it. */
    static final String VERDICT = "fund.verdict";

    /**
     * The one page: the verdict, the fund's worth over the years, what it holds as a treemap with its search box, and its cash last
     * month as a waterfall; its rules docked beside the panel, or in the wide page's own column beside them, and under them the tables
     * the four pages had (every holding, since it began, the record, the rules' other cards) that need the width.
     */
    void fundPage(VBox page) {
        Game g = ui.game;
        boolean narrow = fin.narrow();
        parts.clear();
        if (narrow) {
            page.getChildren().add(Kept.scope("verdict", () -> verdictCard(g)));
            page.getChildren().add(Kept.scope("worth", () -> worthCard(g)));
            page.getChildren().add(partOf(PART_HOLDINGS, Kept.scope("map", () -> holdingsSection(g))));
            page.getChildren().add(partOf(PART_MONTH, Kept.scope("month", () -> monthCard(g))));
            page.getChildren().add(Kept.scope("loans", () -> loansCard(g)));
            // The rules stand beside the panel; the orders that wait and the yearly share's facts stay under the page, the rest is Wide's.
            if (ui.frame != null) ui.frame.dock.show(DOCK, List.of(() -> rulesCard(g, true)));
            rulesDetails(page, true);
            page.getChildren().add(Kept.scope("wide", () -> card(PanelPieces.openWide(ui, "Every holding with its cost, since it began by kind, the record and what the rule owes",
                    "The holdings as a table, what each kind has made, every line of the record, and the rest of the rules' cards."))));
            return;
        }
        if (ui.frame != null) ui.frame.dock.hide();
        page.getChildren().add(Kept.scope("top", () -> {
            VBox main = Kept.column(Palette.GAP);
            main.getChildren().add(Kept.scope("verdict", () -> verdictCard(g)));
            main.getChildren().add(Kept.scope("worth", () -> worthCard(g)));
            main.getChildren().add(partOf(PART_HOLDINGS, Kept.scope("map", () -> holdingsSection(g))));
            main.getChildren().add(partOf(PART_MONTH, Kept.scope("month", () -> monthCard(g))));
            HBox.setHgrow(main, Priority.ALWAYS);
            main.setMinWidth(0);
            VBox rules = partOf(PART_RULES, Kept.scope("rules", () -> rulesCard(g, false)));
            rules.setMinWidth(PageDock.WIDTH);
            rules.setPrefWidth(PageDock.WIDTH);
            rules.setMaxWidth(PageDock.WIDTH);
            HBox row = Kept.row(Palette.GAP, main, rules);
            row.setAlignment(Pos.TOP_LEFT);
            return row;
        }));
        page.getChildren().add(Kept.scope("holdings", () -> holdingsCard(g)));
        page.getChildren().add(Kept.scope("holds", () -> holdsCard(g)));
        page.getChildren().add(Kept.scope("loans", () -> loansCard(g)));
        Node kinds = Kept.scope("kinds", () -> kindsCard(g));
        Node closed = Kept.scope("closed", () -> closedCard(g));
        page.getChildren().add(Kept.scope("pair", () -> pair(kinds, closed)));
        recordCards(page);
        rulesDetails(page, false);
    }

    /** The verdict's words: what the fund paid the treasury against what it earned (pure: the probe reads them). It has no danger line, so nothing here is a verdict's colour. */
    static String verdictTitle(double transfer, double income, boolean earns) {
        if (!(transfer > 0)) return "It paid the treasury nothing last month";
        if (!(income > 0)) return "It pays the treasury and earned nothing";
        double ratio = transfer / income;
        if (earns || Math.abs(ratio - 1) < .005) return "It pays the treasury what it earns";
        if (ratio < 1) return "It pays the treasury less than it earns";
        if (Math.abs(ratio - 2) < .05) return "It pays the treasury twice what it earns";
        return String.format("It pays the treasury %.1f times what it earns", ratio);
    }

    /** ...and the line under it: what went out and by which rule, and what came in against it. */
    static String verdictLine(Game g, FundView.Portfolio p) {
        TreasuryFund f = g.getFund();
        String rule = f.paysWhatItEarns() ? "what it earns, paid the month after" : withdrawalShare(f.getWithdrawal());
        return d(g, p.transferLastMonth()) + " out last month, " + rule + "; " + d(g, p.incomeLastMonth()) + " came in (" + INCOME_KINDS + ")"
                + (p.transferLastMonth() > 0 && p.incomeLastMonth() > 0 ? ": " + pct1(p.incomeLastMonth() / p.transferLastMonth()).replace(".0%", "%") + " of the transfer" : "") + ".";
    }

    /**
     * Words that wrap, in the strong face at a size, their style set once. WHY: FinancesScreen.words() sets the words' style and a setStyle after it sets
     * the strong one, two writes in one draw that a redraw in the same month would make again
     * (KeptCheck 92 reads each write); a label made here is written once.
     */
    private static Label strongWords(String text, int size, String tone) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMinWidth(0);
        l.setStyle(Palette.strong(size, tone));
        return l;
    }

    /** The verdict at the top: the fund's icon in money's blue and what it is doing, in ink. Never green or red: the model draws no danger line for a fund. */
    VBox verdictCard(Game g) {
        FundView.Portfolio p = FundView.portfolio(g);
        boolean empty = p.value() == 0 && p.putIn() == 0;
        Label title = strongWords(empty ? "The fund is empty" : verdictTitle(p.transferLastMonth(), p.incomeLastMonth(), g.getFund().paysWhatItEarns()),
                Palette.SIZE_HEADING + 2, Palette.TEXT_HEAD);
        Label says = words(empty ? "Nothing has been paid in: the rules beside the page pay in, and set what it pays the treasury." : verdictLine(g, p),
                Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        VBox words = Kept.column(2, title, says);
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox row = Kept.row(12, Pieces.icon(Icons.SAFE, Palette.MONEY, 30), words);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox card = card(row);
        card.getProperties().put(VERDICT, "fund");
        return card;
    }

    /** What the rescue of the bank drew on the fund, as marks over the worth's chart: each resolution's month and what the city paid (TreasuryFund.getResolutions()). */
    static List<ChartModel.Mark> rescueMarks(Game g) {
        List<ChartModel.Mark> out = new ArrayList<>();
        for (TreasuryFund.Resolution r : g.getFund().getResolutions()) out.add(new ChartModel.Mark(r.month(), "the bank rescued, " + d(g, r.paid())));
        return out;
    }

    /* ----- what it holds: a treemap with its search box ----- */

    /** The treemap's fills, from mockup 6: the bank's block amber, a share the fund holds a tenth of or more the deep blue, the rest of the shares lighter, a bond darker, and its cash grey. */
    static final String FILL_BANK = "#5a4a1c", FILL_BIG = "#1e4f86", FILL_SHARE = "#2b4f74", FILL_BOND = "#22405f", FILL_CASH = "#26384d";

    /** A holding is a big block, in the deep blue, from this share of the fund. */
    static final double BIG_BLOCK = .10;

    /** The treemap's height in the panel and laid wide. */
    static final double TREEMAP_NARROW = 170, TREEMAP_WIDE = 260;

    /** The key in a block's properties that names its holding ("S:Automotive", "B:142", or CASH), and the worth it is sized by, for the bench to read. */
    static final String BLOCK = "fund.block", BLOCK_WORTH = "fund.block.worth";

    /** The block that is the fund's cash: no security page, so no door. */
    static final String CASH = "cash";

    /** One block of the treemap: what it is, what it is worth, and how it is drawn. */
    record Cell(String key, String name, String icon, double worth, String fill, String note) { }

    /** The blocks the fund's holdings and its cash make, the largest first: every holding worth anything, sized by its worth (pure: the probe reads them). */
    static List<Cell> cells(Game g) {
        List<Cell> out = new ArrayList<>();
        double total = 0;
        for (Holding h : holdings(g)) total += Math.max(0, h.worth());
        double cash = FundView.portfolio(g).cash();
        total += Math.max(0, cash);
        for (Holding h : holdings(g)) {
            if (!(h.worth() > 0)) continue;
            String key = h.key();
            boolean bond = key != null && key.startsWith("B:");
            String fill = FundView.companyOf(key) == Equity.BANK || RESCUE.equals(h.group()) || LOANS.equals(h.group()) ? FILL_BANK
                    : bond ? FILL_BOND : h.worth() / total >= BIG_BLOCK ? FILL_BIG : FILL_SHARE;
            out.add(new Cell(key, h.name(), null, h.worth(), fill, h.paidNow()));
        }
        if (cash > 0) out.add(new Cell(CASH, "Its cash", Icons.COIN, cash, FILL_CASH, "earns nothing"));
        out.sort((a, b) -> Double.compare(b.worth(), a.worth()));
        return out;
    }

    /**
     * WHAT IT HOLDS as a map of its worth: a block a holding, its area its worth's share of the fund, a click on one opening its
     * page; over it the search box and its four chips, and under them the results once words are typed or a chip is pressed.
     */
    VBox holdingsSection(Game g) {
        boolean narrow = fin.narrow();
        List<Cell> cells = cells(g);
        double total = 0;
        for (Cell c : cells) total += c.worth();
        double whole = total;
        Label aim = words("shares " + pct1(g.fundEquityShare()) + " · the aim " + pct1(TreasuryFund.EQUITY_WEIGHT), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        Node head = sectionHead("WHAT IT HOLDS", holdsInfo(), aim);
        Node map;
        if (cells.isEmpty()) {
            map = Kept.scope("nothing", () -> line("It holds nothing, and no cash."));
        } else {
            map = Kept.scope("treemap", () -> {
                Treemap tm = Kept.of(Treemap.class, Treemap::new);
                List<Region> blocks = new ArrayList<>();
                double[] worth = new double[cells.size()];
                for (int i = 0; i < worth.length; i++) {
                    Cell c = cells.get(i);
                    worth[i] = c.worth();
                    blocks.add(Kept.scope("block:" + c.key(), () -> blockNode(g, c, whole)));
                }
                tm.set(blocks, worth, narrow ? TREEMAP_NARROW : TREEMAP_WIDE);
                tm.setMaxWidth(Double.MAX_VALUE);
                return tm;
            });
        }
        return card(head, Kept.scope("sized", () -> muted("sized by worth · a click opens a holding")), map, Kept.scope("search", () -> searchBlock(g)));
    }

    /** One block: its name with its icon, its worth and its share of the fund, whichever of them the block is big enough to hold (Treemap.fit()). */
    private VBox blockNode(Game g, Cell c, double whole) {
        String icon = c.icon() != null ? c.icon() : iconOf(c.key());
        Label name = Kept.label(c.name(), Pieces.icon(icon, Palette.TEXT_HEAD, 13));
        name.setMinWidth(Region.USE_PREF_SIZE);
        name.setGraphicTextGap(5);
        name.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_HEAD));
        Label worth = Kept.label(d(g, c.worth()));
        worth.setMinWidth(Region.USE_PREF_SIZE);
        worth.setStyle(Palette.figure(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
        String share = pct1(c.worth() / whole) + " of the fund" + (c.note() == null || c.note().isEmpty() ? "" : " · " + c.note());
        Label note = Kept.label(share);
        note.setMinWidth(Region.USE_PREF_SIZE);
        note.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        VBox block = Kept.column(1, name, worth, note);
        block.setMinSize(0, 0);
        block.setAlignment(Pos.TOP_LEFT);
        boolean door = !CASH.equals(c.key());
        block.setStyle("-fx-background-color: " + c.fill() + "; -fx-background-radius: 6; -fx-border-color: " + Palette.RAISED
                + "; -fx-border-width: 1.5; -fx-border-radius: 6; -fx-padding: 4 6 4 6;" + (door ? " -fx-cursor: hand;" : ""));
        block.getProperties().put(BLOCK, c.key());
        block.getProperties().put(BLOCK_WORTH, c.worth());
        if (Kept.isNew(block)) {
            javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
            clip.widthProperty().bind(block.widthProperty());
            clip.heightProperty().bind(block.heightProperty());
            clip.setArcWidth(12);
            clip.setArcHeight(12);
            block.setClip(clip);
        }
        Kept.tip(block, c.name() + "\n" + d(g, c.worth()) + " · " + share, 150);
        Kept.give(block.onMouseClickedProperty(), door ? e -> openSecurity(c.key()) : null);
        return block;
    }

    /**
     * The map of the holdings (UX22): its blocks are the children, each sized by the worth it was given - squarified (Bruls, Huizing and van
     * Wijk), so the blocks stay near square - and laid out to the pane's own width and height at every layout. A block shows only the words it has
     * room for: what does not fit is not drawn cut.
     */
    static final class Treemap extends javafx.scene.layout.Pane {
        private double[] worth = new double[0];

        /** The blocks, largest first, and their worths; the height the map is held to. */
        void set(List<Region> blocks, double[] worth, double height) {
            this.worth = worth;
            setMinHeight(height);
            setPrefHeight(height);
            setMaxHeight(height);
            Kept.set(getChildren(), blocks);
            requestLayout();
        }

        @Override protected void layoutChildren() {
            List<Node> kids = getChildren();
            int n = Math.min(kids.size(), worth.length);
            double w = getWidth(), h = getHeight(), sum = 0;
            for (int i = 0; i < n; i++) sum += worth[i];
            if (n == 0 || !(w > 0) || !(h > 0) || !(sum > 0)) return;
            double[] area = new double[n];
            for (int i = 0; i < n; i++) area[i] = worth[i] / sum * w * h;
            double[][] at = squarify(area, 0, 0, w, h);
            for (int i = 0; i < n; i++) {
                Region block = (Region) kids.get(i);
                block.resizeRelocate(at[i][0], at[i][1], at[i][2], at[i][3]);
                fit(block, at[i][2], at[i][3]);
            }
        }

        /** The words a block has room for: each of its labels shown while it fits the block's width and the height left, none after one that does not. */
        private static void fit(Region block, double w, double h) {
            double used = 8;
            boolean room = true;
            for (Node n : ((VBox) block).getChildren()) {
                Label l = (Label) n;
                room &= l.prefWidth(-1) + 14 <= w && used + l.prefHeight(-1) <= h;
                Pieces.showIf(l, room);
                if (room) used += l.prefHeight(-1) + 1;
            }
        }

        /**
         * The squarified layout of `area` (descending, their sum the rectangle's): rows laid along the shorter side, each row grown while it
         * makes its worst block no less square. The rectangle of each, as {x, y, width, height}, in the order given; they tile the rectangle.
         */
        static double[][] squarify(double[] area, double x, double y, double w, double h) {
            double[][] out = new double[area.length][];
            int i = 0;
            while (i < area.length) {
                double side = Math.min(w, h);
                int j = i;
                double sum = 0, worst = Double.MAX_VALUE;
                while (j < area.length) {
                    double with = sum + area[j];
                    // The worst ratio of a row i..j on `side`: the largest block's against the strip, or the strip's against the smallest.
                    double bad = Math.max(side * side * area[i] / (with * with), with * with / (side * side * area[j]));
                    if (j > i && bad > worst) break;
                    sum = with;
                    worst = bad;
                    j++;
                }
                double thick = sum / side, at = 0;
                boolean column = w >= h;
                for (int k = i; k < j; k++) {
                    double len = area[k] / thick;
                    out[k] = column ? new double[] {x, y + at, thick, len} : new double[] {x + at, y, len, thick};
                    at += len;
                }
                if (column) { x += thick; w -= thick; } else { y += thick; h -= thick; }
                i = j;
            }
            return out;
        }
    }

    /* ----- its cash last month: a waterfall ----- */

    /** A waterfall step in, and out: money's blue, and the mockup's rust, which says out and not bad. */
    static final String FLOW_IN = Palette.MONEY, FLOW_OUT = "#b0563b";

    /** ITS CASH LAST MONTH's (i). */
    static final String MONTH_INFO = "What came into the fund's cash and went out of it in the month just played, each from the fund's own counters: "
            + "the dividends, lending fees and coupons it was paid, the bonds that repaid, what it sold, what it paid the treasury and what it bought. "
            + "The whole record, line by line, opens Wide.";

    /** The month's steps, in the order they are drawn: what came in, then what went out. Each is the fund's own counter; a step that is nothing is not drawn (pure: the probe reads them). */
    static List<Pieces.Step> monthSteps(Game g) {
        TreasuryFund f = g.getFund();
        List<Pieces.Step> out = new ArrayList<>();
        step(out, "dividends", f.getMonthDividends(), Icons.COIN);
        step(out, "lending fees", f.getMonthLendingFees(), Icons.COIN);
        step(out, "coupons", f.getMonthCoupons(), Icons.PAPER);
        step(out, "bonds repaid", f.getMonthPrincipal(), Icons.PAPER);
        step(out, "sold", f.getMonthSold(), Icons.EXCHANGE);
        step(out, "to the treasury", -(f.getTransferPaid() + f.getTransferPaidLate()), Icons.ARROW_OUT);
        step(out, "bought", -f.getMonthBought(), Icons.EXCHANGE);
        return out;
    }

    private static void step(List<Pieces.Step> out, String name, double amount, String icon) {
        if (Money.something(amount)) out.add(Pieces.Step.of(name, amount, amount > 0 ? FLOW_IN : FLOW_OUT).icon(icon));
    }

    /** The key in the waterfall card's properties, for the bench. */
    static final String MONTH = "fund.month";

    /** ITS CASH LAST MONTH: the waterfall of what came in and went out. */
    VBox monthCard(Game g) {
        List<Pieces.Step> steps = monthSteps(g);
        VBox card = card(caption("ITS CASH LAST MONTH", MONTH_INFO, muted("what came in and went out")));
        card.getProperties().put(MONTH, "fund");
        if (steps.isEmpty()) {
            card.getChildren().add(Kept.scope("nothing", () -> line("Nothing came into the fund's cash or went out of it last month.")));
            return card;
        }
        card.getChildren().add(Kept.scope("fall", () -> Pieces.waterfall(steps, v -> signed(g, v), 0, fin.narrow() ? 190 : 230)));
        return card;
    }

    /**
     * What the window's return is, in figures (UX11): worth at its start, what was put in and taken out since, what it made, worth at its end. WHY: the
     * page said "+19.5% over 10Y" beside a line that had hardly risen, because what the fund made had been paid out to the budget; nothing said so.
     */
    private VBox walkLines(Game g, FundView.RangeWalk w) {
        VBox lines = Kept.column(1);
        lines.getChildren().add(PanelPieces.line("Worth in " + month(w.fromMonth()), d(g, w.start()), null, false));
        if (Money.something(w.putIn())) lines.getChildren().add(Kept.scope("in", () -> PanelPieces.line("Put in since", signed(g, w.putIn()), null, false)));
        if (Money.something(w.takenOut())) lines.getChildren().add(Kept.scope("out", () -> PanelPieces.line("Paid out since, to the budget and by hand", signed(g, -w.takenOut()), null, false)));
        lines.getChildren().add(Kept.scope("made", () -> PanelPieces.line("Made since", signed(g, w.made()), FinanceSheets.gainTone(w.made()), false)));
        lines.getChildren().add(Kept.scope("end", () -> PanelPieces.line("Worth in " + month(w.toMonth()), d(g, w.end()), null, true)));
        return lines;
    }

    /** A row of the panel that opens something: its look under the pointer, and its press. */
    private HBox pressed(HBox row, Runnable go) {
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 3 4 3 4; -fx-background-radius: 6; -fx-cursor: hand;";
        row.setStyle(row.isHover() ? rest + " -fx-background-color: " + Palette.CONTROL + ";" : rest);
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + " -fx-background-color: " + Palette.CONTROL + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest));
        Kept.give(row.onMouseClickedProperty(), e -> go.run());
        return row;
    }

    /** The fund's worth and the net put in on City History's big chart, the FUND and BANK decisions as flags. */
    TimeChart worthChart(Game g) {
        HistorySave h = g.getHistorySave();
        List<TimeChart.Line> lines = List.of(
                new TimeChart.Line("fundValue", "what it is worth", Palette.MONEY, 0, h.aligned("fundValue"),
                        v -> HistoryScreen.plotScale("money", v), v -> d(g, v), ""),
                new TimeChart.Line("fundNet", "put in, less taken out", Palette.RAMP_REST, 0, FundView.netPutIn(h),
                        v -> HistoryScreen.plotScale("money", v), v -> d(g, v), ""));
        // Kept (KP5), as the Bank's charts are: made once in its scope (its window and its hidden lines are the screen's), told its
        // data and its size at every draw.
        TimeChart chart = TimeChart.kept("fund:worth", ui.historyScreen, worthWindow, worthHidden, true);
        chart.setData(h.getMonth(), lines, HistoryScreen.axisFor("money"), null, false, false, null, List.of(), List.of(),
                h.getMonth().isEmpty() ? List.of()
                        : ChartModel.onAxis(ChartModel.flagsOf(g.getDecisions(), DecisionLog.FUND, DecisionLog.BANK), h.getMonth().get(0)),
                rescueMarks(g), "no months recorded yet");
        // The hero's right at the 1,389 window: the page's 1,234 less the card's padding, the left's 360 and the gap.
        if (fin.narrow()) {
            chart.setSize(PanelPieces.CARD_WIDE - TimeChart.FRAMED, 180);
            chart.inPanel();
        } else chart.setSize(780, 230);
        chart.withoutFullScreen();
        return chart;
    }

    /** WHAT IT HOLDS: the four parts as one bar, and the shares against the rule's aim (the Holdings page's until 0.7.39, moved whole). */
    VBox holdsCard(Game g) {
        TreasuryFund fund = g.getFund();
        VBox holds = card(caption("WHAT IT HOLDS", holdsInfo(), hint(d(g, g.fundValue()) + " altogether")));
        holds.getChildren().add(segmentBar(List.of(
                seg(fund.getCash(), Palette.MONEY_LIGHT, "its cash " + d(g, fund.getCash())),
                seg(g.fundMarketSharesValue(), Palette.BUSINESS, "company shares, its market book " + d(g, g.fundMarketSharesValue())),
                seg(g.fundBondsValue(), Palette.MONEY, "company bonds " + d(g, g.fundBondsValue())),
                seg(g.fundRescueValue(), Palette.MONEY_DARK, "the rescue book " + d(g, g.fundRescueValue()))), 0, null, 0, 16));
        holds.getChildren().add(keyRow(keySwatch(Palette.MONEY_LIGHT, "cash " + d(g, fund.getCash())),
                keySwatch(Palette.BUSINESS, "shares " + d(g, g.fundMarketSharesValue())),
                keySwatch(Palette.MONEY, "bonds " + d(g, g.fundBondsValue())),
                keySwatch(Palette.MONEY_DARK, "the rescue book " + d(g, g.fundRescueValue()))));
        holds.getChildren().add(cardLine("Shares, of its market book and cash", pct1(g.fundEquityShare())
                + " · the rule's aim " + pct1(TreasuryFund.EQUITY_WEIGHT), null));
        holds.getChildren().add(segmentBar(List.of(seg(g.fundEquityShare(), Palette.BUSINESS, "shares "
                        + pct1(g.fundEquityShare()))), 1,
                List.of(new Tick(TreasuryFund.EQUITY_WEIGHT, Palette.TEXT_HEAD, 3, "aim " + pct1(TreasuryFund.EQUITY_WEIGHT), null),
                        new Tick(TreasuryFund.REBALANCE_OVER, Palette.TEXT_MUTED, 2, null, "it sells shares past "
                                + pct1(TreasuryFund.REBALANCE_OVER)),
                        new Tick(TreasuryFund.EQUITY_WEIGHT - TreasuryFund.REBALANCE_UNDER, Palette.TEXT_MUTED, 2, null,
                                "it buys shares under " + pct1(TreasuryFund.EQUITY_WEIGHT - TreasuryFund.REBALANCE_UNDER))),
                0, 10));
        return holds;
    }

    /** HOLDINGS' (i). */
    static final String HOLDINGS_INFO = "Every lot the fund holds, at its mark, with what it cost by the average-cost "
            + "method: a buy adds what it paid to the lot's adjusted cost base, a sale takes out the cost of what it "
            + "sold in proportion, and the average is the cost base over the units - so a split moves the average and "
            + "not the cost. The rule's buys and yours are one lot a company; the bank's rescue book is its own. "
            + "Dividends, coupons and lending fees are income, not cost. A holding bought before this build tracked costs is counted "
            + "at its market value in the month it began, and says so.";

    VBox holdingsCard(Game g) {
        List<Holding> all = holdings(g);
        VBox card = card(caption("HOLDINGS", HOLDINGS_INFO, hint(all.isEmpty() ? "none" : all.size() + (all.size() == 1 ? " lot" : " lots") + " · a click on one opens its page")));
        if (all.isEmpty()) {
            card.getChildren().add(Kept.scope("none", () -> line("It holds nothing yet: what is paid in waits as cash until the book offers something.")));
            return card;
        }
        card.getChildren().add(Kept.scope("find", () -> searchBox(holdingAsked, "Find a holding: a company, a coupon, a year", 360, typed -> {
            holdingAsked = typed;
            redraw();
        }, () -> {
            if (holdingAsked.isBlank() || !FinanceSheets.holdings(g, holdingAsked, false, open, this::fold, this::openSecurity).openFirst())
                if (ui.rootMenu != null) ui.rootMenu.requestFocus();
        })));
        SheetTable.Sheet sheet = FinanceSheets.holdings(g, holdingAsked, landed, open, this::fold, this::openSecurity);
        // Kept (KP5): a row is a scope keyed by the lot it shows; a table of other rows is the same table.
        card.getChildren().add(Kept.scope("table", () -> SheetTable.of(sheet, open.contains("fund:everyHolding"), () -> fold("fund:everyHolding"))));
        if (sheet.lines() == 0) card.getChildren().add(Kept.scope("nothing", () -> line("Nothing it holds has \"" + holdingAsked.trim() + "\" in its name.")));
        return card;
    }

    static Label groupHead(String text) {
        Label l = Kept.label(text);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL) + " -fx-padding: 8 0 2 6;");
        return l;
    }

    /** A figure in a column, right-aligned, wrapping rather than cut, with a muted line under it (null: none). */
    static VBox figureCell(String value, String tone, String note, double width) {
        Label v = Kept.label(value);
        v.setStyle(Palette.figure(Palette.SIZE_BODY, tone == null ? Palette.TEXT_HEAD : tone));
        v.setWrapText(true);
        v.setMinWidth(0);
        v.setMaxWidth(width);
        v.setAlignment(Pos.CENTER_RIGHT);
        v.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
        VBox box = Kept.column(1, v);
        // Kept (KP5): a note drawn only sometimes is a scope of its own: an emptied wrapped label would keep the width of its words.
        if (note != null) {
            box.getChildren().add(Kept.scope("note", () -> {
                Label n = Kept.label(note);
                n.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                n.setWrapText(true);
                n.setMinWidth(0);
                n.setMaxWidth(width);
                n.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
                return n;
            }));
        }
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setMinWidth(width);
        box.setPrefWidth(width);
        box.setMaxWidth(width);
        return box;
    }

    /** The icon a holding is drawn with: its sector's, the bank's, a bond's paper, the safe for the preferred. */
    String iconOf(String key) {
        int c = FundView.companyOf(key);
        if (c == Equity.BANK) return Icons.BANK;
        if (c >= 0) return Icons.ofSector(ui.game.getSectors().byKey(Equity.COMPANIES[c]));
        if (key != null && key.startsWith("B:")) return Icons.PAPER;
        return Icons.SAFE;
    }

    /** ...and its colour. */
    static String colourOf(String key) {
        int c = FundView.companyOf(key);
        if (c == Equity.BANK) return Palette.MONEY_DARK;
        if (c >= 0) return Palette.BUSINESS;
        return Palette.MONEY;
    }

    /** A label grown a little and back, once, as a month lands on it. */
    static void pop(Label l) {
        javafx.animation.ScaleTransition up = new javafx.animation.ScaleTransition(Duration.millis(POP_MILLIS), l);
        up.setFromX(1); up.setFromY(1);
        up.setToX(1.12); up.setToY(1.12);
        up.setAutoReverse(true);
        up.setCycleCount(2);
        // Kept (KP5): on a kept page the label is handed back each month, and the last pop on it is stopped first.
        if (Kept.drawing()) Kept.play(l, up);
        else up.play();
    }

    /** How long a payment's pop takes each way. */
    static final double POP_MILLIS = 220;

    /** SINCE IT BEGAN, BY KIND's (i). */
    static final String KINDS_INFO = "Each kind of holding since the fund began: what the city put into it (bought on "
            + "the book, paid in a rescue, the preferred), what came back out of it (sold, repaid, redeemed), what it is "
            + "worth now and the income it paid. Its gain is worth plus got back plus income less put in, and the four add "
            + "up to the fund's own gain. Exact from the fund's record of every flow, on any save, whatever each lot's cost "
            + "was before cost tracking began.";

    VBox kindsCard(Game g) {
        VBox card = card(caption("SINCE IT BEGAN, BY KIND", KINDS_INFO, hint(kindsUnit(g).rounded())));
        GridPane t = Kept.grid();
        t.setHgap(8);
        t.setVgap(3);
        String[] heads = {"", "PUT IN", "GOT BACK", "WORTH", "INCOME", "GAIN"};
        for (int i = 0; i < heads.length; i++) {
            Label l = Kept.label(heads[i]);
            l.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            l.setWrapText(true);
            t.add(l, i, 0);
            if (i > 0) GridPane.setHalignment(l, javafx.geometry.HPos.RIGHT);
        }
        int r = 1;
        for (KindLine k : kinds(g)) {
            boolean total = "The fund".equals(k.name());
            final int at = r;
            // Kept (KP5): a kind is a scope keyed by its name, and its note, which it has only sometimes, one within it.
            boolean noted = Kept.scope("kind:" + k.name(), () -> {
                Label name = words(k.name(), Palette.SIZE_LABEL + 1, total ? Palette.TEXT_HEAD : Palette.TEXT_LABEL);
                name.setMinWidth(90);
                t.add(name, 0, at);
                String[] vals = {k.putIn(), k.gotBack(), k.worth(), k.income()};
                for (int i = 0; i < vals.length; i++) {
                    Label v = figure(vals[i], Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
                    t.add(v, i + 1, at);
                    GridPane.setHalignment(v, javafx.geometry.HPos.RIGHT);
                }
                // The gain wraps its percentage under it rather than push the card past its 612.
                Label gain = figure(k.gain().text(), Palette.SIZE_LABEL + 1, k.gain().tone());
                gain.setWrapText(true);
                gain.setMinWidth(0);
                gain.setMaxWidth(150);
                gain.setAlignment(Pos.CENTER_RIGHT);
                gain.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
                t.add(gain, 5, at);
                GridPane.setHalignment(gain, javafx.geometry.HPos.RIGHT);
                if (k.note() != null) {
                    Kept.scope("note", () -> {
                        Label n = words(k.note(), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
                        t.add(n, 0, at + 1, 6, 1);
                    });
                    return true;
                }
                return false;
            });
            r += noted ? 2 : 1;
        }
        card.getChildren().add(t);
        return card;
    }

    VBox closedCard(Game g) {
        List<Closed> all = closed(g);
        VBox card = card(caption("CLOSED", "Lots the fund no longer holds - sold out, repaid at maturity, written off "
                + "in a default, or passed to the rescue book in a rescue - with what they realized against what they "
                + "cost, and the income they paid while it held them. Newest first."));
        // Kept (KP5): a row is a scope keyed by the lot and the month it closed in, the fold's insides built only while it is open.
        if (all.isEmpty()) {
            card.getChildren().add(Kept.scope("none", () -> line("None yet.")));
            return card;
        }
        int n = 0;
        for (Closed c : all) {
            if (n++ >= CLOSED_ROWS) break;
            card.getChildren().add(Kept.scope("closed:" + c.key() + "|" + c.when(), () -> closedRow(c)));
        }
        if (all.size() > CLOSED_ROWS) {
            // The fold lists the newest CLOSED_FOLD_ROWS (CD9): every one was drawn before, thousands in an old fund.
            int end = Math.min(all.size(), CLOSED_ROWS + CLOSED_FOLD_ROWS);
            String title = end == all.size() ? "every closed lot (" + all.size() + ")" : "the newest " + end + " closed lots (of " + all.size() + ")";
            card.getChildren().add(Kept.scope("fund:closed", () -> details("fund:closed", title, open, this::redraw, () -> {
                VBox more = Kept.column(2);
                for (int i = CLOSED_ROWS; i < end; i++) {
                    Closed c = all.get(i);
                    more.getChildren().add(Kept.scope("closed:" + c.key() + "|" + c.when(), () -> closedRow(c)));
                }
                if (end < all.size()) {
                    more.getChildren().add(Kept.scope("older", () -> words("and " + (all.size() - end) + " older, not listed",
                            Palette.SIZE_CAPTION, Palette.TEXT_MUTED)));
                }
                return more;
            })));
        }
        return card;
    }

    HBox closedRow(Closed c) {
        Label name = words(c.name(), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        Label when = words(c.when(), Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
        VBox named = Kept.column(0, name, when);
        HBox.setHgrow(named, Priority.ALWAYS);
        named.setMinWidth(0);
        VBox fig = Kept.column(0, figure(c.realized().text(), Palette.SIZE_LABEL + 1, c.realized().tone()),
                figure("income " + c.income(), Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        fig.setAlignment(Pos.CENTER_RIGHT);
        HBox row = Kept.row(8, named, fig);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-cursor: hand; -fx-padding: 2 0 2 0;");
        Kept.give(row.onMouseClickedProperty(), e -> openSecurity(c.key()));
        return row;
    }

    /* =====================================================================
       SEARCH - what can the fund buy, and what is it doing?
       ===================================================================== */

    /** Search's chips. */
    static final String[] FILTERS = {"All", "Shares", "Bonds", "Held"};

    /** Search's (i): the spec's D1. */
    static final String SEARCH_INFO = "Every company listed on the exchange, every business's bond still outstanding, and "
            + "the bank's preferred and its warrants while the fund holds them. Type a company's or an issuer's name, "
            + "a bond's number (\"#142\"), a coupon (\"2.8\"), the year it falls due, or a kind - bond, share, bank, "
            + "preferred. Names that start with what you typed come first, then what the fund holds, then the biggest. "
            + "Empty, it is the market: your holdings, the shares by their value, the bonds by their face.";

    /** The key in a result row's properties that names its security, for the bench to read. */
    static final String FOUND = "fund.found";

    /** Whether the results are listed: words are typed, or a chip was pressed (the old Search tab listed the market on an empty box; the page's treemap is the market of what it holds, so the list waits to be asked for). */
    boolean searching() { return searched || !query.isBlank(); }

    /**
     * Search as the holdings' box (UX22): the box and its four chips over the results, the old Search tab's - FundView.search() on what is
     * typed, the results refilled in place as the box is typed in, a result opening its security's page as it did.
     */
    VBox searchBlock(Game g) {
        boolean wasTyping = box != null && box.isFocused();
        // Kept (KP5): each part of it is a scope of its own. The results are the one list filled in place as the box is typed in
        // (outside a draw, with new nodes) and filled from the kept nodes at a draw.
        VBox results = Kept.scope("results", () -> {
            VBox list = Kept.column(2);
            list.setMaxWidth(Double.MAX_VALUE);
            fillResults(g, list);
            return list;
        });
        Node top = Kept.scope("top", () -> {
            box = searchBox(query, "find a company, a coupon, a year", fin.narrow() ? PanelPieces.CARD_WIDE - 26 : 520, typed -> {
                query = typed;
                searchRows = SEARCH_ROWS;
                fillResults(g, results);
            }, () -> { if (ui.rootMenu != null) ui.rootMenu.requestFocus(); });
            HBox find = Kept.row(8, Pieces.icon(Icons.SEARCH, Palette.TEXT_MUTED, 15), box);
            find.setAlignment(Pos.CENTER_LEFT);
            HBox which = Settings.cells(FILTERS, filter, pick -> {
                // The chip that is lit, pressed again with no words typed, puts the list away.
                if (searched && pick.equals(filter) && query.isBlank()) searched = false;
                else { filter = pick; searched = true; }
                searchRows = SEARCH_ROWS;
                redraw();
            });
            if (fin.narrow()) return Kept.column(8, find, which);
            HBox row = Kept.row(14, find, which);
            row.setAlignment(Pos.CENTER_LEFT);
            return row;
        });
        // A kept box keeps the focus across a redraw: only a box made new under the player's typing is given it back, the caret at the end.
        if (wasTyping && Kept.isNew(box)) {
            TextField again = box;
            javafx.application.Platform.runLater(() -> {
                if (again.isFocused()) return;
                again.requestFocus();
                again.positionCaret(again.getText().length());
            });
        }
        return Kept.column(8, top, results);
    }

    /** The results, refilled in place as the box is typed in (a redraw would lose the next key). */
    void fillResults(Game g, VBox results) {
        results.getChildren().clear();
        if (!query.equals(resultsQuery) || !filter.equals(resultsFilter)) searchRows = SEARCH_ROWS;
        resultsQuery = query;
        resultsFilter = filter;
        if (!searching()) return;
        List<FundView.Hit> all = FundView.search(g, query, filter);
        if (all.isEmpty()) {
            results.getChildren().add(Kept.scope("none", () -> line(query.isBlank() ? "Nothing on the market."
                    : "Nothing matches \"" + query.trim() + "\".")));
            return;
        }
        // FP1 keeps a result row in its place when the market changes its securities. Every field and click target is set again.
        // Section heads and the lines said only sometimes have scopes of their own.
        String section = null;
        boolean anyBond = all.stream().anyMatch(h -> FundView.BOND.equals(h.kind()));
        int shown = Math.min(searchRows, all.size());
        List<Found> visible = found(g, all.subList(0, shown));
        for (int row = 0; row < visible.size(); row++) {
            Found f = visible.get(row);
            if (f.section() != null && !f.section().equals(section)) {
                section = f.section();
                final String head = section;
                results.getChildren().add(Kept.scope("section:" + head, () -> groupHead(head)));
            }
            results.getChildren().add(Kept.scope("found:" + row, () -> {
                HBox found = foundRow(g, f);
                found.getProperties().put(FOUND, f.key());
                return found;
            }));
        }
        if (query.isBlank() && !anyBond && ("All".equals(filter) || "Bonds".equals(filter))) {
            results.getChildren().add(Kept.scope("noBonds", () -> groupHead(FundView.BONDS_SECTION)));
            results.getChildren().add(Kept.scope("noBond", () -> line("No company has a bond outstanding.")));
        }
        if (shown < all.size()) {
            // WHY (RES3): Show more is a click, not a key, so it redraws kept: the rows on show are handed back and only the next
            // SEARCH_ROWS are made. Refilled outside a draw, every press made every row on show new, so reaching a list's last page made
            // rows in the square of its pages; an issuer's search names the lots the fund closed on its matured bonds, which grow with
            // the months, and KeptCheck's section 63 ran out of heap pressing through one (RES3-notes.md).
            results.getChildren().add(Kept.scope("more", () -> stepChip("Show more · " + (all.size() - shown) + " left", () -> {
                searchRows += SEARCH_ROWS;
                redraw();
            }, false)));
        }
    }

    HBox foundRow(Game g, Found f) {
        Label name = Kept.label(f.name());
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setStyle(Palette.words(Palette.SIZE_BODY + 1, Palette.TEXT_BODY));
        Label sub = Kept.label(f.sub());
        sub.setWrapText(true);
        sub.setMinWidth(0);
        sub.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        VBox named = Kept.column(0, name, sub);
        if (fin.narrow()) return narrowFound(f, named);
        HBox lead = Kept.row(8, iconSquare(iconOf(f.key()), colourOf(f.key()), 26, 14), named);
        lead.setAlignment(Pos.CENTER_LEFT);
        lead.setMinWidth(300);
        lead.setPrefWidth(330);
        lead.setMaxWidth(330);
        HBox tagBox = Kept.row(0, tag(f.tag(), colourOf(f.key())));
        tagBox.setMinWidth(86);
        tagBox.setAlignment(Pos.CENTER_LEFT);
        VBox priceBox = Kept.scope(f.price().isEmpty() ? "empty price" : "price", () -> figureCell(f.price(), null, null, 150));
        Label mv = Kept.scope(f.move().isEmpty() ? "empty move" : "move", () -> words(f.move(), Palette.SIZE_LABEL, Palette.TEXT_BODY));
        mv.setMinWidth(0);
        mv.setPrefWidth(220);
        mv.setMaxWidth(220);
        // Kept (KP5): the line or the space it leaves are scopes of their own (a node of one is not handed to the other).
        boolean lined = f.spark() != null && f.spark().length >= 2;
        Node spark = Kept.scope(lined ? "spark" : "space", () -> lined
                ? sparkline(f.spark(), months(g, f.spark().length), Palette.BUSINESS, 96, 22) : spacer(96));
        Label held = Kept.scope(f.held().isEmpty() ? "empty held" : "held", () -> words(f.held(), Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        held.setMinWidth(0);
        HBox.setHgrow(held, Priority.ALWAYS);
        held.setMaxWidth(Double.MAX_VALUE);
        held.setAlignment(Pos.CENTER_RIGHT);
        Label arrow = Kept.label("›");
        arrow.setStyle(Palette.strong(Palette.SIZE_HEADING + 2, Palette.ACCENT));
        arrow.setMinWidth(16);
        HBox row = Kept.row(10, lead, tagBox, priceBox, mv, spark, held, arrow);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(44);
        String rest = "-fx-padding: 4 6 4 6; -fx-background-radius: 6; -fx-cursor: hand;"
                + " -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;";
        // Kept (KP5): the look the pointer calls for is chosen from isHover() where it is set (a kept row is not entered afresh).
        row.setStyle(row.isHover() ? rest + " -fx-background-color: " + Palette.CONTROL + ";" : rest);
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + " -fx-background-color: " + Palette.CONTROL + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest));
        Kept.give(row.onMouseClickedProperty(), e -> openSecurity(f.key()));
        return row;
    }

    /** A result in the panel: what it is, its price and its move, and what the fund holds of it under its name. */
    private HBox narrowFound(Found f, VBox named) {
        named.setMinWidth(0);
        HBox.setHgrow(named, Priority.ALWAYS);
        if (!f.held().isEmpty()) named.getChildren().add(Kept.scope("held", () -> words(f.held(), Palette.SIZE_LABEL, Palette.MONEY)));
        VBox right = Kept.column(0);
        if (!f.price().isEmpty()) right.getChildren().add(Kept.scope("price", () -> figure(f.price(), Palette.SIZE_HEADING, Palette.TEXT_HEAD)));
        if (!f.move().isEmpty()) right.getChildren().add(Kept.scope("move", () -> {
            Label l = words(f.move(), Palette.SIZE_CAPTION, Palette.TEXT_LABEL);
            l.setMaxWidth(150);
            l.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
            return l;
        }));
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setMinWidth(Region.USE_PREF_SIZE);
        return pressed(Kept.row(8, iconSquare(iconOf(f.key()), colourOf(f.key()), 24, 13), named, tag(f.tag(), colourOf(f.key())), right), () -> openSecurity(f.key()));
    }

    static Region spacer(double w) {
        Region r = Kept.region();
        r.setMinWidth(w);
        r.setPrefWidth(w);
        return r;
    }

    /** The last `n` months of the history's axis, for a sparkline of n points. */
    static List<Integer> months(Game g, int n) {
        List<Integer> axis = g.getHistorySave().getMonth();
        return axis.subList(Math.max(0, axis.size() - n), axis.size());
    }

    /* =====================================================================
       A SECURITY - what is it, what has it done, and what do we have in it?
       ===================================================================== */

    void securityPage(VBox page) {
        Game g = ui.game;
        String key = security;
        Security s = security(g, key);
        int c = FundView.companyOf(key);
        HistorySave h = g.getHistorySave();

        /* ----- the left: its head, its chart, its facts, its book, its record ----- */
        // Kept (KP5): each part of the page is a scope of its own, and what a part has only sometimes is a scope within it.
        boolean narrow = fin.narrow();
        VBox left = Kept.scope("left", () -> {
            VBox column = Kept.column(narrow ? PanelPieces.GAP : Palette.GAP_LOOSE);
            Label nm = Kept.label(s.name());
            nm.setWrapText(true);
            nm.setMinWidth(0);
            nm.setStyle(Palette.strong(Palette.SIZE_SECTION + 2, Palette.TEXT_HEAD));
            HBox titleRow = Kept.row(10, iconSquare(iconOf(key), colourOf(key), 34, 18), nm, tag(s.tag(), colourOf(key)));
            titleRow.setAlignment(Pos.CENTER_LEFT);
            VBox headBox = Kept.column(4, titleRow);
            // The panel's head says the price (UX11); a wide page says it here, as its name's own figure.
            if (!narrow) headBox.getChildren().add(Kept.scope("px", () -> figure(s.price(), 28, Palette.TEXT_HEAD)));
            headBox.getChildren().add(Kept.scope("note", () -> words(s.priceNote(), Palette.SIZE_LABEL + 1, Palette.TEXT_MUTED)));
            if (c >= 0 && h.months() >= 2) {
                TimeChart chart = Kept.scope("price", () -> priceChart(g, c));
                double[][] series = FundView.sharePrices(g, c);
                String mv = windowMove(series[0], h.getMonth(), priceWindow);
                if (mv != null) headBox.getChildren().add(Kept.scope("move", () -> words(mv, Palette.SIZE_LABEL + 1, Palette.TEXT_BODY)));
                Label title = Kept.scope("title", () -> {
                    Label t = Kept.label("ITS PRICE, A SHARE TODAY");
                    t.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
                    t.setMinWidth(Region.USE_PREF_SIZE);
                    return t;
                });
                // In the panel the title stands over the chart, so its lines' chips have the row to themselves.
                Kept.set(chart.lead().getChildren(), narrow ? List.of() : List.of(title));
                if (narrow) headBox.getChildren().add(title);
                chart.onSettled(this::redraw);
                column.getChildren().addAll(headBox, chart);
            } else if (key.startsWith("B:") && g.getBondMarket().bond(FundView.bondIdOf(key)) != null) {
                column.getChildren().addAll(headBox, Kept.scope("cashFlow", () -> cashFlowCard(g, g.getBondMarket().bond(FundView.bondIdOf(key)))));
            } else {
                column.getChildren().add(headBox);
            }
            if (narrow) return column;
            if (!s.facts().isEmpty()) column.getChildren().add(Kept.scope("facts", () -> factsGrid(g, key, s.facts())));
            Node book = Kept.scope("book", () -> bookCard(g, key));
            if (book != null) column.getChildren().add(book);
            column.getChildren().add(Kept.scope("record", () -> recordCard(g, key)));
            return column;
        });

        /* ----- the right: your position, and the ticket ----- */
        VBox right = Kept.scope("right", () -> {
            VBox column = Kept.column(Palette.GAP_LOOSE, Kept.scope("position", () -> positionCard(g, key)));
            if (FundView.companyOf(key) >= 0 || (key.startsWith("B:") && g.getBondMarket().bond(FundView.bondIdOf(key)) != null)) {
                column.getChildren().add(Kept.scope("ticket", () -> ticketCard(g, key)));
            }
            // The loans from the bank are not traded: their desk is the bank's sale, and the order of what it sells (LP4).
            if (key.equals(FundLedger.PACKAGES_KEY)) column.getChildren().add(Kept.scope("loans", () -> loansCard(g)));
            if (c == Equity.BANK) column.getChildren().add(Kept.scope("stake", () -> stakeCard(g)));
            return column;
        });
        if (narrow) {
            // The panel: its price and its picture, what you hold, the ticket, and what rests on its book; its facts and its record are the wide sheet's.
            page.getChildren().addAll(left, right);
            Node book = Kept.scope("book", () -> bookCard(g, key));
            if (book != null) page.getChildren().add(book);
            page.getChildren().add(Kept.scope("wide", () -> card(PanelPieces.openWide(ui, "Its facts and its whole record",
                    s.facts().isEmpty() ? "Every trade in it and what happened to it." : "What it earns, what it owes and who holds it; every trade in it."))));
            return;
        }
        right.setMinWidth(320);
        right.setPrefWidth(RIGHT);
        right.setMaxWidth(RIGHT);
        HBox.setHgrow(left, Priority.ALWAYS);
        left.setMinWidth(0);
        HBox both = Kept.row(TILE_GAP, left, right);
        both.setAlignment(Pos.TOP_LEFT);
        page.getChildren().add(both);
    }

    /** The move over a chart's window, in ink: "▲ 4.3% over 10Y". */
    static String windowMove(double[] series, List<Integer> axis, ChartModel window) {
        if (series == null || axis.isEmpty() || window.span() <= 0) return null;
        int i0 = ChartModel.nearest(axis, window.firstMonthShown()), i1 = ChartModel.nearest(axis, window.lastMonthShown());
        if (i0 < 0 || i1 < 0) return null;
        while (i0 < i1 && !(series[i0] > 0)) i0++;
        double a = series[i0], b = series[i1];
        if (!(a > 0) || !(b > 0) || i1 <= i0) return null;
        String m = move(b / a - 1, axis.get(i1) - axis.get(i0));
        return m == null ? null : m + (wholeRange(window) ? " over " + rangeName(window.range())
                : " from " + month(axis.get(i0)) + " to " + month(axis.get(i1)));
    }

    /** A company's price a share today, its fair value, and the fund's average cost, on City History's chart. */
    TimeChart priceChart(Game g, int c) {
        HistorySave h = g.getHistorySave();
        double[][] s = FundView.sharePrices(g, c);
        List<TimeChart.Line> lines = new ArrayList<>(List.of(
                new TimeChart.Line("last", "the quote", Palette.BUSINESS, 0, s[0],
                        v -> HistoryScreen.plotScale("share", v), v -> price(g, false, v), ""),
                new TimeChart.Line("fair", "fair value", Palette.RAMP_REST, 0, s[1],
                        v -> HistoryScreen.plotScale("share", v), v -> price(g, false, v), "")));
        boolean cost = false;
        for (double v : s[2]) if (v > 0) { cost = true; break; }
        if (cost) lines.add(new TimeChart.Line("cost", "your average cost", Palette.MONEY_LIGHT, 0, s[2],
                v -> HistoryScreen.plotScale("share", v), v -> price(g, false, v), ""));
        // Kept (KP5), as the Bank's charts are: made once in its scope (its window and its hidden lines are the screen's), told its
        // data and its size at every draw.
        TimeChart chart = TimeChart.kept("fund:price:" + c, ui.historyScreen, priceWindow, priceHidden, true);
        chart.setData(h.getMonth(), lines, HistoryScreen.axisFor("share"), null, false, false, null, List.of(), List.of(),
                FundView.flagsFor(g, Equity.COMPANIES[c]), "no months recorded yet");
        if (fin.narrow()) {
            chart.setSize(PanelPieces.WIDE - TimeChart.FRAMED, 180);
            chart.inPanel();
        } else chart.setSize(LEFT - TimeChart.FRAMED, 220);
        chart.withoutFullScreen();
        return chart;
    }

    /** A bond's chart is what it still pays (the spec's D9): a column a calendar year, its coupons and its face, the fund's part solid. */
    VBox cashFlowCard(Game g, CorporateBond b) {
        List<FundView.YearFlow> flows = FundView.bondCashFlows(g, b);
        List<Column> cols = new ArrayList<>();
        for (FundView.YearFlow y : flows) {
            List<Segment> parts = new ArrayList<>();
            parts.add(seg(y.fundCoupons(), Palette.MONEY_LIGHT, "the fund's coupons " + d(g, y.fundCoupons())));
            if (y.fundFace() > 0) parts.add(seg(y.fundFace(), Palette.MONEY, "the fund's face " + d(g, y.fundFace())));
            double rest = (y.coupons() - y.fundCoupons()) + (y.face() - y.fundFace());
            if (rest > 0) parts.add(FinancesScreen.ghost(rest, Palette.MONEY_LIGHT, null, "the rest of the bond's " + d(g, rest)));
            cols.add(new Column(String.valueOf(y.year()), null, y.face() > 0 ? d(g, y.fundFace() + y.fundCoupons()) : null,
                    parts, false, y.face() > 0 ? "repaid" : null, Palette.MONEY,
                    y.year() + ": " + d(g, y.coupons() + y.face()) + " in all, " + d(g, y.fundCoupons() + y.fundFace())
                            + " of it the fund's", null));
        }
        VBox card = card(caption("WHAT IT STILL PAYS", "A bond's price is not kept month by month, so its chart is its "
                + "cash: a twelfth of its coupon on its face every month it has left, and the face in its last, a column "
                + "a calendar year. Solid is the fund's part; outlined, the rest of the bond's."));
        if (cols.isEmpty()) card.getChildren().add(Kept.scope("nothing", () -> line("Nothing: it falls due this month.")));
        else card.getChildren().add(Kept.scope("columns", () -> columns(cols, 0, 0, 180)));
        card.getChildren().add(Kept.scope("key", () -> keyRow(keySwatch(Palette.MONEY_LIGHT, "coupons"), keySwatch(Palette.MONEY, "face"),
                FinancesScreen.swatch(Palette.MONEY_LIGHT, "the rest of the bond", true))));
        return card;
    }

    /** KEY STATS: eight tiles, four across; the market book against the cap as a bullet bar. */
    GridPane factsGrid(Game g, String key, List<String[]> facts) {
        GridPane grid = equalColumns(4, TILE_GAP);
        int c = FundView.companyOf(key);
        for (int i = 0; i < facts.size(); i++) {
            String[] f = facts.get(i);
            final int at = i;
            // Kept (KP5): a tile is a scope keyed by what it is, and what it has only sometimes a scope within it.
            VBox tile = Kept.scope("fact:" + f[0], () -> {
                Label cap = Kept.label(f[0]);
                cap.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                cap.setWrapText(true);
                VBox t = Kept.column(3, cap, words(f[1], Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
                if ("AGAINST THE CAP".equals(f[0]) && c >= 0) {
                    t.getChildren().add(Kept.scope("bullet", () -> {
                        Equity reg = g.getEquity();
                        double mkt = reg.getShares(c) > 0 ? reg.getCityMarketShares(c) / reg.getShares(c) : 0;
                        return bulletBar(mkt, TreasuryFund.OWNERSHIP_LIMIT, Palette.BUSINESS, 0, null);
                    }));
                }
                CorporateBond bond = c < 0 ? g.getBondMarket().bond(FundView.bondIdOf(key)) : null;
                if ("THE FUND HOLDS".equals(f[0]) && bond != null) {
                    // Its holders as the bond market's one bar: households, the bank, companies, the world, the fund.
                    t.getChildren().add(Kept.scope("holders", () -> fin.holdersBar(new double[] {bond.households(), bond.bank(), bond.companiesTotal(),
                            bond.world(), bond.city()}, 6, false)));
                }
                t.getChildren().add(words(f[2], Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                t.setStyle(FinancesScreen.cardStyle(Palette.EDGE));
                t.setMaxWidth(Double.MAX_VALUE);
                return t;
            });
            GridPane.setFillHeight(tile, true);
            grid.add(tile, at % 4, at / 4);
        }
        return grid;
    }

    /** THE BOOK: today's depth, asks over bids, a row a price level, each with what rests there. */
    Node bookCard(Game g, String key) {
        int c = FundView.companyOf(key);
        CorporateBond b = c < 0 ? g.getBondMarket().bond(FundView.bondIdOf(key)) : null;
        OrderBook book = c >= 0 ? g.getExchange().bookOf(c) : b != null ? g.getBondMarket().bookOf(b) : null;
        if (book == null) return null;
        boolean bond = b != null;
        VBox card = card(caption("THE BOOK", "What rests on its book now, a row a price: what is asked over what is bid, "
                + "the best nearest the middle. The step withdraws every order and every participant posts again; "
                + "between steps a household short of money sells into the bids." + (c == Equity.BANK
                ? " The desk's asks in the bank's own shares are new shares, which the fund never buys." : "")));
        List<OrderBook.Level> bids = book.levels(OrderBook.Side.BUY), asks = book.levels(OrderBook.Side.SELL);
        // Kept (KP5): a level is a scope keyed by its side and price; what is missing, and the key, are scopes of their own.
        if (bids.isEmpty() && asks.isEmpty()) {
            card.getChildren().add(Kept.scope("nobody", () -> line("Nobody is bidding and nobody is selling.")));
            return card;
        }
        int shown = 8;
        double most = 0;
        for (int i = 0; i < Math.min(shown, bids.size()); i++) most = Math.max(most, bids.get(i).quantity());
        for (int i = 0; i < Math.min(shown, asks.size()); i++) most = Math.max(most, asks.get(i).quantity());
        final double widest = most;
        List<OrderBook.Level> askRows = new ArrayList<>(asks.subList(0, Math.min(shown, asks.size())));
        java.util.Collections.reverse(askRows);
        // (a level is the Nth best of its side, whatever its price is this month)
        for (int i = 0; i < askRows.size(); i++) {
            OrderBook.Level l = askRows.get(i);
            card.getChildren().add(Kept.scope("ask:" + i, () -> depthRow(g, l, false, widest, bond)));
        }
        if (asks.isEmpty()) card.getChildren().add(Kept.scope("noAsks", () -> muted("nobody is asking")));
        if (bids.isEmpty()) card.getChildren().add(Kept.scope("noBids", () -> muted("nobody is bidding")));
        for (int i = 0; i < Math.min(shown, bids.size()); i++) {
            OrderBook.Level l = bids.get(i);
            final int at = i;
            card.getChildren().add(Kept.scope("bid:" + at, () -> depthRow(g, l, true, widest, bond)));
        }
        card.getChildren().add(Kept.scope("key", () -> keyRow(keySwatch(Palette.MONEY, "bids"), keySwatch(Palette.BUSINESS_LIGHT, "asks"))));
        return card;
    }

    Node depthRow(Game g, OrderBook.Level l, boolean bid, double most, boolean bond) {
        double side = fin.narrow() ? 140 : 220;
        double w = most > 0 ? Math.max(2, l.quantity() / most * side) : 2;
        Region bar = Kept.region();
        bar.setMinSize(w, 12);
        Pieces.prefSize(bar, w, 12);
        bar.setMaxSize(w, 12);
        bar.setStyle("-fx-background-color: " + (bid ? Palette.MONEY : Palette.BUSINESS_LIGHT) + "; -fx-background-radius: 2;");
        HBox left = Kept.row(0), right = Kept.row(0);
        left.setMinWidth(side);
        left.setPrefWidth(side);
        right.setMinWidth(side);
        right.setPrefWidth(side);
        left.setAlignment(Pos.CENTER_RIGHT);
        right.setAlignment(Pos.CENTER_LEFT);
        (bid ? left : right).getChildren().add(bar);
        Label p = figure(price(g, bond, l.price()), Palette.SIZE_LABEL, Palette.TEXT_HEAD);
        p.setMinWidth(120);
        p.setAlignment(Pos.CENTER);
        Label q = figure(bond ? d(g, l.quantity()) : shares(l.quantity()), Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
        HBox row = Kept.row(6, left, p, right, q);
        row.setAlignment(Pos.CENTER_LEFT);
        // Kept (KP5): the row's own tooltip (Kept.tip), its words set each draw.
        Kept.tip(row, (bid ? "bid" : "asked") + " at " + price(g, bond, l.price()) + " · "
                + (bond ? d(g, l.quantity()) + " of face" : shares(l.quantity()) + " shares") + " · " + l.orders()
                + (l.orders() == 1 ? " order" : " orders"), 150);
        return row;
    }

    /** This security's own record: its newest SECURITY_ROWS lines. */
    VBox recordCard(Game g, String key) {
        VBox card = card(caption("ITS RECORD", "Every trade in it, by the rule and by your orders, and what happened to it - a "
                + "split, a maturity, a write-down - newest first."));
        List<Act> rows = acts(g, "All", key, 0);
        // Kept (KP5): a row is a scope keyed by its month and words; what the card says only sometimes is a scope of its own.
        if (rows.isEmpty()) card.getChildren().add(Kept.scope("nothing", () -> line("Nothing yet.")));
        int n = 0;
        for (Act a : rows) {
            if (n++ >= SECURITY_ROWS) break;
            card.getChildren().add(Kept.scope("act:" + a.month() + ":" + a.what(), () -> actRow(g, a, false, "")));
        }
        if (rows.size() > SECURITY_ROWS) card.getChildren().add(Kept.scope("all", () -> doorPill("All of it on Activity", Icons.REPORTS, Palette.MONEY, () -> go("Activity"))));
        return card;
    }

    /** YOUR POSITION. */
    VBox positionCard(Game g, String key) {
        VBox card = card(caption("YOUR POSITION", "What the fund holds of it, what that cost by the average-cost method, what "
                + "it is worth at the mark, and what it has made: unrealized on what it still holds, realized on what it "
                + "sold, and the income it was paid. The bank's shares can be in two books: the market book, which the rule "
                + "trades, and the rescue book, which the city took in a rescue and the rule never sells."));
        for (PositionLine l : position(g, key)) {
            // Kept (KP5): a line is a scope keyed by its label, its note a scope within it.
            Kept.scope((l.value().isEmpty() ? "head:" : "line:") + l.label(), () -> {
                if (l.value().isEmpty()) {
                    Label head = Kept.label(l.label());
                    head.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED) + " -fx-padding: 4 0 0 0;");
                    card.getChildren().add(head);
                    return;
                }
                card.getChildren().add(narrowLine(l.label(), l.value(), l.tone()));
                if (l.note() != null) card.getChildren().add(Kept.scope("note", () -> muted(l.note())));
            });
        }
        return card;
    }

    /**
     * A line in the security page's right column, 412 at the 1,389 window:
     * its words at the left and its figure at the right, both wrapping rather
     * than cut - FinancesScreen.cardLine()'s figure is never cut, and a long
     * quote ("193.70 for D$19.7M, D$101,771 on average") would push past the
     * card.
     */
    static HBox narrowLine(String label, String value, String tone) {
        Label what = words(label, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        what.setMinWidth(96);
        what.setPrefWidth(150);
        Label v = Kept.label(value);
        v.setStyle(BuildScreen.figureAt(Palette.SIZE_LABEL + 1, tone == null ? Palette.TEXT_HEAD : tone));
        v.setWrapText(true);
        v.setMinWidth(0);
        v.setMaxWidth(Double.MAX_VALUE);
        v.setAlignment(Pos.TOP_RIGHT);
        v.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
        HBox.setHgrow(v, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP, what, v);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    /** The city's stake in its bank as a ring, with a door to the Bank tab's owners (the rescue book's card's, here too). */
    VBox stakeCard(Game g) {
        double stake = g.cityStakeInBank();
        HBox ring = Kept.row(10, ring(stake, Palette.MONEY, 56, 6, FinancesScreen.pc(stake), 11),
                words("the city's stake in its bank, both books", Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        ring.setAlignment(Pos.CENTER_LEFT);
        ring.setStyle("-fx-cursor: hand;");
        Kept.give(ring.onMouseClickedProperty(), e -> ui.bankScreen.openPage("Capital & owners"));
        return card(caption("THE CITY'S STAKE", null), ring, doorPill("The bank's owners", Icons.BANK, Palette.MONEY, () -> ui.bankScreen.openPage("Capital & owners")));
    }

    /* ------------------------------ the ticket ------------------------------ */

    /** A new security's ticket: buy, by amount, nothing chosen, at fair value. */
    void resetTicket(String key) {
        ticketKey = key;
        buy = true;
        byAmount = true;
        amount = MoneyDraft.NONE;
        priceKind = FAIR;
        steps = 0;
        review = false;
    }

    /** THE ORDER TICKET's (i). */
    static final String TICKET_INFO = "An order goes on the book at the next month's step, after every other participant "
            + "has posted - the rule first - and is good for that month: it takes what is offered at or better than its "
            + "price, at the offers' own prices, and what is left waits at its price until the step after withdraws it. "
            + "Fair value is what the rule asks at, and a bond's value what it bids; a share it bids at the desk's ask, "
            + pct1(TreasuryFund.RULE_PREMIUM).replace(".0", "") + " over fair. You may name another. A buy's money is held for it from the moment you "
            + "place it until it fills or lapses, and the rule bids with the rest. A buy goes no further than the room "
            + "under the cap the rule keeps of a company, counting what the fund holds of it and your other buys on it, on "
            + "the book or waiting, as if all of them filled; the rule's own bid makes way for yours, from the moment you "
            + "place it. Past the cap the rule asks the excess back " + nth(TreasuryFund.LIMIT_SALE_SHARE)
            + " a month at fair value, from the next step, ahead of the companies' buybacks. "
            + "The quote reads today's book, which the step withdraws and posts afresh, so it says what stands now, not "
            + "what will fill. Steps follow the figure's leading digit and its tenth, never below the least money "
            + "step for an amount or a bond's face, and one for a count of shares.";

    VBox ticketCard(Game g, String key) {
        if (!key.equals(ticketKey)) resetTicket(key);
        boolean bond = key.startsWith("B:");
        int drawn = g.moneyEpoch();   // the ticket, its steps and its quote are this draw's money (REV-CUR1 delta 4, 4)
        MoneyDraft drawnAmount = amount;
        Ticket t = ticket(g, key, buy, byAmount, amount.amount(), priceKind, steps, review);
        VBox card = card(caption("THE ORDER TICKET", TICKET_INFO));

        /* ----- buy or sell; by amount or by quantity ----- */
        HBox side = Settings.cells(new String[] {"Buy", "Sell"}, buy ? "Buy" : "Sell", pick -> {
            boolean b = "Buy".equals(pick);
            if (b != buy) { buy = b; byAmount = b; amount = MoneyDraft.NONE; review = false; }
            redraw();
        });
        HBox mode = Settings.cells(new String[] {"by amount", "by quantity"}, byAmount ? "by amount" : "by quantity",
                pick -> {
                    boolean a = "by amount".equals(pick);
                    if (a != byAmount && t.quote() != null) {
                        // The toggle converts at the order's price.
                        amount = new MoneyDraft(a ? t.quote().units() * t.quote().price() : t.quote().units(), Kept.pressedIn(drawn));
                    }
                    byAmount = a;
                    review = false;
                    redraw();
                });
        card.getChildren().addAll(side, mode);

        /* ----- the figure and its steps ----- */
        // Kept (KP5): a step is a scope keyed by its words in its row; what the ticket says only sometimes is a scope of its own.
        String[] figs = ticketFigure(g, t, bond, byAmount, amount.amount());
        Label figLabel = figure(figs[0], Palette.SIZE_TITLE, amount.amount() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_SPENT);
        String other = figs[1];
        card.getChildren().add(figLabel);
        if (other != null) card.getChildren().add(Kept.scope("other", () -> muted(other)));
        FlowPane up = Kept.flow(4, 4), down = Kept.flow(4, 4);
        double held = t.quote() == null ? 0 : t.quote().unitsHeld();
        if (byAmount || bond) {
            for (double s : moneySteps(g, amount.amount())) {
                up.getChildren().add(Kept.scope("up:+" + s, () -> stepChip("+" + d(g, s), () -> { amount = amount.plus(s, Kept.pressedIn(drawn)); review = false; redraw(); }, false)));
                down.getChildren().add(Kept.scope("down:-" + s, () -> stepChip("−" + d(g, s), () -> { amount = amount.less(s, Kept.pressedIn(drawn)); review = false; redraw(); }, true)));
            }
        } else {
            double shareCount = amount.amount();
            for (double s : MagnitudeSteps.count(shareCount)) {
                up.getChildren().add(Kept.scope("up:+" + s, () -> stepChip("+" + shares(s).replace(".00", ""), () -> { amount = amount.plus(s, Kept.pressedIn(drawn)); review = false; redraw(); }, false)));
                down.getChildren().add(Kept.scope("down:-" + s, () -> stepChip("−" + shares(s).replace(".00", ""), () -> { amount = amount.less(s, Kept.pressedIn(drawn)); review = false; redraw(); }, true)));
            }
        }
        if (!buy && held > 0) {
            for (double part : new double[] {.25, .5, 1}) {
                String w = part == 1 ? "all" : part == .5 ? "½" : "¼";
                up.getChildren().add(Kept.scope("up:" + w, () -> stepChip(w, () -> {
                    amount = new MoneyDraft(byAmount ? held * part * (t.quote() == null ? 0 : t.quote().price()) : held * part, Kept.pressedIn(drawn));
                    review = false;
                    redraw();
                }, false)));
            }
        }
        if (buy && g.fundCashFree() > 0) {
            up.getChildren().add(Kept.scope("up:free", () -> stepChip("all its free cash", () -> {
                byAmount = true;
                amount = new MoneyDraft(g.fundCashFree(), Kept.pressedIn(g.moneyEpoch()));   // read now, as its press took it
                review = false;
                redraw();
            }, false)));
        }
        down.getChildren().add(Kept.scope("down:clear", () -> stepChip("clear", () -> { amount = MoneyDraft.NONE; review = false; redraw(); }, true)));
        card.getChildren().addAll(up, down);

        /* ----- the price ----- */
        card.getChildren().add(Kept.scope("price", () -> priceChips(g, key, bond)));

        /* ----- the quote ----- */
        for (PositionLine l : t.lines()) {
            Kept.scope("line:" + l.label(), () -> {
                card.getChildren().add(narrowLine(l.label(), l.value(), l.tone()));
                if (l.note() != null) card.getChildren().add(Kept.scope("note", () -> muted(l.note())));
            });
        }

        /* ----- the action ----- */
        int epoch = g.moneyEpoch();   // the ticket is this draw's money: a reform under the press refuses the order (REV-CUR1 delta 3, A)
        ActionButton go = actionButton(Icons.EXCHANGE, Palette.MONEY, ACTION_TALL, t.press(), () -> press(g, key, t, epoch, drawnAmount));
        go.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().add(go);
        if (review) card.getChildren().add(Kept.scope("change", () -> door("Change it", Palette.ACCENT, () -> { review = false; redraw(); })));
        if (t.held() != null) {
            double needs = t.quote() == null ? 0 : Math.max(0, t.quote().money() - g.fundCashFree());
            card.getChildren().add(Kept.scope("payIn", () -> doorPill("Pay in", Icons.COIN, Palette.MONEY, () -> {
                fin.fundAsk = needs > 0 ? new MoneyDraft(needs, Kept.pressedIn(drawn)) : fin.fundAsk;   // the shortfall as drawn (REV-CUR1 delta 4, 4)
                go("Rules & cash");
            })));
        }

        /* ----- this security's orders: waiting, and on the book ----- */
        VBox waiting = Kept.scope("waiting", () -> waitingFor(g, key));
        if (waiting != null) card.getChildren().add(waiting);
        return card;
    }

    /** The price chips: fair value (the rule's ask; a bond's value, the rule's), the best bid, the best ask, the last trade, and a step of 1% of fair either way. */
    Node priceChips(Game g, String key, boolean bond) {
        Map<String, String> kinds = priceChoices(g, key);
        List<String> names = new ArrayList<>(kinds.keySet());
        String current = names.get(0);
        for (Map.Entry<String, String> e : kinds.entrySet()) if (e.getValue().equals(priceKind)) current = e.getKey();
        FlowPane chips = Settings.flowing(names.toArray(new String[0]), OWN.equals(priceKind) ? null : current, fin.narrow() ? PanelPieces.CARD_WIDE : RIGHT - 40, pick -> {
            priceKind = kinds.getOrDefault(pick, FAIR);
            steps = 0;
            review = false;
            redraw();
        });
        HBox own = Kept.row(6, stepper("−1%", 40, () -> { priceKind = OWN; steps--; review = false; redraw(); }),
                figure(OWN.equals(priceKind) ? signedPct(steps / 100.0) + " on fair" : "your own price",
                        Palette.SIZE_LABEL, OWN.equals(priceKind) ? Palette.TEXT_HEAD : Palette.TEXT_MUTED),
                stepper("+1%", 40, () -> { priceKind = OWN; steps++; review = false; redraw(); }));
        own.setAlignment(Pos.CENTER_LEFT);
        Label cap = Kept.label("PRICE");
        cap.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        return Kept.column(4, cap, chips, own);
    }

    /** The price chips' words and the kind each picks: fair value (the rule's ask; a bond's value, the rule's price both ways) first, then the best bid, the best ask and the last trade where the book has them. */
    static Map<String, String> priceChoices(Game g, String key) {
        int c = FundView.companyOf(key);
        boolean bond = c < 0;
        CorporateBond b = bond ? g.getBondMarket().bond(FundView.bondIdOf(key)) : null;
        double fair = c >= 0 ? g.getExchange().fair(c) : b != null ? g.getBondMarket().modelPrice(b, g.getMonth()) : Double.NaN;
        OrderBook book = c >= 0 ? g.getExchange().bookOf(c) : b != null ? g.getBondMarket().bookOf(b) : null;
        Map<String, String> kinds = new LinkedHashMap<>();
        kinds.put((bond ? "Value " : "Fair value ") + price(g, bond, fair) + (bond ? " (the rule's)" : " (the rule's ask)"), FAIR);
        if (book != null && book.bestBid() > 0) kinds.put("Best bid " + price(g, bond, book.bestBid()), BID);
        if (book != null && book.bestAsk() > 0) kinds.put("Best ask " + price(g, bond, book.bestAsk()), ASK);
        if (book != null && book.lastPrice() > 0) kinds.put("Last " + price(g, bond, book.lastPrice()), LAST);
        return kinds;
    }

    /** The ticket's figure in words, and the other unit it comes to: "D$1.0M" and "≈ 9.87 shares". */
    static String[] ticketFigure(Game g, Ticket t, boolean bond, boolean byAmount, double amount) {
        String fig = byAmount ? d(g, amount) : bond ? d(g, amount) + " of face" : shares(amount) + " shares";
        String other = t.quote() == null || !(amount > 0) ? null
                : byAmount ? "≈ " + (bond ? d(g, t.quote().units()) + " of face" : shares(t.quote().units()) + " shares")
                : "≈ " + d(g, t.quote().money());
        return new String[] {fig, other};
    }

    /** The action button's press: review, then place. */
    void press(Game g, String key, Ticket t) { press(g, key, t, g.moneyEpoch(), amount); }

    /** ...the ticket drawn in the money's `epoch` from the draft `sum`: placed only in it. */
    void press(Game g, String key, Ticket t, int epoch, MoneyDraft sum) {
        Press p = t.press();
        int in = Kept.pressedIn(epoch);   // the older of the draw and the press that let it go (Kept, THE PRESS; REV-CUR1 delta 5)
        if (p.look() == Look.CHOOSE) {
            // Nothing chosen: the first step of the amount.
            double first = byAmount || key.startsWith("B:") ? moneySteps(g, 0)[0] : 1;
            amount = new MoneyDraft(first, Math.min(in, g.moneyEpoch()));
            review = false;   // a new order is reviewed before it is placed (REV-CUR1 delta 4, 5)
            redraw();
            return;
        }
        if (p.look() != Look.GO || t.quote() == null) return;
        // A press drawn before a reform is refused whole: the reform took its order and its review with it (REV-CUR1 delta 4, 5).
        if (!g.inToday(in)) { redraw(); return; }   // a check, no gate passed: the order's own door counts (REV-CUR1 delta 8, 3)
        if (!review) { review = true; redraw(); return; }
        place(g, key, buy, t, sum.pressedIn(in));
        amount = MoneyDraft.NONE;
        review = false;
        redraw();
    }

    /** Places the ticket's order through Game's own calls - what the reviewed press does (the probe's path too): a buy of the quote's money, a sale of its units, at the ticket's price (0 is fair value). */
    static void place(Game g, String key, boolean buy, Ticket t, MoneyDraft sum) {
        if (t.quote() == null) return;
        // The ticket is in its draft's money: a buy goes to the model as a draft, a sale only while its draft is current (REV-CUR1 delta 4, 4).
        MoneyDraft money = new MoneyDraft(t.quote().money(), sum.epoch());
        if (!buy && !g.current(sum)) return;
        double limit = t.limit();
        int c = FundView.companyOf(key);
        if (c >= 0) {
            if (buy) g.fundBuyShares(sum.epoch(), c, money, limit);   // the limit is in the ticket's money too (REV-CUR1 delta 7, 8)
            else g.fundSellShares(sum.epoch(), c, t.quote().units(), limit);
        } else {
            int id = FundView.bondIdOf(key);
            if (buy) g.fundBuyBond(sum.epoch(), id, money, limit);
            else g.fundSellBond(sum.epoch(), id, t.quote().units(), limit);
        }
    }

    /** The player's orders for one security - or all, with `key` null: waiting for the step, each with Cancel, and on the book, filled so far. */
    VBox waitingFor(Game g, String key) {
        TreasuryFund f = g.getFund();
        VBox box = Kept.column(4);
        List<TreasuryFund.HandOrder> waiting = f.getHandOrders();
        // Kept (KP5): an order is a scope keyed by where it is and its place in its list, a head by its list.
        boolean any = false;
        for (int i = 0; i < waiting.size(); i++) {
            TreasuryFund.HandOrder o = waiting.get(i);
            String k = o.bond() ? FundLedger.bondKey(o.bondId()) : FundLedger.shareKey(Equity.COMPANIES[o.company()]);
            if (key != null && !FundView.sameLot(key, k)) continue;
            if (!any) { box.getChildren().add(Kept.scope("waitingHead", () -> captionLine("WAITING FOR THE NEXT STEP"))); any = true; }
            int at = i;
            box.getChildren().add(Kept.scope("waiting:" + i, () -> orderRow(orderWords(g, o, false), "Cancel", () -> {
                g.fundCancelOrder(Kept.gesture(), at);   // its gesture's money (Game.Gated)
                redraw();
            })));
        }
        boolean posted = false;
        int place = 0;
        for (TreasuryFund.HandOrder o : f.getPosted()) {
            String k = o.bond() ? FundLedger.bondKey(o.bondId()) : FundLedger.shareKey(Equity.COMPANIES[o.company()]);
            if (key != null && !FundView.sameLot(key, k)) continue;
            if (!posted) { box.getChildren().add(Kept.scope("postedHead", () -> captionLine("ON THE BOOK UNTIL THE NEXT STEP"))); posted = true; }
            box.getChildren().add(Kept.scope("posted:" + place++, () -> orderRow(orderWords(g, o, true), null, null)));
        }
        return any || posted ? box : null;
    }

    static Label captionLine(String text) {
        Label l = Kept.label(text);
        l.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_MUTED) + " -fx-padding: 6 0 0 0;");
        return l;
    }

    HBox orderRow(String words, String act, Runnable go) {
        Label w = words(words, Palette.SIZE_LABEL + 1, Palette.TEXT_BODY);
        HBox.setHgrow(w, Priority.ALWAYS);
        w.setMaxWidth(Double.MAX_VALUE);
        HBox row = Kept.row(8, w);
        if (act != null) row.getChildren().add(Kept.scope("act", () -> door(act, Palette.ACCENT, go)));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** An order of the player's, in words: "Buy D$4.0M of Construction at fair value", or posted, "...: 0 of 39.47 filled". */
    static String orderWords(Game g, TreasuryFund.HandOrder o, boolean posted) {
        String name = o.bond() ? securityName(g, FundLedger.bondKey(o.bondId())) : Equity.COMPANIES[o.company()];
        String size = o.buy() ? d(g, o.amount()) + " of " : o.bond() ? d(g, o.amount()) + " face of " : shares(o.amount()) + " shares of ";
        String at = o.limit() > 0 ? " at " + price(g, o.bond(), o.limit()) : o.bond() ? " at its value" : " at fair value";
        String words = (o.buy() ? "Buy " : "Sell ") + size + name + (posted ? " at " + price(g, o.bond(), o.price()) : at);
        if (posted) {
            words += ": " + (o.bond() ? d(g, o.filled()) : shares(o.filled())) + " of " + (o.bond() ? d(g, o.units()) : shares(o.units()))
                    + " filled" + (o.filled() > 0 ? " for " + d(g, o.spent()) : "");
        } else {
            words += " · placed " + month(o.month());
        }
        return words;
    }

    /* =====================================================================
       ACTIVITY - what has the fund done, and what was done to it?
       ===================================================================== */

    /** Activity's chips: every row, or one group of them (FundView.groupOf()). */
    static final String[] GROUPS = {"All", FundView.TRADES, FundView.INCOME, FundView.MONEY, FundView.EVENTS};

    /** The record of the fund (the old Activity page, UX22): YOUR ORDERS, the chips and the months and years as tables. The panel has the month as a waterfall (monthCard()) and the whole record laid wide. */
    void recordCards(VBox page) {
        Game g = ui.game;
        // Kept (KP5): each part of the page is a scope of its own; a month is a scope keyed by its date and a line by its month and
        // words, so a month that goes takes its own nodes with it.
        page.getChildren().add(Kept.scope("orders", () -> {
            VBox waiting = Kept.scope("waiting", () -> waitingFor(g, null));
            return card(caption("YOUR ORDERS", "Waiting for the next step - each can be cancelled until then - "
                            + "and on the book from the last step until the next, with what has filled so far."),
                    waiting != null ? waiting : Kept.scope("none", () -> line("None waiting and none on the book.")));
        }));
        page.getChildren().add(Kept.scope("head", () -> {
            HBox which = Settings.cells(GROUPS, group, pick -> { group = pick; activityMonths = ACTIVITY_MONTHS; redraw(); });
            return sectionHead("WHAT IT DID", "Every trade the rule and your orders made, what the fund was paid, "
                    + "what went in and out of it, and what happened to it, newest first. A month's trades by the rule in "
                    + "one market are one line, and so are a month's write-downs of one sector's bonds: open it for the lots. "
                    + "Before this build kept a record, the rescues and the fund's and the bank's decisions fill in, from the "
                    + "decision log.", which);
        }));
        FundView.ActivityRecord record = FundView.activityRecord(g, group, activityMonths);
        List<Act> recent = acts(g, record.recent(), null);
        FundView.ActivityTotals totals = FundView.activityTotals(record.recent());
        page.getChildren().add(Kept.scope("recent", () -> record.recent().isEmpty()
                ? card(Kept.scope("nothing", () -> line("Nothing in the last " + activityMonths + " months.")))
                : card(Kept.scope("table", () -> SheetTable.of(FinanceSheets.activity(g, recent, totals, "the last " + activityMonths + " months", open, this::fold, this::openSecurity))))));
        for (FundView.ActivityYear year : record.years()) {
            page.getChildren().add(Kept.scope("year:" + year.year(), () -> {
                String key = "fund:year:" + year.year();
                boolean expanded = open.contains(key);
                Label head = words((expanded ? "▾ " : "▸ ") + year.year() + " · " + year.months()
                        + (year.months() == 1 ? " month" : " months"), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, true);
                Kept.give(head.onMouseClickedProperty(), e -> { if (!open.remove(key)) open.add(key); redraw(); });
                Pnl net = pnl(sym(g), year.net(), Double.NaN);
                Label figure = words("Net realized + income " + net.text(), Palette.SIZE_LABEL, net.tone());
                Kept.tip(figure, "Realized gains and losses plus income in these recorded months, under the selected chip.", 150);
                HBox header = Kept.row(14, head, figure);
                header.setAlignment(Pos.CENTER_LEFT);
                VBox content = Kept.column(0, header);
                if (expanded) content.getChildren().add(Kept.scope("months", () -> SheetTable.of(FinanceSheets.activity(g, acts(g, year.lines(), null),
                        FundView.activityTotals(year.lines()), String.valueOf(year.year()), open, this::fold, this::openSecurity))));
                return card(content);
            }));
        }
        FundLedger ledger = g.getFund().getLedger();
        if (ledger.getDropped() > 0) {
            page.getChildren().add(Kept.scope("dropped", () -> muted("The record keeps its newest " + FundLedger.ACTIVITY_ROWS + " lines; "
                    + ledger.getDropped() + " older ones have gone.")));
        }
    }

    /** One line of the record: what, by whom, units, money, realized, and "›" to its security; a grouped line opens. `extra` is more style for the row (an inner line's deeper padding). */
    HBox actRow(Game g, Act a, boolean dated, String extra) {
        // Kept (KP5, KP2b): a grouped line is made with its caret and its hand, once, not made plain and then given them.
        boolean opens = !a.inside().isEmpty();
        String k = a.fold();
        Label what = words((opens ? (open.contains(k) ? "▾ " : "▸ ") : "") + a.what(), Palette.SIZE_LABEL + 1, Palette.TEXT_BODY, opens);
        HBox.setHgrow(what, Priority.ALWAYS);
        what.setMaxWidth(Double.MAX_VALUE);
        if (opens) Kept.give(what.onMouseClickedProperty(), e -> { if (!open.remove(k)) open.add(k); redraw(); });
        Label by = words(a.by(), Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
        by.setMinWidth(80);
        by.setPrefWidth(80);
        HBox row = Kept.row(8, what, by, figureCell(a.units(), Palette.TEXT_LABEL, null, 110),
                figureCell(a.money(), null, null, 110),
                figureCell(a.realized() == null ? "" : a.realized().text(), a.realized() == null ? null : a.realized().tone(), null, 150));
        if (a.key() != null) {
            row.getChildren().add(Kept.scope("arrow", () -> {
                Label arrow = Kept.label("›");
                arrow.setStyle(Palette.strong(Palette.SIZE_HEADING + 2, Palette.ACCENT) + " -fx-cursor: hand;");
                arrow.setMinWidth(16);
                String key = a.key();
                Kept.give(arrow.onMouseClickedProperty(), e -> openSecurity(key));
                return arrow;
            }));
        } else {
            row.getChildren().add(Kept.scope("space", () -> spacer(16)));
        }
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 2 6 2 6; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;" + extra);
        return row;
    }

    /* =====================================================================
       ITS RULES, DOCKED (UX22) - how does it run, and how do I move money?
       (Rules & cash until UX22. THE WITHDRAWAL, with its second rule What it
       earns, THE YEARLY SHARE, PAY IN, DRAW OUT and THE RESCUE BOOK stand in
       one card: docked beside the panel over the map, or in the wide page's
       own column. What the four cards of Rules & cash have besides - TO THE
       TREASURY, THE RULE, the yearly share's facts, YOUR ORDERS - stands under
       the page. THE WITHDRAWAL is 0.7.48's dial - Jerus: "the city fund, you
       should be able to click how much to withdraw automatically, even 0 or
       10% a month".)
       ===================================================================== */

    /** The key the fund's rules are docked under (PageDock), and the fund's other docked cards' if any come. */
    static final String DOCK = "finances-fund";

    /** The withdrawal's two rules as its switch names them, in TreasuryFund.WithdrawalRule's order. */
    static final String[] RULE_NAMES = {"A share of its worth", "What it earns"};

    /** The key in a line's properties that says it is what the rule owes, for the bench to find it: "due" for next month's transfer, "earned" for the income behind it. */
    static final String OWES = "fund.owes";

    /** The rule a switch's name picks. */
    static TreasuryFund.WithdrawalRule ruleNamed(String name) {
        return RULE_NAMES[1].equals(name) ? TreasuryFund.WithdrawalRule.WHAT_IT_EARNS : TreasuryFund.WithdrawalRule.SHARE_OF_WORTH;
    }

    /** The rule's name for its switch. */
    static String nameOf(TreasuryFund.WithdrawalRule rule) {
        return RULE_NAMES[rule == TreasuryFund.WithdrawalRule.WHAT_IT_EARNS ? 1 : 0];
    }

    /** The rules' sentence under What it earns: what it pays, and when. */
    static final String EARNS_WORDS = "The month's dividends, coupons and interest on the bank's loans it holds, paid the month after: the fund never draws down.";

    /**
     * The fund's rules in the dock's card shape: the withdrawal - its switch of the two rules, what the rule owes the treasury
     * next month, and under A share of its worth the steps dial as it was (withdrawalCard()) - then the yearly share, PAY IN,
     * DRAW OUT and the rescue book. `docked` gives it the dock's shadow; the wide page's own column draws it undocked.
     */
    VBox rulesCard(Game g, boolean docked) {
        TreasuryFund fund = g.getFund();
        boolean earns = fund.paysWhatItEarns();
        double width = PageDock.WIDTH - 72;
        List<Node> body = new ArrayList<>();
        // Kept (KP5): each part of the card is a scope of its own; the steps dial is drawn only under A share of its worth.
        body.add(Kept.scope("rule", () -> {
            Label what = strongWords("THE WITHDRAWAL", Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
            HBox head = Kept.row(8, what, Kept.scope("info", () -> infoButton(withdrawalInfo(), true)));
            head.setAlignment(Pos.CENTER_LEFT);
            HBox pick = Settings.cells(RULE_NAMES, nameOf(g.getFundWithdrawalRule()), name -> {
                g.setFundWithdrawalRule(ruleNamed(name));
                redraw();
            });
            return Kept.column(6, head, pick);
        }));
        body.add(Kept.scope("owes", () -> {
            VBox rows = Kept.column(3);
            HBox due = PanelPieces.line("Owed to the treasury next month", d(g, g.fundTransferDue()), null, true);
            due.getProperties().put(OWES, "due");
            rows.getChildren().add(due);
            if (earns) {
                rows.getChildren().add(Kept.scope("earned", () -> {
                    HBox income = PanelPieces.line("...the month's dividends, coupons and loan interest", d(g, fund.earnedOwed()), null, false);
                    income.getProperties().put(OWES, "earned");
                    return income;
                }));
                rows.getChildren().add(Kept.scope("says", () -> muted(EARNS_WORDS)));
            }
            return rows;
        }));
        if (!earns) body.add(Kept.scope("withdrawal", () -> withdrawalCard(g, width, true)));
        body.add(Kept.scope("yearly", () -> {
            Label share = figure(String.format("%.0f%%", fund.getDial() * 100), Palette.SIZE_LEAD, fund.getDial() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_SPENT);
            double surplus = g.surplusThisYearSoFar();
            Label so = words("this year so far " + signed(g, surplus), Palette.SIZE_LABEL, surplus < 0 ? Palette.WARN : Palette.TEXT_MUTED);
            return Kept.column(6, sectionHead("THE YEARLY SHARE", dialInfo(), share), dialSteps(g), so);
        }));
        body.add(Kept.scope("move", () -> {
            Label held = words("the treasury " + d(g, g.getCash()) + " · its cash " + d(g, fund.getCash()), Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
            VBox move = Kept.column(6, sectionHead("PAY IN, DRAW OUT", moveInfo(g), held));
            move.getChildren().addAll(moveRows(g));
            return move;
        }));
        double stake = g.cityStakeInBank();
        if (g.fundRescueValue() > 0 || stake > 0) {
            body.add(Kept.scope("rescue", () -> {
                VBox named = Kept.column(1, words("The rescue book", Palette.SIZE_BODY, Palette.TEXT_HEAD),
                        words("the bank's shares, taken in a resolution · " + pct1(stake) + " of the bank · outside the cap", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                HBox.setHgrow(named, Priority.ALWAYS);
                HBox row = Kept.row(10, iconSquare(Icons.LIFEBUOY, Palette.ACCENT, 28, 14), named,
                        figure(d(g, g.fundRescueValue()), Palette.SIZE_BODY, Palette.TEXT_HEAD));
                row.setAlignment(Pos.CENTER_LEFT);
                return row;
            }));
        }
        return PanelPieces.dockCard(Icons.SLIDERS, Palette.MONEY, "ITS RULES", null, docked, body.toArray(new Node[0]));
    }

    /**
     * What stands under the page after the rules (UX22): the cards of Rules & cash the docked card has no room for. In the
     * panel the orders that wait (the rest of them are the wide page's, and a line says so) and the yearly share's facts; wide,
     * the three cards of the old page, TO THE TREASURY, THE RESCUE BOOK and THE RULE.
     */
    void rulesDetails(VBox page, boolean narrow) {
        Game g = ui.game;
        if (narrow) {
            VBox waiting = Kept.scope("waiting", () -> waitingFor(g, null));
            if (waiting != null) page.getChildren().add(Kept.scope("orders", () -> card(caption("YOUR ORDERS", null), waiting)));
            page.getChildren().add(Kept.scope("dial", () -> dialCard(g)));
            return;
        }
        page.getChildren().add(Kept.scope("three", () -> {
            GridPane three = equalColumns(3, TILE_GAP);
            VBox transfer = Kept.scope("transfer", () -> transferCard(g)), rescue = Kept.scope("rescue", () -> rescueBookCard(g)), rule = Kept.scope("rule", () -> ruleCard(g));
            for (VBox c : List.of(transfer, rescue, rule)) GridPane.setFillHeight(c, true);
            three.add(transfer, 0, 0);
            three.add(rescue, 1, 0);
            three.add(rule, 2, 0);
            return three;
        }));
        page.getChildren().add(Kept.scope("dial", () -> dialCard(g)));
    }

    /** The yearly share's (i). */
    static String dialInfo() {
        return String.format("Once a year, when December closes, the fund takes this share of the year's surplus - "
                + "before the rollover nets it, and the surplus is used once between them. A year in deficit saves "
                + "nothing. Past 100%% the rest comes from the treasury's cash, never taking it under a month of its "
                + "spending. Up to %.0f%%.", TreasuryFund.MAX_DIAL * 100);
    }

    /**
     * THE YEARLY SHARE, in full: what it reads against (UX22: its share and its steps are in the docked rules, rulesCard(); the
     * card is what is left of the old THE YEARLY SHARE under them). ("THE DIAL" until UX11: the dial is the policy rate, and one thing has the name.)
     */
    VBox dialCard(Game g) {
        return card(caption("THE YEARLY SHARE, IN FULL", dialInfo()),
                line("Once a year, in December, the fund takes this share of the year's surplus."),
                dialFacts(g));
    }

    /** The yearly share's four steps, as chips (UX22: the card's, and the docked rules' too). */
    FlowPane dialSteps(Game g) {
        TreasuryFund fund = g.getFund();
        FlowPane steps = Kept.flow(6, 6);
        // Kept (KP5): a step is a scope keyed by its words.
        for (double step : new double[] {-.5, -.1, .1, .5}) {
            steps.getChildren().add(Kept.scope("step:" + step, () -> stepChip(String.format("%+.0f points", step * 100), () -> {
                g.setFundDial(Math.max(0, Math.min(TreasuryFund.MAX_DIAL, fund.getDial() + step)));
                redraw();
            }, step < 0)));
        }
        return steps;
    }

    /** What the yearly share reads against, under its steps: the foreign debt's move left out, what the rollover keeps, the floor, the last pay-in and what it has been paid. */
    VBox dialFacts(Game g) {
        TreasuryFund fund = g.getFund();
        VBox card = Kept.column(8);
        // CD7: the surplus above leaves out the D$'s move on the foreign debt (it moved no cash), so the budget's own surplus can differ from it by that.
        double exchange = g.debtExchangeThisYearSoFar();
        if (Money.something(exchange)) {
            card.getChildren().add(Kept.scope("exchange", () -> muted("the " + Money.ours() + "'s move on the foreign debt, " + signed(g, exchange) + ", left out: it moved no cash")));
        }
        card.getChildren().add(cardLine("...kept for the fund from the rollover", d(g, g.fundReservation()), null));
        card.getChildren().add(cardLine("A month of the treasury's spending, the floor", d(g, g.monthOfSpending()), null));
        card.getChildren().add(cardLine("The last pay-in", fund.getLastPayInMonth() >= 0
                ? CityCalendar.formatShort(fund.getLastPayInMonth()) : "never", null));
        card.getChildren().add(Kept.scope("fund:life", () -> details("fund:life", "what it has been paid", open, this::redraw, () -> FinancesScreen.column(
                statementLine("The last pay-in", fund.getLastPayInMonth() >= 0
                        ? String.format("%s: %s from the surplus, %s from cash", CityCalendar.format(fund.getLastPayInMonth()),
                                d(g, fund.getLastPayInFromSurplus()), d(g, fund.getLastPayInFromCash())) : "never"),
                statementLine("Paid in by the yearly share, over its life", d(g, fund.getPaidInFromSurplus()) + " from the surplus · "
                        + d(g, fund.getPaidInFromCash()) + " from cash"),
                statementLine("...and by hand, in and out", d(g, fund.getHandPaidIn()) + " in  ·  "
                        + d(g, fund.getHandDrawnOut()) + " out")))));
        return card;
    }

    /* ----- THE WITHDRAWAL (0.7.48, C2) ----- */

    /** The withdrawal's ladder: the card runs the page's width, the dial at the left and what it would do beside it. */
    static final double WITHDRAWAL_LADDER = 520;

    /** The withdrawal's (i). */
    static String withdrawalInfo() {
        return String.format("What the fund pays the budget every month, as a share of everything it holds - its cash and "
                + "both books at their marks - as the revenue line \"Transfer from the fund\". A step is %s a month, a "
                + "twelfth of the %.0f%% a year Norway's fiscal rule takes, which is the default: about what the fund is "
                + "expected to earn, so it keeps its worth. At nothing it pays nothing and keeps all it earns. At or under the "
                + "default it pays from its cash only, and what the cash cannot cover is not paid. Over it the withdrawal spends the "
                + "fund: what its cash cannot cover is sold from its market book at the step, shares and bonds pro rata - "
                + "the shares at the desk's bid, the bonds at their value; never the rescue book - and paid at the next "
                + "month's top, and the rule buys nothing "
                + "meanwhile; what the sale does not raise is not paid. Up to %s a month.",
                pct2(TreasuryFund.WITHDRAWAL_STEP), TreasuryFund.TRANSFER_RATE * 100,
                pct2(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP));
    }

    /** The withdrawal's caveat, under what it would do. */
    static final String WITHDRAWAL_CAVEAT = "next month's on the fund as it stands - its prices and what the book takes will move it";
    /** ...and the sentence behind it, its (i). */
    static final String WITHDRAWAL_CAVEAT_INFO = "Next month's withdrawal is struck on what the fund is worth at the top of "
            + "next month; this reads it on the fund as it stands. Its prices move by then, its dividends, coupons and lending fees come "
            + "in, and a sale fills only as far as somebody bids for it - what it cannot sell is not paid.";

    /**
     * The withdrawal's status line (pure: the probe reads it): nothing at 0,
     * Norway's rule at the default, and otherwise the year it makes - twelve
     * times the rate, the rule's own arithmetic - and how soon, earning
     * nothing, it would halve: ln 0.5 / ln(1 - the rate) months.
     */
    static String withdrawalWords(double rate) {
        int steps = TreasuryFund.stepsFor(rate);
        if (steps <= 0) return "nothing to the treasury: it keeps all it earns";
        double share = steps * TreasuryFund.WITHDRAWAL_STEP;
        String year = String.format("%.0f%% a year", share * TreasuryFund.YEAR_MONTHS * 100);
        if (steps == TreasuryFund.DEFAULT_WITHDRAWAL_STEPS) return year + " - Norway's rule: what it is expected to earn";
        double months = Math.log(.5) / Math.log(1 - share);
        String halve = months < 2 * TreasuryFund.YEAR_MONTHS ? String.format("%.1f months", months)
                : String.format("%.1f years", months / TreasuryFund.YEAR_MONTHS);
        return year + " (12 × the rate) · earning nothing it would halve in " + halve
                + (steps > TreasuryFund.DEFAULT_WITHDRAWAL_STEPS ? " · past its cash it sells to pay" : "");
    }

    /** The withdrawal in a few words, as the page's head reads it: "0.25% of its worth a month". */
    static String withdrawalShare(double rate) {
        return rate > 0 ? pct2(rate) + " of its worth a month" : "the withdrawal at nothing";
    }

    /**
     * What the withdrawal would do at any value of its thumb (pure: the
     * probe reads them), each PolicyPreview.fundWithdrawalAt() against the
     * dial in force: next month's to the treasury, what its cash pays of it,
     * the rest - sold from its market book over the default, not paid at or
     * under it - and what it would be worth in a year earning nothing. Money
     * colours only: a fund spent and a fund kept are both a policy.
     */
    static java.util.function.DoubleFunction<List<Pieces.Effect>> withdrawalEffects(Game g) {
        PolicyPreview.Withdrawal now = PolicyPreview.fundWithdrawalAt(g, g.getFundWithdrawal());
        java.util.function.DoubleFunction<String> money = v -> d(g, v), move = v -> signed(g, v);
        return v -> {
            PolicyPreview.Withdrawal then = PolicyPreview.fundWithdrawalAt(g, v);
            boolean sells = TreasuryFund.stepsFor(v) > TreasuryFund.DEFAULT_WITHDRAWAL_STEPS;
            return List.of(
                    Pieces.Effect.of("To the treasury next month", g.fundTransferDue(), then.due(), money).delta(move),
                    Pieces.Effect.of("...from its cash", now.fromCash(), then.fromCash(), money).delta(move),
                    sells ? Pieces.Effect.of("...sold from its market book", now.toSell(), then.toSell(), money).delta(move)
                            : Pieces.Effect.of("...not paid, for want of cash", now.unpaid(), then.unpaid(), money).delta(move),
                    Pieces.Effect.of("Worth in a year, earning nothing", now.yearOn(), then.yearOn(), money).delta(move));
        };
    }

    /** THE WITHDRAWAL (0.7.48, C2): the dial on a Levers card, as the fare's on Infrastructure - its reading, its status, the ladder, what it would do, and its Apply once staged. */
    VBox withdrawalCard(Game g, double ladderWidth, boolean stacked) {
        double rate = g.getFundWithdrawal();
        double want = ui.policyScreen.staged("fundWithdrawal", rate);
        Ladder ladder = ui.policyScreen.ownLadder("fundWithdrawal", rate,
                Ladder.dimensionless(0, TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP, TreasuryFund.WITHDRAWAL_STEP),
                v -> pct2(v) + " a month");
        return Levers.dialCard(new Levers.DialCard(Icons.SAFE, Palette.MONEY, "THE WITHDRAWAL", withdrawalInfo(),
                        pct2(rate) + " a month", withdrawalWords(rate), null, ladder, want, withdrawalEffects(g),
                        WITHDRAWAL_CAVEAT, WITHDRAWAL_CAVEAT_INFO,
                        ui.policyScreen.applyFoot("fundWithdrawal", want <= 0 ? "Withdraw nothing"
                                : "Withdraw " + pct2(want) + " a month", () -> g.setFundWithdrawal(want))),
                ladderWidth, stacked);
    }

    /** The transfer's (i): the withdrawal dial in force, read. */
    static String transferInfo(TreasuryFund fund) {
        return String.format("The withdrawal's share of everything the fund holds, every month - %s a month now, %.0f%% a "
                + "year - as the budget's revenue line \"Transfer from the fund\". At or under Norway's rule, %.0f%% a year "
                + "and the default, it is paid from the fund's cash only, and what the cash cannot cover is not paid; over "
                + "it, what the cash cannot cover is sold from its market book and paid the month after. Cash past "
                + "the room the rule's caps leave is withdrawn at the larger of that share and %s a month; at "
                + "a withdrawal of 0 nothing is. THE WITHDRAWAL sets it.", pct2(fund.getWithdrawal()),
                fund.getWithdrawal() * TreasuryFund.YEAR_MONTHS * 100, TreasuryFund.TRANSFER_RATE * 100,
                nth(TreasuryFund.IDLE_TRANSFER_SHARE));
    }

    /** TO THE TREASURY: last month's, paid and not, this year's, next month's, and what came in. */
    VBox transferCard(Game g) {
        TreasuryFund fund = g.getFund();
        VBox card = card(caption("TO THE TREASURY", transferInfo(fund)));
        card.getChildren().add(cardLine("Last month's, on what it was worth", d(g, fund.getTransferDue()), null));
        // The part of it taken from cash the rule cannot invest (RB1): shown only when there was one, as the card says only sometimes.
        if (fund.getTransferFromIdle() > 0) {
            card.getChildren().add(Kept.scope("fromIdle", () -> cardLine("...of it from cash its rule cannot invest", d(g, fund.getTransferFromIdle()), null)));
        }
        card.getChildren().add(cardLine("...paid from its cash", d(g, fund.getTransferPaid()), null));
        // Over the default the short is what the step sells for, paid at the next top (0.7.48): its own words, no warning.
        // Kept (KP5): what the card says only sometimes is a scope of its own.
        if (fund.getToRaise() > 0) {
            card.getChildren().add(Kept.scope("toRaise", () -> cardLine("...sold for, to pay next month", d(g, fund.getToRaise()), null)));
        } else {
            card.getChildren().add(Kept.scope("short", () -> cardLine("...not paid, for want of cash", d(g, fund.getTransferShort()),
                    fund.getTransferShort() > 0 ? Palette.WARN : Palette.TEXT_SPENT)));
        }
        if (fund.getTransferPaidLate() > 0) {
            card.getChildren().add(Kept.scope("late", () -> cardLine("...and the month before's, paid from what it sold", d(g, fund.getTransferPaidLate()), null)));
        }
        // ...and the year's short without what the step is selling for, the line above's, which the next month
        // pays: "not paid" was counting it (0.7.102, Jerus's B - the fund summary neutral while the dial sells).
        double notPaidThisYear = Math.max(0, fund.getTransferShortThisYear() - Math.max(0, fund.getToRaise()));
        card.getChildren().add(cardLine("This year so far", d(g, fund.getTransfersThisYear())
                + (notPaidThisYear > 0 ? " · " + d(g, notPaidThisYear) + " not paid" : ""), null));
        card.getChildren().add(cardLine("Next month's, on what it is worth now", d(g, g.fundTransferDue()), null));
        if (g.fundTransferFromIdleDue() > 0) {
            card.getChildren().add(Kept.scope("fromIdleNext", () -> cardLine("...of it from cash its rule cannot invest",
                    d(g, g.fundTransferFromIdleDue()), null)));
        }
        card.getChildren().add(caption("WHAT CAME IN LAST MONTH", null));
        card.getChildren().add(cardLine("Dividends", d(g, fund.getMonthDividends()), null));
        card.getChildren().add(cardLine("Coupons", d(g, fund.getMonthCoupons()), null));
        // The fee the world paid for the shares it lent a short (LF1): shown only in a month it was paid, as the card says only sometimes.
        if (fund.getMonthLendingFees() > 0) {
            card.getChildren().add(Kept.scope("lendingFee", () -> cardLine("Lending fees", d(g, fund.getMonthLendingFees()), null)));
        }
        card.getChildren().add(cardLine("Bonds repaid", d(g, fund.getMonthPrincipal()), null));
        card.getChildren().add(cardLine("Bought and sold", d(g, fund.getMonthBought()) + " bought · "
                + d(g, fund.getMonthSold()) + " sold", null));
        return card;
    }

    /** The rescue book's (i). */
    static final String RESCUE_BOOK_INFO = "What the city holds from rescuing its bank: the shares it took when it "
            + "resolved it, which the rule never sells, and the preferred and warrants it bought when the bank was "
            + "under its minimum. By hand, any of it the exchange trades may be sold.";

    /** THE RESCUE BOOK: the city's stake in its bank as a ring, the book's lines, and the preferred's terms (0.7.39). */
    VBox rescueBookCard(Game g) {
        Bank bank = g.getBank();
        double stake = g.cityStakeInBank();
        HBox ring = Kept.row(10, ring(stake, Palette.MONEY, 56, 6, FinancesScreen.pc(stake), 11),
                words("the city's stake in its bank", Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        ring.setAlignment(Pos.CENTER_LEFT);
        VBox card = card(caption("THE RESCUE BOOK", RESCUE_BOOK_INFO), ring,
                cardLine("Shares it took in a resolution, or from its warrants", d(g, g.fundRescueSharesValue()), null),
                cardLine("The bank's preferred, at par", d(g, g.fundPreferredValue()), null),
                cardLine("...its dividends owed and unpaid", d(g, bank.getPreferredArrears()),
                        bank.getPreferredArrears() > 0 ? Palette.WARN : null),
                cardLine("The warrants on its shares", d(g, g.fundWarrantsValue()), null));
        for (String t : rescueTerms(g)) card.getChildren().add(Kept.scope("term:" + t, () -> muted(t)));
        return card;
    }

    /** The preferred's terms and its warrants', a line each (0.7.39). */
    static List<String> rescueTerms(Game g) {
        List<String> out = new ArrayList<>();
        int now = g.getMonth();
        for (Bank.Preferred p : g.getBank().getPreferred()) {
            if (p.par() > 0) {
                out.add(String.format("%s at par, bought %s: %.0f%% a year now, redeemed at its third anniversary, %s",
                        d(g, p.par()), month(p.issued()), p.rate(now) * 100, month(p.issued() + Bank.PREFERRED_REDEEM_MONTHS)));
            }
            if (p.warrantsOut()) {
                out.add(String.format("Warrants on %s shares at %s, expiring %s", shares(p.warrantShares()),
                        price(g, false, p.strike()), month(p.warrantsExpire())));
            }
        }
        return out;
    }

    /** Money steps shared by the fund's transfers, securities and loan orders. */
    private static double[] moneySteps(Game g, double value) {
        return MagnitudeSteps.money(value, MONEY_STEP, g.getDenomination());
    }

    /** What the fund can transfer, and the smallest step in the city's current money. */
    private static String moveInfo(Game g) {
        return "Transfers between the treasury and its fund leave revenue, spending and the budget surplus unchanged. "
                + "The treasury journal records each transfer. The treasury can pay in available cash. "
                + "You can draw out the fund's free cash. Sell holdings or cancel orders to free up more cash. "
                + "The steps follow the amount's leading digit and its tenth. The smallest step is " + d(g, moneySteps(g, 0)[0]) + ".";
    }

    /** PAY IN, DRAW OUT: the amount and its steps (FinancesScreen.fundAsk), and the two moves. */
    VBox moveCard(Game g) {
        TreasuryFund fund = g.getFund();
        VBox card = card(caption("PAY IN, DRAW OUT", moveInfo(g)),
                cardLine("The treasury holds", d(g, g.getCash()), null),
                cardLine("The fund's cash", d(g, fund.getCash()), null),
                cardLine("...of it free, not held for your orders", d(g, g.fundCashFree()), null));
        card.getChildren().addAll(moveRows(g));
        return card;
    }

    /** What PAY IN, DRAW OUT asks and does: the amount, its steps and the two buttons (UX22: the card's, and the docked rules' too). */
    List<Node> moveRows(Game g) {
        int drawn = g.moneyEpoch();   // the steps are this draw's money (REV-CUR1 delta 4)
        List<Node> rows = new ArrayList<>();
        rows.add(figure(fin.fundAsk.amount() <= 0 ? "nothing asked for yet" : d(g, fin.fundAsk.amount()),
                Palette.SIZE_TITLE, fin.fundAsk.amount() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_SPENT));
        FlowPane up = Kept.flow(6, 6), down = Kept.flow(6, 6);
        // Kept (KP5): a step is a scope keyed by its words in its row.
        for (double step : moneySteps(g, fin.fundAsk.amount())) {
            up.getChildren().add(Kept.scope("up:" + step, () -> stepChip("+" + d(g, step), () -> { fin.fundAsk = fin.fundAsk.plus(step, Kept.pressedIn(drawn)); redraw(); }, false)));
            down.getChildren().add(Kept.scope("down:" + step, () -> stepChip("−" + d(g, step), () -> { fin.fundAsk = fin.fundAsk.less(step, Kept.pressedIn(drawn)); redraw(); }, false)));
        }
        down.getChildren().add(Kept.scope("down:clear", () -> stepChip("clear", () -> { fin.fundAsk = MoneyDraft.NONE; redraw(); }, true)));
        rows.add(up);
        rows.add(down);
        Press in = payInPress(g, fin.fundAsk.amount()), out = drawOutPress(g, fin.fundAsk.amount());
        // Each press is this draw's money: a reform under it refuses it (REV-CUR1 delta 3, A), and so does one pressed before a reform;
        // each moves the sum it was drawn with, never the draft as it stands later (delta 5).
        int epoch = g.moneyEpoch();
        MoneyDraft ask = fin.fundAsk;
        ActionButton payIn = actionButton(Icons.COIN, Palette.MONEY, ACTION_TALL, in, () -> {
            int p = Kept.pressedIn(epoch);
            if (in.look() == Look.GO) { g.fundPayIn(ask.pressedIn(p)); redraw(); }
        });
        ActionButton drawOut = actionButton(Icons.COIN, Palette.MONEY, ACTION_TALL, out, () -> {
            int p = Kept.pressedIn(epoch);
            if (out.look() == Look.GO) { g.fundDrawOut(ask.with(Math.min(ask.amount(), g.fundCashFree())).pressedIn(p)); redraw(); }
        });
        payIn.setMaxWidth(Double.MAX_VALUE);
        drawOut.setMaxWidth(Double.MAX_VALUE);
        rows.add(payIn);
        rows.add(drawOut);
        return rows;
    }

    /** PAY IN's press: choose, nothing in the treasury, or what it would move. */
    static Press payInPress(Game g, double ask) {
        return !(ask > 0) ? new Press(Look.CHOOSE, "Pay in · choose how much", null)
                : !(g.getCash() > 0) ? new Press(Look.HELD, "The treasury holds nothing to pay in", null)
                : new Press(Look.GO, "Pay in " + d(g, Math.min(ask, g.getCash())), "from the treasury's cash");
    }

    /** DRAW OUT's press: only the fund's free cash - not what the player's buys hold - can be drawn. */
    static Press drawOutPress(Game g, double ask) {
        return !(ask > 0) ? new Press(Look.CHOOSE, "Draw out · choose how much", null)
                : !(g.fundCashFree() > 0) ? new Press(Look.HELD, "No free cash to draw", "sell first, or cancel an order")
                : new Press(Look.GO, "Draw out " + d(g, Math.min(ask, g.fundCashFree())), "into the treasury");
    }

    /** THE RULE's sentence on the cap. */
    static String capRule() {
        return String.format("It holds no more than %s of any company on its market book, counting its bid and your "
                        + "orders as if they filled, its own bid making way for yours; past it - a company's buyback can "
                        + "lift it there - it asks the excess back %s a month at fair value, from the next "
                        + "step, ahead of the companies' buybacks. The rescue book is outside the cap. Each month it bids "
                        + "for its aim - a share at the desk's ask, fair value plus %s, a bond at its value - and takes "
                        + "only what is asked at or under it; what does not fit waits as cash, and cash past what its caps "
                        + "leave room for - %s of each company, and the bonds in issue - goes to the budget, %s a month.",
                pct1(TreasuryFund.OWNERSHIP_LIMIT).replace(".0", ""), nth(TreasuryFund.LIMIT_SALE_SHARE),
                pct1(TreasuryFund.RULE_PREMIUM).replace(".0", ""), pct1(TreasuryFund.OWNERSHIP_LIMIT).replace(".0", ""),
                nth(TreasuryFund.IDLE_TRANSFER_SHARE));
    }

    /** THE RULE: the shares against the aim, the cap in words, and the treasury's rescue setting. */
    VBox ruleCard(Game g) {
        VBox card = card(caption("THE RULE", holdsInfo()));
        card.getChildren().add(cardLine("Shares, of its market book and cash", pct1(g.fundEquityShare())
                + " · the aim " + pct1(TreasuryFund.EQUITY_WEIGHT), null));
        card.getChildren().add(segmentBar(List.of(seg(g.fundEquityShare(), Palette.BUSINESS, "shares "
                        + pct1(g.fundEquityShare()))), 1,
                List.of(new Tick(TreasuryFund.EQUITY_WEIGHT, Palette.TEXT_HEAD, 3, "aim " + pct1(TreasuryFund.EQUITY_WEIGHT), null),
                        new Tick(TreasuryFund.REBALANCE_OVER, Palette.TEXT_MUTED, 2, null, null),
                        new Tick(TreasuryFund.EQUITY_WEIGHT - TreasuryFund.REBALANCE_UNDER, Palette.TEXT_MUTED, 2, null, null)),
                0, 10));
        card.getChildren().add(line(capRule()));
        card.getChildren().add(fin.settingsPointer());
        return card;
    }

    /* =====================================================================
       THE BANK'S LOANS (LP4) - what does the bank sell, what does the fund take of it, and what will it order?
       (The card stands in the panel after the month's, laid wide after what the fund holds, and on the loans' own page under the
       position, where the other securities have their ticket. Its words are pure statics, as the WORDS section's are, so that
       FinancesPanelCheck reads them without a node.)
       ===================================================================== */

    /** The kind of loans the order is for, and its amount: kept across the clock's redraws as the order ticket's fields are. */
    LoanPackage.Kind loansKind = LoanPackage.Kind.INSURED;
    MoneyDraft loansAmount = MoneyDraft.NONE;

    /** THE BANK'S LOANS' caption (LP4): KeptBench knows the card by it. */
    static final String LOANS_TITLE = "THE BANK'S LOANS";

    /** THE BANK'S LOANS' (i). */
    static final String LOANS_INFO = "Each month the bank sells part of the loans it has just made - insured mortgages, uninsured mortgages "
            + "and card balances - at a price per 100 of balance that follows what they will earn and what the buyers expect them to lose. "
            + "The fund's rule buys insured mortgages only, within " + FinancesScreen.pc(LoanPackage.FUND_SHARE) + " of its worth, what it holds "
            + "of every kind counted against that; it never buys uninsured mortgages or card balances. Your order names a kind and an amount, "
            + "and joins next month's sale of that kind ahead of the rule, at the fund's price: what the loans are worth at the city's own "
            + "rates. The fund buys, by rule or by order, only where that price is at par or better, or under par when the bank is short of "
            + "capital; where the city's rates stand above the world's, its price is the lower, and investors abroad may take loans the fund "
            + "will not. Your order is held to the fund's cash, not to the rule's room: it can take the fund past "
            + FinancesScreen.pc(LoanPackage.FUND_SHARE) + " of its worth in loans, as the fund's owner may, and what you buy of insured "
            + "mortgages counts against the room, so the rule buys none while the fund is past its share. "
            + "The cash is held from the moment you place the order; what the sale does not take is dropped, and its cash is the rule's again. "
            + "Investors abroad take what the fund does not: the bank sells as much either way.";

    /** A kind's name on its row. */
    static String loansName(LoanPackage.Kind kind) {
        return switch (kind) {
            case INSURED -> "Insured mortgages";
            case UNINSURED -> "Uninsured mortgages";
            case CARDS -> "Card balances";
        };
    }

    /** ...in a sentence, as the order button names it. */
    static String loansWords(LoanPackage.Kind kind) { return loansName(kind).toLowerCase(Locale.ROOT); }

    /** ...short, as the ticket's switch names it. */
    static String loansShort(LoanPackage.Kind kind) {
        return switch (kind) {
            case INSURED -> "Insured";
            case UNINSURED -> "Uninsured";
            case CARDS -> "Cards";
        };
    }

    /** The rule's room, named. */
    static String loansRoomTitle() { return "Room under its rule for insured loans"; }

    /** ...and what it is: the rule's share of the fund's worth, less what the fund holds (each row shows its own kind's holding). */
    static String loansRoomNote(Game g, FundView.PackageDesk desk) {
        return FinancesScreen.pc(desk.ruleShare()) + " of its worth, " + d(g, desk.worth()) + ", less the loans it holds";
    }

    /** What the card says with no room: the rule buys no insured loans now, because the fund is worth nothing or holds its share already. */
    static String loansNoRoom(FundView.PackageDesk desk) {
        if (!(desk.worth() > 0))
            return "No room under its rule for insured loans: it buys within " + FinancesScreen.pc(desk.ruleShare())
                    + " of the fund's worth, and the fund is worth nothing yet";
        return "No room under its rule for insured loans: it holds " + FinancesScreen.pc(desk.ruleShare())
                + " of its worth or more in loans, so the rule buys none now";
    }

    /** LP4 (REV-LP4): the order is the owner's, held to the fund's cash alone, so it can take the fund past the share the rule keeps to. */
    static String loansPastTheRule(FundView.PackageDesk desk) {
        return "Your order is held to the fund's free cash, not to the rule's room: it can take the fund past " + FinancesScreen.pc(desk.ruleShare())
                + " of its worth in loans, and the rule buys none while it is past";
    }

    /** What the fund holds of a kind, at par. */
    static String loansHeld(Game g, FundView.PackageKind k) { return d(g, k.held()) + " held"; }

    /** The month's sale of a kind: what the bank offered, what the fund took at what price per 100, and what went abroad. */
    static String loansSale(Game g, FundView.PackageKind k) {
        if (!(k.offered() > 0)) return "The bank offered none this month";
        String fund = k.fundBought() > 0 ? "the fund bought " + d(g, k.fundBought()) + " at " + price(g, true, k.fundPrice() / 100) : "the fund bought none";
        return "The bank offered " + d(g, k.offered()) + ": " + fund + ", abroad " + d(g, k.abroadBought());
    }

    /** The player's order of a kind, waiting for next month's sale. */
    static String loansOrder(Game g, double order) { return "Your order for next month: " + d(g, order); }

    /** An order of any kind (only a harness or an older save places one): there is no Cancel for it here. */
    static String loansAnyOrder(Game g, double order) { return "An order of any kind for next month: " + d(g, order); }

    /** What the fund has free to hold for a new order. */
    static String loansFree(Game g, double free) { return "Free cash for an order: " + d(g, free); }

    /** The order button: held with no free cash, to choose with no amount, else to place (an amount past the free cash is placed as the free cash, as Game does). */
    static Press loansPress(Game g, FundView.PackageDesk desk, LoanPackage.Kind kind, double amount) {
        if (!(desk.cashFree() > 0)) return new Press(Look.HELD, "The fund's free cash is " + d(g, 0), "pay in from the treasury first");
        if (!(amount > 0)) return new Press(Look.CHOOSE, "Choose an amount", null);
        return new Press(Look.GO, "Order " + d(g, Math.min(amount, desk.cashFree())) + " of " + loansWords(kind), "for next month's sale, its cash held from now");
    }

    /**
     * THE BANK'S LOANS: the rule's room for insured loans, a row a kind (what the fund holds, the month's sale, and the player's order with its
     * Cancel), an order of any kind where one waits, and the ticket that orders a kind for next month's sale. Every figure is FundView.packageDesk()'s.
     */
    VBox loansCard(Game g) {
        FundView.PackageDesk desk = FundView.packageDesk(g);
        VBox card = card(caption(LOANS_TITLE, LOANS_INFO));
        // Kept: the room, a row a kind, the order of any kind and the ticket are scopes of their own, and what a part has only sometimes is a scope within it.
        card.getChildren().add(Kept.scope("room", () -> loansRoom(g, desk)));
        for (FundView.PackageKind k : desk.kinds()) card.getChildren().add(Kept.scope(k.kind().name(), () -> loansRow(g, k)));
        if (desk.anyOrder() > 0) card.getChildren().add(Kept.scope("any", () -> line(loansAnyOrder(g, desk.anyOrder()))));
        card.getChildren().add(Kept.scope("ticket", () -> loansTicket(g, desk)));
        return card;
    }

    /** The rule's room for insured loans, or that it has none. */
    VBox loansRoom(Game g, FundView.PackageDesk desk) {
        VBox box = Kept.column(2);
        if (desk.room() > 0) {
            box.getChildren().add(Kept.scope("room", () -> narrowLine(loansRoomTitle(), d(g, desk.room()), null)));
            box.getChildren().add(Kept.scope("note", () -> muted(loansRoomNote(g, desk))));
        } else {
            box.getChildren().add(Kept.scope("none", () -> line(loansNoRoom(desk))));
        }
        return box;
    }

    /** One kind: its name with what the fund holds of it, the month's sale, and the player's order with its Cancel while one waits. */
    VBox loansRow(Game g, FundView.PackageKind k) {
        VBox row = Kept.column(2);
        row.getChildren().add(Kept.scope("held", () -> narrowLine(loansName(k.kind()), loansHeld(g, k), null)));
        row.getChildren().add(Kept.scope("sale", () -> muted(loansSale(g, k))));
        if (k.order() > 0) {
            row.getChildren().add(Kept.scope("order", () -> orderRow(loansOrder(g, k.order()), "Cancel", () -> {
                g.fundCancelPackages(Kept.gesture(), k.kind());
                redraw();
            })));
        }
        return row;
    }

    /** The ticket: the kind, the amount with its steps, the free cash, that an order is held to it and not to the rule's room, and the button that orders it for next month's sale. */
    VBox loansTicket(Game g, FundView.PackageDesk desk) {
        int drawn = g.moneyEpoch();   // the steps and the desk's free cash are this draw's money (REV-CUR1 delta 4)
        VBox box = Kept.column(6);
        LoanPackage.Kind[] kinds = LoanPackage.Kind.values();
        String[] names = new String[kinds.length];
        for (int i = 0; i < kinds.length; i++) names[i] = loansShort(kinds[i]);
        box.getChildren().add(Settings.cells(names, loansShort(loansKind), pick -> {
            for (LoanPackage.Kind kind : kinds) if (loansShort(kind).equals(pick)) loansKind = kind;
            redraw();
        }));
        box.getChildren().add(figure(d(g, loansAmount.amount()), Palette.SIZE_TITLE, loansAmount.amount() > 0 ? Palette.TEXT_HEAD : Palette.TEXT_SPENT));
        FlowPane up = Kept.flow(4, 4), down = Kept.flow(4, 4);
        for (double s : moneySteps(g, loansAmount.amount())) {
            up.getChildren().add(Kept.scope("up:+" + s, () -> stepChip("+" + d(g, s), () -> { loansAmount = loansAmount.plus(s, Kept.pressedIn(drawn)); redraw(); }, false)));
            down.getChildren().add(Kept.scope("down:-" + s, () -> stepChip("−" + d(g, s), () -> { loansAmount = loansAmount.less(s, Kept.pressedIn(drawn)); redraw(); }, true)));
        }
        if (desk.cashFree() > 0) {
            up.getChildren().add(Kept.scope("up:free", () -> stepChip("all its free cash", () -> { loansAmount = new MoneyDraft(desk.cashFree(), Kept.pressedIn(drawn)); redraw(); }, false)));
        }
        down.getChildren().add(Kept.scope("down:clear", () -> stepChip("clear", () -> { loansAmount = MoneyDraft.NONE; redraw(); }, true)));
        box.getChildren().addAll(up, down);
        box.getChildren().add(Kept.scope("free", () -> muted(loansFree(g, desk.cashFree()))));
        box.getChildren().add(Kept.scope("past", () -> muted(loansPastTheRule(desk))));
        Press press = loansPress(g, desk, loansKind, loansAmount.amount());
        int epoch = g.moneyEpoch();   // as the transfer's (REV-CUR1 delta 3, A): the sum drawn, as its press took it (delta 5)
        MoneyDraft asked = loansAmount;
        ActionButton go = actionButton(Icons.EXCHANGE, Palette.MONEY, ACTION_TALL, press, () -> {
            // A ticket that cannot go ahead (nothing chosen, no free cash) does nothing, as the order ticket's HELD press does.
            int p = Kept.pressedIn(epoch);
            if (press.look() != Look.GO) return;
            g.fundBuyPackages(loansKind, asked.pressedIn(p));
            loansAmount = MoneyDraft.NONE;
            redraw();
        });
        go.setMaxWidth(Double.MAX_VALUE);
        box.getChildren().add(go);
        return box;
    }
}
