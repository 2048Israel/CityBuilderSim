package ham.citybuildersim;

import ham.citybuildersim.ui.AlertsBench;
import ham.citybuildersim.ui.FrameBench;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The alert row's model: one mark a kind, in order, put away and back by the rules, and every warning of the game a kind.
 *
 * WHAT THIS HAS TO PROVE (UX3), and none of it is how a mark is drawn - UiSteadyCheck and FrameCheck hold that:
 *
 *   1. ONE MARK A KIND. A condition that holds for forty months is one mark that opened once, whatever its
 *      figure does in them, and one that flickers at its line is the same mark, not a new one a month.
 *
 *   2. BAD BEFORE WARNINGS, and of the same the newest first.
 *
 *   3. EIGHT SHOW, and the rest fold into one "+N".
 *
 *   4. A DISMISSED ALERT STAYS OUT while its figure holds, or gets better.
 *
 *   5. IT IS BACK A STEP WORSE, the month its figure crosses the next threshold past the one it stood at, and
 *      what it was told by in the inbox is the story of it.
 *
 *   6. IT IS BACK TWELVE MONTHS ON if it still holds.
 *
 *   7. IT LEAVES WHEN ITS CONDITION CLEARS, dismissed or not, and a later one is a new alert.
 *
 *   8. THE DISMISSED SET SURVIVES A SAVE AND A LOAD, with the figures' months and the stories; a save from
 *      before the row reads as nothing dismissed.
 *
 *   9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND: the header's list row by row, the standing notices the
 *      toasts told, the bank's card, Trade's four and the strip's red figures, each caused on a founded city
 *      and seen on the row with its page; and no letter is a mark.
 *
 *  10. A CURRENCY REFORM divides the figures that are money, with the months kept of them, and nothing else: a
 *      dismissed alert stays dismissed, at its step, through it and through a save.
 *
 *  11. A MONTH WITH NO FIGURE IS A GAP in its line, not a month that was not there.
 *
 *  12. WHAT TO DO is Build's suggestion for the alert's own need: its kind of care, its school, the wires or the
 *      plants, the burials or the plots.
 *
 *  13. ONE VERDICT (UX17). A mark is red exactly while its need's circle, ring and row are: at every share of the streets,
 *      the water and the power (a road at 104% served is an amber mark beside an amber "tight" circle), whatever is on site
 *      for it, for the month's dispatch, for those a fee turns away and for the people out of work; no red circle is without
 *      its mark and no listed row is; turning red is a step of its figure; and a building that opens brings back nothing
 *      that was put away.
 *
 * Every fixture CAUSES its condition on a city founded for it; none reads a played city.
 */
public class AlertsCheck {

    static int fails = 0;
    static PrintStream out = System.out;
    static PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-92s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-92s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    /* ----- readings made here, so a figure is what the section says it is ----- */

    /** The steps of every made reading: worse as it rises. */
    static final double[] STEPS = {10, 20, 30};

    static Alerts.Reading reading(Alerts.Kind kind, boolean holds, boolean bad, double value) {
        return new Alerts.Reading(kind, holds, bad, value, STEPS, true, 1, Alerts.Unit.COUNT, kind.label() + " is wrong", "its line", 1,
                List.of(Alerts.Page.FINANCES), null, List.of());
    }

    static Alerts.Reading water(double value) {
        return reading(Alerts.Kind.WATER, value >= STEPS[0], false, value);
    }

    /** The months of one figure, taken one a month from `from`. */
    static int live(Alerts alerts, Inbox inbox, int from, double... figures) {
        int month = from;
        for (double v : figures) alerts.take(List.of(water(v)), month++, inbox);
        return month;
    }

    static List<String> said(Inbox inbox, Alerts.Kind kind) {
        List<String> all = new ArrayList<>();
        Inbox.AlertStory story = inbox.story(kind.name());
        for (int i = 0; story != null && i < story.size(); i++) all.add(story.said(i));
        return all;
    }

    static List<Alerts.Kind> kinds(List<Alerts.Alert> alerts) {
        List<Alerts.Kind> all = new ArrayList<>();
        for (Alerts.Alert a : alerts) all.add(a.kind());
        return all;
    }

    static boolean onRow(Alerts alerts, Alerts.Reading r, int month) {
        return kinds(alerts.view(List.of(r), month).row()).contains(r.kind());
    }

    static boolean putAway(Alerts alerts, Alerts.Reading r, int month) {
        return kinds(alerts.view(List.of(r), month).dismissed()).contains(r.kind());
    }

