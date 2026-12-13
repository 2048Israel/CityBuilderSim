package ham.citybuildersim;

import java.util.List;

/**
 * The launch note: what a player is told each time the game starts, while it is a free demo (LN1), and
 * where Send feedback posts what they write. No JavaFX; ui.LaunchNoteScreen draws the note and
 * ui.FeedbackScreen the box, and neither writes a word of its own.
 *
 * WHY THIS EXISTS. Jerus, 2026-12-10, from the desk chat: "now i need a note that pops up when you
 * luanch the demo, or well the game, later ill remove it, basically saying that the demo is a full game
 * for free up until march, additionally that during December to march saves may stop working in newer
 * demo versions and bugs could be apparent, and that feedback would be greatly appreciated, and that
 * there is no demo"; then "Aorry no tutorial and that saves will transfer you f they buy the game
 * later"; then, of feedback, "comments inside get sent to me directly" and "Build it". Players had
 * the game on itch.io and the Steam demo with nothing saying either, and no way to reach him from it.
 * LN2, Jerus, 2026-12-11: the paid release (Early Access) is late January 2027, "and then cap the
 * demo" at 1950 (CAP1 caps it); "LN1 still hasnt been uploaded to steam so we can still switch that",
 * so no build carries March.
 *
 * WHO SEES IT. Only the window JavaFX itself makes when a player starts the game
 * (CityBuilderSim.main's Application.launch). Every harness, bench and PagePictures makes its window
 * with its own city (new UserInterface(game)), and the note never shows there, so none of them waits
 * on it; it is not a modal either, only the first screen, so nothing waits on it at all.
 */
public final class LaunchNote {

    private LaunchNote() { }

    /** Whether a player's window opens on the launch note before the main menu; false removes it, and Send feedback stays. */
    public static final boolean SHOWN = true;

    /** Where Send feedback posts what the player wrote (Jerus's site, beyond-compounding.com; a 404 or 405 until it is live is "could not send"). */
    public static final String FEEDBACK_ADDRESS = "https://beyond-compounding.com/api/feedback";

    /** How long Send waits to reach the address, and then for its answer, before it says it could not send (ms). */
    public static final int FEEDBACK_TIMEOUT_MS = 10_000;

    /** The most a player's feedback may run to, in characters. */
    public static final int FEEDBACK_TEXT_MAX = 4_000;

    /** The most the optional contact may run to, in characters. */
    public static final int FEEDBACK_CONTACT_MAX = 200;

    /** The note's heading. */
    public static String title() {
        return "Thanks for playing " + GameVersion.NAME;
    }

    /**
     * The note's paragraphs, in order: the whole game free until the paid release in late January 2027,
     * after it the free demo stopping at 1950, and the saves carrying over; until then, old saves that may
     * not load and bugs; the tutorial on the start screen and in the menu (TOUR2; offered at a founding in TOUR1, "no tutorial yet" before); feedback, and where it goes.
     */
    public static List<String> paragraphs() {
        return List.of(
                "This demo is the whole game, free until the paid release in late January 2027. After that, the free demo stops at 1950, and your saves carry over to the full game if you buy it.",
                "Until then, a new version may not load your old saves, and you may run into bugs.",
                "The start screen has a short tutorial, and " + FirstHour.MENU + " in the menu opens it again in any city.",
                "Your feedback is greatly appreciated. Use Send feedback in the menu: it comes straight to me.");
    }

    /** Whether a window opens on the note: the switch on, and the window the player's own launch made. */
    public static boolean shows(boolean on, boolean launched) {
        return on && launched;
    }

    /** What the feedback box says goes with the words, under its heading. */
    public static String whatGoes() {
        return "Sends only what you type, the game version and your Windows version.";
    }

    /** The contact field's words. */
    public static String contactPrompt() {
        return "Contact (optional, if you want a reply)";
    }
}
