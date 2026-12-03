package ham.citybuildersim;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A sector's month in the trade record against its books, and the bridge between them, each side to the cent
 * (batch CCB1, built in MTI1, 2026-12-02): the goods GoodsMarket.getTrades() shows it sold and bought this month,
 * against the goods its statement booked.
 *
 * <p>WHY. UX19E's mockup 24 found Cement &amp; Concrete on the young town (slot 1 at month 115) shipping $34.3k of
 * lime and landing $21.0k of limestone and coal by the trade record, while its statement booked no revenue and no
 * cost of sales. Both are true; they are two months. The trade record is the month just played: each good's clearing
 * and the month's draws (GoodsMarket.startMonth(), FW5). The statement on show was struck at the month's start (Game's
 * start of the month, before SimulationEngine trades), so it holds the month before. The Lime Kiln was on site in June
 * and first traded in July, month 115. July's statement (June's books) had nothing, and August's booked the lime,
 * $34,301.1, to the cent. So a works' first trading month shows its trades with no money beside them. In a city that is
 * not changing fast the two are near, and SectorFlow says the same of its units and its money ("TWO MONTHS, AND WHICH
 * IS WHICH"). A real works' books are the same. Revenue is recognised as control of the goods passes, in the period
 * they are delivered (IFRS 15, 31 and 38; ASC 606-10-25-23 and 25-30), and at a month's start the last closed books
 * are the month before's.
 *
 * <p>NOT IN THE RECORD: A RETAILER'S RESALE. Retail draws the drivers' petrol and the homes' lamp oil and coal on the
 * markets: a fill, with Retail the buyer, in the record. It sells them on to the households at its own price
 * (Retail.sellFuel(), sellHomeFuel()), and that second sale is booked but no market records it, since recording it
 * would count the litres twice in the market's fills. So the record holds the wholesale and the books hold both, as a
 * real filling station's books hold the pump's sales that no wholesale market sees. Found by SectorStatementCheck's
 * test player's city, where the pump sells every month from 41.
 *
 * <p>THE BRIDGE, per side, goods only, the sector's own sales:
 * {@code traded + offTheMarket - afterTheStrike + lastMonthsLate = books}. traded is the trade record's value of the
 * sector's fills this month, every good. offTheMarket is what it sold this month that no market records: Retail's pump,
 * its queue and the homes' fuel (Retail.getFuelBill() less getFuelDuty(), and HomeFuel.getBill()). afterTheStrike is what has been booked since its statement was struck (Sector.pending(), the
 * goods' splits), which the next statement takes. lastMonthsLate is what the statement on show took of last month's
 * trades, read from the books. So it is last month's afterTheStrike: the bridge's law across months, which a harness
 * asserts. The law holds only while the books' goods and the record agree trade for trade: a booking with no trade, a
 * trade never booked, or one booked at another value breaks it. Goods only: a statement's revenue also holds a
 * sector's services and other revenue, and its inputs the freight, fuel and consumables charged with no good
 * (Sector.otherInputParts()). No trade carries those.
 *
 * <p>Pure, on the model's thread, between months: it reads the markets' records and the sectors' ledgers, and nothing
 * in the month reads it.
 */
public record SalesFoot(String sector, int month, Side sold, Side bought) {

    /**
     * One side of a sector's goods, thousands of the city's money: the trade record's month, the bridge's two terms,
     * and the books on show.
     *
     * @param traded         the trade record's value of the sector's fills this month (GoodsMarket.getTrades())
     * @param offTheMarket   goods sold this month that no market records: Retail's resale to the households; 0 bought
     * @param afterTheStrike goods booked since the statement was struck, which the next statement takes
     * @param lastMonthsLate goods of last month's the statement on show took, read from the books
     * @param books          the statement on show: its goods' splits, home and abroad
     */
    public record Side(double traded, double offTheMarket, double afterTheStrike, double lastMonthsLate, double books) {
        /** This month's sales the statement on show already holds: those booked before its strike. */
        public double beforeTheStrike() { return traded + offTheMarket - afterTheStrike; }
    }

    /** Every sector's, in the registry's order, at the city's month; empty with no markets. */
    public static List<SalesFoot> of(Game g) {
        List<SalesFoot> out = new ArrayList<>();
        Markets markets = g.getMarkets();
        if (markets == null) return out;
        Map<String, double[]> traded = new HashMap<>();   // key -> {sold, bought}
        for (GoodsMarket m : markets.all()) {
            for (Trade t : m.getTrades()) {
                traded.computeIfAbsent(t.seller(), k -> new double[2])[0] += t.value();
                traded.computeIfAbsent(t.buyer(), k -> new double[2])[1] += t.value();
            }
        }
        for (Sector s : g.getSectors().all()) {
            double[] tr = traded.getOrDefault(s.key(), new double[2]);
            Sector.Ledger p = s.pending();
            Sector.Statement st = s.statement();
            double pendSold = sum(p.sold), pendBought = sum(p.bought), booksSold = sum(st.sold), booksBought = sum(st.bought);
            double off = 0;
            if (s instanceof ham.citybuildersim.sectors.Retail r) {
                off = r.getFuelBill() - r.getFuelDuty();
                if (g.getHomeFuel() != null) off += g.getHomeFuel().getBill();
            }
            out.add(new SalesFoot(s.key(), g.getMonth(),
                    new Side(tr[0], off, pendSold, booksSold - (tr[0] + off - pendSold), booksSold),
                    new Side(tr[1], 0, pendBought, booksBought - (tr[1] - pendBought), booksBought)));
        }
        return out;
    }

    private static double sum(Map<Good, Sector.Split> splits) {
        double v = 0;
        for (Sector.Split x : splits.values()) v += x.atHome + x.abroad;
        return v;
    }
}
