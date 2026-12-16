package ham.citybuildersim;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The city's first goal held to what it promises (FG1, Jerus 2026-12-11: "next to pass: <real city region> at N people",
 * one step up the Rankings at a time): FirstGoal, on the real world file and on doctored copies of it. Pure - no window,
 * no city: the card that draws it and the tour's last stop are NeedsBarCheck's section 10, in the real window.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. THE LADDER IS THE FILE'S: every city region with a people figure, and only those, smallest first, a tie by name;
 *      each rung's figure the very object WorldMeasures.Place.figure(MEASURE) returns - read through the getters, never
 *      a copy - held for the file, so asked again it is the same list and no redraw sorts it (REV-FG1); and, as a data
 *      guard on today's file, the regions the file counts.
 *
 *   2. A CITY BETWEEN TWO REGIONS (a fixture: one person past the lower of two neighbouring rungs) names the upper by
 *      name and figure: "Next to pass: <region> at <people> people.", the regions passed counted, the people to go one
 *      past the figure, the bar between empty and full. A founded city of no one names the smallest region.
 *
 *   3. IT MOVES ON WHEN THE CITY PASSES IT: at the region's figure, a tie on the board, it still names it; one person past,
 *      the next one up. Walked up the whole ladder, every rung is named in its turn and the count only rises.
 *
 *   4. PAST THE TOP NOTHING IS WRONG: no region to pass, every one counted passed, nothing to go, the bar full, the words
 *      naming the largest region and no "null" or "NaN" in any of them, and no tour line. A file with no region's people
 *      at all gives an empty ladder and words that say so, not an exception.
 *
 *   5. IT READS THE FILE IT IS GIVEN: a doctored copy with one region's people changed moves the goal to it; one with a
 *      region's people taken out drops it from the ladder (absent, never 0); the held ladder follows the file given.
 */
public class FirstGoalCheck {

