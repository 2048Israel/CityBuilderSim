package ham.citybuildersim;

import ham.citybuildersim.ui.Danger;
import ham.citybuildersim.ui.FinancesBench;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.LeastWindow;
import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.MoneyBench;
import ham.citybuildersim.ui.MoneyBench.Dial;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Labeled;

/**
 * The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other,
 * and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDials, ui/Danger, ui/TradePanel).
 *
 * WHY (UX12, 2026-12-01). Study UX1's audit 4 (docs/studies/ux1): sixteen Bank pages with one alert on each, nine central bank tabs
 * holding about two pages, its dials on three pages drawn three ways, an equity of minus 214% in grey and a profit in green beside a
 * return of minus 405%. The pages were 1,480 px wide and the panel is 560. A page fails there by being cut and a control by saying
 * what the model does not hold; neither throws.
 *
 * WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.MoneyBench):
 *
 *   1. NOTHING YET IS ONE LINE. In a city a month old the central bank's Holdings is one line with a door to the dial and no table, its
 *      income of nothing one line, and neither Holdings nor History is a chip until it has something; a door to it still lands on it.
 *
 *   2. IT FITS, in the panel and wide, at 1920 x 1080 and at the laptop's 1536 x 864, after a month, in a city of millions, with its banks in
 *      danger, on a peg and in a band: every page of the two tabs opens in the panel, and Trade's with the choices that change what is on it
 *      (the river, by business, every line, the year, an ask, a sale, a nation nothing was traded with); nothing stands past its side, no
 *      words are cut short and none lie over others.
 *
 *   3. THE DIALS, each one control. Its ends and its step are the model's, its thumb and its reading the value the model holds, on the
 *      step or off it; one step moves the model one step (a staged dial its staged value alone, until Apply), a drag says what it will
 *      set and sets it, and a step past an end is not offered. A choice lights the one in force and no other. What the rule or the law
 *      refuses has no control or a shut one: a tied rate has no slider, gold with no price is shut, the auction share while the law
 *      forbids buying. Under a peg and on gold the card says whose hand the rate is in and whose the spread is, as the model strikes it, and
 *      in a band what the rule in force wants. "Leave it as it is" and Apply drop the card's own staging and nothing else's.
 *
 *   4. THE DOORS. The policy rate's door, the figures' and every dial's land with the dial's card in view; a page named as it was before
 *      (the nine tabs) lands on a page there is; the alerts' links land on the bank's pages.
 *
 *   5. DANGER, from both sides of each of the model's lines (Danger), and on the pages: the central bank's equity, its loss, the year's
 *      inflation in the header's own colour, the smoothed one off its target, trust, the advances at their ceiling, the two ratios, the
 *      bank's profit and the money from abroad.
 *
 *   6. ONE ALERT, ONCE: with the bank under its minimum no page of the central bank says it in a card, and the page that measures it says
 *      it beside its gauge; with it failed, its funding's legend has the capital under nothing in red, its rescue is a card on the choice,
 *      the Overview and Capital & owners, and one line with a door to it on the bank's other pages.
 *
 *   7. KEPT: a redraw of the same month makes no node of a page in the panel, a month keeps nine in ten, and the page is equal to one
 *      built new: in the panel, wide and back, and with a line of it come and gone.
 *
 *   8. TRADE'S FIGURES AND DOORS. Its five figures are the model's, in the panel and wide; each is a door to its page, as the chips, a
 *      partner's row, the gauges, "Buy reserves", the alerts' links and the map's "Its trade with us" are, and lands with the card it names
 *      in view. "Open wide" opens the wide page with the table it names on show. A nation's figures say a fall in prices and leave out what
 *      the world file does not have.
 *
 *   9. THE HOME BOOK (HO1) HAS ITS LINES: Lending's card of the families has what they owe on credit lines and on homes, and the two are the
 *      book the balance sheet's line has; without a home loan it has the book alone.
 *
 *  10. THE BANK'S SWITCH REACHES ITS THREE PLACES (UX22): the commercial bank, the central bank and the bond market, in the panel and wide; the
 *      choice page is gone; the bond market lists every issue with its figures and docks a bond's book; Finances' hub line has two doors there. It
 *      holds what FinancesPanelCheck asserted of Finances' Money and bond market pages before they moved: Money's figures on the central bank's Money page,
 *      the bond market's four figures, its tables adding up and equal to their headlines, the box that finds a bond, a bond's book.
 *
 *  11. THE COMMERCIAL BANK'S OVERVIEW AND LENDING (UX22): the Overview's verdict, four figures and the ladder's rates are the model's, what to watch lines what the
 *      model flags, its six doors open their pages, the trading desk is docked in the panel and a card of the wide page's column; Lending's four figures are the model's,
 *      its rows every borrower worst first with the model's stage and the leverage bar's lines at its two constants, a row pressed docks its card, and the switch
 *      "Its buildings lit" lights exactly the stage-2 sectors' buildings in amber and puts them out, with a borrower in stage 2 and with none.
 *
 *  13. THE CENTRAL BANK'S OVERVIEW AND ITS DIALS (UX22): the Overview's verdict says inflation and the target as the model has them in Danger.inflation's colour, four figures, its sheet and
 *      month in three lines, six cells of what it sets (what it lends the city against its ceiling the model's, red at the ceiling), Money docked in the panel and a card of the wide
 *      page's column, Inflation & trust no page and its door landing on the card; the dials' verdict, the market's path, the regime as the model's (staged, then applied, as Policy's),
 *      and currency reform previewing Game.afterReform() of every figure at every factor and confirming through reformCurrency().
 *
 *  14. THE CENTRAL BANK'S BOOKS ARE ONE PAGE, PICTURE | STATEMENT (UX22): Income, Balance sheet and Money are Its books, in the panel and wide; an old name and each figure that was a door
 *      to one of the three lands on it at its part, and each jump chip lands on its part and lights; the Picture holds the old pages' ratios and the money's cards; the Statement draws
 *      CentralBankStatements.income, sheet and money, every row the statement keeps drawn and found by its row id with today's figure as the view writes it, and with "lines at nothing"
 *      open every row of each; each statement is against the comparison its model carries, headed as the model has it and equal to its rows' then; the switch keeps its choice through a
 *      redraw. It holds what section 1 and sections 4, 5 and 10 asserted of the pages Income, Balance sheet and Money before they were one.
 *
 *  16. WHAT WE TRADE, BY PARTNER (UX22): the page draws a SankeyPane whose Sankey is TradeFlow.byPartner of the partners' snapshot (every node, its place, its figure, every band), the month's river beside it
 *      in the panel and wide, the chip Month | This year switching it to TradeFlow.byPartnerMonth and back and keeping its choice through a month's redraw, a nation's node pressed
 *      opening Partners, the month's line saying the partners' month does not foot to the balance of payments yet, no name wrapping to cut its figure, today's figures still on the page; and
 *      Partners' panel table, on a city whose figures are written wide, with no figure column narrower than its widest figure (on the table and on a nation's goods).
 *
 *  17. THE FAMILIES' TWO BOOKS ON LENDING (HO5): THE FAMILIES' CARDS and THE FAMILIES' MORTGAGES are on the page, in the panel and wide, and each line says what the card writes for
 *      HousingView's figure (the card's book and rate under its cap, what is late, set aside, drawn and repaid; the mortgages insured and not, owed by the owners and on homes for sale,
 *      their rate, and the month's lending on homes), a line of nothing is left out where the card leaves it out (the panel's, and a desk line's in both forms), and the page says each line once.
 *
 *  18. THE LOANS THE BANK SOLD, ON LENDING (LP1): LOANS THE BANK SOLD is a card under the families' books, in the panel and wide, while the buyers are owed something or the month has a sale to
 *      say, and none from a bank that has sold nothing; its big figure is what the buyers are owed in all (the three kinds' and the two buyers' sum) and each line says what the card writes for the
 *      packages' book's figure (owed on each kind, held by the fund and abroad, the month's sales) or the bank's (gain, servicing, interest passed on, losses the buyers bore), a line of nothing left out in
 *      the panel; and the line of words says the buyers of uninsured mortgages, or of cards, stay away exactly when their appetite is nothing and take less exactly when it is over nothing and under all.
 *
 * {@code -Dmoney.only=3,5} runs the named sections alone.
 */
public class MoneyPagesCheck {

