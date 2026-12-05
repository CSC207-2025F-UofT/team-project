package interface_adapter.account_settings;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import use_case.change_password.ChangePasswordInputData;

/**
 * Tests for ChangePasswordController: it packs the four fields into the input data in the right
 * order.
 */
class ChangePasswordControllerTest {

    private ChangePasswordInputData received;

    @Test
    void executePassesEveryFieldInOrder() {
        new ChangePasswordController(inputData -> received = inputData)
                .execute("arnab", "old", "new", "repeat");

        assertEquals("arnab", received.getUsername());
        assertEquals("old", received.getCurrentPassword());
        assertEquals("new", received.getNewPassword());
        assertEquals("repeat", received.getRepeatNewPassword());
    }
}
