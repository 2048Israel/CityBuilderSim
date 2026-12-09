package ham.citybuildersim;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * KeptCheck's own bond market: native business bonds sold through BondMarket.issue, by a sector of the
 * city at the market's clearing coupon for it, until a bond page's premise holds (KBM1).
 * WHY: the bond fixtures of sections 60, 62 and 63 and of UX11's Finances in the panel found their bonds
 * on the played city's path, and on two paths (RES5's first dry run TzfBbUMG, MED4's Sk65M83w) the city
 * had none: 15 lines refused their choices. searchPagesLong tried to cause its own premise, but it copied
 * an existing bond's issuer and coupon, so on an empty market it sold nothing. Every issue here closes
 * the books in KPB1's between-month window (KeptPaperFixture.FundingWindow), at the original tolerances.
 */
final class KeptBondMarket {
    private KeptBondMarket() {}

    /** The bonds a page needs on the market that outlast its watch: section 60 opens the book of the two that fall due last, the panel IN_THE_PANEL's. */
    static final int LASTING = Math.max(2, KeptCheck.IN_THE_PANEL);

    /** The months a bond must still run to count as lasting: half a term, past every watch a bond page plays over it (62's two months, 63's SETTLED_WATCH). */
    static final int LASTS = CorporateBond.TERM_MONTHS / 2;

    /** The most issues one call sells: a market that cannot fund the premise is a red line, not an endless loop. */
    static final int MOST_ISSUES = 200;

    /** The bonds on the market that run past LASTS months. */
    static int lasting(Game g) {
        int month = g.getMonth(), n = 0;
        for (CorporateBond b : g.getBondMarket().getBonds()) if (b.remainingMonths(month) > LASTS) n++;
        return n;
    }

    /** Whether a lasting bond is held by the world or the bank and not by the fund: one the fund's hand can be sold (KF63's seller). */
    static boolean heldOutside(Game g) {
        int month = g.getMonth();
        for (CorporateBond b : g.getBondMarket().getBonds()) {
            if (b.remainingMonths(month) <= LASTS || b.city() > FundLedger.DUST) continue;
            if (b.world() > FundLedger.DUST || b.bank() > FundLedger.DUST) return true;
        }
        return false;
    }

    /** The securities the fund's Search lists with nothing asked. */
    static int listed(Game g) {
        return FundView.search(g, "", "All").size();
    }

    /** A bond page's premise: LASTING lasting bonds, one the world or the bank holds and the fund does not, and more than `listed` securities in Search. */
    static boolean holds(Game g, int listed) {
        return lasting(g) >= LASTING && heldOutside(g) && listed(g) > listed;
    }

    /**
     * The issuer: the sector with the most equity on its books that the market quotes a funded minimum-size coupon
     * (corporate bonds are the large firms' paper). Null when no sector has books and a quote.
     */
    static String issuer(Game g) {
        String best = null, top = null;
        double most = 0, largest = 0;
        double face = g.minimumIssueSize();
        for (String key : Sectors.KEYS) {
            if (g.getSectors().byKey(key) == null) continue;
            SectorBooks.SectorMonth books = g.getSectorBooks().get(key);
            if (books.isEmpty()) continue;
            if (books.equity() > largest) {
                largest = books.equity();
                top = key;
            }
            if (!(books.equity() > most) || !Double.isFinite(g.getBondMarket().quoteCoupon(key, face, 0))) continue;
            best = key;
            most = books.equity();
        }
        if (best == null && top != null) System.out.println("  KBM1: no sector has a funded quote; " + bids(g, top, face));
        return best;
    }

    /** The book a minimum-size issue by `key` would meet at its ceiling, each bidder's part, and the bank's reasons: why it fills or not. */
    static String bids(Game g, String key, double face) {
        BondMarket market = g.getBondMarket();
        BondMarket.Demand dm = market.new Demand(key, face, face, face, 0);
        double c = dm.ceiling(), companies = 0;
        for (int i = 0; i < dm.companies.length; i++) companies += dm.company(i, c);
        Bank bank = g.getBank();
        return String.format("%s's issue of %.4g at the ceiling %.4f: households %.4g (spare %.4g), world %.4g (running %b), companies %.4g,"
                        + " bank %.4g (its yield %.4f, room %.4g; equity %.4g against target %.4g, spare capital %.4g, project headroom %.4g,"
                        + " project room %.4g, insolvent %b)", key, face, c, dm.households(c), dm.householdSpare, dm.world(c), dm.running,
                companies, dm.bank(c), dm.bankYield, dm.bankRoom, bank.equity(), bank.targetEquity(), bank.spareCapital(),
                bank.projectHeadroom(), g.getEconomyManager().getBusinessDebtManager().projectRoom(), bank.isInsolvent());
    }

    /**
     * Issues until the premise holds (holds(g, listed)), each a minimum-size issue of issuer(g) at its quote; the number
     * sold. It sells nothing where the market already holds it. It stops when an issue raises nothing, or when the
     * world's and the bank's part is all that is missing and the issue gave them none.
     */
    static int cause(Game g, String at, int listed) {
        int sold = 0, before = lasting(g), listedBefore = listed(g);
        String key = holds(g, listed) ? null : issuer(g);
        while (key != null && sold < MOST_ISSUES && !holds(g, listed)) {
            CorporateBond bond = issue(g, key, at);
            if (bond == null) break;
            sold++;
            boolean outside = bond.world() > FundLedger.DUST || bond.bank() > FundLedger.DUST;
            if (!outside && !heldOutside(g) && lasting(g) >= LASTING && listed(g) > listed) break;
        }
        boolean holds = holds(g, listed);
        System.out.println("  KBM1 " + at + " at m" + g.getMonth() + ": " + sold + " native issues by " + key + "; lasting bonds "
                + before + " -> " + lasting(g) + ", one held by the world or the bank and not the fund: " + heldOutside(g)
                + ", securities listed " + listedBefore + " -> " + listed(g));
        KeptCheck.check("fixture: " + at + "'s bond market has " + LASTING + " bonds running past " + LASTS
                + " months, one the world or the bank holds and the fund does not"
                + (listed > 0 ? ", and more than " + listed + " securities listed" : "")
                + (sold > 0 ? " (" + sold + " native issues by " + key + ")" : ""), holds);
        return sold;
    }

