package ham.citybuildersim;

/** Observation wrapper around main's actual player, outside the game. */
public final class FortuneRun {
    static Game primary;
    static int last = -1;
    static final int END = Integer.getInteger("fortune.months", 2400);
    static final class Finished extends RuntimeException { }

    public static void main(String[] args) throws Exception {
        if (!Boolean.getBoolean("fortune.observe"))
            throw new IllegalArgumentException("enable -Dfortune.observe=true");
        java.nio.file.Path output = java.nio.file.Path.of(System.getProperty("fortune.out"));
        java.nio.file.Files.writeString(output.getParent().resolve("model-constants.json"),
                "{\"moneyCent\":" + MoneyAudit.CENT
                + ",\"wealthMonthly\":" + HouseholdBalance.WEALTH_SPENT_A_MONTH
                + ",\"mealWealthShare\":" + HouseholdBalance.MEAL_SHARE_OF_WEALTH
                + ",\"luxurySurplusShare\":" + HouseholdBalance.LUXURY_SHARE_OF_SURPLUS
                + ",\"mealSurplusShare\":" + HouseholdBalance.MEAL_SHARE_OF_SURPLUS
                + ",\"mealAppetiteShare\":" + HouseholdBalance.MOST_MEALS_EATEN_OUT + "}\n");
        LongPlaytest.primaryCreated = g -> primary = g;
        LongPlaytest.passiveObserver = (g, before) -> {
            if (g != primary) return;
            if (before) FortuneProbe.clearPlans();
            else if (g.getMonth() > last) {
                last = g.getMonth();
                FortuneProbe.month(g);
                if (last >= END) throw new Finished();
            }
        };
        try { LongPlaytest.main(args); }
        catch (IllegalStateException e) {
            if (!(e.getCause() instanceof Finished)) throw e;
        }
        FortuneProbe.close();
        if (last < END) throw new AssertionError("run stopped before requested month: " + last);
    }
}
