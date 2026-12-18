package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Plays a seeded LongPlaytest city under one monetary policy, writing monthly CSV.
 *
 * WHY (P1b): sixteen seeds distinguish a policy's effects from one founding.
 * The runner compiles this driver against its classes snapshot. Adapter reads
 * optional getters reflectively, yielding NaN when a getter is unavailable.
 * LongPlaytest supplies founding, building, policy actions and monthly audits.
 *
 * Arguments are POLICY (AUTO2, ZERO_SLACK, ZERO_HOT, SHOCK, HIGH), seed and CSV.
 * Properties ensemble.months, ensemble.hotStart and ensemble.slackStart
 * override duration and switch months. ensemble.extra adds named getter paths.
 * ensemble.schoolJobs=true adds ordinary and diploma posts and vacancies.
 * ensemble.initial=true records the founding state in a separate .initial.tsv.
 * ensemble.waterTrace=true records passive .water.tsv rows for ZERO_HOT seeds 9 and 15 through month 402.
 */
public class Ensemble {

    /* =====================================================================
       THE FIVE POLICIES (roadmap-inflation.md). Every policy starts on the
       autopilot at a 2% target from the founding; the months below are
       months already run (g.getMonth()) when the setting is applied for the
       month about to run. ★ marks the harness's own judgement calls.
       ===================================================================== */

    enum Policy { AUTO2, ZERO_SLACK, ZERO_HOT, SHOCK, HIGH }

    /** The autopilot's target, every policy, every month it is on. */
    static final double TARGET = .02;
    /** AUTO2: the autopilot for this many months. */
    static final int AUTO2_MONTHS = 2400;
    /** ★ A mature city: where SHOCK and HIGH change policy (and ZERO_SLACK did until 0.7.100). */
    static final int MATURE = 600;
    /** ★ ZERO_SLACK switches at month 1800, after all measured AUTO2 seeds took off by 1243 (P1, inflation spec section 8). */
    static final int SLACK_START = Integer.getInteger("ensemble.slackStart", 1800);
    /** ZERO_SLACK: 0% held this long after SLACK_START. */
    static final int SLACK_ZERO_MONTHS = 240;
    /** ★ ZERO_HOT switches at month 42, after the first annual index reading and before the measured founding boom peaks (P1b). */
    static final int HOT_START = Integer.getInteger("ensemble.hotStart", 42);
    /** ZERO_HOT: 0% held this long... */
    static final int HOT_ZERO_MONTHS = 240;
    /** ...then ★ the autopilot back on for this long, to see the spiral stop. */
    static final int HOT_STOP_MONTHS = 120;
    /** ★ SHOCK: the world's price level times this, once, at MATURE (an import-price shock). */
    static final double SHOCK_SIZE = 1.3;
    /** SHOCK: months run after it. */
    static final int SHOCK_AFTER = 240;
    /** ★ HIGH: the rate held after MATURE. */
    static final double HIGH_RATE = .15;
    /** HIGH: held this long. */
    static final int HIGH_MONTHS = 120;

    /** ★ A city has taken off once its population has reached this (LongPlaytest has no takeoff test of its own). */
    static final int TAKEOFF_POP = Integer.getInteger("ensemble.takeoffPop", 40_000);

    /** -Densemble.moneyReform=off plays every city with the moneys' own reform switched off (CUR1's pairs by seed, on against off). */
    static final boolean MONEY_REFORM = !"off".equals(System.getProperty("ensemble.moneyReform"));

    /** The month a policy's run ends. */
    static int end(Policy p) {
        return switch (p) {
            case AUTO2 -> AUTO2_MONTHS;
            case ZERO_SLACK -> SLACK_START + SLACK_ZERO_MONTHS;
            case ZERO_HOT -> HOT_START + HOT_ZERO_MONTHS + HOT_STOP_MONTHS;
            case SHOCK -> MATURE + SHOCK_AFTER;
            case HIGH -> MATURE + HIGH_MONTHS;
        };
    }

    /** The rate the policy holds for the month after month m, or NaN for the autopilot. */
    static double heldRate(Policy p, int m) {
        return switch (p) {
            case AUTO2, SHOCK -> Double.NaN;
            case ZERO_SLACK -> m >= SLACK_START ? 0 : Double.NaN;
            case ZERO_HOT -> m >= HOT_START && m < HOT_START + HOT_ZERO_MONTHS ? 0 : Double.NaN;
            case HIGH -> m >= MATURE ? HIGH_RATE : Double.NaN;
        };
    }

    /** The phase the month after month m runs in, for the scorer: pre, zero, stop, shock, high, auto. */
    static String phase(Policy p, int m) {
        return switch (p) {
            case AUTO2 -> "auto";
            case ZERO_SLACK -> m >= SLACK_START ? "zero" : "pre";
            case ZERO_HOT -> m < HOT_START ? "pre" : m < HOT_START + HOT_ZERO_MONTHS ? "zero" : "stop";
            case SHOCK -> m >= MATURE ? "shock" : "pre";
            case HIGH -> m >= MATURE ? "high" : "pre";
        };
    }

    static Policy policy;
    static boolean shocked;
    static long distressRetired;
    static double retirementPaid, distressPlotPaid, distressMaterialPaid;
    static PrintWriter retirementCsv;

