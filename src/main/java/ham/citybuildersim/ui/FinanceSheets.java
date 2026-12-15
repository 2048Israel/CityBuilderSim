package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.ui.SheetTable.Cell;
import ham.citybuildersim.ui.SheetTable.Column;
import ham.citybuildersim.ui.SheetTable.Group;
import ham.citybuildersim.ui.SheetTable.Row;
import ham.citybuildersim.ui.SheetTable.Sheet;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.scene.control.Button;
import static ham.citybuildersim.ui.FinancesScreen.*;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The wide tables of Finances, made from the model's getters and drawn by {@link SheetTable} (batch UX11, mockup 3).
 *
 * <p>WHY. A table drawn cell by cell inside its screen can be asked nothing. These are lists of figures first: a check
 * adds a column up and asks that it is the totals row, the page's headline and the model's getter, and that a row it
 * was not written for (an instrument the city never sold) is a row like the rest.
 */
final class FinanceSheets {

    private FinanceSheets() { }

    /* ----- the book ----- */

    /** The unit a table's money columns are in, for a heading: "$ millions". */
    static String header(Formats.Unit unit) { return unit.header(); }

    /** A signed figure in a table, green for a gain and red for a loss; nothing at all is a dash. */
    static Cell gain(double v, Formats.Unit unit) {
        return Cell.of(StatementView.change(v, unit), v).in(gainTone(v));
    }

    /** A gain's colour, a loss's, and nothing's. */
    static String gainTone(double v) {
        return Math.abs(v) < Money.NOTHING ? Palette.TEXT_LABEL : v > 0 ? Palette.GOOD : Palette.BAD;
    }

    /** A share of what a line is carried at, signed, for the quiet word under a gain; ten times it and over, how many times it is worth. */
    static String ofCarried(double share) {
        if (Double.isFinite(share) && share >= 10) return String.format("×%,.0f", share + 1);
        return Double.isFinite(share) && Math.abs(share) >= .0005 ? String.format("%+.1f%%", share * 100).replace('-', '−') : "";
    }

    /** The unit of the book's money columns: what the largest of its lines and its totals needs, closing it included. */
    static Formats.Unit bookUnit(BookDesk desk) {
        java.util.stream.DoubleStream.Builder rows = java.util.stream.DoubleStream.builder();
        rows.add(desk.face()).add(desk.worth()).add(desk.carried()).add(desk.vsFace()).add(desk.ifClosedNow());
        for (BookDesk.Line l : desk.lines()) rows.add(l.face()).add(l.worth()).add(l.carried()).add(l.vsFace()).add(l.ifClosedNow());
        return Formats.Unit.ofRows(rows.build().toArray());
    }

