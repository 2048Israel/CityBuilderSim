package ham.citybuildersim;

import ham.citybuildersim.ResearchCatalog.Field;
import ham.citybuildersim.ui.BooksBench;
import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.Pieces.ActionButton;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static ham.citybuildersim.MoneyWordsCheck.check;

/** The paths a policy amount takes from a real step button to the proposed value in the new currency. */
final class ReformDials {
    private ReformDials() { }

    private static final Field FIELD = Field.ENGINEERING;
    private static final Pattern KRONA = Pattern.compile("([−-]?)([0-9][0-9,.]*)(?:[kMBT])? kr\\b");
    private static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** The peg, band centre and mint each advertise a one-percent step. */
    private static final double EXCHANGE_STEP = .01;

    /** The fixture's exchange rate in founding currency per US dollar. */
    private static final double FIXTURE_RATE = 20;

    private record Grid(double min, double max, double step) {
        Grid dividedBy(double factor) { return new Grid(min / factor, max / factor, step / factor); }
        double at(int steps) { return min + steps * step; }
    }

    private record Dial(String name, String key, KeptBench.Page page, Supplier<Slider> slider, Grid founding) { }

    static void run() throws Exception {
        System.out.println("\n--- 8. the money dials step in the new unit after currency reform ---");
        MoneyWordsCheck.fx(() -> {
            Currency was = Currency.writing();
            try {
                for (double factor : Denomination.FACTORS) checkReform(factor);
                checkNoFactorFits();
            } finally {
                Currency.use(was);
            }
            return null;
        });
    }

    private static Game city() {
        PrintStream out = System.out;
        System.setOut(QUIET);
        try {
            Game game = new Game(GameFiles.scratch("moneywordscheck-dials"),
                    Founding.defaults().withCurrency(MoneyWordsCheck.krona()));
            game.run();
            game.setCashForTest(Founding.WEALTHY_CASH);
            for (String name : List.of("Bus Network", "University")) {
                BuildingsTemplate template = game.getBuildingManager().getTemplateByName(name);
                LandManager land = game.getLandManager();
                land.setOwnedSqFt(land.getOwnedSqFt() + template.getLandSqFt());
                if (game.buildStack(template, 1, true) != Game.BuildResult.SUCCESS) return null;
            }
            game.simulateMonths(1);
            return game;
        } finally {
            System.setOut(out);
        }
    }