    public static void main(String[] args) throws Exception {
        out.println("ALERTS");

        oneMarkAKind();
        order();
        eight();
        staysOut();
        aStepWorse();
        aYearOn();
        clears();
        saved();
        Game influenza = everyWarning();
        aReform();
        gaps();
        theAdviceIsTheNeeds();
        oneVerdict();
        figures();
        groups();
        recordCounts();
        drawn(influenza);

        out.println(fails == 0 ? "\nOK" : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* =====================================================================
       1. ONE MARK A KIND
       ===================================================================== */
    static void oneMarkAKind() {
        out.println("\n--- 1. one mark a kind, opened once ---");
        Alerts alerts = new Alerts();
        Inbox inbox = new Inbox();
        for (int m = 1; m <= 40; m++) alerts.take(List.of(water(12 + m % 5)), m, inbox);
        Alerts.View view = alerts.view(List.of(water(14)), 40);
        assertTrue("forty months of one condition are one mark", view.row().size() == 1);
        assertTrue("it opened in the first of them", view.row().get(0).opened() == 1);
        assertTrue("and its story says so once", said(inbox, Alerts.Kind.WATER).equals(List.of(Inbox.AlertStory.OPENED)));
        assertTrue("its figure's months are kept, the last twenty-four of them",
                alerts.all().get(0).trend().length == Alerts.TREND_MONTHS && alerts.all().get(0).trend()[Alerts.TREND_MONTHS - 1] == 12 + 40 % 5);

        // A figure on its line: under it one month, over it the next.
        Alerts flicker = new Alerts();
        Inbox stories = new Inbox();
        int month = live(flicker, stories, 1, 11, 9, 11, 9, 9, 11, 9);
        month = live(flicker, stories, month, 11);
        Alerts.Standing s = flicker.all().get(0);
        assertTrue("a figure that sits on its line is the same mark, opened when it first crossed", s.isOpen() && s.opened() == 1);
        assertTrue("with one story, and no line of it a month", stories.stories().size() == 1 && said(stories, Alerts.Kind.WATER).equals(List.of(Inbox.AlertStory.OPENED)));
        month = live(flicker, stories, month, 9, 9, 9, 9);
        live(flicker, stories, month, 11);
        assertTrue("cleared for longer than " + Alerts.SAME_MONTHS + " months, the next is a new one",
                flicker.all().get(0).opened() == month && stories.stories().size() == 2);

        // A row of the view holds each kind once, whatever is read.
        Alerts many = new Alerts();
        List<Alerts.Reading> all = new ArrayList<>();
        for (Alerts.Kind k : Alerts.Kind.values()) all.add(reading(k, true, false, 12));
        many.take(all, 5, new Inbox());
        List<Alerts.Kind> row = kinds(many.view(all, 5).row());
        assertTrue("every kind open is a row of every kind, each once",
                row.size() == Alerts.Kind.values().length && EnumSet.copyOf(row).size() == row.size());
    }

    /* =====================================================================
       2. BAD BEFORE WARNINGS, THEN THE NEWEST
       ===================================================================== */
    static void order() {
        out.println("\n--- 2. bad before warnings, and of the same the newest first ---");
        Alerts alerts = new Alerts();
        Inbox inbox = new Inbox();
        Alerts.Reading streets = reading(Alerts.Kind.STREETS, true, false, 12), crime = reading(Alerts.Kind.CRIME, true, true, 12),
                food = reading(Alerts.Kind.FOOD, true, true, 12), homes = reading(Alerts.Kind.HOMES, true, false, 12);
        alerts.take(List.of(crime), 3, inbox);
        alerts.take(List.of(crime, streets), 4, inbox);
        alerts.take(List.of(crime, streets, homes), 6, inbox);
        List<Alerts.Reading> all = List.of(streets, crime, homes, food);
        alerts.take(all, 8, inbox);
        report("the two bad ones lead, the newer first; then the two warnings, the newer first",
                kinds(alerts.view(all, 8).row()).equals(List.of(Alerts.Kind.FOOD, Alerts.Kind.CRIME, Alerts.Kind.HOMES, Alerts.Kind.STREETS)),
                kinds(alerts.view(all, 8).row()).toString());

        Alerts.Reading worse = reading(Alerts.Kind.STREETS, true, true, 25);
        List<Alerts.Reading> turned = List.of(worse, crime, homes, food);
        alerts.take(turned, 9, inbox);
        assertTrue("a warning that turns bad goes among the bad, at the age it has",
                kinds(alerts.view(turned, 9).row()).equals(List.of(Alerts.Kind.FOOD, Alerts.Kind.STREETS, Alerts.Kind.CRIME, Alerts.Kind.HOMES)));

        // Opened the same month: the order the kinds are in.
        Alerts same = new Alerts();
        List<Alerts.Reading> pair = List.of(reading(Alerts.Kind.WATER, true, false, 12), reading(Alerts.Kind.POWER, true, false, 12));
        same.take(pair, 2, new Inbox());
        assertTrue("two of one month stand in the order the kinds are in", kinds(same.view(pair, 2).row()).equals(List.of(Alerts.Kind.POWER, Alerts.Kind.WATER)));

        // Back from a dismissal, an alert is the newest of its sort.
        alerts.dismiss(homes, 10, inbox);
        Alerts.Reading more = reading(Alerts.Kind.HOMES, true, true, 31);
        List<Alerts.Reading> back = List.of(worse, crime, more, food);
        alerts.take(back, 12, inbox);
        assertTrue("an alert that is back is the newest of its sort", kinds(alerts.view(back, 12).row()).get(0) == Alerts.Kind.HOMES);
    }

    /* =====================================================================
       3. EIGHT SHOW, THE REST FOLD
       ===================================================================== */
    static void eight() {
        out.println("\n--- 3. eight show, and the rest fold into one +N ---");
        for (int n : new int[] {0, 1, 8, 9, 13}) {
            Alerts alerts = new Alerts();
            List<Alerts.Reading> all = new ArrayList<>();
            for (int i = 0; i < n; i++) all.add(reading(Alerts.Kind.values()[i], true, i >= 9, 12));
            alerts.take(all, 2, new Inbox());
            Alerts.View v = alerts.view(all, 2);
            report(n + " open: " + Math.min(n, Alerts.SHOWN) + " marks and " + Math.max(0, n - Alerts.SHOWN) + " folded",
                    v.marks().size() == Math.min(n, Alerts.SHOWN) && v.folded() == Math.max(0, n - Alerts.SHOWN) && v.row().size() == n,
                    v.marks().size() + " and " + v.folded());
        }
        Alerts alerts = new Alerts();
        List<Alerts.Reading> all = new ArrayList<>();
        for (int i = 0; i < 12; i++) all.add(reading(Alerts.Kind.values()[i], true, i == 11, 12));
        alerts.take(all, 2, new Inbox());
        assertTrue("a bad one is among the marks however many warnings there are", kinds(alerts.view(all, 2).marks()).get(0) == Alerts.Kind.values()[11]);
    }

    /* =====================================================================
       4. A DISMISSED ALERT STAYS OUT
       ===================================================================== */
    static void staysOut() {
        out.println("\n--- 4. a dismissed alert stays out while its figure holds ---");
        Alerts alerts = new Alerts();
        Inbox inbox = new Inbox();
        int month = live(alerts, inbox, 1, 22, 22);
        alerts.dismiss(water(22), month - 1, inbox);
        assertTrue("put away, it is off the row and among the dismissed", !onRow(alerts, water(22), month - 1) && putAway(alerts, water(22), month - 1));
        boolean out22 = true;
        for (double v : new double[] {22, 24, 29.9, 22, 12, 11, 29, 22}) {
            alerts.take(List.of(water(v)), month, inbox);
            out22 &= putAway(alerts, water(v), month);
            month++;
        }
        assertTrue("it stays out while the figure moves inside its step, and while it is better", out22);
        assertTrue("its story is its opening and its dismissal", said(inbox, Alerts.Kind.WATER).equals(List.of(Inbox.AlertStory.OPENED, Inbox.AlertStory.DISMISSED)));

        alerts.take(List.of(water(9)), month++, inbox);
        alerts.take(List.of(water(22)), month, inbox);
        assertTrue("cleared a month and back at the step it stood at, it stays out", putAway(alerts, water(22), month));

        // Undone: where it was, and the story without the dismissal.
        Game city = founded("undo");
        Alerts.Reading land = cause(city, Alerts.Kind.LAND);
        assertTrue("fixture: the founded city has no ground free", land.holds());
        city.getAlerts().takeMonth(city);
        Alerts.Standing before = city.getAlerts().view(city).of(Alerts.Kind.LAND).standing().copy();
        city.getAlerts().dismiss(city, Alerts.Kind.LAND);
        assertTrue("a dismissal of the live city's alert takes its mark off the row",
                !kinds(city.getAlerts().view(city).row()).contains(Alerts.Kind.LAND) && kinds(city.getAlerts().view(city).dismissed()).contains(Alerts.Kind.LAND));
        city.getAlerts().undo(city, Alerts.Kind.LAND);
        Alerts.Standing after = city.getAlerts().view(city).of(Alerts.Kind.LAND).standing();
        assertTrue("undone, it is on the row again, as old as it was",
                kinds(city.getAlerts().view(city).row()).contains(Alerts.Kind.LAND) && after.opened() == before.opened() && after.shown() == before.shown());
        assertTrue("and its story does not say it was dismissed", said(city.getInbox(), Alerts.Kind.LAND).equals(List.of(Inbox.AlertStory.OPENED)));
    }

    /* =====================================================================
       5. BACK A STEP WORSE
       ===================================================================== */
    static void aStepWorse() {
        out.println("\n--- 5. it is back a step worse ---");
        Alerts alerts = new Alerts();
        Inbox inbox = new Inbox();
        int month = live(alerts, inbox, 1, 12, 12);
        alerts.dismiss(water(12), month - 1, inbox);
        alerts.take(List.of(water(19.9)), month, inbox);
        assertTrue("a whisker under the next step it is out", putAway(alerts, water(19.9), month));
        month++;
        assertTrue("the row shows it the moment the figure is read on the step, before the month is taken", onRow(alerts, water(20), month));
        assertTrue("and reading it changed nothing kept", alerts.all().get(0).isDismissed());
        alerts.take(List.of(water(20)), month, inbox);
        assertTrue("on the step, it is back", onRow(alerts, water(20), month) && !alerts.all().get(0).isDismissed());
        assertTrue("its story says why, and it is the same alert",
                said(inbox, Alerts.Kind.WATER).equals(List.of(Inbox.AlertStory.OPENED, Inbox.AlertStory.DISMISSED, Inbox.AlertStory.BACK_WORSE))
                        && alerts.all().get(0).opened() == 1 && inbox.stories().size() == 1);
        assertTrue("a line of it has its month", inbox.story("WATER").month(2) == month);

        alerts.dismiss(water(22), month, inbox);
        boolean stays = true;
        for (int i = 1; i <= 3; i++) {
            alerts.take(List.of(water(22)), month + i, inbox);
            stays &= putAway(alerts, water(22), month + i);
        }
        assertTrue("dismissed again at that step, it is out again until the one past it", stays);
        alerts.take(List.of(water(35)), month + 4, inbox);
        assertTrue("and back at the one past it", onRow(alerts, water(35), month + 4));

        // A condition past any figure: at least so many steps, whatever it reads.
        Alerts.Reading lent = new Alerts.Reading(Alerts.Kind.BANK, true, false, 12, STEPS, true, 1, Alerts.Unit.SHARE, "lent", "", 1, List.of(), null, List.of());
        Alerts.Reading failed = new Alerts.Reading(Alerts.Kind.BANK, true, true, Double.NaN, STEPS, true, STEPS.length + 1, Alerts.Unit.SHARE, "failed", "", 1, List.of(), null, List.of());
        Alerts bank = new Alerts();
        bank.take(List.of(lent), 1, inbox);
        bank.dismiss(lent, 1, inbox);
        assertTrue("a bank put away as lent out is back when it fails, with no figure to say so", onRow(bank, failed, 2));

        Alerts red = new Alerts();
        Alerts.Reading warned = reading(Alerts.Kind.WATER, true, false, 12), bad = reading(Alerts.Kind.WATER, true, true, 12);
        red.take(List.of(warned), 1, inbox);
        red.dismiss(warned, 1, inbox);
        assertTrue("a warning put away is back when it turns bad, its figure the same", putAway(red, warned, 2) && onRow(red, bad, 2));
        Alerts eased = new Alerts();
        eased.take(List.of(bad), 1, inbox);
        eased.dismiss(bad, 1, inbox);
        assertTrue("and a bad one put away stays out when it eases to a warning, and when it is bad again", putAway(eased, warned, 2) && putAway(eased, bad, 2));
        assertTrue("the figure it is back at is the step past the one it was put away at, however it has eased since",
                water(12).pastWords(water(24).step()).equals("30") && water(24).pastWords(water(24).step()).equals(water(24).nextWords()));

        assertTrue("a lower-is-worse figure steps the other way",
                new Alerts.Reading(Alerts.Kind.WATER, true, false, .4, new double[] {.95, .75, .5}, false, 1, Alerts.Unit.SHARE, "", "", 1, List.of(), null, List.of()).step() == 3);
        assertTrue("what it crossed and what is next are said in its unit",
                water(24).crossedWords().equals("20") && water(24).nextWords().equals("30") && water(31).nextWords().isEmpty());
    }

    /* =====================================================================
       6. BACK A YEAR ON
       ===================================================================== */
    static void aYearOn() {
        out.println("\n--- 6. it is back twelve months on, if it still holds ---");
        Alerts alerts = new Alerts();
        Inbox inbox = new Inbox();
        int month = live(alerts, inbox, 1, 12);
        int at = month - 1;
        alerts.dismiss(water(12), at, inbox);
        boolean out11 = true;
        for (int i = 1; i < Alerts.RETURN_MONTHS; i++) {
            alerts.take(List.of(water(12)), at + i, inbox);
            out11 &= putAway(alerts, water(12), at + i);
        }
        assertTrue("out for eleven months", out11);
        assertTrue("its page says the month it is back by", alerts.all().get(0).returnMonth() == at + 12);
        alerts.take(List.of(water(12)), at + 12, inbox);
        assertTrue("back the twelfth", onRow(alerts, water(12), at + 12));
        assertTrue("and its story says a year on",
                said(inbox, Alerts.Kind.WATER).equals(List.of(Inbox.AlertStory.OPENED, Inbox.AlertStory.DISMISSED, Inbox.AlertStory.BACK_YEAR)));
        assertTrue("the newest of its sort", alerts.all().get(0).shown() == at + 12);
    }

    /* =====================================================================
       7. IT LEAVES WHEN ITS CONDITION CLEARS
       ===================================================================== */
    static void clears() {
        out.println("\n--- 7. it leaves when its condition clears ---");
        Alerts alerts = new Alerts();
        Inbox inbox = new Inbox();
        int month = live(alerts, inbox, 1, 12, 12, 9);
        assertTrue("off the row the month it clears, with nothing dismissed", !onRow(alerts, water(9), month) && !putAway(alerts, water(9), month));
        assertTrue("its story is settled", inbox.story("WATER").isSettled()
                && said(inbox, Alerts.Kind.WATER).equals(List.of(Inbox.AlertStory.OPENED, Inbox.AlertStory.SETTLED)));
        assertTrue("and the figure's months go on while it is clear", alerts.all().get(0).trend().length == 3);

        Alerts away = new Alerts();
        Inbox stories = new Inbox();
        month = live(away, stories, 1, 25);
        away.dismiss(water(25), 1, stories);
        month = live(away, stories, month, 9, 9, 9, 9, 9);
        assertTrue("one put away settles too", stories.story("WATER").isSettled());
        away.take(List.of(water(12)), month, stories);
        assertTrue("and the next one, milder, is a new alert on the row: the old dismissal is not its",
                onRow(away, water(12), month) && away.all().get(0).opened() == month);

        // The inbox keeps a settled story as long as a settled notice, and an open one for good.
        Inbox kept = new Inbox();
        kept.tellAlert("WATER", "w", 1, Inbox.AlertStory.OPENED);
        kept.tellAlert("WATER", null, 4, Inbox.AlertStory.SETTLED);
        kept.tellAlert("POWER", "p", 2, Inbox.AlertStory.OPENED);
        kept.cullStories(4 + Inbox.KEEP_MONTHS);
        boolean both = kept.stories().size() == 2;
        kept.cullStories(5 + Inbox.KEEP_MONTHS);
        assertTrue("a settled story is kept " + Inbox.KEEP_MONTHS + " months, an open one while it is open",
                both && kept.stories().size() == 1 && kept.stories().get(0).kind().equals("POWER"));
        for (int i = 0; i < 40; i++) kept.tellAlert("POWER", "p", 3 + i, Inbox.AlertStory.DISMISSED);
        Inbox.AlertStory power = kept.story("POWER");
        assertTrue("a story keeps its opening and its newest lines", power.size() == Inbox.AlertStory.LINES
                && power.said(0).equals(Inbox.AlertStory.OPENED) && power.lastMonth() == 42);

        // The months a game is paused on: taken again, a month's figure is not a second one.
        Alerts again = new Alerts();
        again.take(List.of(water(12)), 5, kept);
        again.take(List.of(water(14)), 5, kept);
        assertTrue("a month taken twice is one month of the figure, the last", Arrays.equals(again.all().get(0).trend(), new double[] {14}));
    }

    /* =====================================================================
       8. THE DISMISSED SET, SAVED AND LOADED
       ===================================================================== */
    static void saved() {
        out.println("\n--- 8. the dismissed set survives a save and a load ---");
        GameFiles files = GameFiles.scratch("alerts");
        Game[] held = new Game[1];
        quietly(() -> {
            held[0] = new Game(files);
            held[0].newGame();
            held[0].simulateMonths(2);
            cause(held[0], Alerts.Kind.LAND);
            cause(held[0], Alerts.Kind.CELLS);
            held[0].getAlerts().takeMonth(held[0]);
        });
        Game city = held[0];
        city.getAlerts().dismiss(city, Alerts.Kind.LAND);
        Alerts.Standing put = standing(city, Alerts.Kind.LAND);
        assertTrue("fixture: the ground's alert is put away and the cells' is on the row", put.isDismissed() && !standing(city, Alerts.Kind.CELLS).isDismissed());
        boolean[] wrote = new boolean[1];
        Game[] loaded = new Game[1];
        quietly(() -> {
            wrote[0] = city.saveGame(1, "alerts").ok;
            loaded[0] = new Game(files);
            loaded[0].loadGameSave(1);
        });
        assertTrue("the city saved", wrote[0]);
        Game back = loaded[0];
        Alerts.Standing read = standing(back, Alerts.Kind.LAND);
        report("the dismissed alert is dismissed in the loaded city, at its step and from its month",
                read != null && read.isDismissed() && read.dismissedStep() == put.dismissedStep() && read.dismissedBad() == put.dismissedBad() && read.dismissedMonth() == put.dismissedMonth()
                        && read.opened() == put.opened() && read.returnMonth() == put.returnMonth(),
                read == null ? "no standing" : "step " + read.dismissedStep() + " month " + read.dismissedMonth());
        assertTrue("and is off its row", kinds(back.getAlerts().view(back).dismissed()).contains(Alerts.Kind.LAND)
                && !kinds(back.getAlerts().view(back).row()).contains(Alerts.Kind.LAND));
        boolean months = back.getAlerts().all().size() == city.getAlerts().all().size() && back.getAlerts().takenMonth() == city.getAlerts().takenMonth();
        for (int i = 0; months && i < city.getAlerts().all().size(); i++) {
            Alerts.Standing a = city.getAlerts().all().get(i), b = back.getAlerts().all().get(i);
            months = a.kind() == b.kind() && a.step() == b.step() && a.shown() == b.shown() && a.cleared() == b.cleared() && Arrays.equals(a.trend(), b.trend());
        }
        assertTrue("every kind's standing and its figure's months came back", months);
        boolean stories = back.getInbox().stories().size() == city.getInbox().stories().size();
        for (int i = 0; stories && i < city.getInbox().stories().size(); i++) {
            Inbox.AlertStory a = city.getInbox().stories().get(i), b = back.getInbox().stories().get(i);
            stories = a.kind().equals(b.kind()) && a.title().equals(b.title()) && a.size() == b.size() && a.lastMonth() == b.lastMonth()
                    && a.said(a.size() - 1).equals(b.said(b.size() - 1));
        }
        assertTrue("every story came back", stories && said(back.getInbox(), Alerts.Kind.LAND).contains(Inbox.AlertStory.DISMISSED));

        // A save from before the row has none of it.
        Alerts old = new Alerts();
        old.restoreFrom(null, 7);
        Inbox before = new Inbox();
        before.restoreStories(null);
        assertTrue("a save from before the row is nothing dismissed, no month of any figure and no story",
                old.all().isEmpty() && old.takenMonth() == 0 && before.stories().isEmpty());
        Alerts.View row = old.view(city);
        assertTrue("and its row is whole before its next month: what holds, all of it on the row",
                row.dismissed().isEmpty() && kinds(row.row()).contains(Alerts.Kind.LAND) && kinds(row.row()).contains(Alerts.Kind.CELLS));

        // The city's own month keeps the rule: a founded city's month takes the standings.
        int taken = back.getAlerts().takenMonth();
        quietly(() -> back.simulateMonths(1));
        assertTrue("the loaded city's month takes the standings on", back.getAlerts().takenMonth() == taken + 1);

        // Another city is another row.
        quietly(city::newGame);
        assertTrue("a new city starts with none", city.getAlerts().all().isEmpty() && city.getInbox().stories().isEmpty());
    }

    static Alerts.Standing standing(Game g, Alerts.Kind kind) {
        for (Alerts.Standing s : g.getAlerts().all()) if (s.kind() == kind) return s;
        return null;
    }

    /* =====================================================================
       9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND
       ===================================================================== */

    /** What the header's list showed, and the kind each row is now; CARE is told by its care type. */
    static final Map<CityNeeds.Kind, List<Alerts.Kind>> NEEDS_YOU = new EnumMap<>(Map.ofEntries(
            Map.entry(CityNeeds.Kind.POWER, List.of(Alerts.Kind.POWER)),
            Map.entry(CityNeeds.Kind.WATER, List.of(Alerts.Kind.WATER)),
            Map.entry(CityNeeds.Kind.ROADS, List.of(Alerts.Kind.STREETS)),
            Map.entry(CityNeeds.Kind.HIGHWAYS, List.of(Alerts.Kind.HIGHWAYS)),
            Map.entry(CityNeeds.Kind.CARE, List.of(Alerts.Kind.GENERAL_CARE, Alerts.Kind.CHILDCARE, Alerts.Kind.SENIOR_CARE)),
            Map.entry(CityNeeds.Kind.DEAD, List.of(Alerts.Kind.DEAD)),
            Map.entry(CityNeeds.Kind.PLOTS, List.of(Alerts.Kind.PLOTS)),
            Map.entry(CityNeeds.Kind.BASIC_SCHOOLS, List.of(Alerts.Kind.SCHOOLS)),
            Map.entry(CityNeeds.Kind.HIGHER_SCHOOL, List.of(Alerts.Kind.COLLEGES)),
            Map.entry(CityNeeds.Kind.CRIME, List.of(Alerts.Kind.CRIME)),
            Map.entry(CityNeeds.Kind.CELLS, List.of(Alerts.Kind.CELLS)),
            Map.entry(CityNeeds.Kind.HOMES, List.of(Alerts.Kind.HOMES)),
            Map.entry(CityNeeds.Kind.FOOD, List.of(Alerts.Kind.FOOD)),
            Map.entry(CityNeeds.Kind.GROUND, List.of(Alerts.Kind.LAND)),
            Map.entry(CityNeeds.Kind.BUILDERS, List.of(Alerts.Kind.BUILDERS)),
            Map.entry(CityNeeds.Kind.TREASURY, List.of(Alerts.Kind.TREASURY)),
            Map.entry(CityNeeds.Kind.BANK, List.of(Alerts.Kind.BANK)),
            Map.entry(CityNeeds.Kind.BORROWING, List.of(Alerts.Kind.BORROWING)),
            Map.entry(CityNeeds.Kind.FALLS_DUE, List.of(Alerts.Kind.FALLS_DUE)),
            Map.entry(CityNeeds.Kind.PENSIONS, List.of(Alerts.Kind.PENSIONS)),
            Map.entry(CityNeeds.Kind.WAGES, List.of(Alerts.Kind.WAGES)),
            Map.entry(CityNeeds.Kind.BUDGET, List.of(Alerts.Kind.BUDGET)),
            Map.entry(CityNeeds.Kind.PRICES, List.of(Alerts.Kind.PRICES))));

    /** The inbox's standing notices, and the kinds each is now: what a toast told. */
    static final Map<String, List<Alerts.Kind>> NOTICES = Map.ofEntries(
            Map.entry("shedding", List.of(Alerts.Kind.BUILDERS)),
            Map.entry("landlock", List.of(Alerts.Kind.LAND)),
            Map.entry("bank", List.of(Alerts.Kind.BANK)),
            Map.entry("defaults", List.of(Alerts.Kind.BUSTS)),
            Map.entry("healthcare", List.of(Alerts.Kind.GENERAL_CARE, Alerts.Kind.CHILDCARE, Alerts.Kind.SENIOR_CARE, Alerts.Kind.DEAD)),
            Map.entry("crime", List.of(Alerts.Kind.CRIME, Alerts.Kind.CELLS)),
            Map.entry("influenza", List.of(Alerts.Kind.DISEASE)),
            Map.entry("overtime", List.of(Alerts.Kind.OVERTIME)),
            Map.entry("autobuild", List.of(Alerts.Kind.AUTO_BUILD)),
            Map.entry("autosave", List.of(Alerts.Kind.AUTOSAVE)),
            Map.entry("autosave-attempt", List.of(Alerts.Kind.AUTOSAVE)),
            Map.entry("autosave-paused", List.of(Alerts.Kind.AUTOSAVE)),
            Map.entry("saved-history", List.of(Alerts.Kind.AUTOSAVE)),
            Map.entry(LandmassView.noticeKey(3), List.of(Alerts.Kind.ISLANDS)),
            Map.entry(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.BROKE, List.of(Alerts.Kind.WEALTH)),
            Map.entry(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.THIN, List.of(Alerts.Kind.WEALTH)),
            Map.entry(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.HOARDING, List.of(Alerts.Kind.WEALTH)));

    /** What stays a letter: it happened, it is read once, and it is never a mark. */
    static final List<String> LETTERS = List.of("resolved", "preferred", "demolished", "autobuild-land", "autobuild-ask",
            "gold:" + ForeignAccounts.GoldEvent.values()[1], "found:x", Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.SOUND);

    static Game everyWarning() {
        out.println("\n--- 9. every one of today's warnings has its kind ---");

        for (CityNeeds.Kind k : CityNeeds.Kind.values()) {
            // The sidebar's own two (UX4) are on no list: NeedsBarCheck holds measure() to it.
            if (!k.listed()) assertTrue("the sidebar's " + k + " is no row of the list's, and has none", !NEEDS_YOU.containsKey(k));
            else assertTrue("the list's " + k + " row has a kind", NEEDS_YOU.containsKey(k) && !NEEDS_YOU.get(k).isEmpty());
        }
        for (Map.Entry<String, List<Alerts.Kind>> e : NOTICES.entrySet()) {
            report("the notice \"" + e.getKey() + "\" is told by its kinds", Alerts.kindsOf(e.getKey()).equals(e.getValue())
                    && !Alerts.isLetter(new Notice(e.getKey(), "t", List.of(), 1)), Alerts.kindsOf(e.getKey()).toString());
        }
        for (String key : LETTERS) {
            assertTrue("\"" + key + "\" stays a letter", Alerts.kindsOf(key).isEmpty() && Alerts.isLetter(new Notice(key, "t", List.of(), 1)));
        }

        // Nothing holds in a city that has just opened but what the fixture does to it.
        Game quietCity = founded("quiet");
        List<Alerts.Kind> founding = kinds(quietCity.getAlerts().view(quietCity).row());
        report("a city that has just been founded has no alert", founding.isEmpty(), founding.toString());

        Set<Alerts.Kind> caused = new HashSet<>();
        for (Alerts.Kind kind : Alerts.Kind.values()) {
            Game city = founded(kind.name().toLowerCase());
            Alerts.Reading before = of(city, kind);
            Alerts.Reading after;
            try {
                after = cause(city, kind);
            } catch (RuntimeException e) {
                report(kind + ": the fixture runs", false, String.valueOf(e));
                continue;
            }
            report(kind + ": not held in the founded city, held once it is caused, on the row with a page",
                    !before.holds() && after.holds() && kinds(city.getAlerts().view(city).row()).contains(kind) && !after.pages().isEmpty(),
                    (before.holds() ? "held before; " : "") + (after.holds() ? "" : "NOT HELD; ") + (after.bad() ? "bad" : "warning") + " [" + after.title() + "] "
                            + after.line() + (after.hasFigure() ? " | " + after.figure() + ", step " + after.step() : ""));
            assertTrue("   its title and line say something, its step is at least one, its page has a name",
                    !after.title().isEmpty() && !after.line().isEmpty() && after.step() >= 1 && !kind.label().isEmpty() && !kind.means().isEmpty()
                            && after.pages().stream().allMatch(p -> !p.label(city).isEmpty()));
            if (after.hasFigure() && !Double.isNaN(after.value())) {
                boolean rising = true;
                for (int i = 1; i < after.steps().length; i++) {
                    rising &= after.higherWorse() ? after.steps()[i] > after.steps()[i - 1] : after.steps()[i] < after.steps()[i - 1];
                }
                report("   its steps worsen one after the other, and the figure is past the first", rising && (after.crossed() >= 1 || after.atLeast() > 1),
                        Arrays.toString(after.steps()) + " at " + after.value());
            }
            String apart = apart(city);
            report("   the city's marks and its circles are one verdict", apart == null, apart == null ? "" : apart);
            if (after.holds()) caused.add(kind);
        }
        assertTrue("every kind was caused", caused.size() == Alerts.Kind.values().length);

        Game wave = founded("flu-words");
        set(wave.getHealth(), "influenzaRate", .088);
        set(wave.getHealth(), "sickRate", .31);
        double[] lastDeaths = (double[]) get(wave.getCausesOfDeath(), "lastDeaths");
        lastDeaths[CausesOfDeath.Cause.INFLUENZA.ordinal()] = .25;
        wave.getInbox().takeMonth(wave);
        wave.getAlerts().take(List.of(of(wave, Alerts.Kind.DISEASE)), wave.getMonth() - 1, wave.getInbox());
        set(wave.getHealth(), "sickRate", .33);
        wave.getAlerts().takeMonth(wave);
        Alerts.Reading flu = of(wave, Alerts.Kind.DISEASE);
        assertTrue("the calendar wave names the workforce share off sick with influenza and opens Services: Health",
                flu.holds() && flu.figure().equals("8.8%") && flu.line().contains("of the workforce off sick with influenza")
                        && flu.line().contains("historical calendar") && flu.pages().equals(List.of(Alerts.Page.HEALTH)));
        assertTrue("the sickness trend records all causes and its thresholds use that same share",
                Arrays.equals(standing(wave, Alerts.Kind.DISEASE).trend(), new double[] {.31, .33})
                        && flu.crossedWords().equals("30.0%") && flu.nextWords().equals("50.0%"));
        assertTrue("the influenza notice says fewer than one modeled death when the positive count is below half",
                String.join(" ", wave.getInbox().live("influenza").getBody()).contains("Fewer than one modeled death this month."));
        set(wave.getHealth(), "outbreakSeverity", .1);
        set(wave.getHealth(), "outbreakStarted", wave.getMonth());
        assertTrue("a coincident ordinary outbreak still offers Build: healthcare", of(wave, Alerts.Kind.DISEASE).pages()
                .equals(List.of(Alerts.Page.HEALTH, Alerts.Page.HEALTHCARE)));

        // The rows the list shows and the alerts that hold are the same rows, in a city with many.
        Game town = town("many", 5);
        EnumSet<Alerts.Kind> holds = EnumSet.noneOf(Alerts.Kind.class);
        for (Alerts.Reading r : Alerts.measure(town)) if (r.holds()) holds.add(r.kind());
        boolean all = true;
        int rows = 0;
        for (CityNeeds.Need n : CityNeeds.needsYou(town)) {
            rows++;
            all &= holds.contains(markOf(n));
        }
        report("every row the list shows in a town of homes alone is an alert", all && rows > 1, rows + " rows, " + holds);

        // The bank's card, Trade's four: the sentence the page's own gauge keeps is the alert's.
        Game abroad = founded("abroad");
        cause(abroad, Alerts.Kind.MONEY_LEAVING);
        set(abroad.getCapitalFlows(), "panicUntil", abroad.getMonth() + 5);
        set(abroad.getCapitalFlows(), "lastMonth", abroad.getMonth());
        Alerts.Reading leaving = of(abroad, Alerts.Kind.MONEY_LEAVING);
        assertTrue("money leaving and hot money barely backed are one mark, counted two", leaving.holds() && leaving.count() == 2
                && leaving.title().equals("The money is leaving"));

        // A letter arrives and no mark does; opening a mark reads what it is told by.
        Game mail = founded("mail");
        mail.getInbox().all().add(new Notice("demolished", "A demolition is done", List.of("It is done."), mail.getMonth()));
        assertTrue("a letter is in the envelope and on no row", mail.getInbox().unreadLetters() == 1 && mail.getInbox().lettersNewestFirst().size() == 1
                && mail.getAlerts().view(mail).row().isEmpty());
        mail.getInbox().all().add(new Notice("overtime", "Overtime", List.of("It costs."), mail.getMonth()));
        assertTrue("a condition's notice is on the row and not in the envelope",
                kinds(mail.getAlerts().view(mail).row()).equals(List.of(Alerts.Kind.OVERTIME)) && mail.getInbox().unreadLetters() == 1);
        assertTrue("it stops the clock until it is seen", mail.getInbox().urgent() != null);
        mail.getAlerts().seen(mail, Alerts.Kind.OVERTIME);
        assertTrue("and not after its mark was opened", mail.getInbox().urgent() == null || !"overtime".equals(mail.getInbox().urgent().getKey()));
        return wave;
    }

    /* =====================================================================
       10. A CURRENCY REFORM
       ===================================================================== */

    /** The reform's factor. */
    static final double LOP = 100;

    /** A city with tax, its treasury overdrawn past two steps for months and put away; then its currency reformed. */
    record Reformed(Game city, Alerts.Standing before, Alerts.Reading read, Alerts.Standing after, boolean done) { }

    static Reformed reformed(String label, GameFiles files) {
        Game[] city = new Game[1];
        quietly(() -> {
            Game g = city[0] = new Game(files);
            g.newGame();
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 50_000_000L);
            g.getBuildingManager().addStack(template(g, "House"), 900, true);
            g.simulateMonths(5);
            for (int i = 0; i < 3; i++) {
                g.setCashForTest(-4 * CityNeeds.taxRaised(g));
                g.getAlerts().takeMonth(g);
                g.simulateMonths(1);
            }
            g.setCashForTest(-4 * CityNeeds.taxRaised(g));
            g.getAlerts().takeMonth(g);
            g.getAlerts().dismiss(g, Alerts.Kind.TREASURY);
        });
        Game g = city[0];
        Alerts.Standing before = standing(g, Alerts.Kind.TREASURY).copy();
        boolean[] done = {false};
        quietly(() -> done[0] = g.reformCurrencyForTest(LOP));
        return new Reformed(g, before, of(g, Alerts.Kind.TREASURY), standing(g, Alerts.Kind.TREASURY), done[0]);
    }

    /** The treasury's months a hundredth of what they were, the dismissal and its step unmoved. */
    static boolean scaled(Alerts.Standing before, Alerts.Standing after) {
        if (after == null || before.trend().length != after.trend().length || before.trend().length < 4) return false;
        boolean same = after.isDismissed() && after.dismissedStep() == before.dismissedStep() && after.dismissedBad() == before.dismissedBad()
                && after.dismissedMonth() == before.dismissedMonth() && after.step() == before.step();
        for (int i = 0; i < before.trend().length; i++) {
            double was = before.trend()[i], now = after.trend()[i];
            same &= Double.isNaN(was) ? Double.isNaN(now) : Math.abs(now - was / LOP) <= 1e-9 * Math.max(1, Math.abs(was));
        }
        return same;
    }

    static void aReform() {
        out.println("\n--- 10. a currency reform divides its figures in money, and only those ---");
        Reformed r = reformed("reform", GameFiles.scratch("alerts-reform"));
        report("fixture: the city has tax, its treasury is overdrawn and put away past two steps, and it reforms",
                r.done() && r.before().isDismissed() && r.before().dismissedStep() >= 3 && r.before().trend().length >= 4 && CityNeeds.taxRaised(r.city()) > 0,
                "step " + r.before().dismissedStep() + ", a month's tax " + CityNeeds.taxRaised(r.city()) + " after it");
        report("the treasury's months are in the new money, the dismissal and its step where they were", scaled(r.before(), r.after()),
                Arrays.toString(r.before().trend()) + " to " + Arrays.toString(r.after().trend()));
        Alerts.Reading read = r.read();
        double[] trend = r.after().trend();
        double last = trend[trend.length - 1];
        report("its last month is the figure the reading gives now, at the same step against the reading's own lines",
                Math.abs(last - read.value()) <= 1e-9 * Math.abs(read.value()) && read.step() == r.before().step(), last + " against " + read.value() + ", step " + read.step());
        assertTrue("a reform brings no dismissed alert back and tells no story", kinds(r.city().getAlerts().view(r.city()).dismissed()).contains(Alerts.Kind.TREASURY)
                && said(r.city().getInbox(), Alerts.Kind.TREASURY).get(said(r.city().getInbox(), Alerts.Kind.TREASURY).size() - 1).equals(Inbox.AlertStory.DISMISSED));
        // A city no tax is raised in yet: its lines are a dollar of its founding money, which a reform divides with the rest.
        Game bare = founded("reform-bare");
        bare.setCashForTest(-5);
        int step = of(bare, Alerts.Kind.TREASURY).step();
        boolean[] lopped = {false};
        quietly(() -> lopped[0] = bare.reformCurrencyForTest(LOP));
        report("a treasury with no tax behind it stands at the same step before a reform and after", lopped[0] && step > 1 && of(bare, Alerts.Kind.TREASURY).step() == step,
                "step " + step + ", then " + of(bare, Alerts.Kind.TREASURY).step());
        boolean right = true;
        StringBuilder wrong = new StringBuilder();
        for (Alerts.Kind kind : Alerts.Kind.values()) {
            Alerts.Reading one = of(r.city(), kind);
            if (one.hasFigure() && (one.unit() == Alerts.Unit.MONEY) != Alerts.inMoney(kind)) { right = false; wrong.append(' ').append(kind); }
        }
        report("the kinds it divides are the ones whose figure is in money", right, wrong.toString());
    }

    /** SaveFileCheck: a treasury's dismissed alert reformed in the middle crosses a save, in the new money. */
    static boolean saveChecks() {
        GameFiles files = GameFiles.scratch("alerts-reform-save");
        Reformed r = reformed("reform-save", files);
        Game city = r.city();
        Game[] back = new Game[1];
        boolean[] wrote = new boolean[1];
        quietly(() -> {
            wrote[0] = city.saveGame(1, "alerts-reform").ok;
            back[0] = new Game(files);
            back[0].loadGameSave(1);
        });
        if (!wrote[0] || !r.done()) return false;
        Alerts.Standing read = standing(back[0], Alerts.Kind.TREASURY), live = r.after();
        return scaled(r.before(), read) && scaled(r.before(), live) && Arrays.equals(read.trend(), live.trend())
                && kinds(back[0].getAlerts().view(back[0]).dismissed()).contains(Alerts.Kind.TREASURY);
    }

    /* =====================================================================
       11. A MONTH WITH NO FIGURE IS A GAP
       ===================================================================== */
    static void gaps() {
        out.println("\n--- 11. a month with no figure is a gap in its line ---");
        Alerts.Reading silent = new Alerts.Reading(Alerts.Kind.WATER, false, false, Double.NaN, new double[0], true, 1, Alerts.Unit.NONE, "", "", 1, List.of(), null, List.of());
        Alerts.Reading blank = reading(Alerts.Kind.WATER, true, false, Double.NaN);
        Inbox inbox = new Inbox();
        Alerts alerts = new Alerts();
        int month = live(alerts, inbox, 1, 12, 13);
        alerts.take(List.of(silent), month++, inbox);
        alerts.take(List.of(blank), month++, inbox);
        alerts.take(List.of(water(14)), month, inbox);
        double[] t = alerts.all().get(0).trend();
        report("a month the city has no such figure, and one it has and cannot read, each keep their place in the line",
                Arrays.equals(t, new double[] {12, 13, Double.NaN, Double.NaN, 14}), Arrays.toString(t));
        alerts.take(List.of(water(15)), month, inbox);
        assertTrue("a month taken twice, figure or not, stays one point", Arrays.equals(alerts.all().get(0).trend(), new double[] {12, 13, Double.NaN, Double.NaN, 15}));
        alerts.take(List.of(silent), month, inbox);
        assertTrue("...and the second with none takes the point back", Arrays.equals(alerts.all().get(0).trend(), new double[] {12, 13, Double.NaN, Double.NaN, Double.NaN}));
        Alerts skipped = new Alerts();
        skipped.take(List.of(water(12)), 1, inbox);
        skipped.take(List.of(water(14)), 4, inbox);
        assertTrue("months it was not told of are gaps too", Arrays.equals(skipped.all().get(0).trend(), new double[] {12, Double.NaN, Double.NaN, 14}));
        Alerts nothing = new Alerts();
        nothing.take(List.of(silent), 1, inbox);
        assertTrue("a kind that has never had a figure keeps no months", nothing.all().isEmpty());
        Alerts held = new Alerts();
        held.take(List.of(reading(Alerts.Kind.WATER, true, false, 12)), 1, inbox);
        for (int i = 2; i <= 40; i++) held.take(List.of(silent), i, inbox);
        assertTrue("a line is never longer than two years", held.all().get(0).trend().length == Alerts.TREND_MONTHS);
    }

    /* =====================================================================
       12. THE SUGGESTION IS THE ALERT'S OWN NEED'S
       ===================================================================== */

    /** A suggestion of Build's for a measure, and nothing else of it. */
    static BuildAdvice.Suggestion suggestion(BuildAdvice.Measure m) {
        return new BuildAdvice.Suggestion(null, m, null, 1, 1, 0, 0, 0, 0, true, false, 0, 0, 0, null, 0, 0, 0, 0, null, 0, null, 0, false, null, null);
    }

    static CityNeeds.Need need(CityNeeds.Kind kind, CareType care, EducationType school, boolean wires) {
        return new CityNeeds.Need("n", "r", 2, 0, kind, CityNeeds.Go.HEALTHCARE, care, school, .1, .9, .5, false, 0, 0, 0, 0, wires);
    }

    static Alerts.Reading reads(CityNeeds.Need need) {
        return new Alerts.Reading(Alerts.Kind.CHILDCARE, true, true, .1, new double[] {.5}, false, 1, Alerts.Unit.SHARE, "t", "l", 1, List.of(), need, List.of());
    }

    static void theAdviceIsTheNeeds() {
        out.println("\n--- 12. what to do is Build's suggestion for the same measure, not one like it ---");
        CareType no = CareType.NONE;
        EducationType none = EducationType.NONE;
        Map<String, List<CityNeeds.Need>> shared = new java.util.LinkedHashMap<>();
        List<CityNeeds.Need> cares = new ArrayList<>(), basic = new ArrayList<>(), higher = new ArrayList<>();
        for (BuildAdvice.Measure m : BuildAdvice.measuresOf(BuildAdvice.HEALTHCARE)) {
            if (m.kind() == BuildAdvice.Kind.CARE) cares.add(need(CityNeeds.Kind.CARE, m.care(), none, false));
        }
        for (BuildAdvice.Measure m : BuildAdvice.measuresOf(BuildAdvice.EDUCATION)) {
            basic.add(need(CityNeeds.Kind.BASIC_SCHOOLS, no, m.school(), false));
            higher.add(need(CityNeeds.Kind.HIGHER_SCHOOL, no, m.school(), false));
        }
        shared.put("the kinds of care", cares);
        shared.put("the basic schools", basic);
        shared.put("the higher schools", higher);
        shared.put("the plants and the wires", List.of(need(CityNeeds.Kind.POWER, no, none, false), need(CityNeeds.Kind.POWER, no, none, true)));
        shared.put("the burials and the plots", List.of(need(CityNeeds.Kind.DEAD, no, none, false), need(CityNeeds.Kind.PLOTS, no, none, false)));
        assertTrue("fixture: three kinds of care and at least two schools share a kind", cares.size() == 3 && basic.size() >= 2);
        shared.forEach((name, all) -> {
            boolean own = true, others = true;
            for (CityNeeds.Need n : all) {
                BuildAdvice.Measure mine = BuildAdvice.measureOf(n);
                List<BuildAdvice.Suggestion> theirs = new ArrayList<>();
                for (CityNeeds.Need o : all) if (!BuildAdvice.measureOf(o).equals(mine)) theirs.add(suggestion(BuildAdvice.measureOf(o)));
                // Its own comes last, past every other that shares its kind.
                List<BuildAdvice.Suggestion> every = new ArrayList<>(theirs);
                every.add(suggestion(mine));
                BuildAdvice.Suggestion got = reads(n).answeredBy(every);
                own &= got != null && got.measure().equals(mine);
                others &= !theirs.isEmpty() && reads(n).answeredBy(theirs) == null;
            }
            assertTrue(name + ": each is answered by its own, and by none of the others'", own && others);
        });
        List<BuildAdvice.Suggestion> power = List.of(suggestion(BuildAdvice.Measure.of(BuildAdvice.Kind.POWER)));
        assertTrue("a reading with no need, or with one the city builds nothing for, has none", reads(null).answeredBy(power) == null
                && reads(need(CityNeeds.Kind.TREASURY, no, none, false)).answeredBy(power) == null);
    }

    /* =====================================================================
       13. ONE VERDICT: THE MARK, THE CIRCLE AND THE ROW (UX17)
       ===================================================================== */

    /** The mark a need is told by; null for the freight, which is the investors' and has a circle and no mark. */
    static Alerts.Kind markOf(CityNeeds.Need n) {
        switch (n.kind()) {
            case FREIGHT: return null;
            case JOBS:    return Alerts.Kind.OUT_OF_WORK;
            case CARE:    return n.care() == CareType.GENERAL ? Alerts.Kind.GENERAL_CARE : n.care() == CareType.CHILDCARE ? Alerts.Kind.CHILDCARE : Alerts.Kind.SENIOR_CARE;
            default:      return NEEDS_YOU.get(n.kind()).get(0);
        }
    }

    static Map<Alerts.Kind, Alerts.Reading> marks(Game g) {
        Map<Alerts.Kind, Alerts.Reading> all = new EnumMap<>(Alerts.Kind.class);
        for (Alerts.Reading r : Alerts.measure(g)) all.put(r.kind(), r);
        return all;
    }

    static String tone(boolean holds, boolean bad) { return !holds ? "none" : bad ? "red" : "amber"; }

    /** Where a city's marks and its circles, rows and list part, or null: a mark red and its need not, or its need red and it not; a red circle over a mark that is not; a listed row with no mark. */
    static String apart(Game g) {
        Map<Alerts.Kind, Alerts.Reading> marks = marks(g);
        for (Alerts.Reading r : marks.values()) {
            if (r.holds() && r.need() != null && r.bad() != (r.need().verdictLevel() == 2)) {
                return r.kind() + ": the mark is " + tone(true, r.bad()) + " over a verdict of " + r.need().verdictLevel() + " (" + r.line() + ")";
            }
        }
        List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        for (CityNeeds.Need n : all) {
            Alerts.Reading r = marks.get(markOf(n));
            if (n.verdictLevel() == 2 && !(r.holds() && r.bad())) return n.label() + " is red and its mark is " + tone(r.holds(), r.bad()) + " (" + n.reading() + ")";
            if (n.level() > 0 && !r.holds()) return n.label() + " is listed and has no mark (" + n.reading() + ")";
        }
        for (CityNeeds.Ring ring : CityNeeds.rings(g, all, CityNeeds.PLAIN)) {
            Alerts.Kind k = ring.need() == null ? null : markOf(ring.need());
            if (k == null) continue;
            Alerts.Reading r = marks.get(k);
            if ((ring.met().level() == 2) != (r.holds() && r.bad())) {
                return "the " + ring.circle() + " circle is " + (ring.met().level() == 2 ? "red" : "not red") + " (" + ring.figure() + ") and its mark " + tone(r.holds(), r.bad());
            }
        }
        return null;
    }

    static CityNeeds.Need row(Game g, CityNeeds.Kind kind) {
        for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) if (n.kind() == kind) return n;
        throw new IllegalStateException("no row of " + kind);
    }

