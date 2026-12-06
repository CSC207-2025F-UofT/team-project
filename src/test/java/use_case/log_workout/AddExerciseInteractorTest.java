package use_case.log_workout;

import data_access.InMemoryWorkoutDraftDataAccess;
import entity.Exercise;
import entity.Workout;
import entity.WorkoutDraft;
import use_case.log_workout.add_exercise.AddExerciseInteractor;
import use_case.log_workout.add_exercise.AddExerciseInputData;
import use_case.log_workout.add_exercise.AddExerciseOutputData;
import use_case.log_workout.add_exercise.AddExerciseOutputBoundary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class AddExerciseInteractorTest {

    private InMemoryWorkoutDraftDataAccess workoutDraftDataAccess;
    private AddExerciseInteractor interactor;

    private AddExerciseOutputData outputData;
    private String errorMessage;

    @BeforeEach
    void setUp() {
        workoutDraftDataAccess = new InMemoryWorkoutDraftDataAccess();

        AddExerciseOutputBoundary outputBoundary =
                new AddExerciseOutputBoundary() {
                    @Override
                    public void prepareSuccessView(AddExerciseOutputData data) {
                        outputData = data;
                    }

                    @Override
                    public void prepareFailView(String error) {
                        errorMessage = error;
                    }
                };

        interactor = new AddExerciseInteractor(
                workoutDraftDataAccess,
                outputBoundary
        );
    }

    @Test
    void testAddExerciseToNewWorkoutDraft() {
        LocalDateTime workoutDateTime =
                LocalDateTime.of(2026, 12, 3, 10, 0);

        Exercise existingExercise = new Exercise(
                "Bench Press",
                workoutDateTime,
                3,
                10,
                60.0
        );

        Exercise newExercise = new Exercise(
                "Shoulder Press",
                workoutDateTime.plusMinutes(5),
                3,
                12,
                20.0
        );

        Workout originalWorkout = new Workout(
                "Push Day",
                workoutDateTime,
                Arrays.asList(existingExercise)
        );

        WorkoutDraft originalDraft = new WorkoutDraft(
                originalWorkout,
                true,
                null
        );

        workoutDraftDataAccess.saveDraft(originalDraft);

        // interactor.execute(new AddExerciseInputData(newExercise));

        assertNull(errorMessage);
        assertNotNull(outputData);

        WorkoutDraftData updatedDraft = outputData.getWorkoutDraft();

        assertNotNull(updatedDraft);

        assertTrue(updatedDraft.isNewWorkout());
        assertNull(updatedDraft.getOriginalDateTime());

        WorkoutData updatedWorkout = updatedDraft.getWorkout();

        assertEquals("Push Day", updatedWorkout.getName());
        assertEquals(workoutDateTime, updatedWorkout.getLoggedAt());

        assertEquals(2, updatedWorkout.getExercises().size());
        assertEquals("Bench Press", updatedWorkout.getExercises().get(0).getName());
        assertEquals("Shoulder Press", updatedWorkout.getExercises().get(1).getName());

        // The workout draft should also have been saved.
        assertNotNull(workoutDraftDataAccess.getDraft());

        // The original workout should remain unchanged.
        assertEquals(1, originalWorkout.getExercises().size());
        assertEquals(existingExercise, originalWorkout.getExercises().get(0));
    }
}
