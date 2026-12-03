package ham.citybuildersim;

import java.util.List;

/**
 * Who goes to school by year: the share of a basic stage's age who would take a seat there, in a city founded the 1900 way.
 *
 * WHY A SHARE BY YEAR (EDU3, 2026-12-02; docs/queue/EDU2-notes.md, Calls: "a stage that teaches a share of its age lets 1900 have its high
 * school, so that one in ten gets the diploma"). Education.advanceMonth() filled a basic stage's seats with whoever was the age and gave the
 * high school's the diploma, which is today's model: every teen goes where there is a seat. So EDU2 could not give 1900's town the high school
 * it had: the 7.8 seats a first build gave it taught .63, .29, .13 and .08 of a village's teens at months 12, 30, 60 and 120, where one in ten
 * of the country's went (10.2%), and the diplomas displaced R1g's apprentices. Here the age's heads who would go are the age times the year's
 * share, and the seats and the ladder's minimum are struck on them: a seat-rich 1900 village teaches a tenth of its teens, and a town with as
 * many seats as the share fills them. As ArrivalMix.tradeShareAt() has the apprentices by year, and read the same way: a city founded the
 * default way (Game.foundedUnfitted() false) never reads this class, and its share is 1, to the bit the arithmetic it always ran.
 *
 * THE SHARE IS THE YEAR'S RATIO OVER TODAY'S, held at one. The model's today is every child and teen at school who has a seat (the seats say
 * how many: Education.FOUNDING_HIGH is the 95.8% of 2021's teens at high school, today's town's seats for them; FOUNDING_ELEMENTARY and
 * FOUNDING_MIDDLE seat every child). So a year's share is its ratio against today's own, and the 1900 founding seats each stage at its year's
 * share of today's seats (Education's FOUNDING_..._1900): a 1900 town's high places for its 10.2% are filled at today's 95.8% coverage and
 * its common school's for its .758 of the children at today's one, as today's town's are. From the last knot's January on the share is one,
 * the model every other city is on: the year each ratio first stood at today's.
 *
 * TWO SERIES. The high school: grades 9-12 enrolled against the population aged 14 to 17, every school, public and private. The common
 * school's two stages (elementary and middle, one series, as EDU2's dials have them: the common school's upper grades taught the middle ones
 * until the junior high came in 1909): the public schools' enrolment against the population aged 5 to 17, the series EDU2's 71.9% is from.
 * It counts the public schools alone, so the parochial schools' growth after 1940 reads as a dip (84.4 in 1939-40, 82.2 in 1959-60), and
 * its today, 94.9%, stands for the model's every child: the ratio to it is the share at school, private schools with the public.
 *
 * Sources (public domain, a work of the United States government, 17 U.S.C. 105; commercial use allowed):
 *   [D22-201.20]  NCES, Digest of Education Statistics 2022, table 201.20, "Enrollment in grades 9 through 12 in public and private schools
 *                 compared with population 14 to 17 years of age: Selected years, 1889-90 through fall 2021",
 *                 https://nces.ed.gov/programs/digest/d22/tables/dt22_201.20.asp (a gross enrolment ratio through fall 1969, a rate after)
 *   [D22-201.10]  NCES, Digest of Education Statistics 2022, table 201.10, "Historical summary of public elementary and secondary school
 *                 statistics: Selected school years, 1869-70 through 2019-20", row "Enrollment as a percent of 5- to 17-year-olds",
 *                 https://nces.ed.gov/programs/digest/d22/tables/dt22_201.10.asp
 */
public final class SchoolAttendance {

    private SchoolAttendance() { }

    /**
     * One school year's ratio, at January of its year (the 1899-1900 school year at January 1900; a fall's at the January after it), as the
     * table prints it, a percentage. The high school's to fall 1969 is a gross ratio, the grades' enrolment over the age, and its note gives
     * the two in thousands; from fall 1970 the table prints a rate, the share of the age enrolled.
     */
    public record Knot(int year, double percent, String note) { }

    /* ===== THE HIGH SCHOOL: grades 9-12 over the population aged 14 to 17 [D22-201.20] ===== */

    /** Today's high-school ratio, which the model's every teen stands for: fall 2021's 95.8%, the figure Education.FOUNDING_HIGH is (the same table and year). */
    public static final double HIGH_TODAY = Education.FOUNDING_HIGH;

