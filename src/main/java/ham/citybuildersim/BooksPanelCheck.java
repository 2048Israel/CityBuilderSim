package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.BooksBench;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

/** A skeleton (measuring). */
public class BooksPanelCheck {

    static PrintStream out = System.out;
    static int fails = 0;

    public static void main(String[] args) throws Exception {
        String cannot = BooksBench.startJavaFx();
        if (cannot != null) { out.println("BooksPanelCheck: skipped, JavaFX cannot start here (" + cannot + ")"); System.exit(0); }
        try { run(); } catch (Throwable t) { t.printStackTrace(out); fails++; }
        System.exit(fails == 0 ? 0 : 1);
    }

    static void run() throws Exception {
        GameFiles files = GameFiles.scratch("panel");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.save(files);
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        Game g;
        BooksBench b;
        try {
            g = FollowBench.fx(() -> {
                Game made = LongPlaytest.probeTodayCity(files, null);
                for (Sector s : made.getSectors().all()) {
                    List<BuildingsTemplate> own = made.getBuildingManager().getTemplatesBySector(s.key());
                    if (!own.isEmpty() && s.buildingsStanding() == 0) made.getBuildingManager().addStack(own.get(0), 1, true);
                }
                for (int i = 0; i < 14; i++) made.toggleNextMonth();
                return made;
            });
            b = new BooksBench(g);
        } finally { System.setOut(real); }
        out.println("month " + g.getMonth());
        String only = System.getProperty("panel.only", "");
        for (String p : List.of("Overview", "Revenue", "Spending", "Output")) {
            if (!("gov " + p).contains(only)) continue;
            b.government(p);
            say("gov " + p + " panel=" + b.inPanel(), b.faults());
        }
        b.sectors();
        if ("list".contains(only)) say("list panel=" + b.inPanel(), b.faults());
        for (Sector s : g.getSectors().all()) for (String p : List.of("Operations", "Income", "Balance sheet", "Cash & debt", "Investors")) for (boolean st : new boolean[]{false, true}) {
            if (st && p.equals("Operations")) continue;
            String name = "sector " + s.key() + " " + p + (st ? " statement" : "");
            if (!name.contains(only)) continue;
            b.sector(s.key(), p, st);
            say(name, b.faults());
        }
    }

    static void say(String what, List<String> faults) {
        out.println(what + ": " + faults.size());
        int max = Integer.getInteger("panel.max", 6);
        for (int i = 0; i < Math.min(max, faults.size()); i++) out.println("     " + faults.get(i));
    }
}
