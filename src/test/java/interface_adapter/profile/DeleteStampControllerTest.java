package interface_adapter.profile;

import org.junit.jupiter.api.Test;
import use_case.delete_stamp.DeleteStampInputData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DeleteStampController: it passes the username and stamp ID to the use case.
 */
class DeleteStampControllerTest {

    private DeleteStampInputData received;

    @Test
    void executePassesUsernameAndStampId() {
        new DeleteStampController(inputData -> received = inputData).execute("arnab", "stamp-42");

        assertEquals("arnab", received.getUsername());
        assertEquals("stamp-42", received.getStampId());
    }
}