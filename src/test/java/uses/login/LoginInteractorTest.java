package uses.login;

import entity.User;
import entity.UserFactory;
import uses.session.UserSession;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class LoginInteractorTest {
    private final FakeDataAccess dataAccess = new FakeDataAccess();
    private final RecordingOutput output = new RecordingOutput();
    private final UserSession session = new UserSession();
    private final LoginInteractor interactor = new LoginInteractor(dataAccess, output, session);

    @Test
    void correctPasswordPreparesSuccessView() {
        interactor.execute(new LoginInputData("alice", "secret"));

        assertEquals("alice", output.username);
        assertNull(output.error);
    }

    @Test
    void successfulLoginLogsTheUserIntoTheSession() {
        interactor.execute(new LoginInputData("alice", "secret"));

        assertEquals("alice", session.getCurrentUser().getUsername());
    }

    @Test
    void failedLoginLeavesSessionEmpty() {
        interactor.execute(new LoginInputData("alice", "wrong"));

        assertFalse(session.isLoggedIn());
    }

    @Test
    void unknownUsernamePreparesFailureView() {
        interactor.execute(new LoginInputData("bob", "secret"));

        assertEquals("Username does not exist.", output.error);
        assertNull(output.username);
    }

    @Test
    void wrongPasswordPreparesFailureView() {
        interactor.execute(new LoginInputData("alice", "wrong"));

        assertEquals("Password is incorrect.", output.error);
        assertNull(output.username);
    }

    @Test
    void dataAccessFailurePreparesFriendlyFailureView() {
        dataAccess.fails = true;

        interactor.execute(new LoginInputData("alice", "secret"));

        assertEquals("Could not log in. Please try again.", output.error);
        assertNull(output.username);
    }

    private static final class FakeDataAccess implements LoginDataAccessInterface {
        private final User alice = new UserFactory().register("alice", "secret");
        private boolean fails;

        @Override
        public boolean existsByName(String username) {
            return findByUsername(username).isPresent();
        }

        @Override
        public Optional<User> findByUsername(String username) {
            if (fails) {
                throw new IllegalStateException("backend detail");
            }
            return Optional.of(alice).filter(user -> user.getUsername().equals(username));
        }

        @Override
        public boolean verifyPassword(String username, String password) {
            return alice.getPassword().equals(password);
        }
    }

    private static final class RecordingOutput implements LoginOutputBoundary {
        private String username;
        private String error;

        @Override
        public void prepareSuccessView(LoginOutputData outputData) {
            username = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
