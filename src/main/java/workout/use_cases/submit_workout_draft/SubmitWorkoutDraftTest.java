package workout.use_cases.submit_workout_draft;

import workout.data_access.InMemoryWorkoutDraftDataAccess;
import workout.data_access.InMemoryWorkoutHistoryDataAccess;
import workout.data_access.FailingWorkoutHistoryDataAccess;
import workout.entities.Exercise;
import workout.entities.Workout;
import workout.entities.WorkoutDraft;
import workout.entities.WorkoutExercise;
import workout.use_cases.TestSubmitWorkoutDraftPresenter;

import java.time.LocalDateTime;

/**
 * Tests the SubmitWorkoutDraft use case.
 */
public class SubmitWorkoutDraftTest {

    /**
     * Tests successfully submitting a workout draft.
     */
    public static void main(String[] args) {

        // Create the data access objects.
        InMemoryWorkoutDraftDataAccess draftDataAccess =
                new InMemoryWorkoutDraftDataAccess();

        InMemoryWorkoutHistoryDataAccess historyDataAccess =
                new InMemoryWorkoutHistoryDataAccess();

        // Create the presenter.
        TestSubmitWorkoutDraftPresenter presenter =
                new TestSubmitWorkoutDraftPresenter();

        // Create the interactor.
        SubmitWorkoutDraftInteractor interactor =
                new SubmitWorkoutDraftInteractor(
                        draftDataAccess,
                        historyDataAccess,
                        presenter);

        // Create a workout with one exercise.
        Workout workout = new Workout(LocalDateTime.now());

        Exercise exercise = new Exercise(
                "Bench Press",
                "A chest exercise");

        WorkoutExercise workoutExercise =
                new WorkoutExercise(exercise);

        workout.addWorkoutExercise(workoutExercise);

        // Create and save the active draft.
        WorkoutDraft draft = new WorkoutDraft(workout, true, null);
        draftDataAccess.saveDraft(draft);

        // Submit the workout.
        interactor.execute(new SubmitWorkoutDraftInputData());

        // Verify that submission succeeded.
        if (!presenter.isSuccess()) {
            throw new AssertionError(
                    "Test failed: Submission was not successful. "
                            + presenter.getErrorMessage());
        }

        // Verify that the workout was saved to history.
        if (historyDataAccess.getWorkouts().size() != 1) {
            throw new AssertionError(
                    "Test failed: Workout was not saved to history.");
        }

        // Verify that the active draft was cleared.
        if (draftDataAccess.getDraft() != null) {
            throw new AssertionError(
                    "Test failed: Active draft was not cleared.");
        }

        // Verify that the correct workout was returned.
        if (presenter.getOutputData().getWorkout() != workout) {
            throw new AssertionError(
                    "Test failed: Incorrect workout returned.");
        }

        System.out.println("Test passed: Successful workout submission.");
        testNoActiveDraft();
        testEmptyWorkout();
        testHistorySavingFailure();
    }

    /**
     * Tests submitting when no active workout draft exists.
     */
    public static void testNoActiveDraft() {

        InMemoryWorkoutDraftDataAccess draftDataAccess =
                new InMemoryWorkoutDraftDataAccess();

        InMemoryWorkoutHistoryDataAccess historyDataAccess =
                new InMemoryWorkoutHistoryDataAccess();

        TestSubmitWorkoutDraftPresenter presenter =
                new TestSubmitWorkoutDraftPresenter();

        SubmitWorkoutDraftInteractor interactor =
                new SubmitWorkoutDraftInteractor(
                        draftDataAccess,
                        historyDataAccess,
                        presenter);

        interactor.execute(new SubmitWorkoutDraftInputData());

        if (presenter.isSuccess()) {
            throw new AssertionError(
                    "Test failed: Submission succeeded without an active draft.");
        }

        if (historyDataAccess.getWorkouts().size() != 0) {
            throw new AssertionError(
                    "Test failed: A workout was saved despite there being no draft.");
        }

        if (draftDataAccess.getDraft() != null) {
            throw new AssertionError(
                    "Test failed: A draft was unexpectedly created.");
        }

        System.out.println("Test passed: Submission rejected when no draft exists.");
    }

    /**
     * Tests submitting a workout draft that contains no exercises.
     */
    public static void testEmptyWorkout() {

        InMemoryWorkoutDraftDataAccess draftDataAccess =
                new InMemoryWorkoutDraftDataAccess();

        InMemoryWorkoutHistoryDataAccess historyDataAccess =
                new InMemoryWorkoutHistoryDataAccess();

        TestSubmitWorkoutDraftPresenter presenter =
                new TestSubmitWorkoutDraftPresenter();

        SubmitWorkoutDraftInteractor interactor =
                new SubmitWorkoutDraftInteractor(
                        draftDataAccess,
                        historyDataAccess,
                        presenter);

        Workout workout = new Workout(LocalDateTime.now());
        WorkoutDraft draft = new WorkoutDraft(workout, true, null);

        draftDataAccess.saveDraft(draft);

        interactor.execute(new SubmitWorkoutDraftInputData());

        if (presenter.isSuccess()) {
            throw new AssertionError(
                    "Test failed: Empty workout was submitted.");
        }

        if (historyDataAccess.getWorkouts().size() != 0) {
            throw new AssertionError(
                    "Test failed: Empty workout was saved to history.");
        }

        if (draftDataAccess.getDraft() != draft) {
            throw new AssertionError(
                    "Test failed: Active draft was not preserved.");
        }

        System.out.println("Test passed: Empty workout rejected and draft preserved.");
    }

    /**
     * Tests that the active draft is preserved when saving to workout history fails.
     */
    public static void testHistorySavingFailure() {

        InMemoryWorkoutDraftDataAccess draftDataAccess =
                new InMemoryWorkoutDraftDataAccess();

        FailingWorkoutHistoryDataAccess historyDataAccess =
                new FailingWorkoutHistoryDataAccess();

        TestSubmitWorkoutDraftPresenter presenter =
                new TestSubmitWorkoutDraftPresenter();

        SubmitWorkoutDraftInteractor interactor =
                new SubmitWorkoutDraftInteractor(
                        draftDataAccess,
                        historyDataAccess,
                        presenter);

        Workout workout = new Workout(LocalDateTime.now());

        Exercise exercise = new Exercise(
                "Bench Press",
                "A chest exercise");

        WorkoutExercise workoutExercise =
                new WorkoutExercise(exercise);

        workout.addWorkoutExercise(workoutExercise);

        WorkoutDraft draft = new WorkoutDraft(workout, true, null);
        draftDataAccess.saveDraft(draft);

        interactor.execute(new SubmitWorkoutDraftInputData());

        if (presenter.isSuccess()) {
            throw new AssertionError(
                    "Test failed: Submission succeeded despite a saving failure.");
        }

        if (draftDataAccess.getDraft() != draft) {
            throw new AssertionError(
                    "Test failed: Active draft was not preserved after saving failed.");
        }

        if (presenter.getErrorMessage() == null) {
            throw new AssertionError(
                    "Test failed: No error message was provided.");
        }

        System.out.println(
                "Test passed: Draft preserved when history saving fails.");
    }
}
