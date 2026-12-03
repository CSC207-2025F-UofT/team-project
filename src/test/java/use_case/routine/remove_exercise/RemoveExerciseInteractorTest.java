package use_case.routine.remove_exercise;

import data_access.InMemoryRoutineRepository;
import entity.Routine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.routine.add_exercise.AddExerciseInputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RemoveExerciseInteractorTest {
    private InMemoryRoutineRepository repository;
    private RemoveExerciseInteractor interactor;
    private TestRemoveExercisePresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryRoutineRepository();
        outputBoundary = new TestRemoveExercisePresenter();
        interactor = new RemoveExerciseInteractor(repository, outputBoundary);
    }

    @Test
    void testRemoveExercise() {
        Routine routine = new Routine("1", "Chest Day");
        routine.addExercise("Bench");
        repository.save(routine);

        RemoveExerciseInputData inputData = new RemoveExerciseInputData(
                "Chest Day",
                "Bench"
        );
        interactor.execute(inputData);

        assertTrue(outputBoundary.successCalled);
        assertTrue(repository.findByName("Chest Day").getExercises().isEmpty());
        assertFalse(outputBoundary.failureCalled);
        assertEquals("Chest Day", outputBoundary.receivedOutputData.getRoutineName());
        assertEquals("Bench", outputBoundary.receivedOutputData.getExerciseName());
    }

    @Test
    void testRemoveExerciseNoRoutine() {
        RemoveExerciseInputData inputData = new RemoveExerciseInputData(
                "Chest Day", "Bench Press");
        interactor.execute(inputData);

        assertTrue(outputBoundary.failureCalled);
        assertFalse(outputBoundary.successCalled);
        assertTrue(repository.findAll().isEmpty());
        assertEquals("No routine with this name", outputBoundary.errorMessage);
    }

    @Test
    void testRemoveNonexistentExercise() {
        Routine routine = new Routine("1", "Chest Day");
        routine.addExercise("Bench");
        repository.save(routine);

        RemoveExerciseInputData inputData = new RemoveExerciseInputData(
                "Chest Day",
                "Fly's"
        );

        interactor.execute(inputData);

        assertTrue(outputBoundary.failureCalled);
        assertFalse(outputBoundary.successCalled);
        assertNotNull(outputBoundary.errorMessage);
        assertEquals(
                List.of("Bench"),
                repository.findByName("Chest Day").getExercises()
        );
    }

    @Test
    void testInvalidExerciseName() {
        Routine routine = new Routine("1", "Boulder Shoulders");
        routine.addExercise("Military Press");
        repository.save(routine);

        RemoveExerciseInputData inputData1 = new RemoveExerciseInputData(
                "Boulder Shoulders", "");
        RemoveExerciseInputData inputData2 = new RemoveExerciseInputData(
                "Boulder Shoulders", null);
        RemoveExerciseInputData inputData3 = new RemoveExerciseInputData(
                "Boulder Shoulders", "   ");

        interactor.execute(inputData1);
        assertTrue(outputBoundary.failureCalled);

        outputBoundary.failureCalled = false;

        interactor.execute(inputData2);
        assertTrue(outputBoundary.failureCalled);

        outputBoundary.failureCalled = false;

        interactor.execute(inputData3);
        assertTrue(outputBoundary.failureCalled);

        assertEquals(
                List.of("Military Press"),
                repository.findByName("Boulder Shoulders").getExercises()
        );

        assertFalse(outputBoundary.successCalled);
    }
}
