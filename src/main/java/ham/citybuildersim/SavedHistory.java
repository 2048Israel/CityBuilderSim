package ham.citybuildersim;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Ownership and time bounds of a saved history, independently of a successful pair write.
 * WHY: matching month numbers cannot identify a city, and a fresh writer must rediscover
 * unsafe destination history without loading its hundreds of series into the live model.
 */
final class SavedHistory {
    private SavedHistory() { }

    static boolean owned(String cityId, String cityToken, String historyId, String historyToken) {
        if (cityId != null && historyId != null) return cityId.equals(historyId);
        return cityToken != null && cityToken.equals(historyToken);
    }

    static boolean owned(DataSave city, HistorySave history) {
        return history != null && owned(city.getCityId(), city.getSavePairToken(),
                history.getCityId(), history.getSavePairToken());
    }

    static boolean needsPreservation(DataSave city, HistorySave history) {
        return history != null && (!owned(city, history) || !history.orderedAxis()
                || aheadOf(city.getMonth(), history));
    }

    static boolean aheadOf(int cityMonth, HistorySave history) {
        if (history == null) return true;
        var months = history.getMonth();
        if (months == null || (!months.isEmpty() && months.get(months.size() - 1) == null)) return true;
        return (!months.isEmpty() && months.get(months.size() - 1) > cityMonth)
                || history.hasTradeAtOrAfter(CityCalendar.yearOf(cityMonth));
    }

    /** Only scalar metadata and the axis are retained; all observations and table cells are skipped. */
    private static final class Metadata {
        String cityId, pairToken;
        Integer cityMonth, lastMonth, latestYear;
        boolean ordered = true, axis;
    }

    private static Metadata read(Path path, boolean history) throws IOException {
        Metadata result = new Metadata();
        try (var input = Files.newBufferedReader(path); var json = new JsonReader(input)) {
            json.beginObject();
            while (json.hasNext()) {
                String name = json.nextName();
                if (json.peek() == JsonToken.NULL) {
                    json.nextNull();
                    if (history && name.equals("month")) result.ordered = false;
                } else switch (name) {
                    case "cityId" -> result.cityId = json.nextString();
                    case "savePairToken" -> result.pairToken = json.nextString();
                    case "month" -> {
                        if (!history) result.cityMonth = json.nextInt();
                        else {
                            result.axis = true;
                            json.beginArray();
                            while (json.hasNext()) {
                                if (json.peek() == JsonToken.NULL) {
                                    json.nextNull();
                                    result.ordered = false;
                                } else {
                                    int month = json.nextInt();
                                    if (result.lastMonth != null && month <= result.lastMonth) result.ordered = false;
                                    result.lastMonth = month;
                                }
                            }
                            json.endArray();
                        }
                    }
                    case "tradeByPartner" -> {
                        if (!history) json.skipValue();
                        else {
                            json.beginArray();
                            while (json.hasNext()) {
                                if (json.peek() == JsonToken.NULL) { json.nextNull(); continue; }
                                json.beginObject();
                                while (json.hasNext()) {
                                    if (json.nextName().equals("year")) {
                                        int year = json.nextInt();
                                        if (result.latestYear == null || year > result.latestYear) result.latestYear = year;
                                    } else json.skipValue();
                                }
                                json.endObject();
                            }
                            json.endArray();
                        }
                    }
                    default -> json.skipValue();
                }
            }
            json.endObject();
            if (json.peek() != JsonToken.END_DOCUMENT)
                throw new com.google.gson.stream.MalformedJsonException("Trailing content after saved metadata");
        }
        return result;
    }

    /** The destination's old bytes, never a Save As job's incoming identity, decide preservation. */
    static boolean destinationNeedsPreservation(Path city, Path history) throws IOException {
        if (Files.notExists(history)) return false;
        if (Files.notExists(city)) return true;
        try {
            Metadata c = read(city, false), h = read(history, true);
            return c.cityMonth == null || !h.axis || !h.ordered
                    || !owned(c.cityId, c.pairToken, h.cityId, h.pairToken)
                    || (h.lastMonth != null && h.lastMonth > c.cityMonth)
                    || (h.latestYear != null && h.latestYear >= CityCalendar.yearOf(c.cityMonth));
        } catch (com.google.gson.stream.MalformedJsonException | java.io.EOFException
                | IllegalStateException | NumberFormatException malformed) {
            return true;
        }
    }
}
