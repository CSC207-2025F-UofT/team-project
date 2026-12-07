package data_access;

import entity.Goal;
import entity.GoalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JsonGoalRepositoryTest {
    @TempDir
    Path tempDir;

    private JsonGoalRepository repository;
    private Path filePath;

    @BeforeEach
    void setup() {
        filePath = tempDir.resolve("goals.json");
        repository = new JsonGoalRepository(filePath);
    }

    @Test
    void testConstructor() {
        assertTrue(Files.exists(filePath));
    }

    @Test
    void testSaveGoal() {
        Goal goal = new Goal("1", "Squat", GoalType.STRENGTH, 12, 315);

        repository.save(goal);

        Goal savedGoal = repository.findById("1");

        assertNotNull(savedGoal);
        assertEquals(goal.getId(), savedGoal.getId());
        assertEquals(goal.getExerciseName(), savedGoal.getExerciseName());
        assertEquals(goal.getType(), savedGoal.getType());
        assertEquals(goal.getTargetRepsOrTime(), savedGoal.getTargetRepsOrTime());
        assertEquals(goal.getTargetWeightOrPace(), savedGoal.getTargetWeightOrPace());
        assertEquals(goal.isCompleted(), savedGoal.isCompleted());
        assertEquals(goal.getCompletedAt(), savedGoal.getCompletedAt());
    }

    @Test
    void testUpdateGoal() {
        Goal goal = new Goal("1", "Squat", GoalType.STRENGTH, 12, 315);
        repository.save(goal);

        goal.markCompleted();
        repository.save(goal);

        Goal updatedGoal = repository.findById("1");

        assertNotNull(updatedGoal);
        assertTrue(updatedGoal.isCompleted());
        assertEquals(goal.getCompletedAt(), updatedGoal.getCompletedAt());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void findAllGoals() {
        Goal goal1 = new Goal("1", "Squat", GoalType.STRENGTH, 12, 315);
        repository.save(goal1);
        Goal goal2 = new Goal("2", "Bench", GoalType.STRENGTH, 1, 315);
        repository.save(goal2);

        List<Goal> goals = repository.findAll();

        assertEquals(2, goals.size());
        assertTrue(goals.stream().anyMatch(g -> g.getId().equals("1")));
        assertTrue(goals.stream().anyMatch(g -> g.getId().equals("2")));
    }

    @Test
    void testFindNonexistentGoal() {
        assertNull(repository.findById("999"));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void testDeleteGoal() {
        Goal goal1 = new Goal("1", "Squat", GoalType.STRENGTH, 12, 315);
        repository.save(goal1);
        Goal goal2 = new Goal("2", "Bench", GoalType.STRENGTH, 1, 315);
        repository.save(goal2);

        repository.deleteById("1");
        assertEquals(1, repository.findAll().size());
        assertNull(repository.findById("1"));
        assertNotNull(repository.findById("2"));
    }

    @Test
    void testDeleteNonexistentGoal() {
        Goal goal = new Goal("1", "Squat", GoalType.STRENGTH, 12, 315);
        repository.save(goal);

        repository.deleteById("2");
        assertEquals(1, repository.findAll().size());
        assertNotNull(repository.findById("1"));
    }
}
