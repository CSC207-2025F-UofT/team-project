package use_case.goal.complete;

import data_access.InMemoryGoalRepository;
import entity.Goal;
import entity.GoalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class CompleteGoalInteractorTest {
    private InMemoryGoalRepository repository;
    private CompleteGoalInteractor interactor;
    private TestCompleteGoalPresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryGoalRepository();
        outputBoundary = new TestCompleteGoalPresenter();
        interactor = new CompleteGoalInteractor(repository, outputBoundary);
    }

    @Test
    void testCompleteGoalSuccess() {
        Goal goal = new Goal(
                "1",
                "Bench Press",
                GoalType.STRENGTH,
                8,
                225
        );

        repository.save(goal);

        CompleteGoalInputData inputData = new CompleteGoalInputData("1");
        interactor.execute(inputData);

        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);

        Goal retrievedGoal = repository.findById("1");
        assertNotNull(retrievedGoal);
        assertTrue(retrievedGoal.isCompleted());
        assertNotNull(retrievedGoal.getCompletedAt());

        CompleteGoalOutputData outputData = outputBoundary.receivedOutputData;

        assertNotNull(outputData);
        assertEquals("1", outputData.getGoalId());
        assertTrue(outputData.isCompleted());
        assertEquals(retrievedGoal.getCompletedAt(), outputData.getCompletedAt());
    }

    @Test
    void testGoalNotFound() {
        CompleteGoalInputData inputData = new CompleteGoalInputData("1");
        interactor.execute(inputData);

        assertTrue(outputBoundary.failureCalled);
        assertFalse(outputBoundary.successCalled);
        assertEquals("That goal does not exist.", outputBoundary.errorMessage);
        assertNull(outputBoundary.receivedOutputData);
    }

    @Test
    void testAlreadyCompletedGoal() {
        Goal goal = new Goal(
                "1",
                "Bench Press",
                GoalType.STRENGTH,
                8,
                225
        );
        goal.markCompleted();
        LocalDateTime originalSave = goal.getCompletedAt();
        repository.save(goal);

        CompleteGoalInputData inputData = new CompleteGoalInputData("1");
        interactor.execute(inputData);

        Goal retrievedGoal = repository.findById("1");
        assertEquals(originalSave, retrievedGoal.getCompletedAt());
        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);
        assertEquals(originalSave,
                outputBoundary.receivedOutputData.getCompletedAt());
    }
}
