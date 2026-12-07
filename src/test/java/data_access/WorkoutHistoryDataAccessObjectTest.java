package data_access;

import entity.Exercise;
import entity.Workout;
import use_case.workout_history.WorkoutHistoryDataAccessException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

class WorkoutHistoryDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void readsWorkoutsExercisesAndDates() throws IOException {
        // mock temporary json file
        Path file = writeJson("[\n"
                + "  {\"name\": \"Push Day\", \"loggedAt\": \"2026-11-20T18:30:00\", \"exercises\": [\n"
                + "    {\"name\": \"Bench Press\", \"loggedAt\": \"2026-11-20T18:35:00\","
                + "     \"sets\": 3, \"repsOrDistance\": 8, \"weightOrTime\": 60.0}\n"
                + "  ]},\n"
                + "  {\"name\": \"Morning Run\", \"loggedAt\": \"2026-11-15T07:00:00\", \"exercises\": [\n"
                + "    {\"name\": \"Treadmill\", \"loggedAt\": \"2026-11-15T07:01:00\","
                + "     \"sets\": 1, \"repsOrDistance\": 30, \"weightOrTime\": 5.5}\n"
                + "  ]}\n"
                + "]");

        List<Workout> workouts = new WorkoutHistoryDataAccessObject(file).getAllWorkouts();
        List<Workout> expected = List.of(
                new Workout("Push Day", LocalDateTime.of(2026, 11, 20, 18, 30), List.of(
                        new Exercise("Bench Press", LocalDateTime.of(2026, 11, 20, 18, 35), 3, 8, 60.0))),
                new Workout("Morning Run", LocalDateTime.of(2026, 11, 15, 7, 0), List.of(
                        new Exercise("Treadmill", LocalDateTime.of(2026, 11, 15, 7, 1), 1, 30, 5.5))));
        assertEquals(expected, workouts);
    }

    @Test
    void missingFileGivesEmptyHistory() {
        Path missing = tempDir.resolve("does-not-exist.json");
        assertTrue(new WorkoutHistoryDataAccessObject(missing).getAllWorkouts().isEmpty());
    }

    @Test
    void emptyFileGivesEmptyHistory() throws IOException {
        assertTrue(new WorkoutHistoryDataAccessObject(writeJson("")).getAllWorkouts().isEmpty());
    }

    @Test
    void emptyArrayGivesEmptyHistory() throws IOException {
        assertTrue(new WorkoutHistoryDataAccessObject(writeJson("[]")).getAllWorkouts().isEmpty());
    }

    @Test
    void exerciseWithoutDateUsesItsWorkoutsDate() throws IOException {
        // mock temporary json file
        Path file = writeJson("[{\"name\": \"Legs\", \"loggedAt\": \"2026-11-01T09:00:00\","
                + " \"exercises\": [{\"name\": \"Squat\", \"sets\": 5, \"repsOrDistance\": 5, \"weightOrTime\": 100}]}]");

        Workout legs = new WorkoutHistoryDataAccessObject(file).getAllWorkouts().get(0);
        assertEquals(LocalDateTime.of(2026, 11, 1, 9, 0), legs.getExercises().get(0).getLoggedAt());
    }

    @Test
    void workoutWithoutExercisesArrayHasNoExercises() throws IOException {
        // mock temporary json file
        Path file = writeJson("[{\"name\": \"Rest\", \"loggedAt\": \"2026-11-02T09:00:00\"}]");

        Workout rest = new WorkoutHistoryDataAccessObject(file).getAllWorkouts().get(0);
        assertTrue(rest.getExercises().isEmpty());
    }

    @Test
    void malformedJsonThrowsDataAccessException() throws IOException {
        // mock temporary json file
        Path file = writeJson("[{\"name\": \"Push Day\", ");

        assertThrows(WorkoutHistoryDataAccessException.class,
                () -> new WorkoutHistoryDataAccessObject(file).getAllWorkouts());
    }

    @Test
    void invalidDateThrowsDataAccessException() throws IOException {
        // mock temporary json file
        Path file = writeJson("[{\"name\": \"Push Day\", \"loggedAt\": \"20/11/2026\"}]");

        assertThrows(WorkoutHistoryDataAccessException.class,
                () -> new WorkoutHistoryDataAccessObject(file).getAllWorkouts());
    }

    @Test
    void workoutWithoutNameGetsTimeStampName() throws IOException {
        // mock temporary json file
        Path file = writeJson("[{\"loggedAt\": \"2026-11-20T18:30:00\"}]");
        Workout unnamed = new WorkoutHistoryDataAccessObject(file).getAllWorkouts().get(0);
        assertEquals("Nov 20, 2026 18:30", unnamed.getName());
    }

    @Test
    void exerciseWithoutNameThrowsDataAccessExceptionNamingTheField() throws IOException {
        // mock temporary json file
        Path file = writeJson("[{\"name\": \"Push Day\", \"loggedAt\": \"2026-11-20T18:30:00\","
                + " \"exercises\": [{\"sets\": 3}]}]");
        WorkoutHistoryDataAccessException e = assertThrows(WorkoutHistoryDataAccessException.class,
                () -> new WorkoutHistoryDataAccessObject(file).getAllWorkouts());
        assertTrue(e.getMessage().contains("'name'"), e.getMessage());
    }

    @Test
    void negativeSetsThrowsDataAccessException() throws IOException {
        // mock temporary json file
        Path file = writeJson("[{\"name\": \"Push Day\", \"loggedAt\": \"2026-11-20T18:30:00\","
                + " \"exercises\": [{\"name\": \"Bench\", \"sets\": -1}]}]");

        assertThrows(WorkoutHistoryDataAccessException.class,
                () -> new WorkoutHistoryDataAccessObject(file).getAllWorkouts());
    }

    // generate the temporary json file
    private Path writeJson(String json) throws IOException {
        Path file = Files.createTempFile(tempDir, "history", ".json");
        Files.writeString(file, json);
        return file;
    }
}
