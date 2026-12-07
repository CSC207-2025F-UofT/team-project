package Entity;

import entity.Goal;
import entity.GoalType;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class GoalTest {
    @Test
    void testGoalConstructor() {
        Goal goal = new Goal(
                "1",
                "Squat",
                GoalType.STRENGTH,
                12,
                315
        );

        assertEquals("1", goal.getId());
        assertEquals("Squat", goal.getExerciseName());
        assertEquals(GoalType.STRENGTH, goal.getType());
        assertEquals(12, goal.getTargetRepsOrTime());
        assertEquals(315, goal.getTargetWeightOrPace());
        assertFalse(goal.isCompleted());
        assertNull(goal.getCompletedAt());
    }

    @Test
    void testCompletedGoalConstructor() {
        LocalDateTime completedAt = LocalDateTime.of(2026, 12, 4, 14, 30);

        Goal goal = new Goal(
                "1",
                "Bench Press",
                GoalType.STRENGTH,
                8,
                225,
                true,
                completedAt
        );

        assertTrue(goal.isCompleted());
        assertEquals(completedAt, goal.getCompletedAt());
    }

    @Test
    void testCompletedGoal() {
        Goal goal = new Goal(
                "1",
                "Squat",
                GoalType.STRENGTH,
                12,
                315
        );
        goal.markCompleted();
        assertTrue(goal.isCompleted());
        assertNotNull(goal.getCompletedAt());
    }

    @Test
    void testGoalTwiceCompleted() {
        Goal goal = new Goal(
                "1",
                "Squat",
                GoalType.STRENGTH,
                12,
                315
        );
        goal.markCompleted();
        LocalDateTime originalCompletedAt = goal.getCompletedAt();

        goal.markCompleted();
        assertEquals(originalCompletedAt, goal.getCompletedAt());
    }

    @Test
    void testInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Goal(null, "Squat", GoalType.STRENGTH, 12, 315);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Goal("", "Squat", GoalType.STRENGTH, 12, 315);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Goal("   ", "Squat", GoalType.STRENGTH, 12, 315);
        });
    }
    @Test
    void testInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Goal("1", null, GoalType.STRENGTH, 12, 315);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Goal("1", "", GoalType.STRENGTH, 12, 315);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Goal("1", "   ", GoalType.STRENGTH, 12, 315);
        });
    }

    @Test
    void testInvalidType() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Goal("1", "Squat", null, 12, 315);
        });
    }

    @Test
    void testInvalidRepsOrTime() {
        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1", "Squat", GoalType.STRENGTH, 0, 315));

        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1", "Squat", GoalType.STRENGTH, -5, 315));

        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1", "Squat", GoalType.STRENGTH, Double.NaN, 315));
        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1", "Squat", GoalType.STRENGTH,
                        Double.POSITIVE_INFINITY, 315));
    }

    @Test
    void testInvalidWeightOrPace() {
        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1", "Squat", GoalType.STRENGTH, 12, -1));

        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1", "Squat", GoalType.STRENGTH, 12, Double.NaN));

        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1", "Squat", GoalType.STRENGTH, 12, Double.POSITIVE_INFINITY));

        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1", "Run", GoalType.RUNNING, 25, 0));
    }

    @Test
    void testInvalidCompletedState() {
        LocalDateTime completedAt = LocalDateTime.of(2026, 12, 4, 14, 30);

        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1",
                        "Bench Press",
                        GoalType.STRENGTH,
                        1,
                        315,
                        true,
                        null));
        assertThrows(IllegalArgumentException.class, () ->
                new Goal("1",
                        "Bench Press",
                        GoalType.STRENGTH,
                        1,
                        315,
                        false,
                        completedAt));
    }
}
