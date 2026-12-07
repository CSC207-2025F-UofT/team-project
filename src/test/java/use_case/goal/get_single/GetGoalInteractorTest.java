package use_case.goal.get_single;

import data_access.InMemoryGoalRepository;
import entity.Goal;
import entity.GoalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.goal.GoalData;
import use_case.goal.get.GetGoalsInteractor;
import use_case.goal.get.TestGetGoalsPresenter;

import static org.junit.jupiter.api.Assertions.*;

public class GetGoalInteractorTest {
    private InMemoryGoalRepository repository;
    private GetGoalInteractor interactor;
    private TestGetGoalPresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryGoalRepository();
        outputBoundary = new TestGetGoalPresenter();
        interactor = new GetGoalInteractor(repository, outputBoundary);
    }

    @Test
    void testGetGoalSuccess() {
        Goal goal = new Goal(
                "1",
                "Bench",
                GoalType.STRENGTH,
                1,
                315
        );
        goal.markCompleted();
        repository.save(goal);

        GetGoalInputData inputData = new GetGoalInputData("1");
        interactor.execute(inputData);

        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);

        GoalData returnedGoal = outputBoundary.receivedOutputData.getGoal();
        assertNotNull(returnedGoal);

        assertEquals(goal.getId(), returnedGoal.getId());
        assertEquals(goal.getExerciseName(), returnedGoal.getExerciseName());
        assertEquals(goal.getType(), returnedGoal.getType());
        assertEquals(goal.getTargetRepsOrTime(), returnedGoal.getTargetRepsOrTime());
        assertEquals(goal.getTargetWeightOrPace(), returnedGoal.getTargetWeightOrPace());
        assertTrue(returnedGoal.isCompleted());
        assertEquals(goal.getCompletedAt(), returnedGoal.getCompletedAt());

    }

    @Test
    void testGoalNotFound() {
        GetGoalInputData inputData = new GetGoalInputData("1");
        interactor.execute(inputData);

        assertTrue(outputBoundary.failureCalled);
        assertFalse(outputBoundary.successCalled);
        assertEquals("That goal does not exist.", outputBoundary.errorMessage);
        assertNull(outputBoundary.receivedOutputData);
    }
}