    static CityNeeds.Ring circle(Game g, CityNeeds.Circle c) {
        for (CityNeeds.Ring r : CityNeeds.rings(g, CityNeeds.measure(g, CityNeeds.PLAIN), CityNeeds.PLAIN)) if (r.circle() == c) return r;
        throw new IllegalStateException("no circle " + c);
    }

    /** The city's streets, water or power serving this share of what is asked of them. */
    static void serve(Game g, CityNeeds.Kind kind, double share) {
        UtilitiesHandler uh = g.getServicesManager().getUtilitiesHandler();
        InfrastructureManager roads = g.getInfrastructureManager();
        quietly(() -> {
            switch (kind) {
                case WATER -> set(uh, "waterConsumption", uh.getWaterProduction() / share);
                case ROADS -> {
                    double want = roads.getStreetCapacity() / share;
                    set(roads, "load", want);
                    for (int i = 0; i < 3; i++) set(roads, "load", AlertsCheck.<Double>get(roads, "load") * want / roads.getStreetLoad());
                }
                // The peak hour follows the month's draw: scaled to it until it serves the share.
                default -> {
                    uh.setWattsConsumption(uh.getProduction());
                    for (int i = 0; i < 6; i++) {
                        CityNeeds.PowerPeak p = CityNeeds.powerPeak(g);
                        uh.setWattsConsumption(uh.getConsumption() * p.supply() / p.demand() / share);
                    }
                    uh.energyRatio = 1;
                }
            }
        });
    }

