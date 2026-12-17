package ham.citybuildersim;

import static ham.citybuildersim.DenominationCheck.assertTrue;
import static ham.citybuildersim.DenominationCheck.force;
import static ham.citybuildersim.DenominationCheck.quietly;
import static ham.citybuildersim.DenominationCheck.relative;

import java.util.List;

/** Domestic debt and the month's history agree across currency reforms. */
final class ReformTwin {

    private ReformTwin() { }

    static void check() {
        DenominationCheck.out.println("\n--- domestic issues in reformed currency ---");
        checkDomesticIssues();
        ReformFlowTwin.check();
        ReformPanelTwin.check();
    }

    private static final double[] UNITS = { 1e3, 1e9, Denomination.MAX_UNIT };
    private static final double BAND = 1e-9;

    private static void checkDomesticIssues() {
        Game plain = debtCity("denom-issues-plain");
        Game reformed = debtCity("denom-issues-reformed");
        double asked = 4 * Game.MINIMUM_ISSUE_FLOOR + PriceLevel.FACTOR / 4;
        for (double unit : UNITS) {
            if (!reformTo(reformed, unit)) return;
            String prefix = "unit " + unit + " ";
            for (Paper paper : Paper.values()) {
                String label = prefix + paper;
                Issue before = issue(plain, paper, asked, Auction.Cap.FILL);
                Issue after = issue(reformed, paper, asked / unit, Auction.Cap.FILL);
                assertTrue(label + " sells in full in both cities",
                        !before.quote().isShort() && !after.quote().isShort());
                compareIssue(label, before, after, unit);
            }
            AuctionCheck.roomTo(plain, 1.5 * plain.minimumIssueSize());
            AuctionCheck.roomTo(reformed, 1.5 * reformed.minimumIssueSize());
            Issue shortPlain = issue(plain, Paper.NOTE, asked, Auction.Cap.DEFAULT);
            Issue shortReformed = issue(reformed, Paper.NOTE, asked / unit, Auction.Cap.DEFAULT);
            assertTrue(prefix + "both capped notes have partial bids",
                    shortPlain.quote().isShort() && shortReformed.quote().isShort());
            compareIssue(prefix + "short note", shortPlain, shortReformed, unit);
            noSale(prefix + "plain refusal", plain, asked);
            noSale(prefix + "reformed refusal", reformed, asked / unit);
            AuctionCheck.roomTo(plain, 1e9);
            AuctionCheck.roomTo(reformed, 1e9 / unit);
        }
        checkRecordedHistory(plain);
        checkRollovers();
    }

    private static Game debtCity(String name) {
        Game city = new Game(GameFiles.scratch(name));
        quietly(city::newGame);
        FittingCheck.holdAll(city);
        quietly(city::toggleNextMonth);
        AuctionCheck.roomTo(city, 1e9);
        return city;
    }

    private static boolean reformTo(Game city, double unit) {
        while (city.getDenomination().getUnit() < unit) {
            boolean done = force(city, 1_000);
            assertTrue("issue city reforms 1,000 to 1 for unit " + unit, done);
            if (!done) return false;
        }
        assertTrue("issue city reaches unit " + unit, city.getDenomination().getUnit() == unit);
        return true;
    }

    private enum Paper {
        NOTE, SERIAL, TERM, FLOAT, LINKED;

        DebtQuote quote(Game city, double amount, double lot, Auction.Cap cap) {
            return switch (this) {
                case NOTE -> city.quoteTBill(amount, 6, lot, cap);
                case SERIAL -> city.quoteMediumBond(amount, 5, lot, cap);
                case TERM -> city.quoteLongBond(amount, 5, lot, cap);
                case FLOAT -> city.quoteFloatingNote(amount, 5, lot, cap);
                case LINKED -> city.quoteLinkedBond(amount, InflationLinkedBond.MATURITIES[0], lot, cap);
            };
        }

