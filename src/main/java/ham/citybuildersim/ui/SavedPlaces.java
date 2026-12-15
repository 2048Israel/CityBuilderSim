package ham.citybuildersim.ui;

import com.google.gson.Gson;
import ham.citybuildersim.GameFiles;
import ham.citybuildersim.SaveHeader;
import ham.citybuildersim.World;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Earth's saved cities, one pin per city, the latest save first.
 *
 * WHY (GLB1-A): the slot list's header knows whether this game can read a save.
 * A pin also needs the place. Read just those extra fields by their saved names,
 * off the screen thread, never loading a game or guessing a missing coordinate.
 */
final class SavedPlaces {
    record Slot(int number, SaveHeader header) { }

    private record Fields(String worldKind, String earthData, Double earthLat, Double earthLon,
                          String cityId, long savedAt, int month, Long mapStamp) {
        boolean earth() {
            return World.Kind.EARTH.name().equals(worldKind) && earthData != null && !earthData.isBlank()
                    && earthLat != null && Math.abs(earthLat) <= 90
                    && earthLon != null && Double.isFinite(earthLon);
        }
    }

    record Save(Slot slot, Long stamp) { }
    record City(double latitude, double longitude, List<Save> saves) {
        Save latest() { return saves.getFirst(); }
        SaveHeader header() { return latest().slot().header(); }
    }

    private record Key(String id, String name, Long seed, Double cash, double lat, double lon, int unknown) { }

    static List<City> read(GameFiles files, List<Slot> slots) {
        Map<Key, City> cities = new LinkedHashMap<>();
        Gson gson = new Gson();
        for (Slot slot : slots.stream().sorted(Comparator.comparingLong((Slot s) -> s.header().getSavedAt()).reversed()).toList()) {
            SaveHeader h = slot.header();
            if (!h.isReadableHere()) continue;
            try (Reader in = Files.newBufferedReader(files.saveFile(slot.number()))) {
                Fields f = gson.fromJson(in, Fields.class);
                if (f == null || !f.earth() || f.month != h.getMonth() || f.savedAt != h.getSavedAt()) continue;
                // Pre-ID saves: the same founding as SavedCities, plus the site. Do not guess if the seed is missing.
                Key key = f.cityId != null && !f.cityId.isBlank()
                        ? new Key(f.cityId, null, null, null, f.earthLat, f.earthLon, 0)
                        : new Key(null, h.getCityName(), h.getWorldSeed(), h.getFoundingCash(), f.earthLat, f.earthLon,
                                h.getWorldSeed() == null ? slot.number() : 0);
                cities.computeIfAbsent(key, k -> new City(k.lat, k.lon, new ArrayList<>()))
                        .saves().add(new Save(slot, f.mapStamp));
            } catch (IOException | RuntimeException e) {
                System.out.println("No place for " + GameFiles.slotLabel(slot.number()) + ": " + e);
            }
        }
        return List.copyOf(cities.values());
    }
}
