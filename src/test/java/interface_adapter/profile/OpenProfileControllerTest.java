package interface_adapter.profile;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import use_case.open_profile.OpenProfileInputData;

/** Tests for OpenProfileController: it asks for the given user's profile. */
class OpenProfileControllerTest {

    private OpenProfileInputData received;

    @Test
    void executePassesTheUsername() {
        new OpenProfileController(inputData -> received = inputData).execute("arnab");

        assertEquals("arnab", received.getUsername());
    }
}
