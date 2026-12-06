package use_case.goal.get;

import data_access.InMemoryGoalRepository;
import entity.Goal;
import entity.GoalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.goal.GoalData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GetGoalsInteractorTest {
    private InMemoryGoalRepository repository;
    private GetGoalsInteractor interactor;
    private TestGetGoalsPresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryGoalRepository();
        outputBoundary = new TestGetGoalsPresenter();
        interactor = new GetGoalsInteractor(repository, outputBoundary);
    }

    @Test
    void testEmptyGoals() {
        interactor.execute();

        assertTrue(outputBoundary.successCalled);
        assertTrue(outputBoundary.receivedOutputData.getGoals().isEmpty());
    }

    @Test
    void testGetGoals() {
        Goal goal1 = new Goal(
                "1",
                "Bench",
                GoalType.STRENGTH,
                1,
                315
        );
        repository.save(goal1);
        Goal goal2 = new Goal(
                "2",
                "Squat",
                GoalType.STRENGTH,
                12,
                315
        );
        goal2.markCompleted();
        repository.save(goal2);
        interactor.execute();
        assertTrue(outputBoundary.successCalled);

        List<GoalData> goals = outputBoundary.receivedOutputData.getGoals();
        assertEquals(2, goals.size());

        GoalData benchGoal = goals.stream()
                .filter(g -> g.getId().equals("1"))
                .findFirst()
                .orElse(null);
        assertNotNull(benchGoal);
        assertEquals(goal1.getId(), benchGoal.getId());
        assertEquals(goal1.getExerciseName(), benchGoal.getExerciseName());
        assertEquals(goal1.getType(), benchGoal.getType());
        assertEquals(goal1.getTargetRepsOrTime(), benchGoal.getTargetRepsOrTime());
        assertEquals(goal1.getTargetWeightOrPace(), benchGoal.getTargetWeightOrPace());
        assertEquals(goal1.isCompleted(), benchGoal.isCompleted());
        assertEquals(goal1.getCompletedAt(), benchGoal.getCompletedAt());

        GoalData squatGoal = goals.stream()
                .filter(g -> g.getId().equals("2"))
                .findFirst()
                .orElse(null);
        assertNotNull(squatGoal);
        assertEquals(goal2.getId(), squatGoal.getId());
        assertEquals(goal2.getExerciseName(), squatGoal.getExerciseName());
        assertEquals(goal2.getType(), squatGoal.getType());
        assertEquals(goal2.getTargetRepsOrTime(), squatGoal.getTargetRepsOrTime());
        assertEquals(goal2.getTargetWeightOrPace(), squatGoal.getTargetWeightOrPace());
        assertEquals(goal2.isCompleted(), squatGoal.isCompleted());
        assertEquals(goal2.getCompletedAt(), squatGoal.getCompletedAt());
    }
}
