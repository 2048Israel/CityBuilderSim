package ham.citybuildersim.ui;

import ham.citybuildersim.SaveHeader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Earth's saved cities, one pin per city, the latest save first.
 *
 * WHY (GLB1-A): the slot list's header knows whether this game can read a save.
 * A pin uses that very header. Never reopen the slot for its location or guess a missing coordinate.
 */
final class SavedPlaces {
    record Slot(int number, SaveHeader header) { }
    record City(double latitude, double longitude, List<Slot> saves) {
        Slot latest() { return saves.getFirst(); }
        SaveHeader header() { return latest().header(); }
    }

    private record Key(String id, String name, Long seed, Double cash, double lat, double lon, int unknown) { }

    static List<City> read(List<Slot> slots) {
        Map<Key, City> cities = new LinkedHashMap<>();
        for (Slot slot : slots.stream().sorted(Comparator.comparingLong((Slot s) -> s.header().getSavedAt()).reversed()).toList()) {
            SaveHeader h = slot.header();
            if (!h.isReadableHere() || !h.hasEarthSite()) continue;
            // Pre-ID saves: the same founding as SavedCities, plus the site. Do not guess if the seed is missing.
            Key key = h.getCityId() != null && !h.getCityId().isBlank()
                    ? new Key(h.getCityId(), null, null, null, h.getEarthLat(), h.getEarthLon(), 0)
                    : new Key(null, h.getCityName(), h.getWorldSeed(), h.getFoundingCash(), h.getEarthLat(), h.getEarthLon(),
                            h.getWorldSeed() == null ? slot.number() : 0);
            cities.computeIfAbsent(key, k -> new City(k.lat, k.lon, new ArrayList<>())).saves().add(slot);
        }
        return List.copyOf(cities.values());
    }
}