    // REV-WRD1-B: an independent contract for the captions next to the figures. Key by account,
    // since the same words can occur twice and the row order can change with the city.
    private static final java.util.Map<String, String> EXPECTED = java.util.Map.ofEntries(
            java.util.Map.entry(CentralBankStatements.I_INCOME_HEAD, "Interest and gains"),
            java.util.Map.entry(CentralBankStatements.I_WINDOW, "Window interest"),
            java.util.Map.entry(CentralBankStatements.I_ADVANCES, "Interest on treasury advances"),
            java.util.Map.entry(CentralBankStatements.I_COUPONS, "City bond coupons"),
            java.util.Map.entry(CentralBankStatements.I_ACCRETED, "Discount accretion less premium amortisation"),
            java.util.Map.entry(CentralBankStatements.I_GAINS, "Realised bond gains"),
            java.util.Map.entry(CentralBankStatements.I_INCOME, "Total income"),
            java.util.Map.entry(CentralBankStatements.I_EXPENSE_HEAD, "Interest expense"),
            java.util.Map.entry(CentralBankStatements.I_RESERVES, "Interest on bank reserves"),
            java.util.Map.entry(CentralBankStatements.I_EXPENSE, "Total interest expense"),
            java.util.Map.entry(CentralBankStatements.I_PROFIT, "NET PROFIT"),
            java.util.Map.entry(CentralBankStatements.I_USE_HEAD, "Profit allocation"),
            java.util.Map.entry(CentralBankStatements.I_RECOVERED, "Prior losses covered"),
            java.util.Map.entry(CentralBankStatements.I_TO_REMIT, "Due to treasury next month"),
            java.util.Map.entry(CentralBankStatements.I_CARRIED, "New loss carried forward"),
            java.util.Map.entry(CentralBankStatements.I_KEPT, "RETAINED PROFIT"),
            java.util.Map.entry(CentralBankStatements.I_MEMO_HEAD, "Outside net profit"),
            java.util.Map.entry(CentralBankStatements.I_REMITTED, "Prior profit remitted to treasury"),
            java.util.Map.entry(CentralBankStatements.I_LOSS_CARRIED, "Loss carried forward"),
            java.util.Map.entry(CentralBankStatements.I_VAULT_INTEREST, "Interest retained in foreign reserves"),
            java.util.Map.entry(CentralBankStatements.S_WINDOW, "Bank advances"),
            java.util.Map.entry(CentralBankStatements.S_WINDOW_INTEREST_DUE, "Window interest receivable"),
            java.util.Map.entry(CentralBankStatements.S_TREASURY, "Treasury advances"),
            java.util.Map.entry(CentralBankStatements.S_PAPER, "City bonds at face value"),
            java.util.Map.entry(CentralBankStatements.S_PREMIUM, "Unamortised premiums less discounts"),
            java.util.Map.entry(CentralBankStatements.S_REDEMPTION, "Bond buybacks receivable"),
            java.util.Map.entry(CentralBankStatements.S_VAULT, "Foreign reserves at current rates"),
            java.util.Map.entry(CentralBankStatements.S_RESERVES, "Commercial bank reserves"),
            java.util.Map.entry(CentralBankStatements.S_EQUITY_LINE, "Net assets"),
            java.util.Map.entry(CentralBankStatements.S_MEMO_HEAD, "Additional information"),
            java.util.Map.entry(CentralBankStatements.S_DUE, "Due to treasury next month"),
            java.util.Map.entry(CentralBankStatements.S_LOSS, "Loss carried forward"),
            java.util.Map.entry(CentralBankStatements.S_AT_MARKET, "City bonds at market value"),
            java.util.Map.entry(CentralBankStatements.S_MARK, "Unrealised bond gain or loss"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.ADVANCED_TO_BANK), "Bank advances"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.ADVANCED_TO_TREASURY), "Treasury advances"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.RESERVES_INTEREST), "Interest on bank reserves"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.REMITTED), "Prior profit remitted to treasury"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_FROM_BANK), "Bonds bought from commercial bank"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_FROM_HOUSEHOLDS), "Bonds bought from households"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_FROM_WORLD), "Bonds bought abroad"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_AT_ISSUE), "Bond purchases at rollover"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_AT_AUCTION), "Bond purchases at auction"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.DOLLARS_BOUGHT), "Dollar purchases"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.GOLD_MINTED), "Domestic gold purchases"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.REPAID_BY_BANK), "Bank advance repayments"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.WINDOW_INTEREST), "Window interest collected"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.REPAID_BY_TREASURY), "Treasury advance repayments"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.ADVANCES_INTEREST), "Interest on treasury advances"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.SOLD_PAPER), "Bonds sold to commercial bank"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.PAPER_COUPONS), "City bond coupons"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.PAPER_REDEEMED), "Bond principal repaid"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_BACK), "Treasury bond buybacks"),
            java.util.Map.entry(CentralBankStatements.moneyId(CentralBank.Line.GOLD_REDEEMED), "Gold redemptions"),
            java.util.Map.entry(CentralBankStatements.M_MADE_HEAD, "MONEY CREATED"),
            java.util.Map.entry(CentralBankStatements.M_MADE, "Money created"),
            java.util.Map.entry(CentralBankStatements.M_DESTROYED_HEAD, "MONEY RETIRED"),
            java.util.Map.entry(CentralBankStatements.M_DESTROYED, "Money retired"),
            java.util.Map.entry(CentralBankStatements.M_MOVED, "CHANGE IN M0"),
            java.util.Map.entry(CentralBankStatements.M_OPENED, "Opening M0"),
            java.util.Map.entry(CentralBankStatements.M_CLOSED, "CLOSING M0"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.FROM_BUSINESSES), "Business loans"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.FROM_BONDS), "Corporate bonds"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.FROM_HOUSEHOLDS), "Household loans"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.FROM_CITY), "City securities"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.DISCOUNT), "Earned discount on city securities"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.FROM_CARRY), "Carry trade"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.FROM_RESERVES), "Central bank reserves"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.ACCOUNT_FEES), "Household accounts"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.LOAN_FEES_PAID), "Business loan fees"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.LOAN_FEES_OWED), "Household loan fees added to principal"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.UNDERWRITING), "Corporate bond underwriting"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.SERVICING), "Loan servicing"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.WINDOW), "Overnight borrowing"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.WHOLESALE_ABROAD), "Foreign term borrowing"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.PASSED_INTEREST), "Interest passed to loan buyers"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.TRADING), "Trading income"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.PAPER_GAINS), "City securities gains"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.BOND_GAINS), "Corporate bond gains"),
            java.util.Map.entry(SectorStatements.bankId(Bank.Line.PACKAGE_GAINS), "Gains on loan sales"),
            java.util.Map.entry(SectorStatements.B_PROVISIONS, "Loan loss provisions"),
            java.util.Map.entry(SectorStatements.B_PAYROLL, "Payroll"),
            java.util.Map.entry(SectorStatements.B_UPKEEP, "Branch upkeep"),
            java.util.Map.entry(SectorStatements.B_TAX, "Tax on prior month's profit"),
            java.util.Map.entry(SectorStatements.B_PROFIT, "NET PROFIT"),
            java.util.Map.entry(SectorStatements.B_DIVIDENDS, "Dividends"),
            java.util.Map.entry(SectorStatements.B_BUYBACKS, "Buybacks"),
            java.util.Map.entry(SectorStatements.B_KEPT, "RETAINED PROFIT"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.RESERVES), "Central bank reserves"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.CITY_PAPER), "City securities"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.BONDS), "Corporate bonds"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.BUSINESS_LOANS), "Business loans"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.MORTGAGES), "Insured rental mortgages"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.FAMILIES), "Household loans"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.CARRY), "Carry trade loans"),
            java.util.Map.entry(SectorStatements.BS_GROSS, "Gross loans and advances"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.ALLOWANCE), "Less loan loss allowance"),
            java.util.Map.entry(SectorStatements.BS_NET, "Net loans and advances"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.DESK), "Trading shares at carrying value"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.WINDOW), "Overnight borrowing"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.WINDOW_INTEREST_DUE), "Window interest payable"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.WHOLESALE_ABROAD), "Foreign term borrowing"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.FOREIGN_DEPOSITS), "Foreign deposits"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.DESK_SHORT), "Shares sold short"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.UNEARNED_DISCOUNT), "Unearned discount on city securities"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.PREFERRED), "City preferred shares"),
            java.util.Map.entry(SectorStatements.BS_EQUITY_WHOLE, "Equity (older save, no breakdown)"),
            java.util.Map.entry(SectorStatements.BS_MEMO_HEAD, "Off-balance-sheet deposits"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.HOUSEHOLD_DEPOSITS), "Household deposits"),
            java.util.Map.entry(SectorStatements.sheetId(Bank.Sheet.SECTOR_DEPOSITS), "Business deposits"));

    static String expectedCaption(SectorStatements.Row row) {
        return EXPECTED.getOrDefault(row.id(), row.label());
    }

    static int fails = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("  %-128s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. */
    static final double[][] WINDOWS = {{1920, 1080}, {1536, 864}};

    /** How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). */
    static final int MONTHS = 14, MOST = 60;

    /** Two of the model's figures are the same to this: a double's own rounding. */
    static final double SAME = 1e-9;

    /** How many of a page's faults a failing line prints. */
    static final int SHOWN = 4;

    static Game g;
    static MoneyBench b;

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("MoneyPagesCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        ham.citybuildersim.ui.RendererBench renderer = ham.citybuildersim.ui.RendererBench.watch();
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        } finally {
            renderer.close();
        }
        renderer.report(out);
        check("Prism reports no renderer faults", renderer.faults() == 0);
        out.println(fails == 0 ? "MoneyPagesCheck: all OK" : "MoneyPagesCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static boolean runs(int section) {
        String only = System.getProperty("money.only", "");
        return only.isEmpty() || List.of(only.split(",")).contains(String.valueOf(section));
    }

    static void run() throws Exception {
        found(1);
        if (runs(1)) nothingYet();
        found(MONTHS);
        out.printf("the playtest's young town at month %d, %d people%n", g.getMonth(), (long) g.getCohorts().total());
        if (runs(2)) fits();
        if (runs(3)) dials();
        if (runs(4)) doors();
        if (runs(5)) danger();
        if (runs(6)) onceOnly();
        if (runs(9)) homes();
        if (runs(10)) switchPlaces();
        if (runs(11)) overviewAndLending();
        if (runs(12)) books();
        if (runs(13)) centralOverviewAndDials();
        if (runs(14)) centralBooks();
        if (runs(15)) tradeOverviewAndVault();
        if (runs(16)) tradeByPartner();
        if (runs(17)) familiesBooks();
        if (runs(18)) soldLoans();
        if (runs(8)) {
            trade();
            found(MONTHS);
            b.frame.raiseToast(new Notice("renderer-close-witness", "A live toast at window disposal",
                    List.of("The actual toast lifetime must release with its fresh window."), g.getMonth()));
        }
        int expectedPages = b.pages().size();
        b.frame.shut();
        // This static fixture is finished: keeping it here pins its closed UI throughout the kept-page pixel comparisons.
        b = null;
        boolean windowsReleased = ham.citybuildersim.ui.RendererBench.closedFixtures(out);
        check("closed money-page fixture windows release after their callers return", windowsReleased);
        if (runs(8)) check("the fresh final window owned real toast lifetimes at disposal",
                ham.citybuildersim.ui.RendererBench.lastClosedToastLives() > 0);
        if (runs(7)) kept(expectedPages);
    }

    /** The playtest's young town, this many months on, in a window of its own. */
    static void found(int months) throws Exception {
        if (b != null) b.frame.shut();
        GameFiles files = GameFiles.scratch("moneypagescheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        quietly(() -> {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            FollowBench.fx(() -> {
                LongPlaytest.probePlay(g, months);
                while (months >= MONTHS && !g.getPriceIndex().hasRate() && g.getMonth() < MOST) LongPlaytest.probePlay(g, g.getMonth() + 1);
                return null;
            });
            b = new MoneyBench(g);
        });
    }

    interface Work { void run() throws Exception; }

    /** What the model prints while a month is played is kept out of the check's. */
    static void quietly(Work work) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            work.run();
        } finally {
            System.setOut(real);
        }
    }

    static void month() throws Exception { quietly(() -> b.frame.month()); }

    /** The model changed by its own hand, and the page drawn. */
    static void change(Runnable r) throws Exception { b.frame.change(r); }

    /* ===== 1. nothing yet ===== */

    static void nothingYet() throws Exception {
        out.println("--- 1. what has nothing on it is one line ---");
        CentralBank cb = g.getCentralBank();
        check("fixture: the town is " + g.getMonth() + " month old and its central bank holds none of its paper and has bought none",
                cb.getPaperHeld() == 0 && cb.getBoughtPaperLifetime() == 0 && cb.getBoughtAtIssueLifetime() == 0);
        b.open("central/Overview");
        List<String> words = b.words();
        check("Holdings is no chip with nothing held", !words.contains("Holdings"), words.toString());
        check("History is no chip before there is a history", g.getHistorySave().months() >= 2 == words.contains("History"));
        b.open(MoneyBench.HOLDS);
        check("a door to Holdings lands on it all the same", MoneyBench.HOLDS.equals(b.bankAt()), b.bankAt());
        words = b.words();
        check("Holdings with nothing held says so in one line, with the dial's door",
                words.contains("No city bonds held or purchased") && words.stream().anyMatch(w -> w.startsWith("Term bond target")), words.toString());
        check("...and no line of it is $0", words.stream().noneMatch("$0"::equals), words.toString());
        // The income statement, on Its books' Statement (UX22, where the sheet and the money are statements too, so it is the income's own title that is looked for): a central bank that has earned and paid nothing.
        double[] was = cb.toSaveArray();
        Runnable back = put(cb, new double[was.length]);
        b.open(MoneyBench.STATEMENT);
        words = b.pageWords();   // under the switch: the head and the switch name "The central bank" themselves (UX22)
        String incomeTitle = b.centralTable(0).title();
        check("fixture: it has earned and paid nothing", cb.getStruckProfit() == 0 && cb.getLossCarried() == 0 && cb.getRemittedLifetime() == 0);
        check("an income of nothing is one line and no statement", words.contains("No income or expenses yet") && !words.contains(incomeTitle), words.toString());
        change(back);
        b.open(MoneyBench.STATEMENT);
        check("...and one with a month to it is the statement", b.pageWords().contains(incomeTitle), b.pageWords().toString());
        check("...and the dials are there all the same", lands(MoneyBench.RATE));

        // A first loss has no opening loss. Two rollovers a month apart and an auction have distinct costs and face amounts.
        Runnable restore = put(cb, new double[was.length]);
        change(() -> {
            cb.buyAtIssue(42, 40);
            cb.startMonth();
            cb.payInterestOnReserves(12);
            cb.closeMonth();
            cb.buyAtIssue(105, 100);
            cb.buyAtAuction(48, 50);
        });
        b.open("central/Overview");
        words = b.words();
        check("a first loss is new and carried forward, never prior", cb.getLossAdded() == 12 && cb.getLossCarried() == 12
                && words.stream().anyMatch(s -> s.contains("New loss " + MoneyBench.money(12))
                        && s.contains("Loss carried forward " + MoneyBench.money(12))), words.toString());
        b.open(MoneyBench.HOLDS);
        words = b.words();
        int first = words.indexOf("Rollover face value"), last = words.lastIndexOf("Rollover face value");
        check("both rollover face amounts exclude the auction and are distinct from the price",
                cb.getBoughtPaper() == 153 && cb.getParAtIssue() == 100 && cb.getParAtIssueLifetime() == 140
                        && first >= 0 && last > first && last + 1 < words.size()
                        && words.get(first + 1).equals(MoneyBench.money(100)) && words.get(last + 1).equals(MoneyBench.money(140)), words.toString());
        change(restore);
    }

    /** The central bank put as an array says; what it returns puts it back (its two dials are kept outside the array). */
    static Runnable put(CentralBank cb, double[] to) throws Exception {
        double[] was = cb.toSaveArray();
        double share = cb.getTargetShare(), months = cb.getAdvancesCeilingMonths();
        change(() -> restore(cb, to, share, months));
        return () -> restore(cb, was, share, months);
    }

    static void restore(CentralBank cb, double[] to, double share, double months) {
        cb.restore(to);
        cb.restoreTargetShare(share);
        cb.setAdvancesCeilingMonths(months);
    }

    /* ===== 2. it fits ===== */

    static void fits() throws Exception {
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            out.printf("--- 2. every page at %.0f x %.0f ---%n", w[0], w[1]);
            for (String page : b.states()) {
                b.open(page);
                check(page + ": opens in the panel", b.inPanel());
                whole(page);
                b.wide();
                check(page + ": Wide lays it over the map", !b.inPanel());
                whole(page + " wide");
                b.panel();
            }
        }
        check("fixture: there is a nation nothing was traded with, and one that was", b.stranger() > 0 && b.partner() > 0);
        river("the young town");
        List<String> over = b.riverFaults();
        check("the river in the panel with all eight of its bands, six of them a hair tall: no words over others", over.isEmpty(), over.toString());
        b.open("bank/Its books");
        check("what the fit is worth: words held to a letter's width are seen as cut", b.faultsNarrowed().stream().anyMatch(f -> f.startsWith("cut")));
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        out.println("--- 2. ...and after a month ---");
        for (String page : b.states()) {
            b.open(page);
            month();
            whole(page + " after a month");
        }
        everyPage("a city of millions", true, () -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (TIMES - 1), true);
        });
        river("the city of millions");
        everyPage("...its banks in danger", false, () -> {
            Bank bank = g.getBank();
            bank.setCash(bank.getCash() + .5 * bank.minimumEquity() - bank.equity());
            CentralBank cb = g.getCentralBank();
            double[] s = cb.toSaveArray();
            s[CURRENCY] += 2 * Math.abs(cb.equity()) + 1e9;
            s[TREASURY] += 1e9;
            restore(cb, s, .4, 0);
            g.getCapitalFlows().setStockForTest(Math.max(1e6, g.getForeignAccounts().getReserves() * 100));
            g.getCapitalFlows().startStopForTest("the fixture's");
        });
        check("fixture: the bank is under its minimum and the central bank owes more than it holds", g.getBank().payoutStance() == Bank.Payout.UNDER_MINIMUM && g.getCentralBank().equity() < 0,
                g.getBank().payoutStance() + " " + g.getCentralBank().equity());
        everyPage("...its currency on a peg, a month on", true, () -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG));
        everyPage("...and in a band", true, () -> g.setCurrencyRegime(ForeignAccounts.Regime.BAND));
        found(MONTHS);
    }

    /** The river's bands are the ones the panel's river is tried with. */
    static void river(String city) throws Exception {
        List<List<String>> bands = b.riverBands();
        check(city + ": the river's bands are of the eight (" + bands + ")", MoneyBench.RIVER_IN.containsAll(bands.get(0)) && MoneyBench.RIVER_OUT.containsAll(bands.get(1)));
    }

    /** How many of each of its buildings the city of millions has. */
    static final int TIMES = 10_000;

    /** The city put as it is told (with a month played on it, or as it stands), and every page of it in the panel and wide at the laptop's window. */
    static void everyPage(String city, boolean played, Runnable put) throws Exception {
        out.println("--- 2. " + city + " ---");
        quietly(() -> b.frame.change(put));
        if (played) month();
        b.frame.size(WINDOWS[1][0], WINDOWS[1][1]);
        for (String page : b.states()) {
            b.open(page);
            whole(city + ", " + page);
            b.wide();
            whole(city + ", " + page + " wide");
            b.panel();
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
    }

    static void whole(String page) throws Exception {
        List<String> f = b.faults();
        check(page + ": nothing past its side, cut short or over other words", f.isEmpty(), f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
    }

    /* ===== 3. the dials ===== */

    /** A dial of the model's: what it holds, and the words for a value of it. */
    interface Held { double now(); }
    interface Says { String of(double v); }

    static void dials() throws Exception {
        DebtManager market = g.getDebtManager();
        CentralBank cb = g.getCentralBank();
        ForeignAccounts fx = g.getForeignAccounts();
        b.open(MoneyBench.DIALS);

        out.println("--- 3. the policy rate: staged, then applied ---");
        check("fixture: the rate is the city's own", !market.isTied());
        change(() -> market.takeTheDial(.04));
        stands("the policy rate", MoneyBench.RATE, null, DebtManager.MIN_POLICY_RATE, DebtManager.MAX_POLICY_RATE, MoneyBench.rateStep(), market::getPolicyRate, MoneyBench::pct2);
        double was = market.getPolicyRate();
        b.step(MoneyBench.RATE, null, true);
        Dial d = b.dial(MoneyBench.RATE, null);
        check("the policy rate: a step up is staged and moves nothing of the model's", market.getPolicyRate() == was
                && b.staged("policy") != null && Math.abs(b.staged("policy") - was - MoneyBench.rateStep()) < SAME, b.staged("policy") + " of " + was);
        check("...its reading is the staged value, and its tooltip shows the city's", MoneyBench.pct2(was + MoneyBench.rateStep()).equals(d.reads())
                && d.ends().contains("Current " + MoneyBench.pct2(was)), d.reads() + " / " + d.ends());
        b.stage(MoneyBench.regimeKey(), (fx.getRegime().ordinal() + 1) % 3);
        Double regime = b.staged(MoneyBench.regimeKey());
        check("...Leave it as it is drops it", b.press(MoneyBench.RATE, "Leave it as it is") && b.staged("policy") == null && market.getPolicyRate() == was);
        check("...and nothing else that is staged", regime != null && regime.equals(b.staged(MoneyBench.regimeKey())));
        b.step(MoneyBench.RATE, null, false);
        check("...Apply sets it, by the player's hand", b.press(MoneyBench.RATE, "Set the policy rate to") && Math.abs(market.getPolicyRate() - was + MoneyBench.rateStep()) < SAME
                && b.staged("policy") == null && !market.isAutopilot(), MoneyBench.pct2(market.getPolicyRate()));
        check("...and nothing else that is staged goes", regime != null && regime.equals(b.staged(MoneyBench.regimeKey())));
        b.dropStaged();
        String said = b.drag(MoneyBench.RATE, null, .05123);
        check("...a drag says the step it will stage, and stages it", b.staged("policy") != null && said.equals(MoneyBench.pct2(b.staged("policy")))
                && onStep(b.staged("policy"), MoneyBench.rateStep()), said + " " + b.staged("policy"));
        b.dropStaged();
        change(() -> market.setPolicyRate(.03337));
        d = b.dial(MoneyBench.RATE, null);
        check("...a rate off the step (the rule's) is read as the model holds it", d.reads().equals(MoneyBench.pct2(market.getPolicyRate())) && Math.abs(d.thumb() - market.getPolicyRate()) < SAME, d.reads());
        ends("the policy rate", MoneyBench.RATE, null, DebtManager.MIN_POLICY_RATE, DebtManager.MAX_POLICY_RATE, v -> market.setPolicyRate(v));

        out.println("--- 3. who holds it ---");
        for (boolean ruled : new boolean[] {true, false}) {
            b.chip(MoneyBench.RATE, null, ruled ? MoneyBench.rule() : MoneyBench.you());
            List<String> chips = b.chips(MoneyBench.RATE, null);
            check("\"" + (ruled ? MoneyBench.rule() : MoneyBench.you()) + "\" pressed sets it, and it alone is lit", market.isAutopilot() == ruled
                    && chips.equals(List.of((ruled ? "" : "*") + MoneyBench.you(), (ruled ? "*" : "") + MoneyBench.rule())), chips.toString());
        }
        change(() -> market.setPolicyRate(.04));

        out.println("--- 3. the target, the term paper and the advances: at once ---");
        atOnce("the target", MoneyBench.TARGET, null, DebtManager.MIN_INFLATION_TARGET, DebtManager.MAX_INFLATION_TARGET, MoneyBench.targetStep(),
                market::getInflationTarget, market::setInflationTarget, DebtManager::targetWords);
        atOnce("its share of the term paper", MoneyBench.HOLDINGS, null, 0, CentralBank.MAX_QE_SHARE, MoneyBench.holdingsStep(),
                cb::getTargetShare, cb::setTargetShare, MoneyBench::share);
        atOnce("how far it advances the treasury", MoneyBench.ADVANCES, null, 0, CentralBank.MAX_ADVANCES_CEILING, MoneyBench.advancesStep(),
                cb::getAdvancesCeilingMonths, cb::setAdvancesCeilingMonths, MoneyBench::months);

        out.println("--- 3. how strictly ---");
        check("no slider on it: a choice of five", b.sliders(MoneyBench.STRICT) == 0);
        for (DebtManager.Strictness s : DebtManager.Strictness.values()) {
            b.chip(MoneyBench.STRICT, null, s.words);
            List<String> want = new ArrayList<>();
            for (DebtManager.Strictness k : DebtManager.Strictness.values()) want.add((k == s ? "*" : "") + k.words);
            check("\"" + s.words + "\" pressed sets it, and it alone is lit", market.getStrictness() == s && b.chips(MoneyBench.STRICT, null).equals(want), b.chips(MoneyBench.STRICT, null).toString());
        }

        out.println("--- 3. its holdings' rules ---");
        HoldingsRules rules = cb.holdingsRules();
        for (HoldingsRules.Dial k : HoldingsRules.Dial.values()) {
            if (k == HoldingsRules.Dial.QT_MODE || k == HoldingsRules.Dial.DIRECT_PURCHASES) {
                for (double v : new double[] {k.max, k.min}) {
                    b.chip(MoneyBench.HOLDINGS_RULES, k.label, HoldingsRules.reading(k, v));
                    List<String> want = List.of((v == k.min ? "*" : "") + HoldingsRules.reading(k, k.min), (v == k.max ? "*" : "") + HoldingsRules.reading(k, k.max));
                    check(k.label + ": \"" + HoldingsRules.reading(k, v) + "\" pressed sets it, and it alone is lit", rules.get(k) == v
                            && b.chips(MoneyBench.HOLDINGS_RULES, k.label).equals(want), b.chips(MoneyBench.HOLDINGS_RULES, k.label).toString());
                }
                continue;
            }
            change(() -> rules.set(HoldingsRules.Dial.DIRECT_PURCHASES, HoldingsRules.Dial.DIRECT_PURCHASES.max));
            check("fixture: the law allows direct purchases", rules.directPurchasesAllowed());
            atOnce(k.label, MoneyBench.HOLDINGS_RULES, k.label, k.min, k.max, k.step, () -> rules.get(k), v -> rules.set(k, v), v -> HoldingsRules.reading(k, v));
        }
        change(() -> rules.set(HoldingsRules.Dial.DIRECT_PURCHASES, HoldingsRules.Dial.DIRECT_PURCHASES.min));
        HoldingsRules.Dial auction = HoldingsRules.Dial.AUCTION_SHARE;
        d = b.dial(MoneyBench.HOLDINGS_RULES, auction.label);
        was = rules.get(auction);
        check("the law forbidding direct purchases shuts the auction share, and says why", !rules.directPurchasesAllowed() && d.shut() && !d.less() && !d.more()
                && b.cardWords(MoneyBench.HOLDINGS_RULES).contains("Direct purchases prohibited by law"));

        out.println("--- 3. the commercial bank's rules ---");
        BankRules of = g.getBank().rules();
        for (BankRules.Dial k : BankRules.Dial.values()) {
            atOnce(k.label, MoneyBench.BANK_RULES, k.label, k.min, k.max, k.step, () -> of.get(k), v -> of.set(k, v), v -> BankRules.reading(k, v));
            change(() -> of.set(k, k.initial));
        }

        out.println("--- 3. the currency: staged, then applied ---");
        ForeignAccounts.Regime now = fx.getRegime(), other = now == ForeignAccounts.Regime.FLOAT ? ForeignAccounts.Regime.LEAN : ForeignAccounts.Regime.FLOAT;
        check("no slider on it: a choice of five", b.sliders(MoneyBench.CURRENCY) == 0);
        regimes("the currency", now);
        b.chip(MoneyBench.CURRENCY, null, other.words);
        check("another way pressed is staged and moves nothing of the model's", fx.getRegime() == now && b.staged(MoneyBench.regimeKey()) != null
                && b.staged(MoneyBench.regimeKey()).intValue() == other.ordinal());
        regimes("...the one staged", other);
        b.step(MoneyBench.RATE, null, true);
        check("...Leave it as it is drops it, and not the rate that is staged", b.press(MoneyBench.CURRENCY, "Leave it as it is") && b.staged(MoneyBench.regimeKey()) == null
                && fx.getRegime() == now && b.staged("policy") != null);
        b.dropStaged();
        // A money staged for a peg the city is not entering goes with another way picked, as on Policy (WN4b).
        b.chip(MoneyBench.CURRENCY, null, ForeignAccounts.Regime.PEG.words);
        b.stage(MoneyBench.anchorKey(), 1);
        b.chip(MoneyBench.CURRENCY, null, other.words);
        check("...a money staged for a peg it is not entering goes with another way picked", b.staged(MoneyBench.anchorKey()) == null);
        check("...the one in force pressed again leaves nothing staged", pressed(now) && b.staged(MoneyBench.regimeKey()) == null);
        double[] day = new double[ForeignAccounts.MONEYS];
        for (int k = 0; k < day.length; k++) day[k] = fx.hasRate(k) ? fx.getMoneyUsd(k) : 0;
        check("fixture: gold has a price", day[ForeignAccounts.GOLD] > 0);
        double ounce = day[ForeignAccounts.GOLD];
        day[ForeignAccounts.GOLD] = 0;
        change(() -> fx.setMoneyRates(day));
        boolean priced = fx.hasRate(ForeignAccounts.GOLD) && fx.getMoneyUsd(ForeignAccounts.GOLD) > 0;
        List<String> chips = b.chips(MoneyBench.CURRENCY, null);
        check("gold with no price this month is shut, and says so", !priced && chips.contains("x" + ForeignAccounts.Regime.GOLD.words)
                && b.cardWords(MoneyBench.CURRENCY).contains("Gold unavailable · No price this month"), chips.toString());
        b.chip(MoneyBench.CURRENCY, null, ForeignAccounts.Regime.GOLD.words);
        check("...a press on it stages nothing", b.staged(MoneyBench.regimeKey()) == null);
        day[ForeignAccounts.GOLD] = ounce;
        change(() -> fx.setMoneyRates(day));
        b.chip(MoneyBench.CURRENCY, null, ForeignAccounts.Regime.PEG.words);
        boolean applied = b.press(MoneyBench.CURRENCY, "Peg the");
        check("a peg applied is in force, and lit", applied && fx.getRegime() == ForeignAccounts.Regime.PEG && b.staged(MoneyBench.regimeKey()) == null, String.valueOf(fx.getRegime()));
        regimes("...", fx.getRegime());

        out.println("--- 3. a rate tied to another's ---");
        check("fixture: the peg ties the rate", market.isTied());
        check("a tied rate has no slider and no step: it says whose rate it is tied to", b.sliders(MoneyBench.RATE) == 0
                && b.cardWords(MoneyBench.RATE).stream().anyMatch(w -> w.startsWith("Linked to")), b.cardWords(MoneyBench.RATE).toString());
        b.open("central/Overview");
        check("the policy rate tile names the rate the peg follows", b.words().stream()
                .anyMatch(s -> s.startsWith("Linked to ") && s.endsWith(" rate")), b.words().toString());
        b.openDial(MoneyBench.RATE);
        boolean auto = market.isAutopilot();
        DebtManager.Aim aim = market.getAim();
        double spread = market.getPegSpread();
        hands(ForeignAccounts.Regime.PEG);
        change(() -> market.setPegSpread(spread));
        hands(ForeignAccounts.Regime.GOLD);

        out.println("--- 3. in a band the figure is what the rule in force wants ---");
        change(() -> g.setCurrencyRegime(ForeignAccounts.Regime.BAND));
        b.chip(MoneyBench.RATE, null, MoneyBench.rule());
        double core = g.getPriceIndex().ruleInflation(), gap = fx.currencyGap();
        for (DebtManager.Aim a : new DebtManager.Aim[] {DebtManager.Aim.INFLATION, DebtManager.Aim.CURRENCY, DebtManager.Aim.MIX}) {
            change(() -> market.setAim(a));
            double wants = a == DebtManager.Aim.CURRENCY ? market.currencyRate(gap) : a == DebtManager.Aim.MIX ? market.mixRate(core, gap) : market.ruleRate(core);
            check("fixture: what each aim wants reads differently", a == DebtManager.Aim.INFLATION || !MoneyBench.rate(wants).equals(MoneyBench.rate(market.ruleRate(core))), MoneyBench.rate(wants));
            check("in a band, aiming at " + a.words.toLowerCase() + ", the rule wants " + MoneyBench.rate(wants), MoneyBench.rate(wants).equals(b.figure("Rule rate")), b.figure("Rule rate"));
            double stops = Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, wants));
            check("...and the slider's mark of the rule is there, where the dial stops it", Math.abs(b.ruleMark(MoneyBench.RATE) - stops) < 1e-12, b.ruleMark(MoneyBench.RATE) + " for " + stops);
        }
        change(() -> {
            market.setAim(aim);
            market.setAutopilot(auto);
        });
        change(() -> g.setCurrencyRegime(now));
        check("...and has its slider again off it", !market.isTied() && b.sliders(MoneyBench.RATE) == 1);
    }

    /** Under a regime that ties the rate: the hand pressed is the one lit, and the words give the spread to whom the model does. */
    static void hands(ForeignAccounts.Regime way) throws Exception {
        DebtManager market = g.getDebtManager();
        ForeignAccounts fx = g.getForeignAccounts();
        boolean gold = way == ForeignAccounts.Regime.GOLD;
        change(() -> g.setCurrencyRegime(way));
        check("fixture: the regime is " + way.words, fx.getRegime() == way);
        String owner = gold || fx.getPegAnchor() == 0 ? "the US's" : ForeignAccounts.MONEY_NAME[fx.getPegAnchor()] + "'s";
        String base = owner + " rate";
        check("Mix adds its spread to the anchor under " + way.words, b.mixWords().startsWith(base + " + "), b.mixWords());
        for (DebtManager.Aim a : DebtManager.Aim.values()) {
            change(() -> market.setAim(a));
            for (boolean rules : new boolean[] {true, false}) {
                b.chip(MoneyBench.RATE, null, MoneyBench.hand(rules));
                String at = way.words + ", aim " + a.words + ", in " + (rules ? "the rule's hand" : "the player's");
                List<String> chips = b.chips(MoneyBench.RATE, null), words = b.cardWords(MoneyBench.RATE);
                check(at + ": the chip pressed sets it, and it alone is lit", market.isAutopilot() == rules
                        && chips.equals(List.of((rules ? "" : "*") + MoneyBench.hand(false), (rules ? "*" : "") + MoneyBench.hand(true))), chips.toString());
                check("...no slider, and no button that sets a rate", b.sliders(MoneyBench.RATE) == 0 && words.stream().noneMatch(w -> w.startsWith("Set the policy rate")), words.toString());
                if (gold && rules && a == DebtManager.Aim.INFLATION) {
                    check("fixture: the one case gold does not tie", !market.isTied());
                    check("...says the rule sets its rate, and that a hand would tie it", words.stream().anyMatch(w -> w.startsWith("Gold · Inflation rule sets the rate"))
                            && words.stream().anyMatch(w -> w.contains("Manual control restores the gold link")), words.toString());
                    continue;
                }
                double was = market.getPegSpread(), gap = fx.currencyGap(), cover = g.getGoldCover();
                double here = gold ? market.goldRate(gap, cover) : market.tiedRate(gap);
                market.setPegSpread(was > 0 ? was - .01 : was + .01);
                boolean yours = Math.abs((gold ? market.goldRate(gap, cover) : market.tiedRate(gap)) - here) > SAME;
                market.setPegSpread(was);
                check("...it is tied, with no figure of a rule's or of a dial's", market.isTied() && words.stream().noneMatch(w -> w.startsWith("RULE RATE") || w.startsWith("RATE LIMIT")), words.toString());
                check("...the spread is said to be " + (yours ? "the player's" : "the rule's") + ", as the model strikes it", words.stream().anyMatch(w -> w.endsWith("Manual spread")) == yours
                        && words.stream().anyMatch(w -> w.contains("Automatic spread by ")) != yours, words.toString());
            }
        }
    }

    static boolean pressed(ForeignAccounts.Regime r) throws Exception {
        b.chip(MoneyBench.CURRENCY, null, r.words);
        return true;
    }

    /** One way of the five is lit: the one named. */
    static void regimes(String what, ForeignAccounts.Regime lit) throws Exception {
        List<String> got = b.chips(MoneyBench.CURRENCY, null);
        List<String> lits = got.stream().filter(s -> s.startsWith("*")).toList();
        check(what + ": " + lit.words + " is lit and no other, of the " + ForeignAccounts.Regime.values().length, lits.equals(List.of("*" + lit.words))
                && got.size() == ForeignAccounts.Regime.values().length, got.toString());
    }

    static boolean onStep(double v, double step) { return Math.abs(v / step - Math.rint(v / step)) < 1e-6; }

    /** A dial stands as the model has it: its ends, its step, its thumb and its reading. */
    static void stands(String what, String card, String under, double min, double max, double step, Held held, Says says) throws Exception {
        Dial d = b.dial(card, under);
        if (d == null) {
            check(what + ": has its slider", false);
            return;
        }
        check(what + ": its ends are " + says.of(min) + " and " + says.of(max) + ", its step " + step, d.min() == min && d.max() == max && Math.abs(d.step() - step) < SAME,
                d.min() + " " + d.max() + " " + d.step());
        check("...and it stands at and reads what the model holds", Math.abs(d.thumb() - held.now()) < SAME && d.reads().equals(says.of(held.now())), d.reads() + " at " + d.thumb() + ", the model " + held.now());
    }

    /** At an end of the model's the step past it is not offered, and the other is. */
    static void ends(String what, String card, String under, double min, double max, java.util.function.DoubleConsumer set) throws Exception {
        change(() -> set.accept(min));
        Dial low = b.dial(card, under);
        change(() -> set.accept(max));
        Dial high = b.dial(card, under);
        check("..." + what + " at its least offers no step down, at its most none up", !low.less() && low.more() && high.less() && !high.more(),
                low.less() + " " + low.more() + " " + high.less() + " " + high.more());
    }

    /** A dial set at once: as the model has it, one step at a time, dragged, off its step, and at its ends. */
    static void atOnce(String what, String card, String under, double min, double max, double step, Held held, java.util.function.DoubleConsumer set, Says says) throws Exception {
        double first = held.now(), mid = min + Math.rint((max - min) / step / 2) * step;
        stands(what, card, under, min, max, step, held, says);
        change(() -> set.accept(mid));
        b.step(card, under, true);
        double up = held.now();
        Dial d = b.dial(card, under);
        check("...a step up is the model's, one step, and what it reads", Math.abs(up - mid - step) < SAME && d.reads().equals(says.of(up)), mid + " to " + up + ", " + d.reads());
        b.step(card, under, false);
        b.step(card, under, false);
        double down = held.now();
        d = b.dial(card, under);
        check("...and two down", Math.abs(down - mid + step) < SAME && d.reads().equals(says.of(down)), up + " to " + down + ", " + d.reads());
        double between = min + (max - min) * .3137;
        String said = b.drag(card, under, between);
        double let = held.now();
        check("...a drag says the step it will set, and sets that", said.equals(says.of(let)) && onStep(let - min, step) && Math.abs(let - between) <= step / 2 + SAME
                && b.dial(card, under).reads().equals(says.of(let)), said + ", the model " + let);
        double off = mid + step * .4;
        change(() -> set.accept(off));
        d = b.dial(card, under);
        check("...a value off the step is read as the model holds it", d.reads().equals(says.of(held.now())) && Math.abs(d.thumb() - held.now()) < SAME, d.reads() + ", the model " + held.now());
        ends(what, card, under, min, max, set);
        change(() -> set.accept(first));
    }

    /* ===== 4. the doors ===== */

    /** A door that names a dial's card lands with the card in view. */
    static boolean lands(String dial) throws Exception {
        b.open("central/Overview");
        b.openDial(dial);
        return MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(dial);
    }

    static void doors() throws Exception {
        out.println("--- 4. the doors land on the page, and on the dial they name ---");
        for (boolean wide : new boolean[] {false, true}) {
            for (String dial : List.of(MoneyBench.RATE, MoneyBench.TARGET, MoneyBench.STRICT, MoneyBench.HOLDINGS, MoneyBench.ADVANCES, MoneyBench.CURRENCY,
                    MoneyBench.HOLDINGS_RULES, MoneyBench.BANK_RULES)) {
                b.open("central/Overview");
                if (wide) b.wide();
                b.openDial(dial);
                check("a door to \"" + dial.substring(dial.indexOf(':') + 1) + "\" lands with its card in view, " + (wide ? "wide" : "in the panel"),
                        MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(dial) && b.inPanel() == !wide, b.bankAt() + ", " + b.dialWhere(dial));
                if (wide) b.panel();
            }
        }
        for (String[] old : new String[][] {{"Overview", "Overview"}, {"Policy", null}, {"Income statement", null}, {"Balance sheet", "Its books"}, {"Money made", null}, {"Reserves", null},
                {"Holdings", "Holdings"}, {"Trust", null}, {"History", "History"}, {"Its books", "Its books"}, {"Income", "Its books"}, {"Money", "Its books"}}) {
            b.openCentral(old[0]);
            String at = b.bankAt();
            check("a door to \"" + old[0] + "\" lands on a page there is" + (old[1] == null ? "" : ", its own"), KeptBench.centralPages().contains(at.substring("central/".length()))
                    && (old[1] == null || at.equals("central/" + old[1])), at);
        }
        for (String[] a : new String[][] {{"alert: the bank", "bank/Overview"}, {"alert: the bank's capital", "bank/Its books"}, {"alert: lending", "bank/Lending"}}) {
            b.open("trade/Overview");
            b.door(a[0]);
            check("the " + a[0].replace("alert: ", "alerts' link to ") + " lands on " + a[1], a[1].equals(b.bankAt()), b.bankAt());
        }
        // The figures at the top of every page of the central bank are doors: the rate's is the dial's.
        b.open(MoneyBench.BOOKS_PAGE);
        b.frame.pageButton("POLICY RATE");
        check("the rate's figure opens its dial", MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(MoneyBench.RATE), b.bankAt());
    }

    /* ===== 5. danger ===== */

    /** A line of the model's from both sides: the colour each side has. */
    static void line(String what, String under, String wantUnder, String over, String wantOver) {
        check(what, under.equals(wantUnder) && over.equals(wantOver), name(under) + " and " + name(over) + ", for " + name(wantUnder) + " and " + name(wantOver));
    }

    static String name(String tone) {
        return tone.equals(MoneyBench.BAD) ? "red" : tone.equals(MoneyBench.WARN) ? "amber" : tone.equals(MoneyBench.GOOD) ? "green" : tone.equals(MoneyBench.NONE) ? "white" : tone;
    }

    /** A figure of the page's top row is in its tone. */
    static void shown(String what, String page, String label, String tone) throws Exception {
        b.open(page);
        for (boolean wide : new boolean[] {false, true}) {
            if (wide) b.wide();
            String at = b.figureTone(label);
            check(what + ": " + name(tone) + " at the top of " + page + (wide ? ", wide" : ", in the panel"), tone.equals(at), name(at));
            if (wide) b.panel();
        }
    }

    static void danger() throws Exception {
        out.println("--- 5. what is in danger is coloured by the model's own lines ---");
        CentralBank cb = g.getCentralBank();
        Bank bank = g.getBank();
        PriceIndex px = g.getPriceIndex();
        Expectations e = g.getExpectations();
        DebtManager market = g.getDebtManager();
        CapitalFlows hot = g.getCapitalFlows();
        ForeignAccounts fx = g.getForeignAccounts();

        // The central bank's equity: M0 raised past what it holds, and under it.
        double[] s = cb.toSaveArray();
        double[] poor = s.clone(), rich = s.clone();
        poor[CURRENCY] += Math.max(0, cb.equity()) + 1000;
        rich[CURRENCY] += Math.min(0, cb.equity()) - 1000;
        Runnable back = put(cb, poor);
        String red = Danger.equity(cb);
        check("fixture: the central bank owes more than it holds", cb.equity() < 0);
        shown("an equity under nothing", MoneyBench.BOOKS_PAGE, "Equity", MoneyBench.BAD);
        shown("...and on every other page", "central/The dials", "Equity", MoneyBench.BAD);
        change(back);
        back = put(cb, rich);
        check("fixture: ...and less", cb.equity() > 0);
        line("the central bank's equity is red under nothing and white over it", red, MoneyBench.BAD, Danger.equity(cb), MoneyBench.NONE);
        change(back);
        line("its month is red for a loss and never green", Danger.centralProfit(-1), MoneyBench.BAD, Danger.centralProfit(1), MoneyBench.NONE);

        // The inflation smoothed over a year, off its target by the lines trust is judged by.
        double hair = 1e-6, amber = Expectations.TOLERANCE, far = Expectations.TOLERANCE + Expectations.MISS_SCALE;
        line("the smoothed inflation off its target turns amber past Expectations.TOLERANCE", Danger.off(amber - hair), MoneyBench.NONE, Danger.off(amber + hair), MoneyBench.WARN);
        line("...and red past MISS_SCALE more", Danger.off(far - hair), MoneyBench.WARN, Danger.off(far + hair), MoneyBench.BAD);
        double target = market.getInflationTarget();
        double[] prices = px.toSaveArray();
        check("fixture: a year of prices is known", px.hasRate());
        // This year's is the header's tile too, so it has the header's colour: from both sides of each of its three lines.
        double quiet = MoneyBench.quiet(), high = MoneyBench.over();
        for (Object[] at : new Object[][] {{0., MoneyBench.GOOD}, {quiet - .005, MoneyBench.GOOD}, {quiet + .005, MoneyBench.WARN}, {high + .005, MoneyBench.BAD}, {-(quiet + .005), MoneyBench.WARN},
                {-MoneyBench.falling() + .002 - target, MoneyBench.WARN}, {-MoneyBench.falling() - .01 - target, MoneyBench.BAD}}) {
            double off = (double) at[0];
            String tone = (String) at[1];
            if (off < 0 && Math.abs(off) <= quiet) tone = MoneyBench.GOOD;
            change(() -> yearOf(px, prices, target + off));
            check(String.format("fixture: inflation %+.1f points off its target", off * 100), Math.abs(px.inflation() - target - off) < 1e-9, String.valueOf(px.inflation()));
            check("...is " + name(tone) + ", and the header's tile with it", Danger.inflation(px, target).equals(tone) && tone.equals(b.headTone("INFLATION")),
                    name(Danger.inflation(px, target)) + ", the header " + name(b.headTone("INFLATION")));
            shown(String.format("...%+.1f points off", off * 100), "central/Overview", "Inflation", tone);
            shown(String.format("...%+.1f points off", off * 100), MoneyBench.DIALS, "Inflation", tone);
        }
        double[] young = prices.clone();
        young[MONTHS_SEEN] = 3;
        change(() -> px.restore(young));
        check("...and no danger before a year of prices", !px.hasRate() && Danger.inflation(px, target).equals(MoneyBench.NONE));
        change(() -> px.restore(prices));

        // Trust.
        double[] mind = e.toSaveArray();
        for (double[] at : new double[][] {{CityNeeds.TRUST_RED - .01, 1}, {CityNeeds.TRUST_RED + .01, 0}, {Expectations.KMIN, 1}}) {
            double[] to = mind.clone();
            to[0] = at[0];
            change(() -> e.restore(to));
            String tone = at[1] == 1 ? MoneyBench.WARN : MoneyBench.NONE;
            check(String.format("trust at %.0f%% is %s", at[0] * 100, name(tone)), Danger.trust(e).equals(tone), name(Danger.trust(e)));
            shown(String.format("trust at %.0f%%", at[0] * 100), "central/Overview", "Trust", tone);
        }
        change(() -> e.restore(mind));

        // The treasury's advances at their ceiling.
        double months = cb.getAdvancesCeilingMonths();
        double[] lent = s.clone();
        lent[TREASURY] = Math.max(1, cb.trailingRevenue());
        back = put(cb, lent);
        change(() -> cb.setAdvancesCeilingMonths(CentralBank.MAX_ADVANCES_CEILING));
        String under = Danger.advances(cb);
        boolean free = !cb.ceilingBound();
        change(() -> cb.setAdvancesCeilingMonths(0));
        check("fixture: the advances are at their ceiling, and were under it", cb.ceilingBound() && free);
        line("the treasury's advances are red at their ceiling", under, MoneyBench.NONE, Danger.advances(cb), MoneyBench.BAD);
        change(back);
        change(() -> cb.setAdvancesCeilingMonths(months));
        line("a rule past the dial's least is past it, on it is not", String.valueOf(Danger.pastTheDial(DebtManager.MIN_POLICY_RATE)), "false", String.valueOf(Danger.pastTheDial(DebtManager.MIN_POLICY_RATE - hair)), "true");
        line("...and past its most", String.valueOf(Danger.pastTheDial(DebtManager.MAX_POLICY_RATE)), "false", String.valueOf(Danger.pastTheDial(DebtManager.MAX_POLICY_RATE + hair)), "true");

        // The commercial bank: each ratio against its own minimum and target, caused by its cash.
        double cash = bank.getCash();
        check("fixture: the town has a bank", bank.getBranches() > 0);
        for (double[] at : new double[][] {{.5, 2}, {1.05, 1}, {2.5, 0}}) {
            // Equity moves with cash one for one: the cash that puts it at this share of the minimum's.
            change(() -> bank.setCash(cash + (at[0] <= 1.05 ? at[0] * bank.minimumEquity() : at[0] * bank.targetEquity()) - equityAt(bank, cash)));
            String cap = bank.capitalRatio() < bank.capitalMinimum() ? MoneyBench.BAD : bank.capitalRatio() < bank.capitalTarget() ? MoneyBench.WARN : MoneyBench.NONE;
            String lev = bank.leverageRatio() < bank.leverageMinimum() ? MoneyBench.BAD : bank.leverageRatio() < bank.leverageTarget() ? MoneyBench.WARN : MoneyBench.NONE;
            check(String.format("the bank at %.2f of its %s, %s: its two ratios are by their own minimum and target (%s, %s)", at[0], at[0] <= 1.05 ? "minimum" : "target", bank.payoutStance(), name(cap), name(lev)),
                    Danger.capital(bank).equals(cap) && Danger.leverage(bank).equals(lev));
            if (at[1] == 2) check("...and one of them is red", cap.equals(MoneyBench.BAD) || lev.equals(MoneyBench.BAD));
            if (at[1] == 0) check("...and neither is", cap.equals(MoneyBench.NONE) && lev.equals(MoneyBench.NONE));
            boolean well = bank.payoutStance() == Bank.Payout.PAYING || bank.payoutStance() == Bank.Payout.RETURNING;
            check("...a profit of it is " + (well ? "green" : "no green") + ", and a loss red", Danger.profit(bank, 1).equals(well ? MoneyBench.GOOD : MoneyBench.NONE) && Danger.profit(bank, -1).equals(MoneyBench.BAD));
            shown("...its profit this month", "bank/Its books", "PROFIT", Danger.profit(bank, bank.getNetIncome()));
        }
        change(() -> bank.setCash(cash));

        // The money from abroad.
        double[] flows = hot.toSaveArray();
        change(() -> hot.setStockForTest(0));
        String none = Danger.foreignFunding(hot, fx);
        double line = fx.getReserves() / CapitalFlows.PANIC_BACKING;
        if (line > 0) {
            change(() -> hot.setStockForTest(line * .99));
            String covered = Danger.foreignFunding(hot, fx);
            change(() -> hot.setStockForTest(line * 1.01));
            line("money from abroad is red once the vault holds less against it than PANIC_BACKING", covered, MoneyBench.NONE, Danger.foreignFunding(hot, fx), MoneyBench.BAD);
        } else {
            change(() -> hot.setStockForTest(1));
            line("money from abroad with no vault against it is red", none, MoneyBench.NONE, Danger.foreignFunding(hot, fx), MoneyBench.BAD);
        }
        change(() -> hot.setStockForTest(0));
        change(() -> hot.startStopForTest("the fixture's"));
        line("...and while it is leaving", none, MoneyBench.NONE, Danger.foreignFunding(hot, fx), MoneyBench.BAD);
        change(() -> hot.restore(flows));
    }

    /** Slots of CentralBank.toSaveArray() and PriceIndex.toSaveArray(), asserted by the fixtures they cause. */
    static final int TREASURY = 1, CURRENCY = 4, MONTHS_SEEN = 4, YEAR = 5;

    /** A price index whose year's rise is this. */
    static void yearOf(PriceIndex px, double[] saved, double rise) {
        px.restore(saved);
        double[] to = saved.clone();
        int seen = (int) Math.round(saved[MONTHS_SEEN]);
        // The index itself is restruck by restore() from the month before; the month a year back is the next slot's.
        double index = saved[YEAR + Math.floorMod(seen - 1, PriceIndex.WINDOW)];
        to[YEAR + Math.floorMod(seen, PriceIndex.WINDOW)] = index / (1 + rise);
        px.restore(to);
    }

    /** The bank's equity at a cash, by the model: its equity now less what its cash is over it. */
    static double equityAt(Bank bank, double cash) { return bank.equity() - (bank.getCash() - cash); }

    /* ===== 6. one alert, once ===== */

    static void onceOnly() throws Exception {
        out.println("--- 6. the bank under its minimum: said once, where it is measured ---");
        Bank bank = g.getBank();
        double cash = bank.getCash();
        change(() -> bank.setCash(cash + .5 * bank.minimumEquity() - equityAt(bank, cash)));
        check("fixture: the bank is under its minimum", bank.payoutStance() == Bank.Payout.UNDER_MINIMUM, String.valueOf(bank.payoutStance()));
        for (String page : b.pages()) {
            if (!page.startsWith("central/") && !page.startsWith("trade/")) continue;
            b.open(page);
            check(page + " has no card of it", b.words().stream().noneMatch(w -> w.contains("under the minimum") || w.contains("under its minimum")), b.words().toString());
        }
        b.open("bank/Its books");
        check("Its books says it beside its gauge, on the capital's part", b.words().contains("UNDER ITS MINIMUM"), b.words().toString());
        out.println("--- 6. the bank failed: its rescue is whole where a door lands, and one line everywhere else ---");
        change(() -> bank.setCash(cash - 1.1 * equityAt(bank, cash)));
        check("fixture: the bank has failed", bank.isInsolvent() && bank.getBranches() > 0, String.valueOf(bank.equity()));
        for (String page : b.pages()) {
            if (!page.startsWith("bank")) continue;
            b.open(page);
            List<String> says = b.words();
            int cards = count(says, RESCUE), times = count(says, FAILED);
            check(page + (WHOLE.contains(page) ? " has the rescue's card, once" : " has the failure's line once and no card"),
                    times == 1 && cards == (WHOLE.contains(page) ? 1 : 0), times + " and " + cards + " of " + says);
            if (WHOLE.contains(page)) continue;
            check("...and the line is the door to the page with the card", b.press(FAILED) && "bank/Its books".equals(b.bankAt()) && count(b.words(), RESCUE) == 1, b.bankAt());
        }
        b.open("bank/Funding");
        check("the funding's legend has the capital under nothing, in red, in the panel", bank.equity() < 0 && b.inPanel() && b.tonesOf(MoneyBench.money(bank.equity())).contains(MoneyBench.BAD)
                && b.words().contains("Equity"), b.words().toString());
        for (String page : b.pages()) {
            if (!page.startsWith("central/") && !page.startsWith("trade/")) continue;
            b.open(page);
            check(page + " has neither", count(b.words(), RESCUE) + count(b.words(), FAILED) == 0, b.words().toString());
        }
        change(() -> bank.setCash(cash));
    }

    /** The pages that draw the bank's action cards whole, a word of the rescue's card alone, and the failure's title. */
    static final List<String> WHOLE = List.of("bank/Overview", "bank/Its books", "bank/Its books/statement");
    static final String RESCUE = "CURRENT REOPENING THRESHOLD", FAILED = "The bank has failed";

    static int count(List<String> words, String said) { return java.util.Collections.frequency(words, said); }

    /* ===== 7. kept ===== */

    static void kept(int expectedPages) throws Exception {
        out.println("--- 7. a page in the panel is kept, and equal to one built new ---");
        KeptBench bench = FollowBench.fx(() -> new KeptBench(g));
        FollowBench.fx(() -> {
            bench.narrow(true);
            bench.clock(false, null);
            bench.speed(0);
            return null;
        });
        List<KeptBench.Page> pages = FollowBench.fx(() -> {
            List<KeptBench.Page> all = new ArrayList<>();
            all.add(bench.central("the Bank's bond market", null));
            all.add(bench.bank());
            for (String p : KeptBench.bankPages()) all.add(bench.bank("the Bank's " + p, "in", p, false));
            // The central bank's Its books is drawn in both views (UX22): a central page leaves the switch where the page before it had it, so the Picture
            // comes right after the Bank's pages (each set to its Picture) and the Statement after the Bank's Its books as a statement.
            all.add(bench.central("the central bank's Its books", "Its books"));
            all.add(bench.bank("the Bank's Its books as a statement", "in", "Its books", true));
            for (String p : KeptBench.centralPages()) all.add(bench.central("the central bank's " + p + (p.equals("Its books") ? " as a statement" : ""), p));
            for (String p : KeptBench.tradePages()) all.add(bench.trade("Trade's " + p, p));
            List<Integer> partners = bench.tradePartners(1);
            if (!partners.isEmpty()) all.add(bench.tradeNation("a partner's page", partners.get(0)));
            return all;
        });
        check("every page of the two tabs is here (" + pages.size() + ")", pages.size() >= expectedPages);
        for (KeptBench.Page p : pages) {
            KeptCheck.arrive(bench, p);
            Object[] r = FollowBench.fx(() -> {
                // GDV2 (REV-GDV2 7): the month played is the page's own. Until the central bank first makes money, and first earns, its Money and
                // Profit parts on the Statement are a line of words each; the month it does replaces the line with the table, growth verified
                // part by part (growth()), every other node held to the nine in ten. On the batch's path that is the Money part at m56-57.
                Set<Node> before = bench.nodesOnPage();
                IncomeOpening income = incomeOpening(g, before), money = moneyOpening(g, before);
                KeptCheck.month(g);
                bench.drawKept(p);
                bench.passes();
                int[] month = bench.counts(p);
                Set<Node> drawn = bench.nodesOnPage();
                int growth = growth(g, income, money, drawn, month[0]) + growth(g, money, income, drawn, month[0]);
                bench.drawKept(p);
                bench.passes();
                int again = bench.counts(p)[0];
                java.util.Set<javafx.scene.Node> after = new java.util.HashSet<>(bench.nodesOnPage());
                after.removeAll(drawn);
                return new Object[] {again, month[0], month[1], KeptCheck.againstNew(bench, p), after.size(), growth};
            });
            check(p.name() + ": a redraw of the same month leaves every node of it, a month hands back nine in ten (" + r[2] + " of " + ((int) r[1] + (int) r[2]) + ")",
                    (int) r[0] == 0 && (int) r[4] == 0 && (int) r[5] <= (int) r[1] && ((int) r[1] - (int) r[5]) * 10L <= (int) r[1] - (int) r[5] + (int) r[2],
                    r[0] + " made again, " + r[4] + " other, " + r[1] + " made by the month, " + r[5] + " required first-income and first-money nodes");
            check("...and it is equal to the page built new", r[3] == null, String.valueOf(r[3]));
        }
        // The panel and the wide page share no node: there and back, equal to one built new.
        for (KeptBench.Page p : pages) {
            KeptCheck.arrive(bench, p);
            String differs = FollowBench.fx(() -> {
                bench.narrow(false);
                bench.drawKept(p);
                bench.passes();
                String wide = KeptCheck.againstNew(bench, p);
                bench.narrow(true);
                bench.drawKept(p);
                bench.passes();
                String panel = KeptCheck.againstNew(bench, p);
                return wide != null ? "wide: " + wide : panel;
            });
            check(p.name() + ": wide and back in the panel, equal to one built new", differs == null, differs);
        }
        comesAndGoes(bench);
        firstIncome();
        firstMoney();
    }

    /** Only a genuinely empty summary can retire when its first real statement arrives: the income's, or (GDV2) the money's. */
    record IncomeOpening(boolean money, Set<Node> before, Set<Node> summary, Node part) {}

    static SectorStatements.Table centralIncome(Game city) {
        return CentralBankStatements.income(city.getCentralBank(), city.getForeignAccounts().getVaultInterest());
    }

    static boolean earnsOrPays(SectorStatements.Table t) {
        return either(t, CentralBankStatements.I_INCOME) || either(t, CentralBankStatements.I_EXPENSE) || either(t, CentralBankStatements.I_PROFIT);
    }

    /** Whether the central bank made or retired money this month or last: CentralBankScreen draws its Money part whole then, a line of words otherwise. */
    static boolean madeOrDestroyed(Game city) {
        SectorStatements.Table t = CentralBankStatements.money(city.getCentralBank());
        return either(t, CentralBankStatements.M_MADE) || either(t, CentralBankStatements.M_DESTROYED) || either(t, CentralBankStatements.M_REST);
    }

    static boolean under(Node node, Node ancestor) {
        for (Node n = node; n != null; n = n.getParent()) if (n == ancestor) return true;
        return false;
    }

    static List<Node> subtree(Node root) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(root);
        if (root instanceof Parent p) for (Node child : p.getChildrenUnmodifiable()) nodes.addAll(subtree(child));
        return nodes;
    }

    static List<String> words(Node root) {
        return subtree(root).stream().filter(n -> n instanceof Labeled).map(n -> ((Labeled) n).getText()).toList();
    }

    static IncomeOpening incomeOpening(Game city, Set<Node> nodes) {
        return opening(city, nodes, false);
    }

    /** The Money part's line of words, "No money created or retired in either month", on the Statement, as incomeOpening() has the Profit part's (GDV2). */
    static IncomeOpening moneyOpening(Game city, Set<Node> nodes) {
        return opening(city, nodes, true);
    }

    static IncomeOpening opening(Game city, Set<Node> nodes, boolean money) {
        if (money ? madeOrDestroyed(city) : earnsOrPays(centralIncome(city))) return null;
        // A central-bank sheet row identifies the actual Statement; an empty sentence on another screen cannot opt in.
        if (nodes.stream().noneMatch(n -> CentralBankStatements.S_ASSETS.equals(n.getProperties().get("statement.row")))) return null;
        for (Node n : nodes) if (n instanceof Labeled l && (money ? l.getText().equals("No money created or retired in either month")
                : l.getText().equals("No income or expenses yet") || l.getText().equals("No income or expenses in either month"))) {
            // folded(): the sentence's box, inside the summary's column; its parent is the retained profit (or money) part.
            Node summary = n.getParent().getParent();
            return new IncomeOpening(money, Set.copyOf(nodes), nodes.stream().filter(x -> under(x, summary)).collect(java.util.stream.Collectors.toSet()), summary.getParent());
        }
        return null;
    }

    /** The money table as the Statement draws it, in the city's unit (CentralBankScreen.moneyTable()). */
    static SectorStatements.Table centralMoney(Game city) {
        return CentralBankStatements.money(city.getCentralBank(), city.getDenomination().getUnit());
    }

    /** A cent, in thousands: the money table's footing to the M0 it closes on, whose figures run to the city's millions. */
    static final double MONEY_CENT = 0.00001;

    static boolean near(double a, double b) {
        return Math.abs(a - b) <= MONEY_CENT;
    }

    /** A larger, required statement is growth, not discarded rows. Every other month keeps the original 90% test.
     * The only allowance is new nodes inside the verified income part; every old node outside its retired summary
     * must survive. The ordinary money rows/ratios remain in the original denominator, and no node is preallocated. */
    static int incomeGrowth(Game city, IncomeOpening opening, Set<Node> after, int made) {
        return growth(city, opening, null, after, made);
    }

    /** Whether the opening's part has its table this month: the summary it opened on retires. */
    static boolean arrived(Game city, IncomeOpening opening) {
        return opening != null && (opening.money() ? madeOrDestroyed(city) : earnsOrPays(centralIncome(city)));
    }

    /**
     * incomeGrowth() for either part (GDV2, REV-GDV2 7): the part's new table verified row by row, figure by figure and to its footing, and
     * every prior node kept but the summaries that retired this month - its own, and the other part's when that one's table came the same month.
     */
    static int growth(Game city, IncomeOpening opening, IncomeOpening other, Set<Node> after, int made) {
        if (!arrived(city, opening)) return 0;
        boolean money = opening.money();
        String first = money ? "first money" : "first income", kind = money ? "money" : "income";
        SectorStatements.Table t = money ? centralMoney(city) : centralIncome(city);
        Set<Node> retiring = arrived(city, other) ? other.summary() : Set.of();
        boolean retained = after.contains(opening.part()) && opening.before().stream()
                .filter(n -> !opening.summary().contains(n) && !retiring.contains(n)).allMatch(after::contains);
        check(first + " keeps every prior node outside its retired nothing-summary", retained);
        boolean reusedInside = opening.summary().stream().filter(after::contains).allMatch(n -> under(n, opening.part()));
        check("old summary nodes retire or are reused inside the real " + kind + " statement", reusedInside);
        List<Node> part = after.stream().filter(n -> under(n, opening.part())).toList();
        List<String> said = words(opening.part());
        boolean title = said.contains(t.title()) && said.stream().noneMatch(s -> s.startsWith(money ? "No money created" : "No income or expenses"));
        check(first + " replaces the summary with the actual statement title", title);
        List<String> expected = new ArrayList<>(), drawn = new ArrayList<>();
        boolean figures = true;
        for (Node n : subtree(opening.part())) if (n.getProperties().get("statement.row") instanceof String id) drawn.add(id);
        for (SectorStatements.Row row : t.rows()) {
            boolean plain = row.kind() == SectorStatements.Kind.LINE || row.kind() == SectorStatements.Kind.MEMO;
            boolean nil = plain && row.showFrom() <= 0 && MoneyBench.figure(t, row.now()).equals("-")
                    && (!t.thenKnown() || MoneyBench.figure(t, row.then()).equals("-"));
            if (!row.shown() || nil) continue;
            expected.add(row.id());
            Node drawnRow = part.stream().filter(n -> row.id().equals(n.getProperties().get("statement.row"))).findFirst().orElse(null);
            if (drawnRow == null) { figures = false; continue; }
            List<String> rowWords = words(drawnRow);
            int at = rowWords.indexOf(expectedCaption(row));
            if (row.kind() != SectorStatements.Kind.HEAD) figures &= at >= 0 && at + 2 < rowWords.size()
                    && rowWords.get(at + 1).equals(MoneyBench.figure(t, row.now()))
                    && rowWords.get(at + 2).equals(MoneyBench.figure(t, t.thenKnown() ? row.then() : Double.NaN));
        }
        boolean rows = drawn.equals(expected);
        check(first + " draws every required row in order, with none suppressed", rows, drawn + " expected " + expected);
        check(first + " draws every required current and comparison figure", figures);
        boolean footing;
        if (money) {
            CentralBank cb = city.getCentralBank();
            footing = near(t.now(CentralBankStatements.M_MADE), cb.thisMonth(CentralBank.Line.ISSUED))
                    && near(-t.now(CentralBankStatements.M_DESTROYED), cb.thisMonth(CentralBank.Line.RETIRED))
                    && near(t.now(CentralBankStatements.M_MADE) + t.now(CentralBankStatements.M_DESTROYED), t.now(CentralBankStatements.M_MOVED))
                    && near(t.now(CentralBankStatements.M_OPENED) + t.now(CentralBankStatements.M_MOVED) + t.now(CentralBankStatements.M_REST),
                            t.now(CentralBankStatements.M_CLOSED))
                    && near(t.now(CentralBankStatements.M_CLOSED), cb.m0());
            check("first money's statement foots: made less destroyed is M0 moved, and the month's opening, moved and rest close on M0 itself", footing,
                    String.format("made %.6f, destroyed %.6f, moved %.6f, opened %.6f, rest %.6f, closed %.6f, M0 %.6f",
                            t.now(CentralBankStatements.M_MADE), t.now(CentralBankStatements.M_DESTROYED), t.now(CentralBankStatements.M_MOVED),
                            t.now(CentralBankStatements.M_OPENED), t.now(CentralBankStatements.M_REST), t.now(CentralBankStatements.M_CLOSED), cb.m0()));
        } else {
            footing = Math.abs(t.now(CentralBankStatements.I_INCOME) + t.now(CentralBankStatements.I_EXPENSE)
                    - t.now(CentralBankStatements.I_PROFIT)) < SAME
                    && Math.abs(t.now(CentralBankStatements.I_PROFIT) - city.getCentralBank().getStruckProfit()) < SAME;
            check("first income's statement foots to the actual booked profit", footing);
        }
        int growth = (int) part.stream().filter(n -> !opening.before().contains(n)).count();
        boolean bounded = growth >= 0 && growth <= made;
        check("new " + kind + " nodes reconcile with the pool's actual month-new count", bounded, growth + " " + kind + " nodes, " + made + " pool nodes");
        out.println("  " + first.replace(' ', '-') + " growth: " + opening.before().size() + " prior, " + after.size() + " now, "
                + opening.before().stream().filter(after::contains).count() + " retained, " + growth + " new " + kind + " nodes");
        return retained && reusedInside && title && rows && figures && footing && bounded ? growth : 0;
    }

    /** Isolated central-bank unit fixture with supplied collateral and native funded/collected bookings.
     * It proves the UI transition, not whole-Game collateral; the unchanged played path above supplies that integration. */
    static void firstIncome() throws Exception {
        out.println("--- first income is necessary growth, while existing statement nodes stay ---");
        FollowBench.fx(() -> {
            Game city = new Game(GameFiles.scratch("moneypages-first-income"));
            CentralBank cb = city.getCentralBank();
            cb.setWindowCapacity(() -> 100.0); // This isolated window's supplied collateral; no simulation or model dial is changed.
            cb.settleWindow(cb.getWindowCapacity() / 2);
            double reserves = cb.getReserves(), m0 = cb.m0();
            check("first-income fixture has funded window principal and no income yet", cb.getAdvancesToBank() > 0
                    && reserves > 0 && !earnsOrPays(centralIncome(city)));
            KeptBench bench = new KeptBench(city);
            bench.narrow(true); bench.clock(false, null); bench.speed(0); bench.bankPickView(true);
            KeptBench.Page page = bench.central("the native first-income statement", "Its books");
            bench.home(page); bench.drawKept(page); bench.passes();
            IncomeOpening opening = incomeOpening(city, bench.nodesOnPage());
            check("first-income fixture actually starts on the nothing-earned summary", opening != null);
            double bill = reserves / 100, paid = cb.chargeWindow(bill);
            cb.closeMonth();
            check("the native window bill was collected and struck as real income", paid == bill && paid > 0
                    && cb.thisMonth(CentralBank.Line.WINDOW_INTEREST) == paid && cb.getStruckProfit() == paid);
            check("collected interest retires that money and leaves principal unchanged", Math.abs(cb.getReserves() - (reserves - paid)) < SAME
                    && Math.abs(cb.m0() - (m0 - paid)) < SAME && cb.getAdvancesToBank() == cb.getWindowCapacity() / 2);
            bench.drawKept(page); bench.passes();
            int[] counts = bench.counts(page);
            int growth = incomeGrowth(city, opening, bench.nodesOnPage(), counts[0]);
            check("first-income fixture causes the original growth denominator to fail", counts[0] * 10L > counts[0] + counts[1], counts[0] + " new, " + counts[1] + " kept");
            check("first income keeps the original nine-in-ten law on all ordinary content", growth > 0
                    && (counts[0] - growth) * 10L <= counts[0] - growth + counts[1]);
            Set<Node> before = bench.nodesOnPage();
            bench.drawKept(page); bench.passes();
            check("first-income same-month redraw keeps every node exactly", bench.counts(page)[0] == 0 && before.equals(bench.nodesOnPage()));
            return null;
        });
    }

    /** Lends at the window in a month two back, so the sheet holds an advance while neither month made or retired money and nothing was earned. */
    static final double FIRST_MONEY_LENT = 50, FIRST_MONEY_MORE = 25;

    /**
     * THE FIRST MONEY, APART FROM THE PATH (GDV2, REV-GDV2 7): an isolated central bank that lent at the window two months back - an advance on
     * its sheet, both its Money and Profit parts lines of words - then lends more and bills the window in one month. Both parts' tables arrive
     * in the one redraw: each verified (growth()), each the other's summary allowed to retire, all else held to the nine in ten.
     */
    static void firstMoney() throws Exception {
        out.println("--- the first money made, with the first income, is growth, while existing statement nodes stay ---");
        FollowBench.fx(() -> {
            Game city = new Game(GameFiles.scratch("moneypages-first-money"));
            CentralBank cb = city.getCentralBank();
            cb.setWindowCapacity(() -> 100.0); // This isolated window's supplied collateral; no simulation or model dial is changed.
            cb.settleWindow(FIRST_MONEY_LENT);
            cb.closeMonth();
            for (int k = 0; k < 2; k++) {
                cb.startMonth();
                cb.closeMonth();
            }
            check("first-money fixture: an advance on the sheet, no money made or retired in either month, nothing earned",
                    cb.getAdvancesToBank() == FIRST_MONEY_LENT && !madeOrDestroyed(city) && !earnsOrPays(centralIncome(city)));
            KeptBench bench = new KeptBench(city);
            bench.narrow(true); bench.clock(false, null); bench.speed(0); bench.bankPickView(true);
            KeptBench.Page page = bench.central("the native first-money statement", "Its books");
            bench.home(page); bench.drawKept(page); bench.passes();
            Set<Node> before = bench.nodesOnPage();
            IncomeOpening money = moneyOpening(city, before), income = incomeOpening(city, before);
            check("first-money fixture actually starts on both lines of words, Money's and Profit's", money != null && income != null);
            cb.startMonth();
            cb.settleWindow(FIRST_MONEY_LENT + FIRST_MONEY_MORE);
            double paid = cb.chargeWindow(cb.getReserves() / 100);
            cb.closeMonth();
            check("the month made money and retired some, and earned", cb.thisMonth(CentralBank.Line.ISSUED) > 0 && paid > 0
                    && madeOrDestroyed(city) && earnsOrPays(centralIncome(city)));
            bench.drawKept(page); bench.passes();
            int[] counts = bench.counts(page);
            Set<Node> after = bench.nodesOnPage();
            int growth = growth(city, money, income, after, counts[0]) + growth(city, income, money, after, counts[0]);
            check("first-money fixture causes the original growth denominator to fail", counts[0] * 10L > counts[0] + counts[1], counts[0] + " new, " + counts[1] + " kept");
            check("first money keeps the original nine-in-ten law on all ordinary content, both tables' nodes no more than the month made", growth > 0
                    && growth <= counts[0] && (counts[0] - growth) * 10L <= counts[0] - growth + counts[1], growth + " required, " + counts[0] + " new, " + counts[1] + " kept");
            Set<Node> drawn = bench.nodesOnPage();
            bench.drawKept(page); bench.passes();
            check("first-money same-month redraw keeps every node exactly", bench.counts(page)[0] == 0 && drawn.equals(bench.nodesOnPage()));
            return null;
        });
    }

    /** A nation nothing was traded with, then something, then nothing again: its card and its line are scopes of their own. */
    static void comesAndGoes(KeptBench bench) throws Exception {
        PartnerTrade record = g.partnerTradeForTest();
        int nation = stranger();
        check("fixture: a nation nothing was traded with", nation > 0);
        KeptBench.Page page = FollowBench.fx(() -> bench.tradeNation("that nation's page", nation));
        KeptCheck.arrive(bench, page);
        List<PartnerTrade.Table> was = record.snapshot().history();
        List<PartnerTrade.Table> more = new ArrayList<>(was);
        more.add(new PartnerTrade.Table(Nations.yearOf(g.getMonth()) - 1, List.of(new PartnerTrade.Cell(Good.values()[0], nation, 1, 0, 1000, 0))));
        for (boolean some : new boolean[] {true, false, true, false}) {
            String differs = FollowBench.fx(() -> {
                record.restoreHistory(some ? more : was);
                bench.drawKept(page);
                bench.passes();
                return KeptCheck.againstNew(bench, page);
            });
            check("a nation's page, " + (some ? "something traded with it" : "nothing again") + ": equal to one built new", differs == null, differs);
        }
    }

    static int stranger() throws Exception {
        for (int n = 1; n <= g.getNations().count(); n++) {
            PartnersView.Page p = PartnersView.nation(g, n);
            if (p != null && p.monthSold() + p.monthBought() + p.yearSold() + p.yearBought() == 0 && p.goods().isEmpty()
                    && p.years().stream().allMatch(y -> y.valueOut() + y.valueIn() == 0)) return n;
        }
        return 0;
    }

    /* ===== 10. the Bank's switch and the bond market (UX22) ===== */

    /**
     * 10. THE BANK'S SWITCH REACHES ITS THREE PLACES (UX22), in the panel and laid wide: the tab opens on the commercial bank, each
     * place pressed shows its own page, the switch keeps its choice through the month's redraw, the choice page of the two banks is gone,
     * the bond market (moved from Finances) lists every issue the game has with the figures Finances' Every issue had, a bond picked docks
     * its book in the panel, and Finances' hub line reaches the central bank's Money and the bond market.
     */
    static void switchPlaces() throws Exception {
        out.println("--- 10: the Bank's switch reaches its three places (UX22) ---");
        BondMarket market = g.getBondMarket();
        check("fixture: the town's businesses have bonds out", !market.getBonds().isEmpty(), String.valueOf(market.getBonds().size()));
        check("the Bank tab opens on the commercial bank", MoneyBench.COMMERCIAL.equals(b.tabOpensOn()), b.tabOpensOn());
        check("the choice page of the two banks is not a page of the tab any more", !b.pages().contains("bank"));
        check("Finances no longer lists Money or the bond market as areas", !KeptBench.financeAreas().contains("Money") && !KeptBench.financeAreas().contains("The bond market"),
                String.valueOf(KeptBench.financeAreas()));
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            b.open("bank/Lending");
            if (wide) b.wide();
            for (String place : MoneyBench.PLACES) check("the switch shows " + place + " on a page of the commercial bank" + form, b.words().contains(place), place);
            check("pressing the central bank shows its Overview" + form, b.pickPlace(MoneyBench.CENTRAL) && "central/Overview".equals(b.bankAt()), b.bankAt());
            for (String place : MoneyBench.PLACES) check("...with the switch on show: " + place + form, b.words().contains(place), place);
            check("pressing the bond market shows it" + form, b.pickPlace(MoneyBench.BONDS) && "bonds".equals(b.bankAt()) && b.words().contains("WHO HOLDS THEM"), b.bankAt());
            check("...and the switch keeps its choice through the month's redraw" + form, monthKeeps(), b.bankAt());
            check("pressing the commercial bank shows its Overview" + form, b.pickPlace(MoneyBench.COMMERCIAL) && "bank/Overview".equals(b.bankAt()), b.bankAt());
            for (String place : MoneyBench.PLACES) {
                b.pickPlace(place);
                check("no card of the two banks' choice is on " + place + form, !b.words().contains("Open the commercial bank") && !b.words().contains("Open the central bank"));
            }

            // The bond market: Finances' Every issue's head and issues, where they are now.
            b.pickPlace(MoneyBench.BONDS);
            String name = "the bond market" + form;
            check(name + ": OUTSTANDING is what the businesses owe on their bonds", MoneyBench.money(market.totalFace()).equals(b.figure("OUTSTANDING")), b.figure("OUTSTANDING"));
            check(name + ": ISSUERS is the businesses with a bond out", String.valueOf(market.byIssuer().size()).equals(b.figure("ISSUERS")), b.figure("ISSUERS"));
            check(name + ": AVERAGE COUPON is the market's, by face", MoneyBench.pct2(market.averageCoupon()).equals(b.figure("AVERAGE COUPON")), b.figure("AVERAGE COUPON"));
            // The panel says its largest issuers in lines; the wide page's table of every issue has a row for each business and each bond, so it is read by its rows (FinancesBench.tables(), as Finances' check read them).
            List<String> said = wide ? rows(table()) : b.words();
            List<String> issuers = b.issuers();
            int named = wide ? issuers.size() : Math.min(issuers.size(), 6);
            boolean every = true;
            for (int i = 0; i < named; i++) every &= said.contains(wide ? "bonds:" + issuers.get(i) : issuers.get(i));
            check(name + ": " + (wide ? "every business with a bond" : "the largest issuers") + " is listed (" + named + ")", every, String.valueOf(issuers));
            if (wide) {
                b.desk().press("By due date");
                check(name + ": 'By due date' lists every bond", rows(table()).containsAll(bondRows()), rows(table()).size() + " rows of " + bondRows().size());
                b.desk().press("By business");
            }
            // A bond picked: its book is docked in the panel, and a card of the wide page's own column laid wide.
            int id = b.largestBond();
            b.pickBond(id);
            check(name + ": a bond picked shows its book" + (wide ? " in the page's own column, and docks nothing" : " docked beside the panel"),
                    wide ? b.docked() == null && b.words().contains(b.bondTitle(id)) : MoneyBench.BOND_DOCK.equals(b.docked()) && b.dockedWords().contains(b.bondTitle(id)),
                    b.docked() + " " + b.bondTitle(id));
            check(name + ": the bond picked stays picked through the month's redraw", monthKeeps() && (wide ? b.words().contains(b.bondTitle(id)) : b.dockedWords().contains(b.bondTitle(id))));

            // Finances' hub: its line says where Money and the bond market went, and its two doors land there.
            b.hub();
            check("Finances lists Money and the bond market under Bank pages" + form,
                    b.words().containsAll(List.of("Bank pages", "Bank › The central bank › Money", "Bank › The bond market")));
            check("...its Money door lands on the central bank's Its books, at its Money part" + form, b.press("Bank › The central bank › Money") && MoneyBench.BOOKS_PAGE.equals(b.bankAt()) && MoneyBench.CB_MONEY_PART.equals(b.centralPartLit()) && b.partInView(MoneyBench.CB_MONEY_PART), b.bankAt() + " " + b.centralPartLit() + " " + b.partInView(MoneyBench.CB_MONEY_PART));
            b.hub();
            check("...and its bond market door on the bond market" + form, b.press("Bank › The bond market") && "bonds".equals(b.bankAt()), b.bankAt());
            if (wide) b.panel();
        }
        moved();
    }

    /* ----- what Finances' Money and bond market pages were asserted to be, where they are now (moved from FinancesPanelCheck, UX22) ----- */

    static CorporateBond largest() {
        CorporateBond most = null;
        for (CorporateBond c : g.getBondMarket().getBonds()) if (most == null || c.face() > most.face()) most = c;
        return most;
    }

    static boolean same(double a, double c) { return Double.isNaN(a) && Double.isNaN(c) || Math.abs(a - c) <= SAME * Math.max(1, Math.max(Math.abs(a), Math.abs(c))); }

    static void close(String label, double a, double c) { check(label, same(a, c), a + " against " + c); }

    /** The widest table on the page on show: the issues' (the picker's, in the panel, is the only one). */
    static FinancesBench.Table table() throws Exception {
        FinancesBench.Table most = null;
        for (FinancesBench.Table t : b.desk().tables()) if (most == null || t.columns().size() > most.columns().size()) most = t;
        return most;
    }

    static FinancesBench.Line row(FinancesBench.Table t, String id) {
        if (t != null) for (FinancesBench.Line l : t.lines()) if (l.id().equals(id)) return l;
        return null;
    }

    /** The ids of a table's rows: "bonds:Retail" for a business, "bond:12" for a bond. */
    static List<String> rows(FinancesBench.Table t) {
        List<String> out = new ArrayList<>();
        if (t != null) for (FinancesBench.Line l : t.lines()) out.add(l.id());
        return out;
    }

    /** The row every bond has when the issues are laid by their due dates. */
    static List<String> bondRows() {
        List<String> out = new ArrayList<>();
        for (CorporateBond c : g.getBondMarket().getBonds()) out.add("bond:" + c.id());
        return out;
    }

    /** A column's rows sum to its totals row, and the totals row is the model's. */
    static void adds(String what, FinancesBench.Table t, String column, double model) {
        boolean there = t != null && t.total() != null && t.columns().contains(column);
        check(what + ": " + column + "'s rows sum to its total", there && same(t.sums().get(column), t.total().raw().get(column)),
                there ? t.sums().get(column) + " against " + t.total().raw().get(column) : "no such total");
        check(what + ": " + column + "'s total is the model's", there && same(t.total().raw().get(column), model), there ? t.total().raw().get(column) + " against " + model : "no such total");
    }

    /** The issues' table adds up to the market's own figures, a row each. */
    static void issues(String what, int rows) throws Exception {
        BondMarket m = g.getBondMarket();
        FinancesBench.Table t = table();
        adds(what, t, "face", m.totalFace());
        adds(what, t, "households", m.faceHeldByHouseholds());
        adds(what, t, "bank", m.faceHeldByBank());
        adds(what, t, "companies", m.faceHeldByCompanies());
        adds(what, t, "world", m.faceHeldByWorld());
        adds(what, t, "city", m.faceHeldByCity());
        check(what + ": a row each", t != null && t.rows() == rows, t == null ? "" : t.rows() + " of " + rows);
    }

    /** A figure is the model's, and the words it is drawn in are that figure's. */
    static void is(String page, FinancesBench.Head h, String id, double model, String words) {
        check(page + ": " + id + " is the model's", h != null && same(h.raw(), model), h == null ? "not drawn" : h.raw() + " against " + model);
        if (h != null && words != null) check(page + ": " + id + " is written as the model's figure is", h.shown().equals(words), h.shown() + " against " + words);
    }

    /** The bond market's page in the panel fits its width, and draws the four figures of its head. */
    static void bondFits(String what) throws Exception {
        List<String> faults = b.faults();
        check("fits: " + what, faults.isEmpty(), faults.size() + ": " + String.join("; ", faults.subList(0, Math.min(3, faults.size()))));
        int drawn = 0;
        for (String id : List.of("bonds.face", "bonds.share", "bonds.coupon", "bonds.issuers")) if (b.desk().bondsHead(id) != null) drawn++;
        check("every figure of its head is drawn: " + what, drawn == 4, drawn + " of 4");
    }

    /**
     * The figures of Finances' Money page, as the central bank's Money page draws them (M2, M0, what it holds, its equity, and the parts of
     * M2 it gained in UX22), and everything FinancesPanelCheck asserted of Finances' bond market pages: its four figures and a bond's book
     * (in the panel and wide), the issues' table adding up to the market, each headline its totals row's, the box that finds a bond and
     * Enter in it.
     */
    static void moved() throws Exception {
        out.println("--- 10: Finances' Money and bond market pages' figures, tables, boxes and book, where they are now (moved from FinancesPanelCheck) ---");
        BondMarket market = g.getBondMarket();
        CentralBank cb = g.getCentralBank();
        FinancesBench d = b.desk();
        CorporateBond open = largest(), small = null;
        for (CorporateBond c : market.getBonds()) if (small == null || c.face() < small.face()) small = c;
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            String money = "the central bank's Money" + form;
            b.open(MoneyBench.BOOKS_PAGE);
            if (wide) b.wide();
            check(money + ": M2 is written as the model's figure is", MoneyBench.money(g.getM2()).equals(b.figure("Money supply · M2")), b.figure("Money supply · M2"));
            check(money + ": M0 is written as the model's figure is", MoneyBench.money(cb.m0()).equals(b.figure("M0")), b.figure("M0"));
            check(money + ": its equity is written as the model's figure is", MoneyBench.money(cb.equity()).equals(b.figure("EQUITY")), b.figure("EQUITY"));
            check(money + ": what the households hold on deposit is the model's", MoneyBench.money(g.getHouseholdDeposits()).equals(b.figure("Households' deposits")), b.figure("Households' deposits"));
            check(money + ": what the businesses hold on deposit is the model's", MoneyBench.money(g.getSectorDeposits()).equals(b.figure("Businesses' deposits")), b.figure("Businesses' deposits"));
            check(money + ": the money from abroad on deposit is the model's", MoneyBench.money(g.getBank().getForeignDeposits()).equals(b.figure("Money from abroad on deposit")),
                    b.figure("Money from abroad on deposit"));
            check(money + ": M2 and M0 are a chart, as they were on Finances' Money page", b.words().contains("M2 AND M0"), b.words().toString());
            b.open("central/Overview");
            if (wide) b.wide();
            check(money.replace("Money", "Overview") + ": what it holds is written as the model's figure is", b.words().contains(MoneyBench.money(cb.totalAssets())), MoneyBench.money(cb.totalAssets()));

            b.open("bonds");
            if (wide) b.wide();
            String bonds = "the bond market" + form, book = "a bond's book" + form;
            is(bonds, d.bondsHead("bonds.face"), "bonds.face", market.totalFace(), Money.money(market.totalFace()));
            is(bonds, d.bondsHead("bonds.coupon"), "bonds.coupon", market.averageCoupon(), Money.pct2(market.averageCoupon()));
            is(bonds, d.bondsHead("bonds.issuers"), "bonds.issuers", market.byIssuer().size(), String.valueOf(market.byIssuer().size()));
            is(bonds, d.bondsHead("bonds.share"), "bonds.share", market.totalFace() / g.getEconomyManager().getBusinessDebtManager().getEverythingOwed(), null);
            b.pickBond(open.id());
            is(book, d.bookHead(open, "bond.face"), "bond.face", open.face(), Money.money(open.face()));
            List<String> said = new ArrayList<>(d.words());
            said.addAll(d.dockWords());
            check(book + ": bond.coupon is written on its card as the model's figure is", said.contains(Money.pct2(open.coupon()) + " a year, paid monthly"), Money.pct2(open.coupon()));
            is(book, d.bookHead(open, "bond.worth"), "bond.worth", market.modelPrice(open, g.getMonth()), null);
            is(book, d.bookHead(open, "bond.yield"), "bond.yield", market.modelYield(open, g.getMonth()), Money.pct2(market.modelYield(open, g.getMonth())));
            if (wide) b.panel();
        }

        // Each table adds up to its totals row, laid wide.
        b.open("bonds");
        b.wide();
        b.closeBook();
        issues("every issue, by business", market.byIssuer().size());
        BondMarket.Issuer many = null;
        for (BondMarket.Issuer i : market.byIssuer()) if (i.bonds() > 1) many = i;
        check("a business with several bonds has a row that opens", d.pressRow("bonds:" + many.issuer()));
        FinancesBench.Table opened = table();
        double inside = 0;
        int n = 0;
        for (FinancesBench.Line l : opened.lines()) if (l.inside()) {
            inside += l.raw().get("face");
            n++;
        }
        check("...its bonds are rows inside it, and come to what it owes", n == many.bonds() && same(inside, many.face()), n + " rows, " + inside + " against " + many.face());
        issues("every issue, a business open", market.byIssuer().size());
        d.pressRow("bonds:" + many.issuer());
        d.press("By due date");
        issues("every issue, by due date", market.getBonds().size());
        int was = 0;
        boolean ordered = true;
        for (FinancesBench.Line l : table().lines()) {
            CorporateBond c = market.bond(Integer.parseInt(l.id().substring("bond:".length())));
            ordered &= c.maturityMonth() >= was;
            was = c.maturityMonth();
        }
        check("by due date the rows stand in the order they fall due", ordered);
        d.press("By business");
        check("how the issues are laid is a setting", d.settings().containsAll(List.of("By business", "By due date")), d.settings().toString());

        // A headline equals the row it stands over.
        close("the bond market's OUTSTANDING is its totals row's", d.bondsHead("bonds.face").raw(), table().total().raw().get("face"));
        check("the bond market's ISSUERS is its rows", d.bondsHead("bonds.issuers").raw() == table().rows());
        d.press("By due date");
        FinancesBench.Line bond = row(table(), "bond:" + open.id());
        d.press("By business");
        b.pickBond(open.id());
        check("the largest bond has a row of the issues", bond != null);
        if (bond != null) {
            close("a bond's OWED is its row's", d.bookHead(open, "bond.face").raw(), bond.raw().get("face"));
            close("a bond's COUPON is its row's", open.coupon(), bond.raw().get("coupon"));
            close("a bond's WORTH is its row's", d.bookHead(open, "bond.worth").raw(), bond.raw().get("worth"));
            close("a bond's YIELD is its row's", d.bookHead(open, "bond.yield").raw(), bond.raw().get("yield"));
            close("a bond's LAST TRADED is its row's", d.bookHead(open, "bond.last").raw(), bond.raw().get("last"));
        }

        // Found, not scrolled for: a bond's number, a year it falls due, a coupon, in the issues' box wide and the panel's picker.
        b.open("bonds");
        b.wide();
        b.closeBook();
        String number = "#" + open.id();
        d.type(number);
        FinancesBench.Table t = table();
        check("a bond's number finds its row", row(t, "bond:" + open.id()) != null);
        int has = 0;
        for (CorporateBond c : market.getBonds()) if ((c.issuer() + " #" + c.id()).contains(number)) has++;
        check("...and only the rows that have it", t.rows() == has, t.rows() + " of " + has);
        check("...with no totals row, whose totals are the whole market's", t.total() == null);
        d.type("no business is called this");
        check("a search with no matching bond says so", d.says("No bonds match"));
        CorporateBond one = market.getBonds().get(0);
        int sold = CityCalendar.yearOf(one.issueMonth());
        check("fixture: a bond sold in a year it does not fall due in", CityCalendar.yearOf(one.maturityMonth()) != sold);
        for (boolean wide : new boolean[] {true, false}) {
            String page = wide ? "the issues' box" : "the panel's picker";
            b.open("bonds");
            if (wide) b.wide();
            b.closeBook();
            for (int year : new int[] {sold, CityCalendar.yearOf(one.maturityMonth())}) {
                int due = 0;
                for (CorporateBond c : market.getBonds()) if (CityCalendar.yearOf(c.maturityMonth()) == year) due++;
                d.type(String.valueOf(year));
                int got = d.tables().isEmpty() ? 0 : table().rows();
                check("\"" + year + "\" finds the bonds that fall due in it, " + page, got == due, got + " of " + due);
            }
            String coupon = Money.pct2(one.coupon());
            int likeIt = 0;
            for (CorporateBond c : market.getBonds()) if (Money.pct2(c.coupon()).contains(coupon)) likeIt++;
            d.type(coupon);
            int found = d.tables().isEmpty() ? 0 : table().rows();
            check("\"" + coupon + "\" finds the bonds of that coupon, " + page, found == likeIt, found + " of " + likeIt);
            d.type("");
            if (wide) {
                check("no words is the whole table again", table().rows() == market.byIssuer().size());
                d.type("#" + small.id());
                check("a bond typed in the box has a row, and its row opens its book", d.pressRow("bond:" + small.id()));
                check("...the figures over it that bond's", d.bookHead(small, "bond.face") != null && same(d.bookHead(small, "bond.face").raw(), small.face()));
                b.panel();
            }
        }
        check("in the panel the picker lists nothing until a word is typed", d.tables().isEmpty());
        d.type("#" + open.id());
        check("...and the bond asked for then", d.tables().size() == 1 && row(table(), "bond:" + open.id()) != null);
        check("...whose row opens its book there too", d.pressRow("bond:" + open.id()) && same(d.bookHead(open, "bond.face").raw(), open.face()));
        bondFits("a bond's book in the panel, one picked");

        // Enter in the box opens the first bond found, and on a found bond's row opens its book.
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            b.open("bonds");
            if (wide) b.wide();
            // The box finds every bond whose name has the number ("#1" is in "#11"): wide the table of every issue lays them by when they fall due, the
            // panel's picker the largest first, and Enter opens the first of them.
            d.type("#" + small.id());
            d.enterBox();
            CorporateBond first = null;
            for (CorporateBond c : market.getBonds()) {
                if (!(c.issuer() + " #" + c.id()).contains("#" + small.id())) continue;
                boolean earlier = first == null || c.maturityMonth() < first.maturityMonth() || c.maturityMonth() == first.maturityMonth() && c.id() < first.id();
                if (wide ? earlier : first == null || c.face() > first.face()) first = c;
            }
            check("Enter in the picker's box opens the first bond found" + form, d.bookHead(first, "bond.face") != null && same(d.bookHead(first, "bond.face").raw(), first.face()),
                    "asked \"" + b.asked() + "\", the first found #" + first.id() + ", docked " + b.docked());
            d.type("#" + open.id());
            check("a found bond's row opens its book on Enter" + form, d.enterRow("bond:" + open.id()) && same(d.bookHead(open, "bond.face").raw(), open.face()));
            if (wide) b.panel();
        }
    }

    /** A month stepped and the Bank still where it was: the redraw's check. */
    static boolean monthKeeps() throws Exception {
        String at = b.bankAt();
        month();
        return at.equals(b.bankAt());
    }

    /* ===== 11. the commercial bank's Overview and Lending (UX22) ===== */

    /**
     * 11. THE COMMERCIAL BANK'S OVERVIEW AND LENDING (UX22, mockups 7 and 8 of study UX19C), in the panel and laid wide: the Overview's verdict, four figures
     * and the ladder's rates are the model's; what to watch lines exactly what the model flags; its six doors open their pages; the trading desk is docked
     * beside the panel and a card of the wide page's own column; Lending's four figures are the model's, its rows every borrower, worst first, each with its
     * stage as the model has it and its leverage bar's lines at the model's two constants; a row pressed docks its card; and the switch "Its buildings lit"
     * lights exactly the buildings of the borrowers in stage 2 in amber and takes them off, with one borrower in stage 2 and with none.
     */
    static void overviewAndLending() throws Exception {
        out.println("--- 11: the commercial bank's Overview and Lending (UX22) ---");
        Bank bank = g.getBank();
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        double securities = bank.getSecurities();
        if (!b.inPanel()) b.panel();
        String staged = stagedSector();
        check("fixture: a sector has works on the map to put in stage 2", staged != null);
        if (staged == null) return;
        change(() -> bank.restoreSecurities(Math.abs(securities) > 1 ? securities : 10_000));
        check("fixture: the trading desk holds something, so the Overview has a desk to dock", Math.abs(bank.getSecurities()) > 1, String.valueOf(bank.getSecurities()));
        change(() -> bank.provide(java.util.Map.of(staged, new double[] {1_000_000, 500_000}), bank.getHouseholdAllowance(), bank.getHouseholdWatchedDebt()));
        check("fixture: " + staged + " is in stage 2, and no other borrower is", bank.getStage(staged) == 2 && stageTwo(bank).equals(java.util.Set.of(staged)), stageTwo(bank).toString());
        overview(bank);
        lendingRows(bank, credit, staged);
        mapByStage(bank, staged);
        change(() -> bank.restoreSecurities(securities));
        month();
    }

    /* ===== 12. the commercial bank's books ===== */

    /**
     * Profit, Balance sheet and Capital & owners are one page, Its books, with a switch Picture | Statement (UX22; mockups 11, 16 and 18): in
     * the panel and laid wide, each old name lands on its part, each jump chip does, the Picture draws the sheet as the model's Sankey with the
     * year ago docked, both capital ratios on the model's lines, and the Statement draws every row of bankIncome and bankSheet that the statement
     * keeps, and every row of both with "lines at nothing" open.
     */
    static void books() throws Exception {
        out.println("--- 12: the commercial bank's books are one page, Picture | Statement (UX22) ---");
        Bank bank = g.getBank();
        if (!b.inPanel()) b.panel();
        List<String> pages = b.pages();
        jumpSizes();
        check("Its books is one page of the Bank, in both views, and Profit, Balance sheet and Capital & owners are none", pages.contains("bank/Its books") && pages.contains("bank/Its books/statement")
                && pages.stream().noneMatch(p -> p.equals("bank/Profit") || p.equals("bank/Balance sheet") || p.equals("bank/Capital & owners")), pages.toString());
        check("fixture: the bank has a month behind it and a year of sheets, so both comparisons are on file", bank.knowsLastMonth() && bank.knowsYearAgo(),
                bank.knowsLastMonth() + " " + bank.knowsYearAgo());
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            b.panel();
            b.open("bank/Its books");
            if (wide) b.wide();
            booksLand(form);
            picture(bank, wide, form);
            b.panel();
            b.open("bank/Its books/statement");
            if (wide) b.wide();
            statements(bank, wide, form);
        }
        b.panel();
        kept(bank);
        month();
    }

    /** A chip must still put the same card under the top inset at the least window and a wide one, the city scaled as it is drawn (below 1280 px wide; WIN1 grew the least to 1280 x 720, so neither is now). */
    static void jumpSizes() throws Exception {
        double[] old = b.frame.window();
        FinancesBench desk = b.desk();
        for (double[] size : new double[][] {{LeastWindow.WIDE, LeastWindow.HIGH}, WINDOWS[0]}) {
            b.frame.size(size[0], size[1]);
            double[] actual = b.frame.window();
            String at = " at " + (int) size[0] + " x " + (int) size[1];
            check("fixture: window" + at, actual[0] == size[0] && actual[1] == size[1], java.util.Arrays.toString(actual));
            double scale = Math.min(1, size[0] / 1280);
            desk.open("finances-the-position-overview");
            for (int i : new int[] {1, 2}) {
                desk.scrollPage(0);
                String chip = FinancesBench.POSITION_CHIPS.get(i);
                check("Finances presses " + chip + at, desk.pressButton(chip));
                landing(false, FinancesBench.POSITION_CARDS.get(i), scale, at);
            }
            b.open("bank/Its books");
            for (int i : new int[] {1, 2}) {
                String chip = MoneyBench.PICTURE_JUMPS.get(i);
                check("Bank presses " + chip + at, b.pageChip(chip));
                landing(true, i == 1 ? MoneyBench.SHEET_PART : MoneyBench.CAPITAL_PART, scale, at);
            }
        }
        b.frame.size(old[0], old[1]);
    }

    static void landing(boolean bank, String part, double scale, String at) throws Exception {
        MoneyBench.Landing p = b.landing(bank, part);
        check((bank ? "Bank " : "Finances ") + part + " lands in view at its inset or the page limit" + at,
                Math.abs(p.scale() - scale) < .001 && p.offset() >= -1 && p.offset() < p.height()
                && Math.abs(p.offset() - p.expected()) < 2, p.toString());
    }

    /** Each old name lands on Its books at its part, from the Overview's doors and from a name opened by the screen's own door; each jump chip does too. */
    static void booksLand(String form) throws Exception {
        for (String old : new String[] {"Profit", "Balance sheet", "Capital & owners"}) {
            boolean wide = !b.inPanel();
            boolean sheet = "Balance sheet".equals(old);
            String title = sheet ? MoneyBench.STATEMENT_JUMPS.get(1) : old;
            b.open(sheet ? "bank/Overview/statement" : "bank/Overview");
            if (wide) b.wide();
            check("the Overview's door \"" + title + "\" lands on Its books at its part" + form, b.pressDoor(title) && "bank/Its books".equals(b.bankAt())
                    && b.partInView(MoneyBench.partOf(old)) && (!sheet || b.statementView() && MoneyBench.SHEET_PART.equals(b.partLit())),
                    b.bankAt() + " " + b.partInView(MoneyBench.partOf(old)));
            b.open("bank/Its books");
            if (wide) b.wide();
        }
        for (int i = 0; i < MoneyBench.PICTURE_JUMPS.size(); i++) {
            String part = List.of(MoneyBench.PROFIT_PART, MoneyBench.SHEET_PART, MoneyBench.CAPITAL_PART).get(i);
            check("the chip \"" + MoneyBench.PICTURE_JUMPS.get(i) + "\" jumps to its part and lights" + form, b.pageChip(MoneyBench.PICTURE_JUMPS.get(i)) && b.partInView(part)
                    && part.equals(b.partLit()), part + " " + b.partInView(part) + " " + b.partLit());
        }
    }

    /** The Picture: the waterfall, the sheet as the model's Sankey, the year ago, both capital ratios, its owners and its record. */
    static void picture(Bank bank, boolean wide, String form) throws Exception {
        b.open("bank/Its books");
        if (wide) b.wide();
        List<String> words = b.words();
        check("the Picture is on show, with the waterfall and the sheet's flow and no statement" + form, !b.statementView() && words.contains("PROFIT AND DISTRIBUTIONS")
                && words.contains("BALANCE SHEET") && b.rowIds().isEmpty(), words.toString());
        ham.citybuildersim.Sankey want = BankSheetFlow.of(SectorStatements.bankSheet(bank));
        List<ham.citybuildersim.Sankey> drawn = b.sankeys(false);
        check("the sheet is one Sankey" + form, drawn.size() >= 1 && !want.empty(), String.valueOf(drawn.size()));
        if (!drawn.isEmpty()) {
            ham.citybuildersim.Sankey got = drawn.get(0);
            boolean nodes = got.nodes().size() == want.nodes().size();
            for (ham.citybuildersim.Sankey.Node n : want.nodes()) nodes &= got.node(n.key()) != null && same(got.value(n.key()), want.value(n.key()));
            check("...it is BankSheetFlow.of the sheet: every node, and its figure" + form, nodes, got.nodes().size() + " nodes against " + want.nodes().size());
            close("...its bank node is the total of the assets" + form, got.value(BankSheetFlow.BANK), bank.sheet(Bank.Sheet.ASSETS));
            check("...and it is painted" + form, b.sankeyParts(false) > 0);
            String door = null;
            for (ham.citybuildersim.Sankey.Node n : got.nodes()) if (door == null && BankSheetFlow.LENDING_DOOR.equals(n.door()) && !n.key().equals(BankSheetFlow.LOANS)) door = n.key();
            if (door != null) {
                check("...a kind of loan opens Lending" + form, b.tapSankey(door) && "bank/Lending".equals(b.bankAt()), b.bankAt());
                b.open("bank/Its books");
                if (wide) b.wide();
            }
        }
        // The year ago: docked beside the panel, a card of the wide page's own row; empty (and said so) where it is not on file.
        ham.citybuildersim.Sankey before = BankSheetFlow.yearAgo(SectorStatements.bankSheet(bank));
        List<String> side = wide ? b.words() : b.dockedWords();
        if (wide) check("the wide page docks nothing, and draws the same cards in its own column" + form, b.docked() == null && side.contains("A YEAR AGO") && side.contains("RESCUES"), String.valueOf(b.docked()));
        else check("the panel docks the sheet a year ago, its owners and its record" + form, MoneyBench.BOOKS_DOCK.equals(b.docked()) && side.contains("A YEAR AGO")
                && side.contains("OWNERSHIP") && side.contains("RESOLUTION HISTORY") && !b.words().contains("A YEAR AGO"), b.docked() + " " + side);
        check("...a year ago is on file here, so it is the model's year ago and not an empty card" + form, !before.empty(), String.valueOf(before.empty()));
        SectorStatements.Table sheetNow = SectorStatements.bankSheet(bank);
        if (!before.empty() && wide) {
            // The flow is the wide page's card: the dock is 392 px, and SankeyPane keeps its labels apart from about 460.
            List<ham.citybuildersim.Sankey> then = b.sankeys(false);
            ham.citybuildersim.Sankey got = then.size() > 1 ? then.get(1) : null;
            boolean same = got != null && got.nodes().size() == before.nodes().size();
            if (got != null) for (ham.citybuildersim.Sankey.Node n : before.nodes()) same &= got.node(n.key()) != null && same(got.value(n.key()), before.value(n.key()));
            check("...it is BankSheetFlow.yearAgo of the sheet, every node and its figure" + form, same, String.valueOf(then.size()));
        }
        if (!before.empty()) {
            // The year ago's four lines are the statement's other column, docked in the panel and in the wide card.
            boolean says = true;
            for (String id : List.of(SectorStatements.BS_ASSETS, SectorStatements.sheetId(Bank.Sheet.FOREIGN_DEPOSITS), SectorStatements.sheetId(Bank.Sheet.DEPOSIT_FUNDING),
                    SectorStatements.sheetId(Bank.Sheet.BUSINESS_LOANS))) says &= side.contains(MoneyBench.money(sheetNow.then(id)));
            check("...and its lines say the statement's year ago: the bank, funded from abroad, funded at home, lent to the businesses" + form, says, side.toString());
        }
        if (!wide) check("the docked cards have no words cut short, over other words or past the dock's side" + form, b.dockFaults().isEmpty(), b.dockFaults().toString());
        if (!wide) check("the owners' share price and its order book's door are on the page, the dock being narrower than a chart" + form, b.words().contains("Order book · Bids and asks")
                && b.words().contains("SHARE PRICE"), b.words().toString());
        // Both capital ratios, on the model's lines.
        for (boolean leverage : new boolean[] {false, true}) {
            String name = leverage ? "leverage" : "risk-weighted";
            double[] lines = b.gaugeLines(leverage);
            double[] model = leverage ? new double[] {bank.leverageRatio(), bank.leverageMinimum(), bank.leverageTarget(), bank.leverageTop()}
                    : new double[] {bank.capitalRatio(), bank.capitalMinimum(), bank.capitalTarget(), bank.capitalTop()};
            boolean lent = leverage ? bank.exposure() > 0 : bank.getWeightedBook() > 0;
            check("the " + name + " ratio's gauge stands on the model's minimum, target and top" + form, (!lent || same(lines[0], model[0])) && same(lines[1], model[1])
                    && same(lines[2], model[2]) && same(lines[3], model[3]), java.util.Arrays.toString(lines) + " against " + java.util.Arrays.toString(model));
            String danger = leverage ? Danger.leverage(bank) : Danger.capital(bank);
            check("...its figure is on the page, and it is coloured by Danger where Danger says so" + form, b.words().contains(b.gaugeFigure(leverage))
                    && (danger.equals(MoneyBench.NONE) || b.tonesOf(b.gaugeFigure(leverage)).contains(danger)) && b.words().contains(b.gaugeKey(leverage)), b.gaugeFigure(leverage));
        }
    }

    /** The Statement: every row the statement keeps, each statement's comparison column, and every row with "lines at nothing" open. */
    static void statements(Bank bank, boolean wide, String form) throws Exception {
        b.open("bank/Its books/statement");
        if (wide) b.wide();
        List<String> said = b.words();
        check("the Statement is on show, with the statements' own jump chips" + form, b.statementView() && said.contains("Profit or loss") && said.contains("Financial position"), said.toString());
        // Each statement always draws the one comparison the model keeps for it, labelled as the model has it: last month's income, a year ago's sheet.
        // The column heads read "this month", then the comparison's word: the status strip says "this month" too, so the pair is what is looked for.
        int lastAt = -1, yearAt = -1;
        for (int i = 0; i + 1 < said.size(); i++) {
            if (!said.get(i).equals("this month")) continue;
            if (said.get(i + 1).equals(MoneyBench.LAST_MONTH) && lastAt < 0) lastAt = i;
            if (said.get(i + 1).equals(MoneyBench.A_YEAR_AGO) && yearAt < 0) yearAt = i;
        }
        check("the income statement's comparison column is headed \"" + MoneyBench.LAST_MONTH + "\", and the sheet's \"" + MoneyBench.A_YEAR_AGO + "\", the income statement first" + form,
                lastAt >= 0 && yearAt > lastAt, lastAt + " " + yearAt + " " + said);
        check("...each with its change where the page has the toolbar's, wide, and not in the panel" + form, said.contains("change") == wide, said.toString());
        SectorStatements.Table income = SectorStatements.bankIncome(bank), sheet = SectorStatements.bankSheet(bank);
        for (boolean isIncome : new boolean[] {true, false}) {
            SectorStatements.Table t = isIncome ? income : sheet;
            String which = (isIncome ? "the income statement against last month" : "the sheet against a year ago") + form;
            List<String> kept = b.statementRows(isIncome, false), every = b.statementRows(isIncome, true), drawn = b.rowIds();
            check("fixture: " + which + " keeps rows, and leaves some at nothing off", !kept.isEmpty() && kept.size() < every.size(), kept.size() + " of " + every.size());
            check(which + ": every row the statement keeps is drawn, found by its id", drawn.containsAll(kept), missing(kept, drawn));
            check("...and no row it leaves at nothing is" + form, every.stream().filter(id -> !kept.contains(id)).noneMatch(drawn::contains), String.valueOf(drawn));
            int wrong = 0, wrongThen = 0, wrongChange = 0;
            String first = "", firstThen = "", firstChange = "";
            for (String id : kept) {
                SectorStatements.Row r = t.row(id);
                List<String> words = b.rowWords(id);
                int at = words.indexOf(expectedCaption(r));
                if (r.kind() == SectorStatements.Kind.HEAD) continue;
                String now = MoneyBench.figure(t, r.now());
                if (!(at >= 0 && at + 1 < words.size() && words.get(at + 1).equals(now))) { wrong++; first = id + " " + words + " now " + now; }
                // The comparison column, always there: the row's then as the view writes it (not known reads as the view's dash).
                double then = t.thenKnown() ? r.then() : Double.NaN;
                String thenSaid = MoneyBench.figure(t, then);
                if (!(at >= 0 && at + 2 < words.size() && words.get(at + 2).equals(thenSaid))) { wrongThen++; firstThen = id + " " + words + " then " + thenSaid; }
                if (wide && Double.isFinite(then) && Double.isFinite(r.now())) {
                    String move = MoneyBench.figure(t, r.now() - then);
                    if (!(at >= 0 && at + 3 < words.size() && words.get(at + 3).equals(move))) { wrongChange++; firstChange = id + " " + words + " change " + move; }
                }
            }
            check("...each with today's figure as the view writes it: " + which, wrong == 0, wrong + " wrong, " + first);
            check("...and its comparison column equal to the row's then as the view writes it: " + which, wrongThen == 0, wrongThen + " wrong, " + firstThen);
            if (wide) check("...and its change, now less then: " + which, wrongChange == 0, wrongChange + " wrong, " + firstChange);
        }
        // The lines at nothing: closed they are off, open every row of both tables is drawn, and dimmed where it is at nothing.
        check("the lines at nothing are closed by default" + form, !b.nilOpen(MoneyBench.NIL_INCOME) && !b.nilOpen(MoneyBench.NIL_SHEET));
        check("both folds are pressed" + form, b.pressButton("Zero rows", 0) && b.pressButton("Zero rows", 1) && b.nilOpen(MoneyBench.NIL_INCOME) && b.nilOpen(MoneyBench.NIL_SHEET));
        List<String> drawn = b.rowIds();
        for (boolean isIncome : new boolean[] {true, false}) {
            List<String> every = b.statementRows(isIncome, true), kept = b.statementRows(isIncome, false);
            String which = (isIncome ? "the income statement" : "the sheet") + form;
            check("with lines at nothing open, every row of " + which + " is drawn, found by its id", drawn.containsAll(every), missing(every, drawn));
            String badDim = "";
            for (String id : every) {
                List<String> words = b.rowWords(id);
                boolean left = !kept.contains(id);
                if (words.isEmpty() || !words.get(0).equals(left ? String.valueOf(MoneyBench.AT_NOTHING) : "1.0")) badDim += (badDim.isEmpty() ? "" : "; ") + id + (left ? " left " : " kept ") + words;
            }
            check("...the ones it leaves off are dimmed, and the others are not: " + which, badDim.isEmpty(), badDim);
        }
        check("pressed again they close, and the rows at nothing go" + form, b.pressButton("Zero rows", 0) && b.pressButton("Zero rows", 1) && !b.nilOpen(MoneyBench.NIL_INCOME)
                && !b.nilOpen(MoneyBench.NIL_SHEET) && b.rowIds().size() < drawn.size(), b.rowIds().size() + " against " + drawn.size());
    }

    /** The ids of a list that a page does not draw, for a check's line. */
    static String missing(List<String> want, List<String> drawn) {
        List<String> gone = new ArrayList<>(want);
        gone.removeAll(drawn);
        return "missing " + gone;
    }

    /** The switch and the jump chips keep their choice through the clock's redraw, and a switch back draws the Picture again. */
    static void kept(Bank bank) throws Exception {
        b.open("bank/Its books");
        check("fixture: the switch is on the Picture", !b.statementView());
        b.pickView(true);
        check("the switch is pressed: the Statement", b.statementView() && "bank/Its books".equals(b.bankAt()) && !b.rowIds().isEmpty());
        b.pressButton("Zero rows", 0);
        month();
        check("a month's redraw keeps the switch on the Statement and the fold open", b.statementView()
                && b.nilOpen(MoneyBench.NIL_INCOME) && "bank/Its books".equals(b.bankAt()), b.statementView() + " " + b.nilOpen(MoneyBench.NIL_INCOME));
        b.pickView(false);
        check("...and pressing Picture draws the Picture again", !b.statementView() && b.rowIds().isEmpty() && b.words().contains("PROFIT AND DISTRIBUTIONS"));
        b.pageChip("The sheet");
        month();
        check("a month's redraw keeps the part last jumped to lit", MoneyBench.SHEET_PART.equals(b.partLit()));
    }

    /** The sectors in stage 2, by the model's own count. */
    static java.util.Set<String> stageTwo(Bank bank) {
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        for (String key : Sectors.KEYS) if (bank.getStage(key) == 2) out.add(key);
        return out;
    }

    /** The first sector of the registry with works standing on the map: one the map by credit stage can light. */
    static String stagedSector() {
        for (String key : Sectors.KEYS) {
            MapBuildings.Lit works = MapBuildings.works(g, g.getSectors().byKey(key));
            if (works != null && works.standing() > 0) return key;
        }
        return null;
    }

    /** The Overview: the verdict on the gauge, four figures, what to watch, six doors, the ladder, the desk. */
    static void overview(Bank bank) throws Exception {
        // The Overview's doors are six, by the names the pages had: Profit, Balance sheet and Capital & owners land on their part of Its books (UX22).
        List<String> doors = b.doors();
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            b.open("bank/Overview");
            if (wide) b.wide();
            List<String> words = b.words();
            check("the verdict is the model's own sentence" + form, words.contains(bank.status()), bank.status());
            check("...with the stance's chip" + form, words.contains(MoneyBench.stanceWord(bank)), MoneyBench.stanceWord(bank));
            check("...on the capital gauge, whose figure is the ratio that binds" + form, words.contains(MoneyBench.capital(bank)), MoneyBench.capital(bank));
            String key = "Minimum " + MoneyBench.share1(bank.bindingMinimum()) + " · Target " + MoneyBench.share1(bank.bindingTarget())
                    + " · Upper threshold " + MoneyBench.share1(bank.bindingTop());
            check("the overview shows all three binding thresholds" + form, words.contains(key), key);
            check("the four figures: PROFIT is the month's" + form, MoneyBench.money(bank.getNetIncome()).equals(b.figure("PROFIT")), b.figure("PROFIT"));
            check("...RETURN ON EQUITY is the year's" + form, MoneyBench.rate(bank.returnOnEquityOverYear()).equals(b.figure("RETURN ON EQUITY")), b.figure("RETURN ON EQUITY"));
            check("...LENT OUT is the book" + form, MoneyBench.money(bank.getBook()).equals(b.figure("LENT OUT")), b.figure("LENT OUT"));
            check("...DEPOSITS is what is banked with it" + form, MoneyBench.money(bank.getDeposits()).equals(b.figure("DEPOSITS")), b.figure("DEPOSITS"));
            check("the scorecard's other four are no figures of the page, their lines are what to watch" + form, !words.contains("NET INTEREST MARGIN") && !words.contains("COSTS")
                    && !words.contains("PROVISIONS") && !words.contains("LENDING CAPACITY") && words.contains("WHAT TO WATCH"));

            // What to watch lines a figure exactly when the model flags it, by the model's own lines.
            double lost = bank.provisionRateOverYear(), nim = bank.netInterestMarginOverYear(), costs = bank.costShareOverYear();
            boolean losses = lost > Bank.LOSS_WATCH * Bank.BASE_LOSS_RATE, margin = nim < 0, costly = Double.isNaN(costs) || costs > 1;
            check("what to watch has Provisions exactly when they are past " + Bank.LOSS_WATCH + " times the base rate" + form, words.contains("Provisions") == losses, MoneyBench.rate(lost));
            check("...Net interest margin exactly when it is under nothing" + form, words.contains("Net interest margin") == margin, MoneyBench.rate(nim));
            check("...and Costs exactly when they are more than it earns" + form, words.contains("Costs") == costly, String.valueOf(costs));
            check("...a flagged line is in its figure's colour" + form, !losses || b.tonesOf(MoneyBench.rate(lost)).contains(MoneyBench.WARN), b.tonesOf(MoneyBench.rate(lost)).toString());

            for (String page : doors) {
                b.open("bank/Overview");
                if (wide) b.wide();
                boolean sheet = "Balance sheet".equals(page);
                String title = sheet ? MoneyBench.PICTURE_JUMPS.get(1) : page;
                check("the door \"" + title + "\" opens its page" + form, b.pressDoor(title) && ("bank/" + MoneyBench.pageOf(page)).equals(b.bankAt())
                        && (!sheet || !b.statementView() && MoneyBench.SHEET_PART.equals(b.partLit()) && b.partInView(MoneyBench.SHEET_PART)), b.bankAt());
            }
            check("the six doors are the six pages behind it" + form, doors.size() == 6, doors.toString());
            b.open("bank/Overview");
            if (wide) b.wide();
            words = b.words();
            check("the Profit door says the month's profit" + form, words.contains(MoneyBench.money(bank.getNetIncome()) + " this month"));
            check("...the Lending door what is lent" + form, words.contains(MoneyBench.money(bank.getBook()) + " lent"));
            check("...and the Funding door what is deposited" + form, words.contains(MoneyBench.money(bank.getDeposits()) + " deposited"));

            Bank.Ladder ladder = bank.ladder(g.getDebtManager().getPolicyRate());
            check("the ladder's bars say the model's rates: the policy rate, a loan's money, prime and what savers get" + form, words.contains(MoneyBench.rate(ladder.policy()))
                    && words.contains(MoneyBench.rate(ladder.transfer())) && words.contains(MoneyBench.rate(ladder.prime())) && words.contains(MoneyBench.rate(ladder.savers())),
                    MoneyBench.rate(ladder.policy()) + " " + MoneyBench.rate(ladder.transfer()) + " " + MoneyBench.rate(ladder.prime()) + " " + MoneyBench.rate(ladder.savers()));

            // The trading desk: docked in the panel, a card of the page's own column wide.
            if (wide) {
                check("the trading desk is a card of the wide page's own column, and docks nothing", b.docked() == null && words.contains("TRADING DESK"), String.valueOf(b.docked()));
            } else {
                check("the trading desk is docked beside the panel, and is no card of the page", MoneyBench.OVERVIEW_DOCK.equals(b.docked()) && b.dockedWords().contains("TRADING DESK")
                        && !words.contains("TRADING DESK"), String.valueOf(b.docked()));
                check("...its figures are the model's: what it holds, this month, the re-mark", b.dockedWords().containsAll(List.of("HOLDINGS", "THIS MONTH", "REVALUATION"))
                        && b.dockedWords().contains(MoneyBench.money(bank.getSecurities())), b.dockedWords().toString());
            }
            b.open("bank/Its books");
            if (wide) b.wide();
            check("Its books has the desk as a door to the Overview, not as a card, and docks no desk" + form, b.words().contains("TRADING DESK") && !MoneyBench.OVERVIEW_DOCK.equals(b.docked())
                    && b.press("Open Overview") && "bank/Overview".equals(b.bankAt()), b.bankAt());
            if (wide) b.panel();
        }
    }

    /** Lending: four figures, a row a borrower worst first, the worst docked, a row pressed docks its card. */
    static void lendingRows(Bank bank, BusinessDebtManager credit, String staged) throws Exception {
        List<String> owing = new ArrayList<>();
        for (String key : Sectors.KEYS) {
            if (credit.getPrincipal(key) > 0 || credit.isBorrowingBlocked(key) || bank.getSectorAllowance(key) > 0 || bank.getWrittenOff(key) > 0) owing.add(key);
        }
        check("fixture: the borrower in stage 2 is one of the " + owing.size() + " the bank lists", owing.contains(staged), owing.toString());
        String stance = bank.lendingStance();
        String says = stance.contains(" - ") ? stance.substring(0, stance.indexOf(" - ")) : stance;
        String lends = Character.toUpperCase(says.charAt(0)) + says.substring(1).toLowerCase();
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            b.open("bank/Lending");
            b.unpick();
            if (wide) b.wide();
            check("Lending's four figures: PORTFOLIO is the book" + form, MoneyBench.money(bank.getBook()).equals(b.figure("PORTFOLIO")), b.figure("PORTFOLIO"));
            check("...ALLOWANCE is the allowance" + form, MoneyBench.money(bank.getAllowance()).equals(b.figure("ALLOWANCE")), b.figure("ALLOWANCE"));
            check("...PROVISIONS is the year's rate" + form, MoneyBench.rate(bank.provisionRateOverYear()).equals(b.figure("PROVISIONS")), b.figure("PROVISIONS"));
            check("...LOAN POLICY is the stance's word" + form, lends.equals(b.figure("LOAN POLICY")), b.figure("LOAN POLICY"));

            List<String> rows = b.borrowerRows();
            int shown = wide ? owing.size() : Math.min(owing.size(), MoneyBench.BORROWERS_LISTED);
            check("the rows are " + (wide ? "every borrower" : "the first " + shown + " of them, the rest folded") + form, rows.size() == shown && owing.containsAll(rows), rows + " of " + owing);
            check("...the worst first: stage 2, then shut out, then the most leveraged" + form, worstFirst(rows, bank, credit), rows.toString());
            check("...the borrower in stage 2 is the first row" + form, !rows.isEmpty() && staged.equals(rows.get(0)), rows.toString());
            for (String key : rows) {
                List<String> row = b.borrowerRow(key);
                String chip = credit.isBorrowingBlocked(key) ? "shut" : bank.getStage(key) == 2 ? String.format("stage 2 · %.0f%%", bank.getStageTwoShare(key) * 100) : "stage " + bank.getStage(key);
                check(key + "'s row has its stage as the model has it, \"" + chip + "\"" + form, row.contains(chip), row.toString());
                check("...what it pays and over prime, and what it owes the bank" + form, row.contains(MoneyBench.rate(credit.getRate(key)))
                        && row.contains(MoneyBench.pts(credit.getSpread(key)) + " on prime") && row.contains(MoneyBench.money(credit.getLoanPrincipal(key))), row.toString());
                double[] bar = b.leverageBar(key);
                double lev = credit.getLeverage(key);
                boolean lines = bar != null && Math.abs(bar[0] / bar[1] - Bank.SECTOR_WATCH_LEVERAGE / BusinessDebtManager.INSOLVENCY_TRIGGER) < .03;
                check("...its leverage bar's two lines stand at the watch line " + Bank.SECTOR_WATCH_LEVERAGE + " and the default point " + BusinessDebtManager.INSOLVENCY_TRIGGER + form, lines,
                        bar == null ? "no bar" : bar[0] / bar[1] + "");
                check("...and its fill ends at its leverage " + String.format("%.2f", lev) + form, bar != null && bar[2] * BusinessDebtManager.INSOLVENCY_TRIGGER / bar[1] <= lev + .05
                        && (lev >= 1.25 * BusinessDebtManager.INSOLVENCY_TRIGGER - 1e-9 || Math.abs(bar[2] * BusinessDebtManager.INSOLVENCY_TRIGGER / bar[1] - lev) < .05), bar == null ? "no bar" : bar[2] + "");
            }

            // The worst's card: docked beside the panel, a card beside the rows wide; a row pressed docks its own.
            String title = " · BANK DEBT";
            String worst = rows.get(0), other = rows.size() > 1 ? rows.get(1) : null;
            if (wide) {
                check("the worst borrower's card is in the page's own column, and docks nothing" + form, b.docked() == null && b.words().contains(worst.toUpperCase(java.util.Locale.ROOT) + title), b.docked() + " " + b.words().stream().filter(w -> w.contains("BANK DEBT")).toList());
            } else {
                check("the worst borrower's card is docked beside the panel" + form, MoneyBench.LENDING_DOCK.equals(b.docked()) && b.dockedWords().contains(worst.toUpperCase(java.util.Locale.ROOT) + title), String.valueOf(b.docked()));
                check("...its stage on a scale of three: sound, the share of its firms past the line, shut out" + form, b.dockedWords().containsAll(List.of("1 · Performing", "3 · Blocked",
                        String.format("2 · %.0f%% of firms", bank.getStageTwoShare(worst) * 100))), b.dockedWords().toString());
                check("...what is set aside for it, and its door to its sector" + form, b.dockedWords().contains(MoneyBench.full(bank.getSectorAllowance(worst))) && b.dockedWords().contains("Cash & debt"),
                        b.dockedWords().toString());
            }
            if (other != null) {
                check("a row pressed docks its card instead" + form, b.pressBorrower(other) && (wide ? b.words() : b.dockedWords()).contains(other.toUpperCase(java.util.Locale.ROOT) + title)
                        && !(wide ? b.words() : b.dockedWords()).contains(worst.toUpperCase(java.util.Locale.ROOT) + title), (wide ? b.words() : b.dockedWords()).toString());
                change(() -> { });
                check("...and it stays the one docked through a redraw" + form, (wide ? b.words() : b.dockedWords()).contains(other.toUpperCase(java.util.Locale.ROOT) + title));
            }
            if (wide) b.panel();
        }
    }

    /** Whether rows are in the order stage 2 first, then shut out, then the more leveraged. */
    static boolean worstFirst(List<String> rows, Bank bank, BusinessDebtManager credit) {
        for (int i = 0; i + 1 < rows.size(); i++) {
            String a = rows.get(i), c = rows.get(i + 1);
            if (bank.getStage(a) != bank.getStage(c)) {
                if (bank.getStage(a) < bank.getStage(c)) return false;
                continue;
            }
            if (credit.isBorrowingBlocked(a) != credit.isBorrowingBlocked(c)) {
                if (!credit.isBorrowingBlocked(a)) return false;
                continue;
            }
            if (credit.getLeverage(a) < credit.getLeverage(c) - SAME) return false;
        }
        return true;
    }

    /** The map by credit stage: the switch lights the stage-2 sectors' buildings in amber and puts them out; with none in stage 2 it lights nothing. */
    static void mapByStage(Bank bank, String staged) throws Exception {
        b.open("bank/Lending");
        check("the map is lit by nothing of Lending's until the switch is on", b.pageSet() == null && b.words().contains("Highlight stage 2 borrowers"));
        check("pressing \"Highlight stage 2 borrowers\" asks the map for a set", b.press("Highlight stage 2 borrowers") && b.pageSet() != null);
        MapBuildings.Lit set = b.pageSet();
        java.util.Set<String> two = stageTwo(bank);
        java.util.Set<Integer> want = new java.util.TreeSet<>(), sound = new java.util.TreeSet<>(), lit = new java.util.TreeSet<>();
        for (String key : Sectors.KEYS) {
            MapBuildings.Lit works = MapBuildings.works(g, g.getSectors().byKey(key));
            if (works != null) for (MapBuildings.Kind k : works.kinds()) (two.contains(key) ? want : sound).add(k.template().getId());
        }
        if (set != null) for (MapBuildings.Kind k : set.kinds()) lit.add(k.template().getId());
        check("...it lights exactly the buildings of the borrowers in stage 2 (" + two + "): all of theirs, none of the sound ones'", set != null && lit.equals(want) && sound.stream().noneMatch(set::has),
                lit + " against " + want);
        check("...in amber", set != null && MoneyBench.WARN.equals(set.tone()), set == null ? "none" : set.tone());
        check("...its title is the map by credit stage", set != null && MoneyBench.CREDIT_TITLE.equals(set.title()), set == null ? "none" : set.title());
        List<String> legend = b.legendWords();
        check("the legend says which sectors are lit and that the sound ones are not, and draws no stage 3 (the model has none)", legend.contains(MoneyBench.CREDIT_TITLE)
                && legend.contains("Stage 2 · " + String.join(", ", two)) && legend.contains("Stage 1 · Unmarked") && legend.stream().noneMatch(w -> w.startsWith("Stage 3") || w.startsWith("stage 3")),
                legend.toString());
        b.open("bank/Its books");
        check("another page of the bank lights nothing", b.pageSet() == null);
        b.open("bank/Lending");
        check("...and Lending lights it again, the switch kept", b.pageSet() != null);
        check("pressing the switch again puts the set out", b.press("Highlight stage 2 borrowers") && b.pageSet() == null && b.legendWords().isEmpty(), b.legendWords().toString());

        // With no borrower in stage 2 the switch has nothing to light, and says so.
        change(() -> bank.provide(java.util.Map.of(staged, new double[] {100_000, 1_000_000}), bank.getHouseholdAllowance(), bank.getHouseholdWatchedDebt()));
        check("fixture: no borrower is in stage 2", stageTwo(bank).isEmpty(), stageTwo(bank).toString());
        b.open("bank/Lending");
        check("with no borrower in stage 2 the switch lights nothing, and the page says so", b.press("Highlight stage 2 borrowers") && b.pageSet() == null && b.legendWords().isEmpty()
                && b.words().contains("No stage 2 borrowers"), b.words().toString());
        b.press("Highlight stage 2 borrowers");
        check("...and put out again it says what it would do", b.pageSet() == null && b.words().contains("Map off"));
        b.wide();
        check("wide the switch is not drawn: a page over the map lights nothing", !b.words().contains("Highlight stage 2 borrowers") && b.pageSet() == null);
        b.panel();
    }

    /* ===== 13. the central bank's Overview and its dials (UX22) ===== */

    /** What the page says on its Overview in the panel and wide: the words of the model's own figures, each looked for as the screen writes them. */
    static boolean says(List<String> words, String... these) {
        for (String w : these) if (!words.contains(w)) return false;
        return true;
    }

    /**
     * 13. THE CENTRAL BANK'S OVERVIEW AND ITS DIALS (UX22, mockups 12 and 13 of study UX19C), in the panel and laid wide. The Overview: the verdict
     * says inflation and the target as the model has them, in Danger.inflation's colour, at a danger and on target; four figures, its sheet and
     * month in three lines (its equity in Danger.equity's), six cells of what it sets with what it lends the city against its ceiling as the model's
     * getters have them, each a door to its dial; Money docked in the panel and a card of the wide page's own column; Inflation & trust is no page and
     * its door lands on the card. The dials: the verdict is the model's gap between the dial and its rule, the market's path says expectedDialIn() and
     * settledDial(), the regime is the model's and staging one then applying it changes the model as Policy's does, and currency reform previews
     * Game.afterReform() of every figure it shows at every factor on offer and confirms through the model's reformCurrency().
     */
    static void centralOverviewAndDials() throws Exception {
        out.println("--- 13: the central bank's Overview and its dials (UX22) ---");
        found(MONTHS);
        CentralBank cb = g.getCentralBank();
        DebtManager market = g.getDebtManager();
        PriceIndex px = g.getPriceIndex();
        Expectations e = g.getExpectations();
        ForeignAccounts fx = g.getForeignAccounts();
        double target = market.getInflationTarget();
        double[] prices = px.toSaveArray();
        check("fixture: a year of prices is known, so inflation and the target can be said", px.hasRate());
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            for (double off : new double[] {0, MoneyBench.over() + .005}) {
                change(() -> yearOf(px, prices, target + off));
                b.open("central/Overview");
                if (wide) b.wide();
                String[] v = b.verdict();
                List<String> words = b.words();
                String want = Danger.inflation(px, target);
                double rule = market.ruleRate(px.ruleInflation());
                String at = String.format(" at %+.1f points off", off * 100);
                check("the verdict says this year's inflation against the target as the model has them" + at + form, v[0].contains(MoneyBench.rate(Math.abs(px.inflation())))
                        && v[0].contains(DebtManager.targetWords(target)) && words.contains(v[0]), v[0]);
                check("...in Danger.inflation's colour: " + name(want) + at + form, Danger.NONE.equals(want) ? !b.tonesOf(v[0]).contains(MoneyBench.BAD) : b.tonesOf(v[0]).contains(want),
                        name(want) + " in " + b.tonesOf(v[0]));
                check("...and the gap in points is the tag" + at + form, v[2].equals(MoneyBench.pts(CentralBankStatements.inflationGap(px.inflation(), market))) && words.contains(v[2]), v[2]);
                check("...its sentence says the rule's rate, the dial and what people expect" + at + form, words.contains(v[3]) && v[3].contains(MoneyBench.rate(rule))
                        && v[3].contains(MoneyBench.pct2(market.getPolicyRate())) && v[3].contains(MoneyBench.rate(g.getExpectedInflation())), v[3]);
                check("the four figures say inflation, trust, the dial and the real rate" + at + form, words.contains(MoneyBench.rate(px.inflation())) && words.contains(MoneyBench.trust(e.getCredibility()))
                        && words.contains(MoneyBench.pct2(market.getPolicyRate())) && words.contains(MoneyBench.points(g.realPolicyRate())));
                check("...and every line the Inflation & trust page had stands on the card" + at + form, says(words, "Inflation target", "Gap (points)", "Expected annual inflation",
                        "Smoothed annual inflation", "Real rate", "Real rate vs world", MoneyBench.rate(e.getSmoothedInflation()),
                        MoneyBench.points(g.realRateDifferential())));
            }
            change(() -> px.restore(prices));
            b.open("central/Overview");
            if (wide) b.wide();
            List<String> words = b.words();
            String eq = Danger.equity(cb);
            String eqWords = "Equity " + MoneyBench.money(cb.equity()) + (cb.totalAssets() > 0 ? " · " + MoneyBench.share1(cb.equity() / cb.totalAssets()) + " of assets" : " · No assets");
            check("its sheet and its month are three lines: what it holds, what it owes and its month, each the model's" + form, says(words, "Assets", "Liabilities · M0", "Net profit",
                    MoneyBench.money(cb.totalAssets()), MoneyBench.money(cb.m0()), MoneyBench.moved(cb.getStruckProfit())), words.toString());
            check("...its equity is at its head, the model's" + form, words.contains(eqWords), eqWords);
            check("four doors for its other pages: its dials, its books and its history, each with its headline" + form, says(words, "The dials", "Its books", "History", "Policy rate",
                    "Total assets", "Latest month", CityCalendar.formatShort(g.getMonth())), words.toString());
            double[] poor = cb.toSaveArray().clone();
            poor[CURRENCY] += Math.max(0, cb.equity()) + 1000;
            Runnable back = put(cb, poor);
            b.open("central/Overview");
            if (wide) b.wide();
            String owed = "Equity " + MoneyBench.money(cb.equity()) + (cb.totalAssets() > 0 ? " · " + MoneyBench.share1(cb.equity() / cb.totalAssets()) + " of assets" : " · No assets");
            check("...an equity under nothing is red, by Danger.equity" + form, cb.equity() < 0 && MoneyBench.BAD.equals(Danger.equity(cb)) && b.tonesOf(owed).contains(MoneyBench.BAD), owed);
            change(back);
            check("...and over nothing it is not red" + form, Danger.equity(cb).equals(eq) && !b.tonesOf(eqWords).contains(MoneyBench.BAD));

            // The six cells say the model's values, what it lends the city against its ceiling as game's getters have them.
            b.open("central/Overview");
            if (wide) b.wide();
            words = b.words();
            check("the six cells: the rate, the target, how strictly, the term paper, what it lends the city and the currency" + form, says(words, "THE POLICY RATE", "INFLATION TARGET", "STRICTNESS", "BOND TARGET",
                    "ADVANCES", "CURRENCY", MoneyBench.pct2(market.getPolicyRate()), DebtManager.targetWords(target), market.getStrictness().words, MoneyBench.share(cb.getTargetShare()),
                    fx.getRegime().words), words.toString());
            String lends = MoneyBench.money(cb.getAdvancesToTreasury()) + " of " + MoneyBench.money(cb.ceiling());
            check("...it lends the city " + lends + " against its ceiling, " + MoneyBench.months(cb.getAdvancesCeilingMonths()) + " of revenue" + form,
                    says(words, lends, MoneyBench.months(cb.getAdvancesCeilingMonths()) + " of revenue"), lends);
            double[] lent = cb.toSaveArray().clone();
            lent[TREASURY] = Math.max(1, cb.trailingRevenue());
            double months = cb.getAdvancesCeilingMonths();
            Runnable unlent = put(cb, lent);
            change(() -> cb.setAdvancesCeilingMonths(0));
            b.open("central/Overview");
            if (wide) b.wide();
            String full = MoneyBench.money(cb.getAdvancesToTreasury()) + " of " + MoneyBench.money(cb.ceiling());
            check("...at its ceiling it is red, by Danger.advances" + form, cb.ceilingBound() && MoneyBench.BAD.equals(Danger.advances(cb)) && b.tonesOf(full).contains(MoneyBench.BAD), full);
            check("treasury advances are labelled separately from the amount" + form,
                    b.words().stream().anyMatch(s -> s.contains("Treasury advances " + MoneyBench.money(cb.getAdvancesToTreasury()))), full);
            change(unlent);
            change(() -> cb.setAdvancesCeilingMonths(months));
            for (String[] door : new String[][] {{"THE POLICY RATE", MoneyBench.RATE}, {"INFLATION TARGET", MoneyBench.TARGET}, {"STRICTNESS", MoneyBench.STRICT}, {"BOND TARGET", MoneyBench.HOLDINGS},
                    {"ADVANCES", MoneyBench.ADVANCES}, {"CURRENCY", MoneyBench.CURRENCY}}) {
                b.open("central/Overview");
                if (wide) b.wide();
                b.frame.pageButton(door[0]);
                check("the cell \"" + door[0] + "\" opens The dials at its dial" + form, MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(door[1]), b.bankAt() + ", " + b.dialWhere(door[1]));
            }

            // Money: docked in the panel, a card of the page's own column wide.
            b.open("central/Overview");
            if (wide) b.wide();
            words = b.words();
            SectorStatements.Table t = CentralBankStatements.money(cb);
            List<String> money = wide ? words : b.dockedWords();
            if (wide) check("Money is a card of the wide page's own column, and docks nothing", b.docked() == null && words.contains("MONEY"), String.valueOf(b.docked()));
            else check("Money is docked beside the panel, and is no card of the page", MoneyBench.CENTRAL_DOCK.equals(b.docked()) && b.dockedWords().contains("MONEY") && !words.contains("MONEY"), String.valueOf(b.docked()));
            check("...what the public holds, what it has made and the month's M0 moved are the model's" + form, says(money, MoneyBench.money(g.getM2()), MoneyBench.money(cb.m0()), MoneyBench.moved(cb.getM0Moved()),
                    "MONEY SUPPLY · M2", "M0 THIS MONTH"), money.toString());
            check("...M0 made and destroyed are the money statement's own" + form, says(money, "Made", "Destroyed", MoneyBench.moved(t.now(CentralBankStatements.M_MADE)),
                    MoneyBench.moved(t.now(CentralBankStatements.M_DESTROYED)),
                    "Since founding · Treasury advances " + MoneyBench.money(cb.getPrintedLifetime()) + " · Remitted " + MoneyBench.money(cb.getRemittedLifetime())), money.toString());
            check("...and the Money page itself stays, as the Money part of the central bank's Its books, one page of it" + form, KeptBench.centralPages().contains("Its books") && !KeptBench.centralPages().contains("Money") && b.pages().contains(MoneyBench.BOOKS_PAGE) && b.pages().contains(MoneyBench.STATEMENT));
            if (wide) b.panel();
        }

        // Inflation & trust is a card of the Overview and no page: its door lands on the card.
        out.println("--- 13: Inflation & trust is no page, and its door lands on the card ---");
        check("Inflation & trust is no page of the central bank", !KeptBench.centralPages().contains("Inflation & trust") && !b.pages().contains("central/Inflation & trust"), KeptBench.centralPages().toString());
        b.openCentral("Inflation & trust");
        check("a door by that name opens the Overview, a page there is", "central/Overview".equals(b.bankAt()), b.bankAt());
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            for (String figure : new String[] {"INFLATION", "TRUST"}) {
                b.open(MoneyBench.DIALS);
                if (wide) b.wide();
                // Wide, a figure that is a door says so with a chevron (limitCell()).
                b.frame.pageButton(wide ? figure + "  ›" : figure);
                check("the figure \"" + figure + "\" on another page lands on the Overview, with the card in view" + form, "central/Overview".equals(b.bankAt()) && b.dialInView(MoneyBench.INFLATION_CARD),
                        b.bankAt() + ", " + b.dialWhere(MoneyBench.INFLATION_CARD));
            }
            if (wide) b.panel();
        }

        out.println("--- 13: the dials, one home ---");
        ForeignAccounts.Regime now = fx.getRegime(), other = now == ForeignAccounts.Regime.FLOAT ? ForeignAccounts.Regime.LEAN : ForeignAccounts.Regime.FLOAT;
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            b.open(MoneyBench.DIALS);
            if (wide) b.wide();
            String[] v = b.dialsVerdict();
            List<String> words = b.words();
            double rule = market.ruleRate(px.ruleInflation());
            check("the verdict says who holds the dial and the rule's rate as the model has them" + form, v[0].startsWith(market.isAutopilot() ? "Automatic" : "Manual") && words.contains(v[0])
                    && v[2].equals(market.isAutopilot() ? "automatic" : "manual") && v[3].contains(MoneyBench.rate(rule)) && v[3].contains(MoneyBench.rate(Math.abs(px.inflation()))), v[0] + " | " + v[3]);
            check("...with every rate in the city on one line under it: the dial's own mark" + form, words.contains("dial " + MoneyBench.pct2(market.getPolicyRate())) && b.dialInView(MoneyBench.VERDICT), words.toString());
            // The market's path: where it expects the dial, as Finances' card said it.
            List<String> path = wide ? b.cardWords(MoneyBench.EXPECT) : b.dockedWords();
            if (wide) check("the market's path is a card of the wide page's own column, and docks nothing", b.docked() == null && !path.isEmpty(), String.valueOf(b.docked()));
            else check("the market's path is docked beside the panel, and is no card of the page", MoneyBench.DIALS_DOCK.equals(b.docked()) && !words.contains("EXPECTED POLICY RATE"), String.valueOf(b.docked()));
            check("...the dial today, in a year, in five and where it settles are the model's, the rule's rate and what that says" + form, says(path, "EXPECTED POLICY RATE", MoneyBench.pct2(market.getPolicyRate()),
                    MoneyBench.pct2(market.expectedDialIn(12)), MoneyBench.pct2(market.expectedDialIn(60)), MoneyBench.pct2(market.settledDial()), MoneyBench.pct2(market.ruleNow()),
                    MoneyBench.expectWords(market, g.getCredibility())), path.toString());
            check("the regime is the model's: the five ways, the one in force lit" + form, b.chips(MoneyBench.CURRENCY, null).contains("*" + now.words) && b.chips(MoneyBench.CURRENCY, null).size() == ForeignAccounts.Regime.values().length,
                    b.chips(MoneyBench.CURRENCY, null).toString());
            b.open(MoneyBench.DIALS);
            if (wide) b.wide();
            check("the jump chip \"Reform\" lands on the reform's row" + form, b.pageChip("Reform") && b.dialInView(MoneyBench.REFORM), b.dialWhere(MoneyBench.REFORM));
            check("...and \"The currency\" on the currency's" + form, b.pageChip("The currency") && b.dialInView(MoneyBench.CURRENCY), b.dialWhere(MoneyBench.CURRENCY));
            if (wide) b.panel();
        }

        // Staging a way for the currency and applying it changes the model as Policy's does (moved from section 3's, which stays), here on the dials.
        b.open(MoneyBench.DIALS);
        b.chip(MoneyBench.CURRENCY, null, other.words);
        check("on the dials, another way pressed is staged and moves nothing of the model's", fx.getRegime() == now && b.staged(MoneyBench.regimeKey()) != null
                && b.staged(MoneyBench.regimeKey()).intValue() == other.ordinal());
        check("...applied it is in force, lit, and nothing is staged", b.press(MoneyBench.CURRENCY, other == ForeignAccounts.Regime.LEAN ? "Lean against falls" : "Float the")
                && fx.getRegime() == other && b.staged(MoneyBench.regimeKey()) == null && b.chips(MoneyBench.CURRENCY, null).contains("*" + other.words), String.valueOf(fx.getRegime()));
        change(() -> g.setCurrencyRegime(now));
        check("fixture: the way the city was in is the model's again", fx.getRegime() == now);

        // Currency reform: a row with its confirm and a preview struck by Game.afterReform().
        b.open(MoneyBench.DIALS);
        check("fixture: before prices have risen tenfold the reform says it is not yet", !g.canReformCurrency() && b.cardWords(MoneyBench.REFORM).stream().anyMatch(w -> w.equals("Locked until 10× founding prices")),
                b.cardWords(MoneyBench.REFORM).toString());
        double[] risen = prices.clone();
        int seen = (int) Math.round(prices[MONTHS_SEEN]);
        risen[YEAR + Math.floorMod(seen - 1, PriceIndex.WINDOW)] = Denomination.UNLOCK_AT * 1.2;
        change(() -> px.restore(risen));
        check("fixture: prices have risen past where a reform unlocks", g.canReformCurrency(), String.valueOf(px.getIndex()));
        var shops = g.getSectors().retail();
        var landlords = g.getSectors().realEstate();
        var labour = g.getLabourMarket();
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            for (double f : Denomination.FACTORS) {
                if (!g.getDenomination().canLop(f)) continue;
                b.open(MoneyBench.DIALS);
                if (wide) b.wide();
                b.dropStaged();
                check("with none picked the row asks which, and nothing is struck" + form, b.cardWords(MoneyBench.REFORM).stream().anyMatch(w -> w.equals("Old units per new unit")), b.cardWords(MoneyBench.REFORM).toString());
                b.chip(MoneyBench.REFORM, null, MoneyBench.factor(f));
                List<String> row = b.cardWords(MoneyBench.REFORM);
                String at = " at " + MoneyBench.factor(f) + form;
                check("a factor pressed is staged as Policy stages it" + at, b.staged("reform") != null && b.staged("reform") == f, String.valueOf(b.staged("reform")));
                check("...the shelf, the rent, the wage, the cash and the dollar read Game.afterReform() of the model's own" + at, says(row, "→ " + MoneyBench.unitPrice(Game.afterReform(shops.getStoreSellPrice(), f)),
                        "→ " + MoneyBench.unitPrice(Game.afterReform(landlords.getRentPrice(), f)), "→ " + MoneyBench.unitPrice(Game.afterReform(labour.cashMinimumWage(), f)),
                        "→ " + MoneyBench.money(Game.afterReform(g.getCash(), f)), "→ " + MoneyBench.fxRate(Game.afterReform(fx.getRate(), f))), row.toString());
                check("...and the figures before it are the model's today" + at, says(row, MoneyBench.unitPrice(shops.getStoreSellPrice()), MoneyBench.money(g.getCash()), MoneyBench.fxRate(fx.getRate())), row.toString());
            }
            if (wide) b.panel();
        }
        b.open(MoneyBench.DIALS);
        double cash = g.getCash(), unit = g.getDenomination().getUnit(), factor = Denomination.FACTORS[0];
        b.dropStaged();
        b.chip(MoneyBench.REFORM, null, MoneyBench.factor(factor));
        check("nothing happens until the confirm: the model's unit and cash are as they were", g.getDenomination().getUnit() == unit && Math.abs(g.getCash() - cash) < SAME * Math.max(1, Math.abs(cash)));
        quietly(() -> b.press(MoneyBench.REFORM, "Issue the new"));
        check("the confirm issues the new unit through the model's reformCurrency(): the unit is lopped and the cash is afterReform()'s", g.getDenomination().getUnit() == unit * factor
                && Math.abs(g.getCash() - Game.afterReform(cash, factor)) < 1e-6 * Math.max(1, Math.abs(cash)) && b.staged("reform") == null, g.getDenomination().getUnit() + ", " + g.getCash());
        // The reform and the regime changed the city: the next section starts from another.
        found(MONTHS);
    }

    /* ===== 14. the central bank's books: one page, Picture | Statement (UX22) ===== */

    /**
     * Income, Balance sheet and Money are one page of the central bank, Its books, with the switch Picture | Statement (UX22, mockup 17 of study UX19C): an old
     * name of the three, and each figure at the top that was a door to one, lands on Its books, and each jump chip lands on its part and lights; the Picture holds
     * what the three pages drew over their statements (the ratios, the money's cards); the Statement draws the three CentralBankStatements tables, every row the
     * statement keeps found by its row id with today's figure as the view writes it, and with "lines at nothing" open every row of each, each statement against the
     * comparison its model carries, headed as the model has it and equal to its rows' then; the switch keeps its choice through the clock's redraw.
     */
    static void centralBooks() throws Exception {
        out.println("--- 14: the central bank's books are one page, Picture | Statement (UX22) ---");
        CentralBank cb = g.getCentralBank();
        if (!b.inPanel()) b.panel();
        List<String> pages = b.pages();
        check("Its books is one page of the central bank, in both views, and Income, Balance sheet and Money are none", pages.contains(MoneyBench.BOOKS_PAGE) && pages.contains(MoneyBench.STATEMENT)
                && pages.stream().noneMatch(p -> p.equals("central/Income") || p.equals("central/Balance sheet") || p.equals("central/Money")), pages.toString());
        check("fixture: the central bank has a month behind it, so its income and its money have a last month on file", cb.knowsLastMonth(), String.valueOf(cb.knowsLastMonth()));
        // The Statement draws the income and the money only where the central bank earned or paid, and made or destroyed money, this month or
        // last; where it did neither each is a line of words (section 1 asserts it). The young town of main 0.9.274 (MED2) did neither in its
        // last two months but hold the vault, and the statements went undrawn. So the fixture causes both, as CentralBankStatementCheck's does:
        // the treasury is emptied, half the central bank's ceiling short, and that month the bank advances it what it lacks (money made); the
        // next its cash is put back, and the advance is repaid with its interest (money destroyed, and income). Section 15 founds its own town.
        double emptied = Math.max(1_000, .5 * cb.ceiling());
        change(() -> g.setCashForTest(-emptied));
        month();
        double advanced = cb.getAdvancedToTreasury();
        change(() -> g.setCashForTest(g.getCash() + 1.5 * cb.getAdvancesToTreasury()));
        month();
        SectorStatements.Table income = CentralBankStatements.income(cb, 0), money = CentralBankStatements.money(cb);
        check("fixture: the treasury, emptied, was advanced what it lacked and, its cash put back, repaid: the central bank earned this month or last,"
                + " and made and destroyed money", advanced > 0 && cb.getRepaidByTreasury() > 0 && either(income, CentralBankStatements.I_INCOME)
                && either(money, CentralBankStatements.M_MADE) && either(money, CentralBankStatements.M_DESTROYED),
                "advanced " + advanced + ", repaid " + cb.getRepaidByTreasury() + ", interest " + cb.getAdvancesInterest() + ", at month " + g.getMonth());
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            b.panel();
            b.open(MoneyBench.BOOKS_PAGE);
            if (wide) b.wide();
            centralLands(wide, form);
            centralPicture(cb, wide, form);
            b.panel();
            b.open(MoneyBench.STATEMENT);
            if (wide) b.wide();
            centralStatements(wide, form);
        }
        b.panel();
        centralKept();
        month();
    }

    /** Whether a statement's row has something on it, in either column, as the central bank's page reads it (CentralBankScreen.either()). */
    static boolean either(SectorStatements.Table t, String row) {
        SectorStatements.Row r = t.row(row);
        return r != null && (ham.citybuildersim.ui.Money.something(r.now()) || ham.citybuildersim.ui.Money.something(r.then()));
    }

    /** Each old name lands on Its books, and each figure that was a door to one of the three lands on its part; each jump chip does too and lights. */
    static void centralLands(boolean wide, String form) throws Exception {
        String[] old = {"Income", "Balance sheet", "Money"};
        String[] parts = {MoneyBench.CB_PROFIT_PART, MoneyBench.CB_SHEET_PART, MoneyBench.CB_MONEY_PART};
        for (int i = 0; i < old.length; i++) {
            b.openCentral(old[i]);
            check("a door by the old name \"" + old[i] + "\" lands on Its books, whose part it is" + form, MoneyBench.BOOKS_PAGE.equals(b.bankAt()) && parts[i].equals(MoneyBench.cbPartOf(old[i]))
                    && "Its books".equals(MoneyBench.cbPageOf(old[i])), b.bankAt() + " " + MoneyBench.cbPartOf(old[i]));
        }
        String[][] doors = {{"ITS MONTH", parts[0]}, {"EQUITY", parts[1]}, {"M0", parts[2]}};
        for (String[] d : doors) {
            b.open("central/Overview");
            if (wide) b.wide();
            boolean pressed = b.press(d[0]);   // by its start: wide, a figure's label has the door's chevron after it
            check("the figure " + d[0] + " lands on Its books at its part, lit" + form, pressed && MoneyBench.BOOKS_PAGE.equals(b.bankAt()) && d[1].equals(b.centralPartLit()) && b.partInView(d[1]),
                    b.bankAt() + " " + b.centralPartLit() + " " + b.partInView(d[1]));
        }
        b.open(MoneyBench.BOOKS_PAGE);
        if (wide) b.wide();
        for (int i = 0; i < parts.length; i++) {
            String word = MoneyBench.CB_PICTURE_JUMPS.get(i);
            check("the chip \"" + word + "\" jumps to its part and lights" + form, b.pageChip(word) && b.partInView(parts[i]) && parts[i].equals(b.centralPartLit()),
                    parts[i] + " " + b.partInView(parts[i]) + " " + b.centralPartLit());
        }
    }

    /** The Picture: what the three pages drew over their statements - their ratios, and the money's cards - and no statement. */
    static void centralPicture(CentralBank cb, boolean wide, String form) throws Exception {
        b.open(MoneyBench.BOOKS_PAGE);
        if (wide) b.wide();
        List<String> words = b.words();
        check("the Picture is on show, with its jump chips and its three parts, and no statement row" + form, !b.statementView() && words.containsAll(MoneyBench.CB_PICTURE_JUMPS)
                && words.contains("ITS PROFIT") && words.contains("ITS SHEET") && words.contains("MONEY MADE AND DESTROYED") && b.rowIds().isEmpty(), words.toString());
        // The ratios are the old pages' own; in the panel a ratio of nothing is left out, as it was.
        Object[][] ratios = {{"Return on assets", cb.getStruckProfit()}, {"Equity / assets", cb.equity()}, {"Created / opening M0", cb.getIssued()},
            {"Retired / opening M0", cb.getRetired()}, {"Net money creation", cb.getM0Moved()}, {"Reserves / M0", cb.getReserves()}};
        String missing = "";
        for (Object[] r : ratios) {
            boolean there = wide || !Money.nothing((double) r[1]);
            if (there != words.contains((String) r[0])) missing += (missing.isEmpty() ? "" : "; ") + r[0] + (there ? " is not drawn" : " is drawn of nothing");
        }
        check("the old pages' ratios are on the Picture, each of what the model holds" + form, missing.isEmpty(), missing);
        check("the money's cards are on the Picture: M0 in its parts, M2 against M0, what the public holds, since founding" + form, words.contains("M0 IN ITS PARTS") && words.contains("M2 AGAINST M0")
                && words.contains("WHAT THE PUBLIC HOLDS - M2") && words.contains("SINCE FOUNDING"), words.toString());
        check("...with M2 and M0 as the model has them" + form, MoneyBench.money(g.getM2()).equals(b.figure("Money supply · M2")) && MoneyBench.money(cb.m0()).equals(b.figure("M0")),
                b.figure("Money supply · M2") + " " + b.figure("M0"));
    }

    /** The Statement: the three statements, each row the statement keeps drawn with today's figure, each against its comparison, and the lines at nothing. */
    static void centralStatements(boolean wide, String form) throws Exception {
        b.open(MoneyBench.STATEMENT);
        if (wide) b.wide();
        List<String> said = b.words();
        check("the Statement is on show, with the statements' own jump chips" + form, b.statementView() && said.containsAll(MoneyBench.CB_STATEMENT_JUMPS), said.toString());
        // Each statement always draws the one comparison its model carries: last month's income, a year ago's sheet, last month's money.
        List<String> heads = new ArrayList<>();
        for (int i = 0; i + 1 < said.size(); i++) {
            if (said.get(i).equals("this month") && (said.get(i + 1).equals(MoneyBench.LAST_MONTH) || said.get(i + 1).equals(MoneyBench.A_YEAR_AGO))) heads.add(said.get(i + 1));
        }
        check("the comparison columns are headed \"" + MoneyBench.LAST_MONTH + "\" for the income, \"" + MoneyBench.A_YEAR_AGO + "\" for the sheet and \"" + MoneyBench.LAST_MONTH
                + "\" for the money, in that order" + form, heads.equals(List.of(MoneyBench.LAST_MONTH, MoneyBench.A_YEAR_AGO, MoneyBench.LAST_MONTH)), heads + " " + said);
        check("...each with its change where the page has the toolbar's, wide, and not in the panel" + form, said.contains("change") == wide, said.toString());
        String[] names = {"the income statement against last month", "the sheet against a year ago", "the money made and destroyed against last month"};
        List<String> drawn = b.rowIds();
        for (int which = 0; which < 3; which++) {
            SectorStatements.Table t = b.centralTable(which);
            String what = names[which] + form;
            List<String> kept = b.centralRows(which, false), every = b.centralRows(which, true);
            check("fixture: " + what + " keeps rows, and leaves some at nothing off", !kept.isEmpty() && kept.size() < every.size(), kept.size() + " of " + every.size());
            check(what + ": every row the statement keeps is drawn, found by its id", drawn.containsAll(kept), missing(kept, drawn));
            check("...and no row it leaves at nothing is" + form, every.stream().filter(id -> !kept.contains(id)).noneMatch(drawn::contains), String.valueOf(drawn));
            int wrong = 0, wrongThen = 0, wrongChange = 0;
            String first = "", firstThen = "", firstChange = "";
            for (String id : kept) {
                SectorStatements.Row r = t.row(id);
                List<String> row = b.rowWords(id);
                int at = row.indexOf(expectedCaption(r));
                if (r.kind() == SectorStatements.Kind.HEAD) continue;
                String now = MoneyBench.figure(t, r.now());
                if (!(at >= 0 && at + 1 < row.size() && row.get(at + 1).equals(now))) { wrong++; first = id + " " + row + " now " + now; }
                // The comparison column, always there: the row's then as the view writes it (not known reads as the view's dash).
                double then = t.thenKnown() ? r.then() : Double.NaN;
                String thenSaid = MoneyBench.figure(t, then);
                if (!(at >= 0 && at + 2 < row.size() && row.get(at + 2).equals(thenSaid))) { wrongThen++; firstThen = id + " " + row + " then " + thenSaid; }
                if (wide && Double.isFinite(then) && Double.isFinite(r.now())) {
                    String move = MoneyBench.figure(t, r.now() - then);
                    if (!(at >= 0 && at + 3 < row.size() && row.get(at + 3).equals(move))) { wrongChange++; firstChange = id + " " + row + " change " + move; }
                }
            }
            check("...each with today's figure as the view writes it: " + what, wrong == 0, wrong + " wrong, " + first);
            check("...and its comparison column equal to the row's then as the view writes it: " + what, wrongThen == 0, wrongThen + " wrong, " + firstThen);
            if (wide) check("...and its change, now less then: " + what, wrongChange == 0, wrongChange + " wrong, " + firstChange);
        }
        // The lines at nothing: closed they are off, open every row of the three tables is drawn, and dimmed where it is at nothing.
        check("the lines at nothing are closed by default" + form, MoneyBench.CB_NILS.stream().noneMatch(k -> openNil(k)));
        check("the three folds are pressed" + form, b.pressButton("lines at nothing", 0) && b.pressButton("lines at nothing", 1) && b.pressButton("lines at nothing", 2)
                && MoneyBench.CB_NILS.stream().allMatch(k -> openNil(k)));
        List<String> all = b.rowIds();
        for (int which = 0; which < 3; which++) {
            List<String> every = b.centralRows(which, true), kept = b.centralRows(which, false);
            String what = names[which] + form;
            check("with lines at nothing open, every row of " + what + " is drawn, found by its id", all.containsAll(every), missing(every, all));
            String badDim = "";
            for (String id : every) {
                List<String> row = b.rowWords(id);
                boolean left = !kept.contains(id);
                if (row.isEmpty() || !row.get(0).equals(left ? String.valueOf(MoneyBench.AT_NOTHING) : "1.0")) badDim += (badDim.isEmpty() ? "" : "; ") + id + (left ? " left " : " kept ") + row;
            }
            check("...the ones it leaves off are dimmed, and the others are not: " + what, badDim.isEmpty(), badDim);
        }
        check("pressed again they close, and the rows at nothing go" + form, b.pressButton("lines at nothing", 0) && b.pressButton("lines at nothing", 1) && b.pressButton("lines at nothing", 2)
                && MoneyBench.CB_NILS.stream().noneMatch(k -> openNil(k)) && b.rowIds().size() < all.size(), b.rowIds().size() + " against " + all.size());
    }

    /** Whether one of the central bank's statements' "lines at nothing" is open. */
    static boolean openNil(String key) {
        try {
            return b.centralNilOpen(key);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** The switch and the jump chips keep their choice through the clock's redraw, and a switch back draws the Picture again. */
    static void centralKept() throws Exception {
        b.open(MoneyBench.BOOKS_PAGE);
        check("fixture: the switch is on the Picture", !b.statementView());
        b.pickView(true);
        check("the switch is pressed: the Statement", b.statementView() && MoneyBench.BOOKS_PAGE.equals(b.bankAt()) && !b.rowIds().isEmpty());
        b.pressButton("lines at nothing", 0);
        month();
        check("a month's redraw keeps the switch on the Statement and the fold open", b.statementView() && b.centralNilOpen(MoneyBench.CB_NILS.get(0)) && MoneyBench.BOOKS_PAGE.equals(b.bankAt()),
                b.statementView() + " " + b.centralNilOpen(MoneyBench.CB_NILS.get(0)));
        b.pickView(false);
        check("...and pressing Picture draws the Picture again", !b.statementView() && b.rowIds().isEmpty() && b.words().contains("ITS PROFIT"));
        b.pageChip("The sheet");
        month();
        check("a month's redraw keeps the part last jumped to lit", MoneyBench.CB_SHEET_PART.equals(b.centralPartLit()));
    }

    /* ===== 9. what the bank lent on the families' homes (HO1) ===== */
    static void homes() throws Exception {
        out.println("--- 9. the families' homes are on the pages of the bank ---");
        Bank bank = g.getBank();
        double insured = bank.getInsuredHomeMortgageBook(), all = bank.getHomeMortgageBook(), book = bank.getHouseholdBook();
        check("fixture: the families owe the bank something", book > 0, String.valueOf(book));
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            change(() -> bank.setHomeMortgageBook(book * .5, book * .2));
            b.open("bank/Lending");
            if (wide) b.wide();
            check("fixture: half their book is insured mortgages and a fifth is not" + form, Math.abs(bank.getCardBook() + bank.getHomeMortgageBook() - book) < 1e-6 * book
                    && bank.getHomeMortgageBook() > bank.getInsuredHomeMortgageBook() && bank.getCardBook() > 0);
            check("Lending says what is owed on credit lines" + form, MoneyBench.full(bank.getCardBook()).equals(after("Credit lines")), after("Credit lines"));
            check("...on homes", MoneyBench.full(bank.getHomeMortgageBook()).equals(after("Mortgage debt")), after("Mortgage debt"));
            check("...and what of it is insured", MoneyBench.full(bank.getInsuredHomeMortgageBook()).equals(after("City-insured mortgages")), after("City-insured mortgages"));
            check("...and the card is not of credit lines alone", b.words().contains("Credit lines and mortgages"));
            String note = "Credit lines " + MoneyBench.full(bank.getCardBook()) + " · Mortgages " + MoneyBench.full(bank.getHomeMortgageBook())
                    + " · City-insured portion " + MoneyBench.full(bank.getInsuredHomeMortgageBook());
            sheetNote(wide, note, "the two parts and what of them is insured", form);
            change(() -> bank.setHomeMortgageBook(0, 0));
            b.open("bank/Lending");
            check("with no home loan it is of credit lines alone, and has no line of them" + form, b.words().contains("Credit lines only")
                    && b.words().stream().noneMatch(w -> w.equals("Credit lines") || w.equals("Mortgage debt") || w.equals("City-insured mortgages")));
            if (wide) sheetNote(true, "Household credit lines", "the credit lines alone", form);
            if (wide) b.panel();
        }
        change(() -> bank.setHomeMortgageBook(insured, all - insured));
    }

    /**
     * The balance sheet's line of the families: on the panel's Statement view, named as the key names it (its note is that view's (i));
     * wide, its note opened on the sheet line by line: the two parts and what is insured, or the credit lines alone.
     */
    static void sheetNote(boolean wide, String note, String what, String form) throws Exception {
        if (!wide) {
            b.open("bank/Its books/statement");
            check("the panel's statement names the families' line as its key does" + form, b.rowWords(SectorStatements.sheetId(Bank.Sheet.FAMILIES)).contains("Household loans")
                    && !b.words().contains("The families' credit lines"), families());
            return;
        }
        b.panel();
        b.shutFolds();
        // The sheet line by line is the wide Statement view's fold now: the panel's Statement is the formal one, with no door to it.
        b.open("bank/Its books/statement");
        b.wide();
        b.openFold("sheet:statement");
        boolean opened = !b.inPanel(), pressed = opened && b.pressLine("Household loans");
        check("the wide sheet's line of the families opens on " + what, pressed && b.words().contains(note), opened + " " + pressed + " " + families());
    }

    /** What the page says of the families and the households, for a check's line. */
    static String families() throws Exception { return b.words().stream().filter(w -> w.contains("households") || w.contains("families")).toList().toString(); }

    /** The word after this one on the page. */
    static String after(String word) throws Exception {
        List<String> words = b.words();
        int at = words.indexOf(word);
        return at < 0 || at + 1 >= words.size() ? "" : words.get(at + 1);
    }

    /* ===== 17. the families' two books on Lending (HO5) ===== */

    /** The two cards' titles on Lending, and the caption under the big figure of each (BankScreen.cardBookCard(), mortgageBookCard()). */
    static final String CARDS = "CREDIT CARDS", CARDS_OWED = "Card balance", MORTGAGES = "HOME MORTGAGES", MORTGAGES_OWED = "Mortgage balance";

    /** A figure over this is something on any card; one under SAME is nothing; between, the card's own line of nothing decides and this check asserts only the words of the line if it is drawn. */
    static final double SOMETHING = .01;

    /** How a card draws a line: always; a line of money (wide always, in the panel only for something); a line of words (in the panel only for a figure over nothing); a desk line (only for something, in both forms). */
    enum Shows { ALWAYS, MONEY, WORDS, DESK, ABOVE, COUNT }

    /** One line of a card as the card writes it for the view's figure: its label, its value, how it is drawn, the figure it is drawn for, and whether it is a line no other card of Lending writes. */
    record Say(String label, String value, Shows rule, double figure, boolean alone) {
        /** Whether the card draws it in this form: null where the figure is too near nothing to say which. */
        Boolean drawn(boolean wide) {
            boolean something = Math.abs(figure) > SOMETHING, nothing = Math.abs(figure) < SAME;
            return switch (rule) {
                case ALWAYS -> Boolean.TRUE;
                case MONEY -> wide ? Boolean.TRUE : something ? Boolean.TRUE : nothing ? Boolean.FALSE : null;
                case WORDS -> wide ? Boolean.TRUE : figure > 0;
                case DESK -> something ? Boolean.TRUE : nothing ? Boolean.FALSE : null;
                case ABOVE -> figure > 0;
                case COUNT -> figure >= MoneyBench.SOME_HOMES;
            };
        }
    }

    /** The card's lines as the view's figures give them. */
    static List<Say> cardSays(HousingView.Credit k) {
        return List.of(
                new Say("Card rate", Money.ratePerYear(k.cardRate()) + " · Cap " + Money.ratePct(k.cardCap()), Shows.ALWAYS, 1, true),
                new Say("Late minimum payments", MoneyBench.full(k.cardLate()) + " · " + Money.share1(k.lateShare()) + " of balances", Shows.WORDS, k.cardLate(), true),
                new Say("Card allowance", MoneyBench.full(k.cardAllowance()), Shows.MONEY, k.cardAllowance(), true),
                new Say("Drawn this month", MoneyBench.full(k.cardDrawn()), Shows.MONEY, k.cardDrawn(), true),
                new Say("Repaid this month", MoneyBench.full(k.cardRepaid()), Shows.MONEY, k.cardRepaid(), true),
                new Say("Bankruptcy discharges this month", MoneyBench.full(k.chargedOff()), Shows.ABOVE, k.chargedOff(), true));
    }

    /** ...and the mortgage book's. */
    static List<Say> mortgageSays(HousingView.Credit k, HousingView.Owning o) {
        return List.of(
                new Say("Insured by the city", MoneyBench.full(k.insuredBook()), Shows.MONEY, k.insuredBook(), false),
                new Say("Uninsured", MoneyBench.full(k.uninsuredBook()), Shows.MONEY, k.uninsuredBook(), true),
                new Say("Owner balances", MoneyBench.full(o.owed()), Shows.MONEY, o.owed(), true),
                new Say("Homes for sale", MoneyBench.full(k.cohortsOwe()), Shows.MONEY, k.cohortsOwe(), true),
                new Say("Average rate", Money.ratePerYear(o.bookRate()), Shows.ALWAYS, 1, true),
                new Say("Loan to value", Money.share1(o.loanToValue()), Shows.ABOVE, o.homeValue(), true),
                new Say("Homes in arrears", MoneyBench.homeCount(o.homesBehind()) + " · " + Money.share1(o.behindShare()), Shows.WORDS, o.homesBehind(), true),
                new Say("In arrears", MoneyBench.full(o.arrears()), Shows.MONEY, o.arrears(), true),
                new Say("Mortgages issued this month", MoneyBench.full(k.lent()), Shows.DESK, k.lent(), true),
                new Say("Mortgage repayments this month", MoneyBench.full(k.repaid()), Shows.DESK, k.repaid(), true),
                new Say("Mortgage interest this month", MoneyBench.full(k.interest()), Shows.DESK, k.interest(), true),
                new Say("Default sales this month", MoneyBench.homeCount(k.defaultsSold()), Shows.COUNT, k.defaultsSold(), true),
                new Say("Uninsured losses", MoneyBench.full(k.writtenOff()), Shows.DESK, k.writtenOff(), true),
                new Say("City insurance claims", MoneyBench.full(k.claimed()), Shows.DESK, k.claimed(), true));
    }

    /** The mortgage card's two lines of words with no label of their own: a new loan's two rates, and under the loan to value what it divides, the debt on the homes standing over what they are worth. */
    static void mortgageLinesSaid(String state, String form, List<String> card, HousingView.Homes h) {
        String rates = "New loan · Insured " + Money.ratePerYear(h.market().rateInsured()) + " · Uninsured " + Money.ratePerYear(h.market().rateUninsured());
        check("the families' mortgages say a new loan's two rates as the view has them" + state + form, card.contains(rates), rates + " in " + card);
        String worth = MoneyBench.money(h.owning().owedOnStanding()) + " owed · Home value " + MoneyBench.money(h.owning().homeValue());
        if (h.owning().homeValue() > 0)
            check("...and under the loan to value, the debt on the homes standing and what they are worth" + state + form, card.contains(worth), worth + " in " + card);
        else
            check("...and with no home worth anything, no loan to value and no worth under it" + state + form, card.stream().noneMatch(w -> w.contains(" owed · Home value ")), String.valueOf(card));
    }

    /** The words of a card: from its title to the next card's (or the page's end). */
    static List<String> cardWords(List<String> page, String title, String... until) {
        int from = page.indexOf(title), to = page.size();
        if (from < 0) return List.of();
        for (String u : until) {
            int at = page.subList(from + 1, page.size()).indexOf(u);
            if (at >= 0 && from + 1 + at < to) to = from + 1 + at;
        }
        return page.subList(from, to);
    }

    /** One card against the view: the big figure under its caption, then each line it draws as the view's figure is written, and each it leaves out. */
    static void cardSaid(String what, String state, String form, boolean wide, List<String> page, List<String> card, String caption, String big, List<Say> says) {
        int cap = card.indexOf(caption);
        check(what + " say their big figure as the view has it" + state + form, cap > 0 && big.equals(card.get(cap - 1)), cap > 0 ? card.get(cap - 1) + " against " + big : "no caption " + caption + " in " + card);
        for (Say s : says) {
            int at = card.indexOf(s.label());
            String says1 = at < 0 || at + 1 >= card.size() ? null : card.get(at + 1);
            Boolean drawn = s.drawn(wide);
            String words = what + " say \"" + s.label() + "\" as the view has it" + state + form;
            if (drawn == null) {
                out.println("  (\"" + s.label() + "\" is " + s.figure() + ", too near nothing to say whether the card draws it" + state + form + ": " + (says1 == null ? "it does not" : "it says " + says1) + ")");
                if (says1 != null) check(words, s.value().equals(says1), says1 + " against " + s.value());
            } else if (drawn) {
                check(words, s.value().equals(says1), says1 + " against " + s.value());
                if (s.alone()) check("...and the page says \"" + s.label() + "\" once" + state + form, count(page, s.label()) == 1, String.valueOf(count(page, s.label())));
            } else {
                check(what + " leave out \"" + s.label() + "\", a line of nothing" + state + form, at < 0 && (!s.alone() || count(page, s.label()) == 0), s.figure() + " " + says1);
            }
        }
    }

    /** What Lending's two cards of the families say now, against the view's figures at this moment. */
    static void booksSaid(String state, String form, boolean wide) throws Exception {
        HousingView.Homes h = FollowBench.fx(() -> HousingView.homes(g));
        HousingView.Credit k = h.credit();
        List<String> page = b.words();
        check("Lending carries both titles, the cards' and the mortgages'" + state + form, page.contains(CARDS) && page.contains(MORTGAGES) && page.indexOf(CARDS) < page.indexOf(MORTGAGES),
                page.contains(CARDS) + " " + page.contains(MORTGAGES));
        cardSaid("the families' cards", state, form, wide, page, cardWords(page, CARDS, MORTGAGES), CARDS_OWED, MoneyBench.money(k.cardBook()), cardSays(k));
        List<String> mortgages = cardWords(page, MORTGAGES, SOLD, "LOAN LOSS ALLOWANCE", "WRITE-OFFS");
        cardSaid("the families' mortgages", state, form, wide, page, mortgages, MORTGAGES_OWED, MoneyBench.money(k.mortgageBook()), mortgageSays(k, h.owning()));
        mortgageLinesSaid(state, form, mortgages, h);
    }

    /** What the month lent, took and charged, raised by these (thousands) for a state of the bank in which every line of the month has something to say. */
    static final double CARD_LENT = 7, CARD_PRINCIPAL = 3, CARD_INTEREST = 1, HOME_LENT = 11, HOME_PRINCIPAL = 5, HOME_INTEREST = 2, HOME_LOST = 4;

    /** ...and the month's homes sold in default (a count) and claims on the city's insurance (thousands), raised in HomeMarket's month flows (REV-HO5). */
    static final double HOMES_DEFAULTED = 2.5, HOME_CLAIMED = 6;

    /** HomeMarket's month flows, which the market adds to as it closes a sale and claims a loss: private, so reached here by reflection, for a state and back. */
    @SuppressWarnings("unchecked")
    static java.util.Map<String, Double> marketFlows() throws Exception {
        java.lang.reflect.Field f = HomeMarket.class.getDeclaredField("flows");
        f.setAccessible(true);
        return (java.util.Map<String, Double>) f.get(g.getSectors().realEstate().homeMarket());
    }

    static void familiesBooks() throws Exception {
        out.println("--- 17. the families' two books on Lending carry the view's figures (HO5) ---");
        Bank bank = g.getBank();
        double insured = bank.getInsuredHomeMortgageBook(), all = bank.getHomeMortgageBook(), book = bank.getHouseholdBook(), cash = bank.getCash();
        double[] lines = bank.monthLinesToSave();
        HousingView.Homes start = FollowBench.fx(() -> HousingView.homes(g));
        HousingView.Credit c0 = start.credit();
        HousingView.Owning o0 = start.owning();
        check("fixture: the families owe the bank something", book > 0, String.valueOf(book));
        check("fixture: the city has owners who owe on their homes, and a card book", o0.owners() > 0 && o0.owed() > 0 && c0.cardBook() > 0, o0.owners() + " " + o0.owed() + " " + c0.cardBook());
        out.printf("  the city at month %d: %s owners of %s households owe %s of %s mortgage book; the card book %s, late %s, set aside %s, drawn %s, repaid %s; homes lent %s, repaid %s, interest %s%n",
                g.getMonth(), Math.round(o0.owners()), Math.round(o0.households()), MoneyBench.full(o0.owed()), MoneyBench.full(c0.mortgageBook()), MoneyBench.full(c0.cardBook()), MoneyBench.full(c0.cardLate()),
                MoneyBench.full(c0.cardAllowance()), MoneyBench.full(c0.cardDrawn()), MoneyBench.full(c0.cardRepaid()), MoneyBench.full(c0.lent()), MoneyBench.full(c0.repaid()), MoneyBench.full(c0.interest()));
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            // The city as it is.
            b.open("bank/Lending");
            if (wide) b.wide();
            booksSaid(", as the city stands", form, wide);
            // A mortgage book of half the families' book insured and a fifth not, and every line of the month with something in it.
            java.util.Map<String, Double> flows = marketFlows(), flowsWere = new java.util.TreeMap<>(flows);
            change(() -> {
                bank.setHomeMortgageBook(book * .5, book * .2);
                bank.lendToHouseholds(CARD_LENT);
                bank.takeFromHouseholds(CARD_PRINCIPAL, CARD_INTEREST);
                bank.lendHomeMortgage(HOME_LENT, true);
                bank.takeHomeMortgage(HOME_PRINCIPAL, HOME_INTEREST);
                bank.writeOffHomeMortgages(HOME_LOST);
                flows.merge("homes default", HOMES_DEFAULTED, Double::sum);
                flows.merge(HomeMarket.LOSS_INSURED, HOME_CLAIMED, Double::sum);
            });
            b.open("bank/Lending");
            if (wide) b.wide();
            HousingView.Credit k = FollowBench.fx(() -> HousingView.credit(g));
            check("fixture: half of the families' book is insured mortgages, a fifth not, and the card has the rest" + form, k.insuredBook() > 0 && k.uninsuredBook() > 0 && k.cardBook() > 0
                    && Math.abs(k.cardBook() + k.mortgageBook() - book) < 1e-6 * book, k.insuredBook() + " " + k.uninsuredBook() + " " + k.cardBook());
            check("fixture: the month has lent and been repaid on the cards and on homes, has interest on homes, a loss, homes sold in default and a claim" + form, k.cardDrawn() >= CARD_LENT && k.cardRepaid() >= CARD_PRINCIPAL
                    && k.lent() >= HOME_LENT && k.repaid() >= HOME_PRINCIPAL && k.interest() >= HOME_INTEREST && k.writtenOff() >= HOME_LOST
                    && k.defaultsSold() >= HOMES_DEFAULTED && k.claimed() >= HOME_CLAIMED, k.cardDrawn() + " " + k.cardRepaid() + " " + k.lent() + " " + k.repaid() + " " + k.interest());
            booksSaid(", with a mortgage book and a month of lending", form, wide);
            // No home loan: the mortgage card has the lines of nothing left out in the panel and says them wide.
            change(() -> bank.setHomeMortgageBook(0, 0));
            b.open("bank/Lending");
            if (wide) b.wide();
            HousingView.Credit none = FollowBench.fx(() -> HousingView.credit(g));
            check("fixture: with no home loan the families' book is the card's alone" + form, none.mortgageBook() == 0 && none.insuredBook() == 0 && Math.abs(none.cardBook() - book) < 1e-6 * book, none.mortgageBook() + " " + none.cardBook());
            booksSaid(", with no home loan", form, wide);
            if (wide) b.panel();
            // The city as it was, for the other form and for the sections after this one.
            change(() -> {
                bank.restoreMonthLines(lines);
                bank.setCash(cash);
                bank.setHomeMortgageBook(insured, all - insured);
                flows.clear();
                flows.putAll(flowsWere);
            });
        }
    }

    /* ===== 18. the loans the bank sold, on Lending (LP1) ===== */

    /** The card's title and the caption under its big figure (BankScreen.soldLoansCard()). */
    static final String SOLD = "LOANS SOLD", SOLD_OWED = "Due to buyers";

    /** What the card's line of words says of a kind of loan whose buyers stay away (appetite nothing), or take less (BankScreen.buyersSay()). */
    static String away(String loans) { return "Demand · " + loans + " · No buyers · Expected defaults ≥ 150% of normal"; }

    static String less(String loans) { return "Demand · " + loans + " · Reduced · Expected defaults above normal"; }

    /** What a state of the bank adds (thousands): a balance of each kind held by each buyer (the fund's, and half of it abroad's), and the month's sale, gain, servicing, interest passed on and losses borne. */
    static final double SOLD_BALANCE = 40, SOLD_FOR = 25, SOLD_GAIN = 2, SOLD_SERVICING = 1, SOLD_PASSED = 3, SOLD_LOSSES = .5;

    /** The card's lines as the bank's figures give them (the packages' book, and the bank's four lines of the month). */
    static List<Say> soldSays(Bank bank) {
        LoanPackage.Book s = bank.packages();
        double insured = s.soldBalance(LoanPackage.Kind.INSURED), uninsured = s.soldBalance(LoanPackage.Kind.UNINSURED), cards = s.soldBalance(LoanPackage.Kind.CARDS);
        double fund = s.heldBy(LoanPackage.Buyer.FUND), abroad = s.heldBy(LoanPackage.Buyer.ABROAD);
        return List.of(
                new Say("Insured mortgages sold", MoneyBench.full(insured), Shows.MONEY, insured, true),
                new Say("Uninsured mortgages sold", MoneyBench.full(uninsured), Shows.MONEY, uninsured, true),
                new Say("Card debt sold", MoneyBench.full(cards), Shows.MONEY, cards, true),
                new Say("Fund holdings", MoneyBench.full(fund), Shows.MONEY, fund, true),
                new Say("Foreign holdings", MoneyBench.full(abroad), Shows.MONEY, abroad, true),
                new Say("Sale proceeds this month", MoneyBench.full(s.proceedsAll()), Shows.MONEY, s.proceedsAll(), true),
                new Say("Gain on sales this month", MoneyBench.full(bank.getPackageGains()), Shows.MONEY, bank.getPackageGains(), true),
                new Say("Servicing fees this month", MoneyBench.full(bank.getServicingFees()), Shows.MONEY, bank.getServicingFees(), true),
                new Say("Interest transferred this month", MoneyBench.full(bank.getPassedInterest()), Shows.MONEY, bank.getPassedInterest(), true),
                new Say("Buyer losses this month", MoneyBench.full(bank.getPassedLosses()), Shows.MONEY, bank.getPassedLosses(), true));
    }

    /** The bank's month lines with LP1's four set: they are the last four of Bank.monthLinesToSave(), and a fixture line below says so if a later line moves them. */
    static double[] withSold(double[] lines, double gain, double servicing, double passed, double losses) {
        double[] v = lines.clone();
        int at = v.length - 4;
        v[at] = gain; v[at + 1] = servicing; v[at + 2] = passed; v[at + 3] = losses;
        return v;
    }

    /** What the buyers of a kind have seen: its yearly default rate at `recent` for the last LEARN months and lower before them, so that what they expect is `ratio` times what they are used to. */
    static void buyersSeen(LoanPackage.Book s, LoanPackage.Kind kind, double ratio) {
        double recent = .1, learnt = (double) LoanPackage.LEARN / LoanPackage.REFERENCE;
        double before = (recent / ratio - learnt * recent) / (1 - learnt);
        int i = kind.ordinal();
        s.cdrCount[i] = LoanPackage.REFERENCE;
        for (int m = 1; m <= LoanPackage.REFERENCE; m++) s.cdrRing[i][Math.floorMod(s.cdrAt - m, LoanPackage.REFERENCE)] = m <= LoanPackage.LEARN ? recent : before;
    }

    /** What Lending says of the loans the bank sold now, against the bank's figures at this moment. */
    static void soldSaid(String state, String form, boolean wide) throws Exception {
        Bank bank = g.getBank();
        LoanPackage.Book s = bank.packages();
        List<String> page = b.words();
        double most = Math.max(Math.max(s.soldBalanceAll(), s.proceedsAll()), Math.max(bank.getServicingFees(), Math.max(bank.getPassedInterest(), bank.getPassedLosses())));
        boolean drawn = page.contains(SOLD);
        if (most < SAME) {
            check("Lending draws no card of the loans sold, from a bank that has sold none" + state + form, !drawn && !page.contains(SOLD_OWED) && page.stream().noneMatch(w -> w.startsWith("Demand · ")),
                    drawn + " " + most);
            return;
        }
        if (most <= SOMETHING) {
            out.println("  (the bank's sales are " + most + ", too near nothing to say whether the card is drawn" + state + form + ": it is " + (drawn ? "" : "not ") + "drawn)");
            if (!drawn) return;
        } else {
            check("Lending draws the card of the loans the bank sold, which has something to say" + state + form, drawn, String.valueOf(most));
        }
        List<String> card = cardWords(page, SOLD, "LOAN LOSS ALLOWANCE", "WRITE-OFFS");
        out.println("  the card as drawn" + state + form + ": " + card);
        int at = page.indexOf(SOLD);
        check("...under the families' books and over what is set aside" + state + form, at > Math.max(page.indexOf(CARDS), page.indexOf(MORTGAGES)) && at < page.lastIndexOf("LOAN LOSS ALLOWANCE"),
                page.indexOf(CARDS) + " " + page.indexOf(MORTGAGES) + " " + at + " " + page.lastIndexOf("LOAN LOSS ALLOWANCE"));
        double kinds = 0, holders = 0, proceeds = 0;
        for (LoanPackage.Kind k : LoanPackage.Kind.values()) { kinds += s.soldBalance(k); proceeds += s.proceeds(k); }
        for (LoanPackage.Buyer who : LoanPackage.Buyer.values()) holders += s.heldBy(who);
        check("the buyers' balance in all is the three kinds' and the two buyers'; the month's sales the three kinds'" + state + form,
                Math.abs(s.soldBalanceAll() - kinds) < SAME * (1 + kinds) && Math.abs(s.soldBalanceAll() - holders) < SAME * (1 + holders) && Math.abs(s.proceedsAll() - proceeds) < SAME * (1 + proceeds),
                s.soldBalanceAll() + " " + kinds + " " + holders + " " + s.proceedsAll() + " " + proceeds);
        cardSaid("the loans sold", state, form, wide, page, card, SOLD_OWED, MoneyBench.money(s.soldBalanceAll()), soldSays(bank));
        for (Object[] row : new Object[][] {{LoanPackage.Kind.UNINSURED, "uninsured mortgages"}, {LoanPackage.Kind.CARDS, "cards"}}) {
            LoanPackage.Kind kind = (LoanPackage.Kind) row[0];
            String loans = (String) row[1];
            double appetite = s.appetite(kind);
            check("the card says the buyers of " + loans + " stay away exactly when their appetite is nothing (" + appetite + ")" + state + form, card.contains(away(loans)) == (appetite <= 0),
                    card.contains(away(loans)) + " " + appetite);
            check("...and that they take less exactly when it is over nothing and under all of their usual offer" + state + form, card.contains(less(loans)) == (appetite > 0 && appetite < 1),
                    card.contains(less(loans)) + " " + appetite);
        }
    }

    static void soldLoans() throws Exception {
        out.println("--- 18. the loans the bank sold, on Lending, carry the bank's figures (LP1) ---");
        Bank bank = g.getBank();
        LoanPackage.Book book = bank.packages();
        double[] lines = bank.monthLinesToSave();
        LoanPackage.Book was = book.forSave();
        out.printf("  the city at month %d: the buyers are owed %s (insured %s, uninsured %s, cards %s), the fund holds %s and investors abroad %s; this month sold for %s, gain %s, servicing %s, interest passed on %s, losses borne %s; appetite of uninsured %.2f, of cards %.2f%n",
                g.getMonth(), MoneyBench.full(book.soldBalanceAll()), MoneyBench.full(book.soldBalance(LoanPackage.Kind.INSURED)), MoneyBench.full(book.soldBalance(LoanPackage.Kind.UNINSURED)),
                MoneyBench.full(book.soldBalance(LoanPackage.Kind.CARDS)), MoneyBench.full(book.heldBy(LoanPackage.Buyer.FUND)), MoneyBench.full(book.heldBy(LoanPackage.Buyer.ABROAD)),
                MoneyBench.full(book.proceedsAll()), MoneyBench.full(bank.getPackageGains()), MoneyBench.full(bank.getServicingFees()), MoneyBench.full(bank.getPassedInterest()),
                MoneyBench.full(bank.getPassedLosses()), book.appetite(LoanPackage.Kind.UNINSURED), book.appetite(LoanPackage.Kind.CARDS));
        check("fixture: the played city's bank has sold loans (its cards sell from the first month), and the buyers are owed something", book.soldBalanceAll() > SOMETHING, String.valueOf(book.soldBalanceAll()));
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            // The city as it is.
            b.open("bank/Lending");
            if (wide) b.wide();
            soldSaid(", as the city stands", form, wide);
            // A bank that has sold nothing: no package, nothing sold this month, nothing passed on.
            change(() -> {
                book.reset();
                bank.restoreMonthLines(withSold(lines, 0, 0, 0, 0));
            });
            check("fixture: the bank has sold nothing and has nothing to say of this month" + form, book.soldBalanceAll() == 0 && book.proceedsAll() == 0 && bank.getPackageGains() == 0 && bank.getServicingFees() == 0
                    && bank.getPassedInterest() == 0 && bank.getPassedLosses() == 0, book.soldBalanceAll() + " " + book.proceedsAll());
            b.open("bank/Lending");
            if (wide) b.wide();
            soldSaid(", with nothing sold", form, wide);
            // Every line with something to say: each kind held by each buyer, and a month of sales, gain, servicing, interest passed on and losses borne.
            change(() -> {
                for (LoanPackage.Kind k : LoanPackage.Kind.values()) {
                    for (LoanPackage.Buyer who : LoanPackage.Buyer.values()) {
                        LoanPackage.Sold p = new LoanPackage.Sold();
                        p.id = book.nextId++;
                        p.kind = k;
                        p.buyer = who;
                        p.balance = who == LoanPackage.Buyer.FUND ? SOLD_BALANCE : SOLD_BALANCE / 2;
                        book.live.add(p);
                    }
                    book.monthProceeds[k.ordinal()] = SOLD_FOR;
                }
                bank.restoreMonthLines(withSold(lines, SOLD_GAIN, SOLD_SERVICING, SOLD_PASSED, SOLD_LOSSES));
            });
            check("fixture: every kind is held by both buyers, and the month's four lines are LP1's four of the bank's lines" + form, Math.abs(book.soldBalanceAll() - 3 * 1.5 * SOLD_BALANCE) < SAME
                    && Math.abs(book.proceedsAll() - 3 * SOLD_FOR) < SAME && bank.getPackageGains() == SOLD_GAIN && bank.getServicingFees() == SOLD_SERVICING && bank.getPassedInterest() == SOLD_PASSED
                    && bank.getPassedLosses() == SOLD_LOSSES, book.soldBalanceAll() + " " + book.proceedsAll() + " " + bank.getPackageGains() + " " + bank.getServicingFees());
            b.open("bank/Lending");
            if (wide) b.wide();
            soldSaid(", with a month of every line", form, wide);
            // The buyers of uninsured mortgages and of cards have seen defaults run past STAY_AWAY times what they are used to: their appetite is nothing.
            change(() -> {
                buyersSeen(book, LoanPackage.Kind.UNINSURED, 2 * LoanPackage.STAY_AWAY);
                buyersSeen(book, LoanPackage.Kind.CARDS, 2 * LoanPackage.STAY_AWAY);
            });
            check("fixture: the buyers of uninsured mortgages and of cards take none of what is offered" + form, book.appetite(LoanPackage.Kind.UNINSURED) == 0 && book.appetite(LoanPackage.Kind.CARDS) == 0,
                    book.appetite(LoanPackage.Kind.UNINSURED) + " " + book.appetite(LoanPackage.Kind.CARDS));
            b.open("bank/Lending");
            if (wide) b.wide();
            soldSaid(", with the buyers staying away", form, wide);
            // ...and the buyers of uninsured mortgages alone midway between PAY_LESS and STAY_AWAY: they take half of what they usually do.
            change(() -> {
                buyersSeen(book, LoanPackage.Kind.UNINSURED, (LoanPackage.PAY_LESS + LoanPackage.STAY_AWAY) / 2);
                buyersSeen(book, LoanPackage.Kind.CARDS, 1);
            });
            check("fixture: the buyers of uninsured mortgages take less than they usually do and the buyers of cards all of it" + form,
                    book.appetite(LoanPackage.Kind.UNINSURED) > 0 && book.appetite(LoanPackage.Kind.UNINSURED) < 1 && book.appetite(LoanPackage.Kind.CARDS) == 1,
                    book.appetite(LoanPackage.Kind.UNINSURED) + " " + book.appetite(LoanPackage.Kind.CARDS));
            b.open("bank/Lending");
            if (wide) b.wide();
            soldSaid(", with the buyers of uninsured mortgages taking less", form, wide);
            if (wide) b.panel();
            // The city as it was, for the other form and for the sections after this one.
            change(() -> {
                book.restore(was.forSave());
                bank.restoreMonthLines(lines);
            });
        }
    }

    /* ===== 8. Trade's figures and its doors ===== */

    /** Where each of the Overview's four figures leads (UX22: five stood over every page until then, THE CURRENCY and IN THE VAULT among them). */
    static final String[][] FIVE = {{"SOLD ABROAD", MoneyBench.GOODS}, {"BOUGHT ABROAD", MoneyBench.GOODS}, {"BALANCE", MoneyBench.MONTH}, {"EXCHANGE RATE", MoneyBench.VAULT}};

    /** What each "Open wide" of the two tabs opens on the wide page: its page, how its line starts, and how the fold's own line starts when it is open ("" where the table is under no fold); # is the count the line starts with. */
    static final String[][] WIDE = {
        {MoneyBench.MONTH, "Balance of payments", "details ▾  Balance of payments"}, {MoneyBench.GOODS, "World prices", "details ▾  World prices"},
        {MoneyBench.GOODS, "Price spread by product", "details ▾  Price spread by product"}, {MoneyBench.PARTNERS, "Currencies, rates, tonnage and distance", ""}, {MoneyBench.THE_RATE, "Exchange rate policy", "details ▾  Exchange rate policy"},
        {MoneyBench.RESERVES, "Monthly changes, policy rates, debt by currency and charts", "details ▾  Exchange and policy rate history"}, {MoneyBench.RESERVES, "Reserve coverage", "details ▾  Reserve coverage"},
        {"trade/nation", "# more goods and charts", "details ▾  # more goods"},
        {"bank/Lending", "Borrowers, risk and bonds", "details ▾  Corporate bond holdings"},
        {"bank/Funding", "Funding and branches", "details ▾  Funding and branches"},
        {"bank/Its books/statement", "Capital, payouts and ownership", "details ▾  Capital, payouts and ownership"}, {"bank/Its books", "Order book · Bids and asks", ""},
        {"bonds", "# bonds · Prices and holders", ""}, {"bonds", "One bond · Price and holders", ""}};

    static void trade() throws Exception {
        ForeignAccounts fx = g.getForeignAccounts();
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            out.println("--- 8. Trade's four figures, and the pages they open" + form + " ---");
            check("fixture: the month is counted, with something sold and bought", fx.isMonthCounted() && fx.getExports() > 0 && fx.tradeImports() > 0);
            List<String[]> five = b.tradeFigures();
            for (int i = 0; i < FIVE.length; i++) {
                String[] f = five.get(i);
                for (String page : new String[] {"trade/Overview"}) {
                    b.open(page);
                    if (wide) b.wide();
                    String says = b.figure(f[0]);
                    check(f[0] + " on " + page + form + " is the model's (" + f[1] + ")", wide ? says.contains(f[1].replace("−", "")) || says.startsWith(f[1]) : f[1].equals(says), says);
                    boolean pressed = b.press(f[0]);
                    check("...pressed, it opens " + FIVE[i][1], pressed && FIVE[i][1].equals(b.tradeAt()) && b.inPanel() == !wide, b.tradeAt());
                    if (wide) b.panel();
                }
            }
            out.println("--- 8. its chips and its partners" + form + " ---");
            b.open("trade/Overview");
            if (wide) b.wide();
            // UX22: the panel has the Overview's four doors in place of the strip (15 presses them); wide, the strip's four chips are still the pages.
            if (wide) for (String page : KeptBench.tradePages()) check("the chip \"" + page + "\" opens its page", b.pageChip(page) && ("trade/" + page).equals(b.tradeAt()), b.tradeAt());
            int first = b.partner();
            String named = g.getNations().name(first);
            for (String page : new String[] {"trade/Overview", MoneyBench.PARTNERS}) {
                for (String back : new String[] {"‹ All partners", "All partners"}) {
                    b.open(page);
                    if (wide) b.wide();
                    boolean pressed = !wide && "trade/Overview".equals(page) ? b.pressDocked(named) : b.press(named);
                    check(named + " on " + page + form + " opens its page", pressed && ("trade/nation:" + first).equals(b.tradeAt()) && b.inPanel() == !wide, b.tradeAt());
                    check("...and \"" + back + "\" the table", b.press(back) && MoneyBench.PARTNERS.equals(b.tradeAt()), b.tradeAt());
                    if (wide) b.panel();
                }
            }
            b.open("trade/Overview");
            if (wide) b.wide();
            check("\"All the partners\" opens the table", (wide ? b.press("All the partners") : b.pressDocked("All the partners")) && MoneyBench.PARTNERS.equals(b.tradeAt()), b.tradeAt());
            out.println("--- 8. its gauges and \"Buy reserves\" land on their cards" + form + " ---");
            double held = fx.getReserves();
            change(() -> vault(fx.monthlyImports() * ForeignAccounts.THIN_COVER / 2));
            check("fixture: the vault would last less than " + ForeignAccounts.THIN_COVER + " months of imports", fx.importCover() < ForeignAccounts.THIN_COVER && fx.monthlyImports() > 0, String.valueOf(fx.importCover()));
            for (String[] d : new String[][] {{"trade/Overview", "IMPORT COVER", MoneyBench.COVER}, {"trade/Overview", "FOREIGN DEPOSIT COVER", MoneyBench.LEAVE}}) {
                b.open(d[0]);
                if (wide) b.wide();
                check(d[1] + " opens the reserves with its card in view" + form, b.press(d[1]) && MoneyBench.RESERVES.equals(b.tradeAt()) && b.tradeInView(d[2]), b.tradeAt());
                if (wide) b.panel();
            }
            b.open(MoneyBench.RESERVES);
            if (wide) b.wide();
            b.exchangeOn(false);
            check("fixture: the exchange is on selling", !b.buying());
            check("\"Buy reserves\" lands on the exchange, on buying" + form, b.press("Buy reserves") && MoneyBench.RESERVES.equals(b.tradeAt()) && b.buying() && b.tradeInView(MoneyBench.EXCHANGE), b.tradeAt() + " " + b.buying());
            if (wide) b.panel();
            change(() -> vault(held));
            for (String[] d : new String[][] {{"alert: reserves", MoneyBench.RESERVES, MoneyBench.EXCHANGE}, {"alert: the money that can leave", MoneyBench.RESERVES, MoneyBench.LEAVE},
                    {"alert: the dollar debt", MoneyBench.THE_RATE, MoneyBench.DEBT}}) {
                b.open("central/Overview");
                if (wide) b.wide();
                b.door(d[0]);
                check("the " + d[0].replace("alert: ", "alerts' link to ") + " lands on " + d[1] + " with its card in view" + form, d[1].equals(b.tradeAt()) && b.tradeInView(d[2]), b.tradeAt());
                if (wide) b.panel();
            }
        }

        out.println("--- 8. every \"Open wide\" opens the table it names ---");
        List<String> pages = new ArrayList<>(b.pages());
        java.util.Set<String> met = new java.util.TreeSet<>();
        for (String page : pages) {
            b.open(page);
            for (String line : b.wideLines()) {
                String[] w = null;
                String n = line.replaceFirst("^(\\d+) .*", "$1"), said = line.replaceFirst("^\\d+ ", "# ");
                for (String[] k : WIDE) if (w == null && k[0].equals(page) && said.startsWith(k[1])) w = k;
                check(page + ": \"" + line + "\" is a line this check knows", w != null);
                if (w == null) continue;
                b.shutFolds();
                b.open(page);
                boolean shut = b.words().stream().noneMatch(x -> x.startsWith("details ▾"));
                boolean opened = b.openWide(line) && !b.inPanel();
                List<String> words = b.words();
                String fold = w[2].replace("#", n);
                check("...it opens the page wide" + (fold.isEmpty() ? "" : ", its table on show"), shut && opened && (fold.isEmpty() || words.stream().anyMatch(x -> x.startsWith(fold))),
                        words.stream().filter(x -> x.startsWith("details")).toList().toString());
                if (w[1].equals("Reserve coverage"))
                    check("WRD1-C 24 the open reserve table shows all three claims and the deductions", words.containsAll(List.of("City debt abroad",
                            "Withdrawable foreign deposits", "Local wholesale bank debt",
                            "Treasury position is reserves less city debt abroad. Net reserves also deduct withdrawable foreign deposits and local wholesale bank debt.")), words.toString());
                if (page.equals("bank/Lending"))
                    check("pricing assumptions stay visible beside the quote table", words.contains("Prime term")
                            && words.contains(Bank.PRIME_TERM_MONTHS + " months") && words.contains("Loss given default")
                            && words.contains("Required return") && words.contains("Expected losses in prime"), words.toString());
                if (page.equals("bank/Its books/statement"))
                    check("the statement retains the payout limits and the rescue-share exception",
                            words.contains("Listed rescue shares · Manual sales only") && words.contains("+ 1/12 of excess monthly")
                            && words.contains(Bank.RESTORATION_MONTHS + " months at or above minimum")
                            && words.contains(String.format("%.0f%% of net profit", Bank.PAYOUT_IN_BAND * 100)), words.toString());
                met.add(w[0] + "/" + w[1]);
                b.panel();
            }
        }
        check("the lines there are to open: " + met.size() + " of " + WIDE.length + ", those of every page of Trade among them", met.containsAll(List.of(MoneyBench.MONTH + "/Balance of payments",
                MoneyBench.GOODS + "/World prices", MoneyBench.GOODS + "/Price spread by product", MoneyBench.PARTNERS + "/Currencies, rates, tonnage and distance", MoneyBench.THE_RATE + "/Exchange rate policy",
                MoneyBench.RESERVES + "/Monthly changes, policy rates, debt by currency and charts", MoneyBench.RESERVES + "/Reserve coverage", "trade/nation/# more goods and charts")), met.toString());

        out.println("--- 8. the map's door ---");
        b.open("bank/Overview");
        int far = b.stranger();
        check("the map's card of a nation: \"Its trade with us\" opens the nation's page", b.mapDoor(far) && ("trade/nation:" + far).equals(b.tradeAt()) && b.inPanel(), b.tradeAt());

        out.println("--- 8. a nation's figures ---");
        int fell = 0, rose = 0, missing = 0;
        for (int n = 1; n <= g.getNations().count(); n++) {
            PartnersView.Page p = PartnersView.nation(g, n);
            if (p == null || Double.isNaN(p.inflation())) { if (p != null) missing = n; continue; }
            if (Math.round(p.inflation() * 1000) < 0 && fell == 0) fell = n;
            if (Math.round(p.inflation() * 1000) > 0 && rose == 0) rose = n;
        }
        out.println("  a fall in prices: " + name(fell) + "; a rise: " + name(rose) + "; none in the file: " + name(missing));
        for (int n : new int[] {fell, rose}) {
            if (n == 0) continue;
            b.openNation(n);
            double share = PartnersView.nation(g, n).inflation();
            String want = String.format(java.util.Locale.US, "%.1f%%", share * 100);
            check(name(n) + "'s page has its prices, " + want, want.equals(b.figure("Prices")), b.figure("Prices"));
        }
        if (missing > 0) {
            b.openNation(missing);
            check(name(missing) + "'s page has no figure of prices", b.figure("Prices").isEmpty(), b.figure("Prices"));
        }
        for (String[] c : new String[][] {{"-0.9%", "-0.9%"}, {"-12.4%", "-12.4%"}, {"3.1%", "3.1%"}, {"0.0%", "0.0%"}, {"-", null}}) {
            List<String[]> f = MoneyBench.nationFigures(List.of(new NationsMap.Row("This year", "+1.0% real · " + c[0] + " prices", "")));
            List<String> prices = f.stream().filter(x -> x[0].equals("Prices")).map(x -> x[1]).toList();
            check("\"" + c[0] + " prices\" is " + (c[1] == null ? "no figure" : "the figure " + c[1]), prices.equals(c[1] == null ? List.of() : List.of(c[1])), prices.toString());
        }
        List<String[]> none = MoneyBench.nationFigures(List.of(new NationsMap.Row("GDP", "-", ""), new NationsMap.Row("GDP a head", "US$-", ""), new NationsMap.Row("This year", "-", "")));
        check("a nation the file has no figures for has none", none.isEmpty(), none.stream().map(x -> x[0]).toList().toString());
        List<String[]> half = MoneyBench.nationFigures(List.of(new NationsMap.Row("This year", "- real · 2.0% prices", "")));
        check("...and one with no growth and a price has the price alone", half.size() == 1 && half.get(0)[0].equals("Prices"), half.stream().map(x -> x[0]).toList().toString());

        out.println("--- 8. whose the vault is, and what is owed in a money it has none of ---");
        CapitalFlows hot = g.getCapitalFlows();
        double[] flows = hot.toSaveArray();
        change(() -> {
            vault(50_000);
            hot.setStockForTest(1_000);
        });
        b.open(MoneyBench.RESERVES);
        check("fixture: the vault holds something and money is parked against it", fx.getReserves() > 0 && hot.getStock() > 0);
        List<String> claims = b.words();
        check("WRD1-C 24 withdrawable deposits have a key and a row", java.util.Collections.frequency(claims, "Withdrawable foreign deposits") == 2, claims.toString());
        int net = claims.lastIndexOf("Net reserves");
        check("WRD1-C 24 the reserve card shows the city's net reserves", net >= 0 && net + 1 < claims.size()
                && claims.get(net + 1).startsWith(b.tradeD(g.getOwnReserves())), claims.toString());
        List<javafx.scene.Node> own = b.nodesOf("Treasury position");
        change(() -> hot.setStockForTest(0));
        check("...and none when there is none", !b.words().contains("Withdrawable foreign deposits"));
        check("...and the lines that stay are the nodes they were", own.size() == 1 && b.nodesOf("Treasury position").equals(own));
        change(() -> hot.restore(flows));
        String said = owe("CHF");
        double owes = g.getDebtManager().getForeignPrincipalIn("CHF");
        int k = ForeignAccounts.moneyIndex("CHF");
        check("fixture: the city owes francs (" + owes + ") and holds none (it said \"" + said + "\")", owes > 0 && fx.getHolding(k) == 0);
        b.open(MoneyBench.RESERVES);
        check("WRD1-C 24 the key and row include franc debt in city debt abroad", fx.getForeignDebt() > 0
                && java.util.Collections.frequency(b.words(), "City debt abroad") == 2, b.words().toString());
        check("the vault's card in the panel says what is owed in a money it has none of", b.words().stream().anyMatch(w -> w.startsWith("Debt in currencies with no reserves")), b.words().toString());
        change(() -> vault(0));
        check("fixture: the vault is empty", fx.getReserves() == 0);
        b.open(MoneyBench.RESERVES);
        check("...and has the door to the wide table with the vault empty", b.words().contains("No reserves") && b.wideLines().stream().anyMatch(l -> l.startsWith("Monthly changes, policy rates, debt by currency and charts")), b.wideLines().toString());
        String usdSaid = owe("USD");
        check("fixture: the city owes dollars too (it said \"" + usdSaid + "\"), and holds none", g.getDebtManager().getForeignPrincipalIn("USD") > 0 && fx.getHolding(0) == 0);
        b.open(MoneyBench.RESERVES);
        String owedLine = b.words().stream().filter(w -> w.startsWith("Debt in currencies with no reserves")).findFirst().orElse("");
        check("...and the dollars owed are said once, with no bracket of themselves", owedLine.contains("US$") && repeats(owedLine) == 0, owedLine);
    }

    /* ===== 15. Trade's overview and the vault and the $ (UX22) ===== */

    /** A button of the floor card pressed where the form has it: docked beside the panel, or in the wide page's column. */
    static boolean floor(String starts) throws Exception { return b.pressFloor(starts); }

    /** The labels on each shock card, independent of the explanatory tooltip and the other gauges on the vault page. */
    static void shockLimits(List<String> words, String page) {
        check("WRD1-C 5 the import warning and both limits are on " + page, words.contains(String.format(
                "IMPORT COVER · crisis pricing\nLimits %.0f, %.0f months", ForeignAccounts.THIN_COVER, ForeignAccounts.COMFORTABLE_COVER)), words.toString());
        String run = String.format("\nRun risk <%.0f%%", CapitalFlows.PANIC_BACKING * 100);
        check("WRD1-C 5 the run limit is on " + page, words.stream().anyMatch(w -> w.startsWith("FOREIGN DEPOSIT COVER") && w.endsWith(run)), words.toString());
        String parity = String.format("\nLimits %.0f%%, %.0f%%", ForeignAccounts.PARITY_WATCH * 100, ForeignAccounts.PARITY_FAR * 100);
        check("WRD1-C 5 both parity limits are on " + page, words.stream().anyMatch(w -> w.startsWith("FROM PARITY") && w.endsWith(parity)), words.toString());
    }

    static void tradeOverviewAndVault() throws Exception {
        FollowBench.fx(() -> {
            MoneyBench.tradeReadings(MoneyPagesCheck::check);
            return null;
        });
        found(MONTHS);
        ForeignAccounts fx = g.getForeignAccounts();
        CapitalFlows hot = g.getCapitalFlows();
        VaultFloor order = g.getVaultFloor();
        double held = fx.getReserves();
        int six = VaultFloor.MONTHS_CHOICES[2];
        double least = VaultFloor.SHARE_CHOICES[0];
        for (boolean wide : new boolean[] {false, true}) {
            String form = wide ? ", wide" : ", in the panel";
            out.println("--- 15: Trade's overview and the vault and the $ (UX22)" + form + " ---");
            change(() -> {
                vault(fx.monthlyImports() * ForeignAccounts.THIN_COVER / 2);
                g.setVaultFloor(0, VaultFloor.DEFAULT_SHARE);
            });
            check("fixture: the town imports, its vault would last under " + ForeignAccounts.THIN_COVER + " months and the treasury has cash (cover "
                    + String.format("%.2f", fx.importCover()) + ")", fx.monthlyImports() > 0 && fx.importCover() < ForeignAccounts.THIN_COVER && g.getCash() > 0);

            // The verdict: the three gauges, each the model's figure and colour; the card red when two are.
            b.open("trade/Overview");
            if (wide) b.wide();
            List<String[]> gauges = b.gauges();
            shockLimits(b.words(), "the Overview" + form);
            int cover = ForeignAccounts.coverLevel(fx.importCover());
            check("the cover gauge is red under " + ForeignAccounts.THIN_COVER + " months, as the model's coverLevel reads it" + form,
                    cover == 2 && MoneyBench.BAD.equals(gauges.get(0)[2]) && b.words().contains(gauges.get(0)[0]), gauges.get(0)[2] + " " + gauges.get(0)[0]);
            boolean parked = hot.getStock() > 0;
            double backing = parked ? fx.getReserves() / hot.getStock() : 0;
            String backTone = !parked ? "" : backing < CapitalFlows.PANIC_BACKING ? MoneyBench.BAD : backing < 1 ? MoneyBench.WARN : MoneyBench.GOOD;
            check("the backing gauge is " + (parked ? "the colour of " + String.format("%.0f%%", backing * 100) + " backed" : "not measured with nothing parked") + form,
                    backTone.equals(gauges.get(1)[2]) && (!parked || b.words().contains(gauges.get(1)[0])), gauges.get(1)[2] + " " + gauges.get(1)[0]);
            int parity = fx.isPinned() ? -1 : ForeignAccounts.parityLevel(fx.deviationFromParity());
            check("the parity gauge is red past " + ForeignAccounts.PARITY_FAR * 100 + "%, amber past " + ForeignAccounts.PARITY_WATCH * 100 + "%, as the model's parityLevel reads it" + form,
                    MoneyBench.BAD.equals(gauges.get(2)[2]) == (parity == 2) && MoneyBench.WARN.equals(gauges.get(2)[2]) == (parity == 1) && b.words().contains(gauges.get(2)[0]),
                    gauges.get(2)[2] + " " + gauges.get(2)[0]);
            int red = (cover == 2 ? 1 : 0) + (parked && backing < CapitalFlows.PANIC_BACKING ? 1 : 0) + (parity == 2 ? 1 : 0);
            String[] verdict = b.verdictWords();
            check("the verdict's card is red when two of the three are (" + red + " red)" + form, (red >= 2) == MoneyBench.BAD.equals(verdict[2]), String.join(" | ", verdict));
            check("...and its tag counts them", red == 0 || verdict[1].equals(red + " of 3 red"), verdict[1]);
            check("...and each gauge opens its card on the vault page" + form, b.press("IMPORT COVER") && MoneyBench.VAULT.equals(b.tradeAt()) && b.tradeInView(MoneyBench.COVER), b.tradeAt());
            if (wide) b.panel();

            // The four doors land on their pages (The month on its statement, wide).
            for (String[] d : new String[][] {{"What we trade", MoneyBench.GOODS, "What we trade"}, {"Partners", MoneyBench.PARTNERS, "Partners"}, {"The vault", MoneyBench.VAULT, "The vault"}, {"The month", MoneyBench.MONTH, "The month"}}) {
                b.open("trade/Overview");
                if (wide) b.wide();
                boolean pressed = b.pressTradeDoor(d[0]);
                boolean statement = d[2].equals("The month");
                check("the Overview's door \"" + d[2] + "\" (its line \"" + d[0] + "\") lands on " + d[1] + (statement ? ", wide, with the statement open" : "") + form,
                        pressed && d[1].equals(b.tradeAt()) && (!statement || !b.inPanel() && b.words().stream().anyMatch(w -> w.startsWith("details ▾  Balance of payments"))), b.tradeAt());
                b.panel();
            }

            // The partners: docked in the panel, a card of the column wide.
            b.open("trade/Overview");
            if (wide) b.wide();
            if (!wide) {
                String first = g.getNations().name(b.partner());
                check("the partners are docked in the panel, the first of them (" + first + ") on the card with its sold and bought",
                        MoneyBench.TRADE_DOCK.equals(b.docked()) && b.dockedWords().contains(first)
                                && b.dockedWords().stream().anyMatch(w -> w.startsWith("sold ") || w.startsWith("bought ")), b.docked() + " " + b.dockedWords());
                check("...and none of the dock's words is cut or over another", b.dockFaults().isEmpty(), b.dockFaults().toString());
            } else {
                check("wide the partners are a card of the page's column and nothing is docked", b.docked() == null && b.words().contains("OUR PARTNERS THIS MONTH"), String.valueOf(b.docked()));
            }

            // The vault page: the cover's lines at the model's constants, the exchange's steps, the rate's lines, the door to the dials, the years, whose it is.
            b.open(MoneyBench.VAULT);
            if (wide) b.wide();
            List<String> words = b.words();
            shockLimits(words, "the vault page" + form);
            String thresholds = b.tradeThresholds();
            check("on the vault page the cover's lines stand at THIN_COVER and COMFORTABLE_COVER" + form,
                    words.contains(String.format("%.0f months", ForeignAccounts.THIN_COVER)) && words.contains(String.format("%.0f months", ForeignAccounts.COMFORTABLE_COVER))
                            && thresholds.lines().anyMatch(String.format("Thresholds %.0f and %.0f months", ForeignAccounts.THIN_COVER, ForeignAccounts.COMFORTABLE_COVER)::equals), words + " " + thresholds);
            check("the deposit cover warning uses PANIC_BACKING" + form,
                    thresholds.lines().anyMatch(String.format("Run risk below %.0f%%", CapitalFlows.PANIC_BACKING * 100)::equals), thresholds);
            check("...with the exchange's own steps to each: " + b.tradeSigned(fx.toCover(ForeignAccounts.THIN_COVER)) + " and " + b.tradeSigned(fx.toCover(ForeignAccounts.COMFORTABLE_COVER)) + form,
                    words.contains(String.format("to %.0f months  %s", ForeignAccounts.THIN_COVER, b.tradeSigned(fx.toCover(ForeignAccounts.THIN_COVER))))
                            && words.contains(String.format("to %.0f months  %s", ForeignAccounts.COMFORTABLE_COVER, b.tradeSigned(fx.toCover(ForeignAccounts.COMFORTABLE_COVER)))), words.toString());
            check("the rate's lines stand at PARITY_WATCH and PARITY_FAR" + form,
                    thresholds.lines().anyMatch(String.format("Thresholds %.0f%% and %.0f%%", ForeignAccounts.PARITY_WATCH * 100, ForeignAccounts.PARITY_FAR * 100)::equals), thresholds);
            check("the vault page's four figures are the model's" + form, figuresAre(b.vaultFigures(), wide));
            check("the ten years and whose it is are on the page" + form, words.contains("THE RATE OVER TIME") && words.contains("RESERVE OWNERSHIP"), words.toString());
            check("\"how it is set: The dials\" opens the central bank's dials on the currency's row" + form,
                    b.press("how it is set") && MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(MoneyBench.CURRENCY_DIAL), b.bankAt());
            if (wide) b.panel();

            // The floor under the vault.
            b.open(MoneyBench.VAULT);
            if (wide) b.wide();
            check("the cover's chip says the order is off" + form, !order.isOn() && b.words().contains("Keep a floor") && b.words().contains("off"), b.words().toString());
            check("...pressed, it opens the floor" + form, b.press("Keep a floor") && (wide ? b.words().contains("A FLOOR UNDER THE VAULT") : MoneyBench.FLOOR_DOCK.equals(b.docked())), String.valueOf(b.docked()));
            List<String> card = wide ? b.words() : b.dockedWords();
            check("with the order off the floor says off and would buy nothing: the getter says " + g.vaultFloorWouldBuy() + form,
                    g.vaultFloorWouldBuy() == 0 && card.contains("off") && card.contains(b.tradeD(0)), card.toString());
            boolean set = floor(six + " months") && floor(String.format("%.1f%%", least * 100)) && floor("Keep the floor");
            check("set from the card to " + six + " months at the least share (" + least + "), it sets the model's order" + form,
                    set && order.getMonths() == six && order.getShare() == least && order.isOn(), order.getMonths() + " " + order.getShare());
            double would = g.vaultFloorWouldBuy();
            card = wide ? b.words() : b.dockedWords();
            check("fixture: the order would buy something (" + would + ")", would > 0);
            check("the card's \"this month it would buy\" is the getter's, as the screen writes money (" + b.tradeD(would) + ")" + form, card.contains(b.tradeD(would)), card.toString());
            month();
            b.open(MoneyBench.VAULT);
            if (wide) b.wide();
            // Opening the page shuts the floor (MoneyBench.open): the chip opens it again, on the order as it stands.
            b.press("Keep a floor");
            double bought = order.getBoughtThisMonth();
            card = wide ? b.words() : b.dockedWords();
            check("after a month the card's \"bought this month\" is the getter's (" + b.tradeD(bought) + ")" + form, bought > 0 && card.contains(b.tradeD(bought)), card.toString());
            check("...and \"since the city began\" is getBoughtLife (" + b.tradeD(order.getBoughtLife()) + ")", card.contains(b.tradeD(order.getBoughtLife())), card.toString());
            if (!wide) check("the dock's words are none of them cut or over another", b.dockFaults().isEmpty(), b.dockFaults().toString());
            floor("Cancel");
            change(() -> {
                vault(held);
                g.setVaultFloor(0, VaultFloor.DEFAULT_SHARE);
            });
            if (wide) b.panel();
        }
    }

    /** The vault page's four figures stand on it, each the model's. */
    static boolean figuresAre(List<String[]> four, boolean wide) throws Exception {
        for (String[] f : four) {
            String says = b.figure(f[0]);
            if (!(wide ? says.contains(f[1].replace("−", "")) || says.startsWith(f[1]) : f[1].equals(says))) return false;
        }
        return true;
    }

    /* ===== 16. what we trade, by partner (UX22) ===== */

    /** What the panel's Partners table held each figure column to before it fitted them (PartnersPage's 76 px): a figure wider than this is what it cut. */
    static final double HELD_BEFORE = 76;

    /** A figure wider than HELD_BEFORE in the table's font: what the city's short way of writing money never gives it, put into a cell to see the columns grow. */
    static final String WIDE_FIGURE = "D$376,361,067,238,000";

    /** Two Sankeys are the same flow: the same nodes in the same places with the same figures and doors, and the same bands (the drawn one's labels may be shortened). */
    static boolean sameFlow(Sankey got, Sankey want) {
        if (got == null || got.nodes().size() != want.nodes().size() || !got.links().equals(want.links())) return false;
        for (Sankey.Node n : want.nodes()) {
            Sankey.Node o = got.node(n.key());
            if (o == null || o.column() != n.column() || !java.util.Objects.equals(o.door(), n.door()) || !same(got.value(n.key()), want.value(n.key()))) return false;
        }
        return true;
    }

    static void tradeByPartner() throws Exception {
        for (boolean wide : new boolean[] {false, true}) {
            // Each form on the same town: a month's redraw below moves it, and a month in January is a year of one month.
            found(MONTHS);
            String form = wide ? ", wide" : ", in the panel";
            out.println("--- 16: what we trade, by partner (UX22)" + form + " ---");
            PartnerTrade.Snapshot snap = g.getPartnerTrade();
            Sankey year = TradeFlow.byPartner(snap), month = TradeFlow.byPartnerMonth(snap);
            check("fixture: the town has traded with nations this year and in the month last counted, and the two are not the same drawing" + form,
                    snap != null && !year.empty() && !month.empty() && !sameFlow(year, month), snap == null ? "no snapshot" : year.nodes().size() + " nodes, " + month.nodes().size() + " in the month");
            Sankey river = TradeRiver.of(g.getForeignAccounts(), g.getTradeByGood());
            b.open(MoneyBench.GOODS);
            if (wide) b.wide();
            List<Sankey> drawn = b.sankeys(false);
            check("What we trade draws two Sankeys, the goods by partner and the month's river beside it" + form, drawn.size() == 2, String.valueOf(drawn.size()));
            check("the goods by partner is TradeFlow.byPartner of the partners' snapshot: every node in its place with its figure, and every band" + form,
                    !drawn.isEmpty() && sameFlow(drawn.get(0), year), drawn.isEmpty() ? "none" : drawn.get(0).nodes().size() + " nodes against " + year.nodes().size());
            check("...the river beside it is the one the month draws, TradeRiver.of the month's accounts" + form, drawn.size() > 1 && sameFlow(drawn.get(1), river));
            check("...both are painted" + form, b.sankeyParts(false) > 0);
            check("...no name wraps to a second line, which would cut the figure under it" + form, b.sankeyWraps().isEmpty(), b.sankeyWraps().toString());
            whole("What we trade by partner" + form);
            List<String> words = b.words();
            check("the chip is Month | This year, with This year on, and the year's foot says what it counts" + form, !b.tradeMonth() && words.contains("Month") && words.contains("This year")
                    && words.stream().anyMatch(w -> w.startsWith("Bought ") && w.endsWith(" this year · Goods only")), words.toString());
            check("today's figures stay on the page: the month's goods as bars, the ten years and the record since founding" + form,
                    words.contains("MONTHLY TRADE") && words.contains("THE LAST TEN YEARS") && words.contains("SINCE FOUNDING"), words.toString());

            // The month: the partners' month on its own sums, said so.
            check("the chip's Month is pressed" + form, b.pageChip("Month") && b.tradeMonth());
            List<Sankey> then = b.sankeys(false);
            check("Month draws TradeFlow.byPartnerMonth, and the river beside it is as it was" + form, then.size() == 2 && sameFlow(then.get(0), month) && sameFlow(then.get(1), river), String.valueOf(then.size()));
            check("...a line under it says the partners' month is held to its own sums and does not foot to the balance of payments yet" + form,
                    b.words().stream().anyMatch(w -> w.startsWith("Goods · ") && w.contains("Different totals and scales")), b.words().toString());
            check("...and the goods to the edge, off the businesses' own books, are still the bars on the page" + form, b.words().contains("MONTHLY TRADE"));
            check("...no name wraps in the month's drawing" + form, b.sankeyWraps().isEmpty(), b.sankeyWraps().toString());
            whole("What we trade by partner, the month" + form);
            month();
            check("a month's redraw keeps the chip on Month, and draws the month it has struck" + form, b.tradeMonth() && sameFlow(b.sankeys(false).get(0), TradeFlow.byPartnerMonth(g.getPartnerTrade())));
            check("This year is pressed, and the year's drawing comes back" + form, b.pageChip("This year") && !b.tradeMonth() && sameFlow(b.sankeys(false).get(0), TradeFlow.byPartner(g.getPartnerTrade())));

            // A nation's node opens Partners.
            Sankey now = b.sankeys(false).get(0);
            Sankey.Node nation = null;
            for (Sankey.Node n : now.nodes()) if (nation == null && TradeFlow.PARTNERS_DOOR.equals(n.door())) nation = n;
            check("a nation's node pressed opens Partners" + form, nation != null && b.tapSankey(nation.key()) && MoneyBench.PARTNERS.equals(b.tradeAt()), nation == null ? "no nation node" : b.tradeAt());
            if (wide) b.panel();
        }

        // Partners' panel table, on the city of millions on a peg, as section 2 builds it - where the figures are the widest the city writes.
        found(MONTHS);
        out.println("--- 16: Partners' panel table is as wide as its widest figure (UX22) ---");
        quietly(() -> b.frame.change(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (TIMES - 1), true);
        }));
        quietly(() -> b.frame.change(() -> g.setCurrencyRegime(ForeignAccounts.Regime.PEG)));
        month();
        for (double[] w : WINDOWS) {
            String size = String.format(" at %.0f x %.0f", w[0], w[1]);
            b.frame.size(w[0], w[1]);
            b.open("trade/Partners/all");
            check("fixture: the table is the panel's, with nations in it" + size, b.inPanel() && b.partnersFigureWidth("nation") > 0, b.inPanel() + " " + b.partnersFigureWidth("nation"));
            check("no figure column of the table is narrower than its widest figure: none runs over its neighbour or ends away from its column's edge" + size,
                    b.partnersColumnFaults("nation").isEmpty(), b.partnersColumnFaults("nation").toString());
            List<String> grown = b.partnersColumnFaultsWith("nation", WIDE_FIGURE, HELD_BEFORE);
            check("what the fit is worth: with a figure of " + WIDE_FIGURE.length() + " characters in its first row, past the " + HELD_BEFORE + " px the columns were held to, the figure columns grow to it and none runs over its neighbour" + size, grown.isEmpty(), grown.toString());
            whole("Partners' panel table" + size);
            b.open("trade/nation");
            check("a nation's page: its goods table, in the panel, has no column narrower than its widest figure either" + size,
                    b.partnersFigureWidth("good") > 0 && b.partnersColumnFaults("good").isEmpty(), b.partnersFigureWidth("good") + " " + b.partnersColumnFaults("good"));
            whole("A nation's page" + size);
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        found(MONTHS);
    }

    /** How many of a line's parts "a (b)" have b the same as a: a figure said twice. */
    static int repeats(String line) {
        int n = 0;
        for (String part : line.replaceFirst("^[^:]*: ", "").replaceFirst("\\.$", "").split(" · ")) {
            int at = part.indexOf(" (");
            if (at > 0 && part.endsWith(")") && part.substring(0, at).equals(part.substring(at + 2, part.length() - 1))) n++;
        }
        return n;
    }

    /** The vault put at this much of the city's money. */
    static void vault(double local) {
        ForeignAccounts fx = g.getForeignAccounts();
        fx.sellReserves(Double.MAX_VALUE);
        fx.buyReserves(local);
    }

    /** The city owing in a money, by the desk abroad, and the proceeds not kept: what it said. */
    static String owe(String code) throws Exception {
        String[] said = new String[1];
        quietly(() -> FollowBench.fx(() -> {
            DebtMoneysCheck.open(g);
            said[0] = g.handleForeignLogic("Term", code, DebtMoneysCheck.askIn(g, code), 10, 100, false);
            return null;
        }));
        return said[0];
    }

    static String name(int nation) { return nation == 0 ? "none" : g.getNations().name(nation); }
}
