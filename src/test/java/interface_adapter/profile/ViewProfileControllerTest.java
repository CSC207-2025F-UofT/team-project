package interface_adapter.profile;

import org.junit.jupiter.api.Test;
import use_case.view_profile.ViewProfileInputData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ViewProfileController: it asks for the given user's profile.
 */
class ViewProfileControllerTest {

    private ViewProfileInputData received;

    @Test
    void executePassesTheUsername() {
        new ViewProfileController(inputData -> received = inputData).execute("arnab");

        assertEquals("arnab", received.getUsername());
    }
}