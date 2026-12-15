package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The city's first goal (FG1, Jerus 2026-12-11): the next city region of the Rankings' Real world 2025 board to pass in
 * people, one step up at a time - "next to pass: Hobart at 60,001 people" - and, once the city has passed it, the one
 * above it.
 *
 * <p>WHY. A new player half an hour in cannot tell whether the city is doing well (Jerus, 2026-12-11, from the desk chat,
 * "Yes, send it"): the header says 609 people, and nothing says whether that is much. The Rankings board already ranks the
 * city among the real world's 62 city regions on every measure (WorldMeasures, world-2025.json); this takes the one rung
 * above the city on people and names it where a new player sees it - the card under the needs sidebar (ui.GoalCard) and
 * the tour's last card (FirstHour.goalLine(), TOUR1's seam). City regions alone, as the brief has it: a city measured
 * against cities, not against the nations the board also ranks. Not the founded spot's own growth: the game holds no
 * history for a place, only the file's latest figure of each region.
 *
 * <p>Pure: every figure through WorldMeasures' getters (Place.figure(MEASURE)), never a copy, so a re-baked file moves the
 * goal with it; the city's people are the header's (PopulationManager.getPopulation(): the POPULATION tile's figure, and
 * the month's line in the history the board ranks the city by). Nothing is saved: the goal is read again at every draw.
 */
public final class FirstGoal {
    private FirstGoal() { }

    /** The measure the goal climbs: the Rankings' people (everyone alive; each region's latest figure in the file's window). */
    public static final String MEASURE = "people";

    /** One rung: a city region and its figure for MEASURE as the file has it (its value, year, mark and source). */
    public record Rung(WorldMeasures.Place place, WorldMeasures.Figure figure) {
        /** The region's name, as the board writes it. */
        public String name() { return place.name(); }

        /** The region's people. */
        public double people() { return figure.value(); }
    }

    /**
     * The goal for a city: the rung to pass next (null past the top), the city's people, how many rungs it has passed of
     * how many there are, and the top rung (the largest region; null with no rung at all).
     */
    public record Goal(Rung next, long people, int passed, int of, Rung top) {
        /** Whether the city has passed every region on the ladder: no next rung. */
        public boolean pastTheTop() { return next == null; }

        /** The people the city still needs to pass the next region (its figure, whole, plus one, less the city's); 0 past the top. */
        public long toGo() {
            return next == null ? 0 : Math.max(1, (long) Math.floor(next.people()) + 1 - people);
        }

        /** How far the city is to the next region: its people over the region's, 0 to 1; 1 past the top. */
        public double share() {
            return next == null ? 1 : Math.max(0, Math.min(1, people / next.people()));
        }
    }

    /**
     * The ladder: every city region of the file with a figure for MEASURE, smallest first, a tie by name (the board's own
     * order for a tie, Rankings.rank()). A region the file gives no figure is not on it: absent, never 0. Held for the file
     * it was built from and built again only for another (WorldMeasures.load() keeps one instance and nothing changes it),
     * so the card's redraws sort nothing (REV-FG1); unmodifiable, as it is shared.
     */
    public static List<Rung> ladder(WorldMeasures wm) {
        Held h = held;
        if (h != null && h.wm() == wm) return h.ladder();
        List<Rung> out = new ArrayList<>();
        for (WorldMeasures.Place p : wm.regions()) {
            WorldMeasures.Figure f = p.figure(MEASURE);
            if (f != null && Double.isFinite(f.value()) && f.value() > 0) out.add(new Rung(p, f));
        }
        out.sort(Comparator.comparingDouble(Rung::people).thenComparing(Rung::name));
        List<Rung> ladder = List.copyOf(out);
        held = new Held(wm, ladder);
        return ladder;
    }

    /** The ladder last built and the file it was built from, one slot: a fixture's copy of the file takes it, the next draw's load() takes it back. */
    private record Held(WorldMeasures wm, List<Rung> ladder) { }

    private static volatile Held held;

    /** Whether a city of `people` has passed a rung: more people than its figure (the same figure ties on the board, a shared rank, so it is not passed). */
    public static boolean passed(long people, Rung r) {
        return people > r.people();
    }

    /** The goal for a city of `people` on the file's ladder: the smallest region it has not passed. */
    public static Goal of(WorldMeasures wm, long people) {
        List<Rung> ladder = ladder(wm);
        int passed = 0;
        while (passed < ladder.size() && passed(people, ladder.get(passed))) passed++;
        Rung next = passed < ladder.size() ? ladder.get(passed) : null;
        Rung top = ladder.isEmpty() ? null : ladder.get(ladder.size() - 1);
        return new Goal(next, people, passed, ladder.size(), top);
    }

    /** The goal for a live city: its people as the header reads them, on the resources' file. */
    public static Goal of(Game g) {
        return of(WorldMeasures.load(), g.getPopulationManager().getPopulation());
    }

    /* ===== THE WORDS (the card's and the tour's) ===== */

    /** The card's head while there is a region to pass. */
    public static final String HEAD = "NEXT TO PASS";

    /** ...and past the top. */
    public static final String HEAD_TOP = "CITY REGIONS";

    /** A count of people as the header writes one: whole, in groups of three ("60,001"). */
    public static String count(double people) {
        return String.format(Locale.US, "%,d", Math.round(people));
    }

    /** The card's name line: the region to pass, or past the top how many were passed. */
    public static String name(Goal g) {
        return g.pastTheTop() ? "All " + g.of() + " passed" : g.next().name();
    }

    /** The card's figure line: the region's people, or past the top the largest region's name. */
    public static String figure(Goal g) {
        if (!g.pastTheTop()) return count(g.next().people()) + " people";
        return g.top() == null ? "" : "largest " + g.top().name();
    }

    /** The card's foot: the city's own people, beside the bar. */
    public static String yours(Goal g) {
        return "you " + count(g.people());
    }

    /** The goal in a line: "Next to pass: Hobart at 60,001 people." */
    public static String line(Goal g) {
        if (g.pastTheTop()) return g.top() == null ? "" : "Every city region on the Rankings passed: the largest, " + g.top().name()
                + ", has " + count(g.top().people()) + " people.";
        return "Next to pass: " + g.next().name() + " at " + count(g.next().people()) + " people.";
    }

    /**
     * The tour's last card's sentence (FirstHour.goalLine()), null past the top: the card under Needs names it from then on. Jerus's
     * words on TOUR2's picture: the region to pass and its people; the card's next sentence says where the goal card stands.
     */
    public static String tourLine(Goal g) {
        if (g.pastTheTop()) return null;
        return "Exceed the population of " + g.next().name() + " (" + count(g.next().people()) + " people).";
    }

    /** The card's hover: the region, its nation, the figure's year and mark, the city's people and what is left, and the click. */
    public static String tip(WorldMeasures wm, Goal g) {
        StringBuilder s = new StringBuilder();
        Rung r = g.pastTheTop() ? g.top() : g.next();
        if (r == null) return "No city region on the Rankings has a figure for its people.";
        WorldMeasures.Place nation = r.place().nation() == null ? null : wm.place(r.place().nation());
        WorldMeasures.Mark mark = wm.marks().get(r.figure().mark());
        String of = r.name() + (nation == null ? "" : ", " + nation.name()) + ": " + count(r.people()) + " people in " + r.figure().year()
                + (mark == null ? "" : " (" + mark.name() + ")") + ", on the Rankings' Real world " + wm.year() + " board.";
        if (g.pastTheTop()) {
            s.append("Your city has more people than every city region on the Rankings. The largest is ").append(of);
        } else {
            s.append(of).append("\nYour city: ").append(count(g.people())).append(" people, ").append(count(g.toGo())).append(" to go.");
            s.append("\nPassed ").append(g.passed()).append(" of ").append(g.of()).append(" city regions; each one passed names the next.");
        }
        s.append("\nClick: Rankings, with ").append(r.name()).append(" open.");
        return s.toString();
    }
}
