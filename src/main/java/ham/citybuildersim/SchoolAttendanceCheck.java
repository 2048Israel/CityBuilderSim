package ham.citybuildersim;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Verifies who goes to school by year (EDU3, 2026-12-02; SchoolAttendance): a basic stage teaches the year's share of its age in a city
 * founded the 1900 way, and every child of it in every other. Not part of the game.
 *
 * WHY. Until EDU3 a basic stage seated whoever was the age, so EDU2 could not give 1900's town its high school: a handful of seats taught
 * every teen of a village (.63 of them at month 12), where one in ten of the country's went. The figures that would look plausible wrong are
 * a share read off the wrong year or the wrong table, a today's city that moved, and pupils who are neither taught nor left out.
 *
 * What this has to prove:
 *   1. THE SERIES ARE THE TABLES': each knot's ratio is its table's (the high school's thousands divide to it), the share is the ratio over
 *      today's held at one, today's high-school ratio is Education.FOUNDING_HIGH's own, and the look-up is the first knot's share before its
 *      January, a straight line by month between knots and one from the last knot's January on; a stage that is not basic reads one.
 *   2. TODAY'S CITY IS UNCHANGED, THE SERIES SAYING EVERY TEEN ATTENDS: a city founded today's way reads one at every basic stage in every
 *      month, those who would go are the whole age to the bit, and its coverage and pupils are the law before EDU3 to the bit
 *      (cover(places, age), min(places, age), min(places, teens x the ladder's minimum)); a 1900 city reads one too from each series' last
 *      knot.
 *   3. 1900'S TOWN HAS ITS HIGH SCHOOL, AND ONE IN TEN OF ITS TEENS TAKES THE DIPLOMA: the founding's high places are the same as the
 *      elementary and middle stages'; the village's high school teaches the year's share of its teens, one in ten in its first year, and gives
 *      them the diploma; a High School built to seat every teen teaches that share and no more, its other seats empty.
 *   4. THOSE TAUGHT AND THOSE NOT CONSERVE BY AGE, TO THE PERSON: every month and every basic stage, in both villages, the taught, the
 *      unseated and those the year does not send are the age's heads, none of them under nothing, and the two common stages split the
 *      children at Education.ELEMENTARY_SHARE.
 *   5. THE BUILD ADVICE SIZES A BASIC SCHOOL FOR WHO WOULD GO: BuildAdvice.schoolNeed() at NOW is Education.basicNeed(), the age times the
 *      year's attendance in the 1900 village and the whole age in today's. When the 1900 village outgrows its high school seats, the ladder
 *      and the advice name the stage and recommend the first High School.
 *   6. A LOAD KEEPS IT: a 1900 village saved and loaded reads the year's attendance (the binding is Game's, not the save's) and plays its
 *      next month to the bit as the unsaved one does.
 */
public class SchoolAttendanceCheck {

    static int fails = 0;
    static final PrintStream out = System.out;
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** The months each village is played: three years, past the first pupils and the first diplomas. */
    static final int MONTHS = 36;

    /** The months of the 1900 village's first year, in which the share is one in ten (10.2% of 1900's teens over today's 95.8%, rising to 14.3% by 1910). */
    static final int FIRST_YEAR = 12;

    /** One in ten, the lower end of the first year's share... */
    static final double ONE_IN_TEN_LOW = .10;

    /** ...and its upper end: under one in nine. */
    static final double ONE_IN_TEN_HIGH = 1 / 9.0;

    /** The last knot's January the high school's ratio is a gross one (fall 1969's, at January 1970); from fall 1970 the table prints a rate. */
    static final int GROSS_TO = 1970;

    /** How far a gross ratio worked from the table's rounded thousands may miss its printed tenth: a tenth of a point (1929-30's 4,741 of 9,341 is 50.76, printed 50.7). */
    static final double ROUNDING = .1;

    /** How far a conserved count may miss, in heads: a millionth of a person. */
    static final double TO_THE_PERSON = 1e-6;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-150s %s%s%n", label, ok ? "OK" : "FAIL", detail.isEmpty() ? "" : "  " + detail);
    }

    static void quietly(Runnable work) {
        PrintStream was = System.out;
        System.setOut(QUIET);
        try { work.run(); } finally { System.setOut(was); }
    }

    static final EducationType[] BASIC = { EducationType.ELEMENTARY, EducationType.MIDDLE, EducationType.HIGH };

    /** The law before EDU3, Education.cover() as it stands: a stage's seats over the heads it serves, held to one. */
    static double coverBefore(double have, double need) {
        if (need <= 0) return have > 0 ? 1 : 0;
        return Math.max(0, Math.min(1, have / need));
    }

    public static void main(String[] args) {
        out.println("SchoolAttendanceCheck - who goes to school by year (EDU3)");
        theSeries();
        Played y1900 = play("1900", true, false), today = play("today", false, false), seated = play("1900-seated", true, true);
        todayUnchanged(today);
        theHighSchool(y1900, seated);
        conserved(y1900, today, seated);
        theAdvice(y1900, today);
        theLoad(y1900);
        firstSchool(y1900.g);
        out.println(fails == 0 ? "\nAll SchoolAttendanceCheck checks passed." : "\n" + fails + " SchoolAttendanceCheck check(s) FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ------------------------------------------------ 1 ------------------------------------------------ */

    static void theSeries() {
        out.println("\n--- 1. the series are the tables': the year's ratio over today's, by month ---");
        check("today's high-school ratio is the figure the founding's high places are (fall 2021's 95.8%)",
                SchoolAttendance.HIGH_TODAY == Education.FOUNDING_HIGH && Education.FOUNDING_HIGH == .958);
        check("the first knots are 1900's: the common school's 71.9% and the high school's 10.2%, as the tables print them",
                SchoolAttendance.COMMON.get(0).year() == 1900 && SchoolAttendance.HIGH.get(0).year() == 1900
                        && SchoolAttendance.COMMON.get(0).percent() == 71.9 && SchoolAttendance.HIGH.get(0).percent() == 10.2);
        boolean divides = true;
        int gross = 0;
        StringBuilder worst = new StringBuilder();
        for (SchoolAttendance.Knot k : SchoolAttendance.HIGH) {
            if (k.year() > GROSS_TO) continue;   // a rate from fall 1970 on: the table's own figure, no division behind it
            gross++;
            // "630 thousand in grades 9-12 of 6,152 thousand aged 14-17", "1,032 of 7,220": the first two numbers of the note.
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("([0-9][0-9,]*) (?:thousand in grades 9-12 )?of ([0-9][0-9,]*)").matcher(k.note());
            if (!m.find()) { divides = false; worst.append(k.year()).append(" has no figures; "); continue; }
            double ratio = 100 * Double.parseDouble(m.group(1).replace(",", "")) / Double.parseDouble(m.group(2).replace(",", ""));
            if (Math.abs(ratio - k.percent()) > ROUNDING) { divides = false; worst.append(String.format("%d: %.2f against %.1f; ", k.year(), ratio, k.percent())); }
        }
        check("each gross high-school knot's ratio, to fall 1969, is its row's enrolment over its population in thousands, to the table's rounding",
                divides && gross == 8, gross + " gross knots; " + worst);
        check("the last knot of each is today's ratio, so the share there is one: fall 1990's 95.8% and 2019-20's 94.9%",
                SchoolAttendance.shareOf(last(SchoolAttendance.HIGH), SchoolAttendance.HIGH) == 1
                        && SchoolAttendance.shareOf(last(SchoolAttendance.COMMON), SchoolAttendance.COMMON) == 1);
        boolean under = true;
        for (List<SchoolAttendance.Knot> s : List.of(SchoolAttendance.HIGH, SchoolAttendance.COMMON)) {
            for (SchoolAttendance.Knot k : s) under &= SchoolAttendance.shareOf(k, s) > 0 && SchoolAttendance.shareOf(k, s) <= 1
                    && SchoolAttendance.shareOf(k, s) == Math.min(1, k.percent() / 100 / SchoolAttendance.todayOf(s));
        }
        check("every knot's share is its ratio over today's, above nothing and held at one", under);

        double first = SchoolAttendance.shareOf(SchoolAttendance.HIGH.get(0), SchoolAttendance.HIGH);
        double second = SchoolAttendance.shareOf(SchoolAttendance.HIGH.get(1), SchoolAttendance.HIGH);
        int jan1900 = ArrivalMix.januaryOf(1900), jan1910 = ArrivalMix.januaryOf(1910), mid = (jan1900 + jan1910) / 2;
        out.printf("   the high school's share: %.4f in January 1900, %.4f at month %d, %.4f in January 1910; the common school's %.4f in 1900%n",
                SchoolAttendance.at(EducationType.HIGH, jan1900), SchoolAttendance.at(EducationType.HIGH, mid), mid,
                SchoolAttendance.at(EducationType.HIGH, jan1910), SchoolAttendance.at(EducationType.ELEMENTARY, jan1900));
        check("January 1900 (month 1) reads the first knot's share, 10.2 over 95.8", SchoolAttendance.at(EducationType.HIGH, jan1900) == first && jan1900 == 1);
        check("...a month between two knots reads the straight line between their shares, by month",
                Math.abs(SchoolAttendance.at(EducationType.HIGH, mid) - (first + (second - first) * (mid - jan1900) / (double) (jan1910 - jan1900))) <= 1e-15);
        check("...a month before the first knot reads the first knot's", SchoolAttendance.at(EducationType.HIGH, 0) == first);
        int lastHigh = ArrivalMix.januaryOf(last(SchoolAttendance.HIGH).year()), lastCommon = ArrivalMix.januaryOf(last(SchoolAttendance.COMMON).year());
        check("...and from each series' last knot's January on, one, the model every other city is on",
                SchoolAttendance.at(EducationType.HIGH, lastHigh) == 1 && SchoolAttendance.at(EducationType.HIGH, lastHigh + 600) == 1
                        && SchoolAttendance.at(EducationType.ELEMENTARY, lastCommon) == 1 && SchoolAttendance.at(EducationType.MIDDLE, lastCommon + 600) == 1
                        && SchoolAttendance.at(EducationType.HIGH, lastHigh - 1) < 1 && SchoolAttendance.at(EducationType.ELEMENTARY, lastCommon - 1) < 1);
        check("the elementary and middle stages read one series, the common school's",
                SchoolAttendance.seriesOf(EducationType.ELEMENTARY) == SchoolAttendance.COMMON && SchoolAttendance.seriesOf(EducationType.MIDDLE) == SchoolAttendance.COMMON
                        && SchoolAttendance.at(EducationType.ELEMENTARY, mid) == SchoolAttendance.at(EducationType.MIDDLE, mid));
        boolean adultsOne = true;
        for (EducationType t : EducationType.values()) if (!t.isBasic()) adultsOne &= SchoolAttendance.at(t, jan1900) == 1 && SchoolAttendance.seriesOf(t) == null;
        check("a course that is not a basic stage reads one in every year", adultsOne);
    }

    static SchoolAttendance.Knot last(List<SchoolAttendance.Knot> s) { return s.get(s.size() - 1); }

    /* ------------------------------------------------ the villages ------------------------------------------------ */

    /** What a village's basic stages did, month by month. */
    static class Played {
        Game g;
        boolean the1900Way, seatsEveryTeen;
        int months, taughtMonths, firstYearMonths;
        double lowestShare = Double.POSITIVE_INFINITY, highestShare = 0, worstShareMiss = 0, diplomas, worstConserved = 0, worstSplit = 0;
        double highPlaces, worstPupilsOverSeats = 0;
        /** The first month's coverage of those who would go: elementary, middle, high and the least of them (Education.basicCoverage()). */
        double[] firstCoverage;
        boolean attendanceRead = true, lawBefore = true, noneUnder = true, attendanceOne = true;
        String firstMiss = "";
    }

    /**
     * A village of FoundingSchoolsCheck's, founded the 1900 way or today's, with the founding's schools; seatsEveryTeen builds High Schools
     * for every teen the town at founding size would have, staffed at once.
     */
    static Played play(String label, boolean the1900Way, boolean seatsEveryTeen) {
        Played p = new Played();
        p.the1900Way = the1900Way;
        p.seatsEveryTeen = seatsEveryTeen;
        Game g = FoundingSchoolsCheck.village("attendance-" + label, the1900Way, true);
        p.g = g;
        if (seatsEveryTeen) {
            BuildingsTemplate high = EducationCheck.t(g, "High School");
            double teens = Healthcare.FOUNDING_CITY * PopulationCohorts.equilibriumShare(AgeBand.TEEN);
            int schools = (int) Math.ceil(teens / Math.max(1, high.getCapacity()));
            quietly(() -> g.buildStack(high, schools, true));
        }
        for (int m = 0; m < MONTHS; m++) {
            quietly(() -> g.simulateMonths(1));
            read(p, g);
        }
        p.highPlaces = g.getBuildingManager().getBuiltEducationPlaces()[EducationType.HIGH.ordinal()];
        return p;
    }

    static void read(Played p, Game g) {
        Education ed = g.getEducation();
        int month = g.getMonth();
        p.months++;
        if (p.months == 1) p.firstCoverage = new double[] {ed.getCoverage(EducationType.ELEMENTARY), ed.getCoverage(EducationType.MIDDLE),
                ed.getCoverage(EducationType.HIGH), ed.basicCoverage()};
        boolean builtOnly = schoolsStanding(g) == 0;
        double[] places = g.getBuildingManager().getBuiltEducationPlaces();
        double basicBefore = 1;
        for (EducationType t : BASIC) {
            double age = ed.getAgeHeads(t), would = ed.getAttending(t), taught = ed.getEnrolled(t);
            double share = ed.attendance(t);
            double want = p.the1900Way ? SchoolAttendance.at(t, month) : 1;
            p.attendanceRead &= share == want && would == age * want;
            if (!p.the1900Way) p.attendanceOne &= share == 1 && would == age;
            double parts = taught + ed.getUnseated(t) + ed.getNotAttending(t);
            p.worstConserved = Math.max(p.worstConserved, Math.abs(parts - age));
            p.noneUnder &= taught >= 0 && ed.getUnseated(t) >= -TO_THE_PERSON && ed.getNotAttending(t) >= -TO_THE_PERSON && age >= 0;
            if (t != EducationType.HIGH) basicBefore = Math.min(basicBefore, coverBefore(places[t.ordinal()], age));
            if (!p.the1900Way && builtOnly) {
                // The law before EDU3 on the founding's places (no school the city built, so the staffed places are the built ones: FoundingSchoolsCheck 3).
                boolean ok = ed.getCoverage(t) == coverBefore(places[t.ordinal()], age)
                        && (t == EducationType.HIGH || taught == Math.min(places[t.ordinal()], age));
                if (!ok && p.firstMiss.isEmpty()) p.firstMiss = String.format("month %d %s: coverage %s, pupils %s", month, t, ed.getCoverage(t), taught);
                p.lawBefore &= ok;
            }
        }
        double children = ed.getAgeHeads(EducationType.ELEMENTARY) + ed.getAgeHeads(EducationType.MIDDLE);
        if (children > 0) p.worstSplit = Math.max(p.worstSplit, Math.abs(ed.getAgeHeads(EducationType.ELEMENTARY) / children - Education.ELEMENTARY_SHARE));
        double teens = ed.getAgeHeads(EducationType.HIGH);
        if (!p.the1900Way && builtOnly) {
            double basic = Math.min(basicBefore, coverBefore(places[EducationType.HIGH.ordinal()], teens));
            boolean ok = ed.getEnrolled(EducationType.HIGH) == Math.min(places[EducationType.HIGH.ordinal()], teens * basic) && ed.basicCoverage() == basic;
            if (!ok && p.firstMiss.isEmpty()) p.firstMiss = String.format("month %d high school: pupils %s against %s", month, ed.getEnrolled(EducationType.HIGH), Math.min(places[EducationType.HIGH.ordinal()], teens * basic));
            p.lawBefore &= ok;
        }
        p.diplomas += ed.getNewDiplomas();
        p.worstPupilsOverSeats = Math.max(p.worstPupilsOverSeats, ed.getEnrolled(EducationType.HIGH) / Math.max(1e-9, places[EducationType.HIGH.ordinal()]));
        if (teens > 0 && ed.getEnrolled(EducationType.HIGH) > 0) {
            p.taughtMonths++;
            double taughtShare = ed.getEnrolled(EducationType.HIGH) / teens;
            double expect = ed.attendance(EducationType.HIGH) * ed.basicCoverage();
            p.worstShareMiss = Math.max(p.worstShareMiss, Math.abs(taughtShare - expect));
            if (month <= FIRST_YEAR) {
                p.firstYearMonths++;
                p.lowestShare = Math.min(p.lowestShare, taughtShare);
                p.highestShare = Math.max(p.highestShare, taughtShare);
            }
        }
    }

    static int schoolsStanding(Game g) { return FoundingSchoolsCheck.schoolsStanding(g); }

    /* ------------------------------------------------ 2 ------------------------------------------------ */

    static void todayUnchanged(Played today) {
        out.println("\n--- 2. today's city is unchanged, the series saying every teen attends ---");
        check("fixture: today's village is founded today's way, with the founding's schools and none it built, and was played " + MONTHS + " months",
                !today.g.foundedUnfitted() && today.months == MONTHS && schoolsStanding(today.g) == 0
                        && today.g.getBuildingManager().getFoundingSchools() == FoundingSchools.TODAY);
        check("it reads one at every basic stage in every month, and those who would go are the whole age, to the bit", today.attendanceOne && today.attendanceRead);
        check("its coverage and its pupils are the law before EDU3, to the bit: the seats over the age, the seats or the age, and the teens at the ladder's minimum",
                today.lawBefore, today.firstMiss);
        check("...and it teaches: pupils at high school and diplomas", today.taughtMonths > 0 && today.diplomas > 0,
                String.format("%d months with pupils, %.2f diplomas", today.taughtMonths, today.diplomas));
    }

    /* ------------------------------------------------ 3 ------------------------------------------------ */

    static void theHighSchool(Played y1900, Played seated) {
        out.println("\n--- 3. 1900's town has its high school, and one in ten of its teens takes the diploma ---");
        BuildingManager bm = y1900.g.getBuildingManager();
        double townTeens = Healthcare.FOUNDING_CITY * PopulationCohorts.equilibriumShare(AgeBand.TEEN);
        out.printf("   the founding's high places %.0f; the first year's share of the teens taught %.4f to %.4f over %d months;"
                        + " %.3f diplomas in %d months; the seated village's %.0f seats held at most %.1f%% of them%n",
                bm.foundingPlaces(EducationType.HIGH), y1900.lowestShare, y1900.highestShare,
                y1900.firstYearMonths, y1900.diplomas, MONTHS, seated.highPlaces, 100 * seated.worstPupilsOverSeats);
        check("fixture: the village is founded the 1900 way with the founding's schools, and none it built",
                y1900.g.foundedUnfitted() && bm.getFoundingSchools() == FoundingSchools.Y1900 && schoolsStanding(y1900.g) == 0);
        boolean equalPlaces = true;
        for (EducationType t : BASIC) equalPlaces &= bm.foundingPlaces(t) == Education.FOUNDING_BASIC_SEATS_1900;
        check("all three basic stages start with the founding seat count", equalPlaces);
        check("the founding's seats cover everyone who would go in the first month at all three basic stages",
                java.util.Arrays.stream(y1900.firstCoverage).allMatch(coverage -> coverage == 1), java.util.Arrays.toString(y1900.firstCoverage));
        check("every month the village reads the year's attendance, and those who would go are the age times it", y1900.attendanceRead);
        check("its high school teaches the year's share of its teens at the ladder's coverage, every month it teaches",
                y1900.taughtMonths > 0 && y1900.worstShareMiss <= 1e-12, String.format("%d months, worst miss %.2e", y1900.taughtMonths, y1900.worstShareMiss));
        check("...one in ten of them in its first year",
                y1900.firstYearMonths > 0 && y1900.lowestShare >= ONE_IN_TEN_LOW && y1900.highestShare < ONE_IN_TEN_HIGH,
                String.format("%.4f to %.4f", y1900.lowestShare, y1900.highestShare));
        check("...and gives them the diploma", y1900.diplomas > 0, String.format("%.3f", y1900.diplomas));
        double staffed = seated.g.getBuildingManager().getStaffedEducationPlaces(seated.g.getPopulationManager().getJobFillRate())[EducationType.HIGH.ordinal()];
        check("fixture: the seated village built High Schools with a seat for every teen of a town, and staffed some past the founding's",
                schoolsStanding(seated.g) > 0 && seated.highPlaces >= townTeens && staffed > bm.foundingPlaces(EducationType.HIGH),
                String.format("%.1f staffed of %.0f", staffed, seated.highPlaces));
        check("a High School the 1900 village builds teaches the year's share and no more: every teen it can seat was the bug",
                seated.taughtMonths > 0 && seated.worstShareMiss <= 1e-12 && seated.highestShare < ONE_IN_TEN_HIGH,
                String.format("first year %.4f to %.4f", seated.lowestShare, seated.highestShare));
        check("...its other seats empty", seated.worstPupilsOverSeats < .5, String.format("at most %.3f of the seats", seated.worstPupilsOverSeats));
    }

    /* ------------------------------------------------ 4 ------------------------------------------------ */

    static void conserved(Played... villages) {
        out.println("\n--- 4. those taught and those not conserve by age, to the person ---");
        for (Played p : villages) {
            String city = p.the1900Way ? (p.seatsEveryTeen ? "1900, seated: " : "1900: ") : "today: ";
            check(city + "every month and stage, the taught, the unseated and those the year does not send are the age's heads",
                    p.months == MONTHS && p.worstConserved <= TO_THE_PERSON, String.format("worst %.2e heads in %d months", p.worstConserved, p.months));
            check(city + "...none of them under nothing", p.noneUnder);
            check(city + "...and the two common stages split the children at ELEMENTARY_SHARE", p.worstSplit <= 1e-12, String.format("%.2e", p.worstSplit));
        }
    }

    /* ------------------------------------------------ 5 ------------------------------------------------ */

    static void theAdvice(Played y1900, Played today) {
        out.println("\n--- 5. the build advice sizes a basic school for who would go ---");
        for (Played p : new Played[] { y1900, today }) {
            String city = p.the1900Way ? "1900: " : "today: ";
            Game g = p.g;
            boolean same = true;
            StringBuilder figures = new StringBuilder();
            for (EducationType t : BASIC) {
                double advice = BuildAdvice.schoolNeed(g, t, BuildAdvice.NOW), need = g.getEducation().basicNeed(t, g.getCohorts());
                double age = Education.ageOfStage(t, g.getCohorts().get(AgeBand.CHILD), g.getCohorts().get(AgeBand.TEEN));
                double share = p.the1900Way ? SchoolAttendance.at(t, g.getMonth()) : 1;
                same &= advice == need && need == age * share;
                figures.append(String.format("%s %.2f of %.2f; ", t, need, age));
            }
            check(city + "NOW's need of each basic stage is the age times the year's attendance" + (p.the1900Way ? "" : ", the whole age"), same, figures.toString());
        }
    }

    /** Change only the teen cohort after the played and saved checks, to exercise both sides of the first high school need. */
    static void firstSchool(Game g) {
        out.println("\n--- 7. the first school is named when its founding seats run short ---");
        EducationType high = EducationType.HIGH;
        BuildAdvice.Measure measure = BuildAdvice.Measure.school(high);
        Education ed = g.getEducation();
        PopulationCohorts cohorts = g.getCohorts();
        double[] heads = cohorts.toSaveArray();
        double seats = Education.FOUNDING_BASIC_SEATS_1900;
        double share = ed.attendance(high);
        heads[AgeBand.TEEN.ordinal()] = (seats - 1) / share;
        cohorts.restore(PopulationCohorts.saveBands(), heads);
        double[] below = BuildAdvice.supplyDemand(g, measure, Map.of());
        check("one pupil short of filling the founding seats, build advice has no high school shortage",
                schoolsStanding(g) == 0 && below[0] == seats && FoundingSchoolsCheck.near(below[1], seats - 1) && !BuildAdvice.lacksNow(g, measure));

        double coverage = (CityNeeds.SCHOOLS_YELLOW + CityNeeds.SCHOOLS_RED) / 2;
        heads[AgeBand.TEEN.ordinal()] = seats / coverage / share;
        cohorts.restore(PopulationCohorts.saveBands(), heads);
        BuildingManager bm = g.getBuildingManager();
        ed.advanceMonth(bm.getStaffedEducationPlaces(g.getPopulationManager().getJobFillRate()), cohorts,
                g.getPopulationManager(), g.getLabourMarket(), 0, 0);
        CityNeeds.Need need = BuildAdvice.needFor(CityNeeds.measure(g, CityNeeds.PLAIN), measure);
        check("above the founding seats, the education ladder and needs row name the high school",
                FoundingSchoolsCheck.near(ed.basicCoverage(), coverage) && ed.basicBottleneck() == high && need != null
                        && need.reading().contains(high.getLabel().toLowerCase(Locale.ROOT)));
        BuildAdvice.Suggestion advice = BuildAdvice.suggestFor(g, need, measure, g.getCash(), g.getLandManager().getAvailableSqFt(), 0);
        check("the advice names a High School as the first building for the stage",
                BuildAdvice.lacksNow(g, measure) && advice != null && advice.template().getTeaches() == high);
    }

    /* ------------------------------------------------ 6 ------------------------------------------------ */

    static void theLoad(Played y1900) {
        out.println("\n--- 6. a load keeps it ---");
        Game g = y1900.g;
        Game[] loaded = new Game[1];
        boolean[] kept = { false };
        quietly(() -> {
            kept[0] = g.saveGame(10, "attendance").ok;
            if (kept[0]) {
                loaded[0] = new Game(g.getGameFiles());
                loaded[0].loadGameSave(10);
            }
        });
        Game l = loaded[0];
        check("fixture: the 1900 village saved in its scratch folder and loaded into a fresh Game", kept[0] && l != null && l.getLoadFailure() == null
                && l.getMonth() == g.getMonth() && l.foundedUnfitted());
        if (l == null || l.getLoadFailure() != null) return;
        check("loaded, it reads the year's attendance, as Game binds it and not the save",
                l.getEducation().attendance(EducationType.HIGH) == SchoolAttendance.at(EducationType.HIGH, l.getMonth())
                        && l.getEducation().attendance(EducationType.HIGH) < 1 && Double.isNaN(l.getEducation().getAgeHeads(EducationType.HIGH)));
        quietly(() -> { g.simulateMonths(1); l.simulateMonths(1); });
        boolean same = true;
        for (EducationType t : BASIC) {
            same &= l.getEducation().getEnrolled(t) == g.getEducation().getEnrolled(t) && l.getEducation().getAttending(t) == g.getEducation().getAttending(t)
                    && l.getEducation().getCoverage(t) == g.getEducation().getCoverage(t);
        }
        check("...and its next month is the unsaved village's: the pupils, those who would go and the coverage, to the bit",
                same && l.getEducation().getNewDiplomas() == g.getEducation().getNewDiplomas(),
                String.format("high school %.6f against %.6f", l.getEducation().getEnrolled(EducationType.HIGH), g.getEducation().getEnrolled(EducationType.HIGH)));
    }
}
