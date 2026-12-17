package ham.citybuildersim;

import com.google.gson.JsonElement;
import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.OpeningBench;
import ham.citybuildersim.ui.SteadyBench;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * The opening policies hold: a founding offers its promises before the first month on one page by whom, every figure on it
 * the one preview of everything staged, a promise set there is the policy screen's and stands from the first month, and
 * starting as it stands is the founding as it was (ui/OpeningPolicies).
 *
 * WHY (FO2, 2026-11-30). Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up
 * some policies before game start ... the pmayer can just click and set or just skip and done". The popup stands between
 * two screens no harness opened, over a city that has been founded and not yet opened, and the dials it draws belong to
 * another screen: a staged value left by the last city, or one applied twice, would be a promise nobody made.
 *
 * WHAT THIS HAS TO PROVE, in the real window from its main menu (ui.OpeningBench):
 *
 *   1. IT COMES UP ON THE FOUNDING, from Found's button and from Enter, over a city at its founding month: the clock
 *      holds under it, P opens no menu over it, and the Enter that founded the city starts nothing while it is held.
 *
 *   2. ITS CONTROLS ARE THE POLICY SCREEN'S: the page is four rows by whom (seniors, the out of work, the hungry, sectors)
 *      and no tabs; each dial is one control on its Lever's ends, step and reading with today's value ticked, and those
 *      words are the ones its card on the PROMISES page says; every sector has its chip; no dial and no sector stands
 *      set, and nothing on the page has an Apply.
 *
 *   3. SET AND START: five dials stepped and a sector protected are staged and on nothing yet, each a change in the
 *      accent and a chip that takes it out; "Start the city" puts them on the city, in force in the first month and on
 *      the policy screen; and the city is, save for save to two months on, the one whose player set the same on the
 *      PROMISES pages by the cards' own buttons.
 *
 *   4. "START AS IT STANDS", by its button, by Esc, and "Start the city" with nothing set, after dials were moved and taken
 *      back out: the city is, save for save to two months on, the one newGame() founds, with no promise and nothing in
 *      its decision log.
 *
 *   5. NOTHING OF THE LAST CITY: founded from a city with promises in force, a sector protected and a dial staged and
 *      never applied, the popup shows the new city's founding, and Start on it untouched promises nothing.
 *
 *   6. A CITY STARTED WITH PROMISES SAVES BEFORE THE FIRST PRESS and plays on from the save to the bit (SaveFileCheck's
 *      two cities side by side, HBS1), as it does from the promises set any other way.
 *
 *   8. BEFORE THE FIRST MONTH (EIF1) nobody lives here and no wage is paid, and its cards say so: EI's insured maximum is
 *      the one today's unskilled wage makes it, never "$0 a month"; a card whose figures come off the wages says there is no
 *      payroll, the pension that there is no senior, EI that there is no claimant, and the cover is of no pension paid. The
 *      same words on the Policy tab; from the first month struck each reads the month's own, as it did.
 *
 *   7. IT FITS AND HOLDS STILL at 1,536 x 864 and 1,920 x 1,080: the panel inside the window, the page whole with nothing
 *      cut, past its side or over other words, an unchanged redraw moving and making nothing, the kept draw as one made
 *      new, and the panel and its buttons where they were whatever is staged.
 *
 *   9. ONE PREVIEW OF EVERYTHING STAGED (UX23, Checks to settle 1): on a city with a payroll and seniors, with both pension
 *      dials staged the head's three figures and every figure of every row are PolicyPreview's reading of the policy with
 *      every staged dial together, against the policy as it stands; never a dial's own move alone. On the four tabs that
 *      this page replaced, one card said the treasury pays $0 and the other $176 where together it is $104, and the cover
 *      "no pension paid" where it is 41%.
 */
public final class OpeningPoliciesCheck {

    static int fails = 0;
    private static final PrintStream out = System.out;

    /** The five dials: their card, their PROMISES page, their step, how many times this presses +, how the card's own button starts. */
    record Dial(String key, String card, String page, double step, int presses, String set, java.util.function.ToDoubleFunction<TaxPolicy> now) {
        double want() { return step * presses; }
        /** A value as this dial's card reads it: to two places for the two rates a quarter point and a twentieth move, to none for the rest. */
        String reads(double v) { return step < .01 ? Money.pct2(v) : OpeningBench.pct0(v); }
    }

    static final List<Dial> DIALS = List.of(
            new Dial("contrib", "WHAT WORKERS PAY IN", "Pensions", .0025, 2, "Set contributions", TaxPolicy::getContributionRate),
            new Dial("pension", "WHAT SENIORS RECEIVE", "Pensions", .01, 3, "Set", TaxPolicy::getPensionReplacement),
            new Dial("eiPremium", "WHAT WORKERS PAY FOR EI", "Out of work", .0005, 3, "Set", TaxPolicy::getEiPremiumRate),
            new Dial("eiBenefit", "WHAT EI REPLACES", "Out of work", .01, 2, "Set EI", TaxPolicy::getEiBenefitRate),
            new Dial("foodAssistance", "FOOD ASSISTANCE", "Food", .05, 2, "Set food assistance", TaxPolicy::getFoodAssistance));

    /** The rows of the page by whom, in the order drawn. */
    static final List<String> ROWS = List.of("Seniors", "The out of work", "The hungry", "Sectors");

    /** The sector protected. */
    static final String PROTECTED = Sectors.RETAIL;

    /** How long the clock is left running under the popup (ms): a month at its ordinary speed and more. */
    static final int CLOCK_MS = 6000;

    private OpeningPoliciesCheck() { }

