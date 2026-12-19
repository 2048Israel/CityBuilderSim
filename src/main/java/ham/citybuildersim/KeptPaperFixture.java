package ham.citybuildersim;

import ham.citybuildersim.ui.KeptBench;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

/**
 * Native buyer liquidity for KeptCheck's paper, and a completed RE-loss month that tests it (KPB1).
 * WHY: a bank below even the regulator's floor can legitimately sell too few new shares; a page's
 * paper fixture must also cause the households' and debt-free firms' room, rather than recapitalise it.
 */
final class KeptPaperFixture {
    private KeptPaperFixture() {}

    /** The issuer endowment: the selector must budget the same eight asks before this cash is actually granted. */
    private static final double ISSUER_CASH = 40_000_000;
    private static final int PANEL_SALES = KeptCheck.PAPER.length + 2;

    /**
     * Between-month fixture money has no production month line: declare it separately, never by
     * rebasing a month's opening or subtracting a measured residual. Both sides read the real audit
     * pools, including unsettled paper and household transit, rather than bare cash/savings.
     * KeptBondMarket's issues close in it too (KBM1).
     */
    static final class FundingWindow {
        final Game game;
        final String at;
        final double pools, households;
        final java.util.Map<String, Double> bookings = new java.util.LinkedHashMap<>();
        double in, out, toHouseholds, fromHouseholds, own;

        FundingWindow(Game game, String at) {
            this.game = game;
            this.at = at;
            pools = MoneyAudit.pooled(game);
            households = MoneyAudit.householdsHeld(game);
        }

        void injection(String label, double poolMoney, double householdMoney) {
            bookings.put(label + " pools", poolMoney);
            bookings.put(label + " households", householdMoney);
            in += Math.max(0, poolMoney);
            out += Math.max(0, -poolMoney);
            own += householdMoney;
        }

        void close() {
            System.err.println("  KCP1 between-month bookings " + at + " m" + game.getMonth() + ": " + bookings);
            double after = MoneyAudit.pooled(game);
            MoneyAudit.Result money = new MoneyAudit.Result(game.getMonth(), pools, after, in, out,
                    (after - pools) - (in - out), bookings.toString(), new double[12],
                    null, null, bookings, toHouseholds, fromHouseholds);
            MoneyAudit.Households hh = new MoneyAudit.Households(game.getMonth(), households,
                    MoneyAudit.householdsHeld(game), toHouseholds, fromHouseholds, own, bookings.toString(), bookings);
            audit(at, money, hh);
        }
    }

    /** LongPlaytest.audit()/MoneyFixtures.householdsClose()'s ORIGINAL cent-or-1e-7 tests, for both identities. */
    private static void audit(String at, MoneyAudit.Result money, MoneyAudit.Households hh) {
        boolean poolsClose = Double.isFinite(money.residual)
                && (Math.abs(money.residual) <= MoneyAudit.CENT || money.relative() <= 1e-7);
        boolean householdsClose = Double.isFinite(hh.residual) && LongPlaytest.MoneyFixtures.householdsClose(hh);
        String poolsLabel = "KCP1 audit: pools close " + at + " m" + money.month;
        String householdsLabel = "KCP1 audit: household identity closes " + at + " m" + hh.month;
        KeptCheck.check(poolsLabel, poolsClose);
        KeptCheck.check(householdsLabel, householdsClose);
        // afterMonth runs under KeptCheck.QUIET; stderr preserves reports and FAIL lines without
        // changing System.out or losing KeptCheck's persistent checks/fails counters.
        System.err.println("  " + poolsLabel + " " + (poolsClose ? "OK" : "FAIL")
                + ": before=" + money.before + "; after=" + money.after + "; in=" + money.inflows
                + "; out=" + money.outflows + "; residual=" + money.residual + "; moved=" + money.moved());
        System.err.println("  " + householdsLabel + " " + (householdsClose ? "OK" : "FAIL")
                + ": before=" + hh.before + "; after=" + hh.after + "; to=" + hh.toHouseholds
                + "; from=" + hh.fromHouseholds + "; own=" + hh.own + "; residual=" + hh.residual + "; moved=" + hh.moved());
        if (!poolsClose || !householdsClose) System.err.println(money.detail + "\n" + hh.detail);
    }

    private static void auditMonth(Game game, String at) {
        MoneyAudit.Result money = game.getLastMoneyAudit();
        MoneyAudit.Households hh = game.getLastHouseholdsAudit();
        boolean current = money.month == game.getMonth() && hh.month == game.getMonth();
        KeptCheck.check("KCP1 audit: both strikes cover the completed month " + game.getMonth(), current);
        if (!current) System.err.println("KCP1 audit: stale strike FAIL: city=" + game.getMonth()
                + "; pools=" + money.month + "; households=" + hh.month);
        audit(at, money, hh);
        // LongPlaytest.audit()'s separate post-strike guard: a balanced month must not hide
        // money that moved after its closing snapshot and before the next fixture window.
        double drift = game.getPostAuditDrift();
        boolean stillClosed = Double.isFinite(drift) && Math.abs(drift) <= MoneyAudit.CENT;
        KeptCheck.check("KCP1 audit: no money moves after the strike m" + game.getMonth(), stillClosed);
        if (!stillClosed) System.err.println("KCP1 audit: money moved after strike FAIL: m" + game.getMonth()
                + "; drift=" + drift + "; pool=" + game.getPostAuditDriftPool() + "; worst=" + game.getPostAuditDriftWorst());
    }

    static double ask(Game g) {
        return askForCash(g, g.getCash());
    }

    private static double askForCash(Game g, double cash) {
        return Math.max(g.minimumIssueSize() * 3, cash / 40);
    }

