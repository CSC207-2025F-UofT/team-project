package use_case.routine.add_exercise;

import data_access.InMemoryRoutineRepository;
import entity.Routine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AddExerciseInteractorTest {
    private InMemoryRoutineRepository repository;
    private RoutineAddExerciseInteractor interactor;
    private TestRoutineAddExercisePresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryRoutineRepository();
        outputBoundary = new TestRoutineAddExercisePresenter();
        interactor = new RoutineAddExerciseInteractor(repository, outputBoundary);
    }

    @Test
    void testAddExerciseSuccess() {
        Routine routine = new Routine("1", "Chest Day");
        repository.save(routine);
        RoutineAddExerciseInputData inputData = new RoutineAddExerciseInputData(
                "Chest Day", "Bench Press");
        interactor.execute(inputData);

        assertTrue(outputBoundary.successCalled);
        assertEquals("Chest Day", outputBoundary.receivedOutputData.getRoutineName());
        assertEquals("Bench Press", outputBoundary.receivedOutputData.getExerciseName());
        assertTrue(repository.findByName("Chest Day").getExercises().contains("Bench Press"));
    }

    @Test
    void testAddExerciseNoRoutine() {
        RoutineAddExerciseInputData inputData = new RoutineAddExerciseInputData(
                "Chest Day", "Bench Press");
        interactor.execute(inputData);

        assertTrue(outputBoundary.failureCalled);
        assertFalse(outputBoundary.successCalled);
        assertTrue(repository.findAll().isEmpty());
        assertEquals("No routine with this name", outputBoundary.errorMessage);
    }

    @Test
    void testAddDuplicateExercise() {
        Routine routine = new Routine("1", "Chest Day");
        routine.addExercise("Bench Press");
        repository.save(routine);
        RoutineAddExerciseInputData inputData = new RoutineAddExerciseInputData(
                "Chest Day", "Bench Press");
        interactor.execute(inputData);

        assertFalse(outputBoundary.successCalled);
        assertTrue(outputBoundary.failureCalled);
        assertEquals(1, repository.findByName("Chest Day").getExercises().size());
        assertNotNull(outputBoundary.errorMessage);
    }

    @Test
    void testInvalidExerciseName() {
        Routine routine = new Routine("1", "Boulder Shoulders");
        repository.save(routine);

        RoutineAddExerciseInputData inputData1 = new RoutineAddExerciseInputData(
                "Boulder Shoulders", "");
        RoutineAddExerciseInputData inputData2 = new RoutineAddExerciseInputData(
                "Boulder Shoulders", null);
        RoutineAddExerciseInputData inputData3 = new RoutineAddExerciseInputData(
                "Boulder Shoulders", "   ");

        interactor.execute(inputData1);
        assertTrue(outputBoundary.failureCalled);

        outputBoundary.failureCalled = false;

        interactor.execute(inputData2);
        assertTrue(outputBoundary.failureCalled);

        outputBoundary.failureCalled = false;

        interactor.execute(inputData3);
        assertTrue(outputBoundary.failureCalled);

        assertTrue(repository.findByName("Boulder Shoulders").getExercises().isEmpty());

        assertFalse(outputBoundary.successCalled);
    }
}