    private static void checkReform(double factor) {
        String when = (int) factor + ":1 ";
        Game game = city();
        check(when + "fixture: the bus network and university were built in a new scratch city", game != null);
        if (game == null) return;
        Currency.use(game.getCurrency());
        KeptBench bench = new KeptBench(game);
        try {
            TaxPolicy tax = game.getEconomyManager().getTaxPolicy();
            LabourMarket labour = game.getLabourMarket();
            ResearchView.Funding funding = ResearchView.funding(game, FIELD);
            boolean hosted = funding.roomPosts() > 0 && funding.postCost() > 0;
            check(when + "fixture: engineering has school room and a positive post cost", hosted, funding.toString());

            Grid fuel = grid(0, tax.maxFuelDuty(), 100);
            Grid student = grid(0, tax.maxGrantAmount(TaxPolicy.GrantBasis.FIXED), 100);
            Grid wage = grid(labour.getMinSettable(), labour.getMaxSettable(), 200);
            Grid fare = grid(0, tax.maxTransitFare(), 20);
            Grid grant = grid(ResearchView.grantDial(funding));
            Grid prize = grid(ResearchView.prizeDial(funding));
            tax.setFuelDuty(fuel.at(2));
            tax.setGrant(TaxPolicy.GrantBasis.FIXED, student.at(2));
            game.setMinimumWage(wage.at(2));
            tax.setTransitFare(fare.at(2));
            game.getResearch().setGrant(FIELD, grant.at(2));
            game.getResearch().setPrize(FIELD, prize.at(2));

            ForeignAccounts exchange = game.getForeignAccounts();
            // Keep one-percent moves visible even when the quote is divided by a thousand.
            exchange.pinRate(FIXTURE_RATE);
            if (!exchange.hasRate(ForeignAccounts.GOLD)) quoteGoldAtOneDollar(exchange);
            game.setCurrencyRegime(ForeignAccounts.Regime.GOLD);
            double foundingRate = exchange.getRate(), foundingMint = exchange.getMintPrice();
            boolean reformed = game.reformCurrencyForTest(factor) && game.getDenomination().getUnit() == factor;
            check(when + "fixture: the city reformed directly from the founding unit", reformed);
            if (!reformed) return;

            checkDial(bench, when, factor, policyDial(bench, "Fuel duty", "fuelDuty", "Taxes", "Fuel duty", "THE FUEL DUTY", fuel));
            checkDial(bench, when, factor, policyDial(bench, "Fixed student grant", "grantAmount", "Transfers", "Schools", "STUDENT GRANT", student));
            checkDial(bench, when, factor, policyDial(bench, "Minimum wage", "floor", "Wages", "The floor", "THE MINIMUM WAGE", wage));
            checkDial(bench, when, factor, new Dial("Transit fare", "fare", bench.infrastructureAt("Transit"), bench::slider, fare));
            if (hosted) {
                KeptBench.Page research = bench.policy("Research funding", "Research", "Research");
                String grantKey = KeptBench.researchGrantKey(FIELD), prizeKey = KeptBench.researchPrizeKey(FIELD);
                checkDial(bench, when, factor, new Dial("Research grant", grantKey, research, () -> bench.researchSlider(grantKey), grant));
                checkDial(bench, when, factor, new Dial("Research prize", prizeKey, research, () -> bench.researchSlider(prizeKey), prize));
            }
            KeptBench.Page currency = bench.policy("The currency", "Money", "The currency");
            checkExchange(bench, currency, when, "Mint price", "xr:mint", exchange.getMintPrice(), foundingMint / factor, " · revalue", " · devalue");
            game.setCurrencyRegime(ForeignAccounts.Regime.PEG);
            checkExchange(bench, currency, when, "Peg", "xr:peg", exchange.getPegPerAnchor(), foundingRate / factor, " · revalue", " · devalue");
            game.setCurrencyRegime(ForeignAccounts.Regime.BAND);
            checkExchange(bench, currency, when, "Band centre", "xr:centre", exchange.getBandCentre(), foundingRate / factor, "", "");
            if (factor == 1000) {
                checkCashSteps(game, bench, factor);
                checkBuybackPresets(game, bench);
                checkFundingGap(game, bench);
                checkInvestorEstimate(game, bench);
                checkUnitLimit(game, bench, factor, fuel);
            }
        } finally {
            bench.release();
        }
    }

    private static void checkCashSteps(Game game, KeptBench bench, double factor) {
        bench.narrow(false);
        game.setCashForTest(2);
        KeptBench.Page fund = bench.finances("Fund cash", "The city's fund", "Rules & cash");
        fresh(bench, fund);
        double fundStep = KeptBench.fundMoneyStep() / factor;
        List<String> steps = bench.fundStepLabels();
        String step = steps.stream().filter(label -> isStep(label, fundStep)).findFirst().orElse(null);
        boolean pressed = step != null && bench.pressChip(step);
        bench.drawKept(fund);
        ActionButton payIn = action(bench, "Pay in ");
        check("at 1000:1 the fund lets the player select 1,000 kr from 2,000 kr",
                pressed && close(bench.fundAsk(), fundStep) && payIn != null
                        && close(KeptBench.typedAsk(payIn.press().main().substring("Pay in ".length())), fundStep), steps.toString());

        double cash = .27220;
        game.setCashForTest(cash);
        bench.fundAsk(fundStep);
        bench.drawKept(fund);
        payIn = action(bench, "Pay in ");
        String button = payIn == null ? "" : payIn.press().main();
        check("the treasury-limited pay-in button says Pay in 272.20 kr", button.equals("Pay in 272.20 kr"), button);
        double held = game.getFund().getCash();
        DecisionLog history = game.getDecisions();
        int count = history.size();
        if (payIn != null) KeptBench.click(payIn);
        check("pressing Pay in moves exactly 272.20 kr from the treasury to the fund",
                game.getCash() == 0 && close(game.getFund().getCash() - held, cash));
        DecisionLog.Entry entry = history.last();
        check("History records the 272.20 kr moved by the pay-in button",
                history.size() == count + 1 && entry != null && entry.kind().equals(DecisionLog.FUND)
                        && entry.label().equals("Paid 272.20 kr into the fund"),
                entry == null ? "" : entry.label());

        game.setCashForTest(2);
        KeptBench.Page trade = bench.trade("Reserve exchange", "The vault and the $");
        fresh(bench, trade);
        double exchangeStep = 1 / factor;
        Label exchangeAsk = bench.labelOf("HOW MUCH TO BUY");
        List<String> exchangeSteps = exchangeAsk == null ? List.of() : KeptBench.wordsUnder(exchangeAsk.getParent()).stream()
                .filter(label -> label.startsWith("+")).toList();
        String chip = exchangeSteps.stream().filter(label -> isStep(label, exchangeStep)).findFirst().orElse(null);
        boolean stepped = chip != null && bench.pressChip(chip);
        bench.drawKept(trade);
        ActionButton buy = action(bench, "Buy ");
        String quote = buy == null ? "" : buy.press().main();
        int moneyEnds = quote.indexOf(" of ");
        double quoted = moneyEnds > 0 ? KeptBench.typedAsk(quote.substring("Buy ".length(), moneyEnds)) : Double.NaN;
        if (stepped && buy != null) KeptBench.click(buy);
        check("at 1000:1 the exchange's first step selects and spends 1 kr",
                stepped && close(quoted, exchangeStep) && close(2 - game.getCash(), exchangeStep),
                exchangeSteps + ", " + quote + ", cash " + game.getCash());
    }

