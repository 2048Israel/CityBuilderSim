package ham.citybuildersim;

import java.nio.file.*;

/** Run alone against unedited main 62a04e49's 0.9.249 classes to produce the CRL2 refusal pair. */
public final class ReserveFormat67Fixture {
    public static void main(String[] args) throws Exception {
        System.out.println("Producer JVM PID " + ProcessHandle.current().pid());
        if (GameVersion.class.getField("SAVE_FORMAT").getInt(null) != 67
                || GameVersion.class.getField("OLDEST_LOADABLE_FORMAT").getInt(null) != 67
                || !GameVersion.class.getField("VERSION").get(null).equals("0.9.249")
                || ForeignAccounts.Mix.CHOSEN.ordinal() != 3)
            throw new AssertionError("Use unmodified main 62a04e49, 0.9.249 format/floor 67, CHOSEN ordinal 3");
        Path modelClasses = Path.of(args[1]).toRealPath();
        for (Class<?> type : new Class<?>[] {Game.class, GameVersion.class, DataSave.class, HistorySave.class,
                GameFiles.class, LongPlaytest.class, ForeignAccounts.class}) {
            Path origin = Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toRealPath();
            System.out.println(type.getSimpleName() + " origin " + origin);
            if (!origin.equals(modelClasses)) throw new AssertionError("Unexpected model class origin: " + type);
        }
        System.out.println("JDK " + System.getProperty("java.runtime.version"));
        Game g = LongPlaytest.probeCity(GameFiles.scratch("crl2-native-format67"), null);
        g.simulateMonths(12);
        ForeignAccounts fx = g.getForeignAccounts();
        // Synthetic player choices make the saved ordinal material without copying a reserve-data table.
        fx.setChosenShares(new double[] {.4, .3, .1, .1, .05, .025, .015, .01, 0});
        fx.setReserveMix(ForeignAccounts.Mix.CHOSEN);
        double spend = Math.min(1_000, g.getCash() / 10);
        if (!(spend > 0) || !(g.buyForeignCurrency(spend) > 0) || fx.toSaveArray()[121] != 3)
            throw new AssertionError("The native old CHOSEN policy and purchase were not caused");
        if (!g.prepareSaveForChecks(10, "CRL2 native format-67 fixture").write().whole())
            throw new AssertionError("Native save/history did not finish");
        Path out = Path.of(args[0]);
        Files.createDirectories(out);
        Files.copy(g.getGameFiles().saveFile(10), out.resolve("save.json"), StandardCopyOption.REPLACE_EXISTING);
        Files.copy(g.getGameFiles().historyFile(10), out.resolve("history.json"), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Native format67 " + GameVersion.VERSION + ", month " + g.getMonth()
                + ", CHOSEN ordinal " + fx.getReserveMix().ordinal() + ", scratch " + g.getGameFiles().getDirectory());
    }
}