    /** The high school's knots, in year order; the last is the first year the ratio stood at today's, and from its January on the share is one. */
    public static final List<Knot> HIGH = List.of(
            new Knot(1900, 10.2, "1899-1900: 630 thousand in grades 9-12 of 6,152 thousand aged 14-17"),
            new Knot(1910, 14.3, "1909-10: 1,032 of 7,220"),
            new Knot(1920, 31.2, "1919-20: 2,414 of 7,736"),
            new Knot(1930, 50.7, "1929-30: 4,741 of 9,341"),
            new Knot(1940, 72.6, "1939-40: 7,059 of 9,720"),
            new Knot(1950, 76.1, "1949-50: 6,397 of 8,405"),
            new Knot(1960, 83.4, "fall 1959: 9,306 of 11,155"),
            new Knot(1970, 92.2, "fall 1969: 14,337 of 15,549, the last gross ratio"),
            new Knot(1981, 93.4, "fall 1980: the rate, the share of the 14-17s enrolled (the table's from fall 1970 on, no longer the grades over the age)"),
            new Knot(1991, 95.8, "fall 1990: the rate's first year at fall 2021's 95.8"));

    /* ===== THE COMMON SCHOOL: the public schools over the population aged 5 to 17 [D22-201.10] ===== */

    /** Today's common-school ratio, which the model's every child stands for: 2019-20's 94.9%, the table's latest. */
    public static final double COMMON_TODAY = .949;

    /** The common school's knots, elementary and middle alike, in year order; the last is today's, from whose January the share is one. */
    public static final List<Knot> COMMON = List.of(
            new Knot(1900, 71.9, "1899-1900: the 71.9% Education.FOUNDING_ELEMENTARY_1900 is read from"),
            new Knot(1910, 74.2, "1909-10"),
            new Knot(1920, 78.3, "1919-20"),
            new Knot(1930, 81.7, "1929-30"),
            new Knot(1940, 84.4, "1939-40"),
            new Knot(1950, 83.1, "1949-50"),
            new Knot(1960, 82.2, "1959-60"),
            new Knot(1970, 87.0, "1969-70"),
            new Knot(1980, 86.7, "1979-80"),
            new Knot(1990, 90.2, "1989-90"),
            new Knot(2000, 88.7, "1999-2000"),
            new Knot(2010, 91.6, "2009-10"),
            new Knot(2020, 94.9, "2019-20, today's"));

    static {
        for (List<Knot> knots : List.of(HIGH, COMMON)) {
            if (knots.isEmpty()) throw new IllegalStateException("a series has no knot");
            for (int i = 1; i < knots.size(); i++) {
                if (knots.get(i).year() <= knots.get(i - 1).year()) {
                    throw new IllegalStateException("knot year " + knots.get(i).year() + " does not follow " + knots.get(i - 1).year());
                }
            }
        }
    }

    /* ===== THE LOOK-UP ===== */

    /** The series a basic stage reads, or null for any other: the common school's for elementary and middle, the high school's for high. */
    public static List<Knot> seriesOf(EducationType type) {
        if (type == null) return null;
        return switch (type) {
            case ELEMENTARY, MIDDLE -> COMMON;
            case HIGH -> HIGH;
            default -> null;
        };
    }

    /** Today's ratio a series is read against. */
    public static double todayOf(List<Knot> series) {
        return series == HIGH ? HIGH_TODAY : COMMON_TODAY;
    }

    /** One knot's share: its ratio over today's, held at one. */
    public static double shareOf(Knot knot, List<Knot> series) {
        return Math.min(1, knot.percent() / 100 / todayOf(series));
    }

    /**
     * The share of a basic stage's age who would go, in a game month (month 1 is January 1900, ArrivalMix.januaryOf()), in a city founded the
     * 1900 way: the first knot's before its January; between two knots the shares interpolated linearly by month from one January to the next;
     * one from the last knot's January on. One for a stage that is not basic. No state, and the same month always gives the same share.
     */
    public static double at(EducationType type, int month) {
        List<Knot> series = seriesOf(type);
        if (series == null) return 1;
        Knot first = series.get(0), last = series.get(series.size() - 1);
        if (month < ArrivalMix.januaryOf(first.year())) return shareOf(first, series);
        if (month >= ArrivalMix.januaryOf(last.year())) return 1;
        for (int i = 1; i < series.size(); i++) {
            Knot to = series.get(i);
            int end = ArrivalMix.januaryOf(to.year());
            if (month >= end) continue;
            Knot from = series.get(i - 1);
            int start = ArrivalMix.januaryOf(from.year());
            double a = shareOf(from, series), b = shareOf(to, series);
            return a + (b - a) * ((month - start) / (double) (end - start));
        }
        return 1;   // unreachable: the month is under the last knot's January, so some knot ends after it
    }
}