    /** Fund eligible buyers, then read their native, pending-allotment-net room. No bank rule is changed. */
    static double room(Game g, String at, int sales) {
        double was = g.getBank().rules().get(BankRules.Dial.CAPITAL_MINIMUM);
        double need = sales * ask(g);
        Auction.Bidders before = g.auctionBidders();
        double pendingHouseholds = 0;
        for (Debt debt : g.getDebtManager().getDebt()) {
            if (debt.isForeign() || !(debt.getSettleDue() > 0)) continue;
            pendingHouseholds += debt.allotHouseholdsCash();
        }
        // Size the fixture from the model's limits; the native getters and quotes below decide whether it worked.
        fundHouseholds(g, pendingHouseholds + need / Auction.MAX_SPARE_IN_ONE_ISSUE, false);
        Sector buyer = fundBusiness(g, need, at);
        Auction.Bidders after = g.auctionBidders();
        KeptCheck.check("fixture: eligible households have native spare for the " + sales + " paper sales " + at,
                after.householdSpare() >= need / Auction.MAX_SPARE_IN_ONE_ISSUE);
        System.out.println("  KPB1 " + at + " m" + g.getMonth() + ": need=" + need + "; before=" + before + "; after=" + after
                + "; funded firm=" + (buyer == null ? "none" : buyer.key()));
        for (String[] paper : KeptCheck.PAPER) fullQuote(g, paper, ask(g), need);
        fullQuote(g, longestTerm(), g.minimumIssueSize() * 3, need);
        fullQuote(g, longestLinked(), g.minimumIssueSize() * 3, need);
        KeptCheck.check("fixture: causing the other buyers' paper room leaves the bank's capital minimum unchanged " + at,
                g.getBank().rules().get(BankRules.Dial.CAPITAL_MINIMUM) == was);
        return was;
    }

    /** Cause a real debt-free business's room, including cash and face already committed to unsettled sales. */
    static Sector fundBusiness(Game g, double need, String at) {
        Auction.Bidders before = g.auctionBidders();
        double pending = 0;
        for (Debt debt : g.getDebtManager().getDebt())
            if (!debt.isForeign() && debt.getSettleDue() > 0) pending += debt.allotFirmsCash();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        Sector buyer = g.getSectors().all().stream().filter(s -> credit.getPrincipal(s.key()) == 0).findFirst().orElse(null);
        double idle = (before.firmsHeld() + need / OutwardInvestment.OUT_SPEED) / OutwardInvestment.MAX_SHARE * 2;
        FundingWindow funding = new FundingWindow(g, "business endowment " + at);
        if (buyer != null) {
            buyer.addCash(idle + pending);
            funding.injection("fixture " + buyer.key() + " addCash", idle + pending, 0);
        }
        funding.close();
        KeptCheck.check("fixture: a debt-free business has native idle wealth for paper " + at,
                buyer != null && credit.getPrincipal(buyer.key()) == 0 && g.auctionBidders().firmsIdle() >= idle);
        return buyer;
    }

    /** Pay eligible cells from an externally prefunded treasury; native buyer means close the loop. Returns actual payments. */
    static double fundHouseholds(Game g, double target, boolean shares) {
        FundingWindow funding = new FundingWindow(g, shares ? "share-subscriber endowment" : "paper-buyer endowment");
        double treasuryBefore = g.getCash();
        HouseholdBalance households = g.getHouseholdBalance();
        List<Household> cells = households.cells();
        double[] weights = new double[cells.size()];
        for (int i = 0; i < cells.size(); i++) {
            Household c = cells.get(i);
            if (!c.isEmpty() && c.canInvest() && !c.isGoingShort() && households.debtFreeShare(c) > 0
                    && (!shares || c.tradesShares())) weights[i] = c.households;
        }
        boolean hasPayees = java.util.Arrays.stream(weights).anyMatch(weight -> weight > 0);
        double credited = 0;
        for (int i = 0; i < 12; i++) {
            double means = shares ? households.offeringMeans() : households.spareForPaper();
            if (means >= target || !hasPayees) break;
            double grant = Math.scalb(target, i);
            // Two real treasury cash legs, from transaction arguments, never a residual or a
            // balance restored by hand: the external grant arrives, then the treasury pays cells.
            double payerBefore = g.getCash();
            g.setCashForTest(payerBefore + grant);
            double prefunded = g.getCash();
            funding.injection("fixture external treasury prefund " + i, grant, 0);
            double paid = households.creditByWeight(grant, weights);
            g.setCashForTest(prefunded - paid);
            funding.out += paid;
            funding.toHouseholds += paid;
            funding.bookings.put("- fixture treasury paid households " + i, paid);
            KeptCheck.check("KCP1 payer: the treasury receives the grant and pays its full amount to eligible households",
                    prefunded > payerBefore && g.getCash() < prefunded && paid == grant);
            credited += paid;
        }
        funding.close();
        System.err.println("  KCP1 treasury household payments m" + g.getMonth() + ": cash=" + treasuryBefore
                + "->" + g.getCash() + "; paid=" + credited + "; toHouseholds=" + funding.toHouseholds + "; own=" + funding.own);
        KeptCheck.check("fixture: native " + (shares ? "share subscribers" : "paper buyers") + " can fund their target " + target
                + " after creditByWeight (credited " + credited + ")",
                (shares ? households.offeringMeans() : households.spareForPaper()) >= target);
        return credited;
    }

