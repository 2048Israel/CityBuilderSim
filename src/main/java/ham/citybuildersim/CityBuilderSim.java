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
     * The start-up's gate, main's first act (SVS1 REV #15, #20): the save folder's claim, then the log. A second copy of the game
     * on a folder in use touches nothing there, so the running game's log is neither rotated nor written, and its window only
     * says the game is already running; the window takes this result (SaveFolderClaim.atLaunch) rather than claiming again.
     * SaveSafetyCheck 2a and REV 5 run it in a child JVM of their own, on a scratch folder: the gate alone, never the rest of main,
     * which marks a player's game.
     */
    static SaveFolderClaim.Outcome gate() {

        /*
         * The save folder's claim first (SVS1 REV #20), before the log or
         * anything else opens a file of the folder.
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
        return claim;
    }

    public static void main(String[] args) {

        gate();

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