    /** Sets the dial for the month about to run - the Policy screen's own setters. */
    static void applyPolicy(Game g) {
        int m = g.getMonth();
        DebtManager dm = g.getDebtManager();
        double r = heldRate(policy, m);
        if (Double.isNaN(r)) {
            if (dm.getInflationTarget() != TARGET) dm.setInflationTarget(TARGET);
            if (!dm.isAutopilot()) dm.setAutopilot(true);
        } else if (dm.isAutopilot() || dm.getPolicyRate() != r) {
            // The advisor nudges a hand-held dial between looks; the hand takes it back.
            dm.takeTheDial(r);
        }
        if (policy == Policy.SHOCK && !shocked && m >= MATURE) {
            shockWorld = Adapter.shockWorldLevel(g, SHOCK_SIZE);
            shocked = true;
        }
    }

    static double shockWorld = Double.NaN;

    /* =====================================================================
       THE COLUMNS - the one place a figure is read. A later version adds a
       column here (or through -Densemble.extra, no edit at all). Every read
       goes through Adapter.num(), which returns NaN for a getter this tree
       does not have.
       ===================================================================== */

    /** CBK3 observations: getter reads only, shared with the default-trace observer proof. */
    static void fundingColumns(Map<String, Object> columns, Game g) {
        double remitted = Adapter.num(g, "getCentralBank.getRemitted");
        double revenue = Adapter.num(g, "getEconomyManager.getNationalAccounts.getTotalRevenue");
        columns.put("cb_remitted", remitted);
        columns.put("budget_revenue", revenue);
        columns.put("cb_remittance_share", revenue > 0 ? remitted / revenue : Double.NaN);
        columns.put("bank_failures", Adapter.num(g, "getBank.getFailures"));
        columns.put("cb_remitted_cum", Adapter.num(g, "getCentralBank.getRemittedLifetime"));
    }

    static double peakPop;
    private static final boolean SCHOOL_JOBS = Boolean.getBoolean("ensemble.schoolJobs");

    static LinkedHashMap<String, Object> columns(Game g, String phase, int flagsNew, String newNames) {
        LinkedHashMap<String, Object> c = new LinkedHashMap<>();
        double pop = Adapter.num(g, "getPopulationManager.getPopulation");
        peakPop = Math.max(peakPop, Double.isNaN(pop) ? 0 : pop);
        boolean hasRate = Adapter.num(g, "getPriceIndex.hasRate") == 1;

        c.put("month", (double) g.getMonth());
        c.put("phase", phase);
        c.put("pop", pop);
        c.put("peak_pop", peakPop);
        c.put("took_off", peakPop >= TAKEOFF_POP ? 1.0 : 0.0);
        // the price index and its year
        c.put("index", Adapter.num(g, "getPriceIndex.getIndex"));
        c.put("infl_yoy", hasRate ? Adapter.num(g, "getPriceIndex.inflation") : Double.NaN);
        c.put("food_weight", Adapter.num(g, "getPriceIndex.getFoodWeight"));
        // the dial
        c.put("policy_rate", Adapter.num(g, "getDebtManager.getPolicyRate"));
        c.put("target", Adapter.num(g, "getDebtManager.getInflationTarget"));
        c.put("autopilot", Adapter.num(g, "getDebtManager.isAutopilot"));
        c.put("deposit_rate", Adapter.num(g, "getBank.depositRate"));
        // the currency
        c.put("fx", Adapter.num(g, "getForeignAccounts.getRate"));
        c.put("parity", Adapter.num(g, "getForeignAccounts.getParity"));
        c.put("world_level", Adapter.num(g, "getWorldEconomy.getPriceLevel"));
        // work
        c.put("avg_wage", Adapter.num(g, "getHouseholds.getAverageWage"));
        c.put("unemployment", Adapter.num(g, "getPopulationManager.getUnemploymentRate"));
        if (SCHOOL_JOBS) {
            PopulationManager people = g.getPopulationManager();
            long[] posts = people.getJobs();
            long[] vacancies = people.getJobVacancy();
            int ordinary = JobType.NO_DIPLOMA.ordinal();
            int diploma = JobType.DIPLOMA.ordinal();
            c.put("ordinary_posts", (double) posts[ordinary]);
            c.put("ordinary_vacancies", (double) vacancies[ordinary]);
            c.put("diploma_posts", (double) posts[diploma]);
            c.put("diploma_vacancies", (double) vacancies[diploma]);
        }
        // money and output
        c.put("m0", Adapter.num(g, "getCentralBank.m0"));
        c.put("m2", Adapter.num(g, "getM2"));
        c.put("hh_deposits", Adapter.num(g, "getHouseholdDeposits"));
        c.put("gdp_month", Adapter.num(g, "getEconomyManager.getMonthGdp"));
        // the shelf and rent
        c.put("shelf", Adapter.num(g, "getSectors.retail.getStoreSellPrice"));
        c.put("shelf_floor", Adapter.shelfFloor(g));
        c.put("coverage", Adapter.num(g, "getSectors.retail.getStoreCoverage"));
        c.put("wanted", Adapter.num(g, "getSectors.retail.getWantedDemand"));
        c.put("hh_want", Adapter.num(g, "getSectors.retail.getHouseholdWant"));
        c.put("delivered", Adapter.num(g, "getSectors.retail.getDeliveredShare"));
        c.put("rent", Adapter.num(g, "getSectors.realEstate.getAverageRentPaid"));
        c.put("hunger", Adapter.num(g, "getHouseholdBalance.getHungerRate"));
        // the treasury and the bank
        c.put("treasury_cash", Adapter.num(g, "getCash"));
        c.put("treasury_debt", Adapter.num(g, "getDebtManager.getAllPrincipal"));
        AutoBuilder works = g.getAutoBuilder();
        c.put("works_on", works.isOn() ? 1.0 : 0.0);
        c.put("works_over_limit", works.within(g) ? 0.0 : 1.0);
        c.put("works_orders", (double) works.getOrders());
        c.put("works_off_months", (double) LongPlaytest.worksOffMonths);
        c.put("works_debt_idle_months", (double) LongPlaytest.worksDebtIdleMonths);
        c.put("works_low_months", (double) LongPlaytest.worksLowMonths);
        for (Map.Entry<String, Double> e : LongPlaytest.worksShares(g).entrySet()) {
            c.put("served_" + e.getKey().toLowerCase(Locale.ROOT).replace(' ', '_'), e.getValue());
        }
        c.put("cb_advances", Adapter.num(g, "getCentralBank.getAdvancesToTreasury"));
        c.put("bank_capital_ratio", Adapter.num(g, "getBank.capitalRatio"));
        fundingColumns(c, g);
        // QR1: in-ban backstops are a subset of forgiveness; retirement receipts are gross cash, before debt repayment.
        c.put("overdraft_forgiven_cum", LongPlaytest.forgivenTotal(g.getEconomyManager()));
        c.put("backstop_in_ban_cum", LongPlaytest.backstopInBanSum);
        c.put("backstop_in_ban_months_cum", (double) LongPlaytest.backstopInBanMonths);
        c.put("retirement_paid_cum", retirementPaid);
        c.put("distress_retired_buildings_cum", (double) distressRetired);
        c.put("distress_plot_paid_cum", distressPlotPaid);
        c.put("distress_material_paid_cum", distressMaterialPaid);
        c.put("distress_paid_cum", distressPlotPaid + distressMaterialPaid);
        // the checks
        double residual = Adapter.auditResidual(g);
        c.put("audit_ok", Double.isNaN(residual) ? Double.NaN : residual == 0 ? 1.0 : 0.0);
        c.put("audit_residual", residual);
        c.put("findings_new", (double) flagsNew);
        c.put("findings_distinct", (double) Adapter.findingNames().size());
        // what 0.7.42/0.7.43 are expected to add: NaN until a tree has one of the candidates
        for (Map.Entry<String, String[]> e : Adapter.FUTURE.entrySet()) {
            c.put(e.getKey(), Adapter.first(g, e.getValue()));
        }
        for (Map.Entry<String, String> e : Adapter.EXTRA.entrySet()) {
            c.put(e.getKey(), Adapter.num(g, e.getValue()));
        }
        c.put("shock_world", policy == Policy.SHOCK && g.getMonth() == MATURE + 1 ? shockWorld : Double.NaN);
        c.put("finding", newNames);
        return c;
    }

