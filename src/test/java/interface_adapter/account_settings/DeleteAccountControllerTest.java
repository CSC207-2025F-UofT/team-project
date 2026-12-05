package interface_adapter.account_settings;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import use_case.delete_account.DeleteAccountInputData;

/**
 * Tests for DeleteAccountController: the first press only asks to confirm, and confirm really
 * deletes.
 */
class DeleteAccountControllerTest {

    private DeleteAccountInputData received;
    private final DeleteAccountController controller =
            new DeleteAccountController(inputData -> received = inputData);

    @Test
    void executePassesTheDetailsWithoutConfirming() {
        controller.execute("arnab", "arnab", "pw");

        assertEquals("arnab", received.getCurrentUsername());
        assertEquals("arnab", received.getEnteredUsername());
        assertEquals("pw", received.getPassword());
        assertFalse(received.isConfirmed());
    }

    @Test
    void confirmPassesTheDetailsAsConfirmed() {
        controller.confirm("arnab", "arnab", "pw");

        assertEquals("arnab", received.getCurrentUsername());
        assertEquals("arnab", received.getEnteredUsername());
        assertEquals("pw", received.getPassword());
        assertTrue(received.isConfirmed());
    }
}
