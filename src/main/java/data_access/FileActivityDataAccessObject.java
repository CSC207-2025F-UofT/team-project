package data_access;

import entity.Activity;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.activity_scheduling.ActivityGateway;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileActivityDataAccessObject
        implements ActivityGateway {

    private final Path filePath;
    private final Map<String, Activity> activities = new HashMap<>();

    public FileActivityDataAccessObject(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException(
                    "File path cannot be null.");
        }

        this.filePath = filePath;
        loadFromFile();
    }

    @Override
    public synchronized void save(Activity activity) {
        if (activity == null) {
            throw new IllegalArgumentException(
                    "Activity cannot be null.");
        }

        Map<String, Activity> updated = copyActivities();
        updated.put(activity.getActivityId(), activity);

        writeToFile(updated);

        activities.clear();
        activities.putAll(updated);
    }

    @Override
    public synchronized Activity findById(String activityId) {
        return activities.get(activityId);
    }

    @Override
    public synchronized List<Activity> findByTripId(String tripId) {
        List<Activity> result = new ArrayList<>();

        for (Activity activity : activities.values()) {
            if (activity.getTripId().equals(tripId)) {
                result.add(activity);
            }
        }

        result.sort(
                Comparator.comparing(Activity::getDate)
                        .thenComparing(Activity::getStartTime)
                        .thenComparing(Activity::getActivityId));

        return result;
    }

    @Override
    public synchronized void delete(String activityId) {
        if (!activities.containsKey(activityId)) {
            return;
        }

        Map<String, Activity> updated = copyActivities();
        updated.remove(activityId);

        writeToFile(updated);

        activities.clear();
        activities.putAll(updated);
    }

    @Override
    public synchronized void deleteByTripId(String tripId) {
        if (tripId == null || tripId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Trip ID cannot be empty.");
        }

        Map<String, Activity> updated = copyActivities();

        boolean changed = updated.values().removeIf(
                activity -> activity.getTripId().equals(tripId));

        if (!changed) {
            return;
        }

        writeToFile(updated);

        activities.clear();
        activities.putAll(updated);
    }

    private Map<String, Activity> copyActivities() {
        return new HashMap<>(activities);
    }

    private void writeToFile(Map<String, Activity> data) {
        JSONArray array = new JSONArray();

        List<Activity> ordered = new ArrayList<>(data.values());
        ordered.sort(Comparator.comparing(Activity::getActivityId));

        for (Activity activity : ordered) {
            JSONObject object = new JSONObject();

            object.put("activityId", activity.getActivityId());
            object.put("tripId", activity.getTripId());
            object.put("name", activity.getName());
            object.put("date", activity.getDate().toString());
            object.put("startTime",
                    activity.getStartTime().toString());
            object.put("endTime",
                    activity.getEndTime().toString());
            object.put("location", activity.getLocation());
            object.put("description", activity.getDescription());

            array.put(object);
        }

        Path temporaryFile = null;

        try {
            Path absolutePath = filePath.toAbsolutePath();
            Path parent = absolutePath.getParent();

            Files.createDirectories(parent);

            temporaryFile = Files.createTempFile(
                    parent, "activities-", ".tmp");

            Files.writeString(
                    temporaryFile,
                    array.toString(2),
                    StandardCharsets.UTF_8);

            Files.move(
                    temporaryFile,
                    absolutePath,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save activities.", e);
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                    // Best-effort temporary file cleanup.
                }
            }
        }
    }

    private void loadFromFile() {
        if (!Files.exists(filePath)) {
            return;
        }

        try {
            String content = Files.readString(
                    filePath, StandardCharsets.UTF_8);

            JSONArray array = new JSONArray(content);
            Map<String, Activity> loaded = new HashMap<>();

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                Activity activity = new Activity(
                        object.getString("activityId"),
                        object.getString("tripId"),
                        object.getString("name"),
                        LocalDate.parse(object.getString("date")),
                        LocalTime.parse(
                                object.getString("startTime")),
                        LocalTime.parse(
                                object.getString("endTime")),
                        object.getString("location"),
                        object.getString("description")
                );

                if (loaded.put(
                        activity.getActivityId(), activity) != null) {

                    throw new IllegalStateException(
                            "Duplicate activity ID.");
                }
            }

            activities.clear();
            activities.putAll(loaded);

        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException(
                    "Unable to load activities.", e);
        }
    }
}
