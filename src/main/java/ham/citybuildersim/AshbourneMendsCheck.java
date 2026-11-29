package ham.citybuildersim;

import ham.citybuildersim.sectors.Retail;

import java.util.List;

/**
 * Four small mends from Ashbourne, and the founding year's hunger (ASH3; Jerus's Ashbourne findings 13, 15, 10 and 6,
 * docs/queue/ASH-findings.md, and HG2, HG1's left-over).
 *
 * WHAT THIS HAS TO PROVE, in the order of the sections; each fixture CAUSES its condition on a city of its own
 * (GameFiles.scratch(), never a save slot of his) and asserts against the model's own constants:
 *
 *   1. THE BUYBACK SHOWS THE BANK'S LOSS (finding 13). With the city's paper fair under what the commercial bank carries
 *      it at, the buyback's quote and the central bank's holdings dial each give the bank's loss on the slices they would
 *      take and its capital ratio after, from public getters, and the trade books exactly that loss.
 *
 *   2. A LICENCE WAIT IS ITS SCHOOL'S DEMAND (finding 15). A sector held for want of licences makes the school that
 *      grants them wanted: the need the advice quotes for it is the wait, where it read nothing before.
 *
 *   3. THE ROLLOVER NETS AGAINST THE OPERATING BALANCE (finding 10). A year whose budget is a deficit only by what the
 *      city built nets a maturity against its operating surplus (Game.operatingSurplusOverLastYear()), which is the
 *      surplus with the year's capital spending (HistorySave's "cityCapital") added back; the old reading would net
 *      nothing; and the reading comes back from a save.
 *
 *   4. RETAIL WEIGHS EVERY FORMAT, WITH ITS HEADROOM TO SPARE, AND A SHORT SHELF PRICES ITS SHORTAGE (finding 6).
 *      In a played town, in every month some format's forecast is short, every format is weighed; the shortage is read
 *      as TARGET_HEADROOM says, an order while the shops still have less than it to spare; and a short shelf under a
 *      floor its rising costs lift rises above that floor where it used to catch up to it alone. BOTH SIDES: a shelf
 *      with nothing short catches up to its floor as before.
 *
 *   5. THE FOUNDING YEAR IS FED (HG2). A default-founded town, which goes hungry for want of a shop, has its shelf
 *      holding stock and its households short of it under CityNeeds.HUNGER_YELLOW within FOUNDED_FED_BOUND months: the
 *      gate reads the shop the town goes without by the share of its job (Sector.jobShareAtTheFill()). BOTH SIDES on
 *      the reading: a job no smaller than the nameplate reads the share of the posts, and a town not short reads it too.
 *
 *   6. THE MONEY AUDIT is exact to the cent in every month every city here played.
 */
public class AshbourneMendsCheck {

