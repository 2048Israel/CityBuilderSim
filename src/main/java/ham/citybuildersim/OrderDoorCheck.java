package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * An order at the door (FB15, 2026-11-20): a landlord's order sized, and its
 * owners asked, at the price buildFor() charges; a project's order the lender
 * says no to asked again of half, down to one.
 *
 * WHY: HN1 left two rows (docs/queue/HN1-notes.md, section 6). HN1-A: while
 * the city buys materials in, the planner prices a landlord's home 2-5% under
 * the door (BusinessInvestment.getCostOf() at the builders' materials price,
 * buildFor() at the market's draw), and consider() raised the owners' money to
 * the plan's down payment exactly, so the door said "needs more of its own for
 * the 15% down payment" even on one block, and an order of more lost half of
 * it. HN1-B: consider()'s order with no mortgage was still all or nothing at
 * the door on the bank's capital, where HN1 had made the landlords' a halving.
 *
 * The city is the ensemble's AUTO2 seed 12, founded and played as the
 * ensemble plays it, to month FROM. There the two conditions of HN1-A's edge
 * that are prices are set by hand (FS9): the yard left YARD_SHARE of a block's
 * materials, and the market's materials, made here and imported, at DEAR over
 * the planner's world price (GoodsMarket.setLocalPrice(), setWorldPrices()).
 * WHY: the harness searched m200-420 for the first month the played landlord
 * stood at the edge, and on HT1's path (0.9.184) none did: the door was at or
 * under the planner in 170 of 220 months, the yard holding a block or the
 * market's materials cheaper than the world's. Each order is then put to
 * Game.consider() itself, by reflection (as BankFailureCheck puts one to
 * retire()), between months, on the till the fixture sets.
 *
 * What this has to prove:
 *   1. the fixture: a month whose landlord is past its first year and asks its
 *      register for nothing on two blocks, holds nothing abroad, whose quote
 *      supports an issue, whose yard is short of a block's materials so the
 *      door's price of one is over the planner's (both set by hand, the
 *      market's price read back at the door's draw), the lender's test passing
 *      two on the down payment at the door's price and the bank not short of
 *      capital for them; and a shopkeeper whose register and money abroad
 *      bring its till at the door to under half a store. Ground for three
 *      blocks, and later for SIX stores, is bought a plot at a time, as the
 *      ensemble's player buys it (Game.buyLandBlock());
 *   2. HN1-A: the order is priced as the door charges (the order's price of
 *      one and of two, the build card's lender test); an order of one, the
 *      till empty and the owners asked for its down payment, is built on a
 *      mortgage, not held at the door; an order of two the same way is built
 *      whole, not halved at the door;
 *   3. HN1-B: an order of SIX stores whose slice carries its interest, the
 *      bank's capital rule letting no borrower's debt grow and the till
 *      holding one at the door's price but not six, is built in part: the
 *      largest the till buys outright, paid at the door's price, in
 *      the advisor's words, and not left marked as refused for capital; from
 *      the other side, a till short of one is held whole, in the bank's words;
 *      and with the bank shut, as past the default point, the order is held
 *      whole with the till holding one, as on main (REV-FB15: there the till is
 *      the sector's last money).
 */
public class OrderDoorCheck {

    static PrintStream out;
    static int fails;

    /** The ensemble's seed HN1's harness plays (HousingDoorCheck.SEED). */
    static final int SEED = 12;
    /** The month the city is played to, the edge's prices then set by hand (FS9: no search). */
    static final int FROM = 200;
    /** ★ The yard the fixture leaves, a share of one block's materials: short of a block, as main's own edge was (204 of 377 at m206). */
    static final double YARD_SHARE = .5;
    /** ★ The market's materials at the door over the planner's world price, set by hand: within HN1-A's measured 2-5%. */
    static final double DEAR = .035;
    /** The ensemble's AUTO2: the autopilot at this target, every month (Ensemble.TARGET). */
    static final double TARGET = .02;
    static final String RE = Sectors.REAL_ESTATE;
    static final String BLOCK = "Low-Rise Apartments", STORE = "Convenience Store";
    /** The project's order, and its till in stores at the door's price: one, and not two. */
    static final long SIX = 6;
    static final double TILL = 1.5, SHORT_TILL = .5;
    /** The plots the fixture may buy for its ground. */
    static final int MAX_PLOTS = 60;
    /** What the households' means for an offering stand at, over the order's down payment, once the fixture has lifted them: the offering is taken whole, never pro rata of a shortfall. */
    static final double OWNERS_COVER = 2;
    /** The rounds the fixture lifts the households' savings in, each reading the model's means after it (liftOwnersMeans()). */
    static final int LIFT_ROUNDS = 30;

    static void check(String label, boolean ok) {
        out.println((ok ? "  ok   " : "  FAIL ") + label);
        if (!ok) fails++;
    }

    static boolean near(double a, double b) {
        return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.max(Math.abs(a), Math.abs(b)));
    }

    /** What buildFor() charges for n of these, read as HousingDoorCheck reads the door: the quote and the plot. */
    static double door(Game g, BuildingsTemplate t, long n) {
        return g.quoteBuild(t, n).total + g.getLandManager().priceFor(t.getLandSqFt() * n, t.getSector(), Game.groundUse(t));
    }

    static boolean ground(Game g, BuildingsTemplate t, long n) {
        return g.getLandManager().canAllocate(t.getLandSqFt() * n, t.getSector(), Game.groundUse(t));
    }

    /** What its register would ask its owners for on this cost (Equity.raiseFor()); nothing for a sector not listed. */
    static double raise(Game g, String sector, double cost) {
        int c = Equity.indexOf(sector);
        if (c < 0) return 0;
        SectorBooks.SectorMonth books = g.getSectorBooks().get(sector);
        return g.getEquity().raiseFor(c, books.totalAssets(), books.equity(), cost);
    }

    /** Past its first year and asking its register for nothing on this cost. */
    static boolean raisesNothing(Game g, String sector, double cost) {
        int c = Equity.indexOf(sector);
        Equity.Regime r = c < 0 ? null : g.getEquity().getRegime(c);
        return (r == Equity.Regime.NORMAL || r == Equity.Regime.BAD) && raise(g, sector, cost) == 0;
    }

    /** The lender's test of n blocks with the down payment at the door's price in hand, as lenderReads() asks it. */
    static boolean lenderPasses(Game g, BuildingsTemplate t, long n) {
        Game.LenderTest lt = g.lenderTest(RE, t);
        BusinessInvestment bi = g.getBusinessInvestment();
        return Mortgage.decide(n, k -> door(g, t, k), Mortgage.ownFundsFor(door(g, t, n)), lt.noi(), lt.tested(),
                k -> bi.carryOf(t, k, lt.insured())).quantity() == n;
    }

    /**
     * Lifts the households' savings until their means for an offering, the model's own (HouseholdBalance.offeringMeans(),
     * subscribe()'s weighing), stand at `lift` or over it: every cell with households in it by the same sum a household,
     * the shortfall over the share of the excess a household puts in, doubled each round after the first (a cell's
     * cushion and its debt-free share take part of each), the model's figure read after every round. The households' means
     * are the owners' means on this order (the world's side of the offering buys only on a trailing yield, which is the
     * town's own and not the fixture's to cause).
     */
    static void liftOwnersMeans(Game g, double lift) {
        HouseholdBalance hb = g.getHouseholdBalance();
        double people = 0;
        for (Household c : hb.cells()) if (!c.isEmpty()) people += c.households;
        for (int round = 0; round < LIFT_ROUNDS && people > 0 && hb.offeringMeans() < lift; round++) {
            double per = (lift - hb.offeringMeans()) / (HouseholdBalance.SHARE_OF_EXCESS * people) * Math.pow(2, round);
            for (Household c : hb.cells()) if (!c.isEmpty()) c.savings += per;
        }
    }

    /** HN1-A's landlord at its edge, its ground apart (bought: buyGround()), read and never acted on. */
    static boolean landlordAtTheEdge(Game g) {
        BuildingsTemplate block = LongPlaytest.template(g, BLOCK);
        if (block == null) return false;
        EconomyManager em = g.getEconomyManager();
        BusinessDebtManager credit = em.getBusinessDebtManager();
        int c = Equity.indexOf(RE);
        double one = door(g, block, 1), two = door(g, block, 2);
        return c >= 0 && raisesNothing(g, RE, one) && raisesNothing(g, RE, two) && g.getExchange().quoteSupportsIssue(c)
                && em.getForeignAssets(RE) == 0 && credit.isLendingOpen() && !credit.isBorrowingBlocked(RE)
                && one > g.getBusinessInvestment().getCostOf(block, 1) * (1 + 1e-6)
                && lenderPasses(g, block, 1) && lenderPasses(g, block, 2)
                && !credit.mortgageShortOfCapital(RE, two - Mortgage.ownFundsFor(two));
    }

    /** What the shopkeeper's register raises on SIX and it holds abroad: what reaches its till before the door. */
    static double shopBrings(Game g, BuildingsTemplate store) {
        String shop = store.getSector();
        return raise(g, shop, g.getBusinessInvestment().getCostOf(store, SIX)) + g.getEconomyManager().getForeignAssets(shop);
    }

    /** A shopkeeper HN1-B's order can be put to: lending open, not banned, and bringing under half a store to its till. */
    static boolean shopkeeperReady(Game g) {
        BuildingsTemplate store = LongPlaytest.template(g, STORE);
        if (store == null) return false;
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        return credit.isLendingOpen() && !credit.isBorrowingBlocked(store.getSector())
                && shopBrings(g, store) <= SHORT_TILL * door(g, store, 1);
    }

    /** Free ground for n of these, bought the cheapest plot at a time while the city can pay; how many plots it took. */
    static int buyGround(Game g, BuildingsTemplate t, long n) {
        int bought = 0;
        while (!ground(g, t, n) && bought < MAX_PLOTS && g.buyLandBlock()) bought++;
        return bought;
    }

    /**
     * HN1-A's two prices, by hand: the yard left YARD_SHARE of a block, and the market's materials, the makers' and the
     * world's landed, at DEAR over what the planner prices them at (BuildingManager.getConstructionMaterialPrice()). The
     * landed price's freight moves with the world price it is set from (bandFreight()), so the set is repeated to its fixed point.
     */
    static void shortAndDear(Game g, BuildingsTemplate block) {
        g.getBuildingManager().setConstructionMaterials((long) (block.getConstructionMaterials() * YARD_SHARE));
        GoodsMarket mat = g.getMarkets().get(Good.MATERIALS);
        double dear = dearPrice(g);
        mat.setLocalPrice(dear);
        for (int i = 0; i < 8; i++) mat.setWorldPrices(dear / mat.getExchangeRate() - mat.freightChange(), mat.getWorldExportSet());
    }

    /** What the fixture prices the market's materials at: DEAR over the planner's price. */
    static double dearPrice(Game g) {
        return g.getBuildingManager().getConstructionMaterialPrice() * (1 + DEAR);
    }

    /** Each condition of the edge, printed, so a fixture that misses it says which. */
    static void edgeParts(Game g, BuildingsTemplate block) {
        EconomyManager em = g.getEconomyManager();
        BusinessDebtManager credit = em.getBusinessDebtManager();
        int c = Equity.indexOf(RE);
        double one = door(g, block, 1), two = door(g, block, 2);
        out.printf(Locale.ROOT, "  a block at the door %.4f (the quote %.4f), the planner %.4f%n", one, g.quoteBuild(block, 1).total, g.getBusinessInvestment().getCostOf(block, 1));
        HouseholdBalance households = g.getHouseholdBalance();
        double borrowed = 0, bills = 0;
        for (Household h : households.cells()) {
            borrowed += h.borrowed * h.households;
            bills += h.emergencyBill * h.households;
        }
        out.printf(Locale.ROOT, "  native card inputs: people %d, card book %.12g, borrowed this month %.12g, loan fees %.12g, interest %.12g, unexpected bills %.12g%n",
                g.getPopulationManager().getPopulation(), households.totalDebt(), borrowed, households.totalLoanFees(), households.totalInterest(), bills);
        Game.LenderTest lender = g.lenderTest(RE, block);
        BusinessInvestment investment = g.getBusinessInvestment();
        long passedOne = Mortgage.decide(1, k -> door(g, block, k), Mortgage.ownFundsFor(one), lender.noi(), lender.tested(),
                k -> investment.carryOf(block, k, lender.insured())).quantity();
        long passedTwo = Mortgage.decide(2, k -> door(g, block, k), Mortgage.ownFundsFor(two), lender.noi(), lender.tested(),
                k -> investment.carryOf(block, k, lender.insured())).quantity();
        out.printf(Locale.ROOT, "  at m%d: door one %.12g, two %.12g; the register would raise %.12g and %.12g; NOI %.12g, tested rate %.12g; lender quantities %d/1 and %d/2; tested orders asked %d, passed %d%n",
                g.getMonth(), one, two, raise(g, RE, one), raise(g, RE, two), lender.noi(), lender.tested(), passedOne, passedTwo, asked, passed);
        out.printf("  the edge's parts: ground for three %b; listed %b, regime %s, raises nothing on one %b and two %b;"
                        + " quote supports an issue %b; nothing abroad %b; lending open and not banned %b; door over planner %b;"
                        + " lender passes one %b and two %b; bank not short for two %b; shopkeeper ready %b%n",
                ground(g, block, 3), c >= 0, c < 0 ? "-" : g.getEquity().getRegime(c), raisesNothing(g, RE, one),
                raisesNothing(g, RE, two), c >= 0 && g.getExchange().quoteSupportsIssue(c), em.getForeignAssets(RE) == 0,
                credit.isLendingOpen() && !credit.isBorrowingBlocked(RE),
                one > g.getBusinessInvestment().getCostOf(block, 1) * (1 + 1e-6), lenderPasses(g, block, 1),
                lenderPasses(g, block, 2), !credit.mortgageShortOfCapital(RE, two - Mortgage.ownFundsFor(two)), shopkeeperReady(g));
    }

    /** What the landlord's order told the door: asked, its price of one and of the order, the till, what the lender passed. */
    static long asked, passed;
    static double priceOne, priceAsked, tillAtOrder;
    /** What the project's order told the door: the till, and the slice that carries its interest. */
    static double tillAtProject;
    static long carried;

    static void consider(Game g, BusinessInvestment.Decision d) throws Exception {
        Method investor = Game.class.getDeclaredMethod("sectorInvestor", String.class);
        investor.setAccessible(true);
        Method consider = Game.class.getDeclaredMethod("consider", BusinessInvestment.Decision.class, Investor.class);
        consider.setAccessible(true);
        consider.invoke(g, d, investor.invoke(g, d.sector));
    }

    /** A failed played premise gets a native input control, without moving the tested city's edge. */
    static void traceClosedCards() throws Exception {
        Game closed = new Game(GameFiles.scratch("orderdoor-closed-cards"), LongPlaytest.played(null));
        PrintStream quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        System.setOut(quiet);
        try {
            closed.run();
            closed.getHouseholdBalance().setCardLenderOpenForHarness(false);
            foundAndPlay(closed);
            BuildingsTemplate block = LongPlaytest.template(closed, BLOCK);
            buyGround(closed, block, 3);
            shortAndDear(closed, block);
            Method refresh = Game.class.getDeclaredMethod("refreshLand");
            refresh.setAccessible(true);
            refresh.invoke(closed);
        } finally {
            LongPlaytest.out = was;
            System.setOut(out);
        }
        out.println("  diagnostic control: identical founding and plan, card lending held shut from the first month");
        edgeParts(closed, LongPlaytest.template(closed, BLOCK));
    }

    /** Independent orders start with the prepared town's real cash, material stock and holdings. */
    static Game independent(Game prepared, String label) throws Exception {
        if (!prepared.prepareSaveForChecks(10, "order-door independent case").write().whole())
            throw new AssertionError("The prepared order-door snapshot was not written whole");
        GameFiles from = prepared.getGameFiles(), files = GameFiles.scratch("orderdoor-" + label);
        java.nio.file.Files.createDirectories(files.saveFile(10).getParent());
        java.nio.file.Files.createDirectories(files.historyFile(10).getParent());
        java.nio.file.Files.copy(from.saveFile(10), files.saveFile(10));
        java.nio.file.Files.copy(from.historyFile(10), files.historyFile(10));
        Game copy = new Game(files);
        PrintStream real = System.out;
        try (PrintStream silence = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(silence);
            copy.loadGameSave(10);
        } finally {
            System.setOut(real);
        }
        if (copy.getLoadFailure() != null || copy.getMonth() != prepared.getMonth())
            throw new AssertionError("The independent order-door snapshot did not load");
        // These are the fixture's explicit price inputs, not a month's settled market.
        shortAndDear(copy, LongPlaytest.template(copy, BLOCK));
        Method refreshLand = Game.class.getDeclaredMethod("refreshLand");
        refreshLand.setAccessible(true);
        refreshLand.invoke(copy);
        watch(copy);
        return copy;
    }

    static void watch(Game g) {
        g.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void invested(BusinessInvestment.Decision decision, double cash, double perUnitProfit, Game.Afford found) {
                tillAtProject = cash;
                carried = found.quantity();
            }
            @Override public void mortgaged(long a, java.util.function.LongToDoubleFunction costOf, double cash,
                                            double noiPerUnit, double annualRate, Mortgage.Decision found) {
                asked = a;
                priceOne = costOf.applyAsDouble(1);
                priceAsked = costOf.applyAsDouble(a);
                tillAtOrder = cash;
                passed = found.quantity();
            }
        });
    }

    /** The planner can carry a full order whose real material and zoned-ground bill the bank refuses. */
    static void paidInvoiceBounds() throws Exception {
        out.println("--- 4. A project's paid materials and ground bound the capital retry ---");
        boolean exact = true;
        for (int cap : new int[] {1, 2, 3, 4, 5, 6, 7, 8, 96}) {
            Game game = InvestCheck.groceryOrderCity();
            BuildingManager bm = game.getBuildingManager();
            BuildingsTemplate store = bm.getTemplateByName("Small Grocery Store");
            String sector = store.getSector();
            EconomyManager economy = game.getEconomyManager();
            BusinessDebtManager credit = economy.getBusinessDebtManager();
            LandManager land = game.getLandManager();
            double shell = bm.nonMaterialCost(Fitout.of(game, store, 1));
            land.setPricePerSqFt(4 * shell / store.getLandSqFt());
            land.getZoning().set(sector, Zoning.Size.KM2, LandManager.km2(3 * store.getLandSqFt()), .4);
            bm.setConstructionMaterials(store.getConstructionMaterials() / 2);
            GoodsMarket mat = game.getMarkets().get(Good.MATERIALS);
            double dear = 16 * shell / store.getConstructionMaterials();
            mat.setLocalPrice(dear);
            for (int i = 0; i < 8; i++) mat.setWorldPrices(dear / mat.getExchangeRate() - mat.freightChange(), mat.getWorldExportSet());
            credit.setCapitalRule(0, false);
            game.getBusinessInvestment().setOrderWaitOutput(null);
            var retail = game.getSectors().retail();
            retail.setStoreSellPrice(retail.getFoodPrice() + door(game, store, Math.max(5, cap)) / retail.unitsOf(store));
            double target = (door(game, store, 4) + door(game, store, 5)) / 2;
            double quote = door(game, store, cap);
            economy.setSectorCash(sector, target - raise(game, sector, quote) - economy.getForeignAssets(sector));
            double principal = credit.getPrincipal(sector);
            double[] invoices = new double[cap + 1];
            for (int n = 1; n <= cap; n++) invoices[n] = door(game, store, n);
            Game.FundingRetry[] work = new Game.FundingRetry[1];
            game.watchOrders(new BusinessInvestment.OrderWatch() {
                @Override public void invested(BusinessInvestment.Decision d, double cash, double each, Game.Afford found) {
                    tillAtProject = cash;
                    carried = found.quantity();
                }
                @Override public void fundingRetried(BusinessInvestment.Decision d, Game.FundingRetry trace) {
                    work[0] = trace;
                }
            });
            tillAtProject = -1;
            carried = 0;
            consider(game, new BusinessInvestment.Decision(sector, store, cap, "paid invoice bound", true));
            int best = 0;
            for (int n = 1; n <= cap; n++)
                if (invoices[n] - tillAtProject <= Game.SHORTFALL_DUST * Math.max(1, invoices[n])) best = n;
            long actual = bm.getStack(store).getUnderConstruction();
            exact &= carried == cap && actual == best && best == Math.min(4, cap)
                    && near(tillAtProject - economy.getSectorCash(sector), invoices[best])
                    && credit.getPrincipal(sector) == principal && !credit.wasProjectRefusedForCapital(sector);
            if (cap == 96) {
                int shellCap = Math.min(cap - 1, (int) Math.floor(tillAtProject / economy.withBuildersTax(shell)));
                long oldAttempts = 2 + shellCap - best;
                out.printf("  %d stores: carries %d, chooses %d (oracle %d), till %.4f, paid %.4f, former shell-only retries %d, %s%n",
                        cap, carried, actual, best, tillAtProject, invoices[best], oldAttempts, work[0]);
                check("a real material and land refusal excludes at least 70 sizes before repeating the paid invoice",
                        ground(game, store, 96) && credit.projectFundingCeiling(sector) == 0 && best == 4 && oldAttempts > 70
                                && work[0] != null && work[0].attempts() < 10 && work[0].invoiceChecks() < 12
                                && work[0].excludedRanges() > 0 && work[0].excludedQuantities() >= 70);
            }
        }
        check("the native retry chooses the exhaustive paid-invoice winner at every small cap and the deep cap, conserving cash and debt", exact);
    }

    /** Cheap local material is unavailable, so the winner imports it and borrows part of its invoice. */
    static void importedInvoiceBounds() throws Exception {
        out.println("--- 5. Imported materials and a finite loan at the order door ---");
        Game game = InvestCheck.groceryOrderCity();
        BuildingManager bm = game.getBuildingManager();
        BuildingsTemplate store = bm.getTemplateByName("Small Grocery Store");
        String sector = store.getSector();
        EconomyManager economy = game.getEconomyManager();
        BusinessDebtManager credit = economy.getBusinessDebtManager();
        GoodsMarket material = game.getMarkets().get(Good.MATERIALS);
        double shell = bm.nonMaterialCost(Fitout.of(game, store, 1));
        double materials = store.getConstructionMaterials();
        material.setLocalPrice(.01 * shell / materials);
        double landed = 8 * shell / materials;
        for (int i = 0; i < 8; i++)
            material.setWorldPrices(landed / material.getExchangeRate() - material.freightChange(), material.getWorldExportSet());
        game.getSectors().materials().setStock(Good.MATERIALS, 0);
        bm.setConstructionMaterials(0);
        game.getBusinessInvestment().setOrderWaitOutput(null);
        game.getLandManager().setPricePerSqFt(shell / store.getLandSqFt() / 100);
        int requested = 96;
        double[] invoices = new double[requested + 1];
        for (int n = 1; n <= requested; n++) invoices[n] = door(game, store, n);
        double target = (invoices[8] + invoices[9]) / 2;
        credit.setAssets(sector, target * 10);
        credit.setCapitalRule(Double.POSITIVE_INFINITY, false);
        credit.setProjectBudget(target / 4);
        double room = credit.projectFundingCeiling(sector);
        var retail = game.getSectors().retail();
        retail.setStoreSellPrice(retail.getFoodPrice() + invoices[requested] / retail.unitsOf(store));
        economy.setSectorCash(sector, target - (room - BusinessDebtManager.feeOn(room))
                - raise(game, sector, invoices[requested]) - economy.getForeignAssets(sector));

        Game.FundingRetry[] retry = new Game.FundingRetry[1];
        double[] till = {0};
        long[] carried = {0};
        game.watchOrders(new BusinessInvestment.OrderWatch() {
            @Override public void invested(BusinessInvestment.Decision d, double cash, double each, Game.Afford found) {
                till[0] = cash;
                carried[0] = found.quantity();
            }
            @Override public void fundingRetried(BusinessInvestment.Decision d, Game.FundingRetry work) {
                retry[0] = work;
            }
        });
        double principal = credit.getPrincipal(sector);
        consider(game, new BusinessInvestment.Decision(sector, store, requested, "imported invoice bound", true));

        int best = 0;
        for (int n = 1; n <= requested; n++) {
            double need = invoices[n] - till[0];
            if (need <= Game.SHORTFALL_DUST * Math.max(1, invoices[n]) || Game.grossedForFee(need) <= room) best = n;
        }
        long actual = bm.getStack(store).getUnderConstruction();
        out.printf("  %,d asked, %,d carried, %,d funded (exhaustive %,d), till %.4f, room %.4f, %s%n",
                requested, carried[0], actual, best, till[0], room, retry[0]);
        check("the imported-material order borrows for the exhaustive largest passing count", ground(game, store, requested)
                && carried[0] == requested && actual == best && best == 8 && room > 0 && invoices[best] > till[0]
                && near(credit.getPrincipal(sector) - principal, Game.grossedForFee(invoices[best] - till[0])));
        check("actual supplier availability and gross loan room skip the refused counts",
                retry[0] != null && retry[0].attempts() == 2 && retry[0].excludedQuantities() == requested - best - 1);
    }


    public static void main(String[] args) throws Exception {
        out = System.out;
        Locale.setDefault(Locale.ROOT);   // as the ensemble plays it; the advisor's counts read "1,234"
        paidInvoiceBounds();
        importedInvoiceBounds();
        PrintStream quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });
        // LongPlaytest's founding reads its seed here, as the ensemble sets it; each harness has its JVM.
        System.setProperty("playtest.seed", Integer.toString(SEED));
        GameFiles files = GameFiles.scratch("orderdoor");
        final Game g;
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        System.setOut(quiet);
        boolean played;
        int groundPlots = 0;
        try {
            g = new Game(files, LongPlaytest.played(null));
            g.run();
            foundAndPlay(g);
            played = !stuck && g.getMonth() == FROM;
            if (played) {
                BuildingsTemplate block = LongPlaytest.template(g, BLOCK);
                groundPlots = buyGround(g, block, 3);
                shortAndDear(g, block);
                // The planner reads the land as the month's plan does, refreshed before it asks (Game.runPrivateInvestment()):
                // after the plots, or it prices the ground bought as ground still to buy (as CreditCrunchCheck 4 does).
                Method refreshLand = Game.class.getDeclaredMethod("refreshLand");
                refreshLand.setAccessible(true);
                refreshLand.invoke(g);
            }
        } finally {
            LongPlaytest.out = was;
            System.setOut(out);
        }
        watch(g);

        out.println("--- 1. the fixture: a landlord at HN1-A's edge, and a shopkeeper ---");
        BuildingsTemplate block = LongPlaytest.template(g, BLOCK), store = LongPlaytest.template(g, STORE);
        check(String.format("fixture: the ensemble's seed %d played to FROM (m%d, at m%d)", SEED, FROM, g.getMonth()), played);
        if (!played) { finish(); return; }
        out.println("  played city wires " + SubstationCheck.gridReading(g));
        UtilitiesHandler.Book power = g.getServicesManager().getUtilitiesHandler().getStruckBook();
        out.printf("  billed power: %.3f kWh served, %.3f free founding grid, %.3f fuelled plants, %.3f wind, %.3f hydro, %.3f works; fuel %s; highest block price %.9f%n",
                power.servedKwh, power.gridKwh, power.fuelledKwh, power.windKwh, power.hydroKwh, power.worksKwh,
                power.fuel, java.util.Arrays.stream(power.price).max().orElse(0));
        check("fixture: the played city has the wire capacity its billed and closing peaks need at the order-door month",
                SubstationCheck.gridCovered(g));
        GoodsMarket mat = g.getMarkets().get(Good.MATERIALS);
        out.printf("  %d plots bought for three blocks; the yard left %,d; the materials at %.6f made here and %.6f landed,"
                        + " against the planner's %.6f%n", groundPlots, g.getBuildingManager().getConstructionMaterials(),
                mat.getLocalPrice(), mat.importPrice(), g.getBuildingManager().getConstructionMaterialPrice());
        check("fixture: the market's materials, made here and landed, at DEAR over the planner's price, by hand",
                near(mat.getLocalPrice(), dearPrice(g)) && near(mat.importPrice(), dearPrice(g)));
        edgeParts(g, block);
        boolean edge = ground(g, block, 3) && landlordAtTheEdge(g) && shopkeeperReady(g);
        check("fixture: there the landlord stands at HN1-A's edge, with ground for three blocks, and the shopkeeper is ready", edge);
        if (!edge) { traceClosedCards(); finish(); return; }
        EconomyManager em = g.getEconomyManager();
        BusinessDebtManager credit = em.getBusinessDebtManager();
        double plan1 = g.getBusinessInvestment().getCostOf(block, 1), door1 = door(g, block, 1);
        out.printf("  a Low-Rise Apartments block: the planner's %.4f, the door's %.4f (%+.2f%%), the yard %,d of %,d materials%n",
                plan1, door1, (door1 / plan1 - 1) * 100, g.getBuildingManager().getConstructionMaterials(),
                (long) block.getConstructionMaterials());
        check("the planner's price of one is under the door's: the yard is short, the materials bought in",
                g.getBuildingManager().getConstructionMaterials() < block.getConstructionMaterials() && door1 > plan1);
        check("...by more than the door's tolerance on the down payment", Mortgage.ownFundsFor(door1) > Mortgage.ownFundsFor(plan1) * (1 + 1e-6));

        out.println("--- 2. HN1-A: a landlord's order at the door's own price ---");
        for (long n = 1; n <= 2; n++) {
            Game orderGame = independent(g, "mortgage-" + n);
            EconomyManager orderEm = orderGame.getEconomyManager();
            BusinessDebtManager orderCredit = orderEm.getBusinessDebtManager();
            BuildingsTemplate orderBlock = LongPlaytest.template(orderGame, BLOCK);
            orderEm.setSectorCash(RE, 0);
            double doorN = door(orderGame, orderBlock, n), raisedBefore = orderEm.getEquityRaised(RE);
            // FC2, 2026-11-23: the owners' raise is capped by the households' means for an offering (HouseholdBalance.subscribe():
            // a share of what a cell holds past three months of take-home), and the world buys the rest only on a trailing yield.
            // On FC2's path the town's means were 121.0861 against a down payment of 101.7570 for one block and 236.2606 for two
            // (two cost 1486.0212 there, its second block priced at the foreign crews' excess): the owners raised 121.0861, the
            // lender was shown a down payment on one block, and the order was trimmed from 2. On main's path two cost less and
            // the means held; on RES3's the means differ again. So the fixture lifts the households' savings, before the order
            // and only where the means fall short of its down payment, until they stand at OWNERS_COVER times the down payment
            // the door's own price asks, so the owners are able to raise it whatever the price.
            double down = Mortgage.ownFundsFor(doorN);
            HouseholdBalance owners = orderGame.getHouseholdBalance();
            if (owners.offeringMeans() < down) liftOwnersMeans(orderGame, OWNERS_COVER * down);
            check("fixture: the households' means for the offering, the model's (HouseholdBalance.offeringMeans()), cover the order's down payment (" + n + ")",
                    owners.offeringMeans() >= down);
            int written = orderCredit.getMortgagesWrittenThisMonth();
            asked = passed = 0;
            consider(orderGame, new BusinessInvestment.Decision(RE, orderBlock, n, "FB15's order of " + n, true));
            String line = orderGame.getLastInvestment(RE);
            out.printf("  an order of %d: price %.4f against the door's %.4f; the owners put in %.4f, the down payment at"
                    + " that price %.4f; the lender passed %d; \"%s\"%n", n, priceAsked, doorN,
                    orderEm.getEquityRaised(RE) - raisedBefore, Mortgage.ownFundsFor(priceAsked), passed, line);
            check("fixture: the owners put in the order's down payment, all the till held at the order (" + n + ")",
                    asked == n && near(tillAtOrder, Mortgage.ownFundsFor(priceAsked))
                            && near(orderEm.getEquityRaised(RE) - raisedBefore, tillAtOrder) && passed == n);
            if (n == 1) check("the order's price of one is the door's", near(priceOne, door1));
            else check("the order's price of two is the door's", near(priceAsked, doorN));
            check(n == 1 ? "an order of one, its down payment raised to the order's own figure, is built on a mortgage at the door"
                            : "an order of two the same way is built whole, not halved at the door",
                    orderCredit.getMortgagesWrittenThisMonth() == written + 1
                            && line.startsWith(String.format("Built %d %s on an insured mortgage", n, BLOCK))
                            && !line.contains("trimmed"));
        }
        Game.LenderTest card = g.lenderTest(RE, block);
        check("the build card's lender test reads the door's price of one, as the order does",
                card != null && near(card.cost(), door(g, block, 1)));

        out.println("--- 3. HN1-B: a project's order the lender says no to, asked again at smaller sizes ---");
        String shop = store.getSector();
        int plots = buyGround(g, store, SIX);
        credit.setCapitalRule(0, false);
        double one = door(g, store, 1);
        double[] doors = new double[(int) SIX + 1];
        for (int k = 1; k <= SIX; k++) doors[k] = door(g, store, k);
        // The till is set so that, with what its register raises and it brings home, it holds TILL stores at the door.
        em.setSectorCash(shop, Math.max(0, TILL * one - shopBrings(g, store)));
        Game shortSide = independent(g, "short-till");
        boolean groundForSix = ground(g, store, SIX),
                markedBefore = credit.wasRefusedForCapital(shop) || credit.wasProjectRefusedForCapital(shop);
        carried = 0;
        tillAtProject = -1;
        consider(g, new BusinessInvestment.Decision(shop, store, SIX, "FB15's order of " + SIX, true));
        String line = g.getLastInvestment(shop);
        double till = tillAtProject, paid = till - em.getSectorCash(shop);
        long expect = SIX;
        while (expect > 1 && doors[(int) expect] > till) expect--;
        out.printf("  %s: %d %s, one at the door %.4f, the till at the door %.4f (%d plots bought); paid %.4f; \"%s\"%n",
                shop, SIX, STORE, one, till, plots, paid, line);
        check("fixture: ground for six, the slice carried all six, and the till at the door held one at the door's price but not six",
                groundForSix && carried == SIX && till >= doors[1] && till < doors[(int) SIX] && !markedBefore);
        check("fixture: the bank's capital rule lets no borrower's debt grow this month",
                credit.getCapitalGrowth() == 0 && !credit.isKeepGoingOnly() && credit.capitalRoom(shop) < doors[(int) SIX] - till);
        check(String.format("the order is built in part: the largest the till buys outright (%d)", expect),
                line.startsWith(String.format("Built %d %s (trimmed from %d - the bank is short of capital for a loan,"
                        + " so what its own funds buy outright)", expect, STORE, SIX)));
        check("...paid from the till at the door's price, with no loan", near(paid, doors[(int) expect]));
        check("...and the shopkeeper is not left marked as refused for capital, which the playtest counts",
                !credit.wasRefusedForCapital(shop) && !credit.wasProjectRefusedForCapital(shop));
        // REV-FB15: with the bank shut, as past the default point, the till is the sector's last money: held as on main.
        buyGround(g, store, SIX);
        em.setSectorCash(shop, Math.max(0, TILL * door(g, store, 1) - shopBrings(g, store)));
        boolean groundAgain = ground(g, store, SIX);
        credit.setLendingOpen(false);
        tillAtProject = -1;
        consider(g, new BusinessInvestment.Decision(shop, store, SIX, "FB15's order of " + SIX, true));
        credit.setLendingOpen(true);
        line = g.getLastInvestment(shop);
        double held = tillAtProject;
        out.printf("  the bank shut, with %.4f in the till at the door: \"%s\"%n", held, line);
        check("with the bank shut, the order is held whole, the till that holds one untouched, as on main (REV-FB15)",
                groundAgain && held >= door(g, store, 1) && !line.startsWith("Built") && near(em.getSectorCash(shop), held));
        EconomyManager shortEm = shortSide.getEconomyManager();
        shortSide.getEconomyManager().getBusinessDebtManager().setCapitalRule(0, false);
        BuildingsTemplate shortStore = LongPlaytest.template(shortSide, STORE);
        shortEm.setSectorCash(shop, Math.max(0, SHORT_TILL * door(shortSide, shortStore, 1) - shopBrings(shortSide, shortStore)));
        tillAtProject = -1;
        consider(shortSide, new BusinessInvestment.Decision(shop, shortStore, SIX, "FB15's order of " + SIX, true));
        line = shortSide.getLastInvestment(shop);
        held = tillAtProject;
        out.printf("  with %.4f in the till at the door: \"%s\"%n", held, line);
        check("from the other side, a till short of one at the door is held whole, in the bank's words",
                held >= 0 && held < door(shortSide, shortStore, 1) && line.startsWith("Holding: the bank is rebuilding its capital")
                        && near(shortEm.getSectorCash(shop), held));
        finish();
    }

    static void finish() {
        out.println(fails == 0 ? "\nOrderDoorCheck: all passed" : "\nOrderDoorCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       THE ENSEMBLE'S FOUNDING (as HousingDoorCheck plays it), to the edge
       ===================================================================== */

    static boolean stuck;

    // ...and stopped at the month-end FROM, every later step a no-op (FS9: the edge is then caused, not searched for).
    static void run(Game g, int months) {
        for (int i = 0; i < months && !stuck && g.getMonth() < FROM; i++) {
            int before = g.getMonth();
            DebtManager dm = g.getDebtManager();
            if (dm.getInflationTarget() != TARGET) dm.setInflationTarget(TARGET);
            if (!dm.isAutopilot()) dm.setAutopilot(true);
            LongPlaytest.runPlayer(g, 1);
            if (g.getMonth() == before) stuck = true;
        }
    }

    static void foundAndPlay(Game g) {
        int seed = SEED;
        g.getDebtManager().setInflationTarget(TARGET);
        g.getDebtManager().setAutopilot(true);
        g.setRolloverMode(LongPlaytest.ROLLOVER);
        g.setRescueMode(LongPlaytest.RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
        g.setFundDial(LongPlaytest.FUND_DIAL);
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
        while (g.getMonth() < FROM && !stuck) {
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
            run(g, skip);
            if (g.getMonth() >= FROM || stuck) break;
            LongPlaytest.ensureSchools(g);
            for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                if (g.getMonth() >= FROM || LongPlaytest.advise(g) == null) break;
                run(g, 1);
            }
            run(g, 2);
            // FS9: the player acts on no month past FROM, so the city at FROM is the ensemble's at that month-end.
            if (g.getMonth() >= FROM || stuck) break;
            if (stop % 19 == 0) {
                DebtManager m = g.getDebtManager();
                if (m.foreignWindowOpen() && m.foreignRate() < m.getRate()) {
                    double ask = Math.max(5_000, g.getEconomyManager().getMonthGdp() * .5
                            / Math.max(.01, LongPlaytest.fxRate(g)));
                    if (LongPlaytest.BORROW_AT_HOME) {
                        g.handleLongBondLogic(ask * Math.max(.01, LongPlaytest.fxRate(g)), 20, 100);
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
                    g.homesDestroyed(house, 10);   // as LongPlaytest's (HO1)
                }
            }
        }
    }
}