    private static boolean isStep(String label, double amount) {
        return label.startsWith("+") && close(KeptBench.typedAsk(label.substring(1)), amount);
    }

    private static ActionButton action(KeptBench bench, String prefix) {
        return bench.pageTop().stream().flatMap(node -> KeptBench.nodesUnder(node).stream())
                .filter(ActionButton.class::isInstance).map(ActionButton.class::cast)
                .filter(button -> button.press().main().startsWith(prefix)).findFirst().orElse(null);
    }

    private static void checkBuybackPresets(Game game, KeptBench bench) {
        double face = .00160;
        Debt debt = new LongTermBond(face, 120, game.getMonth(), .05);
        game.getDebtManager().getDebt().add(debt);
        check("fixture: the whole 1.60 kr bond is on offer", close(game.buybackOfferable(debt), face));
        KeptBench.Page page = bench.finances("Close it now", "The book", "Every piece");
        bench.home(page);
        bench.financesClose(debt);
        bench.drawKept(page);
        checkBuybackPreset(bench, page, "a quarter", .00040, "0.40 kr");
        checkBuybackPreset(bench, page, "a half", .00080, "0.80 kr");
        game.getDebtManager().getDebt().remove(debt);
    }

    private static void checkBuybackPreset(KeptBench bench, KeptBench.Page page, String chip, double expected, String shown) {
        boolean pressed = bench.pressChip(chip);
        bench.drawKept(page);
        TextField box = bench.financesCloseBoxes()[0];
        String typed = box == null ? "" : box.getText();
        check("the buyback ticket's " + chip + " of 1.60 kr reads back as " + shown,
                pressed && close(KeptBench.typedAsk(typed), expected), typed);
    }

    private static void checkFundingGap(Game game, KeptBench bench) {
        BuildingsTemplate bus = game.getBuildingManager().getTemplateByName("Bus Network");
        LandManager land = game.getLandManager();
        land.setOwnedSqFt(land.getOwnedSqFt() + bus.getLandSqFt());
        Map<BuildingsTemplate, Long> run = Map.of(bus, 1L);
        double invoice = game.buildRunInvoice(run), gap = .00040;
        game.setCashForTest(invoice - gap);
        check("fixture: one bus order can go ahead with a funding gap of 0.40 kr",
                game.buildRunAhead(run) == 1 && close(game.buildFundingGap(run), gap));
        fresh(bench, bench.buildFunding(bus, 1));
        Set<String> words = MoneyWordsCheck.pageWords(bench);
        check("Build funding shows the 0.40 kr gap in its summary and bar",
                words.contains("short by 0.40 kr") && words.contains("short 0.40 kr"));
    }

    private static void checkInvestorEstimate(Game game, KeptBench bench) {
        BuildingsTemplate camp = game.getBuildingManager().getTemplateByName("Logging Camp");
        BusinessInvestment investors = game.getBusinessInvestment();
        // Pulpwood receipts otherwise put the estimate above the target even with free sawlogs.
        GoodsMarket pulpwood = game.getMarkets().get(Good.PULPWOOD);
        pulpwood.setLocalPrice(0);
        pulpwood.setWorldPrices(0, 0);
        GoodsMarket logs = game.getMarkets().get(Good.SAWLOGS);
        double low = 0, high = 1, target = .000363;
        // Set the sawlog quote from the live estimate so the fixture still works when costs change.
        for (int i = 0; i < 45; i++) {
            double price = (low + high) / 2;
            logs.setLocalPrice(price);
            logs.setWorldPrices(price, price);
            if (investors.order(game.getSectors().forestry(), camp, 1).profit() < target) low = price;
            else high = price;
        }
        double estimate = BuildCard.investors(game, camp).estimate();
        check("fixture: the live Logging Camp estimate is 0.363 kr a month",
                Math.abs(estimate - target) < .0000005, "" + estimate);
        fresh(bench, bench.sectors("Forestry Investors", Sectors.FORESTRY, "Investors", false));
        check("the Forestry Investors page shows the live 0.363 kr estimate",
                MoneyWordsCheck.pageWords(bench).stream().anyMatch(words -> words.contains("its investors reckon 0.363 kr a month")));
    }