        String book(Game city, double amount, double lot, Auction.Cap cap) {
            return switch (this) {
                case NOTE -> city.handleTBillLogic(amount, 6, lot, cap);
                case SERIAL -> city.handleMediumBondLogic(amount, 5, lot, cap);
                case TERM -> city.handleLongBondLogic(amount, 5, lot, cap);
                case FLOAT -> city.handleFloatingNoteLogic(amount, 5, lot, cap);
                case LINKED -> city.handleLinkedBondLogic(amount, InflationLinkedBond.MATURITIES[0], lot, cap);
            };
        }
    }

    private record Issue(DebtQuote quote, double cash, double principal, double unsettled) { }

    private static Issue issue(Game city, Paper paper, double amount, Auction.Cap cap) {
        city.setCashForTest(0);
        double lot = city.getDenomination().money(PriceLevel.FACTOR);
        DebtManager debt = city.getDebtManager();
        double principal = debt.getAllPrincipal(), unsettled = unsettled(debt);
        DebtQuote quote = paper.quote(city, amount, lot, cap);
        quietly(() -> paper.book(city, amount, lot, cap));
        return new Issue(quote, city.getCash(), debt.getAllPrincipal() - principal, unsettled(debt) - unsettled);
    }

    private static double unsettled(DebtManager debt) {
        return debt.getDebt().stream().mapToDouble(Debt::getSettleDue).sum();
    }

    private static void compareIssue(String label, Issue plain, Issue reformed, double unit) {
        DebtQuote p = plain.quote(), r = reformed.quote();
        assertTrue(label + " both quotes and bookings have positive face and cash",
                !p.isEmpty() && !r.isEmpty() && plain.cash() > 0 && reformed.cash() > 0
                        && plain.principal() > 0 && reformed.principal() > 0);
        if (p.auction() == null || r.auction() == null) return;
        money(label + " quoted face", p.faceValue(), r.faceValue(), unit);
        money(label + " quoted proceeds", p.cashReceived(), r.cashReceived(), unit);
        money(label + " raw auction proceeds", p.auction().proceeds(), r.auction().proceeds(), unit);
        money(label + " actual cash", plain.cash(), reformed.cash(), unit);
        money(label + " added principal", plain.principal(), reformed.principal(), unit);
        money(label + " unsettled proceeds", plain.unsettled(), reformed.unsettled(), unit);
        money(label + " reformed cash matches the quote", p.cashReceived(), reformed.cash(), unit);
        money(label + " reformed principal matches the quote", p.faceValue(), reformed.principal(), unit);
        relative(label + " quoted yield", r.marketRate(), p.marketRate(), BAND);
    }

    private static void noSale(String label, Game city, double asked) {
        double floor = city.minimumIssueSize();
        AuctionCheck.roomTo(city, floor / 2);
        DebtManager debt = city.getDebtManager();
        List<Debt> before = List.copyOf(debt.getDebt());
        double cash = city.getCash(), principal = debt.getAllPrincipal(), settlement = unsettled(debt);
        int sales = debt.getAuctionTally().auctionSales(), decisions = city.getDecisions().entries().size();
        double lot = city.getDenomination().money(PriceLevel.FACTOR);
        DebtQuote quote = Paper.NOTE.quote(city, asked, lot, Auction.Cap.DEFAULT);
        assertTrue(label + " receives positive bids below the minimum",
                quote.isShort() && quote.auction().sold() > 0 && quote.auction().sold() < floor);
        assertTrue(label + " offers no debt for zero cash",
                quote.isEmpty() && quote.faceValue() == 0 && quote.cashReceived() == 0);
        quietly(() -> assertTrue(label + " reports no issue",
                Paper.NOTE.book(city, asked, lot, Auction.Cap.DEFAULT).equals("Nothing issued.")));
        assertTrue(label + " leaves debt, cash, settlement, sale count and decisions intact",
                before.equals(debt.getDebt()) && city.getCash() == cash && debt.getAllPrincipal() == principal
                        && unsettled(debt) == settlement && debt.getAuctionTally().auctionSales() == sales
                        && city.getDecisions().entries().size() == decisions);
    }

