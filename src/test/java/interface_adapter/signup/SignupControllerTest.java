package interface_adapter.signup;

import static org.junit.jupiter.api.Assertions.*;

import data_access.InMemoryUserDataAccessObject;
import entities.UserFactory;
import org.junit.jupiter.api.Test;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.signup.SignupOutputData;

/** Tests for SignupController: it passes what the user typed to the Sign Up use case. */
class SignupControllerTest {

    /** A fake presenter that records what the interactor told it. */
    private static class FakePresenter implements SignupOutputBoundary {
        private String successUsername;
        private String error;
        private boolean switchedToLogin;

        @Override
        public void prepareSuccessView(SignupOutputData outputData) {
            successUsername = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }

        @Override
        public void switchToLoginView() {
            switchedToLogin = true;
        }
    }

    private final InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();
    private final FakePresenter presenter = new FakePresenter();
    private final SignupController controller =
            new SignupController(
                    new SignupInteractor(userRepository, presenter, new UserFactory()));

    @Test
    void executePassesUsernameAndBothPasswords() {
        controller.execute("arnab", "pw", "pw");

        assertEquals("arnab", presenter.successUsername);
        assertEquals("pw", userRepository.get("arnab").getPassword());
    }

    @Test
    void executeKeepsTheTwoPasswordsInOrder() {
        controller.execute("arnab", "pw", "");

        assertEquals("Confirm Password cannot be empty.", presenter.error);
    }

    @Test
    void switchToLoginViewIsPassedOn() {
        controller.switchToLoginView();

        assertTrue(presenter.switchedToLogin);
    }
}