    static int fails = 0;
    static final PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-110s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** Whether a list refuses a change (the held ladder is shared by every draw). */
    static boolean unmodifiable(List<FirstGoal.Rung> l) {
        try {
            l.add(null);
            return false;
        } catch (UnsupportedOperationException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        try {
            WorldMeasures wm = WorldMeasures.load();
            List<FirstGoal.Rung> ladder = theLadder(wm);
            between(wm, ladder);
            movesOn(wm, ladder);
            pastTheTop(wm, ladder);
            theFileGiven();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "FirstGoalCheck: all OK" : "FirstGoalCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** The floor of a figure: the most people a city may have and not have passed it. */
    static long floor(FirstGoal.Rung r) { return (long) Math.floor(r.people()); }

    /* ----------------------------- 1. the ladder ----------------------------- */

    static List<FirstGoal.Rung> theLadder(WorldMeasures wm) {
        out.println("--- 1. the ladder is the file's ---");
        List<FirstGoal.Rung> ladder = FirstGoal.ladder(wm);
        int withFigure = 0;
        for (WorldMeasures.Place p : wm.regions()) if (p.figure(FirstGoal.MEASURE) != null) withFigure++;
        check("every city region with a people figure is on it, and nothing else (" + ladder.size() + " of " + wm.regions().size() + ")",
                ladder.size() == withFigure && withFigure > 0 && ladder.stream().allMatch(r -> r.place().kind() == WorldMeasures.Kind.REGION));
        // A guard on today's file, not FirstGoal's law (section 5 proves a region with no figure is left off): a new file
        // dropping a region's people shows here.
        check("data guard, today's file: every one of its " + wm.countRegions() + " city regions has its people",
                wm.regions().size() == wm.countRegions() && ladder.size() == wm.countRegions());
        check("the ladder is held for the file: asked again it is the very same list, unmodifiable, sorted once",
                FirstGoal.ladder(wm) == ladder && unmodifiable(ladder));
        boolean same = true, order = true;
        String bad = "";
        for (int i = 0; i < ladder.size(); i++) {
            FirstGoal.Rung r = ladder.get(i);
            if (r.figure() != r.place().figure(FirstGoal.MEASURE) || r.people() != r.place().value(FirstGoal.MEASURE)) {
                same = false;
                bad += r.name() + "; ";
            }
            if (i > 0) {
                FirstGoal.Rung q = ladder.get(i - 1);
                order &= q.people() < r.people() || (q.people() == r.people() && q.name().compareTo(r.name()) <= 0);
            }
        }
        check("...each rung's figure the file's own object through Place.figure(\"" + FirstGoal.MEASURE + "\"), its value Place.value()'s", same, bad);
        check("...smallest first, a tie by name", order);
        return ladder;
    }

    /* ----------------------------- 2. between two regions ----------------------------- */

    static void between(WorldMeasures wm, List<FirstGoal.Rung> ladder) {
        out.println("--- 2. a city between two regions names the next ---");
        int k = 0;
        while (k + 1 < ladder.size() && floor(ladder.get(k)) + 1 > ladder.get(k + 1).people()) k++;
        FirstGoal.Rung lower = ladder.get(k), upper = ladder.get(k + 1);
        long people = floor(lower) + 1;
        check("fixture: " + FirstGoal.count(people) + " people, one past " + lower.name() + " (" + FirstGoal.count(lower.people()) + ") and short of "
                + upper.name() + " (" + FirstGoal.count(upper.people()) + ")", FirstGoal.passed(people, lower) && !FirstGoal.passed(people, upper));
        FirstGoal.Goal g = FirstGoal.of(wm, people);
        check("the goal is " + upper.name() + ", the region above, at its figure", g.next() != null && g.next().place() == upper.place()
                && g.next().people() == upper.people(), String.valueOf(g.next()));
        String line = "Exceed the population of " + upper.name() + " (" + FirstGoal.count(upper.people()) + " people).";
        check("...in a line: \"" + line + "\"", line.equals(FirstGoal.line(g)), FirstGoal.line(g));
        check("...the card's words: its name and \"" + FirstGoal.count(upper.people()) + " people\", the city's own beside the bar",
                upper.name().equals(FirstGoal.name(g)) && (FirstGoal.count(upper.people()) + " people").equals(FirstGoal.figure(g))
                        && ("City " + FirstGoal.count(people)).equals(FirstGoal.yours(g)),
                FirstGoal.name(g) + " | " + FirstGoal.figure(g) + " | " + FirstGoal.yours(g));
        check("...the regions passed counted: " + (k + 1) + " of " + ladder.size(), g.passed() == k + 1 && g.of() == ladder.size(), g.passed() + " of " + g.of());
        check("...to go: one past its figure, less the city's", g.toGo() == floor(upper) + 1 - people && g.toGo() >= 1, String.valueOf(g.toGo()));
        check("...the bar between empty and full, the city's people over the region's", g.share() > 0 && g.share() < 1
                && Math.abs(g.share() - people / upper.people()) < 1e-12, String.valueOf(g.share()));
        String tip = FirstGoal.tip(wm, g);
        WorldMeasures.Place nation = wm.place(upper.place().nation());
        check("...the hover names the region, its nation, the figure's year, the city's people and what is left", tip.startsWith(upper.name()
                + (nation == null ? "" : ", " + nation.name()) + ": " + FirstGoal.count(upper.people()) + " people in " + upper.figure().year())
                && tip.contains("Your city · " + FirstGoal.count(people) + " people\nAdditional residents needed · " + FirstGoal.count(g.toGo()) + "\n"), tip);
        FirstGoal.Goal founded = FirstGoal.of(wm, 0);
        check("a founded city of no one names the smallest region, " + ladder.get(0).name() + ", the bar empty",
                founded.next() != null && founded.next().place() == ladder.get(0).place() && founded.passed() == 0 && founded.share() == 0,
                String.valueOf(founded.next()));
        check("...and the tour's line says it (WRD1-A)", ("Exceed the population of " + ladder.get(0).name() + " ("
                + FirstGoal.count(ladder.get(0).people()) + " people).").equals(FirstGoal.tourLine(founded)),
                FirstGoal.tourLine(founded));
    }

    /* ----------------------------- 3. moving on ----------------------------- */

    static void movesOn(WorldMeasures wm, List<FirstGoal.Rung> ladder) {
        out.println("--- 3. it moves on when the city passes it ---");
        int k = 1;
        FirstGoal.Rung r = ladder.get(k), above = ladder.get(k + 1);
        FirstGoal.Goal at = FirstGoal.of(wm, floor(r)), past = FirstGoal.of(wm, floor(r) + 1);
        check("at " + r.name() + "'s figure, " + FirstGoal.count(floor(r)) + ", a tie on the board, it still names " + r.name(),
                at.next() != null && at.next().place() == r.place(), String.valueOf(at.next()));
        check("...one person past it, the next one up, " + above.name() + ", and one more region passed",
                past.next() != null && past.next().place() == above.place() && past.passed() == at.passed() + 1,
                past.next() + " " + at.passed() + "->" + past.passed());
        boolean named = true, rises = true;
        String bad = "";
        int last = -1;
        for (int i = 0; i < ladder.size(); i++) {
            FirstGoal.Rung q = ladder.get(i);
            long short1 = i == 0 ? 0 : floor(ladder.get(i - 1)) + 1;
            FirstGoal.Goal g = FirstGoal.of(wm, Math.min(short1, floor(q)));
            if (g.next() == null || g.next().people() > q.people() || FirstGoal.passed(g.people(), g.next())) {
                named = false;
                bad += q.name() + "; ";
            }
            FirstGoal.Goal over = FirstGoal.of(wm, floor(q) + 1);
            rises &= over.passed() >= i + 1 && over.passed() >= last && (over.next() == null || !FirstGoal.passed(over.people(), over.next()));
            last = over.passed();
        }
        check("walked up the whole ladder, each region is named until the city passes it, never one already passed", named, bad);
        check("...and the count passed only rises, to " + ladder.size(), rises && last == ladder.size(), String.valueOf(last));
    }

    /* ----------------------------- 4. past the top ----------------------------- */

    static void pastTheTop(WorldMeasures wm, List<FirstGoal.Rung> ladder) {
        out.println("--- 4. past the top nothing is wrong ---");
        FirstGoal.Rung top = ladder.get(ladder.size() - 1);
        for (long people : new long[] {floor(top) + 1, Long.MAX_VALUE}) {
            FirstGoal.Goal g = FirstGoal.of(wm, people);
            String at = " (" + FirstGoal.count(people) + " people)";
            check("past " + top.name() + ", the largest: no region to pass, all " + ladder.size() + " passed, nothing to go, the bar full" + at,
                    g.pastTheTop() && g.passed() == ladder.size() && g.toGo() == 0 && g.share() == 1 && g.top().place() == top.place());
            List<String> words = List.of(FirstGoal.name(g), FirstGoal.figure(g), FirstGoal.line(g), FirstGoal.tip(wm, g));
            check("...the words name the largest region and say none is left, with no null or NaN in them" + at,
                    FirstGoal.name(g).equals("All " + ladder.size() + " are smaller.") && FirstGoal.figure(g).equals("Largest · " + top.name())
                            && FirstGoal.line(g).contains(top.name()) && words.stream().noneMatch(w -> w.contains("null") || w.contains("NaN")),
                    words.toString());
            check("...and the tour's last stop takes no goal line" + at, FirstGoal.tourLine(g) == null);
        }
        WorldMeasures none = doctored(root -> { for (JsonObject p : regions(root)) p.getAsJsonObject("f").remove(FirstGoal.MEASURE); });
        FirstGoal.Goal empty = FirstGoal.of(none, 500);
        check("a file with no region's people: an empty ladder, no goal and no top, words that say so", FirstGoal.ladder(none).isEmpty()
                && empty.pastTheTop() && empty.of() == 0 && empty.top() == null && FirstGoal.figure(empty).isEmpty() && FirstGoal.line(empty).isEmpty()
                && FirstGoal.tip(none, empty).startsWith("No city region"), FirstGoal.tip(none, empty));
    }

    /* ----------------------------- 5. the file it is given ----------------------------- */

    static void theFileGiven() {
        out.println("--- 5. it reads the file it is given ---");
        WorldMeasures real = WorldMeasures.load();
        List<FirstGoal.Rung> ladder = FirstGoal.ladder(real);
        FirstGoal.Rung mid = ladder.get(ladder.size() / 2);
        String id = mid.place().id();
        WorldMeasures small = doctored(root -> { for (JsonObject p : regions(root)) if (id.equals(p.get("id").getAsString()))
            p.getAsJsonObject("f").getAsJsonArray(FirstGoal.MEASURE).set(0, new com.google.gson.JsonPrimitive(1000)); });
        FirstGoal.Goal g = FirstGoal.of(small, 500);
        check("a copy with " + mid.name() + "'s people doctored to 1,000: a city of 500 is to pass " + mid.name() + " at 1,000",
                g.next() != null && g.next().place().id().equals(id) && g.next().people() == 1000 && g.passed() == 0, String.valueOf(g.next()));
        FirstGoal.Rung first = ladder.get(0);
        WorldMeasures gone = doctored(root -> { for (JsonObject p : regions(root)) if (first.place().id().equals(p.get("id").getAsString()))
            p.getAsJsonObject("f").remove(FirstGoal.MEASURE); });
        FirstGoal.Goal h = FirstGoal.of(gone, 0);
        check("a copy with " + first.name() + "'s people taken out: off the ladder, absent and not 0, and the next smallest is the goal",
                FirstGoal.ladder(gone).size() == ladder.size() - 1 && FirstGoal.ladder(gone).stream().noneMatch(r -> r.place().id().equals(first.place().id()))
                        && h.next() != null && h.next().place().id().equals(ladder.get(1).place().id()), String.valueOf(h.next()));
        List<FirstGoal.Rung> back = FirstGoal.ladder(real);
        boolean sameRungs = back.size() == ladder.size();
        for (int i = 0; sameRungs && i < back.size(); i++) sameRungs = back.get(i).figure() == ladder.get(i).figure();
        check("the held ladder follows the file it is given: the copies' are their own, and the real file's comes back with its very Figures",
                FirstGoal.ladder(small) != ladder && FirstGoal.ladder(small).stream().anyMatch(r -> r.people() == 1000) && sameRungs);
    }

    /* ----------------------------- the doctored copies ----------------------------- */

    /** The real file parsed, changed by the change, and read again as a file (WorldMeasuresCheck's way). */
    static WorldMeasures doctored(Consumer<JsonObject> change) {
        byte[] bytes;
        try {
            bytes = WorldDataCheck.resource(WorldMeasures.RESOURCE);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        JsonObject root = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
        change.accept(root);
        return WorldMeasures.parse(root.toString());
    }

    /** The file's city regions, as objects to change. */
    static List<JsonObject> regions(JsonObject root) {
        List<JsonObject> out = new ArrayList<>();
        JsonArray places = root.getAsJsonArray("places");
        for (JsonElement e : places) {
            JsonObject p = e.getAsJsonObject();
            if ("region".equals(p.get("kind").getAsString())) out.add(p);
        }
        return out;
    }
}
