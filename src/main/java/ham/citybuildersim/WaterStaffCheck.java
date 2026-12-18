package ham.citybuildersim;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A town short of water is sold its works for the staff it can get, and the builder's line says why nothing more is ordered: the
 * works on site and when they open, the posts nobody is there to fill, the fresh water spent, or no order due yet - each once, and
 * none of them for another (AutoBuilder, WHY NOTHING IS ORDERED).
 * WHY (SW1, 2026-11-30). OA1's trace found the ensemble's ZERO_HOT seed 6 at 39% to 44% of its water for 24 months, $1M in the
 * treasury, the builder's line each month "no building the city could staff would move it now", and the brief read it as the staffing
 * test refusing every water card. It refused none: in every one of those months a Water Treatment Plant was on site, its posts 88% to
 * 99% filled, and the builders took two years over it. The outcome was AHEAD, and AHEAD was given NOTHING's words, for every measure
 * the pass steps. (docs/queue/SW1-notes.md has the figures, and what real waterworks do about their staff.)
 * What this has to prove:
 * 1. The finding, caused and played: a town on its founding wells, its mills drawing past what warrants the first works. The pass
 *    orders the works; every month until they open in which the pass orders no more and the town is short, the line names the works on
 *    site and when, one line for water and one notice in the inbox, and never the staff.
 * 2. The line's figure: the works on site, and the builders' own months to its opening; with no site output, that instead.
 * 3. Short of labour, not without: no college or university graduate and half the rest's posts filled. The test reads the plant's own
 *    posts at the city's fill, the works are ordered, and what the advice said they would deliver is what the model delivers with them
 *    standing at that fill.
 * 4. Without labour: nobody for any of its posts. Nothing is ordered with the treasury full, and the line says the staff, once, in the
 *    pass and in the inbox, a second month's notice the same one.
 * 5. Nothing the treasury cannot pay: the same town and labour as 3, half the works' cost and the debt limit shut. Nothing ordered,
 *    nothing borrowed, and the line is the money's.
 * 6. Nothing to do with labour: the fresh water all treated in a city with no sea says the fresh water and the sea, whoever is there
 *    to staff it; with sea, the pass orders the works that treats the sea, and with nobody to staff that one the line names it; a
 *    measure some building would move with no order due says that.
 * 7. The grid's line once: a month in which a plant's order steps the wires first (PW9-G) and they are already on site, the grid's own
 *    step says why nothing is ordered, and nothing else does.
 * 8. A highway and a street on site together (REV-SW1): the through traffic's line names and counts the highway alone, whose months
 *    it gives, the street opening before it; a street alone on site is not a works it waits for.
 */
public final class WaterStaffCheck {
    static final PrintStream out = System.out;
    static int fails;

    static void check(String words, boolean condition) {
        out.println(words + (condition ? " OK" : " FAIL"));
        if (!condition) fails++;
    }

