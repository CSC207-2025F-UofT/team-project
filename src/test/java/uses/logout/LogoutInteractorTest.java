package uses.logout;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;
import uses.session.UserSession;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uses.session.TestSessions.loggedIn;

class LogoutInteractorTest {
    private final User alice = new UserFactory().register("alice", "secret");
    private final FakeStorage storage = new FakeStorage();
    private final RecordingOutput output = new RecordingOutput();

    @Test
    void savesTheUserBeforeLoggingOut() {
        UserSession session = loggedIn(alice);
        storage.session = session;

        new LogoutInteractor(session, storage, output).execute();

        assertEquals(1, storage.saved.size());
        assertSame(alice, storage.saved.get(0));
        assertTrue(storage.wasLoggedInWhileSaving);
    }

    @Test
    void successLogsTheUserOut() {
        UserSession session = loggedIn(alice);

        new LogoutInteractor(session, storage, output).execute();

        assertFalse(session.isLoggedIn());
        assertEquals("alice", output.username);
        assertNull(output.error);
    }

    @Test
    void saveFailureKeepsTheUserLoggedIn() {
        UserSession session = loggedIn(alice);
        storage.fails = true;

        new LogoutInteractor(session, storage, output).execute();

        assertTrue(session.isLoggedIn());
        assertEquals(LogoutInteractor.SAVE_FAILED, output.error);
        assertNull(output.username);
    }

    @Test
    void notLoggedInPreparesFailViewAndSavesNothing() {
        new LogoutInteractor(new UserSession(), storage, output).execute();

        assertEquals(LogoutInteractor.NOT_LOGGED_IN, output.error);
        assertTrue(storage.saved.isEmpty());
    }

    private static final class FakeStorage implements LogoutDataAccessInterface {
        final List<User> saved = new ArrayList<>();
        UserSession session;
        boolean fails;
        boolean wasLoggedInWhileSaving;

        @Override
        public void save(User user) {
            if (fails) {
                throw new IllegalStateException("backend detail");
            }
            wasLoggedInWhileSaving = session != null && session.isLoggedIn();
            saved.add(user);
        }
    }

    private static final class RecordingOutput implements LogoutOutputBoundary {
        String username;
        String error;

        @Override
        public void prepareSuccessView(LogoutOutputData outputData) {
            username = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