    /** A real payer at a scale where a double's step exceeds CENT, after every shortage/sale/control law and with no later tick. */
    private static void highScaleHouseholds(Game g) {
        System.out.println("\n--- KCP1: high-scale household grants have a real treasury payer ---");
        // A normal double at exponent floor(log2(CENT)) + 54 has ULP above CENT:
        // its 52 fraction bits leave a step 2^(floor(log2(CENT)) + 2). No played-month pin.
        double scale = Math.scalb(1.0, Math.getExponent(MoneyAudit.CENT) + 54);
        double target = Math.max(scale, g.getHouseholdBalance().spareForPaper() * 2);
        double before = MoneyAudit.householdsHeld(g);
        double paid = fundHouseholds(g, target, false);
        double after = MoneyAudit.householdsHeld(g);
        KeptCheck.check("KCP1 high scale: the real treasury payment reaches eligible households", paid > 0 && after > before);
        KeptCheck.check("KCP1 high scale: actual householdsHeld has ULP above the unchanged audit CENT",
                Double.isFinite(after) && Math.ulp(after) > MoneyAudit.CENT);
        System.err.println("  KCP1 high-scale payer control m" + g.getMonth() + ": target=" + target + "; paid=" + paid
                + "; held=" + before + "->" + after + "; ULP=" + Math.ulp(after) + "; CENT=" + MoneyAudit.CENT);
    }

    /** A native quote must offer the entire requested face; its bids at the ceiling also expose every buyer's room. */
    static DebtQuote fullQuote(Game g, String[] paper, double face, double need) {
        Borrowing.Ask ask = new Borrowing.Ask(paper[0], null, Integer.parseInt(paper[1]), face,
                Auction.Cap.FILL, !paper[2].isEmpty(), false);
        DebtQuote quote = Borrowing.quote(g, ask);
        Auction.Result sale = quote == null ? null : quote.auction();
        KeptCheck.check("fixture: native Fill it quote covers " + paper[0] + " " + paper[1] + " ask " + face,
                sale != null && sale.sold() >= sale.ask().face() && !sale.shortSale() && sale.proceeds() > 0);
        if (sale != null) {
            Auction.Bidders bidders = g.auctionBidders(sale.ask().months(), sale.ask().face());
            Auction.Fill bids = Auction.bidsAt(sale.ceiling(), bidders, sale.ask(), Auction.Cap.FILL);
            double worldTarget = g.getCapitalFlows().stockAt(bidders.depositRate(), sale.ceiling(), bidders.worldRate(),
                    bidders.countryPremium(), bidders.monthlyGdp());
            System.out.println("  KPB1 entry world m" + g.getMonth() + " " + paper[0] + " " + paper[1]
                    + ": panic=" + bidders.worldPanicking() + "; actual GDP=" + bidders.monthlyGdp()
                    + "; stock plus paper=" + bidders.worldStock() + "; native target=" + worldTarget + "; bid=" + bids.world());
            KeptCheck.check("fixture: the world's actual native bid is positive or its own panic/stock bound explains zero",
                    bids.world() > 0 || (bids.world() == 0 && (bidders.worldPanicking() || worldTarget <= bidders.worldStock())));
            KeptCheck.check("fixture: native household and business bids are both positive for " + paper[0] + " " + paper[1],
                    bids.households() > 0 && bids.firms() > 0);
            KeptCheck.check("fixture: native household and business bids cover all planned paper without world or bank room for "
                    + paper[0] + " " + paper[1], bids.households() + bids.firms() >= need);
        }
        return quote;
    }

    static String[] longestTerm() {
        return new String[]{"Term", Integer.toString(java.util.Arrays.stream(LongTermBond.MATURITIES).max().orElseThrow()), ""};
    }

    static String[] longestLinked() {
        return new String[]{"Linked", Integer.toString(java.util.Arrays.stream(InflationLinkedBond.MATURITIES).max().orElseThrow()), ""};
    }