    /**
     * EVERY LINE of the city's paper, by when it falls due, and the book's own totals under them: the desk's, struck once
     * (Game.bookDesk()), so every total is the sum of its column. `open` is a row's click and `close` its button's.
     */
    static Sheet book(BookDesk desk, Consumer<Debt> open, Consumer<Debt> close) {
        Formats.Unit unit = bookUnit(desk);
        String in = header(unit);
        boolean dollars = FinancesScreen.holdsDollars(desk), floats = false;
        for (BookDesk.Line l : desk.lines()) floats |= l.debt() instanceof FloatingRateNote;
        List<Group> groups = new ArrayList<>();
        groups.add(new Group("TO CLOSE IT NOW", List.of(Column.of("closed", "If closed now", in, 116), new Column("close", "", "", 98, true))));
        if (dollars) groups.add(new Group("SINCE IT WAS SOLD", List.of(Column.of("move", Money.ours() + "'s move", in, 110))));
        groups.add(new Group("THE LINE, AS SOLD", List.of(Column.of("face", "Face", in, 92), Column.of("coupon", "Coupon", "a year", floats ? 136 : 106), Column.of("issue", "Issue yield", "a year", 88))));
        groups.add(new Group("THE MARKET TODAY", List.of(Column.of("price", "Price", "per 100", 78), Column.of("yield", "Yield", "a year", 82), Column.of("worth", "Worth", in, 92))));
        groups.add(new Group("THE BOOKS", List.of(Column.of("carried", "Carried", in, 92), Column.of("vsFace", "Face less worth", in, 116))));
        groups.add(new Group("RISK, AND WHO HOLDS IT", List.of(Column.of("duration", "Duration", "years", 78), new Column("holders", "Holders", "", 100, true))));
        List<Row> rows = new ArrayList<>();
        for (BookDesk.Line l : desk.lines()) {
            Debt debt = l.debt();
            boolean linker = debt instanceof InflationLinkedBond, floater = debt instanceof FloatingRateNote;
            List<Cell> cells = new ArrayList<>();
            cells.add(gain(l.ifClosedNow(), unit).over(ofCarried(l.ifClosedNowShare()), "What the statement books buying it back at today's fair price: " + signedWords(l.ifClosedNow()) + "."));
            cells.add(Cell.drawn(Double.NaN, () -> closeButton(l, close)));
            if (dollars) cells.add(debt.isForeign() ? gain(l.exchangeSinceSold(), unit).over(ofCarried(l.exchangeShare()), null) : Cell.of("—", 0).in(Palette.TEXT_MUTED));
            cells.add(Cell.of(Formats.cell(l.face(), unit), l.face()).in(Palette.TEXT_HEAD));
            cells.add(Cell.of(coupon(l), l.couponRate()));
            cells.add(Cell.of(pct2(l.bookedRate()), l.bookedRate()).over(linker ? "real" : null, null));
            cells.add(Cell.of(String.format("%.2f", l.pricePer100()), l.pricePer100()));
            double yield = linker ? l.realYield() : l.yield();
            cells.add(Cell.of(pct2(yield), yield).over(linker ? "real" : floater ? "expected" : null, floater ? FLOATER_YIELD : linker ? LINKED_YIELD : null));
            cells.add(Cell.of(Formats.cell(l.worth(), unit), l.worth()));
            cells.add(Cell.of(Formats.cell(l.carried(), unit), l.carried()));
            cells.add(Cell.of(StatementView.change(l.vsFace(), unit), l.vsFace()));
            cells.add(Cell.of(String.format("%.1f", l.duration()), l.duration()));
            cells.add(Cell.drawn(Double.NaN, () -> segmentBar(holderParts(l), 1, null, 80, 6)));
            rows.add(Row.of(debt, pieceName(debt), lineSub(l), cells, () -> open.accept(debt)).tagged(pieceTag(debt), bookKindColour(debt.getType()))
                    .tipped(pieceName(debt) + ", " + lineSub(l) + ": a click opens its page."));
        }
        List<Cell> foot = new ArrayList<>();
        foot.add(gain(desk.ifClosedNow(), unit).over(ofCarried(desk.ifClosedNowShare()), null));
        foot.add(Cell.words(""));
        if (dollars) foot.add(gain(desk.exchangeSinceSold(), unit).over(ofCarried(desk.exchangeShare()), null));
        foot.add(Cell.of(Formats.cell(desk.face(), unit), desk.face()));
        foot.add(Cell.of("", Double.NaN));
        foot.add(Cell.words(""));
        foot.add(Cell.words(""));
        foot.add(Cell.words(""));
        foot.add(Cell.of(Formats.cell(desk.worth(), unit), desk.worth()));
        foot.add(Cell.of(Formats.cell(desk.carried(), unit), desk.carried()));
        foot.add(Cell.of(StatementView.change(desk.vsFace(), unit), desk.vsFace()));
        foot.add(Cell.words(""));
        foot.add(Cell.words(""));
        int n = desk.lines().size();
        return new Sheet("Line", 272, groups, rows, Row.of("the book", "The book", n + (n == 1 ? " line, " : " lines, ") + Money.money(desk.coupon()) + " coupon a month", foot, null));
    }

