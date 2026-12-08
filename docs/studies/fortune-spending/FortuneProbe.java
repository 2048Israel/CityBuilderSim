package ham.citybuildersim;

import java.io.PrintStream;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

/** Exact plan observations and paid flows; no cash or model state is changed. */
public final class FortuneProbe {
    static final Map<Household, double[]> plans = new IdentityHashMap<>();
    static final Map<Household, Double> paidWealth = new IdentityHashMap<>();
    static double paidWealthTotal, paidTotal, altMealUnits, nativeMealUnits, quotePrice;
    static boolean quoting;
    static PrintStream csv;
    static void clearPlans() {
        plans.clear(); paidWealth.clear();
        paidWealthTotal = paidTotal = altMealUnits = nativeMealUnits = quotePrice = 0;
    }
    static void plan(Household c, double wealth, double surplus) {
        plans.put(c, new double[]{wealth, surplus, c.households});
    }
    static void paid(Household c, double bill) {
        double[] p = plans.get(c);
        if (p == null) throw new AssertionError("paid cell has no observed plan");
        double share = Math.min(1, Math.max(0, p[0] / Math.max(1e-300, c.luxuryWant)));
        double wealthBill = bill * share;
        paidWealth.merge(c, wealthBill, Double::sum);
        paidWealthTotal += wealthBill; paidTotal += bill;
    }
    /** Quote-only meals arm: cut frees the same paid cash, original gates and cap decide. */
    static void mealQuote(HouseholdBalance hb, double price) {
        if (quoting) return;
        quoting = true;
        Map<Household,double[]> restore = new IdentityHashMap<>();
        try {
            nativeMealUnits = hb.mealsWanted(price);
            for (Household c : hb.cells()) {
                if (c.isEmpty()) continue;
                restore.put(c, new double[]{c.mealWant, c.savings});
                double[] p = plans.get(c);
                if (p != null) c.mealWant += .6 * p[0];
                c.savings += .6 * paidWealth.getOrDefault(c, 0.) / c.households;
            }
            altMealUnits = hb.mealsWanted(price);
            quotePrice = price;
        } finally {
            restore.forEach((c, values) -> { c.mealWant = values[0]; c.savings = values[1]; });
            quoting = false;
        }
    }
    static void month(Game g) {
        try {
            if (csv == null) {
                csv = new PrintStream(System.getProperty("fortune.out"));
                csv.println("month,gdp,consumption,goods,housing,government,investment,netExports,dpi,cashSpend,luxSpend,luxWant,wealthPlan,surplusPlan,mealWant,mealDemandValue,mealSpend,mealPrice,mealsWanted,mealsServed,bookNetWorth,spendingBaseClose,people,luxRevenue,luxInputs,luxPayroll,luxWorkers,luxPosts,luxLanded,luxPrice,mealCoverage,mealWorkers,mealPosts,planCells,households,paidWealth,paidObserved,altMealUnits,nativeMealUnits,quotePrice,healthCost,educationCost,transitCost,healthFees,educationFees,transitFares,poolResidual,poolRelative,householdResidual,householdRelative");
            }
            HouseholdBalance hb = g.getHouseholdBalance();
            double wealth = 0, surplus = 0, meals = 0, luxury = 0, base = 0, households = 0;
            java.lang.reflect.Field fxField = HouseholdBalance.class.getDeclaredField("localPerUsd");
            fxField.setAccessible(true);
            double fx = fxField.getDouble(hb);
            for (Household c : hb.cells()) {
                if (c.isEmpty()) continue;
                double[] p = plans.get(c);
                if (p != null) { wealth += p[0] * p[2]; surplus += p[1] * p[2]; }
                meals += c.mealWant * c.households;
                luxury += c.luxuryWant * c.households;
                households += c.households;
                base += Math.max(0, c.savings + c.abroad * Math.max(0, fx)
                        + c.paper * Math.max(0, hb.getPaperRatio())
                        + c.bonds() * Math.max(0, hb.getBondRatio()) - c.debt) * c.households;
            }
            NationalAccounts n = g.getEconomyManager().getNationalAccounts();
            HouseholdAccounts h = g.getHouseholds();
            var lr = g.getSectors().luxuryRetail();
            var b = g.getSectorBooks().get(lr);
            var restaurants = g.getSectors().restaurants();
            double coverage = restaurants.seats();
            double[] values = {g.getMonth(), n.getGdp(), n.getConsumption(), n.getConsumptionGoods(),
                    n.getConsumptionHousing(), n.getGovernment(), n.getInvestment(), n.getNetExports(),
                    h.getDisposableIncome(), h.getSpending(), g.getLuxurySpend(), luxury, wealth, surplus,
                    meals, g.getMealsWanted() * g.getMealPrice(), g.getMealSpend(), g.getMealPrice(),
                    g.getMealsWanted(), g.getMealsServed(), hb.totalNetWorth(), base,
                    g.getPopulationManager().getPopulation(), b.revenue(), b.inputs(), b.payroll(),
                    lr.getWorkers(), lr.getPostsOffered(), lr.getLanded(), g.getLuxuryPrice(),
                    coverage, restaurants.getWorkers(), restaurants.getPostsOffered(), plans.size(), households,
                    paidWealthTotal, paidTotal, altMealUnits, nativeMealUnits, quotePrice,
                    n.getHealthSpending(), n.getEducationSpending(), n.getTransitSpending(),
                    n.getHealthFees(), n.getEducationFees(), n.getTransitFares(),
                    g.getLastMoneyAudit().residual, g.getLastMoneyAudit().relative(),
                    g.getLastHouseholdsAudit().residual, g.getLastHouseholdsAudit().relative()};
            for (int i = 0; i < values.length; i++) {
                if (i > 0) csv.print(',');
                csv.printf(Locale.ROOT, "%.17g", values[i]);
            }
            csv.println(); csv.flush();
        } catch (ReflectiveOperationException | java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }
    static void close() { if (csv != null) csv.close(); }
}