    public static void main(String[] args) throws Exception {
        // Drawn in software: a window a case, each with its map, is more textures than a laptop's card holds.
        if (System.getProperty("prism.order") == null) System.setProperty("prism.order", "sw");
        String cannot = OpeningBench.startJavaFx();
        if (cannot != null) {
            out.println("OpeningPoliciesCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            out.println("FAIL: " + t);
            fails++;
        }
        out.println(fails == 0 ? "OpeningPoliciesCheck: all OK" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static void run() throws Exception {
        comesUp();
        controls();
        setAndStart();
        skip();
        lastCity();
        saved();
        beforeTheFirstMonth();
        stillAndFits();
        onePreview();
    }

    /* ----- 1 ----- */

    static void comesUp() throws Exception {
        out.println("--- 1. the popup comes up on the founding, and holds the city ---");
        Game g = game("up");
        OpeningBench b = bench(g, 1920, 1080);
        quietly(() -> { b.openFoundingScreen("Ashford"); return null; });
        check("the founding screen is up", b.screen().equals(OpeningBench.foundingScreen()));
        List<String> foundingWords = b.words();
        check("the founding screen offers no equipment selector", foundingWords.contains("Found the city")
                && !foundingWords.contains("YOUR CITY'S EQUIPMENT") && !foundingWords.contains("All fitted"));
        quietly(() -> { b.press("Found the city"); return null; });
        check("Found's button founds the city and the popup is up", b.screen().equals(OpeningBench.popup()) && g.getMonth() == Game.FOUNDING_MONTH);
        check("the player's Found button founds a 1900 city", g.foundedUnfitted());
        check("...over the window, a game menu: no rail, no clock", b.onMenu());
        b.key(KeyCode.P);
        check("P opens no menu over it", b.screen().equals(OpeningBench.popup()));
        b.clock(true);
        Thread.sleep(CLOCK_MS);
        b.clock(false);
        check("the clock, running, plays no month under it in " + CLOCK_MS / 1000 + " s", g.getMonth() == Game.FOUNDING_MONTH);
        b.press("Start as it stands");
        check("Start as it stands opens the city on its map", b.screen().equals(OpeningBench.mapScreen()) && g.getMonth() == Game.FOUNDING_MONTH);

        quietly(() -> { b.openFoundingScreen("Ashford"); return null; });
        quietly(() -> { b.keyDown(KeyCode.ENTER); return null; });
        check("Enter founds the city and the popup is up", b.screen().equals(OpeningBench.popup()));
        check("the player's Enter key founds a 1900 city", g.foundedUnfitted());
        b.keyDown(KeyCode.ENTER);
        b.keyDown(KeyCode.ENTER);
        check("...and held, its repeats start nothing", b.screen().equals(OpeningBench.popup()));
        b.keyUp(KeyCode.ENTER);
        check("...nor does letting it go", b.screen().equals(OpeningBench.popup()));
        b.key(KeyCode.ENTER);
        check("Enter again starts the city, on its map", b.screen().equals(OpeningBench.mapScreen()));
        b.close();
    }

    /* ----- 2 ----- */

    static void controls() throws Exception {
        out.println("--- 2. its controls are the policy screen's own ---");
        Game g = game("controls");
        OpeningBench b = bench(g, 1920, 1080);
        found(b, Founding.defaults());
        check("one page, by whom: " + b.popupRows(), b.popupRows().equals(ROWS));
        check("...and no tab: none of the four pages' names is on it", b.words().stream().noneMatch(w -> List.of("Pensions", "Out of work", "Food", "Subsidies").contains(w)), b.words().toString());
        for (String row : ROWS) check(row + ": its row has words of its own (" + b.row(row).size() + ")", b.row(row).size() > 6);
        check("its dials are the five of the PROMISES pages: " + OpeningBench.popupDials(), OpeningBench.popupDials().equals(DIALS.stream().map(Dial::key).toList()));
        List<String> ends = new ArrayList<>();
        for (Dial d : DIALS) {
            OpeningBench.DialView v = b.dialView(d.key());
            List<String> w = b.dial(d.key());
            ends.add(v.readMin() + " to " + v.readMax() + "   ·   one step is " + v.readStep());
            check(d.card() + ": one control on the Lever's ends and step, " + ends.get(ends.size() - 1), w.stream().anyMatch(x -> x.startsWith(ends.get(ends.size() - 1))) && v.step() == d.step() && v.min() == 0, w.toString());
            check(d.card() + ": reading " + v.readCurrent() + ", the thumb and today's tick at " + v.current() + ", nothing staged, nothing in the accent",
                    v.readShown().equals(v.readCurrent()) && v.readCurrent().equals(d.reads(d.now().applyAsDouble(policy(g)))) && v.thumb() == v.current() && v.tick() == v.current()
                            && v.tone().equals("plain") && w.contains("today"), v + " " + w);
        }
        b.more();
        List<String> ticked = new ArrayList<>();
        for (Sector s : g.getSectors().all()) if (b.tick(s) != 0) ticked.add(s.label());
        check("every sector (" + g.getSectors().all().size() + ") has its chip, drawn with its tick whether it is chosen or not, none protected " + ticked, ticked.isEmpty());
        check("nothing is staged", b.staged().isEmpty() && b.stagedKeys() == 0);
        check("nothing on the page offers an Apply of its own", !b.hasAction("Set") && !b.hasAction("Leave it") && !b.hasAction("Protect it"));
        b.press("Start as it stands");
        for (int i = 0; i < DIALS.size(); i++) {
            Dial d = DIALS.get(i);
            String line = ends.get(i);
            b.promises(d.page());
            List<String> page = b.card(d.card());
            check(d.card() + ": the PROMISES page's own card says the same ends and step, word for word", page.stream().anyMatch(w -> w.startsWith(line)), page.toString());
        }
        b.close();
    }

    /* ----- 3 ----- */

    static void setAndStart() throws Exception {
        out.println("--- 3. promises set, and the city started ---");
        Game g = game("set");
        OpeningBench b = bench(g, 1920, 1080);
        found(b, Founding.defaults());
        setOnThePopup(b, g);
        check("six changes are staged: " + b.staged(), b.staged().size() == DIALS.size() + 1);
        check("moved, nothing on the page offers an Apply", !b.hasAction("Set") && !b.hasAction("Leave it") && !b.hasAction("Protect it"));
        for (Dial d : DIALS) {
            OpeningBench.DialView v = b.dialView(d.key());
            check(d.card() + ": its thumb and reading are the staged " + d.reads(d.want()) + " in the accent, today's tick and value where they were",
                    v.readShown().equals(d.reads(d.want())) && Math.abs(v.thumb() - d.want()) < 1e-12 && v.tone().equals("accent") && v.tick() == 0 && v.current() == 0, v.toString());
            check(d.card() + ": its change is a chip: " + b.staged(), b.staged().stream().anyMatch(w -> w.endsWith("→ " + d.reads(d.want()))));
        }
        check("nothing has reached the city yet", nothingPromised(g) && g.getDecisions().size() == 0);
        b.more();
        b.more();
        check("the sectors unfolded and folded, they are staged still", b.staged().size() == DIALS.size() + 1);
        b.press("Start the city");
        check("Start opens the city on its map, at its founding month", b.screen().equals(OpeningBench.mapScreen()) && g.getMonth() == Game.FOUNDING_MONTH);
        check("nothing is left staged", b.stagedKeys() == 0);
        for (Dial d : DIALS) close(d.card() + " is on the city", d.now().applyAsDouble(policy(g)), d.want());
        check("the sector is protected, and it alone", onlyProtected(g));

        // The same, on the PROMISES pages by the cards' own buttons, over a founding skipped.
        Game other = game("page");
        OpeningBench p = bench(other, 1920, 1080);
        found(p, Founding.defaults());
        p.press("Start as it stands");
        for (Dial d : DIALS) {
            p.promises(d.page());
            p.step(d.card(), "+", d.presses());
            p.action(d.set());
        }
        p.promises("Subsidies");
        p.toggle(sector(other, PROTECTED));
        for (Dial d : DIALS) check(d.card() + ": the PROMISES page's own button sets what Start set, to the bit",
                d.now().applyAsDouble(policy(other)) == d.now().applyAsDouble(policy(g)), d.now().applyAsDouble(policy(other)) + " against " + d.now().applyAsDouble(policy(g)));
        sameCity("the city started with promises, and the one given them on the PROMISES pages", g, other);

        quietly(() -> { b.month(); return null; });
        quietly(() -> { p.month(); return null; });
        for (Dial d : DIALS) close(d.card() + " stands after the first month", d.now().applyAsDouble(policy(g)), d.want());
        double paid = g.getEconomyManager().getPensionsPaid();
        check(String.format("the first month paid its seniors the pension promised: $%.2f among %d people", paid * 1000, g.getPopulationManager().getPopulation()),
                paid > 0 && policy(g).pensionPerSenior() > 0, "paid " + paid);
        check("the sector is protected after the first month", onlyProtected(g));
        sameCity("...and so after the first month", g, other);
        for (Dial d : DIALS) {
            b.promises(d.page());
            p.promises(d.page());
            List<String> mine = b.card(d.card()), theirs = p.card(d.card());
            check(d.card() + ": the policy screen reads what Start set", mine.equals(theirs) && mine.stream().anyMatch(w -> w.startsWith(reads(d))), mine + " against " + theirs);
        }
        b.promises("Subsidies");
        check("...and the sector protected there", b.card(sector(g, PROTECTED).label()).contains("Stop protecting"));
        quietly(() -> { b.month(); return null; });
        quietly(() -> { p.month(); return null; });
        check(String.format("the second, its first payroll, took the pension contribution and the EI premium: $%.2f and $%.2f",
                g.getEconomyManager().getContributions() * 1000, g.getEconomyManager().getEiPremiums() * 1000),
                g.getEconomyManager().getContributions() > 0 && g.getEconomyManager().getEiPremiums() > 0);
        sameCity("...and after the second", g, other);
        b.close();
        p.close();
    }

    /** A dial's value as its card reads it. */
    static String reads(Dial d) {
        return d.step() < .01 ? String.format("%.2f%%", d.want() * 100) : String.format("%.0f%%", d.want() * 100);
    }

    static void setOnThePopup(OpeningBench b, Game g) throws Exception {
        for (Dial d : DIALS) b.dialStep(d.key(), "+", d.presses());
        b.protect(sector(g, PROTECTED));
    }

    /* ----- 4 ----- */

    static void skip() throws Exception {
        out.println("--- 4. skipped: the founding as it was ---");
        for (String how : new String[] {"Start as it stands pressed at once", "Esc, after dials were moved", "Start as it stands, after dials were moved", "Start with everything taken back out", "Enter with nothing set"}) {
            for (Founding f : how.startsWith("Esc") ? List.of(Founding.defaults(), Founding.defaults().withUnfitted(true).withGold(true)) : List.of(Founding.defaults())) {
                String which = how + (f.isUnfitted() ? ", 1900 on gold" : "");
                Game plain = game("plain");
                quietly(() -> { plain.newGame(f); return null; });
                Game g = game("skip");
                OpeningBench b = bench(g, 1920, 1080);
                found(b, f);
                switch (how) {
                    case "Start as it stands pressed at once" -> b.press("Start as it stands");
                    case "Esc, after dials were moved" -> { setOnThePopup(b, g); b.key(KeyCode.ESCAPE); }
                    case "Start as it stands, after dials were moved" -> { setOnThePopup(b, g); b.press("Start as it stands"); }
                    case "Start with everything taken back out" -> {
                        setOnThePopup(b, g);
                        b.protect(sector(g, PROTECTED));
                        for (String s : b.staged()) b.takeOut(s);
                        check(which + ": nothing is staged", b.staged().isEmpty() && b.stagedKeys() == 0);
                        b.press("Start the city");
                    }
                    default -> b.key(KeyCode.ENTER);
                }
                check(which + ": the city opens on its map", b.screen().equals(OpeningBench.mapScreen()));
                check(which + ": no promise, nothing staged, nothing decided", nothingPromised(g) && b.stagedKeys() == 0 && g.getDecisions().size() == 0);
                sameCity(which + ": the city and newGame()'s", g, plain);
                for (int m = 1; m <= 2; m++) {
                    quietly(() -> { b.month(); return null; });
                    quietly(() -> { plain.toggleNextMonth(); return null; });
                    sameCity(which + ": ...and " + m + " on", g, plain);
                }
                b.close();
            }
        }
    }

    /* ----- 5 ----- */

    static void lastCity() throws Exception {
        out.println("--- 5. nothing of the last city ---");
        Game g = game("last");
        OpeningBench b = bench(g, 1920, 1080);
        found(b, Founding.defaults());
        setOnThePopup(b, g);
        b.press("Start the city");
        quietly(() -> { for (int i = 0; i < 12; i++) b.month(); return null; });
        b.promises("Pensions");
        b.step("WHAT SENIORS RECEIVE", "+", 2);
        check("fixture: a year in, the last city's promises are in force and a dial is staged, unapplied", !nothingPromised(g) && b.stagedKeys() == 1);
        found(b, Founding.defaults());
        check("the popup is up on the new city, nothing staged", b.screen().equals(OpeningBench.popup()) && b.staged().isEmpty() && b.stagedKeys() == 0);
        for (Dial d : DIALS) {
            OpeningBench.DialView v = b.dialView(d.key());
            check(d.card() + " reads nothing promised", v.readShown().equals(d.reads(0)) && v.thumb() == 0 && v.tone().equals("plain"), v.toString());
        }
        b.more();
        List<String> ticked = new ArrayList<>();
        for (Sector s : g.getSectors().all()) if (b.tick(s) != 0) ticked.add(s.label());
        check("no sector reads protected", ticked.isEmpty(), ticked.toString());
        b.press("Start the city");
        check("started untouched, the new city promises nothing", nothingPromised(g) && g.getDecisions().size() == 0);
        b.close();
    }

    /* ----- 8 ----- */

    /** Whether a card's words hold one that starts with this. */
    static boolean says(List<String> card, String starts) { return card.stream().anyMatch(w -> w.startsWith(starts)); }

    /** The words of a founded city's card that stand on a figure no month may have struck, on the popup or on the Policy tab. */
    static void standsOn(String where, OpeningBench b, Game g, String card) throws Exception {
        EconomyManager em = g.getEconomyManager();
        Unemployment u = g.getUnemployment();
        List<String> w = b.card(card);
        boolean paid = em.getWageBill() > 0;
        switch (card) {
            case "WHAT WORKERS PAY IN", "WHAT WORKERS PAY FOR EI" -> check(where + ", " + card + ": its figures stand against " + (paid ? "last month's payroll" : "no payroll, and it says so"),
                    says(w, "Against last month's payroll.") == paid && says(w, OpeningBench.noPayroll()) == !paid, w.toString());
            case "WHAT SENIORS RECEIVE" -> check(where + ", " + card + ": against " + (em.getSeniors() > 0 ? "today's seniors" : "no senior, and it says so"),
                    says(w, "Against today's number of seniors.") == em.getSeniors() > 0 && says(w, "No senior lives here yet") == !(em.getSeniors() > 0), w.toString());
            case "WHAT EI REPLACES" -> {
                boolean struck = u.getInsuredCap() > 0;
                double cap = struck ? u.getInsuredCap() : Unemployment.insuredCapAt(g.getUnskilledWage());
                String line = "Of the wage a claimant lost, up to the insured maximum of " + Money.moneyFull(cap) + " a month" + (struck ? "." : " at today's unskilled wage.");
                check(where + ", " + card + ": \"" + line + "\"", cap > 0 && w.contains(line), w.toString());
                check(where + ", " + card + ": against " + (u.onEi() > 0 ? "today's claimants" : "no claimant, and it says so"),
                        says(w, "Against today's claimants.") == u.onEi() > 0 && says(w, "Nobody is on EI") == !(u.onEi() > 0), w.toString());
            }
            default -> { }
        }
        if (card.equals("WHAT WORKERS PAY IN")) {
            boolean drawn = em.pensionsPaidUnder(policy(g)) > 0;
            check(where + ", " + card + ": \"Covered\" is " + (drawn ? "a share" : "of no pension paid, not 100%"), w.contains("no pension paid") == !drawn && (drawn || !w.contains("100%")), w.toString());
            double[] bars = b.covered();
            check(where + ", " + card + ": ...and its bars are " + (drawn ? "drawn to it" : "empty"), bars != null && (drawn ? bars[0] == PolicyPreview.pensionCoverageUnder(g, policy(g)) : bars[0] == 0 && bars[1] == 0),
                    java.util.Arrays.toString(bars));
        }
    }

    /** Whether a row's words hold one that has this in it. */
    static boolean mentions(List<String> row, String text) { return row.stream().anyMatch(w -> w.contains(text)); }

    /** The words of a founded city's opening page that stand on a figure no month may have struck: what each row stands against, and the insured maximum, as the Policy tab's cards say them. */
    static void standsOnPage(String where, OpeningBench b, Game g) throws Exception {
        EconomyManager em = g.getEconomyManager();
        Unemployment u = g.getUnemployment();
        boolean paid = em.getWageBill() > 0, struck = u.getInsuredCap() > 0;
        List<String> seniors = b.row("Seniors"), work = b.row("The out of work");
        for (List<String> w : List.of(seniors, work)) {
            check(where + ": its figures stand against " + (paid ? "last month's payroll" : "no payroll, and it says so"),
                    mentions(w, "Against last month's payroll.") == paid && mentions(w, OpeningBench.noPayroll()) == !paid, w.toString());
        }
        check(where + ": Seniors stands against " + (em.getSeniors() > 0 ? "today's seniors" : "no senior, and it says so"),
                mentions(seniors, "Against today's number of seniors.") == em.getSeniors() > 0 && mentions(seniors, "No senior lives here yet") == !(em.getSeniors() > 0), seniors.toString());
        double cap = struck ? u.getInsuredCap() : Unemployment.insuredCapAt(g.getUnskilledWage());
        String line = "up to the insured maximum of " + Money.moneyFull(cap) + " a month" + (struck ? "" : " at today's unskilled wage");
        check(where + ": The out of work says \"" + line + "\"", cap > 0 && mentions(work, line), work.toString());
        check(where + ": The out of work stands against " + (u.onEi() > 0 ? "today's claimants" : "no claimant, and it says so"),
                mentions(work, "Against today's claimants.") == u.onEi() > 0 && mentions(work, "Nobody is on EI") == !(u.onEi() > 0), work.toString());
        boolean drawn = em.pensionsPaidUnder(policy(g)) > 0;
        check(where + ": \"covered\" is " + (drawn ? "a share" : "of no pension paid, not 100%"), seniors.contains("of no pension paid") == !drawn && (drawn || !seniors.contains("100%")), seniors.toString());
    }

    static void beforeTheFirstMonth() throws Exception {
        out.println("--- 8. before the first month ---");
        for (boolean unfitted : new boolean[] {false, true}) {
            String city = unfitted ? "the 1900 city" : "the city";
            Game g = game(unfitted ? "first1900" : "first");
            OpeningBench b = bench(g, 1920, 1080);
            found(b, Founding.defaults().withUnfitted(unfitted));
            EconomyManager em = g.getEconomyManager();
            Unemployment u = g.getUnemployment();
            check("fixture: " + city + " has no month behind it, nobody in it, no wage paid and no insured maximum struck", g.getMonth() == Game.FOUNDING_MONTH && em.getWageBill() == 0
                    && em.getSeniors() == 0 && u.onEi() == 0 && u.getInsuredCap() == 0 && g.getUnskilledWage() > 0);
            standsOnPage(city + " on the opening policies", b, g);
            b.press("Start as it stands");
            for (Dial d : DIALS) {
                b.promises(d.page());
                standsOn(city + " on the Policy tab", b, g, d.card());
            }
            b.promises("Out of work");
            check(city + " on the Policy tab: EI's cover card is insured to the same figure, at today's unskilled wage", b.says("Insured to, at today's unskilled wage")
                    && b.says(Money.moneyFull(Unemployment.insuredCapAt(g.getUnskilledWage())) + " a month"));
            b.promises("Health");
            check(city + " on the Policy tab: the health premium's card says there is no payroll either", b.says(OpeningBench.noPayroll()) && !b.says("Against this month's payroll."));
            // ...with a pension promised and a contribution, months on: each card turns to the month's own figure in the month that strikes it.
            policy(g).setContributionRate(.0595);
            policy(g).setPensionReplacement(.45);
            policy(g).setEiBenefitRate(Unemployment.DEFAULT_BENEFIT_RATE);
            boolean noWage = false, wage = false, pension = false;
            for (int m = 0; m < 6; m++) {
                quietly(() -> { b.month(); return null; });
                check(city + ", month " + g.getMonth() + ": the month's insured maximum is the rule's at its unskilled wage", u.getInsuredCap() > 0
                        && Math.abs(u.getInsuredCap() / Unemployment.insuredCapAt(g.getUnskilledWage()) - 1) < 1e-9, u.getInsuredCap() + " " + Unemployment.insuredCapAt(g.getUnskilledWage()));
                noWage |= em.getWageBill() <= 0;
                wage |= em.getWageBill() > 0;
                pension |= em.pensionsPaidUnder(policy(g)) > 0;
                for (Dial d : DIALS) {
                    b.promises(d.page());
                    standsOn(city + ", month " + g.getMonth(), b, g, d.card());
                }
                b.promises("Health");
                check(city + ", month " + g.getMonth() + ": the health premium's card, against " + (em.getWageBill() > 0 ? "this month's payroll" : "none"),
                        b.says(OpeningBench.noPayroll()) == !(em.getWageBill() > 0) && b.says("Against this month's payroll.") == em.getWageBill() > 0);
            }
            check("fixture: " + city + "'s months had one with no wage paid, one with a payroll and one with a pension to pay", noWage && wage && pension);
            b.close();
        }
    }

    /* ----- 6 ----- */

    static void saved() throws Exception {
        out.println("--- 6. saved before the first press, it plays on from the save to the bit ---");
        Path root = TempDirs.create("openingpolicies");
        int before = SaveFileCheck.fails;
        for (boolean used : new boolean[] {false, true}) {
            Game live = game("save");
            OpeningBench b = bench(live, 1920, 1080);
            found(b, Founding.defaults());
            setOnThePopup(b, live);
            b.press("Start the city");
            b.close();
            Game twin = new Game(new GameFiles(root.resolve("twin" + used), root.resolve("no-legacy")));
            if (used) quietly(() -> { twin.newGame(Founding.defaults()); twin.simulateMonths(12); return null; });
            SaveFileCheck.handPlaysOn("opening-policies" + (used ? "-used" : ""), live, twin, true);
            for (Dial d : DIALS) close(d.card() + " came back from the save, two months on", d.now().applyAsDouble(policy(twin)), d.want());
            check("...and the sector protected", onlyProtected(twin));
        }
        fails += SaveFileCheck.fails - before;
    }

    /* ----- 7 ----- */

    static void stillAndFits() throws Exception {
        out.println("--- 7. it fits and holds still ---");
        for (int[] size : new int[][] {{1536, 864}, {1920, 1080}}) {
            String at = size[0] + " x " + size[1];
            Game g = game("fit");
            OpeningBench b = bench(g, size[0], size[1]);
            found(b, Founding.defaults());
            double[] rest = b.panelBox(), start = b.buttonBox("Start the city"), stands = b.buttonBox("Start as it stands");
            check(at + ": the panel is " + (int) OpeningBench.panelWidth() + " wide, inside the window", Math.abs(rest[2] - OpeningBench.panelWidth()) < .5 && inside(rest, size),
                    java.util.Arrays.toString(rest));
            check(at + ": \"Start as it stands\" and \"Start the city\" stand inside it", in(start, rest) && in(stands, rest) && stands[0] + stands[2] <= start[0]);
            for (boolean set : new boolean[] {false, true}) {
                if (set) setOnThePopup(b, g);
                String how = at + (set ? ", promises staged" : ", nothing staged");
                SteadyBench.Shape a = b.shape();
                List<String> kept = b.drawn();
                b.redraw();
                SteadyBench.Diff d = SteadyBench.compare(a, b.shape());
                check(how + ": an unchanged redraw moves nothing and makes nothing",
                        d.moved.isEmpty() && d.made.isEmpty() && d.lost.isEmpty() && d.scrolled.isEmpty(),
                        SteadyBench.Diff.few(d.moved) + SteadyBench.Diff.few(d.made) + SteadyBench.Diff.few(d.lost));
                b.redrawNew();
                List<String> fresh = b.drawn();
                check(how + ": the kept draw is the one made new", kept.equals(fresh), firstOff(kept, fresh));
                check(how + ": its four rows stand whole, nothing to scroll", b.scrollRoom() < 1, b.scrollRoom() + " px over");
                check(how + ": nothing is cut short, past the panel's side or over other words", b.faults().isEmpty(), b.faults().toString());
                check(how + ": the panel and its buttons stand where they did", same(b.panelBox(), rest) && same(b.buttonBox("Start the city"), start)
                        && same(b.buttonBox("Start as it stands"), stands), java.util.Arrays.toString(b.panelBox()) + " against " + java.util.Arrays.toString(rest));
            }
            check(at + ": a redraw takes nothing off the popup's layer and puts nothing on it", b.layerChanges() == 0, b.layerChanges() + " changes");
            // The sectors unfolded: the page stays inside the window, and a sector protected down the list leaves it where it was.
            b.more();
            check(at + ": every sector unfolded, the panel stays inside the window", inside(b.panelBox(), size) && same(b.panelBox(), rest), java.util.Arrays.toString(b.panelBox()));
            double place = b.scrollTo(.6);
            b.protect(sector(g, Sectors.OIL));
            check(at + ": a sector protected down the list leaves the page at its pixel", Math.abs(b.place() - place) < 1, place + " then " + b.place());
            check(at + ": the sectors protected are one chip", b.staged().size() == DIALS.size() + 1 && b.staged().get(DIALS.size()).equals("2 sectors protected"), b.staged().toString());
            check(at + ": unfolded, nothing is cut short, past the panel's side or over other words", b.faults().isEmpty(), b.faults().toString());
            b.close();
        }
    }

    /* ----- 9 ----- */

    /** What a page's figure says, by its label: "$176" when it stands, "$0 \u2192 $104" once it has moved. */
    static String said(List<String> words, String label) {
        int i = words.indexOf(label);
        if (i < 0 || i + 1 >= words.size()) return null;
        return i + 3 < words.size() && words.get(i + 2).equals("\u2192") ? words.get(i + 1) + " \u2192 " + words.get(i + 3) : words.get(i + 1);
    }

    /** What a figure is to say: the one figure, or as it stands and then as staged. */
    static String shows(String now, String staged) { return now.equals(staged) ? now : now + " \u2192 " + staged; }

    /** A city with a payroll and seniors, the popup opened over it, the pension at its top and the contribution at two fifths of what that costs. */
    static OpeningBench withBothPensionDialsStaged(Game g) throws Exception {
        OpeningBench b = bench(g, 1920, 1080);
        found(b, Founding.defaults());
        b.press("Start as it stands");
        EconomyManager em = g.getEconomyManager();
        for (int m = 0; m < 24 && !(em.getWageBill() > 0 && pensionAtTop(g) > 0); m++) quietly(() -> { b.month(); return null; });
        check("fixture: a city of " + g.getMonth() + " months has a wage bill " + String.format("$%.0f", em.getWageBill() * 1000) + " and a pension to pay at its top "
                + String.format("$%.0f", pensionAtTop(g) * 1000), em.getWageBill() > 0 && pensionAtTop(g) > 0);
        b.reopen();
        stageBoth(b, g);
        return b;
    }

    /** The pension at its top and the contribution at the step nearest two fifths of what that pension costs, staged. */
    static void stageBoth(OpeningBench b, Game g) throws Exception {
        double k = Math.max(1, Math.round(.4 * pensionAtTop(g) / g.getEconomyManager().contributionsAt(1) / DIALS.get(0).step()));
        b.stage("pension", TaxPolicy.MAX_REPLACEMENT);
        b.stage("contrib", k * DIALS.get(0).step());
        b.redraw();
    }

    /** What the pension would cost at its top replacement. */
    static double pensionAtTop(Game g) {
        TaxPolicy top = policy(g).copy();
        top.setPensionReplacement(TaxPolicy.MAX_REPLACEMENT);
        return g.getEconomyManager().pensionsPaidUnder(top);
    }

    static double[] dialsOf(TaxPolicy p) {
        return DIALS.stream().mapToDouble(d -> d.now().applyAsDouble(p)).toArray();
    }

    static void onePreview() throws Exception {
        out.println("--- 9. one preview of everything staged ---");
        Game g = game("one");
        OpeningBench b = withBothPensionDialsStaged(g);
        EconomyManager em = g.getEconomyManager();
        Unemployment u = g.getUnemployment();
        TaxPolicy now = policy(g), together = b.stagedPolicy();
        double gap = PolicyPreview.pensionGapUnder(g, together), cover = PolicyPreview.pensionCoverageUnder(g, together);
        TaxPolicy contribAlone = now.copy(), pensionAlone = now.copy();
        contribAlone.setContributionRate(together.getContributionRate());
        pensionAlone.setPensionReplacement(together.getPensionReplacement());
        check("fixture: both dials are staged (" + b.staged() + ") and together cost the treasury " + OpeningBench.amount(gap) + ", what neither does alone: "
                + OpeningBench.amount(PolicyPreview.pensionGapUnder(g, contribAlone)) + " and " + OpeningBench.amount(PolicyPreview.pensionGapUnder(g, pensionAlone)),
                b.stagedKeys() == 2 && !OpeningBench.amount(gap).equals(OpeningBench.amount(PolicyPreview.pensionGapUnder(g, contribAlone)))
                        && !OpeningBench.amount(gap).equals(OpeningBench.amount(PolicyPreview.pensionGapUnder(g, pensionAlone))));
        check("fixture: ...and the contributions cover " + OpeningBench.pct0(cover) + " together, of no pension paid and 0% alone",
                cover > 0 && cover < 1 && PolicyPreview.pensionCoverageUnder(g, contribAlone) == 1 && em.pensionsPaidUnder(contribAlone) == 0);

        // The head: the staged dials together, through the one preview, against the city as it stands.
        List<String> head = b.head();
        check("the head: out of the treasury a month, " + shows(OpeningBench.amount(PolicyPreview.promisesCostUnder(g, now)), OpeningBench.amount(PolicyPreview.promisesCostUnder(g, together))),
                shows(OpeningBench.amount(PolicyPreview.promisesCostUnder(g, now)), OpeningBench.amount(PolicyPreview.promisesCostUnder(g, together))).equals(said(head, "OUT OF THE TREASURY, A MONTH")), head.toString());
        check("the head: raised for them, " + shows(OpeningBench.amount(PolicyPreview.promisesRaisedUnder(g, now)), OpeningBench.amount(PolicyPreview.promisesRaisedUnder(g, together))),
                shows(OpeningBench.amount(PolicyPreview.promisesRaisedUnder(g, now)), OpeningBench.amount(PolicyPreview.promisesRaisedUnder(g, together))).equals(said(head, "RAISED FOR THEM")), head.toString());
        check("the head: what a payslip loses, " + shows(OpeningBench.pct2(now.payslipShare(null)), OpeningBench.pct2(together.payslipShare(null))),
                shows(OpeningBench.pct2(now.payslipShare(null)), OpeningBench.pct2(together.payslipShare(null))).equals(said(head, "A PAYSLIP LOSES")), head.toString());

        // Every figure of Seniors: the one policy with both dials on it.
        List<String> seniors = b.row("Seniors");
        String[][] expect = {
            {"each senior gets", shows(Money.moneyFull(now.pensionPerSenior()), Money.moneyFull(together.pensionPerSenior()))},
            {"paid", shows(OpeningBench.amount(em.pensionsPaidUnder(now)), OpeningBench.amount(em.pensionsPaidUnder(together)))},
            {"collected", shows(OpeningBench.amount(em.contributionsAt(now.getContributionRate())), OpeningBench.amount(em.contributionsAt(together.getContributionRate())))},
            {"covered", shows("of no pension paid", OpeningBench.pct0(cover))},
            {"the treasury pays", shows(OpeningBench.amount(PolicyPreview.pensionGapUnder(g, now)), OpeningBench.amount(gap))}};
        for (String[] e : expect) check("Seniors: " + e[0] + " " + e[1], e[1].equals(said(seniors, e[0])), seniors.toString());
        check("...and the contribution and the pension are one preview: the treasury pays " + OpeningBench.amount(gap) + ", and the head's treasury is that sum with EI and food",
                OpeningBench.amount(PolicyPreview.promisesCostUnder(g, together)).equals(OpeningBench.amount(gap + Math.max(0, u.benefitsAt(together.getEiBenefitRate()) - em.premiumAt(together.getEiPremiumRate()))
                        + PolicyPreview.foodAssistanceAt(g, together.getFoodAssistance()))));

        // Each dial: one control, its step the Lever's.
        for (Dial d : DIALS) {
            OpeningBench.DialView v = b.dialView(d.key());
            check(d.card() + ": its step reads the Lever's, " + v.readStep() + ", and so does its ends line", v.readStep().equals(d.reads(d.step()))
                    && b.dial(d.key()).stream().anyMatch(w -> w.contains("one step is " + v.readStep() + " ") || w.endsWith("one step is " + v.readStep())), b.dial(d.key()).toString());
        }

        // A chip takes its change out, and the head follows the dials left.
        String chip = b.staged().get(0);
        b.takeOut(chip);
        check("the chip \"" + chip + "\" takes its change out: " + b.staged(), b.staged().size() == 1 && b.stagedKeys() == 1 && !b.staged().contains(chip));
        TaxPolicy left = b.stagedPolicy();
        check("...and the head follows the one dial left, the treasury " + OpeningBench.amount(PolicyPreview.promisesCostUnder(g, left)),
                shows(OpeningBench.amount(PolicyPreview.promisesCostUnder(g, now)), OpeningBench.amount(PolicyPreview.promisesCostUnder(g, left))).equals(said(b.head(), "OUT OF THE TREASURY, A MONTH")), b.head().toString());
        stageBoth(b, g);

        // Start as it stands leaves the policy as it was; Start the city puts every staged dial on, together.
        double[] before = dialsOf(now);
        int decided = g.getDecisions().size();
        b.press("Start as it stands");
        check("\"Start as it stands\" starts the city with the policy unchanged and nothing staged", java.util.Arrays.equals(before, dialsOf(policy(g))) && b.stagedKeys() == 0
                && g.getDecisions().size() == decided && b.screen().equals(OpeningBench.mapScreen()));
        b.reopen();
        stageBoth(b, g);
        b.press("Start the city");
        check("\"Start the city\" starts it with every staged dial applied, the pension " + OpeningBench.pct0(together.getPensionReplacement()) + " and the contribution " + OpeningBench.pct2(together.getContributionRate()),
                policy(g).getPensionReplacement() == together.getPensionReplacement() && policy(g).getContributionRate() == together.getContributionRate()
                        && policy(g).getEiPremiumRate() == now.getEiPremiumRate() && b.stagedKeys() == 0 && b.screen().equals(OpeningBench.mapScreen()));
        check("...and the city's own reading of it is the preview's: the treasury pays " + OpeningBench.amount(gap),
                OpeningBench.amount(PolicyPreview.pensionGapUnder(g, policy(g))).equals(OpeningBench.amount(gap)));
        b.close();
    }

    /* ----- the fixtures ----- */

    static Game game(String label) { return new Game(GameFiles.scratch("opening-" + label)); }

    static OpeningBench bench(Game g, double w, double h) throws Exception {
        GamePrefs prefs = GamePrefs.load(g.getGameFiles());
        prefs.setFullScreen(false);
        prefs.save(g.getGameFiles());
        return quietly(() -> new OpeningBench(g, w, h));
    }

    static void found(OpeningBench b, Founding f) throws Exception {
        quietly(() -> { b.found(f); return null; });
    }

    static TaxPolicy policy(Game g) { return g.getEconomyManager().getTaxPolicy(); }

    static Sector sector(Game g, String key) { return g.getSectors().byKey(key); }

    static boolean nothingPromised(Game g) {
        for (Dial d : DIALS) if (d.now().applyAsDouble(policy(g)) != 0) return false;
        return g.getSectors().all().stream().noneMatch(g::isAutoSubsidised);
    }

    static boolean onlyProtected(Game g) {
        return g.getSectors().all().stream().allMatch(s -> g.isAutoSubsidised(s) == s.key().equals(PROTECTED));
    }

    static boolean inside(double[] box, int[] size) {
        return box[0] >= 0 && box[1] >= 0 && box[0] + box[2] <= size[0] + .5 && box[1] + box[3] <= size[1] + .5;
    }

    static boolean in(double[] box, double[] of) {
        return box[0] >= of[0] && box[1] >= of[1] && box[0] + box[2] <= of[0] + of[2] && box[1] + box[3] <= of[1] + of[3];
    }

    static boolean same(double[] a, double[] b) {
        for (int i = 0; i < 4; i++) if (Math.abs(a[i] - b[i]) > .5) return false;
        return true;
    }

    static String firstOff(List<String> a, List<String> b) {
        for (int i = 0; i < Math.min(a.size(), b.size()); i++) if (!a.get(i).equals(b.get(i))) return a.get(i) + " against " + b.get(i);
        return a.size() + " nodes against " + b.size();
    }

    /** Independent foundings' saves, apart from their identities and each write's metadata. */
    static void sameCity(String label, Game one, Game two) throws Exception {
        JsonElement a = SaveFileCheck.handSave(one), b = SaveFileCheck.handSave(two);
        List<String> off = SaveFileCheck.jsonDiff(a.getAsJsonObject(), b.getAsJsonObject(), Set.of("savedAt", "slotName", "mapStamp", "savePairToken", "cityId", "timelineId"));
        check(label + " are the same save, at month " + one.getMonth(), off.isEmpty() && one.getMonth() == two.getMonth(), off.toString());
    }

    static <T> T quietly(Callable<T> c) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            return c.call();
        } finally {
            System.setOut(real);
        }
    }

    static void close(String label, double actual, double expected) {
        check(String.format("%s: %s", label, actual), Math.abs(actual - expected) < 1e-12, "wanted " + expected);
    }

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-110s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }
}