    private static void checkRecordedHistory(Game city) {
        // Strike the same books in each unit, without a new month's economy changing them.
        city.setCashForTest(13.267);
        NationalAccounts accounts = city.getEconomyManager().getNationalAccounts();
        accounts.update(5.783, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        accounts.updateGovernment(2.173, 0, 0, 0, 0, 0, 0, 0, .837, 0);
        accounts.setDebtExchangeGain(-.213);
        Sector shops = city.getSectors().retail();
        shops.updateJobFillRate(new double[] { .729 });
        shops.updateWages(new double[] { .02137 }, new long[] { 17 });
        shops.statement().netIncome = -2.843;
        city.getForeignAccounts().buyReserves(7.319);

        HistorySave founding = new HistorySave();
        founding.recordMonth(city);
        String bank = Equity.COMPANIES[Equity.BANK];
        List<String> local = List.of("cash", "gdp", "consumption", "debt", "surplus", "debtExchange", "cityCapital",
                "bankEquity", "m2", "fxRate", "fxParity", "fxFair", "fxShadow", "foodPrice", "shelfPrice",
                "shelfFloor", HistorySave.priceKey(bank), HistorySave.valueKey(bank), HistorySave.netIncomeKey(shops.key()));
        List<String> unchanged = List.of("population", "policyRate", "reservesUsd", "landPrice",
                HistorySave.workersKey(shops.key()));
        assertTrue("founding history keeps the existing cent grid",
                founding.raw("cash")[0] == 13.27 && founding.raw("debtExchange")[0] == -.21
                        && founding.raw("cityCapital")[0] == .84);
        for (String name : local) {
            double amount = founding.raw(name)[0];
            assertTrue("founding history has a nonzero " + name, Double.isFinite(amount) && amount != 0);
        }
        for (String name : unchanged) {
            double amount = founding.raw(name)[0];
            assertTrue("founding history has a nonzero " + name, Double.isFinite(amount) && amount != 0);
        }

        for (double unit : UNITS) {
            if (!reformTo(city, unit)) return;
            HistorySave previous = founding.snapshot();
            previous.redenominate(1 / unit);
            HistorySave recorded = new HistorySave();
            recorded.recordMonth(city);
            String label = "unit " + unit + " history ";
            for (String name : local) {
                double amount = recorded.raw(name)[0];
                assertTrue(label + "records finite " + name, Double.isFinite(amount));
                money(label + "rescales " + name, founding.raw(name)[0], previous.raw(name)[0], unit);
                money(label + "records " + name, founding.raw(name)[0], amount, unit);
            }
            for (String name : unchanged) {
                double amount = founding.raw(name)[0];
                assertTrue(label + "preserves " + name,
                        previous.raw(name)[0] == amount && recorded.raw(name)[0] == amount);
            }
        }
    }

    private static void checkRollovers() {
        Game plain = debtCity("denom-rollovers-plain");
        Game reformed = debtCity("denom-rollovers-reformed");
        double twiceReformedUnit = 1e6;
        double[] units = { 1e3, twiceReformedUnit, 1e9, Denomination.MAX_UNIT };
        for (double unit : units) {
            if (!reformTo(reformed, unit)) return;
            String label = "unit " + unit + " short rollover";
            TimeSkipReport.AutoSale before, after;
            if (unit == twiceReformedUnit) {
                // ReformPayments.rollover's maturity and auction room, in founding thousands.
                double face = 20, faceRoom = 10;
                before = roll(label + " plain", plain, true, face, faceRoom);
                after = roll(label + " reformed", reformed, true, face / unit, faceRoom / unit);
            } else {
                before = roll(label + " plain", plain, true);
                after = roll(label + " reformed", reformed, true);
            }
            if (before == null || after == null) continue;
            money(label + " report face", before.sold(), after.sold(), unit);
            money(label + " report proceeds", before.raised(), after.raised(), unit);
            money(label + " maturity funded from cash", before.fromCash(), after.fromCash(), unit);
            money(label + " redeemed principal", plain.getTreasuryRepaid(), reformed.getTreasuryRepaid(), unit);
        }
        roll("plain refused rollover", plain, false);
        roll("maximum-unit refused rollover", reformed, false);
    }

    private static TimeSkipReport.AutoSale roll(String label, Game city, boolean shouldSell) {
        double floor = city.minimumIssueSize();
        return roll(label, city, shouldSell, 4 * floor, (shouldSell ? 1.5 : .5) * floor);
    }

    private static TimeSkipReport.AutoSale roll(String label, Game city, boolean shouldSell,
                                                double face, double faceRoom) {
        DebtManager debt = city.getDebtManager();
        Debt maturing = new ShortTermTBill(face, 1, city.getMonth());
        debt.getDebt().add(maturing);
        city.setCashForTest(2 * face);
        quietly(() -> city.setRolloverMode(Rollover.Mode.TWELVE_MONTH_BILL));
        AuctionCheck.roomTo(city, faceRoom);
        Rollover.Plan plan = city.rolloverPlan();
        assertTrue(label + " has a single eligible maturity", plan.issues().size() == 1);
        if (plan.issues().size() != 1) return null;
        Rollover.Issue issue = plan.issues().get(0);
        DebtQuote quote = city.quoteTBill(issue.cash(), issue.term(), city.fundingLot("Note"), city.getRolloverCap());
        assertTrue(label + " has positive partial bids on the replacement note",
                quote.isShort() && quote.auction().sold() > 0);
        List<Debt> priorDebt = List.copyOf(debt.getDebt());
        int priorSales = debt.getAuctionTally().auctionSales();
        quietly(city::toggleNextMonth);
        List<TimeSkipReport.AutoSale> sales = city.getAutoSalesThisMonth().stream()
                .filter(sale -> sale.by().equals("The rollover")).toList();
        assertTrue(label + " repays the old principal",
                !debt.getDebt().contains(maturing) && city.getTreasuryRepaid() == face);
        assertTrue(label + " reports one short attempt", sales.size() == 1 && sales.get(0).shortSale());
        if (sales.size() != 1) return null;
        TimeSkipReport.AutoSale sale = sales.get(0);
        Rollover result = city.getRollover();
        List<Debt> newDebt = debt.getDebt().stream().filter(piece -> !priorDebt.contains(piece)).toList();
        if (shouldSell) {
            assertTrue(label + " sells and books new principal for positive proceeds",
                    !quote.isEmpty() && newDebt.size() == 1 && sale.sold() > 0 && sale.raised() > 0
                            && debt.getAuctionTally().auctionSales() == priorSales + 1);
            if (newDebt.size() == 1) {
                relative(label + " books the reported face", newDebt.get(0).getOustandingPrincipal(), sale.sold(), BAND);
            }
            relative(label + " reports the quoted face", sale.sold(), quote.faceValue(), BAND);
            relative(label + " reports the quoted proceeds", sale.raised(), quote.cashReceived(), BAND);
            relative(label + " treasury receives the reported proceeds", city.getTreasuryRaised(), sale.raised(), BAND);
            relative(label + " rollover records the reported proceeds", result.getLastRaised(), sale.raised(), BAND);
        } else {
            assertTrue(label + " books no debt, cash, settlement or completed sale",
                    quote.isEmpty() && newDebt.isEmpty() && result.getLastIssued() == 0 && result.getLastRaised() == 0
                            && city.getTreasuryRaised() == 0 && sale.sold() == 0 && sale.raised() == 0
                            && debt.getAuctionTally().auctionSales() == priorSales);
            assertTrue(label + " says the sale failed", sale.line().contains("could not sell"));
        }
        relative(label + " pays the remainder from treasury cash",
                sale.fromCash() + sale.raised() + result.getLastNetted(), face, BAND);
        return sale;
    }

    private static void money(String label, double plain, double reformed, double unit) {
        relative(label, reformed * unit, plain, BAND);
    }
}