    private static final String FLOATER_YIELD = "A floater has no fixed yield: this is the return on the payments the market expects of it at today's price, the dial following its expected path.";
    private static final String LINKED_YIELD = "A linked bond's real yield: the return over the price index. Its nominal yield is in its page.";

    /** A line's coupon in the table: a bill "discount", a floater "policy + 18 bp", a linker "1.63% real", the rest in hundredths, so no coupon is a fraction's glyph the figures' face has not got. */
    static String coupon(BookDesk.Line l) {
        return switch (l.debt().getType()) {
            case "NOTE"   -> "discount";
            case "FLOAT"  -> marginWords(l.couponRate());
            case "LINKED" -> pct2(l.couponRate()) + " real";
            default       -> pct2(l.couponRate());
        };
    }

    /** The line under a line's name: its term, when it was sold, what it has left, and whether it was reopened or can be called. */
    static String lineSub(BookDesk.Line l) {
        Debt debt = l.debt();
        StringBuilder s = new StringBuilder(termWords(debt.getDuration())).append(" · sold ").append(CityCalendar.formatShort(debt.getMonthStarted()))
                .append(" · ").append(l.monthsLeft()).append(l.monthsLeft() == 1 ? " month left" : " months left");
        if (debt.getSales().size() > 1) s.append(" · reopened");
        if (debt instanceof LongTermBond bond && bond.isCallable()) s.append(" · call from ").append(CityCalendar.formatShort(bond.getFirstCallMonth()));
        return s.toString();
    }

