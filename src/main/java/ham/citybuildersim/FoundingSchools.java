package ham.citybuildersim;

/**
 * The schools and the faculty a city is founded with (EDU2): which set of them, by the way it was founded.
 *
 * WHY (Jerus, 2026-11-22: "city with nothing starts with some space, aka say 50 seats at each step, including college or something ... perhaps
 * give the starting base a few high level posts as well? like only a few?"). A founded city held a doctor, a nursery, an almshouse, a churchyard
 * and a constabulary (Healthcare.foundingCapacity(), SafetyType.foundingCapacity()) and no place at any school. Measured on today's founding at
 * two seeds, the first elementary, middle and high school came after 144 to 163 months, the first college after 17 and 37 years and the first
 * university after 90 and more than 100 (docs/queue/EDU2-notes.md). Nobody who came of age there before them had finished a school, and with
 * no University there was no staff to research and no room for a research post.
 *
 * It is an endowment as those are: what was already there. Nobody is on the payroll for it and it takes no worker, no plot and no upkeep, so it
 * is not discounted by the fill; it never closes; and the city holds one for each founding endowment (BuildingManager.getFoundingEndowments(),
 * FW9). Its pupils and students are billed as any are (Education.charge()), as the founding doctor's patients pay his fees. Its size is the use a
 * town of Healthcare.FOUNDING_CITY people makes of each level, in its year: the dials are Education's (THE FOUNDING SCHOOLS).
 *
 * The faculty are university-band staff who research in the time they keep for it (Research.FACULTY_SHARE) and make room for posts a grant buys
 * (Research.POSTS_PER_STAFF); the posts themselves are jobs, filled and paid as any post is (Game, THE CITY'S RESEARCH IN THE MONTH).
 *
 * Saved by name (DataSave.foundingSchools); a save without it holds NONE and reads as it did.
 */
public enum FoundingSchools {

    /** No founding school: a city saved before EDU2, and a BuildingManager no founding built. */
    NONE,

    /** A town of 1900's: the common school's two halves, and no high school or college; a station's scientists. */
    Y1900,

    /** A town of today's: every child taught, and the students such a town has at a college and a university; one of a faculty for each field. */
    TODAY;

    /** The set a city founded this way starts with. */
    public static FoundingSchools of(Founding founding) {
        return founding == null ? NONE : founding.isUnfitted() ? Y1900 : TODAY;
    }

    /** The set a save names; NONE for a save without one, or a name no build wrote. */
    public static FoundingSchools read(String saved) {
        for (FoundingSchools s : values()) if (s.name().equals(saved)) return s;
        return NONE;
    }

    /** The places of every set by level, worked out once: the build advice asks for them at every size and count it tries. */
    private static final class Held {
        static final double[][] PLACES = new double[FoundingSchools.values().length][EducationType.values().length];
        static {
            for (FoundingSchools s : FoundingSchools.values()) {
                for (EducationType t : EducationType.values()) PLACES[s.ordinal()][t.ordinal()] = Education.foundingPlaces(s, t);
            }
        }
    }

    /** One endowment's places at a level. */
    public double places(EducationType type) {
        return type == null ? 0 : Held.PLACES[ordinal()][type.ordinal()];
    }

    /** One endowment's university-band staff of a kind. */
    public double staff(JobType type) {
        return Education.foundingStaff(this, type);
    }
}
