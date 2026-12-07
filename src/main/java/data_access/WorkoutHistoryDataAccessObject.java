package data_access;

import use_case.workout_history.WorkoutHistoryDataAccessException;
import entity.Exercise;
import entity.Workout;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import use_case.workout_history.WorkoutHistoryDataAccessInterface;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class WorkoutHistoryDataAccessObject implements WorkoutHistoryDataAccessInterface {
    private static final Type WORKOUT_RECORD_LIST_TYPE = new TypeToken<List<WorkoutRecord>>() { }.getType();
    private final Path jsonFile;
    private final Gson gson;

    public WorkoutHistoryDataAccessObject(Path jsonFile) {
        this.jsonFile = jsonFile;
        this.gson = new GsonBuilder().setPrettyPrinting().create();

        try {
            Path parent = jsonFile.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (Files.notExists(jsonFile)) {
                Files.writeString(jsonFile, "[]");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Workout> getAllWorkouts() {
        if (Files.notExists(jsonFile)) {
            return List.of();
        }
        try (Reader reader = Files.newBufferedReader(jsonFile, StandardCharsets.UTF_8)) {
            List<WorkoutRecord> records = gson.fromJson(reader, WORKOUT_RECORD_LIST_TYPE);
            if (records == null) {
                // Empty file.
                return List.of();
            }
            List<Workout> workouts = new ArrayList<>(records.size());
            for (int i = 0; i < records.size(); i++) {
                workouts.add(toEntity(records.get(i), i));
            }
            return List.copyOf(workouts);
        } catch (IOException | JsonParseException | IllegalArgumentException e) {
            throw new WorkoutHistoryDataAccessException(
                    "Failed to read workout history from " + jsonFile + ": " + e.getMessage(), e);
        }
    }

    // Added saveWorkout() method for submit_workout use case
    @Override
    public void saveWorkout(Workout workout) {
        Objects.requireNonNull(workout, "workout");

        List<WorkoutRecord> records = new ArrayList<>();

        if (Files.exists(jsonFile)) {
            try (Reader reader = Files.newBufferedReader(jsonFile, StandardCharsets.UTF_8)) {
                List<WorkoutRecord> existingRecords =
                        gson.fromJson(reader, WORKOUT_RECORD_LIST_TYPE);

                if (existingRecords != null) {
                    records.addAll(existingRecords);
                }
            } catch (IOException | JsonParseException | IllegalArgumentException e) {
                throw new WorkoutHistoryDataAccessException(
                        "Failed to read workout history from " + jsonFile + ": " + e.getMessage(), e);
            }
        }

        records.add(toRecord(workout));

        try {
            Path parent = jsonFile.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (Writer writer = Files.newBufferedWriter(jsonFile, StandardCharsets.UTF_8)) {
                gson.toJson(records, WORKOUT_RECORD_LIST_TYPE, writer);
            }
        } catch (IOException | JsonParseException | IllegalArgumentException e) {
            throw new WorkoutHistoryDataAccessException(
                    "Failed to save workout history to " + jsonFile + ": " + e.getMessage(), e);
        }
    }

    // JSON

    // Added toRecord() method for saveDraft() method
    /**
     * Converts a Workout object into a WorkoutRecord for JSON storage.
     */
    private static WorkoutRecord toRecord(Workout workout) {
        WorkoutRecord record = new WorkoutRecord();

        record.name = workout.getName();
        record.loggedAt = workout.getLoggedAt();
        record.exercises = new ArrayList<>();

        for (Exercise exercise : workout.getExercises()) {
            ExerciseRecord exerciseRecord = new ExerciseRecord();

            exerciseRecord.name = exercise.getName();
            exerciseRecord.loggedAt = exercise.getLoggedAt();
            exerciseRecord.sets = exercise.getSets();
            exerciseRecord.repsOrTime = exercise.getRepsOrDistance();
            exerciseRecord.weightOrPace = exercise.getWeightOrTime();

            record.exercises.add(exerciseRecord);
        }

        return record;
    }

    /**
     * converts a WorkoutRecord from the raw JSON file into a Workout object.
     */
    private static Workout toEntity(WorkoutRecord record, int index) {
        if (record == null) {
            throw new JsonParseException("workout #" + index + " is null");
        }
        requireField(record.name, "name", "workout #" + index);
        requireField(record.loggedAt, "loggedAt", "workout #" + index);

        List<Exercise> exercises = new ArrayList<>();
        if (record.exercises != null) {
            for (int j = 0; j < record.exercises.size(); j++) {
                exercises.add(toEntity(record.exercises.get(j), record.loggedAt, "workout #" + index + ", exercise #" + j));
            }
        }
        return new Workout(record.name, record.loggedAt, exercises);
    }

    /**
     * converts an ExerciseRecord from the raw JSON file into an Exercise object.
     */
    private static Exercise toEntity(ExerciseRecord record, LocalDateTime workoutLoggedAt, String location) {
        if (record == null) {
            throw new JsonParseException(location + " is null");
        }
        requireField(record.name, "name", location);
        LocalDateTime loggedAt = record.loggedAt != null ? record.loggedAt : workoutLoggedAt;
        return new Exercise(record.name, loggedAt, record.sets, record.repsOrTime, record.weightOrPace);
    }

    /**
     * a helper method to check missing fields.
     */
    private static void requireField(Object value, String field, String location) {
        if (value == null) {
            throw new JsonParseException(location + " is missing required field '" + field + "'");
        }
    }

    // GSON

    /**
     * extracts a raw workout from the JSON file.
     */
    private static final class WorkoutRecord {
        private String name;
        private LocalDateTime loggedAt;
        private List<ExerciseRecord> exercises;
    }

    /**
     * extracts a raw exercise from the JSON file.
     */
    private static final class ExerciseRecord {
        private String name;
        private LocalDateTime loggedAt;
        private int sets;
        private double repsOrTime;
        private double weightOrPace;
    }

    /**
     * converts date and time.
     */
    private static final class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {

        private static final DateTimeFormatter FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            out.value(FORMAT.format(value));
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            String text = in.nextString();
            try {
                return LocalDateTime.parse(text, FORMAT);
            } catch (DateTimeParseException e) {
                throw new JsonParseException("Invalid date-time '" + text
                        + "', expected ISO-8601 like 2026-11-20T18:30:00", e);
            }
        }
    }

}