    /**
     * A genuine slice of existing RE loans, inside a played month's settlement hook. The month then refreshes
     * and provides on its own. Insurance and the bank's bond loss follow Game's same native booking routes.
     * Returns the observed closing floor state; intermediate losses do not promise final qualification.
     */
    static boolean underFloorMonth(Game g, boolean paidOffers) {
        Bank bank = g.getBank();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        double openingEquity = bank.equity(), openingBook = bank.getWeightedBook();
        int month = g.getMonth();
        double[] caused = new double[5];
        java.util.function.Consumer<Boolean> previous = g.settleProbeForTest;
        g.settleProbeForTest = after -> {
            if (previous != null) previous.accept(after);
            if (after) return;
            caused[0] = credit.getLoanPrincipal(Sectors.REAL_ESTATE);
            double available = (credit.getUninsuredPrincipal(Sectors.REAL_ESTATE)
                    - credit.getInterimPrincipal(Sectors.REAL_ESTATE)) * BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT;
            double target = BankRules.Dial.CAPITAL_MINIMUM.min * bank.getWeightedBook() / 4;
            if (paidOffers) for (int offer = 0; offer < 3; offer++) {
                double room = Math.max(0, available - bank.equity() - bank.getSectorAllowance(Sectors.REAL_ESTATE) + target);
                double wanted = Math.min(g.getHouseholdBalance().offeringMeans(), room);
                if (!(wanted > 0)) break;
                double shares = g.getEquity().getShares(Equity.BANK);
                double home = g.getEquity().getRaisedHomeThisMonth(Equity.BANK);
                double raised = g.capitaliseBankForTest(wanted);
                double paidHome = g.getEquity().getRaisedHomeThisMonth(Equity.BANK) - home;
                System.out.println("  KPB1 competing native bank shares m" + g.getMonth() + " offer " + (offer + 1)
                        + ": wanted=" + wanted + "; raised=" + raised + "; paid home=" + paidHome
                        + "; native means left=" + g.getHouseholdBalance().offeringMeans());
                KeptCheck.check("KPB1: actual subscribers pay for newly issued bank shares before the next RE loss",
                        raised > 0 && paidHome > 0 && g.getEquity().getShares(Equity.BANK) > shares);
                if (!(raised > 0) || wanted == room) break;
            }
            double loss = Math.max(0, bank.equity() + bank.getSectorAllowance(Sectors.REAL_ESTATE) - target);
            double share = available > 0 ? Math.min(1, loss / available) : 0;
            double insuredBefore = credit.getInsuredWrittenOffThisMonth(Sectors.REAL_ESTATE);
            caused[1] = credit.defaultSlice(Sectors.REAL_ESTATE, share);
            caused[2] = credit.getLoanPrincipal(Sectors.REAL_ESTATE);
            double insured = credit.getInsuredWrittenOffThisMonth(Sectors.REAL_ESTATE) - insuredBefore;
            caused[3] = caused[1] - insured + g.getBondMarket().takeBankLoss(Sectors.REAL_ESTATE);
            bank.writeOffSector(Sectors.REAL_ESTATE, caused[3]);
            if (insured > 0) bank.receiveInsuranceClaim(g.treasuryPays(TreasuryLine.MORTGAGE_INSURANCE_CLAIMS, insured));
            caused[4] = share;
        };
        try {
            KeptCheck.month(g);
        } finally {
            g.settleProbeForTest = previous;
        }
        System.out.println("  KPB1 RE loss m" + month + "->" + g.getMonth() + ": loans=" + caused[0] + "->" + caused[2]
                + "; slice=" + caused[4] + "; loan write-off=" + caused[1] + "; bank loss=" + caused[3]
                + "; equity=" + openingEquity + "->" + bank.equity() + "; weighted=" + openingBook + "->" + bank.getWeightedBook()
                + "; ratio=" + bank.capitalRatio() + "; bank room=" + g.auctionBidders().bankRoomFace()
                + "; native home capital=" + bank.getCapitalFromHome() + "; abroad capital=" + bank.getCapitalInjected()
                + "; trading=" + bank.getTradingIncome() + "; mark=" + bank.getMarkChange() + "; net income=" + bank.getNetIncome());
        KeptCheck.check("KPB1: the completed month actually writes off existing positive-asset RE loans",
                g.getMonth() == month + 1 && credit.getAssets(Sectors.REAL_ESTATE) > 0 && caused[0] > caused[2]
                        && caused[1] > 0 && caused[3] > 0 && bank.getWrittenOff(Sectors.REAL_ESTATE) > 0);
        // A preparation month can regain capital at its later native settle. Only the selected
        // final month promises the floor and the subscriber shortage together.
        return belowFloor(g);
    }

    private static boolean belowFloor(Game g) {
        Bank bank = g.getBank();
        return !bank.isInsolvent() && bank.equity() > 0
                && bank.equity() < BankRules.Dial.CAPITAL_MINIMUM.min * bank.getWeightedBook()
                && g.auctionBidders().bankRoomFace() == 0;
    }

    /** Insured young-city mortgages are the treasury's loss; first grow a native uninsured RE book large enough to test the bank. */
    static void matureBorrower(Game g) throws Exception {
        Bank bank = g.getBank();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        int started = KeptCheck.fx(g::getMonth);
        while (KeptCheck.fx(g::getMonth) < 6000) {
            boolean prepared = KeptCheck.fx(() -> {
                double available = (credit.getUninsuredPrincipal(Sectors.REAL_ESTATE)
                        - credit.getInterimPrincipal(Sectors.REAL_ESTATE)) * BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT;
                return !bank.isInsolvent() && bank.equity() > 0
                        && available > 2 * (bank.equity() + bank.getSectorAllowance(Sectors.REAL_ESTATE));
            });
            if (prepared) break;
            // R3b-R: keep each native preparation window inside its own unchanged FX wait guard.
            KeptCheck.fx(() -> { LongPlaytest.probePlay(g, g.getMonth() + 100); return null; });
        }
        System.out.println("  KPB1 native RE book prepared m" + started + "->" + g.getMonth()
                + ": uninsured=" + credit.getUninsuredPrincipal(Sectors.REAL_ESTATE)
                + "; interim=" + credit.getInterimPrincipal(Sectors.REAL_ESTATE)
                + "; bank equity=" + bank.equity() + "; allowance=" + bank.getSectorAllowance(Sectors.REAL_ESTATE));
    }

    /** The native bank's funding test, after an actual loss: three home offers cannot fill it and the world will not. */
    static boolean fundingIsShort(Game g) {
        Bank bank = g.getBank();
        double target = BankRules.Dial.CAPITAL_MINIMUM.min
                * (bank.getWeightedBook() + Bank.RISK_CITY * PANEL_SALES * askForCash(g, ISSUER_CASH));
        double preferred = g.isPreferredOfferPending() ? g.preferredOfferSize() : 0;
        double home = 3 * g.getHouseholdBalance().offeringMeans();
        double world = Math.max(0, g.getEquity().getTrailingIncome(Equity.BANK))
                / Equity.requiredYield(DebtManager.WORLD_BASE_RATE);
        double lacks = Math.max(0, target - bank.equity() - preferred);
        System.out.println("  KPB1 actual funding m" + g.getMonth() + ": planned paper="
                + PANEL_SALES * askForCash(g, ISSUER_CASH) + "; target equity=" + target
                + "; after preferred lacks=" + lacks + "; three native home offers at most=" + home
                + "; world funded equity at most=" + world);
        return lacks > home && target > world;
    }

