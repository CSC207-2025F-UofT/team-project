package use_case.goal.create;

import data_access.InMemoryGoalRepository;
import entity.Goal;
import entity.GoalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CreateGoalInteractorTest {
    private InMemoryGoalRepository repository;
    private CreateGoalInteractor interactor;
    private TestCreateGoalPresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryGoalRepository();
        outputBoundary = new TestCreateGoalPresenter();
        interactor = new CreateGoalInteractor(repository, outputBoundary);
    }

    @Test
    void createGoalSuccess() {
        CreateGoalInputData inputData = new CreateGoalInputData(
                "Squat",
                GoalType.STRENGTH,
                12,
                315
        );
        interactor.execute(inputData);
        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);

        assertEquals("Squat", outputBoundary.receivedOutputData.getExerciseName());
        assertEquals(GoalType.STRENGTH, outputBoundary.receivedOutputData.getType());
        assertEquals(12, outputBoundary.receivedOutputData.getTargetRepsOrTime());
        assertEquals(315, outputBoundary.receivedOutputData.getTargetWeightOrPace());

        Goal savedGoal = repository.findById(outputBoundary.receivedOutputData.getId());

        assertNotNull(savedGoal);
        assertFalse(savedGoal.isCompleted());
        assertNull(savedGoal.getCompletedAt());
    }

    @Test
    void createGoalInvalid() {
        CreateGoalInputData inputData = new CreateGoalInputData(
                "Squat",
                GoalType.STRENGTH,
                -5,
                315
        );
        interactor.execute(inputData);

        assertTrue(outputBoundary.failureCalled);
        assertFalse(outputBoundary.successCalled);
        assertNotNull(outputBoundary.errorMessage);
        assertTrue(repository.findAll().isEmpty());
    }
}
