package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

/**
 * Essential works ordered for their unmet service, including their ground (HW1).
 * WHY. Highways waited behind street sites at the twelve-month cap; schools
 * and police waited for a payback that the service itself must never face.
 * Fixtures cause short highways with and without ground, a street on site,
 * a partial power order from scarce cash, and schools that cannot pay their upkeep.
 * The town is ChildcareCheck.town() at x1 (played 36 months) with a bond and no debt
 * room, town() here; what a section reads off it is set there by hand. Since FS15
 * the premises that sat on the played town's own figures are caused: the highway
 * forecast's traffic scaled between its two edges (mostCovered()), the streets'
 * share set (SERVED_STREETS), spare care by the people scaled to it (scalePeople()),
 * the staff-short plant by the workforce set to half the posts, and (RES3) the school's
 * demand and the growth cap by the people scaled to them (capGrowth()).
 */
public final class EssentialWorksCheck {
    static int fails;
    static final PrintStream out = System.out;
    static final PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());
    static final BuildAdvice.Measure HIGHWAYS = BuildAdvice.Measure.of(BuildAdvice.Kind.HIGHWAYS);

    static void check(String label, boolean ok) {
        out.printf("%s %s%n", label, ok ? "OK" : "FAIL");
        if (!ok) fails++;
    }

    static void quietly(Runnable run) {
        PrintStream before = System.out;
        System.setOut(quiet);
        try { run.run(); } finally { System.setOut(before); }
    }

    static Game town(Path root, String name) {
        ChildcareCheck.quiet = quiet;
        Game g = ChildcareCheck.town(root, name);
        // THE FIXTURE CAUSES IT (PW2): a 1900 city knows the wind farm from E16 (December 1980) since each plant is offered from its year
        // (Jerus's Q2), and these towns weigh wind against coal; so their research found its code at the founding (Research.knownFrom(), R3's lever).
        knowWind(g);
        quietly(() -> g.handleLongBondForCash(2 * AutoBuilder.annualGdp(g),
                Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
        g.getAutoBuilder().setDebtLimit(0, null);
        g.getAutoBuilder().setCashAnyway(true, null);
        return g;
    }

    /** A city's research finds the Wind Farm's code (its since) at month 1, so a 1900 city knows it: the fixture's lever, since PW2 dates every plant. */
    static void knowWind(Game g) {
        g.getResearch().restore(Map.of(), Map.of(), Map.of(), Map.of(g.getBuildingManager().getTemplateByName("Wind Farm").getSinceText(), 1));
    }

    static AutoBuilder.Step step(Game g, BuildAdvice.Measure m) {
        return g.getAutoBuilder().steps().stream().filter(s -> s.measure().equals(m)).findFirst().orElse(null);
    }

    static void highways(Path root, boolean ground) {
        out.println("--- highways from cash " + (ground ? "with free ground" : "buying their ground") + " ---");
        Game g = town(root, "highways-" + ground);
        BuildingsTemplate highway = g.getBuildingManager().getTemplateByName("Elevated Highway");
        InfrastructureManager roads = g.getInfrastructureManager();
        roads.setLoad(BuildAdvice.highwayFlow(g) * 10);
        roads.setThrough(0, LandManager.SQ_FT_PER_KM2 * 100, 0);
        g.setCashForTest(AutoBuilder.reserve(g) + 1_000_000_000 * g.getPriceIndex().getIndex());
        AutoBuilder ab = g.getAutoBuilder();
        double[] sd = BuildAdvice.supplyDemand(g, HIGHWAYS, Map.of());
        check("fixture: highways are under-served, cash can buy one and its ground, debt limit forbids borrowing",
                sd[1] > sd[0] && AutoBuilder.groundFor(g, highway, 1) != null
                        && AutoBuilder.spendable(g) > g.quoteBuild(highway, 1).total && !ab.within(g));
        // A street on site used to make the highway wait too (roads share their onSite map).
        quietly(() -> g.buildStack(g.getBuildingManager().getTemplateByName("Paved Road"), 1, false));
        if (!ground) g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt());
        double owned = g.getLandManager().getOwnedSqFt(), debt = AutoBuilder.debt(g);
        ab.setOn(true, null);
        quietly(() -> ab.pass(g));
        AutoBuilder.Step s = step(g, HIGHWAYS);
        check("the short highway is ordered despite the street on site", s != null && s.ordered() > 0);
        check("its own land is bought where needed, with no new debt",
                s != null && (ground || ab.getLandSpent() > 0 && ab.getLandOffers() > 0
                        && g.getLandManager().getOwnedSqFt() > owned) && AutoBuilder.debt(g) == debt && ab.getBonds() == 0);
    }

    /**
     * Sets the city's power draw so the advice's demand is `share` of its supply (BuildAdvice.supplyDemand(), read at two draws and solved, the
     * works pending in it): served with a margin under 1, short over it. PW1, 2026-11-20: the advice plans power for the calm peak, the draw
     * times PowerDispatch.PLAN_PEAK over the firm supply, so a draw set as a share of the utility's production no longer says served or short.
     */
    static void powerDrawAt(Game g, double share) {
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        double c1 = u.getProduction(), c2 = 2 * c1;
        u.setWattsConsumption(c1);
        double[] one = BuildAdvice.supplyDemand(g, power, Map.of());
        u.setWattsConsumption(c2);
        double[] two = BuildAdvice.supplyDemand(g, power, Map.of());
        double perKw = (two[1] - one[1]) / (c2 - c1);
        u.setWattsConsumption(Math.max(0, c1 + (share * one[0] - one[1]) / perKw));
    }

    /** These cases isolate another essential order; physical wires cover even its longest forecast. */
    static void serveGrid(Game g) {
        serveGrid(g, BuildAdvice.opening(g, BuildAdvice.LIFE_MONTHS, g.getAutoBuilder().getSlack()), "the isolated order's entire forecast");
    }

    /** ...the wires standing for the grid's forecast at `at`, and the builders kept: `forecast` names that date in the fixture's line. */
    static void serveGrid(Game g, BuildAdvice.Ahead at, String forecast) {
        BuildAdvice.Measure grid = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);
        double site = Math.max(1, g.getBuildingOutputAtEveryPost());
        SubstationCheck.wiresFor(g, BuildAdvice.supplyDemand(g, grid, Map.of(), at)[1]);
        // Wires need repairs as well as posts. Preserve the builders this isolated ordering case already had.
        BuildingManager b = g.getBuildingManager();
        for (int n = 0; n < 64 && g.getBuildingOutputAtEveryPost() < site; n++)
            b.addStack(b.getTemplateByName("Construction Depot"), 1, true);
        check("fixture: standing substations carry " + forecast,
                BuildAdvice.maintained(g, grid, Map.of(), at));
        check("fixture: the wired town retains its construction output after the substations' repairs",
                g.getBuildingOutputAtEveryPost() >= site);
    }

    /** Give unrelated essential services their operating capacity before isolating an ahead-of-need order. */
    static boolean serveOtherEssentials(Game g, BuildAdvice.Measure except) {
        BuildingManager bm = g.getBuildingManager();
        for (int pass = 0; pass < 3; pass++) {
            for (BuildAdvice.Measure m : AutoBuilder.remit(g, CityNeeds.measure(g, CityNeeds.PLAIN))) {
                if (m.equals(except) || !AutoBuilder.essential(m)
                        || BuildAdvice.maintained(g, m, Map.of(), BuildAdvice.NOW)) continue;
                for (BuildingsTemplate t : bm.getTemplates()) {
                    if (!m.serves(t) || !(BuildAdvice.unit(g, m, t) > 0) || t.isHydro()) continue;
                    long count = BuildAdvice.count(g, m, Map.of(), Map.of(t, 1L),
                            BuildAdvice.NOW, BuildAdvice.MOST, true)[0];
                    if (count > 0) quietly(() -> g.buildStack(t, count, true));
                    break;
                }
            }
            g.getServicesManager().updateServices();
            g.getServicesManager().updateInfrastructure();
        }
        return AutoBuilder.remit(g, CityNeeds.measure(g, CityNeeds.PLAIN)).stream()
                .filter(m -> !m.equals(except) && AutoBuilder.essential(m))
                .allMatch(m -> BuildAdvice.maintained(g, m, Map.of(), BuildAdvice.NOW));
    }

    /** The town carrying its traffic as it stood times `f`, every stream alike, and streets built past it: the
     *  forecast order has no unrelated unserved street whose construction promise would take precedence. A town with
     *  modes reads its streams, not its total (InfrastructureManager.getEffectiveLoad), so both are scaled. */
    static void carry(Game g, BuildingsTemplate highway, double load, double[] streams, double f) {
        InfrastructureManager roads = g.getInfrastructureManager();
        double[] scaled = streams.clone();
        for (int i = 0; i < scaled.length; i++) scaled[i] *= f;
        roads.setLoad(load * f);
        roads.setBreakdown(scaled);
        roads.setBuiltCapacity(roads.getStreetLoad() * 1.05
                + highway.getCapacity() * 2 - InfrastructureManager.BASE_CAPACITY);
    }

    /** The most of its traffic, as a multiple, at which the town's highways are maintained under `p`, by bisection
     *  (FS15). */
    static double mostCovered(Game g, BuildingsTemplate highway, double load, double[] streams, BuildAdvice.Ahead p) {
        double lo = 0, hi = 1;
        for (carry(g, highway, load, streams, hi); BuildAdvice.maintained(g, HIGHWAYS, Map.of(), p) && hi < 1e12;
                carry(g, highway, load, streams, hi)) hi *= 2;
        for (int i = 0; i < 60; i++) {
            double mid = (lo + hi) / 2;
            carry(g, highway, load, streams, mid);
            if (BuildAdvice.maintained(g, HIGHWAYS, Map.of(), p)) lo = mid; else hi = mid;
        }
        return lo;
    }

    static void anticipateHighway(Path root) {
        out.println("--- a growing highway is ordered before its construction lead consumes the reserve ---");
        Game g = town(root, "highway-ahead");
        AutoBuilder ab = g.getAutoBuilder();
        BuildingsTemplate highway = g.getBuildingManager().getTemplateByName("Elevated Highway");
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + LandManager.SQ_FT_PER_KM2 * 1_000);
        check("fixture: unrelated essential services already have their operating capacity",
                serveOtherEssentials(g, HIGHWAYS));
        // Growing population history and homes for the people it predicts.
        quietly(() -> g.buildStack(g.getBuildingManager().getTemplateByName("House"), 1000, true));
        var history = g.getHistorySave().getPopulation();
        long pop = g.getPopulationManager().getPopulation();
        history.clear();
        for (int i = 0; i <= 12; i++) history.add(Math.round(pop * (.7 + .3 * i / 12)));
        InfrastructureManager roads = g.getInfrastructureManager();
        roads.setThrough(highway.getCapacity() * 2, LandManager.SQ_FT_PER_KM2 * 100, 0);
        g.getBusinessInvestment().restorePopulationHistory(history);
        double lead = g.quoteBuild(highway, 1).months;
        double shortGrowth = BuildAdvice.opening(g, 0, ab.getSlack()).scale();
        double longGrowth = BuildAdvice.opening(g, lead, ab.getSlack()).scale();
        // Find traffic whose six-month reserve is covered, but its construction-lead reserve is short.
        // FS15: the traffic caused from both sides. Until FS15 a load of today's capacity over the two growths' mean was
        // set, but the town has modes and reads its streams, so the load moved nothing and the premise was the played
        // town's own traffic; on HS1's path it no longer fell between. Now the town's traffic, every stream alike, is
        // scaled to the midpoint of the most covered today and the most covered at the opening, each by bisection.
        double load = roads.getLoad();
        double[] streams = new double[Traffic.values().length];
        for (Traffic t : Traffic.values()) streams[t.ordinal()] = roads.getLoad(t);
        double coveredNow = mostCovered(g, highway, load, streams, BuildAdvice.opening(g, 0, ab.getSlack()));
        double coveredAtOpening = mostCovered(g, highway, load, streams, BuildAdvice.opening(g, lead, ab.getSlack()));
        carry(g, highway, load, streams, (coveredNow + coveredAtOpening) / 2);
        out.printf("      the town's traffic covered today to x%.4f, at the opening to x%.4f%n", coveredNow, coveredAtOpening);
        check("fixture: operating streets carry the calibrated highway forecast's traffic",
                BuildAdvice.maintained(g, BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS), Map.of(), BuildAdvice.NOW));
        out.printf("lead %.2f short growth %.3f long growth %.3f sd %s%n", lead, shortGrowth, longGrowth, java.util.Arrays.toString(BuildAdvice.supplyDemand(g, HIGHWAYS, Map.of())));
        boolean current = BuildAdvice.maintained(g, HIGHWAYS, Map.of(), BuildAdvice.opening(g, 0, ab.getSlack()));
        boolean atOpening = BuildAdvice.maintained(g, HIGHWAYS, Map.of(), BuildAdvice.opening(g, lead, ab.getSlack()));
        check("fixture: today's highway and six-month reserve are covered, but demand outgrows them before a new highway opens",
                current && !atOpening && BuildAdvice.warranted(g, HIGHWAYS) && lead > BuildAdvice.HORIZON
                        && Double.isFinite(longGrowth) && longGrowth > shortGrowth);
        BuildAdvice.Suggestion card = BuildAdvice.suggestFor(g, null, HIGHWAYS, g.getCash(),
                g.getLandManager().getAvailableSqFt());
        check("the highway card's projection uses the quoted opening of its entire final order",
                card != null && Math.abs(card.ahead().months()
                        - BuildAdvice.opening(g, g.quoteBuild(card.template(), card.count()).months, ab.getSlack()).months()) < 1e-9);
        ab.setOn(true, null);
        quietly(() -> ab.pass(g));
        AutoBuilder.Step order = step(g, HIGHWAYS);
        out.println("      highway order " + order + ", held " + (card == null ? "none" : ab.heldBackWords(card)));
        check("the card and automatic path both order a highway before the six-month reserve is used",
                card != null && order != null && order.ordered() > 0
                        && order.building().equals(card.template().getName()));
    }

    static void schoolsAndPolice(Path root) {
        out.println("--- schools and police serve people without a payback veto ---");
        Game g = town(root, "schools-police");
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getTeaches() == EducationType.NONE && t.getSafety() != SafetyType.POLICE) continue;
            long n = g.getBuildingManager().getQuantity(t.getId());
            if (n > 0) quietly(() -> g.getBuildingManager().retire(t, n));
        }
        quietly(() -> g.simulateMonths(1));
        g.getCrime().advanceMonth(Crime.Causes.canadaLike(100_000), 100_000, 0, 0, 0,
                g.getPopulationManager().getWagesPerType()[0]);
        g.getEconomyManager().setHealthcare(g.getEconomyManager().getNationalAccounts().getTotalRevenue() * 2, 0);
        g.getEconomyManager().refreshGovernmentAccounts(0, 0, 0, 0);
        g.setCashForTest(1_000_000_000 * g.getPriceIndex().getIndex());
        AutoBuilder ab = g.getAutoBuilder();
        for (BuildAdvice.Measure m : AutoBuilder.remit(g, CityNeeds.measure(g, CityNeeds.PLAIN))) {
            if (m.kind() != BuildAdvice.Kind.SCHOOL && m.kind() != BuildAdvice.Kind.POLICE) continue;
            if (!BuildAdvice.warranted(g, m)) continue;
            BuildAdvice.Suggestion s = BuildAdvice.suggestFor(g, null, m, g.getCash(),
                    g.getLandManager().getAvailableSqFt(), ab.getSlack(), Set.of(), false, true);
            check(m.label() + ": unmet service is essential, never subject to payback", AutoBuilder.essential(m)
                    && s != null && !AutoBuilder.paysBackFirst(m, s.template()));
        }
        ab.setOn(true, null);
        quietly(() -> ab.pass(g));
        for (AutoBuilder.Step s : ab.steps()) {
            if (s.measure().kind() == BuildAdvice.Kind.SCHOOL || s.measure().kind() == BuildAdvice.Kind.POLICE) {
                if (!BuildAdvice.warranted(g, s.measure())) continue;
                check(s.measure().label() + ": ordered without a payback hold", s.ordered() > 0
                        && s.cut() != AutoBuilder.Cut.PAYBACK && s.payback() == null);
            }
        }
    }

    static void lostOutput(Path root) {
        out.println("--- prevented losses use the service the economy actually loses ---");
        Game g = town(root, "prevented-loss");
        g.setCashForTest(1e14);
        /*
         * THE CREWS BUILD THE PLANT WITHIN ITS LIFE (HF1, 2026-12-05), the fixture's own depots: a prevented loss is counted
         * from the month the plant would stand, so one quoted past its life prevents none. With eight depots the plant's
         * 87,000 points waited 217 months on main and 245 on HF1, where the town's builders fill 39.9% of their posts against
         * main's 42.5% (the crews' output at every post 355 against 401; capacity, roads, health and repairs the same): a
         * path's labour, and 10% of margin. Twelve wait 167 months on HF1 and 150 on main.
         */
        quietly(() -> g.buildStack(g.getBuildingManager().getTemplateByName("Construction Depot"), 12, true));
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildingsTemplate coal = g.getBuildingManager().getTemplateByName("Coal Power Plant");
        double wait = g.quoteBuild(coal, 1).months;
        check("fixture: the town's crews would build a coal plant within its life (" + Math.round(wait) + " months of "
                + BuildAdvice.LIFE_MONTHS + ")", wait < BuildAdvice.LIFE_MONTHS);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(u.getProduction() * 2);
        for (Sector sector : g.getSectors().all()) sector.setEnergyRatio(.5);
        double[] sd = BuildAdvice.supplyDemand(g, power, Map.of());
        check("fixture: the grid is rationing and the city's books contain output to restore",
                sd[0] > 0 && sd[1] > sd[0]
                        && g.quoteBuild(coal, 1).months < BuildAdvice.LIFE_MONTHS && g.getSectors().all().stream()
                        .anyMatch(s -> s.statement().revenue > s.statement().inputs));
        WorksValue.Value value = WorksValue.of(g, power, Map.of(), coal, 1, g.getLandManager().getAvailableSqFt());
        check("a plant that relieves rationing prevents a positive output loss", value.avoided() > 0);
        double already = WorksValue.avoided(g, power, Map.of(coal, 1000L), Map.of(coal, 1L), 0);
        check("a plant beyond all the horizon's demand claims no prevented rationing loss", already == 0);
        check("the card exposes the same component sum, including land, prevented output and payroll",
                BuildCard.worksValue(g, coal, power).words().contains("prevented output loss")
                        && value.land() > 0 && value.payroll() > 0 && value.jobs() > 0);
        // A physical surplus below the reserve target caused the original false credit.
        g.getHistorySave().getPopulation().clear();
        g.getHistorySave().getMonth().clear();
        // ...the draw 5% inside the supply as the advice reads it (PW1: the calm peak over the firm supply).
        powerDrawAt(g, 1 / 1.05);
        for (Sector sector : g.getSectors().all()) sector.setEnergyRatio(1);
        double[] surplus = BuildAdvice.supplyDemand(g, power, Map.of());
        check("fixture: physical power is sufficient, fifteen-percent reserve is not, and the projection has no growth",
                surplus[0] >= surplus[1] && surplus[0] < surplus[1] * 1.15 && BuildAdvice.lifeTrend(g, BuildAdvice.LIFE_MONTHS) == 1);
        WorksValue.Value reserve = WorksValue.of(g, power, Map.of(), coal, 1, g.getLandManager().getAvailableSqFt());
        check("a reserve-only plant claims zero physical relief and zero prevented output", reserve.used() == 0 && reserve.avoided() == 0);

    }

    static void serveStreets(Game g) {
        BuildAdvice.Measure streets = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        BuildingsTemplate paved = g.getBuildingManager().getTemplateByName("Paved Road");
        long[] n = BuildAdvice.count(g, streets, Map.of(), Map.of(paved, 1L),
                g.getAutoBuilder().target(), BuildAdvice.MOST, true);
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt()
                + 1_000 * LandManager.SQ_FT_PER_KM2);
        if (n[0] > 0) quietly(() -> g.buildStack(paved, n[0], true));
        g.getServicesManager().updateInfrastructure();
        check("fixture: streets already serve their full demand before the power allocation",
                BuildAdvice.maintained(g, streets, Map.of(), BuildAdvice.NOW));
    }

    static void scarceCash(Path root) {
        out.println("--- an unaffordable full power order takes the cash-funded step that can raise service ---");
        Game g = town(root, "scarce-cash");
        serveStreets(g);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(u.getProduction() * 4);
        serveGrid(g);
        BuildingsTemplate cheapest = null;
        double one = Double.POSITIVE_INFINITY, second = Double.POSITIVE_INFINITY;
        // PW3: the cheapest plant the reserve test can order, one the city knows (PW2 dates every plant); a wind or solar farm is a
        // candidate at its credit (REV-PW3 #3).
        for (BuildingsTemplate t : g.getBuildingManager().getKnownTemplates()) if (power.serves(t) && BuildAdvice.unit(g, power, t) > 0) {
            double price = g.quoteBuild(t, 1).total;
            if (price < one) { second = one; one = price; cheapest = t; }
            else second = Math.min(second, price);
        }
        if (cheapest == null) { check("fixture has a plant that can raise power service", false); return; }
        BuildingsTemplate plant = cheapest;
        g.setCashForTest(AutoBuilder.reserve(g) + one + Math.min(one * .01, (second - one) / 2));
        check(String.format("fixture: power is short; cash %.2f buys one %s at %.2f, below the next plant %.2f",
                        AutoBuilder.spendable(g), plant.getName(), one, second),
                BuildAdvice.warranted(g, power) && !g.getAutoBuilder().atTarget(g, power)
                        && g.quoteBuild(plant, 2).total > AutoBuilder.spendable(g) && !g.getAutoBuilder().within(g));
        BuildingsTemplate diesel = g.getBuildingManager().getTemplateByName("Diesel Station");
        AutoBuilder.Ground ground = AutoBuilder.groundFor(g, diesel, 1);
        double futurePrice = g.quoteBuild(diesel, 1).total;
        int futureIn = 12 * (diesel.getSince() - CityCalendar.yearOf(g.getMonth()));
        double currentOpening = g.quoteBuild(plant, 1).months, futureOpening = futureIn + g.quoteBuild(diesel, 1).months;
        check(String.format("fixture: future Diesel's first quote %.2f plus ground %.2f fails the same legal budget (cash %.2f); current first unit +%.1f precedes future +%.1f",
                        futurePrice, ground == null ? Double.NaN : ground.cash(), AutoBuilder.spendable(g), currentOpening, futureOpening),
                !g.getBuildingManager().isTemplateKnown(diesel)
                        && g.getBuildingManager().isTemplateKnownIn(diesel, futureIn) && currentOpening < futureOpening
                        && ground != null && futurePrice + ground.cash() > AutoBuilder.spendable(g)
                        && !g.getAutoBuilder().pays(g, futurePrice + ground.cash(), false));
        double debt = AutoBuilder.debt(g);
        g.getAutoBuilder().setOn(true, null);
        quietly(() -> g.getAutoBuilder().pass(g));
        AutoBuilder.Step s = step(g, power);
        check("the affordable step orders one " + plant.getName() + " from cash without borrowing: " + s,
                s != null && s.ordered() == 1 && s.building().equals(plant.getName())
                        && s.cost() <= one * 1.01 && AutoBuilder.debt(g) == debt && s.borrowed() == 0);
    }

    /**
     * The Houses each copy of the professional-demand town stands with (RES3): a door holds one household, so the 900 of a copy
     * hold 2,900 people and 1,100 workers for about 3,000 posts, and the builders' fill falls from 0.47 to 0.36 as the fixture
     * adds depots, the site output staying under the repairs; about 2,400 Houses would give each post a worker, 2,000 give the
     * fixture's loop the staffed site output it asks for (the town that played with 2,000 was the one that passed).
     */
    static final int PROFESSIONAL_TOWN_HOUSES = 2_000;

    static void professionalDemand(Path root) {
        out.println("--- professional eligibility on both sides of the useful-demand threshold ---");
        Game g = ChildcareCheck.town(root, "professional-threshold", 4, PROFESSIONAL_TOWN_HOUSES);
        EducationType type = EducationType.MEDICAL;
        BuildAdvice.Measure m = BuildAdvice.Measure.school(type);
        BuildingManager bm = g.getBuildingManager();
        for (BuildingsTemplate t : bm.getTemplates()) if (t.getTeaches() == type) {
            long n = bm.getQuantity(t.getId());
            if (n > 0) quietly(() -> bm.retire(t, n));
        }
        g.setCashForTest(1e12);
        BuildingsTemplate clinic = bm.getTemplateByName("Community Health Centre");
        quietly(() -> g.buildStack(clinic, 400, true));
        PopulationManager pm = g.getPopulationManager();
        pm.restoreLicensed(new double[JobType.values().length]);
        pm.setStudying(new double[WageBand.values().length]);
        double least = bm.getTemplates().stream().filter(t -> t.getTeaches() == type)
                .mapToDouble(BuildingsTemplate::getCapacity).min().orElseThrow();
        double[] skilled = new double[WageBand.values().length];
        skilled[type.requires().ordinal()] = pm.getWorkforce() * .9;
        pm.restoreSkilledHeads(skilled);
        double willing = g.getEducation().willingShare(type, g.getLabourMarket())
                * Education.ENROLMENT_RATE * type.months();
        check("fixture: eligible graduates will study and the city's doctor vacancies exceed one school's threshold",
                willing > 0 && CityNeeds.hires(g, type, 1) > least * BuildAdvice.FIRST_WORK_SHARE * 1.1);
        skilled[type.requires().ordinal()] = least * BuildAdvice.FIRST_WORK_SHARE * .9 / willing;
        pm.restoreSkilledHeads(skilled);
        double below = BuildAdvice.supplyDemand(g, m, Map.of())[1];
        check("below thirty percent the professional school is unwarranted and omitted",
                below > 0 && below < least * BuildAdvice.FIRST_WORK_SHARE
                        && !BuildAdvice.warranted(g, m)
                        && !AutoBuilder.kept(g, m, CityNeeds.measure(g, CityNeeds.PLAIN)));
        skilled[type.requires().ordinal()] = least * BuildAdvice.FIRST_WORK_SHARE * 1.1 / willing;
        pm.restoreSkilledHeads(skilled);
        double above = BuildAdvice.supplyDemand(g, m, Map.of())[1];
        check("above thirty percent, with no school, the professional service is warranted and not maintained",
                above >= least * BuildAdvice.FIRST_WORK_SHARE && above < least * .5
                        && BuildAdvice.warranted(g, m) && AutoBuilder.kept(g, m, CityNeeds.measure(g, CityNeeds.PLAIN))
                        && !BuildAdvice.maintained(g, m, Map.of(), g.getAutoBuilder().target()));
    }

    static void pendingIndustrialLoad(Path root) {
        out.println("--- a known industrial opening needs its power ahead ---");
        Game g = town(root, "pending-industrial-load");
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt()
                + 1_000 * LandManager.SQ_FT_PER_KM2);
        check("fixture: unrelated essential services already have their operating capacity",
                serveOtherEssentials(g, BuildAdvice.Measure.of(BuildAdvice.Kind.POWER)));
        g.getHistorySave().getPopulation().clear();
        g.getHistorySave().getMonth().clear();
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate mill = bm.getTemplateByName("Large Mini-Mill");
        quietly(() -> g.buildStack(mill, 1, false));
        BuildingsStacks stack = bm.getStack(mill);
        stack.setConstructionProgress(Math.max(0, mill.getConstructionPoints()
                - g.getBuildingOutputAtEveryPost() * .25));
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        UtilitiesHandler utilities = g.getServicesManager().getUtilitiesHandler();
        // ...the draw a fifth inside the supply as the advice reads it (PW1: the calm peak over the firm supply).
        powerDrawAt(g, .8);
        serveGrid(g);
        double first = bm.siteUnitMonths(mill, 1, g.getBuildingOutputAtEveryPost());
        check("fixture: a paid mill opens within the planning horizon while current power has its reserve",
                stack.getUnderConstruction() == 1 && first > 0 && first < BuildAdvice.HORIZON
                        && BuildAdvice.maintained(g, power, Map.of(), g.getAutoBuilder().target()));
        BuildAdvice.Ahead before = new BuildAdvice.Ahead(first * .5, 1, 0);
        BuildAdvice.Ahead after = new BuildAdvice.Ahead(first + .01, 1, 0);
        double early = BuildAdvice.supplyDemand(g, power, Map.of(), before)[1];
        double late = BuildAdvice.supplyDemand(g, power, Map.of(), after)[1];
        // ...at the peak (PW1: the advice's demand is the draw x the peak's factor; PW3: the year's peak hour, PowerDispatch.PLAN_PEAK_HOUR).
        check("the forecast adds the mill's physical electrical draw only once it opens",
                Math.abs(late - early - PowerDispatch.PLAN_PEAK_HOUR * mill.getElectricityConsumption()) < 1e-8
                        && WorksValue.pendingPowerLoad(g, before.months()) == 0);
        BuildAdvice.Suggestion card = BuildAdvice.suggestFor(g, null, power, g.getCash(),
                g.getLandManager().getAvailableSqFt());
        check("the power card anticipates the ordered industrial load before it is operating",
                card != null && card.count() > 0);
        g.getAutoBuilder().setOn(true, null);
        quietly(() -> g.getAutoBuilder().pass(g));
        AutoBuilder.Step order = step(g, power);
        check("the automatic path orders power before that industrial completion",
                order != null && order.ordered() > 0 && stack.getUnderConstruction() == 1);
    }

    static void interimCare(Path root) {
        out.println("--- a slow hospital cannot hold faster care ---");
        Game g = ChildcareCheck.withBuilders(town(root, "interim-care"));
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt()
                + 1_000 * LandManager.SQ_FT_PER_KM2);
        g.getHistorySave().getPopulation().clear();
        g.getHistorySave().getMonth().clear();
        BuildingManager bm = g.getBuildingManager();
        BuildAdvice.Measure care = BuildAdvice.Measure.care(CareType.GENERAL);
        for (BuildingsTemplate t : bm.getTemplates()) {
            long n = bm.getQuantity(t.getId());
            if (care.serves(t) && n > 0) quietly(() -> bm.retire(t, n));
        }
        BuildingsTemplate clinic = bm.getTemplateByName("Walk-in Clinic");
        double demand = BuildAdvice.supplyDemand(g, care, Map.of())[1];
        double staffed = clinic.getCapacity() * BuildAdvice.staffing(clinic,
                g.getPopulationManager().getJobFillRate());
        double base = BuildAdvice.supplyDemand(g, care, Map.of())[0];
        int standing = Math.max(0, (int) Math.ceil((demand - base) / staffed) - 1);
        if (standing > 0) quietly(() -> g.buildStack(clinic, standing, true));
        BuildingsTemplate hospital = bm.getTemplateByName("General Hospital");
        quietly(() -> g.buildStack(hospital, 1, false));
        Map<BuildingsTemplate, Long> raw = BuildAdvice.onSite(g, care);
        double first = BuildAdvice.firstCompletion(g, care, raw);
        check("fixture: operating care is short, the slow hospital covers it, and a clinic can open earlier",
                !BuildAdvice.maintained(g, care, Map.of(), BuildAdvice.NOW)
                        && BuildAdvice.maintained(g, care, raw, g.getAutoBuilder().target())
                        && Math.ceil(g.quoteBuild(clinic, 1).months) < first);
        BuildAdvice.Suggestion card = BuildAdvice.suggestFor(g, null, care, g.getCash(),
                g.getLandManager().getAvailableSqFt());
        check("the care card offers an earlier useful order while the hospital is pending",
                card != null && Math.ceil(card.lead()) < first);
        g.getAutoBuilder().setOn(true, null);
        quietly(() -> g.getAutoBuilder().pass(g));
        AutoBuilder.Step order = step(g, care);
        check("the automatic path places that service's interim order",
                order != null && order.ordered() > 0);
    }

    static void stagedCosts(Path root) {
        out.println("--- maintained service prices later works and their borrowing ---");
        Game g = ChildcareCheck.withBuilders(town(root, "staged-costs"));
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt()
                + 1_000 * LandManager.SQ_FT_PER_KM2);
        var history = g.getHistorySave();
        long people = g.getPopulationManager().getPopulation();
        history.getPopulation().clear();
        history.getMonth().clear();
        history.getPopulation().add(people / 2);
        history.getPopulation().add(people);
        history.getMonth().add(0);
        history.getMonth().add(g.getMonth());
        BuildingsTemplate clinic = g.getBuildingManager().getTemplateByName("Walk-in Clinic");
        BuildAdvice.Measure care = BuildAdvice.Measure.care(CareType.GENERAL);
        g.setCashForTest(0);
        double debt = AutoBuilder.debt(g);
        double rate = g.getDebtManager().quoteRate(0, Game.BUILD_BOND_YEARS * 12);
        WorksValue.Value borrowed = WorksValue.of(g, care, Map.of(), clinic, 1,
                g.getLandManager().getAvailableSqFt());
        check("fixture: the funded service has a positive growth trend, paid posts and positive borrowing terms",
                BuildAdvice.lifeTrend(g, BuildAdvice.LIFE_MONTHS) > 1 && rate > 0 && borrowed.payroll() > 0);
        check("the comparison includes the future service additions and their capital",
                borrowed.futureUnits() > 0 && borrowed.futureCapital() > 0);
        check("the comparison includes the new debt's issue and coupon costs", borrowed.financing() > 0);
        g.setCashForTest(1e14);
        double cash = g.getCash();
        WorksValue.Value funded = WorksValue.of(g, care, Map.of(), clinic, 1,
                g.getLandManager().getAvailableSqFt());
        check("cash that covers the complete sequence has no new financing charge", funded.financing() == 0);
        check("valuation places no order and moves no cash or debt",
                g.getCash() == cash && AutoBuilder.debt(g) == debt && g.getAutoBuilder().getOrders() == 0);
    }

    static void completeRunning(Path root) {
        out.println("--- complete fleets charge their actual traffic wear and shared fares ---");
        Game g = town(root, "complete-running");
        BuildingsTemplate rail = g.getBuildingManager().getTemplateByName("Light Rail Line");
        double fare = g.getEconomyManager().getTaxPolicy().monthlyFare();
        double base = BuildAdvice.roads(g, Map.of()).getTransitRiders();
        double one = BuildAdvice.roads(g, Map.of(rail, 1L)).getTransitRiders() - base;
        double two = BuildAdvice.roads(g, Map.of(rail, 2L)).getTransitRiders() - base;
        check("fixture: two lines share the same riders and the fare is positive",
                fare > 0 && one > 0 && two < 2 * one);
        double gross = BuildAdvice.running(g, rail, Map.of()) + one * fare;
        double actual = BuildAdvice.runningChange(g, Map.of(), Map.of(rail, 2L), BuildAdvice.NOW);
        double expected = 2 * gross - two * fare + existingWear(g, Map.of(rail, 2L));
        check("two lines collect the full network's fares once",
                Math.abs(actual - expected) < 1e-9 * Math.max(1, Math.abs(expected))
                        && actual - existingWear(g, Map.of(rail, 2L))
                                > 2 * BuildAdvice.running(g, rail, Map.of()));
        BuildingsTemplate gravel = g.getBuildingManager().getTemplateByName("Gravel Road");
        double single = BuildAdvice.running(g, gravel, Map.of());
        double complete = BuildAdvice.runningChange(g, Map.of(), Map.of(gravel, 2L), BuildAdvice.NOW);
        check("the whole two-road order pays wear at its own relieved traffic",
                complete < 2 * single);
        BuildingsTemplate paved = g.getBuildingManager().getTemplateByName("Paved Road");
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt()
                + 1_000 * LandManager.SQ_FT_PER_KM2);
        quietly(() -> g.buildStack(gravel, 4, true));
        g.getServicesManager().updateInfrastructure();
        double load = g.getInfrastructureManager().getStreetCapacity()
                * InfrastructureManager.GRAVEL_QUIET_UTILISATION * 3;
        double[] streams = new double[Traffic.values().length];
        streams[Traffic.GOODS.ordinal()] = load;
        g.getInfrastructureManager().setLoad(load);
        g.getInfrastructureManager().setBreakdown(streams);
        double savedWear = existingWear(g, Map.of(paved, 1L));
        check("fixture: existing gravel roads cost less to repair with the new paved road",
                g.getBuildingManager().getQuantity(gravel.getId()) > 0 && savedWear < 0);
        double pavedCost = BuildAdvice.running(g, paved, Map.of());
        double changed = BuildAdvice.runningChange(g, Map.of(), Map.of(paved, 1L), BuildAdvice.NOW);
        check("the new work includes the changed repair bill of the existing gravel stock",
                Math.abs(changed - (pavedCost + savedWear)) < 1e-9 * Math.max(1, Math.abs(changed)));
    }

    static double existingWear(Game g, Map<BuildingsTemplate, Long> order) {
        BuildingsTemplate gravel = g.getBuildingManager().getTemplateByName("Gravel Road");
        double materials = Math.max(0, g.getBuildingManager().getConstructionMaterialPrice());
        double basis = g.getEconomyManager().withBuildersTax(g.getBuildingManager().nonMaterialCost(gravel)
                + gravel.getConstructionMaterials() * materials) / 12;
        double before = BuildAdvice.roads(g, Map.of()).getUtilisation();
        double after = BuildAdvice.roads(g, order).getUtilisation();
        return g.getBuildingManager().getQuantity(gravel.getId()) * basis
                * (gravel.gravelRepairsAt(after) - gravel.gravelRepairsAt(before));
    }

    /** The share of their traffic currentLossPriority()'s streets serve: under full, over power's quarter (FS15). */
    static final double SERVED_STREETS = .5;

    static void currentLossPriority(Path root) {
        out.println("--- the higher monetary service loss gets the scarce cash first ---");
        Game g = town(root, "current-loss-priority");
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt()
                + 1_000 * LandManager.SQ_FT_PER_KM2);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        BuildAdvice.Measure streets = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        UtilitiesHandler utilities = g.getServicesManager().getUtilitiesHandler();
        utilities.setWattsConsumption(utilities.getProduction() * 4);
        // FS15: the streets' share caused. The town played 36 months served .274 of its street traffic against power's
        // .25 by this fixture's hand, a hair the right side of it; on HS1's path it fell under. Its traffic is now
        // scaled, every stream alike, until the streets serve SERVED_STREETS of it.
        InfrastructureManager roads = g.getInfrastructureManager();
        double[] played = BuildAdvice.supplyDemand(g, streets, Map.of());
        double scale = played[0] / SERVED_STREETS / played[1];
        double[] streams = new double[Traffic.values().length];
        for (Traffic t : Traffic.values()) streams[t.ordinal()] = roads.getLoad(t) * scale;
        roads.setLoad(roads.getLoad() * scale);
        roads.setBreakdown(streams);
        double roadLoss = WorksValue.shortageLoss(g, streets), powerLoss = WorksValue.shortageLoss(g, power);
        double[] road = BuildAdvice.supplyDemand(g, streets, Map.of());
        double[] watts = BuildAdvice.supplyDemand(g, power, Map.of());
        BuildingsTemplate wind = g.getBuildingManager().getTemplateByName("Wind Farm");
        g.setCashForTest(AutoBuilder.reserve(g) + g.quoteBuild(wind, 1).total * 1.01);
        out.printf("      streets serve %.3f and lose %.3f; power serves %.3f and loses %.3f%n",
                road[0] / road[1], roadLoss, watts[0] / watts[1], powerLoss);
        check("fixture: streets lose more output although power has the greater missing share",
                roadLoss > powerLoss && powerLoss > 0 && road[0] / road[1] > watts[0] / watts[1]
                        && !g.getAutoBuilder().within(g));
        var remit = AutoBuilder.remit(g, CityNeeds.measure(g, CityNeeds.PLAIN));
        check("the monetary loss puts streets before power in the actual remit",
                remit.indexOf(streets) >= 0 && remit.indexOf(streets) < remit.indexOf(power));
        g.getAutoBuilder().setOn(true, null);
        quietly(() -> g.getAutoBuilder().pass(g));
        AutoBuilder.Step roadOrder = step(g, streets), powerOrder = step(g, power);
        check("the higher-loss street work uses the cash first and power waits for funding",
                roadOrder != null && roadOrder.ordered() > 0 && powerOrder != null
                        && powerOrder.ordered() == 0 && powerOrder.cut() == AutoBuilder.Cut.CASH);
    }

    /** Every band of the town's people, and its two adult stages, times `f`, its workforce held (FS15): a demand moved
     *  without moving the staffing of the works that serve it. */
    static void scalePeople(Game g, double f) {
        PopulationCohorts cohorts = g.getCohorts();
        double[] saved = cohorts.toSaveArray();
        int bands = AgeBand.values().length;
        double people = 0;
        for (int i = 0; i < bands; i++) people += saved[i] *= f;
        for (int i = bands + 7; i < saved.length; i++) saved[i] *= f;
        cohorts.restore(PopulationCohorts.saveBands(), saved);
        PopulationManager pm = g.getPopulationManager();
        long workforce = pm.getWorkforce();
        pm.setPopulation(Math.round(people));
        pm.restoreWorkforce(workforce);
    }

    /**
     * The town's people scaled, its workforce held, to where its beds cap its growth at `cap` (BusinessInvestment.growthFactor():
     * reachablePopulation() over the people, which the written population history reads as the last of it), the history made flat
     * at the new people for the section to write its own trend over (RES3): a growth cap caused where it was the town's own.
     */
    static void capGrowth(Game g, double cap) {
        scalePeople(g, g.getBusinessInvestment().reachablePopulation() / (cap * g.getPopulationManager().getPopulation()));
        long scaled = g.getPopulationManager().getPopulation();
        g.getBusinessInvestment().restorePopulationHistory(java.util.List.of(scaled, scaled));
    }

    /** The growth cap interimPower()'s town is scaled to (RES3): main's 4,590 people under 5,500 beds, where one household to a door left 3,021 under them (1.82). */
    static final double INTERIM_GROWTH_CAP = 1.198;

    /** The growth cap earlyWind()'s town is scaled to (RES3): main's town after its years to the Steam Station's retirement, where RES3's (1.60 at the wind's opening) let five Diesel Stations close the gap and five Wind Farms not. */
    static final double EARLY_WIND_GROWTH_CAP = 1.094;

    /** The cap the model reads off a written population history (BusinessInvestment.growthFactor()): the beds over the history's last, the figure a section's fixture states. */
    static double growthCap(Game g, java.util.List<Long> history) {
        return g.getBusinessInvestment().reachablePopulation() / history.get(history.size() - 1);
    }

    /**
     * The elementary school's unmet demand over its first-work threshold (BuildAdvice.FIRST_WORK_SHARE of an Elementary School's
     * places) that fundingPriority()'s ranked town is scaled to (RES3): main's town asked 245 places over the 180 of the threshold,
     * where RES3's one household to a door asked 163, under it, so the school was no warranted work and care went first.
     */
    static final double SCHOOL_DEMAND_OVER_FIRST_WORK = 1.36;

    static void fundingPriority(Path root, boolean spareCare) throws Exception {
        out.println(spareCare ? "--- an unfunded school keeps its funding before spare care ---"
                : "--- current service loss ranks simultaneous essential needs ---");
        Game g = town(root, spareCare ? "protected-school" : "ranked-school");
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt()
                + 1_000 * LandManager.SQ_FT_PER_KM2);
        g.getHistorySave().getPopulation().clear();
        g.getHistorySave().getMonth().clear();
        long people = g.getPopulationManager().getPopulation();
        g.getBusinessInvestment().restorePopulationHistory(java.util.List.of(people, people));
        BuildingManager bm = g.getBuildingManager();
        BuildAdvice.Measure school = BuildAdvice.Measure.school(EducationType.ELEMENTARY);
        BuildAdvice.Measure care = BuildAdvice.Measure.care(CareType.GENERAL);
        for (BuildingsTemplate t : bm.getTemplates()) {
            long n = bm.getQuantity(t.getId());
            if (n > 0 && (school.serves(t) || care.serves(t))) quietly(() -> bm.retire(t, n));
        }
        BuildingsTemplate elementary = bm.getTemplateByName("Elementary School");
        double firstWork = BuildAdvice.FIRST_WORK_SHARE * BuildAdvice.built(g, school, elementary);
        BuildingsTemplate clinic = bm.getTemplateByName("Walk-in Clinic");
        if (spareCare) {
            double[] base = BuildAdvice.supplyDemand(g, care, Map.of());
            double unit = clinic.getCapacity() * BuildAdvice.staffing(clinic,
                    g.getPopulationManager().getJobFillRate());
            int n = Math.max(0, (int) Math.ceil((base[1] - base[0]) / unit));
            if (n > 0) quietly(() -> g.buildStack(clinic, n, true));
            // FS15: spare care caused. Whole clinics overshoot the lack by up to one clinic, which on BO1-S's path put
            // supply past demand and its slack (5,471 places for a demand of 4,052, its slack's 4,660), and the card was gone. The
            // town's people are scaled, its workforce and so the clinics' staffing held, until care's demand is its supply
            // over half the slack: served now, and short of the reserve the card is for.
            double[] built = BuildAdvice.supplyDemand(g, care, Map.of());
            scalePeople(g, built[0] / (built[1] * (1 + g.getAutoBuilder().getSlack() / 2)));
            long scaled = g.getPopulationManager().getPopulation();
            g.getBusinessInvestment().restorePopulationHistory(java.util.List.of(scaled, scaled));
            double[] spare = BuildAdvice.supplyDemand(g, care, Map.of());
            check(String.format("fixture: care's places are inside its reserve: %.0f for a demand of %.0f, under %.0f",
                    spare[0], spare[1], spare[1] * (1 + g.getAutoBuilder().getSlack())),
                    spare[0] >= spare[1] && spare[0] < spare[1] * (1 + g.getAutoBuilder().getSlack()));
        } else {
            // RES3: the school's work caused. One household to a door left the town's children too few for the first school
            // (163 places against the threshold's 180), so the school was no warranted work and care, the other shortage, was ordered
            // first. The town's people are scaled, its workforce held, until the school's demand is the section's own multiple of
            // the threshold (main's town was 245 against 180).
            double demand = BuildAdvice.supplyDemand(g, school, Map.of())[1];
            scalePeople(g, SCHOOL_DEMAND_OVER_FIRST_WORK * firstWork / demand);
            long scaled = g.getPopulationManager().getPopulation();
            g.getBusinessInvestment().restorePopulationHistory(java.util.List.of(scaled, scaled));
            double share = BuildAdvice.cover(g, care, Map.of());
            g.getHealth().advanceMonth(share, 1, 0, 1, 1, 1, 1);
            g.getEconomyManager().setHealthRatio(g.getHealth().getWorkRatio());
        }
        UtilitiesHandler utilities = g.getServicesManager().getUtilitiesHandler();
        utilities.setWattsConsumption(utilities.getProduction() * .5);
        serveGrid(g);
        g.getInfrastructureManager().setLoad(0);
        g.getInfrastructureManager().setBreakdown(new double[Traffic.values().length]);
        double schoolCost = g.quoteBuild(elementary, 1).total;
        BuildAdvice.Suggestion careCard = BuildAdvice.suggestFor(g, null, care, g.getCash(),
                g.getLandManager().getAvailableSqFt());
        double careCost = careCard == null ? Double.POSITIVE_INFINITY : careCard.price();
        double available = spareCare ? (schoolCost + careCost) / 2 : schoolCost + careCost * .25;
        g.setCashForTest(AutoBuilder.reserve(g) + available);
        AutoBuilder ab = g.getAutoBuilder();
        ab.setDebtLimit(0, null);
        ab.setCashAnyway(true, null);
        double[] schoolNow = BuildAdvice.supplyDemand(g, school, Map.of());
        check(String.format("fixture: the school's demand, %.1f places, is over the first-work threshold, %.1f (%.0f%% of an Elementary School's %.0f)",
                        schoolNow[1], firstWork, 100 * BuildAdvice.FIRST_WORK_SHARE, BuildAdvice.built(g, school, elementary)),
                schoolNow[1] >= firstWork);
        check("fixture: the school is useful and entirely unserved, and the care plan is cheaper",
                BuildAdvice.warranted(g, school) && BuildAdvice.supplyDemand(g, school, Map.of())[0] == 0
                        && careCard != null && careCost > 0 && careCost < schoolCost);
        check("fixture: current care is on the intended side of full service",
                BuildAdvice.maintained(g, care, Map.of(), BuildAdvice.NOW) == spareCare
                        && (spareCare || WorksValue.shortageLoss(g, care) == 0));
        check("fixture: the available cash funds care, with the intended school funding gap",
                ab.canPay(g, careCost) && ab.canPay(g, schoolCost) != spareCare);
        ab.setOn(true, null);
        quietly(() -> ab.pass(g));
        AutoBuilder.Step order = step(g, school);
        if (spareCare) {
            AutoBuilder.Step heldCare = step(g, care);
            check("the school remains a hard cash or debt hold and the spare-care order preserves its funds",
                    order != null && order.outcome() == AutoBuilder.Outcome.HELD
                            && heldCare != null && heldCare.ordered() == 0
                            && heldCare.outcome() == AutoBuilder.Outcome.HELD && heldCare.building() == null);
            check("the same care card labels the automatic funding hold", ab.heldBackWords(careCard) != null);
            String words = ab.heldBackWords(careCard);
            boolean[] saved = {false};
            quietly(() -> saved[0] = g.saveGame(10, "HW1 funding reason reload").ok);
            Game loaded = new Game(g.getGameFiles());
            quietly(() -> loaded.loadGameSave(10));
            BuildAdvice.Suggestion loadedCard = BuildAdvice.suggestFor(loaded, null, care, loaded.getCash(),
                    loaded.getLandManager().getAvailableSqFt());
            check("a real scratch save and load keeps the same funding reason on the care card",
                    saved[0] && loaded.getMonth() == g.getMonth() && loaded.getAutoBuilder().isOn()
                            && loadedCard != null && words != null
                            && words.equals(loaded.getAutoBuilder().heldBackWords(loadedCard)));
            loaded.getAutoBuilder().setOn(false, null);
            ab.setOn(false, null);
            check("switching automatic building off clears the funding hold on both cards",
                    ab.heldBackWords(careCard) == null && loaded.getAutoBuilder().heldBackWords(loadedCard) == null);
            ab.setOn(true, null);
            loaded.getAutoBuilder().setOn(true, null);
            check("switching it back on before a new pass restores no stale funding hold",
                    ab.heldBackWords(careCard) == null && loaded.getAutoBuilder().heldBackWords(loadedCard) == null);


        } else {
            check("the fully unserved school is ordered before the partly served capped-care work",
                    order != null && order.ordered() > 0);
        }
    }

    static void filledPostCosts(Path root) {
        out.println("--- staff-short works pay only the posts filled in the utility books ---");
        Game g = town(root, "filled-post-costs");
        BuildingsTemplate coal = g.getBuildingManager().getTemplateByName("Coal Power Plant");
        PopulationManager pm = g.getPopulationManager();
        // FS15: the short staff caused: the workforce set to half the town's posts, where it was the 36-month play's.
        pm.restoreWorkforce(pm.getTotalJobs() / 2);
        double[] wages = pm.getWagesPerType(), fill = pm.getJobFillRate();
        double paid = 0, full = 0;
        for (JobType j : JobType.values()) {
            full += coal.getJobs(j) * wages[j.ordinal()];
            paid += coal.getJobs(j) * wages[j.ordinal()] * fill[j.ordinal()];
        }
        check("fixture: the plant has paid staff and unfilled posts", paid > 0 && paid < full);
        double card = BuildCard.runningCost(g, coal);
        check("the card's running bill charges upkeep and filled-post payroll",
                Math.abs(card - coal.getUpkeep() - paid) < 1e-9 * Math.max(1, full));
        WorksValue.Value v = WorksValue.of(g, BuildAdvice.Measure.of(BuildAdvice.Kind.POWER),
                Map.of(), coal, 1, g.getLandManager().getAvailableSqFt());
        double delay = Math.pow(1 + Math.max(0, BuildAdvice.lifeRate(g)) / 12, -v.lead());
        double nonPayroll = BuildAdvice.running(g, coal, Map.of()) - card;
        double rate = Math.max(0, BuildAdvice.lifeRate(g)) / 12;
        double months = Math.max(0, BuildAdvice.LIFE_MONTHS - v.lead());
        double factor = rate > 0 ? (1 - Math.pow(1 + rate, -months)) / rate : months;
        double expected = (nonPayroll + coal.getUpkeep() + paid) * factor * delay;
        check("the plan's running cost and payroll use the same filled-post basis",
                Math.abs(v.payroll() - paid) < 1e-9 * full
                        && Math.abs(v.running() - expected) < 1e-9 * Math.max(1, Math.abs(expected)));
    }

    static void cappedCare(Path root) {
        out.println("--- care prevents only the sickness the model can reduce ---");
        Game g = town(root, "capped-care");
        BuildAdvice.Measure care = BuildAdvice.Measure.care(CareType.GENERAL);
        BuildingManager bm = g.getBuildingManager();
        for (BuildingsTemplate t : bm.getTemplates()) if (t.getCare() == CareType.GENERAL) {
            long n = bm.getQuantity(t.getId());
            if (n > 0) quietly(() -> bm.retire(t, n));
        }
        BuildingsTemplate clinic = bm.getTemplateByName("Community Health Centre");
        double demand = BuildAdvice.supplyDemand(g, care, Map.of())[1];
        long count = 1 + (int) Math.ceil((demand + g.getHealthcare().getPricedOut(CareType.GENERAL))
                / BuildAdvice.unit(g, care, clinic));
        Map<BuildingsTemplate, Long> order = Map.of(clinic, count);
        double before = BuildAdvice.cover(g, care, Map.of()), after = BuildAdvice.cover(g, care, order);
        check("fixture: only founding care remains short of the city, and the order restores full coverage",
                bm.getCareCapacity(CareType.GENERAL) == Healthcare.foundingCapacity(CareType.GENERAL)
                        && before < 1 && after == 1);
        g.getHealth().advanceMonth(before, 1, 0, 1, 1, 1, 1);
        g.getEconomyManager().setHealthRatio(g.getHealth().getWorkRatio());
        Health covered = new Health();
        covered.advanceMonth(after, 1, 0, 1, 1, 1, 1);
        check("fixture: sickness is capped before and after the care improvement",
                g.getHealth().getSickRate() == Health.MAX_SICK_RATE && covered.getSickRate() == Health.MAX_SICK_RATE);
        double restored = WorksValue.outputRestored(g, care, Map.of(), order, BuildAdvice.NOW, Map.of());
        check("care that leaves sickness capped claims zero prevented output", restored == 0);
        Health untreated = new Health(), treated = new Health();
        untreated.advanceMonth(before, 1, 0, 0, 0, .2, .02);
        treated.advanceMonth(after, 1, 0, 0, 0, .2, .02);
        check("fixture: uncapped care comparison has the same other causes and no outbreak",
                untreated.getSickRate() < Health.MAX_SICK_RATE && untreated.getOutbreakSeverity() == 0
                        && treated.getOutbreakSeverity() == 0);
        g.getHealth().restore(untreated.getState());
        g.getEconomyManager().setHealthRatio(untreated.getWorkRatio());
        double potential = 0;
        for (Sector sector : g.getSectors().all()) {
            Sector.Statement b = sector.statement();
            potential += Math.max(0, b.revenue - b.inputs - b.electricity - b.water) / sector.getHealthRatio();
        }
        double expected = potential * (treated.getWorkRatio() - untreated.getWorkRatio());
        restored = WorksValue.outputRestored(g, care, Map.of(), order, BuildAdvice.NOW, Map.of());
        check("uncapped care's credit equals the model's sickness reduction, including its unhoused cause",
                expected > 0 && Math.abs(restored - expected) < 1e-9 * Math.max(1, expected));
    }

    static void adviceParity(Path root) {
        out.println("--- the Build advice and automatic order use the same plan ---");
        Game g = town(root, "advice-parity");
        serveStreets(g);
        AutoBuilder ab = g.getAutoBuilder();
        ab.setSlack(.35, null);
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + LandManager.SQ_FT_PER_KM2 * 1_000);
        g.getHistorySave().getPopulation().clear();
        g.getHistorySave().getMonth().clear();
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(u.getProduction() * 2);
        serveGrid(g);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        check("overview cards require the NEEDS YOU row their screen reads",
                BuildAdvice.suggest(g, java.util.List.of()).isEmpty());
        var all = CityNeeds.measure(g, CityNeeds.PLAIN);
        BuildAdvice.Suggestion card = BuildAdvice.suggest(g, all).stream()
                .filter(s -> s.measure().equals(power)).findFirst().orElse(null);
        // THE WIRES STAND FOR THE CARD'S OWN DATE (MED2, 2026-12-04). serveGrid() stands the wires for the grid's forecast at LIFE_MONTHS;
        // the plant the card offers opens past it, and the population trend raises the forecast between the two. On MED2's town the
        // trend's growth was 1.088 at month 240 and 1.204 at the card's date, 555: 613,777 kW asked of the 600,000 the wires stood for.
        // The wires' law (AutoBuilder, THE WIRES WITH THE POWER, PW9-G) then put three Distribution Substations on the crews before the
        // plant, and the plan the pass valued was the card's behind them: order $258M against the card's $255M, opening at 600.3 months
        // against 546.4. This section isolates the power order, so the wires stand for the card's own date and the card is read again;
        // a plant its wires bind is PowerWiresCheck's. More wires keep the builders (serveGrid()'s depots), so the card opens no later.
        BuildAdvice.Measure wires = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);
        if (card != null) {
            serveGrid(g, card.ahead(), "the power card's own date");
            all = CityNeeds.measure(g, CityNeeds.PLAIN);
            card = BuildAdvice.suggest(g, all).stream().filter(s -> s.measure().equals(power)).findFirst().orElse(null);
        }
        check("fixture: the wires stand for the power card's date, read again (" + (card == null ? "no card" : Math.round(card.ahead().months()) + " months")
                        + "), so its plant takes none with it", card != null && BuildAdvice.maintained(g, wires, Map.of(), card.ahead()));
        check("fixture: the power card leads the automatic remit and its full order is fundable",
                card != null && AutoBuilder.remit(g, all).get(0).equals(power)
                        && g.quoteBuild(card.template(), card.count()).total < AutoBuilder.spendable(g)
                        && card.landSqFt() < g.getLandManager().getAvailableSqFt());
        if (card == null) return;
        double quoted = g.quoteBuild(card.template(), card.count()).months;
        WorksValue.PowerDates dates = new WorksValue.PowerDates(g, BuildAdvice.onSite(g, power));
        boolean closes = card.closes();
        for (double month : dates.frontier(quoted)) {
            boolean peak = month == dates.nextPeak(quoted);
            if (peak) {
                BuildAdvice.Ahead at = new BuildAdvice.Ahead(month, g.getBusinessInvestment().growthFactor(month), ab.getSlack());
                closes &= BuildAdvice.maintained(g, power, BuildAdvice.plus(dates.openBy(month), card.template(), card.count()), at);
            } else closes &= nativeUnserved(g, BuildAdvice.plus(dates.openBy(month), card.template(), card.count()), (int) month) == 0;
        }
        check(String.format("the actual %d-unit quote %.3f closes every native monthly frontier through peak %.0f; binding date %.0f belongs to it",
                        card.count(), quoted, (double) dates.nextPeak(quoted), card.ahead().months()),
                Double.compare(card.lead(), quoted) == 0 && dates.frontier(quoted).contains(card.ahead().months()) && closes);
        String cardValue = card.value().words();
        ab.setOn(true, null);
        quietly(() -> ab.pass(g));
        AutoBuilder.Step order = step(g, power);
        check("the card uses the player's automatic reserve and full-service target",
                card.ahead().slack() == ab.getSlack());
        check("the automatic path orders the card's exact building and count",
                order != null && order.ordered() == card.count() && order.building().equals(card.template().getName()));
        check("the automatic path records the exact whole-plan valuation displayed by the card",
                ab.powerValues().size() == 1
                        && ab.powerValues().get(0).equals(card.count() + " " + card.template().getName() + ": " + cardValue));
    }

    /** Native unserved kWh at a forecast calendar month, then restore the town's current dispatch. */
    static double nativeUnserved(Game g, Map<BuildingsTemplate, Long> added, int months) {
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        Map<BuildingsTemplate, Long> standing = new java.util.LinkedHashMap<>();
        for (BuildingsStacks stack : g.getBuildingManager().getStacksView())
            if (stack.getBuilding().getCategory() == BuildingType.ELECTRICITY && stack.getQuantity() > 0)
                standing.put(stack.getBuilding(), stack.getQuantity());
        double draw = u.getConsumption();
        BuildAdvice.Ahead at = new BuildAdvice.Ahead(months, g.getBusinessInvestment().growthFactor(months), 0);
        double forecast = BuildAdvice.supplyDemand(g, power, added, at)[1] / PowerDispatch.PLAN_PEAK_HOUR;
        try {
            u.setPlants(BuildAdvice.plus(standing, added));
            u.setCalendarMonth(() -> CityCalendar.monthOfYear(g.getMonth() + months));
            u.setWattsConsumption(forecast);
            u.updateEnergyRatio();
            double unservedKwh = 0;
            for (int half = 0; half < PowerDispatch.HALVES; half++)
                unservedKwh += u.getLatestMonth().unserved[half] * PowerDispatch.halfHours(half);
            return unservedKwh;
        } finally {
            u.setPlants(standing);
            u.setCalendarMonth(() -> CityCalendar.monthOfYear(g.getMonth()));
            u.setWattsConsumption(draw);
            u.updateEnergyRatio();
        }
    }

    /** interimPower()'s search for the fewest stations that close its gap stops here. */
    static final long MANY_STATIONS = 1_000;

    static void interimPower(Path root) {
        out.println("--- pending coal does not hide an earlier forecast power loss ---");
        Game g = town(root, "interim-power");
        // RES3: the section's two causes caused. It is a January section, its seasonal peaks counted from the town's month; ChildcareCheck.town's
        // depot loop takes three months more than the play it was written on, so the town reaches it in April and the peaks fall elsewhere: play on
        // to the next January. And one household to a door left the beds at 1.82 times the people, where the written trend of a quarter a year met
        // the cap at 1.198 (main's), so growth never reached the seasonal gap the section's control needs: the people scaled to main's cap.
        int toJanuary = (13 - CityCalendar.monthOfYear(g.getMonth())) % 12;
        if (toJanuary > 0) quietly(() -> g.simulateMonths(toJanuary));
        capGrowth(g, INTERIM_GROWTH_CAP);
        g.setCashForTest(1e14);
        quietly(() -> g.buildStack(g.getBuildingManager().getTemplateByName("Construction Depot"), 8, true));
        BuildingsTemplate coal = g.getBuildingManager().getTemplateByName("Coal Power Plant");
        BuildingsTemplate wind = g.getBuildingManager().getTemplateByName("Wind Farm");
        // THE FIXTURE CAUSES IT (PW1, PW3): PW1's advice credited a Wind Farm with its firm part only (PowerDispatch.WIND_FIRM, 0.33 of
        // its average, the calm peak), so wind built for the peak needed three times the farms, and over the twenty years coal was the
        // cheaper plan even opening later (under that credit, coal $193M against wind $285M on this town, the prevented loss $1.5M against
        // $1.8M). PW3's advice credits a farm at PowerDispatch.windCredit(share): WIND_PEAK_CREDIT (0.73) of its average, falling to a tenth
        // of that as the variable rows' share of the energy rises to CREDIT_HALF; WIND_FIRM is no longer read by it. The section is the
        // timing, not that price: the fixture's farm is built 1 / WIND_FIRM larger (three times the average), so the advice credits it
        // WIND_PEAK_CREDIT / WIND_FIRM (2.2) times the average the section was written against at no share, that average itself or more
        // while the share is under about 0.3, where PW1's credit was exactly that average at any share.
        wind.setProduction1(wind.getProduction1() / PowerDispatch.WIND_FIRM);
        // THE FIXTURE CAUSES IT (PW2): the section is the wind's timing against pending coal; the Oil-Fired Plant opens between
        // them (its 48 months to the wind's 36 and the coal's 60), and the pass ordered it. Dated past this town's year it is no
        // candidate; the founding's own oil-fired plant stands and runs as before. And PW2's refigure (spec-electricity 2.3) made
        // the coal plant cheaper a unit of power than the section was written against (776,914 of cash for 280,086, was 1,071,816
        // for 280,000) and the wind farm dearer (25,023 for 6,854, was 23,240 for 8,100): firm at its nameplate the farm's plan was
        // still 3% dearer than a second coal plant's here. The section is the timing, not that price, so the fixture's farm is
        // also priced at half.
        g.getBuildingManager().getTemplateByName("Oil-Fired Plant").setSince(2100);
        wind.setCashCost(wind.getCashCost() / 2);
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        AutoBuilder ab = g.getAutoBuilder();
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + LandManager.SQ_FT_PER_KM2 * 1_000);
        check("fixture: unrelated essential services already have their operating capacity",
                serveOtherEssentials(g, power));
        quietly(() -> g.buildStack(coal, 1, false));
        var people = g.getHistorySave().getPopulation();
        var months = g.getHistorySave().getMonth();
        people.clear(); months.clear();
        g.getBusinessInvestment().restorePopulationHistory(java.util.List.of());
        UtilitiesHandler utilities = g.getServicesManager().getUtilitiesHandler();
        utilities.setWattsConsumption(utilities.getProduction() * 1.1);
        Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, power);
        double first = Math.ceil(g.onSiteMonths(coal));
        double windLead = g.quoteBuild(wind, 1).months;
        check("fixture: constant physical power is short and pending coal covers the entire horizon, opening after wind",
                !BuildAdvice.maintained(g, power, Map.of(), BuildAdvice.NOW)
                        && BuildAdvice.maintained(g, power, site, BuildAdvice.NOW)
                        && Double.isFinite(first) && first < BuildAdvice.LIFE_MONTHS && windLead < first);
        WorksValue.Value value = WorksValue.of(g, power, site, wind, 1, g.getLandManager().getAvailableSqFt());
        check("wind prevents positive physical output loss before the pending coal opens", value.used() > 0 && value.avoided() > 0);
        long pop = g.getPopulationManager().getPopulation();
        for (int i = 0; i <= 12; i++) {
            people.add(Math.round(pop * (.8 + .2 * i / 12)));
            months.add(g.getMonth() - 12 + i);
        }
        g.getBusinessInvestment().restorePopulationHistory(people);
        double cap = growthCap(g, people);
        check(String.format("fixture: the section starts in January (month %d of the year) and the beds cap its growth at %.3f (%.0f beds over %d people), main's %.3f",
                        CityCalendar.monthOfYear(g.getMonth()), cap, g.getBusinessInvestment().reachablePopulation(), people.get(people.size() - 1),
                        INTERIM_GROWTH_CAP),
                CityCalendar.monthOfYear(g.getMonth()) == 1 && Math.abs(cap - INTERIM_GROWTH_CAP) < .01);
        // ...the draw a fifth inside the supply as the advice reads it (PW1: the calm peak over the firm supply).
        powerDrawAt(g, .8);
        serveGrid(g);
        check("fixture: power is covered now, its forecast is short before coal opens, and wind can open sooner",
                BuildAdvice.maintained(g, power, Map.of(), BuildAdvice.NOW)
                        && !BuildAdvice.maintained(g, power, Map.of(), BuildAdvice.opening(g, windLead, ab.getSlack()))
                        && BuildAdvice.maintained(g, power, site, BuildAdvice.NOW)
                        && Double.isFinite(first) && first < BuildAdvice.LIFE_MONTHS && windLead < first);

        WorksValue.PowerDates schedule = new WorksValue.PowerDates(g, site);
        int windPeak = schedule.nextPeak(windLead), firstShort = -1;
        for (int month = 0; month <= BuildAdvice.LIFE_MONTHS; month++)
            if (nativeUnserved(g, schedule.openBy(month), month) > 0) { firstShort = month; break; }
        BuildAdvice.Ahead peak = new BuildAdvice.Ahead(windPeak, g.getBusinessInvestment().growthFactor(windPeak), ab.getSlack());
        Map<BuildingsTemplate, Long> opened = schedule.openBy(windPeak);
        long[] windCount = BuildAdvice.count(g, power, opened, Map.of(wind, 1L), peak, BuildAdvice.reserveMost(g, wind, opened), true);
        double[] sd = BuildAdvice.supplyDemand(g, power, opened, peak);
        check(String.format("original control: no native physical shortage through %.0f months; next wind peak %d is reserve-only (supply %.0f, reserve %.0f), wind %d cannot close",
                        (double) BuildAdvice.LIFE_MONTHS, windPeak, sd[0], sd[1], windCount[0]),
                firstShort == -1 && sd[0] < sd[1] && windCount[1] == 0);

        // The fewest stations that close the gap, read as the pass will read it: before it. Its own orders move the town's draw (73 kW here), and
        // a count struck on the old draw is the fewest whole stations, so it can close it by less than that (62 kW on OX2's arrivals, 244 on
        // main's; until MKR2 the closing was read after, where main's margin alone covered the 73).
        BuildingsTemplate steam = g.getBuildingManager().getTemplateByName("Small Steam Station");
        long fewest = 1;
        while (fewest < MANY_STATIONS && !BuildAdvice.maintained(g, power, BuildAdvice.plus(opened, steam, fewest), peak)) fewest++;
        check(String.format("fixture: %d Small Steam Stations close the gap at wind's peak, read before the pass", fewest), fewest < MANY_STATIONS);
        ab.setOn(true, null);
        quietly(() -> ab.pass(g));
        AutoBuilder.Step order = step(g, power);
        check("the original seasonal reserve gap orders ordinary Steam which closes, ahead of the nonclosing wind (" + order + ")",
                order != null && order.ordered() > 0 && order.building().equals(steam.getName()) && order.wanted() >= fewest);
        BuildingsStacks pendingSteam = g.getBuildingManager().getStack(steam);
        if (pendingSteam == null || pendingSteam.getUnderConstruction() <= 0) return;
        double steamFirst = Math.ceil(g.getBuildingManager().siteUnitMonths(steam, 1, g.getBuildingOutputAtEveryPost()));
        var state = new com.google.gson.Gson().toJsonTree(ab.toState()).getAsJsonObject();
        var dates = state.has("pendingUntil") ? state.getAsJsonObject("pendingUntil") : null;
        double due = dates != null && dates.has(power.label()) ? dates.get(power.label()).getAsDouble() : Double.POSITIVE_INFINITY;
        check("the faster Steam brings the saved first-completion deadline forward from the coal quote",
                due <= g.getMonth() + steamFirst && due < g.getMonth() + first);
    }

    static void earlyWind(Path root) {
        out.println("--- native wind bridges a physical month before coal, with its next seasonal peak covered ---");
        Game g = town(root, "early-wind-native");
        g.setCashForTest(1e14);
        int retireYear = g.getBuildingManager().getTemplateByName("Small Steam Station").getUntil() + 1;
        int months = 12 * (retireYear - CityCalendar.yearOf(g.getMonth()));
        quietly(() -> g.simulateMonths(months));
        // RES3: the growth cap caused. One household to a door left the beds 1.60 times the people at the wind's opening, where the written
        // trend of a quarter a year met main's 1.094: five Wind Farms did not close the gap, five Diesel Stations did. The people are scaled
        // to main's cap, their workforce held.
        capGrowth(g, EARLY_WIND_GROWTH_CAP);
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate steam = bm.getTemplateByName("Small Steam Station"), wind = bm.getTemplateByName("Wind Farm");
        BuildingsTemplate diesel = bm.getTemplateByName("Diesel Station"), coal = bm.getTemplateByName("Coal Power Plant");
        check("new control reaches the native offered year after Steam retires; all ordinary eligible plants remain on the menu",
                CityCalendar.yearOf(g.getMonth()) == retireYear && !bm.isTemplateKnown(steam)
                        && bm.isTemplateKnown(wind) && bm.isTemplateKnown(diesel) && bm.isTemplateKnown(coal));
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + LandManager.SQ_FT_PER_KM2 * 1_000);
        // Real standing diesel, as in PowerPlanCheck's dear-running control: wind can save fuel as well as close the bridge.
        quietly(() -> { g.buildStack(bm.getTemplateByName("Construction Depot"), 8, true); g.buildStack(diesel, 10, true); });
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        check("new wind control has unrelated essential services in operation", serveOtherEssentials(g, power));
        AutoBuilder ab = g.getAutoBuilder();
        ab.setSlack(0, null);
        long pop = g.getPopulationManager().getPopulation();
        var people = g.getHistorySave().getPopulation();
        var historyMonths = g.getHistorySave().getMonth();
        people.clear(); historyMonths.clear();
        for (int i = 0; i <= 12; i++) {
            people.add(Math.round(pop * (.8 + .2 * i / 12)));
            historyMonths.add(g.getMonth() - 12 + i);
        }
        g.getBusinessInvestment().restorePopulationHistory(people);
        double cap = growthCap(g, people);
        check(String.format("fixture: the beds cap the town's growth at %.3f (%.0f beds over %d people), main's %.3f",
                        cap, g.getBusinessInvestment().reachablePopulation(), people.get(people.size() - 1), EARLY_WIND_GROWTH_CAP),
                Math.abs(cap - EARLY_WIND_GROWTH_CAP) < .01);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        double hi = 4 * u.getProduction(), lo = 0;
        u.setWattsConsumption(hi);
        serveGrid(g);
        double lead = g.quoteBuild(wind, 1).months;
        int opening = (int) Math.ceil(lead);
        double loss = .05 * wind.getProduction1() * PowerDispatch.MONTH_HOURS * PowerDispatch.BLOCK_HOURS[PowerDispatch.PEAK];
        // Cause a small genuine dispatch shortage at wind's native opening, independently of the planner's production arithmetic.
        for (int i = 0; i < 48; i++) {
            double mid = (lo + hi) / 2;
            u.setWattsConsumption(mid);
            if (nativeUnserved(g, Map.of(), opening) < loss) lo = mid; else hi = mid;
        }
        u.setWattsConsumption(hi);
        quietly(() -> g.buildStack(coal, 1, false));
        int peak = new WorksValue.PowerDates(g, BuildAdvice.onSite(g, power)).nextPeak(lead);
        // A real intermediate monthly gap, then coal before the next peak: the original reserve-only control stays above.
        PowerPlanCheck.dueIn(g, coal, (opening + peak) / 2.0);
        Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, power);
        WorksValue.PowerDates dates = new WorksValue.PowerDates(g, site);
        double coalFirst = bm.siteUnitMonths(coal, 1, g.getBuildingOutputAtEveryPost());
        int firstShort = -1;
        for (int month = 0; month <= peak; month++)
            if (nativeUnserved(g, dates.openBy(month), month) > 0) { firstShort = month; break; }
        check(String.format("new physical premise at absolute month %d: first native shortage +%d, wind +%d has %.0f unserved kWh; coal +%.3f opens before next peak +%d",
                        g.getMonth(), firstShort, opening, nativeUnserved(g, dates.openBy(opening), opening), coalFirst, peak),
                nativeUnserved(g, Map.of(), 0) == 0 && firstShort > 0 && opening < coalFirst && coalFirst <= peak
                        && nativeUnserved(g, dates.openBy(opening), opening) > 0 && dates.openBy(peak).getOrDefault(coal, 0L) == 1);
        // SW4: completed units shrink a group's cap. Keep wind's physical usefulness explicit while checking the chosen bridge on its own dates.
        double windLead = g.quoteBuild(wind, 1).months;
        int windOpening = (int) Math.ceil(windLead - 1e-9);
        double withWind = nativeUnserved(g, BuildAdvice.plus(dates.openBy(windOpening), wind, 1), windOpening);
        check(String.format("one eligible Wind Farm closes the native shortage before coal: +%.3f, unserved %.9f, planner fill %.4f/native %.4f",
                        windLead, withWind, BuildAdvice.staffing(wind, g.getPopulationManager().getJobFillRate()), u.plantFill(wind)),
                bm.isTemplateKnown(wind) && BuildAdvice.unit(g, power, wind) > 0 && windLead < coalFirst
                        && nativeUnserved(g, dates.openBy(windOpening), windOpening) > 0 && withWind == 0
                        && Math.abs(BuildAdvice.staffing(wind, g.getPopulationManager().getJobFillRate()) - u.plantFill(wind)) < 1e-9);
        check("the ordinary planner considers a wind option with positive fuel savings and net benefit",
                BuildAdvice.spreads(g, g.getLandManager().getAvailableSqFt(), java.util.Set.of()).stream()
                        .anyMatch(s -> s.template() == wind && s.saved() > 0 && s.net() > 0));
        BuildAdvice.Suggestion card = BuildAdvice.suggestFor(g, null, power, g.getCash(), g.getLandManager().getAvailableSqFt(), ab.getSlack());
        double chosenLead = card == null ? Double.NaN : g.quoteBuild(card.template(), card.count()).months;
        boolean early = Double.isFinite(chosenLead) && chosenLead > 0 && chosenLead < coalFirst;
        int chosenOpening = early ? (int) Math.ceil(chosenLead - 1e-9) : 0;
        double withChosen = card == null || !early ? Double.NaN
                : nativeUnserved(g, BuildAdvice.plus(dates.openBy(chosenOpening), card.template(), card.count()), chosenOpening);
        check(String.format("the chosen ordinary bridge closes its own native opening before coal: %s %d at +%.3f, unserved %.9f",
                        card == null ? "none" : card.template().getName(), card == null ? 0 : card.count(), chosenLead, withChosen),
                card != null && early && Math.abs(card.lead() - chosenLead) < 1e-9 && card.closes() && withChosen == 0
                        && card.value().used() > 0 && card.value().avoided() > 0);
        ab.setOn(true, null);
        quietly(() -> ab.pass(g));
        AutoBuilder.Step order = step(g, power);
        check("the automatic path orders the same physically closing bridge (" + order + ")",
                card != null && order != null && order.ordered() == card.count() && card.template().getName().equals(order.building()));
        Double due = ab.toState().pendingUntil.get(power.label());
        double firstChosen = card == null ? Double.NaN : bm.siteUnitMonths(card.template(), 1, g.getBuildingOutputAtEveryPost());
        check("the chosen bridge's first opening advances the saved pending deadline ahead of coal",
                due != null && Double.isFinite(firstChosen) && firstChosen > 0
                        && due <= g.getMonth() + Math.ceil(firstChosen - 1e-9) && due < g.getMonth() + Math.ceil(coalFirst));
    }

    static void waterAtCap(Path root) {
        out.println("--- pending fresh water at its cap cannot be called a closing plan ---");
        Game g = town(root, "water-at-cap");
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate fresh = bm.getTemplateByName("Water Treatment Plant");
        BuildingsTemplate desal = bm.getTemplateByName("Desalination Plant");
        BuildAdvice.Measure water = BuildAdvice.Measure.of(BuildAdvice.Kind.WATER);
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + LandManager.SQ_FT_PER_KM2 * 1_000);
        quietly(() -> g.buildStack(bm.getTemplateByName("Wind Farm"), 20, true));
        g.getServicesManager().updateJobFillRate(g.getPopulationManager().getJobFillRate());
        g.getServicesManager().updateServiceWages(g.getPopulationManager().getWagesPerType());
        g.getServicesManager().updateServices();
        u.setFreshCap(u.getFreshNameplate() * u.getAverageUtilityFill() * 1.25);
        quietly(() -> g.buildStack(fresh, 2, false));
        u.setBuildingWaterDraw(u.getFreshCap() * 2 + u.getBaseWaterProduction());
        u.updateWaterRatio();
        var site = BuildAdvice.onSite(g, water);
        double[] before = BuildAdvice.supplyDemand(g, water, site);
        double[] after = BuildAdvice.supplyDemand(g, water, BuildAdvice.plus(site, fresh, 1));
        check("fixture: pending fresh plants exhaust the cap, water remains short, and one more cannot reduce its shortage",
                before[0] < before[1] && after[0] - after[1] <= before[0] - before[1]
                        && BuildAdvice.unit(g, water, fresh) > 0);
        var skip = new java.util.HashSet<>(bm.getTemplates());
        skip.remove(fresh);
        BuildAdvice.Suggestion useless = BuildAdvice.suggestFor(g, null, water, g.getCash(),
                g.getLandManager().getAvailableSqFt(), g.getAutoBuilder().getSlack(), skip, true);
        check("the fresh-only path offers no zero-help order", useless == null);
        BuildAdvice.Suggestion useful = BuildAdvice.suggestFor(g, null, water, g.getCash(),
                g.getLandManager().getAvailableSqFt());
        check("the normal water card chooses desalination and its count closes the demand",
                useful != null && useful.template() == desal && useful.closes()
                        && BuildAdvice.maintained(g, water, BuildAdvice.plus(site, desal, useful.count()), useful.ahead()));
    }

    static void queuedPower(Path root) {
        out.println("--- priority work waits in front of the first pending plant ---");
        Game g = town(root, "queued-power");
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate coal = bm.getTemplateByName("Coal Power Plant");
        BuildingsTemplate wind = bm.getTemplateByName("Wind Farm");
        BuildingsTemplate road = bm.getTemplateByName("Paved Road");
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + LandManager.SQ_FT_PER_KM2 * 1_000);
        quietly(() -> g.buildStack(bm.getTemplateByName("Construction Depot"), 8, true));
        int roads = (int) Math.ceil(g.getBuildingOutputAtEveryPost() * (BuildAdvice.LIFE_MONTHS + 100)
                / road.getConstructionPoints());
        quietly(() -> {
            g.buildStack(wind, 1, false);
            g.buildStack(road, roads, false);
            g.buildStack(coal, 20, false);
        });
        bm.getControl().setOrder(java.util.List.of(ConstructionControl.keyOf(wind),
                ConstructionControl.keyOf(road), ConstructionControl.keyOf(coal)));
        g.getBusinessInvestment().restorePopulationHistory(java.util.List.of());
        g.getHistorySave().getPopulation().clear();
        g.getHistorySave().getMonth().clear();
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(u.getProduction() * 2);
        BuildingsStacks roadSite = bm.getStack(road);
        double ahead = (roadSite.getUnderConstruction() * (double) road.getConstructionPoints()
                - roadSite.getConstructionProgress()) / g.getBuildingOutputAtEveryPost();
        double lead = g.quoteBuild(wind, 1).months;
        check("fixture: even the whole yard needs more than the valued horizon to finish the priority roads before coal",
                Double.isFinite(ahead) && lead > 0 && lead + BuildAdvice.LIFE_MONTHS < ahead);
        double first = BuildAdvice.firstCompletion(g, power, Map.of(coal, 20L));
        check("the first coal quote retains the entire earlier priority delay", first >= ahead);
        double actual = WorksValue.avoided(g, power, BuildAdvice.onSite(g, power), Map.of(wind, 1L), lead);
        double withoutCoal = WorksValue.avoided(g, power, Map.of(wind, 1L), Map.of(wind, 1L), lead);
        check("coal that cannot open inside the horizon erases none of the earlier wind's physical benefit",
                withoutCoal > 0 && Math.abs(actual - withoutCoal) < 1e-9 * Math.max(1, withoutCoal));
    }

    static void shortPowerBenefit(Path root) {
        out.println("--- power delivered for fewer than six months still prevents lost work ---");
        Game g = town(root, "short-power-benefit");
        g.setCashForTest(1e14);
        quietly(() -> g.buildStack(g.getBuildingManager().getTemplateByName("Construction Depot"), 8, true));
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate coal = bm.getTemplateByName("Coal Power Plant");
        BuildingsTemplate wind = bm.getTemplateByName("Wind Farm");
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        g.setCashForTest(1e14);
        quietly(() -> g.buildStack(coal, 1, false));
        g.getHistorySave().getPopulation().clear();
        g.getHistorySave().getMonth().clear();
        g.getBusinessInvestment().restorePopulationHistory(java.util.List.of());
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        u.setWattsConsumption(u.getProduction() * 1.1);
        BuildingsStacks site = bm.getStack(coal);
        double lo = 0, hi = coal.getConstructionPoints();
        for (int i = 0; i < 60; i++) {
            double mid = (lo + hi) / 2;
            site.setConstructionProgress(mid);
            double gap = g.onSiteMonths(coal) - g.quoteBuild(wind, 1).months;
            if (gap > 3) lo = mid; else hi = mid;
        }
        site.setConstructionProgress((lo + hi) / 2);
        double lead = g.quoteBuild(wind, 1).months;
        double gap = g.onSiteMonths(coal) - lead;
        check("fixture: constant demand is short, coal will cover it, and wind opens between one and six months earlier",
                gap > 1 && gap < 6 && lead > 0 && Double.isFinite(lead)
                        && lead + gap < BuildAdvice.LIFE_MONTHS
                        && !BuildAdvice.maintained(g, power, Map.of(), BuildAdvice.NOW)
                        && BuildAdvice.maintained(g, power, Map.of(coal, 1L), BuildAdvice.NOW));
        WorksValue.Value value = WorksValue.of(g, power, Map.of(coal, 1L), wind, 1,
                g.getLandManager().getAvailableSqFt());
        check("the sub-six-month service window has positive relief and avoided output loss",
                value.used() > 0 && value.avoided() > 0);
    }

    static void pavingLead(Path root) {
        out.println("--- paving is sized to the final order's own opening ---");
        Game g = town(root, "paving-lead");
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate gravel = bm.getTemplateByName("Gravel Road");
        BuildAdvice.Measure streets = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + LandManager.SQ_FT_PER_KM2 * 1_000);
        quietly(() -> {
            g.buildStack(gravel, 20, true);
            g.buildStack(bm.getTemplateByName("House"), 1000, true);
            g.buildStack(bm.getTemplateByName("Construction Depot"), 30, true);
        });
        g.getServicesManager().updateInfrastructure();
        InfrastructureManager roads = g.getInfrastructureManager();
        double load = roads.getStreetCapacity() * .9;
        roads.setLoad(load);
        double[] traffic = new double[Traffic.values().length];
        traffic[Traffic.GOODS.ordinal()] = load;
        roads.setBreakdown(traffic);
        var history = new java.util.ArrayList<Long>();
        long pop = g.getPopulationManager().getPopulation();
        for (int i = 0; i < 12; i++) history.add(Math.round(pop * (.7 + .3 * i / 11)));
        g.getBusinessInvestment().restorePopulationHistory(history);
        var site = BuildAdvice.onSite(g, streets);
        var step = BuildAdvice.pavingStep(g);
        double slack = g.getAutoBuilder().getSlack();
        int today = 0;
        while (today < g.paveable() && !BuildAdvice.maintained(g, streets,
                BuildAdvice.times(site, step, today), new BuildAdvice.Ahead(0, 1, slack))) today++;
        var skip = new java.util.HashSet<>(bm.getTemplates());
        BuildAdvice.Suggestion plan = BuildAdvice.suggestFor(g, null, streets, g.getCash(), 0, slack, skip, false);
        check("fixture: paving is worth offering and the growing city needs more than its unprojected paving count",
                today > 0 && plan != null && plan.count() > today);
        if (plan == null) return;
        double finalLead = g.quotePave(plan.count()).months;
        check("the paving quote and projection both use the final count's complete opening",
                Math.abs(plan.lead() - finalLead) < 1e-9
                        && Math.abs(plan.ahead().months() - BuildAdvice.opening(g, finalLead, slack).months()) < 1e-9);
    }

    /**
     * The Construction Depots overduePending() stands (RES3): one household to a door left the town's builders 494 to 468 points a month
     * where main's made 723 to 747, and once the repairs of the roads on site jumped (328 to 713 points) they took all of it, so no site
     * output was left at the last pass (main's 35); 28 depots leave about 100, 24 left 49 and falling, 16 left none.
     */
    static final int PENDING_DEPOTS = 28;

    static void overduePending(Path root) throws Exception {
        out.println("--- pending capacity keeps its deadline through a real mid-construction save and load ---");
        Game g = town(root, "overdue-pending");
        AutoBuilder ab = g.getAutoBuilder();
        BuildingManager bm = g.getBuildingManager();
        // THE FIXTURE CAUSES IT (PW3): the pending capacity is firm, Diesel Stations (1910, 30 months) dated to this town's year: a wind
        // farm's credit falls as the variable rows' share rises (PowerDispatch.creditFall()), so no fleet of farms within CREDIT_HALF's
        // share (BuildAdvice.reserveMost(): the most the planner counts, past it a fleet adds only the credit floor's tenth) is firm kW
        // enough for a shortage this deep, as the line below shows (the Wind Farm of PW1's fixture counted a third of its average at any share).
        BuildingsTemplate wind = bm.getTemplateByName("Wind Farm");
        BuildingsTemplate fast = bm.getTemplateByName("Diesel Station");
        fast.setSince(CityCalendar.yearOf(g.getMonth()));
        BuildingsTemplate later = bm.getTemplateByName("Container Terminal");
        BuildingsTemplate ahead = bm.getTemplateByName("Oil-Fired Plant");
        g.setCashForTest(1e14);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt() + LandManager.SQ_FT_PER_KM2 * 1_000);
        quietly(() -> g.buildStack(bm.getTemplateByName("Construction Depot"), PENDING_DEPOTS, true));
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        // POWER ALONE IS SHORT (MED2, 2026-12-04). The town this section opens on had Streets 19% served and the Power grid 6% at its
        // month 40 on MED2's path, both ranked ahead of power, so the pass ordered 10 Gravel Roads and 59 Distribution Substations before
        // the plants; their work took the builders ahead of the diesels (the first opening from 3 months to 12), and the planner, reading
        // the diesels late, ordered 54 Small Steam Stations. Main's pass at that month ordered the oil plant alone. The other essentials
        // stand served before the draw is raised (serveOtherEssentials() updates the services, which reads the draw afresh), the wires
        // stand for the raised draw, and the depots make up the repairs of what was stood, as serveGrid() does. The streets stand as
        // Paved Roads, whose repairs are flat (BuildingsTemplate.repairsPerYearAt()), so the depots see all of them now: as Gravel Roads,
        // the first the essentials' helper finds, their repairs rose with the traffic to 1,719 points at the last pass against 1,277.
        double siteBefore = Math.max(1, g.getBuildingOutputAtEveryPost());
        BuildAdvice.Measure streets = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        BuildingsTemplate paved = bm.getTemplateByName("Paved Road");
        long pavedRoads = BuildAdvice.maintained(g, streets, Map.of(), BuildAdvice.NOW) ? 0
                : BuildAdvice.count(g, streets, Map.of(), Map.of(paved, 1L), BuildAdvice.NOW, BuildAdvice.MOST, true)[0];
        if (pavedRoads > 0) quietly(() -> g.buildStack(paved, pavedRoads, true));
        boolean othersServed = serveOtherEssentials(g, power);
        UtilitiesHandler utilities = g.getServicesManager().getUtilitiesHandler();
        utilities.setWattsConsumption(utilities.getProduction() * 1.2);
        BuildAdvice.Measure gridNow = BuildAdvice.Measure.of(BuildAdvice.Kind.GRID);
        if (!BuildAdvice.maintained(g, gridNow, Map.of(), BuildAdvice.NOW))
            SubstationCheck.wiresFor(g, BuildAdvice.supplyDemand(g, gridNow, Map.of(), BuildAdvice.NOW)[1]);
        for (int n = 0; n < 64 && g.getBuildingOutputAtEveryPost() < siteBefore; n++)
            bm.addStack(bm.getTemplateByName("Construction Depot"), 1, true);
        check("fixture: every essential service but Power has its operating capacity at the raised draw, so the pass's work is power's alone",
                othersServed && AutoBuilder.remit(g, CityNeeds.measure(g, CityNeeds.PLAIN)).stream()
                        .filter(m -> !m.equals(power) && AutoBuilder.essential(m))
                        .allMatch(m -> BuildAdvice.maintained(g, m, Map.of(), BuildAdvice.NOW)));
        check("fixture: ...and the town keeps its construction output after the repairs of what was stood",
                g.getBuildingOutputAtEveryPost() >= siteBefore);
        check("fixture: the wires' law is held off for this section (AutoBuilder.wiresOffForTest, main())", AutoBuilder.wiresOffForTest);
        // ...Diesel Stations pending twice what covers it (PW1 queued a hundred Wind Farms' firm kW): the advice's own count for this
        // shortage at the builder's slack (BuildAdvice.count()), twice over, so the pending site covers each candidate's later
        // opening through the deadline (a quarter more did not: five more were ordered two months on, the planner's own reading).
        BuildAdvice.Ahead slackNow = BuildAdvice.opening(g, 0, ab.getSlack());
        double[] short0 = BuildAdvice.supplyDemand(g, power, Map.of(), slackNow);
        double windBest = 0;
        long fleetMost = BuildAdvice.reserveMost(g, wind, Map.of());
        for (long n = 1; n <= fleetMost; n++)
            windBest = Math.max(windBest, BuildAdvice.supplyDemand(g, power, Map.of(wind, n), slackNow)[0] - short0[0]);
        check(String.format("fixture: no fleet of Wind Farms within CREDIT_HALF's share (reserveMost(): %d farms) covers this shortage, so the pending capacity is firm (the most firm kW a fleet adds %.0f, the gap %.0f)",
                fleetMost, windBest, short0[1] - short0[0]), short0[1] - short0[0] > windBest);
        long[] covers = BuildAdvice.count(g, power, Map.of(), Map.of(fast, 1L), slackNow, BuildAdvice.MOST, true);
        long farms = 2 * covers[0];
        quietly(() -> g.buildStack(fast, farms, false));
        double first = Math.ceil(bm.siteUnitMonths(fast, 1, g.getBuildingOutputAtEveryPost()));
        int began = g.getMonth();
        check("fixture: operating power is short, pending diesel covers it (" + farms + " stations, the advice's count " + covers[0]
                        + "), and the first completion is quoted within three years",
                covers[1] == 1 && !BuildAdvice.maintained(g, power, Map.of(), BuildAdvice.NOW)
                        && BuildAdvice.maintained(g, power, BuildAdvice.onSite(g, power), BuildAdvice.opening(g, 0, ab.getSlack()))
                        && Double.isFinite(first) && first > 0 && first <= 36);
        if (!Double.isFinite(first) || first <= 0 || first > 36) return;
        ab.setOn(true, null);
        quietly(() -> ab.pass(g));
        AutoBuilder.Step held = step(g, power);
        check("pending capacity covers the shortage before its quoted deadline ("
                        + (held == null ? "no step" : held.outcome() + ", " + held.ordered() + " " + held.building()) + ")",
                held != null && held.outcome() == AutoBuilder.Outcome.AHEAD);
        // FC2, 2026-11-23: the work that stands before the pending plants was ten thousand Paved Roads. On FC2's path the foreign crews took them
        // (505 roads finished in the first month), and the repairs of the roads that stood outran the builders: 347 points of repairs
        // at the order, 3,707 a month on, 12,893 at the pass past the deadline, against a site output of 726 a month that was 0 by the
        // next month, so that pass held the Coal Power Plant "the builders have no site output to build them" and ordered no power. It is one
        // Container Terminal now, the dearest single building (829,800 points): one unit, which neither the home builders nor the
        // crews abroad finish in the months compared, so nothing finishes to be repaired and the builders keep their site output.
        quietly(() -> g.buildStack(later, 1, false));
        // PW3 (★Q, 2026-11-24): past the deadline the planner counts each pending plant from its revised opening and orders more only where
        // a candidate opens before the plants it needs. A unit of the diesels' own site is quoted behind every diesel on it, and a new site
        // at the bottom of the order, behind the terminal too, so with the terminal alone ahead of the diesels no candidate opened before
        // them, nothing was short at its own opening, and the late order was never placed. One Oil-Fired Plant stands ahead of the terminal
        // too: a part of the reserve (86 MW against a gap of more than three times that) that opens long before the diesels do, whose site
        // a candidate of its kind joins and opens with, short at that opening because no diesel is open yet. The diesels still queue
        // behind the terminal, so FC2's reason for it stands: the oil plant is one unit too, and it does not finish in the months compared.
        quietly(() -> g.buildStack(ahead, 1, false));
        bm.getControl().setOrder(java.util.List.of(ConstructionControl.keyOf(ahead), ConstructionControl.keyOf(later), ConstructionControl.keyOf(fast)));
        double aheadLead = g.quoteBuild(ahead, 1).months, firstDiesel = bm.siteUnitMonths(fast, 1, g.getBuildingOutputAtEveryPost());
        check(String.format("fixture: a candidate opens before the first pending diesel and is short at its own opening (%s %.0f months, the first diesel %.0f)",
                        ahead.getName(), aheadLead, firstDiesel),
                aheadLead < firstDiesel && !BuildAdvice.maintained(g, power,
                        WorksValue.openBy(g, BuildAdvice.onSite(g, power), aheadLead), BuildAdvice.opening(g, aheadLead, ab.getSlack())));
        int oldCheckpoint = began + Math.max(1, (int) first / 2), reloadAt = oldCheckpoint;
        var earlyOrders = new java.util.ArrayList<String>();
        boolean[] early = {false}, late = {false};
        installPendingProbe(g, power, began, first, oldCheckpoint, false, earlyOrders, early, late, new boolean[] {true});
        quietly(() -> g.simulateMonths(reloadAt - g.getMonth()));
        g.autoBuildProbeForTest = null;
        check("the original city reaches its unchanged mid-construction save month", g.getMonth() == reloadAt);
        if (g.getMonth() != reloadAt) return;
        check("the native additional Oil order precedes the original checkpoint (" + earlyOrders + ")",
                early[0] && earlyOrders.stream().anyMatch(o -> o.split("\\|")[1].equals(power.label())));
        boolean[] saved = {false};
        quietly(() -> saved[0] = g.saveGame(10, "HW1 pending deadline twin").ok);
        GameFiles copied = new GameFiles(root.resolve("overdue-loaded"), root.resolve("overdue-loaded-no-legacy"));
        try (var paths = java.nio.file.Files.walk(g.getGameFiles().getDirectory())) {
            for (Path from : paths.toList()) {
                Path to = copied.getDirectory().resolve(g.getGameFiles().getDirectory().relativize(from));
                if (java.nio.file.Files.isDirectory(from)) java.nio.file.Files.createDirectories(to);
                else java.nio.file.Files.copy(from, to, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        }
        Double savedDeadline = ab.toState().pendingUntil.get(power.label());
        var originalOrders = new java.util.ArrayList<String>();
        var loadedOrders = new java.util.ArrayList<String>();
        boolean[] stayedShort = {true};
        installPendingProbe(g, power, began, first, oldCheckpoint, true, originalOrders, new boolean[1], late, stayedShort);
        boolean advanced = true;
        int remaining = began + (int) first + 2 - g.getMonth();
        for (int i = 0; i < remaining; i++) {
            int month = g.getMonth();
            quietly(() -> g.simulateMonths(1));
            if (g.getMonth() != month + 1) { advanced = false; break; }
        }
        // Replay the frozen checkpoint in its own files after the unbroken run.
        // AutoBuildCheck.loaded() pins an external rate for its own fixture.
        // Both cities here keep the ordinary floating-rate path.
        Game loaded = new Game(copied);
        if (g.isOnLiterals()) loaded.playOnLiterals();
        quietly(() -> loaded.loadGameSave(10));
        // ChildcareCheck.town's sector holds are deliberately unsaved fixture controls.
        for (Sector sector : g.getSectors().all())
            if (g.getBusinessInvestment().isHeld(sector.key()))
                loaded.getBusinessInvestment().holdSector(sector.key());
        // ...and this fixture's own lever (PW3), the Diesel Station dated to the town's year: a template's date is the catalogue's, which no save carries.
        loaded.getBuildingManager().getTemplateByName(fast.getName()).setSince(fast.getSince());
        check("the mid-construction scratch save loaded through DataSave with its original pending date",
                saved[0] && loaded.getLoadFailure() == null && loaded.getMonth() == reloadAt
                        && savedDeadline != null
                        && savedDeadline.equals(loaded.getAutoBuilder().toState().pendingUntil.get(power.label())));
        installPendingProbe(loaded, power, began, first, oldCheckpoint, true, loadedOrders, new boolean[1], new boolean[1], new boolean[] {true});
        for (int i = 0; i < remaining; i++) {
            int month = loaded.getMonth();
            quietly(() -> loaded.simulateMonths(1));
            if (loaded.getMonth() != month + 1) { advanced = false; break; }
        }
        check("both scratch timelines advance every compared month", advanced && loaded.getMonth() == g.getMonth());
        g.autoBuildProbeForTest = null;
        loaded.autoBuildProbeForTest = null;
        check("fixture: later priority work kept operating power short throughout the original deadline", stayedShort[0]);
        check(String.format("fixture: the %d depots' builders make %d points a month at the last pass against the repairs' %.0f, a site output of %d",
                        bm.getQuantity(bm.getTemplateByName("Construction Depot").getId()), g.getConstructionOutputAtEveryPost(), g.getMaintenancePoints(),
                        g.getBuildingOutputAtEveryPost()),
                g.getConstructionOutputAtEveryPost() > g.getMaintenancePoints() && g.getBuildingOutputAtEveryPost() > 0);
        check("fixture: the later priority work finished nothing, so the repairs left the builders a site output at the last pass",
                bm.getStack(later).getQuantity() == 0 && bm.getStack(later).getUnderConstruction() == 1
                        && g.getBuildingOutputAtEveryPost() > 0);
        check("the persistent post-checkpoint industrial load causes a further real power order (" + originalOrders + ")",
                originalOrders.stream().anyMatch(o -> o.split("\\|")[1].equals(power.label())));
        check("...and the plant it orders is the one that opens before the diesels (" + ahead.getName() + ": " + originalOrders + ")",
                !originalOrders.isEmpty() && originalOrders.stream().map(o -> o.split("\\|"))
                        .filter(o -> o[1].equals(power.label())).allMatch(o -> o[2].equals(ahead.getName())));
        check("the real loaded city and its unbroken twin place the same later automatic orders, one by one ("
                        + originalOrders + " against " + loadedOrders + ")",
                !originalOrders.isEmpty() && originalOrders.equals(loadedOrders));
    }

    static void installPendingProbe(Game g, BuildAdvice.Measure power, int began, double first, int oldCheckpoint, boolean postNeed,
            java.util.List<String> orders, boolean[] early, boolean[] late, boolean[] stayedShort) {
        g.autoBuildProbeForTest = after -> {
            if (!after) {
                if (g.getMonth() < oldCheckpoint) return;
                if (postNeed && g.getMonth() == oldCheckpoint + 1) {
                    BuildingManager bm = g.getBuildingManager();
                    BuildingsTemplate mill = bm.getTemplate(ham.citybuildersim.sectors.HeavyIndustry.LARGE_MINI_MILL);
                    quietly(() -> g.buildStack(mill, 1, false));
                    bm.getControl().setOrder(java.util.List.of(ConstructionControl.keyOf(mill),
                            ConstructionControl.keyOf(bm.getTemplateByName("Oil-Fired Plant")),
                            ConstructionControl.keyOf(bm.getTemplateByName("Container Terminal")),
                            ConstructionControl.keyOf(bm.getTemplateByName("Diesel Station"))));
                    PowerPlanCheck.dueIn(g, mill, first + 2);
                    double loadAt = Math.ceil(bm.siteUnitMonths(mill, 1, g.getBuildingOutputAtEveryPost()));
                    check(String.format("new persistent native industrial need at m%d: mill opens +%.0f, adds %.0f kW; no load the month before",
                                    g.getMonth(), loadAt, WorksValue.pendingPowerLoad(g, loadAt)),
                            loadAt > 0 && WorksValue.pendingPowerLoad(g, loadAt) > 0 && WorksValue.pendingPowerLoad(g, loadAt - 1) == 0);
                }
                UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
                u.setWattsConsumption(u.getProduction() * 1.2);
                long people = g.getPopulationManager().getPopulation();
                g.getBusinessInvestment().restorePopulationHistory(java.util.List.of(people, people));
                return;
            }
            if (g.getMonth() >= oldCheckpoint)
                stayedShort[0] &= !BuildAdvice.maintained(g, power, Map.of(), BuildAdvice.NOW);
            if (g.getMonth() == oldCheckpoint) {
                BuildingsTemplate oil = g.getBuildingManager().getTemplateByName("Oil-Fired Plant");
                BuildingsTemplate diesel = g.getBuildingManager().getTemplateByName("Diesel Station");
                Map<BuildingsTemplate, Long> site = BuildAdvice.onSite(g, power);
                WorksValue.PowerDates dates = new WorksValue.PowerDates(g, site);
                int peak = dates.nextPeak(g.quoteBuild(oil, 1).months);
                Map<BuildingsTemplate, Long> opened = dates.openBy(peak);
                BuildAdvice.Ahead at = new BuildAdvice.Ahead(peak, g.getBusinessInvestment().growthFactor(peak), g.getAutoBuilder().getSlack());
                double[] sd = BuildAdvice.supplyDemand(g, power, opened, at);
                AutoBuilder.Step order = step(g, power);
                check(String.format("original checkpoint m%d: Oil %d/Diesel %d pending; peak +%d counts Oil %d/Diesel %d, supply %.0f >= reserve %.0f, no extra order",
                                g.getMonth(), site.getOrDefault(oil, 0L), site.getOrDefault(diesel, 0L), peak,
                                opened.getOrDefault(oil, 0L), opened.getOrDefault(diesel, 0L), sd[0], sd[1]),
                        site.getOrDefault(oil, 0L) > 1 && opened.getOrDefault(oil, 0L).equals(site.get(oil))
                                && opened.getOrDefault(diesel, 0L) == 0 && sd[0] >= sd[1]
                                && (order == null || order.ordered() == 0));
            }
            for (AutoBuilder.Step order : g.getAutoBuilder().steps()) if (order.ordered() > 0) {
                orders.add(g.getMonth() + "|" + order.measure().label() + "|" + order.building() + "|" + order.wanted()
                        + "|" + order.ordered() + "|" + order.cut());
                if (!order.measure().equals(power)) continue;
                BuildingsTemplate t = g.getBuildingManager().getTemplateByName(order.building());
                double own = g.getBuildingManager().siteUnitMonths(t,
                        g.getBuildingManager().getStack(t).getUnderConstruction(), g.getBuildingOutputAtEveryPost());
                BuildingsTemplate diesel = g.getBuildingManager().getTemplateByName("Diesel Station");
                double pending = g.getBuildingManager().siteUnitMonths(diesel, 1, g.getBuildingOutputAtEveryPost());
                check(String.format("native added power at m%d: %d %s; last Oil opens +%.3f, first pending Diesel +%.3f",
                                g.getMonth(), order.ordered(), order.building(), own, pending), own < pending);
                if (g.getMonth() <= began + first) early[0] = true;
                else late[0] = true;
            }
        };
    }

    /** The first-work share at the quote, with no invented growth for a young, shrinking or housing-bound town (SW3). */
    static void firstWorkOpening(Path root) {
        out.println("--- the first-work share at opening: the trend, young towns and its housing bound (SW3) ---");
        Game g = WaterStaffCheck.openingTown(root, "sw3-warrant");
        BuildingsTemplate plant = WaterStaffCheck.plant(g);
        BuildAdvice.Measure water = WaterStaffCheck.WATER;
        double today = BuildAdvice.supplyDemand(g, water, Map.of())[1];
        double threshold = BuildAdvice.FIRST_WORK_SHARE * BuildAdvice.built(g, water, plant);
        double lead = g.quoteBuild(plant, 1).months;
        BusinessInvestment trend = g.getBusinessInvestment();
        long p = g.getPopulationManager().getPopulation();
        check("fixture: demand below the share now and above it by the finite quote",
                today < threshold && today * trend.growthFactor(lead) > threshold && Double.isFinite(lead) && lead > 0);
        check("one observed interval is enough for an opening warrant", BuildAdvice.warranted(g, water));
        java.util.List<java.util.List<Long>> histories = java.util.List.of(java.util.List.of(), java.util.List.of(p),
                java.util.List.of(p, p), java.util.List.of(p * 2, p), java.util.List.of(0L, 0L));
        for (java.util.List<Long> history : histories) {
            trend.restorePopulationHistory(history);
            check("no invented growth from history " + history, trend.growthFactor(lead) == 1 && !BuildAdvice.warranted(g, water));
        }
        long full = Math.round(trend.reachablePopulation());
        trend.restorePopulationHistory(java.util.List.of(full / 2, full));
        check("a rising trend cannot warrant demand beyond its housing", trend.growthFactor(lead) == 1 && !BuildAdvice.warranted(g, water));
        trend.restorePopulationHistory(java.util.List.of(p / 2, p));
        double bound = Math.max(1, trend.reachablePopulation() / p);
        check("even a very long quote has finite growth, bounded by housing",
                Double.isFinite(trend.growthFactor(Double.MAX_VALUE)) && trend.growthFactor(Double.MAX_VALUE) == bound);
        double horizon = BusinessInvestment.horizonFor(lead);
        long increase = Math.round(p * (threshold / today - 1) / (lead + horizon / 2));
        trend.restorePopulationHistory(java.util.List.of(p - increase, p));
        double quotedDemand = today * trend.growthFactor(lead), laterDemand = today * trend.growthFactor(lead + horizon);
        check("fixture: demand crosses the share after the quote, within the advice's extra horizon",
                quotedDemand < threshold && laterDemand > threshold);
        double slack = g.getAutoBuilder().getSlack();
        g.getAutoBuilder().setSlack(0, null);
        check("the first-work warrant does not borrow the advice's extra horizon", !BuildAdvice.warranted(g, water));
        g.getAutoBuilder().setSlack(1, null);
        check("...or the player's slack", !BuildAdvice.warranted(g, water));
        g.getAutoBuilder().setSlack(slack, null);
    }

    public static void main(String[] args) throws Exception {
        Path root = TempDirs.create("essential-works");
        highways(root, true);
        highways(root, false);
        anticipateHighway(root);
        firstWorkOpening(root);
        schoolsAndPolice(root);
        lostOutput(root);
        scarceCash(root);
        professionalDemand(root);
        pendingIndustrialLoad(root);
        interimCare(root);
        stagedCosts(root);
        completeRunning(root);
        currentLossPriority(root);
        fundingPriority(root, false);
        fundingPriority(root, true);
        filledPostCosts(root);
        cappedCare(root);
        adviceParity(root);
        // PW9-G (REV-PW9-G 6): this section's question is power's pending deadline through a save and a load, and FC2's site output at its
        // last pass; the wires' law is PowerWiresCheck's. On the founding wires the law held its Oil-Fired Plant for wires that could not open
        // by its date, and wired for the town's forecast (serveGrid()) it stood three Substations, whose 333 points of repairs took the whole
        // site output its FC2 lines stand on, the 28 depots' builders capped by their staff at about 876 points. So the law is held off here,
        // and the section runs as on 0.9.218.
        AutoBuilder.wiresOffForTest = true;
        try {
            overduePending(root);
        } finally {
            AutoBuilder.wiresOffForTest = false;
        }
        interimPower(root);
        earlyWind(root);
        waterAtCap(root);
        queuedPower(root);
        shortPowerBenefit(root);
        pavingLead(root);
        out.println(fails == 0 ? "All checks passed." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
