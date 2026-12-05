package use_case.delete_account;

import static org.junit.jupiter.api.Assertions.*;

import data_access.InMemoryUserDataAccessObject;
import entities.User;
import entities.UserFactory;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Delete Account use case: the main flow and every alternative flow in the README.
 */
class DeleteAccountInteractorTest {

    /** A fake presenter that records what the interactor told it. */
    private static class FakePresenter implements DeleteAccountOutputBoundary {
        private String deletedUsername;
        private String error;
        private boolean askedToConfirm;

        @Override
        public void prepareSuccessView(DeleteAccountOutputData outputData) {
            deletedUsername = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }

        @Override
        public void prepareConfirmView() {
            askedToConfirm = true;
        }
    }

    private final InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();

    /** The user IDs whose passports were deleted. */
    private final List<String> deletedPassports = new ArrayList<>();

    private final FakePresenter presenter = new FakePresenter();
    private final DeleteAccountInteractor interactor =
            new DeleteAccountInteractor(userRepository, deletedPassports::add, presenter);
    private final User arnab = new UserFactory().create("arnab", "pw");

    DeleteAccountInteractorTest() {
        userRepository.save(arnab);
        userRepository.save(new UserFactory().create("annie", "pw2"));
        userRepository.setCurrentUsername("arnab");
    }

    @Test
    void correctDetailsAskForConfirmationFirst() {
        interactor.execute(new DeleteAccountInputData("arnab", "arnab", "pw", false));

        assertTrue(presenter.askedToConfirm);
        assertTrue(userRepository.existsByName("arnab"));
        assertTrue(deletedPassports.isEmpty());
    }

    @Test
    void confirmedDeletesTheUserAndTheirPassport() {
        interactor.execute(new DeleteAccountInputData("arnab", "arnab", "pw", true));

        assertEquals("arnab", presenter.deletedUsername);
        assertFalse(userRepository.existsByName("arnab"));
        assertEquals(List.of(arnab.getUserId()), deletedPassports);
        assertNull(userRepository.getCurrentUsername());
    }

    @Test
    void confirmedLeavesOtherUsersAlone() {
        interactor.execute(new DeleteAccountInputData("arnab", "arnab", "pw", true));

        assertTrue(userRepository.existsByName("annie"));
    }

    @Test
    void bothFieldsEmpty() {
        interactor.execute(new DeleteAccountInputData("arnab", "", "", false));

        assertEquals("Username and Password cannot be empty.", presenter.error);
        assertFalse(presenter.askedToConfirm);
    }

    @Test
    void usernameEmpty() {
        interactor.execute(new DeleteAccountInputData("arnab", "", "pw", false));

        assertEquals("Username cannot be empty.", presenter.error);
    }

    @Test
    void passwordEmpty() {
        interactor.execute(new DeleteAccountInputData("arnab", "arnab", "", false));

        assertEquals("Password cannot be empty.", presenter.error);
    }

    @Test
    void wrongPassword() {
        interactor.execute(new DeleteAccountInputData("arnab", "arnab", "wrong", false));

        assertEquals("Incorrect username or password.", presenter.error);
        assertFalse(presenter.askedToConfirm);
        assertTrue(userRepository.existsByName("arnab"));
    }

    @Test
    void anotherUsersDetailsDontDeleteThem() {
        interactor.execute(new DeleteAccountInputData("arnab", "annie", "pw2", true));

        assertEquals("Incorrect username or password.", presenter.error);
        assertTrue(userRepository.existsByName("annie"));
        assertTrue(userRepository.existsByName("arnab"));
    }

    @Test
    void confirmingWithWrongPasswordDeletesNothing() {
        interactor.execute(new DeleteAccountInputData("arnab", "arnab", "wrong", true));

        assertEquals("Incorrect username or password.", presenter.error);
        assertTrue(userRepository.existsByName("arnab"));
        assertTrue(deletedPassports.isEmpty());
    }

    @Test
    void unknownCurrentUserFails() {
        interactor.execute(new DeleteAccountInputData("ghost", "ghost", "pw", true));

        assertEquals("Incorrect username or password.", presenter.error);
        assertNull(presenter.deletedUsername);
        assertTrue(deletedPassports.isEmpty());
        assertTrue(userRepository.existsByName("arnab"));
    }

    @Test
    void askingForConfirmationKeepsTheUserLoggedIn() {
        interactor.execute(new DeleteAccountInputData("arnab", "arnab", "pw", false));

        assertEquals("arnab", userRepository.getCurrentUsername());
        assertNull(presenter.deletedUsername);
    }

    @Test
    void usernameCheckIsCaseSensitive() {
        interactor.execute(new DeleteAccountInputData("arnab", "Arnab", "pw", true));

        assertEquals("Incorrect username or password.", presenter.error);
        assertTrue(userRepository.existsByName("arnab"));
    }
}