    static boolean near(double a, double b) {
        return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.max(Math.abs(a), Math.abs(b)));
    }

    static final BuildAdvice.Measure WATER = BuildAdvice.Measure.of(BuildAdvice.Kind.WATER);
    static final String PLANT = "Water Treatment Plant";
    static final String DESALINATION = "Desalination Plant";
    static final String STAFF = "could staff";

    /** The mills the town's first works are to serve: two draw 23,200 units, over the 18,000 that warrant a first Water Treatment Plant (BuildAdvice.FIRST_WORK_SHARE) and past the 8,000 the founding wells give. */
    static final int MILLS = 2;

    /** The money the fixture stands the mills on: over what two cost at any of its towns' prices. */
    static final double MILLS_CASH = 1e9;

    /** The depots the town builds with: so many that a first works is 27 months on site, as the finding's were two years. */
    static final String DEPOTS = "10";

    /** The most months the finding is played for: past the two years the finding's works took. */
    static final int MONTHS = 60;

    /** The fewest months the town has to wait on its works for the finding to be caused. */
    static final int WAITED = 12;

    /** The most months the wires' town is played for: past the months its plants' orders step the wires already on site. */
    static final int WIRES_MONTHS = 16;

    /** The share of the posts below a college graduate's that the short town's people can fill. */
    static final double SHARE_FILLED = .5;

    /** WorksFinanceCheck's town on its founding wells alone: no treatment plant, MILLS Pulp Mills, its streets ahead of their load, DEPOTS depots; its builder on, its treasury full and no debt to be had. */
    static Game town(Path root, String name) {
        List<String[]> works = new ArrayList<>();
        for (String[] w : WorksFinanceCheck.TOWN_WORKS) {
            if (w[0].equals(PLANT)) continue;
            if (w[0].equals("Paved Road")) works.add(new String[] { w[0], Integer.toString(AskProceedsCheck.PAVED_ROADS) });
            else if (w[0].equals("Construction Depot")) works.add(new String[] { w[0], DEPOTS });
            else works.add(w);
        }
        Game g = WorksFinanceCheck.founded(root, name, works.toArray(new String[0][]));
        // The mills are past what the founding's treasury buys: stood on money of the fixture's, and their draw struck.
        g.setCashForTest(MILLS_CASH);
        EssentialWorksCheck.quietly(() -> g.buildStack(g.getBuildingManager().getTemplateByName("Pulp Mill"), MILLS, true));
        g.setCashForTest(Founding.WEALTHY_CASH);
        strike(g);
        g.getAutoBuilder().setDebtLimit(0, null);
        g.getAutoBuilder().setCashAnyway(true, null);
        g.getAutoBuilder().setOn(true, null);
        return g;
    }

    /** One mill instead of two: short on the wells, below the first-works share today, with room for demand to grow (SW3). */
    static Game openingTown(Path root, String name) {
        Game g = town(root, name);
        BuildingManager bm = g.getBuildingManager();
        bm.getStack(bm.getTemplateByName("Pulp Mill")).removeQuantity(MILLS - 1);
        EssentialWorksCheck.capGrowth(g, 2);
        strike(g);
        long p = g.getPopulationManager().getPopulation();
        g.getBusinessInvestment().restorePopulationHistory(List.of(p / 2, p));
        return g;
    }

    /** A caused growing town orders below today's first-work share and observes the physical Water alert (SW3). */
    static void firstAtOpening(Path root) {
        reviewPendingWarrant(root);
        out.println("--- 9. the first water works is ordered for the demand at its quoted opening (SW3) ---");
        Game g = openingTown(root, "sw3-opening");
        double demand = water(g)[1], threshold = BuildAdvice.FIRST_WORK_SHARE * BuildAdvice.built(g, WATER, plant(g));
        double lead = g.quoteBuild(plant(g), 1).months;
        double atOpening = BuildAdvice.supplyDemand(g, WATER, Map.of(),
                new BuildAdvice.Ahead(lead, g.getBusinessInvestment().growthFactor(lead), 0))[1];
        out.printf("   today %.1f, threshold %.1f, opening %.2f months, demand then %.1f%n", demand, threshold, lead, atOpening);
        check("fixture: short on the founding wells, no works, below the share today and above it at opening",
                served(g) < 1 && standing(g) == 0 && onSite(g) == 0 && demand < threshold && atOpening > threshold
                        && Double.isFinite(lead) && lead > 0);
        check("the first works is warranted at its opening", BuildAdvice.warranted(g, WATER));
        check("the advice reads today's shortage and the alert agrees",
                BuildAdvice.lacksNow(g, WATER) && g.getAlerts().view(g).of(Alerts.Kind.WATER) != null);
        BuildAdvice.Suggestion card = BuildAdvice.suggestFor(g, null, WATER, g.getCash(), g.getLandManager().getAvailableSqFt());
        pass(g);
        AutoBuilder.Step first = step(g);
        check("the card and the automatic player both order the works before today's share is reached",
                card != null && first != null && first.ordered() > 0 && onSite(g) > 0);
        int played = 0;
        while (standing(g) == 0 && played < MONTHS) {
            EssentialWorksCheck.quietly(g::toggleNextMonth);
            played++;
        }
        out.printf("   works opened after %d played month(s)%n", played);
        check("the order is observed opening in the played town", standing(g) > 0 && played > 0);
    }

    static BuildingsTemplate plant(Game g) {
        return g.getBuildingManager().getTemplateByName(PLANT);
    }

    static long standing(Game g) {
        BuildingsStacks s = g.getBuildingManager().getStack(plant(g));
        return s == null ? 0 : s.getQuantity();
    }

    static long onSite(Game g) {
        BuildingsStacks s = g.getBuildingManager().getStack(plant(g));
        return s == null ? 0 : s.getUnderConstruction();
    }

    static double[] water(Game g) {
        return BuildAdvice.supplyDemand(g, WATER, Map.of());
    }

    static double served(Game g) {
        double[] sd = water(g);
        return sd[1] > 0 ? sd[0] / sd[1] : 1;
    }

    static List<String> lines(Game g, BuildAdvice.Measure m) {
        List<String> l = new ArrayList<>();
        for (String h : g.getAutoBuilder().held()) if (h.startsWith(m.label() + ":")) l.add(h);
        return l;
    }

    /** The inbox's live notice of what holds the builder back, its body one line. */
    static String notice(Game g) {
        Notice n = g.getInbox().live("autobuild");
        return n == null ? "" : String.join(" ", n.getBody()).replaceAll("\\s+", " ");
    }

    static int count(String text, String part) {
        int n = 0;
        for (int at = text.indexOf(part); at >= 0; at = text.indexOf(part, at + 1)) n++;
        return n;
    }

    static void pass(Game g) {
        EssentialWorksCheck.quietly(() -> g.getAutoBuilder().pass(g));
    }

    static AutoBuilder.Step step(Game g) {
        return EssentialWorksCheck.step(g, WATER);
    }

    static void stands(Game g) {
        double[] sd = water(g);
        check(String.format("fixture: the town stands on its founding wells (no %s standing or on site) and is short: %,.0f of %,.0f units, %.0f%% served",
                        PLANT, sd[0], sd[1], served(g) * 100),
                sd[0] < sd[1] && onSite(g) == 0 && standing(g) == 0);
        check("fixture: its first works is warranted (the demand at " + BuildAdvice.FIRST_WORK_SHARE + " of a " + PLANT + "'s or over)",
                BuildAdvice.warranted(g, WATER));
    }

    /** The city's people made short: no college or university graduate, and for the posts below them `share` of the people those posts want. */
    static void labour(Game g, double share) {
        PopulationManager p = g.getPopulationManager();
        double[] heads = p.getSkilledHeads();
        heads[WageBand.COLLEGE.ordinal()] = 0;
        heads[WageBand.UNIVERSITY.ordinal()] = 0;
        long[] jobs = g.getJobs();
        double none = 0, diploma = 0;
        for (JobType j : JobType.values()) {
            if (WageBand.of(j) == WageBand.NONE) none += jobs[j.ordinal()];
            if (WageBand.of(j) == WageBand.DIPLOMA) diploma += jobs[j.ordinal()];
        }
        heads[WageBand.DIPLOMA.ordinal()] = share * diploma;
        p.restoreWorkforce(Math.round(share * (none + diploma)));
        strike(g);
    }

    /** The utilities as the month strikes them: the posts standing, the fill the city's have now, what is made at it, and the water it settles. */
    static void strike(Game g) {
        ServicesManager s = g.getServicesManager();
        s.updateServiceWages(g.getPopulationManager().getWagesPerType());
        s.updateJobFillRate(g.getPopulationManager().getJobFillRate());
        s.updateServices();
        g.settleWater();
    }

    /** The share of a new plant's posts the city's people fill. */
    static double postsFill(Game g) {
        double[] fill = g.getPopulationManager().getJobFillRate();
        NewUnit u = NewUnit.of(g, plant(g), 1);
        long[] crew = StackCrew.opening(g, u, 1);
        double posts = 0, filled = 0;
        for (int i = 0; i < crew.length; i++) {
            posts += crew[i];
            filled += crew[i] * fill[i];
        }
        return filled / posts;
    }

    static void theFinding(Path root) {
        out.println("--- 1. the finding, caused and played: the first works on site for months, and what the builder says of it ---");
        Game g = town(root, "sw1-finding");
        stands(g);
        int ahead = 0, said = 0, oneLine = 0, staffWords = 0, oneNotice = 0, doubled = 0, months = 0;
        long ordered = 0;
        double least = 1, most = 0;
        TreeMap<String, Integer> others = new TreeMap<>(), twice = new TreeMap<>();
        String first = null, last = null;
        for (; months < MONTHS && standing(g) == 0; months++) {
            EssentialWorksCheck.quietly(g::toggleNextMonth);
            AutoBuilder.Step s = step(g);
            ordered += s == null ? 0 : s.ordered();
            TreeMap<String, Integer> per = new TreeMap<>();
            for (String h : g.getAutoBuilder().held()) {
                String of = h.indexOf(':') < 0 ? h : h.substring(0, h.indexOf(':'));
                per.merge(of, 1, Integer::sum);
                if (!of.equals("Water") && h.contains(STAFF)) others.merge(of, 1, Integer::sum);
            }
            for (Map.Entry<String, Integer> e : per.entrySet()) if (e.getValue() > 1) { doubled++; twice.merge(e.getKey(), 1, Integer::sum); }
            if (s == null || s.outcome() != AutoBuilder.Outcome.AHEAD || onSite(g) < 1 || !(served(g) < 1)) continue;
            ahead++;
            List<String> l = lines(g, WATER);
            if (l.size() == 1) oneLine++;
            String line = l.isEmpty() ? "" : l.get(0);
            if (first == null) first = line;
            last = line;
            if (line.contains(PLANT + " on site") && line.contains("opening in about")) said++;
            if (line.contains(STAFF)) staffWords++;
            if (count(notice(g), "Water:") == 1 && notice(g).contains(PLANT + " on site")) oneNotice++;
            least = Math.min(least, served(g));
            most = Math.max(most, served(g));
        }
        out.printf("   played %d month(s), %d ordered; %d month(s) short with the works on site and nothing more ordered, %.0f%% to %.0f%% served%n",
                months, ordered, ahead, least * 100, most * 100);
        out.println("   first: " + first);
        out.println("   last:  " + last);
        out.println("   other measures' lines that say the staff: " + others + "; said twice in a month: " + twice);
        check("fixture: the town waits " + WAITED + " months or more on its works, short (" + ahead + " months)", ahead >= WAITED && most < 1);
        check("the works were ordered", ordered > 0);
        check("EVERY ONE OF THOSE MONTHS THE LINE NAMES THE WORKS ON SITE AND WHEN (" + said + " of " + ahead + ")", said == ahead);
        check("...and never the staff (" + staffWords + ")", staffWords == 0);
        check("...one line a month for water (" + oneLine + ")", oneLine == ahead);
        check("...one paragraph of it in the inbox's one live notice (" + oneNotice + ")", oneNotice == ahead);
        check("...and no measure is said twice in any of the months played (" + doubled + ")", doubled == 0);
        check("no other measure's line says the staff either, its posts having people " + others, others.isEmpty());
    }

    static void theFigure(Path root) {
        out.println("--- 2. the line's figure: the works on site, and the builders' months to its opening ---");
        Game g = town(root, "sw1-figure");
        stands(g);
        pass(g);
        long site = onSite(g);
        check("fixture: one pass orders the works (" + site + " on site)", site > 0);
        // No money for anything else, so nothing is ordered after water's step that would share the builders with the works.
        g.setCashForTest(0);
        int logged = g.getAutoBuilder().log().size();
        pass(g);
        AutoBuilder.Step s = step(g);
        check("fixture: the next orders nothing, and water's outcome is AHEAD", s != null && s.ordered() == 0
                && s.outcome() == AutoBuilder.Outcome.AHEAD && onSite(g) == site && g.getAutoBuilder().log().size() == logged);
        long n = Math.round(Math.ceil(g.getBuildingManager().siteUnitMonths(plant(g), 1, g.getBuildingOutputAtEveryPost())));
        String want = String.format("Water: %.0f%% served; nothing more is ordered while %,d %s on site %s to cover it, %s in about %,d month%s.",
                served(g) * 100, site, PLANT, site == 1 ? "is" : "are", site == 1 ? "opening" : "the first opening", n, n == 1 ? "" : "s");
        List<String> l = lines(g, WATER);
        out.println("   said: " + l);
        check("the line is the town's: " + want, l.equals(List.of(want)));
        check("...the works' posts have people (" + String.format("%.0f%%", postsFill(g) * 100) + "), so the staff is no part of it",
                postsFill(g) > 0 && BuildAdvice.unit(g, WATER, plant(g)) > 0);
        check("two on site are said together, the first opening named",
                AutoBuilder.onSiteWords(g, WATER, Map.of(plant(g), 2L)).contains("while 2 " + PLANT + " on site are to cover it, the first opening in about"));
        BuildingsTemplate desal = g.getBuildingManager().getTemplateByName(DESALINATION);
        check("with nothing of it at the builders' it says no date", AutoBuilder.onSiteWords(g, WATER, Map.of(desal, 1L))
                .endsWith("while 1 " + DESALINATION + " on site is to cover it, with no site output to open it."));
    }

    static void shortOfLabour(Path root) {
        out.println("--- 3. short of labour, not without: the works are ordered for the staff they can get ---");
        Game g = town(root, "sw1-short");
        stands(g);
        labour(g, SHARE_FILLED);
        double[] fill = g.getPopulationManager().getJobFillRate();
        NewUnit u = NewUnit.of(g, plant(g), 1);
        long[] crew = StackCrew.opening(g, u, 1);
        int none = 0, some = 0;
        for (JobType j : JobType.values()) if (crew[j.ordinal()] > 0) {
            out.printf("   %s: %d post(s) a plant, the city's filled %.0f%%%n", j, crew[j.ordinal()], fill[j.ordinal()] * 100);
            if (fill[j.ordinal()] == 0) none++;
            else if (fill[j.ordinal()] < 1) some++;
        }
        check("fixture: some of the works' trades have nobody in the city and others are short (" + none + " and " + some + ")", none > 0 && some > 0);
        double unit = BuildAdvice.unit(g, WATER, plant(g));
        check(String.format("the test reads the works' own posts at the city's fill: %,.0f of %,.0f units", unit, u.getProduction1()),
                unit > 0 && near(unit, u.getProduction1() * postsFill(g)));
        g.setCashForTest(Founding.WEALTHY_CASH);
        pass(g);
        out.println("   said: " + lines(g, WATER));
        AutoBuilder.Step s = step(g);
        check("THE SHORT TOWN'S PASS ORDERS THE WORKS (" + onSite(g) + " on site)", s != null && s.ordered() > 0 && onSite(g) == s.ordered());
        check("...and says nothing of staff", lines(g, WATER).stream().noneMatch(h -> h.contains(STAFF)));
        // The works standing, its posts the utilities' and the fill the advice read (the city's, not struck against the people again).
        Game t = town(root, "sw1-delivers");
        labour(t, SHARE_FILLED);
        double with = BuildAdvice.supplyDemand(t, WATER, Map.of(plant(t), 1L))[0];
        EssentialWorksCheck.quietly(() -> t.buildStack(plant(t), 1, true));
        strike(t);
        double made = t.getServicesManager().getUtilitiesHandler().getWaterProduction();
        out.printf("   advised with one: %,.0f units; the model's with it standing: %,.0f%n", with, made);
        check("fixture: one stands", standing(t) == 1);
        check("what the advice said it would deliver is what the model delivers with it standing", near(with, made) && made > 0);
    }

    static void withoutLabour(Path root) {
        out.println("--- 4. without labour: nobody for a post of the works ---");
        Game g = town(root, "sw1-none");
        stands(g);
        labour(g, 0);
        g.setCashForTest(Founding.WEALTHY_CASH);
        check("fixture: nobody is there for any post of a " + PLANT + " (its fill " + postsFill(g) + "), and the treasury holds "
                + String.format("%,.0f", g.getCash()), postsFill(g) == 0 && g.getCash() > 0);
        check(String.format("fixture: the town is still short (%.0f%% served)", served(g) * 100), served(g) < 1);
        pass(g);
        AutoBuilder.Step s = step(g);
        List<String> l = lines(g, WATER);
        out.println("   said: " + l);
        check("NOTHING IS ORDERED", s != null && s.outcome() == AutoBuilder.Outcome.NOTHING && s.ordered() == 0 && onSite(g) == 0);
        check("...and the line says the staff, once, with the works nobody is there for", l.size() == 1
                && l.get(0).endsWith("no building the city could staff would move it now: nobody is there to fill a post of a " + PLANT + "."));
        EssentialWorksCheck.quietly(() -> g.getInbox().takeMonth(g));
        Notice one = g.getInbox().live("autobuild");
        check("...once in the inbox", one != null && count(notice(g), "Water:") == 1
                && count(notice(g), "nobody is there to fill a post of a " + PLANT) == 1);
        pass(g);
        EssentialWorksCheck.quietly(() -> g.getInbox().takeMonth(g));
        int live = 0;
        for (Notice n : g.getInbox().all()) if (n.getKey().equals("autobuild") && !n.isResolved()) live++;
        check("...and the next month's is the same notice, not another (" + live + " live)", live == 1 && g.getInbox().live("autobuild") == one);
        check("...still with one line for water", count(notice(g), "Water:") == 1);
    }

    static void cannotPay(Path root) {
        out.println("--- 5. nothing the treasury cannot pay ---");
        Game g = town(root, "sw1-pay");
        stands(g);
        labour(g, SHARE_FILLED);
        BuildAdvice.Suggestion card = AskProceedsCheck.card(g);
        double cost = card == null ? Double.NaN : AskProceedsCheck.orderCost(g, card);
        double cash = AutoBuilder.reserve(g) + cost / 2;
        g.setCashForTest(cash);
        double principal = g.getDebtManager().getAllPrincipal();
        check(String.format("fixture: the advice gives the works at %,.0f, the treasury has half of it over its reserve, and the debt limit is 0", cost),
                card != null && card.template() == plant(g) && g.getAutoBuilder().getDebtLimit() == 0 && cash - AutoBuilder.reserve(g) < cost);
        pass(g);
        AutoBuilder.Step s = step(g);
        List<String> l = lines(g, WATER);
        out.println("   said: " + l);
        check("NOTHING IS ORDERED and nothing borrowed", s != null && s.ordered() == 0 && onSite(g) == 0
                && near(principal, g.getDebtManager().getAllPrincipal()));
        check("...held for the money, and the line says so", s != null && s.outcome() == AutoBuilder.Outcome.HELD
                && (s.cut() == AutoBuilder.Cut.DEBT || s.cut() == AutoBuilder.Cut.CASH) && l.size() == 1 && !l.get(0).contains(STAFF));
    }

    static void notLabour(Path root) {
        out.println("--- 6. what has nothing to do with labour says so ---");
        Game g = town(root, "sw1-fresh");
        stands(g);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setFreshCap(0);
        check("fixture: the fresh water is all treated and the city owns sea", u.getFreshHeadroom() == 0 && g.getLandManager().getSeaKm2() > 0);
        labour(g, 0);
        u.setFreshCap(0);
        pass(g);
        out.println("   said: " + lines(g, WATER));
        check("with nobody to staff the works that treats the sea nothing is ordered, and the line names that one", step(g).ordered() == 0
                && lines(g, WATER).size() == 1 && lines(g, WATER).get(0).endsWith("nobody is there to fill a post of a " + DESALINATION + "."));
        Game t = town(root, "sw1-sea");
        t.getServicesManager().getUtilitiesHandler().setFreshCap(0);
        pass(t);
        check("...and with people the pass orders it", step(t).ordered() > 0 && DESALINATION.equals(step(t).building()));
        Game n = new Game(new GameFiles(root.resolve("sw1-inland"), root.resolve("sw1-inland-no-legacy")));
        EssentialWorksCheck.quietly(n::run);
        n.getServicesManager().getUtilitiesHandler().setFreshCap(0);
        check("fixture: a new city owns no sea", n.getLandManager().getSeaKm2() == 0);
        String dry = "the fresh water the city owns is all treated and it owns no sea. Buy land with a lake, a river or coast.";
        check("with no sea the line is the fresh water's and the sea's", AutoBuilder.nothingWords(n, WATER).endsWith(dry));
        labour(n, 0);
        n.getServicesManager().getUtilitiesHandler().setFreshCap(0);
        check("...and the same with nobody to staff it: water is what it lacks", AutoBuilder.nothingWords(n, WATER).endsWith(dry));
        Game o = town(root, "sw1-open");
        check("a measure some building would move, with no order due, says that",
                BuildAdvice.unit(o, WATER, plant(o)) > 0 && AutoBuilder.nothingWords(o, WATER).endsWith("; no order for it is due yet."));
    }

    static void gridOnce() {
        out.println("--- 7. the grid's line once, a plant's order stepping the wires first ---");
        Game g = PowerWiresCheck.heldTown(true);
        BuildAdvice.Measure grid = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);
        int stepped = 0, once = 0;
        for (int i = 0; i < WIRES_MONTHS; i++) {
            EssentialWorksCheck.quietly(() -> g.simulateMonths(1));
            List<AutoBuilder.Step> steps = new ArrayList<>();
            for (AutoBuilder.Step s : g.getAutoBuilder().steps()) if (s.measure().equals(grid)) steps.add(s);
            if (steps.size() < 2 || steps.get(0).outcome() != AutoBuilder.Outcome.AHEAD || lines(g, grid).isEmpty()) continue;
            stepped++;
            if (lines(g, grid).size() == 1) once++;
            else out.println("   said: " + lines(g, grid));
        }
        check("fixture: in some months the wires are stepped for a plant with those on site ahead of it, the grid short of its margin ("
                + stepped + ")", stepped > 0);
        check("THE GRID'S LINE IS SAID ONCE IN EACH (" + once + ")", once == stepped);
    }

    /** The most funded passes section 8's town plays before its broke one, to have ordered all it would (MED2: three on its path). */
    static final int MIXED_SITE_PASSES = 6;

    /** EssentialWorksCheck.highways()'s town: through traffic far past its highways, a Paved Road on site, the cash to buy the highway. */
    static void mixedSite(Path root) {
        out.println("--- 8. a highway and a street on site: the through traffic's line is the highway's ---");
        Game g = EssentialWorksCheck.town(root, "sw1-highways");
        BuildAdvice.Measure highways = BuildAdvice.Measure.of(BuildAdvice.Kind.HIGHWAYS);
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate highway = bm.getTemplateByName("Elevated Highway"), street = bm.getTemplateByName("Paved Road");
        InfrastructureManager roads = g.getInfrastructureManager();
        roads.setLoad(BuildAdvice.highwayFlow(g) * 10);
        roads.setThrough(0, LandManager.SQ_FT_PER_KM2 * 100, 0);
        g.setCashForTest(AutoBuilder.reserve(g) + 1_000_000_000 * g.getPriceIndex().getIndex());
        EssentialWorksCheck.quietly(() -> g.buildStack(street, 1, false));
        AutoBuilder auto = g.getAutoBuilder();
        auto.setOn(true, null);
        // THE FUNDED PASSES RUN UNTIL ONE ORDERS NOTHING (MED2, 2026-12-04). Each highway ordered opens behind the one before, and the
        // forecast the next pass reads is the one at that later opening, so on MED2's town the first pass ordered 4 Elevated Highways
        // (its card read 3 at 747 months), the second one more (the card's date 2,056 months with 4 on site), and the third nothing.
        // Main's town ordered all it would in one. The broke pass below is to find the highways on site covering the traffic.
        for (int funded = 0; funded < MIXED_SITE_PASSES; funded++) {
            int before = auto.log().size();
            pass(g);
            if (auto.log().size() == before) break;
        }
        long highwaysOnSite = bm.getStack(highway) == null ? 0 : bm.getStack(highway).getUnderConstruction();
        // The street a point of work from done, so it opens before the highway.
        BuildingsStacks streets = bm.getStack(street);
        streets.setConstructionProgress(streets.pointsOnSite() - 1);
        long streetsOnSite = bm.getStack(street) == null ? 0 : bm.getStack(street).getUnderConstruction();
        g.setCashForTest(0);
        int logged = auto.log().size();
        pass(g);
        AutoBuilder.Step s = EssentialWorksCheck.step(g, highways);
        double streetOpens = bm.siteUnitMonths(street, 1, g.getBuildingOutputAtEveryPost());
        double highwayOpens = bm.siteUnitMonths(highway, 1, g.getBuildingOutputAtEveryPost());
        check(String.format("fixture: %d highway(s) and %d street(s) on site, the street opening first (%.1f months against %.1f), and the through traffic short with nothing more ordered",
                        highwaysOnSite, streetsOnSite, streetOpens, highwayOpens),
                highwaysOnSite > 0 && streetsOnSite > 0 && Math.ceil(streetOpens) < Math.ceil(highwayOpens) && s != null
                        && s.outcome() == AutoBuilder.Outcome.AHEAD && auto.log().size() == logged && !auto.atTarget(g, highways));
        long n = Math.round(Math.ceil(highwayOpens));
        String want = String.format("while %,d %s on site %s to cover it, %s in about %,d month%s.", highwaysOnSite, highway.getName(),
                highwaysOnSite == 1 ? "is" : "are", highwaysOnSite == 1 ? "opening" : "the first opening", n, n == 1 ? "" : "s");
        List<String> l = lines(g, highways);
        out.println("   said: " + l);
        check("THE LINE NAMES AND COUNTS THE HIGHWAY ALONE, AND ITS MONTHS: " + want, l.size() == 1 && l.get(0).endsWith("; nothing more is ordered " + want));
        check("...and a street alone on site is not a works the through traffic waits for",
                AutoBuilder.awaited(highways, Map.of(street, 1L)).isEmpty() && AutoBuilder.awaited(highways, Map.of(street, 1L, highway, 2L)).equals(Map.of(highway, 2L)));
        check("...while the streets' own line names every road on site",
                AutoBuilder.awaited(BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS), Map.of(street, 1L, highway, 2L)).size() == 2);
    }

    public static void main(String[] args) throws Exception {
        java.util.Locale.setDefault(java.util.Locale.CANADA);
        Path root = TempDirs.create("waterstaffcheck");
        theFinding(root);
        theFigure(root);
        shortOfLabour(root);
        withoutLabour(root);
        cannotPay(root);
        notLabour(root);
        gridOnce();
        mixedSite(root);
        firstAtOpening(root);
        out.println(fails == 0 ? "All checks passed." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** REV-SW3: a first works on site keeps the promised shortage through a shrinking observation. */
    static void reviewPendingWarrant(Path root) {
        out.println("--- REV-SW3 pending first-work regression 6 ---");
        Game g = openingTown(root, "rev-pending-warrant");
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate water = plant(g);
        boolean originally = BuildAdvice.warranted(g, WATER);
        pass(g);
        double promised = g.getAutoBuilder().promisedMonths(g, WATER);
        long population = g.getPopulationManager().getPopulation();
        g.getBusinessInvestment().restorePopulationHistory(List.of(population * 2, population));
        double first = bm.siteUnitMonths(water, 1, g.getBuildingOutputAtEveryPost()), extra = g.quoteBuild(water, 1).months;
        double[] now = water(g);
        check("fixture: a warranted first Water plant is pending, the town is short and its recent population shrinks",
                originally && bm.getStack(water).getUnderConstruction() > 0 && now[0] < now[1] && Double.isFinite(promised)
                && g.getBusinessInvestment().getPopulationGrowth() <= 0);
        out.printf("REV-SW3 6: served %.12f demand %.12f pending first %.12f extra plant %.12f warranted %s lacksNow %s%n", now[0], now[1], first, extra, BuildAdvice.warranted(g, WATER), BuildAdvice.lacksNow(g, WATER));
        check("fixture: an extra plant's quote differs from the first on-site unit's quote", Math.abs(first - extra) > 1e-6);
        check("REV-SW3 6: the pending first works keeps its warrant despite a shrinking observation", BuildAdvice.warranted(g, WATER));
        check("REV-SW3 6: its actual shortage keeps the promised lack", BuildAdvice.lacksNow(g, WATER));
        pass(g);
        double kept = g.getAutoBuilder().promisedMonths(g, WATER);
        out.printf("REV-SW3 6: automatic promise before %.12f after shrinking pass %.12f%n", promised, kept);
        check("REV-SW3 6: the next automatic pass preserves its first-works deadline", Double.isFinite(kept) && kept == promised);
        // Cancellation is a player decision before the next automatic pass; the physical shell is settled later in the month.
        boolean cancelled = g.cancelSite(ConstructionControl.keyOf(water), true);
        double threshold = BuildAdvice.FIRST_WORK_SHARE * BuildAdvice.built(g, WATER, water);
        long pending = bm.getStack(water).getUnderConstruction();
        double cash = g.getCash(), principal = g.getDebtManager().getAllPrincipal();
        check("fixture: the same shrinking under-threshold town has cancelled its still-physical first Water site",
                cancelled && bm.getControl().isCancelling(ConstructionControl.keyOf(water)) && pending > 0
                && now[1] < threshold && g.getBusinessInvestment().getPopulationGrowth() <= 0);
        check("a cancelled first works does not retain the live-site warrant", !BuildAdvice.warranted(g, WATER));
        check("its cancelled site does not keep the first-work promised lack", !BuildAdvice.lacksNow(g, WATER));
        pass(g);
        AutoBuilder.Step afterCancel = step(g);
        double afterPromise = g.getAutoBuilder().promisedMonths(g, WATER);
        out.printf("REV-SW3 cancelled: warrant %s lacksNow %s step %s, promised %.12f, physical pending %d%n",
                BuildAdvice.warranted(g, WATER), BuildAdvice.lacksNow(g, WATER), afterCancel, afterPromise, bm.getStack(water).getUnderConstruction());
        check("the cancellation observation orders no replacement and preserves the real cash and principal",
                afterCancel != null && afterCancel.ordered() == 0 && bm.getStack(water).getUnderConstruction() == pending
                && near(cash, g.getCash()) && near(principal, g.getDebtManager().getAllPrincipal()));

    }

}
