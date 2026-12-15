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
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javax.imageio.ImageIO;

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

    private record Photo(GameFiles files, int slot, World.Key key, String name, int month, NightMap map) {
        void write() {
            Path target = path(files, slot);
            Path part = target.resolveSibling(target.getFileName() + ".tmp");
            try {
                var picture = map.paint();
                SaveHeader header = files.readHeader(slot);
                if (header == null || !header.isReadableHere() || header.getMonth() != month
                        || !name.equals(header.getCityName()) || !Long.valueOf(key.seed()).equals(header.getWorldSeed())) return;
                var entries = SavedPlaces.read(files, List.of(new SavedPlaces.Slot(slot, header)));
                if (entries.isEmpty()) return;
                var place = entries.getFirst();
                if (place.latitude() != key.lat() || place.longitude() != key.lon()) return;
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                try (DataOutputStream out = new DataOutputStream(bytes)) {
                    out.writeInt(MAGIC);
                    out.writeUTF(identity(place));
                    if (!ImageIO.write(picture, "png", out)) return;
                }
                Files.write(part, bytes.toByteArray());
                Files.move(part, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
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

    private static Photo capture(Game g, int slot) {
        try {
            if (g == null || g.isReplayCopy() || !g.getFounding().getWorldKey().earth()) return null;
            NightMap map = NightMap.capture(g);
            return map == null ? null : new Photo(g.getGameFiles(), slot, g.getFounding().getWorldKey(),
                    g.getCityName(), g.getMonth(), map);
        } catch (RuntimeException e) {
            System.out.println("Could not take a night picture: " + e);
            return null;
        }
    }

    static void saved(Game g, int slot) {
        Photo photo = capture(g, slot);
        if (photo != null) PHOTOS.execute(photo::write);
    }

    /** The dialog calls Game.toggleQuit, which saves, waits and exits. By shutdown its autosave has landed. */
    static void quitting(Game g) {
        Photo last = capture(g, GameFiles.AUTOSAVE_SLOT);
        if (last != null) Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                PHOTOS.submit(last::write).get(8, java.util.concurrent.TimeUnit.SECONDS);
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
