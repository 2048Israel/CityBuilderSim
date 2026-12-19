package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Automatic building (0.7.73, batch N4): AutoBuilder's month held to its
 * rules, in a city it builds for decades and in fixtures that cause each of
 * the things that hold it back.
 *
 * WHY. Jerus: "an automatic build and acquire debt button for basically
 * automatic building, with a required slack button that you add, aka
 * maintain say 15% surplus service of everything ... right in the build
 * menu, and on/off, so that one can focus on other things." A switch that
 * spends the treasury and borrows by itself every month has to be shown to
 * keep its word over a city's life, not on one order: what it builds, what
 * it borrows, and that a saved city plays on as the one it was saved from.
 *
 * What this has to prove:
 *   1. THE SETTINGS: a new city has it off, at a 15% margin and a debt
 *      limit of 240% of a year's GDP (0.7.101, Jerus's A6; 60% from 0.7.81,
 *      15% of revenue until then), "Build from cash anyway" off; the sliders
 *      keep to their steps and their ends - the limit's to 600%, past 300%
 *      as he asked; switching it, moving a slider and the toggle are
 *      decisions; off, a month's pass does nothing; a save from before it
 *      loads with it off at its defaults, one from 0.7.73 to 0.7.80 - its
 *      limit a share of revenue - with the default limit and the toggle off,
 *      and one from 0.7.81 to 0.7.100 at the old default with the new one.
 *   2. THE ADVICE'S CARD: the first order a pass places is the build
 *      advice's card for that measure at the player's margin - its building
 *      and its count - where nothing cuts it.
 *   3. A CITY ON IT FOR DECADES, played by the test player with the city's
 *      works left to it (-Dplaytest.autobuild's player): after every pass
 *      every service it keeps is at or above the margin's target, or has
 *      works under way, or the pass said why not - and each reason it gave
 *      is true, a hold for the money or the ground only where no building in
 *      the advice's ranking could be paid for one of (0.7.101); it builds
 *      nothing it may not order - its remit, or a sea terminal its own port
 *      measure ordered and its cargo pays back (FR3) - and buys ground (0.7.77; none until then)
 *      only for its own orders - each short of ground when it was weighed,
 *      placed, of a building it may order - bare ground only, the city's
 *      ground grown in a pass by exactly what they bought; it never borrows
 *      past the debt limit - the city's debt over a year of GDP after every
 *      pass that borrowed at or under it (0.7.81; debt payments over revenue
 *      until then; since 0.7.101 all the city owes over the output it has
 *      recorded), the ground's price in what it borrowed - and a pass that
 *      begins over it orders nothing and borrows nothing; nor spends the
 *      cash under a month's tax; and (0.7.104) every order of a building the
 *      payback holds - a school, a station, a prison, a line - paid back at
 *      the count it placed, as it weighed it (a staffed order fitting what
 *      the budget left until then).
 *   4. A SAVED CITY PLAYS ON AS THE ONE IT WAS SAVED FROM: the city at the
 *      end of section 3, saved and loaded, and both run on with it on - the
 *      cash, the debt, every building and site, the ground it owns and what
 *      it bought, the people and its own log, month by month, to the cent;
 *      and (0.7.77) a town with no ground free, saved before its first pass,
 *      buys its ground and builds the same, saved or not, to the cent.
 *   5. WHAT HOLDS IT BACK, CAUSED: a debt limit of nothing, a limit that
 *      binds and one that does not - each one held as it says, and the
 *      inbox's notice raised while it holds and settled when it is switched
 *      off; (0.7.104, Jerus's decision of 2026-10-10) an essential service
 *      ordered in a town spending past its revenue, where the budget held it
 *      until then, and a school held where it would not pay back - the inbox
 *      giving its figure - and ordered in a twin where it would; and (0.7.81) THE LIMIT, A SHARE
 *      OF GDP: a bond's face is what it adds to the debt (since 0.7.101 with
 *      the overdraft it clears; the debt all the city owes - its overdraft
 *      and its central bank's advances counted - and a young city's year
 *      what it has produced); under the limit a bond that would cross it is not
 *      taken; a city over it builds nothing and borrows nothing with the
 *      cash to pay, the inbox saying why and naming the toggle; with "Build
 *      from cash anyway" on it builds what the cash pays for and borrows
 *      nothing, and with the cash at a month's tax holds for the cash; and
 *      (0.7.77) THE GROUND IT BUYS: with none free it buys the offer Build's
 *      land shortcut offers for the shortfall and places the order, the
 *      inbox noting the purchase and why; its ground and order borrowed for
 *      within the limit, and none bought at a limit of nothing, nor over the
 *      limit (0.7.81) - unless the toggle is on and the cash pays for both;
 *      no field bought for its ore, where the shortcut would buy one; and
 *      with no offer at all, held, the inbox naming the land office. And
 *      (0.7.101, Jerus's decisions A4 and A5): a first police station and a
 *      first school kept and ordered where there is none, however far past
 *      the need - from the cash alone, held for the cash with none over a
 *      month's tax, and for the payback where it would not pay back (the
 *      budget's until 0.7.104); with the money for the advice's next building and not
 *      its first, the next ordered; and in a town whose buildings stand on
 *      more ground than it owns, no ground bought - only an order's own is
 *      bought, and there it could not be placed - the inbox saying so.
 *   6. THE ADVICE'S CARD CARRIES THE PAYBACK'S VERDICT (PT1-M3): where the
 *      advice offers a school the pass holds back as not paying back, the
 *      card's line is the inbox's own words for it, with the figures the
 *      pass weighed - the same after a save and a load, gone when it is
 *      switched off - and once given room the next pass orders that school,
 *      and its card carries none.
 *   7. A YOUNG CITY REFUSED FOR A SMALL SUM KEEPS BUILDING (FW4): a young city
 *      played to its month 60 with it on, its debt limit pinned where no bond
 *      fits and its cash set short of the order its pass would place by the
 *      0.7.89 city's $0.28M - the pass refuses that order for the money; the
 *      refusal does not stop the pass (0.7.101: every measure it keeps that
 *      ranks after the refused one still has its step that month); and a
 *      twin, its limit put back to the default once the pass has refused,
 *      orders the refused building within a look and has more people two
 *      years on. At 0.7.89 such a refusal held the whole measure, month after
 *      month: no jobs, deficits, 2,626 people at the end.
 *   8. CARE OF EVERY KIND IS ESSENTIAL (CC1-S): a town spending past its
 *      revenue and short of general care, of senior care or of childcare
 *      orders that kind with nothing weighed for its payback (section 5 has
 *      general care alone); the same town short of an elementary school holds
 *      it for the payback - care is essential, a school must pay back.
 *   9. CASH WORKS OVER THE LIMIT (AW1): debt beyond the limit, cash,
 *      no free ground and under-served power and streets cause both works
 *      to be ordered with their required land bought from cash.
 *  11. THE LABOUR FIGURES A PASS HOLDS ARE THE BARE ONES (AP5): the pass
 *      reads the vacancies, the posts and a sector's buildings held in a
 *      scope, read afresh after every order it places, and each one it reads
 *      held is the bare figure to the bit (LabourCheck 14 holds them to every
 *      path that moves them).
 *  12. A REFORM DIVIDES WHAT THE BUILDER KEEPS IN MONEY (CUR1's trace): the
 *      payback's year of what a resident pays, the month it is weighed
 *      against, and the builder's totals, a sixteenth after a reform by
 *      sixteen. Left in the old money, the payback read the month alone for
 *      a year after any reform.
 *
 * Every fixture causes its condition.
 */
public class AutoBuildCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    /**
     * Section 12's city: the decades' city as it ended, saved to slot 10 before section 4 plays it on and loaded afresh (slot 11 is past SLOT_COUNT). Its log of LOG_MOST entries
     * holds the decades' borrowing passes; the decades' city itself plays on 37 months in section 4 with ground and room, and on
     * GDV2's path its 30 orders there, none borrowing, pushed every borrowing pass out of the log before this section read it.
     */
    static Game decadesEnd(Path root, Game decades) {
        boolean[] saved = new boolean[1];
        quietly(() -> saved[0] = decades.saveGame(10, "autobuildcheck, the decades' end").ok);
        Path dir = root.resolve("decades");
        Game end = new Game(new GameFiles(dir.resolve("data"), dir.resolve("no-legacy")));
        end.playOnLiterals();   // WN3, as decades()
        end.holdCausesOfDeathOff();   // R0b call 7: as decades(); the hold is not saved
        quietly(() -> end.loadGameSave(10));
        out.printf("    (section 12's city: the decades' end saved %s, loaded at m%d, %d log entries)%n", saved[0], end.getMonth(), end.getAutoBuilder().log().size());
        return end;
    }

    /** Section 12: the decades' city, done with, reformed by sixteen (exact in binary); what its builder keeps in money divided with it. */
    static void reformedPayback(Game g) {
        out.println("\n--- 12. a reform divides the payback's year and the builder's totals (CUR1) ---");
        AutoBuilder ab = g.getAutoBuilder();
        double year = ab.paidYear(), month = AutoBuilder.monthPaid(g), spent = ab.getSpent(), borrowed = ab.getBorrowed(), land = ab.getLandSpent();
        double logged = 0, loggedBorrowed = 0, loggedLand = 0;
        for (AutoBuilder.Entry e : ab.log()) { logged += e.cost(); loggedBorrowed += e.borrowed(); loggedLand += e.landCost(); }
        assertTrue("fixture: the builder has a year of what a resident pays, and has spent", year > 0 && month > 0 && spent > 0);
        assertTrue("fixture: the reform by sixteen goes through", g.reformCurrencyForTest(16));
        assertTrue("the payback's year is a sixteenth, as the month it is weighed against", ab.paidYear() * 16 == year
                && Math.abs(AutoBuilder.monthPaid(g) * 16 - month) <= 1e-12 * month);
        assertTrue("...and the builder's totals", ab.getSpent() * 16 == spent && ab.getBorrowed() * 16 == borrowed && ab.getLandSpent() * 16 == land);
        double loggedAfter = 0, loggedBorrowedAfter = 0, loggedLandAfter = 0;
        for (AutoBuilder.Entry e : ab.log()) { loggedAfter += e.cost(); loggedBorrowedAfter += e.borrowed(); loggedLandAfter += e.landCost(); }
        // Each of the log's three on a line of its own, and each there to divide (REV-CUR1 delta 3, E: a nought would pass any division).
        assertTrue("fixture: the log holds costs, borrowing and land", logged > 0 && loggedBorrowed > 0 && loggedLand > 0);
        assertTrue("...and its log's costs, as the Build screen writes them (REV-CUR1 delta 2, 7)", loggedAfter * 16 == logged);
        assertTrue("...its borrowing", loggedBorrowedAfter * 16 == loggedBorrowed);
        assertTrue("...and its land", loggedLandAfter * 16 == loggedLand);
    }

    /** Two money figures, in thousands, equal to the cent. */
    static void cents(String label, double actual, double expected) {
        boolean ok = Math.abs(actual - expected) <= .00001;
        if (!ok) fails++;
        out.printf("%-110s %s  %.5f against %.5f%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        Path root = TempDirs.create("autobuildcheck");
        // ChildcareCheck's town is the fixture for sections 2 and 5: its quiet stream too.
        ChildcareCheck.out = quiet;
        ChildcareCheck.quiet = quiet;

        theSettings(root);
        theAdvicesCard(root);
        Game decades = decades(root);
        Game decadesEnd = decadesEnd(root, decades);
        savedAndLoaded(root, decades);
        groundSavedAndLoaded(root);
        whatHoldsIt(root);
        theCardsVerdict(root);
        youngRefused(root);
        careOfEveryKind(root);
        cashWorksOverLimit(root);
        historicalBuilding();
        labourHeldThroughAPass();
        reformedPayback(decadesEnd);

        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** R1f: power exists in 1900; force a shortage rather than requiring modern general-care supply. */
    static void historicalBuilding() {
        out.println("\n--- 10. the 1900 city: automatic building answers missing power ---");
        Game g = new Game(GameFiles.scratch("autobuildcheck-1900"), LongPlaytest.founding().withUnfitted(true));
        quietly(() -> { g.run(); g.simulateMonths(12); });
        g.setCashForTest(1_000_000_000 * PriceLevel.FACTOR);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(10 * u.getBaseProduction());
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        AutoBuilder ab = g.getAutoBuilder();
        ab.setOn(true, null);
        double[] sd = BuildAdvice.supplyDemand(g, power, Map.of());
        assertTrue("fixture: 1900 power demand is above its founding supply", sd[1] > sd[0] && sd[0] > 0);
        quietly(() -> ab.pass(g));
        AutoBuilder.Step step = stepFor(ab, power);
        if (step != null) out.printf("   1900 power: %s, %d %s, cut %s%n", step.outcome(), step.ordered(), step.building(), step.cut());
        assertTrue("the 1900 power shortage orders a known works", step != null && step.ordered() > 0
                && step.outcome() == AutoBuilder.Outcome.ORDERED);
        assertTrue("the works is essential under the model's rule", AutoBuilder.essential(power)
                && step != null && step.payback() == null);
    }

    /* ---------------------------------------------------------------- 11 */

    /**
     * AP5: the pass opens a scope and holds the vacancies, the posts and a sector's buildings in it; every one it reads held is compared with the bare
     * figure to the bit (WorksValue.labourChecked), the pass's own orders included, so a figure held over an order would be counted. The 1900 city's
     * power shortage is the fixture of section 10: the pass orders a works, and reads the posts again after it.
     */
    static void labourHeldThroughAPass() {
        out.println("\n--- 11. the pass reads the labour figures held, the bare ones to the bit, after its own builds too (AP5) ---");
        Game g = new Game(GameFiles.scratch("autobuildcheck-labour"), LongPlaytest.founding().withUnfitted(true));
        quietly(() -> { g.run(); g.simulateMonths(12); });
        g.setCashForTest(1_000_000_000 * PriceLevel.FACTOR);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(10 * u.getBaseProduction());
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        AutoBuilder ab = g.getAutoBuilder();
        ab.setOn(true, null);
        double[] sd = BuildAdvice.supplyDemand(g, power, Map.of());
        assertTrue("fixture: 1900 power demand is above its founding supply, so the pass has a works to order", sd[1] > sd[0] && sd[0] > 0);
        assertTrue("fixture: no scope is open to begin with", WorksValue.open() == null);

        long[] read = new long[2];
        WorksValue.LABOUR_COMPARED.set(0);
        WorksValue.LABOUR_DIFFERED.set(0);
        WorksValue.labourChecked = true;
        try (WorksValue.Scope s = WorksValue.hold(g)) {
            quietly(() -> ab.pass(g));
            read[0] = s.postsRead;
            read[1] = s.vacanciesRead;
        } finally {
            WorksValue.labourChecked = false;
        }
        long orders = 0, buildings = 0;
        for (AutoBuilder.Step step : ab.steps()) {
            if (step.outcome() != AutoBuilder.Outcome.ORDERED) continue;
            orders++;
            buildings += step.ordered();
        }
        long compared = WorksValue.LABOUR_COMPARED.get(), differed = WorksValue.LABOUR_DIFFERED.get();
        out.printf("   the pass ordered %d buildings in %d orders; %d held labour figures compared with the bare ones, %d differed; the posts were built %d times and the vacancies filled %d%n",
                buildings, orders, compared, differed, read[0], read[1]);
        assertTrue("the pass ordered a building, so the posts it holds were moved by its own order", orders >= 1 && buildings >= 1);
        assertTrue("the pass read labour figures held, and every one was compared with the bare figure", compared > 0);
        assertTrue("...and not one of them differed from it, to the bit, after the pass's own orders too", differed == 0);
        assertTrue("the posts were built afresh after an order in the pass, not held over it", read[0] >= 2);
        assertTrue("...and held reads outnumber the fills and builds they were read from, so the hold is worth having", compared > read[0] + read[1]);
        assertTrue("the pass's own scope was the harness's, one deeper, and nothing is held once both are closed", WorksValue.open() == null);
    }

    /* ---------------------------------------------------------------- 9 */

    /** AW1 causes both missing works and their ground, with the same switches as the standalone test city. */
    static void cashWorksOverLimit(Path root) {
        out.println("\n--- 9. essential works and their land from cash over the debt limit (AW1) ---");
        Game g = overTheLimit(noGround(root, "aw1-cash-works"));
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildAdvice.Measure streets = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        quietly(() -> {
            retireServing(g, power);
            retireServing(g, streets);
            g.simulateMonths(1);
        });
        // Retiring frees ground. Limit the owned ground to the remaining allocation.
        LandManager land = g.getLandManager();
        land.setOwnedSqFt(land.getAllocatedSqFt());
        g.setCashForTest(g.getCash() + 1_000_000_000 * g.getPriceIndex().getIndex());
        UtilitiesHandler utilities = g.getServicesManager().getUtilitiesHandler();
        utilities.setWattsConsumption(10 * utilities.getBaseProduction());
        AutoBuilder ab = g.getAutoBuilder();
        ab.setDebtLimit(0, null);
        ab.setCashAnyway(true, null);
        ab.setOn(true, null);
        double[] p = BuildAdvice.supplyDemand(g, power, Map.of());
        double[] r = BuildAdvice.supplyDemand(g, streets, Map.of());
        assertTrue(String.format("fixture has cash %.0f, debt %.2f over limit %.2f, free ground %.2f, power %.0f/%.0f and streets %.0f/%.0f",
                        AutoBuilder.spendable(g), AutoBuilder.ratio(g), ab.getDebtLimit(), land.getAvailableSqFt(), p[0], p[1], r[0], r[1]),
                AutoBuilder.spendable(g) > 0 && !ab.within(g) && land.getAvailableSqFt() <= 0
                        && p[1] > p[0] && r[1] > r[0]);
        double owned = land.getOwnedSqFt(), debt = AutoBuilder.debt(g), cash = g.getCash();
        quietly(() -> ab.pass(g));
        AutoBuilder.Step ps = stepFor(ab, power), rs = stepFor(ab, streets);
        assertTrue("cash above the debt limit orders both power and streets through the normal builder",
                ps != null && ps.ordered() > 0 && rs != null && rs.ordered() > 0);
        assertTrue("the orders buy the ground they need from cash and issue no debt",
                ab.getLandOffers() > 0 && land.getOwnedSqFt() > owned && ab.getLandSpent() > 0
                        && g.getCash() < cash && ab.getBonds() == 0 && AutoBuilder.debt(g) == debt);
    }

    /* ---------------------------------------------------------------- 1 */

    static void theSettings(Path root) {
        out.println("--- 1. the settings ---");
        Game g = new Game(new GameFiles(root.resolve("new"), root.resolve("new-no-legacy")));
        quietly(g::newGame);
        AutoBuilder ab = g.getAutoBuilder();
        assertTrue("a new city has it off", !ab.isOn());
        assertTrue("...its spare margin at DEFAULT_SLACK, 15%, its debt limit at DEFAULT_DEBT_LIMIT, 240% of a year's GDP"
                        + " (Jerus, 0.7.101; 60% from 0.7.81, 15% of revenue until then), and Build from cash anyway off",
                ab.getSlack() == AutoBuilder.DEFAULT_SLACK && ab.getDebtLimit() == AutoBuilder.DEFAULT_DEBT_LIMIT
                        && AutoBuilder.DEFAULT_SLACK == .15 && AutoBuilder.DEFAULT_DEBT_LIMIT == 2.40 && !ab.isCashAnyway());
        int decided = g.getDecisions().size();
        ab.setSlack(.987, g.getDecisions());
        boolean top = ab.getSlack() == AutoBuilder.SLACK_MOST;
        ab.setSlack(-.3, g.getDecisions());
        boolean bottom = ab.getSlack() == 0;
        ab.setSlack(.1234, g.getDecisions());
        boolean step = Math.abs(ab.getSlack() - .12) < 1e-12;
        assertTrue("the margin's slider keeps to its ends, 0 and SLACK_MOST, and to whole per cents", top && bottom && step);
        ab.setDebtLimit(9.87, g.getDecisions());
        boolean limitTop = ab.getDebtLimit() == AutoBuilder.DEBT_LIMIT_MOST && AutoBuilder.DEBT_LIMIT_MOST == 6.0;
        ab.setDebtLimit(-1, g.getDecisions());
        boolean limitBottom = ab.getDebtLimit() == 0;
        ab.setDebtLimit(3.456, g.getDecisions());
        assertTrue("...the debt limit's to 0 and DEBT_LIMIT_MOST, six years of GDP - past 300%, as Jerus asked - and DEBT_STEP's"
                + " ten per cents (0.7.101; three years in five per cents from 0.7.81, the Finances tab's \"constrained\" line of"
                + " debt payments in whole per cents until then)",
                limitTop && limitBottom && Math.abs(ab.getDebtLimit() - 3.5) < 1e-12 && AutoBuilder.DEBT_STEP == .10);
        ab.setCashAnyway(true, g.getDecisions());
        boolean anyway = ab.isCashAnyway();
        ab.setCashAnyway(false, g.getDecisions());
        ab.setOn(true, g.getDecisions());
        DecisionLog.Entry last = g.getDecisions().last();
        assertTrue("switching it, moving a slider and Build from cash anyway are decisions, in the construction kind",
                anyway && !ab.isCashAnyway() && g.getDecisions().size() == decided + 9 && last != null
                        && DecisionLog.CONSTRUCTION.equals(last.kind()) && last.label().startsWith("Automatic building on"));
        ab.setOn(false, g.getDecisions());
        int months = 12;
        quietly(() -> g.simulateMonths(months));
        assertTrue("off, " + months + " months' passes order nothing and take no step",
                ab.getOrders() == 0 && ab.log().isEmpty() && ab.steps().isEmpty() && ab.getLastPass() == 0);
        AutoBuilder older = new AutoBuilder();
        older.setOn(true, null);
        older.setSlack(.3, null);
        older.setCashAnyway(true, null);
        older.restore(null);
        assertTrue("a save from before it (no state) loads with it off, at its defaults, with nothing done",
                !older.isOn() && older.getSlack() == AutoBuilder.DEFAULT_SLACK && !older.isCashAnyway()
                        && older.getDebtLimit() == AutoBuilder.DEFAULT_DEBT_LIMIT && older.getOrders() == 0);
        // A save from 0.7.73 to 0.7.80: its limit a share of revenue under "debtLimit", no debtToGdp, no toggle.
        AutoBuilder was = new AutoBuilder();
        was.setDebtLimit(2, null);
        was.setCashAnyway(true, null);
        was.restore(new com.google.gson.Gson().fromJson("{\"on\":true,\"slack\":0.2,\"debtLimit\":0.15,\"orders\":3}",
                AutoBuilder.State.class));
        assertTrue("one from 0.7.73 to 0.7.80 keeps its switch and margin, and reads the default limit and the toggle off:"
                        + " its 15% was of revenue, not of GDP",
                was.isOn() && Math.abs(was.getSlack() - .2) < 1e-12 && was.getOrders() == 3
                        && was.getDebtLimit() == AutoBuilder.DEFAULT_DEBT_LIMIT && !was.isCashAnyway());
        // A save from 0.7.81 to 0.7.100: its limit over GDP, at the old default or one the player set (star P2-5).
        AutoBuilder old60 = new AutoBuilder(), old150 = new AutoBuilder(), old65 = new AutoBuilder();
        old60.restore(new com.google.gson.Gson().fromJson("{\"on\":true,\"slack\":0.15,\"debtToGdp\":0.6}", AutoBuilder.State.class));
        old150.restore(new com.google.gson.Gson().fromJson("{\"on\":true,\"slack\":0.15,\"debtToGdp\":1.5}", AutoBuilder.State.class));
        old65.restore(new com.google.gson.Gson().fromJson("{\"on\":true,\"slack\":0.15,\"debtToGdp\":2.75}", AutoBuilder.State.class));
        assertTrue(String.format("one from 0.7.81 to 0.7.100 at the old default, OLD_DEFAULT_DEBT_LIMIT (60%%), reads the new one"
                        + " (%s); one the player set stands, on the new steps: 150%% as 150%%, 275%% as %s",
                        AutoBuilder.gdpShare(old60.getDebtLimit()), AutoBuilder.gdpShare(old65.getDebtLimit())),
                AutoBuilder.OLD_DEFAULT_DEBT_LIMIT == .60 && old60.getDebtLimit() == AutoBuilder.DEFAULT_DEBT_LIMIT
                        && Math.abs(old150.getDebtLimit() - 1.5) < 1e-12
                        && Math.abs(old65.getDebtLimit() - 2.75) <= AutoBuilder.DEBT_STEP / 2 + 1e-12
                        && Math.abs(old65.getDebtLimit() / AutoBuilder.DEBT_STEP - Math.rint(old65.getDebtLimit() / AutoBuilder.DEBT_STEP)) < 1e-9);
    }

    /* ---------------------------------------------------------------- 2 */

    static void theAdvicesCard(Path root) {
        out.println("\n--- 2. the advice's card ---");
        Game g = repay(ChildcareCheck.town(root, "card"));   // HL1: see repay()
        AutoBuilder ab = g.getAutoBuilder();
        ab.setOn(true, null);
        ab.setSlack(BuildAdvice.SLACK, null);
        assertTrue(String.format("fixture: the town within the debt limit (0.7.81) - %.0f%% of a year's GDP against %.0f%%",
                AutoBuilder.ratio(g) * 100, ab.getDebtLimit() * 100), ab.within(g));
        BuildAdvice.Suggestion[] first = new BuildAdvice.Suggestion[1];
        long[] expected = new long[1];
        g.autoBuildProbeForTest = after -> {
            if (after || first[0] != null) return;
            // What the pass will see first: the first measure it keeps that the advice has a card for.
            List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
            for (BuildAdvice.Measure m : AutoBuilder.remit(g, all)) {
                if (BuildAdvice.maintained(g, m, BuildAdvice.onSite(g, m), BuildAdvice.opening(g, 0, ab.getSlack()))) continue;
                BuildAdvice.Suggestion s = BuildAdvice.suggestFor(g, AutoBuilder.rowFor(all, m), m, g.getCash(),
                        g.getLandManager().getAvailableSqFt(), ab.getSlack(), java.util.Set.of(), false, true);
                if (s == null) continue;
                first[0] = s;
                // The builders' rule, worked here: the most that opens inside AutoBuilder.ORDER_MONTHS (the city's own cut since BA1), one when none would.
                long k = s.count();
                while (!AutoBuilder.essential(m) && k > 1 && AutoBuilder.wait(g, s, k) > AutoBuilder.ORDER_MONTHS) k--;
                expected[0] = k;
                return;
            }
        };
        quietly(() -> g.simulateMonths(1));
        g.autoBuildProbeForTest = null;
        AutoBuilder.Step placed = null;
        for (AutoBuilder.Step s : ab.steps()) if (s.outcome() == AutoBuilder.Outcome.ORDERED) { placed = s; break; }
        assertTrue("fixture: the town is short of something the advice has a card for, at the advice's own margin (SLACK)",
                first[0] != null);
        assertTrue("fixture: ...a building the payback does not hold (0.7.104: an essential service, or one the treasury does"
                + " not run; one the budget did not run until then), and ground for all of it", first[0] != null
                && !AutoBuilder.paysBackFirst(first[0].measure(), first[0].template()) && (first[0].paving()
                || first[0].template().getLandSqFt() * (double) first[0].count() <= g.getLandManager().getAvailableSqFt()));
        if (first[0] != null && placed != null) {
            assertTrue(String.format("the pass's first order is the card's building, %s for %s, and its count, %d, with %d ordered under its essential-work rule", first[0].template().getName(),
                            first[0].measure().label(), first[0].count(), expected[0]),
                    placed.measure().equals(first[0].measure()) && placed.building().equals(first[0].template().getName())
                            && placed.wanted() == first[0].count() && placed.ordered() == expected[0]);
        } else {
            assertTrue("the pass's first order is the card", false);
        }
    }

    /* ---------------------------------------------------------------- 3 */

    /** What a pass found, measure by measure, over the run. */
    static int passes, kept, atTarget, works, held, nothing, unexplained, borrowingPasses, ordered;
    static int outsideRemit, underReserve, overLimit, falseHolds;
    /** Buildings outside the remit that did not rise, read after the passes that ordered something, and those mayBuild() took; the port orders, and those that do not pay back (WRS1). */
    static int outsideRead, terminalsRead, outsideTaken, orderingPasses, portOrders, portUnpaid;
    /** Orders of a building the payback holds (0.7.104), and those not paid back at their count as the pass weighed it. */
    static int paybackOrders, unpaid;
    /** Orders placed past the advice's first card, which the money or the ground could not pay for one of, or (0.7.104) which would not pay back - the budget would not run until then (0.7.101). */
    static int walked;
    /** The ground it bought (0.7.77): passes the city's ground grew in, those not by exactly what its orders bought, orders that bought ground, those not its own short orders, offers holding ore, passes that borrowed with ground bought. */
    static int landPasses, landMismatch, landOrders, landNotItsOwn, oreBought, landBorrowPasses;
    static double landSqFt, landCost;
    /** The passes that held a kept service short of its target with nothing on site, by the cut that held it. */
    static final Map<AutoBuilder.Cut, Integer> heldBy = new LinkedHashMap<>();
    /** The buildings it ordered over the run, by measure. */
    static final Map<String, Long> builtBy = new LinkedHashMap<>();
    /** The city's debt over a year of GDP after the passes that borrowed, the worst (0.7.81); passes that began over the limit, and the orders and bonds placed in them. */
    static double worstShare = 0, worstLimit = 0;
    static int overPasses, overOrders, overBonds;
    static double mostOver = 0;

    static Game decades(Path root) {
        out.println("\n--- 3. a city on it for decades ---");
        int months = 600;
        Path dir = root.resolve("decades");
        GameFiles files = new GameFiles(dir.resolve("data"), dir.resolve("no-legacy"));
        PrintStream was = LongPlaytest.out;
        boolean flag = LongPlaytest.AUTOBUILD;
        LongPlaytest.out = quiet;
        LongPlaytest.AUTOBUILD = true;
        Game g = new Game(files, LongPlaytest.founding());
        // R0b call 7: the causes of 1900 held off, before a month, here and in the copies loaded from the decades' city (section 4's twin,
        // the two copies below). Section 4 reads the 36 months after the city's save and needs the pass to have an order to place (the
        // fixture gives both cities ground and room), sized on today's deaths; on 1900's causes the city (5,930 people at month 600, 28
        // orders in the run) placed none in the 36 months, with or without the deaths held off from the save on. Section 3 passes on both.
        g.holdCausesOfDeathOff();
        // WN3: the decades' town, its twin and its copies play on the goods' literals.
        g.playOnLiterals();
        AutoBuilder ab = g.getAutoBuilder();
        g.autoBuildProbeForTest = passReader(g);
        try {
            quietly(() -> {
                g.run();
                // XR1 (2026-10-21): this harness measures the auto-builder, not the currency. Under THE FLOAT the
                // decades' D$ is at 4.2 by month 600 and jumps 19% in month 609 (cash -$159,614k, the hot money
                // stopped), and the city placed no order in the 36 months after section 4's save, so the fixture
                // no longer causes "it placed orders"; the rate is held where the founding leaves it.
                g.getForeignAccounts().pinRate(g.getForeignAccounts().getRate());
                g.getDebtManager().setAutopilot(LongPlaytest.AUTOPILOT);
                g.setRolloverMode(LongPlaytest.ROLLOVER);
                g.setRescueMode(TreasuryFund.RescueMode.AUTOMATIC);
                ab.setOn(true, g.getDecisions());
                // The test player's founding, by hand, and its rhythm after (LongPlaytest.main()).
                LongPlaytest.villageBuild(g, "House", 40);
                LongPlaytest.villageBuild(g, "Convenience Store", 3);
                LongPlaytest.villageBuild(g, "Mixed Farm", 2);
                LongPlaytest.run(g, 3);
                LongPlaytest.villageBuild(g, "House", 20);
                LongPlaytest.run(g, 4);
                LongPlaytest.villageBuild(g, "Convenience Store", 2);
                LongPlaytest.villageBuild(g, "Construction Depot", 1);
                LongPlaytest.run(g, 5);
                LongPlaytest.advise(g);
                LongPlaytest.run(g, 6);
                int stop = 0;
                while (g.getMonth() < months) {
                    stop++;
                    int skip = switch (stop % 6) { case 0 -> 100; case 1 -> 12; case 2 -> 24; case 3 -> 60; case 4 -> 6; default -> 120; };
                    LongPlaytest.run(g, Math.min(skip, months - g.getMonth()));
                    if (g.getMonth() >= months) break;
                    for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                        if (LongPlaytest.advise(g) == null) break;
                        LongPlaytest.run(g, 1);
                    }
                    LongPlaytest.run(g, 2);
                }
            });
        } finally {
            g.autoBuildProbeForTest = null;
            LongPlaytest.AUTOBUILD = flag;
            LongPlaytest.out = was;
        }
        /*
         * ...AND A PASS THAT BORROWS, CAUSED (0.7.102). Whether the decades borrow is the city's own path: this one
         * borrowed in 8 passes at 0.7.100 and in none at 0.7.102, whose books moved it (what borrowing costs up front
         * expensed, the sheet read at the close), its treasury holding the cash for every order it placed. What is
         * asserted of its borrowing needs a pass that borrowed, so a copy of the city at its end - saved and loaded -
         * has its cash put at the reserve and its limit at DEBT_LIMIT_MOST, so that what it lacks is borrowed and
         * not held for the limit, and runs one pass, read by the same look() as every pass of the decades (against
         * the copy's own limit). A fixture has to cause what it tests. And since 0.7.104 a second copy is given room
         * (withRoom()) and the cash for its orders: the decades end with the city spending past what it takes in, so
         * that no school, station, prison or line pays back there (none ordered in the 600 months), and every one it
         * lacks is a first of its kind, paid from the cash alone (P2-1) - what is asserted of the payback's orders
         * needs one.
         */
        int borrowedInTheDecades = borrowingPasses;
        quietly(() -> g.saveGame(11, "autobuildcheck, a pass that borrows"));
        Game copy = new Game(files);
        copy.playOnLiterals();   // WN3, as g
        copy.holdCausesOfDeathOff();   // R0b call 7: as g; the hold is not saved
        quietly(() -> copy.loadGameSave(11));
        copy.getAutoBuilder().setDebtLimit(AutoBuilder.DEBT_LIMIT_MOST, null);
        copy.setCashForTest(AutoBuilder.reserve(copy));
        copy.autoBuildProbeForTest = passReader(copy);
        quietly(() -> copy.simulateMonths(1));
        copy.autoBuildProbeForTest = null;
        int paybackInTheDecades = paybackOrders;
        Game roomy = new Game(files);
        roomy.playOnLiterals();   // WN3, as g
        roomy.holdCausesOfDeathOff();   // R0b call 7: as g; the hold is not saved
        quietly(() -> roomy.loadGameSave(11));
        withRoom(roomy);
        // ...and its limit at the most, as the first copy's (0.7.106): with a quarter of a scrapped plant's material
        // salvaged (Jerus's A23) this city stands a village at the decades' end, owing 250% of a year's GDP, and a pass
        // over its limit orders nothing - what is asserted here is the payback's, not the limit's.
        roomy.getAutoBuilder().setDebtLimit(AutoBuilder.DEBT_LIMIT_MOST, null);
        // ...its year of what a resident paid cleared (its state saved and put back without it), so its pass reads the
        // month's room whole, as a first pass does (AutoBuilder.paid()); and WEALTHY_CASH over its reserve.
        AutoBuilder.State st = roomy.getAutoBuilder().toState();
        st.paid = null;
        roomy.getAutoBuilder().restore(st);
        roomy.setCashForTest(AutoBuilder.reserve(roomy) + Founding.WEALTHY_CASH);
        roomy.autoBuildProbeForTest = passReader(roomy);
        quietly(() -> roomy.simulateMonths(1));
        roomy.autoBuildProbeForTest = null;
        out.printf("    (%d passes borrowed in the decades; the copy at the reserve borrowed %s)%n", borrowedInTheDecades,
                DecisionLog.money(copy.getAutoBuilder().getBorrowed() - g.getAutoBuilder().getBorrowed()));
        out.printf("    (%d orders of a building the payback holds in the decades and the first copy, %d in the copy given room)%n",
                paybackInTheDecades, paybackOrders - paybackInTheDecades);
        out.printf("    (%d months, %,d people at the end; %d passes, %d orders: %s)%n", g.getMonth(),
                g.getPopulationManager().getPopulation(), passes, ordered, builtBy);
        out.printf("    (after each pass, of %d services kept: %d at the target, %d with works under way, %d held %s,"
                + " %d with nothing to build)%n", kept, atTarget, works, held, heldBy, nothing);
        assertTrue("it ran a pass every month", passes >= months - 1);
        Observation.reached("fixture: it placed orders for at least three services", builtBy.size() >= 3);
        boolean borrowed = Observation.reached("fixture: it borrowed, on the funding page's bond, at least once",
                borrowingPasses > 0,
                "debt limit on borrowing passes");
        assertTrue("after every pass every service it keeps is at the margin's target, has works under way, or the"
                + " pass said why not (" + unexplained + " otherwise)", unexplained == 0);
        assertTrue("...and every reason it gave was true: no ground for one, a bond for one past the limit, one that would not"
                + " pay back (0.7.104; a budget short of one's running until then), no site output - and for the money, the"
                + " ground or the payback, for every building in the advice's ranking (0.7.101) (" + falseHolds + " not)",
                falseHolds == 0);
        Observation.reached("services at the target over the played run",
                String.format("...and most of the time at the target itself: %.1f%% of the services kept, the rest works under way or held",
                    100.0 * atTarget / Math.max(1, kept)),
                atTarget * 2 > kept,
                "");
        assertTrue("it builds nothing it may not order: its remit, or a sea terminal its own port measure ordered (" + outsideRemit
                + " other buildings rose in a pass)", outsideRemit == 0);
        assertTrue(String.format("...and a building outside its remit that did not rise in a pass is never taken for its own: %d read,"
                + " %d of them sea terminals, after %d passes that ordered something (%d taken)", outsideRead, terminalsRead, orderingPasses,
                outsideTaken), terminalsRead > 0 && orderingPasses > 0 && outsideTaken == 0);
        // ...a terminal ordered is the path's (WRS1: this city's first, a General Cargo Terminal at month 497; main's orders none).
        if (Observation.reached("fixture: it ordered a sea terminal", portOrders > 0, "a terminal's payback at the count placed"))
            assertTrue(String.format("...and every sea terminal it ordered pays back, at the count placed, on the cargo of its kind no other"
                    + " berth takes: %d orders (%d not)", portOrders, portUnpaid), portUnpaid == 0);
        out.printf("    (ground bought: %d orders in %d passes, %s for %s)%n", landOrders, landPasses,
                LandManager.areaWords(landSqFt), DecisionLog.money(landCost));
        boolean boughtGround = Observation.reached("fixture: it bought ground for its orders",
                landOrders > 0,
                "own-order ground purchases, land movement and bare-ground selection");
        if (boughtGround) assertTrue(String.format("it buys ground only for its own held orders: each placed, of a building it may order, short of ground"
                + " when weighed and covered by what it bought (%d of %d not)", landNotItsOwn, landOrders), landNotItsOwn == 0);
        if (boughtGround) assertTrue(String.format("...the city's ground grown in a pass by exactly the ground its orders bought (%d of %d passes not)",
                landMismatch, landPasses), landMismatch == 0);
        if (boughtGround) assertTrue("...and bare ground only: no field bought for its ore (" + oreBought + " offers held ore)", oreBought == 0);
        if (borrowed) assertTrue(String.format("it never borrows past the debt limit, the ground's price in what it borrowed: %d passes borrowed"
                + " (%d of them buying ground), the city's debt after them at most %.2f%% of a year's GDP against %.0f%%,"
                + " the limit that pass borrowed under (0.7.81; debt payments over revenue until then)",
                borrowingPasses, landBorrowPasses, worstShare * 100, worstLimit * 100), overLimit == 0);
        assertTrue(String.format("...and a pass that begins over it orders nothing and borrows nothing: %d passes began over it"
                + " (at most %.0f%% of a year's GDP), %d orders and %d bonds placed in them", overPasses, mostOver * 100,
                overOrders, overBonds), overOrders == 0 && overBonds == 0);
        assertTrue("...nor spends the cash under a month's tax, the reserve (" + underReserve + " passes did)", underReserve == 0);
        assertTrue("essential works in the remit never acquire a payback veto", paybackOrders == 0);
        assertTrue(String.format("...and every order of a building the payback holds paid back at the count placed, as the pass"
                + " weighed it (0.7.104; a staffed order within what the budget left until then): %d orders, %d not",
                paybackOrders, unpaid), unpaid == 0);
        out.printf("    (orders placed past the advice's first card, which the money or the ground would not pay for one of, or"
                + " which would not pay back: %d)%n", walked);
        return g;
    }

    /** The decades' reading of a pass, before and after it, by look() (0.7.102: a function, so the copy that borrows is read the same). */
    static java.util.function.Consumer<Boolean> passReader(Game g) {
        AutoBuilder ab = g.getAutoBuilder();
        long[][] before = new long[1][];
        double[] snap = new double[5];      // land owned, cash, reserve, the debt over GDP, bonds placed
        return after -> {
            if (!ab.isOn()) return;
            if (!after) {
                before[0] = standingAndOnSite(g);
                snap[0] = g.getLandManager().getOwnedSqFt();
                snap[1] = g.getCash();
                snap[2] = AutoBuilder.reserve(g);
                snap[3] = AutoBuilder.ratio(g);
                snap[4] = ab.getBonds();
                return;
            }
            look(g, ab, before[0], snap);
        };
    }

    /** Every template's standing and on-site count, by id. */
    static long[] standingAndOnSite(Game g) {
        BuildingManager bm = g.getBuildingManager();
        long[] site = bm.getUnderConstructionById();
        long[] out = new long[bm.getMaxTemplateId() + 1];
        for (BuildingsTemplate t : bm.getTemplates()) {
            out[t.getId()] = bm.getQuantity(t.getId()) + (t.getId() < site.length ? site[t.getId()] : 0);
        }
        return out;
    }

    /**
     * Whether `rose` more of a building in this pass are ones it may build: a remit building, or a sea terminal that the
     * pass's steps ordered at least as many of, for the port measure it serves. WHY (WRS1, 2026-12-11): the two checks
     * read inRemit() alone, but since FR3 the pass orders by orderable(), a terminal on its payback, and no terminal was
     * ever in the remit. The decades' city traded too little for one until WRS1's path reached 108,787 t of general
     * cargo a month. That the terminal was worth ordering is paysItsWay()'s.
     */
    static boolean mayBuild(AutoBuilder ab, BuildingsTemplate t, long rose) {
        if (AutoBuilder.inRemit(t)) return true;
        if (!AutoBuilder.orderable(t)) return false;
        long placed = 0;
        for (AutoBuilder.Step s : ab.steps()) {
            if (s.outcome() == AutoBuilder.Outcome.ORDERED && s.measure().kind() == BuildAdvice.Kind.PORT
                    && s.measure().serves(t) && t.getName().equals(s.building())) placed += s.ordered();
        }
        return placed > 0 && rose <= placed;
    }

    /**
     * Whether n of a terminal, on site by this pass's order, pay back on their kind's tonnes no other berth takes
     * (Ports.payingCount()). A single terminal can qualify on whole sea trade when none of its template stands
     * and those uncovered tonnes pay back a smaller terminal of its cargo kind (SL1, PTW1).
     */
    static boolean paysItsWay(Game g, BuildingsTemplate t, long n) {
        BuildingManager bm = g.getBuildingManager();
        double[] others = Ports.berthsOnSite(bm);
        others[t.berthCargo().ordinal()] -= n * Ports.berthMonth(t);
        double left = g.getPorts().uncovered(t.berthCargo(), Ports.berths(bm), others);
        double dial = g.getEconomyManager().getTaxPolicy().getPortDues();
        if (Ports.payingCount(left, Ports.berthMonth(t), dial) >= n) return true;
        if (n != 1 || bm.getQuantity(t.getId()) != 0
                || !Ports.berthPaysBack(g.getPorts().carriable(t.berthCargo()), Ports.berthMonth(t), dial)) return false;
        for (BuildingsTemplate o : bm.getKnownTemplates()) {
            if (Ports.isPort(o) && o.berthCargo() == t.berthCargo() && Ports.berthMonth(o) < Ports.berthMonth(t)
                    && Ports.berthPaysBack(left, Ports.berthMonth(o), dial)) return true;
        }
        return false;
    }

    /** One pass, read: what rose, what it did measure by measure, the debt, the cash and (0.7.104) the payback. */
    static void look(Game g, AutoBuilder ab, long[] before, double[] snap) {
        passes++;
        long[] now = standingAndOnSite(g);
        boolean anyOrder = ab.steps().stream().anyMatch(s -> s.outcome() == AutoBuilder.Outcome.ORDERED);
        if (anyOrder) orderingPasses++;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            int id = t.getId();
            if (id >= before.length) continue;
            if (now[id] > before[id]) {
                if (!mayBuild(ab, t, now[id] - before[id])) outsideRemit++;
            } else if (anyOrder && !AutoBuilder.inRemit(t)) {
                outsideRead++;
                if (Ports.isPort(t)) terminalsRead++;
                if (mayBuild(ab, t, 1)) outsideTaken++;
            }
        }
        // The ground it bought: each for an order of its own, short of ground when weighed; bare; the city's ground grown by exactly it.
        double grew = g.getLandManager().getOwnedSqFt() - snap[0], boughtSq = 0;
        boolean anyLand = false;
        for (AutoBuilder.Step s : ab.steps()) {
            if (s.land().isEmpty()) continue;
            anyLand = true;
            landOrders++;
            boughtSq += s.landSqFt();
            landSqFt += s.landSqFt();
            landCost += s.landCost();
            BuildingsTemplate t = g.getBuildingManager().getTemplateByName(s.building());
            if (s.outcome() != AutoBuilder.Outcome.ORDERED || t == null || !mayBuild(ab, t, s.ordered()) || !(s.landShort() > 0)
                    || s.landSqFt() < s.landShort()) landNotItsOwn++;
            for (LandParcel p : s.land()) if (!LandMarket.bareGround(p)) oreBought++;
        }
        if (anyLand || grew != 0) {
            landPasses++;
            if (Math.abs(grew - boughtSq) > 1e-6 * Math.max(1, boughtSq)) landMismatch++;
        }
        double raised = 0;
        for (AutoBuilder.Step s : ab.steps()) {
            raised += s.borrowed();
            if (s.outcome() == AutoBuilder.Outcome.ORDERED) {
                ordered++;
                builtBy.merge(s.measure().label(), s.ordered(), Long::sum);
                BuildingsTemplate t = g.getBuildingManager().getTemplateByName(s.building());
                if (Ports.isPort(t)) {
                    portOrders++;
                    if (!paysItsWay(g, t, s.ordered())) portUnpaid++;
                }
                // A building the payback holds (0.7.104): paid back at the count placed, as weighed - its running that
                // count's, read again after the pass (the month's wages and prices stand; what it ordered is on site).
                if (t != null && AutoBuilder.paysBackFirst(s.measure(), t)) {
                    paybackOrders++;
                    AutoBuilder.Payback pb = s.payback();
                    double runs = s.ordered() * Math.max(0, BuildAdvice.running(g, t, new LinkedHashMap<>()));
                    if (pb == null || !pb.paysBack() || Math.abs(pb.runs() - runs) > .00001 * Math.max(1, runs)) unpaid++;
                }
            }
        }
        for (AutoBuilder.Entry e : ab.log()) if (e.month() == g.getMonth() && e.why().contains("so the next in its ranking")) walked++;
        if (raised > 0) {
            borrowingPasses++;
            if (anyLand) landBorrowPasses++;
            double share = AutoBuilder.ratio(g);
            // ...and the limit that pass borrowed under (0.7.102): the copy that borrows at the decades' end has its own.
            if (share >= worstShare) worstLimit = ab.getDebtLimit();
            worstShare = Math.max(worstShare, share);
            if (!(share <= ab.getDebtLimit() + 1e-12)) overLimit++;
        }
        // A pass that began over the limit (0.7.81): it builds nothing and borrows nothing, the toggle off as here.
        if (!(snap[3] <= ab.getDebtLimit()) && !ab.isCashAnyway()) {
            overPasses++;
            mostOver = Math.max(mostOver, snap[3]);
            for (AutoBuilder.Step s : ab.steps()) if (s.outcome() == AutoBuilder.Outcome.ORDERED) overOrders++;
            if (ab.getBonds() > snap[4]) overBonds++;
        }
        if (g.getCash() < Math.min(snap[1], snap[2]) - 1e-6) underReserve++;

        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        Map<BuildAdvice.Measure, AutoBuilder.Step> stepOf = new LinkedHashMap<>();
        for (AutoBuilder.Step s : ab.steps()) stepOf.put(s.measure(), s);
        for (BuildAdvice.Measure m : AutoBuilder.remit(g, all)) {
            AutoBuilder.Step s = stepOf.get(m);
            if (s == null) continue;               // kept after the pass, not before it: its first building came due
            kept++;
            boolean at = ab.atTarget(g, m);
            boolean site = BuildAdvice.units(BuildAdvice.onSite(g, m)) > 0;
            if (at) atTarget++;
            else if (site) works++;
            else if (s.outcome() == AutoBuilder.Outcome.HELD) {
                held++;
                heldBy.merge(s.cut(), 1, Integer::sum);
                if (!holdIsTrue(g, ab, s)) {
                    falseHolds++;
                    if (falseHolds <= 3) out.println("    (a hold not true at m" + g.getMonth() + ": " + s + ")");
                }
            } else if (s.outcome() == AutoBuilder.Outcome.NOTHING) nothing++;
            else unexplained++;
        }
    }

    /**
     * A hold, checked after the pass against the city as the pass left it. A
     * paving's (its building "Gravel Road, paved", 0.7.70) is weighed as the
     * pass weighs it: no ground, its cost the paving's quote (Game.quotePave())
     * - until 0.7.99 it was looked up as a template by that name, found none,
     * and was counted untrue; no run had held a paving for its money before.
     * And since 0.7.101 a hold for the money, the ground or (since 0.7.104)
     * the payback - the budget until then - is true
     * only when no building in the advice's ranking could be run and paid for
     * one of (noneOtherPays()): the pass walks the ranking before it holds.
     */
    static boolean holdIsTrue(Game g, AutoBuilder ab, AutoBuilder.Step s) {
        if (s.building() == null) {
            if (s.cut() != AutoBuilder.Cut.CASH && s.cut() != AutoBuilder.Cut.DEBT) return false;
            for (AutoBuilder.Step earlier : ab.steps()) {
                if (earlier == s) break;
                if (earlier.building() == null || !AutoBuilder.essential(earlier.measure())) continue;
                double[] sd = BuildAdvice.supplyDemand(g, earlier.measure(), Map.of());
                boolean shortNow = BuildAdvice.warranted(g, earlier.measure()) && sd[1] > sd[0];
                boolean moneyHold = (earlier.cut() == AutoBuilder.Cut.CASH || earlier.cut() == AutoBuilder.Cut.DEBT)
                        && (earlier.outcome() == AutoBuilder.Outcome.HELD || earlier.ordered() < earlier.wanted());
                if (shortNow && moneyHold && noneOtherPays(g, ab, earlier.measure())) return true;
            }
            return false;
        }
        boolean own = heldBuildingIsTrue(g, ab, s);
        if (!own) return false;
        boolean money = s.cut() == AutoBuilder.Cut.DEBT || s.cut() == AutoBuilder.Cut.CASH || s.cut() == AutoBuilder.Cut.GROUND
                || s.cut() == AutoBuilder.Cut.PAYBACK;
        // Over the limit with the toggle off nothing is paid for: the pass holds at once.
        if (!money || (!ab.within(g) && !ab.isCashAnyway())) return true;
        return noneOtherPays(g, ab, s.measure());
    }

    /** The advice's ranking for a measure walked as the pass walks it (0.7.101), on the city as the pass left it: none of its buildings pays back (0.7.104; is run by the budget until then) and is paid for one of, its ground and all. */
    static boolean noneOtherPays(Game g, AutoBuilder ab, BuildAdvice.Measure m) {
        java.util.Set<BuildingsTemplate> skip = new java.util.HashSet<>();
        boolean noPaving = false;
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        for (int guard = 0; guard < 64; guard++) {
            BuildAdvice.Suggestion c = BuildAdvice.suggestFor(g, AutoBuilder.rowFor(all, m), m, g.getCash(),
                    g.getLandManager().getAvailableSqFt(), ab.getSlack(), skip, noPaving, true);
            if (c == null || c.count() < 1 || !AutoBuilder.inRemit(c.template())) return true;
            if (paysForOne(g, ab, m, c, AutoBuilder.firstOfAKind(g, m) && !AutoBuilder.essential(m))) return false;
            if (c.paving()) noPaving = true; else skip.add(c.template());
        }
        return false;
    }

    /** Whether one of a card pays back where the payback holds it (0.7.104; is run by the budget until then) and is paid for, its ground and all: at or under the limit by the cash over the reserve and past it a bond that keeps the debt within it - a first of a kind by the cash alone (0.7.101); over it by the cash alone with the toggle on - the pass's rule, written out. */
    static boolean paysForOne(Game g, AutoBuilder ab, BuildAdvice.Measure m, BuildAdvice.Suggestion c, boolean fromCash) {
        if (!c.paving() && AutoBuilder.paysBackFirst(m, c.template()) && !ab.payback(g, m, c, 1).paysBack()) return false;
        AutoBuilder.Ground ground = c.paving() ? new AutoBuilder.Ground(List.of(), 0, true) : AutoBuilder.groundFor(g, c.template(), 1);
        if (ground == null) return false;
        double total = (c.paving() ? g.quotePave(1).total : g.quoteBuild(c.template(), 1).total) + ground.cash();
        double gap = AutoBuilder.gapFor(g, total);
        if (!ab.within(g)) return ab.isCashAnyway() && !(gap > 0);
        if (!(gap > 0)) return true;
        if (fromCash) return false;
        if (!(ab.getDebtLimit() > 0)) return false;
        DebtQuote q = AutoBuilder.bondFor(g, gap);
        return q != null && AutoBuilder.ratioAfter(g, q) <= ab.getDebtLimit();
    }

    /** The advice's card for a measure whose building is t, walking its ranking as the pass does (0.7.104): null where t is not in it. */
    static BuildAdvice.Suggestion cardFor(Game g, AutoBuilder ab, BuildAdvice.Measure m, BuildingsTemplate t) {
        java.util.Set<BuildingsTemplate> skip = new java.util.HashSet<>();
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        for (int guard = 0; guard < 64; guard++) {
            BuildAdvice.Suggestion c = BuildAdvice.suggestFor(g, AutoBuilder.rowFor(all, m), m, g.getCash(),
                    g.getLandManager().getAvailableSqFt(), ab.getSlack(), skip, true, true);
            if (c == null) return null;
            if (c.template() == t) return c;
            skip.add(c.template());
        }
        return null;
    }

    /** The held building's own reason, true after the pass. */
    static boolean heldBuildingIsTrue(Game g, AutoBuilder ab, AutoBuilder.Step s) {
        boolean paving = s.building().equals(ConstructionControl.PAVE_FROM + ", paved");
        if (paving && s.cut() == AutoBuilder.Cut.DEBT) {
            if (!ab.within(g)) return !ab.isCashAnyway();
            double gap = AutoBuilder.gapFor(g, g.quotePave(1).total);
            if (!(gap > 0)) return false;
            if (!(ab.getDebtLimit() > 0)) return true;
            DebtQuote q = AutoBuilder.bondFor(g, gap);
            return q == null || AutoBuilder.ratioAfter(g, q) > ab.getDebtLimit();
        }
        if (paving && s.cut() == AutoBuilder.Cut.CASH) {
            return !ab.within(g) && ab.isCashAnyway() && AutoBuilder.gapFor(g, g.quotePave(1).total) > 0;
        }
        BuildingsTemplate t = g.getBuildingManager().getTemplateByName(paving ? ConstructionControl.PAVE_TO : s.building());
        switch (s.cut()) {
            case GROUND:
                // No ground free for one, and (0.7.77) no bare ground on offer to buy for it - or (0.7.101) the city over its ground.
                return t != null && t.getLandSqFt() > g.getLandManager().getAvailableSqFt() && AutoBuilder.groundFor(g, t, 1) == null;
            case PAYBACK: {
                // One would not pay back (0.7.104), as the pass weighed it and read again on the card after the pass: the
                // pass's later orders only add to what each resident costs the city's other services.
                BuildAdvice.Suggestion card = t == null ? null : cardFor(g, ab, s.measure(), t);
                return s.payback() != null && !s.payback().paysBack() && card != null
                        && !ab.payback(g, s.measure(), card, 1).paysBack();
            }
            case BUILDERS:
                if (t == null) return false;
                Game.BuildQuote quote = paving ? g.quotePave(1) : g.quoteBuild(t, 1);
                if (Double.isNaN(quote.months)) return true;
                // PW3 (the R mend): the twin reads as AutoBuilder.crewLimit() and pendingDelay() do: short now is BuildAdvice.lacksNow() (power's peak block in the year's highest month, not the plan's peak hour).
                if (AutoBuilder.essential(s.measure())
                        && BuildAdvice.lacksNow(g, s.measure())) return false;
                double points = t.getConstructionPoints() + quote.prepPoints + quote.worksPoints
                        + quote.bridgePoints + quote.deepWaterPoints;
                double output = g.getBuildingOutputAtEveryPost();
                for (BuildAdvice.Measure current : AutoBuilder.remit(g, CityNeeds.measure(g, CityNeeds.PLAIN))) {
                    if (!AutoBuilder.essential(current)
                            || !BuildAdvice.lacksNow(g, current)) continue;
                    Double due = ab.toState().pendingUntil.get(current.label());
                    if (due == null) continue;
                    double before = Double.POSITIVE_INFINITY, after = Double.POSITIVE_INFINITY;
                    for (BuildingsTemplate site : BuildAdvice.onSite(g, current).keySet()) {
                        if (current.kind() == BuildAdvice.Kind.HIGHWAYS && !current.serves(site)) continue;
                        double old = g.getBuildingManager().siteUnitMonths(site, 1, output);
                        double proposed = g.getBuildingManager().siteUnitMonthsAfter(site, 1, output, t, 1, points);
                        if (Double.isFinite(old)) before = Math.min(before, old);
                        if (Double.isFinite(proposed)) after = Math.min(after, proposed);
                    }
                    if (Double.isFinite(before) && after > before + 1e-9
                            && g.getMonth() + Math.ceil(after - 1e-9) > due) return true;
                }
                return false;
            case DEBT: {
                if (t == null) return false;
                // Over the limit (0.7.81), the toggle off: it builds nothing, whatever the cash.
                if (!ab.within(g)) return !ab.isCashAnyway();
                // One and (0.7.77) the ground it lacks.
                AutoBuilder.Ground ground = AutoBuilder.groundFor(g, t, 1);
                if (ground == null) return false;
                double gap = AutoBuilder.gapFor(g, g.quoteBuild(t, 1).total + ground.cash());
                if (!(gap > 0)) return false;
                if (!(ab.getDebtLimit() > 0)) return true;
                DebtQuote q = AutoBuilder.bondFor(g, gap);
                return q == null || AutoBuilder.ratioAfter(g, q) > ab.getDebtLimit();
            }
            case CASH: {
                // Over the limit with Build from cash anyway on (0.7.81), or (0.7.101) a first of a kind where there is none,
                // paid from the cash alone: the cash over the reserve short of one and its ground.
                boolean first = AutoBuilder.firstOfAKind(g, s.measure()) && !AutoBuilder.essential(s.measure()) && ab.within(g);
                if (t == null || !(first || (!ab.within(g) && ab.isCashAnyway()))) return false;
                AutoBuilder.Ground ground = AutoBuilder.groundFor(g, t, 1);
                return ground != null && AutoBuilder.gapFor(g, g.quoteBuild(t, 1).total + ground.cash()) > 0;
            }
            default:
                return false;
        }
    }

    /* ---------------------------------------------------------------- 4 */

    static void savedAndLoaded(Path root, Game g) {
        out.println("\n--- 4. a saved city plays on as the one it was saved from ---");
        int slot = 10;
        boolean[] saved = new boolean[1];
        // OE1 (2026-11-20): the decades' city on the first-plant estimate let everybody it had a bed for pay (affordability 1 at
        // month 600), and the general care asserted below to turn people away for its fee (SZ1) rested on the city's own path. The
        // fixture causes it before the save: a month at the most the clinic fees can be (TaxPolicy.MAX_HEALTH_FEE_SCALE), the fees
        // then put back, so that the saved month turned people away and the 36 months after are played at the city's own fees.
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        double fees = tax.getHealthFeeScale();
        tax.setHealthFeeScale(TaxPolicy.MAX_HEALTH_FEE_SCALE);
        quietly(() -> g.simulateMonths(1));
        tax.setHealthFeeScale(fees);
        g.getHealthcare().setFeeScale(fees);   // told now, as each month tells it: the twin loads at the policy's
        quietly(() -> saved[0] = g.saveGame(slot, "autobuildcheck").ok);
        assertTrue("fixture: the decades' city, auto-build on, saved", saved[0] && g.getAutoBuilder().isOn());
        GameFiles files = new GameFiles(root.resolve("decades").resolve("data"), root.resolve("decades").resolve("no-legacy"));
        Game back = new Game(files);
        back.playOnLiterals();   // WN3, as g (decades())
        back.holdCausesOfDeathOff();   // R0b call 7: as g (decades()); the hold is not saved
        quietly(() -> back.loadGameSave(slot));
        // XR1 (2026-10-21): the decades' city is held at its rate (decades()), and a pin is a fixture's, not the save's:
        // the twin is held at the same rate, or it floats alone and the two are two cities.
        back.getForeignAccounts().pinRate(g.getForeignAccounts().getRate());
        AutoBuilder a = g.getAutoBuilder(), b = back.getAutoBuilder();
        assertTrue("it loads on, at the same margin, limit and Build from cash anyway, with the same log, totals and holds",
                back.getLoadFailure() == null && b.isOn() && b.getSlack() == a.getSlack() && b.getDebtLimit() == a.getDebtLimit()
                        && b.isCashAnyway() == a.isCashAnyway()
                        && b.log().size() == a.log().size() && b.getOrders() == a.getOrders()
                        && b.getBuildings() == a.getBuildings() && b.held().equals(a.held()));
        cents("...what a resident pays the city, as the payback reads it (0.7.104; the revenue it read the budget against until"
                + " then)", b.paid(back), a.paid(g));
        cents("...the debt it reads the limit against (0.7.81)", AutoBuilder.debt(back), AutoBuilder.debt(g));
        cents("...and the year of GDP it sets the debt against", AutoBuilder.annualGdp(back), AutoBuilder.annualGdp(g));
        int months = 36, drift = 0, ordersBefore = a.getOrders();
        // Ground for both, the same: the decades ended short of it, and a city that can build nothing proves little.
        for (Game c : new Game[] { g, back }) c.getLandManager().setOwnedSqFt(c.getLandManager().getOwnedSqFt() + 50_000_000L);
        // ...and room for both, the same (withRoom()): since 0.7.102 the decades end with the city spending past its revenue
        // - $73,708k a month against $59,907k at the first pass after them at 0.7.102, the repairs $4,816k of it - and a city that
        // orders nothing proves as little (the budget held every staffed service there until 0.7.104; the payback reads
        // what a resident pays and costs the city, the same in both, since).
        for (Game c : new Game[] { g, back }) withRoom(c);
        // SZ1: live lots changed this played city enough to expose a lost
        // carried flow: a reload forgot offered care, saw nobody priced out,
        // and skipped the live city's first General care order at m601.
        assertTrue("fixture: the saved city turned people away from general care for its fee",
                g.getHealthcare().getPricedOut(CareType.GENERAL) > 0);
        for (CareType care : new CareType[] { CareType.CHILDCARE, CareType.GENERAL, CareType.SENIOR }) {
            cents(care.getLabel() + ": the offered care survives the load",
                    back.getHealthcare().getOffered(care), g.getHealthcare().getOffered(care));
            cents(care.getLabel() + ": the priced-out people survive the load",
                    back.getHealthcare().getPricedOut(care), g.getHealthcare().getPricedOut(care));
            cents(care.getLabel() + ": the share who could pay survives the load",
                    back.getHealthcare().getAffordability(care), g.getHealthcare().getAffordability(care));
        }
        double worst = 0;
        String first = null;
        for (int i = 0; i < months; i++) {
            quietly(() -> { g.simulateMonths(1); back.simulateMonths(1); });
            double[][] pairs = {
                    { g.getCash(), back.getCash() },
                    { g.getDebtManager().getAllPrincipal(), back.getDebtManager().getAllPrincipal() },
                    { a.getSpent(), b.getSpent() }, { a.getBorrowed(), b.getBorrowed() },
                    { g.getPopulationManager().getPopulation(), back.getPopulationManager().getPopulation() },
                    { g.getLandManager().getOwnedSqFt(), back.getLandManager().getOwnedSqFt() },
                    { a.getLandSpent(), b.getLandSpent() }, { a.getLandOffers(), b.getLandOffers() } };
            String[] names = { "cash", "debt", "spent", "borrowed", "people", "ground owned", "ground bought", "offers bought" };
            for (int k = 0; k < pairs.length; k++) {
                double d = Math.abs(pairs[k][0] - pairs[k][1]);
                worst = Math.max(worst, d);
                if (d > .00001) { drift++; if (first == null) first = "m" + g.getMonth() + " " + names[k]; }
            }
            if (!java.util.Arrays.equals(standingAndOnSite(g), standingAndOnSite(back))) {
                drift++;
                if (first == null) first = "m" + g.getMonth() + " buildings";
            }
            if (a.getOrders() != b.getOrders() || !a.held().equals(b.held())) {
                drift++;
                if (first == null) first = "m" + g.getMonth() + " its log";
            }
        }
        assertTrue(String.format("both run on %d months, it ordering in both (%d orders now): the cash, the debt, what it"
                        + " spent and borrowed, the ground it owns and what it bought, the people, every building and site and"
                        + " its log the same each month, to the cent (worst %.2g%s)", months, a.getOrders(), worst,
                        first == null ? "" : ", first " + first),
                drift == 0);
        assertTrue("fixture: ...and it placed orders in those months (" + (a.getOrders() - ordersBefore) + ")",
                a.getOrders() > ordersBefore);
        AutoBuilder.State st = a.toState();
        String json = new com.google.gson.Gson().toJson(st);
        AutoBuilder c = new AutoBuilder();
        c.restore(new com.google.gson.Gson().fromJson(json, AutoBuilder.State.class));
        boolean landLogged = true;
        for (int i = 0; i < a.log().size(); i++) {
            AutoBuilder.Entry x = a.log().get(i), y = c.log().get(i);
            landLogged &= x.landSqFt() == y.landSqFt() && x.landCost() == y.landCost() && x.landWhere().equals(y.landWhere());
        }
        a.setCashAnyway(true, null);
        AutoBuilder c2 = new AutoBuilder();
        c2.restore(new com.google.gson.Gson().fromJson(new com.google.gson.Gson().toJson(a.toState()), AutoBuilder.State.class));
        a.setCashAnyway(false, null);
        assertTrue("its state through the save's own Gson: the same settings, log and totals, the ground it bought among them,"
                        + " and Build from cash anyway on and off",
                c.isOn() == a.isOn() && c.getSlack() == a.getSlack() && c.getDebtLimit() == a.getDebtLimit()
                        && c.isCashAnyway() == a.isCashAnyway() && c2.isCashAnyway() && c.log().size() == a.log().size()
                        && c.getSpent() == a.getSpent() && c.getBorrowed() == a.getBorrowed() && landLogged
                        && c.getLandSqFt() == a.getLandSqFt() && c.getLandSpent() == a.getLandSpent()
                        && c.getLandOffers() == a.getLandOffers());
    }

    /**
     * A city buying its ground, saved and loaded (0.7.77): the town with no
     * ground free, it on, saved before its first pass; both run on with it on
     * - the cash, the debt, the ground owned and what it bought, every
     * building and site, its log - month by month, to the cent. The town's
     * businesses are held from investing (ChildcareCheck.town()), a
     * harness's hold no save carries: the loaded copy is held the same.
     */
    static void groundSavedAndLoaded(Path root) {
        Game g = noGround(root, "groundsave");
        AutoBuilder a = g.getAutoBuilder();
        a.setOn(true, null);
        int slot = 10;
        boolean[] saved = new boolean[1];
        quietly(() -> saved[0] = g.saveGame(slot, "autobuildcheck ground").ok);
        GameFiles files = new GameFiles(root.resolve("groundsave"), root.resolve("groundsave-no-legacy"));
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(slot));
        for (Sector sc : back.getSectors().all()) back.getBusinessInvestment().holdSector(sc.key());
        AutoBuilder b = back.getAutoBuilder();
        assertTrue("fixture: the town with no ground free, auto-build on, saved and loaded on, with the same ground",
                saved[0] && back.getLoadFailure() == null && b.isOn()
                        && back.getLandManager().getOwnedSqFt() == g.getLandManager().getOwnedSqFt()
                        && back.getLandManager().getAvailableSqFt() == g.getLandManager().getAvailableSqFt());
        int months = 24, drift = 0, offersBefore = a.getLandOffers();
        double worst = 0;
        String first = null;
        for (int i = 0; i < months; i++) {
            quietly(() -> { g.simulateMonths(1); back.simulateMonths(1); });
            double[][] pairs = {
                    { g.getCash(), back.getCash() },
                    { g.getDebtManager().getAllPrincipal(), back.getDebtManager().getAllPrincipal() },
                    { g.getLandManager().getOwnedSqFt(), back.getLandManager().getOwnedSqFt() },
                    { a.getLandSpent(), b.getLandSpent() }, { a.getLandSqFt(), b.getLandSqFt() }, { a.getLandOffers(), b.getLandOffers() },
                    { a.getSpent(), b.getSpent() }, { a.getBorrowed(), b.getBorrowed() } };
            String[] names = { "cash", "debt", "ground owned", "ground's price", "ground bought", "offers bought", "spent", "borrowed" };
            for (int k = 0; k < pairs.length; k++) {
                double d = Math.abs(pairs[k][0] - pairs[k][1]);
                worst = Math.max(worst, d);
                if (d > .00001) { drift++; if (first == null) first = "m" + g.getMonth() + " " + names[k]; }
            }
            if (!java.util.Arrays.equals(standingAndOnSite(g), standingAndOnSite(back)) || a.getOrders() != b.getOrders()
                    || !a.held().equals(b.held()) || !a.bought().equals(b.bought())) {
                drift++;
                if (first == null) first = "m" + g.getMonth() + " buildings or its log";
            }
        }
        assertTrue(String.format("both run on %d months: the cash, the debt, the ground owned and what it bought, every building and"
                        + " site and its log the same each month, to the cent (worst %.2g%s)", months, worst,
                        first == null ? "" : ", first " + first), drift == 0);
        Observation.reached("groundSavedAndLoaded: fixture: ...and it bought ground in those months",
                "fixture: ...and it bought ground in those months (" + (a.getLandOffers() - offersBefore) + " offers)",
                a.getLandOffers() > offersBefore,
                "");
    }

    /* ---------------------------------------------------------------- 5 */

    static void whatHoldsIt(Path root) {
        out.println("\n--- 5. what holds it back, caused ---");
        BuildAdvice.Measure general = BuildAdvice.Measure.care(CareType.GENERAL);
        BuildAdvice.Measure roads = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);

        theGround(root);

        // The debt limit.
        Game d = ChildcareCheck.town(root, "limit");
        AutoBuilder ad = d.getAutoBuilder();
        d.setCashForTest(AutoBuilder.reserve(d));
        ad.setDebtLimit(0, null);
        ad.setOn(true, null);
        int[] paper = new int[2];
        d.autoBuildProbeForTest = after -> paper[after ? 1 : 0] = d.getDebtManager().getDebt().size();
        quietly(() -> d.simulateMonths(1));
        d.autoBuildProbeForTest = null;
        AutoBuilder.Step sd = stepFor(ad, roads);
        assertTrue("fixture: the town short of road, its cash at a month's tax", sd != null
                && sd.outcome() != AutoBuilder.Outcome.AHEAD);
        assertTrue("a debt limit of 0%: it holds and borrows nothing", sd != null && sd.outcome() == AutoBuilder.Outcome.HELD
                && sd.cut() == AutoBuilder.Cut.DEBT && ad.getBonds() == 0 && paper[1] == paper[0]);
        Game e = ChildcareCheck.town(root, "limit2");
        AutoBuilder ae = e.getAutoBuilder();
        e.setCashForTest(AutoBuilder.reserve(e));
        ae.setDebtLimit(AutoBuilder.DEBT_LIMIT_MOST, null);
        ae.setOn(true, null);
        double cashBefore = e.getCash(), reserve = AutoBuilder.reserve(e), shareBefore = AutoBuilder.ratio(e);
        double debtBefore = AutoBuilder.debt(e);
        double[] shareAfter = { Double.NaN };
        e.autoBuildProbeForTest = after -> { if (after) shareAfter[0] = AutoBuilder.ratio(e); };
        quietly(() -> e.simulateMonths(1));
        e.autoBuildProbeForTest = null;
        AutoBuilder.Step se = stepFor(ae, roads);
        assertTrue(String.format("at %.0f%% of a year's GDP, it borrows on the funding page's bond for what the cash over the"
                        + " reserve does not cover, and orders: the city's debt from %.2f%% to %.2f%% of a year's GDP",
                        AutoBuilder.DEBT_LIMIT_MOST * 100, shareBefore * 100, shareAfter[0] * 100),
                se != null && se.outcome() == AutoBuilder.Outcome.ORDERED && se.borrowed() > 0
                && shareAfter[0] <= AutoBuilder.DEBT_LIMIT_MOST && ae.getBonds() >= 1 && cashBefore <= reserve + 1e-6);

        theLimit(root, roads);

        // AN ESSENTIAL SERVICE ON A DEFICIT (0.7.104, Jerus: "Only the debt limit applies to them, and running a deficit to
        // have them is fine"): a town spending past its revenue - every one of its services' bills, and as much again - is
        // short of general care, and orders it; the budget held it there until then.
        Game f = repaid(ChildcareCheck.town(root, "deficit"));   // HL1: see repay()
        AutoBuilder af = f.getAutoBuilder();
        af.setOn(true, null);
        double[] balance = { Double.NaN };
        f.autoBuildProbeForTest = after -> { if (!after) balance[0] = f.getEconomyManager().getNationalAccounts().getBalance(); };
        f.getEconomyManager().setHealthcare(f.getEconomyManager().getNationalAccounts().getTotalRevenue() * 2, 0);
        f.getEconomyManager().refreshGovernmentAccounts(0, 0, 0, 0);
        quietly(() -> f.simulateMonths(1));
        f.autoBuildProbeForTest = null;
        AutoBuilder.Step sf = stepFor(af, general);
        assertTrue(String.format("fixture: the town spends past its revenue (%s a month) and is short of general care, within the"
                        + " limit", DecisionLog.money(balance[0])), balance[0] < 0 && sf != null
                && sf.outcome() != AutoBuilder.Outcome.AHEAD && af.within(f));
        assertTrue(String.format("an essential service is ordered on the deficit: %s general care, nothing weighed for its payback"
                        + " (0.7.104; held for the budget until then)", sf == null ? "no" : sf.ordered() + " " + sf.building()),
                sf != null && sf.outcome() == AutoBuilder.Outcome.ORDERED && sf.payback() == null
                        && AutoBuilder.essential(general) && !AutoBuilder.paysBackFirst(general,
                        f.getBuildingManager().getTemplateByName(sf.building())));

        // A first police station (0.7.101): kept where there is none, however far past the need one goes.
        Game p = ChildcareCheck.town(root, "police");
        BuildAdvice.Measure police = BuildAdvice.Measure.of(BuildAdvice.Kind.POLICE);
        BuildingsTemplate station = p.getBuildingManager().getTemplateByName("Police Station");
        quietly(() -> p.getBuildingManager().retire(station, p.getBuildingManager().getQuantity(station.getId())));
        double[] sdp = BuildAdvice.supplyDemand(p, police, new LinkedHashMap<>());
        List<CityNeeds.Need> all = CityNeeds.measure(p, CityNeeds.PLAIN);
        assertTrue(String.format("fixture: a town with no station, needing %,.0f officers - under half a station's %d",
                sdp[1], station.getCapacity()), AutoBuilder.serving(p, police) == 0
                && sdp[1] - sdp[0] < .5 * station.getCapacity());
        assertTrue("a first police station is a service it keeps where there is none, however far past the need one goes"
                + " (0.7.101; it waited for half a station's worth until then)", AutoBuilder.remit(p, all).contains(police));

        // A first school (0.7.101): Jerus's "at first it doesnt build schools ... sure its at 0% but building one would put it at 20000%".
        Game k = ChildcareCheck.town(root, "school");
        // HL1 + main's HW1 (2026-11-18): this school now must be ordered, so cause the same debt room as its positive twin below.
        // The bill's imported upkeep lowers GDP, putting the untouched town over the debt limit; paying its advances changes no payback.
        System.out.printf("   first-school fixture before repayment: debt %.1f%% of a year's GDP, limit %.1f%%%n",
                100 * AutoBuilder.ratio(k), 100 * k.getAutoBuilder().getDebtLimit());
        repaid(k);
        BuildAdvice.Measure elementary = BuildAdvice.Measure.school(EducationType.ELEMENTARY);
        BuildingsTemplate school = null;
        for (BuildingsTemplate t : k.getBuildingManager().getTemplates()) if (t.getTeaches() == EducationType.ELEMENTARY) school = t;
        BuildingsTemplate sc = school;
        quietly(() -> k.getBuildingManager().retire(sc, k.getBuildingManager().getQuantity(sc.getId())));
        warrantElementary(k);
        double[] sdk = BuildAdvice.supplyDemand(k, elementary, new LinkedHashMap<>());
        AutoBuilder ak = k.getAutoBuilder();
        assertTrue(String.format("fixture: a town with no elementary school, %,.0f children for it - %.0f%% of one school's %d"
                        + " places, which one would serve %,.0f%%", sdk[1], 100 * sdk[1] / sc.getCapacity(), sc.getCapacity(),
                        100 * sc.getCapacity() / Math.max(1, sdk[1])),
                sdk[0] == 0 && sdk[1] > 0 && sdk[1] < .5 * sc.getCapacity());
        // HW1: schools are essential too. What the residents pay still falls short of what each costs, but the first school
        // is ordered without a payback veto; the debt-limit refusal itself is caused and asserted separately above.
        ak.setOn(true, null);
        // ...the school's running and what a resident pays read as the pass left the town, before its month runs.
        double[] readK = { Double.NaN, Double.NaN };
        k.autoBuildProbeForTest = after -> {
            if (after) { readK[0] = BuildAdvice.running(k, sc, new LinkedHashMap<>()); readK[1] = ak.paid(k); }
        };
        quietly(() -> k.simulateMonths(1));
        k.autoBuildProbeForTest = null;
        AutoBuilder.Step sk = stepFor(ak, elementary);
        AutoBuilder.Payback pk = sk == null ? null : sk.payback();
        assertTrue("the first warranted school is essential and ordered without a payback veto",
                sk != null && sk.ordered() > 0 && pk == null && AutoBuilder.essential(elementary)
                        && !AutoBuilder.paysBackFirst(elementary, sc));
        Notice nk = k.getInbox().live("autobuild");
        String bodyK = nk == null ? "" : String.join(" ", nk.getBody());
        assertTrue("the inbox does not invent a payback refusal for the essential school",
                !bodyK.contains("would not pay back"));
        // ...and its twin given room (withRoom()) - its health and education bills cleared, ROOM more in property tax: one
        // pays back, and is ordered.
        Game k2 = repaid(ChildcareCheck.town(root, "school-room"));   // HL1: see repay()
        BuildingsTemplate sc1 = k2.getBuildingManager().getTemplateByName(sc.getName());
        quietly(() -> k2.getBuildingManager().retire(sc1, k2.getBuildingManager().getQuantity(sc1.getId())));
        warrantElementary(k2);
        withRoom(k2);
        AutoBuilder ak2 = k2.getAutoBuilder();
        ak2.setOn(true, null);
        quietly(() -> k2.simulateMonths(1));
        AutoBuilder.Step sk2 = stepFor(ak2, elementary);
        AutoBuilder.Payback pk2 = sk2 == null ? null : sk2.payback();
        assertTrue("the twin with fiscal room also orders its first school without weighing a payback",
                sk2 != null && sk2.ordered() > 0 && pk2 == null && sk2.building().equals(sc.getName()));

        // ...and from the cash alone (0.7.101: "even tho it has the money"): the twin with its cash at a month's tax, the limit
        // at the most, holds it - no bond - and says why.
        Game c = ChildcareCheck.town(root, "school-cash");
        BuildingsTemplate sc2 = c.getBuildingManager().getTemplateByName(sc.getName());
        quietly(() -> c.getBuildingManager().retire(sc2, c.getBuildingManager().getQuantity(sc2.getId())));
        warrantElementary(c);
        withRoom(c);
        c.setCashForTest(AutoBuilder.reserve(c));
        AutoBuilder ac = c.getAutoBuilder();
        ac.setDebtLimit(AutoBuilder.DEBT_LIMIT_MOST, null);
        ac.setOn(true, null);
        quietly(() -> c.simulateMonths(1));
        AutoBuilder.Step scc = stepFor(ac, elementary);
        assertTrue("a first essential school follows the debt and funding rules, without a first-kind cash-only veto",
                scc != null && scc.cut() != AutoBuilder.Cut.CASH && scc.cut() != AutoBuilder.Cut.PAYBACK
                        && !String.join(" ", ac.held()).contains("a first one where there is none is built from the cash"));

        theWalk(root);
        overFull(root);
    }

    /* ---------------------------------------------------------------- 6 */

    /**
     * THE ADVICE'S CARD CARRIES THE PAYBACK'S VERDICT (PT1-M3; Jerus,
     * 2026-10-12: "yes do rec"). At month 304 of his city WHAT WOULD HELP
     * MOST offered a Middle School and a Police Station that automatic
     * building held back, and only the inbox said why. Section 5's town with
     * no elementary school is the fixture: its first school would not pay
     * back, so the pass holds it while the advice offers it - the
     * disagreement, caused; given room (withRoom()) the next month, it pays
     * back and is ordered.
     */
    static void theCardsVerdict(Path root) {
        out.println("\n--- 6. essential cards carry no payback veto, including after a save ---");
        BuildAdvice.Measure elementary = BuildAdvice.Measure.school(EducationType.ELEMENTARY);
        Game g = noElementary(root, "card-held");
        AutoBuilder ab = g.getAutoBuilder();
        BuildAdvice.Suggestion overview = cardFor(g, elementary);
        Observation.reached("the overview selects this missing elementary school among its top cards", overview != null);
        BuildAdvice.Suggestion card = overview != null ? overview : BuildAdvice.suggestFor(g,
                AutoBuilder.rowFor(CityNeeds.measure(g, CityNeeds.PLAIN), elementary), elementary, g.getCash(),
                g.getLandManager().getAvailableSqFt(), ab.getSlack(), java.util.Set.of(), false, true);
        assertTrue("fixture: the missing elementary school has a category card before the essential order is placed", card != null);
        ab.setOn(true, null);
        quietly(() -> g.simulateMonths(1));
        AutoBuilder.Step st = stepFor(ab, elementary);
        assertTrue("the deficit town orders its warranted school without weighing payback",
                st != null && st.ordered() > 0 && st.payback() == null
                        && card != null && st.building().equals(card.template().getName()));
        String line = card == null ? null : ab.heldBackWords(card);
        assertTrue("the card carries no payback hold after the essential order", line == null);
        assertTrue("no payback appraisal was retained for the essential card", card != null && ab.heldForPayback(card) == null);
        Notice n = g.getInbox().live("autobuild");
        String body = n == null ? "" : String.join(" ", n.getBody());
        assertTrue("the inbox also carries no invented payback refusal", !body.contains("would not pay back"));
        boolean[] saved = new boolean[1];
        quietly(() -> saved[0] = g.saveGame(10, "autobuildcheck-card").ok);
        Game back = new Game(new GameFiles(root.resolve("card-held"), root.resolve("card-held-no-legacy")));
        quietly(() -> back.loadGameSave(10));
        assertTrue("saved and loaded mid-month, the essential card still has no payback hold", saved[0]
                && back.getLoadFailure() == null && card != null && back.getAutoBuilder().heldBackWords(card) == null);
        ab.setOn(false, null);
        assertTrue("switched off, it holds nothing back, and the card carries no line", card != null && ab.heldBackWords(card) == null);
        withRoom(g);
        ab.setOn(true, null);
        quietly(() -> g.simulateMonths(1));
        assertTrue("fiscal room does not reintroduce a payback veto on work already ordered", card != null
                && AutoBuilder.serving(g, elementary) > 0 && ab.heldForPayback(card) == null && ab.heldBackWords(card) == null);
    }

    /* ---------------------------------------------------------------- 7 */

    /** The month the young city is played to before the refusal: the 0.7.89 city that stalled was refused at month 60. */
    static final int YOUNG_MONTH = 60;

    /** What the refused order is short of, in thousands, the game's money: $0.28M, the 0.7.89 city's ($24.11M of treasury against $24.39M of order). */
    static final double SHORT = 280 * PriceLevel.FACTOR;   // today's figure, priced at the founding's level (EP1)

    /** The months the city plays on after the refusal, its debt limit left where the fixture pinned it. */
    static final int AFTER_MONTHS = 24;

    /** The months between the test player's looks, as section 3's loop plays: it plays on, then moves. */
    static final int LOOK_MONTHS = 6;

    /** A young city has fewer people than this at the refusal: a town, not the city it grows into. */
    static final int YOUNG_PEOPLE = 100_000;

    /** The test player's game for some months: the pass, the economy, and (every LOOK_MONTHS) its moves. */
    static void youngMonths(Game g, int months) {
        for (int i = 0; i < months; i++) {
            LongPlaytest.run(g, 1);
            if ((i + 1) % LOOK_MONTHS != 0) continue;
            for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                if (LongPlaytest.advise(g) == null) break;
                LongPlaytest.run(g, 1);
            }
        }
    }

    /** The young city: the test player's founding and rhythm as decades() plays them, automatic building on, played to YOUNG_MONTH (LongPlaytest.AUTOBUILD set by the caller). */
    static Game youngCity(GameFiles files) {
        Game g = new Game(files, LongPlaytest.founding());
        g.playOnLiterals();   // WN3, as decades(): the test player's town on the world's band is over its debt limit by month 200
        AutoBuilder ab = g.getAutoBuilder();
        quietly(() -> {
            g.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): section 7 needs a young city that has outgrown its founding care by month 60 (the
            // pass then has an order to place). From R0 to OP1 the test player's town founded in 1900 held its income taxes, wage floor and the
            // rest shut for 16 to 20 years: at month 60 it had 1,154 people (2,618 before R0) and its general care, retired, still gave 1,185
            // places against a demand of 1,154. Since OP1 every lever is open from the founding, and the defaults are put back (reset()) before a
            // month. Section 3's decades() town is left as the founding makes it: it is the builder's own long run and passes there.
            g.getEconomyManager().getTaxPolicy().reset();
            // As decades() (XR1): the rate is held where the founding leaves it, this harness measures the builder.
            g.getForeignAccounts().pinRate(g.getForeignAccounts().getRate());
            g.getDebtManager().setAutopilot(LongPlaytest.AUTOPILOT);
            g.setRolloverMode(LongPlaytest.ROLLOVER);
            g.setRescueMode(TreasuryFund.RescueMode.AUTOMATIC);
            ab.setOn(true, g.getDecisions());
            // The test player's founding, by hand, as decades() plays it.
            LongPlaytest.villageBuild(g, "House", 40);
            LongPlaytest.villageBuild(g, "Convenience Store", 3);
            LongPlaytest.villageBuild(g, "Mixed Farm", 2);
            LongPlaytest.run(g, 3);
            LongPlaytest.villageBuild(g, "House", 20);
            LongPlaytest.run(g, 4);
            LongPlaytest.villageBuild(g, "Convenience Store", 2);
            LongPlaytest.villageBuild(g, "Construction Depot", 1);
            LongPlaytest.run(g, 5);
            LongPlaytest.advise(g);
            LongPlaytest.run(g, 6);
            while (g.getMonth() < YOUNG_MONTH) youngMonths(g, Math.min(LOOK_MONTHS, YOUNG_MONTH - g.getMonth()));
        });
        return g;
    }

    /** Every building that serves a measure retired, and how many were: the city short of that service (deficitTown() does as much to a town). */
    static long retireServing(Game g, BuildAdvice.Measure m) {
        long retired = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            long n = m.serves(t) ? g.getBuildingManager().getQuantity(t.getId()) : 0;
            if (n > 0) {
                g.getBuildingManager().retire(t, n);
                retired += n;
            }
        }
        return retired;
    }

    /** How many of a measure's buildings are on site, not yet open (AutoBuilder.serving() less what stands). */
    static long onSite(Game g, BuildAdvice.Measure m) {
        long[] site = g.getBuildingManager().getUnderConstructionById();
        long n = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (m.serves(t) && t.getId() < site.length) n += site[t.getId()];
        }
        return n;
    }

    /** The first step of a pass that was held for the money, none ordered ahead of it: the order the pass would place, were the money there. */
    static AutoBuilder.Step firstRefused(AutoBuilder ab) {
        for (AutoBuilder.Step s : ab.steps()) {
            if (s.outcome() == AutoBuilder.Outcome.ORDERED) return null;
            if (s.outcome() == AutoBuilder.Outcome.HELD && (s.cut() == AutoBuilder.Cut.DEBT || s.cut() == AutoBuilder.Cut.CASH)) return s;
        }
        return null;
    }

    /**
     * One of a step's building, its ground and all, as the pass weighs it before it holds or walks on (total(),
     * groundFor()): a hold's step carries no cost (the pass holds before it prices an order), so it is priced here, on
     * the city as it stands before the pass. +infinity with none to be had.
     */
    static double oneOf(Game g, AutoBuilder.Step s) {
        if (s.building().equals(ConstructionControl.PAVE_FROM + ", paved")) return g.quotePave(1).total;
        BuildingsTemplate t = g.getBuildingManager().getTemplateByName(s.building());
        AutoBuilder.Ground ground = t == null ? null : AutoBuilder.groundFor(g, t, 1);
        Game.BuildQuote q = ground == null ? null : g.quoteBuild(t, 1);
        return q == null ? Double.POSITIVE_INFINITY : q.total + ground.cash();
    }

    /**
     * A YOUNG CITY REFUSED FOR A SMALL SUM KEEPS BUILDING (FW4). At 0.7.89, with automatic building on, a young city
     * at month 60 had an order refused for $0.28M (the treasury $24.11M against $24.39M) and never recovered: AutoBuilder
     * held the whole measure on a refusal, and with no jobs and deficits the city ended with 2,626 people. 0.7.101
     * (P2) passes a refused order to the next in the ranking and put the limit at 240%; the autobuild playtest's forty
     * seeds, run on 2026-10-24, none stalled - and nothing held it. This is the fixture: a young city played to
     * month 60 as section 3 plays its own; its debt limit pinned by nearTheLimit() so that no bond bridges the
     * shortfall; and its cash set at the reserve and one of the order its pass would place (found by a saved and
     * loaded copy of the city, its cash at the reserve, run one pass: the hold names the order, and the hold's step
     * carries no cost, so oneOf() prices it) less SHORT. The pass must refuse that order and go on (every measure it
     * keeps that ranks after the refused one has its step that month); and the same city, its limit put back to
     * DEFAULT_DEBT_LIMIT once the pass has refused, must order the refused building again within LOOK_MONTHS and have
     * more people AFTER_MONTHS on.
     *
     * WHY THE LIMIT IS PUT BACK, AND NOT LEFT PINNED (the first draft of this section left it, and failed). The pin is
     * the current debt over a year's GDP, and a young city's year of GDP falls by more than half in the months after its
     * founding settles ($195M to $90M by month 80; the debt is $136.6M throughout), so the pinned limit is passed within
     * a month and the pass is over it: "builds nothing and borrows nothing", whatever the cash. That is the limit's
     * design, not the refusal's; it is printed as an info line, and the twin is what the refusal alone does.
     *
     * WHY THE YOUNG CITY IS MADE SHORT OF GENERAL CARE (FR8, 2026-10-28). The refusal needs an order for the pass to
     * refuse, and the played city has one only if its path leaves a need unmet. FR8 moved the path: the city at month 60 is
     * 1,659 people with every service ahead of its need and only the schools and the police held, for their payback, not
     * the money; played on to month 240 at every look, its pass held nothing for the money once (the debt over a year's
     * GDP 70% to 210%, never an unmet need). So the city's general care is retired - the clinic it has - and the pass has
     * an order to refuse whatever the path: the Walk-in Clinic, $2.98M for one, refused for $0.28M; the twin orders it a
     * month on and has 2,329 people 24 months later against 1,659.
     */
    static void youngRefused(Path root) {
        out.println("\n--- 7. a young city refused for a small sum keeps building (FW4) ---");
        Path dir = root.resolve("young");
        GameFiles files = new GameFiles(dir.resolve("data"), dir.resolve("no-legacy"));
        PrintStream was = LongPlaytest.out;
        boolean flag = LongPlaytest.AUTOBUILD;
        LongPlaytest.out = quiet;
        LongPlaytest.AUTOBUILD = true;
        try {
            Game g = youngCity(files);
            AutoBuilder ab = g.getAutoBuilder();
            // The young city short of general care (FR8): see the note on the section.
            BuildAdvice.Measure care = BuildAdvice.Measure.care(CareType.GENERAL);
            /*
             * ...WITH NONE ON SITE (IC1, 2026-11-01). The city's general care is retired, the standing clinics and nothing else:
             * a clinic on site cannot be retired, and the city of this fixture has one there from IC1 on. An idle builder's laid-off
             * crews are spare for the staffing gate since IC1, so the planners order what the gate used to refuse and the young
             * city is the larger (2,618 people at month 60 against 1,933), wanting a second clinic: one standing and one on site at
             * month 60, the second opening in month 63 (the assertion below read "1 standing or on site" after the retiring). It
             * plays on, a month at a time, until none is on site (at most LOOK_MONTHS), and then the standing are retired. On
             * main's path nothing was on site at month 60, so it plays no month there.
             */
            /*
             * ...WITH THE PASS OFF WHILE THEY OPEN (GW1, 2026-11-10). The staffing gate counts the workers a building's own posts would
             * draw (Sector.GATE_DRAW_MONTHS), so the young city is larger still at month 66 (5,134 people, a general-care demand of 5,134
             * against a supply of 1,200) and its pass, with that need unmet, orders another clinic as each opens: three on site after the
             * LOOK_MONTHS the loop played, which cannot be retired, and the assertion below read "3 standing or on site". The pass is
             * turned off for the months the loop plays, so the clinics on site open and none is ordered behind them (the loop is bounded
             * at a year), and turned on again before the city is retired of its care and saved: the pass the section measures is the
             * one that finds the need unmet.
             */
            /*
             * ...AND PAST ITS FOUNDING CARE, CAUSED (OE1, 2026-11-20). Retired of its clinics the city keeps the founding's general
             * care (Healthcare.foundingCapacity() for each founding, 1,200 places), and at month 60 it had outgrown that by 6 people
             * on main (1,206) and fell 7 short of it on OE1's first-plant estimate (1,193): a threshold the city's path crossed by
             * chance. The loop plays on, the pass off, until it has also outgrown the founding's care (within the same year).
             */
            double founded = Healthcare.foundingCapacity(CareType.GENERAL) * g.getBuildingManager().getFoundingEndowments();
            quietly(() -> {
                ab.setOn(false, g.getDecisions());
                for (int i = 0; i < 12 && (onSite(g, care) > 0
                        || !(BuildAdvice.supplyDemand(g, care, new LinkedHashMap<>())[1] > founded)); i++) youngMonths(g, 1);
                ab.setOn(true, g.getDecisions());
            });
            quietly(() -> retireServing(g, care));
            long standing = AutoBuilder.serving(g, care);
            double[] supplyDemand = BuildAdvice.supplyDemand(g, care, new LinkedHashMap<>());
            // The limit pinned where no bond fits, and the city saved so, for the copies.
            double[] pinned = new double[1];
            quietly(() -> pinned[0] = nearTheLimit(g));
            ab.setDebtLimit(pinned[0], null);
            boolean[] saved = new boolean[1];
            quietly(() -> saved[0] = g.saveGame(10, "autobuildcheck, a young city").ok);
            Game probe = loaded(files, g), twin = loaded(files, g);
            // The copy at the reserve: its pass holds the orders it would place, the first for the money names the one.
            probe.setCashForTest(AutoBuilder.reserve(probe));
            quietly(() -> LongPlaytest.run(probe, 1));
            AutoBuilder.Step target = firstRefused(probe.getAutoBuilder());

            double limit = ab.getDebtLimit();
            long people = g.getPopulationManager().getPopulation();
            assertTrue(String.format("fixture: a young city, played %d months with automatic building on: %,d people (under %,d), its"
                            + " debt %.1f%% of a year's GDP, the limit pinned at %.0f%% where no bond fits", g.getMonth(), people,
                            YOUNG_PEOPLE, AutoBuilder.ratio(g) * 100, limit * 100),
                    saved[0] && g.getMonth() >= YOUNG_MONTH && people < YOUNG_PEOPLE && ab.isOn() && ab.within(g));
            assertTrue(String.format("fixture: the young city is short of general care - %d standing or on site, a supply of %,.0f against"
                            + " a demand of %,.0f - so that its pass has an order to place", standing, supplyDemand[0], supplyDemand[1]),
                    standing == 0 && supplyDemand[1] > supplyDemand[0]);
            if (target == null) {
                assertTrue("fixture: at the reserve its pass holds an order for the money, none ordered ahead of it", false);
                return;
            }
            // ...FOR ONE OF ITS OWN SHORTAGES (ASH3, 2026-11-28). The general care the city is retired of was the first its pass
            // held for the money on main's path; with its first shop ordered in its first months (HG2) the young city grows on
            // another path, and its pass ranks its Streets ahead (4 Gravel Road). Which shortage the ranking puts first is the path's;
            // what the section proves (FW4) is of the refused order, whichever, so the fixture asks only that it is one the city is short of.
            double[] targetSupplyDemand = BuildAdvice.supplyDemand(g, target.measure(), new LinkedHashMap<>());
            assertTrue(String.format("fixture: the first refused order is for one of the young city's own shortages, %s (a supply of %,.0f"
                            + " against a demand of %,.0f; general care, retired, is one)", target.measure().label(), targetSupplyDemand[0],
                            targetSupplyDemand[1]),
                    target.measure().equals(care) || targetSupplyDemand[1] > targetSupplyDemand[0]);
            double one = oneOf(g, target);
            double cash = AutoBuilder.reserve(g) + one - SHORT;
            g.setCashForTest(cash);
            double gap = AutoBuilder.gapFor(g, one);
            DebtQuote bond = AutoBuilder.bondFor(g, gap);
            assertTrue(String.format("fixture: the order its pass holds first for the money is %d %s (%s) at %s for one; the cash over the"
                            + " reserve is short of it by %s (at most %s), and the bond for that, on the books, would take the debt to"
                            + " %.1f%% against the limit of %.1f%%", target.wanted(), target.building(), target.measure().label(),
                            DecisionLog.money(one), DecisionLog.money(gap), DecisionLog.money(SHORT),
                            bond == null ? Double.NaN : AutoBuilder.ratioAfter(g, bond) * 100, limit * 100),
                    Double.isFinite(one) && one > SHORT && gap > 0 && gap <= SHORT + 1e-6
                            && (bond == null || AutoBuilder.ratioAfter(g, bond) > limit));

            // The pass that refuses it: the measures it keeps, in its order, read as it reads them, before it runs.
            List<BuildAdvice.Measure> kept = AutoBuilder.remit(g, CityNeeds.measure(g, CityNeeds.PLAIN));
            double ratioPin = AutoBuilder.ratio(g), gdpPin = AutoBuilder.annualGdp(g);
            quietly(() -> LongPlaytest.run(g, 1));
            int refusedAt = ab.getLastPass();
            AutoBuilder.Step then = stepFor(ab, target.measure());
            AutoBuilder.Entry walk = null;
            for (AutoBuilder.Entry e : ab.log()) if (e.month() == refusedAt && e.measure().equals(target.measure().label())) walk = e;
            boolean ordersAhead = false;
            for (AutoBuilder.Step s : ab.steps()) {
                if (s.measure().equals(target.measure())) break;
                if (s.outcome() == AutoBuilder.Outcome.ORDERED) ordersAhead = true;
            }
            boolean held = then != null && then.outcome() == AutoBuilder.Outcome.HELD && then.building().equals(target.building())
                    && (then.cut() == AutoBuilder.Cut.DEBT || then.cut() == AutoBuilder.Cut.CASH);
            boolean walked = then != null && then.outcome() == AutoBuilder.Outcome.ORDERED && walk != null
                    && walk.why().contains("the advice ranks " + target.wanted() + " " + target.building() + " first, which the money"
                    + " would not pay for, so the next in its ranking");
            assertTrue(String.format("the pass refuses it for the money, %s: %s", ordersAhead ? "orders ahead of it spent its cash"
                            : "nothing ordered ahead of it", held ? "held on it, " + then.cut() : walked
                            ? "and orders " + then.ordered() + " " + then.building() + ", the next in the ranking" : "neither held nor walked past"),
                    !ordersAhead && (held || walked));

            // ...and the pass went on: the measures it keeps that rank after the refused one each have their step that month,
            // in the ranking's order (steps() lists them as the pass walks them).
            int idx = kept.indexOf(target.measure());
            List<BuildAdvice.Measure> after = idx < 0 ? List.of() : kept.subList(idx + 1, kept.size());
            List<BuildAdvice.Measure> stepped = new ArrayList<>();
            boolean seen = false;
            for (AutoBuilder.Step st : ab.steps()) {
                if (seen) stepped.add(st.measure());
                if (st.measure().equals(target.measure())) seen = true;
            }
            assertTrue(String.format("the refusal did not stop the pass: of the %d measures it kept, %d rank after the refused %s and all %d"
                            + " have their step that month, in the ranking's order", kept.size(), after.size(), target.measure().label(),
                            stepped.size()),
                    idx >= 0 && !after.isEmpty() && stepped.equals(after));

            // Left pinned the city is another matter (info): the limit is passed as the young year's GDP falls.
            double ratioThen = AutoBuilder.ratio(g);
            int ordersAfter = ab.getOrders();
            quietly(() -> youngMonths(g, 1));
            double ratioMonth = AutoBuilder.ratio(g);
            quietly(() -> youngMonths(g, AFTER_MONTHS - 1));
            out.printf("    (left pinned at %.0f%%, the limit is passed as the young year's GDP falls: the debt %.0f%% of a year's GDP"
                            + " at the pin, %.0f%% after the refusing pass, %.0f%% a month on, %.0f%% after %d more (the year's GDP %s to %s);"
                            + " %d orders in them, over the limit the pass builds nothing)%n", limit * 100, ratioPin * 100, ratioThen * 100,
                    ratioMonth * 100, AutoBuilder.ratio(g) * 100, AFTER_MONTHS, DecisionLog.money(gdpPin),
                    DecisionLog.money(AutoBuilder.annualGdp(g)), ab.getOrders() - ordersAfter);

            // The twin: the same refusal, the limit put back after it.
            AutoBuilder at = twin.getAutoBuilder();
            twin.setCashForTest(cash);
            quietly(() -> LongPlaytest.run(twin, 1));
            at.setDebtLimit(AutoBuilder.DEFAULT_DEBT_LIMIT, null);
            int twinBefore = at.getOrders();
            int refusedTwin = at.getLastPass();
            quietly(() -> youngMonths(twin, AFTER_MONTHS));
            long twinPeople = twin.getPopulationManager().getPopulation();
            AutoBuilder.Entry again = null;
            for (AutoBuilder.Entry e : at.log()) {
                if (e.month() > refusedTwin && e.measure().equals(target.measure().label()) && again == null) again = e;
            }
            assertTrue(String.format("restoring the limit recovers the refused %s service's own order within %d months: %s",
                            target.measure().label(), LOOK_MONTHS, again == null ? "never" : again.month() - refusedTwin),
                    again != null && again.month() - refusedTwin <= LOOK_MONTHS);
            double recovered = BuildAdvice.supplyDemand(twin, target.measure(), Map.of())[0];
            assertTrue(String.format("the formerly refused service (%s) itself gains operating capacity, and the city grows",
                            target.measure().label()),
                    recovered > targetSupplyDemand[0] && twinPeople > people);
        } finally {
            LongPlaytest.AUTOBUILD = flag;
            LongPlaytest.out = was;
        }
    }

    /** A copy of a city saved to slot 10 in `files`, loaded: its rate held where the city's is (XR1, a fixture's pin that no save carries). */
    static Game loaded(GameFiles files, Game of) {
        Game copy = new Game(files);
        if (of.isOnLiterals()) copy.playOnLiterals();   // WN3: the copy plays where its city does
        quietly(() -> copy.loadGameSave(10));
        copy.getForeignAccounts().pinRate(of.getForeignAccounts().getRate());
        return copy;
    }

    /** Children between the first-work threshold and half a school, so the first-school law is actually reached. */
    static void warrantElementary(Game g) {
        double least = g.getBuildingManager().getKnownTemplates().stream()
                .filter(t -> t.getTeaches() == EducationType.ELEMENTARY && t.getCapacity() > 0)
                .mapToDouble(BuildingsTemplate::getCapacity).min().orElseThrow();
        double demand = least * (BuildAdvice.FIRST_WORK_SHARE + .5) / 2;
        double[] pyramid = g.getCohorts().toSaveArray();
        pyramid[AgeBand.CHILD.ordinal()] = demand / Education.ELEMENTARY_SHARE;
        g.getCohorts().restore(PopulationCohorts.saveBands(), pyramid);
        g.getPopulationManager().setPopulation(Math.round(g.getCohorts().total()));
        g.getPopulationManager().recomputeWorkforce();
        BuildAdvice.Measure elementary = BuildAdvice.Measure.school(EducationType.ELEMENTARY);
        double actual = BuildAdvice.supplyDemand(g, elementary, new LinkedHashMap<>())[1];
        assertTrue("fixture: the elementary demand warrants a first school and stays below half its places",
                BuildAdvice.warranted(g, elementary) && actual < .5 * least);
    }

    /** ChildcareCheck's town with its elementary schools retired and their replacement warranted. */
    static Game noElementary(Path root, String name) {
        Game g = repaid(ChildcareCheck.town(root, name));   // HL1: see repay()
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getTeaches() != EducationType.ELEMENTARY) continue;
            long had = g.getBuildingManager().getQuantity(t.getId());
            if (had > 0) quietly(() -> g.getBuildingManager().retire(t, had));
        }
        warrantElementary(g);
        return g;
    }

    /** The advice's card for a measure, as WHAT WOULD HELP MOST offers it now; null where it offers none. */
    static BuildAdvice.Suggestion cardFor(Game g, BuildAdvice.Measure m) {
        for (BuildAdvice.Suggestion s : BuildAdvice.suggest(g)) if (s.measure().equals(m)) return s;
        return null;
    }

    /** A month's property tax withRoom() adds, in thousands: $50M, far past what any pass in the town orders runs to (0.7.101; the payback's since 0.7.104). */
    static final double ROOM = 50_000 * PriceLevel.FACTOR;   // today's figure, priced at the founding's level (EP1)

    /**
     * The town fixture with room (0.7.101): its healthcare and education
     * bills - four medical schools and a university, three times its revenue
     * - cleared, ROOM more property tax, and its accounts refreshed; the pass
     * reads the accounts first. Until 0.7.104 that was room in its budget, so
     * the next pass's budget ran every staffed order it weighed - and since
     * 0.7.102 the arrears it paid down in the month cleared too (inside the
     * budget's spending from A15: the walk's town paid down $97,246k of them
     * the month before its pass, past ROOM). Since 0.7.104 it is the payback's
     * room: what each resident costs the city falls by the bills cleared, and
     * ROOM over the town's people is what each pays it more that month, which
     * a pass with no year of it recorded reads whole (paid()) - far past what
     * any building it weighs runs to.
     */
    static void withRoom(Game g) {
        EconomyManager em = g.getEconomyManager();
        em.setHealthcare(0, 0);
        em.setEducation(0, 0);
        em.setArrearsPaidDown(0);
        em.setTotalPropertyTax(em.getTotalPropertyTax() + ROOM);
        em.refreshGovernmentAccounts(0, 0, 0, 0);
    }

    /**
     * THE RANKING, WALKED (0.7.101): with the cash for one of a building the
     * advice ranks after its first card but not for one of the first, and no
     * bond within the limit (the town brought just under it, nearTheLimit();
     * a limit of 0% until the limit counted the central bank's advances, which
     * the town owes), given room (withRoom()) where either is held by the payback, it
     * orders that next building - where until then it held the measure on
     * the first card month after month - and its log says why.
     */
    static void theWalk(Path root) {
        Game g = ChildcareCheck.town(root, "walk");
        AutoBuilder ab = g.getAutoBuilder();
        BuildAdvice.Measure chosen = null;
        BuildAdvice.Suggestion first = null, second = null;
        List<String> ranked = List.of();
        // The first measure the pass will order for - the cash is its - one whose next card costs less for one than its
        // first: the measures before it brought ahead with their own cards, standing (Game.buildStack(..., true)).
        for (int tries = 0; tries < 12 && chosen == null; tries++) {
            List<CityNeeds.Need> now = CityNeeds.measure(g, CityNeeds.PLAIN);
            BuildAdvice.Measure m = null;
            for (BuildAdvice.Measure x : AutoBuilder.remit(g, now)) {
                if (!BuildAdvice.ahead(g, x, BuildAdvice.onSite(g, x), BuildAdvice.opening(g, 0, ab.getSlack()))) { m = x; break; }
            }
            if (m == null) break;
            BuildAdvice.Suggestion a = BuildAdvice.suggestFor(g, AutoBuilder.rowFor(now, m), m, g.getCash(),
                    g.getLandManager().getAvailableSqFt(), ab.getSlack(), java.util.Set.of(), false, true);
            if (a == null || a.paving()) break;
            // Its ranking walked as the pass walks it (AutoBuilder: each card the money refuses skipped, the next asked for): the first
            // card one and a half of which cost less than one of every card ranked above it. On CU2's prices Childcare ranks the Large
            // Childcare Centre second, above the Small one main ranked second; the pass refuses both the first and it on that cash.
            java.util.Set<BuildingsTemplate> passed = new java.util.HashSet<>(java.util.Set.of(a.template()));
            double cheapestAbove = oneCosts(g, a);
            List<String> between = new ArrayList<>();
            BuildAdvice.Suggestion b = null;
            while (true) {
                BuildAdvice.Suggestion c = BuildAdvice.suggestFor(g, AutoBuilder.rowFor(now, m), m, g.getCash(),
                        g.getLandManager().getAvailableSqFt(), ab.getSlack(), passed, true);
                if (c == null || c.paving() || !AutoBuilder.inRemit(c.template()) || passed.contains(c.template())) break;
                out.printf("    (the first measure short: %s - its first card %s, %s for one; ranked next %s, %s for one)%n", m.label(),
                        a.template().getName(), DecisionLog.money(oneCosts(g, a)), c.template().getName(), DecisionLog.money(oneCosts(g, c)));
                if (1.5 * oneCosts(g, c) < cheapestAbove) { b = c; break; }
                cheapestAbove = Math.min(cheapestAbove, oneCosts(g, c));
                between.add(c.template().getName());
                passed.add(c.template());
            }
            if (b != null) {
                chosen = m; first = a; second = b; ranked = between;
                break;
            }
            // ...this one brought ahead with its own card, standing, its ground and its cash given.
            LandManager land = g.getLandManager();
            land.setOwnedSqFt(land.getOwnedSqFt() + a.template().getLandSqFt() * (double) a.count());
            g.setCashForTest(g.getCash() + a.template().getCashCost() * (double) a.count());
            BuildAdvice.Suggestion card = a;
            Game.BuildResult[] r = new Game.BuildResult[1];
            quietly(() -> r[0] = g.buildStack(card.template(), card.count(), true));
            if (r[0] != Game.BuildResult.SUCCESS) {
                out.printf("    (bringing it ahead: %d %s refused, %s)%n", card.count(), card.template().getName(), r[0]);
                break;
            }
            // ...and a month run, auto-build off, so the networks read what stands (the road's capacity is the month's).
            quietly(() -> g.simulateMonths(1));
        }
        assertTrue("fixture: the first measure the town is short of (those before it brought ahead, standing) has a card in its ranking"
                + " one and a half of which cost less than one of its first and of every card ranked between them", chosen != null);
        if (chosen == null) return;
        // No bond within the limit, room (withRoom()), and the cash over the reserve: one and a half of the second, its ground
        // and all - one, not two, and not one of the first, however its price moves at the turn of the month.
        ab.setDebtLimit(nearTheLimit(g), null);
        withRoom(g);
        double spare = 1.5 * oneCosts(g, second);
        g.setCashForTest(AutoBuilder.reserve(g) + spare);
        ab.setOn(true, null);
        BuildAdvice.Measure m = chosen;
        int[] paper = new int[2];
        g.autoBuildProbeForTest = after -> paper[after ? 1 : 0] = g.getDebtManager().getDebt().size();
        quietly(() -> g.simulateMonths(1));
        g.autoBuildProbeForTest = null;
        AutoBuilder.Step st = stepFor(ab, m);
        AutoBuilder.Entry e = null;
        for (AutoBuilder.Entry x : ab.log()) if (x.measure().equals(m.label())) e = x;
        assertTrue(String.format("with the cash for one %s, not two, and not for one %s, the advice's first%s, and no bond within the"
                        + " limit, it orders the %s: the next in the ranking the money pays for (0.7.101; it held the measure until then)",
                        second.template().getName(), first.template().getName(),
                        ranked.isEmpty() ? "" : ", nor " + String.join(" or ", ranked) + " ranked between", second.template().getName()),
                st != null && st.outcome() == AutoBuilder.Outcome.ORDERED && st.building().equals(second.template().getName())
                        && ab.getBonds() == 0 && paper[0] == paper[1]);
        assertTrue("...and its log says the first was more than the money would pay for", e != null
                && e.why().contains(first.template().getName()) && e.why().contains("so the next in its ranking"));
    }

    /** The over-full fixture's deficit, in square feet: a million, a sixth of Jerus's 5.66M at month 416 (runs/fixN5-notes.md) - any deficit makes the point. */
    static final double OVER_SQ_FT = 1_000_000;

    /** One of a card, its ground and all (AutoBuilder.groundFor()): what the pass weighs for one; +∞ with no ground to be had. */
    static double oneCosts(Game g, BuildAdvice.Suggestion c) {
        AutoBuilder.Ground ground = AutoBuilder.groundFor(g, c.template(), 1);
        return ground == null ? Double.POSITIVE_INFINITY : g.quoteBuild(c.template(), 1).total + ground.cash();
    }

    /**
     * ONLY THE ORDER'S OWN GROUND (0.7.101, Jerus's decision A5): in a town
     * whose buildings stand on more ground than it owns, an order on ground
     * of its own could not be placed (Game.buildStack()'s NO_LAND) - so it
     * buys none, places none, and says how much the city lacks, naming the
     * land office; until then it bought the whole deficit for its first order.
     */
    static void overFull(Path root) {
        Game g = ChildcareCheck.town(root, "overfull");
        LandManager land = g.getLandManager();
        land.setOwnedSqFt((long) Math.floor(land.getAllocatedSqFt() - OVER_SQ_FT));
        double owned = land.getOwnedSqFt(), lack = land.getAllocatedSqFt() - owned;
        AutoBuilder ab = g.getAutoBuilder();
        ab.setOn(true, null);
        quietly(() -> g.simulateMonths(1));
        int groundHolds = 0, placedOnGround = 0;
        for (AutoBuilder.Step x : ab.steps()) {
            BuildingsTemplate t = g.getBuildingManager().getTemplateByName(x.building());
            if (x.outcome() == AutoBuilder.Outcome.HELD && x.cut() == AutoBuilder.Cut.GROUND) groundHolds++;
            if (x.outcome() == AutoBuilder.Outcome.ORDERED && t != null && t.getLandSqFt() > 0) placedOnGround++;
        }
        assertTrue(String.format("fixture: the town's buildings stand on %s more ground than it owns, and it is short of a"
                + " service", LandManager.areaWords(lack)), lack > 0 && AutoBuilder.overFull(g) > 0 && groundHolds > 0);
        assertTrue("it buys no ground - not the city's deficit, and not an order's own, which could not be placed - and places"
                        + " nothing that needs ground",
                ab.getLandOffers() == 0 && land.getOwnedSqFt() == owned && placedOnGround == 0);
        Notice n = g.getInbox().live("autobuild");
        String body = n == null ? "" : String.join(" ", n.getBody());
        assertTrue("...and the inbox says how much more ground its buildings stand on than it owns, naming the land office",
                body.contains(LandManager.areaWords(AutoBuilder.overFull(g))) && body.contains("land office"));
    }

    /** A tonne of iron under each offer of the ore fixture: any ore makes an offer not bare ground (LandMarket.bareGround()). */
    static final double ORE_TONNES = 1;

    /** The town with no ground free: its ground cut to what its buildings use (Game's land office relists for the smaller city). */
    static Game noGround(Path root, String name) {
        Game g = ChildcareCheck.town(root, name);
        LandManager land = g.getLandManager();
        land.setOwnedSqFt((long) Math.ceil(land.getAllocatedSqFt()));
        return g;
    }

    /** The first step of the last pass that bought ground, or null. */
    static AutoBuilder.Step firstLand(AutoBuilder ab) {
        for (AutoBuilder.Step s : ab.steps()) if (!s.land().isEmpty()) return s;
        return null;
    }

    /** THE GROUND IT BUYS (0.7.77): none free, at a limit of nothing and of the most, only ore on offer. */
    static void theGround(Path root) {
        // None free: it buys what Build's land shortcut offers for the shortfall, and places the order.
        Game g = repaid(noGround(root, "noground"));   // HL1: see repay()
        LandManager land = g.getLandManager();
        AutoBuilder ab = g.getAutoBuilder();
        ab.setOn(true, null);
        double free0 = land.getAvailableSqFt(), owned0 = land.getOwnedSqFt();
        quietly(() -> g.simulateMonths(1));
        AutoBuilder.Step s = firstLand(ab);
        boolean shortOf = false;
        for (AutoBuilder.Step x : ab.steps()) shortOf |= x.outcome() != AutoBuilder.Outcome.AHEAD;
        assertTrue("fixture: the town short of a service, with no ground free", shortOf && free0 < 1);
        assertTrue(s == null ? "with none free, it buys the ground an order lacks and places the order (none bought)"
                        : String.format("with none free, it buys the ground an order lacks and places the order: %s for %d %s (%s), %s short",
                        LandManager.areaWords(s.landSqFt()), s.ordered(), s.building(), s.measure().label(), LandManager.areaWords(s.landShort())),
                s != null && s.outcome() == AutoBuilder.Outcome.ORDERED && s.landShort() > 0 && s.landSqFt() >= s.landShort()
                        && land.getOwnedSqFt() > owned0);
        // ...the offer the shortcut offers for that shortfall, on the listing the pass saw: a twin town, asked.
        Game twin = noGround(root, "noground-twin");
        LandParcel shortcut = s == null ? null : twin.bestOffer(Game.LandNeed.shortfall(s.landShort()));
        LandParcel first = s == null ? null : s.land().get(0);
        assertTrue(String.format("...its first offer the one Build's land shortcut offers for that shortfall on the listing it saw"
                        + " (Game.bestOffer(LandNeed.shortfall()), asked of a twin town): %s", first == null ? "none" : first.where()),
                shortcut != null && first != null && shortcut.getId() == first.getId() && shortcut.where().equals(first.where())
                        && shortcut.getPriceUsd() == first.getPriceUsd());
        Notice n = g.getInbox().live("autobuild-land");
        assertTrue("...and the inbox notes the purchase and why: the offers, the order and what it lacked", n != null && s != null
                && String.join(" ", n.getBody()).contains(first.where()) && String.join(" ", n.getBody()).contains(s.measure().label())
                && String.join(" ", n.getBody()).contains("lacked"));
        // ...the log's entry for that order: this month's, for its measure (another order may have bought ground too).
        AutoBuilder.Entry e = s == null ? null : ab.latest(AutoBuilder.LOG_MOST).stream().filter(x -> x.landSqFt() > 0
                && x.month() == ab.getLastPass() && x.measure().equals(s.measure().label())).findFirst().orElse(null);
        assertTrue("...its log's order carries the ground: its square feet, price and places", e != null && s != null
                && e.landSqFt() == s.landSqFt() && e.landCost() == s.landCost() && e.landWhere().contains(first.where()));

        // The limit: at nothing, with the cash at a month's tax, it buys none and borrows nothing; at the most, it borrows for both.
        Game d = ChildcareCheck.withBuilders(noGround(root, "groundlimit0"));
        // A positive central-bank debt, rather than a played-town accident, causes the already-over-zero branch.
        d.setCashForTest(-AutoBuilder.annualGdp(d));
        quietly(() -> d.simulateMonths(1));
        assertTrue("fixture: the zero-limit town owes central-bank advances",
                d.getCentralBank().getAdvancesToTreasury() > 0);
        AutoBuilder ad = d.getAutoBuilder();
        d.setCashForTest(AutoBuilder.reserve(d));
        ad.setDebtLimit(0, null);
        ad.setOn(true, null);
        int[] paper = new int[2];
        d.autoBuildProbeForTest = after -> paper[after ? 1 : 0] = d.getDebtManager().getDebt().size();
        double ownedD = d.getLandManager().getOwnedSqFt();
        quietly(() -> d.simulateMonths(1));
        d.autoBuildProbeForTest = null;
        AutoBuilder.Step held = null;
        for (AutoBuilder.Step x : ad.steps()) {
            BuildingsTemplate t = d.getBuildingManager().getTemplateByName(x.building());
            if (x.outcome() == AutoBuilder.Outcome.HELD && x.cut() == AutoBuilder.Cut.DEBT && t != null && t.getLandSqFt() > 0) { held = x; break; }
        }
        assertTrue("fixture: no ground free and the cash at a month's tax: an order that needs ground and money", held != null);
        assertTrue("at a debt limit of 0% - the town over it, owing its central bank's advances (0.7.101; within it on its bonds and"
                        + " bills alone until then) - it buys no ground and borrows nothing: the order held for the limit",
                held != null && d.getLandManager().getOwnedSqFt() == ownedD && ad.getLandOffers() == 0 && ad.getBonds() == 0
                        && paper[1] == paper[0] && String.join(" ", ad.held()).contains("over your limit of 0%"));
        // ...and a limit over nothing its bond would cross (0.7.81): the ground's price in it.
        Game b = noGround(root, "groundbinds");
        AutoBuilder ag = b.getAutoBuilder();
        ag.setDebtLimit(nearTheLimit(b), null);
        b.setCashForTest(AutoBuilder.reserve(b));
        ag.setOn(true, null);
        int[] paperB = new int[2];
        b.autoBuildProbeForTest = after -> paperB[after ? 1 : 0] = b.getDebtManager().getDebt().size();
        double ownedB = b.getLandManager().getOwnedSqFt(), shareB = AutoBuilder.ratio(b);
        quietly(() -> b.simulateMonths(1));
        b.autoBuildProbeForTest = null;
        AutoBuilder.Step heldB = null;
        for (AutoBuilder.Step x : ag.steps()) {
            BuildingsTemplate t = b.getBuildingManager().getTemplateByName(x.building());
            if (x.outcome() == AutoBuilder.Outcome.HELD && x.cut() == AutoBuilder.Cut.DEBT && t != null && t.getLandSqFt() > 0) { heldB = x; break; }
        }
        assertTrue(String.format("fixture: no ground free, the cash at a month's tax, the town's debt %.2f%% of a year's GDP, just under"
                + " a limit of %.0f%%: an order that needs ground and a bond", shareB * 100, ag.getDebtLimit() * 100),
                heldB != null && shareB <= ag.getDebtLimit());
        assertTrue("under a limit every bond would cross it buys no ground and borrows nothing - for no building in the advice's"
                        + " ranking (0.7.101) - the order held for the limit, the ground's price in it",
                heldB != null && b.getLandManager().getOwnedSqFt() == ownedB && ag.getLandOffers() == 0 && ag.getBonds() == 0
                        && paperB[1] == paperB[0] && String.join(" ", ag.held()).contains("of ground it lacks")
                        && String.join(" ", ag.held()).contains("past your limit"));
        Game f = noGround(root, "groundlimit25");
        AutoBuilder af = f.getAutoBuilder();
        f.setCashForTest(AutoBuilder.reserve(f));
        af.setDebtLimit(AutoBuilder.DEBT_LIMIT_MOST, null);
        af.setOn(true, null);
        double[] shareAfter = { Double.NaN };
        f.autoBuildProbeForTest = after -> { if (after) shareAfter[0] = AutoBuilder.ratio(f); };
        quietly(() -> f.simulateMonths(1));
        f.autoBuildProbeForTest = null;
        AutoBuilder.Step sf = firstLand(af);
        assertTrue(String.format("at %.0f%% of a year's GDP it borrows for the ground and the order together on the funding page's"
                        + " bond, and buys both: the city's debt then %.2f%% of a year's GDP", AutoBuilder.DEBT_LIMIT_MOST * 100,
                        shareAfter[0] * 100),
                sf != null && sf.outcome() == AutoBuilder.Outcome.ORDERED && sf.borrowed() > 0
                        && shareAfter[0] <= AutoBuilder.DEBT_LIMIT_MOST && af.getBonds() >= 1);

        // Over the limit (0.7.81): it buys no ground and places nothing; with Build from cash anyway on, the cash pays for both.
        Game v = overTheLimit(noGround(root, "groundover"));
        AutoBuilder av = v.getAutoBuilder();
        av.setOn(true, null);
        double ownedV = v.getLandManager().getOwnedSqFt(), debtV = AutoBuilder.debt(v), cashV = v.getCash();
        int paperV = v.getDebtManager().getDebt().size();
        boolean overV = !av.within(v);
        quietly(() -> v.simulateMonths(1));
        int orderedV = 0;
        for (AutoBuilder.Step x : av.steps()) if (x.outcome() == AutoBuilder.Outcome.ORDERED) orderedV++;
        assertTrue(String.format("fixture: no ground free, the city's debt %.0f%% of a year's GDP against the %.0f%% limit, and"
                        + " the cash to pay (%s over the reserve)", AutoBuilder.ratio(v) * 100, av.getDebtLimit() * 100,
                        DecisionLog.money(cashV - AutoBuilder.reserve(v))), overV && cashV - AutoBuilder.reserve(v) > 0);
        assertTrue("over the limit it buys no ground and places nothing, and borrows nothing",
                orderedV == 0 && v.getLandManager().getOwnedSqFt() == ownedV && av.getLandOffers() == 0 && av.getBonds() == 0
                        && v.getDebtManager().getDebt().size() == paperV);
        Game w = overTheLimit(noGround(root, "groundover-cash"));
        AutoBuilder aw = w.getAutoBuilder();
        aw.setCashAnyway(true, null);
        aw.setOn(true, null);
        double ownedW = w.getLandManager().getOwnedSqFt();
        int paperW = w.getDebtManager().getDebt().size();
        double principalW = w.getDebtManager().getAllPrincipal();
        quietly(() -> w.simulateMonths(1));
        AutoBuilder.Step sw = firstLand(aw);
        assertTrue(sw == null ? "...with Build from cash anyway on, it buys the ground from the cash and places the order (none)"
                        : String.format("...with Build from cash anyway on, it buys the ground from the cash and places the order:"
                        + " %s for %d %s, nothing borrowed", LandManager.areaWords(sw.landSqFt()), sw.ordered(), sw.building()),
                sw != null && sw.outcome() == AutoBuilder.Outcome.ORDERED && sw.borrowed() == 0 && aw.getBonds() == 0
                        && w.getLandManager().getOwnedSqFt() > ownedW && w.getDebtManager().getDebt().size() == paperW
                        && w.getDebtManager().getAllPrincipal() <= principalW);

        // Only ore on offer: the shortcut would buy a field for its ore; it buys none and holds for want of ground.
        Game o = noGround(root, "groundore");
        LandMarket market = o.getLandManager().getMarket();
        List<LandParcel> ore = new ArrayList<>();
        int sitesAt = 1 + LandParcel.RECT_FIELDS + CityLand.AREAS, amountsAt = sitesAt + CityLand.KINDS;
        for (LandParcel p : market.getListing()) {
            double[] row = p.offerRow();
            row[sitesAt + Resource.IRON.ordinal()] = 1;
            row[amountsAt + Resource.IRON.ordinal()] = ORE_TONNES;
            ore.add(LandParcel.fromOfferRow(row));
        }
        market.putOffers(ore);
        boolean allOre = !market.getListing().isEmpty();
        for (LandParcel p : market.getListing()) allOre &= !LandMarket.bareGround(p) && p.getSizeSqFt() > 0;
        LandParcel would = o.bestOffer(Game.LandNeed.shortfall(1));
        AutoBuilder ao = o.getAutoBuilder();
        ao.setOn(true, null);
        double ownedO = o.getLandManager().getOwnedSqFt();
        quietly(() -> o.simulateMonths(1));
        AutoBuilder.Step so = null;
        for (AutoBuilder.Step x : ao.steps()) if (x.outcome() == AutoBuilder.Outcome.HELD && x.cut() == AutoBuilder.Cut.GROUND) { so = x; break; }
        assertTrue("fixture: no ground free and every offer with ore under it, dry ground in each - Build's shortcut would buy one",
                allOre && would != null && !LandMarket.bareGround(would));
        assertTrue("it buys none of them - no field for its ore - and holds the order for want of ground",
                so != null && o.getLandManager().getOwnedSqFt() == ownedO && ao.getLandOffers() == 0);
        Notice no = o.getInbox().live("autobuild");
        assertTrue("...and the inbox says so, naming the land office", no != null && String.join(" ", no.getBody()).contains("land office"));
        ao.setOn(false, o.getDecisions());
        quietly(() -> o.simulateMonths(1));
        assertTrue("...settled the month it is switched off", o.getInbox().live("autobuild") == null);
    }

    /** A year of GDP as SummaryScreen's Debt/GDP reads it (Pieces.annualGdp()): the history's last twelve, scaled up from fewer. */
    static double annualised(Game g) {
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        int months = na.getMonthsRecorded();
        return months <= 0 ? 0 : months >= 12 ? na.getAnnualGdp() : na.getAnnualGdp() / months * 12;
    }

    /** The debt limit's next step over a city's debt now (0.7.81): a limit it is within. */
    static double justOver(Game g) {
        return (Math.floor(AutoBuilder.ratio(g) / AutoBuilder.DEBT_STEP) + 1) * AutoBuilder.DEBT_STEP;
    }

    /**
     * A town brought just under the debt limit's next step over its debt
     * (0.7.101): a twenty-year bond on the funding page as large as keeps the
     * city's debt within that step - found by halving, to the bond's granule -
     * so that no bond an order could take keeps it within; the limit
     * returned. Until 0.7.101 the next step alone was enough, one road's bond
     * crossing it; with the pass walking the advice's ranking past a building
     * the money will not pay for, a cheaper one's bond might not cross.
     */
    static double nearTheLimit(Game g) {
        double limit = justOver(g);
        // A saved .60 is the legacy default and restores to 2.40. Pin another
        // ordinary slider step so the loaded refusal keeps the stated limit.
        if (Math.abs(limit - AutoBuilder.OLD_DEFAULT_DEBT_LIMIT) < 1e-9)
            limit += AutoBuilder.DEBT_STEP;
        double lo = 0, hi = limit * AutoBuilder.annualGdp(g);
        for (int i = 0; i < 60; i++) {
            double mid = (lo + hi) / 2;
            DebtQuote q = AutoBuilder.bondFor(g, mid);
            if (q != null && AutoBuilder.ratioAfter(g, q) <= limit) lo = mid; else hi = mid;
        }
        double borrow = lo;
        if (borrow > 0) quietly(() -> g.handleLongBondForCash(borrow, Game.BUILD_BOND_YEARS, g.fundingLot("Term")));
        return limit;
    }

    /**
     * HL1 (2026-11-11): THE TOWN'S CENTRAL BANK REPAID OUT OF THE CASH IT WAS GIVEN, SO IT STANDS WITHIN THE DEBT LIMIT WHEN THE PASS READS IT. ChildcareCheck's town
     * ends its three years owing the central bank the advances that paid for its stacks (the treasury repays them out of any cash it has at a month's
     * close, so a month on they are gone, but the fixtures read the town before that month and its pass has read the debt already) with the cash set to
     * Founding.WEALTHY_CASH. Main's town owed 8,537 against a year's GDP of 4,515, 189% of the 240% limit. HL1's B buys the services' upkeep of Business
     * Services, which imports three quarters of it - all of it where the sector has no seats, as in this town - so the schools' 143 a month and the care's
     * 2 are an import now: the monthly GDP fell from 383 to 238, the year's from 4,515 to 2,769, the advances only to 7,844, and the same town stood at 283%,
     * over the limit, where a pass borrows nothing and orders what the cash alone does not pay for (main's 189% was only where its GDP stood; the claims
     * here are about what the pass orders, not about the limit). The advances are repaid here, as the treasury repays them, from the cash: the debt is nothing and the
     * town is within the limit by its own figures, whatever its GDP. The towns the limit is the claim of (overTheLimit(), nearTheLimit()) are not repaid.
     */
    static Game repay(Game g) {
        CentralBank bank = g.getCentralBank();
        g.setCashForTest(g.getCash() - bank.repayFromTreasury(bank.getAdvancesToTreasury()));
        return g;
    }

    /** ...and the fixture line saying so, with the ratio it gives. */
    static Game repaid(Game g) {
        repay(g);
        AutoBuilder ab = g.getAutoBuilder();
        assertTrue(String.format("fixture: the town's advances repaid out of its cash (HL1), within the debt limit - %.0f%% of a year's GDP against %.0f%%",
                AutoBuilder.ratio(g) * 100, ab.getDebtLimit() * 100), ab.within(g));
        return g;
    }

    /**
     * A town over the debt limit (0.7.81): a twenty-year bond for twice the default limit's years of GDP, so the
     * city's debt is past DEFAULT_DEBT_LIMIT whatever the bond's price, and its cash back where it was - the cash to pay.
     */
    static Game overTheLimit(Game g) {
        double cash = g.getCash();
        quietly(() -> g.handleLongBondForCash(2 * AutoBuilder.DEFAULT_DEBT_LIMIT * AutoBuilder.annualGdp(g),
                Game.BUILD_BOND_YEARS, g.fundingLot("Term")));
        g.setCashForTest(cash);
        assertTrue("fixture: the funding-page bond actually puts the town over its debt limit", !g.getAutoBuilder().within(g));
        return g;
    }

    /**
     * THE LIMIT, A SHARE OF GDP (0.7.81): a bond's face is what it adds to the debt; under the limit a bond that would
     * cross it is not taken; over it nothing is built and nothing borrowed, with the cash to pay; and with Build from cash
     * anyway on, what the cash pays for, nothing borrowed - and with the cash at a month's tax, held for the cash.
     */
    static void theLimit(Path root, BuildAdvice.Measure roads) {
        // The arithmetic: a bond's face on the books - overdrawn or not, the debt being the bonds and bills.
        Game a = ChildcareCheck.town(root, "limit-face");
        double before = AutoBuilder.debt(a), gdp = AutoBuilder.annualGdp(a);
        DebtQuote q = AutoBuilder.bondFor(a, gdp / 10);
        double predicted = q == null ? Double.NaN : AutoBuilder.debtAfter(a, q);
        quietly(() -> a.handleLongBondForCash(gdp / 10, Game.BUILD_BOND_YEARS, a.fundingLot("Term")));
        cents(String.format("a bond's face is what it adds to the city's debt: %s raised, %s owed (ratioAfter()'s arithmetic)",
                q == null ? "none" : DecisionLog.money(q.cashReceived()), q == null ? "none" : DecisionLog.money(q.faceValue())),
                AutoBuilder.debt(a), predicted);
        Game o = ChildcareCheck.town(root, "limit-overdrawn");
        o.setCashForTest(-gdp / 20);
        DebtQuote qo = AutoBuilder.bondFor(o, gdp / 10);
        double predictedO = qo == null ? Double.NaN : AutoBuilder.debtAfter(o, qo);
        quietly(() -> o.handleLongBondForCash(gdp / 10, Game.BUILD_BOND_YEARS, o.fundingLot("Term")));
        cents("...overdrawn, the bond's cash clears the overdraft first: all the city owes after it is its paper, the bond's face"
                + " with it, and what is still overdrawn (0.7.101; the overdraft outside the debt until then)",
                AutoBuilder.debt(o), predictedO);
        NationalAccounts naa = a.getEconomyManager().getNationalAccounts();
        double owes = a.getDebtManager().getAllPrincipal() + Math.max(0, -a.getCash()) + a.getCentralBank().getAdvancesToTreasury();
        boolean everything = Math.abs(AutoBuilder.ratio(a) - owes / gdp) <= 1e-12 && gdp == naa.getAnnualGdp()
                && Math.abs(owes - (a.getDebtManager().getAllPrincipal() + Math.max(0, -a.getCash())
                + a.getDebtManager().getAdvances())) <= 1e-6 * Math.max(1, owes);
        assertTrue(String.format("...and the ratio is all the city owes - its bonds and bills, its overdraft, its central bank's"
                + " advances, the market's priced debt read live - over the output of the last twelve months as recorded"
                + " (%.2f%%; 0.7.101 - the left panel's Debt/GDP until then, bonds and bills over a year annualised)",
                AutoBuilder.ratio(a) * 100), everything);
        // The overdraft and the central bank's advances, counted (0.7.101): a town overdrawn, a month on.
        Game v = ChildcareCheck.town(root, "limit-advances");
        v.setCashForTest(-gdp / 20);
        double owedBefore = AutoBuilder.debt(v), principalV = v.getDebtManager().getAllPrincipal();
        double advancesBefore = v.getCentralBank().getAdvancesToTreasury();
        quietly(() -> v.simulateMonths(1));
        double advances = v.getCentralBank().getAdvancesToTreasury();
        assertTrue(String.format("a town overdrawn by %s owes that in the limit's debt, and a month on its central bank's advances"
                        + " (%s) and any overdraft left are in it too (0.7.101; outside it until then)", DecisionLog.money(gdp / 20),
                        DecisionLog.money(advances)),
                Math.abs(owedBefore - (principalV + gdp / 20 + advancesBefore)) <= 1e-6 * Math.max(1, owedBefore)
                        && advances > advancesBefore
                        && Math.abs(AutoBuilder.debt(v) - (v.getDebtManager().getAllPrincipal() + Math.max(0, -v.getCash())
                        + advances)) <= 1e-6 * Math.max(1, advances));
        // A young city's year (0.7.101): the output it has recorded, not scaled up to a year.
        Game y = new Game(new GameFiles(root.resolve("young"), root.resolve("young-no-legacy")));
        quietly(y::newGame);
        quietly(() -> {
            LongPlaytest.villageBuild(y, "House", 40);
            LongPlaytest.villageBuild(y, "Convenience Store", 3);
        });
        quietly(() -> y.simulateMonths(3));
        NationalAccounts nay = y.getEconomyManager().getNationalAccounts();
        int monthsY = nay.getMonthsRecorded();
        assertTrue(String.format("a city of %d months recorded reads a year of its output as what it has produced, %s, not scaled up"
                        + " to a year as the screens show it, %s (0.7.101)", monthsY, DecisionLog.money(AutoBuilder.annualGdp(y)),
                        DecisionLog.money(annualised(y))),
                monthsY > 0 && monthsY < 12 && AutoBuilder.annualGdp(y) == nay.getAnnualGdp()
                        && AutoBuilder.annualGdp(y) < annualised(y));

        // A limit a bond would cross: under it now, the cash at a month's tax.
        Game b = ChildcareCheck.town(root, "limit-binds");
        AutoBuilder ab = b.getAutoBuilder();
        ab.setDebtLimit(nearTheLimit(b), null);
        b.setCashForTest(AutoBuilder.reserve(b));
        ab.setOn(true, null);
        int[] paper = new int[2];
        double shareB = AutoBuilder.ratio(b);
        b.autoBuildProbeForTest = after -> paper[after ? 1 : 0] = b.getDebtManager().getDebt().size();
        quietly(() -> b.simulateMonths(1));
        b.autoBuildProbeForTest = null;
        AutoBuilder.Step sb = stepFor(ab, roads);
        assertTrue(String.format("fixture: the town short of road, its debt %.2f%% of a year's GDP - just under a limit of %.0f%%,"
                + " the slider's next step over its own - and its cash at a month's tax", shareB * 100, ab.getDebtLimit() * 100),
                sb != null && sb.outcome() != AutoBuilder.Outcome.AHEAD && shareB <= ab.getDebtLimit());
        String heldB = String.join(" ", ab.held());
        assertTrue("under the limit, a bond that would take the debt past it is not taken: held for the limit, no paper, the"
                        + " inbox saying how far it would go",
                sb != null && sb.outcome() == AutoBuilder.Outcome.HELD && sb.cut() == AutoBuilder.Cut.DEBT && ab.getBonds() == 0
                        && paper[1] == paper[0] && heldB.contains("of a year's GDP, past your limit of "
                        + AutoBuilder.gdpShare(ab.getDebtLimit())));

        // Over the limit, with the cash to pay: nothing built, nothing borrowed.
        Game c = overTheLimit(ChildcareCheck.town(root, "limit-over"));
        AutoBuilder ac = c.getAutoBuilder();
        ac.setOn(true, null);
        double shareC = AutoBuilder.ratio(c), spare = c.getCash() - AutoBuilder.reserve(c);
        int[] paperC = new int[2];
        c.autoBuildProbeForTest = after -> paperC[after ? 1 : 0] = c.getDebtManager().getDebt().size();
        long sitesC = siteCount(c);
        quietly(() -> c.simulateMonths(1));
        c.autoBuildProbeForTest = null;
        AutoBuilder.Step sc = stepFor(ac, roads);
        BuildingsTemplate road = sc == null ? null : c.getBuildingManager().getTemplateByName(sc.building());
        double roadCost = road == null ? Double.NaN : c.quoteBuild(road, 1).total;
        assertTrue(String.format("fixture: the town short of road, its debt %.0f%% of a year's GDP against the default %.0f%% limit,"
                        + " and the cash over the reserve (%s) to pay for one (%s)", shareC * 100, ac.getDebtLimit() * 100,
                        DecisionLog.money(spare), DecisionLog.money(roadCost)),
                sc != null && sc.outcome() != AutoBuilder.Outcome.AHEAD && shareC > ac.getDebtLimit() && spare > roadCost);
        int orderedC = 0;
        for (AutoBuilder.Step x : ac.steps()) if (x.outcome() == AutoBuilder.Outcome.ORDERED) orderedC++;
        assertTrue("over the limit it builds nothing and borrows nothing, though the cash would pay: held for the limit",
                orderedC == 0 && sc != null && sc.outcome() == AutoBuilder.Outcome.HELD && sc.cut() == AutoBuilder.Cut.DEBT
                        && ac.getBonds() == 0 && paperC[1] == paperC[0] && siteCount(c) == sitesC);
        Notice nc = c.getInbox().live("autobuild");
        String bodyC = nc == null ? "" : String.join(" ", nc.getBody());
        assertTrue("...and the inbox says the city is over the limit, and names Build from cash anyway",
                bodyC.contains("over your limit of " + AutoBuilder.gdpShare(ac.getDebtLimit())) && bodyC.contains("Build from cash anyway"));

        // ...with Build from cash anyway on: what the cash pays for, nothing borrowed.
        Game d = overTheLimit(ChildcareCheck.town(root, "limit-cash"));
        AutoBuilder ad = d.getAutoBuilder();
        ad.setCashAnyway(true, null);
        ad.setOn(true, null);
        double principalD = d.getDebtManager().getAllPrincipal(), cashD = d.getCash(), reserveD = AutoBuilder.reserve(d);
        int paperD = d.getDebtManager().getDebt().size();
        double[] spentD = { 0 };
        d.autoBuildProbeForTest = after -> { if (after) spentD[0] = cashD - d.getCash(); };
        quietly(() -> d.simulateMonths(1));
        d.autoBuildProbeForTest = null;
        int orderedD = 0;
        double costD = 0;
        for (AutoBuilder.Step x : ad.steps()) if (x.outcome() == AutoBuilder.Outcome.ORDERED) { orderedD++; costD += x.cost(); }
        assertTrue(String.format("with Build from cash anyway on, over the limit it builds what the cash pays for and borrows"
                        + " nothing: %d orders, %s, the cash still at or over its reserve", orderedD, DecisionLog.money(costD)),
                orderedD > 0 && ad.getBonds() == 0 && d.getDebtManager().getDebt().size() == paperD
                        && d.getDebtManager().getAllPrincipal() <= principalD && cashD - spentD[0] >= reserveD - 1e-6);

        // ...and with the cash at a month's tax: held for the cash.
        Game f = overTheLimit(ChildcareCheck.town(root, "limit-nocash"));
        AutoBuilder af = f.getAutoBuilder();
        f.setCashForTest(AutoBuilder.reserve(f));
        af.setCashAnyway(true, null);
        af.setOn(true, null);
        int paperF = f.getDebtManager().getDebt().size();
        quietly(() -> f.simulateMonths(1));
        AutoBuilder.Step sf = stepFor(af, roads);
        assertTrue("...and with the cash at a month's tax, held for the cash, nothing borrowed, the inbox saying it builds from"
                        + " the cash alone",
                sf != null && sf.outcome() == AutoBuilder.Outcome.HELD && sf.cut() == AutoBuilder.Cut.CASH && af.getBonds() == 0
                        && f.getDebtManager().getDebt().size() == paperF
                        && String.join(" ", af.held()).contains("builds from the cash alone"));
    }

    /* ---------------------------------------------------------------- 8 */

    /**
     * Care of every kind is essential (CC1-S), and a school is not: a town spending past its revenue, short of general
     * care, of senior care or of childcare, orders that kind with nothing weighed for its payback; the same sort of town
     * short of a basic school holds it for the payback. Jerus (2026-10-18): care stays essential - built and kept even
     * when it does not pay for itself; section 5 proves it for general care, and the playtest's childcare (CC1) and senior
     * care ride on the other two.
     */
    static void careOfEveryKind(Path root) {
        out.println("\n--- 8. care of every kind is essential, on a deficit (CC1-S) ---");
        for (CareType kind : new CareType[] { CareType.GENERAL, CareType.SENIOR, CareType.CHILDCARE }) {
            BuildAdvice.Measure care = BuildAdvice.Measure.care(kind);
            Game g = deficitTown(root, "deficit-" + kind.name().toLowerCase(Locale.ROOT), care);
            AutoBuilder ab = g.getAutoBuilder();
            // ...read before the month, which orders what it orders.
            long serving = AutoBuilder.serving(g, care);
            double[] sd = BuildAdvice.supplyDemand(g, care, new LinkedHashMap<>());
            double[] balance = { Double.NaN };
            g.autoBuildProbeForTest = after -> { if (!after) balance[0] = g.getEconomyManager().getNationalAccounts().getBalance(); };
            quietly(() -> g.simulateMonths(1));
            g.autoBuildProbeForTest = null;
            AutoBuilder.Step step = stepFor(ab, care);
            assertTrue(String.format("fixture: the town spends past its revenue (%s a month) and is short of %s - %d standing or on"
                            + " site, a supply of %,.0f against a demand of %,.0f - within the limit", DecisionLog.money(balance[0]),
                            kind.getLabel().toLowerCase(Locale.ROOT), serving, sd[0], sd[1]),
                    balance[0] < 0 && step != null && step.outcome() != AutoBuilder.Outcome.AHEAD && ab.within(g)
                            && serving == 0 && sd[1] > sd[0]);
            BuildingsTemplate ordered = step == null ? null : g.getBuildingManager().getTemplateByName(step.building());
            assertTrue(String.format("%s is ordered on the deficit: %s %s, nothing weighed for its payback, an essential service the"
                            + " payback does not hold", kind.getLabel(), step == null ? "no" : step.ordered(),
                            step == null ? "building" : step.building()),
                    step != null && step.outcome() == AutoBuilder.Outcome.ORDERED && step.payback() == null && ordered != null
                            && ordered.getCare() == kind && AutoBuilder.essential(care) && !AutoBuilder.paysBackFirst(care, ordered));
        }

        // ...and the line Jerus drew: a school must pay back. The same sort of town, short of an elementary school.
        BuildAdvice.Measure elementary = BuildAdvice.Measure.school(EducationType.ELEMENTARY);
        Game s = deficitTown(root, "deficit-school", elementary);
        AutoBuilder as = s.getAutoBuilder();
        long servingS = AutoBuilder.serving(s, elementary);
        double[] balanceS = { Double.NaN };
        s.autoBuildProbeForTest = after -> { if (!after) balanceS[0] = s.getEconomyManager().getNationalAccounts().getBalance(); };
        quietly(() -> s.simulateMonths(1));
        s.autoBuildProbeForTest = null;
        AutoBuilder.Step stepS = stepFor(as, elementary);
        BuildingsTemplate schoolT = null;
        for (BuildingsTemplate t : s.getBuildingManager().getTemplates()) if (t.getTeaches() == EducationType.ELEMENTARY) schoolT = t;
        assertTrue(String.format("fixture: the town spends past its revenue (%s a month) and is short of elementary school - %d"
                        + " standing or on site - within the limit", DecisionLog.money(balanceS[0]), servingS),
                balanceS[0] < 0 && stepS != null && stepS.outcome() != AutoBuilder.Outcome.AHEAD && as.within(s) && servingS == 0);
        assertTrue("a school is essential too: the same deficit does not hold it for payback",
                schoolT != null && AutoBuilder.essential(elementary) && !AutoBuilder.paysBackFirst(elementary, schoolT)
                        && stepS != null && stepS.ordered() > 0 && stepS.payback() == null);
    }

    /**
     * ChildcareCheck's town with every building that serves a measure retired, the auto-builder on and the town spending
     * past its revenue - every service's bill as section 5's deficit town has it, and as much again: short of that service,
     * within the limit, and not paying its way.
     */
    static Game deficitTown(Path root, String name, BuildAdvice.Measure retired) {
        Game g = repaid(ChildcareCheck.town(root, name));   // HL1: see repay()
        quietly(() -> {
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                long n = retired.serves(t) ? g.getBuildingManager().getQuantity(t.getId()) : 0;
                if (n > 0) g.getBuildingManager().retire(t, n);
            }
        });
        g.getAutoBuilder().setOn(true, null);
        if (retired.kind() == BuildAdvice.Kind.SCHOOL && retired.school() == EducationType.ELEMENTARY) warrantElementary(g);
        g.getEconomyManager().setHealthcare(g.getEconomyManager().getNationalAccounts().getTotalRevenue() * 2, 0);
        g.getEconomyManager().refreshGovernmentAccounts(0, 0, 0, 0);
        return g;
    }

    static AutoBuilder.Step stepFor(AutoBuilder ab, BuildAdvice.Measure m) {
        for (AutoBuilder.Step s : ab.steps()) if (s.measure().equals(m)) return s;
        return null;
    }

    static long siteCount(Game g) {
        long n = 0;
        for (long v : g.getBuildingManager().getUnderConstructionById()) n += v;
        return n;
    }
}
