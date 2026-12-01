package use_case.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.IOException;
import org.junit.jupiter.api.Test;

/** Tests for {@link RecipeServiceException}. */
class RecipeServiceExceptionTest {

    @Test
    void messageOnlyHasNoCause() {
        RecipeServiceException exception = new RecipeServiceException("Recipe 1 not found");

        assertEquals("Recipe 1 not found", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void messageAndCauseAreBothKept() {
        IOException cause = new IOException("connection refused");

        RecipeServiceException exception =
                new RecipeServiceException("Could not reach recipe service", cause);

        assertEquals("Could not reach recipe service", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    void causeOnlyKeepsCauseAndUsesItsStringAsMessage() {
        IOException cause = new IOException("connection refused");

        RecipeServiceException exception = new RecipeServiceException(cause);

        assertSame(cause, exception.getCause());
        assertEquals(cause.toString(), exception.getMessage());
    }
}