    /** How many of a served row's steps a share has crossed, as Reading.crossed() counts them. */
    static int crossed(double[] steps, double share) {
        int n = 0;
        for (double s : steps) if (share <= s) n++;
        return n;
    }

    static void oneVerdict() {
        out.println("\n--- 13. one verdict: the mark, the circle and the row ---");

        // A month of it, so that its plants and its works have run.
        Game served = founded("served");
        quietly(() -> served.simulateMonths(1));
        for (CityNeeds.Kind kind : List.of(CityNeeds.Kind.ROADS, CityNeeds.Kind.WATER, CityNeeds.Kind.POWER)) {
            Alerts.Kind k = NEEDS_YOU.get(kind).get(0);
            CityNeeds.Circle c = kind == CityNeeds.Kind.ROADS ? CityNeeds.Circle.STREETS : kind == CityNeeds.Kind.WATER ? CityNeeds.Circle.WATER : CityNeeds.Circle.POWER;
            String wrong = null, stepless = null, off = null;
            boolean red = false, amber = false, none = false;
            Alerts.Reading was = null;
            for (int p = 300; p >= 10; p--) {
                serve(served, kind, p / 100.0);
                if (p == 100) serve(served, kind, 1.0005);   // on the line a rounding decides it; its two sides are read
                Alerts.Reading r = marks(served).get(k);
                double share = row(served, kind).met().share();
                if (Math.abs(share - p / 100.0) > .002 && off == null) off = p + "% reads " + share;
                String a = apart(served);
                if (a != null && wrong == null) wrong = "at " + p + "%: " + a;
                if (was != null && r.bad() && !was.bad() && r.step() <= was.step() && stepless == null) stepless = "at " + p + "% red at step " + r.step();
                red |= r.holds() && r.bad();
                amber |= r.holds() && !r.bad();
                none |= !r.holds();
                was = r;
            }
            report("fixture: the " + c.word().toLowerCase() + " serve what they are set to, from 300% to 10%: no mark, an amber one and a red one", off == null && red && amber && none, off == null ? "" : off);
            report("at every share the mark is red exactly while the circle and the row are", wrong == null, wrong == null ? "" : wrong);
            report("...and turning red is a step of its figure", stepless == null, stepless == null ? "" : stepless);
            double[] steps = was.steps();
            report("...that step is crossed under 100% and not at it, where the circle is still tight", crossed(steps, 1) == crossed(steps, 1.01) && crossed(steps, .9999) == crossed(steps, 1) + 1,
                    crossed(steps, 1.01) + " at 101%, " + crossed(steps, 1) + " at 100%, " + crossed(steps, .9999) + " under it");
        }
        for (double share : new double[] {1.04, 1.08, 1.10}) {
            serve(served, CityNeeds.Kind.ROADS, share);
            Alerts.Reading r = marks(served).get(Alerts.Kind.STREETS);
            CityNeeds.Ring ring = circle(served, CityNeeds.Circle.STREETS);
            report("streets at " + CityNeeds.servedPct(share) + ": an amber mark, \"tight\", beside the amber circle", r.holds() && !r.bad() && r.title().equals("The streets are tight")
                    && ring.met().level() == 1 && ring.figure().endsWith(CityNeeds.TIGHT), tone(r.holds(), r.bad()) + " \"" + r.title() + "\" beside \"" + ring.figure() + "\" of level " + ring.met().level());
        }

        // Put away while it is tight, it is back under the whole of it, and not before.
        serve(served, CityNeeds.Kind.ROADS, 1.08);
        Alerts.Reading tight = marks(served).get(Alerts.Kind.STREETS);
        Alerts away = new Alerts();
        Inbox mail = new Inbox();
        away.take(List.of(tight), 1, mail);
        away.dismiss(tight, 1, mail);
        serve(served, CityNeeds.Kind.ROADS, 1.01);
        boolean held = putAway(away, marks(served).get(Alerts.Kind.STREETS), 2);
        serve(served, CityNeeds.Kind.ROADS, .99);
        assertTrue("streets put away at 108% are out at 101% and back at 99%, red", held && onRow(away, marks(served).get(Alerts.Kind.STREETS), 3) && marks(served).get(Alerts.Kind.STREETS).bad());

        // What is on site for it changes the list, not the colour; and when it opens nothing that was put away comes back.
        Map<Alerts.Kind, String> answers = new java.util.LinkedHashMap<>();
        answers.put(Alerts.Kind.POWER, "Coal Power Plant");
        answers.put(Alerts.Kind.WATER, "Water Treatment Plant");
        answers.put(Alerts.Kind.STREETS, "Gravel Road");
        answers.put(Alerts.Kind.DEAD, "Crematorium");
        answers.put(Alerts.Kind.CRIME, "Police Station");
        answers.put(Alerts.Kind.CELLS, "Jail");
        answers.put(Alerts.Kind.HOMES, "House");
        answers.put(Alerts.Kind.COLLEGES, "Community College");
        for (Map.Entry<Alerts.Kind, String> e : answers.entrySet()) {
            Game g = founded("site-" + e.getKey().name().toLowerCase());
            Alerts.Reading before = cause(g, e.getKey());
            // Short of power by the wires, it is the grid's units that answer it.
            String name = before.need().wires() ? g.getBuildingManager().getTemplate(Substations.DISTRIBUTION_ID).getName() : e.getValue();
            quietly(() -> g.getBuildingManager().addStack(template(g, name), 1, false));
            // The colleges' mark is of every school above the ladder that is listed (here the university and the medical school too):
            // each has its own on site, so not one of them is left red on the list.
            boolean every = e.getKey() == Alerts.Kind.COLLEGES;
            if (every) for (CityNeeds.Need n : CityNeeds.measure(g, CityNeeds.PLAIN)) {
                if (n.kind() != CityNeeds.Kind.HIGHER_SCHOOL || n.onSite() > 0) continue;
                BuildingsTemplate school = g.getBuildingManager().getTemplates().stream().filter(t -> t.getTeaches() == n.school()).findFirst().orElseThrow();
                quietly(() -> g.getBuildingManager().addStack(school, 1, false));
            }
            Alerts.Reading on = of(g, e.getKey());
            String a = apart(g);
            boolean eased = !every || CityNeeds.measure(g, CityNeeds.PLAIN).stream().noneMatch(n -> n.kind() == CityNeeds.Kind.HIGHER_SCHOOL && n.level() >= 2);
            report(e.getKey() + ": red, and red with a " + name + (every ? " and each other school listed" : "") + " on site, which eases the list to amber",
                    before.bad() && on.bad() && on.need().onSite() > 0 && eased
                    && on.need().level() == 1 && a == null, "on site " + on.need().onSite() + ", listed at " + on.need().level() + ", " + tone(on.holds(), on.bad()) + (a == null ? "" : "; " + a));
            Alerts put = new Alerts();
            put.take(List.of(on), 1, mail);
            put.dismiss(on, 1, mail);
            assertTrue("...put away with it on site, it stays away when it has opened and the figure is what it was", putAway(put, before, 2));
        }

        // A month's dispatch that left load unserved, over a peak hour that is met.
        Game dark = founded("dark");
        quietly(() -> dark.simulateMonths(1));
        serve(dark, CityNeeds.Kind.POWER, 3);
        dark.getServicesManager().getUtilitiesHandler().energyRatio = .96;
        Alerts.Reading power = marks(dark).get(Alerts.Kind.POWER);
        CityNeeds.Ring ring = circle(dark, CityNeeds.Circle.POWER);
        report("96% of the month's load delivered, 300% at the peak hour: a red mark and a red circle, both at 96%", power.holds() && power.bad() && ring.met().level() == 2
                && power.figure().equals("96%") && ring.figure().equals("96% · short") && power.line().startsWith("96%") && apart(dark) == null,
                tone(power.holds(), power.bad()) + " \"" + power.line() + "\" beside \"" + ring.figure() + "\"");

        // The fee turns away most of a city whose beds are enough: served is who is treated, and the list reads the beds.
        Game dear = founded("dear");
        quietly(() -> dear.simulateMonths(1));
        double people = CareType.GENERAL.populationServed(dear.getCohorts());
        quietly(() -> dear.getBuildingManager().addStack(template(dear, "General Hospital"), 40, true));
        double turned = people * .6;
        AlertsCheck.<double[]>get(dear.getHealthcare(), "offered")[CareType.GENERAL.ordinal()] = people;
        AlertsCheck.<double[]>get(dear.getHealthcare(), "served")[CareType.GENERAL.ordinal()] = people - turned;
        CityNeeds.Need care = row(dear, CityNeeds.Kind.CARE);
        Alerts.Reading doctor = marks(dear).get(Alerts.Kind.GENERAL_CARE);
        report("fixture: general care is off the list and serves 40%, the rest priced out", care.care() == CareType.GENERAL && care.level() == 0 && care.value() >= Inbox.GENERAL_SAID
                && Math.abs(care.met().share() - .4) < .01, care.reading() + ", covers " + care.value() + ", level " + care.level());
        report("...its circle is red, and so is its mark", care.met().level() == 2 && doctor.holds() && doctor.bad() && apart(dear) == null,
                "a verdict of " + care.met().level() + " and the mark " + tone(doctor.holds(), doctor.bad()));

        // The Jobs circle's red is past the share at which nobody moves here for work, and so is the mark's.
        Game idle = founded("idle");
        Alerts.Reading many = cause(idle, Alerts.Kind.OUT_OF_WORK);
        report("out of work past " + Alerts.words(Alerts.Unit.SHARE, CityNeeds.JOBLESS_FAR) + ": the Jobs circle is red and so is its mark",
                circle(idle, CityNeeds.Circle.JOBS).met().level() == 2 && many.holds() && many.bad(), tone(many.holds(), many.bad()) + " beside " + circle(idle, CityNeeds.Circle.JOBS).figure());

        // A first bank on site: what is wrong is still that there is none.
        Game none = founded("no-bank");
        retire(none, t -> t.getName().equals("Commercial Bank"));
        quietly(() -> none.getBuildingManager().addStack(template(none, "Commercial Bank"), 1, false));
        Alerts.Reading bank = marks(none).get(Alerts.Kind.BANK);
        report("a first bank on site: the mark still says there is none, and not that it has lent all it can", bank.holds() && bank.need().onSite() > 0 && bank.title().equals("There is no bank"),
                bank.title() + ", " + bank.line());
        assertTrue("fixture: no operating branch and an empty loan book still give zero strain",
                none.getBank().getBranches() == 0 && none.getBank().getWeightedBook() == 0
                && bank.value() == 0 && bank.valueWords().equals(Alerts.words(Alerts.Unit.SHARE, 0)));
        bankWarning(bank, "There is no bank");
        bankWarning(cause(founded("bank-failure"), Alerts.Kind.BANK), "The bank has failed");
    }

    private static void bankWarning(Alerts.Reading r, String warning) {
        report("the bank warning takes priority on the map and card 6: " + warning,
                r.holds() && r.title().equals(warning) && r.figure().isEmpty()
                && AlertsBench.amberName(r).equals(warning) && AlertsBench.warning(r).equals(warning),
                r.title() + " / " + r.valueWords() + " / " + AlertsBench.amberName(r) + " / " + AlertsBench.warning(r));
    }

    /* =====================================================================
       THE CITIES, AND WHAT CAUSES EACH KIND
       ===================================================================== */

    /** A city founded, before its first month: nobody has arrived, and nothing holds. */
    static Game founded(String label) {
        Game[] g = new Game[1];
        quietly(() -> {
            g[0] = new Game(GameFiles.scratch("alerts-" + label));
            g[0].newGame();
        });
        return g[0];
    }

