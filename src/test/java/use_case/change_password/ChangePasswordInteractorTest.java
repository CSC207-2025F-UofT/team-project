package use_case.change_password;

import static org.junit.jupiter.api.Assertions.*;

import data_access.InMemoryUserDataAccessObject;
import entities.User;
import entities.UserFactory;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Change Password use case: the main flow and every alternative flow in the README.
 */
class ChangePasswordInteractorTest {

    /** A fake presenter that records what the interactor told it. */
    private static class FakePresenter implements ChangePasswordOutputBoundary {
        private String successUsername;
        private String error;

        @Override
        public void prepareSuccessView(ChangePasswordOutputData outputData) {
            successUsername = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private final InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();
    private final FakePresenter presenter = new FakePresenter();
    private final ChangePasswordInteractor interactor =
            new ChangePasswordInteractor(userRepository, presenter);
    private final User arnab = new UserFactory().create("arnab", "old");

    ChangePasswordInteractorTest() {
        userRepository.save(arnab);
    }

    @Test
    void successSavesTheNewPassword() {
        interactor.execute(new ChangePasswordInputData("arnab", "old", "new", "new"));

        assertEquals("arnab", presenter.successUsername);
        assertNull(presenter.error);
        assertEquals("new", userRepository.get("arnab").getPassword());
    }

    @Test
    void successKeepsTheSameUserId() {
        interactor.execute(new ChangePasswordInputData("arnab", "old", "new", "new"));

        assertEquals(arnab.getUserId(), userRepository.get("arnab").getUserId());
    }

    @Test
    void allFieldsEmpty() {
        interactor.execute(new ChangePasswordInputData("arnab", "", "", ""));

        assertEquals(
                "Current Password, New Password and Confirm Password cannot be empty.",
                presenter.error);
        assertEquals("old", userRepository.get("arnab").getPassword());
    }

    @Test
    void newPasswordsEmpty() {
        interactor.execute(new ChangePasswordInputData("arnab", "old", "", ""));

        assertEquals("New Password and Confirm Password cannot be empty.", presenter.error);
    }

    @Test
    void wrongCurrentPassword() {
        interactor.execute(new ChangePasswordInputData("arnab", "wrong", "new", "new"));

        assertEquals("Incorrect current password.", presenter.error);
        assertNull(presenter.successUsername);
        assertEquals("old", userRepository.get("arnab").getPassword());
    }

    @Test
    void newPasswordsDontMatch() {
        interactor.execute(new ChangePasswordInputData("arnab", "old", "new", "other"));

        assertEquals("Passwords don't match.", presenter.error);
        assertEquals("old", userRepository.get("arnab").getPassword());
    }

    @Test
    void onlyCurrentPasswordEmpty() {
        interactor.execute(new ChangePasswordInputData("arnab", "", "new", "new"));

        assertEquals("Current Password cannot be empty.", presenter.error);
        assertEquals("old", userRepository.get("arnab").getPassword());
    }

    @Test
    void onlyConfirmPasswordEmpty() {
        interactor.execute(new ChangePasswordInputData("arnab", "old", "new", ""));

        assertEquals("Confirm Password cannot be empty.", presenter.error);
        assertEquals("old", userRepository.get("arnab").getPassword());
    }

    @Test
    void unknownUserFails() {
        interactor.execute(new ChangePasswordInputData("nobody", "old", "new", "new"));

        assertEquals("Incorrect current password.", presenter.error);
        assertNull(presenter.successUsername);
        assertEquals("old", userRepository.get("arnab").getPassword());
    }

    @Test
    void wrongCurrentPasswordIsReportedBeforeTheMismatch() {
        interactor.execute(new ChangePasswordInputData("arnab", "wrong", "new", "other"));

        assertEquals("Incorrect current password.", presenter.error);
    }
}
