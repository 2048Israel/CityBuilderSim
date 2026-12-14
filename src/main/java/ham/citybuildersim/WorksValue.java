package ham.citybuildersim;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A work's discounted cost and the output its service prevents losing (HW1).
 * WHY. A plant's cheap used kW hid its land and a shortage's lost work. These
 * are comparisons at today's prices, never entries in the city's money books.
 */
public final class WorksValue {
    private WorksValue() { }

    /** Present values in local thousands; jobs and payroll are shown separately from their tax return. */
    public record Value(double capital, double land, double futureCapital, long futureUnits, double financing,
                        double running, double avoided, double payroll, double payrollReturned,
                        double jobs, double unfilled, double lead, double used) {
        public double cost() { return capital + land + futureCapital + financing + running; }
        public double net() { return cost() - avoided - payrollReturned; }
        /** Informational cost per physical unit relieved; reserve-only work has no such denominator. */
        public double perUsed() { return used > 0 ? net() / used : Double.POSITIVE_INFINITY; }
        public String words() {
            return String.format("%d-year maintained-service present value: order %s + land %s"
                            + " + %d later works and land %s + new financing %s + running %s"
                            + " - prevented output loss %s - payroll returned %s = %s."
                            + " Physical relief %.1f/month; initial %.0f posts (%.0f unfilled);"
                            + " initial payroll %s/month; opens %.1f months.",
                    BuildAdvice.LIFE_MONTHS / 12, DecisionLog.money(capital), DecisionLog.money(land),
                    futureUnits, DecisionLog.money(futureCapital), DecisionLog.money(financing),
                    DecisionLog.money(running), DecisionLog.money(avoided), DecisionLog.money(payrollReturned),
                    DecisionLog.money(net()), used, jobs, unfilled, DecisionLog.money(payroll), lead);
        }
    }

