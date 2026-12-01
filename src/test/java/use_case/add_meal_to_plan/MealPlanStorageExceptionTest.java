package use_case.add_meal_to_plan;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class MealPlanStorageExceptionTest {

    @Test
    void messageOnlyHasNoCause() {
        MealPlanStorageException exception = new MealPlanStorageException("Database unavailable.");

        assertEquals("Database unavailable.", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void keepsTheMessageAndTheOriginalCause() {
        SQLException cause = new SQLException("disk I/O error");

        MealPlanStorageException exception =
                new MealPlanStorageException("Could not save the meal plan entry.", cause);

        assertEquals("Could not save the meal plan entry.", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