    /* =====================================================================
       RUNNING - LongPlaytest's own month (run(g, 1): the month, the player's
       answer to a failed bank and its offer, the audit) with the policy set
       before it and a row written after it.
       ===================================================================== */

    static PrintStream real = System.out;
    static final PrintStream quiet = new PrintStream(new OutputStream() {
        @Override public void write(int b) { }
        @Override public void write(byte[] b, int off, int len) { }
    });
    static PrintWriter csv;
    static boolean header;
    static int endMonth;
    static boolean stuck;
    static long started;

    static void run(Game g, int months) {
        for (int i = 0; i < months && !stuck && g.getMonth() < endMonth; i++) step(g);
    }

    static void step(Game g) {
        int before = g.getMonth();
        String ph = phase(policy, before);
        applyPolicy(g);
        int flagsBefore = Adapter.findingCount();
        List<String> namesBefore = new ArrayList<>(Adapter.findingNames());
        // System.out is already the quiet stream (foundAndPlay); progress goes to `real`.
        LongPlaytest.runPlayer(g, 1);
        if (g.getMonth() == before) stuck = true;
        StringBuilder names = new StringBuilder();
        for (String n : Adapter.findingNames()) {
            if (!namesBefore.contains(n)) names.append(names.length() > 0 ? " | " : "").append(n);
        }
        write(columns(g, ph, Adapter.findingCount() - flagsBefore, names.toString()));
        if (g.getMonth() % 120 == 0) {
            real.printf("  %s seed %d month %d pop %.0f index %.4f rate %.2f%% (%.0fs)%n", policy,
                    seed, g.getMonth(), Adapter.num(g, "getPopulationManager.getPopulation"),
                    Adapter.num(g, "getPriceIndex.getIndex"), 100 * Adapter.num(g, "getDebtManager.getPolicyRate"),
                    (System.currentTimeMillis() - started) / 1000.0);
        }
    }