    public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site,
                           BuildingsTemplate t, long count, double landLeft) {
        return of(g, m, site, NewUnit.of(g, t, Math.max(1, count)), count, landLeft, g.getCash());
    }

    /** ...for one new building already resolved (QN1): its own posts; the template it is of is what is ordered. */
    public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site,
                           NewUnit u, long count, double landLeft) {
        return of(g, m, site, u, count, landLeft, g.getCash());
    }

    /** The same comparison after earlier cards have used some of the treasury. */
    public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site,
                           BuildingsTemplate t, long count, double landLeft, double cashLeft) {
        return of(g, m, site, NewUnit.of(g, t, Math.max(1, count)), count, landLeft, cashLeft);
    }

    /** ...for one new building already resolved (QN1). */
    public static Value of(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site,
                           NewUnit u, long count, double landLeft, double cashLeft) {
        BuildingsTemplate t = u.template();
        if (count <= 0) return new Value(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        Game.BuildQuote q = g.quoteBuild(t, count);
        double lead = Double.isFinite(q.months) ? Math.max(0, q.months) : 0;
        double monthlyRate = Math.max(0, BuildAdvice.lifeRate(g)) / 12;
        double factor = annuity(monthlyRate, Math.max(0, BuildAdvice.LIFE_MONTHS - lead))
                * Math.pow(1 + monthlyRate, -lead);
        double jobs = 0, unfilled = 0, payroll = 0, returned = 0;
        PopulationManager people = g.getPopulationManager();
        double[] wages = people.getWagesPerType(), fill = people.getJobFillRate();
        long ready = site.getOrDefault(t, 0L);
        long[] crew = StackCrew.staged(g, u, ready, ready + count);
        for (JobType job : JobType.values()) {
            double posts = crew[job.ordinal()];
            jobs += posts;
            unfilled += posts * Math.max(0, 1 - fill[job.ordinal()]);
            double paid = posts * wages[job.ordinal()] * fill[job.ordinal()];
            payroll += paid;
            returned += paid * g.getEconomyManager().getTaxPolicy().payslipShare(WageBand.of(job));
        }
        Map<BuildingsTemplate, Long> order = Map.of(t, count);
        double footprint = t.getLandSqFt() * (double) count;
        GroundPlan ground = new GroundPlan(g, t, landLeft);
        double usableGround = ground.free;
        double groundCash = ground.take(g.landNeededFor(t, count));
        Maintenance maintenance = new Maintenance(t, u, count, usableGround, cashLeft, q.total + groundCash, ground);
        Relief relief = relief(g, m, site, order, lead, maintenance);
        return new Value(q.total, BuildAdvice.landValue(g, t, footprint, usableGround), relief.futureCapital(),
                relief.futureUnits(), relief.financing(), relief.running(),
                relief.avoided(), payroll, returned * factor + relief.futurePayrollReturned(),
                jobs, unfilled, lead, relief.used());
    }

    /** A paving is the whole replacement plan, including the ground freed and running-cost difference. */
    public static Value paving(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site, long count, double landLeft) {
        return paving(g, m, site, count, landLeft, g.getCash());
    }

    public static Value paving(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site,
                               long count, double landLeft, double cashLeft) {
        if (count <= 0) return new Value(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        Game.BuildQuote q = g.quotePave(count);
        BuildingsTemplate to = g.getBuildingManager().getTemplateByName(ConstructionControl.PAVE_TO);
        double lead = Double.isFinite(q.months) ? Math.max(0, q.months) : 0;
        GroundPlan ground = new GroundPlan(g, to, landLeft);
        ground.take(-BuildAdvice.pavingFrees(g) * count);
        Maintenance maintenance = new Maintenance(to, null, count, landLeft, cashLeft, q.total, ground);
        Relief relief = relief(g, m, site, BuildAdvice.times(Map.of(), BuildAdvice.pavingStep(g), count), lead, maintenance);
        return new Value(q.total, -BuildAdvice.landValue(g, BuildAdvice.pavingFrees(g) * count, landLeft),
                relief.futureCapital(), relief.futureUnits(), relief.financing(), relief.running(),
                relief.avoided(), 0, 0, 0, 0, lead, relief.used());
    }

    /** Later works are priced in the comparison and ordered by later monthly passes. */
    private record Maintenance(BuildingsTemplate template, NewUnit unit, long count, double landLeft,
                               double cashLeft, double initialCashCost, GroundPlan ground) { }

    private record Relief(double used, double avoided, double futureCapital, long futureUnits,
                          double futurePayrollReturned, double financing, double running) { }

    private record Financing(double monthlyCoupon, double issueCost, int months, double proceeds) { }

    private static Financing financing(Game g, double gap) {
        if (!(gap > 0)) return new Financing(0, 0, 0, 0);
        DebtQuote q = AutoBuilder.bondQuote(g, gap, g.getAutoBuilder().getCap());
        if (q == null || !(q.cashReceived() > 0)) {
            double rate = Math.max(0, g.getDebtManager().quoteRate(0, Game.BUILD_BOND_YEARS * 12)) / 12;
            return new Financing(gap * rate, 0, Game.BUILD_BOND_YEARS * 12, gap);
        }
        int months = q.auction() == null ? q.duration() * 12 : q.auction().ask().months();
        double scale = Math.max(1, gap / q.cashReceived());
        return new Financing(q.monthlyInterest() * scale, (q.faceValue() - q.cashReceived()) * scale,
                months, q.cashReceived() * scale);
    }

    /** Whole parcels retain their unused ground, and the foreign vault pays only once across the sequence. */
    private static final class GroundPlan {
        private final Game game;
        private final java.util.Set<Integer> bought = new java.util.LinkedHashSet<>();
        private final LandManager.Use use;
        private double owned, slope, forest, allocated, works, runs;
        private double free, paid;

        GroundPlan(Game game, BuildingsTemplate template, double available) {
            this.game = game;
            use = Game.groundUse(template);
            LandManager land = game.getLandManager();
            owned = land.getLinkedOwnedSqFt();
            slope = land.getSlopeSqFt() - land.getLandmasses().unlinkedReliefSqFt(CityLand.RELIEF_STEEP)
                    - land.getLandmasses().unlinkedReliefSqFt(CityLand.RELIEF_VERY_STEEP);
            forest = land.getLinkedForestSqFt();
            allocated = land.getLinkedAllocatedSqFt();
            works = land.getWorksSqFt();
            runs = land.getRunsSqFt();
            free = BuildAdvice.availableGround(game, template, available);
        }

        /** The office's class and zone constraints on this projected pool, before reservations. */
        private double room() {
            Zoning zoning = game.getLandManager().getZoning();
            double unbuilt = Math.max(0, owned - allocated - zoning.keptShare() * forest);
            double held = 0;
            for (Zoning.Zone zone : zoning.zones())
                held += Math.max(0, zone.targetSqFt(owned) - zone.builtSqFt());
            double anyone = Math.max(0, unbuilt - held);
            if (use == LandManager.Use.WORKS) return anyone;
            double runSlope = owned > 0 ? Math.min(runs * slope / owned, slope) : 0;
            if (use == LandManager.Use.BUILDING)
                return Math.max(0, anyone - Math.max(0, slope - runSlope - works));
            double buildableShare = owned > 0 ? (owned - slope) / owned : 0;
            double runRoom = Math.max(0, owned - allocated);
            if (buildableShare > 0)
                runRoom = Math.min(runRoom, (owned - slope - (allocated - works - runs)) / buildableShare - runs);
            return Math.max(0, Math.min(anyone, runRoom));
        }

        double take(double area) {
            double cash = 0, estimated = 0;
            while (area > free) {
                double lack = area - free;
                AutoBuilder.Ground ground = AutoBuilder.groundFor(game, lack, bought);
                if (ground == null) {
                    // No offered parcel can be bought now. Future unavailable ground uses the office's estimate.
                    cash += lack * game.getLandManager().getOfficePricePerSqFt();
                    estimated += lack;
                    free = area;
                } else {
                    double before = room();
                    for (LandParcel parcel : ground.offers()) {
                        bought.add(parcel.getId());
                        double dry = parcel.getSizeSqFt() - LandManager.sqFt(parcel.getUnlinkedDryKm2());
                        double building = LandManager.sqFt(parcel.getReliefKm2(CityLand.RELIEF_FLAT)
                                + parcel.getReliefKm2(CityLand.RELIEF_FOOTHILL) - parcel.getUnlinkedBuildableKm2());
                        owned += dry;
                        slope += Math.max(0, dry - building);
                        forest += LandManager.sqFt(parcel.getKm2(CityLand.FOREST) - parcel.getUnlinkedForestKm2());
                    }
                    free += room() - before;
                    java.util.List<Integer> ids = new java.util.ArrayList<>(bought);
                    double total = game.isLandPaidFromVault() ? game.landTopUpLocal(ids) : game.landPriceLocal(ids);
                    cash += total - paid;
                    paid = total;
                }
            }
            free -= area;
            // Office-priced unavailable ground has no parcel in this pool and leaves no reusable remainder.
            allocated += area - estimated;
            if (use == LandManager.Use.WORKS) works += area - estimated;
            if (use == LandManager.Use.RUN) runs += area - estimated;
            return cash;
        }
    }

    private static double annuity(double monthlyRate, double months) {
        if (!(months > 0)) return 0;
        return Math.abs(monthlyRate) > 1e-12 ? (1 - Math.pow(1 + monthlyRate, -months)) / monthlyRate : months;
    }

    /** Power at monthly resolution and other services at yearly midpoints, with the same real rate and long city trend. */
    public static double avoided(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site,
                                 Map<BuildingsTemplate, Long> order, double lead) {
        return relief(g, m, site, order, lead, null).avoided();
    }

    /** Compare every plan to the same date, LIFE_MONTHS from now. Demand is physical and the reserve cannot create lost output. */
    private static Relief relief(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> site,
                                 Map<BuildingsTemplate, Long> order, double lead, Maintenance maintenance) {
        Map<Sector, double[]> traffic = traffic(g, m);
        double rate = Math.max(0, BuildAdvice.lifeRate(g)) / 12, result = 0, used = 0, weights = 0;
        boolean power = m.kind() == BuildAdvice.Kind.POWER;
        Map<BuildingsTemplate, PendingWork> schedule = power ? completionSchedule(g, site) : Map.of();
        // The works on site and their draws: held while a scope is open (AP1), else built afresh as before.
        Loads held = power ? held(g) : null;
        Map<BuildingsTemplate, PendingWork> loads = held != null ? held.schedule() : power ? loadSchedule(g) : Map.of();
        Map<BuildingsTemplate, Double> draws = held != null ? held.draws() : null;
        double powerPotential = 0;
        if (power) for (Sector sector : g.getSectors().all()) {
            Sector.Statement book = sector.statement();
            double valueAdded = Math.max(0, book.revenue - book.inputs - book.electricity - book.water);
            powerPotential += sector.perPointOfGrid(valueAdded);   // the steam share runs without the grid (R1d)
        }
        double horizon = BuildAdvice.LIFE_MONTHS;
        double futureCapital = 0, futurePayrollReturned = 0, financingCost = 0, runningCost = 0;
        long futureUnits = 0;
        long returnedFrom = Long.MIN_VALUE, returnedTo = Long.MIN_VALUE;
        double futurePayrollPerMonth = 0;
        double futureLead = 0, initialFootprint = 0, cashForLater = 0;
        double expectedInflation = Math.max(-.99, g.getBusinessInvestment().getExpectedInflation());
        double couponDiscount = (1 + rate) * (1 + expectedInflation / 12) - 1;
        Map<Double, Financing> creditQuotes = new java.util.HashMap<>();
        // AP7: the measure's warranted() read once for this valuation, which changes nothing in the city (BuildAdvice.Warrant).
        BuildAdvice.Warrant warrant = maintenance != null ? new BuildAdvice.Warrant(g, m) : null;
        if (maintenance != null) {
            double cash = g.getAutoBuilder().spendableForMeasure(g, m) - (g.getCash() - maintenance.cashLeft());
            double gap = Math.max(0, maintenance.initialCashCost() - cash);
            Financing funding = creditQuotes.computeIfAbsent(gap, amount -> financing(g, amount));
            cashForLater = Math.max(0, cash + funding.proceeds() - maintenance.initialCashCost());
            financingCost = funding.issueCost() + funding.monthlyCoupon()
                    * annuity(couponDiscount, Math.min(horizon, funding.months()));
            futureLead = g.quoteBuild(maintenance.template(), 1).months;
            if (!Double.isFinite(futureLead)) futureLead = 0;
            for (Map.Entry<BuildingsTemplate, Long> e : order.entrySet())
                initialFootprint += e.getValue() * (double) e.getKey().getLandSqFt();
        }
        Map<BuildingsTemplate, Long> previousReady = null, previousWith = null;
        double[] powerBefore = null, powerAfter = null;
        double basePowerDemand = g.getServicesManager().getUtilitiesHandler().getPlannedConsumption();
        int interval = power ? 1 : 12;
        double operatingMonths = Math.max(0, horizon - lead);
        for (int start = 0; start < operatingMonths; start += interval) {
            double duration = Math.min(interval, operatingMonths - start);
            double months = lead + start + duration / 2;
            BuildAdvice.Ahead at = new BuildAdvice.Ahead(months, BuildAdvice.lifeTrend(g, months), 0);
            Map<BuildingsTemplate, Long> ready = power ? completedAt(g, schedule, months) : site;
            Map<BuildingsTemplate, Long> with = BuildAdvice.plus(ready, order);
            if (maintenance != null) {
                BuildingsTemplate t = maintenance.template();
                with = BuildAdvice.plus(with, Map.of(t, futureUnits));
                BuildAdvice.Ahead target = new BuildAdvice.Ahead(months, at.k(), g.getAutoBuilder().getSlack());
                if (!BuildAdvice.maintained(g, m, with, target, warrant)) {
                    long most = t.isHydro() ? Math.max(0, g.hydroSlotsFree(t) - maintenance.count() - futureUnits)
                            : BuildAdvice.MOST;
                    long[] extra = BuildAdvice.count(g, m, with, Map.of(t, 1L), target, most, true, warrant);
                    if (extra[0] > 0) {
                        double cashCost = g.quoteBuild(t, extra[0]).total;
                        double area = t.getLandSqFt() * (double) extra[0];
                        double landLeft = Math.max(0, maintenance.landLeft() - initialFootprint
                                - futureUnits * (double) t.getLandSqFt());
                        double land = BuildAdvice.landValue(g, t, area, landLeft);
                        double paidAt = Math.max(0, months - futureLead);
                        double discount = Math.pow(1 + rate, -paidAt);
                        futureCapital += (cashCost + land) * discount;
                        double cashNeeded = cashCost + maintenance.ground().take(g.landNeededFor(t, extra[0]));
                        double financed = Math.max(0, cashNeeded - cashForLater);
                        Financing funding = creditQuotes.computeIfAbsent(financed, amount -> financing(g, amount));
                        cashForLater = Math.max(0, cashForLater + funding.proceeds() - cashNeeded);
                        financingCost += (funding.issueCost() + funding.monthlyCoupon()
                                * annuity(couponDiscount, Math.min(horizon - paidAt, funding.months()))) * discount;
                        futureUnits += extra[0];
                        with = BuildAdvice.plus(with, Map.of(t, extra[0]));
                    }
                }
            }
            double weight = annuity(rate, duration) * Math.pow(1 + rate, -(lead + start));
            if (maintenance != null) {
                runningCost += weight * BuildAdvice.runningChange(g, ready, with, at);
                if (maintenance.unit() != null && futureUnits > 0) {
                    long from = ready.getOrDefault(maintenance.template(), 0L) + maintenance.count();
                    long to = from + futureUnits;
                    if (from != returnedFrom || to != returnedTo) {
                        long[] crew = StackCrew.staged(g, maintenance.unit(), from, to);
                        futurePayrollPerMonth = payrollReturned(g, crew);
                        returnedFrom = from;
                        returnedTo = to;
                    }
                    futurePayrollReturned += weight * futurePayrollPerMonth;
                }
            }
            double[] before, after;
            if (power) {
                // Reuse the physical components until a pending or planned unit changes them.
                if (!ready.equals(previousReady) || !with.equals(previousWith)) {
                    powerBefore = BuildAdvice.supplyDemand(g, m, ready, BuildAdvice.NOW);
                    powerAfter = BuildAdvice.supplyDemand(g, m, with, BuildAdvice.NOW);
                    previousReady = ready;
                    previousWith = with;
                }
                double demand = basePowerDemand * at.scale() + pendingPowerLoad(g, loads, draws, months);
                before = new double[] {powerBefore[0], demand + (powerBefore[1] - basePowerDemand)};
                after = new double[] {powerAfter[0], demand + (powerAfter[1] - basePowerDemand)};
                result += weight * powerPotential * Math.max(0, cover(after) - cover(before));
            } else {
                before = BuildAdvice.supplyDemand(g, m, ready, at);
                after = BuildAdvice.supplyDemand(g, m, with, at);
                result += weight * outputRestored(g, m, ready, with, at, traffic);
            }
            used += weight * Math.max(0, Math.max(0, before[1] - before[0]) - Math.max(0, after[1] - after[0]));
            weights += weight;
        }
        return new Relief(weights > 0 ? used / weights : 0, Math.max(0, result), futureCapital,
                futureUnits, futurePayrollReturned, financingCost, runningCost);
    }

    private static double payrollReturned(Game game, long[] crew) {
        PopulationManager people = game.getPopulationManager();
        double[] wages = people.getWagesPerType(), fill = people.getJobFillRate();
        TaxPolicy tax = game.getEconomyManager().getTaxPolicy();
        double returned = 0;
        for (JobType job : JobType.values()) {
            int i = job.ordinal();
            returned += crew[i] * wages[i] * fill[i] * tax.payslipShare(WageBand.of(job));
        }
        return returned;
    }

    /** Electrical draw of already ordered non-power works that their present queue opens by this date. */
    public static double pendingPowerLoad(Game g, double months) {
        if (!(months > 0)) return 0;
        Loads held = held(g);
        return held != null ? pendingPowerLoad(g, held.schedule(), held.draws(), months)
                : pendingPowerLoad(g, loadSchedule(g), null, months);
    }

    private static Map<BuildingsTemplate, Long> pendingLoads(Game g) {
        return pendingLoads(g, null);
    }

    /** ...each one's new unit's draw put in `draws` as it is read, when given (the held scope's, AP1). */
    private static Map<BuildingsTemplate, Long> pendingLoads(Game g, Map<BuildingsTemplate, Double> draws) {
        Map<BuildingsTemplate, Long> loads = new LinkedHashMap<>();
        for (BuildingsStacks stack : g.getBuildingManager().getStacksUnderConstruction()) {
            BuildingsTemplate t = stack.getBuilding();
            if (t.getCategory() == BuildingType.ELECTRICITY) continue;
            int draw = NewUnit.of(g, t, 1).getElectricityConsumption();
            if (draw > 0) {
                loads.put(t, stack.getUnderConstruction());
                if (draws != null) draws.put(t, (double) draw);
            }
        }
        return loads;
    }

    /**
     * The draw ahead on a schedule: each template's new unit's draw from `draws` when held (AP1), else read afresh, a home's at the
     * year's draw in the month the forecast reads (NewUnit.drawScaleIn(), PW8), the draw it is billed once it stands.
     */
    private static double pendingPowerLoad(Game g, Map<BuildingsTemplate, PendingWork> schedule,
                                           Map<BuildingsTemplate, Double> draws, double months) {
        double load = 0;
        for (Map.Entry<BuildingsTemplate, Long> e : completedAt(g, schedule, months).entrySet())
            load += e.getValue() * (draws != null ? draws.get(e.getKey())
                    : (double) NewUnit.of(g, e.getKey(), Math.max(1, e.getValue())).getElectricityConsumption()) * NewUnit.drawScaleIn(g, e.getKey(), months);
        return load;
    }

    /* ----- HELD FOR ONE PASS (AP1, 2026-11-20) -----
       Jerus's slot 10 (m1204, 421,561 people, 57 stacks on site) took 7.5-17 s a month against 1x's 5 s: the
       auto-builder's search asked pendingPowerLoad() about 1,100 times a month, and each built the site's whole
       completion schedule (siteUnitMonths() for every stack, its builders-first staffing included) and every
       template's new-unit draw afresh, for a site nothing in the pass had changed. A scope (hold()) holds the
       schedule and the draws while it is open, on its own thread and for its own city; AutoBuilder.pass() opens it
       around its loop and the Build screen's Overview around its draw. What is held is keyed on the site's stamp
       (BuildingManager.siteStamp(), with the month and the output on site), read at every call, so an order, a
       cancel, a rush or a priority, by whatever path, is read afresh at the next call; the same order and products,
       so the figure is the bare one to the bit (NewUnitCheck 13). Closed, every call computes as before. ----- */

    /** One open scope: the city it is for, how deep it is opened, the stamp its loads were built at, and the loads. */
    public static final class Scope implements AutoCloseable {
        private final Game game;
        private int depth = 1;
        private java.util.List<Object> stamp;
        private Loads loads;
        /** Schedules built while it was open (NewUnitCheck 13: one with no change on site). */
        long built;
        /** The labour figures held while it is open (AP5): the vacancies with every input they were read from, and the stacks' posts. */
        long[] vacancy, vacancyAt;
        BuildingManager.HeldPosts posts;
        /** Vacancies and posts read afresh while it was open (LabourCheck's and AutoBuildCheck's counts, never a time). */
        long vacanciesRead, postsRead;

        private Scope(Game game) { this.game = game; }

        /** Closes the outermost valuation scope: its loads and labour readings are no longer used. */
        @Override public void close() {
            if (--depth == 0 && HELD.get() == this) HELD.remove();
        }
    }

    /** The schedule of the non-power works on site and each one's new unit's draw, built together. */
    private record Loads(Map<BuildingsTemplate, PendingWork> schedule, Map<BuildingsTemplate, Double> draws) { }

    private static final ThreadLocal<Scope> HELD = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> BARE = new ThreadLocal<>();

    /** A harness's bare reading also bypasses sector groupings held outside a pass (AP6). */
    static boolean bareReading() { return Boolean.TRUE.equals(BARE.get()); }

    /** Every schedule of the works on site built, held or bare: NewUnitCheck 13's count, never a time. */
    static final java.util.concurrent.atomic.AtomicLong SCHEDULES = new java.util.concurrent.atomic.AtomicLong();

    /**
     * Opens a scope for this city on this thread, closed by try-with-resources. A scope already open on the thread is
     * opened deeper and stays the one (a scope for another city then holds nothing for this one).
     */
    public static Scope hold(Game g) {
        Scope open = HELD.get();
        if (open != null) {
            open.depth++;
            return open;
        }
        Scope s = new Scope(g);
        HELD.set(s);
        return s;
    }

    /** The open scope on this thread, for tests; null when none is. */
    static Scope open() { return HELD.get(); }

    /* ----- THE LABOUR FIGURES HELD FOR ONE PASS (AP5, 2026-11-26) -----
       Jerus's slot 9 (m4866, 21.9 million people, 112 stacks) ran 3.8-6.2 months a second at 50x against 10: the pass was
       47% of the FX thread, and each candidate's valuation asked again for the vacancies (PopulationManager.getJobVacancy(),
       a fill of the bands), the posts (BuildingManager.getTotalJobs(), a map of the sectors' posts a job type) and a
       sector's buildings (BuildingManager.totalBySector(), a walk of the stacks), none of which the pass changes until it
       builds. The scope holds them for its city, each with what it was read at: the vacancies with every number their
       fill reads (PopulationManager.vacancyInputs()), so a change to the people by any path, an escaped array's included,
       reads afresh; the posts with BuildingManager's count of the stacks' edits, raised after every change to a stack's
       buildings, a building's posts or the list of stacks, and so after every order the pass places. The same sums in the
       same order: every figure is the bare one to the bit (LabourCheck, AutoBuildCheck). Closed, nothing is held. ----- */

    /** The scope open on this thread for the city these people are, or null (AP5). */
    static Scope heldFor(PopulationManager people) {
        Scope s = HELD.get();
        return s != null && s.game.getPopulationManager() == people ? s : null;
    }

    /** The scope open on this thread for the city these buildings are, or null (AP5). */
    static Scope heldFor(BuildingManager buildings) {
        Scope s = HELD.get();
        return s != null && s.game.getBuildingManager() == buildings ? s : null;
    }

    /**
     * Set by a harness (AP5): every held labour figure is also read afresh and compared to the bit, and LABOUR_DIFFERED
     * counts those that were not the same. Off in play; never set outside a check.
     */
    static boolean labourChecked;
    /** Held labour figures read and compared while labourChecked was set, and those that differed from the bare figure. */
    static final java.util.concurrent.atomic.AtomicLong LABOUR_COMPARED = new java.util.concurrent.atomic.AtomicLong(),
            LABOUR_DIFFERED = new java.util.concurrent.atomic.AtomicLong();

    /** A held figure against the bare one, when a harness has asked (labourChecked); returns the held one. */
    static long[] compared(long[] held, java.util.function.Supplier<long[]> bare) {
        if (labourChecked) {
            LABOUR_COMPARED.incrementAndGet();
            if (!java.util.Arrays.equals(held, bareWhile(bare))) LABOUR_DIFFERED.incrementAndGet();
        }
        return held;
    }

    /** ...one long. */
    static long compared(long held, java.util.function.LongSupplier bare) {
        if (labourChecked) {
            LABOUR_COMPARED.incrementAndGet();
            if (held != bareWhile(() -> bare.getAsLong())) LABOUR_DIFFERED.incrementAndGet();
        }
        return held;
    }

    /** ...one double, to the bit. */
    static double compared(double held, java.util.function.DoubleSupplier bare) {
        if (labourChecked) {
            LABOUR_COMPARED.incrementAndGet();
            if (Double.doubleToRawLongBits(held) != Double.doubleToRawLongBits(bareWhile(() -> bare.getAsDouble())))
                LABOUR_DIFFERED.incrementAndGet();
        }
        return held;
    }

    /** An original walk without held figures or groups (AP5/AP6); restores the scope and bare mode even on failure. */
    static <T> T bareWhile(java.util.function.Supplier<T> reading) {
        Scope open = HELD.get();
        boolean wasBare = bareReading();
        HELD.remove();
        BARE.set(true);
        try {
            return reading.get();
        } finally {
            if (open == null) HELD.remove(); else HELD.set(open);
            if (wasBare) BARE.set(true); else BARE.remove();
        }
    }

    /* ----- THE QUOTES HELD FOR ONE READING (AP10, 2026-12-01) -----
       Jerus's Ersia (slot 3, m1234, 750,492 people): the pass was 40% of the month, 60 to 70% in a month that opened a
       new bond line, and over half of it was relief()'s credit, 200 to 370 bonds quoted a month, each solving its face
       through one or two whole auctions. Every auction read again what the pass had not changed (the bidders: each
       household's spare, each piece of paper valued on the curve, each loan in the bank's book), and the funding lot is
       coarse: 450 to 800 auctions a month were of 14 to 75 different faces, before 1 to 3 different sets of bidders. The
       orders' quotes were the same: 550 a month, of 140 different orders. In the test player's city (600,000 people at
       month 1204, a pass 46% of its month and nothing borrowed) it was the power reading: the builders' output found
       again for every load on site, and the standing wind and sun for every count.
       One reading of the advice (BuildAdvice.suggestFor()) changes nothing in the city (NewUnit.heldWhile(), Warrant), so
       in it the bidders are read once, an auction is run once for what it offers, an order priced once and such a figure
       found once; the same values, so all that is drawn from them is the bare one to the bit (HeldQuotesCheck). It ends with the reading and
       nothing is held past it: an order, a sale or a purchase of ground, by whatever path, comes between two readings. ----- */

    /** What an auction in one reading is told apart by: all else it reads is the city, which the reading does not change. */
    private record AuctionKey(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, int firstCallAhead) { }

    /** What the bidders in one reading are told apart by: the months, and the face where they read it (a bank with no equity yet). */
    private record BiddersKey(int months, double face) { }

    /** What an order's quote in one reading is told apart by. */
    private record OrderKey(BuildingsTemplate template, long count) { }

    /** The figures of the whole city that every candidate of a reading asks for (from LIFE_SHARE on, THE DEAREST READS', AP12). */
    enum Figure { OUTPUT_AT_EVERY_POST, STANDING_VARIABLE_KW, LIFE_SHARE, BASE_PRICE_PER_POINT, JOB_FILL, WORKS_ON_SITE, STANDING_PLANTS, STANDING_PAVINGS }

    /** One reading's quotes, of one city and on one thread. */
    static final class Reading {
        private final Game game;
        private final Map<AuctionKey, Auction.Result> auctions = new java.util.HashMap<>();
        private final Map<BiddersKey, Auction.Bidders> bidders = new java.util.HashMap<>();
        private final Map<OrderKey, Game.BuildQuote> orders = new java.util.HashMap<>();
        private final Map<Figure, Double> figures = new java.util.EnumMap<>(Figure.class);
        private final Map<Figure, Object> reads = new java.util.EnumMap<>(Figure.class);
        private final Map<Double, Double> firm = new java.util.HashMap<>();
        private final Map<Object, BuildAdvice.Running> running = new java.util.IdentityHashMap<>();

        private Reading(Game game) { this.game = game; }

        /** The auction of this paper: the one this reading ran, or `bare` run now and held. */
        Auction.Result auction(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, int firstCallAhead,
                               java.util.function.Supplier<Auction.Result> bare) {
            return once(auctions, new AuctionKey(kind, months, face, lineCoupon, cap, firstCallAhead), bare);
        }

        /** The bidders for paper of these months: the ones this reading read, or `bare` read now and held. */
        Auction.Bidders bidders(int months, double face, java.util.function.Supplier<Auction.Bidders> bare) {
            return once(bidders, new BiddersKey(months, face), bare);
        }

        /**
         * The quote of an order: the one this reading priced, or `bare` priced now and held; `bare` alone inside a pricing
         * that reads every template as it stands, whose fitout is not the order's.
         */
        Game.BuildQuote order(BuildingsTemplate t, long count, java.util.function.Supplier<Game.BuildQuote> bare) {
            return NewUnit.resolving() || LicenceFees.pricing() ? bare.get() : once(orders, new OrderKey(t, count), bare);
        }

        /** A figure of the whole city: the one this reading found, or `bare` found now and held. */
        double figure(Figure what, java.util.function.DoubleSupplier bare) {
            return once(figures, what, bare::getAsDouble);
        }

        /* ----- THE DEAREST READS (AP12, 2026-12-01) -----
           The test player's city at month 1204 (601,930 people) still spent a third of its month in three reads of the advice:
           what a measure has and needs (BuildAdvice.supplyDemand(), 14.5%: 13,000 asked a month, each walking every stack for
           the power plants and the site for its stamp), the change in a plan's running cost (runningChange(), 9%: the gravel
           roads found among every template and stack, and a building's bill priced afresh, at each month of a plan's life) and
           the job fill rate (4.5%: its inputs read again at each). The parts of them that are the city's alone are found once
           in a reading and their sums run on from there in the same order, so each is the bare one to the bit. ----- */

        /** The job fill rates: the ones this reading found, or `bare` found now and held. The caller's copy is its own. */
        double[] jobFill(java.util.function.Supplier<double[]> bare) {
            return read(Figure.JOB_FILL, bare).clone();
        }

        /** What stands of one kind in the city (the plants, the gravel roads), in its own order: found now by `bare` and held. */
        <T> T read(Figure what, java.util.function.Supplier<T> bare) {
            @SuppressWarnings("unchecked") Map<Figure, T> held = (Map<Figure, T>) (Map<Figure, ?>) reads;
            return once(held, what, bare);
        }

        /** The standing plants' firm supply, kW, with this share of the city's energy from the variable rows (BuildAdvice.credit()). */
        double firm(double share, java.util.function.DoubleSupplier bare) {
            return once(firm, share, bare::getAsDouble);
        }

        /** What one building costs to run before the traffic's wear: told apart by its own unit where it carries a recipe of its own, else by its template. */
        BuildAdvice.Running running(NewUnit u, java.util.function.Supplier<BuildAdvice.Running> bare) {
            return once(running, u.proposed() ? u : u.template(), bare);
        }

        private static <K, V> V once(Map<K, V> held, K key, java.util.function.Supplier<V> bare) {
            V value = held.get(key);
            if (value == null) {
                QUOTES_READ.incrementAndGet();
                held.put(key, value = bare.get());
            } else {
                java.util.function.BiPredicate<Object, Object> same = sameForTest;
                if (same != null) {
                    QUOTES_COMPARED.incrementAndGet();
                    if (!same.test(value, bareWhile(bare))) QUOTES_DIFFERED.incrementAndGet();
                }
            }
            return value;
        }
    }

    private static final ThreadLocal<Reading> READING = new ThreadLocal<>();

    /** Set by a harness (AP10): every quote handed back held is also read afresh and given to it with the held one. Null in play. */
    static java.util.function.BiPredicate<Object, Object> sameForTest;
    /** Auctions, bidders, orders and figures read in readings (not those handed back held); those compared while sameForTest was set, and those that differed. */
    static final java.util.concurrent.atomic.AtomicLong QUOTES_READ = new java.util.concurrent.atomic.AtomicLong(),
            QUOTES_COMPARED = new java.util.concurrent.atomic.AtomicLong(), QUOTES_DIFFERED = new java.util.concurrent.atomic.AtomicLong();

    /**
     * Runs a reading of the city that changes nothing in it (BuildAdvice.suggestFor()) with its quotes held to its end. A
     * reading inside another of the same city holds into the outer one; another city's holds its own.
     */
    static <T> T quotesHeldWhile(Game g, java.util.function.Supplier<T> reading) {
        Reading outer = READING.get();
        if (g == null || outer != null && outer.game == g) return reading.get();
        READING.set(new Reading(g));
        try {
            return reading.get();
        } finally {
            if (outer == null) READING.remove(); else READING.set(outer);
        }
    }

    /** The reading of this city under way on this thread (quotesHeldWhile()); null outside one and in a bare reading. */
    static Reading readingOf(Game g) {
        Reading open = READING.get();
        return open != null && open.game == g && !bareReading() ? open : null;
    }

    /** The reading under way on this thread for the city these buildings are, or null (AP12). */
    static Reading readingOf(BuildingManager buildings) {
        Reading open = READING.get();
        return open != null && open.game.getBuildingManager() == buildings && !bareReading() ? open : null;
    }

    /** ...for the city these people are. */
    static Reading readingOf(PopulationManager people) {
        Reading open = READING.get();
        return open != null && open.game.getPopulationManager() == people && !bareReading() ? open : null;
    }

    /**
     * The held loads for this city: the reading's under way, which reads the stamp once (AP12), or the open scope's, rebuilt
     * when the site's stamp has moved; null when neither is open, or inside a pricing that reads every template as it stands
     * (NewUnit.of() reads the template there, not the new unit).
     */
    private static Loads held(Game g) {
        if (NewUnit.resolving() || LicenceFees.pricing()) return null;
        Reading r = readingOf(g);
        return r == null ? scoped(g) : r.read(Figure.WORKS_ON_SITE, () -> {
            Loads open = scoped(g);
            return open != null ? open : loadsNow(g);
        });
    }

    /** The open scope's loads for this city, rebuilt when the site's stamp has moved; null when no scope for it is open. */
    private static Loads scoped(Game g) {
        Scope s = HELD.get();
        if (s == null || s.game != g) return null;
        java.util.List<Object> stamp = g.getBuildingManager().siteStamp();
        stamp.add(g.getMonth());
        stamp.add(g.getBuildingOutputAtEveryPost());
        if (s.loads == null || !stamp.equals(s.stamp)) {
            s.built++;
            s.loads = loadsNow(g);
            s.stamp = stamp;
        }
        return s.loads;
    }

    /** The schedule of the non-power works on site and their draws, built now. */
    private static Loads loadsNow(Game g) {
        Map<BuildingsTemplate, Double> draws = new java.util.HashMap<>();
        Map<BuildingsTemplate, PendingWork> schedule = completionSchedule(g, pendingLoads(g, draws));
        SCHEDULES.incrementAndGet();
        return new Loads(schedule, draws);
    }

    /** The schedule of the non-power works on site, as it stands: built afresh, outside a scope. */
    private static Map<BuildingsTemplate, PendingWork> loadSchedule(Game g) {
        SCHEDULES.incrementAndGet();
        return completionSchedule(g, pendingLoads(g));
    }

    private record PendingWork(long units, double first, double interval, boolean nonlinear) { }

    /** The same queue-aware unit quotes the automatic completion deadline reads. */
    private static Map<BuildingsTemplate, PendingWork> completionSchedule(Game g,
            Map<BuildingsTemplate, Long> site) {
        Map<BuildingsTemplate, PendingWork> schedule = new LinkedHashMap<>();
        BuildingManager bm = g.getBuildingManager();
        double output = g.getBuildingOutputAtEveryPost();
        for (Map.Entry<BuildingsTemplate, Long> e : site.entrySet()) {
            BuildingsTemplate t = e.getKey();
            double first = bm.siteUnitMonths(t, 1, output);
            double second = e.getValue() > 1 ? bm.siteUnitMonths(t, 2, output) : first;
            schedule.put(t, new PendingWork(e.getValue(), first, second - first,
                    bm.getControl().isRushed(ConstructionControl.keyOf(t)) || t.buildMonths() > 0));
        }
        return schedule;
    }

    /** The units of a site its queue opens by `months` from now (PW3, PW1-P's second gap: the power planner's reserve test counts a plant from its opening, not from its order). */
    public static Map<BuildingsTemplate, Long> openBy(Game g, Map<BuildingsTemplate, Long> site, double months) {
        if (site.isEmpty()) return site;
        return completedAt(g, completionSchedule(g, site), Double.isFinite(months) ? Math.max(0, months) : 0);
    }

    /**
     * ...with one more order on the same crews (PW9-G): the units of a site its queue opens by `months` from now once `count`
     * of `additional`, `points` of work, shares the builders (BuildingManager.siteUnitMonthsAfter()); with none (count 0), the
     * queue as it stands. The wires a plant is matched to are read so, since the plant's own points slow them (PowerWiresCheck 3).
     * A rushed site's later units read the same quote, the order on the crews (REV-PW9-G 4: read from the queue as it stood, a
     * unit the plant's points held past the date was counted open by it). A site with part of it handed to the foreign crews
     * opens no unit before their part of it can be built (BuildingManager.abroadUnitFloor(), REV-PW9-G 5), and each of its
     * units is read so, since that floor does not keep the crews' even interval.
     */
    public static Map<BuildingsTemplate, Long> openByAfter(Game g, Map<BuildingsTemplate, Long> site, double months,
                                                           BuildingsTemplate additional, long count, double points) {
        if (site.isEmpty()) return site;
        BuildingManager bm = g.getBuildingManager();
        double output = g.getBuildingOutputAtEveryPost();
        boolean added = additional != null && count > 0;
        java.util.function.ToDoubleBiFunction<BuildingsTemplate, Long> quote = (t, units) -> Math.max(added
                ? bm.siteUnitMonthsAfter(t, units, output, additional, count, points) : bm.siteUnitMonths(t, units, output),
                bm.abroadUnitFloor(t, units));
        Map<BuildingsTemplate, PendingWork> schedule = new LinkedHashMap<>();
        for (Map.Entry<BuildingsTemplate, Long> e : site.entrySet()) {
            BuildingsTemplate t = e.getKey();
            String key = ConstructionControl.keyOf(t);
            double first = quote.applyAsDouble(t, 1L);
            double second = e.getValue() > 1 ? quote.applyAsDouble(t, 2L) : first;
            schedule.put(t, new PendingWork(e.getValue(), first, second - first,
                    bm.getControl().isRushed(key) || bm.getControl().abroadOf(key) != null || t.buildMonths() > 0));
        }
        return completedAt(g, schedule, Double.isFinite(months) ? Math.max(0, months) : 0, quote);
    }

    /** Read-only generation schedule and native monthly planning dates; pending loads retain their existing held reader. */
    static final class PowerDates {
        private final Game game;
        private final Map<BuildingsTemplate, PendingWork> generation;
        PowerDates(Game game, Map<BuildingsTemplate, Long> site) {
            this.game = game;
            generation = completionSchedule(game, site);
        }

        Map<BuildingsTemplate, Long> openBy(double months) {
            return completedAt(game, generation, Double.isFinite(months) ? Math.max(0, months) : 0);
        }

        /** The next native highest-load calendar month at or after this monthly commissioning. */
        int nextPeak(double from) { return WorksValue.nextPeak(game, from); }

        /** Construction runs before dispatch: both generation and new load use the same completed whole month. */
        java.util.SortedSet<Double> frontier(double from) { return WorksValue.frontier(game, from); }
    }

    /** The next native highest-load calendar month at or after a commissioning `from` months on (PowerDates; the wires' law reads the plan's frontier so, PW9-G). */
    static int nextPeak(Game game, double from) {
        int first = (int) Math.ceil(from), best = first;
        double latitude = game.getServicesManager().getUtilitiesHandler().latitude();
        for (int month = first + 1; month < first + 12; month++)
            if (PowerDispatch.season(CityCalendar.monthOfYear(game.getMonth() + month), latitude)
                    > PowerDispatch.season(CityCalendar.monthOfYear(game.getMonth() + best), latitude)) best = month;
        return best;
    }

    /** The whole months from a commissioning `from` months on to its next peak: the power plan's dated requirements (PowerDates). */
    static java.util.SortedSet<Double> frontier(Game game, double from) {
        java.util.SortedSet<Double> dates = new java.util.TreeSet<>();
        int first = (int) Math.ceil(from), peak = nextPeak(game, from);
        for (int month = first; month <= peak; month++) dates.add((double) month);
        return dates;
    }

    /** Quote-completed units at this date. Priority delay precedes the first unit in full. */
    private static Map<BuildingsTemplate, Long> completedAt(Game g,
            Map<BuildingsTemplate, PendingWork> schedule, double months) {
        BuildingManager bm = g.getBuildingManager();
        double output = g.getBuildingOutputAtEveryPost();
        return completedAt(g, schedule, months, (t, units) -> bm.siteUnitMonths(t, units, output));
    }

    /** ...a searched site's units (a rushed one's, or one in part abroad) each opening at `quote`, as openByAfter() reads it. */
    private static Map<BuildingsTemplate, Long> completedAt(Game g, Map<BuildingsTemplate, PendingWork> schedule, double months,
            java.util.function.ToDoubleBiFunction<BuildingsTemplate, Long> quote) {
        Map<BuildingsTemplate, Long> ready = new LinkedHashMap<>();
        for (Map.Entry<BuildingsTemplate, PendingWork> e : schedule.entrySet()) {
            BuildingsTemplate t = e.getKey();
            PendingWork p = e.getValue();
            long finished = 0;
            if (p.units() <= 0) finished = p.units();
            else if (Double.isFinite(p.first()) && months >= p.first()) {
                if (p.units() == 1) finished = 1;
                else if (!p.nonlinear() && p.interval() > 0)
                    finished = (long) Math.min(p.units(), 1 + Math.floor((months - p.first()) / p.interval()));
                else {
                    long lo = 0, hi = p.units() + 1;
                    while (hi - lo > 1) {
                        long mid = lo + (hi - lo) / 2;
                        double at = quote.applyAsDouble(t, mid);
                        if (Double.isFinite(at) && at <= months) lo = mid;
                        else hi = mid;
                    }
                    finished = lo;
                }
            }
            if (finished != 0) ready.put(t, finished);
        }
        return ready;
    }

    static double cover(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> added, BuildAdvice.Ahead at) {
        return cover(BuildAdvice.supplyDemand(g, m, added, at));
    }

    private static double cover(double[] sd) {
        return sd[1] > 0 ? Math.max(0, Math.min(1, sd[0] / sd[1])) : 1;
    }

    private static Map<Sector, double[]> traffic(Game g, BuildAdvice.Measure m) {
        Map<Sector, double[]> traffic = new LinkedHashMap<>();
        if (BuildAdvice.roadKind(m) || m.kind() == BuildAdvice.Kind.TRANSIT) for (Sector sector : g.getSectors().all()) {
            double[] mix = new double[Traffic.values().length];
            for (Traffic stream : Traffic.values()) mix[stream.ordinal()] = g.getBuildingManager()
                    .totalBySector(sector.key(), t -> t.loadOf(stream));
            traffic.put(sector, mix);
        }
        return traffic;
    }

    /** The current monthly output loss that a fully serving available work could relieve. */
    static double shortageLoss(Game g, BuildAdvice.Measure m) {
        double loss = 0;
        Map<Sector, double[]> traffic = traffic(g, m);
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (!m.serves(t) || !(BuildAdvice.built(g, m, t) > 0)) continue;
            long[] n = BuildAdvice.count(g, m, Map.of(), Map.of(t, 1L), BuildAdvice.NOW, BuildAdvice.MOST, true);
            if (n[0] > 0)
                loss = Math.max(loss, outputRestored(g, m, Map.of(), Map.of(t, n[0]), BuildAdvice.NOW, traffic));
        }
        return loss;
    }

    /** Only effects that the simulation actually charges: utility rationing, traffic and absence. */
    static double outputRestored(Game g, BuildAdvice.Measure m, Map<BuildingsTemplate, Long> before,
                                 Map<BuildingsTemplate, Long> after, BuildAdvice.Ahead at, Map<Sector, double[]> traffic) {
        double pre = cover(g, m, before, at), post = cover(g, m, after, at);
        InfrastructureManager r0 = null, r1 = null;
        if (BuildAdvice.roadKind(m) || m.kind() == BuildAdvice.Kind.TRANSIT) {
            r0 = BuildAdvice.roads(g, before, at.scale());
            r1 = BuildAdvice.roads(g, after, at.scale());
        }
        // Each road's streams read once for every business's mix (AP12).
        InfrastructureManager.Flow f0 = r0 == null ? null : r0.flow(), f1 = r1 == null ? null : r1.flow();
        double result = 0;
        Health health = g.getHealth();
        for (Sector sector : g.getSectors().all()) {
            Sector.Statement book = sector.statement();
            double valueAdded = Math.max(0, book.revenue - book.inputs - book.electricity - book.water);
            double oldFactor, a, b;
            switch (m.kind()) {
                case POWER: case GRID: oldFactor = sector.getEnergyRatio(); a = pre; b = post; break;
                case WATER: oldFactor = sector.getWaterRatio(); a = pre; b = post; break;
                case ROADS: case HIGHWAYS: case TRANSIT: {
                    double[] mix = traffic.get(sector);
                    oldFactor = sector.getRoadRatio(); a = f0.throughputFor(mix); b = f1.throughputFor(mix); break;
                }
                case CARE:
                    if (m.care() != CareType.GENERAL) continue;
                    oldFactor = sector.getHealthRatio();
                    a = health.workRatioAt(pre, health.getUnburiedRate(), health.getInjuryRate());
                    b = health.workRatioAt(post, health.getUnburiedRate(), health.getInjuryRate()); break;
                case POLICE: {
                    oldFactor = sector.getHealthRatio();
                    double pop = g.getCrime().getPopulation();
                    if (!(pop > 0)) continue;
                    double injury0 = g.getCrime().crimesAt(pre) * Crime.VIOLENT_SHARE * Crime.MONTHS_OFF_PER_VIOLENT / pop;
                    double injury1 = g.getCrime().crimesAt(post) * Crime.VIOLENT_SHARE * Crime.MONTHS_OFF_PER_VIOLENT / pop;
                    a = health.workRatioAt(health.getCoverage(), health.getUnburiedRate(), injury0);
                    b = health.workRatioAt(health.getCoverage(), health.getUnburiedRate(), injury1); break;
                }
                case DEATH: {
                    oldFactor = sector.getHealthRatio();
                    double pop = g.getPopulationManager().getPopulation();
                    if (!(pop > 0)) continue;
                    double backlog = g.getHealthcare().getUnburied();
                    double handled = BuildAdvice.supplyDemand(g, m, after, at)[0]
                            - BuildAdvice.supplyDemand(g, m, before, at)[0];
                    double beforeSickness = Math.min(Health.MAX_UNBURIED_SICKNESS, backlog / pop * Health.UNBURIED_WEIGHT);
                    double afterSickness = Math.min(Health.MAX_UNBURIED_SICKNESS,
                            Math.max(0, backlog - handled) / pop * Health.UNBURIED_WEIGHT);
                    a = health.workRatioAt(health.getCoverage(), beforeSickness, health.getInjuryRate());
                    b = health.workRatioAt(health.getCoverage(), afterSickness, health.getInjuryRate()); break;
                }
                default: continue;
            }
            // A zero observed factor gives no defensible book-based potential; no invented output or multiplier.
            if (m.kind() == BuildAdvice.Kind.POWER || m.kind() == BuildAdvice.Kind.GRID) {
                double perPoint = sector.perPointOfGrid(valueAdded);   // steam needs no grid (R1d)
                if (perPoint > 0) result += perPoint * at.k() * Math.max(0, b - a);
            } else if (oldFactor > 0) result += valueAdded / oldFactor * at.k() * Math.max(0, b - a);
        }
        return result;
    }
}
