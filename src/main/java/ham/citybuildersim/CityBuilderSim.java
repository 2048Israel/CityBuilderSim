/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package ham.citybuildersim;

import ham.citybuildersim.ui.UserInterface;

import javafx.application.Application;

/**
 * The way in.
 *
 * Deliberately does NOT extend Application, and that is load-bearing rather than
 * a style choice: the JVM launcher checks whether the main class is an
 * Application subclass and, if it is, refuses to start unless javafx.graphics is
 * on the MODULE path - the "JavaFX runtime components are missing" error. A
 * launcher class that merely calls launch() sidesteps that check, which is the
 * only reason the packaged jar runs at all. See claude/packaging-and-distribution.md.
 *
 * @author Jerus
 */
public class CityBuilderSim {

    /**
     * The start-up-only switch (SVS1 REV #15): -Dcbs.startupOnly=true makes main stop right after its gate (the claim and the
     * log), before JavaFX starts, printing what it decided on a line that begins STARTUP_LINE. SaveSafetyCheck 2a and REV5 run
     * the game's own start-up so; off in play, where nothing sets it.
     */
    public static final String STARTUP_ONLY = "cbs.startupOnly";

    /** How the start-up-only switch's line begins, followed by the claim's outcome (SVS1 REV #15). */
    public static final String STARTUP_LINE = "START-UP ";

    public static void main(String[] args) {

        /*
         * The save folder's claim first (SVS1 REV #20), before the log or
         * anything else opens a file of the folder: a second copy of the
         * game on a folder in use touches nothing there, so the running
         * game's log is neither rotated nor written, and its window only
         * says the game is already running. The window takes this result
         * (SaveFolderClaim.atLaunch) rather than claiming again.
         */
        SaveFolderClaim.Outcome claim = SaveFolderClaim.claimAtLaunch(GameFiles.defaultDirectory());

        /*
         * Logging next, before anything else can fail.
         *
         * Everything the game prints goes to System.out, and in a packaged
         * build there is no console attached - so without this, every
         * diagnostic the game produces about its own failure is written to
         * nowhere. Starting it here means even a crash during startup lands in
         * the file.
         */
        if (claim != SaveFolderClaim.Outcome.IN_USE) GameLog.start(new GameFiles());
        if (claim == SaveFolderClaim.Outcome.UNAVAILABLE)
            System.out.println("The save folder could not be claimed; the game runs without the claim (SaveFolderClaim).");

        // (SVS1 REV #15) The start-up-only switch: what the gate decided, and no further.
        if (Boolean.getBoolean(STARTUP_ONLY)) {
            System.out.println(STARTUP_LINE + claim + (GameLog.isRunning()
                    ? ": the log is open and the game would start"
                    : ": the window would say the game is already running, and nothing of the folder was opened"));
            System.exit(0);
        }

        installCrashHandler();

        // A player's game, the one JVM whose Send feedback may leave the machine: no harness, bench or probe runs this main (LN1).
        Feedback.playersGame();
        // ...and the one whose windows make sound (SND1): every other window is silent and needs no audio device.
        ham.citybuildersim.ui.Sound.playersGame();
        // ...and the one that reads whether its jar is the demo build's (CAP1): its clock stops at January 1950. No harness runs this main.
        DemoCap.playersGame();

        Application.launch(UserInterface.class, args);
    }

    /**
     * Catches what nothing else did.
     *
     * JavaFX swallows exceptions thrown inside a button handler: the FX thread's
     * default handler prints them to a stderr that, in a packaged build, goes
     * nowhere. The window stays open and stops responding, and the player has no
     * way to know why or to tell anyone. At minimum it should end up in the log.
     */
    private static void installCrashHandler() {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                GameLog.failure("Uncaught exception on thread \"" + thread.getName() + "\"", error));
    }
}
