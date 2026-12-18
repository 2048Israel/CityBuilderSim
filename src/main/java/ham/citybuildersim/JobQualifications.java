package ham.citybuildersim;

/**
 * The share of modern diploma posts a historical crew requires when no equipment sets its qualifications.
 *
 * WHY (SCH1): work that gained a schooling requirement without a change of equipment should follow
 * the spread of high school. The undated recipe supplies the whole crew at every date.
 */
final class JobQualifications {

    /** The first year of the adult high school attainment series. */
    private static final int FIRST_YEAR = 1910;

    /** The last observation sets the catalogue's diploma share. */
    private static final int MODERN_YEAR = 2019;

    /** US adults 25+ with at least a high school education, in percent (NCES Digest 2019, table 104.10). */
    private static final double[] ATTAINMENT = {
        13.5, 16.4, 19.1, 24.5, 34.3, 41.1, 55.2, 68.6, 77.6, 84.1, 87.1, 90.1
    };

    private JobQualifications() {}

    /** Each January observation joined linearly by month, relative to 2019. */
    static double share(int month) {
        int year = CityCalendar.yearOf(month);
        if (year >= MODERN_YEAR) return 1;
        double modern = ATTAINMENT[ATTAINMENT.length - 1];
        if (year < FIRST_YEAR) return ATTAINMENT[0] / modern;
        int knot = (year - FIRST_YEAR) / 10;
        int start = FIRST_YEAR + knot * 10;
        int next = Math.min(start + 10, MODERN_YEAR);
        int months = (year - start) * 12 + CityCalendar.monthOfYear(month) - 1;
        double fraction = months / (12.0 * (next - start));
        return (ATTAINMENT[knot] + fraction * (ATTAINMENT[knot + 1] - ATTAINMENT[knot])) / modern;
    }

    /** The posts to move from diploma to no diploma after rounding the dated diploma count. */
    static int transferred(int diplomas, double share) {
        return share == 1 ? 0 : diplomas - (int) Math.round(diplomas * share);
    }

    /** Other qualifications keep their recipe's counts. */
    static int posts(JobType type, int jobs, int transfer) {
        if (transfer == 0) return jobs;
        if (type == JobType.DIPLOMA) return jobs - transfer;
        if (type == JobType.NO_DIPLOMA) return jobs + transfer;
        return jobs;
    }
}