    private static void quoteGoldAtOneDollar(ForeignAccounts exchange) {
        double[] quotes = new double[ForeignAccounts.MONEYS];
        for (int i = 0; i < quotes.length; i++) quotes[i] = exchange.getMoneyUsd(i);
        quotes[ForeignAccounts.GOLD] = 1;
        exchange.setMoneyRates(quotes);
    }

    private static PriceIndex raisePrices(Game game) {
        // The village has no settled CPI basket yet. Price a basket through its settling period.
        PriceIndex cpi = game.getPriceIndex();
        double price = game.getDenomination().money(1);
        double spending = game.getDenomination().money(100);
        for (int month = 0; month < PriceIndex.SETTLING_MONTHS; month++) {
            cpi.takeMonth(price, price, spending, spending, month);
        }
        double raisedPrice = price * Denomination.UNLOCK_AT * 1.2;
        cpi.takeMonth(raisedPrice, raisedPrice, spending, spending, PriceIndex.SETTLING_MONTHS);
        return cpi;
    }

    private static void checkUnitLimit(Game game, KeptBench bench, double factor, Grid fuel) {
        for (int i = 0; i < 2; i++) {
            boolean reformed = game.reformCurrencyForTest(factor);
            check("the unit limit fixture completes reform " + (i + 2), reformed);
            if (!reformed) return;
        }
        PriceIndex cpi = raisePrices(game);
        check("high CPI unlocks reform below the unit limit",
                cpi.isBased() && cpi.getIndex() >= Denomination.UNLOCK_AT && game.canReformCurrency(),
                String.valueOf(cpi.getIndex()));
        boolean reformed = game.reformCurrency(factor);
        check("the regular reform reaches the last permitted unit", reformed);

        double unit = game.getDenomination().getUnit();
        check("the fixture reaches the currency unit limit", unit == Denomination.MAX_UNIT);
        if (unit != Denomination.MAX_UNIT) return;

        ForeignAccounts exchange = game.getForeignAccounts();
        DecisionLog history = game.getDecisions();
        Currency own = game.getCurrency();
        Formats formats = Formats.INSTANCE;
        // At 20 / MAX_UNIT these one-percent moves are below the old absolute tolerance.
        double base = FIXTURE_RATE / unit;
        double next = base * (1 + EXCHANGE_STEP);
        String rate = formats.rate(next);
        String perDollar = rate + " " + own.symbol() + " per US$";

        quoteGoldAtOneDollar(exchange);
        game.setCurrencyRegime(ForeignAccounts.Regime.GOLD);
        int count = history.size();
        double was = exchange.getMintPrice();
        game.setMintPrice(next);
        check("at the unit limit the mint price moves one percent", close(was, base) && close(exchange.getMintPrice(), next));
        checkHistory(history, count, DecisionLog.CURRENCY, "Mint price to " + own.write(rate) + " an ounce");

        game.setCurrencyRegime(ForeignAccounts.Regime.PEG);
        count = history.size();
        was = exchange.getPegPerAnchor();
        game.repeg(next);
        check("at the unit limit the peg moves one percent", close(was, base) && close(exchange.getPegPerAnchor(), next));
        checkHistory(history, count, DecisionLog.CURRENCY, "Devalued the peg to " + perDollar);

        game.setCurrencyRegime(ForeignAccounts.Regime.BAND);
        count = history.size();
        was = exchange.getBandCentre();
        double slope = exchange.getBandSlope(), width = exchange.getBandWidth();
        game.setBand(next, slope, width);
        check("at the unit limit the band centre moves one percent",
                close(was, base) && close(exchange.getBandCentre(), next)
                        && exchange.getBandSlope() == slope && exchange.getBandWidth() == width);
        checkHistory(history, count, DecisionLog.CURRENCY, "Band to " + perDollar + ", "
                + DecisionLog.pct(width) + " either side, crawling " + DecisionLog.pct(slope) + " a year");

        TaxPolicy tax = game.getEconomyManager().getTaxPolicy();
        Grid limitFuel = fuel.dividedBy(unit);
        count = history.size();
        was = tax.getFuelDuty();
        tax.setFuelDuty(limitFuel.at(3));
        check("at the unit limit the fuel duty moves one step",
                close(was, limitFuel.at(2)) && close(tax.getFuelDuty(), limitFuel.at(3)));
        checkHistory(history, count, DecisionLog.TAX,
                "Fuel duty to " + formats.amount(limitFuel.at(3), own) + " a litre at founding prices");

        check("prices remain above the reform threshold at the maximum unit",
                cpi.getIndex() >= Denomination.UNLOCK_AT, String.valueOf(cpi.getIndex()));
        check("the model refuses another reform at the maximum unit",
                !game.canReformCurrency() && !game.reformCurrency(Denomination.FACTORS[0]));
        fresh(bench, bench.central("Currency reform", KeptBench.CENTRAL_DIALS));
        Set<String> words = MoneyWordsCheck.pageWords(bench);
        check("the reform card gives the unit limit as the reason",
                words.contains("Maximum unit reached · Further reform unavailable"),
                words.stream().filter(w -> w.startsWith("Not yet:") || w.startsWith("Maximum unit")).toList().toString());

        double face = game.getDenomination().money(500_000);
        game.getDebtManager().getDebt().add(new LongTermBond(face, 120, game.getMonth(), .05));
        fresh(bench, bench.finances());
        check("at the unit limit, the Finances hub and statements show a nonzero subcent balance",
                MoneyWordsCheck.pageWords(bench).stream().anyMatch(w -> w.startsWith("Face value · "))
                        && BooksBench.figureOf(face, Formats.Unit.ONE).equals("<1")
                        && BooksBench.figureOf(-face, Formats.Unit.THOUSAND).equals("(<0.1)"));
    }

