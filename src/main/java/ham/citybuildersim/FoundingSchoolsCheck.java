package ham.citybuildersim;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ham.citybuildersim.ResearchCatalog.Field;

/**
 * The founding schools (EDU2, 2026-11-30): a founded city holds school places at every level its year had, and a few of a research faculty.
 *
 * WHY. Jerus: "city with nothing starts with some space, aka say 50 seats at each step, including college or something ... perhaps give the starting
 * base a few high level posts as well? like only a few?" A founded city had no place at any school until the town was large enough to warrant one,
 * so nobody who grew up in it before then finished any school, and no research could be done in it (FoundingSchools has the whole of it).
 *
 * What this has to prove:
 *   1. EACH PRESET, TODAY'S FOUNDING AND 1900'S: the places at every level are the dials', none where the year had none and none at a professional
 *      school, with no school standing; the faculty, the room they make and the posts a grant could buy; and against a twin without them the
 *      founding's cash, vault, debt, ground, posts and workers are the same: they cost what the founding doctor costs, nothing. Through both doors.
 *   2. ONE SET FOR EACH FOUNDING ENDOWMENT: K of them, K sets, as the care and the police are.
 *   3. A SCHOOL BUILT ADDS TO THEM: its own seats at its own staffing beside the founding's, which no staffing discounts; pulled down, they are left.
 *   4. THE PLACES TEACH: pupils at each stage the year had, diplomas (1900's at the year's share of its teens since EDU3), and today's students
 *      at the college and the university; their fees reach the treasury, the schools cost it nothing, and the money audit closes every month.
 *      A 1900 village's young learn their trades at work as they did, less those its high school gave the diploma. The twin teaches nobody.
 *   5. THE FACULTY RESEARCH, AND A GRANT BUYS THE POSTS THEY HAVE ROOM FOR: the researchers are the faculty's share of the staff; the posts are
 *      jobs of the city's, filled and paid as any, two in each field the faculty are in and none in the rest. The twin's grant buys nothing. A city
 *      founded on today's discoveries has nothing for them to find.
 *   6. SAVED: a city saved at its founding, before its first month, loads with the same places and plays on to the bit; a save without the key (an older build's) loads without
 *      them, whatever the world it loads into was founded with, and writes none.
 *   7. NO SCHOOL IS LISTED FOR THEIR SAKE: with only the founding's places a university is listed at a first school's share and not before, and
 *      with a school of its kind standing, at a class's worth.
 */
public class FoundingSchoolsCheck {

    static int fails = 0;
    static final PrintStream out = System.out;
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** The months a fixture village is played: past its first crews, pupils and students. */
    static final int VILLAGE_MONTHS = 18;