    /** ...and one given homes for a town and nothing else, and months to fill them: people with no work, no school and no doctor. */
    static Game town(String label, int months) {
        Game g = founded(label);
        quietly(() -> {
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 50_000_000L);
            g.getBuildingManager().addStack(template(g, "House"), 900, true);
            g.simulateMonths(months);
        });
        return g;
    }

    static BuildingsTemplate template(Game g, String name) {
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (t.getName().equals(name)) return t;
        throw new IllegalStateException("no " + name);
    }

    static Alerts.Reading of(Game g, Alerts.Kind kind) {
        for (Alerts.Reading r : Alerts.measure(g)) if (r.kind() == kind) return r;
        throw new IllegalStateException("no reading of " + kind);
    }

    /** Every unit of the buildings a test picks, retired. */
    static void retire(Game g, java.util.function.Predicate<BuildingsTemplate> picked) {
        for (BuildingsTemplate t : new ArrayList<>(g.getBuildingManager().getTemplates())) {
            if (picked.test(t)) g.getBuildingManager().retire(t, Long.MAX_VALUE / 4);
        }
    }

    static Field field(Class<?> type, String name) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException up) {
                // The class above has it.
            }
        }
        throw new IllegalStateException(type.getSimpleName() + " has no field " + name);
    }

    static void set(Object of, String name, Object value) {
        try {
            field(of.getClass(), name).set(of, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    static <T> T get(Object of, String name) {
        try {
            return (T) field(of.getClass(), name).get(of);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The kinds whose condition is measured on people who have arrived, a bank that has opened or a month on record. */
    static final Set<Alerts.Kind> LIVED = EnumSet.of(Alerts.Kind.GENERAL_CARE, Alerts.Kind.CHILDCARE, Alerts.Kind.SENIOR_CARE, Alerts.Kind.SCHOOLS,
            Alerts.Kind.COLLEGES, Alerts.Kind.WAGES, Alerts.Kind.PENSIONS, Alerts.Kind.BANK_MINIMUM, Alerts.Kind.POPULATION, Alerts.Kind.OUTPUT);

    /** One kind's condition caused on a city, and its reading after: the figure itself where a month would overwrite the cause. */
    static Alerts.Reading cause(Game g, Alerts.Kind kind) {
        Inbox inbox = g.getInbox();
        int month = g.getMonth() + (LIVED.contains(kind) ? 1 : 0);
        quietly(() -> {
            // What is measured on people, on a bank or on the record wants a month of them first.
            if (LIVED.contains(kind)) g.simulateMonths(1);
            switch (kind) {
                case POWER -> g.getServicesManager().getUtilitiesHandler().setWattsConsumption(1e9);
                case WATER -> set(g.getServicesManager().getUtilitiesHandler(), "waterConsumption", 1e12);
                case STREETS -> set(g.getInfrastructureManager(), "load", 1e9);
                case HIGHWAYS -> {
                    set(g.getInfrastructureManager(), "load", 1e9);
                    set(g.getInfrastructureManager(), "gateLoad", 9e8);
                }
                // Nobody in the city has a place: what it was founded with is taken from it.
                case GENERAL_CARE, CHILDCARE, SENIOR_CARE -> {
                    set(g.getBuildingManager(), "foundingEndowments", 0L);
                    retire(g, t -> t.getCare() != CareType.NONE);
                }
                case DEAD -> set(g.getHealthcare(), "unburied", 12.0);
                case PLOTS -> set(g.getHealthcare(), "burials", g.getBuildingManager().getCareCapacity(CareType.BURIAL) / 2);
                case DISEASE -> {
                    set(g.getHealth(), "outbreakSeverity", .6);
                    set(g.getHealth(), "outbreakStarted", month);
                    set(g.getHealth(), "sickRate", .09);
                }
                // Its children have a school for one in five.
                case SCHOOLS -> Arrays.fill((double[]) get(g.getEducation(), "coverage"), .2);
                // Fifty thousand with a diploma and nobody trained past it, and hospitals that would hire them.
                case COLLEGES -> {
                    double[] heads = get(g.getPopulationManager(), "skilledHeads");
                    Arrays.fill(heads, 0);
                    heads[WageBand.DIPLOMA.ordinal()] = 50_000;
                    set(g.getPopulationManager(), "workforce", 60_000L);
                    g.getBuildingManager().addStack(template(g, "General Hospital"), 40, true);
                }
                case CRIME -> {
                    set(g.getCrime(), "population", 1_000.0);
                    set(g.getCrime(), "crimes", 100.0);
                }
                case CELLS -> set(g.getCrime(), "notHeld", 40.0);
                case HOMES -> set(g.getFamilies(), "stillUnplaced", 60.0);
                case FOOD -> {
                    set(g.getHouseholdBalance(), "totalPeople", 1_000.0);
                    set(g.getHouseholdBalance(), "measuredPeople", 1_000.0);
                    set(g.getHouseholdBalance(), "hungryPeople", 150.0);
                }
                case LAND -> g.getLandManager().setOwnedSqFt(g.getLandManager().getAllocatedSqFt());
                case ISLANDS -> inbox.all().add(new Notice(LandmassView.noticeKey(3), "An island no port links", List.of("Nothing may be built there."), month));
                case BUILDERS -> g.restoreConstructionShedding(month, 5);
                case OVERTIME -> inbox.all().add(new Notice("overtime", "Overtime now costs more than it gains", List.of("It does."), month));
                case AUTO_BUILD -> {
                    AlertsCheck.<List<MoneyText>>get(g.getAutoBuilder(), "held")
                            .add(MoneyText.text("Power is held back by the budget."));
                    inbox.all().add(new Notice("autobuild", "Automatic building is held back", List.of("Power."), month));
                }
                case TREASURY -> g.setCashForTest(-50);
                case BANK -> set(g.getBank(), "inResolution", true);
                case BANK_MINIMUM -> {
                    Bank bank = g.getBank();
                    double over = bank.equity() - bank.minimumEquity() / 2;
                    set(bank, "unearnedDiscount", (double) get(bank, "unearnedDiscount") + over);
                }
                case BORROWING -> set(g.getDebtManager(), "currentRate", 10.0);
                case FALLS_DUE -> g.getDebtManager().addShortTermTBill(1_000, 2, month);
                case PENSIONS -> {
                    g.getEconomyManager().getTaxPolicy().setPensionReplacement(.5);
                    set(g.getEconomyManager(), "totalContributions", 0.0);
                    set(g.getEconomyManager(), "seniors", 50_000.0);
                    set(g.getEconomyManager().getNationalAccounts(), "retiredGain", -1e6);
                }
                // Every wage on the floor, and people spare in every band.
                case WAGES -> {
                    Arrays.fill((double[]) get(g.getLabourMarket(), "wage"), 0);
                    Arrays.fill((double[]) get(g.getPopulationManager(), "skilledHeads"), 5_000);
                    set(g.getPopulationManager(), "workforce", 50_000L);
                }
                case BUDGET -> set(g.getEconomyManager().getNationalAccounts(), "retiredGain", -1e6);
                case PRICES -> set(g.getExpectations(), "step", -.01);
                case DEFLATION -> {
                    PriceIndex index = g.getPriceIndex();
                    set(index, "monthsSeen", PriceIndex.WINDOW + 1);
                    Arrays.fill((double[]) get(index, "history"), (double) get(index, "index") * 1.25);
                }
                case BUSTS -> {
                    BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
                    AlertsCheck.<Set<String>>get(credit, "restructuredThisMonth").add(credit.sectors()[0]);
                }
                case WEALTH -> inbox.all().add(new Notice(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.HOARDING, "Government wealth: " + GovernmentView.Band.HOARDING.label(), List.of("It hoards."), month));
                case OUT_OF_WORK -> set(g.getPopulationManager(), "workforce", 100_000L);
                case POPULATION -> year(g, "population", 10_000L, 9_000L);
                case OUTPUT -> year(g, "gdp", 10_000.0, 9_000.0);
                case IMPORT_COVER -> set(g.getForeignAccounts(), "importsTrailing", Math.max(1, g.getForeignAccounts().getReserves()));
                case MONEY_LEAVING -> set(g.getCapitalFlows(), "stock", Math.max(1, g.getForeignAccounts().getReserves()) * 12);
                case DOLLAR_DEBT -> set(g.getForeignAccounts(), "foreignDebt", Math.max(1, g.getForeignAccounts().getReserves()) * 3);
                case AUTOSAVE -> inbox.autosavesPaused(month, true, "The disk is full.");
            }
        });
        return of(g, kind);
    }

    /** Three years of the record as a city keeps it, the last of them down from `was` to `is`, prices level. */
    static void year(Game g, String series, Number was, Number is) {
        HistorySave h = g.getHistorySave();
        List<Integer> months = get(h, "month");
        List<Number> values = get(h, series);
        List<Double> prices = get(h, "priceIndex");
        months.clear();
        values.clear();
        prices.clear();
        for (int m = 1; m <= 36; m++) {
            months.add(m);
            values.add(m <= 24 ? was : is);
            prices.add(1.0);
        }
        set(g, "month", 36);
        List<Object> lived = get(g.getEconomyManager().getNationalAccounts(), "history");
        while (lived.size() < 36) lived.add(lived.get(0));
    }

    /* =====================================================================
       14. THE FIGURE THAT HEADS AN ALERT IS THE ONE ITS LINE IS ABOUT (UX23, CHECK 4)
       ===================================================================== */

    static void figures() {
        out.println("\n--- 14. the figure that heads an alert is the one its line is about ---");
        Formats f = Formats.INSTANCE;

        Game roads = founded("check4-highways");
        Alerts.Reading h = cause(roads, Alerts.Kind.HIGHWAYS);
        double through = roads.getInfrastructureManager().getThroughServed();
        report("HIGHWAYS: the figure is the share of through trips on highways, the words its line opens with",
                h.figure().equals(CityNeeds.servedPct(Math.min(1, through))) && h.line().startsWith(h.figure()) && !h.figure().equals(Alerts.words(h.unit(), h.value())), h.figure() + " | " + h.line());
        assertTrue("   and what a month reads is the fill it was: its value and steps are the fill's, whatever is printed", h.unit() == Alerts.Unit.TIMES && h.holds() && h.step() >= 1);

        Game pensions = founded("check4-pensions");
        Alerts.Reading p = cause(pensions, Alerts.Kind.PENSIONS);
        double gap = pensions.getEconomyManager().getPensionShortfall();
        report("PENSIONS: the figure is what is short a month, in money, the words its line opens with",
                p.figure().equals(Alerts.words(Alerts.Unit.MONEY, gap)) && p.line().startsWith(p.figure()) && p.unit() == Alerts.Unit.SHARE, p.figure() + " | " + p.line());

        Game budget = founded("check4-budget");
        Alerts.Reading b = cause(budget, Alerts.Kind.BUDGET);
        double balance = budget.getEconomyManager().getNationalAccounts().getBalance();
        report("BUDGET: the figure is what the budget is short a month, in money, the words its line opens with",
                b.figure().equals(Alerts.words(Alerts.Unit.MONEY, -balance)) && b.line().startsWith(b.figure()) && b.unit() == Alerts.Unit.SHARE, b.figure() + " | " + b.line());

        Game owes = founded("check4-debt");
        Alerts.Reading d = cause(owes, Alerts.Kind.DOLLAR_DEBT);
        report("DOLLAR_DEBT: the figure is what is owed, the sum its line opens with, not the share the reserves hold of it",
                d.figure().equals(f.sum(owes.getForeignAccounts().getForeignDebt())) && d.line().startsWith(d.figure()) && d.unit() == Alerts.Unit.SHARE
                        && Math.abs(d.value() - owes.getForeignAccounts().getReserves() / owes.getForeignAccounts().getForeignDebt()) < 1e-9, d.figure() + " | " + d.line());

        Game abroad = founded("check4-leaving");
        Alerts.Reading thin = cause(abroad, Alerts.Kind.MONEY_LEAVING);
        CapitalFlows hot = abroad.getCapitalFlows();
        set(hot, "panicUntil", abroad.getMonth() + 5);
        set(hot, "lastMonth", abroad.getMonth());
        set(hot, "panicReason", "the currency fell 29% in a year, and only 0% of the money that can leave is backed by reserves");
        Alerts.Reading ran = of(abroad, Alerts.Kind.MONEY_LEAVING);
        report("MONEY_LEAVING stopped by the currency's fall: the figure is that fall, which its line says", ran.figure().equals("29%") && Math.abs(hot.stopFall() - .29) < 1e-9
                && ran.line().contains("fell " + ran.figure()), ran.figure() + " | " + ran.line());
        report("   the backing it was is still its value, and its steps, red and standing are as they were",
                ran.value() == thin.value() && Arrays.equals(ran.steps(), thin.steps()) && ran.bad() == thin.bad() && ran.holds() && ran.unit() == thin.unit(),
                ran.value() + " against " + thin.value());
        set(hot, "panicReason", "the city defaulted abroad, and only 0% of the money that can leave is backed by reserves");
        Alerts.Reading defaulted = of(abroad, Alerts.Kind.MONEY_LEAVING);
        assertTrue("   stopped by anything else it has no fall to name, and prints the backing as before", Double.isNaN(hot.stopFall())
                && defaulted.figure().equals(Alerts.words(defaulted.unit(), defaulted.value())));

        assertTrue("card 6 distinguishes reserve coverage from currency depreciation even when the stop has another cause",
                AlertsBench.warning(thin).equals(thin.figure() + " reserve coverage of short-term capital")
                && AlertsBench.warning(ran).equals("29% currency depreciation")
                && AlertsBench.warning(defaulted).equals(defaulted.figure() + " reserve coverage of short-term capital"));
        Alerts.Reading lending = new Alerts.Reading(Alerts.Kind.BANK, true, false, .97, new double[0], true, 1,
                Alerts.Unit.SHARE, "The bank has lent all it can", "", 1, List.of(Alerts.Page.BANK), null, List.of());
        assertTrue("the amber bank name stands alone and the tutorial labels its share",
                AlertsBench.amberName(lending).equals("bank lending capacity")
                && AlertsBench.warning(lending).equals(lending.figure() + " of bank lending capacity used"));
        String vault = "Trade > The vault and the " + Currency.writing().symbol();
        assertTrue("the three Trade links name today's vault tab and identify their own cards",
                Alerts.Page.RESERVES.destination(abroad).equals(vault + "\nBuy or sell foreign money")
                && Alerts.Page.LEAVING.destination(abroad).equals(vault + "\nThe money that can leave")
                && Alerts.Page.DOLLAR_DEBT.destination(abroad).equals(vault + "\nThe dollar debt"));
        assertTrue("without an unresolved island the link opens Land office",
                Alerts.Page.newestIsland(abroad) < 0 && Alerts.Page.LANDMASS.label(abroad).equals("Land office"));
        assertTrue("the lowest wealth band includes positive net wealth",
                AlertsBench.wealthBand(GovernmentView.bandFor(.05).label()).equals("low net wealth"));

        assertTrue("net wealth includes the fund as well as cash",
                AlertsBench.wealthBand(GovernmentView.Band.HOARDING.label()).equals("high net wealth"));
        for (GovernmentView.Band band : List.of(GovernmentView.Band.BROKE, GovernmentView.Band.HOARDING)) {
            Alerts.Reading wealth = new Alerts.Reading(Alerts.Kind.WEALTH, true, false, Double.NaN, new double[0], false, 1,
                    Alerts.Unit.YEARS, "Government wealth: " + band.label(), "", 1, List.of(Alerts.Page.GOVERNMENT), null, List.of());
            String words = FirstHour.warningWords(abroad, new Alerts.Alert(wealth, null), Alerts.Page.GOVERNMENT);
            assertTrue("map advice names the same net wealth band as the alert chip",
                    words.equals("Government · " + AlertsBench.wealthBand(band.label()) + " · " + Alerts.Page.GOVERNMENT.label(abroad)));
        }
        String deferred = Alerts.deferral("Power: the 20-year bond for 2 plants sold short at its cap of 7.50% (Fill it); "
                + "$50 raised of the $80 the order costs, $30 still to raise. The order waits for the money and the ask is offered again every month.");
        assertTrue("a partial sale preserves every figure and describes a conditional retry",
                deferred.equals("Power: the 20-year bond for 2 plants raised less than required at the yield limit of 7.50% (Fill it) · "
                        + "$50 raised of the $80 the order costs, $30 still to raise. The order needs more funding. "
                        + "The city reviews it each month and may offer more bonds."));
        String wires = "the plants standing and on site already serve all the load the wires will carry"
                + " by its opening, and the wires to carry more could not be ordered with it.";
        String grid = "Existing and planned generation would use all grid capacity at opening."
                + " The city could not order a grid expansion with this project.";
        assertTrue("the grid warning covers both an initial request and a retry with proceeds",
                Alerts.deferral("Power: 2 plants wanted; " + wires).equals("Power: 2 plants requested. " + grid)
                && Alerts.deferral("Power: the ask for 2 plants has $50 raised; " + wires)
                        .equals("Power: the funding request for 2 plants has $50 in proceeds. " + grid));
        for (double prevented : new double[] {0, 5}) {
            var one = new AutoBuilder.Payback(100, 10, 2, 2, prevented);
            MoneyText.Writer w = new MoneyText.Writer();
            String reason = Alerts.deferral(w.keep("Care: 3 clinics wanted; " + AutoBuilder.paybackWords(w, one)).render());
            assertTrue("a multi-unit refusal reports the test of one building and preserves its monthly figures: " + reason,
                    reason.startsWith("Care: 3 clinics requested. For one building,")
                    && reason.contains("Residents served per month · 10 (weighted average over " + BuildAdvice.LIFE_YEARS + " years)")
                    && reason.contains("Monthly revenue per resident · " + DecisionLog.money(2))
                    && reason.contains("Monthly cost per resident · " + DecisionLog.money(2))
                    && reason.contains(DecisionLog.money(100) + " in monthly operating costs.")
                    && (prevented == 0 ? reason.contains("no net benefit") : reason.contains("5% of the")
                        && reason.contains("Avoided output losses per month · " + DecisionLog.money(5))
                        && reason.contains("Net monthly benefit · " + DecisionLog.money(5))));
        }
        assertTrue("an impossible island link is a deferral",
                Alerts.deferral("Island links: North cannot be linked; no crossing.").equals("Island links: North cannot be connected · no crossing.")
                && ham.citybuildersim.ui.FirstHourBench.shortName(Alerts.Kind.AUTO_BUILD).equals("automatic building deferrals"));

        Alerts.Reading plain = water(.3);
        assertTrue("every other kind prints its value in its unit", plain.figure().equals(Alerts.words(plain.unit(), plain.value())) && plain.headline().isEmpty());
    }

    /* =====================================================================
       15. THE GROUPS AND THE THREE ORDERS (UX23)
       ===================================================================== */

    static void groups() {
        out.println("\n--- 15. the open alerts by the page that answers them, by age and worst first ---");
        Game g = town("orders", 5);
        quietly(() -> {
            for (Alerts.Kind k : List.of(Alerts.Kind.POWER, Alerts.Kind.DEAD, Alerts.Kind.CELLS, Alerts.Kind.DOLLAR_DEBT, Alerts.Kind.IMPORT_COVER)) {
                try {
                    cause(g, k);
                } catch (RuntimeException e) {
                    // a kind this city cannot be put into is not this section's
                }
                g.simulateMonths(1);
            }
        });
        Alerts.View view = g.getAlerts().view(g);
        report("there are alerts of more than one colour and group to put in order", view.row().size() >= 4 && view.groups().size() >= 2, view.row().size() + " alerts, " + view.groups().size() + " groups");
        List<Alerts.Group> order = new ArrayList<>();
        int seen = 0;
        boolean inside = true, ordered = true;
        for (Alerts.Cluster c : view.groups()) {
            order.add(c.group());
            seen += c.alerts().size();
            for (Alerts.Alert a : c.alerts()) inside &= Alerts.groupOf(a.kind()) == c.group();
            List<Alerts.Alert> asRow = new ArrayList<>(view.row());
            asRow.removeIf(a -> Alerts.groupOf(a.kind()) != c.group());
            ordered &= asRow.equals(c.alerts());
        }
        assertTrue("every alert of the row is in a group once, the group its kind is in", seen == view.row().size() && inside);
        assertTrue("the groups are in the needs' order, people, services, the ground, the money, the business, the game", order.equals(order.stream().sorted().toList()));
        assertTrue("within a group the alerts keep the row's order: red before amber, the newest first", ordered);
        assertTrue("a group's red and amber are counted by the model", view.groups().stream().allMatch(c -> c.reds() + c.ambers() == c.alerts().size()
                && c.reds() == c.alerts().stream().filter(Alerts.Alert::isBad).count()));
        List<Alerts.Alert> age = view.byAge();
        boolean aged = age.size() == view.row().size() && new ArrayList<>(age).containsAll(view.row());
        for (int i = 1; i < age.size(); i++) aged &= age.get(i - 1).opened() <= age.get(i).opened();
        assertTrue("by age: every alert once, the oldest first", aged);
        List<Alerts.Alert> worst = view.worstFirst();
        boolean worse = worst.size() == view.row().size() && new ArrayList<>(worst).containsAll(view.row());
        for (int i = 1; i < worst.size(); i++) {
            Alerts.Alert a = worst.get(i - 1), z = worst.get(i);
            worse &= a.isBad() || !z.isBad();
            if (a.isBad() == z.isBad()) worse &= a.reading().step() >= z.reading().step();
        }
        assertTrue("worst: red before amber, then by how many steps past", worse);
        Alerts.Alert oldest = view.oldest();
        assertTrue("the oldest is the one that opened first, and the reds and ambers are the row's", oldest != null && view.row().stream().allMatch(a -> a.opened() >= oldest.opened())
                && view.reds() + view.ambers() == view.row().size() && view.open() == view.row().size() + view.dismissed().size()
                && view.openReds() + view.openAmbers() == view.open());
        Set<Alerts.Group> homes = EnumSet.noneOf(Alerts.Group.class);
        for (Alerts.Kind k : Alerts.Kind.values()) homes.add(Alerts.groupOf(k));
        assertTrue("every group has a kind, and a page to link to", homes.size() == Alerts.Group.values().length && Arrays.stream(Alerts.Group.values()).allMatch(x -> x.home() != null));
    }

    /* =====================================================================
       16. THE RECORD'S COUNTS: the inbox's, so no screen counts them (UX23)
       ===================================================================== */

    static void recordCounts() {
        out.println("\n--- 16. the record of alerts: counts the inbox gives ---");
        Inbox inbox = new Inbox();
        assertTrue("an empty record has none, and no first month", inbox.recorded() == 0 && inbox.stillOpen() == 0 && inbox.firstOpened() == -1);
        inbox.tellAlert("POWER", "Power is short", 10, Inbox.AlertStory.OPENED);
        inbox.tellAlert("WATER", "Water is tight", 20, Inbox.AlertStory.OPENED);
        inbox.tellAlert("DEAD", "The dead wait", 24, Inbox.AlertStory.OPENED);
        inbox.tellAlert("WATER", "Water is tight", 30, Inbox.AlertStory.SETTLED);
        inbox.tellAlert("DEAD", "The dead wait", 40, Inbox.AlertStory.DISMISSED);
        assertTrue("three in the record, two still open, the first opened in month 10", inbox.recorded() == 3 && inbox.stillOpen() == 2 && inbox.firstOpened() == 10);
        Inbox.AlertStory water = inbox.story("WATER");
        assertTrue("a story's opened and settled months are its first line's and its last", water.opened() == 20 && water.settled() == 30 && inbox.story("POWER").settled() == -1);
        assertTrue("settled since a month counts those whose settling is at or after it", inbox.settledSince(30) == 1 && inbox.settledSince(31) == 0 && inbox.settledSince(0) == 1);
        assertTrue("open before a month counts the open ones that opened before it, never the settled", inbox.openBefore(11) == 1 && inbox.openBefore(25) == 2 && inbox.openBefore(10) == 0 && inbox.openBefore(1000) == 2);
    }

    /* =====================================================================
       17 and 18. THE DRAWN PAGE: the open list, the letters, the history and the mail chip (UX23)
       ===================================================================== */

    static final double[][] WINDOWS = {{1920, 1080}, {1536, 864}};

    /** The smaller window section 19 puts the city of millions' row in beside the panel, past its room by more than LARGER_ROW_PAST (GDV2). */
    static final double[] LARGER_ROW = {1280, 720};

    /** How far past its room the larger row must be for its fixture: a twentieth, where a row shrunk both ways lost a click's height (REV-GDV2 9). */
    static final double LARGER_ROW_PAST = 0.05;

    /** Work that may throw what the toolkit's bench throws. */
    interface Work { void run() throws Exception; }

    /** What the model prints while a month is played is kept out of the check's. */
    static void quietlyDo(Work work) throws Exception {
        PrintStream real = System.out;
        System.setOut(quiet);
        try {
            work.run();
        } finally {
            System.setOut(real);
        }
    }
    static AlertsBench bench;
    static Game city;

    static void foundCity(int months, boolean grown) throws Exception {
        if (bench != null) bench.frame.shut();
        GameFiles files = GameFiles.scratch("alertscheck-drawn");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.save(files);
        quietlyDo(() -> {
            city = ham.citybuildersim.ui.FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            ham.citybuildersim.ui.FollowBench.fx(() -> {
                LongPlaytest.probePlay(city, months);
                return null;
            });
            bench = new AlertsBench(city);
            if (grown) {
                bench.frame.change(() -> {
                    BuildingManager bm = city.getBuildingManager();
                    for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
                });
            }
            // Enough alerts to group: caused, a month to record them, and caused again, since the month puts right what it can.
            causeMore();
            bench.month();
            causeMore();
        });
    }

    /** The kinds this page is checked on, caused where they do not hold. */
    static void causeMore() throws Exception {
        bench.frame.change(() -> {
            for (Alerts.Kind k : List.of(Alerts.Kind.POWER, Alerts.Kind.WATER, Alerts.Kind.DEAD, Alerts.Kind.CELLS, Alerts.Kind.DOLLAR_DEBT, Alerts.Kind.TREASURY,
                    Alerts.Kind.IMPORT_COVER, Alerts.Kind.STREETS, Alerts.Kind.HOMES)) {
                if (city.getAlerts().view(city).of(k) != null) continue;
                try {
                    cause(city, k);
                } catch (RuntimeException e) {
                    // not this city's
                }
            }
        });
    }

    /** What the open list says of one alert: its title, and "  ×n" where several of its kind hold. */
    static String titleOf(Alerts.Alert a) { return a.title() + (a.count() > 1 ? "  ×" + a.count() : ""); }

    static int at(List<String> words, String exact) { return words.indexOf(exact); }

    static long times(List<String> words, String exact) { return words.stream().filter(exact::equals).count(); }

    static void drawn(Game influenza) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("\nAlertsCheck: the drawn sections skipped, JavaFX cannot start here (" + cannot + ")");
            return;
        }
        influenzaDetail(influenza);
        for (boolean grown : new boolean[] {false, true}) {
            String label = grown ? "a city of millions" : "the young town";
            foundCity(14, grown);
            openList(label);
            lettersAndHistory(label);
            cityMarks(label);
            cityStrip(label);
        }
        if (bench != null) bench.frame.shut();
    }

    static void influenzaDetail(Game wave) throws Exception {
        AlertsBench panel = new AlertsBench(wave);
        try {
            panel.open(AlertsBench.OPEN);
            Alerts.Alert flu = wave.getAlerts().view(wave).of(Alerts.Kind.DISEASE);
            boolean opened = panel.pressWords(titleOf(flu));
            List<String> words = panel.words();
            int now = at(words, "OFF SICK (ALL CAUSES)");
            boolean measures = now >= 0 && now + 5 < words.size()
                    && words.subList(now, now + 6).equals(List.of("OFF SICK (ALL CAUSES)", "33.0%", "PAST", "30.0%", "WORSE AT", "50.0%"));
            report("the flu detail labels the wave and puts the all-cause rate beside its own thresholds and trend",
                    opened && "DISEASE".equals(panel.kind()) && measures
                            && words.stream().anyMatch(t -> t.startsWith("8.8% of the workforce off sick with influenza"))
                            && words.stream().anyMatch(t -> t.startsWith("Off sick (all causes). The dashed lines")), words.toString());
        } finally {
            panel.frame.shut();
        }
    }

    static void openList(String label) throws Exception {
        out.println("\n--- 17. the open list drawn: " + label + " ---");
        bench.open(AlertsBench.OPEN);
        Alerts.View view = city.getAlerts().view(city);
        List<String> words = bench.words();
        report("the page is Alerts on its Open tab, with alerts to show", bench.shown() && AlertsBench.OPEN.equals(bench.tab()) && view.row().size() >= 3, view.row().size() + " open");
        // Every open alert once, under its group, the groups in order.
        boolean once = true, under = true, headsInOrder = true;
        int lastHead = -1;
        StringBuilder wrong = new StringBuilder();
        List<Alerts.Cluster> clusters = view.groups();
        for (int c = 0; c < clusters.size(); c++) {
            Alerts.Cluster cl = clusters.get(c);
            int head = at(words, cl.group().label());
            int next = c + 1 < clusters.size() ? at(words, clusters.get(c + 1).group().label()) : words.size();
            headsInOrder &= head > lastHead && times(words, cl.group().label()) == 1;
            lastHead = head;
            String counts = (cl.reds() > 0 ? cl.reds() + " red" : "") + (cl.reds() > 0 && cl.ambers() > 0 ? " · " : "") + (cl.ambers() > 0 ? cl.ambers() + " amber" : "");
            under &= words.contains(counts) && words.contains(cl.group().label() + " ›");
            for (Alerts.Alert a : cl.alerts()) {
                int i = at(words, titleOf(a));
                once &= times(words, titleOf(a)) == 1;
                boolean placed = i > head && i < next;
                under &= placed;
                if (!placed || times(words, titleOf(a)) != 1) wrong.append(titleOf(a)).append(" @").append(i).append(" in ").append(cl.group()).append(" [").append(head).append(',').append(next).append("]; ");
            }
        }
        report("every open alert is on the page once, under the head of the group its page is, with the head's counts and its link", once && under && headsInOrder, wrong.toString());
        int ra = at(words, "TO ACT ON"), rw = at(words, "TO WATCH"), ro = at(words, "THE OLDEST");
        Alerts.Alert oldest = view.oldest();
        report("the head: TO ACT ON the reds, TO WATCH the ambers, THE OLDEST how long the oldest has stood with its title and year",
                ra >= 0 && words.get(ra + 1).equals(String.valueOf(view.reds())) && words.get(rw + 1).equals(String.valueOf(view.ambers()))
                        && words.get(ro + 1).equals(AlertsBench.years(city.getMonth() - oldest.opened()))
                        && words.get(ro + 2).equals(oldest.title() + ", since " + CityCalendar.yearOf(oldest.opened())), ra + " " + rw + " " + ro);
        // The two figures filter, and a second press clears.
        boolean reds = view.reds() > 0, ambers = view.ambers() > 0;
        bench.pressBox("TO ACT ON");
        List<String> redOnly = bench.words();
        boolean filtered = "red".equals(bench.tone());
        for (Alerts.Alert a : view.row()) filtered &= a.isBad() == (times(redOnly, titleOf(a)) == 1) && times(redOnly, titleOf(a)) <= 1;
        bench.pressBox("TO ACT ON");
        report("TO ACT ON pressed filters the list to the reds, and pressed again to all", reds && filtered && "both".equals(bench.tone()), bench.tone());
        bench.pressBox("TO WATCH");
        List<String> amberOnly = bench.words();
        boolean watchOnly = "amber".equals(bench.tone());
        for (Alerts.Alert a : view.row()) watchOnly &= a.isBad() != (times(amberOnly, titleOf(a)) == 1);
        report("TO WATCH pressed filters it to the ambers", ambers && watchOnly, bench.tone());
        bench.pressBox("TO WATCH");
        bench.open(AlertsBench.HISTORY);
        bench.openWatch();
        boolean watch = AlertsBench.OPEN.equals(bench.tab()) && "amber".equals(bench.tone());
        for (Alerts.Alert a : view.row()) watch &= a.isBad() != (times(bench.words(), titleOf(a)) == 1);
        report("openWatch opens the page on the Open tab filtered to the ambers", watch, bench.tone());
        bench.open(AlertsBench.OPEN);
        bench.pressBox("TO WATCH");
        // The order, three ways, and kept for the session.
        Alerts.Alert first = view.row().get(0);
        for (String[] choice : new String[][] {{"By age", "AGE"}, {"Worst", "WORST"}, {"By page", "PAGE"}}) {
            bench.pressWords(choice[0]);
            List<String> w = bench.words();
            List<Alerts.Alert> expected = choice[1].equals("AGE") ? view.byAge() : choice[1].equals("WORST") ? view.worstFirst() : view.row();
            boolean sameOrder = choice[1].equals(bench.order());
            int last = -1;
            if (!choice[1].equals("PAGE")) {
                for (Alerts.Alert a : expected) {
                    int i = at(w, titleOf(a));
                    sameOrder &= i > last && times(w, titleOf(a)) == 1;
                    last = i;
                }
                for (Alerts.Cluster cl : view.groups()) sameOrder &= !w.contains(cl.group().label() + " ›");
            } else {
                for (Alerts.Cluster cl : view.groups()) sameOrder &= w.contains(cl.group().label() + " ›");
            }
            report("the order " + choice[0] + ": the alerts in the model's order" + (choice[1].equals("PAGE") ? ", under their heads" : ", no groups"), sameOrder, bench.order());
        }
        bench.pressWords("By age");
        bench.open(AlertsBench.HISTORY);
        bench.open(AlertsBench.OPEN);
        assertTrue("the order chosen is kept for the session", "AGE".equals(bench.order()));
        bench.pressWords("By page");
        // A row opens in place, a second press closes it; the title opens the alert's own view; the cross dismisses.
        report("a row pressed opens in place, with its page and Dismiss", bench.pressBox(titleOf(first)) && first.kind().name().equals(bench.unfolded())
                && bench.words().contains("Dismiss") && bench.words().stream().anyMatch(t -> t.startsWith("Open since")), bench.unfolded());
        bench.pressBox(titleOf(first));
        report("a second press closes it", bench.unfolded().isEmpty() && !bench.words().contains("Dismiss"), bench.unfolded());
        bench.pressWords(titleOf(first));
        report("the row's title opens the alert's own view", first.kind().name().equals(bench.kind()), bench.kind());
        bench.open(AlertsBench.OPEN);
        bench.pressCross(titleOf(first));
        Alerts.View after = city.getAlerts().view(city);
        report("the cross puts the alert away: off the row, dismissed, off the page", after.of(first.kind()) != null && after.of(first.kind()).standing().isDismissed()
                && times(bench.words(), titleOf(first)) == 0, "" + after.of(first.kind()));
        quietlyDo(() -> bench.frame.change(() -> city.getAlerts().undo(city, first.kind())));
        // Fit, at both windows.
        for (double[] size : WINDOWS) {
            bench.size(size[0], size[1]);
            bench.open(AlertsBench.OPEN);
            bench.pressBox(titleOf(city.getAlerts().view(city).row().get(0)));
            List<String> faults = bench.faults();
            report("fit at " + (int) size[0] + "x" + (int) size[1] + ", " + label + ": nothing past the panel, no words cut short or over words", faults.isEmpty(),
                    faults.subList(0, Math.min(4, faults.size())).toString());
        }
        // A month keeps the nodes and the scroll.
        bench.open(AlertsBench.OPEN);
        List<Alerts.Alert> rows = city.getAlerts().view(city).row();
        List<Object> nodes = new ArrayList<>();
        for (Alerts.Alert a : rows) nodes.add(bench.nodeOf(titleOf(a)));
        double[] at = bench.scroll();
        double put = at == null ? 0 : Math.min(at[1] / 2, 400);
        if (at != null && at[1] > 0) bench.scrollTo(put);
        double[] stood = bench.scroll();
        KeptScrollReading reading = bench.frame.scrollReading();
        int[] keeps = bench.monthKeeps();
        List<Alerts.Alert> then = city.getAlerts().view(city).row();
        int stayed = 0;
        boolean same = true;
        for (int i = 0; i < rows.size(); i++) {
            Alerts.Kind kind = rows.get(i).kind();
            Object now = bench.nodeOf(titleOf(rows.get(i)));
            if (now == null || nodes.get(i) == null || then.stream().noneMatch(a -> a.kind() == kind)) continue;
            stayed++;
            same &= now == nodes.get(i);
        }
        report("a month passing keeps each row that is still open: the same node, drawn again", stayed > 0 && same, stayed + " rows stayed; " + keeps[1] + " of " + keeps[0] + " nodes of the page");
        double[] scrolled = bench.scroll();
        if (at != null && at[1] > 0 && stood != null) {
            String positionAfter = scrolled == null ? "no scroller" : String.format("%.0f px", scrolled[0]);
            report("...and the visible words hold their place (" + String.format("%.0f", stood[0]) + " px before, " + positionAfter + " after)",
                    bench.frame.holdsWords(reading, 2), String.valueOf(scrolled == null ? null : scrolled[0]));
        } else {
            out.println("  (the page is no taller than its window here: no scroll to keep)");
        }
    }

    static void lettersAndHistory(String label) throws Exception {
        out.println("\n--- 18. the letters, the history and the mail chip drawn: " + label + " ---");
        Inbox inbox = city.getInbox();
        quietlyDo(() -> bench.frame.change(() -> {
            inbox.all().add(new Notice("demolished", "A demolition is done", List.of("It is done."), city.getMonth()));
            inbox.all().add(new Notice("resolved", "The bank is rescued", List.of("It is open again."), city.getMonth()));
        }));
        int unread = inbox.unreadLetters();
        report("the mail chip counts the letters not yet read", unread >= 2 && bench.chip().equals(String.valueOf(unread)), bench.chip() + " against " + unread);
        bench.pressChip();
        List<String> words = bench.words();
        boolean only = bench.shown() && AlertsBench.LETTERS.equals(bench.tab());
        for (Notice n : inbox.lettersNewestFirst()) only &= words.stream().filter(t -> t.endsWith(n.getTitle())).count() == 1;
        for (Alerts.Alert a : city.getAlerts().view(city).row()) only &= times(words, titleOf(a)) == 0;
        report("the chip opens Alerts on Letters: the letters and only the letters, each once", only, words.size() + " words");
        Notice one = inbox.lettersNewestFirst().get(0);
        int before = inbox.unreadLetters();
        bench.pressBox("[!]  " + one.getTitle());
        report("a letter opened is read, its body shown, and the chip counts one fewer", one.isRead() && bench.words().contains(one.getBody().get(0))
                && inbox.unreadLetters() == before - 1 && bench.chip().equals(inbox.unreadLetters() == 0 ? "" : String.valueOf(inbox.unreadLetters())), bench.chip());
        // History.
        bench.open(AlertsBench.HISTORY);
        Alerts.View view = city.getAlerts().view(city);
        words = bench.words();
        int now = city.getMonth(), r = at(words, "IN THE RECORD"), s = at(words, "STILL OPEN"), d = at(words, "SETTLED");
        report("the head: in the record, still open with its reds and ambers, settled this year", r >= 0 && words.get(r + 1).equals(String.valueOf(inbox.recorded()))
                && words.get(s + 1).equals(String.valueOf(view.open())) && words.get(s + 2).equals(view.openReds() + " red · " + view.openAmbers() + " amber")
                && words.get(d + 1).equals(String.valueOf(inbox.settledSince(AlertsBench.yearOpened(now)))), r + " " + s + " " + d);
        for (String range : new String[] {"50 years", "10 years", "the first"}) {
            if (!range.equals("the first")) bench.pressWords(range);
            else bench.pressWords(String.valueOf(CityCalendar.yearOf(inbox.firstOpened())));
            int start = bench.start();
            boolean right = true;
            StringBuilder wrong = new StringBuilder();
            for (String key : bench.barKeys()) {
                Inbox.AlertStory story = null;
                for (Inbox.AlertStory c : inbox.stories()) if ((c.kind() + "@" + c.opened()).equals(key)) story = c;
                double span = Math.max(1, now - start), x = (Math.max(story.opened(), start) - start) / span * AlertsBench.track();
                double right_ = ((story.isSettled() ? story.settled() : now) - start) / span * AlertsBench.track();
                AlertsBench.Bar bar = bench.bar(key);
                boolean ok = bar != null && Math.abs(bar.x() - Math.min(x, AlertsBench.track() - 3)) <= 2 && Math.abs(bar.x() + bar.width() - Math.max(right_, x + 3)) <= 3
                        && (story.isSettled() ? bar.tick() >= 0 && "grey".equals(bar.tone()) : bar.tick() < 0 && !"grey".equals(bar.tone()));
                right &= ok;
                if (!ok) wrong.append(story.title()).append(' ').append(bar).append(" expected x ").append(x).append(" to ").append(right_).append("; ");
            }
            report("History from " + range + ": each bar runs from the month its alert opened to now or to the month it settled", right && !bench.barKeys().isEmpty(), wrong.toString());
        }
        words = bench.words();
        int old = inbox.openBefore(now - AlertsBench.longStanding());
        report("one sentence the record earns, from the inbox's counts", words.stream().anyMatch(t -> old == 0 ? t.contains("None of the open alerts has stood a decade") || t.contains("Nothing is open")
                : t.contains(old + (old == 1 ? " open alert opened" : " open alerts opened"))), "" + old);
        String key = bench.barKeys().get(bench.barKeys().size() - 1);
        Inbox.AlertStory last = null;
        for (Inbox.AlertStory c : inbox.stories()) if ((c.kind() + "@" + c.opened()).equals(key)) last = c;
        bench.pressBar(key);
        String ran = last.isSettled() ? "opened " + CityCalendar.format(last.opened()) + " · settled " + CityCalendar.format(last.settled()) + " · ran " + AlertsBench.span(last.settled() - last.opened())
                : "opened " + CityCalendar.format(last.opened()) + " · still open, " + AlertsBench.span(now - last.opened());
        report("a bar pressed opens its card under the line: title, opened, settled and how long it ran", key.equals(bench.picked()) && bench.words().contains(ran), bench.picked());
        bench.pressBar(key);
        assertTrue("...and pressed again closes it", bench.picked().isEmpty());
        for (double[] size : WINDOWS) {
            bench.size(size[0], size[1]);
            bench.pressBar(key);
            List<String> faults = bench.faults();
            report("fit at " + (int) size[0] + "x" + (int) size[1] + ", " + label + ": History with a bar open has no faults", faults.isEmpty(), faults.subList(0, Math.min(4, faults.size())).toString());
            bench.pressBar(key);
        }
        bench.open(AlertsBench.OPEN);
    }
    /* =====================================================================
       19. THE CITY'S ALERT MARKS, THE CHIP OF AMBERS AND THE CARD (UX23, mockup 11)
       20. THE STRIP SAYS ITS LINES IN WORDS, AND AN OPEN ALERT'S FIGURE WEARS ITS COLOUR
       ===================================================================== */

    /** The kinds the strip's feet are checked on: caused where they do not hold, whatever else the city has. */
    static final List<Alerts.Kind> ABOUT_THE_STRIP = List.of(Alerts.Kind.WEALTH, Alerts.Kind.OUT_OF_WORK, Alerts.Kind.OUTPUT, Alerts.Kind.PRICES, Alerts.Kind.TREASURY);

    /** The tile each kind is about, as this check holds it apart from the ui's own map: the names are HeadlineTile.Tile's. */
    static final Map<Alerts.Kind, String> TILE_OF = Map.ofEntries(
            Map.entry(Alerts.Kind.TREASURY, "TREASURY"), Map.entry(Alerts.Kind.BUDGET, "TREASURY"), Map.entry(Alerts.Kind.WEALTH, "TREASURY"),
            Map.entry(Alerts.Kind.POPULATION, "POPULATION"), Map.entry(Alerts.Kind.OUTPUT, "GDP"),
            Map.entry(Alerts.Kind.PRICES, "INFLATION"), Map.entry(Alerts.Kind.DEFLATION, "INFLATION"),
            Map.entry(Alerts.Kind.OUT_OF_WORK, "OUT_OF_WORK"),
            Map.entry(Alerts.Kind.BORROWING, "POLICY_RATE"), Map.entry(Alerts.Kind.MONEY_LEAVING, "POLICY_RATE"));

    /** The strip's six, in the order it draws them. */
    static final List<String> STRIP = List.of("TREASURY", "POPULATION", "GDP", "INFLATION", "OUT_OF_WORK", "POLICY_RATE");

    static void causeTiles() throws Exception {
        quietlyDo(() -> bench.frame.change(() -> {
            for (Alerts.Kind k : ABOUT_THE_STRIP) {
                if (city.getAlerts().view(city).of(k) != null) continue;
                try {
                    cause(city, k);
                } catch (RuntimeException e) {
                    // not this city's
                }
            }
        }));
    }

    /** The reds as the row should stand: the needs' order by group, and inside a group the one the row took last first. */
    static List<Alerts.Alert> expectedReds(Alerts.View view) {
        List<Alerts.Alert> reds = new ArrayList<>();
        for (Alerts.Group g : Alerts.Group.values()) {
            List<Alerts.Alert> in = new ArrayList<>();
            for (Alerts.Alert a : view.row()) if (a.isBad() && Alerts.groupOf(a.kind()) == g) in.add(a);
            in.sort((a, b) -> Integer.compare(b.standing().shown(), a.standing().shown()));
            reds.addAll(in);
        }
        return reds;
    }

    static boolean grownCity(String label) { return label.contains("millions"); }

    static boolean meet(double[] a, double[] b) {
        return a != null && b != null && a[0] < b[0] + b[2] - .5 && b[0] < a[0] + a[2] - .5 && a[1] < b[1] + b[3] - .5 && b[1] < a[1] + a[3] - .5;
    }

    static List<String> kindsOf(List<String> says) {
        List<String> out = new ArrayList<>();
        for (String s : says) out.add(s.substring(0, s.indexOf(' ')));
        return out;
    }

    static void cityMarks(String label) throws Exception {
        out.println("\n--- 19. the city's alert marks, the chip of ambers and the card: " + label + " ---");
        bench.size(1920, 1080);
        bench.frame.open("ground", null, null);
        causeTiles();
        Alerts.View view = city.getAlerts().view(city);
        List<Alerts.Alert> reds = expectedReds(view);
        List<String> want = new ArrayList<>();
        for (Alerts.Alert a : reds) want.add(a.kind() + " bad " + a.count());
        List<String> say = bench.frame.marksSay();
        report("fixture: the city has red alerts and ambers to show", reds.size() >= 2 && view.ambers() >= 1, reds.size() + " reds, " + view.ambers() + " ambers");
        report("every red alert is a mark, once, in the needs' order, the newest first inside a group", say.equals(want) && reds.size() == view.reds(), say + " against " + want);
        boolean grouped = true;
        for (int i = 1; i < reds.size(); i++) {
            Alerts.Group before = Alerts.groupOf(reds.get(i - 1).kind()), now = Alerts.groupOf(reds.get(i).kind());
            grouped &= before.ordinal() < now.ordinal() || before == now && reds.get(i - 1).standing().shown() >= reds.get(i).standing().shown();
        }
        report("...which is the groups' order, then newest first (" + reds.size() + " marks)", grouped, "");
        List<AlertsBench.Mark> drawn = bench.marksDrawn();
        boolean figures = true, under = true, apart = true;
        StringBuilder wrong = new StringBuilder();
        for (int i = 0; i < reds.size(); i++) {
            String figure = reds.get(i).reading().figure();
            AlertsBench.Mark m = drawn.get(i);
            figures &= figure.isEmpty() || m.words().contains(figure);
            boolean ok = figure.isEmpty() || m.icon() != null && m.figure() != null && m.figure()[1] >= m.icon()[1] + m.icon()[3] - 1;
            under &= ok;
            if (!ok || !figure.isEmpty() && !m.words().contains(figure)) wrong.append(reds.get(i).kind()).append(" \"").append(figure).append("\" ").append(m.words()).append("; ");
            apart &= i == 0 || !meet(drawn.get(i - 1).box(), m.box());
        }
        report("each mark carries its figure() under its icon", figures && under, wrong.toString());
        boolean gaps = true;
        for (int i = 1; i < reds.size(); i++) {
            double[] a = drawn.get(i - 1).box(), b = drawn.get(i).box();
            boolean same = Alerts.groupOf(reds.get(i - 1).kind()) == Alerts.groupOf(reds.get(i).kind());
            double gap = b[0] - (a[0] + a[2]);
            gaps &= Math.abs(gap - (same ? FrameBench.rowGap() : FrameBench.groupGap())) <= 1.5;
        }
        report("...a small gap between the marks of a group and a larger one between groups", gaps && apart, "");
        report("no \"+N\": nothing on the row says one", drawn.stream().noneMatch(m -> m.words().stream().anyMatch(w -> w.startsWith("+"))), drawn.toString().length() + " chars");

        // The ambers: one chip, "N alerts", over their short names.
        List<String> ambers = new ArrayList<>();
        for (Alerts.Alert a : view.row()) if (!a.isBad()) ambers.add(a.kind().name());
        List<String> chipKinds = kindsOf(bench.frame.chipSays());
        List<String> names = bench.frame.chipNames();
        AlertsBench.Chip chip = bench.chipDrawn();
        AlertsBench.Mark last = drawn.get(drawn.size() - 1);
        report("the ambers are one chip after the reds that names every amber and only the ambers", chipKinds.equals(ambers) && drawn.size() == reds.size() + 1
                && last.words().contains(String.valueOf(ambers.size())) && last.words().contains(ambers.size() == 1 ? "alert" : "alerts"), chipKinds + " against " + ambers);
        report("...over their short names, one each", names.size() == ambers.size() && names.stream().noneMatch(String::isBlank) && chip != null
                && chip.names().equals(String.join(", ", names)), names.toString());
        bench.frame.chipMark();
        report("...and it opens Alerts on its watch list, the ambers only", bench.shown() && AlertsBench.OPEN.equals(bench.tab()) && "amber".equals(bench.tone()), bench.tab() + " " + bench.tone());
        bench.frame.open("ground", null, null);

        // A mark's card.
        Alerts.Alert a = reds.get(0);
        Alerts.Standing s = a.standing();
        String page = a.reading().pages().isEmpty() ? "" : a.reading().pages().get(0).label(city) + " \u203a";
        bench.frame.mark(a.kind(), true);
        List<String> tip = bench.frame.tipWords();
        String since = "Open since " + CityCalendar.format(s.opened()) + (s.shown() > s.opened() ? ", back since " + CityCalendar.format(s.shown()) : "")
                + " \u00b7 " + AlertsBench.span(city.getMonth() - s.opened());
        report("a mark's click opens its card in place: its figure and title, its line, since when, the page that answers it and Dismiss",
                tip != null && "ground".equals(bench.frame.mode()) && tip.contains(a.title()) && (a.reading().figure().isEmpty() || tip.contains(a.reading().figure()))
                        && tip.contains(a.line()) && tip.contains(since) && (page.isEmpty() || tip.contains(page)) && tip.contains("Dismiss"), String.valueOf(tip));
        bench.frame.mark(a.kind(), true);
        report("a second click closes it", bench.frame.tipWords() == null && bench.frame.cardKind() == null, "");
        bench.frame.mark(a.kind(), true);
        bench.frame.key(javafx.scene.input.KeyCode.ESCAPE);
        boolean esc = bench.frame.tipWords() == null;
        bench.frame.mark(a.kind(), true);
        bench.frame.pressMap();
        report("Esc closes it, and so does a click on the map", esc && bench.frame.tipWords() == null, "");
        bench.frame.mark(a.kind(), true);
        bench.frame.pressCard(a.title());
        report("the card's title opens the one-alert view on Alerts, and the card goes", a.kind().name().equals(bench.kind()) && bench.shown() && bench.frame.cardKind() == null, bench.kind());
        bench.frame.open("ground", null, null);
        if (!page.isEmpty()) {
            String before = bench.screen();
            bench.frame.mark(a.kind(), true);
            boolean pressed = bench.frame.pressCard(page);
            report("the page button lands on the alert's page, and the card goes", pressed && bench.frame.cardKind() == null
                    && (!before.equals(bench.screen()) || !"ground".equals(bench.frame.mode())), before + " -> " + bench.screen() + " " + bench.frame.mode());
            bench.frame.open("ground", null, null);
        }
        // Fit: the room between the panel's edge and the needs bar, at both windows, on the map and with the panel out.
        for (double[] size : WINDOWS) {
            bench.size(size[0], size[1]);
            for (boolean panel : new boolean[] {false, true}) {
                bench.frame.open("ground", null, null);
                if (panel) bench.open(AlertsBench.OPEN);
                double[] needs = bench.needsBox();
                List<AlertsBench.Mark> row = bench.marksDrawn();
                boolean fits = !row.isEmpty(), inside = true, cuts = false, words = true;
                double right = 0;
                for (int i = 0; i < row.size(); i++) {
                    AlertsBench.Mark m = row.get(i);
                    fits &= m.box() != null;
                    if (m.box() == null) continue;
                    right = Math.max(right, m.box()[0] + m.box()[2]);
                    cuts |= m.cut();
                    if (i > 0 && row.get(i - 1).box() != null) inside &= !meet(row.get(i - 1).box(), m.box());
                    if (m.icon() != null && m.figure() != null) words &= !meet(m.icon(), m.figure()) && m.figure()[0] >= m.box()[0] - .5 && m.figure()[0] + m.figure()[2] <= m.box()[0] + m.box()[2] + .5;
                }
                // Short of room the reds go compact, the figure alone on the alert's colour, each as narrow as its figure, the gaps the marks' own; whole otherwise.
                boolean compact = bench.compact(), alone = true;
                for (int i = 0; i < reds.size() && i < row.size(); i++) {
                    AlertsBench.Mark m = row.get(i);
                    String figure = reds.get(i).reading().figure();
                    if (m.box() == null) continue;
                    if (compact) {
                        alone &= Math.abs(m.box()[3] - FrameBench.compactMarkSide()) <= 1 && (figure.isEmpty() || m.icon() == null && m.words().contains(figure));
                        if (i > 0 && row.get(i - 1).box() != null) alone &= Math.abs(m.box()[0] - (row.get(i - 1).box()[0] + row.get(i - 1).box()[2]) - FrameBench.rowGap()) <= 1.5;
                    } else {
                        alone &= Math.abs(m.box()[3] - FrameBench.markSide()) <= 1;
                    }
                }
                String where = (int) size[0] + "x" + (int) size[1] + (panel ? " with the panel" : " on the map") + ", " + label + (compact ? ", compact" : ", whole");
                report("the marks fit the room at " + where + ": " + reds.size() + " marks and the chip end at " + (int) right + ", the needs bar starts at " + (needs == null ? -1 : (int) needs[0]),
                        fits && inside && !cuts && (needs == null || right <= needs[0] + .5), "");
                report("...the marks are " + (compact ? "the figure alone, as narrow as it, the gaps down to the marks' own" : "whole") + (grownCity(label) ? "" : ", and the young town's four stay whole"), alone && (grownCity(label) || !compact), "");
                report("...no mark cut, no words over words, the chip's names given way first, whole names only (" + (bench.chipDrawn() == null ? "no chip" : !bench.chipDrawn().whole() ? "cut: " + bench.chipDrawn().shown() : bench.chipDrawn().ellipsis() ? "given way: " + bench.chipDrawn().shown() : "whole") + ")", words && !cuts && (bench.chipDrawn() == null || bench.chipDrawn().whole()), "");
                if (grownCity(label) && size[0] == 1536 && size[1] == 864 && panel) {
                    report("fixture: the 1536x864 city of millions has compact marks beside the panel", compact && alone && fits && inside
                            && !cuts && needs != null && right <= needs[0] + .5, where);
                    bench.frame.redraw();
                    for (int again = 1; again <= 2; again++) {
                        AlertsBench.RowRedraw redraw = bench.redrawRow();
                        report("unchanged compact redraw " + again + " draws once, allocates no nodes and changes no children or properties",
                                redraw.draws() == 1 && redraw.made() == 0 && redraw.children() == 0 && redraw.sets().count() == 0 && redraw.sets().ignored() == 0,
                                redraw.toString());
                    }
                }
            }
        }
        // GDV2 (REV-GDV2 9): a row past its room by more than a twentieth, the city of millions beside the panel in a smaller window, keeps
        // its marks' height, a click's target: it shrinks across alone. Both ways at once made a 30 px mark 28.6 at a twentieth over.
        if (grownCity(label)) {
            bench.size(LARGER_ROW[0], LARGER_ROW[1]);
            bench.frame.open("ground", null, null);
            bench.open(AlertsBench.OPEN);
            double[] needs = bench.needsBox(), shrink = bench.rowShrink();
            List<AlertsBench.Mark> row = bench.marksDrawn();
            boolean fits = !row.isEmpty(), tall = true, cuts = false;
            double right = 0;
            for (AlertsBench.Mark m : row) {
                fits &= m.box() != null;
                if (m.box() == null) continue;
                right = Math.max(right, m.box()[0] + m.box()[2]);
                cuts |= m.cut();
                if (row.indexOf(m) < reds.size()) tall &= Math.abs(m.box()[3] - FrameBench.compactMarkSide()) <= 1;
            }
            String where = (int) LARGER_ROW[0] + "x" + (int) LARGER_ROW[1] + " with the panel";
            report("fixture: at " + where + " the city of millions' compact row is past its room by more than a twentieth (shrunk to " + String.format("%.3f", shrink[0]) + ")",
                    bench.compact() && shrink[0] < 1 - LARGER_ROW_PAST, "");
            report("...it shrinks across alone, every red mark the compact side tall, a click's whole target", shrink[1] == 1 && tall, String.format("down %.3f", shrink[1]));
            report("...and every mark fits the room whole, the chip ending by the needs bar at " + (needs == null ? -1 : (int) needs[0]) + " (" + (int) right + ")",
                    fits && !cuts && (needs == null || right <= needs[0] + .5), "");
        }
        bench.size(1920, 1080);
        bench.frame.open("ground", null, null);

        // CHECK 5(b): a place label on the map does not meet a mark.
        for (double top : new double[] {0, 20, FrameBench.rowTop(), FrameBench.rowTop() + FrameBench.markSide(), 56, 72}) {
            boolean ok = AlertsBench.clearOfRow(top) >= FrameBench.rowTop() + FrameBench.markSide() && AlertsBench.clearOfRow(top + 400) == top + 400;
            assertTrue("a label whose top is " + (int) top + " stands under the row's band (" + AlertsBench.clearOfRow(top) + "), and one far below it stays", ok);
        }
        List<double[]> labels = bench.placeLabels();
        boolean clear = true;
        for (double[] l : labels) for (AlertsBench.Mark m : bench.marksDrawn()) clear &= !meet(l, m.box());
        report("no place label of the map (" + labels.size() + " drawn) meets a mark or the chip", clear, "");
        bench.frame.mark(a.kind(), false);   // right click: put away
        Alerts.View after = city.getAlerts().view(city);
        Alerts.Alert gone = after.of(a.kind());
        report("a right click puts the alert away by the model's rule, and its mark goes", gone != null && gone.standing().isDismissed() && after.row().stream().noneMatch(x -> x.kind() == a.kind())
                && !kindsOf(bench.frame.marksSay()).contains(a.kind().name()), "");
        bench.frame.undoToast();
        bench.frame.mark(a.kind(), true);
        bench.frame.pressCard("Dismiss");
        after = city.getAlerts().view(city);
        gone = after.of(a.kind());
        report("the card's Dismiss does the same: away by the model's rule, the mark gone and the card with it", gone != null && gone.standing().isDismissed()
                && after.row().stream().noneMatch(x -> x.kind() == a.kind()) && !kindsOf(bench.frame.marksSay()).contains(a.kind().name()) && bench.frame.tipWords() == null, "");
        bench.frame.undoToast();
        bench.frame.open("ground", null, null);
    }

    static void cityStrip(String label) throws Exception {
        out.println("\n--- 20. the strip's figures say their lines, an open alert's figure wears its colour, the chips: " + label + " ---");
        bench.size(1920, 1080);
        bench.frame.open("ground", null, null);
        causeTiles();
        Alerts.View view = city.getAlerts().view(city);
        List<String[]> figs = bench.frame.figures();
        List<String> feet = bench.frame.feet();
        List<String> head = new ArrayList<>();
        for (String[] f : figs) head.add(f[0].split(" \\| ")[0]);
        report("the strip has its six figures in order", figs.size() == 6 && feet.size() == 6 && head.get(0).equals("TREASURY") && head.get(1).equals("POPULATION")
                && head.get(2).equals("GDP") && head.get(3).equals("INFLATION") && head.get(4).equals("OUT OF WORK") && head.get(5).startsWith("POLICY RATE"), head.toString());
        String treasury = figs.get(0)[0], population = figs.get(1)[0], gdp = figs.get(2)[0], inflation = figs.get(3)[0], work = figs.get(4)[0], rate = figs.get(5)[0];
        // The first alert about the treasury on the row, red before amber, names its state: a wealth band's by its title ("idle cash"), the cash's "low", the budget's "in deficit".
        String state = "";
        for (Alerts.Alert x : view.row()) {
            if (!"TREASURY".equals(TILE_OF.get(x.kind()))) continue;
            state = x.kind() == Alerts.Kind.WEALTH ? x.title().substring("Government · ".length()) : x.kind() == Alerts.Kind.TREASURY ? "low" : "in deficit";
            break;
        }
        report("the treasury's change is \"a month\", and its state word stands beside it where an alert is open about it (" + (state.isEmpty() ? "none open" : state) + ")",
                treasury.contains(" a month") && (state.isEmpty() || treasury.contains("\u00b7 " + state)), treasury);
        double net = city.getMigration().getLastArrivals() - city.getMigration().getLastDepartures() + city.getCohorts().getLastBirths() - city.getCohorts().getLastDeaths();
        long whole = Math.round(Math.abs(net));
        String move = whole == 0 ? "no change this month" : (net > 0 ? "\u25b2 " : "\u25bc ") + ham.citybuildersim.ui.Money.people(whole) + " this month";
        report("population says \"N this month\" from the migration's and the cohorts' getters (" + move + ")", population.contains(move), population);
        // "a year" heads the line, which gives way where the strip is tight (a figure never does): the tooltip's first line is the longest wording.
        String gdpTip = figs.get(2)[2] == null ? "" : figs.get(2)[2];
        report("GDP says \"a year\", and \"N% real\" once two years are recorded", gdpTip.startsWith("a year") && !gdp.contains("/ yr") && !gdpTip.contains("/ yr")
                && (city.getEconomyManager().getNationalAccounts().getMonthsRecorded() < 24 || gdpTip.split("\\n")[0].contains("% real")), gdp + " / " + gdpTip.split("\\n")[0]);
        double credibility = city.getExpectations().getCredibility();
        String trust = Alerts.trustWords(credibility);
        // The line's longest wording heads the tooltip, whatever the row had the room to draw (a young city's strip draws "exp 2.0%").
        String inflationTip = figs.get(3)[2] == null ? "" : figs.get(3)[2];
        report("inflation says \"a year\", \"expected N%\" and \"trust N%\", the expectation's and the credibility's getters", (!city.getPriceIndex().hasRate() || inflationTip.startsWith("a year \u00b7 "))
                && inflationTip.contains("expected " + ham.citybuildersim.ui.Money.rate1(city.getExpectations().getExpectedInflation())) && inflationTip.contains("trust " + trust), inflation + " / " + inflationTip.split("\n")[0]);
        Alerts.Alert prices = view.of(Alerts.Kind.PRICES);
        report("CHECK 5(a): the strip's trust and the alert's figure are the same string (" + trust + ")", prices != null && prices.reading().figure().equals(trust)
                && inflationTip.contains("trust " + prices.reading().figure()), prices == null ? "no alert" : prices.reading().figure() + " against " + inflationTip.split("\n")[0]);
        report("...and it is the floored whole per cent, not words()'s rounding, where they differ", Alerts.trustWords(.296).equals("29%") && Alerts.trustWords(.30).equals("30%")
                && ham.citybuildersim.ui.Money.trust(.296).equals(Alerts.trustWords(.296)), "");
        boolean idle = view.of(Alerts.Kind.OUT_OF_WORK) != null;
        report("out of work says the number out of work, \"N people\", in place of \"high\"", !idle || work.contains(ham.citybuildersim.ui.Money.people(city.getPopulationManager().getUnemployed()) + " people")
                && !work.contains("| high") && !work.contains("far too many idle"), work);
        report("the policy rate has the currency's price beside it", rate.contains(" per "), rate);

        // The map of tiles, asserted against this check's own list; then the feet from it and the model's row.
        boolean sameMap = AlertsBench.tiled().equals(TILE_OF.keySet());
        for (Alerts.Kind k : Alerts.Kind.values()) sameMap &= AlertsBench.tileOf(k).equals(TILE_OF.getOrDefault(k, ""));
        report("the strip's one static map (kind to tile) is the one this check holds, " + TILE_OF.size() + " kinds on six tiles", sameMap, AlertsBench.tiled().toString());
        boolean feetRight = true, someFoot = false, someBare = false;
        StringBuilder wrongFeet = new StringBuilder();
        for (int i = 0; i < STRIP.size(); i++) {
            String expected = "";
            for (Alerts.Alert x : view.row()) {
                if (!STRIP.get(i).equals(TILE_OF.get(x.kind()))) continue;
                if (x.isBad()) expected = AlertsBench.footRed();
                else if (expected.isEmpty()) expected = AlertsBench.footAmber();
            }
            feetRight &= feet.get(i).equals(expected);
            someFoot |= !expected.isEmpty();
            someBare |= expected.isEmpty();
            if (!feet.get(i).equals(expected)) wrongFeet.append(STRIP.get(i)).append(" has '").append(feet.get(i)).append("' not '").append(expected).append("'; ");
        }
        report("each tile's foot is the colour of the open alert about it (red over amber), and none where none is open", feetRight && someFoot, feet + " " + wrongFeet);
        report("fixture: a tile with an alert and one without", someFoot && someBare, "");

        // The chips: the mail chip counts the letters not yet read; the Building chip says the queue in months.
        int unread = city.getInbox().unreadLetters();
        report("the mail chip is the letters not yet read (" + unread + ")", bench.chip().equals(unread == 0 ? "" : String.valueOf(unread)), bench.chip());
        bench.queueUp(14);
        double queued = city.getBuildingManager().monthsQueued();
        boolean on = city.getBuildingManager().foreignTradeOn() && Double.isFinite(queued) && queued >= .05;
        String months = on ? "\u00b7 " + (queued >= 10 ? String.format("%,.0f mo", queued) : String.format("%.1f mo", queued)) : "";
        List<String> building = bench.buildingChip();
        report("the Building chip says the queue in months beside the site count, BuildingManager.monthsQueued()'s (" + (months.isEmpty() ? "none queued" : months) + ")",
                (on ? building.contains(months) : building.stream().noneMatch(w -> w.startsWith("\u00b7"))) && building.get(0).equals("Building"), building.toString());
        assertTrue("fixture: orders put on site gave the chip a queue to say", on);
    }
}