    /** One bounded batch of real pending household purchases, to settle at the next audited loss month. */
    private static java.util.Set<Debt> buyPriorPaper(Game g, KeptBench bench) throws Exception {
        java.util.Set<Debt> prior = new java.util.LinkedHashSet<>();
        // A twelve-month discount bill pays at maturity. It does not refill savers with a long bond's high Fill coupon next month.
        String[] paper = {"Note", "12", ""};
        for (int i = 0; i < 24; i++) {
            double spare = KeptCheck.fx(() -> g.auctionBidders().householdSpare());
            DebtQuote quote = KeptCheck.fx(() -> {
                double lot = g.issueLot(paper[0]);
                double wanted = g.auctionBidders().householdSpare() / Auction.MAX_SPARE_IN_ONE_ISSUE;
                DebtQuote capacity = g.quoteTBill(wanted, Integer.parseInt(paper[1]), lot, Auction.Cap.FILL);
                double face = capacity.auction() == null ? 0 : Math.floor(capacity.auction().sold() / lot) * lot;
                DebtQuote allowed = g.quoteTBill(face, Integer.parseInt(paper[1]), lot, Auction.Cap.FILL);
                // Re-sizing an ask also re-prices its curve and the cash cost of a face. Re-quote native lots until fully covered.
                for (int attempt = 0; attempt < 8 && allowed.auction() != null && allowed.auction().shortSale(); attempt++) {
                    face = Math.min(face - lot, Math.floor(allowed.auction().sold() / lot) * lot);
                    allowed = g.quoteTBill(face, Integer.parseInt(paper[1]), lot, Auction.Cap.FILL);
                }
                System.out.println("  KPB1 prior-paper capacity m" + g.getMonth() + ": wanted=" + wanted
                        + "; capacity=" + capacity + "; re-quoted allowed=" + allowed);
                return allowed;
            });
            if (quote.isEmpty() || quote.auction() == null || quote.auction().shortSale()
                    || !(quote.auction().fills().households() > 0)) break;
            Debt debt = KeptCheck.sellPiece(g, bench, paper, quote.auction().ask().face(), true);
            if (debt == null) break;
            prior.add(debt);
            KeptCheck.fx(() -> {
                Debt.Sale sale = debt.getSales().get(debt.getSales().size() - 1);
                KeptCheck.check("KPB1: prior paper fills its actual quoted ask and has real pending household cash",
                        sale.getFace() >= quote.auction().ask().face() && debt.allotHouseholdsCash() > 0
                                && g.auctionBidders().householdSpare() < spare);
                return null;
            });
        }
        return prior;
    }

    /** Pay a listed nonbank issuer through Game.consider()'s native offer/receipt route, without another month. */
    private static void buyNonbankShares(Game g) {
        Bank bank = g.getBank();
        Equity register = g.getEquity();
        HouseholdBalance households = g.getHouseholdBalance();
        EconomyManager economy = g.getEconomyManager();
        int month = g.getMonth();
        double equity = bank.equity(), weighted = bank.getWeightedBook();
        double homeCapital = bank.getCapitalFromHome(), abroadCapital = bank.getCapitalInjected();
        double bankShares = register.getShares(Equity.BANK), minimum = bank.capitalMinimum();
        KeptCheck.check("KPB1: nonbank subscriptions start after a completed solvent below-floor loss", belowFloor(g));
        if (!belowFloor(g)) return;

        // Existing listed firms only: no free founders' grant can masquerade as a paid holding.
        // Keep Game.consider()'s native quote gate, market/book price and receiver bookkeeping.
        int company = -1;
        for (String key : Sectors.KEYS) {
            int candidate = Equity.indexOf(key);
            if (candidate >= 0 && candidate != Equity.BANK && register.getShares(candidate) > 0
                    && !g.getSectorBooks().get(key).isEmpty() && g.getExchange().quoteSupportsIssue(candidate)) {
                company = candidate;
                break;
            }
        }
        KeptCheck.check("KPB1: an existing nonbank listing supports a native new-share offer", company >= 0);
        if (company < 0) return;
        String key = Equity.COMPANIES[company];
        double initialMeans = households.offeringMeans();
        int purchases = 0;
        // Bound transactions, not loss months. No tick can refill savers or recapitalise the bank here.
        for (int offer = 0; offer < 24 && (offer == 0 || !fundingIsShort(g)); offer++) {
            double wanted = households.offeringMeans();
            if (!(wanted > 0)) break;
            FundingWindow funding = new FundingWindow(g, "native nonbank subscription " + (offer + 1));
            double home = register.getRaisedHomeThisMonth(company), abroad = register.getRaisedAbroadThisMonth(company);
            double shares = register.getShares(company), held = households.sharesHeld(company);
            double cash = economy.getSectorCash(key), recorded = economy.getEquityRaised(key);
            double raised = register.offer(company, wanted, g.getSectorBooks().get(key).equity(), households,
                    DebtManager.WORLD_BASE_RATE, g.getExchange().hasTraded(company) ? g.getExchange().price(company) : 0);
            if (raised > 0) {
                economy.setSectorCash(key, economy.getSectorCash(key) + raised);
                economy.recordEquityRaised(key, raised);
            }
            double paidHome = register.getRaisedHomeThisMonth(company) - home;
            double paidAbroad = register.getRaisedAbroadThisMonth(company) - abroad;
            funding.fromHouseholds = paidHome;
            funding.in = paidHome + paidAbroad;
            funding.bookings.put("+ native " + key + " RaisedHome/fromHouseholds", paidHome);
            funding.bookings.put("+ native " + key + " RaisedAbroad", paidAbroad);
            funding.close();
            double after = households.offeringMeans();
            boolean paid = paidHome > 0 && raised > 0 && register.getShares(company) > shares
                    && households.sharesHeld(company) > held && after < wanted;
            KeptCheck.check("KPB1: actual eligible households pay for new nonbank shares and deplete native offering means", paid);
            KeptCheck.check("KPB1: the native nonbank issuer receives and records the actual subscription proceeds",
                    raised > 0 && economy.getSectorCash(key) > cash && economy.getSectorCash(key) == cash + raised
                            && economy.getEquityRaised(key) == recorded + raised);
            System.err.println("  KPB1 native nonbank subscription m" + g.getMonth() + " " + key + " offer " + (offer + 1)
                    + ": wanted=" + wanted + "; paid home=" + paidHome + "; paid abroad=" + paidAbroad + "; raised=" + raised
                    + "; receiver cash=" + cash + "->" + economy.getSectorCash(key)
                    + "; equity raised record=" + recorded + "->" + economy.getEquityRaised(key)
                    + "; issued shares=" + shares + "->" + register.getShares(company)
                    + "; HH shares=" + held + "->" + households.sharesHeld(company) + "; offering means=" + wanted + "->" + after);
            if (!paid) break;
            purchases++;
        }
        KeptCheck.check("KPB1: bounded actual nonbank purchases cause the final native bank funding shortage",
                purchases > 0 && households.offeringMeans() < initialMeans && fundingIsShort(g));
        KeptCheck.check("KPB1: nonbank purchases leave the same completed loss, bank capital and strict floor intact",
                g.getMonth() == month && bank.equity() == equity && bank.getWeightedBook() == weighted
                        && bank.getCapitalFromHome() == homeCapital && bank.getCapitalInjected() == abroadCapital
                        && register.getShares(Equity.BANK) == bankShares && bank.capitalMinimum() == minimum && belowFloor(g));
        System.err.println("  KPB1 nonbank funding control m" + month + ": purchases=" + purchases
                + "; offering means=" + initialMeans + "->" + households.offeringMeans() + "; bank equity=" + equity + "->" + bank.equity()
                + "; home capital=" + homeCapital + "->" + bank.getCapitalFromHome()
                + "; abroad capital=" + abroadCapital + "->" + bank.getCapitalInjected() + "; bank room=" + g.auctionBidders().bankRoomFace());
    }

