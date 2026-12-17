package ham.citybuildersim.ui;

import ham.citybuildersim.CityMap;
import ham.citybuildersim.GameFiles;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageOutputStream;

/**
 * One city's disposable picture work. Only an actual save job takes a picture, using the
 * job's own map and unique city/history pair token. Only its successful writer releases it.
 * WHY (REV-GLB1-A): the clock also resets its count when no file is written. A timestamp
 * read back later can be a different save of the same month.
 */
final class NightPictures implements AutoCloseable {
    private static final int MAGIC = 0x434c4e32;
    private final GameFiles files;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().daemon().name("Night pictures").factory());
    private final Photo[] slots = new Photo[GameFiles.SLOT_COUNT + 1];
    private boolean closed;

    NightPictures(GameFiles files) { this.files = files; }

    private final class Photo implements Runnable {
        final int slot;
        final String token;
        final NightMap map;
        Future<?> task;

        Photo(int slot, String token, NightMap map) {
            this.slot = slot;
            this.token = token;
            this.map = map;
        }

        @Override public void run() {
            try {
                var picture = map.paint();
                if (Thread.currentThread().isInterrupted()) return;
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                try (DataOutputStream out = new DataOutputStream(bytes)) {
                    out.writeInt(MAGIC);
                    out.writeUTF(token);
                    try (var image = new MemoryCacheImageOutputStream(out)) {
                        if (!ImageIO.write(picture, "png", image)) return;
                    }
                }
                if (Thread.currentThread().isInterrupted()) return;
                files.publishPicture(slot, token, bytes.toByteArray());
            } catch (IOException | RuntimeException e) {
                if (!Thread.currentThread().isInterrupted()) System.out.println("No picture for " + GameFiles.slotLabel(slot) + ": " + e);
            } finally {
                synchronized (NightPictures.this) {
                    if (slots[slot] == this) slots[slot] = null;
                }
            }
        }
    }

    /** The city thread. Replacing even a waiting job invalidates its callback. */
    synchronized Runnable capture(int slot, String token, CityMap map) {
        if (closed) return null;
        Photo prior = slots[slot];
        if (prior != null && prior.task != null) prior.task.cancel(true);
        slots[slot] = null;
        if (map == null || !map.worldKey().earth() || map.land() == null) return null;
        Photo photo = new Photo(slot, token, new NightMap(map));
        slots[slot] = photo;
        return () -> publish(photo);
    }

    private synchronized void publish(Photo photo) {
        if (!closed && slots[photo.slot] == photo && photo.task == null) photo.task = worker.submit(photo);
    }

    /** Drop an outgoing city's pending work, including any callbacks still held by the save writer. */
    @Override public synchronized void close() {
        closed = true;
        for (Photo photo : slots) if (photo != null && photo.task != null) photo.task.cancel(true);
        java.util.Arrays.fill(slots, null);
        worker.shutdownNow();
    }

    /** The one final save owns a new, single-use worker. No other city's queue can delay it. */
    synchronized void finish() {
        closed = true;
        worker.shutdown();
    }

    void finishAtExit() {
        finish();
        try {
            if (!worker.awaitTermination(8, TimeUnit.SECONDS)) close();
        } catch (InterruptedException e) {
            close();
            Thread.currentThread().interrupt();
        }
    }

    static void open(GameFiles files, SavedPlaces.City city, Consumer<Image> ready) {
        int slot = city.latest().number();
        String token = city.header().getSavePairToken();
        if (token == null || token.isBlank()) return;
        Thread.ofVirtual().name("Open night picture").start(() -> {
            try {
                Path file = files.nightFile(slot);
                if (!Files.isRegularFile(file, java.nio.file.LinkOption.NOFOLLOW_LINKS) || Files.size(file) > 8_000_000) return;
                byte[] png;
                try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
                    if (in.readInt() != MAGIC || !token.equals(in.readUTF())) return;
                    png = in.readNBytes(8_000_000);
                }
                if (png.length < 24) return;
                var head = java.nio.ByteBuffer.wrap(png);
                if (head.getLong() != 0x89504e470d0a1a0aL || head.getInt(16) != NightMap.WIDTH || head.getInt(20) != NightMap.HEIGHT) return;
                Image image = new Image(new ByteArrayInputStream(png));
                if (!image.isError() && files.currentPicture(slot, token)) Platform.runLater(() -> ready.accept(image));
            } catch (IOException | RuntimeException e) {
                System.out.println("Could not open the night picture for " + GameFiles.slotLabel(slot) + ": " + e);
            }
        });
    }
}