    /** At half a unit to the dollar the last power of ten can leave a gap below the limit. */
    private static void checkNoFactorFits() {
        Game game = new Game(GameFiles.scratch("moneywordscheck-edge"), Founding.defaults().withRate(.5));
        game.run();
        for (double factor : new double[] { 1000, 1000, 1000, 100 })
            check("the half-unit city reforms by " + factor, game.reformCurrencyForTest(factor));
        PriceIndex cpi = raisePrices(game);
        Denomination unit = game.getDenomination();
        check("prices are high but no offered reform fits below the limit", cpi.isBased()
                && cpi.getIndex() >= Denomination.UNLOCK_AT && unit.getUnit() < Denomination.MAX_UNIT
                && java.util.Arrays.stream(Denomination.FACTORS).noneMatch(unit::canLop) && !game.canReformCurrency());
        KeptBench bench = new KeptBench(game);
        try {
            fresh(bench, bench.central("Currency reform", KeptBench.CENTRAL_DIALS));
            check("the card explains why no factor fits below the limit", MoneyWordsCheck.pageWords(bench)
                    .contains("Even the smallest reform would exceed the currency limit."));
        } finally {
            bench.release();
        }
    }

    private static void checkHistory(DecisionLog history, int before, String kind, String expected) {
        DecisionLog.Entry entry = history.last();
        String label = entry == null ? "" : entry.label();
        check("at the unit limit History adds " + expected,
                history.size() == before + 1 && entry != null && entry.kind().equals(kind)
                        && label.equals(expected) && positive(label), label);
    }

    private static Grid grid(double min, double max, int steps) { return new Grid(min, max, (max - min) / steps); }
    private static Grid grid(ResearchView.Dial dial) { return new Grid(dial.min(), dial.max(), dial.step()); }

    private static Dial policyDial(KeptBench bench, String name, String key, String area, String page, String title, Grid grid) {
        return new Dial(name, key, bench.policy(name, area, page), () -> {
            for (Node card = bench.labelOf(title); card != null; card = card.getParent()) {
                for (Node node : KeptBench.nodesUnder(card)) if (node instanceof Slider slider) return slider;
            }
            return null;
        }, grid);
    }

    private static void fresh(KeptBench bench, KeptBench.Page page) {
        bench.policyDrop();
        bench.home(page);
        bench.drawKept(page);
    }