    /** Keep the original three audited loss months and paid paper; cause the remaining shortage after the final loss. */
    private static boolean prepareScarceBankMonth(Game g, KeptBench bench) throws Exception {
        KeptCheck.fx(() -> { underFloorMonth(g, false); return null; });
        double means = KeptCheck.fx(() -> g.getHouseholdBalance().offeringMeans());
        double held = KeptCheck.fx(() -> g.getHouseholdBalance().totalPaper());
        java.util.Set<Debt> prior = buyPriorPaper(g, bench);
        return KeptCheck.fx(() -> {
            underFloorMonth(g, false);
            for (Debt debt : prior) {
                KeptCheck.settledPaper(debt);
                KeptCheck.check("KPB1: the prior city paper is paid and registered to actual household holders",
                        debt.heldBy(Debt.Holder.HOUSEHOLDS) > 0);
            }
            double after = g.getHouseholdBalance().offeringMeans();
            System.out.println("  KPB1 paid prior paper m" + g.getMonth() + ": household paper=" + held + "->"
                    + g.getHouseholdBalance().totalPaper() + "; native offering means=" + means + "->" + after);
            KeptCheck.check("KPB1: actual paid city paper depletes native household offering means",
                    !prior.isEmpty() && g.getHouseholdBalance().totalPaper() > held && after < means);
            return underFloorMonth(g, true);
        });
    }

    static double[] scarceBankMonth(Game g, KeptBench bench) throws Exception {
        prepareScarceBankMonth(g, bench);
        double[] closed = KeptCheck.fx(() -> closedCredit(g));
        KeptCheck.fx(() -> {
            buyNonbankShares(g);
            KeptCheck.check("KPB1: after the RE write-off month the solvent bank is below even CAPITAL_MINIMUM's floor", belowFloor(g));
            KeptCheck.check("KPB1: the final loss leaves three native home offers and the world short of the planned paper", fundingIsShort(g));
            return null;
        });
        return closed;
    }

    private static double[] closedCredit(Game g) {
        Bank bank = g.getBank();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        return new double[] {g.getMonth(), bank.equity(), bank.getWeightedBook(), bank.getSectorAllowance(Sectors.REAL_ESTATE),
                bank.getCapitalFromHome(), bank.getCapitalInjected(), bank.getNetIncome(), bank.getTradingIncome(), bank.getMarkChange(),
                bank.getWrittenOff(Sectors.REAL_ESTATE), credit.getLoanPrincipal(Sectors.REAL_ESTATE),
                credit.getUninsuredPrincipal(Sectors.REAL_ESTATE), credit.getInterimPrincipal(Sectors.REAL_ESTATE),
                credit.getAssets(Sectors.REAL_ESTATE), g.getHouseholdBalance().offeringMeans(), g.getHouseholdBalance().totalPaper(),
                g.auctionBidders().bankRoomFace(), g.getCash()};
    }

