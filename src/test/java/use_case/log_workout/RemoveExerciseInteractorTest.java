package use_case.log_workout;

import data_access.InMemoryWorkoutDraftDataAccess;
import entity.Exercise;
import entity.Workout;
import entity.WorkoutDraft;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseInputData;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseInteractor;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseOutputBoundary;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseOutputData;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class RemoveExerciseInteractorTest {

    private InMemoryWorkoutDraftDataAccess workoutDraftDataAccess;
    private WorkoutRemoveExerciseInteractor interactor;

    private WorkoutRemoveExerciseOutputData outputData;
    private String errorMessage;

    @BeforeEach
    void setUp() {
        workoutDraftDataAccess = new InMemoryWorkoutDraftDataAccess();

        WorkoutRemoveExerciseOutputBoundary outputBoundary =
                new WorkoutRemoveExerciseOutputBoundary() {
                    @Override
                    public void prepareSuccessView(WorkoutRemoveExerciseOutputData data) {
                        outputData = data;
                    }

                    @Override
                    public void prepareFailView(String error) {
                        errorMessage = error;
                    }
                };

        interactor = new WorkoutRemoveExerciseInteractor(
                workoutDraftDataAccess,
                outputBoundary
        );
    }

    @Test
    void testRemoveExerciseSuccessfully() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        Exercise benchPress = new Exercise(
                "Bench Press", dateTime, 3, 10, 60.0
        );

        Exercise shoulderPress = new Exercise(
                "Shoulder Press", dateTime, 3, 8, 30.0
        );

        Exercise lateralRaise = new Exercise(
                "Lateral Raise", dateTime, 3, 12, 10.0
        );

        Workout workout = new Workout(
                "Push Day",
                dateTime,
                Arrays.asList(benchPress, shoulderPress, lateralRaise)
        );

        WorkoutDraft draft = new WorkoutDraft(
                workout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(draft);

        // Remove the exercise at index 1 (Shoulder Press).
        interactor.execute(new WorkoutRemoveExerciseInputData(1));

        assertNotNull(outputData);
        assertNull(errorMessage);

        // Verify that the updated draft contains the remaining exercises.
        WorkoutDraft updatedDraft =
                workoutDraftDataAccess.getDraft();

        assertEquals(2, updatedDraft.getWorkout().getExercises().size());
        assertEquals(
                "Bench Press",
                updatedDraft.getWorkout().getExercises().get(0).getName()
        );
        assertEquals(
                "Lateral Raise",
                updatedDraft.getWorkout().getExercises().get(1).getName()
        );

        // Verify that the output contains the updated workout draft.
        assertEquals(
                2,
                outputData.getWorkoutDraft()
                        .getWorkout()
                        .getExercises()
                        .size()
        );
    }

    @Test
    void testNullInputData() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        Exercise exercise = new Exercise(
                "Bench Press", dateTime, 3, 10, 60.0
        );

        Workout workout = new Workout(
                "Push Day",
                dateTime,
                Arrays.asList(exercise)
        );

        WorkoutDraft draft = new WorkoutDraft(
                workout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(draft);

        interactor.execute(null);

        assertNull(outputData);
        assertEquals("Removal input cannot be null.", errorMessage);

        // Verify that the original draft remains unchanged.
        assertSame(draft, workoutDraftDataAccess.getDraft());
        assertEquals(
                1,
                workoutDraftDataAccess.getDraft()
                        .getWorkout()
                        .getExercises()
                        .size()
        );
    }

    @Test
    void testRemoveExerciseWithNoActiveDraft() {
        interactor.execute(new WorkoutRemoveExerciseInputData(0));

        assertNull(outputData);
        assertEquals("No active workout draft exists.", errorMessage);

        assertNull(workoutDraftDataAccess.getDraft());
    }

    @Test
    void testInvalidExerciseIndex() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        Exercise exercise = new Exercise(
                "Bench Press", dateTime, 3, 10, 60.0
        );

        Workout workout = new Workout(
                "Push Day",
                dateTime,
                Arrays.asList(exercise)
        );

        WorkoutDraft draft = new WorkoutDraft(
                workout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(draft);

        // Index 1 is invalid because only index 0 exists.
        interactor.execute(new WorkoutRemoveExerciseInputData(1));

        assertNull(outputData);
        assertEquals("Invalid exercise selection.", errorMessage);

        // Verify that the original draft remains unchanged.
        assertSame(draft, workoutDraftDataAccess.getDraft());
        assertEquals(
                1,
                workoutDraftDataAccess.getDraft()
                        .getWorkout()
                        .getExercises()
                        .size()
        );
    }

    @Test
    void testNegativeExerciseIndex() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        Exercise exercise = new Exercise(
                "Bench Press", dateTime, 3, 10, 60.0
        );

        Workout workout = new Workout(
                "Push Day",
                dateTime,
                Arrays.asList(exercise)
        );

        WorkoutDraft draft = new WorkoutDraft(
                workout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(draft);

        interactor.execute(new WorkoutRemoveExerciseInputData(-1));

        assertNull(outputData);
        assertEquals("Invalid exercise selection.", errorMessage);

        // Verify that the original draft remains unchanged.
        assertSame(draft, workoutDraftDataAccess.getDraft());
        assertEquals(
                1,
                workoutDraftDataAccess.getDraft()
                        .getWorkout()
                        .getExercises()
                        .size()
        );
    }

    @Test
    void testNullWorkoutDraftDataAccess() {
        assertThrows(IllegalArgumentException.class, () ->
                new WorkoutRemoveExerciseInteractor(
                        null,
                        null
                )
        );
    }

    @Test
    void testNullOutputBoundary() {
        WorkoutRemoveExerciseOutputBoundary validOutputBoundary =
                new WorkoutRemoveExerciseOutputBoundary() {
                    @Override
                    public void prepareSuccessView(WorkoutRemoveExerciseOutputData outputData) {
                        // Nothing to do.
                    }

                    @Override
                    public void prepareFailView(String errorMessage) {
                        // Nothing to do.
                    }
                };

        assertThrows(IllegalArgumentException.class, () ->
                new WorkoutRemoveExerciseInteractor(
                        workoutDraftDataAccess,
                        null
                )
        );
    }
}