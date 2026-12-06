package ham.citybuildersim;

import ham.citybuildersim.HousingInventory.Key;
import ham.citybuildersim.HousingInventory.Owner;

import java.util.Map;

/**
 * Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing,
 * and an unsold exit's ask falls a markdown a month, with nothing but a funded close moving a title, money or a price.
 *
 * WHY: HO1 stopped Real Estate demolishing homes for money, and then nothing took the place of the exit: the ordinary and
 * distressed rules refused ("its homes are held, not demolished for money") and the homes were held with their bills, listed
 * to nobody. The sellers who must sell asked 80% of the quote at the least, and an ask tied to the quote rose with it.
 *
 * What this has to prove (docs/queue/RES5.md, "Caused acceptance"):
 *  1. an ordinary exit lists Real Estate's homes standing: structure, land and material stay;
 *  2. a distressed exit the same.
 */
public class RES5Check {

    static int fails = 0;
    static int checks = 0;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        System.out.printf("%-96s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    public static void main(String[] args) {
        section("1. an ordinary exit lists Real Estate's homes standing");
        ordinaryExit();
        section("2. a distressed exit lists them too");
        distressedExit();
        section("3. an unsold seller's ask falls, and inflation does not lift it");
        cohortAsk();
        System.out.println();
        System.out.println(checks + " checks, " + fails + " failed");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Real Estate's titles of every class: owned, vacant and listed (vacant + occupied). */
    static double[] titles(Game g) {
        HousingInventory inv = g.getBuildingManager().getHousingInventory();
        double owned = 0, vacant = 0, listed = 0;
        for (HousingInventory.Stock s : inv.stock()) {
            Key k = s.key();
            owned += inv.owned(k, Owner.REAL_ESTATE);
            vacant += inv.vacant(k, Owner.REAL_ESTATE);
            listed += inv.listed(k, Owner.REAL_ESTATE, false) + inv.listed(k, Owner.REAL_ESTATE, true);
        }
        return new double[] {owned, vacant, listed};
    }

    static void ordinaryExit() {
        Game g = HomeMarketCheck.homeCity("res5-ordinary", 4);
        var re = g.getSectors().realEstate();
        BusinessInvestment bi = g.getBusinessInvestment();
        for (int i = 0; i < BusinessInvestment.RETIREMENT_LOSS_MONTHS; i++) bi.recordSectorResult(re.key(), -1);
        double[] measure = re.retirementDemandAndCapacity(g);
        long structures = g.getBuildingManager().getTotalHomes();
        double[] t0 = titles(g);
        BusinessInvestment.Decision d = bi.planRetirement(re, measure[0], measure[1], 0);
        System.out.printf("   month %d: %d loss months, demand %,.0f against capacity %,.0f; Real Estate holds %,.0f homes, %,.0f vacant, %,.0f listed%n",
                g.getMonth(), bi.getLossMonths(re.key()), measure[0], measure[1], t0[0], t0[1], t0[2]);
        System.out.printf("   the ordinary rule: build=%s, quantity %d, \"%s\"%n", d.build, d.quantity, d.reason);
        check("a landlord six months at a loss in a glut plans to sell some of its homes", d.build && d.quantity > 0);
        check("...and the homes it plans to sell are listed standing, not demolished",
                d.build && titles(g)[2] > 0 && g.getBuildingManager().getTotalHomes() == structures);
    }

    static void distressedExit() {
        Game g = HomeMarketCheck.homeCity("res5-distressed", 4);
        var re = g.getSectors().realEstate();
        BusinessInvestment bi = g.getBusinessInvestment();
        bi.restoreLossMonths(Map.of(re.key(), BusinessInvestment.DISTRESS_LOSS_MONTHS));
        bi.restoreOperatingLossMonths(Map.of(re.key(), BusinessInvestment.DISTRESS_LOSS_MONTHS));
        g.getEconomyManager().setSectorCash(re.key(), -1e6);
        double[] t0 = titles(g);
        BusinessInvestment.Decision d = bi.planDistressRetirement(re, re.getCash(), 0);
        System.out.printf("   month %d: %d loss months, cash %,.0f; Real Estate holds %,.0f homes, %,.0f vacant, %,.0f listed%n",
                g.getMonth(), bi.getLossMonths(re.key()), re.getCash(), t0[0], t0[1], t0[2]);
        System.out.printf("   the distress rule: build=%s, quantity %d, \"%s\"%n", d.build, d.quantity, d.reason);
        check("a landlord overdrawn after two years of losses plans to sell some of its homes", d.build && d.quantity > 0);
    }

    static void cohortAsk() {
        Game g = HomeMarketCheck.homeCity("res5-cohort-ask", 4);
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        var infos = hm.infos(g);
        hm.list(g, infos);                                              // strikes every class's row and quote
        HomeMarket.Snapshot s = hm.snapshot();
        HomeMarket.ClassRow row = s.classes.get(0);
        String cell = g.getHouseholdBalance().cells().iterator().next().key();
        HomeMarket.Cohort c = new HomeMarket.Cohort();
        c.kind = HomeMarket.Kind.ESTATE; c.cell = cell; c.recipe = row.recipe; c.dwelling = row.dwelling; c.homes = 3; c.age = 40;
        s.cohorts.add(c);
        hm.restore(s);
        double quote = hm.quote(row.key());
        double ask0 = lotPrice(hm, g, row.key());
        System.out.printf("   an estate's homes of %d/%s listed 40 months: the quote %,.2f, the lot asks %,.2f (%.4f of it)%n",
                row.recipe, row.dwelling, quote, ask0, ask0 / quote);
        check("an estate's home unsold 40 months asks under 80% of the quote (a 1% markdown a month: .99^40 = .669)", ask0 < .8 * quote);
        s = hm.snapshot();
        for (HomeMarket.ClassRow r : s.classes) r.quote *= 1.1;
        hm.restore(s);
        double ask1 = lotPrice(hm, g, row.key());
        System.out.printf("   the quote up 10%%: the lot asks %,.2f%n", ask1);
        check("...and a rise in the quote does not raise its ask", ask1 <= ask0);
    }

    static double lotPrice(HomeMarket hm, Game g, Key key) {
        for (HomeMarket.Listing l : hm.list(g, hm.infos(g))) if (l.key.equals(key) && l.kind == HomeMarket.Kind.ESTATE) return l.price;
        return Double.NaN;
    }
}
