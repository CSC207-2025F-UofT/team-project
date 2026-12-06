package data_access;

import entity.Trip;
import use_case.trip_management.TripGateway;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileTripDataAccessObject implements TripGateway {

    private final Path filePath;
    private final Map<String, Trip> trips = new HashMap<>();

    public FileTripDataAccessObject(Path filePath) {
        this.filePath = filePath;
        load();
    }

    @Override
    public void save(Trip trip) {
        trips.put(trip.getTripId(), trip);
        saveToFile();
    }

    @Override
    public Trip findById(String tripId) {
        return trips.get(tripId);
    }

    @Override
    public List<Trip> findByUserId(String userId) {
        List<Trip> result = new ArrayList<>();

        for (Trip trip : trips.values()) {
            if (trip.getUserId().equals(userId)) {
                result.add(trip);
            }
        }

        return result;
    }

    @Override
    public void delete(String tripId) {
        trips.remove(tripId);
        saveToFile();
    }

    private void saveToFile() {
        JSONArray array = new JSONArray();

        for (Trip trip : trips.values()) {
            JSONObject object = new JSONObject();

            object.put("tripId", trip.getTripId());
            object.put("userId", trip.getUserId());
            object.put("destination", trip.getDestination());
            object.put("startDate", trip.getStartDate().toString());
            object.put("endDate", trip.getEndDate().toString());

            array.put(object);
        }

        try {
            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(filePath, array.toString(2));

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save trips.", e);
        }
    }

    private void load() {
        if (!Files.exists(filePath)) {
            return;
        }

        try {
            String content = Files.readString(filePath);
            JSONArray array = new JSONArray(content);

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                Trip trip = new Trip(
                        object.getString("tripId"),
                        object.getString("userId"),
                        object.getString("destination"),
                        LocalDate.parse(object.getString("startDate")),
                        LocalDate.parse(object.getString("endDate"))
                );

                trips.put(trip.getTripId(), trip);
            }

        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException(
                    "Unable to load saved trips.", e);
        }
    }
}
