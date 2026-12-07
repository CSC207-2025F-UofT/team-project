package use_case.log_workout;

import data_access.InMemoryWorkoutDraftDataAccess;
import entity.Exercise;
import entity.Workout;
import entity.WorkoutDraft;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftInputData;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftInteractor;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftOutputBoundary;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftOutputData;
import use_case.workout_history.WorkoutHistoryDataAccessInterface;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SubmitWorkoutDraftInteractorTest {

    private InMemoryWorkoutDraftDataAccess workoutDraftDataAccess;
    private List<Workout> savedWorkouts;
    private SubmitWorkoutDraftInteractor interactor;

    private SubmitWorkoutDraftOutputData outputData;
    private String errorMessage;

    @BeforeEach
    void setUp() {
        workoutDraftDataAccess = new InMemoryWorkoutDraftDataAccess();
        savedWorkouts = new ArrayList<>();

        WorkoutHistoryDataAccessInterface workoutHistoryDataAccess =
                new WorkoutHistoryDataAccessInterface() {
                    @Override
                    public List<Workout> getAllWorkouts() {
                        return new ArrayList<>(savedWorkouts);
                    }

                    @Override
                    public void saveWorkout(Workout workout) {
                        savedWorkouts.add(workout);
                    }
                };

        SubmitWorkoutDraftOutputBoundary outputBoundary =
                new SubmitWorkoutDraftOutputBoundary() {
                    @Override
                    public void prepareSuccessView(SubmitWorkoutDraftOutputData data) {
                        outputData = data;
                    }

                    @Override
                    public void prepareFailView(String error) {
                        errorMessage = error;
                    }
                };

        interactor = new SubmitWorkoutDraftInteractor(
                workoutDraftDataAccess,
                workoutHistoryDataAccess,
                outputBoundary
        );
    }

    @Test
    void testSubmitWorkoutSuccessfully() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        Exercise exercise = new Exercise(
                "Bench Press",
                dateTime,
                3,
                10,
                60.0
        );

        Workout workout = new Workout(
                "Push Day",
                dateTime,
                Collections.singletonList(exercise)
        );

        WorkoutDraft draft = new WorkoutDraft(
                workout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(draft);

        interactor.execute(new SubmitWorkoutDraftInputData());

        // Verify that the success presenter was called.
        assertNotNull(outputData);
        assertNull(errorMessage);

        // Verify that the correct workout was saved to history.
        assertEquals(1, savedWorkouts.size());
        assertSame(workout, savedWorkouts.get(0));

        // Verify that the output contains the submitted workout.
        WorkoutData submittedWorkout = outputData.getWorkoutData();

        assertNotNull(submittedWorkout);
        assertEquals("Push Day", submittedWorkout.getName());
        assertEquals(dateTime, submittedWorkout.getLoggedAt());
        assertEquals(1, submittedWorkout.getExercises().size());

        ExerciseData submittedExercise = submittedWorkout.getExercises().get(0);

        assertEquals("Bench Press", submittedExercise.getName());
        assertEquals(3, submittedExercise.getSets());
        assertEquals(10, submittedExercise.getRepsOrDistance());
        assertEquals(60.0, submittedExercise.getWeightOrTime());

        // Verify that the active draft was cleared.
        assertNull(workoutDraftDataAccess.getDraft());
    }

    @Test
    void testNullInputData() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        Workout workout = new Workout(
                "Push Day",
                dateTime,
                Collections.singletonList(
                        new Exercise("Bench Press", dateTime, 3, 10, 60.0)
                )
        );

        WorkoutDraft draft = new WorkoutDraft(
                workout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(draft);

        interactor.execute(null);

        assertNull(outputData);
        assertEquals("Input data cannot be null.", errorMessage);

        // Verify that the draft was not cleared or submitted.
        assertSame(draft, workoutDraftDataAccess.getDraft());
        assertTrue(savedWorkouts.isEmpty());
    }

    @Test
    void testSubmitWithNoActiveDraft() {
        interactor.execute(new SubmitWorkoutDraftInputData());

        assertNull(outputData);
        assertEquals(
                "There is no active workout draft to submit.",
                errorMessage
        );

        assertTrue(savedWorkouts.isEmpty());
        assertNull(workoutDraftDataAccess.getDraft());
    }

    @Test
    void testSubmitWorkoutWithNoExercises() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        Workout workout = new Workout(
                "Push Day",
                dateTime,
                Collections.emptyList()
        );

        WorkoutDraft draft = new WorkoutDraft(
                workout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(draft);

        interactor.execute(new SubmitWorkoutDraftInputData());

        assertNull(outputData);
        assertEquals(
                "A workout must contain at least one exercise before it can be submitted.",
                errorMessage
        );

        assertTrue(savedWorkouts.isEmpty());
        assertSame(draft, workoutDraftDataAccess.getDraft());
    }

    @Test
    void testSaveWorkoutToHistoryFails() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        Workout workout = new Workout(
                "Push Day",
                dateTime,
                Collections.singletonList(
                        new Exercise("Bench Press", dateTime, 3, 10, 60.0)
                )
        );

        WorkoutDraft draft = new WorkoutDraft(
                workout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(draft);

        WorkoutHistoryDataAccessInterface failingHistoryDataAccess =
                new WorkoutHistoryDataAccessInterface() {
                    @Override
                    public List<Workout> getAllWorkouts() {
                        return Collections.emptyList();
                    }

                    @Override
                    public void saveWorkout(Workout workout) {
                        throw new RuntimeException("Database error");
                    }
                };

        SubmitWorkoutDraftOutputBoundary testOutputBoundary =
                new SubmitWorkoutDraftOutputBoundary() {
                    @Override
                    public void prepareSuccessView(SubmitWorkoutDraftOutputData data) {
                        outputData = data;
                    }

                    @Override
                    public void prepareFailView(String error) {
                        errorMessage = error;
                    }
                };

        interactor = new SubmitWorkoutDraftInteractor(
                workoutDraftDataAccess,
                failingHistoryDataAccess,
                testOutputBoundary
        );

        interactor.execute(new SubmitWorkoutDraftInputData());

        assertNull(outputData);
        assertEquals(
                "Unable to save workout to history: Database error",
                errorMessage
        );

        // Verify that the draft was not cleared.
        assertSame(draft, workoutDraftDataAccess.getDraft());
    }

    @Test
    void testNullWorkoutDraftDataAccess() {
        assertThrows(NullPointerException.class, () ->
                new SubmitWorkoutDraftInteractor(
                        null,
                        null,
                        null
                )
        );
    }

    @Test
    void testNullWorkoutHistoryDataAccess() {
        assertThrows(NullPointerException.class, () ->
                new SubmitWorkoutDraftInteractor(
                        workoutDraftDataAccess,
                        null,
                        null
                )
        );
    }

    @Test
    void testNullOutputBoundary() {
        assertThrows(NullPointerException.class, () ->
                new SubmitWorkoutDraftInteractor(
                        workoutDraftDataAccess,
                        new WorkoutHistoryDataAccessInterface() {
                            @Override
                            public List<Workout> getAllWorkouts() {
                                return Collections.emptyList();
                            }

                            @Override
                            public void saveWorkout(Workout workout) {
                                // Nothing to save.
                            }
                        },
                        null
                )
        );
    }
}
