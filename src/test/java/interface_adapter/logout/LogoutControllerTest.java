package interface_adapter.logout;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests for LogoutController: pressing Log Out runs the Log Out use case once. */
class LogoutControllerTest {

    private int timesRun;

    @Test
    void executeRunsTheUseCaseOnce() {
        new LogoutController(() -> timesRun++).execute();

        assertEquals(1, timesRun);
    }
}
