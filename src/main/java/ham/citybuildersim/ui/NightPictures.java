package ham.citybuildersim.ui;

import ham.citybuildersim.Game;
import ham.citybuildersim.GameFiles;
import ham.citybuildersim.SaveHeader;
import ham.citybuildersim.World;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardWatchEventKinds;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageOutputStream;

/**
 * A picture beside the save. The slot owns one file, the save itself owns no picture bytes.
 *
 * WHY (GLB1-A): the slot can change while the lights are being painted, or a save can be copied
 * without its picture. Publish the identity and PNG together, and never show a mismatched pair.
 * Only the screen thread sees the city. All raster, encoding, matching and file work runs apart
 * from both the month and the save writer.
 */
final class NightPictures {
    private static final int MAGIC = 0x434c4e31;
    private static final ExecutorService PHOTOS = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().daemon().name("Night pictures").factory());

    private record Photo(GameFiles files, int slot, World.Key key, String name, int month,
                         long from, long until, Long stamp, NightMap map) {
        // The save writer stamps the JSON between the request and its return. Even a failed save
        // of this same city in this same month must never put new lights on the previous save.
        private SavedPlaces.City landed() {
            SaveHeader header = files.readHeader(slot);
            if (header == null || !header.isReadableHere() || header.getMonth() != month
                    || header.getSavedAt() < from || header.getSavedAt() > until
                    || !name.equals(header.getCityName()) || !Long.valueOf(key.seed()).equals(header.getWorldSeed())) return null;
            var entries = SavedPlaces.read(files, List.of(new SavedPlaces.Slot(slot, header)));
            if (entries.isEmpty()) return null;
            var place = entries.getFirst();
            if (stamp != null && !stamp.equals(place.latest().stamp())) return null;
            return place.latitude() == key.lat() && place.longitude() == key.lon() ? place : null;
        }

        // Clock saves are still in flight. Subscribe before checking so a rename cannot be missed.
        // The clock also resets its count inside the autosave floor. No new file means no drawing.
        void afterAutosave() {
            Path json = files.saveFile(slot);
            try (var changes = json.getFileSystem().newWatchService()) {
                json.getParent().register(changes, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY);
                long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
                while (landed() == null) {
                    var change = changes.poll(end - System.nanoTime(), TimeUnit.NANOSECONDS);
                    if (change == null) return;
                    change.pollEvents();
                    if (!change.reset()) return;
                }
                PHOTOS.execute(this::write);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (IOException | RuntimeException e) {
                // Some file systems have no notifications. Try the file once.
                PHOTOS.execute(this::write);
            }
        }

        void write() {
            Path target = path(files, slot);
            Path part = target.resolveSibling(target.getFileName() + ".tmp");
            try {
                var place = landed();
                if (place == null) return;
                var picture = map.paint();
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                try (DataOutputStream out = new DataOutputStream(bytes)) {
                    out.writeInt(MAGIC);
                    out.writeUTF(identity(place));
                    // No disk cache or new file-cleanup hook on the way out of the application.
                    try (var image = new MemoryCacheImageOutputStream(out)) {
                        if (!ImageIO.write(picture, "png", image)) return;
                    }
                }
                Files.write(part, bytes.toByteArray());
                try {
                    var now = landed();
                    if (now != null && identity(now).equals(identity(place)))
                        Files.move(part, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    Files.deleteIfExists(part);
                }
            } catch (IOException | RuntimeException e) {
                System.out.println("No night picture for " + target + ": " + e);
            }
        }
    }

    private static Path path(GameFiles files, int slot) {
        Path json = files.saveFile(slot);
        return json.resolveSibling(json.getFileName() + ".night");
    }

    private static String identity(SavedPlaces.City city) {
        SaveHeader h = city.header();
        return List.of(h.getSavedAt(), h.getMonth(), h.getCityName(), String.valueOf(h.getWorldSeed()),
                city.latitude(), city.longitude(), String.valueOf(city.latest().stamp())).toString();
    }

    private static Photo capture(Game g, int slot, long from, long until, boolean stamped) {
        try {
            if (g == null || g.isReplayCopy() || !g.getFounding().getWorldKey().earth()) return null;
            NightMap map = NightMap.capture(g);
            return map == null ? null : new Photo(g.getGameFiles(), slot, g.getFounding().getWorldKey(),
                    g.getCityName(), g.getMonth(), from, until, stamped ? g.getCityMap().lastStamp() : null, map);
        } catch (RuntimeException e) {
            System.out.println("Could not take a night picture: " + e);
            return null;
        }
    }

    /** The slot can finish after the player has loaded a different city. Only carry the frozen map across. */
    static Runnable manual(Game g, int slot) {
        Photo photo = capture(g, slot, System.currentTimeMillis(), Long.MAX_VALUE, false);
        return () -> { if (photo != null) PHOTOS.execute(photo::write); };
    }

    /** The month has given the screen back. Neither the file wait nor drawing runs on the clock. */
    static void autosave(Game g, long from, long until) {
        Photo photo = capture(g, GameFiles.AUTOSAVE_SLOT, from, until, true);
        if (photo != null) Thread.ofVirtual().name("Wait for autosave").start(photo::afterAutosave);
    }

    static void saved(Game g, long from) {
        Photo photo = capture(g, GameFiles.AUTOSAVE_SLOT, from, System.currentTimeMillis(), true);
        if (photo != null) PHOTOS.execute(photo::write);
    }

    /** The dialog calls Game.toggleQuit, which saves, waits and exits. By shutdown its autosave has landed. */
    static void quitting(Game g) {
        Photo last = capture(g, GameFiles.AUTOSAVE_SLOT, System.currentTimeMillis(), Long.MAX_VALUE, false);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                PHOTOS.submit(() -> { if (last != null) last.write(); }).get(8, TimeUnit.SECONDS);
            } catch (Exception e) {
                System.out.println("Could not finish the night picture: " + e);
            }
        }, "Last night picture"));
    }

    static void open(GameFiles files, SavedPlaces.City city, Consumer<Image> ready) {
        Path file = path(files, city.latest().slot().number());
        Thread.ofVirtual().name("Open night picture").start(() -> {
            try {
                if (!Files.isRegularFile(file) || Files.size(file) > 8_000_000) return;
                try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
                    if (in.readInt() != MAGIC || !identity(city).equals(in.readUTF())) return;
                    byte[] png = in.readNBytes(8_000_000);
                    if (png.length < 24) return;
                    var head = java.nio.ByteBuffer.wrap(png);
                    if (head.getLong() != 0x89504e470d0a1a0aL || head.getInt(16) != NightMap.WIDTH || head.getInt(20) != NightMap.HEIGHT) return;
                    Image image = new Image(new ByteArrayInputStream(png));
                    if (!image.isError()) Platform.runLater(() -> ready.accept(image));
                }
            } catch (IOException | RuntimeException e) {
                System.out.println("Could not open " + file + ": " + e);
            }
        });
    }
}