    /** The months a village is taught: past a college's course. */
    static final int TAUGHT_MONTHS = 30;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-150s %s%s%n", label, ok ? "OK" : "FAIL", detail.isEmpty() ? "" : "  " + detail);
    }

    static void quietly(Runnable work) {
        PrintStream real = System.out;
        System.setOut(QUIET);
        try { work.run(); } finally { System.setOut(real); }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT);
        PrintStream report = LongPlaytest.out;
        LongPlaytest.out = QUIET;
        try {
            eachPreset();
            eachEndowment();
            aSchoolAdds();
            theyTeach();
            theyResearch();
            saved();
            listed();
        } finally {
            LongPlaytest.out = report;
        }
        out.println();
        out.println(fails == 0 ? "All founding school checks passed." : fails + " founding school check(s) FAILED.");
        System.exit(fails);
    }

    /* ------------------------------------------------ the fixtures ------------------------------------------------ */

    static Founding founding(Founding.Preset preset, boolean the1900Way) {
        Founding f = preset == Founding.Preset.CUSTOM
                ? Founding.custom("Schooltown", 2 * Founding.LEAN_CASH, 2 * Founding.LEAN_RESERVE_USD, WorldEconomy.DEFAULT_MEAN_INFLATION)
                : Founding.named("Schooltown", preset, WorldEconomy.DEFAULT_MEAN_INFLATION);
        return f.withUnfitted(the1900Way);
    }

    /** A city founded and started, or its twin: the same city without the founding schools, as a city of an older save's is. */
    static Game founded(String label, Founding f, boolean schools) {
        Game[] g = new Game[1];
        quietly(() -> {
            LongPlaytest.resetTheFloat();
            g[0] = new Game(GameFiles.scratch("founding-schools-" + label), f);
            g[0].run();
            if (!schools) g[0].getBuildingManager().setFoundingSchools(FoundingSchools.NONE);
        });
        return g[0];
    }

    /** ...with the playtest's village laid out in it: people to teach. */
    static Game village(String label, boolean the1900Way, boolean schools) {
        Game g = founded(label, founding(Founding.Preset.STANDARD, the1900Way), schools);
        quietly(() -> {
            LongPlaytest.villageBuild(g, "House", 60);
            LongPlaytest.villageBuild(g, "Convenience Store", 4);
            LongPlaytest.villageBuild(g, "Mixed Farm", 2);
        });
        return g;
    }

    static boolean audited(Game g) {
        return Math.abs(g.getLastMoneyAudit().residual) <= MoneyAudit.tolerance(g.getLastMoneyAudit().moved());
    }

    static double[] fill(Game g, double share) {
        double[] f = new double[JobType.values().length];
        Arrays.fill(f, share);
        return f;
    }

    /** What the dials say a level's places come to for one endowment, worked out here. */
    static double expected(boolean the1900Way, EducationType type) {
        double town = Healthcare.FOUNDING_CITY;
        double children = town * PopulationCohorts.equilibriumShare(AgeBand.CHILD), teens = town * PopulationCohorts.equilibriumShare(AgeBand.TEEN);
        return switch (type) {
            case ELEMENTARY -> children * Education.ELEMENTARY_SHARE * (the1900Way ? Education.FOUNDING_ELEMENTARY_1900 : Education.FOUNDING_ELEMENTARY);
            case MIDDLE -> children * (1 - Education.ELEMENTARY_SHARE) * (the1900Way ? Education.FOUNDING_MIDDLE_1900 : Education.FOUNDING_MIDDLE);
            case HIGH -> teens * (the1900Way ? Education.FOUNDING_HIGH_1900 : Education.FOUNDING_HIGH);
            case COLLEGE -> town * (the1900Way ? Education.FOUNDING_COLLEGE_1900 : Education.FOUNDING_COLLEGE);
            case UNIVERSITY -> town * (the1900Way ? Education.FOUNDING_UNIVERSITY_1900 : Education.FOUNDING_UNIVERSITY);
            default -> 0;
        };
    }

    static boolean near(double a, double b) { return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.abs(b)); }

    /** Whether a city's places are K sets of its year's, staffed or not. */
    static boolean places(Game g, boolean the1900Way, int k) {
        BuildingManager bm = g.getBuildingManager();
        double[] built = bm.getBuiltEducationPlaces(), staffed = bm.getStaffedEducationPlaces(fill(g, 1)), idle = bm.getStaffedEducationPlaces(fill(g, 0));
        boolean ok = true;
        for (EducationType t : EducationType.values()) {
            double want = k * expected(the1900Way, t);
            ok &= near(built[t.ordinal()], want) && near(staffed[t.ordinal()], want) && near(idle[t.ordinal()], want) && near(bm.foundingPlaces(t), want);
        }
        return ok;
    }

    static int schoolsStanding(Game g) {
        int n = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getTeaches() != null && t.getTeaches() != EducationType.NONE) n += g.getBuildingManager().getQuantity(t.getId());
        }
        return n;
    }

    static Map<Field, Integer> postsWithRoom(Game g) {
        EnumMap<Field, Integer> posts = new EnumMap<>(Field.class);
        EnumMap<Field, Double> staff = g.researchStaff(null);
        for (Field f : Field.values()) posts.put(f, Research.posts(1e12, 1, Research.room(staff.getOrDefault(f, 0.0))));
        return posts;
    }

    /* ------------------------------------------------ 1 ------------------------------------------------ */

    static void eachPreset() {
        out.println("--- 1. each preset, today's founding and 1900's: the places, the faculty and what they cost ---");
        for (Founding.Preset preset : Founding.Preset.values()) {
            for (boolean the1900Way : new boolean[]{false, true}) {
                String city = preset.label() + (the1900Way ? ", 1900: " : ", today: ");
                String file = preset.name().toLowerCase(Locale.ROOT) + (the1900Way ? "-1900" : "-today");
                Game g = founded(file, founding(preset, the1900Way), true);
                Game twin = founded(file + "-twin", founding(preset, the1900Way), false);
                BuildingManager bm = g.getBuildingManager();
                check(city + "fixture: founded the way asked, with no school standing and its twin without founding schools",
                        g.foundedUnfitted() == the1900Way && schoolsStanding(g) == 0 && twin.getBuildingManager().getFoundingSchools() == FoundingSchools.NONE);
                check(city + "the places at every level are its year's dials', whole whatever the staffing, and none at a professional school",
                        places(g, the1900Way, 1) && Arrays.stream(EducationType.values()).filter(EducationType::isProfessional).allMatch(t -> bm.foundingPlaces(t) == 0),
                        Arrays.toString(bm.getBuiltEducationPlaces()));
                // EDU3: 1900's town has its high school, one in ten of its teens having gone (FOUNDING_HIGH_1900), since a stage teaches the year's
                // share of its age (SchoolAttendance); until EDU3 the year had none here, the seats teaching every teen of the age.
                check(city + (the1900Way ? "the common school's two stages and the high school have some, and there is no college and no university" : "every level from elementary to university has some"),
                        bm.foundingPlaces(EducationType.ELEMENTARY) >= 1 && bm.foundingPlaces(EducationType.MIDDLE) >= 1 && bm.foundingPlaces(EducationType.HIGH) >= 1
                        && (the1900Way ? bm.foundingPlaces(EducationType.COLLEGE) == 0 && bm.foundingPlaces(EducationType.UNIVERSITY) == 0
                                       : bm.foundingPlaces(EducationType.COLLEGE) >= 1 && bm.foundingPlaces(EducationType.UNIVERSITY) >= 1));
                EnumMap<Field, Double> faculty = g.foundingFaculty();
                double science = the1900Way ? Education.FOUNDING_SCIENCE_1900 : Education.FOUNDING_SCIENCE, policy = the1900Way ? Education.FOUNDING_POLICY_1900 : Education.FOUNDING_POLICY;
                check(city + "the faculty are the dials' scientists and policy staff by field, and only a few",
                        near(faculty.getOrDefault(Field.ENGINEERING, 0.0) + faculty.getOrDefault(Field.MEDICINE, 0.0), science)
                        && near(faculty.getOrDefault(Field.BUSINESS, 0.0) + faculty.getOrDefault(Field.LAW, 0.0), policy)
                        && science + policy <= 4 && faculty.equals(g.researchStaff(null)) && faculty.equals(g.researchStaff(fill(g, 0))), faculty.toString());
                Map<Field, Integer> posts = postsWithRoom(g);
                check(city + "they make room for two posts in each field they are in, and none in the rest",
                        Arrays.stream(Field.values()).allMatch(f -> posts.get(f) == (faculty.containsKey(f) ? 2 : 0)) && faculty.size() == (the1900Way ? 2 : 4), posts.toString());
                check(city + "the twin has no place and no faculty", Arrays.stream(twin.getBuildingManager().getBuiltEducationPlaces()).allMatch(p -> p == 0)
                        && twin.foundingFaculty().isEmpty() && twin.researchStaff(null).isEmpty());
                check(city + "they cost the founding nothing: its cash, vault, debt, ground and posts are the twin's, and its cash and vault the founding's own",
                        g.getCash() == twin.getCash() && g.getCash() == g.getFoundingCash() && g.getForeignAccounts().getReserves() == twin.getForeignAccounts().getReserves()
                        && g.getDebtManager().getAllPrincipal() == twin.getDebtManager().getAllPrincipal()
                        && g.getLandManager().getAllocatedSqFt() == twin.getLandManager().getAllocatedSqFt()
                        && Arrays.equals(bm.getTotalJobs(), twin.getBuildingManager().getTotalJobs())
                        && bm.getStackCount() == twin.getBuildingManager().getStackCount(), g.getCash() + " against " + twin.getCash());
            }
        }
        Game g = founded("second", founding(Founding.Preset.STANDARD, false), true);
        quietly(() -> g.newGame(founding(Founding.Preset.STANDARD, true)));
        boolean first = g.foundedUnfitted() && places(g, true, 1);
        quietly(() -> g.newGame(founding(Founding.Preset.STANDARD, false)));
        check("a second city founded from the menu has its own year's, and a third after it", first && !g.foundedUnfitted() && places(g, false, 1));
    }

    /* ------------------------------------------------ 2 ------------------------------------------------ */

    static void eachEndowment() {
        out.println("\n--- 2. one set for each founding endowment ---");
        for (boolean the1900Way : new boolean[]{false, true}) {
            String city = the1900Way ? "1900: " : "today: ";
            Game g = founded("endowments" + the1900Way, founding(Founding.Preset.STANDARD, the1900Way), true);
            double staff = g.foundingFaculty().values().stream().mapToDouble(Double::doubleValue).sum();
            boolean fixture = g.getBuildingManager().getFoundingEndowments() == 1 && staff > 0;
            check(city + "fixture: a founded city holds one endowment, and its faculty", fixture);
            boolean ok = true;
            for (int k : new int[]{2, 7}) {
                g.getBuildingManager().setFoundingEndowments(k);
                ok &= places(g, the1900Way, k) && near(g.foundingFaculty().values().stream().mapToDouble(Double::doubleValue).sum(), k * staff);
            }
            check(city + "a city of two endowments, and of seven, holds two sets of places and faculty, and seven", ok);
        }
    }

    /* ------------------------------------------------ 3 ------------------------------------------------ */

    static void aSchoolAdds() {
        out.println("\n--- 3. a school the city builds adds to the founding's ---");
        Game g = founded("school", founding(Founding.Preset.WEALTHY, false), true);
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate school = EducationCheck.t(g, "Elementary School");
        quietly(() -> g.buildStack(school, 1, true));
        int i = EducationType.ELEMENTARY.ordinal();
        double own = school.getCapacity(), founding = expected(false, EducationType.ELEMENTARY);
        check("fixture: one elementary school stands, which needs staff", bm.getQuantity(school.getId()) == 1 && own > 0);
        check("its seats are beside the founding's", near(bm.getBuiltEducationPlaces()[i], founding + own) && near(bm.getStaffedEducationPlaces(fill(g, 1))[i], founding + own));
        check("...at half its staff, half of its own and all of the founding's; with none, the founding's alone",
                near(bm.getStaffedEducationPlaces(fill(g, .5))[i], founding + own / 2) && near(bm.getStaffedEducationPlaces(fill(g, 0))[i], founding),
                bm.getStaffedEducationPlaces(fill(g, .5))[i] + " with half the staff");
        check("...and no other stage's are more for it", near(bm.getBuiltEducationPlaces()[EducationType.MIDDLE.ordinal()], expected(false, EducationType.MIDDLE))
                && near(bm.getBuiltEducationPlaces()[EducationType.HIGH.ordinal()], expected(false, EducationType.HIGH)));
        quietly(() -> bm.retire(school, 1));
        check("pulled down, it leaves the founding's", bm.getQuantity(school.getId()) == 0 && places(g, false, 1));
    }

    /* ------------------------------------------------ 4 ------------------------------------------------ */

    /** What a village's schools did over its months. */
    static class Taught {
        double diplomas, fees, cost, college, university, professional, apprentices, apprenticesDue;
        boolean audited = true, inSeats = true, some = true;
        Game g;
    }

    static Taught taught(String label, boolean the1900Way, boolean schools) {
        Taught t = new Taught();
        Game g = village(label, the1900Way, schools);
        t.g = g;
        for (int m = 0; m < TAUGHT_MONTHS; m++) {
            quietly(() -> g.simulateMonths(1));
            Education ed = g.getEducation();
            double[] places = g.getBuildingManager().getBuiltEducationPlaces();
            t.audited &= audited(g);
            t.diplomas += ed.getNewDiplomas();
            t.apprentices += g.getPopulationManager().getLastApprentices();
            // PopulationManager.apprentice()'s law: those who came of age at the year's trade share, less those the high school gave the diploma (EDU3: 1900's has one).
            t.apprenticesDue += Math.max(0, g.getCohorts().getPromoted(AgeBand.TEEN) * ArrivalMix.tradeShareAt(g.getMonth()) - Math.max(0, ed.getNewDiplomas()));
            t.fees += ed.getFees();
            t.cost += ed.getGrossCost();
            for (EducationType type : EducationType.values()) {
                if (type == EducationType.NONE) continue;
                double in = type.isAdult() ? ed.studentBody(type) : ed.getEnrolled(type);
                t.inSeats &= in <= places[type.ordinal()] + 1e-9;
                if (type == EducationType.COLLEGE) t.college += in;
                else if (type == EducationType.UNIVERSITY) t.university += in;
                else if (type.isProfessional()) t.professional += in;
                else if (m >= VILLAGE_MONTHS) t.some &= in > 0;
            }
        }
        return t;
    }

    static void theyTeach() {
        out.println("\n--- 4. the places teach: pupils, diplomas, students, fees and no cost ---");
        for (boolean the1900Way : new boolean[]{false, true}) {
            String city = the1900Way ? "1900: " : "today: ";
            Taught with = taught("taught" + the1900Way, the1900Way, true), without = taught("untaught" + the1900Way, the1900Way, false);
            check(city + "fixture: both villages have people and no school the city built", with.g.getPopulationManager().getPopulation() > 0
                    && without.g.getPopulationManager().getPopulation() > 0 && schoolsStanding(with.g) == 0 && schoolsStanding(without.g) == 0);
            check(city + "from month " + (VILLAGE_MONTHS + 1) + " there are pupils at elementary, middle and high school, and diplomas"
                    + (the1900Way ? ", the year's share of the teens (EDU3; SchoolAttendanceCheck has the share)" : ""), with.some && with.diplomas > 0,
                    String.format("%.2f diplomas in %d months", with.diplomas, TAUGHT_MONTHS));
            check(city + (the1900Way ? "and no student at a college or a university, there being none" : "and students at the college and the university"),
                    (the1900Way ? with.college + with.university == 0 : with.college > 0 && with.university > 0) && with.professional == 0,
                    String.format("%.1f student months at college, %.1f at university", with.college, with.university));
            check(city + "nobody is taught without a place", with.inSeats);
            check(city + "their fees are the treasury's and the schools cost it nothing", with.fees > 0 && with.cost == 0, String.format("fees %.1f", with.fees));
            check(city + "the money audit closes every month, with them and without", with.audited && without.audited);
            if (the1900Way) check(city + "fixture and law: its young are apprenticed, every one the year's trade share asks for less those its high school gave the diploma, as the twin's are",
                    with.apprentices > 0 && near(with.apprentices, with.apprenticesDue) && near(without.apprentices, without.apprenticesDue),
                    String.format("%.4f of %.4f, and %.4f of %.4f", with.apprentices, with.apprenticesDue, without.apprentices, without.apprenticesDue));
            check(city + "the twin teaches nobody", without.diplomas == 0 && without.college + without.university + without.professional == 0 && without.fees == 0);
        }
    }

    /* ------------------------------------------------ 5 ------------------------------------------------ */

    static void grants(Game g) {
        for (Field f : Field.values()) g.getResearch().setGrant(f, 3 * Research.postCost(f, g.getPopulationManager().getWagesPerType()));
    }

    static void theyResearch() {
        out.println("\n--- 5. the faculty research, and a grant buys the posts they have room for ---");
        Game g = village("faculty", true, true), twin = village("no-faculty", true, false);
        quietly(() -> { g.simulateMonths(VILLAGE_MONTHS); twin.simulateMonths(VILLAGE_MONTHS); });
        Research r = g.getResearch();
        check("1900, with no grant: the researchers are the faculty's own time, in engineering and in medicine",
                near(r.researchers(Field.ENGINEERING), Research.FACULTY_SHARE * Education.FOUNDING_SCIENCE_1900 / 2)
                && near(r.researchers(Field.MEDICINE), Research.FACULTY_SHARE * Education.FOUNDING_SCIENCE_1900 / 2)
                && r.researchers(Field.BUSINESS) == 0 && r.researchers(Field.LAW) == 0, r.researchers(Field.ENGINEERING) + " and " + r.researchers(Field.MEDICINE));
        check("...at work on what is open to be found, and costing nothing", r.idle(Field.ENGINEERING) < r.researchers(Field.ENGINEERING)
                && !r.piles().isEmpty() && g.getEconomyManager().getResearchBill() == 0);
        check("...and the twin has no researcher and nothing begun", Arrays.stream(Field.values()).allMatch(f -> twin.getResearch().researchers(f) == 0) && twin.getResearch().piles().isEmpty());
        grants(g);
        grants(twin);
        quietly(() -> { g.simulateMonths(1); twin.simulateMonths(1); });
        check("a grant for three posts in every field buys the two there is room for in engineering and in medicine, and none in business or law",
                r.posts(Field.ENGINEERING) == 2 && r.posts(Field.MEDICINE) == 2 && r.posts(Field.BUSINESS) == 0 && r.posts(Field.LAW) == 0);
        long[] jobs = g.getPopulationManager().getJobs(), buildings = g.getBuildingManager().getTotalJobs(), posts = r.jobs();
        boolean among = Arrays.stream(posts).sum() > 0;
        for (JobType type : JobType.values()) among &= jobs[type.ordinal()] == buildings[type.ordinal()] + posts[type.ordinal()];
        check("...they are jobs among the city's, paid from the treasury, and the money audit closes", among && g.getEconomyManager().getResearchBill() > 0 && audited(g),
                String.format("%d jobs, a bill of %.2f", Arrays.stream(posts).sum(), g.getEconomyManager().getResearchBill()));
        double[] fill = g.getResearchFill();
        check("...and the researchers are the faculty's time and the posts filled", near(r.researchers(Field.ENGINEERING),
                Research.FACULTY_SHARE * Education.FOUNDING_SCIENCE_1900 / 2 + Research.filledResearchers(Field.ENGINEERING, 2, fill)), "" + r.researchers(Field.ENGINEERING));
        check("...where the twin's grants buy no post", Arrays.stream(Field.values()).allMatch(f -> twin.getResearch().posts(f) == 0)
                && twin.getEconomyManager().getResearchBill() == 0 && audited(twin));
        Game now = village("faculty-today", false, true);
        quietly(() -> now.simulateMonths(VILLAGE_MONTHS));
        check("today: the faculty are in every field, and idle, everything being known", Arrays.stream(Field.values()).allMatch(f -> now.getResearch().researchers(f) > 0
                && now.getResearch().idle(f) == now.getResearch().researchers(f)));
    }

    /* ------------------------------------------------ 6 ------------------------------------------------ */

    static Game loaded(Game g) {
        Game[] back = new Game[1];
        quietly(() -> { back[0] = new Game(g.getGameFiles()); back[0].loadGameSave(10); });
        return back[0];
    }

    static void save(Game g) {
        quietly(() -> { g.saveGame(10, "founding schools"); g.awaitSaves(); });
    }

    static List<String> months(Game g, int n) {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            quietly(() -> g.simulateMonths(1));
            lines.add(DeterminismCheck.fingerprint(g) + " " + Arrays.toString(g.getEducation().getStudying()) + " " + g.getEducation().getFees() + " " + audited(g));
        }
        return lines;
    }

    static void saved() throws Exception {
        out.println("\n--- 6. saved and loaded, and a save without them ---");
        for (boolean the1900Way : new boolean[]{false, true}) {
            String city = the1900Way ? "1900: " : "today: ";
            Game g = village("save" + the1900Way, the1900Way, true);
            save(g);
            check(city + "fixture: saved at the founding, before its first month", g.getMonth() == ResearchView.FIRST_MONTH && Files.exists(g.getGameFiles().saveFile(10)));
            JsonObject json = JsonParser.parseString(Files.readString(g.getGameFiles().saveFile(10))).getAsJsonObject();
            check(city + "the save names its founding schools", json.has("foundingSchools") && json.get("foundingSchools").getAsString().equals(g.getBuildingManager().getFoundingSchools().name()));
            Game back = loaded(g);
            check(city + "loaded, its places and its faculty are the same to the bit", back.getLoadFailure() == null
                    && Arrays.equals(g.getBuildingManager().getBuiltEducationPlaces(), back.getBuildingManager().getBuiltEducationPlaces())
                    && g.foundingFaculty().equals(back.foundingFaculty()) && places(back, the1900Way, 1));
            check(city + "...and so is the city, its cash and its vault", DeterminismCheck.fingerprint(g).equals(DeterminismCheck.fingerprint(back))
                    && g.getForeignAccounts().getReserves() == back.getForeignAccounts().getReserves());
            List<String> live = months(g, 6), again = months(back, 6);
            check(city + "...and it plays its first six months to the bit", live.equals(again), live.equals(again) ? "" : firstOff(live, again));

            json.remove("foundingSchools");
            Files.writeString(g.getGameFiles().saveFile(10), json.toString(), StandardCharsets.UTF_8);
            Game old = loaded(g);
            check(city + "a save without the key loads with no founding school and no faculty, whatever the world it loads into was founded with",
                    old.getLoadFailure() == null && old.getBuildingManager().getFoundingSchools() == FoundingSchools.NONE
                    && Arrays.stream(old.getBuildingManager().getBuiltEducationPlaces()).allMatch(p -> p == 0) && old.foundingFaculty().isEmpty());
            Game twin = village("save-twin" + the1900Way, the1900Way, false);
            List<String> read = months(old, 6), plain = months(twin, 6);
            check(city + "...and plays as a city without them does, to the bit", read.equals(plain), read.equals(plain) ? "" : firstOff(read, plain));
            save(old);
            check(city + "...and writes none", !JsonParser.parseString(Files.readString(old.getGameFiles().saveFile(10))).getAsJsonObject().has("foundingSchools"));
        }
        check("a name no build wrote reads as none", FoundingSchools.read("Y2150") == FoundingSchools.NONE && FoundingSchools.read(null) == FoundingSchools.NONE
                && FoundingSchools.read("Y1900") == FoundingSchools.Y1900 && FoundingSchools.read("TODAY") == FoundingSchools.TODAY);
    }

    static String firstOff(List<String> a, List<String> b) {
        for (int i = 0; i < a.size(); i++) if (!a.get(i).equals(b.get(i))) return "month " + (i + 1) + ": " + a.get(i) + " against " + b.get(i);
        return "";
    }

    /* ------------------------------------------------ 7 ------------------------------------------------ */

    static void listed() {
        out.println("\n--- 7. no school is listed for their sake ---");
        Game g = founded("listed", founding(Founding.Preset.WEALTHY, false), true);
        EducationType type = EducationType.UNIVERSITY;
        double seats = g.getBuildingManager().getBuiltEducationPlaces()[type.ordinal()];
        double first = CityNeeds.FIRST_SCHOOL_SHARE * CityNeeds.smallestSchool(g, type);
        check("fixture: a founded city has university places and no university, and a first one's share is more than a class and more than they are",
                seats > 0 && schoolsStanding(g) == 0 && first > CityNeeds.SEATS_FLOOR && first > seats, String.format("%.1f places, a first school's %.0f", seats, first));
        check("with the founding's places alone it is not listed at a seat less than a first school's share, nor at one more than they are",
                !CityNeeds.listsSchool(g, type, first - 1, seats) && !CityNeeds.listsSchool(g, type, seats + 1, seats));
        check("...and is at that share", CityNeeds.listsSchool(g, type, first, seats));
        BuildingsTemplate university = EducationCheck.t(g, "University");
        quietly(() -> g.buildStack(university, 1, true));
        double staffed = g.getBuildingManager().getStaffedEducationPlaces(fill(g, 1))[type.ordinal()];
        check("with a university standing and staffed it is listed at a class's worth, as it was", staffed > seats
                && CityNeeds.listsSchool(g, type, CityNeeds.SEATS_FLOOR, staffed) && !CityNeeds.listsSchool(g, type, CityNeeds.SEATS_FLOOR - 1, staffed));
    }
}