    private static Button closeButton(BookDesk.Line l, Consumer<Debt> close) {
        Button b = Kept.of(Button.class, Button::new);
        b.setText("Close it now");
        b.setFocusTraversable(false);
        b.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        b.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT) + " -fx-padding: 3 6 3 6; -fx-background-radius: 6; -fx-border-radius: 6; -fx-background-color: "
                + Palette.CONTROL + "; -fx-border-color: " + Palette.CONTROL_EDGE + "; -fx-cursor: hand;");
        Kept.tip(b, "Close " + pieceName(l.debt()) + " now: the page for buying it back, in whole or in part. The figure beside it is at fair; the page shows what the auction would book, at the holders' asks.", 600);
        Kept.give(b.onActionProperty(), e -> close.accept(l.debt()));
        // The click is the button's, not the row's: the rest of the row opens the line's page.
        Kept.give(b.onMouseClickedProperty(), javafx.scene.input.MouseEvent::consume);
        return b;
    }

    /* ----- a line's months on the books ----- */

    /** THE NEXT SIX MONTHS ON THE BOOKS: a row a month, what each opens and closes at and what moves it between; the months' own sums under them. */
    static Sheet months(List<Debt.BooksMonth> ahead, int month, Formats.Unit unit) {
        boolean repaid = false;
        for (Debt.BooksMonth b : ahead) repaid |= b.repaid() >= Money.NOTHING;
        List<Column> cols = new ArrayList<>(List.of(Column.of("opening", "Opening", "", 78), Column.of("interest", "Interest", "", 74), Column.of("coupon", "Coupon", "", 74),
                Column.of("amortised", "Amortised", "", 80)));
        if (repaid) cols.add(Column.of("repaid", "Repaid", "", 74));
        cols.add(Column.of("closing", "Closing", "", 78));
        List<Row> rows = new ArrayList<>();
        double interest = 0, coupon = 0, amortised = 0, back = 0;
        for (Debt.BooksMonth b : ahead) {
            List<Cell> cells = new ArrayList<>(List.of(Cell.of(Formats.cell(b.opening(), unit), b.opening()), Cell.of(Formats.cell(b.interest(), unit), b.interest()),
                    Cell.of(Formats.cell(b.coupon(), unit), b.coupon()), Cell.of(StatementView.change(b.amortised(), unit), b.amortised())));
            if (repaid) cells.add(Cell.of(Formats.cell(b.repaid(), unit), b.repaid()));
            cells.add(Cell.of(Formats.cell(b.closing(), unit), b.closing()));
            rows.add(Row.of("month:" + b.ahead(), CityCalendar.formatShort(month + b.ahead()), null, cells, null));
            interest += b.interest();
            coupon += b.coupon();
            amortised += b.amortised();
            back += b.repaid();
        }
        List<Cell> foot = new ArrayList<>(List.of(Cell.words(""), Cell.of(Formats.cell(interest, unit), interest), Cell.of(Formats.cell(coupon, unit), coupon),
                Cell.of(StatementView.change(amortised, unit), amortised)));
        if (repaid) foot.add(Cell.of(Formats.cell(back, unit), back));
        foot.add(Cell.words(""));
        return new Sheet("Month", 86, List.of(new Group("", cols)), rows, Row.of("months", "In all", null, foot, null));
    }

    /* ----- the bond market ----- */

    /** How a bond is named in its tables and its picker: its issuer and its number. */
    static String bondName(CorporateBond b) { return b.issuer() + " #" + b.id(); }

    /**
     * EVERY ISSUE on the bond market: a business a row that opens to its bonds (`open`'s "bonds:" and its name), or with
     * `flat` every bond a row by when it falls due; asked for some (`asked`), those bonds and no totals. Under them the market's own totals.
     */
    static Sheet issues(Game g, String asked, boolean flat, java.util.Set<String> open, Consumer<String> fold, java.util.function.IntConsumer book) {
        BondMarket market = g.getBondMarket();
        int month = g.getMonth();
        List<CorporateBond> bonds = new ArrayList<>(market.getBonds());
        bonds.sort(java.util.Comparator.comparingInt(CorporateBond::maturityMonth).thenComparingInt(CorporateBond::id));
        boolean some = asked != null && !asked.isBlank();
        double custody = 0;
        for (CorporateBond b : bonds) custody += b.custody();
        boolean kept = Money.something(custody);
        Formats.Unit unit = Formats.Unit.ofRows(market.totalFace());
        for (CorporateBond b : bonds) unit = unit == null ? Formats.Unit.ofRows(b.face()) : unit;
        String in = header(unit);
        List<Column> holders = new ArrayList<>(List.of(Column.of("households", "Households", in, 98), Column.of("bank", "The bank", in, 92), Column.of("companies", "Companies", in, 92),
                Column.of("world", "The world", in, 92), Column.of("city", "Your fund", in, 92)));
        if (kept) holders.add(Column.of("custody", "Unclaimed", in, 92));
        List<Group> groups = List.of(
                new Group("THE ISSUE", List.of(Column.of("face", "Owed", in, 92), Column.of("coupon", "Coupon", "a year", 108), new Column("due", "Falls due", "", 100, true))),
                new Group("WHO HOLDS IT", holders),
                new Group("THE MARKET TODAY", List.of(Column.of("worth", "Worth", "per 100", 80), Column.of("yield", "Its yield", "a year", 80), Column.of("last", "Last traded", "per 100", 96))));
        List<Row> rows = new ArrayList<>();
        if (flat || some) {
            for (CorporateBond b : bonds) rows.add(bond(market, b, month, unit, kept, book));
        } else {
            for (BondMarket.Issuer is : market.byIssuer()) {
                String key = "bonds:" + is.issuer();
                boolean shown = open.contains(key);
                String coupons = Math.abs(is.highCoupon() - is.lowCoupon()) < 5e-5 ? pct2(is.lowCoupon()) : String.format("%.2f–%.2f%%", is.lowCoupon() * 100, is.highCoupon() * 100);
                List<Cell> cells = new ArrayList<>(List.of(Cell.of(Formats.cell(is.face(), unit), is.face()), Cell.of(coupons, Double.NaN), Cell.words("from " + CityCalendar.formatShort(is.nearestMaturity()))));
                for (double v : new double[] {is.households(), is.bank(), is.companies(), is.world(), is.city()}) cells.add(held(v, unit));
                if (kept) cells.add(held(is.custody(), unit));
                cells.addAll(NO_MARKET);
                rows.add(Row.of(key, (shown ? "▾ " : "▸ ") + is.issuer(), is.bonds() + (is.bonds() == 1 ? " bond" : " bonds"), cells, () -> fold.accept(key)));
                if (shown) for (CorporateBond b : bonds) if (b.issuer().equals(is.issuer())) rows.add(bond(market, b, month, unit, kept, book).within());
            }
        }
        List<Cell> foot = new ArrayList<>(List.of(Cell.of(Formats.cell(market.totalFace(), unit), market.totalFace()), Cell.of(pct2(market.averageCoupon()), Double.NaN).over("by face", null), Cell.words("")));
        for (double v : new double[] {market.faceHeldByHouseholds(), market.faceHeldByBank(), market.faceHeldByCompanies(), market.faceHeldByWorld(), market.faceHeldByCity()}) foot.add(held(v, unit));
        if (kept) foot.add(held(custody, unit));
        foot.addAll(NO_MARKET);
        int n = bonds.size(), businesses = market.byIssuer().size();
        Sheet sheet = new Sheet("Bond", 240, groups, rows, Row.of("the market", "The bond market", n + (n == 1 ? " bond of " : " bonds of ") + businesses + (businesses == 1 ? " business" : " businesses"), foot, null));
        return some ? sheet.found(asked) : sheet;
    }

    /** What the bonds' boxes find one by beside its name, in both tables: the month and the year it falls due, and its coupon. The month it was sold is not: one box, one year. */
    private static String asked(CorporateBond b) { return CityCalendar.formatShort(b.maturityMonth()) + " " + pct2(b.coupon()); }

    /** A row of many bonds has no one price. */
    private static final List<Cell> NO_MARKET = List.of(Cell.words(""), Cell.words(""), Cell.words(""));

    private static Row bond(BondMarket market, CorporateBond b, int month, Formats.Unit unit, boolean kept, java.util.function.IntConsumer book) {
        double last = market.lastPrice(b), worth = market.modelPrice(b, month);
        List<Cell> cells = new ArrayList<>(List.of(Cell.of(Formats.cell(b.face(), unit), b.face()), Cell.of(pct2(b.coupon()), b.coupon()), Cell.words(CityCalendar.formatShort(b.maturityMonth()))));
        for (double v : new double[] {b.households(), b.bank(), b.companiesTotal(), b.world(), b.city()}) cells.add(held(v, unit));
        if (kept) cells.add(held(b.custody(), unit));
        cells.add(Cell.of(FinancesScreen.per100(worth), worth));
        cells.add(Cell.of(pct2(market.modelYield(b, month)), market.modelYield(b, month)));
        cells.add(Double.isNaN(last) ? Cell.of("—", Double.NaN).in(Palette.TEXT_MUTED) : Cell.of(FinancesScreen.per100(last), last).over(pct2(market.lastYield(b, month)), "The yield at its last trade, " + CityCalendar.format(market.bookOf(b).lastTradeMonth()) + "."));
        return Row.of("bond:" + b.id(), bondName(b), "sold " + CityCalendar.formatShort(b.issueMonth()) + " · " + CityCalendar.until(month, b.maturityMonth()), cells, () -> book.accept(b.id()))
                .tipped(bondName(b) + ": a click opens its book.").askedBy(asked(b));
    }

    private static Cell held(double v, Formats.Unit unit) {
        return Money.something(v) ? Cell.of(Formats.cell(v, unit), v) : Cell.of("—", v).in(Palette.TEXT_MUTED);
    }

    /** The bonds to pick a book from, the largest first and the one on show marked: some of them when asked. */
    static Sheet bondPicker(Game g, String asked, int shown, java.util.function.IntConsumer book) {
        BondMarket market = g.getBondMarket();
        int month = g.getMonth();
        List<CorporateBond> bonds = new ArrayList<>(market.getBonds());
        bonds.sort((a, b) -> Double.compare(b.face(), a.face()));
        double most = 0;
        for (CorporateBond b : bonds) most = Math.max(most, b.face());
        Formats.Unit unit = Formats.Unit.ofRows(most);
        List<Group> groups = List.of(new Group("", List.of(Column.of("face", "Owed", header(unit), 88), Column.of("coupon", "Coupon", "a year", 76), Column.of("worth", "Worth", "per 100", 76))));
        List<Row> rows = new ArrayList<>();
        for (CorporateBond b : bonds) {
            double worth = market.modelPrice(b, month);
            Row row = Row.of("bond:" + b.id(), bondName(b), "due " + CityCalendar.formatShort(b.maturityMonth()),
                    List.of(Cell.of(Formats.cell(b.face(), unit), b.face()), Cell.of(pct2(b.coupon()), b.coupon()), Cell.of(FinancesScreen.per100(worth), worth)), () -> book.accept(b.id()));
            rows.add((b.id() == shown ? row.tagged("on show", Palette.MONEY) : row).askedBy(asked(b)));
        }
        return new Sheet("Bond", 220, groups, rows, null).found(asked);
    }

    /* ----- the fund's holdings ----- */

    /**
     * EVERY HOLDING of the fund by its kind, a bond's issuer as one row that opens to its bonds and the shares too small to
     * name as one that opens to them, its cash, and under them the fund's worth (Game.fundValue()): the worth column's sum. Asked for some of
     * them (`asked`), every lot is a row and the totals are left out.
     */
    static Sheet holdings(Game g, String asked, boolean landed, java.util.Set<String> open, Consumer<String> fold, Consumer<String> security) {
        boolean all = asked == null || asked.isBlank();
        java.util.Map<String, FundView.Position> lots = new java.util.LinkedHashMap<>();
        java.util.stream.DoubleStream.Builder figures = java.util.stream.DoubleStream.builder().add(g.fundValue());
        for (FundView.Position p : FundView.positions(g)) {
            lots.put(p.key(), p);
            figures.add(p.value()).add(cost(p)).add(gained(p));
        }
        Formats.Unit unit = Formats.Unit.ofRows(figures.build().toArray());
        String in = header(unit);
        double whole = Math.max(0, g.fundValue());
        List<Group> groups = List.of(
                new Group("THE MARKET TODAY", List.of(Column.of("units", "Held", "shares, or face", 124), Column.of("price", "Price", "", 92), Column.of("worth", "Worth", in, 100), Column.of("share", "Of the fund", "", 92))),
                new Group("WHAT IT COST", List.of(Column.of("average", "Average", "a unit", 104), Column.of("cost", "Cost", in, 100))),
                new Group("WHAT IT HAS MADE", List.of(Column.of("unrealized", "Unrealized", in, 116), Column.of("income", "Income", in, 100))));
        List<Row> rows = new ArrayList<>();
        double cost = 0, unrealized = 0, income = 0;
        for (FundView.Position p : lots.values()) {
            cost += cost(p);
            unrealized += gained(p);
            income += earned(p);
        }
        double foldUnder = g.getDenomination().money(FundView.FOLD_UNDER);
        for (String group : new String[] {FundScreen.SHARES, FundScreen.RESCUE, FundScreen.BONDS, FundScreen.LOANS}) {
            List<FundScreen.Holding> held = new ArrayList<>();
            for (FundScreen.Holding h : FundScreen.holdings(g)) if (h.group().equals(group)) held.add(h);
            if (held.isEmpty()) continue;
            held.sort((a, b) -> Double.compare(b.worth(), a.worth()));
            rows.add(Row.section(group));
            java.util.Map<String, List<FundScreen.Holding>> folds = new java.util.LinkedHashMap<>();
            for (FundScreen.Holding h : held) {
                boolean small = !FundScreen.BONDS.equals(group) && h.worth() < foldUnder;
                String key = FundScreen.BONDS.equals(group) ? "fund:issuer:" + h.issuer() : small ? "fund:small:" + group : null;
                if (key == null || !all) rows.add(holding(h, lots.get(h.key()), unit, landed, security));
                else folds.computeIfAbsent(key, k -> new ArrayList<>()).add(h);
            }
            for (java.util.Map.Entry<String, List<FundScreen.Holding>> f : folds.entrySet()) {
                boolean shown = open.contains(f.getKey());
                double worth = 0, share = 0, paid = 0, gained = 0, earned = 0;
                for (FundScreen.Holding h : f.getValue()) {
                    FundView.Position p = lots.get(h.key());
                    worth += h.worth();
                    share += h.share();
                    paid += cost(p);
                    gained += gained(p);
                    earned += earned(p);
                }
                int n = f.getValue().size();
                boolean bonds = FundScreen.BONDS.equals(group);
                String name = bonds ? f.getValue().get(0).issuer()
                        : n + " more under " + Formats.INSTANCE.amount(foldUnder, g.getCurrency());
                List<Cell> cells = List.of(Cell.words(""), Cell.words(""), Cell.of(Formats.cell(worth, unit), worth), shareOf(share), Cell.words(""),
                        Cell.of(Formats.cell(paid, unit), paid), gain(gained, unit).over(paid > 0 ? ofCarried(gained / paid) : "", null), Cell.of(Formats.cell(earned, unit), earned));
                rows.add(Row.of(f.getKey(), (shown ? "▾ " : "▸ ") + name, bonds ? n + (n == 1 ? " bond" : " bonds") : null, cells, () -> fold.accept(f.getKey())));
                if (shown) for (FundScreen.Holding h : f.getValue()) rows.add(holding(h, lots.get(h.key()), unit, landed, security).within());
            }
        }
        double cash = g.getFund().getCash();
        if (all) {
            rows.add(Row.section("CASH"));
            rows.add(Row.of("cash", "Its cash", "earns nothing while it waits", List.of(Cell.words(""), Cell.words(""), Cell.of(Formats.cell(cash, unit), cash), shareOf(whole > 0 ? cash / whole : 0)), null));
        }
        Row foot = Row.of("the fund", "The fund", lots.size() + (lots.size() == 1 ? " holding" : " holdings") + " and its cash", List.of(Cell.words(""), Cell.words(""),
                Cell.of(Formats.cell(g.fundValue(), unit), g.fundValue()), shareOf(whole > 0 ? 1 : 0), Cell.words(""), Cell.of(Formats.cell(cost, unit), cost),
                gain(unrealized, unit).over(cost > 0 ? ofCarried(unrealized / cost) : "", null), Cell.of(Formats.cell(income, unit), income)), null);
        Sheet sheet = new Sheet("Holding", HOLDING_WIDE, groups, rows, foot);
        return all ? sheet : sheet.found(asked);
    }

    private static final double HOLDING_WIDE = 320;

    private static Row holding(FundScreen.Holding h, FundView.Position p, Formats.Unit unit, boolean landed, Consumer<String> security) {
        String sub = FundView.RESCUE.equals(p.kind()) ? FundScreen.pct1(p.stake()) + " of the bank" : h.sub();
        List<Cell> cells = List.of(
                Cell.of(h.units().replaceFirst("( shares?| of face)$", ""), p.units()), Cell.of(h.price(), p.price()).over(h.priceNote() == null ? "" : "its last", h.priceNote()),
                Cell.of(Formats.cell(p.value(), unit), p.value()), shareOf(h.share()),
                Cell.of(h.average(), p.average()).over(p.seeded() ? "counted" : "", h.averageTag()), Cell.of(Formats.cell(cost(p), unit), cost(p)),
                gain(gained(p), unit).over(cost(p) > 0 ? ofCarried(gained(p) / cost(p)) : "", null), Cell.of(Formats.cell(earned(p), unit), earned(p)));
        return Row.of(p.key(), h.name(), sub, cells, () -> security.accept(p.key())).tipped(h.name() + ": a click opens its page.").said(h.paidNow(), landed);
    }

    private static Cell shareOf(double share) { return Cell.of(FundScreen.pct1(share), share); }

    private static double cost(FundView.Position p) { return Double.isNaN(p.acb()) ? 0 : p.acb(); }

    private static double gained(FundView.Position p) { return Double.isNaN(p.unrealized()) ? 0 : p.unrealized(); }

    private static double earned(FundView.Position p) { return p.income() + p.incomeBefore(); }

    /* ----- what the fund did ----- */

    /**
     * WHAT THE FUND DID over some months, newest first: a month is a heading, a line a row, and a line of many (the rule's
     * trades on one side of one market, a month's write-downs of one sector) a row that opens to them; the total is what the lines realized.
     */
    static Sheet activity(Game g, List<FundScreen.Act> acts, FundView.ActivityTotals totals, String whose, java.util.Set<String> open, Consumer<String> fold, Consumer<String> security) {
        List<Group> groups = List.of(new Group("", List.of(new Column("by", "By", "", 100, true), Column.of("units", "Units", "", 150), Column.of("money", "Money", "", 116), Column.of("realized", "Realized", "", 130))));
        List<Row> rows = new ArrayList<>();
        int last = Integer.MIN_VALUE;
        java.util.Map<String, Integer> twice = new java.util.HashMap<>();
        for (FundScreen.Act a : acts) {
            if (a.month() != last) {
                last = a.month();
                rows.add(Row.section(CityCalendar.format(last)));
            }
            boolean opens = !a.inside().isEmpty(), shown = opens && open.contains(a.fold());
            Runnable go = opens ? () -> fold.accept(a.fold()) : a.key() == null ? null : () -> security.accept(a.key());
            rows.add(Row.of(nth(twice, "act:" + a.fold()), (opens ? shown ? "▾ " : "▸ " : "") + a.what(), null, done(a), go));
            if (shown) for (FundScreen.Act i : a.inside()) {
                rows.add(Row.of(nth(twice, "inside:" + a.fold() + ":" + i.what()), i.what(), null, done(i), i.key() == null ? null : () -> security.accept(i.key())).within());
            }
        }
        Row foot = Row.of("realized", "Realized, " + whose, null, List.of(Cell.words(""), Cell.words(""), Cell.words(""),
                Cell.of(Money.signed(totals.realized(), false), totals.realized()).in(gainTone(totals.realized()))), null);
        return new Sheet("What it did", ACTIVITY_WIDE, groups, rows, acts.isEmpty() ? null : foot);
    }

    private static final double ACTIVITY_WIDE = 640;

    /** A row's key, told from another line of the same month and words. */
    private static String nth(java.util.Map<String, Integer> twice, String key) {
        int n = twice.merge(key, 1, Integer::sum);
        return n == 1 ? key : key + "#" + n;
    }

    private static List<Cell> done(FundScreen.Act a) {
        return List.of(Cell.words(a.by()), Cell.of(a.units(), Double.NaN), Cell.of(a.money(), Double.NaN),
                Cell.of(a.realized() == null ? "" : a.realized().text(), a.made()).in(a.realized() == null ? Palette.TEXT_MUTED : a.realized().tone()));
    }

    private static String signedWords(double v) { return Money.signed(v, false); }
}