    /**
     * A normal minimum-size issue by `key` at the market's quote, paid by native bidders, its proceeds credited
     * once as Game.sectorInvestor() credits them, and the books closed around it; null when the market quotes the
     * issuer no funded coupon (nothing is sold) or the issue raises nothing.
     */
    static CorporateBond issue(Game g, String key, String at) {
        BondMarket market = g.getBondMarket();
        Sector issuer = g.getSectors().byKey(key);
        double face = g.minimumIssueSize(), coupon = market.quoteCoupon(key, face, 0);
        if (issuer == null || !Double.isFinite(coupon)) return null;
        KeptPaperFixture.FundingWindow window = new KeptPaperFixture.FundingWindow(g, at + " native issue " + key);
        double before = issuer.getCash(), bankCash = g.getBank().getCash(), fundCash = g.getFund().getCash();
        double savings = g.getHouseholdBalance().totalSavings();
        double householdBought = market.getHouseholdsBought(), worldBought = market.getWorldBought();
        double issued = market.getIssuedFace(), costs = market.getIssuedCosts(), raised = market.getProceeds(key);
        Map<String, Double> companyCash = new LinkedHashMap<>();
        for (String sector : Sectors.KEYS) companyCash.put(sector, g.getEconomyManager().getSectorCash(sector));
        int bonds = market.getBonds().size();
        double proceeds = market.issue(new BusinessDebtManager.Plan(key, face, face, coupon, coupon, 0, coupon, coupon,
                market.issueCost(face), coupon, 0, face, face), g.getMonth());
        boolean contract = proceeds > 0 && market.getBonds().size() == bonds + 1;
        if (contract) issuer.addCash(proceeds);
        // The pools gain what the households and the world paid (MoneyAudit's "+ bonds BoughtByHouseholds" and "+ bonds
        // BoughtAbroad"); the bank's and the companies' parts and the issue's costs move between pools.
        window.fromHouseholds = market.getHouseholdsBought() - householdBought;
        window.in = window.fromHouseholds + (market.getWorldBought() - worldBought);
        window.bookings.put("+ bonds BoughtByHouseholds/fromHouseholds", window.fromHouseholds);
        window.bookings.put("+ bonds BoughtAbroad", market.getWorldBought() - worldBought);
        window.close();
        KeptCheck.check("fixture: " + at + "'s native issue raised a new contract and proceeds at m" + g.getMonth(), contract);
        if (!contract) return null;
        CorporateBond bond = market.getBonds().get(bonds);
        double cost = market.issueCost(bond.face());
        KeptCheck.check("fixture: " + at + "'s native issue funds a new normal-term contract and credits its actual proceeds once",
                market.bond(bond.id()) == bond && bond.issuer().equals(key) && bond.face() > 0 && bond.issued() == bond.face()
                && Math.abs(bond.face() - face) <= Math.max(MoneyAudit.tolerance(FundLedger.DUST, face), face * MoneyAudit.RELATIVE_TOLERANCE)
                && bond.issueMonth() == g.getMonth() && bond.remainingMonths(g.getMonth()) == CorporateBond.TERM_MONTHS
                && proceeds == bond.face() - cost && issuer.getCash() == before + proceeds
                && market.getIssuedFace() == issued + bond.face() && market.getIssuedCosts() == costs + cost
                && market.getProceeds(key) == raised + proceeds);
        boolean companiesPaid = true;
        for (var entry : companyCash.entrySet()) {
            double expected = entry.getValue() - bond.company(entry.getKey());
            if (entry.getKey().equals(key)) expected += proceeds;
            companiesPaid &= g.getEconomyManager().getSectorCash(entry.getKey()) == expected;
        }
        KeptCheck.check("fixture: " + at + "'s issued holder face has the households', bank's, companies' and world's actual cash counterparts",
                bond.held() == bond.face() && bond.city() == 0 && g.getFund().getCash() == fundCash
                && market.getHouseholdsBought() == householdBought + bond.households()
                && Math.abs(g.getHouseholdBalance().bondFaceHeld(bond.id()) - bond.households()) <= MoneyAudit.tolerance(FundLedger.DUST, bond.households())
                && Math.abs(g.getHouseholdBalance().totalSavings() - (savings - bond.households())) <= MoneyAudit.tolerance(FundLedger.DUST, savings)
                && g.getBank().getCash() == bankCash - bond.bank() + cost && bond.bankCost() == bond.bank()
                && market.getWorldBought() == worldBought + bond.world() && companiesPaid);
        System.out.println("  " + at + " native issue B:" + bond.id() + " by " + key + " at m" + g.getMonth() + ": requested " + face
                + ", sold " + bond.face() + " at " + coupon + ", proceeds " + proceeds + ", costs " + cost + ", due m" + bond.maturityMonth()
                + "; holders HH/bank/companies/world " + bond.households() + "/" + bond.bank() + "/" + bond.companiesTotal() + "/" + bond.world());
        return bond;
    }
}
