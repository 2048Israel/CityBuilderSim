package ham.citybuildersim;

import ham.citybuildersim.ui.KeptBench;
import java.util.List;

/**
 * Native buyer liquidity for KeptCheck's paper, and a completed RE-loss month that tests it (KPB1).
 * WHY: a bank below even the regulator's floor can legitimately sell too few new shares; a page's
 * paper fixture must also cause the households' and debt-free firms' room, rather than recapitalise it.
 */
final class KeptPaperFixture {
    private KeptPaperFixture() {}

    static double ask(Game g) {
        return Math.max(g.minimumIssueSize() * 3, g.getCash() / 40);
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
        if (buyer != null) buyer.addCash(idle + pending);
        KeptCheck.check("fixture: a debt-free business has native idle wealth for paper " + at,
                buyer != null && credit.getPrincipal(buyer.key()) == 0 && g.auctionBidders().firmsIdle() >= idle);
        return buyer;
    }

    /** Credit actual eligible cells; spareForPaper/offeringMeans, rather than a copied budget formula, close the loop. */
    static void fundHouseholds(Game g, double target, boolean shares) {
        HouseholdBalance households = g.getHouseholdBalance();
        List<Household> cells = households.cells();
        double[] weights = new double[cells.size()];
        for (int i = 0; i < cells.size(); i++) {
            Household c = cells.get(i);
            if (!c.isEmpty() && c.canInvest() && !c.isGoingShort() && households.debtFreeShare(c) > 0
                    && (!shares || c.tradesShares())) weights[i] = c.households;
        }
        double credited = 0;
        for (int i = 0; i < 12; i++) {
            double means = shares ? households.offeringMeans() : households.spareForPaper();
            if (means >= target) break;
            credited += households.creditByWeight(Math.scalb(target, i), weights);
        }
        KeptCheck.check("fixture: native " + (shares ? "share subscribers" : "paper buyers") + " can fund their target " + target
                + " after creditByWeight (credited " + credited + ")",
                (shares ? households.offeringMeans() : households.spareForPaper()) >= target);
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
     */
    static void underFloorMonth(Game g, boolean paidOffers) {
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
        KeptCheck.check("KPB1: after the RE write-off month the solvent bank is below even CAPITAL_MINIMUM's floor",
                !bank.isInsolvent() && bank.equity() > 0
                        && bank.equity() < BankRules.Dial.CAPITAL_MINIMUM.min * bank.getWeightedBook()
                        && g.auctionBidders().bankRoomFace() == 0);
    }

    /** Insured young-city mortgages are the treasury's loss; first grow a native uninsured RE book large enough to test the bank. */
    static void matureBorrower(Game g) {
        Bank bank = g.getBank();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        int started = g.getMonth();
        while (g.getMonth() < 6000) {
            double available = (credit.getUninsuredPrincipal(Sectors.REAL_ESTATE)
                    - credit.getInterimPrincipal(Sectors.REAL_ESTATE)) * BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT;
            if (!bank.isInsolvent() && bank.equity() > 0
                    && available > 2 * (bank.equity() + bank.getSectorAllowance(Sectors.REAL_ESTATE))) break;
            LongPlaytest.probePlay(g, g.getMonth() + 100);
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
                * (bank.getWeightedBook() + Bank.RISK_CITY * (KeptCheck.PAPER.length + 2) * ask(g));
        double preferred = g.isPreferredOfferPending() ? g.preferredOfferSize() : 0;
        double home = 3 * g.getHouseholdBalance().offeringMeans();
        double world = Math.max(0, g.getEquity().getTrailingIncome(Equity.BANK))
                / Equity.requiredYield(DebtManager.WORLD_BASE_RATE);
        double lacks = Math.max(0, target - bank.equity() - preferred);
        System.out.println("  KPB1 actual funding m" + g.getMonth() + ": target equity=" + target
                + "; after preferred lacks=" + lacks + "; three native home offers at most=" + home
                + "; world funded equity at most=" + world);
        return lacks > home && target > world;
    }

    /** Buy actual city paper before the final loss; paid holdings, rather than a cash setter, cause scarce subscribers. */
    static void scarceBankMonth(Game g, KeptBench bench) throws Exception {
        KeptCheck.fx(() -> { underFloorMonth(g, false); return null; });
        double means = KeptCheck.fx(() -> g.getHouseholdBalance().offeringMeans());
        double held = KeptCheck.fx(() -> g.getHouseholdBalance().totalPaper());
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
        KeptCheck.fx(() -> {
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
            // At most three further native paid subscriptions fit the live loss book; then finish that real loss month.
            underFloorMonth(g, true);
            return null;
        });
    }

    /** Separate native world control: use the real month and GDP, and wait real played months for an existing panic. */
    static void worldControl(Game g) {
        CapitalFlows world = g.getCapitalFlows();
        for (int i = 0; i <= CapitalFlows.PANIC_MONTHS && world.isStopped(); i++) KeptCheck.month(g);
        double before = world.getStock();
        double base = g.getDebtManager().worldRate();
        world.takeMonth(base, base, base, 0, g.getEconomyManager().getMonthGdp(), 0, 0, false, false, g.getMonth());
        double moved = world.getStock() - before;
        if (moved > 0) g.getBank().receiveHotMoney(moved);
        else if (moved < 0) g.getBank().returnHotMoney(-moved);
        g.getBank().setForeignDeposits(world.getStock());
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
        double need = (KeptCheck.PAPER.length + 2) * ask(g);
        double wanted = Math.max(0, bank.capitalMinimum() * (bank.getWeightedBook() + Bank.RISK_CITY * need)
                - bank.equity()) + bank.capitalMinimum() * Bank.RISK_CITY * need;
        fundHouseholds(g, wanted * 2, true);
        double shares = g.getEquity().getShares(Equity.BANK), equity = bank.equity();
        double home = g.getEquity().getRaisedHomeThisMonth(Equity.BANK);
        double raised = g.capitaliseBankForTest(wanted);
        double paidHome = g.getEquity().getRaisedHomeThisMonth(Equity.BANK) - home;
        System.out.println("  KPB1 bank control m" + g.getMonth() + ": offered=" + wanted + "; raised=" + raised
                + "; paid home=" + paidHome + "; equity=" + equity + "->" + bank.equity()
                + "; room=" + g.auctionBidders().bankRoomFace() + "; all eight asks=" + need);
        KeptCheck.check("KPB1: native household subscriptions issue bank shares and cover the same enlarged eight-ask budget",
                raised > 0 && paidHome > 0 && g.getEquity().getShares(Equity.BANK) > shares && bank.equity() > equity
                        && g.auctionBidders().bankRoomFace() >= need);
    }

    /** Called by default KeptCheck and its focused mode: unchanged proceeds/settles/holders/lifetime laws, after a caused bank loss. */
    static void proof() throws Exception {
        System.out.println("\n--- KPB1: panel paper after a real RE write-off month, every buyer through a native route ---");
        Game g = KeptCheck.playedCity(GameFiles.scratch("keptcheck-paper"));
        KeptBench bench = KeptCheck.fx(() -> new KeptBench(g));
        try {
            KeptCheck.fx(() -> { worldControl(g); matureBorrower(g); return null; });
            scarceBankMonth(g, bench);
            KeptCheck.fx(() -> {
                double oldCash = g.getCash();
                // Only the issuer is sized through its documented fixture setter. Every buyer and the completed RE loss remain native.
                g.setCashForTest(40_000_000);
                double each = ask(g);
                System.out.println("  KPB1 explicit issuer fixture m" + g.getMonth() + ": cash=" + oldCash + "->" + g.getCash()
                        + "; actual each ask=" + each + "; all eight asks=" + (KeptCheck.PAPER.length + 2) * each);
                KeptCheck.check("KPB1: the explicitly sized issuer's actual eight asks exceed three native bank offers", fundingIsShort(g));
                Bank bank = g.getBank();
                KeptCheck.check("KPB1: sizing only the issuer leaves the real positive bank under-floor with zero paper room",
                        !bank.isInsolvent() && bank.equity() > 0
                                && bank.equity() < BankRules.Dial.CAPITAL_MINIMUM.min * bank.getWeightedBook()
                                && g.auctionBidders().bankRoomFace() == 0);
                return null;
            });
            KeptCheck.roomForThePanelsPaper(g, "after the caused RE loss", KeptCheck.PAPER.length + 2);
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
        } finally {
            KeptCheck.fx(() -> { bench.release(); return null; });
        }
    }
}
