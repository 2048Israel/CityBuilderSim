package ham.citybuildersim;
import java.io.OutputStream;
import java.io.PrintStream;

import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.Mining;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Verifies where saves go and how they are written.
 *
 * This is the only part of the game where a bug destroys something the player
 * cannot get back. Everything else can be re-simulated; a save written over
 * badly is a city that no longer exists. So the tests here are deliberately
 * mean: they fill the target with junk, point the writer at a path it cannot
 * write to, and check that in every case the file that was already on disk is
 * still exactly what it was.
 *
 * Path resolution is tested through the pure resolveDirectory() rather than the
 * real environment, because a chooser that reads System.getenv can only be
 * tested on the machine it is running on - which is precisely the machine where
 * a mistake in the other two branches would never show up.
 */
public class SaveFileCheck {

    static int fails = 0;

    /** The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). */
    static final Nations.Path OTHER_PATH = Nations.DEFAULT_PATH == Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nations.Path.RANDOM;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-58s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void assertEquals(String label, Object actual, Object expected) {
        boolean ok = (actual == null) ? expected == null : actual.equals(expected);
        if (!ok) {
            fails++;
            System.out.printf("%-58s FAIL%n     got: %s%n     expected: %s%n",
                    label, actual, expected);
        } else {
            System.out.printf("%-58s OK%n", label);
        }
    }

    /** Two readings of one month, which must not differ at all. */
    static void same(String label, double actual, double expected) {
        boolean ok = Math.abs(actual - expected) < 1e-9;
        if (!ok) {
            fails++;
            System.out.printf("%-58s FAIL  %,.6f != %,.6f%n", label, actual, expected);
        } else {
            System.out.printf("%-58s OK%n", label);
        }
    }

    /** Forward slashes, so the assertions read the same on any host. */
    static String flat(Path p) {
        return p.toString().replace('\\', '/');
    }

    /** The fund's native transfer phase, with the treasury side settled as Game settles it. */
    static double controlledFundTransfer(Game g) {
        TreasuryFund fund = g.getFund();
        double cashBefore = g.getCash() + fund.getCash();
        double paid = fund.payTransfer(g.fundValue(), g.fundIdleCash(), CityCalendar.yearOf(g.getMonth()));
        g.setCashForTest(g.getCash() + paid);
        g.getEconomyManager().setFundTransfer(paid);
        fund.getLedger().flow(FundLedger.TRANSFER, paid, false, g.getMonth());
        same("the native transfer conserves the treasury's and fund's cash", g.getCash() + fund.getCash(), cashBefore);
        return paid;
    }

    /** A known earned record and a real market lot cause the withdrawal sale, independent of the played city's holdings. */
    static Game controlledFundWithdrawal(GameFiles files) throws IOException {
        Game drawing = new Game(files);
        drawing.run();
        Equity reg = drawing.getEquity();
        Exchange ex = drawing.getExchange();
        TreasuryFund fund = drawing.getFund();
        ex.attachFund(fund);
        int company = Equity.indexOf(Sectors.INDUSTRY), month = drawing.getMonth();
        assertTrue("fixture: the scratch city starts with unlisted Industry and an empty fund",
                reg.getShares(company) == 0 && drawing.fundValue() == 0);
        double worldRate = DebtManager.WORLD_BASE_RATE;
        reg.offer(company, 1_000 * reg.foundingPrice(), 0, null, worldRate);
        for (int m = 0; m < Equity.RECORD_MONTHS; m++) reg.recordMonth(company, 1_500 * reg.foundingPrice(), 0);
        ExchangeCheck.Firms firms = new ExchangeCheck.Firms();
        double[] book = new double[Equity.COMPANIES.length];
        ex.startMonth(month);
        ex.takeMonth(reg, null, null, firms, book, worldRate, 0, month);
        double lot = reg.getShares(company) * TreasuryFund.OWNERSHIP_LIMIT / 2;
        double price = ex.fair(company), cost = lot * price;
        assertTrue("fixture: a mature positive earned record supports a saleable lot within the fund's cap",
                reg.valuedOnRecord(company) && reg.getTrailingIncome(company) > 0 && !ex.atFloor(company)
                        && lot > OrderBook.DUST && reg.getForeignShares(company) >= lot);
        double openingCash = drawing.getCash() + fund.getCash();
        same("the treasury really pays in the lot's purchase money", drawing.fundPayIn(cost), cost);
        ex.tradeForCheck(company, Exchange.WORLD, OrderBook.Side.SELL, price, lot);
        double bought = 0;
        for (OrderBook.Fill f : ex.tradeForCheck(company, Exchange.FUND, OrderBook.Side.BUY, price, lot))
            if (f.buyer().equals(Exchange.FUND) && f.seller().equals(Exchange.WORLD)) bought += f.quantity();
        same("the fund's market lot was actually bought from the world", bought, lot);
        same("the settled lot is on the register", reg.getCityMarketShares(company), lot);
        same("the world received exactly the fund's purchase cash", ex.getFundBoughtAbroad(), cost);
        same("the purchase conserves cash including its declared payment abroad",
                drawing.getCash() + fund.getCash() + ex.getFundBoughtAbroad(), openingCash);
        drawing.fundDrawOut(fund.getCash());
        assertTrue("fixture: the withdrawal opens with the fund's actual till empty", fund.getCash() == 0);
        drawing.setFundWithdrawal(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP);
        drawing.setFundDial(0);
        fund.startMonth();
        same("the empty fund pays nothing at the first transfer phase", controlledFundTransfer(drawing), 0);
        assertTrue("fixture: the month's cash ran short and the fund owes what it sells for",
                fund.sellsToPay() && fund.getToRaise() > 0);
        double owed = fund.getToRaise();
        // Earnings weaken between the transfer and market phases but stay positive. The old due now exceeds the whole lot's value,
        // so the withdrawal, rather than ordinary rebalancing, must cause the ask. Both valuations come from the native earned records.
        for (int m = 0; m < Equity.RECORD_MONTHS; m++) reg.recordMonth(company, 100 * reg.foundingPrice(), 0);
        ex.startMonth(month);
        ex.takeMonth(reg, null, null, firms, book, worldRate, 0, month);
        OrderBook shares = ex.bookOf(company);
        double fundAsked = shares.resting(Exchange.FUND, OrderBook.Side.SELL), asking = 0;
        for (OrderBook.Order o : shares.asks()) if (o.who().equals(Exchange.FUND)) asking = Math.max(asking, o.price());
        // This buyer spends at most half the old shortfall: its proceeds cannot discharge that carried withdrawal.
        double wanted = asking > 0 ? Math.min(fundAsked, owed / (2 * asking)) : 0;
        assertTrue("fixture: at the sale phase positive economic value, held shares and a real ask cover the buyer's order",
                reg.getTrailingIncome(company) > 0 && !ex.atFloor(company) && wanted > OrderBook.DUST
                        && fundAsked >= wanted && reg.getCityMarketShares(company) > wanted && fund.getCash() == 0);
        assertTrue("the unpaid withdrawal causes a larger ask than ordinary rebalancing alone",
                owed >= lot * ex.fair(company) && Double.isNaN(ex.bestBid(company))
                        && fundAsked * ex.price(company) > TreasuryFund.sharesOver(lot * ex.price(company), 0, 0));
        double cashBeforeSale = fund.getCash(), worldBought = 0, proceeds = 0;
        for (OrderBook.Fill f : ex.tradeForCheck(company, Exchange.WORLD, OrderBook.Side.BUY, asking, wanted)) {
            if (f.seller().equals(Exchange.FUND) && f.buyer().equals(Exchange.WORLD)) {
                worldBought += f.quantity();
                proceeds += f.quantity() * f.price();
            }
        }
        assertTrue("fixture: the step asked the market book for shares to pay the withdrawal with, and the world bought them (" + worldBought + " of " + fundAsked + ")",
                fundAsked > OrderBook.DUST && worldBought > OrderBook.DUST);
        same("the real fund ask delivers every share the world ordered", worldBought, wanted);
        same("the fund's cash comes only from its actual sale proceeds", fund.getCash() - cashBeforeSale, proceeds);
        same("the exchange declares the world's exact payment for those shares", ex.getFundSoldAbroad(), proceeds);
        same("the sale removed exactly its filled quantity from the fund", lot - reg.getCityMarketShares(company), worldBought);
        assertTrue("fixture: sale proceeds are positive and cannot cover the whole unpaid transfer", proceeds > 0 && proceeds < owed);
        System.out.println("--- RB2: a positive carried withdrawal crosses a save before its late settlement ---");
        assertTrue("saved the fund with a positive carried withdrawal before settlement", drawing.saveGame(0, "before late settlement").ok);
        Game carried = new Game(files);
        carried.loadGameSave(0);
        assertTrue("the positive carried withdrawal and its working cross a save",
                carried.getFund().getToRaise() > 0 && carried.getFund().getToRaise() == owed
                        && carried.getFundWithdrawal() == drawing.getFundWithdrawal()
                        && carried.getFund().getWithdrawalSteps() == TreasuryFund.MAX_WITHDRAWAL_STEPS
                        && carried.getFund().getCash() == fund.getCash()
                        && carried.getFund().getTransferDue() == fund.getTransferDue()
                        && carried.getFund().getTransferPaid() == fund.getTransferPaid()
                        && carried.getFund().getTransferPaidLate() == fund.getTransferPaidLate()
                        && carried.getFund().getTransferFromIdle() == fund.getTransferFromIdle()
                        && carried.getFund().getTransfersFromIdle() == fund.getTransfersFromIdle());
        // REV-FWR1 delta 3: the value the due was struck on crosses with it, so the load reads the flow as it happened. A load's own
        // value would cut this carried withdrawal: the earnings fell after it was struck, and it now exceeds what the fund holds.
        double loadLine = TreasuryFund.dueAt(TreasuryFund.MAX_WITHDRAWAL_STEPS,
                carried.fundValue() + carried.getFund().getTransferPaid(), carried.fundValue() + carried.getFund().getTransferPaid());
        assertTrue("fixture: the carried withdrawal is past the most any dial could strike on what the loaded fund holds", owed > loadLine);
        assertTrue("the value its due was struck on crosses the save, and the load cuts nothing of a demand it records",
                Double.isFinite(fund.getTransferBase()) && carried.getFund().getTransferBase() == fund.getTransferBase()
                        && carried.transferCutAtLoadForCheck() == null);
        double nextDue = TreasuryFund.dueAt(fund.getWithdrawalSteps(),
                drawing.fundValue() - Math.max(0, owed), drawing.fundIdleCash());
        same("fixture: reserving the old withdrawal exhausts the remaining value for a new due", nextDue, 0);
        fund.startMonth();
        same("the later transfer phase pays exactly the actual sale proceeds", controlledFundTransfer(drawing), proceeds);
        same("the late-payment counter is exactly those proceeds, not incidental cash", fund.getTransferPaidLate(), proceeds);
        same("the new due uses the value after reserving the carried withdrawal", fund.getTransferDue(), nextDue);
        same("the new due pays nothing in addition to the late proceeds", fund.getTransferPaid(), 0);
        same("a zero new due carries no new withdrawal", fund.getToRaise(), 0);
        same("the two transfer phases and market trades conserve cash with the world",
                drawing.getCash() + fund.getCash() + cost - proceeds, openingCash);
        return drawing;
    }

    public static void main(String[] args) throws Exception {
        outgoingsChecks();
        rentWeightsCrossASave();
        hungerMeasuredChecks();
        parkingCrossesASave();
        payrollDeductionsCrossASave();
        householdJournalCrossesASave();
        homePowerCrossesASave();
        homesCrossASave();
        packagesCrossASave();
        cityWeightCrossesASave();
        feesUnpaidCrossesASave();
        assertTrue("CBK3 rules, funding and the stable desk count survive both save paths; old prefixes read defaults", BankRulesCheck.saveChecks());
        assertTrue("HO4 lending rules survive the save; a save from before them, or one dial short, reads the defaults", creditRulesSave());
        assertTrue("CBK3 unpaid window interest and its current/last flows survive the real save; compatible old fields default", BankRulesCheck.windowInterestSaveChecks());
        assertTrue("HT1 basis, loss, policy and tax flows cross both loaders", CapitalGainsCheck.saveChecks());
        System.out.println("--- XR7: support already bought under a peg crosses the save ---");
        assertTrue("nonzero hold support crosses DataSave JSON and Game's loader without billing the whole gap again", CurrencyRegimeCheck.savedHoldSupportChecks());
        assertTrue("R6e current E21 choices survive immediate and next-month loads; native pre-E21 formats58/59 are refused intact", ModernEngineeringCheck.saveChecks());
        assertTrue("native format60 save/history refusal preserves both files and a running loaded twin", nativeCard60Refusal());
        assertTrue("native format61 save/history refusal preserves both files and a running loaded twin", nativeGrid61Refusal(false));
        assertTrue("HC1 native format61 refusal preserves bytes and the running loaded twin", nativeCard61Refusal(false));
        assertTrue("PW5 format63: native shipped format62 refusal preserves both files and the running loaded twin", nativeGrid62Refusal(false));
        assertTrue("RES3 refuses the genuine shipped format62, format63, format64, format65 and format66 pairs with both files and the running city intact", nativeHousingBoundaryRefusal(false));
        assertTrue("CRL2 refuses the genuine shipped format67 pair with its old chosen-policy ordinal, both files and the running city intact", nativeReservePolicy67Refusal(false));
        System.out.println("--- UX3: the alerts' months of money through a reform and a save ---");
        assertTrue("a dismissed alert of the treasury's reformed in the middle crosses DataSave and the load path, its two years in the new money", AlertsCheck.saveChecks());
        System.out.println("--- R2c: paid IP service flows cross the save objects ---");
        assertTrue("nonzero IP charges survive DataSave, HistorySave and the load restorers", LicenceFeesCheck.saveChecks());
        assertTrue("the public works' licence crosses DataSave, HistorySave and the load restorers between its capture and its payment", PublicLicenceCheck.saveChecks());
        assertTrue("the prior steam rail period survives the actual load after its last unfitted depot closes", HistoricalLicenceCheck.saveChecks());

        System.out.println("--- R0f: the exhausted gold episode through DataSave and the load path ---");
        assertTrue("Canadian gold's exhausted episode and inherited interest cross JSON and the next month", MoneyDatesCheck.saveChecks());

        System.out.println("--- PW1: a save from before the struck book loads at the ratio its load computes (REV-PW1c) ---");
        assertTrue("a city short of power saved without its book (format 58, before PW1) loads with the ratio its load dispatched in its book, not the founding book's 1, and runs and bills its first month at the ratio it saved and the founding tariff, as before PW1", PowerPriceCheck.saveChecks());
        assertTrue("power dispatch observations and history survive the actual save/load", PowerViewCheck.saveChecks());
        assertTrue("completed pending power survives repeated saves, the actual load, next native month and currency reform", PowerViewCheck.pendingSaveChecks());
        assertTrue("a saved city that holds a struck book reads it back field for field (powerBooks, PW1-R): every number of it its own, through the save's file, the load and Book.copy()", PowerPriceCheck.bookChecks());


        /* ==================== 1. where it goes ==================== */
        System.out.println("--- the folder, per platform ---");

        Path win = GameFiles.resolveDirectory(
                "Windows 11", "/users/jerus/AppData/Roaming", null, "/users/jerus");
        assertEquals("Windows follows %APPDATA%",
                flat(win), "/users/jerus/AppData/Roaming/CityBuilderSim");

        // The variable is not always there - a stripped service environment, a
        // process started oddly. It must still land somewhere sane.
        Path winNoEnv = GameFiles.resolveDirectory(
                "Windows 10", null, null, "/users/jerus");
        assertEquals("...and falls back when it is missing",
                flat(winNoEnv), "/users/jerus/AppData/Roaming/CityBuilderSim");

        Path winBlank = GameFiles.resolveDirectory(
                "Windows 10", "   ", null, "/users/jerus");
        assertEquals("...blank counts as missing, not as a folder named nothing",
                flat(winBlank), "/users/jerus/AppData/Roaming/CityBuilderSim");

        Path mac = GameFiles.resolveDirectory(
                "Mac OS X", null, null, "/Users/jerus");
        assertEquals("macOS uses Application Support",
                flat(mac), "/Users/jerus/Library/Application Support/CityBuilderSim");

        Path linux = GameFiles.resolveDirectory(
                "Linux", null, null, "/home/jerus");
        assertEquals("Linux uses the XDG default",
                flat(linux), "/home/jerus/.local/share/CityBuilderSim");

        Path xdg = GameFiles.resolveDirectory(
                "Linux", null, "/home/jerus/.data", "/home/jerus");
        assertEquals("...and honours XDG_DATA_HOME when set",
                flat(xdg), "/home/jerus/.data/CityBuilderSim");

        // An unknown os.name must not throw. Treating it as Linux is the safe
        // guess: every remaining platform this could run on is unix-shaped.
        Path odd = GameFiles.resolveDirectory("Plan 9", null, null, "/home/jerus");
        assertTrue("an unrecognised platform still resolves",
                flat(odd).endsWith("/.local/share/CityBuilderSim"));

        Path noHome = GameFiles.resolveDirectory("Linux", null, null, null);
        assertTrue("no home directory still resolves rather than throwing",
                noHome != null && flat(noHome).endsWith("CityBuilderSim"));

        assertTrue("it is never the old folder",
                !flat(win).contains("YourGame") && !flat(linux).contains("YourGame"));

        /* ==================== 2. writing safely ==================== */
        System.out.println("\n--- writing ---");

        Path root = TempDirs.create("savecheck");
        Path dir = root.resolve("data");
        Path legacy = root.resolve("YourGame");

        GameFiles files = new GameFiles(dir, legacy);

        assertEquals("save file", flat(files.saveFile(1)), flat(dir) + "/saves/slot-01.json");
        assertEquals("history file", flat(files.historyFile(1)), flat(dir) + "/saves/slot-01-history.json");

        // The folder does not exist yet. Writing has to create it.
        assertTrue("folder does not exist yet", !Files.exists(dir));

        GameFiles.Result first = files.write(files.saveFile(1), "{\"city\":1}");
        assertTrue("first write succeeds", first.ok);
        assertTrue("...and says where", first.message().contains("slot-01.json"));
        assertEquals("...and the contents are right",
                Files.readString(files.saveFile(1)), "{\"city\":1}");

        assertTrue("no .tmp left behind",
                !Files.exists(files.saveFile(1).resolveSibling("slot-01.json.tmp")));
        assertTrue("nothing to back up on the first write",
                !Files.exists(files.saveFile(1).resolveSibling("slot-01.json.bak")));

        GameFiles.Result second = files.write(files.saveFile(1), "{\"city\":2}");
        assertTrue("second write succeeds", second.ok);
        assertEquals("...the new city is on disk",
                Files.readString(files.saveFile(1)), "{\"city\":2}");
        assertEquals("...and the previous one survives as .bak",
                Files.readString(files.saveFile(1).resolveSibling("slot-01.json.bak")), "{\"city\":1}");

        /* ============ 3. a write that cannot possibly work ============ */
        System.out.println("\n--- when the disk says no ---");

        // A directory standing where the save file should be. Every write to it
        // fails, which is the closest thing to "disk full" that can be staged
        // reliably, and it exercises the same path.
        Path blockedDir = root.resolve("blocked");
        GameFiles blocked = new GameFiles(blockedDir, legacy);
        Files.createDirectories(blocked.saveFile(1));

        GameFiles.Result refused = blocked.write(blocked.saveFile(1), "{\"city\":3}");
        assertTrue("a failed write is reported as failed", !refused.ok);
        assertTrue("...with a reason attached",
                refused.error != null && !refused.error.isBlank());
        assertTrue("...and the message says so plainly",
                refused.message().startsWith("Could not save"));
        assertTrue("...and does not claim to have saved",
                !refused.message().contains("Saved to"));

        assertTrue("no .tmp litter after a failure",
                !Files.exists(blocked.saveFile(1).resolveSibling("slot-01.json.tmp")));

        // The point of the whole exercise: a failure must not have eaten the
        // save that was already there.
        assertEquals("the existing save is untouched by a later failure",
                Files.readString(files.saveFile(1)), "{\"city\":2}");

        /* ==================== 4. the old folder ==================== */
        System.out.println("\n--- bringing the old saves over ---");

        Path freshDir = root.resolve("fresh");
        Files.createDirectories(legacy);
        Files.writeString(legacy.resolve("save.json"), "{\"old\":true}");
        Files.writeString(legacy.resolve("history.json"), "{\"months\":12}");

        GameFiles fresh = new GameFiles(freshDir, legacy);
        List<String> copied = fresh.migrateLegacy();

        // Two hops now: the old home folder into the app folder's flat save,
        // and the flat save into Slot 1. Four copies, and the city ends up
        // where a player can actually find it.
        assertEquals("both files came over, both hops", copied.size(), 4);
        assertEquals("the save arrived in Slot 1",
                Files.readString(fresh.saveFile(1)), "{\"old\":true}");
        assertEquals("the history arrived with it",
                Files.readString(fresh.historyFile(1)), "{\"months\":12}");
        assertTrue("...and the intermediate flat save is left behind too",
                Files.exists(fresh.legacyFlatSave()));

        // The single most important assertion in this file. A migration that
        // moves is a migration that can lose a city if it half-runs.
        assertTrue("the originals are still there",
                Files.exists(legacy.resolve("save.json"))
                        && Files.exists(legacy.resolve("history.json")));
        assertEquals("...and unchanged",
                Files.readString(legacy.resolve("save.json")), "{\"old\":true}");

        // Running twice must not do anything the second time.
        assertEquals("running it again copies nothing", fresh.migrateLegacy().size(), 0);

        /* ============ 5. it never overwrites a newer save ============ */
        System.out.println("\n--- and does not clobber a city in progress ---");

        Path playedDir = root.resolve("played");
        GameFiles played = new GameFiles(playedDir, legacy);
        Files.createDirectories(played.savesDirectory());
        Files.writeString(played.saveFile(1), "{\"current\":true}");

        List<String> intoPlayed = played.migrateLegacy();

        assertEquals("the save being played is untouched",
                Files.readString(played.saveFile(1)), "{\"current\":true}");
        assertTrue("...and the old history still came over",
                Files.exists(played.historyFile(1)));
        assertTrue("...without the old save overwriting Slot 1",
                intoPlayed.stream().noneMatch(s -> s.equals("save into Slot 1")));

        // No old folder at all is the normal case for a new player.
        GameFiles noLegacy = new GameFiles(root.resolve("brandnew"),
                root.resolve("nothing-here"));
        assertEquals("no old folder, nothing to do", noLegacy.migrateLegacy().size(), 0);

        // A legacy folder that IS the save folder must not copy files onto
        // themselves. The first hop is skipped; the second still promotes the
        // flat save into Slot 1, which is right - that is where it belongs.
        GameFiles same = new GameFiles(legacy, legacy);
        List<String> intoSame = same.migrateLegacy();

        assertTrue("no file copied onto itself",
                intoSame.stream().noneMatch(s -> s.contains("old folder")));
        assertEquals("...but the flat save was promoted to Slot 1",
                Files.readString(same.saveFile(1)), "{\"old\":true}");
        assertEquals("...and the original is intact",
                Files.readString(legacy.resolve("save.json")), "{\"old\":true}");

        /* ==================== 6. a real round trip ==================== */
        System.out.println("\n--- an actual save, written and read back ---");

        Path tripDir = root.resolve("trip");
        GameFiles trip = new GameFiles(tripDir, root.resolve("no-legacy"));

        DataSave data = new DataSave();
        data.setBuildingNum(13);
        data.setCash(123456.75);
        data.setMonth(87);
        data.setPopulation(1904);
        data.setBuildingQuantity(0, 141);
        data.setHouseholdSavings(-2200.5);
        data.setLandOwned(4000000);
        data.setIncomeTaxRate(.15);
        data.setPropertyTaxRate(.015);
        // ...and how the city was founded (0.7.10): a name, money named by
        // hand, and figures no preset has, so nothing can pass by default -
        // and since 0.7.56 a world that is not the default's, and since WN1 a path
        // of the world beyond it that is not the default's either.
        Founding arden = Founding.custom("Arden", 62_500, 12_500, .02)
                .withCurrency(Currency.typed("Arden crown", "ARC")).withWorldSeed(987_654_321L)
                .withPath(OTHER_PATH, 2_026_102_8L);
        data.setFounding(arden);

        // ...and the moneys' own reform (CUR1): its switch, off, and the zeros each money has dropped.
        data.setMoneysReform(false);
        data.setMoneyZeros(java.util.Map.of("USD", 1, "ZWN", 17));

        GameFiles.Result wrote = data.saveGame(trip, 1);
        assertTrue("DataSave wrote itself", wrote.ok);

        com.google.gson.Gson gson = new com.google.gson.Gson();
        DataSave read = gson.fromJson(Files.readString(trip.saveFile(1)), DataSave.class);

        assertEquals("cash survived", read.getCash(), 123456.75);
        assertEquals("month survived", read.getMonth(), 87);
        assertEquals("population survived", read.getPopulation(), 1904L);
        assertEquals("buildings survived", read.getBuildingQuantity(0), 141L);
        assertEquals("household savings survived", read.getHouseholdSavings(), -2200.5);
        assertEquals("land survived", read.getLandOwned(), 4000000.0);
        assertEquals("tax rates survived", read.getPropertyTaxRate(), .015);
        assertEquals("the moneys' reform switch survived, off", read.getMoneysReform(), Boolean.FALSE);
        assertEquals("...and the zeros each money dropped", read.getMoneyZeros(), java.util.Map.of("USD", 1, "ZWN", 17));
        Founding readBack = read.getFounding(.02);
        assertEquals("the city's name survived", readBack.getCityName(), "Arden");
        assertEquals("...its money, all five of its names", readBack.getCurrency(), arden.getCurrency());
        assertEquals("...the treasury it was founded with", readBack.getCash(), 62_500.0);
        assertEquals("...and the vault", readBack.getReserveUsd(), 12_500.0);
        assertEquals("...and the world's mean is handed back, not saved twice",
                readBack.getMeanInflation(), .02);
        assertEquals("...and the world it stands on, its seed (0.7.56)", readBack.getWorldSeed(), 987_654_321L);
        assertEquals("...saved under worldSeed", read.getWorldSeed(), 987_654_321L);
        assertTrue("fixture: Arden's path and seed are not the defaults, so a default read back could not pass",
                arden.getPath() != Nations.DEFAULT_PATH && arden.getPathSeed() != Nations.DEFAULT_SEED);
        assertEquals("...and the path of the world beyond it (WN1; spec-nations 7)", readBack.getPath(), OTHER_PATH);
        assertEquals("...and the seed that draws it, not the ground's", readBack.getPathSeed(), 2_026_102_8L);
        assertEquals("...saved under worldPath, by the enum's name", read.getWorldPath(), OTHER_PATH.name());
        assertEquals("...and under pathSeed", read.getPathSeed(), 2_026_102_8L);
        assertEquals("...with the ground's seed still its own", readBack.getWorldSeed(), 987_654_321L);

        // THE LAND ON THE WORLD (0.7.57): a city's land, its offers and what
        // it took out, written and read back field for field - a land office
        // that has bought an offer and lifted some of its ground.
        LandManager office = new LandManager();
        office.updateMarket(0);
        office.buyParcel(office.getMarket().bestValue().getId(), 1e12, 0);
        office.restoreIron(3, 4_000_000.5);
        office.extractIron(1_000.25);
        CityLand ground = office.getCityLand();
        DataSave landSave = new DataSave();
        landSave.setBuildingNum(13);
        landSave.setCityLand(ground.centreState(), ground.centreRectsState(), ground.holdingsState(), ground.partFieldsState(),
                ground.convertedState(), office.getMarket().getOffersState(), office.getMarket().getNextOfferId(),
                office.getDepletionState(), office.getWorldTotalsState(), office.getWorldSeaTheta());
        landSave.setCityLandRelief(ground.centreReliefState(), ground.holdingsReliefState(), office.getMarket().getOffersReliefState());
        assertTrue("fixture: the land wrote itself", landSave.saveGame(trip, 2).ok);
        String landJson = Files.readString(trip.saveFile(2));
        DataSave landRead = gson.fromJson(landJson, DataSave.class);
        assertTrue("the centre survived, every field", java.util.Arrays.equals(landRead.getLandCentre(), ground.centreState()));
        assertTrue("...its blocks (0.7.67)", java.util.Arrays.deepEquals(landRead.getLandCentreRects(), ground.centreRectsState()));
        assertTrue("...the purchase, its rectangle and all (0.7.67)", java.util.Arrays.deepEquals(landRead.getLandHoldings(), ground.holdingsState()));
        assertTrue("...the twenty-four offers", java.util.Arrays.deepEquals(landRead.getLandOffers(), office.getMarket().getOffersState()));
        assertTrue("...and the ground by relief beside them (ET1): a generated city's all flat, its dry ground flat in the centre and every holding and offer",
                java.util.Arrays.equals(landRead.getLandCentreRelief(), ground.centreReliefState())
                        && java.util.Arrays.deepEquals(landRead.getLandHoldingsRelief(), ground.holdingsReliefState())
                        && java.util.Arrays.deepEquals(landRead.getLandOffersRelief(), office.getMarket().getOffersReliefState())
                        && landRead.getLandCentreRelief()[CityLand.RELIEF_FLAT] == ground.centreKm2(CityLand.DRY) && landRead.getLandCentreRelief()[CityLand.RELIEF_SHALLOW] == 0);
        // WHO SELLS EACH OFFER, AND WHAT WAS BOUGHT FROM WHOM (WN5): three keys of their own beside the relief's. A generated city names no seller and
        // has bought from no one, so a save of it carries none of them; the keys are proven on offers given sellers by hand.
        assertTrue("a generated city's offers name no seller, and its save carries neither the sellers nor the tally (WN5)",
                office.getMarket().getOffersSellersState() == null && landRead.getLandOffersSellers() == null
                        && landRead.getLandBoughtKm2() == null && landRead.getLandBoughtUsd() == null && !landJson.contains("landOffersSellers")
                        && !landJson.contains("landBought"));
        LandManager seller = new LandManager();
        seller.updateMarket(0);
        java.util.List<LandParcel> named = seller.getMarket().getListing();
        named.get(0).setSellers(java.util.List.of(new LandParcel.Sale(30, 0.04, 3.5), new LandParcel.Sale(186, 0.02, 1.5)));
        named.get(1).setSellers(java.util.List.of(new LandParcel.Sale(186, 0.05, 2.25)));
        double[][] sellerRows = seller.getMarket().getOffersSellersState();
        double[] boughtKm2 = new double[197], boughtUsd = new double[197];
        boughtKm2[0] = 0.5;
        boughtUsd[0] = 12.75;
        boughtKm2[30] = 1.25;
        boughtUsd[30] = 40.5;
        DataSave sellerSave = new DataSave();
        sellerSave.setBuildingNum(13);
        sellerSave.setLandOffersSellers(sellerRows);
        sellerSave.setLandBought(boughtKm2, boughtUsd);
        assertTrue("fixture: the sellers and the tally wrote themselves", sellerRows != null && sellerRows.length == named.size() && sellerRows[0].length == 6
                && sellerRows[1].length == 3 && sellerRows[2].length == 0 && sellerSave.saveGame(trip, 2).ok);
        DataSave sellerRead = gson.fromJson(Files.readString(trip.saveFile(2)), DataSave.class);
        assertTrue("the offers' sellers survived, a row for each offer, to the bit (WN5)", java.util.Arrays.deepEquals(sellerRead.getLandOffersSellers(), sellerRows));
        assertTrue("...and the tally, every nation's area and dollars", java.util.Arrays.equals(sellerRead.getLandBoughtKm2(), boughtKm2)
                && java.util.Arrays.equals(sellerRead.getLandBoughtUsd(), boughtUsd));
        LandManager sellerBack = new LandManager();
        sellerBack.updateMarket(0);
        sellerBack.getMarket().restoreOffers(seller.getMarket().getOffersState(), seller.getMarket().getOffersReliefState(),
                sellerRead.getLandOffersSellers(), seller.getMarket().getNextOfferId());
        boolean sellersSame = sellerBack.getMarket().getListing().size() == named.size();
        for (int i = 0; sellersSame && i < named.size(); i++) sellersSame &= sellerBack.getMarket().getListing().get(i).same(named.get(i));
        assertTrue("...and the offers restored from them are the offers written, sellers and all (LandParcel.same())", sellersSame
                && sellerBack.getMarket().getListing().get(0).getSellers().size() == 2 && sellerBack.getMarket().getListing().get(2).getSellers().isEmpty());
        LandParcel plain = named.get(2);
        assertTrue("an offer's record is not wider for its sellers (a wider row is passed over by every save before): GD4's widened resource row",
                named.get(0).offerRow().length == LandParcel.OFFER_FIELDS && LandParcel.OFFER_FIELDS == 31
                        && LandParcel.fromOfferRow(named.get(0).offerRow(), named.get(0).reliefRow(), named.get(0).sellersRow()).same(named.get(0))
                        && !LandParcel.fromOfferRow(named.get(0).offerRow(), named.get(0).reliefRow()).same(named.get(0)));
        assertTrue("...and a row of sellers of the wrong shape, or with a figure that is not a number or a seller that is no nation's number, reads as none",
                LandParcel.sellersFrom(new double[] { 30, 0.04 }).isEmpty() && LandParcel.sellersFrom(new double[] { 30, 0.04, Double.NaN }).isEmpty()
                        && LandParcel.sellersFrom(new double[] { 30, Double.POSITIVE_INFINITY, 1 }).isEmpty() && LandParcel.sellersFrom(new double[] { 0, 1, 1 }).isEmpty()
                        && LandParcel.sellersFrom(new double[] { 2.5, 1, 1 }).isEmpty() && LandParcel.sellersFrom(new double[] { 30, -1, 1 }).isEmpty()
                        && LandParcel.sellersFrom(new double[0]).isEmpty() && LandParcel.sellersFrom(null).isEmpty()
                        && LandParcel.sellersFrom(new double[] { 30, 0.04, 3.5, 186, 0.02 }).isEmpty() && plain.getSellers().isEmpty());
        assertTrue("...and a save without the keys restores every offer the host's whole, as every save before WN5 is",
                restoredWithoutSellers(seller.getMarket()));
        assertTrue("...and no lanes, which only a format-31 save is read for (0.7.67)",
                landRead.getLandLanes() == null && landRead.getLandPurchases() == null);
        assertEquals("...the next offer's id", landRead.getNextOfferId(), office.getMarket().getNextOfferId());
        assertTrue("...what was taken out", java.util.Arrays.equals(landRead.getDepletion(), office.getDepletionState()));
        assertTrue("...the offshore pool's E null on a save without it, as one from before 0.7.93 (the load charges its one pool to"
                + " the ground)", landRead.getOilDepletionAtSea() == null);
        assertTrue("...the world's totals", java.util.Arrays.equals(landRead.getWorldTotals(), office.getWorldTotalsState()));
        assertEquals("...and its sea's level", landRead.getWorldSeaTheta(), office.getWorldSeaTheta());
        // ...and the offshore pool's E (0.7.93, SAVE_FORMAT 35), beside the depletion's ground pool.
        landSave.setOilDepletionAtSea(1_234.5);
        assertTrue("fixture: the offshore pool's E wrote itself", landSave.saveGame(trip, 2).ok);
        Double atSeaRead = gson.fromJson(Files.readString(trip.saveFile(2)), DataSave.class).getOilDepletionAtSea();
        assertTrue("the offshore pool's E survived, to the bit (0.7.93)", atSeaRead != null && atSeaRead == 1_234.5);
        // ...and what was taken out by type (0.7.110): nothing while every dig was on ANY, a row a resource once one dug by type.
        assertTrue("...E by type absent on a city that dug nothing by type, as on a save from before 0.7.110 (the walk's reading)",
                office.getDepletionByTypeState() == null && landRead.getDepletionByType() == null);
        office.extract(Resource.IRON, Deposit.FieldType.HEMATITE, 2_000.75);
        double[][] byType = office.getDepletionByTypeState();
        landSave.setDepletionByType(byType);
        assertTrue("fixture: E by type wrote itself", byType != null && landSave.saveGame(trip, 2).ok);
        double[][] byTypeRead = gson.fromJson(Files.readString(trip.saveFile(2)), DataSave.class).getDepletionByType();
        assertTrue("E by type survived, to the bit, its rows of the resources nothing dug by type still null (0.7.110)",
                byTypeRead != null && java.util.Arrays.deepEquals(byTypeRead, byType) && byTypeRead[Resource.OIL.ordinal()] == null
                        && byTypeRead[Resource.IRON.ordinal()][0] == 1_000.25 + 2_000.75);
        LandManager reread = new LandManager();
        reread.install(ground, office.getDepletionState(), landRead.getWorldTotals(), landRead.getWorldSeaTheta());
        reread.restoreDepletionByType(byTypeRead);
        assertTrue("...and back in a land office, the same E by type", java.util.Arrays.equals(reread.getExtractedByType(Resource.IRON),
                office.getExtractedByType(Resource.IRON)));
        // ...and the city's water rights (0.7.59), boxed: absent on an older save.
        landSave.setFreshRights(12_345.5);
        assertTrue("fixture: the rights wrote themselves", landSave.saveGame(trip, 2).ok);
        assertEquals("the water rights survived (0.7.59)",
                gson.fromJson(Files.readString(trip.saveFile(2)), DataSave.class).getFreshRights(), 12_345.5);
        // ...and its water as the last month settled it (SW2), every figure; absent on an older save.
        double[] water = { 19_876.543_21, 0.238_1, 12_345.678_9, 10, 59_999.1, 73, 0 };
        landSave.setWaterSettled(water);
        assertTrue("fixture: the settled water wrote itself", landSave.saveGame(trip, 2).ok);
        double[] waterRead = gson.fromJson(Files.readString(trip.saveFile(2)), DataSave.class).getWaterSettled();
        assertTrue("the water the last month settled survived, every figure to the bit (SW2)", java.util.Arrays.equals(waterRead, water));
        assertTrue("...and back in the reading the crews' rule takes", java.util.Arrays.equals(WaterSettled.fromState(waterRead).toState(), water));
        // ...and the city map's sidecar stamp (0.7.60), boxed: absent when the city had no map.
        landSave.setMapStamp(-1_234_567_890_123_456_789L);
        assertTrue("fixture: the map's stamp wrote itself", landSave.saveGame(trip, 2).ok);
        assertEquals("the city map's stamp survived, every bit (0.7.60)",
                gson.fromJson(Files.readString(trip.saveFile(2)), DataSave.class).getMapStamp(), -1_234_567_890_123_456_789L);
        landSave.setMapStamp(null);
        // ...and the drivers' fuel as 6d drew it (0.7.62): the bill, its imported part and the litres.
        landSave.setHouseholdFuel(new double[] { 1_234.567, 456.789, 987_654.321 });
        assertTrue("fixture: the fuel month wrote itself", landSave.saveGame(trip, 2).ok);
        assertTrue("the drivers' fuel month survived, every figure (0.7.62)", java.util.Arrays.equals(
                gson.fromJson(Files.readString(trip.saveFile(2)), DataSave.class).getHouseholdFuel(),
                new double[] { 1_234.567, 456.789, 987_654.321 }));
        // ...and the homes' lamp oil and coal as 6d struck them for the next bill (R0e): six figures, and no key at all for a month that struck none.
        landSave.setHomeFuelSale(new double[] { 321.5, 8_025.25, 224.875, 1_234.567, 456.789, 123.456 });
        assertTrue("fixture: the homes' fuel sale wrote itself", landSave.saveGame(trip, 2).ok);
        assertTrue("the homes' fuel sale survived, every figure (R0e)", java.util.Arrays.equals(
                gson.fromJson(Files.readString(trip.saveFile(2)), DataSave.class).getHomeFuelSale(),
                new double[] { 321.5, 8_025.25, 224.875, 1_234.567, 456.789, 123.456 }));
        landSave.setHomeFuelSale(null);
        assertTrue("fixture: ...and a save with no sale wrote itself", landSave.saveGame(trip, 2).ok);
        assertTrue("...and a month that struck none writes no homeFuelSale (R0e)", !Files.readString(trip.saveFile(2)).contains("\"homeFuelSale\""));
        assertTrue("fixture: ...and a save with no map wrote itself", landSave.saveGame(trip, 2).ok);
        assertTrue("...and a save with no map carries no stamp", !Files.readString(trip.saveFile(2)).contains("\"mapStamp\""));
        CityLand rebuilt = CityLand.restore(ground.key(), landRead.getLandCentre(), landRead.getLandCentreRects(),
                landRead.getLandHoldings(), landRead.getLandPartFields(), landRead.getLandConverted(), landRead.getLandCentreRelief(), landRead.getLandHoldingsRelief());
        assertTrue("...and the land it rebuilds is the land written", ground.same(rebuilt));
        assertTrue("a save written now carries no parcels and no iron pool, which only an older save is read for",
                !landJson.contains("\"landListing\"") && !landJson.contains("\"ironDeposits\"")
                        && !landJson.contains("\"ironReserveTonnes\""));
        DataSave format30 = gson.fromJson("{\"ironDeposits\": 155, \"ironReserveTonnes\": 508088779.4794291}", DataSave.class);
        assertEquals("...and an older save's iron pool reads, for the conversion: its sites", format30.getIronDeposits(), 155);
        assertEquals("...and its tonnes", format30.getIronReserveTonnes(), 508088779.4794291);
        assertTrue("...and no land of its own", format30.getLandCentre() == null && format30.getWorldSeaTheta() == null);
        assertTrue("...and no water rights, which the load derives (0.7.59)", format30.getFreshRights() == null);
        assertTrue("...and no settled water, which the load strikes (SW2)", format30.getWaterSettled() == null && WaterSettled.fromState(null) == null);
        assertTrue("...as it does one that is not whole: short of its figures, a works' id without what it treats, or a figure that is none", WaterSettled.fromState(new double[] { 1, 1 }) == null
                && WaterSettled.fromState(new double[] { 1, 1, 1, 10 }) == null && WaterSettled.fromState(new double[] { 1, 1, 1, 10, Double.NaN }) == null);
        assertTrue("...and what one works would treat is a finite figure in the save, as the rest is",
                java.util.Arrays.equals(new WaterSettled(5, .5, 0, java.util.Map.of(10, Double.NaN)).toState(), new double[] { 5, .5, 0, 10, 0 }));
        assertTrue("...and no city map, which waits to be asked for (0.7.60)", format30.getMapStamp() == null);
        assertTrue("...and no fuel month, which the load derives as that build struck it (0.7.62)",
                format30.getHouseholdFuel() == null);
        assertTrue("...and no homes' fuel sale, which holds nothing to charge (R0e)", format30.getHomeFuelSale() == null);
        assertEquals("the slot list reads the same name off the same file",
                trip.readHeader(1).getCityName(), "Arden");
        DataSave older = gson.fromJson("{\"cash\": 5.0}", DataSave.class);
        Founding before0710 = older.getFounding(WorldEconomy.LEGACY_MEAN_INFLATION);
        assertTrue("a save with none of the eight reads as the founding every city had before 0.7.10",
                before0710.getCityName().equals(Founding.DEFAULT_CITY_NAME)
                        && before0710.getCurrency().equals(Currency.DANZIK)
                        && before0710.getCash() == Founding.WEALTHY_CASH
                        && before0710.getReserveUsd() == Founding.WEALTHY_RESERVE_USD);
        assertTrue("...and its header says Danzik", new com.google.gson.Gson()
                .fromJson("{\"month\": 3}", SaveHeader.class).getCityName().equals(Founding.DEFAULT_CITY_NAME));
        assertTrue("...and its world is the one its name, treasury, ground and month make (0.7.56)",
                older.getWorldSeed() == null && before0710.getWorldSeed() == Founding.derivedWorldSeed(
                        Founding.DEFAULT_CITY_NAME, Founding.WEALTHY_CASH, older.getLandOwned(), older.getMonth()));
        DataSave before0756 = gson.fromJson("{\"cityName\": \"Arden\", \"foundingCash\": 62500.0,"
                + " \"landOwned\": 4000000.0, \"month\": 87}", DataSave.class);
        assertEquals("a save from 0.7.10 to 0.7.55 reads the seed its own fields make",
                before0756.getFounding(.02).getWorldSeed(), Founding.derivedWorldSeed("Arden", 62_500, 4_000_000, 87));
        // THE PATH OF THE WORLD BEYOND THE CITY (WN1): a save without its two keys reads the defaults, as a missing key does.
        assertTrue("a save from before the path reads Nations.DEFAULT_PATH and DEFAULT_SEED, and carries neither key (WN1)",
                older.getWorldPath() == null && older.getPathSeed() == null
                        && before0710.getPath() == Nations.DEFAULT_PATH && before0710.getPathSeed() == Nations.DEFAULT_SEED
                        && before0756.getFounding(.02).getPath() == Nations.DEFAULT_PATH
                        && before0756.getFounding(.02).getPathSeed() == Nations.DEFAULT_SEED);
        DataSave oddPath = gson.fromJson("{\"worldPath\": \"SIDEWAYS\"}", DataSave.class);
        assertTrue("...and a path this build does not know reads the default path, and a missing seed the default seed",
                oddPath.getFounding(.02).getPath() == Nations.DEFAULT_PATH
                        && oddPath.getFounding(.02).getPathSeed() == Nations.DEFAULT_SEED);

        // The transient path fields that used to live on DataSave were dropped;
        // make sure nothing crept into the file that should not be in it.
        String json = Files.readString(trip.saveFile(1));
        assertTrue("no file paths leaked into the save",
                !json.contains("YourGame") && !json.contains("userHome"));

        // Recorded off a real city rather than from typed-in numbers: the
        // recorder takes the Game now, because twenty-three positional
        // arguments is a machine for transposing two of them.
        Game recorder = new Game(GameFiles.scratch("savecheck"));
        recorder.newGame();
        HistorySave history = new HistorySave();
        history.recordMonth(recorder);
        recorder.simulateMonths(1);
        history.recordMonth(recorder);
        assertEquals("two months recorded", history.months(), 2);
        assertTrue("HistorySave wrote itself", history.saveHistory(trip, 1).ok);
        assertTrue("...to its own file, not over the save",
                Files.readString(trip.saveFile(1)).contains("123456"));

        /* ============ 7. construction survives a save ============ */
        System.out.println("\n--- work still on site ---");

        // The bug this section exists for: construction was stored one entry
        // per STACK in build order, while the load recreated stacks in template
        // id order and only for templates with something already finished. A
        // building that was purely under construction left no stack at all, so
        // every later position shifted and the whole array was thrown away. A
        // player who saved with depots part-built reloaded to find the work
        // gone, and the load said nothing.
        Path cityDir = root.resolve("city");
        GameFiles cityFiles = new GameFiles(cityDir, root.resolve("no-legacy"));

        Game city = new Game(cityFiles);
        city.run();
        // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, diagnostic - see the batch notes; OP1): the depots' ordered size below was found against a
        // city that taxes and pays its wage floor from its first month (WN3: its builders' capacity at month 91), and until OP1 a city on
        // history's dates did neither until 1916-1918, so its investors had built more. Since OP1 every lever is open from the founding, and the
        // defaults are put back before a month.
        city.getEconomyManager().getTaxPolicy().reset();

        BuildingsTemplate house = template(city, "House");
        BuildingsTemplate store = template(city, "Convenience Store");
        BuildingsTemplate depot = template(city, "Construction Depot");

        // Industry included on purpose. The first version of this city had none,
        // and a city with no mills cannot catch the flow bugs in section 9 -
        // every industrial figure is zero on both sides of the save and the
        // assertions pass without proving anything.
        city.buildStack(house, 120, false);
        city.buildStack(store, 3, false);
        city.buildStack(template(city, "Industrial Bakery"), 1, false);
        city.simulateMonths(90);

        // Ground for them by fiat (0.7.67): a new city owns its drawn dry
        // plots now, 1.7% more than STARTING_SQ_FT, and its ninety months fill
        // all of it - so the depots and the stores are given their own room.
        // WN3: TWENTY DEPOTS, NOT TWO. On the world's band this city's investors have built the builders' depots by month 91
        // (Construction Capacity 4,080 a month at its start, 4,880 in the month after), and two depots of 400 points are 800: they
        // finished inside the one month, leaving nothing mid-build to save. Twenty are 8,000 points, two months of its capacity (forty are more than its cash buys).
        // FS17: the twenty waited on the played city's builders (a month of 4,080 to 4,880 points on one band, and another band's city finishes
        // twenty in the one month and leaves nothing mid-build to save). The order is sized from the model's own capacity now: the points of
        // THREE of the builders' months, whatever the played city's depots can do, and one depot over.
        final double monthsOfWorkOrdered = 3;
        final double buildersMonth = city.getSectors().construction().getConstructionCapacity();
        final int depotsOrdered = (int) Math.ceil(monthsOfWorkOrdered * buildersMonth / depot.getConstructionPoints()) + 1;
        LandManager room = city.getLandManager();
        room.setOwnedSqFt(room.getAllocatedSqFt() + depotsOrdered * depot.getLandSqFt() + 4 * store.getLandSqFt()
                + Math.max(0, room.getOwnedSqFt() - room.getAllocatedSqFt()));

        // Started now and deliberately NOT finished, so the save is taken with real work in progress.
        final int storesOrdered = 4;
        city.setCashForTest(city.getCash()
                + city.quoteBuildOn(depot, depotsOrdered, Landmasses.CHOSEN).total
                + city.quoteBuildOn(store, storesOrdered, Landmasses.CHOSEN).total);
        Game.BuildResult depotOrder = city.buildStack(depot, depotsOrdered, false);
        city.buildStack(store, storesOrdered, false);
        assertTrue("fixture: the depots were ordered, three of the builders' months and one over (" + depotOrder + ")", depotOrder == Game.BuildResult.SUCCESS);
        // FS17: more points than the sites can have in the month at the very most - the builders' nameplate and the foreign contractor's
        // month on top - so the stack cannot finish in the one month and the work is on site by the model's rule. FC2: his month is
        // the work he holds in the threshold's months, never under the largest depot (BuildersShort.foreignMonth()); struck on the
        // whole queue at the shortest threshold there is, the knee, it is the most he could take this month.
        BuildingManager orderedIn = city.getBuildingManager();
        double orderPoints = depotsOrdered * (double) depot.getConstructionPoints();
        assertTrue("fixture: the order is more than the sites' month can build",
                orderPoints > buildersMonth + BuildersShort.foreignMonth(orderedIn.getRemainingConstructionPoints(),
                        BuildersShort.KNEE_MONTHS, orderedIn.largestDepotPoints()));
        city.simulateMonths(1);

        long depotsUnderWay = city.getBuildingManager().getUnderConstructionById()[depot.getId()];
        long storesUnderWay = city.getBuildingManager().getUnderConstructionById()[store.getId()];
        double depotProgress = city.getBuildingManager()
                .getConstructionProgressById()[depot.getId()];
        double footprint = city.getBuildingManager().getTotalLandFootprint();

        // FS17: this was an Observation on the played city's depots; the order above is past the sites' month, so it is the fixture's now.
        assertTrue("fixture: something is genuinely mid-build", depotsUnderWay > 0);
        System.out.printf("   %d depot(s) and %d store(s) on site, %.1f points in%n",
                depotsUnderWay, storesUnderWay, depotProgress);

        // Captured either side of the round trip and nowhere else. Reading it
        // later would compare against a city that other sections have since
        // touched, and getIncome() recomputes as it goes.
        double incomeBefore = city.getIncome();
        long peopleBefore = city.getPopulationManager().getPopulation();

        // History the city cannot recompute from its present. Recorded here
        // rather than waited for, so the assertion does not depend on whether
        // this particular city happens to demolish something.
        city.getDemolitionLog().record("Construction Depot", 2, "Construction",
                city.getMonth(), 480);
        int demolitionsBefore = city.getDemolitionLog().size();

        // The other half of that history. Recorded by hand for the same reason:
        // whether this particular city finishes a building in these months is
        // not something the assertion should be hostage to.
        city.getBuildLog().record("Coal Power Plant", 1, city.getMonth());
        city.getBuildLog().record("House", 12, city.getMonth());
        int buildsBefore = city.getBuildLog().size();
        double writtenOffBefore =
                city.getEconomyManager().getBusinessDebtManager().getTotalWrittenOff();

        assertTrue("saved", city.saveGame(1, "the test city").ok);

        Game reloaded = new Game(cityFiles);
        reloaded.loadGameSave(1);

        double incomeAfter = reloaded.getIncome();
        long peopleAfter = reloaded.getPopulationManager().getPopulation();

        BuildingManager after = reloaded.getBuildingManager();
        assertTrue("RES2 inventory cohorts survive the actual load rebuild",
                new com.google.gson.Gson().toJson(city.getBuildingManager().getHousingInventory().forSave())
                        .equals(new com.google.gson.Gson().toJson(after.getHousingInventory().forSave())));
        assertEquals("depots still under construction",
                after.getUnderConstructionById()[depot.getId()], depotsUnderWay);
        assertEquals("stores still under construction",
                after.getUnderConstructionById()[store.getId()], storesUnderWay);
        assertEquals("and the part-finished work came back",
                after.getConstructionProgressById()[depot.getId()], depotProgress);

        // The quiet half of the same bug. Land is allocated when construction
        // STARTS, and the load derives allocation from quantity plus
        // under-construction - so dropping the in-progress work silently handed
        // the city back land it had already committed, and let it overbuild.
        assertEquals("land committed to unfinished sites is still committed",
                after.getTotalLandFootprint(), footprint);

        /* ============ 7b. the warning survives a save ============ */
        System.out.println("\n--- and the warning the city is under ---");

        /*
         * A WARNING IS STATE, NOT DECORATION
         *
         * When the private sector starts scrapping construction capacity the
         * start screen shows a banner offering to pay a retainer and stop it.
         * The banner is driven by two fields on Game, and neither was saved -
         * so reloading silently cleared it. The city was still dismantling its
         * builders, the player had never answered the question, and the game
         * had quietly stopped asking.
         *
         * That is worse than never having warned: the save-and-reload a player
         * does mid-crisis is exactly when they need the warning most. The
         * retainer itself is checked here too, because it is the answer to the
         * question the banner asks and it lives beside it.
         */
        Path warnedDir = root.resolve("warned");
        GameFiles warnedFiles = new GameFiles(warnedDir, root.resolve("no-legacy"));

        Game warned = new Game(warnedFiles);
        warned.run();
        warned.toggleReports();      // eight months of city reports is not the point
        warned.toggleGraphs();
        warned.buildStack(template(warned, "House"), 60, false);
        // GW1: the depots are this city's own template, not `depot` of the first city above. A stack keeps
        // the template instance it was ordered with and ConstructionControl.keyOf() names it by id, while
        // BuildingManager.stackOfKey() finds it through getTemplate(id) and getStack()'s template.equals
        // (identity); a depot of another city's instance has a key that resolves to no stack, and the month
        // the builders' own depots go first (the staffing gate now counts the draw) throws in plan() - 8 months
        // of this city, month 7 - and is caught as a failed skip. The game never orders from another manager's template.
        warned.buildStack(template(warned, "Construction Depot"), 2, false);
        warned.simulateMonths(8);

        /*
         * UNPROTECTED, deliberately.
         *
         * This used to set a partial dollar retainer and check the warning
         * survived alongside it. That state no longer exists: the retainer was a
         * slice of capacity bought with a fixed sum, and the standing policy
         * that replaced it protects the sector or does not. So the warning is
         * now tested in both of its two real positions instead - up when nothing
         * is protecting the crews, and down the moment something is.
         */
        warned.setAutoSubsidised(Sectors.CONSTRUCTION, false);
        warned.restoreConstructionShedding(warned.getMonth(), 900);

        boolean warningUp = warned.isConstructionShedding();
        assertTrue("an unprotected city with a fresh shed IS warned", warningUp);

        int shedMonth = warned.getConstructionShedMonth();
        double shedPoints = warned.getConstructionShedPoints();

        warned.saveGame(6, "warned city");

        Game stillWarned = new Game(warnedFiles);
        stillWarned.loadGameSave(6);

        assertEquals("the month construction last shed came back",
                stillWarned.getConstructionShedMonth(), shedMonth);
        assertEquals("...and the capacity it has sold since",
                stillWarned.getConstructionShedPoints(), shedPoints);
        assertEquals("...and it is still unprotected",
                stillWarned.isAutoSubsidised(Sectors.CONSTRUCTION) ? 1 : 0, 0);
        assertEquals("...so the player is still being warned",
                stillWarned.isConstructionShedding(), warningUp);

        // ...and protecting the sector is what actually answers the warning.
        stillWarned.setAutoSubsidised(Sectors.CONSTRUCTION, true);
        assertTrue("protecting construction takes the warning down",
                !stillWarned.isConstructionShedding());
        stillWarned.setAutoSubsidised(Sectors.CONSTRUCTION, false);

        // Acknowledging it has to stick too, or the banner comes back on reload
        // for a player who has already said no.
        stillWarned.acknowledgeConstructionShedding();
        stillWarned.saveGame(6, "warned city");

        Game dismissed = new Game(warnedFiles);
        dismissed.loadGameSave(6);
        assertTrue("a dismissed warning stays dismissed across a reload",
                !dismissed.isConstructionShedding());

        /* ============ 8. a save with nothing else built ============ */
        System.out.println("\n--- a template that exists ONLY on site ---");

        // The exact case the old format could not represent: a building with
        // zero finished and some under construction has no stack to line up
        // against, so it vanished entirely.
        Path freshCityDir = root.resolve("fresh-city");
        GameFiles freshFiles = new GameFiles(freshCityDir, root.resolve("no-legacy"));

        Game brandNew = new Game(freshFiles);
        brandNew.run();
        brandNew.buildStack(template(brandNew, "Construction Depot"), 1, false);

        assertEquals("nothing is finished yet",
                brandNew.getBuildingManager().getQuantity(depot.getId()), 0L);
        assertEquals("but one is being built",
                brandNew.getBuildingManager().getUnderConstructionById()[depot.getId()], 1L);
        assertTrue("saved", brandNew.saveGame(2).ok);

        Game reopened = new Game(freshFiles);
        reopened.loadGameSave(2);
        assertEquals("it did not vanish",
                reopened.getBuildingManager().getUnderConstructionById()[depot.getId()], 1L);

        /* ============ 8b. a stack emptied keeps its place (0.7.103) ============ */
        System.out.println("\n--- and a building whose last one went keeps its place in the queue ---");

        // A stack stays in the list when its last building goes - every gravel
        // road paved, the last one retired - and the month shares the crews out
        // over the list as it stands. The load restored a stack only for a
        // building with one standing or on site, so a city saved with an empty
        // one came back without it and parted from the city saved within months
        // (AutoBuildCheck 4, 0.7.103). The save's stack order names it.
        BuildingsTemplate gravel = template(brandNew, "Gravel Road");
        BuildingsTemplate homes = template(brandNew, "House");
        brandNew.buildStack(gravel, 1, true);
        brandNew.buildStack(homes, 2, true);
        BuildingManager emptied = brandNew.getBuildingManager();
        emptied.retire(gravel, 1);
        assertTrue("fixture: the gravel road's stack stands empty, ahead of the houses",
                emptied.getStack(gravel) != null && emptied.getQuantity(gravel.getId()) == 0
                        && emptied.getStack(gravel).getUnderConstruction() == 0
                        && java.util.Arrays.stream(emptied.stackOrder()).boxed().toList().indexOf(gravel.getId())
                                < java.util.Arrays.stream(emptied.stackOrder()).boxed().toList().indexOf(homes.getId()));
        assertTrue("saved", brandNew.saveGame(3).ok);
        Game emptiedBack = new Game(freshFiles);
        emptiedBack.loadGameSave(3);
        assertEquals("...and the loaded city stands the same stacks in the same order, the empty one in its place",
                java.util.Arrays.toString(emptiedBack.getBuildingManager().stackOrder()),
                java.util.Arrays.toString(emptied.stackOrder()));
        BuildingsStacks emptyBack = emptiedBack.getBuildingManager().getStack(template(emptiedBack, "Gravel Road"));
        assertTrue("...with nothing in it", emptyBack != null && emptyBack.getQuantity() == 0
                && emptyBack.getUnderConstruction() == 0);

        /* ============ 9. the headline income does not move ============ */
        System.out.println("\n--- and the next-month figure holds still ---");

        // Property tax is CHARGED during a month and read back rather than
        // recomputed, so it is state. It was not saved, and a reloaded city
        // showed a next-month income short by the entire property-tax line,
        // which then corrected itself the moment a month was simulated.
        assertEquals("property tax survived the round trip",
                Math.round(reloaded.getEconomyManager().getTotalPropertyTax() * 10000),
                Math.round(city.getEconomyManager().getTotalPropertyTax() * 10000));

        // The half that was missed the first time round. chargePropertyTax() is
        // also the only thing that tells each SECTOR what it owes, and none of
        // those figures were restored - so every loaded city had retail and
        // real estate reporting income statements with no property-tax expense
        // line at all, which made them look more profitable than they were and
        // pushed the city's business tax up with them.
        Sector beforeShops = city.getSectors().retail();
        Sector afterShops = reloaded.getSectors().retail();
        Sector beforeLandlords = city.getSectors().realEstate();
        Sector afterLandlords = reloaded.getSectors().realEstate();

        assertTrue("the city actually charges retail something",
                beforeShops.getPropertyTaxExpense() > 0);
        assertEquals("retail's property tax expense came back",
                Math.round(afterShops.getPropertyTaxExpense() * 10000),
                Math.round(beforeShops.getPropertyTaxExpense() * 10000));
        assertEquals("real estate's did too",
                Math.round(afterLandlords.getPropertyTaxExpense() * 10000),
                Math.round(beforeLandlords.getPropertyTaxExpense() * 10000));
        assertEquals("...and the line on the statement with it",
                Math.round(afterShops.statement().propertyTax * 10000),
                Math.round(beforeShops.statement().propertyTax * 10000));

        // And the parts add up to the whole the city collected.
        double parts = 0;
        for (Sector s : reloaded.getSectors().all()) parts += s.getPropertyTaxExpense();
        assertTrue("the sector charges are part of the city's total",
                parts > 0 && parts <= reloaded.getEconomyManager().getTotalPropertyTax() + 0.01);

        /* ============ 10. the whole figure, to the cent ============ */
        System.out.println("\n--- and the number on the button ---");

        // The bug as Jerus reported it: note the income, save, quit, load, and
        // the income has changed. It is the end-to-end assertion that sections
        // 1 to 9 exist to make possible, and it holds only because every
        // FLOW - not just every balance - now survives the round trip. An income
        // statement covers a period; it cannot be rebuilt from the instant that
        // period ended.
        // The one that is not about money at all, and the worst of the set: the
        // load path was recomputing population instead of restoring it, and
        // feeding updatePop() a different job count than a month does. A city
        // saved with 214 residents came back with 259 - 45 people conjured out
        // of nothing, every time it was opened.
        System.out.printf("   population %d -> %d%n", peopleBefore, peopleAfter);
        assertTrue("the city has people at all", peopleBefore > 0);
        assertEquals("population is not invented by loading", peopleAfter, peopleBefore);

        EconomyManager e1 = city.getEconomyManager();
        EconomyManager e2 = reloaded.getEconomyManager();

        /*
         * THIS USED TO ASSERT getIndustryDemand() > 0, AND THAT WAS A PHASE OF
         * A CYCLE, NOT A PROPERTY.
         *
         * Demand is a REORDER: what the shops are about to buy from the mills.
         * A shop with full shelves orders nothing this month and is trading
         * perfectly well, so the assertion held only while the restock happened
         * to land on the month the fixture stopped. It went red the first time
         * anything shifted the city's consumption by a few people - here, a
         * change to the skill mix of who moves in - and the simulation was
         * fine.
         *
         * What this section actually needs is that the figures compared below
         * are not all zero, because two zeros match perfectly and prove
         * nothing. So that is what it asks: goods exist, they reached the
         * shops, and the taxes being compared are real money.
         */
        System.out.printf("   food stock %.0f, shop stock %d, taxes $%.2f%n",
                city.getSectors().industry().getStock(Good.BREAD),
                city.getSectors().retail().getStoreInventory(), e1.getTaxIncome());

        /*
         * AND THE SAME MISTAKE ONE LINE DOWN, found 2026-09-13. There was a
         * third assertion here - food in the MILLS' warehouse - and it was the
         * same phase-of-a-cycle reading the note above retired, one shelf
         * along. A mill that sold its month's output to the shops ends the
         * month with an empty shed and has been trading perfectly well;
         * measured here at food stock 0 against shop stock 1,940, every unit
         * made had already moved. Restating it as "the mills billed somebody"
         * was no better, because the statement is struck at the TOP of a month
         * off the month before and a fixture can stop anywhere in that cycle.
         *
         * The two below are the ones that carry the section: goods reached the
         * shops, which cannot happen unless the mills made them, and the taxes
         * being compared are real money. Neither is a reading of where the
         * restock happened to land.
         */
        assertTrue("goods reached the shops, which the mills had to make first",
                city.getSectors().retail().getStoreInventory() > 0);
        assertTrue("...so the figures compared below are not all zero",
                e1.getTaxIncome() > 0);

        // Exact, and they have to stay exact.
        assertEquals("business tax", Math.round(e2.getBusinessTax() * 10000),
                Math.round(e1.getBusinessTax() * 10000));
        assertEquals("wage tax", Math.round(e2.getWageTax() * 10000),
                Math.round(e1.getWageTax() * 10000));
        assertEquals("retail cost of goods",
                Math.round(reloaded.getSectors().retail().statement().inputs * 10000),
                Math.round(city.getSectors().retail().statement().inputs * 10000));
        assertEquals("...and the month in progress",
                Math.round(reloaded.getSectors().retail().pending().purchases() * 10000),
                Math.round(city.getSectors().retail().pending().purchases() * 10000));

        /*
         * Exact, to four decimal places.
         *
         * This was a bounded assertion for a while - "under 1%" - because every
         * flow carried fixed one term and revealed another underneath it. What
         * ended the chase was measuring the whole state rather than one number:
         * the load path was calling finalEconUpdate(), which PRODUCES food,
         * moves inventory and has the shops trade. Opening a save ran a month of
         * the economy with the calendar standing still, and everything else was
         * downstream of that.
         */
        System.out.printf("   income $%.4f -> $%.4f%n", incomeBefore, incomeAfter);
        assertEquals("next-month income is identical across a save",
                Math.round(incomeAfter * 10000), Math.round(incomeBefore * 10000));

        assertEquals("sales tax", Math.round(e2.getSalesTax() * 10000),
                Math.round(e1.getSalesTax() * 10000));
        assertEquals("monthly GDP", Math.round(e2.getMonthGdp() * 10000),
                Math.round(e1.getMonthGdp() * 10000));

        /*
         * ...AND THE YEAR OF IT (0.7.31, the Government spec's B1). The
         * national accounts' rolling history was not restored at all, so a
         * loaded city had one month recorded - the rebuild's - and every "of
         * annual GDP" read that month times twelve for a year. The load path
         * seeds it from the graph history's GDP series now - and since 0.7.81
         * from the save's exact copy (DataSave.gdpRolling): automatic
         * building's debt limit reads the year in the month, and the graph
         * keeps thousands to two places. Until 0.7.81 the label below read
         * "...and its year is the history's last twelve months" of the loaded
         * city; that is now the older save's (no copy), asserted after it.
         */
        java.util.List<Double> keptGdp = reloaded.getHistorySave().getGdp();
        NationalAccounts naBack = reloaded.getEconomyManager().getNationalAccounts();
        double lastTwelve = 0;
        for (int i = Math.max(0, keptGdp.size() - 12); i < keptGdp.size(); i++) lastTwelve += keptGdp.get(i);
        assertTrue("fixture: the city kept more than a year of GDP", keptGdp.size() > 12);
        assertEquals("a loaded city has the months its history kept, up to ten years",
                naBack.getMonthsRecorded(), Math.min(120, keptGdp.size()));
        NationalAccounts naLive = city.getEconomyManager().getNationalAccounts();
        assertTrue("...and its year is the live city's to the bit: the rolling year saved exactly (0.7.81)",
                Double.doubleToLongBits(naBack.getAnnualGdp()) == Double.doubleToLongBits(naLive.getAnnualGdp())
                        && naBack.getHistory().equals(naLive.getHistory()));
        com.google.gson.JsonObject withYear = com.google.gson.JsonParser.parseString(
                Files.readString(cityFiles.saveFile(1))).getAsJsonObject();
        assertTrue("fixture: the save carries the rolling year", withYear.has("gdpRolling"));
        withYear.remove("gdpRolling");
        Files.writeString(cityFiles.saveFile(1), withYear.toString());
        Game olderYear = new Game(cityFiles);
        olderYear.loadGameSave(1);
        same("...and a save without it (before 0.7.81) reads its year from the history's last twelve months",
                olderYear.getEconomyManager().getNationalAccounts().getAnnualGdp(), lastTwelve);

        // The order book, which is what makes the GDP line above hold.
        ham.citybuildersim.sectors.Construction b1 = city.getSectors().construction();
        ham.citybuildersim.sectors.Construction b2 = reloaded.getSectors().construction();
        assertEquals("construction backlog", Math.round(b2.getBacklogPoints() * 10000),
                Math.round(b1.getBacklogPoints() * 10000));
        assertEquals("construction unearned revenue",
                Math.round(b2.getUnearnedRevenue() * 10000),
                Math.round(b1.getUnearnedRevenue() * 10000));
        assertEquals("construction cash", Math.round(b2.getCash() * 10000),
                Math.round(b1.getCash() * 10000));

        /*
         * History survives too.
         *
         * Neither of these was saved, so every load emptied the demolition log
         * and reset the write-off record to zero - a city came back looking as
         * though it had never lost a building or defaulted on anything. History
         * is the one kind of state that CANNOT be recomputed from the present,
         * which makes forgetting it the least recoverable thing a load can do.
         */
        assertTrue("the city did lose something", demolitionsBefore > 0);
        assertEquals("the demolition log came back",
                reloaded.getDemolitionLog().size(), demolitionsBefore);
        assertEquals("...with its entries intact",
                reloaded.getDemolitionLog().all().get(0).building,
                city.getDemolitionLog().all().get(0).building);
        assertEquals("the write-off record came back",
                Math.round(reloaded.getEconomyManager()
                        .getBusinessDebtManager().getTotalWrittenOff() * 10000),
                Math.round(writtenOffBefore * 10000));

        /*
         * And the build log, which is format 10.
         *
         * Worth stating the quantity and not just the count: BuildLog merges
         * same-building-same-month rows on record(), and restore() replays
         * through record(), so a restore that re-merged or double-counted would
         * come back with the right number of ROWS and the wrong number of
         * buildings in them - which is exactly the shape of bug a size check
         * sails past.
         */
        assertTrue("the city did finish something", buildsBefore > 0);
        assertEquals("the build log came back",
                reloaded.getBuildLog().size(), buildsBefore);
        assertEquals("...with its entries intact",
                reloaded.getBuildLog().all().get(0).building,
                city.getBuildLog().all().get(0).building);
        assertEquals("...and the merged quantities unchanged",
                reloaded.getBuildLog().all().get(0).quantity,
                city.getBuildLog().all().get(0).quantity);

        /* ============ 11. a city that is still MOVING ============ */
        System.out.println("\n--- and a city that has not settled down ---");

        /*
         * Everything above this point is measured on a city at 90+ months,
         * which by then is barely changing month to month - and a city that is
         * not moving cannot catch a bug about things that move. Three of them
         * hid behind exactly that:
         *
         *   - the month's income statements were REBUILT on load from the state
         *     the save was taken in, not the state they were written against
         *   - the workforce was re-derived from the population the save was
         *     taken with, while updatePop() derives it from the population the
         *     month STARTED with. 418 workers restored against the 386 that
         *     actually worked, on a city of 836
         *   - the utilisation ratios the month traded at were likewise recomputed
         *
         * All three are invisible in a steady city and all three are a straight
         * few percent of the wage bill, the sales tax and next month's income in
         * a growing one. So this section deliberately saves a city mid-growth,
         * and asserts it was still growing before trusting anything it says.
         */
        Path growingDir = root.resolve("growing");
        GameFiles growingFiles = new GameFiles(growingDir, root.resolve("no-legacy"));

        Game growing = new Game(growingFiles);
        growing.run();
        // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
        // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
        // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
        growing.setCashForTest(Founding.WEALTHY_CASH);
        growing.buildStack(template(growing, "House"), 300, false);
        growing.buildStack(template(growing, "Convenience Store"), 6, false);
        growing.buildStack(template(growing, "Industrial Bakery"), 1, false);
        growing.simulateMonths(40);

        /*
         * CAUSE THE CONDITION, DO NOT WAIT FOR IT.
         *
         * This section needs a city genuinely mid-stride - one whose statement
         * was written against a smaller population than it now has - and it used
         * to get there by building a city and hoping forty months left it in
         * that state. It did, until housing got cheap enough to build that the
         * city filled up and settled by month forty, and then the fixture failed
         * while nothing it was testing had changed.
         *
         * So: drop a block of shops in instantly, which raises the jobs the city
         * is pulling against, and run one month. Migration moves people during
         * that month by construction, and the month's statement necessarily
         * describes the city as it was before they arrived. Standing rule in
         * this codebase, hit again.
         */
        // FS17: this dropped in thirty shops and read, as an Observation, whether the played town of 40 months happened to move in the
        // month after - a town whose homes were full (or whose jobs were) took no one in and the readings below were skipped. The order
        // is the cause now: the posts AND the room for the people they pull (the doors migration is bounded by, Game.updatePopulation()),
        // both dropped in at once at the save's own month, and the premises are asserted at that month below.
        BuildingManager gbm = growing.getBuildingManager();
        PopulationManager gp = growing.getPopulationManager();
        final long peopleBeforeTheOrder = gp.getPopulation();
        gbm.addStack(gbm.getTemplateByName("House"), 300, true);
        gbm.addStack(gbm.getTemplateByName("Convenience Store"), 30, true);
        growing.simulateMonths(1);

        ham.citybuildersim.sectors.Retail gc = growing.getSectors().retail();

        // The city has to be genuinely mid-stride, or this proves nothing. Both
        // of these are the specific things that were being re-derived.
        assertTrue("fixture: the order's month moved the town's people", gp.getPopulation() != peopleBeforeTheOrder);
        assertTrue("fixture: the city really is still growing",
                gp.getWorkforce() != (int) (gp.getPopulation() * .5));
        assertTrue("fixture: ...and its statement describes a smaller month than the one in progress",
                Math.abs(gc.statement().revenue - gc.pending().revenue()) > 1e-9);

        EconomyManager ge = growing.getEconomyManager();
        double gIncome = growing.getIncome();
        long gWorkforce = gp.getWorkforce();
        double gWageTax = ge.getWageTax();
        double gSalesTax = ge.getSalesTax();
        double gRetail = gc.statement().revenue;
        double gRetailPending = gc.pending().revenue();
        double gIndustry = growing.getSectors().industry().statement().revenue;
        double gGdp = ge.getMonthGdp();

        assertTrue("saved mid-growth", growing.saveGame(1, "still moving").ok);

        Game moved = new Game(growingFiles);
        moved.loadGameSave(1);
        EconomyManager me = moved.getEconomyManager();

        System.out.printf("   income $%.4f -> $%.4f%n", gIncome, moved.getIncome());

        assertEquals("the workforce that worked the month came back",
                moved.getPopulationManager().getWorkforce(), gWorkforce);
        assertEquals("wage tax", Math.round(me.getWageTax() * 10000),
                Math.round(gWageTax * 10000));
        assertEquals("retail gross revenue",
                Math.round(moved.getSectors().retail().statement().revenue * 10000),
                Math.round(gRetail * 10000));
        assertEquals("...and the month the shops are in",
                Math.round(moved.getSectors().retail().pending().revenue() * 10000),
                Math.round(gRetailPending * 10000));
        assertEquals("industrial gross revenue",
                Math.round(moved.getSectors().industry().statement().revenue * 10000),
                Math.round(gIndustry * 10000));
        assertEquals("sales tax", Math.round(me.getSalesTax() * 10000),
                Math.round(gSalesTax * 10000));
        assertEquals("monthly GDP", Math.round(me.getMonthGdp() * 10000),
                Math.round(gGdp * 10000));
        assertEquals("and next month's income, to the cent",
                Math.round(moved.getIncome() * 10000), Math.round(gIncome * 10000));

        /* ============ 12. a city that OWES money ============ */
        System.out.println("\n--- and a city with bonds outstanding ---");

        /*
         * Every city above this line is debt-free, so none of them could catch
         * this: the interest the city's own bonds accrued was never restored.
         *
         * DebtManager.processAllDebts() runs AFTER the month's income has been
         * banked, so the accrual sits on the books waiting to be charged next
         * month. A save taken in between came back with it at zero - a city on
         * $219,700 of bonds reloaded showing a $7 surplus in place of a $103
         * deficit, and never paid that month's interest at all. Free money, and
         * repeatable: save, reload, skip a bill.
         *
         * EconomyManager.setInterest() had been written for exactly this, with
         * a comment explaining why it was needed, and nothing ever called it.
         * A setter with no caller is not a fix.
         */
        Path debtDir = root.resolve("indebted");
        GameFiles debtFiles = new GameFiles(debtDir, root.resolve("no-legacy"));

        Game indebted = new Game(debtFiles);
        indebted.run();
        indebted.buildStack(template(indebted, "House"), 80, false);
        indebted.buildStack(template(indebted, "Convenience Store"), 3, false);
        indebted.simulateMonths(5);
        // The households' purse set by hand before the issue (HF1, 2026-12-02; HoldersCheck's way): on HF1's path the families' cells sat
        // at their cushions at the settle (0.79 against 0.80 saved, main's 0.79 against 0.78), so their allotment bought nothing.
        HoldersCheck.setSpare(indebted.getHouseholdBalance());
        indebted.handleLongBondLogic(200000 * PriceLevel.FACTOR, 20, 100 * PriceLevel.FACTOR);
        indebted.simulateMonths(6);

        EconomyManager de = indebted.getEconomyManager();

        assertTrue("the city really does owe something",
                indebted.getDebtManager().getAllPrincipal() > 0);
        assertTrue("...and has interest on the books waiting to be charged",
                de.getExpenses() > 0);

        double dInterest = de.getExpenses();
        double dIncome = indebted.getIncome();

        assertTrue("saved in debt", indebted.saveGame(1, "in the red").ok);

        Game paidUp = new Game(debtFiles);
        paidUp.loadGameSave(1);

        System.out.printf("   income $%.4f -> $%.4f on $%s of bonds%n",
                dIncome, paidUp.getIncome(),
                Math.round(indebted.getDebtManager().getAllPrincipal()));

        assertEquals("the debt came back",
                Math.round(paidUp.getDebtManager().getAllPrincipal() * 100),
                Math.round(indebted.getDebtManager().getAllPrincipal() * 100));
        /*
         * ...AND WHO HOLDS IT (0.7.1): the households' paper is a new slot on
         * every cell and the holders are new fields on every piece of paper.
         * A slot that made it into the writer and not the reader - or the
         * other way - reloads a city whose households own a bond nobody is
         * paying them for.
         */
        assertTrue("fixture: the households hold some of it",
                indebted.getDebtManager().householdPrincipal() > 0);
        assertEquals("...and still do after the reload, cell by cell",
                Math.round(paidUp.getHouseholdBalance().totalPaper() * 10000),
                Math.round(indebted.getHouseholdBalance().totalPaper() * 10000));
        assertEquals("...which is what the paper says they hold",
                Math.round(paidUp.getDebtManager().householdPrincipal() * 10000),
                Math.round(indebted.getDebtManager().householdPrincipal() * 10000));
        assertEquals("...and the discount still to accrete on it came back",
                Math.round(paidUp.getDebtManager().getDebt().get(0).getDiscountLeft() * 10000),
                Math.round(indebted.getDebtManager().getDebt().get(0).getDiscountLeft() * 10000));
        assertEquals("...and so did the interest it had already accrued",
                Math.round(paidUp.getEconomyManager().getExpenses() * 10000),
                Math.round(dInterest * 10000));
        assertEquals("...so next month's income still shows the deficit",
                Math.round(paidUp.getIncome() * 10000), Math.round(dIncome * 10000));
        // ...and the interest the month booked on each kind of paper (CD6): a flow the list of paper cannot give
        // back, which the Government tab's grid reads after the month; DataSave.interestBookedByKind, out and in.
        assertTrue("fixture: the bond really booked some interest in the month",
                indebted.getDebtManager().getInterestBookedOf("TERM") > 0);
        assertEquals("...and each kind's interest booked came back with the save",
                java.util.Arrays.toString(paidUp.getDebtManager().interestByKindToSave()),
                java.util.Arrays.toString(indebted.getDebtManager().interestByKindToSave()));
        assertEquals("the month's total accrued interest came back exactly",
                paidUp.getDebtManager().getInterestBooked(), indebted.getDebtManager().getInterestBooked());
        assertEquals("the month's discount amortisation came back exactly",
                paidUp.getDebtManager().getAmortisedBooked(), indebted.getDebtManager().getAmortisedBooked());
        assertEquals("the month's inflation uplift booked came back exactly",
                paidUp.getDebtManager().getUpliftBooked(), indebted.getDebtManager().getUpliftBooked());
        assertEquals("the month's inflation uplift paid came back exactly",
                paidUp.getDebtManager().getUpliftPaid(), indebted.getDebtManager().getUpliftPaid());
        // ...and what the month's close kept for the debt screens (CD6): the curve of the months behind (DataSave.curveBook)
        // and, with each piece, its sales and its price path (Debt, through Gson).
        assertTrue("fixture: the city kept a curve for six months, and the bond a path and a sale",
                indebted.getDebtManager().curveBookSize() >= 6 && indebted.getDebtManager().getDebt().get(0).getPricePath().length >= 6
                        && indebted.getDebtManager().getDebt().get(0).getSales().size() == 1);
        assertTrue("...and the curve book came back with the save",
                java.util.Arrays.deepEquals(paidUp.getDebtManager().curveBookToSave(), indebted.getDebtManager().curveBookToSave()));
        assertTrue("...and the bond's price path and its sale",
                java.util.Arrays.equals(paidUp.getDebtManager().getDebt().get(0).getPricePath(), indebted.getDebtManager().getDebt().get(0).getPricePath())
                        && DeskCheck.salesText(paidUp.getDebtManager().getDebt().get(0)).equals(DeskCheck.salesText(indebted.getDebtManager().getDebt().get(0))));

        // The half that actually costs money: the bill has to be PAID, once.
        // Restoring the figure and then not charging it would look right on the
        // screen and still hand the player a free month.
        double cashBefore = indebted.getCash();
        indebted.simulateMonths(1);
        paidUp.simulateMonths(1);

        System.out.printf("   a month on: $%.4f vs $%.4f (started $%.4f)%n",
                indebted.getCash(), paidUp.getCash(), cashBefore);
        assertEquals("and a month later both cities have paid the same bill",
                Math.round(paidUp.getCash() * 10000),
                Math.round(indebted.getCash() * 10000));

        /* ============ 12b. ...AND ONE THAT OWES ABROAD (2026-09-21) ============

           What the currency did to the city's dollar debt this month -
           printed by the trade and the finance pages beside what is owed -
           was struck inside the month and carried by nothing, so a freshly
           loaded city read "the currency did nothing" beside a debt the rate
           had just moved. It was ForeignAccounts' own figure (slot 24 of its
           array); since CD9 (2026-11-08) it is CD7's booked line,
           NationalAccounts.getDebtExchangeGain(), and the sum since founding
           is the history's "debtExchange" series. Slots 14, 15 and 24 are
           written as 0 and read by nobody.

           The fixture CAUSES a revaluation rather than finding one: the city
           borrows dollars on its first morning, and is played until a month in
           which the rate actually moved them - which it cannot do until the
           city has traded a while (the currency's settling months until XR1),
           so that many months first.
           ================================================================= */
        System.out.println("\n--- and a city with dollars owed abroad ---");

        GameFiles abroadFiles = new GameFiles(root.resolve("abroad"), root.resolve("no-legacy"));
        Game abroad = new Game(abroadFiles);
        double rateBeforeMove;
        java.io.PrintStream shown = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            abroad.run();
            abroad.buildStack(template(abroad, "House"), 80, false);
            abroad.buildStack(template(abroad, "Convenience Store"), 3, false);
            abroad.handleForeignLogic("Term", 5_000 * PriceLevel.FACTOR, 30, 100 * PriceLevel.FACTOR, false);   // one of the five (0.7.1)
            // The months the fixture trades before its test month: 24, the currency's
            // settling months until XR1, kept so the fixture's city is the city it always was.
            final int tradingMonths = 24;
            abroad.simulateMonths(tradingMonths + 1);
            // FS17: this waited, up to 120 more months, for a month in which the played currency happened to move the debt. The move is
            // CAUSED now: the rate is pinned (ForeignAccounts.pinRate(), the lever fixtures use) a tenth off where the debt was last valued
            // before the one month that revalues it, so the gain that month books is the pin's, not the market's.
            final double rateMoveChosen = 1.10;
            rateBeforeMove = abroad.getForeignAccounts().getRate();
            abroad.getForeignAccounts().pinRate(rateBeforeMove * rateMoveChosen);
            abroad.simulateMonths(1);
        } finally {
            System.setOut(shown);
        }
        assertTrue("fixture: the rate was moved for the revaluing month", abroad.getForeignAccounts().getRate() != rateBeforeMove);
        double revalued = abroad.getEconomyManager().getNationalAccounts().getDebtExchangeGain();   // a gain positive (CD9: the booked line)
        System.out.printf("   US$%,.0fk owed; the currency moved it by $%,.4fk this month%n",
                abroad.getDebtManager().getForeignPrincipalUsd(), revalued);
        assertTrue("fixture: the city really does owe dollars",
                abroad.getDebtManager().getForeignPrincipalUsd() > 0);
        assertTrue("fixture: ...and the rate really did move them this month",
                Math.abs(revalued) > 1e-6);

        assertTrue("saved owing abroad", abroad.saveGame(1, "owes abroad").ok);
        Game abroadBack = new Game(abroadFiles);
        abroadBack.loadGameSave(1);
        same("what the currency did to the debt this month reloads (CD7's booked line)",
                abroadBack.getEconomyManager().getNationalAccounts().getDebtExchangeGain(), revalued);
        same("...and what it has done to it since founding (the history's sum of the line)",
                abroadBack.debtExchangeSinceFounding(), abroad.debtExchangeSinceFounding());
        assertTrue("fixture: ...which is not nothing after a month with a move",
                abroad.debtExchangeSinceFounding() != 0);
        // ...and the month's coupons abroad (CD9, CD7-E): the flow EARNED's expenses carry beside the accrued interest,
        // struck at the month's books and paid at once, so DataSave.cityForeignInterest is all there is to bring it back.
        double abroadCoupon = abroad.getEconomyManager().getForeignInterest();
        assertTrue("fixture: the city paid a coupon abroad this month, and EARNED's expenses carry it",
                abroadCoupon > 0 && abroadCoupon == abroad.getForeignInterestPaidThisMonth()
                        && abroad.getEconomyManager().getExpenses() >= abroadCoupon);
        same("the month's coupons abroad reload with the save", abroadBack.getEconomyManager().getForeignInterest(), abroadCoupon);
        assertTrue("...and the reloaded city's EARNED expenses carry it",
                abroadBack.getEconomyManager().getExpenses() >= abroadCoupon);
        // ...and what that move did to the dollar debt in the city's BOOKS (CD7): the month's exchange gain (loss), the last slot
        // of the government block; the history's series of it; and the rate each sale into the dollar piece was made at.
        double exchangeLine = abroad.getEconomyManager().getNationalAccounts().getDebtExchangeGain();
        assertTrue("fixture: the month's move booked an exchange gain or loss on the dollar bond",
                exchangeLine != 0 && abroad.getDebtManager().getForeignPrincipalUsd() > 0);
        same("the month's exchange gain on the foreign debt reloads, in the government block",
                abroadBack.getEconomyManager().getNationalAccounts().getDebtExchangeGain(), exchangeLine);
        same("...and the result with it", abroadBack.getEconomyManager().getNationalAccounts().getBalance(),
                abroad.getEconomyManager().getNationalAccounts().getBalance());
        double[] exchangeKept = abroad.getHistorySave().aligned("debtExchange");
        assertTrue("fixture: the history kept the line, a month for a month, and it is in the last",
                exchangeKept.length == abroad.getHistorySave().months() && exchangeKept[exchangeKept.length - 1] != 0);
        assertTrue("...and the history's series reloads",
                java.util.Arrays.equals(exchangeKept, abroadBack.getHistorySave().aligned("debtExchange")));
        Debt dollarPiece = null, dollarPieceBack = null;
        for (Debt d : abroad.getDebtManager().getDebt()) if (d.isForeign()) dollarPiece = d;
        for (Debt d : abroadBack.getDebtManager().getDebt()) if (d.isForeign()) dollarPieceBack = d;
        assertTrue("fixture: the dollar bond remembers the rate it was sold at",
                dollarPiece != null && dollarPiece.getSales().size() == 1 && dollarPiece.getSales().get(0).getRate() > 0);
        assertTrue("...and each sale's rate reloads with the piece, so what the exchange has done since the sale reads the same",
                dollarPieceBack != null && dollarPieceBack.getSales().get(0).getRate() == dollarPiece.getSales().get(0).getRate()
                        && dollarPieceBack.exchangeSinceSold() == dollarPiece.exchangeSinceSold());
        // ...and the ring of twelve rates the year's depreciation is read off inside the month (XR1), a
        // flow: Game.yearlyDepreciation(), which the hot money's run reads before the month writes its own
        // slot. Read between months it is the slot just written, so the ring itself is compared.
        double[] ring = abroad.rateHistoryToSave(), ringBack = abroadBack.rateHistoryToSave();
        double lowest = Double.MAX_VALUE, highest = 0;
        for (int k = 0; k < 12; k++) { lowest = Math.min(lowest, ring[k]); highest = Math.max(highest, ring[k]); }
        assertTrue("fixture: the city has a full year of rates, and the D$ moved over it",
                ring[12] == 12 && highest > lowest * (1 + 1e-6));
        assertTrue("the year of rates reloads, so a run on the currency fires in the loaded city as in its original",
                java.util.Arrays.equals(ring, ringBack));

        /* ============ 13. AND NOTHING READS ZERO ON A FRESHLY LOADED CITY ============

           Finding #15 in claude/simulation-findings.md, as an assertion.

           A whole family of readings are struck inside nextMonth() and are in
           nobody's getState(). On a save that has just been loaded they were all
           zero, and the screens that draw them had no way of telling "zero" from
           "not struck yet": the Policies landing read `savers are paid 0.00%`
           beside a 5.16% policy rate, the Tuition page had schools that cost
           nothing to run, and the Household cash flow's tier table showed every
           pay tier spending $0 in the shops while the grid above it showed
           $216-$1,793 - which was filed separately as finding #4.

           They are carried now, every one, and this is what stops them being
           quietly dropped again. The city below has a bank, schools, clinics,
           mills, mines and the subsidy dial on, because every one of those is
           needed to make one of these readings non-zero in the first place - a
           fixture that cannot tell zero from missing proves nothing.

           AND FIELDS, SINCE 2026-09-13, because "one of everything" stopped
           being true the day the mills started buying crops. Four Textile Mills
           want 3,400 tonnes a month and a city with no farms buys every one of
           them from the world at the ceiling - which in a city already squeezed
           to its income-tax ceiling with a punitive offset on every band is
           enough to take the bank down, and a failed bank pays its savers
           nothing for ever after. That is the SAME failure this fixture's own
           note records from the day the material import bill started being
           charged, from the same cause: a new cost on the sectors, in a city
           deliberately built too poor to absorb one. Four Mixed Farms cover
           three fifths of what the mills eat and the rest is imported, which is
           an ordinary city rather than a broken one.

           FS17 (2026-11-20): THE PREMISES ARE CAUSED, THE PLAYED MONTHS KEPT.
           The 150 months stay played: they are the breadth of state the
           saved = loaded comparisons below run over, and every one of those
           comparisons is as it was. What the city used to be WAITED on for, in
           two loops of up to 240 months each (the bank paying its savers, a
           sector in loss, the shelves short, hunger, hunger at full shelves,
           the hot money), is put in before the two months that strike it, by
           what the model has: Bank.setDepositRate and resolveBank() for the
           bank, the squeeze and the subsidy dial for the sector in loss, the
           shelf at half of the want (setStoreInventory) for the short sale,
           the household cell with the least after its fixed bills left with no
           savings, no paper or dollars abroad and no credit room for the
           cell that cannot buy a basket, CapitalFlows.setStockForTest and
           placeArrivalForTest for the hot money, buyForeignCurrency for the
           journal's line. The two Observations went with the waits. What is
           still the played city's is each stock the 150 months built (the
           mortgages and bonds outstanding, the bank's allowance and its year
           of sheets, the month's deaths and moves), which no setter of the
           model's reaches without writing the history this section tests the
           save of.
           ================================================================= */
        System.out.println("\n--- and a freshly loaded city reads what the live one reads ---");

        // Founded on a path that is not the default's (WN1): a default read back on both sides would pass without the save carrying anything.
        Game full = new Game(new GameFiles(root.resolve("everything"), root.resolve("no-legacy")),
                Founding.defaults().withPath(OTHER_PATH, 2_026_102_8L));
        full.run();
        // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): this city's premise is a city with its dials set - taxes paying for the repairs and the
        // subsidies, a health premium collected, an income-tax squeeze below - and until OP1 a city on history's dates had none of them in
        // 1900-1912 (every lever was held at zero and its setter refused). Since OP1 every lever is open from the founding, and the defaults are
        // put back before a month has run.
        full.getEconomyManager().getTaxPolicy().reset();
        // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
        // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
        // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
        full.setCashForTest(Founding.WEALTHY_CASH);
        full.getGovernmentInvestor().spend(-2_000_000 * PriceLevel.FACTOR);
        full.getLandManager().setOwnedSqFt(full.getLandManager().getOwnedSqFt() + 200_000_000L);
        for (String[] order : new String[][] {
                {"House", "400"}, {"Convenience Store", "2"}, {"Construction Depot", "6"},
                {"Coal Power Plant", "2"}, {"Water Treatment Plant", "2"},
                {"Industrial Bakery", "4"}, {"Mixed Farm", "4"}, {LongPlaytest.nameOf(full, Mining.IRON_MINE), "2"},
                {LongPlaytest.nameOf(full, HeavyIndustry.ARC_FURNACE), "2"},
                {"Commercial Bank", "1"}, {"Elementary School", "3"},
                {"Walk-in Clinic", "3"}, {"Paved Road", "20"} }) {
            /*
             * STANDING ON MONTH ONE since 2026-09-10. Queued, this list is a
             * 437,000-point backlog behind two power plants, and what that
             * backlog does is the interesting part of a different test: the
             * builders expand into it, the landlord borrows against it, and
             * when the material import bill started being charged the bank
             * had failed three times by month 122 and paid its savers
             * nothing for ever after. This section is about what a SAVE
             * carries, and a city with one of everything standing is the
             * fixture it always meant to be.
             */
            full.buildStack(template(full, order[0]), Integer.parseInt(order[1]), true);
        }
        for (String sector : Sectors.KEYS) full.setAutoSubsidised(sector, true);


        /*
         * AND SOMEBODY HAS TO BE HUNGRY, WHICH NOW TAKES DOING.
         *
         * getHungerRate() is the share of people who could not afford their
         * subsistence basket, and until 2026-09-09 this city produced one for
         * free: an unskilled wage of $800 a month against a $300 basket left
         * nothing over once rent was paid. The rebalance put the ladder on real
         * Job Bank medians, and a city where the lowest full-time wage is
         * $3,460 does not go hungry - which is the right answer and the end of
         * this reading as a free fixture.
         *
         * IT TAKES BOTH HALVES OF THE READING, and finding that out was the
         * useful part. getHungerRate() has two doors into it - a household with
         * no money and a city with no stock - and on its own neither one opens
         * any more. Cutting the shops to a sixth failed because the retail
         * planner simply builds more, the same way the housing planner defeated
         * HousingCheck's studio city on the same day; taxing take-home to the
         * ceiling failed because 40% of a living wage still buys a basket. Two
         * shops AND the tax ceiling together do it: the squeeze leaves the
         * retail sector too poor to build its way out, and the missing stock is
         * what the households then cannot eat.
         *
         * So the hunger is CAUSED, from both directions at once: two
         * Convenience Stores for four hundred houses, and the income tax at its
         * own ceiling with the maximum punitive offset on every wage band. That is not a balance
         * proposal and is not meant to be - it is the fixture making the
         * reading non-zero so that the SAVE of it can be tested, which is the
         * only thing this section is about. A fixture that cannot tell zero
         * from missing proves nothing, as the note above says.
         *
         * It took two goes. A flat 78% was the first attempt and did nothing,
         * because setIncomeTaxRate() clamps at MAX_INCOME_TAX - 60%, "above
         * this, income tax stops being a policy and starts being confiscation"
         * - and 40% of a living wage still buys a basket. The ceiling is read
         * from the constant now rather than guessed past.
         */
        /*
         * ...AND THE SQUEEZE GOES ON LAST, WHICH IT DID NOT UNTIL 2026-09-13.
         *
         * The two conditions were fighting each other and the tenth sector is
         * what made them lose. The squeeze exists to cause HUNGER and it does;
         * what it also does is make every sector in the city too poor to
         * borrow, and a bank with no borrowers earns nothing, and a bank that
         * earns nothing pays its savers nothing - chooseDepositRate() never
         * pays out more than leaves the bank at net zero (and until 0.7.7 it
         * paid a share of the month's INTEREST INCOME). So "somebody is
         * hungry" and "savers are being paid"
         * were being asked of the same city at the same moment, and one of them
         * is the other's opposite.
         *
         * It held anyway while the mills made food out of nothing, because a
         * sector with no input bill stays rich through any squeeze. Give them a
         * crop to buy and it stops holding: measured at month 391, the bank had
         * failed once, sat on $5k of equity against a $3.1m book, and had paid
         * nothing for two hundred months. That is the same failure this
         * fixture's own note records from the day the material import bill
         * started being charged, from the same cause.
         *
         * So each condition is caused in an order where they do not fight. The
         * city is run healthy until the bank is profitable and paying, and only
         * then is it squeezed - the deposit rate is set off a month's income
         * and survives the few months it takes the shelves to empty. Both
         * readings are transient and both are read at the save, which is all
         * this section is about.
         *
         * FS17: the order stays (150 months healthy, then the squeeze), but "run
         * healthy until the bank is paying" is no wait now: the bank's rate is
         * set by its setter after the squeeze's two months, below.
         */
        full.simulateMonths(150);

        /*
         * FS17 (2026-11-20): THE TWO WAITS THIS SECTION HAD ARE GONE, AND EACH PREMISE IT WAITED FOR IS CAUSED. After the 150 months a loop of
         * up to 240 more waited for the bank to pay its savers (GW1, DQ1; then an Observation), and a second of up to 240 for hunger, the dial
         * to pay out, the deposit rate and the shops' fall short of what was asked (0.7.43, 0.7.102), with a thousand of reserves bought and
         * the shelf at half of the want before each month so the month had a journal line and a short sale (A15), and the hot money's stock
         * at half its target so a month brought an arrival (BA1) - a played city another batch moved could turn any of them red, or run the
         * bound out and read an empty city. Now what the played city has is what it has, and the state each premise reads is put in by what
         * the model already has, then struck by two months (the first month's sale is what the second month's top reads: the hunger, the
         * delivered share, the hunger at full shelves):
         *   - a failed bank is resolved as the Bank tab's button does (resolveBank(), WG2: the shares to the city), not waited on;
         *   - the squeeze below, with the subsidy dial on for every sector, is what puts a sector in loss and the dial paying out;
         *   - the shelf at half of what the households want, before each month: the shops fall short of what was asked;
         *   - the household cell with the least after its fixed bills has no savings, no dollars or paper abroad and has borrowed to its
         *     ceiling (creditRoom()), so its plan has nothing to put to a basket: somebody cannot afford one even at full shelves, and
         *     with the shelves short somebody is hungry;
         *   - the hot money's stock at half its target before each month, and a month's arrival placed after them (placeArrivalForTest);
         *   - the savers' rate by Bank.setDepositRate, after them, at the rate the bank's own rule chooses at the policy dial.
         */
        if (full.canResolveBank()) full.resolveBank();

        TaxPolicy squeeze = full.getEconomyManager().getTaxPolicy();
        squeeze.setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        for (WageBand band : WageBand.values()) squeeze.setWageOffset(band, 1);
        // ...and the clinic's price and premium off their defaults, so a
        // reload that forgot either would show (2026-09-19).
        squeeze.setHealthFeeScale(1.75);
        squeeze.setHealthPremiumRate(.02);
        squeeze.setPensionReplacement(0); // Cause an actual income-free retired cohort, even when housing supplies a free host.

        // FS17: two months at the dials, the second the one read: the first has the service charge at the scale and the premium
        // collected once, and its sale is what the second's top reads.
        final int STRIKE_MONTHS = 3;
        for (int struck = 0; struck < STRIKE_MONTHS; struck++) {
            full.buyForeignCurrency(1);
            ham.citybuildersim.sectors.Retail shops = full.getSectors().retail();
            // A one-basket pantry can be just under one after its recipe weights
            // divide back; Retail sells whole baskets. Ten causes a real short sale.
            shops.setStoreInventory(10);
            full.getCapitalFlows().setStockForTest(Math.min(full.getCapitalFlows().getStock(), full.getCapitalFlows().getTarget() / 2));   // HZ1: by name
            Household withoutMeans = null;
            for (Household c : full.getHouseholdBalance().cells()) {
                if (c.isEmpty() || c.households() < .5 || !(c instanceof RetiredHousehold)) continue;
                if (withoutMeans == null || c.households() > withoutMeans.households()) withoutMeans = c;
            }
            assertTrue("fixture: the city has a household cell to leave without means", withoutMeans != null);
            if (withoutMeans != null) {
                PayTier former=((RetiredHousehold)withoutMeans).formerTier();
                // Keep both inputs: reshuffling/retirement must not refill this cohort,
                // and its securities move to another cohort rather than disappearing.
                Household receiver=null;
                for(Household c:full.getHouseholdBalance().cells()){
                    boolean sameFormerCohort=c instanceof RetiredHousehold r&&r.formerTier()==former
                            ||c instanceof WorkingHousehold w&&w.tier()==former;
                    if(!sameFormerCohort&&!c.isEmpty()&&(receiver==null||c.households()>receiver.households()))receiver=c;
                }
                assertTrue("fixture: another household cohort receives the poor cohort's securities",receiver!=null);
                for(Household donor:full.getHouseholdBalance().cells())if(
                        donor instanceof RetiredHousehold r&&r.formerTier()==former
                        ||donor instanceof WorkingHousehold w&&w.tier()==former){
                    donor.savings=0;donor.abroad=0;donor.paper=0;
                    donor.debt+=donor.creditRoom(donor.disposable());
                    if(receiver!=null){
                        double per=donor.households()/receiver.households();
                        for(int company=0;company<donor.shares.length;company++){
                            receiver.shares[company]+=donor.shares[company]*per;
                            receiver.basis[company]+=donor.basis[company]*per;
                            receiver.taxShares[company]+=donor.taxShares[company]*per;
                            receiver.taxClaim[company]+=donor.taxClaim[company]*per;
                            donor.shares[company]=donor.basis[company]=0;
                            donor.taxShares[company]=donor.taxClaim[company]=0;
                        }
                        for(var bond:donor.bondFace.entrySet())
                            receiver.putBondFace(bond.getKey(),receiver.bondFace(bond.getKey())+bond.getValue()*per);
                        receiver.recountBonds();donor.bondFace.clear();donor.recountBonds();
                    }
                }
            }
            full.simulateMonths(1);
        }
        // ...AND THE MONTH'S ARRIVAL PLACED (GW1), whatever the months brought, in the bank it funds as Game does when a month's stock grows
        // (its cash, the month's hot money in, the foreign deposits): a load sets those deposits from the stock, so a stock the bank never
        // took reloads short in equity. The placed arrival is on top of what the stock at half its target drew in.
        final double PLACED_ARRIVAL = 40;
        // HZ1: the stock, the arrivals since founding and the month's, by name (once slots 0, 3 and 16 of toSaveArray()).
        full.getCapitalFlows().placeArrivalForTest(PLACED_ARRIVAL);
        full.getBank().receiveHotMoney(PLACED_ARRIVAL);
        full.getBank().setForeignDeposits(full.getCapitalFlows().getStock());
        // ...AND THE SAVERS' RATE, the one the bank's rule 1 would choose at the policy dial (the flow Bank.setDepositRate() carries across a
        // load): the bank stands, not in resolution, and what it pays is a nonzero rate a save that forgot it would read as 0.
        full.getBank().setDepositRate(full.getBank().depositRateAt(full.getDebtManager().getPolicyRate()));
        assertTrue("fixture: the bank opened and started paying its savers",
                full.getBank().depositRate() > 0 && !full.getBank().isInResolution());

        // The treasury's rollover (0.7.13), set after the city has played to
        // the one setting no city founds with, so the round trip can fail.
        full.setRolloverMode(Rollover.Mode.TWELVE_MONTH_BILL);
        // ...and a refinery's crude mix no city founds with (0.7.79): a quarter light, half medium, a quarter heavy.
        double[] crudeMix = { .25, .5, .25 };
        full.getSectors().refining().setCrudeMixForTest(crudeMix);
        // ...and the spread planner's idle months (0.7.82), which no city founds with: two kinds idle, the rest working.
        full.getSectors().refining().planner().setIdleMonthsForTest("ASPHALT", 4);
        full.getSectors().refining().planner().setIdleMonthsForTest("COKER", 9);
        // ...and Copper Refining's planner's year (CY1), which no city founds with: what one more of two kinds was appraised to earn over more months than the year
        // keeps, each month's figure its own, and what the last Rod Mill standing earned over five, noted at the holding it stood at (REV-CY1: a smaller one starts the year again).
        ham.citybuildersim.sectors.SpreadPlanner copperYear = full.getSectors().copperRefining().planner();
        final String yearSmelter = ham.citybuildersim.sectors.ProcessingSector.kindOf(full.getBuildingManager().getTemplate(ham.citybuildersim.sectors.CopperRefining.SMELTER));
        final String yearRod = ham.citybuildersim.sectors.ProcessingSector.kindOf(full.getBuildingManager().getTemplate(ham.citybuildersim.sectors.CopperRefining.ROD_MILL));
        for (int m = 1; m <= ham.citybuildersim.sectors.SpreadPlanner.TRAILING_MONTHS + 4; m++) {
            copperYear.noteMargin(yearSmelter, m, -900.25 + 17.125 * m);
            copperYear.noteMargin(yearRod, m, 61.5 - 0.765625 * m * m);
        }
        final double rodHolding = 7;
        for (int m = 1; m <= 5; m++) copperYear.noteMonth(yearRod, rodHolding, m, 40.75 - 19.5 * m);
        // ...and the wells' vintages (0.7.84), which no city founds with: two batches, struck as given.
        java.util.List<ham.citybuildersim.sectors.Oil.Vintage> vintages = java.util.List.of(
                new ham.citybuildersim.sectors.Oil.Vintage(full.getMonth() - 30, 3, ham.citybuildersim.sectors.Oil.WellKind.LAND),
                new ham.citybuildersim.sectors.Oil.Vintage(full.getMonth() - 5, 1, ham.citybuildersim.sectors.Oil.WellKind.LAND));
        full.getSectors().oil().setVintagesForTest(vintages);
        // ...and the oil at sea's records (0.7.91), which no city founds with: two platforms, one on no field, and a pipe.
        java.util.List<ham.citybuildersim.sectors.Oil.Platform> seaPlatforms = java.util.List.of(
                new ham.citybuildersim.sectors.Oil.Platform(4_242, 3, 7, full.getMonth() - 40),
                new ham.citybuildersim.sectors.Oil.Platform(-1, -1, 0, full.getMonth() - 2));
        java.util.List<ham.citybuildersim.sectors.Oil.Pipeline> seaPipes = java.util.List.of(
                new ham.citybuildersim.sectors.Oil.Pipeline(4_242, 3, 17, full.getMonth() - 30));
        full.getSectors().oil().setOffshoreForTest(seaPlatforms, seaPipes);
        // ...and the strategic reserve (0.7.85), which no city founds with: crude, a book, a release standing and a
        // month the strike has yet to settle. (The refiners' crude kept in a Tank Farm crosses a save in OilCheck 15:
        // it is a sector's stock, struck into what the bank reads at the close, so it cannot be handed in here.)
        StrategicReserve.State reserveState = new StrategicReserve.State();
        reserveState.tonnes = 12_345.25; reserveState.cost = 7_777.125; reserveState.release = 1_000;
        reserveState.boughtHome = 11.5; reserveState.boughtAbroad = 22.25; reserveState.soldHome = 33.75;
        reserveState.soldAbroad = 44.5; reserveState.settledImports = 55.25; reserveState.settledExports = 66.75;
        full.getReserve().restore(reserveState);
        // ...and the city's old steel (0.7.123, batch I4), which no city founds with: steel standing from three sellers, and the
        // yards' last month - what arose by source, bought, to landfill, the price and who was paid.
        OldMetal.State oldState = new OldMetal.State();
        oldState.pending.put(Trade.HOUSEHOLDS, 1_234.5);
        oldState.pending.put(Sectors.MANUFACTURING, 678.25);
        oldState.pending.put(Sectors.FREIGHT, 255.0);
        oldState.pendingBySource = new double[] { 1_234.5, 0, 678.25, 255.0 };
        oldState.lastBySource = new double[] { 900.5, 30.25, 400.125, 0 };
        oldState.lastArisen = 1_330.875; oldState.lastBought = 1_000; oldState.lastLandfill = 330.875; oldState.lastPrice = .2105;
        oldState.lastPaid.put(Trade.HOUSEHOLDS, 140.5);
        oldState.lastPaid.put(Sectors.MANUFACTURING, 70.0);
        // ...and its old copper beside it (0.7.133, batch I8): the households' cars' and a sector's demolition, and the scrap
        // refineries' last month.
        OldMetal.State copperState = new OldMetal.State();
        copperState.pending.put(Trade.HOUSEHOLDS, 31.25);
        copperState.pending.put(Sectors.REAL_ESTATE, 17.0);
        copperState.pendingBySource = new double[] { 31.25, 17.0, 0, 0 };
        copperState.lastBySource = new double[] { 22.5, 8.125, 0, 0 };
        copperState.lastArisen = 30.625; copperState.lastBought = 30.625; copperState.lastLandfill = 0; copperState.lastPrice = 5.11;
        copperState.lastPaid.put(Trade.HOUSEHOLDS, 114.975);
        copperState.lastPaid.put(Sectors.REAL_ESTATE, 41.51875);
        oldState.copper = copperState;
        full.getOldMetal().restore(oldState);
        // ...and the ports' month (0.7.86), which no city founds with: shares in force, a kind after the railway,
        // crude in a VLCC, the road's two shares, and the month's tonnes by kind and direction.
        Ports.State portState = new Ports.State();
        portState.share = new double[] { .25, .5, .125, 1 };
        portState.first = new boolean[] { true, true, false, true };
        portState.firstOfStream = new double[] { 0, .0625, .375 };
        portState.seaOfStream = new double[] { 0, .125, .5 };
        portState.seaIn = new double[] { 1_000.5, 2_000.25, 3_000.125, 4_000.75 };
        portState.seaOut = new double[] { 5_000.5, 6_000.25, 7_000.125, 8_000.75 };
        portState.tradeIn = new double[] { 10_000.5, 20_000.25, 30_000.125, 40_000.75 };
        portState.tradeOut = new double[] { 50_000.5, 60_000.25, 70_000.125, 80_000.75 };
        portState.crudeShip = "VLCC";
        portState.billedCrudeShip = "SUEZMAX";
        portState.heldBack = 123.5; portState.crudeSeaIn = 900.25; portState.crudeSeaOut = 100.125; portState.crudeTrade = 9_999.5;
        full.getPorts().restore(portState);
        // The fixture has replaced the ports' in-force shares between ticks.
        // Hand those shares to the markets as the native haul and the loader do,
        // before saving: otherwise the live twin buys its next diesel at the old band.
        full.getSectors().freight().reapplyBand(full.getPorts());

        /*
         * THE WORLD'S SHORT (EM2): a position the exchange carries beside the register's holdings, the shares the cells and the fund lend against
         * it, the collateral held, the month's lending fee each was paid, the dividends the short has paid over the city's life, and its own life
         * counters. The position is caused by the trades that make one (the world sells to a cell, the lenders found by the cells and the
         * fund); the fee, the counters and the dividends are set to figures no other has (stampShortRecordForCheck()), which a save must carry back.
         */
        Exchange shortEx = full.getExchange();
        int shortCo = -1;
        for (int c = 0; c < Equity.COMPANIES.length && shortCo < 0; c++) {
            if (c != Equity.BANK && full.getEquity().valuedOnRecord(c) && full.getHouseholdBalance().sharesHeld(c) > 1 && shortEx.fair(c) > 0) shortCo = c;
        }
        double shortSold = 0;
        if (shortCo >= 0) {
            // The fund holds a quarter of what the biggest holder does (LF1: it lent nothing here, lentByFund 0 == 0 either way), so that it lends too.
            Household biggest = null;
            for (Household h : full.getHouseholdBalance().cells()) {
                if (!h.isEmpty() && h.households() > 0 && (biggest == null || h.shares[shortCo] * h.households() > biggest.shares[shortCo] * biggest.households())) biggest = h;
            }
            double fundTakes = .25 * biggest.shares[shortCo] * biggest.households();
            biggest.shares[shortCo] -= fundTakes / biggest.households();
            full.getEquity().moveCity(shortCo, fundTakes);
            double shortRoom = .5 * Math.min(Exchange.MAX_SHORT_INTEREST * full.getEquity().getOutstanding(shortCo),
                    full.getHouseholdBalance().sharesHeld(shortCo) + full.getEquity().getCityMarketShares(shortCo));
            double shortAt = shortEx.fair(shortCo) * (1 + Exchange.SHORT_BAND);
            shortEx.bookOf(shortCo).withdrawAll();
            shortEx.tradeForCheck(shortCo, Exchange.WORLD_SHORT, OrderBook.Side.SELL, shortAt, shortRoom);
            // ...bought by the household cell with the most households that may put money into shares at all (Exchange.mayBuy: no debt, not locked
            // out, not going short), given the means to stand behind it: the desk of this city has no capital to trade with. With the world file named
            // the biggest cell carried a debt of D$0.0013 a household and was refused every share, so the buy filled nothing and no short opened.
            Household shortBuyer = null;
            for (Household h : full.getHouseholdBalance().cells()) {
                if (!h.isEmpty() && h.households() > 0 && full.getExchange().mayBuy(h) && (shortBuyer == null || h.households() > shortBuyer.households())) shortBuyer = h;
            }
            if (shortBuyer != null) {
                shortBuyer.savings += 1e9;
                for (OrderBook.Fill fill : shortEx.tradeForCheck(shortCo, Exchange.CELL + shortBuyer.key(), OrderBook.Side.BUY, shortAt, shortRoom)) shortSold += fill.quantity();
            }
            shortEx.bookOf(shortCo).withdrawAll();
            shortEx.stampShortRecordForCheck(shortCo);
            full.getEquity().setLifetimeShortPays(shortCo, 987.625);
            // ...and the fee the fund was paid, in its own counters and its ledger (LF1), at a figure no other has.
            full.getFund().receiveLendingFee(Equity.COMPANIES[shortCo], .75, full.getMonth());
        }
        assertTrue("fixture: the world is short of a company the households hold, lent by the cells, with collateral held against it and a record stamped",
                shortCo >= 0 && shortSold > 0 && shortEx.shortShares(shortCo) == shortSold && shortEx.shortCollateral(shortCo) > 0
                        && shortEx.lentByCells(shortCo) > 0 && shortEx.lentByFund(shortCo) > 0 && shortEx.lendingFeeToCells(shortCo) > 0
                        && full.getFund().getLendingFees() == .75 && shortEx.getLifeMarginCalls() == 3);

        // MED5: KIDNEY FAILURE'S POOL holds nobody before dialysis (1960), and this city is in the 1900s: so its people are played through
        // half of 1985 at 70% coverage, which leaves a pool, new patients, unserved and dead on dialysis, and a share served.
        double[] kidneyPeople = new double[AgeBand.values().length];
        for (AgeBand b : AgeBand.values()) kidneyPeople[b.ordinal()] = full.getCohorts().get(b);
        for (int m = PolicyDates.monthOf(1985, 1); m <= PolicyDates.monthOf(1985, 6); m++) {
            full.getKidneyPool().month(m, kidneyPeople, .7, null);
        }

        assertTrue("saved a city with one of everything in it",
                full.saveGame(1, "everything").ok);

        Game back = new Game(full.getGameFiles());
        back.loadGameSave(1);

        /* --- the fixture has to be able to fail before it can pass --- */
        // FS17: was an Observation on the played city's rate; the rate is set by Bank.setDepositRate above, so it is a premise and the law runs.
        assertTrue("fixture: savers really were being paid something",
                full.getBank().depositRate() > 0);
        assertTrue("fixture: the schools really were running",
                full.getEducation().getPayroll() > 0);
        // FS17: the squeeze puts a sector in loss, and the dial is on for every sector (above); nothing waits for a month that has one.
        assertTrue("fixture: the dial really did pay out",
                full.getTotalSubsidyPaid() > 0);
        // FS17: the shelf at half of the want and the cell left without means (above), struck by the two months: nothing waits for a hungry month.
        assertTrue("fixture: somebody really was hungry",
                full.getHealth().getHungerRate() > 0);
        // MA2: row 0 alone was the premise, and the squeeze strips its tier (the biggest retired cell's former one, UNSKILLED): main's 0.0086 a
        // residual, 0 at the held world prices. The tiers the town keeps shop in every arm (rows 1-9 and 11), and the law below reads every row.
        int shopping = 0;
        for (int r = 0; r < full.getHouseholds().getRowCount(); r++) if (full.getHouseholds().getRowShopping(r) > 0) shopping++;
        int tiersShopping = shopping;
        assertTrue("fixture: the tiers really were shopping (at least three rows: " + tiersShopping + ")",
                tiersShopping >= 3);

        /*
         * THE CITY'S REPAIR BILL, added 2026-09-09 when every building in the
         * city started paying to stand. It is struck inside the tick and is
         * exactly the shape this section exists for: the standing stock says
         * what the bill WOULD be, not what was settled, so a reloaded city that
         * rebuilt it from the buildings would disagree with the one that paid
         * it for a month after anything was put up or pulled down.
         */
        assertTrue("fixture: the city really was paying for repairs",
                full.getCityMaintenancePaid() > 0);
        same("what the city paid to keep its buildings up",
                back.getCityMaintenancePaid(), full.getCityMaintenancePaid());
        // ...a line of the budget since 0.7.102 (A15), on the government block's end: it crosses with it.
        same("...the budget's repairs line, which is what it paid",
                back.getEconomyManager().getNationalAccounts().getCityRepairs(),
                full.getEconomyManager().getNationalAccounts().getCityRepairs());
        assertTrue("...and the line is the bill it paid, not nothing",
                full.getEconomyManager().getNationalAccounts().getCityRepairs() == full.getCityMaintenancePaid());
        same("...so the budget's spending, with it, is the same", back.getEconomyManager().getNationalAccounts().getTotalExpenses(),
                full.getEconomyManager().getNationalAccounts().getTotalExpenses());

        /*
         * THE INVESTORS' LAST WORD (0.7.102, Jerus's A22): what the month's
         * investment pass decided for each sector and why, written inside
         * the tick - the Sectors screen's investors' line. Not saved until
         * now, so a reloaded city read "nothing recorded" until it ticked.
         */
        assertTrue("fixture: the investors left a word on some sector",
                full.getLastInvestments().values().stream().anyMatch(w -> !w.isEmpty()));
        assertEquals("the investors' last word survives a save, slot for slot, word for word",
                back.getLastInvestments(), full.getLastInvestments());

        // FS17: unconditional now (it ran only "if saversPaid", the Observation's answer).
        same("what savers are paid", back.getBank().depositRate(),
                full.getBank().depositRate());

        // How the city was founded (0.7.10), read through the game's getters.
        assertEquals("the founding record reads the same: the name", back.getCityName(), full.getCityName());
        assertEquals("...the money", back.getCurrency(), full.getCurrency());
        same("...the treasury it was founded with", back.getFoundingCash(), full.getFoundingCash());
        same("...the vault", back.getFoundingReserveUsd(), full.getFoundingReserveUsd());
        same("...and the world it was founded into", back.getFounding().getMeanInflation(),
                full.getFounding().getMeanInflation());
        assertEquals("...and the ground it stands on (0.7.56)", back.getWorldSeed(), full.getWorldSeed());
        assertTrue("fixture: the whole city was founded on a path and seed that are not the defaults (WN1)",
                full.getFounding().getPath() != Nations.DEFAULT_PATH && full.getFounding().getPathSeed() != Nations.DEFAULT_SEED);
        assertEquals("...and the path of the world beyond it (WN1)", back.getFounding().getPath(), full.getFounding().getPath());
        assertEquals("...and the seed that draws it", back.getFounding().getPathSeed(), full.getFounding().getPathSeed());
        assertTrue("the refinery's crude mix, light, medium and heavy (0.7.79)",
                java.util.Arrays.equals(back.getSectors().refining().getCrudeMix(), crudeMix));
        boolean idle = true;
        for (ham.citybuildersim.sectors.RefineryFlow.Kind k : ham.citybuildersim.sectors.RefineryFlow.Kind.values()) {
            idle &= back.getSectors().refining().idleMonths(k) == full.getSectors().refining().idleMonths(k);
        }
        assertTrue("the refiners' idle months by kind, the spread planner's (0.7.82)", idle
                && back.getSectors().refining().idleMonths(ham.citybuildersim.sectors.RefineryFlow.Kind.COKER) == 9);
        // ...and the processing planners' year (CY1): Copper Refining's, one more's and the last one's, kind by kind, in the order the figures were noted.
        ham.citybuildersim.sectors.SpreadPlanner thenYear = full.getSectors().copperRefining().planner(),
                nowYear = back.getSectors().copperRefining().planner();
        assertTrue("fixture: Copper Refining's planner holds a full year of one more's earnings for two kinds and five months of the last Rod Mill's",
                thenYear.marginMonths(yearSmelter) == ham.citybuildersim.sectors.SpreadPlanner.TRAILING_MONTHS
                        && thenYear.marginMonths(yearRod) == ham.citybuildersim.sectors.SpreadPlanner.TRAILING_MONTHS
                        && Double.isFinite(thenYear.marginOverYear(yearSmelter)) && Double.isFinite(thenYear.marginOverYear(yearRod))
                        && Double.isFinite(thenYear.lastOverYear(yearRod)) && Double.isNaN(thenYear.lastOverYear(yearSmelter))
                        && thenYear.marginOverYear(yearSmelter) != thenYear.marginOverYear(yearRod));
        assertEquals("the processing planners' year, one more's: the smelter's months (CY1)", nowYear.marginMonths(yearSmelter), thenYear.marginMonths(yearSmelter));
        same("...its mean", nowYear.marginOverYear(yearSmelter), thenYear.marginOverYear(yearSmelter));
        assertEquals("...the Rod Mill's months", nowYear.marginMonths(yearRod), thenYear.marginMonths(yearRod));
        same("...its mean", nowYear.marginOverYear(yearRod), thenYear.marginOverYear(yearRod));
        same("...and what the last Rod Mill earned, over its year", nowYear.lastOverYear(yearRod), thenYear.lastOverYear(yearRod));
        assertTrue("...the smelter, none of which stood, has no last one's year after the load either", Double.isNaN(nowYear.lastOverYear(yearSmelter)));
        java.util.Map<String, Double> thenExtras = new java.util.TreeMap<>(), nowExtras = new java.util.TreeMap<>();
        thenYear.saveMargins(thenExtras);
        nowYear.saveMargins(nowExtras);
        assertTrue("...and the figures themselves, month by month, newest first", !thenExtras.isEmpty() && thenExtras.equals(nowExtras));
        assertTrue("...and the holding the last Rod Mill's figures were noted at (REV-CY1), in the saved extras and read back the same: a smaller one would start its year again",
                Double.valueOf(rodHolding).equals(thenExtras.get(ham.citybuildersim.sectors.SpreadPlanner.HOLDING_KEY + yearRod))
                        && Double.valueOf(rodHolding).equals(nowExtras.get(ham.citybuildersim.sectors.SpreadPlanner.HOLDING_KEY + yearRod))
                        && !nowExtras.containsKey(ham.citybuildersim.sectors.SpreadPlanner.HOLDING_KEY + yearSmelter));
        assertTrue("the wells' vintages, each batch's month, count and kind (0.7.84)",
                back.getSectors().oil().vintages().equals(vintages));
        assertTrue("the oil at sea's platforms - each one's field, wells and month - and pipelines, each one's field,"
                        + " kilometres and month (0.7.91)",
                back.getSectors().oil().platforms().equals(seaPlatforms) && back.getSectors().oil().pipelines().equals(seaPipes));
        // ...and the strategic reserve (0.7.85).
        StrategicReserve resThen = full.getReserve(), resNow = back.getReserve();
        assertTrue("fixture: the reserve really did hold crude, with a release standing and a month to settle",
                resThen.getTonnes() > 0 && resThen.getRelease() > 0 && resThen.getSoldAbroad() > 0);
        same("the strategic reserve's crude (0.7.85)", resNow.getTonnes(), resThen.getTonnes());
        same("...its book", resNow.getCost(), resThen.getCost());
        same("...its release", resNow.getRelease(), resThen.getRelease());
        same("...what it bought at home and abroad, for the strike", resNow.getBoughtHome() + resNow.getBoughtAbroad(),
                resThen.getBoughtHome() + resThen.getBoughtAbroad());
        same("...what it sold and shipped", resNow.getSoldHome() + resNow.getSoldAbroad(),
                resThen.getSoldHome() + resThen.getSoldAbroad());
        same("...and what the last strike settled abroad", resNow.getSettledImports() + resNow.getSettledExports(),
                resThen.getSettledImports() + resThen.getSettledExports());
        // ...and the city's old steel (0.7.123): what stands to be bought and the yards' last month (DataSave.oldMetal).
        OldMetal oldThen = full.getOldMetal(), oldNow = back.getOldMetal();
        assertTrue("fixture: the city held old steel from three sellers, and a month of the yards' record",
                oldThen.available() > 0 && oldThen.lastBought() > 0 && oldThen.lastPaid().size() == 2);
        same("the old steel standing to be bought (0.7.123)", oldNow.available(), oldThen.available());
        same("...the households' of it", oldNow.availableFrom(Trade.HOUSEHOLDS), oldThen.availableFrom(Trade.HOUSEHOLDS));
        same("...the offcuts' of it, by source", oldNow.available(OldMetal.Source.OFFCUTS), oldThen.available(OldMetal.Source.OFFCUTS));
        same("...what arose in the yards' last month, and from cars", oldNow.lastArisen() + oldNow.lastArisen(OldMetal.Source.CARS),
                oldThen.lastArisen() + oldThen.lastArisen(OldMetal.Source.CARS));
        same("...what they bought and sent to landfill", oldNow.lastBought() + oldNow.lastLandfill(), oldThen.lastBought() + oldThen.lastLandfill());
        same("...the price they paid a tonne", oldNow.lastPrice(), oldThen.lastPrice());
        assertTrue("...and who was paid what", oldNow.lastPaid().equals(oldThen.lastPaid()));
        // ...and the old copper beside it (0.7.133): its own pool, saved under the same key.
        OldMetal.Pool cuThen = oldThen.copper(), cuNow = oldNow.copper();
        assertTrue("fixture: the city held old copper from two sellers, and a month of the scrap refineries' record",
                cuThen.available() > 0 && cuThen.lastBought() > 0 && cuThen.lastPaid().size() == 2);
        same("the old copper standing to be bought (0.7.133)", cuNow.available(), cuThen.available());
        same("...a seller's of it, and by source", cuNow.availableFrom(Sectors.REAL_ESTATE) + cuNow.available(OldMetal.Source.DEMOLITIONS),
                cuThen.availableFrom(Sectors.REAL_ESTATE) + cuThen.available(OldMetal.Source.DEMOLITIONS));
        same("...what arose in the refineries' last month, bought, to landfill, and the price", cuNow.lastArisen() + cuNow.lastBought()
                + cuNow.lastLandfill() + cuNow.lastPrice(), cuThen.lastArisen() + cuThen.lastBought() + cuThen.lastLandfill() + cuThen.lastPrice());
        assertTrue("...and who was paid what for it", cuNow.lastPaid().equals(cuThen.lastPaid()));
        // ...and the ports' month (0.7.86): the band and the road are struck from it on the load, the boats from its tonnes.
        Ports portThen = full.getPorts(), portNow = back.getPorts();
        boolean portSame = portThen.anyAtSea() && portNow.crudeShip() == Ports.Ship.VLCC
                && portNow.billedCrudeShip() == Ports.Ship.SUEZMAX && portNow.getHeldBack() == portThen.getHeldBack()
                && portNow.crudeSeaIn() == portThen.crudeSeaIn() && portNow.crudeSeaOut() == portThen.crudeSeaOut()
                && portNow.crudeTrade() == portThen.crudeTrade()
                && java.util.Arrays.equals(portNow.seaOfStream(), portThen.seaOfStream());
        for (Ports.Cargo c : Ports.Cargo.values()) {
            portSame &= portNow.share(c) == portThen.share(c) && portNow.seaFirst(c) == portThen.seaFirst(c)
                    && portNow.seaIn(c) == portThen.seaIn(c) && portNow.seaOut(c) == portThen.seaOut(c)
                    && portNow.tradeIn(c) == portThen.tradeIn(c) && portNow.tradeOut(c) == portThen.tradeOut(c);
        }
        assertTrue("the ports' month: each kind's share in force and whether it goes before the railway, crude's class,"
                + " the road's shares, and the month's tonnes by kind and direction (0.7.86)", portSame);
        // ...and the forecourts' month (0.7.83): the planner reads its litres next month, the page its prices.
        ham.citybuildersim.sectors.Retail pumpThen = full.getSectors().retail(), pumpNow = back.getSectors().retail();
        assertTrue("fixture: the forecourts really were selling the drivers' petrol",
                pumpThen.getPumpLitres() + pumpThen.getQueueLitres() > 0 && pumpThen.getFuelBill() > 0);
        same("the forecourts' litres at the pump (0.7.83)", pumpNow.getPumpLitres(), pumpThen.getPumpLitres());
        same("...past the stations", pumpNow.getQueueLitres(), pumpThen.getQueueLitres());
        same("...what the stations could sell", pumpNow.getPumpCapacity(), pumpThen.getPumpCapacity());
        same("...the pump price", pumpNow.getPumpPrice(), pumpThen.getPumpPrice());
        same("...the queue's", pumpNow.getQueuePrice(), pumpThen.getQueuePrice());
        same("...the wholesale a litre", pumpNow.getWholesaleLitre(), pumpThen.getWholesaleLitre());
        same("...the drivers' bill", pumpNow.getFuelBill(), pumpThen.getFuelBill());
        same("...and what of the wholesale the world was paid", pumpNow.getFuelImported(), pumpThen.getFuelImported());

        /*
         * WHAT A LOAN COSTS, STRUCK AT THE CLOSE (0.7.7). The bank prices
         * every loan from four parts, two of them struck when the month
         * closed from flows no reloaded city can re-read - the share of its
         * funding at the window and a trailing year of running costs - so
         * the save carries the parts and the year of costs,
         * and a reloaded city quotes the prime the live one does. And the
         * profit the bank booked after its close, which next month's tax
         * and dividend count, is a flow with the same problem.
         */
        double dial = full.getDebtManager().getPolicyRate();
        assertTrue("fixture: the bank really had a price with every part in it",
                full.getBank().runningCostRate() > 0 && full.getBank().expectedLossRate() > 0
                        && full.getBank().capitalCharge(dial, Bank.PRIME_TERM_MONTHS, Bank.RISK_BUSINESS) > 0);
        same("the bank's prime", back.getBank().prime(dial), full.getBank().prime(dial));
        same("...what a household pays it", back.getBank().householdRate(dial),
                full.getBank().householdRate(dial));
        same("...what the carry trade is lent at", back.getBank().carryRate(dial),
                full.getBank().carryRate(dial));
        same("...its running costs per dollar lent", back.getBank().runningCostRate(),
                full.getBank().runningCostRate());
        same("...what it expects to lose", back.getBank().expectedLossRate(),
                full.getBank().expectedLossRate());
        same("...and how much of its money came from the window", back.getBank().windowShare(),
                full.getBank().windowShare());
        double[] recordLived = full.getBank().pricingHistoryToSave();
        double[] recordBack = back.getBank().pricingHistoryToSave();
        boolean recordSame = recordLived.length == recordBack.length;
        for (int i = 0; recordSame && i < recordLived.length; i++) {
            recordSame = Math.abs(recordLived[i] - recordBack[i]) < 1e-9;
        }
        assertTrue("its year of costs came back whole", recordSame);
        same("the profit it booked after its close", back.getBank().lateProfit(),
                full.getBank().lateProfit());
        /*
         * WHAT IT SET ASIDE, THE TARGET IT CHOSE AND ITS MONTH (0.7.8). The
         * allowance is a stock the month's provision struck from borrowers as
         * they stood then; the target is struck from a record of provisions
         * no end of month can rebuild; and the month's statement lines are
         * flows - a reloaded Income page read zeroes until a month was played.
         */
        Bank livedBank = full.getBank(), backBank = back.getBank();
        assertTrue("fixture: the bank really had set something aside", livedBank.getAllowance() > 0);
        same("what the bank has set aside against its loans", backBank.getAllowance(), livedBank.getAllowance());
        /*
         * THE QUARTER (0.7.8): the readings the bank rates a sector on are
         * saved by name - so every sector's quarter and the borrower's own
         * risk a new loan is priced at come back as they were. (Not the whole
         * quote: prime is struck again on the load path before the bank is
         * back, and next month's top prices it afresh.)
         */
        BusinessDebtManager liveCredit = full.getEconomyManager().getBusinessDebtManager();
        BusinessDebtManager backCredit = back.getEconomyManager().getBusinessDebtManager();
        for (String k : liveCredit.sectors()) {
            same("  " + k + ": its quarter's debt, as the bank reads it", backCredit.quarterPrincipal(k), liveCredit.quarterPrincipal(k));
            same("  ...and its assets", backCredit.quarterAssets(k), liveCredit.quarterAssets(k));
            same("  ...and the risk its next loan is priced at, over prime", backCredit.getRiskSpread(k), liveCredit.getRiskSpread(k));
        }
        /*
         * THE LANDLORDS' MORTGAGES (0.7.11): each one whole - its balance, the
         * rate it was written at for its term, the term and the amortization
         * left - so the next payment and the next renewal are the live
         * city's; and the flows and records no reloaded city can re-read: the
         * principal the month's payments took, the insurance's premiums and
         * claims over the city's life, and the budget's two lines.
         */
        String landlords = Sectors.REAL_ESTATE;
        assertTrue("fixture: the city's landlords owe insured mortgages, and paid them down this month",
                !liveCredit.getMortgages(landlords).isEmpty() && liveCredit.getMortgageRepaidThisMonth(landlords) > 0);
        same("what the landlords owe on their mortgages", backCredit.getMortgagePrincipal(landlords),
                liveCredit.getMortgagePrincipal(landlords));
        same("...at the rate each was written at for its term", backCredit.getMortgageRate(landlords),
                liveCredit.getMortgageRate(landlords));
        same("...their next payment", backCredit.getMortgagePayment(landlords), liveCredit.getMortgagePayment(landlords));
        same("...their next renewal", backCredit.getNextRenewalMonth(landlords), liveCredit.getNextRenewalMonth(landlords));
        same("...the principal the month's payments took", backCredit.getMortgageRepaidThisMonth(landlords),
                liveCredit.getMortgageRepaidThisMonth(landlords));
        same("...the premiums the insurance has taken over the city's life", backCredit.getPremiumsTotal(),
                liveCredit.getPremiumsTotal());
        same("...and the claims it has paid", backCredit.getInsuredWrittenOffTotal(), liveCredit.getInsuredWrittenOffTotal());
        same("...the budget's premium line", back.getEconomyManager().getNationalAccounts().getMortgagePremiums(),
                full.getEconomyManager().getNationalAccounts().getMortgagePremiums());
        same("...and its claims line", back.getEconomyManager().getNationalAccounts().getMortgageClaims(),
                full.getEconomyManager().getNationalAccounts().getMortgageClaims());
        same("...and the bank's book of them", back.getBank().getMortgageBook(), full.getBank().getMortgageBook());
        /*
         * THE BUSINESSES' BONDS (0.7.12): every bond whole - its face, its
         * coupon, its term and who holds it - and the orders resting on its
         * book; each cell's own bonds and what a unit of them is worth this
         * month, which their plan reads; the bank's bonds and its book's
         * concentration, struck again on the load path from the market; the
         * month's flows the Bonds page, the Trade tab and the sector screen
         * read; and the lender's record of what bondholders lost.
         */
        BondMarket liveBonds = full.getBondMarket(), backBonds = back.getBondMarket();
        assertTrue("fixture: the city's businesses owe bonds, and orders rest on their books",
                !liveBonds.getBonds().isEmpty() && liveBonds.getLifeIssues() > 0);
        same("the bonds outstanding", backBonds.getBonds().size(), liveBonds.getBonds().size());
        same("...their face", backBonds.totalFace(), liveBonds.totalFace());
        same("...the households' of it", backBonds.faceHeldByHouseholds(), liveBonds.faceHeldByHouseholds());
        same("...the bank's", backBonds.faceHeldByBank(), liveBonds.faceHeldByBank());
        same("...the companies'", backBonds.faceHeldByCompanies(), liveBonds.faceHeldByCompanies());
        same("...the world's", backBonds.faceHeldByWorld(), liveBonds.faceHeldByWorld());
        same("...their coupon, weighted", backBonds.averageCoupon(), liveBonds.averageCoupon());
        double liveOrders = 0, backOrders = 0;
        for (CorporateBond b : liveBonds.getBonds()) {
            liveOrders += liveBonds.bookOf(b).depth(OrderBook.Side.BUY, 1e-9) + liveBonds.bookOf(b).depth(OrderBook.Side.SELL, 1e9);
            CorporateBond t = backBonds.bond(b.id());
            if (t != null) backOrders += backBonds.bookOf(t).depth(OrderBook.Side.BUY, 1e-9) + backBonds.bookOf(t).depth(OrderBook.Side.SELL, 1e9);
        }
        same("...the orders resting on their books", backOrders, liveOrders);
        same("the households' bonds", back.getHouseholdBalance().totalBonds(), full.getHouseholdBalance().totalBonds());
        var paidBills = full.getHouseholds().journal(full.getFamilies());
        assertTrue("the per-cell payslip and fixed bills survive reload",
                paidBills.cells().values().stream().anyMatch(a -> a.allocation() != null)
                && paidBills.equals(back.getHouseholds().journal(back.getFamilies())));
        boolean cardsMatch = true;
        for (Household c : full.getHouseholdBalance().cells()) {
            Household t = back.getHouseholdBalance().cellByKey(c.key());
            cardsMatch &= t != null && java.util.Objects.equals(c.allocation, t.allocation);
            cardsMatch &= t != null && c.revolving == t.revolving && c.lateDebt == t.lateDebt
                    && c.lateShare == t.lateShare && c.shutOut == t.shutOut
                    && c.minimumPaid == t.minimumPaid && c.minimumDue == t.minimumDue
                    && c.emergencyBill == t.emergencyBill && c.cardWrittenOff == t.cardWrittenOff && c.rate == t.rate;
            cardsMatch &= t != null && c.bankruptcyLeaving == t.bankruptcyLeaving && c.bankruptcyCash == t.bankruptcyCash;
        }
        assertTrue("HC1 card positions and settled flows cross the loader", cardsMatch);
        assertTrue("HC2 annual debt surveys cross the history loader",
                full.getHistorySave().getDebtSurveys().equals(back.getHistorySave().getDebtSurveys()));
        assertTrue("used-car trade and asset mark cross the city loader exactly",
                full.getMotoring().usedTradeForSave().equals(back.getMotoring().usedTradeForSave()));
        assertTrue("fixture: the saved used-car mark is an actual positive trade price",
                full.getMotoring().getUsedCarsTraded() > 0 && full.getMotoring().getUsedCarPrice() > 0);
        // PW2: the month's used-car price, the households' cars' mark in their assets (DataSave.usedCarPrice): unsaved, a loaded city
        // marked them at the showroom's floor until its next month, and the line below parted in debtToAssets by 3.7e-9.
        same("the month's used-car price crosses the loader, the households' cars' mark", back.getMotoring().getUsedCarPrice(),
                full.getMotoring().getUsedCarPrice());
        assertTrue("HC2 current debt statistics cross the fully populated city loader exactly",
                full.getHouseholdBalance().debtStatistics().equals(back.getHouseholdBalance().debtStatistics()));
        // ...each cell's own, bond by bond, by the cell's name (0.7.12 round 2).
        int cellsWithBonds = 0, cellsBack = 0;
        for (Household c : full.getHouseholdBalance().cells()) {
            if (c.bondFace.isEmpty()) continue;
            cellsWithBonds++;
            Household t = back.getHouseholdBalance().cellByKey(c.key());
            if (t != null && t.bondFace.equals(c.bondFace)) cellsBack++;
        }
        same("...each cell's own, bond by bond, by its name (" + cellsWithBonds + " cells)", cellsBack, cellsWithBonds);
        // ...and the shares' books (round 2): the last trade, fair value and what rests.
        Exchange liveEx = full.getExchange(), backEx = back.getExchange();
        double livePrices = 0, backPrices = 0, liveResting = 0, backResting = 0;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            livePrices += liveEx.price(c) + liveEx.fair(c);
            backPrices += backEx.price(c) + backEx.fair(c);
            liveResting += liveEx.bookOf(c).depth(OrderBook.Side.BUY, 1e-12) + liveEx.bookOf(c).depth(OrderBook.Side.SELL, 1e12);
            backResting += backEx.bookOf(c).depth(OrderBook.Side.BUY, 1e-12) + backEx.bookOf(c).depth(OrderBook.Side.SELL, 1e12);
        }
        same("the shares' last trades and fair values", backPrices, livePrices);
        same("...and the orders resting on their books", backResting, liveResting);
        // ...and the world's short (EM2), every figure of it: the position and the collateral, who lends it, the month's fees, the life counters
        // and what the short has paid at the dividends - the company's own, and the sum over all.
        if (shortCo >= 0) {
            same("the world's short of " + Equity.COMPANIES[shortCo], backEx.shortShares(shortCo), liveEx.shortShares(shortCo));
            same("...the collateral held against it", backEx.shortCollateral(shortCo), liveEx.shortCollateral(shortCo));
            same("...the shares the cells lend", backEx.lentByCells(shortCo), liveEx.lentByCells(shortCo));
            same("...the shares the fund lends", backEx.lentByFund(shortCo), liveEx.lentByFund(shortCo));
            same("...the month's fee the cells were paid", backEx.lendingFeeToCells(shortCo), liveEx.lendingFeeToCells(shortCo));
            same("...and the fund", backEx.lendingFeeToFund(shortCo), liveEx.lendingFeeToFund(shortCo));
            same("...the fund's own income from it, the month's and the life's (LF1)", back.getFund().getMonthLendingFees() + 3 * back.getFund().getLendingFees(),
                    full.getFund().getMonthLendingFees() + 3 * full.getFund().getLendingFees());
            double rowsBack = 0, rowsLive = 0;
            for (FundLedger.Activity row : back.getFund().getLedger().getActivity()) if (FundLedger.LENDING_FEE.equals(row.kind())) rowsBack += row.money();
            for (FundLedger.Activity row : full.getFund().getLedger().getActivity()) if (FundLedger.LENDING_FEE.equals(row.kind())) rowsLive += row.money();
            same("...and its ledger's LENDING_FEE rows", rowsBack, rowsLive);
            assertTrue("...which are the fee it was paid, so the comparison is not of two zeros", rowsLive == .75 && full.getFund().getLendingFees() == .75);
            same("...what the short has paid at the dividends over the city's life", back.getEquity().getLifetimeShortPays(shortCo),
                    full.getEquity().getLifetimeShortPays(shortCo));
            same("...the quote it is short at", backEx.price(shortCo), liveEx.price(shortCo));
        }
        double liveShorts = 0, backShorts = 0;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            liveShorts += liveEx.shortShares(c) + liveEx.shortCollateral(c) + liveEx.lentByCells(c) + liveEx.lentByFund(c)
                    + liveEx.lendingFeeThisMonth(c) + full.getEquity().getLifetimeShortPays(c);
            backShorts += backEx.shortShares(c) + backEx.shortCollateral(c) + backEx.lentByCells(c) + backEx.lentByFund(c)
                    + backEx.lendingFeeThisMonth(c) + back.getEquity().getLifetimeShortPays(c);
        }
        same("...every company's together", backShorts, liveShorts);
        same("...shares sold short and what they fetched, over the city's life", backEx.getLifeShortSold() + backEx.getLifeShortSoldValue(),
                liveEx.getLifeShortSold() + liveEx.getLifeShortSoldValue());
        same("...shares covered and what that cost", backEx.getLifeShortCovered() + backEx.getLifeShortCoveredValue(),
                liveEx.getLifeShortCovered() + liveEx.getLifeShortCoveredValue());
        same("...the asks posted and the months a short stood open", backEx.getLifeShortAsks() * 1000.0 + backEx.getLifeShortMonths(),
                liveEx.getLifeShortAsks() * 1000.0 + liveEx.getLifeShortMonths());
        same("...the margin calls and the recalls", backEx.getLifeMarginCalls() * 1000.0 + backEx.getLifeRecalls(),
                liveEx.getLifeMarginCalls() * 1000.0 + liveEx.getLifeRecalls());
        same("...and the fees paid", backEx.getLifeLendingFees(), liveEx.getLifeLendingFees());
        same("...and what a unit of them is worth this month", back.getHouseholdBalance().getBondRatio(),
                full.getHouseholdBalance().getBondRatio());
        same("the bank's bonds, at what they cost it", back.getBank().getBondBook(), full.getBank().getBondBook());
        same("...weighed as loans", back.getBank().getBondWeighted(), full.getBank().getBondWeighted());
        same("...and the capital its book's concentration adds", back.getBank().getConcentrationAddOn(),
                full.getBank().getConcentrationAddOn());
        same("the month's issues, for the Bonds page", backBonds.getIssuedFace(), liveBonds.getIssuedFace());
        same("...the coupons paid abroad, for the Trade tab", backBonds.getCouponsAbroad(), liveBonds.getCouponsAbroad());
        same("...the world's purchases", backBonds.getWorldPurchases(), liveBonds.getWorldPurchases());
        same("...last month's book", backBonds.getLastPostedSell(), liveBonds.getLastPostedSell());
        same("...and over the city's life, the coupons the households were paid", backBonds.getLifeCouponsHouseholds(),
                liveBonds.getLifeCouponsHouseholds());
        for (String k : liveCredit.sectors()) {
            same("  " + k + ": its bonds", backCredit.getBondPrincipal(k), liveCredit.getBondPrincipal(k));
            same("  ...what bondholders have lost on them", backCredit.getBondWrittenOffTotal(k), liveCredit.getBondWrittenOffTotal(k));
            same("  ...its month's bond lines on the sector screen", backBonds.getIssued(k) + backBonds.getCouponsTo(k)
                    + backBonds.getBoughtNet(k), liveBonds.getIssued(k) + liveBonds.getCouponsTo(k) + liveBonds.getBoughtNet(k));
        }
        // ...and round 2's: the months its book has not kept its branches'
        // staff (Bank.lastMonthToSave(); MortgageCheck section 11 saves a
        // city with the streak running), and what its leverage ratio reads.
        same("...how long the bank's book has not kept its branches' staff",
                back.getBank().getUncoveredMonths(), full.getBank().getUncoveredMonths());
        same("...and its capital against everything it has lent", back.getBank().leverageRatio(),
                full.getBank().leverageRatio());
        same("the builders' salvage at what they paid for it", back.getSectors().construction().getSalvageCost(),
                full.getSectors().construction().getSalvageCost());
        same("...the month's provision", backBank.provisions(), livedBank.provisions());
        same("...the capital target it chose", backBank.capitalTarget(), livedBank.capitalTarget());
        same("...its interest income, on the reloaded Profit page", backBank.interestIncome(), livedBank.interestIncome());
        same("...its fees", backBank.feeIncome(), livedBank.feeIncome());
        same("...its profit before tax", backBank.profitBeforeTax(), livedBank.profitBeforeTax());
        same("...what it kept", backBank.getNetIncome(), livedBank.getNetIncome());
        same("...what it paid its owners, this month and over the year", backBank.getDividendsPaid()
                + backBank.dividendsOverYear(), livedBank.getDividendsPaid() + livedBank.dividendsOverYear());
        same("...and the equity it opened the month with", backBank.getOpeningEquity(), livedBank.getOpeningEquity());
        for (String record : new String[]{ "lines", "capital" }) {
            double[] a = record.equals("lines") ? livedBank.monthLinesToSave() : livedBank.capitalRecordToSave();
            double[] b = record.equals("lines") ? backBank.monthLinesToSave() : backBank.capitalRecordToSave();
            boolean whole = a.length == b.length;
            for (int i = 0; whole && i < a.length; i++) whole = Math.abs(a[i] - b[i]) < 1e-9;
            assertTrue("its month's " + record + (record.equals("lines") ? "" : " record") + " came back whole", whole);
        }
        java.util.Map<String, double[]> booksLived = livedBank.allowanceToSave(), booksBack = backBank.allowanceToSave();
        boolean booksWhole = booksLived.keySet().equals(booksBack.keySet());
        for (String k : booksLived.keySet()) {
            if (!booksWhole) break;
            booksWhole = java.util.Arrays.equals(booksLived.get(k), booksBack.get(k));
        }
        assertTrue("...and its allowance, book by book", booksWhole);
        /*
         * ...AND ITS YEAR OF STATEMENTS (0.7.9). The Bank tab's last-month
         * column and its last twelve months are read from months that no end
         * of month can give back; so is the interest by who paid it, which
         * rides the month's lines above.
         */
        assertTrue("fixture: the bank had last month on file", livedBank.knowsLastMonth());
        same("last month's profit, beside this month's, on the reloaded Bank tab",
                backBank.lastMonth(Bank.Line.NET), livedBank.lastMonth(Bank.Line.NET));
        same("...the last twelve months' interest", backBank.overYear(Bank.Line.INTEREST),
                livedBank.overYear(Bank.Line.INTEREST));
        same("...this month's interest from the businesses", backBank.getInterestFromBusinesses(),
                livedBank.getInterestFromBusinesses());
        assertTrue("...and its year of statements came back whole",
                java.util.Arrays.equals(backBank.statementYearToSave(), livedBank.statementYearToSave()));
        /*
         * ...AND ITS BALANCE SHEET A YEAR BACK (0.7.13), which the Balance
         * sheet page's second column reads: a stock twelve months gone that
         * no end of month can give back.
         */
        assertTrue("fixture: the bank had a year of balance sheets on file", livedBank.knowsYearAgo());
        same("its equity a year ago, on the reloaded Balance sheet page",
                backBank.yearAgo(Bank.Sheet.EQUITY), livedBank.yearAgo(Bank.Sheet.EQUITY));
        same("...what the businesses owed it then", backBank.yearAgo(Bank.Sheet.BUSINESS_LOANS),
                livedBank.yearAgo(Bank.Sheet.BUSINESS_LOANS));
        assertTrue("...and the year of sheets came back whole",
                java.util.Arrays.equals(backBank.sheetYearToSave(), livedBank.sheetYearToSave()));
        same("...and this month's sheet leaves the same unexplained", backBank.sheetResidual(),
                livedBank.sheetResidual());
        /*
         * ...AND ITS EQUITY IN TWO PARTS (0.7.13, round 2): two counters no
         * end of month can give back, saved by name at the top of the month,
         * the month's own causes riding its statement lines.
         */
        assertTrue("fixture: the bank keeps its equity in two parts", livedBank.knowsEquitySplit());
        same("its paid-in capital, on the reloaded Balance sheet page", backBank.paidInCapital(),
                livedBank.paidInCapital());
        same("...its retained earnings", backBank.retainedEarnings(), livedBank.retainedEarnings());
        same("...and the two still add up to its equity", backBank.equitySplitResidual(),
                livedBank.equitySplitResidual());
        /*
         * ...AND THE TREASURY'S ROLLOVER (0.7.13): the setting by name, the
         * ledger of what it netted and its record. This city borrows nothing,
         * so its ledger is empty; TreasuryCheck section 7 round-trips one
         * with months in it.
         */
        assertTrue("the rollover's setting survives a save",
                back.getRolloverMode() == Rollover.Mode.TWELVE_MONTH_BILL);
        assertTrue("...its ledger and its record with it",
                java.util.Arrays.equals(back.getRollover().ledgerToSave(), full.getRollover().ledgerToSave())
                        && java.util.Arrays.equals(back.getRollover().recordToSave(), full.getRollover().recordToSave()));
        same("...and what a reloaded city says falls due next month", back.rolloverPlan().due(),
                full.rolloverPlan().due());
        same("...and the year's surplus it would net from", back.surplusOverLastYear(), full.surplusOverLastYear());
        // ...and the account fee in the households' books, a line of its own.
        assertTrue("fixture: the households really paid account fees",
                full.getHouseholds().getAccountFees() > 0);
        same("what the households paid in account fees", back.getHouseholds().getAccountFees(),
                full.getHouseholds().getAccountFees());
        for (int r = 0; r < full.getHouseholds().getRowCount(); r++) {
            same("tier " + r + " account fees", back.getHouseholds().getRowAccountFees(r),
                    full.getHouseholds().getRowAccountFees(r));
        }
        same("what the dial paid out", back.getTotalSubsidyPaid(),
                full.getTotalSubsidyPaid());
        assertEquals("the paid subsidy and prize total came back exactly",
                back.getEconomyManager().getSubsidiesPaid(), full.getEconomyManager().getSubsidiesPaid());
        same("the schools' payroll", back.getEducation().getPayroll(),
                full.getEducation().getPayroll());
        same("...their upkeep", back.getEducation().getUpkeep(),
                full.getEducation().getUpkeep());
        same("...the fees they waived", back.getEducation().getSubsidy(),
                full.getEducation().getSubsidy());
        same("...and the fees they collected", back.getEducation().getFees(),
                full.getEducation().getFees());
        same("the hunger inside the sick rate", back.getHealth().getHungerRate(),
                full.getHealth().getHungerRate());
        // The clinic's price and premium, and what they did (2026-09-19).
        assertTrue("fixture: the health premium really was collected",
                full.getEconomyManager().getHealthPremiums() > 0);
        same("the fee scale", back.getEconomyManager().getTaxPolicy().getHealthFeeScale(),
                full.getEconomyManager().getTaxPolicy().getHealthFeeScale());
        same("...and the health premium", back.getEconomyManager().getTaxPolicy().getHealthPremiumRate(),
                full.getEconomyManager().getTaxPolicy().getHealthPremiumRate());
        same("...the scale the service charges at", back.getHealthcare().getFeeScale(),
                full.getHealthcare().getFeeScale());
        same("...what the premium raised", back.getEconomyManager().getNationalAccounts().getHealthPremiums(),
                full.getEconomyManager().getNationalAccounts().getHealthPremiums());
        same("...what the households paid of it", back.getHouseholds().getHealthPremiums(),
                full.getHouseholds().getHealthPremiums());
        same("...the treatment bill at full service", back.getHealthcare().fullTreatmentFees(),
                full.getHealthcare().fullTreatmentFees());
        /*
         * ...AND THE FEES BY KIND (A3, 0.7.46): each is the people that kind
         * treated times its fee, and the people were not saved, so a reloaded
         * Care page read 0 for every kind under a treatment line carried
         * whole. Added in the order the month adds them, the three are the
         * line - in the live city, and in its reload.
         */
        Healthcare careLive = full.getHealthcare(), careBack = back.getHealthcare();
        double kindsLive = careLive.feesFrom(CareType.GENERAL) + careLive.feesFrom(CareType.CHILDCARE)
                + careLive.feesFrom(CareType.SENIOR);
        double kindsBack = careBack.feesFrom(CareType.GENERAL) + careBack.feesFrom(CareType.CHILDCARE)
                + careBack.feesFrom(CareType.SENIOR);
        assertTrue("fixture: the live city's care charged fees, and they add up to its line",
                careLive.getTreatmentFees() > 0 && careLive.feesFrom(CareType.GENERAL) > 0
                        && Math.abs(kindsLive - careLive.getTreatmentFees()) <= 1e-9 * careLive.getTreatmentFees());
        boolean kindsKept = Math.abs(kindsBack - careBack.getTreatmentFees()) <= 1e-9 * Math.max(1, careBack.getTreatmentFees());
        for (CareType care : new CareType[] { CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR }) {
            kindsKept &= Math.abs(careBack.feesFrom(care) - careLive.feesFrom(care)) < 1e-9;
            same(care.getLabel() + ": offered care", careBack.getOffered(care), careLive.getOffered(care));
            same(care.getLabel() + ": priced out of care", careBack.getPricedOut(care), careLive.getPricedOut(care));
            same(care.getLabel() + ": the share who could pay", careBack.getAffordability(care), careLive.getAffordability(care));
        }
        assertTrue("just loaded, care's fees by kind add up to its line as the live city's do", kindsKept);
        for (int r = 0; r < full.getHouseholds().getRowCount(); r++) {
            same("row " + r + " care bill", back.getHouseholds().getRowCareBilled(r),
                    full.getHouseholds().getRowCareBilled(r));
            same("row " + r + " health premium", back.getHouseholds().getRowHealthPremiums(r),
                    full.getHouseholds().getRowHealthPremiums(r));
        }
        for (Household c : full.getHouseholdBalance().cells()) {
            Household again = null;
            for (Household d : back.getHouseholdBalance().cells()) if (d.key().equals(c.key())) again = d;
            if (again == null || c.households() < .5) continue;
            same(c.label() + ": the share who paid for care", again.carePaid(), c.carePaid());
        }
        same("households doubled up", back.getFamilies().getDoubledUpHouseholds(),
                full.getFamilies().getDoubledUpHouseholds());
        same("...and the ones a studio turned away",
                back.getFamilies().getRefusedByStudio(),
                full.getFamilies().getRefusedByStudio());
        for (int r = 0; r < full.getHouseholds().getRowCount(); r++) {
            same("tier " + r + " shopping", back.getHouseholds().getRowShopping(r),
                    full.getHouseholds().getRowShopping(r));
            same("tier " + r + " rent", back.getHouseholds().getRowRent(r),
                    full.getHouseholds().getRowRent(r));
        }
        same("the government's surplus",
                back.getEconomyManager().getNationalAccounts().getBalance(),
                full.getEconomyManager().getNationalAccounts().getBalance());
        same("...and the business tax inside it",
                back.getEconomyManager().getNationalAccounts().getTaxBusiness(),
                full.getEconomyManager().getNationalAccounts().getTaxBusiness());

        /*
         * THE TREASURY'S JOURNAL, since 2026-09-18: last month's non-budget
         * movements by name, which the bridge on the Government tab opens
         * into, and the residual under them. A flow, and a list of them, so
         * a reloaded city cannot rebuild it. This city buys a thousand of
         * reserves before every month the fixture waits (its repairs were the
         * line until 0.7.102 made them a budget line), so the journal has at
         * least one line to lose.
         */
        java.util.List<TreasuryJournal.Entry> lived = full.getTreasuryJournal();
        java.util.List<TreasuryJournal.Entry> loaded = back.getTreasuryJournal();
        assertTrue("fixture: the treasury's journal had lines in it", !lived.isEmpty());
        assertTrue("the treasury's journal has as many lines as it had", loaded.size() == lived.size());
        for (int i = 0; i < Math.min(lived.size(), loaded.size()); i++) {
            assertTrue("...line " + (i + 1) + " is still \"" + lived.get(i).label() + "\"",
                    lived.get(i).label().equals(loaded.get(i).label()));
            same("...and still says " + String.format("%,.2f", lived.get(i).amount()),
                    loaded.get(i).amount(), lived.get(i).amount());
        }
        same("...and what the journal left unexplained",
                back.getTreasuryResidual(), full.getTreasuryResidual());

        /*
         * THE MONTH THE PEOPLE PAGE DRAWS (0.7.27, SAVE_FORMAT 30). Migration's
         * last month, the pyramid's dead by cause, and the two halves of the
         * hunger: flows nothing in the next month reads, so every section
         * above passed without them - and a reloaded People page read "a city
         * this good draws 0", moved in 0, moved out 0, the dead with no cause
         * under them and the shelves full. Each is caused before it is
         * compared.
         */
        Migration drew = full.getMigration(), drawsAgain = back.getMigration();
        assertTrue("fixture: the city drew people and somebody moved this month",
                drew.getLastTarget() > 0 && drew.getLastArrivals() + drew.getLastDepartures() > 0);
        same("the draw the People page shows", drawsAgain.getLastTarget(), drew.getLastTarget());
        same("...its jobs' half", drawsAgain.getLastJobDraw(), drew.getLastJobDraw());
        same("...and its homes' half", drawsAgain.getLastHomeDraw(), drew.getLastHomeDraw());
        same("...the posts it was struck on", drawsAgain.getLastJobs(), drew.getLastJobs());
        same("...the people the homes hold", drawsAgain.getLastHomeCapacity(), drew.getLastHomeCapacity());
        same("...the residents a post supports", drawsAgain.getLastResidentsPerJob(), drew.getLastResidentsPerJob());
        same("...senior care's pull", drawsAgain.getLastSeniorPull(), drew.getLastSeniorPull());
        same("...the rent's", drawsAgain.getLastAffordabilityPull(), drew.getLastAffordabilityPull());
        same("...and crime's", drawsAgain.getLastCrimePull(), drew.getLastCrimePull());
        same("how much of the draw housing let in", drawsAgain.getLastCrowding(), drew.getLastCrowding());
        same("the payroll in trades whose people may leave", drawsAgain.getLastDecliningShare(),
                drew.getLastDecliningShare());
        same("the month's arrivals", drawsAgain.getLastArrivals(), drew.getLastArrivals());
        same("...and the brake they took (WG2-R)", drawsAgain.getLastBrake(), drew.getLastBrake());
        same("...and its departures", drawsAgain.getLastDepartures(), drew.getLastDepartures());
        same("...the ones the work pushed out", drawsAgain.getLastWorkDepartures(), drew.getLastWorkDepartures());
        same("...the ones who went broke", drawsAgain.getLastBankruptcyDepartures(),
                drew.getLastBankruptcyDepartures());
        same("...and the ones crime drove out", drawsAgain.getLastCrimeDepartures(), drew.getLastCrimeDepartures());
        for (WageBand band : WageBand.values()) {
            same("who arrived: " + band.label(), drawsAgain.getLastArrivalMix()[band.ordinal()],
                    drew.getLastArrivalMix()[band.ordinal()]);
            same("who left: " + band.label(), drawsAgain.getLastDepartureMix()[band.ordinal()],
                    drew.getLastDepartureMix()[band.ordinal()]);
        }
        boolean licencesKept = true;
        for (int j = 0; j < drew.getLastArrivalLicences().length; j++) {
            licencesKept &= Math.abs(drawsAgain.getLastArrivalLicences()[j] - drew.getLastArrivalLicences()[j]) < 1e-9;
        }
        assertTrue("...and which of the arrivals held a licence", licencesKept);

        PopulationCohorts died = full.getCohorts(), diedAgain = back.getCohorts();
        assertTrue("fixture: people died this month", died.getLastDeaths() > 0);
        same("the dead of age", diedAgain.getLastDeathsOfAge(), died.getLastDeathsOfAge());
        same("...the killed", diedAgain.getLastKilled(), died.getLastKilled());
        same("...and the ones who aged out at 120", diedAgain.getLastAgedOut(), died.getLastAgedOut());
        // THE CAUSES OF DEATH OF 1900 (R0b): the cohorts' count of them, and the causes' own book of the month, the year and the city.
        assertTrue("fixture: people died of the causes of 1900 this month", died.getLastCauseDeaths() > 0);
        same("...the dead of the causes of 1900", diedAgain.getLastCauseDeaths(), died.getLastCauseDeaths());
        CausesOfDeath bookKept = full.getCausesOfDeath(), bookBack = back.getCausesOfDeath();
        for (CausesOfDeath.Cause cause : CausesOfDeath.Cause.values()) {
            same("...the dead of " + cause.label() + " last month", bookBack.getLastDeaths(cause), bookKept.getLastDeaths(cause));
            same("...and in the last twelve months", bookBack.getYearDeaths(cause), bookKept.getYearDeaths(cause));
            same("...and since the city began", bookBack.getTotalDeaths(cause), bookKept.getTotalDeaths(cause));
            // MED2: the base's dead it named, band by band, and the fourth risk's excess
            same("...of whom the fourth risk's excess", bookBack.getLastExcessDeaths(cause), bookKept.getLastExcessDeaths(cause));
            for (AgeBand b : AgeBand.values()) same("...and the " + b.getLabel().toLowerCase() + " of the base it named", bookBack.getLastNamed(cause, b), bookKept.getLastNamed(cause, b));
        }
        for (AgeBand b : AgeBand.values()) {
            same("the " + b.getLabel().toLowerCase() + " of the base dead of the rest (MED2)", bookBack.getLastRest(b), bookKept.getLastRest(b));
            same("...and the base itself", bookBack.getLastBase(b), bookKept.getLastBase(b));
        }
        assertTrue("fixture: the causes' book holds the month's dead", bookKept.getLastDeaths() > 0);
        assertTrue("fixture: ...and named some of the base's (MED2)", bookKept.getLastNamed(CausesOfDeath.Cause.HEART, AgeBand.ADULT) > 0);
        same("...the people sick of TB", bookBack.getTbSick(), bookKept.getTbSick());
        // MED5: kidney failure's pool by band, and its last month's flows; a save from before it loads an empty pool, which fills.
        KidneyPool poolKept = full.getKidneyPool(), poolBack = back.getKidneyPool();
        assertTrue("fixture: the city holds kidney failure's pool, and last month some went unserved and some died on dialysis",
                poolKept.getPool() > 0 && poolKept.getLastUnserved() > 0 && poolKept.getLastServedDead() > 0 && poolKept.getLastServed() > 0);
        for (AgeBand b : AgeBand.values()) {
            String band = b.getLabel().toLowerCase();
            same("the " + band + " in kidney failure's pool (MED5)", poolBack.getPool(b), poolKept.getPool(b));
            same("...the " + band + " who entered it last month", poolBack.getLastEntered(b), poolKept.getLastEntered(b));
            same("...the " + band + " it did not serve", poolBack.getLastUnserved(b), poolKept.getLastUnserved(b));
            same("...and the " + band + " who died on dialysis", poolBack.getLastServedDead(b), poolKept.getLastServedDead(b));
        }
        same("...and the share dialysis served", poolBack.getLastServed(), poolKept.getLastServed());
        assertTrue("...the pool's whole state to the bit", java.util.Arrays.equals(poolBack.getState(), poolKept.getState()));
        com.google.gson.JsonObject kidneyless = com.google.gson.JsonParser
                .parseString(Files.readString(full.getGameFiles().saveFile(1))).getAsJsonObject();
        assertTrue("fixture: the save carries the pool by name", kidneyless.remove("kidneyPool") != null);
        GameFiles beforePool = new GameFiles(root.resolve("before-the-pool"), root.resolve("no-legacy"));
        Files.createDirectories(beforePool.saveFile(1).getParent());
        Files.writeString(beforePool.saveFile(1), new com.google.gson.Gson().toJson(kidneyless));
        if (Files.isRegularFile(full.getGameFiles().historyFile(1))) {
            Files.copy(full.getGameFiles().historyFile(1), beforePool.historyFile(1));
        }
        Game poolless = new Game(beforePool);
        poolless.getKidneyPool().restore(poolKept.getState());
        assertTrue("fixture: the city a save from before MED5 loads over holds a pool", poolless.getKidneyPool().getPool() > 0);
        poolless.loadGameSave(1);
        assertTrue("...and the save from before MED5 loads an empty pool (it fills from its people's incidence, KidneyPool.month)",
                java.util.Arrays.stream(poolless.getKidneyPool().getState()).allMatch(v -> v == 0)
                        && poolless.getMonth() == full.getMonth());
        same("the people off sick with the influenza", back.getHealth().getInfluenzaRate(), full.getHealth().getInfluenzaRate());
        double causes = died.getLastDeathsOfAge() + died.getLastKilled() + died.getLastAgedOut()
                + died.getLastCauseDeaths() + full.getSickness().getLastDeaths();
        assertTrue("...which with illness's and the causes' are the month's dead",
                Math.abs(causes - died.getLastDeaths()) <= 1e-9 * Math.max(1, died.getLastDeaths()));

        HouseholdBalance fed = full.getHouseholdBalance(), fedAgain = back.getHouseholdBalance();
        // The controlled shelf and resource-based price shock above cause both distinct hunger measures.
        assertTrue("fixture: the shops handed over less than the households planned",
                fed.getDeliveredShare() > 0 && fed.getDeliveredShare() < 1);
        same("the share the shops handed over", fedAgain.getDeliveredShare(), fed.getDeliveredShare());
        // FS17 (known-reds row 105): this read what the played city happened to be, and on a path where every cell could afford a basket at full
        // shelves in the month read it was 0. The household cell with the least after its fixed bills is left (above) with no savings, no
        // dollars or paper abroad and no credit room before each of the two months, so the plan that month strikes cannot fund a basket
        // (HouseholdBalance.groceryDemandOf(): the baskets it asks for are bounded by its food money), and the second month's top reads that sale.
        assertTrue("fixture: somebody could not afford a basket even at full shelves",
                fed.getHungryAtFullShelves() > 0);
        same("...the hungry even at full shelves", fedAgain.getHungryAtFullShelves(), fed.getHungryAtFullShelves());
        assertTrue("...who are some of the hungry, never more",
                fed.getHungryAtFullShelves() <= fed.getHungryPeople() + 1e-9);

        /*
         * ...AND A SAVE FROM BEFORE THEM STILL LOADS, with those figures at 0
         * as a reloaded page always showed them - the arrays at the lengths a
         * format-29 build wrote. A length neither build wrote is refused whole.
         */
        int tiers = PayTier.values().length;
        int wageHistory = tiers * Migration.DECLINE_MONTHS + tiers + 1;
        double[] migrationNow = drew.toSaveArray();
        assertTrue("fixture: the migration array is longer than the history it opens with",
                migrationNow.length > wageHistory);
        Migration format29 = new Migration();
        format29.restore(java.util.Arrays.copyOf(migrationNow, wageHistory));
        boolean streaks = format29.hasFullHistory() == drew.hasFullHistory();
        for (PayTier tier : PayTier.values()) streaks &= format29.getDecliningStreak(tier) == drew.getDecliningStreak(tier);
        assertTrue("a format-29 migration array loads its wage history", streaks);
        same("...with the month's draw at 0", format29.getLastTarget(), 0);
        same("...and its arrivals at 0", format29.getLastArrivals(), 0);
        Migration unknown = new Migration();
        unknown.restore(java.util.Arrays.copyOf(migrationNow, wageHistory + 1));
        assertTrue("...and a length it does not know is refused whole",
                !unknown.hasFullHistory() && unknown.getLastTarget() == 0);
        /*
         * ...AND ONE FROM BEFORE THE ROOM LOADS ALL ELSE (GW1). GW1 appended
         * lastRoom, the doors last month left free, to the month's scalars; a
         * save written before it has sixteen. It was refused whole, and its
         * wage history, streaks, months recorded and month reset on load
         * without a word. It reads the sixteen and the mixes, the room NaN
         * ("no census", which drawFor() reads as no cap).
         */
        int roomSlot = wageHistory + Migration.LAST_SCALARS - 1;
        assertTrue("fixture: the city's migration saved a room, the doors counted",
                Double.isFinite(drew.getLastRoom()) && drew.getLastRoom() >= 0 && migrationNow[roomSlot] == drew.getLastRoom());
        assertTrue("fixture: ...and months of wage history, and a draw", migrationNow[wageHistory - 1] > 0 && drew.getLastTarget() != 0);
        // A save written before GW1 had neither the room nor (WG2-R) the brake after the licences: two slots fewer.
        int brakeSlot = migrationNow.length - 1;
        double[] beforeRoom = new double[migrationNow.length - 2];
        System.arraycopy(migrationNow, 0, beforeRoom, 0, roomSlot);
        System.arraycopy(migrationNow, roomSlot + 1, beforeRoom, roomSlot, beforeRoom.length - roomSlot);
        Migration format16 = new Migration();
        format16.restore(beforeRoom);
        boolean history16 = format16.hasFullHistory() == drew.hasFullHistory();
        for (PayTier tier : PayTier.values()) history16 &= format16.getDecliningStreak(tier) == drew.getDecliningStreak(tier);
        assertTrue("a migration array from before the room loads its wage history and its streaks", history16);
        same("...and the month's draw", format16.getLastTarget(), drew.getLastTarget());
        assertTrue("...with no room read: NaN, no census", Double.isNaN(format16.getLastRoom()));
        double[] roomless = migrationNow.clone();
        roomless[roomSlot] = -1;
        roomless[brakeSlot] = 1;   // what a save from before the brake reads
        assertTrue("...and every other slot as it was saved, the months recorded and the mixes with them",
                java.util.Arrays.equals(format16.toSaveArray(), roomless));
        /*
         * ...AND ONE FROM BEFORE THE BRAKE LOADS ALL ELSE (WG2-R). WG2-R
         * appended lastBrake after the licences; the array without that last
         * slot reads every figure it has and the brake as 1, unbraked, for
         * its first month.
         */
        double[] beforeBrake = java.util.Arrays.copyOf(migrationNow, brakeSlot);
        Migration format17 = new Migration();
        format17.restore(beforeBrake);
        double[] unbraked = migrationNow.clone();
        unbraked[brakeSlot] = 1;
        assertTrue("a migration array from before the brake (WG2-R) loads all else, the brake read as 1",
                format17.getLastBrake() == 1 && java.util.Arrays.equals(format17.toSaveArray(), unbraked));
        double[] pyramidNow = died.toSaveArray();
        PopulationCohorts olderPyramid = new PopulationCohorts();
        olderPyramid.restore(PopulationCohorts.saveBands(),
                java.util.Arrays.copyOf(pyramidNow, AgeBand.values().length + 3));
        same("a format-29 pyramid loads its people", olderPyramid.total(), died.total());
        same("...and its dead", olderPyramid.getLastDeaths(), died.getLastDeaths());
        same("...with no cause under them", olderPyramid.getLastDeathsOfAge() + olderPyramid.getLastAgedOut()
                + olderPyramid.getLastKilled() + olderPyramid.getLastCauseDeaths(), 0);
        double[] rowsNow = fed.toSaveArray();
        HouseholdBalance olderRows = new HouseholdBalance();
        olderRows.restore(java.util.Arrays.copyOf(rowsNow, Household.ROWS * 8 + 3));
        same("a format-29 row array loads the shelves as full", olderRows.getDeliveredShare(), 1);
        same("...and nobody hungry at full shelves", olderRows.getHungryAtFullShelves(), 0);
        same("...but still its hungry", olderRows.getHungryPeople(), fed.getHungryPeople());

        /*
         * THE MONTH'S TRADE IN UNITS (A1, 0.7.46): what every sector shipped
         * and landed this month, which the railway bills at the top of the
         * next one before the strike clears it. The rows were never saved,
         * so a reloaded railway's first haul read nothing; the save carries
         * the units beside the rows now (Sector, THE MONTH'S TRADE ACROSS A
         * SAVE), and the two getters the railway reads add them.
         */
        double shipped = 0, landed = 0;
        boolean unitsKept = true;
        for (Sector was : full.getSectors().all()) {
            Sector now = back.getSectors().byKey(was.key());
            for (Good good : Good.values()) {
                shipped += was.unitsExported(good);
                landed += was.unitsImported(good);
                unitsKept &= now != null && Double.compare(now.unitsExported(good), was.unitsExported(good)) == 0
                        && Double.compare(now.unitsImported(good), was.unitsImported(good)) == 0;
            }
        }
        assertTrue("fixture: the city shipped goods and landed goods this month", shipped > 0 && landed > 0);
        assertTrue("every sector's units shipped and landed this month cross a save", unitsKept);

        /*
         * ...AND THE MONTH'S BALANCE OF PAYMENTS (0.7.46, A2; the Trade spec's
         * D4): the flows takeMonth() struck, and the treasury's purchases and
         * sales of dollars, saved with the foreign accounts - so the Trade tab
         * of a city just loaded reads the month, and says so.
         */
        ForeignAccounts paid = full.getForeignAccounts(), paidAgain = back.getForeignAccounts();
        assertTrue("fixture: the city sold abroad and bought from abroad this month",
                paid.getExports() > 0 && paid.tradeImports() > 0 && paid.isMonthCounted());
        assertTrue("a freshly loaded city reads the month's balance of payments the live one read",
                Double.compare(paidAgain.getExports(), paid.getExports()) == 0
                        && Double.compare(paidAgain.tradeImports(), paid.tradeImports()) == 0
                        && Double.compare(paidAgain.getForeignInterest(), paid.getForeignInterest()) == 0
                        && Double.compare(paidAgain.getFinancialIn(), paid.getFinancialIn()) == 0
                        && Double.compare(paidAgain.getFinancialOut(), paid.getFinancialOut()) == 0
                        && Double.compare(paidAgain.valuationChange(), paid.valuationChange()) == 0
                        && Double.compare(paidAgain.getBoughtThisMonth(), paid.getBoughtThisMonth()) == 0
                        && Double.compare(paidAgain.getSoldThisMonth(), paid.getSoldThisMonth()) == 0);
        assertTrue("the month is counted after a load of a save that carried it", paidAgain.isMonthCounted());

        /*
         * ...AND THE HOT MONEY'S MONTH (FX8, 2026-10-22): what arrived, what
         * departed and what of it left on doubt, saved at the end of
         * CapitalFlows' array (slots 16 to 18) - the Policy tab reads the
         * doubt's departure the month after, and nothing can rebuild it from
         * the state the month ended in. This city's month has hot money
         * arriving and none departing, so the departure and the doubt's read
         * 0 on both sides; CurrencyRegimeCheck's section 12 causes the
         * departure and the doubt (a pegged city, a doubt struck) and asserts
         * all three to the bit across a save.
         */
        CapitalFlows hotLive = full.getCapitalFlows(), hotBack = back.getCapitalFlows();
        System.out.printf("   the hot money's month in the live city: arrived %,.4fk, departed %,.4fk, on doubt %,.4fk, doubt's lifetime %,.4fk%n",
                hotLive.getArrived(), hotLive.getDeparted(), hotLive.getDoubtDeparted(), hotLive.getDoubtDepartedLifetime());
        // FS17: the stock at half its target before each month drew some in, and a month's arrival is placed on top (above): it is put in, not waited for.
        assertTrue("fixture: hot money arrived in the month the city is saved in (" + String.format("%,.4fk", hotLive.getArrived()) + ")", hotLive.getArrived() > 0);
        assertTrue("a freshly loaded city reads the hot money's month the live one read: arrived, departed, on doubt and the doubt's lifetime, to the bit",
                Double.compare(hotBack.getArrived(), hotLive.getArrived()) == 0
                        && Double.compare(hotBack.getDeparted(), hotLive.getDeparted()) == 0
                        && Double.compare(hotBack.getDoubtDeparted(), hotLive.getDoubtDeparted()) == 0
                        && Double.compare(hotBack.getDoubtDepartedLifetime(), hotLive.getDoubtDepartedLifetime()) == 0);
        // XR4: what ran home in a risk-off rides the array after them (slots 19-23); a calm month reads 0 on both sides, InterestAbroadCheck's section 8 causes a risk-off and asserts them to the bit.
        assertTrue("...and what ran home in a risk-off, the hot money's and the carry's, the month's and since founding, and the months it did, as they were",
                Double.compare(hotBack.getRiskOffDeparted(), hotLive.getRiskOffDeparted()) == 0
                        && Double.compare(hotBack.getRiskOffDepartedLifetime(), hotLive.getRiskOffDepartedLifetime()) == 0
                        && Double.compare(hotBack.getCarryRiskRepaid(), hotLive.getCarryRiskRepaid()) == 0
                        && Double.compare(hotBack.getCarryRiskRepaidLifetime(), hotLive.getCarryRiskRepaidLifetime()) == 0
                        && hotBack.getRiskOffMonths() == hotLive.getRiskOffMonths()
                        && java.util.Arrays.equals(hotBack.toSaveArray(), hotLive.toSaveArray()));

        /*
         * ...AND EACH CELL'S INCOME AFTER ITS FIXED BILLS (A4, 0.7.46): struck
         * by the month from that month's disposable income, rent and fees, and
         * read between presses by the food assistance's means test. A reload
         * struck it again from the moment of loading, which is not the month's.
         */
        int cellsStruck = 0, cellsKept = 0, outgoingsKept = 0;
        for (Household c : full.getHouseholdBalance().cells()) {
            if (c.households() < .5) continue;
            cellsStruck++;
            Household again = back.getHouseholdBalance().cellByKey(c.key());
            if (again != null && Double.compare(again.afterFixed(), c.afterFixed()) == 0) cellsKept++;
            // ASH4: and its month's outgoings, which its cushion keeps three months of (outgoingsChecks()).
            if (again != null && Double.compare(again.everyday, c.everyday) == 0
                    && Double.compare(HouseholdBalance.cushion(again), HouseholdBalance.cushion(c)) == 0) outgoingsKept++;
        }
        assertTrue("fixture: the city's households had incomes after their fixed bills", cellsStruck > 0);
        assertTrue("each cell's income after its fixed bills crosses a save (" + cellsStruck + " cells)",
                cellsKept == cellsStruck);
        assertTrue("...and its month's outgoings and its cushion, to the bit (ASH4)", outgoingsKept == cellsStruck);

        /* ============ 13b. a bond in the saved history (HD1, 2026-10-29) ============

           businessDebt is the loans and mortgages only; the face of every
           business bond outstanding had no series, so the fade of the bonds
           could not be charted. The city above owes bonds (the section on its
           businesses' bonds asserts it), so its history is the fixture: the
           series reads the market's face at the month's end, it crosses a
           save point by point, and a redenomination scales it as it scales
           the debt beside it.
           ================================================================= */
        System.out.println("\n--- a bond in the saved history ---");

        double[] bondsKept = full.getHistorySave().aligned("businessBonds");
        double faceNow = full.getBondMarket().totalFace();
        assertTrue("fixture: the city's businesses owe bonds, and the series has its months",
                faceNow > 0 && bondsKept.length > 0 && !Double.isNaN(bondsKept[bondsKept.length - 1]));
        assertTrue("the series' last point is the face outstanding, to the cent of a thousand",
                Math.abs(bondsKept[bondsKept.length - 1] - faceNow) <= .005 + 1e-9);
        assertTrue("...and it is above zero, one point per month of the axis",
                bondsKept[bondsKept.length - 1] > 0 && bondsKept.length == full.getHistorySave().months());
        double[] bondsBack = back.getHistorySave().aligned("businessBonds");
        assertTrue("fixture: the reloaded history has the points to compare", bondsBack.length == bondsKept.length);
        assertTrue("a reloaded city's history reads the same points, month by month",
                java.util.Arrays.equals(bondsBack, bondsKept));
        Game reformed = new Game(full.getGameFiles());
        reformed.loadGameSave(1);
        double[] bondsBefore = reformed.getHistorySave().aligned("businessBonds");
        double[] debtBefore = reformed.getHistorySave().aligned("businessDebt");
        assertTrue("fixture: the city owes loans and mortgages too, to be scaled beside the bonds",
                debtBefore[debtBefore.length - 1] > 0);
        reformed.getHistorySave().redenominate(.01);
        double[] bondsAfter = reformed.getHistorySave().aligned("businessBonds");
        double[] debtAfter = reformed.getHistorySave().aligned("businessDebt");
        boolean bondsScaled = bondsAfter.length == bondsBefore.length, debtScaled = debtAfter.length == debtBefore.length;
        for (int i = 0; bondsScaled && i < bondsBefore.length; i++) bondsScaled &= Math.abs(bondsAfter[i] - bondsBefore[i] * .01) < 1e-9;
        for (int i = 0; debtScaled && i < debtBefore.length; i++) debtScaled &= Math.abs(debtAfter[i] - debtBefore[i] * .01) < 1e-9;
        assertTrue("a hundred-for-one reform scales the bonds' series, every month, as it scales the debt beside it",
                bondsScaled && debtScaled);

        /* ============ 14. a reloaded city PLAYS ON as the one it was saved from ============ */
        System.out.println("\n--- and a reloaded city plays on as the one it was saved from ---");

        /*
         * EVERY SECTION ABOVE COMPARES THE LOADED STATE, AND THAT IS NOT THE
         * SAME QUESTION (0.7.12, round 2). A field the next month reads and
         * no screen shows passes every one of them and still parts the two
         * cities a month on. Two did, found by playing a reload beside the
         * city it came from:
         *
         *   - the baskets the households asked the shops for, which
         *     Retail.getHouseholdShare() divides the month's sales by and the
         *     next month's hunger reads. Unsaved, the share came back as one:
         *     nobody hungry, the sick rate a third lower, every sector's
         *     operating rate a tenth higher for the first month after a load.
         *   - the price index's settling count, which rode in its based flag.
         *     A city saved in its first two years started counting again and
         *     based its index two years after the city it was saved from.
         *
         * So the fixture causes both - shops that cannot serve the queue, and
         * a save taken before the index is based - and the two cities play
         * six months each. Built with buildStack(), which tells the land
         * office, because a city stacked with addStack() stands on ground the
         * ledger never allocated. AW2 tests that discrepancy separately below.
         */
        Game early = new Game(new GameFiles(root.resolve("early"), root.resolve("no-legacy")));
        early.run();
        // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, diagnostic - see the batch notes; OP1): the price index bases on the 24th month with a
        // household's rent and groceries in it, and the fixture runs it 26 months; until OP1 on history's dates the city had no taxes or wage
        // floor to 1916-1918. Every lever is open from the founding since OP1, and the defaults are put back before a month.
        early.getEconomyManager().getTaxPolicy().reset();
        early.setCashForTest(Founding.WEALTHY_CASH);
        /*
         * TWO SHOPS, AND THE SHOPS' PLANNER HELD (0.7.43). Twelve stood here,
         * and at a head count capped by coverage they could not serve the
         * queue; with groceries sold as baskets wanted at a price, twelve
         * hand over everything this town eats, and two are answered by the
         * planner inside a year (it builds against what its shops can hand
         * over, Retail.plan()). Two shops and no more, in the city and in
         * its reload alike - the hold is the harness's, not the save's.
         */
        early.getBusinessInvestment().holdSector(Sectors.RETAIL);
        early.buildStack(template(early, "House"), 300, true);
        early.buildStack(template(early, "Convenience Store"), 2, true);
        early.buildStack(template(early, "Bakery"), 3, true);
        early.buildStack(template(early, "Construction Depot"), 3, true);
        early.buildStack(template(early, "Coal Power Plant"), 2, true);
        early.buildStack(template(early, "Water Treatment Plant"), 1, true);
        early.simulateMonths(PriceIndex.SETTLING_MONTHS - 4);
        // FS17: the save was taken at month SETTLING_MONTHS - 4 and the index was READ as based six months on, as an Observation, on the
        // assumption that every one of those months had rent and groceries in it - which the played town decides (a month without both does
        // not count towards the settling, PriceIndex.monthsUntilRate()). The save is taken now where the index itself says it is
        // `monthsToBasing` shopping months short of its basing, so the basing falls inside the six months by the constant's count; a town that
        // takes more than SETTLING_MONTHS more months to get there fails as the fixture.
        final int monthsToBasing = 4;
        for (int more = 0; more < PriceIndex.SETTLING_MONTHS
                && early.getPriceIndex().monthsUntilRate() > PriceIndex.WINDOW + monthsToBasing; more++) {
            early.simulateMonths(1);
        }
        assertTrue("fixture: the price index is four shopping months short of its basing when the city is saved",
                early.getPriceIndex().monthsUntilRate() == PriceIndex.WINDOW + monthsToBasing);

        assertTrue("fixture: the shops handed over less than the households asked for",
                early.getSectors().retail().getHouseholdShare() < 1);
        assertTrue("fixture: the price index has not been based yet",
                !early.getPriceIndex().isBased());
        assertTrue("saved a city in its first two years", early.saveGame(2, "early").ok);

        Game replay = new Game(early.getGameFiles());
        replay.loadGameSave(2);
        replay.getBusinessInvestment().holdSector(Sectors.RETAIL);
        same("the share the shops handed over came back",
                replay.getSectors().retail().getHouseholdShare(),
                early.getSectors().retail().getHouseholdShare());

        early.simulateMonths(6);
        replay.simulateMonths(6);
        assertTrue("fixture: the index was based in those six months, in the city saved", early.getPriceIndex().isBased());
        assertTrue("...and in its reload", replay.getPriceIndex().isBased());
        same("six months on: the price index", replay.getPriceIndex().getIndex(),
                early.getPriceIndex().getIndex());
        same("...the sick rate", replay.getHealth().getSickRate(), early.getHealth().getSickRate());
        same("...the treasury", replay.getCash(), early.getCash());
        same("...the households' savings", replay.getHouseholdBalance().totalSavings(),
                early.getHouseholdBalance().totalSavings());
        same("...the bank's equity", replay.getBank().equity(), early.getBank().equity());
        for (String k : Sectors.KEYS) {
            same("  " + k + ": its till", replay.getEconomyManager().getSectorCash(k),
                    early.getEconomyManager().getSectorCash(k));
        }

        /*
         * ...AND A CITY WHOSE RAILWAY HAULS (A1, 0.7.46). The railway bills
         * the month a save was taken in at the top of the next one, from the
         * units every sector shipped and landed; the rows they were read from
         * were not saved, so the first month back billed almost nothing,
         * repriced on it, and the reload parted from the city it came from
         * in its people and its prices. A steel town with its own track - the
         * railway's planner held, as RailCheck holds it, so what hauls is the
         * track laid here - played until the trains run, saved, and both
         * pressed once.
         */
        Game hauls = new Game(new GameFiles(root.resolve("railway"), root.resolve("no-legacy")));
        hauls.run();
        hauls.setCashForTest(Founding.WEALTHY_CASH);
        hauls.getBusinessInvestment().holdSector(Sectors.FREIGHT);
        hauls.getLandManager().setOwnedSqFt(hauls.getLandManager().getOwnedSqFt() + 400_000_000L);
        for (String[] order : new String[][] {
                {"House", "900"}, {"Convenience Store", "20"}, {"Small Grocery Store", "6"},
                {"Paved Road", "60"}, {"Coal Power Plant", "1"}, {"Water Treatment Plant", "1"},
                {"Construction Depot", "4"}, {LongPlaytest.nameOf(hauls, HeavyIndustry.ARC_FURNACE), "30"} }) {
            hauls.buildStack(template(hauls, order[0]), Integer.parseInt(order[1]), true);
        }
        /*
         * ...AND THE MILLS HELD WITH THE RAILWAY (0.7.120, batch I3): at
         * steel's world price a furnace shipping its steel loses money and
         * Iron & Steel's planner sheds it, so the town's freight would go
         * with its furnaces. A hold is the fixture's lever, not the city's:
         * a save does not carry it, and each twin loaded below is held the
         * same, or the twin's planners would decide what the original's were
         * kept from deciding.
         */
        hauls.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
        // ...and a spur and a depot, paid for: the town above leaves the treasury short of
        // them, and an order refused for funding would leave a city with no track.
        // They carry its steel and its groceries both - the depot is a station, and since FR7
        // goods ride a station only; two spurs, as this laid before, rail the steel and no
        // groceries - so a first haul that read nothing would move the groceries' freight,
        // and the shelves with it.
        BuildingsTemplate spur = template(hauls, "Rail Spur"), railDepot = template(hauls, "Rail Depot");
        hauls.setCashForTest(hauls.getCash() + spur.getCashCost() + railDepot.getCashCost());
        assertTrue("fixture: the town laid a spur and a depot of its own",
                hauls.buildStack(spur, 1, true) == Game.BuildResult.SUCCESS
                        && hauls.buildStack(railDepot, 1, true) == Game.BuildResult.SUCCESS
                        && hauls.getBuildingManager().countByName("Rail Spur") == 1
                        && hauls.getBuildingManager().countByName("Rail Depot") == 1);
        // ...played until the trains run AND the price index is based: an index
        // still settling reads 1 whatever the shelves did, and could not part.
        for (int m = 0; m < 120 && (hauls.getSectors().freight().getHauledTonnes() <= 0
                || !hauls.getPriceIndex().isBased()); m++) hauls.simulateMonths(1);
        hauls.simulateMonths(1);
        assertTrue("fixture: the railway hauled in the month the city was saved",
                hauls.getSectors().freight().getHauledTonnes() > 0 && hauls.getSectors().freight().getHaulageBilled() > 0);
        assertTrue("fixture: ...its groceries among the freight, and its price index based",
                hauls.getSectors().freight().getCarried()[Traffic.GOODS.ordinal()] > 0 && hauls.getPriceIndex().isBased());
        assertTrue("saved a city whose railway hauls", hauls.saveGame(1, "railway").ok);
        Game twin = new Game(hauls.getGameFiles());
        twin.loadGameSave(1);
        twin.getBusinessInvestment().holdSector(Sectors.FREIGHT);
        twin.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
        /*
         * ...AND THE SAME SAVE AS A BUILD FROM BEFORE THE UNITS WROTE IT
         * (0.7.63, batch L): no sector carries them, only the ledger's money
         * split home and abroad. The first haul of such a save read nothing -
         * city2400 (0.7.38) hauled 2,515 t the month after its load against
         * 153,161 the month it was saved in - and the load now derives the
         * units from the money (Sector.deriveCarriedTrade()). Held to the
         * city that never reloaded within MoneyAudit.tolerance(), not to the
         * bit: each good's units are one division of its money by its price,
         * which rounds. The history goes with it, as a player's would.
         */
        com.google.gson.JsonObject unitless = com.google.gson.JsonParser
                .parseString(Files.readString(hauls.getGameFiles().saveFile(1))).getAsJsonObject();
        int unitMaps = 0;
        for (com.google.gson.JsonElement e : unitless.getAsJsonArray("sectors")) {
            if (e.getAsJsonObject().remove("exported") != null) unitMaps++;
            if (e.getAsJsonObject().remove("imported") != null) unitMaps++;
        }
        assertTrue("fixture: every sector's save carried the month's units, and the copy carries none, as before 0.7.46",
                unitMaps == 2 * Sectors.KEYS.length);
        Files.writeString(hauls.getGameFiles().saveFile(4), new com.google.gson.Gson().toJson(unitless));
        Files.copy(hauls.getGameFiles().historyFile(1), hauls.getGameFiles().historyFile(4));
        Game unitlessTwin = new Game(hauls.getGameFiles());
        unitlessTwin.loadGameSave(4);
        unitlessTwin.getBusinessInvestment().holdSector(Sectors.FREIGHT);
        unitlessTwin.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
        hauls.simulateMonths(1);
        twin.simulateMonths(1);
        unitlessTwin.simulateMonths(1);
        // To the bit, not to SaveFileCheck's usual 1e-9: a twin's month is the same arithmetic.
        boolean twinSame = twin.getPopulationManager().getPopulation() == hauls.getPopulationManager().getPopulation()
                && Double.compare(twin.getMigration().getLastArrivals(), hauls.getMigration().getLastArrivals()) == 0
                && Double.compare(twin.getPriceIndex().getIndex(), hauls.getPriceIndex().getIndex()) == 0;
        assertTrue("a reloaded city's first month is its unsaved twin's: population, arrivals and the price index", twinSame);
        if (!twinSame) System.out.printf("     population %d against %d, arrivals %s against %s, index %s against %s%n",
                twin.getPopulationManager().getPopulation(), hauls.getPopulationManager().getPopulation(),
                twin.getMigration().getLastArrivals(), hauls.getMigration().getLastArrivals(),
                twin.getPriceIndex().getIndex(), hauls.getPriceIndex().getIndex());
        ham.citybuildersim.sectors.Freight liveRail = hauls.getSectors().freight(), unitlessRail = unitlessTwin.getSectors().freight();
        System.out.printf("   the first haul from a save without its units: %,.6f t, %,.6fk billed; the live city's %,.6f t, %,.6fk%n",
                unitlessRail.getTradeTonnes(), unitlessRail.getHaulageBilled(), liveRail.getTradeTonnes(), liveRail.getHaulageBilled());
        assertTrue("...and from its save without the month's units, the first haul is the month's: its tonnes and its bill",
                liveRail.getTradeTonnes() > 0
                        && Math.abs(unitlessRail.getTradeTonnes() - liveRail.getTradeTonnes())
                                <= MoneyAudit.tolerance(liveRail.getTradeTonnes())
                        && Math.abs(unitlessRail.getHaulageBilled() - liveRail.getHaulageBilled())
                                <= MoneyAudit.tolerance(liveRail.getHaulageBilled()));
        double[] livePools = MoneyAudit.pools(hauls), unitlessPools = MoneyAudit.pools(unitlessTwin);
        boolean poolsNear = unitlessTwin.getPopulationManager().getPopulation() == hauls.getPopulationManager().getPopulation();
        for (int p = 0; p < livePools.length; p++) {
            poolsNear &= Math.abs(unitlessPools[p] - livePools[p]) <= MoneyAudit.tolerance(livePools[p]);
        }
        assertTrue("...a month on, every pool the money audit reads, and the people", poolsNear);

        /*
         * ...AND A TOWN SHORT OF POWER WHOSE STUDENTS FINISH (0.7.63, batch L).
         * Two figures only the month sets parted a reload from the city it
         * came from, found by playing three saved cities a month past a reload
         * beside the city that never reloaded (city2400's treasury 0.23 units
         * adrift, Jerus's 7,447):
         *
         *   - the ratios every sector's month was run at. The month is struck
         *     at the top of the next, its power and water bills on the
         *     sector's own ratio, and the load set every sector's from the
         *     services, which have struck next month's by then - so a city
         *     short of power billed its saved month at the next month's ratio
         *     (SectorState.energyRatio).
         *   - the students who finished a course and wait for the next census
         *     to carry their loans to the working families
         *     (HouseholdBalance.setGraduates()). Unsaved, the first census back
         *     carried none, and the families repaid that much less.
         *
         * So the fixture causes both - no power plant and twenty-four foundries, so
         * the grid's ratio moves as the town fills, and a community college
         * whose first students have finished - and either alone parts the twin
         * (measured with the other copied across). Held to the bit: a twin's
         * month is the same arithmetic as the month it was saved from.
         */
        Game college = new Game(new GameFiles(root.resolve("college"), root.resolve("no-legacy")));
        college.run();
        // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): the students' loans are what this section carries across a save, and until OP1 the
        // treasury made none before student aid opened (1939). Since OP1 every lever is open from the founding, and the defaults are put back
        // before a month has run.
        college.getEconomyManager().getTaxPolicy().reset();
        college.setCashForTest(Founding.WEALTHY_CASH);
        college.getLandManager().setOwnedSqFt(college.getLandManager().getOwnedSqFt() + 100_000_000L);
        for (String[] order : new String[][] {
                {"House", "600"}, {"Convenience Store", "8"}, {"Bakery", "3"}, {"Construction Depot", "3"},
                {"Water Treatment Plant", "1"}, {"Community College", "1"},
                // MA2: twenty-four, not twelve: at the held world prices the town grows to 3.1-3.4 thousand, not main's 4.8-6.9, and twelve
                // furnaces never outran its grid in 125 months; twenty-four do from m27 in both arms.
                {LongPlaytest.nameOf(college, HeavyIndustry.ARC_FURNACE), "24"} }) {
            college.buildStack(template(college, order[0]), Integer.parseInt(order[1]), true);
        }
        // ...its furnaces held for their draw (0.7.120): at steel's world price Iron & Steel would shed them, and the town its shortage.
        college.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
        Sector grocers = college.getSectors().retail();
        for (int m = 0; m < 120 && !(college.getHouseholdBalance().getGraduating() > 0
                && grocers.getEnergyRatio() < 1 && grocers.getEnergyRatio() != college.getEnergyRatio()); m++) {
            college.simulateMonths(1);
        }
        assertTrue("fixture: the college town is short of power, and its services have struck next month's ratio over the one its month ran at",
                grocers.getEnergyRatio() < 1 && grocers.getEnergyRatio() != college.getEnergyRatio());
        assertTrue("fixture: ...and students who finished a course wait for the next census to carry what they borrowed",
                college.getHouseholdBalance().getGraduating() > 0 && college.getHouseholdBalance().totalStudentDebt() > 0);
        assertTrue("saved the college town", college.saveGame(3, "college").ok);
        Game collegeTwin = new Game(college.getGameFiles());
        collegeTwin.loadGameSave(3);
        collegeTwin.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);   // the fixture's hold, which a save does not carry
        assertTrue("the reload holds the month's power ratio and the graduates waiting",
                Double.compare(collegeTwin.getSectors().retail().getEnergyRatio(), grocers.getEnergyRatio()) == 0
                        && Double.compare(collegeTwin.getHouseholdBalance().getGraduating(),
                                college.getHouseholdBalance().getGraduating()) == 0);
        // ...and the month's flows waiting for the next census (HS1), which only the month sets: unsaved, the first census back carried
        // nobody's money with them and the pool reshuffled the retirees', the dead's and the leavers' instead.
        double[] flowsLive = college.getHouseholdBalance().flowsToSave();
        boolean anyFlow = false;
        for (double share : flowsLive) anyFlow |= share > 0;
        assertTrue("fixture: the town's month struck flows for the next census to carry (HS1)", anyFlow);
        assertTrue("...and the reload holds them, slot by slot",
                java.util.Arrays.equals(collegeTwin.getHouseholdBalance().flowsToSave(), flowsLive));
        college.simulateMonths(1);
        collegeTwin.simulateMonths(1);
        double[] collegePools = MoneyAudit.pools(college), twinPools = MoneyAudit.pools(collegeTwin);
        boolean poolsSame = collegeTwin.getPopulationManager().getPopulation() == college.getPopulationManager().getPopulation();
        for (int p = 0; p < collegePools.length; p++) {
            if (Double.compare(twinPools[p], collegePools[p]) != 0) {
                poolsSame = false;
                System.out.printf("     %s: %.9f against %.9f%n", MoneyAudit.POOL_NAMES[p], twinPools[p], collegePools[p]);
            }
        }
        assertTrue("a month on, its twin is the town that never reloaded: every pool the money audit reads, and the people, to the bit",
                poolsSame);
        same("...the student loans repaid", collegeTwin.getStudentLoansRepaid(), college.getStudentLoansRepaid());
        same("...the households' savings, which the flows carried at the census (HS1)",
                collegeTwin.getHouseholdBalance().totalSavings(), college.getHouseholdBalance().totalSavings());

        /*
         * ...AND A CITY WITH BUSES (0.7.49, D1). The month's transit bill is
         * struck at 6d, at the month's fill, and the treasury pays it at the
         * month's end; the rebuild struck it again at the fill the month
         * ENDED on, so a reload could report a different bill for the month
         * it was saved in. A town with two Bus Networks, played until its
         * buses carry people and their staff draw wages, saved and loaded;
         * and the same save without the key, which derives it as before.
         *
         * ...AND THE COMMUTE (D4): the share of the workers with no car of
         * their own and a journey's fuel, as 6d struck them, so a reload
         * carries the riders, the fuel price and the drivers' fuel bill the
         * month did - the town played on until its households own cars and
         * drive them.
         */
        Game buses = new Game(new GameFiles(root.resolve("buses"), root.resolve("no-legacy")));
        buses.run();
        buses.setCashForTest(Founding.WEALTHY_CASH);
        buses.getLandManager().setOwnedSqFt(buses.getLandManager().getOwnedSqFt() + 100_000_000L);
        for (String[] order : new String[][] {
                {"House", "600"}, {"Convenience Store", "8"}, {"Bakery", "3"}, {"Construction Depot", "3"},
                {"Coal Power Plant", "2"}, {"Water Treatment Plant", "1"}, {"Bus Network", "2"} }) {
            buses.buildStack(template(buses, order[0]), Integer.parseInt(order[1]), true);
        }
        for (int m = 0; m < 120 && !(buses.getInfrastructureManager().getTransitRiders() > 0
                && buses.getEconomyManager().getTransitBill() > 0 && buses.getMotoring().getFuelBill() > 0); m++) {
            buses.simulateMonths(1);
        }
        buses.simulateMonths(1);
        assertTrue("fixture: the buses carried people and their staff drew wages",
                buses.getInfrastructureManager().getTransitRiders() > 0 && buses.getEconomyManager().getTransitBill() > 0);
        assertTrue("fixture: ...and its households own cars, and their drivers burn fuel",
                buses.getInfrastructureManager().getCaptiveShare() < 1 && buses.getMotoring().getFuelBill() > 0);
        assertTrue("saved a city with buses", buses.saveGame(1, "buses").ok);
        Game rode = new Game(buses.getGameFiles());
        rode.loadGameSave(1);
        System.out.printf("   the bus town's bill: $%,.4fk saved, $%,.4fk reloaded%n",
                buses.getEconomyManager().getTransitBill(), rode.getEconomyManager().getTransitBill());
        assertTrue("a reloaded city has the month's transit bill",
                Double.compare(rode.getEconomyManager().getTransitBill(), buses.getEconomyManager().getTransitBill()) == 0);
        InfrastructureManager rodeRoads = rode.getInfrastructureManager(), busRoads = buses.getInfrastructureManager();
        System.out.printf("   riders %,.4f saved, %,.4f reloaded; fuel $%.6fk a journey, $%.6fk; the drivers' fuel $%,.4fk, $%,.4fk%n",
                busRoads.getTransitRiders(), rodeRoads.getTransitRiders(), busRoads.getFuelPerJourney(),
                rodeRoads.getFuelPerJourney(), buses.getMotoring().getFuelBill(), rode.getMotoring().getFuelBill());
        assertTrue("a reloaded city has the same riders, fuel price and bill",
                Double.compare(rodeRoads.getTransitRiders(), busRoads.getTransitRiders()) == 0
                        && Double.compare(rodeRoads.getCaptiveShare(), busRoads.getCaptiveShare()) == 0
                        && Double.compare(rodeRoads.getFuelPerJourney(), busRoads.getFuelPerJourney()) == 0
                        && Double.compare(rode.getMotoring().getFuelBill(), buses.getMotoring().getFuelBill()) == 0
                        && Double.compare(rode.getEconomyManager().getTransitBill(), buses.getEconomyManager().getTransitBill()) == 0);
        com.google.gson.JsonObject unbilled = com.google.gson.JsonParser
                .parseString(Files.readString(buses.getGameFiles().saveFile(1))).getAsJsonObject();
        assertTrue("fixture: the save carries the bill and the commute by name",
                unbilled.has("transitBill") && unbilled.has("captiveShare") && unbilled.has("fuelPerJourney")
                        && unbilled.has("appliedFare") && unbilled.has("transitFares")
                        && unbilled.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT);
        unbilled.remove("transitBill");
        unbilled.remove("captiveShare");
        unbilled.remove("fuelPerJourney");
        GameFiles unbilledFiles = GameFiles.scratch("savefile-unbilled-buses");
        Files.createDirectories(unbilledFiles.savesDirectory());
        Files.writeString(unbilledFiles.saveFile(10), new com.google.gson.Gson().toJson(unbilled));
        Game derived = new Game(unbilledFiles);
        derived.loadGameSave(10);
        same("...and a current save without the 0.7.49 bill derives it, as the load always did",
                derived.getEconomyManager().getTransitBill(),
                derived.getBuildingManager().getCategoryPayroll(BuildingType.INFRASTRUCTURE,
                        derived.getPopulationManager().getWagesPerType(), derived.getPopulationManager().getJobFillRate())
                        + derived.getBuildingManager().getUpkeepByCategory(BuildingType.INFRASTRUCTURE));
        assertTrue("the current-format fixture reloaded with its recorded paying riders",
                derived.getLoadFailure() == null && derived.getMonth() == buses.getMonth()
                        && derived.getInfrastructureManager().getTransitRiders() > 0
                        && buses.getEconomyManager().getTransitFares() > 0);
        same("the missing bill and commute fields leave the recorded receipts intact",
                derived.getEconomyManager().getTransitFares(), buses.getEconomyManager().getTransitFares());

        monthlyPolicyCrossesASave(buses, college);

        /* ============ a recording's switch and id cross a save (TR1, 2026-10-31) ============ */
        System.out.println("\n--- and a recording's switch and id cross a save ---");

        /*
         * "Record this city" is kept in the save: the switch and the recording's id (DataSave.setRecording, read by the
         * load). Additive, no format bump: a save without the keys reads back with recording off (Gson leaves the
         * fields alone). The fixture plays a city three months with it on, so the keys are written by a city that
         * recorded and not set by hand, and takes the keys out of a copy of its save to read the older shape.
         */
        Game recorded = new Game(new GameFiles(root.resolve("recorded"), root.resolve("no-legacy")));
        recorded.run();
        recorded.buildStack(template(recorded, "House"), 20, true);
        recorded.setRecording(true);
        String recordedId = recorded.getRecordingId();
        recorded.simulateMonths(3);
        assertTrue("fixture: the played city is recording, with an id, and its three months are kept",
                recorded.isRecording() && recordedId != null && Recording.at(recorded.recordingFolder()).months().length == 3);
        assertTrue("saved with recording on", recorded.saveGame(4, "recorded").ok);
        Game recordedBack = new Game(recorded.getGameFiles());
        recordedBack.loadGameSave(4);
        assertTrue("the switch and the id cross a save: both back",
                recordedBack.isRecording() && recordedId.equals(recordedBack.getRecordingId()));
        com.google.gson.JsonObject withoutKeys = com.google.gson.JsonParser.parseString(
                Files.readString(recorded.getGameFiles().saveFile(4))).getAsJsonObject();
        assertTrue("fixture: the save holds the two keys", withoutKeys.has("recording") && withoutKeys.has("recordingId"));
        withoutKeys.remove("recording");
        withoutKeys.remove("recordingId");
        Files.writeString(recorded.getGameFiles().saveFile(5), withoutKeys.toString());
        // The map and the history beside it, where the city has them (a city of House stacks has no map).
        for (java.util.function.IntFunction<Path> file : java.util.List.<java.util.function.IntFunction<Path>>of(
                recorded.getGameFiles()::mapFile, recorded.getGameFiles()::historyFile)) {
            if (Files.isRegularFile(file.apply(4))) Files.copy(file.apply(4), file.apply(5));
        }
        Game recordedOff = new Game(recorded.getGameFiles());
        recordedOff.loadGameSave(5);
        assertTrue("a save written without the keys reads back off: no switch, no id",
                recordedOff.getLoadFailure() == null && !recordedOff.isRecording() && recordedOff.getRecordingId() == null);

        /* ============ the city's fund, its rescue setting and the bank's preferred (0.7.14) ============ */
        System.out.println("\n--- and the city's fund, its rescue setting and the bank's preferred ---");

        /*
         * Everything new is saved by name: the fund's cash and its hand's
         * orders, the dial, the rescue setting, a pending offer and its
         * clocks, the preferred with its arrears, anniversary and warrants,
         * and the city's shares on the register (FundCheck section 11 plays
         * a fund that has traded through a save). The fixture sets every
         * one away from what a city founds with, so the round trip can fail.
         */
        Game fundCity = back;
        Bank fb = fundCity.getBank();
        assertTrue("fixture: the city has a bank to ask it for preferred", fb.getBranches() > 0);
        // ...AND OPEN (CU2, 2026-11-16): on the chained world prices this city's bank stands failed at the save (in resolution, equity
        // -3,420 against a minimum of 3,507), and a failed bank asks nobody for preferred (Bank.wantsPreferred()). The city resolves it as the
        // Bank tab's button does, the model's own call, as the WG2 note above does, so the fixture puts an open bank under its minimum.
        if (fundCity.canResolveBank()) fundCity.resolveBank();
        assertTrue("fixture: the bank is open, not in resolution, before it is put under its minimum", !fb.isInsolvent());
        fundCity.setFundDial(1.5);
        fundCity.setRescueMode(TreasuryFund.RescueMode.AUTOMATIC);
        fundCity.setCashForTest(fundCity.getCash() + 50_000 * PriceLevel.FACTOR);
        fundCity.fundPayIn(20_000 * PriceLevel.FACTOR);
        fb.setCash(fb.getCash() - (fb.equity() - .9 * fb.minimumEquity()));
        fundCity.getFund().noteOffered(fundCity.getMonth());
        assertTrue("fixture: the bank is under its minimum and its offer waits",
                fb.wantsPreferred() && fundCity.isPreferredOfferPending());
        assertTrue("saved it with the offer waiting", fundCity.saveGame(3, "offer").ok);
        Game waiting = new Game(fundCity.getGameFiles());
        waiting.loadGameSave(3);
        assertTrue("a pending offer survives a save, with the month it was made",
                waiting.isPreferredOfferPending()
                        && waiting.getFund().getOfferMonth() == fundCity.getFund().getOfferMonth());
        same("...asking for the same", waiting.preferredOfferSize(), fundCity.preferredOfferSize());

        assertTrue("fixture: the city bought the preferred", fundCity.acceptPreferredOffer());
        // ...and a share on the book from the world, so a lot has a value at the step to keep (0.7.39,
        // FundLedger) - of the first company in the register's order whose share the world sells and the
        // fund's rule buys (since 0.7.120: Iron & Steel, the first the world holds, can have no share abroad
        // to sell - its holders' emigrants' - nor room under the rule's cap) and for which somebody stands
        // bid at what the withdrawal below will ask of it, fair value less the rule's premium
        // (TreasuryFund.RULE_PREMIUM, Exchange.postFund()): a fund made to sell to pay needs a buyer for the
        // share it sells.
        int shareCo = -1;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            if (c == Equity.BANK || !(fundCity.getEquity().getForeignShares(c) > 1) || !(fundCity.getExchange().fair(c) > 0)) continue;
            Exchange ex = fundCity.getExchange();
            // EM1: no book was found with a bid standing at the desk's bid under the new value (a share is a business's earnings capitalised, and the
            // desk's capacity moved with it), so the fixture stands one: the world's, at what the withdrawal below will ask, for the share it holds.
            double bidAt = ex.fair(c) * (1 - TreasuryFund.RULE_PREMIUM);
            if (!(ex.bookOf(c).bestBid() >= bidAt)) ex.tradeForCheck(c, Exchange.WORLD, OrderBook.Side.BUY, bidAt, 1);
            if (!(ex.bookOf(c).bestBid() >= bidAt)) continue;
            double p = ex.price(c), q = Math.min(1, fundCity.getFund().getCash() / Math.max(1e-9, 2 * p));
            ex.bookOf(c).withdrawAll();
            ex.tradeForCheck(c, Exchange.WORLD, OrderBook.Side.SELL, p, q);
            if (!ex.tradeForCheck(c, Exchange.FUND, OrderBook.Side.BUY, p, q).isEmpty()) { shareCo = c; break; }
            ex.bookOf(c).withdrawAll();
        }
        assertTrue("fixture: the fund holds a share of a company the world sells and somebody stands bid for", shareCo >= 0);
        fundCity.fundBuyShares(0, 1_000 * PriceLevel.FACTOR);
        // FL1: the desk carries its inventory at the last step's mark, and a share traded between steps moves the quote, not what the bank
        // carries (this fixture's trades above do it on some paths: 28.21 on FL1's). Where they did not, the bank is made to carry one more than
        // the quote, so the save must keep what it carries - the load re-marked it from the quote and read another equity.
        double quoted = fundCity.getExchange().markToMarket(fundCity.getEquity());
        if (fb.getSecurities() == quoted) fb.restoreSecurities(quoted + 1);
        assertTrue("fixture: the desk carries its inventory at other than today's quote, as after a share traded since the step",
                fb.getSecurities() != fundCity.getExchange().markToMarket(fundCity.getEquity()));
        assertTrue("saved it with the preferred bought and an order waiting", fundCity.saveGame(4, "preferred").ok);
        Game bought = new Game(fundCity.getGameFiles());
        bought.loadGameSave(4);
        assertTrue("the dial and the rescue setting survive a save",
                bought.getFundDial() == 1.5 && bought.getRescueMode() == TreasuryFund.RescueMode.AUTOMATIC);
        same("...the fund's cash", bought.getFund().getCash(), fundCity.getFund().getCash());
        same("...what the hand paid in", bought.getFund().getHandPaidIn(), fundCity.getFund().getHandPaidIn());
        assertTrue("...the hand's order, waiting for the step", bought.getFund().getHandOrders().size() == 1
                && bought.getFund().getHandOrders().get(0).amount() == fundCity.getFund().getHandOrders().get(0).amount());
        assertTrue("...the answer and its month", !bought.isPreferredOfferPending()
                && bought.getFund().getAcceptedMonth() == fundCity.getFund().getAcceptedMonth()
                && bought.getFund().getOffersAccepted() == fundCity.getFund().getOffersAccepted());
        same("...the preferred outstanding", bought.getBank().preferredOutstanding(), fb.preferredOutstanding());
        same("...its arrears", bought.getBank().getPreferredArrears(), fb.getPreferredArrears());
        // ...a city that did not buy it fails here, on its own line, and not on the first of its list that is not there.
        boolean preferredOnBothBooks = !fb.getPreferred().isEmpty() && !bought.getBank().getPreferred().isEmpty();
        assertTrue("fixture: the preferred the city bought is on the bank's books, live and reloaded", preferredOnBothBooks);
        if (preferredOnBothBooks) {
            Bank.Preferred was = fb.getPreferred().get(0), is = bought.getBank().getPreferred().get(0);
            assertTrue("...its anniversary, its cap on the dividend and its warrants",
                    is.issued() == was.issued() && is.capPerShare() == was.capPerShare()
                            && is.warrantShares() == was.warrantShares() && is.strike() == was.strike()
                            && is.warrantsExpire() == was.warrantsExpire() && is.warrantsOut() == was.warrantsOut());
        }
        same("...the desk's inventory as the bank carried it, not re-marked from the quote", bought.getBank().getSecurities(), fb.getSecurities());
        same("...and the bank's equity with it in", bought.getBank().equity(), fb.equity());
        same("...its three parts still adding up", bought.getBank().equitySplitResidual(), fb.equitySplitResidual());
        same("...and what the fund is worth", bought.fundValue(), fundCity.fundValue());
        /*
         * WHAT EACH HOLDING COST (0.7.39, FundLedger): saved inside the
         * fund's state, no new key - its lots, its rows and the month it
         * began - and the fund's worth on the history beside the rest. A
         * save from 0.7.38, the fund with no ledger in it, is seeded at the
         * end of its load: tracking from that month, one row to say so.
         */
        FundLedger ledgerWas = fundCity.getFund().getLedger(), ledgerIs = bought.getFund().getLedger();
        assertTrue("fixture: the fund's record has rows to keep", ledgerWas.getActivity().size() >= 2);
        assertTrue("its cost basis survives a save: lots, rows, its start",
                ledgerIs.getLots().size() == ledgerWas.getLots().size()
                        && ledgerIs.getActivity().size() == ledgerWas.getActivity().size()
                        && ledgerIs.getTrackingSince() == ledgerWas.getTrackingSince()
                        && !bought.getFund().needsLedgerSeed());
        same("...what its holdings cost", ledgerIs.acbHeld(), ledgerWas.acbHeld());
        same("...what they realized", ledgerIs.realized(), ledgerWas.realized());
        double valueWas = 0, valueIs = 0;
        for (FundLedger.Lot l : ledgerWas.getLots()) valueWas += l.boughtValue();
        for (FundLedger.Lot l : ledgerIs.getLots()) valueIs += l.boughtValue();
        assertTrue("fixture: its buys were worth something at the step's value", valueWas > 0);
        same("...what its buys were worth at the step, a bargain's measure", valueIs, valueWas);
        double[] worthWas = fundCity.getHistorySave().aligned("fundValue"), worthIs = bought.getHistorySave().aligned("fundValue");
        assertTrue("...and the fund's worth on the history, month by month",
                worthIs.length == worthWas.length && java.util.Arrays.equals(worthIs, worthWas)
                        && worthWas.length > 0 && !Double.isNaN(worthWas[worthWas.length - 1]));
        /*
         * THE NEW PRICE MODEL, READ (0.7.45): every price-model series City
         * History draws of it, the month's move in credibility (the anchor's
         * eighth slot) and each price component's chained level (the index's
         * tail, after its ring) - each through a save, or a reloaded city's
         * NEEDS YOU and its chart would read another city's.
         */
        java.util.List<String> priceSeries = new java.util.ArrayList<>(java.util.List.of("expectedLevel"));
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) priceSeries.add(HistorySave.indexKey(k));
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) priceSeries.add(HistorySave.weightKey(k));
        priceSeries.addAll(java.util.List.of("basketLinkedAt", "shelfPrice", "shelfFloor", "basketsAsked", "basketsHanded",
                "hunger", "hungerPricedOut", "householdsAssisted",
                "mealMargin", "mealTargetMargin", "luxuryMargin", "luxuryTargetMargin"));
        boolean priceSeriesBack = priceSeries.size() == 13 + 2 * PriceIndex.COMPONENTS;
        for (String name : priceSeries) {
            double[] seriesWas = fundCity.getHistorySave().aligned(name), seriesIs = bought.getHistorySave().aligned(name);
            priceSeriesBack &= seriesWas.length > 0 && java.util.Arrays.equals(seriesWas, seriesIs)
                    && !Double.isNaN(seriesWas[seriesWas.length - 1]);
        }
        assertTrue("all price-model series come back on the history, month by month", priceSeriesBack);
        same("...the month's move in credibility, the anchor's eighth slot",
                bought.getExpectations().getCredibilityStep(), fundCity.getExpectations().getCredibilityStep());
        double worstComponent = 0;
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) {
            worstComponent = Math.max(worstComponent,
                    Math.abs(bought.getPriceIndex().getComponentLevel(k) - fundCity.getPriceIndex().getComponentLevel(k)));
        }
        same("...and every price component's chained level, the index's tail", worstComponent, 0);
        com.google.gson.JsonObject noLedger = com.google.gson.JsonParser
                .parseString(Files.readString(fundCity.getGameFiles().saveFile(4))).getAsJsonObject();
        assertTrue("fixture: the save carries the ledger inside the fund",
                noLedger.getAsJsonObject("fund").has("ledger"));
        noLedger.getAsJsonObject("fund").remove("ledger");
        Files.writeString(fundCity.getGameFiles().saveFile(8), new com.google.gson.Gson().toJson(noLedger));
        Game seeded = new Game(fundCity.getGameFiles());
        seeded.loadGameSave(8);
        FundLedger seed = seeded.getFund().getLedger();
        assertTrue("a 0.7.38 save's ledger is seeded at its load",
                !seeded.getFund().needsLedgerSeed() && seed.getTrackingSince() == seeded.getMonth()
                        && seed.getActivity().size() == 1
                        && seed.getActivity().get(0).kind().equals(FundLedger.TRACKING));
        // (Its history is not written beside it, so the warrants' volatility is not there: the holdings, not the whole.)
        same("...its holdings and cash what they were",
                seeded.getFund().getCash() + seeded.fundSharesValue() + seeded.fundBondsValue() + seeded.fundPreferredValue(),
                bought.getFund().getCash() + bought.fundSharesValue() + bought.fundBondsValue() + bought.fundPreferredValue());
        /*
         * THE WITHDRAWAL DIAL (0.7.48, C1): the dial by name, and over the
         * default what the month's cash could not cover - which the step
         * sells the market book for and the next month's top pays - and what
         * that top paid late, the month's slots 7 and 8. A save from before
         * it has neither: Norway's rule, owing nothing.
         */
        // CBK3: the played city's fair>0 lot may be only a presentation floor. A controlled earned record causes a real sale instead.
        Game drawing = controlledFundWithdrawal(new GameFiles(root.resolve("fund-withdrawal"), root.resolve("no-legacy")));
        System.out.printf("   drawing %s a month: due $%,.2fk, paid $%,.2fk, to raise $%,.2fk, paid late $%,.2fk, cash $%,.2fk%n",
                DecisionLog.pct2(drawing.getFundWithdrawal()), drawing.getFund().getTransferDue(), drawing.getFund().getTransferPaid(),
                drawing.getFund().getToRaise(), drawing.getFund().getTransferPaidLate(), drawing.getFund().getCash());
        assertTrue("fixture: over the default it paid the old withdrawal late and owes no new due",
                drawing.getFund().sellsToPay() && drawing.getFund().getToRaise() == 0
                        && drawing.getFund().getTransferDue() == 0 && drawing.getFund().getTransferPaidLate() > 0);
        assertTrue("saved it drawing 10% a month", drawing.saveGame(9, "drawing").ok);
        Game drawn = new Game(drawing.getGameFiles());
        drawn.loadGameSave(9);
        assertTrue("the withdrawal and what it owes cross a save",
                drawn.getFundWithdrawal() == drawing.getFundWithdrawal()
                        && drawn.getFund().getWithdrawalSteps() == TreasuryFund.MAX_WITHDRAWAL_STEPS
                        && drawn.getFund().getToRaise() == drawing.getFund().getToRaise()
                        && drawn.getFund().getTransferPaidLate() == drawing.getFund().getTransferPaidLate()
                        && drawn.getFund().getTransferFromIdle() == drawing.getFund().getTransferFromIdle()
                        && drawn.getFund().getTransfersFromIdle() == drawing.getFund().getTransfersFromIdle());
        com.google.gson.JsonObject undialled = com.google.gson.JsonParser
                .parseString(Files.readString(drawing.getGameFiles().saveFile(9))).getAsJsonObject();
        com.google.gson.JsonObject undialledFund = undialled.getAsJsonObject("fund");
        assertTrue("fixture: the save carries the dial and the month's two new slots",
                undialledFund.has("withdrawalSteps") && undialledFund.getAsJsonArray("month").size() == new TreasuryFund().toState().month.length);   // ...ten since LF1's lending fee, eleven since RB1's idle part
        undialledFund.remove("withdrawalSteps");
        com.google.gson.JsonArray sevenSlots = new com.google.gson.JsonArray();
        for (int i = 0; i < 7; i++) sevenSlots.add(undialledFund.getAsJsonArray("month").get(i));
        undialledFund.add("month", sevenSlots);
        Files.writeString(drawing.getGameFiles().saveFile(9), new com.google.gson.Gson().toJson(undialled));
        Game beforeTheDial = new Game(drawing.getGameFiles());
        beforeTheDial.loadGameSave(9);
        assertTrue("...an older save loads Norway's rule, owing nothing",
                beforeTheDial.getFund().getWithdrawalSteps() == TreasuryFund.DEFAULT_WITHDRAWAL_STEPS
                        && beforeTheDial.getFundWithdrawal() == TreasuryFund.TRANSFER_RATE / TreasuryFund.YEAR_MONTHS
                        && beforeTheDial.getFund().getToRaise() == 0 && beforeTheDial.getFund().getTransferPaidLate() == 0
                        && beforeTheDial.getFund().getTransferDue() == drawing.getFund().getTransferDue());
        /*
         * THE FUND'S RULE AND THE FLOOR UNDER THE VAULT (UX22): the withdrawal's rule by name in the fund, and the floor's order and what it
         * bought, {months, share, this month, since the city began}, at the top. A save from before them (format 68 had neither key) reads
         * the share of worth and the order off: what the city did before - so no format bump (the old-saves rule).
         */
        drawing.setFundWithdrawalRule(TreasuryFund.WithdrawalRule.WHAT_IT_EARNS);
        drawing.setVaultFloor(VaultFloor.MONTHS_CHOICES[2], VaultFloor.SHARE_CHOICES[2]);
        // ...and two purchases noted, this month's and an earlier one, so both of the order's figures are something to cross
        // (the rule that buys is VaultMoneysCheck 13's; this town may import nothing yet, and a floor buys nothing then).
        drawing.getVaultFloor().noteBought(1_234.5);
        drawing.getVaultFloor().startMonth();
        drawing.getVaultFloor().noteBought(678.25);
        assertTrue("fixture: the fund pays what it earns, and the floor stands at six months, bought this month and before",
                drawing.getFund().paysWhatItEarns() && drawing.getVaultFloor().getMonths() == VaultFloor.MONTHS_CHOICES[2]
                        && drawing.getVaultFloor().getBoughtThisMonth() == 678.25 && drawing.getVaultFloor().getBoughtLife() == 1_234.5 + 678.25);
        assertTrue("saved with both", drawing.saveGame(9, "earns and a floor").ok);
        Game earned = new Game(drawing.getGameFiles());
        earned.loadGameSave(9);
        assertTrue("the fund's rule crosses a save", earned.getFundWithdrawalRule() == TreasuryFund.WithdrawalRule.WHAT_IT_EARNS
                && earned.getFund().getWithdrawalSteps() == drawing.getFund().getWithdrawalSteps());
        assertTrue("...and the floor's order and what it bought", earned.getVaultFloor().getMonths() == drawing.getVaultFloor().getMonths()
                && earned.getVaultFloor().getShare() == drawing.getVaultFloor().getShare()
                && earned.getVaultFloor().getBoughtThisMonth() == drawing.getVaultFloor().getBoughtThisMonth()
                && earned.getVaultFloor().getBoughtLife() == drawing.getVaultFloor().getBoughtLife());
        com.google.gson.JsonObject unruled = com.google.gson.JsonParser
                .parseString(Files.readString(drawing.getGameFiles().saveFile(9))).getAsJsonObject();
        assertTrue("fixture: the save carries the rule in the fund and the floor at the top",
                unruled.getAsJsonObject("fund").has("withdrawalRule") && unruled.has("vaultFloor"));
        unruled.getAsJsonObject("fund").remove("withdrawalRule");
        unruled.remove("vaultFloor");
        Files.writeString(drawing.getGameFiles().saveFile(9), new com.google.gson.Gson().toJson(unruled));
        Game beforeTheRule = new Game(drawing.getGameFiles());
        beforeTheRule.loadGameSave(9);
        assertTrue("...a save from before them reads the share of worth and the order off, nothing bought",
                beforeTheRule.getFundWithdrawalRule() == TreasuryFund.WithdrawalRule.SHARE_OF_WORTH
                        && !beforeTheRule.getVaultFloor().isOn() && beforeTheRule.getVaultFloor().getShare() == VaultFloor.DEFAULT_SHARE
                        && beforeTheRule.getVaultFloor().getBoughtThisMonth() == 0 && beforeTheRule.getVaultFloor().getBoughtLife() == 0);

        /*
         * THE CITY'S OWN RATE AS THE MONTH LAST STRUCK IT (0.7.14). Before
         * MKT1 the treasury could go into deficit between presses while the
         * market still priced the earlier overdraft. A reload keeps that
         * market as saved. Recreate the old state after the cash setter has
         * published the new overdraft.
         */
        DebtManager fundLedger = fundCity.getDebtManager();
        double[] struckMarket = fundLedger.marketToSave();
        double struckRate = fundLedger.getRate();
        double struckTen = fundLedger.curveRate(120);
        fundCity.setCashForTest(-fundCity.getEconomyManager().getMonthGdp() * 60);
        assertTrue("fixture: the cash setter published the new deficit", fundLedger.getOverdraft() == fundCity.cashShortfall()
                && fundLedger.getOverdraft() > struckMarket[2]);
        fundLedger.restoreMarket(struckMarket);
        assertTrue("saved it with its treasury gone into deficit since the market's strike", fundCity.saveGame(6, "rate").ok);
        Game rated = new Game(fundCity.getGameFiles());
        rated.loadGameSave(6);
        com.google.gson.JsonObject restrike = com.google.gson.JsonParser
                .parseString(Files.readString(fundCity.getGameFiles().saveFile(6))).getAsJsonObject();
        restrike.remove("debtMarket");
        Files.writeString(fundCity.getGameFiles().saveFile(7), new com.google.gson.Gson().toJson(restrike));
        Game restruck = new Game(fundCity.getGameFiles());
        restruck.loadGameSave(7);
        assertTrue("fixture: re-struck off the saved cash, the city's rate would come back different",
                Math.abs(restruck.getDebtManager().getRate() - struckRate) > 1e-9);
        same("the city's rate comes back as the month struck it", rated.getDebtManager().getRate(), struckRate);
        same("...and its ten-year rate, which the fund's bonds are marked on", rated.getDebtManager().curveRate(120), struckTen);
        same("...and the overdraft the market priced", rated.getDebtManager().getOverdraft(),
                fundCity.getDebtManager().getOverdraft());
        assertTrue("...and every saved market field agrees exactly",
                java.util.Arrays.equals(struckMarket, rated.getDebtManager().marketToSave()));

        /*
         * THE AUCTIONS COUNTED (CD2, D33). A sale the treasury books adds itself to the tally; a quote, which the screens
         * draw every second, adds nothing; the tally crosses a save whole, the last sale's figures with it; and a save
         * from before it loads an empty one over a city that had a count, rather than leaving the count where it was.
         */
        double askBill = rated.getEconomyManager().getMonthGdp() * .05;
        int salesWas = rated.getDebtManager().auctionSales();
        quietly(() -> { rated.quoteTBill(askBill, 6, 100 * PriceLevel.FACTOR); rated.quoteTBill(askBill, 6, 100 * PriceLevel.FACTOR); });
        assertTrue("a quote is not a sale: previewed twice, the tally has not moved", rated.getDebtManager().auctionSales() == salesWas);
        quietly(() -> rated.handleTBillLogic(askBill, 6, 100 * PriceLevel.FACTOR));
        AuctionTally.Last booked = rated.getDebtManager().lastAuction();
        assertTrue("fixture: a booked sale is counted, and is the last", rated.getDebtManager().auctionSales() == salesWas + 1
                && booked != null && booked.kind() == Auction.Kind.BILL && booked.months() == 6 && booked.sold() > 0);
        assertTrue("saved it with the sale counted", rated.saveGame(3, "tally").ok);
        Game counted = new Game(fundCity.getGameFiles());
        counted.loadGameSave(3);
        assertTrue("the tally crosses a save, every slot of it",
                java.util.Arrays.equals(counted.getDebtManager().getAuctionTally().toSave(), rated.getDebtManager().getAuctionTally().toSave()));
        AuctionTally.Last again = counted.getDebtManager().lastAuction();
        assertTrue("...the last sale's figures with it", again != null && again.equals(booked));
        com.google.gson.JsonObject noTally = com.google.gson.JsonParser
                .parseString(Files.readString(fundCity.getGameFiles().saveFile(3))).getAsJsonObject();
        assertTrue("fixture: the save carries the tally", noTally.has("auctionTally"));
        noTally.remove("auctionTally");
        Files.writeString(fundCity.getGameFiles().saveFile(2), new com.google.gson.Gson().toJson(noTally));
        counted.loadGameSave(2);
        assertTrue("a save from before it loads an empty tally, over a city that had a count",
                counted.getDebtManager().auctionSales() == 0 && counted.getDebtManager().lastAuction() == null
                        && counted.getDebtManager().largestTail() == 0);

        /*
         * AN OLDER SAVE: the city's first save above, with what 0.7.14 added
         * taken out - the fund, the preferred and its record, the register's
         * three city slots a company, and the city's face on each bond - and
         * loaded OVER the city that has all of them, so a loader that left a
         * missing key alone would leave that city's fund where it was.
         */
        com.google.gson.JsonObject before = com.google.gson.JsonParser
                .parseString(Files.readString(full.getGameFiles().saveFile(1))).getAsJsonObject();
        before.remove("fund");
        before.remove("bankPreferred");
        before.remove("bankPreferredRecord");
        com.google.gson.JsonArray keys = before.getAsJsonArray("equityKeys");
        com.google.gson.JsonArray slots = before.getAsJsonArray("equity");
        com.google.gson.JsonArray register = new com.google.gson.JsonArray();
        for (int k = 0; k < keys.size(); k++) {
            for (int s = 0; s < Equity.SLOTS_BEFORE_CITY; s++) register.add(slots.get(k * Equity.SLOTS + s));
        }
        before.add("equity", register);
        for (com.google.gson.JsonElement b : before.getAsJsonObject("bondMarket").getAsJsonArray("bonds")) {
            b.getAsJsonObject().remove("city");
        }
        assertTrue("fixture: the register was saved at this build's length",
                slots.size() == keys.size() * Equity.SLOTS);
        Files.writeString(fundCity.getGameFiles().saveFile(5), new com.google.gson.Gson().toJson(before));
        fundCity.loadGameSave(5);
        assertTrue("an older save loads with an empty fund, the dial at 0 and the rescue on the button",
                fundCity.getFund().isEmpty() && fundCity.getFundDial() == 0
                        && fundCity.getRescueMode() == TreasuryFund.RescueMode.BUTTON
                        && !fundCity.isPreferredOfferPending() && fundCity.getFund().getHandOrders().isEmpty());
        assertTrue("...no preferred and nothing owed on it",
                fundCity.getBank().getPreferred().isEmpty() && fundCity.getBank().preferredOutstanding() == 0
                        && fundCity.getBank().getPreferredArrears() == 0);
        boolean noShares = fundCity.getBondMarket().faceHeldByCity() == 0;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            noShares &= fundCity.getEquity().getCityShares(c) == 0 && fundCity.getEquity().getCityRescueShares(c) == 0;
        }
        assertTrue("...and no city shares or bonds", noShares);
        assertTrue("...and its ledger begins at the load, nothing to seed",
                !fundCity.getFund().needsLedgerSeed() && fundCity.getFund().getLedger().getTrackingSince() == fundCity.getMonth()
                        && fundCity.getFund().getLedger().getLots().isEmpty());
        same("...and its register otherwise the save's: the bank's shares in issue",
                fundCity.getEquity().getShares(Equity.BANK), full.getEquity().getShares(Equity.BANK));

        /* ============ the oldest format this build loads (0.7.108) ============ */
        System.out.println("\n--- and a save older than this build loads, refused cleanly ---");

        /*
         * AN OLD SAVE REFUSED CLEANLY (0.7.108, batch P7). Until the game is
         * published, a change that would make an older save load wrongly bumps
         * SAVE_FORMAT and raises GameVersion.OLDEST_LOADABLE_FORMAT to it, and
         * writes no conversion: the older save is refused the way a newer
         * build's is - nothing of it applied, its file as it was, the
         * player told which build saved it and still opens it. Until 0.7.108
         * the loader refused no older format but the sectors' break, so a bump
         * alone refused nothing. The old city is now the genuine .188
         * format-60 save/history pair shared with HC1. The genuine format-67
         * pair is checked separately; an explicitly synthetic header exercises
         * exactly one below the moving floor. The paid-to-free fare fixture
         * remains format 68. Separate header fixtures exercise the floor
         * itself, a missing stamp and a future format.
         */
        GameFiles oldest = new GameFiles(root.resolve("oldest"), root.resolve("no-legacy"));
        Files.createDirectories(oldest.saveFile(1).getParent());
        String citySaved = Files.readString(full.getGameFiles().saveFile(1));
        int savedMonth = com.google.gson.JsonParser.parseString(citySaved).getAsJsonObject().get("month").getAsInt();
        byte[] native60Save = native60Bytes("save"), native60History = native60Bytes("history");
        com.google.gson.JsonObject below = com.google.gson.JsonParser.parseString(
                new String(native60Save, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        String olderBuild = below.get("gameVersion").getAsString();
        assertTrue("REV-RES2 P3: the format60 fixture has its native pre-inventory schema and original build",
                below.get("saveFormat").getAsInt() == 60 && !below.has("housingInventory")
                        && below.get("gameVersion").getAsString().equals("0.9.188"));
        Files.write(oldest.saveFile(2), native60Save);
        Files.write(oldest.historyFile(2), native60History);
        com.google.gson.JsonObject unstamped = below.deepCopy();
        unstamped.remove("gameVersion");
        Files.writeString(oldest.saveFile(3), new com.google.gson.Gson().toJson(unstamped));
        com.google.gson.JsonObject newer = com.google.gson.JsonParser.parseString(citySaved).getAsJsonObject();
        newer.addProperty("saveFormat", GameVersion.SAVE_FORMAT + 1);
        Files.writeString(oldest.saveFile(4), new com.google.gson.Gson().toJson(newer));
        for (int slot = 3; slot <= 4; slot++) {
            if (Files.isRegularFile(full.getGameFiles().historyFile(1))) {
                Files.copy(full.getGameFiles().historyFile(1), oldest.historyFile(slot));
            }
        }
        // This scratch copy tests the header guard, not a claim about any older schema or the build that wrote it.
        GameFiles boundaryFiles = new GameFiles(root.resolve("header-boundary"), root.resolve("no-legacy"));
        Files.createDirectories(boundaryFiles.saveFile(10).getParent());
        byte[] boundaryBytes = syntheticBoundaryHeaderBytes(citySaved);
        Files.write(boundaryFiles.saveFile(10), boundaryBytes);
        if (Files.isRegularFile(full.getGameFiles().historyFile(1))) Files.copy(full.getGameFiles().historyFile(1), boundaryFiles.historyFile(10));
        SaveHeader boundaryHeader = boundaryFiles.readHeader(10);
        assertTrue("fixture: exactly one below the floor still reads as an older, unloadable header",
                boundaryHeader != null && boundaryHeader.getSaveFormat() == GameVersion.OLDEST_LOADABLE_FORMAT - 1
                        && boundaryHeader.isNoLongerReadable() && !boundaryHeader.isFromNewerBuild() && !boundaryFiles.slotIsLoadable(10));
        Game boundaryRefused = new Game(boundaryFiles);
        quietly(() -> boundaryRefused.loadGameSave(10));
        assertTrue("the exact one-below-floor boundary is refused without applying it or rewriting its bytes",
                refusedAtTheFloor(boundaryFiles, 10, boundaryRefused, boundaryBytes));
        java.util.Map<String, byte[]> folderBefore = folderBytes(root.resolve("oldest"));
        assertTrue("fixture: three saves and their histories in the folder",
                folderBefore.size() >= 3 && Files.isRegularFile(oldest.saveFile(2)));

        SaveHeader old = oldest.readHeader(2);
        assertTrue("fixture: its native format60 header reads below the floor",
                old != null && old.getSaveFormat() == 60 && old.getSaveFormat() < GameVersion.OLDEST_LOADABLE_FORMAT);
        assertTrue("the header says this build can no longer read it, not that it is newer",
                old.isNoLongerReadable() && !old.isFromNewerBuild() && !old.isReadableHere());
        assertTrue("...so the slot list marks it and offers no load: there, not damaged, not loadable",
                !oldest.slotIsEmpty(2) && !oldest.slotIsUnreadable(2) && !oldest.slotIsLoadable(2));

        java.io.PrintStream out = System.out;
        java.io.ByteArrayOutputStream said = new java.io.ByteArrayOutputStream();
        Game turnedAway = new Game(oldest);
        System.setOut(new java.io.PrintStream(said, true, java.nio.charset.StandardCharsets.UTF_8));
        try { turnedAway.loadGameSave(2); } finally { System.setOut(out); }
        String log = said.toString(java.nio.charset.StandardCharsets.UTF_8);
        assertEquals("the load refuses it, in the words naming the build that saved it",
                turnedAway.getLoadFailure(), GameVersion.noLongerReadable(olderBuild));
        assertTrue("...which name that build twice, this one, and that this one cannot read it",
                turnedAway.getLoadFailure() != null
                        && turnedAway.getLoadFailure().indexOf(olderBuild) != turnedAway.getLoadFailure().lastIndexOf(olderBuild)
                        && turnedAway.getLoadFailure().contains(GameVersion.VERSION)
                        && turnedAway.getLoadFailure().contains("can no longer read"));
        assertTrue("...and the log says the same, with the save's format and this build's",
                log.contains(GameFiles.slotLabel(2)) && log.contains(GameVersion.noLongerReadable(olderBuild))
                        && log.contains("save format " + old.getSaveFormat())
                        && log.contains("reads formats " + GameVersion.OLDEST_LOADABLE_FORMAT + " to " + GameVersion.SAVE_FORMAT));
        assertEquals("...and nothing of it is applied", turnedAway.getMonth(), 1);

        Game noStamp = new Game(oldest);
        System.setOut(new java.io.PrintStream(said, true, java.nio.charset.StandardCharsets.UTF_8));
        try { noStamp.loadGameSave(3); } finally { System.setOut(out); }
        assertEquals("a save stamped by no build is refused too, naming none",
                noStamp.getLoadFailure(), GameVersion.noLongerReadable(null));
        assertTrue("...\"an older build\"", noStamp.getLoadFailure() != null
                && noStamp.getLoadFailure().contains("an older build") && !noStamp.getLoadFailure().contains("null"));

        SaveHeader ahead = oldest.readHeader(4);
        assertTrue("a newer build's save is still marked newer, not older, and not loadable",
                ahead != null && ahead.isFromNewerBuild() && !ahead.isNoLongerReadable() && !oldest.slotIsLoadable(4));
        Game future = new Game(oldest);
        System.setOut(new java.io.PrintStream(said, true, java.nio.charset.StandardCharsets.UTF_8));
        try { future.loadGameSave(4); } finally { System.setOut(out); }
        assertTrue("...and still refused as before, as from a newer version",
                future.getLoadFailure() != null && future.getLoadFailure().contains("newer version")
                        && future.getMonth() == 1);

        java.util.Map<String, byte[]> folderAfter = folderBytes(root.resolve("oldest"));
        boolean untouched = folderAfter.keySet().equals(folderBefore.keySet());
        for (String name : folderBefore.keySet()) {
            untouched &= java.util.Arrays.equals(folderBefore.get(name), folderAfter.get(name));
        }
        assertTrue("every refused save byte for byte as it was, and nothing written beside it",
                untouched);

        com.google.gson.JsonObject floor = com.google.gson.JsonParser.parseString(citySaved).getAsJsonObject();
        floor.addProperty("saveFormat", GameVersion.OLDEST_LOADABLE_FORMAT);
        Files.writeString(oldest.saveFile(1), new com.google.gson.Gson().toJson(floor));
        assertTrue("a save at the floor is loadable", oldest.slotIsLoadable(1) && !oldest.readHeader(1).isNoLongerReadable());
        Game atFloor = new Game(oldest);
        System.setOut(new java.io.PrintStream(said, true, java.nio.charset.StandardCharsets.UTF_8));
        try { atFloor.loadGameSave(1); } finally { System.setOut(out); }
        assertTrue("...and loads, at the month it was saved",
                atFloor.getLoadFailure() == null && atFloor.getMonth() == savedMonth && savedMonth > 1);

        refusedIntoARunningCity(oldest, atFloor, olderBuild, newer);

        // 'back' became fundCity above and was deliberately changed by those
        // separate rescue/fund fixtures. Load the untouched populated save
        // again so this continuation compares actual twins.
        Game continued = new Game(full.getGameFiles());
        quietly(() -> continued.loadGameSave(1));
        assertTrue("REV-HC1 P5: the populated continuation starts from its actual format-62 save", continued.getLoadFailure() == null);
        assertTrue("REV-HC1 P5: its first actual output reopens a proved native continuation with accepted identity or cutoff and intact origins",
                writeContinuationPair(continued, 1));
        assertTrue("REV-HC1 P5: the populated format-62 city continues its card stocks, services, loan book and capital", CardCheck.continues(full, continued));
        // FC2: the continuation above met a company consolidated past a trillion to one (Real Estate, 1e-28 of its founding
        // shares), which the load put back at a trillion until FC2; the load's rule itself, whatever a city reaches.
        bits("FC2: a split factor deeper than a trillion to one loads as it was saved", Exchange.carriedSplitFactor(1e-28), 1e-28);
        assertTrue("...and none, a negative or a NaN at the floor the load always had",
                Exchange.carriedSplitFactor(0) == 1e-12 && Exchange.carriedSplitFactor(-1) == 1e-12
                        && Exchange.carriedSplitFactor(Double.NaN) == 1e-12);
        onEarth(root);
        everyIdCrossesASave(root);
        worldMarketCrossesASave(root);
        allocatedLandCrossesASave();
        landPlotsCrossASave();
        constructionContinuesAfterALoad(root);
        handBuildsCrossASave(root);
        bankHoldCrossesASave();
        brakeThresholdCrossesASave(root);

        cleanUp(root);

        acuteSicknessCrossesASave();
        landLoadFallbacks();
        LoadConservation.run(args);
        fails += LoadConservation.fails;
        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    private static void monthlyPolicyCrossesASave(Game live, Game college) throws IOException {
        System.out.println("\n--- monthly policy changes cross a save before settlement ---");
        PolicySaveSweep sweep = new PolicySaveSweep();
        EconomyManager economy = live.getEconomyManager();
        TaxPolicy tax = economy.getTaxPolicy();
        InfrastructureManager roads = live.getInfrastructureManager();
        double oldRoadCeiling = roads.getTransitRoadCeiling();
        quietly(() -> live.buildStack(template(live, "Paved Road"), 2, true));
        for (int i = 0; i < 12; i++) {
            quietly(() -> {
                tax.setTransitFare(Math.min(tax.maxTransitFare(), roads.getFuelPerJourney() / roads.getFareLevel()));
                live.simulateMonths(1);
            });
            if (payingTransitWithRoom(live)) break;
        }
        double paid = economy.getTransitFares();
        double chargedDial = tax.getTransitFare();
        double freeRiders = roads.ridersAt(0);
        double[] riders = transitSplit(live);
        assertTrue("fare fixture added working streets under the buses", roads.getTransitRoadCeiling() > oldRoadCeiling);
        boolean payingSplit = payingTransitWithRoom(live);
        assertTrue("fare fixture has paying captive and choice riders, drivers, and room for more at zero", payingSplit);
        if (!payingSplit) System.out.printf("     fare %s, receipts %s, split %s, ceiling %s, free riders %s%n",
                chargedDial, paid, Arrays.toString(riders), roads.getTransitCeiling(), freeRiders);

        DebtManager debt = live.getDebtManager();
        double beforeDebt = debt.getPricedDebt();
        quietly(() -> live.handleTBillLogic(policyBillAsk(live), 6, 100 * PriceLevel.FACTOR));
        assertTrue("fare fixture sold real debt below the revenue spread cap",
                debt.getPricedDebt() > beforeDebt && debt.revenueSpread() > 0
                        && debt.revenueSpread() < DebtManager.maxSpreadPerMeasure());
        double[] pricedMarket = debt.marketToSave();

        Game fareBack = sweep.policyDialCrossesASave(PolicyDial.FARE, live, g -> g.getEconomyManager().getTaxPolicy().getTransitFare(), () -> {
            tax.setTransitFare(0);
            same("fare policy is free", tax.getTransitFare(), 0);
            same("fare change leaves the completed month's collections", economy.getTransitFares(), paid);
            assertTrue("fare change leaves the completed month's captive riders, choice riders and drivers",
                    Arrays.equals(transitSplit(live), riders));
        });
        same("fare newly struck for the next month is free", economy.getTransitFares(), 0);
        same("fare settlement charged the completed month's fares", live.getHouseholds().getFares(), paid);
        assertTrue("free transit still carried riders", roads.getTransitRiders() > 0);
        if (fareBack != null) savedTransitFares(live, paid, chargedDial, pricedMarket);

        ResearchCatalog.Field field = ResearchCatalog.Field.ENGINEERING;
        double post = Research.postCost(field, live.getPopulationManager().getWagesPerType());
        sweep.policyDialCrossesASave(PolicyDial.RESEARCH_GRANT, live, g -> g.getResearch().grant(field),
                () -> live.getResearch().setGrant(field, 2 * post));
        sweep.policyDialCrossesASave(PolicyDial.RESEARCH_PRIZE, live, g -> g.getResearch().prize(field),
                () -> live.getResearch().setPrize(field, 12 * post));

        double incomeRate = TaxPolicy.MAX_INCOME_TAX;
        sweep.taxDialCrossesASave(PolicyDial.WAGE_TAX, live, TaxPolicy::getWageTaxRate, p -> p.setWageTaxRate(incomeRate * .30));
        zeroWageTaxCrossesASave(sweep, live);
        sweep.taxDialCrossesASave(PolicyDial.COMBINED_TAX, live,
                p -> List.of(p.getWageTaxRate(), p.getProfitTaxRate(), p.getSalesTaxRate()),
                p -> p.setIncomeTaxRate(incomeRate * .35));
        sweep.taxDialCrossesASave(PolicyDial.PROFIT_TAX, live, TaxPolicy::getProfitTaxRate, p -> p.setProfitTaxRate(incomeRate * .30));
        sweep.taxDialCrossesASave(PolicyDial.SALES_TAX, live, TaxPolicy::getSalesTaxRate, p -> p.setSalesTaxRate(incomeRate * .25));
        sweep.taxDialCrossesASave(PolicyDial.PROPERTY_TAX, live, TaxPolicy::getPropertyTaxRate,
                p -> p.setPropertyTaxRate(TaxPolicy.MAX_PROPERTY_TAX / 4));

        double[] payroll = live.getPopulationManager().getStaffedWagePerType();
        JobType staffed = JobType.values()[0];
        for (JobType job : JobType.values()) {
            if (payroll[job.ordinal()] > payroll[staffed.ordinal()]) staffed = job;
        }
        assertTrue("wage offset fixture has a staffed wage band", payroll[staffed.ordinal()] > 0);
        WageBand band = WageBand.of(staffed);
        double offset = TaxPolicy.MAX_OFFSET / 10;
        sweep.taxDialCrossesASave(PolicyDial.WAGE_OFFSET, live, p -> p.getWageOffset(band), p -> p.setWageOffset(band, offset));
        sweep.taxDialCrossesASave(PolicyDial.PROFIT_OFFSET, live, p -> p.getProfitOffset(Sectors.RETAIL),
                p -> p.setProfitOffset(Sectors.RETAIL, offset));
        sweep.taxDialCrossesASave(PolicyDial.SALES_OFFSET, live, p -> p.getSalesOffset(Sectors.RETAIL),
                p -> p.setSalesOffset(Sectors.RETAIL, offset));
        sweep.taxDialCrossesASave(PolicyDial.PROPERTY_OFFSET, live, p -> p.getPropertyOffset(Sectors.RETAIL),
                p -> p.setPropertyOffset(Sectors.RETAIL, offset));
        sweep.taxDialCrossesASave(PolicyDial.FARMLAND_RELIEF, live, TaxPolicy::getFarmlandRelief, p -> p.setFarmlandRelief(0));
        sweep.taxDialCrossesASave(PolicyDial.CPP, live, TaxPolicy::getContributionRate,
                p -> p.setContributionRate(TaxPolicy.MAX_CONTRIBUTION / 2));
        sweep.taxDialCrossesASave(PolicyDial.PENSION, live, TaxPolicy::getPensionReplacement,
                p -> p.setPensionReplacement(TaxPolicy.MAX_REPLACEMENT));
        sweep.taxDialCrossesASave(PolicyDial.EI_PREMIUM, live, TaxPolicy::getEiPremiumRate,
                p -> p.setEiPremiumRate(TaxPolicy.MAX_EI_PREMIUM / 2));
        sweep.taxDialCrossesASave(PolicyDial.EI_BENEFIT, live, TaxPolicy::getEiBenefitRate,
                p -> p.setEiBenefitRate(TaxPolicy.MAX_EI_BENEFIT));
        sweep.taxDialCrossesASave(PolicyDial.HEALTH_PREMIUM, live, TaxPolicy::getHealthPremiumRate, p -> {
            double priorTax = economy.getTaxIncomeNow();
            p.setHealthPremiumRate(TaxPolicy.MAX_HEALTH_PREMIUM / 2);
            double liveTax = economy.getTaxIncomeNow();
            assertTrue("the health premium changes the live market's tax base on staffed wages",
                    Double.compare(liveTax, priorTax) != 0 && Double.compare(debt.getMonthlyTaxRevenue(), liveTax) == 0);
        });
        Game feeBack = sweep.taxDialCrossesASave(PolicyDial.HEALTH_FEE, live, TaxPolicy::getHealthFeeScale,
                p -> p.setHealthFeeScale(TaxPolicy.DEFAULT_HEALTH_FEE_SCALE * 2));
        // Use the reloaded fee city. Advancing live again changes every subsequent dial's starting month.
        if (feeBack != null) sweep.taxDialCrossesASave(PolicyDial.CARE_FEE_WAIVER, feeBack, TaxPolicy::isCareFeeWaiver,
                p -> p.setCareFeeWaiver(true));
        sweep.taxDialCrossesASave(PolicyDial.FOOD_ASSISTANCE, live, TaxPolicy::getFoodAssistance,
                p -> p.setFoodAssistance(TaxPolicy.MAX_FOOD_ASSISTANCE));
        sweep.taxDialCrossesASave(PolicyDial.FUEL_DUTY, live, TaxPolicy::getFuelDuty, p -> p.setFuelDuty(p.maxFuelDuty()));
        sweep.taxDialCrossesASave(PolicyDial.PORT_DUES, live, TaxPolicy::getPortDues, p -> p.setPortDues(TaxPolicy.MAX_PORT_DUES));
        sweep.taxDialCrossesASave(PolicyDial.CAPITAL_GAINS_INCLUSION, live, TaxPolicy::getCapitalGainsInclusion,
                p -> p.setCapitalGainsInclusion(TaxPolicy.DEFAULT_CAPITAL_GAINS_INCLUSION * 2));

        // The college fixture's original replay is finished. Release its temporary investment hold
        // so the policy sweep uses identical investment rules on both sides of each save.
        college.getBusinessInvestment().releaseSector(Sectors.HEAVY_INDUSTRY);
        assertTrue("school policy fixture has paying students and student debt",
                college.getEducation().getFees() > 0 && college.getHouseholdBalance().totalStudentDebt() > 0);
        sweep.taxDialCrossesASave(PolicyDial.STUDENT_GRANT_BASIS, college, TaxPolicy::getGrantBasis,
                p -> p.setGrantBasis(TaxPolicy.GrantBasis.TUITION_SHARE));
        sweep.taxDialCrossesASave(PolicyDial.STUDENT_GRANT_AMOUNT, college, TaxPolicy::getGrantAmount,
                p -> p.setGrantAmount(TaxPolicy.MAX_TUITION_GRANT_SHARE / 2));
        sweep.taxDialCrossesASave(PolicyDial.STUDENT_LOAN_RATE, college, TaxPolicy::getStudentLoanRate,
                p -> p.setStudentLoanRate(TaxPolicy.MAX_STUDENT_LOAN_RATE));
        TaxPolicy collegeTax = college.getEconomyManager().getTaxPolicy();
        double collegeScale = TaxPolicy.MAX_TUITION_SCALE / 2;
        assertTrue("college tuition fixture has an adult college body", college.getEducation().studentBody(EducationType.COLLEGE) > 0);
        indexedSchoolPoliciesCrossASave(sweep, college);
        double expectedGrant = tuitionGrantAt(college, kind -> kind == EducationType.COLLEGE ? collegeScale : collegeTax.tuitionScaleOf(kind));
        Game tuitionBack = sweep.taxDialCrossesASave(PolicyDial.COLLEGE_TUITION, college, p -> p.tuitionScaleOf(EducationType.COLLEGE),
                p -> p.setTuitionScaleOf(EducationType.COLLEGE, collegeScale));
        assertTuitionGrant("college tuition", college, tuitionBack, expectedGrant);

        double allScale = TaxPolicy.MAX_TUITION_SCALE / 3;
        expectedGrant = tuitionGrantAt(college, kind -> allScale);
        tuitionBack = sweep.taxDialCrossesASave(PolicyDial.ALL_TUITION, college,
                p -> Arrays.stream(EducationType.values()).filter(kind -> kind != EducationType.NONE)
                        .map(p::tuitionScaleOf).toList(),
                p -> p.setTuitionScale(allScale));
        assertTuitionGrant("all tuition", college, tuitionBack, expectedGrant);
        sweep.policyDialCrossesASave(PolicyDial.TUITION_SUBSIDY, college, g -> g.getEducation().getTuitionSubsidy(),
                () -> college.getEducation().setTuitionSubsidy(.50));

        sweep.policyDialCrossesASave(PolicyDial.SECTOR_SUPPORT, college, g -> g.isAutoSubsidised(Sectors.HEAVY_INDUSTRY),
                () -> college.setAutoSubsidised(Sectors.HEAVY_INDUSTRY, true));
        sweep.policyDialCrossesASave(PolicyDial.MINIMUM_WAGE, live, g -> g.getLabourMarket().getMinimumWage(),
                () -> live.setMinimumWage(live.getLabourMarket().getMinimumWage() * 2));
        sweep.policyDialCrossesASave(PolicyDial.WAGE_FLOOR_INDEX, live, g -> g.getLabourMarket().getFloorTie(),
                () -> live.setFloorTie(LabourMarket.FloorTie.AVERAGE_WAGE, LabourMarket.DEFAULT_TIE_SHARE));
        sweep.policyDialCrossesASave(PolicyDial.WAGE_FLOOR_ADJUSTMENT, live, g -> g.getLabourMarket().getMinimumWageAdjustment(),
                () -> live.setMinimumWageAdjustment(.10));

        sweep.policyDialCrossesASave(PolicyDial.FUND_PAY_IN, live, Game::getFundDial, () -> live.setFundDial(TreasuryFund.MAX_DIAL / 3));
        sweep.policyDialCrossesASave(PolicyDial.FUND_DRAW, live, Game::getFundWithdrawal,
                () -> live.setFundWithdrawal(2 * TreasuryFund.WITHDRAWAL_STEP));
        sweep.policyDialCrossesASave(PolicyDial.FUND_DRAW_RULE, live, Game::getFundWithdrawalRule,
                () -> live.setFundWithdrawalRule(TreasuryFund.WithdrawalRule.WHAT_IT_EARNS));

        sweep.policyDialCrossesASave(PolicyDial.POLICY_RATE, live, g -> g.getDebtManager().getPolicyRate(),
                () -> debt.takeTheDial(DebtManager.NEUTRAL_RATE * 2));
        sweep.policyDialCrossesASave(PolicyDial.CENTRAL_BANK_HOLDINGS, live, g -> g.getCentralBank().getTargetShare(),
                () -> live.getCentralBank().setTargetShare(CentralBank.MAX_QE_SHARE / 2));
        sweep.policyDialCrossesASave(PolicyDial.CENTRAL_BANK_ADVANCES, live, g -> g.getCentralBank().getAdvancesCeilingMonths(),
                () -> live.getCentralBank().setAdvancesCeilingMonths(CentralBank.MAX_ADVANCES_CEILING));
        otherBudgetPoliciesCrossASave(sweep, live);
        currencyPoliciesCrossASave(sweep, live);
        constructionPoliciesCrossASave(sweep, live);
        currencyReformCrossesASave(sweep, live);
        indexedPoliciesCrossASave(sweep, live);
        sweep.complete(live.liveSaveForChecks());
    }

    private static void indexedPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException {
        Game city = policySaveBranch(source, "indexed research and taxes");
        if (city != null) {
            List<ResearchCatalog.Field> fields = List.of(ResearchCatalog.Field.values());
            Research research = city.getResearch();
            double post = Research.postCost(ResearchCatalog.Field.ENGINEERING, city.getPopulationManager().getWagesPerType());
            sweep.indexedDialCrossesASave(PolicyDial.RESEARCH_GRANT_KEYS, city, fields,
                    (g, field) -> g.getResearch().grant(field), research::setGrant, i -> post * (i + 1) / 2);
            sweep.indexedDialCrossesASave(PolicyDial.RESEARCH_PRIZE_KEYS, city, fields,
                    (g, field) -> g.getResearch().prize(field), research::setPrize, i -> post * (i + 1) * 3);

            List<WageBand> bands = List.of(WageBand.values());
            TaxPolicy tax = city.getEconomyManager().getTaxPolicy();
            sweep.indexedDialCrossesASave(PolicyDial.WAGE_OFFSET_KEYS, city, bands,
                    (g, band) -> g.getEconomyManager().getTaxPolicy().getWageOffset(band),
                    tax::setWageOffset, i -> -TaxPolicy.MAX_OFFSET * (i + 1) / (8 * bands.size()));

            // The Taxes page has a dial for every sector. The bank and deposit insurance have no separate dials.
            List<String> sectors = city.getSectors().all().stream().map(Sector::key).toList();
            double incomeStep = TaxPolicy.MAX_OFFSET / (8 * sectors.size());
            double propertyStep = TaxPolicy.MAX_PROPERTY_TAX / (8 * sectors.size());
            sweep.indexedDialCrossesASave(PolicyDial.PROFIT_OFFSET_KEYS, city, sectors,
                    (g, key) -> g.getEconomyManager().getTaxPolicy().getProfitOffset(key),
                    tax::setProfitOffset, i -> -incomeStep * (i + 1));
            sweep.indexedDialCrossesASave(PolicyDial.SALES_OFFSET_KEYS, city, sectors,
                    (g, key) -> g.getEconomyManager().getTaxPolicy().getSalesOffset(key),
                    tax::setSalesOffset, i -> incomeStep * (i + 1));
            sweep.indexedDialCrossesASave(PolicyDial.PROPERTY_OFFSET_KEYS, city, sectors,
                    (g, key) -> g.getEconomyManager().getTaxPolicy().getPropertyOffset(key),
                    tax::setPropertyOffset, i -> -propertyStep * (i + 1));
        }
        Game support = policySaveBranch(source, "indexed sector support");
        if (support != null) sweep.sectorSupportKeysCrossASave(support);
        indexedZonePoliciesCrossASave(sweep, source);
    }

    private static void indexedSchoolPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException {
        Game city = policySaveBranch(source, "indexed school prices");
        if (city == null) return;
        List<EducationType> schools = Arrays.stream(EducationType.values()).filter(kind -> kind != EducationType.NONE).toList();
        TaxPolicy tax = city.getEconomyManager().getTaxPolicy();
        IntFunction<Double> scale = i -> TaxPolicy.DEFAULT_TUITION_SCALE * (i + 1) / (schools.size() + 1);
        double expectedGrant = tuitionGrantAt(city, kind -> scale.apply(schools.indexOf(kind)));
        Game back = sweep.indexedDialCrossesASave(PolicyDial.SCHOOL_TUITION_KEYS, city, schools,
                (g, kind) -> g.getEconomyManager().getTaxPolicy().tuitionScaleOf(kind), tax::setTuitionScaleOf, scale);
        assertTuitionGrant("school tuition keys", city, back, expectedGrant);
    }

    private static void indexedZonePoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException {
        Game city = policySaveBranch(source, "indexed zones");
        if (city == null) return;
        List<String> keys = Arrays.stream(Sectors.KEYS).filter(key -> city.getSectors().byKey(key) != null).toList();
        Zoning zoning = city.getZoning();
        double dryKm2 = LandManager.km2(city.getLandManager().getLinkedOwnedSqFt());
        assertTrue("indexed zoning fixture owns dry ground", dryKm2 > 0);
        for (int i = 0; i < keys.size(); i++) {
            Zoning.Size kind = i % 2 == 0 ? Zoning.Size.SHARE : Zoning.Size.KM2;
            city.setZone(keys.get(i), kind, (kind == Zoning.Size.SHARE ? 1 : dryKm2) * .01 / keys.size(), Zoning.MAX_PRICE_SHARE);
        }
        sweep.indexedDialCrossesASave(PolicyDial.ZONE_SIZE_KEYS, city, keys,
                (g, key) -> g.getZoning().zone(key).size(),
                (key, size) -> city.setZone(key, zoning.zone(key).kind(), size, zoning.zone(key).dialShare()), i -> {
                    double share = Zoning.MAX_SIZE_SHARE * (i + 1) / (2 * keys.size() * (keys.size() + 1));
                    return zoning.zone(keys.get(i)).kind() == Zoning.Size.SHARE ? share : dryKm2 * share;
                });
        sweep.indexedDialCrossesASave(PolicyDial.ZONE_PRICE_KEYS, city, keys,
                (g, key) -> g.getZoning().zone(key).dialShare(),
                (key, price) -> city.setZone(key, zoning.zone(key).kind(), zoning.zone(key).size(), price),
                i -> Zoning.MAX_PRICE_SHARE * (i + 1) / (keys.size() + 1));
        double currentDryKm2 = LandManager.km2(city.getLandManager().getLinkedOwnedSqFt());
        sweep.indexedDialCrossesASave(PolicyDial.ZONE_UNIT_KEYS, city, keys,
                (g, key) -> g.getZoning().zone(key).kind(), (key, kind) -> {
                    Zoning.Zone zone = zoning.zone(key);
                    double size = kind == Zoning.Size.KM2 ? zone.size() * currentDryKm2 : zone.size() / currentDryKm2;
                    city.setZone(key, kind, size, zone.dialShare());
                }, i -> i % 2 == 0 ? Zoning.Size.KM2 : Zoning.Size.SHARE);
        // Only Agriculture can be a farmland reserve, exercised by FARMLAND_RESERVE above.
        sweep.indexedDialCrossesASave(PolicyDial.ZONE_REMOVAL_KEYS, city, keys,
                (g, key) -> g.getZoning().zone(key) != null, (key, present) -> city.removeZone(key), i -> false);
    }


    private static void otherBudgetPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException {
        Game city = policySaveBranch(source, "budget");
        if (city == null) return;
        LabourMarket wages = city.getLabourMarket();
        DebtManager debt = city.getDebtManager();
        sweep.policyDialCrossesASave(PolicyDial.WAGE_TIE_SHARE, city, g -> g.getLabourMarket().getTieShare(),
                () -> city.setFloorTie(wages.getFloorTie(), LabourMarket.MIN_TIE_SHARE));
        sweep.policyDialCrossesASave(PolicyDial.AUTOPILOT, city, g -> g.getDebtManager().isAutopilot(),
                () -> debt.setAutopilot(!debt.isAutopilot()));
        sweep.policyDialCrossesASave(PolicyDial.INFLATION_TARGET, city, g -> g.getDebtManager().getInflationTarget(),
                () -> debt.setInflationTarget(DebtManager.DEFAULT_INFLATION_TARGET * 2));
        sweep.policyDialCrossesASave(PolicyDial.STRICTNESS, city, g -> g.getDebtManager().getStrictness(),
                () -> debt.setStrictness(DebtManager.Strictness.STRICT));
        sweep.policyDialCrossesASave(PolicyDial.POLICY_AIM, city, g -> g.getDebtManager().getAim(),
                () -> debt.setAim(DebtManager.Aim.MIX));
        sweep.policyDialCrossesASave(PolicyDial.ROLLOVER_MODE, city, Game::getRolloverMode,
                () -> city.setRolloverMode(Rollover.Mode.TWELVE_MONTH_BILL));
        sweep.policyDialCrossesASave(PolicyDial.ROLLOVER_CAP, city, Game::getRolloverCap,
                () -> city.setRolloverCap(Auction.Cap.FILL));
        sweep.policyDialCrossesASave(PolicyDial.RESCUE_MODE, city, Game::getRescueMode,
                () -> city.setRescueMode(city.getRescueMode() == TreasuryFund.RescueMode.BUTTON
                        ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON));

        // These three saved arrays are defined by their own enums.
        // The auction-share control opens once the city allows direct purchases.
        HoldingsRules holdings = city.getCentralBank().holdingsRules();
        sweep.policyDialCrossesASave(HoldingsRules.Dial.DIRECT_PURCHASES, city,
                g -> g.getCentralBank().holdingsRules().directPurchasesAllowed(),
                () -> holdings.set(HoldingsRules.Dial.DIRECT_PURCHASES, HoldingsRules.LAW_ON));
        for (HoldingsRules.Dial dial : HoldingsRules.Dial.values()) {
            if (dial == HoldingsRules.Dial.DIRECT_PURCHASES) continue;
            sweep.policyDialCrossesASave(dial, city, g -> g.getCentralBank().holdingsRules().get(dial),
                    () -> holdings.set(dial, otherDialValue(holdings.get(dial), dial.min, dial.max, dial.step)));
        }
        for (BankRules.Dial dial : BankRules.Dial.values()) {
            BankRules rules = city.getBank().rules();
            sweep.policyDialCrossesASave(dial, city, g -> g.getBank().rules().get(dial),
                    () -> rules.set(dial, otherDialValue(rules.get(dial), dial.min, dial.max, dial.step)));
        }
        for (CreditRules.Dial dial : CreditRules.Dial.values()) {
            CreditRules rules = city.getBank().credit();
            sweep.policyDialCrossesASave(dial, city, g -> g.getBank().credit().get(dial),
                    () -> rules.set(dial, otherDialValue(rules.get(dial), dial.min, dial.max, dial.step)));
        }
    }

    private static double otherDialValue(double current, double min, double max, double step) {
        return current + step <= max ? current + step : Math.max(min, current - step);
    }

    private static void currencyPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException {
        Game band = policySaveBranch(source, "band");
        if (band == null) return;
        ForeignAccounts fx = band.getForeignAccounts();
        sweep.policyDialCrossesASave(PolicyDial.CURRENCY_REGIME, band, g -> g.getForeignAccounts().getRegime(),
                () -> band.setCurrencyRegime(ForeignAccounts.Regime.BAND));
        sweep.policyDialCrossesASave(PolicyDial.BAND_CENTRE, band, g -> g.getForeignAccounts().getBandCentre(),
                () -> band.setBand(fx.getBandCentre() * 1.01, fx.getBandSlope(), fx.getBandWidth()));
        sweep.policyDialCrossesASave(PolicyDial.BAND_CRAWL, band, g -> g.getForeignAccounts().getBandSlope(),
                () -> band.setBand(fx.getBandCentre(), ForeignAccounts.MAX_BAND_SLOPE / 5, fx.getBandWidth()));
        sweep.policyDialCrossesASave(PolicyDial.BAND_WIDTH, band, g -> g.getForeignAccounts().getBandWidth(),
                () -> band.setBand(fx.getBandCentre(), fx.getBandSlope(), ForeignAccounts.BAND_WIDTH * 2));
        sweep.policyDialCrossesASave(PolicyDial.EDGE_PAYER, band, g -> g.getForeignAccounts().getEdgePayer(),
                () -> band.setEdgePayer(ForeignAccounts.EdgePayer.TREASURY));
        sweep.policyDialCrossesASave(PolicyDial.RESERVE_MIX, band, g -> g.getForeignAccounts().getReserveMix(),
                () -> fx.setReserveMix(ForeignAccounts.Mix.CHOSEN));
        sweep.policyDialCrossesASave(PolicyDial.RESERVE_SHARES, band,
                g -> Arrays.stream(g.getForeignAccounts().getChosenShares()).boxed().toList(),
                () -> fx.shiftChosen(ForeignAccounts.moneyIndex("GBP"), .05));
        sweep.policyDialCrossesASave(PolicyDial.VAULT_FLOOR_MONTHS, band, g -> g.getVaultFloor().getMonths(),
                () -> band.setVaultFloor(VaultFloor.MONTHS_CHOICES[1], band.getVaultFloor().getShare()));
        sweep.policyDialCrossesASave(PolicyDial.VAULT_FLOOR_SHARE, band, g -> g.getVaultFloor().getShare(),
                () -> band.setVaultFloor(band.getVaultFloor().getMonths(), VaultFloor.SHARE_CHOICES[2]));

        Game peg = policySaveBranch(source, "peg");
        if (peg == null) return;
        ForeignAccounts pegged = peg.getForeignAccounts();
        peg.setCurrencyRegime(ForeignAccounts.Regime.PEG);
        sweep.policyDialCrossesASave(PolicyDial.PEG_ANCHOR, peg, g -> g.getForeignAccounts().getPegAnchorCode(),
                () -> peg.setPegAnchor("GBP"));
        assertEquals("fixture still holds a peg for the parity change", pegged.getRegime(), ForeignAccounts.Regime.PEG);
        sweep.policyDialCrossesASave(PolicyDial.PEG_PARITY, peg, g -> g.getForeignAccounts().getPegPerAnchor(),
                () -> peg.repeg(pegged.getPegPerAnchor() * 1.01));
        assertEquals("fixture still holds a peg for the spread change", pegged.getRegime(), ForeignAccounts.Regime.PEG);
        sweep.policyDialCrossesASave(PolicyDial.PEG_SPREAD, peg, g -> g.getDebtManager().getPegSpread(),
                () -> peg.getDebtManager().setPegSpread(DebtManager.NEUTRAL_RATE / 10));

        Game gold = policySaveBranch(source, "gold");
        if (gold == null) return;
        ForeignAccounts coined = gold.getForeignAccounts();
        quietly(() -> {
            gold.buyForeignCurrency(2 * gold.getGoldBase(), "XAU");
            gold.setCurrencyRegime(ForeignAccounts.Regime.GOLD);
        });
        assertEquals("fixture entered gold for the mint price change", coined.getRegime(), ForeignAccounts.Regime.GOLD);
        sweep.policyDialCrossesASave(PolicyDial.MINT_PRICE, gold, g -> g.getForeignAccounts().getMintPrice(),
                () -> gold.setMintPrice(coined.getMintPrice() * 1.01));
    }

    private static void constructionPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException {
        Game city = policySaveBranch(source, "building");
        if (city == null) return;
        sweep.policyDialCrossesASave(PolicyDial.LAND_PAYMENT_SOURCE, city, Game::isLandPaidFromVault,
                () -> city.setLandPaidFromVault(!city.isLandPaidFromVault()));

        // The farm zone is also the backing state for the reserve.
        String fields = Zoning.RESERVE_SECTOR;
        city.setZone(fields, Zoning.Size.SHARE, .02, Zoning.MAX_PRICE_SHARE);
        sweep.policyDialCrossesASave(PolicyDial.ZONE_SIZE, city, g -> g.getZoning().zone(fields).size(),
                () -> city.setZone(fields, Zoning.Size.SHARE, .04, city.getZoning().zone(fields).dialShare()));
        sweep.policyDialCrossesASave(PolicyDial.ZONE_PRICE, city, g -> g.getZoning().zone(fields).dialShare(),
                () -> city.setZone(fields, Zoning.Size.SHARE, city.getZoning().zone(fields).size(), Zoning.MAX_PRICE_SHARE / 2));
        sweep.policyDialCrossesASave(PolicyDial.FARMLAND_RESERVE, city, g -> g.getZoning().zone(fields).farmland(),
                () -> city.setFarmlandReserve(true));
        sweep.policyDialCrossesASave(PolicyDial.ZONE_SIZE_UNIT, city, g -> g.getZoning().zone(fields).kind(),
                () -> {
                    Zoning.Zone zone = city.getZoning().zone(fields);
                    double dryKm2 = LandManager.km2(city.getLandManager().getLinkedOwnedSqFt());
                    city.setZone(fields, Zoning.Size.KM2, dryKm2 * zone.size(), zone.dialShare());
                });
        sweep.policyDialCrossesASave(PolicyDial.ZONE_REMOVAL, city, g -> g.getZoning().zone(fields) == null,
                () -> city.removeZone(fields));
        sweep.policyDialCrossesASave(PolicyDial.FOREST_KEPT, city, g -> g.getZoning().keptShare(),
                () -> city.setForestLaw(city.getZoning().protectedShare(), .20));
        sweep.policyDialCrossesASave(PolicyDial.FOREST_PROTECTED, city, g -> g.getZoning().protectedShare(),
                () -> city.setForestLaw(.10, city.getZoning().keptShare()));

        AutoBuilder builder = city.getAutoBuilder();
        DecisionLog decisions = city.getDecisions();
        sweep.policyDialCrossesASave(PolicyDial.BUILD_SLACK, city, g -> g.getAutoBuilder().getSlack(),
                () -> builder.setSlack(AutoBuilder.DEFAULT_SLACK + AutoBuilder.STEP, decisions));
        sweep.policyDialCrossesASave(PolicyDial.BUILD_DEBT_LIMIT, city, g -> g.getAutoBuilder().getDebtLimit(),
                () -> builder.setDebtLimit(AutoBuilder.DEFAULT_DEBT_LIMIT - AutoBuilder.DEBT_STEP, decisions));
        sweep.policyDialCrossesASave(PolicyDial.BUILD_FROM_CASH, city, g -> g.getAutoBuilder().isCashAnyway(),
                () -> builder.setCashAnyway(!builder.isCashAnyway(), decisions));
        sweep.policyDialCrossesASave(PolicyDial.BUILD_CAP, city, g -> g.getAutoBuilder().getCap(),
                () -> builder.setCap(Auction.Cap.FILL, decisions));
        sweep.policyDialCrossesASave(PolicyDial.AUTO_BUILD, city, g -> g.getAutoBuilder().isOn(),
                () -> builder.setOn(!builder.isOn(), decisions));

        quietly(() -> city.buildStack(template(city, "Strategic Reserve"), 1, true));
        double oil = city.reserveFillMost() / 10;
        assertTrue("oil reserve fixture has room and cash for crude", oil > 0);
        sweep.policyDialCrossesASave(PolicyDial.OIL_RESERVE_FILL, city, g -> g.getReserve().getFill(),
                () -> city.fillReserve(oil));
        assertTrue("oil reserve fill reached the tank", city.getReserve().getTonnes() > 0);
        sweep.policyDialCrossesASave(PolicyDial.OIL_RESERVE_RELEASE, city, g -> g.getReserve().getRelease(),
                () -> city.releaseReserve(city.getReserve().getTonnes() / 10));
    }

    private static void currencyReformCrossesASave(PolicySaveSweep sweep, Game source) throws IOException {
        Game city = policySaveBranch(source, "reform");
        if (city == null) return;
        var payroll = city.getEconomyManager().taxPayrollForSave();
        assertTrue("reform fixture has a total payroll and staffed wages",
                payroll.total() > 0 && Arrays.stream(payroll.staffed()).anyMatch(wages -> wages > 0));
        double factor = Denomination.FACTORS[1];
        Game back = sweep.policyDialCrossesASave(PolicyDial.CURRENCY_REFORM, city, g -> g.getDenomination().getUnit(),
                () -> {
                    double unitBefore = city.getDenomination().getUnit();
                    assertTrue("the chosen reform was issued", city.reformCurrencyForTest(factor));
                    same("reform installed the chosen unit", city.getDenomination().getUnit(), unitBefore * factor);
                });
        if (back == null) return;
        double scale = 1 / factor;
        var expected = new EconomyManager.TaxPayroll(payroll.total() * scale,
                Arrays.stream(payroll.staffed()).map(wages -> wages * scale).toArray());
        var json = com.google.gson.JsonParser.parseString(Files.readString(city.getGameFiles().saveFile(10))).getAsJsonObject();
        assertTrue("reform wrote the exact scaled total and staffed payroll bases",
                new com.google.gson.Gson().toJsonTree(expected).equals(json.get("taxPayroll")));
    }

    /** Leave the preceding city and its slot alone while a group takes its own path. */
    private static Game policySaveBranch(Game source, String label) throws IOException {
        boolean saved = quietlyGet(() -> source.saveGame(10, label)).ok;
        assertTrue(label + " fork saved its source", saved);
        if (!saved) return null;
        GameFiles files = GameFiles.scratch("policy-save-" + label);
        Path slot = files.saveFile(10);
        Files.createDirectories(slot.getParent());
        Files.copy(source.getGameFiles().saveFile(10), slot);
        Game copy = new Game(files);
        quietly(() -> copy.loadGameSave(10));
        boolean loaded = copy.getLoadFailure() == null && copy.getMonth() == source.getMonth();
        assertTrue(label + " fork opened in the source month", loaded);
        return loaded ? copy : null;
    }

    /** Replay cases matched to their saved keys and slots by PolicySaveInventory. */
    enum PolicyDial {
        FARE, RESEARCH_GRANT, RESEARCH_PRIZE, WAGE_TAX, WAGE_TAX_ZERO, COMBINED_TAX, PROFIT_TAX, SALES_TAX, PROPERTY_TAX,
        WAGE_OFFSET, PROFIT_OFFSET, SALES_OFFSET, PROPERTY_OFFSET, FARMLAND_RELIEF, CPP, PENSION, EI_PREMIUM,
        EI_BENEFIT, HEALTH_PREMIUM, HEALTH_FEE, CARE_FEE_WAIVER, FOOD_ASSISTANCE, FUEL_DUTY, PORT_DUES,
        CAPITAL_GAINS_INCLUSION, STUDENT_GRANT_BASIS, STUDENT_GRANT_AMOUNT, STUDENT_LOAN_RATE,
        COLLEGE_TUITION, ALL_TUITION, TUITION_SUBSIDY, SECTOR_SUPPORT, MINIMUM_WAGE, WAGE_FLOOR_INDEX,
        WAGE_FLOOR_ADJUSTMENT, FUND_PAY_IN, FUND_DRAW, FUND_DRAW_RULE, POLICY_RATE, CENTRAL_BANK_HOLDINGS,
        CENTRAL_BANK_ADVANCES,
        WAGE_TIE_SHARE, AUTOPILOT, INFLATION_TARGET, STRICTNESS, POLICY_AIM, ROLLOVER_MODE, ROLLOVER_CAP,
        RESCUE_MODE, CURRENCY_REGIME, BAND_CENTRE, BAND_CRAWL, BAND_WIDTH, EDGE_PAYER, RESERVE_MIX,
        RESERVE_SHARES, VAULT_FLOOR_MONTHS, VAULT_FLOOR_SHARE, PEG_ANCHOR, PEG_PARITY, PEG_SPREAD,
        MINT_PRICE, LAND_PAYMENT_SOURCE, ZONE_SIZE, ZONE_PRICE, FARMLAND_RESERVE, ZONE_SIZE_UNIT, ZONE_REMOVAL,
        FOREST_KEPT, FOREST_PROTECTED, BUILD_SLACK, BUILD_DEBT_LIMIT, BUILD_FROM_CASH, BUILD_CAP, AUTO_BUILD,
        OIL_RESERVE_FILL, OIL_RESERVE_RELEASE, CURRENCY_REFORM,
        RESEARCH_GRANT_KEYS, RESEARCH_PRIZE_KEYS, WAGE_OFFSET_KEYS, PROFIT_OFFSET_KEYS, SALES_OFFSET_KEYS,
        PROPERTY_OFFSET_KEYS, SCHOOL_TUITION_KEYS, SECTOR_SUPPORT_KEYS, ZONE_SIZE_KEYS, ZONE_PRICE_KEYS,
        ZONE_UNIT_KEYS, ZONE_REMOVAL_KEYS;

        String label() {
            return switch (this) {
                case CPP -> "CPP";
                case EI_PREMIUM -> "EI premium";
                case EI_BENEFIT -> "EI benefit";
                default -> name().toLowerCase(Locale.ROOT).replace('_', ' ');
            };
        }
    }

    /** A removed call is a failure even when every remaining replay matches. */
    private static final class PolicySaveSweep {
        private final LinkedHashSet<Enum<?>> remaining = new LinkedHashSet<>();

        PolicySaveSweep() {
            remaining.addAll(List.of(PolicyDial.values()));
            remaining.addAll(List.of(HoldingsRules.Dial.values()));
            remaining.addAll(List.of(BankRules.Dial.values()));
            remaining.addAll(List.of(CreditRules.Dial.values()));
        }

        Game taxDialCrossesASave(PolicyDial dial, Game live, Function<TaxPolicy, ?> read, Consumer<TaxPolicy> move) {
            return policyDialCrossesASave(dial, live, g -> read.apply(g.getEconomyManager().getTaxPolicy()),
                    () -> move.accept(live.getEconomyManager().getTaxPolicy()));
        }

        Game policyDialCrossesASave(Enum<?> dial, Game live, Function<Game, ?> read, Runnable move) {
            String label = dial instanceof PolicyDial policy ? policy.label()
                    : dial.getDeclaringClass().getEnclosingClass().getSimpleName() + " " + dial.name();
            int before = fails;
            Game back = SaveFileCheck.policyDialCrossesASave(label, live, read, move, dial == PolicyDial.CURRENCY_REFORM);
            if (back != null) recordReplay(dial, label, before);
            return back;
        }

        <K, V> Game indexedDialCrossesASave(PolicyDial dial, Game live, List<K> keys, BiFunction<Game, K, V> read,
                                           BiConsumer<K, V> set, IntFunction<V> target) {
            Function<Game, List<V>> settings = g -> keys.stream().map(key -> read.apply(g, key)).toList();
            return policyDialCrossesASave(dial, live, settings, () -> {
                List<V> prior = settings.apply(live);
                List<V> wanted = new java.util.ArrayList<>();
                for (int i = 0; i < keys.size(); i++) {
                    V value = target.apply(i);
                    wanted.add(value);
                    set.accept(keys.get(i), value);
                }
                List<V> changed = settings.apply(live);
                assertEquals(dial.label() + " set the specified values", changed, wanted);
                for (int i = 0; i < keys.size(); i++) {
                    assertTrue(dial.label() + " " + keys.get(i) + " moved", !Objects.equals(prior.get(i), changed.get(i)));
                }
            });
        }

        void sectorSupportKeysCrossASave(Game city) {
            List<String> keys = city.getSectors().all().stream().map(Sector::key).toList();
            Function<Game, List<Boolean>> settings = g -> keys.stream().map(g::isAutoSubsidised).toList();
            LinkedHashSet<String> moved = new LinkedHashSet<>();
            PolicyDial dial = PolicyDial.SECTOR_SUPPORT_KEYS;
            int before = fails;
            // Across these saves each toggle has the unique nonzero bit pattern of its index plus one.
            for (int mask = 1; mask <= keys.size(); mask *= 2) {
                int bit = mask;
                String label = dial.label() + " bit " + bit;
                Game back = SaveFileCheck.policyDialCrossesASave(label, city, settings, () -> {
                    List<Boolean> prior = settings.apply(city);
                    List<Boolean> wanted = new java.util.ArrayList<>();
                    for (int i = 0; i < keys.size(); i++) {
                        boolean on = ((i + 1) & bit) != 0;
                        wanted.add(on);
                        city.setAutoSubsidised(keys.get(i), on);
                    }
                    List<Boolean> changed = settings.apply(city);
                    assertEquals(label + " set the specified values", changed, wanted);
                    for (int i = 0; i < keys.size(); i++) {
                        if (!prior.get(i).equals(changed.get(i))) moved.add(keys.get(i));
                    }
                }, false);
                if (back == null) return;
            }
            assertEquals(dial.label() + " each sector moved", moved, new LinkedHashSet<>(keys));
            recordReplay(dial, dial.label(), before);
        }

        private void recordReplay(Enum<?> dial, String label, int before) {
            if (fails == before) assertTrue(label + " swept once", remaining.remove(dial));
        }

        void complete(DataSave saved) {
            assertTrue("every saved policy replayed; missing " + remaining, remaining.isEmpty());
            assertTrue("a par save carries unit and reform count", saved.getDenomination().length == 2);
            PolicySaveInventory.check(saved, remaining);
            Denomination local = new Denomination();
            local.foundAt(60);
            DataSave offPar = saved.snapshot();
            offPar.setDenomination(local.toSaveArray());
            assertTrue("a non-par save also carries its opening quote", offPar.getDenomination().length == 3
                    && Denomination.foundingRate(offPar.getDenomination()) == 60);
            PolicySaveInventory.check(offPar, remaining);
        }
    }

    private static boolean payingTransitWithRoom(Game city) {
        InfrastructureManager roads = city.getInfrastructureManager();
        return city.getEconomyManager().getTransitFares() > 0 && roads.getCaptiveRiders() > 0
                && roads.getChoiceRiders() > 0 && roads.getDrivers() > 0 && roads.ridersAt(0) > roads.getTransitRiders();
    }

    private static void savedTransitFares(Game live, double paid, double chargedDial, double[] pricedMarket) throws IOException {
        GameFiles current = live.getGameFiles();
        var gson = new com.google.gson.Gson();
        var json = com.google.gson.JsonParser.parseString(Files.readString(current.saveFile(10))).getAsJsonObject();
        var fare = json.remove("transitFares");
        var dial = json.remove("appliedFare");
        assertTrue("fare save wrote the paid receipts and applied fare exactly",
                fare != null && dial != null && paid > 0 && chargedDial > 0
                        && Double.compare(fare.getAsDouble(), paid) == 0 && Double.compare(dial.getAsDouble(), chargedDial) == 0);

        // This synthetic pre-MKT1 save has the free policy and lacks the applied fare and these completed flows.
        json.addProperty("saveFormat", 68);
        String version = "0.9.336";
        json.addProperty("gameVersion", version);
        // Format 68 stored notice lines as strings, which today's MoneyText cannot bind.
        json.add("notices", com.google.gson.JsonParser.parseString("""
                [{"key":"transit","title":"Bus fares","body":["Bus fares paid this month."],"raised":1}]
                """));
        for (String field : List.of("interestBooked", "studentLoansLent", "studentLoansRepaid", "studentLoansWrittenOff",
                "fedByAssistance", "handOnWageTaxPerTier", "taxPayroll")) json.remove(field);
        assertTrue("the pre-MKT1 save still carries the priced market and a debt book",
                gson.toJsonTree(pricedMarket).equals(json.get("debtMarket"))
                        && !json.getAsJsonArray("debts").isEmpty());
        GameFiles files = GameFiles.scratch("savefile-format68-paid-then-free");
        Files.createDirectories(files.savesDirectory());
        byte[] save = gson.toJson(json).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Files.write(files.saveFile(10), save);
        byte[] history = Files.readAllBytes(current.historyFile(10));
        Files.write(files.historyFile(10), history);

        SaveHeader header = files.readHeader(10);
        assertTrue("fixture: the pre-MKT1 format68 save remains an older, unloadable header below the floor",
                header != null && header.getSaveFormat() == 68 && header.getSaveFormat() < GameVersion.OLDEST_LOADABLE_FORMAT
                        && version.equals(header.getGameVersion()) && header.isNoLongerReadable() && !header.isFromNewerBuild()
                        && !files.slotIsEmpty(10) && !files.slotIsUnreadable(10) && !files.slotIsLoadable(10));
        Game legacy = new Game(files);
        PrintStream out = System.out;
        var said = new java.io.ByteArrayOutputStream();
        System.setOut(new PrintStream(said, true, java.nio.charset.StandardCharsets.UTF_8));
        try { legacy.loadGameSave(10); } finally { System.setOut(out); }
        assertTrue("the pre-MKT1 format68 save is refused without applying it or rewriting either file",
                refusedAtTheFloor(files, 10, legacy, save)
                        && Arrays.equals(history, Files.readAllBytes(files.historyFile(10))));
        String log = said.toString(java.nio.charset.StandardCharsets.UTF_8);
        assertTrue("the format-68 refusal log names the slot, saved build and readable formats",
                log.contains(GameFiles.slotLabel(10)) && log.contains(GameVersion.noLongerReadable(version))
                        && log.contains("save format 68")
                        && log.contains("reads formats " + GameVersion.OLDEST_LOADABLE_FORMAT + " to " + GameVersion.SAVE_FORMAT));
    }

    private static void zeroWageTaxCrossesASave(PolicySaveSweep sweep, Game source) throws IOException {
        Game city = policySaveBranch(source, "zero wage tax");
        if (city == null) return;
        EconomyManager economy = city.getEconomyManager();
        TaxPolicy policy = economy.getTaxPolicy();
        double rate = policy.getWageTaxRate();
        double levy = economy.getWageTax();
        assertTrue("zero wage tax fixture has a paid levy and no band offsets",
                rate > 0 && levy > 0 && Arrays.stream(WageBand.values()).allMatch(band -> policy.getWageOffset(band) == 0));
        EconomyManager struck = source.getEconomyManager();
        double[] levyPerTier = struck.getTaxPolicy().wageTaxPerTier(struck.getStaffedWagePerType(), null);
        Game back = sweep.taxDialCrossesASave(PolicyDial.WAGE_TAX_ZERO, city, TaxPolicy::getWageTaxRate,
                p -> p.setWageTaxRate(0));
        settledWageTax("zero wage tax uninterrupted", city, levy);
        if (back != null) {
            settledWageTax("zero wage tax reloaded", back, levy);
            var json = com.google.gson.JsonParser.parseString(Files.readString(city.getGameFiles().saveFile(10))).getAsJsonObject();
            assertTrue("zero wage tax save kept the exact struck pay-tier levy",
                    new com.google.gson.Gson().toJsonTree(levyPerTier).equals(json.get("handOnWageTaxPerTier")));
        }
        policy.setWageTaxRate(rate);
        same("zero wage tax fixture restored the positive rate", policy.getWageTaxRate(), rate);
    }

    private static void settledWageTax(String label, Game city, double levy) {
        HouseholdAccounts households = city.getHouseholds();
        same(label + " settlement aggregate charged the recorded levy", households.getWageTax(), levy);
        same(label + " settlement row taxes charged the recorded levy", wageTaxOnRows(households), levy);
        same(label + " raised no new wage tax", city.getEconomyManager().getWageTax(), 0);
    }

    private static double wageTaxOnRows(HouseholdAccounts households) {
        double total = 0;
        for (int row = 0; row < Household.ROWS; row++) total += households.getRowTax(row);
        return total;
    }

    private static double tuitionGrantAt(Game city, Function<EducationType, Double> scale) {
        Education school = city.getEducation();
        double tuition = 0;
        for (EducationType kind : EducationType.values()) {
            if (kind.isAdult()) tuition += school.studentBody(kind) * (school.feeAtOne(kind) * scale.apply(kind));
        }
        Expectations levels = city.getExpectations();
        // The press re-strikes the tuition table at the expected level before paying grants.
        double restruckTuition = tuition * levels.getExpectedLevel() / levels.getStruckLevel();
        TaxPolicy policy = city.getEconomyManager().getTaxPolicy();
        return TaxPolicy.grantBill(policy.getGrantBasis(), policy.getGrantAmount(),
                city.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT), 0, 1, 0, restruckTuition);
    }

    private static void assertTuitionGrant(String label, Game live, Game back, double expected) {
        assertTrue(label + " has a positive grant at the new terms", expected > 0);
        same(label + " grant paid at the new terms", live.getEconomyManager().getNationalAccounts().getStudentGrants(), expected);
        if (back != null) same(label + " grant paid at the new terms after reload",
                back.getEconomyManager().getNationalAccounts().getStudentGrants(), expected);
    }

    private static double[] transitSplit(Game city) {
        InfrastructureManager roads = city.getInfrastructureManager();
        return new double[] {roads.getCaptiveRiders(), roads.getChoiceRiders(), roads.getDrivers()};
    }

    private static double policyBillAsk(Game city) {
        return Math.max(city.getEconomyManager().getMonthGdp() * .05, policyBillRounding(city));
    }

    private static double policyBillRounding(Game city) {
        return city.getDenomination().money(100 * PriceLevel.FACTOR);
    }

    /** Change one dial between presses, then compare the completed books and the next press with the live city. */
    private static Game policyDialCrossesASave(String dial, Game live, Function<Game, ?> read, Runnable move, boolean reform) {
        NationalAccounts books = live.getEconomyManager().getNationalAccounts();
        double[] completed = books.governmentToSave();
        double originalUnit = live.getDenomination().getUnit();
        Object prior = read.apply(live);
        move.run();
        Object changed = read.apply(live);
        assertTrue(dial + " moved", !Objects.equals(prior, changed));
        double unit = live.getDenomination().getUnit();
        if (reform) {
            // Re-express the completed snapshot in the new unit, including its mixed custody fields.
            NationalAccounts scaled = new NationalAccounts();
            scaled.restoreGovernment(completed);
            scaled.redenominate(originalUnit / unit);
            completed = scaled.governmentToSave();
        } else if (originalUnit != unit) {
            assertEquals(dial + " kept its currency unit", unit, originalUnit);
        }
        assertTrue(dial + " left the completed government snapshot alone", Arrays.equals(completed, books.governmentToSave()));

        boolean saved = quietlyGet(() -> live.saveGame(10, dial)).ok;
        assertTrue(dial + " saved between presses", saved);
        if (!saved) return null;
        Game back = new Game(live.getGameFiles());
        quietly(() -> back.loadGameSave(10));
        boolean loaded = back.getLoadFailure() == null && back.getMonth() == live.getMonth();
        assertTrue(dial + " reloaded in the same month", loaded);
        if (!loaded) return null;
        assertEquals(dial + " restored the new dial", read.apply(back), changed);
        assertTrue(dial + " restored the completed government snapshot",
                Arrays.equals(completed, back.getEconomyManager().getNationalAccounts().governmentToSave()));

        samePolicyBooks(dial + " completed", back, live);
        if (reform) {
            var savedPayroll = live.getEconomyManager().taxPayrollForSave();
            var loadedPayroll = back.getEconomyManager().taxPayrollForSave();
            assertTrue("reform restored both payroll bases exactly before settlement",
                    Double.compare(loadedPayroll.total(), savedPayroll.total()) == 0
                            && Arrays.equals(loadedPayroll.staffed(), savedPayroll.staffed()));
            assertTrue("reform load prices the market from the current payroll dials",
                    Double.compare(back.getDebtManager().getMonthlyTaxRevenue(), back.getEconomyManager().getTaxIncomeNow()) == 0);
        }
        double ask = policyBillAsk(live), rounding = policyBillRounding(live);
        DebtQuote want = quietlyGet(() -> live.quoteTBill(ask, 6, rounding));
        DebtQuote got = quietlyGet(() -> back.quoteTBill(ask, 6, rounding));
        boolean placed = !want.isEmpty() && !got.isEmpty();
        assertTrue(dial + " quotes a nonempty bill", placed);
        if (!placed) System.out.printf("     requested %s at %s; proceeds live %s, reloaded %s%n",
                ask, want.rateBefore(), want.cashReceived(), got.cashReceived());
        boolean sameQuote = got.equals(want);
        assertTrue(dial + " bill quote, before rate and all terms exactly", sameQuote);
        if (!sameQuote) {
            System.out.printf("     rates %s -> %s against %s -> %s, face %s against %s%n",
                    got.rateBefore(), got.marketRate(), want.rateBefore(), want.marketRate(),
                    got.faceValue(), want.faceValue());
        }

        assertEquals(dial + " uninterrupted settlement advanced", quietlyGet(() -> live.simulateMonths(1)), 1);
        assertEquals(dial + " reloaded settlement advanced", quietlyGet(() -> back.simulateMonths(1)), 1);
        samePolicyBooks(dial + " settled", back, live);
        return back;
    }

    private static void samePolicyBooks(String label, Game got, Game want) {
        EconomyManager gotEconomy = got.getEconomyManager(), wantEconomy = want.getEconomyManager();
        NationalAccounts back = gotEconomy.getNationalAccounts(), live = wantEconomy.getNationalAccounts();
        samePolicyAmounts(label + " revenue lines", BudgetLines.REVENUE, BudgetLines.revenueAmounts(back), BudgetLines.revenueAmounts(live));
        samePolicyAmounts(label + " spending lines", BudgetLines.SPENDING, BudgetLines.spendingAmounts(back), BudgetLines.spendingAmounts(live));
        samePolicyAmounts(label + " treasury and household amounts", List.of("revenue", "expenses", "interest booked", "standing coupon", "fares struck",
                        "subsidies paid", "unpaid fees", "student interest", "student loans lent", "student loans repaid",
                        "student loans written off", "food assistance paid", "fed by assistance", "household fares",
                        "household health premiums", "household CPP", "household EI premiums", "household disposable income",
                        "household savings", "treasury surplus", "treasury cash"),
                policyAmounts(got), policyAmounts(want));
        HouseholdAccounts reloaded = got.getHouseholds(), uninterrupted = want.getHouseholds();
        same(label + " reloaded row wage taxes add to the aggregate", wageTaxOnRows(reloaded), reloaded.getWageTax());
        same(label + " uninterrupted row wage taxes add to the aggregate", wageTaxOnRows(uninterrupted), uninterrupted.getWageTax());
        assertTrue(label + " captive riders, choice riders and drivers",
                Arrays.equals(transitSplit(got), transitSplit(want)));
    }

    private static List<Double> policyAmounts(Game city) {
        EconomyManager e = city.getEconomyManager();
        NationalAccounts accounts = e.getNationalAccounts();
        HouseholdAccounts households = city.getHouseholds();
        return List.of(accounts.getTotalRevenue(), accounts.getTotalExpenses(), city.getDebtManager().getInterestBooked(),
                city.getDebtManager().getMonthlyCoupon(), e.getTransitFares(), e.getSubsidiesPaid(),
                city.getFeesUnpaidToCity(), city.getStudentLoanInterest(), city.getStudentLoansLent(),
                city.getStudentLoansRepaid(), city.getStudentLoansWrittenOff(), city.getHouseholdBalance().getFoodAssistancePaid(),
                city.getHouseholdBalance().getFedByAssistance(), households.getFares(), households.getHealthPremiums(),
                households.getContributions(), households.getEiPremiums(), households.getDisposableIncome(),
                city.getHouseholdBalance().totalSavings(), city.getTreasurySurplus(), city.getCash());
    }

    private static void samePolicyAmounts(String label, List<String> names, List<Double> got, List<Double> want) {
        boolean matched = true;
        for (int i = 0; i < names.size(); i++) {
            if (!(Math.abs(got.get(i) - want.get(i)) < 1e-9)) {
                matched = false;
                System.out.printf("     %s %s: %,.9f != %,.9f%n", label, names.get(i), got.get(i), want.get(i));
            }
        }
        assertTrue(label + " match", matched);
    }

    /** A policy change after the strike must leave the completed month's payroll intact through a save and its settlement. */
    static void payrollDeductionsCrossASave() {
        System.out.println("--- payroll deductions survive a save between a rate change and settlement ---");
        Game live = new Game(GameFiles.scratch("savefile-payroll"));
        quietly(() -> live.newGame(Founding.defaults()));
        EconomyManager economy = live.getEconomyManager();
        TaxPolicy policy = economy.getTaxPolicy();
        policy.setHealthPremiumRate(0);
        policy.setContributionRate(0);
        policy.setEiPremiumRate(0);
        assertEquals("two months of payroll before changing the dials", quietlyGet(() -> live.simulateMonths(2)), 2);

        policy.setHealthPremiumRate(TaxPolicy.MAX_HEALTH_PREMIUM);
        payrollDeductionCrossesASave("health premium", live);
        assertTrue("the new health premium was collected on the next payroll", economy.getHealthPremiums() > 0);
        policy.setContributionRate(TaxPolicy.MAX_CONTRIBUTION);
        payrollDeductionCrossesASave("CPP", live);
        assertTrue("the new CPP rate raised contributions on the next payroll", economy.getContributions() > 0);
        policy.setEiPremiumRate(TaxPolicy.MAX_EI_PREMIUM);
        payrollDeductionCrossesASave("EI", live);
        assertTrue("the new EI rate raised premiums on the next payroll", economy.getEiPremiums() > 0);
    }

    private static void payrollDeductionCrossesASave(String dial, Game live) {
        EconomyManager economy = live.getEconomyManager();
        NationalAccounts treasury = economy.getNationalAccounts();
        double health = treasury.getHealthPremiums();
        double cpp = treasury.getContributions();
        double ei = treasury.getEiPremiums();
        assertTrue(dial + " fixture has a staffed payroll", economy.getWageBill() > 0);
        boolean saved = quietlyGet(() -> live.saveGame(10, dial)).ok;
        assertTrue(dial + " saved after changing the rate", saved);
        if (!saved) return;
        Game back = new Game(live.getGameFiles());
        quietly(() -> back.loadGameSave(10));
        boolean loaded = back.getLoadFailure() == null && back.getMonth() == live.getMonth();
        assertTrue(dial + " reloaded in the same month", loaded);
        if (!loaded) return;

        EconomyManager restored = back.getEconomyManager();
        NationalAccounts restoredTreasury = restored.getNationalAccounts();
        same(dial + " health collections still in national accounts", restoredTreasury.getHealthPremiums(), health);
        same(dial + " CPP collections still in national accounts", restoredTreasury.getContributions(), cpp);
        same(dial + " EI collections still in national accounts", restoredTreasury.getEiPremiums(), ei);
        same(dial + " health premium still owed out of last month's wages", restored.getHealthPremiums(), health);
        same(dial + " CPP still owed out of last month's wages", restored.getContributions(), cpp);
        same(dial + " EI still owed out of last month's wages", restored.getEiPremiums(), ei);

        assertEquals(dial + " uninterrupted settlement advanced", quietlyGet(() -> live.simulateMonths(1)), 1);
        assertEquals(dial + " reloaded settlement advanced", quietlyGet(() -> back.simulateMonths(1)), 1);
        HouseholdAccounts settled = back.getHouseholds();
        same(dial + " settlement took the recorded health premium", settled.getHealthPremiums(), health);
        same(dial + " settlement took the recorded CPP contribution", settled.getContributions(), cpp);
        same(dial + " settlement took the recorded EI premium", settled.getEiPremiums(), ei);
        same(dial + " settlement leaves the same household disposable income",
                settled.getDisposableIncome(), live.getHouseholds().getDisposableIncome());
        same(dial + " settlement leaves the same household savings",
                back.getHouseholdBalance().totalSavings(), live.getHouseholdBalance().totalSavings());
        same(dial + " settlement leaves the same treasury cash", back.getCash(), live.getCash());
    }

    /** Exact native .188 bytes, shared with HC1; no current JSON is converted. */
    static byte[] native60Bytes(String name) throws IOException {
        return nativeFixtureBytes("hc1-format60", name);
    }

    /** BKH1: the full loader, including a warm game, carries the bank's capital plan and its next native closes. */
    static void bankHoldCrossesASave() throws IOException {
        System.out.println("--- BKH1. a Game save in the middle of a capital plan resumes every bit, cold and warm; an old one starts from its own books ---");
        Game live = BankStanceCheck.nativeCity("save-live");
        Bank bank = live.getBank();
        BankStanceCheck.lateUnderClose(live);
        assertTrue("fixture: a native close starts the plan and its pending offer",
                bank.equity() > 0 && bank.equity() < bank.minimumEquity()
                        && bank.payoutStance() == Bank.Payout.UNDER_MINIMUM && live.isPreferredOfferPending());
        assertTrue("the save under the minimum succeeds", quietlyGet(() -> live.saveGame(HAND_SLOT, "bank under")).ok);
        live.awaitSaves();
        byte[] savedUnder = Files.readAllBytes(live.getGameFiles().saveFile(HAND_SLOT));
        byte[] historyUnder = Files.readAllBytes(live.getGameFiles().historyFile(HAND_SLOT));
        int adequate = Bank.RESTORATION_MONTHS / 3;
        for (int i = 0; i < adequate; i++) BankStanceCheck.adequateNativeClose(live);
        assertTrue("fixture: the save is in the middle of a held plan, above target, with its offer still pending",
                bank.equity() > bank.targetEquity() && bank.payoutStance() == Bank.Payout.UNDER_MINIMUM
                        && bank.adequateCapitalMonths() == adequate && live.isPreferredOfferPending());
        assertTrue("the mid-hold Game save succeeds", quietlyGet(() -> live.saveGame(HAND_SLOT, "bank hold")).ok);
        live.awaitSaves();
        byte[] saved = Files.readAllBytes(live.getGameFiles().saveFile(HAND_SLOT));
        byte[] history = Files.readAllBytes(live.getGameFiles().historyFile(HAND_SLOT));
        double[] decision = bank.capitalRecordToSave();
        assertTrue("the saved capital record carries the plan's three after what it was",
                decision.length == Bank.CAPITAL_RECORD + 3 && decision[Bank.CAPITAL_RECORD] == 1
                        && decision[Bank.CAPITAL_RECORD + 1] == adequate && decision[Bank.CAPITAL_RECORD + 2] == live.getMonth());

        Game cold = new Game(GameFiles.scratch("bank-hold-cold"));
        Game warm = BankStanceCheck.nativeCity("save-warm");
        assertTrue("fixture: the warm destination has a different month's decision before loading",
                !java.util.Arrays.equals(warm.getBank().capitalRecordToSave(), decision));
        for (Game twin : new Game[] { cold, warm }) {
            copyBankSave(live, twin);
            quietly(() -> twin.loadGameSave(HAND_SLOT));
            rememberBranchSource(twin, HAND_SLOT);
            assertTrue("cold/warm full Game load preserves every capital-record bit and the pending offer",
                    twin.getLoadFailure() == null && java.util.Arrays.equals(decision, twin.getBank().capitalRecordToSave())
                            && twin.isPreferredOfferPending() && twin.getBank().adequateCapitalMonths() == adequate);
            handStandsAs("bank-hold-" + (twin == cold ? "cold" : "warm"), live, twin, twin == warm);
        }
        for (int close = adequate + 1; close <= Bank.RESTORATION_MONTHS + 1; close++) {
            for (Game g : new Game[] { live, cold, warm }) BankStanceCheck.adequateNativeClose(g);
            for (Game twin : new Game[] { cold, warm }) {
                String at = "bank hold native close " + close + (twin == cold ? " cold" : " warm");
                assertTrue(at + ": every saved decision bit matches uninterrupted play",
                        java.util.Arrays.equals(bank.capitalRecordToSave(), twin.getBank().capitalRecordToSave()));
                assertTrue(at + ": every money pool matches uninterrupted play to the bit",
                        java.util.Arrays.equals(MoneyAudit.pools(live), MoneyAudit.pools(twin)));
                handStandsAs(at, live, twin, twin == warm);
            }
            assertTrue("the native resumed plan releases and cancels its pending offer on exactly close " + close,
                    close < Bank.RESTORATION_MONTHS
                            ? bank.payoutStance() == Bank.Payout.UNDER_MINIMUM && live.isPreferredOfferPending()
                            : bank.payoutStance() != Bank.Payout.UNDER_MINIMUM && !live.isPreferredOfferPending());
        }

        // An old save is this one without the plan's three: over its target it starts none, under its minimum one of its own.
        for (boolean under : new boolean[] { false, true }) {
            com.google.gson.JsonObject legacy = com.google.gson.JsonParser.parseString(new String(under ? savedUnder : saved,
                    java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            com.google.gson.JsonArray oldRecord = legacy.getAsJsonArray("bankCapitalRecord");
            while (oldRecord.size() > Bank.CAPITAL_RECORD) oldRecord.remove(oldRecord.size() - 1);
            Game warmOld = BankStanceCheck.nativeCity("save-legacy-warm-" + under);
            if (!under) BankStanceCheck.lateUnderClose(warmOld);
            assertTrue("fixture: the old save is loaded over a city whose bank is " + (under ? "off" : "on") + " a plan", warmOld.getBank().onCapitalPlan() == !under);
            copyBankSave(live, warmOld);
            Files.writeString(warmOld.getGameFiles().saveFile(HAND_SLOT), legacy.toString());
            Files.write(warmOld.getGameFiles().historyFile(HAND_SLOT), under ? historyUnder : history);
            quietly(() -> warmOld.loadGameSave(HAND_SLOT));
            Bank old = warmOld.getBank();
            assertTrue("an old save loads, no format bumped, its plan its own equity's (" + (under ? "under its minimum" : "over its target") + ")",
                    warmOld.getLoadFailure() == null && legacy.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT
                            && (under ? old.equity() < old.minimumEquity() : old.equity() > old.targetEquity())
                            && old.onCapitalPlan() == under && old.adequateCapitalMonths() == 0);
            double[] initialized = old.capitalRecordToSave();
            assertTrue("...the plan's three written at the saved month", initialized[Bank.CAPITAL_RECORD] == (under ? 1 : 0)
                    && initialized[Bank.CAPITAL_RECORD + 1] == 0 && initialized[Bank.CAPITAL_RECORD + 2] == warmOld.getMonth());
            boolean kept = true;
            for (int k = 0; k < Bank.CAPITAL_RECORD; k++) kept &= initialized[k] == oldRecord.get(k).getAsDouble();
            assertTrue("...and the record before them to the bit", kept);
            BankStanceCheck.adequateNativeClose(warmOld);
            assertTrue("...its first close over the target " + (under ? "a month of its plan, the offer standing" : "off any plan, the offer that came with it ended"),
                    under ? old.onCapitalPlan() && old.adequateCapitalMonths() == 1 && warmOld.isPreferredOfferPending()
                            : !old.onCapitalPlan() && !warmOld.isPreferredOfferPending());
        }
    }

    static void copyBankSave(Game from, Game to) throws IOException {
        from.awaitSaves();
        Path target = to.getGameFiles().saveFile(HAND_SLOT).getParent();
        Files.createDirectories(target);
        try (var files = Files.list(from.getGameFiles().saveFile(HAND_SLOT).getParent())) {
            for (Path p : files.filter(Files::isRegularFile).toList())
                Files.copy(p, target.resolve(p.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    static byte[] nativeCardBytes(int format, String name) throws IOException {
        return nativeFixtureBytes("hc1-format" + format, name);
    }

    private static byte[] nativeFixtureBytes(String directory, String name) throws IOException {
        try (var in = SaveFileCheck.class.getResourceAsStream("/fixtures/" + directory + "/" + name + ".json.gz")) {
            if (in == null) throw new IOException("Missing native fixture " + directory + "/" + name);
            try (var zipped = new java.util.zip.GZIPInputStream(in)) { return zipped.readAllBytes(); }
        }
    }

    /** A native .188 record, with the actual 128-slot old cell layout and old history. */
    static boolean nativeCard60Refusal() { return nativeCard60Refusal(false); }

    static boolean nativeCard60Refusal(boolean readPaths) {
        return nativeOldFormatRefusal(readPaths, 60, "0.9.188", "hc1-format60",
                "9e0be412f32e7676190042f3341040a1f07d7b51e6018902cc0b79641808a186",
                "96f979fb5aa13adf36165eb07170410ba9190f2000a553574e982863348637bf");
    }

    /** Native RES2 saves carry housing inventory but no PW5 closing grid costs. */
    static boolean nativeGrid61Refusal(boolean readPaths) {
        return nativeOldFormatRefusal(readPaths, 61, "0.9.189", "pw5-format61",
                "f94833347a6e7bbd16cd151899b7c3984e729e96012a80d948198cf3cf97572a",
                "96f979fb5aa13adf36165eb07170410ba9190f2000a553574e982863348637bf");
    }

    /** Keep HC1's independently captured RES2 pair and its refusal assertion. */
    static boolean nativeCard61Refusal(boolean readPaths) {
        return nativeOldFormatRefusal(readPaths, 61, "0.9.189", "hc1-format61",
                "1d352d140f18d816e3f3f81797ab23805e719677905cf306fb35fee782a464de",
                "96f979fb5aa13adf36165eb07170410ba9190f2000a553574e982863348637bf");
    }

    static byte[] nativeReservePolicyBoundaryBytes(String name) throws IOException {
        return nativeFixtureBytes("crl2-format67", name);
    }

    /** Synthetic header guard fixture only: the scratch city's schema is never presented as a native older save. */
    static byte[] syntheticBoundaryHeaderBytes(String citySaved) {
        var header = com.google.gson.JsonParser.parseString(citySaved).getAsJsonObject();
        header.addProperty("saveFormat", GameVersion.OLDEST_LOADABLE_FORMAT - 1);
        header.addProperty("gameVersion", "synthetic-header-boundary");
        return header.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    static boolean nativeHousingBoundaryRefusal(boolean readPaths) {
        return 66 < GameVersion.OLDEST_LOADABLE_FORMAT
                && nativeHousingFixtureRefusal(62, "0.9.191",
                        "4c2d3ae2e2fd4c4168b24446ab06d0f6db158d0a0b71b0a7018a8a621ba8ad0c",
                        "953d14f3113bf858b73f242370fcdb103fe76d818dcf001a6d4384fc8fa87a87", readPaths)
                && nativeHousingFixtureRefusal(63, "0.9.192",
                        "51f878c2b9bc9a635dfa1d7079cf9eee17615367ccd03c192289cef9e409a00c", "9bacc907f2c0c797e170208f39353ac9ab84d26e744ffb9d094f705c78cc1ad2", readPaths)
                && nativeHousingFixtureRefusal(64, "0.9.196",
                        "5f2c197a1e26cfd33dbd01fc0dbf10ef889ba374c130721071c6f2dca6bd712c",
                        "e86d6f648d9f3b806397bca6c846de2c53f6f02b45867ddfb57f54a072d8662b", readPaths)
                && nativeHousingFixtureRefusal(65, "0.9.198",
                        "be8f72e5c39f0bc2147d63fb44bc84a8bffa1777cf7c3432bf622e4807352082",
                        "3b4339debc58574aa470d3429e8f144f63e202ea509dd999fd4fe9b444919877", readPaths)
                && nativeHousingFixtureRefusal(66, "0.9.201",
                        "43f82bba8e92d69fcb0e26625cd23e494af880643adc4201b204dc1374b35166",
                        "9b7a70fdb88856a31c3b1e7926f51bf127590170ac279ae0d5700162ee033dd8", readPaths);
    }

    /** A native format-67 pair keeps the old CHOSEN ordinal and is refused before either load path applies it. */
    static boolean nativeReservePolicy67Refusal(boolean readPaths) {
        try {
            byte[] save = nativeReservePolicyBoundaryBytes("save"), history = nativeReservePolicyBoundaryBytes("history");
            var old = com.google.gson.JsonParser.parseString(new String(save, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var oldHistory = com.google.gson.JsonParser.parseString(new String(history, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            boolean genuine = 67 < GameVersion.OLDEST_LOADABLE_FORMAT && old.get("saveFormat").getAsInt() == 67
                    && old.get("gameVersion").getAsString().equals("0.9.249")
                    && old.has("housingMarket") && old.has("homePayIndices") && old.has("usedCarTrade")
                    && old.getAsJsonArray("foreignAccounts").get(121).getAsInt() == 3
                    && oldHistory.getAsJsonArray("debtSurveys").size() > 0
                    && java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(save)).equals("86456e3db73e72135fe10aee8b52a8ca74e7e493f1f535b800a304be4af430f1")
                    && java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(history)).equals("f1ba459edab2eb40bf0c268af1cd01e3daec481f89ad5acc240c5049b4f62e7d");
            return genuine && nativePairRefusal(67, "0.9.249", save, history, readPaths);
        } catch (Exception ex) { ex.printStackTrace(); return false; }
    }

    private static boolean nativeHousingFixtureRefusal(int format, String version, String saveHash,
                                                        String historyHash, boolean readPaths) {
        try {
            byte[] save = nativeFixtureBytes("res3-format" + format, "save");
            byte[] history = nativeFixtureBytes("res3-format" + format, "history");
            var old = com.google.gson.JsonParser.parseString(new String(save, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var oldHistory = com.google.gson.JsonParser.parseString(new String(history, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var power = old.getAsJsonObject("powerBooks");
            boolean gridShape = power.has("pendingGridCosts") == (format >= 63)
                    && power.getAsJsonObject("struck").has("gridCosts") == (format >= 63);
            boolean contractPoints = format != 65 || old.getAsJsonArray("contractRecords").asList().stream()
                    .anyMatch(record -> record.getAsJsonObject().has("points")
                            && record.getAsJsonObject().get("points").getAsDouble() > 0);
            boolean genuine = contractPoints && format < GameVersion.OLDEST_LOADABLE_FORMAT && old.get("saveFormat").getAsInt() == format
                    && old.get("gameVersion").getAsString().equals(version) && old.has("housingInventory") && gridShape
                    && !old.has("housingMarket") && !old.has("homePayIndices") && !old.has("usedCarTrade")
                    && !old.has("newCarTrade") && !old.has("populationWageTotals")
                    && !old.has("bankHeldBooks") && !old.has("abroadClaimById")
                    && old.getAsJsonArray("householdCells").size() == old.getAsJsonArray("householdCellKeys").size() * 144 + 3
                    && oldHistory.getAsJsonArray("debtSurveys").size() > 0
                    && java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(save)).equals(saveHash)
                    && java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(history)).equals(historyHash);
            return genuine && nativePairRefusal(format, version, save, history, readPaths);
        } catch (Exception ex) { ex.printStackTrace(); return false; }
    }

    /** HC1's published native card layout still has no PW5 closing grid costs. */
    static boolean nativeGrid62Refusal(boolean readPaths) {
        return nativeOldFormatRefusal(readPaths, 62, "0.9.190", "pw5-format62",
                "c28b7a4c3e30b7cb90686a93e6d3832d33717532cb85ba040d511fbcdd5721a3",
                "c12d06bde4e5844f4c4e260175f5e51f7828b77a126dc610fbb21a6dca712a6b");
    }

    private static boolean nativeOldFormatRefusal(boolean readPaths, int format, String version, String directory,
                                                 String saveHash, String historyHash) {
        try {
            byte[] save = nativeFixtureBytes(directory, "save"), history = nativeFixtureBytes(directory, "history");
            var old = com.google.gson.JsonParser.parseString(new String(save, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var oldHistory = com.google.gson.JsonParser.parseString(new String(history, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            int keys = old.getAsJsonArray("householdCellKeys").size();
            boolean housingShape = old.has("housingInventory") == (format >= 61);
            // The native pre-card records have 128 slots; HC1 adds sixteen.
            boolean cellShape = old.getAsJsonArray("householdCells").size() == keys * (format >= 62 ? 144 : 128) + 3
                    && oldHistory.has("debtSurveys") == (format >= 62);
            boolean genuine = housingShape && cellShape && old.get("saveFormat").getAsInt() == format && old.get("gameVersion").getAsString().equals(version)
                    && oldHistory.getAsJsonArray("month").size() > 0
                    && !old.getAsJsonObject("powerBooks").has("pendingGridCosts")
                    && !old.getAsJsonObject("powerBooks").getAsJsonObject("struck").has("gridCosts")
                    && java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(save))
                            .equals(saveHash)
                    && java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(history))
                            .equals(historyHash);
            return genuine && nativePairRefusal(format, version, save, history, readPaths);
        } catch (Exception ex) { ex.printStackTrace(); return false; }
    }

    private record NativeRefusalCity(GameFiles files, Game running) { }
    private static NativeRefusalCity nativeRefusalCity;

    /** Every refusal must leave the same played city intact; founding its identical nineteen months per old format proved nothing extra. */
    private static NativeRefusalCity nativeRefusalCity() throws Exception {
        if (nativeRefusalCity != null) return nativeRefusalCity;
        Game source = quietlyGet(() -> LongPlaytest.probeCity(GameFiles.scratch("refuse-native"), null));
        GameFiles files = source.getGameFiles();
        if (!source.prepareSaveForChecks(10, "current before native refusals").write().whole())
            throw new IOException("The native refusal city's current save did not land.");
        Game running = new Game(files);
        quietly(() -> running.loadGameSave(10));
        if (running.getLoadFailure() != null || running.getMonth() != source.getMonth())
            throw new IOException("The native refusal city's loaded twin did not load.");
        return nativeRefusalCity = new NativeRefusalCity(files, running);
    }

    /** The same byte, manager, city and history guards for each native previous-layout artifact. */
    private static boolean nativePairRefusal(int format, String version, byte[] save, byte[] history, boolean readPaths) {
        try {
            NativeRefusalCity context = nativeRefusalCity();
            GameFiles files = context.files();
            Game running = context.running();
            if (readPaths) for (int i = 0; i < 3; i++) ReadPathCheck.readEverything(running);
            Files.createDirectories(files.saveFile(10).getParent());
            Files.write(files.saveFile(10), save); Files.write(files.historyFile(10), history);
            Game fresh = new Game(files);
            quietly(() -> fresh.loadGameSave(10));
            boolean floor = refusedAtTheFloor(files, 10, fresh, save)
                    && java.util.Arrays.equals(history, Files.readAllBytes(files.historyFile(10)));
            var gson = new com.google.gson.Gson();
            var before = gson.toJsonTree(running.prepareSaveForChecks(10, "HC1 refusal unchanged").data()).getAsJsonObject();
            String beforeHistory = gson.toJson(running.getHistorySave());
            var historyObject = running.getHistorySave();
            var managers = running.getBuildingManager();
            var economy = running.getEconomyManager();
            var families = running.getFamilies();
            double floorBefore = families.minimumHomesTolerable();
            int month = running.getMonth(); double cash = running.getCash();
            quietly(() -> running.loadGameSave(10));
            if (readPaths) for (int i = 0; i < 3; i++) ReadPathCheck.readEverything(running);
            var after = gson.toJsonTree(running.prepareSaveForChecks(10, "HC1 refusal unchanged").data()).getAsJsonObject();
            boolean untouched = java.util.Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                    && java.util.Arrays.equals(history, Files.readAllBytes(files.historyFile(10)));
            boolean intact = running.getBuildingManager() == managers && running.getEconomyManager() == economy
                    && running.getFamilies() == families && families.minimumHomesTolerable() == floorBefore
                    && running.getHistorySave() == historyObject
                    && running.getMonth() == month && running.getCash() == cash
                    && beforeHistory.equals(gson.toJson(running.getHistorySave())) && jsonDiff(before, after, java.util.Set.of("savedAt", "savePairToken")).isEmpty();
            boolean refused = !files.slotIsLoadable(10) && GameVersion.noLongerReadable(version).equals(running.getLoadFailure());
            if (!(floor && untouched && intact && refused)) System.out.printf("Native%d: floor=%s, bytes=%s, city=%s, refused=%s%n", format, floor, untouched, intact, refused);
            return floor && untouched && intact && refused;
        } catch (Exception ex) { ex.printStackTrace(); return false; }
    }

    /** Two readings that must be the same double, to the bit. */
    static void bits(String label, double actual, double expected) {
        boolean ok = Double.compare(actual, expected) == 0;
        if (!ok) {
            fails++;
            System.out.printf("%-58s FAIL  %s != %s%n", label, actual, expected);
        } else {
            System.out.printf("%-58s OK%n", label);
        }
    }

    /**
     * THE BRAKE'S THRESHOLD THROUGH A SAVE (WG2-R). The brake and the drift act
     * from BRAKE_FROM_MONTH months recorded, and months recorded is the one
     * slot of the migration array a load could read a month out without any
     * other section noticing: nothing asserted brakeApplies(), the jobs' pull
     * or the brake at the threshold, so a load that read 239 as 240 would have
     * passed. Two cities, saved one month short of the threshold and on it,
     * each with its months recorded set through Migration's own restore() to
     * the month before and played one month (the brake bites in that month
     * from the threshold on, so the 240 city saves a month the brake cut), then
     * loaded: the twin reads brakeApplies(), the jobs' pull, the brake and the
     * arrivals as the original has them, to the bit, and so one month on.
     */
    static void brakeThresholdCrossesASave(Path root) throws IOException {
        System.out.println("--- the brake's threshold through a save: months recorded "
                + (Migration.BRAKE_FROM_MONTH - 1) + " and " + Migration.BRAKE_FROM_MONTH + " (WG2-R) ---");
        int tiers = PayTier.values().length;
        int monthsSlot = tiers * Migration.DECLINE_MONTHS + tiers;   // the months recorded: the last slot of the wage history
        // FC2: the town this section was written on is caught in the builders' trap (main: 23.8% out of work, 0.1 arrivals a
        // month), and the 300 Houses were the lever only through it: the foreign crews, always on
        // offer since FC2, take the queue past the threshold and build them, and the town fills (647 people, 612 posts, none
        // out of work, 29.7 arrivals). What this section reads is Migration's months recorded through a save, not the
        // builders, so the town is played as written - the builders' price and the foreign crews off for this section alone,
        // as HoldersCheck has them for its JVM (BuildingManager.buildersShortOn), and back on after it.
        BuildingManager.buildersShortOn = false;
        try {
            for (int n = Migration.BRAKE_FROM_MONTH - 1; n <= Migration.BRAKE_FROM_MONTH; n++) {
                String at = "at " + n + " months recorded: ";
                Game city = new Game(new GameFiles(root.resolve("brake-" + n), root.resolve("no-legacy")));
                city.run();
                city.setCashForTest(Founding.WEALTHY_CASH);
                city.buildStack(template(city, "House"), 300, false);
                city.buildStack(template(city, "Convenience Store"), 6, false);
                city.simulateMonths(40);

                Migration migration = city.getMigration();
                double[] aged = migration.toSaveArray();
                aged[monthsSlot] = n - 1;
                migration.restore(aged);
                city.simulateMonths(1);
                PopulationManager people = city.getPopulationManager();
                System.out.printf("   %s city month: out of work %.4f, brake %.4f, arrivals %,.2f%n",
                        at, people.getUnemploymentRate(), migration.getLastBrake(), migration.getLastArrivals());
                assertTrue(at + "fixture: months recorded are " + n, migration.toSaveArray()[monthsSlot] == n);
                assertTrue(at + "fixture: brakeApplies() is n >= BRAKE_FROM_MONTH",
                        migration.brakeApplies() == (n >= Migration.BRAKE_FROM_MONTH));
                assertTrue(at + "fixture: the city drew people", migration.getLastTarget() > 0);
                // The lever is jobs: 300 houses and 6 shops leave the town far past the healthy share out of work (past the stop, so the
                // brake that bites cuts the arrivals to 0). The month before the threshold, the same town is young and unbraked.
                assertTrue(at + "fixture: out of work past HEALTHY_OUT_OF_WORK, so there is a brake to read",
                        people.getUnemploymentRate() > Migration.HEALTHY_OUT_OF_WORK);
                assertTrue(at + "fixture: the month's brake " + (n >= Migration.BRAKE_FROM_MONTH ? "bit, under 1" : "is 1, the city is young"),
                        n >= Migration.BRAKE_FROM_MONTH ? migration.getLastBrake() < 1 : migration.getLastBrake() == 1);

                assertTrue(at + "saved", city.saveGame(1, "brake").ok);
                Game twin = new Game(city.getGameFiles());
                twin.loadGameSave(1);
                assertTrue(at + "the twin loaded", twin.getLoadFailure() == null);
                sameBrake(at + "the twin ", twin, city, monthsSlot);

                city.simulateMonths(1);
                twin.simulateMonths(1);
                System.out.printf("   %s month on: out of work %.4f, brake %.4f, arrivals %,.2f%n",
                        at, people.getUnemploymentRate(), migration.getLastBrake(), migration.getLastArrivals());
                sameBrake(at + "a month on, the twin ", twin, city, monthsSlot);
            }
        } finally {
            BuildingManager.buildersShortOn = true;
        }
    }

    /** The reading of the brake a twin must share with its original: whether it applies, the jobs' pull, the brake, the arrivals and the months recorded. */
    private static void sameBrake(String at, Game twin, Game city, int monthsSlot) {
        Migration t = twin.getMigration(), c = city.getMigration();
        assertTrue(at + "reads brakeApplies() as the original", t.brakeApplies() == c.brakeApplies());
        bits(at + "...the jobs' pull", t.getLastJobsPull(), c.getLastJobsPull());
        bits(at + "...the brake", t.getLastBrake(), c.getLastBrake());
        bits(at + "...the arrivals", t.getLastArrivals(), c.getLastArrivals());
        bits(at + "...the months recorded", t.toSaveArray()[monthsSlot], c.toSaveArray()[monthsSlot]);
    }

    /** R0h: nonzero acute shares cross JSON and the actual load, and a missing old field clears them. */
    static void acuteSicknessCrossesASave() throws IOException {
        System.out.println("\n--- acute influenza shares beside the saved sickness ring (R0h) ---");
        Game city = new Game(GameFiles.scratch("savecheck-acute"));
        quietly(city::run);
        Health health = city.getHealth();
        // Strike an influenza month's health explicitly; no intervening month can replace the flow before saving.
        health.advanceMonth(0, 1000, CausesOfDeath.INFLUENZA_FIRST);
        city.getSickness().seed(health.getSickRate(), health.getSickRateWithoutInfluenza(), 0, .25, .75);
        double[] acute = city.getSickness().getAcuteShares();
        assertTrue("fixture: each age band has an acute influenza share to save",
                java.util.Arrays.stream(acute).allMatch(v -> v > 0));
        assertTrue("the acute fixture saved", quietlyGet(() -> city.saveGame(10, "acute")).ok);
        Path file = city.getGameFiles().saveFile(10);
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        assertTrue("the acute shares are written separately from the ring", json.has("sicknessAcute")
                && json.getAsJsonArray("sicknessAcute").size() == AgeBand.values().length);
        Game back = new Game(city.getGameFiles());
        quietly(() -> back.loadGameSave(10));
        assertTrue("every acute share and every ring slot cross the actual load to the bit",
                java.util.Arrays.equals(acute, back.getSickness().getAcuteShares())
                && java.util.Arrays.equals(city.getSickness().getState(), back.getSickness().getState()));
        for (AgeBand band : AgeBand.values()) {
            same("...the visible sick share of " + band.getLabel(), back.getSickness().share(band), city.getSickness().share(band));
        }
        same("...the youngest sick bar", back.getSickness().peopleInSlot(back.getCohorts(), 0),
                city.getSickness().peopleInSlot(city.getCohorts(), 0));
        same("...the chronic Health rate", back.getHealth().getSickRateWithoutInfluenza(), health.getSickRateWithoutInfluenza());
        json.remove("sicknessAcute");
        Files.writeString(file, new com.google.gson.Gson().toJson(json));
        quietly(() -> back.loadGameSave(10));
        assertTrue("an old save without acute shares loads none, even over a city that had them",
                java.util.Arrays.stream(back.getSickness().getAcuteShares()).allMatch(v -> v == 0)
                && java.util.Arrays.equals(city.getSickness().getState(), back.getSickness().getState()));
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException("no template named " + name);
    }

    /** AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. */
    static void allocatedLandCrossesASave() throws IOException {
        System.out.println("\n--- allocated land survives an ordinary load (AW2) ---");
        GameFiles files = GameFiles.scratch("allocated-land-save");
        Game live = new Game(files);
        quietly(() -> {
            live.newGame();
            // Settle the founding month's money constants before comparing construction invoices.
            live.simulateMonths(1);
            live.setCashForTest(Founding.WEALTHY_CASH);
            // KeptCheck's injected sites: these bypass allocate(), exactly the 760M sq ft gap behind WG2/RT3.
            for (String name : List.of("House", "Studio Apartments", "Convenience Store")) {
                live.getBuildingManager().addStack(template(live, name), 20_000, false);
            }
        });
        LandManager land = live.getLandManager();
        double allocated = land.getAllocatedSqFt();
        double free = land.getAvailableSqFt();
        assertTrue("fixture: the injected footprint exceeds owned land but the live ledger has room for a house",
                live.getBuildingManager().getTotalLandFootprint() > land.getOwnedSqFt()
                        && land.canAllocate(template(live, "House").getLandSqFt()));
        assertTrue("saved the discrepant live city in scratch", quietlyGet(() -> live.saveGame(1, "allocation")).ok);
        String saved = Files.readString(files.saveFile(1));
        Game loaded = new Game(files);
        quietly(() -> loaded.loadGameSave(1));
        assertTrue("the ordinary load succeeded", loaded.getLoadFailure() == null);
        same("the live allocation came back", loaded.getLandManager().getAllocatedSqFt(), allocated);
        same("the live free ground came back", loaded.getLandManager().getAvailableSqFt(), free);
        same("the live building footprint came back", loaded.getBuildingManager().getTotalLandFootprint(),
                live.getBuildingManager().getTotalLandFootprint());
        same("the live ground price came back", loaded.getLandManager().getPricePerSqFt(), land.getPricePerSqFt());
        same("the next building quote is unchanged", loaded.quoteBuild(template(loaded, "House"), 1).total,
                live.quoteBuild(template(live, "House"), 1).total);
        Game.BuildResult before = quietlyGet(() -> live.buildStack(template(live, "House"), 1, false));
        Game.BuildResult after = quietlyGet(() -> loaded.buildStack(template(loaded, "House"), 1, false));
        assertEquals("the live city orders its next house", before, Game.BuildResult.SUCCESS);
        assertEquals("the ordinary load orders the same house", after, before);
        same("both orders consume the same ground", loaded.getLandManager().getAllocatedSqFt(), land.getAllocatedSqFt());
        same("both orders leave the same free ground", loaded.getLandManager().getAvailableSqFt(), land.getAvailableSqFt());
        same("both orders leave the same treasury", loaded.getCash(), live.getCash());
        assertEquals("both orders leave the same number on site", loaded.getBuildingManager().getUnderConstruction(),
                live.getBuildingManager().getUnderConstruction());

        // Absence keeps the existing reconstruction; zero must be a saved figure, never mistaken for absence.
        com.google.gson.Gson gson = new com.google.gson.Gson();
        com.google.gson.JsonObject absent = com.google.gson.JsonParser.parseString(saved).getAsJsonObject();
        absent.remove("landAllocatedSqFt");
        Files.writeString(files.saveFile(1), gson.toJson(absent));
        Game legacy = new Game(files);
        quietly(() -> legacy.loadGameSave(1));
        same("a save without the allocation key still reads its building footprint", legacy.getLandManager().getAllocatedSqFt(),
                legacy.getBuildingManager().getTotalLandFootprint());
        assertEquals("fixture: that reconstruction refuses the very same house for land",
                quietlyGet(() -> legacy.buildStack(template(legacy, "House"), 1, false)), Game.BuildResult.NO_LAND);
        land.setAllocatedSqFt(0);
        assertTrue("saved an explicit zero allocation in scratch", quietlyGet(() -> live.saveGame(1, "zero allocation")).ok);
        Game zero = new Game(files);
        quietly(() -> zero.loadGameSave(1));
        same("an explicit zero allocation comes back as zero", zero.getLandManager().getAllocatedSqFt(), 0);
    }

    /** AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. */
    static void landPlotsCrossASave() {
        System.out.println("\n--- a saved land ledger follows changed catalogue plots (AW2) ---");
        for (double oldSize : new double[] { .5, 2 }) {
            GameFiles files = GameFiles.scratch("changed-land-plot");
            Game live = new Game(files);
            quietly(() -> {
                live.newGame();
                live.simulateMonths(1);
                live.setCashForTest(Founding.WEALTHY_CASH);
            });
            BuildingsTemplate house = template(live, "House");
            double currentPlot = house.getLandSqFt();
            house.setLandSqFt(currentPlot * oldSize);
            assertEquals("fixture: an old-catalogue house is placed with its ground allocated",
                    quietlyGet(() -> live.buildStack(house, 1, true)), Game.BuildResult.SUCCESS);
            // A small unallocated site proves we preserve the gap as well as handling the balance edit.
            live.getBuildingManager().addStack(house, 1, false);
            double allocated = live.getLandManager().getAllocatedSqFt();
            double footprint = live.getBuildingManager().getTotalLandFootprint();
            assertTrue("saved the old catalogue plot and its allocation", quietlyGet(() -> live.saveGame(1, "old plot")).ok);
            house.setLandSqFt(currentPlot); // The catalogue changes between save and load; the loader constructs today's templates.
            Game loaded = new Game(files);
            quietly(() -> loaded.loadGameSave(1));
            double now = loaded.getBuildingManager().getTotalLandFootprint();
            assertTrue("fixture: the plot changed between save and ordinary load", now != footprint);
            same("changed plots adjust the counter by their footprint delta", loaded.getLandManager().getAllocatedSqFt(),
                    allocated + (now - footprint));
            same("changed plots retain the source city's unallocated gap", now - loaded.getLandManager().getAllocatedSqFt(),
                    footprint - allocated);
        }
    }

    /* =====================================================================
       HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING
       ---------------------------------------------------------------------
       A city saved before its first press came back as one whose first month
       had been half struck (Game, THE FOUNDING MONTH), whatever the player had
       built: 1.17 off the live city's cash a month on at the bare founding,
       8.54 with a school ordered, its people 14 against 12. Every kind of
       build the player orders, the orders taken back, two of them together, a
       zone and the foundings themselves, each saved, loaded and played two
       months beside the live city; then the same orders over a city with sites
       part done, at a month the loader has always struck. Equal to the bit, in
       every pool of the money audit, the households and the goods: the two
       cities' own saves after each month, leaf for leaf. Scratch folders,
       slot 10.
       ===================================================================== */
    static final int HAND_SLOT = 10;

    static void handBuildsCrossASave(Path root) throws IOException {
        System.out.println("\n--- a save right after a hand build, or the founding, plays on as the live city (HBS1) ---");
        Founding plain = Founding.defaults();
        handCity(root, "founding", plain, g -> { }, 0);
        handCity(root, "founding-1900-gold", plain.withUnfitted(true).withGold(true), g -> { }, 0);
        handCity(root, "plant", plain, g -> { groundForAPlant(g); order(g, "Wind Farm", 1, false); }, 1);
        handCity(root, "plant-standing", plain, g -> { groundForAPlant(g); order(g, "Wind Farm", 1, true); }, 0);
        handCity(root, "house", plain, g -> order(g, "House", 1, false), 1);
        handCity(root, "road", plain, g -> order(g, "Gravel Road", 1, false), 1);
        handCity(root, "zone", plain, g -> {
            g.setZone(Sectors.RETAIL, Zoning.Size.KM2, .5, .5);
            g.setZoneTax(Sectors.RETAIL, Zoning.Tax.SALES, -.02);
        }, 0);
        handCity(root, "school", plain, g -> order(g, "Elementary School", 1, false), 1);
        handCity(root, "clinic", plain, g -> order(g, "Walk-in Clinic", 1, false), 1);
        handCity(root, "two", plain, g -> { order(g, "House", 3, false); order(g, "Gravel Road", 1, false); }, 2);
        handCity(root, "cancelled", plain, g -> {
            order(g, "House", 3, false);
            order(g, "Gravel Road", 1, false);
            takeBack(g, "House");
        }, 2);   // a cancel comes off at the month's end (Game.cancelSite())
        // ...and reformed (the harness's button: the player's needs a price index of Denomination.UNLOCK_AT): what the load founds is in the saved unit.
        handCity(root, "reformed", plain, g -> { order(g, "House", 1, false); reformed(g); }, 1);
        handCity(root, "reformed-1900", plain.withUnfitted(true), g -> { reformed(g); order(g, "House", 1, false); }, 1);
        handCity(root, "reformed-1900-gold", plain.withUnfitted(true).withGold(true), SaveFileCheck::reformed, 0);
        handCity(root, "mid-construction", plain, g -> {
            order(g, "House", 30, false);
            order(g, "Elementary School", 1, false);
            g.toggleNextMonth();
            order(g, "House", 2, false);
        }, 2);
        handCity(root, "mid-construction-cancelled", plain, g -> {
            order(g, "House", 30, false);
            order(g, "Elementary School", 1, false);
            g.toggleNextMonth();
            order(g, "Gravel Road", 1, false);
            takeBack(g, "Elementary School");
        }, 3);

        // ...and a plot bought between two presses (LPM1), with cash and out of the vault: the month to come books it, in the government's land line and the two of the balance of payments.
        handCity(root, "plot", plain, g -> plot(g, 1), 0);
        // The one site is the orders' own (HF1, 2026-12-02): it was the landlords' Duplex, still building at month 7 on main's path and
        // finished by then on HF1's. So nobody but the orders builds for the six months (the holds are not saved: released before the
        // save, so the live city and its twin agree), and a House is ordered at month 7.
        handCity(root, "plots-later", plain, g -> {
            order(g, "House", 30, true);
            for (String s : Sectors.KEYS) g.getBusinessInvestment().holdSector(s);
            for (int m = 1; m <= 6; m++) g.toggleNextMonth();
            for (String s : Sectors.KEYS) g.getBusinessInvestment().releaseSector(s);
            g.setCashForTest(Founding.WEALTHY_CASH);
            plot(g, 2);
            order(g, "House", 1, false);
        }, 1);
        handCity(root, "plot-vault", plain, g -> { g.setLandPaidFromVault(true); plot(g, 1); }, 0);
        handCity(root, "plot-reformed", plain, g -> { plot(g, 1); reformed(g); }, 0);
        anOldSaveBoughtNone(root);
        // ...and with its promises set before the first press (FO2, the opening policies' Start): the five dials and two standing subsidies.
        handCity(root, "promises", plain, SaveFileCheck::promises, 0);
        handCity(root, "promises-1900-gold", plain.withUnfitted(true).withGold(true), SaveFileCheck::promises, 0);
        handCity(root, "promises-and-house", plain, g -> { promises(g); order(g, "House", 1, false); }, 1);

        // ...and into a game that has played another city: what a load does not strike is buildWorld()'s, so nothing of the other may stand.
        Founding in1900 = plain.withUnfitted(true);
        usedCity(root, "used", plain, plain, g -> order(g, "House", 1, false));
        usedCity(root, "used-1900", in1900, plain, g -> order(g, "House", 1, false));
        usedCity(root, "used-1900-gold", in1900.withGold(true), plain, g -> { });
        usedCity(root, "used-by-1900", plain, in1900.withGold(true), g -> { });
        usedCity(root, "used-promises", plain, plain, SaveFileCheck::promises);
    }

    /** A city founded and ordered, loaded into a game whose own city has played a year: today's, its drivers burning fuel, or 1900's, its homes lamp oil. */
    static void usedCity(Path root, String kind, Founding founding, Founding played, java.util.function.Consumer<Game> orders) throws IOException {
        Game live = quietlyGet(() -> {
            Game g = handFounded(root, kind + "-live", founding);
            orders.accept(g);
            return g;
        });
        Game other = quietlyGet(() -> {
            Game g = handFounded(root, kind + "-other", played);
            groundForAPlant(g);
            order(g, "House", 300, true);
            order(g, "Convenience Store", 8, true);
            order(g, "Bakery", 3, true);
            order(g, "Coal Power Plant", 2, true);
            order(g, "Water Treatment Plant", 1, true);
            g.simulateMonths(11);
            if (!played.isUnfitted()) handCars(g);   // its drivers (handCars(), HF1)
            g.simulateMonths(1);
            return g;
        });
        assertTrue("fixture (" + kind + "): the other city's " + (played.isUnfitted() ? "homes burnt fuel" : "drivers burnt fuel and its bank carries the world's lending") + ", the loaded one's neither",
                (played.isUnfitted() ? other.getHomeFuel().getBill() > 0 : other.getMotoring().getFuelBill() > 0 && other.getBank().getCarryBook() > 0)
                        && live.getMotoring().getFuelBill() == 0 && live.getHomeFuel().getBill() == 0 && live.getBank().getCarryBook() == 0);
        handPlaysOn(kind, live, other);
    }

    static Game handFounded(Path root, String name, Founding founding) {
        Game g = new Game(new GameFiles(root.resolve("hand-" + name), root.resolve("no-legacy")));
        g.newGame(founding);
        return g;
    }

    /** The land office's first plots, bought by hand as the player buys them. */
    static void plot(Game g, int plots) {
        for (int i = 0; i < plots; i++) {
            double was = g.getLandManager().getLandPurchasesThisMonth();
            if (!g.buyLandParcel(g.getLandManager().getMarket().getListing().get(0).getId()) || !(g.getLandManager().getLandPurchasesThisMonth() > was))
                throw new IllegalStateException("the plot was not bought");
        }
    }

    /** A save from before LPM1 carries no key, and reads as none bought: what its load always read. */
    static void anOldSaveBoughtNone(Path root) throws IOException {
        Game live = quietlyGet(() -> {
            Game g = handFounded(root, "plot-old", Founding.defaults());
            plot(g, 1);
            g.saveGame(HAND_SLOT, "hand");
            return g;
        });
        live.awaitSaves();
        Path file = live.getGameFiles().saveFile(HAND_SLOT);
        com.google.gson.JsonObject save = com.google.gson.JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        bits("a plot bought before the press is in the save", save.getAsJsonArray("landMonth").get(0).getAsDouble(), live.getLandManager().getLandPurchasesThisMonth());
        bits("...and the dollars it cost", save.getAsJsonArray("landMonth").get(1).getAsDouble(), live.getForeignAccounts().getLandUsdPending());
        save.remove("landMonth");
        Files.writeString(file, save.toString());
        Game old = new Game(new GameFiles(root.resolve("hand-plot-old"), root.resolve("no-legacy")));
        quietly(() -> old.loadGameSave(HAND_SLOT));
        assertEquals("a save without the key loads", String.valueOf(old.getLoadFailure()), "null");
        bits("...and reads as none bought", old.getLandManager().getLandPurchasesThisMonth(), 0);
        bits("...nor any dollar of it", old.getForeignAccounts().getLandUsdPending(), 0);
        bits("...the plot its own", old.getLandManager().getOwnedSqFt(), live.getLandManager().getOwnedSqFt());
    }

    /*
     * The played town's drivers, handed their cars (HF1, 2026-12-02). The town of 300 Houses bought no car in its first year on HF1's
     * path: a cell wants a whole car a month or none (HouseholdBalance's want, floored), and at CAR_ADOPTION a cell under fifty
     * households never wants one; main's town bought its first at month 8 only because a layoff pooled 94 households in the one
     * out-of-work cell, whose cushion read nothing, and HF1 keeps the out of work at their families' tables. So the town's working
     * cells are handed the cars whole, as Forms1900Check hands its town (FC2): half a car a grown-up, one at most. The drivers are then
     * the town's commuters with a car, whatever the cell sizes its path brought.
     */
    static void handCars(Game g) {
        for (Household c : g.getHouseholdBalance().cells()) {
            if (!c.isEmpty() && c.row() < Household.RETIRED_ROW) c.cars = 0.5 * Math.min(1, c.grownUps());
        }
    }

    static void groundForAPlant(Game g) {
        g.setCashForTest(Founding.WEALTHY_CASH);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 100_000_000L);
        EssentialWorksCheck.knowWind(g);
    }

    static void order(Game g, String name, long n, boolean standing) {
        Game.BuildResult r = g.buildStack(template(g, name), n, standing);
        if (r != Game.BuildResult.SUCCESS) throw new IllegalStateException("the order of " + name + " was " + r);
    }

    static void reformed(Game g) {
        if (g.canReformCurrency()) throw new IllegalStateException("a player can reform before the first press");
        if (!g.reformCurrencyForTest(100)) throw new IllegalStateException("not reformed");
    }

    /** The opening policies' five dials and two sectors, as their Start leaves them (PolicyScreen.applyOpening()): the model's pensions and EI, half of a voucher. */
    static void promises(Game g) {
        TaxPolicy p = g.getEconomyManager().getTaxPolicy();
        p.setContributionRate(SocialSecurity.DEFAULT_CONTRIBUTION_RATE);
        p.setPensionReplacement(SocialSecurity.DEFAULT_PENSION_REPLACEMENT);
        p.setEiPremiumRate(Unemployment.DEFAULT_PREMIUM_RATE);
        p.setEiBenefitRate(Unemployment.DEFAULT_BENEFIT_RATE);
        p.setFoodAssistance(.5);
        g.setAutoSubsidised(Sectors.RETAIL, true);
        g.setAutoSubsidised(Sectors.OIL, true);
    }

    static void takeBack(Game g, String name) {
        String key = ConstructionControl.keyOf(template(g, name));
        if (!g.cancelSite(key, true) || !g.getBuildingManager().getControl().isCancelling(key)) throw new IllegalStateException("the site of " + name + " was not cancelled");
    }

    /** One city: founded, its orders given and counted, saved, loaded and played on beside itself. */
    static void handCity(Path root, String kind, Founding founding, java.util.function.Consumer<Game> orders, int sites) throws IOException {
        Game live = quietlyGet(() -> {
            Game g = handFounded(root, kind, founding);
            orders.accept(g);
            return g;
        });
        assertEquals("fixture (" + kind + "): the sites standing at month " + live.getMonth(),
                live.getBuildingManager().getStacksUnderConstruction().size(), sites);
        handPlaysOn(kind, live, new Game(new GameFiles(root.resolve("hand-" + kind + "-twin"), root.resolve("no-legacy"))));
    }

    /** Saves the live city, loads a copy of the save into the other game, and presses both twice. */
    static void handPlaysOn(String kind, Game live, Game twin) throws IOException {
        handPlaysOn(kind, live, twin, false);
    }

    /** ...a city a window has drawn (FO2) beside one none has: what the drawing left cached on it is not the city, so it is compared by its saves. */
    static void handPlaysOn(String kind, Game live, Game twin, boolean drawn) throws IOException {
        assertTrue("saved (" + kind + ")", quietlyGet(() -> live.saveGame(HAND_SLOT, "hand")).ok);
        live.awaitSaves();
        Path from = live.getGameFiles().saveFile(HAND_SLOT).getParent(), to = twin.getGameFiles().saveFile(HAND_SLOT).getParent();
        Files.createDirectories(to);
        try (var held = Files.list(from)) {
            for (Path p : held.filter(Files::isRegularFile).toList())
                Files.copy(p, to.resolve(p.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        quietly(() -> twin.loadGameSave(HAND_SLOT));
        rememberBranchSource(twin, HAND_SLOT);
        assertEquals("loaded (" + kind + ") at the live city's month", twin.getLoadFailure() + " " + twin.getMonth(), "null " + live.getMonth());
        handStandsAs(kind, live, twin, drawn);
        for (int m = 1; m <= 2; m++) {
            quietly(live::toggleNextMonth);
            quietly(twin::toggleNextMonth);
            String at = " (" + kind + ", " + m + " on)";
            bits("the cash, to the bit" + at, twin.getCash(), live.getCash());
            assertEquals("the people" + at, twin.getPopulationManager().getPopulation(), live.getPopulationManager().getPopulation());
            double[] a = MoneyAudit.pools(live), b = MoneyAudit.pools(twin);
            java.util.List<String> pools = new java.util.ArrayList<>();
            for (int i = 0; i < a.length; i++) if (Double.compare(a[i], b[i]) != 0) pools.add(MoneyAudit.POOL_NAMES[i] + " " + b[i] + " for " + a[i]);
            assertEquals("every pool of money, to the bit" + at, firstOff(pools), firstOff(java.util.List.of()));
            java.util.List<String> leaves = new java.util.ArrayList<>();
            leavesOff("", handSave(live), handSave(twin), leaves);
            assertEquals("the households, the goods and every other saved figure" + at, firstOff(leaves), firstOff(java.util.List.of()));
        }
        live.awaitSaves();
        twin.awaitSaves();
    }

    /**
     * The loaded city beside the live one BEFORE any press (REV-HBS1): the wages the household tables read, the month's fuel, every field of the
     * two games in the founding month (where the load strikes nothing), and every serialized city figure with separate continuation proof. Comparing only after a
     * press hid two: the press takes the wages and burns the fuel again.
     */
    static void handStandsAs(String kind, Game live, Game twin, boolean drawn) throws IOException {
        String at = " (" + kind + ", before any press)";
        assertEquals("every job's wage, to the bit" + at, java.util.Arrays.toString(twin.getPopulationManager().getWagesPerType()),
                java.util.Arrays.toString(live.getPopulationManager().getWagesPerType()));
        assertEquals("the month's fuel: the bill, the imports, the litres" + at, fuelOf(twin), fuelOf(live));
        // A live city reads this from its active ledgers. A load reads the immutable closing copy.
        var journal = live.getHouseholds().journal(live.getFamilies());
        assertTrue("the complete household journal, every entry to the bit" + at,
                journal != null && journal.equals(twin.getHouseholds().journal(twin.getFamilies())));
        if (live.getMonth() == Game.FOUNDING_MONTH && !drawn) {
            java.util.List<String> off = WholeState.off(live, twin, WholeState.NAMED.keySet());
            assertEquals("every field of the two games but the named" + at, firstOff(off), firstOff(java.util.List.of()));
        }
        java.util.List<String> leaves = new java.util.ArrayList<>();
        leavesOff("", handSave(live), handSave(twin), leaves);
        assertEquals("every figure of the two cities' own saves" + at, firstOff(leaves), firstOff(java.util.List.of()));
        assertTrue("...and the serialized figures agree apart from write and timeline metadata" + at, handBytes(live).equals(handBytes(twin)));
        assertTrue("the written continuation proves its latest identity or stale cutoff, accepted head, exact pair and every reopened figure" + at,
                writtenContinuationPair(twin, HAND_SLOT));
    }

    static String fuelOf(Game g) {
        return g.getMotoring().getFuelBill() + " " + g.getMotoring().getFuelImports() + " " + g.getMotoring().getFuelLitres();
    }

    static String handBytes(Game g) throws IOException {
        var figures = com.google.gson.JsonParser.parseString(Files.readString(g.getGameFiles().saveFile(HAND_SLOT))).getAsJsonObject();
        for (String field : java.util.List.of("savedAt", "savePairToken", "timelineId", "timelineAncestors", "historyOrigin")) figures.remove(field);
        return figures.toString();
    }

    /** Capture the actual source generation and immutable files independently of its production write session. */
    private record ContinuationSource(SavedTimeline.Loaded loaded, boolean requiresOrigin, String origin, java.util.Map<Path, String> origins) { }
    private static final java.util.Map<Game, ContinuationSource> branchSources = new java.util.WeakHashMap<>();

    private static java.util.Map<Path, String> continuationOrigins(GameFiles files) throws IOException {
        var origins = new java.util.TreeMap<Path, String>();
        if (Files.isDirectory(files.savesDirectory())) try (var paths = Files.walk(files.savesDirectory(), 3)) {
            for (Path path : paths.filter(Files::isRegularFile).toList())
                if (path.getFileName().toString().contains(".history-origin.") && path.getFileName().toString().endsWith(".original"))
                    origins.put(path, GameFiles.fileHash(path));
        }
        return origins;
    }

    static boolean childOf(SavedTimeline.Context parent, SavedTimeline.Context child) {
        if (parent == null || child == null || parent.cityId() == null || !parent.cityId().equals(child.cityId())
                || !NewGameCheck.uuid(child.timelineId()) || java.util.Objects.equals(
                        SavedTimeline.effective(parent.cityId(), parent.timelineId()), child.timelineId())
                || child.month() < parent.month()) return false;
        var ancestors = new java.util.TreeMap<String, Integer>();
        parent.ancestors().forEach((id, cutoff) -> ancestors.put(id, Math.min(cutoff, parent.month())));
        ancestors.merge(SavedTimeline.effective(parent.cityId(), parent.timelineId()), parent.month(), Math::min);
        return ancestors.equals(child.ancestors());
    }

    static boolean loadedChild(SavedTimeline.Loaded parent, DataSave child) {
        return parent != null && childOf(parent.city(), SavedTimeline.context(child));
    }

    static java.util.Map<Path, String> immutableSaveArchives(GameFiles files) throws IOException {
        var archives = new java.util.TreeMap<Path, String>();
        if (Files.isDirectory(files.savesDirectory())) try (var paths = Files.walk(files.savesDirectory(), 3)) {
            for (Path path : paths.filter(Files::isRegularFile).toList())
                if (path.getFileName().toString().endsWith(".original")) archives.put(path, GameFiles.fileHash(path));
        }
        return archives;
    }

    static void rememberBranchSource(Game game, int slot) throws IOException {
        GameFiles files = game.getGameFiles();
        var gson = new com.google.gson.Gson();
        DataSave source = gson.fromJson(Files.readString(files.saveFile(slot)), DataSave.class);
        SavedTimeline.Loaded loaded = game.liveSaveForChecks().writeSession().loaded;
        if (loaded == null || !java.util.Objects.equals(loaded.cityHash(), GameFiles.fileHash(files.saveFile(slot))))
            throw new IOException("The fixture did not retain its exact accepted source city.");
        SavedHistory.Metadata graphs = SavedHistory.optional(files.historyFile(slot), false);
        boolean requiresOrigin = source.getSaveFormat() != GameVersion.SAVE_FORMAT || source.getCityId() == null
                || !SavedHistory.nativePrefix(loaded.city(), graphs);
        branchSources.put(game, new ContinuationSource(loaded, requiresOrigin,
                gson.toJson(game.liveSaveForChecks().getHistoryOrigin()), continuationOrigins(files)));
    }

    /** Every loaded sitting stamps an exact child; genuine adoption/repair alone requires a new full origin. */
    static boolean writtenContinuationPair(Game written, int slot) {
        try {
            var gson = new com.google.gson.Gson();
            GameFiles files = written.getGameFiles();
            DataSave city = gson.fromJson(Files.readString(files.saveFile(slot)), DataSave.class);
            HistorySave history = gson.fromJson(Files.readString(files.historyFile(slot)), HistorySave.class);
            DataSave projected = written.prepareSaveForChecks(slot, city.getSlotName()).data();
            ContinuationSource source = branchSources.get(written);
            SavedTimeline.Loaded loaded = source == null ? null : source.loaded();
            if (loaded == null || city.getCityId() == null || !city.getCityId().equals(loaded.city().cityId())
                    || city.getTimelineId() == null) return false;
            boolean identity = loaded.equals(projected.writeSession().loaded) && loadedChild(loaded, city)
                    && city.getCityId().equals(projected.getCityId()) && city.getTimelineId().equals(projected.getTimelineId())
                    && city.getTimelineAncestors().equals(projected.getTimelineAncestors());
            boolean pair = city.getSavePairToken() != null && city.getSavePairToken().equals(history.getSavePairToken())
                    && city.getCityId().equals(history.getCityId()) && city.getTimelineId().equals(history.getTimelineId())
                    && city.getTimelineAncestors().equals(history.getTimelineAncestors())
                    && history.writeProblem(city.getMonth()) == null && history.endsAt(city.getMonth())
                    && sameOwnedHistory(written.getHistorySave(), history);
            SavedTimeline.Origin own = city.getHistoryOrigin();
            boolean origins = !source.requiresOrigin() ? source.origin().equals(gson.toJson(own))
                    && source.origins().equals(continuationOrigins(files)) : own != null && own.throughMonth >= loaded.city().month() && own.throughMonth <= city.getMonth()
                            && city.getCityId().equals(own.cityId) && city.getTimelineId().equals(own.timelineId);
            var originHashes = new java.util.LinkedHashMap<Path, String>();
            for (SavedTimeline.Origin origin : java.util.Arrays.asList(projected.writeSession().sourceOrigin(), own)) {
                if (origin == null) continue;
                Path path = files.historyFile(slot).resolveSibling(files.historyFile(slot).getFileName()
                        + ".history-origin." + origin.snapshotHash + ".original");
                if (!source.requiresOrigin()) {
                    path = null;
                    for (var known : source.origins().entrySet()) if (origin.snapshotHash.equals(known.getValue())
                            && known.getKey().getFileName().toString().endsWith("." + origin.snapshotHash + ".original")) {
                        path = known.getKey(); break;
                    }
                }
                if (path == null || !Files.isRegularFile(path) || !origin.snapshotHash.equals(GameFiles.fileHash(path))) { origins = false; continue; }
                originHashes.put(path, origin.snapshotHash);
                HistorySave nativeHistory = gson.fromJson(Files.readString(path), HistorySave.class);
                origins &= city.getCityId().equals(origin.cityId) && origin.cityId.equals(nativeHistory.getCityId())
                        && java.util.Objects.equals(origin.timelineId, nativeHistory.getTimelineId())
                        && nativeHistory.writeProblem(origin.throughMonth) == null && nativeHistory.endsAt(origin.throughMonth);
                if (origin == own) origins &= sameHistoryObservations(history.cutAt(own.throughMonth), nativeHistory);
            }
            String cityHash = GameFiles.fileHash(files.saveFile(slot)), historyHash = GameFiles.fileHash(files.historyFile(slot));
            var physical = new SavedTimeline.Loaded(SavedTimeline.context(city), cityHash);
            Path target = files.saveFile(slot);
            var receipt = com.google.gson.JsonParser.parseString(Files.readString(SavePaths.bounded(files.getDirectory(),
                    files.savesDirectory().resolve(".timeline-heads").resolve(target.getFileName())))).getAsJsonObject();
            SavedGenerations.Generation head = gson.fromJson(receipt.get("current"), SavedGenerations.Generation.class);
            boolean accepted = (!receipt.has("pending") || receipt.get("pending").isJsonNull())
                    && (!receipt.has("authority") || receipt.get("authority").isJsonNull())
                    && receipt.has("target") && target.equals(SavePaths.relative(files.getDirectory(), receipt.get("target").getAsString()))
                    && receipt.has("hash") && cityHash.equals(receipt.get("hash").getAsString())
                    && head != null && head.writer() != null && head.ordinal() > 0 && head.accepts(physical);
            Game reopened = new Game(files);
            quietly(() -> reopened.loadGameSave(slot));
            DataSave read = reopened.prepareSaveForChecks(slot, city.getSlotName()).data();
            var figures = new java.util.ArrayList<String>();
            leavesOff("", gson.toJsonTree(city), gson.toJsonTree(read), figures);
            SavedTimeline.Origin readOrigin = read.getHistoryOrigin();
            boolean retainedOrigin = gson.toJson(own).equals(gson.toJson(readOrigin))
                    && (readOrigin == null || readOrigin.materialized()
                            && sameHistoryObservations(history.cutAt(readOrigin.throughMonth), readOrigin.load()));
            boolean reload = reopened.getLoadFailure() == null && figures.isEmpty() && city.getCityId().equals(read.getCityId())
                    && city.getTimelineId().equals(read.getTimelineId()) && city.getTimelineAncestors().equals(read.getTimelineAncestors())
                    && retainedOrigin
                    && sameOwnedHistory(history, reopened.getHistorySave())
                    && cityHash.equals(GameFiles.fileHash(files.saveFile(slot))) && historyHash.equals(GameFiles.fileHash(files.historyFile(slot)));
            for (var origin : originHashes.entrySet()) reload &= origin.getValue().equals(GameFiles.fileHash(origin.getKey()));
            if (!(identity && pair && origins && accepted && reload))
                System.out.println("     continuation proof: requiredOrigin=" + source.requiresOrigin() + ", identity/cutoff=" + identity + ", head=" + accepted
                        + ", pair=" + pair + ", origins=" + origins + ", reopen=" + reload + ", figures=" + firstOff(figures));
            return identity && pair && origins && accepted && reload;
        } catch (IOException failure) {
            System.out.println("     continuation proof IO: " + failure);
            return false;
        }
    }

    /** The origin and current pair may have different write tokens; their ownership and every history figure must agree. */
    private static boolean sameOwnedHistory(HistorySave first, HistorySave second) {
        var gson = new com.google.gson.Gson();
        var a = gson.toJsonTree(first).getAsJsonObject();
        var b = gson.toJsonTree(second).getAsJsonObject();
        a.remove("savePairToken"); b.remove("savePairToken");
        return a.equals(b);
    }

    private static boolean sameHistoryObservations(HistorySave first, HistorySave second) {
        var gson = new com.google.gson.Gson();
        var a = gson.toJsonTree(first).getAsJsonObject();
        var b = gson.toJsonTree(second).getAsJsonObject();
        for (String metadata : java.util.List.of("cityId", "savePairToken", "timelineId", "timelineAncestors")) {
            a.remove(metadata); b.remove(metadata);
        }
        return a.equals(b);
    }

    /** Exercise the loaded continuation's first real output before its next simulated month. */
    static boolean writeContinuationPair(Game loaded, int sourceSlot) {
        try { rememberBranchSource(loaded, sourceSlot); }
        catch (IOException failure) { System.out.println("     continuation source IO: " + failure); return false; }
        boolean submitted = quietlyGet(() -> loaded.saveGame(HAND_SLOT, "proved native continuation")).ok;
        loaded.awaitSaves();
        return submitted && loaded.getLastSaveResult() != null && loaded.getLastSaveResult().whole()
                && writtenContinuationPair(loaded, HAND_SLOT);
    }

    /**
     * Every field of two games side by side (REV-HBS1): objects of the game's own classes field by field, collections and maps by their parts, the
     * numbers to the bit, and an object held in two places is one object in both games: a manager still holding the last city's bank is off here
     * before it says a figure (NGR1). A field that differs is told by its path, the list positions and map keys left out of it. The named ones are
     * left out, each with its reason: what the first month strikes before anything reads it, or a cache. A game that has played another city has no names of its
     * own since NGR1: a load, as a founding, finds none of it (Game.forgetTheCity(); NewGameCheck 17).
     * A field a load leaves otherwise than a founding does is a finding first, and a name here only with a reason of its own.
     */
    static final class WholeState {
        /** What may differ at a founding's load, each with its reason; a name ending in a star covers all that starts with it. */
        static final java.util.Map<String, String> NAMED = new java.util.LinkedHashMap<>();

        static void named(String reason, String... paths) { for (String p : paths) NAMED.put(p, reason); }

        static {
            named("files, writers and what a screen counts: not the city", "gameFiles", "dataSave", "historySave", "saveWriter", "playerSavesInWriter",
                    "recordingTimeline", "lastSaveResult", "autosavedYet", "lastAutosaveAt", "mapAtSeaStale", "mapGeneration");
            named("which autosave this game may write over: what slot 0 held as the city began, what this game wrote there, a refusal's pause (REV-SVS1 #3): this session's folder, not the city",
                    "autosaveFoundHere", "autosaveWrittenHere", "autosaveHeldElsewhere");
            named("the load's separate graph-generation selector, never model history", "earlierHistories");
            named("the last order's receipt, shown once and saved by nothing", "hasNewReceipt", "lastBuildQuantity", "lastBuildingName", "lastLandReceipt", "lastLandReceiptMonth", "receiptMaterials",
                    "receiptSerial", "totalBuildingCost", "economyManager.sectors.construction.billedPoints");
            named("a cache, filled at its first reading", "consumptionLoaded", "consumption.*", "economyManager.sectors.retail.basket",
                    "economyManager.sectors.restaurants.basket", "estateCustody.ledger.index", "fund.ledger.index", "landManager.land.centreEdits", "landManager.land.centreStampKept",
                    "economyManager.sectors.oil.vintagesStamp", "economyManager.sectors.oil.offshoreStamp", "buildingManager.monthPosts", "buildingManager.housing.place",
                    "buildingManager.templates[].foundingCashCost", "buildingManager.templates[].foundingUpkeep", "world.head", "world.levels[]",
                    "worldMoneys.cacheYear", "goldPrice", "debtManager.curveCache", "debtManager.pathCache");
            named("the loaded copy of the closing journal, compared in full against the live entries by handStandsAs", "households.reopened");
            named("what the load read off the save, for the first month to adopt", "carriedOccupiedHomes", "families.carriedUnplaced",
                    "families.carriedDoubledUp", "families.carriedSeekersDoubled");
            named("none at a founding, and restored as none", "populationManager.studying", "households.carePaid", "unemployment.lastFilled",
                    "unemployment.lastPosts", "economyManager.propertyTaxBySector", "economyManager.maintenanceBySector",
                    "economyManager.businessDebtManager.moved", "economyManager.taxPolicy.profitOffset", "economyManager.taxPolicy.propertyOffset");
            named("struck by the load, and by the first month before anything reads it", "economyManager.debtByKind", "economyManager.debtMovedAtSheet",
                    "economyManager.valuedAt", "economyManager.businessDebtManager.primeRate", "economyManager.businessDebtManager.insuredMortgageRate",
                    "servicesManager.utilitiesHandler.billedByStatement", "householdBalance.satiationPrice", "householdBalance.spendFactor",
                    "households.pensionPerSenior", "sickness.staysFactor", "sickness.longRecovery", "sickness.deathLift", "exchange.month", "bank.month");
            named("read at the founding alone: the standard is the saved regime", "founding.onGold");
            named("the food assistance dial as the households were last told it: the load tells them as it strikes the month again, the next month before they plan on it (FO2)",
                    "householdBalance.foodAssistance");
            named("the month the land office lists in, set as it lists", "landManager.market.month");
            named("the purchase harness counts field-site rebuilds, and the load rebuilds again after restoring landmass links", "landManager.unlinkedSiteRefreshes");
            named("the purchase harness counts hydro-site recounts, and the load recounts the restored land in one pass", "landManager.hydro.recounts");
            named("the reserve's price, struck again as a reserve is set (Game.setFarmlandReserve())", "economyManager.zoning.farmlandShare");
            named("the money a screen's presses were drawn in: a loaded city is drawn afresh, nothing pressed before the load (REV-CUR1 delta 3, A)", "moneyEpoch");
        }

        /** The founding constants a load divides by the unit (seedConstants()) where the reform multiplied the live city's by its scale: a rounding step apart in a reformed city, at any month. */
        static final java.util.Set<String> RESEEDED = java.util.Set.of("bank.paidInPerBranch", "buildingManager.templates[].cashCost", "buildingManager.templates[].upkeep",
                "education.tuition[]", "foreign.minTrade", "servicesManager.utilitiesHandler.transmission");

        static java.util.List<String> off(Game live, Game twin, java.util.Set<String> named) {
            boolean reformed = live.getDenomination().getUnit() != 1;
            record Pair(String path, Object a, Object b) { }
            java.util.List<String> off = new java.util.ArrayList<>();
            java.util.Set<String> told = new java.util.HashSet<>();
            java.util.IdentityHashMap<Object, Object> seen = new java.util.IdentityHashMap<>();
            // What a lambda holds comes last, so that what it reaches is told by the path of the field that has it.
            java.util.ArrayDeque<Pair> todo = new java.util.ArrayDeque<>(), lambdas = new java.util.ArrayDeque<>();
            todo.add(new Pair("", live, twin));
            while (!todo.isEmpty() || !lambdas.isEmpty()) {
                Pair n = todo.isEmpty() ? lambdas.poll() : todo.poll();
                Object a = n.a, b = n.b;
                if (a == b || isNamed(n.path, named)) continue;
                // A field's own initialiser may hold the game it was made in, and a founding's are made in a blank one.
                if (b instanceof Game && b != twin) {
                    if (told.add(n.path)) off.add(n.path + " another game than the city's");
                    continue;
                }
                String was = null, is = null;
                if (a == null || b == null) {
                    was = String.valueOf(a);
                    is = String.valueOf(b);
                } else if (a instanceof Number || a instanceof Boolean || a instanceof Character || a instanceof CharSequence || a instanceof Enum) {
                    if (!a.toString().equals(b.toString()) && !(reformed && RESEEDED.contains(n.path) && a instanceof Double x && b instanceof Double y
                            && Math.abs(x - y) <= 1e-15 * Math.max(Math.abs(x), Math.abs(y)))) { was = a.toString(); is = b.toString(); }
                } else if (seen.containsKey(a)) {
                    if (seen.get(a) == b || !ours(a) || a instanceof Record) continue;
                    was = "the one " + a.getClass().getSimpleName();
                    is = "another than its city's";
                } else if (seen.put(a, b) != null) {
                    continue;
                } else if (a.getClass().isArray()) {
                    int la = java.lang.reflect.Array.getLength(a), lb = java.lang.reflect.Array.getLength(b);
                    if (la != lb) { was = la + " long"; is = lb + " long"; }
                    else for (int i = 0; i < la; i++) todo.add(new Pair(n.path + "[]", java.lang.reflect.Array.get(a, i), java.lang.reflect.Array.get(b, i)));
                } else if (a instanceof java.util.Map<?, ?> ma && b instanceof java.util.Map<?, ?> mb) {
                    if (!names(ma.keySet()).equals(names(mb.keySet()))) { was = names(ma.keySet()); is = names(mb.keySet()); }
                    else {
                        java.util.Iterator<Object> i = inOrder(ma).iterator(), j = inOrder(mb).iterator();
                        while (i.hasNext()) todo.add(new Pair(n.path + "{}", i.next(), j.next()));
                        java.util.Iterator<Object> ki = keysInOrder(ma).iterator(), kj = keysInOrder(mb).iterator();
                        while (ki.hasNext()) todo.add(new Pair(n.path + "{key}", ki.next(), kj.next()));
                    }
                } else if (a instanceof java.util.Set<?> sa && b instanceof java.util.Set<?> sb) {
                    if (!names(sa).equals(names(sb))) { was = names(sa); is = names(sb); }
                } else if (a instanceof java.util.Collection<?> ca && b instanceof java.util.Collection<?> cb) {
                    if (ca.size() != cb.size()) { was = ca.size() + " of them"; is = cb.size() + " of them"; }
                    else {
                        java.util.Iterator<?> i = ca.iterator(), j = cb.iterator();
                        while (i.hasNext()) todo.add(new Pair(n.path + "[]", i.next(), j.next()));
                    }
                } else if (a.getClass().isHidden() && b.getClass().isHidden()) {
                    // ...two lambdas, of one place in the source or of two: what each holds of the game, in order.
                    java.util.List<Object> ha = held(a), hb = held(b);
                    if (ha.size() == hb.size())
                        for (int i = 0; i < ha.size(); i++) lambdas.add(new Pair(n.path + "()", ha.get(i), hb.get(i)));
                } else if (a.getClass() != b.getClass()) {
                    was = a.getClass().getName();
                    is = b.getClass().getName();
                } else if (ours(a)) {
                    for (Class<?> k = a.getClass(); k != null && k != Object.class; k = k.getSuperclass())
                        for (java.lang.reflect.Field f : k.getDeclaredFields()) {
                            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                            f.setAccessible(true);
                            try {
                                todo.add(new Pair(n.path.isEmpty() ? f.getName() : n.path + "." + f.getName(), f.get(a), f.get(b)));
                            } catch (IllegalAccessException no) {
                                throw new IllegalStateException(no);
                            }
                        }
                }
                if (was != null && told.add(n.path)) off.add(n.path + " " + cut(is) + " for " + cut(was));
            }
            return off;
        }

        private static java.util.List<Object> held(Object lambda) {
            java.util.List<Object> held = new java.util.ArrayList<>();
            for (java.lang.reflect.Field f : lambda.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                try {
                    held.add(f.get(lambda));
                } catch (IllegalAccessException no) {
                    throw new IllegalStateException(no);
                }
            }
            return held;
        }

        private static boolean ours(Object o) { return o.getClass().getName().startsWith("ham."); }

        private static boolean isNamed(String path, java.util.Set<String> names) {
            if (names.contains(path)) return true;
            for (String n : names) if (n.endsWith("*") && path.startsWith(n.substring(0, n.length() - 1))) return true;
            return false;
        }

        private static String cut(String s) { return s.length() > 60 ? s.substring(0, 60) + "..." : s; }

        private static String name(Object key) { return key instanceof BuildingsTemplate t ? t.getName() : String.valueOf(key).replaceAll("@[0-9a-f]+$", ""); }

        private static String names(java.util.Collection<?> keys) { return keys.stream().map(WholeState::name).sorted().toList().toString(); }

        private static java.util.List<Object> keysInOrder(java.util.Map<?, ?> m) {
            java.util.List<Object> out = new java.util.ArrayList<>();
            m.keySet().stream().filter(k -> k != null && ours(k)).sorted(java.util.Comparator.comparing(WholeState::name)).forEach(out::add);
            return out;
        }

        private static java.util.List<Object> inOrder(java.util.Map<?, ?> m) {
            java.util.List<Object> out = new java.util.ArrayList<>();
            m.entrySet().stream().sorted(java.util.Comparator.comparing(e -> name(e.getKey()))).forEach(e -> out.add(e.getValue()));
            return out;
        }
    }

    static String firstOff(java.util.List<String> off) {
        return off.size() + " off" + (off.isEmpty() ? "" : ", first " + off.subList(0, Math.min(3, off.size())));
    }

    static com.google.gson.JsonElement handSave(Game g) throws IOException {
        quietly(() -> g.saveGame(HAND_SLOT, "hand"));
        g.awaitSaves();
        return com.google.gson.JsonParser.parseString(Files.readString(g.getGameFiles().saveFile(HAND_SLOT)));
    }

    /** Every city figure, apart from write metadata and the independent load's separately proved native continuation. */
    static void leavesOff(String at, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> off) {
        if (at.equals(".savedAt") || at.equals(".savePairToken") || at.equals(".timelineId")
                || at.equals(".timelineAncestors") || at.equals(".historyOrigin")) return;
        if (a != null && b != null && a.isJsonObject() && b.isJsonObject()) {
            java.util.Set<String> keys = new java.util.TreeSet<>(a.getAsJsonObject().keySet());
            keys.addAll(b.getAsJsonObject().keySet());
            for (String k : keys) leavesOff(at + "." + k, a.getAsJsonObject().get(k), b.getAsJsonObject().get(k), off);
        } else if (a != null && b != null && a.isJsonArray() && b.isJsonArray() && a.getAsJsonArray().size() == b.getAsJsonArray().size()) {
            for (int i = 0; i < a.getAsJsonArray().size(); i++) leavesOff(at + "[" + i + "]", a.getAsJsonArray().get(i), b.getAsJsonArray().get(i), off);
        } else if (a == null || !a.equals(b)) {
            String was = String.valueOf(a), is = String.valueOf(b);
            off.add(at + " " + is.substring(0, Math.min(40, is.length())) + " for " + was.substring(0, Math.min(40, was.length())));
        }
    }

    /** AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. */
    static void constructionContinuesAfterALoad(Path root) {
        System.out.println("\n--- private and automatic construction continue after a load (AW2) ---");
        // AutoBuildCheck's no-ground town: its services need works, with construction output to place them.
        java.io.PrintStream oldQuiet = ChildcareCheck.quiet;
        Game live;
        try {
            live = quietlyGet(() -> {
                ChildcareCheck.quiet = System.out;
                return ChildcareCheck.town(root, "aw2-construction");
            });
        } finally { ChildcareCheck.quiet = oldQuiet; }
        // Cause a private shortage: leave no shops, rather than hoping a planner expands.
        BuildingsTemplate shop = template(live, "Convenience Store");
        long removed = live.getBuildingManager().retire(shop, live.getBuildingManager().countByName(shop.getName()));
        live.getLandManager().release(removed * shop.getLandSqFt(), shop.getSector(), Game.groundUse(shop));
        // Free workers for the private order through actual workplace closures; retain the staffing gate.
        BuildingsTemplate school = template(live, "Medical School");
        long closed = live.getBuildingManager().retire(school, live.getBuildingManager().countByName(school.getName()));
        live.getLandManager().release(closed * school.getLandSqFt(), school.getSector(), Game.groundUse(school));
        BuildingsTemplate university = template(live, "University");
        long universitiesClosed = live.getBuildingManager().retire(university,
                live.getBuildingManager().countByName(university.getName()));
        live.getLandManager().release(universitiesClosed * university.getLandSqFt(), university.getSector(), Game.groundUse(university));
        // RES3's town keeps its unskilled hands busy: after the schools close, the shop's two unskilled posts found
        // -270 spare (0% staffed); the bakeries' 180 unskilled posts left it -14 (60%), and the home care service's
        // 44 more leave +55 spare, the shop staffed in full (RES3c, 2026-11-25, the orchestrator's call 4).
        long worksClosed = 0;
        for (String name : new String[] {"Industrial Bakery", "Home Care Service"}) {
            BuildingsTemplate works = template(live, name);
            long gone = live.getBuildingManager().retire(works, live.getBuildingManager().countByName(works.getName()));
            live.getLandManager().release(gone * works.getLandSqFt(), works.getSector(), Game.groundUse(works));
            worksClosed += gone;
        }
        quietly(() -> live.simulateMonths(1)); // Settle staffing and output after the fixture's closures, with its planners still held.
        for (String sector : Sectors.KEYS) live.getBusinessInvestment().releaseSector(sector);
        live.getSectors().retail().setCash(Founding.WEALTHY_CASH);
        var res3RetailStaffing = live.getSectors().retail().staffing(shop, 1);
        System.out.printf("   AW2 staffing %.6f now, %.6f with migration; closed %d shops, %d medical schools, %d universities"
                        + " and %d bakeries and care services%n",
                res3RetailStaffing.shareNow, res3RetailStaffing.share, removed, closed, universitiesClosed, worksClosed);
        assertTrue("fixture: the short retailer can staff a new shop", res3RetailStaffing.passes());
        live.getBuildingManager().addStack(template(live, "House"), 1, false);
        live.getLandManager().setOwnedSqFt(Math.ceil(live.getLandManager().getAllocatedSqFt()));
        live.getAutoBuilder().setOn(true, null);
        live.getAutoBuilder().setCashAnyway(true, null);
        live.getAutoBuilder().setDebtLimit(AutoBuilder.DEBT_LIMIT_MOST, null);
        double rate = live.getForeignAccounts().getRate();
        live.getForeignAccounts().pinRate(rate); // A harness pin is not saved: reapply the same pin to the twin.
        double owned = live.getLandManager().getOwnedSqFt();
        assertTrue("fixture: no free ground, services need works and an unallocated site remains",
                live.getLandManager().getAvailableSqFt() < 1
                        && live.getBuildingManager().getTotalLandFootprint() > live.getLandManager().getAllocatedSqFt());
        assertTrue("saved the town before construction resumes", quietlyGet(() -> live.saveGame(1, "construction twin")).ok);
        Game loaded = new Game(live.getGameFiles());
        quietly(() -> loaded.loadGameSave(1));
        loaded.getForeignAccounts().pinRate(rate);
        int autoBefore = live.getAutoBuilder().getOrders();
        int boughtBefore = live.getAutoBuilder().getLandOffers();
        long privateOrders = 0;
        for (int month = 0; month < 12; month++) {
            java.util.Map<Integer, Long> before = new java.util.HashMap<>();
            for (BuildingsTemplate t : live.getBuildingManager().getTemplates()) before.put(t.getId(), standingAndOnSite(live, t));
            quietly(() -> live.simulateMonths(1));
            quietly(() -> loaded.simulateMonths(1));
            boolean ordersMatch = true;
            for (BuildingsTemplate t : live.getBuildingManager().getTemplates()) {
                long count = standingAndOnSite(live, t);
                ordersMatch &= count == standingAndOnSite(loaded, loaded.getBuildingManager().getTemplate(t.getId()));
                if (!AutoBuilder.inRemit(t) && java.util.Arrays.asList(Sectors.KEYS).contains(t.getSector())) {
                    privateOrders += Math.max(0, count - before.get(t.getId()));
                }
            }
            String when = " at m" + live.getMonth();
            assertTrue("every template has the same standing and ordered count" + when, ordersMatch);
            assertEquals("private planner decisions match after the month" + when, loaded.getLastInvestments(), live.getLastInvestments());
            same("owned ground matches after the month" + when, loaded.getLandManager().getOwnedSqFt(), live.getLandManager().getOwnedSqFt());
            same("allocated ground matches after the month" + when, loaded.getLandManager().getAllocatedSqFt(), live.getLandManager().getAllocatedSqFt());
            same("free ground matches after the month" + when, loaded.getLandManager().getAvailableSqFt(), live.getLandManager().getAvailableSqFt());
            assertEquals("automatic orders match after the month" + when, loaded.getAutoBuilder().getOrders(), live.getAutoBuilder().getOrders());
            assertEquals("automatic land purchases match after the month" + when, loaded.getAutoBuilder().getLandOffers(), live.getAutoBuilder().getLandOffers());
            assertEquals("the automatic order details match after the month" + when,
                    new com.google.gson.Gson().toJson(loaded.getAutoBuilder().log()), new com.google.gson.Gson().toJson(live.getAutoBuilder().log()));
            if (privateOrders > 0 && live.getAutoBuilder().getOrders() > autoBefore && live.getAutoBuilder().getLandOffers() > boughtBefore) break;
        }
        assertTrue("the continuation actually placed private orders outside the automatic builder's remit (Retail: "
                + live.getLastInvestment(Sectors.RETAIL) + ")", privateOrders > 0);
        assertTrue("the continuation actually placed automatic orders", live.getAutoBuilder().getOrders() > autoBefore);
        assertTrue("the continuation actually bought ground for those orders",
                live.getAutoBuilder().getLandOffers() > boughtBefore && live.getLandManager().getOwnedSqFt() > owned);
    }

    private static long standingAndOnSite(Game game, BuildingsTemplate template) {
        BuildingsStacks stack = game.getBuildingManager().getStack(template);
        return stack == null ? 0 : stack.getQuantity() + stack.getUnderConstruction();
    }

    /**
     * EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19).
     * Game.sendBuildingSave() and loadBuildings() ran to getTemplateCount() and
     * read the index as an id: FR3's Bulk Berth took 142 while FR7's 141 was
     * not yet on the branch, and every Bulk Berth vanished across a save (the
     * playtest's "next-month income across a save", three berths' crews short).
     * The fixture causes the gap whatever the catalogue: a template nothing
     * stands is dropped from the saving city's catalogue, so the highest id
     * lies past the count, and the city stands two of the highest id.
     */
    static void everyIdCrossesASave(Path root) {
        System.out.println("\n--- every id crosses a save, the highest past a gap in the ids too ---");
        GameFiles files = new GameFiles(root.resolve("ids"), root.resolve("no-legacy"));
        Game city = new Game(files);
        quietly(() -> {
            city.newGame(Founding.defaults().withWorldSeed(2_026_101_9L));
            city.setCashForTest(Founding.WEALTHY_CASH);
            city.buildStack(template(city, "House"), 40, true);
        });
        BuildingManager bm = city.getBuildingManager();
        BuildingsTemplate highest = bm.getTemplate(bm.getMaxTemplateId());
        // ...the highest id is the Builders' Yard (id 143) since PT1-M4 and the founding stands one: the city stands two of it by
        // adding the one more, not two more (the founding's land is allocated already).
        long more = Math.max(0, 2 - bm.getQuantity(highest.getId()));
        if (more > 0) {
            bm.addStack(highest, more, true);
            city.getLandManager().allocate(highest.getLandSqFt() * more);
        }
        BuildingsTemplate dropped = null;
        for (int id = bm.getMaxTemplateId() - 1; id >= 0 && dropped == null; id--) {
            BuildingsTemplate t = bm.getTemplate(id);
            if (t != null && bm.getQuantity(id) == 0 && bm.getUnderConstructionById()[id] == 0) dropped = t;
        }
        bm.getTemplates().remove(dropped);
        assertTrue("fixture: the highest id, " + highest.getName() + "'s, lies past the template count",
                bm.getMaxTemplateId() >= bm.getTemplateCount());
        assertEquals("fixture: two of it stand", bm.getQuantity(highest.getId()), 2L);
        long[] before = new long[bm.getMaxTemplateId() + 1];
        for (int id = 0; id < before.length; id++) before[id] = bm.getTemplate(id) == null ? 0 : bm.getQuantity(id);
        assertTrue("fixture: the city saved", quietlyGet(() -> city.saveGame(1, "ids")).ok);

        Game back = new Game(files);
        quietly(() -> back.loadGameSave(1));
        BuildingManager after = back.getBuildingManager();
        assertEquals("the highest id's buildings came back", after.getQuantity(highest.getId()), 2L);
        boolean all = true;
        for (int id = 0; id < before.length; id++) {
            if (after.getTemplate(id) != null && after.getQuantity(id) != before[id]) all = false;
        }
        assertTrue("...and every id's count is the one saved", all);
    }

    /** A highway was laid and removed on otherwise empty ground: valid dated history absent from a canonical redraw. */
    static byte[] datedMapSidecar(Game city) {
        CityMap map = city.getCityMap();
        byte[] canonical = map.writeSidecar(city.getMonth());
        if (city.getMonth() < 2) throw new IllegalArgumentException("dated map fixture needs two months");
        for (CityMap.District district : map.districts()) {
            if (district.journalSize() != 0) continue;
            byte[] kinds = map.kindsOf(district, false);
            for (int plot = 0; plot < kinds.length; plot++) {
                if (kinds[plot] != 0) continue;
                district.jAppend(1, plot, 0, DistrictPlan.FIXED_HIGHWAY);
                district.jAppend(city.getMonth(), plot, DistrictPlan.FIXED_HIGHWAY, 0);
                byte[] dated = map.writeSidecar(city.getMonth());
                if (java.util.Arrays.equals(canonical, dated)) throw new IllegalStateException("journal did not change map bytes");
                return dated;
            }
        }
        throw new IllegalStateException("dated map fixture has no empty ground without an existing journal");
    }

    /** Validate fixture bytes through the production reader with the city's actual world, land and stamps. */
    static CityMap readMapSidecar(Game city, byte[] bytes) {
        return CityMap.readSidecar(bytes, city.getCityLand(), city.getLandManager()::remainingByHolding,
                city.getMapTypes(), city.getMonth(), CityMap.stampIn(bytes), city.getLandmassPicture(), city.getBridgePicture());
    }

    /** Prove these fixtures reject losing the pending sidecar, even though a canonical map still draws successfully. */
    static boolean droppedPendingMapDiffers(GameFiles files, int slot, byte[] dated) throws IOException {
        Game mutant = new Game(files);
        quietly(() -> mutant.loadGameSave(slot));
        try {
            java.lang.reflect.Field pending = Game.class.getDeclaredField("pendingCityMap");
            pending.setAccessible(true);
            if (pending.get(mutant) == null) return false;
            pending.set(mutant, null);
        } catch (ReflectiveOperationException e) {
            throw new IOException("cannot inject dropped pending map", e);
        }
        byte[] canonical = quietlyGet(() -> mutant.getCityMap().writeSidecar(mutant.getMonth()));
        return mutant.getLoadFailure() == null && !java.util.Arrays.equals(dated, canonical)
                && java.util.Arrays.equals(dated, Files.readAllBytes(files.mapFile(slot)));
    }

    /*
     * A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). The save
     * gains four fields on a city founded on the Earth - worldKind, earthLat,
     * earthLon and earthData - and SAVE_FORMAT 38, so a build before it, which
     * would put such a city on its seed's generated ground, refuses it as a
     * newer build's. What has to hold:
     *   - the format before it loads as it did: a save of format 37 has no
     *     worldKind, stands on its seed's generated world, and saved again
     *     writes its own bytes back but for the stamp of this build. SINCE
     *     0.8.5 (FR2) the floor is 40, past it: the same save stamped at the
     *     floor is what loads on its generated world, and format 37 is refused;
     *   - a generated city writes none of the four;
     *   - an Earth city - Rotterdam's window of EarthCheck's fixture - saved
     *     carries its kind, spot and data, and reloaded is the city it was:
     *     the same Earth world, the same land, its map read back from the
     *     sidecar, saved again the same bytes, and two months on the same
     *     treasury, savings and tills;
     *   - since ET1 the ground by relief rides in three keys of its own
     *     (landCentreRelief, landHoldingsRelief, landOffersRelief), parallel to
     *     the land's and widening none of its rows: the Earth city's are read
     *     back to the bit, a holding with foothill and shallow sea (Perth's
     *     window, bought by hand) round-trips, and a save without the keys
     *     reads all flat, a row of the wrong width flat for its holding;
     *   - a save naming other data than any here, a world kind this build does
     *     not know, or an Earth with no spot, is refused in words that say so,
     *     nothing of it applied and its file as it was.
     */
    static void onEarth(Path root) throws IOException {
        System.out.println("\n--- and a city on the real Earth, saved and read back; a format-37 save on its generated world ---");
        com.google.gson.Gson gson = new com.google.gson.Gson();
        String[] earthKeys = { "worldKind", "earthLat", "earthLon", "earthData" };

        // The format before: a generated city, its save written down to format 37 as 0.7.120 wrote it - and since FR2 (0.8.5)
        // stamped at the floor, GameVersion.OLDEST_LOADABLE_FORMAT, which is past 37: a save with no worldKind, at the oldest format read.
        GameFiles plainFiles = new GameFiles(root.resolve("format37"), root.resolve("no-legacy"));
        Game plain = new Game(plainFiles);
        quietly(() -> {
            plain.newGame(Founding.defaults().withWorldSeed(2_026_101_1L));
            plain.setCashForTest(Founding.WEALTHY_CASH);
            plain.buildStack(template(plain, "House"), 120, true);
            plain.buildStack(template(plain, "Convenience Store"), 2, true);
            plain.buildStack(template(plain, "Water Treatment Plant"), 1, true);
            plain.simulateMonths(3);
            plain.getCityMap();
        });
        byte[] datedPlainMap = quietlyGet(() -> datedMapSidecar(plain));
        assertTrue("fixture: generated map has a valid noncanonical dated run journal",
                readMapSidecar(plain, datedPlainMap) != null && plain.getCityMap().districts().stream().anyMatch(d -> d.journalSize() >= 2));
        assertTrue("fixture: a generated city saved", quietlyGet(() -> plain.saveGame(1, "plain")).ok);
        com.google.gson.JsonObject plainJson = com.google.gson.JsonParser.parseString(Files.readString(plainFiles.saveFile(1))).getAsJsonObject();
        boolean none = true;
        for (String k : earthKeys) none &= !plainJson.has(k);
        assertTrue("a generated city writes none of the four Earth fields", none);
        com.google.gson.JsonObject format37 = plainJson.deepCopy();
        format37.addProperty("saveFormat", GameVersion.OLDEST_LOADABLE_FORMAT);
        format37.addProperty("gameVersion", GameVersion.VERSION);
        Files.writeString(plainFiles.saveFile(2), gson.toJson(format37));
        Files.copy(plainFiles.historyFile(1), plainFiles.historyFile(2), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        if (Files.isRegularFile(plainFiles.mapFile(1))) {
            Files.copy(plainFiles.mapFile(1), plainFiles.mapFile(2), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        Game older = new Game(plainFiles);
        quietly(() -> older.loadGameSave(2));
        rememberBranchSource(older, 2);
        long seed = plainJson.get("worldSeed").getAsLong();
        assertTrue("a save at the floor with no worldKind loads, on its seed's generated world (format 37 until FR2)",
                older.getLoadFailure() == null && !older.getFounding().isOnEarth()
                        && older.getFounding().getWorldKey().equals(World.Key.generated(seed)) && older.getWorld() == World.of(seed)
                        && older.getCityLand().key().equals(World.Key.generated(seed)) && older.getMonth() == plain.getMonth());
        older.getCityMap();
        assertTrue("...its land and map the city's that wrote it", older.getCityLand().same(plain.getCityLand())
                && older.hasCityMap() && older.getCityMap().same(plain.getCityMap())
                && java.util.Arrays.equals(datedPlainMap, older.getCityMap().writeSidecar(older.getMonth())));
        assertTrue("fixture: dropping the generated city's pending map draws different bytes without changing the source",
                droppedPendingMapDiffers(plainFiles, 2, datedPlainMap));
        assertTrue("saved again", quietlyGet(() -> older.saveGame(3, "plain")).ok);
        com.google.gson.JsonObject again = com.google.gson.JsonParser.parseString(Files.readString(plainFiles.saveFile(3))).getAsJsonObject();
        java.util.List<String> moved = jsonDiff(format37, again, java.util.Set.of("saveFormat", "gameVersion", "savedAt", "savePairToken",
                "timelineId", "timelineAncestors", "historyOrigin"));
        assertTrue("...and writes every city figure back with this build's stamp and its separately proved native continuation", moved.isEmpty()
                && again.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT && again.get("gameVersion").getAsString().equals(GameVersion.VERSION));
        if (!moved.isEmpty()) System.out.println("     moved: " + moved);
        assertTrue("the generated city's actual native continuation reopens with proved identity or cutoff and intact owned origins", writtenContinuationPair(older, 3));
        assertTrue("a format-37 save is refused since 0.8.5: FR2's floor (40) is past the format an Earth city was first written in"
                        + " (until then the floor stayed below it)",
                GameVersion.isNoLongerReadable(EarthSite.EARTH_FORMAT - 1) && GameVersion.isNoLongerReadable(37)
                        && !GameVersion.isNoLongerReadable(GameVersion.OLDEST_LOADABLE_FORMAT) && GameVersion.SAVE_FORMAT >= EarthSite.EARTH_FORMAT);

        // An Earth city: Rotterdam's window of EarthCheck's fixture.
        byte[] fixture = EarthCheck.resource(EarthCheck.FIXTURE);
        assertTrue("fixture: EarthCheck's fixture is beside the classes", fixture != null);
        if (fixture == null) return;
        String id = EarthTerrain.use(EarthData.of(fixture));
        double lat = 51.90625, lon = 4.48125;
        World.Key key = World.Key.earth(4127, lat, lon, id);
        GameFiles earthFiles = new GameFiles(root.resolve("earth"), root.resolve("no-legacy"));
        Game city = new Game(earthFiles);
        quietly(() -> {
            city.newGame(Founding.custom("Rotterdam", Founding.WEALTHY_CASH, Founding.WEALTHY_RESERVE_USD, .02).withWorldKey(key));
            city.buildStack(template(city, "House"), 150, true);
            city.buildStack(template(city, "Convenience Store"), 3, true);
            city.buildStack(template(city, "Water Treatment Plant"), 1, true);
            city.buildStack(template(city, "Construction Depot"), 1, true);
            city.simulateMonths(4);
            city.getCityMap();
        });
        assertTrue("fixture: a city founded on the real Earth, played four months", city.getWorld().isEarth()
                && city.getFounding().getWorldKey().equals(key) && city.getMonth() == 5);
        byte[] datedEarthMap = quietlyGet(() -> datedMapSidecar(city));
        assertTrue("fixture: Earth map has a valid noncanonical dated run journal",
                readMapSidecar(city, datedEarthMap) != null && city.getCityMap().districts().stream().anyMatch(d -> d.journalSize() >= 2));
        assertTrue("saved", quietlyGet(() -> city.saveGame(1, "on Earth")).ok);
        com.google.gson.JsonObject earthJson = com.google.gson.JsonParser.parseString(Files.readString(earthFiles.saveFile(1))).getAsJsonObject();
        assertTrue("the save carries its kind, its spot and its data, and its seed (0.7.121)",
                earthJson.get("worldKind").getAsString().equals("EARTH") && earthJson.get("earthLat").getAsDouble() == lat
                        && earthJson.get("earthLon").getAsDouble() == lon && earthJson.get("earthData").getAsString().equals(id)
                        && earthJson.get("worldSeed").getAsLong() == 4127 && earthJson.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT);
        DataSave read = gson.fromJson(Files.readString(earthFiles.saveFile(1)), DataSave.class);
        assertTrue("...read back as the same key", read.isOnEarth() && read.getFounding(.02).getWorldKey().equals(key)
                && read.getEarthLat() == lat && read.getEarthLon() == lon && id.equals(read.getEarthData()) && read.earthProblem() == null);
        Game back = new Game(earthFiles);
        quietly(() -> back.loadGameSave(1));
        rememberBranchSource(back, 1);
        back.getCityMap();
        assertTrue("an Earth city reloaded stands on the same Earth world, its land the same, its map read back",
                back.getLoadFailure() == null && back.getFounding().getWorldKey().equals(key) && back.getWorld() == World.of(key)
                        && back.getCityLand().same(city.getCityLand()) && back.hasCityMap() && back.getCityMap().same(city.getCityMap())
                        && java.util.Arrays.equals(datedEarthMap, back.getCityMap().writeSidecar(back.getMonth())));
        assertTrue("fixture: dropping the Earth city's pending map draws different bytes without changing the source",
                droppedPendingMapDiffers(earthFiles, 1, datedEarthMap));
        assertTrue("saved again", quietlyGet(() -> back.saveGame(2, "on Earth")).ok);
        com.google.gson.JsonObject earthAgain = com.google.gson.JsonParser.parseString(Files.readString(earthFiles.saveFile(2))).getAsJsonObject();
        java.util.List<String> earthMoved = jsonDiff(earthJson, earthAgain, java.util.Set.of("savedAt", "savePairToken",
                "timelineId", "timelineAncestors", "historyOrigin"));
        assertTrue("...and writes every city figure unchanged on its separately proved native continuation", earthMoved.isEmpty());
        if (!earthMoved.isEmpty()) System.out.println("     moved: " + earthMoved);
        assertTrue("the Earth city's actual native continuation reopens with proved identity or cutoff and intact owned origins", writtenContinuationPair(back, 2));
        quietly(() -> { city.simulateMonths(2); back.simulateMonths(2); });
        same("two months on: the treasury", back.getCash(), city.getCash());
        same("...the households' savings", back.getHouseholdBalance().totalSavings(), city.getHouseholdBalance().totalSavings());
        boolean tills = true;
        for (String k : Sectors.KEYS) tills &= back.getEconomyManager().getSectorCash(k) == city.getEconomyManager().getSectorCash(k);
        assertTrue("...and every sector's till", tills);
        assertTrue("a map sidecar names its world's whole key: an Earth map is not this seed's generated world's",
                CityMap.worldId(key) != CityMap.worldId(World.Key.generated(4127)) && CityMap.worldId(World.Key.generated(4127)) == 4127);

        // THE GROUND BY RELIEF (ET1, spec-earth2-terrain 3.3): three keys of their own beside the land's - the centre's, each holding's
        // and each offer's dry ground by relief and its shallow sea, parallel to landCentre, landHoldings and landOffers, none of whose
        // rows is widened. Written with the land, read back with it; a save without them reads all flat.
        assertTrue("the save carries the ground by relief in keys of its own, a row for each holding and each offer standing (ET1)",
                earthJson.has("landCentreRelief") && earthJson.getAsJsonArray("landCentreRelief").size() == CityLand.RELIEF_AREAS
                        && earthJson.getAsJsonArray("landHoldingsRelief").size() == earthJson.getAsJsonArray("landHoldings").size()
                        && earthJson.getAsJsonArray("landOffersRelief").size() == earthJson.getAsJsonArray("landOffers").size()
                        && earthJson.getAsJsonArray("landOffersRelief").size() > 0);
        assertTrue("...and no row of the land's own is wider for it: GD4's centre 26, a holding 33, an offer 31",
                earthJson.getAsJsonArray("landCentre").size() == CityLand.CENTRE_FIELDS && CityLand.CENTRE_FIELDS == 26
                        && earthJson.getAsJsonArray("landOffers").get(0).getAsJsonArray().size() == LandParcel.OFFER_FIELDS && LandParcel.OFFER_FIELDS == 31
                        && LandParcel.PURCHASE_FIELDS == 33);
        assertTrue("...read back, the relief is the city's: its centre's, each holding's and each offer's, to the bit",
                java.util.Arrays.equals(read.getLandCentreRelief(), city.getCityLand().centreReliefState())
                        && java.util.Arrays.deepEquals(read.getLandHoldingsRelief(), city.getCityLand().holdingsReliefState())
                        && java.util.Arrays.deepEquals(read.getLandOffersRelief(), city.getLandManager().getMarket().getOffersReliefState()));
        // WHO SELLS EACH OFFER (WN5): the Earth city's offers name their sellers where the world file is here, and the save carries them in a key of its
        // own, a row for each offer; without the file no seller is named and the key is not written.
        boolean named = city.getLandSellers() != null;
        assertTrue("the Earth city's save carries who sells each offer, a row for each, where the world file names the sellers - and no key where it does not (WN5)",
                named == earthJson.has("landOffersSellers")
                        && (!named || (earthJson.getAsJsonArray("landOffersSellers").size() == earthJson.getAsJsonArray("landOffers").size()
                        && city.getLandManager().getMarket().getListing().stream().allMatch(p -> !p.getSellers().isEmpty())
                        && java.util.Arrays.deepEquals(read.getLandOffersSellers(), city.getLandManager().getMarket().getOffersSellersState())
                        && back.getLandManager().getMarket().getListing().size() == city.getLandManager().getMarket().getListing().size())));
        boolean sellersBack = named;
        for (int i = 0; sellersBack && i < city.getLandManager().getMarket().getListing().size(); i++) {
            sellersBack &= back.getLandManager().getMarket().getListing().get(i).same(city.getLandManager().getMarket().getListing().get(i));
        }
        assertTrue("...and reloaded the Earth city stands the same offers, sellers and all, and the same nations sell its ground" + (named ? "" : " (no world file here: none)"),
                !named ? back.getLandSellers() == null : sellersBack && back.getLandSellers() != null && back.getLandSellers().host() == city.getLandSellers().host());
        // A holding with foothill and shallow sea in it: Perth's window of the fixture, bought by hand (LandCheck.handBuy()) - the
        // condition caused, with no file named - written through DataSave and read back, then read with the keys gone.
        double[] perth = null;
        byte[] expect = EarthCheck.resource(EarthCheck.EXPECT);
        for (String line : new String(expect, java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
            String[] f = line.split("\t", -1);
            if (f.length > 4 && f[1].equals("window") && f[2].equals("Perth")) perth = new double[] { Double.parseDouble(f[3]), Double.parseDouble(f[4]) };
        }
        assertTrue("fixture: Perth's window", perth != null);
        if (perth != null) {
            World.Key hillKey = World.Key.earth(4127, perth[0], perth[1], id);
            CityLand hills = LandManager.foundingLand(hillKey);
            LandCheck.handBuy(hills, 3, 3);
            boolean foothill = false, shallow = false;
            for (CityLand.Purchase p : hills.purchases()) {
                foothill |= p.offer().getReliefKm2(CityLand.RELIEF_FOOTHILL) > 0;
                shallow |= p.offer().getReliefKm2(CityLand.RELIEF_SHALLOW) > 0;
            }
            assertTrue("fixture: Perth's city holds a purchase with foothill in it and one with shallow sea", foothill && shallow);
            GameFiles reliefFiles = new GameFiles(root.resolve("relief"), root.resolve("no-legacy"));
            DataSave ds = new DataSave();
            ds.setCityLand(hills.centreState(), hills.centreRectsState(), hills.holdingsState(), hills.partFieldsState(), hills.convertedState(),
                    new double[0][], 1, null, null, 0);
            ds.setCityLandRelief(hills.centreReliefState(), hills.holdingsReliefState(), new double[0][]);
            assertTrue("fixture: the land with its relief wrote itself", ds.saveGame(reliefFiles, 1).ok);
            com.google.gson.JsonObject withKeys = com.google.gson.JsonParser.parseString(Files.readString(reliefFiles.saveFile(1))).getAsJsonObject();
            DataSave got = gson.fromJson(withKeys, DataSave.class);
            CityLand back2 = CityLand.restore(hillKey, got.getLandCentre(), got.getLandCentreRects(), got.getLandHoldings(), got.getLandPartFields(),
                    got.getLandConverted(), got.getLandCentreRelief(), got.getLandHoldingsRelief());
            assertTrue("a holding with foothill and shallow sea round-trips: the land rebuilt from the file is the land written, every relief figure of it",
                    back2 != null && hills.same(back2) && back2.totalReliefKm2(CityLand.RELIEF_FOOTHILL) == hills.totalReliefKm2(CityLand.RELIEF_FOOTHILL)
                            && back2.totalReliefKm2(CityLand.RELIEF_SHALLOW) == hills.totalReliefKm2(CityLand.RELIEF_SHALLOW)
                            && back2.totalReliefKm2(CityLand.RELIEF_FOOTHILL) > 0 && back2.totalReliefKm2(CityLand.RELIEF_SHALLOW) > 0);
            boolean eachHolding = back2 != null && back2.purchases().size() == hills.purchases().size();
            for (int i = 0; eachHolding && i < hills.purchases().size(); i++) {
                eachHolding &= java.util.Arrays.equals(back2.purchases().get(i).offer().reliefRow(), hills.purchases().get(i).offer().reliefRow());
            }
            assertTrue("...each holding's own row, the foothill in this one and the shallow sea in that", eachHolding);
            // The offer's row too, through LandParcel's records, on a hand-set row (an offer taken from the city's holdings).
            LandParcel one = hills.purchases().get(0).offer();
            double[] row = one.reliefRow();
            row[CityLand.RELIEF_FOOTHILL] += 0.0005;
            row[CityLand.RELIEF_FLAT] = Math.max(0, row[CityLand.RELIEF_FLAT] - 0.0005);
            LandParcel handSet = LandParcel.fromOfferRow(one.offerRow(), row);
            assertTrue("an offer whose relief row is set by hand reads it back through its record, and the record is still 29 wide",
                    java.util.Arrays.equals(handSet.reliefRow(), row) && handSet.offerRow().length == LandParcel.OFFER_FIELDS);
            // The keys gone (every save before ET1, and a generated city's before it wrote them): all flat.
            com.google.gson.JsonObject without = withKeys.deepCopy();
            for (String k : new String[] { "landCentreRelief", "landHoldingsRelief", "landOffersRelief" }) without.remove(k);
            DataSave bare = gson.fromJson(without, DataSave.class);
            assertTrue("a save without the three keys has none of them", bare.getLandCentreRelief() == null && bare.getLandHoldingsRelief() == null
                    && bare.getLandOffersRelief() == null);
            CityLand flatBack = CityLand.restore(hillKey, bare.getLandCentre(), bare.getLandCentreRects(), bare.getLandHoldings(), bare.getLandPartFields(),
                    bare.getLandConverted(), bare.getLandCentreRelief(), bare.getLandHoldingsRelief());
            boolean allFlat = flatBack != null && flatBack.centreReliefKm2(CityLand.RELIEF_FLAT) == flatBack.centreKm2(CityLand.DRY)
                    && flatBack.totalReliefKm2(CityLand.RELIEF_FLAT) == flatBack.totalKm2(CityLand.DRY);
            for (int i = CityLand.RELIEF_FOOTHILL; allFlat && i < CityLand.RELIEF_AREAS; i++) allFlat &= flatBack.totalReliefKm2(i) == 0;
            for (CityLand.Purchase p : flatBack == null ? java.util.List.<CityLand.Purchase>of() : flatBack.purchases()) {
                allFlat &= p.offer().getReliefKm2(CityLand.RELIEF_FLAT) == p.offer().getDryKm2();
            }
            assertTrue("...reads all flat: the dry ground flat in the centre, in the total and in every holding, nothing steep, nothing shallow (never refused)",
                    allFlat && flatBack != null && !hills.same(flatBack));
            double[] tooShort = java.util.Arrays.copyOf(hills.holdingsReliefState()[0], 3);
            double[][] oneShort = hills.holdingsReliefState();
            oneShort[0] = tooShort;
            CityLand mended = CityLand.restore(hillKey, got.getLandCentre(), got.getLandCentreRects(), got.getLandHoldings(), got.getLandPartFields(),
                    got.getLandConverted(), got.getLandCentreRelief(), oneShort);
            assertTrue("a relief row of the wrong width reads that holding flat and leaves the rest as saved",
                    mended != null && mended.purchases().get(0).offer().getReliefKm2(CityLand.RELIEF_FLAT) == mended.purchases().get(0).offer().getDryKm2()
                            && java.util.Arrays.equals(mended.purchases().get(1).offer().reliefRow(), hills.purchases().get(1).offer().reliefRow()));
            LandMarket market = new LandMarket();
            market.attach(hills);
            market.restoreOffers(new double[][] { one.offerRow() }, new double[][] { row }, 99);
            LandMarket noRelief = new LandMarket();
            noRelief.attach(hills);
            noRelief.restoreOffers(new double[][] { one.offerRow() }, null, 99);
            assertTrue("a land office restoring an offer reads its relief row, and with none reads it all flat",
                    java.util.Arrays.equals(market.getListing().get(0).reliefRow(), row)
                            && noRelief.getListing().get(0).getReliefKm2(CityLand.RELIEF_FLAT) == one.getDryKm2()
                            && noRelief.getListing().get(0).getReliefKm2(CityLand.RELIEF_SHALLOW) == 0);
        }

        // WHERE THE TERMINALS STAND (ET5, 2026-10-25; Landmasses): a city with a sea terminal off its home landmass writes one key, "landmasses" -
        // the landmass ids of its terminals' standing, on-site and stopped units, oldest first - and a city on one landmass writes none. Read back
        // it puts every terminal where it stood; written again it is the same bytes but its time; a save without the key reads every terminal at home
        // and is not refused; a row of a template that is no terminal is passed over; and an Earth save of the format before it is refused in words.
        assertTrue("a city on one landmass writes no \"landmasses\" key (its save is the old bytes)", !earthJson.has("landmasses") && city.getLandManager().landmassState() == null);
        {
            World islandWorld = World.of(key);
            long[] tip = LandmassCheck.plotOf(islandWorld, 51.848, 3.998);
            LandmassCheck.Square island = LandmassCheck.squareWith(islandWorld, 648, tip[0], tip[1], 40, s -> s.pure() && s.onId() >= 2000 && s.shore() >= 20);
            assertTrue("fixture: a square of Goeree-Overflakkee with dry ground and shore, found by search with the model's own reader", island != null);
            if (island != null) {
                GameFiles isleFiles = new GameFiles(root.resolve("island"), root.resolve("no-legacy"));
                Game isle = new Game(isleFiles);
                quietly(() -> {
                    isle.newGame(Founding.custom("Rotterdam", Founding.WEALTHY_CASH, Founding.WEALTHY_RESERVE_USD, .02).withWorldKey(key));
                    isle.buildStack(template(isle, "House"), 60, true);
                    isle.getLandManager().buyRectForTest(island.x0(), island.y0(), island.x0() + LandmassCheck.SQUARE, island.y0() + LandmassCheck.SQUARE, isle.getMonth());
                    isle.choosePortLandmass(template(isle, "General Cargo Terminal"), 648);
                    isle.buildStack(template(isle, "General Cargo Terminal"), 1, true);
                    isle.simulateMonths(2);
                });
                int terminal = template(isle, "General Cargo Terminal").getId();
                assertTrue("fixture: a terminal stands on the island, which owns shore the city bought and no port at home links", isle.getLandManager().getLandmasses().portsOn(648)[Ports.Cargo.GENERAL.ordinal()] == 1
                        && !isle.getLandManager().getLandmasses().linked(648) && isle.getLandManager().landmassState() != null);
                assertTrue("saved", quietlyGet(() -> isle.saveGame(10, "island")).ok);
                com.google.gson.JsonObject isleJson = com.google.gson.JsonParser.parseString(Files.readString(isleFiles.saveFile(10))).getAsJsonObject();
                com.google.gson.JsonObject placed = isleJson.has("landmasses") ? isleJson.getAsJsonObject("landmasses") : null;
                assertTrue("the save carries the key \"landmasses\", a row for the terminal's template with the island's id for its one standing unit, and nothing leaving",
                        placed != null && placed.getAsJsonArray("ports").size() == 1 && placed.getAsJsonArray("ports").get(0).getAsJsonObject().get("template").getAsInt() == terminal
                                && placed.getAsJsonArray("ports").get(0).getAsJsonObject().getAsJsonArray("standing").size() == 1
                                && placed.getAsJsonArray("ports").get(0).getAsJsonObject().getAsJsonArray("standing").get(0).getAsInt() == 648
                                && (!placed.has("leaving") || placed.getAsJsonArray("leaving").size() == 0) && isleJson.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT && GameVersion.SAVE_FORMAT >= EarthSite.LANDMASS_FORMAT);
                Game isleBack = new Game(isleFiles);
                quietly(() -> isleBack.loadGameSave(10));
                rememberBranchSource(isleBack, 10);
                assertTrue("read back, the terminal stands on the island again and the land is the same", isleBack.getLoadFailure() == null
                        && isleBack.getLandManager().getLandmasses().portsOn(648)[Ports.Cargo.GENERAL.ordinal()] == 1 && !isleBack.getLandManager().getLandmasses().linked(648)
                        && isleBack.getCityLand().same(isle.getCityLand()) && new com.google.gson.Gson().toJson(isleBack.getLandManager().landmassState()).equals(new com.google.gson.Gson().toJson(isle.getLandManager().landmassState())));
                assertTrue("saved again", quietlyGet(() -> isleBack.saveGame(10, "island")).ok);
                com.google.gson.JsonObject isleAgain = com.google.gson.JsonParser.parseString(Files.readString(isleFiles.saveFile(10))).getAsJsonObject();
                java.util.List<String> isleMoved = jsonDiff(isleJson, isleAgain, java.util.Set.of("savedAt", "savePairToken",
                        "timelineId", "timelineAncestors", "historyOrigin"));
                assertTrue("...and writes every city figure unchanged on its separately proved native continuation", isleMoved.isEmpty());
                if (!isleMoved.isEmpty()) System.out.println("     moved: " + isleMoved);
                assertTrue("the island city's actual native continuation reopens with proved identity or cutoff and intact owned origins", writtenContinuationPair(isleBack, 10));
                // Without the key: all home.
                com.google.gson.JsonObject stripped = isleJson.deepCopy();
                stripped.remove("landmasses");
                Files.writeString(isleFiles.saveFile(10), gson.toJson(stripped));
                Game keyless = new Game(isleFiles);
                quietly(() -> keyless.loadGameSave(10));
                assertTrue("a save without the key loads - it is not refused - and reads every terminal at home: none on the island, none placed",
                        keyless.getLoadFailure() == null && keyless.getLandManager().landmassState() == null
                                && keyless.getLandManager().getLandmasses().portsOn(648)[Ports.Cargo.GENERAL.ordinal()] == 0
                                && keyless.getLandManager().getLandmasses().portsOn(keyless.getLandManager().getLandmasses().home())[Ports.Cargo.GENERAL.ordinal()] == 1);
                // A bad row: a template that is no terminal.
                com.google.gson.JsonObject odd = isleJson.deepCopy();
                com.google.gson.JsonObject nonsense = new com.google.gson.JsonObject();
                nonsense.addProperty("template", template(isle, "House").getId());
                com.google.gson.JsonArray ids = new com.google.gson.JsonArray();
                ids.add(648);
                nonsense.add("standing", ids);
                odd.getAsJsonObject("landmasses").getAsJsonArray("ports").add(nonsense);
                Files.writeString(isleFiles.saveFile(10), gson.toJson(odd));
                Game oddBack = new Game(isleFiles);
                quietly(() -> oddBack.loadGameSave(10));
                assertTrue("a row of a template that is no terminal is passed over (not refused): the terminal's row stands alone", oddBack.getLoadFailure() == null
                        && oddBack.getLandManager().landmassState() != null && oddBack.getLandManager().landmassState().ports.size() == 1
                        && oddBack.getLandManager().landmassState().ports.get(0).template == terminal);
                // An Earth save of the format before it is refused, in the landmass words.
                com.google.gson.JsonObject beforeLandmasses = isleJson.deepCopy();
                beforeLandmasses.addProperty("saveFormat", EarthSite.LANDMASS_FORMAT - 1);
                Files.writeString(isleFiles.saveFile(10), gson.toJson(beforeLandmasses));
                Game refused = new Game(isleFiles);
                quietly(() -> refused.loadGameSave(10));
                // Since WN3 the floor (48) stands above the landmasses' format (47): a save before them is the floor's to refuse, in its words, and the
                // landmass words are for a save between the two floors, which no build can write while the general floor is the higher.
                if (EarthSite.LANDMASS_FORMAT - 1 >= GameVersion.OLDEST_LOADABLE_FORMAT) {
                    assertEquals("an Earth save of the format before the landmasses (" + (EarthSite.LANDMASS_FORMAT - 1) + ") is refused in the words saying so", refused.getLoadFailure(), EarthSite.BEFORE_LANDMASS_WORDS);
                } else {
                    assertTrue("an Earth save of the format before the landmasses (" + (EarthSite.LANDMASS_FORMAT - 1) + "), now under the floor ("
                            + GameVersion.OLDEST_LOADABLE_FORMAT + "), is refused by the floor, in its words, and nothing of it applied",
                            refused.getLoadFailure() != null && refused.getLoadFailure().contains("can no longer read") && refused.getMonth() == 1);
                }

                // THE LONG BRIDGES (ET6, 2026-10-26; Bridges): a city with a bridge built or building writes one key, "bridges" - a row for each, its
                // template, kind, state, landings, landmasses, length, depths and corner plots - and a city with none writes none. Read back it puts every
                // bridge where it ran and the island linked; written again it is the same bytes but its time; a save without the key reads none and is
                // not refused; a row of a template that is no bridge, or of a kind the game does not know, is passed over. No format bump (no old save reads wrongly).
                assertTrue("a city with no bridge writes no \"bridges\" key (its save is the old bytes), and the island city of the landmasses' block writes none either",
                        !earthJson.has("bridges") && city.getLandManager().bridgeState() == null && !isleJson.has("bridges") && isle.getLandManager().bridgeState() == null);
                GameFiles bridgeFiles = new GameFiles(root.resolve("bridge"), root.resolve("no-legacy"));
                Game bridged = new Game(bridgeFiles);
                quietly(() -> {
                    bridged.newGame(Founding.custom("Rotterdam", Founding.WEALTHY_CASH, Founding.WEALTHY_RESERVE_USD, .02).withWorldKey(key));
                    bridged.buildStack(template(bridged, "House"), 60, true);
                    bridged.buildStack(template(bridged, "Construction Depot"), 2, true);
                    bridged.getLandManager().buyRectForTest(island.x0(), island.y0(), island.x0() + LandmassCheck.SQUARE, island.y0() + LandmassCheck.SQUARE, bridged.getMonth());
                    BridgeCheck.LiveGround crossing = new BridgeCheck.LiveGround(bridged.getLandManager().getLandmasses());
                    BridgeCheck.channelInto(crossing, bridged.getLandManager().getLandmasses().home(), 648, 14, 3, World.SHALLOW, 10);
                    bridged.setBridgeGroundForTest(crossing);
                    bridged.chooseBridgeLandmass(template(bridged, "Road Bridge"), 648);
                    bridged.buildStack(template(bridged, "Road Bridge"), 1, true);
                    bridged.chooseBridgeLandmass(template(bridged, "Rail Bridge"), 648);
                    bridged.buildStack(template(bridged, "Rail Bridge"), 1, false);
                    bridged.simulateMonths(2);
                });
                Landmasses bl = bridged.getLandManager().getLandmasses();
                Bridges.State bridgeState = bridged.getLandManager().bridgeState();
                assertTrue("fixture: a Road Bridge stands (built at once) and a Rail Bridge is on site, over a crossing the survey found; the island is linked by the one that stands",
                        bridgeState != null && bridgeState.bridges.size() == 2 && bridgeState.bridges.get(0).state == Bridges.STANDING && bridgeState.bridges.get(1).state == Bridges.ON_SITE
                                && bl.linked(648) && !bl.anyUnlinked());
                assertTrue("saved", quietlyGet(() -> bridged.saveGame(10, "bridged")).ok);
                com.google.gson.JsonObject bridgedJson = com.google.gson.JsonParser.parseString(Files.readString(bridgeFiles.saveFile(10))).getAsJsonObject();
                assertTrue("the save carries the key \"bridges\", a row for each bridge, and the format of every Earth save of this build (no bump)",
                        bridgedJson.has("bridges") && bridgedJson.getAsJsonObject("bridges").getAsJsonArray("bridges").size() == 2 && bridgedJson.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT);
                Game bridgedBack = new Game(bridgeFiles);
                quietly(() -> bridgedBack.loadGameSave(10));
                rememberBranchSource(bridgedBack, 10);
                assertTrue("read back, the bridges run where they ran, the one that stands links the island, and the land is the same", bridgedBack.getLoadFailure() == null
                        && new com.google.gson.Gson().toJson(bridgedBack.getLandManager().bridgeState()).equals(new com.google.gson.Gson().toJson(bridgeState))
                        && bridgedBack.getLandManager().getLandmasses().linked(648) && bridgedBack.getBridges().count(Bridges.STANDING) == 1 && bridgedBack.getBridges().count(Bridges.ON_SITE) == 1
                        && bridgedBack.getCityLand().same(bridged.getCityLand()));
                assertTrue("saved again", quietlyGet(() -> bridgedBack.saveGame(10, "bridged")).ok);
                com.google.gson.JsonObject bridgedAgain = com.google.gson.JsonParser.parseString(Files.readString(bridgeFiles.saveFile(10))).getAsJsonObject();
                java.util.List<String> bridgedMoved = jsonDiff(bridgedJson, bridgedAgain, java.util.Set.of("savedAt", "savePairToken",
                        "timelineId", "timelineAncestors", "historyOrigin"));
                assertTrue("...and writes every city figure unchanged on its separately proved native continuation", bridgedMoved.isEmpty());
                if (!bridgedMoved.isEmpty()) System.out.println("     moved: " + bridgedMoved);
                assertTrue("the bridged city's actual native continuation reopens with proved identity or cutoff and intact owned origins", writtenContinuationPair(bridgedBack, 10));
                com.google.gson.JsonObject unbridged = bridgedJson.deepCopy();
                unbridged.remove("bridges");
                Files.writeString(bridgeFiles.saveFile(10), gson.toJson(unbridged));
                Game bridgeless = new Game(bridgeFiles);
                quietly(() -> bridgeless.loadGameSave(10));
                assertTrue("a save without the key loads - it is not refused - and reads no bridge: none recorded, the island unlinked",
                        bridgeless.getLoadFailure() == null && bridgeless.getLandManager().bridgeState() == null && bridgeless.getBridges().size() == 0
                                && !bridgeless.getLandManager().getLandmasses().linked(648));
                com.google.gson.JsonObject oddBridges = bridgedJson.deepCopy();
                com.google.gson.JsonObject notABridge = new com.google.gson.JsonObject();
                notABridge.addProperty("template", template(bridged, "House").getId());
                notABridge.addProperty("kind", "ROAD");
                oddBridges.getAsJsonObject("bridges").getAsJsonArray("bridges").add(notABridge);
                com.google.gson.JsonObject unknownKind = new com.google.gson.JsonObject();
                unknownKind.addProperty("template", template(bridged, "Road Bridge").getId());
                unknownKind.addProperty("kind", "FERRY");
                oddBridges.getAsJsonObject("bridges").getAsJsonArray("bridges").add(unknownKind);
                Files.writeString(bridgeFiles.saveFile(10), gson.toJson(oddBridges));
                Game oddBridged = new Game(bridgeFiles);
                quietly(() -> oddBridged.loadGameSave(10));
                assertTrue("a row of a template that is no bridge, and one of a kind the game does not know, are passed over (not refused): the two real bridges stand alone",
                        oddBridged.getLoadFailure() == null && oddBridged.getBridges().size() == 2 && oddBridged.getLandManager().getLandmasses().linked(648));
            }
        }

        // Refused: other data, an unknown kind, no spot.
        String nobody = "earth-1:" + "0".repeat(64);
        Object[][] bad = {
                { "earthData", nobody, EarthSite.loadProblem(nobody, lat, lon) },
                { "worldKind", "MARS", "This city stands on a world this build does not know (MARS)." },
                { "earthLat", null, EarthSite.loadProblem(id, null, lon) } };
        int slot = 3;
        java.util.Map<String, byte[]> before = null;
        for (Object[] b : bad) {
            com.google.gson.JsonObject o = earthJson.deepCopy();
            if (b[1] == null) o.remove((String) b[0]); else o.addProperty((String) b[0], (String) b[1]);
            Files.writeString(earthFiles.saveFile(slot), gson.toJson(o));
            Files.copy(earthFiles.historyFile(1), earthFiles.historyFile(slot), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            before = folderBytes(root.resolve("earth"));
            Game turned = new Game(earthFiles);
            int at = slot;
            quietly(() -> turned.loadGameSave(at));
            java.util.Map<String, byte[]> after = folderBytes(root.resolve("earth"));
            boolean untouched = after.keySet().equals(before.keySet());
            for (String n : before.keySet()) untouched &= java.util.Arrays.equals(before.get(n), after.get(n));
            assertEquals("a save with " + b[0] + " " + (b[1] == null ? "missing" : b[1].toString().length() > 12 ? "of other data" : b[1])
                    + " is refused in words saying so", turned.getLoadFailure(), b[2]);
            assertTrue("...nothing of it applied, and every file as it was", turned.getMonth() == 1 && untouched);
            slot++;
        }
    }

    /**
     * A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). Until FW1
     * loadGameSave() rebuilt the world before it read the save, so a save it
     * then refused - below the floor, or from a newer build - replaced the
     * city in play with a blank one though nothing loaded: from the pause
     * menu, the player's city gone. The fixture is a city loaded and running
     * (month past 1, its own managers); it is handed both refused saves, and
     * what it would write before and after must be the same, its managers
     * the same objects, and the refusal the words naming the build that
     * opens the save.
     */
    static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild,
                                        com.google.gson.JsonObject newerSave) throws IOException {
        System.out.println("\n--- and a refused save loaded into a running city leaves that city as it was ---");

        String newerBuild = "FW1-future";
        com.google.gson.JsonObject future = newerSave.deepCopy();
        future.addProperty("gameVersion", newerBuild);
        Files.writeString(files.saveFile(5), new com.google.gson.Gson().toJson(future));

        BuildingManager managerBefore = running.getBuildingManager();
        EconomyManager economyBefore = running.getEconomyManager();
        int monthBefore = running.getMonth();
        double cashBefore = running.getCash();
        assertTrue("fixture: the city is loaded and running, past month 1", monthBefore > 1 && running.getLoadFailure() == null);
        assertTrue("fixture: slot 2 is below the floor and slot 5 from a newer build",
                files.readHeader(2).isNoLongerReadable() && files.readHeader(5).isFromNewerBuild());

        quietly(() -> running.saveGame(6, "before"));
        running.awaitSaves();
        String before = Files.readString(files.saveFile(6));

        quietly(() -> running.loadGameSave(2));
        assertEquals("the save below the floor is refused, naming the build that still opens it",
                running.getLoadFailure(), GameVersion.noLongerReadable(olderBuild));
        assertTrue("...and the city in play is the same city: its managers the same objects, its month and cash",
                running.getBuildingManager() == managerBefore && running.getEconomyManager() == economyBefore
                        && running.getMonth() == monthBefore && running.getCash() == cashBefore);

        quietly(() -> running.loadGameSave(5));
        assertEquals("the newer build's save is refused, naming the build that opens it",
                running.getLoadFailure(), GameVersion.fromNewerBuild(newerBuild));
        assertTrue("...words that name that build and this one",
                running.getLoadFailure() != null && running.getLoadFailure().contains(newerBuild)
                        && running.getLoadFailure().contains(GameVersion.VERSION));
        assertTrue("...and the city in play is still the same city",
                running.getBuildingManager() == managerBefore && running.getEconomyManager() == economyBefore
                        && running.getMonth() == monthBefore && running.getCash() == cashBefore);

        quietly(() -> running.saveGame(7, "before"));
        running.awaitSaves();
        String after = Files.readString(files.saveFile(7));
        java.util.List<String> moved = jsonDiff(com.google.gson.JsonParser.parseString(before).getAsJsonObject(),
                com.google.gson.JsonParser.parseString(after).getAsJsonObject(), java.util.Set.of("savedAt", "savePairToken"));
        assertTrue("...and what it saves after both refusals is what it saved before them, key for key"
                + (moved.isEmpty() ? "" : " (moved: " + moved + ")"), moved.isEmpty());
    }

    /** The keys two saves differ on, by name and value, but those left out. */
    static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except) {
        java.util.List<String> out = new java.util.ArrayList<>();
        java.util.Set<String> keys = new java.util.TreeSet<>(a.keySet());
        keys.addAll(b.keySet());
        for (String k : keys) {
            if (except.contains(k)) continue;
            if (!java.util.Objects.equals(a.get(k), b.get(k))) out.add(k);
        }
        return out;
    }

    /** The console, as the harness found it: where quietly() puts the narration back. */
    static final java.io.PrintStream REAL_OUT = System.out;

    /** Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. */
    static boolean restoredWithoutSellers(LandMarket from) {
        LandManager back = new LandManager();
        back.updateMarket(0);
        back.getMarket().restoreOffers(from.getOffersState(), from.getOffersReliefState(), null, from.getNextOfferId());
        boolean whole = back.getMarket().getListing().size() == from.getListing().size() && !from.getListing().isEmpty();
        for (LandParcel p : back.getMarket().getListing()) whole &= p.getSellers().isEmpty();
        return whole && back.getMarket().getOffersSellersState() == null;
    }

    /* ============ MKR2: the people the hunger was measured on cross a save (REV-MKR2) ============

       The share of hunger is of the people the last sale measured (HouseholdBalance.getMeasuredPeople()), saved as a
       value of its own (DataSave.getHungerMeasured()). The slot for the people in the two household arrays stays what
       a save of this format always held, everybody here. A save without the value reads as it read itself: everybody
       counted, in a city that has made a sale; nobody, in one that has made none.
       ======================================================================== */
    static void hungerMeasuredChecks() throws Exception {
        System.out.println("--- MKR2: the people the hunger was measured on cross a save, and a save from before them reads as it did ---");
        Game live = quietlyGet(() -> {
            Game g = new Game(GameFiles.scratch("savefile-hunger"));
            g.newGame(Founding.defaults());
            g.simulateMonths(12);
            return g;
        });
        GameFiles files = live.getGameFiles();
        HouseholdBalance hb = live.getHouseholdBalance();
        double measured = hb.getMeasuredPeople(), since = hb.getUnmeasuredPeople();
        assertTrue("fixture: a young city where some went hungry and some came since the sale",
                measured > 1 && since > 1 && hb.getHungryPeople() > .1);
        assertTrue("saved", quietlyGet(() -> live.saveGame(4, "hunger")).ok);
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(4))).getAsJsonObject();
        com.google.gson.JsonArray rows = json.getAsJsonArray("householdBalance"), slots = json.getAsJsonArray("householdCells");
        double here = slots.get(slots.size() - 1).getAsDouble(), count = 0;
        for (Household c : hb.cells()) count += c.households * c.headcount();
        // The cells' count now is the census's to a part in a thousand: who lives with whom moves after the strike.
        assertTrue("the slot for the people holds everybody here, as a save of this format always did",
                Math.abs(here - count) < .001 * count && here > measured + .5
                        && rows.get(rows.size() - 3).getAsDouble() == here);
        assertTrue("...and the measured have their own value beside it",
                json.get("hungerMeasured").getAsDouble() == measured);
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(4));
        HouseholdBalance again = back.getHouseholdBalance();
        assertTrue("a save and a reload: the measured, the rest, the share and its money half are equal to the bit",
                back.getLoadFailure() == null && Double.compare(again.getMeasuredPeople(), measured) == 0
                        && Double.compare(again.getUnmeasuredPeople(), since) == 0
                        && Double.compare(again.getHungerRate(), hb.getHungerRate()) == 0
                        && Double.compare(again.getHungerPricedOut(), hb.getHungerPricedOut()) == 0);

        // The same save as main wrote it: no value beside the arrays.
        json.remove("hungerMeasured");
        Game sold = loadWithout(files, 4, json);
        HouseholdBalance old = sold.getHouseholdBalance();
        assertTrue("a save from before the value, of a city that has made a sale, loads",
                sold.getLoadFailure() == null && sold.getMonth() == live.getMonth());
        assertTrue("...measured on everybody it counted, so its share is the one it read itself, to the bit",
                old.isHungerMeasured() && Double.compare(old.getMeasuredPeople(), here) == 0
                        && Double.compare(old.getHungerRate(), hb.getHungryPeople() / here) == 0);
        assertTrue("...and nobody of them is missing from it", old.getUnmeasuredPeople() == 0);
        quietly(() -> { sold.simulateMonths(1); live.simulateMonths(1); });
        assertTrue("...until its next month, which strikes what the live city's does, to the bit",
                Double.compare(old.getMeasuredPeople(), hb.getMeasuredPeople()) == 0 && old.getUnmeasuredPeople() > 0);

        // A city that has made no sale: the founding month's, and one of people nobody has sold a basket to yet.
        Game founded = quietlyGet(() -> {
            Game g = new Game(GameFiles.scratch("savefile-hunger-founded"));
            g.newGame(Founding.defaults());
            return g;
        });
        assertTrue("a founding city saved", quietlyGet(() -> founded.saveGame(4, "founded")).ok);
        com.google.gson.JsonObject first = com.google.gson.JsonParser.parseString(
                Files.readString(founded.getGameFiles().saveFile(4))).getAsJsonObject();
        first.remove("hungerMeasured");
        Game unsold = loadWithout(founded.getGameFiles(), 4, first);
        assertTrue("its save from before the value has no reading", unsold.getLoadFailure() == null
                && !unsold.getHouseholdBalance().isHungerMeasured() && unsold.getHouseholdBalance().getHungerRate() == 0);
        for (Household c : again.cells()) c.groceriesGot = c.groceriesAsked = c.groceriesNeed = 0;
        assertTrue("fixture: the town of people no shop has asked yet, saved", quietlyGet(() -> back.saveGame(6, "unsold")).ok);
        com.google.gson.JsonObject none = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(6))).getAsJsonObject();
        none.remove("hungerMeasured");
        Game nobody = loadWithout(files, 6, none);
        assertTrue("...nor has theirs, whatever the count of them says", nobody.getLoadFailure() == null
                && !nobody.getHouseholdBalance().isHungerMeasured() && nobody.getHouseholdBalance().getHungerRate() == 0
                && Math.abs(nobody.getHouseholdBalance().getUnmeasuredPeople() - here) < 1e-6);
    }

    /** A save's JSON written over slot 5 and loaded: the history is the slot's it came from. */
    private static Game loadWithout(GameFiles files, int from, com.google.gson.JsonObject json) throws Exception {
        Files.writeString(files.saveFile(5), new com.google.gson.GsonBuilder().serializeSpecialFloatingPointValues().create().toJson(json));
        Files.copy(files.historyFile(from), files.historyFile(5), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Game loaded = new Game(files);
        quietly(() -> loaded.loadGameSave(5));
        return loaded;
    }

    /* ============ ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) ============

       Household.everyday, the month's outgoings (its bills, then its everyday spending) that the cushion keeps three
       months of, is saved as one more cell slot after HouseholdBalance.CELL_SLOTS_BEFORE_EVERYDAY. The fixture is
       AshbourneCheck's town with paper sold between the presses and not yet settled, saved and loaded. The owner
       families' outgoings, above a take-home of nothing, cross to the bit, and the settlement pending at the save
       takes from every cell what the live city's takes. A load blind to the slot would not: the owners' cushion would
       be their take-home's, nothing, and they would pay more of it. And a save of this format written before the
       slot, at the old width, loads with every other position where a full load puts it and with the cushion it was
       written under, three months of take-home, until the month plans.
       ======================================================================== */
    static void outgoingsChecks() throws Exception {
        System.out.println("--- ASH4: each cell's outgoings cross a save, and the settlement pending at it pays as the live city's ---");
        Game live = quietlyGet(() -> AshbourneCheck.town("savefile-outgoings"));
        GameFiles files = live.getGameFiles();
        HouseholdBalance hb = live.getHouseholdBalance();
        OwnerHousehold owners = hb.owners();
        double ask = 4 * hb.spareForPaper();
        quietly(() -> live.handleLongBondLogic(ask, 30, 100 * PriceLevel.FACTOR));
        Debt line = live.getDebtManager().benchmarkLine(30);
        assertTrue("fixture: paper sold between the presses, the households' part allotted and not yet settled",
                line != null && line.allotHouseholdsCash() > 0 && line.getSettleDue() > 0);
        assertTrue("fixture: owner families whose outgoings are above their take-home",
                owners.households > 0 && owners.everyday > 0 && owners.everyday > Math.max(0, owners.disposable));
        assertTrue("the city with its sale pending saved", quietlyGet(() -> live.saveGame(4, "outgoings")).ok);
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(4));
        assertTrue("...and loaded", back.getLoadFailure() == null && back.getMonth() == live.getMonth());
        HouseholdBalance hbBack = back.getHouseholdBalance();
        double[] backCells = hbBack.toCellSaveArray();

        int cells = 0, outgoings = 0, cushions = 0;
        for (Household c : hb.cells()) {
            cells++;
            Household again = hbBack.cellByKey(c.key());
            if (again != null && Double.compare(again.everyday, c.everyday) == 0) outgoings++;
            if (again != null && Double.compare(HouseholdBalance.cushion(again), HouseholdBalance.cushion(c)) == 0) cushions++;
        }
        OwnerHousehold ownersBack = hbBack.owners();
        System.out.printf("   %d cells; the owners' outgoings %,.4f live, %,.4f loaded (take-home %,.4f); cushion %,.4f, %,.4f%n",
                cells, owners.everyday, ownersBack.everyday, owners.disposable,
                HouseholdBalance.cushion(owners), HouseholdBalance.cushion(ownersBack));
        assertTrue("every cell's month's outgoings cross the save to the bit (" + cells + " cells)", outgoings == cells);
        assertTrue("...and so every cell's cushion", cushions == cells);
        Debt lineBack = back.getDebtManager().benchmarkLine(30);
        assertTrue("the households' allotment pending at the save crosses it, cash and face, to the bit",
                lineBack != null && Double.compare(lineBack.allotHouseholdsCash(), line.allotHouseholdsCash()) == 0
                        && Double.compare(lineBack.allotHouseholdsFace(), line.allotHouseholdsFace()) == 0);
        assertTrue("...and the households' spare for paper is the live city's, to the bit",
                Double.compare(hbBack.spareForPaper(), hb.spareForPaper()) == 0);

        // A load blind to the slot: the same save, every cell's outgoings struck out as a loader without it would leave them.
        Game blind = new Game(files);
        quietly(() -> blind.loadGameSave(4));
        for (Household c : blind.getHouseholdBalance().cells()) c.everyday = 0;
        double ownersBefore = owners.savings;
        double paidLive = AshbourneCheck.settle(live), paidBack = AshbourneCheck.settle(back), paidBlind = AshbourneCheck.settle(blind);
        int sameSavings = 0;
        for (Household c : hb.cells()) {
            Household again = hbBack.cellByKey(c.key());
            if (again != null && Double.compare(again.savings, c.savings) == 0) sameSavings++;
        }
        double ownersPaid = ownersBefore - owners.savings, ownersPaidBlind = ownersBefore - blind.getHouseholdBalance().owners().savings;
        System.out.printf("   the settlement: live %,.4fk, loaded %,.4fk, blind to the slot %,.4fk; the owners paid %,.4f each, blind %,.4f%n",
                paidLive, paidBack, paidBlind, ownersPaid, ownersPaidBlind);
        assertTrue("fixture: the settlement took something from the owners", ownersPaid > 0);
        assertTrue("the pending settlement takes what the live city's takes, to the bit", Double.compare(paidBack, paidLive) == 0);
        assertTrue("...from every cell what the live city's takes, to the bit", sameSavings == cells);
        assertTrue("a load blind to the slot would take more of it from the owners: the check can fail", ownersPaidBlind > ownersPaid);

        System.out.println("--- ASH4: a save of this format from before the slot loads at its own width, with the cushion it was written under ---");
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(4))).getAsJsonObject();
        com.google.gson.JsonArray today = json.getAsJsonArray("householdCells");
        int keys = json.getAsJsonArray("householdCellKeys").size(), width = HouseholdBalance.CELL_SLOTS;
        assertTrue("fixture: the save is this build's format at today's width, the outgoings its cells' last slot",
                json.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT && today.size() == keys * width + 3
                        && HouseholdBalance.CELL_SLOTS_BEFORE_EVERYDAY == width - 1);
        com.google.gson.JsonArray before = new com.google.gson.JsonArray();
        for (int k = 0; k < keys; k++) for (int j = 0; j < width - 1; j++) before.add(today.get(k * width + j));
        for (int j = 0; j < 3; j++) before.add(today.get(keys * width + j));
        json.add("householdCells", before);
        Files.writeString(files.saveFile(5), new com.google.gson.GsonBuilder().serializeSpecialFloatingPointValues().create().toJson(json));
        Files.copy(files.historyFile(4), files.historyFile(5), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Game old = new Game(files);
        quietly(() -> old.loadGameSave(5));
        assertTrue("the save at the old width loads", old.getLoadFailure() == null && old.getMonth() == live.getMonth());
        HouseholdBalance hbOld = old.getHouseholdBalance();
        double[] oldCells = hbOld.toCellSaveArray();
        boolean positions = oldCells.length == backCells.length
                && java.util.Arrays.equals(hbOld.cellKeys(), hbBack.cellKeys());
        for (int k = 0; positions && k < keys; k++)
            for (int j = 0; j < width - 1; j++) positions &= Double.compare(oldCells[k * width + j], backCells[k * width + j]) == 0;
        for (int j = 0; positions && j < 3; j++) positions &= Double.compare(oldCells[keys * width + j], backCells[keys * width + j]) == 0;
        assertTrue("every other position of every cell is where the full-width load puts it, to the bit", positions);
        boolean nothing = true, former = true;
        for (Household c : hbOld.cells()) {
            nothing &= c.everyday == 0;
            former &= Double.compare(HouseholdBalance.cushion(c), HouseholdBalance.SHARE_CUSHION_MONTHS * Math.max(0, c.disposable)) == 0;
        }
        System.out.printf("   the owners' cushion at the old width %,.4f (take-home %,.4f), at today's %,.4f%n",
                HouseholdBalance.cushion(hbOld.owners()), hbOld.owners().disposable, HouseholdBalance.cushion(ownersBack));
        assertTrue("its cells read no outgoings until the month plans", nothing);
        assertTrue("...so every cell's cushion is the one the save was written under, three months of take-home, to the bit", former);
        assertTrue("fixture: which for the owners is less than today's", HouseholdBalance.cushion(hbOld.owners()) < HouseholdBalance.cushion(ownersBack));
        quietly(() -> old.simulateMonths(1));
        assertTrue("...and the month after the load plans them again: the owners' outgoings are struck, and the money audit closes",
                hbOld.owners().everyday > 0 && Math.abs(old.getLastMoneyAudit().residual) <= MoneyAudit.CENT);
    }

    /** The same lines Household money reads, including both flows, the plan, trades and closing marks.
     * Take the first copy before saving. The save itself must not get a chance to repair a missing value. */
    static java.util.Map<String, Object> householdLines(Game g) {
        var lines = new java.util.LinkedHashMap<String, Object>();
        double unit = g.getDenomination().getUnit();
        HouseholdAccounts hh = g.getHouseholds();
        HouseholdBalance bal = g.getHouseholdBalance();
        lines.put("detail", hh.hasDetail());
        if (hh.hasDetail()) {
            lines.put("city", hh.cityBooks());
            lines.put("transfers", hh.transfers(g.getFamilies()));
        }
        for (Household c : bal.cells()) {
            String key = c.key();
            var s = hh.statementFor(g.getFamilies(), c);
            var flow = HouseholdFlow.of(s, c.shape(), c.tier(), unit);
            lines.put(key, s);
            lines.put(key + " bands", flow);
            lines.put(key + " month", HouseholdFlow.month(flow));
            lines.put(key + " transactions", hh.activity(c));
            lines.put(key + " position", List.of(c.savings(), c.debt(), c.studentDebt(), c.studentRepaid(),
                    c.studentInterest(), c.minimumDue(), c.minimumPaid(), bal.sharesValue(c), bal.paperValue(c),
                    bal.bondsValue(c), bal.abroadValue(c), HouseholdBooks.worthOf(bal, c),
                    HouseholdBooks.coverOf(c.savings(), s.left())));
            lines.put(key + " plan", List.of(c.want(), c.planned(), c.assistance(), c.groceriesNeed(), c.groceriesGot()));
        }
        for (int r = 0; r < hh.getRowCount(); r++) {
            var flow = HouseholdFlow.ofTier(hh, r, unit);
            lines.put("row " + r, hh.tierStatement(r));
            lines.put("row " + r + " bands", flow);
            lines.put("row " + r + " month", HouseholdFlow.month(flow));
            lines.put("row " + r + " footer", List.of(hh.getRowLeftOver(r), hh.getRowLeftOverPerHousehold(r)));
        }
        return lines;
    }

    static void sameHouseholdLines(String what, java.util.Map<String, Object> before, Game back) {
        var after = householdLines(back);
        var changed = before.keySet().stream().filter(k -> !java.util.Objects.equals(before.get(k), after.get(k))).toList();
        assertTrue(what + " all " + before.size() + " statement lines, transactions and flows agree to the bit"
                + (changed.isEmpty() ? "" : " (changed " + changed + ")"), before.equals(after));
        if (!changed.isEmpty()) {
            String k = changed.getFirst();
            System.out.println(k + " before " + before.get(k) + " after " + after.get(k));
        }
    }

    static void householdJournalCrossesASave() throws Exception {
        PrintStream fitting = FittingCheck.quiet, equipment = EquipmentCheck.quiet;
        PrintStream basket = BasketYearCheck.quiet, grocery = GroceryCheck.quiet;
        try (var silent = new PrintStream(java.io.OutputStream.nullOutputStream())) {
            FittingCheck.quiet = EquipmentCheck.quiet = BasketYearCheck.quiet = GroceryCheck.quiet = silent;
            Game village = BasketYearCheck.village("hhs-fuel", BasketYearCheck.THE_1900_WAY);
            var tax = village.getEconomyManager().getTaxPolicy();
            tax.setContributionRate(.05);
            BasketYearCheck.step(village, BasketYearCheck.SETTLE + 1);
            var hh = village.getHouseholds();
            assertTrue("1900 households bought lamp oil or coal and paid into pensions",
                    hh.getHomeFuel() > 0 && hh.getContributions() > 0);
            double fuel = 0;
            for (int r = 0; r < hh.getRowCount(); r++) fuel += hh.tierStatement(r).feeParts().homeFuel();
            same("the charge is in the tier statements", fuel, hh.getHomeFuel());
            tax.setContributionRate(.021);
            same("a new dial leaves the contribution rate on these payslips alone", hh.cityBooks().contributionRate(), .05);
            journalRoundTrip(village);

            Game city = GroceryCheck.founding(TempDirs.create("hhs-journal"), "with");
            city.getEconomyManager().getTaxPolicy().setFoodAssistance(.5);
            quietly(() -> city.simulateMonths(12));
            boolean trades = false;
            for (Household c : city.getHouseholdBalance().cells()) {
                if (c instanceof UnemployedHousehold u && u.status() == UnemployedHousehold.Status.OFF_EI) {
                    trades |= c.drawn() > 0 && c.foreignInterest() > 0 && c.dividends() > 0 && c.repaid() > 0;
                }
            }
            assertTrue("m49 after EI, a savings draw, dividend, foreign interest and repayment", city.getMonth() == 49 && trades);
            journalRoundTrip(city);
        } finally {
            FittingCheck.quiet = fitting;
            EquipmentCheck.quiet = equipment;
            BasketYearCheck.quiet = basket;
            GroceryCheck.quiet = grocery;
        }
    }

    static void journalRoundTrip(Game live) throws Exception {
        String month = "Household money m" + live.getMonth();
        var files = live.getGameFiles();
        var hh = live.getHouseholds();
        var before = householdLines(live);
        var journal = hh.journal(live.getFamilies());
        assertTrue(month + " has a record for all 141 ledgers and every tier",
                journal.cells().size() == 141 && journal.rows().size() == hh.getRowCount());
        assertTrue(month + " saves", quietlyGet(() -> live.saveGame(10, "books")).ok);
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(10));
        assertTrue(month + " loads", back.getLoadFailure() == null && back.getMonth() == live.getMonth());
        assertTrue(month + " the settled split and all transactions reload", journal.equals(back.getHouseholds().journal(back.getFamilies())));
        sameHouseholdLines(month, before, back);
        // Saving again before the first press used to return the same journal on both calls.
        var first = SaveSlotCheck.Walk.of(back.getHouseholds().journal(back.getFamilies()), "first");
        var second = SaveSlotCheck.Walk.of(back.getHouseholds().journal(back.getFamilies()), "second");
        assertTrue(month + " both reopened journals are fully visible to the save walk",
                first.opaque.isEmpty() && second.opaque.isEmpty());
        assertTrue(month + " repeated saves after loading share no mutable journal entry",
                SaveSlotCheck.Walk.shared(first, second).isEmpty());

        // Remove just this optional key. A second save of that earlier format must not invent transactions.
        var json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(10))).getAsJsonObject();
        assertTrue(month + " has the journal key", json.remove("householdJournal") != null);
        Files.writeString(files.saveFile(0), new com.google.gson.GsonBuilder().serializeSpecialFloatingPointValues().create().toJson(json));
        Files.copy(files.historyFile(10), files.historyFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Game old = new Game(files);
        quietly(() -> old.loadGameSave(0));
        HouseholdAccounts totals = old.getHouseholds();
        assertTrue(month + " an older save opens with detail explicitly missing", old.getLoadFailure() == null
                && old.getMonth() == live.getMonth() && !totals.hasDetail() && totals.journal(old.getFamilies()) == null
                && totals.cityBooks() == null && totals.transfers(old.getFamilies()) == null);
        boolean agree = true;
        for (Household c : old.getHouseholdBalance().cells()) {
            var s = totals.statementFor(old.getFamilies(), c);
            agree &= totals.activity(c) == null;
            if (s.households() > 0) agree &= sameTotals((HouseholdAccounts.Statement) before.get(c.key()), s);
        }
        for (int r = 0; r < hh.getRowCount(); r++) {
            var s = totals.tierStatement(r);
            if (s.households() > 0) agree &= sameTotals(hh.tierStatement(r), s);
        }
        assertTrue(month + " the older save keeps every settled total and labels net income", agree);
        var oldLines = householdLines(old);
        assertTrue(month + " saves again", quietlyGet(() -> old.saveGame(0, "older books")).ok);
        Game again = new Game(files);
        quietly(() -> again.loadGameSave(0));
        assertTrue(month + " no detail manufactured", again.getLoadFailure() == null && !again.getHouseholds().hasDetail());
        sameHouseholdLines(month + " older", oldLines, again);

        // The next settlement replaces the journal in both cities, with no earlier transactions fed back in.
        quietly(() -> back.simulateMonths(1));
        quietly(() -> old.simulateMonths(1));
        assertTrue(month + " both cities settle a fresh month", back.getMonth() == live.getMonth() + 1
                && old.getMonth() == back.getMonth() && old.getHouseholds().hasDetail()
                && !journal.equals(back.getHouseholds().journal(back.getFamilies())));
        sameHouseholdLines(month + " next settlement", householdLines(back), old);
    }

    static boolean sameTotals(HouseholdAccounts.Statement full, HouseholdAccounts.Statement old) {
        var flow = HouseholdFlow.month(HouseholdFlow.of(old, null, null));
        return (old.basis() == HouseholdAccounts.Basis.UNSPLIT || old.basis() == HouseholdAccounts.Basis.BASKET)
                && flow.node(HouseholdFlow.TAKE_HOME).note().startsWith("Net income")
                && Math.abs(old.takeHome() - full.takeHome()) < 1e-10 && old.fixed() == full.fixed()
                && old.shopping() == full.shopping() && Math.abs(old.left() - full.left()) < 1e-10;
    }

    /**
     * RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line
     * (and the typed rents' wiring) before any press, as the live city's does. ParkingCheck's own city: a today's village with apartments built
     * into it and its households held at the cars a section states, so the housing market is active and the bays are let and billed. A load
     * builds new HouseholdAccounts and refreshes them without a press, so the callbacks the month path installs have to be installed there too.
     */
    static void parkingCrossesASave() throws Exception {
        System.out.println("--- RES4: the month's parking bill and the statement's parking line cross a save (REV-RES4) ---");
        Game live = quietlyGet(() -> ParkingCheck.city("savefile-parking"));
        assertTrue("fixture: 3 C08 and 4 C07 stand at once", quietlyGet(() -> ParkingCheck.build(live, "C08", 3, true) && ParkingCheck.build(live, "C07", 4, true)));
        live.getCohorts().migrate(450);
        for (int i = 0; i < 4; i++) quietly(() -> ParkingCheck.play(live, ParkingCheck.CARS));
        HouseholdBalance hb = live.getHouseholdBalance();
        Parking par = live.getSectors().realEstate().parking();
        double billed = hb.getLastParkingBilled();
        assertTrue("fixture: the housing market is active, bays are let (" + par.leases().size() + " cohorts) and the month's households were billed " + billed,
                live.getSectors().realEstate().housingMarket().active() && !par.leases().isEmpty() && billed > 0);
        // The statement's parking line as HouseholdAccounts builds it: a row's bills over the row's households.
        HouseholdAccounts liveAccounts = live.getHouseholds();
        double[] line = new double[PayTier.values().length];
        int tier = -1;
        for (PayTier t : PayTier.values()) {
            double bills = 0;
            for (Household c : hb.cells()) if (c.row() == t.ordinal()) bills += par.billFor(c.key(), 1);
            double homes = liveAccounts.getRowHouseholds(t.ordinal());
            line[t.ordinal()] = homes > 0 ? bills / homes : 0;
            if (tier < 0 && line[t.ordinal()] > 0) tier = t.ordinal();
        }
        assertTrue("fixture: the statement has a nonzero parking line (tier " + tier + ")", tier >= 0);
        assertTrue("the city with its bays billed saves", quietlyGet(() -> live.saveGame(10, "parking")).ok);

        Game back = new Game(live.getGameFiles());
        quietly(() -> back.loadGameSave(10));
        assertTrue("...and loads", back.getLoadFailure() == null && back.getMonth() == live.getMonth());
        assertTrue("(a) the month's parking bill reloads to the bit (" + billed + ")",
                Double.compare(back.getHouseholdBalance().getLastParkingBilled(), billed) == 0);

        int statements = 0, alike = 0;
        for (FamilyStructure s : FamilyStructure.values()) {
            for (PayTier t : PayTier.values()) {
                statements++;
                if (live.getHouseholds().statementFor(live.getFamilies(), s, t).equals(back.getHouseholds().statementFor(back.getFamilies(), s, t))) alike++;
            }
        }
        assertTrue("(b) every statement of the loaded city is the live city's before any press, to the bit (" + alike + " of " + statements + ")", alike == statements);
        // Check both the settled cell and the callback that prices the tier and a projected household.
        HouseholdAccounts loaded = back.getHouseholds();
        Household parked = null;
        for (Household c : hb.cells()) if (c instanceof WorkingHousehold && c.households() > 0
                && c.allocation != null && c.allocation.parking() > 0) { parked = c; break; }
        assertTrue("fixture: a working family paid for a bay", parked != null);
        WorkingHousehold payer = (WorkingHousehold) parked;
        Household cell = back.getHouseholdBalance().cell(payer.shape(), payer.tier(), payer.stage());
        same("(b) the loaded family's own parking charge", loaded.statementFor(back.getFamilies(), cell).feeParts().parking(),
                payer.allocation.parking());
        FamilyStructure shape = FamilyStructure.values()[0];
        PayTier pay = PayTier.values()[tier];
        double settled = loaded.tierStatement(tier).fees();
        double withLine = loaded.getRowParking(tier);
        loaded.setStatementLedgers(null); // quote a household without a settled ledger
        double projected = loaded.statementFor(back.getFamilies(), shape, pay).fees();
        loaded.setTypedParking(r -> 0);
        double without = loaded.getRowParking(tier);
        double noParking = loaded.statementFor(back.getFamilies(), shape, pay).fees();
        loaded.setStatementLedgers(back.getHouseholdBalance());
        same("(b) nor can it rewrite the whole tier's settled fees", loaded.tierStatement(tier).fees(), settled);
        same("(b) ...the loaded row carries the parking line, the row's bills over its households",
                (withLine - without) / loaded.getRowHouseholds(tier), line[tier]);
        same("(b) ...as does a projection for a household at that tier", projected - noParking, line[tier]);
        assertTrue("(b) ...a line that is not nothing (" + line[tier] + ")", withLine - without > 0);
        same("(b) changing the quote cannot rewrite that family's settled bill",
                loaded.statementFor(back.getFamilies(), cell).feeParts().parking(), payer.allocation.parking());

        // A save from before the key has none of the figure: read as a month with no parking billed, as it was.
        GameFiles files = live.getGameFiles();
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(10))).getAsJsonObject();
        assertTrue("the save carries the figure by name, to the bit",
                json.has("householdParkingBilled") && Double.compare(json.get("householdParkingBilled").getAsDouble(), billed) == 0);
        json.remove("householdParkingBilled");
        assertTrue("the save carries the cell allocations", json.remove("householdJournal") != null);
        Game old = loadEditedNativeSave(files, json, "savefile-parking-before-key");
        assertTrue("(c) a save without the key loads, and its month's parking bill is none",
                old.getLoadFailure() == null && old.getMonth() == live.getMonth() && old.getHouseholdBalance().getLastParkingBilled() == 0);
        Household previous = old.getHouseholdBalance().cell(payer.shape(), payer.tier(), payer.stage());
        HouseholdAccounts.Statement legacy = old.getHouseholds().statementFor(old.getFamilies(), previous);
        assertTrue("without the allocation, the books use the saved totals", legacy.basis() == HouseholdAccounts.Basis.UNSPLIT);
        same("...fixed costs still come from the ledger", legacy.fixed(), payer.bills());
        same("...the balance is unchanged", legacy.left(), liveAccounts.statementFor(live.getFamilies(), payer).left());
    }

    /**
     * PW8: the homes' power crosses a save. HomePowerCheck's own city (PowerPriceCheck.town: 400 homes drawing HOME_KW, so the coal plant is the
     * margin), played to a month in which the households were billed their homes' power and a bill stands struck for the next settlement. The
     * saved struck and settled bills (HomePower.State), the settlement's figures (HouseholdBalance's lastPowerBilled and its rows'), the
     * utility's revenue they became, the rate case (the tariff and its test year so far), the month's homes' power in the accounts' C and the
     * households' running saving that took it (REV-PW8 P1-2 and P1-3) must read back as the live city's, and ONE more month on each must bill and book alike: the loaded
     * city's struck bills are the ones the next settlement pays out, so a bill lost in the save is a month that bills nothing.
     */
    static void homePowerCrossesASave() throws Exception {
        System.out.println("--- the homes' power crosses a save (PW8) ---");
        Game live = quietlyGet(() -> PowerPriceCheck.town("savefile-homepower", false, 0)).g;
        for (int i = 0; i < PowerPriceCheck.WARM; i++) quietly(() -> live.simulateMonths(1));
        // The bills settle a month after they are struck: a month or two more if the first settlement billed none yet.
        for (int i = 0; i < 4 && !(live.getHouseholdBalance().getLastPowerBilled() > 0 && live.getHomePower().pendingTotal() > 0); i++)
            quietly(() -> live.simulateMonths(1));
        HomePower lp = live.getHomePower();
        UtilitiesHandler lu = live.getServicesManager().getUtilitiesHandler();
        double billed = live.getHouseholdBalance().getLastPowerBilled(), revenue = lu.getElectricityRevenue();
        assertTrue("fixture: the households were billed power (" + billed + "), a bill stands struck (" + lp.pendingTotal() + ") and the last settlement's stands (" + lp.settledTotal()
                + "), and the utility sold electricity (" + revenue + ")",
                billed > 0 && lp.pendingTotal() > 0 && lp.settledTotal() > 0 && revenue > 0);
        assertTrue("the city with its power billed saves", quietlyGet(() -> live.saveGame(10, "homepower")).ok);

        Game back = new Game(live.getGameFiles());
        quietly(() -> back.loadGameSave(10));
        assertTrue("...and loads", back.getLoadFailure() == null && back.getMonth() == live.getMonth());
        // PowerPriceCheck.town() set the House's draw on the live city's template, which a save does not carry (the templates are the build's): the
        // loaded city has to be given the same draw, and its economy to read the templates again (the sectors' draws and the homes' measure it took at the
        // load were the template's own), or its homes draw a few hundred kW where the live city's draw eleven thousand and every month after the load is another city's.
        int draw = live.getBuildingManager().getTemplateByName("House").getElectricityConsumption();
        back.getBuildingManager().getTemplateByName("House").setElectricityConsumption(draw);
        quietly(() -> back.getEconomyManager().setElectricityConsumption());
        assertTrue("fixture: the loaded city's House draws what the live city's does (" + draw + " kW)",
                draw == (int) Math.ceil(PowerPriceCheck.HOME_KW) && back.getBuildingManager().getTemplateByName("House").getElectricityConsumption() == draw);
        homePowerReadsAlike("(a) the loaded city", live, back);

        // One more month on each: the struck bills the load restored are settled and billed, and the next are struck, as the live city's.
        quietly(() -> live.simulateMonths(1));
        quietly(() -> back.simulateMonths(1));
        assertTrue("fixture: the month after plays on both and bills power (" + live.getHouseholdBalance().getLastPowerBilled() + ")",
                back.getMonth() == live.getMonth() && live.getHouseholdBalance().getLastPowerBilled() > 0);
        homePowerReadsAlike("(b) one month on, the loaded city", live, back);
    }

    /** The most one figure of the loaded city's power may differ from the live city's: a cent (MoneyAudit's), the unit the money is kept to. */
    static final double HOME_POWER_GAP = MoneyAudit.CENT;

    /** The homes' power as the two cities hold it: the struck and the settled bills by cell, the settlement's total and rows, and the utility's electricity revenue. */
    static void homePowerReadsAlike(String who, Game live, Game back) {
        HomePower lp = live.getHomePower(), bp = back.getHomePower();
        assertTrue(who + "'s struck bills are the live city's cells (" + lp.pending().size() + ")", lp.pending().keySet().equals(bp.pending().keySet()));
        assertTrue(who + "'s struck bills are the live city's, to the cent (" + lp.pendingTotal() + " against " + bp.pendingTotal() + ")",
                mapGap(lp.pending(), bp.pending()) <= HOME_POWER_GAP && Math.abs(lp.pendingTotal() - bp.pendingTotal()) <= HOME_POWER_GAP);
        assertTrue(who + "'s settled bills are the live city's cells (" + lp.settled().size() + ")", lp.settled().keySet().equals(bp.settled().keySet()));
        assertTrue(who + "'s settled bills are the live city's, to the cent (" + lp.settledTotal() + " against " + bp.settledTotal() + ")",
                mapGap(lp.settled(), bp.settled()) <= HOME_POWER_GAP && Math.abs(lp.settledTotal() - bp.settledTotal()) <= HOME_POWER_GAP);
        HouseholdBalance lhb = live.getHouseholdBalance(), bhb = back.getHouseholdBalance();
        assertTrue(who + "'s settlement billed the households what the live city's did (" + lhb.getLastPowerBilled() + " against " + bhb.getLastPowerBilled() + ")",
                Math.abs(lhb.getLastPowerBilled() - bhb.getLastPowerBilled()) <= HOME_POWER_GAP);
        double rowGap = 0;
        for (int r = 0; r < Household.ROWS; r++) rowGap = Math.max(rowGap, Math.abs(lhb.getLastPowerByRow(r) - bhb.getLastPowerByRow(r)));
        assertTrue(who + "'s every row's power bill is the live city's, to the cent (worst row " + rowGap + ")", rowGap <= HOME_POWER_GAP);
        double lr = live.getServicesManager().getUtilitiesHandler().getElectricityRevenue(), br = back.getServicesManager().getUtilitiesHandler().getElectricityRevenue();
        assertTrue(who + "'s utility booked the live city's electricity revenue, to the cent (" + lr + " against " + br + ")", Math.abs(lr - br) <= HOME_POWER_GAP);
        // The homes' tariff: the rate case's tariff and its test year so far (PW8, the orchestrator's call (C)).
        RateCase lc = lp.rateCase(), bc = bp.rateCase();
        assertTrue(who + "'s rate case is the live city's: the tariff to a part in a billion, heard alike, the same months kept (" + lc.tariff() + " against " + bc.tariff()
                + ", " + lc.monthsKept() + " and " + bc.monthsKept() + " months)",
                lc.tariff() > 0 && Math.abs(lc.tariff() - bc.tariff()) <= 1e-9 * lc.tariff() && lc.heard() == bc.heard() && lc.monthsKept() == bc.monthsKept());
        // The month's homes' power in C (REV-PW8 P1-3), and the running saving that took it (REV-PW8 P1-2).
        NationalAccounts lna = live.getEconomyManager().getNationalAccounts(), bna = back.getEconomyManager().getNationalAccounts();
        assertTrue(who + "'s national accounts carry the live city's homes' power in C, to the cent (" + lna.getConsumptionPower() + " against " + bna.getConsumptionPower()
                + "), the month's bill (" + lhb.getLastPowerBilled() + ")",
                Math.abs(lna.getConsumptionPower() - bna.getConsumptionPower()) <= HOME_POWER_GAP && Math.abs(lna.getConsumptionPower() - lhb.getLastPowerBilled()) <= HOME_POWER_GAP);
        assertTrue(who + "'s GDP is the live city's, to the cent (" + lna.getGdp() + " against " + bna.getGdp() + ")", Math.abs(lna.getGdp() - bna.getGdp()) <= HOME_POWER_GAP);
        double ls = live.getHouseholds().getCumulativeSaving(), bs = back.getHouseholds().getCumulativeSaving();
        assertTrue(who + "'s households' running saving is the live city's, to the cent (" + ls + " against " + bs + ")", Math.abs(ls - bs) <= HOME_POWER_GAP);
    }

    /** The worst gap between two maps' figures over the cells of both (a cell one lacks reads as nothing). */
    static double mapGap(java.util.Map<String, Double> a, java.util.Map<String, Double> b) {
        double worst = 0;
        java.util.Set<String> cells = new java.util.TreeSet<>(a.keySet());
        cells.addAll(b.keySet());
        for (String c : cells) worst = Math.max(worst, Math.abs(a.getOrDefault(c, 0.0) - b.getOrDefault(c, 0.0)));
        return worst;
    }

    /** The most months FRW1's village plays on past its four billings for one whose rent halves carry subtraction dust (MED2: m23 carried none on its path). */
    static final int FRW1_DUST_MONTHS = 12;

    /**
     * FRW1: the independently accumulated rent weights need not subtract exactly.
     * Since RES3, a native played city uses the typed match, and both loaders
     * already keep the family weight restored from Real Estate's extras. Cause
     * carry dust in that real match rather than disabling its saved housing
     * market to reach the older, untyped load branch.
     */
    static void rentWeightsCrossASave() throws Exception {
        System.out.println("--- FRW1: the native rent aggregates cross a save to the bit ---");
        Game founding = new Game(GameFiles.scratch("savefile-rent-founding"));
        quietly(founding::run);
        assertTrue("FRW1 fixture: before the first press the native market is inactive and rent is zero",
                !founding.getSectors().realEstate().housingMarket().active() && founding.getFamilies().rentWeight() == 0);
        assertTrue("FRW1: the native founding saves", quietlyGet(() -> founding.saveGame(10, "founding rent")).ok);
        Game foundingBack = new Game(founding.getGameFiles());
        quietly(() -> foundingBack.loadGameSave(10));
        assertTrue("FRW1: the inactive native founding loads as before",
                foundingBack.getLoadFailure() == null && foundingBack.getMonth() == founding.getMonth()
                        && !foundingBack.getSectors().realEstate().housingMarket().active());
        rentBits("FRW1 founding: ", foundingBack, founding);
        Game live = quietlyGet(() -> ParkingCheck.city("savefile-rent-weights"));
        assertTrue("FRW1 fixture: family apartments and studios stand together",
                quietlyGet(() -> ParkingCheck.build(live, "C08", 1, true)
                        && ParkingCheck.build(live, "C07", 8, true)));
        // Fixed fractional cohort mass and this stock split cause rounding carry
        // in the native family additions before and after the studio billing.
        live.getCohorts().migrate(451.5);
        FamilyModel families = live.getFamilies();
        // The probe village ends at m19; four fixed native billings cause the observed m23 one-ulp carry.
        quietly(() -> live.simulateMonths(4));
        // THE DUST IS PLAYED FOR, NOT ASSUMED AT A MONTH (MED2, 2026-12-04): which billing carries the last bit is the path's. On MED2's
        // m23 the halves subtracted exactly (969.50696873990550 - 47.583310718874124 = 921.92365802103130, the family half to the bit),
        // where main's m23 and MED2's own m21 before it each carried an ulp. So the village plays on, a month at a time, until one does.
        for (int more = 0; more < FRW1_DUST_MONTHS
                && Double.compare(families.rentWeight() - families.studioRentWeight(), families.familyRentWeight()) == 0; more++)
            quietly(() -> live.simulateMonths(1));
        double total = families.rentWeight(), studio = families.studioRentWeight(), family = families.familyRentWeight();
        System.out.printf("   FRW1 m%d: total %.17g [%016x], studio %.17g [%016x], family %.17g [%016x], total-studio %.17g [%016x]%n",
                live.getMonth(), total, Double.doubleToRawLongBits(total), studio, Double.doubleToRawLongBits(studio),
                family, Double.doubleToRawLongBits(family), total - studio, Double.doubleToRawLongBits(total - studio));
        assertTrue("FRW1 fixture: the native typed match really carries subtraction dust",
                live.getSectors().realEstate().housingMarket().active() && studio > 0 && family > 0
                        && Double.compare(total - studio, family) != 0);
        GameFiles files = live.getGameFiles();
        assertTrue("FRW1: the native city saves", quietlyGet(() -> live.saveGame(10, "rent weights")).ok);
        var json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(10))).getAsJsonObject();
        bits("FRW1: the file carries the actual total", json.get("rentWeight").getAsDouble(), total);
        bits("FRW1: the file carries the actual studio half", json.get("rentWeightStudio").getAsDouble(), studio);
        boolean savedFamily = false;
        for (var element : json.getAsJsonArray("sectors")) {
            var sector = element.getAsJsonObject();
            if (Sectors.REAL_ESTATE.equals(sector.get("key").getAsString())) {
                bits("FRW1: existing extras carry the exact family half",
                        sector.getAsJsonObject("extras").get("familyRentWeight").getAsDouble(), family);
                savedFamily = true;
            }
        }
        assertTrue("FRW1 fixture: Real Estate's saved family key exists", savedFamily);
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(10));
        // The fixture's investment and branch holds are deliberately unsaved (ParkingCheck.reload()).
        ParkingCheck.hold(back);
        assertTrue("FRW1: the native typed save loads", back.getLoadFailure() == null && back.getMonth() == live.getMonth());
        rentBits("FRW1 at load: ", back, live);
        Game read = new Game(files);
        quietly(read::run);
        quietly(() -> read.loadGame(10));
        assertTrue("FRW1: the direct reader loads", read.getLoadFailure() == null && read.getMonth() == live.getMonth());
        rentBits("FRW1 direct reader: ", read, live);
        // The direct reader is an internal load step; loadGameSave rebuilds the runtime for continued play.
        for (int i = 1; i <= 2; i++) {
            quietly(() -> live.simulateMonths(1));
            quietly(() -> back.simulateMonths(1));
            rentBits("FRW1 month on " + i + ": ", back, live);
            System.out.printf("   FRW1 continued m%d: total %.17g [%016x], studio %.17g [%016x], family %.17g [%016x]%n",
                    live.getMonth(), families.rentWeight(), Double.doubleToRawLongBits(families.rentWeight()),
                    families.studioRentWeight(), Double.doubleToRawLongBits(families.studioRentWeight()),
                    families.familyRentWeight(), Double.doubleToRawLongBits(families.familyRentWeight()));
            assertTrue("FRW1 month on " + i + ": both money audits close",
                    rentAuditCloses(live) && rentAuditCloses(back));
        }
    }

    static boolean rentAuditCloses(Game game) {
        var a = game.getLastMoneyAudit();
        return Math.abs(a.residual) <= MoneyAudit.tolerance(Math.abs(a.before) + Math.abs(a.after) + a.inflows + a.outflows);
    }

    /** Each model's own aggregate, without deriving either segment from the other. */
    static void rentBits(String at, Game back, Game live) {
        bits(at + "total", back.getFamilies().rentWeight(), live.getFamilies().rentWeight());
        bits(at + "studio", back.getFamilies().studioRentWeight(), live.getFamilies().studioRentWeight());
        bits(at + "family", back.getFamilies().familyRentWeight(), live.getFamilies().familyRentWeight());
        bits(at + "landlords' studio", back.getSectors().realEstate().getStudioRentWeight(), live.getSectors().realEstate().getStudioRentWeight());
        bits(at + "landlords' family", back.getSectors().realEstate().getFamilyRentWeight(), live.getSectors().realEstate().getFamilyRentWeight());
    }

    /**
     * HO1 (4c2): the homes the households own, the market that sells them and its sellers cross a save, and a load trades nothing. An owner
     * city is saved and loaded, every key of the market and the positions is the same to the bit, and the next two months play out identically
     * in the city that saved and the city that loaded (the first allocation of the bays and the next owner bill included); a save from before
     * the keys loads as a city nobody owns a home in, every home Real Estate's, with no format change (GameVersion is not touched).
     */
    static void homesCrossASave() throws Exception {
        System.out.println("--- HO1: the homes the households own, the home market and its sellers cross a save ---");
        Game live = quietlyGet(() -> HomeMarketCheck.ownerVillage("savefile-homes"));
        GameFiles files = live.getGameFiles();
        HomeMarket hm = HomeMarketCheck.marketOf(live);

        // (b) the owner city: the households buy for nine months, a seller cohort stands, and it is saved
        hm.setHouseholdBuying(true);
        quietly(() -> { for (int m = 0; m < 9; m++) ParkingCheck.play(live, 0); });
        HousingInventory inv = HomeMarketCheck.invOf(live);
        // ...a third of the houses the households own burn, and a month is played: what is owed on the homes lost is owed still
        quietly(() -> {
            for (BuildingsTemplate t : live.getBuildingManager().getTemplates()) if (t.getHousingRecipe() != null && t.getHousingRecipe().mix().size() == 1 && t.getHousingRecipe().mix().get(0).count() == 1 && live.getBuildingManager().getQuantity(t.getId()) > 2)
                for (HousingRecipe.Dwelling d : t.getHousingRecipe().mix())
                    if (inv.owned(new HousingInventory.Key(t.getId(), d.id()), HousingInventory.Owner.HOUSEHOLD) > 0) { live.homesDestroyed(t, live.getBuildingManager().getQuantity(t.getId()) / 3); break; }
            ParkingCheck.play(live, 0);
        });
        assertTrue("(b) ...some households owe on homes they lost (" + HomeMarketCheck.lostOwers(live) + ")", HomeMarketCheck.lostOwed(live) > 0);
        // ...and a block of homes stands after the month, so a class has vacant ones whatever the month let (none had in the town the founding schools and the reserve make)
        ParkingCheck.build(live, "C07", 1, true);
        HousingInventory.Stock heldStock = HomeMarketCheck.pickClass(live, true, 1, -1);
        HousingInventory.Key held = heldStock == null ? null : heldStock.key();
        assertTrue("(b) fixture: the households own homes (" + live.getHouseholdBalance().ownerHouseholds() + "), and a class has a vacant home to make an estate's", live.getHouseholdBalance().ownerHouseholds() > 0 && held != null);
        final HousingInventory.Key estateKey = held;
        HomeMarketCheck.giveTitles(live, estateKey, 1);
        double price = HomeMarketCheck.classCapital(live, estateKey);
        Household source = live.getHouseholdBalance().cells().get(0);
        hm.takeIn(live, java.util.List.of(new HouseholdBalance.HomeFlow(source.key(), new Household.HomeKey(estateKey.recipe(), estateKey.dwelling(), false),
                HomeMarketCheck.totalPosition(1, price, .5 * price, .05, .5 * price, 0, .2 * price, .1 * price))), HomeMarket.Kind.ESTATE);
        assertTrue("(b) ...a seller cohort stands, aged by its months, with its claims", hm.cohorts().size() >= 1);
        // RES5: and Real Estate has put a block of the class up for sale, standing, its ask its own
        hm.exit(live, live.getBuildingManager().getTemplate(estateKey.recipe()), 1, HomeMarket.Intent.DISTRESSED);
        assertTrue("(b) RES5: ...and an exit of Real Estate's stands, asking its own price", !hm.exits().isEmpty() && hm.exits().get(0).ask > 0);
        assertTrue("(b) the captures of the households' homes are consumed in the month (the estate's, the leavers'): a save cannot fall between",
                live.getHouseholdBalance().takeHomesToEstate().isEmpty() && live.getHouseholdBalance().takeHomesOutbound().isEmpty());
        assertTrue("(b) the owner city saves", quietlyGet(() -> live.saveGame(10, "homes owned")).ok);
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(10));
        ParkingCheck.hold(back);   // the fixture's premise (business investment and the auto-builder held) is not in a save: the twin that loads is held as the city that saved is
        HomeMarket bm = HomeMarketCheck.marketOf(back);
        assertTrue("(b) ...and loads at its month", back.getLoadFailure() == null && back.getMonth() == live.getMonth());
        HomeMarket.Snapshot ls = hm.snapshot(), bs = bm.snapshot();
        assertTrue("(b) the titles: every holder's homes, occupied and listed, exactly", HomeMarketCheck.jsonOf(inv.forSave()).equals(HomeMarketCheck.jsonOf(HomeMarketCheck.invOf(back).forSave())));
        assertTrue("(b) the loans' contracts: every kind's, its month, rate, term, payments left and what a dollar lent on it owes and pays, exactly (" + live.getHouseholdBalance().homeContracts().forSave().size() + ")",
                HomeMarketCheck.sameContracts(live.getHouseholdBalance().homeContracts().forSave(), back.getHouseholdBalance().homeContracts().forSave()) && live.getHouseholdBalance().homeContracts().forSave().size() > 1);
        assertTrue("(b) ...and what is owed on them, insured and not", Double.compare(live.getHouseholdBalance().homeMortgageBalance(true), back.getHouseholdBalance().homeMortgageBalance(true)) == 0
                && Double.compare(live.getHouseholdBalance().homeMortgageBalance(false), back.getHouseholdBalance().homeMortgageBalance(false)) == 0 && Double.compare(HomeMarketCheck.lostOwed(live), HomeMarketCheck.lostOwed(back)) == 0);
        assertTrue("(b) the positions: every cell's and kind's homes, basis, loans on each contract, behind, owed, overdue and lost, exactly",
                HomeMarketCheck.jsonOf(live.getHouseholdBalance().homePositionsForSave()).equals(HomeMarketCheck.jsonOf(back.getHouseholdBalance().homePositionsForSave()))
                        && !live.getHouseholdBalance().homePositionsForSave().isEmpty());
        assertTrue("(b) the quotes, last trades, staleness, listings and the struck charges of every class, exactly",
                HomeMarketCheck.jsonOf(ls.classes).equals(HomeMarketCheck.jsonOf(bs.classes)) && !ls.classes.isEmpty() && ls.struck == bs.struck);
        assertTrue("(b) the seller cohorts, exactly", HomeMarketCheck.jsonOf(ls.cohorts).equals(HomeMarketCheck.jsonOf(bs.cohorts)) && !ls.cohorts.isEmpty());
        assertTrue("(b) the common accounts, exactly", HomeMarketCheck.jsonOf(ls.accounts).equals(HomeMarketCheck.jsonOf(bs.accounts)) && !ls.accounts.isEmpty());
        assertTrue("(b) RES5: Real Estate's exits, their intent, homes, asks and months, and the tick, exactly (each keyed again by its ask)",
                HomeMarketCheck.jsonOf(ls.exits).equals(HomeMarketCheck.jsonOf(bs.exits)) && !ls.exits.isEmpty() && ls.tick == bs.tick && ls.tick > 0
                        && hm.exits().size() == bm.exits().size());
        boolean asks = !ls.cohorts.isEmpty();
        for (int i = 0; i < ls.cohorts.size() && i < bs.cohorts.size(); i++) asks &= ls.cohorts.get(i).ask > 0 && Double.compare(ls.cohorts.get(i).ask, bs.cohorts.get(i).ask) == 0;
        assertTrue("(b) RES5: ...and every seller cohort's own ask", asks && ls.cohorts.size() == bs.cohorts.size());
        assertTrue("(b) the month's flows, exactly", HomeMarketCheck.jsonOf(ls.flows).equals(HomeMarketCheck.jsonOf(bs.flows)) && !ls.flows.isEmpty());
        boolean facility = false;
        for (Parking.PoolState ps : live.getSectors().realEstate().parking().forSave().pools) facility |= ps.commonCarry > 0 && ps.service > 0;
        assertTrue("(b) the facilities the owners share: what one costs its owners, its manager's service and the calls, exactly", facility
                && HomeMarketCheck.jsonOf(live.getSectors().realEstate().parking().forSave()).equals(HomeMarketCheck.jsonOf(back.getSectors().realEstate().parking().forSave())));
        Sector.Ledger lp = live.getSectors().realEstate().pending(), bp = back.getSectors().realEstate().pending();
        assertTrue("(b) what Real Estate paid on as the owners' agent, in its open ledger and its statement, exactly (" + lp.upkeepAsAgent + ", " + live.getSectors().realEstate().statement().upkeepAsAgent + ")",
                lp.upkeepAsAgent == bp.upkeepAsAgent && lp.upkeepSold == bp.upkeepSold && live.getSectors().realEstate().statement().upkeepAsAgent > 0
                        && live.getSectors().realEstate().statement().upkeepAsAgent == back.getSectors().realEstate().statement().upkeepAsAgent);
        assertTrue("(b) the bank's home book", Double.compare(live.getBank().getHomeMortgageBook(), back.getBank().getHomeMortgageBook()) == 0 && live.getBank().getHomeMortgageBook() > 0);
        assertTrue("(b) a load trades nothing: no closing in the loaded month's flows beyond the saved ones", bm.closedHomes(0) + bm.closedHomes(1) + bm.closedHomes(2) + bm.closedHomes(3)
                == hm.closedHomes(0) + hm.closedHomes(1) + hm.closedHomes(2) + hm.closedHomes(3));

        // (c) the next two months, the city that saved and the city that loaded
        quietly(() -> { ParkingCheck.play(live, 0); ParkingCheck.play(back, 0); });
        HouseholdBalance ha = live.getHouseholdBalance(), hb = back.getHouseholdBalance();
        boolean bills = Double.compare(ha.homeBillsBilled(), hb.homeBillsBilled()) == 0 && Double.compare(ha.homeBillsPaid(), hb.homeBillsPaid()) == 0
                && Double.compare(ha.homeBillsUnpaid(), hb.homeBillsUnpaid()) == 0;
        for (Household c : ha.cells()) bills &= Double.compare(ha.ownerBillOf(c.key()), hb.ownerBillOf(c.key())) == 0;
        assertTrue("(c) the next month's owner bills are the same to the bit, cell by cell (billed " + ha.homeBillsBilled() + ")", bills && ha.homeBillsBilled() > 0);
        var lre = live.getSectors().realEstate();
        var bre = back.getSectors().realEstate();
        sameJson("(c) ...the market's quotes, listings and charges after it", hm.snapshot().classes, bm.snapshot().classes);
        sameJson("(c) ...its seller cohorts", hm.snapshot().cohorts, bm.snapshot().cohorts);
        sameJson("(c) ...its common accounts", hm.snapshot().accounts, bm.snapshot().accounts);
        sameJson("(c) ...its month's flows", hm.snapshot().flows, bm.snapshot().flows);
        sameJson("(c) ...the positions", ha.homePositionsForSave(), hb.homePositionsForSave());
        sameJson("(c) ...the titles", inv.forSave(), HomeMarketCheck.invOf(back).forSave());
        sameJson("(c) ...the first post-load allocation of the bays", lre.parking().forSave(), bre.parking().forSave());
        sameJson("(c) ...the housing market's leases", lre.housingMarket().forSave(), bre.housingMarket().forSave());
        assertTrue("(c) ...the bank's home flows", Double.compare(live.getBank().getHomeLent(), back.getBank().getHomeLent()) == 0
                && Double.compare(live.getBank().getHomeRepaid(), back.getBank().getHomeRepaid()) == 0
                && Double.compare(live.getBank().getHomeInterest(), back.getBank().getHomeInterest()) == 0);
        quietly(() -> { ParkingCheck.play(live, 0); ParkingCheck.play(back, 0); });
        assertTrue("(c) ...and the month after, the next owner bill included", Double.compare(ha.homeBillsBilled(), hb.homeBillsBilled()) == 0);
        sameJson("(c) ...and the market after it", hm.snapshot(), bm.snapshot());
        sameJson("(c) ...and the positions after it", ha.homePositionsForSave(), hb.homePositionsForSave());
        sameJson("(c) ...and the contracts", ha.homeContracts().forSave(), hb.homeContracts().forSave());
        Game none = quietlyGet(() -> ParkingCheck.ownerFree(ParkingCheck.ownerFreeCity("savefile-homes-old")));
        quietly(() -> { for (int m = 0; m < 2; m++) ParkingCheck.play(none, 0); });
        GameFiles nf = none.getGameFiles();
        // (a) a save from before the keys: a city nobody owns a home in, saved, its two keys taken out
        assertTrue("(a) a village nobody has bought a home in saves", quietlyGet(() -> none.saveGame(10, "homes before")).ok);
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(nf.saveFile(10))).getAsJsonObject();
        assertTrue("(a) the save names the home market and the positions", json.has("homeMarket") && json.has("homePositions") && json.has("homeContracts"));
        json.remove("homeMarket");
        json.remove("homePositions");
        json.remove("homeContracts");
        Game old = loadEditedNativeSave(nf, json, "savefile-homes-before-keys");
        boolean realEstates = true;
        for (HousingInventory.Stock st : HomeMarketCheck.invOf(old).stock())
            for (HousingInventory.Owner o : new HousingInventory.Owner[] {HousingInventory.Owner.HOUSEHOLD, HousingInventory.Owner.ESTATE, HousingInventory.Owner.OUTBOUND})
                realEstates &= HomeMarketCheck.invOf(old).owned(st.key(), o) == 0;
        assertTrue("(a) a save without the keys loads (no failure, the month it was saved in)", old.getLoadFailure() == null && old.getMonth() == none.getMonth());
        assertTrue("(a) ...as a city nobody owns a home in: no position, no title but Real Estate's, an empty market",
                realEstates && old.getHouseholdBalance().homePositionsForSave().isEmpty() && old.getHouseholdBalance().ownerHouseholds() == 0
                        && HomeMarketCheck.marketOf(old).snapshot().classes.isEmpty() && HomeMarketCheck.marketOf(old).cohorts().isEmpty() && HomeMarketCheck.marketOf(old).accounts().isEmpty());
        quietly(() -> ParkingCheck.play(old, 0));
        assertTrue("(a) ...and plays its next month, striking the market anew, the books exact (residual " + old.getLastMoneyAudit().residual + ")",
                old.getMonth() == none.getMonth() + 1 && !HomeMarketCheck.marketOf(old).snapshot().classes.isEmpty()
                        && Math.abs(old.getLastMoneyAudit().residual) <= MoneyAudit.tolerance(Math.abs(old.getLastMoneyAudit().before) + Math.abs(old.getLastMoneyAudit().after)
                        + old.getLastMoneyAudit().inflows + old.getLastMoneyAudit().outflows));

    }

    /* ==================== LP1: the bank's sold packages cross a save ==================== */

    /** Which kinds of package a bank has live, by LoanPackage.Kind.ordinal(). */
    static boolean[] packageKinds(Game g) {
        boolean[] on = new boolean[LoanPackage.Kind.values().length];
        for (LoanPackage.Sold p : g.getBank().packages().live) on[p.kind.ordinal()] = true;
        return on;
    }

    /** Two sums of money the same to the cent (the books are in thousands of dollars: a cent is 1e-5). */
    static boolean cents(double a, double b) { return Math.abs(a - b) <= 0.5e-5; }

    static double sumOf(double[][] a) {
        double s = 0;
        for (double[] r : a) for (double v : r) s += v;
        return s;
    }

    static boolean packageRefused(LoanPackage.Book into, LoanPackage.Book saved) {
        String before = HomeMarketCheck.jsonOf(into.forSave());
        try { into.restore(saved); return false; } catch (IllegalArgumentException e) { return HomeMarketCheck.jsonOf(into.forSave()).equals(before); }
    }

    /**
     * A played city whose bank has sold packages of all three kinds to the fund and abroad (LP1; PackageCheck plays on from it): the owners' village with
     * its households buying homes for three months; then the bank is short of capital (its cash cut to the middle of its band, so it sells below par to
     * lend on), and for five months the fund is paid into and orders packages.
     */
    static Game sellingCity(String label) {
        Game live = quietlyGet(() -> HomeMarketCheck.ownerVillage(label));
        Bank bank = live.getBank();
        HomeMarketCheck.marketOf(live).setHouseholdBuying(true);
        quietly(() -> { for (int m = 0; m < 3; m++) ParkingCheck.play(live, 0); });
        double middle = (bank.capitalMinimum() + bank.capitalTarget()) / 2;
        bank.setCash(bank.getCash() - bank.equity() * (1 - middle / bank.capitalRatio()));
        quietly(() -> { for (int m = 0; m < 5; m++) { live.fundPayIn(1e12); live.fundBuyPackages(live.getFund().getCash()); ParkingCheck.play(live, 0); } });
        return live;
    }

    /** LP4: the orders of each kind the city that saves has standing (thousands), insured, uninsured and cards: each more than a month of its kind sells here. */
    static final double[] BY_KIND = {3, 5, 7};

    /** Whether a fund's orders by kind are these, to the bit. */
    static boolean byKind(TreasuryFund f, double[] want) {
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) if (Double.compare(f.getPackageOrder(k), want[k.ordinal()]) != 0) return false;
        return true;
    }

    static void packagesCrossASave() throws Exception {
        System.out.println("--- LP1: the bank's sold packages ---");
        com.google.gson.Gson gson = new com.google.gson.GsonBuilder().serializeSpecialFloatingPointValues().create();
        Game live = sellingCity("savefile-packages");
        GameFiles files = live.getGameFiles();
        Bank bank = live.getBank();
        // ...and orders stand, for the month after the save: one of each kind (LP4), and one of any kind, of the rest of the fund's free cash (LP1).
        quietly(() -> {
            live.fundPayIn(1e12);
            for (LoanPackage.Kind k : LoanPackage.Kind.values()) live.fundBuyPackages(k, BY_KIND[k.ordinal()]);
            live.fundBuyPackages(1e12);
        });
        boolean[] kinds = packageKinds(live);
        LoanPackage.Book now = bank.packages();
        TreasuryFund lf = live.getFund();
        ForeignAccounts la = live.getForeignAccounts();
        assertTrue("(a) fixture: the bank has sold packages of all three kinds (insured " + kinds[0] + ", uninsured " + kinds[1] + ", cards " + kinds[2] + "; " + now.live.size() + " live), to the fund ("
                        + lf.getPackagesBought() + " bought) and abroad (" + la.getPackagesHeld() + " held)",
                kinds[0] && kinds[1] && kinds[2] && lf.getPackagesBought() > 0 && lf.getPackageInterest() > 0 && la.getPackagesHeld() > 0);
        assertTrue("(a) fixture: ...with the months of new loans and sales in their rings, the yearly default rates seen, a laxity on the uninsured contracts and the card book, and the last month's sales tallied",
                sumOf(now.lentRing) > 0 && sumOf(now.soldRing) > 0 && now.cdrCount[0] + now.cdrCount[1] + now.cdrCount[2] > 0 && !now.laxity.isEmpty() && now.cardBefore > 0
                        && now.monthProceeds[0] + now.monthProceeds[1] + now.monthProceeds[2] > 0 && now.monthInterest[0] + now.monthInterest[1] > 0);
        assertTrue("(e) fixture: the player's order for packages stands (" + lf.getPackageOrder() + ")", lf.getPackageOrder() > 0);
        assertTrue("(e) fixture: ...and an order of each kind (LP4: " + lf.getPackageOrder(LoanPackage.Kind.INSURED) + ", " + lf.getPackageOrder(LoanPackage.Kind.UNINSURED) + ", "
                + lf.getPackageOrder(LoanPackage.Kind.CARDS) + ")", byKind(lf, BY_KIND));
        bank.packages().destroyed(false, 1.25, 0.0625, 0.03125); bank.packages().destroyed(true, 2.5, 0.125, 0.015625);   // LP1: what a home destroyed settled for the pool, waiting for the month after (HomeMarket.destroyed())
        int monthSaved = live.getMonth();
        assertTrue("(a) the city that sold them saves", quietlyGet(() -> live.saveGame(10, "sold packages")).ok);
        Game back = new Game(files);
        quietly(() -> back.loadGameSave(10));
        ParkingCheck.hold(back);   // the fixture's premise (business investment and the auto-builder held) is not in a save: the twin that loads is held as the city that saved is
        HomeMarketCheck.marketOf(back).setHouseholdBuying(true);
        assertTrue("(a) ...and loads at its month", back.getLoadFailure() == null && back.getMonth() == monthSaved);

        LoanPackage.Book sb = bank.packages().forSave(), lb = back.getBank().packages().forSave();
        sameJson("(a) every live package, every field (" + sb.live.size() + " of them), exactly", sb.live, lb.live);
        sameJson("(a) the next package's number, and the rings of the month's new loans and of its sales with where they stand",
                new Object[] {sb.nextId, sb.lentRing, sb.soldRing, sb.ringAt}, new Object[] {lb.nextId, lb.lentRing, lb.soldRing, lb.ringAt});
        sameJson("(a) the yearly default rates seen, how many, and where the ring stands", new Object[] {sb.cdrRing, sb.cdrCount, sb.cdrAt}, new Object[] {lb.cdrRing, lb.cdrCount, lb.cdrAt});
        sameJson("(a) the home market's pool as the last step left it (" + java.util.Arrays.toString(sb.marketBefore) + ")", sb.marketBefore, lb.marketBefore);
        sameJson("(a) the laxity of each uninsured contract (" + sb.laxity.size() + "), the book's laxity, the card book before and its laxity",
                new Object[] {sb.laxity, sb.bookLax, sb.cardBefore, sb.cardLax}, new Object[] {lb.laxity, lb.bookLax, lb.cardBefore, lb.cardLax});
        sameJson("(a) the month's tallies: what was lent, offered, brought in and gained, sold to each buyer at what price, and what the buyers were paid and bore",
                new Object[] {sb.monthLent, sb.monthOffered, sb.monthProceeds, sb.monthGains, sb.monthSoldTo, sb.monthPrice, sb.monthInterest, sb.monthServicing, sb.monthPrincipal, sb.monthLosses, sb.monthBought},
                new Object[] {lb.monthLent, lb.monthOffered, lb.monthProceeds, lb.monthGains, lb.monthSoldTo, lb.monthPrice, lb.monthInterest, lb.monthServicing, lb.monthPrincipal, lb.monthLosses, lb.monthBought});
        sameJson("(a) the book whole", sb, lb);
        sameJson("(a) what a home destroyed settled for the pool, waiting for the next month's step (uninsured, insured), as the save file carried it", sb.pending, lb.pending);
        assertTrue("(a) fixture: it was something (" + java.util.Arrays.deepToString(sb.pending) + ")", sb.pending[0][0] == 1.25 && sb.pending[1][0] == 2.5 && sb.pending[0][1] > 0 && sb.pending[1][2] > 0);
        bank.packages().pending = new double[2][3]; back.getBank().packages().pending = new double[2][3];   // ...the fixture's figures came from no sale: neither city goes on with them
        // ...a pool and a claim on it (the village's pool stands empty), through the JSON a save is, and a book that does not fit today's rings or is not a number
        LoanPackage.Book pooled = bank.packages().forSave();
        pooled.marketBefore = new double[] {3.5, 4.25};
        pooled.live.get(0).inMarket = 1.25;
        LoanPackage.Book pooledBack = new LoanPackage.Book();
        pooledBack.restore(gson.fromJson(gson.toJson(pooled), LoanPackage.Book.class));
        sameJson("(a) a pool of loans for sale and a package's claim on it cross the JSON of a save, exactly", pooled, pooledBack.forSave());
        LoanPackage.Book odd = bank.packages().forSave();
        odd.lentRing = new double[][] {{1, 2, 3}, new double[LoanPackage.Book.YEAR + 4]};
        odd.lentRing[1][0] = 7;
        odd.lentRing[1][LoanPackage.Book.YEAR + 3] = 9;
        LoanPackage.Book fits = new LoanPackage.Book();
        fits.restore(odd);
        boolean fitted = fits.lentRing.length == 3 && fits.lentRing[0].length == LoanPackage.Book.YEAR && fits.lentRing[1].length == LoanPackage.Book.YEAR && fits.lentRing[2].length == LoanPackage.Book.YEAR
                && fits.lentRing[0][2] == 3 && fits.lentRing[0][3] == 0 && fits.lentRing[1][0] == 7 && sumOf(new double[][] {fits.lentRing[1]}) == 7 && sumOf(new double[][] {fits.lentRing[2]}) == 0;
        assertTrue("(a) a ring shorter or longer than today's is read as far as it fits, and the rest is zero", fitted);
        LoanPackage.Book negative = bank.packages().forSave(), notANumber = bank.packages().forSave(), noKind = bank.packages().forSave(), twice = bank.packages().forSave(), offRing = bank.packages().forSave();
        negative.live.get(0).balance = -1;
        notANumber.cardLax = Double.NaN;
        noKind.live.get(0).kind = null;
        twice.live.add(twice.live.get(0).copy());
        offRing.ringAt = LoanPackage.Book.YEAR;
        LoanPackage.Book held = new LoanPackage.Book();
        held.restore(bank.packages().forSave());
        assertTrue("(a) a figure below zero, one that is not a number, a package with no kind, an id used twice and a ring's position off its ring are each refused whole, nothing changing",
                packageRefused(held, negative) && packageRefused(held, notANumber) && packageRefused(held, noKind) && packageRefused(held, twice) && packageRefused(held, offRing));
        LoanPackage.Book loss = bank.packages().forSave();
        loss.monthGains[1] = -2.5;
        LoanPackage.Book lossBack = new LoanPackage.Book();
        lossBack.restore(loss);
        assertTrue("(a) ...but a month's loss on a sale (its gain below zero) is kept", lossBack.monthGains[1] == -2.5);
        LoanPackage.Book oldSave = bank.packages().forSave(), bareBack = new LoanPackage.Book();
        oldSave.pending = null;                                                  // LP1: a save from before a home destroyed settled for the pool has no such record
        bareBack.restore(gson.fromJson(gson.toJson(oldSave), LoanPackage.Book.class));
        LoanPackage.Book badFigure = bank.packages().forSave();
        badFigure.pending[1][2] = Double.NaN;
        assertTrue("(a) a save with no record of what a home destroyed settled for the pool reads none (two kinds of three zeros), and a figure of it that is not a number is refused whole",
                java.util.Arrays.deepEquals(bareBack.pending, new double[2][3]) && packageRefused(held, badFigure));

        // (b) the bank's books
        Bank lbk = bank, bbk = back.getBank();
        assertTrue("(b) the bank's book, weighted book and equity read the same after the load as before it (" + lbk.getBook() + ", " + lbk.getWeightedBook() + ", " + lbk.equity() + "; loaded " + bbk.getBook()
                        + ", " + bbk.getWeightedBook() + ", " + bbk.equity() + ")",
                Double.compare(lbk.getBook(), bbk.getBook()) == 0 && Double.compare(lbk.getWeightedBook(), bbk.getWeightedBook()) == 0 && Double.compare(lbk.equity(), bbk.equity()) == 0);
        boolean sold = true;
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) sold &= Double.compare(lbk.packages().soldBalance(k), bbk.packages().soldBalance(k)) == 0 && lbk.packages().soldBalance(k) > 0;
        for (LoanPackage.Buyer b : LoanPackage.Buyer.values()) sold &= Double.compare(lbk.packages().heldBy(b), bbk.packages().heldBy(b)) == 0;
        assertTrue("(b) ...and what is sold of each kind, and what each buyer holds", sold);

        // (e) the fund's and abroad's sums
        TreasuryFund bf = back.getFund();
        ForeignAccounts ba = back.getForeignAccounts();
        assertTrue("(e) the fund's package sums (bought " + lf.getPackagesBought() + ", interest " + lf.getPackageInterest() + ", principal " + lf.getPackagePrincipal() + ", losses " + lf.getPackageLosses()
                        + ") and its order (" + lf.getPackageOrder() + ") survive the load, and the month's four with them",
                Double.compare(lf.getPackagesBought(), bf.getPackagesBought()) == 0 && Double.compare(lf.getPackageInterest(), bf.getPackageInterest()) == 0
                        && Double.compare(lf.getPackagePrincipal(), bf.getPackagePrincipal()) == 0 && Double.compare(lf.getPackageLosses(), bf.getPackageLosses()) == 0
                        && Double.compare(lf.getPackageOrder(), bf.getPackageOrder()) == 0 && Double.compare(lf.getMonthPackagesBought(), bf.getMonthPackagesBought()) == 0
                        && Double.compare(lf.getMonthPackageInterest(), bf.getMonthPackageInterest()) == 0 && Double.compare(lf.getMonthPackagePrincipal(), bf.getMonthPackagePrincipal()) == 0
                        && Double.compare(lf.getMonthPackageLosses(), bf.getMonthPackageLosses()) == 0);
        assertTrue("(e) what is held abroad (" + la.getPackagesHeld() + ") survives the load", Double.compare(la.getPackagesHeld(), ba.getPackagesHeld()) == 0 && ba.getPackagesHeld() > 0);
        assertTrue("(e) LP4: the player's order of each kind survives the load (" + bf.getPackageOrder(LoanPackage.Kind.INSURED) + ", " + bf.getPackageOrder(LoanPackage.Kind.UNINSURED) + ", "
                + bf.getPackageOrder(LoanPackage.Kind.CARDS) + "), beside the order of any kind", byKind(bf, BY_KIND) && Double.compare(lf.getPackageOrder(), bf.getPackageOrder()) == 0);
        TreasuryFund.State lp1Fund = lf.toState();
        lp1Fund.life = java.util.Arrays.copyOf(lp1Fund.life, 28);
        TreasuryFund readLp1 = new TreasuryFund();
        readLp1.restore(lp1Fund);
        assertTrue("(e) LP4: a fund saved by 0.9.309 (28 sums, the last its order of any kind) reads that order (" + readLp1.getPackageOrder() + ") and none of any one kind",
                Double.compare(readLp1.getPackageOrder(), lf.getPackageOrder()) == 0 && byKind(readLp1, new double[3]) && readLp1.handReserve() == lf.getPackageOrder());
        TreasuryFund.State olderFund = lf.toState();
        olderFund.life = java.util.Arrays.copyOf(olderFund.life, 23);
        olderFund.month = java.util.Arrays.copyOf(olderFund.month, 11);
        TreasuryFund readOlder = new TreasuryFund();
        readOlder.restore(olderFund);
        double[] slots = la.toSaveArray();
        ForeignAccounts abroadOlder = new ForeignAccounts();
        abroadOlder.restore(java.util.Arrays.copyOf(slots, ForeignAccounts.PACKAGES_HELD_SLOT));
        assertTrue("(e) a fund saved before the packages, and a foreign account, read none: the sums, the order and the month's, and what is held abroad are 0 (the account's array is " + slots.length + " slots)",
                readOlder.getPackagesBought() == 0 && readOlder.getPackageInterest() == 0 && readOlder.getPackagePrincipal() == 0 && readOlder.getPackageLosses() == 0 && readOlder.getPackageOrder() == 0
                        && readOlder.getMonthPackagesBought() == 0 && readOlder.getMonthPackageInterest() == 0 && abroadOlder.getPackagesHeld() == 0
                        && slots.length == ForeignAccounts.SAVE_SLOTS && slots[ForeignAccounts.PACKAGES_HELD_SLOT] == la.getPackagesHeld());

        // (d) a save from before: the same file without the book's key
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(10))).getAsJsonObject();
        assertTrue("(d) the save names the book (loanPackages)", json.has("loanPackages"));
        int format = json.get("saveFormat").getAsInt();
        json.remove("loanPackages");
        Game old = loadEditedNativeSave(files, json, "savefile-packages-before-key");
        ParkingCheck.hold(old);
        assertTrue("(d) a save without the key loads (no failure, the month it was saved in)", old.getLoadFailure() == null && old.getMonth() == monthSaved);
        boolean empty = old.getBank().packages().live.isEmpty();
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) empty &= old.getBank().packages().soldBalance(k) == 0;
        sameJson("(d) ...with no packages and an empty book, as a bank that has sold nothing", new LoanPackage.Book().forSave(), old.getBank().packages().forSave());
        assertTrue("(d) ...none live, nothing sold of any kind (the saved city's bank had " + sb.live.size() + " live)", empty);
        assertTrue("(d) no bump: the save is at GameVersion.SAVE_FORMAT (" + GameVersion.SAVE_FORMAT + "), the format the build writes, which is still read (oldest " + GameVersion.OLDEST_LOADABLE_FORMAT + ")",
                format == GameVersion.SAVE_FORMAT && !GameVersion.isNoLongerReadable(format));

        // (c) the next month: the city that saved and the city that loaded sell and pass through the same
        quietly(() -> { ParkingCheck.play(live, 0); ParkingCheck.play(back, 0); });
        LoanPackage.Book sa = bank.packages(), ba2 = back.getBank().packages();
        boolean sale = true, passed = true;
        double proceeds = 0, interest = 0;
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) {
            sale &= cents(sa.lentMonth(k), ba2.lentMonth(k)) && cents(sa.offered(k), ba2.offered(k)) && cents(sa.proceeds(k), ba2.proceeds(k)) && cents(sa.gains(k), ba2.gains(k));
            proceeds += sa.proceeds(k);
            for (LoanPackage.Buyer b : LoanPackage.Buyer.values()) sale &= cents(sa.soldTo(k, b), ba2.soldTo(k, b)) && cents(sa.lastPrice(k, b), ba2.lastPrice(k, b));
        }
        for (LoanPackage.Buyer b : LoanPackage.Buyer.values()) {
            passed &= cents(sa.interestPaid(b), ba2.interestPaid(b)) && cents(sa.servicingKept(b), ba2.servicingKept(b)) && cents(sa.principalPaid(b), ba2.principalPaid(b))
                    && cents(sa.lossesBorne(b), ba2.lossesBorne(b)) && cents(sa.boughtBy(b), ba2.boughtBy(b));
            interest += sa.interestPaid(b);
        }
        assertTrue("(c) the next month's sale is the same to the cent, kind by kind and buyer by buyer (brought in " + proceeds + ")", sale && proceeds > 0);
        assertTrue("(c) ...and its pass-through: the interest, the bank's servicing, the principal, the losses and the purchases of each buyer (interest " + interest + ")", passed && interest > 0);
        assertTrue("(c) ...the bank's own lines for them: the gains on the sales, the interest passed, the servicing kept and the losses passed",
                cents(bank.getPackageGains(), back.getBank().getPackageGains()) && cents(bank.getPassedInterest(), back.getBank().getPassedInterest())
                        && cents(bank.getServicingFees(), back.getBank().getServicingFees()) && cents(bank.getPassedLosses(), back.getBank().getPassedLosses()));
        assertTrue("(c) ...the fund's sums and abroad's stock after it, and the order spent",
                cents(lf.getPackagesBought(), bf.getPackagesBought()) && cents(lf.getPackageInterest(), bf.getPackageInterest()) && cents(lf.getPackagePrincipal(), bf.getPackagePrincipal())
                        && cents(lf.getPackageLosses(), bf.getPackageLosses()) && cents(la.getPackagesHeld(), ba.getPackagesHeld()) && lf.getPackageOrder() == 0 && bf.getPackageOrder() == 0
                        && byKind(lf, new double[3]) && byKind(bf, new double[3]));
        sameJson("(c) ...the packages themselves, the rings, the pool, the laxities and the tallies after it", sa.forSave(), ba2.forSave());
        assertTrue("(c) ...and the bank's book, weighted book and equity after it", Double.compare(bank.getBook(), back.getBank().getBook()) == 0
                && Double.compare(bank.getWeightedBook(), back.getBank().getWeightedBook()) == 0 && Double.compare(bank.equity(), back.getBank().equity()) == 0);
        quietly(() -> ParkingCheck.play(old, 0));
        assertTrue("(d) ...and the city with no packages plays its next month", old.getMonth() == monthSaved + 1);
    }

    /** Asserts two saved forms are the same to the bit and, if not, prints where they first differ (what the load did not carry). */
    static void sameJson(String label, Object live, Object loaded) {
        String a = HomeMarketCheck.jsonOf(live), b = HomeMarketCheck.jsonOf(loaded);
        boolean ok = a.equals(b);
        assertTrue(label, ok);
        if (ok) return;
        int i = 0, n = Math.min(a.length(), b.length());
        while (i < n && a.charAt(i) == b.charAt(i)) i++;
        System.out.println("      first difference at " + i + ": saved city ..." + a.substring(Math.max(0, i - 90), Math.min(a.length(), i + 50))
                + "  | loaded city ..." + b.substring(Math.max(0, i - 90), Math.min(b.length(), i + 50)));
    }

    /* ==================== LE1: the city book's weight crosses a save ==================== */

    /** The seed of the city the weight is caused in (WholesaleFundingCheck's), on the Random path. */
    static final int CITY_WEIGHT_SEED = 22;
    /**
     * Each auction's requested face in thousands. With a two-year bond among the terms, the desk's month-53 purchase
     * has a different maturity mix from the bank's own book.
     */
    static final double CITY_WEIGHT_BORROW = 400;
    /** ...their terms in years, and the month each is sold in: pieces of three maturities in the bank's book. */
    static final int[] CITY_WEIGHT_YEARS = {30, 5, 2}, CITY_WEIGHT_MONTHS = {12, 20, 28};
    /** ...and the last month the city plays looking for a month the desk bought onto that book. */
    static final int CITY_WEIGHT_LAST_MONTH = 60;

    /** The bank's city book as its weight table shows it. */
    static Bank.WeightRow cityRow(Bank b) {
        for (Bank.WeightRow r : b.weightTable()) if (r.book() == Bank.Book.CITY) return r;
        return null;
    }

    /** The city book weighed paper by paper at each piece's months left, as Game.refreshBank() weighs it. */
    static double cityWeightRederived(Game g) {
        double w = 0;
        for (Debt paper : g.getDebtManager().getDebt()) if (!paper.isForeign()) w += Bank.cityPaperWeight(paper.bankPrincipalPaid(), paper.getRemainingMonths());
        return w;
    }

    /**
     * HL2 (REV-HL2 r2): the budget's line for the fees nobody paid (NationalAccounts.getFeesUnpaid()) is the government block's 59th entry.
     * Saved and read back, and a save from before HL2, whose block is 58 long, reads none: the line was not struck then.
     */
    static void feesUnpaidCrossesASave() {
        System.out.println("--- HL2: the fees nobody paid cross a save, and a save from before them reads none ---");
        NationalAccounts lines = new NationalAccounts();
        lines.setFeesUnpaid(13);
        double[] saved = lines.governmentToSave();
        NationalAccounts again = new NationalAccounts(), older = new NationalAccounts();
        again.restoreGovernment(saved);
        older.setFeesUnpaid(13);
        older.restoreGovernment(java.util.Arrays.copyOf(saved, 58)); // the length before HL2's line
        assertTrue("fixture: the government block is 59 long, the fees nobody paid its last (" + saved.length + ", " + saved[saved.length - 1] + ")",
                saved.length == 59 && saved[58] == 13);
        assertTrue("the fees nobody paid are saved and read back (" + again.getFeesUnpaid() + ")", again.getFeesUnpaid() == 13);
        assertTrue("...and a save from before HL2, its block 58 long, reads none (" + older.getFeesUnpaid() + ")", older.getFeesUnpaid() == 0);
    }

    /**
     * LE1 (the orchestrator's, from LQ2's ReloadCheck): the desk's trades after the month's last refreshBank() reweigh the
     * city book in proportion (Bank.addToCityBook()), the load's refresh re-derived it paper by paper at each piece's months
     * left, and the held books carried the face but not the weight; so a loaded city's capital rule at the top of its first
     * month (Game.startOfMonthUpdate()) read a different book from the running city's. Caused in a played city whose bank
     * holds three maturities of the city's paper and whose desk bought onto that book in the month saved.
     */
    static void cityWeightCrossesASave() {
        System.out.println("--- LE1: the city book's weight crosses a save to the bit, and a save from before it reads the re-derived one ---");
        Game g = new Game(GameFiles.scratch("savefile-city-weight"));
        quietly(() -> g.newGame(Founding.defaults().withPath(Nations.Path.RANDOM, CITY_WEIGHT_SEED)));
        g.setRescueMode(TreasuryFund.RescueMode.BUTTON);
        for (int i = 0; i < CITY_WEIGHT_YEARS.length; i++) {
            while (g.getMonth() < CITY_WEIGHT_MONTHS[i]) quietly(g::toggleNextMonth);
            int years = CITY_WEIGHT_YEARS[i];
            quietly(() -> g.handleLongBondLogic(CITY_WEIGHT_BORROW, years, g.issueLot("Term"), Auction.Cap.FILL, false));
        }
        Bank b = g.getBank();
        double rederived = 0;
        boolean caused = false;
        while (!caused && g.getMonth() < CITY_WEIGHT_LAST_MONTH) {
            quietly(g::toggleNextMonth);
            rederived = cityWeightRederived(g);
            caused = b.getPaperBoughtFromHouseholds() + b.getPaperBoughtFromFirms() > 0 && Math.abs(cityRow(b).weighted() - rederived) > 1e-3;
        }
        java.util.Set<Integer> terms = new java.util.TreeSet<>();
        for (Debt paper : g.getDebtManager().getDebt()) if (!paper.isForeign() && paper.bankPrincipalPaid() > 0) terms.add(paper.getRemainingMonths());
        double liveCity = cityRow(b).weighted(), liveBook = b.getWeightedBook(), liveRatio = b.capitalRatio(), liveGrowth = b.lendingGrowthLimit();
        System.out.printf("   LE1 m%d: the bank holds the city's paper at %s months left, the desk bought %.2f from the households and %.2f from the firms;"
                        + " the city book weighs %.6f, paper by paper %.6f; the weighted book %.6f, capital ratio %.8f (target %.4f)%n",
                g.getMonth(), terms, b.getPaperBoughtFromHouseholds(), b.getPaperBoughtFromFirms(), liveCity, rederived, liveBook, liveRatio, b.capitalTarget());
        assertTrue("LE1 fixture: the bank holds three maturities of the city's paper, and the desk bought onto that book in the month saved, so its weight is the proportional one and not the paper-by-paper one",
                caused && terms.size() >= CITY_WEIGHT_YEARS.length);

        assertTrue("LE1: the city saves", quietlyGet(() -> g.saveGame(10, "LE1 city weight")).ok);
        g.awaitSaves();
        Game back = new Game(g.getGameFiles());
        quietly(() -> back.loadGameSave(10));
        Bank l = back.getBank();
        System.out.printf("   loaded: the city book weighs %.6f, the weighted book %.6f, capital ratio %.8f%n", cityRow(l).weighted(), l.getWeightedBook(), l.capitalRatio());
        assertTrue("LE1: the loaded bank's city book weighs what the running city's does, to the bit, and so its weighted book, its capital ratio and the growth its rule allows",
                back.getLoadFailure() == null && Double.compare(cityRow(l).weighted(), liveCity) == 0 && Double.compare(l.getWeightedBook(), liveBook) == 0
                        && Double.compare(l.capitalRatio(), liveRatio) == 0 && Double.compare(l.lendingGrowthLimit(), liveGrowth) == 0);

        // A save from before LE1: its held books without the weight.
        Game old = new Game(g.getGameFiles());
        boolean edited = false;
        try {
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(g.getGameFiles().saveFile(10))).getAsJsonObject();
            edited = json.getAsJsonObject("bankHeldBooks").remove("cityWeighted") != null;
            Files.writeString(g.getGameFiles().saveFile(10), json.toString());
        } catch (IOException | RuntimeException e) {
            System.out.println("   the save could not be edited: " + e);
        }
        quietly(() -> old.loadGameSave(10));
        Bank o = old.getBank();
        System.out.printf("   a save from before LE1: the city book weighs %.6f%n", cityRow(o).weighted());
        assertTrue("LE1: a save from before LE1 (its held books without the weight) loads with the book weighed paper by paper, the figure every load struck before, and the rest of its held books as saved",
                edited && old.getLoadFailure() == null && Double.compare(cityRow(o).weighted(), cityWeightRederived(old)) == 0
                        && Double.compare(cityRow(o).weighted(), rederived) == 0 && Double.compare(o.getCityBook(), b.getCityBook()) == 0);

        // The old save reads its re-derived book on the first press, but either weight leaves the lending limit free.
        boolean legacyLimitUnchanged = liveRatio > b.capitalTarget() && o.capitalRatio() > o.capitalTarget()
                && Double.compare(o.lendingGrowthLimit(), liveGrowth) == 0;
        for (int months = 1; months <= 2; months++) {
            quietly(g::toggleNextMonth);
            quietly(back::toggleNextMonth);
            quietly(old::toggleNextMonth);
            Bank gn = g.getBank(), bn = back.getBank(), on = old.getBank();
            assertTrue("LE1: at month +" + months + " the reloaded city's bank lines, funding and weighted book are the running city's, to the bit",
                    java.util.Arrays.equals(gn.monthLinesToSave(), bn.monthLinesToSave())
                            && java.util.Arrays.equals(gn.fundingToSave(), bn.fundingToSave())
                            && Double.compare(gn.getWeightedBook(), bn.getWeightedBook()) == 0);
            assertTrue("LE1: at month +" + months + " the old save's first refresh has restored the running city's book, bank lines and funding, to the bit",
                    legacyLimitUnchanged && java.util.Arrays.equals(gn.monthLinesToSave(), on.monthLinesToSave())
                            && java.util.Arrays.equals(gn.fundingToSave(), on.fundingToSave())
                            && Double.compare(gn.getWeightedBook(), on.getWeightedBook()) == 0);
        }
        g.awaitSaves();
        back.awaitSaves();
        old.awaitSaves();
    }

    /**
     * HO4: the city's lending rules (CreditRules) cross the real writer and loader on a scratch folder, on the current save format (no bump):
     * every dial moved, saved to the autosave slot and loaded into another city; a save without the key, or with its array one dial short,
     * reads the defaults for what it lacks (the last dial its initial, the others as saved), each loaded into a city whose rules are moved; a
     * new city founded over moved rules starts at the defaults.
     * No save slot of the player's is written: the folder is TempDirs'.
     */
    static boolean creditRulesSave() throws Exception {
        Path root = TempDirs.create("ho4-credit-save");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        Game g = new Game(files);
        quietly(g::run);
        CreditRules.Dial[] dials = CreditRules.Dial.values();
        for (CreditRules.Dial dial : dials) {
            double moved = dial.min + (dial.max - dial.min) * .4;
            // The stress add-on's 40% of its range is its default (2 points): a rule that reads its default whether or not it was saved proves nothing.
            if (Math.abs(moved - dial.initial) <= 1e-9) moved = dial.min + (dial.max - dial.min) * .6;
            g.getBank().credit().set(dial, moved);
        }
        double[] saved = g.getBank().credit().toSave();
        double[] defaults = new CreditRules().toSave();
        boolean ok = saved.length == dials.length;
        for (CreditRules.Dial dial : dials) ok &= saved[dial.ordinal()] != dial.initial;
        if (!ok) System.out.println("      HO4 save: fixture: not every lending rule was moved off its default: " + java.util.Arrays.toString(saved));
        boolean[] wrote = {false};
        quietly(() -> wrote[0] = g.saveGame(GameFiles.AUTOSAVE_SLOT, "HO4 lending rules").ok);
        ok &= wrote[0];
        Game loaded = new Game(files);
        quietly(() -> loaded.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        boolean same = java.util.Arrays.equals(saved, loaded.getBank().credit().toSave());
        if (!same) System.out.println("      HO4 save: loaded " + java.util.Arrays.toString(loaded.getBank().credit().toSave()) + " saved " + java.util.Arrays.toString(saved));
        ok &= same;
        // ...and the loaded city's households read them: the card's cap and minimum they are stamped with are the restored rules, not a stale default.
        boolean read = java.util.Arrays.equals(saved, loaded.getHouseholdBalance().creditRules().toSave());
        if (!read) System.out.println("      HO4 save: the loaded city's households read " + java.util.Arrays.toString(loaded.getHouseholdBalance().creditRules().toSave()));
        ok &= read;

        String text = Files.readString(files.saveFile(GameFiles.AUTOSAVE_SLOT));
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(text).getAsJsonObject();
        boolean current = json.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT;
        boolean written = json.has("creditRules") && json.getAsJsonArray("creditRules").size() == dials.length;
        if (!current || !written) System.out.println("      HO4 save: the file's format is " + json.get("saveFormat") + " (current " + GameVersion.SAVE_FORMAT
                + "), its creditRules " + json.get("creditRules"));
        ok &= current && written;
        // A file without the rules cannot be cut one dial short: the assertion fails here, it does not throw and end the harness.
        if (!written) { g.awaitSaves(); loaded.awaitSaves(); return false; }

        // Every case below starts from a city whose rules are moved (the round trip's `loaded`, its rules set to `saved` again before each),
        // so a default that comes back was brought back: a fresh city's rules are the defaults already, and would pass a load that skipped them.
        // A new city and a load both start from a fresh bank (Game.forgetTheCity() copies a blank Game's), whose rules Bank.reset() resets
        // again, and restore() resets what it does not read: so each case is shown red only with the rules shared across cities as well as
        // the reset it guards skipped (HO4-notes).

        // One dial short: the dial a save from before the last one lacks reads its initial, the others what they were saved as.
        com.google.gson.JsonObject shortOne = com.google.gson.JsonParser.parseString(text).getAsJsonObject();
        shortOne.getAsJsonArray("creditRules").remove(dials.length - 1);
        Files.writeString(files.saveFile(GameFiles.AUTOSAVE_SLOT), shortOne.toString());
        boolean moved = movedTo(loaded, saved);
        quietly(() -> loaded.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        double[] partialRules = loaded.getBank().credit().toSave();
        boolean cut = moved && partialRules.length == dials.length;
        for (CreditRules.Dial dial : dials)
            cut &= partialRules[dial.ordinal()] == (dial.ordinal() < dials.length - 1 ? saved[dial.ordinal()] : dial.initial);
        if (!cut) System.out.println("      HO4 save: one dial short, loaded over moved rules, read " + java.util.Arrays.toString(partialRules));
        assertTrue("HO4 a save one lending rule short, loaded into a city with every rule moved, reads that rule's default and the rest as saved", cut);
        ok &= cut;

        // A save from before the rules has no key at all: every rule reads its default, in the bank and in the households.
        com.google.gson.JsonObject without = com.google.gson.JsonParser.parseString(text).getAsJsonObject();
        without.remove("creditRules");
        Files.writeString(files.saveFile(GameFiles.AUTOSAVE_SLOT), without.toString());
        moved = movedTo(loaded, saved);
        quietly(() -> loaded.loadGameSave(GameFiles.AUTOSAVE_SLOT));
        boolean absent = moved && java.util.Arrays.equals(defaults, loaded.getBank().credit().toSave())
                && java.util.Arrays.equals(defaults, loaded.getHouseholdBalance().creditRules().toSave());
        if (!absent) System.out.println("      HO4 save: no key, loaded over moved rules, read " + java.util.Arrays.toString(loaded.getBank().credit().toSave()));
        assertTrue("HO4 a save from before the lending rules, loaded into a city with every rule moved, reads every rule's default", absent);
        ok &= absent;

        // A new city founded after the rules were moved starts at the defaults (Bank.reset()), and its households read them.
        moved = movedTo(loaded, saved);
        quietly(loaded::newGame);
        boolean fresh = moved && java.util.Arrays.equals(defaults, loaded.getBank().credit().toSave())
                && java.util.Arrays.equals(defaults, loaded.getHouseholdBalance().creditRules().toSave());
        if (!fresh) System.out.println("      HO4 save: a new city founded over moved rules read " + java.util.Arrays.toString(loaded.getBank().credit().toSave()));
        assertTrue("HO4 a new city founded after every lending rule was moved starts with every rule at its default", fresh);
        ok &= fresh;
        g.awaitSaves(); loaded.awaitSaves();
        return ok;
    }

    /** Sets every lending rule of a city to the values given, and says whether it now reads them (the fixture's precondition). */
    static boolean movedTo(Game city, double[] values) {
        for (CreditRules.Dial dial : CreditRules.Dial.values()) city.getBank().credit().set(dial, values[dial.ordinal()]);
        boolean ok = java.util.Arrays.equals(values, city.getBank().credit().toSave());
        if (!ok) System.out.println("      HO4 save: fixture: the rules did not take the moved values: " + java.util.Arrays.toString(city.getBank().credit().toSave()));
        return ok;
    }

    /** An edited native city loads from a valid slot in its own root, beside its actual history and map. */
    static Game loadEditedNativeSave(GameFiles source, com.google.gson.JsonObject city, String label) throws IOException {
        GameFiles files = GameFiles.scratch(label);
        Files.createDirectories(files.savesDirectory());
        Files.writeString(files.saveFile(10), new com.google.gson.GsonBuilder().serializeSpecialFloatingPointValues().create().toJson(city));
        Files.copy(source.historyFile(10), files.historyFile(10));
        if (Files.isRegularFile(source.mapFile(10))) Files.copy(source.mapFile(10), files.mapFile(10));
        Game loaded = new Game(files);
        quietly(() -> loaded.loadGameSave(10));
        return loaded;
    }

    /** Runs a piece of the city with the game's narration off. */
    static void quietly(Runnable r) {
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        try { r.run(); } finally { System.setOut(REAL_OUT); }
    }

    static <T> T quietlyGet(java.util.function.Supplier<T> s) {
        Object[] r = new Object[1];
        quietly(() -> r[0] = s.get());
        @SuppressWarnings("unchecked") T t = (T) r[0];
        return t;
    }

    /**
     * Whether a load of `slot` from `files` into `loaded` was refused at the
     * floor (0.7.120, batch I3): the save's format below
     * GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming
     * the build that saved it (noLongerReadable()), nothing of it applied -
     * the game's month its fresh first - and the file byte for byte `before`.
     * What a harness that loaded an older save through the load path asserts
     * since the floor was raised to 37 (Jerus, 2026-10-10: "old saves do not
     * matter, only once we publish to old saves matter"): the conversion it
     * exercised (FuelSplit, the two pools, the grid's land, the old world's
     * ground, the derived paid-in) is past the floor until old saves must
     * load again, and its pure half stays in its own harness.
     */
    static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before) {
        try {
            SaveHeader h = files.readHeader(slot);
            return h != null && h.isNoLongerReadable() && !GameVersion.isNoLongerReadable(GameVersion.SAVE_FORMAT)
                    && GameVersion.noLongerReadable(h.getGameVersion()).equals(loaded.getLoadFailure())
                    && loaded.getMonth() == 1 && java.util.Arrays.equals(before, Files.readAllBytes(files.saveFile(slot)));
        } catch (IOException e) {
            return false;
        }
    }

    /** Every file under a folder and its bytes, by its path within it - to say nothing in it moved. */
    static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException {
        java.util.Map<String, byte[]> files = new java.util.TreeMap<>();
        try (var walk = Files.walk(dir)) {
            for (Path p : (Iterable<Path>) walk::iterator) {
                if (Files.isRegularFile(p)) files.put(flat(dir.relativize(p)), Files.readAllBytes(p));
            }
        }
        return files;
    }

    /**
     * THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). A city on the twelve-nation fixture (written beside the saves and named
     * as the world file for the length of this section) plays through a January, is saved and loaded into another Game: its solved year, mill prices
     * and supply scales, its trade by partner (the month, the year to date, the finished years in the history) and the band each good was struck at
     * are the ones it wrote, the load restored the market and did not solve it again, and the month after runs the same in both. A save of format 47
     * is refused at the floor, and a city with no world file writes none of the new keys.
     */
    static void worldMarketCrossesASave(Path root) throws IOException {
        System.out.println("\n--- the world market and the trade by partner cross a save; a format-47 save is refused (WN3) ---");
        byte[] fixture = WorldDataCheck.resource(WorldData.FIXTURE);
        assertTrue("fixture: the twelve-nation world file is beside the classes", fixture != null);
        if (fixture == null) return;
        Path world = root.resolve("world-fixture.bin");
        Files.write(world, fixture);
        String named = System.getProperty(WorldData.PROPERTY);
        com.google.gson.Gson gson = new com.google.gson.Gson();
        try {
            System.setProperty(WorldData.PROPERTY, world.toString());
            GameFiles files = new GameFiles(root.resolve("wm"), root.resolve("no-legacy"));
            Game city = new Game(files);
            boolean[] unitsMatch = { true };
            int[] drawsBeyondTheTally = { 0 };
            Game.BuildResult[] pastTheYard = { null };
            double[] materialsBoughtInMonthOne = { 0 };
            quietly(() -> {
                city.newGame(Founding.defaults().withWorldSeed(2_026_102_8L));
                city.setCashForTest(Founding.WEALTHY_CASH);
                city.buildStack(template(city, "House"), 120, true);
                city.buildStack(template(city, "Convenience Store"), 2, true);
                city.buildStack(template(city, "Water Treatment Plant"), 1, true);
                // FS17: whether the town "traded with the world" was found on the played town (its imports of what it does not make), and the
                // fourteen months were a count found against the calendar. The trade is caused now: a house order, built on site (not instant),
                // of FOUR yards' worth of material (BuildingManager.BASE_MATERIALS a month is free), so the sites draw what the yard does not
                // hold from the world's market, which the record books by partner from the first month and carries into the year that turns.
                BuildingsTemplate orderedHouse = template(city, "House");
                final int housesPastTheYard = (int) Math.ceil(4.0 * BuildingManager.BASE_MATERIALS / orderedHouse.getConstructionMaterials());
                pastTheYard[0] = city.buildStack(orderedHouse, housesPastTheYard, false);
                // ...and the months are the calendar's: the founding year's remaining months to its turn, then two past it.
                final int monthsPastTheTurn = 2;
                int monthsToTheTurn = 0;
                while (CityCalendar.yearOf(city.getMonth() + monthsToTheTurn) == Nations.FIRST_YEAR) monthsToTheTurn++;
                for (int m = 0; m < monthsToTheTurn + monthsPastTheTurn; m++) {
                    // WN4: from the tenth month the vault holds euros and pounds beside its dollars, on a chosen mix, so the vault's slots (105-141) carry something and the eight have moved against each other under it.
                    if (m == 9) {
                        city.buyForeignCurrency(40_000, "EUR");
                        city.buyForeignCurrency(25_000, "GBP");
                        // GD2: ...and gold, the ninth, bought by name and given a share of the chosen mix, so slots 149-151 carry something too. The euros and the pounds took the cash the town had, so its price is added first.
                        city.setCashForTest(city.getCash() + 15_000);
                        city.buyForeignCurrency(15_000, "XAU");
                        city.getForeignAccounts().setReserveMix(ForeignAccounts.Mix.CHOSEN);
                        city.getForeignAccounts().setChosenShares(new double[] {.4, .25, 0, .2, 0, 0, 0, 0, .15});
                    }
                    city.simulateMonths(1);
                    PartnerTrade seen = city.partnerTradeForTest();
                    if (seen == null) continue;
                    if (m == 0) materialsBoughtInMonthOne[0] = seen.monthImportUnits(Good.MATERIALS);
                    for (Good g : Good.values()) {
                        GoodsMarket gm = city.getMarkets().get(g);
                        double ex = 0, im = 0;
                        for (Trade t : gm.getTrades()) {
                            if (t.isExport()) ex += t.units(); else if (t.isImport()) im += t.units();
                        }
                        unitsMatch[0] &= Math.abs(seen.monthExportUnits(g) - ex) <= 1e-9 * Math.max(1, ex) && Math.abs(seen.monthImportUnits(g) - im) <= 1e-9 * Math.max(1, im);
                        if (seen.monthImportUnits(g) > gm.getImported() + 1e-9 || seen.monthExportUnits(g) > gm.getExported() + 1e-9) drawsBeyondTheTally[0]++;
                    }
                }
            });
            assertTrue("the month's record of trade by good is the month's fills and draws, every month of the fixture and every good, to the unit", unitsMatch[0]);
            assertTrue("...and it holds what GoodsMarket's own tally does not: draws made before the clearing, which the clearing wipes from the tally (" + drawsBeyondTheTally[0]
                    + " month-goods in the fixture) - the band is struck from the record, not the tally", drawsBeyondTheTally[0] > 0);
            WorldMarket market = city.getWorldMarket();
            assertTrue("fixture: with the file named, the city built a market and solved the year it is in (" + CityCalendar.yearOf(city.getMonth()) + ")",
                    market != null && market.solvedYear() == CityCalendar.yearOf(city.getMonth()) && market.solvedYear() > Nations.FIRST_YEAR);
            PartnerTrade record = city.partnerTradeForTest();
            PartnerTrade.Snapshot snap = city.getPartnerTrade();
            assertTrue("fixture: it tallied its trade by partner, and one year turned into the history (" + (record == null ? 0 : record.yearsFinished()) + ")",
                    record != null && snap != null && snap.month() == city.getMonth() && record.yearsFinished() == 1);
            if (market == null || record == null || snap == null) return;
            assertTrue("fixture: the city traded with the world's nations this month or this year (so the round trip has something to carry): " + snap.monthTotal(),
                    snap.monthTotal() > 0 || !snap.yearCells().isEmpty() || !record.history().get(0).cells().isEmpty());
            // UX22 (REV-UX22 2): the month's (good, nation) cells are the record's third saved list, This month's rows on Trade's Partners.
            assertTrue("fixture: the month's cells by good and nation are on file, so the round trip carries them (" + snap.monthCells().size() + ")",
                    !snap.monthCells().isEmpty());
            // FS17: ...and the trade it carries is the one the order caused: the materials bought past the yard, by nation, in the year that turned.
            boolean materialsFromTheWorld = false;
            for (PartnerTrade.Cell cell : record.history().get(0).cells()) materialsFromTheWorld |= cell.good() == Good.MATERIALS && cell.unitsIn() > 0;
            assertTrue("fixture: the house order past the yard was placed (" + pastTheYard[0] + ") and its materials came from the world's nations in the first month ("
                            + materialsBoughtInMonthOne[0] + " units), and the year that turned into the history carries them",
                    pastTheYard[0] == Game.BuildResult.SUCCESS && materialsBoughtInMonthOne[0] > 0 && materialsFromTheWorld);

            assertTrue("saved", quietlyGet(() -> city.saveGame(1, "world")).ok);
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(Files.readString(files.saveFile(1))).getAsJsonObject();
            assertTrue("the save writes the market's year, its prices and scales, and the trade by partner",
                    json.has("worldYear") && json.get("worldYear").getAsInt() == market.solvedYear() && json.has("worldPrices") && json.has("worldScales")
                            && json.has("partnerTrade") && json.get("saveFormat").getAsInt() == GameVersion.SAVE_FORMAT);
            // WN4: the world's moneys ride beside the market (DataSave.worldMoneys), and the D$'s world rides its slots 95-104.
            WorldMoneys moneys = city.getWorldMoneys();
            assertTrue("fixture: the city built the world's moneys with the market, in the city's month", moneys != null && moneys.month() == WorldMoneys.monthIndex(city.getMonth()));
            if (moneys == null) return;
            double[] savedMoneys = moneys.toSaveArray(), savedFx = city.getForeignAccounts().toSaveArray();
            final int savedMonth = moneys.month();
            final double savedCycle = moneys.cycle(), savedRiskOff = moneys.riskOff();
            assertTrue("the save writes the moneys' state (worldMoneys), as many numbers as WorldMoneys.toSaveArray() gives (" + savedMoneys.length + ")",
                    json.has("worldMoneys") && json.getAsJsonArray("worldMoneys").size() == savedMoneys.length);
            // XR4: the eight central banks' policy rates ride beside the moneys (DataSave.policyRates), and the US's is the city's price of money.
            PolicyRates policy = city.getPolicyRates();
            assertTrue("fixture: the city built the policy rates with the moneys, in the city's month", policy != null && policy.month() == savedMonth);
            if (policy == null) return;
            double[] savedPolicy = policy.toSaveArray();
            final double savedWorldRate = city.getDebtManager().worldRate();
            assertTrue("the save writes the policy rates' state (policyRates), as many numbers as PolicyRates.toSaveArray() gives (" + savedPolicy.length + ")",
                    json.has("policyRates") && json.getAsJsonArray("policyRates").size() == savedPolicy.length);
            assertTrue("fixture: the city's price of money is the US's policy rate (" + savedWorldRate + "), not the constant " + DebtManager.WORLD_BASE_RATE,
                    Double.compare(savedWorldRate, policy.usRate()) == 0 && savedWorldRate != DebtManager.WORLD_BASE_RATE);
            assertTrue("...and the foreign accounts' array runs to slot 104, the world's (95-104)", savedFx.length >= 105);
            // WN4, the vault in eight (slots 105-141): euros and pounds beside the dollars, the mix, the chosen shares, the eight's rates and the month's cross move.
            ForeignAccounts savedAccounts = city.getForeignAccounts();
            assertTrue("...and to slot 148, the vault's (105-141), what it earned (142-146, XR4), the hold's support (147, XR5), the peg's anchor (148, WN4b), gold's balance, price and chosen share (149-151, GD2) and the mint's price, rate, following and open event (152-155, GD3): " + savedFx.length + " slots", savedFx.length == new ForeignAccounts().toSaveArray().length && savedFx[148] == savedAccounts.getPegAnchor());
            assertTrue("fixture: the vault holds gold, bought by name, at a price, with a share of the chosen mix, and slots 149-151 are its balance, its price and that share (" + savedFx[149] + " thousand ounces at US$" + savedFx[150] + ", a share of " + savedFx[151] + ")",
                    savedAccounts.getHolding(ForeignAccounts.GOLD) > 0 && savedAccounts.hasRate(ForeignAccounts.GOLD) && savedAccounts.getChosenShares()[ForeignAccounts.GOLD] > 0
                            && savedFx[149] == savedAccounts.getHolding(ForeignAccounts.GOLD) && savedFx[150] == savedAccounts.getMoneyUsd(ForeignAccounts.GOLD)
                            && savedFx[151] == savedAccounts.getChosenShares()[ForeignAccounts.GOLD]);
            // GD3 (slots 152-155): the mint's price, its rate, whether it follows the dollar and the open event, on this city off gold and on a bare currency on gold, following with a date open.
            assertTrue("...a city off gold saves slots 152-155 as the getters say: no mint price, no mint rate, not following, no event",
                    savedFx[152] == savedAccounts.getMintPrice() && savedFx[153] == savedAccounts.getMintRate() && savedFx[154] == (savedAccounts.isMintFollowing() ? 1 : 0)
                            && savedFx[155] == savedAccounts.getGoldEvent().ordinal() && savedFx[152] == 0 && savedFx[154] == 0 && savedFx[155] == 0);
            ForeignAccounts goldLive = GoldStandardCheck.onGold(CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.DEEP, 5_000, 7L, 3);
            goldLive.openGoldEvent(ForeignAccounts.GoldEvent.LEFT_1933);   // an answer needs a date open: follow the dollar, then a later date opens
            goldLive.answerGoldEvent(ForeignAccounts.GoldChoice.FOLLOW);
            for (int m = 0; m < 3; m++) GoldStandardCheck.month(goldLive, GoldStandardCheck.PRICE * (1 + .01 * m), CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE);
            goldLive.openGoldEvent(ForeignAccounts.GoldEvent.WINDOW_1971);
            double[] goldSlots = goldLive.toSaveArray();
            ForeignAccounts goldBack = new ForeignAccounts();
            goldBack.restore(goldSlots);
            assertTrue("a bare currency on Gold, following the dollar with a date open: slots 152-155 are the getters (" + goldSlots[152] + " D$ an ounce struck at " + goldSlots[153] + "), and a restore returns them to the bit",
                    goldLive.isMintFollowing() && goldLive.getGoldEvent() == ForeignAccounts.GoldEvent.WINDOW_1971 && goldLive.getRegime() == ForeignAccounts.Regime.GOLD
                            && goldSlots[152] == goldLive.getMintPrice() && goldSlots[153] == goldLive.getMintRate() && goldSlots[154] == 1 && goldSlots[155] == ForeignAccounts.GoldEvent.WINDOW_1971.ordinal()
                            && goldBack.getMintPrice() == goldLive.getMintPrice() && goldBack.getMintRate() == goldLive.getMintRate() && goldBack.isMintFollowing()
                            && goldBack.getGoldEvent() == ForeignAccounts.GoldEvent.WINDOW_1971 && java.util.Arrays.equals(goldBack.toSaveArray(), goldSlots));
            goldBack.setMoneyBase(goldLive.goldAtMint() / 3);   // the money base is handed every month and not saved
            goldLive.setMoneyBase(goldLive.goldAtMint() / 3);
            boolean sameRates = true;
            for (int m = 0; m < 6; m++) {
                GoldStandardCheck.month(goldLive, GoldStandardCheck.PRICE * (1.03 + .01 * m), CurrencyRegimeCheck.TRADE * 1.1, CurrencyRegimeCheck.TRADE);
                GoldStandardCheck.month(goldBack, GoldStandardCheck.PRICE * (1.03 + .01 * m), CurrencyRegimeCheck.TRADE * 1.1, CurrencyRegimeCheck.TRADE);
                sameRates &= Double.compare(goldLive.getRate(), goldBack.getRate()) == 0 && Double.compare(goldLive.getMintPrice(), goldBack.getMintPrice()) == 0;
            }
            assertTrue("...and its next six reprices (the rate and the mint price, gold moving, following the dollar) are the live currency's to the bit", sameRates);
            // FB14 (GD3's review, item 5): an array as GD2 wrote it, 152 slots (to gold's chosen share, 151), read as a load reads it, into accounts just reset.
            final int gdTwoSlots = 152;
            ForeignAccounts fromGdTwo = new ForeignAccounts();
            fromGdTwo.restore(java.util.Arrays.copyOf(savedFx, gdTwoSlots));
            assertTrue("a GD2-length array (152 slots) restores GD3's defaults: no mint price, no mint rate, not following, no event; no Canada episode and no gold's last break (156-158)",
                    fromGdTwo.getMintPrice() == 0 && fromGdTwo.getMintRate() == 0 && !fromGdTwo.isMintFollowing() && fromGdTwo.getGoldEvent() == ForeignAccounts.GoldEvent.NONE
                            && !fromGdTwo.isCanadaGold() && !fromGdTwo.lastBreakWasGold());
            assertTrue("...and its gold as GD2 saved it: the balance and the price (slots 149-150)",
                    fromGdTwo.getHolding(ForeignAccounts.GOLD) == savedAccounts.getHolding(ForeignAccounts.GOLD) && fromGdTwo.getMoneyUsd(ForeignAccounts.GOLD) == savedAccounts.getMoneyUsd(ForeignAccounts.GOLD));
            double[] gdTwoAgain = fromGdTwo.toSaveArray();
            assertTrue("...and saved again it is a full array (" + gdTwoAgain.length + " slots), the mint's four and FB14's zero",
                    gdTwoAgain.length == ForeignAccounts.SAVE_SLOTS && gdTwoAgain[152] == 0 && gdTwoAgain[153] == 0 && gdTwoAgain[154] == 0 && gdTwoAgain[155] == 0
                            && gdTwoAgain[ForeignAccounts.LAST_BREAK_GOLD_SLOT] == 0);
            // FB14 (GD3's review, item 4), slot 158: whether the last break was the gold's, so the screens say "came off gold" and not "the peg broke".
            ForeignAccounts goldBreaks = GoldStandardCheck.onGold(.8 * CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE, 40_000, 1e-3, 0, 1.0);
            GoldStandardCheck.month(goldBreaks, GoldStandardCheck.PRICE, .8 * CurrencyRegimeCheck.TRADE, CurrencyRegimeCheck.TRADE);
            double[] brokeSlots = goldBreaks.toSaveArray();
            ForeignAccounts brokeBack = new ForeignAccounts();
            brokeBack.restore(brokeSlots);
            assertTrue("a currency whose gold broke (" + goldBreaks.getLastBreakCause() + ", now " + goldBreaks.getRegime() + ") saves it in slot 158, and a restore returns it",
                    goldBreaks.brokeThisMonth() && goldBreaks.lastBreakWasGold() && brokeSlots[ForeignAccounts.LAST_BREAK_GOLD_SLOT] == 1 && brokeBack.lastBreakWasGold());
            ForeignAccounts brokeOld = new ForeignAccounts();
            brokeOld.restore(java.util.Arrays.copyOf(brokeSlots, ForeignAccounts.LAST_BREAK_GOLD_SLOT));
            assertTrue("...an array from before FB14 (158 slots) reads the last break a peg's, as every break was worded before", !brokeOld.lastBreakWasGold());
            assertTrue("...and the city's own, which never broke off gold, saves 0", savedFx[ForeignAccounts.LAST_BREAK_GOLD_SLOT] == 0 && !savedAccounts.lastBreakWasGold());
            // FB14 (GD3's review, item 6): the bank's two figures for the gold's sales, at the end of its array as FB14 left it: what is due back at the next month's
            // top, and what was retired for gold since the founding (vaultInNewMoney() is the dollars bought less it). CBK1 (2026-11-26) appends its statements'
            // block after them, so they are read where FB14 put them, the two slots before CentralBankStatementCheck.BEFORE_CBK1, and not at the array's end.
            CentralBank bank = new CentralBank();
            bank.goldPaidOut(7.25);
            double[] bankSaved = bank.toSaveArray();
            final int dueSlot = CentralBankStatementCheck.BEFORE_CBK1 - 2, retiredSlot = CentralBankStatementCheck.BEFORE_CBK1 - 1;
            assertTrue("the central bank's array, as FB14 left it, ends with the gold's two figures (CBK1's statements follow): due back at the next top (" + bankSaved[dueSlot] + ") and retired for gold since founding (" + bankSaved[retiredSlot] + ")",
                    bankSaved[dueSlot] == bank.getGoldRedeemDue() && bankSaved[dueSlot] == 7.25 && bankSaved[retiredSlot] == bank.getGoldRedeemedLifetime());
            bankSaved[retiredSlot] = 41.5;
            CentralBank bankBack = new CentralBank();
            bankBack.restore(bankSaved);
            assertTrue("...a restore returns both to the bit, and what it saves is what it read",
                    bankBack.getGoldRedeemDue() == 7.25 && bankBack.getGoldRedeemedLifetime() == 41.5 && java.util.Arrays.equals(bankBack.toSaveArray(), bankSaved));
            CentralBank bankOld = new CentralBank();
            bankOld.restore(java.util.Arrays.copyOf(bankSaved, dueSlot));
            assertTrue("...and an array from before FB14, two slots shorter, reads nothing due and nothing retired for gold",
                    bankOld.getGoldRedeemDue() == 0 && bankOld.getGoldRedeemedLifetime() == 0 && bankOld.vaultInNewMoney() == bankOld.getDollarsBoughtLifetime());
            assertTrue("fixture: the vault holds euros and pounds beside its dollars on a chosen mix, the eight have moved against each other under it, and the dollars are slot 22",
                    savedAccounts.getHolding(1) > 0 && savedAccounts.getHolding(3) > 0 && savedAccounts.getHolding(0) > 0 && savedAccounts.getReserveMix() == ForeignAccounts.Mix.CHOSEN
                            && savedAccounts.getLastVaultCrossUsd() != 0 && savedFx[22] == savedAccounts.getReservesUsd() && savedFx[105 + 1] == savedAccounts.getHolding(1)
                            && savedFx[113 + 1] > 0 && savedFx[121] == ForeignAccounts.Mix.CHOSEN.ordinal() && savedFx[138] == savedAccounts.getLastVaultCrossUsd());
            assertTrue("fixture: the vault earned this month and since founding, each money's rate on its own balance (slots 142-146: the month's US$ " + savedFx[142] + ", the lifetime " + savedFx[143] + ")",
                    savedAccounts.getVaultInterestUsd() > 0 && savedFx[142] == savedAccounts.getVaultInterestUsd() && savedFx[143] == savedAccounts.getVaultInterestUsdLifetime()
                            && savedFx[143] >= savedFx[142] && savedFx[144] == savedAccounts.getVaultInterestDriver() && savedFx[145] == savedAccounts.getVaultInterestDriverUsd()
                            && savedAccounts.getVaultYield() > 0);
            com.google.gson.JsonObject hist = com.google.gson.JsonParser.parseString(Files.readString(files.historyFile(1))).getAsJsonObject();
            assertTrue("...and the history writes each finished year's table by partner and good (1)",
                    hist.has("tradeByPartner") && hist.getAsJsonArray("tradeByPartner").size() == 1
                            && hist.getAsJsonArray("tradeByPartner").get(0).getAsJsonObject().get("year").getAsInt() == Nations.FIRST_YEAR);
            com.google.gson.JsonObject historyMoney = hist.has("worldMoney") ? hist.getAsJsonObject("worldMoney") : new com.google.gson.JsonObject();
            boolean policySeries = true;
            for (String code : WorldMoneys.EIGHT) {
                policySeries &= historyMoney.has(HistorySave.policyRateKey(code)) && historyMoney.getAsJsonArray(HistorySave.policyRateKey(code)).size() == historyMoney.getAsJsonArray(HistorySave.worldRateKey("EUR")).size();
            }
            assertTrue("...and the history writes the eight policy rates (policyUSD ... policyCHF) a month each, as many points as the euro's series", policySeries);

            Game loaded = new Game(files);
            quietly(() -> loaded.loadGameSave(1));
            WorldMarket back = loaded.getWorldMarket();
            PartnerTrade backRecord = loaded.partnerTradeForTest();
            assertTrue("a load builds the market and restores its year", loaded.getLoadFailure() == null && back != null && backRecord != null
                    && back.solvedYear() == market.solvedYear() && loaded.getMonth() == city.getMonth());
            if (back == null || backRecord == null) return;
            assertTrue("...its mill prices and supply scales bit for bit", java.util.Arrays.equals(back.savedPrices(), market.savedPrices())
                    && java.util.Arrays.equals(back.savedScales(), market.savedScales()) && market.savedPrices().length > 0);
            int sweeps = 0, solvedSweeps = 0;
            for (Good g : Good.values()) {
                sweeps += back.passes(g);
                solvedSweeps += market.passes(g);
            }
            assertTrue("...restored and not solved again: no sweeps in the loaded market (" + sweeps + "), the saving city's solve had " + solvedSweeps,
                    sweeps == 0 && solvedSweeps > 0);
            WorldMoneys backMoneys = loaded.getWorldMoneys();
            assertTrue("a load restores the world's moneys in the month they were saved in, the very same state to the bit",
                    backMoneys != null && backMoneys.month() == savedMonth && java.util.Arrays.equals(backMoneys.toSaveArray(), savedMoneys));
            assertTrue("...and the D$ with its world as it was: every slot of the foreign accounts, 95-104 among them, to the bit",
                    java.util.Arrays.equals(loaded.getForeignAccounts().toSaveArray(), savedFx));
            PolicyRates backPolicy = loaded.getPolicyRates();
            assertTrue("a load restores the policy rates in the month they were saved in, to the bit, and hands the city the US's rate as it was",
                    backPolicy != null && backPolicy.month() == savedMonth && java.util.Arrays.equals(backPolicy.toSaveArray(), savedPolicy)
                            && Double.compare(loaded.getDebtManager().worldRate(), savedWorldRate) == 0);
            assertTrue("...and the history's policy series as they were",
                    java.util.Arrays.equals(loaded.getHistorySave().aligned(HistorySave.policyRateKey("USD")), city.getHistorySave().aligned(HistorySave.policyRateKey("USD"))));
            ForeignAccounts backAccounts = loaded.getForeignAccounts();
            boolean vaultBack = backAccounts.getReserveMix() == savedAccounts.getReserveMix() && Double.compare(backAccounts.getReservesUsd(), savedAccounts.getReservesUsd()) == 0
                    && Double.compare(backAccounts.getLastVaultCrossUsd(), savedAccounts.getLastVaultCrossUsd()) == 0
                    && java.util.Arrays.equals(backAccounts.getChosenShares(), savedAccounts.getChosenShares())
                    && java.util.Arrays.equals(backAccounts.getTradeShares(), savedAccounts.getTradeShares())
                    && java.util.Objects.equals(backAccounts.getLastVaultCrossDriver(), savedAccounts.getLastVaultCrossDriver())
                    && Double.compare(backAccounts.getVaultInterestUsd(), savedAccounts.getVaultInterestUsd()) == 0
                    && Double.compare(backAccounts.getVaultInterestUsdLifetime(), savedAccounts.getVaultInterestUsdLifetime()) == 0
                    && backAccounts.getVaultInterestDriver() == savedAccounts.getVaultInterestDriver()
                    && Double.compare(backAccounts.getVaultInterestDriverUsd(), savedAccounts.getVaultInterestDriverUsd()) == 0
                    && Double.compare(backAccounts.getVaultYield(), savedAccounts.getVaultYield()) == 0;
            for (int k = 0; k < ForeignAccounts.MONEYS; k++) {
                vaultBack &= Double.compare(backAccounts.getHolding(k), savedAccounts.getHolding(k)) == 0 && backAccounts.hasRate(k) == savedAccounts.hasRate(k)
                        && Double.compare(backAccounts.getMoneyUsd(k), savedAccounts.getMoneyUsd(k)) == 0;
            }
            assertTrue("...and the vault in eight as it was: the eight balances and their rates, gold's balance and price, the mix, the chosen and the trade shares, the month's cross move and its driver, and what it earned (the month's, the lifetime, the driver, the yield)", vaultBack);
            assertEquals("...the trade by partner, the month and the year to date, as it was", gson.toJson(backRecord.toState()), gson.toJson(record.toState()));
            assertEquals("...the finished years in the history", gson.toJson(backRecord.history()), gson.toJson(record.history()));
            PartnerTrade.Snapshot backSnap = loaded.getPartnerTrade();
            assertTrue("...so the map's feed is last month's trade at once: its month, its lanes, its month's cells and its year to date",
                    backSnap != null && backSnap.month() == snap.month() && java.util.Arrays.equals(backSnap.exportsByNation(), snap.exportsByNation())
                            && java.util.Arrays.equals(backSnap.importsByNation(), snap.importsByNation()) && backSnap.yearCells().equals(snap.yearCells())
                            && backSnap.monthCells().equals(snap.monthCells())
                            && Double.compare(backSnap.standInLat(), snap.standInLat()) == 0 && Double.compare(backSnap.standInLon(), snap.standInLon()) == 0
                            && java.util.Objects.equals(backSnap.nameOf(1), snap.nameOf(1)));
            boolean sameBand = true;
            int struck = 0;
            for (Good g : Good.values()) {
                GoodsMarket a = city.getMarkets().get(g), b = loaded.getMarkets().get(g);
                sameBand &= Double.compare(a.importPrice(), b.importPrice()) == 0 && Double.compare(a.exportPrice(), b.exportPrice()) == 0
                        && Double.compare(a.getWorldImportSet(), b.getWorldImportSet()) == 0 && Double.compare(a.getWorldExportSet(), b.getWorldExportSet()) == 0;
                if (a.hasWorldPrices()) struck++;
            }
            assertTrue("...and every good's market stands at the band it was struck at (" + struck + " goods on the world's prices)", sameBand && struck > 0);

            String logLive = printedMonths(city, 1), logLoaded = printedMonths(loaded, 1);
            assertTrue("a loaded city whose saved year is this year solves nothing: the live city's month and the loaded one's print no solve",
                    !logLive.contains("The world market solved") && !logLoaded.contains("The world market solved"));
            assertTrue("the month after runs the same in both: the moneys, the D$'s rate and its world's line to the bit",
                    java.util.Arrays.equals(loaded.getWorldMoneys().toSaveArray(), city.getWorldMoneys().toSaveArray())
                            && Double.compare(loaded.getForeignAccounts().getRate(), city.getForeignAccounts().getRate()) == 0
                            && Double.compare(loaded.getForeignAccounts().getMoveWorld(), city.getForeignAccounts().getMoveWorld()) == 0
                            && loaded.getWorldMoneys().month() == WorldMoneys.monthIndex(loaded.getMonth()));
            assertTrue("...and the policy rates and the city's price of money to the bit (the US's rate " + loaded.getDebtManager().worldRate() + ")",
                    java.util.Arrays.equals(loaded.getPolicyRates().toSaveArray(), city.getPolicyRates().toSaveArray())
                            && Double.compare(loaded.getDebtManager().worldRate(), city.getDebtManager().worldRate()) == 0
                            && loaded.getPolicyRates().month() == WorldMoneys.monthIndex(loaded.getMonth()));
            assertTrue("the month after runs the same in both: the cash to the cent and the trade by partner",
                    Math.abs(city.getCash() - loaded.getCash()) < 1e-6 && java.util.Arrays.equals(city.getPartnerTrade().exportsByNation(), loaded.getPartnerTrade().exportsByNation())
                            && java.util.Arrays.equals(city.getPartnerTrade().importsByNation(), loaded.getPartnerTrade().importsByNation())
                            && java.util.Arrays.equals(city.getWorldMarket().savedPrices(), loaded.getWorldMarket().savedPrices()));

            // A save of format 47 (the build before): refused at the floor, nothing of it applied.
            com.google.gson.JsonObject older = json.deepCopy();
            older.addProperty("saveFormat", 47);
            Files.writeString(files.saveFile(2), gson.toJson(older));
            Files.copy(files.historyFile(1), files.historyFile(2), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            byte[] olderBytes = Files.readAllBytes(files.saveFile(2));
            Game refused = new Game(files);
            quietly(() -> refused.loadGameSave(2));
            assertTrue("a save of format 47 is no longer readable: the floor is past it (WN3: it has no solved world and no trade by partner)",
                    GameVersion.isNoLongerReadable(47) && !GameVersion.isNoLongerReadable(GameVersion.SAVE_FORMAT) && files.readHeader(2).isNoLongerReadable()
                            && refusedAtTheFloor(files, 2, refused, olderBytes));

            // A save with no moneys (an older one): they start from the first January (Nations.FIRST_YEAR) and are caught up to the city's month, with no terms of trade.
            // The cycle and the risk-off are pure functions of the seed and the month, so they are the saved ones'.
            com.google.gson.JsonObject noMoneys = json.deepCopy();
            noMoneys.remove("worldMoneys");
            Files.writeString(files.saveFile(3), gson.toJson(noMoneys));
            Files.copy(files.historyFile(1), files.historyFile(3), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Game caught = new Game(files);
            quietly(() -> caught.loadGameSave(3));
            WorldMoneys cm = caught.getWorldMoneys();
            assertTrue("a save with no world moneys loads, and they are caught up from the first January to the saved month (" + (cm == null ? "none" : cm.month()) + ")",
                    caught.getLoadFailure() == null && cm != null && cm.month() == savedMonth);
            assertTrue("...with the very cycle and risk-off the saved city had: they are a function of the seed and the month",
                    cm != null && Double.compare(cm.cycle(), savedCycle) == 0 && Double.compare(cm.riskOff(), savedRiskOff) == 0);
            // A save with no policy rates (an older one): the load rebuilds them by stepping from the first January to the saved month, which is the saved state to the bit.
            com.google.gson.JsonObject noPolicy = json.deepCopy();
            noPolicy.remove("policyRates");
            Files.writeString(files.saveFile(4), gson.toJson(noPolicy));
            Files.copy(files.historyFile(1), files.historyFile(4), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Game rebuilt = new Game(files);
            quietly(() -> rebuilt.loadGameSave(4));
            assertTrue("a save with no policy rates loads, and they are rebuilt from the first January to the saved month: the very state the saved city had, to the bit (a function of the moneys' path), and the US's rate handed",
                    rebuilt.getLoadFailure() == null && rebuilt.getPolicyRates() != null && rebuilt.getPolicyRates().month() == savedMonth
                            && java.util.Arrays.equals(rebuilt.getPolicyRates().toSaveArray(), savedPolicy)
                            && Double.compare(rebuilt.getDebtManager().worldRate(), savedWorldRate) == 0);

            // No world file: none of the new keys, and the markets on the goods' literals.
            System.clearProperty(WorldData.PROPERTY);
            GameFiles bare = new GameFiles(root.resolve("wm-none"), root.resolve("no-legacy"));
            Game plain = new Game(bare);
            quietly(() -> {
                plain.newGame(Founding.defaults().withWorldSeed(2_026_102_8L));
                plain.setCashForTest(Founding.WEALTHY_CASH);
                plain.buildStack(template(plain, "House"), 120, true);
                plain.simulateMonths(3);
            });
            assertTrue("fixture: with no world file the city has no market and no partner record", plain.getWorldMarket() == null && plain.getPartnerTrade() == null
                    && plain.getTradeFeed() == TradeLanes.Feed.NONE);
            assertTrue("...no moneys either, and its D$ has no world (WN4)", plain.getWorldMoneys() == null && plain.getForeignAccounts().getMoveWorld() == 0
                    && plain.getForeignAccounts().getWorldLevel() == 0);
            assertTrue("saved", quietlyGet(() -> plain.saveGame(1, "plain")).ok);
            String plainText = Files.readString(bare.saveFile(1));
            assertTrue("...and its save writes none of the new keys, in the markets or beside them",
                    !plainText.contains("worldYear") && !plainText.contains("worldPrices") && !plainText.contains("worldScales")
                            && !plainText.contains("partnerTrade") && !plainText.contains("worldImport") && !plainText.contains("worldExport")
                            && !plainText.contains("worldMoneys") && !plainText.contains("policyRates"));
            assertTrue("...no policy rates, and its price of money is the constant (XR4)",
                    plain.getPolicyRates() == null && plain.getDebtManager().worldRate() == DebtManager.WORLD_BASE_RATE);
            boolean literal = true;
            for (Good g : Good.values()) literal &= !plain.getMarkets().get(g).hasWorldPrices();
            assertTrue("...every market on the goods' literals", literal);
        } finally {
            if (named == null) System.clearProperty(WorldData.PROPERTY); else System.setProperty(WorldData.PROPERTY, named);
        }
    }

    /** The narration of some months of a city, as text. */
    static String printedMonths(Game city, int months) {
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(bytes, true, java.nio.charset.StandardCharsets.UTF_8));
        try { city.simulateMonths(months); } finally { System.setOut(REAL_OUT); }
        return bytes.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    /** Temp directory only - nothing here ever points at a real save folder. */
    static void cleanUp(Path root) {
        try (var walk = Files.walk(root)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ignored) { }
            });
        } catch (IOException ignored) { }
    }

    /** HA1: current-format land is repaired, or refused before a live city is rebuilt. */
    static void landLoadFallbacks() throws Exception {
        System.out.println("--- current-format land repair and refusal ---");
        GameFiles files = GameFiles.scratch("ha1-current-land");
        Game live = new Game(files);
        java.io.PrintStream console = System.out;
        try (java.io.PrintStream silence = new java.io.PrintStream(java.io.OutputStream.nullOutputStream())) {
            System.setOut(silence);
            try { live.run(); live.saveGame(1, "current land"); }
            finally { System.setOut(console); }
            String valid = Files.readString(files.saveFile(1));
            com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(valid).getAsJsonObject();
            double wanted = live.getLandManager().getOwnedSqFt() + LandManager.sqFt(13 * World.KM2_PER_PLOT);
            json.addProperty("landOwned", wanted);
            Files.writeString(files.saveFile(1), json.toString());
            Game repaired = new Game(files);
            System.setOut(silence);
            try { repaired.loadGameSave(1); } finally { System.setOut(console); }
            assertTrue("a current-format save's changed land figure loads and redraws its actual ground",
                    repaired.getLoadFailure() == null && repaired.getLandManager().getOwnedSqFt() == wanted
                            && LandDrawing.sameGround(wanted, repaired.getLandManager().getLandDrySqFt()));

            live.setCashForTest(live.getCash() + 12345);
            for (boolean absent : new boolean[]{true, false}) {
                json = com.google.gson.JsonParser.parseString(valid).getAsJsonObject();
                if (absent) json.remove("landCentre");
                else {
                    com.google.gson.JsonArray bad = new com.google.gson.JsonArray(); bad.add(1);
                    json.add("landCentre", bad);
                }
                Files.writeString(files.saveFile(1), json.toString());
                byte[] fileBefore = Files.readAllBytes(files.saveFile(1));
                for (boolean rebuild : new boolean[]{true, false}) {
                    double[] before = LoadConservation.snapshot(live);
                    int month = live.getMonth();
                    System.setOut(silence);
                    try { if (rebuild) live.loadGameSave(1); else live.loadGame(1); }
                    finally { System.setOut(console); }
                    assertTrue((absent ? "missing" : "wrong-width") + " current land centre is refused before "
                                    + (rebuild ? "rebuild" : "direct load") + ", leaving the played city whole",
                            live.getLoadFailure() != null && live.getLoadFailure().contains("land centre")
                                    && live.getMonth() == month && java.util.Arrays.equals(before, LoadConservation.snapshot(live)));
                    assertTrue("...and the refused save is untouched", java.util.Arrays.equals(fileBefore, Files.readAllBytes(files.saveFile(1))));
                }
            }
        }
    }

    /**
     * Nothing is created and nothing is destroyed.
     *
     * ==================== WHY THIS FILE EXISTS ====================
     *
     * A deliberate audit in September 2026 turned up three bugs that all twenty-two
     * existing harnesses and four thousand months of `LongPlaytest` had missed:
     *
     *   1. Loading a save into a running game DOUBLED every building. loadGameSave()
     *      called only initialize(), which is guarded and therefore a no-op once a
     *      game is running, and the reset inside loadGame() was commented out.
     *      Measured: house capacity 2,720 -> 2,720 -> 5,340.
     *
     *   2. The food warehouse never drained. updateFinalIndustrialHandler()
     *      subtracted two fields that only a dead method ever wrote, so stock sat at
     *      capacity while the mills booked revenue on it every month and the shops
     *      added inventory the mills never lost.
     *
     *   3. 73% of the city's electricity was billed to nobody. The utility collected
     *      on every building's draw; only four sector categories were ever charged.
     *
     * Every one of them is the same KIND of bug and none of them is a broken
     * mechanism. The existing harnesses assert a great deal about mechanisms - that
     * a bond amortises, that a streak survives a save, that households fit their
     * homes - and almost nothing about whether the books balance. A mechanism can be
     * perfectly correct while quietly manufacturing food.
     *
     * So this asserts conservation laws and nothing else. They are cheap, they
     * are unglamorous, and they are the only thing that would have caught any of
     * the three: one per commodity, one per money flow, plus the one that says a
     * city is the same city after you load it.
     *
     * SINCE GT1 (2026-11-02) THE FOOD, ELECTRICITY AND WATER LAWS ARE ASSERTED ON
     * EVERY MONTH OF LongPlaytest (`LongPlaytest.conservation`, which `audit`
     * calls after each month `run` plays) instead of a 156-month city of this
     * file's own, founded and played only to read them (Jerus: a claim that must
     * hold in every city every month belongs on the playtest's months). Their
     * premises - bread sold, the stock moving, unbilled draw - are findings of the
     * playtest's report too, since a law a broken system also passes is not a
     * test. This file keeps the load law and the rest, below.
     *
     * THE BLIND QUADRANT. Bug 1 was invisible BY CONSTRUCTION: every other harness
     * builds a fresh Game per case, so the same Game object is never loaded into
     * twice. Section 4 deliberately reuses one. Any future bug that only appears
     * when state survives across a load or a new game lives in that quadrant too.
     *
     * ==============================================================
     */
    static final class LoadConservation {

        static int fails = 0;
        static PrintStream out;
        static PrintStream quiet = new PrintStream(new OutputStream() {
            @Override public void write(int b) { }
            @Override public void write(byte[] b, int off, int len) { }
        });

        static void check(String label, double actual, double expected, double tol) {
            boolean ok = Math.abs(actual - expected) <= tol;
            if (!ok) fails++;
            System.out.printf("%-56s %14.4f  expected %14.4f  %s%n",
                    label, actual, expected, ok ? "OK" : "FAIL");
        }

        static void assertTrue(String label, boolean ok) {
            if (!ok) fails++;
            System.out.printf("%-56s %s%n", label, ok ? "OK" : "FAIL");
        }

        /** A city with something of everything in it, so every law has something to test. */
        static Game city(Path root, String name, int months) throws Exception {
            GameFiles files = new GameFiles(root.resolve(name), root.resolve("no-legacy"));
            Game g = new Game(files);
            System.setOut(quiet);
            try {
                g.run();
                BuildingManager b = g.getBuildingManager();
                b.addStack(b.getTemplateByName("House"), 300, true);
                b.addStack(b.getTemplateByName("Convenience Store"), 12, true);
                b.addStack(b.getTemplateByName("Bakery"), 3, true);
                b.addStack(b.getTemplateByName("Construction Depot"), 3, true);
                b.addStack(b.getTemplateByName("Coal Power Plant"), 2, true);
                b.addStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
                /*
                 * THE FIXTURE HAS TO KEEP THE PLANTS IT IS MEASURING. Three food
                 * plants for twelve hundred people is a sector losing money on
                 * every unit, and since 2026-09-10 a sector that does so sells its
                 * capacity: at a buildable plant size the spare-capacity rule
                 * thins three plants to one, and the distress rule takes the last
                 * one two years later - so a 36-month conservation law measured
                 * at month 120 read "made 0, sold 0" against a warehouse that no
                 * longer existed. Twentieth sighting. The city protects the
                 * sector, as a player can from the Policy tab, so the loss the
                 * fixture's own shape creates is covered rather than acted on and
                 * the law is measured against a warehouse that is still there.
                 */
                g.setAutoSubsidised(Sectors.INDUSTRY, true);
                /*
                 * AND THE TREASURY THAT PAYS FOR ALL OF IT, SAID OUT LOUD (0.7.10).
                 * The subsidy above, two coal plants' unbilled draw and a hundred
                 * and fifty-six months of a city's running costs come out of the
                 * treasury, and this fixture was written against the D$2.5B every
                 * city opened with until 0.7.10. On the D$100M a city founds with
                 * now it ran dry, simulateMonths() stopped running months, and the
                 * food law was measured on a warehouse nothing moved through. The
                 * fixture is given the treasury it always spent - the Wealthy
                 * preset's - explicitly.
                 */
                g.setCashForTest(Founding.WEALTHY_CASH);
                g.simulateMonths(months);
            } finally { System.setOut(out); }
            return g;
        }

        static void run(String[] args) throws Exception {

            out = System.out;
            Path root = TempDirs.create("conservation");

            /* ============ 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT ============ */
            System.out.println("\n--- loading: the blind quadrant ---");

            /*
             * THE ONE NO OTHER HARNESS CAN SEE. Every other file builds a fresh Game
             * per case, so a Game object is never loaded into twice - and the bug
             * this catches only exists on the second load. Reusing one object here
             * is the entire point of the section, not a shortcut.
             */
            Game source = city(root, "saved", 60);
            System.setOut(quiet);
            try { source.saveGame(1, "conservation"); } finally { System.setOut(out); }

            GameFiles files = new GameFiles(root.resolve("saved"), root.resolve("no-legacy"));
            Game reused = new Game(files);

            System.setOut(quiet);
            try { reused.loadGameSave(1); } finally { System.setOut(out); }
            double[] first = snapshot(reused);

            System.setOut(quiet);
            try {
                reused.loadGameSave(1);
                reused.loadGameSave(1);
            } finally { System.setOut(out); }
            double[] third = snapshot(reused);

            String[] names = {"house capacity", "total jobs", "population", "cash",
                              "land allocated", "monthly GDP", "city debt"};
            System.out.printf("   after 1 load: %,.0f house capacity;  after 3: %,.0f%n",
                    first[0], third[0]);
            for (int i = 0; i < names.length; i++) {
                check("Reload: " + names[i] + " survives three loads unchanged",
                        third[i], first[i], .0001);
            }

            // And it agrees with the city it came from, not merely with itself.
            double[] original = snapshot(source);
            check("...and matches the city that was saved", first[0], original[0], .0001);

            /*
             * NEW GAME AFTER A PLAYED GAME, the other half of the quadrant. Same
             * object, and it must come back to a founding city rather than
             * inheriting one - buildWorld() exists for exactly this and is asserted
             * here rather than assumed.
             */
            /*
             * Compared against a GENUINELY FRESH Game rather than against zero. A new
             * city is not empty - it is founded with a starter block of housing - so
             * asserting zero tests the founding grant, not the reset. The property
             * buildWorld() actually promises is that a new game on a used object is
             * indistinguishable from one in a fresh process, and that is what this
             * says.
             */
            Game virgin = new Game(new GameFiles(root.resolve("virgin"), root.resolve("no-legacy")));
            System.setOut(quiet);
            try {
                virgin.run();
                reused.newGame();
            } finally { System.setOut(out); }

            double[] afterNew = snapshot(reused);
            double[] neverUsed = snapshot(virgin);
            for (int i = 0; i < names.length; i++) {
                check("New game: " + names[i] + ": a new game on a used object matches a fresh one",
                        afterNew[i], neverUsed[i], .0001);
            }
            check("...and it is back at month one", reused.getMonth(), 1, 0);

            /* ============ 5. WHAT A RELOAD MUST NOT FORGET ============ */
            System.out.println("\n--- history a reload cannot rebuild ---");

            /*
             * Four setters and five fields were found in the same audit, all the
             * same shape: something the monthly path maintains that the load path
             * never touched. None is a wrong calculation; each is a missing call or
             * a missing field, and every one of them is invisible until you compare
             * a played city against a reloaded one.
             *
             * The sharpest was MINING'S PAYROLL. updateMiningWages() had exactly one
             * call site, on the month loop, and startOfMonthUpdate() writes the
             * mine's statement BEFORE simulateMonth() would have filled the wage
             * array in - so the first month after any reload the mine booked full
             * revenue against a payroll of zero and the city taxed the profit.
             */
            Game mined = city(root, "mined", 40);
            System.setOut(quiet);
            try {
                BuildingManager b = mined.getBuildingManager();
                // ...over ore. A mine over a worked-out deposit is spare plant and
                // is sold within the year since 2026-09-11 (sectors.Mining), and
                // a sold mine has no payroll to survive a load. The fixture wants
                // a WORKING mine, so it gets a deposit to work.
                mined.getLandManager().restoreIron(3, 50_000_000);
                b.addStack(b.getTemplate(Mining.IRON_MINE), 3, true);
                mined.simulateMonths(30);
                mined.saveGame(1, "mined");
            } finally { System.setOut(out); }

            GameFiles minedFiles = new GameFiles(root.resolve("mined"), root.resolve("no-legacy"));
            Game minedBack = new Game(minedFiles);
            System.setOut(quiet);
            try { minedBack.loadGameSave(1); } finally { System.setOut(out); }

            double livePayroll = mined.getSectors().mining().getPayroll();
            double backPayroll = minedBack.getSectors().mining().getPayroll();
            System.out.printf("   mining payroll: live $%.4f, reloaded $%.4f%n",
                    livePayroll, backPayroll);
            assertTrue("the mine has a payroll at all after a load", backPayroll > 0);
            check("...and it is the payroll it was working", backPayroll, livePayroll, .0001);

            // The utility's net income, the residents' statement and the whole
            // government block were all set on the monthly path only.
            assertTrue("utility income survives a load",
                    minedBack.getEconomyManager().getUtilityIncome() != 0);
            assertTrue("the residents' statement is not blank after a load",
                    minedBack.getHouseholds().getWages() > 0);
            assertTrue("...and the government's revenue block is not either",
                    minedBack.getEconomyManager().getNationalAccounts().getTotalRevenue() > 0);

            /*
             * And the running total the residents' books carry must NOT gain a month
             * from being rebuilt - the reason the load path calls refresh() rather
             * than update().
             */
            check("...and rebuilding it does not book the month twice",
                    minedBack.getHouseholds().getCumulativeSaving(),
                    mined.getHouseholds().getCumulativeSaving(), .01);

            /* ---- the private sector's memory ---- */
            BusinessInvestment liveBi = mined.getBusinessInvestment();
            BusinessInvestment backBi = minedBack.getBusinessInvestment();

            check("the population trend survives, so forecasts are not flat",
                    backBi.getPopulationGrowth(), liveBi.getPopulationGrowth(), .0001);

            boolean streaksMatch = true;
            for (java.util.Map.Entry<String, Integer> e : liveBi.getLossMonthsState().entrySet()) {
                if (!e.getValue().equals(backBi.getLossMonths(e.getKey()))) streaksMatch = false;
            }
            System.out.printf("   loss streaks carried: %s%n", liveBi.getLossMonthsState());
            assertTrue("every sector's losing streak survives a load", streaksMatch);

            boolean operatingMatch = true;
            for (java.util.Map.Entry<String, Integer> e : liveBi.getOperatingLossMonthsState().entrySet()) {
                if (!e.getValue().equals(backBi.getOperatingLossMonths(e.getKey()))) operatingMatch = false;
            }
            System.out.printf("   operating-loss streaks carried: %s%n", liveBi.getOperatingLossMonthsState());
            assertTrue("every sector's operating-loss streak (AQ1, the one the bleed reads) survives a load", operatingMatch);

            cleanUp(root);

            System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");

        }

        /** The figures a load must not move. */
        static double[] snapshot(Game g) {
            return new double[]{
                g.getBuildingManager().getTotalHouseCapacity(),
                g.getPopulationManager().getTotalJobs(),
                g.getPopulationManager().getPopulation(),
                Math.round(g.getCash() * 10000) / 10000.0,
                g.getLandManager().getAllocatedSqFt(),
                Math.round(g.getEconomyManager().getMonthGdp() * 10000) / 10000.0,
                Math.round(g.getDebtManager().getTotalMarketValue() * 10000) / 10000.0
            };
        }

        static void cleanUp(Path root) {
            try (var walk = Files.walk(root)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (java.io.IOException ignored) { }
                });
            } catch (java.io.IOException ignored) { }
        }
    }
}
