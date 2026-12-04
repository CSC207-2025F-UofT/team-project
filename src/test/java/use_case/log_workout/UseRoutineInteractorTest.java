package use_case.log_workout;

import entity.Routine;
import entity.Exercise;
import use_case.log_workout.use_routine.UseRoutineInputData;

import data_access.InMemoryRoutineRepository;
import data_access.InMemoryWorkoutDraftDataAccess;
import entity.WorkoutDraft;
import use_case.log_workout.use_routine.UseRoutineInteractor;
import use_case.routine.RoutineRepository;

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

        interactor.execute(new UseRoutineInputData("routine-1"));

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
}
