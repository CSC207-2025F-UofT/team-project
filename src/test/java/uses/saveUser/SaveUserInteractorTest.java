package uses.saveUser;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;
import uses.session.UserSession;

import java.util.ArrayList;
import java.util.List;

import static entity.TestProducts.product;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uses.session.TestSessions.loggedIn;

class SaveUserInteractorTest {
    private final User alice = new UserFactory().register("alice", "secret");
    private final FakeStorage storage = new FakeStorage();
    private final RecordingOutput output = new RecordingOutput();

    @Test
    void savesTheLoggedInUserWithTheirOutfits() {
        alice.addOutfit("Summer");
        alice.addProductToOutfit("Summer", product("p1"));

        new SaveUserInteractor(loggedIn(alice), storage, output).execute();

        assertEquals(1, storage.saved.size());
        assertSame(alice, storage.saved.get(0));
        assertTrue(storage.saved.get(0).outfitContainsProduct("Summer", "p1"));
    }

    @Test
    void successReportsTheUsername() {
        new SaveUserInteractor(loggedIn(alice), storage, output).execute();

        assertEquals("alice", output.username);
        assertNull(output.error);
    }

    @Test
    void savingKeepsTheUserLoggedIn() {
        UserSession session = loggedIn(alice);

        new SaveUserInteractor(session, storage, output).execute();

        assertTrue(session.isLoggedIn());
    }

    @Test
    void notLoggedInPreparesFailViewAndSavesNothing() {
        new SaveUserInteractor(new UserSession(), storage, output).execute();

        assertEquals(SaveUserInteractor.NOT_LOGGED_IN, output.error);
        assertTrue(storage.saved.isEmpty());
    }

    @Test
    void dataAccessFailurePreparesFriendlyFailureView() {
        storage.fails = true;

        new SaveUserInteractor(loggedIn(alice), storage, output).execute();

        assertEquals(SaveUserInteractor.SAVE_FAILED, output.error);
        assertNull(output.username);
    }

    private static final class FakeStorage implements SaveUserDataAccessInterface {
        final List<User> saved = new ArrayList<>();
        boolean fails;

        @Override
        public void save(User user) {
            if (fails) {
                throw new IllegalStateException("backend detail");
            }
            saved.add(user);
        }
    }

    private static final class RecordingOutput implements SaveUserOutputBoundary {
        String username;
        String error;

        @Override
        public void prepareSuccessView(SaveUserOutputData outputData) {
            username = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
