package uses.signup;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignupInteractorTest {

    private final FakeDataAccess dataAccess = new FakeDataAccess();
    private final RecordingOutput output = new RecordingOutput();
    private final SignupInteractor interactor =
            new SignupInteractor(dataAccess, output, new UserFactory());

    @Test
    void validSignupPreparesSuccessViewWithUsername() {
        signUp("alice", "secret");

        assertNull(output.error);
        assertNotNull(output.data);
        assertEquals("alice", output.data.getUsername());
    }

    @Test
    void validSignupSavesUser() {
        signUp("alice", "secret");

        assertTrue(dataAccess.saved.contains("alice"), "user was never saved");
    }

    @Test
    void threeCharacterPasswordIsAccepted() {
        signUp("alice", "abc");

        assertNotNull(output.data);
    }

    @Test
    void shortPasswordFails() {
        signUp("alice", "ab");

        assertFailure("Password must be at least 3 characters.");
    }

    @Test
    void nullPasswordFails() {
        signUp("alice", null);

        assertFailure("Password must be at least 3 characters.");
    }

    @Test
    void blankUsernameFails() {
        signUp("   ", "secret");

        assertFailure("Username cannot be empty.");
    }

    @Test
    void nullUsernameFails() {
        signUp(null, "secret");

        assertFailure("Username cannot be empty.");
    }

    @Test
    void takenUsernameFails() {
        dataAccess.saved.add("alice");

        signUp("alice", "secret");

        assertFailure("Username taken.");
    }

    @Test
    void dataAccessFailurePreparesFailureView() {
        dataAccess.broken = true;

        assertDoesNotThrow(() -> signUp("alice", "secret"));
        assertFailure("Could not sign up. Please try again.");
    }

    @Test
    void saveFailurePreparesFailureView() {
        dataAccess.saveBroken = true;

        signUp("alice", "secret");

        assertFailure("Could not sign up. Please try again.");
    }

    private void signUp(String username, String password) {
        interactor.execute(new SignupInputData(username, password, password));
    }

    private void assertFailure(String message) {
        assertEquals(message, output.error);
        assertNull(output.data);
    }

    private static final class FakeDataAccess implements SignupDataAccessInterface {
        private final Set<String> saved = new HashSet<>();
        private boolean broken;
        private boolean saveBroken;

        @Override
        public boolean existsByName(String username) {
            if (broken) {
                throw new IllegalStateException("storage unavailable");
            }
            return saved.contains(username);
        }

        @Override
        public void save(User user) {
            if (saveBroken) {
                throw new IllegalStateException("storage unavailable");
            }
            saved.add(user.getUsername());
        }
    }

    private static final class RecordingOutput implements SignupOutputBoundary {
        private SignupOutputData data;
        private String error;

        @Override
        public void prepareSuccessView(SignupOutputData outputData) {
            data = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
