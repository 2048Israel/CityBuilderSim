package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * The test player's annual wealth policy: both directions, boundaries, caps, the first eligible January and the actual skip/reload path.
 *
 * WHY (GV1/GV2). The study's December modulo missed January's newly opened levers (R0's dates; since OP1 every lever is open from the
 * founding, and the player's first move is month 13's), and a driver that only reviewed its skip's endpoint
 * could cross years without ever reviewing policy. The fixtures cause each balance directly; the last section plays through two actual
 * Januaries, saving and loading between them, and counts how often taxes really move. Every city and its slot 10 live in scratch data.
 * Since YTR1 (folded into PW8) the player reads the treasury's own position, and a section causes the three readings that misled it:
 * a full vault over a broke treasury, a rich fund over a treasury short of a month's cash, and the rescue's warrants struck at a floor price,
 * which since FWR1 are capped and diluted, so the player reads them as Government > Overview does.
 */
public final class GovernmentPlayerCheck {
    private static final PrintStream out = System.out;
    private static int fails;

    private static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.println(label + (ok ? " OK" : " FAIL"));
    }

    private static void same(String label, double actual, double expected) {
        boolean ok = Double.isFinite(actual) && Math.abs(actual - expected) < 1e-10;
        if (!ok) fails++;
        out.printf("%s %.12g expected %.12g %s%n", label, actual, expected, ok ? "OK" : "FAIL");
    }

    private static Game city(String label) {
        return new Game(GameFiles.scratch(label));
    }

    /** A fixture's date, set on the city as its month (the policy hears no month since OP1). */
    private static void at(Game g, int month) throws ReflectiveOperationException {
        Field field = Game.class.getDeclaredField("month");
        field.setAccessible(true);
        field.setInt(g, month);
    }

    private static void history(Game g, int count, double revenue) throws ReflectiveOperationException {
        int through = g.getMonth();
        HistorySave history = historyThrough(g, count, revenue, through);
        check("fixture revenue dates end at actual city month " + through,
                history.months() == count && history.getMonth().get(0) == through - count + 1
                        && history.getMonth().get(count - 1) == through);
        if (count < GovernmentView.REVENUE_MONTHS)
            check("fixture's short revenue history remains unavailable", Double.isNaN(GovernmentView.of(g).annualRevenue()));
        else same("fixture's dated annual revenue", GovernmentView.of(g).annualRevenue(), GovernmentView.REVENUE_MONTHS * revenue);
    }

    /** Explicit dates also permit the founding's intentional future-history negative control. */
    private static HistorySave historyThrough(Game g, int count, double revenue, int through) throws ReflectiveOperationException {
        HistorySave history = new HistorySave();
        for (int m = through - count + 1; m <= through; m++) history.appendMonth(m, name -> name.equals("revenue") ? revenue : 0);
        Field field = Game.class.getDeclaredField("historySave");
        field.setAccessible(true);
        field.set(g, history);
        return history;
    }

    /** The treasury's cash set so the player's own position (GovernmentPlayer.positionYears(), YTR1) reads the years asked. */
    private static void wealth(Game g, double years) {
        GovernmentView view = GovernmentView.of(g);
        g.setCashForTest(years * view.annualRevenue() - view.fundCash() - view.fundHoldings() + view.debt());
        same("fixture causes the requested years of the treasury's position", GovernmentPlayer.positionYears(g), years);
    }

    private static void rates(Game g, double profit, double sales, double pension, double ei, int withdrawal) {
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        tax.setProfitTaxRate(profit);
        tax.setSalesTaxRate(sales);
        tax.setPensionReplacement(pension);
        tax.setEiBenefitRate(ei);
        g.setFundWithdrawal(withdrawal * TreasuryFund.WITHDRAWAL_STEP);
    }

    private static void levers(Game g, double profit, double sales, double pension, double ei, int withdrawal) {
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        same("profit tax", tax.getProfitTaxRate(), profit);
        same("sales tax", tax.getSalesTaxRate(), sales);
        same("pension replacement", tax.getPensionReplacement(), pension);
        same("EI replacement", tax.getEiBenefitRate(), ei);
        same("fund withdrawal steps", g.getFund().getWithdrawalSteps(), withdrawal);
    }

    private static void directionsAndCaps() throws Exception {
        out.println("--- wealth moves all three lever families in both directions, to their caps ---");
        Game g = city("government-player-caps");
        at(g, 13);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        rates(g, .20, .10, .50, .65, 4);
        wealth(g, GovernmentView.RICH_MIN + 1);
        check("a rich January changes policy", GovernmentPlayer.step(g));
        levers(g, .20 - GovernmentPlayer.PROFIT_STEP, .10 - GovernmentPlayer.SALES_STEP,
                .50 + GovernmentPlayer.TRANSFER_STEP, .65 + GovernmentPlayer.TRANSFER_STEP, TreasuryFund.MAX_WITHDRAWAL_STEPS);
        check("another invocation in the same January changes nothing", !GovernmentPlayer.step(g));

        at(g, 25);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        rates(g, GovernmentPlayer.POOR_PROFIT_MAX - .01, GovernmentPlayer.POOR_SALES_MAX - .01,
                GovernmentPlayer.POOR_PENSION_MIN + .02, GovernmentPlayer.POOR_EI_MIN + .02, 2);
        wealth(g, GovernmentView.SOUND_MIN / 2);
        check("a poor January changes policy", GovernmentPlayer.step(g));
        levers(g, GovernmentPlayer.POOR_PROFIT_MAX, GovernmentPlayer.POOR_SALES_MAX,
                GovernmentPlayer.POOR_PENSION_MIN, GovernmentPlayer.POOR_EI_MIN, 1);
        at(g, 37);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        check("next poor January reduces the fund one more literal step", GovernmentPlayer.step(g));
        levers(g, GovernmentPlayer.POOR_PROFIT_MAX, GovernmentPlayer.POOR_SALES_MAX,
                GovernmentPlayer.POOR_PENSION_MIN, GovernmentPlayer.POOR_EI_MIN, 0);
        at(g, 49);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        check("poor-side floors and ceilings stop further moves", !GovernmentPlayer.step(g));

        at(g, 61);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        rates(g, GovernmentPlayer.PROFIT_STEP / 2, GovernmentPlayer.SALES_STEP / 2,
                TaxPolicy.MAX_REPLACEMENT - .01, TaxPolicy.MAX_EI_BENEFIT - .01, 0);
        wealth(g, GovernmentView.RICH_MIN + 1);
        check("rich-side caps take a partial last step", GovernmentPlayer.step(g));
        levers(g, 0, 0, TaxPolicy.MAX_REPLACEMENT, TaxPolicy.MAX_EI_BENEFIT, TreasuryFund.MAX_WITHDRAWAL_STEPS);
        at(g, 73);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        check("rich-side caps stop further moves", !GovernmentPlayer.step(g));

        at(g, 85);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        rates(g, TaxPolicy.MAX_INCOME_TAX, TaxPolicy.MAX_INCOME_TAX, 0, 0, 0);
        wealth(g, -1);
        check("poor policy never raises a zero promise or cuts a tax already above its ceiling", !GovernmentPlayer.step(g));
        levers(g, TaxPolicy.MAX_INCOME_TAX, TaxPolicy.MAX_INCOME_TAX, 0, 0, 0);
    }

    private static void calendarAndBoundaries() throws Exception {
        out.println("--- only a new completed January outside the band moves policy ---");
        Game g = city("government-player-calendar");
        HistorySave future = historyThrough(g, GovernmentView.REVENUE_MONTHS, 1_000_000, GovernmentView.REVENUE_MONTHS);
        rates(g, .20, .10, .50, .65, 4);
        at(g, 1);
        check("fixture deliberately keeps future revenue observations beyond the founding clock",
                g.getMonth() == 1 && future.getMonth().get(0) == 1
                        && future.getMonth().get(future.months() - 1) == GovernmentView.REVENUE_MONTHS);
        same("future revenue observations are excluded from the founding's actual calendar window", GovernmentView.of(g).annualRevenue(), 1_000_000);
        wealth(g, GovernmentView.RICH_MIN + 1);
        check("founding January does not act even with seeded history", !GovernmentPlayer.step(g));
        at(g, 12);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        check("December does not act", !GovernmentPlayer.step(g));
        at(g, 13);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        wealth(g, GovernmentView.RICH_MIN);
        check("exactly two years stays in the band", !GovernmentPlayer.step(g));
        wealth(g, GovernmentView.RICH_MIN + 1);
        check("an already reviewed January cannot act after its wealth changes", !GovernmentPlayer.step(g));
        at(g, 25);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        wealth(g, GovernmentView.SOUND_MIN);
        check("exactly half a year stays in the band", !GovernmentPlayer.step(g));
        at(g, 37);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        wealth(g, (GovernmentView.SOUND_MIN + GovernmentView.RICH_MIN) / 2);
        check("inside the band does nothing", !GovernmentPlayer.step(g));
        at(g, 49);
        history(g, GovernmentView.REVENUE_MONTHS - 1, 1_000_000);
        check("less than a full year of revenue does nothing", !GovernmentPlayer.step(g));
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        wealth(g, GovernmentView.RICH_MIN + 1);
        check("an unmeasurable January was still reviewed only once", !GovernmentPlayer.step(g));
        at(g, 61);
        history(g, GovernmentView.REVENUE_MONTHS, 0);
        check("zero annual revenue does nothing", !GovernmentPlayer.step(g));
        at(g, 73);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        wealth(g, GovernmentView.RICH_MIN + 1);
        check("a later measurable January can act", GovernmentPlayer.step(g));
    }

    private static void openFromFounding() throws Exception {
        out.println("--- every lever this player moves is open from the founding, and moves in the first eligible January ---");
        Game g = city("government-player-dates");
        // The founding's levers (OP1): the income taxes at the founding rate, every promise at zero, as Game opens them.
        g.getEconomyManager().getTaxPolicy().openAtFounding();
        at(g, 13);
        history(g, GovernmentView.REVENUE_MONTHS, 1_000_000);
        wealth(g, GovernmentView.RICH_MIN + 1);
        GovernmentPlayer.step(g);
        for (PolicyDates.Lever lever : new PolicyDates.Lever[] { PolicyDates.Lever.PROFIT_TAX, PolicyDates.Lever.SALES_TAX,
                PolicyDates.Lever.PENSION_REPLACEMENT, PolicyDates.Lever.EI }) {
            double expected = switch (lever) {
                case PROFIT_TAX -> TaxPolicy.DEFAULT_INCOME_TAX - GovernmentPlayer.PROFIT_STEP;
                case SALES_TAX -> TaxPolicy.DEFAULT_INCOME_TAX - GovernmentPlayer.SALES_STEP;
                default -> GovernmentPlayer.TRANSFER_STEP;
            };
            same(lever.label() + " moves in the first eligible January, month 13", rate(g, lever), expected);
        }
    }

    /** The fund's cash set directly, as a fund that has been paid in holds it. */
    private static void fundCash(Game g, double cash) throws ReflectiveOperationException {
        Field field = TreasuryFund.class.getDeclaredField("cash");
        field.setAccessible(true);
        field.setDouble(g.getFund(), cash);
    }

    private static void treasuryPosition() throws Exception {
        out.println("--- the player reads the treasury's own position: the vault is not its cash, the warrants as the screens show them, and a short treasury gives nothing back (YTR1, FWR1) ---");
        double revenue = 1_000_000;

        // (a) PW8's trace: a young city with its treasury broke and the vault full.
        Game g = city("government-player-vault");
        at(g, 13);
        history(g, GovernmentView.REVENUE_MONTHS, revenue);
        rates(g, .20, .10, .50, .65, 4);
        g.getForeignAccounts().buyReserves(10 * GovernmentView.REVENUE_MONTHS * revenue);
        g.setCashForTest(0);
        GovernmentView view = GovernmentView.of(g);
        check("premise: the vault holds ten years of revenue, and the government's wealth with it reads rich - " + view.vault() + " in the vault, "
                + view.wealthYears() + " years", view.wealthYears() > GovernmentView.RICH_MIN);
        check("premise: the treasury's cash is under a month of its spending - " + g.getCash() + " against " + g.monthOfSpending(),
                g.getCash() < GovernmentPlayer.CASH_MONTHS * g.monthOfSpending());
        same("the treasury's own position leaves the vault out: its cash, the fund and the debt over the year's revenue",
                GovernmentPlayer.positionYears(g), 0);
        GovernmentPlayer.step(g);
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        check("a broke treasury with a full vault cuts no tax - profit " + tax.getProfitTaxRate() + ", sales " + tax.getSalesTaxRate(),
                tax.getProfitTaxRate() >= .20 && tax.getSalesTaxRate() >= .10);
        check("...and raises no promise - pension " + tax.getPensionReplacement() + ", EI " + tax.getEiBenefitRate(),
                tax.getPensionReplacement() <= .50 && tax.getEiBenefitRate() <= .65);

        // (b) Rich by the fund, short of cash: the cushion holds every give-back.
        Game f = city("government-player-cushion");
        at(f, 13);
        history(f, GovernmentView.REVENUE_MONTHS, revenue);
        rates(f, .20, .10, .50, .65, 4);
        fundCash(f, 10 * GovernmentView.REVENUE_MONTHS * revenue);
        f.setCashForTest(0);
        check("premise: the fund makes the treasury's position rich - " + GovernmentPlayer.positionYears(f) + " years",
                GovernmentPlayer.positionYears(f) > GovernmentView.RICH_MIN);
        check("a rich position with the treasury's cash under CASH_MONTHS of its spending moves nothing", !GovernmentPlayer.step(f));
        levers(f, .20, .10, .50, .65, 4);
        at(f, 25);
        history(f, GovernmentView.REVENUE_MONTHS, revenue);
        f.setCashForTest(2 * GovernmentPlayer.CASH_MONTHS * f.monthOfSpending());
        check("the next January, with the cash past it, the same position gives back", GovernmentPlayer.step(f));
        levers(f, .20 - GovernmentPlayer.PROFIT_STEP, .10 - GovernmentPlayer.SALES_STEP,
                .50 + GovernmentPlayer.TRANSFER_STEP, .65 + GovernmentPlayer.TRANSFER_STEP, TreasuryFund.MAX_WITHDRAWAL_STEPS);

        // (c) The rescue's warrants struck at a floor price: until FWR1 their undiluted mark read the government rich, and this player read
        // them at nothing round it. Capped at Bank.WARRANT_MAX_SHARE of the shares and diluted, they are worth a part of the bank, and the
        // player reads them as Government > Overview does.
        Game w = city("government-player-warrants");
        w.run();
        // A month-old city's bank has no book yet and waits for its owner family to list (BO1), and the warrants are written on the shares
        // in issue: it lists on a book of a hundred times the preferred, its founders' shares to a town of savers (ExchangeCheck's).
        double par = 1_000;
        // REV-FWR1 10: before it lists, an offer would bring no warrants because there are no shares to write them on, and says so.
        check("an unlisted bank's offer says it brings no warrants because it has no shares outstanding: \"" + w.preferredOfferNoWarrants() + "\"",
                w.getEquity().getShares(Equity.BANK) == 0 && w.preferredOfferNoWarrants().contains("no shares outstanding"));
        w.getEquity().listIfUnlisted(Equity.BANK, 100 * par, ExchangeCheck.savers(0, 4.0));
        at(w, GovernmentView.REVENUE_MONTHS);
        history(w, GovernmentView.REVENUE_MONTHS, revenue);
        w.setCashForTest(0);
        double before = GovernmentPlayer.positionYears(w);
        double shares = w.getEquity().getShares(Equity.BANK), held = w.getEquity().getCityShares(Equity.BANK);
        w.getBank().issuePreferred(par, 1e-12, 0, shares);
        double warrants = w.fundWarrantsValue(), mark = w.getExchange().cityMark(Equity.BANK);
        check("premise: the warrants struck at a floor price reach the room under WARRANT_MAX_SHARE of the bank's " + shares + " shares, and are"
                + " worth something - " + warrants, shares > 0 && Math.abs(w.getBank().warrantSharesOut() - Bank.WARRANT_MAX_SHARE * shares)
                <= 1e-12 * shares && warrants > 0);
        check("struck at a floor price they are worth no more than the part of the other owners' shares they could take - " + warrants
                + " against " + (shares - held) * mark, warrants <= Bank.WARRANT_MAX_SHARE / (1 + Bank.WARRANT_MAX_SHARE) * (shares - held) * mark
                * (1 + 1e-12));
        check("...and the next offer says it brings none because the city's already reach the fifth: \"" + w.preferredOfferNoWarrants() + "\"",
                w.preferredOfferNoWarrants().contains(String.format("%.0f%%", Bank.WARRANT_MAX_SHARE * 100)));
        same("the treasury's position counts the preferred at par and the warrants as Government > Overview shows them",
                GovernmentPlayer.positionYears(w), before + (par + warrants) / (GovernmentView.REVENUE_MONTHS * revenue));
    }

    private static double rate(Game g, PolicyDates.Lever lever) {
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        return switch (lever) {
            case PROFIT_TAX -> tax.getProfitTaxRate();
            case SALES_TAX -> tax.getSalesTaxRate();
            case PENSION_REPLACEMENT -> tax.getPensionReplacement();
            case EI -> tax.getEiBenefitRate();
            default -> throw new IllegalArgumentException(lever.toString());
        };
    }

    private static void fixtureRunnerKeepsPolicy() {
        out.println("--- borrowed fixture months retain the supplied policy across January ---");
        Game g = LongPlaytest.probeCity(GameFiles.scratch("government-fixture-policy"), null);
        g.setCashForTest(1e12);
        rates(g, .25, .10, .50, .65, 0);
        int before = g.getMonth();
        LongPlaytest.run(g, 12);
        check("the fixture crosses a January with measurable wealth above the band",
                CityCalendar.yearOf(g.getMonth()) > CityCalendar.yearOf(before)
                        && GovernmentPlayer.positionYears(g) > GovernmentView.RICH_MIN);
        levers(g, .25, .10, .50, .65, 0);
    }

    private static void skipsAndReload() throws Exception {
        out.println("--- actual skips cross each January once, and a loaded January is not replayed ---");
        GameFiles files = GameFiles.scratch("government-player-play");
        Game g = new Game(files);
        g.run();
        g.setCashForTest(1e12);
        rates(g, .25, .10, .50, .65, 0);
        LongPlaytest.villageBuild(g, "House", 40);
        LongPlaytest.villageBuild(g, "Convenience Store", 3);
        LongPlaytest.villageBuild(g, "Mixed Farm", 2);
        int changes = 0;
        LongPlaytest.runPlayer(g, 12);
        same("the first twelve-month skip finishes in January", g.getMonth(), 13);
        check("the played city really is above the band", GovernmentPlayer.positionYears(g) > GovernmentView.RICH_MIN);
        if (Math.abs(g.getEconomyManager().getTaxPolicy().getProfitTaxRate() - (.25 - GovernmentPlayer.PROFIT_STEP)) < 1e-10) changes++;
        same("one annual tax move inside the first long skip", changes, 1);
        check("the scratch January save succeeds", g.saveGame(10, "Government player scratch").ok);
        Game loaded = new Game(files);
        loaded.loadGameSave(10);
        double saved = loaded.getEconomyManager().getTaxPolicy().getProfitTaxRate();
        same("the loaded January retains its policy", saved, .25 - GovernmentPlayer.PROFIT_STEP);
        LongPlaytest.runPlayer(loaded, 1);
        same("resuming a loaded January runs February without another annual move", loaded.getEconomyManager().getTaxPolicy().getProfitTaxRate(), saved);
        LongPlaytest.runPlayer(loaded, 11);
        same("the second skip reaches the next January", loaded.getMonth(), 25);
        if (Math.abs(loaded.getEconomyManager().getTaxPolicy().getProfitTaxRate() - (saved - GovernmentPlayer.PROFIT_STEP)) < 1e-10) changes++;
        same("two actual annual tax moves over two played years", changes, 2);
        check("an immediate repeated review after the skip does nothing", !GovernmentPlayer.step(loaded));
    }

    public static void main(String[] args) throws Exception {
        try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(quiet);
            try {
                directionsAndCaps();
                calendarAndBoundaries();
                openFromFounding();
                treasuryPosition();
                fixtureRunnerKeepsPolicy();
                skipsAndReload();
            } finally {
                System.setOut(out);
            }
        }
        out.println(fails == 0 ? "All checks passed." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
