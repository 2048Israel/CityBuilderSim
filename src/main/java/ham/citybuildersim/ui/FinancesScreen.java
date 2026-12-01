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
    private final UserInterface ui;

    FinancesScreen(UserInterface ui) {
        this.ui = ui;
        this.fundScreen = new FundScreen(ui, this);
        this.borrowChips = new CapChips(() -> borrowCap, cap -> borrowCap = cap, this::showFinanceMenu, ui::redrawSoon);
        this.rolloverChips = new CapChips(() -> ui.game.getRolloverCap(), cap -> ui.game.setRolloverCap(cap),
                this::showFinanceMenu, ui::redrawSoon);
    }

    /** The city's fund's pages and a security's (0.7.39): the area is drawn by its own class. */
    final FundScreen fundScreen;

    /** The nodes this screen made at its last draw, handed back to it at the next (KP5; study UP4, docs/studies/spec-screens-in-place.md). */
    final Kept.Pool pool = new Kept.Pool();

    /** Every node is made new at the next draw - the pictures on the pages with them: another city opened (UserInterface.anotherCity()). */
    void forget() {
        pool.forget();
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
                        the ladder? At home, Abroad.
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

    /** The six areas, in the hub's order. */
    static final String[] AREAS = {"The position", "The book", "Borrow", "Money", "The bond market", "The city's fund"};
    /** ...and each one's icon, on its card. */
    static final String[] AREA_ICONS = {Icons.FINANCES, Icons.PAPER, Icons.COIN, Icons.BANKNOTE, Icons.REPORTS, Icons.SAFE};

    /** The position's four pages (0.7.32: "The ladder" became the hub's hero). */
    static final String[] POSITION_PAGES = {"Overview", "Debt service", "Home & abroad", "Your rate"};
    /** ...and their icons on the chips. */
    static final String[] POSITION_ICONS = {Icons.OVERVIEW, Icons.COIN, Icons.TRADE, Icons.POLICY};
    /**
     * The book is one page since 0.7.32, a desk of lines since CD6. A line's
     * own page, LINE_PAGE, and Close it now's, CLOSE_PAGE (CD4: it was Buy
     * back), are no chips': each is open while its piece is on the books
     * (lineOpenNow(), closeOpen()).
     */
    static final String[] BOOK_PAGES   = {"Every piece"};
    /** The page Close it now opens on, under The book (CD4): one piece's reverse auction, its ticket, its ladder and its call. */
    static final String CLOSE_PAGE     = "Close it now";
    /** Borrow's two pages: the city's own paper at home, and dollars from the world. */
    static final String[] BORROW_PAGES = {"At home", "Abroad"};
    /** ...and their icons on the chips. */
    static final String[] BORROW_ICONS = {Icons.HOMES, Icons.TRADE};
    /** The central bank's books and the money supply, on one page (0.7.0). */
    static final String[] MONEY_PAGES  = {"Money"};
    /** The businesses' bonds: every issue, and one bond's order book (0.7.12). */
    static final String[] BOND_PAGES   = {"Every issue", "A bond's book"};
    /** ...and their icons on the chips. */
    static final String[] BOND_ICONS   = {Icons.REPORTS, Icons.PAPER};
    /** The city's fund as a brokerage (0.7.39; "Holdings" and "By hand" from 0.7.14): FundScreen's four pages. */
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
       monthlyWords(), totalWords()), the receipt's coupon line, a piece's name (pieceName(); its card is a
       line's page since CD6), the hub's bar of principal by kind (DebtManager.getPrincipalOfLadderKind(): the ladder draws
       both as bonds), and Debt service's line for the uplift. The Government tab carries the rest (its spending
       list, its bridge, its debt card). The coupon field of a floater's quote is the MARGIN and of a linker's the
       real coupon: never couponRate(), which backs out the whole coupon at today's dial and index. */

    /**
     * Whether an instrument is home paper only (spec-city-debt.md 2.7): the amortizing bond, the floating-rate
     * note and the inflation-linked bond have no dollar twin, so abroad their tiles are not drawn and a page that
     * was on one is sent back to a bond.
     */
    static boolean homeOnly(Instrument kit) {
        return "Serial".equals(kit.key()) || "Float".equals(kit.key()) || "Linked".equals(kit.key());
    }

    /** How many of the kinds are on offer abroad: the ones that are not home paper only. */
    static int abroadKinds() {
        int n = 0;
        for (Instrument i : INSTRUMENTS) if (!homeOnly(i)) n++;
        return n;
    }

    /** A floater's margin over the policy rate in words (CD5): "policy + 18 bp", "policy − 15 bp", "policy flat" under half a basis point either way. */
    static String marginWords(double margin) {
        if (Math.round(margin * 10_000) == 0) return "policy flat";
        return "policy " + (margin < 0 ? "− " : "+ ") + bp(Math.abs(margin));
    }

    /** A floater's coupon laid out as it is made (CD5): "3.00% + 0.18%", the dial it follows and the margin over it; "3.00% − 0.15%" for a margin below nothing. */
    static String dialPlusMargin(double dial, double margin) {
        return pct2(dial) + (margin < 0 ? " − " : " + ") + pct2(Math.abs(margin));
    }

    /** The one of an instrument's terms nearest this. */
    static int nearestTerm(Instrument kit, int term) {
        int best = kit.terms()[0];
        for (int t : kit.terms()) if (Math.abs(t - term) < Math.abs(best - term)) best = t;
        return best;
    }

    /** An instrument by its key; the bond for a key it does not know. */
    static Instrument instrument(String key) {
        for (Instrument i : INSTRUMENTS) if (i.key().equals(key)) return i;
        return INSTRUMENTS[1];
    }

    /** The instrument's lot in the paper's own money at the month shown. */
    double lot(Instrument kit, boolean foreign) {
        return ham.citybuildersim.BondMarket.issueLot(ui.game, kit.key(), foreign ? borrowMoney : null);
    }

    /** The auction's name for an instrument's kind of paper. */
    static Auction.Kind auctionKind(Instrument kit) {
        return switch (kit.key()) {
            case "Note"   -> Auction.Kind.BILL;
            case "Serial" -> Auction.Kind.AMORTIZING;
            case "Float"  -> Auction.Kind.FLOATING;
            case "Linked" -> Auction.Kind.LINKED;
            default       -> Auction.Kind.BOND;
        };
    }

    /** An instrument's term as the months the auction counts it in: a bill's months, a bond's years times twelve. */
    static int termMonths(Instrument kit, int term) {
        return "Note".equals(kit.key()) ? term : term * 12;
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

    /* what the borrow page is currently asking for */
    String borrowType = "Term";
    int borrowTerm = 10;
    double borrowAsk = 0;
    boolean borrowHold = false;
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
     * (callableAsked()).
     */
    boolean borrowCallable = false;
    /** What a callable quote says of its call (CD4), struck once a redraw by borrowPage(): "from Jan 2216 · the call adds 34 bp to the coupon"; null for paper that cannot be called. */
    private String callWords;
    /**
     * The highest yield the sale will take (CD2, spec-city-debt.md 4.1): fair plus a point
     * by default, a yield the player names, or Fill it. Kept through the clock's
     * redraw like borrowAsk; the quote runs at it and the button books at it.
     */
    Auction.Cap borrowCap = Auction.Cap.DEFAULT;
    /** The Borrow page's cap chips and their yield box (CapChips), and the rollover card's own: each keeps its typing through a month's redraw. */
    private final CapChips borrowChips;
    private final CapChips rolloverChips;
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

    /** The nodes a door on this tab can scroll to, by the same keys, as the page draws them. */
    private final java.util.Map<Object, Node> targets = new java.util.HashMap<>();

    /** The page's scroller. */
    private javafx.scene.control.ScrollPane body;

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
    void open(String area, String page, Object anchor) {
        financeArea = area;
        financePage = page == null ? FINANCE_HOME : page;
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
     * What a page is, for the kept scope it is drawn in (KP5): the area, the page, and what is open on it - the piece a line's
     * page or Close it now is on, a security of the fund. A move to another page shares no node with the last and opens at its
     * top; a month's redraw of the same page keeps every node and the scroll.
     */
    private record PageKey(String area, String page, Object open) { }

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
                financePage = now;
                fundScreen.security = null;
            }
        } else {
            fundScreen.security = null;
        }
        String[] pages = pagesOf(financeArea);
        boolean onPage = false;
        for (String p : pages) if (p.equals(financePage)) onPage = true;
        // Close it now is no chip's (CD4), nor is a line's page (CD6): each stays open while its piece is on the books, and falls back to The book's page when it is gone.
        if (closeOpen() || lineOpenNow()) onPage = true;
        if (!onPage && pages.length > 0) financePage = pages[0];

        List<CityNeeds.Need> all = CityNeeds.measure(ui.game, SummaryScreen.WORDS);
        targets.clear();

        // What is open on the page, which with the area and the page is the scope its nodes are kept in.
        Object openOn = "The book".equals(financeArea) ? (closeOpen() ? closing : lineOpenNow() ? lineOpen : null)
                : FundScreen.AREA.equals(financeArea) ? fundScreen.security : null;
        // Kept (KP5): the whole page - its frame, its scroller and its page - is a scope keyed by the area, the page and what is open
        // on it, so another page shares no node with the last and opens at its top; a month's redraw of the same page keeps every
        // node and the scroll.
        Kept.scope(new PageKey(financeArea, financeArea == null ? null : financePage, openOn), () -> {
            // ...the page itself in a scope of its own, so what its sections make shifts none of the frame's nodes.
            VBox page = Kept.scope("page", () -> {
                VBox p = widePage();
                if (financeArea == null) {
                    hubPage(p, all);
                } else {
                    switch (financeArea) {
                        case "The book" -> {
                            if (closeOpen())        closePage(p);
                            else if (lineOpenNow()) linePage(p);
                            else                    bookPage(p);
                        }
                        case "Borrow"   -> borrowPage(p, "Abroad".equals(financePage));
                        case "Money"    -> moneyPage(p);
                        case "The bond market" -> {
                            if ("A bond's book".equals(financePage)) bondBookPage(p);
                            else                                     bondMarketPage(p);
                        }
                        case "The city's fund" -> fundScreen.draw(p, financePage);
                        default -> {
                            switch (financePage) {
                                case "Debt service"  -> debtServicePage(p);
                                case "Home & abroad" -> homeAndAbroadPage(p);
                                case "Your rate"     -> yourRatePage(p);
                                default              -> positionPage(p, all);
                            }
                        }
                    }
                }
                return p;
            });

            VBox frame = Kept.column(Palette.GAP, Kept.scope("head", this::head), Kept.scope("vitals", () -> vitals(all)));
            frame.getChildren().addAll(alertBands());
            if (pages.length > 1) {
                String area = financeArea;
                // A security's page is none of the area's chips (0.7.39), so none is lit on it.
                frame.getChildren().add(Kept.scope("pages", () -> chipStrip(pages, iconsOf(area),
                        fundScreen.security != null ? null : financePage, Palette.SIZE_LABEL, name -> open(area, name, null))));
            }
            frameOver(frame, page);
        });
    }

    /** The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (GovernmentScreen's, 0.7.31). */
    private void frameOver(VBox frame, VBox page) {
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
            + "The ladder is every payment the city's paper still asks - coupons and principal - a column a "
            + "calendar year; NEXT DUE is the next five pieces. Under them, the two settings the treasury runs "
            + "by itself, and the six areas, each a card that opens.";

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
        "Its shares and bonds, the bank's rescue, the dial, and the share of its worth it pays the treasury "
                + "every month.",
    };

    /** An area's (i) by its name. */
    static String areaInfo(String area) {
        for (int i = 0; i < AREAS.length; i++) if (AREAS[i].equals(area)) return AREA_INFO[i];
        return HEAD_INFO;
    }

    /**
     * The head: "Finances" with the money blue's swatch; on an area the
     * breadcrumb "Finances › The book", the first word a way back. At its
     * right the debt and the rate over the years, in City History, and on an
     * area "‹ Finances"; on the fund's security page, FundScreen's (0.7.39).
     */
    HBox head() {
        Label history = door("Over the years", Palette.ACCENT, () -> ui.historyScreen.openOn("debt", "interestRate"));
        if (financeArea == null) {
            return pageHead("Finances", Palette.MONEY, null, null, HEAD_INFO, history);
        }
        if (FundScreen.AREA.equals(financeArea) && fundScreen.security != null) return fundScreen.head(history);
        return pageHead("Finances", Palette.MONEY, () -> open(null, null, null), financeArea, areaInfo(financeArea),
                history, backDoor("Finances", () -> open(null, null, null)));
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

       TREASURY · OWED · THE RATE › · COUPON · NEXT DUE ›, one verdict each
       (the spec's D7): TREASURY in NEEDS YOU's TREASURY colour - nothing on
       a city in hand, amber under a month's tax, red overdrawn; OWED neutral,
       red only when NEEDS YOU's BORROWING is (the market has priced the
       city out); THE RATE red at the ceiling; COUPON by the service bands
       (CityNeeds.SERVICE_FELT, SERVICE_CONSTRAINED), nothing while
       comfortable; NEXT DUE red inside FALLS DUE's three months and amber
       inside FALLS_DUE_SOON_MONTHS. SERVICE was the coupon alone under a
       name that meant coupon and principal (the spec's B3): it is COUPON,
       the same read under its own name.
       --------------------------------------------------------------------- */

    /** One of the five figures, worked out without drawing it: its label, its figure, its note, its colour, where its click goes, and the red line under it (null: none). */
    record Kpi(String label, String value, String note, String tone, String where, String alarm) { }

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
        double notes = ledger.getNotePrincipal();
        double overdraft = ledger.getOverdraft();
        double advanced = g.getCentralBank().getAdvancesToTreasury();

        int treasury = needLevel(all, CityNeeds.Kind.TREASURY);
        String alarm = overdraft > 0 || advanced > 0
                ? (overdraft > 0 ? d(overdraft) + " overdrawn" : "")
                  + (overdraft > 0 && advanced > 0 ? " · " : "")
                  + (advanced > 0 ? d(advanced) + " advanced" : "")
                : null;

        String owedNote = principal < Money.NOTHING ? "nothing owed"
                : annual > 0 ? String.format("%.0f%% %s", principal / annual * 100, ofAnnualGdp(na))
                : "no output to compare";

        int band = revenue > 0 ? CityNeeds.serviceLevel(coupon / revenue) : 0;
        // The coupon is the cash the paper pays NEXT month, not the interest the budget charged last month (CD6): the
        // note says so, and the tooltip puts the budget's line beside it.
        String couponNote = "in cash next month · " + (revenue > 0
                ? String.format("%.1f%% of a month's take", coupon / revenue * 100) : "nothing came in")
                + (notes > 0 ? " · " + d(notes) + " more pays at maturity" : "");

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
                        treasury >= 2 ? Palette.BAD : treasury == 1 ? Palette.WARN : Palette.TEXT_HEAD,
                        "What the cash did: Government's walk from EARNED to BANKED", null),
                new Kpi("OWED", d(principal), owedNote,
                        needLevel(all, CityNeeds.Kind.BORROWING) >= 2 ? Palette.BAD : Palette.TEXT_HEAD,
                        "The book: every piece of paper, and what each would cost to retire", alarm),
                new Kpi("THE RATE", pct2(g.getInterestRate()),
                        "rated " + g.getCreditRating() + " · floor " + pct2(ledger.floorRate()),
                        ledger.atCeiling() ? Palette.BAD : Palette.TEXT_HEAD,
                        "Go to the policy rate, which this one is built on", null),
                new Kpi("COUPON", d(coupon), couponNote,
                        band >= 2 ? Palette.BAD : band == 1 ? Palette.WARN : Palette.TEXT_HEAD,
                        "Debt service: what the paper costs against what the city takes in. The coupon is the cash the paper pays "
                                + "next month; the budget charged " + d(na.getInterestExpense()) + " of interest last month, "
                                + "the coupons and the discount wearing off.", null),
                new Kpi("NEXT DUE", dueValue, dueNote, dueTone,
                        "When it falls due: the ladder", null));
    }

    HBox vitals(List<CityNeeds.Need> all) {
        List<Kpi> k = kpis(all);
        Runnable[] go = {
                () -> ui.governmentScreen.open("Overview", GovernmentScreen.BRIDGE),
                () -> open("The book", null, null),
                () -> openPolicy("Money", "The policy rate"),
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

    /** THE RATE's move on last month, from History's last two points: "▲ 0.01 pts on last month"; null with fewer than two or under half a hundredth of a point (the spec's section 5). */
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

    List<Node> alertBands() {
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
            out.add(Kept.scope("pinned", () -> alertBand("The rate is pinned at the top of the curve",
                    "Both measures the market prices on - debt against output and debt against what the city can "
                            + "collect - have said everything they have to say. Borrowing more will not make it dearer, "
                            + "because it cannot get dearer. That is not good news.",
                    door("Your rate", Palette.BAD_SOFT, () -> open("The position", "Your rate", null)))));
        }
        if (ledger.getDefaultScar() > 0) {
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

    /** A gain or a loss as a bold figure in its colour, right-aligned in the room it is given. */
    Label gainFigure(Gain gain, double size) {
        Label l = figure(gain.both(), size, gain.tone());
        l.setAlignment(Pos.CENTER_RIGHT);
        return l;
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
       THE HUB (0.7.32)

       The question: what does the city owe, when does it fall due, and what
       happens when it does? WHEN IT FALLS DUE leads - the ladder, a column a
       calendar year stacked by instrument, the dollar part striped, "later"
       a ghost, with NEXT DUE beside it (the 0.7.24 card, folded in: the five
       maturities, "+N more", and the totals, which are the strip's OWED and
       COUPON now). Under it the two settings the treasury runs by itself,
       each said once, here (the spec's D3: they stood on both Borrow pages
       and the fund's): rolling what falls due, with next month's bar, and
       what happens when the bank fails. Then the six areas as one row of
       cards, a figure and a thin bar each.
       ===================================================================== */

    void hubPage(VBox page, List<CityNeeds.Need> all) {
        // Kept (KP5): each card is a scope of its own, keyed by what it is, so what one makes shifts none of the others' nodes.
        VBox ladder = Kept.scope("ladder", this::ladderCard);
        targets.put(LADDER, ladder);
        page.getChildren().add(ladder);
        VBox rescue = Kept.scope("rescue", this::rescueCard);
        targets.put(RESCUE, rescue);
        page.getChildren().add(pair(Kept.scope("rollover", this::rolloverCard), rescue));
        page.getChildren().add(Kept.scope("opened", () -> sectionHead("FINANCES, OPENED", hint("tap one"))));
        page.getChildren().add(Kept.scope("areas", this::areaCards));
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
        VBox left = Kept.column(8, caption("WHEN IT FALLS DUE", LADDER_INFO, hint("coupons and principal, a column a year")));
        // Kept (KP5): the words and the chart with its key are alternatives, a scope each.
        if (ledger.getDebt().isEmpty()) {
            left.getChildren().add(Kept.scope("nothing", () -> words(NOTHING_DUE, Palette.SIZE_BODY + 1, Palette.TEXT_MUTED)));
        } else {
            left.getChildren().add(Kept.scope("chart", () -> ladderChart(ladder, null, null, 220)));
            left.getChildren().add(Kept.scope("key", () -> ladderKey(ladder, null, null)));
        }
        left.setMinWidth(0);
        left.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox inner = Kept.row(20, left, Kept.scope("next due", this::nextDueCard));
        return card(inner);
    }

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
                    () -> open("The book", null, year)));
        }
        if (ladder.later() != null) {
            DebtManager.Rung r = ladder.later();
            int year = r.fromYear();
            cols.add(new Column("later", null, d(r.total()), rungParts(r, extraColour), true, null, null,
                    rungTip(r, 0, extraName), () -> open("The book", null, year), broken));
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
        box.setMinWidth(214);
        box.setPrefWidth(214);
        box.setMaxWidth(214);
        return box;
    }

    /** One piece on NEXT DUE: its amount in its urgency, its kind's tag and its date; a click opens the line's page (CD6). */
    HBox nextDueRow(Debt debt, int month) {
        int due = debt.getMaturityMonth();
        Label amount = figure(d(debt.getOustandingPrincipal()), 13, urgency(due - month));
        Label kind = tag(pieceTag(debt), instrumentColour(debt.getType()));
        Label when = words(CityCalendar.formatShort(due) + " · " + CityCalendar.until(month, due),
                Palette.SIZE_CAPTION + 1, Palette.TEXT_LABEL);
        HBox under = Kept.row(6, kind, when);
        under.setAlignment(Pos.CENTER_LEFT);
        VBox both = Kept.column(1, amount, under);
        HBox row = Kept.row(0, both);
        row.setMinHeight(36);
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
            + "the size of what falls due pays it all. While it holds more than its dial, what it holds past the dial "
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
        Game g = ui.game;
        Rollover.Mode mode = g.getRolloverMode();
        Rollover.Plan plan = g.rolloverPlan();
        VBox card = card(setting("ROLLING WHAT FALLS DUE", ROLLOVER_INFO, ROLLOVER_CHIPS,
                ROLLOVER_CHIPS[mode.ordinal()], ROLLOVER_LINES, ROLLOVER_TIPS, picked -> {
                    for (int i = 0; i < ROLLOVER_CHIPS.length; i++) {
                        if (ROLLOVER_CHIPS[i].equals(picked)) g.setRolloverMode(Rollover.Mode.values()[i]);
                    }
                    showFinanceMenu();
                }));
        // THE CAP (CD2, D28): the same three chips as Borrow, on the rollover's own cap, and what a short sale does (D29).
        card.getChildren().addAll(rolloverChips.controls(ROLLOVER_CAP_TITLE, ROLLOVER_CAP_INFO, rolloverFair(), false));
        card.getChildren().add(muted(rolloverCapWords(mode)));
        // Kept (KP5): what comes and goes is a scope each.
        if (!(plan.due() > 0)) {
            card.getChildren().add(Kept.scope("nothing falls", () -> line("Next month: nothing falls due.")));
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
            card.getChildren().add(Kept.scope("bar", () -> segmentBar(parts, plan.due(), null, 0, 12)));
            card.getChildren().add(Kept.scope("plan", () -> noteLine(planWords(plan), surplusWords(plan), 560)));
        }
        String last = lastRollWords();
        if (last != null) card.getChildren().add(Kept.scope("last", () -> muted(last)));
        return card;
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
                    + "it, it rolls %s itself at issue, and %s is repaid it as more than its dial.",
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
        Game g = ui.game;
        TreasuryFund.RescueMode mode = g.getRescueMode();
        VBox card = cardOn(cardStyle(g.canResolveBank() ? Palette.BAD : Palette.EDGE), setting("WHEN THE BANK FAILS", RESCUE_INFO, RESCUE_CHIPS, RESCUE_CHIPS[mode.ordinal()],
                RESCUE_LINES, RESCUE_LINES, picked -> {
                    for (int i = 0; i < RESCUE_CHIPS.length; i++) {
                        if (RESCUE_CHIPS[i].equals(picked)) g.setRescueMode(TreasuryFund.RescueMode.values()[i]);
                    }
                    showFinanceMenu();
                }));
        // Kept (KP5): what comes and goes is a scope each, and a tooltip is the node's own (Kept.tip), its text set.
        if (g.canResolveBank()) {
            double cost = g.bankRecapitalisationNeeded();
            card.getChildren().add(Kept.scope("failed", () -> infoLine("The bank has failed and waits for the city: resolving it costs " + d(cost)
                    + ".", RESOLVE_INFO, true, Palette.SIZE_BODY, Palette.BAD_TEXT, 560)));
            card.getChildren().add(Kept.scope("resolve", () -> {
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
            card.getChildren().add(Kept.scope("last", () -> {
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
        return card;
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

    /* ------------------------------ the six areas ------------------------------ */

    /** One area's card, worked out without drawing it: its figure, its line and the line's colour, and an amber chip (null: none). */
    record AreaCard(String area, String figure, String line, String lineTone, String chip) { }

    /** The six areas' figures (pure: the probe reads them as the cards show them). */
    List<AreaCard> areaWords() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double principal = ledger.getAllPrincipal();
        double annual = annualGdp(na);
        int pieces = ledger.getDebt().size();
        double coupon = ledger.getMonthlyCoupon();
        CentralBank cb = g.getCentralBank();
        BondMarket market = g.getBondMarket();
        double bondFace = market.totalFace();
        double business = g.getEconomyManager().getBusinessDebtManager().getEverythingOwed();
        TreasuryFund fund = g.getFund();
        double fundValue = g.fundValue();
        return List.of(
                new AreaCard("The position", pct2(g.getInterestRate()),
                        "rated " + g.getCreditRating() + " · " + (principal < Money.NOTHING ? "nothing owed"
                                : annual > 0 ? pc(principal / annual) + " of GDP" : d(principal) + " owed"),
                        Palette.TEXT_LABEL, null),
                new AreaCard("The book", pieces == 0 ? "nothing" : pieces + (pieces == 1 ? " piece" : " pieces"),
                        coupon >= Money.NOTHING ? d(coupon) + " coupon a month in cash"
                                : pieces > 0 ? "no coupon: bills pay at maturity" : "nothing outstanding",
                        Palette.TEXT_LABEL, null),
                new AreaCard("Borrow", pct2(g.getInterestRate()),
                        ledger.foreignWindowOpen() ? pct2(ledger.foreignRate()) + " abroad, the window open"
                                : "the window abroad is shut",
                        ledger.foreignWindowOpen() ? Palette.TEXT_LABEL : Palette.BAD, null),
                new AreaCard("Money", d(g.getM2()), "held by the public · " + d(cb.m0()) + " made",
                        Palette.TEXT_LABEL, cb.getAdvancesToTreasury() > 0 ? "printed " + d(cb.getAdvancesToTreasury()) : null),
                new AreaCard("The bond market", bondFace > 0 ? d(bondFace) : "no bonds",
                        bondFace > 0 ? (business > 0 ? pc(bondFace / business) + " of what businesses owe · " : "")
                                + market.getBonds().size() + (market.getBonds().size() == 1 ? " bond" : " bonds")
                                : "the businesses borrow from the bank",
                        Palette.TEXT_LABEL, null),
                new AreaCard("The city's fund", fundValue > 0 ? d(fundValue) : "empty",
                        fund.getToRaise() > 0 ? "selling " + d(fund.getToRaise()) + " to pay its withdrawal"
                                : fund.getTransferShort() > 0 ? d(fund.getTransferShort()) + " of its transfer unpaid"
                                : fund.getTransferPaid() > 0 ? "paid " + d(fund.getTransferPaid()) + " to the treasury"
                                : String.format("the dial at %.0f%% of the year's surplus", fund.getDial() * 100),
                        fund.getTransferShort() > 0 && !(fund.getToRaise() > 0) ? Palette.WARN : Palette.TEXT_LABEL, null));
    }

    GridPane areaCards() {
        List<AreaCard> words = areaWords();
        GridPane row = equalColumns(AREAS.length, TILE_GAP);
        for (int i = 0; i < AREAS.length; i++) {
            // Kept (KP5): a card is a scope of its own, keyed by its area, with its bar.
            int at = i;
            VBox c = Kept.scope(AREAS[i], () -> areaCard(at, words.get(at), areaBar(at)));
            GridPane.setFillHeight(c, true);
            row.add(c, i, 0);
        }
        return row;
    }

    /** Each area's thin bar: the credit band, the principal by kind, the bank's room, M2's parts, the bonds' holders, the fund's shares against its aim. */
    Node areaBar(int i) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        return switch (i) {
            case 0 -> segmentBar(List.of(Segment.of(ledger.baseComponent(), Palette.MONEY_DARK),
                            Segment.of(ledger.gdpSpread(), Palette.MONEY), Segment.of(ledger.revenueSpread(), Palette.MONEY_LIGHT)),
                    ledger.ceilingRate(), List.of(new Tick(g.getInterestRate(), Palette.TEXT_HEAD, 2, null, null)), 0, 6);
            // By the ladder's kinds (CD5): a floating-rate note's face and an inflation-linked bond's are the bonds'.
            case 1 -> segmentBar(List.of(Segment.of(ledger.getPrincipalOfLadderKind(0), Palette.LADDER[0]),
                    Segment.of(ledger.getPrincipalOfLadderKind(1), Palette.LADDER[1]),
                    Segment.of(ledger.getPrincipalOfLadderKind(2), Palette.LADDER[2])), 0, null, 0, 6);
            case 2 -> {
                Bank bank = g.getBank();
                double room = bank.capacity();
                yield segmentBar(List.of(Segment.of(room > 0 ? bank.getWeightedBook() : 0, Palette.MONEY)),
                        room > 0 ? room : 1, null, 0, 6);
            }
            case 3 -> segmentBar(List.of(Segment.of(g.getHouseholdDeposits(), Palette.PEOPLE),
                    Segment.of(g.getSectorDeposits(), Palette.BUSINESS),
                    Segment.of(g.getBank().getForeignDeposits(), Palette.ORE),
                    Segment.of(g.getCentralBank().getCurrency(), Palette.MONEY_LIGHT)), 0, null, 0, 6);
            case 4 -> {
                BondMarket m = g.getBondMarket();
                yield segmentBar(List.of(Segment.of(m.faceHeldByHouseholds(), Palette.PEOPLE),
                        Segment.of(m.faceHeldByBank(), Palette.MONEY), Segment.of(m.faceHeldByCompanies(), Palette.BUSINESS),
                        Segment.of(m.faceHeldByWorld(), Palette.ORE), Segment.of(m.faceHeldByCity(), Palette.MONEY_DARK)),
                        0, null, 0, 6);
            }
            default -> segmentBar(List.of(Segment.of(g.fundEquityShare(), Palette.BUSINESS)), 1,
                    List.of(new Tick(TreasuryFund.EQUITY_WEIGHT, Palette.TEXT_HEAD, 2, null, null)), 0, 6);
        };
    }

    /** One area as a card (the spec's section 3 A.3): its icon, name and (i), its figure, its line, its chip, its bar; hover lights its edge, a click opens it. */
    VBox areaCard(int i, AreaCard w, Node bar) {
        String area = AREAS[i];
        String tint = i == 4 ? Palette.BUSINESS : Palette.MONEY;
        Label name = Kept.label(area);
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        Label more = Kept.label("›");
        more.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.TEXT_MUTED));
        more.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = Kept.row(6, iconSquare(AREA_ICONS[i], tint, 24, 13), name, infoButton(AREA_INFO[i], true), gap, more);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(5, top, figure(w.figure(), 17, Palette.TEXT_HEAD),
                words(w.line(), Palette.SIZE_LABEL, w.lineTone()));
        if (w.chip() != null) c.getChildren().add(Kept.scope("chip", () -> chip(w.chip(), Palette.WARN)));
        Region push = Kept.region();
        VBox.setVgrow(push, Priority.ALWAYS);
        c.getChildren().addAll(push, bar);
        c.setMinHeight(104);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setMaxHeight(Double.MAX_VALUE);
        String rest = "-fx-padding: 10 12 12 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand; -fx-border-color: ";
        // Kept (KP5): the edge the pointer calls for is chosen from isHover() where it is set.
        c.setStyle(rest + (c.isHover() ? Palette.ACCENT : Palette.EDGE) + ";");
        Kept.give(c.onMouseEnteredProperty(), e -> c.setStyle(rest + Palette.ACCENT + ";"));
        Kept.give(c.onMouseExitedProperty(), e -> c.setStyle(rest + Palette.EDGE + ";"));
        Kept.give(c.onMouseClickedProperty(), e -> open(area, null, null));
        return c;
    }

    /* =====================================================================
       THE POSITION (0.7.32)

       Can the city carry what it owes, and does the market mind? Four
       pages, each one picture first: the balance and the credit band;
       the debt service gauge; who holds the paper; the rate built up and
       the curve. The ladder that was the second page is the hub's hero.

       NO VERDICT OF THE SCREEN'S OWN (the spec's D7, B4). The page judged
       debt at 60% and 120% of a year's output - "comfortable", "carryable",
       "more than a year of output, and the market is pricing it" - while
       the market priced a city at 157% of its output at 1.32%, rated AAA.
       What the market says is the rate and its two measures (Your rate);
       the sentence says how far along them the city is.
       ===================================================================== */

    void positionPage(VBox page, List<CityNeeds.Need> all) {
        // Kept (KP5): each card is a scope of its own, keyed by what it is, so what one makes shifts none of the others' nodes.
        page.getChildren().add(pair(Kept.scope("balance", this::balanceCard), Kept.scope("credit band", this::creditBandCard)));
        page.getChildren().add(Kept.scope("economy", this::economyCard));
        page.getChildren().add(Kept.scope("owed chart", this::owedChartCard));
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
            card.getChildren().add(Kept.scope("values", () -> noteLine("at face " + d(face) + " · carried " + d(principal) + " · worth today "
                            + d(worth) + " (a note: what the market would pay; not on the books)", PAPER_VALUES_INFO, 440)));
        }
        HBox net = Kept.row(Palette.GAP, figure(signedD(g.getNetPositionAtCarrying()), 22, Palette.TEXT_HEAD),
                words("net", Palette.SIZE_BODY + 1, Palette.TEXT_LABEL));
        net.setAlignment(Pos.BASELINE_LEFT);
        card.getChildren().add(net);
        return card;
    }

    /** THE CREDIT BAND: the rate on the band from what a spotless city pays to what a hopeless one does, its parts the floor and the two measures (the spec's T8 cut: the band labels its ends). */
    VBox creditBandCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        double floor = ledger.floorRate(), rate = g.getInterestRate(), ceiling = ledger.ceilingRate();
        VBox card = card(caption("THE CREDIT BAND", null, door("taken apart", Palette.ACCENT,
                () -> open("The position", "Your rate", null))));
        card.getChildren().add(Kept.row(Palette.GAP, figure(pct2(rate), 22, ledger.atCeiling() ? Palette.BAD : Palette.TEXT_HEAD),
                words("rated " + g.getCreditRating(), Palette.SIZE_BODY + 1, Palette.TEXT_LABEL)));
        card.getChildren().add(segmentBar(List.of(
                        seg(ledger.baseComponent(), Palette.MONEY_DARK, "the floor " + pct2(ledger.baseComponent())),
                        seg(ledger.gdpSpread(), Palette.MONEY, "debt against a year of output " + pts(ledger.gdpSpread())),
                        seg(ledger.revenueSpread(), Palette.MONEY_LIGHT, "debt against a year of tax " + pts(ledger.revenueSpread()))),
                ceiling, List.of(new Tick(floor, Palette.TEXT_MUTED, 2, null, "spotless " + pct2(floor)),
                        new Tick(rate, Palette.TEXT_HEAD, 3, null, "you " + pct2(rate))), 0, 14));
        Label spotless = words("spotless " + pct2(floor), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        Label you = words("you " + pct2(rate), Palette.SIZE_LABEL, Palette.TEXT_HEAD);
        Label hopeless = words("hopeless " + pct2(ceiling), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        Region a = Kept.region(), b = Kept.region();
        HBox.setHgrow(a, Priority.ALWAYS);
        HBox.setHgrow(b, Priority.ALWAYS);
        card.getChildren().add(Kept.row(Palette.GAP, spotless, a, you, b, hopeless));
        card.getChildren().add(keyRow(keySwatch(Palette.MONEY_DARK, "the floor"), keySwatch(Palette.MONEY, "debt vs output"),
                keySwatch(Palette.MONEY_LIGHT, "debt vs tax")));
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
            name.setMinWidth(180);
            name.setPrefWidth(180);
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

    /** OWED AND THE RATE: City History's public debt and borrowing rate on two axes, the borrowing decisions as flags (the spec's section 5). */
    VBox owedChartCard() {
        HistorySave h = ui.game.getHistorySave();
        VBox card = card(caption("OWED AND THE RATE", "Public debt on the left axis, the borrowing rate on the right, "
                        + "month by month; a flag is a borrowing decision - an issue, a buyback, the rollover's setting, "
                        + "a default abroad. City History has every line, over the whole of the city's life.",
                door("Over the years", Palette.ACCENT, () -> ui.historyScreen.openOn("debt", "interestRate"))));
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
                List.of(), List.of(), ChartModel.onAxis(ChartModel.flags(ui.game.getDecisions(), DecisionLog.BORROWING),
                        h.getMonth().get(0)),
                "no months recorded yet");
        chart.setSize(1160, 160);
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

    void debtServicePage(VBox page) {
        // Kept (KP5): each card is a scope of its own; the foreign card comes and goes with the dollar debt.
        page.getChildren().add(Kept.scope("service", this::serviceCard));
        page.getChildren().add(pair(Kept.scope("last month", this::lastMonthCard),
                ui.game.getDebtManager().hasForeignDebt() ? Kept.scope("foreign", this::foreignCard) : null));
    }

    /** The band words, by CityNeeds.serviceLevel(). */
    static final String[] SERVICE_WORDS = {"comfortable", "felt", "constrained"};

    /** The gauge's (i): the spec's T15 and T17, on two marks. */
    static final String SERVICE_INFO = "What the city pays its lenders against what it collects, because a lender is "
            + "repaid out of what the city collects and not out of what the economy produces. Two marks: a month's "
            + "coupon against a month's revenue - the running cost - and everything the paper asks over the next "
            + "twelve months, coupons and principal, against twelve months of revenue - what has to be found or "
            + "refinanced. Comfortable under 12%, felt to 25%, constrained past it: the level at which a real city "
            + "stops being able to choose what it spends on, because the choice has already been made.";

    Node serviceCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        double revenue = g.getEconomyManager().getNationalAccounts().getTotalRevenue();
        double coupon = ledger.getMonthlyCoupon();
        double next12 = ledger.dueWithin(12);
        if (!(revenue > 0)) {
            // Kept (KP5): the short card is an alternative to the whole one, a scope of its own.
            return Kept.scope("no take", () -> card(caption("THE NEXT TWELVE MONTHS", SERVICE_INFO),
                    line("Nothing came in this month, so nothing can be put against it.")));
        }
        double month = coupon / revenue, year = next12 / (revenue * 12);
        double lead = Math.max(month, year);
        int level = CityNeeds.serviceLevel(lead);
        String tone = BuildScreen.verdict(level);
        VBox left = Kept.column(4, words(year >= month ? "THE NEXT 12 MONTHS" : "A MONTH'S COUPON, IN CASH", Palette.SIZE_LABEL + 1,
                        Palette.TEXT_LABEL),
                figure(pc1(lead), 28, tone), words(SERVICE_WORDS[level], Palette.SIZE_BODY + 1, tone),
                words("of the take", Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        double top = .5;
        Pieces.SegmentBar gauge = segmentBar(List.of(
                        ghost(CityNeeds.SERVICE_FELT, Palette.GOOD, null, "comfortable: under " + pc(CityNeeds.SERVICE_FELT)),
                        ghost(CityNeeds.SERVICE_CONSTRAINED - CityNeeds.SERVICE_FELT, Palette.WARN, null,
                                "felt: " + pc(CityNeeds.SERVICE_FELT) + " to " + pc(CityNeeds.SERVICE_CONSTRAINED)),
                        ghost(top - CityNeeds.SERVICE_CONSTRAINED, Palette.BAD, null,
                                "constrained: past " + pc(CityNeeds.SERVICE_CONSTRAINED))), top,
                List.of(new Tick(Math.min(month, top), Palette.TEXT_HEAD, 3, null, "a month's coupon in cash " + pc1(month)),
                        new Tick(Math.min(year, top), Palette.ACCENT, 3, null, "the next 12 months " + pc1(year))), 0, 14);
        javafx.scene.layout.FlowPane marks = keyRow(keySwatch(Palette.TEXT_HEAD, "a month's coupon in cash " + pc1(month)
                                + (month > top ? " (past the end)" : "")),
                keySwatch(Palette.ACCENT, "the next 12 months " + pc1(year) + (year > top ? " (past the end)" : "")),
                words("comfortable to " + pc(CityNeeds.SERVICE_FELT) + " · felt to " + pc(CityNeeds.SERVICE_CONSTRAINED)
                        + " · constrained past it, to " + pc(top) + " drawn", Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        VBox right = Kept.column(8, caption("WHAT THE PAPER ASKS, AGAINST THE TAKE", SERVICE_INFO), gauge, marks,
                line(String.format("%s due in the next twelve months, coupons and principal, against twelve months of "
                        + "this month's take, %s a month; the coupon alone is %s a month, in cash. The budget charged %s of "
                        + "interest last month: the coupons and the discount wearing off (LAST MONTH, below).",
                        d(next12), d(revenue), d(coupon),
                        d(g.getEconomyManager().getNationalAccounts().getInterestExpense()))));
        return heroCard(left, 220, right);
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
            + "the holdings dial on the Policy tab. Businesses with idle money buy a share of an issue out of their "
            + "tills when it pays them more than the deposit and the world, are paid its coupons, and sell to the bank's "
            + "desk when the spread has gone, when they borrow or when they need the money. The world buys a share of an "
            + "issue, from abroad and outside the bank's room, while its appetite for the city's yield is not met; "
            + "its coupon and principal leave the city, and it sells to the bank's desk when its money leaves. The central bank sells "
            + "to the bank only. It replaces what it holds of a maturing piece with the same par "
            + "of the new paper, at issue, less what it holds past its dial and what last year's surplus pays off. The "
            + "bank holds the rest. Dollar paper is held abroad.";

    void homeAndAbroadPage(VBox page) {
        DebtManager ledger = ui.game.getDebtManager();
        double away = ledger.getForeignPrincipal();
        double all = ledger.getDomesticPrincipal() + away;
        // Kept (KP5): each card is a scope of its own, and the alternatives are scopes apart.
        if (!(all > 0)) {
            page.getChildren().add(Kept.scope("nothing owed", () -> card(caption("WHO HOLDS IT", HOLDERS_INFO),
                    line("The city owes nothing, at home or abroad."))));
            return;
        }
        page.getChildren().add(Kept.scope("holders", () -> holdersCard(all)));
        if (away > 0) {
            page.getChildren().add(pair(Kept.scope("dollar debt", this::dollarDebtCard), Kept.scope("behind", this::behindCard)));
        } else {
            page.getChildren().add(Kept.scope("nothing abroad", () -> card(caption("ABROAD", null), noteLine("Nothing is owed abroad.",
                    "Every piece of the city's paper is held at home, so its debt cannot be made bigger by the exchange "
                            + "rate - which is a real form of safety, and one that is easy to give up for a lower "
                            + "headline coupon.", 560))));
        }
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
        return card(caption("WHO HOLDS IT", HOLDERS_INFO, hint(d(all) + " owed")), segmentBar(parts, all, null, 0, 18), key);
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
        VBox card = card(caption(others ? "THE DEBT ABROAD" : "THE DOLLAR DEBT", others ? abroadInfo() : DOLLAR_INFO, door("The currency", Palette.ACCENT,
                () -> openTrade("The currency", TradeScreen.TRADE_MONEY_PAGES[0]))));
        card.getChildren().add(figure(usd(ledger.getForeignPrincipalUsd()) + " × " + perUsd(ledger.getExchangeRate())
                + " = " + d(ledger.getForeignPrincipal()), Palette.SIZE_BODY + 2, Palette.TEXT_HEAD));
        // CD9 (CD8-R, 2026-11-08): the booked line (a gain positive), shown dearer-positive as before, not ForeignAccounts' second figure.
        double moved = -ui.game.getEconomyManager().getNationalAccounts().getDebtExchangeGain();
        if (Math.abs(moved) > .005) {
            card.getChildren().add(Kept.scope("moved", () -> chip("the currency moved it " + signedD(moved) + " last month",
                    moved > 0 ? Palette.BAD : Palette.GOOD)));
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
        VBox card = card(caption("WHAT IS BEHIND IT", BEHIND_INFO, door("The reserves", Palette.ACCENT,
                () -> openTrade("The reserves", TradeScreen.TRADE_VAULT_PAGES[0]))));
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
         THE SHORT END  THE RATE, BUILT UP and WHAT EACH MEASURE HAS USED,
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

    void yourRatePage(VBox page) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        page.getChildren().add(line(String.format("%s · the dial %s · credibility %s", CityCalendar.format(g.getMonth()),
                pct2(ledger.getPolicyRate()), trust(g.getCredibility()))));
        // Kept (KP5): each card is a scope of its own, keyed by what it is.
        page.getChildren().add(wideAndNarrow(Kept.scope("curve", this::curveCard), Kept.scope("expect", this::expectCard)));
        page.getChildren().add(pair(Kept.scope("parts", this::partsCard), Kept.scope("real", this::realCard)));
        page.getChildren().add(Kept.scope("short end", () -> sectionHead("THE SHORT END", hint("the floor, and what the city's own debt adds to it"))));
        page.getChildren().add(wideAndNarrow(Kept.scope("built up", this::builtUpCard), Kept.scope("measures", this::measuresCard)));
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

    /** THE RATE, BUILT UP: the floor and the two measures on the band from nothing to the ceiling, the dial and the city's rate marked, then each part with what moves it. */
    VBox builtUpCard() {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        double floor = ledger.baseComponent(), gdp = ledger.gdpSpread(), rev = ledger.revenueSpread();
        double rate = g.getInterestRate(), ceiling = ledger.ceilingRate(), dial = ledger.getPolicyRate();
        // Two names under the bar that would touch become one, under the city's mark.
        boolean near = Math.abs(rate - dial) < ceiling * .08;
        VBox card = card(caption("THE RATE, BUILT UP", floorInfo(), hint("from nothing to what a hopeless city pays, "
                + pct2(ceiling))));
        card.getChildren().add(segmentBar(List.of(
                        new Segment(floor, Palette.MONEY_DARK, false, null, "floor", "the floor " + pct2(floor), null),
                        new Segment(gdp, Palette.MONEY, false, null, null, "debt against a year of output " + pts(gdp), null),
                        new Segment(rev, Palette.MONEY_LIGHT, false, null, null, "debt against a year of tax " + pts(rev), null)),
                ceiling, List.of(new Tick(dial, Palette.TEXT_MUTED, 2, near ? null : "the dial " + pct2(dial),
                                "the policy rate " + pct2(dial)),
                        new Tick(rate, Palette.TEXT_HEAD, 3, near ? "you " + pct2(rate) + " · the dial " + pct2(dial)
                                : "you " + pct2(rate), "the city's rate")), 0, 18));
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
        CurveChart chart = Kept.of(CurveChart.class, () -> new CurveChart(250));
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

    /** THE 10-YEAR RATE, TAKEN APART: a bar of its parts, a line each and the total, with the thirty-year point's sentence under it. */
    VBox partsCard() {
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
        HBox total = cardLine("The 10-year zero rate", pct2(ledger.curveRate(term)), null);
        total.setStyle("-fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0; -fx-padding: 6 0 0 0;");
        double expected30 = ledger.expectedDialOver(360), comp30 = ledger.compression(360);
        return card(caption("THE 10-YEAR RATE, TAKEN APART", PARTS_INFO), segmentBar(parts, 0, null, 0, 22),
                partLine(Palette.WARN, false, "The dial the market expects, averaged over ten years", pct2(path)),
                partLine(Palette.BUSINESS, false, "What the city's debt adds", pts(credit)),
                partLine(Palette.MONEY, false, "The term premium", pts(premium)),
                partLine(Palette.MONEY, true, taken > 0 ? "Taken off by the central bank's holdings"
                        : "Taken off by the central bank's holdings · it holds none of the term paper",
                        taken > 0 ? pts(-taken) : "none"),
                total,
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
     * THE BOOK, AS A DESK (CD6, spec-city-debt.md section 7, board 1): the book's six figures, where each line sits on
     * today's curve, the book at face, carried and worth in bars, and every line a row by when it falls due - what
     * closing it would book (green or red, with its Close it now beside it), the coupon, the yield it was sold at and
     * today's, the price, what it is worth and carried at, how long it lasts and who holds it. A click on a row opens
     * the line's page, and the row's Close it now the page that buys it back. The desk strikes the market
     * ONCE (Game.bookDesk()); every figure on the page is the desk's, and the page works out none.
     */
    void bookPage(VBox page) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        // Kept (KP5): each part of the page is a scope of its own, keyed by what it is; the empty book is an alternative to the whole.
        if (ledger.getDebt().isEmpty()) {
            page.getChildren().add(Kept.scope("nothing", () -> card(caption("EVERY LINE", null), line("Nothing outstanding."),
                    door("Borrow", Palette.ACCENT, () -> open("Borrow", "At home", null)))));
            return;
        }
        BookDesk desk = g.bookDesk();
        List<BookDesk.Line> lines = desk.lines();
        int month = g.getMonth();
        int n = lines.size();
        Gain closing = gainOf(desk.ifClosedNow(), desk.ifClosedNowShare());
        page.getChildren().add(Kept.scope("figures", () -> figureStrip(new String[][] {
                {"OWED, AT FACE", d(desk.face()), n + (n == 1 ? " line" : " lines")},
                {"CARRIED", d(desk.carried()), "what the books say"},
                {"WORTH TODAY", d(desk.worth()), "on today's curve"},
                // Green or red (Jerus, 2026-10-23): what closing the whole book now would book.
                {"IF CLOSED NOW", closing.money(), closing.percent().isEmpty() ? "carried less worth" : closing.percent() + " of what is carried", closing.tone()},
                {"COUPON", d(desk.coupon()), "a month, in cash"},
                {"A POINT ON THE CURVE", d(desk.valueOfAPoint()), "moves what it is worth"}})));
        // The lines are sorted by when they fall due: the first is the nearest.
        int nearest = lines.get(0).debt().getMaturityMonth();
        String head = String.format("%d %s · %s in the treasury · the nearest falls due %s, %s", n, n == 1 ? "line" : "lines",
                d(g.getCash()), CityCalendar.formatShort(nearest), CityCalendar.until(month, nearest));
        page.getChildren().add(Kept.scope("head", () -> infoLine(head, bookInfo(), true, Palette.SIZE_BODY + 1, Palette.TEXT_LABEL, 1200)));
        page.getChildren().add(pair(Kept.scope("curve", () -> deskCurveCard(desk, ledger)), Kept.scope("bars", () -> deskBarsCard(desk))));
        // ...the desk's columns are twelve or thirteen as the book holds dollar paper, a scope for each.
        page.getChildren().add(Kept.scope(holdsDollars(desk) ? "desk in dollars" : "desk", () -> deskCard(desk)));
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

    /** EVERY LINE: the desk, a row a line by when it falls due; a click on a row opens the line's page, and the ladder's columns and NEXT DUE scroll to its row. */
    VBox deskCard(BookDesk desk) {
        // CD7: a book that holds dollar paper has a thirteenth column, the D$'s move since each dollar line was sold, third in
        // the row beside the gain it adds to; a book of home paper is the twelve columns it was, to the pixel.
        final boolean dollars = holdsDollars(desk);
        final int cols = dollars ? 13 : 12;
        Formats.Unit unit = deskUnit(desk);
        // If closed now stands second, beside the line it is about: at a narrow window the table scrolls across, and the gain and the
        // door that closes it are the first things in view (Jerus, 2026-10-23).
        GridPane t = grid(dollars ? new double[] {210, CLOSE_CELL, EXCHANGE_CELL, 58, 84, 64, 44, 58, 60, 60, 58, 48, 80}
                : new double[] {210, CLOSE_CELL, 58, 84, 64, 44, 58, 60, 60, 58, 48, 80}, rightAfterFirst(cols));
        t.setHgap(4);
        t.setVgap(0);
        // The first column takes what a wide window leaves; a narrow one scrolls the table across (acrossWhenNarrow()).
        Kept.columns(t).get(0).setMaxWidth(Double.MAX_VALUE);
        Kept.columns(t).get(0).setHgrow(Priority.ALWAYS);
        // The headings are words, in the words' face: the figures' face is wider than a heading's column (KP2b: made so, not made in the
        // figures' face and set again).
        if (dollars) gridHead(t, true, "Line", "If closed now", Money.ours() + "'s move since sold", "Face", "Coupon", "Issue yield", "Price", "Yield", "Worth", "Carried", "vs face", "Duration", "Holders");
        else gridHead(t, true, "Line", "If closed now", "Face", "Coupon", "Issue yield", "Price", "Yield", "Worth", "Carried", "vs face", "Duration", "Holders");
        for (Node head : t.getChildren()) {
            // The heading of the gain's column stands over the gains, not over the doors beside them.
            if (head instanceof Label h && Integer.valueOf(1).equals(GridPane.getColumnIndex(head))) pad(h, CLOSE_HEAD);
        }
        final String resting = "-fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;";
        final String lit = resting + " -fx-background-color: " + Palette.CONTROL + ";";
        int row = 1;
        for (BookDesk.Line l : desk.lines()) {
            // Kept (KP5): a line of paper is a scope of its own, keyed by the piece, so a line that falls away or comes in takes
            // its own nodes with it and shifts none of the others'.
            final int at = row;
            Kept.scope(l.debt(), () -> {
                Debt debt = l.debt();
                String type = debt.getType();
                boolean linker = debt instanceof InflationLinkedBond, floater = debt instanceof FloatingRateNote;
                Region bg = Kept.region();
                bg.setStyle(resting);
                GridPane.setColumnSpan(bg, cols);
                t.add(bg, 0, at);
                targets.put(debt, bg);
                targets.putIfAbsent(CityCalendar.yearOf(debt.getMaturityMonth()), bg);

                List<Node> cells = new ArrayList<>();
                cells.add(lineCell(l));
                // What closing it now would book, green or red, with the door that closes it beside it (Jerus, 2026-10-23).
                cells.add(closeCell(l));
                // CD7: the D$'s move since it was sold on a dollar line, green or red; a home line has none.
                if (dollars) cells.add(debt.isForeign() ? gainFigure(gainOf(l.exchangeSinceSold(), l.exchangeShare()), Palette.SIZE_CAPTION)
                        : gridCell("—", Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true));
                cells.add(gridCell(Formats.cell(l.face(), unit), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true));
                cells.add(gridCell(lineCoupon(l), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true));
                cells.add(stacked(pct2(l.bookedRate()), linker ? "real" : null));
                cells.add(gridCell(String.format("%.2f", l.pricePer100()), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true));
                Node yieldCell = linker ? stacked(pct2(l.realYield()), "real") : floater ? stacked(pct2(l.yield()), "expected")
                        : gridCell(pct2(l.yield()), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true);
                if (floater || linker) Kept.tip(yieldCell, floater
                        ? "A floater has no fixed yield: this is the return on the payments the market expects of it at today's price, the dial following its expected path."
                        : "A linked bond's real yield: the return over the price index. Its nominal yield is in its page.", 1000);
                cells.add(yieldCell);
                cells.add(gridCell(Formats.cell(l.worth(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true));
                cells.add(gridCell(Formats.cell(l.carried(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true));
                cells.add(gridCell(StatementView.change(l.vsFace(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true));
                cells.add(gridCell(String.format("%.1f", l.duration()), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true));
                cells.add(segmentBar(holderParts(l), 1, null, 76, 6));
                for (int c = 0; c < cells.size(); c++) {
                    Node cell = cells.get(c);
                    gridMargin(cell, DESK_ROOM);
                    GridPane.setValignment(cell, javafx.geometry.VPos.CENTER);
                    t.add(cell, c, at);
                }
                // The whole row is the door: every cell, and the ground under them, opens the line.
                List<Node> hot = new ArrayList<>(cells);
                hot.add(bg);
                boolean over = false;
                for (Node h : hot) {
                    over |= h.isHover();
                    Kept.give(h.cursorProperty(), javafx.scene.Cursor.HAND);
                    Kept.give(h.onMouseClickedProperty(), e -> openLine(debt));
                    Kept.give(h.onMouseEnteredProperty(), e -> bg.setStyle(lit));
                    Kept.give(h.onMouseExitedProperty(), e -> bg.setStyle(resting));
                }
                // The look the pointer calls for is chosen from isHover() where it is set: a pointer that has not moved stays over a kept row.
                bg.setStyle(over ? lit : resting);
            });
            row++;
        }
        // The foot: the book, and its totals.
        Region rule = Kept.region();
        rule.setMinHeight(1);
        rule.setPrefHeight(1);
        rule.setMaxHeight(1);
        rule.setStyle("-fx-background-color: " + Palette.EDGE + ";");
        GridPane.setColumnSpan(rule, cols);
        t.add(rule, 0, row++);
        String[] foot = {"The book", "", Formats.cell(desk.face(), unit), d(desk.coupon()) + " a month", "", "", "", Formats.cell(desk.worth(), unit),
                Formats.cell(desk.carried(), unit), StatementView.change(desk.vsFace(), unit), "", ""};
        if (dollars) {
            // CD7: the exchange column's place in the foot (third), the others one to the right.
            String[] shifted = new String[cols];
            shifted[0] = foot[0];
            shifted[1] = foot[1];
            shifted[2] = "";
            System.arraycopy(foot, 2, shifted, 3, foot.length - 2);
            foot = shifted;
        }
        for (int c = 0; c < cols; c++) {
            // The book's own gain or loss, green or red like each line's (Jerus, 2026-10-23), on the right edge of its column.
            Label cell = c == 1 ? gainFigure(gainOf(desk.ifClosedNow(), desk.ifClosedNowShare()), Palette.SIZE_BODY)
                    // CD7: ...and the D$'s move on the dollar lines, over what they are carried at.
                    : dollars && c == 2 ? gainFigure(gainOf(desk.exchangeSinceSold(), desk.exchangeShare()), Palette.SIZE_BODY)
                    : foot[c].isEmpty() ? null : gridCell(foot[c], Palette.TEXT_HEAD, Palette.SIZE_CAPTION, c > 0);
            if (cell == null) continue;
            // The total stands under the gains, not under the doors beside them.
            if (c == 1) pad(cell, CLOSE_HEAD);
            gridMargin(cell, DESK_FOOT_ROOM);
            t.add(cell, c, row);
        }
        Node holdersKey = keyRow(muted("Holders:"), swatch(Palette.PEOPLE, "households", false), swatch(Palette.MONEY, "the bank", false),
                swatch(Palette.MONEY_DARK, "the central bank", false), swatch(Palette.BUSINESS_DARK, "the businesses", false),
                swatch(Palette.BUILDING_DARK, "the world", false));
        return card(caption("EVERY LINE", deskInfo(), hint("by when it falls due · " + unit.rounded() + " · click a line for its page")), acrossWhenNarrow(t),
                holdersKey, muted("If closed now: the carrying value less the worth, in " + Money.ours() + " and as a share of the carrying value. "
                        + "Green is a gain the statement would book buying the line back at today's fair price, red a loss; the reverse "
                        + "auction pays holders who ask more than fair, so a line's page shows what the auction itself would book."));
    }

    /** The one unit the desk's face, worth, carried and vs face columns take (UX8): what the largest of its lines and the book's totals needs. */
    static Formats.Unit deskUnit(BookDesk desk) {
        java.util.stream.DoubleStream.Builder rows = java.util.stream.DoubleStream.builder();
        rows.add(desk.face()).add(desk.worth()).add(desk.carried()).add(desk.vsFace());
        for (BookDesk.Line l : desk.lines()) rows.add(l.face()).add(l.worth()).add(l.carried()).add(l.vsFace());
        return Formats.Unit.ofRows(rows.build().toArray());
    }

    /** The width of the desk's If closed now column (CD6): the gain or loss, and the Close it now button beside it. */
    static final double CLOSE_CELL = 206;

    /** The width of the desk's exchange column (CD7), shown only when the book holds dollar paper: "−D$725.3M · −10.0%" at the caption's size, and its heading on two lines. */
    static final double EXCHANGE_CELL = 128;

    /** The width of the gain or loss in that cell: "−D$725.3M · −100.0%" at the figure's size. */
    private static final double CLOSE_FIGURE = 134;

    /** The Close it now button's width, and the gap between it and the figure. */
    private static final double CLOSE_BUTTON = 66, CLOSE_GAP = 6;

    /** The room at the right of the desk's "If closed now" heading (KP2b: one object, not one at each draw). */
    private static final javafx.geometry.Insets CLOSE_HEAD = new javafx.geometry.Insets(0, CLOSE_BUTTON + CLOSE_GAP, 0, 0);

    /** The room round a cell of the desk's lines, and of its foot (KP2b: one object each). */
    private static final javafx.geometry.Insets DESK_ROOM = new javafx.geometry.Insets(5, 0, 5, 0), DESK_FOOT_ROOM = new javafx.geometry.Insets(5, 0, 2, 0);

    /**
     * The desk's If closed now cell (CD6, Jerus 2026-10-23: "make it juicy to buyback"): what closing the line now would book
     * - bold, in D$ and as a share of the carrying value, green for a gain and red for a loss - and, right beside it, a small
     * Close it now button, which opens the line's Close it now page (openClose()) and not the line's own. The figure's room
     * is fixed and the figure right-aligned in it, so the figures end in a line just before the buttons, which stand in a
     * line themselves; the column's heading and the foot's total stand over and under the figures.
     */
    Node closeCell(BookDesk.Line l) {
        Button close = Kept.of(Button.class, Button::new);
        close.setText("Close it now");
        close.setMinWidth(CLOSE_BUTTON);
        close.setPrefWidth(CLOSE_BUTTON);
        close.setMaxWidth(CLOSE_BUTTON);
        close.setFocusTraversable(false);
        close.setStyle("-fx-font-size: 9px; -fx-padding: 2 4 2 4; -fx-background-radius: 6;");
        Kept.tip(close, "Close " + pieceName(l.debt()) + " now: the page for buying it back, in whole or in part. The figure beside it is at fair; the page shows what the auction would book, at the holders' asks (BB1).", 1000);
        Kept.give(close.onActionProperty(), e -> openClose(l.debt()));
        // The click is the button's, not the row's: the rest of the row opens the line's page.
        Kept.give(close.onMouseClickedProperty(), javafx.scene.input.MouseEvent::consume);
        Label figure = gainFigure(gainOf(l.ifClosedNow(), l.ifClosedNowShare()), Palette.SIZE_BODY);
        figure.setMinWidth(CLOSE_FIGURE);
        figure.setPrefWidth(CLOSE_FIGURE);
        HBox cell = Kept.row(CLOSE_GAP, figure, close);
        cell.setAlignment(Pos.CENTER_RIGHT);
        return cell;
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

    /** The desk's first cell: the kind's tag, the line's name and, muted under them, its term, when it was sold, what it has left, and whether it was reopened or can be called. */
    Node lineCell(BookDesk.Line l) {
        Debt debt = l.debt();
        Label name = Kept.label(pieceName(debt));
        name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        name.setMinWidth(Region.USE_PREF_SIZE);
        // The tag and the name wrap, the name to a second line where they do not fit the column together.
        javafx.scene.layout.FlowPane top = Kept.flow(Palette.GAP, 2);
        top.getChildren().addAll(tag(pieceTag(debt), bookKindColour(debt.getType())), name);
        top.setAlignment(Pos.CENTER_LEFT);
        List<String> parts = new ArrayList<>();
        parts.add(termWords(debt.getDuration()));
        parts.add("sold " + CityCalendar.formatShort(debt.getMonthStarted()));
        parts.add(l.monthsLeft() + (l.monthsLeft() == 1 ? " month left" : " months left"));
        if (debt.getSales().size() > 1) parts.add("reopened");
        if (debt instanceof LongTermBond bond && bond.isCallable()) {
            parts.add("call from " + CityCalendar.formatShort(bond.getFirstCallMonth()));
        }
        // A phrase at a time, so the line wraps between phrases and never inside one.
        // BF1: optional terms must not borrow a numeric cell's retained label.
        javafx.scene.layout.FlowPane sub = Kept.scope("line-terms", () -> {
            javafx.scene.layout.FlowPane terms = Kept.flow(0, 0);
            for (int i = 0; i < parts.size(); i++) {
                Label part = Kept.label(parts.get(i) + (i < parts.size() - 1 ? " · " : ""));
                part.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                part.setMinWidth(Region.USE_PREF_SIZE);
                terms.getChildren().add(part);
            }
            return terms;
        });
        return Kept.column(2, top, sub);
    }

    /** A line's coupon in words (CD6): a bill "discount", a floater "policy + 18 bp", a linker "1⅝% real", anything else its coupon in eighths. */
    static String lineCoupon(BookDesk.Line l) {
        return switch (l.debt().getType()) {
            case "NOTE"   -> "discount";
            case "FLOAT"  -> marginWords(l.couponRate());
            case "LINKED" -> couponWords(l.couponRate()) + " real";
            default       -> couponWords(l.couponRate());
        };
    }

    /** A table figure with a muted word under it, right-aligned: "3.84%" over "real". */
    static Node stacked(String figure, String under) {
        Label top = gridCell(figure, Palette.TEXT_BODY, Palette.SIZE_CAPTION, true);
        if (under == null) return top;
        Label low = Kept.label(under);
        low.setStyle(Palette.words(Palette.SIZE_CAPTION - 1, Palette.TEXT_MUTED));
        VBox both = Kept.column(0, top, low);
        both.setAlignment(Pos.CENTER_RIGHT);
        return both;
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
       A LINE'S PAGE (CD6, spec-city-debt.md section 7, board 2; D31).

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

    /** The name of a line's page, under The book: no chip's, open while its line is on the books (lineOpenNow()). */
    static final String LINE_PAGE = "A line";

    /** The line a line's page is open on (CD6), by identity; null while none has been. */
    Debt lineOpen;

    /** Whether Close it now was opened from the line's page, so its back door returns there. */
    boolean closeFromLine;

    /** True while a line's page is open on a line that is still on the books; else the book is drawn in its place. */
    boolean lineOpenNow() {
        return "The book".equals(financeArea) && LINE_PAGE.equals(financePage) && lineOpen != null
                && ui.game.getDebtManager().getDebt().contains(lineOpen);
    }

    /** A desk row's, or NEXT DUE's, door: the page of this line. */
    void openLine(Debt debt) {
        lineOpen = debt;
        closeFromLine = false;
        open("The book", LINE_PAGE, null);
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

    /** A line's page (CD6, board 2): see the banner above. */
    void linePage(VBox page) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        Debt debt = lineOpen;
        int month = g.getMonth();
        int due = debt.getMaturityMonth(), started = debt.getMonthStarted();
        // The market struck once (Game.bookLine()), for the line's figures and for the quote below.
        BookDesk.Line l = g.bookLine(debt);
        boolean linker = debt instanceof InflationLinkedBond, floater = debt instanceof FloatingRateNote;
        String colour = bookKindColour(debt.getType());

        // Kept (KP5): each section is a scope of its own, since what a line is decides what its sections hold.
        // ----- the head -----
        page.getChildren().add(Kept.scope("head", () -> {
            Label name = wordsStyled(pieceName(debt), Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
            HBox top = Kept.row(Palette.GAP, tag(pieceTag(debt), colour), name);
            top.setAlignment(Pos.CENTER_LEFT);
            Label dueOn = Kept.label(CityCalendar.formatShort(due));
            dueOn.setStyle(Palette.words(Palette.SIZE_LABEL, urgency(due - month)));
            dueOn.setMinWidth(Region.USE_PREF_SIZE);
            HBox when = Kept.row(0, muted(kindNoun(debt) + " · sold " + CityCalendar.formatShort(started) + " · falls due "), dueOn,
                    muted(" · " + l.monthsLeft() + (l.monthsLeft() == 1 ? " month left" : " months left")));
            when.setAlignment(Pos.CENTER_LEFT);
            return card(backDoor("The book", () -> open("The book", null, lineOpen)), top, when);
        }));

        // ----- its five figures -----
        double coupon = debt.getMonthlyCoupon();
        String yieldNote = linker ? "real yield today" : floater ? "yield today, as the market expects" : "yield today";
        String yieldNow = linker ? pct2(l.realYield()) : pct2(l.yield());
        page.getChildren().add(Kept.scope("figures", () -> figureStrip(new String[][] {
                {"COUPON", lineCoupon(l), coupon >= Money.NOTHING ? d(coupon) + " a month" : "none: the discount wears off as interest"},
                {"ISSUE YIELD", pct2(l.bookedRate()) + (linker ? " real" : ""), "the effective rate the books charge"},
                {"PRICE · YIELD", String.format("%.2f", l.pricePer100()) + " · " + yieldNow, "per 100 of face · " + yieldNote},
                {"WORTH TODAY", d(l.worth()), "on today's curve"},
                {"CARRIED", d(l.carried()), String.format("%.2f", l.carriedPer100()) + " per 100"}})));

        // ----- the paper's own lines: the coupon's, the books', the call's -----
        page.getChildren().add(Kept.scope("terms", () -> {
            VBox terms = Kept.column(4);
            terms.setStyle("-fx-padding: 0 4 0 4;");
            if (debt instanceof FloatingRateNote note) {
                terms.getChildren().add(infoLine("coupon " + d(coupon) + " a month · the policy rate " + dialPlusMargin(note.getIndex(), note.getMargin())
                        + ", reset monthly", FLOATING_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, 560));
            } else if (debt instanceof InflationLinkedBond linked) {
                terms.getChildren().add(infoLine("coupon " + d(coupon) + " a month · real " + couponWords(linked.getRealCoupon()) + " on "
                        + d(linked.getIndexedPrincipal()) + " indexed (the index " + Formats.factor(linked.getRatio())
                        + " since the sale)", INDEXED_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, 560));
                terms.getChildren().add(line("uplift last month " + d(linked.getLastUplift()) + " · repays " + d(linked.owedAtMaturity())
                        + " at today's index"
                        + (linked.getUpliftDue() >= Money.NOTHING ? " · next month pays the uplift, " + d(linked.getUpliftDue()) + ", with the face" : "")));
            } else if (coupon < Money.NOTHING) {
                terms.getChildren().add(Kept.scope("no coupon", () -> noteLine("no coupon - the discount wears off as interest", NOTE_INFO, 560)));
            }
            terms.getChildren().add(linker
                    ? infoLine("carried " + d(l.carried()) + " · effective " + pct2(debt.getEffectiveRate()) + " real",
                            LINKED_BOOKS_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, 560)
                    : infoLine("carried " + d(l.carried()) + " · effective " + pct2(debt.getEffectiveRate()),
                            CARRIED_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, 560));
            if (debt instanceof LongTermBond bond && bond.isCallable()) {
                terms.getChildren().add(infoLine("callable at " + String.format("%.0f", CallTree.CALL_PRICE) + " from "
                                + CityCalendar.formatShort(bond.getFirstCallMonth()) + (g.canCall(debt) ? " · callable now" : ""),
                        CALLABLE_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, 560));
                if (g.worthCalling(debt)) {
                    terms.getChildren().add(Kept.scope("worth calling", () -> infoLine("Worth calling: saves " + d(g.callSaving(debt)),
                            WORTH_CALLING_INFO, true, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, 560)));
                }
            }
            return terms;
        }));

        // ----- its price since it was sold, and what closing it today would book -----
        double[] price = debt.getPricePath(), carried = debt.getCarriedPath();
        VBox priceCard = Kept.scope("price", () -> {
            VBox card = card(caption("ITS PRICE SINCE IT WAS SOLD", LINE_PRICE_INFO), muted("per 100 of face · and what it is carried at"));
            if (price.length >= 2) {
                // Kept (KP5): the chart and its key come once the line has two months on the books, a scope of their own, so the
                // note after them does not change places; the chart is the one the last draw made, told its two paths.
                card.getChildren().addAll(Kept.scope("chart", () -> {
                    PathChart path = Kept.of(PathChart.class, PathChart::new);
                    path.set(price, carried, debt.getPathFirstMonth());
                    return List.<Node>of(path,
                            keyRow(swatch(Palette.MONEY, "price, at the curve each month", false),
                                    swatch(Palette.TEXT_LABEL, "carried, per 100", false),
                                    swatch(Palette.TEXT_SPENT, "par, 100", false)));
                }));
            } else {
                card.getChildren().add(Kept.scope("short", () -> line(price.length == 0
                        ? "Sold this month: nothing is recorded yet. The first point comes when the month closes."
                        : "One month on the books so far.")));
            }
            card.getChildren().add(muted("The price is drawn from the line's second month on the books: a month closes before it is recorded."
                    + (price.length >= 2 ? "" : " Two points make a line.")));
            return card;
        });

        VBox close = Kept.scope("close", () -> {
            Buyback.Result whole = g.quoteBuyback(debt, g.buybackOfferable(debt), Double.NaN);
            boolean taken = whole.takenFace() > 0 && whole.paid() > 0;
            double against = l.vsFace();
            String againstWords = Money.nothing(against) ? "at its face" : against > 0 ? d(against) + " under face" : "a premium of " + d(-against);
            VBox card = Kept.column(8, caption("IF YOU CLOSED IT TODAY", lineCloseInfo()),
                    cardLine("Worth today · the fair price", d(l.worth()), null),
                    cardLine("Carried · what the books hold it at", d(l.carried()), null),
                    gainLine("Carried less worth · what the books would show at fair", gainOf(l.ifClosedNow(), l.ifClosedNowShare()), gainInfo()),
                    cardLine("Against its face of " + d(l.face()), againstWords, null, PREMIUM_INFO));
            // CD7: a dollar line's own exchange, since it was sold - the D$'s move on what is carried - and the rates it spans.
            if (debt.isForeign()) {
                card.getChildren().add(Kept.scope("exchange", () -> gainLine("The " + Money.ours() + "'s move since it was sold · on what is carried",
                        gainOf(l.exchangeSinceSold(), l.exchangeShare()), exchangeInfo())));
                if (debt.soldAtRate() > 0) {
                    card.getChildren().add(Kept.scope("sold at", () -> cardLine("Sold with the " + Money.ours() + " at", perMoney(debt.getMoney(), debt.soldAtRate()) + ", now " + perMoney(debt.getMoney(), debt.getExchangeRate()), null)));
                }
            }
            if (taken) {
                card.getChildren().addAll(Kept.scope("taken", () -> List.<Node>of(
                        cardLine("All of it on offer, " + d(whole.takenFace()) + ", at the reverse auction now", d(whole.paid()), null),
                        gainLine("...what the auction itself books against carrying", gainOf(whole.gainOnCarrying(), whole.gainOnCarryingShare()), null),
                        words(honestSentence(debt, whole), Palette.SIZE_LABEL + 1, Palette.TEXT_BODY))));
            } else {
                card.getChildren().add(Kept.scope("nothing on offer", () -> muted("Nothing is on offer now: the central bank does not sell (D18), and a line sold lately can only be bought back whole.")));
            }
            boolean affordable = taken && whole.paid() <= g.getCash();
            Button closeIt = Kept.of(Button.class, Button::new);
            closeIt.setText("Close it now…");
            closeIt.setMinWidth(Region.USE_PREF_SIZE);
            closeIt.setStyle(affordable ? "-fx-background-color: " + Palette.CONFIRM + "; -fx-text-fill: white;" : "");
            if (!affordable && taken) Kept.tip(closeIt, "Closing all of it costs " + d(whole.paid()) + "; the treasury has " + d(g.getCash())
                    + ". The page can close part of it.", 1000);
            Kept.give(closeIt.onActionProperty(), e -> openClose(debt));
            boolean callable = debt instanceof LongTermBond bond && bond.isCallable();
            Button callIt = Kept.of(Button.class, Button::new);
            callIt.setText(callable ? "Call it…" : "Call it · not callable");
            callIt.setMinWidth(Region.USE_PREF_SIZE);
            Kept.give(callIt.disableProperty(), !callable);
            // Close it now is where the call is: the page that holds the call card.
            Kept.give(callIt.onActionProperty(), e -> openClose(debt));
            HBox buttons = Kept.row(Palette.GAP, closeIt, callIt);
            buttons.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().add(buttons);
            card.setStyle("-fx-padding: 14; -fx-background-color: " + Palette.PINNED + ";"
                    + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.ACCENT_FILL + ";");
            return card;
        });
        page.getChildren().add(pair(priceCard, close));

        // ----- the books, who holds it, its sales and its risk -----
        // Three cards side by side - the books' table the half of the row, the others a quarter each - and, in a window
        // narrower than a table of the books and two cards, the table across the top and the two under it.
        GridPane three = equalColumns(12, TILE_GAP);
        VBox books = Kept.scope("books", () -> booksCard(debt, month, l));
        VBox holders = Kept.scope("holders", () -> holdersCard(debt, l));
        VBox sales = Kept.scope("sales", () -> salesCard(debt, l));
        for (VBox c : List.of(books, holders, sales)) GridPane.setFillHeight(c, true);
        three.getChildren().addAll(books, holders, sales);
        // Kept (KP5): the three are arranged as the page is wide now (a kept page is not laid out from nothing), and the width
        // listener is added once, reading the three the last draw held.
        three.getProperties().put(THREE_CARDS, new VBox[] {books, holders, sales});
        arrangeThree(books, holders, sales, three.getWidth() > 0 && three.getWidth() < THREE_NARROW);
        if (Kept.isNew(three)) {
            three.widthProperty().addListener((o, was, now) -> {
                if (three.getProperties().get(THREE_CARDS) instanceof VBox[] cards) {
                    arrangeThree(cards[0], cards[1], cards[2], now.doubleValue() < THREE_NARROW);
                }
            });
        }
        page.getChildren().add(three);
    }

    /** The width under which a line's page stacks its three cards (CD6): the books' table, then the other two side by side. */
    static final double THREE_NARROW = 1000;

    /** The key a line's page keeps its three cards under on their grid, for the width listener to arrange (linePage()). */
    private static final String THREE_CARDS = "finances.three";

    /** The three cards of a line's page on a grid of twelve columns: 6, 3 and 3 across, or, narrow, the first over the other two. */
    static void arrangeThree(VBox books, VBox holders, VBox sales, boolean narrow) {
        GridPane.setConstraints(books, 0, 0, narrow ? 12 : 6, 1);
        GridPane.setConstraints(holders, narrow ? 0 : 6, narrow ? 1 : 0, narrow ? 6 : 3, 1);
        GridPane.setConstraints(sales, narrow ? 6 : 9, narrow ? 1 : 0, narrow ? 6 : 3, 1);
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
        boolean repaid = false;
        for (Debt.BooksMonth b : ahead) repaid |= b.repaid() >= Money.NOTHING;
        final boolean withRepaid = repaid;
        card.getChildren().add(Kept.scope(repaid ? "table with repaid" : "table", () -> booksTable(ahead, month, withRepaid, unit)));
        return card;
    }

    /** The one unit the books' table takes (UX8): what its largest figure needs. */
    static Formats.Unit booksUnit(List<Debt.BooksMonth> ahead) {
        return Formats.Unit.ofRows(ahead.stream().flatMapToDouble(b -> java.util.stream.DoubleStream.of(b.opening(), b.interest(), b.coupon(),
                b.amortised(), b.repaid(), b.closing())).toArray());
    }

    /** The books' table: a row a month, in six columns, or seven where any of the months repays principal. */
    private Node booksTable(List<Debt.BooksMonth> ahead, int month, boolean repaid, Formats.Unit unit) {
        GridPane t = repaid
                ? grid(new double[] {52, 62, 52, 52, 60, 56, 62}, rightAfterFirst(7))
                : grid(new double[] {52, 66, 56, 56, 64, 66}, rightAfterFirst(6));
        t.setHgap(4);
        // Kept (KP2b): the headings made in the words' face, not made in the figures' and set again.
        if (repaid) gridHead(t, true, "Month", "Opening", "Interest", "Coupon", "Amortised", "Repaid", "Closing");
        else gridHead(t, true, "Month", "Opening", "Interest", "Coupon", "Amortised", "Closing");
        int row = 1;
        for (Debt.BooksMonth b : ahead) {
            int c = 0;
            t.add(gridCell(CityCalendar.formatShort(month + b.ahead()), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, false), c++, row);
            t.add(gridCell(Formats.cell(b.opening(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), c++, row);
            t.add(gridCell(Formats.cell(b.interest(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), c++, row);
            t.add(gridCell(Formats.cell(b.coupon(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), c++, row);
            t.add(gridCell(StatementView.change(b.amortised(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), c++, row);
            if (repaid) t.add(gridCell(Formats.cell(b.repaid(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), c++, row);
            t.add(gridCell(Formats.cell(b.closing(), unit), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), c, row);
            row++;
        }
        return acrossWhenNarrow(t);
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
            card.getChildren().add(Kept.scope("central bank's share", () -> muted("The central bank's share follows its holdings dial, and it does not sell (D18).")));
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
            java.util.function.DoubleUnaryOperator x = m -> plotL + Math.sqrt(Math.max(0, m) / maxMonths) * (plotR - plotL);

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
            boolean priceAbove = lastP >= lastC;
            put(String.format("%.2f", lastP), plotR - 96, y.applyAsDouble(lastP) + (priceAbove ? -15 : 5), 90, Pos.CENTER_RIGHT, figureIn(Palette.TEXT_HEAD));
            put("carried " + String.format("%.2f", lastC), plotR - 96, y.applyAsDouble(lastC) + (priceAbove ? 5 : -15), 90, Pos.CENTER_RIGHT,
                    figureIn(Palette.TEXT_LABEL));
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
       redraw as the ask's does (askBox()).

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
            + "paid over the face. The central bank's holdings follow its own dial and are not for sale (D18). It is "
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

    /** True while the Close it now page is open on a piece that is still on the books. */
    boolean closeOpen() {
        return "The book".equals(financeArea) && CLOSE_PAGE.equals(financePage) && closing != null
                && ui.game.getDebtManager().getDebt().contains(closing);
    }

    /** The card's Close it now: the page opened on this piece, its boxes empty (everything on offer, no limit). */
    void openClose(Debt debt) {
        // From a line's page the back door returns there (CD6); from anywhere else, to the book.
        closeFromLine = lineOpenNow() && lineOpen == debt;
        closing = debt;
        closeFaceText = "";
        closeMaxText = "";
        open("The book", CLOSE_PAGE, null);
    }

    /** One of the two boxes set to this, or emptied, and the page drawn on it. */
    private void setCloseBox(int which, String text) {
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
        showFinanceMenu();
    }

    /**
     * One of the Close it now page's boxes (1 the face, 2 the most to pay):
     * the house's search box, its text kept on the screen as it is typed so a
     * month's redraw puts it back, and the focus with it. Enter draws the
     * page on what is typed; so does leaving the box, once the leaving is
     * over (UserInterface.redrawSoon()), if the text changed.
     */
    private javafx.scene.control.TextField closeBox(int which, String prompt) {
        String shown = which == 1 ? closeFaceText : closeMaxText;
        javafx.scene.control.TextField box = searchBox(shown, prompt, 260, typed -> {
            if (which == 1) closeFaceText = typed;
            else            closeMaxText = typed;
        }, null);
        Kept.give(box.onActionProperty(), e -> showFinanceMenu());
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

    /** The Close it now page (CD4): one piece's ticket, its offers, the three comparisons and the journal, the honest line and, on a callable line, the call. */
    void closePage(VBox page) {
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
        final Debt back = closing;
        page.getChildren().add(Kept.scope("piece", () -> {
            Label name = wordsStyled(pieceName(debt), Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            HBox head = Kept.row(Palette.GAP, tag(pieceTag(debt), colour), name, gap,
                    figure(CityCalendar.formatShort(due) + " · " + CityCalendar.until(month, due), Palette.SIZE_LABEL + 1,
                            urgency(due - month)));
            head.setAlignment(Pos.CENTER_LEFT);
            double coupon = debt.getMonthlyCoupon();
            Node facts = muted(String.format("%s owed · %s carried · %s · worth today %s · %.3f for each 100", d(principal),
                    d(debt.getCarryingValue()), coupon >= Money.NOTHING ? d(coupon) + " a month of coupon" : "no coupon",
                    d(g.fairValueOf(debt)), ledger.priceOfPar(debt)));
            Node held = holdersBar(debt);
            Node central = Kept.scope("central", () -> debt.isForeign()
                    ? muted(upFirst(paperWord(debt.getMoney())) + ": the world holds all of it, and offers every slice at fair (D26).")
                    : debt.centralBankPrincipal() > 0
                    ? muted("The central bank holds " + d(debt.centralBankPrincipal()) + " of it and does not sell (D18): "
                            + d(offerable) + " is on offer.")
                    : null);
            // The way back is the line's page when Close it now was opened from there (CD6), else the book.
            return card(closeFromLine ? backDoor("The line", () -> openLine(back))
                    : backDoor("The book", () -> open("The book", null, back)), head, facts, held, central);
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
        HBox faceBox = Kept.row(Palette.GAP, closeBox(1, "everything on offer: " + d(offerable)),
                words("Enter sets it", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        faceBox.setAlignment(Pos.CENTER_LEFT);
        faceRow.getChildren().addAll(faceBox,
                stepChip("a quarter", () -> setCloseBox(1, boxAmount(offerable / 4)), false, typedBox.equals(boxAmount(offerable / 4))),
                stepChip("a half", () -> setCloseBox(1, boxAmount(offerable / 2)), false, typedBox.equals(boxAmount(offerable / 2))),
                stepChip("all on offer", () -> setCloseBox(1, ""), true, closeFaceText.isBlank()));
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
        maxChips.getChildren().add(stepChip("no limit", () -> setCloseBox(2, ""), true));
        HBox maxRow = Kept.row(Palette.GAP, closeBox(2, "no limit · type 98.5"),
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
            open("The book", null, debt);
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
            page.getChildren().add(pair(compare, journal));

            // ----- the honest line -----
            String honest = honestSentence(debt, q);
            page.getChildren().add(Kept.scope("honest", () -> card(caption("THE HONEST LINE", null),
                    words(honest, Palette.SIZE_BODY + 1, Palette.TEXT_BODY),
                    muted("A buyback at fair moves nothing in present value; it changes when the city pays and what the "
                            + "measures say. This page says both."))));
        }

        // ----- the call -----
        if (debt instanceof LongTermBond bond && bond.isCallable()) page.getChildren().add(Kept.scope("call", () -> callCard(bond)));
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
                        WORTH_CALLING_INFO, true, Palette.SIZE_BODY + 1, Palette.TEXT_BODY, 560)
                : infoLine("Not worth calling yet: the saving is under " + pc(CallTree.WORTH_CALLING) + " of the face.",
                        WORTH_CALLING_INFO, true, Palette.SIZE_LABEL, Palette.TEXT_MUTED, 560));

        boolean can = g.canCall(bond);
        boolean afford = cost <= cash;
        Button call = Kept.of(Button.class, Button::new);
        call.setText(can ? "Call it · pay " + d(cost) : "Call it");
        call.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(call.disableProperty(), !can || !afford);
        call.setStyle(can && afford ? "-fx-background-color: " + Palette.CONFIRM + "; -fx-text-fill: white;" : "");
        Kept.give(call.onActionProperty(), e -> {
            ui.game.callLine(bond);
            open("The book", null, null);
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
       BORROW (0.7.32)

       What would this paper cost, and what would it do to the ladder?
       THE ASK beside THE QUOTE: the instruments as tiles, the terms
       as columns of their rate - each re-struck for the amount once there
       is one - and the amount; the quote as the land office's offer card,
       which books exactly what it shows. Under them THE LADDER THIS WOULD
       BUILD, the hub's chart with the issue as ghosts in its kind's colour,
       and who buys it: the households, then the bank's room. The rollover
       and the rescue are the hub's (one line here, with a door).

       ONE PAGE since 2026-09. It was three - instrument, then duration,
       then amount - and the quote only existed on the third. Every control
       re-strikes the quote, because the rate is a FUNCTION of the size of
       the ask: ask for twice as much and you are charged more than twice as
       much. That was true and invisible.

       AND AN AUCTION SINCE CD2 (board 4 of docs/studies/city-debt/, the
       spec's section 7): the city's paper is sold at auction, so the page
       is the auction's. THE ASK has five kinds as tiles (bills, bonds, the
       amortizing bond, and since CD5 the floating-rate note and the
       inflation-linked bond), the terms as columns of today's FAIR yield (a
       bond term whose line is still open says which it would reopen; a
       floater's column is its fair margin, a linker's its fair real coupon),
       the face, and THE HIGHEST YIELD the city
       will take as three chips - fair + a point, a yield, Fill it. THE QUOTE
       is the auction run on the city as it stands at that cap (Game's
       quoteDebt(..., cap)), and its button books that same quote at that
       same cap, so THE AUCTION under them is exactly what pressing it does:
       the four bids against yield with the issue and the highest yield
       drawn, then the result line by line. A sale the bids would not cover
       says so in red before the button. Abroad is as it was, less the
       dollar serial, floater and linker: dollar paper is the world's, not an
       auction.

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

    /** Why a bill's proceeds are not the ask: the spec's T58 (a bill's ask is the cash; a bond's is the face). */
    static final String PROCEEDS_INFO = "A bill's ask is the cash it should raise. Its face rounds up to lots large "
            + "enough to cover that cash and the fixed cost; a short auction can raise less. The smallest "
            + "issue worth arranging can be more than a lot. Lots follow this month's prices and are rounded down "
            + "to 1, 2 or 5 times a power of ten, capped at the minimum issue. A bond's ask is its face; what it raises is the face at "
            + "the auction's price, less the fixed cost.";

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

    void borrowPage(VBox page, boolean foreign) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        // Kept (KP5): each part of the page is a scope of its own - what comes and goes shifts none of the nodes after it.
        page.getChildren().add(Kept.scope("pointer", this::settingsPointer));

        if (foreign && !ledger.foreignWindowOpen()) {
            page.getChildren().add(Kept.scope("shut", () -> {
                return cardOn(cardStyle(Palette.BAD), caption("THE WINDOW ABROAD IS SHUT", null),
                        words(ledger.foreignWindowReason() + ". Everything already borrowed still falls due on schedule - a "
                                + "shut window stops new lending, not old obligations.", Palette.SIZE_BODY + 1, Palette.BAD_TEXT));
            }));
            if (ledger.hasForeignDebt()) page.getChildren().add(Kept.scope("door", this::foreignDoor));
            return;
        }

        // A money the world has no rate for this month (CD8) is not one to borrow in: the page reads as the US$, whose rate it always has.
        if (foreign && !ledger.offers(borrowMoney)) borrowMoney = Currency.FOREIGN_CODE;

        // There is no dollar serial since CD2, and no dollar floater or linker since CD5 (spec-city-debt.md 2.7): abroad, a bond.
        if (foreign && homeOnly(instrument(borrowType))) {
            borrowType = "Term";
            borrowTerm = LongTermBond.MATURITIES[2];
        }
        Instrument kit = instrument(borrowType);
        // ...onto one of the terms it is sold at: a bond at 2, 5, 10, 20, 30 or 50.
        borrowTerm = nearestTerm(kit, borrowTerm);

        // At home the quote is the auction at the player's highest yield; abroad it is the world's price.
        // ...a bond asked callable (CD4) goes through the callable overload of the same quote.
        boolean callable = callableAsked(kit, foreign);
        DebtQuote quote = borrowAsk > 0
                ? (foreign ? g.quoteForeign(kit.key(), borrowMoney, borrowAsk, borrowTerm, lot(kit, foreign))
                   : callable ? g.quoteLongBond(borrowAsk, borrowTerm, lot(kit, foreign), borrowCap, true)
                           : g.quoteDebt(kit.key(), borrowAsk, borrowTerm, lot(kit, foreign), borrowCap))
                : null;
        // What the call adds to the coupon, read once off the model for the three places that say it.
        callWords = quote != null && quote.callable()
                ? "from " + CityCalendar.formatShort(quote.firstCallMonth()) + " · the call adds "
                        + bp(g.callSpread(quote)) + " to the coupon"
                : null;
        Auction.Result sale = foreign || quote == null ? null : quote.auction();
        // Fair for this paper, with the ask on the books: what the cap's chips are read against.
        double fair = sale != null ? sale.ask().fair()
                : ledger.fairYield(auctionKind(kit), termMonths(kit, borrowTerm), Math.max(0, borrowAsk));
        if (foreign) page.getChildren().add(Kept.scope("money", () -> moneyCard(kit)));
        Node asking = Kept.scope("ask", () -> askCard(kit, foreign, quote, fair));
        Node quoted = Kept.scope("quote", () -> quoteCard(kit, quote, foreign));
        page.getChildren().add(Kept.scope("asked", () -> pair(asking, quoted)));
        if (!foreign) {
            page.getChildren().add(Kept.scope("auction", () -> auctionCard(kit, sale, quote)));
            Node red = Kept.scope("short", () -> shortCard(sale));
            if (red != null) page.getChildren().add(red);
        }
        if (quote != null && !quote.isEmpty()) {
            page.getChildren().add(Kept.scope("ladder", () -> {
                double toLocal = foreign ? ledger.rateOf(borrowMoney) : 1;
                DebtManager.Ladder ladder = ledger.ladder(g.getMonth(), quote.schedule(toLocal));
                return card(caption("THE LADDER THIS WOULD BUILD", LADDER_INFO,
                                hint("the ghosts are this issue")),
                        ladderChart(ladder, kit.colour(), "this issue", 200), ladderKey(ladder, kit.colour(), "this issue"));
            }));
        }
        if (foreign) page.getChildren().add(Kept.scope("dollars", () -> pair(dollarsCard(), null)));
        if (foreign && ledger.hasForeignDebt()) page.getChildren().add(Kept.scope("door", this::foreignDoor));
    }

    /** IN WHICH MONEY's (i): what the figure under a money is, and what owing in it risks. */
    static String whichMoneyInfo() { return "The city can sell its paper abroad in any of the eight moneys, each priced on its own curve: "
            + "its central bank's policy rate, the city's country premium and the term premium at the term chosen - the "
            + "figure under each money. A money with low rates is cheaper to owe, and it is owed in that money: if the " + Money.ours() + " "
            + "falls against it, every coupon and the face cost more " + Money.ours() + ", and if the " + Money.ours() + " rises they cost less. A money the "
            + "world has no rate for this month cannot be borrowed in."; }

    /** A money on its chip: its mark and code, "€ EUR"; the code alone where the mark is the code ("CHF"). */
    static String moneyChip(String code) {
        String mark = markOf(code).trim();
        return mark.equals(code) ? code : mark + " " + code;
    }

    /**
     * IN WHICH MONEY (CD8, Jerus 2026-10-23: "Borrow gets the choice of money, with each money's fair yield beside it and the risk said
     * plainly (a falling D$ raises what the debt costs)"): one chip a money of WorldMoneys.EIGHT, its mark and code and under them that
     * money's own fair yield at the term chosen (DebtManager.foreignCurveRate()), the chosen one lit; a money the world has no rate for
     * this month (DebtManager.offers()) drawn spent, and a click on it does nothing. Under the chips the risk, in the model's figures: the
     * D$ at today's rate to that money, that the paper is owed in it, what a fall of the D$ does, and what the city already owes in it.
     * A city with no world has the US$ alone and a line saying the other seven come with the world.
     */
    VBox moneyCard(Instrument kit) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        boolean world = g.getWorldMoneys() != null;
        int months = "Note".equals(kit.key()) ? borrowTerm : borrowTerm * 12;
        List<String> codes = new ArrayList<>();
        for (String code : WorldMoneys.EIGHT) if (world || ForeignAccounts.moneyIndex(code) == 0) codes.add(code);
        String[] labels = new String[codes.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = moneyChip(codes.get(i));
        // Kept (KP2b): each chip is made with its words (the code and under it the yield) and, for a money the world has not priced, spent -
        // not made with its name and set again.
        String[] says = new String[labels.length];
        for (int i = 0; i < labels.length; i++) {
            says[i] = labels[i] + "\n" + (ledger.offers(codes.get(i)) ? pct2(ledger.foreignCurveRate(codes.get(i), months)) : "no rate");
        }
        javafx.scene.layout.FlowPane chips = chipStripSaying(labels, says,
                label -> !ledger.offers(codes.get(java.util.Arrays.asList(labels).indexOf(label))), moneyChip(borrowMoney), Palette.SIZE_LABEL,
                pick -> { for (int i = 0; i < labels.length; i++) if (labels[i].equals(pick)) pickMoney(codes.get(i)); });
        for (int i = 0; i < labels.length && i < chips.getChildren().size(); i++) {
            if (!(chips.getChildren().get(i) instanceof Button b)) continue;
            String code = codes.get(i);
            boolean offered = ledger.offers(code);
            String name = ForeignAccounts.MONEY_NAME[ForeignAccounts.moneyIndex(code)];
            b.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
            // Kept (KP5): the chip's tooltip is the node's own (Kept.tip), the words set each draw - a Tooltip.install or a setTooltip on a
            // kept chip is uninstalled at the draw's end.
            Tooltip tip = Kept.tip(b, offered
                    ? upFirst(name) + " at " + borrowTerm + " " + kit.unit() + ": " + pct2(ledger.foreignCurveRate(code, months))
                            + " a year - its central bank's rate, the city's country premium and the term premium"
                    : "No rate for " + name + " this month: the world has not priced it, so the city cannot sell paper in it.", 200);
            tip.setWrapText(true);
            tip.setMaxWidth(POPOVER_WIDTH);
        }
        VBox card = card(caption("IN WHICH MONEY", whichMoneyInfo()), chips);
        if (!world) card.getChildren().add(Kept.scope("noWorld", () -> muted("The other seven moneys come with the world; this city has none, so its paper abroad is in US dollars.")));
        // The risk, plainly: the D$ today, what the paper is owed in, and what a fall of the D$ does to it.
        String code = borrowMoney;
        String name = ForeignAccounts.MONEY_NAME[Math.max(0, ForeignAccounts.moneyIndex(code))];
        card.getChildren().add(line("Today's rate: " + perMoney(code, ledger.rateOf(code)) + ". The paper is owed in "
                + ForeignAccounts.MONEY_PLURAL[Math.max(0, ForeignAccounts.moneyIndex(code))] + ", whatever the " + Money.ours() + " does."));
        card.getChildren().add(line("If the " + Money.ours() + " falls against " + name + ", every coupon and the face cost more " + Money.ours() + ": when " + name
                + " costs 10% more " + Money.ours() + ", each costs 10% more."));
        if (ledger.hasForeignDebtIn(code)) {
            double owed = ledger.getForeignPrincipalIn(code);
            card.getChildren().add(Kept.scope("owed", () -> line("Already owed in " + moneyWords(code) + ": " + inMoney(code, owed) + ", which is "
                    + d(ledger.getForeignPrincipalLocalIn(code)) + " as the books carry it.")));
        }
        return card;
    }

    /**
     * A money picked on the chips: the ask, which is in the money's own units, is carried across at the month's cross rates and rounded to a
     * lot (so a US$ ask does not become a yen-sized one on the click), what was typed goes, and the page is drawn on it.
     */
    void pickMoney(String code) {
        if (code.equals(borrowMoney)) return;
        DebtManager ledger = ui.game.getDebtManager();
        double from = ledger.usdPer(borrowMoney), to = ledger.usdPer(code);
        if (borrowAsk > 0 && from > 0 && to > 0 && Double.isFinite(from) && Double.isFinite(to)) {
            double lot = ham.citybuildersim.BondMarket.issueLot(ui.game, borrowType, code);
            borrowAsk = Math.max(lot, Math.round(borrowAsk * from / to / lot) * lot);
        } else {
            borrowAsk = 0;
        }
        borrowMoney = code;
        askTyped = null;
        askRefused = null;
        askField = null;
        showFinanceMenu();
    }

    /**
     * THE ASK: the kinds as tiles, the terms as columns of today's fair yield
     * (chips abroad), how much, and at home the highest yield the city will
     * take. `quote` is the one the page struck on all of it (null: nothing
     * asked), `fair` the paper's fair yield with the ask on the books.
     */
    VBox askCard(Instrument kit, boolean foreign, DebtQuote quote, double fair) {
        Game g = ui.game;
        VBox card = card(caption(foreign ? "THE ASK, ABROAD, IN " + borrowMoney : "THE ASK, AT HOME", null));
        // Kept (KP5): each part of the card is a scope of its own, and what comes and goes within a part (a tile, a step, a preset)
        // is a scope keyed by what it says.
        GridPane tiles = equalColumns(foreign ? abroadKinds() : INSTRUMENTS.length, TILE_GAP);
        int column = 0;
        for (int i = 0; i < INSTRUMENTS.length; i++) {
            // Abroad the home paper is not on offer: no dollar amortizing bond since CD2, no dollar floater or linker since CD5 (spec-city-debt.md 2.7).
            if (foreign && homeOnly(INSTRUMENTS[i])) continue;
            final Instrument tile = INSTRUMENTS[i];
            VBox t = Kept.scope("tile:" + tile.key(), () -> instrumentTile(tile, tile == kit, foreign));
            GridPane.setFillHeight(t, true);
            tiles.add(t, column++, 0);
        }
        card.getChildren().add(tiles);

        card.getChildren().add(caption(foreign ? "FOR HOW LONG, IN " + kit.unit().toUpperCase()
                : "FOR HOW LONG, IN " + kit.unit().toUpperCase() + " · TODAY'S FAIR " + fairWord(kit), TERMS_INFO));
        card.getChildren().add(Kept.scope(foreign ? "termChips" : "termColumns", () -> foreign ? termChips(kit) : termColumns(kit, quote)));
        if (!foreign) card.getChildren().add(Kept.scope("lineNote", () -> muted(lineNote(kit))));
        if (callableOffered(kit, foreign)) card.getChildren().add(Kept.scope("callable", () -> callableSwitch(quote)));

        double minimum = g.minimumIssueSize();
        card.getChildren().add(caption(foreign ? "HOW MANY " + borrowMoney
                : "Note".equals(kit.key()) ? "HOW MUCH CASH" : "HOW MUCH FACE", foreign ? askTypedInfo(borrowMoney) : askTypedInfo()));
        /*
         * TYPED, AND BUTTONS THAT SCALE WITH IT (0.7.40). Jerus: "there should
         * be an option to raise trillions or tens of trillions right now max
         * is 1B but if city is big or inflation you have to click endlessly
         * ... i think that selection itself needs a redesign button-wise";
         * asked, he chose "Type it + scaling buttons". The steps were one,
         * two, five and ten lots - D$1B a click at most on a term loan. Now:
         * the ask in full and short; a box it is typed in; ÷10 and ×10; one
         * unit of its leading digit and a tenth of that each way, never under
         * a lot; and presets off the model's own figures. The model caps no
         * issue's size, so neither does this - the quote says what the
         * market takes.
         */
        String[] shown = askShown(borrowAsk, foreign, borrowMoney);
        javafx.scene.layout.FlowPane figures = Kept.flow(8, 2);
        figures.getChildren().add(Kept.scope("full", () -> figure(shown[0], Palette.SIZE_TITLE, borrowAsk > 0 ? Palette.TEXT_HEAD : Palette.TEXT_SPENT)));
        if (shown[1] != null) figures.getChildren().add(Kept.scope("short", () -> figure("· " + shown[1], Palette.SIZE_TITLE, Palette.TEXT_LABEL)));
        card.getChildren().addAll(figures, Kept.scope("box", () -> askBox(foreign)));
        if (askRefused != null) card.getChildren().add(Kept.scope("refused", () -> words(askRefused, Palette.SIZE_LABEL, Palette.BAD)));

        java.util.function.DoubleFunction<String> w = foreign ? figuresIn(borrowMoney) : this::d;
        double base = askBase();
        double[] by = askSteps(base, lot(kit, foreign));
        javafx.scene.layout.FlowPane steps = Kept.flow(6, 6);
        if (base > 0) {
            steps.getChildren().add(Kept.scope("÷10", () -> stepChip("÷10", () -> setAsk(askBase() / 10), false)));
            for (double step : by) steps.getChildren().add(Kept.scope("−" + step, () -> stepChip("−" + w.apply(step), () -> setAsk(Math.max(0, askBase() - step)), false)));
        }
        for (int i = by.length - 1; i >= 0; i--) {
            double step = by[i];
            steps.getChildren().add(Kept.scope("+" + step, () -> stepChip("+" + w.apply(step), () -> setAsk(askBase() + step), false)));
        }
        if (base > 0) steps.getChildren().add(Kept.scope("×10", () -> stepChip("×10", () -> setAsk(askBase() * 10), false)));
        javafx.scene.layout.FlowPane presets = Kept.flow(6, 6);
        for (AskPreset p : askPresets(kit, foreign)) {
            presets.getChildren().add(Kept.scope("preset:" + p.name(), () -> stepChip(p.name() + " · " + w.apply(p.ask()), () -> setAsk(p.ask()), false)));
        }
        presets.getChildren().add(Kept.scope("clear", () -> stepChip("clear", () -> setAsk(0), true)));
        card.getChildren().addAll(steps, presets);
        card.getChildren().add(noteLine("lots of " + w.apply(lot(kit, foreign)) + " · nothing under "
                + w.apply(foreign ? g.minimumIssueSizeIn(borrowMoney) : minimum),
                LOTS_INFO, 560));
        if (!foreign) card.getChildren().addAll(Kept.scope("cap", () -> capControls(fair)));
        return card;
    }

    /**
     * What the term's line is, in a sentence, under the columns (the board's
     * bw-line): a bond sold into the line it reopens, or opening a new one; a
     * bill, an amortizing bond, a floater or a linker is always its own. Every
     * figure the model's (DebtManager.benchmarkLine(), Auction.BENCHMARK_LIFE).
     */
    String lineNote(Instrument kit) {
        switch (kit.key()) {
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
                boolean callable = callableAsked(kit, false);
                Debt line = ui.game.getDebtManager().benchmarkLine(borrowTerm, callable);
                if (line == null) {
                    return String.format("This opens a new %d-year %sline: its coupon is the stop, rounded down to an "
                            + "eighth of a point, so it sells just under 100.", borrowTerm, callable ? "callable " : "");
                }
                return String.format("This reopens the %s%s, the %d-year line: same coupon, same date, sold at today's "
                        + "price. It is the line until it has under %s of its %d years left.",
                        callable ? "callable " : "", pieceName(line), borrowTerm, pc(Auction.BENCHMARK_LIFE), borrowTerm);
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

    /** True when the Borrow page's bond may be sold callable (CD4): a bond at home of ten years or more. */
    boolean callableOffered(Instrument kit, boolean foreign) {
        return !foreign && "Term".equals(kit.key()) && CallTree.canBeCallable(borrowTerm);
    }

    /** True when the switch is on and the paper may be callable: the quote, the booking and the line note all read this. */
    boolean callableAsked(Instrument kit, boolean foreign) {
        return borrowCallable && callableOffered(kit, foreign);
    }

    /**
     * The CALLABLE switch (CD4), beside the bond's term: two chips, off by
     * default, kept across the clock's redraw in borrowCallable. On, it says
     * from when the call is and what it adds to the coupon - the quote's own
     * (callWords, Game.callSpread()) - or, with nothing asked yet, that the
     * quote will.
     */
    VBox callableSwitch(DebtQuote quote) {
        String[] names = {"Not callable", "Callable"};
        String on = quote != null && quote.callable() && callWords != null
                ? "Callable at " + String.format("%.0f", CallTree.CALL_PRICE) + " " + callWords + "."
                : "Callable at " + String.format("%.0f", CallTree.CALL_PRICE) + " from year "
                        + CallTree.firstCallYears(borrowTerm) + " on: the coupon pays for the right. Ask for something and "
                        + "the quote says what it adds.";
        return setting("CALLABLE", CALLABLE_SALE_INFO, names, borrowCallable ? names[1] : names[0],
                new String[] {"The city cannot call it before it falls due.", on}, null, pick -> {
                    borrowCallable = pick.equals(names[1]);
                    showFinanceMenu();
                });
    }

    /** A callable sale's line on the auction card (CD4): from when it can be called and what the call adds to the coupon. Called only for a callable quote. */
    HBox callableLine() {
        return cardLine("Callable at " + String.format("%.0f", CallTree.CALL_PRICE), callWords == null ? "" : callWords,
                null, CALLABLE_SALE_INFO);
    }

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

    /** What the box says under itself when an entry cannot be read. Pure. */
    static String askRefusal(String typed) {
        return "“" + typed.trim() + "” is not an amount: digits, then k, M, B or T - 40B, 2.5T, 750M "
                + "or 12,000,000. The ask stays as it was.";
    }

    /** The ask written in full and short: {"$2,500,000,000,000", "$2.5T"} - the second null when it would say the same; nothing asked, {"nothing asked for yet", null}. Pure. */
    String[] askShown(double ask, boolean foreign, String money) {
        if (!(ask > 0)) return new String[] { "nothing asked for yet", null };
        String exact = Money.write(String.format("%,.0f", Money.toDollars(ask)));   // what was typed, to the dollar
        String full = foreign ? marked(markOf(money), exact) : exact;
        String brief = foreign ? inMoney(money, ask) : d(ask);
        return new String[] { full, full.equals(brief) ? null : brief };
    }

    /** The ± steps for an ask: one unit of its leading digit and a tenth of that - $1B and $100M at $3.4B - never under a lot; at nothing, one lot. Pure. */
    static double[] askSteps(double ask, double lot) {
        return ham.citybuildersim.MagnitudeSteps.of(ask, lot);
    }

    /** What a step or a scale starts from: what is typed and not yet set, when it reads as an amount, else the ask. */
    double askBase() {
        double typed = askTyped == null ? Double.NaN : askFromWords(askTyped);
        return Double.isNaN(typed) ? borrowAsk : typed;
    }

    /** The ask set by a step, a preset or clear: what was typed and the refusal go, and the page is drawn on it. */
    void setAsk(double ask) {
        borrowAsk = Double.isFinite(ask) ? Math.max(0, ask) : 0;
        askTyped = null;
        askRefused = null;
        askField = null;
        showFinanceMenu();
    }

    /** One preset of the ask: what it is called, and the model's figure it sets. */
    record AskPreset(String name, double ask) { }

    /**
     * The ask's presets, every figure a model getter's, each offered only
     * when it is something: at home, the minimum issue (at least a lot, as
     * "the minimum" always set it), what falls due in the next twelve months
     * (DebtManager.dueWithin()), a month of the treasury's spending
     * (Game.monthOfSpending()), a year of tax as the market prices it
     * (DebtManager.annualCapacityRevenue()) and what the treasury is
     * overdrawn by (Game.cashShortfall()); abroad, in the money the ask is
     * in (CD8), the minimum (Game.minimumIssueSizeIn()) and what the paper
     * abroad asks in the next twelve months (DebtManager.dueAbroadWithinUsd(),
     * over the money's US$ per unit - the one conversion the screen makes,
     * there being no getter that reads it in the money's own units).
     * Pure.
     */
    List<AskPreset> askPresets(Instrument kit, boolean foreign) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        List<AskPreset> out = new ArrayList<>();
        out.add(new AskPreset("the minimum", Math.max(foreign ? g.minimumIssueSizeIn(borrowMoney) : g.minimumIssueSize(), lot(kit, foreign))));
        double[] figures = foreign
                ? new double[] { ledger.dueAbroadWithinUsd(12) / ledger.usdPer(borrowMoney) }
                : new double[] { ledger.dueWithin(12), g.monthOfSpending(), ledger.annualCapacityRevenue(), g.cashShortfall() };
        String[] names = foreign
                ? new String[] { "falls due abroad within a year" }
                : new String[] { "falls due within a year", "a month's spending", "a year of tax", "overdrawn by" };
        for (int i = 0; i < figures.length; i++) {
            if (figures[i] > 0 && Double.isFinite(figures[i])) out.add(new AskPreset(names[i], figures[i]));
        }
        return out;
    }

    /**
     * The box the ask is typed in (0.7.40), the house's search box: what is
     * typed and not yet set lives through a month's redraw, and the focus
     * with it. Enter sets the ask; so does leaving the box - checked once the
     * leaving is over, so a redraw that took the box away is not mistaken
     * for it.
     */
    Node askBox(boolean foreign) {
        if (askTyped != null && askTypedOver != borrowAsk) askTyped = null;
        String shown = askTyped == null ? "" : askTyped;
        javafx.scene.control.TextField box = searchBox(shown,
                foreign ? "type it: 40M, 2.5B" : "type it: 40B, 2.5T, 750M", 240, typed -> {
                    askTyped = typed;
                    askTypedOver = borrowAsk;
                }, null);
        Kept.give(box.onActionProperty(), e -> commitAsk(box, true));
        // Kept (KP5): the box is the one the last draw made, so the focus listener is added once; it reads the box it is on and the
        // screen's own fields when it fires.
        if (Kept.isNew(box)) {
            box.focusedProperty().addListener((o, was, now) -> {
                if (now) return;
                javafx.application.Platform.runLater(() -> {
                    if (box.getScene() != null && !box.isFocused()) commitAsk(box, false);
                });
            });
        }
        // A press that changed what the box should say - a chip or a step that moved the ask, a typed amount set - while the box has
        // the focus: a kept draw never sets a field under the player's typing (Kept.text), and what is typed always reaches askTyped,
        // so a box that differs from it under the focus is one a press has changed. Set here, the caret at the end.
        if (box.isFocused() && !shown.equals(box.getText())) {
            box.setText(shown);
            box.positionCaret(shown.length());
        }
        boolean again = askTyping;
        askTyping = false;
        askField = box;
        if (again) {
            javafx.application.Platform.runLater(() -> {
                // A kept box keeps the focus across a redraw: it is never refocused when it has it, nor its caret moved.
                if (box.isFocused()) return;
                box.requestFocus();
                box.positionCaret(box.getText().length());
            });
        }
        HBox row = Kept.row(Palette.GAP, box, words("Enter sets it", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * What is in the box, set as the ask - or, when it cannot be read, said
     * under the box with the ask left as it was. Enter draws the page at
     * once; leaving the box asks the window for a redraw, which waits for the
     * mouse button to come up (UserInterface.redrawSoon()), so the press that
     * took the focus away still lands on what it was aimed at.
     */
    private void commitAsk(javafx.scene.control.TextField box, boolean enter) {
        String typed = box.getText() == null ? "" : box.getText().trim();
        boolean changed;
        if (typed.isEmpty()) {
            changed = askRefused != null;
            askTyped = null;
            askRefused = null;
        } else {
            double ask = askFromWords(typed);
            if (Double.isNaN(ask)) {
                changed = !askRefusal(typed).equals(askRefused);
                askRefused = askRefusal(typed);
                askTyped = typed;
                askTypedOver = borrowAsk;
            } else {
                changed = true;
                borrowAsk = ask;
                askTyped = null;
                askRefused = null;
            }
        }
        askField = null;
        if (enter) showFinanceMenu();
        else if (changed) ui.redrawSoon();
    }

    /** A kind's tile line abroad: dollar paper is the world's, at its price, not an auction's (spec-city-debt.md 2.7). */
    static String abroadLine(Instrument kit) {
        return "Note".equals(kit.key()) ? "At a discount: no coupon." : "The world's price; the whole face at the end.";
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

    /**
     * One instrument as a tile: its swatch-tinted icon, its name and (i), the range it is issued over, its line;
     * picked, its ground and edge lit. At home there are five of them in a half-width card (CD5), so the tile is
     * drawn a size down - a smaller icon, a name a point smaller, less padding - and "Amortizing" does not break.
     */
    VBox instrumentTile(Instrument kit, boolean on, boolean foreign) {
        boolean compact = !foreign;
        Label name = Kept.label(kit.name());
        name.setStyle(Palette.strong(compact ? Palette.SIZE_BODY : Palette.SIZE_BODY + 1, Palette.TEXT_HEAD));
        name.setMinWidth(0);
        name.setWrapText(true);
        HBox top = Kept.row(compact ? 4 : 6, iconSquare(Icons.PAPER, kit.colour(), compact ? 20 : 24, compact ? 11 : 13), name,
                infoButton(foreign ? abroadBlurb(kit, borrowMoney) : kit.blurb(), true));
        top.setAlignment(Pos.CENTER_LEFT);
        VBox t = Kept.column(4, top, muted(kit.range()),
                words(foreign ? abroadLine(kit) : kit.line(), Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        t.setMaxWidth(Double.MAX_VALUE);
        t.setMaxHeight(Double.MAX_VALUE);
        String rest = (compact ? "-fx-padding: 8 6 8 8;" : "-fx-padding: 8 10 8 10;")
                + " -fx-background-radius: 6; -fx-border-radius: 6; -fx-cursor: hand;";
        String ground = on ? " -fx-background-color: " + Palette.PINNED + "; -fx-border-color: " + Palette.ACCENT + ";"
                : " -fx-background-color: " + Palette.PANEL + "; -fx-border-color: " + Palette.EDGE + ";";
        t.setStyle(rest + ground);
        Kept.give(t.onMouseClickedProperty(), e -> {
            if (borrowType.equals(kit.key())) return;
            borrowType = kit.key();
            borrowTerm = nearestTerm(kit, "Note".equals(kit.key()) ? 6 : 10);
            borrowAsk = 0;
            showFinanceMenu();
        });
        return t;
    }

    /**
     * The terms at home as columns of today's fair yield (DebtManager.
     * fairYield() of the kind at the term's months, with the ask on the
     * books): the chosen in the money blue, the rest grey; a click picks one.
     * The chosen term's is the quote's own fair, so the column and the
     * auction under it agree to the digit. A bond term whose line is still
     * open says under itself which it would reopen, and is struck on the
     * months that line has left, as the quote is.
     */
    Node termColumns(Instrument kit, DebtQuote quote) {
        DebtManager ledger = ui.game.getDebtManager();
        Auction.Kind kind = auctionKind(kit);
        Auction.Result sale = quote == null ? null : quote.auction();
        boolean floating = kind == Auction.Kind.FLOATING, linked = kind == Auction.Kind.LINKED;
        List<Column> cols = new ArrayList<>();
        boolean reopening = false;
        // The tallest bar a floater's margin is drawn against: never under 25 basis points, so a margin near nothing stays low.
        double marginScale = 0;
        if (floating) {
            for (int t : kit.terms()) marginScale = Math.max(marginScale, ledger.fairMargin(termMonths(kit, t), Math.max(0, borrowAsk)));
            marginScale = Math.max(marginScale, 0.0025);
        }
        for (int t : kit.terms()) {
            final int chosen = t;
            // A callable ask (CD4) reopens a callable line, and the columns stay the curve's own yields: the quote's fair is the chosen one's only when the paper cannot be called (its fair carries the option).
            boolean option = callableAsked(kit, false) && CallTree.canBeCallable(t);
            Debt line = "Term".equals(kit.key()) ? ledger.benchmarkLine(t, option) : null;
            int months = line != null ? line.getRemainingMonths() : termMonths(kit, t);
            double comp = ledger.compression(months);
            String off = comp > 1e-6 ? String.format(", %.2f points off for the central bank", comp * 100) : "";
            Runnable pick = () -> { borrowTerm = chosen; showFinanceMenu(); };
            boolean thisOne = t == borrowTerm && sale != null && !sale.isEmpty();
            if (floating || linked) {
                // CD5 (spec-city-debt.md 2.4 and 2.5): the figure is what prices the paper at 100 - a floater's margin over
                // the dial, a linker's real coupon and the inflation it prices - and the chosen term's is the sale's own.
                double face = thisOne ? sale.ask().face() : Math.max(0, borrowAsk);
                String colour = t == borrowTerm ? Palette.MONEY : Palette.TEXT_SPENT;
                String when = t + " " + kit.unit() + ": fair ";
                if (floating) {
                    double margin = thisOne ? sale.ask().fairCoupon() : ledger.fairMargin(months, face);
                    cols.add(new Column(t + " y", null, marginWords(margin),
                            List.of(Segment.of(Math.max(0, margin), colour)), false, null, null,
                            when + marginWords(margin) + " (the policy rate is " + pct2(ledger.getPolicyRate())
                                    + " today)" + (borrowAsk > 0 ? ", for this amount" : "") + off, pick));
                } else {
                    double real = thisOne ? sale.ask().fairCoupon() : ledger.fairRealCoupon(months, face);
                    double inflation = ledger.breakevenInflation(months, face);
                    cols.add(new Column(t + " y", "prices " + pc1(inflation) + " inflation", "real " + pct2(real),
                            List.of(Segment.of(Math.max(0, real), colour)), false, null, null,
                            when + "real coupon " + pct3(real) + ", pricing in " + pc1(inflation) + " a year of inflation"
                                    + (borrowAsk > 0 ? ", for this amount" : "") + off, pick));
                }
                continue;
            }
            double fair = thisOne && !option ? sale.ask().fair()
                    : ledger.fairYield(kind, months, Math.max(0, borrowAsk));
            String sub = line == null ? null : "reopens\n" + pieceName(line);
            reopening |= line != null;
            cols.add(new Column(t + ("Note".equals(kit.key()) ? " mo" : " y"), sub, pct2(fair),
                    List.of(Segment.of(fair, t == borrowTerm ? Palette.MONEY : Palette.TEXT_SPENT)), false, null, null,
                    t + " " + kit.unit() + ": fair " + pct3(fair) + (borrowAsk > 0 ? " for this amount" : " today")
                            + (line != null ? ", reopening the " + pieceName(line) : "") + off,
                    pick));
        }
        Node picture = columns(cols, floating ? marginScale : 0, 0, 120);
        if (!reopening) return picture;
        // The line's name takes a second line under the label, which the columns' foot has no room for.
        return Kept.scope("reopens", () -> {
            Region room = Kept.region();
            room.setMinHeight(14);
            room.setPrefHeight(14);
            return Kept.column(0, picture, room);
        });
    }

    /** What the term columns' fair figure is called, by kind (CD5): a yield for a bill and the bonds, a margin for a floater, a real coupon for a linker. */
    static String fairWord(Instrument kit) {
        return switch (kit.key()) {
            case "Float"  -> "MARGIN";
            case "Linked" -> "REAL COUPON";
            default       -> "YIELD";
        };
    }

    /** The terms abroad as chips, each with the world's rate for it in its tooltip: in the money asked in (CD8), that money's curve, and the tooltip names it. */
    Node termChips(Instrument kit) {
        DebtManager ledger = ui.game.getDebtManager();
        int moneyAt = ForeignAccounts.moneyIndex(borrowMoney);
        String whose = moneyAt <= 0 ? "the world's" : ForeignAccounts.MONEY_NAME[moneyAt] + "'s";
        List<String> names = new ArrayList<>();
        for (int t : kit.terms()) names.add(String.valueOf(t));
        String[] all = names.toArray(new String[0]);
        javafx.scene.layout.FlowPane chips = chipStrip(all, String.valueOf(borrowTerm), Palette.SIZE_LABEL, pick -> {
            borrowTerm = Integer.parseInt(pick);
            showFinanceMenu();
        });
        chips.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < all.length && i < chips.getChildren().size(); i++) {
            int t = Integer.parseInt(all[i]);
            int months = "Note".equals(kit.key()) ? t : t * 12;
            // Kept (KP5): the chip's own tooltip (Kept.tip); a Tooltip.install or a setTooltip on a kept chip is uninstalled at the draw's end.
            if (chips.getChildren().get(i) instanceof Button b) {
                Kept.tip(b, whose + " rate at " + t + " " + kit.unit() + ": " + pct2(ledger.foreignCurveRate(borrowMoney, months)), 200);
            }
        }
        return chips;
    }

    /** What the quoted paper is called on its card: "10-year bond", "6-month bill", "20-year amortizing bond", "5-year floating-rate note", "30-year inflation-linked bond", "... in dollars" (in euros, in yen... abroad: borrowMoney). */
    String quoteName(Instrument kit, boolean foreign) {
        String what = switch (kit.key()) {
            case "Note"   -> borrowTerm + "-month bill";
            case "Serial" -> borrowTerm + "-year amortizing bond";
            case "Float"  -> borrowTerm + "-year floating-rate note";
            case "Linked" -> borrowTerm + "-year inflation-linked bond";
            default       -> borrowTerm + "-year " + (callableAsked(kit, foreign) ? "callable " : "") + "bond";
        };
        return what + (foreign ? " in " + moneyWords(borrowMoney) : "");
    }

    /**
     * THE QUOTE: the offer card on exactly the terms the button books. At
     * home that is the auction at the player's highest yield (auctionQuote());
     * abroad the land office's card, and why the proceeds are not the ask.
     */
    VBox quoteCard(Instrument kit, DebtQuote quote, boolean foreign) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        Auction.Result sale = foreign || quote == null ? null : quote.auction();
        // Kept (KP5): each shape the card takes is a scope of its own.
        if (quote == null || quote.isEmpty()) {
            if (sale != null && !sale.isEmpty()) {
                // Asked, and not a dollar sold: the bids do not reach any of it at the highest yield taken.
                return Kept.scope("none", () -> {
                    return cardOn(cardStyle(Palette.BAD), caption("THE QUOTE", null), words(sale.cap().fill()
                            ? "No bidder's rule takes any of this at any yield: nothing would be sold."
                            : String.format("No bidder bids anything at or under %s, the highest yield you will take: "
                                    + "nothing would be sold. Raise it, or choose Fill it.", pct3(sale.ceiling())),
                            Palette.SIZE_BODY + 1, Palette.BAD_TEXT));
                });
            }
            return Kept.scope("nothing", () -> card(caption("THE QUOTE", null), words(NO_ASK, Palette.SIZE_BODY + 1, Palette.TEXT_MUTED)));
        }
        if (sale != null) return Kept.scope("auction", () -> auctionQuote(kit, quote, sale));
        int month = g.getMonth();
        int months = "Note".equals(kit.key()) ? borrowTerm : borrowTerm * 12;
        String ending = "the whole face falls due in " + CityCalendar.formatShort(month + months);
        java.util.function.DoubleFunction<String> w = foreign ? figuresIn(borrowMoney) : this::d;
        DebtQuote booked = quote;
        int term = borrowTerm;
        double ask = borrowAsk;
        boolean hold = borrowHold;
        String money = borrowMoney;
        Auction.Cap cap = borrowCap;
        return Kept.scope("offer", () -> {
            VBox offer = offerCard(quoteName(kit, foreign), foreign ? abroadBlurb(kit, money) : kit.blurb(), quote, pct2(quote.marketRate()) + " a year",
                    rateColour(quote, ledger), ending, "Issue for " + w.apply(quote.cashReceived()), () -> {
                        String summary = foreign ? g.handleForeignLogic(kit.key(), money, ask, term, lot(kit, foreign), hold)
                                                 : executeDebtLogic(kit.key(), ask, term, lot(kit, foreign), cap);
                        borrowAsk = 0;
                        showDebtResultMenu(booked, foreign, money, summary);
                    }, w);
            if (Math.abs(quote.cashReceived() - borrowAsk) > borrowAsk * .005) {
                Node why = Kept.scope("why", () -> noteLine(String.format("That is %s %s than you asked for.",
                        w.apply(Math.abs(quote.cashReceived() - borrowAsk)),
                        quote.cashReceived() > borrowAsk ? "more" : "less"), PROCEEDS_INFO, 560));
                offer.getChildren().add(Math.max(0, offer.getChildren().size() - 1), why);
            }
            return offer;
        });
    }

    /**
     * THE QUOTE at home (CD2): the offer card of a sale at auction, in the
     * land office's shape - the paper's name and (i), what the sale settles
     * at, the face, the cash, the monthly cost and the cost all in, when it
     * falls due, how the auction went - and the button, which books THIS
     * quote at THIS cap (executeDebtLogic() hands the cap to the same
     * handler). A sale the bids would not cover says what it sells instead
     * of what was asked, and the button says so.
     */
    VBox auctionQuote(Instrument kit, DebtQuote quote, Auction.Result sale) {
        Game g = ui.game;
        DebtManager ledger = g.getDebtManager();
        java.util.function.DoubleFunction<String> w = this::d;
        Label title = Kept.label(quoteName(kit, false));
        title.setWrapText(true);
        title.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        HBox head = Kept.row(Palette.GAP_TIGHT, title, infoButton(kit.blurb(), false));
        head.setAlignment(Pos.CENTER_LEFT);

        Label settles = Kept.label(settlesAt(kit, sale));
        settles.setWrapText(true);
        settles.setStyle(Palette.figure(Palette.SIZE_BODY, rateColour(quote, ledger)));

        VBox figures = Kept.column(3,
                offerLine("Face - what the city owes", w.apply(quote.faceValue()), Palette.TEXT_BODY),
                offerLine("Cash it brings", w.apply(quote.cashReceived()), Palette.GOOD),
                offerLine("Monthly cost", quote.monthlyInterest() > 0 ? w.apply(quote.monthlyInterest()) + " a month"
                        + monthlyWords(kit) : "none - it pays no coupon", Palette.TEXT_BODY),
                offerLine(totalWords(kit), w.apply(quote.totalCost()), Palette.TEXT_BODY));

        int due = g.getMonth() + sale.ask().months();
        Label end = Kept.label("Serial".equals(kit.key())
                ? "a slice of the face falls due every year, the last in " + CityCalendar.formatShort(due)
                : "Linked".equals(kit.key())
                ? "the face, or the indexed principal if that is more, falls due in " + CityCalendar.formatShort(due)
                : "the whole face falls due in " + CityCalendar.formatShort(due));
        end.setWrapText(true);
        end.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Label how = Kept.label(String.format("Stops at %s, %s over fair, covered %s", pct3(sale.stop()), bp(sale.tail()), Formats.times(sale.cover())));
        how.setWrapText(true);
        how.setStyle(Palette.words(Palette.SIZE_LABEL, tailTone(sale)) + " -fx-font-weight: bold;");

        VBox card = Kept.column(6, head, settles);
        // A callable sale says from when, and what the call adds to the coupon (CD4).
        // Kept (KP5): what a card says only sometimes is a scope of its own.
        if (quote.callable() && callWords != null) {
            card.getChildren().add(Kept.scope("call", () -> {
                Label call = Kept.label(String.format("Callable at %.0f ", CallTree.CALL_PRICE) + callWords);
                call.setWrapText(true);
                call.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                return call;
            }));
        }
        card.getChildren().addAll(figures, end, how);
        if (sale.shortSale()) {
            // A bill's ask is the cash, and its face the lot that would bring it: a short bill says it in cash.
            card.getChildren().add(Kept.scope("sells", () -> {
                Label sells = Kept.label("Note".equals(kit.key())
                        ? String.format("Raises %s of the %s asked: the bids do not reach the face that needs, at %s.",
                                w.apply(quote.cashReceived()), w.apply(borrowAsk), pct3(sale.ceiling()))
                        : String.format("Sells %s of the %s asked: the bids do not reach more at %s.",
                                w.apply(sale.sold()), w.apply(sale.ask().face()), pct3(sale.ceiling())));
                sells.setWrapText(true);
                sells.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.BAD_TEXT) + " -fx-font-weight: bold;");
                return sells;
            }));
        } else if ("Note".equals(kit.key()) && Math.abs(quote.cashReceived() - borrowAsk) > borrowAsk * .005) {
            card.getChildren().add(Kept.scope("why", () -> noteLine(String.format("That is %s %s than you asked for.",
                    w.apply(Math.abs(quote.cashReceived() - borrowAsk)),
                    quote.cashReceived() > borrowAsk ? "more" : "less"), PROCEEDS_INFO, 560)));
        }
        Region push = Kept.region();
        VBox.setVgrow(push, Priority.ALWAYS);
        card.getChildren().add(push);

        DebtQuote booked = quote;
        int term = borrowTerm;
        double ask = borrowAsk;
        Auction.Cap cap = borrowCap;
        boolean callable = quote.callable();
        // Kept (KP5): the button handed back; its text and its disabling are set on both sides of the sale that raises nothing.
        Button go = Kept.of(Button.class, Button::new);
        // A sale that does not cover its own fixed cost raises nothing: the button does not offer it.
        boolean raises = quote.cashReceived() > 0;
        go.setText(raises ? (sale.shortSale() ? "Sell what the bids cover · raise " : "Hold the auction · raise ")
                + w.apply(quote.cashReceived()) : "Nothing is raised after the fixed cost of " + w.apply(sale.ask().fee()));
        Kept.give(go.disableProperty(), !raises);
        go.setWrapText(true);
        go.setMaxWidth(Double.MAX_VALUE);
        go.setStyle(Palette.words(Palette.SIZE_LABEL, "white") + " -fx-background-color: " + Palette.CONFIRM + ";");
        Kept.give(go.onActionProperty(), e -> {
            String summary = executeDebtLogic(kit.key(), ask, term, lot(kit, false), cap, callable);
            borrowAsk = 0;
            showDebtResultMenu(booked, false, null, summary);
        });
        card.getChildren().add(go);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Double.MAX_VALUE);
        card.setStyle("-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";");
        return card;
    }

    /** What the monthly cost is read at (CD5): a floater's at today's dial, a linker's at today's index; nothing to add for the rest. */
    static String monthlyWords(Instrument kit) {
        return switch (kit.key()) {
            case "Float"  -> " at today's dial";
            case "Linked" -> " at today's index";
            default       -> "";
        };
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
    String settlesAt(Instrument kit, Auction.Result r) {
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
     * bank's room alone. `r` is the quote's own result, and `quote` the quote
     * (null: none): a callable one adds its line to the result (CD4).
     */
    VBox auctionCard(Instrument kit, Auction.Result r, DebtQuote quote) {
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
        if (quote != null && quote.callable()) result.getChildren().add(3, Kept.scope("callable", this::callableLine));
        if (!r.shortSale() && r.tail() > Auction.MAX_TAIL + 1e-9) {
            result.getChildren().add(Kept.scope("tail", () -> muted(String.format("The tail costs the city %s a year: %s sold, %s over fair.",
                    d(r.sold() * r.tail()), d(r.sold()), bp(r.tail())))));
        }
        VBox bank = Kept.column(8);
        bank.getChildren().addAll(Kept.scope("room", () -> bankRoomRows(r)));
        card.getChildren().add(pair(result, bank));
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

        /** JavaFX shape paths consume floats; store and draw that projection, without a pixel quantum or epsilon. Labels retain doubles. */
        private static double path(double v) { return (double) (float) v; }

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

        private Reading prepare(double w) {
            List<Ink> ink = new ArrayList<>();
            Auction.Ask ask = r.ask();
            double face = ask.face(), fair = ask.fair();
            boolean fill = r.cap().fill();
            double lo = fair - .002;
            double hi = (fill ? r.stop() : r.ceiling()) + .005;
            if (hi - lo < .01) hi = lo + .01;
            final double from = lo, to = hi;
            final double plotW = w - LEFT - RIGHT, plotH = H - TOP - FOOT;
            java.util.function.DoubleUnaryOperator x = v -> LEFT + plotW * (v - from) / (to - from);
            // Divide by face before the fixed 1.4 scale: 0, half and one have invariant positions, avoiding scale-induced dust in label layout's doubles.
            java.util.function.DoubleUnaryOperator y = v -> TOP + plotH * (1 - Math.min(Math.max(v / face, 0), 1.4) / 1.4);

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

    /** AND THE DOLLARS: convert and spend, or hold as reserves (the spec's W8); AND THE EUROS, YEN... where the money borrowed is another of the eight (CD8), the hold line saying they stay in the vault in that money. */
    VBox dollarsCard() {
        String[] names = {"Convert and spend it", "Hold it as reserves"};
        boolean usd = ForeignAccounts.moneyIndex(borrowMoney) <= 0;
        String in = moneyWords(borrowMoney);
        return card(setting("AND THE " + in.toUpperCase(java.util.Locale.ROOT), dollarsInfo(borrowMoney), names, borrowHold ? names[1] : names[0],
                new String[] {usd ? "Spending it leaves a dollar debt with nothing behind it."
                                  : "Spending it leaves a debt in " + in + " with nothing behind it.",
                        usd ? "Holding it leaves the net position unchanged and the next bond cheaper - and buys nothing today."
                            : "The " + in + " stay in the vault, in " + in + ": the debt and the holding are one money, "
                                + "so the net position is unchanged and the next bond cheaper - and it buys nothing today."},
                null, pick -> {
                    borrowHold = pick.startsWith("Hold");
                    showFinanceMenu();
                }));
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
                            + "%.2f points lower for it. Its dial aims at %.0f%% of the city's term paper and it holds %.0f%%.",
                    d(cb.getPaperHeld()), ledger.compression(360) * 100, cb.getTargetShare() * 100,
                    ledger.centralBankShareOfTerm() * 100);
        }
        return s + String.format(" %s is chasing goods - everything the public holds at the bank - against a month's "
                + "output of %s.", d(ui.game.getM2()), d(ui.game.getEconomyManager().getMonthGdp()));
    }

    void moneyPage(VBox page) {
        CentralBank cb = ui.game.getCentralBank();
        // Kept (KP5): each part of the page is a scope of its own.
        page.getChildren().add(Kept.scope("lead", () -> infoLine("The central bank has made " + d(cb.m0()) + " and not taken it back; the public "
                + "holds " + d(ui.game.getM2()) + ".", moneyInfo(), true, Palette.SIZE_BODY + 1, Palette.TEXT_LABEL, 900)));
        Node book = Kept.scope("book", () -> centralBookCard(cb));
        Node publicHolds = Kept.scope("public", () -> publicCard(cb));
        page.getChildren().add(Kept.scope("pair", () -> pair(book, publicHolds)));
        page.getChildren().add(Kept.scope("month", () -> thisMonthCard(cb)));
        HistorySave h = ui.game.getHistorySave();
        if (h.months() >= 2) {
            Node m2 = Kept.scope("m2", () -> smallChart("M2 AND M0", h, new String[] {"m2", "m0"}, new String[] {"M2", "M0"},
                    new String[] {Palette.ACCENT, Palette.PEOPLE}));
            Node advanced = Kept.scope("advanced", () -> smallChart("ADVANCED TO THE TREASURY", h, new String[] {"advancesToTreasury"},
                    new String[] {"Advanced to the treasury"}, new String[] {Palette.MONEY}));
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
        card.getChildren().add(keyRow(keySwatch(Palette.MONEY_DARK, "window " + d(cb.getAdvancesToBank())),
                keySwatch(Palette.MONEY_LIGHT, "the treasury " + d(cb.getAdvancesToTreasury())),
                keySwatch(Palette.MONEY, "the city's paper " + d(cb.getPaperHeld())),
                keySwatch(Palette.ORE, "the vault " + d(cb.getVault()))));
        card.getChildren().add(cardLine("What it owes - M0", d(m0), null));
        card.getChildren().add(segmentBar(owes, scale, null, 0, 14));
        card.getChildren().add(Kept.scope("owesKey", () -> keyRow(keySwatch(Palette.MONEY_DARK, "reserves " + d(cb.getReserves())),
                keySwatch(Palette.MONEY, "currency " + d(cb.getCurrency())),
                equity > 0 ? keySwatch(Palette.TEXT_SPENT, "equity") : null)));
        card.getChildren().add(cardLine("Equity", d(equity), equity < 0 ? Palette.BAD : null));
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
        VBox card = card(caption("WHAT THE PUBLIC HOLDS - M2", M2_INFO, hint("made: " + d(cb.m0()))));
        card.getChildren().add(figure(d(g.getM2()), 22, Palette.TEXT_HEAD));
        card.getChildren().add(segmentBar(List.of(
                seg(g.getHouseholdDeposits(), Palette.PEOPLE, "the households' deposits " + d(g.getHouseholdDeposits())),
                seg(g.getSectorDeposits(), Palette.BUSINESS, "the businesses' deposits " + d(g.getSectorDeposits())),
                seg(bank.getForeignDeposits(), Palette.ORE, "money from abroad on deposit " + d(bank.getForeignDeposits())),
                seg(cb.getCurrency(), Palette.MONEY_LIGHT, "currency " + d(cb.getCurrency()))), 0, null, 0, 14));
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
        List<TimeChart.Line> lines = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            lines.add(new TimeChart.Line(keys[i], names[i], colours[i], 0, h.aligned(keys[i]),
                    v -> HistoryScreen.plotScale(unit, v), v -> ui.historyScreen.fmtUnit(unit, v), ""));
        }
        // Kept (KP5), as the Bank's charts are: made once in its scope, told its data and its size at every draw.
        TimeChart chart = Kept.of(TimeChart.class, () -> new TimeChart(new ChartModel(), java.util.Set.of(), false));
        chart.setData(h.getMonth(), lines, HistoryScreen.axisFor(unit), null, false, false, null,
                List.of(), List.of(), List.of(), "no months recorded yet");
        chart.setSize(560, 140);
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
        double face = market.totalFace();
        double business = g.getEconomyManager().getBusinessDebtManager().getEverythingOwed();
        List<BondMarket.Issuer> issuers = market.byIssuer();
        // Kept (KP5): each part of the page is a scope of its own.
        page.getChildren().add(Kept.scope("figures", () -> vitalsBar(
                limitCell("OUTSTANDING", d(face), market.getBonds().size() + " bonds", Palette.TEXT_HEAD),
                limitCell("OF BUSINESS DEBT", business > 0 ? pc1(face / business) : "—",
                        "bank loans and bonds together, " + d(business), Palette.TEXT_HEAD),
                limitCell("COUPONS", face > 0 ? pct2(market.averageCoupon()) : "—", "weighted by face", Palette.TEXT_HEAD),
                limitCell("ISSUERS", String.valueOf(issuers.size()), "businesses with a bond out", Palette.TEXT_HEAD))));
        if (market.getBonds().isEmpty()) {
            page.getChildren().add(Kept.scope("none", () -> card(caption("EVERY ISSUE", null), line(NO_BONDS))));
        } else {
            page.getChildren().add(Kept.scope("holders", () -> card(caption("WHO HOLDS THEM", PRICES_INFO), holdersBar(new double[] {
                    market.faceHeldByHouseholds(), market.faceHeldByBank(), market.faceHeldByCompanies(),
                    market.faceHeldByWorld(), market.faceHeldByCity()}, 16, true))));
            page.getChildren().add(Kept.scope("issuersHead", () -> sectionHead("EVERY ISSUER", hint("tap one for its largest bond's book"))));
            page.getChildren().add(Kept.scope("issuers", () -> {
                GridPane cards = equalColumns(4, TILE_GAP);
                for (int i = 0; i < issuers.size(); i++) {
                    BondMarket.Issuer is = issuers.get(i);
                    VBox c = Kept.scope("issuer:" + is.issuer(), () -> issuerCard(is));
                    GridPane.setFillHeight(c, true);
                    cards.add(c, i % 4, i / 4);
                }
                return cards;
            }));
        }
        Node month = Kept.scope("month", () -> bondMonthCard(market));
        Node books = Kept.scope("books", () -> orderBooksCard(market));
        page.getChildren().add(Kept.scope("pair", () -> pair(month, books)));
        if (!market.getBonds().isEmpty()) {
            page.getChildren().add(fold("bonds:grids", "every bond, and who holds each, as tables", () -> bondGrids(market)));
        }
    }

    /** One issuer as a card: its sector's icon, its face, its bonds and their coupons, its nearest maturity, its holders; a click opens its largest bond's book. */
    VBox issuerCard(BondMarket.Issuer is) {
        Sector sector = ui.game.getSectors().byKey(is.issuer());
        HBox head = Kept.row(6, iconSquare(Icons.ofSector(sector), Palette.BUSINESS, 24, 13),
                words(is.issuer(), Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        head.setAlignment(Pos.CENTER_LEFT);
        String coupons = Math.abs(is.highCoupon() - is.lowCoupon()) < 5e-5 ? pct2(is.lowCoupon())
                : pct2(is.lowCoupon()) + "–" + pct2(is.highCoupon());
        VBox c = Kept.column(5, head, figure(d(is.face()), 17, Palette.TEXT_HEAD),
                words(is.bonds() + (is.bonds() == 1 ? " bond" : " bonds") + " · " + coupons + " · next due "
                        + CityCalendar.formatShort(is.nearestMaturity()), Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                holdersBar(new double[] {is.households(), is.bank(), is.companies(), is.world(), is.city()}, 6, false));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setMaxHeight(Double.MAX_VALUE);
        String rest = "-fx-padding: 10 12 12 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand; -fx-border-color: ";
        // Kept (KP5): the look the pointer calls for is chosen from isHover() where it is set (a kept card is not entered afresh).
        c.setStyle(rest + (c.isHover() ? Palette.BUSINESS : Palette.EDGE) + ";");
        Kept.give(c.onMouseEnteredProperty(), e -> c.setStyle(rest + Palette.BUSINESS + ";"));
        Kept.give(c.onMouseExitedProperty(), e -> c.setStyle(rest + Palette.EDGE + ";"));
        Kept.give(c.onMouseClickedProperty(), e -> {
            bookBondId = is.largestId();
            open("The bond market", "A bond's book", null);
        });
        return c;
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

    /** The old page's two tables, in the fold: every bond with its price and yield, and who holds each. */
    Node bondGrids(BondMarket market) {
        int month = ui.game.getMonth();
        List<CorporateBond> bonds = new ArrayList<>(market.getBonds());
        bonds.sort(java.util.Comparator.comparingInt(CorporateBond::maturityMonth));
        Formats.Unit unit = Formats.Unit.ofRows(bonds.stream().flatMapToDouble(b -> java.util.stream.DoubleStream.of(b.face(), b.households(), b.bank(),
                b.companiesTotal(), b.world())).toArray());   // what every figure of the two tables takes (UX8)
        // Kept (KP5): the two tables are scopes of their own, and a row of each is a scope keyed by its bond.
        GridPane t = Kept.scope("prices", () -> {
            GridPane tab = grid(new double[] {130, 96, 64, 84, 70, 70}, rightAfterFirst(6));
            gridHead(tab, unit.roundedHeader(), "owed", "coupon", "matures", "price", "yield");
            int line = 1;
            for (CorporateBond b : bonds) {
                final int at = line;
                Kept.scope("bond:" + b.id(), () -> {
                    double last = market.lastPrice(b);
                    tab.add(gridCell(b.issuer(), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, at);
                    tab.add(gridCell(Formats.cell(b.face(), unit), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 1, at);
                    tab.add(gridCell(pct2(b.coupon()), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 2, at);
                    tab.add(gridCell(CityCalendar.formatShort(b.maturityMonth()), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 3, at);
                    tab.add(gridCell(Double.isNaN(last) ? per100(market.modelPrice(b, month)) + "*" : per100(last),
                            Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 4, at);
                    tab.add(gridCell(pct2(market.lastYield(b, month)), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 5, at);
                });
                line++;
            }
            return tab;
        });
        GridPane h = Kept.scope("holders", () -> {
            GridPane tab = grid(new double[] {130, 100, 90, 100, 100}, rightAfterFirst(5));
            gridHead(tab, "held by, " + unit.header(), "households", "the bank", "companies", "the world");
            int line = 1;
            for (CorporateBond b : bonds) {
                final int at = line;
                Kept.scope("bond:" + b.id(), () -> {
                    tab.add(gridCell(b.issuer(), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, at);
                    tab.add(gridCell(Formats.cell(b.households(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 1, at);
                    tab.add(gridCell(Formats.cell(b.bank(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 2, at);
                    tab.add(gridCell(Formats.cell(b.companiesTotal(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 3, at);
                    tab.add(gridCell(Formats.cell(b.world(), unit), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 4, at);
                });
                line++;
            }
            return tab;
        });
        return column(t, statementNote(PRICES_INFO), subHead("...and who holds each"), h);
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
        bonds.sort((a, b) -> Double.compare(b.face(), a.face()));
        CorporateBond open = market.bond(bookBondId);
        if (open == null) open = bonds.get(0);

        // The twelve largest as chips, and the open one among them.
        java.util.Map<String, Integer> byName = new java.util.LinkedHashMap<>();
        for (CorporateBond b : bonds) {
            if (byName.size() >= 12 && b != open) continue;
            byName.put(b.issuer() + " " + b.id(), b.id());
        }
        final CorporateBond opened = open;
        javafx.scene.layout.FlowPane chips = Kept.scope("chips", () -> chipStrip(byName.keySet().toArray(new String[0]), opened.issuer() + " " + opened.id(),
                Palette.SIZE_CAPTION, name -> {
                    bookBondId = byName.get(name);
                    showFinanceMenu();
                }));
        chips.setAlignment(Pos.CENTER_LEFT);
        page.getChildren().add(chips);

        CorporateBond b = open;
        OrderBook book = market.bookOf(b);
        double last = market.lastPrice(b);
        VBox facts = Kept.scope("facts", () -> card(caption(b.issuer().toUpperCase() + "'S BOND " + b.id(), String.format(
                        "Its issuer's firms default at %s a year at its leverage, and a holder of its bonds loses %.0f%% of "
                                + "what defaults, where the bank's loans lose %.0f%% - what bonds and loans have given back "
                                + "on average, 1987-2024.", BankScreen.defaultShare(market.defaultRate(b.issuer(), 0, 0)),
                        BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT * 100, BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT * 100)),
                cardLine("Owed", d(b.face()), null),
                cardLine("Coupon", pct2(b.coupon()) + " a year, paid monthly", null),
                cardLine("Sold", CityCalendar.format(b.issueMonth()), null),
                cardLine("Matures", CityCalendar.format(b.maturityMonth()) + " (" + CityCalendar.until(month, b.maturityMonth()) + ")", null),
                cardLine("Worth, at the curve and its issuer's risk", per100(market.modelPrice(b, month)) + " per 100, "
                        + pct2(market.modelYield(b, month)), null),
                cardLine("Last traded", Double.isNaN(last) ? "not yet"
                        : per100(last) + " per 100, in " + CityCalendar.format(book.lastTradeMonth()), null)));
        Node depth = Kept.scope("depth", () -> card(caption("DEPTH", DEPTH_INFO), depthChart(book, b, month)));
        page.getChildren().add(Kept.scope("pair", () -> pair(facts, depth)));
        page.getChildren().add(fold("bond:levels", "the bids and asks, as tables", () -> levelGrids(book, b, month)));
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
        double side = 200;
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

    /** Books the sale the page quoted, at the highest yield it was quoted at (CD2): the handler struck on the same city at the same cap. */
    String executeDebtLogic(String type, double amount, int duration, double rounding, Auction.Cap cap) {
        return executeDebtLogic(type, amount, duration, rounding, cap, false);
    }

    /** ...a bond sold callable if the quote was (CD4): the handler struck on the same city, at the same cap, with the same option. */
    String executeDebtLogic(String type, double amount, int duration, double rounding, Auction.Cap cap, boolean callable) {
        return switch (type) {
            case "Note" -> ui.game.handleTBillLogic(amount, duration, rounding, cap);
            case "Serial" -> ui.game.handleMediumBondLogic(amount, duration, rounding, cap);
            case "Term" -> ui.game.handleLongBondLogic(amount, duration, rounding, cap, callable);
            // CD5: the floating-rate note and the inflation-linked bond, at the page's cap, never callable.
            case "Float" -> ui.game.handleFloatingNoteLogic(amount, duration, rounding, cap);
            case "Linked" -> ui.game.handleLinkedBondLogic(amount, duration, rounding, cap);
            default -> "Unknown instrument.";
        };
    }

    /** Shows the terms the player just agreed to: the quote booked as a receipt, and the ladder with it on the books; or what the booking said when nothing was booked. */
    void showDebtResultMenu(DebtQuote quote, boolean foreign, String money, String summary) {
        // Kept (KP5): its own screen name over the screen's pool, so it arrives afresh and a month that lands while it is open
        // redraws it over its own nodes.
        ui.keepMenu("showDebtResultMenu", () -> showDebtResultMenu(quote, foreign, money, summary), pool,
                () -> drawDebtResult(quote, foreign, money, summary));
    }

    /** The receipt itself, put in the window through setPage(): what keepMenu runs as a kept draw, and what KeptBench runs kept and built new. */
    void drawDebtResult(DebtQuote quote, boolean foreign, String money, String summary) {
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
                    return card(caption(first.isEmpty() ? "ISSUED" : first.toUpperCase(), null),
                            sold, unsold,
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
