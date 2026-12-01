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

    /** A share of what a line is carried at, signed, for the quiet word under a gain. */
    static String ofCarried(double share) {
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

    private static String signedWords(double v) { return Money.signed(v, false); }
}
