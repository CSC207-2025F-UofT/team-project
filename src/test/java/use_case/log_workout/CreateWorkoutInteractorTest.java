package use_case.log_workout;

import data_access.InMemoryWorkoutDraftDataAccess;
import entity.WorkoutDraft;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.log_workout.create_workout.CreateWorkoutInputData;
import use_case.log_workout.create_workout.CreateWorkoutInteractor;
import use_case.log_workout.create_workout.CreateWorkoutOutputBoundary;
import use_case.log_workout.create_workout.CreateWorkoutOutputData;

import entity.Exercise;
import entity.Workout;
import java.util.Collections;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class CreateWorkoutInteractorTest {

    private InMemoryWorkoutDraftDataAccess workoutDraftDataAccess;
    private CreateWorkoutInteractor interactor;

    private CreateWorkoutOutputData outputData;
    private String errorMessage;

    @BeforeEach
    void setUp() {
        workoutDraftDataAccess = new InMemoryWorkoutDraftDataAccess();

        CreateWorkoutOutputBoundary outputBoundary =
                new CreateWorkoutOutputBoundary() {
                    @Override
                    public void prepareSuccessView(CreateWorkoutOutputData data) {
                        outputData = data;
                    }

                    @Override
                    public void prepareFailView(String error) {
                        errorMessage = error;
                    }
                };

        interactor = new CreateWorkoutInteractor(
                workoutDraftDataAccess,
                outputBoundary
        );
    }

    @Test
    void testCreateNewWorkout() {
        LocalDateTime dateTime =
                LocalDateTime.of(2026, 12, 5, 10, 0);

        interactor.execute(new CreateWorkoutInputData(dateTime));

        assertNull(errorMessage);
        assertNotNull(outputData);

        WorkoutDraftData draftData = outputData.getWorkoutDraft();

        assertNotNull(draftData);
        assertTrue(draftData.isNewWorkout());
        assertNull(draftData.getOriginalDateTime());

        WorkoutData workoutData = draftData.getWorkout();

        assertNotNull(workoutData);
        assertEquals(dateTime.toString(), workoutData.getName());
        assertEquals(dateTime, workoutData.getLoggedAt());
        assertTrue(workoutData.getExercises().isEmpty());

        // Verify that the draft was saved.
        WorkoutDraft savedDraft = workoutDraftDataAccess.getDraft();

        assertNotNull(savedDraft);
        assertTrue(savedDraft.isNewWorkout());
        assertNull(savedDraft.getOriginalDateTime());

        assertEquals(dateTime.toString(), savedDraft.getWorkout().getName());
        assertEquals(dateTime, savedDraft.getWorkout().getLoggedAt());
        assertTrue(savedDraft.getWorkout().getExercises().isEmpty());
    }

    @Test
    void testRestoreExistingWorkoutDraft() {
        LocalDateTime originalDateTime =
                LocalDateTime.of(2026, 12, 4, 10, 0);

        LocalDateTime inputDateTime =
                LocalDateTime.of(2026, 12, 5, 12, 0);

        Workout originalWorkout = new Workout(
                "Push Day",
                originalDateTime,
                java.util.Collections.emptyList()
        );

        WorkoutDraft originalDraft = new WorkoutDraft(
                originalWorkout,
                false,
                originalDateTime
        );

        workoutDraftDataAccess.saveDraft(originalDraft);

        interactor.execute(new CreateWorkoutInputData(inputDateTime));

        assertNull(errorMessage);
        assertNotNull(outputData);

        WorkoutDraftData draftData = outputData.getWorkoutDraft();

        assertNotNull(draftData);
        assertFalse(draftData.isNewWorkout());
        assertEquals(originalDateTime, draftData.getOriginalDateTime());

        WorkoutData workoutData = draftData.getWorkout();

        assertEquals("Push Day", workoutData.getName());
        assertEquals(originalDateTime, workoutData.getLoggedAt());
        assertTrue(workoutData.getExercises().isEmpty());

        // Verify that the existing draft was not replaced.
        assertSame(originalDraft, workoutDraftDataAccess.getDraft());
    }

    @Test
    void testNullInputData() {
        interactor.execute(null);

        assertNull(outputData);
        assertEquals(
                "Workout input data cannot be null.",
                errorMessage
        );

        assertNull(workoutDraftDataAccess.getDraft());
    }

    @Test
    void testNullDateTime() {
        interactor.execute(new CreateWorkoutInputData(null));

        assertNull(outputData);
        assertEquals(
                "Workout date and time cannot be null.",
                errorMessage
        );

        assertNull(workoutDraftDataAccess.getDraft());
    }

    @Test
    void testNullWorkoutDraftDataAccess() {
        CreateWorkoutOutputBoundary outputBoundary =
                new CreateWorkoutOutputBoundary() {
                    @Override
                    public void prepareSuccessView(CreateWorkoutOutputData data) {
                    }

                    @Override
                    public void prepareFailView(String error) {
                    }
                };

        assertThrows(
                IllegalArgumentException.class,
                () -> new CreateWorkoutInteractor(null, outputBoundary)
        );
    }

    @Test
    void testNullOutputBoundary() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CreateWorkoutInteractor(workoutDraftDataAccess, null)
        );
    }

    @Test
    void testRestoreExistingWorkoutWithExercises() {
        LocalDateTime workoutDateTime =
                LocalDateTime.of(2026, 12, 4, 10, 0);

        Exercise exercise = new Exercise(
                "Bench Press",
                workoutDateTime,
                3,
                10,
                60.0
        );

        Workout workout = new Workout(
                "Push Day",
                workoutDateTime,
                java.util.Collections.singletonList(exercise)
        );

        WorkoutDraft originalDraft = new WorkoutDraft(
                workout,
                false,
                workoutDateTime
        );

        workoutDraftDataAccess.saveDraft(originalDraft);

        interactor.execute(
                new CreateWorkoutInputData(workoutDateTime.plusDays(1))
        );

        assertNull(errorMessage);
        assertNotNull(outputData);

        WorkoutDraftData draftData = outputData.getWorkoutDraft();
        WorkoutData workoutData = draftData.getWorkout();

        assertFalse(draftData.isNewWorkout());
        assertEquals(workoutDateTime, draftData.getOriginalDateTime());

        assertEquals("Push Day", workoutData.getName());
        assertEquals(workoutDateTime, workoutData.getLoggedAt());

        assertEquals(1, workoutData.getExercises().size());

        ExerciseData exerciseData = workoutData.getExercises().get(0);

        assertEquals("Bench Press", exerciseData.getName());
        assertEquals(3, exerciseData.getSets());
        assertEquals(10.0, exerciseData.getRepsOrDistance());
        assertEquals(60.0, exerciseData.getWeightOrTime());

        assertSame(originalDraft, workoutDraftDataAccess.getDraft());
    }
}
