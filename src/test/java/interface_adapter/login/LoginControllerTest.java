package interface_adapter.login;

import data_access.InMemoryUserDataAccessObject;
import entities.UserFactory;
import org.junit.jupiter.api.Test;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for LoginController: it passes what the user typed to the Log In use case.
 */
class LoginControllerTest {

    /** A fake presenter that records what the interactor told it. */
    private static class FakePresenter implements LoginOutputBoundary {
        private String successUsername;
        private String error;
        private boolean switchedToSignup;

        @Override
        public void prepareSuccessView(LoginOutputData outputData) {
            successUsername = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }

        @Override
        public void switchToSignupView() {
            switchedToSignup = true;
        }
    }

    private final InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();
    private final FakePresenter presenter = new FakePresenter();
    private final LoginController controller =
            new LoginController(new LoginInteractor(userRepository, presenter));

    LoginControllerTest() {
        userRepository.save(new UserFactory().create("arnab", "pw"));
    }

    @Test
    void executePassesUsernameAndPassword() {
        controller.execute("arnab", "pw");

        assertEquals("arnab", presenter.successUsername);
        assertEquals("arnab", userRepository.getCurrentUsername());
    }

    @Test
    void executePassesTheWrongPasswordToo() {
        controller.execute("arnab", "wrong");

        assertEquals("Incorrect password.", presenter.error);
    }

    @Test
    void switchToSignupViewIsPassedOn() {
        controller.switchToSignupView();

        assertTrue(presenter.switchedToSignup);
    }
}