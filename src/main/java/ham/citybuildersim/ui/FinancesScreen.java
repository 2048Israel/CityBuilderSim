package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.ui.Pieces.Column;
import ham.citybuildersim.ui.Pieces.Segment;
import ham.citybuildersim.ui.Pieces.Tick;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The Finances tab: what the city owes and when it falls due, what its paper
 * costs and who holds it, why its money costs what it does, every piece and
 * what it would cost to retire, borrowing at home and abroad, the money
 * itself, the businesses' bond market and the city's fund - a hub and six
 * areas under five figures.
 *
 * WHY, and why it looks like this (0.7.32). Split out of UserInterface on
 * 2026-09-18 with its banners verbatim, it was a 560 px statement column:
 * six rows on a landing, thirteen pages of lines and some seventy
 * paragraphs, two settings repeated on three pages, and a ladder that
 * called its "later" bin "year 13" and labelled its bars a year early.
 * Jerus, on the screens not yet redone: "the others are still full of text
 * and the design could be more intuitive and fun". Redrawn in Build's style
 * (the project's spec-finances-0732.md): the hub is the debt's dashboard -
 * the ladder by calendar year with NEXT DUE beside it (the 0.7.24 card,
 * folded in), the rollover and the bank's rescue said once each, and the six
 * areas as cards; every page leads with the one picture that answers its
 * question; the paragraphs are behind an (i) and the old tables behind
 * "details". The figures are the model's: the ladder, the next twelve
 * months, the coupon and each kind's principal are DebtManager's (0.7.32),
 * the rollover's cash Rollover.Plan's, the bond market's sums BondMarket's.
 * One verdict each: TREASURY in NEEDS YOU's colour, OWED red only when the
 * market has priced the city out, NEXT DUE by FALLS DUE's line, the service
 * bands CityNeeds' constants. Local money is written in the city's one sign
 * (UX8), and dollars "US$".
 *
 * The shell sets the area and page back to the hub (financeArea,
 * financePage; its resetSection()) before the rail and the header's money
 * block open showFinanceMenu(), and Government's doors set them and call it
 * too (GovernmentScreen.openFinances()); open() is every other door in.
 * THE DEBT RESULT - what an issue booked, shown after it - came here from
 * the build cards on 2026-09-18, because it is this tab's.
 */
final class FinancesScreen {

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    final UserInterface ui;

    FinancesScreen(UserInterface ui) {
        this.ui = ui;
        this.fundScreen = new FundScreen(ui, this);
        this.panel = new FinancesPanel(this);
        this.borrowScreen = new BorrowScreen(ui, this);
        this.borrowChips = new CapChips(() -> borrowCap, cap -> borrowCap = cap, this::showFinanceMenu, ui::redrawSoon);
        this.rolloverChips = new CapChips(() -> ui.game.getRolloverCap(), cap -> ui.game.setRolloverCap(cap),
                this::showFinanceMenu, ui::redrawSoon);
    }

    /** The city's fund's pages and a security's (0.7.39): the area is drawn by its own class. */
    final FundScreen fundScreen;

    /** The frame round these pages in the panel (UX11): their figures and tabs, the column they are drawn in, the hub's doors. */
    final FinancesPanel panel;

    /** Whether the page is drawn in the panel rather than on the wide sheet (UX11): the frame's to say, asked at each draw. */
    boolean narrow() { return ui.narrowNow(); }

    /** The nodes this screen made at its last draw, handed back to it at the next (KP5; study UP4, docs/studies/spec-screens-in-place.md). */
    final Kept.Pool pool = new Kept.Pool();

    /** Every node is made new at the next draw - the pictures on the pages with them: another city opened (UserInterface.anotherCity()). */
    void forget() {
        pool.forget();
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): nothing is asked, typed or being closed, no line or book of the last city's is open, and the fund's page is its own. */
    void leaveCity() {
        borrowScreen.leaveCity();
        borrowChips.leaveCity();
        rolloverChips.leaveCity();
        askTyping = false;
        closing = null;
        closeFaceText = "";
        closeMaxText = "";
        closeTyping = 0;
        lineOpen = null;
        closeFromLine = false;
        bookBondId = -1;
        bookYear = 0;
        bookOn = false;
        owesByHolder = false;
        standing = null;
        wasNarrow = false;
        bondAsked = "";
        fundAsk = 0;
        fundScreen.leaveCity();
    }

    /* =====================================================================
       FINANCES

       WHAT IT WAS: one long page of buttons, then (2026-09) a landing of six
       rows in a 560 px column, each opening a strip of statement pages.

       WHAT IT IS (0.7.32): a hub and six areas, each answering one question.

         THE HUB        what does the city owe, when does it fall due, and
                        what happens when it does? The ladder, NEXT DUE, the
                        rollover and the rescue, and the six areas as cards.
         THE POSITION   can the city carry it, and does the market mind?
                        Overview, Debt service, Home & abroad, Your rate.
         THE BOOK       what is each piece, and what would it cost to retire?
                        One page, a desk since CD6: every line a row, and a
                        page for each line, which has Close it now (CD4).
         BORROW        what would this paper cost, and what would it do to
                        the city? At home, Abroad - BorrowScreen's (UX15).
         MONEY          who made the money, and how much is there (0.7.0)?
         THE BOND       who borrows on the market, and who lends to them
         MARKET         (0.7.12)? Every issue, a bond's book.
         THE CITY'S     what does it hold, what did it cost, and what has it
         FUND           made (0.7.14; 0.7.39)? Portfolio, Search, Activity,
                        Rules & cash, and a page a security - FundScreen's.

       THE BANK IS NOT HERE ANY MORE. Jerus: "i think we are going to have 11
       rails, bank is its own thing." It is a rail tab now.
       ===================================================================== */

    /** Which area is open; null is the hub. */
    String financeArea = null;
    /** The page an area opens on when none is named: the first of any area's pages that is called this. */
    static final String FINANCE_HOME  = "Overview";
    String financePage = FINANCE_HOME;

    /** Which way the hub's OWES column is cut (UX22): false by line, true by holder. A field of the screen, so a redraw keeps the player's choice. */
    boolean owesByHolder;

    /** The standing order whose choices stand open on the hub (UX22): STANDING_ROLLOVER, STANDING_CAP or STANDING_RESCUE, or null for none; pressing its chip again closes it. A field, so a redraw keeps it. */
    String standing;

    /** The six areas, in the hub's order. */
    static final String[] AREAS = {"The position", "The book", "Borrow", "Money", "The bond market", "The city's fund"};

    /** The position is one page of cards since UX22 (mockup 3 of study UX19C; four tabs until then, "The ladder" the hub's hero since 0.7.32): its jump chips take the place of the tabs. */
    static final String[] POSITION_PAGES = {FINANCE_HOME};
    /** ...and its icon (a page of one has no tab to wear it). */
    static final String[] POSITION_ICONS = {Icons.OVERVIEW};
    /** The position's cards, by the key a door scrolls to (the hub's LADDER and RESCUE are the same kind): the debt service, who holds the paper, and the rate. */
    static final String SERVICE_CARD = "#service", HOLDERS_CARD = "#holders", RATE_CARD = "#rate";
    /** The jump chips under the position's head (UX22), each with its icon and the card it scrolls to. */
    static final String[] JUMP_CHIPS = {"Debt service", "Who holds it", "Your rate"};
    static final String[] JUMP_ICONS = {Icons.CALENDAR, Icons.PIE, Icons.PERCENT};
    static final String[] JUMP_CARDS = {SERVICE_CARD, HOLDERS_CARD, RATE_CARD};
    /** The chip at the chips' right, which opens the debt and the rate over the years in City History. */
    static final String OVER_THE_YEARS = "Over the years";
    /** The key of the cards the position docks beside the panel (PageDock.show). */
    static final String POSITION_DOCK = "finances-position";
    /** The key in a position card's properties that says which card it is (SERVICE_CARD, HOLDERS_CARD, RATE_CARD), for the bench to find it. */
    static final String CARD = "finances.card";

    /**
     * The card an old page of the position named (UX22): "Debt service", "Home & abroad" and "Your rate" were pages and are cards of
     * the one page, so a door that names one lands on the page scrolled to that card; null for any other name (the Overview, the top).
     */
    static String positionCard(String page) {
        if (page == null) return null;
        return switch (page) {
            case "Debt service"  -> SERVICE_CARD;
            case "Home & abroad" -> HOLDERS_CARD;
            case "Your rate"     -> RATE_CARD;
            default              -> null;
        };
    }
    /**
     * The book is one page since 0.7.32, a desk of lines since CD6, and a card a
     * line since UX22. A line's own page (LINE_PAGE) and Close it now's
     * (CLOSE_PAGE; CD4: it was Buy back) are one ticket on that page: open
     * while its line is on the books (lineOpenNow()), docked beside the panel
     * or in the wide page's own column.
     */
    static final String[] BOOK_PAGES   = {"Every piece"};
    /** The name Close it now had as a page under The book (CD4): since UX22 it is the book with that line's ticket open, and a door that names it lands there (drawPage()). */
    static final String CLOSE_PAGE     = "Close it now";
    /** Borrow's two pages, one screen's switch since UX15: the city's own paper at home, and the world's money abroad. */
    static final String[] BORROW_PAGES = {"At home", "Abroad"};
    /** ...and their icons. */
    static final String[] BORROW_ICONS = {Icons.HOMES, Icons.TRADE};
    /** The central bank's books and the money supply, on one page (0.7.0). */
    static final String[] MONEY_PAGES  = {"Money"};
    /** The businesses' bonds: every issue, and one bond's order book (0.7.12). */
    static final String[] BOND_PAGES   = {"Every issue", "A bond's book"};
    /** ...and their icons on the chips. */
    static final String[] BOND_ICONS   = {Icons.REPORTS, Icons.PAPER};
    /** The city's fund as a brokerage (0.7.39), one page since UX22: FundScreen's (its four old names land on it, scrolled to the part: FundScreen.asked()). */
    static final String[] FUND_PAGES   = FundScreen.PAGES;
    /** ...and their icons on the chips. */
    static final String[] FUND_ICONS   = FundScreen.ICONS;

    /** An area's pages, by its name; the position's for a name it does not know. */
    static String[] pagesOf(String area) {
        if (area == null) return new String[0];
        return switch (area) {
            case "The book"        -> BOOK_PAGES;
            case "Borrow"          -> BORROW_PAGES;
            case "Money"           -> MONEY_PAGES;
            case "The bond market" -> BOND_PAGES;
            case "The city's fund" -> FUND_PAGES;
            default                -> POSITION_PAGES;
        };
    }

    /** ...and their icons on the chips. */
    static String[] iconsOf(String area) {
        if (area == null) return new String[0];
        return switch (area) {
            case "Borrow"          -> BORROW_ICONS;
            case "The bond market" -> BOND_ICONS;
            case "The city's fund" -> FUND_ICONS;
            case "The book", "Money" -> new String[] {null};
            default                -> POSITION_ICONS;
        };
    }

    /**
     * One kind of paper the city can sell.
     *
     * The numbers were scattered across six button handlers - three domestic
     * and three foreign, each passing the same terms and rounding as
     * literals. They are one table now, so a change to what a kind is
     * happens once.
     *
     * THE TERMS ARE A LIST (CD2): a bill is sold at 1, 3, 6 or 12 months, a
     * bond at 2, 5, 10, 20, 30 or 50 years, an amortizing bond at 5 to 30 in
     * fives. They were a min, a max and a step until the lineup stopped being
     * evenly spaced (Jerus, 0.7.1: "i think we should only be able to issue
     * 10y 20y 30y 40y and 50y"); the lists are the model's own
     * (Auction.BILL_MONTHS, LongTermBond.MATURITIES,
     * Auction.AMORTIZING_YEARS). The KEYS stay - "Note", "Serial", "Term" are
     * Debt.getType()'s and the menus' names - while the words say what each
     * is now: bills, amortizing bonds, bonds.
     *
     * ...AND ITS TILE (0.7.32): the range it is issued over and one line, the
     * blurb behind the tile's (i).
     */
    record Instrument(String key, String name, String short_,
                              int[] terms,
                              String unit, String blurb, String colour, String range, String line) { }

    /**
     * The five kinds of paper the city sells, in the board's tile order:
     * bills, bonds, the amortizing bond (CD2), then the floating-rate note
     * and the inflation-linked bond (CD5, spec-city-debt.md 2.4 and 2.5).
     * The ladder's order is KIND_NAMES' and Palette.LADDER's, and it draws a
     * floater and a linker as bonds (DebtManager.ladderKind()); their tiles
     * are cousins of the bonds' blue - the ramp's fourth step and the accent
     * fill, neither on the ladder - and tell the ghost of "this issue" from
     * the bonds already on it. The amortizing bond, the floater and the
     * linker are home paper only (homeOnly(): there are none in dollars,
     * spec 2.7).
     */
    static final Instrument[] INSTRUMENTS = {
        new Instrument("Note", "Bills", "BILL", ShortTermTBill.TERMS, "months",
                "Sold at a discount to the face and repaid at the face: the buyer's return is the difference, so a "
                + "bill pays no coupon, costs nothing monthly and everything at once. Sold at auction at 1, 3, 6 or "
                + "12 months, each sale its own line, never reopened.",
                Palette.LADDER[0], "1–12 months", "At a discount: no coupon."),
        new Instrument("Term", "Bonds", "BOND", LongTermBond.MATURITIES, "years",
                "A coupon every month on the whole face and the whole face at the end. A new line's coupon is the "
                + "auction's yield rounded down to an eighth of a point, so it sells just under 100; a sale at a term "
                + "whose line still has " + pc(Auction.BENCHMARK_LIFE) + " of its life left reopens that line, at its "
                + "coupon and its date, at today's price. Sold at 2, 5, 10, 20, 30 or 50 years.",
                Palette.LADDER[2], "2–50 years", "The market's coupon, near par; lines reopen."),
        new Instrument("Serial", "Amortizing", "AMORTIZING", MediumTermBond.YEARS, "years",
                "The face is repaid in equal yearly slices and one coupon, the auction's yield itself, is paid "
                + "monthly on what is left, so the debt and the coupon shrink together and nothing falls due in a "
                + "lump. Sold at 5 to 30 years in fives, each sale its own line, never reopened.",
                Palette.LADDER[1], "5–30 years", "Repaid in yearly slices, on one coupon."),
        // CD5: the floating-rate note and the inflation-linked bond. The ladder draws both as bonds, so their tiles
        // are cousins of the bonds' blue (not Palette.LADDER's, which stays three) and differ from every other tile.
        new Instrument("Float", "Floating", "FLOATING", FloatingRateNote.MATURITIES, "years",
                "A coupon every month on the whole face and the whole face at the end, as a bond's - but the coupon "
                + "is the policy rate of the month plus a margin the sale fixes, never under nothing. The margin is "
                + "what prices the note at 100 on today's curve, plus the tail the auction cleared at, so a note "
                + "sells near 100 whatever the dial does; and the city carries the dial's risk: a rise in the dial "
                + "costs it more every month, a fall costs it less. Sold at 2 or 5 years, each sale its own line, "
                + "never reopened, at home only.",
                Palette.REVENUE_RAMP[3], "2 or 5 years", "The dial each month, plus a fixed margin."),
        new Instrument("Linked", "Linked", "LINKED", InflationLinkedBond.MATURITIES, "years",
                "A real coupon every month on a principal that follows the city's price index, and at the end the "
                + "indexed principal - never less than the face: if prices end lower than they began, the city still "
                + "repays what it borrowed. The real coupon is what prices the bond at 100 on the inflation the "
                + "market expects, plus the tail the auction cleared at, rounded down to an eighth of a point; and "
                + "the city carries the inflation. What the index adds to the principal is booked as an expense "
                + "every month, and paid with the last coupon. Sold at 10 or 30 years, each sale its own line, "
                + "never reopened, at home only.",
                Palette.ACCENT_FILL, "10 or 30 years", "A real coupon; the principal follows prices."),
    };

    /* ----- the floating-rate note and the inflation-linked bond on the screens (CD5, spec-city-debt.md 2.4, 2.5, 5.4 and 7) -----
       Two more tiles on Borrow after the amortizing bond (home only, as it is), their term columns in the margin
       that prices a floater at 100 and the real coupon that prices a linker (the model's fairMargin(),
       fairRealCoupon() and breakevenInflation()), the auction card's and the quote card's coupon words (settlesAt(),
       totalWords()), the receipt's coupon line, a piece's name (pieceName(); its card is a
       line's page since CD6), the hub's bar of principal by kind (DebtManager.getPrincipalOfLadderKind(): the ladder draws
       both as bonds), and Debt service's line for the uplift. The Government tab carries the rest (its spending
       list, its bridge, its debt card). The coupon field of a floater's quote is the MARGIN and of a linker's the
       real coupon: never couponRate(), which backs out the whole coupon at today's dial and index. */

    /** A floater's margin over the policy rate in words (CD5): "policy + 18 bp", "policy − 15 bp", "policy flat" under half a basis point either way. */
    static String marginWords(double margin) {
        if (Math.round(margin * 10_000) == 0) return "policy flat";
        return "policy " + (margin < 0 ? "− " : "+ ") + bp(Math.abs(margin));
    }

    /** A floater's coupon laid out as it is made (CD5): "3.00% + 0.18%", the dial it follows and the margin over it; "3.00% − 0.15%" for a margin below nothing. */
    static String dialPlusMargin(double dial, double margin) {
        return pct2(dial) + (margin < 0 ? " − " : " + ") + pct2(Math.abs(margin));
    }

    /** An instrument by its key; the bond for a key it does not know. */
    static Instrument instrument(String key) {
        for (Instrument i : INSTRUMENTS) if (i.key().equals(key)) return i;
        return INSTRUMENTS[1];
    }

    /** A kind's colour on the ladder, by Debt.getType(): DebtManager.LADDER_KINDS in Palette.LADDER's three. */
    static String instrumentColour(String type) {
        return Palette.LADDER[DebtManager.ladderKind(type)];
    }

    /** The ladder's three kinds, in DebtManager.LADDER_KINDS' order, as the key and a tooltip say them. */
    static final String[] KIND_NAMES = {"Bills", "Amortizing bonds", "Bonds"};

    /** A piece's kind as its tag says it, by Debt.getType(): the keys are the model's, the words are the board's. */
    static String kindTag(String type) {
        return switch (type) {
            case "NOTE"   -> "BILL";
            case "SERIAL" -> "AMORTIZING";
            case "FLOAT"  -> "FLOATING";
            case "LINKED" -> "LINKED";
            default       -> "BOND";
        };
    }

    /* what the borrow screen is currently asking for: the page and the ticket over the map read and set the same fields (BorrowScreen.ask()) */
    String borrowType = "Term";
    int borrowTerm = 10;
    double borrowAsk = 0;
    boolean borrowHold = false;
    /** Whether it is asked abroad (UX15): the page's, "Abroad" or "At home", and the ticket's own switch. */
    boolean borrowAbroad = false;
    /** Whether the page's rarer settings (More) stand open. */
    boolean borrowMore = false;
    /**
     * The money the paper abroad is asked in (CD8, Jerus 2026-10-23): the code of one of WorldMoneys.EIGHT, the US$ by default; kept through the
     * clock's redraw like borrowAsk, and read as the US$ again on the page when the world has no rate for it this month (DebtManager.offers()).
     * borrowAsk, the quote and the button are all in it.
     */
    String borrowMoney = Currency.FOREIGN_CODE;
    /**
     * Whether the bond is asked callable (CD4, spec-city-debt.md 2.6): off by
     * default, kept through the clock's redraw like borrowAsk, and in force
     * only where it can be - a home bond of ten years or more
     * (Borrowing.callable()).
     */
    boolean borrowCallable = false;
    /**
     * The highest yield the sale will take (CD2, spec-city-debt.md 4.1): fair plus a point
     * by default, a yield the player names, or Fill it. Kept through the clock's
     * redraw like borrowAsk; the quote runs at it and the button books at it.
     */
    Auction.Cap borrowCap = Auction.Cap.DEFAULT;
    /** The Borrow page's cap chips and their yield box (CapChips), and the rollover card's own: each keeps its typing through a month's redraw. */
    private final CapChips borrowChips;
    private final CapChips rolloverChips;
    /** The borrow screen (UX15): the page Borrow opens on and the pieces the ticket over the map is drawn from. */
    final BorrowScreen borrowScreen;
    /** What is typed in the ask's box and not yet set (0.7.40), kept through a month's redraw; null while the box is empty. */
    String askTyped;
    /** ...the ask it was typed over: a step, a preset or an issue that moves the ask drops it. */
    double askTypedOver;
    /** What the last entry that could not be read says, under the box until the ask is next set; null for none. */
    String askRefused;
    /** The ask's box, and whether it had the focus when the page was last redrawn - a month landing rebuilds it under the typing (FundScreen's search box). */
    javafx.scene.control.TextField askField;
    private boolean askTyping;

    /** The piece the Close it now page is on (CD4), by identity: the page is open while it is on the books. */
    Debt closing;
    /** What is typed in the Close it now page's two boxes and not yet drawn on (CD4), kept through a month's redraw: the face to buy back, and the most to pay per 100. Empty reads as everything on offer, and no limit. */
    String closeFaceText = "", closeMaxText = "";
    /** The two boxes, and which had the focus when the page was last redrawn (0 neither, 1 the face, 2 the most to pay) - a month landing rebuilds them under the typing. */
    javafx.scene.control.TextField closeFaceField, closeMaxField;
    private int closeTyping;

    /**
     * What is standing open - a "details" fold, by key. Kept on the screen
     * rather than on the fold, because the panel is rebuilt under the player
     * every month the clock ticks (GovernmentScreen's, 0.7.31).
     */
    final java.util.Set<String> open = new java.util.HashSet<>();

    /** Where the page is to be scrolled to once it is drawn: LADDER or RESCUE on the hub, a piece of paper or a calendar year on The book; null for the top. */
    private Object scrollTarget;

    /** The calendar year whose lines the panel's book lists (0: the nearest to fall due), and whether it lists every line from it on. */
    int bookYear;
    boolean bookOn;

    /** Whether the page's last draw was the panel's: one laid wide after it scrolls its table to the year the panel listed. */
    private boolean wasNarrow;

    /** The nodes a door on this tab can scroll to, by the same keys, as the page draws them. */
    private final java.util.Map<Object, Node> targets = new java.util.HashMap<>();

    /** The page's scroller. */
    javafx.scene.control.ScrollPane body;

    /** The hub's scroll targets: the ladder card and the rescue card. */
    static final String LADDER = "#ladder", RESCUE = "#rescue";

    /** How much of the stage the fixed frame takes above the page's scroller - the head, the five figures with THE RATE's change, the pages, and their gaps - until the frame is laid out and its own height is read (0.7.32; Government's 232). */
    static final double FRAME_CHROME = 232;

    /** What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - GovernmentScreen's, for the same frame. */
    static final double STAGE_REST = 36;

    /**
     * The tab opened on an area and a page (0.7.32, the spec's D17): the hub
     * when `area` is null, an area's first page when `page` is not one of
     * its own, and with `anchor` - LADDER or RESCUE on the hub, a piece of
     * paper (a Debt) or a calendar year (an Integer) on The book - scrolled
     * into view. NEEDS YOU's rows, the strip's doors, the ladder's columns
     * and NEXT DUE's rows come in here, so a door lands where it says rather
     * than on whatever page was last open.
     */
    void open(String area, String page, Object anchor) { open(area, page, anchor, false); }

    /** ...the book opened on a year of the ladder (UX11): that calendar year's lines, or with `on` every line from it on. */
    void openYear(int year, boolean on) { open("The book", null, year, on); }

    private void open(String area, String page, Object anchor, boolean on) {
        // UX22: the position is one page, and the name of one of its old pages is the card it named: the page opens scrolled to it (an anchor a door brought wins).
        if (AREAS[0].equals(area) && positionCard(page) != null) {
            if (anchor == null) anchor = positionCard(page);
            page = null;
        }
        // The panel's book lists the year a door named; its wide table has every line and scrolls to it.
        bookYear = "The book".equals(area) && anchor instanceof Integer y ? y : 0;
        // UX22: a door to the book that names no line shows the book plain: the ticket a last visit left open is shut (openLine() sets its own after).
        if ("The book".equals(area) && !(anchor instanceof Debt)) lineOpen = null;
        bookOn = on && bookYear > 0;
        financeArea = area;
        financePage = page == null ? FINANCE_HOME : page;
        // A door to Borrow at home or abroad carries the amount across from the other, as its switch does (UX15).
        if ("Borrow".equals(area)) borrowScreen.arrive("Abroad".equals(page));
        scrollTarget = anchor;
        fundScreen.security = null;
        ui.innerScrollAt.remove("showFinanceMenu:body");
        // Kept (KP5): a page opened at no anchor is drawn from its top, the one already on show too.
        if (anchor == null) toTop();
        showFinanceMenu();
    }

    /**
     * The page on show scrolled to its top (KP5): a chip or a door picked draws its page from the top, and another page is a
     * scope of its own with a scroller of its own, which opens there; but the page the pick names may be the one already on
     * show, whose kept scroller stays where the player left it unless it is put back.
     */
    private void toTop() {
        if (body != null && body.getVvalue() != 0) body.setVvalue(0);
    }

    void showFinanceMenu() {
        // Redrawn where it stands - a month landing, a click on it - rather than arrived at: only then does the fund's worth count on (0.7.39).
        fundScreen.here = ui.isShowing("showFinanceMenu");
        // Kept (KP5): on a redraw of the page on show the ask's box, the Close it now page's two boxes and the yield boxes (the
        // rollover's, Borrow's) are the ones already there, which keep the focus and the caret across it (KP2 *A): nothing is noted
        // for a refocus, and none is made.
        boolean kept = pool.holds() && fundScreen.here;
        if (kept) {
            askTyping = false;
            closeTyping = 0;
        } else {
            // ...whether the player was typing an ask, so the new box takes the focus back (0.7.40)...
            askTyping = askField != null && askField.isFocused();
            // ...and in the Close it now page's boxes (CD4).
            closeTyping = closeFaceField != null && closeFaceField.isFocused() ? 1
                    : closeMaxField != null && closeMaxField.isFocused() ? 2 : 0;
            rolloverChips.noteFocus();
            borrowChips.noteFocus();
        }
        closeFaceField = null;
        closeMaxField = null;
        // Kept (KP5): the page is drawn over last time's nodes when the same screen is redrawn; the rail's own tab arrives afresh.
        ui.keepMenu("showFinanceMenu", () -> showFinanceMenu(), pool, this::drawPage);

        // The panel's draw has spent the year a door named: the page laid wide has its table scroll to it.
        if (wasNarrow && !narrow() && scrollTarget == null && bookYear > 0 && "The book".equals(financeArea)) scrollTarget = bookYear;
        wasNarrow = narrow();
        if (scrollTarget != null) {
            Object target = scrollTarget;
            scrollTarget = null;
            javafx.application.Platform.runLater(() -> {
                Node n = targets.get(target);
                // A calendar year with no piece maturing in it: the next that has one.
                if (n == null && target instanceof Integer y) {
                    for (int later = y + 1; n == null && later <= y + 60; later++) n = targets.get(later);
                }
                if (n == null || body == null) return;
                body.applyCss();
                body.layout();
                scrollTo(n);
            });
        }
    }

    /**
     * What a page is, for the kept scope it is drawn in (KP5): the area, the page, and what is open on it - a security of the fund (a
     * line's ticket on the book is none: UX22). A move to another page shares no node with the last and opens at its
     * top; a month's redraw of the same page keeps every node and the scroll.
     */
    private record PageKey(String area, String page, Object open, boolean narrow) { }

    /**
     * The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench
     * runs kept and built new for KeptCheck - the hub, or the area's page `financePage` names, on what is open on it. What the
     * show method did before the draw (the area and the page known, the fund's security dropped, the doors' targets cleared,
     * NEEDS YOU measured) is done here, in the draw, so the bench's draw has it too.
     */
    void drawPage() {
        boolean known = financeArea == null;
        for (String a : AREAS) if (a.equals(financeArea)) known = true;
        if (!known) financeArea = null;
        // The fund's security page is left by any door but its own (0.7.39); an older door's page name is its new one's.
        if (FundScreen.AREA.equals(financeArea)) {
            String now = FundScreen.pageFor(financePage);
            if (now != null && !now.equals(financePage)) {
                // UX22: the fund is one page, and an old page's name is the part of it the page scrolls to, once.
                fundScreen.asked(financePage);
                financePage = now;
                fundScreen.security = null;
            }
        } else {
            fundScreen.security = null;
        }
        // UX22: a door that set the position's page directly (Government's) named an old page: it is the card, on the one page.
        if (AREAS[0].equals(financeArea) && positionCard(financePage) != null) {
            if (scrollTarget == null) scrollTarget = positionCard(financePage);
            financePage = FINANCE_HOME;
        }
        // UX22: a line's page and Close it now are one ticket on the book: a door that named either by its old page (KeptBench's, Government's) lands on
        // the book with that line's ticket open.
        if ("The book".equals(financeArea) && (LINE_PAGE.equals(financePage) || CLOSE_PAGE.equals(financePage))) {
            if (CLOSE_PAGE.equals(financePage) && closing != null) lineOpen = closing;
            financePage = FINANCE_HOME;
        }
        String[] pages = pagesOf(financeArea);
        boolean onPage = false;
        for (String p : pages) if (p.equals(financePage)) onPage = true;
        if (!onPage && pages.length > 0) financePage = pages[0];

        List<CityNeeds.Need> all = CityNeeds.measure(ui.game, SummaryScreen.WORDS);
        targets.clear();

        // The borrow screen draws itself (UX15): one scope at home and abroad, so the switch between them moves nothing.
        if ("Borrow".equals(financeArea)) {
            Kept.scope(new PageKey(financeArea, null, null, false), () -> borrowScreen.draw("Abroad".equals(financePage)));
            return;
        }

        // What is open on the page, which with the area and the page is the scope its nodes are kept in. The book's ticket is none of it (UX22): a card
        // pressed opens its ticket on the page that is on show, which keeps its scroll.
        Object openOn = FundScreen.AREA.equals(financeArea) ? fundScreen.security : null;
        // A security's page is none of the area's chips (0.7.39), so none is lit on it.
        String lit = fundScreen.security != null ? null : financePage;
        boolean narrow = narrow();
        // Kept (KP5): the whole page - its frame, its scroller and its page - is a scope keyed by the area, the page and what is open
        // on it, so another page shares no node with the last and opens at its top; a month's redraw of the same page keeps every
        // node and the scroll. The panel's form of it is another page again (UX11).
        Kept.scope(new PageKey(financeArea, financeArea == null ? null : financePage, openOn, narrow), () -> {
            if (narrow) {
                panel.draw(pages, lit, all, p -> pageInto(p, all));
                return;
            }
            // ...the page itself in a scope of its own, so what its sections make shifts none of the frame's nodes.
            VBox page = Kept.scope("page", () -> {
                VBox p = widePage();
                pageInto(p, all);
                return p;
            });

            VBox frame = Kept.column(Palette.GAP, Kept.scope("head", this::head),
                    financeArea == null ? Kept.scope("vitals", () -> vitals(all)) : Kept.scope("figures", () -> figureBar(figures(all))));
            frame.getChildren().addAll(alertBands());
            if (pages.length > 1) {
                String area = financeArea;
                frame.getChildren().add(Kept.scope("pages", () -> chipStrip(pages, iconsOf(area), lit, Palette.SIZE_LABEL, name -> open(area, name, null))));
            }
            frameOver(frame, page);
        });
    }

    /** The page on show, drawn into a column: the panel's or the wide sheet's (UX11). */
    private void pageInto(VBox p, List<CityNeeds.Need> all) {
        if (financeArea == null) {
            hubPage(p, all);
            return;
        }
        // UX22: a page that docks nothing leaves no card docked by the one before it (the book's ticket, the hub's standing order); the pages that dock call show() themselves.
        if (ui.frame != null && !AREAS[0].equals(financeArea) && !"The book".equals(financeArea)) ui.frame.dock.hide();
        switch (financeArea) {
            case "The book" -> bookPage(p);
            case "Money"    -> moneyPage(p);
            case "The bond market" -> {
                if ("A bond's book".equals(financePage)) bondBookPage(p);
                else                                     bondMarketPage(p);
            }
            case "The city's fund" -> fundScreen.draw(p, financePage);
            default -> positionPage(p, all);
        }
    }

    /** The figures at the head of the page on show (UX11): one list, the panel's row and the wide sheet's strip. */
    List<FinanceFigures.Fig> figures(List<CityNeeds.Need> all) {
        Game g = ui.game;
        if (financeArea == null) return FinanceFigures.hub(g, soonest(), treasuryTone(all), owedTone(all));
        return switch (financeArea) {
            // The book's own at its head; a line's are in its ticket's (UX22: a line's page had them at its head until then).
            case "The book"        -> FinanceFigures.book(g, g.bookDesk());
            case "Money"           -> FinanceFigures.moneyPage(g);
            case "The bond market" -> {
                CorporateBond book = "A bond's book".equals(financePage) ? openBond() : null;
                yield book != null ? FinanceFigures.bond(g, book) : FinanceFigures.bonds(g);
            }
            case FundScreen.AREA   -> fundScreen.security != null ? FinanceFigures.security(g, fundScreen.security) : FinanceFigures.fund(g);
            default                -> FinanceFigures.position(g);
        };
    }

    /** Where a figure's click goes, or null: the page it names, the treasury's walk, the ladder. */
    Runnable doorOf(FinanceFigures.Fig f) {
        if ("treasury".equals(f.id())) return () -> ui.governmentScreen.open("Overview", GovernmentScreen.BRIDGE);
        if ("due".equals(f.id()) && financeArea == null) return () -> showOnHub(LADDER);
        // A figure is no door to the page it stands on.
        if (f.area() == null || f.area().equals(financeArea) && (f.page() == null || f.page().equals(financePage))) return null;
        return () -> open(f.area(), f.page(), null);
    }

    /** A page's figures as the wide sheet's strip (UX11; the five common to every page until then). */
    HBox figureBar(List<FinanceFigures.Fig> figs) {
        VBox[] cells = new VBox[figs.size()];
        for (int i = 0; i < cells.length; i++) {
            FinanceFigures.Fig f = figs.get(i);
            Runnable go = doorOf(f);
            cells[i] = limitCell(f.label(), f.value(), f.wideNote(), f.tone(), go == null ? null : f.tip() == null ? f.label() : f.tip(), go);
            // A cell that is no door says its figure's meaning too: limitCell's own tip is a door's.
            if (go == null && f.tip() != null) {
                javafx.scene.control.Tooltip t = Kept.tip(cells[i], f.tip(), 250);
                t.setWrapText(true);
                t.setMaxWidth(Pieces.POPOVER_WIDTH);
            }
        }
        return vitalsBar(cells);
    }

    /** What is open under the area on show, for the path line, outermost first (UX11): the page a security was opened from and the security. Null for a page of the area's own (a line's ticket is no page: UX22). */
    String[] openCrumb() {
        if (FundScreen.AREA.equals(financeArea) && fundScreen.security != null) {
            String name = FundScreen.securityName(ui.game, fundScreen.security);
            return FUND_PAGES[0].equals(fundScreen.cameFrom) ? new String[] {name} : new String[] {fundScreen.cameFrom, name};
        }
        return null;
    }

    /** ...and where the one at `i` of them goes. */
    Runnable crumbDoor(int i) {
        String from = fundScreen.cameFrom, key = fundScreen.security;
        return i == 0 && openCrumb().length > 1 ? () -> fundScreen.go(from) : () -> fundScreen.openSecurity(key);
    }

    /** What the page on show is, for its (i). */
    String pageInfo() { return areaInfo(financeArea); }

    /** The debt and the rate over the years, in City History. */
    void overTheYears() { ui.historyScreen.openOn("debt", "interestRate"); }

    /** The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (GovernmentScreen's, 0.7.31). */
    void frameOver(VBox frame, VBox page) {
        frame.setMaxWidth(PAGE_WIDE);
        frame.setFillWidth(true);
        frame.setPadding(Pieces.FRAME_ROOM);
        body = ui.scrolled(page, FRAME_CHROME);
        final javafx.scene.control.ScrollPane scroller = body;
        // Kept (KP5): both bindings are made once per scroller, since a kept page is handed back each draw with the scroller and
        // frame it is already bound to; a draw never unbinds and binds again.
        if (scroller.getProperties().get(BOUND_TO_FRAME) != frame) {
            scroller.prefHeightProperty().unbind();
            scroller.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.max(260, ui.menuScroller.getHeight()
                            - (frame.getHeight() > 0 ? frame.getHeight() + STAGE_REST : FRAME_CHROME)),
                    ui.menuScroller.heightProperty(), frame.heightProperty()));
            scroller.getProperties().put(BOUND_TO_FRAME, frame);
        }
        if (page.getProperties().get(BOUND_TO_SCROLLER) != scroller) {
            page.prefWidthProperty().unbind();
            page.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.min(PAGE_WIDE, Math.max(320, scroller.getViewportBounds().getWidth())),
                    scroller.viewportBoundsProperty()));
            page.getProperties().put(BOUND_TO_SCROLLER, scroller);
        }
        ui.setPage(frame, scroller);
    }

    /** The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). */
    private static final String BOUND_TO_FRAME = "finances.frame", BOUND_TO_SCROLLER = "finances.scroller";

    /** Scroll the page to a node on it (InfrastructureScreen's). */
    void scrollTo(Node target) {
        if (body == null || target == null || body.getContent() == null) return;
        double contentH = body.getContent().getBoundsInLocal().getHeight();
        double viewH = body.getViewportBounds().getHeight();
        if (contentH <= viewH) return;
        javafx.geometry.Bounds at = target.localToScene(target.getBoundsInLocal());
        javafx.geometry.Bounds top = body.getContent().localToScene(body.getContent().getBoundsInLocal());
        if (at == null || top == null) return;
        double y = at.getMinY() - top.getMinY() - 12;
        body.setVvalue(Math.max(0, Math.min(1, y / (contentH - viewH))));
    }

    /** On the hub, scroll to `target` where it is; anywhere else, the hub opened on it. */
    void showOnHub(String target) {
        if (financeArea == null && targets.get(target) != null) scrollTo(targets.get(target));
        else open(null, null, target);
    }

    /** The tab's (i): what the hub is, in a breath. */
    static final String HEAD_INFO = "What the city owes, when it falls due, and what it does when it does. "
            + "First the doors, one to each of the tab's pages. The ladder is every payment the city's paper still "
            + "asks - coupons and principal - a column a calendar year; NEXT DUE is the next pieces to fall due. "
            + "Under them, the two settings the treasury runs by itself.";

    /** Each area's (i), in AREAS' order: the landing's blurbs until 0.7.32 (the spec's T2), with what the card shows. */
    static final String[] AREA_INFO = {
        "What the city holds, what it owes, and why the rate is the rate: the balance and the credit band, what "
                + "the paper costs against the take, who holds it, and the rate taken apart.",
        "Every line of the city's paper on one desk - its coupon, the yield it was sold at and today's, what it is "
                + "worth and what it is carried at, what closing it would book - and a page for each line, with Close it now on it.",
        "Bills, bonds, amortizing bonds, floating-rate notes and inflation-linked bonds sold at auction at home, "
                + "bills and bonds in dollars abroad - the auction run on the city as it stands on every click, and "
                + "the ladder it would build.",
        "The central bank's books, and how much money the city has.",
        "The businesses' bonds: every issue, who holds it, and its order book. Not the city's paper.",
        "Its shares and bonds, the bank's rescue, the share it takes of the year's surplus, and the share of its worth it pays the treasury "
                + "every month.",
    };

    /** An area's (i) by its name. */
    static String areaInfo(String area) {
        for (int i = 0; i < AREAS.length; i++) if (AREAS[i].equals(area)) return AREA_INFO[i];
        return HEAD_INFO;
    }

    /** One of the hub's doors (UX11): its name, the area and the page it opens, its icon, the icon's colour, and what is behind it. */
    record Door(String name, String area, String page, String icon, String tint, String info) { }


    /** Buy back's (i), on its door: what the cash pays and where the close is asked. */
    static final String BUY_BACK_INFO = "Closing a line buys it back from its holders at what they ask for it, paid from the treasury's cash: "
            + "the figure is that cash. The book is where each line is priced, and where the close is asked.";

    /**
     * The hub's four doors, what you can do (UX22, mockups 9 and 10): UX15's two Borrow doors as they stand, Buy back (it opens The book,
     * where a line is closed) and the fund. The position and the book are one click away from the balance sheet and the service band, and
     * Money and the bond market leave the hub for the Bank in a later slice of the batch; their areas stay (AREAS, pagesOf).
     */
    static final List<Door> DOORS = List.of(
            new Door("Borrow at home", "Borrow", "At home", Icons.HOMES, Palette.MONEY, areaInfo("Borrow")),
            new Door("Borrow abroad", "Borrow", "Abroad", Icons.GLOBE, Palette.MONEY, areaInfo("Borrow")),
            new Door("Buy back", "The book", null, Icons.ROLL, Palette.MONEY, BUY_BACK_INFO),
            new Door("The city's fund", "The city's fund", null, Icons.SAFE, Palette.MONEY, areaInfo("The city's fund")));

    /**
     * The wide sheet's head: the page's own name with the money blue's swatch and its (i), and at its right the debt and
     * the rate over the years, in City History. The way back is the path line's (UX11; until then the head said it again,
     * "Finances › The book", with a door "‹ Finances" beside it); on the fund's security page, FundScreen's (0.7.39).
     */
    HBox head() {
        Label history = door("Over the years", Palette.ACCENT, this::overTheYears);
        return pageHead(financeArea == null ? "Finances" : financeArea, Palette.MONEY, null, null, pageInfo(), history);
    }

    /** A door back: "‹ Finances", in the accent, underlined under the pointer (Pieces.door()'s, pointing the other way). */
    static Label backDoor(String text, Runnable go) {
        // Kept (KP5): through Kept; the look the pointer calls for is chosen from isHover() where it is set, and the click is set, not added.
        Label l = Kept.label("‹ " + text);
        String rest = Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;";
        l.setStyle(l.isHover() ? rest + " -fx-underline: true;" : rest);
        l.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(l.onMouseEnteredProperty(), e -> l.setStyle(rest + " -fx-underline: true;"));
        Kept.give(l.onMouseExitedProperty(), e -> l.setStyle(rest));
        Kept.give(l.onMouseClickedProperty(), e -> {
            e.consume();
            go.run();
        });
        return l;
    }

    /* ---------------------------------------------------------------------
       THE FIVE FIGURES (0.7.32; four until then)

       TREASURY · OWED · YOUR RATE › · COUPON · NEXT DUE ›, one verdict each
       (the spec's D7): TREASURY in NEEDS YOU's TREASURY colour - nothing on
       a city in hand, amber under a month's tax, red overdrawn; OWED neutral,
       red only when NEEDS YOU's BORROWING is (the market has priced the
       city out); YOUR RATE red at the ceiling (THE RATE until UX11, under a
       console that says RATE for the policy rate); COUPON by the service bands
       (CityNeeds.SERVICE_FELT, SERVICE_CONSTRAINED), nothing while
       comfortable; NEXT DUE red inside FALLS DUE's three months and amber
       inside FALLS_DUE_SOON_MONTHS. SERVICE was the coupon alone under a
       name that meant coupon and principal (the spec's B3): it is COUPON,
       the same read under its own name.
       --------------------------------------------------------------------- */

    /** One of the five figures, worked out without drawing it: its label, its figure, its note, its colour, where its click goes, and the red line under it (null: none). */
    record Kpi(String label, String value, String note, String tone, String where, String alarm) { }

    /**
     * What is said of the coupon, here and on Borrow's strip. It is the cash the paper pays NEXT month, not the interest the budget charged
     * last month (CD6): the note says so, and this screen's tooltip puts the budget's line beside it.
     */
    String couponNote() {
        DebtManager ledger = ui.game.getDebtManager();
        double coupon = ledger.getMonthlyCoupon(), notes = ledger.getNotePrincipal();
        double revenue = ui.game.getEconomyManager().getNationalAccounts().getTotalRevenue();
        return "in cash next month · " + (revenue > 0
                ? String.format("%.1f%% of a month's take", coupon / revenue * 100) : "nothing came in")
                + (notes > 0 ? " · " + d(notes) + " more pays at maturity" : "");
    }

    /** The five figures (pure: the probe reads them as the strip shows them). */
    List<Kpi> kpis(List<CityNeeds.Need> all) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double cash = g.getCash();
        double principal = ledger.getAllPrincipal();
        double annual = annualGdp(na);
        double revenue = na.getTotalRevenue();
        double coupon = ledger.getMonthlyCoupon();
        double overdraft = ledger.getOverdraft();
        double advanced = g.getCentralBank().getAdvancesToTreasury();

        String alarm = overdraft > 0 || advanced > 0
                ? (overdraft > 0 ? d(overdraft) + " overdrawn" : "")
                  + (overdraft > 0 && advanced > 0 ? " · " : "")
                  + (advanced > 0 ? d(advanced) + " advanced" : "")
                : null;

        // The paper alone; Borrow's strip counts all that is owed, and each line says which (UX15).
        String owedNote = principal < Money.NOTHING ? "no paper owed"
                : "the paper at face, " + (annual > 0 ? String.format("%.0f%% %s", principal / annual * 100, ofAnnualGdp(na))
                : "no output to compare");

        int band = revenue > 0 ? CityNeeds.serviceLevel(coupon / revenue) : 0;
        String couponNote = couponNote();

        Debt soonest = soonest();
        String dueValue, dueNote, dueTone;
        if (soonest == null) {
            dueValue = "nothing";
            dueNote = "no city debt";
            dueTone = Palette.TEXT_SPENT;
        } else {
            int month = g.getMonth();
            int due = soonest.getMaturityMonth();
            dueValue = d(soonest.getOustandingPrincipal());
            dueNote = CityCalendar.formatShort(due) + " · " + CityCalendar.until(month, due)
                    + (g.getRolloverMode() == Rollover.Mode.MANUAL ? " · by hand" : " · the rollover's");
            dueTone = urgency(due - month);
        }

        return List.of(
                new Kpi("TREASURY", d(cash),
                        g.hasTreasuryMonth() ? "banked " + signedD(g.getTreasuryChange()) + " last month"
                                             : "no month closed yet",
                        treasuryTone(all),
                        "What the cash did: Government's walk from EARNED to BANKED", null),
                new Kpi("OWED", d(principal), owedNote,
                        owedTone(all),
                        "The book: every piece of paper, and what each would cost to retire", alarm),
                new Kpi(FinanceFigures.YOUR_RATE, pct2(g.getInterestRate()),
                        "rated " + g.getCreditRating() + " · floor " + pct2(ledger.floorRate()),
                        ledger.atCeiling() ? Palette.BAD : Palette.TEXT_HEAD,
                        "What the city borrows at, taken apart: the policy rate it is built on, and what the market adds", null),
                new Kpi("COUPON", d(coupon), couponNote,
                        band >= 2 ? Palette.BAD : band == 1 ? Palette.WARN : Palette.TEXT_HEAD,
                        "Debt service: what the paper costs against what the city takes in. The coupon is the cash the paper pays "
                                + "next month; the budget charged " + d(na.getInterestExpense()) + " of interest last month, "
                                + "the coupons and the discount wearing off.", null),
                new Kpi("NEXT DUE", dueValue, dueNote, dueTone,
                        "When it falls due: the ladder", null));
    }

    /** TREASURY's colour: NEEDS YOU's, wherever the figure stands. */
    static String treasuryTone(List<CityNeeds.Need> all) {
        int treasury = needLevel(all, CityNeeds.Kind.TREASURY);
        return treasury >= 2 ? Palette.BAD : treasury == 1 ? Palette.WARN : Palette.TEXT_HEAD;
    }

    /** OWED's colour: red when the market has priced the city out. */
    static String owedTone(List<CityNeeds.Need> all) {
        return needLevel(all, CityNeeds.Kind.BORROWING) >= 2 ? Palette.BAD : Palette.TEXT_HEAD;
    }

    HBox vitals(List<CityNeeds.Need> all) {
        List<Kpi> k = kpis(all);
        Runnable[] go = {
                () -> ui.governmentScreen.open("Overview", GovernmentScreen.BRIDGE),
                () -> open("The book", null, null),
                () -> open("The position", "Your rate", null),
                () -> open("The position", "Debt service", null),
                () -> showOnHub(LADDER)};
        VBox[] cells = new VBox[k.size()];
        for (int i = 0; i < cells.length; i++) {
            Kpi c = k.get(i);
            cells[i] = limitCell(c.label(), c.value(), c.note(), c.tone(), c.where(), go[i]);
            if (c.alarm() != null) {
                // Kept (KP5): drawn only sometimes, so a scope of its own: it shifts no label after it.
                cells[i].getChildren().add(Kept.scope("alarm", () -> {
                    Label red = Kept.label(c.alarm());
                    red.setWrapText(true);
                    red.setMaxWidth(LIMIT_CELL - 28);
                    red.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.BAD));
                    return red;
                }));
            }
        }
        withSpark(cells[0], "cash", null);
        withSpark(cells[1], "debt", null);
        withSpark(cells[2], "interestRate", rateChange());
        return vitalsBar(cells);
    }

    /** A limit cell with a year of a History series as a sparkline at the right of its figure, and a line under the note when `change` is not null (GovernmentScreen.withSpark()'s shape). */
    void withSpark(VBox cell, String series, String change) {
        HistorySave history = ui.game.getHistorySave();
        double[] all = history.aligned(series);
        List<Integer> months = history.getMonth();
        int from = Math.max(0, all.length - 12);
        double[] year = java.util.Arrays.copyOfRange(all, from, all.length);
        List<Integer> when = months.size() == all.length ? months.subList(from, all.length) : null;
        Node figure = cell.getChildren().get(1);
        cell.getChildren().remove(1);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = Kept.row(6, figure, gap, sparkline(year, when, Palette.MONEY, 52, 16));
        top.setAlignment(Pos.CENTER_LEFT);
        cell.getChildren().add(1, top);
        if (change != null) {
            // Kept (KP5): drawn only sometimes, so a scope of its own.
            cell.getChildren().add(Kept.scope("change", () -> {
                Label moved = Kept.label(change);
                moved.setWrapText(true);
                moved.setMaxWidth(LIMIT_CELL - 28);
                moved.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                return moved;
            }));
        }
    }

    /** YOUR RATE's move on last month, from History's last two points: "▲ 0.01 pts on last month"; null with fewer than two or under half a hundredth of a point (the spec's section 5). */
    String rateChange() {
        double[] s = ui.game.getHistorySave().aligned("interestRate");
        double last = Double.NaN, before = Double.NaN;
        for (int i = s.length - 1; i >= 0; i--) {
            if (!Double.isFinite(s[i])) continue;
            if (Double.isNaN(last)) last = s[i];
            else { before = s[i]; break; }
        }
        if (!Double.isFinite(last) || !Double.isFinite(before)) return null;
        double points = HistoryScreen.plotScale("percent", last) - HistoryScreen.plotScale("percent", before);
        if (Math.abs(points) < .005) return null;
        return (points > 0 ? "▲ " : "▼ ") + String.format("%.2f pts on last month", Math.abs(points));
    }

    /** The piece that falls due soonest, or null with nothing owed. */
    Debt soonest() {
        Debt first = null;
        for (Debt d : ui.game.getDebtManager().getDebt()) {
            if (first == null || d.getMaturityMonth() < first.getMaturityMonth()) first = d;
        }
        return first;
    }

    /** A maturity's colour, by how many months off it is: red inside FALLS DUE's line (NEEDS YOU's), amber inside FALLS_DUE_SOON_MONTHS, the headings' ink after. */
    static String urgency(int monthsOff) {
        return monthsOff <= CityNeeds.FALLS_DUE_MONTHS ? Palette.BAD
                : monthsOff <= CityNeeds.FALLS_DUE_SOON_MONTHS ? Palette.WARN : Palette.TEXT_HEAD;
    }

    /** NEEDS YOU's level for a kind: 0 green, 1 amber, 2 red, -1 not measured. */
    static int needLevel(List<CityNeeds.Need> all, CityNeeds.Kind kind) {
        for (CityNeeds.Need n : all) if (n.kind() == kind) return n.level();
        return -1;
    }

    /* ---------------------------------------------------------------------
       THE ALERT BANDS (0.7.32): the hub's standing warnings, as one red line
       each under the strip on every page, the paragraph behind an (i) and a
       door where there is one - overdrawn, the rate pinned, a default still
       charged for abroad, the bank failed and waiting for the city.
       --------------------------------------------------------------------- */

    /** Bench observation of the moment a draw reads its alert bands, null during ordinary play (KBQ1's receipt). */
    static Runnable bandsRead;

    List<Node> alertBands() {
        if (bandsRead != null) bandsRead.run();
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        List<Node> out = new ArrayList<>();
        // Kept (KP5): each band is a scope of its own, since they come and go with the city's state.
        if (ledger.getOverdraft() > 0) {
            out.add(Kept.scope("overdrawn", () -> alertBand("Overdrawn by " + d(ledger.getOverdraft()) + ": the central bank advances it next month",
                    String.format("%s of it. At the top of next month the central bank advances it, at the policy "
                            + "rate, in money it makes. Past %.0f months of revenue owed, only the city's promises are "
                            + "still paid that way; the rest waits for cash, and what waits is owed as arrears. The "
                            + "market prices it as principal meanwhile - it is already in the rate.",
                            d(ledger.getOverdraft()), g.getCentralBank().getAdvancesCeilingMonths()),
                    null)));
        }
        if (ledger.atCeiling()) {
            out.add(Kept.scope("pinned", () -> alertBand("Your rate is pinned at the top of the curve",
                    "Both measures the market prices on - debt against output and debt against what the city can "
                            + "collect - have said everything they have to say. Borrowing more will not make it dearer, "
                            + "because it cannot get dearer. That is not good news.",
                    door("Your rate", Palette.BAD_SOFT, () -> open("The position", "Your rate", null)))));
        }
        // Until what is left of it rounds to nothing: "0.0 points" is no warning (UX11).
        if (ledger.getDefaultScar() >= .0005) {
            out.add(Kept.scope("default", () -> alertBand(String.format("A default abroad is still charged for: %.1f points on what the world lends at",
                            ledger.getDefaultScar() * 100),
                    String.format("%.1f points on the city's premium abroad, %d months after it happened, fading over "
                            + "about five years from when it happened. The world charges it on every dollar the city "
                            + "borrows; the city's own paper at home does not carry it.",
                            ledger.getDefaultScar() * 100, Math.max(0, ledger.getMonthsSinceForeignDefault())),
                    door("Abroad", Palette.BAD_SOFT, () -> open("Borrow", "Abroad", null)))));
        }
        if (g.canResolveBank()) {
            out.add(Kept.scope("failed", () -> alertBand("The bank has failed and waits for the city: resolving it costs "
                            + d(g.bankRecapitalisationNeeded()),
                    RESOLVE_INFO,
                    door("Resolve", Palette.BAD_SOFT, () -> showOnHub(RESCUE)))));
        }
        return out;
    }

    /** What resolving a failed bank does (the spec's T41). */
    static final String RESOLVE_INFO = "Resolving it costs the hole and the capital to reopen it. Its owners lose "
            + "everything and every share becomes the city's - the fund's rescue book. The treasury's cash pays "
            + "first, and what it lacks the central bank advances.";

    /** One alert band: a red ground, the alert icon, one line, its (i), and a door at the right (null: none). */
    static HBox alertBand(String line, String whole, Node door) {
        Label says = Kept.label(line);
        says.setWrapText(true);
        says.setMinWidth(0);
        says.setStyle(Palette.words(Palette.SIZE_BODY, Palette.BAD_TEXT));
        HBox row = Kept.row(Palette.GAP, icon(Icons.ALERT, Palette.BAD, 14), says, infoButton(whole, true));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        row.getChildren().add(gap);
        if (door != null) row.getChildren().add(door);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(36);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-padding: 6 12 6 12; -fx-background-color: " + Palette.ALERT_GROUND + ";"
                + " -fx-border-color: " + Palette.ALERT_EDGE + "; -fx-background-radius: 6; -fx-border-radius: 6;");
        return row;
    }

    /* ----------------------------- the screen's own pieces ----------------------------- */

    /** The city's sign, for the tab's prose. */
    String sym() { return Money.sign(); }

    /** Local money: "$2.4M", "−$725k". */
    String d(double thousands) { return money(thousands); }

    /** ...the same since UX8, as Money.moneyFull() is. */
    String dFull(double thousands) { return money(thousands); }

    /** ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". */
    String signedD(double thousands) { return Money.signed(thousands, false); }

    /**
     * What closing a line (or the book) would book, as the screen writes it (CD6, Jerus 2026-10-23: "show green or red,
     * and a % value and dollar value"): the money with its sign, the share of the carrying value with its sign (empty at
     * no money, and under a two-hundredth of a point), and the colour - green for a gain, red for a loss, the body's
     * ink for a figure that rounds to no money (Pieces.BRIDGE_NOTHING, as pnl() holds it).
     */
    record Gain(String money, String percent, String tone) {
        /** "+$5.1M · +33.8%", "−$725k · −4.2%", or just "$0". */
        String both() { return percent.isEmpty() ? money : money + " · " + percent; }
    }

    /** `gain` (carried less worth, thousands) and its `share` of the carrying value (the model's ifClosedNowShare()) written and coloured: see Gain. */
    Gain gainOf(double gain, double share) {
        boolean nothing = !Double.isFinite(gain) || Math.abs(gain) < BRIDGE_NOTHING;
        if (nothing) return new Gain(d(0), "", Palette.TEXT_BODY);
        double p = Math.abs(share) * 100;
        String pct = !Double.isFinite(share) || p < 0.005 ? ""
                : Formats.INSTANCE.change(share, 0, p >= 0.05 ? "%+,.1f%%" : "%+.2f%%").replace('-', '−');
        return new Gain(signedD(gain), pct, gain > 0 ? Palette.GOOD : Palette.BAD);
    }

    /** A line of a card whose figure is a gain or a loss: the words at the left, the figure bold and in its colour at the right, an (i) after the words when `info` is not null. */
    HBox gainLine(String label, Gain gain, String info) {
        HBox row = cardLine(label, gain.both(), gain.tone(), Palette.SIZE_BODY + 2.0);
        if (info != null) row.getChildren().add(1, infoButton(info, true));
        return row;
    }

    /** An exchange rate with its unit, as the land office writes it: "$0.7035 per US$" (the spec's B10). */
    String perUsd(double rate) { return perMoney(Currency.FOREIGN_CODE, rate); }

    /* ----- the city's paper in any of the eight moneys (CD8): the mark, the words and the figure of the money a piece is written in ----- */

    /** The mark a figure in one of the eight's moneys is written with, by code: "US$", "€", "¥", "CHF " (ForeignAccounts.markOf()). The US$'s for null and for a code that is none of them. */
    static String markOf(String code) {
        int k = ForeignAccounts.moneyIndex(code);
        return k < 0 ? Currency.FOREIGN_SYMBOL : ForeignAccounts.markOf(k);
    }

    /** The mark of the money a piece is written in. */
    static String pieceMark(Debt debt) { return markOf(debt.getMoney()); }

    /** A figure in the model's thousands in one of the eight's moneys: "US$2.4M" (Money.usd() to the letter), "€2.4M", "¥310M". */
    static String inMoney(String code, double thousands) { return marked(markOf(code), money(thousands)); }

    /** ...in the money a piece is written in. */
    static String inPiece(Debt debt, double thousands) { return inMoney(debt.getMoney(), thousands); }

    /** inMoney() as a function, for the formatter a card hands its figures to. */
    static java.util.function.DoubleFunction<String> figuresIn(String code) { return v -> inMoney(code, v); }

    /** What a tag says of a piece's money and kind: "US$ BOND" abroad in dollars, "€ BOND" in euros, "BOND" at home. */
    static String pieceTag(Debt debt) {
        return (debt.isForeign() ? pieceMark(debt).trim() + " " : "") + kindTag(debt.getType());
    }

    /** A money in the words that follow "in": "dollars" for the US$, as the screen has always said it, then "euros", "yen", "Canadian dollars" (ForeignAccounts.MONEY_PLURAL). */
    static String moneyWords(String code) {
        int k = ForeignAccounts.moneyIndex(code);
        return k <= 0 ? "dollars" : ForeignAccounts.MONEY_PLURAL[k];
    }

    /** A money's paper, lower case: "dollar paper" for the US$, as the screen has always said it, then "euro paper", "yen paper", "Canadian dollar paper". */
    static String paperWord(String code) {
        int k = ForeignAccounts.moneyIndex(code);
        return k <= 0 ? "dollar paper" : ForeignAccounts.MONEY_NAME[k].replaceFirst("^the ", "") + " paper";
    }

    /** ...a sentence's first letter in capitals. */
    static String upFirst(String words) { return words.isEmpty() ? words : Character.toUpperCase(words.charAt(0)) + words.substring(1); }

    /** An exchange rate with its unit for any of the eight: "$1.0731 per €", "$0.7035 per US$" (perUsd() to the letter). */
    String perMoney(String code, double rate) { return Money.write(fxRate(rate)) + " per " + markOf(code).trim(); }

    /** A share as a whole per cent: "58%". */
    static String pc(double share) { return Formats.INSTANCE.percentage(share, "%.0f%%").replace('-', '−'); }

    /** ...to one place: "1.5%". */
    static String pc1(double share) { return Formats.INSTANCE.percentage(share, "%.1f%%").replace('-', '−'); }

    /** Points of a rate, signed: "+0.02 pts". */
    static String pts(double rate) { return String.format("%+.2f pts", rate * 100).replace('-', '−'); }

    /** A yield to three places, as an auction stops: "3.602%". */
    static String pct3(double rate) { return Formats.INSTANCE.percentage(rate, "%.3f%%").replace('-', '−'); }

    /** A tail in basis points: "28 bp". */
    static String bp(double rate) { return String.format("%.0f bp", rate * 10_000).replace('-', '−'); }

    /** Words that wrap, at a size, in a colour. */
    static Label words(String text, double size, String tone) {
        return words(text, size, tone, false);
    }

    /** Words that wrap, in a style of their own (KP2b: a piece's name, strong): made so, not made as words and set again. */
    static Label wordsStyled(String text, String style) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMinWidth(0);
        l.setStyle(style);
        return l;
    }

    /** ...with the hand when it is a door (KP2b: made so, not made without it and given it after). */
    static Label words(String text, double size, String tone, boolean hand) {
        // Kept (KP3): through Kept, as CapChips draws it on Build's kept pages; outside a draw it is a new label.
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMinWidth(0);
        l.setStyle(BuildScreen.wordsAt(size, tone) + (hand ? " -fx-cursor: hand;" : ""));
        return l;
    }

    /** A figure that is never cut, at a size, in a colour. */
    static Label figure(String text, double size, String tone) {
        Label l = Kept.label(text);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(BuildScreen.figureAt(size, tone));
        return l;
    }

    /** A picture's caption: a few words in capitals, with an (i) after them when `info` is not null. */
    static HBox caption(String text, String info) {
        Label l = Kept.label(text);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        l.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP, l);
        if (info != null) row.getChildren().add(infoButton(info, true));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** ...with words at its right. */
    static HBox caption(String text, String info, Node right) {
        HBox row = caption(text, info);
        if (right != null) {
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            row.getChildren().addAll(gap, right);
        }
        return row;
    }

    /** A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 14. */
    static VBox card(Node... rows) {
        return cardOn(cardStyle(Palette.EDGE), rows);
    }

    /** ...in a style of its own (KP2b: the alarm's, the raised one): made so, not made in the plain style and set again. */
    static VBox cardOn(String style, Node... rows) {
        VBox c = Kept.column(8);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(style);
        return c;
    }

    /** The card's ground, with its edge in a colour - red when the card is in alarm. */
    static String cardStyle(String edge) {
        return cardStyle(Palette.RAISED, edge);
    }

    /** ...on a ground of its own: the PINNED card of a page's raised one (Your rate's, CD6). */
    static String cardStyle(String ground, String edge) {
        return "-fx-padding: 14; -fx-background-color: " + ground + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + edge + ";";
    }

    /** A line of a card: words at the left, wrapping, and a figure at the right. */
    static HBox cardLine(String label, String value, String tone) {
        return cardLine(label, value, tone, Palette.SIZE_LABEL + 1.0);
    }

    /** ...its figure at a size of its own (KP2b: a gain's, bolder than the words), made so and not set again. */
    static HBox cardLine(String label, String value, String tone, double size) {
        Label what = words(label, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        HBox.setHgrow(what, Priority.ALWAYS);
        what.setMaxWidth(Double.MAX_VALUE);
        Label v = figure(value, size, tone == null ? Palette.TEXT_HEAD : tone);
        HBox row = Kept.row(Palette.GAP, what, v);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** ...with an (i) after its words. */
    static HBox cardLine(String label, String value, String tone, String info) {
        HBox row = cardLine(label, value, tone);
        if (info != null) row.getChildren().add(1, infoButton(info, true));
        return row;
    }

    /** A muted line with its whole behind an (i), wrapping at `wide`. */
    static HBox noteLine(String shown, String whole, double wide) {
        return infoLine(shown, whole, true, Palette.SIZE_LABEL, Palette.TEXT_MUTED, wide);
    }

    /** A plain line of words in a card, wrapping. */
    static Label line(String text) { return words(text, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL); }

    /** ...muted. */
    static Label muted(String text) { return words(text, Palette.SIZE_LABEL, Palette.TEXT_MUTED); }

    /** A statement column, for a fold: the old rows at their old width (the spec's D10). */
    static VBox column(Node... rows) {
        VBox c = Kept.column(0);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(STATEMENT);
        return c;
    }

    /** A fold kept on this screen: "details ▸ caption". */
    VBox fold(String key, String caption, java.util.function.Supplier<Node> inside) {
        // Kept (KP5): a fold is a scope keyed by its own key, its insides built only while it is open - they shift no node after it.
        return Kept.scope(key, () -> details(key, caption, open, this::showFinanceMenu, inside));
    }

    /** Two nodes side by side in equal columns, each as tall as the taller. */
    static GridPane pair(Node left, Node right) {
        GridPane two = equalColumns(2, TILE_GAP);
        if (left instanceof Region r) GridPane.setFillHeight(r, true);
        if (right instanceof Region r) GridPane.setFillHeight(r, true);
        two.add(left, 0, 0);
        if (right != null) two.add(right, 1, 0);
        return two;
    }

    /** Two cards side by side on the wide sheet, and one under the other in the panel (UX11). */
    Region two(Node left, Node right) {
        return narrow() ? PanelPieces.cards(true, 2, right == null ? List.of(left) : List.of(left, right)) : pair(left, right);
    }

    /** A key's entry: a swatch and a name, the swatch outlined when `ghost`. */
    static HBox swatch(String colour, String name, boolean ghost) {
        return keySwatch(colour, name, ghost);
    }

    /** A stretch of a segment bar with its tooltip. */
    static Segment seg(double amount, String colour, String tip) {
        return new Segment(amount, colour, false, null, null, tip, null);
    }

    /** ...hollow: what would be there, or what is not. */
    static Segment ghost(double amount, String colour, String label, String tip) {
        return new Segment(amount, colour, true, null, label, tip, null);
    }

    /** A row of a key: entries with a gap, wrapping. */
    static javafx.scene.layout.FlowPane keyRow(Node... entries) {
        javafx.scene.layout.FlowPane key = Kept.flow(14, 4);
        for (Node n : entries) if (n != null) key.getChildren().add(n);
        return key;
    }

    /** Policy, on one of its areas and pages, at its top (GovernmentScreen.openPolicy()'s). */
    void openPolicy(String area, String page) {
        ui.policyScreen.policyArea = area;
        ui.policyScreen.policyPage = page;
        ui.policyScreen.dropProposal();
        ui.innerScrollAt.remove("showPolicyMenu:body");
        ui.policyScreen.showPolicyMenu();
    }

    /**
     * Trade, on the page an area names: "The currency" and "The reserves"
     * were Trade's areas until 0.7.35 and are its pages now - TradeScreen
     * reads tradeArea as the page, so `page` is overwritten.
     */
    void openTrade(String area, String page) {
        ui.tradeScreen.tradeArea = area;
        ui.tradeScreen.tradePage = page;
        ui.innerScrollAt.remove("showForeignMenu:body");
        ui.tradeScreen.showForeignMenu();
    }

    /* =====================================================================
       THE HUB (0.7.32; the city's balance sheet since UX22)

       The question: what does the city own against what it owes, when does
       it fall due, and what happens when it does? Mockups 9 and 10 of study
       UX19C, Jerus's pick of 2 December: the hub is the city's own balance
       sheet - what it owns (its treasury, its fund, and where it owes past
       both a red hole) against what it owes, by line or by holder - then the
       debt service on the model's band, the four things it can do, and WHEN
       IT FALLS DUE: the ladder, a column a calendar year stacked by
       instrument, the dollar part striped, "later" a ghost, with NEXT DUE
       beside it (the 0.7.24 card, folded in). The two settings the treasury
       runs by itself, rolling what falls due and what happens when the bank
       fails, were two cards under the ladder; they are three chips under it
       now, each with its setting in words, and a chip opens its choices
       beside the panel (PageDock) or, laid wide, under the chips.
       ===================================================================== */

    void hubPage(VBox page, List<CityNeeds.Need> all) {
        // An alert's door to the rescue (open(null, null, RESCUE)) lands on its choices: they stand open, beside the panel or under the chips.
        if (RESCUE.equals(scrollTarget)) standing = STANDING_RESCUE;
        // Kept (KP5): each section is a scope of its own, keyed by what it is, so what one makes shifts none of the others' nodes.
        page.getChildren().add(Kept.scope("balance", this::citySheetCard));
        page.getChildren().add(Kept.scope("service", this::serviceBand));
        List<AreaCard> words = areaWords(all);
        page.getChildren().add(Kept.scope("do", () -> Kept.column(6, caption("WHAT YOU CAN DO", null), Kept.scope("doors", () -> panel.doors(words)))));
        VBox ladder = Kept.scope("ladder", this::ladderCard);
        targets.put(LADDER, ladder);
        page.getChildren().add(ladder);
        // The standing orders' choices: docked beside the panel while it is the panel, under the chips laid wide, and none when none is open.
        String open = standing;
        boolean beside = narrow() && ui.frame != null;
        if (beside && open != null) ui.frame.dock.show(HUB_DOCK, List.of(() -> standingCard(open, true)));
        else if (ui.frame != null) ui.frame.dock.hide();
        if (!beside && open != null) page.getChildren().add(Kept.scope("standing", () -> standingCard(open, false)));
        // UX22: Money and The bond market leave Finances for the Bank in a later slice of the batch. Their line stands here and nothing is
        // drawn for them until it lands; their areas stay (AREAS, pagesOf) and only the hub's doors changed.
    }

    /* ------------------------------ the city's balance sheet (UX22) ------------------------------ */

    /** The two ways the owes column is cut, as the switch has them. */
    static final String[] OWES_BY = {"By line", "By holder"};

    /** How tall the two stacks of the hub's balance sheet stand, in px: what the city owns and what it owes are cut on this one height (mockup 9). */
    static final double BALANCE_HEIGHT = 236;

    /** A block of the balance sheet under this many px is a sliver: a thin bar, its words above it or in its tooltip. */
    static final double SLIVER = 14;

    /** How thick the thinnest bar is drawn, in px: a block of almost nothing is still a bar. */
    static final double SLIVER_BAR = 4;

    /** How many slivers of one stack carry their words above them (the rest keep them in a tooltip): a book of forty thin lines would stand taller than the card is drawn. */
    static final int SLIVER_WORDS = 3;

    /** How far the hub's service band runs, as a share of the take: its constrained line is its half, as the Debt service page's gauge draws it. */
    static final double SERVICE_TOP = .5;

    /** The keys in a balance-sheet block's properties for what it is ("treasury", "fund", "net", "line:3", "holder:BANK") and for the figure it says, for a bench to find them by. */
    static final String BLOCK = "finances.block", SHOWN = "finances.shown";

    /** The keys in a service band's properties that mark it, each of its two lines (the share of the take it stands at) and each of its marks (the share it marks). */
    static final String BAND = "finances.band", BAND_LINE = "finances.band.line", BAND_MARK = "finances.band.mark";

    /** The key in a standing order's chip properties for which one it is, for a bench to find it by. */
    static final String STANDING = "finances.standing";

    /** The three standing orders: the rollover, the highest yield it may pay, and what is done when the bank fails. */
    static final String STANDING_ROLLOVER = "rollover", STANDING_CAP = "cap", STANDING_RESCUE = "rescue";

    /** The page's key in the dock, which the check reads. */
    static final String HUB_DOCK = "finances-hub";

    /** The balance sheet's (i): what owns and owes are, and what the blocks open. */
    static final String HUB_BALANCE_INFO = "What the city owns against what it owes, on one scale: its treasury and its fund against the paper "
            + "it has sold, as the books carry it (the same carrying value as THE BOOK; what the paper would cost to retire today is its worth, "
            + "said under the blocks). Where it owes past both, the gap is the red block, and where it owns past what it owes, the green one. "
            + "By line, a block a piece of paper; by holder, the same total by who holds it. A negative net position is not by itself a problem: "
            + "a city that borrows to build owes more than it holds for as long as what it built earns.";

    /** One block of the balance sheet, worked out without drawing it: what it is, its icon, its words and the figure they say, its ground, its height and what a click opens. */
    private record Block(String key, String icon, String name, String shown, String ground, double height, Runnable go, String tip) { }

    /** A height in px for a sum of money on the balance sheet's one scale; a block gives up its 2 px of the stack's gap. */
    private static double blockHeight(double sum, double scale) {
        return scale > 0 ? Math.max(0, sum) / scale * BALANCE_HEIGHT - 2 : 0;
    }

    /**
     * WHAT THE CITY OWNS, AND WHAT IT OWES: the two stacks on one scale, owns on the left (the treasury, the fund, and where it owes past
     * both a red block of the gap) and owes on the right, by line or by holder, with a green block of the gap where it owns past what it
     * owes. Every figure is Game.cityBalance()'s and is written through d(); nothing is added up here.
     */
    VBox citySheetCard() {
        Game g = ui.game;
        CityBalance cb = g.cityBalance();
        double scale = Math.max(cb.owns(), cb.owes());
        HBox by = Kept.scope("switch", () -> Settings.cells(OWES_BY, OWES_BY[owesByHolder ? 1 : 0], pick -> {
            owesByHolder = OWES_BY[1].equals(pick);
            showFinanceMenu();
        }));
        HBox head = caption("WHAT THE CITY OWNS, AND WHAT IT OWES", HUB_BALANCE_INFO, by);
        head.getChildren().add(0, icon(Icons.SCALES, Palette.MONEY, 14));
        GridPane columns = equalColumns(2, 14);
        VBox owns = Kept.scope("owns", () -> ownsColumn(cb, scale));
        VBox owes = Kept.scope("owes", () -> owesColumn(cb, scale));
        GridPane.setFillHeight(owns, true);
        GridPane.setFillHeight(owes, true);
        columns.add(owns, 0, 0);
        columns.add(owes, 1, 0);
        DebtManager ledger = g.getDebtManager();
        Label note = PanelPieces.note("As carried; at face " + d(ledger.getAllPrincipal()) + ", worth today " + d(ledger.getTotalMarketValue()) + ". "
                + (owesByHolder ? "A block opens who holds it" : "A block opens its line") + ", the treasury the position, the fund its page.", Palette.TEXT_MUTED);
        return card(head, columns, note);
    }

    /** The owns column: its head, the treasury, the fund (a dashed door to pay in while it is empty), and the red hole where it owes past both. */
    private VBox ownsColumn(CityBalance cb, double scale) {
        VBox stack = stack();
        stack.getChildren().add(Kept.scope("treasury", () -> blockNode(new Block("treasury", Icons.COIN, "The treasury", d(cb.treasury()),
                Palette.GOOD + "99", blockHeight(cb.treasury(), scale), () -> open("The position", null, null),
                "The treasury's cash: " + dFull(cb.treasury()) + ". A click opens the position."), true)));
        if (cb.fundWorth() > 0) {
            stack.getChildren().add(Kept.scope("fund", () -> blockNode(new Block("fund", Icons.SAFE, "The city's fund", d(cb.fundWorth()),
                    Palette.ACCENT_FILL, blockHeight(cb.fundWorth(), scale), () -> open(FundScreen.AREA, null, null),
                    "All the fund holds and its cash: " + dFull(cb.fundWorth()) + ". A click opens its page."), true)));
        } else {
            stack.getChildren().add(Kept.scope("fund empty", () -> emptyBlock("fund", Icons.SAFE, "The city's fund, empty", "pay in ›", () -> open(FundScreen.AREA, null, null))));
        }
        if (cb.net() < 0) stack.getChildren().add(Kept.scope("net", () -> gapBlock(cb)));
        return Kept.column(6, columnHead("OWNS", "owns", d(cb.owns()), () -> open("The position", null, null)), stack);
    }

    /** The owes column: its head, the paper by line or by holder, and the green gap where it owns past what it owes. */
    private VBox owesColumn(CityBalance cb, double scale) {
        VBox stack = stack();
        int[] slivers = {0};
        if (owesByHolder) {
            for (CityBalance.Held h : cb.byHolder()) {
                if (!(h.carried() > 0)) continue;
                double high = blockHeight(h.carried(), scale);
                boolean words = high >= SLIVER || ++slivers[0] <= SLIVER_WORDS;
                stack.getChildren().add(Kept.scope("holder:" + h.holder().name(), () -> blockNode(new Block("holder:" + h.holder().name(), holderIcon(h.holder()),
                        h.holder().label, d(h.carried()), holderGround(h.holder()), high, () -> open("The position", "Home & abroad", null),
                        h.holder().label + " hold " + dFull(h.carried()) + " of what the city owes, as carried. A click opens who holds it."), words)));
            }
        } else {
            int at = 0;
            for (CityBalance.Line l : cb.byLine()) {
                double high = blockHeight(l.carried(), scale);
                boolean words = high >= SLIVER || ++slivers[0] <= SLIVER_WORDS;
                Debt debt = l.line().debt();
                String name = pieceName(debt);
                String key = "line:" + at++;
                stack.getChildren().add(Kept.scope(key, () -> blockNode(new Block(key, lineIcon(debt), name, d(l.carried()),
                        debt.isForeign() ? Palette.BUSINESS_DARK : instrumentColour(debt.getType()), high, () -> openLine(debt),
                        name + ", carried at " + dFull(l.carried()) + ". A click opens the line."), words)));
            }
            if (cb.byLine().isEmpty()) stack.getChildren().add(Kept.scope("none", () -> emptyBlock("none", Icons.PAPER, "Nothing owed", null, null)));
        }
        if (cb.net() > 0) stack.getChildren().add(Kept.scope("net", () -> gapBlock(cb)));
        return Kept.column(6, columnHead("OWES", "owes", d(cb.owes()), () -> open("The book", null, null)), stack);
    }

    /** A stack of blocks: one on another with a 2 px gap, as tall as the column it stands in, which its flexible block fills. */
    private VBox stack() {
        VBox stack = Kept.column(2);
        stack.setFillWidth(true);
        stack.setMinHeight(BALANCE_HEIGHT);
        VBox.setVgrow(stack, Priority.ALWAYS);
        return stack;
    }

    /** A column's head: its name at the left, its total large at the right, a click opening the page it is the total of. */
    private HBox columnHead(String name, String key, String total, Runnable go) {
        Label words = Kept.label(name);
        words.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        Label sum = Kept.label(total);
        sum.setStyle(Palette.figure(Palette.SIZE_LEAD, Palette.TEXT_HEAD));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = Kept.row(6, words, gap, sum);
        row.setAlignment(Pos.BASELINE_LEFT);
        row.getProperties().put(BLOCK, key + "-total");
        row.getProperties().put(SHOWN, total);
        Kept.give(row.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.give(row.onMouseClickedProperty(), e -> go.run());
        return row;
    }

    /**
     * One block: a row of its icon, its name and its figure on its ground at its height; under SLIVER px a thin bar with its words above it
     * (the first few of a stack) or in its tooltip. It carries its key and the figure it says as properties, for a bench; a click opens its page.
     */
    private Node blockNode(Block p, boolean words) {
        boolean sliver = p.height() < SLIVER;
        Node node;
        if (!sliver) {
            Label name = Kept.label(p.name());
            name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
            name.setMinWidth(0);
            HBox row = Kept.row(7, icon(p.icon(), Palette.TEXT_HEAD, 13), name, spring(), figureLabel(p.shown(), Palette.SIZE_BODY));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setMinHeight(0);
            row.setPrefHeight(p.height());
            row.setMaxHeight(p.height());
            row.setStyle("-fx-padding: 0 9 0 9; -fx-background-radius: 5; -fx-background-color: " + p.ground() + ";");
            node = row;
        } else {
            Region bar = Kept.region();
            bar.setMinHeight(SLIVER_BAR);
            bar.setPrefHeight(Math.max(SLIVER_BAR, p.height()));
            bar.setMaxHeight(Math.max(SLIVER_BAR, p.height()));
            bar.setStyle("-fx-background-radius: 2; -fx-background-color: " + p.ground() + ";");
            VBox thin = Kept.column(1);
            if (words) {
                Label name = Kept.label(p.name());
                name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                name.setMinWidth(0);
                HBox said = Kept.row(6, icon(p.icon(), Palette.TEXT_LABEL, 12), name, spring(), figureLabel(p.shown(), Palette.SIZE_LABEL));
                said.setAlignment(Pos.CENTER_LEFT);
                thin.getChildren().add(said);
            }
            thin.getChildren().add(bar);
            node = thin;
        }
        node.getProperties().put(BLOCK, p.key());
        node.getProperties().put(SHOWN, p.shown());
        if (p.go() != null) {
            Kept.give(node.cursorProperty(), javafx.scene.Cursor.HAND);
            Kept.give(node.onMouseClickedProperty(), e -> p.go().run());
        }
        Tooltip tip = Kept.tip(node, p.tip(), 250);
        tip.setWrapText(true);
        tip.setMaxWidth(POPOVER_WIDTH);
        return node;
    }

    private Label figureLabel(String text, int size) {
        Label l = Kept.label(text);
        l.setStyle(Palette.figure(size, Palette.TEXT_HEAD));
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    private Region spring() {
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        return gap;
    }

    /** An empty place on a stack: a dashed outline with its words, and the door at its right when it has one (the fund's "pay in"). */
    private Node emptyBlock(String key, String svg, String name, String door, Runnable go) {
        Label words = Kept.label(name);
        words.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        words.setMinWidth(0);
        HBox row = Kept.row(7, icon(svg, Palette.TEXT_LABEL, 13), words, spring());
        if (door != null) {
            Label to = Kept.label(door);
            to.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.ACCENT));
            row.getChildren().add(to);
        }
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(26);
        row.setPrefHeight(26);
        row.setMaxHeight(26);
        row.setStyle("-fx-padding: 0 9 0 9; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-style: dashed; -fx-border-width: 1.5; -fx-border-color: "
                + Palette.TEXT_SPENT + ";");
        row.getProperties().put(BLOCK, key);
        row.getProperties().put(SHOWN, "empty");
        if (go != null) {
            Kept.give(row.cursorProperty(), javafx.scene.Cursor.HAND);
            Kept.give(row.onMouseClickedProperty(), e -> go.run());
        }
        return row;
    }

    /**
     * The gap between what it owns and what it owes, the stack's flexible block: red on the owns side where it owes past both (net below
     * nothing), green on the owes side where it owns past what it owes. It says the net, signed, and what share of the output the paper is.
     */
    private VBox gapBlock(CityBalance cb) {
        boolean hole = cb.net() < 0;
        String tone = hole ? Palette.BAD : Palette.GOOD;
        String net = signedD(cb.net());
        Label figure = Kept.label(net);
        figure.setStyle(Palette.figure(Palette.SIZE_LEAD, hole ? Palette.BAD_SOFT : Palette.GOOD));
        String ofGdp = null;
        for (FinanceFigures.Fig f : FinanceFigures.position(ui.game)) if ("ofGdp".equals(f.id()) && !Double.isNaN(f.raw())) ofGdp = f.value();
        Label words = PanelPieces.note((hole ? "net: owed past what it owns" : "net: what it owns past what it owes") + (ofGdp == null ? "" : " · debt " + ofGdp + " of GDP"),
                hole ? Palette.BAD_TEXT : Palette.TEXT_LABEL);
        VBox block = Kept.column(3, figure, words);
        block.setAlignment(Pos.CENTER_LEFT);
        block.setMinHeight(0);
        VBox.setVgrow(block, Priority.ALWAYS);
        block.setStyle("-fx-padding: 0 12 0 12; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-style: dashed; -fx-border-width: 1.5;"
                + " -fx-background-color: " + tone + "33; -fx-border-color: " + tone + ";");
        block.getProperties().put(BLOCK, "net");
        block.getProperties().put(SHOWN, net);
        Tooltip tip = Kept.tip(block, hole ? "It owes past both the treasury and the fund: " + dFull(-cb.net()) + " more than it owns."
                : "It owns " + dFull(cb.net()) + " more than it owes.", 250);
        tip.setWrapText(true);
        tip.setMaxWidth(POPOVER_WIDTH);
        return block;
    }

    /** A line's icon: its kind's, and the globe for paper owed abroad. */
    private static String lineIcon(Debt debt) {
        if (debt.isForeign()) return Icons.GLOBE;
        return switch (debt.getType()) {
            case "NOTE"   -> Icons.BILL;
            case "SERIAL" -> Icons.AMORTIZING;
            case "FLOAT"  -> Icons.FLOATING;
            case "LINKED" -> Icons.LINKED;
            default       -> Icons.BOND;
        };
    }

    private static String holderIcon(CityBalance.Holder h) {
        return switch (h) {
            case HOUSEHOLDS   -> Icons.HOMES;
            case BANK         -> Icons.BANK;
            case CENTRAL_BANK -> Icons.BANKNOTE;
            case FIRMS        -> Icons.SECTOR;
            case WORLD        -> Icons.GLOBE;
            case UNSETTLED    -> Icons.PAPER;
        };
    }

    /** A holder's block colour: WHO HOLDS IT's, on the position's Home & abroad page. */
    private static String holderGround(CityBalance.Holder h) {
        return switch (h) {
            case HOUSEHOLDS   -> Palette.PEOPLE;
            case BANK         -> Palette.MONEY;
            case CENTRAL_BANK -> Palette.MONEY_DARK;
            case FIRMS        -> Palette.BUSINESS_DARK;
            case WORLD        -> Palette.BUILDING_DARK;
            case UNSETTLED    -> Palette.TEXT_SPENT;
        };
    }

    /* ------------------------------ the debt service on its band (UX22) ------------------------------ */

    /**
     * THE COUPON AGAINST THE TAKE: the one alarm the hub raises. The figures are the Debt service page's own (FinanceFigures.service): the
     * month's coupon against the month's take is the headline, the next twelve months' share is what colours it and what the tag says, as
     * that page's gauge does, and both stand on the band as marks between the model's lines, CityNeeds.SERVICE_FELT and SERVICE_CONSTRAINED.
     * A click opens the position's Debt service page.
     */
    Node serviceBand() {
        Game g = ui.game;
        List<FinanceFigures.Fig> figs = FinanceFigures.service(g);
        FinanceFigures.Fig year = null, due = null, month = null, coupon = null;
        for (FinanceFigures.Fig f : figs) {
            switch (f.id()) {
                case "year" -> year = f;
                case "due" -> due = f;
                case "month" -> month = f;
                case "coupon" -> coupon = f;
                default -> { }
            }
        }
        double revenue = g.getEconomyManager().getNationalAccounts().getTotalRevenue();
        VBox card;
        if (!(revenue > 0) || year == null || Double.isNaN(year.raw())) {
            card = cardOn(cardStyle(Palette.EDGE), caption("THE COUPON AGAINST THE TAKE", SERVICE_INFO),
                    line("Nothing came in this month, so nothing can be put against it."));
        } else {
            String tone = year.tone();
            Label title = Kept.label("The coupon takes " + month.value() + " of the month's take");
            title.setStyle(Palette.strong(Palette.SIZE_SECTION, tone));
            title.setWrapText(true);
            title.setMinWidth(0);
            Label tag = chip(SERVICE_WORDS[CityNeeds.serviceLevel(year.raw())], tone);
            tag.setMinWidth(Region.USE_PREF_SIZE);
            HBox top = Kept.row(8, title, spring(), tag);
            top.setAlignment(Pos.CENTER_LEFT);
            ServiceBand band = Kept.of(ServiceBand.class, ServiceBand::new);
            band.set(month.raw(), year.raw());
            Label sub = words(coupon.value() + " in cash next month, of " + d(revenue) + " coming in a month · " + due.value()
                    + " falls due in the next twelve months", Palette.SIZE_LABEL, Palette.TEXT_LABEL);
            card = cardOn(cardStyle(tone + "14", tone + "66"), top, band, sub);
        }
        Kept.give(card.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.give(card.onMouseClickedProperty(), e -> open("The position", "Debt service", null));
        Tooltip tip = Kept.tip(card, "The coupon and the next twelve months' payments against the take: the Debt service page.", 250);
        tip.setWrapText(true);
        tip.setMaxWidth(POPOVER_WIDTH);
        return card;
    }

    /**
     * The service band: three zones from nothing to SERVICE_TOP of the take, comfortable to the model's SERVICE_FELT, felt to its
     * SERVICE_CONSTRAINED, constrained past it, a line at each (a region carrying BAND_LINE: the share it stands at), their words above and
     * the two shares under; and two marks, the month's coupon (white) and the next twelve months (blue), each carrying BAND_MARK. A picture of
     * its own, kept: its children are made once, and set() tells it the shares.
     */
    static final class ServiceBand extends javafx.scene.layout.Pane {
        private static final double TRACK = 10, UP = 16, DOWN = 16, STICK = 3, MARK = 4;
        private final Region[] zones = {new Region(), new Region(), new Region()};
        private final Region[] lines = {new Region(), new Region()};
        private final Region month = new Region(), year = new Region();
        private final Label[] up = {new Label("comfortable"), new Label("felt"), new Label("constrained")};
        private final Label[] down = {new Label(pc(CityNeeds.SERVICE_FELT)), new Label(pc(CityNeeds.SERVICE_CONSTRAINED))};
        private double monthShare, yearShare;

        ServiceBand() {
            getProperties().put(BAND, Boolean.TRUE);
            String[] tones = {Palette.GOOD, Palette.WARN, Palette.BAD};
            String[] radius = {"5 0 0 5", "0", "0 5 5 0"};
            String[] words = {Palette.GOOD, Palette.WARN, Palette.BAD_SOFT};
            for (int i = 0; i < zones.length; i++) {
                zones[i].setStyle("-fx-background-color: " + tones[i] + "99; -fx-background-radius: " + radius[i] + ";");
                up[i].setStyle(Palette.words(Palette.SIZE_CAPTION, words[i]));
            }
            double[] shares = {CityNeeds.SERVICE_FELT, CityNeeds.SERVICE_CONSTRAINED};
            for (int i = 0; i < lines.length; i++) {
                lines[i].setStyle("-fx-background-color: " + Palette.TEXT_SPENT + ";");
                lines[i].getProperties().put(BAND_LINE, shares[i]);
                down[i].setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_SPENT));
            }
            month.setStyle("-fx-background-color: " + Palette.TEXT_HEAD + "; -fx-border-color: #00000080; -fx-border-width: 1; -fx-background-radius: 2; -fx-border-radius: 2;");
            year.setStyle("-fx-background-color: " + Palette.ACCENT + "; -fx-border-color: #00000080; -fx-border-width: 1; -fx-background-radius: 2; -fx-border-radius: 2;");
            getChildren().addAll(zones);
            getChildren().addAll(lines);
            getChildren().addAll(up);
            getChildren().addAll(down);
            getChildren().addAll(year, month);
            setMinHeight(UP + TRACK + DOWN);
            setPrefHeight(UP + TRACK + DOWN);
            setMaxWidth(Double.MAX_VALUE);
        }

        /** The month's coupon and the next twelve months' payments, as shares of the take. */
        void set(double monthShare, double yearShare) {
            if (monthShare == this.monthShare && yearShare == this.yearShare) return;
            this.monthShare = monthShare;
            this.yearShare = yearShare;
            requestLayout();
        }

        @Override
        protected double computePrefHeight(double width) { return UP + TRACK + DOWN; }

        @Override
        protected void layoutChildren() {
            double w = getWidth();
            double a = w * CityNeeds.SERVICE_FELT / SERVICE_TOP, b = w * CityNeeds.SERVICE_CONSTRAINED / SERVICE_TOP;
            zones[0].resizeRelocate(0, UP, a, TRACK);
            zones[1].resizeRelocate(a, UP, b - a, TRACK);
            zones[2].resizeRelocate(b, UP, w - b, TRACK);
            double[] at = {a, b};
            for (int i = 0; i < lines.length; i++) {
                lines[i].resizeRelocate(at[i] - 1, UP - STICK, 2, TRACK + 2 * STICK);
                centre(down[i], at[i], UP + TRACK + 3, w);
            }
            double[] mid = {a / 2, (a + b) / 2, (b + w) / 2};
            for (int i = 0; i < up.length; i++) centre(up[i], mid[i], 0, w);
            mark(month, monthShare, MARK, TRACK + 10, w);
            month.getProperties().put(BAND_MARK, monthShare);
            mark(year, yearShare, MARK - 1, TRACK + 4, w);
            year.getProperties().put(BAND_MARK, yearShare);
        }

        /** A mark at a share of the take, kept on the band though the share runs past its end. */
        private void mark(Region m, double share, double thick, double high, double w) {
            double x = Math.min(Math.max(share, 0), SERVICE_TOP) / SERVICE_TOP * w - thick / 2;
            m.resizeRelocate(Math.max(0, Math.min(w - thick, x)), UP + TRACK / 2 - high / 2, thick, high);
        }

        /** A label centred on a place, kept inside the band's width. */
        private static void centre(Label l, double at, double y, double w) {
            double pw = l.prefWidth(-1), ph = l.prefHeight(-1);
            l.resizeRelocate(Math.max(0, Math.min(w - pw, at - pw / 2)), y, pw, ph);
        }
    }


    /* ------------------------------ when it falls due ------------------------------ */

    /** The ladder's (i): the spec's T12, and why a column is a calendar year. */
    static final String LADDER_INFO = "Every payment the city's paper still asks, coupons and principal together, "
            + "because what a treasury has to find in a given year is the sum of both. A tall column is a year "
            + "the city has to have the money, or refinance before it arrives. Each column is a calendar year - "
            + "the year NEXT DUE dates a piece in - and the first starts next month. \"later\" is every year "
            + "after the twelfth, together: a ghost, because it is many years summed, never one to be weighed "
            + "against the rest. When it is more than twice the tallest year it is drawn broken, a little above "
            + "that year, so the twelve keep the height to be read; its figure is still the whole of it. A "
            + "striped edge is the part owed abroad, in US$ or another of the eight moneys. Click a column for the paper that falls due in it.";

    /** The ladder with nothing on it (the spec's T11). */
    static final String NOTHING_DUE = "The city owes nothing, so nothing falls due. The Borrow page is where that "
            + "changes.";

    /** A wall on the ladder (the spec's T13), in the heaviest year's tooltip. */
    static final String WALL_WORDS = "more than half a year of revenue - a city meets a wall like that by "
            + "refinancing it before it arrives, not on the morning, and refinancing is dearest exactly when "
            + "everybody can see the wall";

    /** How many times the tallest year "later" may be before it is drawn broken (0.7.34): past it, on one scale, the twelve would be slivers. */
    static final double LATER_BREAK = 2;

    /** ...and how tall a broken "later" stands, in tallest years: a little above the tallest, so it still reads as the most. */
    static final double LATER_CAP = 1.2;

    VBox ladderCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        DebtManager.Ladder ladder = ledger.ladder(g.getMonth());
        boolean narrow = narrow();
        VBox left = Kept.column(8, caption("WHEN IT FALLS DUE", LADDER_INFO, hint("coupons and principal, a column a year")));
        // Kept (KP5): the words and the chart with its key are alternatives, a scope each.
        if (ledger.getDebt().isEmpty()) {
            left.getChildren().add(Kept.scope("nothing", () -> words(NOTHING_DUE, Palette.SIZE_BODY + 1, Palette.TEXT_MUTED)));
        } else {
            left.getChildren().add(Kept.scope("chart", () -> ladderChart(ladder, null, null, narrow ? LADDER_NARROW : 220)));
            left.getChildren().add(Kept.scope("key", () -> ladderKey(ladder, null, null)));
        }
        left.setMinWidth(0);
        left.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(left, Priority.ALWAYS);
        Region due = Kept.scope("next due", this::nextDueCard);
        // UX22: the standing orders are chips under the ladder, in the same card, each with its setting in words.
        Node rules = Kept.scope("rules", this::standingRow);
        return narrow ? card(left, due, rules) : card(Kept.row(20, left, due), rules);
    }

    /* ------------------------------ the standing orders, as chips (UX22) ------------------------------ */

    /** The rollover as the chip says it: what is done with what falls due. */
    String rolloverWords() {
        return switch (ui.game.getRolloverMode()) {
            case MANUAL -> "paid by hand";
            case SAME_STRUCTURE -> "rolls as the same structure";
            case TWELVE_MONTH_BILL -> "rolls into " + Rollover.BILL_MONTHS + "-month bills";
        };
    }

    /** The highest yield the rollover will pay, as the chip says it: the chips' own words for the cap in force. */
    String capWords() {
        Auction.Cap cap = ui.game.getRolloverCap();
        String[] names = rolloverChips.names();
        return switch (cap.mode()) {
            case TAIL -> "takes " + names[0];
            case YIELD -> "takes up to " + pct3(cap.value());
            case FILL -> "takes any yield";
        };
    }

    /** What is done when the bank fails, as the chip says it. */
    String rescueWords() {
        Game g = ui.game;
        if (g.canResolveBank()) return "bank failed, waits for you";
        return g.getRescueMode() == TreasuryFund.RescueMode.AUTOMATIC ? "bank failures automatic" : "bank failures wait for my button";
    }

    /**
     * "rules in force": the three standing orders as chips, each with its icon and its setting in words. A chip opens its choices (the dock
     * beside the panel, or under the chips laid wide) and pressing it again closes them; the open one is lit. The row is the scroll target
     * of RESCUE, which an alert's door names.
     */
    private Node standingRow() {
        Label lead = Kept.label("rules in force:");
        lead.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        boolean failed = ui.game.canResolveBank();
        javafx.scene.layout.FlowPane row = Kept.flow(6, 6);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getChildren().addAll(lead,
                standingChip(STANDING_ROLLOVER, Icons.ROLL, rolloverWords(), Palette.TEXT_LABEL),
                standingChip(STANDING_CAP, Icons.CEILING, capWords(), Palette.TEXT_LABEL),
                standingChip(STANDING_RESCUE, Icons.LIFEBUOY, rescueWords(), failed ? Palette.BAD : Palette.TEXT_LABEL));
        targets.put(RESCUE, row);
        return row;
    }

    private Label standingChip(String key, String svg, String words, String tone) {
        boolean on = key.equals(standing);
        String colour = on ? Palette.ACCENT : tone;
        Label chip = chip(words, colour, icon(svg, colour, 12));
        chip.getProperties().put(STANDING, key);
        Kept.give(chip.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.give(chip.onMouseClickedProperty(), e -> {
            standing = key.equals(standing) ? null : key;
            showFinanceMenu();
        });
        return chip;
    }

    /**
     * One standing order's choices, today's card's content inside the dock's card shape (PanelPieces.dockCard): docked beside the panel, or
     * `docked` false laid under the chips on the wide sheet. The rollover's card is its three settings and next month's bar, the cap's the
     * three chips and the yield box, the rescue's its two settings and the resolve button.
     */
    private VBox standingCard(String key, boolean docked) {
        double wide = docked ? PageDock.WIDTH - 40 : 560;
        List<Node> rows = new ArrayList<>();
        switch (key) {
            case STANDING_ROLLOVER -> {
                rows.add(rolloverModes(null, this::showFinanceMenu));
                rows.addAll(rolloverPlan(wide));
                return PanelPieces.dockCard(Icons.ROLL, Palette.ACCENT, "ROLLING WHAT FALLS DUE", infoButton(ROLLOVER_INFO, true), docked, rows.toArray(new Node[0]));
            }
            case STANDING_CAP -> {
                rows.addAll(rolloverCap(rolloverChips, false));
                return PanelPieces.dockCard(Icons.CEILING, Palette.ACCENT, "THE HIGHEST YIELD IT WILL TAKE", infoButton(ROLLOVER_CAP_INFO, true), docked, rows.toArray(new Node[0]));
            }
            default -> {
                rows.addAll(rescueRows(null));
                return PanelPieces.dockCard(Icons.LIFEBUOY, ui.game.canResolveBank() ? Palette.BAD : Palette.ACCENT, "WHEN THE BANK FAILS", infoButton(RESCUE_INFO, true), docked,
                        rows.toArray(new Node[0]));
            }
        }
    }

    /** How high the ladder stands in the panel (UX11). */
    static final double LADDER_NARROW = 150;

    /**
     * The ladder as columns (Pieces.columns()): a column a calendar year,
     * each kind's payments stacked from the foot - notes, serial bonds, term
     * loans, Palette.LADDER's three - the part owed in dollars striped down
     * its edge, and a proposed issue's payments as a ghost on top in
     * `extraColour` (null: none). "later" is a ghost column on the same
     * scale, or broken (below). A figure stands over the first year, the heaviest and every
     * year at a quarter of the heaviest or more (the 0.7.x ladder's rule:
     * the shape answers the question, the rest are on hover); the heaviest
     * of the twelve is tagged, red when it passes CityNeeds.YEAR_WALL of a
     * year of revenue. A click opens The book at the first piece that falls
     * due in that year.
     *
     * "LATER" BROKEN (0.7.34): more than LATER_BREAK times the tallest year,
     * it was drawn on the same scale and the twelve were slivers (Jerus's
     * city: D$721.4B after twelve years of D$2.2B to D$47.9B). Past that it
     * is a broken column LATER_CAP times the tallest year high, the scale
     * set to it, so the years fill the height; its figure is its whole.
     */
    Pieces.Columns ladderChart(DebtManager.Ladder ladder, String extraColour, String extraName, double height) {
        double revenueYear = ui.game.getEconomyManager().getNationalAccounts().getTotalRevenue() * 12;
        double peak = tallestYear(ladder);
        boolean broken = laterBroken(ladder);
        double scale = ladderScale(ladder);
        List<Column> cols = new ArrayList<>();
        for (int y = 0; y < ladder.years().size(); y++) {
            DebtManager.Rung r = ladder.years().get(y);
            boolean heaviest = y == ladder.heaviest() && r.owed() > 0;
            boolean say = r.total() >= Money.NOTHING && (y == 0 || heaviest || r.total() >= peak * .25);
            boolean wall = heaviest && revenueYear > 0 && r.owed() > revenueYear * CityNeeds.YEAR_WALL;
            String sub = y == 0 && r.fromMonth() >= 0 && CityCalendar.monthOfYear(r.fromMonth()) != 1
                    ? CityCalendar.shortMonthName(r.fromMonth()) + "–" + CityCalendar.shortMonthName(r.toMonth()) : null;
            int year = r.fromYear();
            cols.add(new Column(String.valueOf(year), sub, say ? d(r.total()) : null, rungParts(r, extraColour), false,
                    heaviest ? "heaviest" : null, wall ? Palette.BAD : Palette.TEXT_LABEL,
                    rungTip(r, revenueYear, extraName) + (wall ? ": " + WALL_WORDS : ""),
                    () -> openYear(year, false)));
        }
        if (ladder.later() != null) {
            DebtManager.Rung r = ladder.later();
            int year = r.fromYear();
            // Its figure under its name: the last year's "heaviest" was drawn over it (UX11).
            cols.add(new Column("later", d(r.total()), null, rungParts(r, extraColour), true, null, null,
                    rungTip(r, 0, extraName), () -> openYear(year, true), broken));
        }
        return columns(cols, scale, 0, height);
    }

    /** The tallest of the twelve years' columns, a proposed issue's ghost included. */
    static double tallestYear(DebtManager.Ladder ladder) {
        double peak = 0;
        for (DebtManager.Rung r : ladder.years()) peak = Math.max(peak, r.total());
        return peak;
    }

    /** Whether "later" is drawn broken (0.7.34): more than LATER_BREAK times the tallest year. */
    static boolean laterBroken(DebtManager.Ladder ladder) {
        double peak = tallestYear(ladder);
        return ladder.later() != null && peak > 0 && ladder.later().total() > peak * LATER_BREAK;
    }

    /** The ladder's scale: the tallest column - or, "later" broken, LATER_CAP tallest years, so the years fill the height. */
    static double ladderScale(DebtManager.Ladder ladder) {
        double peak = tallestYear(ladder);
        if (ladder.later() == null) return peak;
        return laterBroken(ladder) ? peak * LATER_CAP : Math.max(peak, ladder.later().total());
    }

    /** A rung's segments, foot first: each kind at home, then its dollar part striped; then a proposed issue's, as a ghost. */
    List<Segment> rungParts(DebtManager.Rung r, String extraColour) {
        List<Segment> parts = new ArrayList<>();
        for (int k = 0; k < 3; k++) {
            double abroad = r.abroadByKind()[k];
            double home = r.byKind()[k] - abroad;
            if (home > 0) parts.add(Segment.of(home, Palette.LADDER[k]));
            if (abroad > 0) parts.add(new Segment(abroad, Palette.LADDER[k], false, Palette.BUSINESS, null, null, null));
        }
        if (r.proposed() > 0 && extraColour != null) parts.add(ghost(r.proposed(), extraColour, null, null));
        return parts;
    }

    /** A column's tooltip: "2210 · D$579.0M: bonds D$579.0M, D$563.3M of it in dollars · 30% of a year's take" (the spec's section 3). */
    String rungTip(DebtManager.Rung r, double revenueYear, String extraName) {
        StringBuilder s = new StringBuilder(r.fromYear() == r.toYear() ? String.valueOf(r.fromYear())
                : r.fromYear() + "–" + r.toYear());
        s.append(" · ").append(d(r.owed()));
        boolean first = true;
        for (int k = 0; k < 3; k++) {
            if (r.byKind()[k] < Money.NOTHING) continue;
            s.append(first ? ": " : ", ").append(KIND_NAMES[k].toLowerCase()).append(' ').append(d(r.byKind()[k]));
            if (r.abroadByKind()[k] >= Money.NOTHING) s.append(", ").append(d(r.abroadByKind()[k])).append(" of it abroad");
            first = false;
        }
        if (first) s.append(": nothing owed falls in it");
        if (revenueYear > 0 && r.owed() >= Money.NOTHING) s.append(" · ").append(pc(r.owed() / revenueYear)).append(" of a year's take");
        if (extraName != null && r.proposed() >= Money.NOTHING) s.append(" · ").append(extraName).append(' ').append(d(r.proposed()));
        return s.toString();
    }

    /** The ladder's key: only the kinds drawn, "in dollars" when any is, the proposed issue's ghost; at the right, everything still to pay. */
    HBox ladderKey(DebtManager.Ladder ladder, String extraColour, String extraName) {
        double[] any = new double[3];
        double abroad = 0;
        List<DebtManager.Rung> rungs = new ArrayList<>(ladder.years());
        if (ladder.later() != null) rungs.add(ladder.later());
        for (DebtManager.Rung r : rungs) {
            for (int k = 0; k < 3; k++) any[k] += r.byKind()[k];
            abroad += r.abroad();
        }
        javafx.scene.layout.FlowPane key = keyRow();
        // Kept (KP5): each entry comes and goes with the paper, a scope of its own.
        for (int k = 0; k < 3; k++) {
            int kind = k;
            if (any[k] > 0) key.getChildren().add(Kept.scope("kind " + k, () -> keySwatch(Palette.LADDER[kind], KIND_NAMES[kind])));
        }
        if (abroad > 0) key.getChildren().add(Kept.scope("abroad", () -> keySwatch(Palette.BUSINESS, "the edge: abroad")));
        if (extraColour != null && ladder.proposed() > 0) {
            key.getChildren().add(Kept.scope("proposed", () -> swatch(extraColour, extraName, true)));
        }
        HBox.setHgrow(key, Priority.ALWAYS);
        key.setMaxWidth(Double.MAX_VALUE);
        Label total = words("everything still to pay " + d(ladder.owed())
                + (ladder.proposed() > 0 ? " · with it " + d(ladder.total()) : ""),
                Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        total.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP, key, total);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* ------------------------------ next due ------------------------------ */

    /**
     * NEXT DUE: the next five pieces to fall due, beside the ladder (0.7.32;
     * a card at the top of the hub from 0.7.24, the window's foot until
     * then). Each its amount - red inside FALLS DUE's three months, NEEDS
     * YOU's row, amber inside FALLS_DUE_SOON_MONTHS - its kind and its date;
     * a click opens the piece on The book. "+N more" past five. What fell
     * due at the last press stands at its top for the month, "rolled" or
     * "paid ✓" (the spec's section 5).
     *
     * CITY DEBT ONLY. The business sectors borrow too, and their paper is
     * their own problem - it is serviced out of sector cash and the player
     * cannot pay it off. Mixing the two here would put numbers in front of
     * the player that they have no control over, next to numbers they very
     * much do.
     */
    VBox nextDueCard() {
        Game g = ui.game;
        int month = g.getMonth();
        List<Debt> debts = new ArrayList<>(g.getDebtManager().getDebt());
        debts.sort(java.util.Comparator.comparingInt(Debt::getMaturityMonth));

        // In the money area's colour since 0.7.21, as the mockups' status bar has it.
        Label heading = Kept.label("NEXT DUE");
        heading.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.MONEY));
        VBox box = Kept.column(6, heading);
        String fell = fellDueWords();
        // Kept (KP5): what comes and goes is a scope each: the chip, the empty words with their door, a piece of paper (by what it is), the "more" door.
        if (fell != null) box.getChildren().add(Kept.scope("fell", () -> chip(fell, Palette.TEXT_LABEL)));
        if (debts.isEmpty()) {
            box.getChildren().add(Kept.scope("none", () -> words("No city debt outstanding.", Palette.SIZE_LABEL + 1, Palette.TEXT_MUTED)));
            box.getChildren().add(Kept.scope("borrow", () -> door("Borrow", Palette.ACCENT, () -> open("Borrow", "At home", null))));
        } else {
            for (int i = 0; i < Math.min(5, debts.size()); i++) {
                Debt next = debts.get(i);
                box.getChildren().add(Kept.scope(next, () -> nextDueRow(next, month)));
            }
            if (debts.size() > 5) {
                box.getChildren().add(Kept.scope("more", () -> door("+" + (debts.size() - 5) + " more", Palette.ACCENT, () -> open("The book", null, null))));
            }
        }
        // The borrow ticket's door until the console's Borrow is (UX15; UX14).
        box.getChildren().add(Kept.scope("quick", () -> door("Quick borrow", Palette.ACCENT, ui::openBorrowTicket)));
        if (narrow()) {
            box.setFillWidth(true);
            return box;
        }
        box.setMinWidth(214);
        box.setPrefWidth(214);
        box.setMaxWidth(214);
        return box;
    }

    /** One piece on NEXT DUE: its amount in its urgency, its kind's tag and its date; a click opens the line's page (CD6). */
    HBox nextDueRow(Debt debt, int month) {
        int due = debt.getMaturityMonth();
        boolean narrow = narrow();
        Label amount = figure(d(debt.getOustandingPrincipal()), 13, urgency(due - month));
        Label kind = tag(pieceTag(debt), instrumentColour(debt.getType()));
        Label when = words(CityCalendar.formatShort(due) + " · " + CityCalendar.until(month, due),
                Palette.SIZE_CAPTION + 1, Palette.TEXT_LABEL);
        HBox under = Kept.row(6, kind, when);
        under.setAlignment(Pos.CENTER_LEFT);
        // In the panel the piece is one line, its amount at the right (UX11).
        HBox row;
        if (narrow) {
            Region push = Kept.region();
            HBox.setHgrow(push, Priority.ALWAYS);
            row = Kept.row(6, under, push, amount);
        } else {
            row = Kept.row(0, Kept.column(1, amount, under));
            row.setMinHeight(36);
        }
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 2 4 2 4; -fx-background-radius: 4; -fx-cursor: hand;";
        // Kept (KP5): the look the pointer calls for is chosen from isHover() where it is set.
        row.setStyle(row.isHover() ? rest + " -fx-background-color: " + Palette.CONTROL + ";" : rest);
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + " -fx-background-color: " + Palette.CONTROL + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest));
        Kept.give(row.onMouseClickedProperty(), e -> openLine(debt));
        return row;
    }

    /** What fell due at the last press, for the month after it (the spec's section 5): "D$272.0M fell due · rolled", off the rollover's record or, by hand, the principal the treasury repaid; null when nothing did. */
    String fellDueWords() {
        Game g = ui.game;
        Rollover r = g.getRollover();
        if (r.getLastMonth() == g.getMonth() - 1 && r.getLastDue() >= Money.NOTHING) {
            return d(r.getLastDue()) + " fell due · " + (r.getLastRaised() > 0 ? "rolled" : "paid ✓");
        }
        if (g.hasTreasuryMonth() && g.getTreasuryRepaid() >= Money.NOTHING) {
            return d(g.getTreasuryRepaid()) + " fell due · paid ✓";
        }
        return null;
    }

    /* ------------------------------ the two settings ------------------------------ */

    /* ---------------------- ROLLING WHAT FALLS DUE (0.7.13) ----------------------
     *
     * Jerus: "you should have an option, where it defualt toggles on, so
     * basically the game checks whats going to mature next month, and issues
     * what the treasury is lacking ... either manual, aka you do it yourself,
     * or that it defualts to same structure, or that it defualts to 12 month
     * tbill". On the hub since 0.7.32 (both borrow pages until then): the
     * three chips, the chosen one's line, and NEXT MONTH - what falls due as
     * one bar, the part last year's surplus nets, the central bank's own
     * roll, each issue as a ghost with its paper, and what the cash pays -
     * Game.rolloverPlan(), the function the press books, so the bar here is
     * the issue there. Since CD2 (slice 9, D28 and D29) the card carries the
     * rollover's own cap under its chips - the same three chips as Borrow
     * (CapChips), on Game.getRolloverCap() - and a line on what a sale that
     * falls short at the cap does: the rest of the maturity is paid from the
     * cash, then the central bank's advances.
     */
    /** The rollover's three settings as chips, in Rollover.Mode's order. */
    static final String[] ROLLOVER_CHIPS = { "By hand", "Same structure", Rollover.BILL_MONTHS + "-month bills" };

    /** Each setting's one line (the spec's T35). */
    static final String[] ROLLOVER_LINES = {
        "Nothing automatic: what falls due is paid from the cash, and what it can't cover the central bank advances.",
        "A month ahead, what falls due is sold again as the same paper, once last year's surplus has paid its part.",
        "A month ahead, what falls due is sold again as " + Rollover.BILL_MONTHS + "-month bills at home, once last "
                + "year's surplus has paid its part.",
    };

    /** ...and each in full, on its chip (the old block's sentences). */
    static final String[] ROLLOVER_TIPS = {
        "Nothing automatic: what falls due is paid out of the treasury's cash, and what the cash cannot cover the "
                + "central bank advances.",
        "Each month the treasury looks at what falls due the next, nets last year's surplus from it, and issues the "
                + "rest a month ahead as the same paper - the same instrument, term and currency, dollars abroad in "
                + "dollars - at home instead while the window abroad is shut.",
        "Each month the treasury looks at what falls due the next, nets last year's surplus from it, and issues the "
                + "rest a month ahead as " + Rollover.BILL_MONTHS + "-month bills at home.",
    };

    /** The rollover's (i): the three settings, the central bank's own roll (T36) and the new paper's size (T39). */
    static final String ROLLOVER_INFO = "By hand, nothing is automatic: what falls due is paid out of the treasury's "
            + "cash, and what the cash cannot cover the central bank advances. The two automatic settings look at what "
            + "falls due next month, net last year's surplus from it, and issue the rest a month ahead - as the same "
            + "paper (instrument, term and currency, dollars abroad in dollars, at home while the window abroad is "
            + "shut), or as " + Rollover.BILL_MONTHS + "-month bills at home.\n\n"
            + "The central bank replaces what it holds of the paper falling due with the same par of the new paper, "
            + "at the price the market pays, on top of what is sold - so the issue is sized for the rest, and with "
            + "nothing to sell the market its par is issued it alone. What it pays under par comes back as its "
            + "remittance. Last year's surplus pays the market's part first and then the central bank's, so a surplus "
            + "the size of what falls due pays it all. While it holds more than the share it aims to hold, what it holds past that share "
            + "is repaid it instead, and raised with the rest. By hand, it rolls what it holds at issue, beside what "
            + "you sell; sell none and its holding is repaid it out of the treasury's cash.\n\n"
            + "The new paper is sized so its cash covers what falls due. It sells under its face - a bill by its "
            + "discount, a bond a little under 100, either by the issue's costs - so its face is more than the part of "
            + "the maturity it refinances: rolling for cash borrows the old paper's interest into the new principal, "
            + "at every roll. "
            + "The proceeds wait a month for the maturity - what pre-funding a redemption costs. A treasury short of "
            + "cash for its spending is still the central bank's to advance.";

    /** The rollover's cap block: its caption, and its (i), which says what the cap is and what a short sale does (D28, D29). */
    static final String ROLLOVER_CAP_TITLE = "THE HIGHEST YIELD IT WILL TAKE";
    static final String ROLLOVER_CAP_INFO = "The most the rollover will pay to sell what it refinances: fair plus a "
            + "point (the default, each piece's own fair), a yield you name (one yield for every piece, a short bill "
            + "and a long bond alike), or Fill it, which names none. Each piece sells at one yield, the lowest at which "
            + "the bids cover it, and everyone is filled at it, so the limit only costs anything if the bids need it.\n\n"
            + "A maturity is a promise and is paid in full. If the bids do not cover a sale at your limit it sells only "
            + "what was bid, and the rest of what falls due is paid from the treasury's cash and, past the cash, from "
            + "the central bank's advances: that is printing, and the inbox says how much. Fill it lets the yield rise "
            + "until the bidders' own rules cover the sale; the inbox names the tail when it passes fair plus a point.";

    /** The line under the rollover's chips: what the cap is for, and what a short sale does (D29); by hand, that nothing is sold for you. Pure. */
    static String rolloverCapWords(Rollover.Mode mode) {
        String short_ = "A sale that falls short at the cap pays the rest of what falls due from the cash, then the "
                + "central bank's advances.";
        return mode == Rollover.Mode.MANUAL
                ? "By hand nothing is sold for you; this is the cap the automatic settings sell at. " + short_
                : "Every piece the rollover sells is held to this. " + short_;
    }

    /** What the rollover's "at …" chip starts from: the 10-year bond's fair yield today, since the rollover sells many papers and has no one fair. */
    double rolloverFair() {
        return ui.game.getDebtManager().fairYield(Auction.Kind.BOND, 120, 0);
    }

    VBox rolloverCard() {
        return rolloverCard(rolloverChips, this::showFinanceMenu, narrow());
    }

    /** The same rollover choice over the map (UX14), with its surface's own cap controls and redraw. */
    VBox rolloverCard(CapChips chips, Runnable redraw, boolean narrow) {
        List<Node> rows = new ArrayList<>();
        rows.add(rolloverModes("ROLLING WHAT FALLS DUE", redraw));
        rows.addAll(rolloverCap(chips, true));
        rows.addAll(rolloverPlan(narrow ? PanelPieces.CARD_WIDE - 30 : 560));
        return card(rows.toArray(new Node[0]));
    }

    /** The rollover's three settings under `title` (none for null): the card's first row (UX22: the dock draws it without a title of its own). */
    private VBox rolloverModes(String title, Runnable redraw) {
        Game g = ui.game;
        Rollover.Mode mode = g.getRolloverMode();
        return Settings.rows(title, ROLLOVER_INFO, ROLLOVER_CHIPS,
                ROLLOVER_CHIPS[mode.ordinal()], ROLLOVER_LINES, ROLLOVER_TIPS, picked -> {
                    for (int i = 0; i < ROLLOVER_CHIPS.length; i++) {
                        if (ROLLOVER_CHIPS[i].equals(picked)) g.setRolloverMode(Rollover.Mode.values()[i]);
                    }
                    redraw.run();
                });
    }

    /** THE CAP (CD2, D28): the same three chips as Borrow, on the rollover's own cap, and what a short sale does (D29); with its caption when `titled`, the dock's card being the caption's own. */
    private List<Node> rolloverCap(CapChips chips, boolean titled) {
        List<Node> rows = new ArrayList<>(chips.setting(ROLLOVER_CAP_TITLE, ROLLOVER_CAP_INFO, rolloverFair(), false));
        if (!titled) rows.remove(0);
        rows.add(muted(rolloverCapWords(ui.game.getRolloverMode())));
        return rows;
    }

    /** NEXT MONTH as the rollover's card draws it: what falls due as one bar, how it is paid, and the last rollover, the note wrapped at `wide`. */
    private List<Node> rolloverPlan(double wide) {
        Game g = ui.game;
        Rollover.Plan plan = g.rolloverPlan();
        List<Node> rows = new ArrayList<>();
        // Kept (KP5): what comes and goes is a scope each.
        if (!(plan.due() > 0)) {
            rows.add(Kept.scope("nothing falls", () -> line("Next month: nothing falls due.")));
        } else {
            List<Segment> parts = new ArrayList<>();
            if (plan.netted() > 0) parts.add(seg(plan.netted(), Palette.MONEY,
                    "netted from last year's operating surplus " + d(plan.netted())));
            if (plan.centralBankPar() > 0) parts.add(seg(plan.centralBankPar(), Palette.MONEY_LIGHT,
                    "the central bank rolls its own at issue " + d(plan.centralBankPar())));
            for (Rollover.Issue issue : plan.issues()) {
                parts.add(ghost(issue.cash(), Palette.MONEY, issue.paper().replaceFirst("^a ", ""),
                        d(issue.cash()) + " raised as " + issue.paper() + ", " + issue.why(plan.mode())
                                + " · its face, as quoted today, " + d(issue.face())));
            }
            if (plan.fromCash() > 0) parts.add(seg(plan.fromCash(), Palette.MONEY_DARK,
                    "paid from the treasury's cash " + d(plan.fromCash())));
            rows.add(Kept.scope("bar", () -> segmentBar(parts, plan.due(), null, 0, 12)));
            rows.add(Kept.scope("plan", () -> noteLine(planWords(plan), surplusWords(plan), wide)));
        }
        String last = lastRollWords();
        if (last != null) rows.add(Kept.scope("last", () -> muted(last)));
        return rows;
    }

    /** NEXT MONTH in one line (the spec's T37): what falls due and where each part of it goes - the bar's parts in words, so the bar needs no key. */
    String planWords(Rollover.Plan plan) {
        StringBuilder s = new StringBuilder("Next month " + d(plan.due()) + " falls due");
        if (plan.dueAbroad() > 0) s.append(" (").append(d(plan.dueAbroad())).append(" of it abroad)");
        if (plan.mode() == Rollover.Mode.MANUAL) {
            s.append(": by hand, the treasury's cash pays ").append(d(plan.fromCash()));
            if (plan.centralBankPar() > 0) s.append(", and the central bank rolls its own ").append(d(plan.centralBankPar()));
            return s.append('.').toString();
        }
        s.append(": last year's operating surplus nets ").append(d(plan.netted()));
        if (plan.centralBankPar() > 0) s.append(", the central bank rolls its own ").append(d(plan.centralBankPar()));
        if (plan.issues().isEmpty()) {
            s.append(plan.fromCash() > 0 ? ", and " + d(plan.fromCash()) + " - under the smallest deal worth "
                    + "arranging - is paid from the cash" : ", and nothing is raised");
        } else {
            s.append(", and ").append(d(plan.toRaise())).append(" is raised as ");
            for (int i = 0; i < plan.issues().size(); i++) {
                Rollover.Issue issue = plan.issues().get(i);
                s.append(i == 0 ? "" : i == plan.issues().size() - 1 ? " and " : ", ").append(issue.paper());
                if (plan.issues().size() > 1) s.append(" (").append(d(issue.cash())).append(')');
            }
            s.append(", about ").append(d(plan.issued())).append(" of new face");
            if (plan.fromCash() > 0) s.append("; the cash pays ").append(d(plan.fromCash()));
        }
        return s.append('.').toString();
    }

    /** NEXT MONTH's (i): the year's surplus and what is used of it, and the central bank's part (the old block's lines). */
    String surplusWords(Rollover.Plan plan) {
        StringBuilder s = new StringBuilder(String.format("Last year's operating surplus, what the city built left out: %s. Of it netted already this year, "
                + "or kept for the fund: %s.", d(plan.surplus()), d(plan.used())));
        if (ui.game.fundReservation() > 0) {
            s.append(" Kept for the fund's pay-in at the year end: ").append(d(ui.game.fundReservation())).append('.');
        }
        if (plan.centralBankDue() > 0) {
            s.append(String.format(" Of what falls due the central bank holds %s: last year's operating surplus pays off %s of "
                    + "it, it rolls %s itself at issue, and %s is repaid it as more than the share it aims to hold.",
                    d(plan.centralBankDue()), d(plan.centralBankNetted()), d(plan.centralBankPar()),
                    d(plan.centralBankRunsOff())));
        }
        return s.toString();
    }

    /**
     * The last rollover, in a muted line (the spec's T38), or null when none
     * has run: dated by the month what it rolled fell due in - the month
     * after the press it ran at, Rollover.getLastMonth().
     */
    String lastRollWords() {
        Rollover r = ui.game.getRollover();
        if (r.getLastMonth() < 0) return null;
        return String.format("Last, falling due in %s: %s, %s netted from the surplus, %s.",
                CityCalendar.format(r.getLastMonth() + 1), d(r.getLastDue()), d(r.getLastNetted()),
                r.getLastIssued() >= Money.NOTHING ? d(r.getLastIssued()) + " of new paper raised " + d(r.getLastRaised())
                        : "nothing re-borrowed");
    }

    /* ---------------------- WHEN THE BANK FAILS (0.7.14) ----------------------
     *
     * Jerus: "Treasury setting, auto". On the hub since 0.7.32 (both borrow
     * pages and the fund's until then): the two chips, the chosen one's
     * line, the card red with the button while the bank waits frozen, and
     * the last resolution. The rescue is Game.resolveBank() whichever way it
     * is triggered.
     */
    /** The rescue's two settings as chips, in TreasuryFund.RescueMode's order. */
    static final String[] RESCUE_CHIPS = { "Automatic", "Wait for my button" };

    /** Each setting's one line (the spec's T40). */
    static final String[] RESCUE_LINES = {
        "The month it fails, the city resolves it and it reopens.",
        "It stays frozen until you press Resolve, here or on the Bank tab.",
    };

    /** The rescue's (i): both settings in full (the old block's T40). */
    static final String RESCUE_INFO = "Automatic: the month the bank fails, the city resolves it - its owners lose "
            + "everything, the city pays the hole and the capital to reopen, from the treasury's cash first and what "
            + "that lacks the central bank advances, and every share goes to the fund's rescue book. The bank reopens "
            + "that month.\n\nWait for my button: a failed bank stays frozen, carrying its hole and lending nothing "
            + "new, until you press the button here or on the Bank tab. The resolution is then the same as the "
            + "automatic one.";

    VBox rescueCard() {
        return cardOn(cardStyle(ui.game.canResolveBank() ? Palette.BAD : Palette.EDGE), rescueRows("WHEN THE BANK FAILS").toArray(new Node[0]));
    }

    /**
     * The rescue's choices, a row each (UX22: the card's content, which the dock and the full card both draw): its two settings under
     * `title` (none for null), and where the bank has failed what resolving it costs with its button, and the last resolution.
     */
    List<Node> rescueRows(String title) {
        Game g = ui.game;
        TreasuryFund.RescueMode mode = g.getRescueMode();
        List<Node> rows = new ArrayList<>();
        rows.add(Settings.rows(title, RESCUE_INFO, RESCUE_CHIPS, RESCUE_CHIPS[mode.ordinal()],
                RESCUE_LINES, RESCUE_LINES, picked -> {
                    for (int i = 0; i < RESCUE_CHIPS.length; i++) {
                        if (RESCUE_CHIPS[i].equals(picked)) g.setRescueMode(TreasuryFund.RescueMode.values()[i]);
                    }
                    showFinanceMenu();
                }));
        // Kept (KP5): what comes and goes is a scope each, and a tooltip is the node's own (Kept.tip), its text set.
        if (g.canResolveBank()) {
            double cost = g.bankRecapitalisationNeeded();
            rows.add(Kept.scope("failed", () -> infoLine("The bank has failed and waits for the city: resolving it costs " + d(cost)
                    + ".", RESOLVE_INFO, true, Palette.SIZE_BODY, Palette.BAD_TEXT, 560)));
            rows.add(Kept.scope("resolve", () -> {
                Button resolve = Kept.of(Button.class, Button::new);
                resolve.setText("Resolve the bank – " + d(cost));
                resolve.setStyle("-fx-background-color: " + Palette.CONFIRM + "; -fx-text-fill: white;"
                        + " -fx-padding: 6 16 6 16;");
                Kept.give(resolve.onActionProperty(), e -> {
                    g.resolveBank();
                    showFinanceMenu();
                });
                return resolve;
            }));
        }
        TreasuryFund.Resolution last = g.getLastResolution();
        if (last != null) {
            rows.add(Kept.scope("last", () -> {
                Label foot = muted(String.format("Last: %s - the city put in %s.", CityCalendar.format(last.month()),
                        d(last.paid())));
                Tooltip whole = Kept.tip(foot, String.format("The last, in %s: the city put in %s, %s from the treasury's cash "
                                + "and %s advanced by the central bank; the old owners lost %s at the last price.",
                        CityCalendar.format(last.month()), d(last.paid()), d(last.fromCash()), d(last.advanced()),
                        d(last.ownersLost())), 250);
                whole.setWrapText(true);
                whole.setMaxWidth(POPOVER_WIDTH);
                return foot;
            }));
        }
        return rows;
    }

    /** The rollover and the rescue, as Borrow and the fund's Rules & cash (its Holdings until 0.7.39) point at them (the spec's D3): "What falls due rolls as the same structure; a failed bank is resolved automatically." */
    String settingsWords() {
        Game g = ui.game;
        String roll = switch (g.getRolloverMode()) {
            case MANUAL -> "What falls due is paid by hand";
            case SAME_STRUCTURE -> "What falls due rolls as the same structure";
            case TWELVE_MONTH_BILL -> "What falls due rolls into " + Rollover.BILL_MONTHS + "-month bills";
        };
        String rescue = g.getRescueMode() == TreasuryFund.RescueMode.AUTOMATIC
                ? "a failed bank is resolved automatically" : "a failed bank waits for your button";
        return roll + "; " + rescue + ".";
    }

    /** ...as a line with its door to the hub's two cards. */
    HBox settingsPointer() {
        Label says = words(settingsWords(), Palette.SIZE_LABEL + 1, Palette.TEXT_MUTED);
        HBox row = Kept.row(Palette.GAP, says, door("Change on Finances", Palette.ACCENT, () -> showOnHub(RESCUE)));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* ------------------------------ the four doors (UX22; the six areas until then) ------------------------------ */

    /** One door's tile, worked out without drawing it: its figure and the colour it is drawn in, its line and the line's colour, and an amber chip (null: none). */
    record AreaCard(String area, String figure, String figureTone, String line, String lineTone, String chip) { }

    /**
     * The four doors' figures, in DOORS' order (pure: the check reads them as the tiles show them): the two Borrow doors' rates as UX15
     * left them, the cash a buyback pays from in the treasury's own colour (`all` is NEEDS YOU's), and the fund's worth.
     */
    List<AreaCard> areaWords(List<CityNeeds.Need> all) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        TreasuryFund fund = g.getFund();
        double fundValue = g.fundValue();
        return List.of(
                // What the paper would cost, and not the borrowing rate again: the head's YOUR RATE has that.
                new AreaCard("Borrow at home", pct2(rolloverFair()), Palette.TEXT_HEAD, "a 10-year bond at fair", Palette.TEXT_LABEL, null),
                new AreaCard("Borrow abroad", ledger.foreignWindowOpen() ? pct2(ledger.foreignRate()) : "shut", Palette.TEXT_HEAD,
                        ledger.foreignWindowOpen() ? "in " + moneyWords(Currency.FOREIGN_CODE) + ", the window open" : "the window abroad is shut",
                        ledger.foreignWindowOpen() ? Palette.TEXT_LABEL : Palette.BAD, null),
                new AreaCard("Buy back", d(g.getCash()), treasuryTone(all), "the cash a buyback pays from", Palette.TEXT_LABEL, null),
                new AreaCard("The city's fund", fundValue > 0 ? d(fundValue) : "empty", fundValue > 0 ? Palette.TEXT_HEAD : Palette.TEXT_LABEL,
                        fund.getToRaise() > 0 ? "selling " + d(fund.getToRaise()) + " to pay its withdrawal"
                                : fund.getTransferShort() > 0 ? d(fund.getTransferShort()) + " of its transfer unpaid"
                                : fund.getTransferPaid() > 0 ? "paid " + d(fund.getTransferPaid()) + " to the treasury"
                                : String.format("takes %.0f%% of the year's surplus", fund.getDial() * 100),
                        fund.getTransferShort() > 0 && !(fund.getToRaise() > 0) ? Palette.WARN : Palette.TEXT_LABEL, null));
    }

    /** A door's card or tile: its ground, the edge the pointer lights, and the page a click opens. */
    void doorLook(VBox c, Door door) {
        String rest = "-fx-padding: 9 10 10 10; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand; -fx-border-color: ";
        // Kept (KP5): the edge the pointer calls for is chosen from isHover() where it is set.
        c.setStyle(rest + (c.isHover() ? Palette.ACCENT : Palette.EDGE) + ";");
        c.getProperties().put(DOOR, door.name());
        Kept.give(c.onMouseEnteredProperty(), e -> c.setStyle(rest + Palette.ACCENT + ";"));
        Kept.give(c.onMouseExitedProperty(), e -> c.setStyle(rest + Palette.EDGE + ";"));
        Kept.give(c.onMouseClickedProperty(), e -> open(door.area(), door.page(), null));
    }

    /** The key in a hub door's properties for its name, for a bench to find it by. */
    static final String DOOR = "finances.door";

    /* =====================================================================
       THE POSITION (0.7.32; one page of cards since UX22)

       Can the city carry what it owes, and does the market mind? One page
       since UX22 (mockup 3 of study UX19C; four tabs until then): its head
       says the cash, what is owed, the net and the debt against output; the
       jump chips under it take the place of the tabs, each scrolling to its
       card - the debt service on its band, who holds the paper, your rate.
       The ten-year rate taken apart is docked beside the panel (PageDock),
       and in a wide page's own column laid wide. What the market expects the
       dial to do (expectCard) is the central bank's now: it is not drawn
       here. The balance, the economy's shares, the debt over the years, the
       curve, the real rates and what each measure has used are the wide
       page's, and the panel says so in one line.

       NO VERDICT OF THE SCREEN'S OWN (the spec's D7, B4). The page judged
       debt at 60% and 120% of a year's output - "comfortable", "carryable",
       "more than a year of output, and the market is pricing it" - while
       the market priced a city at 157% of its output at 1.32%, rated AAA.
       What the market says is the rate and its two measures (Your rate);
       the sentence says how far along them the city is.
       ===================================================================== */

    void positionPage(VBox page, List<CityNeeds.Need> all) {
        boolean narrow = narrow();
        // Kept (KP5): each section is a scope of its own, keyed by what it is, so what one makes shifts none of the others' nodes.
        page.getChildren().add(Kept.scope("jumps", this::jumpChips));
        page.getChildren().add(positionSection(SERVICE_CARD, "debt service", this::debtServiceCards));
        page.getChildren().add(positionSection(HOLDERS_CARD, "who holds it", this::holdersCards));
        page.getChildren().add(positionSection(RATE_CARD, "your rate", this::yourRateCards));
        if (narrow) {
            // The ten-year rate taken apart stands beside the panel; the page's other pictures are the wide page's, and a line says so.
            if (ui.frame != null) ui.frame.dock.show(POSITION_DOCK, List.of(() -> partsCard(true)));
            page.getChildren().add(Kept.scope("wide", () -> PanelPieces.openWide(ui, "The balance and the economy's shares, the debt over the years, the curve, the real rates, and what each measure has used",
                    null)));
            return;
        }
        if (ui.frame != null) ui.frame.dock.hide();
        page.getChildren().add(two(Kept.scope("balance", this::balanceCard), Kept.scope("economy", this::economyCard)));
        page.getChildren().add(Kept.scope("owed chart", this::owedChartCard));
    }

    /** One of the position's sections: a scope of its own that is the card a chip and an old page's name scroll to (targets), marked CARD for the bench. */
    private VBox positionSection(String card, String scope, java.util.function.Supplier<VBox> draw) {
        VBox section = Kept.scope(scope, draw);
        section.getProperties().put(CARD, card);
        targets.put(card, section);
        return section;
    }

    /** The jump chips under the head (mockup 3): one to each card, each with its icon, and at the right the debt and the rate over the years in City History. */
    HBox jumpChips() {
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox row = Kept.row(6,
                Kept.scope("to", () -> chipStrip(JUMP_CHIPS, JUMP_ICONS, null, Palette.SIZE_LABEL, this::jumpTo)),
                push,
                Kept.scope("years", () -> chipStrip(new String[] {OVER_THE_YEARS}, new String[] {Icons.REPORTS}, null, Palette.SIZE_LABEL, name -> overTheYears())));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A jump chip pressed: the page scrolled to the card it names. */
    void jumpTo(String chip) {
        for (int i = 0; i < JUMP_CHIPS.length; i++) if (JUMP_CHIPS[i].equals(chip)) scrollTo(targets.get(JUMP_CARDS[i]));
    }

    /**
     * A position card's head (UX22, mockup 3): its icon, its title in capitals with an (i), what it is about in muted words, and at its
     * right a tag, a door or a figure (null for none).
     */
    static HBox positionCaption(String svg, String title, String about, String info, Node right) {
        HBox row = caption(title, info);
        row.getChildren().add(0, icon(svg, Palette.ACCENT, 14));
        if (about != null) row.getChildren().add(muted(about));
        if (right != null) {
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            row.getChildren().addAll(gap, right);
        }
        return row;
    }

    /** THE BALANCE's (i): the spec's T7. */
    static final String BALANCE_INFO = "A negative net position is not by itself a problem - a city that borrows to "
            + "build owns the building. What decides whether the debt is carryable is when it falls due (the hub's "
            + "ladder) and whether the month's revenue covers what the month's paper costs (Debt service). The net "
            + "position is the cash - below nothing when it is overdrawn - less the paper and what the central bank "
            + "has advanced. The paper is counted at what the books carry it at: its face less the discount not yet "
            + "worn off, or plus the premium. What the market would pay for it today is a note under the figure, "
            + "not on the books.";

    /** The line under THE BALANCE's bars: three readings of the same paper. */
    static final String PAPER_VALUES_INFO = "The same paper three ways. Its face is what falls due. What the books "
            + "carry it at is the face less the discount not yet worn off, so it climbs to the face by the day it "
            + "falls due; the bar and the net position use it. What it is worth today is what the market would pay "
            + "for it now at the going rate: a note a government discloses and does not book.";

    /** THE BALANCE: the cash against what is owed, two bars on one scale, and the net position (the spec's section 3 B). */
    VBox balanceCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        double cash = g.getCash();
        double held = Math.max(0, cash);
        // The paper at what the books carry it at (CD3), not at its face: the face and the market's worth are
        // the line under the bars.
        double face = ledger.getAllPrincipal(), principal = ledger.getCarryingValue(), worth = ledger.getFairValue();
        double overdraft = ledger.getOverdraft();
        double advanced = g.getCentralBank().getAdvancesToTreasury();
        double scale = Math.max(held, principal + overdraft + advanced);
        VBox card = card(caption("THE BALANCE", BALANCE_INFO));
        card.getChildren().add(cardLine("In the treasury", d(cash), cash < 0 ? Palette.BAD : null));
        card.getChildren().add(segmentBar(List.of(seg(held, Palette.MONEY, "in the treasury " + dFull(cash))),
                scale > 0 ? scale : 1, null, 0, 16));
        card.getChildren().add(cardLine("Owed, as carried", d(principal), null));
        card.getChildren().add(segmentBar(List.of(seg(principal, Palette.MONEY_DARK, "owed on paper, as carried " + dFull(principal)),
                        seg(overdraft, Palette.BAD, "overdrawn " + dFull(overdraft)),
                        seg(advanced, Palette.BAD, "advanced by the central bank " + dFull(advanced))),
                scale > 0 ? scale : 1, null, 0, 16));
        // Kept (KP5): what comes and goes is a scope each.
        if (overdraft > 0 || advanced > 0) {
            card.getChildren().add(Kept.scope("owed more", () -> words((overdraft > 0 ? "+ " + d(overdraft) + " overdrawn  " : "")
                    + (advanced > 0 ? "+ " + d(advanced) + " advanced by the central bank" : ""),
                    Palette.SIZE_LABEL + 1, Palette.BAD)));
        }
        // ...the face, the carrying value and the market's worth in one line (spec-city-debt.md 5.4): the last
        // is a note a government discloses and does not book, so it is said not to be on the books.
        if (face > 0 || principal > 0) {
            // The panel's row at the head has the face and the carrying value: here only what it does not.
            card.getChildren().add(Kept.scope("values", () -> narrow()
                    ? noteLine("worth today " + d(worth) + ": what the market would pay, not on the books", PAPER_VALUES_INFO, PanelPieces.CARD_WIDE)
                    : noteLine("at face " + d(face) + " · carried " + d(principal) + " · worth today "
                            + d(worth) + " (a note: what the market would pay; not on the books)", PAPER_VALUES_INFO, 440)));
        }
        // ...and the net is the head's NET in the panel.
        if (!narrow()) {
            HBox net = Kept.row(Palette.GAP, figure(signedD(g.getNetPositionAtCarrying()), 22, Palette.TEXT_HEAD),
                    words("net", Palette.SIZE_BODY + 1, Palette.TEXT_LABEL));
            net.setAlignment(Pos.BASELINE_LEFT);
            card.getChildren().add(net);
        }
        return card;
    }

    /** AGAINST THE ECONOMY's (i): the spec's T9, rewritten from the market's own measure (B4). */
    String economyInfo(double ratio) {
        DebtManager ledger = ui.game.getDebtManager();
        return String.format("The city owes %s of a year of what it produces. The market prices that on its own "
                        + "scale: debt against output adds up to %.0f points to the city's rate, all of it at %.0f years "
                        + "of output, and it has used %s of that so far - Your rate takes it apart. No line here is a "
                        + "verdict of this page's own: the rate is the market's.",
                pc(ratio), DebtManager.maxSpreadPerMeasure() * 100, DebtManager.fullStressMultiple(),
                pc(ledger.gdpStress()));
    }

    /** How wide a name of AGAINST THE ECONOMY's rows is in the panel: "A year of revenue" in one line, a longer one in two. */
    private static final double ECONOMY_NAME_NARROW = 112;

    /** AGAINST THE ECONOMY: the debt, a year of its coupon and a year of revenue, each a share of a year's output, on one scale. */
    VBox economyCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double annual = annualGdp(na);
        double principal = ledger.getAllPrincipal();
        if (!(annual > 0)) {
            // Kept (KP5): the short card is an alternative to the whole one, a scope of its own.
            return Kept.scope("no output", () -> card(caption("AGAINST THE ECONOMY", null),
                    line("There is no output recorded yet, so nothing here can be put in proportion.")));
        }
        double[] amounts = {principal, ledger.getMonthlyCoupon() * 12, na.getTotalRevenue() * 12};
        String[] names = {"Debt outstanding", "A year of coupon", "A year of revenue"};
        String[] tips = {"owed " + dFull(principal), "a month's coupon " + dFull(ledger.getMonthlyCoupon()) + ", a year of it",
                "a month's revenue " + dFull(na.getTotalRevenue()) + ", a year of it"};
        double most = 0;
        for (double v : amounts) most = Math.max(most, v / annual);
        VBox card = card(caption("AGAINST THE ECONOMY", economyInfo(principal / annual),
                hint(ofAnnualGdp(na) + " " + d(annual))));
        for (int i = 0; i < amounts.length; i++) {
            Label name = words(names[i], Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
            // The panel's names are as wide as a name needs and wrap, the bar taking the rest; the wide sheet's are 180.
            double nameWide = narrow() ? ECONOMY_NAME_NARROW : 180;
            name.setMinWidth(nameWide);
            name.setPrefWidth(nameWide);
            name.setMaxWidth(nameWide);
            Region bar = segmentBar(List.of(seg(amounts[i] / annual, Palette.MONEY, tips[i])), most > 0 ? most : 1, null, 0, 10);
            HBox.setHgrow(bar, Priority.ALWAYS);
            Label share = figure(pc1(amounts[i] / annual), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD);
            share.setMinWidth(64);
            share.setAlignment(Pos.CENTER_RIGHT);
            HBox row = Kept.row(Palette.GAP, name, bar, share);
            row.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().add(row);
        }
        if (gdpEstimated(na)) {
            card.getChildren().add(Kept.scope("estimated", () -> noteLine("a year scaled up from " + na.getMonthsRecorded() + " months",
                    String.format("This city has only %d months of output recorded, so the year is scaled up from "
                            + "those rather than measured.", na.getMonthsRecorded()), 560)));
        }
        return card;
    }

    /** OWED AND YOUR RATE: City History's public debt and borrowing rate on two axes, the borrowing decisions as flags (the spec's section 5). */
    VBox owedChartCard() {
        HistorySave h = ui.game.getHistorySave();
        // The panel's chart has no flags, whose names there is no room to say; the wide sheet's has them.
        VBox card = card(caption("OWED AND YOUR RATE", "Public debt on the left axis, the borrowing rate on the right, "
                        + "month by month; " + (narrow() ? "the wide page flags each borrowing decision, " : "a flag is a borrowing decision - an issue, a buyback, the rollover's setting, "
                        + "a default abroad. ") + "City History has every line, over the whole of the city's life.",
                // The panel's foot has the same door.
                narrow() ? null : door("Over the years", Palette.ACCENT, () -> ui.historyScreen.openOn("debt", "interestRate"))));
        if (h.months() < 2) {
            card.getChildren().add(Kept.scope("short", () -> line("Not enough months recorded yet.")));
            return card;
        }
        HistoryScreen.Trace debt = ui.historyScreen.traceFor("debt");
        HistoryScreen.Trace rate = ui.historyScreen.traceFor("interestRate");
        // Kept (KP5), as the Bank's charts are: made once in its scope, told its data and its size at every draw.
        TimeChart chart = Kept.of(TimeChart.class, () -> new TimeChart(new ChartModel(), java.util.Set.of(), false));
        chart.setData(h.getMonth(), List.of(
                        new TimeChart.Line("debt", debt.label(), Palette.MONEY, 0, ui.historyScreen.historyValues(h, "debt"),
                                v -> HistoryScreen.plotScale(debt.unit(), v), v -> ui.historyScreen.fmtUnit(debt.unit(), v), ""),
                        new TimeChart.Line("interestRate", rate.label(), Palette.ORE, 1,
                                ui.historyScreen.historyValues(h, "interestRate"),
                                v -> HistoryScreen.plotScale(rate.unit(), v), v -> ui.historyScreen.fmtUnit(rate.unit(), v), "")),
                HistoryScreen.axisFor(debt.unit()), HistoryScreen.axisFor(rate.unit()), false, false, null,
                List.of(), List.of(), narrow() ? List.<ChartModel.Flag>of() : ChartModel.onAxis(ChartModel.flags(ui.game.getDecisions(), DecisionLog.BORROWING),
                        h.getMonth().get(0)),
                "no months recorded yet");
        // The panel's chart is a card's width across (UX11); the wide sheet's is its own.
        if (narrow()) chart.setSize(PanelPieces.CARD_WIDE, 150);
        else chart.setSize(1160, 160);
        card.getChildren().add(chart);
        card.getChildren().add(keyRow(keySwatch(Palette.MONEY, debt.label() + ", left"),
                keySwatch(Palette.ORE, rate.label() + ", right")));
        return card;
    }

    /* =====================================================================
       DEBT SERVICE (0.7.32)

       Can the take carry the paper? THE GAUGE leads, with two marks on
       the comfortable-felt-constrained bands (CityNeeds.SERVICE_FELT and
       SERVICE_CONSTRAINED): a month's coupon against a month's revenue, and
       the next twelve months of coupons and principal - the first twelve
       of every piece's payments, the ladder's own read - against twelve
       months of it. The page added last month's principal to the coupon
       and called it "debt service" while the strip called the coupon alone
       the same (the spec's B3): the month after a note fell due it read
       170.6% of revenue, red, on a city paying 1.5%. Last month's
       principal is LAST MONTH's now, split as the rollover booked it.
       ===================================================================== */

    /** The position's first card (UX22): the gauge, then last month's interest and principal and, with dollar paper, a year of its service. */
    VBox debtServiceCards() {
        // Kept (KP5): each card is a scope of its own; the foreign card comes and goes with the dollar debt.
        return Kept.column(Palette.GAP, Kept.scope("service", this::serviceCard),
                two(Kept.scope("last month", this::lastMonthCard),
                        ui.game.getDebtManager().hasForeignDebt() ? Kept.scope("foreign", this::foreignCard) : null));
    }

    /** The band words, by CityNeeds.serviceLevel(). */
    static final String[] SERVICE_WORDS = {"comfortable", "felt", "constrained"};

    /** The debt service card's title and what it is about (mockup 3), the same with a take and with none. */
    static final String DEBT_SERVICE_TITLE = "DEBT SERVICE", DEBT_SERVICE_ABOUT = "what the paper asks, against the take";

    /** The gauge's (i): the spec's T15 and T17, on two marks. */
    static final String SERVICE_INFO = "What the city pays its lenders against what it collects, because a lender is "
            + "repaid out of what the city collects and not out of what the economy produces. Two marks: a month's "
            + "coupon against a month's revenue - the running cost - and everything the paper asks over the next "
            + "twelve months, coupons and principal, against twelve months of revenue - what has to be found or "
            + "refinanced. Comfortable under 12%, felt to 25%, constrained past it: the level at which a real city "
            + "stops being able to choose what it spends on, because the choice has already been made.";

    /**
     * WHAT THE PAPER ASKS, AGAINST THE TAKE: the gauge on the three bands with its two marks, and the key to them.
     * Its measure is one in every city, THE NEXT 12 MONTHS - what falls due in them, coupons and principal, over twelve
     * months of the take, the hub's own (FinanceFigures.service) - and its colour follows that; a month's coupon
     * alone is a mark of its own with its own words. Since UX22 the card says its figure large, as the head of its page no longer does.
     */
    Node serviceCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double revenue = na.getTotalRevenue();
        double coupon = ledger.getMonthlyCoupon();
        double next12 = ledger.dueWithin(12);
        if (!(revenue > 0)) {
            // Kept (KP5): the short card is an alternative to the whole one, a scope of its own.
            return Kept.scope("no take", () -> card(positionCaption(Icons.CALENDAR, DEBT_SERVICE_TITLE, DEBT_SERVICE_ABOUT, SERVICE_INFO, null),
                    line("Nothing came in this month, so nothing can be put against it.")));
        }
        double month = coupon / revenue, year = next12 / (revenue * 12);
        int level = CityNeeds.serviceLevel(year);
        String tone = BuildScreen.verdict(level);
        double top = .5;
        Pieces.SegmentBar gauge = segmentBar(List.of(
                        ghost(CityNeeds.SERVICE_FELT, Palette.GOOD, null, "comfortable: under " + pc(CityNeeds.SERVICE_FELT)),
                        ghost(CityNeeds.SERVICE_CONSTRAINED - CityNeeds.SERVICE_FELT, Palette.WARN, null,
                                "felt: " + pc(CityNeeds.SERVICE_FELT) + " to " + pc(CityNeeds.SERVICE_CONSTRAINED)),
                        ghost(top - CityNeeds.SERVICE_CONSTRAINED, Palette.BAD, null,
                                "constrained: past " + pc(CityNeeds.SERVICE_CONSTRAINED))), top,
                List.of(new Tick(Math.min(month, top), Palette.TEXT_HEAD, 3, null, "a month's coupon, in cash, " + pc1(month) + " of a month's take"),
                        new Tick(Math.min(year, top), Palette.ACCENT, 3, null, "the next 12 months " + pc1(year) + " of twelve months' take")), 0, 14);
        javafx.scene.layout.FlowPane marks = keyRow(keySwatch(Palette.TEXT_HEAD, "a month's coupon, in cash: " + pc1(month) + " of a month's take"
                                + (month > top ? " (past the end)" : "")),
                keySwatch(Palette.ACCENT, "the next 12 months: " + pc1(year) + " of twelve months' take" + (year > top ? " (past the end)" : "")),
                words("comfortable to " + pc(CityNeeds.SERVICE_FELT) + " · felt to " + pc(CityNeeds.SERVICE_CONSTRAINED)
                        + " · constrained past it, to " + pc(top) + " drawn", Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        // UX22: the next twelve months' share is this card's now, large and in the verdict's colour, with what falls due against what comes in;
        // the verdict is a tag at its head and the card's edge.
        Label share = figure(pc1(year), 24, tone);
        Label said = words("of the next twelve months' take: " + d(next12) + " falls due, against " + d(revenue) + " a month coming in",
                Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        HBox lead = Kept.row(8, share, said);
        lead.setAlignment(Pos.BASELINE_LEFT);
        VBox card = cardOn(cardStyle(Palette.RAISED, tone + "66"),
                positionCaption(Icons.CALENDAR, DEBT_SERVICE_TITLE, DEBT_SERVICE_ABOUT, SERVICE_INFO, chip(SERVICE_WORDS[level], tone)), lead, gauge, marks,
                cardLine("A month's coupon, in cash", d(coupon), null),
                line(String.format("The next twelve months are put against twelve months of this month's take, %s a month. "
                        + "The budget's interest, the coupons and the discount wearing off, is LAST MONTH's, below.", d(revenue))));
        return card;
    }

    /** LAST MONTH's (i): the spec's T14. */
    static final String LAST_MONTH_INFO = "Only the interest is an expense; the principal is a balance-sheet movement. "
            + "The interest is the coupon paid in cash and the discount wearing off the paper, which no cash pays "
            + "until the paper falls due (paper sold over its face runs the other way). The coupon and the principal "
            + "leave the treasury, which is why both are on the ladder, and separated on the Government spending "
            + "page. A linked bond's indexation is an expense beside the interest, listed under it. What fell due "
            + "was netted from last year's surplus, raised again as new paper by the rollover, or paid from the cash.";

    /** The inflation uplift line's (i) on LAST MONTH (CD5, spec-city-debt.md 5.4). */
    static final String UPLIFT_INFO = "A linked bond's principal follows the price index, and the books catch up with "
            + "it every month: what the index added to what the city will owe is charged as an expense, beside the "
            + "interest and not part of it. It is not cash until the bond falls due: that month the city pays all the "
            + "uplift its months have booked, with the face, so the cash line can be more than the month's expense. In "
            + "a month the index fell it is below nothing, and the face is still owed whole.";

    /** LAST MONTH: the interest on the city's paper (the coupon paid and the discount wearing off), and the principal that fell due at the last press split as the rollover booked it. */
    VBox lastMonthCard() {
        Game g = ui.game;
        Rollover r = g.getRollover();
        // The interest is the effective interest (CD3): the coupons paid in cash and the discount the month
        // amortised, which the budget charges and no cash paid. The principal is not interest.
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        VBox card = card(caption("LAST MONTH", LAST_MONTH_INFO));
        card.getChildren().add(cardLine("Interest on the city's paper", d(na.getInterestExpense()), null));
        card.getChildren().add(cardLine("...the coupon paid", d(na.getInterestPaidInCash()), Palette.TEXT_LABEL));
        // Kept (KP5): what comes and goes is a scope each.
        if (Money.something(na.getInterestNotCash())) {
            card.getChildren().add(Kept.scope("not cash", () -> cardLine(na.getInterestNotCash() > 0 ? "...the discount wearing off (no cash)"
                    : "...less the premium wearing off (no cash)", d(na.getInterestNotCash()), Palette.TEXT_LABEL)));
        }
        // The linked bonds' indexation (CD5): an expense beside the interest and not part of it, mostly not cash.
        if (Money.something(na.getInflationUplift())) {
            card.getChildren().add(Kept.scope("uplift", () -> cardLine("Inflation uplift on linked bonds", d(na.getInflationUplift()), null, UPLIFT_INFO)));
            if (na.getUpliftPaidInCash() >= Money.NOTHING) {
                card.getChildren().add(Kept.scope("uplift cash", () -> cardLine("...paid in cash at maturity (earlier months' too)", d(na.getUpliftPaidInCash()), Palette.TEXT_LABEL)));
            }
        }
        double repaid = g.hasTreasuryMonth() ? g.getTreasuryRepaid() : 0;
        card.getChildren().add(cardLine("Principal that fell due last month", d(repaid), null));
        if (r.getLastMonth() == g.getMonth() - 1 && r.getLastDue() >= Money.NOTHING) {
            card.getChildren().add(Kept.scope("rolled", () -> segmentBar(List.of(
                            seg(r.getLastNetted(), Palette.MONEY, "netted from last year's surplus " + d(r.getLastNetted())),
                            seg(r.getLastRaised(), Palette.MONEY_LIGHT, "re-borrowed as new paper " + d(r.getLastRaised()))),
                    r.getLastDue(), null, 0, 10)));
            card.getChildren().add(Kept.scope("rolled words", () -> line(String.format("%s fell due: %s paid from last year's surplus, %s.",
                    d(r.getLastDue()), d(r.getLastNetted()), r.getLastRaised() >= Money.NOTHING
                            ? d(r.getLastRaised()) + " re-borrowed (" + d(r.getLastIssued()) + " of new face)"
                            : "none re-borrowed"))));
        } else if (repaid >= Money.NOTHING) {
            card.getChildren().add(Kept.scope("repaid", () -> line(d(repaid) + " of principal fell due and was repaid; the rollover did not run on it.")));
        } else {
            card.getChildren().add(Kept.scope("none fell", () -> line("No principal fell due last month.")));
        }
        return card;
    }

    /** FOREIGN's (i): the spec's T16. */
    static final String FOREIGN_INFO = "Foreign paper is repaid in somebody else's money, and the only way the city "
            + "earns that is by selling abroad. Exports are the denominator the world actually uses: it shuts its "
            + "window when a year's service stops being covered by what the city sells (Borrow, Abroad).";

    /** FOREIGN: a year of the dollar paper's service on a bar of a year of exports, red only when the world has shut its window. */
    VBox foreignCard() {
        DebtManager ledger = ui.game.getDebtManager();
        double exports = ledger.getMonthlyExports() * 12;
        double next = ledger.nextYearService();
        boolean shut = !ledger.foreignWindowOpen();
        VBox card = card(caption("FOREIGN", FOREIGN_INFO));
        card.getChildren().add(cardLine("A year of foreign debt service", d(next), null));
        card.getChildren().add(cardLine("A year of exports, at this month's", d(exports), null));
        card.getChildren().add(segmentBar(List.of(seg(next, shut ? Palette.BAD : Palette.BUSINESS, "a year's foreign service "
                        + d(next))), Math.max(exports, next) > 0 ? Math.max(exports, next) : 1,
                List.of(new Tick(exports, Palette.TEXT_HEAD, 2, null, "a year of exports " + d(exports))), 0, 10));
        card.getChildren().add(line(exports > 0 ? pc(next / exports) + " of exports" + (shut ? " - the window abroad is shut" : "")
                : "nothing exported"));
        return card;
    }

    /* =====================================================================
       HOME AND ABROAD (0.7.32)

       Who holds the paper, and in whose money? One bar of its four
       holders (The book's "who holds it" until 0.7.32, the spec's D19), the
       dollar debt as the sum it is - dollars times the rate - and what
       stands behind it.
       ===================================================================== */

    /** WHO HOLDS IT's (i): the spec's T19 and T29. */
    static final String HOLDERS_INFO = "Domestic paper is bought at home, so its coupon is income at home and none of "
            + "it crosses the city's edge; foreign paper is bought by somebody else, is repaid in their money, and every "
            + "payment genuinely leaves. The households buy their share when an issue settles and it pays them better "
            + "than a deposit, and sell to the bank's desk when they are short. The central bank buys the bank's term "
            + "paper with money it makes, then the households' once the bank has none left, then the businesses' - "
            + "the share it aims to hold, set on the Policy tab. Businesses with idle money buy a share of an issue out of their "
            + "tills when it pays them more than the deposit and the world, are paid its coupons, and sell to the bank's "
            + "desk when the spread has gone, when they borrow or when they need the money. The world buys a share of an "
            + "issue, from abroad and outside the bank's room, while its appetite for the city's yield is not met; "
            + "its coupon and principal leave the city, and it sells to the bank's desk when its money leaves. The central bank sells "
            + "to the bank only. It replaces what it holds of a maturing piece with the same par "
            + "of the new paper, at issue, less what it holds past the share it aims to hold and what last year's surplus pays off. The "
            + "bank holds the rest. Dollar paper is held abroad.";

    /** The position's second card (UX22): the one bar of who holds the paper and, with dollar paper, the dollar debt and what is behind it. */
    VBox holdersCards() {
        DebtManager ledger = ui.game.getDebtManager();
        double away = ledger.getForeignPrincipal();
        double all = ledger.getDomesticPrincipal() + away;
        VBox cards = Kept.column(Palette.GAP);
        // Kept (KP5): each card is a scope of its own, and the alternatives are scopes apart.
        if (!(all > 0)) {
            cards.getChildren().add(Kept.scope("nothing owed", () -> card(positionCaption(Icons.PIE, "WHO HOLDS IT", null, HOLDERS_INFO, null),
                    line("The city owes nothing, at home or abroad."))));
            return cards;
        }
        cards.getChildren().add(Kept.scope("holders", () -> holdersCard(all)));
        if (away > 0) {
            cards.getChildren().add(two(Kept.scope("dollar debt", this::dollarDebtCard), Kept.scope("behind", this::behindCard)));
        } else {
            cards.getChildren().add(Kept.scope("nothing abroad", () -> card(caption("ABROAD", null), noteLine("Nothing is owed abroad.",
                    "Every piece of the city's paper is held at home, so its debt cannot be made bigger by the exchange "
                            + "rate - which is a real form of safety, and one that is easy to give up for a lower "
                            + "headline coupon.", 560))));
        }
        return cards;
    }

    /** WHO HOLDS IT: the households, the bank, the central bank, the businesses (CD2, slice 4) and the world, one bar, each with its amount and share. */
    VBox holdersCard(double all) {
        DebtManager ledger = ui.game.getDebtManager();
        double[] held = {ledger.householdPrincipal(), ledger.bankPrincipal(), ledger.centralBankPrincipal(),
                         ledger.firmPrincipal(), ledger.worldPrincipal(), ledger.getForeignPrincipal()};
        String[] who = {"households", "the bank", "the central bank", "businesses", "the world", "abroad"};
        String[] colour = {Palette.PEOPLE, Palette.MONEY, Palette.MONEY_DARK, Palette.BUSINESS_DARK, Palette.BUILDING_DARK,
                           Palette.BUSINESS};
        List<Segment> parts = new ArrayList<>();
        javafx.scene.layout.FlowPane key = keyRow();
        for (int i = 0; i < held.length; i++) {
            String share = pc1(held[i] / all);
            parts.add(new Segment(held[i], colour[i], false, null, who[i] + " " + share,
                    who[i] + " " + dFull(held[i]) + " · " + share, null));
            key.getChildren().add(keySwatch(colour[i], who[i] + " " + d(held[i]) + " · " + share));
        }
        // UX22 (mockup 3): the share abroad stands at the head, where the old page's head said it.
        return card(positionCaption(Icons.PIE, "WHO HOLDS IT", d(all) + " owed", HOLDERS_INFO, hint(pc1(ledger.getForeignPrincipal() / all) + " abroad")),
                segmentBar(parts, all, null, 0, 18), key);
    }

    /** THE DOLLAR DEBT's (i): the spec's T20, both ways. */
    static final String DOLLAR_INFO = "Owed in dollars, which do not move; worth in the city's money whatever the "
            + "exchange rate says. A weaker currency makes the same paper a bigger debt - nobody was paid a cent for it, "
            + "which is what a devaluation does to a country that borrowed in someone else's money. A stronger one "
            + "makes it smaller. It works both ways and it is not income either way.";

    /** ...and once the city owes in another of the eight (CD8): the same card, every money counted in US$. */
    static String abroadInfo() { return "Owed abroad in US$ and the other moneys the city has sold paper in, each of which "
            + "does not move in its own money; counted here in US$ at this month's rates between them, and worth in the "
            + "city's money whatever the exchange rates say. A weaker " + Money.ours() + " makes the same paper a bigger debt, and so does "
            + "the money it is owed in rising against the US$. It works both ways and it is not income either way."; }

    /** THE DOLLAR DEBT: dollars times the rate is the local figure; what the currency did to it last month as a chip. */
    VBox dollarDebtCard() {
        DebtManager ledger = ui.game.getDebtManager();
        // CD8: the card counts every money abroad in US$ at the month's crosses, so it says so once the city owes in another of the eight.
        boolean others = false;
        for (int k = 1; k < WorldMoneys.EIGHT.size(); k++) others |= ledger.hasForeignDebtIn(WorldMoneys.EIGHT.get(k));
        VBox card = card(positionCaption(Icons.GLOBE, others ? "THE DEBT ABROAD" : "THE DOLLAR DEBT", null, others ? abroadInfo() : DOLLAR_INFO, door("The currency", Palette.ACCENT,
                () -> openTrade("The currency", TradeScreen.TRADE_MONEY_PAGES[0]))));
        card.getChildren().add(figure(usd(ledger.getForeignPrincipalUsd()) + " × " + perUsd(ledger.getExchangeRate())
                + " = " + d(ledger.getForeignPrincipal()), Palette.SIZE_BODY + 2, Palette.TEXT_HEAD));
        // CD9 (CD8-R, 2026-11-08): the booked line, in the budget's own sign and words (UX11): the Government statement books
        // getDebtExchangeGain() as it is, a gain positive, so the chip shows that figure and says whether it is a gain or a loss.
        double booked = ui.game.getEconomyManager().getNationalAccounts().getDebtExchangeGain();
        if (Math.abs(booked) > .005) {
            card.getChildren().add(Kept.scope("moved", () -> chip("the currency's move booked " + signedD(booked) + " last month, a "
                    + (booked > 0 ? "gain" : "loss"), booked > 0 ? Palette.GOOD : Palette.BAD)));
        }
        return card;
    }

    /** WHAT IS BEHIND IT's (i): the spec's T21 and T22, as the model reads cover (ForeignAccounts.COMFORTABLE_COVER). */
    static final String BEHIND_INFO = "Reserves are the city's dollars. Import cover is how many months of imports "
            + "they would pay for: the currency's buffer. At " + (int) ForeignAccounts.COMFORTABLE_COVER + " months or "
            + "more the reserves absorb as much of a month's pressure on the currency as they ever can; under it, "
            + "less, and with none the defence is over. The world also prices dollar paper on the city's exports. "
            + "The Trade tab is where reserves are bought and sold.";

    /** WHAT IS BEHIND IT: the reserves, and the import cover on a year's bar with the model's comfortable line. */
    VBox behindCard() {
        DebtManager ledger = ui.game.getDebtManager();
        ForeignAccounts fx = ui.game.getForeignAccounts();
        double cover = ledger.getImportCover();
        double end = 12;
        VBox card = card(positionCaption(Icons.VAULT, "WHAT IS BEHIND IT", null, BEHIND_INFO, door("The reserves", Palette.ACCENT,
                () -> openTrade("The reserves", TradeScreen.TRADE_VAULT_PAGES[0]))));
        // UX22: the head of the page no longer says the reserves, in the panel or wide: the card does.
        card.getChildren().add(cardLine("Reserves held", d(fx.getReserves()), null));
        card.getChildren().add(cardLine("Import cover", coverMonths(cover), null));
        card.getChildren().add(segmentBar(List.of(seg(Math.min(Math.max(0, cover), end), Palette.MONEY,
                        coverMonths(cover) + " of imports")), end,
                List.of(new Tick(ForeignAccounts.COMFORTABLE_COVER, Palette.TEXT_HEAD, 2,
                        "absorbs all it can, " + (int) ForeignAccounts.COMFORTABLE_COVER + " mo", null)), 0, 10));
        return card;
    }

    /* =====================================================================
       YOUR RATE, TAKEN APART (0.7.32; the curve first since CD6, 2026-10-23)

       Why does money cost this city what it does? Since CD6 (spec-city-debt
       .md section 7, board 5; D31) the page opens on the curve, as a
       treasury reads it, and goes down to the short end:

         THE LINE       today's month, the dial and credibility.
         THE CITY'S     zero rates by maturity: today (heavy), a year ago and
         CURVE          two years ago (the curve book, DebtManager
                        .curveMonthsAgo(); left out and named "not yet
                        recorded" until the city has them), the world's for
                        dollar paper (dotted) and the dial the market expects
                        (dashed), month by month. CurveChart draws any lines
                        it is given, months to the square root as the desk's
                        curve does.
         WHAT THE       the dial, the rule at today's inflation, the dial in a
         MARKET         year, in five and where it settles; what that leans
         EXPECTS        to; and that expected inflation settles off the target
                        by as much as credibility falls short. A dial in the
                        hand drifts to the rule (YieldCurve.DRIFT_MONTHS); the
                        autopilot's follows the rule's own smoothing (ASH2,
                        YieldCurve.ruledPath()).
         THE 10-YEAR    a bar of its parts - the dial the market expects, what
         RATE           the city's debt adds, the term premium, and what the
                        central bank takes off, outlined - a line each and the
                        total, curveRate(120).
         REAL RATES     by maturity from a year out: the real rate a linked
                        bond would sell at and the inflation priced, from
                        DebtManager.fairRealCoupon() and breakevenInflation(),
                        the target across and a dot a linked line on the
                        book, at its real yield.
         THE SHORT END  YOUR RATE, BUILT UP and WHAT EACH MEASURE HAS USED,
                        as the page had them: the floor, then what the debt
                        adds against output and against a year of tax, with
                        the dial and the city's rate marked.

       Every figure is the model's through a getter; the page works out none.

       THE CURVE'S THIRTY-YEAR POINT IS THE NEW PARTS (2026-10-20, CD1): the
       dial the market expects over thirty years, what the city's debt adds,
       the term premium, less what the central bank holds - the four getters
       that add up to curveRate(360). Since CD6 the ten-year point is taken
       apart in the bar and the thirty-year one is the sentence under it.

       THE FLOOR IS NOT THE DIAL (the spec's B13, this page's T23): it is
       the dial or what the bank's money costs it, whichever is higher, on
       the part of the paper the central bank does not hold.
       ===================================================================== */

    /**
     * The position's third card (UX22): your rate as the sum it is, then the rate built up on its band. In the panel the ten-year rate taken
     * apart is docked beside it (positionPage); laid wide it stands in this column with the curve, the real rates and what each measure has
     * used. What the market expects the dial to do (expectCard) is not drawn: it is the central bank's page.
     */
    VBox yourRateCards() {
        VBox cards = Kept.column(Palette.GAP);
        // Kept (KP5): each card is a scope of its own, keyed by what it is.
        cards.getChildren().add(Kept.scope("rate", this::yourRateCard));
        if (narrow()) {
            cards.getChildren().add(Kept.scope("built up", this::builtUpCard));
            return cards;
        }
        cards.getChildren().add(wideAndNarrow(Kept.scope("curve", this::curveCard), Kept.scope("parts", () -> partsCard(false))));
        cards.getChildren().add(wideAndNarrow(Kept.scope("real", this::realCard), Kept.scope("measures", this::measuresCard)));
        cards.getChildren().add(Kept.scope("short end", () -> sectionHead("THE SHORT END", hint("the floor, and what the city's own debt adds to it"))));
        cards.getChildren().add(Kept.scope("built up", this::builtUpCard));
        return cards;
    }

    /**
     * YOUR RATE: what the city borrows at as a sum, the floor (the dial, when the floor is the dial) and what its debt adds, with the month
     * and its credibility under it, and the ten-year zero rate, the real ten-year and the inflation the market prices (the old Your rate
     * page's head).
     */
    VBox yourRateCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        double rate = g.getInterestRate(), floor = ledger.floorRate(), adds = ledger.creditSpread(), dial = ledger.getPolicyRate();
        String tone = ledger.atCeiling() ? Palette.BAD : Palette.TEXT_HEAD;
        Label sum = figure(pct2(rate), 24, tone);
        Label equals = muted("=");
        Label base = figure(pct2(floor), 15, Palette.TEXT_HEAD);
        Label baseName = muted(pct2(floor).equals(pct2(dial)) ? "the dial" : "the floor");
        Label plus = muted("+");
        Label more = figure(String.format("%.2f pts", adds * 100), 15, Palette.MONEY_LIGHT);
        HBox lead = Kept.row(8, sum, equals, base, baseName, plus, more, muted("what its debt adds"));
        lead.setAlignment(Pos.BASELINE_LEFT);
        GridPane along = equalColumns(3, TILE_GAP);
        along.add(rateFigure("10-YEAR", pct2(ledger.curveRate(120)), "the zero rate"), 0, 0);
        along.add(rateFigure("REAL 10-YEAR", pct2(ledger.fairRealCoupon(120, 0)), "a new linked bond"), 1, 0);
        along.add(rateFigure("INFLATION PRICED", pct2(ledger.breakevenInflation(120, 0)), "a year, over ten"), 2, 0);
        return card(positionCaption(Icons.PERCENT, "YOUR RATE", "what the city borrows at", floorInfo(), hint("rated " + g.getCreditRating())), lead,
                muted(String.format("%s · credibility %s", CityCalendar.format(g.getMonth()), trust(g.getCredibility()))), along);
    }

    /** One of the rate card's three figures: its name in capitals, the figure, and what it is. */
    static VBox rateFigure(String name, String value, String what) {
        VBox c = Kept.column(2, muted(name), figure(value, 15, Palette.TEXT_HEAD), muted(what));
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    /** Two cards in the page's wide and narrow columns, two thirds and one third, each as tall as the taller. */
    static GridPane wideAndNarrow(Node left, Node right) {
        GridPane two = Kept.grid();
        two.setHgap(TILE_GAP);
        javafx.scene.layout.ColumnConstraints wide = new javafx.scene.layout.ColumnConstraints();
        wide.setPercentWidth(66);
        wide.setHgrow(Priority.ALWAYS);
        javafx.scene.layout.ColumnConstraints narrow = new javafx.scene.layout.ColumnConstraints();
        narrow.setPercentWidth(34);
        narrow.setHgrow(Priority.ALWAYS);
        Kept.columns(two).addAll(wide, narrow);
        two.setMaxWidth(Double.MAX_VALUE);
        if (left instanceof Region r) GridPane.setFillHeight(r, true);
        if (right instanceof Region r) GridPane.setFillHeight(r, true);
        two.add(left, 0, 0);
        two.add(right, 1, 0);
        return two;
    }

    /** The floor's (i): the spec's T23, rewritten (B13), and the central bank's share (0.7.15). */
    String floorInfo() {
        DebtManager ledger = ui.game.getDebtManager();
        String s = String.format("The floor is the dial or what the bank's money costs it, whichever is higher - now "
                        + "%s against the dial's %s. Nobody lends for less than money earns sitting still, and the "
                        + "bank that buys the city's paper lends what its own money costs it, plus its margin.",
                pct2(ledger.floorRate()), pct2(ledger.getPolicyRate()));
        double held = ledger.centralBankShareOfPaper();
        if (held > 0) {
            s += String.format("\n\nThe central bank holds %.0f%% of the city's paper, and that share is priced at the "
                            + "dial, %s. Only the rest is priced at the bank's floor, %s - so the floor is %s. The more "
                            + "the central bank holds, the less the bank's own state can raise what the city pays.",
                    held * 100, pct2(ledger.getPolicyRate()), pct2(ledger.bankFloorRate()), pct2(ledger.floorRate()));
        }
        return s;
    }

    /** YOUR RATE, BUILT UP: the floor and the two measures on the band from nothing to the ceiling, the dial and the city's rate marked, then each part with what moves it. */
    VBox builtUpCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        double floor = ledger.baseComponent(), gdp = ledger.gdpSpread(), rev = ledger.revenueSpread();
        double rate = g.getInterestRate(), ceiling = ledger.ceilingRate(), dial = ledger.getPolicyRate();
        // Two names under the bar that would touch become one, under the city's mark.
        boolean near = Math.abs(rate - dial) < ceiling * .08;
        VBox card = card(caption("YOUR RATE, BUILT UP", floorInfo(), hint("from nothing to what a hopeless city pays, "
                + pct2(ceiling))));
        card.getChildren().add(segmentBar(List.of(
                        new Segment(floor, Palette.MONEY_DARK, false, null, "floor", "the floor " + pct2(floor), null),
                        new Segment(gdp, Palette.MONEY, false, null, null, "debt against a year of output " + pts(gdp), null),
                        new Segment(rev, Palette.MONEY_LIGHT, false, null, null, "debt against a year of tax " + pts(rev), null)),
                ceiling, List.of(new Tick(dial, Palette.TEXT_MUTED, 2, near ? null : "the dial " + pct2(dial),
                                "the policy rate " + pct2(dial)),
                        new Tick(rate, Palette.TEXT_HEAD, 3, near ? "you " + pct2(rate) + " · the dial " + pct2(dial)
                                : "you " + pct2(rate), "the city's rate")), 0, 18));
        if (narrow()) {
            // The panel reads it as the sum it is, a line a part (UX11): the three cells' words and doors are the wide sheet's.
            card.getChildren().add(partLine(Palette.MONEY_DARK, false, "The floor: the policy rate, or what the bank's money costs it, whichever is higher", pct2(floor)));
            card.getChildren().add(partLine(Palette.MONEY, false, "Debt against a year of output", pts(gdp)));
            card.getChildren().add(partLine(Palette.MONEY_LIGHT, false, "Debt against a year of tax", pts(rev)));
            HBox total = cardLine("What the market quotes, the short end", pct2(rate), ledger.atCeiling() ? Palette.BAD : Palette.TEXT_HEAD);
            total.setStyle("-fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0; -fx-padding: 6 0 0 0;");
            card.getChildren().add(total);
            return card;
        }
        GridPane cells = equalColumns(3, TILE_GAP);
        cells.add(rateCell("THE FLOOR", pct2(floor), "the dial, or what the bank's money costs it, whichever is higher",
                door("Policy rate", Palette.ACCENT, () -> openPolicy("Money", "The policy rate")), Palette.MONEY_DARK), 0, 0);
        cells.add(rateCell("DEBT AGAINST A YEAR OF OUTPUT", pts(gdp), gdp <= 0 ? "nothing owed" : "grow, or owe less",
                door("Output", Palette.ACCENT, () -> ui.governmentScreen.open("Output", null)), Palette.MONEY), 1, 0);
        cells.add(rateCell("DEBT AGAINST A YEAR OF TAX", pts(rev), rev <= 0 ? "nothing owed" : "tax more, or owe less",
                door("Taxes", Palette.ACCENT, () -> openPolicy("Taxes", PolicyScreen.POLICY_HOME)), Palette.MONEY_LIGHT), 2, 0);
        card.getChildren().add(cells);
        card.getChildren().add(cardLine("What the market quotes, the short end", pct2(rate),
                ledger.atCeiling() ? Palette.BAD : Palette.TEXT_HEAD));
        return card;
    }

    /** One part of the rate: its swatch and name, its figure, what moves it, and its door. */
    static VBox rateCell(String name, String value, String moves, Node door, String colour) {
        HBox head = Kept.row(6, keySwatch(colour, ""), words(name, Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(4, head, figure(value, Palette.SIZE_LEAD, Palette.TEXT_HEAD),
                words(moves, Palette.SIZE_LABEL, Palette.TEXT_MUTED), door);
        c.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6;");
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    /** THE CITY'S CURVE's (i): the spec's T24, and what each line on the chart is (CD6, board 5). */
    static final String CURVE_INFO = "Each point is what the city pays to borrow for that term: the zero rate. The short end "
            + "is the floor - the dial, or what the bank's money costs it, whichever is higher - plus what the city's own "
            + "debt adds. Further out, each month is priced at where the market expects the dial to be then: the rule's "
            + "rate at the inflation it expects, the autopilot's dial closing half its gap to it every " + DebtManager.RULE_HALF_LIFE
            + " months as the rule does, a dial held by hand drifting there over about " + YieldCurve.DRIFT_MONTHS
            + " months - plus the debt's spread. Longer money adds a term premium on top, less whatever "
            + "the central bank's holdings of term paper take off it. Today's curve is the heavy line; a year ago and "
            + "two years ago are the same curve as it stood then, kept each month, and are left off until the city has "
            + "that much history. The world's is what dollar paper pays. The dashed line is the dial the market expects, "
            + "month by month. A hike the market expects to undo inverts the curve. Months run to the square root, so the "
            + "short end has room.";

    /** THE CITY'S CURVE: today's zero rates by maturity, a year ago and two years ago, the world's for dollar paper and the dial the market expects, with each line named under it. */
    VBox curveCard() {
        DebtManager ledger = ui.game.getDebtManager();
        int[] tenors = DebtManager.CURVE_TENORS;
        // One curve, read at every tenor and every month of the path.
        YieldCurve curve = ledger.curve();
        double[] now = new double[tenors.length];
        for (int i = 0; i < tenors.length; i++) now[i] = curve.zero(tenors[i]);
        double[] yearAgo = ledger.curveMonthsAgo(12), twoAgo = ledger.curveMonthsAgo(24), world = null;
        if (ledger.foreignWindowOpen()) {
            world = new double[tenors.length];
            for (int i = 0; i < tenors.length; i++) world[i] = ledger.foreignCurveRate(tenors[i]);
        }
        int[] months = new int[YieldCurve.HORIZON + 1];
        double[] dial = new double[months.length];
        for (int m = 0; m < months.length; m++) {
            months[m] = m;
            dial[m] = curve.path(m);
        }
        final double[] solid = {};
        final double[] dashed = {6, 4}, dotted = {2, 3};
        // The lines underneath first; today's last, over them.
        List<CurveChart.Series> lines = new ArrayList<>();
        if (twoAgo != null) lines.add(new CurveChart.Series("two years ago", tenors, twoAgo, Palette.TEXT_SPENT, 1.6, solid, null, false));
        if (yearAgo != null) lines.add(new CurveChart.Series("a year ago", tenors, yearAgo, Palette.MONEY_DARK, 1.8, solid, null, false));
        if (world != null) lines.add(new CurveChart.Series("the world's, for dollar paper", tenors, world, Palette.ORE, 1.5, dotted, null, false));
        lines.add(new CurveChart.Series("the dial the market expects", months, dial, Palette.WARN, 1.6, dashed, null, false));
        lines.add(new CurveChart.Series("today", tenors, now, Palette.MONEY, 2.6, solid, "today", true));

        // Kept (KP5): an entry that comes and goes is a scope of its own, keyed by what it says.
        List<Node> key = new ArrayList<>();
        key.add(lineKey(Palette.MONEY, 2.6, solid, "today"));
        if (yearAgo != null) key.add(Kept.scope("a year ago", () -> lineKey(Palette.MONEY_DARK, 1.8, solid, "a year ago")));
        if (twoAgo != null) key.add(Kept.scope("two years ago", () -> lineKey(Palette.TEXT_SPENT, 1.6, solid, "two years ago")));
        if (yearAgo == null && twoAgo == null) key.add(Kept.scope("not yet", () -> captionWords("a year ago and two years ago: not yet recorded")));
        else if (yearAgo == null) key.add(Kept.scope("not yet", () -> captionWords("a year ago: not yet recorded")));
        else if (twoAgo == null) key.add(Kept.scope("not yet", () -> captionWords("two years ago: not yet recorded")));
        key.add(lineKey(Palette.WARN, 1.6, dashed, "the dial the market expects"));
        if (world != null) key.add(Kept.scope("the world's", () -> lineKey(Palette.ORE, 1.5, dotted, "the world's, for dollar paper")));
        // ...and the chart is the one the last draw made, told its lines.
        boolean small = narrow();
        CurveChart chart = Kept.of(CurveChart.class, () -> new CurveChart(small ? 210 : 250));
        chart.set(tenors, lines, List.of());
        return card(caption("THE CITY'S CURVE", CURVE_INFO), muted("zero rates by maturity · and the dial the market expects"),
                chart, keyRow(key.toArray(new Node[0])));
    }

    /** A caption-sized muted line of words that does not wrap: an entry of a key. */
    static Label captionWords(String text) {
        Label l = Kept.label(text);
        l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        return l;
    }

    /** A key's entry for a line: a short stroke in the line's colour, width and dash, and its name. */
    static HBox lineKey(String colour, double width, double[] dash, String name) {
        // Kept (KP5): the stroke is the one the last draw made, its ends and its dashes set, not added to.
        javafx.scene.shape.Line sample = Kept.of(javafx.scene.shape.Line.class, javafx.scene.shape.Line::new);
        sample.setStartX(0);
        sample.setStartY(5);
        sample.setEndX(22);
        sample.setEndY(5);
        sample.setStroke(javafx.scene.paint.Color.web(colour));
        sample.setStrokeWidth(width);
        sample.getStrokeDashArray().setAll(java.util.Arrays.stream(dash).boxed().toList());
        javafx.scene.layout.Pane holder = Kept.plain(sample);
        holder.setMinSize(22, 10);
        Pieces.prefSize(holder, 22, 10);
        holder.setMaxSize(22, 10);
        HBox row = Kept.row(5, holder, captionWords(name));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A key's entry for a dot off the lines: a dot in the colour, as the chart draws it, and its name. */
    static HBox dotKey(String colour, String name) {
        javafx.scene.shape.Circle dot = Kept.of(javafx.scene.shape.Circle.class, javafx.scene.shape.Circle::new);
        dot.setCenterX(5);
        dot.setCenterY(5);
        dot.setRadius(4.5);
        dot.setFill(javafx.scene.paint.Color.web(colour));
        dot.setStroke(javafx.scene.paint.Color.web(Palette.RAISED));
        dot.setStrokeWidth(1.5);
        javafx.scene.layout.Pane holder = Kept.plain(dot);
        holder.setMinSize(10, 10);
        Pieces.prefSize(holder, 10, 10);
        holder.setMaxSize(10, 10);
        HBox row = Kept.row(5, holder, captionWords(name));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Lines on the curve's chart (CD6, board 5), months across to the square root as the desk's curve draws them, so the
     * two curve pictures are one family: any number of series, each at its own months with its own colour, width and
     * dash, a dot or two off the lines, and a name at the end of the line that has one. It draws itself again at the
     * width it is given (Drawn). Every figure is the model's.
     */
    static final class CurveChart extends Drawn {
        /**
         * One line: its name (a tooltip's), the months each value is at, the values, its colour, its width, its dash
         * (empty: solid), its name at its end (null: none), and whether each of its points is marked with a dot.
         */
        record Series(String name, int[] months, double[] values, String colour, double width, double[] dash, String end, boolean dots) { }

        /** A mark off the lines: months, value, colour and what its tooltip says. */
        record Dot(double months, double value, String colour, String tip) { }

        static final double LEFT = 46, RIGHT = 14, TOP = 18, FOOT = 26;

        private int[] axis = {0};
        private List<Series> series = List.of();
        private List<Dot> dots = List.of();
        private final double height;

        /** A chart `height` px tall, with its lines to come from set() (Kept, KP5: a kept chart is told each month's lines and draws again only where they moved). */
        CurveChart(double height) {
            super(300, 560, height);
            this.height = height;
        }

        /** The chart of these lines on an axis that ends at the last of `axis`' tenors: drawn again only when a figure of them moved. */
        void set(int[] axis, List<Series> series, List<Dot> dots) {
            // A series holds arrays, which a record compares by identity: each is told as the nested arrays it is.
            Object[] lines = new Object[series.size()];
            for (int i = 0; i < lines.length; i++) {
                Series s = series.get(i);
                lines[i] = new Object[] {s.name(), s.months(), s.values(), s.colour(), s.width(), s.dash(), s.end(), s.dots()};
            }
            if (!moved(axis, lines, dots)) return;
            this.axis = axis;
            this.series = series;
            this.dots = dots;
            drawAgain();
        }

        @Override void draw(double w) {
            final double plotL = LEFT, plotR = Math.max(LEFT + 100, w - RIGHT), plotT = TOP, plotB = height - FOOT;
            final double maxMonths = axis[axis.length - 1];
            double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
            for (Series s : series) for (double v : s.values()) { lo = Math.min(lo, v); hi = Math.max(hi, v); }
            for (Dot dot : dots) { lo = Math.min(lo, dot.value()); hi = Math.max(hi, dot.value()); }
            if (lo > hi) { lo = 0; hi = .01; }
            double step = niceStep(hi - lo, 5, .0025, .005, .01, .02, .05);
            lo = Math.floor(lo / step + 1e-9) * step;
            hi = Math.ceil(hi / step - 1e-9) * step;
            if (hi - lo < step) hi = lo + step;
            final double bottom = lo, span = hi - lo;
            java.util.function.DoubleUnaryOperator y = v -> plotB - (v - bottom) / span * (plotB - plotT);
            java.util.function.DoubleUnaryOperator x = m -> plotL + Math.sqrt(Math.max(0, m) / maxMonths) * (plotR - plotL);

            for (double v = lo; v <= hi + 1e-9; v += step) {
                stroke(plotL, y.applyAsDouble(v), plotR, y.applyAsDouble(v), Palette.EDGE, 1);
                put(String.format(step < .005 ? "%.2f%%" : "%.1f%%", v * 100).replace('-', '−'), 0, y.applyAsDouble(v) - 7,
                        LEFT - 6, Pos.CENTER_RIGHT, figureIn(Palette.TEXT_MUTED));
            }
            stroke(plotL, plotB, plotR, plotB, Palette.TEXT_SPENT, 1);
            tenorAxis(axis, x, plotB);

            for (Series s : series) {
                javafx.scene.shape.Polyline line = new javafx.scene.shape.Polyline();
                javafx.scene.paint.Color colour = javafx.scene.paint.Color.web(s.colour());
                line.setStroke(colour);
                line.setStrokeWidth(s.width());
                line.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
                for (double d : s.dash()) line.getStrokeDashArray().add(d);
                for (int i = 0; i < s.values().length; i++) line.getPoints().addAll(x.applyAsDouble(s.months()[i]), y.applyAsDouble(s.values()[i]));
                getChildren().add(line);
                // A line of a few points has a tooltip at each: a dot when it asks for one, else a bare target.
                if (s.values().length <= 12) {
                    for (int i = 0; i < s.values().length; i++) {
                        javafx.scene.shape.Circle mark = new javafx.scene.shape.Circle(x.applyAsDouble(s.months()[i]), y.applyAsDouble(s.values()[i]),
                                s.dots() ? 3.2 : 5, s.dots() ? colour : javafx.scene.paint.Color.TRANSPARENT);
                        Tooltip.install(mark, tip(s.name() + " · " + tenorName(s.months()[i]) + ": " + pct2(s.values()[i])));
                        getChildren().add(mark);
                    }
                }
            }
            for (Dot dot : dots) {
                javafx.scene.shape.Circle c = new javafx.scene.shape.Circle(x.applyAsDouble(dot.months()), y.applyAsDouble(dot.value()), 4.5,
                        javafx.scene.paint.Color.web(dot.colour()));
                c.setStroke(javafx.scene.paint.Color.web(Palette.RAISED));
                c.setStrokeWidth(1.5);
                Tooltip.install(c, tip(dot.tip()));
                getChildren().add(c);
            }
            for (Series s : series) {
                if (s.end() == null) continue;
                int last = s.values().length - 1;
                put(s.end(), x.applyAsDouble(s.months()[last]) - 64, y.applyAsDouble(s.values()[last]) - 18, 60, Pos.CENTER_RIGHT,
                        Palette.words(Palette.SIZE_CAPTION, s.colour()));
            }
        }
    }

    /** WHAT THE MARKET EXPECTS THE DIAL TO DO's (i): the path the curve is built on (CD6, board 5, note A). */
    static final String EXPECT_INFO = "The dial the market expects, month by month, is the path the whole curve is built on. "
            + "It starts at the dial. On autopilot the market knows the rule and prices it: the rate closes half its gap "
            + "to the rule every " + DebtManager.RULE_HALF_LIFE + " months, as the rule moves it. A dial held by hand is "
            + "expected to come back to the rule over about " + YieldCurve.DRIFT_MONTHS + " months. The rule it closes on follows the inflation the city expects, which "
            + "is not today's: it settles between what the city has lived through and the target, by how far people "
            + "believe the bank. Credibility shows at the long end of the curve for that reason. Under a peg the dial is "
            + "tied to the US's rate plus the spread and the market expects it to stay tied: the rule it closes on is then "
            + "the dial itself, so the path is flat at the dial.";

    /** The gap under which two rates are the same to the eye in the page's sentences: a twentieth of a point. */
    static final double LEAN = .0005;

    /** WHAT THE MARKET EXPECTS THE DIAL TO DO: the dial, the rule, and where the market expects the dial in a year, in five and at last, and what that says. */
    VBox expectCard() {
        DebtManager ledger = ui.game.getDebtManager();
        // The board's raised card: a step lighter than the others.
        VBox card = cardOn(cardStyle(Palette.PINNED, Palette.EDGE), caption("WHAT THE MARKET EXPECTS THE DIAL TO DO", EXPECT_INFO),
                cardLine("The dial today", pct2(ledger.getPolicyRate()), null),
                cardLine(ledger.isTied() ? "Tied: the US's rate and the spread" : "The rule, at today's inflation", pct2(ledger.ruleNow()), null),
                cardLine("Expected in a year", pct2(ledger.expectedDialIn(12)), null),
                cardLine("Expected in five years", pct2(ledger.expectedDialIn(60)), null),
                cardLine("Where it settles", pct2(ledger.settledDial()), null),
                flag(expectWords(ledger, ui.game.getCredibility()), Palette.RAISED),
                muted(ledger.isTied()
                        ? "Under the peg the market prices the dial staying tied, whoever holds it, and not coming back to the inflation rule."
                        : ledger.ruleHoldsTheDial()
                        ? "On autopilot the market prices the rule's own path: the rate closes half its gap to the rule every "
                        + DebtManager.RULE_HALF_LIFE + " months, in quarter points."
                        : "By hand, a dial held off the rule is expected to come back to it over about "
                        + YieldCurve.DRIFT_MONTHS + " months."));
        return card;
    }

    /**
     * The board's flag in the game's words: which way the rule and the path lean, and that the inflation the city expects
     * settles off the target by as much as credibility falls short. Built from the model's figures; nothing is worked out.
     */
    static String expectWords(DebtManager l, double credibility) {
        double dial = l.getPolicyRate();
        // Tied to the US's rate (XR5, a peg): the market expects the dial to stay tied, so the curve is priced on that path and not on the inflation rule.
        if (l.isTied()) {
            String tie = "The dial is tied to the US's rate plus the spread, " + pct2(dial) + " today, and the market expects it to stay "
                    + "tied, so the curve is priced on that path and not on the inflation rule.";
            return l.isStruck() ? tie + " " + beliefWords(l, credibility) : tie;
        }
        if (!l.isStruck()) return "Nothing has been struck yet, so the market expects the dial where it is, " + pct2(dial) + ".";
        double rule = l.ruleNow(), year = l.expectedDialIn(12), settled = l.settledDial();
        double inflation = l.getStruckInflation();
        String rules = Math.abs(rule - dial) < LEAN
                ? String.format("The dial is on the rule: it would set %s at today's inflation of %s", pct2(rule), pct2(inflation))
                : String.format("The rule would set %s at today's inflation of %s, %s the dial's %s", pct2(rule), pct2(inflation),
                        rule > dial ? "above" : "below", pct2(dial));
        // The first year's move, then what comes after it.
        double near = year - dial, far = settled - year;
        String move = (near > LEAN ? "hikes" : near < -LEAN ? "cuts" : "no change") + " over the year"
                + (far > LEAN ? (near > LEAN ? " and more hikes after" : ", then hikes")
                : far < -LEAN ? (near < -LEAN ? " and more cuts after" : ", then cuts")
                : (Math.abs(near) > LEAN ? ", then it holds" : ""));
        // The rule follows the inflation the city expects: when that is not today's, the rule's own move is part of the path.
        String why = Math.abs(settled - rule) > LEAN ? ", as the rule follows the inflation it expects" : "";
        return rules + ". The market expects " + move + why + ". " + beliefWords(l, credibility);
    }

    /** The belief sentence: where the city expects inflation to settle, and why it is off the target when it is (pure of drawing; the model's figures). */
    static String beliefWords(DebtManager l, double credibility) {
        double expected = l.getStruckExpected(), target = l.getInflationTarget();
        return Math.abs(expected - target) < LEAN
                ? String.format("It expects inflation to settle at %s, the target.", pct2(expected))
                : String.format("It expects inflation to settle at %s, not the %s target: at %s credibility the rest is what "
                        + "the city has lived through.", pct2(expected), pct2(target), trust(credibility));
    }

    /** A note on a card: words on a ground a step off the card's, with an edge. */
    static VBox flag(String text, String ground) {
        VBox box = Kept.column(0, words(text, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        box.setStyle("-fx-padding: 8 10 8 10;" + Palette.block(ground, Palette.EDGE));
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    /** THE 10-YEAR RATE's (i): what the bar is made of. */
    static final String PARTS_INFO = "The ten-year zero rate is the sum of its parts, to rounding: the dial the market expects, "
            + "averaged over the ten years; what the city's own debt adds, which is the same for every term; and the term "
            + "premium for tying money up that long, less whatever the central bank's holdings of term paper take off it. "
            + "The bar is drawn to the parts, and the outlined stretch at its end is what the central bank takes off.";

    /**
     * THE 10-YEAR RATE, TAKEN APART: a bar of its parts and a line each, with the thirty-year point's sentence under it and the ten-year zero
     * rate, the total, at the card's head (UX22, mockup 3). The same card docked beside the panel (`docked`) and in the wide page's own column.
     */
    VBox partsCard(boolean docked) {
        DebtManager ledger = ui.game.getDebtManager();
        final int term = 120;
        double path = ledger.expectedDialOver(term), credit = ledger.creditSpread();
        double premium = DebtManager.termPremium(term), taken = ledger.compression(term);
        List<Segment> parts = new ArrayList<>();
        parts.add(seg(Math.max(0, path), Palette.WARN, "the dial the market expects over ten years " + pct2(path)));
        parts.add(seg(Math.max(0, credit), Palette.BUSINESS, "what the city's debt adds " + pts(credit)));
        parts.add(seg(Math.max(0, premium - taken), Palette.MONEY, "the term premium " + pts(premium)));
        // What the central bank takes off is outlined: it is in the premium, and not in the rate.
        if (taken > 0) parts.add(ghost(taken, Palette.MONEY, null, "taken off by the central bank's holdings " + pts(-taken)));
        // The total is the card's head, as the mockup has it: the ten-year zero rate beside the (i) that says what the bar is made of.
        HBox total = Kept.row(6, infoButton(PARTS_INFO, true), figure(pct2(ledger.curveRate(term)), 15, Palette.TEXT_HEAD));
        total.setAlignment(Pos.CENTER_RIGHT);
        double expected30 = ledger.expectedDialOver(360), comp30 = ledger.compression(360);
        return PanelPieces.dockCard(Icons.LAYERS, Palette.ACCENT, "THE 10-YEAR RATE, TAKEN APART", total, docked, segmentBar(parts, 0, null, 0, 22),
                partLine(Palette.WARN, false, "The dial the market expects, averaged over ten years", pct2(path)),
                partLine(Palette.BUSINESS, false, "What the city's debt adds", pts(credit)),
                partLine(Palette.MONEY, false, "The term premium", pts(premium)),
                partLine(Palette.MONEY, true, taken > 0 ? "Taken off by the central bank's holdings"
                        : "Taken off by the central bank's holdings · it holds none of the term paper",
                        taken > 0 ? pts(-taken) : "none"),
                muted(String.format("Thirty-year money costs %s: the dial the market expects over thirty years, %s; what the "
                                + "city's debt adds, %s; the term premium, %s; and %s.",
                        pct2(ledger.curveRate(360)), pct2(expected30), pts(credit), pts(DebtManager.termPremium(360)),
                        comp30 > 0 ? String.format("%.2f pts off for what the central bank holds", comp30 * 100) : "nothing off")));
    }

    /** One part of the rate: its swatch (outlined when it is what is taken off), its words and its figure. */
    static HBox partLine(String colour, boolean ghost, String label, String value) {
        HBox row = cardLine(label, value, null);
        row.getChildren().add(0, swatch(colour, "", ghost));
        return row;
    }

    /** REAL RATES's (i): what the two lines are and what the dots are. */
    static final String REAL_INFO = "A linked bond pays a real coupon on a principal that grows with the price index, so what "
            + "it sells at is a real rate: the coupon that prices a new one at par, given the index the market expects. The "
            + "nominal curve prices the same term with the inflation in it, and the gap between the two is the inflation "
            + "the market prices in (the breakeven). The dashed line is the inflation target. Each linked line on the book "
            + "is a dot at the months it has left and the real yield the market prices it at now. Months run to the square root.";

    /** REAL RATES, AND THE INFLATION THE MARKET PRICES: by maturity from a year out, the real rate a linked bond would sell at and the inflation priced, the target across, a dot a linked line on the book. */
    VBox realCard() {
        DebtManager ledger = ui.game.getDebtManager();
        int from = 0;
        while (DebtManager.CURVE_TENORS[from] < 12) from++;
        int[] tenors = java.util.Arrays.copyOfRange(DebtManager.CURVE_TENORS, from, DebtManager.CURVE_TENORS.length);
        double[] real = new double[tenors.length], priced = new double[tenors.length];
        for (int i = 0; i < tenors.length; i++) {
            real[i] = ledger.fairRealCoupon(tenors[i], 0);
            priced[i] = ledger.breakevenInflation(tenors[i], 0);
        }
        double target = ledger.getInflationTarget();
        final double[] solid = {}, dashed = {4, 3};
        List<CurveChart.Series> lines = new ArrayList<>();
        lines.add(new CurveChart.Series("the target", new int[] {tenors[0], tenors[tenors.length - 1]}, new double[] {target, target},
                Palette.TEXT_MUTED, 1, dashed, null, false));
        lines.add(new CurveChart.Series("the inflation priced", tenors, priced, Palette.PEOPLE, 2, solid, null, true));
        lines.add(new CurveChart.Series("the real rate", tenors, real, Palette.MONEY_LIGHT, 2, solid, null, true));
        List<CurveChart.Dot> dots = new ArrayList<>();
        for (Debt debt : ledger.getDebt()) {
            if (!(debt instanceof InflationLinkedBond linked) || debt.isForeign() || debt.getRemainingMonths() <= 0) continue;
            double realYield = ledger.realYieldOf(linked);
            dots.add(new CurveChart.Dot(debt.getRemainingMonths(), realYield, Palette.MONEY_LIGHT,
                    pieceName(debt) + " · real yield " + pct2(realYield) + " · " + debt.getRemainingMonths() + " months left"));
        }
        List<Node> key = new ArrayList<>();
        key.add(lineKey(Palette.MONEY_LIGHT, 2, solid, "the real rate a linked bond would sell at"));
        key.add(lineKey(Palette.PEOPLE, 2, solid, "the inflation priced"));
        key.add(lineKey(Palette.TEXT_MUTED, 1, dashed, "the " + pct2(target) + " target"));
        if (!dots.isEmpty()) key.add(Kept.scope("dot", () -> dotKey(Palette.MONEY_LIGHT, "a linked line on the book, at its real yield")));
        double real10 = ledger.fairRealCoupon(120, 0), priced10 = ledger.breakevenInflation(120, 0), nominal10 = ledger.parYield(120, 0);
        String words = String.format("A new ten-year linked bond would sell at a real %s, plus the inflation the city actually has. "
                        + "A nominal ten-year would sell at %s, which prices about %s a year of inflation.",
                pct2(real10), pct2(nominal10), pct2(priced10));
        if (priced10 > target + LEAN) {
            words += String.format(" A city that holds inflation at its %s target pays less on the linked line than the "
                    + "nominal line prices in.", pct2(target));
        }
        CurveChart chart = Kept.of(CurveChart.class, () -> new CurveChart(210));
        chart.set(tenors, lines, dots);
        return card(caption("REAL RATES, AND THE INFLATION THE MARKET PRICES", REAL_INFO), muted("from the linked bonds"),
                chart, keyRow(key.toArray(new Node[0])),
                flag(words, Palette.PINNED));
    }

    /** WHAT EACH MEASURE HAS USED's (i): the spec's T25. */
    static String measuresInfo() {
        return String.format("Each measure adds up to %.0f points and then stops, so being sound on one and hopeless "
                        + "on the other is priced as exactly half the worst case. Both run out at %.0f years of whatever "
                        + "they measure against: output, and a year of tax.",
                DebtManager.maxSpreadPerMeasure() * 100, DebtManager.fullStressMultiple());
    }

    /** WHAT EACH MEASURE HAS USED: how much of its worst case each of the two measures has used, and a default's scar abroad. */
    VBox measuresCard() {
        DebtManager ledger = ui.game.getDebtManager();
        VBox card = card(caption("WHAT EACH MEASURE HAS USED", measuresInfo()));
        card.getChildren().add(stressRow("Debt against output", ledger.gdpStress()));
        card.getChildren().add(stressRow("Debt against revenue", ledger.revenueStress()));
        if (ledger.getDefaultScar() > 0) {
            card.getChildren().add(Kept.scope("default", () -> infoLine(String.format("A default abroad: +%.1f points on what the world charges",
                            ledger.getDefaultScar() * 100),
                    String.format("%.1f points on the city's premium abroad, %d months after it happened. It fades over "
                                    + "about five years; the city's own paper at home does not carry it.",
                            ledger.getDefaultScar() * 100, Math.max(0, ledger.getMonthsSinceForeignDefault())),
                    true, Palette.SIZE_LABEL + 1, Palette.BAD, 380)));
        }
        return card;
    }

    /** One measure: its name, a bar of how much of its worst case it has used, and the share. */
    static VBox stressRow(String label, double stress) {
        double used = Math.max(0, Math.min(1, stress));
        Region bar = segmentBar(List.of(seg(used, Palette.MONEY, label + ": " + pc(used) + " of its worst case")), 1,
                null, 0, 8);
        HBox head = Kept.row(Palette.GAP, words(label, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        head.getChildren().addAll(gap, figure(pc(used), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
        return Kept.column(3, head, bar);
    }

    /* =====================================================================
       THE BOOK (0.7.32; a desk since CD6, 2026-10-23)

       What is each line, and what would it cost to retire? One page since
       0.7.32 (Every piece and Buy back until then). It was a card a piece,
       and since CD6 (spec-city-debt.md section 7, board 1; D31) it is a bond
       desk, as a treasury reads its lines:

         THE SIX        what is owed at face, what the books carry it at,
         FIGURES        what it is worth on today's curve, what closing
                        the whole book now would book (carried less worth,
                        in D$ and per cent, green or red), the coupon a
                        month in cash, and what a point on the curve moves.
         ON THE CURVE   today's zero curve and a dot a line at (months left,
                        yield); a floater and a linker are off it.
         IN BARS        face, carried and worth on one scale, each by kind.
         EVERY LINE     a row a line by when it falls due: what closing
                        it would book (green or red, beside its own Close
                        it now), its face, coupon, the yield it was sold
                        at and today's, price, worth, carried, duration
                        and holders. A click opens the line's page (A
                        LINE'S PAGE, below); the ladder's columns and NEXT
                        DUE scroll to the row.

       A LINE IS VALUED AT WHAT A BUYBACK PAYS: DebtManager.marketValue(),
       the city's curve for its own paper and the world's for a dollar
       piece. The Buy back page valued a dollar piece at the city's short
       rate while Game.repurchaseDebt() charged the world's curve, and
       painted a price under par green under a sentence saying it was "not
       the bargain it looks like" (the spec's B6): the price is plain now.

       WHAT CLOSING WOULD BOOK IS GREEN OR RED (Jerus, 2026-10-23: "show
       green or red, and a % value and dollar value, cause right now it hard
       to determine, like make it juicy to buyback"). That reverses the 0.7.32
       spec's B6 for this one figure and no other: a line's carrying value
       less its worth, in D$ and as a share of the carrying value, bold, green
       for a gain and red for a loss (Palette.GOOD, Palette.BAD; the body's
       ink for a figure that rounds to no money). It is on every row of the
       desk, beside the row's own Close it now, on the book's total (the
       strip's sixth figure, the bars' line and the desk's foot) and on a
       line's page, where the reverse auction's own gain is beside it: the
       auction pays holders who ask more than fair (households and the
       businesses, CD4), so what it books can be less than the fair figure.
       The price, the yield, "vs face" and every other figure stay plain.

       Every figure is the model's (BookDesk, struck ONCE by Game.bookDesk()
       for the page); the screen works out none. Since CD4 worth today is
       the floor of what closing costs, not the cost: a buyback is a reverse
       auction that pays each holder what its own rule asks, never under
       fair (Game.fairValueOf()); a line's page reads the whole line's quote
       (Game.quoteBuyback()) for the gain, and opens Close it now (below).
       ===================================================================== */

    /** The book's (i): the spec's T32 and T34. */
    String bookInfo() {
        DebtManager ledger = ui.game.getDebtManager();
        return String.format("Every piece is priced at what it is worth today: the present value of everything it still "
                        + "owes, discounted at the curve's rate for the months it has left - %s for a bill, %s for "
                        + "thirty-year money - and a dollar piece at the world's curve. Above par means getting out costs "
                        + "a premium. Below par means your own paper has become cheap to retire - which happens when your "
                        + "credit has got worse, so it is not the bargain it looks like.\n\n%s of face for %s of cash. "
                        + "Retiring paper lowers the city's rate, which raises what the rest of it is worth - so these "
                        + "prices are quoted off the market as it stands, not as it will stand after the first trade.",
                pct2(ledger.getRate()), pct2(ledger.curveRate(360)), d(ledger.getAllPrincipal()),
                d(ledger.getTotalMarketValue()));
    }

    /** A bill's (i): the spec's T28. */
    static final String NOTE_INFO = "No coupon. The lender's return was the discount, taken out of the proceeds at "
            + "issue. The city books it as interest, a little every month, so the bill is carried under its face and "
            + "climbs to it by the day it falls due. No cash leaves until then, and the whole face falls due at once.";

    /* ----- the books (CD3) ----- */

    /** The "carried · effective" line on a line's page: its (i). */
    static final String CARRIED_INFO = "What the books hold the piece at, and the rate they charge it at. It starts "
            + "at what the sale raised, so a piece sold under its face is carried under it. Each month the interest "
            + "is that figure at the effective rate; what the coupon does not pay of it is added to what is carried, "
            + "so the figure climbs to the face by the day it falls due. Paper sold over its face runs down to it "
            + "instead. The effective rate is the yield the sale made of the piece's payments, not its coupon.";

    /** The same line on an inflation-linked bond's card (CD6): its rate is a real rate. */
    static final String LINKED_BOOKS_INFO = "What the books hold the piece at, and the rate they charge it at. The books "
            + "follow the bond's schedule at today's index held flat: the real coupon on the principal as the index has "
            + "moved it, and at the end the face, or the indexed principal when that is more. So the effective rate is "
            + "a real rate, the yield over the index, and not a nominal one. What the index adds to what the city will "
            + "owe is booked beside it, as the inflation uplift, and is not in this rate.";

    /** A price against face, in words (the spec's T33, D16). */
    static final String PREMIUM_INFO = "Buying a piece back pays its holders what it is worth today. Under its face, "
            + "the city clears more debt than it pays - because its credit has got worse since the piece was sold, or "
            + "rates have risen. Over its face, a premium: this piece pays more than the city could borrow at today. "
            + "The gain or loss the books show is against what the piece is carried at, which is not its face while "
            + "a discount is still wearing off.";

    /** A callable line's (i) on its card (CD4, spec-city-debt.md 2.6 and 6.4). */
    static final String CALLABLE_INFO = "The city sold this line with the right to call it: from its first call date "
            + "it can pay every holder 100 for each 100 of face, whole, and be done with it. The coupon was set "
            + "higher at the sale to pay for that right. Close it now has the call.";

    /** A floating-rate note's coupon line's (i) on its card (CD5, spec-city-debt.md 2.4). */
    static final String FLOATING_INFO = "The coupon is the policy rate plus the margin the sale fixed, a twelfth of it "
            + "every month on the whole face, and it moves with the dial: the first figure is the dial the coupon now "
            + "follows, the second the margin, which never changes. The coupon is never under nothing: a margin "
            + "below nothing, on a dial that falls far enough, leaves it at nothing. The note is carried at what "
            + "the sale raised, and the rate that charges it is solved again whenever the dial moves.";

    /** An inflation-linked bond's coupon line's (i) on its card (CD5, spec-city-debt.md 2.5). */
    static final String INDEXED_INFO = "The real coupon is paid every month on the principal as the price index has "
            + "moved it since the sale, so the coupon grows with prices. The index is the city's own price level now "
            + "over what it was at the sale. The books catch up with it every month and charge the change as an "
            + "inflation uplift, an expense that is not cash; the last month pays it, with the face - and the face is "
            + "paid whatever happened, so prices that fell cost the lender nothing and the city nothing less.";

    /** "Worth calling"'s (i) (D24). */
    static final String WORTH_CALLING_INFO = "The present value the call would save: what this line's remaining payments "
            + "are worth today, as a bond that cannot be called, less the 100 the call pays and less what selling the "
            + "paper again costs. It is worth calling when that passes " + pc(CallTree.WORTH_CALLING) + " of the face, the "
            + "rule municipal refunding goes by. Whether it can be called yet is the call date's.";

    /** THE CURVE card's (i) (CD6, board 1): what the dots are and what is left off. */
    static final String DESK_CURVE_INFO = "Today's zero curve is the line: what the city pays to borrow for each term. Each "
            + "line of paper is a dot at the months it has left and the yield the market prices it at now, in its kind's "
            + "colour, and a bond is named beside its dot where there is room. A floating-rate note has no fixed yield, "
            + "and a linked bond's is a real yield, so neither is on the chart. Paper abroad is priced on its own money's curve, "
            + "not this one: its dot is hollow.";

    /** THE THREE BARS' (i): the board's paragraph. */
    static String deskBarsInfo() { return "Carried is what the books say the city owes: what it raised, plus the discount "
            + "amortised since at each line's effective rate. Worth is what the remaining payments are worth on today's "
            + "curve. The gap is what closing the whole book at today's fair prices would book: carried less worth, in " + Money.ours() + " "
            + "and as a share of what is carried, in green when the books carry the paper at more than it is worth (a gain "
            + "the statement books) and in red when at less (a loss). The reverse auction pays holders who ask more than "
            + "fair, so what a buyback really books is a line's page's figure. The dashed line marks what the book is "
            + "worth today across all three."; }

    /** The (i) beside a gain or a loss on a line's page (CD6, Jerus 2026-10-23): what the colours mean. */
    static String gainInfo() { return "Green is a gain and red a loss. It is what the books carry the line at less what "
            + "closing it costs, in " + Money.ours() + " and as a share of the carrying value. A gain: the line is carried at more than it "
            + "is worth - rates have risen since it was sold - so buying it back at today's fair price books a gain on "
            + "the statement. A loss: it is worth more than it is carried at, so closing it books a loss. The reverse "
            + "auction pays every holder who asks more than fair (the households and the businesses do, CD4); the "
            + "figure beside it is what that auction itself would book."; }

    /** The (i) beside the D$'s move since a dollar piece was sold, on the desk's card and a line's page (CD7): what the figure and its colours mean. */
    static String exchangeInfo() { return "Paper abroad is owed in its own money - the US$ or another of the eight - and what it costs in " + Money.ours() + " moves "
            + "with the exchange rate. Green is a gain: the " + Money.ours() + " has risen against that money since the piece was sold, so the "
            + "same coupons and face cost fewer " + Money.ours() + ". Red is a loss: the " + Money.ours() + " has fallen and they cost more. The share is of what "
            + "the line is carried at, so −10% is a " + Money.ours() + " that has lost a tenth against the piece's money since the sale. The budget books the move month by month as "
            + "the exchange gain (loss) on foreign debt; no cash moves until a coupon or the principal is paid, and "
            + "that is paid at that month's rate."; }

    /** THE DESK's (i): the two readings under the table. */
    static String deskInfo() { return "If closed now: the carrying value less the worth, in " + Money.ours() + " and as a share of the "
            + "carrying value, green for a gain and red for a loss, with Close it now beside it. A gain is what the "
            + "statement books buying the line back at today's fair price: the paper is worth less than it is carried "
            + "at, which happens when rates have risen since the line was sold. A loss is the reverse - rates have "
            + "fallen and the line is worth more than the books carry it at. It is before the premium a buyback pays: the "
            + "reverse auction pays holders who ask more than fair (the households and the businesses do), so the line's "
            + "page shows what the auction itself would book. Vs face: the face less the worth, what the market's price "
            + "saves against what is owed; it stays plain."; }

    /**
     * THE BOOK, AS ONE PAGE (CD6, spec-city-debt.md section 7, board 1; UX22, mockup 4): the book's figures at its head, every line a
     * card by when it falls due - what closing it would book at fair, green or red, on each -, where each line sits on today's curve, and,
     * with a card pressed, that line's ticket: docked beside the panel over the map (PageDock, BOOK_DOCK), or, laid wide, in the page's own
     * column beside the cards, with the table of every line and the book at face, carried and worth under them. The desk strikes the market
     * ONCE (Game.bookDesk()); every figure on the page is the desk's, and the page works out none.
     */
    void bookPage(VBox page) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        // Kept (KP5): each part of the page is a scope of its own, keyed by what it is; the empty book is an alternative to the whole.
        if (ledger.getDebt().isEmpty()) {
            lineOpen = null;
            if (ui.frame != null) ui.frame.dock.hide();
            page.getChildren().add(Kept.scope("nothing", () -> card(caption("EVERY LINE", null), line("Nothing outstanding."),
                    door("Borrow", Palette.ACCENT, () -> open("Borrow", "At home", null)))));
            return;
        }
        BookDesk desk = g.bookDesk();
        List<BookDesk.Line> lines = desk.lines();
        int month = g.getMonth();
        int n = lines.size();
        // The lines are sorted by when they fall due: the first is the nearest.
        int nearest = lines.get(0).debt().getMaturityMonth();
        String head = String.format("%d %s · %s in the treasury · the nearest falls due %s, %s", n, n == 1 ? "line" : "lines",
                d(g.getCash()), CityCalendar.formatShort(nearest), CityCalendar.until(month, nearest));
        page.getChildren().add(Kept.scope("head", () -> infoLine(head, bookInfo(), true, Palette.SIZE_BODY + 1, Palette.TEXT_LABEL, 1200)));
        // The ticket is open on a line that is still on the books (a line retired or fallen due takes its ticket with it).
        if (!lineOpenNow()) lineOpen = null;
        Debt ticket = lineOpen;
        if (narrow()) {
            // The panel: the cards, the curve, and the ticket beside the panel; none open docks nothing.
            if (ui.frame != null) {
                if (ticket != null) ui.frame.dock.show(BOOK_DOCK, List.of(() -> Kept.scope(ticket, () -> ticketCard(ticket, true))));
                else ui.frame.dock.hide();
            }
            page.getChildren().add(Kept.scope("lines", () -> linesColumn(desk, ticket)));
            page.getChildren().add(Kept.scope("curve", () -> deskCurveCard(desk, ledger)));
            return;
        }
        // Laid wide: the cards, and the ticket in a column of its own beside them; the table of every line and the two pictures under them.
        if (ui.frame != null) ui.frame.dock.hide();
        page.getChildren().add(Kept.scope("cards", () -> {
            VBox cards = Kept.scope("lines", () -> linesColumn(desk, ticket));
            HBox.setHgrow(cards, Priority.ALWAYS);
            HBox row = Kept.row(Palette.GAP, cards);
            row.setAlignment(Pos.TOP_LEFT);
            if (ticket != null) {
                VBox side = Kept.scope("ticket", () -> Kept.scope(ticket, () -> ticketCard(ticket, false)));
                side.setMinWidth(PageDock.WIDTH);
                side.setPrefWidth(PageDock.WIDTH);
                side.setMaxWidth(PageDock.WIDTH);
                row.getChildren().add(side);
            }
            return row;
        }));
        // ...the table's columns are a group more when the book holds dollar paper, a scope for each.
        page.getChildren().add(Kept.scope(holdsDollars(desk) ? "desk in dollars" : "desk", () -> deskCard(desk)));
        page.getChildren().add(pair(Kept.scope("curve", () -> deskCurveCard(desk, ledger)), Kept.scope("bars", () -> deskBarsCard(desk))));
    }

    /**
     * Figures in the strip's look (CD6): a label, a figure and a note in each of equal columns on the strip's ground,
     * a hairline between. They share the page's width, so at a narrow window a note wraps and the row never runs off
     * the edge, as the 190 px cells of limitCell() would.
     */
    static GridPane figureStrip(String[][] cells) {
        GridPane row = equalColumns(cells.length, 0);
        row.setStyle("-fx-padding: 8 6 8 6;" + Palette.block(Palette.PANEL));
        for (int i = 0; i < cells.length; i++) {
            // An optional fourth entry is the colour of the figure and of its note: green or red for a gain or a loss (CD6).
            String tone = cells[i].length > 3 ? cells[i][3] : null;
            VBox cell = Kept.column(0, words(cells[i][0], Palette.SIZE_CAPTION, Palette.TEXT_LABEL),
                    figure(cells[i][1], Palette.SIZE_SECTION, tone == null ? Palette.TEXT_HEAD : tone),
                    words(cells[i][2], Palette.SIZE_CAPTION, tone == null ? Palette.TEXT_MUTED : tone));
            cell.setAlignment(Pos.CENTER_LEFT);
            cell.setMaxHeight(Double.MAX_VALUE);
            cell.setStyle("-fx-padding: 0 14 0 14;" + (i < cells.length - 1
                    ? " -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 1 0 0;" : ""));
            row.add(cell, i, 0);
        }
        return row;
    }

    /** A kind's colour on the desk (CD6): the ladder's three for the bills, the amortizing bonds and the bonds, and a floater's and a linker's of their own, which the ladder folds into the bonds. */
    static String bookKindColour(String type) {
        return switch (type) {
            case "FLOAT"  -> Palette.WARN;
            case "LINKED" -> Palette.PEOPLE;
            default       -> instrumentColour(type);
        };
    }

    /** The kinds of paper as the desk names them, in DebtManager.BOOK_KINDS' order. */
    static final String[] BOOK_KIND_NAMES = {"bills", "amortizing bonds", "bonds", "floating-rate notes", "inflation-linked bonds"};

    /** A type's place in DebtManager.BOOK_KINDS; a type that is none of them is a term loan's (the manager's own reading). */
    static int bookKindOf(String type) {
        for (int i = 0; i < DebtManager.BOOK_KINDS.length; i++) if (DebtManager.BOOK_KINDS[i].equals(type)) return i;
        return 2;
    }

    /** The kinds a key names: a swatch for each kind that is in `present`, in the kinds' colours. */
    static List<Node> kindKey(boolean[] present) {
        List<Node> key = new ArrayList<>();
        for (int k = 0; k < present.length; k++) {
            // Kept (KP5): an entry that comes and goes is a scope of its own, keyed by its kind.
            int kind = k;
            if (present[k]) key.add(Kept.scope("kind " + k, () -> swatch(bookKindColour(DebtManager.BOOK_KINDS[kind]), BOOK_KIND_NAMES[kind], false)));
        }
        return key;
    }

    /** WHERE EACH LINE SITS ON THE CURVE: today's zero curve at DebtManager.CURVE_TENORS, a dot a line at (months left, yield). */
    VBox deskCurveCard(BookDesk desk, DebtManager ledger) {
        // One curve, read ten times: ledger.curveRate(m) would build it ten times.
        YieldCurve curve = ledger.curve();
        int[] tenors = DebtManager.CURVE_TENORS;
        double[] zero = new double[tenors.length];
        for (int i = 0; i < tenors.length; i++) zero[i] = curve.zero(tenors[i]);
        List<DeskCurve.Dot> dots = new ArrayList<>();
        boolean[] present = new boolean[DebtManager.BOOK_KINDS.length];
        boolean dollars = false;
        for (BookDesk.Line l : desk.lines()) {
            Debt debt = l.debt();
            int kind = bookKindOf(debt.getType());
            present[kind] = true;
            dollars |= debt.isForeign();
            // A floater has no fixed yield and a linker's is real: neither is a dot on this chart.
            if (kind >= 3) continue;
            String name = pieceName(debt);
            dots.add(new DeskCurve.Dot(Math.max(1, l.monthsLeft()), l.yield(), bookKindColour(debt.getType()), debt.isForeign(),
                    name + " · yields " + pct2(l.yield()) + " · " + l.monthsLeft() + " months left",
                    debt instanceof LongTermBond && !debt.isForeign() ? name : null));
        }
        List<Node> key = new ArrayList<>();
        key.add(swatch(Palette.TEXT_LABEL, "today's curve", false));
        List<Node> kinds = kindKey(present);
        key.addAll(kinds);
        if (present[3]) key.add(Kept.scope("floating", () -> muted("floating: off the chart, no fixed yield")));
        if (present[4]) key.add(Kept.scope("linked", () -> muted("linked: off the chart, its yield is real")));
        if (dollars) key.add(Kept.scope("hollow", () -> swatch(Palette.TEXT_MUTED, "hollow: paper abroad, priced on its money's curve", true)));
        // ...and the picture is the one the last draw made, told its figures.
        DeskCurve picture = Kept.of(DeskCurve.class, DeskCurve::new);
        picture.set(tenors, zero, dots);
        return card(caption("WHERE EACH LINE SITS ON THE CURVE", DESK_CURVE_INFO), muted("today's yield, by what it has left"),
                picture, keyRow(key.toArray(new Node[0])));
    }

    /** AT FACE, CARRIED, AND WORTH TODAY: three bars on one scale, each stacked by kind, and what the book is worth across all three. */
    VBox deskBarsCard(BookDesk desk) {
        int kinds = DebtManager.BOOK_KINDS.length;
        double[][] by = new double[3][kinds];
        boolean[] present = new boolean[kinds];
        for (int k = 0; k < kinds; k++) {
            String kind = DebtManager.BOOK_KINDS[k];
            by[0][k] = desk.faceOf(kind);
            by[1][k] = desk.carriedOf(kind);
            by[2][k] = desk.worthOf(kind);
            present[k] = by[0][k] > 0 || by[1][k] > 0 || by[2][k] > 0;
        }
        DeskBars picture = Kept.of(DeskBars.class, DeskBars::new);
        picture.set(by, desk.worth(), this::d);
        VBox card = card(caption("AT FACE, CARRIED, AND WORTH TODAY", deskBarsInfo()),
                muted("one scale · each bar by kind · the dashed line is the book's worth"),
                picture, keyRow(kindKey(present).toArray(new Node[0])),
                gainLine("Carried less worth · what closing the book at fair would book", gainOf(desk.ifClosedNow(), desk.ifClosedNowShare()), gainInfo()),
                cardLine("Face less worth · what the market's price saves against what is owed", signedD(desk.vsFace()), null));
        // CD7: with dollar paper in the book, the D$'s move since the sales, and what the budget booked of it this month.
        if (holdsDollars(desk)) {
            card.getChildren().add(Kept.scope("exchange", () -> gainLine("The " + Money.ours() + "'s move since the paper abroad was sold",
                    gainOf(desk.exchangeSinceSold(), desk.exchangeShare()), exchangeInfo())));
            card.getChildren().add(Kept.scope("exchange month", () -> cardLine("...this month, in the budget's result",
                    signedD(ui.game.getEconomyManager().getNationalAccounts().getDebtExchangeGain()), null)));
        }
        return card;
    }

    /** CD7: whether the book holds any dollar paper (a foreign line): the desk's exchange column and the card's exchange lines show only then. */
    static boolean holdsDollars(BookDesk desk) {
        for (BookDesk.Line l : desk.lines()) if (l.debt().isForeign()) return true;
        return false;
    }

    /** EVERY LINE, IN COLUMNS: the book's table (FinanceSheets.book(), UX11), a row a line by when it falls due; a click on a row opens the line's ticket (UX22), and the ladder's columns and NEXT DUE scroll to its card, or its row where no card stands first. */
    VBox deskCard(BookDesk desk) {
        SheetTable.Sheet sheet = FinanceSheets.book(desk, this::openLine, this::openClose);
        Node table = SheetTable.of(sheet, (id, node) -> {
            targets.putIfAbsent(id, node);
            if (id instanceof Debt debt) targets.putIfAbsent(CityCalendar.yearOf(debt.getMaturityMonth()), node);
        });
        Node holdersKey = keyRow(muted("Holders:"), swatch(Palette.PEOPLE, "households", false), swatch(Palette.MONEY, "the bank", false),
                swatch(Palette.MONEY_DARK, "the central bank", false), swatch(Palette.BUSINESS_DARK, "the businesses", false),
                swatch(Palette.BUILDING_DARK, "the world", false));
        return card(caption("EVERY LINE, IN COLUMNS", deskInfo(), hint("by when it falls due · a click on a line opens its ticket")), table,
                holdersKey, muted("If closed now: the carrying value less the worth. Green is a gain the statement would book buying the line back at today's "
                        + "fair price, red a loss; the reverse auction pays holders who ask more than fair, so a line's ticket shows what the auction itself would book."));
    }

    /* ----- every line a card (UX22, mockup 4) ----- */

    /** The keys in a line card's properties for the line it is (a Debt) and the close figure it says, for a bench to find them by. */
    static final String LINE_CARD = "finances.line", LINE_SHOWN = "finances.lineShown";

    /** The page's key in the dock, which the check reads: the book's one ticket. */
    static final String BOOK_DOCK = "finances-book";

    /**
     * EVERY LINE as cards (UX22, mockup 4): a card a line by when it falls due - its kind's icon, its name, what it is, its face, its life as a
     * bar (sold, today, due), its coupon, price, yield and worth, and what closing it at fair would book, green or red. A click on a card
     * opens its ticket (pressLine()); the open one is lit. Opened on a year of the ladder, the panel lists that year's lines in their place
     * (every one of them, "later" from its first year on), the next after a year with none, and the way back to every line (UX11); laid wide
     * every line stands, the ladder's columns and NEXT DUE scroll to the card, and the table stands under them.
     */
    VBox linesColumn(BookDesk desk, Debt ticket) {
        Game g = ui.game;
        List<BookDesk.Line> lines = desk.lines();
        List<BookDesk.Line> shown = lines;
        String title = "EVERY LINE";
        boolean some = false, bare = false;
        if (narrow()) {
            // A year that is over has been paid: every line again.
            if (bookYear < CityCalendar.yearOf(g.getMonth())) {
                bookYear = 0;
                bookOn = false;
            }
            List<BookDesk.Line> due = new ArrayList<>(), after = new ArrayList<>();
            for (BookDesk.Line l : lines) {
                int year = CityCalendar.yearOf(l.debt().getMaturityMonth());
                if (year == bookYear || bookOn && year > bookYear) due.add(l);
                if (year > bookYear) after.add(l);
            }
            some = bookYear > 0 && !due.isEmpty();
            // A year the paper only pays coupons in has no line of its own: the lines after it.
            bare = bookYear > 0 && due.isEmpty();
            if (some) shown = due;
            else if (bare) shown = after;
            title = some ? "FALLING DUE " + (bookOn ? "FROM " + bookYear + " ON" : "IN " + bookYear) : bare ? "THE NEXT AFTER " + bookYear : "EVERY LINE";
        }
        String heading = title;
        VBox column = Kept.column(8, Kept.scope("caption", () -> caption(heading, deskInfo(), hint("by when it falls due · a click on a card opens its ticket"))));
        if (bare) column.getChildren().add(Kept.scope("bare", () -> line("No line falls due in " + bookYear + ": what the city pays in it is coupons.")));
        double face = 0;
        for (BookDesk.Line l : shown) {
            face += l.face();
            Debt debt = l.debt();
            column.getChildren().add(Kept.scope(debt, () -> lineCard(l, debt == ticket)));
        }
        double listed = face;
        int n = shown.size();
        if (some) column.getChildren().add(Kept.scope("year", () -> PanelPieces.line(n + (n == 1 ? " line" : " lines"), Money.money(listed) + " at face", null, true)));
        // The book's own foot: what the books carry it at less what it is worth, which is what closing all of it at fair would book.
        column.getChildren().add(Kept.scope("total", () -> gainLine("The book: carried less worth · what closing it all at fair would book",
                gainOf(desk.ifClosedNow(), desk.ifClosedNowShare()), gainInfo())));
        if (bookYear > 0 && narrow()) column.getChildren().add(Kept.scope("every", () -> door("Every line", Palette.ACCENT, () -> open("The book", null, null))));
        if (narrow()) {
            column.getChildren().add(Kept.scope("wide", () -> PanelPieces.openWide(ui, lines.size() + (lines.size() == 1 ? " line" : " lines")
                    + ", each with its price, its yield, what it is worth and what closing it would book, in a table", null)));
        }
        return column;
    }

    /** One line's card (UX22, mockup 4): see linesColumn(). Built inside its own scope, keyed by the line. */
    private VBox lineCard(BookDesk.Line l, boolean on) {
        Game g = ui.game;
        Debt debt = l.debt();
        int month = g.getMonth(), due = debt.getMaturityMonth(), started = debt.getMonthStarted();
        boolean linker = debt instanceof InflationLinkedBond;
        String colour = bookKindColour(debt.getType());
        HBox tile = Kept.row(0, icon(lineIcon(debt), colour, 17));
        tile.setAlignment(Pos.CENTER);
        tile.setMinSize(30, 30);
        tile.setPrefSize(30, 30);
        tile.setMaxSize(30, 30);
        tile.setStyle("-fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 8;");
        // The name is the line's own, whole: the bench and the ladder's doors find the card by it.
        Label name = Kept.label(pieceName(debt));
        name.setStyle(Palette.strong(Palette.SIZE_BODY + 1, Palette.TEXT_HEAD));
        name.setMinWidth(0);
        Label sub = Kept.label(FinanceSheets.lineSub(l));
        sub.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        sub.setMinWidth(0);
        VBox said = Kept.column(1, name, sub);
        said.setMinWidth(0);
        HBox.setHgrow(said, Priority.ALWAYS);
        VBox owed = Kept.column(0, figure(d(l.face()), Palette.SIZE_HEADING, urgency(due - month)), words("face", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        owed.setAlignment(Pos.CENTER_RIGHT);
        owed.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = Kept.row(9, tile, said, owed);
        top.setAlignment(Pos.CENTER_LEFT);

        // Its life as a bar: sold at the left, due at the right, today marked.
        int total = Math.max(1, due - started), gone = Math.max(0, Math.min(total, month - started));
        Node life = segmentBar(List.of(Segment.of(gone, Palette.ACCENT_FILL)), total,
                List.of(new Tick(gone, Palette.TEXT_HEAD, 3, null, "today: " + CityCalendar.until(month, due) + " to its last payment")), 0, 6);
        Region spring = Kept.region();
        HBox.setHgrow(spring, Priority.ALWAYS);
        Region spring2 = Kept.region();
        HBox.setHgrow(spring2, Priority.ALWAYS);
        HBox ends = Kept.row(0, words("sold", Palette.SIZE_CAPTION, Palette.TEXT_SPENT), spring,
                words(l.monthsLeft() + (l.monthsLeft() == 1 ? " month left" : " months left"), Palette.SIZE_CAPTION, Palette.TEXT_LABEL), spring2,
                words("due", Palette.SIZE_CAPTION, Palette.TEXT_SPENT));
        ends.setAlignment(Pos.CENTER_LEFT);

        // Its four market figures, and what closing it at fair would book.
        Gain closing = gainOf(l.ifClosedNow(), l.ifClosedNowShare());
        GridPane nums = equalColumns(5, 6);
        String[][] cells = {{"coupon", FinanceSheets.coupon(l)}, {"price", String.format("%.2f", l.pricePer100())},
                {"yield", pct2(linker ? l.realYield() : l.yield())}, {"worth", d(l.worth())}};
        for (int i = 0; i < cells.length; i++) {
            nums.add(Kept.column(0, words(cells[i][0].toUpperCase(java.util.Locale.ROOT), Palette.SIZE_CAPTION, Palette.TEXT_LABEL),
                    figure(cells[i][1], Palette.SIZE_BODY, Palette.TEXT_HEAD)), i, 0);
        }
        HBox shut = Kept.row(4, figure(closing.money(), Palette.SIZE_BODY + 1, closing.tone()), words(closing.percent(), Palette.SIZE_CAPTION, closing.tone()));
        shut.setAlignment(Pos.CENTER_RIGHT);
        VBox close = Kept.column(0, words("CLOSED NOW, AT FAIR", Palette.SIZE_CAPTION, Palette.TEXT_LABEL), shut);
        close.setAlignment(Pos.CENTER_RIGHT);
        nums.add(close, 4, 0);

        VBox card = Kept.column(5, top, life, ends, nums);
        card.setStyle("-fx-padding: 9 12 9 12; -fx-background-radius: 10; -fx-border-radius: 10; -fx-cursor: hand; -fx-background-color: "
                + (on ? Palette.PINNED : Palette.RAISED) + "; -fx-border-color: " + (on ? Palette.MONEY : Palette.EDGE) + ";");
        card.getProperties().put(LINE_CARD, debt);
        card.getProperties().put(LINE_SHOWN, closing.both());
        Kept.give(card.onMouseClickedProperty(), e -> pressLine(debt));
        keyed(card, () -> pressLine(debt));
        targets.put(debt, card);
        targets.putIfAbsent(CityCalendar.yearOf(due), card);
        return card;
    }

    /**
     * A table that scrolls across when the window is narrower than it, and fills the card when it is wider. A scroll pane
     * asks its content how tall it wants to be before the content has wrapped a word, so the pane is told the height the
     * table laid out at (and room for its bar when it scrolls) and a wrapped row is never cut off the foot.
     */
    static Node acrossWhenNarrow(javafx.scene.layout.Region table) {
        // Kept (KP5): the scroller is the one the last draw made, told the table it holds; the listeners are added once, to the
        // scroller and the table when each is new, and read the pair from their properties when they fire.
        javafx.scene.control.ScrollPane across = Kept.of(javafx.scene.control.ScrollPane.class, javafx.scene.control.ScrollPane::new);
        across.setContent(table);
        across.setFitToWidth(true);
        // Kept (KP5): the table at its own height, not stretched to the scroller's: a kept table whose rows come or go (a piece fell
        // due) then changes height, and its listener refits the scroller after the pulse has styled and laid out its rows. Stretched,
        // its height never moved and nothing refit it (slice D: 44 px too tall on The book); and a refit inside the draw would read
        // the rows the table held before the draw, since a kept box's children are set when the draw ends. The scroller is the
        // table's height and two pixels either way, so the card looks as it did.
        across.setFitToHeight(false);
        across.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
        across.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        across.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
        across.getProperties().put(ACROSS_TABLE, table);
        table.getProperties().put(TABLE_ACROSS, across);
        if (Kept.isNew(table)) {
            table.heightProperty().addListener((o, was, now) -> fitAcross(table.getProperties().get(TABLE_ACROSS)));
            table.widthProperty().addListener((o, was, now) -> fitAcross(table.getProperties().get(TABLE_ACROSS)));
        }
        if (Kept.isNew(across)) across.viewportBoundsProperty().addListener((o, was, now) -> fitAcross(across));
        return across;
    }

    /** The keys a scroller keeps the table it holds under, and a table the scroller that holds it (acrossWhenNarrow()). */
    private static final String ACROSS_TABLE = "finances.table", TABLE_ACROSS = "finances.across";

    /** The scroller told the height its table laid out at, and room for its bar when the table is wider than it (the pair as the last draw left it). */
    private static void fitAcross(Object scroller) {
        if (!(scroller instanceof javafx.scene.control.ScrollPane across)
                || !(across.getProperties().get(ACROSS_TABLE) instanceof javafx.scene.layout.Region table)) return;
        double bar = table.getWidth() > across.getViewportBounds().getWidth() + 1 ? 16 : 0;
        // Kept (KP5): the height the table WANTS at the width it has, not the height it was laid out at: a scroller that fits its
        // table to its height lays the table out as tall as the scroller, so the laid-out height of a kept table (one that is
        // laid out again after its scroller was told) would only ever grow.
        if (table.getHeight() > 0) across.setPrefHeight(table.prefHeight(table.getWidth()) + bar + 2);
    }

    /** A line's holders as shares of its face, in the holders bar's colours: the households, the bank, the central bank, the businesses and the world. */
    static List<Segment> holderParts(BookDesk.Line l) {
        return List.of(
                seg(l.households(), Palette.PEOPLE, "households " + pc(l.households())),
                seg(l.bank(), Palette.MONEY, "the bank " + pc(l.bank())),
                seg(l.centralBank(), Palette.MONEY_DARK, "the central bank " + pc(l.centralBank())),
                seg(l.firms(), Palette.BUSINESS_DARK, "the businesses " + pc(l.firms())),
                seg(l.world(), Palette.BUILDING_DARK, "the world " + pc(l.world())));
    }

    /**
     * A coupon in eighths of a point, the way a bond is quoted: 0.035 is
     * "3½%", 0.04125 "4⅛%", 0.00125 "⅛%". A coupon that is not a whole eighth
     * (a dollar bond's, the world's) in hundredths, "4.21%". Pure.
     */
    static String couponWords(double coupon) {
        double eighths = coupon * 100 * 8;
        if (!(eighths >= 0) || Math.abs(eighths - Math.rint(eighths)) > 1e-6) return pct2(coupon);
        long e = Math.round(eighths);
        long whole = e / 8;
        int part = (int) (e % 8);
        String fraction = part == 0 ? "" : String.valueOf("⅛¼⅜½⅝¾⅞".charAt(part - 1));
        return (whole == 0 && part != 0 ? "" : String.valueOf(whole)) + fraction + "%";
    }

    /**
     * A piece's name in words (CD2): a bond at home is its line, "3½% Jan
     * 2211" - its coupon in eighths and the month and year it falls due, as
     * a treasury names a line -; a bill "6-month bill"; an amortizing bond
     * "20-year amortizing bond at 4.21%"; dollar paper "10-year bond in
     * dollars". A floating-rate note (CD5) is "floating, policy + 18 bp, Jan
     * 2205": its margin over the dial and the month it falls due; an
     * inflation-linked bond "1⅝% linked Jan 2215": its real coupon and its
     * date, as a line is named.
     */
    static String pieceName(Debt debt) {
        int months = debt.getDuration();
        int years = Math.max(1, Math.round(months / 12f));
        if (!debt.isForeign() && debt instanceof LongTermBond line) {
            return couponWords(line.couponRate()) + " " + CityCalendar.formatShort(debt.getMaturityMonth());
        }
        if (!debt.isForeign() && debt instanceof FloatingRateNote note) {
            return "floating, " + marginWords(note.getMargin()) + ", " + CityCalendar.formatShort(debt.getMaturityMonth());
        }
        if (!debt.isForeign() && debt instanceof InflationLinkedBond linked) {
            return couponWords(linked.getRealCoupon()) + " linked " + CityCalendar.formatShort(debt.getMaturityMonth());
        }
        String what = switch (debt.getType()) {
            case "NOTE"   -> months + "-month bill";
            case "SERIAL" -> years + "-year amortizing bond"
                    + (!debt.isForeign() && debt instanceof MediumTermBond slices ? " at " + pct2(slices.couponRate()) : "");
            case "FLOAT"  -> years + "-year floating-rate note";
            case "LINKED" -> years + "-year inflation-linked bond";
            default       -> years + "-year bond";
        };
        return what + (debt.isForeign() ? " in " + moneyWords(debt.getMoney()) : "");
    }

    /** Who holds a piece, one bar (the card's, and the Close it now page's): the households, the bank, the central bank, the businesses and the world; "held abroad" for a dollar piece. */
    Node holdersBar(Debt debt) {
        if (debt.isForeign()) return muted("held abroad");
        double p = debt.getOustandingPrincipal();
        return segmentBar(List.of(
                seg(debt.householdPrincipal(), Palette.PEOPLE, "households " + d(debt.householdPrincipal())),
                seg(debt.bankPrincipal(), Palette.MONEY, "the bank " + d(debt.bankPrincipal())),
                seg(debt.centralBankPrincipal(), Palette.MONEY_DARK, "the central bank " + d(debt.centralBankPrincipal())),
                seg(debt.firmPrincipal(), Palette.BUSINESS_DARK, "the businesses " + d(debt.firmPrincipal())),
                seg(debt.worldPrincipal(), Palette.BUILDING_DARK, "the world " + d(debt.worldPrincipal()))),
                p > 0 ? p : 1, null, 0, 6);
    }

    /* ----- a line's page (CD6, board 2) ----- */

    /*
       A LINE'S PAGE (CD6, spec-city-debt.md section 7, board 2; D31). Since UX22 it is no page: its figures, its terms, its price, what
       closing it would book, its books, its holders and its sales are the book's ticket (A LINE'S TICKET, below), docked beside the panel.
       What follows says what it showed, and where each part of it is now; the pieces it was built of (lineTerms(), linePrice(),
       lineAtFair(), booksCard(), holdersCard(), salesCard()) are the ticket's.

       WHAT IT WAS: the book was a card a piece, each with its own Close it now, and a table behind a fold. The
       desk is the table now and a line's page is the card: a click on a desk row, or on a row of NEXT DUE, opens
       it, as the card's button opened Close it now (openClose(), which a line's page offers in its turn).

         ITS HEAD       the kind, the line's name, its term, when it was sold and falls due.
         ITS FIGURES    the coupon, the yield it was sold at, its price and yield today, its worth and what it is
                        carried at; below them the coupon's own lines where the kind has any and the books' line.
         ITS PRICE      the price per 100 of face since the first month it was on the books, against what it was
                        carried at: carried creeps to 100 and the price does not.
         IF YOU CLOSED  worth, carried, the gain or loss against carrying, against face, what closing all of it on
         IT TODAY       offer would pay at the reverse auction, and the honest line; Close it now and Call it.
         THE BOOKS      the next six months of effective interest: opening, interest, coupon, amortised, repaid
                        and closing, the table that turns the price paid at the sale into the face.
         WHO HOLDS IT, ITS SALES AND ITS RISK.

       Every figure is the model's (BookDesk.line(), Debt.booksAhead(), the price and carried paths, the sales,
       Game.quoteBuyback() and honestLine()); the page works out none. What closing would book - at fair, and what
       the reverse auction itself would - is bold, in D$ and per cent, green for a gain and red for a loss (Jerus,
       2026-10-23; see THE BOOK, above); the rest of the page is plain.
     */

    /** THE PRICE card's (i): board 2, note A. */
    static final String LINE_PRICE_INFO = "The price is the market's: what the line's remaining payments are worth on "
            + "each month's curve, per 100 of what is owed. What it is carried at is the books': what it raised, with the "
            + "issue discount amortised month by month at the effective rate, so it creeps to 100 by the day the line "
            + "falls due, while the price follows the curve. Both are recorded at each month's close, from the month "
            + "after the sale.";

    /** IF YOU CLOSED IT TODAY's (i): board 2, note B. */
    static String lineCloseInfo() { return "Worth is what closing the line would cost at its fair price; a buyback pays "
            + "more, since every holder offers at or over fair, and the reverse auction below prices what it really "
            + "would. The gain or loss is the statement's: the carrying value less what it costs, in " + Money.ours() + " and as a share "
            + "of the carrying value - green when the books carry the line at more than it costs to close (a gain), "
            + "red when at less (a loss). The first is at fair; the second is what the auction itself would book, "
            + "since it pays holders who ask more than fair (the households and the businesses do, CD4). It is real on "
            + "the statement, but the cash to pay for it costs today's rate - the honest line says both."; }

    /** THE NEXT SIX MONTHS' (i): board 2, note C. */
    static final String LINE_BOOKS_INFO = "The books in full: what the line is carried at when the month opens, the "
            + "interest a month of it at the effective rate, the coupon paid, the discount amortised (the interest less "
            + "the coupon), the principal repaid with the payment and what it is carried at when the month closes - "
            + "amortised cost, the way a ledger shows it. A floater's and a linker's rows hold today's dial and today's "
            + "index flat: their coupons would move with them.";

    /** ITS SALES, AND ITS RISK's (i). */
    static final String LINE_SALES_INFO = "Each sale into the line: when, how much face, what it raised, the price it "
            + "made for each 100 and the yield it cleared at - a reopened line has several. A point on the curve is "
            + "what the line's worth falls by if every rate on its curve rises a point; its duration is that over its "
            + "worth and the point, in years.";

    /** The name a line's page had under The book (CD6): since UX22 it is no page, and a door that names it opens the book with that line's ticket open (drawPage()). */
    static final String LINE_PAGE = "A line";

    /** The line whose ticket is open on the book (UX22: a line's page and Close it now are one ticket), by identity; null while none is. A field of the screen, so a redraw keeps it. */
    Debt lineOpen;

    /** Whether Close it now was opened from a line's page, so its back door returned there (CD6). Nothing reads it since UX22; KeptBench still sets it. */
    boolean closeFromLine;

    /** True while a ticket is open on a line that is still on the books. */
    boolean lineOpenNow() {
        return "The book".equals(financeArea) && lineOpen != null && ui.game.getDebtManager().getDebt().contains(lineOpen);
    }

    /** A door's, a table row's or NEXT DUE's: the book with this line's ticket open and the page scrolled to its card (UX22; a line's page until then). */
    void openLine(Debt debt) {
        setTicket(debt);
        open("The book", null, debt);
    }

    /** This line's ticket is the open one; its two boxes (the face, the most to pay) start empty unless they are its own already. */
    private void setTicket(Debt debt) {
        lineOpen = debt;
        closeFromLine = false;
        if (closing != debt) prepareClose(debt);
    }

    /** A card pressed (UX22): its ticket open where the page stands, the scroll kept. */
    void pressLine(Debt debt) {
        setTicket(debt);
        showFinanceMenu();
    }

    /** The ticket's face asked at half of what is on offer, as its "a half" chip asks it: for the pictures (PagePictures), which show a ticket with a part of its line asked. */
    void askHalf(Debt debt) {
        if (closing != debt) prepareClose(debt);
        setCloseBox(1, boxAmount(ui.game.buybackOfferable(debt) / 2), this::showFinanceMenu);
    }

    /** A line named by its term and kind: "10-year bond", "6-month bill", "2-year floating-rate note", "5-year bond in dollars", "5-year bond in euros". */
    static String kindNoun(Debt debt) {
        String what = switch (debt.getType()) {
            case "NOTE"   -> "bill";
            case "SERIAL" -> "amortizing bond";
            case "FLOAT"  -> "floating-rate note";
            case "LINKED" -> "inflation-linked bond";
            default       -> "bond";
        };
        return termWords(debt.getDuration()) + " " + what + (debt.isForeign() ? " in " + moneyWords(debt.getMoney()) : "");
    }

    /**
     * THE HONEST LINE's sentence (CD6, spec-city-debt.md 6.3), for a buyback of this quote: what it stops a month of
     * coupon and what the price paid, borrowed again at today's rate for the months the line has left, would cost a
     * month. Close it now's page and a line's page both say it, from the model's Game.honestLine().
     */
    String honestSentence(Debt debt, Buyback.Result q) {
        Buyback.HonestLine hl = ui.game.honestLine(debt, q);
        double gain = q.gainOnCarrying();
        double stopped = hl.couponStopped();
        double again = hl.costAgain();
        String stops = stopped >= Money.NOTHING ? "It stops " + d(stopped) + " a month of coupon; "
                : "It has no coupon to stop - a bill's interest is the discount wearing off; ";
        return stops + d(q.paid()) + " borrowed again at today's " + termWords(hl.months()) + " rate, "
                + pct2(hl.rate()) + ", would cost " + d(again) + " a month."
                + (stopped >= Money.NOTHING && Money.something(again - stopped)
                ? " So it books " + (gain >= 0 ? "a gain" : "a loss") + " and "
                        + (again > stopped ? "raises" : "lowers") + " the city's interest by "
                        + d(Math.abs(again - stopped)) + " a month." : "");
    }

    /* ===== A LINE'S TICKET, DOCKED (UX22, mockup 4 of study UX19C) =====

       WHAT IT WAS: a line's page (CD6, board 2) and, behind its "Close it now…", the Close it now page (CD4): two pages, a click
       apart, and the fair price on the first and the holders' asks on the second, so the loss was on the page you reached last.

       WHAT IT IS: one card, the ticket. It is docked beside the panel (PageDock; the key BOOK_DOCK) over the map, or, laid wide,
       stands in the page's own column beside the cards. Its top is the mockup's: the line's figures; what closing it books, at fair
       and at the holders' asks, side by side; how much face (a quarter, a half, all on offer, and WHAT THE CASH PAYS, the share of
       the whole close the treasury's cash covers: Game.bookCashCovers()); what it takes from each holder; the cash against the
       cost; the honest line; and the action, Buy back (Game.buyBack(), as Close it now pressed it) beside the call. Everything else
       of the two old pages is under it in folds that stay as the player left them: the line at fair, the offers, the three
       comparisons and the journal, its price since it was sold, the next six months on the books, who holds it, its sales and its risk.

       Every figure is the model's (BookDesk.Line, Buyback.Result, Game.honestLine(), Game.bookCashCovers()); the ticket works out none.
       ===================================================================== */

    /** The keys in a ticket part's properties for what it is ("card", "fair", "asks", "cash", "pays", "buy", "close", "fig:face"...), for a bench to find it by. */
    static final String TICKET = "finances.ticket";

    /** What the ticket's new chip is called (mockup 4): the face its cash pays, with the share of the whole close it covers (Game.bookCashCovers()) after it. */
    static final String CASH_PAYS = "what the cash pays";

    /** A line's terms (CD6; the ticket's since UX22): the coupon's own lines where the kind has any, the carrying value and the effective rate, and the call's date. `termsWide` is how wide its words run before they wrap. */
    VBox lineTerms(Debt debt, BookDesk.Line l, double termsWide) {
        Game g = ui.game;
        boolean linker = debt instanceof InflationLinkedBond;
        double coupon = debt.getMonthlyCoupon();
        VBox terms = Kept.column(4);
        terms.setStyle("-fx-padding: 0 4 0 4;");
        if (debt instanceof FloatingRateNote note) {
            terms.getChildren().add(infoLine("coupon " + d(coupon) + " a month · the policy rate " + dialPlusMargin(note.getIndex(), note.getMargin())
                    + ", reset monthly", FLOATING_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, termsWide));
        } else if (debt instanceof InflationLinkedBond linked) {
            terms.getChildren().add(infoLine("coupon " + d(coupon) + " a month · real " + couponWords(linked.getRealCoupon()) + " on "
                    + d(linked.getIndexedPrincipal()) + " indexed (the index " + Formats.factor(linked.getRatio())
                    + " since the sale)", INDEXED_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, termsWide));
            terms.getChildren().add(line("uplift last month " + d(linked.getLastUplift()) + " · repays " + d(linked.owedAtMaturity())
                    + " at today's index"
                    + (linked.getUpliftDue() >= Money.NOTHING ? " · next month pays the uplift, " + d(linked.getUpliftDue()) + ", with the face" : "")));
        } else if (coupon < Money.NOTHING) {
            terms.getChildren().add(Kept.scope("no coupon", () -> noteLine("no coupon - the discount wears off as interest", NOTE_INFO, termsWide)));
        }
        terms.getChildren().add(linker
                ? infoLine("carried " + d(l.carried()) + " · effective " + pct2(debt.getEffectiveRate()) + " real",
                        LINKED_BOOKS_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, termsWide)
                : infoLine("carried " + d(l.carried()) + " · effective " + pct2(debt.getEffectiveRate()),
                        CARRIED_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, termsWide));
        if (debt instanceof LongTermBond bond && bond.isCallable()) {
            terms.getChildren().add(infoLine("callable at " + String.format("%.0f", CallTree.CALL_PRICE) + " from "
                            + CityCalendar.formatShort(bond.getFirstCallMonth()) + (g.canCall(debt) ? " · callable now" : ""),
                    CALLABLE_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, termsWide));
            if (g.worthCalling(debt)) {
                terms.getChildren().add(Kept.scope("worth calling", () -> infoLine("Worth calling: saves " + d(g.callSaving(debt)),
                        WORTH_CALLING_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, termsWide)));
            }
        }
        return terms;
    }

    /** ITS PRICE SINCE IT WAS SOLD (CD6, board 2): the price per 100 of face against what it is carried at, once the line has two months on the books. */
    VBox linePrice(Debt debt) {
        double[] price = debt.getPricePath(), carried = debt.getCarriedPath();
        VBox body = Kept.column(8, caption("ITS PRICE SINCE IT WAS SOLD", LINE_PRICE_INFO), muted("per 100 of face · and what it is carried at"));
        if (price.length >= 2) {
            // Kept (KP5): the chart and its key come once the line has two months on the books, a scope of their own; the chart is the one the last draw made, told its two paths.
            body.getChildren().addAll(Kept.scope("chart", () -> {
                PathChart path = Kept.of(PathChart.class, PathChart::new);
                path.set(price, carried, debt.getPathFirstMonth());
                return List.<Node>of(path,
                        keyRow(swatch(Palette.MONEY, "price, at the curve each month", false),
                                swatch(Palette.TEXT_LABEL, "carried, per 100", false),
                                swatch(Palette.TEXT_SPENT, "par, 100", false)));
            }));
        } else {
            body.getChildren().add(Kept.scope("short", () -> line(price.length == 0
                    ? "Sold this month: nothing is recorded yet. The first point comes when the month closes."
                    : "One month on the books so far.")));
        }
        body.getChildren().add(muted("The price is drawn from the line's second month on the books: a month closes before it is recorded."
                + (price.length >= 2 ? "" : " Two points make a line.")));
        return body;
    }

    /** IF YOU CLOSED IT TODAY (CD6, board 2): the whole line at fair - worth, carried, the gain, against face - and, where the reverse auction takes something, what it books and the honest line. */
    VBox lineAtFair(Debt debt, BookDesk.Line l, Buyback.Result whole) {
        boolean taken = whole.takenFace() > 0 && whole.paid() > 0;
        double against = l.vsFace();
        String againstWords = Money.nothing(against) ? "at its face" : against > 0 ? d(against) + " under face" : "a premium of " + d(-against);
        VBox body = Kept.column(8, caption("IF YOU CLOSED IT TODAY", lineCloseInfo()),
                cardLine("Worth today · the fair price", d(l.worth()), null),
                cardLine("Carried · what the books hold it at", d(l.carried()), null),
                gainLine("Carried less worth · what the books would show at fair", gainOf(l.ifClosedNow(), l.ifClosedNowShare()), gainInfo()),
                cardLine("Against its face of " + d(l.face()), againstWords, null, PREMIUM_INFO));
        // CD7: a dollar line's own exchange, since it was sold - the D$'s move on what is carried - and the rates it spans.
        if (debt.isForeign()) {
            body.getChildren().add(Kept.scope("exchange", () -> gainLine("The " + Money.ours() + "'s move since it was sold · on what is carried",
                    gainOf(l.exchangeSinceSold(), l.exchangeShare()), exchangeInfo())));
            if (debt.soldAtRate() > 0) {
                body.getChildren().add(Kept.scope("sold at", () -> cardLine("Sold with the " + Money.ours() + " at", perMoney(debt.getMoney(), debt.soldAtRate()) + ", now " + perMoney(debt.getMoney(), debt.getExchangeRate()), null)));
            }
        }
        if (taken) {
            body.getChildren().addAll(Kept.scope("taken", () -> List.<Node>of(
                    cardLine("All of it on offer, " + d(whole.takenFace()) + ", at the reverse auction now", d(whole.paid()), null),
                    gainLine("...what the auction itself books against carrying", gainOf(whole.gainOnCarrying(), whole.gainOnCarryingShare()), null),
                    words(honestSentence(debt, whole), Palette.SIZE_LABEL + 1, Palette.TEXT_BODY))));
        } else {
            body.getChildren().add(Kept.scope("nothing on offer", () -> muted("Nothing is on offer now: the central bank does not sell (D18), and a line sold lately can only be bought back whole.")));
        }
        return body;
    }

    /** A holder's icon on the ticket (UX22): the bank's scales, the households' homes, the businesses' offices, the world's globe. */
    private static String buybackHolderIcon(Buyback.Holder h) {
        return switch (h) {
            case BANK       -> Icons.SCALES;
            case HOUSEHOLDS -> Icons.HOMES;
            case FIRMS      -> Icons.OFFICES;
            case WORLD      -> Icons.GLOBE;
            case UNSETTLED  -> Icons.ALERT;
        };
    }

    /** One holder's line on the ticket (UX22): its icon in its colour and name, what was taken from it for what it is paid. */
    private HBox holderTaken(Buyback.Holder h, double face, double paid) {
        Label what = words("Taken from " + holderName(h), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL);
        HBox.setHgrow(what, Priority.ALWAYS);
        what.setMaxWidth(Double.MAX_VALUE);
        HBox row = Kept.row(Palette.GAP, icon(buybackHolderIcon(h), holderColour(h), 14), what, figure(d(face) + " for " + d(paid), Palette.SIZE_BODY, Palette.TEXT_BODY));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The ticket's figures (UX22, mockup 4): the line's four, then its yield, the yield it was sold at and its price; each cell marked for a bench. */
    private Node ticketFigures(BookDesk.Line l) {
        Debt debt = l.debt();
        boolean linker = debt instanceof InflationLinkedBond;
        List<FinanceFigures.Fig> figs = FinanceFigures.line(ui.game, l);
        List<String[]> first = new ArrayList<>(), second = new ArrayList<>();
        for (String id : new String[] {"face", "worth", "carried", "coupon"}) {
            for (FinanceFigures.Fig f : figs) if (f.id().equals(id)) first.add(new String[] {id, f.label(), f.value(), f.note()});
        }
        for (FinanceFigures.Fig f : figs) if (f.id().equals("yield")) second.add(new String[] {"yield", f.label(), f.value(), f.note()});
        second.add(new String[] {"issue", "ISSUE YIELD", pct2(l.bookedRate()) + (linker ? " real" : ""), "what the books charge"});
        second.add(new String[] {"price", "PRICE", String.format("%.2f", l.pricePer100()), "per 100 of face"});
        VBox strip = Kept.column(8, Kept.scope("first", () -> figureCells(first)), Kept.scope("second", () -> figureCells(second)));
        strip.setStyle("-fx-padding: 8 4 8 4; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;");
        return strip;
    }

    /** A row of equal cells, each a label over a figure over its note. */
    private GridPane figureCells(List<String[]> cells) {
        GridPane row = equalColumns(Math.max(1, cells.size()), 0);
        for (int i = 0; i < cells.size(); i++) {
            String[] c = cells.get(i);
            VBox cell = Kept.column(0, words(c[1], Palette.SIZE_CAPTION, Palette.TEXT_LABEL), figure(c[2], Palette.SIZE_SECTION, Palette.TEXT_HEAD),
                    words(c[3] == null ? "" : c[3], Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            cell.setStyle("-fx-padding: 0 6 0 6;" + (i < cells.size() - 1 ? " -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 1 0 0;" : ""));
            cell.getProperties().put(TICKET, "fig:" + c[0]);
            cell.getProperties().put(SHOWN, c[2]);
            row.add(cell, i, 0);
        }
        return row;
    }

    /** The ticket's box open on the line is shut: the book with no ticket, where the page stands. */
    void closeTicket() {
        lineOpen = null;
        showFinanceMenu();
    }

    /**
     * A line's ticket (UX22, mockup 4): the line's page and Close it now as one card, in the dock's shape (PanelPieces.dockCard). The
     * face and the most to pay are the two boxes Close it now had (closeFaceText, closeMaxText; the console's buyback form shares them),
     * and the press that buys is the same: Game.buyBack() on the face and the limit as typed.
     */
    VBox ticketCard(Debt debt, boolean docked) {
        Game g = ui.game;
        // The boxes are one piece's at a time (the console's buyback form has them too): a ticket on another piece starts from empty ones.
        if (closing != debt) prepareClose(debt);
        BookDesk.Line l = g.bookLine(debt);
        int month = g.getMonth(), due = debt.getMaturityMonth();
        double offerable = g.buybackOfferable(debt);
        double cash = g.getCash();
        Runnable redraw = this::showFinanceMenu;
        String colour = bookKindColour(debt.getType());

        // The ticket as typed: an empty box is everything on offer, and no limit; one that cannot be read is said, and read as empty.
        double typedFace = closeFaceText.isBlank() ? Double.NaN : askFromWords(closeFaceText);
        boolean faceUnread = !closeFaceText.isBlank() && Double.isNaN(typedFace);
        final double face = Double.isNaN(typedFace) ? offerable : typedFace;
        double maxRead = closeMaxText.isBlank() ? Double.NaN : perHundredFromWords(closeMaxText);
        boolean maxUnread = !closeMaxText.isBlank() && Double.isNaN(maxRead);
        final double typedMax = maxRead;
        Buyback.Result q = g.quoteBuyback(debt, face, typedMax);
        Buyback.Result whole = g.quoteBuyback(debt, offerable, Double.NaN);
        double asked = Math.min(Math.max(0, face), offerable);
        boolean taken = q.takenFace() > 0 && q.paid() > 0;
        boolean afford = q.paid() <= cash;
        List<Node> body = new ArrayList<>();

        // ----- the line, in a breath, and its figures -----
        body.add(Kept.scope("when", () -> {
            Label dueOn = Kept.label(CityCalendar.formatShort(due));
            dueOn.setStyle(Palette.words(Palette.SIZE_LABEL, urgency(due - month)));
            dueOn.setMinWidth(Region.USE_PREF_SIZE);
            HBox when = Kept.row(0, muted(kindNoun(debt) + " · sold " + CityCalendar.formatShort(debt.getMonthStarted()) + " · falls due "), dueOn,
                    muted(" · " + l.monthsLeft() + (l.monthsLeft() == 1 ? " month left" : " months left")));
            when.setAlignment(Pos.CENTER_LEFT);
            return when;
        }));
        body.add(Kept.scope("figures", () -> ticketFigures(l)));
        body.add(Kept.scope("terms", () -> lineTerms(debt, l, PageDock.WIDTH - 40)));

        // ----- what closing it books: at fair and at the holders' asks, side by side (BB1, CD6-C ★1) -----
        body.add(Kept.scope("books", () -> {
            VBox books = Kept.column(6, caption("WHAT CLOSING IT BOOKS", CLOSE_BOOKS_INFO, hint("against what the books carry")));
            Gain atFair = taken ? gainOf(q.gainAtFair(), q.gainAtFairShare()) : gainOf(l.ifClosedNow(), l.ifClosedNowShare());
            HBox fair = cardLine("At fair · what the book's desk shows", atFair.both(), atFair.tone(), Palette.SIZE_BODY + 3.0);
            fair.getProperties().put(TICKET, "fair");
            fair.getProperties().put(SHOWN, atFair.both());
            books.getChildren().add(fair);
            if (!taken) {
                books.getChildren().add(Kept.scope("books none", () -> muted("Nothing to book: the ticket takes nothing, and says why below.")));
                return books;
            }
            Gain atAsks = gainOf(q.gainOnCarrying(), q.gainOnCarryingShare());
            HBox asks = cardLine("At the holders' asks · what the books would show", atAsks.both(), atAsks.tone(), Palette.SIZE_BODY + 3.0);
            asks.getProperties().put(TICKET, "asks");
            asks.getProperties().put(SHOWN, atAsks.both());
            books.getChildren().add(asks);
            books.getChildren().add(words(whyTheyDiffer(q), Palette.SIZE_LABEL, Palette.TEXT_BODY));
            // What it costs the commercial bank (ASH3, Ashbourne finding 13): its loss or gain on the slices it gives up, and its capital after.
            if (q.bankFace() > 0) books.getChildren().add(Kept.scope("books bank", () -> words(bankBuybackWords(g, debt, q), Palette.SIZE_LABEL, Palette.TEXT_BODY)));
            return books;
        }));

        // ----- how much face: the box, a quarter, a half, all on offer, and what the cash pays (UX22) -----
        double share = g.bookCashCovers(debt);
        String typedBox = closeFaceText.trim();
        body.add(Kept.scope("face", () -> {
            VBox box = Kept.column(6, caption("HOW MUCH FACE · ALL OF IT OR PART", CLOSE_INFO));
            javafx.scene.layout.FlowPane chips = Kept.flow(Palette.GAP, 6);
            Label allChip = stepChip("all on offer", () -> setCloseBox(1, "", redraw), true, closeFaceText.isBlank());
            allChip.getProperties().put(TICKET, "all");
            HBox faceBox = Kept.row(Palette.GAP, closeBox(1, "everything on offer: " + d(offerable), redraw), words("Enter sets it", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            faceBox.setAlignment(Pos.CENTER_LEFT);
            chips.getChildren().addAll(faceBox,
                    stepChip("a quarter", () -> setCloseBox(1, boxAmount(offerable / 4), redraw), false, typedBox.equals(boxAmount(offerable / 4))),
                    stepChip("a half", () -> setCloseBox(1, boxAmount(offerable / 2), redraw), false, typedBox.equals(boxAmount(offerable / 2))),
                    allChip);
            // What the cash pays: the face the treasury's cash buys at the holders' asks, cheapest first, as the share of the whole close it covers (BookDesk.cashCovers).
            String pays = boxAmountDown(offerable * share);
            Label cashChip = stepChip(CASH_PAYS + " · " + pc(share),
                    share >= 1 ? () -> setCloseBox(1, "", redraw) : share > 0 ? () -> setCloseBox(1, pays, redraw) : () -> { },
                    false, share > 0 && share < 1 && typedBox.equals(pays), icon(Icons.COIN, Palette.TEXT_LABEL, 12));
            Kept.tip(cashChip, share > 0 ? "Sets the face to what the treasury's cash buys at the holders' asks, cheapest first: " + d(cash) + " of the " + d(whole.paid()) + " the whole of it costs."
                    : "The treasury has nothing to buy anything back with.", 400);
            cashChip.getProperties().put(TICKET, "cash");
            chips.getChildren().add(cashChip);
            box.getChildren().add(chips);
            box.getChildren().add(muted("The cheapest offers are taken first, so the less of the line you ask for, the less each 100 costs; the figures below follow the face."));
            box.getChildren().add(muted(debt.isForeign()
                    ? "Everything on offer is " + d(offerable) + ": " + paperWord(debt.getMoney()) + " is the world's alone (D26)."
                    : "Everything on offer is " + d(offerable) + ": the principal less the central bank's face - the central bank does not sell (D18)."));
            if (faceUnread) {
                box.getChildren().add(Kept.scope("face unread", () -> words("“" + closeFaceText.trim() + "” is not an amount: digits, then k, M, B or T - "
                        + "500M, 2.5B, 12,000,000. Everything on offer is asked for instead.", Palette.SIZE_LABEL, Palette.BAD)));
            } else if (!Double.isNaN(typedFace) && typedFace > offerable + .5) {
                box.getChildren().add(Kept.scope("face over", () -> muted("Only " + d(offerable) + " is on offer; that is what the ticket asks for.")));
            }
            box.getChildren().add(caption("THE MOST TO PAY, FOR EACH 100 OF FACE", null));
            HBox maxRow = Kept.row(Palette.GAP, closeBox(2, "no limit · type 98.5", redraw), words("Enter sets it", Palette.SIZE_CAPTION, Palette.TEXT_MUTED),
                    stepChip("no limit", () -> setCloseBox(2, "", redraw), true));
            maxRow.setAlignment(Pos.CENTER_LEFT);
            box.getChildren().add(maxRow);
            if (maxUnread) {
                box.getChildren().add(Kept.scope("max unread", () -> words("“" + closeMaxText.trim() + "” is not a price: dollars for each 100 of face, "
                        + "98.5. There is no limit instead.", Palette.SIZE_LABEL, Palette.BAD)));
            }
            return box;
        }));

        // ----- what it buys: a line a holder, the stop and the average, fair, the price, and the cash against it -----
        body.add(Kept.scope("buys", () -> {
            VBox result = Kept.column(6, caption("WHAT IT BUYS", null));
            result.getChildren().add(cardLine("Face available to close", d(q.offeredFace())
                    + (asked > 0 && q.offeredFace() > 0 ? " · " + Formats.times(q.cover()) + " the face asked" : ""),
                    q.offeredFace() > 0 ? null : Palette.TEXT_MUTED));
            for (Buyback.Holder h : Buyback.Holder.values()) {
                double hf = switch (h) {
                    case BANK -> q.bankFace();
                    case HOUSEHOLDS -> q.householdFace();
                    case FIRMS -> q.firmFace();
                    case WORLD -> q.worldFace();
                    case UNSETTLED -> q.cancelledFace();
                };
                double hp = switch (h) {
                    case BANK -> q.bankPaid();
                    case HOUSEHOLDS -> q.householdPaid();
                    case FIRMS -> q.firmPaid();
                    case WORLD -> q.worldPaid();
                    case UNSETTLED -> q.cancelledCash();
                };
                if (hf > 0) result.getChildren().add(Kept.scope(h, () -> holderTaken(h, hf, hp)));
            }
            if (taken) {
                result.getChildren().add(Kept.scope("stop", () -> cardLine("The stop · the average, for each 100",
                        String.format("%.3f · %.3f", q.stopPer100(), q.averagePer100()), null)));
            }
            if (q.fairPer100() > 0) result.getChildren().add(Kept.scope("fair", () -> cardLine("Fair, for each 100", String.format("%.3f", q.fairPer100()), null)));
            HBox price = cardLine("The price", taken ? d(q.paid()) : "nothing", taken ? Palette.TEXT_HEAD : Palette.TEXT_MUTED);
            result.getChildren().add(price);
            if (taken) {
                // The cash against the cost: the share of this close the treasury's cash pays (BookDesk.cashCovers on this ticket's own quote).
                double covers = BookDesk.cashCovers(cash, q);
                String tone = covers >= 1 ? Palette.GOOD : Palette.BAD;
                HBox pays = cardLine("The treasury pays it in cash", d(cash) + " of " + d(q.paid()) + " · " + pc(covers), tone);
                pays.getProperties().put(TICKET, "pays");
                pays.getProperties().put(SHOWN, d(cash) + " of " + d(q.paid()) + " · " + pc(covers));
                result.getChildren().add(pays);
                List<Segment> bar = new ArrayList<>();
                if (covers > 0) bar.add(Segment.of(covers, tone));
                if (covers < 1) bar.add(new Segment(1 - covers, tone, true, null, null, null, null));
                result.getChildren().add(segmentBar(bar, 1, null, 0, 8));
                String honest = honestSentence(debt, q);
                result.getChildren().add(Kept.scope("honest", () -> words(honest, Palette.SIZE_LABEL + 1, Palette.TEXT_BODY)));
            } else {
                result.getChildren().add(cardLine("In the treasury", d(cash), null));
            }
            return result;
        }));
        String why = closeWhyNot(q, debt, offerable, asked, typedMax);
        if (why != null) {
            body.add(Kept.scope("why", () -> words(why, Palette.SIZE_LABEL, Palette.BAD_SOFT)));
        } else if (!afford) {
            body.add(Kept.scope("afford", () -> words("The treasury has " + d(cash) + "; this costs " + d(q.paid())
                    + ". A buyback is paid in cash, never by borrowing: ask for less, or limit the price.", Palette.SIZE_LABEL, Palette.BAD_SOFT)));
        }

        // ----- the action: Buy back, as Close it now pressed it, and the call -----
        body.add(Kept.scope("action", () -> {
            Button buy = Kept.of(Button.class, Button::new);
            buy.setText(taken ? "Buy back " + d(q.takenFace()) + " · pay " + d(q.paid()) : "Buy back");
            buy.setMinWidth(Region.USE_PREF_SIZE);
            Kept.give(buy.disableProperty(), !taken || !afford);
            buy.setStyle(taken && afford ? "-fx-background-color: " + Palette.CONFIRM + "; -fx-text-fill: white;" : "");
            buy.getProperties().put(TICKET, "buy");
            Kept.give(buy.onActionProperty(), e -> {
                ui.game.buyBack(debt, face, typedMax);
                // Retiring paper moves the rate, so every other card's price is stale; the boxes start empty on what is left.
                closeFaceText = "";
                closeMaxText = "";
                redraw.run();
            });
            HBox buttons = Kept.row(Palette.GAP, buy);
            boolean callable = debt instanceof LongTermBond bond && bond.isCallable();
            if (!callable) {
                Button callIt = Kept.of(Button.class, Button::new);
                callIt.setText("Call it · not callable");
                callIt.setMinWidth(Region.USE_PREF_SIZE);
                Kept.give(callIt.disableProperty(), true);
                buttons.getChildren().add(callIt);
            }
            buttons.setAlignment(Pos.CENTER_LEFT);
            return buttons;
        }));
        // The call, on a callable line: from when, what it costs, the gain against carrying, what it saves, and Call it (Game.callLine()).
        if (debt instanceof LongTermBond bond && bond.isCallable()) {
            body.add(Kept.scope("call", () -> callCard(bond, redraw, PageDock.WIDTH - 60)));
        }

        // ----- the rest of the two old pages, in folds the player leaves as they stand -----
        body.add(fold("ticket:line", "the line, if closed at fair", () -> lineAtFair(debt, l, whole)));
        body.add(fold("ticket:offers", "the offers, a bar a slice", () -> {
            VBox offers = Kept.column(6, caption("THE OFFERS", OFFERS_INFO, hint("cheapest first, a bar a slice")));
            if (q.ladder().isEmpty()) {
                offers.getChildren().add(Kept.scope("none", () -> muted("No offers to draw: the ticket takes none.")));
            } else {
                // Kept (KP5): the picture is the one the last draw made, told the quote.
                BuybackLadder ladder = Kept.of(BuybackLadder.class, BuybackLadder::new);
                ladder.set(q, typedMax, this::d);
                offers.getChildren().add(ladder);
                offers.getChildren().add(keyRow(swatch(holderColour(Buyback.Holder.BANK), "the bank", false),
                        swatch(holderColour(Buyback.Holder.HOUSEHOLDS), "households", false),
                        swatch(holderColour(Buyback.Holder.FIRMS), "the businesses", false),
                        swatch(holderColour(Buyback.Holder.WORLD), "the world", false),
                        swatch(holderColour(Buyback.Holder.UNSETTLED), "the cancelled sale", false),
                        swatch(Palette.TEXT_MUTED, "offered and not taken, outlined", true)));
            }
            if (taken && q.overFair() >= BRIDGE_NOTHING) {
                offers.getChildren().add(Kept.scope("offers why", () -> muted("Each holder offers at the price where its own rule would stop wanting "
                        + "the paper: the households and the businesses hold the city's paper for its spread over the deposit rate, the world for "
                        + "its excess return, so they ask more than fair; the bank sells at fair (D34). A smaller face takes the cheaper offers first.")));
            }
            if (taken && g.canCall(debt)) {
                offers.getChildren().add(Kept.scope("offers call", () -> muted("It can be called now, so no holder asks more than the call price: "
                        + String.format("%.0f", CallTree.CALL_PRICE) + " for each 100 of face.")));
            }
            return offers;
        }));
        if (taken) {
            body.add(fold("ticket:compare", "the three comparisons, and the journal", () -> {
                double sideways = q.unamortisedTaken();
                double gain = q.gainOnCarrying();
                return Kept.column(8, caption("THE THREE COMPARISONS", COMPARE_INFO),
                        gainLine("Against carrying value · the statement's Gain (loss) on debt retired", gainOf(q.gainOnCarrying(), q.gainOnCarryingShare()), null),
                        cardLine("Against face · what the debt-to-GDP measure sees", signedD(q.gainOnFace()), null),
                        cardLine("Over fair · what the auction cost", d(q.overFair()), null),
                        caption("THE JOURNAL", null, hint("what the first of them books")),
                        cardLine("Dr  City paper payable", d(q.takenFace()), null),
                        sideways > Money.NOTHING ? cardLine("Dr  Unamortised premium", d(sideways), null)
                                : cardLine("Cr  Unamortised discount", d(Math.max(0, -sideways)), null),
                        cardLine("Cr  Cash", d(q.paid()), null),
                        gain >= 0 ? cardLine("Cr  Gain on debt retired", d(gain), null) : cardLine("Dr  Loss on debt retired", d(-gain), null));
            }));
        }
        body.add(fold("ticket:price", "its price since it was sold", () -> linePrice(debt)));
        body.add(fold("ticket:books", "the next six months on the books", () -> {
            VBox books = booksCard(debt, month, l);
            return books;
        }));
        body.add(fold("ticket:holders", "who holds it", () -> holdersCard(debt, l)));
        body.add(fold("ticket:sales", "its sales, and its risk", () -> salesCard(debt, l)));

        Label shut = Kept.label("", icon(Icons.CLOSE, Palette.TEXT_LABEL, 12));
        shut.setStyle("-fx-cursor: hand; -fx-padding: 2;");
        shut.getProperties().put(TICKET, "close");
        Kept.tip(shut, "Close the ticket", 400);
        Kept.give(shut.onMouseClickedProperty(), e -> closeTicket());
        VBox card = PanelPieces.dockCard(lineIcon(debt), colour, pieceName(debt).toUpperCase(java.util.Locale.ROOT) + " · CLOSE IT", shut, docked, body.toArray(new Node[0]));
        card.getProperties().put(TICKET, "card");
        return card;
    }

    /** THE NEXT SIX MONTHS ON THE BOOKS: Debt.booksAhead(6) - opening, interest, coupon, amortised, repaid (only when any is) and closing. */
    VBox booksCard(Debt debt, int month, BookDesk.Line l) {
        boolean linker = debt instanceof InflationLinkedBond;
        List<Debt.BooksMonth> ahead = debt.booksAhead(6);
        Formats.Unit unit = booksUnit(ahead);
        VBox card = card(caption("THE NEXT SIX MONTHS ON THE BOOKS", LINE_BOOKS_INFO, ahead.isEmpty() ? null : hint(unit.rounded())),
                muted("effective interest at " + pct2(debt.getEffectiveRate()) + (linker ? " real" : "")
                        + (debt instanceof FloatingRateNote || linker ? " · today's " + (linker ? "index" : "dial") + " held flat" : "")));
        // Kept (KP5): the words are an alternative to the table, a scope of their own; and the table of seven columns is another of six.
        if (ahead.isEmpty()) {
            card.getChildren().add(Kept.scope("nothing left", () -> muted("Nothing is left to book.")));
            return card;
        }
        card.getChildren().add(Kept.scope("table", () -> SheetTable.of(FinanceSheets.months(ahead, month, unit), true, null)));
        return card;
    }

    /** The one unit the books' table takes (UX8): what its largest figure needs. */
    static Formats.Unit booksUnit(List<Debt.BooksMonth> ahead) {
        return Formats.Unit.ofRows(ahead.stream().flatMapToDouble(b -> java.util.stream.DoubleStream.of(b.opening(), b.interest(), b.coupon(),
                b.amortised(), b.repaid(), b.closing())).toArray());
    }

    /** WHO HOLDS IT: the holders bar and a line a holder with its face and its share. */
    VBox holdersCard(Debt debt, BookDesk.Line l) {
        VBox card = card(caption("WHO HOLDS IT", null), holdersBar(debt));
        // Kept (KP5): a line a holder is a scope of its own, keyed by the holder, since a holder of nothing is no line.
        if (debt.isForeign()) {
            card.getChildren().add(Kept.scope("world", () -> holderLine("the world", Palette.BUILDING_DARK, inPiece(debt, debt.principalInCurrency()) + " · all of it")));
            card.getChildren().add(Kept.scope("nobody", () -> muted(upFirst(paperWord(debt.getMoney())) + ": nobody at home holds it.")));
            return card;
        }
        Object[][] who = {
                {"households", Palette.PEOPLE, debt.householdPrincipal(), l.households()},
                {"the bank", Palette.MONEY, debt.bankPrincipal(), l.bank()},
                {"the central bank", Palette.MONEY_DARK, debt.centralBankPrincipal(), l.centralBank()},
                {"the businesses", Palette.BUSINESS_DARK, debt.firmPrincipal(), l.firms()},
                {"the world", Palette.BUILDING_DARK, debt.worldPrincipal(), l.world()}};
        for (Object[] w : who) {
            // A holder with nothing of it is no line (a share that rounds to nothing is none).
            if ((double) w[2] < Money.NOTHING) continue;
            card.getChildren().add(Kept.scope(w[0], () -> holderLine((String) w[0], (String) w[1], d((double) w[2]) + " · " + pc((double) w[3]))));
        }
        if (debt.centralBankPrincipal() > 0) {
            card.getChildren().add(Kept.scope("central bank's share", () -> muted("The central bank's share follows the share it aims to hold, and it does not sell (D18).")));
        }
        return card;
    }

    /** One holder's line: its swatch and name at the left, its face and its share at the right. */
    static HBox holderLine(String who, String colour, String text) {
        HBox key = swatch(colour, who, false);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP, key, gap, figure(text, Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** ITS SALES, AND ITS RISK: each sale as it was made, then its duration and the value of a point. */
    VBox salesCard(Debt debt, BookDesk.Line l) {
        VBox card = card(caption("ITS SALES, AND ITS RISK", LINE_SALES_INFO));
        boolean dollars = debt.isForeign();
        List<Debt.Sale> sales = debt.getSales();
        // Kept (KP5): what comes and goes is a scope each: the empty words, a sale (by its place in the line's sales), the note.
        if (sales.isEmpty()) {
            card.getChildren().add(Kept.scope("not sold", () -> muted("Not sold at auction: no sale is recorded for it, as the founding's bond has none.")));
        }
        for (int i = 0; i < sales.size(); i++) {
            Debt.Sale s = sales.get(i);
            card.getChildren().add(Kept.scope("sale " + i, () -> {
                String face = dollars ? inPiece(debt, s.getFace()) : d(s.getFace());
                String raised = dollars ? inPiece(debt, s.getProceeds()) : d(s.getProceeds());
                return Kept.column(1,
                        words(CityCalendar.formatShort(s.getMonth()) + " · " + s.getHow() + (dollars ? " · in " + moneyWords(debt.getMoney()) : ""),
                                Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD),
                        muted(face + " sold, " + raised + " raised · " + String.format("%.2f", s.getPricePer100()) + " per 100 · yield "
                                + pct2(s.getYield())));
            }));
        }
        card.getChildren().add(cardLine("Duration", String.format("%.2f years", l.duration()), null));
        card.getChildren().add(cardLine("A point on the curve moves it", d(l.valueOfAPoint()), null));
        if (debt instanceof FloatingRateNote) {
            card.getChildren().add(Kept.scope("floater", () -> muted("A floater's coupon follows the dial, so a point moves it only until its next reset.")));
        } else if (debt instanceof LongTermBond bond && bond.isCallable()) {
            card.getChildren().add(Kept.scope("callable", () -> muted("A callable line is priced as a bond that cannot be called: the right to call is not repriced.")));
        }
        return card;
    }

    /* ----- the desk's pictures (CD6) ----- */

    /**
     * A picture that draws itself again at whatever width it is given and a fixed height (BuybackLadder's way): the
     * desk's curve and bars and a line's price path sit in half a page, at 900 px or at 1,480.
     */
    abstract static class Drawn extends javafx.scene.layout.Pane {
        private final double first;
        private double drawnAt;
        /** The figures it was last told (Kept, KP5): a picture on a kept page is told each month's by set(), and draws again only where they moved. */
        private Object[] told;

        Drawn(double least, double first, double height) {
            this.first = first;
            setMinSize(least, height);
            Pieces.prefSize(this, first, height);
            setMaxSize(Double.MAX_VALUE, height);
        }

        /** Everything in the picture, drawn at this width: the children have been cleared. */
        abstract void draw(double w);

        /**
         * Whether these figures are other than the ones the picture was last drawn on - compared by content, arrays and nested
         * arrays included - and remembered: the first telling is always a move. A picture's set() draws again only when this is true.
         */
        final boolean moved(Object... figures) {
            if (told != null && java.util.Arrays.deepEquals(told, figures)) return false;
            told = figures;
            return true;
        }

        /** Everything drawn again, at the width it stands at (the first width before it has stood anywhere): its figures have moved. */
        final void drawAgain() {
            if (drawnAt <= 0) drawnAt = first;
            getChildren().clear();
            draw(drawnAt);
        }

        @Override protected void layoutChildren() {
            double w = Math.max(getMinWidth(), getWidth());
            if (Math.abs(w - drawnAt) > .5) {
                drawnAt = w;
                getChildren().clear();
                draw(w);
            }
            super.layoutChildren();
        }

        /** Words at a place, their top left at (x, y); in a box `width` wide, aligned, when width is above nothing. */
        final Label put(String text, double x, double y, double width, Pos align, String style) {
            Label l = new Label(text);
            l.setStyle(style);
            if (width > 0) {
                l.setMinWidth(width);
                l.setPrefWidth(width);
                l.setMaxWidth(width);
                l.setAlignment(align);
            }
            l.relocate(x, y);
            getChildren().add(l);
            return l;
        }

        /** The caption's words in a tone. */
        static String wordsIn(String tone) { return Palette.words(Palette.SIZE_CAPTION, tone); }

        /** A figure's, in a tone. */
        static String figureIn(String tone) { return Palette.figure(Palette.SIZE_CAPTION, tone); }

        /** A straight stroke. */
        final javafx.scene.shape.Line stroke(double x1, double y1, double x2, double y2, String colour, double width, double... dash) {
            javafx.scene.shape.Line s = new javafx.scene.shape.Line(x1, y1, x2, y2);
            s.setStroke(javafx.scene.paint.Color.web(colour));
            s.setStrokeWidth(width);
            for (double d : dash) s.getStrokeDashArray().add(d);
            getChildren().add(s);
            return s;
        }

        /** A tooltip that shows at once. */
        static Tooltip tip(String text) {
            Tooltip t = new Tooltip(text);
            t.setShowDelay(Duration.millis(150));
            return t;
        }

        /** A tenor as the axis writes it: "3m", "1y". */
        static String tenorName(int months) {
            return months < 12 ? months + "m" : months / 12 + "y";
        }

        /**
         * The tenors' axis along `plotB` (CD6): every tenor has its tick, and the labels claim room round ones first
         * (a year, five, ten, thirty...), none within 26 px of another. `x` maps months to a pixel.
         */
        final void tenorAxis(int[] tenors, java.util.function.DoubleUnaryOperator x, double plotB) {
            List<Double> labelled = new ArrayList<>();
            int[] first = {12, 60, 120, 360, 6, 24, 240, 3, 480, 600};
            for (int months : tenors) stroke(x.applyAsDouble(months), plotB, x.applyAsDouble(months), plotB + 4, Palette.TEXT_SPENT, 1);
            for (int want : first) {
                for (int months : tenors) {
                    if (months != want) continue;
                    double px = x.applyAsDouble(months);
                    boolean room = true;
                    for (double at : labelled) if (Math.abs(at - px) < 26) room = false;
                    if (!room) continue;
                    labelled.add(px);
                    put(tenorName(months), px - 15, plotB + 6, 30, Pos.CENTER, wordsIn(Palette.TEXT_MUTED));
                }
            }
        }

        /** A round number to put the axis's steps on: the smallest of these that fits the span into `ticks` steps or fewer. */
        static double niceStep(double span, int ticks, double... steps) {
            double pick = steps[steps.length - 1];
            for (double s : steps) {
                if (span / s <= ticks) {
                    pick = s;
                    break;
                }
            }
            return pick;
        }
    }

    /**
     * WHERE EACH LINE SITS ON THE CURVE (CD6, board 1): today's zero curve at the tenors, months across (to the square
     * root, as the board draws it, so the short end has room) and the yield up; each line a dot at (months left,
     * yield) in its kind's colour, hollow for dollar paper; a bond named beside its dot where the name does not
     * collide with another dot or name.
     */
    static final class DeskCurve extends Drawn {
        /** One line on the curve: its months left, its yield, its colour, whether it is dollar paper (hollow), what its tooltip says, and its name beside the dot (null: none). */
        record Dot(double months, double yield, String colour, boolean hollow, String tip, String name) { }

        static final double H = 232, LEFT = 46, RIGHT = 14, TOP = 12, FOOT = 26;

        private int[] tenors = {0};
        private double[] zero = {};
        private List<Dot> dots = List.of();

        /** The picture, its curve and dots to come from set() (Kept, KP5). */
        DeskCurve() {
            super(300, 560, H);
        }

        /** Today's curve at its tenors and a dot a line: drawn again only when a figure moved. */
        void set(int[] tenors, double[] zero, List<Dot> dots) {
            if (!moved(tenors, zero, dots)) return;
            this.tenors = tenors;
            this.zero = zero;
            this.dots = dots;
            drawAgain();
        }

        private static boolean overlaps(double[] box, List<double[]> taken) {
            for (double[] t : taken) {
                if (box[0] < t[2] && box[2] > t[0] && box[1] < t[3] && box[3] > t[1]) return true;
            }
            return false;
        }

        @Override void draw(double w) {
            final double plotL = LEFT, plotR = Math.max(LEFT + 100, w - RIGHT), plotT = TOP, plotB = H - FOOT;
            final double maxMonths = tenors[tenors.length - 1];
            double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
            for (double v : zero) { lo = Math.min(lo, v); hi = Math.max(hi, v); }
            for (Dot dot : dots) { lo = Math.min(lo, dot.yield()); hi = Math.max(hi, dot.yield()); }
            double step = niceStep(hi - lo, 5, .0025, .005, .01, .02, .05);
            lo = Math.floor(lo / step + 1e-9) * step;
            hi = Math.ceil(hi / step - 1e-9) * step;
            if (hi - lo < step) hi = lo + step;
            final double bottom = lo, span = hi - lo;
            java.util.function.DoubleUnaryOperator y = v -> plotB - (v - bottom) / span * (plotB - plotT);
            // A line longer than the curve stands at its end (UX11): its name and its tip say how long it has.
            java.util.function.DoubleUnaryOperator x = m -> plotL + Math.sqrt(Math.clamp(m / maxMonths, 0, 1)) * (plotR - plotL);

            for (double v = lo; v <= hi + 1e-9; v += step) {
                stroke(plotL, y.applyAsDouble(v), plotR, y.applyAsDouble(v), Palette.EDGE, 1);
                put(String.format(step < .005 ? "%.2f%%" : "%.1f%%", v * 100), 0, y.applyAsDouble(v) - 7, LEFT - 6, Pos.CENTER_RIGHT,
                        figureIn(Palette.TEXT_MUTED));
            }
            stroke(plotL, plotB, plotR, plotB, Palette.TEXT_SPENT, 1);
            tenorAxis(tenors, x, plotB);
            // Today's curve.
            javafx.scene.shape.Polyline curve = new javafx.scene.shape.Polyline();
            curve.setStroke(javafx.scene.paint.Color.web(Palette.TEXT_LABEL));
            curve.setStrokeWidth(2);
            getChildren().add(curve);
            for (int i = 0; i < tenors.length; i++) {
                double px = x.applyAsDouble(tenors[i]), py = y.applyAsDouble(zero[i]);
                curve.getPoints().addAll(px, py);
                javafx.scene.shape.Circle mark = new javafx.scene.shape.Circle(px, py, 2.5, javafx.scene.paint.Color.web(Palette.TEXT_LABEL));
                Tooltip.install(mark, tip(tenorName(tenors[i]) + " zero rate: " + pct2(zero[i])));
                getChildren().add(mark);
            }
            // The lines.
            List<double[]> taken = new ArrayList<>();
            for (Dot dot : dots) {
                double px = x.applyAsDouble(dot.months()), py = y.applyAsDouble(dot.yield());
                javafx.scene.shape.Circle c = new javafx.scene.shape.Circle(px, py, 4.5);
                javafx.scene.paint.Color colour = javafx.scene.paint.Color.web(dot.colour());
                if (dot.hollow()) {
                    c.setFill(javafx.scene.paint.Color.TRANSPARENT);
                    c.setStroke(colour);
                    c.setStrokeWidth(2);
                } else {
                    c.setFill(colour);
                    c.setStroke(javafx.scene.paint.Color.web(Palette.RAISED));
                    c.setStrokeWidth(1.5);
                }
                Tooltip.install(c, tip(dot.tip()));
                getChildren().add(c);
                taken.add(new double[] {px - 6, py - 6, px + 6, py + 6});
            }
            // The bonds' names, beside their dots where they do not collide.
            for (Dot dot : dots) {
                if (dot.name() == null) continue;
                double px = x.applyAsDouble(dot.months()), py = y.applyAsDouble(dot.yield());
                double tw = dot.name().length() * 5.3 + 4, th = 12;
                double[][] tries = {{px + 8, py - th - 1}, {px + 8, py + 1}, {px - 8 - tw, py - th - 1}, {px - 8 - tw, py + 1}};
                for (double[] at : tries) {
                    double[] box = {at[0], at[1], at[0] + tw, at[1] + th};
                    if (box[0] < plotL || box[2] > w - 2 || box[1] < plotT - 4 || box[3] > plotB || overlaps(box, taken)) continue;
                    taken.add(box);
                    put(dot.name(), at[0], at[1], 0, null, wordsIn(Palette.TEXT_LABEL));
                    break;
                }
            }
        }
    }

    /**
     * AT FACE, CARRIED, AND WORTH TODAY (CD6, board 1): three bars on one scale, each stacked by kind in the kinds'
     * colours with its total at its end, and what the book is worth marked across all three as a dashed line.
     */
    static final class DeskBars extends Drawn {
        static final double H = 158, LEFT = 84, RIGHT = 76, TOP = 26, ROW = 42, BAR = 26;
        static final String[] ROWS = {"at face", "carried", "worth today"};

        private double[][] byKind = new double[ROWS.length][0];
        private double worth;
        private java.util.function.DoubleFunction<String> money = v -> "";

        /** The picture, its bars to come from set() (Kept, KP5). */
        DeskBars() {
            super(300, 480, H);
        }

        /** The three bars by kind and what the book is worth: drawn again only when a figure moved. */
        void set(double[][] byKind, double worth, java.util.function.DoubleFunction<String> money) {
            this.money = money;
            if (!moved(byKind, worth)) return;
            this.byKind = byKind;
            this.worth = worth;
            drawAgain();
        }

        @Override void draw(double w) {
            double[] totals = new double[ROWS.length];
            double max = Math.max(worth, 1);
            for (int r = 0; r < ROWS.length; r++) {
                for (double v : byKind[r]) totals[r] += v;
                max = Math.max(max, totals[r]);
            }
            final double plotW = Math.max(40, w - LEFT - RIGHT);
            for (int r = 0; r < ROWS.length; r++) {
                double top = TOP + r * ROW;
                put(ROWS[r], 0, top + 4, LEFT - 8, Pos.CENTER_RIGHT, wordsIn(Palette.TEXT_LABEL));
                double acc = 0;
                for (int k = 0; k < byKind[r].length; k++) {
                    double v = byKind[r][k];
                    if (v <= 0) continue;
                    double x0 = LEFT + acc / max * plotW, x1 = LEFT + (acc + v) / max * plotW;
                    javafx.scene.shape.Rectangle bar = new javafx.scene.shape.Rectangle(x0, top, Math.max(1, x1 - x0 - 1), BAR);
                    bar.setFill(javafx.scene.paint.Color.web(bookKindColour(DebtManager.BOOK_KINDS[k])));
                    bar.setArcWidth(3);
                    bar.setArcHeight(3);
                    Tooltip.install(bar, tip(ROWS[r] + ", " + BOOK_KIND_NAMES[k] + ": " + money.apply(v)));
                    getChildren().add(bar);
                    acc += v;
                }
                put(money.apply(totals[r]), LEFT + acc / max * plotW + 6, top + 3, 0, null, figureIn(Palette.TEXT_HEAD));
            }
            double wx = LEFT + worth / max * plotW;
            stroke(wx, TOP - 8, wx, TOP + ROWS.length * ROW - 10, Palette.TEXT_HEAD, 1, 3, 3);
            put("worth today", Math.max(0, Math.min(w - 80, wx - 40)), 1, 80, Pos.CENTER, wordsIn(Palette.TEXT_LABEL));
        }
    }

    /**
     * ITS PRICE SINCE IT WAS SOLD (CD6, board 2): the price per 100 of face a month, in the money blue, and what
     * the line is carried at per 100, muted and dashed, against a horizontal at 100, the axis in years. Carried creeps
     * to 100 and the price does not.
     */
    static final class PathChart extends Drawn {
        static final double H = 212, LEFT = 40, RIGHT = 16, TOP = 14, FOOT = 26;

        private double[] price = {100}, carried = {100};
        private int firstMonth;

        /** The picture, its two paths to come from set() (Kept, KP5). */
        PathChart() {
            super(300, 440, H);
        }

        /** The price and what is carried, month by month from `firstMonth`: drawn again only when a figure moved. */
        void set(double[] price, double[] carried, int firstMonth) {
            if (!moved(price, carried, firstMonth)) return;
            this.price = price;
            this.carried = carried;
            this.firstMonth = firstMonth;
            drawAgain();
        }

        /** Whether a month carries a tick of this step: January's of the years it counts in, or the months it counts in. */
        private static boolean ticked(int month, int step) {
            int moy = CityCalendar.monthOfYear(month);
            return step <= 12 ? (moy - 1) % step == 0 : moy == 1 && CityCalendar.yearOf(month) % (step / 12) == 0;
        }

        @Override void draw(double w) {
            final double plotL = LEFT, plotR = Math.max(LEFT + 100, w - RIGHT), plotT = TOP, plotB = H - FOOT;
            final int n = price.length;
            double lo = 100, hi = 100;
            for (int i = 0; i < n; i++) {
                lo = Math.min(lo, Math.min(price[i], carried[i]));
                hi = Math.max(hi, Math.max(price[i], carried[i]));
            }
            double pad = Math.max(.5, (hi - lo) * .1);
            double step = niceStep(hi - lo + 2 * pad, 5, .5, 1, 2, 5, 10, 20);
            lo = Math.floor((lo - pad) / step) * step;
            hi = Math.ceil((hi + pad) / step) * step;
            final double bottom = lo, span = hi - lo;
            java.util.function.DoubleUnaryOperator y = v -> plotB - (v - bottom) / span * (plotB - plotT);
            java.util.function.IntToDoubleFunction x = i -> plotL + (n > 1 ? (plotR - plotL) * i / (n - 1) : 0);
            for (double v = lo; v <= hi + 1e-9; v += step) {
                stroke(plotL, y.applyAsDouble(v), plotR, y.applyAsDouble(v), Palette.EDGE, 1);
                put(String.format(step < 1 ? "%.1f" : "%.0f", v), 0, y.applyAsDouble(v) - 7, LEFT - 6, Pos.CENTER_RIGHT, figureIn(Palette.TEXT_MUTED));
            }
            stroke(plotL, plotB, plotR, plotB, Palette.TEXT_SPENT, 1);
            // The axis in years: the smallest step that leaves a label room.
            int every = 1;
            for (int s : new int[] {1, 2, 3, 6, 12, 24, 60, 120}) {
                every = s;
                if ((plotR - plotL) * s / Math.max(1, n - 1) >= 58) break;
            }
            for (int i = 0; i < n; i++) {
                int month = firstMonth + i;
                if (!ticked(month, every)) continue;
                stroke(x.applyAsDouble(i), plotB, x.applyAsDouble(i), plotB + 4, Palette.TEXT_SPENT, 1);
                put(every >= 12 ? String.valueOf(CityCalendar.yearOf(month)) : CityCalendar.formatShort(month),
                        x.applyAsDouble(i) - 28, plotB + 6, 56, Pos.CENTER, wordsIn(Palette.TEXT_MUTED));
            }
            // Par.
            stroke(plotL, y.applyAsDouble(100), plotR, y.applyAsDouble(100), Palette.TEXT_SPENT, 1, 5, 4);
            // Carried under the price, dashed; the price over it, solid.
            polyline(carried, x, y, Palette.TEXT_LABEL, 1.5, true);
            polyline(price, x, y, Palette.MONEY, 2.2, false);
            double lastP = price[n - 1], lastC = carried[n - 1];
            for (double[] end : new double[][] {{lastP, 0}, {lastC, 1}}) {
                javafx.scene.shape.Circle c = new javafx.scene.shape.Circle(plotR, y.applyAsDouble(end[0]), end[1] == 0 ? 3.5 : 3,
                        javafx.scene.paint.Color.web(end[1] == 0 ? Palette.MONEY : Palette.TEXT_LABEL));
                getChildren().add(c);
            }
            // The two end labels go above or below their ends, whichever leaves them clear of both paths (and of each other): the old side first.
            boolean priceAbove = lastP >= lastC;
            final double span2 = plotR - plotL;
            java.util.function.BiPredicate<double[], double[]> clear = (xs, ys) -> {
                for (double px = xs[0]; px <= xs[1]; px += 2) {
                    double at = (px - plotL) / span2 * (n - 1);
                    int i = (int) Math.floor(at);
                    if (i < 0 || i >= n) continue;
                    for (double[] path : new double[][] {price, carried}) {
                        double v = i + 1 < n ? path[i] + (path[i + 1] - path[i]) * (at - i) : path[i];
                        double py = y.applyAsDouble(v);
                        if (py >= ys[0] && py <= ys[1]) return false;
                    }
                }
                return true;
            };
            String priceText = String.format("%.2f", lastP), carriedText = "carried " + String.format("%.2f", lastC);
            double priceW = 7.2 * priceText.length(), carriedW = 7.2 * carriedText.length();
            double carriedY = y.applyAsDouble(lastC), priceY = y.applyAsDouble(lastP);
            boolean carriedUp = !priceAbove;
            double[] carriedBox = {plotR - 6 - carriedW, plotR - 6};
            if (!clear.test(carriedBox, new double[] {carriedY - 15, carriedY - 1}) && clear.test(carriedBox, new double[] {carriedY + 3, carriedY + 17})) carriedUp = false;
            else if (!clear.test(carriedBox, new double[] {carriedY + 3, carriedY + 17}) && clear.test(carriedBox, new double[] {carriedY - 15, carriedY - 1})) carriedUp = true;
            boolean priceUp = priceAbove;
            double[] priceBox = {plotR - 6 - priceW, plotR - 6};
            // Not over the carried label: it takes its side first.
            double carriedTop = carriedUp ? carriedY - 15 : carriedY + 5;
            double priceTop = priceUp ? priceY - 15 : priceY + 5;
            if (Math.abs(carriedTop - priceTop) < 13) priceUp = !priceUp;
            if (!clear.test(priceBox, new double[] {priceUp ? priceY - 15 : priceY + 3, priceUp ? priceY - 1 : priceY + 17})
                    && clear.test(priceBox, new double[] {priceUp ? priceY + 3 : priceY - 15, priceUp ? priceY + 17 : priceY - 1})
                    && Math.abs(carriedTop - (priceUp ? priceY + 5 : priceY - 15)) >= 13) priceUp = !priceUp;
            put(priceText, plotR - 96, priceY + (priceUp ? -15 : 5), 90, Pos.CENTER_RIGHT, figureIn(Palette.TEXT_HEAD));
            put(carriedText, plotR - 96, carriedTop, 90, Pos.CENTER_RIGHT, figureIn(Palette.TEXT_LABEL));
        }

        private void polyline(double[] values, java.util.function.IntToDoubleFunction x, java.util.function.DoubleUnaryOperator y,
                              String colour, double width, boolean dashed) {
            javafx.scene.shape.Polyline line = new javafx.scene.shape.Polyline();
            line.setStroke(javafx.scene.paint.Color.web(colour));
            line.setStrokeWidth(width);
            line.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
            if (dashed) line.getStrokeDashArray().addAll(4.0, 3.0);
            for (int i = 0; i < values.length; i++) line.getPoints().addAll(x.applyAsDouble(i), y.applyAsDouble(values[i]));
            getChildren().add(line);
        }
    }

    /* =====================================================================
       CLOSE IT NOW (CD4, 2026-10-23)

       WHAT IT WAS: a button on each piece's card, "Buy back", that paid the
       piece's whole worth in one press - one price, no say in how much and
       none in what to pay, and a gain figured against the face.

       WHAT IT IS (spec-city-debt.md 6.2 to 6.4, board 3; D31, each CD batch
       ships with its own screen): the card's button opens a page of its own
       for the piece, as The book and Borrow are pages.

         THE TICKET   the face to buy back (everything on offer when the box
                      is empty) and the most to pay per 100 (no limit when
                      it is empty), and under them what the reverse auction
                      makes of it: offered and its cover, taken from each
                      holder, the stop and the average, fair, the price, and
                      the button. Game.quoteBuyback() is the quote and
                      Game.buyBack() the booking, struck on the same city.
         THE OFFERS   a row a slice, the cheapest first, a colour a holder;
                      what the ticket takes filled, the rest outlined as the
                      ghost segments are; the stop and the most to pay drawn.
         THE THREE    against carrying value (the one the books keep),
         COMPARISONS  against face (what the debt-to-GDP measure sees) and
                      over fair (what the auction cost), and the journal.
         THE HONEST   what it stops a month of coupon and what the price
         LINE         borrowed again would cost a month.
         THE CALL     a callable line only: from when, what it costs, the
                      gain or loss against carrying value, what it saves, and
                      Call it (Game.callLine()).

       Every figure is the model's (Buyback.Result, Game.fairValueOf(),
       callCost(), callSaving(), worthCalling(), DebtManager.curveRate()); the
       page prices nothing. The sums it does are the spec's own: a coupon
       scaled to the face taken, a price times a rate over twelve, the
       carrying value less the face. The gain or loss against carrying value
       is green or red since CD6 (Jerus, 2026-10-23: "show green or red",
       over the 0.7.32 spec's B6), as the book's is. The two boxes keep their typing through a month's
       redraw as the ask's does (askBoxDrawn()).

       BB1 (2026-11-09; Jerus, 2026-10-31, CD6-C ★1: "show fair, but when
       click buyback it shows what the actual gain or loss would be cause of
       liquidity or whatever, with option to just buyback part of it or
       something idk."): the book's desk and the line's page stay at fair,
       and this page leads with what the auction would book. The auction pays
       each holder its own ask - the households', the businesses' and the
       world's are over fair, the bank's and dollar paper's holder's are fair
       (D34, D26) - so a line the households hold can read green at fair and
       book a loss here (CD6's render: +D$5.1M at fair, -D$2.1M at the
       auction). WHAT THIS BUYBACK WOULD BOOK is the first card under the
       piece: the gain or loss at the holders' asks, large, the gain at fair
       under it, and a sentence on why they differ - the model's own figures,
       Buyback.Result's gainOnCarrying(), gainAtFair() and overFair(holder).
       The face chips are quick picks of a part of the line (a quarter, a
       half, all on offer): the cheapest offers are taken first, so the less
       of the line the ticket asks for, the less each 100 costs. A line the
       city can call now is never bought back over the call price (CD4-C ★6,
       Buyback.Line.callPer100), which the card says.
       ===================================================================== */

    /** WHAT THIS BUYBACK WOULD BOOK's (i): BB1, CD6-C ★1. */
    static final String CLOSE_BOOKS_INFO = "The auction pays each holder its own ask, so what the books would show is the carrying "
            + "value of the face taken less what the offers taken ask. The book's desk and the line's page show the same "
            + "face at fair, which is what the bank and the holder of dollar paper are paid (D34, D26); the two differ by "
            + "what the holders ask over fair. A smaller face takes the cheaper offers first.";

    /** THE TICKET's (i): the spec's 6.2. */
    static final String CLOSE_INFO = "Closing a piece early is a reverse auction, not one price. Name the face you want "
            + "back and, if you like, the most you will pay for each 100 of it. Every holder but the central bank offers "
            + "what it holds in slices, each at the price where its own buying rule would stop wanting it - never under "
            + "what the piece is worth today. You take the cheapest offers first, up to the face, skipping any dearer "
            + "than your limit, and pay each its own price. The stop is the dearest offer taken; the average is what you "
            + "paid over the face. The central bank's holdings follow the share it aims to hold and are not for sale (D18). It is "
            + "paid in cash: the treasury does not borrow to buy its own paper back.";

    /** THE OFFERS' (i). */
    static final String OFFERS_INFO = "Each bar is one slice a holder offers: its length is the slice's face, the number "
            + "at the left its price for each 100 of face. Filled is what your ticket takes; outlined is offered and "
            + "left. Fair is what the piece is worth today, and nobody offers under it. The stop is the dearest offer "
            + "taken; the most to pay is your limit, and nothing over it is taken.";

    /** THE THREE COMPARISONS' (i): the spec's 6.3. */
    static final String COMPARE_INFO = "One buyback, read three ways. Against carrying value is the figure the books keep, "
            + "the statement's Gain (loss) on debt retired: what the face taken is carried at, less what it cost. Against "
            + "face is what the debt-to-GDP measure sees: the face that comes off, less the cash that goes. Over fair is "
            + "what the auction cost: what you paid over what the same face is worth today. The journal is the entry the "
            + "first of them books. A buyback at fair moves nothing in present value; it changes when the city pays and "
            + "what its measures say.";

    /** THE CALL's (i): the spec's 6.4 and D22 to D24. */
    static final String CALL_INFO = "From its first call date the city can pay every holder 100 for each 100 of face, "
            + "whole, and close the line - the right it paid for in the coupon when it sold it. The cash goes at once to "
            + "every holder, the central bank's too. The gain or loss is the line's carrying value less the face. It is "
            + "worth calling when the present value it saves passes " + pc(CallTree.WORTH_CALLING) + " of the face.";

    /** The colour a holder has on the Close it now page: the same as on the card's holders bar. */
    static String holderColour(Buyback.Holder holder) {
        return switch (holder) {
            case HOUSEHOLDS -> Palette.PEOPLE;
            case BANK       -> Palette.MONEY;
            case FIRMS      -> Palette.BUSINESS_DARK;
            case WORLD      -> Palette.BUILDING_DARK;
            case UNSETTLED  -> Palette.WARN;
        };
    }

    /** ...and its name. */
    static String holderName(Buyback.Holder holder) {
        return switch (holder) {
            case HOUSEHOLDS -> "households";
            case BANK       -> "the bank";
            case FIRMS      -> "the businesses";
            case WORLD      -> "the world";
            case UNSETTLED  -> "the cancelled sale";
        };
    }

    /** A most-to-pay typed: dollars for each 100 of face, "98.5" (a comma may stand for the point); NaN when it is not a number above nothing and under a thousand. Pure. */
    static double perHundredFromWords(String typed) {
        if (typed == null || typed.isBlank()) return Double.NaN;
        try {
            double v = Double.parseDouble(typed.trim().replace(',', '.'));
            return v > 0 && v < 1000 ? v : Double.NaN;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    /** A term of this many months in words, as the honest line names the rate: "6-month", "10-year", "7.5-year". Pure. */
    static String termWords(int months) {
        if (months < 24) return Math.max(1, months) + "-month";
        return (months % 12 == 0 ? String.valueOf(months / 12) : String.format("%.1f", months / 12.0)) + "-year";
    }

    /** Close it now on a piece (UX22): the book with this line's ticket open, which is where a line is closed now; the ticket's two boxes empty (everything on offer, no limit). */
    void openClose(Debt debt) { openLine(debt); }

    /** Selects the same buyback ticket without opening a page: the console's other door (UX14). */
    void prepareClose(Debt debt) {
        closing = debt;
        closeFaceText = "";
        closeMaxText = "";
    }

    /** One of the two boxes set to this, or emptied, and the page drawn on it. */
    private void setCloseBox(int which, String text) {
        setCloseBox(which, text, this::showFinanceMenu);
    }

    private void setCloseBox(int which, String text, Runnable redraw) {
        javafx.scene.control.TextField box = which == 1 ? closeFaceField : closeMaxField;
        if (which == 1) closeFaceText = text;
        else            closeMaxText = text;
        // Kept (KP5): a chip sets the box under the focus - a kept draw never sets a field that has it (Kept.text) - and the
        // caret goes to the end of what it says, as the refocus of the page rebuilt did.
        if (box != null && !text.equals(box.getText())) {
            box.setText(text);
            box.positionCaret(text.length());
        }
        closeFaceField = null;
        closeMaxField = null;
        redraw.run();
    }

    /**
     * One of the Close it now page's boxes (1 the face, 2 the most to pay):
     * the house's search box, its text kept on the screen as it is typed so a
     * month's redraw puts it back, and the focus with it. Enter draws the
     * page on what is typed; so does leaving the box, once the leaving is
     * over (UserInterface.redrawSoon()), if the text changed.
     */
    private javafx.scene.control.TextField closeBox(int which, String prompt) {
        return closeBox(which, prompt, this::showFinanceMenu);
    }

    private javafx.scene.control.TextField closeBox(int which, String prompt, Runnable redraw) {
        String shown = which == 1 ? closeFaceText : closeMaxText;
        javafx.scene.control.TextField box = searchBox(shown, prompt, 260, typed -> {
            if (which == 1) closeFaceText = typed;
            else            closeMaxText = typed;
        }, null);
        Kept.give(box.onActionProperty(), e -> redraw.run());
        // Kept (KP5): the box is the one the last draw made, so the focus listener is added once and reads at its firing what the
        // page was last drawn on, which each draw puts in the box's properties.
        box.getProperties().put(CLOSE_SHOWN, shown);
        if (Kept.isNew(box)) {
            box.focusedProperty().addListener((o, was, now) -> {
                if (now) return;
                javafx.application.Platform.runLater(() -> {
                    Object drawnOn = box.getProperties().get(CLOSE_SHOWN);
                    if (box.getScene() != null && !box.isFocused() && !(box.getText() == null ? "" : box.getText()).equals(drawnOn)) {
                        ui.redrawSoon();
                    }
                });
            });
        }
        if (closeTyping == which) {
            closeTyping = 0;
            javafx.application.Platform.runLater(() -> {
                // A kept box keeps the focus across a redraw: it is never refocused when it has it, nor its caret moved.
                if (box.isFocused()) return;
                box.requestFocus();
                box.positionCaret(box.getText().length());
            });
        }
        if (which == 1) closeFaceField = box;
        else            closeMaxField = box;
        return box;
    }

    /** The key a Close it now box keeps the text the page was last drawn on under, for its focus listener (closeBox()). */
    private static final String CLOSE_SHOWN = "finances.closeShown";

    /** A face as a box takes it back: whole dollars with commas ("1,250,000,000"), so a chip that fills the box says it exactly. */
    static String boxAmount(double thousands) {
        return String.format("%,.0f", Money.toDollars(thousands));
    }

    /** A face as a box takes it back, rounded down to the whole dollar: what the cash pays must not be asked a dollar over (the cash chip's, UX22). */
    static String boxAmountDown(double thousands) {
        return String.format("%,.0f", Math.floor(Money.toDollars(thousands)));
    }

    /**
     * What this buyback costs the commercial bank, in a line (ASH3, Ashbourne finding 13): the loss (or the gain) on the slices it gives up, struck
     * against what its book carries them at, and its capital ratio before and after (Game.bankBuybackGain(), Game.bankRatioAfterBuyback()).
     */
    String bankBuybackWords(Game g, Debt debt, Buyback.Result q) {
        double gain = g.bankBuybackGain(debt, q);
        String what = Money.nothing(gain) ? "no gain or loss on what it carries"
                : (gain < 0 ? "a loss of " + d(-gain) : "a gain of " + d(gain)) + " on what it carries";
        return "The commercial bank gives up " + d(q.bankFace()) + " of it: " + what + ", "
                + PolicyScreen.capitalFromTo(g.getBank().bindingRatio(), g.bankRatioAfterBuyback(debt, q));
    }

    /**
     * Why the gain at the holders' asks is not the gain at fair, in a sentence (BB1, CD6-C ★1), from the quote's own figures:
     * the offers taken are at fair, so the two agree (the over-fair figure rounds to no money, as gainOf() holds it), or the
     * holders ask this much over fair, the one that asks the most named with its amount.
     */
    String whyTheyDiffer(Buyback.Result q) {
        if (q.cancelledFace() > 0) return "The quote returns " + d(q.cancelledCash())
                + " of original proceeds to cancel the unpaid sale and buys the paid holdings at their holders' offers.";
        if (q.overFair() < BRIDGE_NOTHING) return "The offers taken are at fair, so the two agree.";
        Buyback.Holder most = null;
        for (Buyback.Holder h : Buyback.Holder.values()) if (most == null || q.overFair(h) > q.overFair(most)) most = h;
        return "The holders ask " + d(q.overFair()) + " over fair for this face - " + holderName(most) + " the most, "
                + d(q.overFair(most)) + " of it. That is the difference between the two.";
    }

    /**
     * Why a ticket takes nothing, in a sentence (null when it takes something):
     * nothing on offer, nothing asked, a sale not yet settled that can only go
     * whole, or a limit under the cheapest offer.
     */
    String closeWhyNot(Buyback.Result q, Debt debt, double offerable, double asked, double typedMax) {
        if (q.takenFace() > 0) return null;
        if (!(offerable > 0)) {
            return "The central bank holds all of this piece and does not sell (D18): there is nothing to buy back.";
        }
        if (!(asked > 0)) return "Nothing is asked for: type a face, or clear the box for everything on offer.";
        if (q.ladder().isEmpty()) {
            if (debt.unsettledFace() > 0 || debt.getSettleDue() > 0) {
                return "This piece was sold lately and its buyers have not paid for it yet, so it can be bought back "
                        + "whole or not at all" + (debt.centralBankPrincipal() > 0
                        ? ", and the central bank holds part of it, which does not sell (D18)."
                        : ": ask for everything on offer.");
            }
            return "No holder offers any of it.";
        }
        if (!Double.isNaN(typedMax)) {
            return String.format("No holder offers anything at or under %.3f for each 100: the cheapest offer is %.3f. "
                    + "Raise the most to pay, or clear it.", typedMax, q.ladder().get(0).per100());
        }
        return "Nothing is taken.";
    }

    /**
     * The buyback form on its own surface (the Close it now page of CD4 until UX22; the console's since UX14): one piece's ticket, its
     * offers, the three comparisons and the journal, the honest line and, on a callable line, the call. The book's ticket (ticketCard())
     * is the page's own form of it; this one is drawn over the map, and its choices and bookings redraw that surface.
     */
    void closePage(VBox page, Runnable redraw, Runnable booked, boolean narrow) {
        closePage(page, redraw, debt -> booked.run(), narrow, narrow ? PanelPieces.CARD_WIDE - 30 : 560);
    }

    private void closePage(VBox page, Runnable redraw, java.util.function.Consumer<Debt> booked, boolean narrow, double callWidth) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        Debt debt = closing;
        int month = g.getMonth();
        int due = debt.getMaturityMonth();
        double principal = debt.getOustandingPrincipal();
        double offerable = g.buybackOfferable(debt);
        double cash = g.getCash();

        // The ticket as typed: an empty box is everything on offer, and no limit; one that cannot be read is said, and read as empty.
        double typedFace = closeFaceText.isBlank() ? Double.NaN : askFromWords(closeFaceText);
        boolean faceUnread = !closeFaceText.isBlank() && Double.isNaN(typedFace);
        final double face = Double.isNaN(typedFace) ? offerable : typedFace;
        double maxRead = closeMaxText.isBlank() ? Double.NaN : perHundredFromWords(closeMaxText);
        boolean maxUnread = !closeMaxText.isBlank() && Double.isNaN(maxRead);
        final double typedMax = maxRead;
        Buyback.Result q = g.quoteBuyback(debt, face, typedMax);
        double asked = Math.min(Math.max(0, face), offerable);
        boolean taken = q.takenFace() > 0 && q.paid() > 0;

        // ----- the piece -----
        // Kept (KP5): each part of the page is a scope of its own, and what comes and goes within a part is a scope each.
        String colour = instrumentColour(debt.getType());
        page.getChildren().add(Kept.scope("piece", () -> {
            Label name = wordsStyled(pieceName(debt), Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            HBox head = Kept.row(Palette.GAP, tag(pieceTag(debt), colour), name, gap,
                    figure(CityCalendar.formatShort(due) + " · " + CityCalendar.until(month, due), Palette.SIZE_LABEL + 1,
                            urgency(due - month)));
            head.setAlignment(Pos.CENTER_LEFT);
            // What is owed, carried and worth, and the coupon, are the head's now (UX11): here the price, which is not.
            Node facts = muted(String.format("%.3f for each 100 of face today", ledger.priceOfPar(debt)));
            Node held = holdersBar(debt);
            Node central = Kept.scope("central", () -> debt.isForeign()
                    ? muted(upFirst(paperWord(debt.getMoney())) + ": the world holds all of it, and offers every slice at fair (D26).")
                    : debt.centralBankPrincipal() > 0
                    ? muted("The central bank holds " + d(debt.centralBankPrincipal()) + " of it and does not sell (D18): "
                            + d(offerable) + " is on offer.")
                    : null);
            // The way back is the path line's (UX11): the line's page when Close it now was opened from there (CD6), else the book.
            return card(head, facts, held, central);
        }));

        // ----- what it would book (BB1, CD6-C ★1) -----
        // The lead: the gain or loss at the holders' asks, which is what the books show, and the desk's at fair beside it.
        page.getChildren().add(Kept.scope("books", () -> {
            VBox books = card(caption("WHAT THIS BUYBACK WOULD BOOK", CLOSE_BOOKS_INFO, hint("the auction's, at the holders' asks")));
            if (!taken) {
                books.getChildren().add(Kept.scope("books none", () -> muted("Nothing to book: the ticket takes nothing, and says why below.")));
                return books;
            }
            books.getChildren().add(Kept.scope("books taken", () -> {
                Gain atAsks = gainOf(q.gainOnCarrying(), q.gainOnCarryingShare());
                List<Node> lines = new ArrayList<>(List.of(
                        cardLine("At the holders' asks · what the books would show", atAsks.both(), atAsks.tone(), Palette.SIZE_BODY + 5.0),
                        gainLine("At fair · what the book's desk shows", gainOf(q.gainAtFair(), q.gainAtFairShare()), null)));
                // What it costs the commercial bank (ASH3, Ashbourne finding 13): its loss or gain on the slices it gives up, and its capital after.
                if (q.bankFace() > 0) {
                    lines.add(Kept.scope("books bank", () -> words(bankBuybackWords(g, debt, q), Palette.SIZE_LABEL, Palette.TEXT_BODY)));
                }
                lines.add(words(whyTheyDiffer(q), Palette.SIZE_LABEL, Palette.TEXT_BODY));
                VBox body = Kept.column(6, lines.toArray(new Node[0]));
                if (q.overFair() >= BRIDGE_NOTHING) {
                    body.getChildren().add(Kept.scope("books why", () -> muted("Each holder offers at the price where its own rule would stop wanting "
                            + "the paper: the households and the businesses hold the city's paper for its spread over the deposit rate, the world for "
                            + "its excess return, so they ask more than fair; the bank sells at fair (D34). A smaller face takes the cheaper offers first.")));
                }
                if (g.canCall(debt)) {
                    body.getChildren().add(Kept.scope("books call", () -> muted("It can be called now, so no holder asks more than the call price: "
                            + String.format("%.0f", CallTree.CALL_PRICE) + " for each 100 of face.")));
                }
                return body;
            }));
            return books;
        }));

        // ----- the ticket -----
        VBox ticket = card(caption("THE TICKET", CLOSE_INFO, hint("a reverse auction, struck on the city as it stands")));
        ticket.getChildren().add(caption("HOW MUCH FACE TO BUY BACK · ALL OF IT OR PART", null));
        // The quick picks (BB1, CD6-C ★1): a quarter, a half, all on offer; the one the box holds is underlined.
        String typedBox = closeFaceText.trim();
        javafx.scene.layout.FlowPane faceRow = Kept.flow(Palette.GAP, 6);
        HBox faceBox = Kept.row(Palette.GAP, closeBox(1, "everything on offer: " + d(offerable), redraw),
                words("Enter sets it", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        faceBox.setAlignment(Pos.CENTER_LEFT);
        faceRow.getChildren().addAll(faceBox,
                stepChip("a quarter", () -> setCloseBox(1, boxAmount(offerable / 4), redraw), false, typedBox.equals(boxAmount(offerable / 4))),
                stepChip("a half", () -> setCloseBox(1, boxAmount(offerable / 2), redraw), false, typedBox.equals(boxAmount(offerable / 2))),
                stepChip("all on offer", () -> setCloseBox(1, "", redraw), true, closeFaceText.isBlank()));
        ticket.getChildren().add(faceRow);
        ticket.getChildren().add(muted("The cheapest offers are taken first, so the less of the line you ask for, the less each 100 costs; "
                + "the figures below follow the face."));
        // The default, in words: everything on offer is the principal less the central bank's face, which does not sell (D18).
        ticket.getChildren().add(muted(debt.isForeign()
                ? "Everything on offer is " + d(offerable) + ": " + paperWord(debt.getMoney()) + " is the world's alone (D26)."
                : "Everything on offer is " + d(offerable) + ": the principal less the central bank's face - the central bank does not sell (D18)."));
        if (faceUnread) {
            ticket.getChildren().add(Kept.scope("face unread", () -> words("“" + closeFaceText.trim() + "” is not an amount: digits, then k, M, B or T - "
                    + "500M, 2.5B, 12,000,000. Everything on offer is asked for instead.", Palette.SIZE_LABEL, Palette.BAD)));
        } else if (!Double.isNaN(typedFace) && typedFace > offerable + .5) {
            ticket.getChildren().add(Kept.scope("face over", () -> muted("Only " + d(offerable) + " is on offer; that is what the ticket asks for.")));
        }
        ticket.getChildren().add(caption("THE MOST TO PAY, FOR EACH 100 OF FACE", null));
        javafx.scene.layout.FlowPane maxChips = Kept.flow(6, 6);
        maxChips.getChildren().add(stepChip("no limit", () -> setCloseBox(2, "", redraw), true));
        HBox maxRow = Kept.row(Palette.GAP, closeBox(2, "no limit · type 98.5", redraw),
                words("Enter sets it", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        maxRow.setAlignment(Pos.CENTER_LEFT);
        ticket.getChildren().addAll(maxRow, maxChips);
        if (maxUnread) {
            ticket.getChildren().add(Kept.scope("max unread", () -> words("“" + closeMaxText.trim() + "” is not a price: dollars for each 100 of face, "
                    + "98.5. There is no limit instead.", Palette.SIZE_LABEL, Palette.BAD)));
        }

        VBox result = Kept.column(6);
        result.getChildren().add(caption("WHAT IT BUYS", null));
        result.getChildren().add(cardLine("Face available to close", d(q.offeredFace())
                + (asked > 0 && q.offeredFace() > 0 ? " · " + Formats.times(q.cover()) + " the face asked" : ""),
                q.offeredFace() > 0 ? null : Palette.TEXT_MUTED));
        for (Buyback.Holder h : Buyback.Holder.values()) {
            double hf = switch (h) {
                case BANK -> q.bankFace();
                case HOUSEHOLDS -> q.householdFace();
                case FIRMS -> q.firmFace();
                case WORLD -> q.worldFace();
                case UNSETTLED -> q.cancelledFace();
            };
            double hp = switch (h) {
                case BANK -> q.bankPaid();
                case HOUSEHOLDS -> q.householdPaid();
                case FIRMS -> q.firmPaid();
                case WORLD -> q.worldPaid();
                case UNSETTLED -> q.cancelledCash();
            };
            if (hf > 0) result.getChildren().add(Kept.scope(h, () -> takenLine(holderName(h), holderColour(h), hf, hp)));
        }
        if (taken) {
            result.getChildren().add(Kept.scope("stop", () -> cardLine("The stop · the average, for each 100",
                    String.format("%.3f · %.3f", q.stopPer100(), q.averagePer100()), null)));
        }
        if (q.fairPer100() > 0) result.getChildren().add(Kept.scope("fair", () -> cardLine("Fair, for each 100", String.format("%.3f", q.fairPer100()), null)));
        result.getChildren().add(cardLine("The price", taken ? d(q.paid()) : "nothing", taken ? Palette.TEXT_HEAD : Palette.TEXT_MUTED));
        result.getChildren().add(cardLine("In the treasury", d(cash), null));

        String why = closeWhyNot(q, debt, offerable, asked, typedMax);
        boolean afford = q.paid() <= cash;
        Button buy = Kept.of(Button.class, Button::new);
        buy.setText(taken ? "Buy back " + d(q.takenFace()) + " · pay " + d(q.paid()) : "Buy back");
        buy.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(buy.disableProperty(), !taken || !afford);
        buy.setStyle(taken && afford ? "-fx-background-color: " + Palette.CONFIRM + "; -fx-text-fill: white;" : "");
        Kept.give(buy.onActionProperty(), e -> {
            ui.game.buyBack(debt, face, typedMax);
            // A freshly built page: retiring paper moves the rate, so every other card's price is now stale.
            booked.accept(debt);
        });
        ticket.getChildren().add(result);
        if (why != null) {
            ticket.getChildren().add(Kept.scope("why", () -> words(why, Palette.SIZE_LABEL, Palette.BAD_SOFT)));
        } else if (!afford) {
            ticket.getChildren().add(Kept.scope("afford", () -> words("The treasury has " + d(cash) + "; this costs " + d(q.paid())
                    + ". A buyback is paid in cash, never by borrowing: ask for less, or limit the price.",
                    Palette.SIZE_LABEL, Palette.BAD_SOFT)));
        }
        ticket.getChildren().add(buy);
        page.getChildren().add(ticket);

        // ----- the offers -----
        page.getChildren().add(Kept.scope("offers", () -> {
            VBox offers = card(caption("THE OFFERS", OFFERS_INFO, hint("cheapest first, a bar a slice")));
            if (q.ladder().isEmpty()) {
                offers.getChildren().add(Kept.scope("none", () -> muted("No offers to draw: the ticket takes none.")));
            } else {
                // Kept (KP5): the picture is the one the last draw made, told the quote.
                BuybackLadder ladder = Kept.of(BuybackLadder.class, BuybackLadder::new);
                ladder.set(q, typedMax, this::d);
                offers.getChildren().add(ladder);
                offers.getChildren().add(keyRow(swatch(holderColour(Buyback.Holder.BANK), "the bank", false),
                        swatch(holderColour(Buyback.Holder.HOUSEHOLDS), "households", false),
                        swatch(holderColour(Buyback.Holder.FIRMS), "the businesses", false),
                        swatch(holderColour(Buyback.Holder.WORLD), "the world", false),
                        swatch(holderColour(Buyback.Holder.UNSETTLED), "the cancelled sale", false),
                        swatch(Palette.TEXT_MUTED, "offered and not taken, outlined", true)));
            }
            return offers;
        }));

        // ----- the three comparisons, and the journal -----
        if (taken) {
            VBox compare = Kept.scope("compare", () -> card(caption("THE THREE COMPARISONS", COMPARE_INFO),
                    gainLine("Against carrying value · the statement's Gain (loss) on debt retired", gainOf(q.gainOnCarrying(), q.gainOnCarryingShare()), null),
                    cardLine("Against face · what the debt-to-GDP measure sees", signedD(q.gainOnFace()), null),
                    cardLine("Over fair · what the auction cost", d(q.overFair()), null)));
            double sideways = q.unamortisedTaken();
            double gain = q.gainOnCarrying();
            VBox journal = Kept.scope("journal", () -> card(caption("THE JOURNAL", null, hint("what the first of them books")),
                    cardLine("Dr  City paper payable", d(q.takenFace()), null),
                    sideways > Money.NOTHING ? cardLine("Dr  Unamortised premium", d(sideways), null)
                                  : cardLine("Cr  Unamortised discount", d(Math.max(0, -sideways)), null),
                    cardLine("Cr  Cash", d(q.paid()), null),
                    gain >= 0 ? cardLine("Cr  Gain on debt retired", d(gain), null)
                              : cardLine("Dr  Loss on debt retired", d(-gain), null)));
            page.getChildren().add(narrow ? PanelPieces.cards(true, 2, List.of(compare, journal)) : pair(compare, journal));

            // ----- the honest line -----
            String honest = honestSentence(debt, q);
            page.getChildren().add(Kept.scope("honest", () -> card(caption("THE HONEST LINE", null),
                    words(honest, Palette.SIZE_BODY + 1, Palette.TEXT_BODY),
                    muted("A buyback at fair moves nothing in present value; it changes when the city pays and what the "
                            + "measures say. This page says both."))));
        }

        // ----- the call -----
        if (debt instanceof LongTermBond bond && bond.isCallable()) page.getChildren().add(Kept.scope("call", () -> callCard(bond, () -> booked.accept(null), callWidth)));
    }

    /** One holder's line on the ticket: its swatch and name, what was taken from it, and what it is paid. */
    HBox takenLine(String who, String colour, double face, double paid) {
        HBox name = keySwatch(colour, "Taken from " + who);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP, name, gap, figure(d(face) + " for " + d(paid), Palette.SIZE_BODY, Palette.TEXT_BODY));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * THE CALL (spec-city-debt.md 6.4, D22 to D24), on a callable line's
     * page: from when it can be called, what it costs, the gain or loss
     * against carrying value (carrying less the face), what it saves in
     * present value and whether that passes the rule, and Call it.
     */
    VBox callCard(LongTermBond bond) {
        return callCard(bond, () -> open("The book", null, null), 560);
    }

    private VBox callCard(LongTermBond bond, Runnable booked, double infoWidth) {
        Game g = ui.game;
        int month = g.getMonth();
        int first = bond.getFirstCallMonth();
        boolean now = bond.isCallableNow(month);
        double cash = g.getCash();
        double cost = g.callCost(bond);
        double carried = bond.getCarryingValue();
        double saving = g.callSaving(bond);
        boolean worth = g.worthCalling(bond);

        VBox card = card(caption("THE CALL", CALL_INFO));
        card.getChildren().add(words(String.format("Callable at %.0f from %s", CallTree.CALL_PRICE, CityCalendar.format(first))
                + (now ? "." : " - not yet callable: " + CityCalendar.until(month, first) + "."),
                Palette.SIZE_BODY + 1, Palette.TEXT_BODY));
        card.getChildren().add(cardLine("What the call costs · every holder paid in full", d(cost), null));
        card.getChildren().add(gainLine("Gain (loss) against carrying value · " + d(carried) + " carried, less the face",
                gainOf(g.callGain(bond), Double.NaN), null));
        card.getChildren().add(cardLine("What calling saves, in present value", signedD(saving), null));
        card.getChildren().add(worth
                ? infoLine("Worth calling: it saves " + d(saving) + ", over " + pc(CallTree.WORTH_CALLING) + " of the face.",
                        WORTH_CALLING_INFO, true, Palette.SIZE_BODY + 1, Palette.TEXT_BODY, infoWidth)
                : infoLine("Not worth calling yet: the saving is under " + pc(CallTree.WORTH_CALLING) + " of the face.",
                        WORTH_CALLING_INFO, true, Palette.SIZE_LABEL, Palette.TEXT_MUTED, infoWidth));

        boolean can = g.canCall(bond);
        boolean afford = cost <= cash;
        Button call = Kept.of(Button.class, Button::new);
        call.setText(can ? "Call it · pay " + d(cost) : "Call it");
        call.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(call.disableProperty(), !can || !afford);
        call.setStyle(can && afford ? "-fx-background-color: " + Palette.CONFIRM + "; -fx-text-fill: white;" : "");
        Kept.give(call.onActionProperty(), e -> {
            ui.game.callLine(bond);
            booked.run();
        });
        String why = !now ? "It cannot be called until " + CityCalendar.format(first) + "."
                : bond.unsettledFace() > 0 || bond.getSettleDue() > 0
                ? "This line was sold lately and its buyers have not paid for it yet: it can be called once they have."
                : !can ? "This line cannot be called now."
                : !afford ? "The treasury has " + d(cash) + "; the call costs " + d(cost)
                        + ". A call is paid in cash, never by borrowing."
                : null;
        if (why != null) card.getChildren().add(Kept.scope("why", () -> words(why, Palette.SIZE_LABEL, Palette.BAD_SOFT)));
        card.getChildren().add(call);
        return card;
    }

    /**
     * The reverse auction's offers, drawn (board 3): a row a slice, the
     * cheapest first, the price for each 100 at the left and the slice's face
     * after its bar; a colour a holder, the slice outlined and faintly filled
     * as a ghost segment is, and filled where the ticket takes it (the last
     * one taken in part). Three dashed lines across the plot: fair at the top
     * (nobody offers under it), the stop under the dearest slice taken, and
     * the most to pay between the last slice at or under it and the first
     * over; the last two named at the right. A fixed row height and the
     * card's width: it is drawn again when it is given another.
     */
    static final class BuybackLadder extends javafx.scene.layout.Pane {
        /** The margins, in pixels: the prices at the left; at the right the room for a slice's face (FACE_ROOM) and for the marks' names (MARKS). */
        static final double LEFT = 74, FACE_ROOM = 76, MARKS = 134, TOP = 26, FOOT = 10, FIRST_W = 720, LEAST_W = 440;

        private Buyback.Result q = Buyback.Result.none(0);
        private double maxPer100 = Double.NaN;
        private java.util.function.DoubleFunction<String> money = v -> "";
        /** A row's pitch, and the width it is drawn at now (0 before the first). */
        private double row = 18;
        private double drawnAt;
        /** Whether it has been told a quote (Kept, KP5). */
        private boolean told;
        /** What the picture on show was drawn from: only a quote that reads differently draws it again (FB2, KL1). */
        private Reading drawn;

        /** The finest a length is drawn at, in pixels: a bar a fraction of a quarter pixel different is the same bar. */
        static final double PIXEL_QUANTUM = .25;

        /**
         * One slice as the picture reads it: who offers it, the price and the face as they are written, the bar's length and the solid
         * part's (-1: none of it is taken) at PIXEL_QUANTUM, and the tooltip's words.
         */
        record Slice(Buyback.Holder holder, String price, String face, double length, double solid, String tip) { }

        /**
         * Everything draw() reads of a quote at a width, at the resolution it is drawn at: the slices, the fair price as written, the
         * last slice taken and the stop's name, the last slice at or under the most to pay and the line's name.
         */
        record Reading(List<Slice> slices, String fair, int lastTaken, String stop, int lastWithin, String most) { }

        /** The picture, its offers to come from set() (Kept, KP5: a kept ladder is told each month's quote and draws again only where it moved). */
        BuybackLadder() { }

        /** The quote to draw and the most to pay: drawn again, and its height set to its slices, only when what they read of it moved. */
        void set(Buyback.Result q, double maxPer100, java.util.function.DoubleFunction<String> money) {
            this.money = money;
            double at = drawnAt > 0 ? drawnAt : FIRST_W;
            boolean alike = told && reading(q, maxPer100, at).equals(drawn);
            // The newest quote is the one a draw at another width reads; what was last drawn is what the next is compared with.
            this.q = q;
            this.maxPer100 = maxPer100;
            if (alike) return;
            told = true;
            int n = q.ladder().size();
            this.row = n > 24 ? 13 : 18;
            double h = TOP + n * row + FOOT;
            setMinSize(LEAST_W, h);
            Pieces.prefSize(this, FIRST_W, h);
            setMaxSize(Double.MAX_VALUE, h);
            draw(at);
        }

        /**
         * A length at the picture's resolution. WHY (FB2, KL1): the picture was kept while two quotes compared bit for bit, so a holder's
         * face that moved by 1e-8 of itself (18,935 of 1.3265e12 in months 2 and 6 of GW1's city, with nothing typed) drew the ladder
         * again as the same picture: a face is written to the unit and a bar is a few hundred pixels long. What it does not show it
         * does not read, and a kept ladder and one built new, told the same quote, read the same.
         */
        private static double snap(double pixels) {
            return Math.round(pixels / PIXEL_QUANTUM) * PIXEL_QUANTUM;
        }

        /** What a quote reads as at a width: the figures draw() puts on the picture, as written and at pixel resolution. */
        private Reading reading(Buyback.Result q, double maxPer100, double w) {
            List<Buyback.Offer> ladder = q.ladder();
            int n = ladder.size();
            double biggest = 0;
            for (Buyback.Offer o : ladder) biggest = Math.max(biggest, o.face());
            final double barMax = Math.max(60, w - LEFT - FACE_ROOM - MARKS);
            List<Slice> slices = new ArrayList<>(n);
            int lastTaken = -1, lastWithin = -1;
            double left = q.takenFace();
            for (int i = 0; i < n; i++) {
                Buyback.Offer o = ladder.get(i);
                double took = Math.min(o.face(), Math.max(0, left));
                left -= took;
                if (took > 0) lastTaken = i;
                if (Double.isNaN(maxPer100) || o.per100() <= maxPer100) lastWithin = i;
                String price = String.format("%.3f", o.per100()), face = money.apply(o.face());
                String tip = holderName(o.holder()) + " offers " + face + " at " + price
                        + " for each 100" + (took > 0 ? "; " + money.apply(took) + " of it is taken." : "; none of it is taken.");
                slices.add(new Slice(o.holder(), price, face, snap(biggest > 0 ? barMax * o.face() / biggest : 0),
                        took > 0 ? Math.max(2, snap(biggest > 0 ? barMax * took / biggest : 0)) : -1, tip));
            }
            return new Reading(slices, String.format("fair %.3f", q.fairPer100()), lastTaken,
                    lastTaken >= 0 ? String.format("stop %.3f", ladder.get(lastTaken).per100()) : null, lastWithin,
                    Double.isNaN(maxPer100) ? null : String.format("most to pay %.3f", maxPer100));
        }

        @Override protected void layoutChildren() {
            double w = Math.max(LEAST_W, getWidth());
            if (Math.abs(w - drawnAt) > .5) draw(w);
            super.layoutChildren();
        }

        /** The ladder at a width: everything in it, drawn again from the quote. */
        private void draw(double w) {
            drawnAt = w;
            getChildren().clear();
            final Reading read = reading(q, maxPer100, w);
            drawn = read;
            int n = read.slices().size();
            final double plotRight = w - MARKS;
            double barH = Math.max(6, row - 5);

            for (int i = 0; i < n; i++) {
                Slice s = read.slices().get(i);
                double y = TOP + i * row;
                String colour = holderColour(s.holder());

                // The whole slice as a ghost; what the ticket takes of it, solid over it.
                javafx.scene.shape.Rectangle ghost = new javafx.scene.shape.Rectangle(LEFT, y + 2.5, Math.max(2, s.length()), barH);
                ghost.setFill(javafx.scene.paint.Color.web(colour, .25));
                ghost.setStroke(javafx.scene.paint.Color.web(colour));
                ghost.setArcWidth(4);
                ghost.setArcHeight(4);
                Tooltip tip = new Tooltip(s.tip());
                tip.setShowDelay(Duration.millis(150));
                Tooltip.install(ghost, tip);
                getChildren().add(ghost);
                if (s.solid() >= 0) {
                    javafx.scene.shape.Rectangle solid = new javafx.scene.shape.Rectangle(LEFT, y + 2.5, s.solid(), barH);
                    solid.setFill(javafx.scene.paint.Color.web(colour));
                    solid.setArcWidth(4);
                    solid.setArcHeight(4);
                    Tooltip.install(solid, tip);
                    getChildren().add(solid);
                }
                label(s.price(), LEFT - 8, y + (row - 12) / 2, javafx.geometry.Pos.CENTER_RIGHT, LEFT - 10,
                        s.solid() >= 0 ? Palette.TEXT_HEAD : Palette.TEXT_MUTED);
                label(s.face(), LEFT + s.length() + 6, y + (row - 12) / 2, javafx.geometry.Pos.CENTER_LEFT, FACE_ROOM - 6,
                        Palette.TEXT_MUTED);
            }

            // Fair, at the top: every offer is at or over it.
            horizontal(TOP, plotRight, Palette.TEXT_MUTED);
            label(read.fair(), plotRight + 8, TOP - 15, javafx.geometry.Pos.CENTER_LEFT, MARKS - 8, Palette.TEXT_LABEL);
            label("price for each 100 of face", LEFT - 8, 2, javafx.geometry.Pos.CENTER_LEFT, 200, Palette.TEXT_MUTED);

            // The stop, under the dearest slice taken: the name above its line, in the right-hand room.
            if (read.lastTaken() >= 0) {
                double y = TOP + (read.lastTaken() + 1) * row;
                horizontal(y, plotRight, Palette.WARN);
                label(read.stop(), plotRight + 8, y - 14, javafx.geometry.Pos.CENTER_LEFT, MARKS - 8, Palette.WARN);
            }
            // The most to pay, between the last slice at or under it and the first over: its name below the line.
            if (read.most() != null) {
                double y = TOP + (read.lastWithin() + 1) * row;
                horizontal(y, plotRight, Palette.BAD);
                label(read.most(), plotRight + 8, y + 1, javafx.geometry.Pos.CENTER_LEFT, MARKS - 8, Palette.BAD_SOFT);
            }
        }

        /** A dashed horizontal line across the plot at a height, in a colour. */
        private void horizontal(double y, double right, String colour) {
            javafx.scene.shape.Line line = new javafx.scene.shape.Line(LEFT - 8, y, right, y);
            line.setStroke(javafx.scene.paint.Color.web(colour));
            line.setStrokeWidth(1.2);
            line.getStrokeDashArray().addAll(4.0, 3.0);
            getChildren().add(line);
        }

        /** A label: `x` is where the text starts, ends or centres by `align`, in a box `wide` pixels across (AuctionChart's). */
        private void label(String text, double x, double y, javafx.geometry.Pos align, double wide, String colour) {
            Label l = new Label(text);
            l.setStyle(Palette.figure(Palette.SIZE_CAPTION, colour));
            l.setAlignment(align);
            l.setMinWidth(wide);
            l.setPrefWidth(wide);
            l.setMaxWidth(wide);
            double at = align == javafx.geometry.Pos.CENTER_RIGHT ? x - wide : align == javafx.geometry.Pos.CENTER ? x - wide / 2 : x;
            l.relocate(at, y);
            Kept.give(l.mouseTransparentProperty(), true);
            getChildren().add(l);
        }
    }

    /* =====================================================================
       BORROW'S WORDS AND ITS AUCTION (0.7.32; the page BorrowScreen's since
       UX15)

       What would this paper cost, and what would it do to the ladder? The
       page and the ticket over the map are BorrowScreen's and BorrowTicket's;
       here are the words the two say, THE HIGHEST YIELD's chips, and THE
       AUCTION's card: the city's paper is sold at auction (CD2, board 4 of
       docs/studies/city-debt/, the spec's section 7), and the card is that
       auction run on the city as it stands, the four bids against yield with
       the issue and the highest yield drawn, then the result line by line.

       Every figure is the model's: Auction.Result for the sale, Auction.
       bidsAt() on a grid of yields for the chart (the arithmetic that
       clears, not a copy of it), DebtManager.fairYield() for the columns.
       ===================================================================== */

    /** The terms' (i): the spec's T55, on the auction's fair yield (CD2). */
    static final String TERMS_INFO = "Each column is today's fair yield for this paper at that term: what the curve "
            + "says it is worth, for the amount asked once there is one, priced with it on the books. Nobody bids "
            + "under it, and the sale clears at it or a little over. The short end is the floor - the dial, or what "
            + "the bank's money costs it, whichever is higher - plus what the city's own debt adds; longer money "
            + "carries a term premium on top, less whatever the central bank's holdings of term paper take off it. "
            + "A bond term whose line is still open says which one it would reopen. A floating note's column is the "
            + "margin over the policy rate that prices it at 100 at that term, and a linked bond's the real coupon "
            + "that does, with the inflation the term prices in. Abroad, the world lends on its own curve.";

    /** THE HIGHEST YIELD's (i): the spec's 4.1 and 4.3 in two sentences. */
    static final String CAP_INFO = "The most the city will pay to sell this: fair plus a point, a yield you name, or "
            + "Fill it, which names none. The sale clears at one yield, the lowest at which the bids cover the issue, "
            + "and everyone is filled at it, so the limit only costs anything if the bids need it. If they do not "
            + "cover the issue at your limit it sells only what was bid, and the card says so before the button; "
            + "Fill it lets the yield rise until the bidders' own rules cover the issue - their savings, their cash, "
            + "the world's appetite, not the bank's room - and says what that costs.";

    /** The ask's (i): the spec's T56. */
    static final String LOTS_INFO = "Each kind's lot follows this month's price level, rounded down to 1, 2 or 5 "
            + "times a power of ten, never above the smallest issue for this city. Steps follow the ask's leading "
            + "digit and its tenth, never below a lot. The market will not arrange anything under the smallest "
            + "issue: the legal and rating work costs the same however little you raise.";

    /** The quote's empty state: the spec's T57. */
    static final String NO_ASK = "Ask for something and the quote appears here - at home the auction itself, run on "
            + "the bidders as they stand - with the ladder it would build. Nothing is committed until you press the "
            + "button.";

    /** What the ask is: the spec's T58 (a bill's ask is the cash; a bond's is the face). */
    static final String PROCEEDS_INFO = "A bill's ask is the cash it should raise. Its face rounds up to lots large "
            + "enough to cover that cash and the fixed cost; a short auction can raise less. A bond's ask is its face; "
            + "what it raises is the face at the auction's price, less the fixed cost.";

    /** Who bids: the spec's T61 and 4.2 (CD2). */
    static final String BUYERS_INFO = "Each bidder bids by the rule it follows elsewhere in the game. The households "
            + "first: a fifth of the issue for each point the auction's yield pays over the deposit rate, out of "
            + "what they have saved past a cushion, filled in full. The firms with idle cash, as they send it "
            + "abroad. The world, as hot money, by the excess return. Your own bank, up to its room, which is what "
            + "is left of its capital: treasury paper is risk-weighted at %s, so it ties up far less of it than a "
            + "business loan of the same size. Nobody bids under fair, because the paper trades at fair next month. "
            + "The central bank never bids, except to roll its own. Borrow enough and the room changes - for every "
            + "borrower in the city, not only for the treasury.";

    /** Where the dollars go: the spec's T62. */
    static final String DOLLARS_INFO = "Spending it leaves a dollar debt with nothing behind it, and the next "
            + "devaluation makes that debt bigger for free. Holding it leaves the net position unchanged and the next "
            + "bond cheaper - and buys nothing today. Every finance ministry in the literature has made this trade.";

    /** ...where the money borrowed is another of the eight (CD8): the same trade, said in that money. The US$'s is DOLLARS_INFO to the letter. */
    static String dollarsInfo(String money) {
        if (ForeignAccounts.moneyIndex(money) <= 0) return DOLLARS_INFO;
        String in = moneyWords(money);
        return "Spending it leaves a debt in " + in + " with nothing behind it, and the next fall of the " + Money.ours() + " against "
                + ForeignAccounts.MONEY_NAME[ForeignAccounts.moneyIndex(money)] + " makes that debt bigger for free. "
                + "Holding it keeps the " + in + " in the vault, in " + in + ": the debt and the holding are one money, "
                + "so the net position is unchanged and the next bond cheaper - and it buys nothing today. Every "
                + "finance ministry in the literature has made this trade.";
    }

    /** IN WHICH MONEY's (i): what the figure under a money is, and what owing in it risks. */
    static String whichMoneyInfo() { return "The city can sell its paper abroad in any of the eight moneys, each priced on its own curve: "
            + "its central bank's policy rate, the city's country premium and the term premium at the term chosen - the "
            + "figure under each money. A money with low rates is cheaper to owe, and it is owed in that money: if the " + Money.ours() + " "
            + "falls against it, every coupon and the face cost more " + Money.ours() + ", and if the " + Money.ours() + " rises they cost less. A money the "
            + "world has no rate for this month cannot be borrowed in."; }

    /**
     * What the term's line is, in a sentence, under the columns (the board's
     * bw-line): a bond sold into the line it reopens, or opening a new one; a
     * bill, an amortizing bond, a floater or a linker is always its own. Every
     * figure the model's (DebtManager.benchmarkLine(), Auction.BENCHMARK_LIFE).
     */
    String lineNote(Borrowing.Ask ask) {
        switch (ask.kind()) {
            case "Note":
                return "A bill is sold at a discount and is its own line: its yield is the whole return, "
                        + "and nothing is reopened.";
            case "Serial":
                return "Each amortizing sale is its own line: one coupon, the auction's yield itself, prices the "
                        + "whole schedule at 100 and the face is repaid in yearly slices.";
            // CD5 (spec-city-debt.md 2.4 and 2.5): neither is a line that reopens.
            case "Float":
                return "Each floating sale is its own line: its coupon is the policy rate of the month plus the "
                        + "margin fixed at the sale, so it sells near 100 and the city carries the dial's risk.";
            case "Linked":
                return "Each linked sale is its own line: its real coupon is paid on a principal that follows the "
                        + "price index, and at maturity it repays the indexed principal, never under the face.";
            default:
                boolean callable = ask.called();
                Debt line = ui.game.getDebtManager().benchmarkLine(ask.term(), callable);
                if (line == null) {
                    return String.format("This opens a new %d-year %sline: its coupon is the stop, rounded down to an "
                            + "eighth of a point, so it sells just under 100.", ask.term(), callable ? "callable " : "");
                }
                return String.format("This reopens the %s%s, the %d-year line: same coupon, same date, sold at today's "
                        + "price. It is the line until it has under %s of its %d years left.",
                        callable ? "callable " : "", pieceName(line), ask.term(), pc(Auction.BENCHMARK_LIFE), ask.term());
        }
    }

    /** The CALLABLE switch's (i) (CD4, spec-city-debt.md 2.6 and D22 to D24). */
    static final String CALLABLE_SALE_INFO = "A bond of ten years or more can be sold callable: from its first call date "
            + "(five years on a 10-year bond, ten on a 20, 30 or 50) the city may pay every holder 100 for each 100 of "
            + "face, whole, and close the line. The buyers are paid for the right it keeps - the sale's fair yield is "
            + "the non-call fair plus the option's price, worked out on a rate tree fitted to the curve at the "
            + "volatility the city's own rate has shown, never under "
            + String.format("%.2f", CallTree.RATE_VOL_FLOOR * 100) + " points a year - so the coupon you see already "
            + "carries it. A callable sale reopens only a callable line of the same call terms. Nothing sells callable "
            + "unless it is asked.";

    /* ----------------------------- the highest yield (CD2) ----------------------------- */

    /**
     * THE HIGHEST YIELD: fair + a point (the default), a yield the player
     * types in per cent, or Fill it - the cap chips (CapChips), bound to the
     * Borrow page's own cap. `fair` is what the paper is worth now.
     */
    List<Node> capControls(double fair) {
        return borrowChips.controls("THE HIGHEST YIELD YOU WILL TAKE", CAP_INFO, fair, true);
    }

    /* ----------------------------- the ask, typed (0.7.40) ----------------------------- */

    /** HOW MUCH's (i): what the box takes - the case rules - and what the buttons do. The city's own marks are the city's (FM1): "A $ or US$ in front" with the "$" before, and a sign after the amount ignored too where the city writes it there. */
    static String askTypedInfo() {
        String own = Money.sign();
        String where = Currency.writing().signAfter() ? " in front, or " + Money.sign() + " after the amount, is ignored. " : " in front is ignored. ";
        return "Type an amount in dollars: digits, with or without commas, a decimal "
            + "point if you like, and k, M, B or T after them for thousands, millions, billions or trillions - "
            + "capital or small, so 40b is 40B and 750m is 750M (an m is never a thousandth). A " + own + " or US$"
            + where + "Enter, or leaving the box, sets the ask; what cannot be read is said under the box "
            + "and the ask stays as it was. ÷10 and ×10 scale it; the steps are one unit of its leading digit and "
            + "a tenth of that, never less than a lot; the presets are the city's own figures.";
    }

    /** ...abroad in one of the eight's moneys (CD8): the same rules, the amount in that money, its mark ignored in front. The US$'s is askTypedInfo() to the letter. */
    static String askTypedInfo(String money) {
        if (ForeignAccounts.moneyIndex(money) <= 0) return askTypedInfo();
        return askTypedInfo().replace("Type an amount in dollars", "Type an amount in " + moneyWords(money))
                .replace(" or US$ in front", " or " + markOf(money).trim() + " in front");
    }

    /**
     * A typed amount: an optional mark (D$, US$, $, or one of the eight's - €, ¥, £, CN¥, C$, A$, CHF - or what the page writes it with
     * where that is the city's own sign, "EUR" or "euro"), digits (grouped by commas or not), an optional fraction, an optional unit. The
     * city's own sign is a mark too (FM1), in front or after the unit ("2.6M kr"), built for each reading, as the sign is the city's to choose.
     */
    private static java.util.regex.Pattern askWords() {
        String own = java.util.regex.Pattern.quote(Money.sign());
        java.util.Set<String> marks = new java.util.LinkedHashSet<>(List.of(Money.sign(), Currency.FOREIGN_SYMBOL));
        for (int k = 0; k < ForeignAccounts.MONEY_MARK.length; k++) {
            marks.add(ForeignAccounts.MONEY_MARK[k].trim());
            marks.add(ForeignAccounts.codeOf(k));
            marks.add(ForeignAccounts.markOf(k).trim());
        }
        StringBuilder mark = new StringBuilder("[A-Za-z]{0,3}[$€¥£]");
        for (String m : marks) if (m != null && !m.isEmpty()) mark.append("|(?i:").append(java.util.regex.Pattern.quote(m)).append(')');
        return java.util.regex.Pattern.compile(
            "(?:" + mark + ")?\\s*((?:\\d{1,3}(?:,\\d{3})+|\\d+)(?:\\.\\d+)?|\\.\\d+)\\s*([kKmMbBtT])?(?:\\s*" + own + ")?");
    }

    /** The ask a typed amount sets, in the model's thousands (Money.toDollars()'s unit), by askTypedInfo()'s rules; NaN when it is not an amount. Pure. */
    static double askFromWords(String typed) {
        if (typed == null) return Double.NaN;
        java.util.regex.Matcher m = askWords().matcher(typed.trim());
        if (!m.matches()) return Double.NaN;
        double scale = switch (m.group(2) == null ? "" : m.group(2).toLowerCase(java.util.Locale.ROOT)) {
            case "k" -> 1e3;
            case "m" -> 1e6;
            case "b" -> 1e9;
            case "t" -> 1e12;
            default  -> 1;
        };
        double dollars = Double.parseDouble(m.group(1).replace(",", "")) * scale;
        return Double.isFinite(dollars) ? dollars / 1000 : Double.NaN;
    }

    /** The ask's box as the draw made it: the one a month landing puts the focus back in where the page was built anew under the typing. */
    void askBoxDrawn(javafx.scene.control.TextField box) {
        boolean again = askTyping;
        askTyping = false;
        askField = box;
        if (!again) return;
        javafx.application.Platform.runLater(() -> {
            // A kept box keeps the focus across a redraw: it is never refocused when it has it, nor its caret moved.
            if (box.isFocused()) return;
            box.requestFocus();
            box.positionCaret(box.getText().length());
        });
    }

    /** What the box says under itself when an entry cannot be read. Pure. */
    static String askRefusal(String typed) {
        return "“" + typed.trim() + "” is not an amount: digits, then k, M, B or T - 40B, 2.5T, 750M "
                + "or 12,000,000. The ask stays as it was.";
    }

    /** ...and its (i): what paper abroad is, in the money it is asked in (CD8; the US$'s words are the ones it has always had). */
    static String abroadBlurb(Instrument kit, String money) {
        String in = moneyWords(money);
        return "Note".equals(kit.key())
                ? upFirst(in) + " borrowed at a discount to the face, repaid at the face: no coupon, nothing monthly and "
                        + "everything at once. Sold to the world at its price for the term, not at auction."
                : "A coupon every month on the whole face, in " + in + ", and the whole face at the end. Sold to the "
                        + "world at its price for the term, not at auction, and never reopened.";
    }

    /** The cost of the credit's label (CD5): a floater's is at today's dial, a linker's before any indexation; the rest, all in. */
    static String totalWords(Instrument kit) {
        return switch (kit.key()) {
            case "Float"  -> "Cost of the credit, at today's dial";
            case "Linked" -> "Cost of the credit, before any indexation";
            default       -> "Cost of the credit, all in";
        };
    }

    /**
     * What a sale settles at, in a line: a bill's yield and its price for 100; a bond's coupon, line and yield; the
     * amortizing bond's one coupon; a floater's margin over the policy rate, reset monthly, and the coupon it makes
     * at today's dial; a linker's real coupon on the indexed principal and the inflation its term prices in (CD5).
     */
    String settlesAt(Auction.Result r) {
        return switch (r.ask().kind()) {
            case BILL -> String.format("yields %s · %.3f for 100 of face", pct3(r.stop()), r.pricePer100());
            case BOND -> couponWords(r.coupon()) + " coupon, " + (r.ask().isNewLine() ? "a new line" : "the line's own")
                    + " · yields " + pct3(r.stop());
            case AMORTIZING -> pct3(r.coupon()) + " coupon, one for the whole schedule · repaid in yearly slices";
            // CD5: a floater's coupon field is the margin, not the coupon; the coupon is the dial now and the margin, never under nothing.
            case FLOATING -> "policy rate " + (r.coupon() < 0 ? "− " : "+ ") + pct2(Math.abs(r.coupon()))
                    + " margin, reset monthly · now "
                    + pct2(FloatingRateNote.couponAt(ui.game.getDebtManager().getPolicyRate(), r.coupon()));
            case LINKED -> couponWords(r.coupon()) + " real coupon on an indexed principal · prices "
                    + pc1(ui.game.getDebtManager().breakevenInflation(r.ask().months(), r.ask().face())) + " inflation";
        };
    }

    /** The tail's colour: none is good, some is amber, the highest yield reached is red. */
    static String tailTone(Auction.Result r) {
        if (r.shortSale() || r.tail() >= Auction.MAX_TAIL - 1e-9) return Palette.BAD;
        return r.tail() > 1e-9 ? Palette.WARN : Palette.GOOD;
    }

    /* ----------------------------- the auction, shown (CD2) ----------------------------- */

    /** STOPS AT's (i): the stop and the tail (the spec's 4.3). */
    static final String STOP_INFO = "The one yield at which the bids first cover the issue - never under fair, never "
            + "over your highest yield. Everyone is filled at it, the households first and in full, the rest pro "
            + "rata. The tail is the stop over fair: what selling cost the city, in yield, and the figure to watch.";

    /** BIDS' (i): the cover. */
    static final String COVER_INFO = "What was bid up to your highest yield, each bidder counted at most the issue, "
            + "over the issue. Over 1× the issue is covered with room to spare; under it, the sale is short.";

    /**
     * THE AUCTION: the four bids against yield with the issue, fair and the
     * highest yield drawn (AuctionChart), then the result line by line, and
     * the bank's room. Run on the city as it stands; with nothing asked, the
     * bank's room alone. `r` is the quote's own result, and `callWords` what a
     * callable one says of its call (CD4; null: not callable), a line of the
     * result. `narrow` puts the bank's room under the result, not beside it.
     */
    VBox auctionCard(Auction.Result r, String callWords, boolean narrow) {
        Game g = ui.game;
        String info = String.format(BUYERS_INFO, pc(Bank.RISK_CITY));
        VBox card = card(caption("THE AUCTION", info, hint("run on the city as it stands")));
        // Kept (KP5): the card with no sale and the card with one are scopes of their own, and so is each part of the second.
        if (r == null || r.isEmpty()) {
            card.getChildren().add(Kept.scope("none", () -> words("Ask for something and the auction runs here: the four bids against yield, "
                    + "where it stops, and who takes how much.", Palette.SIZE_BODY + 1, Palette.TEXT_MUTED)));
            card.getChildren().addAll(Kept.scope("room", () -> bankRoomRows(null)));
            return card;
        }
        Auction.Bidders bidders = g.auctionBidders(r.ask().months());
        boolean fill = r.cap().fill();
        // A picture of the game's own, told the sale and drawn again only when it moved (AuctionChart.set).
        AuctionChart chart = Kept.of(AuctionChart.class, AuctionChart::new);
        chart.set(r, bidders, this::d);
        card.getChildren().add(chart);
        card.getChildren().add(Kept.scope("key", () -> keyRow(
                keySwatch(AuctionChart.WHO_COLOURS[0], "households"), keySwatch(AuctionChart.WHO_COLOURS[1], "the firms"),
                keySwatch(AuctionChart.WHO_COLOURS[2], "the world"), keySwatch(AuctionChart.WHO_COLOURS[3], "the bank"),
                keySwatch(Palette.TEXT_HEAD, "the issue"), keySwatch(Palette.TEXT_MUTED, "fair, dashed"),
                fill && !r.shortSale() ? null : keySwatch(Palette.BAD, fill ? "the most any rule bids, dashed" : "your highest yield, dashed"))));

        Auction.Fill f = r.fills();
        String coupon, couponLabel = "Coupon · price";
        switch (r.ask().kind()) {
            case BILL -> {
                couponLabel = "Price · discount rate · yield";
                coupon = String.format("%.3f · %s · %s", r.pricePer100(), pct3(r.discountRate()), pct3(r.stop()));
            }
            case BOND -> coupon = (r.ask().isNewLine() ? couponWords(r.coupon()) : "the line's " + couponWords(r.coupon()))
                    + String.format(" · %.3f", r.pricePer100());
            // CD5: the sale's coupon is a floater's margin over the dial and a linker's real coupon.
            case FLOATING -> {
                couponLabel = "Margin over the dial · price";
                coupon = marginWords(r.coupon()) + String.format(" · %.3f", r.pricePer100());
            }
            case LINKED -> {
                couponLabel = "Real coupon · price";
                coupon = couponWords(r.coupon()) + String.format(" · %.3f", r.pricePer100());
            }
            default -> coupon = pct3(r.coupon()) + String.format(" · %.3f", r.pricePer100());
        }
        // The result line by line at the left, and what the bank has to bid with at the right.
        VBox result = Kept.column(8);
        result.getChildren().addAll(
                cardLine("Stops at · tail over fair", pct3(r.stop()) + " · " + bp(r.tail()), tailTone(r), STOP_INFO),
                cardLine(fill ? "Bids, up to the most any rule bids (" + pct3(r.ceiling()) + ")"
                                : "Bids, up to your highest yield (" + pct3(r.ceiling()) + ")",
                        Formats.times(r.cover()) + " the issue", r.cover() >= 1 ? null : Palette.BAD_SOFT, COVER_INFO),
                cardLine(couponLabel, coupon, null),
                fillLine("Households, first", f.households(), r.sold()),
                fillLine("The firms", f.firms(), r.sold()),
                fillLine("The world", f.world(), r.sold()),
                fillLine("The bank", f.bank(), r.sold()),
                cardLine("The central bank", "none · it bids only to roll its own", Palette.TEXT_MUTED),
                cardLine("You raise", d(r.proceeds()), Palette.GOOD, "The price per 100 times the face sold, less the "
                        + "fixed cost of " + d(r.ask().fee()) + " a sale."));
        // A callable sale says from when, and what the call adds to the coupon (CD4): after the coupon's line.
        if (callWords != null) result.getChildren().add(3, Kept.scope("callable", () -> cardLine("Callable at " + String.format("%.0f", CallTree.CALL_PRICE), callWords, null, CALLABLE_SALE_INFO)));
        if (!r.shortSale() && r.tail() > Auction.MAX_TAIL + 1e-9) {
            result.getChildren().add(Kept.scope("tail", () -> muted(String.format("The tail costs the city %s a year: %s sold, %s over fair.",
                    d(r.sold() * r.tail()), d(r.sold()), bp(r.tail())))));
        }
        VBox bank = Kept.column(8);
        bank.getChildren().addAll(Kept.scope("room", () -> bankRoomRows(r)));
        if (narrow) card.getChildren().addAll(result, bank);
        else card.getChildren().add(pair(result, bank));
        return card;
    }

    /** One bidder's fill: its face, and its share of what was sold. */
    HBox fillLine(String who, double face, double sold) {
        return cardLine(who, d(face) + (sold > 0 ? " · " + pc(face / sold) : ""), face > 0 ? null : Palette.TEXT_MUTED);
    }

    /**
     * THE RED CARD (the spec's section 7, board 4): a sale the bids would not
     * cover. Capped, it says what the bids reach, what that sells at and how
     * much of the face is not sold; with Fill it and still short, that no
     * bidder's rule takes more at any yield. Null when the sale covers.
     */
    Node shortCard(Auction.Result r) {
        if (r == null || r.isEmpty() || !r.shortSale()) return null;
        String what = r.cap().fill()
                ? String.format("Fill it, and still short: no bidder's rule takes more at any yield. The most they "
                        + "bid, up to %s, is %s - %s the issue. It sells that at %s, a tail of %s, and %s of face "
                        + "is not sold.",
                        pct3(r.ceiling()), d(r.sold()), Formats.times(r.cover()), pct3(r.stop()), bp(r.tail()), d(r.shortBy()))
                : String.format("Capped at %s: the bids reach only %s, %s the issue. It sells that at %s, a tail "
                        + "of %s, and %s of face is not sold.",
                        pct3(r.ceiling()), d(r.sold()), Formats.times(r.cover()), pct3(r.stop()), bp(r.tail()), d(r.shortBy()));
        Label head = Kept.label("THIS SALE WOULD NOT COVER");
        head.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.BAD_TEXT));
        VBox red = Kept.column(6, head,
                words(what, Palette.SIZE_BODY + 1, Palette.BAD_TEXT),
                words(r.cap().fill()
                        ? "Make the sale smaller, or sell it in more than one piece."
                        : "Raise the highest yield, choose Fill it, or make the sale smaller. What is not sold is not "
                                + "raised: the treasury's bills are paid from its cash, and past that from the central "
                                + "bank's advances, as ever.",
                        Palette.SIZE_LABEL, Palette.BAD_SOFT));
        red.setMaxWidth(Double.MAX_VALUE);
        red.setStyle(cardStyle(Palette.BAD));
        return red;
    }

    /**
     * THE BANK'S ROOM, under the auction (what WHO BUYS IT's bar was, before
     * CD2): its book, risk-weighted, against its room, with what the bank
     * takes of this sale as a ghost; or why it bids nothing - failed, or no
     * room. `r` is the sale (null: nothing asked).
     */
    List<Node> bankRoomRows(Auction.Result r) {
        Bank bank = ui.game.getBank();
        double room = bank.isInsolvent() ? 0 : bank.equity() / bank.capitalMinimum();   // D20: its room is its capital (CD2, star 6)
        List<Node> out = new ArrayList<>();
        out.add(caption("THE BANK'S ROOM", null));
        // Kept (KP5): each shape the card's foot takes is a scope of its own, and so is what it says only sometimes.
        if (bank.isInsolvent()) {
            out.add(Kept.scope("failed", () -> words("The bank has failed and bids nothing: the auction sells what the others bid, at your highest "
                    + "yield. Resolve it first - the hub's card, or the Bank tab.", Palette.SIZE_BODY + 1, Palette.BAD_SOFT)));
            return out;
        }
        if (room <= 0) {
            out.add(Kept.scope("none", () -> words("The bank has no capital room, so it bids nothing: the auction sells what the households, "
                    + "the firms and the world bid, at your highest yield. In its first months, before it has any "
                    + "capital, the bank stands behind the sale at fair, funded at the central bank's window.",
                    Palette.SIZE_BODY + 1, Palette.BAD_SOFT)));
            return out;
        }
        double weighted = bank.getWeightedBook();
        double issue = r == null || r.isEmpty() ? 0 : r.fills().bank() * Bank.RISK_CITY;
        out.addAll(Kept.scope("room", () -> {
            List<Node> have = new ArrayList<>();
            have.add(segmentBar(List.of(seg(weighted, Palette.MONEY, "the bank's book, risk-weighted " + d(weighted)),
                            ghost(issue, Palette.MONEY, null, "what the bank takes of this sale, at treasury paper's weight")),
                    Math.max(room, weighted + issue), List.of(new Tick(room, Palette.TEXT_HEAD, 2, "its room " + d(room), null)), 0, 10));
            have.add(line(pc(weighted / room) + " of its room used · treasury paper weighs " + pc(Bank.RISK_CITY)));
            return have;
        }));
        if (bank.strain() > Bank.EASY_STRAIN) {
            out.add(Kept.scope("strain", () -> words(String.format("The bank is past comfortable already: %s lent out. Treasury paper ties up less "
                    + "room than a business loan of the same size - but it is still room the shops and the mills were "
                    + "going to use.", pc(weighted / room)), Palette.SIZE_BODY + 1, Palette.BAD_SOFT)));
        }
        return out;
    }

    /**
     * The four bids against yield, drawn (board 4): the households, the firms,
     * the world and the bank stacked from the foot, so the top edge is the
     * four summed, over a yield axis from fair less a fifth of a point to the
     * highest yield plus half a point (Fill it: to the stop plus half a
     * point); the face on the vertical axis, the issue a horizontal line at
     * the face, a dashed vertical at fair and one at the highest yield (the
     * most any rule bids, for Fill it, when the sale is short), and a dot at
     * the stop. Every point is Auction.bidsAt() - the arithmetic that clears,
     * not a copy of it - on a grid of yields, with the bank's step at fair
     * plus what its funding needs drawn square. A fixed height and the card's
     * width: it is drawn again when it is given another, and (Kept, KP5) when set() tells it a sale it was not drawn on.
     */
    static final class AuctionChart extends Drawn {
        /** The bidders' colours in Auction.Fill's order, as the holders' bar has them. */
        static final String[] WHO_COLOURS = { Palette.PEOPLE, Palette.BUSINESS, Palette.ORE, Palette.MONEY };
        /** ...and their names, in the same order. */
        static final String[] WHO ={ "households", "the firms", "the world", "the bank" };
        /** Its height and its margins, in pixels; the width it is first drawn at, and the least it is drawn at. */
        static final double H = 240, LEFT = 62, RIGHT = 16, TOP = 16, FOOT = 26, FIRST_W = 720, LEAST_W = 420;
        /** How many yields the bids are read at across the axis. */
        static final int SAMPLES = 60;
        /** How many positions a pixel is divided into for a shape's path: 256, the horizontal subpixel positions Marlin, JavaFX's shape rasterizer, places an edge at (prism.marlin.subPixel_log2_X, 8). */
        static final int PATH_GRID = 256;
        /** The share of the face the chart's top stands at: the plot runs from nothing to this many faces. */
        static final double FACE_AT_TOP = 1.4;

        private Auction.Result r;
        private Auction.Bidders bidders;
        private java.util.function.DoubleFunction<String> money;
        private Reading picture;
        private double pictureWidth = FIRST_W;
        private final Tooltip stopTip = new Tooltip();

        /** AU1: equality and painting consume these same values, never a Result's bookkeeping or a bidder's identity. */
        private record Reading(List<Ink> ink) { }
        private interface Ink { void paint(AuctionChart chart); }
        private record Stroke(double x1, double y1, double x2, double y2, String colour, double width, List<Double> dash) implements Ink {
            public void paint(AuctionChart chart) {
                javafx.scene.shape.Line line = new javafx.scene.shape.Line(x1, y1, x2, y2);
                line.setStroke(javafx.scene.paint.Color.web(colour));
                line.setStrokeWidth(width);
                line.getStrokeDashArray().setAll(dash);
                chart.getChildren().add(line);
            }
        }
        private record Band(List<Double> points, String colour) implements Ink {
            public void paint(AuctionChart chart) {
                javafx.scene.shape.Polygon area = new javafx.scene.shape.Polygon();
                area.getPoints().setAll(points);
                area.setFill(javafx.scene.paint.Color.web(colour, .6));
                area.setStroke(null);
                chart.getChildren().add(area);
            }
        }
        private record Total(List<Double> points) implements Ink {
            public void paint(AuctionChart chart) {
                javafx.scene.shape.Polyline sum = new javafx.scene.shape.Polyline();
                sum.getPoints().setAll(points);
                sum.setStroke(javafx.scene.paint.Color.web(Palette.ACCENT));
                sum.setStrokeWidth(2.2);
                chart.getChildren().add(sum);
            }
        }
        private record Words(String text, double left, double top, javafx.geometry.Pos align, double wide, String colour) implements Ink {
            public void paint(AuctionChart chart) { chart.label(this); }
        }
        private record StopDot(double x, double y) implements Ink {
            public void paint(AuctionChart chart) {
                javafx.scene.shape.Circle dot = new javafx.scene.shape.Circle(x, y, 5, javafx.scene.paint.Color.web(Palette.WARN));
                dot.setStroke(javafx.scene.paint.Color.web(Palette.STAGE));
                Tooltip.install(dot, chart.stopTip);
                chart.getChildren().add(dot);
            }
        }

        /**
         * A shape's coordinate on the grid of 1/PATH_GRID pixel, the finest the rasterizer places an edge at: JavaFX's shape peers keep
         * floats, finer than Marlin reads, so a float's own rounding is no picture's change and must not repaint it (a face that moved
         * 9 in 4,313,910,641 from one month to the next moved a mid-height vertex 1e-7 pixel, across a float's rounding at some vertices
         * and no pixel's coverage). On the grid such dust moves a vertex only where it straddles a step, once in tens of thousands. A
         * multiple of 1/PATH_GRID is exactly a float below 2^16 pixels, so what is stored, compared and handed to the peer is one value
         * (AU1). Labels retain doubles.
         */
        private static double path(double v) { return Math.rint(v * PATH_GRID) / PATH_GRID; }

        private static Stroke line(double x1, double y1, double x2, double y2, String colour, double width, Double... dash) {
            return new Stroke(path(x1), path(y1), path(x2), path(y2), colour, width, List.of(dash));
        }

        private static Words words(String text, double x, double y, javafx.geometry.Pos align, double wide, String colour) {
            double left = align == javafx.geometry.Pos.CENTER_RIGHT ? x - wide : align == javafx.geometry.Pos.CENTER ? x - wide / 2 : x;
            return new Words(text, left, y, align, wide, colour);
        }

        /** The picture, its sale to come from set() (Kept, KP5). */
        AuctionChart() {
            super(LEAST_W, FIRST_W, H);
            stopTip.setShowDelay(Duration.millis(150));
            stopTip.setWrapText(true);
            stopTip.setMaxWidth(320);
        }

        /** Keep the latest inputs for resize; repaint only changed draw commands, and refresh tooltip-only words independently. */
        void set(Auction.Result r, Auction.Bidders bidders, java.util.function.DoubleFunction<String> money) {
            this.money = money;
            this.r = r;
            this.bidders = bidders;
            Kept.give(stopTip.textProperty(), String.format("Stops at %s, %s over fair: %s sold, %s the issue bid up to %s.",
                    pct3(r.stop()), bp(r.tail()), money.apply(r.sold()), Formats.times(r.cover()), pct3(r.ceiling())));
            Reading next = prepare(pictureWidth);
            if (next.equals(picture)) return;
            picture = next;
            drawAgain();
        }

        /** A resize prepares again from the latest inputs; set() and draw() consume the identical representation at any one width. */
        @Override void draw(double w) {
            if (picture == null || w != pictureWidth) {
                pictureWidth = w;
                picture = prepare(w);
            }
            for (Ink ink : picture.ink()) ink.paint(this);
        }

        /** The yields a sale's axis runs over, {from, to}: fair less a fifth of a point to the stop (Fill it) or the highest yield plus half a point, at least a hundredth wide. */
        static double[] yieldRange(Auction.Result r) {
            double lo = r.ask().fair() - .002;
            double hi = (r.cap().fill() ? r.stop() : r.ceiling()) + .005;
            if (hi - lo < .01) hi = lo + .01;
            return new double[] { lo, hi };
        }

        /** The y, in pixels from the chart's top, an amount stands at against the face: divided by the face before the fixed scale, so 0, half and one have invariant positions, avoiding scale-induced dust in label layout's doubles. */
        static double heightOf(double amount, double face) {
            return TOP + (H - TOP - FOOT) * (1 - Math.min(Math.max(amount / face, 0), FACE_AT_TOP) / FACE_AT_TOP);
        }

        private Reading prepare(double w) {
            List<Ink> ink = new ArrayList<>();
            Auction.Ask ask = r.ask();
            double face = ask.face(), fair = ask.fair();
            boolean fill = r.cap().fill();
            double[] range = yieldRange(r);
            final double from = range[0], to = range[1];
            final double plotW = w - LEFT - RIGHT;
            java.util.function.DoubleUnaryOperator x = v -> LEFT + plotW * (v - from) / (to - from);
            java.util.function.DoubleUnaryOperator y = v -> heightOf(v, face);

            // The grid: the foot, half the face and the face, labelled in money.
            for (double v : new double[] { 0, face / 2, face }) {
                ink.add(line(LEFT, y.applyAsDouble(v), w - RIGHT, y.applyAsDouble(v), Palette.EDGE, 1));
                ink.add(words(money.apply(v), LEFT - 6, y.applyAsDouble(v) - 7, javafx.geometry.Pos.CENTER_RIGHT, LEFT - 8, Palette.TEXT_MUTED));
            }
            // ...and the yield axis, at a step that leaves a handful of ticks.
            double[] steps = { .0005, .001, .0025, .005, .01, .02, .05 };
            double step = steps[steps.length - 1];
            for (double s : steps) if ((to - from) / s <= 8) { step = s; break; }
            for (double v = Math.ceil(from / step) * step; v <= to + 1e-12; v += step) {
                ink.add(words(String.format(step < .0025 ? "%.3f%%" : "%.2f%%", v * 100), x.applyAsDouble(v), H - FOOT + 5,
                        javafx.geometry.Pos.CENTER, 70, Palette.TEXT_MUTED));
            }

            // The yields the bids are read at: an even grid, and the points where something changes.
            java.util.TreeSet<Double> ys = new java.util.TreeSet<>();
            for (int i = 0; i <= SAMPLES; i++) ys.add(from + (to - from) * i / SAMPLES);
            double bankStep = fair + bidders.bankExtra();
            for (double special : new double[] { fair, bankStep, r.stop(), r.ceiling() }) {
                if (special > from && special < to) ys.add(special);
            }
            if (bankStep > from && bankStep < to) ys.add(bankStep - 1e-9);
            int n = ys.size();
            double[] at = new double[n];
            double[][] cum = new double[4][n];
            int i = 0;
            for (double yv : ys) {
                Auction.Fill bids = Auction.bidsAt(yv, bidders, ask);
                at[i] = yv;
                cum[0][i] = bids.households();
                cum[1][i] = cum[0][i] + bids.firms();
                cum[2][i] = cum[1][i] + bids.world();
                cum[3][i] = cum[2][i] + bids.bank();
                i++;
            }
            // Stacked areas, foot first; each between its running total and the one under it.
            for (int k = 0; k < 4; k++) {
                List<Double> points = new ArrayList<>();
                for (int j = 0; j < n; j++) { points.add(path(x.applyAsDouble(at[j]))); points.add(path(y.applyAsDouble(cum[k][j]))); }
                for (int j = n - 1; j >= 0; j--) { points.add(path(x.applyAsDouble(at[j]))); points.add(path(y.applyAsDouble(k == 0 ? 0 : cum[k - 1][j]))); }
                ink.add(new Band(List.copyOf(points), WHO_COLOURS[k]));
            }
            // ...and the four summed, the line the stop is read off.
            List<Double> total = new ArrayList<>();
            for (int j = 0; j < n; j++) { total.add(path(x.applyAsDouble(at[j]))); total.add(path(y.applyAsDouble(cum[3][j]))); }
            ink.add(new Total(List.copyOf(total)));

            // The issue: a line at the face across the whole plot.
            ink.add(line(LEFT, y.applyAsDouble(face), w - RIGHT, y.applyAsDouble(face), Palette.TEXT_HEAD, 1.4));
            ink.add(words("the issue " + money.apply(face), w - RIGHT - 4, y.applyAsDouble(face) - 15, javafx.geometry.Pos.CENTER_RIGHT, 220, Palette.TEXT_HEAD));

            // Fair, dashed, named over its top at its right.
            double fairX = x.applyAsDouble(fair);
            ink.add(line(fairX, TOP, fairX, H - FOOT, Palette.TEXT_MUTED, 1.2, 4.0, 3.0));
            ink.add(words("fair " + pct3(fair), fairX + 4, TOP + 2, javafx.geometry.Pos.CENTER_LEFT, 120, Palette.TEXT_LABEL));

            // The highest yield, dashed: shown when there is one, or when Fill it ran out of rules at it. Named at
            // its left over its top - or at its right when fair's name is in the way.
            double ceiling = r.ceiling();
            if ((!fill || r.shortSale()) && ceiling > from && ceiling < to) {
                double ceilX = x.applyAsDouble(ceiling);
                ink.add(line(ceilX, TOP, ceilX, H - FOOT, Palette.BAD, 1.2, 4.0, 3.0));
                String named = (fill ? "the most any rule bids " : "your highest yield ") + pct3(ceiling);
                if (ceilX - fairX > 340) ink.add(words(named, ceilX - 5, TOP + 2, javafx.geometry.Pos.CENTER_RIGHT, 220, Palette.BAD_SOFT));
                else ink.add(words(named, ceilX + 5, TOP + 14, javafx.geometry.Pos.CENTER_LEFT, 220, Palette.BAD_SOFT));
            }

            // The stop: a dot where the sale clears, on the issue when it covers and on the bids when it does not.
            double sx = x.applyAsDouble(r.stop()), sy = y.applyAsDouble(r.sold());
            ink.add(new StopDot(path(sx), path(sy)));
            String stopWords = (r.shortSale() ? "short: sells " + money.apply(r.sold()) + " at " : "stops at ") + pct3(r.stop())
                    + " · tail " + bp(r.tail());
            // Under the dot, or over it when it sits too near the axis for the words.
            double wordsY = sy + 18 > H - FOOT ? sy - 20 : sy + 6;
            if (sx > w - 300) ink.add(words(stopWords, sx - 9, wordsY, javafx.geometry.Pos.CENTER_RIGHT, 280, Palette.TEXT_HEAD));
            else ink.add(words(stopWords, sx + 9, wordsY, javafx.geometry.Pos.CENTER_LEFT, 280, Palette.TEXT_HEAD));
            return new Reading(List.copyOf(ink));
        }

        /** The label's exact words and double-precision layout, already prepared for comparison, in its alignment's room. */
        private void label(Words words) {
            Label l = new Label(words.text());
            l.setStyle(Palette.figure(Palette.SIZE_CAPTION, words.colour()));
            l.setAlignment(words.align());
            l.setMinWidth(words.wide());
            l.setPrefWidth(words.wide());
            l.setMaxWidth(words.wide());
            l.relocate(words.left(), words.top());
            Kept.give(l.mouseTransparentProperty(), true);
            getChildren().add(l);
        }
    }

    /** The door marked do not open, outlined in red. Only where there is something to walk away from. */
    HBox foreignDoor() {
        // Kept (KP5): the button handed back, its action set at every draw.
        Button repudiate = Kept.of(Button.class, Button::new);
        repudiate.setText("Default on the foreign debt…");
        repudiate.setStyle("-fx-background-color: transparent; -fx-border-color: " + Palette.BAD + ";"
                + " -fx-border-radius: 6; -fx-background-radius: 6; -fx-text-fill: " + Palette.BAD_SOFT + ";");
        Kept.give(repudiate.onActionProperty(), e -> showForeignDefaultMenu());
        HBox row = Kept.row(0, repudiate);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 6 0 4 0;");
        return row;
    }

    /** The default page's (i). */
    static final String DEFAULT_INFO = "Walking away from every dollar the city owes abroad. The gain is immediate and "
            + "enormous and the cost is five years away, which is precisely the shape of decision a confirmation page "
            + "exists for - both halves are on it in the same size type.";

    /**
     * Asking twice, with the bill written out: "Finances › Default abroad"
     * (0.7.32, the spec's D14), two equal cards in the same type, "Keep
     * paying" first. It lit the Trade tab, its old place (B7); it is this
     * tab's page, reached from Borrow › Abroad.
     */
    void showForeignDefaultMenu() {
        // Kept (KP5): its own screen name over the screen's pool, so it arrives afresh (keepMenu forgets the pool when the screen
        // changes) and a month that lands while it is open redraws it over its own nodes.
        ui.keepMenu("showForeignDefaultMenu", () -> showForeignDefaultMenu(), pool, this::drawForeignDefault);
    }

    /** The default page itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs kept and built new. */
    void drawForeignDefault() {
        DebtManager market = ui.game.getDebtManager();
        VBox page = Kept.scope("page", () -> {
            VBox p = widePage();
            VBox wipes = card(caption("WHAT IT WIPES", null),
                    cardLine("Written off", d(market.getForeignPrincipal()), null),
                    line(usd(market.getForeignPrincipalUsd()) + " of paper, at " + perUsd(market.getExchangeRate())),
                    cardLine("A year of payments, gone", d(market.nextYearService()), null));
            VBox costs = card(caption("WHAT IT COSTS", null),
                    line("No lender abroad will take this city's paper for five years,"),
                    line(String.format("and %.0f points on its rate when they will again,", DebtManager.DEFAULT_SCAR * 100)),
                    line("fading over about five years after that."),
                    line("Every ratio on the trade screen will look better tomorrow."),
                    line("None of them is what stops the next bond being sold."));
            p.getChildren().add(pair(wipes, costs));
            Button keep = Kept.of(Button.class, Button::new);
            keep.setText("Keep paying");
            Kept.give(keep.onActionProperty(), e -> open("Borrow", "Abroad", null));
            Button confirm = Kept.of(Button.class, Button::new);
            confirm.setText("Default. I understand nobody will lend abroad for five years.");
            confirm.setStyle("-fx-background-color: " + Palette.ALERT_EDGE + "; -fx-text-fill: white;");
            Kept.give(confirm.onActionProperty(), e -> {
                ui.game.defaultOnForeignDebt("the city chose to");
                open(null, null, null);
            });
            HBox act = Kept.row(Palette.GAP_LOOSE, keep, confirm);
            act.setAlignment(Pos.CENTER_LEFT);
            p.getChildren().add(act);
            return p;
        });
        VBox frame = Kept.column(Palette.GAP, Kept.scope("head", () -> pageHead("Finances", Palette.MONEY, () -> open(null, null, null),
                "Default abroad", DEFAULT_INFO, backDoor("Borrow", () -> open("Borrow", "Abroad", null)))));
        frameOver(frame, page);
    }

    /* =====================================================================
       MONEY (0.7.0; redrawn 0.7.32)

       Jerus: "the feds sheet would show how much debt it holds, like debt to
       itself aka money printing ... and that is the M2 supply or what do you
       think?" Who made the money, and how much is there? THE CENTRAL BANK'S
       BOOK as two bars on one scale - what it holds against what it owes,
       equity the difference, a shortfall red - beside WHAT THE PUBLIC HOLDS,
       M2 as a bar of its parts; THIS MONTH, made and destroyed as bars of
       their parts; and M2, M0 and the advances over their last ten years,
       as City History's charts open. Every figure is a
       getter on CentralBank, Game or Bank; nothing is worked out here.
       ===================================================================== */

    /** The page's (i): the old page's two sentences, the spec's T64 to T66. */
    String moneyInfo() {
        CentralBank cb = ui.game.getCentralBank();
        DebtManager ledger = ui.game.getDebtManager();
        String s = String.format("The central bank has made %s and not taken it back: %s lent to the bank at its window, "
                        + "%s advanced to the treasury, and %s paid out on reserves beyond what it has earned%s.",
                d(cb.m0()), d(cb.getAdvancesToBank()), d(cb.getAdvancesToTreasury()), d(cb.getLossCarried()),
                cb.getRemittanceDue() > 0 ? ", less the " + d(cb.getRemittanceDue()) + " it owes the treasury at the next press" : "");
        if (cb.getPaperHeld() > 0 || cb.getTargetShare() > 0) {
            s += String.format(" It holds %s of the city's own paper, bought with money it made; the 30-year rate is "
                            + "%.2f points lower for it. It aims at %.0f%% of the city's term paper and it holds %.0f%%.",
                    d(cb.getPaperHeld()), ledger.compression(360) * 100, cb.getTargetShare() * 100,
                    ledger.centralBankShareOfTerm() * 100);
        }
        return s + String.format(" %s is chasing goods - everything the public holds at the bank - against a month's "
                + "output of %s.", d(ui.game.getM2()), d(ui.game.getEconomyManager().getMonthGdp()));
    }

    void moneyPage(VBox page) {
        CentralBank cb = ui.game.getCentralBank();
        HistorySave h = ui.game.getHistorySave();
        // Kept (KP5): each part of the page is a scope of its own.
        if (narrow()) {
            // The panel (UX11): M2's chart, the central bank's book and the public's as lines, the rest behind Open wide. The head has
            // M2, M0, what the bank holds and its equity, so the lead says what the cards are and not the figures.
            page.getChildren().add(Kept.scope("lead", () -> infoLine("What the central bank holds and owes, and what the public holds.",
                    moneyInfo(), true, Palette.SIZE_BODY + 1, Palette.TEXT_LABEL, PanelPieces.WIDE)));
            if (h.months() >= 2) {
                page.getChildren().add(Kept.scope("m2", () -> smallChart("M2 AND M0", h, new String[] {"m2", "m0"}, new String[] {"M2", "M0"},
                        new String[] {Palette.ACCENT, Palette.PEOPLE}, "money", PanelPieces.CARD_WIDE, 150)));
            }
            page.getChildren().add(Kept.scope("book", () -> centralBookCard(cb)));
            page.getChildren().add(Kept.scope("public", () -> publicCard(cb)));
            page.getChildren().add(Kept.scope("wide", () -> PanelPieces.openWide(ui,
                    "This month's money made and destroyed, and what has been advanced to the treasury", null)));
            return;
        }
        page.getChildren().add(Kept.scope("lead", () -> infoLine("The central bank has made " + d(cb.m0()) + " and not taken it back; the public "
                + "holds " + d(ui.game.getM2()) + ".", moneyInfo(), true, Palette.SIZE_BODY + 1, Palette.TEXT_LABEL, 900)));
        Node book = Kept.scope("book", () -> centralBookCard(cb));
        Node publicHolds = Kept.scope("public", () -> publicCard(cb));
        page.getChildren().add(Kept.scope("pair", () -> pair(book, publicHolds)));
        page.getChildren().add(Kept.scope("month", () -> thisMonthCard(cb)));
        if (h.months() >= 2) {
            Node m2 = Kept.scope("m2", () -> smallChart("M2 AND M0", h, new String[] {"m2", "m0"}, new String[] {"M2", "M0"},
                    new String[] {Palette.ACCENT, Palette.PEOPLE}));
            // A city that was never advanced anything has a flat zero here: a sentence in its place, the chart once its history has a figure above zero.
            boolean ever = false;
            for (double v : h.aligned("advancesToTreasury")) ever |= v > 0;
            Node advanced = ever
                    ? Kept.scope("advanced", () -> smallChart("ADVANCED TO THE TREASURY", h, new String[] {"advancesToTreasury"},
                            new String[] {"Advanced to the treasury"}, new String[] {Palette.MONEY}))
                    : Kept.scope("never advanced", () -> card(caption("ADVANCED TO THE TREASURY", null),
                            line("Nothing has been advanced to the treasury.")));
            page.getChildren().add(Kept.scope("charts", () -> pair(m2, advanced)));
        }
    }

    /** The book's (i): the spec's T67 and T68. */
    String centralBookInfo(CentralBank cb) {
        Bank bank = ui.game.getBank();
        String s = String.format("Its liabilities are every dollar it has made and not taken back, which is what M0 is. "
                        + "Nobody here holds cash outside the bank, so all of it is reserves. The commercial bank's own "
                        + "spare cash - %s - is what it is paid the policy rate on, %s a year. The vault is the city's "
                        + "dollars, which a central bank holds; the treasury still buys and sells them, and since 0.7.2 the "
                        + "central bank sells them when the currency is pushed down - capital spent, which takes equity "
                        + "down with the vault and leaves M0 where it was.",
                d(bank.cashReserves()), pct2(ui.game.getDebtManager().getPolicyRate()));
        if (cb.getLossCarried() > 0) {
            s += String.format("\n\nIt is carrying a loss of %s: what it has paid on reserves beyond what its loans have "
                    + "earned. Nothing is remitted to the treasury until that is made good out of profit.", d(cb.getLossCarried()));
        }
        return s;
    }

    /** THE CENTRAL BANK'S BOOK: what it holds against what it owes, one scale; its equity on the owing side, or a shortfall red on the holding side. */
    VBox centralBookCard(CentralBank cb) {
        double assets = cb.totalAssets(), m0 = cb.m0(), equity = cb.equity();
        double scale = Math.max(assets, m0);
        if (!(scale > 0)) scale = 1;
        List<Segment> held = new ArrayList<>(List.of(
                seg(cb.getAdvancesToBank(), Palette.MONEY_DARK, "lent to the bank at the window " + d(cb.getAdvancesToBank())),
                seg(cb.getAdvancesToTreasury(), Palette.MONEY_LIGHT, "advanced to the treasury - printed " + d(cb.getAdvancesToTreasury())),
                seg(cb.getPaperHeld(), Palette.MONEY, "the city's paper it holds " + d(cb.getPaperHeld())),
                seg(cb.getVault(), Palette.ORE, "the vault, at today's rate " + d(cb.getVault()))));
        if (equity < 0) held.add(new Segment(-equity, Palette.BAD, true, null, "short", "what it owes past what it holds "
                + d(-equity), null));
        List<Segment> owes = new ArrayList<>(List.of(
                seg(cb.getReserves(), Palette.MONEY_DARK, "reserves - the money it has made " + d(cb.getReserves())),
                seg(cb.getCurrency(), Palette.MONEY, "currency in circulation " + d(cb.getCurrency()))));
        if (equity > 0) owes.add(seg(equity, Palette.TEXT_SPENT, "equity " + d(equity)));
        VBox card = card(caption("THE CENTRAL BANK'S BOOK", centralBookInfo(cb)));
        card.getChildren().add(cardLine("What it holds", d(assets), null));
        card.getChildren().add(segmentBar(held, scale, null, 0, 14));
        if (narrow()) {
            // The panel reads each bar as lines, a part a line (UX11); the wide sheet's keys are swatches.
            card.getChildren().add(partLine(Palette.MONEY_DARK, false, "Lent to the bank at the window", d(cb.getAdvancesToBank())));
            card.getChildren().add(partLine(Palette.MONEY_LIGHT, false, "Advanced to the treasury", d(cb.getAdvancesToTreasury())));
            card.getChildren().add(partLine(Palette.MONEY, false, "The city's paper it holds", d(cb.getPaperHeld())));
            card.getChildren().add(partLine(Palette.ORE, false, "The vault", d(cb.getVault())));
        } else {
            card.getChildren().add(keyRow(keySwatch(Palette.MONEY_DARK, "window " + d(cb.getAdvancesToBank())),
                    keySwatch(Palette.MONEY_LIGHT, "the treasury " + d(cb.getAdvancesToTreasury())),
                    keySwatch(Palette.MONEY, "the city's paper " + d(cb.getPaperHeld())),
                    keySwatch(Palette.ORE, "the vault " + d(cb.getVault()))));
        }
        card.getChildren().add(cardLine("What it owes - M0", d(m0), null));
        card.getChildren().add(segmentBar(owes, scale, null, 0, 14));
        if (narrow()) {
            card.getChildren().add(partLine(Palette.MONEY_DARK, false, "Reserves: the money it has made", d(cb.getReserves())));
            card.getChildren().add(partLine(Palette.MONEY, false, "Currency in circulation", d(cb.getCurrency())));
            // The equity is the head's ITS EQUITY; here it is the last part of what it owes, when it has any.
            if (equity > 0) card.getChildren().add(Kept.scope("equity part", () -> partLine(Palette.TEXT_SPENT, false, "Equity", d(equity))));
            else card.getChildren().add(Kept.scope("equity line", () -> cardLine("Equity", d(equity), equity < 0 ? Palette.BAD : null)));
        } else {
            card.getChildren().add(Kept.scope("owesKey", () -> keyRow(keySwatch(Palette.MONEY_DARK, "reserves " + d(cb.getReserves())),
                    keySwatch(Palette.MONEY, "currency " + d(cb.getCurrency())),
                    equity > 0 ? keySwatch(Palette.TEXT_SPENT, "equity") : null)));
            card.getChildren().add(cardLine("Equity", d(equity), equity < 0 ? Palette.BAD : null));
        }
        if (cb.vaultSpent() > 0) card.getChildren().add(Kept.scope("spent", () -> muted("spent defending the currency since founding "
                + d(-cb.vaultSpent()))));
        // CBK1 (2026-11-26): the central bank has pages of its own in the Bank tab; this card is the way to them.
        card.getChildren().add(Kept.scope("central pages", () -> doorPill("The central bank's own pages · Bank › Central bank", Icons.BANK,
                Palette.MONEY, () -> ui.bankScreen.openCentral(CentralBankScreen.OVERVIEW))));
        return card;
    }

    /** M2's (i): the spec's T69. */
    static final String M2_INFO = "M2 is the bank's deposits - the households', the businesses' and the world's - plus "
            + "currency, which nobody here holds. It grows when the bank lends on into somebody's account or the "
            + "treasury spends money that was printed for it; it does not grow when the central bank lends to the bank.";

    /** WHAT THE PUBLIC HOLDS: M2 as a bar of its parts, and M0 beside it. */
    VBox publicCard(CentralBank cb) {
        Game g = ui.game;
        Bank bank = g.getBank();
        // M2 and M0 are the head's in the panel: the card there is the bar of M2's parts and a line each.
        boolean narrow = narrow();
        VBox card = card(caption("WHAT THE PUBLIC HOLDS - M2", M2_INFO, narrow ? null : hint("made: " + d(cb.m0()))));
        if (!narrow) card.getChildren().add(figure(d(g.getM2()), 22, Palette.TEXT_HEAD));
        card.getChildren().add(segmentBar(List.of(
                seg(g.getHouseholdDeposits(), Palette.PEOPLE, "the households' deposits " + d(g.getHouseholdDeposits())),
                seg(g.getSectorDeposits(), Palette.BUSINESS, "the businesses' deposits " + d(g.getSectorDeposits())),
                seg(bank.getForeignDeposits(), Palette.ORE, "money from abroad on deposit " + d(bank.getForeignDeposits())),
                seg(cb.getCurrency(), Palette.MONEY_LIGHT, "currency " + d(cb.getCurrency()))), 0, null, 0, 14));
        if (narrow) {
            card.getChildren().add(partLine(Palette.PEOPLE, false, "Households' deposits", d(g.getHouseholdDeposits())));
            card.getChildren().add(partLine(Palette.BUSINESS, false, "Businesses' deposits", d(g.getSectorDeposits())));
            card.getChildren().add(partLine(Palette.ORE, false, "Money from abroad on deposit", d(bank.getForeignDeposits())));
            card.getChildren().add(partLine(Palette.MONEY_LIGHT, false, "Currency", d(cb.getCurrency())));
            return card;
        }
        card.getChildren().add(keyRow(keySwatch(Palette.PEOPLE, "households " + d(g.getHouseholdDeposits())),
                keySwatch(Palette.BUSINESS, "businesses " + d(g.getSectorDeposits())),
                keySwatch(Palette.ORE, "from abroad " + d(bank.getForeignDeposits())),
                keySwatch(Palette.MONEY_LIGHT, "currency " + d(cb.getCurrency()))));
        card.getChildren().add(cardLine("M0 - what the central bank has made", d(cb.m0()), null));
        return card;
    }

    /** THIS MONTH: the money made and the money destroyed, each a bar of its parts on one scale, and what M0 moved by. */
    VBox thisMonthCard(CentralBank cb) {
        double scale = Math.max(cb.getIssued(), cb.getRetired());
        if (!(scale > 0)) scale = 1;
        VBox card = card(caption("THIS MONTH", null, hint("M0 moved by " + signedD(cb.getM0Moved()))));
        card.getChildren().add(cardLine("Money made", d(cb.getIssued()), null));
        card.getChildren().add(segmentBar(List.of(
                seg(cb.getInterestOnReserves(), Palette.MONEY_DARK, "interest on reserves " + d(cb.getInterestOnReserves())),
                seg(cb.getAdvancedToBank(), Palette.MONEY, "lent at the window " + d(cb.getAdvancedToBank())),
                seg(cb.getAdvancedToTreasury(), Palette.MONEY_LIGHT, "printed for the treasury " + d(cb.getAdvancedToTreasury())),
                seg(cb.getRemitted(), Palette.PEOPLE, "remitted to the treasury " + d(cb.getRemitted())),
                seg(cb.getBoughtPaper(), Palette.ORE, "paid for the city's paper it bought " + d(cb.getBoughtPaper()))),
                scale, null, 0, 12));
        card.getChildren().add(keyRow(keySwatch(Palette.MONEY_DARK, "interest on reserves"),
                keySwatch(Palette.MONEY, "the window"), keySwatch(Palette.MONEY_LIGHT, "printed for the treasury"),
                keySwatch(Palette.PEOPLE, "remitted to the treasury"), keySwatch(Palette.ORE, "paper it bought")));
        card.getChildren().add(cardLine("Money destroyed", d(cb.getRetired()), null));
        card.getChildren().add(segmentBar(List.of(
                seg(cb.getSoldPaper(), Palette.ORE, "paid it for paper it sold " + d(cb.getSoldPaper())),
                seg(cb.getPaperCoupons(), Palette.MONEY_DARK, "coupons on its paper " + d(cb.getPaperCoupons())),
                seg(cb.getPaperRedeemed(), Palette.MONEY, "principal on its paper " + d(cb.getPaperRedeemed())),
                seg(cb.getBoughtBack(), Palette.MONEY_LIGHT, "its paper the city bought back " + d(cb.getBoughtBack()))),
                scale, null, 0, 12));
        card.getChildren().add(keyRow(keySwatch(Palette.ORE, "paper it sold"), keySwatch(Palette.MONEY_DARK, "coupons"),
                keySwatch(Palette.MONEY, "principal"), keySwatch(Palette.MONEY_LIGHT, "bought back")));
        card.getChildren().add(muted("Since founding: printed for the treasury " + d(cb.getPrintedLifetime())
                + " · remitted to it " + d(cb.getRemittedLifetime())));
        return card;
    }

    /** History's money series as a small chart without the controls, on the last ten years (ChartModel.DEFAULT_RANGE) or the whole history while it is younger - TimeChart, as Government's Output draws it. */
    VBox smallChart(String title, HistorySave h, String[] keys, String[] names, String[] colours) {
        return smallChart(title, h, keys, names, colours, "money");
    }

    /** ...in another of History's units ("percent" for a rate or a trust; CBK1's central bank History page): its figures and its axis in that unit's own words. */
    VBox smallChart(String title, HistorySave h, String[] keys, String[] names, String[] colours, String unit) {
        return smallChart(title, h, keys, names, colours, unit, 560, 140);
    }

    /** ...at a size of its own: the panel's Money page draws it a card's width across (UX11). */
    VBox smallChart(String title, HistorySave h, String[] keys, String[] names, String[] colours, String unit, double width, double height) {
        List<TimeChart.Line> lines = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            lines.add(new TimeChart.Line(keys[i], names[i], colours[i], 0, h.aligned(keys[i]),
                    v -> HistoryScreen.plotScale(unit, v), v -> ui.historyScreen.fmtUnit(unit, v), ""));
        }
        // Kept (KP5), as the Bank's charts are: made once in its scope, told its data and its size at every draw.
        TimeChart chart = Kept.of(TimeChart.class, () -> new TimeChart(new ChartModel(), java.util.Set.of(), false));
        chart.setData(h.getMonth(), lines, HistoryScreen.axisFor(unit), null, false, false, null,
                List.of(), List.of(), List.of(), "no months recorded yet");
        chart.setSize(width, height);
        javafx.scene.layout.FlowPane key = keyRow();
        for (int i = 0; i < keys.length; i++) {
            final int at = i;
            key.getChildren().add(Kept.scope("key:" + names[at], () -> keySwatch(colours[at], names[at])));
        }
        return card(caption(title, null), chart, key);
    }

    /* =====================================================================
       THE BOND MARKET (0.7.12; redrawn 0.7.32)

       The businesses' bonds, not the city's: who borrows on the market, and
       who lends to them? Four figures, who holds them as one bar, a card an
       issuer, the month and the order books; a bond's book as its facts and
       its depth - bids and asks either side of the price, face as length.
       The tables are behind "details". On the Finances tab because it is a
       market beside the city's own paper; a sector's own bonds are on its
       Cash & debt page, the bank's on its Lending page, the world's on the
       Trade tab. Every figure is the market's own getter (BondMarket),
       tinted the businesses' violet (the spec's D12).
       ===================================================================== */

    /** A bond's price, per 100 of face. */
    static String per100(double price) {
        return Double.isFinite(price) && price > 0 ? String.format("%.2f", price * 100) : "—";
    }

    /** No bond outstanding: the spec's T70. */
    static final String NO_BONDS = "None outstanding. A business sells a bond when the book would take it for no more "
            + "than the bank's loan costs, its issuing costs spread over its ten years; a small amount goes to the bank, "
            + "because the fixed part of those costs makes a small bond dear.";

    /** The prices' (i): the spec's T71. */
    static final String PRICES_INFO = "The price is per 100 of face, at the last trade on its book; * where it has not "
            + "traded yet, what it is worth at the city's curve for the months it has left and what a holder expects "
            + "to lose on its issuer a year. The yield is the one that price gives.";

    /** The order books' (i): the spec's T74. */
    static final String BOOKS_INFO = "Everybody posts buy and sell orders at prices, and an order fills only when it "
            + "meets one on the other side, at the price of the one that was there first; the rest wait, and nobody has "
            + "to trade. The households buy by the rule they buy the city's paper by, the companies with idle cash and "
            + "the world by the rules that send money where the return is, and the bank only at the yield an equal loan "
            + "would earn it. Orders are good for a month: each is posted again from that month's rates. A household "
            + "short of money sells into what rests there when that is cheaper than borrowing, and waits when it is not.";

    /** The bonds' holders, in a bar's order: the households, the bank, the companies, the world, the city's fund. */
    static final String[] BOND_HOLDERS = {"households", "the bank", "companies", "the world", "the city's fund"};
    /** ...and their colours on it. */
    static final String[] BOND_HOLDER_COLOURS = {Palette.PEOPLE, Palette.MONEY, Palette.BUSINESS, Palette.ORE, Palette.MONEY_DARK};

    /** A holders bar over five amounts, each keyed when `key` is set. */
    Node holdersBar(double[] held, double band, boolean key) {
        List<Segment> parts = new ArrayList<>();
        double all = 0;
        for (double v : held) all += v;
        javafx.scene.layout.FlowPane k = key ? keyRow() : null;
        for (int i = 0; i < held.length; i++) {
            final int at = i;
            String share = all > 0 ? " · " + pc(held[i] / all) : "";
            parts.add(seg(held[i], BOND_HOLDER_COLOURS[i], BOND_HOLDERS[i] + " " + d(held[i]) + share));
            // Kept (KP5): a holder that holds nothing has no entry, so each entry is a scope keyed by who it is.
            if (key && held[i] >= Money.NOTHING) k.getChildren().add(Kept.scope("holder:" + at, () -> keySwatch(BOND_HOLDER_COLOURS[at],
                    BOND_HOLDERS[at] + " " + d(held[at]) + share)));
        }
        Region bar = segmentBar(parts, 0, null, 0, band);
        return key ? Kept.column(6, bar, k) : bar;
    }

    void bondMarketPage(VBox page) {
        Game g = ui.game;
        BondMarket market = g.getBondMarket();
        // Kept (KP5): each part of the page is a scope of its own. The four figures of the market are the page's head's (UX11).
        if (market.getBonds().isEmpty()) {
            page.getChildren().add(Kept.scope("none", () -> card(caption("EVERY ISSUE", null), line(NO_BONDS))));
            if (!narrow()) {
                Node month = Kept.scope("month", () -> bondMonthCard(market)), books = Kept.scope("books", () -> orderBooksCard(market));
                page.getChildren().add(Kept.scope("pair", () -> pair(month, books)));
            }
            return;
        }
        page.getChildren().add(Kept.scope("holders", () -> card(caption("WHO HOLDS THEM", PRICES_INFO), holdersBar(new double[] {
                market.faceHeldByHouseholds(), market.faceHeldByBank(), market.faceHeldByCompanies(),
                market.faceHeldByWorld(), market.faceHeldByCity()}, 16, true))));
        if (narrow()) {
            page.getChildren().add(Kept.scope("issuers", () -> issuersCard(g, market)));
            page.getChildren().add(Kept.scope("month", () -> bondMonthCard(market)));
            return;
        }
        page.getChildren().add(Kept.scope("table", () -> issuesCard(g)));
        Node month = Kept.scope("month", () -> bondMonthCard(market));
        Node books = Kept.scope("books", () -> orderBooksCard(market));
        page.getChildren().add(Kept.scope("pair", () -> pair(month, books)));
    }

    /** The words the bond market's boxes were asked for: a bond by its issuer, its number, its year (UX11). */
    String bondAsked = "";

    /** The key under which every bond is a row of its own, by when it falls due. */
    static final String EVERY_BOND = "bonds:each";

    /** How the issues are laid, as the switch has them. */
    static final String[] ISSUES_BY = {"By business", "By due date"};

    /** The box a bond is found with; Enter opens the first of those it has found (`found`: the table it is over). */
    private javafx.scene.control.TextField bondBox(double wide, java.util.function.Supplier<SheetTable.Sheet> found) {
        return searchBox(bondAsked, "Find a bond: business, #number, coupon, year due", wide, typed -> {
            bondAsked = typed;
            showFinanceMenu();
        }, () -> {
            if (bondAsked.isBlank() || !found.get().openFirst()) if (ui.rootMenu != null) ui.rootMenu.requestFocus();
        });
    }

    /** EVERY ISSUE as a table (UX11, mockup 3): a business a row that opens to its bonds, or every bond by its date, found by a word, the market's totals under them. */
    private VBox issuesCard(Game g) {
        boolean flat = open.contains(EVERY_BOND);
        HBox by = Settings.cells(ISSUES_BY, ISSUES_BY[flat ? 1 : 0], pick -> {
            if (ISSUES_BY[1].equals(pick)) open.add(EVERY_BOND);
            else open.remove(EVERY_BOND);
            showFinanceMenu();
        });
        java.util.function.Supplier<SheetTable.Sheet> found = () -> FinanceSheets.issues(g, bondAsked, flat, open, this::foldRow, this::openBondBook);
        HBox top = Kept.row(14, Kept.scope("find", () -> bondBox(360, found)), by);
        top.setAlignment(Pos.CENTER_LEFT);
        SheetTable.Sheet sheet = found.get();
        VBox card = card(caption("EVERY ISSUE", PRICES_INFO, hint("a click on a business opens its bonds · a click on a bond opens its book")), top);
        card.getChildren().add(Kept.scope("sheet", () -> SheetTable.of(sheet, open.contains("bonds:all"), () -> foldRow("bonds:all"))));
        if (sheet.lines() == 0) card.getChildren().add(Kept.scope("nothing", () -> line("No bond has \"" + bondAsked.trim() + "\" in its name.")));
        return card;
    }

    /** A row that opens pressed: open, or shut again. */
    private void foldRow(String key) {
        if (!open.remove(key)) open.add(key);
        showFinanceMenu();
    }

    /** A bond's book opened from a table. */
    void openBondBook(int id) {
        bookBondId = id;
        bondAsked = "";
        open("The bond market", "A bond's book", null);
    }

    /** How many of the market's businesses the panel names. */
    static final int ISSUERS_NAMED = 6;

    /** THE LARGEST ISSUERS in the panel, and the way to the whole table. */
    private VBox issuersCard(Game g, BondMarket market) {
        List<BondMarket.Issuer> issuers = market.byIssuer();
        VBox card = card(caption("THE LARGEST ISSUERS", "The businesses that owe most on their bonds, by face. A click on one opens its largest bond's book."));
        for (int i = 0; i < Math.min(ISSUERS_NAMED, issuers.size()); i++) {
            BondMarket.Issuer is = issuers.get(i);
            card.getChildren().add(Kept.scope("issuer:" + is.issuer(), () -> issuerRow(is)));
        }
        card.getChildren().add(Kept.scope("total", () -> PanelPieces.line("The bond market", d(market.totalFace()), null, true)));
        int n = market.getBonds().size();
        card.getChildren().add(Kept.scope("wide", () -> PanelPieces.openWide(ui, n == 1 ? "The one bond, its price and who holds it" : "All " + n + " bonds, each with its price and who holds it",
                "By business or by due date, with a box to find one; and what the order books did.")));
        return card;
    }

    private HBox issuerRow(BondMarket.Issuer is) {
        Sector sector = ui.game.getSectors().byKey(is.issuer());
        Label name = words(is.issuer(), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        Label sub = words(is.bonds() + (is.bonds() == 1 ? " bond" : " bonds") + " · next due " + CityCalendar.formatShort(is.nearestMaturity()), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        VBox said = Kept.column(0, name, sub);
        said.setMinWidth(0);
        HBox.setHgrow(said, Priority.ALWAYS);
        Label coupons = Kept.label(Math.abs(is.highCoupon() - is.lowCoupon()) < 5e-5 ? pct2(is.lowCoupon()) : pct2(is.lowCoupon()) + "–" + pct2(is.highCoupon()));
        coupons.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        coupons.setMinWidth(Region.USE_PREF_SIZE);
        VBox right = Kept.column(0, figure(d(is.face()), Palette.SIZE_HEADING, Palette.TEXT_HEAD), coupons);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(8, iconSquare(Icons.ofSector(sector), Palette.BUSINESS, 24, 13), said, right);
        row.setAlignment(Pos.CENTER_LEFT);
        String rest = "-fx-padding: 3 4 3 4; -fx-background-radius: 4; -fx-cursor: hand;";
        row.setStyle(row.isHover() ? rest + " -fx-background-color: " + Palette.CONTROL + ";" : rest);
        Kept.give(row.onMouseEnteredProperty(), e -> row.setStyle(rest + " -fx-background-color: " + Palette.CONTROL + ";"));
        Kept.give(row.onMouseExitedProperty(), e -> row.setStyle(rest));
        Kept.give(row.onMouseClickedProperty(), e -> openBondBook(is.largestId()));
        return row;
    }

    /** THIS MONTH on the bond market: sold, coupons, repaid, written off, and the last issue. */
    VBox bondMonthCard(BondMarket market) {
        VBox card = card(caption("THIS MONTH", null));
        // Kept (KP5): a row drawn only sometimes is a scope of its own, so it shifts none after it - and the last issue's muted line,
        // which carries the width the label before it had if it is not.
        card.getChildren().add(cardLine(String.format("Sold, %d issue%s", market.getIssues(), market.getIssues() == 1 ? "" : "s"),
                d(market.getIssuedFace()), null));
        if (market.getIssuedCosts() > 0) {
            card.getChildren().add(Kept.scope("costs", () -> cardLine("...its costs, paid to the bank as underwriter", d(market.getIssuedCosts()),
                    Palette.TEXT_MUTED)));
        }
        card.getChildren().add(cardLine("Coupons paid", d(market.getCouponsPaid()), null));
        if (market.getPrincipalRepaid() > 0) card.getChildren().add(Kept.scope("repaid", () -> cardLine("Repaid at maturity", d(market.getPrincipalRepaid()), null)));
        if (market.getWrittenOffThisMonth() > 0) {
            card.getChildren().add(Kept.scope("writtenOff", () -> cardLine("Written off in defaults", d(market.getWrittenOffThisMonth()), Palette.BAD,
                    String.format("The households lost %s of it, the bank %s, the companies %s and the world %s. A "
                                    + "defaulted bank loan gets back more of what it is owed than a defaulted bond does.",
                            d(market.getLossHouseholds()), d(market.getLossBank()), d(market.getLossCompanies()),
                            d(market.getWorldWrittenOff())))));
        }
        if (market.getLastIssuer() != null) {
            card.getChildren().add(Kept.scope("last", () -> muted(String.format("The last issue: %s sold %s of %d-year bonds at %.2f%%, against the "
                            + "bank's %.2f%%, in %s.", market.getLastIssuer(), d(market.getLastIssueFace()),
                    CorporateBond.TERM_MONTHS / 12, market.getLastIssueCoupon() * 100, market.getLastIssueLoanRate() * 100,
                    CityCalendar.format(market.getLastIssueMonth())))));
        }
        return card;
    }

    /** THE ORDER BOOKS, last month: offered for sale, how much of it sold, and how many sellers waited. */
    VBox orderBooksCard(BondMarket market) {
        VBox card = card(caption("THE ORDER BOOKS, LAST MONTH", BOOKS_INFO));
        card.getChildren().add(cardLine("Offered for sale", d(market.getLastPostedSell()), null));
        card.getChildren().add(cardLine("...of it sold", market.getLastPostedSell() > 0
                ? d(market.getLastFilled()) + " · " + pc(market.getLastFilled() / market.getLastPostedSell()) : "—", null));
        if (market.getLastPostedSell() > 0) {
            card.getChildren().add(Kept.scope("sold", () -> segmentBar(List.of(seg(market.getLastFilled(), Palette.BUSINESS, "sold " + d(market.getLastFilled()))),
                    market.getLastPostedSell(), null, 0, 8)));
        }
        card.getChildren().add(line(market.getLastSellsPosted() > 0
                ? String.format("%,d of %,d sellers waited", market.getLastSellsWaited(), market.getLastSellsPosted())
                : "nobody offered to sell"));
        return card;
    }

    /** The bond whose book is open, by its number; the largest one when it has gone. */
    int bookBondId = -1;

    /** A bond's book's (i): the spec's T75, T77 and T78. */
    static final String DEPTH_INFO = "What rests on the book after the month's step: a bid under every ask, since "
            + "whatever could meet has already traded. Bids at the left, in the money blue; asks at the right, in "
            + "violet; the length is the face at that price, its yield on hover. The orders are withdrawn at next "
            + "month's step and posted again.";

    void bondBookPage(VBox page) {
        Game g = ui.game;
        BondMarket market = g.getBondMarket();
        int month = g.getMonth();
        List<CorporateBond> bonds = new ArrayList<>(market.getBonds());
        // Kept (KP5): each part of the page is a scope of its own.
        if (bonds.isEmpty()) {
            page.getChildren().add(Kept.scope("none", () -> card(caption("A BOND'S BOOK", null), line("No bond outstanding, so no book."))));
            return;
        }
        CorporateBond b = openBond();
        OrderBook book = market.bookOf(b);
        Node pick = Kept.scope("pick", () -> pickCard(g, b));
        VBox facts = Kept.scope("facts", () -> card(caption(FinanceSheets.bondName(b).toUpperCase(), String.format(
                        "Its issuer's firms default at %s a year at its leverage, and a holder of its bonds loses %.0f%% of "
                                + "what defaults, where the bank's loans lose %.0f%% - what bonds and loans have given back "
                                + "on average, 1987-2024.", BankScreen.defaultShare(market.defaultRate(b.issuer(), 0, 0)),
                        BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT * 100, BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT * 100)),
                cardLine("Sold", CityCalendar.format(b.issueMonth()), null),
                cardLine("Matures", CityCalendar.format(b.maturityMonth()) + " (" + CityCalendar.until(month, b.maturityMonth()) + ")", null),
                // Its worth, its yield and its last trade are the page's head's (UX11).
                holdersBar(new double[] {b.households(), b.bank(), b.companiesTotal(), b.world(), b.city()}, 10, true)));
        Node depth = Kept.scope("depth", () -> card(caption("DEPTH", DEPTH_INFO), depthChart(book, b, month)));
        if (narrow()) {
            page.getChildren().addAll(pick, depth, facts);
            page.getChildren().add(Kept.scope("wide", () -> card(PanelPieces.openWide(ui, "Every bond to pick from, and the bids and asks as tables", "The largest first; a box finds one by its business, its number or its year."))));
            return;
        }
        VBox right = Kept.scope("right", () -> Kept.column(Palette.GAP, depth, facts));
        page.getChildren().add(Kept.scope("pair", () -> pair(pick, right)));
        page.getChildren().add(fold("bond:levels", "the bids and asks, as tables", () -> levelGrids(book, b, month)));
    }

    /** The bond whose book is open: the one picked, or the largest when it has gone; null with none out. */
    CorporateBond openBond() {
        BondMarket market = ui.game.getBondMarket();
        CorporateBond picked = market.bond(bookBondId);
        if (picked != null) return picked;
        CorporateBond most = null;
        for (CorporateBond b : market.getBonds()) if (most == null || b.face() > most.face()) most = b;
        return most;
    }

    /** How many bonds the picker lists before a word is typed, and how many the panel lists of those a word finds. */
    static final int PICKS = 10, PICKS_NARROW = 6;

    /** THE BOND: the one on show, and a box and a table to pick another from (UX11; twelve chips of 173 until then). */
    private VBox pickCard(Game g, CorporateBond b) {
        boolean asked = !bondAsked.isBlank();
        VBox card = card(caption("WHICH BOND", "Every bond the businesses have out, the largest first. Type a business, a number (\"#142\"), a coupon (\"5.25%\") or the year it falls due; Enter opens the first found."));
        if (narrow()) {
            card.getChildren().add(Kept.scope("now", () -> PanelPieces.line(FinanceSheets.bondName(b), "due " + CityCalendar.formatShort(b.maturityMonth()), null, false)));
        }
        java.util.function.Supplier<SheetTable.Sheet> found = () -> FinanceSheets.bondPicker(g, bondAsked, b.id(), this::openBondBook);
        card.getChildren().add(Kept.scope("find", () -> bondBox(narrow() ? PanelPieces.CARD_WIDE : 420, found)));
        if (narrow() && !asked) return card;
        SheetTable.Sheet sheet = found.get();
        if (sheet.lines() == 0) {
            card.getChildren().add(Kept.scope("nothing", () -> line("No bond has \"" + bondAsked.trim() + "\" in its name.")));
            return card;
        }
        int shown = open.contains("bonds:picks") ? 0 : narrow() ? PICKS_NARROW : PICKS;
        card.getChildren().add(Kept.scope("picks", () -> SheetTable.of(sheet, shown, () -> foldRow("bonds:picks"))));
        return card;
    }

    /** The book's depth: a row a price level, the asks over the bids, best nearest the middle; bids drawn leftward, asks rightward, face as length. */
    Node depthChart(OrderBook book, CorporateBond b, int month) {
        List<OrderBook.Level> bids = book.levels(OrderBook.Side.BUY), asks = book.levels(OrderBook.Side.SELL);
        int shown = 10;
        double most = 0;
        for (int i = 0; i < Math.min(shown, bids.size()); i++) most = Math.max(most, bids.get(i).quantity());
        for (int i = 0; i < Math.min(shown, asks.size()); i++) most = Math.max(most, asks.get(i).quantity());
        if (bids.isEmpty() && asks.isEmpty()) return Kept.scope("nobody", () -> line("Nobody is bidding and nobody is selling."));
        final double widest = most;
        // Kept (KP5): a level is a scope keyed by its side and price; what is missing is a scope of its own.
        VBox rows = Kept.column(2);
        List<OrderBook.Level> askRows = new ArrayList<>(asks.subList(0, Math.min(shown, asks.size())));
        java.util.Collections.reverse(askRows);
        // (a level is the Nth best of its side, whatever its price is this month)
        for (int i = 0; i < askRows.size(); i++) {
            OrderBook.Level l = askRows.get(i);
            rows.getChildren().add(Kept.scope("ask:" + i, () -> depthRow(l, false, widest, b, month)));
        }
        if (asks.isEmpty()) rows.getChildren().add(Kept.scope("noAsks", () -> muted("nobody is selling")));
        if (bids.isEmpty()) rows.getChildren().add(Kept.scope("noBids", () -> muted("nobody is bidding")));
        for (int i = 0; i < Math.min(shown, bids.size()); i++) {
            OrderBook.Level l = bids.get(i);
            final int at = i;
            rows.getChildren().add(Kept.scope("bid:" + at, () -> depthRow(l, true, widest, b, month)));
        }
        rows.getChildren().add(Kept.scope("key", () -> keyRow(keySwatch(Palette.MONEY, "bids"), keySwatch(Palette.BUSINESS_LIGHT, "asks"))));
        return rows;
    }

    /** One price level of the depth chart. */
    Node depthRow(OrderBook.Level l, boolean bid, double most, CorporateBond b, int month) {
        double side = narrow() ? 180 : 200;
        double w = most > 0 ? Math.max(2, l.quantity() / most * side) : 2;
        Region bar = Kept.region();
        bar.setMinSize(w, 12);
        Pieces.prefSize(bar, w, 12);
        bar.setMaxSize(w, 12);
        bar.setStyle("-fx-background-color: " + (bid ? Palette.MONEY : Palette.BUSINESS_LIGHT) + "; -fx-background-radius: 2;");
        HBox left = Kept.row(0), right = Kept.row(0);
        left.setMinWidth(side);
        left.setPrefWidth(side);
        right.setMinWidth(side);
        right.setPrefWidth(side);
        left.setAlignment(Pos.CENTER_RIGHT);
        right.setAlignment(Pos.CENTER_LEFT);
        (bid ? left : right).getChildren().add(bar);
        Label price = figure(per100(l.price()), Palette.SIZE_LABEL, Palette.TEXT_HEAD);
        price.setMinWidth(70);
        price.setAlignment(Pos.CENTER);
        HBox row = Kept.row(6, left, price, right);
        row.setAlignment(Pos.CENTER_LEFT);
        // Kept (KP5): the row's own tooltip (Kept.tip), its words set each draw.
        Kept.tip(row, String.format("%s at %s per 100 · yields %s · %s · %d order%s", bid ? "bid" : "asked",
                per100(l.price()), pct2(CorporateBond.yieldAtPrice(b.coupon(), b.remainingMonths(month), l.price())),
                d(l.quantity()), l.orders(), l.orders() == 1 ? "" : "s"), 150);
        return row;
    }

    /** The old page's bid and ask tables, in the fold. */
    Node levelGrids(OrderBook book, CorporateBond b, int month) {
        VBox c = column();
        for (OrderBook.Side side : OrderBook.Side.values()) {
            boolean bids = side == OrderBook.Side.BUY;
            List<OrderBook.Level> levels = book.levels(side);
            // Kept (KP5): a side is a scope of its own, and a level of it one keyed by its price.
            Kept.scope("side:" + side, () -> {
                c.getChildren().add(subHead(bids ? "Bids, best first" : "Asks, best first"));
                if (levels.isEmpty()) {
                    c.getChildren().add(Kept.scope("nobody", () -> sentence(bids ? "Nobody is bidding." : "Nobody is selling.", Palette.TEXT_MUTED)));
                    return;
                }
                GridPane t = grid(new double[] {110, 90, 120, 80}, rightAfterFirst(4));
                gridHead(t, "price per 100", "its yield", "face", "orders");
                int line = 1;
                for (OrderBook.Level level : levels) {
                    if (line > 12) break;
                    final int at = line;
                    Kept.scope("level:" + at, () -> {
                        t.add(gridCell(per100(level.price()), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, at);
                        t.add(gridCell(pct2(CorporateBond.yieldAtPrice(b.coupon(), b.remainingMonths(month), level.price())),
                                Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 1, at);
                        t.add(gridCell(d(level.quantity()), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 2, at);
                        t.add(gridCell(String.valueOf(level.orders()), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 3, at);
                    });
                    line++;
                }
                c.getChildren().add(t);
            });
        }
        return c;
    }

    /* =====================================================================
       THE CITY'S FUND (0.7.14; redrawn 0.7.32; its own class since 0.7.39)

       Jerus: "Rule plus your hand". Its pages - Portfolio, Search, a page a
       security with the order ticket, Activity, and Rules & cash - are
       FundScreen's since 0.7.39 (the project's spec-fund-0739.md, 4): the
       tab dispatches the area to it, and its head on a security's page.
       What stays here is the amount PAY IN, DRAW OUT asks for, so that it
       outlives the clock's redraws as it did, and the hub's area card.
       ===================================================================== */

    /** What the player's hand is asking to pay into the fund or draw out of it, on Rules & cash (FundScreen.moveCard()). */
    double fundAsk = 0;

    /* =====================================================================
       THE DEBT RESULT

       Issuing the paper a screen asked for, and the page that says what was
       raised. The borrow page comes through here; the two offers the build
       screen makes when the treasury is short do not - each books its own
       quote on Game and places the run (BuildScreen's runOffers(), since
       0.7.40). Its own section since 2026-09-18, on the way out of
       the stat card and into the finances screen.

       A RECEIPT SINCE 0.7.32 (the spec's D13, B11): "Finances › Issued" reads
       the quote it booked - the one the card showed, which Game's booking
       struck again on the same city and returned the summary of - rather
       than printing that summary in a fixed-width font with every digit and
       a dollar bond's face as local money. The summary is still Game's
       return value and the log's, unchanged.
       ===================================================================== */

    /** Shows the terms the player just agreed to: the quote booked as a receipt, and the ladder with it on the books; or what the booking said when nothing was booked. */
    void showDebtResultMenu(DebtQuote quote, boolean foreign, String money, String summary, String moved) {
        // Kept (KP5): its own screen name over the screen's pool, so it arrives afresh and a month that lands while it is open
        // redraws it over its own nodes.
        ui.keepMenu("showDebtResultMenu", () -> showDebtResultMenu(quote, foreign, money, summary, moved), pool,
                () -> drawDebtResult(quote, foreign, money, summary, moved));
    }

    /** The receipt itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs kept and built new. */
    void drawDebtResult(DebtQuote quote, boolean foreign, String money, String summary, String moved) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        VBox page = Kept.scope("page", () -> {
            VBox p = widePage();
            boolean booked = quote != null && summary != null && summary.endsWith(quote.summary());
            if (!booked) {
                p.getChildren().add(Kept.scope("nothing", () -> card(caption("NOTHING WAS ISSUED", null),
                        line(summary == null ? "Nothing issued." : summary.trim()))));
            } else {
                java.util.function.DoubleFunction<String> w = foreign ? figuresIn(money) : this::d;
                int month = g.getMonth();
                Auction.Result sale = quote.auction();
                // A reopened line falls due on the line's date: the auction's months are the line's left.
                int months = sale != null && !sale.isEmpty() ? sale.ask().months()
                        : "Note".equals(quote.instrument()) ? quote.duration() : quote.duration() * 12;
                String first = summary.substring(0, Math.max(0, summary.indexOf('\n'))).trim();
                // Kept (KP5): each row the receipt has only sometimes is a scope of its own.
                Node receipt = Kept.scope("receipt", () -> {
                    HBox sold = Kept.scope("sold", () -> sale != null && !sale.isEmpty() ? cardLine("Sold at auction", String.format("stopped at %s, %s over fair, "
                            + "covered %s", pct3(sale.stop()), bp(sale.tail()), Formats.times(sale.cover())), null) : null);
                    HBox unsold = Kept.scope("unsold", () -> sale != null && sale.shortSale() ? cardLine("Asked for, and not sold", w.apply(sale.shortBy()) + " of "
                            + w.apply(sale.ask().face()), Palette.BAD_SOFT) : null);
                    HBox due = Kept.scope("due", () -> "Serial".equals(quote.instrument())
                            ? cardLine("Principal", "repaid in " + Math.max(1, quote.duration()) + " annual slices", null)
                            : "Linked".equals(quote.instrument())
                            ? cardLine("Falls due, the indexed principal", CityCalendar.format(month + months) + " · never under the face", null)
                            : cardLine("Falls due, the whole face", CityCalendar.format(month + months), null));
                    Label inMoney = Kept.scope("money", () -> foreign ? line(upFirst("in " + moneyWords(money)) + ", at " + perMoney(money, ledger.rateOf(money)) + ".") : null);
                    // A press a month turned under is booked at that month's quote (UX15): it says so first.
                    Label turned = Kept.scope("moved", () -> moved == null ? null : line(moved));
                    return card(caption(first.isEmpty() ? "ISSUED" : first.toUpperCase(), null),
                            turned, sold, unsold,
                            cardLine("Face - what the city owes", w.apply(quote.faceValue()), null),
                            cardLine("Cash received", w.apply(quote.cashReceived()), null),
                            cardLine("Issued at", String.format("%.2f of par", quote.pricePerPar()), null),
                            cardLine("Coupon", quote.monthlyInterest() > 0
                                    ? w.apply(quote.monthlyInterest()) + " a month"
                                            + ("Term".equals(quote.instrument()) ? ", " + couponWords(quote.couponRate()) + " on the face"
                                                    : "Serial".equals(quote.instrument()) ? ", " + pct3(quote.couponRate()) + " on what is left"
                                                    // CD5: a floater's coupon field is its margin, a linker's its real coupon (never couponRate(), which backs out the whole coupon at today's dial and index).
                                                    : "Float".equals(quote.instrument()) ? " at today's dial, " + marginWords(quote.coupon()) + ", reset monthly"
                                                    : "Linked".equals(quote.instrument()) ? " at today's index, " + couponWords(quote.coupon()) + " real, on an indexed principal" : "")
                                    : "none - the discount is the lender's return", null),
                            due,
                            cardLine(totalWords(instrument(quote.instrument())), w.apply(quote.totalCost()), null),
                            inMoney,
                            // A dollar quote's rates are the world's for this paper, not the city's own.
                            line(foreign ? String.format("Priced at %s on the world's curve (%s before this issue); the city's "
                                            + "own rate is %s.", pct2(quote.marketRate()), pct2(quote.rateBefore()),
                                            pct2(g.getInterestRate()))
                                    : String.format("The city's rate is now %s (it was %s).", pct2(g.getInterestRate()),
                                            pct2(quote.rateBefore()))));
                });
                p.getChildren().add(Kept.scope("pair", () -> pair(receipt, null)));
                p.getChildren().add(Kept.scope("ladder", () -> {
                    DebtManager.Ladder ladder = ledger.ladder(month);
                    return card(caption("THE LADDER, WITH IT ON THE BOOKS", LADDER_INFO),
                            ladderChart(ladder, null, null, 200), ladderKey(ladder, null, null));
                }));
            }
            return p;
        });
        String back = foreign ? "Abroad" : "At home";
        VBox frame = Kept.column(Palette.GAP, Kept.scope("head", () -> pageHead("Finances", Palette.MONEY, () -> open(null, null, null),
                "Issued", null, backDoor("Borrow", () -> open("Borrow", back, null)))));
        frameOver(frame, page);
    }
}
