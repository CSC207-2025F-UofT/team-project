package interface_adapter.account_settings;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import use_case.change_username.ChangeUsernameInputData;

/**
 * Tests for ChangeUsernameController: it passes the current and new username in the right order.
 */
class ChangeUsernameControllerTest {

    private ChangeUsernameInputData received;

    @Test
    void executePassesCurrentAndNewUsername() {
        new ChangeUsernameController(inputData -> received = inputData).execute("arnab", "arnab2");

        assertEquals("arnab", received.getCurrentUsername());
        assertEquals("arnab2", received.getNewUsername());
    }
}
