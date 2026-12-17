package ham.citybuildersim.ui;

import ham.citybuildersim.CityCalendar;
import ham.citybuildersim.DecisionLog;
import ham.citybuildersim.Denomination;
import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.EquipmentFit;
import ham.citybuildersim.Game;
import ham.citybuildersim.Research;
import ham.citybuildersim.ResearchCatalog.Entry;
import ham.citybuildersim.ResearchCatalog.Field;
import ham.citybuildersim.ResearchView;
import ham.citybuildersim.ResearchView.Discovery;
import ham.citybuildersim.ResearchView.Source;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import static ham.citybuildersim.ui.Money.money;
import static ham.citybuildersim.ui.Money.people;
import static ham.citybuildersim.ui.Money.signedTight;
import static ham.citybuildersim.ui.Money.unitPrice;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * Policy > Research (R5; redrawn for the panel by UX23, mockup 7): the fifth Policy area, ONE page where there were three (Overview, Funding and Found).
 *
 * WHAT IT HOLDS, top to bottom. Three figures (the problems in reach, who is at work on them and what it costs a month, what was found here). The ALARM, up
 * exactly when PolicyScreen.needs()' research row is (nobody at work on a problem in any field: nobodyAtResearch()), offers both ways in: a school (Build's
 * education, the hub's own door) and a prize (the first prize line below). Then field by field, each with its icon: the problems in reach, each named and said
 * for what it touches (research.json's words), and the prize and the grant of the field, one line each with its dial - the grant shut, greyed with its
 * reason under it, until a school hosts the field (ResearchView.Funding.roomPosts(), the test the old Funding page made). Then what the city knows: the
 * timeline, a lane for each field that has a find, and one line of what is in use. A field with nothing in reach is one row.
 *
 * Every figure is ResearchView's, Research's or ResearchCatalog's: nothing here adds up a thing the model has not already. In a city founded the default way
 * (every discovery known from the start, R3 call 2) there is nothing to find, and the page says so in one quiet card.
 *
 * DRAWN KEPT (KP6's way): PolicyScreen's pool serves the page, each part is a scope, each field and each problem a scope keyed by what it shows, so a
 * discovery that arrives hands nobody's node to a neighbour. The dials are Policy's Ladders (ladderOf()): staged through its set and tray, Apply the
 * player's. The timeline is a pane that PLACES its children when it is laid out and not when it is drawn (Timeline): where a dot stands, how many dots stack
 * and how tall a row is all depend on the width the pane is given, which a draw does not know, and a page drawn kept and the same page built new must agree
 * to the pixel at the width they are laid out at.
 *
 * GONE with the three pages: the found-here list, the recipes in use, the equipment fitted and the four charts of the Found page (the mockup keeps one line
 * of them, inUse()), the by-school list of the Overview and the Funding cards' preview rows; the old names land on the page (PolicyScreen.homeOf).
 */
final class ResearchScreen {

    private final PolicyScreen policy;
    private final UserInterface ui;

    ResearchScreen(PolicyScreen policy, UserInterface ui) {
        this.policy = policy;
        this.ui = ui;
    }

    /* =====================================================================
       THE PAGES
       ===================================================================== */

    /** The area's one page (UX23, mockup 7), where a door to the area lands and where each of the three old names (Overview, Funding, Found) is taken (PolicyScreen.homeOf). */
    static final String HOME = "Research";

    /** ...the area's pages: the one (a strip of one tab draws no tabs, and the panel draws none). */
    static final String[] PAGES = {HOME};

    /** ...and its icon. */
    static final String[] PAGE_ICONS = {Icons.FLASK};

    /** The area's (i). */
    static final String AREA_INFO = "What could be found here, field by field: the problems in reach of the city's researchers, named for what each would "
            + "unlock, and the prize and the grant of each field - a grant pays posts at the schools that host the field, a prize is paid only on a find "
            + "and brings Research Labs to a problem worth their while - and what the city knows: every discovery on one timeline by field, a hollow dot "
            + "from abroad, a filled one found here.";

    /** The page's one section's (i): the problems, then the two levers. */
    static final String FIELDS_INFO = "Each field's problems in reach - the discoveries its researchers could make now, each named for what it touches - "
            + "then the prize and the grant of the field. A field with nothing in reach is one row. ";

    /**
     * What the page's nodes carry in their properties, for the bench that reads the page as the player sees it (PolicyBench.researchPage()): a field's card its
     * field, a problem's row its code, a lever's line its key, the alarm itself, a way in its door ("Build/Education", or "prize"), a timeline lane its field.
     */
    static final String FIELD_OF = "research.field", PROBLEM_OF = "research.problem", LEVER_OF = "research.lever", ALARM_OF = "research.alarm",
            WAY_OF = "research.way", LANE_OF = "research.lane";

    /** The way in the alarm's school pill takes: Build's education, the door the hub's research row has beside it (PolicyScreen.needs()). */
    static final PolicyScreen.Door SCHOOL_DOOR = new PolicyScreen.Door(PolicyScreen.BUILD, BuildAdvice.EDUCATION);

    /** The least a person at work is: the test PolicyScreen.needs() makes for its research row, and the page's alarm with it (nobody is at work on a problem in any field). */
    static boolean nobodyAtResearch(ResearchView.Overview ov) {
        return ov.working() < .5;
    }

    /** Whether a field draws the prize and the grant: a problem is in its reach, or one of them is set (a lever that is set stays where it can be taken back). */
    static boolean drawsLevers(ResearchView.FieldReach r, ResearchView.Funding fu) {
        return r.inReach() > 0 || fu.grant() > 0 || fu.prize() > 0;
    }

    /** "the prize's line of the first field that has one": where the alarm's "Post a prize" scrolls to (set at every draw). */
    private Node prizeLine;

    /** The page: the figures, the alarm when nobody is at research, each field's problems and levers, and what the city knows. */
    void page(VBox page) {
        Game g = ui.game;
        ResearchView.Overview ov = ResearchView.overview(g);
        boolean researching = g.foundedUnfitted();
        Map<Field, ResearchView.Funding> funding = new EnumMap<>(Field.class);
        boolean room = false, levers = false;
        for (ResearchView.FieldReach r : ov.fields()) {
            ResearchView.Funding fu = ResearchView.funding(g, r.field());
            funding.put(r.field(), fu);
            room |= fu.roomPosts() > 0;
            levers |= drawsLevers(r, fu);
        }
        prizeLine = null;
        page.getChildren().add(Kept.scope("figures", () -> figures(ov)));
        if (nobodyAtResearch(ov)) {
            final boolean hosted = room, drawn = levers;
            page.getChildren().add(Kept.scope("alarm", () -> alarm(ov, hosted, drawn)));
        }
        if (!researching) page.getChildren().add(Kept.scope("default", () -> defaultCard(ov)));
        boolean any = false;
        for (ResearchView.FieldReach r : ov.fields()) any |= researching || drawsLevers(r, funding.get(r.field()));
        if (any) page.getChildren().add(Kept.scope("fields head", () -> sectionHead("WHAT COULD BE FOUND HERE", FIELDS_INFO + GRANT_INFO + " " + PRIZE_INFO,
                PolicyScreen.quiet("by field · a prize is paid only on a find"))));
        for (ResearchView.FieldReach r : ov.fields()) {
            ResearchView.Funding fu = funding.get(r.field());
            if (researching || drawsLevers(r, fu)) page.getChildren().add(Kept.scope("field:" + r.field(), () -> fieldCard(r, fu, researching)));
        }
        if (researching) {
            List<Discovery> timeline = ResearchView.timeline(g);
            page.getChildren().add(Kept.scope("known head", () -> sectionHead("WHAT THE CITY KNOWS", TIMELINE_INFO,
                    PolicyScreen.quiet("hollow: from abroad · filled: found here"))));
            if (timeline.isEmpty()) {
                page.getChildren().add(Kept.scope("known none", () -> PolicyScreen.muted("Nothing found here and nothing come from abroad yet.")));
            } else {
                page.getChildren().add(Kept.scope("timeline", () -> timelineCard(timeline)));
            }
            page.getChildren().add(Kept.scope("to come", () -> PolicyScreen.muted(ResearchView.stillToCome(g)
                    + " more arrive on history's date, or sooner if the city's own researchers get there first.")));
            page.getChildren().add(Kept.scope("in use", this::inUse));
        }
    }

    /** The three figures on top: the problems in reach, who is at work on them and what it costs a month, what was found here and what came from abroad. */
    HBox figures(ResearchView.Overview ov) {
        return PolicyScreen.statRow(
                Kept.scope("reach", () -> PolicyScreen.stat("IN REACH", String.valueOf(ov.inReach()), Palette.TEXT_HEAD, ov.inReach() == 1 ? "problem" : "problems")),
                Kept.scope("working", () -> PolicyScreen.stat("AT WORK ON THEM", people(ov.working()), Palette.TEXT_HEAD,
                        (Math.round(ov.working()) == 1 ? "researcher" : "researchers") + " · " + money(ov.researchBill()) + " a month")),
                Kept.scope("found", () -> PolicyScreen.stat("FOUND HERE", String.valueOf(ov.foundHere()), Palette.TEXT_HEAD, ov.fromAbroad() + " from abroad")));
    }

    /**
     * The alarm, up exactly when PolicyScreen.needs()' research row is (nobodyAtResearch): the problems in reach and nobody on them (red, as the hub's row is, where
     * there are some; amber where there are none), and the two ways in - a school (Build's education, the hub's own door) and a prize (the first prize line
     * on the page, where a field has one).
     */
    HBox alarm(ResearchView.Overview ov, boolean hosted, boolean levers) {
        boolean reach = ov.inReach() > 0;
        String tone = reach ? Palette.BAD : Palette.WARN;
        Label big = PolicyScreen.figure(reach ? String.valueOf(ov.inReach()) : people(ov.working()), Palette.SIZE_LEAD, tone);
        Label what = PolicyScreen.words(reach ? (ov.inReach() == 1 ? "problem in reach, nobody on it" : "problems in reach, nobody on them")
                : "researchers at work, nothing in reach", Palette.SIZE_BODY + 1, Palette.TEXT_HEAD);
        HBox said = Kept.row(Palette.GAP, big, what);
        said.setAlignment(Pos.BASELINE_LEFT);
        Label why = PolicyScreen.muted(hosted ? "nobody is funded: a grant posts researchers, a prize brings labs"
                : "no school hosts research: a grant buys nothing, a prize brings labs");
        HBox ways = Kept.row(6);
        ways.getChildren().add(Kept.scope("school", () -> {
            HBox pill = doorPill("A school", Icons.SCHOOLHOUSE, Palette.BUILDING, () -> policy.go(SCHOOL_DOOR));
            pill.getProperties().put(WAY_OF, SCHOOL_DOOR.area() + "/" + SCHOOL_DOOR.page());
            return pill;
        }));
        if (levers) {
            ways.getChildren().add(Kept.scope("prize", () -> {
                HBox pill = doorPill("Post a prize", Icons.COIN, Palette.MONEY, () -> scrollTo(prizeLine));
                pill.getProperties().put(WAY_OF, "prize");
                return pill;
            }));
        }
        VBox text = Kept.column(4, said, why, ways);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = Kept.row(10, Kept.scope("icon", () -> iconSquare(Icons.FLASK, tone, 30, 16)), text);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        row.getProperties().put(ALARM_OF, Boolean.TRUE);
        row.setStyle("-fx-padding: 8 12 8 12; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + " " + Palette.EDGE + " "
                + Palette.EDGE + " " + tone + "; -fx-border-width: 1 1 1 3;");
        return row;
    }

    /** The page's scroller put where this node stands, near its top (a door to a part of the page). */
    private static void scrollTo(Node node) {
        if (node == null) return;
        javafx.scene.control.ScrollPane scroller = null;
        for (Node n = node; n != null && scroller == null; n = n.getParent()) if (n instanceof javafx.scene.control.ScrollPane s) scroller = s;
        if (scroller == null || scroller.getContent() == null) return;
        Node content = scroller.getContent();
        double top = content.sceneToLocal(node.localToScene(node.getBoundsInLocal())).getMinY();
        double run = content.getLayoutBounds().getHeight() - scroller.getViewportBounds().getHeight();
        if (run > 0) scroller.setVvalue(Math.max(0, Math.min(1, (top - 8) / run)));
    }

    /** What a city founded the default way says: nothing is in reach and nothing is found, and a grant's posts, if one is set, have nothing to work on. */
    VBox defaultCard(ResearchView.Overview ov) {
        // One line each (the long account of how many were known goes to the card's (i)): prose under a figure is one line at most.
        VBox card = PolicyScreen.card(
                PolicyScreen.cardHead(Icons.FLASK, Palette.DISCOVERY, "NOTHING TO RESEARCH", "This city was " + ResearchView.foundedKnowingWords(ui.game)
                        + ", so no problem is in reach and nothing is found here. A grant still buys research posts, but their researchers have nothing "
                        + "to work on: this page fills in a city founded the 1900 way.", null),
                PolicyScreen.words("Every discovery is known from the start: nothing is in reach, nothing is found here.", Palette.SIZE_BODY + 1, Palette.TEXT_LABEL),
                PolicyScreen.muted("A grant still buys posts, with nothing for them to work on."));
        // ...the posts claimed only where a grant bought some (R3b's review): a University with no grant gives its faculty's own research, which costs nothing.
        if (ov.researchers() > 0) {
            card.getChildren().add(Kept.scope("posts", () -> PolicyScreen.muted(ov.posts() > 0
                    ? researchersWords(ov.researchers()) + " at work, " + people(ov.idle()) + " idle · the " + ov.posts() + (ov.posts() == 1 ? " post costs " : " posts cost ")
                            + money(ov.researchBill()) + " a month"
                    : researchersWords(ov.researchers()) + " at work, " + people(ov.idle()) + " idle · the schools' own staff, at no cost")));
        }
        return card;
    }

    /** "412 researchers" - and "1 researcher". */
    static String researchersWords(double n) {
        return Math.round(n) == 1 ? "1 researcher" : people(n) + " researchers";
    }

    /** What a field has found and had come from abroad, in a few words: "2 found here, 8 from abroad". */
    static String findsWords(ResearchView.FieldReach r) {
        if (r.foundHere() > 0 && r.fromAbroad() > 0) return r.foundHere() + " found here, " + r.fromAbroad() + " from abroad";
        if (r.foundHere() > 0) return r.foundHere() + " found here";
        if (r.fromAbroad() > 0) return r.fromAbroad() + " from abroad";
        return "nothing found yet";
    }

    /** How wide a lever's dial is drawn beside its name in the panel, and how wide the name's cell is. */
    static final double LEVER_W = 330, LEVER_NAME_W = 92;

    /**
     * A field: its icon, name, schools and finds, how many problems are in its reach; each problem, named and said for what it touches; then, where a problem
     * is in reach or a lever is set, the prize and the grant, one line each with its dial - the grant shut (greyed, and the line under it says why) until a
     * school hosts the field (Funding.roomPosts(), the test the old Funding page made).
     */
    VBox fieldCard(ResearchView.FieldReach r, ResearchView.Funding fu, boolean researching) {
        Game g = ui.game;
        Field f = r.field();
        Label name = Kept.label(fieldName(f));
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, fieldColour(f)));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox head = Kept.row(10, Kept.scope("icon", () -> iconSquare(fieldIcon(f), fieldColour(f), 30, 15)),
                Kept.column(1, name, PolicyScreen.muted(r.schoolsWords() + " · " + findsWords(r))), gap,
                // Two scopes, one a state: the chip and the muted words are two kinds of label (the words wrap, the chip's does not), and a label one state
                // kept would bring its wrap into the other's when a month moves a field's problems from none to some (KeptCheck 95: "1 in reach" wrapped).
                r.inReach() > 0 ? Kept.scope("reach", () -> chip(r.inReach() + " in reach", Palette.WARN))
                        : Kept.scope("none in reach", () -> PolicyScreen.muted("none in reach")));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox card = Kept.column(8, head);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(PolicyScreen.cardStyle(Palette.EDGE));
        card.getProperties().put(FIELD_OF, f.name());

        List<Entry> problems = researching ? g.getResearch().openProblems(f, g.getMonth()) : List.of();
        for (Entry e : problems) card.getChildren().add(Kept.scope("problem:" + e.code(), () -> problemRow(e)));
        if (!drawsLevers(r, fu)) return card;

        Denomination denomination = g.getDenomination();
        ResearchView.Dial gd = ResearchView.foundingGrantDial(fu, denomination);
        ResearchView.Dial pd = ResearchView.foundingPrizeDial(fu, denomination);
        PolicyScreen.Lever grant = new PolicyScreen.Lever(grantKey(f), fieldName(f) + " grant", fu.grant(),
                Ladder.money(gd.min(), gd.max(), gd.step(), denomination), Money::unitPrice, v -> setGrant(f, v));
        PolicyScreen.Lever prize = new PolicyScreen.Lever(prizeKey(f), fieldName(f) + " prize", fu.prize(),
                Ladder.money(pd.min(), pd.max(), pd.step(), denomination), Money::unitPrice, v -> setPrize(f, v));
        boolean hosted = fu.roomPosts() > 0;
        Ladder grantLadder = policy.ladderOf(grant).greyed(!hosted);
        if (hosted) grantLadder.marks(new double[] {fu.grantToFillRoom()}, new String[] {"room"});
        Ladder prizeLadder = policy.ladderOf(prize);
        if (!Double.isNaN(fu.labThreshold())) prizeLadder.marks(new double[] {fu.labThreshold()}, new String[] {"labs come at " + unitPrice(fu.labThreshold())});
        // Each dial is built in a scope of its own: the room mark and the lab mark come and go, and a Row for the mark's lane made for one dial must not
        // become another node's at the next draw.
        HBox prizeRow = leverLine(prizeKey(f), "Prize, a find", Kept.scope("prize dial", () -> prizeLadder.wide(LEVER_W).build()));
        HBox grantRow = leverLine(grantKey(f), "Grant, a month", Kept.scope("grant dial", () -> grantLadder.wide(LEVER_W).build()));
        if (prizeLine == null) prizeLine = prizeRow;
        card.getChildren().add(prizeRow);
        if (Double.isNaN(fu.labThreshold())) card.getChildren().add(Kept.scope("prize says", () -> PolicyScreen.muted(prizeSub(fu, researching))));
        card.getChildren().add(grantRow);
        card.getChildren().add(Kept.scope("grant says", () -> PolicyScreen.muted(hosted ? grantSub(fu) : "a grant buys nothing until a school hosts the field")));
        return card;
    }

    /** A note of the catalogue's that names a study's code in a parenthesis ("(as the first study's M4)", "(a new good, Q16)"): a code is not for the player. */
    private static final java.util.regex.Pattern CODE_NOTE = java.util.regex.Pattern.compile("\\s*\\([^()]*\\b[A-Z]{1,2}\\d+\\b[^()]*\\)");

    /** What a problem touches as research.json words it, a parenthesis that names a study's code left out; empty where it names nothing. */
    static String touchesWords(String touches) {
        return touches == null ? "" : CODE_NOTE.matcher(touches.trim()).replaceAll("").trim();
    }

    /** One problem in reach: its icon, its name, and what it touches under it (research.json's words for it; none where it names nothing). */
    HBox problemRow(Entry e) {
        Label name = PolicyScreen.words(e.name(), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        VBox text = Kept.column(0, name);
        String touches = touchesWords(e.touches());
        if (!touches.isEmpty()) text.getChildren().add(Kept.scope("touches", () -> PolicyScreen.muted(touches)));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = Kept.row(8, Kept.scope("icon", () -> iconSquare(Icons.FLASK, Palette.DISCOVERY, 22, 12)), text);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getProperties().put(PROBLEM_OF, e.code());
        return row;
    }

    /** A lever's line: its name in a cell of its own and, beside it, its dial (the key it is staged under, for the bench). */
    HBox leverLine(String key, String name, Node dial) {
        Label label = PolicyScreen.words(name, Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL, " -fx-padding: 8 0 0 0;");
        label.setMinWidth(LEVER_NAME_W);
        label.setPrefWidth(LEVER_NAME_W);
        label.setMaxWidth(LEVER_NAME_W);
        HBox line = Kept.row(8, label, dial);
        line.setAlignment(Pos.TOP_LEFT);
        line.getProperties().put(LEVER_OF, key);
        return line;
    }

    /** What is in use: how many recipes and pieces of equipment the city's buildings run or have fitted, and the first piece that is not all fitted, with the sector's verdict on it. */
    HBox inUse() {
        List<ResearchView.RecipeUse> recipes = ResearchView.recipesInUse(ui.game);
        List<ResearchView.PieceRow> pieces = ResearchView.equipment(ui.game, null);
        String said = recipes.isEmpty() && pieces.isEmpty() ? "Nothing new is in use yet: no building runs a new way and no piece is fitted."
                : "In use: " + recipes.size() + (recipes.size() == 1 ? " recipe" : " recipes") + ", " + pieces.size()
                        + (pieces.size() == 1 ? " piece of equipment" : " pieces of equipment");
        for (ResearchView.PieceRow p : pieces) {
            if (p.verdict().kind() == EquipmentFit.Kind.FITTED) continue;
            said += " · " + p.piece().getName() + ": " + verdictWords(p.verdict().kind());
            break;
        }
        Label words = PolicyScreen.muted(said);
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox line = Kept.row(8, Kept.scope("icon", () -> iconSquare(Icons.GEAR, Palette.TEXT_MUTED, 20, 11)), words);
        line.setAlignment(Pos.CENTER_LEFT);
        line.setStyle("-fx-padding: 0 4 0 4;");
        return line;
    }


    /** A field's icon: the gear, the heart, the offices and the state (the mockup's cog, heart, briefcase and gavel). */
    static String fieldIcon(Field f) {
        return switch (f) {
            case ENGINEERING -> Icons.GEAR;
            case MEDICINE -> Icons.HEALTH;
            case BUSINESS -> Icons.OFFICES;
            case LAW -> Icons.GOVERNMENT;
        };
    }

    /** What a kind of school carries of the city's research posts, a field at a time ("Engineering: 12 filled, room for 40"), or null where it carries none. */
    static String postsWords(List<ResearchView.SchoolPosts> posts) {
        if (posts == null || posts.isEmpty()) return null;
        List<String> parts = new ArrayList<>();
        for (ResearchView.SchoolPosts p : posts) parts.add(fieldName(p.field()) + ": " + people(p.filled()) + " filled, room for " + people(p.room()));
        return String.join(" · ", parts);
    }

    /* =====================================================================
       THE FUNDING PAGE (R3b; mockup 1): a card a field, a grant and a prize, staged through Policy's set and tray
       ===================================================================== */

    /** The keys a field's grant and prize are staged under in Policy's set. */
    static String grantKey(Field f) {
        return "researchGrant:" + f.name();
    }

    static String prizeKey(Field f) {
        return "researchPrize:" + f.name();
    }

    static final String GRANT_INFO = "A month's money for research posts at the schools that host the field: one post a step of the dial, a researcher, "
            + "the support staff they need and the lab's other costs. The dashed mark is the room - what the schools have space for. A grant past it "
            + "buys nothing, and a post nobody fills costs nothing.";

    static final String PRIZE_INFO = "What the city pays for a discovery made here, once, and only on a find: nothing is spent while nothing is found. "
            + "Research Labs come to a field when the prize pays the posts of a problem they can finish before the world does, so it is the labs' "
            + "dial: the mark is the least prize that brings one.";

    static final String TRAY_INFO = "Everything staged on this page, applied together by one press: each field's grant and prize. THE BUDGET is last "
            + "month's balance and what it would be with the staged grants' posts on the payroll; a prize is paid only on a find, so it moves "
            + "nothing here. A staged change goes when the page does.";

    /** What is staged on the page, as the model's preview takes it. */
    ResearchView.Staged stagedSet() {
        ResearchView.Staged s = ResearchView.Staged.none();
        for (Field f : Field.values()) {
            if (policy.isStaged(grantKey(f))) s = s.withGrant(f, policy.staged(grantKey(f), 0));
            if (policy.isStaged(prizeKey(f))) s = s.withPrize(f, policy.staged(prizeKey(f), 0));
        }
        return s;
    }

    /** THE BUDGET of the tray: the balance as the books have it, and with the staged grants' posts (ResearchView.budget()). */
    Effect budgetEffect() {
        ResearchView.Budget b = ResearchView.budget(ui.game, stagedSet());
        return Effect.of("THE BUDGET, a month", b.before(), b.after(), v -> signedTight(v, false)).delta(d -> signedTight(d, false))
                .info(PolicyScreen.BUDGET_INFO + " Here it is the research bill alone: a prize is paid on a find.");
    }

    /** A grant set at a dial, and logged as the other promises are. */
    private void setGrant(Field f, double v) {
        Research research = ui.game.getResearch();
        double was = research.grant(f);
        if (research.setGrant(f, v) && v != was) {
            ui.game.getDecisions().recordWords(DecisionLog.PROMISE, w -> fieldName(f) + " research grant to " + w.price(v) + " a month");
        }
    }

    /** ...and a prize. */
    private void setPrize(Field f, double v) {
        Research research = ui.game.getResearch();
        double was = research.prize(f);
        if (research.setPrize(f, v) && v != was) {
            ui.game.getDecisions().recordWords(DecisionLog.PROMISE, w -> fieldName(f) + " research prize to " + w.price(v) + " a find");
        }
    }

    /** Under the grant dial: the room, and what a post costs. */
    static String grantSub(ResearchView.Funding fu) {
        if (fu.roomPosts() == 0) return "no school hosts this field yet: a grant buys nothing";
        String room = "room for " + fu.roomPosts() + (fu.roomPosts() == 1 ? " post: " : " posts: ") + unitPrice(fu.grantToFillRoom());
        return fu.postCost() > 0 ? room + " · a post costs " + unitPrice(fu.postCost()) : room;
    }

    /** Under the prize dial: where labs come, and that it is paid only on a find. */
    static String prizeSub(ResearchView.Funding fu, boolean researching) {
        if (!researching) return "nothing to find: a prize is never paid";
        if (Double.isNaN(fu.labThreshold())) return "no lab could finish a problem before the world · paid only on a find";
        return "labs come at " + unitPrice(fu.labThreshold()) + " or more · paid only on a find";
    }

    /** "2 labs". */
    static String labsWords(long labs) {
        return labs + (labs == 1 ? " lab" : " labs");
    }

    /** The sentence a card ends in, chosen among the cases the model's reads make (no arithmetic here): what holds the field back, or what the dials would do. */
    static String sayWords(ResearchView.Card c) {
        String field = fieldName(c.field()).toLowerCase(Locale.ROOT);
        ResearchView.FieldReach r = c.reach();
        if (!c.researching()) {
            return "Every discovery is known from the start in a city founded this way, so there is nothing to find: a grant still buys posts, whose "
                    + "researchers have nothing to work on.";
        }
        if (c.roomPosts() == 0) {
            return "No school here hosts " + field + " research yet, so a grant buys no post. A University, or the field's own school, gives it room.";
        }
        if (r.inReach() == 0) {
            return "Nothing in " + field + " is in reach: what its researchers would work on needs ideas nobody has yet. A grant now would pay posts "
                    + "with nothing to work on.";
        }
        if (c.prizeMoved() && c.labsAfter() > c.labsNow()) {
            return "At " + unitPrice(c.prize()) + " labs can pay their posts on the cheapest problem they can finish before the world: "
                    + labsWords(c.labsAfter()) + " of " + Research.LAB_POSTS + " posts.";
        }
        if (c.prizeMoved() && c.prize() > 0 && !Double.isNaN(c.funding().labThreshold()) && c.prize() < c.funding().labThreshold()) {
            return "A prize of " + unitPrice(c.prize()) + " is under what a lab needs here (" + unitPrice(c.funding().labThreshold()) + "): it is paid only if the "
                    + "schools' own researchers find the problem first.";
        }
        if (c.roomFull()) {
            return "The room is full: more money after this needs another school that hosts " + field + ".";
        }
        if (Math.round(r.idle()) > 0) {
            return people(r.idle()) + " of " + people(r.total()) + " researchers have no problem to work on: the ones in reach cannot use more people "
                    + "until the science under the next exists.";
        }
        if (c.grantMoved()) {
            return c.grantPostsAfter() + (c.grantPostsAfter() == 1 ? " post gives " : " posts give ") + (c.asChance()
                    ? "a " + c.findsAfterWords() + " chance of a find here before the world over ten years."
                    : "about " + c.findsAfterWords() + " finds here before the world over ten years.");
        }
        return r.inReach() + (r.inReach() == 1 ? " problem is" : " problems are") + " in reach of " + researchersWords(c.researchersNow()) + ": "
                + (c.asChance() ? c.findsNowWords() + " chance of a find here first in ten years." : c.findsNowWords() + " finds here first in ten years.");
    }

    /* =====================================================================
       THE FOUND PAGE (mockup 3)
       ===================================================================== */

    static final String TIMELINE_INFO = "Every discovery the city has come to know since its founding, a row a field. A hollow dot came from abroad "
            + "on history's date. A filled dot was found here, before the world had it: its line runs to the date the world got it, and the figure "
            + "beside it is how many years ahead the city was. Hover a dot for what it touches and what it does.";

    /* ----- the words ----- */

    /** A field as it is read: "Engineering". */
    static String fieldName(Field f) {
        String n = f.name();
        return n.charAt(0) + n.substring(1).toLowerCase(Locale.ROOT);
    }

    /** A field's colour: engineering the money blue, medicine the people teal, business the business violet, law the sand (the mockup's). */
    static String fieldColour(Field f) {
        return switch (f) {
            case ENGINEERING -> Palette.MONEY;
            case MEDICINE -> Palette.PEOPLE;
            case BUSINESS -> Palette.BUSINESS;
            case LAW -> Palette.ORE;
        };
    }

    /** How the city came to know a discovery: "found here in June 1973, 4.6 years before the world" or "from abroad, June 1955", with the mark after it for a projected row ("from abroad, June 2028 (projected, 2027-2030)"). */
    static String whenWords(Discovery d) {
        return ResearchView.marked(d.entry(), d.source() == Source.HERE
                ? String.format(Locale.ROOT, "found here in %s, %.1f years before the world", CityCalendar.format(d.month()), d.yearsAhead())
                : "from abroad, " + CityCalendar.format(d.month()));
    }

    /** A dot's tooltip: the name, its field and how the city came to know it, what it touches and what it does. */
    static String dotWords(Discovery d) {
        StringBuilder b = new StringBuilder(d.entry().name()).append('\n').append(fieldName(d.field())).append(" · ").append(whenWords(d));
        if (d.entry().touches() != null && !d.entry().touches().isBlank()) b.append("\nTouches: ").append(d.entry().touches());
        if (d.entry().effect() != null && !d.entry().effect().isBlank()) b.append('\n').append(d.entry().effect());
        return b.toString();
    }

    /** "+1.5y": how many years ahead of the world a find was, one decimal. */
    static String aheadWords(Discovery d) {
        return String.format(Locale.ROOT, "+%.1fy", d.yearsAhead());
    }

    /** The sector's verdict on a piece, in words. */
    static String verdictWords(EquipmentFit.Kind kind) {
        return switch (kind) {
            case FITTED -> "all fitted";
            case PAYS -> "the next fit pays";
            case NOT_YET -> "not worth fitting yet";
            case NOT_KNOWN -> "not known yet";
        };
    }

    /* =====================================================================
       THE TIMELINE
       ===================================================================== */

    /** A dot's width, and the gap two dots of a row keep from each other before one stacks above the other. */
    static final double DOT = 12, DOT_GAP = 3;

    /** How far a stacked dot stands above the one under it: the dot, the figure that sits over it and a margin. */
    static final double LEVEL = 26;

    /** The room a row's name takes at the left, the room kept at the right, and the least apart two year ticks stand. */
    static final double LABEL_W = 150, PAD_R = 16, TICK_ROOM = 60;

    /** A row's room over its top dot (the figure "+1.5y"), under its bottom one, and its least height (its two lines of words). */
    static final double ROW_TOP = 18, ROW_FOOT = 8, ROW_MIN = 46;

    /** The room under the last row for the years' names. */
    static final double AXIS_H = 20;

    /** Where a month stands across a plot this wide, from its first month to its last: 0 at the first, the width at the last, a month outside them held at the nearer end. */
    static double xOf(int month, int first, int last, double plotWidth) {
        int span = Math.max(1, last - first);
        double f = (month - first) / (double) span;
        return Math.max(0, Math.min(1, f)) * plotWidth;
    }

    /**
     * How high each dot of a row stands (pure): 0 on the row's floor, 1 above it, and so on. A dot takes the lowest level at which every dot already
     * there stands at least `slot` pixels from it, so two dots closer than their width stack upward rather than overlap, two far apart share the floor,
     * and a dot goes back down as soon as there is room. The months are taken in the order given (the timeline's: oldest first), so the same row at the
     * same width always stacks the same way.
     */
    static int[] levels(int[] months, int first, int last, double plotWidth, double slot) {
        int[] level = new int[months.length];
        double[] x = new double[months.length];
        for (int i = 0; i < months.length; i++) {
            x[i] = xOf(months[i], first, last, plotWidth);
            int l = 0;
            boolean taken = true;
            while (taken) {
                taken = false;
                for (int j = 0; j < i && !taken; j++) taken = level[j] == l && Math.abs(x[i] - x[j]) < slot;
                if (taken) l++;
            }
            level[i] = l;
        }
        return level;
    }

    /** The months of the year ticks (pure): a January in every `step`th year, the smallest step that keeps two ticks TICK_ROOM apart, inside the axis. */
    static int[] yearTicks(int first, int last, double plotWidth) {
        int span = Math.max(1, last - first);
        int[] steps = {1, 2, 5, 10, 20, 25, 50, 100};
        int step = steps[steps.length - 1];
        for (int s : steps) {
            if (plotWidth * s * 12.0 / span >= TICK_ROOM) {
                step = s;
                break;
            }
        }
        List<Integer> out = new ArrayList<>();
        int from = CityCalendar.yearOf(first);
        for (int y = ((from + step - 1) / step) * step; y <= CityCalendar.yearOf(last); y += step) {
            int m = 1 + 12 * (y - CityCalendar.EPOCH_YEAR);
            if (m >= first && m <= last) out.add(m);
        }
        int[] a = new int[out.size()];
        for (int i = 0; i < a.length; i++) a[i] = out.get(i);
        return a;
    }

    /** What a timeline child is: a field's name at the left, or a dot. */
    private enum Kind { LABEL, DOT }

    /**
     * Where a timeline child belongs, as the draw says it and layout places it: its row (a field's number); for a dot its month, the month its line
     * ends at (the world's, held at the city's month), its code, whether it was found here, its colour, the figure over it and whether its line runs
     * past the city's month.
     */
    private record Place(Kind kind, int row, int month, int to, String code, boolean here, String colour, String ahead, boolean past) { }

    /** The key a timeline child carries its Place under. */
    private static final String PLACE = "research.place";

    private static Place placeOf(Node n) {
        return n.getProperties().get(PLACE) instanceof Place p ? p : null;
    }

    /** The card with the timeline in it. */
    VBox timelineCard(List<Discovery> timeline) {
        int now = ui.game.getMonth();
        int first = ResearchView.FIRST_MONTH, last = Math.max(now, first + 12);
        Timeline line = Kept.of(Timeline.class, Timeline::new);
        EnumMap<Field, List<Discovery>> byField = ResearchView.byField(timeline);
        List<Field> lanes = new ArrayList<>();
        for (Field f : Field.values()) if (!byField.get(f).isEmpty()) lanes.add(f);
        line.set(first, last, lanes.size());
        for (Field f : lanes) line.getChildren().add(Kept.scope("row:" + f.name(), () -> rowLabel(f, lanes.indexOf(f))));
        for (Field f : lanes) {
            for (Discovery d : byField.get(f)) line.getChildren().add(Kept.scope("dot:" + d.entry().code(), () -> dot(d, lanes.indexOf(f), now)));
        }
        return PolicyScreen.card(line);
    }

    /** A field's name in its colour, and its school's words under it. */
    VBox rowLabel(Field f, int lane) {
        Label name = Kept.label(fieldName(f));
        name.setStyle(Palette.strong(Palette.SIZE_BODY + 1, fieldColour(f)));
        Label school = Kept.label(f.school());
        school.setWrapText(true);
        school.setMinWidth(0);
        school.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        VBox box = Kept.column(1, name, school);
        box.getProperties().put(PLACE, new Place(Kind.LABEL, lane, 0, 0, null, false, null, null, false));
        box.getProperties().put(LANE_OF, f.name());
        return box;
    }

    /** A discovery as a dot: hollow from abroad, filled found here; its words the tooltip. */
    Region dot(Discovery d, int row, int now) {
        String colour = fieldColour(d.field());
        boolean here = d.source() == Source.HERE;
        Region r = Kept.region();
        r.setMinSize(DOT, DOT);
        Pieces.prefSize(r, DOT, DOT);
        r.setMaxSize(DOT, DOT);
        String round = " -fx-background-radius: " + DOT / 2 + "; -fx-border-radius: " + DOT / 2 + "; -fx-border-color: " + colour + "; -fx-border-width: 2;";
        r.setStyle("-fx-background-color: " + (here ? colour : Palette.RAISED) + ";" + round);
        Tooltip tip = Kept.tip(r, dotWords(d), 200);
        tip.setWrapText(true);
        tip.setMaxWidth(420);
        r.getProperties().put(PLACE, new Place(Kind.DOT, row, d.month(), Math.min(d.worldMonth(), now), d.entry().code(), here, colour,
                here ? aheadWords(d) : "", here && d.worldMonth() > now));
        return r;
    }

    /**
     * The timeline's pane: a row a field, its name at the left, a dot a discovery, the year ticks along the foot and each found-here dot's line to the
     * world's date. A kept box (Kept.Staging) whose children the draw makes through Kept - the names and the dots - and which PLACES them when it is laid
     * out, from the Place each carries and the width it has: that is the one width a draw cannot know, and what the stacking, the rows' heights and the
     * ticks depend on. The lines, the ticks and the rules are drawn on a canvas of its own under the children, the way a picture draws its parts.
     * Its height answers the width it is asked at (content bias horizontal), so a narrower page gets taller rows where dots stack.
     */
    static final class Timeline extends Pane implements Kept.Staging {

        /** A lead-time word as the canvas drew it, read by the edge harness. */
        record Word(String text, double dot, double x, double y, double width, double height) { }
        final List<Word> drawnWords = new ArrayList<>();

        private ObservableList<Node> stage;
        private final Canvas canvas = new Canvas();
        private int first = ResearchView.FIRST_MONTH, last = ResearchView.FIRST_MONTH + 12, rows;

        Timeline() {
            Kept.give(canvas.mouseTransparentProperty(), true);
            super.getChildren().add(canvas);
            setMinWidth(0);
        }

        /** The dots among its children, in the order they were drawn (the harness measures where layout put them). */
        List<Node> dots() {
            List<Node> out = new ArrayList<>();
            for (Node n : getChildrenUnmodifiable()) {
                Place p = placeOf(n);
                if (p != null && p.kind() == Kind.DOT) out.add(n);
            }
            return out;
        }

        /** The lanes' names, top to bottom: the fields the timeline has a row for (the harness reads that they are the fields with finds). */
        List<String> lanes() {
            List<String> out = new ArrayList<>();
            for (Node n : getChildrenUnmodifiable()) {
                Place p = placeOf(n);
                if (p != null && p.kind() == Kind.LABEL && n instanceof VBox box && box.getChildren().get(0) instanceof Label name) out.add(name.getText());
            }
            return out;
        }

        /** The months the axis runs between and how many rows it has (set by every draw). */
        void set(int first, int last, int rows) {
            this.first = first;
            this.last = last;
            this.rows = rows;
        }

        @Override public ObservableList<Node> getChildren() {
            return stage != null ? stage : super.getChildren();
        }

        @Override public void stage() {
            stage = FXCollections.observableArrayList();
            stage.add(canvas);
        }

        @Override public void commit() {
            ObservableList<Node> want = stage;
            stage = null;
            if (want != null) Kept.set(super.getChildren(), want);
            // The children are the same nodes with other places (a month on): laid out again.
            requestLayout();
        }

        /** Where everything stands at a width: the rows' tops and heights, each dot's level, and the plot's left and right. */
        private static final class Geometry {
            double x0, x1, rowsEnd, total;
            double[] top, height;
            final Map<String, Integer> level = new HashMap<>();
        }

        private Geometry geometry(double width) {
            Geometry g = new Geometry();
            g.x0 = LABEL_W;
            g.x1 = Math.max(g.x0 + 60, width - PAD_R);
            double plot = g.x1 - g.x0;
            g.top = new double[rows];
            g.height = new double[rows];
            List<List<Place>> byRow = new ArrayList<>();
            for (int r = 0; r < rows; r++) byRow.add(new ArrayList<>());
            for (Node n : getChildrenUnmodifiable()) {
                Place p = placeOf(n);
                if (p != null && p.kind() == Kind.DOT && p.row() >= 0 && p.row() < rows) byRow.get(p.row()).add(p);
            }
            double y = 0;
            for (int r = 0; r < rows; r++) {
                List<Place> dots = byRow.get(r);
                int[] months = new int[dots.size()];
                for (int i = 0; i < months.length; i++) months[i] = dots.get(i).month();
                int[] lv = levels(months, first, last, plot, DOT + DOT_GAP);
                int most = 0;
                for (int i = 0; i < lv.length; i++) {
                    g.level.put(dots.get(i).code(), lv[i]);
                    most = Math.max(most, lv[i]);
                }
                g.top[r] = y;
                g.height[r] = Math.max(ROW_MIN, ROW_TOP + most * LEVEL + DOT + ROW_FOOT);
                y += g.height[r];
            }
            g.rowsEnd = y;
            g.total = y + AXIS_H;
            return g;
        }

        /** The height of a dot's centre: its level up from the foot of its row. */
        private static double centreY(Geometry g, Place p) {
            return g.top[p.row()] + g.height[p.row()] - ROW_FOOT - DOT / 2 - g.level.getOrDefault(p.code(), 0) * LEVEL;
        }

        @Override public Orientation getContentBias() {
            return Orientation.HORIZONTAL;
        }

        @Override protected double computePrefWidth(double height) {
            return LABEL_W + 300;
        }

        @Override protected double computePrefHeight(double width) {
            double w = width > 0 ? width : getWidth() > 0 ? getWidth() : Pieces.PAGE_WIDE;
            return geometry(w).total;
        }

        @Override protected void layoutChildren() {
            double width = getWidth();
            Geometry g = geometry(width);
            double plot = g.x1 - g.x0;
            canvas.setWidth(Math.max(1, width));
            canvas.setHeight(Math.max(1, g.total));
            canvas.relocate(0, 0);
            for (Node n : getChildrenUnmodifiable()) {
                if (n == canvas) continue;
                Place p = placeOf(n);
                if (p == null) {
                    n.autosize();
                } else if (p.kind() == Kind.LABEL) {
                    double w = LABEL_W - 12, h = n.prefHeight(w);
                    n.resizeRelocate(0, g.top[p.row()] + (g.height[p.row()] - h) / 2, w, h);
                } else {
                    double cx = g.x0 + xOf(p.month(), first, last, plot);
                    n.resizeRelocate(cx - DOT / 2, centreY(g, p) - DOT / 2, DOT, DOT);
                }
            }
            paint(g, width);
        }

        /** The canvas: a rule under each row, the year ticks and their names, and the found-here dots' lines, their figures and the ends of those that run past now. */
        private void paint(Geometry g, double width) {
            GraphicsContext gc = canvas.getGraphicsContext2D();
            drawnWords.clear();
            gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
            double plot = g.x1 - g.x0;
            gc.setLineWidth(1);
            gc.setStroke(Color.web(Palette.HAIRLINE));
            for (int r = 0; r < rows; r++) {
                double y = Math.floor(g.top[r] + g.height[r]) + .5;
                gc.strokeLine(0, y, width, y);
            }
            gc.setFont(Palette.Fonts.sansFont(10));
            for (int m : yearTicks(first, last, plot)) {
                double x = Math.floor(g.x0 + xOf(m, first, last, plot)) + .5;
                gc.setStroke(Color.web(Palette.HAIRLINE));
                gc.strokeLine(x, 0, x, g.rowsEnd);
                String name = String.valueOf(CityCalendar.yearOf(m));
                Text measure = new Text(name);
                measure.setFont(gc.getFont());
                double w = measure.getLayoutBounds().getWidth();
                double at = x + 3 + w > width ? x - 3 - w : x + 3;
                gc.setFill(Color.web(Palette.TEXT_MUTED));
                gc.fillText(name, at, g.rowsEnd + 14);
            }
            for (Node n : getChildrenUnmodifiable()) {
                Place p = placeOf(n);
                if (p == null || p.kind() != Kind.DOT || !p.here()) continue;
                double cy = centreY(g, p), xa = g.x0 + xOf(p.month(), first, last, plot), xb = g.x0 + xOf(p.to(), first, last, plot);
                Color c = Color.web(p.colour());
                gc.setStroke(c.deriveColor(0, 1, 1, .6));
                gc.setLineWidth(1.5);
                if (xb > xa + DOT / 2) gc.strokeLine(xa + DOT / 2, cy, xb, cy);
                if (p.past()) gc.strokeLine(xb, cy - 5, xb, cy + 5);
                gc.setFill(c);
                gc.setFont(Palette.Fonts.sansFont(9));
                Text word = new Text(p.ahead());
                word.setFont(gc.getFont());
                double at = xa + DOT / 2 + 2, baseline = cy - DOT / 2 - 2;
                javafx.geometry.Bounds ink = word.getLayoutBounds();
                // Keep the lead time whole inside the plot: near its end, name the dot on its other side.
                if (at + ink.getWidth() > g.x1) at = xa - DOT / 2 - 2 - ink.getWidth();
                at = Math.max(g.x0, at);
                gc.fillText(p.ahead(), at, baseline);
                drawnWords.add(new Word(p.ahead(), xa, at + ink.getMinX(), baseline + ink.getMinY(), ink.getWidth(), ink.getHeight()));
                gc.setFont(Palette.Fonts.sansFont(10));
            }
        }
    }
}