    static void write(LinkedHashMap<String, Object> row) {
        if (!header) {
            csv.println(String.join(",", row.keySet()));
            header = true;
        }
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            Object v = entry.getValue();
            if (b.length() > 0) b.append(',');
            if (v instanceof Double d) {
                if (!Double.isNaN(d)) b.append(Double.isInfinite(d) ? (d > 0 ? "inf" : "-inf")
                        : String.format(Locale.ROOT, entry.getKey().endsWith("_cum") ? "%.17g" : "%.9g", d));
            } else if (v != null) {
                b.append('"').append(v.toString().replace('"', '\'')).append('"');
            }
        }
        csv.println(b);
    }

    /** Optional founding observation; the scored CSV still starts after the first press (REV10c). */
    static final class InitialCapture {
        final Game primary;
        final Path path;
        boolean written;

        InitialCapture(Game primary, Path csvPath) {
            this.primary = primary;
            String name = csvPath.getFileName().toString();
            String stem = name.toLowerCase(Locale.ROOT).endsWith(".csv") ? name.substring(0, name.length() - 4) : name;
            path = csvPath.resolveSibling(stem + ".initial.tsv");
        }

        void observe(Game g, boolean before) {
            if (written || !before || g != primary || g.getMonth() != 1) return;
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("policy", policy.name());
            row.put("seed", seed);
            row.put("month", g.getMonth());
            row.put("has_month_run", g.hasMonthRun());
            row.put("audit_available", false);
            row.put("audit_ok", "");
            row.put("audit_residual", "");
            row.put("pop", Adapter.num(g, "getPopulationManager.getPopulation"));
            row.put("served_water", Adapter.num(g, "getServicesManager.getUtilitiesHandler.getWaterServed"));
            row.put("works_on", g.getAutoBuilder().isOn() ? 1.0 : 0.0);
            row.put("works_orders", (double) g.getAutoBuilder().getOrders());
            row.put("works_off_months", (double) LongPlaytest.worksOffMonths);
            row.put("works_debt_idle_months", (double) LongPlaytest.worksDebtIdleMonths);
            row.put("works_low_months", (double) LongPlaytest.worksLowMonths);
            List<String> values = new ArrayList<>();
            for (Object value : row.values()) {
                values.add(value instanceof Double d ? Double.isNaN(d) ? "" : String.format(Locale.ROOT, "%.9g", d) : value.toString());
            }
            try {
                Files.writeString(path, String.join("\t", row.keySet()) + "\n" + String.join("\t", values) + "\n");
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            written = true;
        }
    }

    /** Optional paired-town evidence; none of these rows enter the scored CSV. */
    static final class WaterCapture implements AutoCloseable {
        private static final BuildAdvice.Measure WATER = BuildAdvice.Measure.of(BuildAdvice.Kind.WATER);
        final Game primary;
        final PrintWriter writer;
        boolean header;

        WaterCapture(Game primary, Path csvPath) throws java.io.IOException {
            this.primary = primary;
            String name = csvPath.getFileName().toString();
            String stem = name.toLowerCase(Locale.ROOT).endsWith(".csv") ? name.substring(0, name.length() - 4) : name;
            writer = new PrintWriter(Files.newBufferedWriter(csvPath.resolveSibling(stem + ".water.tsv")));
        }

        void observe(Game g, boolean before) {
            int month = g.getMonth();
            if (g != primary || month < 1 || month > 402) return;
            double[] sd = BuildAdvice.supplyDemand(g, WATER, Map.of());
            Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, WATER);
            BuildingManager bm = g.getBuildingManager();
            java.util.StringJoiner sites = new java.util.StringJoiner(";");
            BuildingsTemplate pending = null;
            double first = Double.NaN;
            for (Map.Entry<BuildingsTemplate, Long> entry : site.entrySet()) {
                sites.add(entry.getKey().getName() + "=" + entry.getValue());
                double lead = bm.siteUnitMonths(entry.getKey(), 1, g.getBuildingOutput());
                if (Double.isFinite(lead) && lead >= 0 && (pending == null || lead < first)) {
                    pending = entry.getKey();
                    first = lead;
                }
            }
            // With a site, compare its first pending unit with one MORE of that same works.
            BuildingsTemplate additional = pending;
            if (additional == null && !site.isEmpty()) additional = site.keySet().iterator().next();
            double added = additional == null ? Double.NaN : g.quoteBuild(additional, 1).months;
            if (additional == null) {
                double least = Double.POSITIVE_INFINITY;
                for (BuildingsTemplate t : bm.getKnownTemplates()) {
                    if (!WATER.serves(t)) continue;
                    double unit = BuildAdvice.built(g, WATER, t);
                    if (!(unit > 0) || unit > least) continue;
                    double quote = g.quoteBuild(t, 1).months;
                    if (unit < least || Double.isFinite(quote) && quote >= 0
                            && (!Double.isFinite(added) || quote < added)) {
                        additional = t;
                        added = quote;
                    }
                    least = unit;
                }
            }
            AutoBuilder auto = g.getAutoBuilder();
            AutoBuilder.Step step = auto.steps().stream().filter(s -> s.measure().equals(WATER)).findFirst().orElse(null);
            WaterSettled settled = g.getWaterSettled();
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            row.put("policy", policy.name());
            row.put("seed", seed);
            row.put("phase", before ? "before" : "after");
            row.put("month", month);
            row.put("has_month_run", g.hasMonthRun());
            row.put("pop", g.getPopulationManager().getPopulation());
            row.put("supply", sd[0]);
            row.put("demand", sd[1]);
            row.put("live_served", sd[1] > 0 ? sd[0] / sd[1] : 1);
            row.put("settled_served", settled.served);
            row.put("settled_short_units", settled.shortUnits);
            row.put("warranted", BuildAdvice.warranted(g, WATER));
            row.put("water_site", sites);
            row.put("on_site_units", BuildAdvice.units(site));
            row.put("standing", bm.standingWhere(WATER::serves));
            row.put("promise_months", auto.promisedMonths(g, WATER));
            row.put("pending_first_template", pending == null ? "" : pending.getName());
            row.put("pending_first_months", first);
            row.put("additional_template", additional == null ? "" : additional.getName());
            row.put("additional_months", added);
            row.put("outcome", step == null ? "" : step.outcome());
            row.put("building", step == null || step.building() == null ? "" : step.building());
            row.put("cut", step == null ? "" : step.cut());
            row.put("wanted", step == null ? "" : step.wanted());
            row.put("ordered", step == null ? "" : step.ordered());
            row.put("held_words", auto.held());
            row.put("debt_gdp", AutoBuilder.ratio(g));
            row.put("debt_limit", auto.getDebtLimit());
            if (!header) {
                writer.println(String.join("\t", row.keySet()));
                header = true;
            }
            List<String> values = new ArrayList<>();
            for (Object value : row.values()) {
                String text = value instanceof Double d ? Double.isNaN(d) ? "" : String.format(Locale.ROOT, "%.12g", d)
                        : value == null ? "" : value.toString();
                values.add(text.replace('\t', ' ').replace('\r', ' ').replace('\n', ' '));
            }
            writer.println(String.join("\t", values));
        }

        @Override public void close() { writer.close(); }
    }

    static int seed;

    /** QR1's paired cash observation: run the unchanged default player, including its saves and final checks. */
    static void defaultPlaytest(String[] args) throws Exception {
        policy = Policy.valueOf(args[0].toUpperCase(Locale.ROOT));
        if (policy != Policy.AUTO2) throw new IllegalArgumentException("default player has no ensemble policy");
        seed = Integer.parseInt(args[1]);
        endMonth = Integer.getInteger("ensemble.months", AUTO2_MONTHS);
        System.setProperty("playtest.seed", Integer.toString(seed));
        System.setProperty("playtest.months", Integer.toString(endMonth));
        Adapter.parseExtra(System.getProperty("ensemble.extra"));
        Path out = Paths.get(args[2]);
        csv = new PrintWriter(Files.newBufferedWriter(out), true);
        retirementCsv = new PrintWriter(Files.newBufferedWriter(out.resolveSibling(out.getFileName() + ".retirements.tsv")), true);
        retirementCsv.println("month\tsector\tdistress\tbuildings\tplot_paid\tmaterial_paid\trunning_income\tnet_loss_months\toperating_loss_months");
        started = System.currentTimeMillis();
        DefaultCapture capture = new DefaultCapture();
        Runtime.getRuntime().addShutdownHook(new Thread(capture::finish, "default-playtest-export"));
        LongPlaytest.primaryCreated = capture::attach;
        LongPlaytest.monthObserved = capture::month;
        // main owns its assertions and System.exit. DONE certifies the export, not those assertions.
        LongPlaytest.main(new String[0]);
    }

    static final class DefaultCapture {
        Game primary;
        int last, flags;
        double forgivenObserved, forgivenInBan, backstop;
        long banMonths;
        boolean closed, bad;
        List<String> names = new ArrayList<>();

        void attach(Game g) {
            if (closed) return;
            if (primary != null && primary != g) throw new IllegalStateException("primary city changed");
            primary = g;
            g.watchRetirements(r -> recordRetirement(g, r));
        }

        void month(Game g) {
            if (closed || g != primary) return;
            if (g.getMonth() != last + 1) throw new IllegalStateException("non-contiguous primary months");
            boolean completed = g.hasMonthRun();
            if (last == 0 ? completed : !completed) throw new IllegalStateException("expected founding baseline, then played months");
            last = g.getMonth();
            EconomyManager em = g.getEconomyManager();
            BusinessDebtManager debt = em.getBusinessDebtManager();
            for (String sector : completed ? Sectors.KEYS : new String[0]) {
                double f = em.getOverdraftForgivenThisMonth(sector);
                double b = debt.getBackstopInBanThisMonth(sector);
                forgivenObserved += f;
                if (b > 0) { forgivenInBan += f; backstop += b; banMonths++; }
            }
            StringBuilder fresh = new StringBuilder();
            for (String name : Adapter.findingNames()) {
                if (!names.contains(name)) fresh.append(fresh.length() == 0 ? "" : " | ").append(name);
            }
            int now = Adapter.findingCount();
            LinkedHashMap<String, Object> row = columns(g, completed ? "default" : "founding", now - flags, fresh.toString());
            if (!completed) { row.put("audit_ok", Double.NaN); row.put("audit_residual", Double.NaN); }
            row.put("backstop_in_ban_cum", backstop);
            row.put("backstop_in_ban_months_cum", (double) banMonths);
            row.put("overdraft_forgiven_observed_cum", forgivenObserved);
            row.put("overdraft_forgiven_in_ban_cum", forgivenInBan);
            write(row);
            flags = now;
            names = new ArrayList<>(Adapter.findingNames());
            if (last == endMonth) close(); // exclude the default player's overshoot and later fixture cities
        }

        synchronized void close() {
            if (closed) return;
            bad = csv.checkError() || retirementCsv.checkError();
            csv.close();
            retirementCsv.close();
            bad |= csv.checkError() || retirementCsv.checkError();
            closed = true;
            if (primary != null) primary.watchRetirements(null);
        }

        synchronized void finish() {
            close();
            if (last == endMonth && !bad) {
                real.printf("DONE AUTO2 seed %d months %d of %d in %.1fs (default-player export only)%n",
                        seed, last, endMonth, (System.currentTimeMillis() - started) / 1000.0);
            } else real.printf("INCOMPLETE default-player export: month %d of %d, IO error %b%n", last, endMonth, bad);
        }
    }

    static void recordRetirement(Game g, Game.Retirement r) {
        retirementPaid += r.plotPaid() + r.materialPaid();
        if (r.distress()) {
            distressRetired += r.buildings();
            distressPlotPaid += r.plotPaid();
            distressMaterialPaid += r.materialPaid();
        }
        retirementCsv.printf(Locale.ROOT, "%d\t%s\t%b\t%d\t%.17g\t%.17g\t%.17g\t%d\t%d%n",
                g.getMonth(), r.sector(), r.distress(), r.buildings(), r.plotPaid(), r.materialPaid(), r.runningIncome(),
                g.getBusinessInvestment().getLossMonths(r.sector()), g.getBusinessInvestment().getOperatingLossMonths(r.sector()));
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT);
        if (Boolean.getBoolean("ensemble.defaultPlaytest")) { defaultPlaytest(args); return; }
        policy = Policy.valueOf(args[0].toUpperCase(Locale.ROOT));
        seed = Integer.parseInt(args[1]);
        Path outCsv = Paths.get(args[2]);
        endMonth = Math.min(end(policy), Integer.getInteger("ensemble.months", Integer.MAX_VALUE));
        // LongPlaytest's founding reads its seed from this property.
        System.setProperty("playtest.seed", Integer.toString(seed));
        Adapter.parseExtra(System.getProperty("ensemble.extra"));
        Adapter.quietLongPlaytest(quiet);

        Path root = Files.createTempDirectory("ensemble");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        started = System.currentTimeMillis();
        Game g;
        System.setOut(quiet);
        try {
            g = new Game(files, LongPlaytest.played(null));
            g.run();
        } finally {
            System.setOut(real);
        }
        g.watchRetirements(r -> recordRetirement(g, r));
        String threw = null;
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(outCsv));
             PrintWriter events = new PrintWriter(Files.newBufferedWriter(outCsv.resolveSibling(outCsv.getFileName() + ".retirements.tsv")));
             WaterCapture water = Boolean.getBoolean("ensemble.waterTrace") && policy == Policy.ZERO_HOT && (seed == 9 || seed == 15)
                     ? new WaterCapture(g, outCsv) : null) {
            csv = w;
            retirementCsv = events;
            events.println("month\tsector\tdistress\tbuildings\tplot_paid\tmaterial_paid\trunning_income\tnet_loss_months\toperating_loss_months");
            java.util.function.BiConsumer<Game, Boolean> previous = LongPlaytest.passiveObserver;
            InitialCapture initial = Boolean.getBoolean("ensemble.initial") ? new InitialCapture(g, outCsv) : null;
            boolean sidecars = initial != null || water != null;
            java.util.function.BiConsumer<Game, Boolean> observed = !sidecars ? previous : (city, before) -> {
                if (previous != null) previous.accept(city, before);
                if (initial != null) initial.observe(city, before);
                if (water != null) water.observe(city, before);
            };
            if (sidecars) LongPlaytest.passiveObserver = observed;
            try {
                foundAndPlay(g, files);
                if (events.checkError()) throw new java.io.IOException("retirement event export failed");
                if (water != null && water.writer.checkError()) throw new java.io.IOException("water trace export failed");
            } catch (Throwable t) {
                threw = t.toString();
                System.setOut(real);
                LinkedHashMap<String, Object> last = columns(g, "threw", 1, "THREW: " + t);
                write(last);
            } finally {
                // A caller may deliberately replace/remove its observer during the run; keep that lifecycle too.
                if (sidecars && LongPlaytest.passiveObserver == observed) LongPlaytest.passiveObserver = previous;
            }
        }
        double secs = (System.currentTimeMillis() - started) / 1000.0;
        real.printf("DONE %s seed %d months %d of %d in %.1fs%s%n", policy, seed, g.getMonth(), endMonth, secs,
                threw == null ? (stuck ? " (stuck)" : "") : " THREW " + threw);
        LongPlaytest.cleanUp(root);
    }

    /* =====================================================================
       THE FOUNDING AND THE RHYTHM - LongPlaytest.main's, line for line, with
       the policy's setups in place of the playtest flags and run() the one
       above. Keep it in step with LongPlaytest.main when that changes.
       ===================================================================== */

    static void foundAndPlay(Game g, GameFiles files) {
        System.setOut(quiet);
        try {
            // THE DIAL'S HAND AND THE ROLLOVER, STATED: the setups LongPlaytest
            // makes at the founding - here the autopilot at 2%, every policy.
            g.getDebtManager().setInflationTarget(TARGET);
            g.getDebtManager().setAutopilot(true);
            g.setRolloverMode(LongPlaytest.ROLLOVER);
            g.setRescueMode(LongPlaytest.RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
            g.setFundDial(LongPlaytest.FUND_DIAL);
            g.getMoneyReform().setOn(MONEY_REFORM);

            // ...and the D$'s market of the seed's own (XR1), as LongPlaytest.main reads its seed.
            LongPlaytest.seedMarket(g, seed);

            if (LongPlaytest.FOUNDING == Founding.Preset.INSANE) LongPlaytest.borrowForTheVillage(g);
            LongPlaytest.startAutomaticWorks(g);
            LongPlaytest.villageBuild(g, "House", 40 + seed % 4);
            LongPlaytest.villageBuild(g, "Convenience Store", 3);
            LongPlaytest.villageBuild(g, "Mixed Farm", 2);
            run(g, 3 + (seed / 4) % 3);
            LongPlaytest.villageBuild(g, "House", 20 + (seed / 12) % 3);
            run(g, 4);
            LongPlaytest.villageBuild(g, "Convenience Store", 2);
            LongPlaytest.villageBuild(g, "Construction Depot", 1);
            run(g, 5);
            LongPlaytest.advise(g);
            run(g, 6);
            LongPlaytest.ensureSchools(g);

            int stop = 0;
            while (g.getMonth() < endMonth && !stuck) {
                stop++;
                int skip = switch (stop % 6) {
                    case 0 -> 100;
                    case 1 -> 12;
                    case 2 -> 24;
                    case 3 -> 60;
                    case 4 -> 6;
                    default -> 120;
                };
                skip = Math.min(skip, LongPlaytest.longestSkip());
                // ...its ground watched across the skip, as LongPlaytest.main's (LP-G1: THE GROUND, WATCHED ACROSS A SKIP).
                LongPlaytest.skipWatchingGround(g, Math.max(0, Math.min(skip, endMonth - g.getMonth())), () -> run(g, 1));
                if (g.getMonth() >= endMonth || stuck) break;
                LongPlaytest.ensureSchools(g);

                for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                    if (LongPlaytest.advise(g) == null) break;
                    run(g, 1);
                }
                run(g, 2);

                if (stop % 19 == 0) {
                    DebtManager m = g.getDebtManager();
                    if (m.foreignWindowOpen() && m.foreignRate() < m.getRate()) {
                        // LongPlaytest's own conversions, the rate floored at the founding's cent in today's unit (REV-CUR1 10;
                        // delta 3, D: MoneyReformCheck 10 holds them).
                        double ask = Math.max(5_000, LongPlaytest.usdFor(g, g.getEconomyManager().getMonthGdp() * .5));
                        if (LongPlaytest.BORROW_AT_HOME) {
                            g.handleLongBondLogic(LongPlaytest.localFor(g, ask), 20, 100);
                        } else {
                            g.handleForeignLogic("Term", ask, 20, 100, false);
                        }
                    }
                }
                if (stop % 13 == 0) {
                    LandParcel spare = g.getLandManager().getMarket().bestValue();
                    if (spare != null && spare.localPrice(g.getForeignAccounts().getRate()) < g.getCash() * .1) {
                        g.buyLandParcel(spare.getId());
                    }
                }
                if (stop % 19 == 0) {
                    BuildingsTemplate house = LongPlaytest.template(g, "House");
                    if (house != null && g.getBuildingManager().getQuantity(house.getId()) > 60) {
                        g.getBuildingManager().retire(house, 10);
                    }
                }
                // (LongPlaytest's save/reload round trip every 7th stop is left out: see the class comment.)
            }
        } finally {
            System.setOut(real);
        }
    }

    /* =====================================================================
       THE ADAPTER - every read that could change between versions.

       num(root, "a.b.c") calls a(), then b() on what that returned, then c(),
       each a no-argument method (or, failing that, a field) found by name,
       public or not; the result is a double (a boolean reads 1 or 0). A name
       this tree does not have, a null on the way or a throw reads NaN - so a
       driver compiled against 0.7.43 still compiles and runs, and a column a
       tree has not grown yet is empty in the CSV rather than a build failure.

       Three reads are more than one getter and are kept here so the version
       logic is in one place: the shelf's floor, the money audit's verdict and
       the import shock. And LongPlaytest's findings map, read by reflection so
       a change in its Finding record does not break the build.
       ===================================================================== */

    static final class Adapter {

        /** Columns 0.7.42/0.7.43 are expected to add, each with the getter paths it might be found at; the first that exists wins. Edit a line here when the name is known. */
        static final LinkedHashMap<String, String[]> FUTURE = new LinkedHashMap<>();
        static {
            FUTURE.put("expected_infl", new String[] {
                    "getCentralBank.getExpectedInflation", "getDebtManager.getExpectedInflation",
                    "getPriceIndex.getExpectedInflation", "getLabourMarket.getExpectedInflation",
                    "getExpectedInflation" });
            FUTURE.put("credibility", new String[] {
                    "getCentralBank.getCredibility", "getDebtManager.getCredibility", "getCredibility" });
            FUTURE.put("shelf_clearing", new String[] {
                    "getSectors.retail.getClearingPrice", "getSectors.retail.getClearingSellPrice" });
            FUTURE.put("rent_clearing", new String[] {
                    "getSectors.realEstate.getClearingRent", "getSectors.realEstate.getClearingPrice" });
        }

        /** -Densemble.extra columns, name to path. */
        static final LinkedHashMap<String, String> EXTRA = new LinkedHashMap<>();

        static void parseExtra(String spec) {
            if (spec == null || spec.isBlank()) return;
            for (String part : spec.split(";")) {
                int eq = part.indexOf('=');
                if (eq > 0) EXTRA.put(part.substring(0, eq).trim(), part.substring(eq + 1).trim());
            }
        }

        private static final Map<String, Object> CACHE = new HashMap<>();
        private static final Object MISSING = new Object();

        /** A no-argument method, else a field, by name on this class or a superclass; MISSING if neither. */
        private static Object member(Class<?> type, String name) {
            String key = type.getName() + "#" + name;
            Object hit = CACHE.get(key);
            if (hit != null) return hit;
            Object found = MISSING;
            for (Class<?> c = type; c != null && found == MISSING; c = c.getSuperclass()) {
                try {
                    Method m = c.getDeclaredMethod(name);
                    m.setAccessible(true);
                    found = m;
                } catch (NoSuchMethodException | RuntimeException e) {
                    try {
                        Field f = c.getDeclaredField(name);
                        f.setAccessible(true);
                        found = f;
                    } catch (NoSuchFieldException | RuntimeException e2) { /* next class up */ }
                }
            }
            CACHE.put(key, found);
            return found;
        }

        /** Walks a dotted path off root; null when any step is missing or throws. */
        static Object get(Object root, String path) {
            Object at = root;
            for (String name : path.split("\\.")) {
                if (at == null) return null;
                Object m = member(at.getClass(), name);
                try {
                    if (m instanceof Method method) at = method.invoke(at);
                    else if (m instanceof Field field) at = field.get(at);
                    else return null;
                } catch (ReflectiveOperationException | RuntimeException e) {
                    return null;
                }
            }
            return at;
        }

        static double num(Object root, String path) {
            Object v = get(root, path);
            if (v instanceof Number n) return n.doubleValue();
            if (v instanceof Boolean b) return b ? 1 : 0;
            return Double.NaN;
        }

        /** The first of several paths this tree has. */
        static double first(Object root, String[] paths) {
            for (String p : paths) {
                double v = num(root, p);
                if (!Double.isNaN(v)) return v;
            }
            return Double.NaN;
        }

        /** A static field's number, by class and name; NaN if this tree has no such field. */
        static double staticNum(String className, String field) {
            try {
                Field f = Class.forName(className).getDeclaredField(field);
                f.setAccessible(true);
                Object v = f.get(null);
                return v instanceof Number n ? n.doubleValue() : Double.NaN;
            } catch (ReflectiveOperationException | RuntimeException e) {
                return Double.NaN;
            }
        }

        /**
         * THE SHELF'S FLOOR: a getter if the tree has one (0.7.43 is expected to
         * make cost-plus the floor under a clearing price), else 0.7.41's own
         * arithmetic in Retail.repriceShelf - the opening price or the food
         * basket's cost times RETAIL_MARKUP, whichever is higher.
         */
        static double shelfFloor(Game g) {
            double named = first(g, new String[] {
                    "getSectors.retail.getShelfFloor", "getSectors.retail.getCostFloor",
                    "getSectors.retail.getFloorPrice" });
            if (!Double.isNaN(named)) return named;
            double opening = num(g, "getSectors.retail.getOpeningSellPrice");
            double cost = num(g, "getSectors.retail.getFoodPrice");
            double markup = staticNum("ham.citybuildersim.sectors.Retail", "RETAIL_MARKUP");
            return Math.max(opening, cost * markup);
        }

        /**
         * THE MONEY AUDIT'S VERDICT, LongPlaytest.audit()'s own test: a month's
         * residual over a cent and over 1e-7 of what moved, or money that moved
         * after the audit struck, is a failure. Returns 0 for a clean month,
         * the residual (or the drift) otherwise, NaN if the tree has no audit.
         */
        static double auditResidual(Game g) {
            Object result = get(g, "getLastMoneyAudit");
            if (result == null) return Double.NaN;
            double residual = num(result, "residual");
            double relative = num(result, "relative");
            double drift = num(g, "getPostAuditDrift");
            if (Math.abs(residual) > .01 && relative > 1e-7) return residual;
            if (Math.abs(drift) > .01) return drift;
            return 0;
        }

        /**
         * THE IMPORT SHOCK: the world's price level times `size`, once. Through
         * WorldEconomy.shockLevel() where the tree has it (WN4: on the US's
         * path the next month would recompute the level and forget the shock,
         * so the factor is kept and the step is permanent); else through
         * WorldEconomy's own public save and restore, the only door the level
         * had. Either way only the level moves: the thirteen-month ring stays,
         * so the world's realised inflation reads the jump for a year, and on
         * the walk the trend pull (TREND_PULL) takes it back over decades.
         * Returns the new level, NaN if this tree's world has no such door.
         */
        static double shockWorldLevel(Game g, double size) {
            Object world = get(g, "getWorldEconomy");
            if (world == null) return Double.NaN;
            try {
                world.getClass().getMethod("shockLevel", double.class).invoke(world, size);
                return num(world, "getPriceLevel");
            } catch (NoSuchMethodException older) {
                // An older tree: the save-and-restore door below.
            } catch (ReflectiveOperationException | RuntimeException e) {
                return Double.NaN;
            }
            try {
                Method save = world.getClass().getMethod("toSaveArray");
                Method restore = world.getClass().getMethod("restore", double[].class);
                double[] s = (double[]) save.invoke(world);
                s[0] *= size;
                restore.invoke(world, (Object) s);
                return num(world, "getPriceLevel");
            } catch (ReflectiveOperationException | RuntimeException e) {
                return Double.NaN;
            }
        }

        /** LongPlaytest's findings, by name. */
        @SuppressWarnings("unchecked")
        static java.util.Set<String> findingNames() {
            Object map = staticObject("ham.citybuildersim.LongPlaytest", "findings");
            return map instanceof Map<?, ?> m ? (java.util.Set<String>) m.keySet() : java.util.Set.of();
        }

        /** Every flag LongPlaytest has raised, summed over its findings (each finding's count). */
        static int findingCount() {
            Object map = staticObject("ham.citybuildersim.LongPlaytest", "findings");
            if (!(map instanceof Map<?, ?> m)) return 0;
            int sum = 0;
            for (Object f : m.values()) {
                double n = num(f, "count");
                sum += Double.isNaN(n) ? 1 : (int) n;
            }
            return sum;
        }

        /** LongPlaytest's report stream, pointed at nothing: its audit prints under some flags. */
        static void quietLongPlaytest(PrintStream quiet) {
            try {
                Field f = Class.forName("ham.citybuildersim.LongPlaytest").getDeclaredField("out");
                f.setAccessible(true);
                f.set(null, quiet);
            } catch (ReflectiveOperationException | RuntimeException e) { /* nothing to quiet */ }
        }

        private static Object staticObject(String className, String field) {
            try {
                Field f = Class.forName(className).getDeclaredField(field);
                f.setAccessible(true);
                return f.get(null);
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }
    }
}
