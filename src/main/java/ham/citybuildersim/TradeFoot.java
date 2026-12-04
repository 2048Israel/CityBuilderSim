package ham.citybuildersim;

/**
 * The partners' month against the balance of payments' month, and the bridge between them, each side to the cent
 * (batch TPF1, built in MTI1, 2026-12-02): what PartnerTrade counts that ForeignAccounts does not, and the reverse.
 *
 * <p>WHY. UX19C's Trade Sankey found the two months apart. On the playtest's city at month 2,406, PartnerTrade had
 * $106.8B sold to the nations and $54.5B bought of them, and ForeignAccounts.getExports() and tradeImports() had
 * $103.6B and $58.1B. Both are true; they measure different things, and no page may claim they foot.
 * <ul>
 * <li><b>Another month.</b> ForeignAccounts takes its month off the money audit, which reads the sectors'
 * statements struck at the start of the month (Game's start of the month, before SimulationEngine trades). Those
 * statements hold the trade booked between that strike and the last: almost all of it the month before. PartnerTrade
 * is tallied at the end of the month from the markets' own fills and draws (Game.tallyThePartners()), so its month
 * is the one just traded. At month 2,406 the whole $3.1B export gap was this: the accounts held month 2,405's
 * $103,641,385,051.</li>
 * <li><b>Services.</b> The accounts count what the city sold and bought abroad that has no good behind it: the
 * business services' and the builders' foreign crews, a works' consumables, the licences (Sector.bookImportedService(),
 * bookExportedService()), and the city's own: the power plants' upkeep paid abroad, the outside carriers hired for their fuel past
 * the trucks (PFR1, Haulage.OUTSIDE_AS), and the licences its own works pay
 * (MoneyAudit's TRADE lines no sector books). No nation is named for them, so the partners have none. They were $3.97B
 * of the month's imports at 2,406.</li>
 * <li><b>Not a difference: the city's own goods.</b> The utility's coal (Game.buyPowerFuel()) and the households' cars
 * (Motoring) are draws on the markets, so the partners count them, and the audit reads them in the month they were
 * drawn, so the accounts count them too: in both, the same month (inBoth). The strategic reserve's crude is a fill in
 * the month's clearing, in the partners' month, and settled into the accounts at the next month's start (Game's
 * settleReserve()): a month behind, as the sectors' goods are. The households' petrol line is Retail's since 0.7.83.
 * Found by LongPlaytest's big city, where the coal and the cars are millions a month (MTI1's first bridge counted them
 * twice).</li>
 * </ul>
 * A real balance of payments shows the same two: merchandise trade statistics, which partner figures are, leave the
 * services out and record goods as they cross the border, where the accounts record them as they change hands, and
 * compilers bridge the two with adjustments (the IMF's BPM6, 10.27; Eurostat, "Differences between balance of payments
 * and foreign trade statistics"). The valuation gap a real one also has, imports at CIF against FOB, is not here: both
 * sides value a unit at the price it was struck at.
 *
 * <p>THE BRIDGE, per side: {@code partners - afterTheStrike + lastMonthsLate + services = accounts}. afterTheStrike
 * is this month's trade the accounts take next month: the sectors' goods abroad booked since this month's statements
 * were struck (Sector.pending()) and the reserve's crude not yet settled (StrategicReserve.getBoughtAbroad(),
 * getSoldAbroad()). lastMonthsLate is what this month's accounts took of last month's, read from the books: the
 * statements' goods abroad less what the sectors traded this month before their strike, and the reserve's settled
 * crude; so it is last month's afterTheStrike, which is the bridge's law across months (a harness asserts it).
 * {@link Side#gap()} is what is left, nothing when the bridge holds.
 *
 * <p>The model's thread's, between months: it reads the sectors' live ledgers. Nothing in the month reads it.
 */
public record TradeFoot(int month, Side sold, Side bought) {

    /**
     * One side of the city's trade with the world, thousands of the city's money: the partners' month, the bridge's
     * three terms, what both count alike, and the accounts' month.
     *
     * @param partners       PartnerTrade's month: the nations' figures and the trade with no partner (Snapshot)
     * @param afterTheStrike goods traded this month that the accounts take next month
     * @param lastMonthsLate goods of last month's the accounts took this month, read from the books
     * @param services       what the accounts count abroad with no good behind it, the sectors' and the city's own
     * @param inBoth         the city's own goods both count in the same month, inside partners and accounts alike
     * @param accounts       ForeignAccounts' month: getExports() or tradeImports()
     */
    public record Side(double partners, double afterTheStrike, double lastMonthsLate, double services, double inBoth,
                       double accounts) {
        /** What the bridge leaves over, accounts less the partners through the three terms; nothing when it holds. */
        public double gap() { return accounts - (partners - afterTheStrike + lastMonthsLate + services); }

        /** The goods the accounts' month holds: the partners' month moved to the accounts' window. */
        public double goods() { return partners - afterTheStrike + lastMonthsLate; }
    }

    /** The city's two months and the bridge, or null with no partner record (no world market) or no accounts. */
    public static TradeFoot of(Game g) {
        PartnerTrade.Snapshot pt = g.getPartnerTrade();
        ForeignAccounts fa = g.getForeignAccounts();
        if (pt == null || fa == null) return null;
        double ptSold = pt.noPartnerExports(), ptBought = pt.noPartnerImports();
        for (double v : pt.exportValue()) ptSold += v;
        for (double v : pt.importValue()) ptBought += v;

        double pendSold = 0, pendBought = 0, booksSold = 0, booksBought = 0, svcSold = 0, svcBought = 0;
        for (Sector s : g.getSectors().all()) {
            Sector.Ledger p = s.pending();
            for (Sector.Split x : p.sold.values()) pendSold += x.abroad;
            for (Sector.Split x : p.bought.values()) pendBought += x.abroad;
            Sector.Statement st = s.statement();
            double goodsSold = 0, goodsBought = 0;
            for (Sector.Split x : st.sold.values()) goodsSold += x.abroad;
            for (Sector.Split x : st.bought.values()) goodsBought += x.abroad;
            booksSold += goodsSold;
            booksBought += goodsBought;
            svcSold += st.exports - goodsSold;
            svcBought += st.imports - goodsBought;
        }
        StrategicReserve reserve = g.getReserve();
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        double bothBought = u.getFuelImported() + g.getHouseholdCarImports();
        svcBought += u.getUpkeepPaid() + u.getFuelFreightAbroad() + g.getPublicIpPaid() + g.getHouseholdFuelImports();   // ...the plants' outside haulage among them (PFR1)
        double laterSold = pendSold + reserve.getSoldAbroad(), laterBought = pendBought + reserve.getBoughtAbroad();
        // What the sectors traded this month before their strike is the partners' month less what comes later and what both count alike.
        Side sold = new Side(ptSold, laterSold, booksSold - (ptSold - laterSold) + reserve.getSettledExports(), svcSold, 0,
                fa.getExports());
        Side bought = new Side(ptBought, laterBought, booksBought - (ptBought - laterBought - bothBought) + reserve.getSettledImports(),
                svcBought, bothBought, fa.tradeImports());
        return new TradeFoot(pt.month(), sold, bought);
    }
}
