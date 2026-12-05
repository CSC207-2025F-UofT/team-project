package use_case.change_username;

import static org.junit.jupiter.api.Assertions.*;

import data_access.InMemoryUserDataAccessObject;
import entities.User;
import entities.UserFactory;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Change Username use case: the main flow and every alternative flow in the README.
 */
class ChangeUsernameInteractorTest {

    /** A fake presenter that records what the interactor told it. */
    private static class FakePresenter implements ChangeUsernameOutputBoundary {
        private String newUsername;
        private String error;

        @Override
        public void prepareSuccessView(ChangeUsernameOutputData outputData) {
            newUsername = outputData.getNewUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private final InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();
    private final FakePresenter presenter = new FakePresenter();
    private final ChangeUsernameInteractor interactor =
            new ChangeUsernameInteractor(userRepository, presenter);
    private final User arnab = new UserFactory().create("arnab", "pw");

    ChangeUsernameInteractorTest() {
        userRepository.save(arnab);
        userRepository.save(new UserFactory().create("annie", "pw2"));
        userRepository.setCurrentUsername("arnab");
    }

    @Test
    void successRenamesTheUser() {
        interactor.execute(new ChangeUsernameInputData("arnab", "arnab2"));

        assertEquals("arnab2", presenter.newUsername);
        assertNull(presenter.error);
        assertTrue(userRepository.existsByName("arnab2"));
        assertFalse(userRepository.existsByName("arnab"));
    }

    @Test
    void successKeepsTheSameUserIdAndPassword() {
        interactor.execute(new ChangeUsernameInputData("arnab", "arnab2"));

        assertEquals(arnab.getUserId(), userRepository.get("arnab2").getUserId());
        assertEquals("pw", userRepository.get("arnab2").getPassword());
    }

    @Test
    void successUpdatesTheLoggedInUser() {
        interactor.execute(new ChangeUsernameInputData("arnab", "arnab2"));

        assertEquals("arnab2", userRepository.getCurrentUsername());
    }

    @Test
    void emptyNewUsername() {
        interactor.execute(new ChangeUsernameInputData("arnab", ""));

        assertEquals("New Username cannot be empty.", presenter.error);
        assertTrue(userRepository.existsByName("arnab"));
    }

    @Test
    void sameAsCurrentUsername() {
        interactor.execute(new ChangeUsernameInputData("arnab", "arnab"));

        assertEquals("That's already your username.", presenter.error);
        assertNull(presenter.newUsername);
    }

    @Test
    void usernameAlreadyTaken() {
        interactor.execute(new ChangeUsernameInputData("arnab", "annie"));

        assertEquals("Username is already taken.", presenter.error);
        assertTrue(userRepository.existsByName("arnab"));
        assertEquals("pw2", userRepository.get("annie").getPassword());
    }

    @Test
    void failedChangeKeepsTheOldNameLoggedIn() {
        interactor.execute(new ChangeUsernameInputData("arnab", "annie"));

        assertEquals("arnab", userRepository.getCurrentUsername());
        assertTrue(userRepository.existsByName("arnab"));
        assertEquals("pw2", userRepository.get("annie").getPassword());
    }

    @Test
    void differentCapitalisationCountsAsANewUsername() {
        interactor.execute(new ChangeUsernameInputData("arnab", "Arnab"));

        assertEquals("Arnab", presenter.newUsername);
        assertTrue(userRepository.existsByName("Arnab"));
        assertFalse(userRepository.existsByName("arnab"));
    }
}
