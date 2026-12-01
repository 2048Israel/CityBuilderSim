package ham.citybuildersim;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a field of Game that is the game's and not the city's: a new city founded in a game that has played another, and a save loaded into one,
 * find it as it stands. Every other field is put back as a new Game has it (Game.forgetTheCity()).
 *
 * WHY (NGR1, 2026-11-30). A founding put back the fields somebody had remembered to add to a list, and about 100 stood: the bank's customers, its
 * opening equity and its retained profits among them, so the new city's bank sold no founding shares and the treasury bought none. A field is the
 * city's unless it says here why it is not, so one added tomorrow needs no line anywhere. A final field outlives every city, so it must carry this;
 * Game will not load with one that does not.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface OutlivesTheCity {
    /** Why the next city finds it. */
    String value();
}
