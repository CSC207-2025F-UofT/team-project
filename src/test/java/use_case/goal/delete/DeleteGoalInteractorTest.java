package use_case.goal.delete;

import data_access.InMemoryGoalRepository;
import entity.Goal;
import entity.GoalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.routine.delete.DeleteRoutineOutputBoundary;

import static org.junit.jupiter.api.Assertions.*;

public class DeleteGoalInteractorTest {

    private InMemoryGoalRepository repository;
    private DeleteGoalInteractor interactor;
    private TestDeleteGoalPresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryGoalRepository();
        outputBoundary = new TestDeleteGoalPresenter();
        interactor = new DeleteGoalInteractor(repository, outputBoundary);
    }

    @Test
    void testDeleteGoal() {
        Goal goal = new Goal("1", "Squat", GoalType.STRENGTH, 12, 315);
        repository.save(goal);

        DeleteGoalInputData inputData = new DeleteGoalInputData("1");

        interactor.execute(inputData);

        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);

        assertNull(repository.findById("1"));
        assertEquals(0, repository.findAll().size());

        assertNotNull(outputBoundary.receivedOutputData);
        assertEquals("1", outputBoundary.receivedOutputData.getId());
        assertEquals("Squat", outputBoundary.receivedOutputData.getExerciseName());
    }

    @Test
    void testDeleteNonexistentGoal() {
        Goal goal = new Goal("1", "Squat", GoalType.STRENGTH, 12, 315);
        repository.save(goal);

        DeleteGoalInputData inputData = new DeleteGoalInputData("2");

        interactor.execute(inputData);

        assertFalse(outputBoundary.successCalled);
        assertTrue(outputBoundary.failureCalled);

        assertNotNull(repository.findById("1"));
        assertEquals(1, repository.findAll().size());

        assertNull(outputBoundary.receivedOutputData);
        assertEquals(
                "No goal with that ID exists.",
                outputBoundary.errorMessage
        );
    }
}