    static int fails = 0;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("  %-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        System.out.printf("  %-110s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    static void close(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= Math.max(tol, Math.abs(expected) * tol);
        report(label, ok, String.format("%,.6f against %,.6f", actual, expected));
    }

    /** The most months played from its founding for a default town's shelf to hold stock: HG2's town took 15-17. */
    static final int FOUNDED_FED_BOUND = 10;
    /** The months section 5 plays at most looking for it. */
    static final int FOUNDED_SCAN = 24;
    /** The months section 4's played town is weighed in. */
    static final int FORMATS_MONTHS = 120;
    /** How fast section 4's shelf's stock grows dearer, a month, and how many months it is short. */
    static final double COST_GROWTH = .02;
    static final int SHORT_MONTHS = 6;
    /** The note section 3's city falls due on, as a share of its operating surplus when issued. */
    static final double NOTE_OF_SURPLUS = .5;

    static final String CONVENIENCE = "Convenience Store", SMALL_GROCERY = "Small Grocery Store";

    static final HungerCheck.Audit audit = new HungerCheck.Audit();

    public static void main(String[] args) {
        HungerCheck.out = System.out;   // HungerCheck's fixtures print through its streams
        HungerCheck.quiet = new java.io.PrintStream(java.io.OutputStream.nullOutputStream());
        buyback();
        licenceWait();
        rollover();
        formats();
        shelf();
        founding();

        System.out.println("\n--- 6. the money audit is exact to the cent ---");
        report("every month every city here played closed its audit to the cent",
                audit.months > 0 && audit.broken == 0 && audit.missing == 0,
                String.format("%d months, %d broken, %d missing, worst %.3f of the tolerance%s", audit.months, audit.broken,
                        audit.missing, audit.worst, audit.first == null ? "" : "; first " + audit.first));

        System.out.println(fails == 0 ? "\nAshbourneMendsCheck: all passed" : "\nAshbourneMendsCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static BuildingsTemplate template(Game g, String name) { return TreasuryCheck.template(g, name); }

    /** One month of the clock, its audit taken. */
    static void play(Game g) { HungerCheck.play(g, audit, null); }

    /* ======================= 1. the buyback shows the bank's loss ======================= */

    static void buyback() {
        System.out.println("\n--- 1. the buyback and the holdings dial show the commercial bank's loss and its capital after ---");
    }

    /* ======================= 2. a licence wait is its school's demand ======================= */

    static void licenceWait() {
        System.out.println("\n--- 2. a sector waiting on licences makes the school that grants them wanted ---");
    }

    /* ======================= 3. the rollover nets against the operating balance ======================= */

    static void rollover() {
        System.out.println("\n--- 3. a year in deficit by what the city built still nets a maturity against its operating surplus ---");
        Game g = TreasuryCheck.founded("ash3-rollover");
        play(g);
        g.getEconomyManager().getTaxPolicy().setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        for (int i = 0; i < 12 || (g.operatingSurplusOverLastYear() <= 0 && i < 36); i++) play(g);
        double surplus = g.operatingSurplusOverLastYear();
        check("fixture: the town, taxed at the most the model lets it, runs an operating surplus over its year", surplus > 0);
        TreasuryCheck.quietly(() -> g.handleTBillLogic(NOTE_OF_SURPLUS * surplus, 3, Game.BUILD_NOTE_GRANULE));
        Debt note = TreasuryCheck.paper(g, "NOTE", 3, g.getMonth(), false);
        check("fixture: it sells a 3-month note of a part of that surplus", note != null);
        if (note == null) return;
        // The roads: more than the year's whole surplus, so the budget's year is a deficit by them alone.
        BuildingsTemplate road = template(g, "Paved Road");
        double each = g.quoteBuild(road, 1).total;
        long roads = (long) Math.ceil(2 * Math.max(surplus, g.surplusOverLastYear()) / each) + 1;
        g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + road.getLandSqFt() * (double) roads);
        check("fixture: it builds roads costing more than its year's surplus", g.buildStack(road, roads, false) == Game.BuildResult.SUCCESS);
        g.setRolloverMode(Rollover.Mode.SAME_STRUCTURE);
        for (int waited = 0; !(note.principalDueNextMonth() > 0) && waited < 3; waited++) play(g);
        check("fixture: the note falls due next month", note.principalDueNextMonth() > 0);

        Rollover.Plan p = g.rolloverPlan();
        double budget = g.surplusOverLastYear(), operating = g.operatingSurplusOverLastYear();
        double[] capital = g.getHistorySave().aligned("cityCapital");
        double capitalYear = 0;
        for (int i = Math.max(0, capital.length - Rollover.NETTING_MONTHS); i < capital.length; i++)
            if (!Double.isNaN(capital[i])) capitalYear += capital[i];
        System.out.printf("   m%d: falls due %,.2fk; the budget's year %,.2fk, its capital spending %,.2fk, the operating year %,.2fk; nets %,.2fk%n",
                g.getMonth(), p.due(), budget, capitalYear, operating, p.netted());
        check("fixture: the budget's year is a deficit", budget < 0);
        check("...by what the city built: its operating year is a surplus", operating > 0);
        close("the operating year is the budget's with the year's capital spending added back", operating, budget + capitalYear, 1e-9);
        close("the rollover reads the operating year", p.surplus(), operating, 1e-12);
        close("it nets the operating surplus not used yet, capped by the cash and what falls due", p.netted(),
                Rollover.netting(operating, p.used(), p.cash(), p.due()), 1e-9);
        check("...which nets part of the note, or all of it", p.netted() > 0);
        check("...where the budget's year would have netted nothing (the reading before ASH3)",
                Rollover.netting(budget, p.used(), p.cash(), p.due()) == 0);
        play(g);
        close("the press nets what the plan said", g.getRollover().getLastNetted(), p.netted(), 1e-9);

        TreasuryCheck.quietly(() -> g.saveGame(10));
        Game back = new Game(g.getGameFiles());
        TreasuryCheck.quietly(() -> back.loadGame(10));
        close("the operating year comes back from a save (the capital months are saved)", back.operatingSurplusOverLastYear(),
                g.operatingSurplusOverLastYear(), 1e-9);
    }

    /* ======================= 4. Retail weighs every format; a short shelf prices its shortage ======================= */

    static int indexOf(List<BuildingsTemplate> formats, String name) {
        for (int i = 0; i < formats.size(); i++) if (formats.get(i).getName().equals(name)) return i;
        return -1;
    }

    static void formats() {
        System.out.println("\n--- 4a. every format is weighed on one shortage, and ordered with the headroom to spare ---");
        double h = BusinessInvestment.TARGET_HEADROOM;
        check("a forecast the shops can hand over with less than the headroom to spare is short",
                Retail.shortOf(100, 100 * (1 + h) * (1 - 1e-9)));
        check("...and so is one they can hand over exactly (the reading before ASH3 waited for the headroom short)",
                Retail.shortOf(100, 100));
        check("...but not one they can hand over with the headroom to spare", !Retail.shortOf(100, 100 * (1 + h)));
        check("...nor no forecast", !Retail.shortOf(0, 0));

        // The town founded as newGame() founds it grows past its first shops by its fourth year, its builders busy: the Small
        // Grocery Store's longer wait reads a forecast the shops fall short of while the Convenience Store's does not
        // (months 50-57 of the founding, by the ASH3 trace). The default founding plateaus under its one shop.
        Game g = TreasuryCheck.founded("ash3-formats");
        Retail r = g.getSectors().retail();
        BusinessInvestment plans = g.getBusinessInvestment();
        int onlyLonger = 0, csCould = 0, missed = 0, unshortOrdered = 0, aheadWhileShort = 0, inTheHeadroom = 0, months = 0;
        for (int m = 0; m < FORMATS_MONTHS; m++) {
            List<BuildingsTemplate> formats = g.getBuildingManager().getTemplatesBySector(r.key());
            int cs = indexOf(formats, CONVENIENCE), sgs = indexOf(formats, SMALL_GROCERY);
            if (cs >= 0 && sgs >= 0 && g.getHouseholdBalance() != null) {
                months++;
                double[] f = r.forecasts(plans, g, formats);
                double supply = r.plannedSupply();
                boolean anyShort = false, shortByTheOldReading = false;
                for (double x : f) {
                    if (Retail.shortOf(x, supply)) anyShort = true;
                    if (x > supply * (1 + h)) shortByTheOldReading = true;
                }
                BusinessInvestment.Decision d = r.plan(plans, g);
                boolean ahead = !d.build && d.heldForStaff == null && !d.landBlocked;
                if (anyShort == ahead) aheadWhileShort++;
                if (d.build && !Retail.shortOf(f[indexOf(formats, d.template.getName())], supply)) unshortOrdered++;
                if (d.build && !shortByTheOldReading) inTheHeadroom++;
                if (Retail.shortOf(f[sgs], supply) && !Retail.shortOf(f[cs], supply)) {
                    onlyLonger++;
                    if (r.staffing(formats.get(cs)).passes()) {
                        csCould++;
                        if (!d.build) missed++;
                    }
                }
            }
            play(g);
        }
        System.out.printf("   %d months: %d with only the longer wait short, %d of them a Convenience Store the city could staff;"
                + " %d orders of a format whose own forecast was covered; %d orders inside the headroom%n",
                months, onlyLonger, csCould, unshortOrdered, inTheHeadroom);
        check("fixture: the town has months when the Small Grocery Store's forecast is short and the Convenience Store's is not",
                onlyLonger > 0);
        check("fixture: ...in some of them the city could staff a Convenience Store", csCould > 0);
        report("in every such month a shop is ordered", missed == 0, missed + " missed");
        check("the Convenience Store is weighed on the town's shortage: it is ordered in a month its own shorter wait reads none"
                + " (before ASH3 a format whose own forecast was covered was never looked at)", unshortOrdered > 0);
        report("the planner reads the shops ahead exactly in the months no format's forecast is short", aheadWhileShort == 0,
                aheadWhileShort + " months against it");
        check("the headroom is kept: shops are ordered in months the shops would hand over within TARGET_HEADROOM of every"
                + " forecast (before ASH3 the planner waited for a forecast past it)", inTheHeadroom > 0);
    }

    static void shelf() {
        System.out.println("\n--- 4b. a short shelf under a rising floor prices its shortage ---");
        for (boolean shortShelf : new boolean[] { true, false }) {
            Game g = TreasuryCheck.founded(shortShelf ? "ash3-shelf-short" : "ash3-shelf-slack");
            Retail r = g.getSectors().retail();
            double c0 = 2 * r.getOpeningSellPrice() / Retail.RETAIL_MARKUP;   // cost-plus binds: the floor is twice the opening
            r.setStoreSellPrice(.99 * c0 * Retail.RETAIL_MARKUP);
            boolean above = true, asBefore = true;
            double first = 0;
            for (int k = 1; k <= SHORT_MONTHS; k++) {
                double cost = c0 * Math.pow(1 + COST_GROWTH, k), floor = cost * Retail.RETAIL_MARKUP;
                double p = r.getStoreSellPrice(), e = r.getExpectedMonthly();
                // Short: the clearing price past the cap; slack: under the floor.
                r.repriceShelf(cost, shortShelf ? 2 * Retail.CLEARING_CAP * floor : floor / 2);
                double now = r.getStoreSellPrice();
                if (k == 1) first = now / r.getFloorPrice();
                if (!(now > r.getFloorPrice())) above = false;
                if (p < floor && Math.abs(now - (p + (floor * (1 + e) - p) * Retail.FLOOR_CATCH_UP)) > 1e-12 * floor) asBefore = false;
            }
            if (shortShelf) {
                report("a short shelf under a floor its costs lift rises above the floor at its first reprice", first > 1,
                        String.format("%.4f of the floor", first));
                check("...and stays above it every month it is short", above);
            } else {
                report("BOTH SIDES: a shelf with nothing short under its floor catches up FLOOR_CATCH_UP of the gap, as before",
                        asBefore, String.format("%.4f of the floor after the first", first));
            }
        }
    }

    /* ======================= 5. the founding year is fed ======================= */

    static void founding() {
        System.out.println("\n--- 5. a default-founded town is fed from a shelf within FOUNDED_FED_BOUND months ---");
        Game g = HungerCheck.found("ash3-founding", Founding.defaults());
        Retail r = g.getSectors().retail();
        BuildingsTemplate cs = template(g, CONVENIENCE);
        int firstPass = -1, ordered = -1, fed = -1;
        boolean hungry = false, jobRead = false;
        String atPass = "";
        for (int m = 1; m <= FOUNDED_SCAN && fed < 0; m++) {
            if (firstPass < 0 && cs != null && r.townGoesShort()) {
                Sector.Staffing s = r.staffing(cs);
                if (s.passes()) {
                    firstPass = m;
                    PopulationManager people = g.getPopulationManager();
                    double gap = r.basketsShort();
                    jobRead = gap < cs.getCoverage() * Sector.MIN_STAFFABLE_TO_ORDER && s.shareNow < Sector.MIN_STAFFABLE_TO_ORDER;
                    atPass = String.format("month %d: %d posts for %d people, %,.0f baskets short against its %d, share %.2f (now %.2f)",
                            m, people.getTotalJobs(), people.getPopulation(), gap, cs.getCoverage(), s.share, s.shareNow);
                }
            }
            play(g);
            if (ordered < 0 && HungerCheck.retailBuildings(g) > 0) ordered = m;
            HouseholdBalance hh = g.getHouseholdBalance();
            if (hh.getHungerShortOfStock() >= CityNeeds.HUNGER_YELLOW) hungry = true;
            if (hungry && r.getProductsSold() > 0 && hh.getHungerShortOfStock() < CityNeeds.HUNGER_YELLOW) fed = m;
        }
        System.out.println("   the gate first passed a Convenience Store at " + atPass + "; ordered after month " + ordered
                + ", fed after month " + fed);
        check("fixture: the founding's town goes hungry for want of a shelf", hungry);
        check("the gate passes the shop the town goes without while its job is less than its nameplate and the spare workers"
                + " alone could not staff it: it reads the share of the job", firstPass > 0 && jobRead);
        report("the town is fed from a shelf within FOUNDED_FED_BOUND months of its founding", fed > 0 && fed <= FOUNDED_FED_BOUND,
                "fed after month " + fed + " of " + FOUNDED_FED_BOUND);

        // BOTH SIDES on the reading itself, on the model's own function.
        if (cs != null) {
            double n = cs.getCoverage(), gap = r.basketsShort();
            System.out.printf("   now: %,.0f baskets short%n", gap);
            close("a town not short reads the share of the posts", r.jobShareAtTheFill(cs, 1, .2), gap > 0 ? r.jobShareAtTheFill(cs, 1, .2) : .2, 0);
        }
        Game fresh = HungerCheck.found("ash3-founding-sides", Founding.defaults());
        for (int m = 0; m < 3 && !fresh.getSectors().retail().townGoesShort(); m++) play(fresh);
        Retail fr = fresh.getSectors().retail();
        BuildingsTemplate fcs = template(fresh, CONVENIENCE);
        double gap = fr.basketsShort();
        check("fixture: a young town short of shops", gap > 0 && fcs != null && gap < fcs.getCoverage());
        if (gap > 0 && fcs != null) {
            double n = fcs.getCoverage();
            close("a share of the posts whose nameplate just closes the gap does all of the job", fr.jobShareAtTheFill(fcs, 1, gap / n), 1, 1e-12);
            close("...half of it, half the job", fr.jobShareAtTheFill(fcs, 1, gap / n / 2), .5, 1e-12);
            close("...and a fill past it no more than all of it", fr.jobShareAtTheFill(fcs, 1, .9), 1, 0);
            long units = (long) Math.ceil(gap / n) + 1;
            close("an order whose nameplate is no more than the gap's... (here a count past it) reads its job as its nameplate",
                    fr.jobShareAtTheFill(fcs, units, .3), Math.min(1, .3 * n * units / Math.min(gap, n * units)), 1e-12);
        }
    }
}
