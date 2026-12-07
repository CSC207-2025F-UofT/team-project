package use_case.log_workout;

import data_access.InMemoryWorkoutDraftDataAccess;
import entity.Workout;
import entity.WorkoutDraft;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.log_workout.discard_workout.DiscardWorkoutDraftInputData;
import use_case.log_workout.discard_workout.DiscardWorkoutDraftInteractor;
import use_case.log_workout.discard_workout.DiscardWorkoutDraftOutputBoundary;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class DiscardWorkoutDraftInteractorTest {

    private InMemoryWorkoutDraftDataAccess workoutDraftDataAccess;
    private DiscardWorkoutDraftInteractor interactor;

    private boolean successCalled;
    private String errorMessage;

    @BeforeEach
    void setUp() {
        workoutDraftDataAccess = new InMemoryWorkoutDraftDataAccess();

        DiscardWorkoutDraftOutputBoundary outputBoundary =
                new DiscardWorkoutDraftOutputBoundary() {
                    @Override
                    public void prepareSuccessView() {
                        successCalled = true;
                    }

                    @Override
                    public void prepareFailView(String error) {
                        errorMessage = error;
                    }
                };

        interactor = new DiscardWorkoutDraftInteractor(
                workoutDraftDataAccess,
                outputBoundary
        );
    }

    @Test
    void testDiscardExistingWorkoutDraft() {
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

        interactor.execute(new DiscardWorkoutDraftInputData());

        assertTrue(successCalled);
        assertNull(errorMessage);

        // Verify that the draft was removed.
        assertNull(workoutDraftDataAccess.getDraft());
    }

    @Test
    void testNullInputData() {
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

        interactor.execute(null);

        assertFalse(successCalled);
        assertEquals(
                "Discard input cannot be null.",
                errorMessage
        );

        // Verify that the existing draft was not discarded.
        assertSame(draft, workoutDraftDataAccess.getDraft());
    }

    @Test
    void testDiscardWithNoActiveDraft() {
        interactor.execute(new DiscardWorkoutDraftInputData());

        assertFalse(successCalled);
        assertEquals(
                "No active workout draft exists.",
                errorMessage
        );

        assertNull(workoutDraftDataAccess.getDraft());
    }

    @Test
    void testNullWorkoutDraftDataAccess() {
        DiscardWorkoutDraftOutputBoundary outputBoundary =
                new DiscardWorkoutDraftOutputBoundary() {
                    @Override
                    public void prepareSuccessView() {
                    }

                    @Override
                    public void prepareFailView(String error) {
                    }
                };

        assertThrows(
                IllegalArgumentException.class,
                () -> new DiscardWorkoutDraftInteractor(null, outputBoundary)
        );
    }

    @Test
    void testNullOutputBoundary() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DiscardWorkoutDraftInteractor(workoutDraftDataAccess, null)
        );
    }
}
