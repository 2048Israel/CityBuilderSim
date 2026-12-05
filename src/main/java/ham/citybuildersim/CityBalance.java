package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;

/**
 * The city's own balance sheet, as Finances' hub draws it (UX22, docs/queue/UX22.md 1; mockups 9 and 10): what it
 * owns - its treasury and its fund - against what it owes, the debt book as carried, by line or by holder.
 *
 * WHY: the hub was the debt's dashboard and said what the city owes but never against what it holds, so a town
 * owing 152% of its GDP with $435k in hand and a city owning $6.04T against $60.3B owed read alike. These are sums
 * of figures the model already keeps (Game.getCash(), Game.fundValue(), BookDesk's lines) and the hub's only new
 * arithmetic; the screen draws them and adds nothing.
 *
 * Pure, beside BookDesk: of() reads the figures handed in and changes nothing.
 */
public final class CityBalance {

    /** One block of what it owes, by line: a piece of the book at what the books carry it. */
    public record Line(BookDesk.Line line, double carried) { }

    /** Who holds what the city owes; UNSETTLED is a new issue's face its buyers have not paid for yet, held by nobody until it settles. */
    public enum Holder {
        HOUSEHOLDS("The households"), BANK("The bank"), CENTRAL_BANK("The central bank"), FIRMS("The businesses"),
        WORLD("The world"), UNSETTLED("Not yet settled");

        public final String label;

        Holder(String label) { this.label = label; }
    }

    /** One block of what it owes, by holder: the carried value of the lines, each split by its holders' shares of its face. */
    public record Held(Holder holder, double carried) { }

    private final double treasury, fundWorth, owes;
    private final List<Line> byLine;
    private final List<Held> byHolder;

    private CityBalance(double treasury, double fundWorth, BookDesk desk) {
        this.treasury = treasury;
        this.fundWorth = fundWorth;
        this.owes = desk.carried();
        List<Line> lines = new ArrayList<>();
        double[] held = new double[Holder.values().length];
        double split = 0;
        for (BookDesk.Line l : desk.lines()) {
            lines.add(new Line(l, l.carried()));
            double[] shares = { l.households(), l.bank(), l.centralBank(), l.firms(), l.world() };
            for (int i = 0; i < shares.length; i++) {
                double part = l.carried() * shares[i];
                held[i] += part;
                split += part;
            }
        }
        // ...what the holders' shares leave of the carried value: a new issue's unpaid face, or the carrying value's
        // rounding against the face; one block so the holders add to what is owed.
        held[Holder.UNSETTLED.ordinal()] = owes - split;
        List<Held> holders = new ArrayList<>();
        for (Holder h : Holder.values()) holders.add(new Held(h, held[h.ordinal()]));
        this.byLine = List.copyOf(lines);
        this.byHolder = List.copyOf(holders);
    }

    /** The balance on these figures: the treasury's cash (Game.getCash()), the fund's worth (Game.fundValue()) and the debt desk (Game.bookDesk()). */
    public static CityBalance of(double treasury, double fundWorth, BookDesk desk) {
        return new CityBalance(treasury, fundWorth, desk);
    }

    /** The treasury's cash: Game.getCash(). */
    public double treasury()   { return treasury; }

    /** The fund's worth, all it holds and its cash: Game.fundValue(). */
    public double fundWorth()  { return fundWorth; }

    /** What the city owns: the treasury and the fund. */
    public double owns()       { return treasury + fundWorth; }

    /** What it owes: the debt book as carried, BookDesk.carried() (DebtManager.getCarryingValue()). */
    public double owes()       { return owes; }

    /** What it owns less what it owes: below nothing, the hole the hub draws in red. */
    public double net()        { return owns() - owes; }

    /** What it owes, a block a line, by when each falls due (BookDesk's order); the blocks add to owes(). */
    public List<Line> byLine() { return byLine; }

    /** ...and by who holds it, every holder, UNSETTLED last; the blocks add to owes(). */
    public List<Held> byHolder() { return byHolder; }
}