    /** A disposable native replay selects preparation; the live case must still pass every original proof. */
    private static double[] qualifyingClose(Game g) throws Exception {
        java.lang.reflect.Field cadence = LongPlaytest.class.getDeclaredField("probeStop");
        cadence.setAccessible(true);
        int previousCadence = cadence.getInt(null);
        Runnable previousAfterMonth = KeptCheck.afterMonth;
        KeptBench bench = null;
        try {
            GameFiles files = GameFiles.scratch("keptcheck-paper-candidate");
            SaveWriter.Job job = KeptCheck.fx(() -> {
                SaveWriter.Job saved = g.prepareSaveForChecks(10, "KPB native credit candidate");
                return new SaveWriter.Job(files, 10, saved.data(), saved.history(), saved.map());
            });
            GameFiles.Result saved = job.write();
            if (!saved.whole()) throw new IllegalStateException("KPB candidate save/history failed: " + saved.message());
            if (job.map() != null && !Arrays.equals(job.map(), Files.readAllBytes(files.mapFile(10))))
                throw new IllegalStateException("KPB candidate map did not save whole");
            Game trial = KeptCheck.fx(() -> {
                Game copy = new Game(files);
                copy.loadGameSave(10);
                if (copy.getLoadFailure() != null || copy.getMonth() != g.getMonth())
                    throw new IllegalStateException("KPB candidate did not load: " + copy.getLoadFailure());
                return copy;
            });
            bench = KeptCheck.fx(() -> new KeptBench(trial));
            KeptBench trialBench = bench;
            KeptCheck.afterMonth = () -> auditMonth(trial, "candidate loss/settlement month");
            boolean under = prepareScarceBankMonth(trial, trialBench);
            double[] closed = KeptCheck.fx(() -> closedCredit(trial));
            System.out.println("  KPB1 uninjured candidate m" + g.getMonth() + ": completed native credit=" + Arrays.toString(closed));
            return under && KeptCheck.fx(() -> trial.getHouseholdBalance().offeringMeans() > 0) ? closed : null;
        } finally {
            KeptCheck.afterMonth = previousAfterMonth;
            cadence.setInt(null, previousCadence);
            if (bench != null) {
                KeptBench used = bench;
                KeptCheck.fx(() -> { used.release(); return null; });
            }
        }
    }

    /** Separate native world control: use the real month and GDP, and wait real played months for an existing panic. */
    static void worldControl(Game g) {
        CapitalFlows world = g.getCapitalFlows();
        for (int i = 0; i <= CapitalFlows.PANIC_MONTHS && world.isStopped(); i++) {
            KeptCheck.month(g);
            auditMonth(g, "world panic wait");
        }
        FundingWindow funding = new FundingWindow(g, "native world control");
        double hotIn = g.getBank().getHotMoneyIn(), hotOut = g.getBank().getHotMoneyOut();
        double before = world.getStock();
        double base = g.getDebtManager().worldRate();
        world.takeMonth(base, base, base, 0, g.getEconomyManager().getMonthGdpOverYear(), 0, 0, false, false, g.getMonth());
        double moved = world.getStock() - before;
        if (moved > 0) g.getBank().receiveHotMoney(moved);
        else if (moved < 0) g.getBank().returnHotMoney(-moved);
        g.getBank().setForeignDeposits(world.getStock());
        funding.in = g.getBank().getHotMoneyIn() - hotIn;
        funding.out = g.getBank().getHotMoneyOut() - hotOut;
        funding.bookings.put("+ bank HotMoneyIn", funding.in);
        funding.bookings.put("- bank HotMoneyOut", funding.out);
        funding.close();
        Auction.Bidders bidders = g.auctionBidders();
        double bid = Auction.worldAt(base + bidders.countryPremium() + CapitalFlows.MAX_SPREAD, bidders);
        System.out.println("  KPB1 world control m" + g.getMonth() + ": deposits=" + before + "->" + world.getStock()
                + "; world paper=" + world.getPaper() + "; native bidders=" + bidders + "; world bid=" + bid);
        KeptCheck.check("KPB1: the world has native room net of deposits and existing paper on actual GDP",
                !bidders.worldPanicking() && bidders.monthlyGdp() > 0 && bid > 0);
    }

    /** Fund actual eligible subscribers, then sell newly issued bank shares; there is no direct bank capital fallback. */
    static void bankControl(Game g) {
        Bank bank = g.getBank();
        double need = PANEL_SALES * ask(g);
        double wanted = Math.max(0, bank.capitalMinimum() * (bank.getWeightedBook() + Bank.RISK_CITY * need)
                - bank.equity()) + bank.capitalMinimum() * Bank.RISK_CITY * need;
        fundHouseholds(g, wanted * 2, true);
        FundingWindow funding = new FundingWindow(g, "final native bank subscriptions");
        double fromHome = bank.getCapitalFromHome(), fromAbroad = bank.getCapitalInjected();
        double shares = g.getEquity().getShares(Equity.BANK), equity = bank.equity();
        double home = g.getEquity().getRaisedHomeThisMonth(Equity.BANK);
        double raised = g.capitaliseBankForTest(wanted);
        double paidHome = g.getEquity().getRaisedHomeThisMonth(Equity.BANK) - home;
        funding.fromHouseholds = bank.getCapitalFromHome() - fromHome;
        funding.in = funding.fromHouseholds + bank.getCapitalInjected() - fromAbroad;
        funding.bookings.put("+ bank CapitalFromHome", funding.fromHouseholds);
        funding.bookings.put("+ bank CapitalInjected", bank.getCapitalInjected() - fromAbroad);
        funding.close();
        System.out.println("  KPB1 bank control m" + g.getMonth() + ": offered=" + wanted + "; raised=" + raised
                + "; paid home=" + paidHome + "; equity=" + equity + "->" + bank.equity()
                + "; room=" + g.auctionBidders().bankRoomFace() + "; all eight asks=" + need);
        KeptCheck.check("KPB1: native household subscriptions issue bank shares and cover the same enlarged eight-ask budget",
                raised > 0 && paidHome > 0 && g.getEquity().getShares(Equity.BANK) > shares && bank.equity() > equity
                        && g.auctionBidders().bankRoomFace() >= need);
    }

