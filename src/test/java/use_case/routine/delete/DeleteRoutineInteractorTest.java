package use_case.routine.delete;

import data_access.InMemoryRoutineRepository;
import entity.Routine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DeleteRoutineInteractorTest {
    private InMemoryRoutineRepository repository;
    private DeleteRoutineInteractor interactor;
    private TestDeleteRoutinePresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryRoutineRepository();
        outputBoundary = new TestDeleteRoutinePresenter();
        interactor = new DeleteRoutineInteractor(repository, outputBoundary);
    }

    @Test
    void testDeleteRoutine() {
        Routine routine = new Routine("1", "Chest Day");
        repository.save(routine);

        DeleteRoutineInputData inputData =
                new DeleteRoutineInputData("Chest Day");

        interactor.execute(inputData);

        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);
        assertNull(repository.findById("1"));
        assertEquals("1", outputBoundary.receivedOutputData.getId());
        assertEquals("Chest Day", outputBoundary.receivedOutputData.getName());
    }

    @Test
    void testDeleteNonexistentRoutine() {
        Routine routine = new Routine("1", "Chest Day");
        repository.save(routine);

        DeleteRoutineInputData inputData =
                new DeleteRoutineInputData("Leg Day");

        interactor.execute(inputData);

        assertFalse(outputBoundary.successCalled);
        assertTrue(outputBoundary.failureCalled);
        assertNotNull(repository.findById("1"));
        assertEquals("No routine with that name exists.", outputBoundary.errorMessage);
        assertNull(outputBoundary.receivedOutputData);
    }
}