    private static void checkDial(KeptBench bench, String when, double factor, Dial dial) {
        String name = when + dial.name();
        Grid grid = dial.founding().dividedBy(factor);
        fresh(bench, dial.page());
        Slider bar = dial.slider().get();
        check(name + " has a slider", bar != null);
        if (bar == null) return;
        check(name + " range and step are in the new unit",
                close(bar.getMin(), grid.min()) && close(bar.getMax(), grid.max())
                        && close(bar.getBlockIncrement(), grid.step()) && close(bar.getMajorTickUnit(), grid.step()),
                bar.getMin() + " to " + bar.getMax() + " by " + bar.getBlockIncrement()
                        + " with ticks of " + bar.getMajorTickUnit() + ", expected " + grid);
        check(name + " starts at the reformed amount and reads a positive step beside it", close(bar.getValue(), grid.at(2))
                && positive(reading(bar)) && positiveStep(bar), reading(bar));
        for (int direction : new int[] {1, -1}) {
            fresh(bench, dial.page());
            bar = dial.slider().get();
            String glyph = direction > 0 ? "+" : "−";
            Button step = button(bar, glyph);
            boolean pressed = step != null && !step.isDisabled();
            String before = reading(bar);
            if (pressed) step.fire();
            bench.drawKept(dial.page());
            bar = dial.slider().get();
            double staged = bench.policyStaged().getOrDefault(dial.key(), Double.NaN);
            double expected = grid.at(2 + direction);
            check(name + " " + glyph + " moves the slider and stages one step",
                    pressed && bar != null && close(bar.getValue(), expected) && close(staged, expected), staged + ", expected " + expected);
            check(name + " " + glyph + " reads the changed positive amount", positive(reading(bar)) && !reading(bar).equals(before), before + " → " + reading(bar));
        }
    }

    private static Button button(Slider bar, String text) {
        if (bar == null) return null;
        for (Node node : bar.getParent().getChildrenUnmodifiable()) {
            if (node instanceof Button button && text.equals(button.getText())) return button;
        }
        return null;
    }

    private static String reading(Slider bar) {
        Label label = bar == null ? null : KeptBench.readingOf(bar);
        return label == null ? "" : label.getText();
    }

    private static boolean positiveStep(Slider bar) {
        Label reading = KeptBench.readingOf(bar);
        if (reading != null && KeptBench.tooltipOf(reading) instanceof javafx.scene.control.Tooltip tip) {
            String words = tip.getText();
            int at = words.indexOf("Step ");
            if (at >= 0) return positiveAmount(words.substring(at + "Step ".length()));
        }
        String lead = "one step is ";
        for (String words : KeptBench.wordsUnder(bar.getParent().getParent())) {
            int at = words.indexOf(lead);
            if (at >= 0) return positiveAmount(words.substring(at + lead.length()));
        }
        return false;
    }

    private static boolean positiveAmount(String step) {
        int end = step.indexOf('·');
        return positive(end < 0 ? step : step.substring(0, end));
    }

    private static void checkExchange(KeptBench bench, KeptBench.Page page, String when, String name,
                                      String key, double current, double expected, String down, String up) {
        check(when + name + " starts at the reformed amount", expected > 0 && close(current, expected), current + ", expected " + expected);
        for (int direction : new int[] {1, -1}) {
            fresh(bench, page);
            String chip = direction > 0 ? "+ 1%" + up : "− 1%" + down;
            String before = exchangeReading(bench, chip);
            boolean pressed = bench.pressChip(chip);
            bench.drawKept(page);
            String after = exchangeReading(bench, chip);
            double wanted = expected * (1 + direction * EXCHANGE_STEP);
            double staged = bench.policyStaged().getOrDefault(key, Double.NaN);
            check(when + name + " " + chip + " stages one percent in the new unit",
                    pressed && close(staged, wanted), staged + ", expected " + wanted);
            check(when + name + " " + chip + " reads the changed positive amount",
                    positive(before) && positive(after) && !before.equals(after), before + " → " + after);
        }
    }

    private static String exchangeReading(KeptBench bench, String chip) {
        Label label = bench.labelOf(chip);
        if (label != null) for (String words : KeptBench.wordsUnder(label.getParent().getParent())) {
            Matcher amount = KRONA.matcher(words);
            if (amount.find()) return amount.group();
        }
        return "";
    }

    private static boolean positive(String words) {
        Matcher amount = KRONA.matcher(words);
        return amount.find() && amount.group(1).isEmpty() && amount.group(2).chars().anyMatch(c -> c >= '1' && c <= '9');
    }

    private static boolean close(double actual, double expected) {
        return Double.isFinite(actual) && Math.abs(actual - expected) <= Math.abs(expected) * 1e-9;
    }
}