    /** Called by default KeptCheck and its focused mode: unchanged proceeds/settles/holders/lifetime laws, after a caused bank loss. */
    static void proof() throws Exception {
        // probePlay's private static skip counter belongs to its harness, not this scratch city.
        // Preserve the ordinary city's advisor schedule across this additional proof. No model
        // balance, audit opening or money flow is restored here.
        java.lang.reflect.Field cadence = LongPlaytest.class.getDeclaredField("probeStop");
        cadence.setAccessible(true);
        int previous = cadence.getInt(null);
        try {
            paperProof();
        } finally {
            int used = cadence.getInt(null);
            cadence.setInt(null, previous);
            System.err.println("  KCP1 scratch advisor skip counter: " + previous + "->" + used + "; restored=" + previous);
        }
    }

    /** The owned scratch city, with its played preparation audited independently of the ordinary city. */
    private static void paperProof() throws Exception {
        System.out.println("\n--- KPB1: panel paper after a real RE write-off month, every buyer through a native route ---");
        Game g = KeptCheck.playedCity(GameFiles.scratch("keptcheck-paper"));
        KeptBench bench = KeptCheck.fx(() -> new KeptBench(g));
        Runnable previousAfterMonth = KeptCheck.afterMonth;
        int[] auditedMonths = {0};
        try {
            KeptCheck.fx(() -> { worldControl(g); return null; });
            matureBorrower(g);
            // R3b-R: early credit headroom alone did not survive all three original settlements and paid capital.
            double[] qualified = KeptCheck.fx(g::getMonth) < 6000 ? qualifyingClose(g) : null;
            while (qualified == null && KeptCheck.fx(g::getMonth) < 6000) {
                KeptCheck.fx(() -> { LongPlaytest.probePlay(g, g.getMonth() + 100); return null; });
                matureBorrower(g);
                if (KeptCheck.fx(g::getMonth) >= 6000) break;
                qualified = qualifyingClose(g);
            }
            KeptCheck.check("KPB1: uninjured native credit qualifies the whole loss/paid-capital sequence", qualified != null);
            if (qualified == null) return; // The failed premise must not run an unqualified destructive proof.
            int beforeLossMonths = KeptCheck.fx(g::getMonth);
            KeptCheck.afterMonth = () -> {
                if (previousAfterMonth != null) previousAfterMonth.run();
                auditMonth(g, "completed loss/settlement month");
                auditedMonths[0]++;
            };
            double[] actual = scarceBankMonth(g, bench);
            System.out.println("  KPB1 selected live close: " + Arrays.toString(actual) + "; qualifying replay=" + Arrays.toString(qualified));
            KeptCheck.check("KPB1: the selected replay and live native credit close agree", Arrays.equals(actual, qualified));
            KeptCheck.fx(() -> {
                double oldCash = g.getCash();
                FundingWindow funding = new FundingWindow(g, "issuer endowment");
                // Only the issuer is sized through its documented fixture setter. Every buyer and the completed RE loss remain native.
                g.setCashForTest(ISSUER_CASH);
                KeptCheck.check("KCP1 audit: the issuer endowment is nonzero at the original audit tolerance",
                        Math.abs(ISSUER_CASH - oldCash) > MoneyAudit.CENT);
                // Opt-in mutation: retain the actual endowment but omit exactly its booking.
                if (!Boolean.getBoolean("keptcheck.omitIssuerBooking"))
                    funding.injection("fixture issuer setCashForTest", ISSUER_CASH - oldCash, 0);
                funding.close();
                double each = ask(g);
                System.out.println("  KPB1 explicit issuer fixture m" + g.getMonth() + ": cash=" + oldCash + "->" + g.getCash()
                        + "; actual each ask=" + each + "; all eight asks=" + PANEL_SALES * each);
                KeptCheck.check("KPB1: the explicitly sized issuer's actual eight asks exceed three native bank offers", fundingIsShort(g));
                Bank bank = g.getBank();
                KeptCheck.check("KPB1: sizing only the issuer leaves the real positive bank under-floor with zero paper room",
                        !bank.isInsolvent() && bank.equity() > 0
                                && bank.equity() < BankRules.Dial.CAPITAL_MINIMUM.min * bank.getWeightedBook()
                                && g.auctionBidders().bankRoomFace() == 0);
                return null;
            });
            KeptCheck.roomForThePanelsPaper(g, "after the caused RE loss", PANEL_SALES);
            KeptCheck.check("KPB1: all panel asks are prepared while the bank still has zero native room",
                    KeptCheck.fx(() -> g.auctionBidders().bankRoomFace() == 0));
            Debt term = KeptCheck.sellPiece(g, bench, longestTerm(), KeptCheck.fx(() -> g.minimumIssueSize() * 3));
            Debt linked = KeptCheck.sellPiece(g, bench, longestLinked(), KeptCheck.fx(() -> g.minimumIssueSize() * 3));
            KeptCheck.sellPaper(g, bench);
            KeptCheck.fx(() -> {
                if (term != null) KeptCheck.settledPaper(term);
                if (linked != null) KeptCheck.settledPaper(linked);
                return null;
            });
            KeptCheck.panelPaperLive(g, bench, term, linked, "in the caused under-floor fixture", KeptCheck.MONTHS * 4);
            KeptCheck.fx(() -> { bankControl(g); return null; });
            KeptCheck.check("KCP1 audit: every actual loss month and the panel settlement were audited",
                    auditedMonths[0] >= 4 && auditedMonths[0] == KeptCheck.fx(g::getMonth) - beforeLossMonths);
            KeptCheck.fx(() -> { highScaleHouseholds(g); return null; });
        } finally {
            KeptCheck.afterMonth = previousAfterMonth;
            KeptCheck.fx(() -> { bench.release(); return null; });
        }
    }
}
