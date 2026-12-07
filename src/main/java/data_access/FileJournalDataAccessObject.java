package data_access;

import entity.JournalEntry;
import entity.Location;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.journal.JournalGateway;
import use_case.trip_memories.TripMemoriesGateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores journal entries in a JSON file.
 */
public class FileJournalDataAccessObject implements JournalGateway, TripMemoriesGateway {

    private final Path jsonFile;

    // Keyed by tripId + date, since a trip has at most one entry per date.
    private final Map<String, JournalEntry> entries = new LinkedHashMap<>();

    public FileJournalDataAccessObject(Path jsonFile) {
        this.jsonFile = jsonFile;

        if (Files.exists(jsonFile)) {
            load();
        }
    }

    @Override
    public void save(JournalEntry entry) {
        entries.put(key(entry.getTripId(), entry.getDate()), entry);
        write();
    }

    @Override
    public JournalEntry findByTripAndDate(String tripId, LocalDate date) {
        return entries.get(key(tripId, date));
    }

    @Override
    public List<JournalEntry> findByTripId(String tripId) {
        List<JournalEntry> result = new ArrayList<>();

        for (JournalEntry entry : entries.values()) {
            if (entry.getTripId().equals(tripId)) {
                result.add(entry);
            }
        }

        return result;
    }

    private static String key(String tripId, LocalDate date) {
        return tripId + "|" + date;
    }

    private void load() {
        try {
            String content = new String(
                    Files.readAllBytes(jsonFile), StandardCharsets.UTF_8);

            JSONArray array = new JSONObject(content).getJSONArray("entries");

            for (int i = 0; i < array.length(); i++) {
                JournalEntry entry = fromJson(array.getJSONObject(i));
                entries.put(key(entry.getTripId(), entry.getDate()), entry);
            }

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Could not read journal file " + jsonFile, e);
        }
    }

    private void write() {
        JSONArray array = new JSONArray();

        for (JournalEntry entry : entries.values()) {
            array.put(toJson(entry));
        }

        JSONObject root = new JSONObject().put("entries", array);

        try {
            Path parent = jsonFile.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.write(jsonFile,
                    root.toString(2).getBytes(StandardCharsets.UTF_8));

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Could not write journal file " + jsonFile, e);
        }
    }

    private static JSONObject toJson(JournalEntry entry) {
        JSONObject json = new JSONObject()
                .put("tripId", entry.getTripId())
                .put("date", entry.getDate().toString())
                .put("text", entry.getText())
                .put("photos", new JSONArray(entry.getPhotoPaths()));

        Location location = entry.getLocation();

        if (location != null) {
            json.put("location", new JSONObject()
                    .put("name", location.getName())
                    .put("latitude", location.getLatitude())
                    .put("longitude", location.getLongitude()));
        }

        return json;
    }

    private static JournalEntry fromJson(JSONObject json) {
        JournalEntry entry = new JournalEntry(
                json.getString("tripId"),
                LocalDate.parse(json.getString("date")),
                json.getString("text"));

        JSONArray photos = json.optJSONArray("photos");

        if (photos != null) {
            for (int i = 0; i < photos.length(); i++) {
                entry.addPhotoPath(photos.getString(i));
            }
        }

        JSONObject location = json.optJSONObject("location");

        if (location != null) {
            entry.setLocation(new Location(
                    location.getString("name"),
                    location.getDouble("latitude"),
                    location.getDouble("longitude")));
        }

        return entry;
    }
}
