package use_case.routine.get_single;

import data_access.InMemoryRoutineRepository;
import entity.Routine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GetRoutineInteractorTest {
    private InMemoryRoutineRepository repository;
    private GetRoutineInteractor interactor;
    private TestGetRoutinePresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryRoutineRepository();
        outputBoundary = new TestGetRoutinePresenter();
        interactor = new GetRoutineInteractor(repository, outputBoundary);
    }

    @Test
    void getRoutineSuccess() {
        Routine routine = new Routine("1", "Chest Day");
        routine.addExercise("Bench");
        routine.addExercise("Fly's");
        repository.save(routine);

        GetRoutineInputData inputData = new GetRoutineInputData("Chest Day");
        interactor.execute(inputData);

        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);

        assertEquals("1", outputBoundary.receivedOutputData.getRoutine().getId());
        assertEquals("Chest Day",
                outputBoundary.receivedOutputData.getRoutine().getName());
        assertEquals(List.of("Bench", "Fly's"),
                outputBoundary.receivedOutputData.getRoutine().getExercises());
    }

    @Test
    void testRoutineNotFound() {
        GetRoutineInputData inputData = new GetRoutineInputData("Chest Day");
        interactor.execute(inputData);

        assertTrue(outputBoundary.failureCalled);
        assertFalse(outputBoundary.successCalled);
        assertEquals("No routine with this name.", outputBoundary.errorMessage);
        assertNull(outputBoundary.receivedOutputData);
    }
}
