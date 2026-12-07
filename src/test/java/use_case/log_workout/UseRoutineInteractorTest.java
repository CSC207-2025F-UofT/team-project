package use_case.log_workout;

import entity.Routine;
import entity.Exercise;
import entity.Workout;
import entity.WorkoutDraft;
import use_case.log_workout.use_routine.UseRoutineInputData;

import data_access.InMemoryRoutineRepository;
import data_access.InMemoryWorkoutDraftDataAccess;
import use_case.log_workout.use_routine.UseRoutineInteractor;
import use_case.routine.RoutineRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import use_case.log_workout.use_routine.UseRoutineOutputBoundary;
import use_case.log_workout.use_routine.UseRoutineOutputData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UseRoutineInteractorTest {
    private RoutineRepository routineRepository;
    private InMemoryWorkoutDraftDataAccess workoutDraftDataAccess;
    private UseRoutineInteractor interactor;

    private UseRoutineOutputData outputData;
    private String errorMessage;

    @BeforeEach
    void setUp() {
        routineRepository = new InMemoryRoutineRepository();
        workoutDraftDataAccess = new InMemoryWorkoutDraftDataAccess();

        UseRoutineOutputBoundary outputBoundary = new UseRoutineOutputBoundary() {
            @Override
            public void prepareSuccessView(UseRoutineOutputData data) {
                outputData = data;
            }

            @Override
            public void prepareFailView(String error) {
                errorMessage = error;
            }
        };

        interactor = new UseRoutineInteractor(
                routineRepository,
                workoutDraftDataAccess,
                outputBoundary
        );
    }

    @Test
    void testExecuteValidRoutineCreatesWorkoutDraft() {
        Routine routine = new Routine("routine-1", "Push Day");
        routine.addExercise("Bench Press");
        routine.addExercise("Shoulder Press");

        routineRepository.save(routine);

        interactor.execute(new UseRoutineInputData("routine-1", false));

        assertNull(errorMessage);
        assertNotNull(outputData);

        WorkoutDraftData draft = outputData.getWorkoutDraft();
        assertNotNull(draft);
        assertTrue(draft.isNewWorkout());

        assertEquals("Push Day", draft.getWorkout().getName());
        assertEquals(2, draft.getWorkout().getExercises().size());

        assertEquals("Bench Press",
                draft.getWorkout().getExercises().get(0).getName());
        assertEquals("Shoulder Press",
                draft.getWorkout().getExercises().get(1).getName());

        for (ExerciseData exercise : draft.getWorkout().getExercises()) {
            assertEquals(0, exercise.getSets());
            assertEquals(0, exercise.getRepsOrDistance());
            assertEquals(0, exercise.getWeightOrTime());
        }

        assertNotNull(workoutDraftDataAccess.getDraft());
    }

    @Test
    void testExecuteValidRoutineAppendsExercisesToExistingDraft() {
        // Arrange: create an existing workout draft.
        LocalDateTime originalDateTime =
                LocalDateTime.of(2026, 12, 1, 10, 0);

        Exercise existingExercise = new Exercise(
                "Push-ups", originalDateTime, 3, 10, 0
        );

        Workout existingWorkout = new Workout(
                "My Workout",
                originalDateTime,
                new ArrayList<>(List.of(existingExercise))
        );

        WorkoutDraft existingDraft = new WorkoutDraft(
                existingWorkout,
                false,
                originalDateTime
        );

        workoutDraftDataAccess.saveDraft(existingDraft);

        // Arrange: create the routine to append.
        Routine routine = new Routine("routine-2", "Upper Body");
        routine.addExercise("Bench Press");
        routine.addExercise("Bicep Curl");

        routineRepository.save(routine);

        // Act
        interactor.execute(new UseRoutineInputData("routine-2", false));

        // Assert
        assertNull(errorMessage);
        assertNotNull(outputData);

        WorkoutDraftData updatedDraft = outputData.getWorkoutDraft();

        assertNotNull(updatedDraft);
        assertFalse(updatedDraft.isNewWorkout());

        assertEquals("My Workout", updatedDraft.getWorkout().getName());
        assertEquals(originalDateTime, updatedDraft.getWorkout().getLoggedAt());
        assertEquals(originalDateTime, updatedDraft.getOriginalDateTime());

        assertEquals(3, updatedDraft.getWorkout().getExercises().size());

        assertEquals("Push-ups",
                updatedDraft.getWorkout().getExercises().get(0).getName());

        assertEquals("Bench Press",
                updatedDraft.getWorkout().getExercises().get(1).getName());

        assertEquals("Bicep Curl",
                updatedDraft.getWorkout().getExercises().get(2).getName());

        // Verify that the updated draft was saved.
        WorkoutDraft savedDraft = workoutDraftDataAccess.getDraft();

        assertNotNull(savedDraft);
        assertEquals(3, savedDraft.getWorkout().getExercises().size());
        assertEquals("My Workout", savedDraft.getWorkout().getName());
    }

    @Test
    void testExecuteChangesExistingWorkoutNameWhenRequested() {
        // Arrange: create an existing workout draft.
        LocalDateTime originalDateTime =
                LocalDateTime.of(2026, 12, 1, 10, 0);

        Exercise existingExercise = new Exercise(
                "Push-ups", originalDateTime, 3, 10, 0
        );

        Workout existingWorkout = new Workout(
                "My Workout",
                originalDateTime,
                new ArrayList<>(List.of(existingExercise))
        );

        WorkoutDraft existingDraft = new WorkoutDraft(
                existingWorkout,
                false,
                originalDateTime
        );

        workoutDraftDataAccess.saveDraft(existingDraft);

        // Arrange: create the routine.
        Routine routine = new Routine("routine-3", "Upper Body");
        routine.addExercise("Bench Press");

        routineRepository.save(routine);

        // Act: request a workout-name change.
        interactor.execute(new UseRoutineInputData("routine-3", true));

        // Assert
        assertNull(errorMessage);
        assertNotNull(outputData);

        WorkoutDraftData updatedDraft = outputData.getWorkoutDraft();

        assertEquals("Upper Body", updatedDraft.getWorkout().getName());
        assertEquals(originalDateTime, updatedDraft.getWorkout().getLoggedAt());
        assertEquals(2, updatedDraft.getWorkout().getExercises().size());
    }
}
