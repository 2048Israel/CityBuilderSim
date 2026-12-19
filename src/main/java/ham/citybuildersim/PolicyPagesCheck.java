package ham.citybuildersim;

import ham.citybuildersim.ResearchCatalog.Entry;
import ham.citybuildersim.sectors.Retail;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.Icons;
import ham.citybuildersim.ui.MoneyBench;
import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.Pieces;
import ham.citybuildersim.ui.PolicyBench;
import ham.citybuildersim.ui.PolicyBench.LeverView;
import ham.citybuildersim.ui.PolicyBench.NeedView;
import ham.citybuildersim.ui.PolicyBench.RowView;
import ham.citybuildersim.ui.PolicyBench.TaxRowView;
import ham.citybuildersim.ui.PolicyBench.TileView;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The Policy tab holds in the window: every door lands where the thing is, every page fits, and the hub says what the model holds and
 * no other (ui/PolicyScreen, ui/PolicyBench).
 *
 * WHY (UX23, 2026-12-04). Policy's hub was four area cards and a list of flags, and Money and Zoning were two of six areas. UX23 draws it
 * again - what needs a decision, five areas as tiles, the latest three decisions - and moves what has moved (Money's Bank rules are
 * Credit's; the rest of Money stays by its old door until the batch that draws it elsewhere lands, and Zoning is the Land office's since UX21). A door that lands on
 * the wrong page, a page wider than its sheet, a row whose figure is not the model's, a badge that counts the wrong needs: none of
 * them throws, and nothing else looks at them. Later slices of the batch redraw one Policy page each, and each adds a section here.
 *
 * WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.PolicyBench):
 *
 *   1. EVERY DOOR. Each of the five areas opens by its hub tile (pressed as a hand presses it) and by open(area, null), on its first
 *      page, with the path line Policy > the area (> the page) and its first crumb a way back to the hub; the hub's "Moved:" links
 *      open the old doors; every one of the (area, page) names Policy had before UX23 (TODAYS, the old doors' list) opened by
 *      open(area, page) lands on homeOf's area and page and draws: all where they were but Money's Bank rules, which land on Credit, and
 *      Money's policy rate, its reform and Money with no page, which land on Bank > Central bank > The dials at the rate's and the reform's
 *      row (UX22: the Bank tab shown, its central page The dials, the row's card in the page's window), and Zoning's two (the ground, the
 *      forest law) and the hub's "Zoning ›" link land on the Land office's Zoning tab, on its ground (UX21: PolicyBench.landAt, the office on show,
 *      no Policy page drawn); only Money's currency page still draws by its old door.
 *
 *   2. IT FITS. Every Policy page (the hub, each area's pages, each old door's) at 1920 x 1080 and at the laptop's 1536 x 864, in the
 *      young town and in the city of millions (MoneyPagesCheck's, once): nothing stands past the page's side, no label is cut short
 *      or lies over another (MoneyBench's own measure), the hub is in the panel (mockup 1 is the panel), and the page's scroll is at its top after a door, from a page scrolled down.
 *
 *   3. THE HUB. needs(): the crises before the rest, bad before amber; every row's figure is the getter's (the hunger rate for Food,
 *      the seniors for Pensions, the sectors shut out of borrowing for Credit's one row, the researchers at work for Research),
 *      CAUSED from both sides: the food row is a crisis with food help at nothing and the town hungry, amber as the town stands, and
 *      gone once the town is fed; one sector shut out of borrowing makes the row with figure 1, two make it 2, as ONE row, and none
 *      none. Each tile's badge is the number of needs naming its area, in the worst one's colour. tiles(): each headline figure is the
 *      getter's PolicyScreen's tile reads, and moves with it. The latest three decisions: after three are made through the tray's
 *      Apply, the hub's three are those, newest first, and the card's own three are the ones the log's policy kinds say; pressing
 *      one opens History with that month inside its chart's window.
 *
 *   4. TAXES (the second slice of the redraws). The seven tabs are one page, Policy > Taxes, in the panel at both windows in both cities with
 *      nothing cut (section 2's measure), and its sub-pages (Who pays, the fuel duty, the port dues, the capital gains) the same. The
 *      together dial's ends, step and reading are the Lever's; staged it shows the staged value and the tray lists it until Apply, then the
 *      policy has it. Taxes (TXS2): All three comes first, then a row for each tax with its revenue and city dial. All three
 *      reads "three rates" once they part; each income tax's row stages its own base Lever alone, and one staged over the together move parts
 *      it into the three. The refund alarm's figure is SalesTaxLedger.totalRefunded()
 *      and it is absent when nothing is in refund; Who pays: paid - refunded = net, its rows' figures the ledger's getNet, the refund rows
 *      exactly the sectors in refund. Each sector or band has a dial with a tick at the city rate. Each old name (Everything,
 *      Profit, Sales, Wage, Property, Fuel, Port dues) lands on its home. The way to each tax (ownRate): the row’s "By sector ›" opens
 *      Who pays on it and is marked open; the tax's city rate is on top; a sector's own dial reads the rate it gives - now, at its ends, staged,
 *      in the tray's chip and the row's - with where it stands against the city's rate and "Reset"; Apply stores the move.
 *      What is staged there is one list (stagedAcross, REV-TXS1-B): the tray names and Apply sets every move laid wide and with Who pays
 *      on another tax; a row's door and the dock's × keep it; the three together read and step from the three's staged rates; a sector's
 *      dial stops where its rate is 0%, its points line follows a drag, and a move held at 0% says its points; each share is of THE TAKE.
 *
 *   5. WAGES (the third slice). The floor's one page in the panel at both windows in both cities with nothing cut: who the floor reaches
 *      first (FloorView.nearTotal() and nearShare()), the floor as a knob on ONE line of the wages that judge it - each mark (one adult's
 *      cost, where it starts to bind, the unskilled wage, the going rate, the average) at its getter's value on the line's scale to the pixel,
 *      the knob at the floor and held at the line's end past it, the zones the model's thresholds - the floor's dial ONE slider with the
 *      model's ends, a two-hundredth step and today's-money reading, staged until its Apply; what it pays for, the nations and the tie.
 *      The ladder leaves: Wages > The ladder is an old-door page (PolicyScreen.oldDoorPage), reached by open(Wages, The ladder) and the
 *      floor's line to it.
 *
 *   6. CREDIT (the third slice). Money's Bank rules, redrawn in the panel at both windows in both cities: where the bank stands (Bank's
 *      getters) and the rule that binds it; each BankRules dial and each CreditRules dial one slider with the dial's own ends, step and
 *      reading; capital's and leverage's tracks with the bank today (green) and its own target (grey) at their getters' values on the
 *      dial's scale; only the binding rule's track amber - CAUSED from both sides on the city of millions: move the laws and the amber
 *      follows Bank.leverageBinds(); Money > Bank rules lands on it.
 *
 *   7. TRANSFERS (the sixth slice). One page, Policy > Transfers, in the panel at both windows in both cities with nothing cut, and its six
 *      sub-pages in the city of millions (the young town's are section 9's since TXS1-T); a switch, By whom and The
 *      money, drawn one way whether chosen or not. By whom: six rows WORST FIRST by the level of the alarm the colour comes from (the hub's
 *      own lines, CityNeeds), then by cost - CAUSED: price the town out of a basket and the hungry row is red and first, feed it and the
 *      level and the order move - each row its words, the dial that keeps the promise with its value and its cost, which is PromisesFlow's
 *      promise; the subsidies ONE row; a row opens its sub-page; what a payslip loses a card under the list, its premiums doors. The money:
 *      the SankeyPane's nodes are PromisesFlow.sankey()'s, every zero is named on the line under it and has no node, the head is total(),
 *      treasuryShare() and raised(), each node and each zero a door to its page (the treasury's to Finances) - CAUSED: raise the contribution
 *      and the premiums leave the zeros and become a node, what they raised past the pensions named. The EI dial says "now" (today's claimants
 *      at today's cheque) and the cover and the row say "last month's books" (Checks to settle 6).
 *
 *   8. RESEARCH (the seventh slice). One page, Policy > Research, where there were three (Overview, Funding and Found: each old name lands on
 *      it), in the panel at both windows in both cities with nothing cut. The ALARM is on it exactly when the model's condition holds
 *      (nobody at work on a problem: ResearchView.overview().working() under a half, the hub's research row's own test) and offers both ways
 *      in - "Education" (Build > Education, the door the hub's row has beside it) and "Post a prize" - CAUSED from both sides: the young town
 *      with nobody at research, then a Medical School, a medicine grant and months played. Field by field, each with its icon: the problems in
 *      reach are the model's (Research.openProblems(), ResearchView's count), each named for what it touches with no code in the words and
 *      ending in its arrival (ResearchView.ARRIVAL_LABEL, arrivalWords(), and an (i) with datesInfo(), the world's date on today's rule), then
 *      the prize and the grant ONE line each with the model's dial; the grant is shut, with "Grant unavailable. No school offers this field." under it, for a
 *      field no school hosts (ResearchView.Funding.roomPosts() the test) and open for one a school hosts; the timeline's lanes are exactly the
 *      fields with finds - CAUSED: a find in a field that had none.
 *
 *   9. DOCKED BESIDE THE PANEL (UX23, slice 18; mockups 3 and 6). Who pays, and each of Transfers' six pages, opened in the panel, dock beside it: the
 *      dock showing under its own page key with its head ("Taxes › Who pays", "Transfers › Pensions") and a ×, the path line still naming the page (Back closes it), Taxes' page
 *      or the list by whom (the promise's row marked open, and no other) standing under it in the panel, and the dock's page the same cards the wide page
 *      draws - Who pays' switch, figures and list; the open promise's row keeping its outcome (figure, words and warning) and then
 *      its own cards. The × puts it away (the area alone, nothing docked). Laid wide (Wide pressed) the sub-page is the page as it was, nothing docked,
 *      under the path Policy > area > page. Every docked page is swept at both windows (MoneyBench's measure sweeps the dock while it shows).
 *
 *  10. THE STAGED TRAY IN THE PANEL (TXS1-T, Jerus's shot of 2026-12-13: one change waiting widened the panel). One change staged on
 *      Taxes, Transfers > Schools and a zone's page of the Land office's Zoning (a zone made where the town has none), and on Research at
 *      section 8's end (the 1900 town, whose grant is open), in the panel at the smallest window (1280 x 720; Taxes at the laptop's too):
 *      the tray lists it, stacked (the changes,
 *      the budget, Apply and Discard side by side), nothing of it or of its page column past either side, no word of it cut short, no two
 *      of its parts - words, (i)s, chips, bars, buttons - over each other (PolicyBench.trayFaults), THE BUDGET between the changes and the
 *      buttons and both buttons inside the window (trayOrder). Taxes laid wide: its row where the tray is as wide as the row needs.
 *      Every sector's property rate staged on Who pays: the newest Pieces.TRAY_CHIPS_SHOWN chips and "+N earlier", the budget and the
 *      buttons still in the window (REV-TXS1-T). The chip's tooltip names each folded change after a draw that keeps the chip; pressed,
 *      it opens the fold on them, the tray as above; one taken out by its own × leaves the rest staged and the fold open; pressed again
 *      it shuts. The pile laid wide and given a narrower sheet's width, stacked by the width, the fold shut and open (REV-TXS1-T delta
 *      2) - the form CAUSED from both sides by the width, the row with one change, stacked with the pile.
 *
 * {@code -Dpolicy.only=1,3} runs the named sections alone.
 */
public class PolicyPagesCheck {

    static int fails = 0;
    static int asserted = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        asserted++;
        if (!ok) fails++;
        out.printf("  %-128s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. */
    static final double[][] WINDOWS = {{1920, 1080}, {1536, 864}};

    /** The smallest window the game is laid for: the panel is as wide (Frame's 560) and the window shorter, the wide sheet narrower (REV-TXS1-B: the tray was fitted at 1536 x 864 alone). */
    static final double[] SMALLEST = {1280, 720};

    /** How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). */
    static final int MONTHS = 14, MOST = 60;

    /** How many of a page's faults a failing line prints. */
    static final int SHOWN = 4;

    /** The areas Policy ends with, in order: the hub's tiles and the head's chips. */
    static final List<String> FIVE = List.of("Taxes", "Wages", "Credit", "Transfers", "Research");

    /**
     * The areas whose pages are not yet redrawn for the panel (UX23 puts every area of the five in it): a slice of the batch redraws
     * each and takes its area out of this list (Research was the last: none is left). Section 2 measures one that is in the list in the wide
     * sheet (the path line's Wide), where it fits as it did; the pages redrawn are measured in the panel, which is where they are.
     */
    static final Set<String> NOT_YET_REDRAWN = Set.of();

    /** The areas that have no tile and are reachable only by their old doors until the batches that draw them elsewhere land: Money's (Zoning left for the Land office with UX21). */
    static final List<String> OLD_DOORS = List.of("Money");

    /** Where Zoning's two old names, the ground's and the forest law's, land since UX21, as PolicyBench.landAt() says: the Land office's Zoning tab on its ground (the forest law is on that page there). */
    static final String ZONING_AT = "Zoning/The ground";

    /** TODAY's doors: every (area, page) name Policy had before UX23 (pagesOf on main), a row an area, its name first - the old doors' list, kept as it was. */
    static final List<String[]> TODAYS = List.of(
            new String[] {"Taxes", "Everything", "Profit", "Sales", "Wage", "Property", "Fuel", "Port dues"},
            new String[] {"Wages", "The floor", "The ladder"},
            new String[] {"Money", "The policy rate", "The currency", "Currency reform", "Bank rules"},
            new String[] {"Transfers", "Pensions", "Out of work", "Food", "Health", "Schools", "Subsidies"},
            new String[] {"Zoning", "The ground", "The forest law"},
            new String[] {"Research", "Overview", "Funding", "Found"});

    /** The one name that has moved to another area: Money's Bank rules page, which is Credit's now. */
    static final String[] MOVED_FROM = {"Money", "Bank rules"}, MOVED_TO = {"Credit", "Bank rules"};

    /** Taxes' old names and where each lands, as page and the tax Who pays opens on (null: none): the seven tabs are one page and its sub-pages. */
    static final Map<String, String[]> TAX_HOMES = Map.of(
            "Everything", new String[] {"Taxes", null},
            "Profit", new String[] {"Who pays", "Profit"},
            "Sales", new String[] {"Who pays", "Sales"},
            "Wage", new String[] {"Who pays", "Wage"},
            "Property", new String[] {"Who pays", "Property"},
            "Fuel", new String[] {"Fuel duty", null},
            "Port dues", new String[] {"Port dues", null});

    /** What a shelf's price is multiplied by to price the town out of a basket (HungerCheck's), and the most months the town is then played to be fed again. */
    static final double PRICE_UP = 20;
    static final int MOST_MONTHS_FED = 8;

    /** How many months a sector shut out of borrowing is shut for in the fixture (a default's ban). */
    static final int BAN_MONTHS = 12;

    /** Insured posts closed by the native EI fixture, as in OutsideCheck's job-loss section. */
    static final int EI_POSTS_LOST = 100;

    static Game g;
    static PolicyBench b;

    /** Whether the town on show is the city of millions, and not the young town. */
    static boolean grown = false;

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("PolicyPagesCheck: skipped, JavaFX cannot start here (" + cannot + ")");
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
        out.println(fails == 0 ? "PolicyPagesCheck: all OK (" + asserted + " assertions)" : "PolicyPagesCheck: " + fails + " FAILED (of " + asserted + " assertions)");
        System.exit(fails == 0 ? 0 : 1);
    }

    static boolean runs(int section) {
        String only = System.getProperty("policy.only", "");
        return only.isEmpty() || List.of(only.split(",")).contains(String.valueOf(section));
    }

    static void run() throws Exception {
        if (runs(1)) {
            young();
            doors();
        }
        if (runs(2)) {
            young();
            fits();
        }
        if (runs(3)) {
            young();
            hub();
        }
        if (runs(4)) {
            young();
            taxes();
        }
        if (runs(5)) {
            young();
            wages();
        }
        if (runs(6)) {
            young();
            credit();
        }
        if (runs(7)) {
            young();
            promises();
        }
        if (runs(8)) {
            young();
            research();
        }
        if (runs(9)) {
            young();
            docked();
        }
        if (runs(10)) {
            young();
            trays();
        }
        if (runs(11)) unmeasuredFood();
        if (b != null) {
            b.frame.shut();
            // This static fixture is finished: keeping it here pins its closed UI.
            b = null;
        }
        check("closed policy-page fixture windows release after their callers return", ham.citybuildersim.ui.RendererBench.closedFixtures(out));
    }

    /** The same windowed, scratch-only profile for the played and unplayed cities. */
    static GameFiles windowedFiles() {
        GameFiles files = GameFiles.scratch("policypagescheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        return files;
    }

    /** newGame has no retail reading. The playtest founding has already seen a sale. */
    static void unmeasuredFood() throws Exception {
        if (b != null) b.frame.shut();
        g = new Game(windowedFiles());
        quietly(() -> FollowBench.fx(() -> { g.newGame(Founding.defaults()); return null; }));
        b = new PolicyBench(g);
        check("fixture: food shortages have yet to be measured at founding", !g.getHouseholdBalance().isHungerMeasured());
        b.open("Transfers", "Transfers");
        b.pressChip("By whom");
        b.open("Transfers", "Food");
        List<String> list = b.rowWords(PromisesFlow.HUNGRY), dock = b.dockedWords();
        check("a missing reading says nothing about purchases", list.contains("Not measured") && !list.contains("No purchases yet"), list.toString());
        check("neither food shortage shows a measured zero at founding",
                dock.contains("Unaffordable  —") && dock.contains("Supply shortage  —"), dock.toString());
    }

    /** The playtest's young town, this many months on, in a window of its own. */
    static void found(int months) throws Exception {
        if (b != null) b.frame.shut();
        GameFiles files = windowedFiles();
        quietly(() -> {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            FollowBench.fx(() -> {
                LongPlaytest.probePlay(g, months);
                while (months >= MONTHS && !g.getPriceIndex().hasRate() && g.getMonth() < MOST) LongPlaytest.probePlay(g, g.getMonth() + 1);
                return null;
            });
            b = new PolicyBench(g);
        });
        grown = false;
    }

    /** The young town, founded again where there is none or it has grown. */
    static void young() throws Exception {
        if (b == null || grown) found(MONTHS);
        out.printf("the playtest's young town at month %d, %d people%n", g.getMonth(), (long) g.getCohorts().total());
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

    /** Where Policy stands after a door is worked, or what the door threw. */
    static String land(Work door) throws Exception {
        try {
            door.run();
            return b.at();
        } catch (Exception e) {
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            return "threw " + root;
        }
    }

    static void section(int n, String title) {
        out.println("--- " + n + ". " + title + " ---");
    }

    /* ===== 1. every door ===== */

    static void doors() throws Exception {
        int was = asserted;
        section(1, "every door");
        check("the areas are " + FIVE + ", and Money is the one old door with no tile (Zoning is the Land office's)",
                PolicyBench.areas().equals(FIVE) && PolicyBench.oldDoors().equals(OLD_DOORS), PolicyBench.areas() + " " + PolicyBench.oldDoors());
        b.openHub();
        check("the hub is on show", "hub".equals(b.at()), b.at());
        check("the hub has one tile for each of the five areas, in order, and none for Money or Zoning",
                b.tiles().stream().map(TileView::area).toList().equals(FIVE), b.tiles().stream().map(TileView::area).toList().toString());
        List<String> hubWords = b.words();
        check("...and each is drawn: its title is on the page", hubWords.containsAll(FIVE), hubWords.toString());

        for (String area : FIVE) {
            String first = PolicyBench.pagesOf(area).get(0);
            b.openHub();
            String byTile = land(() -> b.pressTile(area));
            check(area + ": its hub tile opens it on its first page (" + first + ")", (area + "/" + first).equals(byTile), byTile);
            List<String> crumbs = b.frame.crumbs();
            check(area + ": the path line is Policy > " + area + " (> the page where it is not the first of Taxes)", pathOk(crumbs, area, first), crumbs.toString());
            String back = land(() -> b.frame.crumb("Policy"));
            check(area + ": the path line's first crumb is the way back to the hub", "hub".equals(back) && b.frame.crumbs().equals(List.of("Policy")),
                    back + " " + b.frame.crumbs());
            String byOpen = land(() -> b.open(area, null));
            check(area + ": open(" + area + ", null) lands on the same first page", (area + "/" + first).equals(byOpen), byOpen);
            List<String> words = b.words();
            check(area + ": ...and its page is drawn", words.size() > 5, words.size() + " words");
        }

        b.openHub();
        String rate = land(() -> b.press("The dials ›"));
        check("the hub's \"Moved:\" link to the dials opens The dials at the policy rate's row (the Bank tab, not a Policy page)",
                "(showBankMenu)".equals(rate) && MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(MoneyBench.RATE), rate + " " + b.bankAt());
        b.openHub();
        // The office stands on Buy ground before the link (nothing in this JVM has opened it yet), so the link is what moves it to the Zoning tab.
        String officeBefore = b.landAt();
        String zoning = land(() -> b.press("Zoning ›"));
        check("...and its link to zoning opens the Land office's Zoning on its ground (UX21), no Policy page: the office on show, its tab Zoning",
                "Buy land".equals(officeBefore) && "(showLandMenu)".equals(zoning) && ZONING_AT.equals(b.landAt()), officeBefore + " -> " + zoning + " " + b.landAt());
        check("...and the Land office's Zoning draws (its page has words)", b.words().size() > 5, b.words().size() + " words");
        check("...and the office's strip puts it back on Buy land", b.pressChip("Buy land") && "Buy land".equals(b.landAt()), b.landAt());

        int doors = 0, old = 0, zoned = 0;
        for (String[] row : TODAYS) {
            String area = row[0];
            for (int i = 1; i < row.length; i++) {
                String page = row[i];
                String[] home = PolicyBench.homeOf(area, page);
                boolean moved = area.equals(MOVED_FROM[0]) && page.equals(MOVED_FROM[1]);
                String[] tax = "Taxes".equals(area) ? TAX_HOMES.get(page) : null;
                // The ladder's old name lands on the floor: UX20 moved its page to Services > Education > After school, and the floor's line is the door there.
                boolean ladder = "Wages".equals(area) && "The ladder".equals(page);
                // Money's policy rate and its reform are The dials' since UX22: their names open the Bank tab on the central bank's dials, at the row.
                boolean dials = PolicyBench.onTheDials(area, page);
                String dialsRow = PolicyBench.dialsRow(page);
                // Zoning's two names are the Land office's since UX21: they open its Zoning tab (on its ground), not a Policy page.
                boolean ground = PolicyBench.onTheLand(area);
                String expected = dials ? "(showBankMenu)" : ground ? "(showLandMenu)" : moved ? MOVED_TO[0] + "/" + MOVED_TO[1] : tax != null ? "Taxes/" + tax[0] : "Research".equals(area) ? "Research/Research"
                        : ladder ? "Wages/The floor" : area + "/" + page;
                b.openHub();
                String officeThen = b.landAt();
                String landed = land(() -> b.open(area, page));
                List<String> words;
                try {
                    words = b.words();
                } catch (Exception e) {
                    words = List.of();
                }
                doors++;
                if (OLD_DOORS.contains(area) && !moved) old++;
                if (ground) zoned++;
                if (ground) {
                    // The office stood on Buy ground before the door (the last Zoning door's strip press put it back), so the door is what moved it.
                    check(area + " > " + page + ": opens the Land office's Zoning on its ground (" + ZONING_AT + "), no Policy page, and draws",
                            "Buy land".equals(officeThen) && landed.equals(expected) && ZONING_AT.equals(b.landAt()) && !PolicyBench.oldDoorPage(area, page) && words.size() > 5,
                            officeThen + " -> " + landed + " " + b.landAt() + ", " + words.size() + " words");
                    check(area + " > " + page + ": ...and the office's strip puts it back on Buy land", b.pressChip("Buy land") && "Buy land".equals(b.landAt()), b.landAt());
                } else if (dials) {
                    check(area + " > " + page + ": opens The dials at the " + ("Currency reform".equals(page) ? "reform's" : "policy rate's") + " row, in the Bank tab, and draws",
                            landed.equals(expected) && MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(dialsRow) && dialsRow.equals("Currency reform".equals(page) ? MoneyBench.REFORM : MoneyBench.RATE)
                                    && words.size() > 5, landed + " " + b.bankAt() + ", " + words.size() + " words");
                } else {
                    check(area + " > " + page + ": opens on " + expected + " (homeOf says " + home[0] + "/" + home[1] + ") and draws",
                            landed.equals(expected) && expected.equals(home[0] + "/" + home[1]) && words.size() > 5, landed + ", " + words.size() + " words");
                }
                if (tax != null && tax[1] != null) {
                    check(area + " > " + page + ": Who pays opens on " + tax[1], tax[1].equals(b.whoTax()) && tax[1].equals(home.length > 2 ? home[2] : null), b.whoTax());
                }
            }
        }
        check("fixture: every name of today's doors was tried (" + doors + "), Money's three other names (two of them The dials') are the old doors (" + old + ") and Zoning's two are the Land office's (" + zoned + ")",
                doors == 24 && old == 3 && zoned == 2, doors + " doors, " + old + " old, " + zoned + " zoning");
        out.printf("  section 1: %d assertions%n", asserted - was);
    }

    /** The path line of an area: Policy, the area and, past the first page of Taxes, the page. */
    static boolean pathOk(List<String> crumbs, String area, String page) {
        return crumbs.size() >= 2 && crumbs.size() <= 3 && "Policy".equals(crumbs.get(0)) && area.equals(crumbs.get(1)) && (crumbs.size() == 2 || page.equals(crumbs.get(2)));
    }

    /* ===== 2. it fits ===== */

    /** Every Policy page the screen has: the hub (null, null), then each area's pages and each old door's. */
    static List<String[]> pages() {
        List<String[]> out = new ArrayList<>();
        out.add(new String[] {null, null});
        List<String> areas = new ArrayList<>(PolicyBench.areas());
        areas.addAll(PolicyBench.oldDoors());
        for (String area : areas) for (String page : PolicyBench.pagesOf(area)) out.add(new String[] {area, page});
        return out;
    }

    static String name(String[] page) { return page[0] == null ? "the hub" : page[0] + " > " + page[1]; }

    static void fits() throws Exception {
        int was = asserted;
        section(2, "it fits");
        List<String[]> pages = pages();
        List<String> known = new ArrayList<>();
        for (String[] page : pages) known.add(page[0] + "/" + page[1]);
        boolean everyOld = true;
        for (String[] row : TODAYS) {
            for (int i = 1; i < row.length; i++) {
                String[] home = PolicyBench.homeOf(row[0], row[i]);
                everyOld &= PolicyBench.onTheDials(row[0], row[i]) || PolicyBench.onTheLand(row[0]) || known.contains(home[0] + "/" + home[1]);
            }
        }
        check("fixture: " + pages.size() + " pages (the hub and each page of the five areas and the old doors), and every old name lands on one of them, on The dials or on the Land office's Zoning", everyOld);
        passOver("the young town", pages);
        b.openHub();
        check("what the fit is worth: the hub's words held to a letter's width are seen as cut", b.faultsNarrowed().stream().anyMatch(f -> f.startsWith("cut")));
        quietly(() -> b.frame.change(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
        }));
        grown = true;
        month();
        out.printf("the city of millions at month %d: %,d people%n", g.getMonth(), (long) g.getCohorts().total());
        passOver("a city of millions", pages);
        out.printf("  section 2: %d assertions%n", asserted - was);
    }

    /** Every page at both window sizes, each opened by a door from a page scrolled down: its fit, and its scroll at the top. */
    static void passOver(String city, List<String[]> pages) throws Exception {
        int scrolled = 0;
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            out.printf("--- 2. every page at %.0f x %.0f, %s ---%n", w[0], w[1], city);
            for (String[] page : pages) {
                boolean away = scrollAway();
                if (away) scrolled++;
                if (page[0] == null) b.openHub();
                else b.open(page[0], page[1]);
                String at = page[0] == null ? "hub" : page[0] + "/" + page[1];
                boolean held = page[0] != null && NOT_YET_REDRAWN.contains(page[0]) && !"wide".equals(b.frame.mode());
                if (held) b.frame.pathButton("Wide");
                String mode = b.frame.mode();
                List<String> f = b.faults();
                check(city + ", " + name(page) + ": on show (" + mode + "), nothing past its side, cut short or over other words",
                        at.equals(b.at()) && (page[0] == null ? "panel".equals(mode) : "wide".equals(mode) || "panel".equals(mode)) && f.isEmpty(), b.at() + " " + f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
                double[] s = b.pageScroll();
                check(city + ", " + name(page) + ": its scroll is at its top after the door" + (away ? " (the page before was scrolled down)" : ""), s == null || s[0] < 1,
                        s == null ? "" : "at " + s[0] + " of " + s[1] + "; scrollers " + b.scrollers());
                if (held) b.frame.pathButton("Back to the panel");
            }
        }
        check(city + ": fixture: pages were scrolled down before a door (" + scrolled + "), so the top is a door's doing", scrolled > 0);
    }

    /** The page on show scrolled half way down its run, where it has one; whether it stands off its top. */
    static boolean scrollAway() throws Exception {
        double[] s = b.pageScroll();
        if (s == null || s[1] <= 2) return false;
        b.pageScrollTo(s[1] / 2);
        double[] t = b.pageScroll();
        return t != null && t[0] > 1;
    }

    /* ===== 3. the hub ===== */

    /** What a tone sorts by in the hub's list: bad first, then amber, then the rest. */
    static int rank(String tone) {
        return MoneyBench.BAD.equals(tone) ? 0 : MoneyBench.WARN.equals(tone) ? 1 : 2;
    }

    static NeedView find(List<NeedView> needs, String area, String sentenceStarts) {
        for (NeedView n : needs) if (n.area().equals(area) && n.sentence().startsWith(sentenceStarts)) return n;
        return null;
    }

    /** How many of the sectors cannot borrow, as BusinessDebtManager says it. */
    static int shutOut() {
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        int n = 0;
        for (String sector : Sectors.KEYS) if (credit.isBorrowingBlocked(sector)) n++;
        return n;
    }

    static void hub() throws Exception {
        int was = asserted;
        section(3, "the hub");
        b.openHub();
        out.println("  as the town stands:");
        List<NeedView> needs = b.needs();
        for (NeedView n : needs) out.printf("    %s%s %s %s | %s -> %s%n", n.row() ? "ROW " : "line", n.tone(), n.figure(), n.sentence(), n.dial(), n.doorArea() + "/" + n.doorPage());
        order("as the town stands", needs);
        figures("as the town stands");
        tileFigures("as the town stands");
        badges("as the town stands");

        food();
        shutOutOfBorrowing();
        tilesMove();
        decisions();
        out.printf("  section 3: %d assertions%n", asserted - was);
    }

    /** The rows before the quiet line's, bad before amber before the rest: the screen's own sort, and bad rows before amber. */
    static void order(String state, List<NeedView> needs) {
        boolean sorted = true;
        for (int i = 1; i < needs.size(); i++) {
            NeedView a = needs.get(i - 1), c = needs.get(i);
            if (a.row() != c.row()) sorted &= a.row();
            else sorted &= rank(a.tone()) <= rank(c.tone());
        }
        boolean badFirst = true;
        for (int i = 0; i < needs.size(); i++) {
            for (int j = i + 1; j < needs.size(); j++) {
                boolean amberAbove = MoneyBench.WARN.equals(needs.get(i).tone());
                boolean badRowBelow = needs.get(j).row() && MoneyBench.BAD.equals(needs.get(j).tone());
                badFirst &= !(amberAbove && badRowBelow);
            }
        }
        check(state + ": the crises come before the quiet line's, each bad before amber before the rest, and no amber need stands above a bad row (" + needs.size() + " needs)",
                sorted && badFirst, needs.stream().map(n -> (n.row() ? "row " : "line ") + n.tone()).toList().toString());
    }

    /** Every figure the hub's rows say is what the getter says, called here; and the rows that the getters call for are there and no others. */
    static void figures(String state) throws Exception {
        List<NeedView> needs = b.needs();
        EconomyManager em = g.getEconomyManager();
        CityNeeds.Need food = CityNeeds.food(g);
        NeedView f = find(needs, "Transfers", "of residents measured lacked food");
        check(state + ": the food row is there when CityNeeds.food says some go short (level " + food.level() + "), a crisis row from level 2, and not else",
                (f != null) == food.level() > 0 && (f == null || f.row() == food.level() >= 2), f == null ? "no row" : f.row() + " " + f.tone());
        if (f != null) {
            check(state + ": ...its figure is the hunger rate's, " + Pieces.smallShare(g.getHouseholdBalance().getHungerRate()),
                    f.figure().equals(Pieces.smallShare(g.getHouseholdBalance().getHungerRate())), f.figure());
        }
        NeedView p = find(needs, "Transfers", "seniors");
        if (p != null) check(state + ": the pensions row's figure is the seniors, " + Money.people(em.getSeniors()), p.figure().equals(Money.people(em.getSeniors())), p.figure());
        else out.println("  (" + state + ": no pensions row)");
        ResearchView.Overview ov = ResearchView.overview(g);
        NeedView r = find(needs, "Research", "active researchers");
        check(state + ": the research row is there when nobody is at work (" + Money.people(ov.working()) + " are), and not else", (r != null) == ov.working() < .5);
        if (r != null) check(state + ": ...its figure is the researchers at work, " + Money.people(ov.working()), r.figure().equals(Money.people(ov.working())), r.figure());
        List<NeedView> credit = needs.stream().filter(n -> n.area().equals("Credit")).toList();
        int shut = shutOut();
        check(state + ": the sectors that cannot borrow are ONE row with their count (" + shut + ") as its figure when any cannot, and no row else",
                credit.size() == (shut > 0 ? 1 : 0) && (shut == 0 || credit.get(0).figure().equals(String.valueOf(shut))), credit.toString());
        List<String> words = b.words();
        boolean drawn = true;
        for (NeedView n : needs) if (n.row()) drawn &= words.contains(n.sentence()) && words.contains(n.figure());
        check(state + ": every crisis row is drawn, its figure and its sentence on the page", drawn);
    }

    /** Each tile's headline figure is the getter's, called here, and drawn. */
    static void tileFigures(String state) throws Exception {
        List<TileView> tiles = b.tiles();
        String[] want = {
                Money.money(CityNeeds.taxRaised(g)),
                Money.unitPrice(g.getLabourMarket().cashMinimumWage()),
                Money.pct2(g.getBank().bindingMinimum()),
                Money.money(PolicyPreview.promises(g).total()),
                Money.people(ResearchView.overview(g).working())};
        String[] from = {"the tax the city raised", "the minimum wage", "the binding minimum", "pension and EI gaps plus assistance", "the researchers at work"};
        List<String> words = b.words();
        for (int i = 0; i < FIVE.size(); i++) {
            TileView t = tiles.get(i);
            check(state + ": the " + FIVE.get(i) + " tile's figure is " + from[i] + " as its getter says (" + want[i] + "), and drawn",
                    t.area().equals(FIVE.get(i)) && t.figure().equals(want[i]) && words.contains(want[i]), t.figure());
        }
        int pinned = CityNeeds.pinnedBands(g);
        List<String> wages = b.tileWords("Wages");
        String low = Formats.INSTANCE.pct(FloorView.NEVER_UNDER), high = Formats.INSTANCE.pct(FloorView.ALWAYS_OVER);
        check(state + ": the wage tile counts bands with surplus workers near minimum pay and explains all three ranges",
                wages.contains(pinned + (pinned == 1 ? " wage band" : " wage bands") + " near minimum with excess labour")
                        && wages.contains("<" + low + "\nBelow target\nrange") && wages.contains(low + "–" + high + "\nMay bind\nin surplus")
                        && wages.contains(">" + high + "\nMay bind\nin shortage"), wages.toString());
    }

    /** Each tile's badge counts the needs that name its area, in the worst one's colour, and the page draws it. */
    static void badges(String state) throws Exception {
        List<NeedView> needs = b.needs();
        for (TileView t : b.tiles()) {
            List<NeedView> about = needs.stream().filter(n -> n.area().equals(t.area())).toList();
            String worst = about.stream().map(NeedView::tone).min(Comparator.comparingInt(PolicyPagesCheck::rank)).orElse(null);
            long rows = about.stream().filter(NeedView::row).count();
            check(state + ": the " + t.area() + " tile's badge is the number of needs naming it (" + about.size() + ", " + rows + " of them rows), in the worst one's colour",
                    t.badge() == about.size() && t.badge() >= rows && Objects.equals(t.badgeTone(), worst), t.badge() + " " + t.badgeTone() + " against " + about.size() + " " + worst);
            List<String> said = b.tileWords(t.area());
            check(state + ": ...and the tile says it", t.badge() == 0 || said.contains(String.valueOf(t.badge())), said.toString());
        }
    }

    /** FOOD, caused from both sides: the shelf's price multiplied and no food help (hungry), and the price back with all the help (fed). */
    static void food() throws Exception {
        out.println("  food:");
        Retail shop = g.getSectors().retail();
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        double price = shop.getStoreSellPrice();
        NeedView as = find(b.needs(), "Transfers", "of residents measured lacked food");
        out.println("    as the town stands: " + (as == null ? "no food row" : (as.row() ? "a row " : "a line ") + as.figure()));
        change(() -> {
            policy.setFoodAssistance(0);
            shop.setStoreSellPrice(price * PRICE_UP);
        });
        month();
        month();
        CityNeeds.Need level = CityNeeds.food(g);
        check("fixture: food help is " + policy.getFoodAssistance() + " and the town goes hungry (" + Pieces.smallShare(g.getHouseholdBalance().getHungerRate()) + "), FOOD at level 2",
                policy.getFoodAssistance() == 0 && level.level() >= 2, level.level() + " " + level.reading());
        List<NeedView> needs = b.needs();
        NeedView hungry = find(needs, "Transfers", "of residents measured lacked food");
        check("hungry with no food help: a food row, a crisis in red, on the hub", hungry != null && hungry.row() && MoneyBench.BAD.equals(hungry.tone()), String.valueOf(hungry));
        check("...its dial says the food help in force and opens Transfers > Food", hungry != null && hungry.dial().equals("Food assistance 0%")
                && hungry.doorArea().equals("Transfers") && "Food".equals(hungry.doorPage()), String.valueOf(hungry));
        order("hungry", needs);
        boolean bad = needs.stream().anyMatch(n -> MoneyBench.BAD.equals(n.tone())), amber = needs.stream().anyMatch(n -> MoneyBench.WARN.equals(n.tone()));
        check("fixture: a bad row and an amber need are both on the hub, so the order has something to order", bad && amber, needs.size() + " needs");
        figures("hungry");
        tileFigures("hungry");
        badges("hungry");
        String land = land(() -> b.press(hungry == null ? "Food assistance 0%" : hungry.dial()));
        check("...pressing the dial's button lands on Transfers > Food", "Transfers/Food".equals(land), land);
        b.openHub();

        change(() -> {
            shop.setStoreSellPrice(price);
            policy.setFoodAssistance(1);
        });
        int months = 0;
        while (months < MOST_MONTHS_FED && CityNeeds.food(g).level() > 0) {
            month();
            months++;
        }
        check("fixture: the shelf's price is back, food help is " + policy.getFoodAssistance() + " and nobody goes short (" + months + " months on): FOOD at level 0",
                policy.getFoodAssistance() == 1 && CityNeeds.food(g).level() == 0, String.valueOf(CityNeeds.food(g).level()));
        check("fed: the food row is gone from the hub", find(b.needs(), "Transfers", "of residents measured lacked food") == null);
        figures("fed");
        badges("fed");
    }

    /** One sector shut out of borrowing makes the row with figure 1, two make it 2 as ONE row, none no row. */
    static void shutOutOfBorrowing() throws Exception {
        out.println("  the sectors that cannot borrow:");
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        Map<String, Integer> record = new LinkedHashMap<>(credit.getBlockedMonthsAll());
        Map<String, Integer> counts = new LinkedHashMap<>(credit.getRestructureCounts());
        creditRecordShown("the town's actual credit record before the scoped fixture", record);
        order("the town's actual credit record", b.needs());
        figures("the town's actual credit record");
        badges("the town's actual credit record");
        try {
            change(() -> credit.restoreCreditRecord(counts, Map.of()));
            check("fixture: no sector is shut out of borrowing, and the hub has no row for it", shutOut() == 0 && b.needs().stream().noneMatch(n -> n.area().equals("Credit")), String.valueOf(shutOut()));
            for (int shut = 1; shut <= 2; shut++) {
                Map<String, Integer> banned = new LinkedHashMap<>();
                for (int i = 0; i < shut; i++) banned.put(Sectors.KEYS[i], BAN_MONTHS);
                change(() -> credit.restoreCreditRecord(counts, banned));
                List<NeedView> needs = b.needs();
                List<NeedView> rows = needs.stream().filter(n -> n.area().equals("Credit")).toList();
                String state = shut + (shut == 1 ? " sector" : " sectors") + " shut out";
                check(state + ": the hub has ONE row for them, a crisis in red, with figure " + shut + " (the count BusinessDebtManager gives)",
                        shutOut() == shut && rows.size() == 1 && rows.get(0).row() && MoneyBench.BAD.equals(rows.get(0).tone()) && rows.get(0).figure().equals(String.valueOf(shutOut())),
                        shutOut() + " shut; " + rows);
                check(state + ": ...it says \"" + (shut == 1 ? "sector" : "sectors") + " cannot borrow\" and names each in its line",
                        rows.size() == 1 && rows.get(0).sentence().equals(shut == 1 ? "sector cannot borrow" : "sectors cannot borrow")
                                && rows.get(0).line().contains(Sectors.KEYS[shut - 1]), rows.toString());
                order(state, needs);
                figures(state);
                badges(state);
            }
            change(() -> credit.restoreCreditRecord(counts, Map.of()));
            check("none shut out again: the row is gone and the Credit tile's badge with it", shutOut() == 0 && b.needs().stream().noneMatch(n -> n.area().equals("Credit"))
                    && b.tiles().get(2).badge() == 0, String.valueOf(shutOut()));
            badges("none shut out");
        } finally {
            change(() -> credit.restoreCreditRecord(counts, record));
        }
        check("the scoped borrowing fixture restores the town's entire native credit record", counts.equals(credit.getRestructureCounts())
                && record.equals(credit.getBlockedMonthsAll()), credit.getBlockedMonthsAll().toString());
        creditRecordShown("the town's actual credit record restored", record);
        order("the restored credit record", b.needs());
        figures("the restored credit record");
        badges("the restored credit record");
    }

    /** The real town's bans remain visible before and after a controlled zero/one/two-ban fixture. */
    static void creditRecordShown(String state, Map<String, Integer> record) throws Exception {
        List<String> bans = new ArrayList<>();
        for (String sector : Sectors.KEYS) if (record.getOrDefault(sector, 0) > 0) bans.add(sector + " for " + record.get(sector));
        List<NeedView> rows = b.needs().stream().filter(n -> n.area().equals("Credit")).toList();
        int count = bans.size();
        boolean shown = rows.size() == (count == 0 ? 0 : 1);
        if (shown && count > 0) {
            NeedView row = rows.get(0);
            shown = row.row() && MoneyBench.BAD.equals(row.tone()) && row.figure().equals(String.valueOf(count))
                    && row.sentence().equals(count == 1 ? "sector cannot borrow" : "sectors cannot borrow")
                    && bans.stream().allMatch(ban -> row.line().contains(ban + " ") || row.line().endsWith(ban));
        }
        check(state + ": the hub represents every actual ban, with its count, names and native months remaining", shutOut() == count && shown,
                bans + " against " + rows);
    }

    /** The tiles' figures move with the getters: the floor moved by its setter and a promise by its, a month played. */
    static void tilesMove() throws Exception {
        out.println("  the tiles move with the model:");
        LabourMarket labour = g.getLabourMarket();
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        List<TileView> before = b.tiles();
        double floor = labour.cashMinimumWage();
        change(() -> {
            labour.setMinimumWage(labour.getMinimumWage() * 1.5);
            policy.setPensionReplacement(Math.min(1, policy.getPensionReplacement() + .1));
        });
        month();
        check("fixture: the floor moved (" + floor + " to " + labour.cashMinimumWage() + ")", labour.cashMinimumWage() != floor);
        tileFigures("after the floor and the pension moved");
        List<TileView> after = b.tiles();
        check("...and the Wages tile's figure is not the figure it had", !after.get(1).figure().equals(before.get(1).figure()), before.get(1).figure() + " to " + after.get(1).figure());
        badges("after the floor and the pension moved");
    }

    /** The decision kinds the hub's card lists: the kinds Policy's own dials make. */
    static final Set<String> POLICY_KINDS = Set.of(DecisionLog.TAX, DecisionLog.PROMISE, DecisionLog.CENTRAL_BANK, DecisionLog.CURRENCY, DecisionLog.ZONING);

    /** The latest decisions: three made through the tray's Apply, a month apart, and one that is not Policy's after them. */
    static void decisions() throws Exception {
        out.println("  the latest decisions:");
        DecisionLog log = g.getDecisions();
        String[][] made = {{"Profit", "Profit tax"}, {"Sales", "Sales tax"}, {"Wage", "Wage tax"}};
        for (String[] m : made) {
            // Each tax has its own row on YOUR TAXES (TXS1): its + stages its own rate a step.
            b.open("Taxes", null);
            int before = log.size();
            b.pressTaxStep(m[0], 1);
            boolean staged = b.trayWords().stream().anyMatch(w -> w.startsWith(m[1] + " "));
            check("Taxes, YOUR TAXES' " + m[0] + " row: its + staged " + m[1] + " one step, and the tray is on the page", staged && b.words().contains("Apply it"), b.trayWords().toString());
            b.apply(1);
            check("...the tray's Apply made one decision of the tax's kind (" + log.size() + " in the log)", log.size() == before + 1 && DecisionLog.TAX.equals(log.last().kind()),
                    log.last() == null ? "" : log.last().kind() + " " + log.last().label());
            month();
        }
        change(() -> log.record(DecisionLog.BORROWING, "A loan the check took, not a decision of Policy's"));
        month();
        List<DecisionLog.Entry> expected = new ArrayList<>();
        List<DecisionLog.Entry> all = log.entries();
        for (int i = all.size() - 1; i >= 0 && expected.size() < 3; i--) if (POLICY_KINDS.contains(all.get(i).kind())) expected.add(all.get(i));
        check("fixture: the log's newest decision is not Policy's, and the newest three of Policy's kinds are the three the tray made",
                !POLICY_KINDS.contains(log.last().kind()) && expected.size() == 3 && expected.get(0).label().startsWith("Wage tax") && expected.get(1).label().startsWith("Sales tax")
                        && expected.get(2).label().startsWith("Profit tax"), expected.stream().map(DecisionLog.Entry::label).toList().toString());
        b.openHub();
        List<String> on = b.decisionsOnPage();
        boolean same = on.size() == 3;
        for (int i = 0; same && i < 3; i++) {
            String[] parts = on.get(i).split(" ", 2);
            same = Integer.parseInt(parts[0].substring(1).replace(",", "")) == expected.get(i).month() && parts[1].equals(expected.get(i).label());
        }
        check("the hub's three decisions are those, newest first (" + on + ")", same, expected.stream().map(e -> e.month() + " " + e.label()).toList().toString());
        check("...and the one that is not Policy's is not among them", on.stream().noneMatch(s -> s.contains("A loan the check took")), on.toString());
        List<Integer> axis = g.getHistorySave().getMonth();
        int first = axis.get(0), last = axis.get(axis.size() - 1);
        out.printf("  history runs from month %d to %d%n", first, last);
        for (DecisionLog.Entry e : expected) {
            // The chart is first put away from the month (the history's first year), so that the door has a window to move.
            b.historyWindowTo(first, first + HISTORY_AWAY - 1);
            int[] away = b.historyWindow();
            check("fixture: History's chart shows months " + away[0] + " to " + away[1] + ", not month " + e.month(), e.month() > away[1], away[0] + " to " + away[1]);
            b.openHub();
            String at = land(() -> b.press(e.label()));
            boolean showing = b.historyShowing();
            int[] window = b.historyWindow();
            check("pressing \"" + e.label() + "\" (month " + e.month() + ") opens History with that month inside its chart's window (" + window[0] + " to " + window[1] + ")",
                    showing && window[0] <= e.month() && e.month() <= window[1] && window[1] > away[1], at + " " + showing);
        }
    }

    /** How many months of the history's first year the chart is put to show before a decision's door is pressed. */
    static final int HISTORY_AWAY = 12;

    /* ===== 4. Taxes ===== */

    static TaxPolicy policy() { return g.getEconomyManager().getTaxPolicy(); }

    static SalesTaxLedger ledger() { return g.getEconomyManager().getSalesTaxLedger(); }

    /** The four taxes last month, profit, sales, wage, property, as NationalAccounts booked them. */
    static double[] booked() {
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        return new double[] {na.getTaxBusiness() + na.getTaxIndustrial(), na.getTaxSales(), na.getTaxWage(), na.getPropertyTax()};
    }

    /** What a row of YOUR TAXES reads, by its tax, or null when it is not drawn. */
    static String readingOf(List<TaxRowView> rows, String tax) {
        for (TaxRowView r : rows) if (tax.equals(r.tax())) return r.reading();
        return null;
    }

    /** ...and that row itself. */
    static TaxRowView rowOf(List<TaxRowView> rows, String tax) {
        for (TaxRowView r : rows) if (tax.equals(r.tax())) return r;
        return null;
    }

    /**
     * WGB1, section 4 (Jerus, 2026-12-14, desk chat, three pictures: "see the bug where if you modify one then move all three?"): all three
     * at one rate, Sales raised three steps, then + on the three together put all three a step over Profit, Sales cut, and the tray said one
     * line. With the three apart, staged or applied, the together row's - and + move each a step on its own key and keep the gaps, the tray
     * names each, and one of them at the end it steps toward holds the button so no gap is lost.
     */
    static void togetherKeepsGaps(String city, TaxPolicy policy) throws Exception {
        double step = PolicyBench.STEP_INCOME, max = TaxPolicy.MAX_INCOME_TAX, r = policy.getProfitTaxRate();
        check(city + ": fixture: the three rates are one, with room for four steps either side",
                !policy.incomeRatesSplit() && r >= 4 * step && r <= max - 4 * step, Money.pct2(r) + " " + Money.pct2(policy.getSalesTaxRate()) + " " + Money.pct2(policy.getWageTaxRate()));
        b.open("Taxes", null);
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");
        String at = Money.pct2(r), up = Money.pct2(r + step), sales = Money.pct2(r + 4 * step);
        // His pictures: Sales three steps up (15.00% to 15.75%), then + on the three together.
        for (int i = 0; i < 3; i++) b.pressTaxStep("Sales", 1);
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        Map<String, Double> staged = b.stagedValues();
        List<TaxRowView> rows = b.yourTaxes();
        check(city + ": Sales three steps up, then + on the three together: each a step up and the gap kept, Profit and Wage " + up + ", Sales " + sales + " (WGB1: all three " + up + " until then)",
                staged.size() == 3 && near(staged.getOrDefault("base:profit", 0.0), r + step) && near(staged.getOrDefault("base:sales", 0.0), r + 4 * step)
                        && near(staged.getOrDefault("base:wage", 0.0), r + step) && up.equals(readingOf(rows, "Profit")) && sales.equals(readingOf(rows, "Sales"))
                        && up.equals(readingOf(rows, "Wage")), staged + " " + rows);
        List<String> tray = b.trayWords();
        check(city + ": ...and the tray names each that moved, not one line for the three",
                tray.size() == 3 && tray.contains("Profit tax " + at + " → " + up) && tray.contains("Sales tax " + at + " → " + sales)
                        && tray.contains("Wage tax " + at + " → " + up) && tray.stream().noneMatch(t -> t.startsWith("All three")), tray.toString());
        TaxRowView together = rowOf(rows, PolicyBench.TOGETHER);
        check(city + ": ...All three reports separate rates and a step on each",
                together != null && "three rates".equals(together.reading()) && "Each rate moves one step".equals(together.words()), String.valueOf(together));
        b.openTaxRow(PolicyBench.TOGETHER);
        TaxPolicy expected = policy.copy();
        expected.setProfitTaxRate(r + step);
        expected.setSalesTaxRate(r + 4 * step);
        expected.setWageTaxRate(r + step);
        checkTaxPreview(city + " with three staged rates", expected);
        check(city + ": the untouched slider reads three rates and keeps all three proposals",
                b.words().stream().filter("three rates"::equals).count() == 2 && tray.equals(b.trayWords()));
        // A deliberate drag, including back through the current profit rate, is a common rate.
        b.dragDial("One rate for all three", r);
        expected.setIncomeTaxRate(r);
        checkTaxPreview(city + " dragging back to " + at, expected);
        b.openTaxRow(PolicyBench.TOGETHER);
        b.pressTaxStep(PolicyBench.TOGETHER, -1);
        b.pressTaxStep(PolicyBench.TOGETHER, -1);
        staged = b.stagedValues();
        String down = Money.pct2(r - step), two = Money.pct2(r + 2 * step);
        check(city + ": ...its − twice: each two steps down, Profit and Wage " + down + " (past the city's " + at + "), Sales " + two,
                staged.size() == 3 && near(staged.getOrDefault("base:profit", 0.0), r - step) && near(staged.getOrDefault("base:sales", 0.0), r + 2 * step)
                        && near(staged.getOrDefault("base:wage", 0.0), r - step), staged.toString());
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        staged = b.stagedValues();
        check(city + ": ...and + back: Profit and Wage at the city's rate are unstaged, as their own rows' steps would leave them, and Sales three steps over",
                staged.size() == 1 && near(staged.getOrDefault("base:sales", 0.0), r + 3 * step), staged.toString());
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");

        // The ends: Sales applied at the top, the two at their rate; then Profit applied at nought.
        change(() -> policy.setSalesTaxRate(max));
        b.open("Taxes", null);
        together = rowOf(b.yourTaxes(), PolicyBench.TOGETHER);
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        check(city + ": Sales applied at its top, " + Money.pct2(max) + ": the together row's + is off, and pressed it stages nothing, so no gap is lost",
                together != null && !together.upOn() && together.downOn() && b.stagedValues().isEmpty(), together + " " + b.stagedValues());
        b.pressTaxStep(PolicyBench.TOGETHER, -1);
        staged = b.stagedValues();
        check(city + ": ...its − moves each a step down from there, Sales " + Money.pct2(max - step) + " and the two " + down,
                staged.size() == 3 && near(staged.getOrDefault("base:sales", 0.0), max - step) && near(staged.getOrDefault("base:profit", 0.0), r - step)
                        && near(staged.getOrDefault("base:wage", 0.0), r - step), staged.toString());
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");
        change(() -> { policy.setSalesTaxRate(r); policy.setProfitTaxRate(0); });
        b.open("Taxes", null);
        together = rowOf(b.yourTaxes(), PolicyBench.TOGETHER);
        b.pressTaxStep(PolicyBench.TOGETHER, -1);
        check(city + ": Profit applied at nought: the together row's − is off, and pressed it stages nothing",
                together != null && !together.downOn() && together.upOn() && b.stagedValues().isEmpty(), together + " " + b.stagedValues());
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        staged = b.stagedValues();
        check(city + ": ...its + moves each a step up from there, Profit " + Money.pct2(step) + ", Sales and Wage " + up,
                staged.size() == 3 && near(staged.getOrDefault("base:profit", 0.0), step) && near(staged.getOrDefault("base:sales", 0.0), r + step)
                        && near(staged.getOrDefault("base:wage", 0.0), r + step), staged.toString());
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");
        change(() -> policy.setProfitTaxRate(r));
        b.open("Taxes", null);
        check(city + ": the rates are back as they were, nothing staged", !policy.incomeRatesSplit() && near(policy.getProfitTaxRate(), r) && b.stagedValues().isEmpty());
    }

    /** Read the actual figures beside each effect, independently of the chips, tray and reading. */
    static void checkTaxPreview(String what, TaxPolicy expected) throws Exception {
        PolicyPreview.TaxTake take = PolicyPreview.taxTake(g, expected);
        checkEffect(what, "Profit tax, a month", take.profitTotal());
        checkEffect(what, "Sales tax, net", take.salesTotal());
        checkEffect(what, "Wage tax", take.wageTotal());
        List<String> words = b.words();
        check(what + ": the three rates above the estimate agree",
                words.contains("Profit " + Money.pct2(expected.getProfitTaxRate()))
                && words.contains("Sales " + Money.pct2(expected.getSalesTaxRate()))
                && words.contains("Wage " + Money.pct2(expected.getWageTaxRate())));
    }

    static void checkEffect(String what, String label, double amount) throws Exception {
        List<String> line = b.effectFigures(label);
        String want = Money.money(amount);
        int at = line.indexOf("→") + 1;
        check(what + ": " + label + " estimates " + want, at < line.size() && want.equals(line.get(at)), line.toString());
    }

    static boolean near(double a, double c) { return Math.abs(a - c) <= 1e-6 * Math.max(1, Math.max(Math.abs(a), Math.abs(c))); }

    /** The sectors in refund on the sales tax, by the ledger. */
    static List<Sector> inRefund() {
        List<Sector> out = new ArrayList<>();
        for (Sector s : g.getSectors().all()) if (ledger().isInRefund(s.key())) out.add(s);
        out.sort((x, y) -> Double.compare(ledger().getNet(x.key()), ledger().getNet(y.key())));   // the deepest first, as the alarm names them
        return out;
    }

    static void taxes() throws Exception {
        int was = asserted;
        section(4, "Taxes");
        TaxPolicy rates = policy();
        change(() -> rates.setIncomeTaxRate(rates.getProfitTaxRate()));
        b.openHub();
        fitsTaxes("the young town");
        taxesPage("the young town");
        whoPays("the young town");
        grown = false;
        quietly(() -> b.frame.change(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
        }));
        grown = true;
        holdBandAcrossMonth();
        out.printf("the city of millions at month %d: %,d people%n", g.getMonth(), (long) g.getCohorts().total());
        fitsTaxes("a city of millions");
        taxesPage("a city of millions");
        whoPays("a city of millions");
        out.printf("  section 4: %d assertions%n", asserted - was);
    }

    /** The one page and its sub-pages in the panel at both windows: nothing past its side, cut short or over other words. */
    static void fitsTaxes(String city) throws Exception {
        List<String[]> shown = new ArrayList<>();
        for (String page : PolicyBench.pagesOf("Taxes")) shown.add(new String[] {"Taxes", page});
        for (String tax : List.of("Profit", "Sales", "Wage", "Property")) shown.add(new String[] {"Taxes", tax});
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            for (String[] page : shown) {
                b.open(page[0], page[1]);
                String mode = b.frame.mode();
                List<String> f = b.faults();
                check(city + " at " + (int) w[0] + ", Taxes > " + page[1] + ": in the panel, nothing past its side, cut short or over other words",
                        "panel".equals(mode) && f.isEmpty(), mode + " " + f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
            }
            // A payer's estimate under its row and the optional common rate must also fit.
            b.open("Taxes", "Sales");
            List<RowView> rows = b.payerRows();
            if (!rows.isEmpty()) b.press(rows.get(0).name());
            List<String> f = b.faults();
            List<RowView> opened = b.payerRows();
            check(city + " at " + (int) w[0] + ", Taxes > Who pays with a payer's own rate open: nothing cut, and the rate is open", f.isEmpty() && !opened.isEmpty() && opened.get(0).open(),
                    f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())) + " rows " + opened.size() + " at " + b.at() + " words " + b.words());
            // The row stays open in the screen's memory (what a player opened stays open), so it is shut again: the next window's press opens it, as this one did.
            if (!opened.isEmpty() && opened.get(0).open()) b.press(rows.get(0).name());
            // All three opens the common rate under its row.
            b.open("Taxes", null);
            b.openTaxRow(PolicyBench.TOGETHER);
            f = b.faults();
            check(city + " at " + (int) w[0] + ", Taxes with the three together's card open: nothing cut", f.isEmpty() && "panel".equals(b.frame.mode()) && b.lever("income") != null
                    && b.words().contains("One rate for all three"), f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
            b.openTaxRow(PolicyBench.TOGETHER);
        }
    }

    /** The head, the alarm, the take, the rates and the duties. */
    static void taxesPage(String city) throws Exception {
        TaxPolicy policy = policy();
        b.open("Taxes", null);
        check(city + ": Taxes opens on its one page", "Taxes/Taxes".equals(b.at()), b.at());
        List<String> words = b.words();
        double[] booked = booked();
        double take = booked[0] + booked[1] + booked[2] + booked[3];
        check(city + ": the subtotal names the four taxes and the month", words.contains("Four taxes last month") && words.contains(Money.money(take)), Money.money(take));
        PolicyPreview.Budget budget = PolicyPreview.budget(g, policy, g.getEducation().getTuitionSubsidy());
        check(city + ": Monthly budget balance is PolicyPreview's", words.contains("Monthly budget balance") && words.contains(Money.signedTight(budget.before(), false)), Money.signedTight(budget.before(), false));
        check(city + ": Payroll deductions is TaxPolicy.payslipShare(null)", words.contains("Payroll deductions") && words.contains(Money.pct2(policy.payslipShare(null))), Money.pct2(policy.payslipShare(null)));
        boolean none = policy.getContributionRate() <= 0 && policy.getEiPremiumRate() <= 0 && policy.getHealthPremiumRate() <= 0;
        check(city + ": ...and says \"No premiums.\" exactly when the three premium rates are 0 (" + none + ")", words.contains("Wage tax only. No premiums.") == none);
        double ei = policy.getEiPremiumRate();
        change(() -> policy.setEiPremiumRate(.01));
        words = b.words();
        check(city + ": ...with a premium set it names it (EI " + Money.pct2(.01) + ") and no longer says none is set",
                words.stream().anyMatch(w -> w.contains("EI " + Money.pct2(.01))) && !words.contains("Wage tax only. No premiums."));
        change(() -> policy.setEiPremiumRate(ei));
        words = b.words();

        // The refund alarm: the ledger's figure, present exactly when a sector is in refund.
        double refunded = ledger().totalRefunded();
        List<Sector> owed = inRefund();
        boolean alarm = words.stream().anyMatch(w -> w.contains(" refunded to "));
        check(city + ": the Sales refund appears exactly when a sector has a refund", alarm == !owed.isEmpty() && (refunded > 0) == !owed.isEmpty());
        if (!owed.isEmpty()) {
            check(city + ": Sales names the total refunded and how many received it",
                    words.stream().anyMatch(w -> w.startsWith(Money.money(refunded) + " refunded to " + owed.size() + " sector")));
            b.openTaxRow("Sales");
            check(city + ": one press shows who was refunded, with the estimate", b.words().stream().anyMatch(w ->
                    w.startsWith("Refunds · " + owed.get(0).label() + " " + Money.money(ledger().getNet(owed.get(0).key()))))
                    && b.words().contains("Sales tax estimate"));
            b.openTaxRow("Sales");
        }
        check(city + ": the Sales door opens its own breakdown, even without refunds",
                "Taxes/Who pays".equals(land(() -> b.pressBySector("Sales"))) && "Sales".equals(b.whoTax()), b.at());
        double fold = g.getDenomination().money(.0005);
        int paidNothing = 0;
        for (Sector s : g.getSectors().all()) if (Math.abs(g.getSectorBooks().get(s).tax()) < fold) paidNothing++;
        final int nothing = paidNothing;
        b.pressChip("Profit");
        check(city + ": the count of sectors paying no profit tax is inside Profit (" + nothing + ")",
                b.dockedWords().stream().anyMatch(w -> w.startsWith(nothing + " sector") && w.contains("paid no profit tax")) == (nothing > 0));
        b.open("Taxes", null);
        check(city + ": one slider on each tax and only steps for All three", b.sliders().size() == 4, b.sliders().toString());
        List<TaxRowView> taxRows = b.yourTaxes();
        double[] cityRates = {policy.getProfitTaxRate(), policy.getSalesTaxRate(), policy.getWageTaxRate(), policy.getPropertyTaxRate()};
        check(city + ": All three, then Profit, Sales, Wage and Property",
                taxRows.stream().map(TaxRowView::tax).toList().equals(List.of(PolicyBench.TOGETHER, "Profit", "Sales", "Wage", "Property")), taxRows.toString());
        for (int i = 0; i < 4 && taxRows.size() > i + 1; i++) {
            String tax = PolicyBench.TAX_NAMES.get(i);
            TaxRowView row = taxRows.get(i + 1);
            boolean took = booked[i] == 0 ? row.words().equals("nothing last month") : row.words().startsWith(Money.money(booked[i]) + " last month");
            check(city + ": ...its " + tax + " row gives revenue, the city's rate and both steps",
                    took && row.reading().equals(Money.pct2(cityRates[i])) && row.downOn() && row.upOn(),
                    row.toString());
        }
        check(city + ": ...the three together reads their one rate (" + Money.pct2(policy.getIncomeTaxRate()) + ") while the three are equal",
                taxRows.size() == 5 && !policy.incomeRatesSplit() && taxRows.get(0).reading().equals(Money.pct2(policy.getIncomeTaxRate())), taxRows.toString());

        // The together dial, its card opened under its row: the Lever's ends, step and reading; staged, then applied.
        b.openTaxRow(PolicyBench.TOGETHER);
        LeverView lever = b.lever("income");
        check(city + ": All three is one dial with the model's ends (0 to " + Money.pct2(TaxPolicy.MAX_INCOME_TAX) + ") and reading",
                lever != null && lever.min() == 0 && lever.max() == TaxPolicy.MAX_INCOME_TAX && lever.readMin().equals(Money.pct2(0))
                        && lever.readMax().equals(Money.pct2(TaxPolicy.MAX_INCOME_TAX)) && lever.readCurrent().equals(Money.pct2(policy.getIncomeTaxRate())));
        words = b.words();
        check(city + ": ...the reading shows both ends and the step on hover",
                lever != null && b.rangeTips().stream().anyMatch(w -> w.startsWith(lever.readMin() + " – " + lever.readMax() + "  ·  Step ")
                        && w.contains(String.format("%.2f", lever.step() * 100))) && words.contains(lever.readCurrent())
                        && words.stream().noneMatch(w -> w.contains("  ·  Step ") || w.contains("one step is")));
        check(city + ": ...and its three chips (Profit, Sales, Wage at their rates) are on the page",
                words.contains("Profit " + Money.pct2(policy.getProfitTaxRate())) && words.contains("Sales " + Money.pct2(policy.getSalesTaxRate()))
                        && words.contains("Wage " + Money.pct2(policy.getWageTaxRate())));
        if (lever != null && !policy.incomeRatesSplit()) {
            double now = lever.current();
            boolean moved = b.stage(lever.name(), 2);
            LeverView st = b.lever("income");
            double want = Math.min(lever.max(), now + 2 * lever.step());
            check(city + ": staged two of its own steps, it holds " + Money.pct2(want) + " and the policy still has " + Money.pct2(now),
                    moved && st != null && near(st.staged(), want) && near(policy.getIncomeTaxRate(), now), st == null ? "no lever" : st.staged() + "");
            words = b.words();
            check(city + ": ...the dial shows the staged value, and the tray lists it", words.contains(Money.pct2(want))
                    && b.trayWords().stream().anyMatch(w -> w.contains(lever.name()) && w.contains(Money.pct2(want))), b.trayWords().toString());
            b.apply(1);
            check(city + ": ...applied, the policy has it on all three rates, and nothing is staged", near(policy.getProfitTaxRate(), want) && near(policy.getSalesTaxRate(), want)
                    && near(policy.getWageTaxRate(), want) && b.trayWords().isEmpty(), Money.pct2(policy.getProfitTaxRate()) + " " + b.trayWords());
            double back = now;
            change(() -> policy.setIncomeTaxRate(back));
        }

        // A rate each (TXS1: Unlink and Link are gone): each income tax's row stages its own base Lever, and the three together is parted by one.
        b.openTaxRow(PolicyBench.TOGETHER);
        b.open("Taxes", null);
        String[] kinds = {"profit", "sales", "wage"};
        double[] rates = {policy.getProfitTaxRate(), policy.getSalesTaxRate(), policy.getWageTaxRate()};
        boolean three = b.lever("income") != null && !b.words().contains("Unlink, set each ›") && !b.words().contains("Link the three ›");
        for (int i = 0; i < 3; i++) {
            LeverView base = b.lever("base:" + kinds[i]);
            three &= base != null && base.min() == 0 && base.max() == TaxPolicy.MAX_INCOME_TAX && near(base.current(), rates[i])
                    && base.readCurrent().equals(Money.pct2(rates[i]));
        }
        check(city + ": each income tax's row has its base Lever (base:profit, base:sales, base:wage) beside the together one, and no Unlink or Link", three, b.leverKeys().toString());
        b.pressTaxStep("Sales", 1);
        List<String> tray = b.trayWords();
        check(city + ": ...Sales' + stages the sales rate alone, a step (" + Money.pct2(rates[1] + PolicyBench.STEP_INCOME) + "), and the other rows read what they did",
                tray.size() == 1 && tray.get(0).equals("Sales tax " + Money.pct2(rates[1]) + " → " + Money.pct2(rates[1] + PolicyBench.STEP_INCOME))
                        && b.yourTaxes().get(1).reading().equals(Money.pct2(rates[0])) && b.yourTaxes().get(3).reading().equals(Money.pct2(rates[2])), tray.toString());
        b.pressAction("Discard");
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        b.pressTaxStep("Sales", 1);
        tray = b.trayWords();
        double up = rates[0] + PolicyBench.STEP_INCOME;
        check(city + ": ...the three together staged a step, then Sales' +: the together move is parted into the three, Sales a step further",
                tray.size() == 3 && tray.contains("Profit tax " + Money.pct2(rates[0]) + " → " + Money.pct2(up)) && tray.contains("Wage tax " + Money.pct2(rates[2]) + " → " + Money.pct2(up))
                        && tray.contains("Sales tax " + Money.pct2(rates[1]) + " → " + Money.pct2(up + PolicyBench.STEP_INCOME)), tray.toString());
        b.pressAction("Discard");
        double was = policy.getProfitTaxRate();
        change(() -> policy.setProfitTaxRate(Math.min(TaxPolicy.MAX_INCOME_TAX, was + .01)));
        b.open("Taxes", null);
        List<TaxRowView> parted = b.yourTaxes();
        check(city + ": with the three rates parted the together row reads \"three rates\", and Profit's row its own " + Money.pct2(policy.getProfitTaxRate()),
                b.unlinked() && parted.size() == 5 && parted.get(0).reading().equals("three rates") && parted.get(1).reading().equals(Money.pct2(policy.getProfitTaxRate())), parted.toString());
        // ...and its card, opened under it, says so too until its dial is moved (REV-TXS1-B-c: its reading said Profit's rate).
        b.openTaxRow(PolicyBench.TOGETHER);
        long saying = b.words().stream().filter("three rates"::equals).count();
        check(city + ": ...and the together card opened under it reads \"three rates\" too, not Profit's " + Money.pct2(policy.getProfitTaxRate()),
                saying == 2, saying + " " + b.words().stream().filter(w -> w.contains("three") || w.equals(Money.pct2(policy.getProfitTaxRate()))).toList());
        b.openTaxRow(PolicyBench.TOGETHER);
        change(() -> policy.setProfitTaxRate(was));
        togetherKeepsGaps(city, policy);

        // Property apart, on its own dial; Farmland's relief under it.
        LeverView property = b.lever("property");
        check(city + ": property has its own dial, ends 0 to " + Money.pct2(TaxPolicy.MAX_PROPERTY_TAX), property != null && property.min() == 0
                && property.max() == TaxPolicy.MAX_PROPERTY_TAX && property.readCurrent().equals(Money.pct2(policy.getPropertyTaxRate())));
        check(city + ": ...and Farmland's relief is under it", b.lever("farmland") != null);

        // One fold for the other taxes. Each duty still opens its own page.
        for (String duty : List.of("Fuel duty", "Port dues", "Capital gains")) {
            b.open("Taxes", null);
            if (!b.words().contains(duty)) b.press("Fuel duty, port dues, capital gains and farmland");
            check(city + ": the other taxes include the farmland dial and fit", b.sliders().size() == 5 && b.faults().isEmpty());
            String landed = land(() -> b.press(duty));
            check(city + ": " + duty + " opens its page", ("Taxes/" + duty).equals(landed), landed);
            List<String> crumbs = b.frame.crumbs();
            check(city + ": ...under the path Policy > Taxes > " + duty, crumbs.equals(List.of("Policy", "Taxes", duty)), crumbs.toString());
        }
        check(city + ": the capital gains page has its dial and not the rates", b.lever("gainsInclusion") != null && b.lever("income") == null, b.leverKeys().toString());
        b.open("Taxes", "Fuel");
        check(city + ": the fuel duty page has the fuel dial", b.lever("fuelDuty") != null, b.leverKeys().toString());
        b.open("Taxes", "Port dues");
        check(city + ": the port dues page has the port dues dial", b.lever("portDues") != null, b.leverKeys().toString());
        b.open("Taxes", null);
        if (b.words().contains("Fuel duty")) b.press("Fuel duty, port dues, capital gains and farmland");
    }


    /* ===== 5. Wages ===== */

    /** The city grown to millions (section 2's and 4's): the buildings multiplied and a month played. */
    static void grow() throws Exception {
        grown = false;
        quietly(() -> b.frame.change(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
        }));
        grown = true;
        month();
        out.printf("the city of millions at month %d: %,d people%n", g.getMonth(), (long) g.getCohorts().total());
    }

    /** Wages' floor and Credit's page in the panel at both windows, nothing past its side, cut short or over other words. */
    static void fitsPanel(String city, String area, String page) throws Exception {
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            b.open(area, page);
            String mode = b.frame.mode();
            List<String> f = b.faults();
            check(city + " at " + (int) w[0] + ", " + area + " > " + page + ": in the panel, nothing past its side, cut short or over other words",
                    "panel".equals(mode) && f.isEmpty(), mode + " " + f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
        }
    }

    static void wages() throws Exception {
        int was = asserted;
        section(5, "Wages");
        fitsPanel("the young town", "Wages", "The floor");
        wagesPage("the young town");
        namesApart();
        grow();
        fitsPanel("a city of millions", "Wages", "The floor");
        wagesPage("a city of millions");
        oldDoors();
        narrowZones();
        datedWages("a city of millions");
        out.printf("  section 5: %d assertions%n", asserted - was);
    }

    /** Each zone whose name is cut, drawn past its zone or hidden with no tooltip of it (REV-WGB1): empty when every name is whole or tipped. */
    static List<String> zoneNameFaults(List<PolicyBench.ZoneView> zones) {
        List<String> f = new ArrayList<>();
        for (PolicyBench.ZoneView z : zones)
            if (z.shown() ? z.tip() != null || z.nameWidth() > z.right() - z.left() - 3 + .5 : !z.name().equals(z.tip()))
                f.add(z.name() + (z.shown() ? " drawn, " : " hidden, ") + Math.round(z.nameWidth()) + " px in " + Math.round(z.right() - z.left()) + ", tip " + z.tip());
        return f;
    }

    /**
     * A zone too narrow for its name (REV-WGB1): with the going rate the line's highest mark, the zone past it is a ninth of the line, under 60 px at
     * 560, and "binds when hands are short" does not fit. Its name goes to the zone's tooltip; a zone with room draws its name and has none.
     */
    static void narrowZones() throws Exception {
        double going = FloorView.of(g, g.getLabourMarket().getMinimumWage()).goingRate();
        String[] names = {PolicyBench.wageZone(g, 0), PolicyBench.wageZone(g, (FloorView.NEVER_UNDER + FloorView.ALWAYS_OVER) / 2 * going),
                PolicyBench.wageZone(g, 2 * FloorView.ALWAYS_OVER * going)};
        double top = FloorView.ALWAYS_OVER / .893;
        List<PolicyBench.ZoneView> z = PolicyBench.layZones(0, top, new double[] {0, FloorView.NEVER_UNDER, FloorView.ALWAYS_OVER}, names, 560);
        List<String> cut = zoneNameFaults(z);
        check("a line 560 px wide whose last zone is " + Money.pct2(1 - .893) + " of it: \"" + names[2] + "\" has no room, goes to the zone's tooltip and is not drawn cut;"
                        + " the first zone draws its name and has no tooltip",
                z.size() == 3 && cut.isEmpty() && !z.get(2).shown() && names[2].equals(z.get(2).tip()) && z.get(2).right() - z.get(2).left() < 60
                        && z.get(0).shown() && z.get(0).tip() == null && !names[0].equals(names[2]), z.toString());
        // The highest mark can reach five times base pay. Include the wage line's 12% margin above that mark.
        double high = LabourMarket.MAX_SETTABLE_MULTIPLE * 1.12;
        List<PolicyBench.ZoneView> stretched = PolicyBench.layZones(0, high, new double[] {0, FloorView.NEVER_UNDER, FloorView.ALWAYS_OVER}, names, 480);
        check("at the highest wage mark the first zone still shows its whole name on a 480 px line",
                stretched.size() == 3 && stretched.get(0).shown() && stretched.get(0).tip() == null && zoneNameFaults(stretched).isEmpty(), stretched.toString());
    }

    /**
     * Wages drawn where the floor as set and the floor the month strikes read apart (REV-WGB1): the floor tied to the average wage and applied at it,
     * so the month strikes it at most MAX_TIE_SHARE of the average. Each figure names its date as FloorFigures writes it, the knob is next month's
     * floor, and the dated words fit the panel at both windows. The next section starts on a young town of its own.
     */
    static void datedWages(String city) throws Exception {
        LabourMarket market = g.getLabourMarket();
        double average = g.getPopulationManager().getAverageWage();
        change(() -> {
            g.setFloorTie(LabourMarket.FloorTie.AVERAGE_WAGE, LabourMarket.DEFAULT_TIE_SHARE);
            g.setMinimumWage(market.floorForCash(average));
        });
        double floor = market.getMinimumWage();
        FloorView view = FloorView.of(g, floor);
        PolicyBench.FloorFigures f = PolicyBench.floorFigures(g, floor);
        check(city + ", the floor tied to the average wage and set at it (" + Money.unitPrice(view.floor()) + "): next month's (" + Money.unitPrice(view.heldNow())
                        + ") reads apart, so the page dates its figures: " + f.floor() + ", " + f.knob(),
                PolicyBench.datesDiffer(g, view.floor(), view.heldNow()) && view.heldNow() < .8 * view.floor() && f.floor().endsWith(" set") && f.knob().endsWith(" from next month"),
                f.toString());
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            b.open("Wages", "The floor");
            String mode = b.frame.mode();
            List<String> words = b.words(), faults = b.faults(), missing = new ArrayList<>();
            check(city + " at " + (int) w[0] + ", dated: in the panel, nothing past its side, cut short or over other words",
                    "panel".equals(mode) && faults.isEmpty(), mode + " " + faults.size() + ": " + faults.subList(0, Math.min(SHOWN, faults.size())));
            for (String s : new String[] {f.floor(), f.floorCaption(), f.going(), f.goingCaption(), f.paidCaption(), f.averageHead(), f.dialHead(), f.knob()})
                if (!words.contains(s)) missing.add(s);
            check(city + " at " + (int) w[0] + ", dated: every floor figure is on the page as FloorFigures writes it, each naming its date", missing.isEmpty(), missing + " in " + words);
            PolicyBench.LineView line = lineOf(b.lines(), "floor");
            List<String> cut = line == null ? List.of("no line") : zoneNameFaults(line.zones());
            check(city + " at " + (int) w[0] + ", dated: the knob is next month's floor (" + Money.unitPrice(view.heldNow()) + ") on the line's scale, and every zone's name is whole or tipped",
                    line != null && near(line.knob(), view.heldNow()) && Math.abs(line.knobX() - line.expectX(view.heldNow())) <= 1.01 && cut.isEmpty(),
                    line == null ? "no line" : line.knob() + " at " + line.knobX() + " " + cut);
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
    }

    /**
     * The ladder left Wages for Services > Education > After school (UX20), Money's Bank rules are Credit's, Money's policy rate and reform are
     * The dials' (UX22), and Money's currency page is an old door still. (The four reds this check carried on Money > The policy rate - its words
     * over words at the two windows in both cities - were that page's: it is no page of Policy's, so it is not in pages() to be measured here, and
     * the same measure on The dials is MoneyPagesCheck's.)
     */
    static void oldDoors() throws Exception {
        check("the old-door pages (drawn wide, Frame.policyPanel asks PolicyScreen.oldDoorPage) are Money > The currency alone (Zoning left for the Land office with UX21: no old door of Policy's draws it, by either of its names); Wages > The floor, the ladder's old name (UX20 moved it to Education), Credit, Taxes and Money > Bank rules are not",
                !PolicyBench.oldDoorPage("Wages", "The ladder") && PolicyBench.oldDoorPage("Money", "The currency")
                        && !PolicyBench.oldDoorPage("Zoning", "The ground") && !PolicyBench.oldDoorPage("Zoning", "The forest law") && !PolicyBench.oldDoorPage("Zoning", null)
                        && !PolicyBench.oldDoorPage("Wages", "The floor") && !PolicyBench.oldDoorPage("Credit", "Bank rules") && !PolicyBench.oldDoorPage("Taxes", null)
                        && !PolicyBench.oldDoorPage("Money", "Bank rules"));
        b.open("Promises", "Promises");
        check("the old Promises landing page opens Transfers", "Transfers/Transfers".equals(b.at()), b.at());
        b.open("Promises", "Food");
        check("an old Promises link keeps its destination", "Transfers/Food".equals(b.at()), b.at());
        b.open("Wages", "The ladder");
        check("open(Wages, The ladder) lands on the floor, whose line sends the ladder to Education's After school (UX20)", "Wages/The floor".equals(b.at())
                && b.words().stream().anyMatch(w -> w.contains("After school")), b.at());
        b.open("Money", "Bank rules");
        check("open(Money, Bank rules) lands on Credit's page", "Credit/Bank rules".equals(b.at()), b.at());
        check("the names set on The dials are Money's policy rate, its reform and Money with no page; its currency page and Bank rules are Policy's",
                PolicyBench.onTheDials("Money", "The policy rate") && PolicyBench.onTheDials("Money", "Currency reform") && PolicyBench.onTheDials("Money", null)
                        && !PolicyBench.onTheDials("Money", "The currency") && !PolicyBench.onTheDials("Money", "Bank rules") && !PolicyBench.onTheDials("Zoning", null)
                        && !PolicyBench.onTheDials("Taxes", null));
        for (String[] door : new String[][] {{"The policy rate", MoneyBench.RATE}, {"Currency reform", MoneyBench.REFORM}, {null, MoneyBench.RATE}}) {
            b.openHub();
            String landed = land(() -> b.open("Money", door[0]));
            check("open(Money, " + door[0] + ") lands on Bank > Central bank > The dials at " + door[1] + ": the Bank tab on show, its central page The dials, the row's card in the window",
                    "(showBankMenu)".equals(landed) && MoneyBench.DIALS.equals(b.bankAt()) && b.dialInView(door[1]), landed + " " + b.bankAt());
        }
        b.openHub();
        String currency = land(() -> b.open("Money", "The currency"));
        check("open(Money, The currency) lands on Policy's Money > The currency", "Money/The currency".equals(currency), currency);
        // Zoning is the Land office's since UX21: open(Zoning, page) opens the office's Zoning tab at the page the name says - a zone's ("zone:<sector>"), or the
        // ground, which has the forest law on it there (so the forest law's name and a sector the city does not have land on the ground). Each door starts from the
        // office on Buy ground (the strip's press at the end of the last one), so it is the door that moves it.
        for (String[] door : new String[][] {{"zone:" + Sectors.AGRICULTURE, "Zoning/zone:" + Sectors.AGRICULTURE}, {"The forest law", ZONING_AT},
                {"zone:No such sector", ZONING_AT}, {null, ZONING_AT}}) {
            b.openHub();
            String before = b.landAt();
            String landed = land(() -> b.open("Zoning", door[0]));
            check("open(Zoning, " + door[0] + ") lands on the Land office's " + door[1] + ", from Buy land: the office on show, no Policy page, and it draws",
                    "Buy land".equals(before) && "(showLandMenu)".equals(landed) && door[1].equals(b.landAt()) && b.words().size() > 5, before + " -> " + landed + " " + b.landAt());
            check("...and the office's strip puts it back on Buy land", b.pressChip("Buy land") && "Buy land".equals(b.landAt()), b.landAt());
        }
    }

    /** One slider of the page with these ends and this step, its reading and value. */
    static PolicyBench.SliderView sliderOf(List<PolicyBench.SliderView> all, double min, double max, double step, double value) {
        for (PolicyBench.SliderView s : all) if (near(s.min(), min) && near(s.max(), max) && near(s.step(), step) && near(s.value(), value)) return s;
        return null;
    }

    static PolicyBench.LineView lineOf(List<PolicyBench.LineView> lines, String id) {
        for (PolicyBench.LineView l : lines) if (id.equals(l.id())) return l;
        return null;
    }

    /** A mark of a line read against its getter: its value, and its tick where the line's scale puts it (to a pixel). */
    static boolean markIs(PolicyBench.LineView line, String starts, double value) {
        for (PolicyBench.MarkView m : line.marks()) {
            if (m.name().startsWith(starts)) return near(m.at(), value) && Math.abs(m.x() - line.expectX(value)) <= 1.01;
        }
        return false;
    }

    /** Two names' boxes meet: they share some area (a row's foot touching the next row's head does not). */
    static boolean meet(PolicyBench.MarkView a, PolicyBench.MarkView b) {
        return Math.min(a.left() + a.width(), b.left() + b.width()) - Math.max(a.left(), b.left()) > 1e-6
                && Math.min(a.top() + a.height(), b.top() + b.height()) - Math.max(a.top(), b.top()) > 1e-6;
    }

    /**
     * What is wrong with a line's names as laid out (WGB1), empty when nothing: two drawn names whose boxes meet, two in one row nearer than the line's
     * gap, more rows than the line holds, a name not drawn that its tick's tooltip does not carry, or a drawn one with a tooltip too.
     */
    static List<String> nameFaults(List<PolicyBench.MarkView> marks) {
        List<String> faults = new ArrayList<>();
        List<Double> tops = new ArrayList<>();
        for (int i = 0; i < marks.size(); i++) {
            PolicyBench.MarkView a = marks.get(i);
            if (!a.shown()) {
                if (a.tip() == null || !a.tip().startsWith(a.name())) faults.add(a.name() + " is neither drawn nor in its tick's tooltip");
                continue;
            }
            if (a.tip() != null) faults.add(a.name() + " is drawn and in a tooltip too");
            if (tops.stream().noneMatch(t -> Math.abs(t - a.top()) < .5)) tops.add(a.top());
            for (int j = i + 1; j < marks.size(); j++) {
                PolicyBench.MarkView b = marks.get(j);
                if (!b.shown()) continue;
                double apart = Math.max(b.left() - (a.left() + a.width()), a.left() - (b.left() + b.width()));
                if (meet(a, b)) faults.add(a.name() + " meets " + b.name());
                else if (Math.abs(a.top() - b.top()) < .5 && apart < PolicyBench.lineNameGap() - 1e-6) faults.add(a.name() + " is " + apart + " px from " + b.name());
            }
        }
        if (tops.size() > PolicyBench.lineRows()) faults.add(tops.size() + " rows of names");
        return faults;
    }

    /** Every order of 0..n-1. */
    static List<int[]> orders(int n) {
        List<int[]> out = new ArrayList<>();
        permute(java.util.stream.IntStream.range(0, n).toArray(), 0, out);
        return out;
    }

    static void permute(int[] a, int k, List<int[]> out) {
        if (k == a.length) {
            out.add(a.clone());
            return;
        }
        for (int i = k; i < a.length; i++) {
            int t = a[k]; a[k] = a[i]; a[i] = t;
            permute(a, k + 1, out);
            t = a[k]; a[k] = a[i]; a[i] = t;
        }
    }

    /** The wage line's five names at these values, given in this order, laid on its own line at this width, the knob at the first given (REV-WGB1: as the page's lines carry one). */
    static List<PolicyBench.MarkView> laid(String[] words, double[] at, int[] order, double max, double width) throws Exception {
        double[] v = valuesIn(at, order);
        return PolicyBench.layLine(0, max, v, namesIn(words, at, order), width, v[0]);
    }

    /** The values in this order, and the names the wage line gives them. */
    static double[] valuesIn(double[] at, int[] order) {
        double[] v = new double[order.length];
        for (int i = 0; i < order.length; i++) v[i] = at[order[i]];
        return v;
    }

    static String[] namesIn(String[] words, double[] at, int[] order) {
        String[] n = new String[order.length];
        for (int i = 0; i < order.length; i++) n[i] = words[order[i]] + Money.unitPrice(at[order[i]]);
        return n;
    }

    /**
     * THE LINE'S NAMES APART (WGB1, Jerus's screenshot 2026-12-14: "unskilled $20" and "going rate $22" on top of each other). The line gave a name the
     * first row whose last name it cleared, in the order the marks came, and its last row with no test. Laid on a line of their own, at the panel's two
     * widths and in every order they can be given: the five wages of his picture (month 38: one adult's cost $22, binds from the floor's share of a $22
     * going rate, unskilled $20, the going rate, the average $41) are all drawn and none meets another; a young city's five within a few dollars, each
     * meeting every other, keep the line's rows and send the last given, the least worth, to its tick's tooltip; five far apart share one row; and
     * Credit's two, the bank and its target at one value, take a row each in either order.
     */
    static void namesApart() throws Exception {
        String[] words = {"Expenses ", "Market min. ", "Unskilled ", "Base pay ", "Average "};
        // The screenshot's dollars in model thousands, so the labels use the same precision as the wage line.
        double going = .022, max = .041 * 1.12;
        double[] picture = {.022, FloorView.NEVER_UNDER * going, .020, going, .041};
        double[] young = {.0215, .019, .020, .021, .023}, spread = {.005, .014, .023, .032, .041};
        List<int[]> every = orders(5);
        boolean meetEach = true;
        for (int i = 0; i < 5; i++) for (int j = i + 1; j < 5; j++) {
            List<PolicyBench.MarkView> two = laid(words, young, new int[] {i, j}, max, 590);
            meetEach &= two.get(0).shown() && two.get(1).shown() && Math.abs(two.get(0).top() - two.get(1).top()) >= 1;
        }
        check("fixture: the young city's five, laid two at a time at 590 px, each pair needs two rows: every name meets every other", meetEach);
        for (double width : new double[] {480, 590}) {
            int pictureBad = 0, youngBad = 0, spreadBad = 0;
            String pictureSaid = "", youngSaid = "", spreadSaid = "";
            for (int[] order : every) {
                List<PolicyBench.MarkView> m = laid(words, picture, order, max, width);
                List<String> f = nameFaults(m);
                if (!f.isEmpty() || m.stream().anyMatch(x -> !x.shown())) { pictureBad++; pictureSaid = java.util.Arrays.toString(order) + " " + f; }
                m = laid(words, young, order, max, width);
                f = nameFaults(m);
                long shown = m.stream().filter(PolicyBench.MarkView::shown).count();
                if (!f.isEmpty() || shown != PolicyBench.lineRows() || m.get(4).shown()) { youngBad++; youngSaid = java.util.Arrays.toString(order) + " " + shown + " drawn " + f; }
                List<PolicyBench.MarkView> far = laid(words, spread, order, max, width);
                f = nameFaults(far);
                if (!f.isEmpty() || far.stream().anyMatch(x -> !x.shown() || Math.abs(x.top() - far.get(0).top()) >= .5)) { spreadBad++; spreadSaid = java.util.Arrays.toString(order) + " " + f; }
            }
            check("at " + (int) width + " px, his picture's five wages in every order of the " + every.size() + ": every name drawn, none meeting another, each row's " + PolicyBench.lineNameGap() + " px apart",
                    pictureBad == 0, pictureBad + " orders, e.g. " + pictureSaid);
            check("...a young city's five within a few dollars in every order: " + PolicyBench.lineRows() + " rows drawn, none meeting, and the last given in its tick's tooltip",
                    youngBad == 0, youngBad + " orders, e.g. " + youngSaid);
            check("...five far apart in every order: all in one row", spreadBad == 0, spreadBad + " orders, e.g. " + spreadSaid);
            // REV-WGB1: the knob is drawn over the ticks, 18 px over a 2 px tick; on the young city's line, the knob at the value whose name went to the
            // tooltip, the mouse at that tick's middle must reach the tooltip, not the knob.
            int unreached = 0;
            String unreachedSaid = "";
            for (int[] order : every) {
                double[] v = valuesIn(young, order);
                String[] n = namesIn(words, young, order);
                PolicyBench.HoverView h = PolicyBench.hoverTick(0, max, v, n, width, v[4], 4);
                if (!(Math.abs(h.knobX() - h.tickX()) <= 1) || !n[4].equals(h.tip())) {
                    unreached++;
                    unreachedSaid = java.util.Arrays.toString(order) + " knob " + h.knobX() + " tick " + h.tickX() + " reached " + h.tip();
                }
            }
            check("...with the knob on the tick whose name is in its tooltip, in every order: the mouse over the tick reaches that name, the knob taking no mouse",
                    unreached == 0, unreached + " orders, e.g. " + unreachedSaid);
        }
        BankRules.Dial cap = BankRules.Dial.CAPITAL_MINIMUM;
        double at = (cap.min + cap.max) / 2;
        boolean credit = true;
        String said = "";
        for (boolean bankFirst : new boolean[] {true, false}) {
            String[] n = bankFirst ? new String[] {"the bank " + Money.pct2(at), "its target " + Money.pct2(at)} : new String[] {"its target " + Money.pct2(at), "the bank " + Money.pct2(at)};
            List<PolicyBench.MarkView> m = PolicyBench.layLine(cap.min, cap.max, new double[] {at, at}, n, 300, at);
            List<String> f = nameFaults(m);
            credit &= f.isEmpty() && m.get(0).shown() && m.get(1).shown() && Math.abs(m.get(0).top() - m.get(1).top()) >= 1;
            if (!f.isEmpty()) said = f.toString();
        }
        check("Credit's track: the bank and its target at one value, in either order, each drawn in a row of its own", credit, said);
    }

    static void wagesPage(String city) throws Exception {
        LabourMarket market = g.getLabourMarket();
        double floor = market.getMinimumWage();
        b.open("Wages", "The floor");
        check(city + ": Wages opens on its one page, The floor", "Wages/The floor".equals(b.at()), b.at());
        FloorView view = FloorView.of(g, floor);
        List<String> words = b.words();

        // (1) Who the floor reaches first: FloorView's figures.
        String paidTitle = FloorView.PAID_LIMIT.toUpperCase(java.util.Locale.ROOT);
        check(city + ": MINIMUM WAGE, OF BASE PAY and " + paidTitle + " (REV-WGB1: one limit, the market's, in the tile, its caption and the sentence) are FloorView's",
                words.contains("MINIMUM WAGE") && words.contains(Money.unitPrice(view.floor()))
                && words.contains("OF BASE PAY") && words.contains(Formats.INSTANCE.pct(view.floorOverGoing())) && words.contains(paidTitle) && words.contains(Money.people(view.paidTotal()))
                && words.contains(PolicyBench.floorFigures(g, floor).paidCaption()),
                Money.unitPrice(view.floor()) + " " + Formats.INSTANCE.pct(view.floorOverGoing()) + " " + PolicyBench.floorFigures(g, floor).paidCaption());
        check(city + ": those " + FloorView.NEAR_LIMIT + " are FloorView.nearTotal() (" + Money.people(view.nearTotal()) + ") and nearShare() (" + Formats.INSTANCE.pct(view.nearShare())
                        + "), and the sentence under them names the first count by the same limit",
                words.contains(Money.people(view.nearTotal())) && words.contains(FloorView.NEAR_LIMIT)
                        && words.contains("This group · " + Formats.INSTANCE.pct(view.nearShare()) + " of filled jobs\n" + Money.people(view.paidTotal()) + " " + FloorView.PAID_LIMIT),
                words.toString());

        // (2) The line: each mark where its getter puts it on the line's scale, the knob at the floor, the zones the model's thresholds.
        List<PolicyBench.LineView> lines = b.lines();
        PolicyBench.LineView line = lineOf(lines, "floor");
        check(city + ": Wages draws one line, the floor's", line != null && lines.size() == 1, lines.size() + "");
        if (line != null) {
            double binds = FloorView.NEVER_UNDER * view.goingRate(), always = FloorView.ALWAYS_OVER * view.goingRate();
            check(city + ": the line's marks are one adult's cost (" + Money.unitPrice(view.costSum()) + "), where the floor starts to bind (" + Money.pct2(FloorView.NEVER_UNDER) + " of the going rate), the unskilled wage, the going rate and the average, each at its getter's value on the line's scale",
                    markIs(line, "Expenses", view.costSum()) && markIs(line, "Market min.", binds) && markIs(line, "Unskilled", view.unskilledWage())
                            && markIs(line, "Base pay", view.goingRate()) && markIs(line, "Average", view.averageWage()) && line.marks().size() == 5,
                    line.marks().toString() + " scale " + line.min() + " to " + line.max() + " at " + line.width());
            List<String> apart = nameFaults(line.marks());
            check(city + ": the line's names are apart (WGB1): none meets another, a row's names " + PolicyBench.lineNameGap() + " px apart, at most " + PolicyBench.lineRows()
                    + " rows, a name with no room in its tick's tooltip", apart.isEmpty(), apart + " " + line.marks());
            boolean inside = line.min() == 0;
            for (PolicyBench.MarkView m : line.marks()) inside &= m.at() <= line.max();
            check(city + ": ...the scale starts at nothing and holds every mark", inside && line.max() > view.averageWage(), line.min() + " " + line.max());
            // REV-WGB1: the knob is the floor the month will strike from the floor in force (FloorView.heldNow()), under a tie to prices the floor in force.
            check(city + ": the knob is at the floor the month strikes (" + Money.unitPrice(view.heldNow()) + ", the floor in force " + Money.unitPrice(view.floor()) + ") on that scale",
                    near(line.knob(), view.heldNow()) && Math.abs(line.knobX() - line.expectX(view.heldNow())) <= 1.01,
                    line.knob() + " at " + line.knobX() + " expected " + line.expectX(view.heldNow()));
            List<PolicyBench.ZoneView> z = line.zones();
            check(city + ": the three zones are the model's: never under " + Money.pct2(FloorView.NEVER_UNDER) + " of the going rate, a glut to " + Money.pct2(FloorView.ALWAYS_OVER) + ", always over it, each ending where the next begins",
                    z.size() == 3 && near(z.get(0).to(), binds) && near(z.get(1).from(), binds) && near(z.get(1).to(), always) && near(z.get(2).from(), always)
                            && Math.abs(z.get(0).right() - line.expectX(binds)) <= 1.01 && Math.abs(z.get(1).right() - line.expectX(always)) <= 1.01 && Math.abs(z.get(0).right() - z.get(1).left()) <= 1.01,
                    z.toString());
            List<String> cut = zoneNameFaults(z);
            check(city + ": ...each zone's name drawn whole inside it, or given to the zone's tooltip where it has no room (REV-WGB1)", cut.isEmpty(), cut + " " + z);
        }

        // The floor's dial: one control, the Lever's ends, step and reading; staged it shows the staged value and the model keeps the floor until Apply.
        double min = market.getMinSettable(), max = market.getMaxSettable(), step = (max - min) / 200;
        List<PolicyBench.SliderView> sliders = b.sliders();
        PolicyBench.SliderView dial = sliderOf(sliders, min, max, step, floor);
        check(city + ": the floor is ONE slider (" + sliders.size() + " on the page), its ends the model's settable range, its step a two-hundredth of it, its reading today's money",
                dial != null && sliders.size() == 1 && dial.reading().equals(Money.unitPrice(market.cashAt(floor))), sliders.toString() + " " + Money.unitPrice(market.cashAt(floor)));
        double to = Math.min(max, floor + 12 * step);
        b.stageFloor(to);
        FloorView staged = FloorView.of(g, to);
        sliders = b.sliders();
        dial = sliderOf(sliders, min, max, step, to);
        check(city + ": staged, the dial holds " + Money.unitPrice(staged.staged()) + " and the model still has " + Money.unitPrice(market.cashMinimumWage()), dial != null && dial.reading().equals(Money.unitPrice(staged.staged()))
                && near(market.getMinimumWage(), floor) && b.staged("floor"), sliders.toString());
        line = lineOf(b.lines(), "floor");
        check(city + ": ...and the knob moves with it to the floor the staged dial holds (FloorView.held(), REV-WGB1) on the same scale",
                line != null && near(line.knob(), staged.held()) && Math.abs(line.knobX() - line.expectX(staged.held())) <= 1.01,
                line == null ? "no line" : line.knob() + " at " + line.knobX());
        check(city + ": ...the page offers \"Set minimum wage to " + Money.unitPrice(staged.staged()) + "\"", b.words().contains("Set minimum wage to " + Money.unitPrice(staged.staged())), b.words().toString());
        b.pressAction("Set minimum wage to " + Money.unitPrice(staged.staged()));
        check(city + ": ...applied, the model has the floor and nothing is staged", near(market.getMinimumWage(), to) && !b.staged("floor"), market.getMinimumWage() + " " + b.staged("floor"));
        // A floor past the line's end is held at its end, and the line's marks do not move.
        FloorView top = FloorView.of(g, max);
        double before = lineOf(b.lines(), "floor").max();
        b.stageFloor(max);
        line = lineOf(b.lines(), "floor");
        check(city + ": a floor staged at the dial's top (" + Money.moneyFull(top.staged()) + ") is held at the line's end, and the line's scale and marks stay where they were",
                line != null && line.knob() > line.max() && Math.abs(line.knobX() - line.expectX(line.max())) <= 1.01 && near(line.max(), before),
                line == null ? "no line" : line.knob() + " " + line.max() + " at " + line.knobX());
        b.unstageFloor();
        change(() -> market.setMinimumWage(floor));

        // (3) What it pays for, (4) the nations, (5) the tie.
        FloorView pay = FloorView.of(g, market.getMinimumWage());
        words = b.words();
        check(city + ": FULL-TIME MINIMUM WAGE is FloorView's (take-home " + Money.moneyFull(pay.takeHome()) + ", against " + Money.moneyFull(pay.costSum()) + "), covering " + Formats.INSTANCE.pct(pay.cover()),
                words.contains("FULL-TIME MINIMUM WAGE") && words.contains("Monthly take-home pay " + Money.moneyFull(pay.takeHome())
                        + " · Deductions " + Money.share1(pay.payslipShare()) + " · Living alone " + Money.moneyFull(pay.costSum()))
                        && words.contains("Coverage " + Formats.INSTANCE.pct(pay.cover()))
                        && words.contains(pay.costSum() > 0 ? "Below 100%, take-home pay falls short of living costs."
                                : "No living costs recorded. Coverage defaults to 0%."),
                words.toString());
        check(city + ": MINIMUM / AVERAGE WAGE, the nations, is under it, at " + Formats.INSTANCE.pct(pay.floorOverAverage()), words.contains("MINIMUM / AVERAGE WAGE · " + Formats.INSTANCE.pct(pay.floorOverAverage())));
        check(city + ": the tie is three choices, one in force", words.contains("WAGE INDEXATION") && words.stream().filter("in force"::equals).count() == 1, words.toString());
        String went = land(() -> b.press("After school ›"));
        check(city + ": the ladder is a line with a door to its page, Services > Education > After school (UX20)", words.contains("After school ›")
                && "(showServicesStatsMenu)".equals(went) && "Education/After school".equals(b.servicesAt()), went + " " + b.servicesAt());
        b.open("Wages", "The floor");
    }

    /* ===== 6. Credit ===== */

    static void credit() throws Exception {
        int was = asserted;
        section(6, "Credit");
        fitsPanel("the young town", "Credit", "Bank rules");
        creditPage("the young town");
        grow();
        fitsPanel("a city of millions", "Credit", "Bank rules");
        creditPage("a city of millions");
        bindingCaused();
        out.printf("  section 6: %d assertions%n", asserted - was);
    }

    /** The dial's Ladder on the page: its ends, step and reading the dial's, standing where the model has the rule. */
    static void dialOnPage(String city, String name, double min, double max, double step, double value, String reading) throws Exception {
        PolicyBench.SliderView s = sliderOf(b.sliders(), min, max, step, value);
        check(city + ": " + name + " is one slider with the dial's ends, step and reading (" + reading + ")", s != null && s.reading().equals(reading), s == null ? "none at " + value : s.reading());
    }

    static void creditPage(String city) throws Exception {
        Bank bank = g.getBank();
        BankRules rules = bank.rules();
        b.open("Credit", "Bank rules");
        check(city + ": Credit opens on its page, Bank rules", "Credit/Bank rules".equals(b.at()), b.at());
        List<String> words = b.words();
        check(city + ": no old heading is drawn (the old Bank rules page is gone, and the holdings' rules are on the central bank's dials)",
                words.stream().noneMatch(w -> w.startsWith("BANKING RULES") || w.startsWith("THE HOLDINGS' RULES") || w.startsWith("LENDING TO HOUSEHOLDS")), words.toString());

        // Where the bank stands, and the rule that binds it: Bank's getters.
        boolean lev = bank.leverageBinds();
        check(city + ": where the bank stands is Bank's: its book " + Money.money(bank.exposure()) + ", its equity " + Money.money(bank.equity()) + ", capital against the " + Money.pct2(bank.capitalMinimum()) + " minimum",
                words.contains("TOTAL EXPOSURE") && words.contains(Money.money(bank.exposure())) && words.contains("Equity " + Money.money(bank.equity()))
                        && words.contains("Minimum " + Money.pct2(bank.capitalMinimum())), words.toString());
        check(city + ": the rule that binds is named with Bank.bindingRatio() (" + Money.pct2(bank.bindingRatio()) + "), " + (lev ? "leverage" : "capital"),
                words.contains(lev ? "Leverage constraint" : "Capital constraint") && words.contains(Money.pct2(bank.bindingRatio())) || bank.bindingRatio() > 1e6, words.toString());

        // Each rule: one slider with the BankRules dial's ends, step and reading.
        for (BankRules.Dial d : BankRules.Dial.values()) dialOnPage(city, d.label, d.min, d.max, d.step, rules.get(d), BankRules.reading(d, rules.get(d)));
        CreditRules credit = bank.credit();
        for (CreditRules.Dial d : CreditRules.Dial.values()) dialOnPage(city, d.label, d.min, d.max, d.step, credit.get(d), CreditRules.reading(d, credit.get(d)));
        check(city + ": every dial is exactly one control: " + (BankRules.Dial.values().length + CreditRules.Dial.values().length) + " sliders, no more",
                b.sliders().size() == BankRules.Dial.values().length + CreditRules.Dial.values().length, b.sliders().size() + "");

        // The tracks: the bank today green, its own target grey, each at its getter's value on the dial's own scale; only the binding rule amber.
        List<PolicyBench.LineView> lines = b.lines();
        String[][] tracks = {{"CAPITAL_MINIMUM", "capital"}, {"LEVERAGE_MINIMUM", "leverage"}};
        for (String[] t : tracks) {
            BankRules.Dial d = BankRules.Dial.valueOf(t[0]);
            PolicyBench.LineView line = lineOf(lines, t[0]);
            double now = t[1].equals("capital") ? bank.capitalRatio() : bank.leverageRatio();
            double target = t[1].equals("capital") ? bank.capitalTarget() : bank.leverageTarget();
            boolean ok = line != null && near(line.min(), d.min) && near(line.max(), d.max);
            if (ok) {
                // A figure past the dial's end is held at it: the line says so with a "›".
                for (PolicyBench.MarkView m : line.marks()) {
                    boolean bankTick = m.name().startsWith("the bank");
                    double want = bankTick ? now : target;
                    ok &= near(m.at(), want) && Math.abs(m.x() - line.expectX(want)) <= 1.01 && m.colour().equals(bankTick ? ham.citybuildersim.ui.Palette.GOOD : ham.citybuildersim.ui.Palette.TEXT_MUTED);
                }
                ok &= line.marks().size() == (now < 1e6 ? 2 : 1);
            }
            check(city + ": " + d.label + "'s track has the bank today (" + Money.pct2(now) + ", green) and its own target (" + Money.pct2(target) + ", grey) at their getters' values on the dial's scale",
                    ok, line == null ? "no track" : line.marks().toString());
            List<String> apart = line == null ? List.of("no track") : nameFaults(line.marks());
            check(city + ": ...and its names are apart (WGB1)", apart.isEmpty(), apart.toString());
        }
        String binding = lev ? "LEVERAGE_MINIMUM" : "CAPITAL_MINIMUM";
        List<String> amber = new ArrayList<>();
        for (PolicyBench.LineView l : lines) if (l.amber()) amber.add(l.id());
        check(city + ": exactly the binding rule's track is amber: " + binding + " (Bank.bindingMinimum() " + Money.pct2(bank.bindingMinimum()) + " is its law's value)",
                amber.equals(List.of(binding)) && near(bank.bindingMinimum(), rules.get(BankRules.Dial.valueOf(binding))) && words.stream().filter("binds"::equals).count() == 1, amber + " " + words.stream().filter("binds"::equals).count());
    }

    /** CAUSED from both sides: move the laws on the scratch city and the amber follows Bank's own answer; a minimum far under the bank does nothing. */
    static void bindingCaused() throws Exception {
        Bank bank = g.getBank();
        BankRules rules = bank.rules();
        if (!(bank.exposure() > 0 && bank.getWeightedBook() > 0)) {
            check("fixture: the city of millions has a bank with a book (a rule binds only against one)", false, bank.exposure() + " " + bank.getWeightedBook());
            return;
        }
        double capital = rules.get(BankRules.Dial.CAPITAL_MINIMUM), leverage = rules.get(BankRules.Dial.LEVERAGE_MINIMUM);
        // The leverage law as low as it goes and the capital law as high: capital binds, and only its track is amber.
        change(() -> { rules.set(BankRules.Dial.LEVERAGE_MINIMUM, BankRules.Dial.LEVERAGE_MINIMUM.min); rules.set(BankRules.Dial.CAPITAL_MINIMUM, BankRules.Dial.CAPITAL_MINIMUM.max); });
        b.open("Credit", "Bank rules");
        List<String> amber = new ArrayList<>();
        for (PolicyBench.LineView l : b.lines()) if (l.amber()) amber.add(l.id());
        check("the leverage floor at its lowest and the capital minimum at its highest: capital binds (" + !bank.leverageBinds() + ") and only its track is amber", !bank.leverageBinds() && amber.equals(List.of("CAPITAL_MINIMUM"))
                && near(bank.bindingMinimum(), BankRules.Dial.CAPITAL_MINIMUM.max), amber + " " + bank.bindingMinimum());
        // ...and the other way: leverage at its highest, capital at its lowest: the amber moves to leverage.
        change(() -> { rules.set(BankRules.Dial.LEVERAGE_MINIMUM, BankRules.Dial.LEVERAGE_MINIMUM.max); rules.set(BankRules.Dial.CAPITAL_MINIMUM, BankRules.Dial.CAPITAL_MINIMUM.min); });
        b.open("Credit", "Bank rules");
        amber = new ArrayList<>();
        for (PolicyBench.LineView l : b.lines()) if (l.amber()) amber.add(l.id());
        check("the other way, the leverage floor at its highest and the capital minimum at its lowest: leverage binds (" + bank.leverageBinds() + ") and the amber moves to its track", bank.leverageBinds() && amber.equals(List.of("LEVERAGE_MINIMUM"))
                && near(bank.bindingMinimum(), BankRules.Dial.LEVERAGE_MINIMUM.max), amber + " " + bank.bindingMinimum());
        change(() -> { rules.set(BankRules.Dial.LEVERAGE_MINIMUM, leverage); rules.set(BankRules.Dial.CAPITAL_MINIMUM, capital); });
    }
    /** Who pays on each tax. */
    static void whoPays(String city) throws Exception {
        TaxPolicy policy = policy();
        SalesTaxLedger vat = ledger();
        b.open("Taxes", "Sales");
        check(city + ": Taxes > Sales opens Who pays on Sales", "Taxes/Who pays".equals(b.at()) && "Sales".equals(b.whoTax()), b.at() + " " + b.whoTax());
        List<String> words = b.words();
        double paidIn = vat.totalPaidIn(), refunded = vat.totalRefunded(), net = vat.getTotalRemitted();
        check(city + ": PAID - REFUNDED = NET, from the ledger (" + Money.money(paidIn) + " - " + Money.money(refunded) + " = " + Money.money(net) + ")", near(paidIn - refunded, net)
                && words.contains("PAID") && words.contains("REFUNDED") && words.contains("NET") && words.contains(Money.money(paidIn)) && words.contains(Money.money(net))
                && (refunded > 0 ? words.contains(Money.money(refunded)) : words.contains("none")));
        List<Sector> owed = inRefund();
        if (!owed.isEmpty()) {
            check(city + ": refunds start folded", b.payerRows().stream().noneMatch(RowView::refund));
            b.press("Refunds (" + owed.size() + ")");
        }
        List<RowView> rows = b.payerRows();
        List<String> refundRows = new ArrayList<>(), wantRefund = new ArrayList<>();
        for (RowView r : rows) if (r.refund()) refundRows.add(r.name());
        for (Sector s : owed) wantRefund.add(s.label());
        refundRows.sort(null);
        wantRefund.sort(null);
        check(city + ": the refund rows are exactly the sectors isInRefund names (" + wantRefund.size() + ")", refundRows.equals(wantRefund), refundRows + " vs " + wantRefund);
        checkRefundAmounts(city, rows, owed);
        check(city + ": the refund fold explains the credit and the tax due", owed.isEmpty()
                ? words.stream().noneMatch(w -> w.startsWith("Refunds (")) : b.words().contains("Sales tax credits exceed tax due."));
        boolean figures = true, dials = true, sorted = true;
        double last = Double.MAX_VALUE;
        String bad = "";
        for (RowView r : rows) {
            Sector s = null;
            for (Sector c : g.getSectors().all()) if (c.label().equals(r.name())) s = c;
            if (s == null) continue;
            double rowNet = vat.getNet(s.key());
            boolean ok = r.figure().equals(Money.money(rowNet));
            figures &= ok;
            dials &= r.dial() && r.tick() && Money.pct2(policy.effectiveSalesRate(s)).equals(r.rate());
            if (!r.refund()) {
                sorted &= rowNet <= last + 1e-9;
                last = rowNet;
            }
            if (!ok) bad = r.name() + " " + r.figure() + " vs " + Money.money(rowNet);
        }
        check(city + ": every sector shows its net payment, rate, dial and city tick, sorted by payment (" + rows.size() + " rows)",
                !rows.isEmpty() && figures && dials && sorted, bad + " " + rows);
        if (!owed.isEmpty()) b.press("Refunds (" + owed.size() + ")");
        if (!rows.isEmpty()) {
            String first = rows.get(0).name();
            b.press(first);
            List<RowView> opened = b.payerRows();
            check(city + ": pressing a row opens its estimate under it", !opened.isEmpty() && opened.get(0).open() && b.leverKeys().stream().anyMatch(k -> k.startsWith("sales:")),
                    opened.size() + " rows; " + b.at() + "; " + b.words());
            b.press(first);
            List<RowView> shut = b.payerRows();
            check(city + ": ...and pressing it again shuts it", !shut.isEmpty() && !shut.get(0).open());
        }
        if (!grown) {
            ownRate(city);
            stagedAcross(city);
        }
        // The switch: each tax by the same list, the books reconciling with nothing refunded off a tax that has no refund.
        double[] booked = booked();
        String[] taxes = {"Profit", "Sales", "Wage", "Property"};
        for (int i = 0; i < 4; i++) {
            String tax = taxes[i];
            b.open("Taxes", tax);
            words = b.words();
            boolean chip = words.contains(tax) && words.contains("Everyone");
            boolean refundNone = "Sales".equals(tax) || words.contains("none");
            check(city + ": Who pays on " + tax + ": the text tab, Everyone, PAID " + Money.money(booked[i]) + " and refunds",
                    chip && "Taxes/Who pays".equals(b.at()) && tax.equals(b.whoTax()) && refundNone && (words.contains(Money.money(booked[i])) || "Sales".equals(tax) && words.contains(Money.money(vat.totalPaidIn()))),
                    b.at() + " " + b.whoTax());
            String unpaid = words.stream().filter(w -> w.endsWith(" paid nothing") || w.endsWith(" with no estimated tax")).findFirst().orElse(null);
            if (unpaid != null) b.press(unpaid);
            if ("Sales".equals(tax) && !owed.isEmpty()) b.press("Refunds (" + owed.size() + ")");
            rows = b.payerRows();
            int expected = "Wage".equals(tax) ? WageBand.values().length : g.getSectors().all().size();
            check(city + ": ...every sector or band, even at zero, has a dial and city tick. The bank has no separate rate.",
                    rows.size() == expected + ("Profit".equals(tax) ? 1 : 0)
                    && rows.stream().filter(RowView::dial).count() == expected
                    && rows.stream().allMatch(r -> "The bank".equals(r.name()) ? !r.dial() : r.dial() && r.tick()), rows.toString());
            check(city + ": ...the tick marks the base rate, with adjustments for each sector or band",
                    words.contains("Tick · Base rate") && words.contains("Wage".equals(tax) ? "PAY BAND ADJUSTMENTS" : "SECTOR ADJUSTMENTS"));
            if (unpaid != null) b.press(unpaid);
            if ("Sales".equals(tax) && !owed.isEmpty()) b.press("Refunds (" + owed.size() + ")");
        }
        boolean pressed = b.pressChip("Sales");
        check(city + ": the switch changes the tax on the page", pressed && "Sales".equals(b.whoTax()) && "Taxes/Who pays".equals(b.at()), pressed + " " + b.at() + " " + b.whoTax());
        refundCaused(city);
    }

    /**
     * The way to each tax and its own rate (TXS1), in the panel: each row’s "By sector ›" opens Who pays on that tax and is
     * marked while it is open; Who pays has the tax's city rate on top; a sector's own dial reads the rate it gives, at its ends and staged, in
     * the tray's chip and the row's, with where it stands against the city's rate and the way back to it - and what Apply stores is the move
     * off the city's rate, as before (display only). The young town alone: the page is drawn the same way in the city of millions, whose fit
     * fitsTaxes sweeps.
     */
    static void ownRate(String city) throws Exception {
        TaxPolicy policy = policy();
        b.open("Taxes", null);
        b.openTaxRow("Profit");
        check(city + ": Profit's name shows the live estimate without opening a second page",
                "Taxes/Taxes".equals(b.at()) && b.words().contains("Profit tax estimate") && b.words().contains("Profit tax, a month"));
        b.openTaxRow("Profit");
        b.pressBySector("Profit");
        List<TaxRowView> rows = b.yourTaxes();
        check(city + ": Profit’s By sector opens Who pays on Profit, and its row alone is marked open",
                "Taxes/Who pays".equals(b.at()) && "Profit".equals(b.whoTax()) && rows.stream().filter(TaxRowView::open).map(TaxRowView::tax).toList().equals(List.of("Profit")),
                b.at() + " " + b.whoTax() + " " + rows);
        b.pressBySector("Wage");
        rows = b.yourTaxes();
        check(city + ": ...Wage's \"By pay band ›\" opens it on Wage, and Wage's row is the one marked",
                "Taxes/Who pays".equals(b.at()) && "Wage".equals(b.whoTax()) && rows.stream().filter(TaxRowView::open).map(TaxRowView::tax).toList().equals(List.of("Wage")),
                b.at() + " " + b.whoTax() + " " + rows);
        b.open("Taxes", "Profit");
        List<String> words = b.words();
        LeverView base = b.lever("base:profit");
        int title = words.indexOf("Everyone"), books = words.indexOf("PAID");
        check(city + ": ...Who pays has the tax's city rate on top, its base Lever reading " + Money.pct2(policy.getProfitTaxRate()) + ", above the books",
                title >= 0 && books > title && base != null && base.readCurrent().equals(Money.pct2(policy.getProfitTaxRate())), title + " " + books);
        // The three together staged reads on the city's rate as on its row: one tax, one number, wherever it is read.
        double together = Math.max(0, policy.getProfitTaxRate() - 2 * PolicyBench.STEP_INCOME);
        b.stageAt("income", together);
        List<PolicyBench.SliderView> rates = b.sliders().stream().filter(d -> d.min() == 0 && Math.abs(d.max() - TaxPolicy.MAX_INCOME_TAX) < 1e-12).toList();
        check(city + ": ...the three together staged at " + Money.pct2(together) + ", the city's profit rate on Who pays stands and reads there, as Profit's row does",
                !rates.isEmpty() && rates.stream().allMatch(d -> Math.abs(d.value() - together) < 1e-9 && d.reading().equals(Money.pct2(together))), rates.toString());
        b.pressAction("Discard");

        // A sector's own rate: the top payer on Profit that is a sector.
        Sector s = null;
        for (RowView r : b.payerRows()) {
            for (Sector c : g.getSectors().all()) if (s == null && c.label().equals(r.name())) s = c;
        }
        check(city + ": fixture: a sector pays profit tax, so Who pays on Profit has a sector's row to open", s != null);
        if (s == null) return;
        final Sector sector = s;
        String key = "profit:" + s.key();
        double offset = policy.getProfitOffset(s.key()), city0 = policy.getProfitTaxRate();
        check(city + ": fixture: " + s.label() + " is at the city's rate (no move of its own)", Math.abs(offset) < 1e-12, String.valueOf(offset));
        b.press(s.label());
        LeverView own = b.lever(key);
        TaxPolicy low = policy.copy(), high = policy.copy();
        low.setProfitOffset(s.key(), -TaxPolicy.MAX_OFFSET);
        high.setProfitOffset(s.key(), TaxPolicy.MAX_OFFSET);
        words = b.words();
        double lowest = Math.max(-TaxPolicy.MAX_OFFSET, -city0), highest = Math.min(TaxPolicy.MAX_OFFSET, TaxPolicy.MAX_INCOME_TAX - city0);
        check(city + ": " + s.label() + "'s own dial reads the rate it gives: " + Money.pct2(policy.effectiveProfitRate(s.key())) + " now, its ends "
                        + Money.pct2(low.effectiveProfitRate(s.key())) + " and " + Money.pct2(high.effectiveProfitRate(s.key())) + ", and it keeps the move, its ends where the rate is 0% and the cap"
                        + " within ±" + Money.pct2(TaxPolicy.MAX_OFFSET) + " (" + String.format("%.2f points under to %.2f over", -lowest * 100, highest * 100) + ")",
                own != null && own.readCurrent().equals(Money.pct2(policy.effectiveProfitRate(s.key()))) && own.readMin().equals(Money.pct2(low.effectiveProfitRate(s.key())))
                        && own.readMax().equals(Money.pct2(high.effectiveProfitRate(s.key()))) && near(own.min(), lowest) && near(own.max(), highest),
                String.valueOf(own));
        String name = s.label().toUpperCase(), card = name + (name.endsWith("S") ? "'" : "'S") + " OWN RATE";
        check(city + ": ...its card is \"" + card + "\", \"At the city's " + Money.pct2(city0) + ".\", and no way back to it",
                words.contains(card) && words.contains("At the city's " + Money.pct2(city0) + ".")
                        && b.payerRows().stream().noneMatch(RowView::reset), words.toString());
        b.stage(own.name(), -2);
        TaxPolicy staged = policy.copy();
        staged.setProfitOffset(s.key(), -2 * own.step());
        String now = Money.pct2(policy.effectiveProfitRate(s.key())), then = Money.pct2(staged.effectiveProfitRate(s.key()));
        String points = String.format("%.2f points under the city's %s", 2 * own.step() * 100, Money.pct2(city0));
        words = b.words();
        RowView row = b.payerRows().stream().filter(r -> r.name().equals(sector.label())).findFirst().orElse(null);
        check(city + ": ...two steps down staged, the tray's chip says the rate (\"" + own.name() + " " + now + " → " + then + "\"), and so does the row's",
                b.trayWords().equals(List.of(own.name() + " " + now + " → " + then)) && row != null && now.equals(row.previous()) && then.equals(row.rate()), b.trayWords() + " " + row);
        check(city + ": ...the estimate says the difference and the row offers Reset", words.contains(points) && row != null && row.reset(), words.toString());
        b.resetPayer(key);
        check(city + ": ...Reset pressed: nothing staged, the move put back", b.trayWords().isEmpty() && b.lever(key) != null && Double.isNaN(b.lever(key).staged()),
                b.trayWords().toString());
        b.stage(own.name(), -2);
        b.apply(1);
        row = b.payerRows().stream().filter(r -> r.name().equals(sector.label())).findFirst().orElse(null);
        check(city + ": ...staged again and applied, the policy keeps the move off the city's rate (" + (-2 * own.step()) + ", not the rate), and the row's line says it",
                near(policy.getProfitOffset(s.key()), -2 * own.step()) && near(policy.getProfitTaxRate(), city0) && row != null
                        && row.base().endsWith(String.format("%.2f points under", 2 * own.step() * 100)), row == null ? "no row" : row.base());
        change(() -> policy.setProfitOffset(sector.key(), 0));
        b.press(s.label());
    }

    /**
     * What is staged on a tax's two places is one list (REV-TXS1-B, five a player would meet): the tray names and Apply sets every move
     * whether its row is drawn or not - the panel laid wide, Who pays switched to another tax; a row's door to Who pays and the dock's ×
     * keep what is staged; the three together read the three's staged rates and step from them; a sector's own dial stops where its
     * rate is 0%, and a move held there by a lower city rate says its points in the tray; each row's share is of THE TAKE above it.
     */
    static void stagedAcross(String city) throws Exception {
        TaxPolicy policy = policy();
        double profit0 = policy.getProfitTaxRate(), sales0 = policy.getSalesTaxRate(), wage0 = policy.getWageTaxRate(), step = PolicyBench.STEP_INCOME;
        Runnable putBack = () -> {
            policy.setProfitTaxRate(profit0);
            policy.setSalesTaxRate(sales0);
            policy.setWageTaxRate(wage0);
        };
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");
        // The three at one rate, as the review's town had them; put back at the end.
        change(() -> policy.setIncomeTaxRate(profit0));
        b.open("Taxes", null);
        Sector s = null;
        b.open("Taxes", "Profit");
        for (RowView r : b.payerRows()) for (Sector c : g.getSectors().all()) if (s == null && c.label().equals(r.name())) s = c;
        check(city + ": fixture: a sector pays profit tax and stands at the city's rate " + Money.pct2(profit0) + ", so it has an own rate to move",
                s != null && Math.abs(policy.getProfitOffset(s.key())) < 1e-12);
        if (s == null) return;
        final Sector sector = s;
        String key = "profit:" + s.key(), card = s.label();

        // 1. Together + on Taxes and the sector's − twice on Who pays docked beside it; then the panel laid wide and the switch on Sales.
        b.open("Taxes", null);
        b.pressBySector("Profit");
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        // Direct steps on the row, without opening its details.
        b.pressDialStep(card, -1);
        b.pressDialStep(card, -1);
        LeverView ownLever = b.lever(key);
        String ownName = ownLever == null ? s.label() : ownLever.name();
        String own = ownName + " " + Money.pct2(profit0) + " → " + Money.pct2(profit0 + step - 2 * step);
        String together = "All three " + Money.pct2(profit0) + " → " + Money.pct2(profit0 + step);
        List<String> tray = b.trayWords();
        check(city + ": the three together a step up on Taxes and " + s.label() + " two steps down on Who pays docked: the tray lists both, \"" + own + "\"",
                "panel".equals(b.frame.mode()) && tray.equals(List.of(together, own)), b.frame.mode() + " " + tray);
        b.frame.pathButton("Wide");
        tray = b.trayWords();
        check(city + ": ...laid wide (Taxes' rows not drawn), the tray still lists both", "wide".equals(b.frame.mode()) && tray.equals(List.of(together, own)), b.frame.mode() + " " + tray);
        b.pressChip("Sales");
        tray = b.trayWords();
        check(city + ": ...and Who pays switched to Sales (Profit's payers not drawn), still both", "Sales".equals(b.whoTax()) && tray.equals(List.of(together, own)), b.whoTax() + " " + tray);
        // Back on Profit, still wide, Apply pressed as the tray offers it ("Apply it" for one listed, "Apply all 2" for both).
        b.pressChip("Profit");
        int listed = b.trayWords().size();
        if (listed > 0) b.apply(listed);
        check(city + ": ...Apply, laid wide, sets both: " + s.label() + " pays the " + Money.pct2(profit0 + step - 2 * step) + " its chip promised, the city's profit rate " + Money.pct2(profit0 + step),
                listed == 2 && near(policy.effectiveProfitRate(s.key()), profit0 - step) && near(policy.getProfitTaxRate(), profit0 + step) && b.stagedValues().isEmpty(),
                Money.pct2(policy.effectiveProfitRate(s.key())) + " " + Money.pct2(policy.getProfitTaxRate()));
        b.frame.pathButton("Back to the panel");
        if (!b.stagedValues().isEmpty()) b.openHub();
        change(() -> {
            policy.setIncomeTaxRate(profit0);
            policy.setProfitOffset(sector.key(), 0);
        });

        // 2. A row's door to Who pays, and the dock's ×, keep what is staged.
        b.open("Taxes", null);
        b.pressTaxStep("Profit", 1);
        String up = "Profit tax " + Money.pct2(profit0) + " → " + Money.pct2(profit0 + step);
        b.pressBySector("Profit");
        TaxRowView row = b.yourTaxes().stream().filter(r -> "Profit".equals(r.tax())).findFirst().orElse(null);
        check(city + ": Profit a step up, then its \"By sector ›\": Who pays opens beside it and the move stays, in the tray and on the row",
                "Taxes/Who pays".equals(b.at()) && b.trayWords().equals(List.of(up)) && row != null && row.reading().equals(Money.pct2(profit0 + step)),
                b.at() + " " + b.trayWords() + " " + row);
        b.closeDock();
        check(city + ": ...and Who pays put away, it stays", "Taxes/Taxes".equals(b.at()) && b.trayWords().equals(List.of(up)), b.at() + " " + b.trayWords());
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");

        // 2b. Taxes left for the Land office's Zoning, the forest law staged there, and its farmland line's door back to Taxes › Property:
        // a move from another screen is not a tax's, so it does not come along (REV-TXS1-B delta 2: Policy still remembered Taxes, so the
        // law's move went into the tax tray, and Apply changed the law).
        b.open("Taxes", null);
        b.open("Zoning", "The ground");
        boolean law = b.stage("Forest protected", 1) || b.stage("Forest protected", -1);
        boolean lawStaged = b.staged("forest:protected");
        b.press("Policy › Taxes › Property ›");
        check(city + ": Taxes, then the Land office's Zoning with the forest law staged, then its door to Taxes › Property: Policy opens with nothing staged, the law's move left behind",
                law && lawStaged && b.at().startsWith("Taxes/") && b.stagedValues().isEmpty() && b.trayWords().isEmpty(),
                law + " " + lawStaged + " " + b.at() + " " + b.stagedValues() + " " + b.trayWords());
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");

        // 3. Together + twice, then Sales + and −: the three read one staged rate, the together row too, and its + steps from it.
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        b.pressTaxStep("Sales", 1);
        b.pressTaxStep("Sales", -1);
        List<TaxRowView> rows = b.yourTaxes();
        String two = Money.pct2(profit0 + 2 * step), three = Money.pct2(profit0 + 3 * step);
        check(city + ": the three together up twice, then Sales up and down: Profit, Sales and Wage read " + two + ", and so does the together row",
                rows.stream().filter(r -> !"Property".equals(r.tax())).allMatch(r -> r.reading().equals(two)), rows.toString());
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        rows = b.yourTaxes();
        check(city + ": ...its + then puts all three at " + three + ", a step up from what they read",
                rows.stream().filter(r -> !"Property".equals(r.tax())).allMatch(r -> r.reading().equals(three)) && b.stagedValues().size() == 1 && b.stagedValues().containsKey("income") && near(b.stagedValues().get("income"), profit0 + 3 * step),
                rows + " " + b.stagedValues());
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");
        // ...and with Sales left a step above the two, the together row says so and steps each from where it stands staged (REV-TXS1-B
        // delta 2: from the live Profit, its + put all three at a step over the city's rate, under what was staged; WGB1, Jerus 2026-12-14:
        // from the staged Profit it put all three at one rate and the gap was lost, "if you modify one then move all three").
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        b.pressTaxStep("Sales", 1);
        TaxRowView parted = b.yourTaxes().stream().filter(r -> PolicyBench.TOGETHER.equals(r.tax())).findFirst().orElse(null);
        b.pressTaxStep(PolicyBench.TOGETHER, 1);
        rows = b.yourTaxes();
        String four = Money.pct2(profit0 + 4 * step);
        check(city + ": the three together up twice, then Sales up alone: the together row reads \"three rates\", and its + moves each a step, the gap kept: Profit and Wage "
                        + three + ", Sales " + four + " (WGB1: all three " + three + " until then)",
                parted != null && "three rates".equals(parted.reading()) && three.equals(readingOf(rows, "Profit")) && four.equals(readingOf(rows, "Sales"))
                        && three.equals(readingOf(rows, "Wage")) && b.stagedValues().size() == 3 && near(b.stagedValues().getOrDefault("base:sales", 0.0), profit0 + 4 * step),
                parted + " " + rows + " " + b.stagedValues());
        b.openTaxRow(PolicyBench.TOGETHER);
        b.apply(3);
        check(city + ": Apply with All three open keeps each distinct staged rate",
                near(policy.getProfitTaxRate(), profit0 + 3 * step) && near(policy.getSalesTaxRate(), profit0 + 4 * step)
                && near(policy.getWageTaxRate(), profit0 + 3 * step) && b.stagedValues().isEmpty());
        b.openTaxRow(PolicyBench.TOGETHER);

        // 4. A sector's move kept at the city's rate under it: its dial stops at 0%, and a move held there by a lower city rate says its points.
        change(() -> { policy.setIncomeTaxRate(profit0); policy.setProfitOffset(sector.key(), -profit0); });
        b.open("Taxes", "Profit");
        openOwn(s);
        LeverView dial = b.lever(key);
        boolean[] steps = b.dialStepsOn(card);
        check(city + ": " + s.label() + " kept " + Money.pct2(profit0) + " under the city's " + Money.pct2(profit0) + " pays 0.00%: its dial's lowest move is that one, and its − is off",
                dial != null && near(dial.min(), -profit0) && steps != null && !steps[0] && steps[1], dial + " " + Arrays.toString(steps));
        b.pressDialStep(card, -1);
        check(city + ": ...the − pressed stages nothing", b.stagedValues().isEmpty() && b.trayWords().isEmpty(), b.stagedValues().toString());
        change(() -> policy.setProfitOffset(sector.key(), 0));
        openOwn(s);
        // While its thumb is dragged two steps down, the line over the ladder says where that puts it (REV-TXS1-B: it stood at the rate before the drag).
        String passing = String.format("%.2f points under the city's %s", 2 * step * 100, Money.pct2(profit0));
        List<String> dragged = b.dragDial(card, -2 * step);
        check(city + ": " + s.label() + "'s thumb dragged two steps down and held: the line over its ladder says \"" + passing + "\" as it passes",
                dragged.contains(passing) && !dragged.contains("At the city's " + Money.pct2(profit0) + "."), dragged.toString());
        b.frame.redraw();
        String dialName = dial == null ? s.label() : dial.name();
        b.stageAll(new LinkedHashMap<>(Map.of(key, -profit0)));
        b.stageAt("base:profit", profit0 - 2 * step);
        String held = String.format("(%.2f points under)", profit0 * 100);
        check(city + ": ...a move to 0.00% staged, then the city's rate two steps down: the rate is held at 0.00%, and its chip says the move Apply keeps " + held,
                b.trayWords().stream().anyMatch(w -> w.startsWith(dialName + " ") &&w.endsWith(" → 0.00% " + held)), b.trayWords().toString());
        // The thumb and its line read that same staged move (REV-TXS1-B delta 2: the dial's ends at the lower city rate clamped the thumb and
        // its line to 14.50 points under while the chip and Apply kept 15.00), and Apply keeps it.
        String heldLine = String.format("%.2f points under the city's %s, held at 0.00%%", profit0 * 100, Money.pct2(profit0 - 2 * step));
        openOwn(s);
        double thumb = b.dialAt(card);
        List<String> said = b.words();
        int staged = b.trayWords().size();
        if (staged > 0) b.apply(staged);
        double kept = policy.getProfitOffset(sector.key());
        check(city + ": ...its thumb stands at that move (" + (-profit0) + "), its line says \"" + heldLine + "\", and Apply keeps it",
                near(thumb, -profit0) && said.contains(heldLine) && near(kept, -profit0) && near(policy.getProfitTaxRate(), profit0 - 2 * step),
                thumb + " " + said.stream().filter(w -> w.contains("points")).toList() + " kept " + kept);
        change(() -> {
            policy.setProfitOffset(sector.key(), 0);
            policy.setProfitTaxRate(profit0);
        });
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");

        // 5. Each row's share is of THE TAKE, the budget's revenue lines, with a net refund on Sales a share under nought.
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double[] saved = na.governmentToSave(), refund = saved.clone();
        refund[2] = -.1 * (saved[0] + saved[1] + saved[3] + saved[6]);
        change(() -> na.restoreGovernment(refund));
        b.open("Taxes", null);
        List<Double> lines = BudgetLines.revenueAmounts(na);
        double take = CityNeeds.taxRaised(g);
        rows = b.yourTaxes();
        boolean shares = rows.size() == 5 && take > 0;
        StringBuilder bad = new StringBuilder();
        for (int i = 0; i < 4 && shares; i++) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("· ([−-]?\\d+)%").matcher(rows.get(i + 1).words());
            long want = Math.round(100 * lines.get(i) / take);
            boolean ok = m.find() && Long.parseLong(m.group(1).replace('−', '-')) == want && rows.get(i + 1).words().startsWith(Money.money(lines.get(i)));
            if (!ok) bad.append(rows.get(i + 1).words()).append(" (want ").append(want).append("%) ");
            shares &= ok;
        }
        check(city + ": with Sales a net refund (" + Money.money(refund[2]) + "), each row's take is the budget's line and its share is of THE TAKE " + Money.money(take) + ", Sales' under nought",
                shares && lines.get(1) < 0, bad.toString());
        change(() -> na.restoreGovernment(saved));
        b.open("Taxes", "Profit");
        RowView open = b.payerRows().stream().filter(r -> r.name().equals(sector.label())).findFirst().orElse(null);
        if (open != null && open.open()) b.press(sector.label());
        change(putBack);
    }

    /** A sector's row on Who pays opened, if it is not open already (a press shuts an open one). */
    static void openOwn(Sector s) throws Exception {
        RowView row = b.payerRows().stream().filter(r -> r.name().equals(s.label())).findFirst().orElse(null);
        if (row == null || !row.open()) b.press(s.label());
    }

    static void checkRefundAmounts(String city, List<RowView> rows, List<Sector> owed) {
        for (Sector s : owed) {
            String expected = Money.money(ledger().getCredit(s.key())) + " credit · " + Money.money(ledger().getPayable(s.key())) + " owed";
            RowView row = rows.stream().filter(r -> r.name().equals(s.label())).findFirst().orElse(null);
            check(city + ": " + s.label() + " shows " + expected + " beside its net refund",
                    row != null && (row.credit().equals(expected) || row.credit().startsWith(expected + " · "))
                            && row.figure().equals(Money.money(ledger().getNet(s.key()))), String.valueOf(row));
        }
    }

    /** Use the booked totals even after Apply changes the rate before the next month. */
    static void billAndEstimate(String city) throws Exception {
        TaxPolicy live = policy();
        b.open("Taxes", "Profit");
        b.press("The bank");
        List<String> words = b.words();
        check(city + ": the bank names last month’s bill beside next month’s estimate",
                words.contains("Last month’s bill") && b.payerRows().stream().anyMatch(r ->
                        "The bank".equals(r.name()) && Money.money(g.getEconomyManager().getBankTax()).equals(r.figure())));
        checkEffect(city, "Estimated bill next month", PolicyPreview.taxTake(g, live).bank());
        b.pressTaxStep("Profit", 1);
        TaxPolicy staged = live.copy();
        staged.setProfitTaxRate(live.getProfitTaxRate() + PolicyBench.STEP_INCOME);
        checkEffect(city + " after a step on Profit", "Estimated bill next month", PolicyPreview.taxTake(g, staged).bank());
        b.pressAction("Discard");
        b.press("The bank");
        double rate = live.getWageTaxRate(), booked = booked()[2];
        check(city + ": positive wage receipts and a positive wage rate", booked > 0 && rate > 0);
        b.open("Taxes", "Wage");
        b.stageAt("base:wage", 0);
        for (String when : List.of("staged", "applied")) {
            if (when.equals("applied")) b.apply(1);
            words = b.words();
            check(city + ": zero wage rate " + when + ", last month’s payment stays separate from the band estimates",
                    words.contains("Last month") && words.contains(Money.money(booked)) && !words.contains("by 0 bands")
                    && words.contains("Estimated monthly tax at the rates shown · 0 bands with tax")
                    && words.contains(WageBand.values().length + " with no estimated tax")
                    && near(booked()[2], booked) && (when.equals("staged") ? near(live.getWageTaxRate(), rate) : live.getWageTaxRate() == 0));
        }
        change(() -> live.setWageTaxRate(rate));
    }

    /** Use the existing growth month. Only releasing the thumb stages its offset, only Apply changes the rate. */
    static void holdBandAcrossMonth() throws Exception {
        WageBand band = WageBand.DIPLOMA;
        String key = "wage:" + band.name();
        TaxPolicy live = policy();
        double original = live.getWageOffset(band), zero = -live.getWageTaxRate();
        b.open("Taxes", "Wage");
        b.press(band.label());
        var thumb = b.payerDial(key, true);
        check("positive band dragged to zero before release", g.getEconomyManager().wageTaxUnder(band, live) > 0
                && b.dragHeld(key, thumb, zero));
        checkBand("held", band, zero, true);
        month();
        check("the band still has taxable pay after the redraw", g.getEconomyManager().wageTaxUnder(band, live) > 0);
        checkBand("held across the month", band, zero, true);
        check("the same thumb still moves with no proposal", b.dragHeld(key, thumb, zero + PolicyBench.STEP_INCOME)
                && b.stagedValues().isEmpty() && near(live.getWageOffset(band), original));
        checkBand("held one step above zero", band, zero + PolicyBench.STEP_INCOME, true);
        check("release stages the zero rate", b.dragHeld(key, thumb, zero) && b.releaseHeld(key, thumb, zero)
                && near(b.stagedValues().getOrDefault(key, 0.0), zero) && near(live.getWageOffset(band), original));
        checkBand("staged", band, zero, true);
        b.apply(1);
        check("Apply sets the band's rate", near(live.effectiveWageRate(band), 0) && b.stagedValues().isEmpty());
        checkBand("applied", band, zero, true);
        b.press(band.label());
        var back = b.payerDial(key, true);
        check("drag back out of the zero group with the estimate closed", b.dragHeld(key, back, original));
        checkBand("held with the estimate closed", band, original, false);
        check("release to restore the band", b.releaseHeld(key, back, original));
        b.apply(1);
        check("original offset restored", near(live.getWageOffset(band), original) && b.stagedValues().isEmpty());
        // The estimate opened the zero group on arrival. Leave it closed for the next visit.
        String none = b.words().stream().filter(w -> w.endsWith(" with no estimated tax")).findFirst().orElse(null);
        if (none != null) {
            check("every band is visible in the open list", b.payerRows().size() == WageBand.values().length);
            b.press(none);
            check("closing the zero group keeps the restored band visible", b.payerRows().size() < WageBand.values().length
                    && b.payerDial(key, false) != null);
        }
    }

    static void checkBand(String when, WageBand band, double offset, boolean open) throws Exception {
        TaxPolicy shown = policy().copy();
        shown.setWageOffset(band, offset);
        PolicyPreview.TaxTake take = PolicyPreview.taxTake(g, shown);
        double fold = g.getDenomination().money(.0005);
        int paying = 0;
        for (WageBand other : WageBand.values()) if (take.wage(other) >= fold) paying++;
        String where = "m" + g.getMonth() + " " + band.label() + " " + when;
        String rate = Money.pct2(shown.effectiveWageRate(band)), amount = Money.money(take.wage(band));
        RowView row = b.payerRows().stream().filter(r -> r.name().equals(band.label())).findFirst().orElse(null);
        check(where + " shows " + rate + " and " + amount, row != null && row.open() == open
                && row.rate().equals(rate) && row.figure().equals(amount), String.valueOf(row));
        String count = paying + (paying == 1 ? " band" : " bands") + " with tax";
        String none = (WageBand.values().length - paying) + " with no estimated tax";
        List<String> words = b.words();
        check(where + " counts " + count, words.contains("Estimated monthly tax at the rates shown · " + count)
                && words.stream().filter(w -> w.endsWith(" with no estimated tax")).allMatch(none::equals),
                words.stream().filter(w -> w.endsWith("with tax") || w.endsWith("no estimated tax")).toList().toString());
        if (open) checkEffect(where, band.label() + "'s wage tax, a month", take.wage(band));
    }

    /** A new ledger month puts one open row into refunds and a different, held dial into zero payments. */
    static void changingGroups(String city) throws Exception {
        SalesTaxLedger vat = ledger();
        TaxPolicy policy = policy();
        String first = Sectors.KEYS[0], second = Sectors.KEYS[1];
        String name = g.getSectors().byKey(first).label();
        change(() -> {
            vat.startMonth();
            vat.recordSales(first, 5_000);
            vat.recordSales(second, 1_000);
            vat.settle(policy);
        });
        b.open("Taxes", "Sales");
        check(city + ": both sectors paid before the new ledger month", vat.getNet(first) > 0 && vat.getNet(second) > 0);
        b.press(name);
        var open = b.payerDial("sales:" + first, false);
        var held = b.payerDial("sales:" + second, true);
        check(city + ": the open estimate and the other slider are both on the page", open != null && held != null);
        change(() -> {
            vat.startMonth();
            vat.recordSales(first, 5_000);
            vat.recordInputTax(first, 5_000);
            vat.settle(policy);
        });
        List<RowView> rows = b.payerRows();
        check(city + ": the open estimate and original slider followed their payer into Refunds",
                vat.isInRefund(first) && open != null && open == b.payerDial("sales:" + first, false)
                && rows.stream().anyMatch(r -> name.equals(r.name()) && r.open() && r.refund())
                && b.words().stream().anyMatch(w -> w.contains(name.toUpperCase()) && w.endsWith(" OWN RATE")));
        check(city + ": the same thumb is still held one step up under paid nothing and stages on release",
                b.releaseHeld("sales:" + second, held, PolicyBench.STEP_INCOME) && vat.getNet(second) == 0
                && near(b.stagedValues().getOrDefault("sales:" + second, 0.0), PolicyBench.STEP_INCOME));
        if (!b.stagedValues().isEmpty()) b.pressAction("Discard");
        checkRefundAmounts(city, rows, inRefund());
        double rate = policy.getSalesTaxRate();
        change(() -> policy.setSalesTaxRate(0));
        b.openTaxRow("Sales");
        check(city + ": at 0% the sector keeps its booked credit but the estimate uses sales alone and explains why",
                vat.getCredit(first) > 0 && g.getEconomyManager().salesTaxUnder(g.getSectors().byKey(first), policy) == 0
                && b.words().stream().anyMatch(w -> w.contains("0%") && w.contains("supplier credits")));
        b.openTaxRow("Sales");
        change(() -> policy.setSalesTaxRate(rate));
        // Leave both folds closed for the next pass on this same page.
        if (b.payerRows().stream().anyMatch(r -> name.equals(r.name()))) b.press("Refunds (1)");
        String zero = b.words().stream().filter(w -> w.endsWith(" paid nothing")).findFirst().orElse(null);
        if (zero != null && b.payerDial("sales:" + second, false) != null) b.press(zero);
        check(city + ": the player can still close both groups", b.payerRows().isEmpty());
    }

    /** The refund alarm caused from both sides through the ledger's own calls: its month cleared (no sector in refund), then one sector's input tax past its sales. */
    static void refundCaused(String city) throws Exception {
        SalesTaxLedger vat = ledger();
        TaxPolicy policy = policy();
        String sector = Sectors.KEYS[0];
        change(() -> vat.reset());
        b.open("Taxes", null);
        List<String> words = b.words();
        check(city + ": with the ledger's month cleared nothing is in refund (" + inRefund().size() + "), and the alarm, its button and the refund list are not drawn",
                inRefund().isEmpty() && vat.totalRefunded() == 0 && words.stream().noneMatch(w -> w.contains(" refunded to ")));
        b.open("Taxes", "Sales");
        words = b.words();
        check(city + ": ...Who pays has no refund fold, and REFUNDED says none", words.stream().noneMatch(w -> w.startsWith("Refunds (")) && words.contains("none"));
        change(() -> {
            vat.recordInputTax(sector, 5_000);
            vat.settle(policy);
        });
        b.open("Taxes", null);
        words = b.words();
        List<Sector> owed = inRefund();
        check(city + ": with one sector's input tax past its sales it is in refund, and the alarm's figure is totalRefunded() (" + Money.money(vat.totalRefunded()) + ")",
                owed.size() == 1 && vat.totalRefunded() > 0 && words.contains(Money.money(vat.totalRefunded()) + " refunded to 1 sector"), owed.size() + " " + words);
        b.openTaxRow("Sales");
        check(city + ": the refund names the sector", b.words().stream().anyMatch(w -> w.startsWith("Refunds · " + owed.get(0).label())));
        b.openTaxRow("Sales");
        b.open("Taxes", "Sales");
        b.press("Refunds (1)");
        List<RowView> rows = b.payerRows();
        check(city + ": ...and Who pays lists exactly that sector in refund", owed.size() == 1 && rows.stream().filter(r -> r.refund()).map(RowView::name).toList().equals(List.of(owed.get(0).label())));
        checkRefundAmounts(city, rows, owed);
        b.press("Refunds (1)");
        if (!grown) {
            billAndEstimate(city);
            changingGroups(city);
        }
    }

    /* ===== 7. Transfers ===== */

    /** Transfers' six sub-pages by the names today's pages have, each with the heading of its outcome card and of the first card after it: the outcome comes first. */
    static final String[][] SUB_PAGES = {
            {"Pensions", "PENSION COVERAGE", "PENSION CONTRIBUTION"},
            {"Out of work", "EI COVERAGE", "EI PREMIUM"},
            {"Food", "FOOD SHORTAGES", "FOOD ASSISTANCE"},
            {"Health", "UNAFFORDABLE CARE", "HEALTHCARE FUNDING"},
            {"Schools", "TUITION AFFORDABILITY", "TUITION SUBSIDY"},
            {"Subsidies", "PROTECTED", "AUTOMATIC SUBSIDIES"}};

    /** The icon each promise's row wears. */
    static final Map<String, String> ROW_ICONS = Map.of(PromisesFlow.HUNGRY, Icons.FOOD, PromisesFlow.SENIORS, Icons.CANE,
            PromisesFlow.OUT_OF_WORK, Icons.BRIEFCASE, PromisesFlow.SECTORS, Icons.SECTOR, PromisesFlow.SICK, Icons.HEALTH,
            PromisesFlow.STUDENTS, Icons.SCHOOLHOUSE);

    /** What a code looks like in player text: a letter in brackets, or a question number. */
    static final java.util.regex.Pattern CODE = java.util.regex.Pattern.compile("\\(\\p{Upper}\\)|\\bQ\\d+\\b");

    static void promises() throws Exception {
        int was = asserted;
        section(7, "Transfers");
        fitsPromises("the young town", false);
        promisesList("the young town");
        payslip("the young town");
        subPages("the young town");
        eiSaysWhich();
        promisesFlow("the young town");
        hungerMovesTheOrder();
        premiumsRaised();
        grow();
        fitsPromises("a city of millions", true);
        promisesList("a city of millions");
        subPages("a city of millions");
        promisesFlow("a city of millions");
        out.printf("  section 7: %d assertions%n", asserted - was);
    }

    /**
     * The list's page in the panel at both windows and, `subPages`, each of its six sub-pages docked beside it, and the list again with
     * the flow: nothing past its side, cut short or over other words. The young town's sub-pages are section 9's: it sweeps each docked at
     * both windows in the young town as it was founded, the town this section opens on, so the same sweep here went for section 10's tray
     * (TXS1-T, 6.5 s on the laptop). The city of millions keeps its own (REV-TXS1-T): grown from this section's town, its food help at
     * 100% and a month of raised premiums behind it, it is not the one section 9 grows afresh.
     */
    static void fitsPromises(String city, boolean subPages) throws Exception {
        if (subPages) for (String page : PolicyBench.pagesOf("Transfers")) fitsPanel(city, "Transfers", page);
        else fitsPanel(city, "Transfers", PolicyBench.pagesOf("Transfers").get(0));
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            b.open("Transfers", "Transfers");
            b.pressChip("The money");
            String mode = b.frame.mode();
            List<String> f = b.faults();
            check(city + " at " + (int) w[0] + ", Transfers > The money (the flow): in the panel, nothing past its side, cut short or over other words",
                    "panel".equals(mode) && f.isEmpty(), mode + " " + f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
            b.pressChip("By whom");
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
    }

    /** What the alarm that colours a promise's row says, from the model's own lines and not the row's. */
    static int expectedLevel(String key) throws Exception {
        TaxPolicy policy = policy();
        switch (key) {
            case PromisesFlow.HUNGRY: {
                // The hub's own row: red a crisis, amber a line, none no row.
                NeedView n = find(b.needs(), "Transfers", "of residents measured lacked food");
                int hub = n == null ? 0 : MoneyBench.BAD.equals(n.tone()) ? 2 : 1;
                return hub == CityNeeds.food(g).level() ? hub : -1;
            }
            case PromisesFlow.SENIORS: {
                HouseholdBalance bal = g.getHouseholdBalance();
                int r = HouseholdAccounts.RETIRED;
                if (g.getHouseholds().getRowHouseholds(r) < .5) return 0;
                boolean short_ = bal.isGoingShort(r), under = bal.getAfterFixed(r) < bal.getSubsistence(r);
                if (!short_ && !under) return 0;
                return short_ || !(policy.pensionPerSenior() > 0) ? 2 : 1;
            }
            case PromisesFlow.OUT_OF_WORK: {
                double rate = g.getPopulationManager().getUnemploymentRate();
                return rate < CityNeeds.JOBLESS_SHORT ? 0 : CityNeeds.joblessLevel(rate);
            }
            case PromisesFlow.SECTORS: {
                if (shutOut() > 0) return 2;
                int kept = 0;
                for (Sector s : g.getSectors().all()) if (g.isAutoSubsidised(s)) kept++;
                return kept > 0 && g.getTotalSubsidyPaid() > 0 ? 1 : 0;
            }
            case PromisesFlow.SICK: {
                int worst = 0;
                for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) if (n.kind() == CityNeeds.Kind.CARE) worst = Math.max(worst, n.level());
                return worst;
            }
            default: {
                for (NeedView n : b.needs()) if ("Transfers".equals(n.area()) && "Schools".equals(n.doorPage()) && n.row()) return 2;
                int worst = 0;
                for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) {
                    if (n.kind() == CityNeeds.Kind.BASIC_SCHOOLS || n.kind() == CityNeeds.Kind.HIGHER_SCHOOL) worst = Math.max(worst, n.level());
                }
                return worst;
            }
        }
    }

    /** The order the model's own levels and costs make of the six, worst first. */
    static List<String> expectedOrder() throws Exception {
        PromisesFlow flow = PromisesFlow.of(g);
        List<String> keys = new ArrayList<>(List.of(PromisesFlow.HUNGRY, PromisesFlow.SENIORS, PromisesFlow.OUT_OF_WORK, PromisesFlow.SECTORS, PromisesFlow.SICK, PromisesFlow.STUDENTS));
        Map<String, Integer> level = new LinkedHashMap<>();
        for (String k : keys) level.put(k, expectedLevel(k));
        keys.sort(Comparator.<String>comparingInt(level::get).reversed().thenComparing(Comparator.<String>comparingDouble(k -> flow.promise(k).amount()).reversed()));
        return keys;
    }

    /** By whom: six rows worst first by the level of the alarm each is coloured by, each its words, dials and cost, each a door to its sub-page. */
    static void promisesList(String city) throws Exception {
        b.open("Transfers", "Transfers");
        b.pressChip("By whom");
        check(city + ": the switch is on By whom", "By whom".equals(b.promisesView()), b.promisesView());
        PromisesFlow flow = PromisesFlow.of(g);
        List<PolicyBench.WhomView> rows = b.whom();
        List<String> keys = rows.stream().map(PolicyBench.WhomView::key).toList();
        check(city + ": one list of six rows by whom, one for each promise PromisesFlow has",
                keys.size() == 6 && Set.copyOf(keys).equals(Set.copyOf(flow.promises().stream().map(PromisesFlow.Promise::key).toList())), keys.toString());
        List<String> drawn = b.whomDrawn();
        check(city + ": ...drawn in the order the model lists them, top to bottom", drawn.equals(keys), drawn + " against " + keys);
        List<String> levels = new ArrayList<>();
        for (PolicyBench.WhomView w : rows) levels.add(w.key() + "=" + w.level());
        out.println("    " + city + ": the rows' levels, worst first: " + levels);
        boolean worstFirst = true;
        for (int i = 0; i + 1 < rows.size(); i++) {
            PolicyBench.WhomView a = rows.get(i), c = rows.get(i + 1);
            worstFirst &= a.level() > c.level() || a.level() == c.level() && a.cost() >= c.cost();
        }
        check(city + ": worst first: by the alarm level the colour comes from, then by cost", worstFirst, levels.toString());
        check(city + ": ...and that is the order the model's own lines make (" + expectedOrder() + ")", keys.equals(expectedOrder()), keys + " against " + expectedOrder());
        List<String> words = b.words();
        check(city + ": the switch says By whom and The money, drawn one way whether chosen or not", words.contains("By whom") && words.contains("The money"), words.toString());
        for (PolicyBench.WhomView w : rows) {
            PromisesFlow.Promise p = flow.promise(w.key());
            List<String> said = b.rowWords(w.key());
            String at = city + ", " + w.key();
            check(at + ": its level is the alarm's line (" + expectedLevel(w.key()) + ")", w.level() == expectedLevel(w.key()), w.level() + " against " + expectedLevel(w.key()));
            check(at + ": its icon is " + ROW_ICONS.get(w.key()).substring(0, 12) + "... and its page is the promise's door (" + p.door() + ")",
                    ROW_ICONS.get(w.key()).equals(w.icon()) && p.door().equals(w.page()), w.icon() + " " + w.page());
            String basis = PromisesFlow.SENIORS.equals(w.key()) ? "Current" : "Last month";
            check(at + ": its cost is " + Money.money(p.amount()) + " on the right basis (" + basis + ")", w.cost() == p.amount()
                    && said.contains(Money.money(p.amount())) && said.contains(basis), said.toString());
            if (PromisesFlow.HUNGRY.equals(w.key())) {
                HouseholdBalance h = g.getHouseholdBalance();
                String share = !h.isHungerMeasured() ? "Not measured" : h.getHungerRate() > 0 ? Pieces.smallShare(h.getHungerRate()) : "0%";
                check(at + ": food coverage separates unmeasured residents from a measured zero",
                        said.contains(share) && w.line().contains(CityNeeds.unmeasured(h))
                                && (h.isHungerMeasured() ? said.contains("of residents measured lacked food") : !said.contains("No purchases yet")), said.toString());
            }
            boolean dials = !w.dials().isEmpty();
            for (String[] d : w.dials()) dials &= said.contains(d[0]) && said.contains(d[1]);
            check(at + ": how they are doing (" + w.figure() + " " + w.says() + ") and the dial that keeps the promise, named with its value, are on its row",
                    said.contains(w.figure()) && said.contains(w.says()) && dials, said.toString());
        }
        List<String> sectors = b.rowWords(PromisesFlow.SECTORS);
        int kept = 0, all = 0;
        for (Sector s : g.getSectors().all()) {
            all++;
            if (g.isAutoSubsidised(s)) kept++;
        }
        String protection = "Protected " + kept + " of " + all;
        String held = String.join(" ", sectors);
        int protectionAt = protectionAt(held, protection);
        check(city + ": the standing subsidies are ONE row: the count protected and the total paid (" + kept + " of " + all + ", " + Money.money(g.getTotalSubsidyPaid()) + ")",
                held.contains(Money.money(g.getTotalSubsidyPaid())) && rows.stream().filter(w -> w.key().equals(PromisesFlow.SECTORS)).count() == 1, sectors.toString());
        boolean bansVisible = true;
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        for (String sector : Sectors.KEYS) if (credit.isBorrowingBlocked(sector)) {
            int months = credit.getBlockedMonths(sector);
            String ban = sector + " for " + months + (months == 1 ? " more month" : " more months");
            bansVisible &= held.indexOf(ban) >= 0 && held.indexOf(ban) < protectionAt;
        }
        check(city + ": any actual borrowing-ban prefix and the protection fragment both stay visible on the same sector row",
                protectionAt >= 0 && bansVisible, sectors.toString());
        check(city + ": no code in the list's player text", words.stream().noneMatch(w -> CODE.matcher(w).find()), words.stream().filter(w -> CODE.matcher(w).find()).toList().toString());
        for (PolicyBench.WhomView w : rows) {
            b.open("Transfers", "Transfers");
            String landed = land(() -> b.pressRow(w.key()));
            List<String> crumbs = b.frame.crumbs();
            check(city + ", " + w.key() + ": the row opens its page, Policy > Transfers > " + w.page(), ("Transfers/" + w.page()).equals(landed)
                    && crumbs.equals(List.of("Policy", "Transfers", w.page())), landed + " " + crumbs);
        }
        b.open("Transfers", "Transfers");
    }

    /** Where the exact protection fragment begins: one protected sector cannot match the tail of eleven. */
    static int protectionAt(String words, String protection) {
        java.util.regex.Matcher fragment = java.util.regex.Pattern.compile("(?<![\\p{L}\\p{N}_])"
                + java.util.regex.Pattern.quote(protection) + "(?![\\p{L}\\p{N}_])").matcher(words);
        return fragment.find() ? fragment.start() : -1;
    }

    /** What a payslip loses: the card moved here from Taxes' Wage page, the wage tax and the three premiums, each a door. */
    static void payslip(String city) throws Exception {
        b.open("Transfers", "Transfers");
        TaxPolicy live = policy();
        List<String> words = b.words();
        check(city + ": under the list, PAYROLL DEDUCTIONS: the total (TaxPolicy.payslipShare, " + Money.pct2(live.payslipShare(null)) + ") and the four rates",
                words.contains("PAYROLL DEDUCTIONS") && words.contains("Base rates · Before pay band adjustments")
                        && words.contains(Money.pct2(live.payslipShare(null))) && words.contains(Money.pct2(live.getWageTaxRate()))
                        && words.contains(Money.pct2(live.getContributionRate())) && words.contains(Money.pct2(live.getEiPremiumRate()))
                        && words.contains(Money.pct2(live.getHealthPremiumRate())), words.toString());
        String[][] doors = {{"pension contribution", "Transfers/Pensions"}, {"EI premium", "Transfers/Out of work"}, {"health premium", "Transfers/Health"}, {"wage tax", "Taxes/Who pays"}};
        for (String[] d : doors) {
            b.open("Transfers", "Transfers");
            String landed = land(() -> b.press(d[0]));
            check(city + ": the " + d[0] + " is a door: it opens " + d[1], d[1].equals(landed) && (!"wage tax".equals(d[0]) || "Wage".equals(b.whoTax())), landed + " " + b.whoTax());
        }
        b.open("Transfers", "Transfers");
    }

    /** Each sub-page: today's page kept, the outcome first, in the panel with no code in its words; each old name lands on it. */
    static void subPages(String city) throws Exception {
        for (String[] sub : SUB_PAGES) {
            b.openHub();
            String landed = land(() -> b.open("Transfers", sub[0]));
            List<String> crumbs = b.frame.crumbs();
            List<String> words = b.words();
            int outcome = words.indexOf(sub[1]), next = words.indexOf(sub[2]);
            check(city + ", Transfers > " + sub[0] + ": the old name lands on its sub-page, Policy > Transfers > " + sub[0], ("Transfers/" + sub[0]).equals(landed)
                    && crumbs.equals(List.of("Policy", "Transfers", sub[0])), landed + " " + crumbs);
            check(city + ", Transfers > " + sub[0] + ": the page starts from the outcome (" + sub[1] + " is above the first dial or table)", outcome >= 0 && next > outcome,
                    sub[1] + " at " + outcome + ", " + sub[2] + " at " + next);
            check(city + ", Transfers > " + sub[0] + ": no code in its player text", words.stream().noneMatch(w -> CODE.matcher(w).find()),
                    words.stream().filter(w -> CODE.matcher(w).find()).toList().toString());
            if ("Health".equals(sub[0])) {
                String quote = Money.moneyFull(PolicyPreview.careWaiverCost(g, policy().getHealthFeeScale(), true));
                check(city + ": Health quotes the monthly waiver cost before a decision",
                        words.contains("CARE FEE WAIVER") && words.contains("Monthly cost if enabled") && words.contains(quote));
                b.press("On");
                check("selecting the waiver previews it without committing", !policy().isCareFeeWaiver()
                        && b.words().contains("Monthly cost") && b.words().contains(quote));
                b.pressAction("Enable fee waiver");
                check("Apply waives the fees", policy().isCareFeeWaiver());
                b.press("Off");
                List<String> offWords = b.words();
                check("staging waiver off keeps it on and shows the current monthly cost", policy().isCareFeeWaiver()
                        && offWords.contains("Current monthly cost") && offWords.contains(quote));
                b.pressAction("Disable fee waiver");
                check("Apply restores the standard fees", !policy().isCareFeeWaiver());
            }
        }
        b.open("Transfers", "Transfers");
    }

    /** Checks to settle 6: the EI dial says it is today's claimants at today's cheque; the cover and the row say it is last month's books. */
    static void eiSaysWhich() throws Exception {
        Unemployment u = g.getUnemployment();
        EconomyManager em = g.getEconomyManager();
        double[] original = u.toSaveArray();
        double originalRate = policy().getEiBenefitRate(), oldBooks = em.getEiBenefits(), wage = g.getUnskilledWage();
        Map<String, Double> proposal = b.stagedValues();
        int decisions = g.getDecisions().size();
        boolean[] restored = {false};
        try {
            b.open("Transfers", "Out of work");
            if (!(originalRate > 0)) {
                b.stageAt("eiBenefit", Unemployment.DEFAULT_BENEFIT_RATE);
                check("fixture: a positive EI promise stages without changing the current rate or the books", b.staged("eiBenefit")
                        && policy().getEiBenefitRate() == originalRate && em.getEiBenefits() == oldBooks);
                b.pressAction("Set EI to " + Formats.INSTANCE.percentage(Unemployment.DEFAULT_BENEFIT_RATE, "%.0f%%"));
                check("fixture: the native Apply sets the model's default EI replacement and records the promise", policy().getEiBenefitRate() == Unemployment.DEFAULT_BENEFIT_RATE
                        && g.getDecisions().size() == decisions + 1 && DecisionLog.PROMISE.equals(g.getDecisions().last().kind()));
            }
            double rate = policy().getEiBenefitRate();
            Unemployment probe = insuredLayoff(EI_POSTS_LOST, wage, rate);
            double cheque = probe.benefitPerClaimantAt(rate);
            check("fixture: native insured job loss has a positive cheque at the town's wage", wage > 0 && cheque > 0,
                    wage + " wage, " + cheque + " cheque");
            double lost = EI_POSTS_LOST + (cheque > 0 ? Math.ceil(Math.max(0, oldBooks) / cheque) : 0);
            double[] claim = insuredLayoff(lost, wage, rate).toSaveArray();
            change(() -> {
                restored[0] = u.restore(claim);
            });
            check("fixture: closing insured posts causes eligible claimants through the native EI month", restored[0] && u.getJobsLost() == lost && u.onEi() == lost,
                    lost + " posts closed; " + u.getJobsLost() + " lost, " + u.onEi() + " on EI");
            check("fixture: today's native claim differs from the unchanged last-month books", em.getEiBenefits() == oldBooks
                    && !Money.money(u.benefitsAt(rate)).equals(Money.money(oldBooks)), u.benefitsAt(rate) + " now, " + em.getEiBenefits() + " books");
            b.open("Transfers", "Out of work");
            // It held: the page's words. It holds: the page's words are the dock's (the list by whom under it has a "last month's books" of its own, on each row).
            List<String> words = b.dockedWords();
            out.printf("    EI: now %s claimants at %s = %s a month; last month's books: %s paid%n", Money.people(u.onEi()), Money.moneyFull(u.benefitPerClaimantAt(rate)),
                    Money.money(u.benefitsAt(rate)), Money.money(em.getEiBenefits()));
            check("fixture: the young town has claimants (" + Money.people(u.onEi()) + "), so the dial has a \"now\" to say",
                    u.onEi() >= .5, Money.money(u.benefitsAt(rate)) + " " + Money.money(em.getEiBenefits()));
            String now = words.stream().filter(w -> w.startsWith("Current · ")).findFirst().orElse("");
            check("the EI dial says what its figure is: \"now\", the claimants as they stand at today's cheque (" + now + ")", now.contains(Money.people(u.onEi()) + " claimants")
                    && now.contains(Money.moneyFull(u.benefitPerClaimantAt(rate))) && now.contains(Money.money(u.benefitsAt(rate))), now);
            String books = words.stream().filter(w -> w.startsWith("last month's books")).findFirst().orElse("");
            check("...and the cover says last month's books, the EI paid (" + books + ")", books.contains(Money.money(em.getEiBenefits())), books);
            b.open("Transfers", "Transfers");
            List<String> row = b.rowWords(PromisesFlow.OUT_OF_WORK);
            check("...and the row says last month's books with the same figure", row.contains("Last month") && row.contains(Money.money(em.getEiBenefits())), row.toString());
        } finally {
            try {
                if (policy().getEiBenefitRate() != originalRate) {
                    b.open("Transfers", "Out of work");
                    b.stageAt("eiBenefit", originalRate);
                    b.pressAction("Set EI to " + Formats.INSTANCE.percentage(originalRate, "%.0f%%"));
                }
            } finally {
                change(() -> { restored[0] = u.restore(original); });
                b.open("Transfers", "Transfers");
                for (Map.Entry<String, Double> staged : proposal.entrySet()) b.stageAt(staged.getKey(), staged.getValue());
            }
        }
        check("the EI words fixture restores the native ring, dial and entire proposal without changing the books", restored[0] && Arrays.equals(original, u.toSaveArray())
                && policy().getEiBenefitRate() == originalRate && em.getEiBenefits() == oldBooks
                && new ArrayList<>(proposal.entrySet()).equals(new ArrayList<>(b.stagedValues().entrySet())), u.onEi() + " claimants, " + policy().getEiBenefitRate() + " rate");
        List<DecisionLog.Entry> made = g.getDecisions().entries().stream().skip(decisions).toList();
        boolean nativeTrail = made.size() == (originalRate > 0 ? 0 : 2);
        if (nativeTrail && !(originalRate > 0)) nativeTrail = made.stream().allMatch(e -> DecisionLog.PROMISE.equals(e.kind()) && e.month() == g.getMonth())
                && made.get(0).label().equals("EI to " + DecisionLog.pct(Unemployment.DEFAULT_BENEFIT_RATE) + " of a wage")
                && made.get(1).label().equals("EI to " + DecisionLog.pct(originalRate) + " of a wage");
        check("only native Apply decisions remain: the temporary promise and its restoration, with their native kind, month and labels",
                nativeTrail, made.stream().map(e -> e.month() + " " + e.kind() + " " + e.label()).toList().toString());
    }

    /** OutsideCheck's native job-loss cause: filled insured posts exist, then close; no cohort is assigned by hand. */
    static Unemployment insuredLayoff(double lost, double wage, double rate) {
        int tier = PayTier.UNSKILLED.ordinal(), tiers = PayTier.values().length;
        double[] filled = new double[tiers], wages = new double[tiers];
        filled[tier] = lost;
        wages[tier] = wage;
        Unemployment u = new Unemployment();
        u.advanceMonth(0, filled, filled.clone(), wages, wage, 0, rate);
        u.advanceMonth(lost, new double[tiers], new double[tiers], wages, wage, 0, rate);
        return u;
    }

    /** The money: the flow, last month's books; the nodes are the Sankey's, the zeros are on the line under it and have no node, the head is the three figures, every door opens its page. */
    static void promisesFlow(String city) throws Exception {
        b.open("Transfers", "Transfers");
        b.pressChip("The money");
        check(city + ": the switch shows The money", "The money".equals(b.promisesView()), b.promisesView());
        PromisesFlow flow = PromisesFlow.of(g);
        List<String> words = b.words();
        check(city + ": the switch says By whom and The money still, drawn one way", words.contains("By whom") && words.contains("The money"));
        check(city + ": the chart key shows what width means and when the costs were measured",
                words.contains("Width = amount · Current pensions · Other costs last month"), words.toString());
        check(city + ": the head is total() " + Money.money(flow.total()) + ", treasuryShare() " + Money.money(flow.treasuryShare()) + " and raised() " + Money.money(flow.raised()),
                words.contains(Money.money(flow.total())) && words.contains(Money.money(flow.treasuryShare())) && words.contains(Money.money(flow.raised())), words.toString());
        PolicyBench.FlowView view = b.flow();
        List<String> nodes = flow.sankey().nodes().stream().map(ham.citybuildersim.Sankey.Node::key).toList();
        check(city + ": the SankeyPane's nodes are the PromisesFlow sankey's (" + nodes + ") and each is drawn", view != null && view.nodes().equals(nodes) && view.boxes().equals(nodes),
                view == null ? "no flow on the page" : view.nodes() + " drawn " + view.boxes());
        boolean zeroLaw = true;
        for (PromisesFlow.Source s : flow.sources()) zeroLaw &= (s.amount() > 0) == nodes.contains(s.key());
        for (PromisesFlow.Promise p : flow.promises()) zeroLaw &= (p.amount() > 0) == nodes.contains(p.key());
        check(city + ": a source or promise has a node when it is above $0 and none at $0", zeroLaw, nodes.toString());
        // The zeros: each is on the one line under the flow, none has a node, and the line is one run of words after its lead.
        int lead = words.indexOf("Excluded · $0");
        boolean named = true;
        List<String> pills = new ArrayList<>();
        for (PromisesFlow.Zero z : flow.zeros()) {
            String pill = z.label() + " · " + z.words();
            pills.add(pill);
            named &= !nodes.contains(z.key()) && words.contains(pill);
        }
        int after = lead + 1;
        boolean oneLine = lead >= 0 || flow.zeros().isEmpty();
        for (String pill : pills) oneLine &= lead >= 0 && words.subList(after, Math.min(words.size(), after + 3 * pills.size() + 3)).contains(pill);
        check(city + ": every zero (" + flow.zeros().size() + ") is named on ONE line under the flow, and has no node", named && oneLine, pills + " in " + words);
        if (flow.pastCost() > 0) {
            check(city + ": the cost the sources raised past the promises (" + Money.money(flow.pastCost()) + ") is named", words.stream().anyMatch(w -> w.startsWith("Excess revenue " + Money.money(flow.pastCost()) + " · ")),
                    words.toString());
        } else {
            check(city + ": pastCost() is $0, and no excess revenue appears", words.stream().noneMatch(w -> w.contains("Excess revenue")), words.toString());
        }
        // Each node's door opens its page, or Finances.
        for (String key : nodes) {
            b.open("Transfers", "Transfers");
            String door = flow.sankey().node(key).door();
            String landed = land(() -> b.pressNode(key));
            String want = PromisesFlow.TREASURY_DOOR.equals(door) ? "(showFinanceMenu)" : "Transfers/" + door;
            check(city + ": the node " + key + " opens its door, " + door + " (" + want + ")", want.equals(landed), landed);
        }
        for (PromisesFlow.Zero z : flow.zeros()) {
            b.open("Transfers", "Transfers");
            String landed = land(() -> b.press(z.label() + " · " + z.words()));
            String want = PromisesFlow.TREASURY_DOOR.equals(z.door()) ? "(showFinanceMenu)" : "Transfers/" + z.door();
            check(city + ": the zero " + z.key() + " is a door to " + z.door() + " (" + want + ")", want.equals(landed), landed);
        }
        b.open("Transfers", "Transfers");
        b.pressChip("By whom");
    }

    /** CAUSED: price the town out of a basket and the hungry row is red and first; feed it and its level and place move with the alarm. */
    static void hungerMovesTheOrder() throws Exception {
        Retail shop = g.getSectors().retail();
        TaxPolicy policy = policy();
        double price = shop.getStoreSellPrice(), help = policy.getFoodAssistance();
        b.open("Transfers", "Transfers");
        b.pressChip("By whom");
        List<String> before = b.whom().stream().map(PolicyBench.WhomView::key).toList();
        int levelBefore = b.whom().stream().filter(w -> w.key().equals(PromisesFlow.HUNGRY)).findFirst().get().level();
        change(() -> {
            policy.setFoodAssistance(0);
            shop.setStoreSellPrice(price * PRICE_UP);
        });
        month();
        month();
        b.open("Transfers", "Transfers");
        List<PolicyBench.WhomView> hungry = b.whom();
        int hub = CityNeeds.food(g).level();
        check("fixture: food help is " + policy.getFoodAssistance() + " and the town goes hungry (" + Pieces.smallShare(g.getHouseholdBalance().getHungerRate()) + "): CityNeeds.food at level " + hub,
                policy.getFoodAssistance() == 0 && hub >= 2, String.valueOf(hub));
        PolicyBench.WhomView row = hungry.stream().filter(w -> w.key().equals(PromisesFlow.HUNGRY)).findFirst().get();
        // MA3: the rows stand by their alarm, then by what they cost the city (PolicyScreen's whom()). Priced out of food, a town is
        // priced out of care too (MA3's played town's senior care falls to 0.33 of its want, past its red line, the sick row at level 2
        // costing D$13.3k against hungry's nothing), so hungry stands first only of the rows its alarm's level that cost no more than it.
        int at = hungry.indexOf(row);
        boolean onlyDearerAbove = true;
        for (int i = 0; i < at; i++) onlyDearerAbove &= hungry.get(i).level() == row.level() && hungry.get(i).cost() >= row.cost();
        check("hungry with no food help: the hungry row's level is the alarm's (" + hub + ", before " + levelBefore + "), and above it stands only a row as"
                        + " alarmed that costs the city as much or more, as the page draws it", row.level() == hub && onlyDearerAbove
                        && b.whomDrawn().equals(hungry.stream().map(PolicyBench.WhomView::key).toList()),
                hungry.stream().map(w -> w.key() + " " + w.level() + " " + Money.money(w.cost())).toList() + " " + b.whomDrawn());
        check("...and its figure is the hunger the hub's row names (" + row.figure() + ")", row.figure().equals(Pieces.smallShare(Pieces.hunger(g).rate())), row.figure());
        List<String> hungryOrder = hungry.stream().map(PolicyBench.WhomView::key).toList();
        change(() -> {
            shop.setStoreSellPrice(price);
            policy.setFoodAssistance(1);
        });
        int months = 0;
        while (months < MOST_MONTHS_FED && CityNeeds.food(g).level() > 0) {
            month();
            months++;
        }
        b.open("Transfers", "Transfers");
        List<PolicyBench.WhomView> fed = b.whom();
        PolicyBench.WhomView after = fed.stream().filter(w -> w.key().equals(PromisesFlow.HUNGRY)).findFirst().get();
        List<String> fedOrder = fed.stream().map(PolicyBench.WhomView::key).toList();
        check("fixture: the shelf's price is back, food help is " + policy.getFoodAssistance() + " and nobody goes short (" + months + " months on): FOOD at level 0", policy.getFoodAssistance() == 1
                && CityNeeds.food(g).level() == 0, String.valueOf(CityNeeds.food(g).level()));
        check("fed: the hungry row's level falls to the alarm's (0), from " + row.level(), after.level() == 0 && CityNeeds.food(g).level() == 0, String.valueOf(after.level()));
        check("...the order moved with it (" + hungryOrder + " then " + fedOrder + ") and is the model's own (" + expectedOrder() + ")", !hungryOrder.equals(fedOrder) && fedOrder.equals(expectedOrder())
                && b.whomDrawn().equals(fedOrder), hungryOrder + " " + fedOrder + " " + expectedOrder());
        out.println("    the order, as the young town started: " + before);
    }

    /** CAUSED: raise the pension contribution and the health premium to their tops and a month on the premiums are a node of the flow (the health premium pays care) and no longer a zero; what they raised past what their promises cost is named. */
    static void premiumsRaised() throws Exception {
        TaxPolicy policy = policy();
        double was = policy.getContributionRate(), wasHealth = policy.getHealthPremiumRate();
        b.open("Transfers", "Transfers");
        b.pressChip("The money");
        PromisesFlow before = PromisesFlow.of(g);
        boolean zeroBefore = before.zeros().stream().anyMatch(z -> z.key().equals(PromisesFlow.PREMIUMS));
        change(() -> {
            policy.setContributionRate(TaxPolicy.MAX_CONTRIBUTION);
            policy.setHealthPremiumRate(TaxPolicy.MAX_HEALTH_PREMIUM);
        });
        month();
        b.open("Transfers", "Transfers");
        PromisesFlow flow = PromisesFlow.of(g);
        PolicyBench.FlowView view = b.flow();
        List<String> words = b.words();
        check("fixture: the premiums were at $0 and named a zero (" + zeroBefore + "); with the contribution at " + Money.pct2(policy.getContributionRate()) + " and the health premium at " + Money.pct2(policy.getHealthPremiumRate()) + ", a month on they are above $0 ("
                + Money.money(flow.source(PromisesFlow.PREMIUMS).amount()) + ")", zeroBefore && flow.source(PromisesFlow.PREMIUMS).amount() > 0, zeroBefore + " " + flow.source(PromisesFlow.PREMIUMS).amount());
        check("the premiums are a node of the drawn flow now, and no zero names them", view != null && view.nodes().contains(PromisesFlow.PREMIUMS) && view.boxes().contains(PromisesFlow.PREMIUMS)
                && flow.zeros().stream().noneMatch(z -> z.key().equals(PromisesFlow.PREMIUMS)) && words.stream().noneMatch(w -> w.startsWith("The premiums · ")), String.valueOf(view));
        check("the head's raised() is " + Money.money(flow.raised()) + " and what the premiums raised past the pensions (" + Money.money(flow.pastCost()) + ") is named under the flow",
                flow.pastCost() > 0 && words.contains(Money.money(flow.raised())) && words.stream().anyMatch(w -> w.startsWith("Excess revenue " + Money.money(flow.pastCost()) + " · ")), words.toString());
        change(() -> {
            policy.setContributionRate(was);
            policy.setHealthPremiumRate(wasHealth);
        });
        b.open("Transfers", "Transfers");
        b.pressChip("By whom");
    }

    /* ===== 9. Who pays and a promise's page, docked beside the panel (UX23, slice 18) ===== */

    static void docked() throws Exception {
        int was = asserted;
        section(9, "Who pays and a promise's page dock beside the panel");
        dockedPages(YOUNG);
        grow();
        dockedPages(MILLIONS);
        out.printf("  section 9: %d assertions%n", asserted - was);
    }

    static void dockedPages(String city) throws Exception {
        whoPaysDocked(city);
        for (String[] sub : SUB_PAGES) promiseDocked(city, sub);
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        b.open("Taxes", null);
    }

    /** Who pays in the panel docks beside it; the × and Wide. */
    static void whoPaysDocked(String city) throws Exception {
        // Finish each pass on Sales so the dock and breadcrumb checks use that same drawing.
        for (double[] w : new double[][] {{1280, 720}, WINDOWS[1], WINDOWS[0]}) {
            int namesRead = 0;
            b.frame.size(w[0], w[1]);
            if (w[0] == 1280) {
                b.open("Taxes", null);
                check(city + " at 1280 x 720: the closed Taxes panel fits the scene", b.taxesInWindow() && b.faults().isEmpty());
            }
            for (String tax : List.of("Profit", "Wage", "Property", "Sales")) {
                b.open("Taxes", tax);
                if ("Sales".equals(tax) && !inRefund().isEmpty()) b.press("Refunds (" + inRefund().size() + ")");
                List<PolicyBench.PayerNameRoom> names = b.payerNameRooms();
                check(city + " at " + (int) w[0] + ": the panel and " + tax + " dock fit the scene", b.taxesInWindow());
                namesRead += names.size();
                List<PolicyBench.PayerNameRoom> broken = names.stream().filter(name -> name.room() + .01 < name.wordWidth()).toList();
                check(city + " at " + (int) w[0] + ", Who pays " + tax + ": every visible payer and refund name keeps each word whole (" + names.size() + " read)",
                        broken.isEmpty(), broken.toString());
            }
            check("fixture: " + city + " at " + (int) w[0] + " has visible payer names to judge (" + namesRead + " read)", namesRead > 0);
            List<String> f = b.faults();
            check(city + " at " + (int) w[0] + ", Who pays docked beside the panel: nothing of the page or the dock past its side, cut short or over other words",
                    PolicyBench.WHO_DOCK.equals(b.docked()) && "panel".equals(b.frame.mode()) && f.isEmpty(), b.docked() + " " + f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
            if (!inRefund().isEmpty()) b.press("Refunds (" + inRefund().size() + ")");
        }
        List<String> crumbs = b.frame.crumbs();
        check(city + ": Who pays opened in the panel docks beside it under its head \"Taxes › Who pays\", the path line Policy > Taxes > Who pays",
                PolicyBench.WHO_DOCK.equals(b.docked()) && "Taxes › Who pays".equals(b.dockHead()) && "Taxes/Who pays".equals(b.at()) && crumbs.equals(List.of("Policy", "Taxes", "Who pays")),
                b.docked() + " " + b.dockHead() + " " + b.at() + " " + crumbs);
        List<String> page = b.sheetWords(), dock = b.dockedWords();
        check(city + ": ...the panel shows tax revenue, the budget balance and deductions. The dock shows the tax tabs, Everyone and the payments.",
                page.containsAll(List.of("Four taxes last month", "Monthly budget balance", "Payroll deductions")) && dock.containsAll(List.of("Profit", "Sales", "Wage", "Property", "PAID", "REFUNDED", "NET"))
                        && dock.contains("Everyone") && !page.contains("Everyone"), page.size() + " on the page, " + dock.size() + " docked");
        boolean wage = b.pressChip("Wage");
        check(city + ": ...its switch changes the tax in the dock and the dock stays", wage && "Wage".equals(b.whoTax()) && PolicyBench.WHO_DOCK.equals(b.docked()) && "Taxes/Who pays".equals(b.at()), wage + " " + b.whoTax() + " " + b.docked());
        boolean closed = b.closeDock();
        check(city + ": ...the × puts it away: Taxes alone, nothing docked and no docked word left", closed && "Taxes/Taxes".equals(b.at()) && b.docked() == null && b.dockedWords().isEmpty() && b.frame.crumbs().equals(List.of("Policy", "Taxes")),
                closed + " " + b.at() + " " + b.docked());
        b.open("Taxes", "Sales");
        b.frame.pathButton("Wide");
        words(city + ": laid wide (Wide pressed) Who pays is the sub-page as it was: nothing docked, its figures and list on the page, the path Policy > Taxes > Who pays", "wide", "Taxes/Who pays", List.of("Policy", "Taxes", "Who pays"),
                List.of("PAID", "REFUNDED", "NET"));
        b.frame.pathButton("Back to the panel");
        check(city + ": ...and folded back to the panel it docks again", "panel".equals(b.frame.mode()) && PolicyBench.WHO_DOCK.equals(b.docked()) && "Taxes › Who pays".equals(b.dockHead()), b.frame.mode() + " " + b.docked());
        b.open("Taxes", null);
        check(city + ": ...and another page of Policy docks nothing and leaves none docked", b.docked() == null && b.dockedWords().isEmpty(), String.valueOf(b.docked()));
    }

    /** A page laid wide: no dock, the path as given, and the words on the page. */
    static void words(String label, String mode, String at, List<String> path, List<String> wanted) throws Exception {
        List<String> page = b.words(), crumbs = b.frame.crumbs();
        check(label, mode.equals(b.frame.mode()) && b.docked() == null && b.dockedWords().isEmpty() && at.equals(b.at()) && crumbs.equals(path) && page.containsAll(wanted),
                b.frame.mode() + " " + b.docked() + " " + b.at() + " " + crumbs);
    }

    /** One promise's page in the panel: docked beside the list by whom with its row open, from the outcome; the ×; Wide. */
    static void promiseDocked(String city, String[] sub) throws Exception {
        String page = sub[0], head = "Transfers › " + page;
        PolicyBench.WhomView row = b.whom().stream().filter(w -> page.equals(w.page())).findFirst().orElse(null);
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            b.open("Transfers", "Transfers");
            b.pressChip("By whom");
            b.open("Transfers", page);
            List<String> f = b.faults();
            check(city + " at " + (int) w[0] + ", " + head + " docked beside the list: nothing of the list or the dock past its side, cut short or over other words",
                    (PolicyBench.PROMISE_DOCK + page).equals(b.docked()) && "panel".equals(b.frame.mode()) && f.isEmpty(), b.docked() + " " + f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
        }
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        b.open("Transfers", "Transfers");
        b.pressChip("By whom");
        b.open("Transfers", page);
        List<String> crumbs = b.frame.crumbs(), list = b.sheetWords(), dock = b.dockedWords();
        check(city + ", " + head + ": opened in the panel it docks beside the list under its head \"" + head + "\", the path line Policy > Transfers > " + page,
                row != null && (PolicyBench.PROMISE_DOCK + page).equals(b.docked()) && head.equals(b.dockHead()) && ("Transfers/" + page).equals(b.at()) && crumbs.equals(List.of("Policy", "Transfers", page)),
                b.docked() + " " + b.dockHead() + " " + b.at() + " " + crumbs);
        if (row == null) return;
        check(city + ", " + head + ": ...the list by whom stands under it in the panel with this row marked open and no other (" + row.key() + ")",
                list.contains("PROGRAMMES") && b.whomDrawn().size() == 6 && b.whomOpen().equals(List.of(row.key())), b.whomOpen() + " of " + b.whomDrawn());
        if (PromisesFlow.HUNGRY.equals(row.key())) {
            HouseholdBalance hb = g.getHouseholdBalance();
            String price = hb.isHungerMeasured() ? Pieces.smallShare(hb.getHungerPricedOut()) : "—";
            String stock = hb.isHungerMeasured() ? Pieces.smallShare(hb.getHungerShortOfStock()) : "—";
            check(city + ": food cost and supply each distinguish missing data from zero",
                    dock.contains("Unaffordable  " + price) && dock.contains("Supply shortage  " + stock), dock.toString());
        }
        boolean line = !row.line().isEmpty();
        List<String> outcome = b.rowWords(row.key());
        check(city + ", " + head + ": the open row keeps its outcome, figure and warning beside the dock",
                dock.size() > 2 && dock.get(0).equals(head) && "×".equals(dock.get(1)) && !dock.contains("OUTCOMES")
                && outcome.contains(row.figure()) && outcome.contains(row.says()) && (!line || outcome.contains(row.line())), outcome.toString());
        check(city + ", " + head + ": ...then the page's own cards (" + sub[1] + ", " + sub[2] + ") in their order, the dock's and not the panel's",
                dock.indexOf(sub[1]) >= 2 && dock.indexOf(sub[2]) > dock.indexOf(sub[1]) && !list.contains(sub[1]) && !list.contains(sub[2]), dock.indexOf(sub[1]) + " " + dock.indexOf(sub[2]));
        boolean closed = b.closeDock();
        check(city + ", " + head + ": the × puts it away: the list alone (Transfers), nothing docked and no row open",
                closed && "Transfers/Transfers".equals(b.at()) && b.docked() == null && b.dockedWords().isEmpty() && b.whomOpen().isEmpty(), closed + " " + b.at() + " " + b.docked());
        b.open("Transfers", page);
        b.frame.pathButton("Wide");
        words(city + ", " + head + ": laid wide (Wide pressed) the page is today's sub-page: nothing docked, its cards on the page, the path Policy > Transfers > " + page,
                "wide", "Transfers/" + page, List.of("Policy", "Transfers", page), List.of(sub[1], sub[2]));
        b.frame.pathButton("Back to the panel");
        check(city + ", " + head + ": ...and folded back to the panel it docks again", "panel".equals(b.frame.mode()) && (PolicyBench.PROMISE_DOCK + page).equals(b.docked()), b.frame.mode() + " " + b.docked());
    }

    /* ===== 8. Research ===== */

    /** The icon each field wears on its card: the icons that exist (none is new). */
    static final Map<ResearchCatalog.Field, String> FIELD_ICONS = Map.of(ResearchCatalog.Field.ENGINEERING, Icons.GEAR, ResearchCatalog.Field.MEDICINE, Icons.HEALTH,
            ResearchCatalog.Field.BUSINESS, Icons.OFFICES, ResearchCatalog.Field.LAW, Icons.GOVERNMENT);

    /** What a study's code looks like anywhere in the page's words: letters and a number ("M4", "PE12", "Q16") or a letter in brackets. */
    static final java.util.regex.Pattern ANY_CODE = java.util.regex.Pattern.compile("\\b[A-Z]{1,2}\\d{1,3}\\b|\\(\\p{Upper}\\)");

    /** A parenthesis of research.json's notes that names a study's code: the words the page shows have it left out. */
    static final java.util.regex.Pattern CODE_NOTE = java.util.regex.Pattern.compile("\\s*\\([^()]*\\b[A-Z]{1,2}\\d+\\b[^()]*\\)");

    /** What a shut grant says under its dial, in the brief's words. */
    static final String SHUT_WHY = "Grant unavailable. No school offers this field.";

    /** The month's find the lane is caused by: insulin, a medicine entry that history dates in 1922 (the young town has no medicine find). */
    static final String MEDICINE_FIND = "PM2";

    /** The town of one name for each city the page is drawn in: the young town is founded the default way, the 1900 town the way research is for. */
    static final String YOUNG = "the young town", MILLIONS = "a city of millions", T1900 = "the town founded the 1900 way";

    static void research() throws Exception {
        int was = asserted;
        section(8, "Research");
        check("Research is ONE page, Policy > Research: the three tabs are gone from the area's pages", PolicyBench.pagesOf("Research").equals(List.of("Research")),
                PolicyBench.pagesOf("Research").toString());
        check("fixture: the young town is founded the default way: every discovery known, none in reach", !g.foundedUnfitted() && ResearchView.overview(g).inReach() == 0);
        fitsResearch(YOUNG);
        researchPage(YOUNG);
        oldNames(YOUNG);
        grow();
        fitsResearch(MILLIONS);
        researchPage(MILLIONS);
        oldNames(MILLIONS);
        foundResearch();
        check("fixture: the 1900 town is founded the 1900 way, so problems are in reach (" + ResearchView.overview(g).inReach() + ")", g.foundedUnfitted() && ResearchView.overview(g).inReach() > 0);
        fitsResearch(T1900);
        researchPage(T1900);
        oldNames(T1900);
        researchCaused();
        out.printf("  section 8: %d assertions%n", asserted - was);
    }

    /** The town the page is about when research has something to find: ResearchViewCheck's 1900 town, in a window of its own (the next section founds the young town again). */
    static void foundResearch() throws Exception {
        if (b != null) b.frame.shut();
        quietly(() -> {
            g = ResearchViewCheck.researchTown();
            GamePrefs prefs = GamePrefs.load(g.getGameFiles());
            prefs.setFullScreen(false);
            prefs.setConstructionOpen(false);
            prefs.save(g.getGameFiles());
            b = new PolicyBench(g);
        });
        grown = true;
        out.printf("the town founded the 1900 way at month %d, %d people%n", g.getMonth(), (long) g.getCohorts().total());
    }

    /** The page in the panel at both windows: nothing past its side, cut short or over other words. */
    static void fitsResearch(String city) throws Exception {
        for (String page : PolicyBench.pagesOf("Research")) fitsPanel(city, "Research", page);
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
    }

    /** Each old name of the area's pages lands on the one page, Policy > Research. */
    static void oldNames(String city) throws Exception {
        for (String old : new String[] {"Overview", "Funding", "Found"}) {
            b.openHub();
            String landed = land(() -> b.open("Research", old));
            List<String> crumbs = b.frame.crumbs();
            check(city + ", Research > " + old + ": the old name lands on the one page, Policy > Research", "Research/Research".equals(landed) && crumbs.equals(List.of("Policy", "Research")),
                    landed + " " + crumbs);
        }
        b.open("Research", "Research");
    }

    /** The card of a field on the page on show, or null where it is not drawn. */
    static PolicyBench.FieldCard cardOf(String field) throws Exception {
        return b.researchPage().fields().stream().filter(c -> c.field().equals(field)).findFirst().orElse(null);
    }

    /** What a field's problem touches as the page words it: research.json's text with a study's code left out. */
    static String touchesShown(Entry e) {
        return e.touches() == null ? "" : CODE_NOTE.matcher(e.touches().trim()).replaceAll("").trim();
    }

    /** The page as drawn against the model, the city as it stands: the alarm, the ways in, each field's problems and levers, the lanes. */
    static void researchPage(String city) throws Exception {
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        b.open("Research", "Research");
        ResearchView.Overview ov = ResearchView.overview(g);
        PolicyBench.ResearchPageView page = b.researchPage();
        List<String> words = b.words();
        boolean researching = g.foundedUnfitted();
        boolean nobody = ov.working() < .5;
        boolean hubRow = b.needs().stream().anyMatch(n -> "Research".equals(n.area()));
        out.printf("    %s: %s at research, %d problems in reach, rooms %s%n", city, Money.people(ov.working()), ov.inReach(),
                Arrays.stream(ResearchCatalog.Field.values()).map(f -> f.name().charAt(0) + "=" + ResearchView.funding(g, f).roomPosts()).toList());
        check(city + ": the alarm is on the page exactly when the model says nobody is at research (" + Money.people(ov.working()) + " at work), and so is the hub's row",
                page.alarm() == nobody && hubRow == nobody, "alarm " + page.alarm() + ", hub row " + hubRow + ", working " + ov.working());
        check(city + ": prose is one line at most: nothing on the page wraps", b.wrappedWords().isEmpty(), b.wrappedWords().toString());
        boolean prizeLines = page.fields().stream().anyMatch(f -> !f.levers().isEmpty());
        if (nobody) {
            List<String> ways = page.ways().stream().map(PolicyBench.Way::words).toList();
            PolicyBench.Way school = page.ways().stream().filter(w -> "Education".equals(w.words())).findFirst().orElse(null);
            String hub = b.needsLink("Research");
            check(city + ": the alarm offers a school - Build > Education, the door the hub's row has beside it (" + hub + ")",
                    school != null && hub != null && hub.equals("Education -> " + school.door()) && "Build/Education".equals(school.door()), ways + " " + hub);
            check(city + ": ...and a prize wherever a prize line is drawn (" + prizeLines + ")", prizeLines == ways.contains("Post a prize") && ways.size() == (prizeLines ? 2 : 1), ways.toString());
            String viaSchool = land(() -> b.press("Education"));
            PolicyBench.NeedView need = b.needs().stream().filter(n -> "Research".equals(n.area())).findFirst().orElse(null);
            check(city + ": pressing the alarm's \"Education\" opens Build (" + viaSchool + ")", viaSchool.startsWith("(") && !viaSchool.startsWith("(showPolicyMenu"), viaSchool);
            if (need != null && need.row()) {
                b.openHub();
                String viaHub = land(() -> b.press("Education"));
                check(city + ": ...where the hub's row (a crisis, so it has its button) goes (" + viaHub + ")", viaSchool.equals(viaHub), viaSchool + " against " + viaHub);
            }
            b.open("Research", "Research");
            if (prizeLines) {
                String viaPrize = land(() -> b.press("Post a prize"));
                check(city + ": pressing \"Post a prize\" stays on the page, at the prize line", "Research/Research".equals(viaPrize), viaPrize);
            }
        } else {
            check(city + ": no alarm, so no way in is offered", page.ways().isEmpty(), page.ways().toString());
        }
        List<String> order = Arrays.stream(ResearchCatalog.Field.values()).map(Enum::name).toList();
        if (researching) {
            check(city + ": a card for each of the four fields, in the model's order", page.fields().stream().map(PolicyBench.FieldCard::field).toList().equals(order),
                    page.fields().stream().map(PolicyBench.FieldCard::field).toList().toString());
        } else {
            check(city + ": founded the default way, nothing to find: no problem on the page and a card only where a lever is set",
                    page.fields().stream().allMatch(c -> c.problems().isEmpty()) && page.fields().size() <= order.size(), page.fields().toString());
        }
        for (ResearchView.FieldReach r : ov.fields()) {
            ResearchCatalog.Field f = r.field();
            ResearchView.Funding fu = ResearchView.funding(g, f);
            PolicyBench.FieldCard card = page.fields().stream().filter(c -> c.field().equals(f.name())).findFirst().orElse(null);
            String at = city + ", " + f + ": ";
            List<Entry> open = researching ? g.getResearch().openProblems(f, g.getMonth()) : List.of();
            boolean levers = r.inReach() > 0 || fu.grant() > 0 || fu.prize() > 0;
            if (card == null) {
                check(at + "a card is drawn", !researching && !levers);
                continue;
            }
            check(at + "its icon is " + FIELD_ICONS.get(f).substring(0, 12) + "...", FIELD_ICONS.get(f).equals(card.icon()), String.valueOf(card.icon()));
            check(at + "it says its schools (" + r.schoolsWords() + ") and how many are in reach (" + r.inReach() + ")", card.words().stream().anyMatch(s -> s.startsWith(r.schoolsWords()))
                    && card.words().contains(r.inReach() > 0 ? r.inReach() + " in reach" : "none in reach"), card.words().toString());
            List<String> codes = open.stream().map(Entry::code).toList();
            check(at + "its problems in reach are ResearchView's (" + r.inReach() + "): the model's open problems in order, no others",
                    r.inReach() == open.size() && card.problems().stream().map(PolicyBench.ProblemView::code).toList().equals(codes), card.problems().stream().map(PolicyBench.ProblemView::code).toList() + " against " + codes);
            boolean named = true;
            boolean arrived = true;
            for (Entry e : open) {
                PolicyBench.ProblemView row = card.problems().stream().filter(p -> p.code().equals(e.code())).findFirst().orElse(null);
                String touched = touchesShown(e);
                named &= row != null && row.words().contains(e.name()) && (touched.isEmpty() || row.words().contains(touched));
                ResearchView.Dates d = ResearchView.dates(g, e);
                arrived &= row != null && d.arrival() == e.worldMonth()
                        && row.words().contains(ResearchView.ARRIVAL_LABEL)
                        && row.words().contains(ResearchView.arrivalWords(d))
                        && row.tips().contains(ResearchView.datesInfo(d));
            }
            for (String t : r.touches()) named &= card.words().contains(CODE_NOTE.matcher(t).replaceAll("").trim());
            check(at + "each problem is named, and for what it touches (research.json's words), in its own row", named, card.problems().toString());
            check(at + "each problem shows its arrival (" + ResearchView.ARRIVAL_LABEL + " and its date on today's rule, the world's) and its (i) carries the three dates",
                    arrived, card.problems().toString());
            if (!levers) {
                check(at + "nothing in reach and nothing set: one row, no problem and no lever", card.levers().isEmpty() && card.problems().isEmpty());
                continue;
            }
            String prizeKey = "researchPrize:" + f.name(), grantKey = "researchGrant:" + f.name();
            check(at + "the prize and the grant are ONE line each, the prize first", card.levers().stream().map(PolicyBench.LeverLine::key).toList().equals(List.of(prizeKey, grantKey)),
                    card.levers().stream().map(PolicyBench.LeverLine::key).toList().toString());
            ResearchView.Dial gd = ResearchView.grantDial(fu), pd = ResearchView.prizeDial(fu);
            LeverView gl = b.lever(grantKey), pl = b.lever(prizeKey);
            check(at + "their dials are the model's: the grant from " + Money.money(gd.min()) + " to " + Money.money(gd.max()) + " at " + Money.money(fu.grant()) + ", the prize to "
                    + Money.money(pd.max()) + " at " + Money.money(fu.prize()), gl != null && pl != null && gl.min() == gd.min() && gl.max() == gd.max() && gl.step() == gd.step()
                    && gl.current() == fu.grant() && pl.min() == pd.min() && pl.max() == pd.max() && pl.step() == pd.step() && pl.current() == fu.prize(), gl + " " + pl);
            boolean hosted = fu.roomPosts() > 0;
            PolicyBench.LeverLine prize = card.levers().get(0), grant = card.levers().get(1);
            check(at + "the grant is " + (hosted ? "open (a school hosts the field: room for " + fu.roomPosts() + " posts)" : "shut (no school hosts the field)") + ", the prize never shut",
                    grant.shut() == !hosted && !prize.shut(), "grant shut " + grant.shut() + ", prize shut " + prize.shut() + ", room " + fu.roomPosts());
            boolean why = card.words().stream().anyMatch(s -> s.contains(SHUT_WHY));
            check(at + "a shut grant says why (" + SHUT_WHY + ") under it, an open one does not", why == !hosted, card.words().toString());
        }
        List<ResearchView.Discovery> timeline = ResearchView.timeline(g);
        List<String> lanes = new ArrayList<>();
        for (ResearchCatalog.Field f : ResearchCatalog.Field.values()) if (timeline.stream().anyMatch(d -> d.field() == f)) lanes.add(f.name());
        check(city + ": the timeline's lanes are exactly the fields with finds " + lanes, page.lanes().equals(lanes), page.lanes().toString());
        check(city + ": no code in the page's words", words.stream().noneMatch(w -> ANY_CODE.matcher(w).find()), words.stream().filter(w -> ANY_CODE.matcher(w).find()).toList().toString());
    }

    /**
     * CAUSED, both sides, on the town founded the 1900 way (its founding faculty host engineering and medicine, no school hosts business or law): a grant set in a field no
     * school hosts is drawn shut with its why, and a school built for the field opens the same line; nobody at research and the alarm up, then a grant on engineering's
     * room and months played and somebody is at work - the alarm gone, and the hub's row with it; a find in a field that had none draws its lane, and taking it away takes it.
     */
    static void researchCaused() throws Exception {
        ResearchCatalog.Field business = ResearchCatalog.Field.BUSINESS, engineering = ResearchCatalog.Field.ENGINEERING;
        ResearchView.Overview none = ResearchView.overview(g);
        List<Boolean> hosted = Arrays.stream(ResearchCatalog.Field.values()).map(f -> ResearchView.funding(g, f).roomPosts() > 0).toList();
        check("fixture: the 1900 town has nobody at research (" + Money.people(none.working()) + ") and fields hosted and not " + hosted, none.working() < .5 && hosted.contains(true) && !hosted.get(2));
        check("the alarm is up on the 1900 town, and the hub's row with it", b.researchPage().alarm() && b.needs().stream().anyMatch(n -> "Research".equals(n.area())));
        Research research = g.getResearch();
        double[] wages = g.getPopulationManager().getWagesPerType().clone();
        change(() -> research.setGrant(business, 2.5 * Research.postCost(business, wages)));
        b.open("Research", "Research");
        PolicyBench.FieldCard shut = cardOf("BUSINESS");
        check("CAUSED: a business grant is set where no school hosts the field (room " + ResearchView.funding(g, business).roomPosts() + "): its line is drawn, shut, with its why",
                shut != null && shut.levers().size() == 2 && shut.levers().get(1).shut() && shut.words().stream().anyMatch(s -> s.contains(SHUT_WHY)), String.valueOf(shut));
        researchPage("the 1900 town with a business grant and no school");
        quietly(() -> change(() -> {
            g.buildStack(g.getBuildingManager().getTemplateByName("Business School"), 1, true);
            MaterialsCheck.handWorkers(g);
        }));
        b.open("Research", "Research");
        PolicyBench.FieldCard open = cardOf("BUSINESS");
        check("CAUSED: a Business School stands (room for " + ResearchView.funding(g, business).roomPosts() + " posts): the same grant line is open and says no why",
                ResearchView.funding(g, business).roomPosts() > 0 && open != null && open.levers().size() == 2 && !open.levers().get(1).shut()
                        && open.words().stream().noneMatch(s -> s.contains(SHUT_WHY)), String.valueOf(open));
        researchPage("the 1900 town with a business grant and a Business School");
        change(() -> research.setGrant(engineering, 2.5 * Research.postCost(engineering, wages)));
        for (int i = 0; i < 3; i++) {
            quietly(() -> change(() -> MaterialsCheck.handWorkers(g)));
            month();
        }
        ResearchView.Overview some = ResearchView.overview(g);
        out.printf("    the grants have been in force three months: %s at research, engineering %s%n", Money.people(some.working()), Money.people(some.fields().get(0).working()));
        check("fixture: somebody is at work on a problem now (" + Money.people(some.working()) + "), so the model has no research row", some.working() >= .5);
        researchPage("the 1900 town with researchers at work");
        Map<String, Integer> kept = Map.copyOf(research.foundHere());
        check("fixture: no find in medicine yet, so no lane for it", ResearchView.timeline(g).stream().noneMatch(d -> d.field() == ResearchCatalog.Field.MEDICINE));
        change(() -> ResearchViewCheck.setFinds(g, Map.of(MEDICINE_FIND, g.getMonth() - 1)));
        check("fixture: the find stands (" + ResearchView.timeline(g).stream().filter(d -> d.field() == ResearchCatalog.Field.MEDICINE).count() + " in medicine)",
                ResearchView.timeline(g).stream().anyMatch(d -> d.field() == ResearchCatalog.Field.MEDICINE));
        researchPage("the 1900 town with a find in medicine");
        check("the medicine lane is drawn now", b.researchPage().lanes().contains("MEDICINE"), b.researchPage().lanes().toString());
        change(() -> ResearchViewCheck.setFinds(g, kept));
        researchPage("the 1900 town with the find taken away");
        check("...and gone with it", !b.researchPage().lanes().contains("MEDICINE"), b.researchPage().lanes().toString());
        // Section 10's tray on Research, here where the 1900 town has a grant open to stage (TXS1-T).
        trayOn("Research, the 1900 town", "Research", "Research", false, SMALLEST);
    }

    /* ===== 10. the staged tray in the panel (TXS1-T) ===== */

    /** The width a wide sheet narrower than the tray's row gives it (REV-TXS1-T: an 800 px sheet left 208 px for a 245 px chip). */
    static final double NARROW_TRAY = 800;

    /**
     * One change staged on each page whose dials batch - Taxes, Transfers > Schools and a zone's page of the Land office's Zoning here,
     * Research at section 8's end, where the 1900 town has a grant to stage - in the panel at the laptop's window (trayOn), Taxes laid
     * wide, and every sector's property rate staged on Who pays, in the panel and wide in a sheet too narrow for the row.
     * Jerus's shot (2026-12-13): one change waiting in the panel widened the page 32 px - the tabs and Apply cut at the edge, STAGED shrunk
     * to "...", THE BUDGET's words over the chip.
     */
    static void trays() throws Exception {
        int was = asserted;
        section(10, "the staged tray in the panel");
        if (g.getZoning().zones().isEmpty()) change(() -> g.setZone(Sectors.RETAIL, Zoning.Size.SHARE, .02, 1));
        List<Zoning.Zone> zones = g.getZoning().zones();
        check("fixture: the town has a zone (" + zones.size() + "), so the Land office's Zoning has a zone's page with dials", !zones.isEmpty());
        long began = System.nanoTime();
        trayOn("Taxes", "Taxes", null, true, WINDOWS[1]);
        trayOn("Taxes", "Taxes", null, true, SMALLEST);
        trayOn("Transfers > Schools", "Transfers", "Schools", false, SMALLEST);
        if (!zones.isEmpty()) trayOn("Zoning, a zone's page", "Zoning", PolicyBench.zonePage(zones.get(0).sector()), false, SMALLEST);
        trayOfMany();
        b.frame.size(WINDOWS[0][0], WINDOWS[0][1]);
        b.openHub();
        out.printf("  section 10: %d assertions in %.1f s%n", asserted - was, (System.nanoTime() - began) / 1e9);
    }

    /**
     * One change staged on the page, in the panel at a window and, `wideToo`, laid wide: the tray lists it, and trayAsserts. The wide form
     * is one code path whatever the page (Pieces.TrayPane), so Taxes alone is laid wide, at the laptop's window and the smallest; the
     * other pages in the panel at the smallest, whose panel is as wide and shorter.
     */
    static void trayOn(String name, String area, String page, boolean wideToo, double[] window) throws Exception {
        b.frame.size(window[0], window[1]);
        for (boolean wide : wideToo ? new boolean[] {false, true} : new boolean[] {false}) {
            b.open(area, page);
            if (wide) b.frame.pathButton("Wide");
            String mode = b.frame.mode(), key = stageOne();
            List<String> tray = b.trayWords();
            String where = name + " at " + (int) window[0] + "x" + (int) window[1] + (wide ? ", laid wide" : ", in the panel");
            check(where + ": one change staged (" + key + "), and the tray lists it", key != null && tray.size() == 1 && (wide ? "wide" : "panel").equals(mode), mode + " " + tray);
            if (wide) {
                double[] w = b.trayWidths();
                check(where + ": fixture: the tray is as wide as its row needs (" + (w == null ? "no tray" : Math.round(w[0]) + " of " + Math.round(w[1])) + ")",
                        w != null && w[0] >= w[1]);
            }
            trayAsserts(where, !wide);
            if (wide) b.frame.pathButton("Back to the panel");
        }
    }

    /**
     * The tray as it stands: nothing of it or of its page column past either side (PolicyBench.trayFaults), none of its words cut short,
     * no two of its parts - words, (i)s, chips, bars, buttons - over each other; THE BUDGET between the changes and the buttons and both
     * buttons inside the window (trayOrder); and its form, stacked or its row.
     */
    static void trayAsserts(String where, boolean stacked) throws Exception {
        List<String> f = b.trayFaults(), order = b.trayOrder();
        Boolean form = b.trayStacked();
        check(where + ": ...nothing of the tray or its page column past either side, no word of it cut short, no part of it over another",
                f.isEmpty(), f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
        check(where + ": ...THE BUDGET between the changes and the buttons, and Apply and Discard inside the window", order.isEmpty(), order.toString());
        check(where + ": ...the tray " + (stacked ? "stacked: the changes, the budget, then Apply and Discard side by side" : "its row: the budget and the buttons beside the changes"),
                form != null && form == stacked, String.valueOf(form));
    }

    /**
     * Every sector's property rate staged a step on Who pays > Property, in the panel at the laptop's window: the tray shows the newest
     * Pieces.TRAY_CHIPS_SHOWN and one chip for the earlier ones, and THE BUDGET, Apply and Discard stay in the window (REV-TXS1-T: 25 of
     * them took 13 rows of chips and put Apply under an 864 px window).
     */
    static void trayOfMany() throws Exception {
        b.frame.size(SMALLEST[0], SMALLEST[1]);
        b.open("Taxes", "Property");
        java.util.Map<String, Double> all = new java.util.LinkedHashMap<>();
        for (String key : b.leverKeys()) {
            if (!key.startsWith("prop:")) continue;
            LeverView l = b.lever(key);
            all.put(key, l.current() + l.step() <= l.max() + 1e-12 ? l.current() + l.step() : l.current() - l.step());
        }
        b.stageAll(all);
        int staged = all.size();
        List<String> chips = b.trayChips();
        int earlier = staged - Pieces.TRAY_CHIPS_SHOWN;
        String where = "Who pays > Property with every sector's rate staged, at " + (int) SMALLEST[0] + "x" + (int) SMALLEST[1];
        check(where + ": fixture: more staged (" + staged + ") than the tray shows (" + Pieces.TRAY_CHIPS_SHOWN + "), each in the tray's list",
                earlier > 0 && b.trayWords().size() == staged, b.trayWords().size() + " listed");
        check(where + ": ...the tray shows the newest " + Pieces.TRAY_CHIPS_SHOWN + " and \"+" + earlier + " earlier\" first",
                chips.size() == Pieces.TRAY_CHIPS_SHOWN + 1 && chips.get(0).equals("+" + earlier + " earlier"), chips.toString());
        trayAsserts(where, true);
        trayFold(where, all);
        // The same pile laid wide in a sheet too narrow for the row (REV-TXS1-T delta 2: only one change was tried at 800 px), the one
        // the fold's × took out staged again, so all of them are (delta 3): the press of Wide draws it.
        b.stageQuiet(all);
        b.frame.pathButton("Wide");
        double[] w = b.trayGiven(NARROW_TRAY);
        int now = b.trayWords().size(), folded = now - Pieces.TRAY_CHIPS_SHOWN;
        String wide = "Who pays > Property with " + now + " staged, laid wide, its tray given " + (int) NARROW_TRAY + " px";
        chips = b.trayChips();
        check(wide + ": fixture: the sheet wide and the tray narrower than its row needs (" + (w == null ? "no tray" : Math.round(w[0]) + " of " + Math.round(w[1])) + ")",
                "wide".equals(b.frame.mode()) && w != null && w[0] < w[1] && now == staged, b.frame.mode() + ", " + now + " of " + staged + " staged");
        check(wide + ": ...the newest " + Pieces.TRAY_CHIPS_SHOWN + " and \"+" + folded + " earlier\" first",
                chips.size() == Pieces.TRAY_CHIPS_SHOWN + 1 && chips.get(0).equals(Pieces.earlierWords(folded, false)), chips.toString());
        trayAsserts(wide, true);
        check(wide + ": ...the fold opened, with each earlier change", b.pressEarlier() && b.trayFold().size() == folded, b.trayFold().toString());
        trayAsserts(wide + ", the fold open", true);
        b.pressEarlier();
        b.frame.pathButton("Back to the panel");
    }

    /**
     * The earlier changes' fold (REV-TXS1-T delta 2), on the pile staged: pressed, it opens on each of them in the order moved, the tray
     * as trayAsserts has it with Apply in the window; scrolled to its foot, its last change stays in view through the clock's redraw, after
     * which the chip's tooltip still names each folded change, and through a change above it taken out by its own ×, which leaves the
     * others staged and the fold open (REV-TXS1-T delta 3: a fold the press built was replaced by the next draw and jumped back to its
     * top); pressed again, the fold shuts.
     */
    static void trayFold(String where, Map<String, Double> all) throws Exception {
        List<String> words = trayWordsAsChips();
        int earlier = words.size() - Pieces.TRAY_CHIPS_SHOWN;
        Map.Entry<String, Double> first = all.entrySet().iterator().next();
        boolean opened = b.pressEarlier();
        List<String> fold = b.trayFold(), chips = b.trayChips();
        check(where + ": ...\"+" + earlier + " earlier\" pressed opens the fold on each earlier change in the order moved, the chip saying \""
                        + Pieces.earlierWords(earlier, true) + "\"",
                opened && fold.equals(words.subList(0, earlier)) && !chips.isEmpty() && chips.get(0).equals(Pieces.earlierWords(earlier, true)), fold + " " + chips);
        trayAsserts(where + ", the fold open", true);
        String low = words.get(earlier - 1), top = words.get(0);
        boolean scrolled = b.scrollFold(1);
        List<String> seen = b.trayFoldInView();
        check(where + ": ...fixture: the fold scrolled to its foot, its last change in view and its first out of it",
                scrolled && seen.contains(low) && !seen.contains(top), scrolled + " " + seen);
        b.stageAt(first.getKey(), first.getValue());
        String tip = b.trayEarlierTip(), want = "Also staged:\n" + String.join("\n", words.subList(0, earlier));
        check(where + ": ...after a draw that keeps the chip, its tooltip still names each of the " + earlier + " earlier changes", want.equals(tip), String.valueOf(tip));
        seen = b.trayFoldInView();
        check(where + ": ...through the redraw after, the fold stays where it was scrolled, its last change in view", seen.contains(low) && !seen.contains(top), seen.toString());
        String out = words.get(2);
        int had = b.stagedValues().size();
        boolean taken = b.removeTrayChip(out);
        List<String> left = trayWordsAsChips(), after = b.trayFold(), newest = b.trayChips();
        check(where + ": ...the third earlier change taken out by its own × in the fold: it alone leaves the set, the newest " + Pieces.TRAY_CHIPS_SHOWN
                        + " as they were, and the fold open on the other " + (earlier - 1),
                taken && left.size() == words.size() - 1 && !left.contains(out) && b.stagedValues().size() == had - 1
                        && after.equals(left.subList(0, earlier - 1)) && newest.subList(1, newest.size()).equals(chips.subList(1, chips.size())),
                taken + " " + left.size() + " " + after.size() + " " + newest);
        seen = b.trayFoldInView();
        check(where + ": ...and the fold stays where it was scrolled, its last change in view", seen.contains(low) && !seen.contains(top), seen.toString());
        boolean shut = b.pressEarlier();
        check(where + ": ...pressed again, the fold shuts and the chip says \"" + Pieces.earlierWords(earlier - 1, false) + "\"",
                shut && b.trayFold().isEmpty() && b.trayChips().get(0).equals(Pieces.earlierWords(earlier - 1, false)), b.trayChips().toString());
    }

    /** The tray's list of changes as its chips' words read (the bench's chip words, quotes aside). */
    static List<String> trayWordsAsChips() throws Exception {
        return b.trayWords().stream().map(s -> s.replace("\"", "").strip()).toList();
    }

    /** The page's first dial with room for a step, staged a step up (down at its top); its key, or null with no such dial. */
    static String stageOne() throws Exception {
        for (String key : b.leverKeys()) {
            LeverView l = b.lever(key);
            if (l == null || !(l.step() > 0)) continue;
            double to = l.current() + l.step() <= l.max() + 1e-12 ? l.current() + l.step() : l.current() - l.step();
            if (to < l.min() - 1e-12) continue;
            b.stageAt(key, to);
            return key;
        }
        return null;
    }
}
